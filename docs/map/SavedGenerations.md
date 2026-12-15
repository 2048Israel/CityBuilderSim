# SavedGenerations.java - 287 lines · 30 methods · 3 constants · model

`ham/citybuildersim/SavedGenerations.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The last exact published city of each timeline, independently of its optional graphs.
> WHY: the newest city continues without a fork, while another window's publication makes an older load fork.

**Uses:** [SavedTimeline](SavedTimeline.md) (22), [GameFiles](GameFiles.md) (18), [SaveConversions](SaveConversions.md) (4), [Recording](Recording.md) (3), [SavedHistory](SavedHistory.md) (2), [PendingHistories](PendingHistories.md) (2), [SavedBackups](SavedBackups.md) (1)

**Used by (12):** [DataSave](DataSave.md), [GameFiles](GameFiles.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 23 | `SavedGenerations.GSON` | `new Gson()` |  |
| 24 | `SavedGenerations.UNRESOLVED` | `"unresolved-legacy-generation"` |  |
| 25 | `SavedGenerations.LOCKS` | `new ConcurrentHashMap<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 26 | `private final Path authority` |  |
| 27 | `private final boolean readOnly` |  |
| 242 | `private final SavedTimeline.Context city` |  |
| 243 | `private final String writer` |  |
| 244 | `private final long ordinal` |  |
| 245 | `private final Generation before` |  |
| 246 | `private Generation published` |  |
| 247 | `private StagedHistory stagedHistory` |  |
| 248 | `java.util.function.Consumer<String> stageForChecks` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 266 | **type** `final class SavedGenerations` | The last exact published city of each timeline, independently of its optional graphs. |
| 29 | 1 | **type** `record Witness(SavedTimeline.Context city, String cityHash)` |  |
| 30 | 1 | **type** `record StagedHistory(String path, String hash, String pairToken)` |  |
| 31 | 1 | **type** `record AcceptedHistory(Path path, String hash)` |  |
| 32 | 14 | **type** `record Generation(String writer, long ordinal, List<Witness> witnesses)` |  |
| 33 | 1 | `{ ... }` _(in SavedGenerations.Generation)_ |  |
| 34 | 1 | `SavedTimeline.Context city()` _(in SavedGenerations.Generation)_ |  |
| 35 | 1 | `boolean unresolved()` _(in SavedGenerations.Generation)_ |  |
| 36 | 4 | `boolean accepts(SavedTimeline.Loaded loaded)` _(in SavedGenerations.Generation)_ |  |
| 40 | 5 | `boolean same(Generation other)` _(in SavedGenerations.Generation)_ |  |
| 46 | 1 | **type** `private record Pending(Generation before, Generation after, String target, String oldHash, String newHash)` |  |
| 47 | 1 | **type** `private record Head(String authority, Generation current, Pending pending)` |  |
| 49 | 1 | `SavedGenerations(Path authority)` |  |
| 50 | 3 | `SavedGenerations(Path authority, boolean readOnly)` |  |
| 53 | 1 | `Path authority()` |  |
| 55 | 4 | `static Path canonical(Path folder)` |  |
| 61 | 5 | `boolean committed(SavedTimeline.Loaded loaded)` | Native files can expose a stale load, but only this folder's committed head proves continuation. |
| 67 | 3 | `static Path savesDirectory(Path authority)` |  |
| 71 | 3 | `private static Generation unresolved(SavedTimeline.Context city)` |  |
| 76 | 36 | `static GameFiles.Result withLock(Path authority, Path target, java.util.function.Supplier<GameFiles.Result> action)` | Only the destination is locked: a read-only Save As source never acquires a write obligation. |
| 113 | 4 | `private Path file(SavedTimeline.Context city)` |  |
| 119 | 36 | `private Generation recover(SavedTimeline.Context city)` | An interrupted publication resolves only from verified old or new target bytes. |
| 156 | 6 | `private static void verify(Generation generation, SavedTimeline.Context city) throws IOException` |  |
| 164 | 27 | `Generation current(SavedTimeline.Context city, SavedTimeline.Loaded loaded, Path recording) throws IOException` | Bootstrap streams at most the 22 native city files and the recording's latest checkpoint. |
| 192 | 4 | `private static boolean sameTimeline(SavedTimeline.Context first, SavedTimeline.Context second)` |  |
| 197 | 11 | `private static void addNative(List<Witness> candidates, SavedTimeline.Context wanted, Path path)` |  |
| 209 | 11 | `private static Witness latest(Path folder) throws IOException` |  |
| 222 | 8 | `void rememberLatest(Path folder) throws IOException` | A rewind cannot erase the only witness that the old timeline reached a later generation. |
| 231 | 3 | `Publication publication(SavedTimeline.Context city, String writer, long ordinal, Generation before)` |  |
| 236 | 3 | `AcceptedHistory acceptedPendingHistory(Path target, SavedTimeline.Context city, String cityHash) throws IOException` | A load may use only the private history bound to its exact accepted city, and never changes its source folder. |
| 241 | 36 | **type** `final class Publication` | Explicitly passed only to a native city or recording checkpoint's final swap. |
| 249 | 3 | `Publication(SavedTimeline.Context city, String writer, long ordinal, Generation before)` _(in SavedGenerations.Publication)_ |  |
| 252 | 1 | `void stagedHistory(StagedHistory history)` _(in SavedGenerations.Publication)_ |  |
| 253 | 19 | `void prepare(Path target, Path tmp, String cityHash) throws IOException` _(in SavedGenerations.Publication)_ |  |
| 272 | 1 | `void committed() throws IOException` _(in SavedGenerations.Publication)_ |  |
| 273 | 1 | `void swapped()` _(in SavedGenerations.Publication)_ |  |
| 274 | 1 | `Generation generation()` _(in SavedGenerations.Publication)_ |  |
| 275 | 1 | `Path authority()` _(in SavedGenerations.Publication)_ |  |
| 278 | 9 | `private static void store(Path file, Head head) throws IOException` |  |

