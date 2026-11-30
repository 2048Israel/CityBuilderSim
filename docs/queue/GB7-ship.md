<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-GB7-rvOOsW0f -->
<!-- readiness: provisional -->
## changelog
### GB7 — the builders' heavy checks run on the gate box — 2026-11-30, ready, see docs/queue/GB7-notes.md
A builder's suite, pick or named harnesses run on the gate box while it is free (Jerus, 2026-11-29: the laptop's memory
capped the lanes while the box idled; "preserving for gates and ensembles aka when its free its available"). batch-check.sh
hands them to tools/check-box.sh: the working tree goes as it stands, committed or not; the branch's own batch-check.sh runs
there in a clone; the output streams back, the logs land in target/checks, the exit codes and tags are as here. The compile,
pick, maps and Stale stay on the laptop, as do --fast, --timing, --judge and --here. A gate, dry run, night or ensemble there,
or reserved (check-box.sh --reserve ID, --release ID), sends a check to the laptop, a harness at a time, each asked for under
the 85% rule and beside no gate there; one that comes stops it in seconds and waits for nothing. A stopped caller or dropped
connection leaves nothing there; a box that does not answer is said and mailed once. A long harness gets an hour there, two
here; a run under 5 of the box's seconds stays. check-box-selftest.sh: 118 and 141 cases. Nothing of a gate or ensemble moved.
