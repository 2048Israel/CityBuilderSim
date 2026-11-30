# GB8 — the gate's tools refuse a word that is no batch

Queued by the orchestrator, 2026-11-30. Tools only, no version.

**The finding.** `sh tools/gate-box.sh --help`, `status`, `--status` each opened a run on the gate box
(`cbs-gate---help-FWGyYwG7`, `cbs-gate-status-7P8TfxqX`, `cbs-gate---status-YLvcoUYg`, `cbs-gate---status-WbIrb1ho`,
2026-11-30): the script takes any first word it does not know for a batch's id. KTO1, the orchestrator, UX5 and one
more did it in a day, each to look at the box. The run dies at once, but while it opens it is a "gate" to every check
and ensemble there (`--heavy`), so it stops a check and pauses an ensemble.

**What it has to do.**

1. `tools/gate.sh` and `tools/gate-box.sh` refuse, before anything is opened here or there, a first word that is not
   a batch id (`tools/batch-id.sh`'s form, with a branch or a ship file of that name), and say the usage in three
   lines. Every word they take today keeps working (`--serve`, `--heavy`, `--nightly`, `--ensemble`,
   `--ensemble-here`, `--stop` and the rest; the self-tests' ids).
2. A look at the box that opens nothing: `bash tools/check-box.sh --status` (or what it has already): what runs there
   (gate, dry run, ensemble, night, checks), since when, what is reserved, in at most eight lines, and `--help` on the
   three scripts. `docs/gatebox.md` and `docs/contract.md` section 4 name it, so nobody guesses a word.
3. `gate.sh` mails the builder "ID shipped" (tools/gate.sh:186), which resumes a shipped builder for nothing and
   locks its worktree while the orchestrator cleans up: the state line alone is enough; or say in the notes why the
   mail is kept.
4. The self-tests (`ship-selftest.sh`, `check-box-selftest.sh`, the gate box's own) cover each refusal, and that an
   unknown word leaves no folder in `~/cbs/runs` and no lock.
