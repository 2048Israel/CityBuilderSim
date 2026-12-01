# MWT1 - the map never waits for the Earth's picture: notes

Built 2026-11-30 on `batch/MWT1` from 0.9.236 (5514bd914), main merged at 0.9.238 and 0.9.239. The brief is the orchestrator's
(`night/MWT1.md` beside `night/map-freeze-1130`, the probe and its recordings; not committed here). No model figure moves: no
ensemble is owed, and the traces are section 5's.

## 1. What was found

The brief's account holds, and four things beyond it:

- **The wait, reproduced on main's classes (0.9.238, 883902655)** with the check's own fixture (the Earth's data cut to the fixture
  file, 58 tiles of four layers, a city founded at Rotterdam's ground, 40 houses, three months played, then loaded cold - nothing
  having read its ground - and its window opened): **19 "globe-picture" threads at priority 1** stand at the opening (the brief's
  count), and with one of them held in a read the screen's thread is `BLOCKED, owner globe-picture` at
  `MapView.draw < overlays < deposits < LandMap.fieldsIn < CityLand.kept < World.fieldsInCell < World.build < EarthTerrain.cellsPass <
  EarthData.raw < blob` - and the map's worker behind the screen's thread, in `World.build`. The four reading checks of section 1 of
  the harness, the opening's, and the interrupt's three are red on it (12 of them).
- **An interrupt shut the Earth.** The one `FileChannel` of the planet's data is closed by the JVM when a thread is interrupted in a
  read of it, and `LandMap.Quotes` cancels a hover's quote with `cancel(true)`: one interrupted read closed the file for the rest of
  the run, every reader after it meeting `ClosedChannelException`. A latent bug on main (harness section 3, red there).
- **On Windows a channel's positional read takes the channel's own position lock**, so one channel made one read wait for another
  even with the `EarthData` lock gone. Reads have a small pool of channels, one a reading thread.
- **`EarthData.identity()` took the same lock**, so the globe's frame, which asks it every frame (`GlobePicture.best()`), waited too.
- **The drawing read the ground as well as the fields.** A tile painted for the first time read its terrain and its relief (the
  planet's file) on the screen's thread. The harness's cold city found the relief's read after the terrain's had been moved.

## 2. What changed

- **`EarthData`**: the look-up is under the cache's lock and the read and the inflate under none; one reader a key, the others that want
  that key wait for it alone and read nothing; a failed or interrupted read gives its key up in a nested `finally`, and the next that
  asks reads again; a waiter's interrupt is kept for after. The inflations, the cache's bound and its eviction order are the ones that
  were (section 2 of the harness plays 2,000 reads against the rule written out). The data's identity, its name, the lists and the
  landmass grids have their own small locks and are ready after the first asking. `EarthTerrain`'s, `CityLand`'s, `World`'s and
  `EarthData`'s other memories are `EarthMemory`, one small class: looked up under a lock that is never held over a read.
- **`FileSource`**: a pool of channels, each thread alone on its own while it reads; a channel shut by an interrupt is replaced and the
  read made again, the interrupt kept for after; a channel opened later has to be of the file's first size and time, else a plain error.
- **Priorities.** What another thread can want is never held at the least priority: a thread that looks a tile up, reads one, or holds
  one of the Earth's locks (a world's build, the geology, the ranking, `KEPT_EARTH`) is lifted to normal for that (`EarthMemory.ceiling()`),
  whoever it is, and put back after. The quotes' threads stay at the least the rest of the time, as WN5d asserts. The map's worker and the
  picture's threads are normal.
- **`GlobePicture`**: the picture is asked for when the view is on the globe, or within four notches of it **and further out than the map
  opened** (`MapView.pictureUp()`); not as the city opens. Once a city's map has been open in the run it is made on a quarter of the cores
  (one at least), and a picture begun on the founding screen gives threads back when a city opens; on the founding screen, before any
  city, on every core, as now. Section 4's star 3.
- **The deposits** (`DepositMarks`): the world's part of a search, each cell's fields, is read by the map's worker and kept; the city's
  part is done in the drawing by the one method that always did it. Until the cells come back the deposits found last for this city are
  drawn; then the view is drawn for that alone. A deposits' search for the middle views is the same class (`Near`).
- **The tiles** (`MapTiles`): on Earth a tile's ground - terrain and relief - is read by the worker before the tile is painted, and kept.
  A generated world's ground is arithmetic and is made as it was.

## 3. The checks

