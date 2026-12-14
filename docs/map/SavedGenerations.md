# SavedGenerations.java - 247 lines · 25 methods · 2 constants · model

`ham/citybuildersim/SavedGenerations.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The last exact published city of each timeline, independently of its optional graphs.
> WHY: the newest city continues without a fork, while another window's publication makes an older load fork.

**Uses:** [SavedTimeline](SavedTimeline.md) (20), [GameFiles](GameFiles.md) (17), [Recording](Recording.md) (3), [SavedHistory](SavedHistory.md) (2), [SaveConversions](SaveConversions.md) (2)

**Used by (5):** [DataSave](DataSave.md), [GameFiles](GameFiles.md), [Recording](Recording.md), [SaveWriter](SaveWriter.md), [SavedTimeline](SavedTimeline.md)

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
| 202 | `private final SavedTimeline.Context city` |  |
| 203 | `private final String writer` |  |
| 204 | `private final long ordinal` |  |
| 205 | `private final Generation before` |  |
| 206 | `private Generation published` |  |
| 207 | `private StagedHistory stagedHistory` |  |
| 208 | `java.util.function.Consumer<String> stageForChecks` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 226 | **type** `final class SavedGenerations` | The last exact published city of each timeline, independently of its optional graphs. |
| 28 | 1 | **type** `record Witness(SavedTimeline.Context city, String cityHash)` |  |
| 29 | 1 | **type** `record StagedHistory(String path, String hash, String pairToken)` |  |
| 30 | 1 | **type** `record AcceptedHistory(Path path, String hash)` |  |
| 31 | 14 | **type** `record Generation(String writer, long ordinal, List<Witness> witnesses, StagedHistory history)` |  |
| 32 | 1 | `{ ... }` _(in SavedGenerations.Generation)_ |  |
| 33 | 1 | `Generation(String writer, long ordinal, List<Witness> witnesses)` _(in SavedGenerations.Generation)_ |  |
| 34 | 1 | `SavedTimeline.Context city()` _(in SavedGenerations.Generation)_ |  |
| 35 | 4 | `boolean accepts(SavedTimeline.Loaded loaded)` _(in SavedGenerations.Generation)_ |  |
| 39 | 5 | `boolean same(Generation other)` _(in SavedGenerations.Generation)_ |  |
| 45 | 1 | **type** `private record Pending(Generation before, Generation after, String target, String oldHash, String newHash)` |  |
| 46 | 1 | **type** `private record Head(Generation current, Pending pending)` |  |
| 48 | 1 | `SavedGenerations(Path authority)` |  |
| 49 | 3 | `SavedGenerations(Path authority, boolean readOnly)` |  |
| 52 | 1 | `Path authority()` |  |
| 55 | 36 | `static GameFiles.Result withLock(Path authority, Path target, java.util.function.Supplier<GameFiles.Result> action)` | Only the destination is locked: a read-only Save As source never acquires a write obligation. |
| 92 | 4 | `private Path file(SavedTimeline.Context city)` |  |
| 98 | 23 | `private Generation recover(SavedTimeline.Context city) throws IOException` | An interrupted publication resolves only from verified old or new target bytes. |
| 123 | 21 | `Generation current(SavedTimeline.Context city, SavedTimeline.Loaded loaded, Path recording) throws IOException` | Bootstrap streams at most the 22 native city files and the recording's latest checkpoint. |
| 145 | 4 | `private static boolean sameTimeline(SavedTimeline.Context first, SavedTimeline.Context second)` |  |
| 150 | 11 | `private static void addNative(List<Witness> candidates, SavedTimeline.Context wanted, Path path)` |  |
| 162 | 11 | `private static Witness latest(Path folder) throws IOException` |  |
| 175 | 7 | `void rememberLatest(Path folder) throws IOException` | A rewind cannot erase the only witness that the old timeline reached a later generation. |
| 183 | 3 | `Publication publication(SavedTimeline.Context city, String writer, long ordinal, Generation before)` |  |
| 188 | 11 | `AcceptedHistory acceptedHistory(SavedTimeline.Context city, String cityHash) throws IOException` | A load may use only the private history bound to its exact accepted city, and never changes its source folder. |
| 201 | 36 | **type** `final class Publication` | Explicitly passed only to a native city or recording checkpoint's final swap. |
| 209 | 3 | `Publication(SavedTimeline.Context city, String writer, long ordinal, Generation before)` _(in SavedGenerations.Publication)_ |  |
| 212 | 1 | `void stagedHistory(StagedHistory history)` _(in SavedGenerations.Publication)_ |  |
| 213 | 19 | `void prepare(Path target, Path tmp, String cityHash) throws IOException` _(in SavedGenerations.Publication)_ |  |
| 232 | 1 | `void committed() throws IOException` _(in SavedGenerations.Publication)_ |  |
| 233 | 1 | `void swapped()` _(in SavedGenerations.Publication)_ |  |
| 234 | 1 | `Generation generation()` _(in SavedGenerations.Publication)_ |  |
| 235 | 1 | `Path authority()` _(in SavedGenerations.Publication)_ |  |
| 238 | 9 | `private static void store(Path file, Head head) throws IOException` |  |

