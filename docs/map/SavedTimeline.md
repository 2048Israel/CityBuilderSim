# SavedTimeline.java - 101 lines · 13 methods · 0 constants · model

`ham/citybuildersim/SavedTimeline.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork.
> WHY: a founding identity alone lets an abandoned future grow back into a rewound city.

**Uses:** [HistorySave](HistorySave.md) (9), [DataSave](DataSave.md) (6), [SavedHistory](SavedHistory.md) (5)

**Used by (7):** [DataSave](DataSave.md), [Game](Game.md), [GameFiles](GameFiles.md), [Recording](Recording.md), [ReplayCity](ReplayCity.md), [SaveConversions](SaveConversions.md), [SavedHistory](SavedHistory.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 51 | `final String sourceHash, snapshotHash, cityId, timelineId` |  |
| 52 | `final int throughMonth` |  |
| 53 | `private final transient HistorySave snapshot` |  |
| 54 | `private final transient SavedHistory.Reference reference` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 85 | **type** `final class SavedTimeline` | The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork. |
| 18 | 1 | `private SavedTimeline()` |  |
| 20 | 1 | `static String effective(String city, String timeline)` |  |
| 22 | 6 | `static boolean same(String city, String timeline, String token, String otherCity, String otherTimeline, String otherToken)` |  |
| 29 | 7 | `static int through(DataSave city, SavedHistory.Metadata history, int requested)` |  |
| 37 | 4 | `static void stamp(HistorySave history, DataSave city)` |  |
| 42 | 6 | `static void fork(DataSave city)` |  |
| 50 | 41 | **type** `static final class Origin` | Immutable proof of one native accepted prefix; the source may disappear after a Save As. |
| 56 | 5 | `private Origin(String sourceHash, String hash, DataSave city, HistorySave snapshot, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 62 | 5 | `static Origin capture(String sourceHash, DataSave city, HistorySave history) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 68 | 3 | `Origin resolved(SavedHistory.Reference nativeReference, DataSave city)` _(in SavedTimeline.Origin)_ |  |
| 72 | 5 | `private Origin(Origin origin, SavedHistory.Reference reference)` _(in SavedTimeline.Origin)_ |  |
| 78 | 6 | `HistorySave load() throws IOException` _(in SavedTimeline.Origin)_ |  |
| 85 | 5 | `void write(Path target) throws IOException` _(in SavedTimeline.Origin)_ |  |
| 92 | 9 | `private static String hash(HistorySave history) throws IOException` |  |

