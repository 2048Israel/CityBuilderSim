# SSP1: the suite back under 20 minutes on the box - notes

Builder: Claude (Opus), headless, batch/SSP1 cut from origin/main d4fca9dc7.

## The requirement

`docs/queue/SSP1.md` (Jerus 12-09: "yes due what you recommended"), and Jerus's widening the same evening, through
the orchestrator, copied here whole:

> Jerus, 12-09 at about 23:30, on SSP1 and a suite budget: "ya send it". His words before that, on why a fixed cap
> is wrong: "the simulation as is is going to get larger, just if its taking way longer, then something is being
> done incorrectly, either double counting, or the game is too slow which is not allowed ... more information cannot
> be done in the same amount of compute endlessly, but no exponential".
>
> The rule is that cost may grow in proportion to content, never faster.
>
> The evidence, from the box's runs:
> - WG3, 11-22: 225 harnesses in 636 s, 2.8 s per harness.
> - LP1, 12-09: 312 harnesses in 4045 s, 13 s per harness.
> - Content grew 1.4x, time grew 6.4x, cost per harness grew 4.6x.
> - In proportion, the suite would take about 15 min. Something superlinear came in: city builds repeated, fixtures
>   run longer than their premise needs, or model work growing faster than the city (AP13's survey was one such).
>
> 1. **SSP1, its second job.** Besides getting the run under 20 min, find where the 4.6x per harness came from, and
>    say for each source whether it is real new simulation (proportional) or waste (double counting, repeated work,
>    superlinear code). Fix the waste. Set the baseline for the two numbers below.
> 2. **Standing rule, into docs/contract.md, from SSP1 on.** Every gate records two numbers in the batch's ship file:
>    - (a) the game's speed: the month cost of one fixed benchmark city (the same saved city, the same months, chosen
>      by SSP1, ideally a large played city like the AP13 slot-6 copy);
>    - (b) the suite's cost per harness.
>
>    If a batch raises either by more than about 5% (SSP1 sets the margin against the box's noise), its notes must
>    show the rise is real new simulation, roughly in proportion to what it adds. Otherwise it fixes the slowdown
>    before it ships. A slower game is not allowed, in Jerus's words.
> 3. **A weekly trend line.** Cost against content (the benchmark city's size, systems and sectors; the harness
>    count). Linear passes; a curve upward is flagged to Jerus by phone mail with the batches that bent it. MemWatch's
>    weekly export could carry it later; for now the orchestrator's records are enough.
>
> No fixed 20-minute cap: the 20 minutes is SSP1's target, and from then on the guard is proportionality.

The orchestrator's reading: (3) is the orchestrator's for now; SSP1 gives it the two baselines and the content
measures at ship. A process change: "one in, one out" applies to what SSP1 adds to the rules.

## Step 1: what the box's kept runs say (read before any box run)

The gate box keeps every run's `checks/times.tsv` (wall seconds per harness); 375 runs from 11-20 to 12-10 were
copied home and read (`target/ssp1/`, scratch).

- **The pool of 3 is full the whole run.** AllChecks runs `PARALLEL` = 3 harnesses at once on the box too (no
  `-Dcbs.parallel` there). WG3 (11-21, `cbs-gate-WG3-cM0qFfei`): 225 harnesses, the harnesses' own seconds sum to
  1,869 s, the run took 636 s (2.94 at once). LP1 (12-09, `cbs-gate-LP1-4wOzGQId`): 312 harnesses, 11,752 s summed,
  4,045 s (2.91 at once). So the run is the harnesses' summed seconds over three: the lever is that sum.
- **What grew, WG3 to LP1** (+9,883 s of summed harness seconds): the 88 harnesses new since WG3 are 7,591 s of it,
  nearly all display harnesses (KeptCheck 1,295, PanelPagesCheck 818, UiSteadyCheck 523, MoneyPagesCheck 457,
  FinancesPanelCheck 394, DrawnEdgeCheck 352, PolicyPagesCheck 313, MapHooksCheck 293, BooksPanelCheck 231,
  BorrowScreenCheck 222, ConstructionPageCheck 200, ChainPictureCheck 194, SectorPictureCheck 178, FrameCheck 160);
  the old ones grew 2,292 s (CentralBankCheck 316 -> 708, LongPlaytest 148 -> 326, SlopeCheck 60 -> 268,
  MonetaryCheck 9 -> 122, PriceLevelCheck 115 -> 209, CausesOfDeathCheck 18 -> 75).
- KeptCheck alone (1,195 s median over the last 15 runs) is a 20-minute run by itself: whatever the pool, the
  suite cannot finish under 20 minutes until KeptCheck does.

## Step 2: where the time goes (laptop profiles, scratch cities, one JVM)

- **NeedsBarCheck** (98 s on the box): 113 s wall, 84 s CPU on the laptop; it computes, it does not wait. JFR: 39% in
  Prism, 89% of that one node, `NGCanvas` (the map's canvas, redrawn while the boats and trains move); 24% model
  months (the playtest town it builds); 15% the interface's own code.
- **The month, KeptCheck's city** (`LongPlaytest.probeTodayCity`, the minimum wage at the going rate, played by
  `probePlay`; driver `SspMonth`, scratch): 124 ms a month to month 124, 118 at 224, 157 at 424, 156 at 624, 216 at
  724, 255 at 924, 334 at 1124, 534 at 1224 - while the people fell from 13,896 (month 724) to 7,084 (month 1224).
  The month's cost grows with the city's age, not its size. JFR by window: `HomeMarket.month` is 15% of a month in
  the first fifth and 48% in the last (about 18 ms to 257 ms a month); `markAsksDown` -> `gridFloor` -> `askAt` is
  18% of the last fifth's samples by itself.
- **The home market's cohorts** (probe `SspCohorts`): the listed cohorts number 120 at month 124, 1,060 at 624,
  27,809 at 924, 64,817 at 1124 and 143,312 at 1224, holding 864 homes between them; 127,622 of them hold under a
  thousandth of a home. A cohort leaves the map only when its homes are exactly 0 (`removeIf(!(homes > 0) && ...)`),
  and its key carries its ask, so each markdown step can split a row. WASTE, superlinear: see below.

## Step 3: the home market's rows - a bound measured, and taken out (REV-SSP1 1)

- **Why the rows grow.** Rows meet only at one ask (RES5). The markdown moves a seller's rows down the grid in step,
  JOIN_STEPS + 1 points apart at least, and a lot's sale takes a share of every row in it (pro rata), so a row never
  reaches 0 homes, and reaches the tick only after hundreds of months. A seller keeps one row for each spell of its
  homes unsold, and a city's sellers keep adding them: superlinear in the city's age, not its homes (864 homes in
  143,312 rows at month 1224).
- **The bound tried** (29a1fae38, reverted): past 8 rows a seller's row with the fewest homes joined the row asking
  nearest it, at that row's ask. KeptCheck's city at month 1224: 10,502 rows, 223 ms a month (main 491), and
  LongPlaytest's path moved (3.85 to 4.43 million people at 2,405). The stranger's review (REV-SSP1 1) found it
  moved prices: a ninth row lifted an old ask across any gap, and repeated meetings lost each home's lifetime
  markdown bound. A real listing book keeps each listing's agreed price (NAR's MLS handbook, 1.4 and 1.7-1.8).
