# Ensemble baseline: 0.9.362

The ensemble on the model of **0.9.362**: classes snapshot of commit 6d9e8ae53 (2026-12-19T19:10Z), label GDV2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.356.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.68% [2.13% to 3.31%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (13/16 in band) | 2.59% [2.09% to 3.24%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.03% [1.62% to 4.72%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 15]; 0 [0 to 5] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 19 [14 to 43] | < 12 in every seed* | FAIL | 26 [12 to 45] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 6 [0 to 12]; 99.31% [94.09% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 5 [0 to 16]; 98.92% [95.61% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.55% [4.88% to 6.30%]; 1.88% [0.00% to 4.17%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.79% [2.23% to 3.41%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.05% [0.35% to 7.24%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.65% [1.33% to 6.56%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.80% [0.37% to 7.49%]; 1.35% [1.01% to 2.06%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.05% [0.35% to 7.24%]; longest spell 110 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.29% [0.39% to 11.27%]; 16.88% [7.85% to 29.72%]; 9.43% [5.62% to 13.60%]; 12.28% [4.93% to 22.99%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.50% [1.01% to 12.92%]; 10.47% [0.80% to 13.47%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 129.91% [8.60% to 374.97%]; 61.57% [-38.36% to 228.90%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.05% [-0.49% to 6.68%]; 1.96% [-1.39% to 7.05%]; 10.12% [-20.11% to 56.53%]; 31.63% [-14.18% to 115.29%]; 26.47% [-21.12% to 167.23%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.97% [-2.27% to 4.65%]; 1.48% [-1.50% to 5.47%]; -0.01% [-5.14% to 5.61%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.19% [-1.33% to 4.23%]; 2.39% [-1.54% to 6.71%]; 1.99% [-6.54% to 5.27%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.57% [-4.13% to 7.59%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would fail) | -0.78% [-8.62% to 0.82%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.65% [1.09% to 10.19%]; 5.54% [2.60% to 8.38%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -0.24% [-2.56% to 1.43%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 49.51% [-14.84% to 166.04%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 15.48% [11.61% to 21.34%] | median ≥ 2.00%* | PASS | 14.10% [9.56% to 19.59%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.55% [-0.17% to 5.37%]; -0.17% [-1.41% to 2.33%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.49% [-1.02% to 6.19%]; -0.10% [-2.69% to 4.02%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 22.39% [0.01% to 41.07%]; 1.71% [0.63% to 11.13%]; -27.80% [-32.21% to -9.89%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.90% [-7.45% to -1.56%] | median ≤ -0.50%* | PASS | -2.65% [-4.42% to -1.26%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.17% [-1.14% to 3.59%] | median ≥ +0.50%* | FAIL | 0.19% [-0.21% to 1.05%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.58% [-7.53% to -1.33%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -1.72% [-5.86% to 1.91%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.92% [0.67% to 1.77%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -23.67% [-55.30% to -9.73%]; -16.95% [-44.69% to -1.58%]; -41.32% [-63.68% to -27.73%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m630 [512 to 1,138]) | ≥ baseline 16 - 2* | PASS | 16/16 (m586 [492 to 918]) | PASS |
| AUTO2 | T2 | info | final population | 5,423,742 [3,427,550 to 7,126,642] | ≥ 75.00% of baseline 6,471,938* | PASS | 6,471,938 [4,312,434 to 10,088,107] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.13% [0.00% to 0.76%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.31%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 30 total; 15/16 runs with failures (16/16 runs observed) | - | info | 23 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,731,234 [1,085,474 to 4,795,640] | ≥ 75.00% of baseline 4,305,882* | PASS | 4,305,882 [2,203,245 to 7,468,904] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.28% [83.56% to 117.81%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.17% [0.00% to 0.92%] (16/16 runs observed) | - | info | 0.13% [0.00% to 0.51%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 15/16 runs with failures (16/16 runs observed) | - | info | 24 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 16,553 [6,094 to 32,272] | ≥ 75.00% of baseline 15,100* | PASS | 15,100 [6,767 to 34,409] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 145.58% [22.93% to 418.49%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.59% [0.00% to 4.42%] (16/16 runs observed) | - | info | 0.41% [0.00% to 1.10%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 16 total; 12/16 runs with failures (16/16 runs observed) | - | info | 14 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 97,839 [17,129 to 187,854] | ≥ 75.00% of baseline 114,610* | PASS | 114,610 [37,072 to 176,366] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 111.54% [66.63% to 172.37%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.01% to 0.39%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.23%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 21 total; 14/16 runs with failures (16/16 runs observed) | - | info | 22 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 54,934 [13,765 to 100,993] | ≥ 75.00% of baseline 61,467* | PASS | 61,467 [19,277 to 123,354] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 86.96% [66.48% to 124.27%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.28% [0.01% to 1.34%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.62%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 19 total; 14/16 runs with failures (16/16 runs observed) | - | info | 21 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdicts none
time per run (median s): AUTO2 350.4, ZERO_SLACK 293.4, ZERO_HOT 60.2, SHOCK 112.8, HIGH 83.5; total 238.5 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 5423742.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1031.5945675146,
     "budget_revenue_sum": 314191564.1021363,
     "cb_remittance_share": 3.283329934279371e-06,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 964.2437312985,
     "budget_revenue_sum": 1473032846.4931839,
     "cb_remittance_share": 6.545975764179688e-07,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4103358.091477387,
     "budget_revenue_sum": 1269835632.371393,
     "cb_remittance_share": 0.0032314088429023268,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 785705.7406785345,
     "budget_revenue_sum": 1458293825.259396,
     "cb_remittance_share": 0.0005387842470901061,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 975780.7099230564,
     "budget_revenue_sum": 888416220.8617883,
     "cb_remittance_share": 0.0010983373412256276,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4250.434856255,
     "budget_revenue_sum": 1070823465.5796322,
     "cb_remittance_share": 3.969314264096985e-06,
     "bank_failures": 7
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1223633.0180751365,
     "budget_revenue_sum": 585649828.7184099,
     "cb_remittance_share": 0.002089359473992913,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1777611.2201578,
     "budget_revenue_sum": 784504619.9765928,
     "cb_remittance_share": 0.002265902806551781,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 54523.301948533,
     "budget_revenue_sum": 1212711670.2078917,
     "cb_remittance_share": 4.495982292244803e-05,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3790128.43313133,
     "budget_revenue_sum": 1305406216.895971,
     "cb_remittance_share": 0.0029034092101565107,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 66734.5551749,
     "budget_revenue_sum": 1604306025.725066,
     "cb_remittance_share": 4.159714799097593e-05,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 16610214.43734551,
     "budget_revenue_sum": 2174403715.32231,
     "cb_remittance_share": 0.007638974455524876,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3277795.9856587118,
     "budget_revenue_sum": 2081807634.1643968,
     "cb_remittance_share": 0.0015744951319550545,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8601744.841963924,
     "budget_revenue_sum": 1167522259.8719108,
     "cb_remittance_share": 0.00736752106371627,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2387470.771993589,
     "budget_revenue_sum": 1419412986.319636,
     "cb_remittance_share": 0.0016820127721840902,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 669356.301207878,
     "budget_revenue_sum": 869891265.2367952,
     "cb_remittance_share": 0.0007694712292871121,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3731233.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1031.5945675146,
     "budget_revenue_sum": 112224192.8106363,
     "cb_remittance_share": 9.1922654258274e-06,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 964.2437312985,
     "budget_revenue_sum": 1057248742.6081839,
     "cb_remittance_share": 9.12031097733685e-07,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4103358.091477387,
     "budget_revenue_sum": 887061401.460393,
     "cb_remittance_share": 0.0046257881187502,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 785705.7406785345,
     "budget_revenue_sum": 1097951400.547396,
     "cb_remittance_share": 0.0007156106730104922,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 973480.5364800564,
     "budget_revenue_sum": 705959274.2917883,
     "cb_remittance_share": 0.0013789471601696045,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4250.434856255,
     "budget_revenue_sum": 856774002.1266321,
     "cb_remittance_share": 4.960975526457188e-06,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 738288.0459576624,
     "budget_revenue_sum": 350668343.4634099,
     "cb_remittance_share": 0.002105374094125204,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1541999.7939938,
     "budget_revenue_sum": 495179361.14459276,
     "cb_remittance_share": 0.003114022746080354,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 54523.301948533,
     "budget_revenue_sum": 801080095.6658918,
     "cb_remittance_share": 6.806223527899656e-05,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3790128.43313133,
     "budget_revenue_sum": 889637423.902971,
     "cb_remittance_share": 0.0042603068747979105,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 66734.5551749,
     "budget_revenue_sum": 1090981953.159066,
     "cb_remittance_share": 6.116925672479025e-05,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 15879612.78857352,
     "budget_revenue_sum": 1731027711.9173102,
     "cb_remittance_share": 0.009173517373089909,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3381622.1179069118,
     "budget_revenue_sum": 1514230972.1653967,
     "cb_remittance_share": 0.0022332274138278183,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8541804.417161856,
     "budget_revenue_sum": 996400632.9429108,
     "cb_remittance_share": 0.008572660569206265,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2372483.673576409,
     "budget_revenue_sum": 1047521814.472636,
     "cb_remittance_share": 0.002264853715500723,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 635115.043512068,
     "budget_revenue_sum": 701569657.4127952,
     "cb_remittance_share": 0.000905277240544019,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 16553.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 206.4968273001,
     "budget_revenue_sum": 48915.951453498,
     "cb_remittance_share": 0.004221461939596665,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 492.283534783,
     "budget_revenue_sum": 67229.613868091,
     "cb_remittance_share": 0.007322420975805294,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 121329.734439608,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1099.3553708745,
     "budget_revenue_sum": 94235.644126589,
     "cb_remittance_share": 0.01166602490027775,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 803.245983545,
     "budget_revenue_sum": 131867.990789518,
     "cb_remittance_share": 0.006091288558624561,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1143.07020967318,
     "budget_revenue_sum": 255867.777542341,
     "cb_remittance_share": 0.004467425404842251,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1240.587663438,
     "budget_revenue_sum": 191751.473164918,
     "cb_remittance_share": 0.006469768617480287,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1172.92043137,
     "budget_revenue_sum": 118555.322937179,
     "cb_remittance_share": 0.009893443856515123,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 54.57244759903,
     "budget_revenue_sum": 106779.265915768,
     "cb_remittance_share": 0.0005110771939758329,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 170.12447369818,
     "budget_revenue_sum": 81098.488586731,
     "cb_remittance_share": 0.0020977514706237706,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1638.65148722,
     "budget_revenue_sum": 289568.764126918,
     "cb_remittance_share": 0.005658937324129957,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3773.19101646,
     "budget_revenue_sum": 438547.779982599,
     "cb_remittance_share": 0.00860383107311526,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1488.1913047799999,
     "budget_revenue_sum": 195722.338864798,
     "cb_remittance_share": 0.007603584309341509,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 36.326793376,
     "budget_revenue_sum": 133626.951195031,
     "cb_remittance_share": 0.00027185229514800776,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 14168.9028947,
     "budget_revenue_sum": 320205.131623728,
     "cb_remittance_share": 0.044249456037293716,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 286.6716884601,
     "budget_revenue_sum": 79941.515917479,
     "cb_remittance_share": 0.003586017667666219,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 97839.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1031.5945675146,
     "budget_revenue_sum": 430430.281379298,
     "cb_remittance_share": 0.0023966589065455455,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 964.2437312985,
     "budget_revenue_sum": 1676283.306923891,
     "cb_remittance_share": 0.0005752271870248243,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 386.269309387,
     "budget_revenue_sum": 3275037.461642908,
     "cb_remittance_share": 0.00011794347817726328,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1450.4845939145,
     "budget_revenue_sum": 1840316.118895989,
     "cb_remittance_share": 0.0007881714337125134,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1802.9102151864,
     "budget_revenue_sum": 2819261.259658318,
     "cb_remittance_share": 0.0006394973892575336,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1692.075995255,
     "budget_revenue_sum": 2278712.314122141,
     "cb_remittance_share": 0.0007425579722233875,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 20.483861136359998,
     "budget_revenue_sum": 339216.394892918,
     "cb_remittance_share": 6.0385822869281515e-05,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 571.2069378,
     "budget_revenue_sum": 720971.845511779,
     "cb_remittance_share": 0.0007922735698431206,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 11406.261994823,
     "budget_revenue_sum": 4765232.685331768,
     "cb_remittance_share": 0.0023936421887505092,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5978.05825033,
     "budget_revenue_sum": 1860436.661231031,
     "cb_remittance_share": 0.0032132554549717286,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7196.7124024,
     "budget_revenue_sum": 1948645.118296018,
     "cb_remittance_share": 0.003693187812818953,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 489.199018821,
     "budget_revenue_sum": 1790537.730270199,
     "cb_remittance_share": 0.0002732134657375681,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 11757.023685612,
     "budget_revenue_sum": 3045394.742086798,
     "cb_remittance_share": 0.0038605910501952616,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3957.796416205,
     "budget_revenue_sum": 1950623.417420831,
     "cb_remittance_share": 0.0020289905170102537,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6070.144524419,
     "budget_revenue_sum": 3026054.822266028,
     "cb_remittance_share": 0.002005959865549772,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 143.991107768,
     "budget_revenue_sum": 659600.658318179,
     "cb_remittance_share": 0.00021830043065017895,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 54933.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1031.5945675146,
     "budget_revenue_sum": 200088.23351029799,
     "cb_remittance_share": 0.005155698310773015,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 964.2437312985,
     "budget_revenue_sum": 502754.989963891,
     "cb_remittance_share": 0.001917919763198679,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 386.269309387,
     "budget_revenue_sum": 1235585.331512908,
     "cb_remittance_share": 0.00031262050425447666,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1450.4845939145,
     "budget_revenue_sum": 595880.915195989,
     "cb_remittance_share": 0.0024341853496640795,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1746.4249110864,
     "budget_revenue_sum": 773216.029978318,
     "cb_remittance_share": 0.0022586506789510972,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1692.075995255,
     "budget_revenue_sum": 540377.524112141,
     "cb_remittance_share": 0.0031312849253586914,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 20.483861136359998,
     "budget_revenue_sum": 176441.031417918,
     "cb_remittance_share": 0.0001160946576414074,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 571.2069378,
     "budget_revenue_sum": 276596.563491779,
     "cb_remittance_share": 0.002065126661694687,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 11406.261994823,
     "budget_revenue_sum": 1618062.331861768,
     "cb_remittance_share": 0.007049334114155402,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5978.05825033,
     "budget_revenue_sum": 447631.943391031,
     "cb_remittance_share": 0.013354851767376752,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7196.7124024,
     "budget_revenue_sum": 703705.477176018,
     "cb_remittance_share": 0.01022688132438663,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 440.210784521,
     "budget_revenue_sum": 481974.887720199,
     "cb_remittance_share": 0.0009133479684040212,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4320.334843712,
     "budget_revenue_sum": 841365.243786798,
     "cb_remittance_share": 0.005134910047231251,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3957.796416205,
     "budget_revenue_sum": 717073.226010831,
     "cb_remittance_share": 0.0055193755290833015,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5552.017080089,
     "budget_revenue_sum": 573725.607856028,
     "cb_remittance_share": 0.009677129631421708,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 143.991107768,
     "budget_revenue_sum": 343372.086955179,
     "cb_remittance_share": 0.00041934424269843295,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.68% [2.13% to 3.31%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "19 [14 to 43]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "6 [0 to 12]; 99.31% [94.09% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.05% [0.35% to 7.24%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.97% [-2.27% to 4.65%]; 1.48% [-1.50% to 5.47%]; -0.01% [-5.14% to 5.61%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.57% [-4.13% to 7.59%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "15.48% [11.61% to 21.34%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.55% [-0.17% to 5.37%]; -0.17% [-1.41% to 2.33%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.90% [-7.45% to -1.56%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.17% [-1.14% to 3.59%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.58% [-7.53% to -1.33%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m630 [512 to 1,138])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "5,423,742 [3,427,550 to 7,126,642]",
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
   "value": "3,731,234 [1,085,474 to 4,795,640]",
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
   "value": "16,553 [6,094 to 32,272]",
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
   "value": "97,839 [17,129 to 187,854]",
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
   "value": "54,934 [13,765 to 100,993]",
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