`MapWaitCheck` (new; registered in `HARNESSES` and `DISPLAY`; 103 assertions, 13 s on the box, 35 s here with six builders): a read is
held at a tap on the file (`EarthData.Tap`, package-private) for as long as the check needs, so every verdict is an order of events and no
time. Sections 1 the reads, 2 the bytes, the bound and the counts, 3 failure and interrupt, 4 the priorities, 5 the picture, 6 the
deposits, 7 the window (Monocle, off the screen: no window on the laptop's screen).

Mutations, each red, run on the box over the branch's classes (the limits cut to 12 s for the hangs):

| mutation | red |
|---|---|
| m01 the read and the inflate under the cache's lock (main's blob) | 5: the kept tile, the other tile, the counts, a built world's ground, the month's ground past the picture |
| m02 no single flight | 10 (tile read twice, 70 inflations of 58, waiters' arrays) |
| m03 a failed read keeps its key; m04 a failed read leaves the waiters; m05 a waiter's interrupt lost | 6; 5; 1 |
| m06 one channel (main's) ; m07 a file changed under the game read on | 4; 1 |
| m08 the bound twice; m09 the inflations not all counted | 5; 2 |
| m11 no ceiling in the blob; m12 none in the memories; m13 none in the world's build; m14 not put back | 1; 1; 1; 2 |
| m15 every core in play; m16 no easing; m17 the picture's threads at the least; m18 every core whatever; m39 the map does not say it is open; m40 the asking thread at the least | 3; 1; 1; 2; 1; 2 |
| m38 asking for the picture waits for it | 2 |
| m19 asked every frame; m20 a read no longer wanted is kept; m21 another city's drawn; m22 another world's cells; m23 the old world forgotten; m24, m25 a failed read asked every frame, or never again; m26 the search's forgetting drops the cells | 14; 6; 3; 2; 1; 1; 1; 1 |
| m28 the picture at the opening (main's); m29 only on the globe; m41 asked where the map opens | 7; 2; 1 |
| m30 the icons' fields, m36 the dots', m31 the ground, m32 the relief not with it - on the screen's thread | 1; 1; 2; 1 |
| m33 icons, m37 ground, m35 the picture, not drawn when they come; m34 the worker at the least | 1; 1; 1; 1 |

No mutation is green. m10 was dropped (it made a lock that the harness already has).

Timing of the calls: 13.2 s for the harness; none of its verdicts read a clock.

## 4. The calls taken (★ for the reviewer and the orchestrator)

1. ★ **In-flight tiles stand outside `cacheBytes`**, one a reading thread (the same as main's, where the one reader's tile was outside
   until it was put in).
2. ★ **A channel opened later must be the file that was opened** (size and time): else two versions of the data could meet in one run. A
   program that touches the file's time during a run makes a concurrent read throw; main would have gone on. Judged better than a mix;
   on Windows the file is open and cannot be replaced.
3. ★ **The picture's notch rule** is four notches of the wheel before the plane hands over (0.197 km a pixel against the hand-over's 0.48)
   and, since a city that has grown large opens within them, only from a view further out than the one the map opened at. A quarter of
   the cores and never fewer than one once any city's map has been open in the run.
4. ★ **A tile wanted by the month while a picture thread is in its read waits for that one read**, and for nothing else. That is the one
   reader a key of the brief's point 1; on a 1 MB cache with every read held it is the only wait the harness can still make.
5. ★ **The quotes' threads (QUOTES, DRAFTS, QUOTE_COUNTS) stay at the least priority** and are lifted only while they are in the Earth.
   What is left held at the least by them: `ConcurrentHashMap` bin puts of two memories (`resolved`, `idsKept`) and `LandMarket.Quoter`'s
   private copy lock, which the screen never waits on.
6. ★ **The island hatch (`LandMap.unlinked`)** still reads on the screen's thread where a city has ground on an unlinked landmass, once a
   purchase, of tiles the purchase just read. Not caused by the fixture; left (the brief's point 2 is the drawing's fields and ground).
   Hover quotes are input-driven and unchanged.
7. ★ **The relief doubles `MapTiles`' ground on Earth**: 2,048 tiles of 4,096 bytes twice, 16 MB against 8.

## 5. The traces, and the probe

**Traces**: `LongPlaytest -Dplaytest.trace`, 1,200 months, main's classes (0.9.238 with the branch's test hooks) against the branch's, on the
gate box: the eight CSVs byte for byte the same on Rotterdam (`--earth rotterdam`, 1,202 months) and on the default world (1,205), and
the printed report the same but for its timing line. Nothing in the model was touched; the reads of the ground are the same bytes in the
same order.

**The probe** (MapCost on a copy of Ersia, slot 3, month 1234, scratch; never his saves; the save copied to the box's scratch) on the gate
box (Ryzen 9850X3D, 16 threads, Monocle 1920 x 1200 in software, load 7 to 16 from PL1's gate and other sessions' checks, niced 5, main's
classes and the branch's one after the other, 2 cycles, rungs 1, 10, 50, views ground and page): the waits of the screen's thread under
`EarthData` are none on either (`jdk.JavaMonitorEnter`, `Wait`); **the map's worker waits 61 times, 1.5 s, longest 59 ms on main and none on
the branch**. On Linux thread priorities are not honoured, the disk is fast and the cores free, so the inversion of 110 s does not show
there; and the page-in-front against the ground is level on both (months a second: 0.25/0.25, 1.75/1.62, 4.12/4.37 on main's first cycle;
0.25/0.25, 1.75/1.37, 3.62/3.87 on the branch's): **the second cause does not stand there**, so none is queued. Cycle 2: main 0.25/0.25,
2.00/1.87, 6.00/6.25; branch 0.25/0.25, 2.00/1.87, 6.87/6.37. The laptop's D3D run was left to a quiet hour: it was at 81% to 88% committed
all evening (the probe wants under 70%) and Jerus may be playing; see pending. The laptop's evidence of the brief (FX's 110.3 s of 616)
stands as the before; the checks say its cause is gone.

**A city that opens close to the globe** (found by the probe on the box, whose window opened Ersia at 0.09 pixels a plot, 1.6 notches from the
hand-over): the picture was asked as the map opened. The rule in star 3 is for it.

## 6. The stranger's review

(filled at the mends.)

## 7. The dry run

(filled before ready: where its log is.)

## For the manual

The globe's picture of the planet is made when the view is zoomed out near the globe, not when the city opens; until it is made the globe
says it is being drawn, as before. Nothing a player does changes.
