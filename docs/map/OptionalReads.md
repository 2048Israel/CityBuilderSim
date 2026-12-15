# OptionalReads.java - 136 lines · 23 methods · 2 constants · model

`ham/citybuildersim/OptionalReads.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The one failure boundary for optional saved observations and backup discovery.

**Uses:** [SaveInputs](SaveInputs.md) (8), [GameFiles](GameFiles.md) (3), [SaveConversions](SaveConversions.md) (1)

**Used by (19):** [CpiCoverageFinding](CpiCoverageFinding.md), [Game](Game.md), [GameFiles](GameFiles.md), [GamePrefs](GamePrefs.md), [HistorySave](HistorySave.md), [Inbox](Inbox.md), [InputLog](InputLog.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveInputs](SaveInputs.md), [SaveInputsCheck](SaveInputsCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedCities](SavedCities.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 22 | `OptionalReads.LIMIT` | `16` |  |
| 23 | `OptionalReads.ACTIVE` | `new ThreadLocal<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 25 | `final Set<Issue> issues` |  |
| 26 | `final Set<Path> frozen` |  |
| 27 | `boolean freezeAll` |  |
| 30 | `private final State previous` |  |
| 31 | `private final State state` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 124 | **type** `final class OptionalReads` | The one failure boundary for optional saved observations and backup discovery. |
| 14 | 1 | `private OptionalReads()` |  |
| 15 | 1 | `{ ... }` |  |
| 16 | 1 | **type** `interface Read<T>` |  |
| 16 | 1 | `T read() throws IOException` _(in OptionalReads.Read)_ |  |
| 17 | 1 | **type** `record Issue(Path path, String purpose, String detail)` |  |
| 18 | 4 | **type** `record Outcome<T>(T value, Issue issue, IOException problem)` |  |
| 19 | 1 | `boolean available()` _(in OptionalReads.Outcome)_ |  |
| 20 | 1 | `T orThrow() throws IOException` _(in OptionalReads.Outcome)_ |  |
| 24 | 5 | **type** `private static final class State` |  |
| 29 | 7 | **type** `static final class Scope implements AutoCloseable` |  |
| 32 | 1 | `Scope()` _(in OptionalReads.Scope)_ |  |
| 33 | 1 | `List<Issue> issues()` _(in OptionalReads.Scope)_ |  |
| 34 | 1 | `public void close()` _(in OptionalReads.Scope)_ |  |
| 36 | 1 | `static Scope scope()` |  |
| 37 | 16 | `static<T> Outcome<T> read(String purpose, Path path, Read<T> operation)` |  |
| 53 | 5 | `static<T> Outcome<T> backup(Path target, Read<T> operation)` |  |
| 59 | 7 | `static void unavailable(String purpose, Path path, Exception failure)` |  |
| 66 | 9 | `private static Path key(Path target) throws IOException` |  |
| 75 | 5 | `private static Path identity(State state, Path target)` |  |
| 80 | 7 | `static void freeze(Path target)` |  |
| 87 | 6 | `static boolean frozen(Path target)` |  |
| 93 | 8 | `static boolean firstBackupProbe(Path target)` |  |
| 101 | 1 | `static void freezeAllBackups()` |  |
| 103 | 5 | `static boolean absent(Path file) throws IOException` |  |
| 108 | 5 | `static boolean missingDirectory(Path folder) throws IOException` |  |
| 113 | 6 | `static List<Issue> merge(List<Issue> first, List<Issue> second)` |  |
| 119 | 10 | `private static boolean admit(Set<Issue> issues, Issue issue)` |  |
| 129 | 3 | `static GameFiles.Result reporting(java.util.function.Supplier<GameFiles.Result> action)` |  |
| 133 | 3 | `static Outcome<String> backupBytes(Path path)` | A failed stat is unavailable; only an actual missing file is ordinary absence. |

