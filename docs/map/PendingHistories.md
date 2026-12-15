# PendingHistories.java - 135 lines · 13 methods · 1 constants · model

`ham/citybuildersim/PendingHistories.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> A native target's temporary full history, bound to the exact city that can publish beside it.
> WHY: a city-first crash needs its full prefix without creating a permanent origin on ordinary Resume.

**Uses:** [SavedGenerations](SavedGenerations.md) (14), [GameFiles](GameFiles.md) (6), [SavedHistory](SavedHistory.md) (2), [SavedTimeline](SavedTimeline.md) (1), [HistorySave](HistorySave.md) (1)

**Used by (4):** [GameFiles](GameFiles.md), [SaveConversions](SaveConversions.md), [SaveWriter](SaveWriter.md), [SavedGenerations](SavedGenerations.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 17 | `PendingHistories.GSON` | `new Gson()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 18 | `private final Path authority, target, folder, ledger` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 120 | **type** `final class PendingHistories` | A native target's temporary full history, bound to the exact city that can publish beside it. |
| 19 | 1 | **type** `private record Binding(SavedGenerations.Witness city, SavedGenerations.StagedHistory history)` |  |
| 20 | 1 | **type** `private record Ledger(Binding before, Binding after)` |  |
| 22 | 6 | `PendingHistories(Path authority, Path target)` |  |
| 29 | 3 | `static Path directory(Path authority)` |  |
| 33 | 8 | `private Ledger read() throws IOException` |  |
| 42 | 5 | `private Binding selected(Ledger state, String cityHash)` |  |
| 48 | 6 | `Path path(SavedGenerations.StagedHistory history) throws IOException` |  |
| 55 | 9 | `SavedGenerations.AcceptedHistory accepted(SavedTimeline.Context city, String cityHash) throws IOException` |  |
| 65 | 20 | `SavedGenerations.StagedHistory stage(HistorySave history) throws IOException` |  |
| 86 | 8 | `void prepare(SavedGenerations.Witness city, SavedGenerations.StagedHistory history) throws IOException` |  |
| 96 | 11 | `void settle(Path liveHistory) throws IOException` | Physical city bytes alone choose which of the two bounded histories is still needed. |
| 108 | 3 | `void discardUnpublished(SavedGenerations.StagedHistory history) throws IOException` |  |
| 112 | 4 | `private boolean referenced(Ledger state, Path path) throws IOException` |  |
| 117 | 8 | `private void discard(Ledger previous, Ledger next) throws IOException` |  |
| 126 | 9 | `private void store(Ledger state) throws IOException` |  |

