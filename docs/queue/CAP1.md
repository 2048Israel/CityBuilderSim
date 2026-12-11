# CAP1 - the demo stops at January 1950

Jerus, 2026-12-11, from the desk chat: Early Access launches in late January
2027, and then the free demo is capped ("yes i think late january and then cap
the demo"; the cap year 1950, his own suggestion). It must ship before the
late-January launch.

## What it is

- Every city starts in January 1900 (`CityCalendar.EPOCH_YEAR`), so a cap at
  1 January 1950 gives every city 50 years: the 1929 crash, the 1933 float
  and the recovery. The full game keeps 1950 onward.
- At the cap the clock stops. A closing screen shows the city's 50 years,
  says "continue this city in the full game: your save carries over", and
  links to the store page (Steam app 5571850). Every screen and the history
  stay open to read; only the months stop. New cities can still be founded,
  each with the same cap.
- The cap lives in the build itself, because the game checks no Steam licence:
  a switch only the demo build sets, which the paid build never has.
  `docs/steam/demo.md`'s build steps use it.
- Saves: the demo and the full game share the exe name and
  `%APPDATA%\CityBuilderSim`. That must not change.

## Checks

- The harness asserts that the demo build stops at January 1950, that the paid
  build runs past it, and that a save made at the cap in the demo build loads
  in the paid build and continues. Saves on scratch only, never slots 1-9.
- No harness, bench, LongPlaytest or the 80 runs as the demo build unless it
  sets the switch itself: the suite's cities run past 1950.
- The closing screen fits at 1536x864 and 1920x1080, through `Kept`.
- A stranger's review at "mends at" (saves and the clock). Versioned. No 80
  unless the paid build's month moves.
- Not this batch's: the Steam uploads, setting builds live and the Early Access
  switch (Jerus's clicks); the store page; the manual.
