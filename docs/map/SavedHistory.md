# SavedHistory.java - 672 lines · 55 methods · 0 constants · model

`ham/citybuildersim/SavedHistory.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Ownership and time bounds of a saved history, independently of a successful pair write.
> WHY: matching month numbers cannot identify a city, and a fresh writer must rediscover
> unsafe destination history without loading its hundreds of series into the live model.

**Uses:** [GameFiles](GameFiles.md) (21), [HistorySave](HistorySave.md) (16), [DataSave](DataSave.md) (8), [SavedTimeline](SavedTimeline.md) (7), [SaveConversions](SaveConversions.md) (7), [Recording](Recording.md) (5), [CityCalendar](CityCalendar.md) (3), [Game](Game.md) (1)

**Used by (10):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SavedGenerations](SavedGenerations.md), [SavedTimeline](SavedTimeline.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 52 | `String cityId, timelineId, pairToken, sourceHash, legacyCityId` |  |
| 53 | `String originSourceHash, originSnapshotHash` |  |
| 54 | `java.util.Map<String, Integer> timelineAncestors` |  |
| 55 | `Integer cityMonth, lastMonth, latestYear` |  |
| 56 | `boolean ordered` |  |
| 57 | `final List<Integer> months` |  |
| 344 | `final Path path` |  |
| 345 | `final String hash` |  |
| 346 | `final boolean gzip` |  |
| 347 | `final Metadata metadata` |  |
| 348 | `private final HistoryReader interpretation` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 654 | **type** `final class SavedHistory` | Ownership and time bounds of a saved history, independently of a successful pair write. |
| 20 | 1 | `private SavedHistory()` |  |
| 22 | 4 | `static boolean owned(String cityId, String cityToken, String historyId, String historyToken)` |  |
| 27 | 4 | `static boolean owned(DataSave city, HistorySave history)` |  |
| 32 | 4 | `static boolean owned(Metadata city, Metadata history)` |  |
| 37 | 4 | `static boolean needsPreservation(DataSave city, HistorySave history)` |  |
| 42 | 7 | `static boolean aheadOf(int cityMonth, HistorySave history)` |  |
| 51 | 64 | **type** `static final class Metadata` | Only scalar metadata and the axis are retained; all observations and table cells are skipped. |
| 59 | 3 | `boolean endsAt(int month)` _(in SavedHistory.Metadata)_ |  |
| 63 | 4 | `boolean aheadOf(int month)` _(in SavedHistory.Metadata)_ |  |
| 68 | 11 | `Metadata through(int month)` _(in SavedHistory.Metadata)_ |  |
| 80 | 1 | `private int width(int i)` _(in SavedHistory.Metadata)_ |  |
| 82 | 5 | `long represented()` _(in SavedHistory.Metadata)_ |  |
| 89 | 15 | `boolean contains(Metadata other)` _(in SavedHistory.Metadata)_ | Every interval must be covered, including its gaps; folds need not have equal point counts. |
| 105 | 9 | `private void finish()` _(in SavedHistory.Metadata)_ |  |
| 116 | 1 | `static Metadata read(Path path, boolean history) throws IOException` |  |
| 118 | 6 | `static Metadata read(Path path, boolean history, boolean gzip) throws IOException` |  |
| 126 | 25 | `static boolean verifiesWrittenPair(GameFiles files, int slot, int month, String cityId, String pairToken)` | A completed write is repair evidence only while its exact pair still occupies both disk files. |
| 152 | 1 | **type** `private interface Document<T>` |  |
| 152 | 1 | `T read(java.io.Reader reader) throws IOException` _(in SavedHistory.Document)_ |  |
| 154 | 17 | `private static<T> T verifiedRead(Path path, boolean gzip, String hash, Document<T> document) throws IOException` |  |
| 172 | 113 | `static Metadata read(java.io.Reader input, boolean history) throws IOException` |  |
| 286 | 16 | `static Metadata of(HistorySave history)` |  |
| 304 | 37 | `static Metadata of(com.google.gson.JsonObject history)` | A converter already owns this tree; inspect its small logical axis without allocating another history DTO. |
| 343 | 82 | **type** `static final class Reference` | A small, verified reference. |
| 350 | 1 | **type** `interface HistoryReader` _(in SavedHistory.Reference)_ |  |
| 350 | 1 | `HistorySave read(Path source) throws IOException` _(in SavedHistory.Reference.HistoryReader)_ |  |
| 352 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata)` _(in SavedHistory.Reference)_ |  |
| 356 | 4 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation)` _(in SavedHistory.Reference)_ |  |
| 361 | 12 | `static Reference converted(Path path, String hash, Metadata metadata, HistoryReader interpretation) throws IOException` _(in SavedHistory.Reference)_ |  |
| 374 | 3 | `static Reference capture(Path path, boolean gzip) throws IOException` _(in SavedHistory.Reference)_ |  |
| 378 | 11 | `private static Reference capture(Path path, boolean gzip, String hash) throws IOException` _(in SavedHistory.Reference)_ |  |
| 390 | 15 | `private Path resolve() throws IOException` _(in SavedHistory.Reference)_ |  |
| 406 | 1 | `void verify() throws IOException` _(in SavedHistory.Reference)_ |  |
| 408 | 1 | `boolean interpreted()` _(in SavedHistory.Reference)_ |  |
| 410 | 1 | `Reference withMetadata(Metadata accepted)` _(in SavedHistory.Reference)_ |  |
| 412 | 12 | `HistorySave load() throws IOException` _(in SavedHistory.Reference)_ |  |
| 426 | 7 | `private static boolean originalName(String stem, String name)` |  |
| 434 | 8 | `private static List<Path> originals(Path folder, String stem) throws IOException` |  |
| 444 | 16 | `static List<Path> candidates(GameFiles files, int slot, String recordingId) throws IOException` | Only this namespace's fixed graph names are visited: never month files or arbitrary descendants. |
| 461 | 5 | `private static void addGraphPaths(java.util.Set<Path> paths, Path folder, String stem) throws IOException` |  |
| 467 | 5 | `static List<Path> graphCandidates(Path folder, String stem) throws IOException` |  |
| 473 | 3 | **type** `record Selection(Reference winner, List<Reference> alternatives, boolean futureOwn)` |  |
| 474 | 1 | `Reference earlier()` _(in SavedHistory.Selection)_ |  |
| 476 | 3 | **type** `record Recovery(Reference winner, List<Reference> alternatives, HistorySave history, Exception sourceProble...` |  |
| 477 | 1 | `Reference earlier()` _(in SavedHistory.Recovery)_ |  |
| 480 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source) throws IOException` |  |
| 484 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth) throws IOException` |  |
| 488 | 43 | `private static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth, java.util.Set<Pat...` |  |
| 533 | 5 | `private static List<Reference> orderedAlternatives(java.util.Collection<Reference> references)` | Keep every exact byte generation, with the most complete graph first for the singular compatibility door. |
| 540 | 13 | `private static java.util.Set<String> oldSchemaHashes(List<Path> candidates) throws IOException` | Index exact old-schema raw digests once; a generation scan must not rescan its directory for every candidate. |
| 554 | 9 | `private static Reference nativeCandidate(Path candidate, java.util.Set<String> oldSchemaHashes) throws IOException` |  |
| 565 | 4 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth)...` | A readable axis can still hide a bad observation type; try the next proven generation. |
| 570 | 28 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth,...` |  |
| 599 | 10 | `static boolean better(Metadata candidate, Metadata current)` |  |
| 611 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip) throws IOException` | Refuse loss before rotating either generation; a short current must never erase a longer backup. |
| 615 | 3 | **type** `interface TrimPermission` |  |
| 616 | 1 | `boolean allows(Path priorFile, Metadata next, Metadata prior) throws IOException` _(in SavedHistory.TrimPermission)_ |  |
| 619 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip, TrimPermission trim) throws IOException` |  |
| 624 | 3 | `static boolean checkReplacement(Path file, Metadata next, boolean gzip, TrimPermission trim) throws IOException` | The native bundle checks the exact owned history metadata before replacing its city. |
| 628 | 21 | `private static boolean checkReplacement(Path file, Metadata next, Path incoming, boolean gzip, TrimPermission trim) throws IOEx...` |  |
| 650 | 6 | `static Metadata optional(Path file, boolean gzip) throws IOException` |  |
| 658 | 14 | `static boolean destinationNeedsPreservation(Path city, Path history) throws IOException` | The destination's old bytes, never a Save As job's incoming identity, decide preservation. |

