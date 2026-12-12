# SaveConversions.java - 293 lines · 31 methods · 1 constants · model

`ham/citybuildersim/SaveConversions.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The ordered, one-format steps that bring a saved city and its history to this build.
> WHY: deserializing an old record into today's classes first discards the old keys a
> converter needs, and discovering a broken history after rebuilding loses the city in play.

**Uses:** [DataSave](DataSave.md) (14), [HistorySave](HistorySave.md) (8), [GameVersion](GameVersion.md) (7), [GameFiles](GameFiles.md) (7), [SaveHeader](SaveHeader.md) (6)

**Used by (4):** [Game](Game.md), [GameFiles](GameFiles.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveHeader](SaveHeader.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `SaveConversions.STEPS` | `Map.of()` | Prelaunch floor changes owe no converters. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 35 | `private static volatile Registry testing` |  |
| 36 | `private static volatile Runnable testingHistoryRead` |  |
| 81 | `final int format` |  |
| 250 | `private final DataSave data` |  |
| 251 | `private DataSave validation` |  |
| 252 | `private final HistorySave history` |  |
| 253 | `private final boolean historyPresent` |  |
| 254 | `private final Exception historyProblem` |  |
| 255 | `private final int from, to` |  |
| 256 | `private final List<String> steps` |  |
| 257 | `private final Source source, historySource, map` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 273 | **type** `public final class SaveConversions` | The ordered, one-format steps that bring a saved city and its history to this build. |
| 22 | 1 | `private SaveConversions()` |  |
| 26 | 3 | **type** `interface Step` | One explicit n to n+1 step; a missing history is null, and must stay optional. |
| 27 | 1 | `void convert(JsonObject save, JsonObject history)` _(in SaveConversions.Step)_ |  |
| 34 | 1 | **type** `private record Registry(int floor, int current, Map<Integer, Step> steps)` |  |
| 39 | 5 | `static AutoCloseable testingHistoryRead(Runnable read)` | Cause the same direct/wrapped resource failures as a history parser without exhausting the check JVM. |
| 45 | 5 | `private static Registry registry()` |  |
| 51 | 1 | `static boolean isFromNewerBuild(int format)` |  |
| 52 | 1 | `static boolean isNoLongerReadable(int format)` |  |
| 55 | 6 | `public static boolean canRead(int format)` | The menu and the loader agree: every intervening step must exist. |
| 63 | 8 | `static void checkRegistry()` | A bump without its converter, or moving the pinned launch floor, is a red check. |
| 73 | 5 | `static AutoCloseable testing(int floor, int current, Map<Integer, Step> steps)` | A scoped registry for real load-path checks; never changes the published format constants. |
| 80 | 4 | **type** `static final class Refused extends IllegalArgumentException` | A supported refusal retains the player's existing explanation rather than calling an old save corrupt. |
| 82 | 1 | `Refused(int format, String message)` _(in SaveConversions.Refused)_ |  |
| 85 | 2 | **type** `private record Converted(JsonObject save, JsonObject history, int from, int to, List<String> steps, Source ...` |  |
| 89 | 18 | `static SaveHeader readHeader(GameFiles files, int slot) throws IOException` | Native and unsupported headers skip the city and never read its history. |
| 108 | 13 | `private static JsonObject safeMetadata(JsonObject raw, int from)` |  |
| 122 | 3 | `private static int format(JsonObject save)` |  |
| 127 | 11 | `private static int route(JsonObject save, Registry r)` | Establish every step before running any conversion code. |
| 139 | 18 | `private static Converted convert(GameFiles files, int slot, Source source, Registry r) throws IOException` |  |
| 158 | 4 | `private static void historyReadSeam()` |  |
| 164 | 38 | `static Prepared prepare(GameFiles files, int slot) throws IOException` | Parse both saved DTOs and one shared history before validation or any change to the active city. |
| 204 | 5 | `static OutOfMemoryError resourceFailure(Throwable failure)` | Gson can wrap heap exhaustion in JsonParseException: it is never optional graph damage. |
| 210 | 4 | `static void rethrowResourceFailure(Throwable failure)` |  |
| 215 | 5 | `private static JsonObject object(java.io.Reader reader, String kind)` |  |
| 221 | 1 | **type** `private interface Read<T>` |  |
| 221 | 1 | `T read(java.io.Reader reader) throws IOException` _(in SaveConversions.Read)_ |  |
| 224 | 23 | **type** `private record Source(Path path, String hash)` | Hashes bind each read and each enduring original to the same input without retaining its bytes. |
| 225 | 1 | `static Source capture(Path path) throws IOException` _(in SaveConversions.Source)_ |  |
| 227 | 15 | `<T> T read(Read<T> action) throws IOException` _(in SaveConversions.Source)_ |  |
| 243 | 3 | `void verify() throws IOException` _(in SaveConversions.Source)_ |  |
| 249 | 44 | **type** `static final class Prepared` | Prepared typed records own the active and validation DTOs; the source history is read only. |
| 259 | 6 | `private Prepared(DataSave data, DataSave validation, HistorySave history, boolean historyPresent, Exception historyProblem, int...` _(in SaveConversions.Prepared)_ |  |
| 265 | 1 | `DataSave data()` _(in SaveConversions.Prepared)_ |  |
| 266 | 1 | `HistorySave history()` _(in SaveConversions.Prepared)_ |  |
| 267 | 1 | `boolean historyPresent()` _(in SaveConversions.Prepared)_ |  |
| 268 | 1 | `Exception historyProblem()` _(in SaveConversions.Prepared)_ |  |
| 271 | 7 | `Prepared validationCopy()` _(in SaveConversions.Prepared)_ | Consume the independent DTO once; both restores copy the same immutable source history. |
| 280 | 12 | `void preserveOriginals(GameFiles files, int slot) throws IOException` _(in SaveConversions.Prepared)_ | Eager originals make later direct and queued writes equally safe, including history-first writes. |