- **A price-keeping bound, measured** (scratch, laptop, KeptCheck's city to month 1224, probe `SspCohorts2`): rows
  met only where every home stays within JOIN_STEPS of its own schedule, each row's least and most steps under it
  tracked. 30,911 meetings in all, but 463,735 seller-months could not get under 8 rows; rows at 1224: 77,557 (no
  bound 143,312; the price-moving bound 10,502); the month 702 ms (no bound 491; 223), the laptop's load not held
  the same. Nearly every meeting moves a home JOIN_STEPS + 1 points at least, past its bound, so a bound that keeps
  prices keeps nearly none of the speed.
- **Taken out** (the orchestrator's call, 12-10 03:15): HomeMarket and RES5Check are main's again but for the held
  asks (Step 4), LongPlaytest's path is main's (the traces, Step 4), and no ensemble is owed. The cause goes to its
  own batch (the ship file's `## queued`): a lot's sale takes whole rows, oldest first, as a listing service sells
  whole listings, so a row sold empties and leaves; every price kept to the bit, with its own 80.

## Step 4: the month by phase, and two lookups mended

- **By phase, on the bound's tree** (measured before the bound came out; JFR, KeptCheck's city on the laptop, months
  19 to 1,224, 12,494 samples; driver
  `SspMonth`): the demographics 23.8% (`carryTheFlows` 10.3%, half of it the housing census's projection, a quote by
  design), the home market 20.5% (`householdBuyers` 9.1, `intakeDefaults` 4.1, `markAsksDown` 2.8, `closeMonth`
  2.2), the households' accounts 15.0%, private investment 9.9%, the bond market 6.1%. By age: 197 ms a month to
  month 124, 238 to 724 (16,198 people), 264 to 1,224 (8,528): with the rows bounded the month followed the city's
  size, not its age. Without it the home market is the rest of the month's growth (Step 3), its own batch's.
- **Waste mended, no figure moved** (the eight default traces compared below):
  - `HousingMarket.rentFor` scanned every lease for every cell, three or four times a month: cells times leases,
    4.5% of the month. It reads an index of the lease list now, built once per list (a list is never changed in
    place), the same bills summed in the same order.
  - `HomeMarket.askAt` worked out `StrictMath.pow` for every grid point `gridFloor()` walks: 2.2%. The points are
    held for a tick and markdown now, each the same expression's value.
- **The traces**: LongPlaytest's 2,400 months with `-Dplaytest.trace`, main 0.9.310 against the batch with the
  bound out, both on the laptop with the world and the Earth named (12-10): all eight byte-identical
  (bank 896,923 bytes, bonds 5,364,728, borrow 2,386, build 683,064, house 958,059, labour 780,565, month 941,299,
  pop 447,511; `cmp`), both runs every check passed, 3,439,258 people at month 2,405 in both (the box's
  run of main reaches 3,854,192: the two machines' paths part, as KeptCheck's do). No ensemble is owed.
- **Real content, left**: `BondFaces` lookups (4.9%), a binary search for each holding a household reads, growing
  with the bonds held times the cells; the housing census's projection.

## Step 5: the quiet box, main 0.9.310's whole suite (12-10, 04:01-05:12 UTC)

`AllChecks` on main 00f7c366a in a scratch clone on the gate box, nothing else running: 319 harnesses (the nightly 15
with them) in 4,236 s; the harnesses' own seconds sum to 12,135 s (38.0 a harness), their JVMs' CPU to 23,784 s
(a sampler reading `/proc` every 2 s; a JVM a harness starts counts as the harness's). The gate's set, the nightly
15 left out: 304 harnesses, 9,784 s summed (32.2 a harness), the longest PanelPagesCheck's 818 s.

- **The box is two-thirds idle.** vmstat every 5 s: user and system CPU 38% on average, 80% or more in 10% of the
  samples, under 50% in 70%. `AllChecks`' CPU guard held a start 122 times (82-92% for a moment, a JVM's
  start compiling). The pool is 3 (`PARALLEL`, no `-Dcbs.parallel` on the box).
- **The display harnesses wait.** 55 harnesses used under one CPU over their wall: 4,500 s of wall, 1,833 s of
  it on no CPU at all. PanelPagesCheck 818 s wall and 325 s CPU, UiSteadyCheck 524 and 224, FinancesPanelCheck 393
  and 227, ConstructionPageCheck 200 and 122, FrameCheck 160 and 85, NeedsBarCheck 99 and 45. Their benches sleep a
  fixed time on every page: `SteadyBench.ARRIVE_MS` 1,500 ms an opening, `PagePictures.SETTLE_MS` 400 ms a page and
  `MAP_SETTLE_MS` 4,000 a map page, `FrameBench.ARRIVE_MS` 600.
- **JVMs started for one harness**: PriceLevelCheck starts 42 of its own (a price-level door read once a JVM), 222 s
  of wall and 1,091 s of CPU; CopperRefiningCheck a LongPlaytest (nightly).
- **The table**, every harness's wall, CPU and where its CPU went: `docs/queue/SSP1-table.md`.
- **Where the CPU went** (JFR on every harness, each harness's CPU shared out by its samples): playing model months
  69% (16,456 s), the rest of the model 8%, founding cities 7%, Prism's drawing 5%, JavaFX layout 4%, the
  interface's own code 4%, saves 2%, the map's canvas 2%. The gate's set: 12,738 s of CPU in months, spread over a
  long tail of fixture cities (PriceLevelCheck 933 s in its 42 JVMs, CentralBankCheck 911, LongPlaytest 505,
  SlopeCheck 382, ChainPictureCheck 326, SectorPictureCheck 316, MonetaryCheck 240, ReloadCheck 199...).
- **What the waiting harnesses wait on** (JFR's sleeps and parks of the harness's own thread): `FrameBench.act`'s
  `Thread.sleep(ARRIVE_MS)`, 600 ms after every press, is 626 s of PanelPagesCheck, 304 of FinancesPanelCheck, 280
  of DrawnEdgeCheck, 169 of PolicyPagesCheck, 151 of ConstructionPageCheck, 112 of FrameCheck, 92 of AlertsCheck,
  77 of NeedsBarCheck: 1,900 s over the suite. `FrameBench.settle`'s three 40 ms sleeps a press 400 s more;
  `SteadyBench.open`'s 1,500 ms an opening 315 s and its settle 129; BorrowBench 166, OpeningBench 110, MapBench 101,
  PolicyBench 59. About 3,000 s of the gate's 9,784 are a bench asleep.

## Step 6: the month's cost, the gate's benchmark (`LongPlaytest`, months 2,000-2,400, the model thread's CPU)

- **The box's noise** (the batch at dbc6b3f9d, 12-10): three at once 184.8, 183.8 and 183.6 ms a month (0.7% apart),
  alone 168.8. Load alone moves the figure 9%: the cores' clock and caches, not the game.
- **Main against the batch** (both at once, the same load): main 0.9.310 138.9 ms a month, its city at month 2,405
  3,854,192 people, 1,582 home-market rows; the batch with the rent index and the held asks 165.5 ms, 4,429,078
  people, 1,310 rows. LongPlaytest's city never ran away (main's 1,582 rows against KeptCheck's city's 143,312): the
  bound moved its path instead, 15% more people at 2,405 for 19% more month. With the bound out (Step 3) the path is
  main's again.
- **The yardstick** (`LongPlaytest.yardstick`, the batch with the lookups, 12-10 05:20-05:40 UTC): a fixed piece of
  the month's kind of work (a hash map of boxed keys, an int array read at random past the caches, powers and
  logarithms), timed by the same thread clock every 20th month of the window, its JIT warmed by five untimed before.
  Three at once: 174.9, 171.0 and 172.1 ms a month, 30.90, 30.25 and 30.68 yardsticks; alone: 160.2 ms, 31.60
  yardsticks. Load moved the ms 7.8% and the yardsticks 3.1% (the other way: the yardstick, all memory, slows a
  little more than the month). So the gate records both and judges the yardsticks (`tools/cost.sh`), margin 5%:
  past the 3% the load makes, under the 9% the ms alone would need.
- **The box's baseline** (12-10 03:17-03:22, the orchestrator's go): main 0.9.310 (00f7c366a) with only this
  LongPlaytest, alone on the quiet box: 24.98 yardsticks a month (the yardstick 5.46 ms), 136.3 ms, at 3,854,192
  people, 25 sectors, 1,582 home-market rows; LongPlaytest all passed. It is `docs/notes/cost.tsv`'s first row, with
  the gate set's 304 harnesses and 9,784 s summed of the same quiet box (Step 5; its wall, 4,236 s, was the whole
  suite's with the nightly set, not a gate's, so it is left out).
