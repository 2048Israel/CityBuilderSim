# CAP1 - the demo stops at January 1950: notes

Builder: Claude (Opus 5.5), headless, worktree cl-CAP1, branch batch/CAP1,
cut from origin/main at 9cbb914a4 (FRZ1, 0.9.318). Brief: docs/queue/CAP1.md
and its QUEUE row (Jerus, 2026-12-11).

## The brief against the source

- Every path that plays a month goes through `Game.ourMonth()` (private;
  `toggleNextMonth()` and `simulateMonths()` call it). The window's only way
  is the clock's AnimationTimer (`UserInterface.startClock`, its
  `pace.frame` lambda); `simulateMonths` has no caller a player reaches
  since the play button replaced the skip menu. Replay never simulates.
- There was no build switch of any kind (`LaunchNote.SHOWN` is a compile-time
  constant both builds share), and `docs/steam/demo.md`, which the brief and
  the orchestrator name, did not exist: this batch writes it.
- No game-over or clock-halting screen existed; the clock's "why it stopped"
  line (`pausedBecause`) was the only precedent.
- Nothing to reproduce red on main: the cap is new behaviour. The harness's
  sections are red on main by construction (no `DemoCap`, no closing screen).

## What was built

- `DemoCap` (model, no JavaFX): `CAP_YEAR` 1950, `CAP_MONTH` 601 (January
  1950 by `CityCalendar`), `STEAM_APP` 5571850 and `STORE_ADDRESS`,
  `MARKER_PATH` (`ham/citybuildersim/demo-build`), the switch
  (`isDemoBuild()`, set by `playersGame()` from the jar's marker, which only
  `CityBuilderSim.main` calls; `demoBuild(boolean)` package-private for the
  harness), `stops(month)`, the closing screen's words and its table
  (`fiftyYears(HistorySave)`: people, jobs, output a month, treasury, first
  entry and last), and a `main` that prints `demo` or `full` for the build
  script.
- `Game.ourMonth()` refuses the month when `DemoCap.stops(month)`; the skip
  loop in `simulateMonths` breaks there so it counts no month it did not
  play. With the switch off (the paid build, every harness) both are a false
  boolean read: the paid build's month does not move, so no 80.
- `UserInterface`: the clock's frame stops at the cap (before a month and
  after one), asks for the closing screen after the frame; `setClockRunning`
  at the cap shows the closing screen instead of running; the line under the
  clock says "The demo stops at January 1950" (a loaded city at the cap too),
  its tip the store's line; the play button's tip the same. `showDemoEnd()`
  keeps Continue's way back as Esc does; `backToTheCity()` is Continue's.
  `DemoEndScreen` registered among `GAME_MENUS`.
- `ui/DemoEndScreen`: a game menu in the middle column, every word DemoCap's,
  drawn with Kept nodes; buttons Save this city (the save menu), Open the
  store page, Read the city (default). The store opens through
  `HostServices.showDocument` only in a player's game; every press is noted in
  `DemoEndScreen.opened`, which the harness reads, so no check opens a browser.
