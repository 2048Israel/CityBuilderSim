# GB8 notes - the gate's tools refuse a word that is no batch

Branch `batch/GB8` from origin/main `5514bd914`; built 2026-11-30. Tools only: no `src`, no version (`--no-tag`), no ensemble,
no manual, nothing a player sees. Claude (Sonnet 5.5), the whole session. Mended once after REV-GB8 (section 5).

## 1. What was found, on main

`sh tools/gate-box.sh --help`, `status` and `--status` each opened a run on the box (four in a day: `cbs-gate---help-FWGyYwG7`,
`cbs-gate-status-7P8TfxqX`, `cbs-gate---status-YLvcoUYg`, `cbs-gate---status-WbIrb1ho`). The cause is as the brief says:
`gate.sh`'s only test of the first word was `case "$ID" in ''|*[!A-Za-z0-9_-]*)`, which `--help`, `status` and `--status` pass (a
dash is in the set), and `gate-box.sh` took every first word it did not know for an id, ssh'd, and the box's serve (`gate --help`)
counted as a gate in `heavy()` until its `gate.sh` failed at `origin/batch/--help`.
**Reproduced on main**: the GB8 cases of `ship-selftest.sh` (section 3), run alone against `git archive origin/main tools`: 28 of the
first 35 red (each refusal: no ssh, no folder, no lock, no mail, the usage said). The cause was the brief's, so the build is to it.

## 2. What was built

- **`tools/gate-id.sh`** (new, sourced by the two): `gate_first NAME WORDS...` returns for `--stop` and for a batch's id, prints the
  usage and exits 0 for `--help`/`-h`, and refuses anything else with exit 2 and the usage in three lines (the last names
  `bash tools/check-box.sh --status`). A **batch's id** is a word of `batch-id.sh`'s form (`A-Za-z0-9_-`, not starting with a dash)
  whose `docs/queue/ID-ship.md` is in the tools' checkout or the main checkout, or whose branch `batch/ID` is a ref of the main
  checkout (worktrees share them: a batch built on this PC always has one) or is on origin (one `git ls-remote --exit-code`: a push
  not yet fetched counts). **Names are judged exactly** (a loose ref or a file matches in any case on NTFS: `gate.sh gb8` would
  have passed and opened a run that died at `origin/batch/gb8`). With GitHub unreachable and no ref here, a word is no batch. A
  suffixed id (`ASH4-A`, `RN1-H-M`, `R6e-rest`, `HL1-M`) is still one.
- **`tools/gate.sh`**: `gate_first` before everything, so before its exec to the box (skipped on the box itself,
  `CBS_GATE_ON_BOX`, where the laptop has said). **"ID shipped" is no longer mailed** (section 4, call 6); the comment and
  `docs/contract.md` say a stop alone is mailed. Its own no-word usage line is gone (dead behind `gate_first`).
