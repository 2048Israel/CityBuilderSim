# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit ef5b0d97e (2026-12-17T11:59Z), label MKT1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.344.md` for T1, T2 and F1.
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.54% [2.29% to 2.87%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (16/16 in band) | 2.62% [2.14% to 2.84%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.73% [1.82% to 4.64%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 5 [0 to 20]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [13 to 44] | < 12 in every seed* | FAIL | 20 [13 to 44] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 3 [0 to 23]; 98.91% [95.36% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 4 [0 to 23]; 99.76% [95.36% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.44% [5.04% to 6.06%]; 1.50% [0.00% to 6.90%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.65% [2.37% to 2.99%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.72% [1.46% to 5.39%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.66% [-0.27% to 5.54%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.03% [1.45% to 5.65%]; 1.27% [0.63% to 1.83%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.72% [1.46% to 5.39%]; longest spell 100 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 2.88% [-1.44% to 8.70%]; 16.89% [9.25% to 26.04%]; 10.52% [6.45% to 14.42%]; 10.39% [5.28% to 20.75%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.81% [6.89% to 12.44%]; 10.96% [5.13% to 12.85%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 95.43% [44.44% to 228.42%]; 53.37% [6.55% to 222.47%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.04% [0.72% to 8.12%]; 1.41% [-0.02% to 5.63%]; 0.98% [-1.19% to 98.01%]; 12.99% [-21.77% to 124.91%]; 5.99% [-11.07% to 100.54%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.10% [-0.12% to 7.14%]; 0.48% [-2.58% to 5.47%]; -0.35% [-6.49% to 3.92%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.10% [-0.12% to 7.14%]; 0.48% [-2.58% to 5.47%]; -0.35% [-6.49% to 3.92%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.26% [-5.41% to 3.20%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would fail) | -0.26% [-5.41% to 3.20%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.70% [0.66% to 10.55%]; 6.06% [3.40% to 11.54%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.59% [-12.16% to 0.41%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 35.36% [-11.58% to 207.69%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 19.41% [15.79% to 22.18%] | median ≥ 2.00%* | PASS | 19.41% [15.79% to 22.18%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.73% [-0.27% to 3.77%]; 0.01% [-1.53% to 1.99%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.73% [-0.27% to 3.77%]; -0.00% [-1.53% to 1.99%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 22.02% [4.32% to 47.94%]; 1.69% [0.72% to 7.14%]; -26.35% [-30.83% to -9.38%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.38% [-4.62% to -0.33%] | median ≤ -0.50%* | PASS | -3.38% [-4.62% to -0.33%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 1.03% [-0.22% to 6.82%] | median ≥ +0.50%* | PASS | 1.03% [-0.22% to 6.82%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.06% [-3.90% to 2.25%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -3.06% [-3.90% to 2.25%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.79% [0.48% to 2.39%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -19.12% [-35.30% to -8.52%]; -22.77% [-35.83% to 71.45%]; -42.34% [-53.66% to -7.99%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m738 [673 to 1,049]) | ≥ baseline 16 - 2* | PASS | 16/16 (m738 [673 to 1,049]) | PASS |
| AUTO2 | T2 | info | final population | 6,241,213 [4,433,191 to 9,587,503] | ≥ 75.00% of baseline 5,989,456* | PASS | 5,989,456 [4,433,191 to 9,587,503] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.29%] (16/16 runs observed) | - | info | 0.05% [0.00% to 0.99%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 44 total; 15/16 runs with failures (16/16 runs observed) | - | info | 48 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,641,496 [2,608,881 to 5,039,026] | ≥ 75.00% of baseline 3,569,164* | PASS | 3,569,164 [2,608,881 to 5,328,017] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 101.13% [78.70% to 135.95%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.40%] (16/16 runs observed) | - | info | 0.06% [0.00% to 1.23%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 42 total; 15/16 runs with failures (16/16 runs observed) | - | info | 42 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 4,784 [3,644 to 7,829] | ≥ 75.00% of baseline 4,784* | PASS | 4,784 [3,644 to 7,829] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 102.34% [58.55% to 162.10%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 1.66%] (16/16 runs observed) | - | info | 0.00% [0.00% to 1.66%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 13/16 runs with failures (16/16 runs observed) | - | info | 18 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 57,292 [17,176 to 129,673] | ≥ 75.00% of baseline 57,292* | PASS | 57,292 [17,176 to 129,673] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 99.67% [84.13% to 153.65%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 1.04%] (16/16 runs observed) | - | info | 0.05% [0.00% to 1.04%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 14/16 runs with failures (16/16 runs observed) | - | info | 26 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 27,004 [6,445 to 44,359] | ≥ 75.00% of baseline 27,004* | PASS | 27,004 [6,445 to 44,359] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 76.38% [64.52% to 88.33%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.86%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.86%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 14/16 runs with failures (16/16 runs observed) | - | info | 26 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdicts none
time per run (median s): AUTO2 341.8, ZERO_SLACK 283.9, ZERO_HOT 36.1, SHOCK 88.8, HIGH 79.8; total 227.2 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6241213.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 488561.8212335826,
     "budget_revenue_sum": 980074039.4094676,
     "cb_remittance_share": 0.0004984948091553981,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 44218.936438158,
     "budget_revenue_sum": 995814546.2345229,
     "cb_remittance_share": 4.4404790636332056e-05,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4231.7801585381,
     "budget_revenue_sum": 1526705056.8210764,
     "cb_remittance_share": 2.771838699054003e-06,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 483179.8479868,
     "budget_revenue_sum": 859656853.6380568,
     "cb_remittance_share": 0.0005620612991590646,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 170968.9374472,
     "budget_revenue_sum": 564499238.5716362,
     "cb_remittance_share": 0.00030286832251502437,
     "bank_failures": 8
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1283856.386949344,
     "budget_revenue_sum": 975979993.7876806,
     "cb_remittance_share": 0.0013154535903618537,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 117735.8319301,
     "budget_revenue_sum": 1561093210.8023312,
     "cb_remittance_share": 7.54188354131584e-05,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2655201.4002334094,
     "budget_revenue_sum": 1160833265.8962479,
     "cb_remittance_share": 0.0022873236650255715,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 541634.572886705,
     "budget_revenue_sum": 1128610964.8316028,
     "cb_remittance_share": 0.00047991255602192466,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 77823.592297487,
     "budget_revenue_sum": 1037033477.4537225,
     "cb_remittance_share": 7.504443587353705e-05,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1151792.4871918,
     "budget_revenue_sum": 1175829901.036475,
     "cb_remittance_share": 0.0009795570653344618,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2572397.95726063,
     "budget_revenue_sum": 904363789.1449643,
     "cb_remittance_share": 0.0028444283021246547,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 155018.76693,
     "budget_revenue_sum": 1085763364.7459803,
     "cb_remittance_share": 0.00014277398921657984,
     "bank_failures": 8
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 270673.478031133,
     "budget_revenue_sum": 976154070.2961388,
     "cb_remittance_share": 0.00027728561122427936,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5433989.813098661,
     "budget_revenue_sum": 1886493367.8874419,
     "cb_remittance_share": 0.0028804711988910004,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 130234.076037,
     "budget_revenue_sum": 811908835.1119906,
     "cb_remittance_share": 0.00016040480212170148,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3641496.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 314967.1196819426,
     "budget_revenue_sum": 556983365.6954676,
     "cb_remittance_share": 0.0005654874796640729,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 44218.936438158,
     "budget_revenue_sum": 713921850.2775229,
     "cb_remittance_share": 6.193806285795674e-05,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4231.7801585381,
     "budget_revenue_sum": 1463298851.0172763,
     "cb_remittance_share": 2.891945247955462e-06,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 449930.50923079,
     "budget_revenue_sum": 669838231.6800567,
     "cb_remittance_share": 0.0006717002523165863,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 76545.220651678,
     "budget_revenue_sum": 432576652.71363616,
     "cb_remittance_share": 0.00017695180766575167,
     "bank_failures": 8
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1249465.7720964442,
     "budget_revenue_sum": 676158765.3436806,
     "cb_remittance_share": 0.0018478881531046349,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1142688343.2993312,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2655201.4002334094,
     "budget_revenue_sum": 717825333.5752478,
     "cb_remittance_share": 0.0036989519261026076,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 541634.572886705,
     "budget_revenue_sum": 775430125.3436028,
     "cb_remittance_share": 0.000698495654455906,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 77823.592297487,
     "budget_revenue_sum": 708929771.6057224,
     "cb_remittance_share": 0.00010977616601037498,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1151792.4871918,
     "budget_revenue_sum": 862696324.317475,
     "cb_remittance_share": 0.0013351076789425808,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2586051.45118893,
     "budget_revenue_sum": 694930481.0678643,
     "cb_remittance_share": 0.003721309572167674,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 155018.76693,
     "budget_revenue_sum": 738807123.5349803,
     "cb_remittance_share": 0.0002098230539362962,
     "bank_failures": 8
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 153316.738352133,
     "budget_revenue_sum": 710054257.6381388,
     "cb_remittance_share": 0.00021592256746986088,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5433989.813098661,
     "budget_revenue_sum": 1344968458.9734418,
     "cb_remittance_share": 0.004040235870844285,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 128474.1875533,
     "budget_revenue_sum": 589818693.2689905,
     "cb_remittance_share": 0.00021781979618389026,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 4784.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 395.1319002103,
     "budget_revenue_sum": 108843.180411258,
     "cb_remittance_share": 0.0036302862404177802,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 53.169521037,
     "budget_revenue_sum": 49235.180207071004,
     "cb_remittance_share": 0.0010799091384124549,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 48397.134469318,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 73245.094653639,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 40136.249784778,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 831.7815405206,
     "budget_revenue_sum": 50202.555144371,
     "cb_remittance_share": 0.016568510071421415,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 57839.119459028,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 227.4919014503,
     "budget_revenue_sum": 46255.747772469,
     "cb_remittance_share": 0.004918132608499329,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 323.24268606472003,
     "budget_revenue_sum": 112648.399239028,
     "cb_remittance_share": 0.0028694831728485835,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 80056.344907731,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 26855.090423708,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 116138.696351439,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 62427.776328458,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 178.964879533,
     "budget_revenue_sum": 71726.568832771,
     "cb_remittance_share": 0.0024950988517274944,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 274.65031428341,
     "budget_revenue_sum": 95853.033239708,
     "cb_remittance_share": 0.0028653273141244066,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 56340.397931539,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 57292.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 781.9866263426,
     "budget_revenue_sum": 429448.769619558,
     "cb_remittance_share": 0.0018209078280404664,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1058.317217648,
     "budget_revenue_sum": 1748327.294093971,
     "cb_remittance_share": 0.0006053312907846856,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4299.9457241081,
     "budget_revenue_sum": 3729642.047416318,
     "cb_remittance_share": 0.0011529111023099,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 18164.8468722201,
     "budget_revenue_sum": 1738308.295313739,
     "cb_remittance_share": 0.010449726852935264,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 789237.481204178,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1004.7848417441,
     "budget_revenue_sum": 327363.248246571,
     "cb_remittance_share": 0.00306932695446403,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 711950.094704128,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 42.7935023092,
     "budget_revenue_sum": 684639.364668769,
     "cb_remittance_share": 6.25051735520695e-05,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 386.777243075,
     "budget_revenue_sum": 854396.708482728,
     "cb_remittance_share": 0.0004526904647863808,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3360.87872869,
     "budget_revenue_sum": 3284959.110092431,
     "cb_remittance_share": 0.0010231112826836475,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2679.51263974,
     "budget_revenue_sum": 387704.646410008,
     "cb_remittance_share": 0.006911221375733381,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1603.15438313,
     "budget_revenue_sum": 810216.791991339,
     "cb_remittance_share": 0.0019786733612244577,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 841715.455937258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 603.267241396,
     "budget_revenue_sum": 1320080.578358771,
     "cb_remittance_share": 0.00045699274065983894,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 500.3881306307,
     "budget_revenue_sum": 3117171.919281908,
     "cb_remittance_share": 0.00016052631795360607,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 794835.748900539,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 27003.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 781.9866263426,
     "budget_revenue_sum": 260630.788678558,
     "cb_remittance_share": 0.0030003616622096105,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 997.133652965,
     "budget_revenue_sum": 385732.483168971,
     "cb_remittance_share": 0.0025850393639993323,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 68.7643207081,
     "budget_revenue_sum": 890028.623886318,
     "cb_remittance_share": 7.726079685824034e-05,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 490137.556249739,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 309035.327355178,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1004.7848417441,
     "budget_revenue_sum": 181960.763244571,
     "cb_remittance_share": 0.0055219862998353245,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 239092.617686128,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 42.7935023092,
     "budget_revenue_sum": 262849.549400769,
     "cb_remittance_share": 0.00016280607064671955,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2171.392603875,
     "budget_revenue_sum": 253256.658025728,
     "cb_remittance_share": 0.008573881614020238,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 36.51627626,
     "budget_revenue_sum": 646247.769441431,
     "cb_remittance_share": 5.65050712539588e-05,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 67662.731652008,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1603.15438313,
     "budget_revenue_sum": 238041.009193339,
     "cb_remittance_share": 0.006734782332517772,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 218470.725865258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 603.267241396,
     "budget_revenue_sum": 503738.477568771,
     "cb_remittance_share": 0.001197580229145075,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 500.3881306307,
     "budget_revenue_sum": 794313.400491908,
     "cb_remittance_share": 0.0006299630980930401,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 282258.151114539,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.54% [2.29% to 2.87%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [13 to 44]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "3 [0 to 23]; 98.91% [95.36% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.72% [1.46% to 5.39%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.10% [-0.12% to 7.14%]; 0.48% [-2.58% to 5.47%]; -0.35% [-6.49% to 3.92%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.26% [-5.41% to 3.20%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "19.41% [15.79% to 22.18%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.73% [-0.27% to 3.77%]; 0.01% [-1.53% to 1.99%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.38% [-4.62% to -0.33%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "1.03% [-0.22% to 6.82%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.06% [-3.90% to 2.25%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m738 [673 to 1,049])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,241,213 [4,433,191 to 9,587,503]",
   "verdict": "PASS"
  },
  "AUTO2/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "AUTO2/F1": {
   "class": "hard",
   "value": "0/16 []",
   "verdict": "PASS"
  },
  "ZERO_SLACK/T2": {
   "class": "info",
   "value": "3,641,496 [2,608,881 to 5,039,026]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "ZERO_SLACK/F1": {
   "class": "hard",
   "value": "0/16 []",
   "verdict": "PASS"
  },
  "ZERO_HOT/T2": {
   "class": "info",
   "value": "4,784 [3,644 to 7,829]",
   "verdict": "PASS"
  },
  "ZERO_HOT/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "ZERO_HOT/F1": {
   "class": "hard",
   "value": "0/16 []",
   "verdict": "PASS"
  },
  "SHOCK/T2": {
   "class": "info",
   "value": "57,292 [17,176 to 129,673]",
   "verdict": "PASS"
  },
  "SHOCK/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "SHOCK/F1": {
   "class": "hard",
   "value": "0/16 []",
   "verdict": "PASS"
  },
  "HIGH/T2": {
   "class": "info",
   "value": "27,004 [6,445 to 44,359]",
   "verdict": "PASS"
  },
  "HIGH/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "HIGH/F1": {
   "class": "hard",
   "value": "0/16 []",
   "verdict": "PASS"
  },
  "ALL/pairing": {
   "class": "info",
   "value": "64/64",
   "verdict": "PASS"
  }
 }
}
```
