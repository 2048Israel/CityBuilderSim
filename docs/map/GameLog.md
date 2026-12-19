# GameLog.java - 640 lines · 32 methods · 11 constants · model

`ham/citybuildersim/GameLog.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Everything the game prints, written somewhere a player can find it.
> 
> WHY
> 
> This codebase talks. It prints monthly reports, "Buildings loaded from...",
> "Autosave failed", the construction-format warning, the reason a load was
> refused. All of it goes to System.out - and in a packaged build there is no
> console attached, so every one of those lines is written to nowhere.
> 
> That is the difference between a bug report and a shrug. A player says "it
> broke"; without this there is nothing to read, and the most useful thing the
> game already knew about its own failure was thrown away at the moment it
> happened.
> 
> HOW
> 
> System.out and System.err are replaced with streams that write to BOTH the
> original destination and a file. Nothing else in the game changes - every
> existing println is now a log line, which is the point: a logging system that
> needs a thousand call sites edited does not get adopted.
> 
> TWO FILES
> 
> On start, the previous log is moved aside rather than appended to. So there
> are always exactly two: the run happening now, and the one before it. That
> second file is the important one - the usual sequence is that something goes
> wrong, the player restarts, and only then thinks to ask for the log.
> 
> PAST THE CAP, FAILURES STILL GET THROUGH (0.7.50)
> 
> Jerus's 0.7.49 game froze after its log had reached the cap, throwing on
> every frame, and the file showed none of it: the trigger and the freeze
> were both past the end. Ordinary output still stops at the cap; a failure
> - the crash handler's, or any other failure() - is still written, each one
> once by its first lines, until FAILURE_BYTES more have gone in.
> 
> THE CONSOLE NEVER STOPS THE GAME (FRZ2)
> 
> 0.9.317 froze twice run from NetBeans, its JavaFX thread waiting in
> println on an Output window that had stopped reading. The file is still
> written on the caller's thread, so a crash keeps its tail; the console is
> printed on a thread of its own (Console), which drops the lines it cannot
> hold, each whole, and says so, and never makes the game wait.
> 
> NEVER THROWS
> 
> If the log cannot be opened - read-only folder, disk full, no permission -
> the game keeps its ordinary streams and carries on. A game that refuses to
> start because it could not open its own log file would be a worse bug than
> any it was meant to help diagnose.

**Uses:** [GameFiles](GameFiles.md) (1), [GameVersion](GameVersion.md) (1)

**Used by (14):** [AutoBuilder](AutoBuilder.md), [CentralDials](CentralDials.md), [CityBuilderSim](CityBuilderSim.md), [DebtManager](DebtManager.md), [DemoEndScreen](DemoEndScreen.md), [EconomyManager](EconomyManager.md), [Game](Game.md), [GamePrefs](GamePrefs.md), [RankingsScreen](RankingsScreen.md), [RobustnessCheck](RobustnessCheck.md), [SaveSafetyCheck](SaveSafetyCheck.md), [SavedCities](SavedCities.md), [TimeChart](TimeChart.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 73 | `GameLog.LOG_FILE` | `"log.txt"` |  |
| 74 | `GameLog.PREVIOUS_LOG_FILE` | `"log-previous.txt"` |  |
| 87 | `GameLog.MAX_BYTES` | `2_000_000` | The cap on ordinary output: once either stream has written more than this to the file, the file says so and from then takes failures alone, FAILURE_BYTES more of them (0.7.50; until then, nothing more). |
| 93 | `GameLog.FAILURE_BYTES` | `200_000` | How much more the file takes past the cap, in failures alone (0.7.50): a tenth of the cap. |
| 100 | `GameLog.FIRST_LINES` | `4` | How many of a failure's lines make it the same failure as one already written past the cap: what it says (without the time), the exception and its message, and the first two frames. |
| 107 | `GameLog.CONSOLE_ROOM` | `MAX_BYTES / 2` | What a console half holds, in bytes, while nothing reads it (FRZ2): past this a line for the console is dropped rather than waited for, and the file, which has every line, says so once; half the log's cap. |
| 114 | `GameLog.CONSOLE_LINE_COST` | `64` | What each line a console half holds costs its room besides its bytes, the queue's node and the array's header (REV-FRZ2): so a console stuck behind empty lines holds no more memory than its room says. |
| 121 | `GameLog.CONSOLE_EXIT_WAIT_MS` | `1_000` | How long the game's exit waits for each console to print what it still holds (FRZ2): a console that reads takes far less, and one that does not is given this and no more. |
| 123 | `GameLog.STAMP` | `DateTimeFormatter.ofPattern("HH:mm:ss")` |  |
| 369 | `GameLog.TeeStream.DROPPING` | `"...the console stopped reading near here, so lines from about here on," + " ...` | Said once in the file, on a line of its own at this stream's first line end after the write in which its console first lost a line (FRZ2): the file takes each write before the console is offered it (REV-FRZ2-r2), so t... |
| 483 | `GameLog.Console.DROPPED` | `"...the console was not reading, so this many lines for it were dropped here"...` | Said once on the console, on a line of its own where its first gap is, before the count. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 126 | `private static PrintStream originalOut` |  |
| 127 | `private static PrintStream originalErr` |  |
| 128 | `private static Path logPath` |  |
| 129 | `private static boolean started` |  |
| 132 | `private static volatile Sink sink` | The file both streams write to, and what it takes past the cap; null until start(). |
| 275 | `private OutputStream file` |  |
| 276 | `private final long failureRoom` |  |
| 277 | `private boolean capped` |  |
| 278 | `private long failureBytes` |  |
| 279 | `private final Set<String> seen` |  |
| 372 | `private final Console console` |  |
| 373 | `private final Sink file` |  |
| 374 | `private final long cap` |  |
| 375 | `private long written` |  |
| 377 | `private boolean droppingSeen` | Whether the console has lost a line yet; guarded by the file's Sink. |
| 379 | `private boolean droppingDue` | Whether the notice waits for this stream's next line end; guarded by the file's Sink. |
| 381 | `Runnable beforeDropping` | RobustnessCheck's (REV-FRZ2-r2): run just before the notice goes in, inside the Sink's lock; null in the game. |
| 486 | `private final OutputStream out` |  |
| 487 | `private final long room` |  |
| 488 | `private final LinkedBlockingQueue<byte[]> queue` |  |
| 489 | `private final Thread thread` |  |
| 492 | `private long held` | The room taken by lines queued and not yet printed, each its bytes and CONSOLE_LINE_COST; guarded by this. |
| 494 | `private ByteArrayOutputStream line` | The line being written, until its end, never more than what is left of the room; a fresh one each line; guarded by this. |
| 496 | `private boolean tooLong` | Whether the line being written outgrew the room, so it is dropped whole at its end; guarded by this. |
| 498 | `private long lost` | Lines dropped in the first gap, until it is said; guarded by this. |
| 500 | `private boolean lossSaid` | Whether the first gap has been said; guarded by this. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 71 | 570 | **type** `public final class GameLog` | Everything the game prints, written somewhere a player can find it. |
| 134 | 1 | `private GameLog()` |  |
| 137 | 3 | `public static Path file()` | Where the log is, or null if logging never started. |
| 141 | 3 | `public static boolean isRunning()` |  |
| 148 | 56 | `public static synchronized void start(GameFiles files)` | Begins logging into the save folder. |
| 206 | 3 | `public static void note(String message)` | A line that is worth finding later, stamped with the time. |
| 214 | 6 | `public static void failure(String context, Throwable cause)` | A failure, with its stack trace, in one place in the file - and past the cap (0.7.50), still in the file, once for its first lines. |
| 222 | 20 | `static String entry(String time, String context, Throwable cause)` | The lines failure() writes, as one string: the same lines, in the same order, it always printed one by one. |
| 248 | 9 | `static String firstLines(String context, Throwable cause)` | What makes two failures the same one past the cap: FIRST_LINES of it - what it says without the time, the exception and its message, and the first frames. |
| 258 | 9 | `private static void rotate(Path current, Path previous)` |  |
| 273 | 79 | **type** `static final class Sink` | The log file, shared by the two streams (0.7.50): everything until the cap, then failures alone - each once by its first lines, until `failureRoom` more bytes have gone in, when it says so and closes. |
| 281 | 4 | `Sink(OutputStream file, long failureRoom)` _(in GameLog.Sink)_ |  |
| 287 | 11 | `synchronized boolean write(byte[] b, int off, int len)` _(in GameLog.Sink)_ | Ordinary output: written until the cap, and false once nothing ordinary is. |
| 300 | 15 | `synchronized void reachCap(long cap)` _(in GameLog.Sink)_ | The cap reached: said once in the file, which takes failures alone from here. |
| 316 | 3 | `synchronized boolean capped()` _(in GameLog.Sink)_ |  |
| 324 | 21 | `synchronized boolean failure(String firstLines, String entry)` _(in GameLog.Sink)_ | A failure past the cap: written whole unless one with the same first lines already was, while there is room. |
| 346 | 5 | `synchronized void flush()` _(in GameLog.Sink)_ |  |
| 361 | 89 | **type** `static final class TeeStream extends OutputStream` | Writes to two places at once: the file on the caller's thread, so a crash keeps its tail, and the console through its own thread (FRZ2). |
| 383 | 5 | `TeeStream(Console console, Sink file, long cap)` _(in GameLog.TeeStream)_ |  |
| 389 | 3 | `public void write(int b)` _(in GameLog.TeeStream)_ |  |
| 397 | 33 | `public void write(byte[] b, int off, int len)` _(in GameLog.TeeStream)_ | The write to both: the file first and whole (cut only at a line end to say there, once, that the console lost lines), then the console. |
| 432 | 6 | `private void sayDropping()` _(in GameLog.TeeStream)_ | The notice, at a line end this stream just wrote, inside the Sink's lock, so it starts and ends a line in the file. |
| 439 | 5 | `private void writeToFile(byte[] b, int off, int len)` _(in GameLog.TeeStream)_ |  |
| 446 | 3 | `public void flush()` _(in GameLog.TeeStream)_ | The file's half only: the console's thread flushes its own whenever it has printed all it holds. |
| 480 | 160 | **type** `static final class Console implements Runnable` | The console half of a TeeStream (FRZ2): the lines for the console, printed on a daemon thread of their own, so a console that stops reading can never stop the game. |
| 502 | 6 | `private Console(OutputStream out, String name, long room)` _(in GameLog.Console)_ |  |
| 510 | 5 | `static Console start(OutputStream out, String name, long room)` _(in GameLog.Console)_ | A console half printing to `out` on a daemon thread called `name`, holding at most `room` bytes while nothing reads. |
| 523 | 20 | `synchronized int offer(byte[] b, int off, int len)` _(in GameLog.Console)_ | Takes a write for the console and returns at once, never waiting: each line it ends is queued whole if it fits what is left of the room, else dropped whole, and a part of a line waits for the rest while it fits too. |
| 545 | 9 | `private boolean endLine()` _(in GameLog.Console)_ | The line just ended, queued whole if it fits: false if dropped. |
| 560 | 17 | `private boolean admit(byte[] whole)` _(in GameLog.Console)_ | A line queued whole if it fits what is left of the room, behind the first gap's notice if that is still to say (null: the notice alone, if there is one): false if it does not fit, and is dropped. |
| 583 | 6 | `synchronized void finish()` _(in GameLog.Console)_ | The game's exit, which ends no line: the first gap said if it is still to say, then the line still being written (REV-FRZ2-r2: the gap before the tail, as everywhere else). |
| 591 | 3 | `synchronized long held()` _(in GameLog.Console)_ | The room taken by lines queued for the console and not yet printed, and by the line being written (REV-FRZ2-r2). |
| 596 | 3 | `int queued()` _(in GameLog.Console)_ | Lines queued for the console and not yet taken by its thread: never more than its room over CONSOLE_LINE_COST. |
| 601 | 3 | `Thread thread()` _(in GameLog.Console)_ | The thread printing to the console. |
| 609 | 9 | `synchronized boolean awaitIdle(long ms) throws InterruptedException` _(in GameLog.Console)_ | Waits until the console has printed and flushed all it holds, or `ms` have passed: true if it has. |
| 619 | 20 | `public void run()` _(in GameLog.Console)_ |  |

