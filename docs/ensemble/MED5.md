# Ensemble baseline: 0.9.297

The ensemble on the model of **0.9.297**: classes snapshot of commit 664445501 (2026-12-07T22:45Z), label MED5, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.293.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.73% [2.17% to 3.38%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (14/16 in band) | 2.78% [1.93% to 2.97%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.36% [1.16% to 4.48%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 24]; 0 [0 to 13] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [12 to 54] | < 12 in every seed* | FAIL | 20 [11 to 40] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 5]; 100.00% [95.96% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 11]; 99.99% [94.69% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.32% [4.76% to 6.26%]; 0.37% [0.00% to 5.79%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.82% [2.27% to 3.50%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.48% [0.47% to 8.16%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.92% [0.16% to 7.33%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.16% [0.92% to 10.81%]; 1.96% [0.93% to 3.65%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.48% [0.47% to 8.16%]; longest spell 104 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.24% [0.37% to 12.59%]; 17.61% [7.69% to 23.67%]; 10.51% [7.38% to 12.85%]; 10.45% [7.29% to 14.63%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 6.47% [0.17% to 9.91%]; 6.78% [1.86% to 10.23%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 126.25% [20.18% to 627.37%]; 61.87% [2.43% to 200.64%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.27% [1.01% to 7.22%]; 3.83% [-1.78% to 7.34%]; 9.77% [-10.86% to 40.77%]; 36.24% [-16.25% to 124.49%]; 32.13% [-15.59% to 133.03%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.97% [-1.17% to 3.60%]; 2.21% [-3.17% to 6.16%]; 0.37% [-7.36% to 4.76%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.22% [-1.91% to 3.78%]; 0.67% [-2.16% to 3.27%]; -3.06% [-6.96% to 3.47%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.65% [-5.93% to 2.49%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.72% [-2.82% to 5.41%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.90% [0.65% to 6.03%]; 5.02% [1.96% to 10.49%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -0.87% [-5.80% to 2.50%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 50.69% [-19.07% to 168.28%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.56% [18.03% to 22.16%] | median ≥ 2.00%* | PASS | 20.26% [16.93% to 23.18%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.57% [-0.26% to 3.10%]; -0.21% [-1.14% to 0.64%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.67% [0.85% to 3.23%]; -0.07% [-0.78% to 0.90%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 22.75% [0.91% to 28.52%]; 1.41% [0.23% to 9.04%]; -25.80% [-29.95% to -22.21%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.52% [-4.57% to -0.12%] | median ≤ -0.50%* | PASS | -3.37% [-5.15% to -2.04%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.79% [-0.52% to 7.63%] | median ≥ +0.50%* | PASS | 0.97% [-3.02% to 6.61%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.11% [-4.42% to 3.70%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -3.12% [-5.65% to -0.85%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.05% [0.45% to 2.46%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -19.57% [-30.54% to -0.61%]; -26.00% [-36.42% to 82.50%]; -47.42% [-52.52% to -23.66%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m748 [586 to 2,288]) | ≥ baseline 16 - 2* | PASS | 16/16 (m746 [640 to 2,024]) | PASS |
| AUTO2 | T2 | info | final population | 4,593,850 [143,151 to 6,832,594] | ≥ 75.00% of baseline 5,023,574* | PASS | 5,023,574 [284,761 to 8,225,705] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 2.00%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.80%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 71 total; 15/16 runs with failures (16/16 runs observed) | - | info | 36 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,883,170 [17,610 to 3,674,652] | ≥ 75.00% of baseline 2,936,628* | PASS | 2,936,628 [79,244 to 4,584,649] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 101.19% [91.59% to 118.74%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.17% [0.00% to 8.89%] (16/16 runs observed) | - | info | 0.05% [0.00% to 1.58%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 38 total; 14/16 runs with failures (16/16 runs observed) | - | info | 27 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,834 [3,147 to 7,848] | ≥ 75.00% of baseline 5,932* | PASS | 5,932 [3,445 to 8,558] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 106.28% [69.83% to 171.23%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 1.01%] (16/16 runs observed) | - | info | 0.00% [0.00% to 0.81%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 10/16 runs with failures (16/16 runs observed) | - | info | 22 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 63,222 [8,356 to 127,174] | ≥ 75.00% of baseline 56,954* | PASS | 56,954 [5,754 to 126,030] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 98.90% [88.08% to 157.80%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.00% to 4.57%] (16/16 runs observed) | - | info | 0.28% [0.00% to 11.00%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 14/16 runs with failures (16/16 runs observed) | - | info | 27 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 25,744 [7,777 to 63,331] | ≥ 75.00% of baseline 26,980* | PASS | 26,980 [5,566 to 88,107] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 76.06% [61.91% to 158.97%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.35% [0.00% to 14.01%] (16/16 runs observed) | - | info | 0.39% [0.00% to 20.09%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 13/16 runs with failures (16/16 runs observed) | - | info | 26 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdicts none
time per run (median s): AUTO2 347.7, ZERO_SLACK 280.0, ZERO_HOT 31.1, SHOCK 90.8, HIGH 77.0; total 215.8 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4593850.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 101610.88508696108,
     "budget_revenue_sum": 2351942434.0923443,
     "cb_remittance_share": 4.3202964330278984e-05,
     "bank_failures": 5
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1130466.5594570166,
     "budget_revenue_sum": 56457043.36825155,
     "cb_remittance_share": 0.020023481429648,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1639541.375441103,
     "budget_revenue_sum": 4815684999.132576,
     "cb_remittance_share": 0.0003404586005389524,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11566169.787838459,
     "budget_revenue_sum": 4077512365.928072,
     "cb_remittance_share": 0.0028365750364084826,
     "bank_failures": 12
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2341830.181129778,
     "budget_revenue_sum": 2809805885.848824,
     "cb_remittance_share": 0.0008334490980049771,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3201.692696611,
     "budget_revenue_sum": 6564559121.96287,
     "cb_remittance_share": 4.877239487263025e-07,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5620665.94590138,
     "budget_revenue_sum": 8034598302.499998,
     "cb_remittance_share": 0.0006995578041720501,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 8034845000.096553,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1892216.11787722,
     "budget_revenue_sum": 6138279926.55992,
     "cb_remittance_share": 0.0003082648788449235,
     "bank_failures": 5
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3755.0372618543,
     "budget_revenue_sum": 7411283953.9803705,
     "cb_remittance_share": 5.066648755021168e-07,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 26021499.276767407,
     "budget_revenue_sum": 14604222203.29135,
     "cb_remittance_share": 0.001781779194711441,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5600991.19724,
     "budget_revenue_sum": 2452611911.3406324,
     "cb_remittance_share": 0.0022836842516101206,
     "bank_failures": 5
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9648549.133756386,
     "budget_revenue_sum": 9253180377.252028,
     "cb_remittance_share": 0.00104272787737677,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8462268.44319672,
     "budget_revenue_sum": 6525028065.397585,
     "cb_remittance_share": 0.0012968938000546507,
     "bank_failures": 7
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 107031.1885765581,
     "budget_revenue_sum": 8729711183.356798,
     "cb_remittance_share": 1.226056467716975e-05,
     "bank_failures": 11
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2247218.8431592598,
     "budget_revenue_sum": 3004377815.637267,
     "cb_remittance_share": 0.0007479814394390993,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2883170.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 595285.0386781611,
     "budget_revenue_sum": 761421690.4623443,
     "cb_remittance_share": 0.0007818073035412177,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 347270.22326181654,
     "budget_revenue_sum": 3904535.594531551,
     "cb_remittance_share": 0.08894021192896322,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1908308.818225503,
     "budget_revenue_sum": 1466366983.442576,
     "cb_remittance_share": 0.0013013855602131634,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 10823966.99293346,
     "budget_revenue_sum": 1812644491.508072,
     "cb_remittance_share": 0.005971367823995211,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1277625.978046778,
     "budget_revenue_sum": 926613126.388824,
     "cb_remittance_share": 0.0013788127338816292,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3201.692696611,
     "budget_revenue_sum": 2635496205.4328694,
     "cb_remittance_share": 1.2148348724657469e-06,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5182038.15643108,
     "budget_revenue_sum": 2696129416.899998,
     "cb_remittance_share": 0.0019220287141814476,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 120866.6275249,
     "budget_revenue_sum": 1430840236.066553,
     "cb_remittance_share": 8.447248300562753e-05,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1035862.03951322,
     "budget_revenue_sum": 2097648046.56992,
     "cb_remittance_share": 0.0004938207061032304,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3755.0372618543,
     "budget_revenue_sum": 2627921195.580371,
     "cb_remittance_share": 1.4289002532380001e-06,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 14621911.858700307,
     "budget_revenue_sum": 1912486918.5963495,
     "cb_remittance_share": 0.007645496403934576,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5391987.1257288605,
     "budget_revenue_sum": 1081072341.6486325,
     "cb_remittance_share": 0.004987628411162655,
     "bank_failures": 5
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6164834.970352386,
     "budget_revenue_sum": 2877570484.3120275,
     "cb_remittance_share": 0.002142374966647005,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8462925.63766272,
     "budget_revenue_sum": 2552137970.197585,
     "cb_remittance_share": 0.0033160141561655167,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 133786.3466492581,
     "budget_revenue_sum": 2773397648.6067977,
     "cb_remittance_share": 4.8239150529483216e-05,
     "bank_failures": 6
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2325463.31801126,
     "budget_revenue_sum": 899479727.239267,
     "cb_remittance_share": 0.0025853426681985386,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5833.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 561.1626398836,
     "budget_revenue_sum": 55636.868186638,
     "cb_remittance_share": 0.010086165130667282,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 166.44713261,
     "budget_revenue_sum": 43422.338411551,
     "cb_remittance_share": 0.0038332143937628784,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 109992.237094758,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 28.48893794,
     "budget_revenue_sum": 73399.114498479,
     "cb_remittance_share": 0.0003881373519920374,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 118705.187689138,
     "cb_remittance_share": 0.0,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 61520.498791151,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 69.137408921,
     "budget_revenue_sum": 103617.523305228,
     "cb_remittance_share": 0.0006672366479687099,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 71144.976513749,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 478.894311373,
     "budget_revenue_sum": 86059.462421778,
     "cb_remittance_share": 0.005564690946196431,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 182166.323903701,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 134.7649215797,
     "budget_revenue_sum": 43322.236888858,
     "cb_remittance_share": 0.003110756305715138,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 505.489857615,
     "budget_revenue_sum": 197027.733709559,
     "cb_remittance_share": 0.0025655771809269695,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 997.001605053,
     "budget_revenue_sum": 128367.415893638,
     "cb_remittance_share": 0.0077667809865323645,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 64287.168276421,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 200580.778792908,
     "cb_remittance_share": 0.0,
     "bank_failures": 10
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 73349.543425779,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 63222.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1685.70052076108,
     "budget_revenue_sum": 548846.770252238,
     "cb_remittance_share": 0.00307134998714918,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8757.47907855956,
     "budget_revenue_sum": 191809.325155551,
     "cb_remittance_share": 0.045657212293810714,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1949.589146503,
     "budget_revenue_sum": 789031.081475858,
     "cb_remittance_share": 0.002470864826840984,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1011.343420459,
     "budget_revenue_sum": 943253.714654879,
     "cb_remittance_share": 0.0010721859927464309,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 516.39074192,
     "budget_revenue_sum": 1217418.472792038,
     "cb_remittance_share": 0.0004241686432896858,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2992.75935412,
     "budget_revenue_sum": 2034158.622109251,
     "cb_remittance_share": 0.001471251711440655,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1136614.123868128,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1187369.630682149,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3397.1667168,
     "budget_revenue_sum": 2207178.293779978,
     "cb_remittance_share": 0.0015391446746162345,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 29552.9054191103,
     "budget_revenue_sum": 1601440.892045801,
     "cb_remittance_share": 0.018453947045998804,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8223.1070301189,
     "budget_revenue_sum": 228476.506173458,
     "cb_remittance_share": 0.03599103981341506,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 919466.229811559,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3235.833493186,
     "budget_revenue_sum": 898718.059775538,
     "cb_remittance_share": 0.0036004990196749523,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3535.4521866962,
     "budget_revenue_sum": 3081561.609955121,
     "cb_remittance_share": 0.0011472923907394114,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 33992.2626132445,
     "budget_revenue_sum": 4076759.798617808,
     "cb_remittance_share": 0.008338058726140622,
     "bank_failures": 6
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 679.88552726,
     "budget_revenue_sum": 685329.944144979,
     "cb_remittance_share": 0.0009920557726515635,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 25744.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1685.70052076108,
     "budget_revenue_sum": 141226.296921238,
     "cb_remittance_share": 0.011936165979776389,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 19115.49339702656,
     "budget_revenue_sum": 136397.981184551,
     "cb_remittance_share": 0.14014498771182443,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1949.589146503,
     "budget_revenue_sum": 295092.659756858,
     "cb_remittance_share": 0.006606701597082647,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1011.343420459,
     "budget_revenue_sum": 314058.141579879,
     "cb_remittance_share": 0.0032202426447899305,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 316049.779874038,
     "cb_remittance_share": 0.0,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2992.75935412,
     "budget_revenue_sum": 776064.235679251,
     "cb_remittance_share": 0.0038563294332209295,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 368175.183722128,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 291242.769079149,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3340.790922,
     "budget_revenue_sum": 557125.450659978,
     "cb_remittance_share": 0.005996478742880004,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4074.3614165843,
     "budget_revenue_sum": 531657.411873801,
     "cb_remittance_share": 0.007663509104903492,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5862.2927385469,
     "budget_revenue_sum": 167203.414636458,
     "cb_remittance_share": 0.03506084341215752,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 231505.200875559,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3235.833493186,
     "budget_revenue_sum": 231737.122246538,
     "cb_remittance_share": 0.013963379979076016,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1080.9087033142,
     "budget_revenue_sum": 483214.904445121,
     "cb_remittance_share": 0.00223691093418448,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3354.5077691281,
     "budget_revenue_sum": 1086845.515167808,
     "cb_remittance_share": 0.003086462355793194,
     "bank_failures": 6
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 679.88552726,
     "budget_revenue_sum": 273732.119836979,
     "cb_remittance_share": 0.0024837623281655998,
     "bank_failures": 2
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.73% [2.17% to 3.38%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [12 to 54]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 5]; 100.00% [95.96% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.48% [0.47% to 8.16%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.97% [-1.17% to 3.60%]; 2.21% [-3.17% to 6.16%]; 0.37% [-7.36% to 4.76%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.65% [-5.93% to 2.49%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.56% [18.03% to 22.16%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.57% [-0.26% to 3.10%]; -0.21% [-1.14% to 0.64%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.52% [-4.57% to -0.12%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.79% [-0.52% to 7.63%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.11% [-4.42% to 3.70%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m748 [586 to 2,288])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,593,850 [143,151 to 6,832,594]",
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
   "value": "2,883,170 [17,610 to 3,674,652]",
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
   "value": "5,834 [3,147 to 7,848]",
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
   "value": "63,222 [8,356 to 127,174]",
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
   "value": "25,744 [7,777 to 63,331]",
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
