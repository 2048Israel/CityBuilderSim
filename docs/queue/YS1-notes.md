# YS1 - the cost check stops an unchanged batch at random: notes

Brief: `docs/queue/YS1.md`. Builder: Claude (Opus), headless, 2026-12-11.
Every figure is the gate box's (Ryzen 7 9850X3D, 8 cores, 16 threads), of
LongPlaytest's months 2000 to 2400.

## What was found

The brief's account holds. On one model (4,404,729 people, 7,299 rows), five
readings at gates and dry runs:

| run | month ms | yardstick ms | yardsticks |
|---|---|---|---|
| R3b-R GZgWneoF | 170.3 | 6.62 | 25.72 |
| R3b-R Ig60r7Sy (main, 0.9.313) | 180.5 | 7.10 | 25.41 |
| LN1 LwKzH4Pd | 162.7 | 5.60 | 29.04 |
| LN1 MVjwnjaM (main, 0.9.314) | 161.7 | 6.12 | 26.42 |
| LN2 pGQeNwtx | 162.1 | 5.81 | 27.92 |

The yardsticks spread 14.3%, the ms alone 11.6%: the figure meant to take the
load out of the month put more in than it took out.

**What moves it** (a probe in a scratch copy on the box, never shipped: eight
small kernels and the old yardstick timed in the same eleven LongPlaytests,
one alone, three at once, five at once, and two beside four loops of other
harnesses, which is a gate's load):

- *The number of samples.* Twenty in the window, each about 6 ms. Five runs
  side by side moved the month 1.6% (171.7 to 174.5 ms) and the old yardstick
  10.0% (6.15 to 6.77); single samples read 4.97 to 9.72 ms. The steadiest
  mix of new kernels, taken every month, spread 3.2% over the eleven runs;
  the same mix read every twentieth month, 8.6%.
- *The fresh 16 MB array.* Filled each time, its pages faulted in and zeroed
  by the kernel on the thread's clock.
- *The compiling.* One long method called 25 times is never compiled whole,
  only loop by loop as it runs. Of eleven JVMs one compiled the probe's
  array-fill loop to 3.12 ms where the ten others read 1.09 to 1.21, for its
  whole life: such a loop alone makes a yardstick of two lengths.
- *The box's load* (16 threads on 8 cores, one shared cache) is what it is
  there to cancel: the month read 148.7 ms alone and 176.5 beside a gate's
  load. Memory reads slow more than the month does (a slope of 0.50 of the
  month's log on theirs), arithmetic and calls less (1.20 and 2.61), so no one
  kind of work follows it; a third of each does (slope 1.00).

## What was built

1. **The yardstick's second edition** (`LongPlaytest.yardstick`, `Yard`): a
   third of its time each in reads at random over 16 MB, powers and
   logarithms, and calls to objects of three kinds, in small methods over
   ground made once outside the clock, taken before every month of the window
   (400 samples, 6.4 ms each) and for 100 months before it, untimed. About
   three seconds more of a LongPlaytest's 340. It reads and writes nothing of
   the game's.
2. **`tools/cost.sh`**: the log's line names its edition (`yardstick 2:`), a
   row of `docs/notes/cost.tsv` carries it in a thirteenth cell, and a gate is
   judged only against rows of its own edition. A row or line that names none
   is the first.
3. **The untouched model.** `ship.sh` hands `cost.sh` the paths the branch
   changes. Past the margin, a batch passes when none of them is run by a
   month, and the line says so. The rule (★): everything outside `src/` and
   `pom.xml` is free; under `src/`, only `ui/`, `tools/`, `*Check.java` and
   four named classes that show or start the game (`LaunchNote`, `Feedback`,
   `CityBuilderSim`, `AllChecks`). Any other class, the sectors, the
   resources and LongPlaytest itself count as the model's. The self-test
   asserts on the tree it runs in that no other class calls the four.
4. `docs/contract.md`'s rule says both; `cost-selftest.sh` and
   `ship-selftest.sh` gain the cases.

## The spread left

The second edition, the class shipped, on 0.9.316 (3,315,885 people, 473
rows), eleven LongPlaytests on the box under four loads, each green:

| load | month ms | yardstick ms | yardsticks |
|---|---|---|---|
| five at once (1-5) | 107.7 to 109.6 | 6.33 to 6.44 | 16.79 to 17.11 |
| a gate's load (2) | 108.4, 109.3 | 6.34, 6.40 | 17.08, 17.08 |
| three at once (3) | 98.5 to 100.0 | 5.94, 5.95 | 16.59 to 16.83 |
| alone | 93.3 | 5.61 | 16.64 |

The yardsticks spread 3.1% (16.59 to 17.11), a standard deviation of 1.06%
a reading, where the ms alone spread 17.5%: the load the yardstick is there
to cancel moved the month 17% and the figure 3%. The first edition spread
14.3% over five readings of one model at gates; its own probe here, 10% at
one load and 19% across them. Their mean is main's row in the ledger (104.8
ms, 16.91 yardsticks, yardstick 2).

## Calls taken

- ★ **The margin stays 5%** (`CBS_COST_MARGIN`'s default in `tools/cost.sh`,
  still a dial), from the spread left: one reading's deviation is 1.06%, so two
  readings of one model differ by about 1.5%, and 5% is more than three of
  those and 1.6 times the widest gap of the eleven. Noise stops a changed model
  about once in two thousand gates, if the readings are normal; 3% would stop
  one in forty, and a wider margin would let a real 5% rise through.
- ★ **The diff passes an untouched model, the claim is optional.** `model:
  untouched` under `## cost` is allowed and checked; it adds nothing the diff
  has not proved, so a batch without it is not stopped for leaving it out.
  Over a changed model it stays red, the file named; within the margin the
  line says the claim is not so.
- ★ **A row that passed as noise is marked `noise` and is no baseline**, or a
  high reading would hide the next batch's real rise.
- ★ **Judging ms and yardsticks together was not taken.** Both over the
  margin would pass all five readings above, and would also pass a real 10%
  rise measured on a quiet box after a baseline on a loaded one (the ms alone
  move 19% with the load).
- ★ **main's row in the new edition is measured here and put right under the
  ledger's header**, not at its end, where a gate's own row would conflict
  with it. Without it the first full gate after YS1 would go unjudged. SND1
  (0.9.317) shipped after it in the first yardstick at 18.75 against HL2's
  18.91 (-0.8%): the row of 0.9.316 is still a fair baseline.
- A view class in the root (`HousingView`) counts as the model's: the rule
  errs to red, where `## cost` or a fresh reading answers.

## Checks

- `tools/cost-selftest.sh`: 44 of 44, the YS1 cases among them: a noisy
  reading on an unchanged model passes and is marked `noise`, the next batch
  is judged past it; the same reading on a changed model stops, the file named
  (Game, a sector, LongPlaytest, a root view, a shown name under `sectors/`,
  `buildings.json`, `pom.xml`); a real rise stops; `model: untouched` over a
  changed model stops; a claim with no list of changes stops; a second
  edition's first row is recorded, not judged, and the next judged only
  against it; and on the tree it runs in, no class a month runs calls the four
  shown ones.
- `tools/ship-selftest.sh`: 252 of 252 on the laptop, its three new cases
  through a real merge: a changed model at +6% stops naming the file, an
  untouched one passes as noise, and the claim over a changed model stops.
  The first run found `cost.sh` adding its row on exit 5, which the undone
  merge left as an uncommitted change: a row now goes in only on 0.
- **LN2's kept run would pass.** Its checks (`cbs-gate-LN2-pGQeNwtx`, 27.92
  yardsticks against main's 26.42, +5.7%) through the new `cost.sh` with its
  own list of changes: exit 0, "over the margin, the model untouched (nothing
  the month runs is changed): noise, no baseline". `main`'s `cost.sh` on the
  same files: exit 5. The same reading with `HomeMarket.java` added to the
  list: exit 5, the file named. LN1's stopped dry run (`LwKzH4Pd`, 29.04
  against 25.41, +14.3%) passes the same way.
