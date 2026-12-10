# XC1-S — the currency's balance pull, studied again

The study requested by XC1's queue row and `spec-wealth.md` §§2.5 and 4.
No game source changes ship. The measuring observer and candidate changes
exist only in `target/xc1-tree`, a detached scratch checkout. Main was fetched
and merged before work; its starting commit was `98a7b0ab5` (0.9.310).

## Decisions and source checks

- ★ Compare three rules, not two: main's capped level, the original
  `make-fx.py` pull at its defaults, and the existing level with only its
  clamp removed. Removing the cap and changing a level into accumulated
  pressure are different interventions. At a constant overall surplus/GDP
  `S`, the pull tends to `-.025*S/(1-2^(-1/120))`, about `-4.34*S` logs;
  main's unclamped rule tends to `-.5*S`. The old prototype multiplies the
  long-run balance sensitivity by 8.68 before any endogenous feedback.
- ★ Retain the historical prototype's ±4 guard for its faithful rerun;
  report any time it binds. It removes the ±.20 cap but is not literally an
  unbounded integrator. The proposed level prototype has no balance cap.
- ★ Use current `LongPlaytest`, 2,400 months, seeds 0–3, with the same
  autopilot at 2% as the wealth study. Its full audits, findings and save
  checks stay intact. The observer reads completed monthly flows; it never
  reconstructs them from ending stocks. Last-year ratios use the sum of
  those twelve GDP months.
- ★ Do not make a persistent current-account surplus a failing assertion.
  SNB's evidence permits appreciation alongside persistent surplus. Compare
  the overall balance including private capital flows, and distinguish a
  depressed real economy from mechanical accumulation in the exchange rule.
- The source helper read the float and external trade/income paths using
  guarded `Where` calls and reported in fifteen lines. It changed no source.
  It found: reserve interest is accumulated in vault units but is absent
  from `MoneyAudit`'s balance; business foreign interest has a matching
  reinvestment outflow; household foreign interest is paid home; fund
  transfers are domestic. None should be relabelled as an export.

## Runs and checks

`./batch-check.sh --fast`: green; compile, maps, Stale (zero firm findings),
no generated changes. The runner first used `07981aba1` as its scratch
checkout base; that was a docs/script-only commit over `98a7b0ab5`, later
amended to `deb6b19a2` to fix the commit-message newlines. The source and
experiment are identical. The result files preserve the actual scratch id.

The runner guards every Java/Maven launcher with a fresh PowerShell
`Get-Counter '\Memory\% Committed Bytes In Use'` reading below 80%, records
its PID, and tightens only scratch `tools/check-box.sh`'s admission from 85
to 80. `LongPlaytest` asks that admission again before the harness starts.
All runs are laptop-only and serial through `batch-check.sh --here
LongPlaytest`. Each run keeps its launcher log, full harness log, monthly
observations, detailed audit lines and result manifest under
`target/xc1-runs/<variant>-<seed>/`. Completed runs are resumable. No box,
ensemble, gate dry run or real save slot is used.

The only intended non-Markdown additions are
`docs/studies/wealth/xc1.py` and `docs/studies/wealth/out/xc1.txt`.

The main and branch `src` tree ids were both
`2c185d45076a47bee3017a03d05da7420eddb182` before the experiments.
Data SHA-256, checked while seed 0 ran:

- `earth-2.bin`: `c897b2421d0b742899c034eeba84a4668f6534cae85e9c5500fa9a26172ae33b`
- `world-1.bin`: `fbd11a6a3b880ffeeae4e5c07e7a9d950b3d28f17f7c77656aea7a1071a6fcc1`

Baseline seed 0 completed all LongPlaytest checks, exit 0, in 2,623 seconds,
through month 2,405. At exactly 2,400: population 4,430,535, rate/parity
.8307841; the last twelve months had trade +44.1494%, income −18.2010%,
financial +3.5768%, overall +29.5252% of GDP. Every monthly audit and reload
passed. Main's late surplus is principally trade, with foreign dividends
offsetting part of it, not treasury income abroad. Household repatriation
was +29.9913% of GDP and buybacks abroad −25.3215%: net financial flow is a
small difference between large flows.

★ After that 44-minute baseline, take the two seed-0 counterfactuals before
the other baseline seeds, to establish whether the candidate is viable
early. The original runner PID 30300 and its tree were ended by their own
PID; the incomplete main-1 case has no completion manifest and will be
rerun. No completed case was discarded. The pair's runner PID is 32912;
all JVM admission remains below 80% and serial. The runner now has an
explicit `--base` option, so later reproduction can select the public
source commit rather than depend on the amended docs-only scratch commit.
The full first case took 44 minutes, so the brief's explicit exception was
asked by bus once: "XC1-S box?" (20261210-052306-410-XC1-S-6cce).
The laptop pair continues while that answer is pending; no box run is
authorized or started by the request alone.
The orchestrator's reply (20261210-052328-262-orchestrator-55e0) kept the
study on the laptop, prioritized uncapped seeds 0 and 1, and explicitly
allowed **two** study JVMs below **75%** committed memory. That resource
authorization replaces the brief's one-at-a-time limit for these runs.
Seed 1's historical pull started in its own scratch lane `target/xc1-one`
under runner PID 40928, at 49.44% committed. Both lanes now guard every
launcher and each LongPlaytest admission below 75%; assertions are unchanged.
Frozen input copies under `target/xc1-inputs` were checked against both
recorded SHA-256 values before the next variant starts. Guarded launchers
rewrite the two data properties to these copies, so WD1 cannot change the
dataset between cases; new preparations verify the hashes and refuse a
different input. The original data files are only read, never changed.

The source-only fixture audit found `WealthRun`'s "line for line" claim
stale: it retains `founding()`'s modern fitted city, no automatic works or
periodic ground look/childcare, no save/reload rounds, and direct retirement
instead of the current household-title-aware demolition. ★ Keep the
brief's full current LongPlaytest fixture for every controlled comparison;
do not attribute differences from the old §2.5 absolute figures solely to
HL1/RB1/GV1/household/wage prerequisites. The original currency patch itself
is unchanged. This limitation is explicit in the study.

## For the manual

This study changes no player behaviour. XC1's proposed implementation should
explain that a continuing surplus can support a continuing premium without
forcing another appreciation of the same amount every month.
