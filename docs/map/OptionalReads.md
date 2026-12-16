# OptionalReads.java - 134 lines · 23 methods · 2 constants · model

`ham/citybuildersim/OptionalReads.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> The one failure boundary for optional saved observations and backup discovery.

**Uses:** [GameFiles](GameFiles.md) (3), [SaveConversions](SaveConversions.md) (1), [SavePaths](SavePaths.md) (1)

**Used by (11):** [Game](Game.md), [GameFiles](GameFiles.md), [Inbox](Inbox.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SavedBackups](SavedBackups.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 23 | `OptionalReads.LIMIT` | `16` |  |
| 24 | `OptionalReads.ACTIVE` | `new ThreadLocal<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 26 | `final Set<Issue> issues` |  |
| 27 | `final Set<Path> frozen` |  |
| 28 | `boolean freezeAll` |  |
| 31 | `private final State previous` |  |
| 32 | `private final State state` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 121 | **type** `final class OptionalReads` | The one failure boundary for optional saved observations and backup discovery. |
| 15 | 1 | `private OptionalReads()` |  |
| 16 | 1 | `{ ... }` |  |
| 17 | 1 | **type** `interface Read<T>` |  |
| 17 | 1 | `T read() throws IOException` _(in OptionalReads.Read)_ |  |
| 18 | 1 | **type** `record Issue(Path path, String purpose, String detail)` |  |
| 19 | 4 | **type** `record Outcome<T>(T value, Issue issue, IOException problem)` |  |
| 20 | 1 | `boolean available()` _(in OptionalReads.Outcome)_ |  |
| 21 | 1 | `T orThrow() throws IOException` _(in OptionalReads.Outcome)_ |  |
| 25 | 5 | **type** `private static final class State` |  |
| 30 | 7 | **type** `static final class Scope implements AutoCloseable` |  |
| 33 | 1 | `Scope()` _(in OptionalReads.Scope)_ |  |
| 34 | 1 | `List<Issue> issues()` _(in OptionalReads.Scope)_ |  |
| 35 | 1 | `public void close()` _(in OptionalReads.Scope)_ |  |
| 37 | 1 | `static Scope scope()` |  |
| 38 | 13 | `static<T> Outcome<T> read(String purpose, Path path, Read<T> operation)` |  |
| 51 | 5 | `static<T> Outcome<T> backup(Path target, Read<T> operation)` |  |
| 57 | 7 | `static void unavailable(String purpose, Path path, Exception failure)` |  |
| 64 | 9 | `private static Path key(Path target)` |  |
| 73 | 5 | `private static Path identity(State state, Path target)` |  |
| 78 | 7 | `static void freeze(Path target)` |  |
| 85 | 6 | `static boolean frozen(Path target)` |  |
| 91 | 8 | `static boolean firstBackupProbe(Path target)` |  |
| 99 | 1 | `static void freezeAllBackups()` |  |
| 101 | 5 | `static boolean absent(Path file) throws IOException` |  |
| 106 | 5 | `static boolean missingDirectory(Path folder) throws IOException` |  |
| 111 | 6 | `static List<Issue> merge(List<Issue> first, List<Issue> second)` |  |
| 117 | 10 | `private static boolean admit(Set<Issue> issues, Issue issue)` |  |
| 127 | 3 | `static GameFiles.Result reporting(java.util.function.Supplier<GameFiles.Result> action)` |  |
| 131 | 3 | `static Outcome<String> backupBytes(Path path)` | A failed stat is unavailable; only an actual missing file is ordinary absence. |

