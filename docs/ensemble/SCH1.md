# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 6f46e8475 (2026-12-15T03:40Z), label SCH1-R9, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.325.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.78% [2.30% to 3.35%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (10/16 in band) | 2.58% [2.08% to 3.02%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.08% [1.58% to 5.64%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 9 [0 to 13]; 2 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 21 [11 to 39] | < 12 in every seed* | FAIL | 24 [15 to 46] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 3 [0 to 12]; 100.00% [94.96% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 13]; 100.00% [92.43% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.61% [5.15% to 6.12%]; 1.37% [0.00% to 4.40%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.92% [2.41% to 3.44%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.99% [-0.15% to 6.87%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.98% [0.39% to 5.45%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.94% [-0.08% to 8.43%]; 1.80% [1.07% to 2.55%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.99% [-0.15% to 6.87%]; longest spell 107 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.58% [-2.24% to 10.71%]; 16.26% [6.74% to 28.02%]; 10.17% [6.90% to 13.65%]; 10.65% [5.38% to 18.50%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.11% [6.89% to 12.46%]; 10.28% [8.04% to 12.35%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 114.96% [-1.59% to 370.25%]; 48.36% [-48.15% to 272.51%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 1.11% [-0.20% to 7.33%]; 2.84% [0.79% to 8.12%]; 1.86% [-12.44% to 50.60%]; 34.06% [2.99% to 173.49%]; 8.88% [-10.20% to 221.15%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.19% [-1.33% to 4.23%]; 2.53% [-2.09% to 6.65%]; 1.81% [-6.54% to 5.27%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.10% [-0.12% to 7.14%]; 0.44% [-2.58% to 5.47%]; -0.35% [-6.49% to 4.42%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.55% [-6.34% to 2.29%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.63% [-5.53% to 3.20%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.09% [2.73% to 7.85%]; 6.23% [3.07% to 10.55%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | 0.05% [-0.99% to 0.55%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 51.43% [0.72% to 225.40%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 13.74% [8.30% to 18.68%] | median ≥ 2.00%* | PASS | 18.37% [15.79% to 22.45%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.39% [0.87% to 4.81%]; 0.21% [-3.12% to 2.14%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 1.51% [0.32% to 3.77%]; -0.16% [-2.09% to 1.99%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 20.12% [0.43% to 28.02%]; 1.57% [0.49% to 3.76%]; -26.65% [-35.42% to -20.71%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.95% [-4.40% to -1.68%] | median ≤ -0.50%* | PASS | -3.29% [-5.03% to -1.65%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | -0.02% [-0.36% to 2.07%] | median ≥ +0.50%* | FAIL | 0.99% [-0.17% to 6.66%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.35% [-6.94% to 2.09%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.86% [-4.52% to -1.61%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.95% [0.01% to 2.16%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -17.72% [-45.20% to -8.46%]; -24.39% [-38.81% to -3.98%]; -38.54% [-63.05% to -23.86%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m573 [465 to 863]) | ≥ baseline 16 - 2* | PASS | 16/16 (m758 [676 to 1,050]) | PASS |
| AUTO2 | T2 | info | final population | 6,187,664 [4,914,237 to 8,549,466] | ≥ 75.00% of baseline 6,397,245* | PASS | 6,397,245 [4,634,004 to 10,141,073] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.29%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.18%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 24 total; 13/16 runs with failures (16/16 runs observed) | - | info | 43 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,973,788 [2,899,297 to 5,325,524] | ≥ 75.00% of baseline 3,554,898* | PASS | 3,554,898 [1,832,688 to 9,116,229] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 103.26% [90.29% to 125.98%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.75%] (16/16 runs observed) | - | info | 0.07% [0.00% to 0.30%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 12/16 runs with failures (16/16 runs observed) | - | info | 37 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 14,004 [6,767 to 27,223] | ≥ 75.00% of baseline 4,784* | PASS | 4,784 [3,594 to 7,829] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 90.26% [39.12% to 155.72%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.29% [0.00% to 1.10%] (16/16 runs observed) | - | info | 0.00% [0.00% to 1.66%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 13 total; 11/16 runs with failures (16/16 runs observed) | - | info | 19 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 109,017 [30,555 to 190,947] | ≥ 75.00% of baseline 59,608* | PASS | 59,608 [17,176 to 130,850] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 94.87% [55.18% to 157.82%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 1.10%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.69%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 12/16 runs with failures (16/16 runs observed) | - | info | 32 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 58,742 [23,176 to 111,070] | ≥ 75.00% of baseline 27,553* | PASS | 27,553 [6,445 to 39,372] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 83.98% [74.17% to 181.14%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 1.34%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.68%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 16 total; 12/16 runs with failures (16/16 runs observed) | - | info | 31 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 20/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict SHOCK K2 (info) PASS -> FAIL
changed verdict HIGH R2 (info) PASS -> FAIL
time per run (median s): AUTO2 346.1, ZERO_SLACK 292.5, ZERO_HOT 58.5, SHOCK 117.6, HIGH 90.3; total 238.5 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6187663.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2009732.998114,
     "budget_revenue_sum": 7959349367.277656,
     "cb_remittance_share": 0.0002524996586249098,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 400924.63748147,
     "budget_revenue_sum": 8491080078.889509,
     "cb_remittance_share": 4.7217154208479e-05,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 869452.700034077,
     "budget_revenue_sum": 13391858079.162056,
     "cb_remittance_share": 6.49239780540207e-05,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 61.75457471,
     "budget_revenue_sum": 6940858588.458603,
     "cb_remittance_share": 8.897252972807532e-09,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3474012.657955948,
     "budget_revenue_sum": 5172512161.745016,
     "cb_remittance_share": 0.0006716296741937371,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 568010.067485616,
     "budget_revenue_sum": 5280646925.0072155,
     "cb_remittance_share": 0.00010756448510043868,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3100077.330996,
     "budget_revenue_sum": 3272407549.998886,
     "cb_remittance_share": 0.0009473383995208834,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2994651.04755755,
     "budget_revenue_sum": 4757749183.828952,
     "cb_remittance_share": 0.0006294260020549272,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 175514.680447381,
     "budget_revenue_sum": 8206822336.846735,
     "cb_remittance_share": 2.1386435972832097e-05,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1291682.1894254389,
     "budget_revenue_sum": 6824613269.910972,
     "cb_remittance_share": 0.00018926818829725266,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1565.0564631729999,
     "budget_revenue_sum": 18108784863.275555,
     "cb_remittance_share": 8.642526127453861e-08,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7153955.5554085,
     "budget_revenue_sum": 2472061455.036985,
     "cb_remittance_share": 0.002893923021546189,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 268301.334672282,
     "budget_revenue_sum": 6405744623.346217,
     "cb_remittance_share": 4.1884488134983966e-05,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1377253.51533375,
     "budget_revenue_sum": 9115151176.804644,
     "cb_remittance_share": 0.00015109497238383185,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 271769.1299213095,
     "budget_revenue_sum": 6486493902.228998,
     "cb_remittance_share": 4.189769296289936e-05,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2931.10337644,
     "budget_revenue_sum": 4877011437.299348,
     "cb_remittance_share": 6.010039988881187e-07,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3973787.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2065934.2717978,
     "budget_revenue_sum": 2284200676.877655,
     "cb_remittance_share": 0.0009044451710003824,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 400924.63748147,
     "budget_revenue_sum": 2826830099.089509,
     "cb_remittance_share": 0.00014182834603699863,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 869452.700034077,
     "budget_revenue_sum": 4962323106.832056,
     "cb_remittance_share": 0.00017521081987527715,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 61.75457471,
     "budget_revenue_sum": 2685222838.998603,
     "cb_remittance_share": 2.299793291383968e-08,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3474012.657955948,
     "budget_revenue_sum": 1960730360.2950165,
     "cb_remittance_share": 0.001771795208716633,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1100094.844995616,
     "budget_revenue_sum": 2469072548.417216,
     "cb_remittance_share": 0.0004455498262701212,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4830879.353529,
     "budget_revenue_sum": 1717225448.668886,
     "cb_remittance_share": 0.0028131887733632613,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2994959.75410195,
     "budget_revenue_sum": 1763271338.7489517,
     "cb_remittance_share": 0.001698524604969129,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 175514.680447381,
     "budget_revenue_sum": 2366004938.586735,
     "cb_remittance_share": 7.418187408865665e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1291682.1894254389,
     "budget_revenue_sum": 1921313467.7009714,
     "cb_remittance_share": 0.0006722912274023955,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1565.0564631729999,
     "budget_revenue_sum": 7891239567.525556,
     "cb_remittance_share": 1.983283424335009e-07,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6285332.5081541,
     "budget_revenue_sum": 842341556.2899847,
     "cb_remittance_share": 0.007461738603800178,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 268301.334672282,
     "budget_revenue_sum": 2391895472.8062167,
     "cb_remittance_share": 0.00011217101153567794,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 713482.58778615,
     "budget_revenue_sum": 3342833772.2746444,
     "cb_remittance_share": 0.00021343645433516666,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 271769.1299213095,
     "budget_revenue_sum": 1857345181.098998,
     "cb_remittance_share": 0.0001463212830264015,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 841079.22100644,
     "budget_revenue_sum": 2492234308.899348,
     "cb_remittance_share": 0.0003374799945587332,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 14004.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 788.35129517,
     "budget_revenue_sum": 93883.878087558,
     "cb_remittance_share": 0.00839708916194075,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 123.0695365818,
     "budget_revenue_sum": 207312.976612891,
     "cb_remittance_share": 0.0005936412596670389,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5.050323766,
     "budget_revenue_sum": 146675.290261138,
     "cb_remittance_share": 3.443200117080727e-05,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1893.4761497005,
     "budget_revenue_sum": 173419.863081049,
     "cb_remittance_share": 0.010918450263194882,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 95909.43038940801,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1126.8643143483,
     "budget_revenue_sum": 102256.883002541,
     "cb_remittance_share": 0.011019936079220197,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 858.67602782,
     "budget_revenue_sum": 96171.178995448,
     "cb_remittance_share": 0.008928621202206983,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 979.166311073,
     "budget_revenue_sum": 93998.012190019,
     "cb_remittance_share": 0.010416883168695039,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 226.0246993491,
     "budget_revenue_sum": 160184.101133548,
     "cb_remittance_share": 0.0014110307936282616,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3640.442369864,
     "budget_revenue_sum": 476192.914143101,
     "cb_remittance_share": 0.007644889837167985,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 670.1335165192,
     "budget_revenue_sum": 183846.047820228,
     "cb_remittance_share": 0.0036450798070703336,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 200.76249576200001,
     "budget_revenue_sum": 253870.164944499,
     "cb_remittance_share": 0.0007908077572088498,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 230.408420816,
     "budget_revenue_sum": 214197.371016608,
     "cb_remittance_share": 0.0010756827673582187,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 646.349766769,
     "budget_revenue_sum": 103736.915810721,
     "cb_remittance_share": 0.006230663035599918,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 285.46776039938,
     "budget_revenue_sum": 129842.955858408,
     "cb_remittance_share": 0.0021985617819011974,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 50.2566726841,
     "budget_revenue_sum": 86799.64516411899,
     "cb_remittance_share": 0.000578996291852066,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 109017.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 535907.184930258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 261.07429303,
     "budget_revenue_sum": 4003753.513828791,
     "cb_remittance_share": 6.520738405305439e-05,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 118071.47326194,
     "budget_revenue_sum": 10719032.590086138,
     "cb_remittance_share": 0.011015124011390955,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1856.55309651,
     "budget_revenue_sum": 3068273.849252749,
     "cb_remittance_share": 0.0006050806374281576,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 245.079906948,
     "budget_revenue_sum": 1733136.367916408,
     "cb_remittance_share": 0.00014140832278687756,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1041.2126576159,
     "budget_revenue_sum": 2421134.100785741,
     "cb_remittance_share": 0.0004300516263341179,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 631684.901878948,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 538.5824205,
     "budget_revenue_sum": 1864241.265461719,
     "cb_remittance_share": 0.00028890167301741853,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3231.648714781,
     "budget_revenue_sum": 2170368.808874848,
     "cb_remittance_share": 0.0014889859739812311,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 317.2282602389,
     "budget_revenue_sum": 5862645.561561401,
     "cb_remittance_share": 5.411008680429462e-05,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1565.0564631729999,
     "budget_revenue_sum": 3703658.728755828,
     "cb_remittance_share": 0.00042257037642848646,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 10411.2998851,
     "budget_revenue_sum": 1502986.349934699,
     "cb_remittance_share": 0.006927075475803453,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1418.622616382,
     "budget_revenue_sum": 3726826.829726908,
     "cb_remittance_share": 0.0003806516055606353,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 561.72027722,
     "budget_revenue_sum": 1660505.232264521,
     "cb_remittance_share": 0.00033828275051801647,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3030.1522673095,
     "budget_revenue_sum": 1779370.365858008,
     "cb_remittance_share": 0.0017029351086491587,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2931.10337644,
     "budget_revenue_sum": 2121957.615037919,
     "cb_remittance_share": 0.0013813204164248218,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 58741.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 277237.936501258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 261.07429303,
     "budget_revenue_sum": 1182862.753688791,
     "cb_remittance_share": 0.00022071393508319744,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 40.50095514,
     "budget_revenue_sum": 2185001.928376138,
     "cb_remittance_share": 1.8535889883676087e-05,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 61.75457471,
     "budget_revenue_sum": 973263.652132749,
     "cb_remittance_share": 6.345102334262139e-05,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 245.079906948,
     "budget_revenue_sum": 596258.660056408,
     "cb_remittance_share": 0.00041102951347459616,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1041.2126576159,
     "budget_revenue_sum": 906462.093075741,
     "cb_remittance_share": 0.0011486554877137038,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 478068.001495948,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 658534.923741719,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3231.648714781,
     "budget_revenue_sum": 793124.571414848,
     "cb_remittance_share": 0.0040745789895477455,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 317.2282602389,
     "budget_revenue_sum": 2051047.891391401,
     "cb_remittance_share": 0.00015466643249548748,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1565.0564631729999,
     "budget_revenue_sum": 1747636.404565828,
     "cb_remittance_share": 0.000895527501649757,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 10411.2998851,
     "budget_revenue_sum": 778211.482144699,
     "cb_remittance_share": 0.013378496879032356,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1065.838683182,
     "budget_revenue_sum": 1383407.070246908,
     "cb_remittance_share": 0.0007704447274450976,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 541.25738615,
     "budget_revenue_sum": 548105.241254521,
     "cb_remittance_share": 0.0009875063134064412,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3030.1522673095,
     "budget_revenue_sum": 464385.927028008,
     "cb_remittance_share": 0.006525073416203558,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2931.10337644,
     "budget_revenue_sum": 728116.343847919,
     "cb_remittance_share": 0.0040255975589695275,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.78% [2.30% to 3.35%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "21 [11 to 39]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "3 [0 to 12]; 100.00% [94.96% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.99% [-0.15% to 6.87%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.19% [-1.33% to 4.23%]; 2.53% [-2.09% to 6.65%]; 1.81% [-6.54% to 5.27%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.55% [-6.34% to 2.29%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "13.74% [8.30% to 18.68%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.39% [0.87% to 4.81%]; 0.21% [-3.12% to 2.14%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.95% [-4.40% to -1.68%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "-0.02% [-0.36% to 2.07%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.35% [-6.94% to 2.09%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m573 [465 to 863])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,187,664 [4,914,237 to 8,549,466]",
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
   "value": "3,973,788 [2,899,297 to 5,325,524]",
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
   "value": "14,004 [6,767 to 27,223]",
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
   "value": "109,017 [30,555 to 190,947]",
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
   "value": "58,742 [23,176 to 111,070]",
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
