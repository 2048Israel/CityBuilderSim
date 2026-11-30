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
  `-Dcbs.admit` names the shell it asks before each start, which waits for a yes (three more); only a run that fell back sets it.
- **`tools/gate-box.sh --heavy`**: one line, its own `heavy()` printed, for a check to give way to. Nothing else of it changed.
- **`tools/check-box-selftest.sh`**: the whole of it on a faked box, 118 cases on the laptop and 141 on the box (the flock and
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
6. ★ **The order, (c): a check is stopped by what comes, not slowed.** Within five seconds of a gate, dry run, night or
   ensemble starting or waiting there, the check's process group has had TERM, then KILL. It runs again, whole, on the laptop if
   that is under 85%, else on whichever is free first. Yielding cores (nice, or a stop and a continue) was weighed: an ensemble
   can do it, as its runs are measured in months, but a harness is timed by the wall and waits on FX latches with limits, so a
   paused one ends in reds nobody caused. And a gate's timing figures stay clean only with the box to itself.
7. ★ **Checks stand behind ensembles**, and one stops them, as his rule says "preserving for gates and ensembles".
8. **A gate never waits on a check.** A check holds none of the gates' locks: a main commit the box has not yet is fetched into
   the run's own clone, inside the run's process group and for at most 120 s (`FETCH`), so what comes stops that too. Its serve is `check-box.sh --serve`, which
   `heavy()` does not count: an ensemble from any branch, merged or not, never waits for one or is sent to the laptop by one.
9. **How many at once: see section 4.** A slot is a lock the kernel drops with its holder.
10. **Too short for the trip: see section 4.** The expected seconds are the box's own, from its last green run of each harness
    (`~/.cbs-check-times.tsv`); a harness it has not timed goes there. A short run goes too when the laptop is at 85% or more.
11. **A stopped or dropped caller.** The caller's side sends a line every two seconds while both its shell and `batch-check.sh`
    live; the end of it, or 60 s of silence, ends the run. A guard inside the run's own process group ends it if the serve is
    killed outright. The run's folder, its scratch included (`java.io.tmpdir`), goes with it; what a killed serve left is swept
    by the next check.
12. **The laptop, whenever the box does not take it, as a hand run:** one harness JVM at a time (`-Dcbs.parallel=1`), and before
    each AllChecks asks `check-box.sh --admit`: under 85% committed, read then, and no gate or dry run on the laptop
    (`gate.sh` from its first line, or its `cbs-gate-*/ship.sh`, a whole argument of a process in `/proc`, which Git Bash has too; a
    shell whose words name it, or the laptop's end of a box gate, `gate-box.sh`, is none). A no waits 10 s and asks again. A whole suite here is
    then about twice as long as three at a time; it is the fall back, and the lanes' JVMs are the reason for the batch. `--here`
    is a hand run already and stays as it was, as does a machine with no box named. **No box answers:** the laptop so,
    said on a line, and one mail to `jerus` an outage, not one a check (`~/.cbs-gate-box-down`, removed when it answers). Over 85%,
    or beside a gate here, a check waits for either and says so every ten minutes.
13. **Three goes with no verdict end the check red** (exit 1) instead of waiting for ever.
14. **The run's folder is made new or nothing is done** (REV-GB7, 1). `mktemp -d`'s own path is checked before anything is unpacked:
    directly under `~/cbs/runs`, `check-ID.` and six letters or digits, a folder, no link, ours, empty; the shell that made it puts its
    process number in `pid`. The serve refuses a folder that is not so named or whose `pid` is not its own, and the removal at its end
    and the sweep look again.
15. **JVM options** beyond main's data files: plain `-Dx=y` ones go along, anything else keeps the run here and says which.

## 3. What each check showed

- **`tools/check-box-selftest.sh`: 118 of 118 on the laptop, 141 of 141 on the box.** Every way in is run on a faked box and with
  `--here` and compared, verdict and exit code: a named harness green (0), a known red (3), a NEW red from an uncommitted edit
  (4), a record the caller names, a pick, an untracked harness, the suite, the suite with a nightly harness that changed, a
  commit not pushed, a build failure here (1, nothing sent) and on the box alone (1), `--fast`, a usage error (2). Then the
  break-even, the box that does not answer, the 85% rule, the reservations (set, expired, one's own, another's, `now`), two
  checks from two worktrees, a killed caller, a dropped connection, a silent one. On the box also: a gate, dry run, night and
  ensemble there or coming, a real `gate-box.sh --serve` that starts within 3 s beside a running check and has the box to itself
  within 5 s, the slots, a serve killed outright.
- **Mutations of `check-box.sh`, each red in it:** the admission, the poll, the verdict's code, the end of the connection, the
  silence, the beat, the guard, the untracked files, the record, the nightly picks, the JVM options, the slots, a reservation's
  `now`, and one that stopped every check. The first round left three green (the connection's end, the record, the nightly
  picks); each got a case. After the review, on the mended script: the folder's `pid`, its path, its emptiness, the serve's own look,
  the removal's, the sweep's, the fetch under the gates' lock, without a limit (it hangs) and out of the group, no look for a gate,
  no admission asked by `batch-check.sh` or by AllChecks, three at a time, a clone not made. Two of these were green at first, each
  behind another guard that caught the same case (the path, the serve's look); each got a case of its own.
- **`tools/ship-selftest.sh`: 212 of 212 on the box.** Five cases were red before, on main 4bda8ecc3 too: its throwaway ids BX1
  and BX2 have been used by real batches since, so `batch-id.sh` refused them. They are BXTEST1 to 5 now. (On the laptop, before
  that, 197 of 202, the same five; not run there since, 43 minutes.)
- **Real runs through the real box:** every exit code in the table below. Checks were turned away by name by the ensembles MKR1,
  ASH4-A-3 and WM1, the dry runs of MKR1 and UX2 and the nightly, waited for either with the laptop called full, and took the box
  within 30 s of its freeing. A killed caller left nothing there (2026-11-30 01:13, looked at 4 s later). A reservation for KT2
  turned a check away ("the gate box has KT2 (reserved, 24 min more); this check runs on the laptop (82% committed)").
- **`./batch-check.sh --fast`** exit 0; KnownRedsCheck, TimingCheck and StaleCheck green.

## 4. The timing table

Seconds. The trip is from the call to the logs home, "harness" the harness's own time. The committed share is the whole laptop's,
other lanes with it: before, the mean (and the most) during, after. The laptop's own runs are `--here` in a scratch worktree.

| run | box: trip (harness) | laptop: harness | laptop's committed %, run on the box | run on the laptop |
|---|---|---|---|---|
| BuildingDataCheck | 15 (0.2) | 0.5, suite step 3 | 79, 84 (88), 85 | - |
| KnownRedsCheck | 19 (4.9), 19 (4.9) | 19, 21; suite step 21, 24 | 81, 84 (86), 80; 80, 82 (83), 79 | - |
| KeptCheck | 352 (338) | 2,123 | 35, 38 (44), 41 | 30, 41 (47), 40 |
| LongPlaytest | 421 (407) | 2,135 | 41, 42 (47), 39 | 38, 40 (47), 35 |
| CentralBankCheck | 576 (563) | 2,811 | 41, 42 (44), 41 | 35, 33 (40), 26 |
| a pick of 26 (27 run: CardCheck names BuildCardCheck too) | 574 | 3,135 | 42, 42 (47), 35 | 79 to 85, other lanes' JVMs beside it |

The pick is the first 26 of MR1's 29. A whole `batch-check.sh` call adds 45 to 55 s of compile, maps and Stale on the laptop,
wherever the suite runs.

- **The verdicts differ, and the box's is main's.** The pick: exit 3 on the box; exit 4 on the laptop, KeptCheck's page row not
  found under the pointer and CopperRefiningCheck's own 28-minute limit, both the loaded machine's (KeptCheck alone on the quiet
  laptop: known red only). LongPlaytest: exit 3 on the box, main's recorded "industry stands farther out" at m2400; green on the
  laptop, the CPUs' last digits (`docs/gatebox.md`).
- **What a check costs the laptop now:** an ssh and two shells, with the compile, maps and Stale around it. KeptCheck there held
  2.9 GB of commit (its JVM 2,765 MB, the runner 170) for 35 minutes, 5.6 points of the laptop's 52.6 GB; a pick held three JVMs.
- **The break-even.** The trip for a harness of no length is 15 s; the same step here is about 3 s, and a harness takes the
  laptop three to four times the box's seconds (KnownRedsCheck 19 and 21 against 4.9; the long ones five to six times). 15 + t =
  3 + r t gives t = 5.7 s at r = 3.1 and 4 s at r = 4: `SHORT = 5`.
- **How many at once** (SaveFile, Landmass, Replay, SaveSlot, EarthTerrain, CapitalGains, Bridge, Materials and GdpCheck, 266 s
  of them in a gate, from 1 to 5 worktrees; each check a pool of three JVMs under AllChecks' own CPU and memory guard):

| checks | each | a check of the lot | mean load (most) | least memory free | most committed (limit 24 GB) |
|---|---|---|---|---|---|
| 1 | 152 | 152 | 6.7 (8.7) | 23.3 GB | 7.2 GB |
| 2 | 191 to 199 | 99 | 11.4 (18.2) | 18.7 GB | 12.1 GB |
| 3 | 240 to 256 | 85 | 18.5 (25.6) | 13.8 GB | 18.1 GB |
| 4 | 316 to 346 | 86 | 29.2 (39.4) | 14.1 GB | 18.1 GB |
| 5 | 391 to 407 | 81 | 36.6 (55.5) | 8.4 GB | 24.3 GB |

`SLOTS = 3`: past three each check only waits longer, the 16 threads are full, and five reach the box's commit limit. Beside two
others a harness takes 1.4 to 2 times its lone time, still well under the laptop's. `~/.cbs-check-times.tsv` then holds that
time, so only a harness near 5 s can be misjudged by it, and its next run mends it.

## 5. What differs, and the limits

- A run stopped by what comes has its work to do again, from the start. `--here` is for a check that must not be stopped.
- A harness on the box for a builder has 3,600 s, where a gate's has 1,740: a builder's green there is not yet the gate's.
- The laptop's admission sees a gate or a dry run that `gate.sh` started there (the box down), not the laptop's own night or an
  ensemble sent there, as the rule it stands for (FB8's) does not either.
- A run's folder is `~/cbs/runs/check-ID.XXXXXX`: whoever lists `~/cbs/runs` for gates (MemWatch) sees it while it lasts.
- A name is a substring, as it always was: `BankCheck` takes CentralBankCheck with it.
- `~/.cbs-gate-times.tsv` on the laptop is one line from a self-test: `ship-selftest.sh`'s gates write the real HOME's. Not this
  batch's, and no reader of it was misled here.

## 6. One in, one out

The rules a session reads, which the rule is for, come out even (`git diff --numstat origin/main`): `contract.md` +10 -10,
`CLAUDE.md` +5 -5, `slice.md` +2 -2, `orchestrator.md` +4 -4, **+21 -21 together**. The details are `gatebox.md`'s (+52 -4), and
`tree.md` has its entry (+5). What went: the wording the new default makes idle (one at a time, no JVM beyond `--fast` beside a gate,
no builder's full pick beside an ensemble), and words said elsewhere.

The mechanism itself is new, which Jerus asked for (2026-11-29, 20:40), counted openly as GB1's (+150 -13) and GB3's (+342 -89)
were: `check-box.sh` +183, `batch-check.sh` +25 -8, `gate-box.sh` +1, `AllChecks` +27 -1, `KnownRedsCheck` +25, and its self-test
+258 (`ship-selftest.sh` +23 -23, its ids). The laptop keeps its whole path: it is the fallback.

## 7. What the orchestrator's builder prompts should read

- For the lines on the laptop's JVMs and one harness a call: "`./batch-check.sh NAME...` and `./batch-check.sh --pick` run on the
  gate box while it is free, your uncommitted tree with them, and on the laptop under 85% committed when it is not; the script
  decides and says so on its `box` line. A call may name many harnesses; on the laptop it starts them one at a time, none beside a
  gate there (`--here` forces the laptop: then name one a call yourself). Long harnesses (KeptCheck, LongPlaytest, CentralBankCheck) are named like any other, never started with
  `java` by hand. Start the call in the background with timeout 7200000: a call that is killed stops its run on the box. 'waits
  for either' is not a hang: the box is taken and the laptop is at 85%."
- "Start no JVM on the laptop above 85%" still holds for probes and mutations started by hand; `batch-check.sh` keeps it itself.
- Its own work: before the go for a gate, dry run or ensemble due within 10 minutes, `bash tools/check-box.sh --reserve ID`
  (`--release ID` if it falls through). For a lane's quiet slot, `bash tools/check-box.sh --reserve ID MINUTES now`: it stops
  other checks, keeps new ones off, lets ID's own in, and the builders turned away are told whose it is. A gate or an ensemble
  is not kept off by it. KT2's slot can be made with it once this is in.
- The lane cap is the orchestrator's to raise: a lane's checks held 3 to 9 GB of the laptop each while they ran.

## 8. REV-GB7's four, mended

1. **P1, the run's folder:** call 14. The self-test makes the box's `mktemp` fail, say nothing, name the home, a folder in it, a path
   that climbs out, and another check's folder; serves by hand from five wrong folders and from one another made; swaps a run's
   folder for a link before its end (the box). Nothing is unpacked, served or removed, every file's sum the same.
2. **P1, the fetch under `tools.lock`:** call 8. The self-test moves main, sees the run's clone get it with the gates' clone and lock
   untouched, then hangs the fetch: the lock is free, a job that comes stops it in 5 s, a killed caller leaves nothing, and it ends
   at its limit with the check run here.
3. **P1, the fall back beside a laptop gate:** call 12. The self-test holds a run beside a gate, and between two harnesses for memory
   and for a gate, finds a live `cbs-gate-*/ship.sh` in the real `/proc`, and has the real AllChecks held at 88% and let go at 50%.
   The second look found the gate's preparation unseen (its clone and fetch, before the wrapper): now `gate.sh` itself is seen. The
   self-test holds a real `gate.sh` at its clone and finds it in `/proc`, with a check that waits beside it (red on dadd91c61), and
   tells it from a shell that names it and from a box gate's client. The overlap left, a harness that runs when a laptop gate starts,
   is in `gatebox.md`: not mended, as the gate would have to wait for a check or stop one, and it is there only with the box down.
4. **One in, one out:** section 6.

## 9. Records

- The dry run (2026-11-30, the pick ALL, `--dry-run --branch-gate --no-tag`, with the branch's own gate tools): exit 0, 261 harnesses
  in 1,433 s, 245 passed and 16 with known reds only, none unnamed. Run `/home/jerus/cbs/runs/cbs-gate-GB7-rvOOsW0f` on the box, copied
  to the laptop's `%TEMP%/cbs-gate-GB7-rvOOsW0f`; branch 37520f711, main caf594524 (0.9.235). ASH4-A-5's ensemble was on the box with it.
- Main taken: 0.9.227 (BPM1) to 0.9.235 and the records after it; conflicts in generated docs only,
  regenerated.
