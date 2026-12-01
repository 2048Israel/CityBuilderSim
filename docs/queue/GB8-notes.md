# GB8 notes - the gate's tools refuse a word that is no batch

Branch `batch/GB8` from origin/main `5514bd914`; built 2026-11-30. Tools only: no `src`, no version (`--no-tag`), no ensemble,
no manual, nothing a player sees. Claude (Sonnet 5.5), the whole session.

## 1. What was found, on main

`sh tools/gate-box.sh --help`, `status` and `--status` each opened a run on the box (four in a day: `cbs-gate---help-FWGyYwG7`,
`cbs-gate-status-7P8TfxqX`, `cbs-gate---status-YLvcoUYg`, `cbs-gate---status-WbIrb1ho`). The cause is as the brief says:
`gate.sh`'s only test of the first word was `case "$ID" in ''|*[!A-Za-z0-9_-]*)`, which `--help`, `status` and `--status` pass (a
dash is in the set), and `gate-box.sh` took every first word it did not know for an id, ssh'd, and the box's serve (`gate --help`)
counted as a gate in `heavy()` until its `gate.sh` failed at `origin/batch/--help`.
**Reproduced on main**: the GB8 cases of `ship-selftest.sh` (section 3), run alone against `git archive origin/main tools`: 28 of 35
red (each refusal: no ssh, no folder, no lock, no mail, the usage said), the 7 that pass being the ones that expect a refusal of a
word `gate-id.sh` (absent on main) cannot be asked about. The cause was the brief's, so the build is to it.

## 2. What was built

- **`tools/gate-id.sh`** (new, sourced by the two): `gate_first NAME WORDS...` returns for `--stop` and for a batch's id, prints the
  usage and exits 0 for `--help`/`-h`, and refuses anything else with exit 2 and the usage in three lines (the last names
  `bash tools/check-box.sh --status`). A **batch's id** is a word of `batch-id.sh`'s form (`A-Za-z0-9_-`) whose branch `batch/ID` is on
  origin (local refs first, then one `git ls-remote --exit-code`: a push not yet fetched counts) or whose `docs/queue/ID-ship.md` is
  in the tools' checkout or the main checkout. A suffixed id (`ASH4-A`, `RN1-H-M`, `R6e-rest`, `HL1-M`) is still one.
- **`tools/gate.sh`**: `gate_first` before everything, so before its exec to the box (skipped on the box itself,
  `CBS_GATE_ON_BOX`, where the laptop has said). **"ID shipped" is no longer mailed** (section 4, call 6): the state line says it.