- `Build EXE.bat`: `demo` among the arguments builds the demo: the marker
  written into the packaged copy of the jar (`jar --update`, never
  `target\`), the image in `dist-demo\`, the zip `-demo`. Both builds run
  `DemoCap`'s main on the jar they package and stop before jpackage unless it
  names the edition asked for (a marker that did not go in, or one that got
  into the paid build). `nopause` keeps its exact block. `.gitignore` takes
  `dist-demo/`.
- `docs/steam/demo.md`: what the demo build is and its steps.
- `CityBuilderSim.main` calls `DemoCap.playersGame()`.

## Calls taken

- ★ The switch is a marker inside the jar, not a `-D` line in jpackage's
  `.cfg` beside the exe: a line of text a player can open is one deletion
  from the full game. Neither is proof against a determined player (the game
  checks no licence, by the brief); the jar entry is not on show.
- ★ The cap stops at month 601 (`getMonth()` is the month about to play): the
  city shows 1 January 1950 and has played its 600 months, January 1900 to
  December 1949. A city past the cap (one an older, uncapped demo played on)
  loads and is held where it is (`stops` is `>=`), its closing screen telling
  it its own date.
- ★ Both gates: the window's (so the closing screen comes up and play brings
  it back) and Game's (so no path, a skip included, plays past it).
- ★ The closing screen is a game menu over the city, like Save and Load, not
  a modal: the brief wants every screen open to read, and Esc and the rail
  already work around a game menu.
- ★ The table's first column is the history's first entry ("January 1900"),
  its second the last recorded month (December 1949's books, the state on
  1 January 1950). Money in the model's thousands through `Money.money`.
- No saved field: the cap is the build's, so a capped save is an ordinary
  save. No format bump.
- `PackagingCheck`'s three lines that pinned the literal `dist\%APPNAME%`
  restated to `%DIST%\%APPNAME%` (the same law of either build's folder),
  with a new line holding the paid build to `dist\` and `dist-demo\` to the
  demo's branch alone. Not a weakening: every condition it held still holds,
  of the variable.
- The bench methods went into `LaunchNoteBench` (the demo's own window bench)
  beside its others, under their own banner; no shared method changed.

## Checks

- `./batch-check.sh --fast` (e4554c6ab): compile OK, maps regenerated,
  Stale 1 firm (CLAUDE.md's "122 files": DemoEndScreen makes `ui/` 123,
  mended), exit 0.
- `./batch-check.sh DemoCapCheck PackagingCheck` (laptop; the box had YS1's
  gate), first run: DemoCapCheck 3 red, all the harness's own: its source
  scan counted its own string, its bat check found the marker's path in the
  comment above the demo block, and it read the clock's line on the closing
  screen, where the header hides the clock (game menus draw no clock); the
  line is read back in the city now, where a player sees it. PackagingCheck
  was held by a gate on the laptop and did not run.
- Second run (03c62356c): DemoCapCheck all ok, 58 lines, 103 s on the laptop
  (85 s the fixture: the playtest's founding and first builds, then one skip
  to January 1949; it was 145 s with probePlay's advisor to the same month).
  PackagingCheck all ok, its CAP1 line included.
- Mutation (`--here`, 03c62356c with `Game.ourMonth`'s guard removed):
  DemoCapCheck 7 red: Game's own month and the skip played past the cap
  (April 1950), the city past January 1950 after Read the city, the save no
  longer at the cap, the paid build's months off by the extra. The window's
  gate alone still stopped the clock at the cap (2 and 3 green), as built:
  each gate is seen apart. Reverted; the next compile replaced the classes.
- `sh tools/pick.sh origin/main HEAD`: ALL (AllChecks.java changed, 41
  files); review needed: threading (+volatile in DemoCap), UserInterface
  (UI-wide).
- Red on main by construction: main has no DemoCap, DemoEndScreen or
  LaunchNoteBench's CAP1 methods, so DemoCapCheck does not compile there.

## REV-CAP1 (a stranger, read-only, b1da4a4bd): SHIP once 1 mended; all five mended at 26109fcfa

1. P1: the check's two marker folders came from `Files.createTempDirectory`,
   which nothing deletes (contract 1, TD1): `TempDirs.create` now.
2. "so no browser opened" asserted only `!isPlayersGame`. The store now goes
   through one door, `DemoEndScreen.browser` (HostServices.showDocument);
   the check swaps in a list (`LaunchNoteBench.countBrowser()`) before the
   window opens, and asserts: nothing reaches it outside a player's game;
   with the player's-game flag set (`DemoCap.asPlayersGame`, package-private,
   the source scan holds it to DemoCapCheck as it does `demoBuild`) the same
   press hands it the store's address once; over the whole run nothing else
   reached it.
3. Section 8's last line read the switch the check had set: it now reads the
   new city's header, no cap's line under its clock.
4. PackagingCheck's CAP1 line now also holds `ZIPTAG` (empty for the paid
   build, `-demo` inside the demo's block alone) and the `DEMO` reset before
   the argument loop, so the paid zip's name is pinned as before.
5. The budget: below.

Mutations (`--here`, 26109fcfa): `DemoEndScreen.open`'s player's-game guard
removed turns DemoCapCheck 3 red (5's two lines and the whole run's); the
paid build's `set "ZIPTAG="` set to `-x` turns PackagingCheck's CAP1 line
red. Reverted, recompiled clean, `--fast` 0 changed. The green run:
DemoCapCheck all ok (86 s on the laptop), PackagingCheck all ok.

## Main merged (TOUR1, 0.9.319) and the first dry run

- Merge ae3d21f9a: both sides kept in `UserInterface` (TOUR1's `tour`
  beside `demoEndScreen`), `AllChecks` (FirstHourCheck and DemoCapCheck in
  HARNESSES and DISPLAY) and CLAUDE.md (125 interface files, counted); maps
  regenerated. The tour pauses and resumes the clock (Tour 226-304); a resume
  at the cap meets `setClockRunning`'s gate. The pick was ALL, which is the
  dry run, so before it only the overlap ran, on the box: DemoCapCheck,
  FirstHourCheck, LaunchNoteCheck, ReplayCheck, PackagingCheck, all ok.
- The dry run (cbs-gate-CAP1-6K3omfua, whole suite 2166 s) stopped on one
  NEW red, CAP1's own: NewGameCheck 19 (NGR1) found `UserInterface.capToShow`
  still set after another city opened. True: a closing screen owed to the
  last city must not go up over a new one. `leaveTheLastCity` now drops it
  beside `pausedBecause`; NewGameCheck all passed, DemoCapCheck all ok. The
  overlap had missed it: NewGameCheck reads every field of the window, and
  pick.sh's ALL left it to the dry run.

## The month's cost: two stops, and the A/B (no rise)

- The fresh dry (cbs-gate-CAP1-4LUjahG1) passed the whole suite with known
  reds only and stopped on cost: 15.77 yardsticks against main's 14.95
  (+5.5%, margin 5%), at yardstick 2 7.37 ms against main's 6.45: the box
  was busier. The gate (eIcTdsN0) stopped again: 15.85 (+6.0%), yardstick
  7.35 ms. Main's 14.95 is one reading, WRS1's own gate.
- The A/B, the record (Jerus 08:59: cost is judged at matched load; SCT1-C
  builds that into tools/cost.sh). On the box, 12-12 13:06-13:14, box.lock
  held exclusive so no gate timed beside it: LongPlaytest of main 4ffaf4719
  (a scratch clone, compiled) and of main + CAP1 (eIcTdsN0's merged clone)
  side by side under one load, two rounds, `~/cbs/runs/cap1-ab`:

  | round | main | main + CAP1 | yardstick 2 |
  |---|---|---|---|
  | 1 | 14.84 (92.0 ms) | 14.74 (90.6 ms) | 6.20 / 6.15 ms |
  | 2 | 14.22 (80.8 ms) | 14.46 (82.1 ms) | 5.68 / 5.68 ms |

  Mean 14.53 against 14.60, +0.5%, inside the two rounds' own spread (-0.7%,
  +1.7%). Both trees played the same city to month 2405, 3,221,519 people, 25
  sectors, 888 home-market rows: the paid month is the same month. No rise,
  so `## cost` carries none (the orchestrator's call); the next gate is a
  fresh one after SCT1-C is on main.

## The suite's budget

DemoCapCheck is new, about 90 s on the laptop (the box runs it in about
half). It replaced no other harness's seconds: nothing on main asserted the
cap. 85 s of it are one fixture, which sections 2 to 8 share: LongPlaytest's
founding and first builds, then one skip by which the paid build plays 587
months to January 1949. No harness keeps a played city to borrow (none
caches a save across runs), and a cheaper road, a month counter jumped on a
young city, would prove no fifty-year save loading at the cap and playing on.
The fixture's single skip already halved its cost (145 s with probePlay).

## No 80

The paid build's month does not move: without the jar's marker
`DemoCap.stops` is a false boolean read, in `Game.ourMonth`, the skip loop and
the clock's frame. No saved field, no format bump.

## For the manual

- The free demo stops at January 1950: the clock stops, a closing screen
  shows the city's fifty years and links to the full game's store page.
  Every screen stays open; a new city plays its own fifty years. A city
  saved in the demo loads in the full game and plays on.
- The full game has no cap.
