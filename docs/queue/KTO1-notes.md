# KTO1: a harness out of memory ends at once

The requirement is KTO1's row in `QUEUE.md`. Built on 6a6fedd37 (0.9.229); origin/main 8f78eaac8 (0.9.233, UX3) merged.
The harness runner, its harness, and the nightly's timing. Versioned because two reviewed batches ship with it, by the
orchestrator's mail of 2026-11-30, in one dry run and one gate: CRL1 (4b8942f62) and SW1 (e7fb226a0). Their own
accounts are `CRL1-notes.md` and `SW1-notes.md`; the counts and checks below are KTO1's alone.

## 1. What was found

The evidence is the box's `~/cbs/evidence/nightly-1130/KeptTimingCheck.log` and its
`~/.cbs-timing/gatebox/2026-11-30-ca3527fc8-V4Zgh2M5` (the night's figures and the pair's six runs, kept).

- KeptTimingCheck's FX thread ran out of 2 GB in section 68, the fund's Activity. The main thread died of it
  (`ExecutionException: OutOfMemoryError`); the FX thread outlived its own, so the JVM hung to `HARNESS_SECONDS`.
- The Sectors line is measured BEFORE that section, so each hung run still wrote its figure. `timing_run` took "a summary and
  some figures" for a whole run, so the pair read a dead harness as a measurement. Of the pair's six runs the three batch
  sides hung (18 lines each, against 29) and the three main sides ended by themselves. So "incomplete" cannot mean "no
  figure of the line"; it has to mean "the harness did not end by itself".
- The same held for the night's own hard run: the lines KeptTimingCheck never came to were judged by nobody, and nothing
  counted. A night with no SLOWER line would have replaced the baseline with the short one.
