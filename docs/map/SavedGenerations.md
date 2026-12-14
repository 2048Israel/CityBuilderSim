# SavedGenerations.java - 238 lines · 24 methods · 2 constants · model

`ham/citybuildersim/SavedGenerations.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The last exact published city of each timeline, independently of its optional graphs.
> WHY: the newest city continues without a fork, while another window's publication makes an older load fork.

**Uses:** [SavedTimeline](SavedTimeline.md) (19), [GameFiles](GameFiles.md) (17), [Recording](Recording.md) (3), [SavedHistory](SavedHistory.md) (2), [SaveConversions](SaveConversions.md) (2), [PendingHistories](PendingHistories.md) (2), [SavedBackups](SavedBackups.md) (1)

**Used by (11):** [DataSave](DataSave.md), [GameFiles](GameFiles.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 23 | `SavedGenerations.GSON` | `new Gson()` |  |
| 24 | `SavedGenerations.LOCKS` | `new ConcurrentHashMap<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 25 | `private final Path authority` |  |
| 26 | `private final boolean readOnly` |  |
| 194 | `private final SavedTimeline.Context city` |  |
| 195 | `private final String writer` |  |
| 196 | `private final long ordinal` |  |
| 197 | `private final Generation before` |  |
| 198 | `private Generation published` |  |
| 199 | `private StagedHistory stagedHistory` |  |
| 200 | `java.util.function.Consumer<String> stageForChecks` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 217 | **type** `final class SavedGenerations` | The last exact published city of each timeline, independently of its optional graphs. |
| 28 | 1 | **type** `record Witness(SavedTimeline.Context city, String cityHash)` |  |
| 29 | 1 | **type** `record StagedHistory(String path, String hash, String pairToken)` |  |
| 30 | 1 | **type** `record AcceptedHistory(Path path, String hash)` |  |
| 31 | 13 | **type** `record Generation(String writer, long ordinal, List<Witness> witnesses)` |  |
| 32 | 1 | `{ ... }` _(in SavedGenerations.Generation)_ |  |
| 33 | 1 | `SavedTimeline.Context city()` _(in SavedGenerations.Generation)_ |  |
| 34 | 4 | `boolean accepts(SavedTimeline.Loaded loaded)` _(in SavedGenerations.Generation)_ |  |
| 38 | 5 | `boolean same(Generation other)` _(in SavedGenerations.Generation)_ |  |
| 44 | 1 | **type** `private record Pending(Generation before, Generation after, String target, String oldHash, String newHash)` |  |
| 45 | 1 | **type** `private record Head(Generation current, Pending pending)` |  |
| 47 | 1 | `SavedGenerations(Path authority)` |  |
| 48 | 3 | `SavedGenerations(Path authority, boolean readOnly)` |  |
| 51 | 1 | `Path authority()` |  |
| 54 | 36 | `static GameFiles.Result withLock(Path authority, Path target, java.util.function.Supplier<GameFiles.Result> action)` | Only the destination is locked: a read-only Save As source never acquires a write obligation. |
| 91 | 4 | `private Path file(SavedTimeline.Context city)` |  |
| 97 | 23 | `private Generation recover(SavedTimeline.Context city) throws IOException` | An interrupted publication resolves only from verified old or new target bytes. |
| 122 | 22 | `Generation current(SavedTimeline.Context city, SavedTimeline.Loaded loaded, Path recording) throws IOException` | Bootstrap streams at most the 22 native city files and the recording's latest checkpoint. |
| 145 | 4 | `private static boolean sameTimeline(SavedTimeline.Context first, SavedTimeline.Context second)` |  |
| 150 | 11 | `private static void addNative(List<Witness> candidates, SavedTimeline.Context wanted, Path path)` |  |
| 162 | 11 | `private static Witness latest(Path folder) throws IOException` |  |
| 175 | 7 | `void rememberLatest(Path folder) throws IOException` | A rewind cannot erase the only witness that the old timeline reached a later generation. |
| 183 | 3 | `Publication publication(SavedTimeline.Context city, String writer, long ordinal, Generation before)` |  |
| 188 | 3 | `AcceptedHistory acceptedPendingHistory(Path target, SavedTimeline.Context city, String cityHash) throws IOException` | A load may use only the private history bound to its exact accepted city, and never changes its source folder. |
| 193 | 35 | **type** `final class Publication` | Explicitly passed only to a native city or recording checkpoint's final swap. |
| 201 | 3 | `Publication(SavedTimeline.Context city, String writer, long ordinal, Generation before)` _(in SavedGenerations.Publication)_ |  |
| 204 | 1 | `void stagedHistory(StagedHistory history)` _(in SavedGenerations.Publication)_ |  |
| 205 | 18 | `void prepare(Path target, Path tmp, String cityHash) throws IOException` _(in SavedGenerations.Publication)_ |  |
| 223 | 1 | `void committed() throws IOException` _(in SavedGenerations.Publication)_ |  |
| 224 | 1 | `void swapped()` _(in SavedGenerations.Publication)_ |  |
| 225 | 1 | `Generation generation()` _(in SavedGenerations.Publication)_ |  |
| 226 | 1 | `Path authority()` _(in SavedGenerations.Publication)_ |  |
| 229 | 9 | `private static void store(Path file, Head head) throws IOException` |  |

