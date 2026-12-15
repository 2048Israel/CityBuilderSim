# SaveCompatibilityCheck.java - 5,030 lines · 167 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (269), [Game](Game.md) (262), [SaveWriter](SaveWriter.md) (129), [HistorySave](HistorySave.md) (80), [SaveConversions](SaveConversions.md) (59), [ReplayCheck](ReplayCheck.md) (54), [Recording](Recording.md) (40), [DataSave](DataSave.md) (36), [GameVersion](GameVersion.md) (25), [Alerts](Alerts.md) (25), [Currency](Currency.md) (24), [SavedTimeline](SavedTimeline.md) (19), [HistoryInstallFailure](HistoryInstallFailure.md) (16), [Notice](Notice.md) (16), [ReplayCity](ReplayCity.md) (16), [SavedHistory](SavedHistory.md) (15), [CityMap](CityMap.md) (14), [SavedGenerations](SavedGenerations.md) (14), [SaveHeader](SaveHeader.md) (11), [ReplayGraphs](ReplayGraphs.md) (8), [TaxPolicy](TaxPolicy.md) (7), [SaveFileCheck](SaveFileCheck.md) (7), [LongPlaytest](LongPlaytest.md) (6), [Rollover](Rollover.md) (4), [PartnerTrade](PartnerTrade.md) (4), [HousingRecipe](HousingRecipe.md) (4), [CityCalendar](CityCalendar.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [Auction](Auction.md) (2), [BuildingManager](BuildingManager.md) (2)... and 12 more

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
| 810 | `private final long pauseMillis` |  |
| 811 | `private int attempts, acquired` |  |
| 812 | `private long pausedNanos` |  |
| 1512 | `int auditedCloses` |  |
| 1513 | `boolean everyClose` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 4993 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 46 | 1 | `private SaveCompatibilityCheck()` |  |
| 48 | 4 | `private static void check(String label, boolean passed)` |  |
| 53 | 7 | `public static void main(String[] args) throws Exception` |  |
| 62 | 16 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 79 | 183 | `private static void rawChainChecks() throws Exception` |  |
| 264 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 286 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 292 | 118 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 412 | 41 | `private static void convertedAutosaveOriginalChecks(byte[] save, byte[] history, byte[] map, int from, Game converted) throws E...` | Converted autosave preserves the accepted bundle without creating an intermediate original generation. |
| 455 | 83 | `private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from...` | Keeping one converted city never grants permission to overwrite another old city arriving in that slot. |
| 540 | 46 | `private static void absentSidecarArrivalChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from)...` | A missing sidecar is part of the accepted generation: a late file cannot silently become disposable. |
| 587 | 6 | `private static boolean noBundleWriteArtifacts(GameFiles files)` |  |
| 595 | 89 | `private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from) throw...` | Every instance and process shares the same slot boundary through preservation, Body and final replacement. |
| 685 | 5 | `private static void awaitWriterLatch(CountDownLatch latch) throws IOException` |  |
| 691 | 8 | `private static void joinWriter(Thread thread) throws InterruptedException` |  |
| 701 | 37 | `private static void stalledWriterChecks() throws Exception` | A stopped writer must return a busy result promptly even if its slot's owner never makes progress. |
| 740 | 67 | `private static void delayedFreeLockChecks() throws Exception` | Setup time may exhaust the contention budget without either lock ever having been busy. |
| 809 | 25 | **type** `private static final class SetupDelayLock extends ReentrantLock` | Both acquisition forms pause after success, so an immediate-first implementation exercises the same setup delay. |
| 814 | 1 | `SetupDelayLock(long pauseMillis)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 816 | 1 | `public boolean tryLock()` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 818 | 4 | `public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 823 | 10 | `private boolean afterAcquire(boolean locked)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 836 | 124 | `private static void busyAutosaveChecks(Game city, GameFiles files) throws Exception` | A refused outer Job never reaches any of its three writes; its actual autosave report must say so. |
| 962 | 68 | `private static void futureHistoryContinuationChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Continuing a city behind its graphs must never append a smaller month after their future. |
| 1032 | 107 | `private static void sameMonthDifferentCityChecks(Game laterCity, SaveWriter.Job earlierCity) throws Exception` | Alternate timelines of one founding retain ownership while still requiring a complete matching pair. |
| 1141 | 110 | `private static void foreignHistoryEconomyChecks() throws Exception` | Foreign graphs must never become the running city's permanent economic memory. |
| 1253 | 56 | `private static void recordedHistoryRecoveryChecks(GameFiles files, Game b, SaveWriter.Job a, byte[] recordedB, String recordedD...` | Resume must recover B's own complete recording before a short fresh history can erase it. |
| 1310 | 4 | `private static boolean exactEitherGeneration(Path path, byte[] expected) throws IOException` |  |
| 1315 | 5 | `private static boolean exactRetainedHistory(Path path, byte[] expected) throws Exception` |  |
| 1322 | 10 | `private static boolean recordedCheckpointKept(Path path, HistorySave expected, int prefixMonth, String prefixDigest) throws Exc...` | Either complete native checkpoint may carry the extra month; every original observation must remain exact. |
| 1334 | 7 | `private static void earlierHistoryChecks(String label, Game city, String expected) throws Exception` | Opening the reachable separate graph source must preserve every observation without changing accepted model history. |
| 1343 | 22 | `private static void slotHistoryCoverageChecks(SaveWriter.Job source) throws Exception` | Direct slot writes have no deliberate rewind authority and cannot destroy the only complete owned generation. |
| 1367 | 41 | `private static void recordedOverlayChecks(Path sourceFolder, SaveWriter.Job a, int month) throws Exception` | Exercise the actual G layer's model read: foreign raw master rows must stay outside its population and GDP lines. |
| 1410 | 6 | `private static boolean independentCityIds(JsonObject a, JsonObject b)` | Native foundings mint different stable identities without fixture stamping. |
| 1418 | 10 | `private static boolean recordsOwnMonth(Game city, HistorySave own)` | A native recorder supplies the game's own rounding; the fixture never reconstructs a history formula. |
| 1431 | 47 | `private static void r15Regressions(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | SAVE1 R15: native observations are shared by the six regressions and the path table. |
| 1480 | 15 | `private static void r16Regressions(SaveWriter.Job early, GameFiles forkFiles) throws Exception` | Real native writes exercise stale windows, lost sidecars and a selected rotating backup. |
| 1496 | 4 | `private static void r16Diverge(Game city)` |  |
| 1501 | 8 | `private static boolean r16Months(Game city, int through) throws Exception` |  |
| 1511 | 10 | **type** `private static final class R17AuditedGame extends Game` | Observe the real skip's audit at every close, after the model has struck it. |
| 1514 | 1 | `R17AuditedGame(GameFiles files)` _(in SaveCompatibilityCheck.R17AuditedGame)_ |  |
| 1515 | 5 | `public void recordMonth()` _(in SaveCompatibilityCheck.R17AuditedGame)_ |  |
| 1523 | 47 | `private static void r17BackupBundle(SaveWriter.Job early) throws Exception` | Resume, three clock turns and one actual skip must rotate one complete return point. |
| 1572 | 36 | `private static void r17ExactShortPair(SaveWriter.Job early) throws Exception` | A complete short native pair outranks a longer ancestor brought in through another slot. |
| 1610 | 59 | `private static void r17ResumeQuit(SaveWriter.Job early) throws Exception` | Reopening the latest whole city is a continuation even when Quit writes at that same month. |
| 1671 | 7 | `private static List<Path> r17HeadFiles(GameFiles files) throws IOException` | Find the registry files the real writer created, without reconstructing its private key. |
| 1680 | 6 | `private static SaveWriter.Job r17IndependentPair(GameFiles files, int slot, SaveWriter.Job source)` | Keep each deliberately damaged authority independent of the live A19 seed and the other IO controls. |
| 1688 | 61 | `private static void r17UnrelatedJournalFailure(SaveWriter.Job early) throws Exception` | A damaged unrelated backup journal is evidence uncertainty, never a reason to reject valid native source bytes. |
| 1751 | 42 | `private static void r17UnreadableSourceHead(SaveWriter.Job early) throws Exception` | A source registry is optional evidence, even when its exact existing file cannot be read by the OS. |
| 1795 | 37 | `private static void r17RootLockObstruction(SaveWriter.Job early) throws Exception` | Save storage needs the writable save folder, even if an obsolete root-level lock path is unusable. |
| 1834 | 31 | `private static void r17AfterCitySwap(Game a, GameFiles files) throws Exception` | Reuse the live A20: a second same-month publication has new physical bytes and a genuinely pending head. |
| 1867 | 161 | `private static void r17PendingRestore(GameFiles pubSource) throws Exception` | The first A20 publication has one exclusive full history; restore its real backup members in a managed clone. |
| 2029 | 5 | `private static boolean r17ExactHeads(Map<Path, String> expected) throws IOException` |  |
| 2035 | 39 | `private static void r16InterruptedSameMonth(SaveWriter.Job early) throws Exception` |  |
| 2075 | 36 | `private static void r16ConcurrentWindows(SaveWriter.Job early) throws Exception` |  |
| 2112 | 4 | `private static boolean r16ForkedAt(String ancestor, int cutoff, DataSave written)` |  |
| 2117 | 34 | `private static void r16CityOnlyRestore(String kind, GameFiles source, int sourceSlot) throws Exception` |  |
| 2152 | 15 | `private static boolean r16OwnOrigin(GameFiles files, DataSave city, HistorySave expected) throws Exception` |  |
| 2168 | 73 | `private static void r16SelectedBackupRotation(SaveWriter.Job early) throws Exception` |  |
| 2242 | 16 | `private static void r15LegacyInterrupted(SaveWriter.Job source) throws Exception` |  |
| 2260 | 72 | `private static void convertedFirstCityInterruptedChecks(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | The city can be native while the first converted history replacement is still owed. |
| 2333 | 33 | `private static void r15UnrelatedAutosaveWarning(SaveWriter.Job source) throws Exception` |  |
| 2367 | 21 | `private static void r15EarlierLegacyRecording(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 2389 | 37 | `private static void r15NumberedWarning(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 2428 | 6 | `private static boolean r15StandingPair(Game city, Notice.SaveContext context, String exactWords)` | Scoped failure words survive saves until a complete read proves that particular founding and target. |
| 2435 | 20 | `private static void r15AllEarlier(SaveWriter.Job early, SaveWriter.Job later, SaveWriter.Job fork) throws Exception` |  |
| 2456 | 8 | `private static Set<String> r15EarlierDigests(Game city) throws Exception` |  |
| 2465 | 17 | `private static boolean r15GraphLayerMatches(ReplayCity replay, HistorySave expected) throws Exception` |  |
| 2483 | 6 | `private static String r15Unmarked(Object source)` |  |
| 2490 | 6 | `private static void r15Legacy(GameFiles files, int slot, SaveWriter.Job source) throws IOException` |  |
| 2497 | 4 | `private static void r15Write(GameFiles files, int slot, SaveWriter.Job source) throws Exception` |  |
| 2502 | 7 | `private static boolean r15BytesReachable(GameFiles files, byte[] bytes) throws Exception` |  |
| 2511 | 9 | `private static void r15Cut(SaveWriter.Job job, String phase) throws Exception` | The existing Job's real file boundaries, with no forged disk outcome or completed report. |
| 2521 | 2 | **type** `private record R15Path(GameFiles files, Game city, int slot, Path recording, Map<String, String> recordingB...` |  |
| 2525 | 118 | `private static void r15PathMatrix(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | Each cell starts from a real native source namespace, then takes exactly the named player/write path. |
| 2645 | 35 | `private static void r16MatrixFork(String source, R15Path path, int slot, SaveWriter.Job early, SaveWriter.Job later) throws Exc...` | Prefix proof above is followed by the first real divergent month and a completed player write. |
| 2681 | 23 | `private static void r15EarlierReplay(R15Path path, int earlierSlot, SaveWriter.Job early, SaveWriter.Job later, boolean legacy)...` |  |
| 2705 | 9 | `private static Map<String, String> r15OriginHashes(GameFiles files) throws Exception` |  |
| 2715 | 16 | `private static boolean r15OriginProof(GameFiles files, SaveWriter.Job job, byte[] rawHistory, HistorySave expected) throws Exce...` |  |
| 2732 | 11 | `private static boolean r15ImmutableBundle(GameFiles files, int slot, byte[] save, byte[] history, byte[] map) throws Exception` |  |
| 2744 | 43 | `private static R15Path r15Path(String source, String event, SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 2789 | 56 | `private static void sameOwnerFutureYearChecks(Game owner, SaveWriter.Job early) throws Exception` | Native snapshots of one city on either side of January cause the annual partner row to be encountered twice. |
| 2847 | 45 | `private static void directHistoryAfterPartialChecks(Game seed) throws Exception` | Reloading a history alone cannot certify the city bytes left by a later partial write. |
| 2894 | 20 | `private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map, SaveWriter.Job clean) throw...` | No load-time state may be needed to protect unsafe destination bytes at the first actual write. |
| 2915 | 10 | `private static boolean rawHistoryKept(GameFiles files, int slot, byte[] history) throws Exception` |  |
| 2926 | 6 | `private static boolean freshOwnPoint(Game city)` |  |
| 2933 | 1 | `private static Path backupOf(Path path)` |  |
| 2936 | 4 | `private static boolean exactFile(Path path, byte[] expected)` | A failed backup premise must fail its assertion, not hide every later regression behind a missing-file exception. |
| 2941 | 5 | `private static boolean backupJsonEquals(Path file, com.google.gson.JsonElement expected)` |  |
| 2947 | 4 | `private static boolean noBackupBundle(GameFiles files, int slot)` |  |
| 2952 | 14 | `private static boolean coherentBackupHistory(GameFiles files, int slot, String expectedDigest) throws Exception` |  |
| 2967 | 3 | `private static boolean hasFutureHistory(Game city)` |  |
| 2971 | 5 | `private static boolean strictlyOrdered(HistorySave history)` |  |
| 2977 | 6 | `private static boolean strictlyOrdered(JsonObject history)` |  |
| 2984 | 4 | `private static boolean autosaveWarning(Game city)` |  |
| 2990 | 124 | `private static void pairIdentityChecks(Game city, byte[] save, byte[] history) throws Exception` | Pair metadata belongs to each write, including two Jobs given the very same deferred snapshot. |
| 3115 | 4 | `private static boolean jobPairMatches(SaveWriter.Job job)` |  |
| 3121 | 46 | `private static void publicHistoryRepairChecks(SaveWriter.Job source) throws Exception` | A public repair drops only its superseded history digest; an accepted conversion still owes its old input. |
| 3168 | 5 | `private static boolean savedPairTokenMatches(GameFiles files, int slot) throws IOException` |  |
| 3175 | 39 | `private static void legacyPairControl(String label, byte[] save, byte[] history, byte[] map, boolean failed, HistorySave ownPre...` | Ownership and proof of a whole write are separate, including in legacy byte shapes. |
| 3216 | 48 | `private static void numberedPairReopenChecks(Game numberedCity, GameFiles files, String matchedAutosaveWords) throws Exception` | A numbered pair's own mismatch must coexist with the autosave warnings carried in its saved city. |
| 3266 | 87 | `private static void wholeAutosaveReopenChecks(Game city, GameFiles files) throws Exception` | A whole retry must stay repaired when Quit and Resume run before another monthly autosave. |
| 3355 | 56 | `private static void replacedBeforeResultDrainChecks(List<byte[]> seed) throws Exception` | A successful queued U/U result cannot certify the externally replaced V/U disk pair. |
| 3413 | 17 | `private static void interruptedAutosaveChecks(Game city, byte[] save, byte[] history, byte[] map) throws Exception` | Stop the actual Job at its second file boundary, without killing a process or changing a source by hand. |
| 3431 | 109 | `private static void interruptedAutosaveChecks(String label, Game city, byte[] save, byte[] history, byte[] map, int from) throw...` |  |
| 3541 | 1 | **type** `private static final class InterruptedAutosave extends Error` |  |
| 3544 | 22 | `private static void firstAbsentHistoryChecks(Game city) throws Exception` | A first-write history failure cannot promise an older graph or a city backup that never existed. |
| 3568 | 23 | `private static void reopenMixedAutosave(String label, GameFiles files, int cityMonth, int historyMonth) throws Exception` | Reopen the bytes as they stand; no writer report or extra month may manufacture the warning. |
| 3592 | 4 | `private static int lastHistoryMonth(JsonObject history)` |  |
| 3597 | 5 | `private static boolean savedPairWords(String words, int cityMonth, int historyMonth)` |  |
| 3603 | 3 | `private static boolean noHistoryBackupClaim(String words)` |  |
| 3608 | 3 | `private static String liveAutosaveWords(Game city)` | Inspect the condition's words without prescribing whether refusal and partial failure share a notice key. |
| 3612 | 4 | `private static String savedAutosaveWords(GameFiles files, int slot) throws IOException` |  |
| 3617 | 5 | `private static String autosaveWords(List<Notice> notices)` |  |
| 3624 | 42 | `private static void refusedAfterPartialAutosave(Game city, GameFiles files, String direction, String warning) throws Exception` | A refusal cannot repair an older partial bundle, nor erase its warning, even when repeated or restored. |
| 3667 | 5 | `private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed)` |  |
| 3674 | 56 | `private static void stalledOsWriterCheck() throws Exception` | A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. |
| 3732 | 53 | `private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. |
| 3786 | 5 | `private static long cachedWriteLocksUnder(Path folder) throws Exception` |  |
| 3793 | 5 | `private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` |  |
| 3799 | 5 | `private static long permanentWriteLockFiles(Path folder) throws IOException` |  |
| 3806 | 97 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 3904 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 3913 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 3919 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 3930 | 3 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 3934 | 51 | `private static void withReadOnlySource(GameFiles files, int slot, Run action) throws Exception` |  |
| 3986 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 3993 | 9 | `private static Map<Path, String> originalHashes(GameFiles files) throws Exception` | Read-only operations must preserve the exact inventory already created by earlier real writes. |
| 4004 | 6 | `private static long rawOriginalCount(GameFiles files) throws IOException` | Raw source inventory is separate from the forced current-schema interpretations that also end in .original. |
| 4012 | 3 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Integer, DataSave> sources) throws Exception` | Exact native archive names and hashes, including the accepted prefix and every full converted source. |
| 4016 | 27 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Path, String> baseline, Map<Integer, DataSave> sources) throws...` |  |
| 4045 | 7 | `private static String nativeHistoryHash(HistorySave history) throws Exception` | The complete current-schema bytes, retaining every identifier and every figure. |
| 4053 | 74 | `private static void nativeFixtures() throws Exception` |  |
| 4129 | 20 | `private static void legacyIdentityChecks(GameFiles files, Game loaded, byte[] save, byte[] history, String label) throws Exception` | The same unmarked founding gets one identity before any source write, then retains it through Save As. |
| 4151 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 4206 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 4214 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 4271 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 4279 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 4284 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 4285 | 12 | `private static JsonObject stackState(Game city)` |  |
| 4299 | 46 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 4347 | 128 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 4477 | 77 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 4556 | 13 | `private static void foldedCoverageChecks(HistorySave nativeHistory)` | Native folded width, expanded months and a real gap distinguish coverage from physical point count. |
| 4571 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 4636 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 4640 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 4648 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 4653 | 15 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 4670 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 4707 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 4759 | 54 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 4815 | 84 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 4900 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 4916 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 4933 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 4938 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 4943 | 6 | `private static boolean audited(Game city)` |  |
| 4951 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 4963 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 4990 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 5006 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 5009 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 5012 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 5015 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 5018 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 5019 | 1 | **type** `private interface Action<T>` |  |
| 5019 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 5020 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 5026 | 1 | **type** `private interface Run` |  |
| 5026 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 5027 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

