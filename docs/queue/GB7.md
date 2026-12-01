# GB7 - the builders' heavy checks run on the gate box

Jerus, 2026-11-29, through the desk chat (about 20:40): "Yes". He wants the
builders' heavy checks run on the gate box instead of the laptop, so the
laptop's memory stops capping how many lanes run. He has decided not to buy RAM
for now, and revisits it only if lanes are still held for memory after this.
The row sits first because he asked for it in the next lane that frees.

## The evidence (2026-11-29)

- MemWatch's history for the day: in its 174 tight minutes (85% committed or
  more) an average of 45.8 GB committed of 52.6. Claude's sessions took 7.7,
  checks 6.4 (about three runs), the game 2.3 and Windows 8.4; the rest is
  other apps.
- The box at 20:14: 28 of 29 GB available, a load of 0.04, 1.3 s of memory
  stall in nine days. It is idle most of the time that builders wait for
  memory.

## What exists

`tools/gate-box.sh` already takes gates and dry runs (GB1), nightlies (GB2) and
ensembles (GB3), streams their output back and copies their files home, and
keeps its own locks and order. What still runs on the laptop:

- the builders' `batch-check.sh` runs: the suite, `--pick`, named harnesses;
- the long harnesses run directly (CentralBankCheck about 70 minutes,
  LongPlaytest, KeptCheck);
- the slices' harness runs.

## What to build

1. **`batch-check.sh` hands its run to the box,** as `ensemble.sh` does. The
   commit runs in a clone there, the output streams back, and the logs land in
   `target/checks/` as now. The exit codes are kept, 3 included, and the tags
   `[known]` and `[NEW]` are judged by the same repository approvals.
   - `--here` (or a name you choose) runs it on the laptop. `--fast`'s compile,
     maps and Stale may stay here, as they need no JVM to speak of; say which.
   - A working tree that is not committed: your design call. Either the run
     asks for a push first, or the diff and the untracked files go with it.
2. **The long harnesses go through the same door, by name,** with a limit that
   suits them (KeptCheck, LongPlaytest and CentralBankCheck need more than
   1,740 s on the laptop; take what they need on the box).
3. **The box's order.** Its own work first: gates, dry runs and nights are
   never held up, and a check yields to a gate's timing step the way an
   ensemble does, so the timing figures stay clean. Say where checks stand
   against ensembles, and how many run at once (several builders ask
   together), from the box's cores and memory. Measure it.
4. **Overflow and failure.** A full or unreachable box runs the check on the
   laptop, under the 85% rule (GB3's way), and says so ("notify me then run
   on laptop", Jerus, 2026-11-20). A dropped connection or a stopped caller
   stops the box's run too, and nothing is left behind.
5. **What differs there.** UI harnesses run under Monocle on the box, where
   the laptop may open a window. Played paths differ by ulps from the laptop's
   CPU. The gate judges on the box, so the box's answer is the one that counts;
   say in `docs/gatebox.md` what a builder should know.

## Jerus's two rules, which came while it was built (2026-11-29, the desk chat)

About 21:45: "Cause gatebox barely being used, but like preserving for gates
and ensembles aka when its free its available or if something going in next
5-10 minutes then no or idk". It goes over item 3 where the two differ:

- gates and ensembles come first on the box, and a check uses it only when it
  is free;
- no check starts there while a gate, dry run or ensemble is due in the next
  5 to 10 minutes: it runs on the laptop, under the 85% rule;
- a gate never waits on a check;
- the ways to weigh: (a) a short reservation, set ahead by whoever will start
  the work (one command to set it, one to clear it, expiring by itself); (b) a
  check starts only if its expected length fits before the next reserved start;
  (c) a gate that arrives anyway has the check yield its cores, or be stopped
  and run again on the laptop;
- the self-tests prove that a set reservation sends a check to the laptop, that
  an expired one does not, and that a gate arriving mid-check neither waits for
  it nor loses its timing figures; the notes say which way was taken at each.

About 22:00: "So wouldnt running as much as possible on gatebox when not busy
speed up even if laptop isnt ram bottlenecked?" Yes:

- the box is the default whenever it is free, for speed and not only memory;
- only a run too short to repay the push, fetch and compile stays on the
  laptop: the break-even is measured, and the threshold is a dial.

## What it has to prove

Through `*-selftest.sh` as `tools/` does, run by the pieces on both machines:

- each way in (`--fast`, `--pick`, a named harness, the suite) gives the same
  verdict and exit code from the box as from the laptop: green, known reds only
  (3), NEW reds (4), a build failure, a usage error;
- two checks from two worktrees at once, and a check beside a running gate, an
  ensemble and a night;
- a stopped or dropped caller leaves nothing on the box;
- a box that does not answer falls back here and says so;
- a real one: KeptCheck, CentralBankCheck and LongPlaytest by name, and a pick
  of 26, timed on both machines, with the laptop's committed % before, during
  and after.

Never weaken a check, and never change what a gate or an ensemble does.

## Then

- `docs/contract.md`'s rules for a builder's checks, `docs/gatebox.md`, the
  `CLAUDE.md` line on checks, and the builder prompts' wording (the
  orchestrator's own files; say what they should read).
- The orchestrator raises the lane cap by what the laptop frees.

## Order

- Next in the queue. Beside it: GB6 (the PC as the gate when the box is down)
  is a different question; leave it alone.
- `tools/` only, so no version and no ensemble. `tools/pick.sh` says whether a
  review is needed; a stranger's review runs at "mends at" whatever it says,
  since every batch leans on these scripts.
- The manual is not this batch's (docs/orchestrator.md).
