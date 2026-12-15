# SaveWriter.java - 402 lines · 26 methods · 4 constants · model

`ham/citybuildersim/SaveWriter.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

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
> ONE WRITER, ONE FILE AT A TIME. A job for a file that already has one
> waiting replaces it - the newer city is the one worth keeping, and two
> writes to one file never run beside each other. The thread is started when
> there is something to write and ends when there is not; it is not a daemon,
> so a JVM that ends by itself waits for a write in flight (System.exit does
> not, which is why Game.saveForQuit() waits for it).

**Uses:** [GameFiles](GameFiles.md) (23), [SaveInputs](SaveInputs.md) (10), [HistorySave](HistorySave.md) (7), [DataSave](DataSave.md) (5), [SavedGenerations](SavedGenerations.md) (5), [PendingHistories](PendingHistories.md) (5), [SavedTimeline](SavedTimeline.md) (3), [SavedHistory](SavedHistory.md) (3), [SavePaths](SavePaths.md) (2), [OptionalReads](OptionalReads.md) (1)

**Used by (13):** [Game](Game.md), [HistoryInstallFailureFixture](HistoryInstallFailureFixture.md), [KeptPaperFixture](KeptPaperFixture.md), [LicenceFeesCheck](LicenceFeesCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [Recording](Recording.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveInputsCheck](SaveInputsCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [UiProbe](UiProbe.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 38 | `SaveWriter.CLOCK_MS` | `25` | The most the month that autosaves may hold the clock, in milliseconds: the fill of the save and the snapshot of the history. |
| 41 | `SaveWriter.FLOOR_SECONDS` | `30` | The least real time, in seconds, between two autosaves (Jerus, 2026-10-22: "At most every 30 s"); a month due inside it waits for the next due month past it. |
| 74 | `SaveWriter.Job.stagesForChecks` | `new ThreadLocal<>()` | The public synchronous Save constructs its own Job; capture its calling thread's scoped fixture once. |
| 245 | `SaveWriter.SHARED` | `new SaveWriter()` | The one writer every city in the JVM shares: what shared() hands out. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 64 | `private final GameFiles files` |  |
| 65 | `private final int slot` |  |
| 66 | `private final DataSave data` |  |
| 67 | `private final HistorySave history` |  |
| 68 | `private final HistorySave.Later laterHistory` |  |
| 69 | `private final byte[] map` |  |
| 70 | `private final String pairToken` |  |
| 71 | `private final SavedTimeline.Ticket ticket` |  |
| 72 | `private HistorySave preparedHistory` |  |
| 75 | `transient Consumer<String> stageForChecks` |  |
| 76 | `private final SaveInputs.Context inputContext` |  |
| 232 | `final Task job` |  |
| 233 | `final Consumer<GameFiles.Result> done` |  |
| 234 | `final Path target` |  |
| 235 | `final SaveInputs.Context inputContext` |  |
| 256 | `private final Map<Path, Waiting> waiting` | Waiting jobs by file, in the order they were first asked for; a newer job for a file replaces the older in its place. |
| 259 | `private Thread worker` | The thread writing, or null when none is running. |
| 262 | `private int beingWritten` | How many jobs are out of the map and being written right now: 1 while the writer writes, never more. |
| 264 | `private boolean held` |  |
| 265 | `private int writes` |  |
| 266 | `private int mostAtOnce` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 35 | 368 | **type** `public final class SaveWriter` | The one thread saves are written on, for the whole JVM: it takes a finished snapshot of a city and turns it into the save, the map and the history files, one file at a time, off the game's clock. |
| 48 | 8 | **type** `public interface Task` | Anything the one writer writes (TR1, 2026-10-31): the autosave's Job, and a recording's month or history (Recording). |
| 51 | 1 | `Path target()` _(in SaveWriter.Task)_ | The file this task is for: tasks with the same target replace one another while they wait. |
| 54 | 1 | `GameFiles.Result write()` _(in SaveWriter.Task)_ | Writes it, on the writer's thread; the outcome is returned, not thrown. |
| 62 | 167 | **type** `public static final class Job implements Task` | One city to put on disk: the three things a save is, already taken off the live model on the FX thread. |
| 79 | 10 | `public Job(GameFiles files, int slot, DataSave data, HistorySave history, byte[] map)` _(in SaveWriter.Job)_ | Copies both DTOs before stamping; {@code map} is the city map's sidecar bytes, or null when the city has none. |
| 94 | 10 | `public Job(GameFiles files, int slot, DataSave data, HistorySave.Later history, byte[] map)` _(in SaveWriter.Job)_ | An autosave's job (GT1): its own history snapshot is still owed, copied by the first of this job's write() and the history's next change to ask for it - see HistorySave.snapshotLater(). |
| 106 | 1 | `DataSave data()` _(in SaveWriter.Job)_ | For SaveSlotCheck: the save this job writes. |
| 107 | 1 | `SavedTimeline.Ticket ticket()` _(in SaveWriter.Job)_ |  |
| 110 | 8 | `synchronized HistorySave history()` _(in SaveWriter.Job)_ | For SaveSlotCheck: the history this job writes (copied now, on the calling thread, if the writer has not yet). |
| 120 | 1 | `byte[] map()` _(in SaveWriter.Job)_ | For SaveSlotCheck: the map's bytes, or null when the city has none. |
| 124 | 3 | `public Path target()` _(in SaveWriter.Job)_ | The file this job is for: the save's; two jobs with the same target never run beside each other. |
| 128 | 1 | **type** `private record OutputPaths(Path city, Path history, Path map)` _(in SaveWriter.Job)_ |  |
| 131 | 6 | `private OutputPaths requiredOutputs() throws java.io.IOException` _(in SaveWriter.Job)_ | These paths name the required current outputs, rather than optional graph candidates. |
| 144 | 3 | `public GameFiles.Result write()` _(in SaveWriter.Job)_ | Writes all three files and returns the save's outcome with the history's beside it (UP6, LB3-S): a history that could not be written is printed and carried in the result's historyError, so a new save beside an old his... |
| 148 | 78 | `private GameFiles.Result writeObserved()` _(in SaveWriter.Job)_ |  |
| 227 | 1 | `private void stage(String name)` _(in SaveWriter.Job)_ |  |
| 231 | 12 | **type** `private static final class Waiting` | A task waiting its turn, and who to tell when it has been written. |
| 237 | 5 | `Waiting(Task job, Consumer<GameFiles.Result> done, Path target)` _(in SaveWriter.Waiting)_ |  |
| 248 | 3 | `static SaveWriter shared()` | The writer every save in this JVM goes through. |
| 268 | 1 | `SaveWriter()` |  |
| 276 | 17 | `void submit(Task job, Consumer<GameFiles.Result> done)` | Hands a job to the writer and returns at once. |
| 295 | 3 | `private static Path requiredTarget(Task job)` | Queue identity is the required destination supplied by the task. |
| 300 | 13 | `void awaitIdle()` | Blocks until nothing is waiting and nothing is being written. |
| 315 | 3 | `synchronized void hold()` | For checks: while held the writer starts no new job; one already writing finishes. |
| 320 | 4 | `synchronized void release()` | For checks: lets a held writer go on. |
| 326 | 3 | `synchronized int writes()` | For checks: how many jobs have been written since the JVM started. |
| 331 | 3 | `synchronized int mostAtOnce()` | For checks: the most jobs ever being written at the same moment; it must stay 1. |
| 336 | 7 | `private void startWorker()` | Starts the writer if none is running. |
| 344 | 4 | `private static void report(Consumer<GameFiles.Result> done, GameFiles.Result result)` |  |
| 349 | 53 | `private void run()` |  |

