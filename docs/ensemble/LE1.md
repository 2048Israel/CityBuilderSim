# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 38b76d0e6 (2026-12-04T17:05Z), label LE1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.275.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.70% [2.25% to 3.40%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (14/16 in band) | 2.83% [2.02% to 3.13%] | FAIL |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.94% [1.35% to 5.47%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 6 [0 to 15]; 0 [0 to 9] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 19 [13 to 31] | < 12 in every seed* | FAIL | 22 [15 to 40] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 1 [0 to 19]; 98.70% [91.74% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 9]; 100.00% [96.18% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.50% [4.70% to 6.24%]; 0.90% [0.00% to 5.42%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.79% [2.31% to 3.48%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.44% [0.78% to 6.21%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.57% [0.96% to 4.76%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.11% [0.53% to 7.83%]; 1.66% [0.75% to 2.61%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.44% [0.78% to 6.21%]; longest spell 93 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.46% [-2.11% to 9.84%]; 14.34% [9.42% to 32.86%]; 9.33% [6.98% to 14.70%]; 9.51% [5.71% to 20.07%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.66% [0.02% to 13.12%]; 9.59% [0.33% to 12.70%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 81.10% [11.51% to 327.17%]; 26.26% [-20.36% to 204.92%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.92% [0.63% to 13.71%]; 1.61% [-2.56% to 5.85%]; 12.79% [-1.80% to 75.87%]; 28.87% [-5.39% to 120.90%]; 9.46% [-8.84% to 96.54%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.24% [-0.18% to 6.24%]; 0.64% [-1.26% to 3.96%]; -1.47% [-10.30% to 3.80%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.74% [-1.04% to 6.68%]; 0.84% [-1.93% to 4.09%]; -1.52% [-8.46% to 3.21%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.61% [-9.77% to 3.79%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -1.35% [-4.33% to 4.96%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.50% [-0.23% to 8.72%]; 6.00% [2.26% to 11.49%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.28% [-8.60% to 6.68%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 45.53% [-14.55% to 152.22%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.52% [13.94% to 24.44%] | median ≥ 2.00%* | PASS | 21.13% [16.46% to 24.10%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.05% [-0.07% to 4.98%]; 0.23% [-0.87% to 1.58%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 2.80% [0.86% to 5.52%]; 0.26% [-0.95% to 1.31%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 20.64% [0.53% to 28.42%]; 0.86% [-1.36% to 4.22%]; -25.78% [-27.95% to -22.13%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.49% [-4.79% to -0.12%] | median ≤ -0.50%* | PASS | -2.57% [-4.33% to -1.37%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.40% [-4.44% to 3.33%] | median ≥ +0.50%* | FAIL | 0.19% [-3.01% to 1.62%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.39% [-6.65% to 1.24%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.26% [-4.93% to -0.05%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.18% [0.37% to 2.31%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -16.71% [-40.00% to -5.61%]; -14.82% [-29.82% to 30.57%]; -48.12% [-57.98% to -19.54%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m758 [637 to 1,536]) | ≥ baseline 16 - 2* | PASS | 16/16 (m747 [601 to 1,760]) | PASS |
| AUTO2 | T2 | info | final population | 5,207,562 [746,432 to 7,759,423] | ≥ 75.00% of baseline 5,524,618* | PASS | 5,524,618 [377,655 to 7,946,424] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.17%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.40%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 36 total; 15/16 runs with failures (16/16 runs observed) | - | info | 48 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,506,902 [152,611 to 5,308,700] | ≥ 75.00% of baseline 3,823,542* | PASS | 3,823,542 [91,441 to 6,287,826] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 105.73% [90.53% to 142.78%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 0.52%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.96%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 14/16 runs with failures (16/16 runs observed) | - | info | 35 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,840 [2,764 to 8,636] | ≥ 75.00% of baseline 5,722* | PASS | 5,722 [2,858 to 8,367] | FAIL |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 117.00% [58.40% to 229.01%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.29% [0.00% to 1.51%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.88%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 12/16 runs with failures (16/16 runs observed) | - | info | 19 total; 9/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 78,424 [5,993 to 125,178] | ≥ 75.00% of baseline 68,704* | PASS | 68,704 [6,025 to 161,756] | FAIL |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 110.86% [81.68% to 221.23%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 2.25%] (16/16 runs observed) | - | info | 0.15% [0.00% to 1.19%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 14/16 runs with failures (16/16 runs observed) | - | info | 34 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 29,562 [3,591 to 76,197] | ≥ 75.00% of baseline 28,693* | PASS | 28,693 [4,732 to 69,245] | FAIL |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 90.55% [68.78% to 160.40%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.34% [0.00% to 4.57%] (16/16 runs observed) | - | info | 0.37% [0.00% to 2.02%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 15/16 runs with failures (16/16 runs observed) | - | info | 34 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 21/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) FAIL -> PASS
changed verdict AUTO2 A3 (info) PASS -> FAIL
changed verdict SHOCK K2 (info) PASS -> FAIL
changed verdict ZERO_HOT T2 (info) FAIL -> PASS
changed verdict SHOCK T2 (info) FAIL -> PASS
changed verdict HIGH T2 (info) FAIL -> PASS
time per run (median s): AUTO2 359.2, ZERO_SLACK 314.1, ZERO_HOT 38.8, SHOCK 88.2, HIGH 74.8; total 222.6 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 5207561.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5516073.508966469,
     "budget_revenue_sum": 7579525508.380824,
     "cb_remittance_share": 0.0007277597394279157,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 704991.1299212035,
     "budget_revenue_sum": 802404093.2119496,
     "cb_remittance_share": 0.0008785986211750105,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1443979.9565190687,
     "budget_revenue_sum": 27205232863.72286,
     "cb_remittance_share": 5.307728714370098e-05,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 41930.4031846426,
     "budget_revenue_sum": 395579664.20309323,
     "cb_remittance_share": 0.00010599736786043494,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5179069.93684445,
     "budget_revenue_sum": 5717894973.206495,
     "cb_remittance_share": 0.0009057651392886845,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 49634.225001,
     "budget_revenue_sum": 11485731849.644217,
     "cb_remittance_share": 4.3213811405964065e-06,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 541194.3322716589,
     "budget_revenue_sum": 5474189322.773978,
     "cb_remittance_share": 9.886291839051985e-05,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 612658.6955372717,
     "budget_revenue_sum": 950320044.8214858,
     "cb_remittance_share": 0.0006446867019966494,
     "bank_failures": 7
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4836499.826432813,
     "budget_revenue_sum": 5623675239.223931,
     "cb_remittance_share": 0.0008600247383951444,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1938837.0321594,
     "budget_revenue_sum": 9882944002.763582,
     "cb_remittance_share": 0.0001961801090461749,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 960525.328775221,
     "budget_revenue_sum": 4799191994.770584,
     "cb_remittance_share": 0.00020014313447385575,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3843880.121664471,
     "budget_revenue_sum": 4116069865.929568,
     "cb_remittance_share": 0.0009338714470038215,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 200.7167683766,
     "budget_revenue_sum": 8425457643.18735,
     "cb_remittance_share": 2.3822654730084054e-08,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7893417.292139846,
     "budget_revenue_sum": 4686074936.629126,
     "cb_remittance_share": 0.0016844411151943476,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 59058.64923,
     "budget_revenue_sum": 6620718577.33132,
     "cb_remittance_share": 8.92027784298383e-06,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 101145.482773792,
     "budget_revenue_sum": 6448539361.835933,
     "cb_remittance_share": 1.5685022157482087e-05,
     "bank_failures": 4
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3506902.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5516073.508966469,
     "budget_revenue_sum": 3409863314.2108235,
     "cb_remittance_share": 0.0016176817076443738,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 688477.9157592035,
     "budget_revenue_sum": 131305706.7651496,
     "cb_remittance_share": 0.00524332058918505,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1443979.9565190687,
     "budget_revenue_sum": 6886689366.0128565,
     "cb_remittance_share": 0.00020967694051155972,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 226653.3994725426,
     "budget_revenue_sum": 50509238.90169324,
     "cb_remittance_share": 0.004487365171225029,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1193791.7920200506,
     "budget_revenue_sum": 2536130856.6164956,
     "cb_remittance_share": 0.00047071379968646916,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 49634.225001,
     "budget_revenue_sum": 4072821912.1042175,
     "cb_remittance_share": 1.218669170225431e-05,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 220825.4507984989,
     "budget_revenue_sum": 2031223172.3139782,
     "cb_remittance_share": 0.00010871550394284524,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 468756.2529242717,
     "budget_revenue_sum": 100259580.04138574,
     "cb_remittance_share": 0.004675426056350682,
     "bank_failures": 7
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4836499.826432813,
     "budget_revenue_sum": 1878268892.2839317,
     "cb_remittance_share": 0.0025749773348754876,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1938837.0321594,
     "budget_revenue_sum": 3539289100.1635814,
     "cb_remittance_share": 0.0005478040864392201,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 960525.328775221,
     "budget_revenue_sum": 1864699557.4105837,
     "cb_remittance_share": 0.0005151099676931629,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3896690.202694959,
     "budget_revenue_sum": 1768546266.0995677,
     "cb_remittance_share": 0.0022033295240213857,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 310770.7190893766,
     "budget_revenue_sum": 1934374425.7973504,
     "cb_remittance_share": 0.0001606569622431173,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6282819.95807759,
     "budget_revenue_sum": 1708914053.0891259,
     "cb_remittance_share": 0.0036764985030817805,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 59058.64923,
     "budget_revenue_sum": 2119258034.5013194,
     "cb_remittance_share": 2.7867606619170863e-05,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 94618.789129792,
     "budget_revenue_sum": 2585043459.7159324,
     "cb_remittance_share": 3.6602397833647854e-05,
     "bank_failures": 4
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5839.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 819.2952628599,
     "budget_revenue_sum": 54313.249098738,
     "cb_remittance_share": 0.015084629928334316,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 40.216150816,
     "budget_revenue_sum": 41173.481211091,
     "cb_remittance_share": 0.0009767488595345414,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 189.57375771837,
     "budget_revenue_sum": 134469.092562438,
     "cb_remittance_share": 0.0014097942813910585,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 358.61673518599997,
     "budget_revenue_sum": 51540.188698839,
     "cb_remittance_share": 0.006958001983296545,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 106166.563482758,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 309.16829153,
     "budget_revenue_sum": 59141.571386391,
     "cb_remittance_share": 0.005227596837258578,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 604.5199294499,
     "budget_revenue_sum": 136343.179040418,
     "cb_remittance_share": 0.004433811311313888,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 456.160735323,
     "budget_revenue_sum": 80808.447291339,
     "cb_remittance_share": 0.00564496349841251,
     "bank_failures": 5
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 545.0994761044,
     "budget_revenue_sum": 98557.251512698,
     "cb_remittance_share": 0.005530790152302187,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 148796.040986681,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 56883.046920418,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 458.93301114767,
     "budget_revenue_sum": 59355.425788139,
     "cb_remittance_share": 0.007731947080722966,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 52600.700724358,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 164.19533729748,
     "budget_revenue_sum": 112030.062317791,
     "cb_remittance_share": 0.0014656364006271276,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 60.0981274,
     "budget_revenue_sum": 52997.911993218,
     "cb_remittance_share": 0.0011339716064227322,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 875.2082507443,
     "budget_revenue_sum": 60978.439935139,
     "cb_remittance_share": 0.0143527491302702,
     "bank_failures": 3
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 78424.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1795.4449404689,
     "budget_revenue_sum": 2176436.409853638,
     "cb_remittance_share": 0.000824947116460729,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 128.159989839,
     "budget_revenue_sum": 165990.162588591,
     "cb_remittance_share": 0.0007720938870133309,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 12607.3680454088,
     "budget_revenue_sum": 1263972.973020938,
     "cb_remittance_share": 0.009974396853816238,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4468.6868593606,
     "budget_revenue_sum": 198841.336892239,
     "cb_remittance_share": 0.022473631133260688,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6186.52627230866,
     "budget_revenue_sum": 2750835.071802158,
     "cb_remittance_share": 0.0022489629915383017,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3409082.065167491,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2672.4604606989,
     "budget_revenue_sum": 1045466.593908118,
     "cb_remittance_share": 0.002556237067995472,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 95.28572945,
     "budget_revenue_sum": 267663.411121739,
     "cb_remittance_share": 0.0003559908657319697,
     "bank_failures": 7
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2508.905223313,
     "budget_revenue_sum": 3419303.478297698,
     "cb_remittance_share": 0.0007337474544851047,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 611.16902946,
     "budget_revenue_sum": 3965625.630451481,
     "cb_remittance_share": 0.00015411667323484072,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 891.393588021,
     "budget_revenue_sum": 1750850.758604718,
     "cb_remittance_share": 0.0005091202569037732,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 880.795026084,
     "budget_revenue_sum": 1373870.697436739,
     "cb_remittance_share": 0.0006411047471405561,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 200.7167683766,
     "budget_revenue_sum": 790769.226490458,
     "cb_remittance_share": 0.0002538247084644511,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1525.46627869,
     "budget_revenue_sum": 1393536.359418991,
     "cb_remittance_share": 0.0010946727499281143,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1979096.542909418,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1409.743488022,
     "budget_revenue_sum": 2376027.744806239,
     "cb_remittance_share": 0.0005933194555928732,
     "bank_failures": 4
    }
   }
  },
  "HIGH": {
   "final_pop_median": 29561.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1795.4449404689,
     "budget_revenue_sum": 704367.807803638,
     "cb_remittance_share": 0.0025490161824224507,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2223.899624325,
     "budget_revenue_sum": 107703.550317591,
     "cb_remittance_share": 0.020648340911393104,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 18305.9991290888,
     "budget_revenue_sum": 400491.931166938,
     "cb_remittance_share": 0.04570878388423328,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4468.6868593606,
     "budget_revenue_sum": 149442.776931239,
     "cb_remittance_share": 0.02990232750704782,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5307.24120725866,
     "budget_revenue_sum": 394822.765343158,
     "cb_remittance_share": 0.013442085090118605,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 934052.413087491,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2672.4604606989,
     "budget_revenue_sum": 320137.397335118,
     "cb_remittance_share": 0.008347854649113,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 95.28572945,
     "budget_revenue_sum": 187939.355282739,
     "cb_remittance_share": 0.0005070025344433613,
     "bank_failures": 7
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2401.4332544129998,
     "budget_revenue_sum": 521382.144567698,
     "cb_remittance_share": 0.004605898532263967,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1051450.013091481,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 891.393588021,
     "budget_revenue_sum": 318498.789546718,
     "cb_remittance_share": 0.002798734617766102,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 880.795026084,
     "budget_revenue_sum": 215267.586749739,
     "cb_remittance_share": 0.004091628653355858,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 200.7167683766,
     "budget_revenue_sum": 344994.129308458,
     "cb_remittance_share": 0.0005817976345827608,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1525.46627869,
     "budget_revenue_sum": 309065.786469991,
     "cb_remittance_share": 0.004935733249911557,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 477066.626309418,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 648.592192212,
     "budget_revenue_sum": 751763.807504439,
     "cb_remittance_share": 0.000862760598125988,
     "bank_failures": 4
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.70% [2.25% to 3.40%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "19 [13 to 31]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "1 [0 to 19]; 98.70% [91.74% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.44% [0.78% to 6.21%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.24% [-0.18% to 6.24%]; 0.64% [-1.26% to 3.96%]; -1.47% [-10.30% to 3.80%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.61% [-9.77% to 3.79%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.52% [13.94% to 24.44%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.05% [-0.07% to 4.98%]; 0.23% [-0.87% to 1.58%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.49% [-4.79% to -0.12%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.40% [-4.44% to 3.33%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.39% [-6.65% to 1.24%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m758 [637 to 1,536])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "5,207,562 [746,432 to 7,759,423]",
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
   "value": "3,506,902 [152,611 to 5,308,700]",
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
   "value": "5,840 [2,764 to 8,636]",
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
   "value": "78,424 [5,993 to 125,178]",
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
   "value": "29,562 [3,591 to 76,197]",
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
