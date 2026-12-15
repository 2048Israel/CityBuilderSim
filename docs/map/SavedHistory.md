# SavedHistory.java - 886 lines · 70 methods · 1 constants · model

`ham/citybuildersim/SavedHistory.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Ownership and time bounds of a saved history, independently of a successful pair write.
> WHY: matching month numbers cannot identify a city, and a fresh writer must rediscover
> unsafe destination history without loading its hundreds of series into the live model.

**Uses:** [GameFiles](GameFiles.md) (26), [HistorySave](HistorySave.md) (17), [SavedTimeline](SavedTimeline.md) (14), [SaveConversions](SaveConversions.md) (14), [DataSave](DataSave.md) (9), [Recording](Recording.md) (5), [CityCalendar](CityCalendar.md) (3), [Game](Game.md) (2), [SavedGenerations](SavedGenerations.md) (2), [TempDirs](TempDirs.md) (1), [PendingHistories](PendingHistories.md) (1), [SavedBackups](SavedBackups.md) (1)

**Used by (15):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [NewGameCheck](NewGameCheck.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedGenerations](SavedGenerations.md), [SavedTimeline](SavedTimeline.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 459 | `SavedHistory.Pins.CLEANER` | `java.lang.ref.Cleaner.create()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 62 | `String cityId, timelineId, pairToken, sourceHash, legacyCityId` |  |
| 63 | `String originSourceHash, originSnapshotHash` |  |
| 64 | `java.util.Map<String, Integer> timelineAncestors` |  |
| 65 | `Integer cityMonth, lastMonth, latestYear` |  |
| 66 | `Long mapStamp` |  |
| 67 | `boolean ordered` |  |
| 68 | `final List<Integer> months` |  |
| 359 | `final Path path` |  |
| 360 | `final String hash` |  |
| 361 | `final boolean gzip` |  |
| 362 | `final Metadata metadata` |  |
| 363 | `private final HistoryReader interpretation` |  |
| 364 | `private final ReaderPin readerPin` |  |
| 365 | `private final Pins pins` |  |
| 366 | `private final Path readPath` |  |
| 460 | `private final Path folder` |  |
| 461 | `private final java.util.Map<String, Path> files` |  |
| 462 | `private final java.lang.ref.Cleaner.Cleanable cleanable` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 868 | **type** `final class SavedHistory` | Ownership and time bounds of a saved history, independently of a successful pair write. |
| 20 | 1 | `private SavedHistory()` |  |
| 22 | 4 | `static boolean owned(String cityId, String cityToken, String historyId, String historyToken)` |  |
| 27 | 4 | `static boolean owned(DataSave city, HistorySave history)` |  |
| 32 | 4 | `static boolean owned(Metadata city, Metadata history)` |  |
| 38 | 8 | `static boolean nativePrefix(SavedTimeline.Context city, Metadata history)` | A native bundle may retain an exact earlier prefix without reconstructing its missing months. |
| 47 | 4 | `static boolean needsPreservation(DataSave city, HistorySave history)` |  |
| 52 | 7 | `static boolean aheadOf(int cityMonth, HistorySave history)` |  |
| 61 | 65 | **type** `static final class Metadata` | Only scalar metadata and the axis are retained; all observations and table cells are skipped. |
| 70 | 3 | `boolean endsAt(int month)` _(in SavedHistory.Metadata)_ |  |
| 74 | 4 | `boolean aheadOf(int month)` _(in SavedHistory.Metadata)_ |  |
| 79 | 11 | `Metadata through(int month)` _(in SavedHistory.Metadata)_ |  |
| 91 | 1 | `private int width(int i)` _(in SavedHistory.Metadata)_ |  |
| 93 | 5 | `long represented()` _(in SavedHistory.Metadata)_ |  |
| 100 | 15 | `boolean contains(Metadata other)` _(in SavedHistory.Metadata)_ | Every interval must be covered, including its gaps; folds need not have equal point counts. |
| 116 | 9 | `private void finish()` _(in SavedHistory.Metadata)_ |  |
| 127 | 1 | `static Metadata read(Path path, boolean history) throws IOException` |  |
| 129 | 6 | `static Metadata read(Path path, boolean history, boolean gzip) throws IOException` |  |
| 137 | 25 | `static boolean verifiesWrittenPair(GameFiles files, int slot, int month, String cityId, String pairToken)` | A completed write is repair evidence only while its exact pair still occupies both disk files. |
| 163 | 1 | **type** `private interface Document<T>` |  |
| 163 | 1 | `T read(java.io.Reader reader) throws IOException` _(in SavedHistory.Document)_ |  |
| 165 | 17 | `private static<T> T verifiedRead(Path path, boolean gzip, String hash, Document<T> document) throws IOException` |  |
| 183 | 117 | `static Metadata read(java.io.Reader input, boolean history) throws IOException` |  |
| 301 | 16 | `static Metadata of(HistorySave history)` |  |
| 319 | 37 | `static Metadata of(com.google.gson.JsonObject history)` | A converter already owns this tree; inspect its small logical axis without allocating another history DTO. |
| 358 | 98 | **type** `static final class Reference` | A small, verified reference. |
| 368 | 1 | **type** `interface HistoryReader` _(in SavedHistory.Reference)_ |  |
| 368 | 1 | `HistorySave read(Path source) throws IOException` _(in SavedHistory.Reference.HistoryReader)_ |  |
| 369 | 1 | **type** `interface ReaderPin` _(in SavedHistory.Reference)_ |  |
| 369 | 1 | `HistoryReader freeze(Pins pins) throws IOException` _(in SavedHistory.Reference.ReaderPin)_ |  |
| 371 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata)` _(in SavedHistory.Reference)_ |  |
| 375 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation)` _(in SavedHistory.Reference)_ |  |
| 379 | 5 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation, ReaderPin readerPin, P...` _(in SavedHistory.Reference)_ |  |
| 385 | 12 | `static Reference converted(Path path, String hash, Metadata metadata, HistoryReader interpretation, ReaderPin readerPin) throws...` _(in SavedHistory.Reference)_ |  |
| 398 | 3 | `static Reference capture(Path path, boolean gzip) throws IOException` _(in SavedHistory.Reference)_ |  |
| 402 | 11 | `private static Reference capture(Path path, boolean gzip, String hash) throws IOException` _(in SavedHistory.Reference)_ |  |
| 414 | 15 | `private Path resolve() throws IOException` _(in SavedHistory.Reference)_ |  |
| 430 | 1 | `void verify() throws IOException` _(in SavedHistory.Reference)_ |  |
| 432 | 1 | `boolean interpreted()` _(in SavedHistory.Reference)_ |  |
| 434 | 1 | `Reference withMetadata(Metadata accepted)` _(in SavedHistory.Reference)_ |  |
| 436 | 6 | `Reference pin(Pins owner) throws IOException` _(in SavedHistory.Reference)_ |  |
| 443 | 12 | `HistorySave load() throws IOException` _(in SavedHistory.Reference)_ |  |
| 458 | 41 | **type** `static final class Pins` | Offered graphs own their read backing without writing in a source folder or retaining observations. |
| 464 | 4 | `Pins() throws IOException` _(in SavedHistory.Pins)_ |  |
| 469 | 14 | `Path keep(Path source, String hash) throws IOException` _(in SavedHistory.Pins)_ |  |
| 484 | 5 | `Path verified(Path path, String hash) throws IOException` _(in SavedHistory.Pins)_ |  |
| 490 | 8 | **type** `private record Cleanup(Path folder) implements Runnable` _(in SavedHistory.Pins)_ |  |
| 491 | 6 | `public void run()` _(in SavedHistory.Pins.Cleanup)_ |  |
| 500 | 1 | **type** `record Pinned(List<Reference> references, boolean omitted)` |  |
| 502 | 3 | `static List<Reference> pinAlternatives(List<Reference> alternatives) throws IOException` |  |
| 507 | 25 | `static Pinned pinAvailableAlternatives(List<Reference> alternatives)` | One unavailable graph must not prevent the city or another immutable graph from opening. |
| 533 | 7 | `private static boolean originalName(String stem, String name)` |  |
| 541 | 8 | `private static List<Path> originals(Path folder, String stem) throws IOException` |  |
| 551 | 3 | `static List<Path> candidates(GameFiles files, int slot, String recordingId) throws IOException` | Only this namespace's fixed graph names are visited: never month files or arbitrary descendants. |
| 555 | 4 | `private static List<Path> candidates(GameFiles files, int slot, String recordingId, java.util.Map<Path, Reference> pending) thr...` |  |
| 560 | 41 | `private static List<Path> candidates(GameFiles files, int slot, String recordingId, java.util.Map<Path, Reference> pending, boo...` |  |
| 602 | 10 | `private static void optionalGraphPaths(java.util.Set<Path> paths, Path folder, String stem, boolean[] unavailable)` |  |
| 613 | 5 | `private static void addGraphPaths(java.util.Set<Path> paths, Path folder, String stem) throws IOException` |  |
| 619 | 5 | `static List<Path> graphCandidates(Path folder, String stem) throws IOException` |  |
| 625 | 3 | **type** `record Selection(Reference winner, List<Reference> alternatives, boolean futureOwn, boolean unavailable)` |  |
| 626 | 1 | `Reference earlier()` _(in SavedHistory.Selection)_ |  |
| 628 | 3 | **type** `record Recovery(Reference winner, List<Reference> alternatives, HistorySave history, Exception sourceProble...` |  |
| 629 | 1 | `Reference earlier()` _(in SavedHistory.Recovery)_ |  |
| 632 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source) throws IOException` |  |
| 636 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth) throws IOException` |  |
| 640 | 80 | `private static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth, java.util.Set<Pat...` |  |
| 722 | 5 | `private static List<Reference> orderedAlternatives(java.util.Collection<Reference> references)` | Keep every exact byte generation, with the most complete graph first for the singular compatibility door. |
| 729 | 13 | `private static java.util.Set<String> oldSchemaHashes(List<Path> candidates) throws IOException` | Index exact old-schema raw digests once; a generation scan must not rescan its directory for every candidate. |
| 743 | 9 | `private static Reference nativeCandidate(Path candidate, java.util.Set<String> oldSchemaHashes) throws IOException` |  |
| 754 | 4 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth)...` | A readable axis can still hide a bad observation type; try the next proven generation. |
| 759 | 4 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth,...` |  |
| 764 | 30 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth,...` |  |
| 795 | 10 | `static boolean better(Metadata candidate, Metadata current)` |  |
| 807 | 16 | `static boolean shorterAtDestination(Path history, Metadata next) throws IOException` | A shorter branch gets its own identity before the native bundle's unchanged loss guard runs. |
| 825 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip) throws IOException` | Refuse loss before rotating either generation; a short current must never erase a longer backup. |
| 829 | 3 | **type** `interface TrimPermission` |  |
| 830 | 1 | `boolean allows(Path priorFile, Metadata next, Metadata prior) throws IOException` _(in SavedHistory.TrimPermission)_ |  |
| 833 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip, TrimPermission trim) throws IOException` |  |
| 838 | 3 | `static boolean checkReplacement(Path file, Metadata next, boolean gzip, TrimPermission trim) throws IOException` | The native bundle checks the exact owned history metadata before replacing its city. |
| 842 | 21 | `private static boolean checkReplacement(Path file, Metadata next, Path incoming, boolean gzip, TrimPermission trim) throws IOEx...` |  |
| 864 | 6 | `static Metadata optional(Path file, boolean gzip) throws IOException` |  |
| 872 | 14 | `static boolean destinationNeedsPreservation(Path city, Path history) throws IOException` | The destination's old bytes, never a Save As job's incoming identity, decide preservation. |

