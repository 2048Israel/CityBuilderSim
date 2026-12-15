# SaveCompatibilityCheck.java - 7,130 lines · 236 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (384), [Game](Game.md) (372), [SaveWriter](SaveWriter.md) (159), [HistorySave](HistorySave.md) (127), [ReplayCheck](ReplayCheck.md) (110), [DataSave](DataSave.md) (85), [SaveConversions](SaveConversions.md) (60), [SavedTimeline](SavedTimeline.md) (60), [Recording](Recording.md) (53), [OptionalReads](OptionalReads.md) (32), [GameVersion](GameVersion.md) (27), [SavedHistory](SavedHistory.md) (26), [Notice](Notice.md) (25), [Alerts](Alerts.md) (25), [Currency](Currency.md) (24), [ReplayCity](ReplayCity.md) (22), [Rollover](Rollover.md) (20), [YearBook](YearBook.md) (18), [SavedGenerations](SavedGenerations.md) (17), [HistoryInstallFailureFixture](HistoryInstallFailureFixture.md) (16), [TreasuryFund](TreasuryFund.md) (15), [SaveFileCheck](SaveFileCheck.md) (14), [CityMap](CityMap.md) (14), [SaveHeader](SaveHeader.md) (11), [InputLog](InputLog.md) (10), [TaxPolicy](TaxPolicy.md) (10), [TempDirs](TempDirs.md) (10), [Equity](Equity.md) (10), [CallTree](CallTree.md) (9), [ReplayGraphs](ReplayGraphs.md) (8)... and 29 more

