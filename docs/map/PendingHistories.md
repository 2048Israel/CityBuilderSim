# PendingHistories.java - 274 lines · 28 methods · 1 constants · model

`ham/citybuildersim/PendingHistories.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> A native target's temporary full history, bound to the exact city that can publish beside it.
> WHY: a city-first crash needs its full prefix without creating a permanent origin on ordinary Resume.

**Uses:** [SavedHistory](SavedHistory.md) (24), [SavedGenerations](SavedGenerations.md) (21), [OptionalReads](OptionalReads.md) (13), [SaveInputs](SaveInputs.md) (10), [GameFiles](GameFiles.md) (8), [SavePaths](SavePaths.md) (8), [SavedTimeline](SavedTimeline.md) (5), [HistorySave](HistorySave.md) (2)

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
| 22 | `private final SavedHistory.Coverage coverage` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 258 | **type** `final class PendingHistories` | A native target's temporary full history, bound to the exact city that can publish beside it. |
| 23 | 1 | **type** `private record Binding(SavedGenerations.Witness city, SavedGenerations.StagedHistory history)` |  |
| 24 | 1 | **type** `private record Ledger(Binding before, Binding after)` |  |
| 26 | 3 | `PendingHistories(Path authority, Path target)` |  |
| 30 | 12 | `PendingHistories(Path authority, Path target, SavedHistory.Coverage coverage)` |  |
| 43 | 3 | `static Path directory(Path authority)` |  |
| 47 | 9 | `private Ledger read() throws IOException` |  |
| 57 | 3 | `private OptionalReads.Outcome<Ledger> inspected()` |  |
| 61 | 5 | `private Binding selected(Ledger state, String cityHash)` |  |
| 67 | 8 | `Path path(SavedGenerations.StagedHistory history) throws IOException` |  |
| 76 | 7 | `private boolean matches(Binding bound, SavedHistory.Reference reference)` |  |
| 84 | 11 | `private SavedHistory.Reference verified(Binding bound) throws IOException` |  |
| 97 | 10 | `List<SavedHistory.Reference> candidates() throws IOException` | Every proven binding remains discoverable when the player restores another exact city generation. |
| 109 | 4 | `List<SavedHistory.Reference> optionalCandidates()` |  |
| 114 | 3 | `SavedGenerations.AcceptedHistory accepted(SavedTimeline.Context city, String cityHash) throws IOException` |  |
| 118 | 7 | `SavedGenerations.AcceptedHistory acceptedBoundaryInputs(SavedTimeline.Context city, String cityHash) throws IOException` |  |
| 126 | 3 | `void protect(SavedHistory.Metadata next) throws IOException` |  |
| 130 | 8 | `void protectBoundaryInputs(SavedHistory.Metadata next) throws IOException` |  |
| 139 | 3 | `SavedGenerations.StagedHistory stage(HistorySave history) throws IOException` |  |
| 143 | 24 | `SavedGenerations.StagedHistory stageBoundaryInputs(HistorySave history) throws IOException` |  |
| 168 | 3 | `void prepare(SavedGenerations.Witness city, SavedGenerations.StagedHistory history) throws IOException` |  |
| 172 | 21 | `void prepareBoundaryInputs(SavedGenerations.Witness city, SavedGenerations.StagedHistory history) throws IOException` |  |
| 194 | 11 | `private void retainReplacement(SavedGenerations.StagedHistory history) throws IOException` |  |
| 207 | 3 | `void settle(Path liveHistory) throws IOException` | Physical city bytes alone choose which of the two bounded histories is still needed. |
| 211 | 15 | `void settleBoundaryInputs(Path liveHistory) throws IOException` |  |
| 227 | 3 | `void discardUnpublished(SavedGenerations.StagedHistory history) throws IOException` |  |
| 231 | 3 | `void discardUnpublishedBoundaryInputs(SavedGenerations.StagedHistory history) throws IOException` |  |
| 235 | 4 | `private boolean referenced(Ledger state, Path path) throws IOException` |  |
| 240 | 12 | `private void preserveDiscarded(Ledger previous, Ledger next, SavedHistory.Metadata continuing) throws IOException` |  |
| 253 | 11 | `private void discard(Ledger previous, Ledger next) throws IOException` |  |
| 265 | 9 | `private void store(Ledger state) throws IOException` |  |

