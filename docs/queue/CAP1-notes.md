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

(filled in below as they ran)

## For the manual

- The free demo stops at January 1950: the clock stops, a closing screen
  shows the city's fifty years and links to the full game's store page.
  Every screen stays open; a new city plays its own fifty years. A city
  saved in the demo loads in the full game and plays on.
- The full game has no cap.
