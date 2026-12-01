# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit c5b1f84ab (2026-12-01T05:10Z), label SW2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.239.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 3.04% [2.14% to 3.92%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (6/16 in band) | 2.89% [2.14% to 3.44%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 4.01% [2.08% to 5.47%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 2 [0 to 32]; 0 [0 to 2] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 24 [15 to 33] | < 12 in every seed* | FAIL | 20 [12 to 33] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 5]; 98.55% [93.32% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 9]; 98.84% [92.59% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.93% [5.12% to 7.15%]; 0.56% [0.00% to 5.42%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 3.16% [2.24% to 4.02%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.89% [1.58% to 5.86%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.65% [1.54% to 5.58%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.83% [1.91% to 7.38%]; 1.88% [1.33% to 2.63%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.89% [1.58% to 5.86%]; longest spell 102 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.18% [1.24% to 10.46%]; 17.91% [10.26% to 28.02%]; 9.89% [7.38% to 16.24%]; 10.82% [4.92% to 15.61%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.03% [0.28% to 12.17%]; 10.31% [1.11% to 12.20%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 111.06% [45.86% to 294.20%]; 54.32% [-14.09% to 115.91%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 5.11% [0.36% to 10.13%]; 5.59% [1.05% to 9.02%]; 20.00% [-36.06% to 50.90%]; 81.96% [-36.21% to 162.57%]; 65.29% [-24.45% to 139.03%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.92% [-4.60% to 4.25%]; 3.85% [-0.02% to 6.87%]; 0.86% [-3.78% to 6.25%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.38% [-1.38% to 3.64%]; 2.52% [-1.40% to 8.05%]; 0.26% [-3.17% to 6.25%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.13% [-6.40% to 2.41%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (14/16 below) | -1.48% [-3.94% to 1.95%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.96% [1.16% to 8.35%]; 6.12% [2.45% to 10.41%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.21% [-11.34% to 4.16%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 83.54% [-42.18% to 253.21%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.62% [14.35% to 20.51%] | median ≥ 2.00%* | PASS | 17.80% [14.62% to 21.25%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.44% [0.05% to 5.88%]; 0.15% [-1.94% to 1.38%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 2.68% [0.96% to 5.61%]; -0.32% [-1.92% to 0.95%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.94% [10.98% to 28.99%]; 1.76% [0.79% to 5.97%]; -26.46% [-31.25% to -20.77%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.02% [-4.76% to -1.55%] | median ≤ -0.50%* | PASS | -2.63% [-4.03% to -1.26%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.67% [-1.60% to 6.48%] | median ≥ +0.50%* | PASS | 0.46% [-2.19% to 3.69%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.47% [-6.42% to -1.88%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.05% [-4.95% to 3.14%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.06% [0.71% to 2.41%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -18.01% [-42.54% to -3.90%]; -8.65% [-44.74% to 29.04%]; -42.89% [-60.32% to -26.78%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m614 [466 to 1,271]) | ≥ baseline 16 - 2* | PASS | 16/16 (m614 [491 to 872]) | PASS |
| AUTO2 | T2 | info | final population | 6,918,400 [3,086,452 to 11,646,871] | ≥ 75.00% of baseline 7,565,202* | PASS | 7,565,202 [6,041,669 to 12,959,318] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.35%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.11%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 16/16 runs with failures (16/16 runs observed) | - | info | 42 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,894,742 [1,378,058 to 7,064,653] | ≥ 75.00% of baseline 5,747,831* | PASS | 5,747,831 [3,396,976 to 12,862,492] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 99.22% [85.52% to 114.44%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.88%] (16/16 runs observed) | - | info | 0.05% [0.00% to 0.38%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 14/16 runs with failures (16/16 runs observed) | - | info | 29 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 11,468 [6,180 to 20,512] | ≥ 75.00% of baseline 16,621* | FAIL | 16,621 [8,155 to 21,372] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 100.92% [47.16% to 265.37%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.23% [0.00% to 4.34%] (16/16 runs observed) | - | info | 0.15% [0.00% to 7.31%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 19 total; 11/16 runs with failures (16/16 runs observed) | - | info | 14 total; 9/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 170,922 [5,486 to 1,018,789] | ≥ 75.00% of baseline 198,361* | PASS | 198,361 [55,095 to 591,796] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 105.09% [78.48% to 144.64%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.54% [0.00% to 22.57%] (16/16 runs observed) | - | info | 0.27% [0.00% to 11.09%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 13/16 runs with failures (16/16 runs observed) | - | info | 27 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 61,681 [8,268 to 453,406] | ≥ 75.00% of baseline 75,056* | PASS | 75,056 [15,490 to 428,345] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 82.99% [44.01% to 151.99%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 24.61%] (16/16 runs observed) | - | info | 0.08% [0.00% to 3.78%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 13/16 runs with failures (16/16 runs observed) | - | info | 27 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict SHOCK K2 (info) PASS -> FAIL
changed verdict HIGH R2 (info) FAIL -> PASS
changed verdict ZERO_HOT T2 (info) PASS -> FAIL
time per run (median s): AUTO2 378.7, ZERO_SLACK 328.6, ZERO_HOT 46.0, SHOCK 91.7, HIGH 67.2; total 243.2 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6918400.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 857424.8614736592,
     "budget_revenue_sum": 6519305952.129479,
     "cb_remittance_share": 0.0001315208808682446,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 864656.25204288,
     "budget_revenue_sum": 16026945270.473295,
     "cb_remittance_share": 5.395015940036e-05,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4450753.208138753,
     "budget_revenue_sum": 35785926726.3287,
     "cb_remittance_share": 0.00012437160681000922,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 64808.4293675105,
     "budget_revenue_sum": 6572684658.292427,
     "cb_remittance_share": 9.860267567491611e-06,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 245412.86678428,
     "budget_revenue_sum": 8147356664.531564,
     "cb_remittance_share": 3.0121777760467065e-05,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 403499.5306706299,
     "budget_revenue_sum": 16353068713.741924,
     "cb_remittance_share": 2.467423929623425e-05,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 16706162.772833442,
     "budget_revenue_sum": 4764647710.355188,
     "cb_remittance_share": 0.0035062745009511007,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 800064.7364424748,
     "budget_revenue_sum": 19169231919.921665,
     "cb_remittance_share": 4.173692194787449e-05,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1609323.778169303,
     "budget_revenue_sum": 13029984824.099705,
     "cb_remittance_share": 0.00012350925959581828,
     "bank_failures": 8
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9183543.253733246,
     "budget_revenue_sum": 22721826266.51686,
     "cb_remittance_share": 0.0004041727608518079,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 269709.958417,
     "budget_revenue_sum": 11684161992.417343,
     "cb_remittance_share": 2.3083380613178194e-05,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 249323.5334802463,
     "budget_revenue_sum": 3288484219.649425,
     "cb_remittance_share": 7.581715976938028e-05,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5678075.242938376,
     "budget_revenue_sum": 21674644031.77353,
     "cb_remittance_share": 0.00026196855803558807,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1229278.183284634,
     "budget_revenue_sum": 7851848778.122662,
     "cb_remittance_share": 0.0001565590751963703,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 201889.002900062,
     "budget_revenue_sum": 30807791070.577538,
     "cb_remittance_share": 6.553180084789419e-06,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 18476862.829388592,
     "budget_revenue_sum": 49471776128.03828,
     "cb_remittance_share": 0.0003734829083469428,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4894742.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1745139.486555559,
     "budget_revenue_sum": 1896472673.1174798,
     "cb_remittance_share": 0.0009202028119323467,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 864656.25204288,
     "budget_revenue_sum": 5153964722.753296,
     "cb_remittance_share": 0.00016776526393858836,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4450753.208138753,
     "budget_revenue_sum": 12735907654.8287,
     "cb_remittance_share": 0.0003494649402903995,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 64808.4293675105,
     "budget_revenue_sum": 2785037599.8224273,
     "cb_remittance_share": 2.3270217023871655e-05,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 245412.86678428,
     "budget_revenue_sum": 3410271512.1715636,
     "cb_remittance_share": 7.196285278411984e-05,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 403499.5306706299,
     "budget_revenue_sum": 6383049621.551925,
     "cb_remittance_share": 6.321422432754426e-05,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 16920912.55820465,
     "budget_revenue_sum": 1931669111.575188,
     "cb_remittance_share": 0.00875973657020711,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 800064.7364424748,
     "budget_revenue_sum": 5502335073.251667,
     "cb_remittance_share": 0.00014540458292549376,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1609323.778169303,
     "budget_revenue_sum": 3945862149.7597055,
     "cb_remittance_share": 0.0004078509884759424,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9183543.253733246,
     "budget_revenue_sum": 7014702578.046859,
     "cb_remittance_share": 0.001309184979912615,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 269709.958417,
     "budget_revenue_sum": 4239247986.5273433,
     "cb_remittance_share": 6.362212337522105e-05,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 249323.5334802463,
     "budget_revenue_sum": 1339778338.304425,
     "cb_remittance_share": 0.00018609312178892304,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5678075.242938376,
     "budget_revenue_sum": 7571286679.533528,
     "cb_remittance_share": 0.0007499485204129407,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1229278.183284634,
     "budget_revenue_sum": 3586852198.3726616,
     "cb_remittance_share": 0.000342717824794217,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 201889.002900062,
     "budget_revenue_sum": 13584981395.777538,
     "cb_remittance_share": 1.4861190973939266e-05,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 18476862.829388592,
     "budget_revenue_sum": 15521519907.538279,
     "cb_remittance_share": 0.001190402933440494,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 11468.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 750.4408283502,
     "budget_revenue_sum": 53150.199793008,
     "cb_remittance_share": 0.014119247552648368,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 241.1415524694,
     "budget_revenue_sum": 71411.810632191,
     "cb_remittance_share": 0.0033767740984948264,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 780.2788300928,
     "budget_revenue_sum": 341728.350309899,
     "cb_remittance_share": 0.002283330690547618,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 326.9987624276,
     "budget_revenue_sum": 87472.06237156,
     "cb_remittance_share": 0.003738322311855287,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 147086.272312458,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 177.9737278088,
     "budget_revenue_sum": 118360.837816241,
     "cb_remittance_share": 0.001503653835951296,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 441.4698401863,
     "budget_revenue_sum": 221766.616042709,
     "cb_remittance_share": 0.0019906956604382664,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 685.4882514087,
     "budget_revenue_sum": 235260.06070307,
     "cb_remittance_share": 0.0029137468100625835,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 142964.000301008,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 94.4934234429,
     "budget_revenue_sum": 187792.291493601,
     "cb_remittance_share": 0.0005031805229668857,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 133855.085118549,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 250960.86705484,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3417.3086525497,
     "budget_revenue_sum": 180133.354796978,
     "cb_remittance_share": 0.018970993220002088,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 261.79882216,
     "budget_revenue_sum": 116700.62416535101,
     "cb_remittance_share": 0.002243336948987196,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 16836.1749329,
     "budget_revenue_sum": 388139.822037779,
     "cb_remittance_share": 0.04337657199023829,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 555.3262190123,
     "budget_revenue_sum": 160558.04511949,
     "cb_remittance_share": 0.003458725587989172,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 170922.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 41015.7420678792,
     "budget_revenue_sum": 181764.040444708,
     "cb_remittance_share": 0.2256537760028285,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7975.11377338,
     "budget_revenue_sum": 7110690.235495491,
     "cb_remittance_share": 0.001121566755020411,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2330085.144327083,
     "budget_revenue_sum": 144090046.4306993,
     "cb_remittance_share": 0.016171034724787512,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5551.1287171805,
     "budget_revenue_sum": 1458643.40573706,
     "cb_remittance_share": 0.003805679095622063,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 112461.520469568,
     "budget_revenue_sum": 4525702.126913538,
     "cb_remittance_share": 0.02484951888476697,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 533048.3594517799,
     "budget_revenue_sum": 10530104.197695142,
     "cb_remittance_share": 0.05062137557655459,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1939088.691737909,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 121866.7563230048,
     "budget_revenue_sum": 10519423.99353677,
     "cb_remittance_share": 0.01158492674103457,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 104734.688987376,
     "budget_revenue_sum": 15147803.168385409,
     "cb_remittance_share": 0.006914183385084187,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1338189.1137903656,
     "budget_revenue_sum": 16175857.1985291,
     "cb_remittance_share": 0.08272755485947599,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1875233.871923149,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 135.8335139363,
     "budget_revenue_sum": 1793314.70474504,
     "cb_remittance_share": 7.574438194082158e-05,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1668.2460019758,
     "budget_revenue_sum": 7574068.655438078,
     "cb_remittance_share": 0.00022025757593021318,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3390.950152277,
     "budget_revenue_sum": 2664304.567231551,
     "cb_remittance_share": 0.001272733678417441,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 558085.346490362,
     "budget_revenue_sum": 39707194.57733898,
     "cb_remittance_share": 0.014055018301616881,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 504.0825605923,
     "budget_revenue_sum": 8638361.88531819,
     "cb_remittance_share": 5.8353952668855155e-05,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 61681.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 41998.8945477792,
     "budget_revenue_sum": 170633.696809708,
     "cb_remittance_share": 0.2461348217440116,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1449.53163238,
     "budget_revenue_sum": 1611047.775285491,
     "cb_remittance_share": 0.0008997446597281269,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 599028.151499623,
     "budget_revenue_sum": 30713811.6566993,
     "cb_remittance_share": 0.019503543167979375,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5551.1287171805,
     "budget_revenue_sum": 639440.77656706,
     "cb_remittance_share": 0.008681224158056703,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5160.34718828,
     "budget_revenue_sum": 1362163.688673538,
     "cb_remittance_share": 0.003788345872958262,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6454.1493419799,
     "budget_revenue_sum": 2188410.763825141,
     "cb_remittance_share": 0.002949240356823433,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 835577.755087909,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1029.1823580048,
     "budget_revenue_sum": 2175734.51869677,
     "cb_remittance_share": 0.000473027545024778,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1595.814885376,
     "budget_revenue_sum": 2571543.944265408,
     "cb_remittance_share": 0.0006205668345410537,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1381.6816133657,
     "budget_revenue_sum": 3245150.284159101,
     "cb_remittance_share": 0.0004257681439624692,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 680719.479233149,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 135.8335139363,
     "budget_revenue_sum": 976587.77477504,
     "cb_remittance_share": 0.00013908991843317888,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1668.2460019758,
     "budget_revenue_sum": 2152466.708388078,
     "cb_remittance_share": 0.000775039165750955,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2024.204049117,
     "budget_revenue_sum": 726503.705361551,
     "cb_remittance_share": 0.002786226737976012,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 68719.457305572,
     "budget_revenue_sum": 7512842.624138979,
     "cb_remittance_share": 0.00914693156020258,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 504.0825605923,
     "budget_revenue_sum": 786978.84790819,
     "cb_remittance_share": 0.0006405287282271492,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "3.04% [2.14% to 3.92%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "24 [15 to 33]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 5]; 98.55% [93.32% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.89% [1.58% to 5.86%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.92% [-4.60% to 4.25%]; 3.85% [-0.02% to 6.87%]; 0.86% [-3.78% to 6.25%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.13% [-6.40% to 2.41%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.62% [14.35% to 20.51%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.44% [0.05% to 5.88%]; 0.15% [-1.94% to 1.38%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.02% [-4.76% to -1.55%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.67% [-1.60% to 6.48%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.47% [-6.42% to -1.88%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m614 [466 to 1,271])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,918,400 [3,086,452 to 11,646,871]",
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
   "value": "4,894,742 [1,378,058 to 7,064,653]",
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
   "value": "11,468 [6,180 to 20,512]",
   "verdict": "FAIL"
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
   "value": "170,922 [5,486 to 1,018,789]",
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
   "value": "61,681 [8,268 to 453,406]",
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
