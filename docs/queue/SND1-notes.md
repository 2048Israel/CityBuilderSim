# SND1 - the game's first sound: notes

Brief: `docs/queue/SND1.md` (Jerus, 2026-12-11, from the desk chat: "i just
realized the game has no sounds"; "yes queue it, shouldnt be big right? just
a single quick batch?"). Builder: Claude (Opus), headless, started by the
orchestrator.

## Jerus's answer on the music

The brief's one phone mail proposed Scott Buckley's tracks (CC BY 4.0, the
trailer fallback). His answer, relayed from the desk chat: "for soundtrack
dont use any by scott his songs are arent really compatible with
soundtrack". So nothing was downloaded. The batch ships the synthesized
effects and no music. The music player, its volume and its credits all land
ready and empty. The music follows (`## pending`, SND1-M) once a source with
clear, perpetual rights to use it in a game is chosen. Adding a track is
then one file under `audio/music/`, one row in `audio/credits.tsv` and one
line in `docs/notes/audio.md`. The first track's batch also mends the two
latent faults the review found (below, and in `docs/notes/audio.md`).

## What was built

- **`pom.xml`: `javafx-media`** at `${javafx.version}` (21). The jar gains
  its classes and four Windows natives: `jfxmedia.dll`, `gstreamer-lite.dll`,
  `glib-lite.dll` and `fxplugins.dll`, about 1.8 MB, none of them
  Microsoft's. jdeps: the module needs only `java.base` and
  `javafx.graphics`, so `Build EXE.bat`'s MODULES is unchanged.
- **The media module's notices.** `directshow.md`, `glib.md`, `gstreamer.md`
  and `libffi.md` come from the pinned OpenJFX 21+31 source already in
  `~/Tools/CityBuilderSim-sources`; nothing was fetched. They go in
  `tools/credits/openjfx/`, with their SHA-256 in `sources.properties`, the
  enforcer's required list, `Credits.OPENJFX_FILES` and the OpenJFX
  section's lead. GStreamer and GLib are LGPL; the source the licence asks
  for is in the OpenJFX archive the exe already ships.
- **`tools/SoundEffects`** makes the five effects in code: StrictMath sine
  partials under envelopes, plus one burst of noise from a fixed LCG. They
  are written as 16-bit mono 44.1 kHz WAVs to `src/main/resources/audio/effects/`:

  | effect | what it sounds like | length |
  |---|---|---|
  | click | a soft tick | 0.045 s |
  | placed | a low wooden knock | 0.34 s |
  | bond | two mallet notes a fifth apart | 0.65 s |
  | warning | two muted notes falling a third | 0.95 s |
  | milestone | a bell arpeggio up C major | 1.9 s |

  The five files total 343 KB, and each peaks at or below half of full
  scale. Running it again gives the same bytes, which SoundCheck compares
  against the files in the jar.
- **`audio/credits.tsv`**: one row per audio file (file, effect or music,
  title, author, licence, source). It drives the Credits page's new section
  "The sounds", the music list and SoundCheck.
  **`docs/notes/audio.md`** is the human list.
- **`ui/Sound`**, the one class that plays anything:
  - **Effects:** AudioClips, cached by file. **Music:** one MediaPlayer at a
    time, on shuffle: every track once before any repeats, never the same
    one twice running.
  - **Threading:** everything happens on its own daemon thread,
    `cbs-sound`, behind a queue of 16. An effect that finds the queue full
    is dropped, so a press never waits.
  - **Failures:** a missing file, or one the platform cannot play, logs one
    `Sound: ...` line and is not tried again. A track that fails gives way
    to the next; when none is left the music stops, with a line.
  - **Gaps:** each effect has a minimum gap before it plays again: click
    60 ms, placed 300 ms, bond 600 ms, warning 8 s, milestone 3 s.
  - **The month:** an alert newly red stings once. It stings again only
    after `QUIET_MONTHS` (12) months without being red. A new milestone
    chimes, and takes the place of a sting in the same month. A city's first
    month (founded or loaded) only listens.
- **Silent unless a player started it.** Only `CityBuilderSim.main` calls
  `Sound.playersGame()`, the same pattern as Feedback's mark from LN1. Every
  harness, bench and probe window therefore gets a silent Sound: it loads no
  media class, starts no thread and reads nothing. A player's game is also
  silent on Monocle (the gate box) and with `-Dcbs.sound=off`.
  `-Dcbs.sound=check` plays the click with no press and logs whether it
  played. That is how the exe's smoke run proves the natives load.
- **The hooks** are small, each one line:
  - The click is a scene filter on primary presses on a button or a
    hand-cursor node.
  - BuildScreen plays the run placed (any order placed) and the bond or
    bill sold for a run.
  - LandScreen plays the land bought on a loan; BorrowScreen plays Borrow.
  - `refreshToasts` plays the warning for a letter that stops the clock.
  - The frame, as it lays the alert row (`placeFrame`), hands the month's
    news to the sound (`hearTheMonth`). The reds come from the view the row
    was just laid with, so nothing is measured again. Another city forgets
    the last one's news, and the window's stop closes the sound.
- **Settings, "Sound":** a switch (the mute) and three sliders (Volume,
  Music, Effects) in steps of 5. A move is heard at once; letting go saves
  it and plays a click at the new level. While the build has no music, the
  Music row's note says so. Volumes are kept in `GamePrefs` (defaults
  80/40/70, unmuted, kept to 0-100); a prefs file from before SND1 reads
  the defaults.
