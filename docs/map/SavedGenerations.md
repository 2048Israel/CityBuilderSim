# SavedGenerations.java - 438 lines · 43 methods · 4 constants · model

`ham/citybuildersim/SavedGenerations.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Bounded publication transactions whose exact content witnesses identify their timelines.
> WHY: a destination path locates the transaction and never licenses a loaded session to continue an identity.

**Uses:** [GameFiles](GameFiles.md) (32), [SavedTimeline](SavedTimeline.md) (27), [SavePaths](SavePaths.md) (20), [SaveInputs](SaveInputs.md) (16), [OptionalReads](OptionalReads.md) (16), [Recording](Recording.md) (8), [SavedHistory](SavedHistory.md) (4), [PendingHistories](PendingHistories.md) (2), [SavedBackups](SavedBackups.md) (1)

**Used by (12):** [DataSave](DataSave.md), [GameFiles](GameFiles.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 23 | `SavedGenerations.GSON` | `new Gson()` |  |
| 24 | `SavedGenerations.UNRESOLVED` | `"unresolved-legacy-generation"` |  |
| 26 | `SavedGenerations.MAX_HEAD_BYTES` | `1024 * 1024` | Interrupted publication metadata is small; an oversized optional ledger remains untouched. |
| 27 | `SavedGenerations.LOCKS` | `new ConcurrentHashMap<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 28 | `private final Path authority` |  |
| 319 | `private final SavedTimeline.Context city` |  |
| 320 | `private final String writer` |  |
| 321 | `private final long ordinal` |  |
| 322 | `private final Generation before` |  |
| 323 | `private Generation published` |  |
| 324 | `private StagedHistory stagedHistory` |  |
| 325 | `private SavedHistory.Coverage coverage` |  |
| 326 | `private Path ledger` |  |
| 327 | `private String targetName, targetHash` |  |
| 328 | `private boolean swapped` |  |
| 329 | `private boolean headAvailable` |  |
| 330 | `java.util.function.Consumer<String> stageForChecks` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 417 | **type** `final class SavedGenerations` | Bounded publication transactions whose exact content witnesses identify their timelines. |
| 30 | 1 | **type** `record Witness(SavedTimeline.Context city, String cityHash)` |  |
| 31 | 1 | **type** `record StagedHistory(String path, String hash, String pairToken)` |  |
| 32 | 1 | **type** `record AcceptedHistory(Path path, String hash)` |  |
| 33 | 17 | **type** `record Generation(String writer, long ordinal, List<Witness> witnesses)` |  |
| 34 | 1 | `{ ... }` _(in SavedGenerations.Generation)_ |  |
| 35 | 1 | `SavedTimeline.Context city()` _(in SavedGenerations.Generation)_ |  |
| 36 | 1 | `boolean unresolved()` _(in SavedGenerations.Generation)_ |  |
| 37 | 7 | `boolean accepts(SavedTimeline.Loaded loaded)` _(in SavedGenerations.Generation)_ |  |
| 44 | 5 | `boolean same(Generation other)` _(in SavedGenerations.Generation)_ |  |
| 50 | 1 | **type** `private record Pending(Generation before, Generation after, String target, String oldHash, String newHash)` |  |
| 51 | 1 | **type** `private record Head(String authority, Generation current, Pending pending, String target, String hash)` |  |
| 52 | 1 | **type** `private record PublicationInputs(Path destination, String newHash, String oldHash)` |  |
| 54 | 1 | `SavedGenerations(Path authority)` |  |
| 55 | 3 | `SavedGenerations(Path authority, boolean readOnly)` |  |
| 58 | 1 | `Path authority()` |  |
| 60 | 3 | `static Path canonical(Path folder)` |  |
| 65 | 5 | `boolean committed(SavedTimeline.Loaded loaded)` | An exact committed content witness, independent of the folder's spelling or location. |
| 71 | 3 | `static Path savesDirectory(Path authority)` |  |
| 75 | 3 | `private static Generation unresolved(SavedTimeline.Context city)` |  |
| 80 | 4 | `static GameFiles.Result withLock(Path authority, Path target, java.util.function.Supplier<GameFiles.Result> action)` | Only the destination is locked: a read-only Save As source never acquires a write obligation. |
| 85 | 40 | `static GameFiles.Result withLockBoundaryInputs(Path authority, Path target, java.util.function.Supplier<GameFiles.Result> action)` |  |
| 126 | 4 | `private Path legacyFile(SavedTimeline.Context city)` |  |
| 132 | 14 | `private Path file(Path target) throws IOException` | Fixed target names locate transactions; only the witnesses identify their cities. |
| 147 | 32 | `private Generation recoverFile(Path file, SavedTimeline.Context wanted) throws IOException` |  |
| 180 | 3 | `private static String hashAt(Path target) throws IOException` |  |
| 185 | 3 | `private Generation recover(SavedTimeline.Context city, Path recording)` |  |
| 189 | 16 | `private Generation recoverHeads(SavedTimeline.Context city, Path recording)` |  |
| 206 | 11 | `private static Generation merge(Generation first, Generation second, SavedTimeline.Context city)` |  |
| 218 | 6 | `private static void verify(Generation generation, SavedTimeline.Context city) throws IOException` |  |
| 227 | 3 | `Generation current(SavedTimeline.Context city, SavedTimeline.Loaded loaded, Path recording) throws IOException` | Bootstrap streams at most the 22 native city files and the recording's latest checkpoint. |
| 231 | 26 | `private Generation currentRead(SavedTimeline.Context city, SavedTimeline.Loaded loaded, Path recording) throws IOException` |  |
| 258 | 4 | `private static boolean sameTimeline(SavedTimeline.Context first, SavedTimeline.Context second)` |  |
| 263 | 10 | `private static void addNative(List<Witness> candidates, SavedTimeline.Context wanted, Path path)` |  |
| 275 | 3 | `private static Witness latest(Path folder) throws IOException` |  |
| 279 | 11 | `private static Witness latestRead(Path folder) throws IOException` |  |
| 292 | 13 | `void rememberLatest(Path folder) throws IOException` | A rewind cannot erase the only witness that the old timeline reached a later generation. |
| 306 | 1 | **type** `private record InspectedHead(Path path, Generation generation)` |  |
| 308 | 3 | `Publication publication(SavedTimeline.Context city, String writer, long ordinal, Generation before)` |  |
| 313 | 3 | `AcceptedHistory acceptedPendingHistory(Path target, SavedTimeline.Context city, String cityHash) throws IOException` | A load may use only the private history bound to its exact accepted city, and never changes its source folder. |
| 318 | 74 | **type** `final class Publication` | Explicitly passed only to a native city or recording checkpoint's final swap. |
| 331 | 3 | `Publication(SavedTimeline.Context city, String writer, long ordinal, Generation before)` _(in SavedGenerations.Publication)_ |  |
| 334 | 1 | `void stagedHistory(StagedHistory history)` _(in SavedGenerations.Publication)_ |  |
| 335 | 1 | `void coverage(SavedHistory.Coverage proof)` _(in SavedGenerations.Publication)_ |  |
| 336 | 1 | `boolean wasSwapped()` _(in SavedGenerations.Publication)_ |  |
| 338 | 10 | `private OptionalReads.Outcome<Generation> inspectHead(Path destination)` _(in SavedGenerations.Publication)_ |  |
| 349 | 7 | `private PublicationInputs requiredInputs(Path target, Path tmp) throws IOException` _(in SavedGenerations.Publication)_ | These are the actual current city and staged replacement inputs, never optional graph evidence. |
| 356 | 27 | `void prepare(Path target, Path tmp, String cityHash) throws IOException` _(in SavedGenerations.Publication)_ |  |
| 383 | 5 | `void committed() throws IOException` _(in SavedGenerations.Publication)_ |  |
| 388 | 1 | `void swapped()` _(in SavedGenerations.Publication)_ |  |
| 389 | 1 | `Generation generation()` _(in SavedGenerations.Publication)_ |  |
| 390 | 1 | `Path authority()` _(in SavedGenerations.Publication)_ |  |
| 394 | 34 | `private void preservePendingHead(Path ledger, Generation recovered) throws IOException` | Keep the old interrupted witness before reusing the mutable target ledger; never copy full history here. |
| 429 | 9 | `private void store(Path file, Head head) throws IOException` |  |

