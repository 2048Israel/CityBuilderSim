# SaveConversions.java - 680 lines · 61 methods · 1 constants · model

`ham/citybuildersim/SaveConversions.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The ordered, one-format steps that bring a saved city and its history to this build.
> WHY: deserializing an old record into today's classes first discards the old keys a
> converter needs, and discovering a broken history after rebuilding loses the city in play.

**Uses:** [SavedHistory](SavedHistory.md) (40), [OptionalReads](OptionalReads.md) (31), [GameFiles](GameFiles.md) (25), [SaveInputs](SaveInputs.md) (23), [DataSave](DataSave.md) (20), [HistorySave](HistorySave.md) (17), [SavedTimeline](SavedTimeline.md) (9), [GameVersion](GameVersion.md) (7), [SaveHeader](SaveHeader.md) (5), [SavePaths](SavePaths.md) (4), [SavedGenerations](SavedGenerations.md) (2), [PendingHistories](PendingHistories.md) (1)

**Used by (7):** [Game](Game.md), [GameFiles](GameFiles.md), [OptionalReads](OptionalReads.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveHeader](SaveHeader.md), [SavedHistory](SavedHistory.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 51 | `SaveConversions.STEPS` | `Map.of()` | Prelaunch floor changes owe no converters. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `private static volatile Registry testing` |  |
| 55 | `private static volatile Runnable testingHistoryRead` |  |
| 112 | `final int format` |  |
| 540 | `private final DataSave data` |  |
| 541 | `private DataSave sourceCity` |  |
| 542 | `private DataSave validation` |  |
| 543 | `private final HistorySave history` |  |
| 544 | `private final boolean historyPresent` |  |
| 545 | `private Exception historyProblem` |  |
| 546 | `private final int from, to` |  |
| 547 | `private final List<String> steps` |  |
| 548 | `private final Source source, historySource, map` |  |
| 549 | `private SavedHistory.Metadata sourceMetadata` |  |
| 550 | `private SavedHistory.Reference acceptedReference` |  |
| 551 | `private List<SavedHistory.Reference> earlierReferences` |  |
| 552 | `private HistorySave sourceHistory` |  |
| 553 | `private boolean legacyAdopted` |  |
| 554 | `private boolean nativeSourceProtection` |  |
| 555 | `private boolean unavailableMap` |  |
| 556 | `private boolean historyRepairFork` |  |
| 557 | `private boolean historyUnavailable` |  |
| 558 | `private List<OptionalReads.Issue> optionalIssues` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 657 | **type** `public final class SaveConversions` | The ordered, one-format steps that bring a saved city and its history to this build. |
| 25 | 1 | `private SaveConversions()` |  |
| 29 | 3 | **type** `interface Step` | One explicit n to n+1 step; a missing history is null, and must stay optional. |
| 30 | 1 | `void convert(JsonObject save, JsonObject history)` _(in SaveConversions.Step)_ |  |
| 34 | 6 | **type** `record HeaderStep(Set<String> inputFields, Consumer<JsonObject> transform)` | A menu conversion declares only the legacy metadata it needs from the one streaming scan. |
| 35 | 4 | `{ ... }` _(in SaveConversions.HeaderStep)_ |  |
| 42 | 6 | **type** `private record Conversion(Step full, HeaderStep header)` | Every published migration supplies both its full schema step and its small metadata step. |
| 43 | 4 | `{ ... }` _(in SaveConversions.Conversion)_ |  |
| 53 | 1 | **type** `private record Registry(int floor, int current, Map<Integer, Conversion> steps)` |  |
| 58 | 5 | `static AutoCloseable testingHistoryRead(Runnable read)` | Cause the same direct/wrapped resource failures as a history parser without exhausting the check JVM. |
| 64 | 5 | `private static Registry registry()` |  |
| 70 | 1 | `static boolean isFromNewerBuild(int format)` |  |
| 71 | 1 | `static boolean isNoLongerReadable(int format)` |  |
| 72 | 1 | `static int currentFormat()` |  |
| 75 | 6 | `public static boolean canRead(int format)` | The menu and the loader agree: every intervening step must exist. |
| 83 | 8 | `static void checkRegistry()` | A bump without its converter, or moving the pinned launch floor, is a red check. |
| 93 | 5 | `static AutoCloseable testing(int floor, int current, Map<Integer, Step> steps)` | A scoped registry for real load-path checks; never changes the published format constants. |
| 100 | 9 | `static AutoCloseable testing(int floor, int current, Map<Integer, Step> steps, Map<Integer, HeaderStep> headers)` | Header-changing fixtures declare the same paired migration contract as a published format. |
| 111 | 4 | **type** `static final class Refused extends IllegalArgumentException` | A supported refusal retains the player's existing explanation rather than calling an old save corrupt. |
| 113 | 1 | `Refused(int format, String message)` _(in SaveConversions.Refused)_ |  |
| 116 | 2 | **type** `private record Converted(JsonObject save, JsonObject history, int from, int to, List<String> steps, Source ...` |  |
| 120 | 22 | `static SaveHeader readHeader(GameFiles files, int slot) throws IOException` | Every header streams metadata once, then runs only the declared metadata transformations. |
| 143 | 13 | `private static JsonObject safeMetadata(JsonObject raw, int from)` |  |
| 157 | 3 | `private static int format(JsonObject save)` |  |
| 162 | 11 | `private static int route(JsonObject save, Registry r)` | Establish every step before running any conversion code. |
| 174 | 3 | `private static Converted convert(GameFiles files, int slot, Source source, Registry r) throws IOException` |  |
| 178 | 20 | `private static Converted convertBoundaryInputs(GameFiles files, int slot, Source source, Registry r) throws IOException` |  |
| 199 | 1 | **type** `private record ConvertedHistory(Source source, JsonObject history)` |  |
| 201 | 4 | `static void historyReadSeam()` |  |
| 207 | 7 | `static Prepared prepare(GameFiles files, int slot) throws IOException` | Parse both saved DTOs and one shared history before validation or any change to the active city. |
| 215 | 1 | **type** `private record NativeHistory(boolean present, Source source, SavedHistory.Reference reference, Exception pr...` |  |
| 218 | 16 | `private static OptionalReads.Outcome<NativeHistory> nativeHistory(GameFiles files, int slot)` |  |
| 235 | 3 | `private static Prepared prepareInputs(GameFiles files, int slot) throws IOException` |  |
| 239 | 48 | `private static Prepared prepareInputsBoundaryInputs(GameFiles files, int slot) throws IOException` |  |
| 289 | 1 | **type** `private record CitySource(Source source)` | Required city input; optional graph failures never pass this boundary. |
| 291 | 5 | `private static CitySource citySource(GameFiles files, int slot) throws IOException` |  |
| 297 | 4 | `private static<T> T requiredCityRead(CitySource city, Read<T> action) throws IOException` |  |
| 302 | 4 | `private static void verifyRequiredSource(CitySource city) throws IOException` |  |
| 307 | 3 | `private static void verifyHistorySource(Source source) throws IOException` |  |
| 311 | 3 | `private static Source convertedMap(GameFiles files, int slot) throws IOException` |  |
| 315 | 4 | `private static Source convertedMapBoundaryInputs(GameFiles files, int slot) throws IOException` |  |
| 320 | 9 | `private static SavedHistory.Reference convertedReference(GameFiles files, int slot, Source source, int from, String hash, Saved...` |  |
| 331 | 12 | `private static HistorySave convertedHistory(Source source, Source graphs, Registry r) throws IOException` | Reapply an old source's declared history conversion only when its separate retained graphs are opened. |
| 345 | 135 | `private static Prepared finishPrepared(GameFiles files, int slot, Source source, DataSave data, DataSave validation, HistorySav...` | Native and converted sources share ownership selection, adoption and alternate-generation recovery. |
| 482 | 5 | `static OutOfMemoryError resourceFailure(Throwable failure)` | Gson can wrap heap exhaustion in JsonParseException: it is never optional graph damage. |
| 488 | 4 | `static void rethrowResourceFailure(Throwable failure)` |  |
| 493 | 5 | `private static JsonObject object(java.io.Reader reader, String kind)` |  |
| 499 | 1 | **type** `private interface Read<T>` |  |
| 499 | 1 | `T read(java.io.Reader reader) throws IOException` _(in SaveConversions.Read)_ |  |
| 502 | 35 | **type** `private record Source(Path path, String hash)` | Hashes bind each read and each enduring original to the same input without retaining its bytes. |
| 503 | 4 | `static Source capture(Path path) throws IOException` _(in SaveConversions.Source)_ |  |
| 507 | 1 | `Source pin(SavedHistory.Pins pins) throws IOException` _(in SaveConversions.Source)_ |  |
| 509 | 15 | `<T> T read(Read<T> action) throws IOException` _(in SaveConversions.Source)_ |  |
| 525 | 3 | `void verify() throws IOException` _(in SaveConversions.Source)_ |  |
| 529 | 7 | `Source preserved(int format) throws IOException` _(in SaveConversions.Source)_ |  |
| 539 | 141 | **type** `static final class Prepared` | Prepared typed records own the active and validation DTOs; the source history is read only. |
| 560 | 8 | `private Prepared(DataSave data, DataSave validation, HistorySave history, boolean historyPresent, Exception historyProblem, int...` _(in SaveConversions.Prepared)_ |  |
| 568 | 1 | `DataSave data()` _(in SaveConversions.Prepared)_ |  |
| 569 | 1 | `Path sourcePath()` _(in SaveConversions.Prepared)_ |  |
| 570 | 1 | `String sourceHash()` _(in SaveConversions.Prepared)_ |  |
| 571 | 1 | `DataSave sourceCity()` _(in SaveConversions.Prepared)_ |  |
| 572 | 1 | `HistorySave history()` _(in SaveConversions.Prepared)_ |  |
| 573 | 1 | `boolean historyPresent()` _(in SaveConversions.Prepared)_ |  |
| 574 | 1 | `Exception historyProblem()` _(in SaveConversions.Prepared)_ |  |
| 575 | 1 | `HistorySave sourceHistory()` _(in SaveConversions.Prepared)_ |  |
| 576 | 1 | `SavedHistory.Metadata sourceMetadata()` _(in SaveConversions.Prepared)_ |  |
| 577 | 1 | `boolean sourceHistoryAvailable()` _(in SaveConversions.Prepared)_ |  |
| 578 | 1 | `boolean legacyAdopted()` _(in SaveConversions.Prepared)_ |  |
| 579 | 3 | `boolean historyRepairFork()` _(in SaveConversions.Prepared)_ |  |
| 582 | 1 | `boolean historyUnavailable()` _(in SaveConversions.Prepared)_ |  |
| 583 | 1 | `List<OptionalReads.Issue> optionalIssues()` _(in SaveConversions.Prepared)_ |  |
| 584 | 1 | `List<SavedHistory.Reference> earlierReferences()` _(in SaveConversions.Prepared)_ |  |
| 587 | 13 | `Prepared validationCopy()` _(in SaveConversions.Prepared)_ | Consume the independent DTO once; both restores copy the same immutable source history. |
| 602 | 7 | `void acceptProtection(GameFiles files, int slot) throws IOException` _(in SaveConversions.Prepared)_ | Accept only verified inputs; saving back later must protect the whole original bundle first. |
| 610 | 59 | `private void acceptInputs(GameFiles files, int slot) throws IOException` _(in SaveConversions.Prepared)_ |  |
| 670 | 9 | `private void verifyAbsentConversionInputs(GameFiles files, int slot) throws IOException` _(in SaveConversions.Prepared)_ |  |

