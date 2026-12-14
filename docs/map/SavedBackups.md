# SavedBackups.java - 216 lines · 13 methods · 1 constants · model

`ham/citybuildersim/SavedBackups.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> One recoverable rolling backup generation for a native target's city, map and history.
> WHY: independently rotating three backups can manufacture a city/history pair that never existed.

**Uses:** [GameFiles](GameFiles.md) (16), [SavedHistory](SavedHistory.md) (6), [SavedTimeline](SavedTimeline.md) (4), [SavedGenerations](SavedGenerations.md) (2), [HistorySave](HistorySave.md) (1), [SaveConversions](SaveConversions.md) (1), [CityMap](CityMap.md) (1)

**Used by (3):** [GameFiles](GameFiles.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 21 | `SavedBackups.GSON` | `new Gson()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 126 | `private final GameFiles files` |  |
| 127 | `private final int slot` |  |
| 128 | `private final Journal state` |  |
| 129 | `private boolean installed` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 197 | **type** `final class SavedBackups` | One recoverable rolling backup generation for a native target's city, map and history. |
| 22 | 1 | **type** `private record Member(String target, String source, String hash)` |  |
| 23 | 1 | **type** `private record Journal(List<Member> members)` |  |
| 25 | 4 | `private static Path journal(GameFiles files, int slot)` |  |
| 30 | 10 | `private static Path source(GameFiles files, Member member) throws IOException` |  |
| 41 | 14 | `private static Journal read(GameFiles files, int slot) throws IOException` |  |
| 57 | 8 | `static Path logical(GameFiles files, int slot, Path member) throws IOException` | Discovery follows the complete journal, never a partially installed set of .bak files. |
| 66 | 4 | `static void recover(GameFiles files, int slot) throws IOException` |  |
| 71 | 11 | `private static void discardUnpublished(GameFiles files, int slot) throws IOException` |  |
| 83 | 29 | `private static void install(GameFiles files, int slot, Journal state) throws IOException` |  |
| 113 | 11 | `private static void cleanup(GameFiles files, Journal state)` |  |
| 125 | 84 | **type** `static final class Plan implements AutoCloseable` |  |
| 131 | 54 | `Plan(GameFiles files, int slot, HistorySave incoming) throws IOException` _(in SavedBackups.Plan)_ |  |
| 186 | 6 | `boolean handles(Path path)` _(in SavedBackups.Plan)_ |  |
| 193 | 11 | `void install() throws IOException` _(in SavedBackups.Plan)_ |  |
| 205 | 3 | `public void close()` _(in SavedBackups.Plan)_ |  |
| 210 | 6 | `private static boolean matchesMap(Path path, long expected, int month)` |  |

