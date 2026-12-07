# Ensemble baseline: 0.9.297

The ensemble on the model of **0.9.297**: classes snapshot of commit fcebd225b (2026-12-07T20:51Z), label HO2b, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.293.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.61% [1.82% to 3.17%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (15/16 in band) | 2.78% [1.93% to 2.97%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.52% [1.15% to 3.39%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 4 [0 to 14]; 0 [0 to 9] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 18 [12 to 29] | < 12 in every seed* | FAIL | 20 [11 to 40] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 10]; 100.00% [93.35% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 11]; 99.99% [94.69% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.15% [4.38% to 5.68%]; 0.62% [0.00% to 3.80%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.69% [1.91% to 3.25%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.16% [0.86% to 5.97%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.92% [0.16% to 7.33%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.04% [1.08% to 7.58%]; 2.00% [1.23% to 2.77%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.16% [0.86% to 5.97%]; longest spell 94 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.94% [0.80% to 9.40%]; 16.61% [9.36% to 23.21%]; 9.91% [6.02% to 13.44%]; 10.27% [5.00% to 14.03%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 5.06% [0.06% to 10.17%]; 6.00% [0.06% to 10.51%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 80.76% [24.04% to 315.49%]; 44.29% [-3.20% to 128.01%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.32% [0.79% to 7.25%]; 2.02% [-1.87% to 8.26%]; 7.38% [-17.44% to 61.90%]; 16.97% [-16.29% to 190.87%]; 11.64% [-28.97% to 253.77%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.72% [-2.03% to 5.05%]; 0.77% [-2.09% to 6.92%]; -1.85% [-7.08% to 5.35%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.22% [-1.91% to 3.78%]; 0.67% [-2.16% to 3.27%]; -3.06% [-6.96% to 3.47%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.49% [-2.95% to 1.52%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would fail) | -0.72% [-2.82% to 5.41%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.08% [0.93% to 8.65%]; 5.94% [2.34% to 8.23%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.92% [-8.18% to 2.79%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 33.18% [-29.08% to 251.72%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 19.26% [17.29% to 22.62%] | median ≥ 2.00%* | PASS | 20.26% [16.93% to 23.18%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.88% [-1.57% to 2.79%]; -0.11% [-2.12% to 0.85%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.67% [0.85% to 3.23%]; -0.07% [-0.78% to 0.90%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 19.23% [-0.26% to 27.94%]; 1.32% [-0.22% to 2.93%]; -26.72% [-33.53% to -23.90%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.75% [-4.87% to -3.16%] | median ≤ -0.50%* | PASS | -3.37% [-5.15% to -2.04%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 1.80% [-1.45% to 7.62%] | median ≥ +0.50%* | PASS | 0.97% [-3.02% to 6.61%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.18% [-5.35% to -2.44%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.12% [-5.65% to -0.85%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.02% [0.37% to 2.01%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -20.23% [-27.46% to -16.32%]; -27.82% [-50.38% to 8.91%]; -46.79% [-58.93% to -36.39%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 15/16 (m773 [640 to 1,296]) | ≥ baseline 16 - 2* | PASS | 16/16 (m746 [640 to 2,024]) | PASS |
| AUTO2 | T2 | info | final population | 4,522,988 [30,891 to 5,794,602] | ≥ 75.00% of baseline 5,023,574* | PASS | 5,023,574 [284,761 to 8,225,705] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 21.60%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.80%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 40 total; 13/16 runs with failures (16/16 runs observed) | - | info | 36 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,239,528 [12,657 to 4,072,382] | ≥ 75.00% of baseline 2,936,628* | PASS | 2,936,628 [79,244 to 4,584,649] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 101.68% [76.82% to 112.97%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 15.02%] (16/16 runs observed) | - | info | 0.05% [0.00% to 1.58%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 13/16 runs with failures (16/16 runs observed) | - | info | 27 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 6,310 [3,556 to 7,746] | ≥ 75.00% of baseline 5,932* | PASS | 5,932 [3,445 to 8,558] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 109.01% [93.57% to 152.26%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 0.68%] (16/16 runs observed) | - | info | 0.00% [0.00% to 0.81%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 12/16 runs with failures (16/16 runs observed) | - | info | 22 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 41,585 [6,567 to 125,845] | ≥ 75.00% of baseline 56,954* | FAIL | 56,954 [5,754 to 126,030] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 101.66% [83.78% to 152.46%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.13% [0.00% to 7.10%] (16/16 runs observed) | - | info | 0.28% [0.00% to 11.00%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 28 total; 12/16 runs with failures (16/16 runs observed) | - | info | 27 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 22,032 [5,871 to 46,267] | ≥ 75.00% of baseline 26,980* | PASS | 26,980 [5,566 to 88,107] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 75.59% [64.30% to 127.62%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.31% [0.00% to 13.23%] (16/16 runs observed) | - | info | 0.39% [0.00% to 20.09%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 27 total; 11/16 runs with failures (16/16 runs observed) | - | info | 26 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict SHOCK T2 (info) PASS -> FAIL
time per run (median s): AUTO2 404.1, ZERO_SLACK 314.1, ZERO_HOT 41.5, SHOCK 97.0, HIGH 73.5; total 273.8 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4522988.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1859.13475107825,
     "budget_revenue_sum": 259294906.1851867,
     "cb_remittance_share": 7.1699624895464325e-06,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2360393.472294386,
     "budget_revenue_sum": 10927118.35514862,
     "cb_remittance_share": 0.21601243764164227,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 13282104.8297285,
     "budget_revenue_sum": 4764658378.98738,
     "cb_remittance_share": 0.0027876300404461127,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 538.052698449,
     "budget_revenue_sum": 8676304238.22565,
     "cb_remittance_share": 6.201404234748626e-08,
     "bank_failures": 5
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2510851.396061283,
     "budget_revenue_sum": 1387159693.806557,
     "cb_remittance_share": 0.001810066575082759,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 72699.11428,
     "budget_revenue_sum": 5499702849.451979,
     "cb_remittance_share": 1.321873495169728e-05,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 10047200.180159,
     "budget_revenue_sum": 2869714950.575412,
     "cb_remittance_share": 0.003501114345222482,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1118972.8872313169,
     "budget_revenue_sum": 4402719408.540135,
     "cb_remittance_share": 0.00025415494002656617,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 85048.5761144333,
     "budget_revenue_sum": 1795473095.1846323,
     "cb_remittance_share": 4.7368337817218905e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2628534.510081174,
     "budget_revenue_sum": 5586652809.833261,
     "cb_remittance_share": 0.0004705025709588753,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4147580.841364556,
     "budget_revenue_sum": 6881667125.443182,
     "cb_remittance_share": 0.0006027000094250345,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7178690.5254549,
     "budget_revenue_sum": 2209929707.3009987,
     "cb_remittance_share": 0.0032483795759378612,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12041.7291905857,
     "budget_revenue_sum": 5140826904.383071,
     "cb_remittance_share": 2.3423720375255034e-06,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3871043.318767591,
     "budget_revenue_sum": 6084915101.075825,
     "cb_remittance_share": 0.000636170473123476,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 41577.445295584,
     "budget_revenue_sum": 5843758164.7470045,
     "cb_remittance_share": 7.114847008283757e-06,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3541948.791347383,
     "budget_revenue_sum": 3211898508.5687165,
     "cb_remittance_share": 0.001102758627614838,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2239528.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1859.13475107825,
     "budget_revenue_sum": 35907867.20218671,
     "cb_remittance_share": 5.177513720349931e-05,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 422859.529877286,
     "budget_revenue_sum": 2815608.549498621,
     "cb_remittance_share": 0.15018406232378614,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1891670.254765,
     "budget_revenue_sum": 1429028399.1173801,
     "cb_remittance_share": 0.0013237457393662465,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 71121.538916509,
     "budget_revenue_sum": 2999896866.4556503,
     "cb_remittance_share": 2.3707994668676202e-05,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1466173.789783383,
     "budget_revenue_sum": 398375412.52055705,
     "cb_remittance_share": 0.003680382231691383,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 80399.4835983,
     "budget_revenue_sum": 2134146712.1019783,
     "cb_remittance_share": 3.767289434338485e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4774125.7404308,
     "budget_revenue_sum": 1022377243.1454116,
     "cb_remittance_share": 0.004669632244300435,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1115934.065872317,
     "budget_revenue_sum": 1788234997.900135,
     "cb_remittance_share": 0.0006240421796814855,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 313021.6228451733,
     "budget_revenue_sum": 369966824.7136323,
     "cb_remittance_share": 0.0008460802481072819,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 466966.7498861741,
     "budget_revenue_sum": 1985076037.9532607,
     "cb_remittance_share": 0.00023523872182127918,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4923164.538797456,
     "budget_revenue_sum": 2590579744.113182,
     "cb_remittance_share": 0.001900410342505312,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6653664.58873289,
     "budget_revenue_sum": 647374091.3589985,
     "cb_remittance_share": 0.010277928445924057,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 103009.4083452857,
     "budget_revenue_sum": 1271763116.415071,
     "cb_remittance_share": 8.099732333459659e-05,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1630381.440240691,
     "budget_revenue_sum": 2842152579.185825,
     "cb_remittance_share": 0.0005736431788288217,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 226877.749085184,
     "budget_revenue_sum": 1255366361.8330047,
     "cb_remittance_share": 0.00018072632498604773,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1545338.386294383,
     "budget_revenue_sum": 1203780438.2187169,
     "cb_remittance_share": 0.0012837377458808712,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 6310.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 413.57656866141,
     "budget_revenue_sum": 65554.700749908,
     "cb_remittance_share": 0.006308877379201374,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 211.0955716504,
     "budget_revenue_sum": 31881.694136921,
     "cb_remittance_share": 0.006621215633768285,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 68681.706020348,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66002.744353149,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 113967.184375058,
     "cb_remittance_share": 0.0,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 49402.586844821,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 110271.968498058,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 64435.125177739,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 52092.741901678,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 62982.203956271,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 351.7634320632,
     "budget_revenue_sum": 52065.345904648,
     "cb_remittance_share": 0.0067561912045569885,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 37.17271690737,
     "budget_revenue_sum": 123901.283890339,
     "cb_remittance_share": 0.0003000188193390342,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 89659.171958608,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 64862.525838071,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 83887.841935828,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 70525.834150649,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 41585.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1859.13475107825,
     "budget_revenue_sum": 209781.353268708,
     "cb_remittance_share": 0.008862249776303486,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 10146.996412006,
     "budget_revenue_sum": 142819.429153621,
     "cb_remittance_share": 0.07104773119553347,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1004452.241240148,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8.078499449,
     "budget_revenue_sum": 1501935.755170549,
     "cb_remittance_share": 5.378725036133562e-06,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 864.8059202295,
     "budget_revenue_sum": 432617.352096658,
     "cb_remittance_share": 0.0019990088609212323,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 782029.444867221,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 340169.511471658,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 589.23336219,
     "budget_revenue_sum": 1988624.791878039,
     "cb_remittance_share": 0.0002963019291505128,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1370.6277937333,
     "budget_revenue_sum": 415667.502593278,
     "cb_remittance_share": 0.0032974138829285162,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1954.1101360528,
     "budget_revenue_sum": 1443291.022370771,
     "cb_remittance_share": 0.0013539266203173286,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2003.3275078321,
     "budget_revenue_sum": 550621.075405848,
     "cb_remittance_share": 0.003638305174489555,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 456255.009818539,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 419.15953787,
     "budget_revenue_sum": 327190.238177008,
     "cb_remittance_share": 0.001281088152890543,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5729.4484744,
     "budget_revenue_sum": 2576220.335343681,
     "cb_remittance_share": 0.002223974555202656,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1872.310914033,
     "budget_revenue_sum": 1603682.994590828,
     "cb_remittance_share": 0.0011675068703404885,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5713.606142353,
     "budget_revenue_sum": 1504744.463495749,
     "cb_remittance_share": 0.0037970607508197294,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 22032.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1859.13475107825,
     "budget_revenue_sum": 143563.392993708,
     "cb_remittance_share": 0.012949922067944793,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 15022.306298356,
     "budget_revenue_sum": 113579.737861621,
     "cb_remittance_share": 0.13226220258280846,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 374336.045790148,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8.078499449,
     "budget_revenue_sum": 502020.334360549,
     "cb_remittance_share": 1.6091976551686957e-05,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1069.55400471785,
     "budget_revenue_sum": 189902.363958658,
     "cb_remittance_share": 0.005632125806241639,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 275981.798348221,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 186924.958858658,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 589.23336219,
     "budget_revenue_sum": 516410.569608039,
     "cb_remittance_share": 0.0011410172387393896,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1370.6277937333,
     "budget_revenue_sum": 217560.973166278,
     "cb_remittance_share": 0.006299970871548517,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1954.1101360528,
     "budget_revenue_sum": 391258.603480771,
     "cb_remittance_share": 0.00499442087322391,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2155.9149130761,
     "budget_revenue_sum": 215664.196307848,
     "cb_remittance_share": 0.009996628786721085,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 227799.369294539,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 423.64925005,
     "budget_revenue_sum": 141133.120026008,
     "cb_remittance_share": 0.0030017705976593586,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1717.82467639,
     "budget_revenue_sum": 614552.219173681,
     "cb_remittance_share": 0.002795246071521416,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1632.381529884,
     "budget_revenue_sum": 507876.189019828,
     "cb_remittance_share": 0.0032141328244476336,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3853.008702253,
     "budget_revenue_sum": 531370.450305749,
     "cb_remittance_share": 0.007251078226190392,
     "bank_failures": 2
    }
   }
  }
 },
 "takeoffs": 15,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.61% [1.82% to 3.17%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "18 [12 to 29]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 10]; 100.00% [93.35% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.16% [0.86% to 5.97%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.72% [-2.03% to 5.05%]; 0.77% [-2.09% to 6.92%]; -1.85% [-7.08% to 5.35%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.49% [-2.95% to 1.52%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "19.26% [17.29% to 22.62%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.88% [-1.57% to 2.79%]; -0.11% [-2.12% to 0.85%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.75% [-4.87% to -3.16%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "1.80% [-1.45% to 7.62%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.18% [-5.35% to -2.44%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "15/16 (m773 [640 to 1,296])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,522,988 [30,891 to 5,794,602]",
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
   "value": "2,239,528 [12,657 to 4,072,382]",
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
   "value": "6,310 [3,556 to 7,746]",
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
   "value": "41,585 [6,567 to 125,845]",
   "verdict": "FAIL"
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
   "value": "22,032 [5,871 to 46,267]",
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
