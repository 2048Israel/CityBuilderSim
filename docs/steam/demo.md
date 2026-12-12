# The demo build

From the paid release (Early Access, late January 2027) the free demo stops
at January 1950 (CAP1; Jerus, 2026-12-11: "late january and then cap the
demo", 1950 his suggestion). Every city starts in January 1900, so the demo
gives each city fifty years. The full game has no cap.

## What the demo build is

The same game, with one marker inside its jar:
`ham/citybuildersim/demo-build` (`DemoCap.MARKER_PATH`). The game checks no
Steam licence, so the cap is in the build itself. `CityBuilderSim.main`
reads the marker at launch; nothing else does, and no harness, bench,
LongPlaytest run or the 80 runs as the demo unless it sets the switch
itself (only `DemoCapCheck` does).

In the demo build:

- the clock stops when a city reaches January 1950, and the closing screen
  comes up: the city's fifty years, "Continue this city in the full game:
  your save carries over", and a button that opens the full game's store
  page (Steam app 5571850, `DemoCap.STORE_ADDRESS`);
- every screen and the history stay open to read; play at the cap brings the
  closing screen back instead of a month;
- a new city can be founded, and it stops at January 1950 too.

The demo and the full game share the exe's name, `CityBuilderSim.exe`, and
the save folder, `%APPDATA%\CityBuilderSim`, so a city saved in the demo
loads in the full game and plays on. Nothing about the cap is saved.

## Building it

1. Clean and Build in NetBeans (or `mvn package`), as for any build.
2. The demo: `Build EXE.bat demo` (from a console; `Build EXE.bat nopause
   demo` for a script). It writes `dist-demo\CityBuilderSim\` and
   `dist-demo\CityBuilderSim-<version>-demo.zip`. It puts the marker into
   the copy of the jar it packages, never into `target\`, then runs
   `DemoCap`'s own main on that jar, which must say `demo`, or the build
   stops before jpackage.
3. The full game: `Build EXE.bat` as before. It writes `dist\CityBuilderSim\`
   and `dist\CityBuilderSim-<version>.zip`, and its jar must say `full`, so
   a marker that got into the paid build stops it.
4. The demo's folder goes to the demo's Steam app, 5801390; the full game's
   to app 5571850. Never the other way round: the paid build in the demo's
   app would give the full game away, and the demo in the paid app would cap
   the game buyers paid for.

The uploads, setting builds live and the Early Access switch are Jerus's
clicks; this page is only what the build does. Whether itch.io keeps the
whole game free or takes the demo build after the paid release is his call
too.
