# SavedHistory.java - 1,043 lines · 83 methods · 1 constants · model

`ham/citybuildersim/SavedHistory.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Ownership and time bounds of a saved history, independently of a successful pair write.
> WHY: matching month numbers cannot identify a city, and a fresh writer must rediscover
> unsafe destination history without loading its hundreds of series into the live model.

**Uses:** [OptionalReads](OptionalReads.md) (31), [GameFiles](GameFiles.md) (30), [SavePaths](SavePaths.md) (27), [SavedTimeline](SavedTimeline.md) (26), [SaveInputs](SaveInputs.md) (23), [HistorySave](HistorySave.md) (20), [DataSave](DataSave.md) (11), [SaveConversions](SaveConversions.md) (5), [Recording](Recording.md) (5), [CityCalendar](CityCalendar.md) (3), [Game](Game.md) (2), [SavedGenerations](SavedGenerations.md) (2), [PartnerTrade](PartnerTrade.md) (1), [TempDirs](TempDirs.md) (1), [PendingHistories](PendingHistories.md) (1), [SavedBackups](SavedBackups.md) (1)

**Used by (17):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [NewGameCheck](NewGameCheck.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedGenerations](SavedGenerations.md), [SavedTimeline](SavedTimeline.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 557 | `SavedHistory.Pins.CLEANER` | `java.lang.ref.Cleaner.create()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 24 | `private final SavedTimeline.Context city` |  |
| 25 | `private final HistorySave incoming` |  |
| 26 | `private final SavedTimeline.Loaded loaded` |  |
| 27 | `private final Metadata incomingMetadata` |  |
| 28 | `private final java.util.Map<String, Boolean> checked` |  |
| 104 | `String cityId, timelineId, pairToken, sourceHash, legacyCityId` |  |
| 105 | `String originSourceHash, originSnapshotHash` |  |
| 106 | `java.util.Set<String> originHashes` |  |
| 107 | `java.util.Set<SavedTimeline.HistoryWitness> historyWitnesses` |  |
| 108 | `java.util.Map<String, Integer> timelineAncestors` |  |
| 109 | `Integer cityMonth, lastMonth, latestYear` |  |
| 110 | `Long mapStamp` |  |
| 111 | `boolean ordered` |  |
| 112 | `final List<Integer> months` |  |
| 453 | `final Path path` |  |
| 454 | `final String hash` |  |
| 455 | `final boolean gzip` |  |
| 456 | `final Metadata metadata` |  |
| 457 | `private final HistoryReader interpretation` |  |
| 458 | `private final ReaderPin readerPin` |  |
| 459 | `private final Pins pins` |  |
| 460 | `private final Path readPath` |  |
| 558 | `private final Path folder` |  |
| 559 | `private final java.util.Map<String, Path> files` |  |
| 560 | `private final java.lang.ref.Cleaner.Cleanable cleanable` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 1025 | **type** `final class SavedHistory` | Ownership and time bounds of a saved history, independently of a successful pair write. |
| 20 | 1 | `private SavedHistory()` |  |
| 23 | 40 | **type** `static final class Coverage` | One writer DTO proves covered ancestors by their actual observations, never merely their month numbers. |
| 30 | 3 | `Coverage(DataSave city, HistorySave incoming, SavedTimeline.Loaded loaded)` _(in SavedHistory.Coverage)_ |  |
| 34 | 4 | `Coverage(SavedTimeline.Context city, HistorySave incoming, SavedTimeline.Loaded loaded)` _(in SavedHistory.Coverage)_ |  |
| 39 | 4 | `boolean covers(Path path, boolean gzip) throws IOException` _(in SavedHistory.Coverage)_ |  |
| 44 | 3 | `boolean covers(Reference prior) throws IOException` _(in SavedHistory.Coverage)_ |  |
| 48 | 14 | `private boolean coversRead(Reference prior) throws IOException` _(in SavedHistory.Coverage)_ |  |
| 64 | 4 | `static boolean owned(String cityId, String cityToken, String historyId, String historyToken)` |  |
| 69 | 4 | `static boolean owned(DataSave city, HistorySave history)` |  |
| 74 | 4 | `static boolean owned(Metadata city, Metadata history)` |  |
| 80 | 8 | `static boolean nativePrefix(SavedTimeline.Context city, Metadata history)` | A native bundle may retain an exact earlier prefix without reconstructing its missing months. |
| 89 | 4 | `static boolean needsPreservation(DataSave city, HistorySave history)` |  |
| 94 | 7 | `static boolean aheadOf(int cityMonth, HistorySave history)` |  |
| 103 | 75 | **type** `static final class Metadata` | Only scalar metadata and the axis are retained; all observations and table cells are skipped. |
| 114 | 3 | `boolean endsAt(int month)` _(in SavedHistory.Metadata)_ |  |
| 118 | 4 | `boolean aheadOf(int month)` _(in SavedHistory.Metadata)_ |  |
| 123 | 11 | `Metadata through(int month)` _(in SavedHistory.Metadata)_ |  |
| 135 | 1 | `private int width(int i)` _(in SavedHistory.Metadata)_ |  |
| 137 | 5 | `long represented()` _(in SavedHistory.Metadata)_ |  |
| 144 | 15 | `boolean contains(Metadata other)` _(in SavedHistory.Metadata)_ | Every interval must be covered, including its gaps; folds need not have equal point counts. |
| 160 | 6 | `private void finishHashes()` _(in SavedHistory.Metadata)_ |  |
| 167 | 10 | `private void finish()` _(in SavedHistory.Metadata)_ |  |
| 179 | 1 | `static Metadata read(Path path, boolean history) throws IOException` |  |
| 181 | 6 | `static Metadata read(Path path, boolean history, boolean gzip) throws IOException` |  |
| 190 | 31 | `static boolean verifiesWrittenPair(GameFiles files, int slot, int month, String cityId, String pairToken)` | A completed write is repair evidence only while its exact pair still occupies both disk files. |
| 222 | 1 | **type** `private interface Document<T>` |  |
| 222 | 1 | `T read(java.io.Reader reader) throws IOException` _(in SavedHistory.Document)_ |  |
| 224 | 17 | `private static<T> T verifiedRead(Path path, boolean gzip, String hash, Document<T> document) throws IOException` |  |
| 242 | 152 | `static Metadata read(java.io.Reader input, boolean history) throws IOException` |  |
| 395 | 16 | `static Metadata of(HistorySave history)` |  |
| 413 | 37 | `static Metadata of(com.google.gson.JsonObject history)` | A converter already owns this tree; inspect its small logical axis without allocating another history DTO. |
| 452 | 102 | **type** `static final class Reference` | A small, verified reference. |
| 462 | 1 | **type** `interface HistoryReader` _(in SavedHistory.Reference)_ |  |
| 462 | 1 | `HistorySave read(Path source) throws IOException` _(in SavedHistory.Reference.HistoryReader)_ |  |
| 463 | 1 | **type** `interface ReaderPin` _(in SavedHistory.Reference)_ |  |
| 463 | 1 | `HistoryReader freeze(Pins pins) throws IOException` _(in SavedHistory.Reference.ReaderPin)_ |  |
| 465 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata)` _(in SavedHistory.Reference)_ |  |
| 469 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation)` _(in SavedHistory.Reference)_ |  |
| 473 | 5 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation, ReaderPin readerPin, P...` _(in SavedHistory.Reference)_ |  |
| 479 | 13 | `static Reference converted(Path path, String hash, Metadata metadata, HistoryReader interpretation, ReaderPin readerPin) throws...` _(in SavedHistory.Reference)_ |  |
| 493 | 4 | `static Reference capture(Path path, boolean gzip) throws IOException` _(in SavedHistory.Reference)_ |  |
| 498 | 12 | `private static Reference capture(Path path, boolean gzip, String hash) throws IOException` _(in SavedHistory.Reference)_ |  |
| 511 | 15 | `private Path resolve() throws IOException` _(in SavedHistory.Reference)_ |  |
| 527 | 1 | `void verify() throws IOException` _(in SavedHistory.Reference)_ |  |
| 529 | 1 | `boolean interpreted()` _(in SavedHistory.Reference)_ |  |
| 531 | 1 | `Reference withMetadata(Metadata accepted)` _(in SavedHistory.Reference)_ |  |
| 533 | 6 | `Reference pin(Pins owner) throws IOException` _(in SavedHistory.Reference)_ |  |
| 540 | 13 | `HistorySave load() throws IOException` _(in SavedHistory.Reference)_ |  |
| 556 | 41 | **type** `static final class Pins` | Offered graphs own their read backing without writing in a source folder or retaining observations. |
| 562 | 4 | `Pins() throws IOException` _(in SavedHistory.Pins)_ |  |
| 567 | 14 | `Path keep(Path source, String hash) throws IOException` _(in SavedHistory.Pins)_ |  |
| 582 | 5 | `Path verified(Path path, String hash) throws IOException` _(in SavedHistory.Pins)_ |  |
| 588 | 8 | **type** `private record Cleanup(Path folder) implements Runnable` _(in SavedHistory.Pins)_ |  |
| 589 | 6 | `public void run()` _(in SavedHistory.Pins.Cleanup)_ |  |
| 598 | 1 | **type** `record Pinned(List<Reference> references, boolean omitted)` |  |
| 600 | 3 | `static List<Reference> pinAlternatives(List<Reference> alternatives) throws IOException` |  |
| 606 | 4 | `static Pinned pinAvailableAlternatives(List<Reference> alternatives)` | One unavailable graph must not prevent the city or another immutable graph from opening. |
| 611 | 26 | `private static Pinned pinAlternativesRead(List<Reference> alternatives)` |  |
| 638 | 7 | `private static boolean originalName(String stem, String name)` |  |
| 646 | 8 | `private static List<Path> originals(Path folder, String stem) throws IOException` |  |
| 656 | 3 | `static List<Path> candidates(GameFiles files, int slot, String recordingId) throws IOException` | Only this namespace's fixed graph names are visited: never month files or arbitrary descendants. |
| 660 | 4 | `private static List<Path> candidates(GameFiles files, int slot, String recordingId, java.util.Map<Path, Reference> pending) thr...` |  |
| 666 | 7 | `private static List<Path> candidates(GameFiles files, int slot, String recordingId, java.util.Map<Path, Reference> pending, boo...` |  |
| 674 | 25 | `private static List<Path> discoverCandidates(GameFiles files, int slot, String recordingId, java.util.Map<Path, Reference> pend...` |  |
| 700 | 27 | `private static void discoverSlot(GameFiles files, int s, java.util.Set<Path> paths, java.util.Map<Path, Reference> pending, boo...` |  |
| 728 | 10 | `private static void optionalGraphPaths(java.util.Set<Path> paths, Path folder, String stem, boolean[] unavailable)` |  |
| 739 | 6 | `private static void addGraphPaths(java.util.Set<Path> paths, Path folder, String stem) throws IOException` |  |
| 747 | 3 | `static List<Path> graphCandidates(Path folder, String stem) throws IOException` |  |
| 751 | 5 | `private static List<Path> graphCandidatesRead(Path folder, String stem) throws IOException` |  |
| 757 | 3 | **type** `record Selection(Reference winner, List<Reference> alternatives, boolean futureOwn, boolean unavailable)` |  |
| 758 | 1 | `Reference earlier()` _(in SavedHistory.Selection)_ |  |
| 760 | 3 | **type** `record Recovery(Reference winner, List<Reference> alternatives, HistorySave history, Exception sourceProble...` |  |
| 761 | 1 | `Reference earlier()` _(in SavedHistory.Recovery)_ |  |
| 764 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source) throws IOException` |  |
| 768 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth) throws IOException` |  |
| 773 | 6 | `private static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth, java.util.Set<Pat...` |  |
| 780 | 84 | `private static Selection selectRead(GameFiles files, int slot, DataSave city, Reference source, int throughMonth, java.util.Set...` |  |
| 866 | 5 | `private static List<Reference> orderedAlternatives(java.util.Collection<Reference> references)` | Keep every exact byte generation, with the most complete graph first for the singular compatibility door. |
| 873 | 13 | `private static java.util.Set<String> oldSchemaHashes(List<Path> candidates) throws IOException` | Index exact old-schema raw digests once; a generation scan must not rescan its directory for every candidate. |
| 887 | 3 | `private static Reference nativeCandidate(Path candidate, java.util.Set<String> oldSchemaHashes) throws IOException` |  |
| 891 | 9 | `private static Reference nativeCandidateRead(Path candidate, java.util.Set<String> oldSchemaHashes) throws IOException` |  |
| 902 | 4 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth)...` | A readable axis can still hide a bad observation type; try the next proven generation. |
| 907 | 4 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth,...` |  |
| 912 | 32 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth,...` |  |
| 945 | 10 | `static boolean better(Metadata candidate, Metadata current)` |  |
| 957 | 16 | `static boolean shorterAtDestination(Path history, Metadata next) throws IOException` | A shorter branch gets its own identity before the native bundle's unchanged loss guard runs. |
| 975 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip) throws IOException` | Refuse loss before rotating either generation; a short current must never erase a longer backup. |
| 979 | 3 | **type** `interface TrimPermission` |  |
| 980 | 1 | `boolean allows(Path priorFile, Metadata next, Metadata prior) throws IOException` _(in SavedHistory.TrimPermission)_ |  |
| 983 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip, TrimPermission trim) throws IOException` |  |
| 988 | 3 | `static boolean checkReplacement(Path file, Metadata next, boolean gzip, TrimPermission trim) throws IOException` | The native bundle checks the exact owned history metadata before replacing its city. |
| 992 | 21 | `private static boolean checkReplacement(Path file, Metadata next, Path incoming, boolean gzip, TrimPermission trim) throws IOEx...` |  |
| 1015 | 6 | `static Metadata optional(Path file, boolean gzip) throws IOException` |  |
| 1023 | 4 | `static Metadata optionalBackup(Path file, boolean gzip, Path owner)` |  |
| 1029 | 14 | `static boolean destinationNeedsPreservation(Path city, Path history) throws IOException` | The destination's old bytes, never a Save As job's incoming identity, decide preservation. |

