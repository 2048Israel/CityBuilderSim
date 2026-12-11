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

## Calls taken

- ★ **The margin stays 5%.** MARGIN-TEXT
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
  with it. Without it the first full gate after YS1 would go unjudged.
- A view class in the root (`HousingView`) counts as the model's: the rule
  errs to red, where `## cost` or a fresh reading answers.

## Checks

CHECKS-TEXT

## For the manual

Nothing: no player sees any of it.
