# SavedHistory.java - 530 lines · 43 methods · 0 constants · model

`ham/citybuildersim/SavedHistory.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Ownership and time bounds of a saved history, independently of a successful pair write.
> WHY: matching month numbers cannot identify a city, and a fresh writer must rediscover
> unsafe destination history without loading its hundreds of series into the live model.

**Uses:** [GameFiles](GameFiles.md) (19), [HistorySave](HistorySave.md) (15), [DataSave](DataSave.md) (7), [Recording](Recording.md) (5), [SaveConversions](SaveConversions.md) (4), [CityCalendar](CityCalendar.md) (3), [Game](Game.md) (1)

**Used by (6):** [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [Recording](Recording.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 47 | `String cityId, pairToken, sourceHash` |  |
| 48 | `Integer cityMonth, lastMonth, latestYear` |  |
| 49 | `boolean ordered` |  |
| 50 | `final List<Integer> months` |  |
| 284 | `final Path path` |  |
| 285 | `final String hash` |  |
| 286 | `final boolean gzip` |  |
| 287 | `final Metadata metadata` |  |
| 288 | `private final HistoryReader interpretation` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 512 | **type** `final class SavedHistory` | Ownership and time bounds of a saved history, independently of a successful pair write. |
| 20 | 1 | `private SavedHistory()` |  |
| 22 | 4 | `static boolean owned(String cityId, String cityToken, String historyId, String historyToken)` |  |
| 27 | 4 | `static boolean owned(DataSave city, HistorySave history)` |  |
| 32 | 4 | `static boolean needsPreservation(DataSave city, HistorySave history)` |  |
| 37 | 7 | `static boolean aheadOf(int cityMonth, HistorySave history)` |  |
| 46 | 61 | **type** `static final class Metadata` | Only scalar metadata and the axis are retained; all observations and table cells are skipped. |
| 52 | 3 | `boolean endsAt(int month)` _(in SavedHistory.Metadata)_ |  |
| 56 | 4 | `boolean aheadOf(int month)` _(in SavedHistory.Metadata)_ |  |
| 61 | 10 | `Metadata through(int month)` _(in SavedHistory.Metadata)_ |  |
| 72 | 1 | `private int width(int i)` _(in SavedHistory.Metadata)_ |  |
| 74 | 5 | `long represented()` _(in SavedHistory.Metadata)_ |  |
| 81 | 15 | `boolean contains(Metadata other)` _(in SavedHistory.Metadata)_ | Every interval must be covered, including its gaps; folds need not have equal point counts. |
| 97 | 9 | `private void finish()` _(in SavedHistory.Metadata)_ |  |
| 108 | 1 | `static Metadata read(Path path, boolean history) throws IOException` |  |
| 110 | 6 | `static Metadata read(Path path, boolean history, boolean gzip) throws IOException` |  |
| 118 | 23 | `static boolean verifiesWrittenPair(GameFiles files, int slot, int month, String cityId, String pairToken)` | A completed write is repair evidence only while its exact pair still occupies both disk files. |
| 142 | 1 | **type** `private interface Document<T>` |  |
| 142 | 1 | `T read(java.io.Reader reader) throws IOException` _(in SavedHistory.Document)_ |  |
| 144 | 17 | `private static<T> T verifiedRead(Path path, boolean gzip, String hash, Document<T> document) throws IOException` |  |
| 162 | 71 | `private static Metadata read(java.io.Reader input, boolean history) throws IOException` |  |
| 234 | 15 | `static Metadata of(HistorySave history)` |  |
| 251 | 30 | `static Metadata of(com.google.gson.JsonObject history)` | A converter already owns this tree; inspect its small logical axis without allocating another history DTO. |
| 283 | 75 | **type** `static final class Reference` | A small, verified reference. |
| 290 | 1 | **type** `interface HistoryReader` _(in SavedHistory.Reference)_ |  |
| 290 | 1 | `HistorySave read(Path source) throws IOException` _(in SavedHistory.Reference.HistoryReader)_ |  |
| 292 | 3 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata)` _(in SavedHistory.Reference)_ |  |
| 296 | 4 | `private Reference(Path path, String hash, boolean gzip, Metadata metadata, HistoryReader interpretation)` _(in SavedHistory.Reference)_ |  |
| 301 | 12 | `static Reference converted(Path path, String hash, Metadata metadata, HistoryReader interpretation) throws IOException` _(in SavedHistory.Reference)_ |  |
| 314 | 12 | `static Reference capture(Path path, boolean gzip) throws IOException` _(in SavedHistory.Reference)_ |  |
| 327 | 15 | `private Path resolve() throws IOException` _(in SavedHistory.Reference)_ |  |
| 343 | 1 | `void verify() throws IOException` _(in SavedHistory.Reference)_ |  |
| 345 | 12 | `HistorySave load() throws IOException` _(in SavedHistory.Reference)_ |  |
| 359 | 6 | `private static boolean originalName(String stem, String name)` |  |
| 366 | 8 | `private static List<Path> originals(Path folder, String stem) throws IOException` |  |
| 376 | 16 | `static List<Path> candidates(GameFiles files, int slot, String recordingId) throws IOException` | Only this namespace's fixed graph names are visited: never month files or arbitrary descendants. |
| 393 | 5 | `private static void addGraphPaths(java.util.Set<Path> paths, Path folder, String stem) throws IOException` |  |
| 399 | 1 | **type** `record Selection(Reference winner, Reference earlier)` |  |
| 400 | 1 | **type** `record Recovery(Reference winner, Reference earlier, HistorySave history, Exception sourceProblem)` |  |
| 402 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source) throws IOException` |  |
| 406 | 3 | `static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth) throws IOException` |  |
| 410 | 26 | `private static Selection select(GameFiles files, int slot, DataSave city, Reference source, int throughMonth, java.util.Set<Pat...` |  |
| 438 | 4 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth)...` | A readable axis can still hide a bad observation type; try the next proven generation. |
| 443 | 22 | `static Recovery recover(GameFiles files, int slot, DataSave city, Reference source, HistorySave parsedSource, int throughMonth,...` |  |
| 466 | 10 | `static boolean better(Metadata candidate, Metadata current)` |  |
| 478 | 3 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip) throws IOException` | Refuse loss before rotating either generation; a short current must never erase a longer backup. |
| 482 | 3 | **type** `interface TrimPermission` |  |
| 483 | 1 | `boolean allows(Path priorFile, Metadata next, Metadata prior) throws IOException` _(in SavedHistory.TrimPermission)_ |  |
| 486 | 21 | `static boolean checkReplacement(Path file, Path incoming, boolean gzip, TrimPermission trim) throws IOException` |  |
| 508 | 6 | `private static Metadata optional(Path file, boolean gzip) throws IOException` |  |
| 516 | 14 | `static boolean destinationNeedsPreservation(Path city, Path history) throws IOException` | The destination's old bytes, never a Save As job's incoming identity, decide preservation. |