- **The stranger's review mended** (REV-SSP1 3-5; `tools/cost-selftest.sh` 23 cases, 20 of them red on the reviewed
  cost.sh): every figure must be there and a number, or the gate stops (exit 4, and ship.sh stops on any exit but
  0: `tools/ship-selftest.sh`'s stub prints the figures, a full gate says its cost, and one without them stops,
  247 of 247); a `## cost` must carry
  `rise: N yardsticks` and `content: N yardsticks`, the content over 0 (an empty one or words alone exempt
  nothing); and each row names its machine, judged only against that machine's last row, a machine's first row
  recorded and not judged, said so.
- **Its re-check mended: the machine is sealed where the run is measured.** cost.sh read the machine where the gate
  published, so a box run copied to the laptop (gate-box.sh) and reused there (gate-reuse.sh) would have been
  recorded, and judged, as the laptop's. Now AllChecks writes `target/checks/measured-on.txt` beside times.tsv
  (`CBS_COST_MACHINE`, else `box` where gate-box.sh sets `CBS_GATE_ON_BOX`, else `laptop`); it travels with the
  kept checks (gate-reuse.sh copies the folder, hash-bound), and cost.sh reads only it: none, or not one name, and
  the gate stops (exit 4). cost-selftest 27 cases, both ways among them (a box seal published off the box is the
  box's; a laptop seal published under `CBS_GATE_ON_BOX` and `CBS_COST_MACHINE=box` is the laptop's), 19 red on
  e69bd6ff8's cost.sh. ship-selftest: a kept run measured as the box's and reused here says `cost: on box:` and not
  the laptop's; refused and rerun, `cost: on laptop:` (249 of 249 on the laptop, 12-10 07:41-09:10).

