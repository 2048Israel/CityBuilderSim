# SavedTimeline.java - 120 lines · 16 methods · 0 constants · model

`ham/citybuildersim/SavedTimeline.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork.
> WHY: a founding identity alone lets an abandoned future grow back into a rewound city.

**Uses:** [HistorySave](HistorySave.md) (10), [SavedHistory](SavedHistory.md) (7), [DataSave](DataSave.md) (6)

**Used by (9):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [Recording](Recording.md), [ReplayCity](ReplayCity.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SavedHistory](SavedHistory.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 70 | `final String sourceHash, snapshotHash, cityId, timelineId` |  |
| 71 | `final int throughMonth` |  |
| 72 | `private final transient HistorySave snapshot` |  |
| 73 | `private final transient SavedHistory.Reference reference` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 104 | **type** `final class SavedTimeline` | The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork. |
| 18 | 1 | `private SavedTimeline()` |  |
| 21 | 3 | **type** `record Context(String cityId, String timelineId, String pairToken, Map<String, Integer> ancestors, int month)` | Only identity and branch proof cross the replay graph boundary, never a city snapshot. |
| 22 | 1 | `{ ... }` _(in SavedTimeline.Context)_ |  |
| 25 | 1 | `static String effective(String city, String timeline)` |  |
| 27 | 6 | `static boolean same(String city, String timeline, String token, String otherCity, String otherTimeline, String otherToken)` |  |
| 34 | 3 | `static int through(DataSave city, SavedHistory.Metadata history, int requested)` |  |
| 38 | 3 | `static int through(Context city, SavedHistory.Metadata history, int requested)` |  |
| 42 | 8 | `private static int through(String cityId, String timelineId, String token, Map<String, Integer> ancestors, SavedHistory.Metadat...` |  |
| 51 | 4 | `static void stamp(HistorySave history, DataSave city)` |  |
| 56 | 4 | `static void stamp(HistorySave history, Context city)` |  |
| 61 | 6 | `static void fork(DataSave city)` |  |
| 69 | 41 | **type** `static final class Origin` | Immutable proof of one native accepted prefix; the source may disappear after a Save As. |
| 75 | 5 | `private Origin(String sourceHash, String hash, DataSave city, HistorySave snapshot, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 81 | 5 | `static Origin capture(String sourceHash, DataSave city, HistorySave history) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 87 | 3 | `Origin resolved(SavedHistory.Reference nativeReference, DataSave city)` _(in SavedTimeline.Origin)_ |  |
| 91 | 5 | `private Origin(Origin origin, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 97 | 6 | `HistorySave load() throws IOException` _(in SavedTimeline.Origin)_ |  |
| 104 | 5 | `void write(Path target) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 111 | 9 | `private static String hash(HistorySave history) throws IOException` |  |

