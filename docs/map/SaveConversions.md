# SaveConversions.java - 231 lines · 23 methods · 1 constants · model

`ham/citybuildersim/SaveConversions.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The ordered, one-format steps that bring a saved city and its history to this build.
> WHY: deserializing an old record into today's classes first discards the old keys a
> converter needs, and discovering a broken history after rebuilding loses the city in play.

**Uses:** [GameVersion](GameVersion.md) (7), [GameFiles](GameFiles.md) (6), [DataSave](DataSave.md) (6), [HistorySave](HistorySave.md) (6), [SaveHeader](SaveHeader.md) (3)

**Used by (4):** [Game](Game.md), [GameFiles](GameFiles.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveHeader](SaveHeader.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 30 | `SaveConversions.STEPS` | `Map.of()` | Prelaunch floor changes owe no converters. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 33 | `private static volatile Registry testing` |  |
| 34 | `private static volatile Runnable testingHistoryRead` |  |
| 79 | `final int format` |  |
| 190 | `private final DataSave data` |  |
| 191 | `private final HistorySave history` |  |
| 192 | `private final boolean historyPresent` |  |
| 193 | `private final Exception historyProblem` |  |
| 194 | `private final int from, to` |  |
| 195 | `private final List<String> steps` |  |
| 196 | `private final byte[] source, historySource, map` |  |
| 197 | `private final Converted converted` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 213 | **type** `public final class SaveConversions` | The ordered, one-format steps that bring a saved city and its history to this build. |
| 20 | 1 | `private SaveConversions()` |  |
| 24 | 3 | **type** `interface Step` | One explicit n to n+1 step; a missing history is null, and must stay optional. |
| 25 | 1 | `void convert(JsonObject save, JsonObject history)` _(in SaveConversions.Step)_ |  |
| 32 | 1 | **type** `private record Registry(int floor, int current, Map<Integer, Step> steps)` |  |
| 37 | 5 | `static AutoCloseable testingHistoryRead(Runnable read)` | Cause the same direct/wrapped resource failures as a history parser without exhausting the check JVM. |
| 43 | 5 | `private static Registry registry()` |  |
| 49 | 1 | `static boolean isFromNewerBuild(int format)` |  |
| 50 | 1 | `static boolean isNoLongerReadable(int format)` |  |
| 53 | 6 | `public static boolean canRead(int format)` | The menu and the loader agree: every intervening step must exist. |
| 61 | 8 | `static void checkRegistry()` | A bump without its converter, or moving the pinned launch floor, is a red check. |
| 71 | 5 | `static AutoCloseable testing(int floor, int current, Map<Integer, Step> steps)` | A scoped registry for real load-path checks; never changes the published format constants. |
| 78 | 4 | **type** `static final class Refused extends IllegalArgumentException` | A supported refusal retains the player's existing explanation rather than calling an old save corrupt. |
| 80 | 1 | `Refused(int format, String message)` _(in SaveConversions.Refused)_ |  |
| 83 | 3 | **type** `private record Converted(JsonObject save, JsonObject history, boolean historyPresent, Exception historyProb...` |  |
| 88 | 21 | `static SaveHeader readHeader(GameFiles files, int slot) throws IOException` | Header figures are migrated before today's header schema sees yesterday's fields. |
| 111 | 42 | `private static Converted convert(GameFiles files, int slot) throws IOException` | Both the menu and load path start from raw format metadata, then run the same complete route. |
| 155 | 11 | `static Prepared prepare(GameFiles files, int slot) throws IOException` | The whole parse is finished before Game replaces any managers. |
| 167 | 14 | `private static Prepared prepared(Converted converted, byte[] map)` |  |
| 182 | 5 | `private static JsonObject object(byte[] bytes, String kind)` |  |
| 189 | 42 | **type** `static final class Prepared` | Immutable ownership of the prepared objects and the original bytes for this one load. |
| 199 | 7 | `private Prepared(DataSave data, HistorySave history, boolean historyPresent, Exception historyProblem, int from, int to, List<S...` _(in SaveConversions.Prepared)_ |  |
| 206 | 1 | `DataSave data()` _(in SaveConversions.Prepared)_ |  |
| 207 | 1 | `HistorySave history()` _(in SaveConversions.Prepared)_ |  |
| 208 | 1 | `boolean historyPresent()` _(in SaveConversions.Prepared)_ |  |
| 209 | 1 | `Exception historyProblem()` _(in SaveConversions.Prepared)_ |  |
| 212 | 1 | `Prepared freshCopy()` _(in SaveConversions.Prepared)_ | Each restore owns its mutable typed data and history; no converter is rerun. |
| 215 | 5 | `void copyMapTo(GameFiles files, int slot) throws IOException` _(in SaveConversions.Prepared)_ | Validation reads the captured sidecar in scratch, so initialization can never migrate a real slot. |
| 222 | 8 | `void preserveOriginals(GameFiles files, int slot) throws IOException` _(in SaveConversions.Prepared)_ | Eager originals make later direct and queued writes equally safe, including history-first writes. |

