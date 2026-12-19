# SaveWriter.java - 434 lines · 28 methods · 4 constants · model

`ham/citybuildersim/SaveWriter.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The one thread saves are written on, for the whole JVM: it takes a
> finished snapshot of a city and turns it into the save, the map and the
> history files, one file at a time, off the game's clock. No JavaFX.
> 
> WHY IT EXISTS (UP1, 2026-10-22)
> 
> The autosave ran inside the month, on the FX thread, and turning DataSave
> and HistorySave into JSON and writing three files was most of what a long
> game's frames waited on: at month 4,000 it held the thread 170 ms every
> twelve months, 31% of the FX thread at 50x speed, the longest frame on every
> screen, and it grew with every month played (the history is 13 MB there,
> two thirds of the cost). Only filling the save has to happen where the model
> is safe to read; Game does that on the FX thread, hands the writer a
> snapshot() of the save and a snapshot of the history that is owed (GT1:
> the writer makes its copy as its first act, and the history makes it
> itself before it next changes), and goes on with the month. The writer
> never sees a live object.
> 
> ONE WRITER, ONE FILE AT A TIME, EVERY JOB WHOLE (SVS1, 2026-12-16). Jobs
> are written in the order they were asked for, each one, and each caller is
> told its own result once; two writes to one file never run beside each
> other. WHY: a job for a file that already had one waiting used to replace
> it, and the replaced job's caller was never told - another game's Save or
> Quit to the same slot vanished with its callback and its counter
> (REV-SAVE1-r3 P1, DS-SAVE finding 2). The thread is started when
> there is something to write and ends when there is not; it is not a daemon,
> so a JVM that ends by itself waits for a write in flight (System.exit does
> not, which is why Game.saveForQuit() waits for it).

**Uses:** [GameFiles](GameFiles.md) (25), [HistorySave](HistorySave.md) (7), [DataSave](DataSave.md) (5), [SavedGenerations](SavedGenerations.md) (5), [SavePaths](SavePaths.md) (4), [PendingHistories](PendingHistories.md) (4), [SavedTimeline](SavedTimeline.md) (3), [SavedHistory](SavedHistory.md) (3)

**Used by (16):** [FirstHourCheck](FirstHourCheck.md), [Game](Game.md), [HistoryInstallFailure](HistoryInstallFailure.md), [KeptPaperFixture](KeptPaperFixture.md), [LicenceFeesCheck](LicenceFeesCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ParkingCheck](ParkingCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [Recording](Recording.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveSafetyCheck](SaveSafetyCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [UiProbe](UiProbe.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 41 | `SaveWriter.CLOCK_MS` | `25` | The most the month that autosaves may hold the clock, in milliseconds: the fill of the save and the snapshot of the history. |
| 44 | `SaveWriter.FLOOR_SECONDS` | `30` | The least real time, in seconds, between two autosaves (Jerus, 2026-10-22: "At most every 30 s"); a month due inside it waits for the next due month past it. |
| 86 | `SaveWriter.Job.stagesForChecks` | `new ThreadLocal<>()` | The public synchronous Save constructs its own Job; capture its calling thread's scoped fixture once. |
| 266 | `SaveWriter.SHARED` | `new SaveWriter()` | The one writer every city in the JVM shares: what shared() hands out. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 73 | `private final GameFiles files` |  |
| 74 | `private final int slot` |  |
| 75 | `private final DataSave data` |  |
| 76 | `private final HistorySave history` |  |
| 77 | `private final HistorySave.Later laterHistory` |  |
| 78 | `private final byte[] map` |  |
| 79 | `private final String pairToken` |  |
| 80 | `Runnable picture` | GLB1-A: a frozen view, released after the slot locks are free |
| 81 | `private final SavedTimeline.Ticket ticket` | GLB1-A: a frozen view, released after the slot locks are free |
| 82 | `private HistorySave preparedHistory` |  |
| 84 | `private volatile Precondition precondition` | What the slot must hold for this job to write, or null for no condition (onlyIf). |
| 87 | `transient Consumer<String> stageForChecks` |  |
| 254 | `final Task job` |  |
| 255 | `final Consumer<GameFiles.Result> done` |  |
| 256 | `final Path target` |  |
| 277 | `private final Deque<Waiting> waiting` | Waiting jobs in the order they were asked for, every one kept whole with its caller (SVS1: never replaced by path). |
| 280 | `private Thread worker` | The thread writing, or null when none is running. |
| 283 | `private int beingWritten` | How many jobs are out of the map and being written right now: 1 while the writer writes, never more. |
| 285 | `private boolean held` |  |
| 286 | `private int writes` |  |
| 287 | `private int mostAtOnce` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 397 | **type** `public final class SaveWriter` | The one thread saves are written on, for the whole JVM: it takes a finished snapshot of a city and turns it into the save, the map and the history files, one file at a time, off the game's clock. |
| 48 | 3 | **type** `public interface Precondition` | A job's condition on what its slot holds when its turn comes (Job.onlyIf): the refusal's words for the player, or null to write. |
| 49 | 1 | `String refusal(GameFiles files, int slot)` _(in SaveWriter.Precondition)_ |  |
| 57 | 8 | **type** `public interface Task` | Anything the one writer writes (TR1, 2026-10-31): the autosave's Job, and a recording's month or history (Recording). |
| 60 | 1 | `Path target()` _(in SaveWriter.Task)_ | The file this task is for: the queue's identity, resolved once when it is submitted. |
| 63 | 1 | `GameFiles.Result write()` _(in SaveWriter.Task)_ | Writes it, on the writer's thread; the outcome is returned, not thrown. |
| 71 | 180 | **type** `public static final class Job implements Task` | One city to put on disk: the three things a save is, already taken off the live model on the FX thread. |
| 90 | 10 | `public Job(GameFiles files, int slot, DataSave data, HistorySave history, byte[] map)` _(in SaveWriter.Job)_ | Copies both DTOs before stamping; {@code map} is the city map's sidecar bytes, or null when the city has none. |
| 105 | 10 | `public Job(GameFiles files, int slot, DataSave data, HistorySave.Later history, byte[] map)` _(in SaveWriter.Job)_ | An autosave's job (GT1): its own history snapshot is still owed, copied by the first of this job's write() and the history's next change to ask for it - see HistorySave.snapshotLater(). |
| 117 | 1 | `DataSave data()` _(in SaveWriter.Job)_ | For SaveSlotCheck: the save this job writes. |
| 118 | 1 | `SavedTimeline.Ticket ticket()` _(in SaveWriter.Job)_ |  |
| 125 | 4 | `Job onlyIf(Precondition check)` _(in SaveWriter.Job)_ | Writes only if {@code check} finds the slot as its caller needs it, read under the slot's write lock before anything of the slot is touched (REV-SVS1 #3: the autosave never writes over another city put there from outs... |
| 131 | 8 | `synchronized HistorySave history()` _(in SaveWriter.Job)_ | For SaveSlotCheck: the history this job writes (copied now, on the calling thread, if the writer has not yet). |
| 141 | 1 | `byte[] map()` _(in SaveWriter.Job)_ | For SaveSlotCheck: the map's bytes, or null when the city has none. |
| 145 | 3 | `public Path target()` _(in SaveWriter.Job)_ | The file this job is for: the save's; two jobs with the same target never run beside each other. |
| 149 | 1 | **type** `private record OutputPaths(Path city, Path history, Path map)` _(in SaveWriter.Job)_ |  |
| 152 | 6 | `private OutputPaths requiredOutputs() throws java.io.IOException` _(in SaveWriter.Job)_ | These paths name the required current outputs, rather than optional graph candidates. |
| 165 | 83 | `public GameFiles.Result write()` _(in SaveWriter.Job)_ | Writes all three files and returns the save's outcome with the history's beside it (UP6, LB3-S): a history that could not be written is printed and carried in the result's historyError, so a new save beside an old his... |
| 249 | 1 | `private void stage(String name)` _(in SaveWriter.Job)_ |  |
| 253 | 11 | **type** `private static final class Waiting` | A task waiting its turn, and who to tell when it has been written. |
| 258 | 5 | `Waiting(Task job, Consumer<GameFiles.Result> done, Path target)` _(in SaveWriter.Waiting)_ |  |
| 269 | 3 | `static SaveWriter shared()` | The writer every save in this JVM goes through. |
| 289 | 1 | `SaveWriter()` |  |
| 298 | 17 | `void submit(Task job, Consumer<GameFiles.Result> done)` | Hands a job to the writer and returns at once. |
| 317 | 3 | `private static Path requiredTarget(Task job)` | Queue identity is the required destination supplied by the task. |
| 322 | 13 | `void awaitIdle()` | Blocks until nothing is waiting and nothing is being written. |
| 337 | 3 | `synchronized void hold()` | For checks: while held the writer starts no new job; one already writing finishes. |
| 342 | 4 | `synchronized void release()` | For checks: lets a held writer go on. |
| 353 | 5 | `synchronized Task lastWaitingFor(Path target)` | For checks: the newest task still waiting for {@code target}, or null - the job a public autosave or Save just submitted, read while the writer is held (SVS1: the queue is in order, so the newest is the last one asked... |
| 360 | 3 | `synchronized int writes()` | For checks: how many jobs have been written since the JVM started. |
| 365 | 3 | `synchronized int mostAtOnce()` | For checks: the most jobs ever being written at the same moment; it must stay 1. |
| 370 | 7 | `private void startWorker()` | Starts the writer if none is running. |
| 378 | 4 | `private static void report(Consumer<GameFiles.Result> done, GameFiles.Result result)` |  |
| 383 | 51 | `private void run()` |  |

