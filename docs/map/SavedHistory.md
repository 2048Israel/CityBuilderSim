# SavedHistory.java - 578 lines · 47 methods · 0 constants · model

`ham/citybuildersim/SavedHistory.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Ownership and time bounds of a saved history, independently of a successful pair write.
> WHY: matching month numbers cannot identify a city, and a fresh writer must rediscover
> unsafe destination history without loading its hundreds of series into the live model.

**Uses:** [GameFiles](GameFiles.md) (19), [HistorySave](HistorySave.md) (16), [DataSave](DataSave.md) (7), [SavedTimeline](SavedTimeline.md) (6), [Recording](Recording.md) (5), [SaveConversions](SaveConversions.md) (4), [CityCalendar](CityCalendar.md) (3), [Game](Game.md) (1)

**Used by (7):** [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [Recording](Recording.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SavedTimeline](SavedTimeline.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 52 | `String cityId, timelineId, pairToken, sourceHash` |  |
| 53 | `java.util.Map<String, Integer> timelineAncestors` |  |
| 54 | `Integer cityMonth, lastMonth, latestYear` |  |
| 55 | `boolean ordered` |  |
| 56 | `final List<Integer> months` |  |
| 308 | `final Path path` |  |
| 309 | `final String hash` |  |
| 310 | `final boolean gzip` |  |
| 311 | `final Metadata metadata` |  |
| 312 | `private final HistoryReader interpretation` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 560 | **type** `final class SavedHistory` | Ownership and time bounds of a saved history, independently of a successful pair write. |
| 20 | 1 | `private SavedHistory()` |  |
| 22 | 4 | `static boolean owned(String cityId, String cityToken, String historyId, String historyToken)` |  |
| 27 | 4 | `static boolean owned(DataSave city, HistorySave history)` |  |
| 32 | 4 | `static boolean owned(Metadata city, Metadata history)` |  |
| 37 | 4 | `static boolean needsPreservation(DataSave city, HistorySave history)` |  |
| 42 | 7 | `static boolean aheadOf(int cityMonth, HistorySave history)` |  |
| 51 | 63 | **type** `static final class Metadata` | Only scalar metadata and the axis are retained; all observations and table cells are skipped. |
| 58 | 3 | `boolean endsAt(int month)` _(in SavedHistory.Metadata)_ |  |
| 62 | 4 | `boolean aheadOf(int month)` _(in SavedHistory.Metadata)_ |  |
| 67 | 11 | `Metadata through(int month)` _(in SavedHistory.Metadata)_ |  |
| 79 | 1 | `private int width(int i)` _(in SavedHistory.Metadata)_ |  |
| 81 | 5 | `long represented()` _(in SavedHistory.Metadata)_ |  |
| 88 | 15 | `boolean contains(Metadata other)` _(in SavedHistory.Metadata)_ | Every interval must be covered, including its gaps; folds need not have equal point counts. |
| 104 | 9 | `private void finish()` _(in SavedHistory.Metadata)_ |  |
| 115 | 1 | `static Metadata read(Path path, boolean history) throws IOException` |  |
| 117 | 6 | `static Metadata read(Path path, boolean history, boolean gzip) throws IOException` |  |
| 125 | 24 | `static boolean verifiesWrittenPair(GameFiles files, int slot, int month, String cityId, String pairToken)` | A completed write is repair evidence only while its exact pair still occupies both disk files. |
| 150 | 1 | **type** `private interface Document<T>` |  |
| 150 | 1 | `T read(java.io.Reader reader) throws IOException` _(in SavedHistory.Document)_ |  |
| 152 | 17 | `private static<T> T verifiedRead(Path path, boolean gzip, String hash, Document<T> document) throws IOException` |  |
| 170 | 79 | `private static Metadata read(java.io.Reader input, boolean history) throws IOException` |  |
| 250 | 16 | `static Metadata of(HistorySave history)` |  |
| 268 | 37 | `static Metadata of(com.google.gson.JsonObject history)` | A converter already owns this tree; inspect its small logical axis without allocating another history DTO. |
| 307 | 77 | **type** `static final class Reference` | A small, verified reference. |
| 314 | 1 | **type** `interface HistoryReader` _(in SavedHistory.Reference)_ |  |
| 314 | 1 | `HistorySave read(Path source) throws IOException` _(in SavedHistory.Reference.HistoryReader)_ |  |
| 316 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata)` _(in SavedHistory.Reference)_ |  |
| 320 | 4 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation)` _(in SavedHistory.Reference)_ |  |
| 325 | 12 | `static Reference converted(Path path, String hash, Metadata metadata, HistoryReader interpretation) throws IOException` _(in SavedHistory.Reference)_ |  |
| 338 | 12 | `static Reference capture(Path path, boolean gzip) throws IOException` _(in SavedHistory.Reference)_ |  |
| 351 | 15 | `private Path resolve() throws IOException` _(in SavedHistory.Reference)_ |  |
| 367 | 1 | `void verify() throws IOException` _(in SavedHistory.Reference)_ |  |
| 369 | 1 | `Reference withMetadata(Metadata accepted)` _(in SavedHistory.Reference)_ |  |
| 371 | 12 | `HistorySave load() throws IOException` _(in SavedHistory.Reference)_ |  |
| 385 | 7 | `private static boolean originalName(String stem, String name)` |  |
| 393 | 8 | `private static List<Path> originals(Path folder, String stem) throws IOException` |  |
| 403 | 16 | `static List<Path> candidates(GameFiles files, int slot, String recordingId) throws IOException` | Only this namespace's fixed graph names are visited: never month files or arbitrary descendants. |
| 420 | 5 | `private static void addGraphPaths(java.util.Set<Path> paths, Path folder, String stem) throws IOException` |  |
| 426 | 5 | `static List<Path> graphCandidates(Path folder, String stem) throws IOException` |  |
| 432 | 1 | **type** `record Selection(Reference winner, Reference earlier, boolean futureOwn)` |  |
| 433 | 1 | **type** `record Recovery(Reference winner, Reference earlier, HistorySave history, Exception sourceProblem, boolean ...` |  |
| 435 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source) throws IOException` |  |
| 439 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth) throws IOException` |  |
| 443 | 31 | `private static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth, java.util.Set<Pat...` |  |
| 475 | 6 | `private static Reference nativeCandidate(Path candidate) throws IOException` |  |
| 483 | 4 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth)...` | A readable axis can still hide a bad observation type; try the next proven generation. |
| 488 | 25 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth,...` |  |
| 514 | 10 | `static boolean better(Metadata candidate, Metadata current)` |  |
| 526 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip) throws IOException` | Refuse loss before rotating either generation; a short current must never erase a longer backup. |
| 530 | 3 | **type** `interface TrimPermission` |  |
| 531 | 1 | `boolean allows(Path priorFile, Metadata next, Metadata prior) throws IOException` _(in SavedHistory.TrimPermission)_ |  |
| 534 | 21 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip, TrimPermission trim) throws IOException` |  |
| 556 | 6 | `static Metadata optional(Path file, boolean gzip) throws IOException` |  |
| 564 | 14 | `static boolean destinationNeedsPreservation(Path city, Path history) throws IOException` | The destination's old bytes, never a Save As job's incoming identity, decide preservation. |

