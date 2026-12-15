# PendingHistories.java - 207 lines · 18 methods · 1 constants · model

`ham/citybuildersim/PendingHistories.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> A native target's temporary full history, bound to the exact city that can publish beside it.
> WHY: a city-first crash needs its full prefix without creating a permanent origin on ordinary Resume.

**Uses:** [SavedHistory](SavedHistory.md) (20), [SavedGenerations](SavedGenerations.md) (14), [GameFiles](GameFiles.md) (8), [SavedTimeline](SavedTimeline.md) (4), [HistorySave](HistorySave.md) (1)

**Used by (5):** [GameFiles](GameFiles.md), [SaveConversions](SaveConversions.md), [SaveWriter](SaveWriter.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 18 | `PendingHistories.GSON` | `new Gson()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 19 | `private final Path authority, target, folder, ledger` |  |
| 20 | `private final GameFiles files` |  |
| 21 | `private final int slot` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 191 | **type** `final class PendingHistories` | A native target's temporary full history, bound to the exact city that can publish beside it. |
| 22 | 1 | **type** `private record Binding(SavedGenerations.Witness city, SavedGenerations.StagedHistory history)` |  |
| 23 | 1 | **type** `private record Ledger(Binding before, Binding after)` |  |
| 25 | 12 | `PendingHistories(Path authority, Path target)` |  |
| 38 | 3 | `static Path directory(Path authority)` |  |
| 42 | 8 | `private Ledger read() throws IOException` |  |
| 51 | 5 | `private Binding selected(Ledger state, String cityHash)` |  |
| 57 | 8 | `Path path(SavedGenerations.StagedHistory history) throws IOException` |  |
| 66 | 7 | `private boolean matches(Binding bound, SavedHistory.Reference reference)` |  |
| 74 | 11 | `private SavedHistory.Reference verified(Binding bound) throws IOException` |  |
| 87 | 10 | `List<SavedHistory.Reference> candidates() throws IOException` | Every proven binding remains discoverable when the player restores another exact city generation. |
| 98 | 7 | `SavedGenerations.AcceptedHistory accepted(SavedTimeline.Context city, String cityHash) throws IOException` |  |
| 106 | 8 | `void protect(SavedHistory.Metadata next) throws IOException` |  |
| 115 | 20 | `SavedGenerations.StagedHistory stage(HistorySave history) throws IOException` |  |
| 136 | 10 | `void prepare(SavedGenerations.Witness city, SavedGenerations.StagedHistory history) throws IOException` |  |
| 148 | 15 | `void settle(Path liveHistory) throws IOException` | Physical city bytes alone choose which of the two bounded histories is still needed. |
| 164 | 3 | `void discardUnpublished(SavedGenerations.StagedHistory history) throws IOException` |  |
| 168 | 4 | `private boolean referenced(Ledger state, Path path) throws IOException` |  |
| 173 | 12 | `private void preserveDiscarded(Ledger previous, Ledger next, SavedHistory.Metadata continuing) throws IOException` |  |
| 186 | 11 | `private void discard(Ledger previous, Ledger next) throws IOException` |  |
| 198 | 9 | `private void store(Ledger state) throws IOException` |  |