- **`tools/gate-box.sh`**: the same, after the box-side words (`--heavy`, `--ensemble-here`, the relay, `--serve`) which are
  untouched, and before the ssh. `--nightly` takes no further word; `--ensemble` takes a label that is a plain name, as
  `tools/ensemble/ensemble.sh` has had it all along (not empty, not `-x`, no `/`, `\` or space).
- **`tools/check-box.sh`**: `--status` (new), `--help`/`-h`, and a refusal of any other option (`batch-check.sh` already refuses
  one before calling it, so only a hand call reaches it). `--status` is one read-only ssh that sends a small script as its command
  string; on the box it lists the serves of that HOME (the same filter as `heavy()`: a serve, not a fork of one, not a stop) with
  `etimes`, the check serves, and `cbs/reserved/*`; here awk sorts and prints at most eight lines:

      box       jerus@192.168.0.16 answers, 22:40 there
      box       dry run UX4 since 22:38 (2 min)
      box       checks: none
      box       reserved: none
      box       a new check starts there: no, dry run UX4

  (the real box, read-only, 2026-11-30.) Five or more jobs give way to "and N more there"; the last line is `taken()`'s verdict.
- **Self-tests**: `ship-selftest.sh` +35 cases (the refusals of both scripts, the id's three ways in, the unreachable origin) and
  BT1's "one message" is now "no message"; `check-box-selftest.sh` +15 cases (the look on a canned box, its eight lines, that it
  touches nothing, `--help`, the refused option) and, on the box only, one real serve of each kind.
- **Words**: `docs/gatebox.md` ("Looking at the box"), `docs/contract.md` section 4, `docs/orchestrator.md`, `docs/tree.md`.

## 3. What each check showed

- **`sh tools/check-box-selftest.sh`: 130 of 130 on the laptop** (2 sections skipped here as always: AllChecks asking, which needs
  a build, and the flock and `/proc` ones). The Linux-only additions (a real serve of each kind seen once by `--status`, as
  `--heavy` has it) **have not run**: I may not run my own commands on the box, and there is no WSL here. They are the same
  `ok` lines as the canned ones with a real `ps`; run `sh tools/check-box-selftest.sh` on the box once, as GB7's 141 were.
- **`sh tools/ship-selftest.sh`: 237 of 237 on the laptop** (about 45 minutes; the 35 new cases and BT1's changed one among them). Its
  GB1/GB2/GB3 box sections ran as they do here, the flock and `/proc` ones skipped; GB7's own run of it was on the box.
- **Mutations**, each red, run on a scratch copy against the GB8 cases alone (35 on the real origin of a throwaway repo, 21 s):
  no refusal in `gate.sh`; none in `gate-box.sh`; no `ls-remote`; no ship-file way in; an unreachable origin refusing; `--help` taken
  for an id; the refusal exiting 0; `--nightly` with a word; `--ensemble` unchecked. For `--status` (15 cases, canned box):
  no HOME filter; forks counted; a stop counted; the old loose match of the serve's words (the look's own command line counted);
  an expired reservation shown; nine lines; no slot count; a `mkdir` in the look (red only after the snapshot learned folders:
  the first one saw files); globbing off. One mutant, the id's form test in `gate_known`, is equivalent: a word with a dot has no
  branch either, and `gate.sh`'s own "invalid batch id" is behind it.
- **Two bugs the checks found in my own work.** (1) The first real `--status` of the box showed a phantom job `"*) K=gate`: the
  ssh command line itself holds the words `/gate-box.sh --serve`, so the look matched itself. A serve is now read as shell, script,
  `--serve`, job (`set -- $a`), and the canned box carries the real text of the old command line. (2) My `set -f` for that
  read also switched off the glob of `cbs/reserved/*`, so a reservation never showed ("reserved: none"); the self-test's
  reservation case caught it and `set -f` is now inside the ps loop alone.
- **`./batch-check.sh --fast`**: exit 0 (compile 113 s, maps, Stale 0 firm findings, tree 0 changed). **`./batch-check.sh StaleCheck
  KnownRedsCheck`**: exit 0, run on the box (docs changed, so Stale's firm half is asserted).
- **The pick** (`sh tools/pick.sh origin/main HEAD`): NONE of 277 harnesses read what changed; the tool says "review not needed",
  and the brief asks for a stranger's review of the gate's tool all the same.

## 4. The calls (a star is one Jerus might make otherwise)

1. ★ **An id needs its branch or its ship file**, as the brief has it; the check runs at the laptop (no ssh) and is the same
   two-line function in both scripts, so a word is judged once and the same.
2. ★ **GitHub cannot be asked: the word goes through, as before.** `ls-remote --exit-code` says 2 for "no such branch" and 128 for
   a network or remote fault; only 2 refuses. Refusing on a fault would stop a gate that today runs (it fails at its own clone
   when origin is down anyway). A case in the self-test holds it.
3. **`--help`, `-h` print the usage and exit 0; the plain word `help` is refused** like `status` (a batch may one day be named
   `help`; its branch settles it).
4. **`--stop` is passed on**, to be judged as today (`gate.sh --stop` of a run that is not here is `gate-box.sh`'s, and goes to the
   box as a stop, which `heavy()` leaves out).
5. **`--nightly WORD` and `--ensemble BAD-LABEL` are refused**, each opened a serve on the box before (`nightly.sh --help` ran there
   after taking the night's lock).
6. ★ **The "ID shipped as TAG" mail is dropped.** `gate.sh` still sends `bus state ID shipped version=V`, and the gate's own line
   (`done ... outcome=tagged published=yes`) says tag or push; no tool, doc or self-test but BT1's own case read the mail
   (grep of `tools/`, `docs/orchestrator.md`, `docs/contract.md`). A failed gate still mails the batch what to mend.
7. **`check-box.sh` takes no plain word for a look** (`status` stays a harness name, which `batch-check.sh` refuses unless a harness
   file is named like it); only dash words are options, and the unknown ones are refused.
8. **The look filters as `heavy()` does and says so**, but is its own few lines (it must print the start and the length, and it
   runs from the laptop's copy of the script, with nothing pushed). The Linux-only case compares its jobs with `--heavy`'s.
9. **No lock order, no word the tools say to each other, no id of a self-test changed.** The one self-test fixture that needed
   a branch, `XX` in `check-box-selftest.sh` (a gate caught in its clone), gets `batch/XX` in the throwaway origin.
10. **A dry run: not owed by the pick (NONE), but the contract (section 5.5) asks one, `--branch-gate`, of a branch that edits
    `tools/gate*.sh`.** `--branch-gate` runs the branch's `ship.sh` only, which this batch does not touch, and the gate runs `gate.sh`
    from the orchestrator's checkout, not from the clone: the self-tests are the test of these edits. The brief says none; the
    orchestrator's word settles it.

## 5. My slip

While trying the refusals I put a real id, `GB8`, in my loop of test words, with the ssh faked to fail and a scratch HOME and bus:
`gate.sh GB8` was a batch, so it ran the real gate of this branch **on the laptop** for about a minute (the fake box "did not answer"),
without `--dry-run`. I stopped it with `gate.sh --stop` of its own run (exit 130). origin's main and tags did not move (checked:
`5514bd914`, and the run's `refs.before` equals `refs.after`), nothing was mailed (`CBS_BUS=/bin/true`), nothing of anyone else's
was touched, and its scratch folder is removed. Since then no word of a real batch has been tried but through the self-tests.

## 6. For the manual

Nothing: no player sees a tool of the gate. The manual is not this batch's.

## 7. One in, one out

`git diff --numstat origin/main` over the scripts and the rules a session reads, notes and ship file left out: **+194, -7**
(`gate-id.sh` 34, `check-box.sh` 50 of which the look is 42, `gate-box.sh` 7, `gate.sh` +5 -2, the two self-tests +79 -3, the
four documents +19 -2). It is not one in, one out: the refusal and the look are new, no line of the old text was left to take back, and
the tests are 79 of the 194 (a refusal that is not held by a case on each script is the one that goes missing). The gate's mail and
usage line are the 7 removed. Said, not hidden.

## 8. Left for Jerus

Nothing. The orchestrator: the Linux-only half of `check-box-selftest.sh` on the box; the dry-run question of 4.10.
