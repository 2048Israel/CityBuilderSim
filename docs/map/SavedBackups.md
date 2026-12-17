# SavedBackups.java - 348 lines · 22 methods · 1 constants · model

`ham/citybuildersim/SavedBackups.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> One recoverable rolling backup generation for a native target's city, map and history.
> WHY: independently rotating three backups can manufacture a city/history pair that never existed.

**Uses:** [OptionalReads](OptionalReads.md) (32), [GameFiles](GameFiles.md) (23), [SavePaths](SavePaths.md) (18), [SavedHistory](SavedHistory.md) (7), [SavedTimeline](SavedTimeline.md) (3), [SavedGenerations](SavedGenerations.md) (2), [HistorySave](HistorySave.md) (1), [CityMap](CityMap.md) (1)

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
| 187 | `private Journal previous` | The slot's backups as they stood before install (SVS1 REV 6), the swap that installed, and whether they went back. |
| 188 | `private Path installedBy` |  |
| 189 | `private boolean restored` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 329 | **type** `final class SavedBackups` | One recoverable rolling backup generation for a native target's city, map and history. |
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
| 181 | 160 | **type** `static final class Plan implements AutoCloseable` |  |
| 191 | 4 | `Plan(GameFiles files, int slot, HistorySave incoming) throws IOException` _(in SavedBackups.Plan)_ |  |
| 197 | 9 | `private Journal optionalPlan()` _(in SavedBackups.Plan)_ |  |
| 208 | 49 | `private Journal prepare() throws IOException` _(in SavedBackups.Plan)_ | This operation stages only the optional backup; current conservation is checked separately. |
| 258 | 6 | `boolean handles(Path path)` _(in SavedBackups.Plan)_ |  |
| 266 | 7 | `void install(Path file) throws IOException` _(in SavedBackups.Plan)_ | The swap of {@code file} installs the staged generation before its rename, the slot's backup as it stood kept aside first. |
| 279 | 5 | `void refused(Path file)` _(in SavedBackups.Plan)_ | The swap that installed the generation did not land: the slot's backup goes back as it stood (SVS1 REV 6). |
| 286 | 8 | `private Journal optionalPrevious()` _(in SavedBackups.Plan)_ |  |
| 296 | 28 | `private Journal stagePrevious() throws IOException` _(in SavedBackups.Plan)_ | Copies of the slot's three backups as they stand (an absent one recorded absent), staged as prepare() stages the outgoing city. |
| 326 | 14 | `public void close()` _(in SavedBackups.Plan)_ |  |
| 342 | 6 | `private static boolean matchesMap(Path path, long expected, int month) throws IOException` |  |

