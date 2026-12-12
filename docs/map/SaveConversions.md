# SaveConversions.java - 222 lines · 22 methods · 1 constants · model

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
| 71 | `final int format` |  |
| 181 | `private final DataSave data` |  |
| 182 | `private final HistorySave history` |  |
| 183 | `private final boolean historyPresent` |  |
| 184 | `private final Exception historyProblem` |  |
| 185 | `private final int from, to` |  |
| 186 | `private final List<String> steps` |  |
| 187 | `private final byte[] source, historySource, map` |  |
| 188 | `private final Converted converted` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 204 | **type** `public final class SaveConversions` | The ordered, one-format steps that bring a saved city and its history to this build. |
| 20 | 1 | `private SaveConversions()` |  |
| 24 | 3 | **type** `interface Step` | One explicit n to n+1 step; a missing history is null, and must stay optional. |
| 25 | 1 | `void convert(JsonObject save, JsonObject history)` _(in SaveConversions.Step)_ |  |
| 32 | 1 | **type** `private record Registry(int floor, int current, Map<Integer, Step> steps)` |  |
| 35 | 5 | `private static Registry registry()` |  |
| 41 | 1 | `static boolean isFromNewerBuild(int format)` |  |
| 42 | 1 | `static boolean isNoLongerReadable(int format)` |  |
| 45 | 6 | `public static boolean canRead(int format)` | The menu and the loader agree: every intervening step must exist. |
| 53 | 8 | `static void checkRegistry()` | A bump without its converter, or moving the pinned launch floor, is a red check. |
| 63 | 5 | `static AutoCloseable testing(int floor, int current, Map<Integer, Step> steps)` | A scoped registry for real load-path checks; never changes the published format constants. |
| 70 | 4 | **type** `static final class Refused extends IllegalArgumentException` | A supported refusal retains the player's existing explanation rather than calling an old save corrupt. |
| 72 | 1 | `Refused(int format, String message)` _(in SaveConversions.Refused)_ |  |
| 75 | 3 | **type** `private record Converted(JsonObject save, JsonObject history, boolean historyPresent, Exception historyProb...` |  |
| 80 | 21 | `static SaveHeader readHeader(GameFiles files, int slot) throws IOException` | Header figures are migrated before today's header schema sees yesterday's fields. |
| 103 | 41 | `private static Converted convert(GameFiles files, int slot) throws IOException` | Both the menu and load path start from raw format metadata, then run the same complete route. |
| 146 | 11 | `static Prepared prepare(GameFiles files, int slot) throws IOException` | The whole parse is finished before Game replaces any managers. |
| 158 | 14 | `private static Prepared prepared(Converted converted, byte[] map)` |  |
| 173 | 5 | `private static JsonObject object(byte[] bytes, String kind)` |  |
| 180 | 42 | **type** `static final class Prepared` | Immutable ownership of the prepared objects and the original bytes for this one load. |
| 190 | 7 | `private Prepared(DataSave data, HistorySave history, boolean historyPresent, Exception historyProblem, int from, int to, List<S...` _(in SaveConversions.Prepared)_ |  |
| 197 | 1 | `DataSave data()` _(in SaveConversions.Prepared)_ |  |
| 198 | 1 | `HistorySave history()` _(in SaveConversions.Prepared)_ |  |
| 199 | 1 | `boolean historyPresent()` _(in SaveConversions.Prepared)_ |  |
| 200 | 1 | `Exception historyProblem()` _(in SaveConversions.Prepared)_ |  |
| 203 | 1 | `Prepared freshCopy()` _(in SaveConversions.Prepared)_ | Each restore owns its mutable typed data and history; no converter is rerun. |
| 206 | 5 | `void copyMapTo(GameFiles files, int slot) throws IOException` _(in SaveConversions.Prepared)_ | Validation reads the captured sidecar in scratch, so initialization can never migrate a real slot. |
| 213 | 8 | `void preserveOriginals(GameFiles files, int slot) throws IOException` _(in SaveConversions.Prepared)_ | Eager originals make later direct and queued writes equally safe, including history-first writes. |

