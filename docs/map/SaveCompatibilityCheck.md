# SaveCompatibilityCheck.java - 5,425 lines · 175 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [Game](Game.md) (284), [GameFiles](GameFiles.md) (277), [SaveWriter](SaveWriter.md) (131), [HistorySave](HistorySave.md) (95), [ReplayCheck](ReplayCheck.md) (70), [SaveConversions](SaveConversions.md) (59), [DataSave](DataSave.md) (49), [Recording](Recording.md) (40), [GameVersion](GameVersion.md) (25), [Alerts](Alerts.md) (25), [Currency](Currency.md) (24), [Notice](Notice.md) (24), [SavedTimeline](SavedTimeline.md) (22), [HistoryInstallFailure](HistoryInstallFailure.md) (16), [ReplayCity](ReplayCity.md) (16), [SavedGenerations](SavedGenerations.md) (16), [SavedHistory](SavedHistory.md) (16), [CityMap](CityMap.md) (14), [SaveHeader](SaveHeader.md) (11), [TaxPolicy](TaxPolicy.md) (8), [ReplayGraphs](ReplayGraphs.md) (8), [SaveFileCheck](SaveFileCheck.md) (8), [LongPlaytest](LongPlaytest.md) (6), [TempDirs](TempDirs.md) (5), [Rollover](Rollover.md) (4), [PartnerTrade](PartnerTrade.md) (4), [HousingRecipe](HousingRecipe.md) (4), [CityCalendar](CityCalendar.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [Auction](Auction.md) (2)... and 12 more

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
| 816 | `private final long pauseMillis` |  |
| 817 | `private int attempts, acquired` |  |
| 818 | `private long pausedNanos` |  |
| 1522 | `int auditedCloses` |  |
| 1523 | `boolean everyClose` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 5388 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 46 | 1 | `private SaveCompatibilityCheck()` |  |
| 48 | 4 | `private static void check(String label, boolean passed)` |  |
| 53 | 7 | `public static void main(String[] args) throws Exception` |  |
| 62 | 16 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 79 | 185 | `private static void rawChainChecks() throws Exception` |  |
| 266 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 288 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 294 | 118 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 414 | 45 | `private static void convertedAutosaveOriginalChecks(byte[] save, byte[] history, byte[] map, int from, Game converted) throws E...` | Converted autosave preserves the accepted bundle without creating an intermediate original generation. |
| 461 | 83 | `private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from...` | Keeping one converted city never grants permission to overwrite another old city arriving in that slot. |
| 546 | 46 | `private static void absentSidecarArrivalChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from)...` | A missing sidecar is part of the accepted generation: a late file cannot silently become disposable. |
| 593 | 6 | `private static boolean noBundleWriteArtifacts(GameFiles files)` |  |
| 601 | 89 | `private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from) throw...` | Every instance and process shares the same slot boundary through preservation, Body and final replacement. |
| 691 | 5 | `private static void awaitWriterLatch(CountDownLatch latch) throws IOException` |  |
| 697 | 8 | `private static void joinWriter(Thread thread) throws InterruptedException` |  |
| 707 | 37 | `private static void stalledWriterChecks() throws Exception` | A stopped writer must return a busy result promptly even if its slot's owner never makes progress. |
| 746 | 67 | `private static void delayedFreeLockChecks() throws Exception` | Setup time may exhaust the contention budget without either lock ever having been busy. |
| 815 | 25 | **type** `private static final class SetupDelayLock extends ReentrantLock` | Both acquisition forms pause after success, so an immediate-first implementation exercises the same setup delay. |
| 820 | 1 | `SetupDelayLock(long pauseMillis)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 822 | 1 | `public boolean tryLock()` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 824 | 4 | `public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 829 | 10 | `private boolean afterAcquire(boolean locked)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 842 | 124 | `private static void busyAutosaveChecks(Game city, GameFiles files) throws Exception` | A refused outer Job never reaches any of its three writes; its actual autosave report must say so. |
| 968 | 73 | `private static void futureHistoryContinuationChecks(byte[] save, byte[] acceptedHistory, byte[] history, byte[] map) throws Exc...` | Continuing a city behind its graphs must never append a smaller month after their future. |
| 1043 | 107 | `private static void sameMonthDifferentCityChecks(Game laterCity, SaveWriter.Job earlierCity) throws Exception` | Alternate timelines of one founding retain ownership while still requiring a complete matching pair. |
| 1152 | 110 | `private static void foreignHistoryEconomyChecks() throws Exception` | Foreign graphs must never become the running city's permanent economic memory. |
| 1264 | 56 | `private static void recordedHistoryRecoveryChecks(GameFiles files, Game b, SaveWriter.Job a, byte[] recordedB, String recordedD...` | Resume must recover B's own complete recording before a short fresh history can erase it. |
| 1321 | 4 | `private static boolean exactEitherGeneration(Path path, byte[] expected) throws IOException` |  |
| 1326 | 5 | `private static boolean exactRetainedHistory(Path path, byte[] expected) throws Exception` |  |
| 1333 | 10 | `private static boolean recordedCheckpointKept(Path path, HistorySave expected, int prefixMonth, String prefixDigest) throws Exc...` | Either complete native checkpoint may carry the extra month; every original observation must remain exact. |
| 1345 | 7 | `private static void earlierHistoryChecks(String label, Game city, String expected) throws Exception` | Opening the reachable separate graph source must preserve every observation without changing accepted model history. |
| 1354 | 22 | `private static void slotHistoryCoverageChecks(SaveWriter.Job source) throws Exception` | Direct slot writes have no deliberate rewind authority and cannot destroy the only complete owned generation. |
| 1378 | 41 | `private static void recordedOverlayChecks(Path sourceFolder, SaveWriter.Job a, int month) throws Exception` | Exercise the actual G layer's model read: foreign raw master rows must stay outside its population and GDP lines. |
| 1421 | 6 | `private static boolean independentCityIds(JsonObject a, JsonObject b)` | Native foundings mint different stable identities without fixture stamping. |
| 1429 | 10 | `private static boolean recordsOwnMonth(Game city, HistorySave own)` | A native recorder supplies the game's own rounding; the fixture never reconstructs a history formula. |
| 1442 | 47 | `private static void r15Regressions(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | SAVE1 R15: native observations are shared by the six regressions and the path table. |
| 1491 | 14 | `private static void r16Regressions(SaveWriter.Job early, GameFiles forkFiles) throws Exception` | Real native writes exercise stale windows, lost sidecars and a selected rotating backup. |
| 1506 | 4 | `private static void r16Diverge(Game city)` |  |
| 1511 | 8 | `private static boolean r16Months(Game city, int through) throws Exception` |  |
| 1521 | 10 | **type** `private static final class R17AuditedGame extends Game` | Observe the real skip's audit at every close, after the model has struck it. |
| 1524 | 1 | `R17AuditedGame(GameFiles files)` _(in SaveCompatibilityCheck.R17AuditedGame)_ |  |
| 1525 | 5 | `public void recordMonth()` _(in SaveCompatibilityCheck.R17AuditedGame)_ |  |
| 1533 | 47 | `private static void r17BackupBundle(SaveWriter.Job early) throws Exception` | Resume, three clock turns and one actual skip must rotate one complete return point. |
| 1582 | 71 | `private static void r17ExactShortPair(SaveWriter.Job early) throws Exception` | A complete short native pair outranks a longer ancestor brought in through another slot. |
| 1655 | 134 | `private static void r18CopiedFolderRestore(SaveWriter.Job early) throws Exception` | Two physical copies can independently advance one formerly latest generation without sharing their heads. |
| 1790 | 8 | `private static void r18CopyFolder(GameFiles source, GameFiles destination) throws IOException` |  |
| 1800 | 5 | `private static boolean r18OwnRowsAfter(HistorySave actual, HistorySave expected, int after)` | Compare every monthly numeric series that recovery actually made available; absent observations stay absent. |
| 1807 | 27 | `private static void r18RestoredComponents(String phase, Game actual, JsonObject city, HistorySave history)` | Print components of the unchanged exact-city and complete-series requirements when a restore differs. |
| 1835 | 24 | `private static boolean r18OwnRows(JsonObject actual, JsonObject expected, List<Integer> axis, List<Integer> ownAxis, int after)` |  |
| 1861 | 10 | `private static JsonObject r18CityFigures(Game city)` | Optional graph availability cannot change the city's saved figures, buildings, policy or accounts. |
| 1873 | 59 | `private static void r17ResumeQuit(SaveWriter.Job early) throws Exception` | Reopening the latest whole city is a continuation even when Quit writes at that same month. |
| 1934 | 7 | `private static List<Path> r17HeadFiles(GameFiles files) throws IOException` | Find the registry files the real writer created, without reconstructing its private key. |
| 1943 | 6 | `private static SaveWriter.Job r17IndependentPair(GameFiles files, int slot, SaveWriter.Job source)` | Keep each deliberately damaged authority independent of the live A19 seed and the other IO controls. |
| 1951 | 68 | `private static void r17UnrelatedJournalFailure(SaveWriter.Job early) throws Exception` | A damaged unrelated backup journal is evidence uncertainty, never a reason to reject valid native source bytes. |
| 2021 | 15 | `private static JsonObject withoutGraphAvailability(com.google.gson.JsonElement city, Notice.SaveContext context)` | Only the separately asserted source-context availability notice can change in this comparison. |
| 2038 | 42 | `private static void r17UnreadableSourceHead(SaveWriter.Job early) throws Exception` | A source registry is optional evidence, even when its exact existing file cannot be read by the OS. |
| 2082 | 37 | `private static void r17RootLockObstruction(SaveWriter.Job early) throws Exception` | Save storage needs the writable save folder, even if an obsolete root-level lock path is unusable. |
| 2121 | 31 | `private static void r17AfterCitySwap(Game a, GameFiles files) throws Exception` | Reuse the live A20: a second same-month publication has new physical bytes and a genuinely pending head. |
| 2154 | 169 | `private static void r17PendingRestore(GameFiles pubSource) throws Exception` | The first A20 publication has one exclusive full history; restore its real backup members in a managed clone. |
| 2324 | 5 | `private static boolean r17ExactHeads(Map<Path, String> expected) throws IOException` |  |
| 2330 | 39 | `private static void r16InterruptedSameMonth(SaveWriter.Job early) throws Exception` |  |
| 2370 | 36 | `private static void r16ConcurrentWindows(SaveWriter.Job early) throws Exception` |  |
| 2407 | 4 | `private static boolean r16ForkedAt(String ancestor, int cutoff, DataSave written)` |  |
| 2412 | 34 | `private static void r16CityOnlyRestore(String kind, GameFiles source, int sourceSlot) throws Exception` |  |
| 2447 | 15 | `private static boolean r16OwnOrigin(GameFiles files, DataSave city, HistorySave expected) throws Exception` |  |
| 2463 | 74 | `private static void r16SelectedBackupRotation(SaveWriter.Job early) throws Exception` |  |
| 2539 | 45 | `private static void r18OptionalGraphsWithoutTemp(GameFiles files, HistorySave own19, byte[] history22, byte[] history21) throws...` | A real OS failure to allocate optional graph pins cannot make an intact native city unloadable. |
| 2585 | 16 | `private static void r15LegacyInterrupted(SaveWriter.Job source) throws Exception` |  |
| 2603 | 72 | `private static void convertedFirstCityInterruptedChecks(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | The city can be native while the first converted history replacement is still owed. |
| 2676 | 33 | `private static void r15UnrelatedAutosaveWarning(SaveWriter.Job source) throws Exception` |  |
| 2710 | 21 | `private static void r15EarlierLegacyRecording(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 2732 | 56 | `private static void r15NumberedWarning(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 2790 | 6 | `private static boolean r15StandingPair(Game city, Notice.SaveContext context, String exactWords)` | Scoped failure words survive saves until a complete read proves that particular founding and target. |
| 2797 | 20 | `private static void r15AllEarlier(SaveWriter.Job early, SaveWriter.Job later, SaveWriter.Job fork) throws Exception` |  |
| 2818 | 8 | `private static Set<String> r15EarlierDigests(Game city) throws Exception` |  |
| 2827 | 17 | `private static boolean r15GraphLayerMatches(ReplayCity replay, HistorySave expected) throws Exception` |  |
| 2845 | 6 | `private static String r15Unmarked(Object source)` |  |
| 2852 | 6 | `private static void r15Legacy(GameFiles files, int slot, SaveWriter.Job source) throws IOException` |  |
| 2859 | 4 | `private static void r15Write(GameFiles files, int slot, SaveWriter.Job source) throws Exception` |  |
| 2864 | 7 | `private static boolean r15BytesReachable(GameFiles files, byte[] bytes) throws Exception` |  |
| 2873 | 9 | `private static void r15Cut(SaveWriter.Job job, String phase) throws Exception` | The existing Job's real file boundaries, with no forged disk outcome or completed report. |
| 2883 | 2 | **type** `private record R15Path(GameFiles files, Game city, int slot, Path recording, Map<String, String> recordingB...` |  |
| 2887 | 118 | `private static void r15PathMatrix(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | Each cell starts from a real native source namespace, then takes exactly the named player/write path. |
| 3007 | 35 | `private static void r16MatrixFork(String source, R15Path path, int slot, SaveWriter.Job early, SaveWriter.Job later) throws Exc...` | Prefix proof above is followed by the first real divergent month and a completed player write. |
| 3043 | 23 | `private static void r15EarlierReplay(R15Path path, int earlierSlot, SaveWriter.Job early, SaveWriter.Job later, boolean legacy)...` |  |
| 3067 | 9 | `private static Map<String, String> r15OriginHashes(GameFiles files) throws Exception` |  |
| 3077 | 16 | `private static boolean r15OriginProof(GameFiles files, SaveWriter.Job job, byte[] rawHistory, HistorySave expected) throws Exce...` |  |
| 3094 | 11 | `private static boolean r15ImmutableBundle(GameFiles files, int slot, byte[] save, byte[] history, byte[] map) throws Exception` |  |
| 3106 | 47 | `private static R15Path r15Path(String source, String event, SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 3155 | 73 | `private static void sameOwnerFutureYearChecks(SaveWriter.Job early) throws Exception` | Native snapshots of one city on either side of January cause the annual partner row to be encountered twice. |
| 3230 | 45 | `private static void directHistoryAfterPartialChecks(Game seed) throws Exception` | Reloading a history alone cannot certify the city bytes left by a later partial write. |
| 3277 | 20 | `private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map, SaveWriter.Job clean) throw...` | No load-time state may be needed to protect unsafe destination bytes at the first actual write. |
| 3298 | 10 | `private static boolean rawHistoryKept(GameFiles files, int slot, byte[] history) throws Exception` |  |
| 3309 | 6 | `private static boolean freshOwnPoint(Game city)` |  |
| 3316 | 1 | `private static Path backupOf(Path path)` |  |
| 3319 | 4 | `private static boolean exactFile(Path path, byte[] expected)` | A failed backup premise must fail its assertion, not hide every later regression behind a missing-file exception. |
| 3324 | 5 | `private static boolean backupJsonEquals(Path file, com.google.gson.JsonElement expected)` |  |
| 3330 | 4 | `private static boolean noBackupBundle(GameFiles files, int slot)` |  |
| 3335 | 14 | `private static boolean coherentBackupHistory(GameFiles files, int slot, String expectedDigest) throws Exception` |  |
| 3350 | 3 | `private static boolean hasFutureHistory(Game city)` |  |
| 3354 | 5 | `private static boolean strictlyOrdered(HistorySave history)` |  |
| 3360 | 6 | `private static boolean strictlyOrdered(JsonObject history)` |  |
| 3367 | 4 | `private static boolean autosaveWarning(Game city)` |  |
| 3373 | 135 | `private static void pairIdentityChecks(Game city, byte[] save, byte[] history) throws Exception` | Pair metadata belongs to each write, including two Jobs given the very same deferred snapshot. |
| 3509 | 4 | `private static boolean jobPairMatches(SaveWriter.Job job)` |  |
| 3515 | 48 | `private static void publicHistoryRepairChecks(SaveWriter.Job source) throws Exception` | A public repair drops only its superseded history digest; an accepted conversion still owes its old input. |
| 3564 | 5 | `private static boolean savedPairTokenMatches(GameFiles files, int slot) throws IOException` |  |
| 3571 | 35 | `private static void legacyPairControl(String label, byte[] save, byte[] history, byte[] map, boolean failed) throws Exception` | Ownership and proof of a whole write are separate, including in legacy byte shapes. |
| 3608 | 48 | `private static void numberedPairReopenChecks(Game numberedCity, GameFiles files, String matchedAutosaveWords) throws Exception` | A numbered pair's own mismatch must coexist with the autosave warnings carried in its saved city. |
| 3658 | 87 | `private static void wholeAutosaveReopenChecks(Game city, GameFiles files) throws Exception` | A whole retry must stay repaired when Quit and Resume run before another monthly autosave. |
| 3747 | 56 | `private static void replacedBeforeResultDrainChecks(List<byte[]> seed) throws Exception` | A successful queued U/U result cannot certify the externally replaced V/U disk pair. |
| 3805 | 17 | `private static void interruptedAutosaveChecks(Game city, byte[] save, byte[] history, byte[] map) throws Exception` | Stop the actual Job at its second file boundary, without killing a process or changing a source by hand. |
| 3823 | 112 | `private static void interruptedAutosaveChecks(String label, Game city, byte[] save, byte[] history, byte[] map, int from) throw...` |  |
| 3936 | 1 | **type** `private static final class InterruptedAutosave extends Error` |  |
| 3939 | 22 | `private static void firstAbsentHistoryChecks(Game city) throws Exception` | A first-write history failure cannot promise an older graph or a city backup that never existed. |
| 3963 | 23 | `private static void reopenMixedAutosave(String label, GameFiles files, int cityMonth, int historyMonth) throws Exception` | Reopen the bytes as they stand; no writer report or extra month may manufacture the warning. |
| 3987 | 4 | `private static int lastHistoryMonth(JsonObject history)` |  |
| 3992 | 5 | `private static boolean savedPairWords(String words, int cityMonth, int historyMonth)` |  |
| 3998 | 3 | `private static boolean noHistoryBackupClaim(String words)` |  |
| 4003 | 3 | `private static String liveAutosaveWords(Game city)` | Inspect the condition's words without prescribing whether refusal and partial failure share a notice key. |
| 4007 | 4 | `private static String savedAutosaveWords(GameFiles files, int slot) throws IOException` |  |
| 4012 | 5 | `private static String autosaveWords(List<Notice> notices)` |  |
| 4019 | 42 | `private static void refusedAfterPartialAutosave(Game city, GameFiles files, String direction, String warning) throws Exception` | A refusal cannot repair an older partial bundle, nor erase its warning, even when repeated or restored. |
| 4062 | 5 | `private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed)` |  |
| 4069 | 56 | `private static void stalledOsWriterCheck() throws Exception` | A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. |
| 4127 | 53 | `private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. |
| 4181 | 5 | `private static long cachedWriteLocksUnder(Path folder) throws Exception` |  |
| 4188 | 5 | `private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` |  |
| 4194 | 5 | `private static long permanentWriteLockFiles(Path folder) throws IOException` |  |
| 4201 | 97 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 4299 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 4308 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 4314 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 4325 | 3 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 4329 | 51 | `private static void withReadOnlySource(GameFiles files, int slot, Run action) throws Exception` |  |
| 4381 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 4388 | 9 | `private static Map<Path, String> originalHashes(GameFiles files) throws Exception` | Read-only operations must preserve the exact inventory already created by earlier real writes. |
| 4399 | 6 | `private static long rawOriginalCount(GameFiles files) throws IOException` | Raw source inventory is separate from the forced current-schema interpretations that also end in .original. |
| 4407 | 3 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Integer, DataSave> sources) throws Exception` | Exact native archive names and hashes, including the accepted prefix and every full converted source. |
| 4411 | 27 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Path, String> baseline, Map<Integer, DataSave> sources) throws...` |  |
| 4440 | 7 | `private static String nativeHistoryHash(HistorySave history) throws Exception` | The complete current-schema bytes, retaining every identifier and every figure. |
| 4448 | 74 | `private static void nativeFixtures() throws Exception` |  |
| 4524 | 20 | `private static void legacyIdentityChecks(GameFiles files, Game loaded, byte[] save, byte[] history, String label) throws Exception` | The same unmarked founding gets one identity before any source write, then retains it through Save As. |
| 4546 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 4601 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 4609 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 4666 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 4674 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 4679 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 4680 | 12 | `private static JsonObject stackState(Game city)` |  |
| 4694 | 46 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 4742 | 128 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 4872 | 77 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 4951 | 13 | `private static void foldedCoverageChecks(HistorySave nativeHistory)` | Native folded width, expanded months and a real gap distinguish coverage from physical point count. |
| 4966 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 5031 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 5035 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 5043 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 5048 | 15 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 5065 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 5102 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 5154 | 54 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 5210 | 84 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 5295 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 5311 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 5328 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 5333 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 5338 | 6 | `private static boolean audited(Game city)` |  |
| 5346 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 5358 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 5385 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 5401 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 5404 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 5407 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 5410 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 5413 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 5414 | 1 | **type** `private interface Action<T>` |  |
| 5414 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 5415 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 5421 | 1 | **type** `private interface Run` |  |
| 5421 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 5422 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

