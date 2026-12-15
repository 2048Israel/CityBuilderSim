# SavedTimeline.java - 307 lines · 35 methods · 0 constants · model

`ham/citybuildersim/SavedTimeline.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork.
> WHY: a founding identity alone lets an abandoned future grow back into a rewound city.

**Uses:** [SavedGenerations](SavedGenerations.md) (17), [DataSave](DataSave.md) (17), [HistorySave](HistorySave.md) (13), [SavedHistory](SavedHistory.md) (7), [Recording](Recording.md) (2), [GameFiles](GameFiles.md) (1)

**Used by (17):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [NewGameCheck](NewGameCheck.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md)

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
| 255 | `final String sourceHash, snapshotHash, cityId, timelineId` |  |
| 256 | `final int throughMonth` |  |
| 257 | `private final transient HistorySave snapshot` |  |
| 258 | `private final transient SavedHistory.Reference reference` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 291 | **type** `final class SavedTimeline` | The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork. |
| 18 | 1 | `private SavedTimeline()` |  |
| 21 | 3 | **type** `record Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int month)` | Only identity and branch proof cross the replay graph boundary, never a city snapshot. |
| 22 | 1 | `{ ... }` _(in SavedTimeline.Context)_ |  |
| 26 | 1 | **type** `record Loaded(Context city, String cityHash)` | The exact city accepted by a load, independently of its optional graphs. |
| 27 | 1 | **type** `record Ticket(Session session, long ordinal, Context city)` |  |
| 28 | 2 | **type** `private record Projection(Context city, Origin origin, long publishedOrdinal, Context shared, SavedGenerati...` |  |
| 31 | 4 | `static Context context(DataSave city)` |  |
| 37 | 164 | **type** `static final class Session` | One live game's private branch. |
| 38 | 1 | **type** `private record Source(Origin origin, boolean frozen)` _(in SavedTimeline.Session)_ |  |
| 53 | 3 | `Session(DataSave city, String cityHash, boolean fromLoad)` _(in SavedTimeline.Session)_ |  |
| 57 | 9 | `Session(DataSave city, String cityHash, boolean fromLoad, boolean historyRepairFork)` _(in SavedTimeline.Session)_ |  |
| 67 | 6 | `Ticket reserve(DataSave city)` _(in SavedTimeline.Session)_ |  |
| 73 | 1 | `Object writer()` _(in SavedTimeline.Session)_ |  |
| 74 | 5 | `void authority(Path root, Path recording)` _(in SavedTimeline.Session)_ |  |
| 79 | 1 | `Origin sourceOrigin()` _(in SavedTimeline.Session)_ |  |
| 80 | 1 | `private String sourceHash()` _(in SavedTimeline.Session)_ |  |
| 81 | 1 | `boolean needsOrigin()` _(in SavedTimeline.Session)_ |  |
| 83 | 3 | `private Path recording(Path root)` _(in SavedTimeline.Session)_ |  |
| 87 | 33 | `private Projection activate(Ticket ticket, SavedGenerations heads, boolean archival) throws IOException` _(in SavedTimeline.Session)_ |  |
| 122 | 15 | `SavedGenerations.Publication nativeSnapshot(Ticket ticket, DataSave city, HistorySave history, SavedGenerations heads) throws I...` _(in SavedTimeline.Session)_ | Called under writer(), before any city replacement. |
| 139 | 10 | `void cityPublished(Ticket ticket, DataSave city, SavedGenerations.Publication publication)` _(in SavedTimeline.Session)_ | Publication precedes the semantic afterCity cut, even when its hook throws Error. |
| 151 | 23 | `Origin archive(Ticket ticket, DataSave city, HistorySave history, SavedGenerations heads, Path folder) throws IOException` _(in SavedTimeline.Session)_ | Recorded months are ordered model snapshots, even when a native job overtook one. |
| 175 | 1 | `void archivePublished()` _(in SavedTimeline.Session)_ |  |
| 177 | 12 | `SavedGenerations.Publication publication(Ticket ticket, DataSave city, SavedGenerations heads, boolean archival) throws IOExcep...` _(in SavedTimeline.Session)_ |  |
| 191 | 9 | `void project(DataSave city, HistorySave history)` _(in SavedTimeline.Session)_ | Model-thread projection never reaches into a writer's owned DTOs. |
| 202 | 7 | `private static Context child(Context parent, int month)` |  |
| 210 | 1 | `static String effective(String city, String timeline)` |  |
| 212 | 6 | `static boolean same(String city, String timeline, String token, String otherCity, String otherTimeline, String otherToken)` |  |
| 219 | 3 | `static int through(DataSave city, SavedHistory.Metadata history, int requested)` |  |
| 223 | 3 | `static int through(Context city, SavedHistory.Metadata history, int requested)` |  |
| 227 | 8 | `private static int through(String cityId, String timelineId, String token, Map<String, Integer> ancestors, SavedHistory.Metadat...` |  |
| 236 | 4 | `static void stamp(HistorySave history, DataSave city)` |  |
| 241 | 4 | `static void stamp(HistorySave history, Context city)` |  |
| 246 | 6 | `static void fork(DataSave city)` |  |
| 254 | 43 | **type** `static final class Origin` | Immutable proof of one native accepted prefix; the source may disappear after a Save As. |
| 260 | 5 | `private Origin(String sourceHash, String hash, DataSave city, HistorySave snapshot, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 266 | 5 | `static Origin capture(String sourceHash, DataSave city, HistorySave history) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 272 | 3 | `Origin resolved(SavedHistory.Reference nativeReference, DataSave city)` _(in SavedTimeline.Origin)_ |  |
| 276 | 5 | `private Origin(Origin origin, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 282 | 1 | `boolean materialized()` _(in SavedTimeline.Origin)_ |  |
| 284 | 6 | `HistorySave load() throws IOException` _(in SavedTimeline.Origin)_ |  |
| 291 | 5 | `void write(Path target) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 298 | 9 | `private static String hash(HistorySave history) throws IOException` |  |

