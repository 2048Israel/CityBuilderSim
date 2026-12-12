# SCT1-C - the month's cost judged at matched load: notes

Brief: the orchestrator's, 2026-12-12, on Jerus's word at 08:59 ("Do
recommended for monthcheck", option 1 of three: judge at matched load, main's
figure scaled by how much slower the yardstick ran, no extra gate time). A
mend inside SCT1's lane, no QUEUE row. Builder: Claude (Opus), headless.
Every figure is the gate box's, LongPlaytest's months 2000 to 2400, the
yardstick's second edition; a reading's yardstick ms is month ms / yardsticks,
as a ledger row gives it.

## What was found (check reality first)

The eleven runs of YS1's spread table (`~/cbs/scratch/YS1/out2/*.log` on the
box, 0.9.316, one model of 3,315,885 people) and today's gate runs
(`~/cbs/runs/cbs-gate-*/checks/LongPlaytest.log`, the MONTH COST and MONTH IN
YARDSTICKS lines, read only; the verdicts from each run's `ship.log`).

**The eleven alone** cover a yardstick of 5.61 to 6.45 ms. Least squares of
log(yardsticks) on log(yardstick ms): **E = 0.189** (standard error 0.048,
95% 0.08 to 0.30), residuals' deviation 0.71%.

**Today's gates ran heavier**, 6.0 to 7.4 ms, and every reading of an
unchanged month among them sits above the eleven's line carried out there:
YS1's two gates (17.83 at 6.74 ms, 17.72 at 7.12) by +3.7% and +2.0%, main's
own measured row at 0.9.318 (17.78 at 6.92) by +2.9%, where the eleven's
residuals stay within 1.4%. The month did not grow between them: from 0.9.316
to 0.9.318 the model files changed are `Game`, `BuildingManager` and
`BuildingsStacks`, and all three changes take console prints out (FRZ1), so the
month there costs the same or less. The yardsticks climb faster with the load
past 6.45 ms than the eleven's slope says.

**The fit taken: the fourteen readings of one unchanged month** (the eleven,
YS1's two gates, main's 0.9.318 row), 5.61 to 7.12 ms:

| reading | yardstick ms | yardsticks | fitted | residual |
|---|---|---|---|---|
| alone-1 | 5.607 | 16.64 | 16.43 | +1.27% |
| three-1 | 5.937 | 16.59 | 16.74 | -0.88% |
| three-2 | 5.942 | 16.83 | 16.74 | +0.53% |
| three-3 | 5.945 | 16.82 | 16.74 | +0.46% |
| five-1 | 6.447 | 17.00 | 17.19 | -1.10% |
| five-2 | 6.415 | 16.79 | 17.16 | -2.18% |
| five-3 | 6.339 | 17.07 | 17.09 | -0.14% |
| five-4 | 6.403 | 17.04 | 17.15 | -0.64% |
| five-5 | 6.365 | 17.11 | 17.12 | -0.04% |
| gate-1 | 6.347 | 17.08 | 17.10 | -0.12% |
| gateB-1 | 6.399 | 17.08 | 17.15 | -0.39% |
| YS1 gate oOcRtfQr | 7.116 | 17.72 | 17.74 | -0.14% |
| YS1 gate sRUtPLYZ | 6.736 | 17.83 | 17.43 | +2.26% |
| main 0.9.318's row | 6.924 | 17.78 | 17.59 | +1.09% |

log(yardsticks) = 2.2424 + **0.323** log(ms): standard error 0.050 (95% 0.215
to 0.431), residuals' deviation 1.14%. Shipped as `LOAD_EXPONENT=0.32`. All
eighteen same-model readings (TOUR1's three and CAP1's first too, two changed
models) give 0.381 (0.044); today's seven gates alone 0.310 (0.105).

## What was built

1. **`tools/cost.sh`** judges at matched load: main's yardsticks times (this
   run's yardstick ms / main's) ^ `LOAD_EXPONENT`, each ms its row's month ms
   / yardsticks, and the 5% margin on that. It works both ways: a run under a
   lighter load than main's is judged more strictly. The line prints the raw
   comparison first, as before, and the matched one after it:
   `on box: month 15.85 yardsticks (main 14.95, +6.0%), +1.7% at matched load
   (main scaled to 15.58, the yardstick 7.34 ms against 6.45), 116.4 ms ...`.
   A row of main with no ms is judged raw and the line says so. The ledger's
   format, the row written (raw yardsticks), the margin, the editions, the
   noise rule and the untouched-model rule are unchanged; "over the margin"
   now means over the matched figure.
2. **`tools/cost-selftest.sh`**, seven cases: the cases are cast for 0.32
   (another value says re-cast them); the load alone up 30% (6.50 ms, raw
   +9.0%) passes at +0.2%; a real 6% rise at the same load stops; the same
   rise under the heavier load stops; the same rise hidden under a lighter load
   (4.50 ms, raw +2.5%, which passed before) stops at +6.0%; CAP1's own reading
   against WRS1's row passes at +1.7%; a row of main with no ms is judged raw,
   said.
3. **`docs/contract.md` 1**, "A slower game is not allowed": main's figure
   matched to the run's load, and the WHY names CAP1.

## Today's runs at matched load

Each against the row it was (or would have been) judged against. ★ the
shipped exponent; 0.19, the eleven's alone, for comparison.

