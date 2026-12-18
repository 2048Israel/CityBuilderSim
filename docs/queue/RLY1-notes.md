# RLY1 - the railway sidings' slowdown

Jerus's own row (2026-12-17 14:44, desk chat, on 0.9.351's note: "Yes fix
railway slowdown"). The brief is `docs/queue/RLY1.md`. Built by Claude
(Opus) in one lane, no slices: the change is two methods and a harness
section, smaller than a slice's brief.

## What the profile found

The probe: MKT1's JFR driver (`CostWindow`, installed by its `install.sh` in
a detached scratch checkout) plus a counter class of my own (`RlyProbe`):
the model thread's CPU in `CityMap.reconcile` and in `laySidings` for every
month of the run, by 100 months, with the population and the standing
buildings, the siding searches, the ways they looked at, the plots they read,
and a running hash of every search's works and answer. Scratch only, never on
the branch; the scripts are in `%TEMP%/cbs-RLY1/probe`, the logs in
`%TEMP%/cbs-RLY1/runs/{main,branch}`. Both runs on the laptop (`--here`; the
box held SVS1's dry run and then three checks), default LongPlaytest, main
419189551 (0.9.351) and the branch cf7d1c637. The laptop's city is not the
box's: it reaches 4,992,216 people at month 2405 on both trees. Main ran
twice: first untraced (the profile read first), then with
`-Dplaytest.trace` for the byte comparison; RLY1's run was traced. The
tables here pair the two traced runs, like with like; main's untraced run is
given beside them where it is cited.

JFR, model thread, months 2000 to 2399 (samples, inclusive; both runs
traced):

| frame | main | RLY1 |
| --- | ---: | ---: |
| all samples | 12,036 | 8,703 |
| `Game.reconcileMap` | 3,045 (25.3%) | 839 (9.6%) |
| `CityRuns.layRail` | 2,443 | 292 |
| `CityRuns.laySidings` | 2,281 | 139 |
| `CityRuns.sidingTo` | 2,240 | (inside laySidings) |
| `CityRuns.wayClear` | 2,250 | - |
| `CityRuns.covered` / `coverer` | 2,094 / 2,065 | - |
| leaf `Long.valueOf` under laySidings | 1,155 | 33 |
| leaf `HashMap.getNode` under laySidings | 399 | 19 |
| `CityRuns.layHighways` (untouched) | 369 | 344 |

Main's untraced run gave the same picture: 10,313 samples, `reconcileMap`
2,403 (23.3%), `laySidings` 1,743, `wayClear` 1,702.

After the mend the map's top frames are the highways' link search
(`growPiece` 346, `openLink` 323) and `RunGround.at` (287): work RLY1 did
not touch.

★ **The cause is not the brief's reading.** desk-chat read the distance loop
in `laySidings` (each candidate measured against every plot of the line).
That loop took 5 samples of 2,281 (`Math.hypot`); the `near` set 23. The
time was in `sidingTo`'s ways: 2,218 of 2,281 samples in `wayClear`, almost
all of it `covered()`'s two boxed `HashMap` reads for each of the ten
coverage tests on each plot (the plot on the track, and the 3 x 3 round it
on the highways). The counters say why:

- In months 2200 to 2300, 987 siding searches, **every one finding nothing**
  (987 null); over the whole run 3,075 searches, 3,021 finding nothing. A
  works within a district of the line but walled off from it (a highway's
  verge, ground the city does not own, another box) is searched again each
  time the railway is laid, because `dropWays()` takes every siding up and
  `laySidings()` lays them all again.
- Each search looks at every way from every plot of the line within
  SIDING_REACH (256 plots): 342 ways a search there, walked plot by plot to
  the plot that blocks them, 8.25 million plots in the 100 months.
- The searches rose from 87 in months 1900 to 2000 to 987 in 2200 to 2300
  (x11) while the people rose x1.7 and the buildings x2.3: the works walled
  off within reach of the line multiply as the city fills round the line.
  That is the growth faster than the city.

## What changed

`CityRuns` only, the sidings' banner, and nothing that is saved:

- `sidingBlocks`: for each works the last `laySidings()` tried (by its box),
  the step along each of `sidingTo()`'s ways at which that way was found
  blocked. Transient; replaced by each run's own.
- `firstClear()`: the ways in `sidingTo()`'s order as before; a way with a
  kept step reads that one plot first (`stepBlocked()`). Still blocked, the
  way is passed over unwalked; otherwise it is walked from its start as
  `wayClear()` walked it, and where it is blocked now is kept.
- `wayClear()`'s plot test moved to `plotBlocked()` unchanged, and
  `blockedAt()` returns the step; `wayClear()` (still the quay spurs') is
  `blockedAt() == 0`.
- Counters for a harness (`SIDING_SEARCHES`, `_WAYS`, `_HELD`, `_PLOTS`,
  `_ASTRAY`) and a harness's switch, `-Dcbs.verifySidings`, which runs each
  search again with nothing kept and counts a different answer: the shape of
  SPD1-L's `verifyKept`.

★ **Exact by construction.** A kept step is only a hint of which plot to read
first: the plot read is on the way being judged (its k-th plot, k no more
than the way's length), so a blocked plot there means that way is blocked,
which is all the old walk could find. A way whose kept plot is free now is
walked in full. The order of the ways, the first clear way and the plots it
lays are the old search's. A wrong key, a changed line or a stale hint costs
a walk and changes no answer; that is why the key is a plain mix of the box's
corners and why nothing is checked for staleness. `RunGround`'s caches keep
what they read and never change what `at()` answers, so the extra read
changes nothing either.

★ Kept per works for one run only (the next run's replace them): bounded by
SIDING_TRIES works a run, and a works the run did not reach is searched in
full next time. No limit or dial is moved; SIDING_TRIES, SIDING_REACH and the
order are as they were.

★ Not taken: a kept failure per works (SPD1-L's shape, "found nothing, run
again only once something it read moves"). It would need a stamp of the
rail, the highways, the yards, the boxes and the ground within a district of
every works; the hint needs none and is exact without one.

## Exactness on the played city

- The probe's hash of every search's works and answer, over all 2,405
  months: `871a15a2909790d3` on main and on RLY1, 3,075 searches and 3,021
  null on both.
- LongPlaytest's default trace (`-Dplaytest.trace`, the eight CSVs), main and
  RLY1 on the laptop: all eight files byte-identical
  (`%TEMP%/cbs-RLY1/trace/{main,branch}.md5`; month.csv
  `ceaf6a4b8da5375174f8a42760ec4ed8`, pop.csv `11f728715c2100288876b85e067b0468`,
  bank.csv `8edf25a2dac47cfd7a8a66cc650b239f`). ★ So no ensemble (EN1: an
  unchanged default trace needs no 80).
- Population at month 2405 the same on both (4,992,216); LongPlaytest passed
  on both.

## The cost: the same city at its sizes, before and after

LongPlaytest's city on the laptop, both runs traced, the model thread's CPU
a month (ms), 100 months a row, the month's own CPU beside it; main's plots
count every `wayClear()` walk (the quay spurs' are some 9% of the calls),
RLY1's the siding searches' reads alone:

| months | people | buildings | month main | month RLY1 | map main | map RLY1 | sidings main | sidings RLY1 | map share main | map share RLY1 | plots read main | plots read RLY1 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 1900 | 1,940,266 | 149,184 | 1,185.3 | 704.4 | 47.5 | 32.2 | 0.9 | 1.3 | 4.0% | 4.6% | 144,594 | 8,700 |
| 2000 | 2,205,904 | 185,504 | 498.4 | 318.0 | 35.3 | 22.7 | 4.5 | 1.3 | 7.1% | 7.1% | 228,774 | 36,324 |
| 2100 | 2,762,641 | 268,282 | 519.8 | 254.4 | 113.8 | 20.8 | 89.5 | 4.2 | 21.9% | 8.2% | 5,080,586 | 448,512 |
| 2200 | 3,378,324 | 350,377 | 566.6 | 252.8 | 187.0 | 24.4 | 153.1 | 5.2 | 33.0% | 9.6% | 8,248,840 | 613,092 |
| 2300 | 4,437,933 | 503,422 | 589.4 | 319.7 | 147.5 | 27.2 | 119.1 | 5.5 | 25.0% | 8.5% | 6,854,781 | 476,170 |

From 1.94 to 3.38 million people (x1.7, buildings x2.3), main's map rose
x3.9 (47.5 to 187.0 ms); RLY1's held level (32 to 24 ms, 27 at 4.4 million).
In 2200 to 2300 the ways looked at were 337,860 on both trees; RLY1 passed
329,083 of them over at their kept plot.

Main's untraced run, months 2200 to 2300 (the changelog's figure, the lower
of main's two): the sidings 111.9 ms of a 510.9 ms month (21.9%), the map
146.3 ms (28.6%). Traced, 153.1 of 566.6 ms (27.0%), the map 33.0%.

The laptop's yardsticks, both traced: main 28.40 yardsticks a month
(yardstick 19.14 ms), RLY1 25.27 (11.33 ms). The month's other work is the
same code on both, but the laptop's load differed between the runs (the
yardstick itself 19.14 against 11.33 ms; the month, 2000 to 2400, 543.6
against 286.2 ms), so on the laptop the shares and the map's own CPU are the
measure, and the box's pair below the yardsticks.

### On the box, in yardsticks

The gate here is a pick and records no cost, so (the orchestrator, 18:13)
the default LongPlaytest ran on the box on both trees back to back,
through `batch-check.sh LongPlaytest` (check-box.sh; the box held no gate,
dry run, ensemble or other check when the first started): main c98b6f1b9
(0.9.352) in a scratch worktree, then RLY1 at e7f906399. Both passed, and
both reached the gate's city, 3,583,081 people at month 2405.

| months 2000 to 2400 | main | RLY1 | change |
| --- | ---: | ---: | ---: |
| month, ms of CPU | 85.5 | 70.4 | -15.1 (-17.7%) |
| month, ms of wall | 97.5 | 76.0 | -21.5 |
| yardstick, ms | 5.99 | 5.56 | |
| MONTH IN YARDSTICKS | 14.27 | 12.66 | -1.61 (-11.3%) |

The logs: `%TEMP%/cbs-RLY1/runs/box-main` and `box-branch`.

## Checks

- MainLineCheck 18 (new), "a works the line cannot reach": a row of ground
  the city does not own between the line and a works within SIDING_REACH.
  The first search walks 57,810 plots over 1,878 ways and finds nothing;
  searched again, the same 1,878 ways, each passed over at its kept plot, one
  plot read a way; the row opened at one plot with a second plot not owned
  10 rows beyond it on the straight way up (REV-RLY1's first finding), the
  one way through the gap, its kept plot open, is walked on and rejected at
  the second (71 plots read: its kept plot, then 70 to the second), the
  other 1,877 passed over at the row, no siding; the second opened, the
  siding is laid through the gap, straight from the line to the works' edge,
  13 of the 14 ways ahead passed over at the row; with `verifySidings` on,
  none of the four searches astray. The whole of MainLineCheck passed on the
  laptop (209 ok).
- Red before, one site each (file copied, perl, javac apart, a driver
  running section 18; `%TEMP%/cbs-RLY1/mut`): taking a way as soon as its
  kept plot opens, unwalked (2 reds: a siding through the second plot,
  astray; on the section before the second plot it passed, 0 reds, the
  reviewer's point); trusting a kept step without reading its plot (4
  reds); keeping nothing (3 reds); reading the plot before the kept one (3
  reds); the unmutated copy 0 reds.
- `./batch-check.sh --pick` on 5573ef257 (main c98b6f1b9, 0.9.352, merged),
  on the laptop (the box ran SCH1-R11's ensemble): 14 picked, 16 run in
  1,728 s, exit 3, PowerPlanCheck 9 the only red, main's known red ("whole-order
  delivery obligation"). MainLineCheck, MapCheck, IslandRailCheck,
  QuayRailCheck, GatewayCheck, JunctionCheck, RailDrawCheck, TruckRouteCheck,
  PlanCheck, BridgeMapCheck, CrossingCheck, EarthTerrainCheck, IslandNetCheck
  and TimingCheck passed. 15 timing assertions soft on the laptop's load
  (MapCheck 12: the sidecar at 5 and 10 billion, screens and stamps;
  EarthTerrainCheck 2; PlanCheck 1), none of them the sidings'; the gate
  judges them on the box.
- The pick's review line: "needed - threading: AtomicLong, volatile in
  CityRuns.java". Those are the harness counters and the verify switch, as
  SPD1-L's: the counters are added once a search, the switch read once a
  search; the hints (`sidingBlocks`) are the city's own CityRuns', on the
  model thread like the rest of its fields.

## For the manual

Nothing a player sees changes: the sidings laid are the same, only found
faster. No section of the manual needs a change.