- **`tools/gate-box.sh`**: the same, after the box-side words (`--heavy`, `--ensemble-here`, the relay, `--serve`) which are
  untouched, and before the ssh. `--nightly` takes no further word; `--ensemble` takes a label that is a plain name, as
  `tools/ensemble/ensemble.sh` has had it all along (not empty, not `-x`, no `/`, `\` or space). Its no-word exec to `gate.sh` is gone.
- **`tools/check-box.sh`**: `--status` (new), `--help`/`-h`, and a refusal of any other option (`batch-check.sh` already refuses
  one before calling it, so only a hand call reaches it). `--status` is one read-only ssh that sends a small script as its command
  string; on the box it lists the jobs as `heavy()` counts them: the serves of that HOME (not a fork of one, not a stop) with
  `etimes`, **and the shell that is fetching before it execs one** ("(opening)"), the check serves, and `cbs/reserved/*`; here awk
  sorts and prints at most eight lines:

      box       jerus@192.168.0.16 answers, 22:40 there
      box       dry run UX4 since 22:38 (2 min)
      box       checks: none
      box       reserved: none
      box       a new check starts there: no, dry run UX4

  (the real box, read-only, 2026-11-30.) Five or more jobs give way to "and N more there"; the last line is `taken()`'s verdict.
  "since" is the serve's own start, so a gate or night waiting for the box's lock counts from then (said in `docs/gatebox.md`).
- **Self-tests**: `ship-selftest.sh` +44 cases (the refusals of both scripts through detectors that are shown to see, the id's
  ways in and out, the unreachable origin, the case) and BT1's "one message" is now "no message"; `check-box-selftest.sh` +15
  cases on a canned box (the look, its eight lines, the opening shell, the look's own command line as ps shows it, that it touches
  nothing, `--help`, the refused option) and, on the box only, one real serve of each kind.
- **Words**: `docs/gatebox.md` ("Looking at the box"), `docs/contract.md` section 4 and the gate's mail, `docs/orchestrator.md`,
  `docs/tree.md`.

## 3. What each check showed

- **`sh tools/check-box-selftest.sh`: 133 of 133 on the laptop; 157 of 157 on the box** (commit `a0e26d084`, in a clone of it under
  `~/cbs/scratch/GB8-st` there, as the orchestrator allowed: its own `/tmp` area and fake HOMEs, no run, lock or reservation of the
  real box touched; the clone is removed, the script said so). The first laptop run of the mended tree was 132 of 133:
  "...and while a gate is there" (GB7's), whose helper `gate()` made `proc/7` and then wrote its `cmdline`, so an ask between the
  two saw no gate and the check went on (the committed percentage was read as 88 and 50 in turn by the test itself); it now builds
  the folder aside and moves it in, and the rerun is the 133 (the box's run was before that edit). The laptop skips as always the
  AllChecks-asking case (needs a build) and the flock and `/proc` sections, which the box ran: its four real serves (gate, dry run, night, ensemble) each seen once by
  `--status`, as `--heavy` has it.
- **`sh tools/ship-selftest.sh`: 246 of 246 on the laptop** (237 + the 9 cases of the mends). The box-only cases of it (its flock and `/proc` ones, 10 in GB7's count)
  are not run by me: the orchestrator's call whether they are wanted there (they exercise `gate-box.sh --serve`, which is
  untouched, and `--nightly`/`--ensemble LABEL`, which pass the new words).
- **Mutations**, each red, on a scratch copy against the GB8 cases alone (44 on a throwaway origin, 25 s; 15 for the look):
  no refusal in `gate.sh`; none in `gate-box.sh`; **the refusal after the ssh** and **the refusal left to gate.sh to make late** (red
  only since the detectors were mended); no `ls-remote`; no ship-file way in; an unreachable origin letting a word through; `--help`
  taken for an id; the refusal exiting 0; `--nightly` with a word; `--ensemble` unchecked; no dash guard; a loose ref and a file
  matched in any case (red here on NTFS); the detectors without `TA` exported (the control goes red) and without the bus stub.
  For `--status`: no HOME filter; forks counted; a stop counted; the old loose match of the serve's words (the look's own command
  line counted, now the script's own text as ps shows it); the opening shell not seen, and not marked; an expired reservation
  shown; nine lines; no slot count; a `mkdir` in the look (red only after the snapshot learned folders); globbing off. Equivalent,
  and said so: the id's form test in `gate_known` for a word with a dot (it has no branch either, and `gate.sh`'s own "invalid
  batch id" is behind it); a literal `exec sh $T/...--serve ` in the opening pattern (the script's own text carries `\$T`, which
  never matches it).
- **Bugs the checks found in my own work.** (1) The first real `--status` of the box showed a phantom job: the ssh command line
  itself holds the words `/gate-box.sh --serve`, so the look matched itself; a serve is read as shell, script, `--serve`, job.
  (2) My `set -f` for that also switched off the glob of `cbs/reserved/*`: "reserved: none"; the reservation case caught it.
  (3) The stranger's: `refuse()`'s "no ssh" and "no mail" held nothing (section 5).
- **`./batch-check.sh --fast`**: exit 0 (compile, maps, Stale 0 firm findings, tree 0 changed); **`./batch-check.sh StaleCheck
  KnownRedsCheck`**: exit 0, rerun after the mends (the second on the box).
- **The pick** (`sh tools/pick.sh origin/main HEAD`): NONE of 277 harnesses read what changed.

## 4. The calls (a star is one Jerus might make otherwise)

1. ★ **An id needs its branch or its ship file**, as the brief has it; the check runs at the laptop (no ssh) and is the same
   function in both scripts, so a word is judged once and the same.
2. ★ **GitHub cannot be asked: the word is refused** unless a ref or ship file of it is here (the orchestrator's call, REV-GB8 3: a
   real id never reaches `ls-remote` on this PC, and a well-formed word offline opened the box's fetch, which counts as a gate while
   it hangs, and mailed jerus an outage). My first build let it through "as before", which kept the fault for `--status`.
3. **`--help`, `-h` print the usage and exit 0; the plain word `help` is refused** like `status` (a batch may one day be named
   `help`; its branch settles it).
4. **`--stop` is passed on**, to be judged as today.
5. **`--nightly WORD` and `--ensemble BAD-LABEL` are refused**; each opened a serve on the box before (`nightly.sh --help` ran there
   after taking the night's lock).
6. ★ **The "ID shipped as TAG" mail is dropped.** `gate.sh` still sends `bus state ID shipped version=V`, and the gate's own line
   (`done ... outcome=tagged published=yes`) says tag or push; no tool, doc or self-test but BT1's own case read the mail. A failed
   gate still mails the batch what to mend. (REV-GB8 2: `docs/contract.md` and `gate.sh`'s comment said "a publication or a stop";
   both now say a stop.)
7. **`check-box.sh` takes no plain word for a look** (`status` stays a harness name, which `batch-check.sh` refuses unless a harness
   file is named like it); only dash words are options, and the unknown ones are refused.
8. **The look counts as `heavy()` does and says so**, but is its own few lines (it must print the start and the length, and runs
   from the laptop's copy of the script, with nothing pushed); the shell that is opening a serve is shown, as `heavy()` counts it
   (REV-GB8 4). The Linux-only case compares its jobs with `--heavy`'s, and ran green on the box.
9. **No lock order, no word the tools say to each other, no id of a self-test changed.** The one fixture that needed a branch,
   `XX` in `check-box-selftest.sh` (a gate caught in its clone), gets `batch/XX` in the throwaway origin.
10. **The dry run**: `--branch-gate` tests `ship.sh` only, which this batch does not touch; but run from `cl-GB8`
    (`sh tools/gate.sh GB8 --dry-run --no-tag --branch-gate`) it runs this branch's `gate.sh`, `gate-box.sh` and the box's serve for
    real (the orchestrator's word, REV-GB8 6): asked after the mends, "GB8 mends at <commit>, branch-gate dry run?".

## 5. REV-GB8 at 5580a0cba (three P1, three P2, a P3), and what each got

1. **P1, the detectors held nothing.** True: `count-ssh` wrote to `$TA/ssh.calls` with `TA` unexported, and `CBS_BUS` was the
   unwritten `no-bus-here`, so "no ssh" and "no mail" passed whatever happened. Now `calls()` exports `TA` to the stub and sets the
   bus stub, and **a control** (a real id, BXTEST1, through the same detectors with a stub `gate.sh`) must show two ssh calls, the urgent
   mail to jerus and the stub reached: red without `TA` and without the bus stub; the refusal moved after the ssh, or left to
   `gate.sh`, is red.
2. **P1, the contract and `gate.sh` still said the gate mails a publication.** Mended in both (call 6).
3. **P1, GitHub unreachable let every well-formed word through.** Mended (call 2), with the dash guard (`-*` is no id) and a case
   with a local branch named `batch/-dash` that must still be refused.
4. **P2, the look's filter was not `heavy()`'s.** Mended (call 8); "since" said in the comment and `docs/gatebox.md`.
5. **P2, one in, one out.** Took back the two dead lines the finding names (`gate-box.sh`'s no-word exec, `gate.sh`'s usage line).
6. **P2, the branch-gate dry run**: the orchestrator's word, asked in the next mail (call 10); the box half of the self-test ran
   first, 157 of 157.
7. **P3, NTFS matches a loose ref and a file in any case.** True: names are now judged exactly (`for-each-ref` and a listing, not
   `rev-parse` and `-f`); a case with `bxtest1`, `fileonly` and `localone` (red here before, green after).

**REV-GB8 SHIP at e008eadb9, with two small mends.** (a) The race of `gate()` is two forks wide: `admits()` reads `/proc` first and the
percentage after, so an ask whose grep ran before `gate()` and whose read came after `echo 50 > pct` sees no gate and 50%; moving the
folder in whole shortens it, not closes it. The case now waits until an ask has seen the gate while 88 stands, then sets 50,
empties `ask.txt` and waits for one more ask that sees the gate. (b) The refusal said "no branch on origin", which offline is not
known: it says "no branch here, no ship file, and origin has none or GitHub does not answer: git fetch first". The box-only cases of
`ship-selftest.sh` run in the branch-gate dry run itself.

## 5b. The branch-gate dry run

`sh tools/gate.sh GB8 --dry-run --no-tag --branch-gate` from this worktree, by the orchestrator, on the box, on `bc11975c4` with main
`db8e5f5d5` (the main this branch had merged, 49 commits later than its first cut): **gate exit 0**, `check-box-selftest.sh` **160 of 160**
and `ship-selftest.sh` **256 of 256** with its ten box-only cases, `--fast` exit 0, `unnamed.txt` empty. The run is
`/home/jerus/cbs/runs/cbs-gate-GB8-Piyi1xcj` on the box, copied to `C:/Users/Jerus/AppData/Local/Temp/cbs-gate-GB8-Piyi1xcj`; its output is
`target/dry-GB8.txt` here. The ship file's first line names it. After it only the notes and the ship file changed.

## 6. My slip

While trying the refusals I put a real id, `GB8`, in my loop of test words, with the ssh faked to fail and a scratch HOME and bus:
`gate.sh GB8` was a batch, so it ran the real gate of this branch **on the laptop** for about a minute (the fake box "did not answer"),
without `--dry-run`. I stopped it with `gate.sh --stop` of its own run (exit 130). origin's main and tags did not move (checked:
`5514bd914`, and the run's `refs.before` equals `refs.after`), nothing was mailed (`CBS_BUS=/bin/true`), nothing of anyone else's
was touched, and its scratch folder is removed. Since then no word of a real batch has been tried but through the self-tests.

## 7. For the manual

Nothing: no player sees a tool of the gate. The manual is not this batch's.

## 8. One in, one out

`git diff --numstat origin/main` over the scripts and the rules a session reads, notes and ship file left out: **+219, -13**
(`gate-id.sh` 35, `check-box.sh` 53 of which the look is 45, `gate-box.sh` +7 -1, `gate.sh` +6 -4, the two self-tests +96 -5, the
four documents +22 -3). It is not one in, one out: the refusal and the look are new, the two dead lines are taken back, and the tests
are 96 of the 219 (a refusal that no case holds on each script is the one that goes missing, as REV-GB8 1 showed). Said, not hidden.

## 9. Left for Jerus

Nothing. The orchestrator: the branch-gate dry run (call 10), and whether the box-only cases of `ship-selftest.sh` are wanted there.