## Step 7: the box's pool at 5 (the orchestrator's yes, 12-10 01:45, on three conditions)

`AllChecks.BOX_PARALLEL` = 5 wherever `tools/gate-box.sh` sets `CBS_GATE_ON_BOX` (its gates, nightlies and the
builders' checks it runs); a `-Dcbs.parallel` still wins (the laptop's fallback passes 1), the laptop keeps
`PARALLEL` 3, and `parallel()`'s cap of half the cores (8 on the box) stands.

1. **The timing harnesses do not judge under the pool's load.** A gate's suite runs timing soft
   (`batch-check.sh`: `-Dcbs.timing=soft` on every run but `--timing`, "GR1: only --timing judges speed"): a timing
   assertion past its margin prints `SOFT, not counted` and fails nothing. The hard run, `--timing` (the nightly's on
   main), sets `parallel()` to 1 (`timingOnly`, and `!Timing.soft()`): one at a time, whatever the pool. No harness
   times itself outside `Timing` (every `*Check` reading `nanoTime` or `currentTimeMillis` without `Timing.` read
   for an assertion on it: none; they print their seconds). The month cost's own load is the yardstick's to cancel
   (Step 6); at 5 it is measured in the dry run below.
2. **The box's peak memory at 5**: (the dry run's, sampled every 5 s; to come).
3. **The dry run at 5 carries main's reds and no new one**: (to come).