- **`SoundCheck`** with **`ui/SoundBench`**, a Sound whose speaker only
  records what it is asked. The bench also swaps that Sound into the real
  window, so its hooks can be heard. The check has 11 sections and 137
  assertions; see its header.

## Calls taken (★ = a call Jerus may want to look at)

- ★ **Gain = (volume × part)².** A slider's middle then sounds like the
  middle; a linear gain sounds nearly full until the last quarter.
- ★ **Defaults: volume 80, music 40, effects 70.** The music sits under the
  effects, low as the brief asks.
- ★ **A milestone's chime wins over a sting in the same month**, and a
  city's first month is silent: opening a save with five red alerts plays
  nothing.
- ★ **The click is on press**, for buttons and anything with the hand
  cursor: chips, tiles and rows. Secondary presses and bare words are
  silent.
- ★ **Letters (toasts) sting** with the warning, under the same 8 s gap as
  alerts.
- ★ **The Music slider is shown with no music yet**, with a note saying the
  music comes later. That means no screen change when it arrives.
- The milestone is the People page's own (1,000 / 10,000 / 100,000 / a
  million), not a new rule.
- An overdraft run plays "placed" only: it is not paper sold.

## The exe (memory exe-smoke-run; scratch only)

Both images were built in this worktree with `Build EXE.bat nopause`.
"Before" was built from main's fat jar of 17:04 today (0.9.314),
"after" from this branch's:

| | before | after | change |
|---|---:|---:|---:|
| `dist\CityBuilderSim` folder | 611,643,267 B | 613,207,404 B | +1,564,137 B (+1.49 MiB) |
| the zip players download | 532,451,567 B | 533,938,403 B | +1,486,836 B (+1.42 MiB) |
| the runtime (MODULES) | 108,494,982 B | 108,494,982 B | none |

The smoke run started the after-exe with `APPDATA` and `user.home`
redirected to `target/exe/smoke` and `-Dcbs.sound=check`. Its log:

    Saves: ...\target\exe\smoke\appdata\CityBuilderSim
    Sound: the speaker is ready: /audio/effects/click.wav played at a gain of 0.3136

The click played 3 s after launch. `jfxmedia.dll`, `gstreamer-lite.dll`,
`glib-lite.dll` and `fxplugins.dll` were extracted into the scratch home's
`.openjfx\cache\21+31\amd64`.

