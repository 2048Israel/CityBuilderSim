# GB7 notes - the builders' heavy checks run on the gate box

Branch `batch/GB7` from origin/main `ede9a6184`; built 2026-11-29/30. Tools only: no version, no ensemble, no manual, and
no player sees it. Jerus's two rules, which came while it was built, are copied into `docs/queue/GB7.md`.

## 1. What was built

- **`tools/check-box.sh`** (new): the caller's half, which `batch-check.sh` calls with its names; the box's half (`--serve`);
  and `--reserve ID [MINUTES]` / `--release ID`.
- **`batch-check.sh`**: compiles, picks, and makes the approvals' record here as before, hands the suite, the pick or the names
  to the box, then runs the maps, Stale and the tree here. `--here` keeps the suite here. `--fast`, `--timing` and `--judge`
  always stay. A gate's run, a dry run's, a night's and the box's own (`CBS_GATE_RUN`, `CBS_SHIP_COPY`, `CBS_GATE_ON_BOX`,
  `--timing`) never go near the hand-off.
- **On the box** the branch's own `batch-check.sh` runs the same names with the laptop's record (`CBS_KNOWN_REDS`), so the tags
  and the exit code are one code's. It prints as it goes; its `target/checks` comes home.
- **`AllChecks`**: `-Dcbs.harness.seconds` lengthens a harness's limit, never shortens it. Only a builder's run sets it: 3,600 s
  on the box, 7,200 s here. A gate's harness keeps GF1's 1,740 s (`KnownRedsCheck`, section 6, three assertions).
- **`tools/gate-box.sh --heavy`**: one line, its own `heavy()` printed, for a check to give way to. Nothing else of it changed.
- **`tools/check-box-selftest.sh`**: the whole of it on a faked box, 59 cases on the laptop and 79 on the box (the flock and
  `/proc` ones).

## 2. The calls, and why (a star is one Jerus might make otherwise)

1. **Only the suite, pick or names goes.** The compile, the maps and Stale write the tree or need it, and the compile here
   tells a build failure in a minute without the box. So `--fast` is as before.
2. ★ **An uncommitted tree goes as it stands.** The tree becomes a commit on nobody's branch (a temporary index,
   `commit-tree`), and a thin pack of what main has not, bytes to kilobytes, goes down the ssh. Nothing is pushed to GitHub and
   nothing is asked of the builder, so a slice that commits nothing uses it too. The other way, push first, would have left
   every slice and every mutation on the laptop.
3. **The box's scripts travel with the run.** Nothing of a check needs a pushed commit or `~/cbs/tools`, so it works before and
   after a merge, and a worktree that has not merged this keeps the old way.
4. ★ **The order, (a): a reservation is a file a job's starter sets ahead.** `bash tools/check-box.sh --reserve ID [MINUTES]`
   (10 unless said) and `--release ID`; it ends by itself. While one stands no new check starts; a running one goes on until
   the job comes, which stops it anyway. One ID, one file, so two lanes' reservations do not undo each other. A job already
   there or waiting there needs none: the check sees it. A reservation lets its own batch's checks in, and with `now` after the
   minutes it stops those that run: the orchestrator's case of 2026-11-30 01:12, when a check of mine landed in KT2's quiet slot
   for timing readings, which no gate on the box spoke for. Without `now` a running check goes on (it loses nothing to a gate
   that has not come).
5. ★ **The order, (b): not taken.** A check does not start because its length would fit before a reserved start. His words are
   "if something going in next 5-10 minutes then no", and a job that comes early costs the check its work, so a fit saves
   little and adds a guess.
6. ★ **The order, (c): a check is stopped by what comes, not slowed.** Within about two seconds of a gate, dry run, night or
   ensemble starting or waiting there, the check's process group gets TERM, then KILL. It runs again, whole, on the laptop if
   that is under 85%, else on whichever is free first. Yielding cores (nice, or a stop and a continue) was weighed: an ensemble
   can do it, as its runs are measured in months, but a harness is timed by the wall and waits on FX latches with limits, so a
   paused one ends in reds nobody caused. And a gate's timing figures stay clean only with the box to itself.
7. ★ **Checks stand behind ensembles**, and one stops them, as his rule says "preserving for gates and ensembles".
8. **A gate never waits on a check.** A check holds none of the gates' locks, and its serve is `check-box.sh --serve`, which
   `heavy()` does not count: an ensemble from any branch, merged or not, never waits for one or is sent to the laptop by one.
9. **How many at once: see section 4.** A slot is a lock the kernel drops with its holder.
10. **Too short for the trip: see section 4.** The expected seconds are the box's own, from its last green run of each harness
    (`~/.cbs-check-times.tsv`); a harness it has not timed goes there. A short run goes too when the laptop is at 85% or more.
11. **A stopped or dropped caller.** The caller's side sends a line every two seconds while both its shell and `batch-check.sh`
    live; the end of it, or 60 s of silence, ends the run. A guard inside the run's own process group ends it if the serve is
    killed outright. The run's folder, its scratch included (`java.io.tmpdir`), goes with it; what a killed serve left is swept
    by the next check.
12. **No box answers:** the laptop under 85%, said on a line, and one mail to `jerus` an outage, not one a check
    (`~/.cbs-gate-box-down`, removed when it answers). Over 85% it waits for either and says so every ten minutes.
13. **Three goes with no verdict end the check red** (exit 1) instead of waiting for ever.
14. **JVM options** beyond main's data files: plain `-Dx=y` ones go along, anything else keeps the run here and says which.

## Where this stands (2026-11-30 03:25, before the laptop's restart at 05:00; taken out when the rest is written)

- The code, its self-test (59 of 59 here, 79 of 79 on the box) and the docs are in; main 0.9.229 (UX2) is merged.
- Left: `SLOTS` (measured by `target/measure.sh slots`: 1 to 5 checks of nine middle harnesses at once), the pick of 26 and the
  three long harnesses on the box (`pick`, `long`), then the table, `docs/gatebox.md`'s SLOTS_LINE, the ship file, the named
  harnesses (KnownRedsCheck, TimingCheck, StaleCheck), "mends at".
- Measured: the trip 15 s (BuildingDataCheck 15 s against 3.0 here; KnownRedsCheck 19 s twice against 21.4 and 24.3), so SHORT 5.
  The laptop's pick of 26 (27 harnesses with CardCheck's BuildCardCheck): 3,135 s at 79-85% committed, two reds of the laptop
  alone, KeptCheck 3,133 s (a policyRow not found under the pointer) and CopperRefiningCheck 2,045 s (a 28-minute limit of its
  own). To see: both green on the box.
