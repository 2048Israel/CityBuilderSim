# SavedHistory.java - 120 lines · 7 methods · 0 constants · model

`ham/citybuildersim/SavedHistory.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Ownership and time bounds of a saved history, independently of a successful pair write.
> WHY: matching month numbers cannot identify a city, and a fresh writer must rediscover
> unsafe destination history without loading its hundreds of series into the live model.

**Uses:** [HistorySave](HistorySave.md) (3), [DataSave](DataSave.md) (2), [CityCalendar](CityCalendar.md) (2)

**Used by (4):** [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [SaveConversions](SaveConversions.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 42 | `String cityId, pairToken` |  |
| 43 | `Integer cityMonth, lastMonth, latestYear` |  |
| 44 | `boolean ordered` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 107 | **type** `final class SavedHistory` | Ownership and time bounds of a saved history, independently of a successful pair write. |
| 15 | 1 | `private SavedHistory()` |  |
| 17 | 4 | `static boolean owned(String cityId, String cityToken, String historyId, String historyToken)` |  |
| 22 | 4 | `static boolean owned(DataSave city, HistorySave history)` |  |
| 27 | 4 | `static boolean needsPreservation(DataSave city, HistorySave history)` |  |
| 32 | 7 | `static boolean aheadOf(int cityMonth, HistorySave history)` |  |
| 41 | 5 | **type** `private static final class Metadata` | Only scalar metadata and the axis are retained; all observations and table cells are skipped. |
| 47 | 57 | `private static Metadata read(Path path, boolean history) throws IOException` |  |
| 106 | 14 | `static boolean destinationNeedsPreservation(Path city, Path history) throws IOException` | The destination's old bytes, never a Save As job's incoming identity, decide preservation. |

