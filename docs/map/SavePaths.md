# SavePaths.java - 168 lines · 24 methods · 0 constants · model

`ham/citybuildersim/SavePaths.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Physical save paths, including absent targets beneath real parents.

**Uses:** [GameFiles](GameFiles.md) (9), [SaveInputs](SaveInputs.md) (5)

**Used by (22):** [BuildingCatalog](BuildingCatalog.md), [Consumption](Consumption.md), [Credits](Credits.md), [DataSave](DataSave.md), [EarthSite](EarthSite.md), [Game](Game.md), [GameFiles](GameFiles.md), [Notice](Notice.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveInputs](SaveInputs.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md), [WorldMarket](WorldMarket.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 111 | `private final Path path` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 12 | 157 | **type** `final class SavePaths` | Physical save paths, including absent targets beneath real parents. |
| 13 | 1 | `private SavePaths()` |  |
| 15 | 1 | `static Path lexicalRelative(Path root, Path path)` |  |
| 17 | 1 | `static Path absolute(Path path)` |  |
| 18 | 1 | `static boolean sameAddress(Path first, Path second)` |  |
| 21 | 5 | `static Path currentOutput(Path path)` | Required output identity only; optional sources resolve inside their parser boundary. |
| 27 | 4 | `static Path canonical(Path path)` |  |
| 32 | 24 | `private static Path canonicalRead(Path path)` |  |
| 58 | 3 | `private static Path nearestExisting(Path path) throws IOException` | Resolve the nearest existing physical ancestor once, without replaying its whole drive-root prefix. |
| 62 | 21 | `private static Path nearestExistingRead(Path path) throws IOException` |  |
| 84 | 5 | `static Path within(Path root, Path path) throws IOException` |  |
| 90 | 5 | `static Path relative(Path root, String name) throws IOException` |  |
| 96 | 4 | `static Path bounded(Path root, Path path)` |  |
| 101 | 3 | `static boolean same(Path first, Path second)` |  |
| 105 | 3 | `static boolean contains(Path root, Path target)` |  |
| 110 | 4 | **type** `static final class Resolved` | A resolved operand cannot be forged by a caller with an arbitrary lexical Path. |
| 112 | 1 | `private Resolved(Path path)` _(in SavePaths.Resolved)_ |  |
| 114 | 1 | `static Resolved resolved(Path path)` |  |
| 115 | 1 | `static boolean containsResolved(Resolved root, Resolved target)` |  |
| 118 | 3 | `static boolean lexicallyContains(Path root, Path target)` | Lexical refusal is useful before resolving an optional or disconnected authority. |
| 122 | 3 | `static String reference(Path root, Path target) throws IOException` |  |
| 127 | 1 | `static Path saves(Path app)` | Each user-selected namespace keeps its own physical authority, including a redirected saves/ alone. |
| 129 | 5 | `static Path publication(Path app, Path target) throws IOException` |  |
| 135 | 5 | `static String appReference(Path app, Path target) throws IOException` |  |
| 141 | 8 | `static Path appRelative(Path app, String name) throws IOException` |  |
| 151 | 17 | `static int slot(Path saves, Path target)` | Inspect only the requested physical target; another slot's broken alias cannot participate in its lock. |

