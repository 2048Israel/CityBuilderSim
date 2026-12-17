# SaveCompatibilityCheck.java - 6,658 lines · 214 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (340), [Game](Game.md) (335), [SaveWriter](SaveWriter.md) (147), [HistorySave](HistorySave.md) (122), [ReplayCheck](ReplayCheck.md) (96), [DataSave](DataSave.md) (77), [SaveConversions](SaveConversions.md) (60), [SavedTimeline](SavedTimeline.md) (58), [Recording](Recording.md) (46), [SavedHistory](SavedHistory.md) (31), [GameVersion](GameVersion.md) (25), [Notice](Notice.md) (25), [Alerts](Alerts.md) (25), [Currency](Currency.md) (24), [OptionalReads](OptionalReads.md) (22), [CityMap](CityMap.md) (20), [Rollover](Rollover.md) (20), [YearBook](YearBook.md) (18), [SavedGenerations](SavedGenerations.md) (17), [HistoryInstallFailure](HistoryInstallFailure.md) (16), [ReplayCity](ReplayCity.md) (16), [TreasuryFund](TreasuryFund.md) (15), [SaveFileCheck](SaveFileCheck.md) (14), [SaveHeader](SaveHeader.md) (11), [TaxPolicy](TaxPolicy.md) (9), [TempDirs](TempDirs.md) (9), [CallTree](CallTree.md) (9), [ReplayGraphs](ReplayGraphs.md) (8), [Equity](Equity.md) (8), [FundView](FundView.md) (8)... and 23 more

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
| 922 | `private final long pauseMillis` |  |
| 923 | `private int attempts, acquired` |  |
| 924 | `private long pausedNanos` |  |
| 1629 | `int auditedCloses` |  |
| 1630 | `boolean everyClose` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 6621 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 46 | 1 | `private SaveCompatibilityCheck()` |  |
| 48 | 4 | `private static void check(String label, boolean passed)` |  |
| 53 | 7 | `public static void main(String[] args) throws Exception` |  |
| 62 | 22 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 85 | 49 | `private static void r19OptionalReadBoundary() throws Exception` |  |
| 135 | 46 | `private static void r19WriterResourceCompletion() throws Exception` |  |
| 182 | 189 | `private static void rawChainChecks() throws Exception` |  |
| 373 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 395 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 401 | 118 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 521 | 44 | `private static void convertedAutosaveOriginalChecks(byte[] save, byte[] history, byte[] map, int from, Game converted) throws E...` | Converted autosave preserves the accepted bundle without creating an intermediate original generation. |
| 567 | 83 | `private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from...` | Keeping one converted city never grants permission to overwrite another old city arriving in that slot. |
| 652 | 46 | `private static void absentSidecarArrivalChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from)...` | A missing sidecar is part of the accepted generation: a late file cannot silently become disposable. |
| 699 | 6 | `private static boolean noBundleWriteArtifacts(GameFiles files)` |  |
| 707 | 89 | `private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from) throw...` | Every instance and process shares the same slot boundary through preservation, Body and final replacement. |
| 797 | 5 | `private static void awaitWriterLatch(CountDownLatch latch) throws IOException` |  |
| 803 | 8 | `private static void joinWriter(Thread thread) throws InterruptedException` |  |
| 813 | 37 | `private static void stalledWriterChecks() throws Exception` | A stopped writer must return a busy result promptly even if its slot's owner never makes progress. |
| 852 | 67 | `private static void delayedFreeLockChecks() throws Exception` | Setup time may exhaust the contention budget without either lock ever having been busy. |
| 921 | 25 | **type** `private static final class SetupDelayLock extends ReentrantLock` | Both acquisition forms pause after success, so an immediate-first implementation exercises the same setup delay. |
| 926 | 1 | `SetupDelayLock(long pauseMillis)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 928 | 1 | `public boolean tryLock()` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 930 | 4 | `public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 935 | 10 | `private boolean afterAcquire(boolean locked)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 948 | 124 | `private static void busyAutosaveChecks(Game city, GameFiles files) throws Exception` | A refused outer Job never reaches any of its three writes; its actual autosave report must say so. |
| 1074 | 74 | `private static void futureHistoryContinuationChecks(byte[] save, byte[] acceptedHistory, byte[] history, byte[] map) throws Exc...` | Continuing a city behind its graphs must never append a smaller month after their future. |
| 1150 | 107 | `private static void sameMonthDifferentCityChecks(Game laterCity, SaveWriter.Job earlierCity) throws Exception` | Alternate timelines of one founding retain ownership while still requiring a complete matching pair. |
| 1259 | 110 | `private static void foreignHistoryEconomyChecks() throws Exception` | Foreign graphs must never become the running city's permanent economic memory. |
| 1371 | 56 | `private static void recordedHistoryRecoveryChecks(GameFiles files, Game b, SaveWriter.Job a, byte[] recordedB, String recordedD...` | Resume must recover B's own complete recording before a short fresh history can erase it. |
| 1428 | 4 | `private static boolean exactEitherGeneration(Path path, byte[] expected) throws IOException` |  |
| 1433 | 5 | `private static boolean exactRetainedHistory(Path path, byte[] expected) throws Exception` |  |
| 1440 | 10 | `private static boolean recordedCheckpointKept(Path path, HistorySave expected, int prefixMonth, String prefixDigest) throws Exc...` | Either complete native checkpoint may carry the extra month; every original observation must remain exact. |
| 1452 | 7 | `private static void earlierHistoryChecks(String label, Game city, String expected) throws Exception` | Opening the reachable separate graph source must preserve every observation without changing accepted model history. |
| 1461 | 22 | `private static void slotHistoryCoverageChecks(SaveWriter.Job source) throws Exception` | Direct slot writes have no deliberate rewind authority and cannot destroy the only complete owned generation. |
| 1485 | 41 | `private static void recordedOverlayChecks(Path sourceFolder, SaveWriter.Job a, int month) throws Exception` | Exercise the actual G layer's model read: foreign raw master rows must stay outside its population and GDP lines. |
| 1528 | 6 | `private static boolean independentCityIds(JsonObject a, JsonObject b)` | Native foundings mint different stable identities without fixture stamping. |
| 1536 | 10 | `private static boolean recordsOwnMonth(Game city, HistorySave own)` | A native recorder supplies the game's own rounding; the fixture never reconstructs a history formula. |
| 1549 | 47 | `private static void r15Regressions(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | SAVE1 R15: native observations are shared by the six regressions and the path table. |
| 1598 | 14 | `private static void r16Regressions(SaveWriter.Job early, GameFiles forkFiles) throws Exception` | Real native writes exercise stale windows, lost sidecars and a selected rotating backup. |
| 1613 | 4 | `private static void r16Diverge(Game city)` |  |
| 1618 | 8 | `private static boolean r16Months(Game city, int through) throws Exception` |  |
| 1628 | 10 | **type** `private static final class R17AuditedGame extends Game` | Observe the real skip's audit at every close, after the model has struck it. |
| 1631 | 1 | `R17AuditedGame(GameFiles files)` _(in SaveCompatibilityCheck.R17AuditedGame)_ |  |
| 1632 | 5 | `public void recordMonth()` _(in SaveCompatibilityCheck.R17AuditedGame)_ |  |
| 1640 | 47 | `private static void r17BackupBundle(SaveWriter.Job early) throws Exception` | Resume, three clock turns and one actual skip must rotate one complete return point. |
| 1689 | 71 | `private static void r17ExactShortPair(SaveWriter.Job early) throws Exception` | A complete short native pair outranks a longer ancestor brought in through another slot. |
| 1762 | 139 | `private static void r18CopiedFolderRestore(SaveWriter.Job early) throws Exception` | Two physical copies can independently advance one formerly latest generation without sharing their heads. |
| 1903 | 7 | `private static void r19Case(String label, Run action)` | An expected red in one real OS condition must not prevent the other conditions from running. |
| 1912 | 60 | `private static void r19PhysicalAliases(SaveWriter.Job early) throws Exception` | Exercise an actual linked app-data parent, including a live save whose entire target suffix is missing. |
| 1973 | 14 | `private static boolean r19DirectoryAlias(Path alias, Path real) throws Exception` |  |
| 1989 | 71 | `private static void r19SamePathRestore(SaveWriter.Job early) throws Exception` | Restoring every local marker at the same pathname cannot certify continuation of a different played future. |
| 2061 | 10 | `private static void r19RestoredPrefix(String phase, Game city, JsonObject expectedCity, HistorySave prefix) throws Exception` |  |
| 2073 | 111 | `private static void r19MovedOrigin(SaveWriter.Job early) throws Exception` | An exact owned live native pair survives loss of its one old origin file, for both public write actions. |
| 2186 | 72 | `private static void r20MalformedBackup(SaveWriter.Job early) throws Exception` | Only the old backup's numeric observations are damaged; the latest native city remains playable. |
| 2260 | 48 | `private static void r19UnreadableBackup(GameFiles healthy) throws Exception` | Freeze all three optional backup members and every journal/bundle while the kernel denies history reads. |
| 2309 | 11 | `private static Map<String, String> r19BackupInventory(GameFiles files) throws Exception` |  |
| 2322 | 73 | `private static void r19GapMoney(GameFiles source, List<Double> savedRing) throws Exception` | The real R18 restored B22/H19 gap reaches December and January without inventing its missing closes. |
| 2397 | 13 | `private static double[] r19Calendar(HistorySave history, String key, int through, int count)` | Independent fixture oracle: actual axis intervals, never the last N stored rows or a new production API. |
| 2411 | 5 | `private static boolean r19SameWindow(double[] actual, double[] expected)` |  |
| 2418 | 10 | `private static double r19OutputYear(HistorySave history, int through, boolean real)` | This year's graph requires twelve genuinely represented dates; an absent date is not zero GDP. |
| 2430 | 20 | `private static double r19WorstProvisions(HistorySave history)` | The existing folded-year candidates, then actual twelve-calendar-month sums in the monthly tail. |
| 2451 | 9 | `private static double r19CashSurplus(HistorySave history, int through, int count, boolean operating)` |  |
| 2461 | 11 | `private static double r19Spending(HistorySave history, int through)` |  |
| 2473 | 1 | `private static double r19Recorded(double value)` |  |
| 2475 | 4 | `private static boolean r19Same(double actual, double expected)` |  |
| 2480 | 27 | `private static void r19MoneyReaders(Game city)` |  |
| 2508 | 36 | `private static void r19MoneyDisplays(Game city)` |  |
| 2545 | 8 | `private static void r18CopyFolder(GameFiles source, GameFiles destination) throws IOException` |  |
| 2555 | 5 | `private static boolean r18OwnRowsAfter(HistorySave actual, HistorySave expected, int after)` | Compare every monthly numeric series that recovery actually made available; absent observations stay absent. |
| 2562 | 27 | `private static void r18RestoredComponents(String phase, Game actual, JsonObject city, HistorySave history)` | Print components of the unchanged exact-city and complete-series requirements when a restore differs. |
| 2590 | 24 | `private static boolean r18OwnRows(JsonObject actual, JsonObject expected, List<Integer> axis, List<Integer> ownAxis, int after)` |  |
| 2616 | 10 | `private static JsonObject r18CityFigures(Game city)` | Optional graph availability cannot change the city's saved figures, buildings, policy or accounts. |
| 2628 | 64 | `private static void r17ResumeQuit(SaveWriter.Job early) throws Exception` | Reopening the latest whole city is a continuation even when Quit writes at that same month. |
| 2694 | 7 | `private static List<Path> r17HeadFiles(GameFiles files) throws IOException` | Find the registry files the real writer created, without reconstructing its private key. |
| 2703 | 6 | `private static SaveWriter.Job r17IndependentPair(GameFiles files, int slot, SaveWriter.Job source)` | Keep each deliberately damaged authority independent of the live A19 seed and the other IO controls. |
| 2711 | 75 | `private static void r17UnrelatedJournalFailure(SaveWriter.Job early) throws Exception` | A damaged unrelated backup journal is evidence uncertainty, never a reason to reject valid native source bytes. |
| 2788 | 15 | `private static JsonObject withoutGraphAvailability(com.google.gson.JsonElement city, Notice.SaveContext context)` | Only the separately asserted backup availability notice for this exact source can change. |
| 2805 | 42 | `private static void r17UnreadableSourceHead(SaveWriter.Job early) throws Exception` | A source registry is optional evidence, even when its exact existing file cannot be read by the OS. |
| 2849 | 37 | `private static void r17RootLockObstruction(SaveWriter.Job early) throws Exception` | Save storage needs the writable save folder, even if an obsolete root-level lock path is unusable. |
| 2888 | 31 | `private static void r17AfterCitySwap(Game a, GameFiles files) throws Exception` | Reuse the live A20: a second same-month publication has new physical bytes and a genuinely pending head. |
| 2921 | 173 | `private static void r17PendingRestore(GameFiles pubSource) throws Exception` | The first A20 publication has one exclusive full history; restore its real backup members in a managed clone. |
| 3095 | 5 | `private static boolean r17ExactHeads(Map<Path, String> expected) throws IOException` |  |
| 3101 | 8 | `private static boolean r17ConservedHeads(Map<Path, String> expected) throws IOException` |  |
| 3111 | 45 | `private static void r19PendingMetadataCopyFailure(GameFiles source, SaveWriter.Job early, boolean restored) throws Exception` | An actual directory obstruction refuses the optional metadata copy, not the independent native pair. |
| 3157 | 39 | `private static void r16InterruptedSameMonth(SaveWriter.Job early) throws Exception` |  |
| 3197 | 36 | `private static void r16ConcurrentWindows(SaveWriter.Job early) throws Exception` |  |
| 3234 | 4 | `private static boolean r16ForkedAt(String ancestor, int cutoff, DataSave written)` |  |
| 3239 | 34 | `private static void r16CityOnlyRestore(String kind, GameFiles source, int sourceSlot) throws Exception` |  |
| 3274 | 15 | `private static boolean r16OwnOrigin(GameFiles files, DataSave city, HistorySave expected) throws Exception` |  |
| 3290 | 75 | `private static void r16SelectedBackupRotation(SaveWriter.Job early) throws Exception` |  |
| 3367 | 45 | `private static void r18OptionalGraphsWithoutTemp(GameFiles files, HistorySave own19, byte[] history22, byte[] history21) throws...` | A real OS failure to allocate optional graph pins cannot make an intact native city unloadable. |
| 3413 | 16 | `private static void r15LegacyInterrupted(SaveWriter.Job source) throws Exception` |  |
| 3431 | 72 | `private static void convertedFirstCityInterruptedChecks(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | The city can be native while the first converted history replacement is still owed. |
| 3504 | 33 | `private static void r15UnrelatedAutosaveWarning(SaveWriter.Job source) throws Exception` |  |
| 3538 | 21 | `private static void r15EarlierLegacyRecording(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 3560 | 56 | `private static void r15NumberedWarning(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 3618 | 6 | `private static boolean r15StandingPair(Game city, Notice.SaveContext context, String exactWords)` | Scoped failure words survive saves until a complete read proves that particular founding and target. |
| 3625 | 20 | `private static void r15AllEarlier(SaveWriter.Job early, SaveWriter.Job later, SaveWriter.Job fork) throws Exception` |  |
| 3646 | 8 | `private static Set<String> r15EarlierDigests(Game city) throws Exception` |  |
| 3655 | 17 | `private static boolean r15GraphLayerMatches(ReplayCity replay, HistorySave expected) throws Exception` |  |
| 3673 | 6 | `private static String r15Unmarked(Object source)` |  |
| 3680 | 6 | `private static void r15Legacy(GameFiles files, int slot, SaveWriter.Job source) throws IOException` |  |
| 3687 | 4 | `private static void r15Write(GameFiles files, int slot, SaveWriter.Job source) throws Exception` |  |
| 3692 | 7 | `private static boolean r15BytesReachable(GameFiles files, byte[] bytes) throws Exception` |  |
| 3701 | 9 | `private static void r15Cut(SaveWriter.Job job, String phase) throws Exception` | The existing Job's real file boundaries, with no forged disk outcome or completed report. |
| 3711 | 1 | **type** `private record R15Successor(Path authority, Path physicalCity, Path recording, SavedTimeline.Loaded loaded)` |  |
| 3712 | 2 | **type** `private record R15Path(GameFiles files, Game city, int slot, Path recording, Map<String, String> recordingB...` |  |
| 3716 | 118 | `private static void r15PathMatrix(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | Each cell starts from a real native source namespace, then takes exactly the named player/write path. |
| 3836 | 46 | `private static void r16MatrixFork(String source, R15Path path, int slot, SaveWriter.Job early, SaveWriter.Job later) throws Exc...` | Prefix proof above is followed by the first real divergent month and a completed player write. |
| 3883 | 23 | `private static void r15EarlierReplay(R15Path path, int earlierSlot, SaveWriter.Job early, SaveWriter.Job later, boolean legacy)...` |  |
| 3907 | 9 | `private static Map<String, String> r15OriginHashes(GameFiles files) throws Exception` |  |
| 3917 | 16 | `private static boolean r15OriginProof(GameFiles files, SaveWriter.Job job, byte[] rawHistory, HistorySave expected) throws Exce...` |  |
| 3934 | 11 | `private static boolean r15ImmutableBundle(GameFiles files, int slot, byte[] save, byte[] history, byte[] map) throws Exception` |  |
| 3946 | 71 | `private static R15Path r15Path(String source, String event, SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 4019 | 8 | `private static byte[] r15RecordedBytes(byte[] city, byte[] map, int month) throws IOException` | A fixture checkpoint keeps the actual native JSON bytes, rather than reserializing a different witness. |
| 4028 | 4 | `private static SavedTimeline.Loaded r15RecordedLoaded(Path file, int month) throws IOException` |  |
| 4034 | 73 | `private static void sameOwnerFutureYearChecks(SaveWriter.Job early) throws Exception` | Native snapshots of one city on either side of January cause the annual partner row to be encountered twice. |
| 4109 | 45 | `private static void directHistoryAfterPartialChecks(Game seed) throws Exception` | Reloading a history alone cannot certify the city bytes left by a later partial write. |
| 4156 | 3 | `private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map, SaveWriter.Job clean) throw...` | No load-time state may be needed to protect unsafe destination bytes at the first actual write. |
| 4161 | 67 | `private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map, SaveWriter.Job clean, GameF...` | Only this explicit source witness permits an inherited origin to remain in its original authority. |
| 4229 | 13 | **type** `private record OriginWitness(SavedHistory.Reference reference, byte[] bytes)` |  |
| 4230 | 11 | `boolean covers(SavedTimeline.Origin origin, SaveWriter.Job incoming) throws Exception` _(in SaveCompatibilityCheck.OriginWitness)_ |  |
| 4243 | 5 | `private static boolean originSourceUnchanged(GameFiles source, Map<Path, byte[]> bytes, Map<Path, String> originals) throws Exc...` |  |
| 4250 | 46 | `private static boolean freshWriterPair(GameFiles files, SaveWriter.Job submitted, SavedTimeline.Loaded parent, Map<String, Orig...` | Compare the complete payload; independently prove each write/load metadata adjustment. |
| 4297 | 10 | `private static boolean rawHistoryKept(GameFiles files, int slot, byte[] history) throws Exception` |  |
| 4308 | 6 | `private static boolean freshOwnPoint(Game city)` |  |
| 4315 | 1 | `private static Path backupOf(Path path)` |  |
| 4318 | 4 | `private static boolean exactFile(Path path, byte[] expected)` | A failed backup premise must fail its assertion, not hide every later regression behind a missing-file exception. |
| 4323 | 5 | `private static boolean backupJsonEquals(Path file, com.google.gson.JsonElement expected)` |  |
| 4329 | 4 | `private static boolean noBackupBundle(GameFiles files, int slot)` |  |
| 4334 | 14 | `private static boolean coherentBackupHistory(GameFiles files, int slot, String expectedDigest) throws Exception` |  |
| 4349 | 3 | `private static boolean hasFutureHistory(Game city)` |  |
| 4353 | 5 | `private static boolean strictlyOrdered(HistorySave history)` |  |
| 4359 | 6 | `private static boolean strictlyOrdered(JsonObject history)` |  |
| 4366 | 4 | `private static boolean autosaveWarning(Game city)` |  |
| 4372 | 135 | `private static void pairIdentityChecks(Game city, byte[] save, byte[] history) throws Exception` | Pair metadata belongs to each write, including two Jobs given the very same deferred snapshot. |
| 4508 | 4 | `private static boolean jobPairMatches(SaveWriter.Job job)` |  |
| 4514 | 48 | `private static void publicHistoryRepairChecks(SaveWriter.Job source) throws Exception` | A public repair drops only its superseded history digest; an accepted conversion still owes its old input. |
| 4563 | 5 | `private static boolean savedPairTokenMatches(GameFiles files, int slot) throws IOException` |  |
| 4570 | 43 | `private static void legacyPairControl(String label, byte[] save, byte[] history, byte[] map, boolean failed) throws Exception` | Ownership and proof of a whole write are separate, including in legacy byte shapes. |
| 4615 | 48 | `private static void numberedPairReopenChecks(Game numberedCity, GameFiles files, String matchedAutosaveWords) throws Exception` | A numbered pair's own mismatch must coexist with the autosave warnings carried in its saved city. |
| 4665 | 82 | `private static void wholeAutosaveReopenChecks(Game city, GameFiles files) throws Exception` | A whole retry must stay repaired when Quit and Resume run before another monthly autosave. |
| 4749 | 51 | `private static void replacedBeforeResultDrainChecks(List<byte[]> seed) throws Exception` | A successful queued U/U result cannot certify the externally replaced V/U disk pair. |
| 4802 | 17 | `private static void interruptedAutosaveChecks(Game city, byte[] save, byte[] history, byte[] map) throws Exception` | Stop the actual Job at its second file boundary, without killing a process or changing a source by hand. |
| 4820 | 121 | `private static void interruptedAutosaveChecks(String label, Game city, byte[] save, byte[] history, byte[] map, int from) throw...` |  |
| 4942 | 1 | **type** `private static final class InterruptedAutosave extends Error` |  |
| 4945 | 22 | `private static void firstAbsentHistoryChecks(Game city) throws Exception` | A first-write history failure cannot promise an older graph or a city backup that never existed. |
| 4969 | 23 | `private static void reopenMixedAutosave(String label, GameFiles files, int cityMonth, int historyMonth) throws Exception` | Reopen the bytes as they stand; no writer report or extra month may manufacture the warning. |
| 4993 | 4 | `private static int lastHistoryMonth(JsonObject history)` |  |
| 4998 | 5 | `private static boolean savedPairWords(String words, int cityMonth, int historyMonth)` |  |
| 5004 | 3 | `private static boolean noHistoryBackupClaim(String words)` |  |
| 5009 | 3 | `private static String liveAutosaveWords(Game city)` | Inspect the condition's words without prescribing whether refusal and partial failure share a notice key. |
| 5013 | 4 | `private static String savedAutosaveWords(GameFiles files, int slot) throws IOException` |  |
| 5018 | 5 | `private static String autosaveWords(List<Notice> notices)` |  |
| 5025 | 42 | `private static void refusedAfterPartialAutosave(Game city, GameFiles files, String direction, String warning) throws Exception` | A refusal cannot repair an older partial bundle, nor erase its warning, even when repeated or restored. |
| 5068 | 5 | `private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed)` |  |
| 5075 | 56 | `private static void stalledOsWriterCheck() throws Exception` | A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. |
| 5133 | 53 | `private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. |
| 5187 | 5 | `private static long cachedWriteLocksUnder(Path folder) throws Exception` |  |
| 5194 | 5 | `private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` |  |
| 5200 | 5 | `private static long permanentWriteLockFiles(Path folder) throws IOException` |  |
| 5207 | 105 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 5313 | 13 | `private static boolean olderMapRecordsKept(CityMap before, CityMap after, int month)` |  |
| 5327 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 5336 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 5342 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 5353 | 3 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 5357 | 51 | `private static void withReadOnlySource(GameFiles files, int slot, Run action) throws Exception` |  |
| 5409 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 5416 | 9 | `private static Map<Path, String> originalHashes(GameFiles files) throws Exception` | Read-only operations must preserve the exact inventory already created by earlier real writes. |
| 5427 | 6 | `private static long rawOriginalCount(GameFiles files) throws IOException` | Raw source inventory is separate from the forced current-schema interpretations that also end in .original. |
| 5435 | 3 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Integer, DataSave> sources) throws Exception` | Exact native archive names and hashes, including the accepted prefix and every full converted source. |
| 5439 | 3 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Path, String> baseline, Map<Integer, DataSave> sources) throws...` |  |
| 5444 | 31 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Path, String> baseline, Map<Integer, DataSave> sources, Map<In...` | An explicit actual-history witness can discharge only an inherited origin's redundant local-copy duty. |
| 5477 | 7 | `private static String nativeHistoryHash(HistorySave history) throws Exception` | The complete current-schema bytes, retaining every identifier and every figure. |
| 5485 | 74 | `private static void nativeFixtures() throws Exception` |  |
| 5561 | 20 | `private static void legacyIdentityChecks(GameFiles files, Game loaded, byte[] save, byte[] history, String label) throws Exception` | The same unmarked founding gets one identity before any source write, then retains it through Save As. |
| 5583 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 5638 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 5646 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 5703 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 5711 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 5716 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 5717 | 12 | `private static JsonObject stackState(Game city)` |  |
| 5731 | 46 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 5779 | 130 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 5911 | 79 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 5991 | 9 | `private static int r19VolatilityAnchor(Game city)` |  |
| 6002 | 7 | `private static int r19VolatilityChanges(double[] values, boolean positive)` | Counts actual adjacent observations by the estimators' existing admission rules. |
| 6011 | 36 | `private static void r19VolatilityClose(Game city) throws Exception` | Observe the existing genuine 6025-to-6026 close; this adds no model month. |
| 6049 | 31 | `private static void r19VolatilityFailure(GameFiles source) throws Exception` | One failed attempted close on a disposable native copy, with no additional completed month. |
| 6082 | 43 | `private static void r19FoldedMoneyWindows(HistorySave history, String digest) throws Exception` | Independent calendar controls on the real frozen 6003-row history; no fixture observations are invented. |
| 6127 | 13 | `private static void foldedCoverageChecks(HistorySave nativeHistory)` | Native folded width, expanded months and a real gap distinguish coverage from physical point count. |
| 6142 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 6207 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 6211 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 6219 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 6224 | 15 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 6241 | 39 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 6282 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 6334 | 54 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 6390 | 104 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 6495 | 7 | `private static boolean r19MapUnavailableNotice(Game city, Path save)` |  |
| 6503 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 6519 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 6536 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 6541 | 24 | `private static void r19LegacyHistoryResourceBoundary(Game running, GameFiles files, byte[] save, byte[] history) throws Exception` |  |
| 6566 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 6571 | 6 | `private static boolean audited(Game city)` |  |
| 6579 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 6591 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 6618 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 6634 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 6637 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 6640 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 6643 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 6646 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 6647 | 1 | **type** `private interface Action<T>` |  |
| 6647 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 6648 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 6654 | 1 | **type** `private interface Run` |  |
| 6654 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 6655 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