- **The trap in the flag.** With `-XX:+ExitOnOutOfMemoryError` the JVM prints one line, `Terminating due to
  java.lang.OutOfMemoryError: Java heap space`, and no stack. `AllChecks.FAILING` did not match it. A harness with a known
  red printed before it (KeptTimingCheck's Sectors line is one whenever it is recorded) would have had its exit 3 covered by
  that known red, and the out-of-memory would have been judged **known red only**. The mutation in section 3 shows it.

## 2. What changed

- `AllChecks.command`: `-XX:+ExitOnOutOfMemoryError`, for every harness JVM. `AllChecks.FAILING` reads the JVM's line, so it
  is a red of its own and keeps the exit NEW with it.
- `KnownRedsCheck` section 9 (it belongs there, not in ObservationCheck: section 6 is the time limit's, with the child
  fixtures and the judges beside it; ObservationCheck's `waitForHarness` is only how it runs its own fixture). The fixture
  prints a known red, then its main ends and a thread that outlives its error fills a 64 MB heap: 2026-11-30's shape.
  Without the option it outlives the error and hangs until its limit; as AllChecks starts it, it ends by itself within
  30 s with exit 3, its failing lines name the error, the known red covers neither the error nor the exit, and the shell's
  judge says NEW (exit 4) with the error in its lines. The child starts that were written three times are one `child()`.
- `tools/nightly-timing.sh`:
  - `timing_unfinished` reads the run's `times.tsv` and logs: a red harness ended by itself when its own closing count
    is the last word, with no time limit and no heap's end after it. It names the harness, why, and the section. `CLOSING`
    holds every shape the harnesses print: `N FAILED`, `Name: N FAILED of T`, ReplayCheck's `Name: N failure(s)`,
    `Name: N failures`, GlobeCheck's `N check(s) failed.` (and without the dot), `P passed, N FAILED`; N is at least 1.
    The first build missed GlobeCheck's, which REV-KTO1 found: my survey had looked for "FAILED" only, and GlobeCheck has
    two closings. The selftest now takes the closings from the sources of `Timing.HARNESSES`, so a new one is red there.
  - `timing_run` returns 2 for figures with an unfinished harness, kept in `unfinished` beside them. Its own look for a
    summary went: the common judge exits 0, 3 or 4 only of a whole log with at least one harness (`KnownReds`, since GR2).
  - `timing_pair` stops at its first incomplete side and says `INCOMPLETE: round 1, batch side, KeptTimingCheck at <commit>:
    KeptTimingCheck: FAIL: timed out after 1740 s, in --- 68: ... ---`. A side is incomplete when its run did not happen, its
    harness did not end by itself, or the pair's own judge finds no figure of the line in it. It returns 2, so
    `nightly_timing` counts it incomplete, never SLOWER, and goes on to the next miss, as it did.
  - `timing_search` says which pair stopped it at the two places it said nothing.
  - The night's own run with an unfinished harness counts it incomplete and leaves the baseline (call 2).
- `tools/nightly-selftest.sh`: the pair at run 2, 3 and 6 (at 6 both sides already have the figures for a verdict), a side
  without the line, a side that never ran; every shape of a closing count and what is not one; each timing harness's own
  closings; the production `timing_run` on a stub suite with every kind of end, GlobeCheck's red among them; the night going
  on to the next miss; the night's own unfinished harness. Its pair judging is now the production `timing_judge`, not a copy.

## 3. What the checks showed

- KnownRedsCheck green (22.5 s here, section 9 with it), ObservationCheck and TimingCheck green (TimingCheck holds what
  `AllChecks.command` carries), `./batch-check.sh --fast` clean before and after the merge. `nightly-selftest.sh` OK in
  Git Bash's sh and in dash, the box's sh.
- Mutations of KnownRedsCheck, AllChecks alone changed: without the flag, "ends itself", "name the error" and "the shell's
  judge names it NEW" red; without the pattern, "name the error", "covers neither" and "the shell's judge" red.
- Mutations of `nightly-timing.sh`, each red in the selftest: an unfinished run reads whole; the pair ignores an unfinished
  side; a side without the line goes on; the night's own run not counted; the heap's line not read; an incomplete pair not
  counted. After the review: GlobeCheck's shape gone, ReplayCheck's gone, a count of 0 read as a count, no count read.
- `timing_unfinished` on the box's own log of 2026-11-30: `KeptTimingCheck: FAIL: timed out after 1740 s, in --- 68: what
  the kept month on the fund's Activity costs ---`.
- The figures' trace cannot move: the diff's game classes are AllChecks and KnownRedsCheck, which no model class names; no
  ensemble.
- The pick is ALL (AllChecks, and CRL1's pom.xml). The joint dry run, `cbs-gate-KTO1-Cthfud8M` on the gate box at a84db9420 on
  main 8f78eaac8: exit 0, 1,663 s, 17 harnesses known red only, nothing unnamed. On the merge here: `--fast`, KnownRedsCheck,
  CreditsCheck, PackagingCheck, WaterStaffCheck and the nightly's selftest green.

## 4. The other JVMs that run a harness

| where | the flag | why |
|---|---|---|
| `batch-check.sh`, `--timing` too, `Batch check.bat`, the gate, the nightly's tier | has it | they start `AllChecks`, which starts each harness |
| `AllChecks`' own JVM | no | its pool's threads are daemons and an error in one reaches its main thread, which ends it |
| DeterminismCheck, PriceLevelCheck, TimingCheck, ObservationCheck children | have it | `AllChecks.command` |
| LongPlaytest in the suite | has it | the row says each harness JVM; see call 1 |
| LongPlaytest by itself (`tools/nightly.sh`, a builder's own run) | no | it plays on its main thread, whose `catch (Throwable)` prints the month and the stack, flags "the simulation threw", goes on to the report and ends by `System.exit`; the save writer catches its own. Nothing to hang, and the flag would trade the month, the stack and the findings for one line |
| the ensemble (`tools/ensemble/ensemble.sh`) | no | `Ensemble` catches it the same way, writes the THREW row and the DONE line `score.py` reads; with the flag the run would be NO DONE |
| CopperRefiningCheck section 11's child (its own command) | no | a LongPlaytest that reports and ends, under a 28-minute limit; the section reads its findings |
| one harness run from NetBeans or a bare `java` | no | nobody's queue waits on it |

Nothing is queued from this.

## 5. The calls

1. ★ The suite's LongPlaytest has the flag too, as the row says, though it loses the month and the stack of an
   out-of-memory in the play: it stays red, naming the error, and a bare run gives the stack. The same for the harnesses that
   catch `Throwable` as a FAIL line: the log now ends with the JVM's line under the section it was in.
2. ★ The night's own hard run counts an unfinished harness incomplete and leaves the baseline. The row names only the pair,
   but the two share the rule and the function, and without it the sooner end would leave "0 incomplete" over lines nobody
   measured. It only makes a night stricter; the figures of the harnesses that ended are judged as before.
3. ★ An incomplete side is never retried. A pair of a harness that never ends costs its sides up to the first dead one (two
   runs at most on 2026-11-30's shape, main first), not six.
4. The exit is asserted as the JVM's own 3: it tells the end from a time limit's 1.
5. A verdict of SLOWER whose later search meets an incomplete pair stays SLOWER (its own pair was whole), its attribution
   incomplete, as an inconclusive search was.

## 6. One in, one out

`git diff --numstat origin/main`, without the generated docs, the notes and the ship file, counted both ways:

- **What a session reads** (`tree.md`; the contract, the orchestrator's page, the gate box's and `CLAUDE.md` are untouched):
  +1 -1, net 0. No rule grew.
- **The scripts that decide and the code:** `nightly-timing.sh` +34 -10, `AllChecks` +4 -3.
- **Their checks:** `nightly-selftest.sh` +74 -6, `KnownRedsCheck` +68 -27.
- In all +181 -47. Without the two checks it is +39 -14.

What went after the review: `timing_run`'s second reading of the summary (the judge's own), the selftest's copy of the pair
judge, two of my assertions that others imply, a clause of section 9's that compares two constants. What stays, because it is
outside this batch's files: `timing-pair.awk`'s `judge` and `harnesses` modes, which only TimingCheck calls since GR1.

## 7. For the manual

Nothing: the game does not change.
