# HistoryInstallFailureFixture.java - 134 lines · 11 methods · 0 constants · model

`ham/citybuildersim/HistoryInstallFailureFixture.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Save-check fixture: obstruct the final history rename after the coherent predecessor was staged.

**Uses:** [SaveWriter](SaveWriter.md) (15), [GameFiles](GameFiles.md) (6), [SaveInputs](SaveInputs.md) (5), [Game](Game.md) (3)

**Used by (2):** [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveSlotCheck](SaveSlotCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 12 | `private final GameFiles files` |  |
| 13 | `private final int slot` |  |
| 14 | `private final Path target, kept, blocker` |  |
| 15 | `private boolean obstructed, original` |  |
| 16 | `private int attempts` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 124 | **type** `final class HistoryInstallFailureFixture implements AutoCloseable, Consumer<String>` | Save-check fixture: obstruct the final history rename after the coherent predecessor was staged. |
| 18 | 7 | `HistoryInstallFailureFixture(GameFiles files, int slot)` |  |
| 26 | 1 | `int attempts()` |  |
| 28 | 17 | `public void accept(String stage)` |  |
| 46 | 5 | `private void attach(SaveWriter.Job job)` |  |
| 53 | 9 | `void queued(Game game, Runnable submit) throws Exception` | Retain the actual Game job, completion callback and inbox reporting. |
| 64 | 31 | `void quit(Game game) throws Exception` | Quit waits for the writer; attach to its actual queued job before releasing it. |
| 96 | 9 | `private SaveWriter.Job waiting(SaveWriter writer) throws ReflectiveOperationException` |  |
| 107 | 5 | `GameFiles.Result write(SaveWriter.Job job) throws IOException` | Obstruct an external job used by the undrained-result fixture, without reporting it through the live Game. |
| 114 | 10 | `GameFiles.Result sync(Game game, String slotName) throws IOException` | Obstruct the actual public synchronous Save after its city lands, retaining its reporting and live-history path. |
| 125 | 7 | `private void restore() throws IOException` |  |
| 133 | 1 | `public void close() throws IOException` |  |

