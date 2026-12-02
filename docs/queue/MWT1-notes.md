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
  even with the `EarthData` lock gone; **and an interrupt of a thread in a channel's read waits there for the read to come back** (REV-MWT1:
  `implCloseChannel`, `NativeThreadSet.signalAndWait`), so a pool of channels left the screen's thread waiting on the disk in a hover's
  `cancel(true)`. Reads have a small pool of plain file handles, one a reading thread, which know nothing of interrupts.
- **`EarthData.identity()` took the same lock**, so the globe's frame, which asks it every frame (`GlobePicture.best()`), waited too.
- **The drawing read the ground as well as the fields.** A tile painted for the first time read its terrain and its relief (the
  planet's file) on the screen's thread. The harness's cold city found the relief's read after the terrain's had been moved.

## 2. What changed

- **`EarthData`**: the look-up is under the cache's lock and the read and the inflate under none; one reader a key, the others that want
  that key wait for it alone and read nothing; a failed or interrupted read gives its key up in a nested `finally`, and the next that
  asks reads again; a waiter's interrupt is kept for after. The inflations, the cache's bound and its eviction order are the ones that
  were (section 2 of the harness plays 2,000 reads against the rule written out). The data's identity, its name, the lists and the
  landmass grids have their own small locks and are ready after the first asking. `EarthTerrain`'s, `CityLand`'s, `World`'s and
  `EarthData`'s other memories are `EarthMemory`, one small class: looked up with no lock, never held over a read, let go a sixteenth at a
  time past its most (the bound is the one that was; the order past it is the least recently asked for).
- **`FileSource`**: a pool of `RandomAccessFile`s, each thread alone on its own while it reads; an interrupt shuts none and who interrupts
  waits for nothing; a handle opened later has to be of the file's first size and time, else a plain error.
- **Priorities.** No lock of the Earth's is held at the least priority: a thread that takes one - the cache's for a look-up, a world's
  build, the geology, the ranking, `KEPT_EARTH` - is lifted to normal while it has it (`EarthMemory.ceiling()`), whoever it is, and put
  back after. A tile's read is no lock: it is made at the reader's own priority, and **the first that waits for that tile and is not at the
  least itself lifts the reader until it is read** (`EarthData.Reading`, priority inheritance). So a land quote's rows stay at the least
  priority (WN5d) but for a look-up's lift. The picture's threads are at the least priority as main's were (its askers are told at normal);
  the map's worker is normal.
- **`GlobePicture`**: the picture is asked for when the view is on the globe, or within four notches of it **and further out than the map
  opened** (`MapView.pictureUp()`); not as the city opens. Once a city's map has been open in the run it is made on a quarter of the cores
  (one at least), and a picture begun on the founding screen gives its threads back when a city opens; on the founding screen, before any
  city, on every core, as now. It is made in bands of one degree, 180 of them (ten degrees, 18, on main and at the first review: all 18 begun
  at once on 18 threads and more, so a picture begun on the founding screen kept them). The texels are the same byte for byte at 10, 5, 2 and
  1 degrees, and the cost is main's: on the box, one thread, 12' then 4', 6.7 and 7.5 s in tens against 6.4 and 8.2 in ones; eight threads, 1.5
  and 1.6 s against 1.2 and 1.4; the longest band 1.2 s against 0.15. Section 4's star 3.
- **The deposits** (`DepositMarks`): the world's part of a search, each cell's fields, is read by the map's worker and kept; the city's
  part is done in the drawing by the one method that always did it. Until the cells come back the deposits found last for this city are
  drawn; then the view is drawn for that alone. A deposits' search for the middle views is the same class (`Near`). A replay's move, which
  loads before it runs and asks the worker for nothing while it does (CM1), loads each plan view's deposits too, and holds them (`pin()`);
  a move's load waits for the planet's first picture at a view of the planet, since it is no longer made as the city opens.
- **The tiles** (`MapTiles`): on Earth a tile's ground - terrain and relief - is read by the worker before the tile is painted, and kept.
  A generated world's ground is arithmetic and is made as it was.

## 3. The checks

`MapWaitCheck` (new; registered in `HARNESSES` and `DISPLAY`; 138 assertions, 20 s on the box): a read is
held at a tap on the file (`EarthData.Tap`, package-private) for as long as the check needs, so every verdict is an order of events and no
time. Sections 1 the reads, 2 the bytes, the bound and the counts, 3 failure and interrupt, 4 the priorities, 5 the picture, 6 the
deposits, 7 the window (Monocle, off the screen: no window on the laptop's screen).

After the review (section 6) section 5 has the picture's own job list on 20 threads, all in a band when the city opens, 5 at most going on;
section 3 has the handles counted (one, through 500 reads of a thread interrupted all the while); section 4 holds each of the seven locks
and reads the priority a thread of least priority waits at for it, and holds a world's build in a read (it sampled it before).

**Two existing harnesses went red on the first building, and both were right** (their findings mended, no assertion loosened but as said):

- `ReplayCheck` 5d, a loaded glide asked the worker 5 times: the deposits' reads had moved to the worker and the move's load, which is
  what makes a glide ask for nothing, did not know of them. It loads them now; 5d asks 0 again, and its red before the mend is the mutation.
- `LandNationsCheck`, *every row of a low-priority quote runs at low priority*: a reader of tiles was lifted for its whole read and
  inflate. It is now lifted only for a look-up's lock, or when one waits (above). The check looked twice and one look could find a thread in a
  look-up's lift, so it is restated as what is real: of forty looks at the rows, at most a quarter are at normal priority (a row
  run at normal priority is found so at every one). Three runs of it alone on the box: 0 of 40 looks at normal priority each time; with the
  quote's threads made at normal priority, 40 of 40, red each time.

Mutations, each red, run on the box over the branch's classes (the limits cut to 12 s for the hangs):

| mutation | red |
|---|---|
| m01 the read and the inflate under the cache's lock (main's blob) | 11 |
| m02 no single flight | 11 |
| m03 a failed read keeps its key; m04 a failed read leaves the waiters; m05 a waiter's interrupt lost | 11; 5; 1 |
| m06 interruptible handles (the first review's); m07 a file changed under the game read on; m10 one handle | 4; 1; 4 |
| m08 the bound twice; m09 the inflations not all counted | 5; 2 |
| m11 a waiter lifts nobody; m44 any waiter lifts; m42 every read lifted (the first building's, which the first `LandNationsCheck` line caught); m45 not put back after a lift | 1; 1; 4; 5 |
| m12 a memory kept in at the least; m13 a world's build at the least; m14 not back to the least; m43 a memory looked up under a lock; m46 an asking that does not count | 1; 1; 12; 1; 1 |
| m15 every core in play; m16 no easing; m17 the picture's threads at normal; m18 every core whatever; m39 the map does not say it is open; m40 the asking thread at normal | 3; 2; 2; 2; 1; 1 |
| m51 bands of ten degrees (main's, and the first review's); m52 of five; m54 the askers told at the least | 2; 1; 1 |
| at the least: m53 the pictures' lock, m55 the seeds' worlds', m57 the far slopes', m58 the files', m56 the landmass memories' | 1; 1; 1; 1; 1 |
| m59 an Error of a tile's ground, m60 of the deposits' not caught; m61 the ground to the map stepped past; m62 the hover reads the tile | 2; 1; 1; 1 |
| m38 asking for the picture waits for it | 3, and the run stops |
| m19 asked every frame; m20 a read no longer wanted is kept (the check sharpened: it was green once the reads were reshaped); m21 another city's drawn; m22 another world's cells; m23 the old world forgotten | 17; 2; 3; 2 and the run stops; 1 and the run stops |
| m24, m25 a failed read asked every frame, or never again; m26 the search's forgetting drops the cells | 1; 1; 1 |
| m47 a move not pinned; m48 unpinned keeps all; m49 a view between two reads not served by both | 4; 1; 2 |
| m28 the picture at the opening (main's); m29 only on the globe; m41 asked where the map opens; m50 a move's load does not wait for it | 7; 2; 1; 1 |
| m30 the icons' fields, m36 the dots', m31 the ground, m32 the relief not with it - on the screen's thread | 1; 1; 2; 1 |
| m33 icons, m37 ground, m35 the picture, not drawn when they come; m34 the worker at the least | 1; 1; 1; 1 |

No mutation is green (61 of 61, all run over the mended branch). A 62nd, `begin()` putting back a reader that one waits for already, was green and is
dropped: no check can have a waiter come between the mark and the read to order.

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
5. ★ **The quotes' threads (QUOTES, DRAFTS, QUOTE_COUNTS) and the picture's stay at the least priority** and are lifted only for a lock of the
   Earth's, or when one that matters waits for the tile they read. What is left held at the least by them: `LandMarket.Quoter`'s private copy
   lock, which the screen never waits on. `Reading.begin()` puts the reader back inside the Reading's monitor (the review's call), so a
   few instructions are run at the least priority in it; outside it, two threads setting one thread's priority at once could leave it least.
6. ★ **What still reads the Earth on the screen's thread is the pointer's** (the review's finding 3; queued as **MWT2**): the hover
   (`LandMap.terrainAt`, the fields' cells in `LandMap.pick` and `plotGroundWords` behind `World.build`, `earthWords`, `islandWords`), the cards a click
   opens (`LandMap` 2644), and the island hatch (`LandMap.unlinked`), each on an input and not in a frame's drawing. Guarded here: the hover's
   words off a painted tile wait until its ground is in hand (`MapView.hoverHere`).
7. ★ **The Earth's memories are not exactly LRU past their most** (a sixteenth let go at a time, the least recently asked for): a
   pure function's answers, so no figure moves and no read is made that was not; the traces agree.
8. ★ **A move's load is held by the planet's first picture** up to its existing limit of 120 s, where main's picture was mostly made by then:
   `pictureComing()`. A picture that cannot be made ends the wait.
9. ★ **The relief doubles `MapTiles`' ground on Earth**: 2,048 tiles of 4,096 bytes twice, 16 MB against 8.

## 5. The traces, and the probe

**Traces**: `LongPlaytest -Dplaytest.trace`, 1,200 months, main's reading path (0.9.239's, unchanged since 0.9.238, with the check's hooks)
under 0.9.239's model against the branch's, on the gate box, at the branch's last change: the eight CSVs byte for byte the same on
Rotterdam (`-Dplaytest.earth=rotterdam`, 1,205 months) and on the default world (1,205), and the printed report the same but for its
seconds and clock times. (The same at 0.9.238, at 7bc67ba84 and again over the review's mends.) Nothing in the model was touched; the reads of the ground are the same
bytes in the same order.

**The probe** (the night's `MapCost` on a copy of Ersia, slot 3, month 1234, on scratch; his saves never opened) on the gate box
(Ryzen 7 9850X3D, 16 threads, Ubuntu, Monocle 1920 x 1200 in software, niced 5, load 5 to 30 from other sessions' checks and gates: not
quiet), 2 cycles, rungs 1x, 10x, 50x, views ground and page, main and the branch one after the other:

| | main | branch |
|---|---|---|
| "globe-picture" threads started in the run | 98 | **0** (never zoomed out) |
| lock waits under `EarthData`/`EarthTerrain`, all threads (stack lines of `jdk.JavaMonitorEnter`) | 10,178 | **0** |
| the map worker's lock waits | 61, 1.5 s, longest 59 ms (a first run) | **0** |
| the screen thread's waits under the Earth's classes | 0 | 0 |
| months/s at 1x, 10x (second cycle, ground and page) | 0.25, 1.87 to 2.00 | 0.25, 1.75 to 2.00 |
| months/s at 50x, ground and page, two interleaved pairs | 5.12 and 6.50; 4.37 and 5.75 | 4.50 and 4.87; 6.00 and 7.25 |

Linux does not honour thread priorities and the box's cores and disk are free, so the 110 s inversion itself does not show there, on either:
the night's laptop recording stands as the *before*, and the check's section 7 reproduces its stack on main's classes. The months a
second are level within the run-to-run noise of the load. **The page-in-front against the ground** is 1.0 to 1.3 there on both (at 50x
the page is the second of each pair and the screen thread 83 to 93% busy in software), not the laptop's 2x: nothing is queued on that
evidence. **The laptop's D3D run is left to a quiet hour**: it stood at 79 to 88% committed all evening (the probe wants under 70%) and its
window would have come up on the screen Jerus plays on. The orchestrator can run it (`night/map-freeze-1130`, `-Dmc.views=ground,page`, 2
cycles); if the 2x stands there, the second cause is the first thing to look at: `PaintCollector.waitForRenderingToComplete`.

**A city that opens close to the globe** (found by the probe on the box, whose window opened Ersia at 0.09 pixels a plot, 1.6 notches from the
hand-over): the picture was asked as the map opened. The rule in star 3 is for it.

## 6. The stranger's review

REV-MWT1 at 7bc67ba84: one P1, one P2 to mend, then SHIP; everything else sound, the `LandNationsCheck` restatement and the traces included.
Mended:

1. (P1) A picture begun on the founding screen kept 18 threads after the city opened, at normal priority, worse than main's. Bands of a degree,
   the least priority again, its own locks under the ceiling (star 5, sections 2 and 3).
2. (P2) `cancel(true)` on the screen's thread waited for a channel's read on Windows. Plain handles.
3. (P2) The pointer's reads named (star 6), the one a guard closes closed, the rest queued (MWT2).
4. (P3) `World.of(seed)`, `resolved`, `idsKept`, and with the picture at the least again `EarthTerrain.use()` and the far slopes: under the ceiling.
5. (P3) `Reading.begin()` in the monitor. It cannot be caused to order (the two setters' steps are the JDK's): no mutation.
6. (P3) The world's build held, not sampled.
7. (P3) An Error caught where the worker's two reads are, so the tile and the cells are given up; ground that comes back after a replay's step goes to
   the tiles there are now.

After them: `MapWaitCheck` 138 on the box and here, 61 mutations red; `batch-check` of 14 harnesses that read what changed (GlobeCheck, MapCheck,
EarthCheck, EarthTerrainCheck, EarthDepositsCheck, LandNationsCheck, ReplayCheck, WorldCheck, WorldDataCheck, FrameCheck, LandmassCheck,
GatewayCheck, StaleCheck) exit 0; `--fast` exit 0.

## 7. The dry run

On the gate box over a059ae2d4 and main 91f214b12, the whole suite (ALL, 280 harnesses, 1,774 s): gate exit 0, known reds only (17 harnesses,
each on its recorded line; `unnamed.txt` empty, none this batch's), `MapWaitCheck` among the 13 display harnesses, none skipped; timing 3 SOFT
(SaveSlotCheck 1, MapCheck 2), stale 0 firm. Its log: `/home/jerus/cbs/runs/cbs-gate-MWT1-fD8NI0u3/ship.log` on the box, copied to the laptop's
`%TEMP%/cbs-gate-MWT1-fD8NI0u3`.

## For the manual

The globe's picture of the planet is made when the view is zoomed out near the globe, not when the city opens; until it is made the globe
says it is being drawn, as before. Nothing a player does changes.