- The gate-load run above (17.08) against main's new row, `Game.java` in its
  list: +1.0%, exit 0, judged.
- LongPlaytest green in all eleven box runs; `./batch-check.sh --fast`:
  green (compiled, the maps regenerated, Stale 0 firm findings).
- YS1's own gate is not a full one (124 harnesses, not ALL), so `cost.sh`
  does not run at it; the first full gate after it is judged against main's
  row in yardstick 2.
- **The first dry run** (`cbs-gate-YS1-8eAsZBy1`, `--branch-gate`) stopped in
  `ship-selftest.sh` on the box, 206 of 262: its area sat in the box's `/tmp`,
  a 15 GB RAM disk with a quota, and its clones reached 12 GB there, so every
  case after about the 120th failed on "Disk quota exceeded". Mended at the
  orchestrator's word: the area never goes on a tmpfs (there it goes under
  `~/cbs/scratch`, 674 GB free), and a gate's red run on the box keeps
  `out.txt` and its `fail-N.txt` in the run's directory and removes the area.
  Proved by the area's lines and the selftest's end cut out and run on
  fixtures: on the box, TEMP unset and TEMP=/dev/shm both give
  `/home/jerus/cbs/scratch`, TEMP=/home/jerus stays; on the laptop TEMP stays;
  the end removes the area green, removes it red in a box gate with the two
  files kept, keeps it red elsewhere or with `CBS_SHIPTEST_KEEP=1`. The
  clones were not made to share objects (optional; `gate.sh` clones
  `--no-hardlinks`): not this batch's.
- **The second dry run** (`cbs-gate-YS1-KjYtsWIq`) ran its pick green; the
  area's mend held (the red run's `out.txt` and three `fail-N.txt` kept in the
  run's `ship-selftest/`, the area gone). It stopped at 259 of 262: three
  cases of a kept run on "box" (130, 131, 133) were judged against main's live
  ledger, where HL2's row (18.91, the first yardstick) had come with the
  merge, and the stub's 20.00 read +5.8%. The laptop's 252 of 252 ran before
  that merge, when main's box rows were above 20.00. Mended: the self-test
  writes its own ledger (a box row and a bench row at 20.00, yardstick 2, the
  stub's line naming it), the over-margin reading is 22.00 (+10%, off the
  margin's edge), and `CBS_COST_MARGIN` is unset with the gate's other
  variables. On the laptop the three cases and YS1's three pass on the mended
  tree (175 cases passed, none red, when the branch was marked ready; the
  run goes on). Main (SND1, SND1-F) merged after it, the maps regenerated,
  `--fast` green.
- **One in, one out:** `git diff --numstat origin/main` over `ship.sh`,
  `tools/` and `docs/contract.md`: +109 -45. The scripts and the rule
  +42 -28; the self-tests +67 -17, the cases the brief orders, the
  editions' two and the area's mend, new cases with no older ones they
  replace.

## For the manual

Nothing: no player sees any of it.
