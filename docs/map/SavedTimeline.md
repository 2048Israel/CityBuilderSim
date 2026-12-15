# SavedTimeline.java - 395 lines · 47 methods · 0 constants · model

`ham/citybuildersim/SavedTimeline.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork.
> WHY: a founding identity alone lets an abandoned future grow back into a rewound city.

**Uses:** [DataSave](DataSave.md) (18), [SavedGenerations](SavedGenerations.md) (14), [SavedHistory](SavedHistory.md) (14), [HistorySave](HistorySave.md) (14), [OptionalReads](OptionalReads.md) (4), [SavePaths](SavePaths.md) (3), [GameFiles](GameFiles.md) (3), [Recording](Recording.md) (2)

**Used by (18):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [NewGameCheck](NewGameCheck.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 64 | `final Loaded loaded` |  |
| 65 | `private final Context initial` |  |
| 66 | `private final java.util.concurrent.atomic.AtomicReference<Source> source` |  |
| 67 | `private final java.util.concurrent.atomic.AtomicLong ordinals` |  |
| 68 | `private final Object writer` |  |
| 69 | `private final String writerId` |  |
| 70 | `private final String recordingId` |  |
| 71 | `private final boolean historyRepairFork` |  |
| 72 | `private volatile Path authority` |  |
| 73 | `private volatile Path recordingSource` |  |
| 74 | `private volatile boolean archiveReady` |  |
| 75 | `private volatile Projection projection` |  |
| 76 | `private SavedGenerations.Generation resolvedHead` |  |
| 327 | `final String sourceHash, snapshotHash, cityId, timelineId` |  |
| 328 | `final int throughMonth` |  |
| 329 | `private final transient HistorySave snapshot` |  |
| 330 | `private final transient SavedHistory.Reference reference` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 379 | **type** `final class SavedTimeline` | The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork. |
| 18 | 1 | `private SavedTimeline()` |  |
| 21 | 14 | **type** `record Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int mont...` | Only identity and branch proof cross the replay graph boundary, never a city snapshot. |
| 23 | 3 | `Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int month)` _(in SavedTimeline.Context)_ |  |
| 26 | 3 | `Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int month, java.util.Set<String> ha...` _(in SavedTimeline.Context)_ |  |
| 29 | 5 | `{ ... }` _(in SavedTimeline.Context)_ |  |
| 37 | 7 | **type** `record HistoryWitness(String hash, String cityId, String timelineId, String pairToken, int month)` | A complete native load binds this checkpoint's random pair token to exact accepted history bytes. |
| 38 | 5 | `boolean matches(Context checkpoint)` _(in SavedTimeline.HistoryWitness)_ |  |
| 46 | 1 | **type** `record Loaded(Context city, String cityHash)` | The exact city accepted by a load, independently of its optional graphs. |
| 47 | 1 | **type** `record Ticket(Session session, long ordinal, Context city)` |  |
| 48 | 2 | **type** `private record Projection(Context city, Origin origin, long publishedOrdinal, Context shared, SavedGenerati...` |  |
| 51 | 4 | `static Context context(DataSave city)` |  |
| 56 | 4 | `static Context context(SavedHistory.Metadata city, int month)` |  |
| 62 | 188 | **type** `static final class Session` | One live game's private branch. |
| 63 | 1 | **type** `private record Source(Origin origin, boolean frozen)` _(in SavedTimeline.Session)_ |  |
| 78 | 3 | `Session(DataSave city, String cityHash, boolean fromLoad)` _(in SavedTimeline.Session)_ |  |
| 82 | 9 | `Session(DataSave city, String cityHash, boolean fromLoad, boolean historyRepairFork)` _(in SavedTimeline.Session)_ |  |
| 92 | 6 | `Ticket reserve(DataSave city)` _(in SavedTimeline.Session)_ |  |
| 98 | 1 | `Object writer()` _(in SavedTimeline.Session)_ |  |
| 99 | 6 | `void authority(Path root, Path recording)` _(in SavedTimeline.Session)_ |  |
| 105 | 1 | `private Path requiredAuthority(Path root)` _(in SavedTimeline.Session)_ |  |
| 106 | 1 | `Origin sourceOrigin()` _(in SavedTimeline.Session)_ |  |
| 107 | 1 | `private String sourceHash()` _(in SavedTimeline.Session)_ |  |
| 108 | 1 | `boolean needsOrigin()` _(in SavedTimeline.Session)_ |  |
| 109 | 4 | `boolean requiresOrigin()` _(in SavedTimeline.Session)_ |  |
| 115 | 4 | `private Path recording(Path root)` _(in SavedTimeline.Session)_ |  |
| 120 | 31 | `private Projection activate(Ticket ticket, SavedGenerations heads, boolean archival) throws IOException` _(in SavedTimeline.Session)_ |  |
| 153 | 28 | `SavedGenerations.Publication nativeSnapshot(Ticket ticket, DataSave city, HistorySave history, SavedGenerations heads, int slot...` _(in SavedTimeline.Session)_ | Called under writer(), before any city replacement. |
| 183 | 10 | `void cityPublished(Ticket ticket, DataSave city, SavedGenerations.Publication publication)` _(in SavedTimeline.Session)_ | Publication precedes the semantic afterCity cut, even when its hook throws Error. |
| 195 | 23 | `Origin archive(Ticket ticket, DataSave city, HistorySave history, SavedGenerations heads, Path folder) throws IOException` _(in SavedTimeline.Session)_ | Recorded months are ordered model snapshots, even when a native job overtook one. |
| 219 | 1 | `void archivePublished()` _(in SavedTimeline.Session)_ |  |
| 221 | 10 | `SavedGenerations.Publication publication(Ticket ticket, DataSave city, SavedGenerations heads, boolean archival) throws IOExcep...` _(in SavedTimeline.Session)_ |  |
| 233 | 9 | `void project(DataSave city, HistorySave history)` _(in SavedTimeline.Session)_ | Model-thread projection never reaches into a writer's owned DTOs. |
| 243 | 6 | `private static SavedHistory.Metadata ofBranch(HistorySave history, Context branch)` _(in SavedTimeline.Session)_ |  |
| 251 | 8 | `private static Context child(Context parent, int month)` |  |
| 260 | 1 | `static String effective(String city, String timeline)` |  |
| 262 | 6 | `static boolean same(String city, String timeline, String token, String otherCity, String otherTimeline, String otherToken)` |  |
| 269 | 3 | `static int through(DataSave city, SavedHistory.Metadata history, int requested)` |  |
| 273 | 3 | `static int through(Context city, SavedHistory.Metadata history, int requested)` |  |
| 278 | 6 | `static int admittedThrough(Context city, SavedHistory.Metadata history, String hash, int requested)` | A lineage bound gives a date, while only the accepted content gives permission to import observations. |
| 285 | 3 | `static int admittedThrough(DataSave city, SavedHistory.Metadata history, String hash, int requested)` |  |
| 289 | 9 | `static boolean descendsFrom(Context descendant, Context checkpoint, int month)` |  |
| 299 | 8 | `private static int through(String cityId, String timelineId, String token, Map<String, Integer> ancestors, SavedHistory.Metadat...` |  |
| 308 | 4 | `static void stamp(HistorySave history, DataSave city)` |  |
| 313 | 4 | `static void stamp(HistorySave history, Context city)` |  |
| 318 | 6 | `static void fork(DataSave city)` |  |
| 326 | 59 | **type** `static final class Origin` | Immutable proof of one native accepted prefix; the source may disappear after a Save As. |
| 332 | 5 | `private Origin(String sourceHash, String hash, DataSave city, HistorySave snapshot, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 338 | 7 | `static java.util.Set<String> hashes(Origin origin)` _(in SavedTimeline.Origin)_ |  |
| 346 | 5 | `static Origin capture(String sourceHash, DataSave city, HistorySave history) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 352 | 10 | `Origin resolved(SavedHistory.Reference nativeReference, DataSave city) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 363 | 5 | `private Origin(Origin origin, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 369 | 1 | `boolean materialized()` _(in SavedTimeline.Origin)_ |  |
| 370 | 1 | `boolean inMemory()` _(in SavedTimeline.Origin)_ |  |
| 372 | 6 | `HistorySave load() throws IOException` _(in SavedTimeline.Origin)_ |  |
| 379 | 5 | `void write(Path target) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 386 | 9 | `private static String hash(HistorySave history) throws IOException` |  |

