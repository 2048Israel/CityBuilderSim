# SavedBackups.java - 296 lines · 19 methods · 1 constants · model

`ham/citybuildersim/SavedBackups.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> One recoverable rolling backup generation for a native target's city, map and history.
> WHY: independently rotating three backups can manufacture a city/history pair that never existed.

**Uses:** [OptionalReads](OptionalReads.md) (29), [GameFiles](GameFiles.md) (21), [SavePaths](SavePaths.md) (18), [SaveInputs](SaveInputs.md) (15), [SavedHistory](SavedHistory.md) (9), [SavedTimeline](SavedTimeline.md) (3), [SavedGenerations](SavedGenerations.md) (2), [HistorySave](HistorySave.md) (1), [CityMap](CityMap.md) (1)

**Used by (3):** [GameFiles](GameFiles.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 21 | `SavedBackups.GSON` | `new Gson()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 182 | `private final GameFiles files` |  |
| 183 | `private final int slot` |  |
| 184 | `private final Journal state` |  |
| 185 | `private boolean installed` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 277 | **type** `final class SavedBackups` | One recoverable rolling backup generation for a native target's city, map and history. |
| 22 | 1 | **type** `private record Member(String target, String source, String hash)` |  |
| 23 | 1 | **type** `private record Journal(List<Member> members)` |  |
| 25 | 4 | `private static Path journal(GameFiles files, int slot)` |  |
| 30 | 10 | `private static Path source(GameFiles files, Member member) throws IOException` |  |
| 41 | 14 | `private static Journal read(GameFiles files, int slot) throws IOException` |  |
| 58 | 10 | `static Path logical(GameFiles files, int slot, Path member) throws IOException` | Discovery follows the complete journal, never a partially installed set of .bak files. |
| 69 | 8 | `private static Path logicalRead(GameFiles files, int slot, Path member) throws IOException` |  |
| 80 | 4 | `private static void probe(GameFiles files, int slot)` | Inspect all members before any rotation, cleanup, recovery or journal replacement. |
| 85 | 13 | `private static void probeRead(GameFiles files, int slot)` |  |
| 99 | 4 | `static void recover(GameFiles files, int slot) throws IOException` |  |
| 105 | 9 | `private static Journal recoveryJournal(GameFiles files, int slot)` |  |
| 116 | 10 | `private static boolean optionalInstall(GameFiles files, int slot, Journal state, boolean publish)` |  |
| 127 | 41 | `private static void install(GameFiles files, int slot, Journal state, boolean publish) throws IOException` |  |
| 169 | 11 | `private static void cleanup(GameFiles files, Journal state)` |  |
| 181 | 108 | **type** `static final class Plan implements AutoCloseable` |  |
| 187 | 4 | `Plan(GameFiles files, int slot, HistorySave incoming) throws IOException` _(in SavedBackups.Plan)_ |  |
| 193 | 9 | `private Journal optionalPlan()` _(in SavedBackups.Plan)_ |  |
| 204 | 59 | `private Journal prepare() throws IOException` _(in SavedBackups.Plan)_ | This operation stages only the optional backup; current conservation is checked separately. |
| 264 | 6 | `boolean handles(Path path)` _(in SavedBackups.Plan)_ |  |
| 271 | 4 | `void install() throws IOException` _(in SavedBackups.Plan)_ |  |
| 277 | 11 | `public void close()` _(in SavedBackups.Plan)_ |  |
| 290 | 6 | `private static boolean matchesMap(Path path, long expected, int month) throws IOException` |  |

