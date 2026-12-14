# SavedTimeline.java - 237 lines · 30 methods · 0 constants · model

`ham/citybuildersim/SavedTimeline.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork.
> WHY: a founding identity alone lets an abandoned future grow back into a rewound city.

**Uses:** [DataSave](DataSave.md) (15), [HistorySave](HistorySave.md) (13), [SavedHistory](SavedHistory.md) (7)

**Used by (13):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedHistory](SavedHistory.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `final Loaded loaded` |  |
| 39 | `private final Context initial` |  |
| 40 | `private final java.util.concurrent.atomic.AtomicReference<Source> source` |  |
| 41 | `private final java.util.concurrent.atomic.AtomicLong ordinals` |  |
| 42 | `private final Object writer` |  |
| 43 | `private volatile Projection projection` |  |
| 185 | `final String sourceHash, snapshotHash, cityId, timelineId` |  |
| 186 | `final int throughMonth` |  |
| 187 | `private final transient HistorySave snapshot` |  |
| 188 | `private final transient SavedHistory.Reference reference` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 221 | **type** `final class SavedTimeline` | The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork. |
| 18 | 1 | `private SavedTimeline()` |  |
| 21 | 3 | **type** `record Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int month)` | Only identity and branch proof cross the replay graph boundary, never a city snapshot. |
| 22 | 1 | `{ ... }` _(in SavedTimeline.Context)_ |  |
| 26 | 1 | **type** `record Loaded(Context city, String cityHash)` | The exact city accepted by a load, independently of its optional graphs. |
| 27 | 1 | **type** `record Ticket(Session session, long ordinal, Context city)` |  |
| 28 | 1 | **type** `private record Projection(Context city, Origin origin, long publishedOrdinal)` |  |
| 30 | 4 | `static Context context(DataSave city)` |  |
| 36 | 95 | **type** `static final class Session` | One live game's private branch. |
| 37 | 1 | **type** `private record Source(Origin origin, boolean frozen)` _(in SavedTimeline.Session)_ |  |
| 45 | 7 | `Session(DataSave city, String cityHash, boolean fromLoad)` _(in SavedTimeline.Session)_ |  |
| 53 | 6 | `Ticket reserve(DataSave city)` _(in SavedTimeline.Session)_ |  |
| 59 | 1 | `Object writer()` _(in SavedTimeline.Session)_ |  |
| 60 | 1 | `Origin sourceOrigin()` _(in SavedTimeline.Session)_ |  |
| 61 | 1 | `private String sourceHash()` _(in SavedTimeline.Session)_ |  |
| 62 | 1 | `boolean needsOrigin()` _(in SavedTimeline.Session)_ |  |
| 64 | 10 | `private Projection activate()` _(in SavedTimeline.Session)_ |  |
| 76 | 12 | `void nativeSnapshot(Ticket ticket, DataSave city, HistorySave history) throws IOException` _(in SavedTimeline.Session)_ | Called under writer(), before any city replacement. |
| 90 | 5 | `void cityPublished(Ticket ticket, DataSave city)` _(in SavedTimeline.Session)_ | Publication precedes the semantic afterCity cut, even when its hook throws Error. |
| 97 | 22 | `Origin archive(Ticket ticket, DataSave city, HistorySave history) throws IOException` _(in SavedTimeline.Session)_ | Recorded months are ordered model snapshots, even when a native job overtook one. |
| 121 | 9 | `void project(DataSave city, HistorySave history)` _(in SavedTimeline.Session)_ | Model-thread projection never reaches into a writer's owned DTOs. |
| 132 | 7 | `private static Context child(Context parent, int month)` |  |
| 140 | 1 | `static String effective(String city, String timeline)` |  |
| 142 | 6 | `static boolean same(String city, String timeline, String token, String otherCity, String otherTimeline, String otherToken)` |  |
| 149 | 3 | `static int through(DataSave city, SavedHistory.Metadata history, int requested)` |  |
| 153 | 3 | `static int through(Context city, SavedHistory.Metadata history, int requested)` |  |
| 157 | 8 | `private static int through(String cityId, String timelineId, String token, Map<String, Integer> ancestors, SavedHistory.Metadat...` |  |
| 166 | 4 | `static void stamp(HistorySave history, DataSave city)` |  |
| 171 | 4 | `static void stamp(HistorySave history, Context city)` |  |
| 176 | 6 | `static void fork(DataSave city)` |  |
| 184 | 43 | **type** `static final class Origin` | Immutable proof of one native accepted prefix; the source may disappear after a Save As. |
| 190 | 5 | `private Origin(String sourceHash, String hash, DataSave city, HistorySave snapshot, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 196 | 5 | `static Origin capture(String sourceHash, DataSave city, HistorySave history) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 202 | 3 | `Origin resolved(SavedHistory.Reference nativeReference, DataSave city)` _(in SavedTimeline.Origin)_ |  |
| 206 | 5 | `private Origin(Origin origin, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 212 | 1 | `boolean materialized()` _(in SavedTimeline.Origin)_ |  |
| 214 | 6 | `HistorySave load() throws IOException` _(in SavedTimeline.Origin)_ |  |
| 221 | 5 | `void write(Path target) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 228 | 9 | `private static String hash(HistorySave history) throws IOException` |  |

