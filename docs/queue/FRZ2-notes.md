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
   - It holds at most `CONSOLE_ROOM` bytes (1,000,000, half the log's cap)
     while nothing reads. Past that a write is dropped, not waited for.
   - The file says so once, under the first line the console lost
     (`TeeStream.DROPPING`). When room comes back, the console is told
     once, where the gap is, how many writes it lost (`Console.DROPPED`).
     Later gaps are not said, or a slow reader would be sent a notice
     between every few lines.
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

## The suite's budget

No new harness, and nothing replaced.
- RobustnessCheck gains one section on fakes: 5,500 lines printed to a
  file and two daemon threads.
- SoundCheck gains six lines on three bare benches, each a Sound with a
  fake speaker and no window. Their waits end when the sound thread
  drains, so they cost milliseconds.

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

## For the manual

Not this batch's. If a player asks why a click is not heard after a
pause on a laptop: some laptops' speakers power down after a few seconds
of quiet and take about a second to wake, so a sound that short can be
over before they are on. Music playing keeps them awake.
