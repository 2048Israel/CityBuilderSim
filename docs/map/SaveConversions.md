# SaveConversions.java - 166 lines · 17 methods · 1 constants · model

`ham/citybuildersim/SaveConversions.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The ordered, one-format steps that bring a saved city and its history to this build.
> WHY: deserializing an old record into today's classes first discards the old keys a
> converter needs, and discovering a broken history after rebuilding loses the city in play.

**Uses:** [GameVersion](GameVersion.md) (7), [DataSave](DataSave.md) (6), [HistorySave](HistorySave.md) (6), [GameFiles](GameFiles.md) (3)

**Used by (3):** [Game](Game.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveHeader](SaveHeader.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 30 | `SaveConversions.STEPS` | `Map.of()` | Prelaunch floor changes owe no converters. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 33 | `private static volatile Registry testing` |  |
| 71 | `final int format` |  |
| 137 | `private final DataSave data` |  |
| 138 | `private final HistorySave history` |  |
| 139 | `private final boolean historyPresent` |  |
| 140 | `private final Exception historyProblem` |  |
| 141 | `private final int from, to` |  |
| 142 | `private final List<String> steps` |  |
| 143 | `private final byte[] source, historySource, map` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 148 | **type** `public final class SaveConversions` | The ordered, one-format steps that bring a saved city and its history to this build. |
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
| 76 | 52 | `static Prepared prepare(GameFiles files, int slot) throws IOException` | The whole parse is finished before Game replaces any managers. |
| 129 | 5 | `private static JsonObject object(byte[] bytes, String kind)` |  |
| 136 | 30 | **type** `static final class Prepared` | Immutable ownership of the prepared objects and the original bytes for this one load. |
| 145 | 6 | `private Prepared(DataSave data, HistorySave history, boolean historyPresent, Exception historyProblem, int from, int to, List<S...` _(in SaveConversions.Prepared)_ |  |
| 151 | 1 | `DataSave data()` _(in SaveConversions.Prepared)_ |  |
| 152 | 1 | `HistorySave history()` _(in SaveConversions.Prepared)_ |  |
| 153 | 1 | `boolean historyPresent()` _(in SaveConversions.Prepared)_ |  |
| 154 | 1 | `Exception historyProblem()` _(in SaveConversions.Prepared)_ |  |
| 157 | 8 | `void preserveOriginals(GameFiles files, int slot) throws IOException` _(in SaveConversions.Prepared)_ | Eager originals make later direct and queued writes equally safe, including history-first writes. |

