# SavedHistory.java - 977 lines · 80 methods · 1 constants · model

`ham/citybuildersim/SavedHistory.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Ownership and time bounds of a saved history, independently of a successful pair write.
> WHY: matching month numbers cannot identify a city, and a fresh writer must rediscover
> unsafe destination history without loading its hundreds of series into the live model.

**Uses:** [GameFiles](GameFiles.md) (29), [OptionalReads](OptionalReads.md) (27), [SavePaths](SavePaths.md) (25), [SavedTimeline](SavedTimeline.md) (22), [HistorySave](HistorySave.md) (20), [DataSave](DataSave.md) (11), [SaveConversions](SaveConversions.md) (5), [Recording](Recording.md) (5), [CityCalendar](CityCalendar.md) (3), [Game](Game.md) (2), [SavedGenerations](SavedGenerations.md) (2), [PartnerTrade](PartnerTrade.md) (1), [TempDirs](TempDirs.md) (1), [PendingHistories](PendingHistories.md) (1), [SavedBackups](SavedBackups.md) (1)

**Used by (17):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [NewGameCheck](NewGameCheck.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedGenerations](SavedGenerations.md), [SavedTimeline](SavedTimeline.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 504 | `SavedHistory.Pins.CLEANER` | `java.lang.ref.Cleaner.create()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 24 | `private final SavedTimeline.Context city` |  |
| 25 | `private final HistorySave incoming` |  |
| 26 | `private final SavedTimeline.Loaded loaded` |  |
| 27 | `private final Metadata incomingMetadata` |  |
| 28 | `private final java.util.Map<String, Boolean> checked` |  |
| 99 | `String cityId, timelineId, pairToken, sourceHash, legacyCityId` |  |
| 100 | `String originSourceHash, originSnapshotHash` |  |
| 101 | `java.util.Map<String, Integer> timelineAncestors` |  |
| 102 | `Integer cityMonth, lastMonth, latestYear` |  |
| 103 | `Long mapStamp` |  |
| 104 | `boolean ordered` |  |
| 105 | `final List<Integer> months` |  |
| 401 | `final Path path` |  |
| 402 | `final String hash` |  |
| 403 | `final boolean gzip` |  |
| 404 | `final Metadata metadata` |  |
| 405 | `private final HistoryReader interpretation` |  |
| 406 | `private final ReaderPin readerPin` |  |
| 407 | `private final Pins pins` |  |
| 408 | `private final Path readPath` |  |
| 505 | `private final Path folder` |  |
| 506 | `private final java.util.Map<String, Path> files` |  |
| 507 | `private final java.lang.ref.Cleaner.Cleanable cleanable` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 959 | **type** `final class SavedHistory` | Ownership and time bounds of a saved history, independently of a successful pair write. |
| 20 | 1 | `private SavedHistory()` |  |
| 23 | 35 | **type** `static final class Coverage` | One writer DTO proves covered ancestors by their actual observations, never merely their month numbers. |
| 30 | 3 | `Coverage(DataSave city, HistorySave incoming, SavedTimeline.Loaded loaded)` _(in SavedHistory.Coverage)_ |  |
| 34 | 4 | `Coverage(SavedTimeline.Context city, HistorySave incoming, SavedTimeline.Loaded loaded)` _(in SavedHistory.Coverage)_ |  |
| 39 | 3 | `boolean covers(Path path, boolean gzip) throws IOException` _(in SavedHistory.Coverage)_ |  |
| 43 | 14 | `boolean covers(Reference prior) throws IOException` _(in SavedHistory.Coverage)_ |  |
| 59 | 4 | `static boolean owned(String cityId, String cityToken, String historyId, String historyToken)` |  |
| 64 | 4 | `static boolean owned(DataSave city, HistorySave history)` |  |
| 69 | 4 | `static boolean owned(Metadata city, Metadata history)` |  |
| 75 | 8 | `static boolean nativePrefix(SavedTimeline.Context city, Metadata history)` | A native bundle may retain an exact earlier prefix without reconstructing its missing months. |
| 84 | 4 | `static boolean needsPreservation(DataSave city, HistorySave history)` |  |
| 89 | 7 | `static boolean aheadOf(int cityMonth, HistorySave history)` |  |
| 98 | 65 | **type** `static final class Metadata` | Only scalar metadata and the axis are retained; all observations and table cells are skipped. |
| 107 | 3 | `boolean endsAt(int month)` _(in SavedHistory.Metadata)_ |  |
| 111 | 4 | `boolean aheadOf(int month)` _(in SavedHistory.Metadata)_ |  |
| 116 | 11 | `Metadata through(int month)` _(in SavedHistory.Metadata)_ |  |
| 128 | 1 | `private int width(int i)` _(in SavedHistory.Metadata)_ |  |
| 130 | 5 | `long represented()` _(in SavedHistory.Metadata)_ |  |
| 137 | 15 | `boolean contains(Metadata other)` _(in SavedHistory.Metadata)_ | Every interval must be covered, including its gaps; folds need not have equal point counts. |
| 153 | 9 | `private void finish()` _(in SavedHistory.Metadata)_ |  |
| 164 | 1 | `static Metadata read(Path path, boolean history) throws IOException` |  |
| 166 | 6 | `static Metadata read(Path path, boolean history, boolean gzip) throws IOException` |  |
| 175 | 29 | `static boolean verifiesWrittenPair(GameFiles files, int slot, int month, String cityId, String pairToken)` | A completed write is repair evidence only while its exact pair still occupies both disk files. |
| 205 | 1 | **type** `private interface Document<T>` |  |
| 205 | 1 | `T read(java.io.Reader reader) throws IOException` _(in SavedHistory.Document)_ |  |
| 207 | 17 | `private static<T> T verifiedRead(Path path, boolean gzip, String hash, Document<T> document) throws IOException` |  |
| 225 | 117 | `static Metadata read(java.io.Reader input, boolean history) throws IOException` |  |
| 343 | 16 | `static Metadata of(HistorySave history)` |  |
| 361 | 37 | `static Metadata of(com.google.gson.JsonObject history)` | A converter already owns this tree; inspect its small logical axis without allocating another history DTO. |
| 400 | 101 | **type** `static final class Reference` | A small, verified reference. |
| 410 | 1 | **type** `interface HistoryReader` _(in SavedHistory.Reference)_ |  |
| 410 | 1 | `HistorySave read(Path source) throws IOException` _(in SavedHistory.Reference.HistoryReader)_ |  |
| 411 | 1 | **type** `interface ReaderPin` _(in SavedHistory.Reference)_ |  |
| 411 | 1 | `HistoryReader freeze(Pins pins) throws IOException` _(in SavedHistory.Reference.ReaderPin)_ |  |
| 413 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata)` _(in SavedHistory.Reference)_ |  |
| 417 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation)` _(in SavedHistory.Reference)_ |  |
| 421 | 5 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation, ReaderPin readerPin, P...` _(in SavedHistory.Reference)_ |  |
| 427 | 13 | `static Reference converted(Path path, String hash, Metadata metadata, HistoryReader interpretation, ReaderPin readerPin) throws...` _(in SavedHistory.Reference)_ |  |
| 441 | 4 | `static Reference capture(Path path, boolean gzip) throws IOException` _(in SavedHistory.Reference)_ |  |
| 446 | 12 | `private static Reference capture(Path path, boolean gzip, String hash) throws IOException` _(in SavedHistory.Reference)_ |  |
| 459 | 15 | `private Path resolve() throws IOException` _(in SavedHistory.Reference)_ |  |
| 475 | 1 | `void verify() throws IOException` _(in SavedHistory.Reference)_ |  |
| 477 | 1 | `boolean interpreted()` _(in SavedHistory.Reference)_ |  |
| 479 | 1 | `Reference withMetadata(Metadata accepted)` _(in SavedHistory.Reference)_ |  |
| 481 | 6 | `Reference pin(Pins owner) throws IOException` _(in SavedHistory.Reference)_ |  |
| 488 | 12 | `HistorySave load() throws IOException` _(in SavedHistory.Reference)_ |  |
| 503 | 41 | **type** `static final class Pins` | Offered graphs own their read backing without writing in a source folder or retaining observations. |
| 509 | 4 | `Pins() throws IOException` _(in SavedHistory.Pins)_ |  |
| 514 | 14 | `Path keep(Path source, String hash) throws IOException` _(in SavedHistory.Pins)_ |  |
| 529 | 5 | `Path verified(Path path, String hash) throws IOException` _(in SavedHistory.Pins)_ |  |
| 535 | 8 | **type** `private record Cleanup(Path folder) implements Runnable` _(in SavedHistory.Pins)_ |  |
| 536 | 6 | `public void run()` _(in SavedHistory.Pins.Cleanup)_ |  |
| 545 | 1 | **type** `record Pinned(List<Reference> references, boolean omitted)` |  |
| 547 | 3 | `static List<Reference> pinAlternatives(List<Reference> alternatives) throws IOException` |  |
| 553 | 4 | `static Pinned pinAvailableAlternatives(List<Reference> alternatives)` | One unavailable graph must not prevent the city or another immutable graph from opening. |
| 558 | 26 | `private static Pinned pinAlternativesRead(List<Reference> alternatives)` |  |
| 585 | 7 | `private static boolean originalName(String stem, String name)` |  |
| 593 | 8 | `private static List<Path> originals(Path folder, String stem) throws IOException` |  |
| 603 | 3 | `static List<Path> candidates(GameFiles files, int slot, String recordingId) throws IOException` | Only this namespace's fixed graph names are visited: never month files or arbitrary descendants. |
| 607 | 4 | `private static List<Path> candidates(GameFiles files, int slot, String recordingId, java.util.Map<Path, Reference> pending) thr...` |  |
| 613 | 7 | `private static List<Path> candidates(GameFiles files, int slot, String recordingId, java.util.Map<Path, Reference> pending, boo...` |  |
| 621 | 41 | `private static List<Path> discoverCandidates(GameFiles files, int slot, String recordingId, java.util.Map<Path, Reference> pend...` |  |
| 663 | 10 | `private static void optionalGraphPaths(java.util.Set<Path> paths, Path folder, String stem, boolean[] unavailable)` |  |
| 674 | 6 | `private static void addGraphPaths(java.util.Set<Path> paths, Path folder, String stem) throws IOException` |  |
| 682 | 3 | `static List<Path> graphCandidates(Path folder, String stem) throws IOException` |  |
| 686 | 5 | `private static List<Path> graphCandidatesRead(Path folder, String stem) throws IOException` |  |
| 692 | 3 | **type** `record Selection(Reference winner, List<Reference> alternatives, boolean futureOwn, boolean unavailable)` |  |
| 693 | 1 | `Reference earlier()` _(in SavedHistory.Selection)_ |  |
| 695 | 3 | **type** `record Recovery(Reference winner, List<Reference> alternatives, HistorySave history, Exception sourceProble...` |  |
| 696 | 1 | `Reference earlier()` _(in SavedHistory.Recovery)_ |  |
| 699 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source) throws IOException` |  |
| 703 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth) throws IOException` |  |
| 708 | 6 | `private static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth, java.util.Set<Pat...` |  |
| 715 | 83 | `private static Selection selectRead(GameFiles files, int slot, DataSave city, Reference source, int throughMonth, java.util.Set...` |  |
| 800 | 5 | `private static List<Reference> orderedAlternatives(java.util.Collection<Reference> references)` | Keep every exact byte generation, with the most complete graph first for the singular compatibility door. |
| 807 | 13 | `private static java.util.Set<String> oldSchemaHashes(List<Path> candidates) throws IOException` | Index exact old-schema raw digests once; a generation scan must not rescan its directory for every candidate. |
| 821 | 3 | `private static Reference nativeCandidate(Path candidate, java.util.Set<String> oldSchemaHashes) throws IOException` |  |
| 825 | 9 | `private static Reference nativeCandidateRead(Path candidate, java.util.Set<String> oldSchemaHashes) throws IOException` |  |
| 836 | 4 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth)...` | A readable axis can still hide a bad observation type; try the next proven generation. |
| 841 | 4 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth,...` |  |
| 846 | 32 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth,...` |  |
| 879 | 10 | `static boolean better(Metadata candidate, Metadata current)` |  |
| 891 | 16 | `static boolean shorterAtDestination(Path history, Metadata next) throws IOException` | A shorter branch gets its own identity before the native bundle's unchanged loss guard runs. |
| 909 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip) throws IOException` | Refuse loss before rotating either generation; a short current must never erase a longer backup. |
| 913 | 3 | **type** `interface TrimPermission` |  |
| 914 | 1 | `boolean allows(Path priorFile, Metadata next, Metadata prior) throws IOException` _(in SavedHistory.TrimPermission)_ |  |
| 917 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip, TrimPermission trim) throws IOException` |  |
| 922 | 3 | `static boolean checkReplacement(Path file, Metadata next, boolean gzip, TrimPermission trim) throws IOException` | The native bundle checks the exact owned history metadata before replacing its city. |
| 926 | 21 | `private static boolean checkReplacement(Path file, Metadata next, Path incoming, boolean gzip, TrimPermission trim) throws IOEx...` |  |
| 949 | 6 | `static Metadata optional(Path file, boolean gzip) throws IOException` |  |
| 957 | 4 | `static Metadata optionalBackup(Path file, boolean gzip, Path owner)` |  |
| 963 | 14 | `static boolean destinationNeedsPreservation(Path city, Path history) throws IOException` | The destination's old bytes, never a Save As job's incoming identity, decide preservation. |