The first smoke run was stopped by its own PID, so after the review it was
run again at the mends (ea6d633eb) and closed the way a player closes it.
That image measured 613,188,333 B (folder) and 533,919,403 B (zip). The
exe is a launcher; it starts a child `CityBuilderSim.exe` that owns the
window "Civic Ledger 0.9.314". The run sent that window a normal close
(`CloseMainWindow`, the WM_CLOSE the title bar's X sends). Both processes
exited with code 0. The log holds only its start-up lines, the speaker's
among them, with no exception or error after the close. Jerus's `%APPDATA%\CityBuilderSim` showed 3,823
files before and after, with 0 differences. The images, the linked
`data\` and the scratch were deleted afterwards. No Computer Use was
involved.

## Checks

- `./batch-check.sh --fast`: green (the maps regenerated; Stale 0 firm
  after CLAUDE.md's interface count went from 120 to 122 files).
- SoundCheck: 137 of 137. Its sections:
  - 1: the effects in the jar, and the generator's own bytes.
  - 2: the list, the notes and the Credits page.
  - 3: the prefs on scratch and the gain.
  - 4: failures are silence plus one line.
  - 5: the shuffle, over 25 seeds × 40 rounds.
  - 6: the gaps.
  - 7: off the caller's thread; a busy speaker drops past the queue and
    never blocks a press.
  - 8: the month.
  - 9: silence in a harness, and the check switch.
  - 10: the window's hooks, heard in the real window on BorrowCheck's town:
    - the window starts at the volumes kept with the game (50, music 20,
      effects 60, written to the town's scratch before it opens);
    - a click; a run placed; the funding page's bond giving click, bond,
      placed;
    - plots bought on a bond in the land office giving click, bond;
    - an urgent letter's toast stinging once; Borrow;
    - the month laid by the frame, a first only listened to, and once a
      month;
    - a month landed by the window's own clock at 5x, heard with exactly
      the reds a fresh measure gives, and stinging for the autosave's
      alert turned red within the month before.
  - 11: Settings' rows; a slider written on scratch; the switch.
- CreditsCheck and PackagingCheck: all ok. CreditsCheck's section list
  gains "The sounds", and its version check covers javafx-media too.
- Named for the screens the diff touches, all green on the laptop (the box
  held HL2's gate): FundingPageCheck (262 assertions), BorrowScreenCheck,
  ToastCheck, LaunchNoteCheck and FrameCheck.
- At the mends, `./batch-check.sh` with SoundCheck, CreditsCheck and those
  five: 7 of 7 green, compile, maps and Stale (0 firm) too. It ran on the
  laptop, because ensemble WRS1b took the box.
- The pick is ALL (pom.xml), so a dry run is owed.
- **The ALL dry run** was merged with 0.9.316 (main 5696ffc63) at
  d599664ba. Its box run was `cbs-gate-SND1-O49fdp95`, with a suite of
  2383 s. It had one new red, SND1's own: NewGameCheck 19, "every figure,
  flag and word of the last city's is put back, or is named as the
  window's", 5 off.
  - The five are `ui/Sound`'s window-kept fields: the two gains, the
    music's started and gone, and the last line said.
  - They are the window's, not the city's: the volumes are the game's, and
    the music plays on from city to city. A city's month news is already
    put back by `forget()`.
  - So the red is a bookkeeping gap in the check's list, not a fault in
    the game.
- **Shipped on Jerus's word** (desk chat 22:10: "this once just ship snd1
  it already passed its own no?"), with no second suite run. The gate
  reuses the run above with `--red-ok --red-line "NewGameCheck | "`.
- **The fix follows at once as SND1-F:** three lines naming the five in
  `NewGameCheck.WINDOWS`. They were green on the laptop, and are kept as
  tag `snd1-fix` (23ef65aad). It could not join this branch, because the
  kept run refuses a branch that moved in anything but its notes and ship
  file.

## The review's mends (REV-SND1, on 509804973)

The review found the code sound in its threading, silence, failure
handling, prefs and build. It found one P1, a gap in the check, plus
three more items:

1. **P1: nothing tested the volumes kept at launch, or the clock's
   month.** The bench swapped its Sound in after `start()`, so deleting
   `sound.levels(prefs)` stayed green. The month's label claimed the clock
   but called `hearTheMonth()` directly.
   - Now the town's scratch holds volumes before its window opens, and
     the window's own silent Sound must have their gains. They are
     volumes rather than a mute alone, so the reading proves the values.
   - A month is landed by the window's own clock. While doing that, the
     bench's presses turned out to leave the window's press held: they
     fire `MOUSE_PRESSED` and no release, and that held the clock's
     redraw. The bench now lets go with a pointer move, as the window's
     own `letAllGo()` rule allows.
2. **Section 10 reached no other hook.** It now drives:
   - the land office's bond;
   - a letter's toast;
   - a clock month whose reds must equal the model's freshly measured
     reds, which catches an inverted `isBad()`.
3. **`hearTheMonth` measured the alerts again on the FX thread** in every
   frame that landed a month. It now runs in `placeFrame()`, right after
   `frame.place()` lays the row, and reads the row's `view()`. The month
   is then heard where the row is drawn, whatever drew it (the clock or a
   press). The clock frame's line is back to the base's.
4. **For SND1-M, not this batch:** the queue drops the music's control
   tasks too, and a track's end lacks the failure's `playing == t` guard.
   Both are written into `docs/notes/audio.md` and the ship file's SND1-M
   row.
5. **The smoke run, closed normally:** see "The exe" above.

Each deletion goes red. Every mutation was compiled alone into
`target/classes`, run through `AllChecks -f SoundCheck` and restored from
the commit:

| mutation | SoundCheck |
|---|---|
| `sound.levels(prefs)` deleted from `start()` | red: the window starts at the defaults' gains (0.3136, 0.1024) |
| `hearTheMonth()` deleted from `placeFrame()` | red: 4 lines, the month never heard |
| the letter's WARNING deleted from `refreshToasts` | red: the letter is silent |
| the land's BOND deleted from `LandScreen.buyOnTheLoan` | red: click only |
| `isBad()` inverted in `hearTheMonth` | red: the reds heard are the alerts that are not red |

## Not this batch's

City background sound, the trailer's music and the manual.

## For the manual

- Settings has a **Sound** block: a switch that turns all of the game's
  sound off, and three volumes. **Volume** is everything; **Music** and
  **Effects** are each a share of it. They are kept with the game, not the
  city, like full screen.
- The game makes five sounds:
  - a click on anything you press;
  - a knock when an order is placed;
  - two notes when a bond or bill is sold;
  - a low two-note warning when an alert turns red or a letter stops the
    clock;
  - a chime at 1,000, 10,000, 100,000 and a million people.
- They never repeat in a burst, and the month a city opens is silent.
- There is no music yet; the Music volume is ready for it.
- The Credits page lists every sound under "The sounds".