## Step 8: the benches read a page once it is still (`ui/Arrival.java`)

- **What it waits on.** After a press (`FrameBench.act`, `BorrowBench` through `FrameBench.arrive()`) or an opening
  (`SteadyBench.open`), looks 40 ms apart. The page's work must be back first: no job handed to the interface's
  workers still to be done (`MapView.Worker.open()`, counted as each job is handed in and as it ends: `city-map`,
  `land-quote`, `land-drafts`, `founding-card`, `founding-globe`, `rankings-saved-cities`), no planet's picture
  being made (`GlobePicture.making()`), and the map, when it is on show, lacking nothing of its view
  (`MapView.viewSettled()`). Then two looks in a row must find no animation playing (the toolkit's pulse receivers:
  every Timeline and Transition while it plays) and the window's nodes, places, sizes, shows and words as they were.
  Once the work is back the old wait, `ARRIVE_MS` (600 a press, 1,500 an opening), is the most: an animation that
  plays on (a caret's blink) is read then, as before. Work not back by `Arrival.LIMIT_MS` (30 s) fails the bench,
  naming what is out; it never hangs one.
- **REV-SSP1 2, mended.** The first version took a worker for idle unless its thread was RUNNABLE, so a job waiting
  inside one (EarthData's read waits) counted as none, and the map passed on an unmoved frame count while its view
  still lacked pictures. Now the jobs themselves are counted and the map must be settled. FrameCheck 15 proves it: a
  worker's job held 1,000 ms, its thread WAITING, holds the wait past its 300 ms most, and the page read then has
  the job's word, not the one before; a job that never comes back fails the wait at a 2,000 ms limit, saying "1 job
  of the interface's workers still out". With `Arrival.out()` blind to the jobs (`long jobs = 0`, a scratch overlay
  of the class), the section's three lines go red and no other (the wait ended at 123 ms on the old word; no throw).
- **Its re-check mended: a job counts until its reply is on the page.** The count went down on the worker as the job
  ended, while its reply (and any job the reply hands in: RankingsScreen's read asked again, FoundingScreen's) still
  waited on the FX thread; and the wait read the count after its look at the page, so a job ending between the two
  left the old page taken for arrived. Now `MapView.Worker.afterExecute()` counts the job down on the FX thread,
  queued behind its replies (runLater keeps its order), and the wait reads the count, the planet's picture and the
  page in one FX snapshot; a picture counts until a look after it was made (`GlobePicture.made()`, a counter: the
  model takes no JavaFX). FrameCheck 15's new case: a job whose reply, queued behind a busy FX thread (300 ms),
  hands in a second job (500 ms) holds the wait to 1,839 ms (at least 1,500), the page read with the second job's
  word; the limit case now 5,000 ms. With the count taken down on the worker (a scratch overlay of MapView's
  classes), exactly those two lines go red (the wait ended at 1,304 ms on the old word) and no other.
- **Its third look mended: a picture's end is one step.** The maker took its id off MAKING, let go of the lock, and
  only then counted the picture made, so a look queued ahead of the picture's reply could find nothing making and
  the count unmoved. Now both happen under the lock in one step (`GlobePicture.prepare(id, ...)`, prepare()'s making
  for any id, the Earth's path through it unchanged: MapWaitCheck all 329 OK, its real picture made). FrameCheck 15's
  picture case makes one without the Earth, its maker paused 600 ms once done while a look queued behind a busy FX
  thread runs, its reply handing in a job: the wait held to 1,845 ms, the page read with the job's word. With the
  count moved after the unlock and the pause between the two (a scratch overlay of the class), exactly its two lines
  go red (1,303 ms, the old word) and no other.
- **The dry run's one red, mended: order, not the clock** (the box, pool 5, 12-10 10:21-11:03; TimingCheck 6a: no
  `*Check` compares a figure with a `_MS` dial but through Timing). Section 15 compared each wait's ms with `HELD_MS`.
  The early arrival is a matter of order (the wait ended before the reply), so each wait now has two lines: the
  page's word as it ended, put only by the work's last reply, and that reply's tick before the wait's end, both
  taken from one counter (`FrameBench.Wait`); the ms are said, not compared. On the laptop: FrameCheck all OK
  (ticks 1<2, 3<4, 5<6; 1,002, 1,808 and 1,840 ms), TimingCheck all passed. Shown red again: the count taken down
  on the worker turns exactly the chained case's two lines red (its reply at tick 0, not yet, when the wait ended at
  tick 3, after 1,302 ms, the old word read), and MADE advanced after the unlock exactly the picture case's (the
  same, the end at tick 5). One run of eight on the laptop today had section 12's W-held pan red (the view
  unmoved). The red is older than SSP1: MapView lets go of the held keys whenever the window lacks focus
  (`ui/MapView.java:3830`), and UX4's notes (line 109) and UX22's (line 68) record it. But `FrameBench.keyDown` goes
  through `act()`, so through this batch's wait (Arrival), and SSP1 may expose it more or less often; the next run and
  the box's dry run passing it do not prove the attribution either way.