**Used by (1):** [SaveInputsCheck](SaveInputsCheck.md)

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
| 1081 | `private final long pauseMillis` |  |
| 1082 | `private int attempts, acquired` |  |
| 1083 | `private long pausedNanos` |  |
| 1788 | `int auditedCloses` |  |
| 1789 | `boolean everyClose` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 7093 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 46 | 1 | `private SaveCompatibilityCheck()` |  |
| 48 | 4 | `private static void check(String label, boolean passed)` |  |
| 53 | 7 | `public static void main(String[] args) throws Exception` |  |
| 62 | 23 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 87 | 19 | `static SaveWriter.Job optionalInputSeed() throws Exception` | The optional-input matrix reuses the kept genuine city, rather than replaying the whole conversion harness. |
| 107 | 5 | `static boolean optionalInputRegressions(SaveWriter.Job early)` |  |
| 114 | 33 | `static boolean optionalInputLifecycle(Game city, String label) throws Exception` | The matrix calls the same public operations and money audits as the concrete regressions. |
| 148 | 5 | `static Game optionalInputLoad(GameFiles files, int slot) throws Exception` |  |
| 154 | 20 | `static void optionalInputOwnerReaders(Game city) throws Exception` |  |
| 176 | 3 | `static Game optionalInputControl(SaveWriter.Job seed, String label) throws Exception` | A fresh intact native city for a generated input cell; it writes only scratch autosave and Slot 10. |
| 181 | 49 | `static void optionalInputCorpus(SaveWriter.Job seed) throws Exception` | Real recordings, replay, slot discovery and legacy-copy reads supplement the seven causal regressions. |
| 231 | 12 | `static void optionalInputNativeImport(GameFiles files) throws Exception` |  |
| 244 | 49 | `private static void r19OptionalReadBoundary() throws Exception` |  |
| 294 | 46 | `private static void r19WriterResourceCompletion() throws Exception` |  |
| 341 | 189 | `private static SaveWriter.Job rawChainChecks() throws Exception` |  |
| 532 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 554 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 560 | 118 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 680 | 44 | `private static void convertedAutosaveOriginalChecks(byte[] save, byte[] history, byte[] map, int from, Game converted) throws E...` | Converted autosave preserves the accepted bundle without creating an intermediate original generation. |
| 726 | 83 | `private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from...` | Keeping one converted city never grants permission to overwrite another old city arriving in that slot. |
| 811 | 46 | `private static void absentSidecarArrivalChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from)...` | A missing sidecar is part of the accepted generation: a late file cannot silently become disposable. |
| 858 | 6 | `private static boolean noBundleWriteArtifacts(GameFiles files)` |  |
| 866 | 89 | `private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from) throw...` | Every instance and process shares the same slot boundary through preservation, Body and final replacement. |
| 956 | 5 | `private static void awaitWriterLatch(CountDownLatch latch) throws IOException` |  |
| 962 | 8 | `private static void joinWriter(Thread thread) throws InterruptedException` |  |
| 972 | 37 | `private static void stalledWriterChecks() throws Exception` | A stopped writer must return a busy result promptly even if its slot's owner never makes progress. |
| 1011 | 67 | `private static void delayedFreeLockChecks() throws Exception` | Setup time may exhaust the contention budget without either lock ever having been busy. |
| 1080 | 25 | **type** `private static final class SetupDelayLock extends ReentrantLock` | Both acquisition forms pause after success, so an immediate-first implementation exercises the same setup delay. |
| 1085 | 1 | `SetupDelayLock(long pauseMillis)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 1087 | 1 | `public boolean tryLock()` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 1089 | 4 | `public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 1094 | 10 | `private boolean afterAcquire(boolean locked)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 1107 | 124 | `private static void busyAutosaveChecks(Game city, GameFiles files) throws Exception` | A refused outer Job never reaches any of its three writes; its actual autosave report must say so. |
| 1233 | 74 | `private static void futureHistoryContinuationChecks(byte[] save, byte[] acceptedHistory, byte[] history, byte[] map) throws Exc...` | Continuing a city behind its graphs must never append a smaller month after their future. |
| 1309 | 107 | `private static void sameMonthDifferentCityChecks(Game laterCity, SaveWriter.Job earlierCity) throws Exception` | Alternate timelines of one founding retain ownership while still requiring a complete matching pair. |
| 1418 | 110 | `private static void foreignHistoryEconomyChecks() throws Exception` | Foreign graphs must never become the running city's permanent economic memory. |
| 1530 | 56 | `private static void recordedHistoryRecoveryChecks(GameFiles files, Game b, SaveWriter.Job a, byte[] recordedB, String recordedD...` | Resume must recover B's own complete recording before a short fresh history can erase it. |
| 1587 | 4 | `private static boolean exactEitherGeneration(Path path, byte[] expected) throws IOException` |  |
| 1592 | 5 | `private static boolean exactRetainedHistory(Path path, byte[] expected) throws Exception` |  |
| 1599 | 10 | `private static boolean recordedCheckpointKept(Path path, HistorySave expected, int prefixMonth, String prefixDigest) throws Exc...` | Either complete native checkpoint may carry the extra month; every original observation must remain exact. |
| 1611 | 7 | `private static void earlierHistoryChecks(String label, Game city, String expected) throws Exception` | Opening the reachable separate graph source must preserve every observation without changing accepted model history. |
| 1620 | 22 | `private static void slotHistoryCoverageChecks(SaveWriter.Job source) throws Exception` | Direct slot writes have no deliberate rewind authority and cannot destroy the only complete owned generation. |
| 1644 | 41 | `private static void recordedOverlayChecks(Path sourceFolder, SaveWriter.Job a, int month) throws Exception` | Exercise the actual G layer's model read: foreign raw master rows must stay outside its population and GDP lines. |
| 1687 | 6 | `private static boolean independentCityIds(JsonObject a, JsonObject b)` | Native foundings mint different stable identities without fixture stamping. |
| 1695 | 10 | `private static boolean recordsOwnMonth(Game city, HistorySave own)` | A native recorder supplies the game's own rounding; the fixture never reconstructs a history formula. |
| 1708 | 47 | `private static void r15Regressions(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | SAVE1 R15: native observations are shared by the six regressions and the path table. |
| 1757 | 14 | `private static void r16Regressions(SaveWriter.Job early, GameFiles forkFiles) throws Exception` | Real native writes exercise stale windows, lost sidecars and a selected rotating backup. |
| 1772 | 4 | `private static void r16Diverge(Game city)` |  |
| 1777 | 8 | `private static boolean r16Months(Game city, int through) throws Exception` |  |
| 1787 | 10 | **type** `private static final class R17AuditedGame extends Game` | Observe the real skip's audit at every close, after the model has struck it. |
| 1790 | 1 | `R17AuditedGame(GameFiles files)` _(in SaveCompatibilityCheck.R17AuditedGame)_ |  |
| 1791 | 5 | `public void recordMonth()` _(in SaveCompatibilityCheck.R17AuditedGame)_ |  |
| 1799 | 47 | `private static void r17BackupBundle(SaveWriter.Job early) throws Exception` | Resume, three clock turns and one actual skip must rotate one complete return point. |
| 1848 | 71 | `private static void r17ExactShortPair(SaveWriter.Job early) throws Exception` | A complete short native pair outranks a longer ancestor brought in through another slot. |
| 1921 | 139 | `private static void r18CopiedFolderRestore(SaveWriter.Job early) throws Exception` | Two physical copies can independently advance one formerly latest generation without sharing their heads. |
| 2062 | 7 | `private static void r19Case(String label, Run action)` | An expected red in one real OS condition must not prevent the other conditions from running. |
| 2071 | 60 | `private static void r19PhysicalAliases(SaveWriter.Job early) throws Exception` | Exercise an actual linked app-data parent, including a live save whose entire target suffix is missing. |
| 2132 | 14 | `private static boolean r19DirectoryAlias(Path alias, Path real) throws Exception` |  |
| 2148 | 71 | `private static void r19SamePathRestore(SaveWriter.Job early) throws Exception` | Restoring every local marker at the same pathname cannot certify continuation of a different played future. |
| 2220 | 10 | `private static void r19RestoredPrefix(String phase, Game city, JsonObject expectedCity, HistorySave prefix) throws Exception` |  |
| 2232 | 111 | `private static void r19MovedOrigin(SaveWriter.Job early) throws Exception` | An exact owned live native pair survives loss of its one old origin file, for both public write actions. |
| 2345 | 117 | `private static void r20LegacyOriginIdentity(SaveWriter.Job early) throws Exception` | Two independently adopted legacy futures share their founding identity, never their observations. |
| 2464 | 17 | `private static boolean r20LiveGraphsOwn(Game city, HistorySave expected) throws Exception` | Read the actual live chart's pure series reader, without starting the JavaFX toolkit. |
| 2483 | 9 | `private static void r20OptionalInputCases(SaveWriter.Job early)` | Each broken optional input starts beside an independently written, healthy native A19. |
| 2493 | 7 | `private static void r20Case(String label, Run action)` |  |
| 2501 | 10 | `private static Game r20Native(GameFiles files, SaveWriter.Job early, int slot) throws Exception` |  |
| 2512 | 3 | `private static com.google.gson.JsonArray r20Series(com.google.gson.JsonElement series)` |  |
| 2516 | 34 | `private static void r20MalformedBackup(SaveWriter.Job early) throws Exception` |  |
| 2551 | 26 | `private static void r20NullBankPrice(SaveWriter.Job early) throws Exception` |  |
| 2578 | 22 | `private static void r20ExternalSaves(SaveWriter.Job early) throws Exception` |  |
| 2602 | 9 | `private static void r20DanglingDirectory(Path alias, Path target) throws Exception` | Make a real directory alias first, then remove its empty target: failure to create it is a red premise. |
| 2612 | 27 | `private static void r20UnrelatedSlot(SaveWriter.Job early) throws Exception` |  |
| 2640 | 25 | `private static void r20DisconnectedRecordings(SaveWriter.Job early, boolean recording) throws Exception` |  |
| 2666 | 19 | `private static void r20DanglingLegacy(SaveWriter.Job early) throws Exception` |  |
| 2687 | 25 | `private static void r20Continue(String label, Game city) throws Exception` | Public Save As, a real audited close and public Quit must all survive an independent optional-input fault. |
| 2713 | 9 | `private static boolean r20Notice(Game city, OptionalReads.Scope scope, String subject)` |  |
| 2724 | 48 | `private static void r19UnreadableBackup(GameFiles healthy) throws Exception` | Freeze all three optional backup members and every journal/bundle while the kernel denies history reads. |
| 2773 | 11 | `private static Map<String, String> r19BackupInventory(GameFiles files) throws Exception` |  |
| 2786 | 73 | `private static void r19GapMoney(GameFiles source, List<Double> savedRing) throws Exception` | The real R18 restored B22/H19 gap reaches December and January without inventing its missing closes. |
| 2861 | 13 | `private static double[] r19Calendar(HistorySave history, String key, int through, int count)` | Independent fixture oracle: actual axis intervals, never the last N stored rows or a new production API. |
| 2875 | 5 | `private static boolean r19SameWindow(double[] actual, double[] expected)` |  |
| 2882 | 10 | `private static double r19OutputYear(HistorySave history, int through, boolean real)` | This year's graph requires twelve genuinely represented dates; an absent date is not zero GDP. |
| 2894 | 20 | `private static double r19WorstProvisions(HistorySave history)` | The existing folded-year candidates, then actual twelve-calendar-month sums in the monthly tail. |
| 2915 | 9 | `private static double r19CashSurplus(HistorySave history, int through, int count, boolean operating)` |  |
| 2925 | 11 | `private static double r19Spending(HistorySave history, int through)` |  |
| 2937 | 1 | `private static double r19Recorded(double value)` |  |
| 2939 | 4 | `private static boolean r19Same(double actual, double expected)` |  |
| 2944 | 27 | `private static void r19MoneyReaders(Game city)` |  |
| 2972 | 36 | `private static void r19MoneyDisplays(Game city)` |  |
| 3009 | 8 | `private static void r18CopyFolder(GameFiles source, GameFiles destination) throws IOException` |  |
| 3019 | 5 | `private static boolean r18OwnRowsAfter(HistorySave actual, HistorySave expected, int after)` | Compare every monthly numeric series that recovery actually made available; absent observations stay absent. |
| 3026 | 27 | `private static void r18RestoredComponents(String phase, Game actual, JsonObject city, HistorySave history)` | Print components of the unchanged exact-city and complete-series requirements when a restore differs. |
| 3054 | 24 | `private static boolean r18OwnRows(JsonObject actual, JsonObject expected, List<Integer> axis, List<Integer> ownAxis, int after)` |  |
| 3080 | 10 | `private static JsonObject r18CityFigures(Game city)` | Optional graph availability cannot change the city's saved figures, buildings, policy or accounts. |
| 3092 | 64 | `private static void r17ResumeQuit(SaveWriter.Job early) throws Exception` | Reopening the latest whole city is a continuation even when Quit writes at that same month. |
| 3158 | 7 | `private static List<Path> r17HeadFiles(GameFiles files) throws IOException` | Find the registry files the real writer created, without reconstructing its private key. |
| 3167 | 6 | `private static SaveWriter.Job r17IndependentPair(GameFiles files, int slot, SaveWriter.Job source)` | Keep each deliberately damaged authority independent of the live A19 seed and the other IO controls. |
| 3175 | 75 | `private static void r17UnrelatedJournalFailure(SaveWriter.Job early) throws Exception` | A damaged unrelated backup journal is evidence uncertainty, never a reason to reject valid native source bytes. |
| 3252 | 15 | `private static JsonObject withoutGraphAvailability(com.google.gson.JsonElement city, Notice.SaveContext context)` | Only the separately asserted backup availability notice for this exact source can change. |
| 3269 | 42 | `private static void r17UnreadableSourceHead(SaveWriter.Job early) throws Exception` | A source registry is optional evidence, even when its exact existing file cannot be read by the OS. |
| 3313 | 37 | `private static void r17RootLockObstruction(SaveWriter.Job early) throws Exception` | Save storage needs the writable save folder, even if an obsolete root-level lock path is unusable. |
| 3352 | 31 | `private static void r17AfterCitySwap(Game a, GameFiles files) throws Exception` | Reuse the live A20: a second same-month publication has new physical bytes and a genuinely pending head. |
| 3385 | 173 | `private static void r17PendingRestore(GameFiles pubSource) throws Exception` | The first A20 publication has one exclusive full history; restore its real backup members in a managed clone. |
| 3559 | 5 | `private static boolean r17ExactHeads(Map<Path, String> expected) throws IOException` |  |
| 3565 | 8 | `private static boolean r17ConservedHeads(Map<Path, String> expected) throws IOException` |  |
| 3575 | 45 | `private static void r19PendingMetadataCopyFailure(GameFiles source, SaveWriter.Job early, boolean restored) throws Exception` | An actual directory obstruction refuses the optional metadata copy, not the independent native pair. |
| 3621 | 39 | `private static void r16InterruptedSameMonth(SaveWriter.Job early) throws Exception` |  |
| 3661 | 36 | `private static void r16ConcurrentWindows(SaveWriter.Job early) throws Exception` |  |
| 3698 | 4 | `private static boolean r16ForkedAt(String ancestor, int cutoff, DataSave written)` |  |
| 3703 | 34 | `private static void r16CityOnlyRestore(String kind, GameFiles source, int sourceSlot) throws Exception` |  |
| 3738 | 15 | `private static boolean r16OwnOrigin(GameFiles files, DataSave city, HistorySave expected) throws Exception` |  |
| 3754 | 75 | `private static void r16SelectedBackupRotation(SaveWriter.Job early) throws Exception` |  |
| 3831 | 45 | `private static void r18OptionalGraphsWithoutTemp(GameFiles files, HistorySave own19, byte[] history22, byte[] history21) throws...` | A real OS failure to allocate optional graph pins cannot make an intact native city unloadable. |
| 3877 | 16 | `private static void r15LegacyInterrupted(SaveWriter.Job source) throws Exception` |  |
| 3895 | 72 | `private static void convertedFirstCityInterruptedChecks(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | The city can be native while the first converted history replacement is still owed. |
| 3968 | 33 | `private static void r15UnrelatedAutosaveWarning(SaveWriter.Job source) throws Exception` |  |
| 4002 | 25 | `private static void r15EarlierLegacyRecording(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 4028 | 56 | `private static void r15NumberedWarning(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 4086 | 6 | `private static boolean r15StandingPair(Game city, Notice.SaveContext context, String exactWords)` | Scoped failure words survive saves until a complete read proves that particular founding and target. |
| 4093 | 20 | `private static void r15AllEarlier(SaveWriter.Job early, SaveWriter.Job later, SaveWriter.Job fork) throws Exception` |  |
| 4114 | 8 | `private static Set<String> r15EarlierDigests(Game city) throws Exception` |  |
| 4123 | 17 | `private static boolean r15GraphLayerMatches(ReplayCity replay, HistorySave expected) throws Exception` |  |
| 4141 | 8 | `private static String r15Unmarked(Object source)` |  |
| 4150 | 11 | `private static boolean r20GraphNoticeShown(ReplayCity replay, String expected) throws Exception` |  |
| 4162 | 6 | `private static void r15Legacy(GameFiles files, int slot, SaveWriter.Job source) throws IOException` |  |
| 4169 | 6 | `private static void r15Write(GameFiles files, int slot, SaveWriter.Job source) throws Exception` |  |
| 4176 | 7 | `private static boolean r15BytesReachable(GameFiles files, byte[] bytes) throws Exception` |  |
| 4185 | 9 | `private static void r15Cut(SaveWriter.Job job, String phase) throws Exception` | The existing Job's real file boundaries, with no forged disk outcome or completed report. |
| 4195 | 1 | **type** `private record R15Successor(Path authority, Path physicalCity, Path recording, SavedTimeline.Loaded loaded)` |  |
| 4196 | 2 | **type** `private record R15Path(GameFiles files, Game city, int slot, Path recording, Map<String, String> recordingB...` |  |
| 4200 | 118 | `private static void r15PathMatrix(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | Each cell starts from a real native source namespace, then takes exactly the named player/write path. |
| 4320 | 46 | `private static void r16MatrixFork(String source, R15Path path, int slot, SaveWriter.Job early, SaveWriter.Job later) throws Exc...` | Prefix proof above is followed by the first real divergent month and a completed player write. |
| 4367 | 23 | `private static void r15EarlierReplay(R15Path path, int earlierSlot, SaveWriter.Job early, SaveWriter.Job later, boolean legacy)...` |  |
| 4391 | 9 | `private static Map<String, String> r15OriginHashes(GameFiles files) throws Exception` |  |
| 4401 | 16 | `private static boolean r15OriginProof(GameFiles files, SaveWriter.Job job, byte[] rawHistory, HistorySave expected) throws Exce...` |  |
| 4418 | 11 | `private static boolean r15ImmutableBundle(GameFiles files, int slot, byte[] save, byte[] history, byte[] map) throws Exception` |  |
| 4430 | 71 | `private static R15Path r15Path(String source, String event, SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 4503 | 8 | `private static byte[] r15RecordedBytes(byte[] city, byte[] map, int month) throws IOException` | A fixture checkpoint keeps the actual native JSON bytes, rather than reserializing a different witness. |
| 4512 | 4 | `private static SavedTimeline.Loaded r15RecordedLoaded(Path file, int month) throws IOException` |  |
| 4518 | 73 | `private static void sameOwnerFutureYearChecks(SaveWriter.Job early) throws Exception` | Native snapshots of one city on either side of January cause the annual partner row to be encountered twice. |
| 4593 | 45 | `private static void directHistoryAfterPartialChecks(Game seed) throws Exception` | Reloading a history alone cannot certify the city bytes left by a later partial write. |
| 4640 | 3 | `private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map, SaveWriter.Job clean) throw...` | No load-time state may be needed to protect unsafe destination bytes at the first actual write. |
| 4645 | 67 | `private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map, SaveWriter.Job clean, GameF...` | Only this explicit source witness permits an inherited origin to remain in its original authority. |
| 4713 | 13 | **type** `private record OriginWitness(SavedHistory.Reference reference, byte[] bytes)` |  |
| 4714 | 11 | `boolean covers(SavedTimeline.Origin origin, SaveWriter.Job incoming) throws Exception` _(in SaveCompatibilityCheck.OriginWitness)_ |  |
| 4727 | 5 | `private static boolean originSourceUnchanged(GameFiles source, Map<Path, byte[]> bytes, Map<Path, String> originals) throws Exc...` |  |
| 4734 | 46 | `private static boolean freshWriterPair(GameFiles files, SaveWriter.Job submitted, SavedTimeline.Loaded parent, Map<String, Orig...` | Compare the complete payload; independently prove each write/load metadata adjustment. |
| 4781 | 10 | `private static boolean rawHistoryKept(GameFiles files, int slot, byte[] history) throws Exception` |  |
| 4792 | 6 | `private static boolean freshOwnPoint(Game city)` |  |
| 4799 | 1 | `private static Path backupOf(Path path)` |  |
| 4802 | 4 | `private static boolean exactFile(Path path, byte[] expected)` | A failed backup premise must fail its assertion, not hide every later regression behind a missing-file exception. |
| 4807 | 5 | `private static boolean backupJsonEquals(Path file, com.google.gson.JsonElement expected)` |  |
| 4813 | 4 | `private static boolean noBackupBundle(GameFiles files, int slot)` |  |
| 4818 | 14 | `private static boolean coherentBackupHistory(GameFiles files, int slot, String expectedDigest) throws Exception` |  |
| 4833 | 3 | `private static boolean hasFutureHistory(Game city)` |  |
| 4837 | 5 | `private static boolean strictlyOrdered(HistorySave history)` |  |
| 4843 | 6 | `private static boolean strictlyOrdered(JsonObject history)` |  |
| 4850 | 4 | `private static boolean autosaveWarning(Game city)` |  |
| 4856 | 135 | `private static void pairIdentityChecks(Game city, byte[] save, byte[] history) throws Exception` | Pair metadata belongs to each write, including two Jobs given the very same deferred snapshot. |
| 4992 | 4 | `private static boolean jobPairMatches(SaveWriter.Job job)` |  |
| 4998 | 48 | `private static void publicHistoryRepairChecks(SaveWriter.Job source) throws Exception` | A public repair drops only its superseded history digest; an accepted conversion still owes its old input. |
| 5047 | 5 | `private static boolean savedPairTokenMatches(GameFiles files, int slot) throws IOException` |  |
| 5054 | 43 | `private static void legacyPairControl(String label, byte[] save, byte[] history, byte[] map, boolean failed) throws Exception` | Ownership and proof of a whole write are separate, including in legacy byte shapes. |
| 5099 | 48 | `private static void numberedPairReopenChecks(Game numberedCity, GameFiles files, String matchedAutosaveWords) throws Exception` | A numbered pair's own mismatch must coexist with the autosave warnings carried in its saved city. |
| 5149 | 87 | `private static void wholeAutosaveReopenChecks(Game city, GameFiles files) throws Exception` | A whole retry must stay repaired when Quit and Resume run before another monthly autosave. |
| 5238 | 56 | `private static void replacedBeforeResultDrainChecks(List<byte[]> seed) throws Exception` | A successful queued U/U result cannot certify the externally replaced V/U disk pair. |
| 5296 | 17 | `private static void interruptedAutosaveChecks(Game city, byte[] save, byte[] history, byte[] map) throws Exception` | Stop the actual Job at its second file boundary, without killing a process or changing a source by hand. |
| 5314 | 121 | `private static void interruptedAutosaveChecks(String label, Game city, byte[] save, byte[] history, byte[] map, int from) throw...` |  |
| 5436 | 1 | **type** `private static final class InterruptedAutosave extends Error` |  |
| 5439 | 22 | `private static void firstAbsentHistoryChecks(Game city) throws Exception` | A first-write history failure cannot promise an older graph or a city backup that never existed. |
| 5463 | 23 | `private static void reopenMixedAutosave(String label, GameFiles files, int cityMonth, int historyMonth) throws Exception` | Reopen the bytes as they stand; no writer report or extra month may manufacture the warning. |
| 5487 | 4 | `private static int lastHistoryMonth(JsonObject history)` |  |
| 5492 | 5 | `private static boolean savedPairWords(String words, int cityMonth, int historyMonth)` |  |
| 5498 | 3 | `private static boolean noHistoryBackupClaim(String words)` |  |
| 5503 | 3 | `private static String liveAutosaveWords(Game city)` | Inspect the condition's words without prescribing whether refusal and partial failure share a notice key. |
| 5507 | 4 | `private static String savedAutosaveWords(GameFiles files, int slot) throws IOException` |  |
| 5512 | 5 | `private static String autosaveWords(List<Notice> notices)` |  |
| 5519 | 42 | `private static void refusedAfterPartialAutosave(Game city, GameFiles files, String direction, String warning) throws Exception` | A refusal cannot repair an older partial bundle, nor erase its warning, even when repeated or restored. |
| 5562 | 5 | `private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed)` |  |
| 5569 | 56 | `private static void stalledOsWriterCheck() throws Exception` | A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. |
| 5627 | 53 | `private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. |
| 5681 | 5 | `private static long cachedWriteLocksUnder(Path folder) throws Exception` |  |
| 5688 | 5 | `private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` |  |
| 5694 | 5 | `private static long permanentWriteLockFiles(Path folder) throws IOException` |  |
| 5701 | 97 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 5799 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 5808 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 5814 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 5825 | 3 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 5829 | 51 | `private static void withReadOnlySource(GameFiles files, int slot, Run action) throws Exception` |  |
| 5881 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 5888 | 9 | `private static Map<Path, String> originalHashes(GameFiles files) throws Exception` | Read-only operations must preserve the exact inventory already created by earlier real writes. |
| 5899 | 6 | `private static long rawOriginalCount(GameFiles files) throws IOException` | Raw source inventory is separate from the forced current-schema interpretations that also end in .original. |
| 5907 | 3 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Integer, DataSave> sources) throws Exception` | Exact native archive names and hashes, including the accepted prefix and every full converted source. |
| 5911 | 3 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Path, String> baseline, Map<Integer, DataSave> sources) throws...` |  |
| 5916 | 31 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Path, String> baseline, Map<Integer, DataSave> sources, Map<In...` | An explicit actual-history witness can discharge only an inherited origin's redundant local-copy duty. |
| 5949 | 7 | `private static String nativeHistoryHash(HistorySave history) throws Exception` | The complete current-schema bytes, retaining every identifier and every figure. |
| 5957 | 74 | `private static void nativeFixtures() throws Exception` |  |
| 6033 | 20 | `private static void legacyIdentityChecks(GameFiles files, Game loaded, byte[] save, byte[] history, String label) throws Exception` | The same unmarked founding gets one identity before any source write, then retains it through Save As. |
| 6055 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 6110 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 6118 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 6175 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 6183 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 6188 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 6189 | 12 | `private static JsonObject stackState(Game city)` |  |
| 6203 | 46 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 6251 | 130 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 6383 | 79 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 6463 | 9 | `private static int r19VolatilityAnchor(Game city)` |  |
| 6474 | 7 | `private static int r19VolatilityChanges(double[] values, boolean positive)` | Counts actual adjacent observations by the estimators' existing admission rules. |
| 6483 | 36 | `private static void r19VolatilityClose(Game city) throws Exception` | Observe the existing genuine 6025-to-6026 close; this adds no model month. |
| 6521 | 31 | `private static void r19VolatilityFailure(GameFiles source) throws Exception` | One failed attempted close on a disposable native copy, with no additional completed month. |
| 6554 | 43 | `private static void r19FoldedMoneyWindows(HistorySave history, String digest) throws Exception` | Independent calendar controls on the real frozen 6003-row history; no fixture observations are invented. |
| 6599 | 13 | `private static void foldedCoverageChecks(HistorySave nativeHistory)` | Native folded width, expanded months and a real gap distinguish coverage from physical point count. |
| 6614 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 6679 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 6683 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 6691 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 6696 | 15 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 6713 | 39 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 6754 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 6806 | 54 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 6862 | 104 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 6967 | 7 | `private static boolean r19MapUnavailableNotice(Game city, Path save)` |  |
| 6975 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 6991 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 7008 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 7013 | 24 | `private static void r19LegacyHistoryResourceBoundary(Game running, GameFiles files, byte[] save, byte[] history) throws Exception` |  |
| 7038 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 7043 | 6 | `private static boolean audited(Game city)` |  |
| 7051 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 7063 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 7090 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 7106 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 7109 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 7112 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 7115 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 7118 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 7119 | 1 | **type** `private interface Action<T>` |  |
| 7119 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 7120 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 7126 | 1 | **type** `private interface Run` |  |
| 7126 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 7127 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

