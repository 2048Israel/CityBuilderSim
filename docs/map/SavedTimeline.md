# SavedTimeline.java - 339 lines · 39 methods · 0 constants · model

`ham/citybuildersim/SavedTimeline.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork.
> WHY: a founding identity alone lets an abandoned future grow back into a rewound city.

**Uses:** [DataSave](DataSave.md) (17), [SavedGenerations](SavedGenerations.md) (15), [HistorySave](HistorySave.md) (14), [SavedHistory](SavedHistory.md) (11), [OptionalReads](OptionalReads.md) (4), [GameFiles](GameFiles.md) (3), [SavePaths](SavePaths.md) (2), [Recording](Recording.md) (2)

**Used by (18):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [NewGameCheck](NewGameCheck.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `final Loaded loaded` |  |
| 40 | `private final Context initial` |  |
| 41 | `private final java.util.concurrent.atomic.AtomicReference<Source> source` |  |
| 42 | `private final java.util.concurrent.atomic.AtomicLong ordinals` |  |
| 43 | `private final Object writer` |  |
| 44 | `private final String writerId` |  |
| 45 | `private final String recordingId` |  |
| 46 | `private final boolean historyRepairFork` |  |
| 47 | `private volatile Path authority` |  |
| 48 | `private volatile Path recordingSource` |  |
| 49 | `private volatile boolean archiveReady` |  |
| 50 | `private volatile Projection projection` |  |
| 51 | `private SavedGenerations.Generation resolvedHead` |  |
| 279 | `final String sourceHash, snapshotHash, cityId, timelineId` |  |
| 280 | `final int throughMonth` |  |
| 281 | `private final transient HistorySave snapshot` |  |
| 282 | `private final transient SavedHistory.Reference reference` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 323 | **type** `final class SavedTimeline` | The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork. |
| 18 | 1 | `private SavedTimeline()` |  |
| 21 | 3 | **type** `record Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int month)` | Only identity and branch proof cross the replay graph boundary, never a city snapshot. |
| 22 | 1 | `{ ... }` _(in SavedTimeline.Context)_ |  |
| 26 | 1 | **type** `record Loaded(Context city, String cityHash)` | The exact city accepted by a load, independently of its optional graphs. |
| 27 | 1 | **type** `record Ticket(Session session, long ordinal, Context city)` |  |
| 28 | 2 | **type** `private record Projection(Context city, Origin origin, long publishedOrdinal, Context shared, SavedGenerati...` |  |
| 31 | 4 | `static Context context(DataSave city)` |  |
| 37 | 188 | **type** `static final class Session` | One live game's private branch. |
| 38 | 1 | **type** `private record Source(Origin origin, boolean frozen)` _(in SavedTimeline.Session)_ |  |
| 53 | 3 | `Session(DataSave city, String cityHash, boolean fromLoad)` _(in SavedTimeline.Session)_ |  |
| 57 | 9 | `Session(DataSave city, String cityHash, boolean fromLoad, boolean historyRepairFork)` _(in SavedTimeline.Session)_ |  |
| 67 | 6 | `Ticket reserve(DataSave city)` _(in SavedTimeline.Session)_ |  |
| 73 | 1 | `Object writer()` _(in SavedTimeline.Session)_ |  |
| 74 | 6 | `void authority(Path root, Path recording)` _(in SavedTimeline.Session)_ |  |
| 80 | 1 | `private Path requiredAuthority(Path root)` _(in SavedTimeline.Session)_ |  |
| 81 | 1 | `Origin sourceOrigin()` _(in SavedTimeline.Session)_ |  |
| 82 | 1 | `private String sourceHash()` _(in SavedTimeline.Session)_ |  |
| 83 | 1 | `boolean needsOrigin()` _(in SavedTimeline.Session)_ |  |
| 84 | 4 | `boolean requiresOrigin()` _(in SavedTimeline.Session)_ |  |
| 90 | 4 | `private Path recording(Path root)` _(in SavedTimeline.Session)_ |  |
| 95 | 31 | `private Projection activate(Ticket ticket, SavedGenerations heads, boolean archival) throws IOException` _(in SavedTimeline.Session)_ |  |
| 128 | 28 | `SavedGenerations.Publication nativeSnapshot(Ticket ticket, DataSave city, HistorySave history, SavedGenerations heads, int slot...` _(in SavedTimeline.Session)_ | Called under writer(), before any city replacement. |
| 158 | 10 | `void cityPublished(Ticket ticket, DataSave city, SavedGenerations.Publication publication)` _(in SavedTimeline.Session)_ | Publication precedes the semantic afterCity cut, even when its hook throws Error. |
| 170 | 23 | `Origin archive(Ticket ticket, DataSave city, HistorySave history, SavedGenerations heads, Path folder) throws IOException` _(in SavedTimeline.Session)_ | Recorded months are ordered model snapshots, even when a native job overtook one. |
| 194 | 1 | `void archivePublished()` _(in SavedTimeline.Session)_ |  |
| 196 | 10 | `SavedGenerations.Publication publication(Ticket ticket, DataSave city, SavedGenerations heads, boolean archival) throws IOExcep...` _(in SavedTimeline.Session)_ |  |
| 208 | 9 | `void project(DataSave city, HistorySave history)` _(in SavedTimeline.Session)_ | Model-thread projection never reaches into a writer's owned DTOs. |
| 218 | 6 | `private static SavedHistory.Metadata ofBranch(HistorySave history, Context branch)` _(in SavedTimeline.Session)_ |  |
| 226 | 7 | `private static Context child(Context parent, int month)` |  |
| 234 | 1 | `static String effective(String city, String timeline)` |  |
| 236 | 6 | `static boolean same(String city, String timeline, String token, String otherCity, String otherTimeline, String otherToken)` |  |
| 243 | 3 | `static int through(DataSave city, SavedHistory.Metadata history, int requested)` |  |
| 247 | 3 | `static int through(Context city, SavedHistory.Metadata history, int requested)` |  |
| 251 | 8 | `private static int through(String cityId, String timelineId, String token, Map<String, Integer> ancestors, SavedHistory.Metadat...` |  |
| 260 | 4 | `static void stamp(HistorySave history, DataSave city)` |  |
| 265 | 4 | `static void stamp(HistorySave history, Context city)` |  |
| 270 | 6 | `static void fork(DataSave city)` |  |
| 278 | 51 | **type** `static final class Origin` | Immutable proof of one native accepted prefix; the source may disappear after a Save As. |
| 284 | 5 | `private Origin(String sourceHash, String hash, DataSave city, HistorySave snapshot, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 290 | 5 | `static Origin capture(String sourceHash, DataSave city, HistorySave history) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 296 | 10 | `Origin resolved(SavedHistory.Reference nativeReference, DataSave city) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 307 | 5 | `private Origin(Origin origin, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 313 | 1 | `boolean materialized()` _(in SavedTimeline.Origin)_ |  |
| 314 | 1 | `boolean inMemory()` _(in SavedTimeline.Origin)_ |  |
| 316 | 6 | `HistorySave load() throws IOException` _(in SavedTimeline.Origin)_ |  |
| 323 | 5 | `void write(Path target) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 330 | 9 | `private static String hash(HistorySave history) throws IOException` |  |

