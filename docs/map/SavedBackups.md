# SavedBackups.java - 412 lines · 29 methods · 1 constants · model

`ham/citybuildersim/SavedBackups.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> One recoverable rolling backup generation for a native target's city, map and history.
> WHY: independently rotating three backups can manufacture a city/history pair that never existed.

**Uses:** [OptionalReads](OptionalReads.md) (38), [GameFiles](GameFiles.md) (30), [SavePaths](SavePaths.md) (21), [SavedHistory](SavedHistory.md) (7), [SavedTimeline](SavedTimeline.md) (3), [SavedGenerations](SavedGenerations.md) (2), [HistorySave](HistorySave.md) (1), [CityMap](CityMap.md) (1)

**Used by (3):** [GameFiles](GameFiles.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 21 | `SavedBackups.GSON` | `new Gson()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 237 | `private final GameFiles files` |  |
| 238 | `private final int slot` |  |
| 239 | `private final Journal state` |  |
| 240 | `private boolean installed` |  |
| 242 | `private Journal previous` | The slot's backups as they stood before install (SVS1 REV 6), the swap that installed, and whether they went back. |
| 243 | `private Path installedBy` |  |
| 244 | `private boolean restored` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 393 | **type** `final class SavedBackups` | One recoverable rolling backup generation for a native target's city, map and history. |
| 22 | 1 | **type** `private record Member(String target, String source, String hash)` |  |
| 23 | 1 | **type** `private record Journal(List<Member> members)` |  |
| 25 | 4 | `private static Path journal(GameFiles files, int slot)` |  |
| 31 | 4 | `private static Path kept(GameFiles files, int slot)` | The journal of the slot's backups kept aside while a city swap that installed the next generation is under way (SVS1 REV 7). |
| 36 | 10 | `private static Path source(GameFiles files, Member member) throws IOException` |  |
| 47 | 3 | `private static Journal read(GameFiles files, int slot) throws IOException` |  |
| 51 | 13 | `private static Journal read(GameFiles files, int slot, Path journal) throws IOException` |  |
| 67 | 10 | `static Path logical(GameFiles files, int slot, Path member) throws IOException` | Discovery follows the complete journal, never a partially installed set of .bak files. |
| 78 | 8 | `private static Path logicalRead(GameFiles files, int slot, Path member) throws IOException` |  |
| 89 | 4 | `private static void probe(GameFiles files, int slot)` | Inspect all members before any rotation, cleanup, recovery or journal replacement. |
| 94 | 13 | `private static void probeRead(GameFiles files, int slot)` |  |
| 108 | 5 | `static void recover(GameFiles files, int slot) throws IOException` |  |
| 119 | 6 | `private static void restoreKept(GameFiles files, int slot)` | (SVS1 REV 7) The slot's backups kept aside by Plan.install go back if the city swap they were kept for never landed: a crash, a power cut or Quit without saving during the rename's retries left the next generation ins... |
| 126 | 1 | **type** `private record KeptAside(Journal previous, boolean landed)` |  |
| 129 | 15 | `private static KeptAside keptJournal(GameFiles files, int slot)` |  |
| 147 | 8 | `private static void dropKept(GameFiles files, int slot, Journal previous)` | The kept journal goes before the copies it names, so no journal is left naming copies that are gone. |
| 157 | 8 | `private static void writeJournal(Path journal, Journal state) throws IOException` | A journal is written whole and forced before it replaces the one it names. |
| 167 | 9 | `private static Journal recoveryJournal(GameFiles files, int slot)` |  |
| 178 | 10 | `private static boolean optionalInstall(GameFiles files, int slot, Journal state, boolean publish)` |  |
| 189 | 34 | `private static void install(GameFiles files, int slot, Journal state, boolean publish) throws IOException` |  |
| 224 | 11 | `private static void cleanup(GameFiles files, Journal state)` |  |
| 236 | 169 | **type** `static final class Plan implements AutoCloseable` |  |
| 246 | 4 | `Plan(GameFiles files, int slot, HistorySave incoming) throws IOException` _(in SavedBackups.Plan)_ |  |
| 252 | 9 | `private Journal optionalPlan()` _(in SavedBackups.Plan)_ |  |
| 263 | 49 | `private Journal prepare() throws IOException` _(in SavedBackups.Plan)_ | This operation stages only the optional backup; current conservation is checked separately. |
| 313 | 6 | `boolean handles(Path path)` _(in SavedBackups.Plan)_ |  |
| 321 | 7 | `void install(Path file) throws IOException` _(in SavedBackups.Plan)_ | The swap of {@code file} installs the staged generation before its rename, the slot's backup as it stood kept aside first. |
| 334 | 5 | `void refused(Path file)` _(in SavedBackups.Plan)_ | The swap that installed the generation did not land: the slot's backup goes back as it stood (SVS1 REV 6). |
| 341 | 3 | `void landed(Path file)` _(in SavedBackups.Plan)_ | The swap that installed the generation landed: the backups kept aside for it are dropped with their journal (SVS1 REV 7). |
| 346 | 11 | `private Journal optionalPrevious(Path file)` _(in SavedBackups.Plan)_ |  |
| 359 | 31 | `private Journal stagePrevious() throws IOException` _(in SavedBackups.Plan)_ | Copies of the slot's three backups as they stand (an absent one recorded absent), staged as prepare() stages the outgoing city. |
| 392 | 12 | `public void close()` _(in SavedBackups.Plan)_ |  |
| 406 | 6 | `private static boolean matchesMap(Path path, long expected, int month) throws IOException` |  |

