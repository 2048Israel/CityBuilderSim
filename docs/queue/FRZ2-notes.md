# FRZ2 - the sound row: notes

Brief: `docs/queue/FRZ2.md` (row 8 of Jerus's 12) and the orchestrator's
mail of 2026-12-11 23:45. Builder: Claude (Opus), SND1's session, in the
`cl-SND1` worktree, on `batch/FRZ2` from main b90cd1f79, with main merged
after FRZ1 shipped (0.9.318).

## What changed

1. **The console can never stall the game** (`GameLog`).
   - `TeeStream` still writes the file on the caller's thread, so a crash
     keeps its tail. It hands the console's copy to a new `GameLog.Console`
     and returns.
   - The Console prints on a daemon thread of its own (`cbs-console-out`,
     `cbs-console-err`). It flushes whenever it has printed all it holds.
   - It takes whole lines only. A part of a line waits for the rest,
     however the PrintStream cuts its writes (REV-FRZ2).
   - It holds at most `CONSOLE_ROOM` (1,000,000, half the log's cap) while
     nothing reads, the part being written included. Each line costs its
     bytes plus `CONSOLE_LINE_COST`. Past that a line is dropped whole, not
     waited for.
   - The file says so once, on a line of its own at that stream's first
     line end after the write that lost it (`TeeStream.DROPPING`, "near
     here"). The file takes each write first, whole, inside the Sink's
     lock, and only then is the console offered it (REV-FRZ2-r2). When room comes back, the console
     is told once, on a line of its own where the gap is, how many lines
     it lost (`Console.DROPPED`). Later gaps are not said, or a slow reader
     would be sent a notice between every few lines.
   - At exit a shutdown hook waits up to `CONSOLE_EXIT_WAIT_MS` (1 s) for
     each console to print what it holds. A stuck console is waited for
     that long and no more.
2. **The menu's click, on his laptop.** See "What was found" below. The
   click is unchanged. One mend came of it: an audible window loads every
   effect as it opens (`Sound.prepare`), so the first click no longer reads
   the media natives and the file at the first press.
3. **SND1-M's two faults** (`ui/Sound`; the tracks wait on Jerus).
   - The sound thread's queue is unbounded. `effect()` drops an effect when
     `QUEUE_MOST` effects already wait. The count is taken before the task
     goes in and given back as it begins.
   - The music's own tasks go in through `run()` and are never dropped
     while the thread runs: `music()`, the next track, `levels()`' gain,
     and `close()`. Once the thread is shut down, a task is refused (the
     default AbortPolicy), caught, and dropped.
   - Each play is counted (`Sound.plays`). A play's end or failure moves the
     music on only while that play is the last asked for. This is the
     failure's old `playing == t` guard, made a play's rather than a
     track's: with one track, or the same track dealt again, a track's
     identity cannot tell two plays apart.
   - `NewGameCheck.WINDOWS` names `Sound.plays` with the window's sound.

`docs/notes/audio.md` says what the faults were and how they were mended,
and has a section "On his laptop (FRZ2)". The model is untouched, and no
field is saved. The batch is versioned.

## What was found (item 2)

All on scratch: `APPDATA` and `user.home` on
`%LOCALAPPDATA%\Temp\frz2-scratch`, never a slot, never his saves. The
probe, the WASAPI loopback recorder and the power-state watcher are
scratch scripts, not in the tree.

- **Every menu press clicks.**
  - A probe started the real game from `target/classes`, as NetBeans
    runs it. It pressed buttons through the window's own event chain:
    `Event.fireEvent` with a primary MOUSE_PRESSED, then `fire()`. Scene
    filters run first on that path.
  - The presses: the launch note's OK; Credits, Back, Settings and Back,
    ten seconds apart; then Credits/Back eight times, 0.4 s apart.
  - A loopback recorder of Windows' mix heard 13 clicks for the 13
    presses, each at -22.8 dBFS. That is the click's 0.30 peak at the
    default volumes' gain of 0.31.
- **How late, press to Windows' mix:**

  | run | first click (OK) | the other 12, mean |
  |---|---:|---:|
  | before `Sound.prepare` | 565 ms | 273 ms |
  | with it | 469 ms | 265 ms |

  - An earlier run, with the laptop busy (a compile took 382 s), had the
    first click 6.6 s after its press. Reading the natives and the clip at
    the first press is what `prepare` moves to the window's opening.
  - The steady ~265 ms is JavaFX's AudioClip on Windows. A player hears a
    late click, not a missing one. Changing the effects' player is not
    this batch's.
- **`prepare` opens no audio stream.** With no recorder running, the
  Realtek codec stayed in D3 through a whole start of the game.
- **The speakers sleep.** The default output is "Speakers (Realtek(R)
  Audio)", with "Cirrus Logic Awesome Speaker Amps". Their power states
  were read through `CM_Get_DevNode_Registry_Property`
  (DEVICE_POWER_DATA), every 2 ms.
  - The Realtek driver's `PowerSettings` hold `ConservationIdleTime` and
    `PerformanceIdleTime` at 5 s, `IdlePowerState` 3: D3 after 5 s of
    silence.
  - The codec woke 60 to 144 ms after any stream started, even digital
    silence.
  - The amplifiers woke only for a loud enough sound. The click, played at
    -12.8 dBFS with nothing else running, woke them 1,344 ms after it
    began, and they slept again at 3,847 ms.
  - Two seconds each of digital silence, a 1 kHz tone at -60 dBFS, and
    +-1 LSB noise never woke them.
  - In the game run they stayed in D2 through all 13 clicks, the burst of
    eight included.
  - **Windows was muted at 0% throughout** (read through
    IAudioEndpointVolume), his setting at 1 a.m., and FRZ2 did not change
    it. So these traces show what powers up, not what is heard. Nobody
    listened, and the microphone was not used.
- **So:** the click's energy is gone within about 15 ms (a 6 ms decay),
  and amplifiers that take 1.3 s to wake miss it. So would they miss any
  sound shorter than that after a few seconds of quiet. A longer or
  louder click cannot outlast that wake, so the click is unchanged.
  - This fits "no sounds in menu": presses there come seconds apart.
  - It fits "sounds died after a few clicks": a burst keeps the device
    awake, and a pause lets it sleep. So does the freeze FRZ1 mended,
    which silenced everything.
  - Music playing at its volume would keep the amplifiers awake, once his
    tracks are in. A keep-awake signal the game could play would have to
    be loud enough for these amplifiers (-60 dBFS is not). That is a
    design question, not a mend, and it is his.

## The exe

- **Built** with `Build EXE.bat` from FRZ2's jar (it carries `prepare`,
  `effectsWaiting` and `plays`). Version 0.9.318, as the tree reads until
  the gate sets it. The image is 613,247,104 bytes and the zip
  533,976,982. FRZ2 adds no file and no module to either, only classes in
  the jar.
  - The first try stopped while `get-earth` was downloading the 282 MB
    Earth at about 70 KB/s, when C: ran out of space (78 MB free, 01:57).
    The orchestrator was told.
  - The second used hard links to the main checkout's `data/earth-2.bin`
    and `world-1.bin`. The image, the zip, `build/` and the links were
    deleted after the run.
- **Run on scratch**: `APPDATA` and `user.home` on a temp folder, with
  `JAVA_TOOL_OPTIONS=-Duser.home=... -Dcbs.sound=check`. The log said
  "Saves: ...\Temp\frz2-scratch\exe-run\appdata\CityBuilderSim" and
  "Sound: the speaker is ready: /audio/effects/click.wav played at a gain
  of 0.3136".
  - The loopback recorder had the click in Windows' mix 12,976 ms after
    launch, 24 ms long at -22.9 dBFS. That is the NetBeans run's level.
  - The window was closed through the child's CloseMainWindow, exit 0.
  - Jerus's `%APPDATA%\CityBuilderSim`, fingerprinted before and after,
    was unchanged.
- **Found**: on its first run the exe unpacks the media natives
  (`gstreamer-lite.dll`, `glib-lite.dll`, `jfxmedia.dll`,
  `fxplugins.dll`, 1.8 MB) into `~\.openjfx\cache\21+31`. On a player's
  fresh install the first sound waits for that too. `Sound.prepare` now
  pays for it as the window opens, on the sound thread, not at a press.

## Checks

- `RobustnessCheck`: its new section "the console never stops the game
  (FRZ2)", 11 assertions, on fakes.
  - A console whose write never returns sits behind a 1,000-byte room.
    The game's thread prints 5,000 lines and goes on. The stuck write is on
    the console's own daemon thread, which holds no more than its room.
    The file has every line, and says once that the console lost some.
  - Then a console that reads again gets what it held, in order. It is
    told once, where the gap is, how many writes it lost there (the count
    asserted). Then come the lines after the gap, and nothing else.
  - The only wait is a guard against a hang: it either finished or is
    stuck. No time is compared with a dial.
  - Red before: `Console.offer` made to wait for room, as the console half
    used to. Seven of the 11 failed: the thread "goes on", the file's
    lines and its notice, and the read-again four.
- `SoundCheck`:
  - Section 4: a failed track's end, told late, does not cut the next
    short, and the next's own end moves the music on.
  - Section 7, behind a queue full of effects: the volume, the next track
    and the close still reach the speaker, and the 16-plus-one effects
    rule holds. A second close is not a second close on the speaker. The
    music asked to start while the queue is full starts once the speaker
    is free. As the window opens every effect is loaded on the sound
    thread and none played. A file that cannot load is said once, and
    stays silent at its press.
  - Red before, both faults back at once (the bounded queue; the end's
    guard taken out): the three FRZ2 lines failed. Red before for
    `prepare` (made to do nothing): its line failed.
- `NewGameCheck`: `Sound.plays` among the window's.
- The mutations went through `batch-check.sh --here`; each file was put
  back from git and recompiled.

## The stranger's review (REV-FRZ2, Codex, on 90f0e0a9d)

Two P1s and two P2s, all four mended in one pass. Each was red before its
mend, by mutation, in one run, with every red under its own label.

1. **P1, empty writes grew the console's queue.** A zero-length write
   queued an entry and added nothing to `held`. Now the console takes
   whole lines only, so an empty write queues nothing. Each line costs
   its bytes plus `CONSOLE_LINE_COST` (64, the queue's node and the
   array's header), so the room bounds memory, not just bytes.
   - The new fixture sends a console that never reads 100,000 empty
     writes, 100,000 one-byte writes with no line's end, then 100,000
     line ends. It ends with 12 lines queued, of at most 15.
   - Under the reviewed `offer`, 100,999 were queued.
2. **P1, byte chunks rather than lines.** A line now goes to the console
   whole or not at all, and a part waits for the rest.
   - A line longer than the room is dropped whole as it outgrows the
     room. The exit's hook queues any part still unended (`finish`).
   - `offer` returns where the first line it dropped ends. TeeStream
     still writes the file whole and cuts it there once, so its notice
     (`DROPPING`) is a line of its own, straight below the line lost
     (until REV-FRZ2-r2's item 3, below). The
     console's notice is a line of its own, and counts lines, not writes.
   - The new fixture's console reads only after the room has run out. It
     is sent 10 rows, a 600-line println (which the PrintStream hands on
     in writes of 8,192 bytes, the first ending inside a line), a
     20,000-byte line, a 2,500-byte line and 190 more rows. The console
     printed 306 of the 600 lines, in order and whole, past that cut.
     Nothing else came through in part, and the notice's count was
     exact. The file has every line whole, plus its notice, once.
   - Under the reviewed `offer`, an 8,192-character fragment reached the
     console, and the file's notice split a line.
3. **P2, a slider's moves queued a gain task each.** `levels()` now leaves
   at most one gain task waiting (`gainWaiting`), and it sets the gain as
   it is when it begins. Start, next track and close still go through
   `run()`, as before.
   - SoundCheck 7 drags the Music slider 56 steps while the speaker is
     busy: one gain task, set where it stopped. Without the mend there
     were 56.
4. **P2, the failed-load fixture did not fail a load.** The bond's file is
   now in the build, but the bench's speaker throws for it in `prepare`.
   `SoundBench.Ear.refused` records every ask it threw at, and the
   check's output is kept and counted (`printed`).
   - The file is tried once, by `prepare`, and said once. It stays silent
     at two presses, with no second try.
   - With `prepare` made to do nothing, the one try was the press's.

## The second stranger (REV-FRZ2-r2, Codex, on 90f0e0a9d..2a537db6c)

Two P1s and two P2s, all four mended in 650c6d500. Each new assertion was
red under one mutation run of the four, and green after.

1. **P1, one long write with no line end was copied whole.** `offer`
   copied a segment before it looked at the room, and `reset()` kept the
   buffer. It now measures first: a part that would take `held`, the part
   so far and itself past the room is not copied, and its line is dropped
   whole at its end. Each line starts a fresh buffer, so no long line's
   buffer is kept. `held()` counts the part being written.
   - The fixture offers one 10,000,000-byte write with no line end to a
     console with room for 1,000. The thread's allocation for it, by
     `ThreadMXBean`: 72 bytes. Under the reviewed `offer`: 10,000,016.
   - Then 900 bytes of the next line: `held()` says 900. It said 0.
2. **P1, the notice in three writes, each taking the lock.** The whole of
   `TeeStream.write` now runs inside the Sink's lock, the one the other
   stream's TeeStream shares. The notice goes in at a line end this
   stream has just written, in the same hold, so it starts and ends a
   line in the file whatever the other stream does.
   - The fixture's out stream loses a line. Just before its notice goes
     in (`beforeDropping`, a hook null in the game), the err stream writes
     part of a line on another thread. That thread waits on the lock, and
     the file reads: the lost line, the notice, the part. With the lock
     taken off, the part sat in front of the notice on one line.
3. **P2, the file after the console.** The file now takes each write
   first and whole, and a `RuntimeException` from the console is caught,
   so it cannot cost the log its bytes. The notice can no longer go
   straight below the line lost, which the file has by then. It goes in
   at the stream's first line end after that write: after the write when
   it ends a line, else inside the next write, at its first line end.
   `DROPPING` now says "near here". The REV-FRZ2 cut fixture covers the
   second path: the 600-line println's lost line is in a write that ends
   inside a line.
4. **P2, the exit's tail before the unsaid gap.** `endLine` and `finish`
   now share one admission (`admit`), which puts the gap's notice first
   when it is still unsaid. At the exit with no tail, the gap is said
   alone if it fits.
   - The fixture: a console fills its room with 30 rows while it is held,
     reads again, then gets a part with no line end and `finish`. It
     prints the rows it kept, the notice with the 17 it lost, then the
     part. Under the reviewed `finish`, the part came with no notice.

## The suite's budget

No new harness, and nothing replaced.
- RobustnessCheck gains one section on fakes: eight consoles, daemon
  threads and no window.
  - 5,500 lines, then REV-FRZ2's 300,000 tiny writes, then its 803-line
    overflow.
  - Then REV-FRZ2-r2's three: one 10 MB write, two streams on one file,
    and 30 rows and a tail. They cost milliseconds.
- SoundCheck gains nine lines on bare benches, each a Sound with a fake
  speaker and no window. Their waits end when the sound thread drains,
  so they cost milliseconds.

The box timed them:

| harness | FRZ2's pick | SND1's full gate (main) |
|---|---:|---:|
| RobustnessCheck | 6.0 s | 7.7 s |
| SoundCheck | 8.4 s | 7.0 s |
| NewGameCheck | 34.3 s | 36.4 s (the box's last gate) |

The pick held SoundCheck's start at 95% CPU. RobustnessCheck's own time
ran from 2.8 to 8.2 s across the day's gates. The differences are the
box's load, not the new lines.

## Checks run

- `./batch-check.sh --pick` (02:16): exit 0. The compile, the maps,
  Stale (0 firm findings) and the tree, then 14 harnesses on the gate box,
  back in 305 s.
  - Green: MapHooksCheck, SaveFileCheck, NewGameCheck, ReadPathCheck,
    EarthFoundingCheck, PublicLicenceCheck, LicenceFeesCheck,
    SoundCheck, HistoricalLicenceCheck, CreditCheck, RobustnessCheck,
    TimingCheck and SupplierCreditCheck.
  - Skipped: KeptTimingCheck, as soft timing (it runs with `--timing`).
- The pick asks for a stranger's review for the threading (GameLog's
  thread and locks, Sound's executor and counter).
- After REV-FRZ2's mends, `./batch-check.sh --pick` again: exit 0.
  - The box was busy with the nightly, so the 14 harnesses ran on the
    laptop, one at a time: the same 13 green, with KeptTimingCheck
    skipped as soft timing.
  - RobustnessCheck took 14.2 s and SoundCheck 22.0 s. That is 2.4 and
    2.6 times their box times, and the pick's other harnesses ran 2.5 to
    3 times theirs.
  - Stale had 0 firm findings.
- The mutations for the four review items ran through
  `batch-check.sh --here RobustnessCheck SoundCheck`. Eleven labels went
  red (8 in RobustnessCheck, 3 in SoundCheck), each under its item. The files were put back from the commit.
- REV-FRZ2-r2's mends (650c6d500): `batch-check.sh RobustnessCheck` on
  the box, green. Then one mutation of GameLog with the four items
  reverted: four labels red (10,000,016 bytes taken; `held()` 0; the
  part in front of the notice; the tail with no gap). GameLog was put
  back from the commit.
- Then `./batch-check.sh --pick`: exit 0. The box was dry-running TOUR1,
  so the 14 harnesses ran on the laptop, one at a time: the same 13
  green, KeptTimingCheck skipped as soft timing. RobustnessCheck took
  13.3 s, SoundCheck 21.1 s. Stale had 0 firm findings.

## For the manual

Not this batch's. If a player asks why a click is not heard after a
pause on a laptop: some laptops' speakers power down after a few seconds
of quiet and take about a second to wake, so a sound that short can be
over before they are on. Music playing keeps them awake.
