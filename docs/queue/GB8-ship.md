<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-GB8-Piyi1xcj -->
<!-- readiness: provisional -->
## changelog
### GB8 — The gate's tools refuse a word that is no batch — 2026-11-30, ready, see docs/queue/GB8-notes.md

`gate.sh` and `gate-box.sh` took any first word that passed the id's form for a batch's id, so `gate-box.sh --help`, `status` and
`--status` each opened a run on the gate box (four on 2026-11-30), which counts as a gate to every check and ensemble there until it
dies. They now take a batch's id (its branch on origin, or its `docs/queue/ID-ship.md`, so `ASH4-A` and `RN1-H-M` stay ids), `--stop`,
and `--nightly` or `--ensemble LABEL` as before, print the usage on `--help`, and refuse every other word with the usage in three
lines before anything is opened or asked of the box. A look that opens nothing is `bash tools/check-box.sh --status`: what runs on
the box, since when, the checks, what is reserved, in at most eight lines. The gate no longer mails "ID shipped" to a shipped builder
(its state line says so). Tools only, their self-tests and the words of `docs/gatebox.md`, `docs/contract.md` and `docs/orchestrator.md`.
