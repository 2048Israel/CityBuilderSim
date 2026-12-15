# SavedHistory.java - 793 lines · 64 methods · 1 constants · model

`ham/citybuildersim/SavedHistory.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Ownership and time bounds of a saved history, independently of a successful pair write.
> WHY: matching month numbers cannot identify a city, and a fresh writer must rediscover
> unsafe destination history without loading its hundreds of series into the live model.

**Uses:** [GameFiles](GameFiles.md) (24), [HistorySave](HistorySave.md) (16), [SaveConversions](SaveConversions.md) (10), [DataSave](DataSave.md) (8), [SavedTimeline](SavedTimeline.md) (8), [Recording](Recording.md) (5), [CityCalendar](CityCalendar.md) (3), [SavedGenerations](SavedGenerations.md) (2), [Game](Game.md) (1), [TempDirs](TempDirs.md) (1), [PendingHistories](PendingHistories.md) (1), [SavedBackups](SavedBackups.md) (1)

**Used by (13):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [NewGameCheck](NewGameCheck.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SavedBackups](SavedBackups.md), [SavedGenerations](SavedGenerations.md), [SavedTimeline](SavedTimeline.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 449 | `SavedHistory.Pins.CLEANER` | `java.lang.ref.Cleaner.create()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 52 | `String cityId, timelineId, pairToken, sourceHash, legacyCityId` |  |
| 53 | `String originSourceHash, originSnapshotHash` |  |
| 54 | `java.util.Map<String, Integer> timelineAncestors` |  |
| 55 | `Integer cityMonth, lastMonth, latestYear` |  |
| 56 | `Long mapStamp` |  |
| 57 | `boolean ordered` |  |
| 58 | `final List<Integer> months` |  |
| 349 | `final Path path` |  |
| 350 | `final String hash` |  |
| 351 | `final boolean gzip` |  |
| 352 | `final Metadata metadata` |  |
| 353 | `private final HistoryReader interpretation` |  |
| 354 | `private final ReaderPin readerPin` |  |
| 355 | `private final Pins pins` |  |
| 356 | `private final Path readPath` |  |
| 450 | `private final Path folder` |  |
| 451 | `private final java.util.Map<String, Path> files` |  |
| 452 | `private final java.lang.ref.Cleaner.Cleanable cleanable` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 775 | **type** `final class SavedHistory` | Ownership and time bounds of a saved history, independently of a successful pair write. |
| 20 | 1 | `private SavedHistory()` |  |
| 22 | 4 | `static boolean owned(String cityId, String cityToken, String historyId, String historyToken)` |  |
| 27 | 4 | `static boolean owned(DataSave city, HistorySave history)` |  |
| 32 | 4 | `static boolean owned(Metadata city, Metadata history)` |  |
| 37 | 4 | `static boolean needsPreservation(DataSave city, HistorySave history)` |  |
| 42 | 7 | `static boolean aheadOf(int cityMonth, HistorySave history)` |  |
| 51 | 65 | **type** `static final class Metadata` | Only scalar metadata and the axis are retained; all observations and table cells are skipped. |
| 60 | 3 | `boolean endsAt(int month)` _(in SavedHistory.Metadata)_ |  |
| 64 | 4 | `boolean aheadOf(int month)` _(in SavedHistory.Metadata)_ |  |
| 69 | 11 | `Metadata through(int month)` _(in SavedHistory.Metadata)_ |  |
| 81 | 1 | `private int width(int i)` _(in SavedHistory.Metadata)_ |  |
| 83 | 5 | `long represented()` _(in SavedHistory.Metadata)_ |  |
| 90 | 15 | `boolean contains(Metadata other)` _(in SavedHistory.Metadata)_ | Every interval must be covered, including its gaps; folds need not have equal point counts. |
| 106 | 9 | `private void finish()` _(in SavedHistory.Metadata)_ |  |
| 117 | 1 | `static Metadata read(Path path, boolean history) throws IOException` |  |
| 119 | 6 | `static Metadata read(Path path, boolean history, boolean gzip) throws IOException` |  |
| 127 | 25 | `static boolean verifiesWrittenPair(GameFiles files, int slot, int month, String cityId, String pairToken)` | A completed write is repair evidence only while its exact pair still occupies both disk files. |
| 153 | 1 | **type** `private interface Document<T>` |  |
| 153 | 1 | `T read(java.io.Reader reader) throws IOException` _(in SavedHistory.Document)_ |  |
| 155 | 17 | `private static<T> T verifiedRead(Path path, boolean gzip, String hash, Document<T> document) throws IOException` |  |
| 173 | 117 | `static Metadata read(java.io.Reader input, boolean history) throws IOException` |  |
| 291 | 16 | `static Metadata of(HistorySave history)` |  |
| 309 | 37 | `static Metadata of(com.google.gson.JsonObject history)` | A converter already owns this tree; inspect its small logical axis without allocating another history DTO. |
| 348 | 98 | **type** `static final class Reference` | A small, verified reference. |
| 358 | 1 | **type** `interface HistoryReader` _(in SavedHistory.Reference)_ |  |
| 358 | 1 | `HistorySave read(Path source) throws IOException` _(in SavedHistory.Reference.HistoryReader)_ |  |
| 359 | 1 | **type** `interface ReaderPin` _(in SavedHistory.Reference)_ |  |
| 359 | 1 | `HistoryReader freeze(Pins pins) throws IOException` _(in SavedHistory.Reference.ReaderPin)_ |  |
| 361 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata)` _(in SavedHistory.Reference)_ |  |
| 365 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation)` _(in SavedHistory.Reference)_ |  |
| 369 | 5 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation, ReaderPin readerPin, P...` _(in SavedHistory.Reference)_ |  |
| 375 | 12 | `static Reference converted(Path path, String hash, Metadata metadata, HistoryReader interpretation, ReaderPin readerPin) throws...` _(in SavedHistory.Reference)_ |  |
| 388 | 3 | `static Reference capture(Path path, boolean gzip) throws IOException` _(in SavedHistory.Reference)_ |  |
| 392 | 11 | `private static Reference capture(Path path, boolean gzip, String hash) throws IOException` _(in SavedHistory.Reference)_ |  |
| 404 | 15 | `private Path resolve() throws IOException` _(in SavedHistory.Reference)_ |  |
| 420 | 1 | `void verify() throws IOException` _(in SavedHistory.Reference)_ |  |
| 422 | 1 | `boolean interpreted()` _(in SavedHistory.Reference)_ |  |
| 424 | 1 | `Reference withMetadata(Metadata accepted)` _(in SavedHistory.Reference)_ |  |
| 426 | 6 | `Reference pin(Pins owner) throws IOException` _(in SavedHistory.Reference)_ |  |
| 433 | 12 | `HistorySave load() throws IOException` _(in SavedHistory.Reference)_ |  |
| 448 | 41 | **type** `static final class Pins` | Offered graphs own their read backing without writing in a source folder or retaining observations. |
| 454 | 4 | `Pins() throws IOException` _(in SavedHistory.Pins)_ |  |
| 459 | 14 | `Path keep(Path source, String hash) throws IOException` _(in SavedHistory.Pins)_ |  |
| 474 | 5 | `Path verified(Path path, String hash) throws IOException` _(in SavedHistory.Pins)_ |  |
| 480 | 8 | **type** `private record Cleanup(Path folder) implements Runnable` _(in SavedHistory.Pins)_ |  |
| 481 | 6 | `public void run()` _(in SavedHistory.Pins.Cleanup)_ |  |
| 490 | 9 | `static List<Reference> pinAlternatives(List<Reference> alternatives) throws IOException` |  |
| 500 | 7 | `private static boolean originalName(String stem, String name)` |  |
| 508 | 8 | `private static List<Path> originals(Path folder, String stem) throws IOException` |  |
| 518 | 3 | `static List<Path> candidates(GameFiles files, int slot, String recordingId) throws IOException` | Only this namespace's fixed graph names are visited: never month files or arbitrary descendants. |
| 522 | 38 | `private static List<Path> candidates(GameFiles files, int slot, String recordingId, java.util.Map<Path, Reference> pending) thr...` |  |
| 561 | 5 | `private static void addGraphPaths(java.util.Set<Path> paths, Path folder, String stem) throws IOException` |  |
| 567 | 5 | `static List<Path> graphCandidates(Path folder, String stem) throws IOException` |  |
| 573 | 3 | **type** `record Selection(Reference winner, List<Reference> alternatives, boolean futureOwn)` |  |
| 574 | 1 | `Reference earlier()` _(in SavedHistory.Selection)_ |  |
| 576 | 3 | **type** `record Recovery(Reference winner, List<Reference> alternatives, HistorySave history, Exception sourceProble...` |  |
| 577 | 1 | `Reference earlier()` _(in SavedHistory.Recovery)_ |  |
| 580 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source) throws IOException` |  |
| 584 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth) throws IOException` |  |
| 588 | 64 | `private static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth, java.util.Set<Pat...` |  |
| 654 | 5 | `private static List<Reference> orderedAlternatives(java.util.Collection<Reference> references)` | Keep every exact byte generation, with the most complete graph first for the singular compatibility door. |
| 661 | 13 | `private static java.util.Set<String> oldSchemaHashes(List<Path> candidates) throws IOException` | Index exact old-schema raw digests once; a generation scan must not rescan its directory for every candidate. |
| 675 | 9 | `private static Reference nativeCandidate(Path candidate, java.util.Set<String> oldSchemaHashes) throws IOException` |  |
| 686 | 4 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth)...` | A readable axis can still hide a bad observation type; try the next proven generation. |
| 691 | 28 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth,...` |  |
| 720 | 10 | `static boolean better(Metadata candidate, Metadata current)` |  |
| 732 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip) throws IOException` | Refuse loss before rotating either generation; a short current must never erase a longer backup. |
| 736 | 3 | **type** `interface TrimPermission` |  |
| 737 | 1 | `boolean allows(Path priorFile, Metadata next, Metadata prior) throws IOException` _(in SavedHistory.TrimPermission)_ |  |
| 740 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip, TrimPermission trim) throws IOException` |  |
| 745 | 3 | `static boolean checkReplacement(Path file, Metadata next, boolean gzip, TrimPermission trim) throws IOException` | The native bundle checks the exact owned history metadata before replacing its city. |
| 749 | 21 | `private static boolean checkReplacement(Path file, Metadata next, Path incoming, boolean gzip, TrimPermission trim) throws IOEx...` |  |
| 771 | 6 | `static Metadata optional(Path file, boolean gzip) throws IOException` |  |
| 779 | 14 | `static boolean destinationNeedsPreservation(Path city, Path history) throws IOException` | The destination's old bytes, never a Save As job's incoming identity, decide preservation. |

