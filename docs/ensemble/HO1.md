# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit eaf48f388 (2026-12-01T17:14Z), label HO1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.245.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.68% [2.11% to 4.53%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (13/16 in band) | 2.96% [2.38% to 3.78%] | FAIL |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.91% [1.85% to 8.24%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 5 [0 to 28]; 0 [0 to 4] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 18 [12 to 35] | < 12 in every seed* | FAIL | 23 [14 to 33] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 11]; 99.82% [93.70% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 1]; 99.37% [92.30% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.43% [4.91% to 7.92%]; 0.95% [0.00% to 5.69%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.78% [2.22% to 4.63%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.87% [1.39% to 4.35%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 3.19% [0.10% to 6.05%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.91% [1.84% to 5.53%]; 1.80% [1.04% to 2.30%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.87% [1.39% to 4.35%]; longest spell 76 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.54% [-0.05% to 7.83%]; 15.50% [9.06% to 26.78%]; 9.89% [7.02% to 15.19%]; 10.38% [6.71% to 16.33%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.62% [5.42% to 11.50%]; 10.24% [7.72% to 11.60%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 113.90% [44.30% to 183.98%]; 52.99% [10.46% to 105.82%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.37% [-0.35% to 8.22%]; 4.71% [0.76% to 10.14%]; 8.32% [-25.30% to 41.26%]; 43.74% [1.15% to 142.63%]; 65.55% [-21.03% to 181.87%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.83% [-3.00% to 3.63%]; 2.79% [0.95% to 8.08%]; 1.23% [-6.73% to 6.04%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 2.32% [0.15% to 5.44%]; 3.94% [0.42% to 5.72%]; -0.36% [-6.50% to 6.67%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | 0.26% [-3.50% to 3.22%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.45% [-5.63% to 2.89%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.87% [1.82% to 9.80%]; 4.81% [1.31% to 10.93%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.37% [-7.48% to 4.89%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 75.62% [-10.05% to 212.57%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.04% [11.49% to 22.22%] | median ≥ 2.00%* | PASS | 17.55% [12.34% to 20.64%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.41% [0.39% to 7.46%]; -0.40% [-1.39% to 0.52%] | ≤ 3.00%; ≤ 1.00%* | PASS | 3.56% [0.95% to 6.36%]; -0.08% [-1.36% to 0.78%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 25.72% [9.55% to 28.22%]; 1.52% [0.56% to 4.80%]; -26.91% [-32.76% to -20.62%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.43% [-4.86% to -0.11%] | median ≤ -0.50%* | PASS | -3.04% [-4.48% to -0.62%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.35% [-2.18% to 6.05%] | median ≥ +0.50%* | FAIL | 0.32% [-1.18% to 2.38%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.42% [-5.59% to 1.53%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.66% [-4.82% to 1.89%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.97% [0.48% to 2.80%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -16.93% [-40.14% to -0.90%]; -4.96% [-33.95% to 22.99%]; -40.16% [-54.44% to -21.95%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m640 [512 to 751]) | ≥ baseline 16 - 2* | PASS | 16/16 (m564 [489 to 611]) | PASS |
| AUTO2 | T2 | info | final population | 6,259,108 [3,555,560 to 8,519,137] | ≥ 75.00% of baseline 7,915,435* | PASS | 7,915,435 [5,185,184 to 9,926,889] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.08%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.07%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 36 total; 14/16 runs with failures (16/16 runs observed) | - | info | 35 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,228,903 [2,284,188 to 6,457,949] | ≥ 75.00% of baseline 5,596,892* | PASS | 5,596,892 [3,451,117 to 8,817,110] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 106.47% [93.80% to 114.95%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.21%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.19%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 28 total; 13/16 runs with failures (16/16 runs observed) | - | info | 24 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 12,722 [7,295 to 19,944] | ≥ 75.00% of baseline 12,663* | PASS | 12,663 [5,470 to 21,606] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 118.07% [59.05% to 360.70%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.20% [0.00% to 7.08%] (16/16 runs observed) | - | info | 0.00% [0.00% to 1.25%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 14 total; 10/16 runs with failures (16/16 runs observed) | - | info | 12 total; 9/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 126,544 [55,397 to 499,915] | ≥ 75.00% of baseline 263,777* | FAIL | 263,777 [121,441 to 621,088] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 102.75% [79.98% to 140.24%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.13% [0.00% to 1.51%] (16/16 runs observed) | - | info | 1.10% [0.00% to 6.69%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 13/16 runs with failures (16/16 runs observed) | - | info | 25 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 55,514 [23,042 to 254,014] | ≥ 75.00% of baseline 137,766* | FAIL | 137,766 [54,823 to 211,282] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 80.05% [64.29% to 145.62%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 1.48%] (16/16 runs observed) | - | info | 0.09% [0.00% to 5.60%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 13/16 runs with failures (16/16 runs observed) | - | info | 24 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 21/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) FAIL -> PASS
changed verdict ZERO_HOT H2 (info) PASS -> VACUOUS
changed verdict SHOCK K2 (info) FAIL -> PASS
changed verdict SHOCK T2 (info) PASS -> FAIL
changed verdict HIGH T2 (info) PASS -> FAIL
time per run (median s): AUTO2 399.4, ZERO_SLACK 359.4, ZERO_HOT 39.5, SHOCK 96.5, HIGH 72.2; total 266.5 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6259108.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 636947.2352168321,
     "budget_revenue_sum": 5570661196.3777,
     "cb_remittance_share": 0.00011433961118134496,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 984119.193117849,
     "budget_revenue_sum": 8711502579.681181,
     "cb_remittance_share": 0.00011296778989806202,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 461547.35862035,
     "budget_revenue_sum": 7972608849.003475,
     "cb_remittance_share": 5.7891634640778906e-05,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2034010.910668515,
     "budget_revenue_sum": 5170871890.516562,
     "cb_remittance_share": 0.0003933593702831652,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2199088.8693627915,
     "budget_revenue_sum": 4321218836.733854,
     "cb_remittance_share": 0.0005089047679485144,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 155225208.6173598,
     "budget_revenue_sum": 198655282543.30206,
     "cb_remittance_share": 0.0007813797178211178,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 14440345506.30785,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 544576.8352239473,
     "budget_revenue_sum": 5286759160.064733,
     "cb_remittance_share": 0.0001030076874576748,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 165931.58527583,
     "budget_revenue_sum": 7154796060.470425,
     "cb_remittance_share": 2.3191658276968426e-05,
     "bank_failures": 9
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 10507.5323878014,
     "budget_revenue_sum": 8285054887.9267,
     "cb_remittance_share": 1.2682513912024144e-06,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 152978.7167995,
     "budget_revenue_sum": 13268349711.722258,
     "cb_remittance_share": 1.1529596379597012e-05,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2004528.381979624,
     "budget_revenue_sum": 5256292289.939616,
     "cb_remittance_share": 0.00038135786052389636,
     "bank_failures": 5
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 286517.61620775,
     "budget_revenue_sum": 9354536213.596348,
     "cb_remittance_share": 3.0628735585128316e-05,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 338.4113459446,
     "budget_revenue_sum": 6939842513.546573,
     "cb_remittance_share": 4.876354834911902e-08,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 12835335243.052202,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3752712.30747216,
     "budget_revenue_sum": 11446210600.440474,
     "cb_remittance_share": 0.00032785630445483397,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4228903.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 636947.2352168321,
     "budget_revenue_sum": 2412599875.7076993,
     "cb_remittance_share": 0.00026400864960253445,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 984119.193117849,
     "budget_revenue_sum": 2867971083.0811806,
     "cb_remittance_share": 0.00034314125373278477,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1348561.29284845,
     "budget_revenue_sum": 2464513197.8434753,
     "cb_remittance_share": 0.0005471917513075128,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1726896.8880011449,
     "budget_revenue_sum": 1888773233.5765624,
     "cb_remittance_share": 0.0009142955106003434,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2983215.2282363875,
     "budget_revenue_sum": 1644836127.5038543,
     "cb_remittance_share": 0.001813685374702713,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 155225208.6173598,
     "budget_revenue_sum": 74684882088.30208,
     "cb_remittance_share": 0.0020784020042213173,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 4516596688.16785,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 610072.5919251473,
     "budget_revenue_sum": 1205602669.4167328,
     "cb_remittance_share": 0.000506031221895269,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 165931.58527583,
     "budget_revenue_sum": 2241204919.9104247,
     "cb_remittance_share": 7.403677539778998e-05,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 10507.5323878014,
     "budget_revenue_sum": 2441915568.6166997,
     "cb_remittance_share": 4.302987590088434e-06,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 152978.7167995,
     "budget_revenue_sum": 4815460176.832258,
     "cb_remittance_share": 3.176824460837585e-05,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2004528.381979624,
     "budget_revenue_sum": 2724409634.339616,
     "cb_remittance_share": 0.0007357661479073108,
     "bank_failures": 5
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 286517.61620775,
     "budget_revenue_sum": 3420692491.4163485,
     "cb_remittance_share": 8.376012077283113e-05,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 338.4113459446,
     "budget_revenue_sum": 2373672807.616573,
     "cb_remittance_share": 1.4256865767628774e-07,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 265081.144144374,
     "budget_revenue_sum": 3402258543.7822013,
     "cb_remittance_share": 7.791328634586667e-05,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3752712.30747216,
     "budget_revenue_sum": 4850598702.070473,
     "cb_remittance_share": 0.000773659611517712,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 12722.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 76900.166430479,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 399.85380604374,
     "budget_revenue_sum": 184435.644794462,
     "cb_remittance_share": 0.002167985513263141,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4160.41722155,
     "budget_revenue_sum": 281125.125591123,
     "cb_remittance_share": 0.0147991653638282,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4594.40396125,
     "budget_revenue_sum": 133308.363231224,
     "cb_remittance_share": 0.034464484072023176,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1347.519902484,
     "budget_revenue_sum": 233357.555981539,
     "cb_remittance_share": 0.0057744858391926375,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 336447.231567302,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 218167.645666983,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 162.925879426,
     "budget_revenue_sum": 90873.40718443399,
     "cb_remittance_share": 0.0017928884199899145,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 242.7512367,
     "budget_revenue_sum": 218058.222198559,
     "cb_remittance_share": 0.0011132404651036552,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 918.343956403,
     "budget_revenue_sum": 133202.394101332,
     "cb_remittance_share": 0.006894350229954438,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 118851.913648433,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5.6556409769,
     "budget_revenue_sum": 254735.067147254,
     "cb_remittance_share": 2.2202051096603276e-05,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 19141.3723833562,
     "budget_revenue_sum": 270461.190624909,
     "cb_remittance_share": 0.07077308333639093,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 335.28126714,
     "budget_revenue_sum": 125208.777033492,
     "cb_remittance_share": 0.002677777669294828,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 93699.807025523,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 989.3205661693,
     "budget_revenue_sum": 103293.731886734,
     "cb_remittance_share": 0.009577740566621529,
     "bank_failures": 0
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 126543.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7063.9397377632,
     "budget_revenue_sum": 2736595.034579479,
     "cb_remittance_share": 0.002581287932084802,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1360.16413965,
     "budget_revenue_sum": 2298099.1754606618,
     "cb_remittance_share": 0.0005918648569104292,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5.95013445,
     "budget_revenue_sum": 1679523.556235223,
     "cb_remittance_share": 3.542751411797801e-06,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2533.87148284487,
     "budget_revenue_sum": 854285.944567324,
     "cb_remittance_share": 0.0029660694981095788,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 773.9154456616,
     "budget_revenue_sum": 3650223.445124339,
     "cb_remittance_share": 0.00021201864962412946,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 792954.5639616,
     "budget_revenue_sum": 52528179.1928766,
     "cb_remittance_share": 0.015095793841434606,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 15499476.252049783,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2848.4834957873,
     "budget_revenue_sum": 1453037.597242734,
     "cb_remittance_share": 0.001960364619052216,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 58866.03198929,
     "budget_revenue_sum": 5228804.064684599,
     "cb_remittance_share": 0.011258029802048205,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6123.4428314014,
     "budget_revenue_sum": 8068838.454649732,
     "cb_remittance_share": 0.0007589001646045742,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3686503.679058333,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 18712.975913534,
     "budget_revenue_sum": 10582832.541685954,
     "cb_remittance_share": 0.0017682388755395377,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 11023.82449632,
     "budget_revenue_sum": 2331294.292128499,
     "cb_remittance_share": 0.0047286284419523535,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 338.4113459446,
     "budget_revenue_sum": 2138122.108792692,
     "cb_remittance_share": 0.0001582750323533611,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2146483.545071523,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 74663.50193566,
     "budget_revenue_sum": 10080226.612522634,
     "cb_remittance_share": 0.007406926927903164,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 55514.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7063.9397377632,
     "budget_revenue_sum": 1030653.902239479,
     "cb_remittance_share": 0.00685384271326598,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1360.16413965,
     "budget_revenue_sum": 670821.553830662,
     "cb_remittance_share": 0.0020276094765931613,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5.95013445,
     "budget_revenue_sum": 484226.505315223,
     "cb_remittance_share": 1.2287915644201605e-05,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2533.87148284487,
     "budget_revenue_sum": 266970.895303324,
     "cb_remittance_share": 0.009491189966479172,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 773.9154456616,
     "budget_revenue_sum": 912940.781274339,
     "cb_remittance_share": 0.0008477170278025275,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 8625928.001976602,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 4319662.956549783,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1030.0612755973,
     "budget_revenue_sum": 419506.036382734,
     "cb_remittance_share": 0.0024554146693077125,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1977.59851118,
     "budget_revenue_sum": 1821995.173334599,
     "cb_remittance_share": 0.0010854027168253236,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6123.4428314014,
     "budget_revenue_sum": 4008838.074189732,
     "cb_remittance_share": 0.0015274856998655586,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 784803.702718333,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 639.351537934,
     "budget_revenue_sum": 1482131.844775954,
     "cb_remittance_share": 0.00043137291745502397,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 11023.82449632,
     "budget_revenue_sum": 744291.993978499,
     "cb_remittance_share": 0.014811155548501646,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 338.4113459446,
     "budget_revenue_sum": 679595.305522692,
     "cb_remittance_share": 0.0004979600994805581,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 883639.287521523,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 28353.18174154,
     "budget_revenue_sum": 3081423.423542634,
     "cb_remittance_share": 0.009201326090051937,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.68% [2.11% to 4.53%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "18 [12 to 35]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 11]; 99.82% [93.70% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.87% [1.39% to 4.35%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.83% [-3.00% to 3.63%]; 2.79% [0.95% to 8.08%]; 1.23% [-6.73% to 6.04%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "0.26% [-3.50% to 3.22%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.04% [11.49% to 22.22%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.41% [0.39% to 7.46%]; -0.40% [-1.39% to 0.52%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.43% [-4.86% to -0.11%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.35% [-2.18% to 6.05%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.42% [-5.59% to 1.53%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m640 [512 to 751])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,259,108 [3,555,560 to 8,519,137]",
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
   "value": "4,228,903 [2,284,188 to 6,457,949]",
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
   "value": "12,722 [7,295 to 19,944]",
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
   "value": "126,544 [55,397 to 499,915]",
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
   "value": "55,514 [23,042 to 254,014]",
   "verdict": "FAIL"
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