| run | reading | main's row | raw | matched, E 0.32 ★ | matched, E 0.19 | at the gate |
|---|---|---|---|---|---|---|
| YS1 oOcRtfQr | 17.72 at 7.12 ms | 0.9.316, 16.91 at 6.20 | +4.8% | +0.3% pass | +2.1% pass | not judged (not a full gate) |
| YS1 sRUtPLYZ | 17.83 at 6.74 | 0.9.316 | +5.4% | +2.7% pass | +3.8% pass | not judged (not a full gate) |
| WRS1 kOSXw2Ef | 15.04 at 6.02 | 0.9.316 | -11.1% | -10.2% pass | -10.6% pass | stopped before the cost |
| TOUR1 4qe3M7UT | 18.35 at 7.22 | 0.9.316 | +8.5% | +3.4% pass | **+5.4% stop** | stopped, +8.5% |
| TOUR1 BuaVxwB4 | 17.97 at 7.38 | 0.9.316 | +6.3% | +0.5% pass | +2.8% pass | stopped, +6.3% |
| TOUR1 uhWpShxt | 18.27 at 7.03 | 0.9.318, 17.78 at 6.92 | +2.8% | +2.2% pass | +2.4% pass | passed |
| CAP1 6K3omfua | 17.16 at 6.20 | 0.9.319 TOUR1, 18.27 at 7.03 | -6.1% | -2.2% pass | -3.8% pass | stopped before the cost |
| WRS1 bUYCZn9V (and its reuse GSmkO15h) | 14.95 at 6.45 | 0.9.319 TOUR1 | -18.2% | -15.9% pass | -16.8% pass | passed, shipped |
| CAP1 4LUjahG1 | 15.77 at 7.37 | 0.9.320 WRS1, 14.95 at 6.45 | +5.5% | +1.1% pass | +2.8% pass | stopped, +5.5% |
| CAP1 eIcTdsN0 | 15.85 at 7.34 | 0.9.320 WRS1 | +6.0% | +1.7% pass | +3.5% pass | stopped, +6.0% |

Four stops today, none of them at matched load. The eleven's slope would
still have stopped TOUR1's first gate (text and a `CityNeeds` label).

## Calls taken

- ★ **E fitted on the fourteen readings of an unchanged month, not the eleven
  alone.** The brief says to fit YS1's table and to read today's runs first;
  they disagree past 6.45 ms, where every gate ran today, and the eleven's
  line falls 2 to 4% short of all three unchanged gate readings. A slope
  fitted only over 5.6 to 6.45 ms and carried to 7.4 is the weaker inference.
  The two intervals meet between 0.22 and 0.30; 0.32 is the fit that covers the loads the
  gates run at. What it risks: a slope too steep lets a rise through under a
  heavy load. One standard error (0.05) at the widest gap today (log 0.17)
  moves the matched figure 0.9%, inside the 5% margin.
- ★ **One power law, not a curve or a cap.** The brief asks for one named
  constant; the fourteen residuals show no shape a second term would take out
  (deviation 1.14%). No bound on the scaling either: the line prints both
  figures, so a matched judgement far from the raw one is in the record for the
  reviewer.
- ★ **The raw comparison is printed first, unchanged.** Every reader that
  cuts the line at its first ")" (the self-tests, a person) still reads raw
  main against raw run; the matched part follows it.
- **A row of main with no ms is judged raw, said.** Every row has its ms
  today; the guard keeps a malformed row from dividing by nothing.
- **The self-test's laptop fixture moved from 61.0 to 300.6 ms** ("the
  machine's next gate is judged against its first"): its ms was arbitrary
  while the ms were not judged, and 61.0 ms against its first row's 300.0 is
  a yardstick five times lighter, judged now. 300.6 keeps the yardstick at
  its first row's 5.00 ms and the case's figures (+0.2%) as they were. The
  first case's whole-line expectation gains the matched part. No other old
  case changed; all 44 pass.
- **`ship.sh` still runs `ship-selftest.sh` only for its own list**
  (`selftests()`, which leaves out `tools/cost.sh` though the self-test copies
  it). Not this batch's: ship-selftest was run by hand on the box instead, as
  the brief asks. Adding `tools/cost.sh` to that list is a one-word mend for a
  later process batch.

## Checks

- `tools/cost-selftest.sh` on the laptop: 51 of 51 (the 44 old, the 7 new).
- `tools/ship-selftest.sh` on the box, in a scratch clone of `bc1d5b7c4`
  (`~/cbs/scratch/SCT1-C/out.txt`, the clone removed): **264 of 264**, its
  cost cases among them (a changed model over the margin stops, the file
  named; an untouched one passes as noise; the claim over a changed model
  stops; the box's and the laptop's machines). Its stub reads 22.00
  yardsticks at 100 ms against a row of 20.00 at 100 ms, a lighter load,
  which the matched judgement makes stricter: the same verdicts.
- `./batch-check.sh --fast`: exit 0, compiled, the maps regenerated (0
  changed), Stale 0 firm findings.
- `sh tools/pick.sh origin/main HEAD`: NONE of 323 (3 files, none a
  harness's); scope "leaves the simulation alone"; review "not needed".
  Untagged, tools only: the gate runs the pick and the self-tests (PKR1), no
  dry run owed.
- **One in, one out:** `git diff --numstat origin/main` over `tools/` and
  `docs/contract.md`: +44 -17. `cost.sh` +18 -9 (the constant and its
  sentence, the matched figure, the header's reflow), the rule +6 -4, the
  self-test +20 -4: the brief's cases, new, with no older ones they replace.

## For the manual

Nothing: no player sees any of it.
