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