- **Measured on the laptop** (each wait counted by a scratch copy of the class, the world and the Earth named;
  every run 0 FAIL and the same lines as with the fixed wait):

  | harness | waits | ended still | at, on average | to the old wait | work out, longest | wall |
  |---|---:|---:|---:|---:|---|---:|
  | FrameCheck | 189 | 167 | 211 ms (of 600) | 21, and 1 thrown | section 15's job, to its limit | 120 s (box, main: 160) |
  | UiSteadyCheck | 254 | 254 | 154 ms (of 1,500 or 600) | 0 | 433 ms, the map's view | 258 s (box, main: 524) |
  | BorrowScreenCheck | 114 | 105 | 141 ms (of 600) | 9 | 904 ms, the map's view | 186 s (box, main: 225) |
  | NeedsBarCheck | 129 | 128 | 135 ms | 1 | 733 ms, the map's view | 54 s against 116 with the fixed wait |

  No look found a planet's picture being made; the workers' jobs were out only in FrameCheck (74 looks, section 15's
  among them). The waits that run to the old one are an animation still playing (a dial's arc, a fade), which the
  read would have met there as before. `LIMIT_MS` is over thirty times the longest work out (904 ms). Left as they
  were: `OpeningBench` (150 ms), `MapBench` (its timed windows), `PagePictures` (pictures, not the suite), and the
  label click LP4 added to `KeptBench` (a fixed `FrameBench.ARRIVE_MS`, merged with main 0.9.311: it waits as it
  did, its harness KeptCheck's to time).

## Step 9: one in, one out (`git diff --numstat origin/main`, the process files)

Added 224 (tools/cost.sh 58, tools/cost-selftest.sh 84, ship.sh 20, AllChecks 20, the contract 13, ship-selftest 11,
CLAUDE.md 1, wait-selftest 2, wait.sh 15 of a rewritten block); removed 109: wait.sh's `--ship`/`--skip` mode (44
lines) and its self-test cases (46, and 3 in ship-selftest), unused since OB1 took it out of the orchestrator's day
(11-21); batch-check.sh's `KNOWN_FROM`, set and never read (2); the contract's GF1-GR2 ungated merge (2) and
`AllChecks.COMMIT_PCT`, gone since 0a54961df (contract 1). Before the review it stood 148 in; REV-SSP1 3-5's mends
(no figures, no gate; a `## cost` that measures; a baseline per machine) and their 23 proofs are most of the 90 past
even, with the contract's cost rule and cost.sh's header each cut to say it once (13 fewer); its re-check's seal of
the measuring machine (AllChecks 8, cost.sh 2, its 4 new cases and ship-selftest's 3) is most of the 26 since. A subagent's survey found 118 candidate lines;
the rest were the same rule said twice across contract.md, orchestrator.md and CLAUDE.md, left for the orchestrator's
own pass (orchestrator.md is its), and the cloud workbench's JVM lock in batch-check.sh and ensemble.sh, which a cloud
session may still take. Counting what names each script and double-click finds no other unused one but
`Trace scroll.bat`, Jerus's own. 224 in, 109 out: the orchestrator's call.

## Step 10: the 4.6x a harness, source by source

WG3 (11-21) to LP1 (12-09), on the box: summed harness seconds 1,869 to 11,752 (8.3 to 37.7 a harness, 4.5x), the
wall 636 to 4,045 s at three at once throughout.

1. **88 new harnesses, 7,591 s: real new checking, with waste inside.** Nearly all display harnesses (Step 1), whose
   benches slept a fixed time on every page: about 2,200 s of main 0.9.310's gate set (FrameBench's 600 ms a press,
   SteadyBench's 1,500 an opening), and FrameBench's settle about 400 more. WASTE, mended by Arrival (Step 8): the
   waits end at 140-190 ms where the page is still. The rest is the interface drawn and laid out (render, layout,
   canvas, the interface's code: 19% of the suite's CPU), proportional to the screens checked.
2. **The month dearer with a city's age: superlinear WASTE, its own batch's.** The home market's rows (Steps 2-3):
   KeptCheck's city at month 1,224 534 ms a month, 143,312 rows for 864 homes; every played fixture pays it in
   proportion to its age, KeptCheck (1,195 s, 72% months) most. A bound cut it to 236 ms but moved prices; one that
   keeps them keeps none of the speed, so the cause, a lot's sale taking a share of every row, is queued (Step 3).
3. **Two lookups: WASTE, mended** (Step 4): rents by cell (4.5% of a month) and the asks' grid (2.2%).
4. **Old harnesses grew 2,292 s: mostly real content.** Their fixtures play the month, and the month carries what
   came since (sectors, banks, the bond market, the housing census): CentralBankCheck 316 to 708, LongPlaytest 148
   to 326, SlopeCheck 60 to 268. What could be measured of it: the month by phase (Step 4) is spread across the
   systems, no one of them superlinear but the home market's rows; `BondFaces` (4.9%) grows with bonds held times
   cells, real. WG3's month was not recorded, so how much of the 2,292 s is the month's own growth and how much
   longer fixtures cannot be split; from SSP1 the ledger records it.
5. **The box two-thirds idle: the run's wall, not its cost.** At three at once the quiet box averaged 38% busy
   (Step 5); five at once (Step 7) takes the idle, and the cost a harness is unchanged by it.

## The calls I made

- The benchmark city is LongPlaytest's own (months 2,000 to 2,400 of its default run), not a saved player's city
  (the requirement's "ideally ... the AP13 slot-6 copy"): it is in the tree, seeded, played by every gate already,
  needs no save the box does not have, and its city is large (3.85 million people on main at 2,405). Its cost is
  the model thread's CPU, not the wall, and it is judged in yardsticks (Step 6).
- The margin is 5%, in yardsticks: the load moved them 3.1%, the ms 7.8%.
- Seconds a harness is recorded and never judged by the gate: the box swings a harness -7% to +13% run to run,
  and the pool's size moves the summed seconds too. The orchestrator's weekly trend reads it.
- The bound went (Step 3, the orchestrator's call on the review): the path is main's, no ensemble is owed, and the
  rows' cause is its own batch, whole rows sold oldest first, measured against its own 80.
- The box's baseline is main 0.9.310's own month in yardsticks, measured alone on the quiet box (Step 6), not the
  batch's: the first gate on the box is judged against main.

## For the manual (not this batch's to publish; for the next edition)

- **The game's speed is a rule.** Every full gate records the month's cost of one fixed city (LongPlaytest's months
  2,000 to 2,400) and the suite's seconds a harness, in `docs/notes/cost.tsv`, each machine against its own; a
  month dearer than main's by more than 5%, in yardsticks, stops the gate unless the batch measures it as new
  simulation in proportion (Jerus, 12-09: "a slower game is not allowed"), and a gate without the figures does not
  publish.
