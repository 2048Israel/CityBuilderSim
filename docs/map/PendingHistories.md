# PendingHistories.java - 131 lines · 12 methods · 1 constants · model

`ham/citybuildersim/PendingHistories.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> A native target's temporary full history, bound to the exact city that can publish beside it.
> WHY: a city-first crash needs its full prefix without creating a permanent origin on ordinary Resume.

**Uses:** [SavedGenerations](SavedGenerations.md) (13), [GameFiles](GameFiles.md) (6), [SavedHistory](SavedHistory.md) (2), [SavedTimeline](SavedTimeline.md) (1), [HistorySave](HistorySave.md) (1)

**Used by (3):** [GameFiles](GameFiles.md), [SaveWriter](SaveWriter.md), [SavedGenerations](SavedGenerations.md)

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
| 16 | 116 | **type** `final class PendingHistories` | A native target's temporary full history, bound to the exact city that can publish beside it. |
| 19 | 1 | **type** `private record Binding(SavedGenerations.Witness city, SavedGenerations.StagedHistory history)` |  |
| 20 | 1 | **type** `private record Ledger(Binding before, Binding after)` |  |
| 22 | 6 | `PendingHistories(Path authority, Path target)` |  |
| 29 | 8 | `private Ledger read() throws IOException` |  |
| 38 | 5 | `private Binding selected(Ledger state, String cityHash)` |  |
| 44 | 6 | `Path path(SavedGenerations.StagedHistory history) throws IOException` |  |
| 51 | 9 | `SavedGenerations.AcceptedHistory accepted(SavedTimeline.Context city, String cityHash) throws IOException` |  |
| 61 | 20 | `SavedGenerations.StagedHistory stage(HistorySave history) throws IOException` |  |
| 82 | 8 | `void prepare(SavedGenerations.Witness city, SavedGenerations.StagedHistory history) throws IOException` |  |
| 92 | 11 | `void settle(Path liveHistory) throws IOException` | Physical city bytes alone choose which of the two bounded histories is still needed. |
| 104 | 3 | `void discardUnpublished(SavedGenerations.StagedHistory history) throws IOException` |  |
| 108 | 4 | `private boolean referenced(Ledger state, Path path) throws IOException` |  |
| 113 | 8 | `private void discard(Ledger previous, Ledger next) throws IOException` |  |
| 122 | 9 | `private void store(Ledger state) throws IOException` |  |

