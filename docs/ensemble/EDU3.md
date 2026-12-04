# Ensemble baseline: 0.9.274

The ensemble on the model of **0.9.274**: classes snapshot of commit fd5428442 (2026-12-04T10:15Z), label EDU3-274, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.267.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.83% [2.02% to 3.13%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (10/16 in band) | 2.85% [2.29% to 3.32%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.98% [1.67% to 5.46%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 6 [0 to 14]; 0 [0 to 7] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [15 to 40] | < 12 in every seed* | FAIL | 21 [13 to 28] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 9]; 100.00% [96.18% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 4]; 99.64% [93.70% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.61% [4.65% to 5.87%]; 0.81% [0.00% to 5.09%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.91% [2.12% to 3.22%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.57% [0.96% to 4.76%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.96% [1.29% to 4.37%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.33% [1.24% to 5.83%]; 1.57% [1.26% to 3.13%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.57% [0.96% to 4.76%]; longest spell 82 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.62% [0.87% to 7.77%]; 16.13% [10.69% to 24.53%]; 9.00% [6.97% to 13.31%]; 10.64% [6.37% to 15.00%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 8.50% [0.43% to 10.58%]; 8.96% [0.37% to 10.57%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 91.23% [27.79% to 204.70%]; 44.44% [-7.98% to 114.06%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.58% [0.51% to 13.60%]; 1.23% [-1.18% to 5.13%]; 7.64% [-9.73% to 83.39%]; 10.48% [-2.93% to 172.60%]; 8.02% [-19.96% to 171.79%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.74% [-1.04% to 6.68%]; 0.84% [-1.93% to 4.09%]; -1.52% [-8.46% to 3.21%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.35% [-0.30% to 4.65%]; 1.45% [-1.20% to 10.64%]; 1.13% [-2.83% to 4.45%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.35% [-4.33% to 4.96%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would fail) | -0.48% [-6.86% to 4.87%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.23% [1.78% to 10.12%]; 5.54% [2.88% to 12.45%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.15% [-7.76% to 5.83%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 22.91% [1.20% to 249.74%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 21.13% [16.46% to 24.10%] | median ≥ 2.00%* | PASS | 18.70% [14.31% to 20.68%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.80% [0.86% to 5.52%]; 0.26% [-0.95% to 1.31%] | ≤ 3.00%; ≤ 1.00%* | PASS | 3.04% [1.08% to 4.85%]; -0.03% [-1.23% to 1.17%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 20.48% [1.12% to 28.69%]; 1.31% [0.20% to 9.47%]; -26.04% [-29.53% to -16.32%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.57% [-4.33% to -1.37%] | median ≤ -0.50%* | PASS | -2.90% [-5.41% to -0.32%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.19% [-3.01% to 1.62%] | median ≥ +0.50%* | FAIL | 0.52% [-2.94% to 5.71%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.26% [-4.93% to -0.05%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.76% [-7.09% to 0.73%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.23% [0.61% to 1.79%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -16.97% [-29.49% to -8.45%]; -10.72% [-49.70% to 56.03%]; -37.31% [-51.87% to -24.50%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m747 [601 to 1,760]) | ≥ baseline 16 - 2* | PASS | 16/16 (m642 [508 to 747]) | PASS |
| AUTO2 | T2 | info | final population | 5,524,618 [377,655 to 7,946,424] | ≥ 75.00% of baseline 6,639,468* | PASS | 6,639,468 [1,653,844 to 8,682,322] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.40%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.38%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 48 total; 15/16 runs with failures (16/16 runs observed) | - | info | 36 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,823,542 [91,441 to 6,287,826] | ≥ 75.00% of baseline 4,330,546* | PASS | 4,330,546 [1,565,524 to 6,412,635] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 105.29% [85.02% to 140.06%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 0.96%] (16/16 runs observed) | - | info | 0.10% [0.00% to 0.82%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 35 total; 13/16 runs with failures (16/16 runs observed) | - | info | 31 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,722 [2,858 to 8,367] | ≥ 75.00% of baseline 12,122* | FAIL | 12,122 [4,870 to 20,393] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 118.62% [98.64% to 204.29%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 0.88%] (16/16 runs observed) | - | info | 0.38% [0.00% to 9.29%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 19 total; 9/16 runs with failures (16/16 runs observed) | - | info | 19 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 68,704 [6,025 to 161,756] | ≥ 75.00% of baseline 108,063* | FAIL | 108,063 [56,009 to 421,742] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 110.92% [72.03% to 276.87%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.00% to 1.19%] (16/16 runs observed) | - | info | 0.10% [0.00% to 6.86%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 13/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 28,693 [4,732 to 69,245] | ≥ 75.00% of baseline 51,046* | FAIL | 51,046 [30,174 to 216,870] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 95.93% [73.05% to 139.63%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.37% [0.00% to 2.02%] (16/16 runs observed) | - | info | 0.23% [0.00% to 2.66%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 13/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 19/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict SHOCK K2 (info) FAIL -> PASS
changed verdict HIGH R2 (info) PASS -> FAIL
changed verdict ZERO_HOT T2 (info) PASS -> FAIL
changed verdict SHOCK T2 (info) PASS -> FAIL
changed verdict HIGH T2 (info) PASS -> FAIL
time per run (median s): AUTO2 348.8, ZERO_SLACK 311.5, ZERO_HOT 33.3, SHOCK 88.8, HIGH 78.0; total 227.6 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 5524617.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 359105.05832117,
     "budget_revenue_sum": 5808117907.58677,
     "cb_remittance_share": 6.182812815354423e-05,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 637410.2371048729,
     "budget_revenue_sum": 7077120662.584978,
     "cb_remittance_share": 9.006632322587157e-05,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5381512.662684868,
     "budget_revenue_sum": 13640847279.359495,
     "cb_remittance_share": 0.0003945145453558334,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 515098.4201826974,
     "budget_revenue_sum": 4562688343.438179,
     "cb_remittance_share": 0.00011289362354180626,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 999111.304779519,
     "budget_revenue_sum": 8191248815.554557,
     "cb_remittance_share": 0.00012197301379519602,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4137997.32136652,
     "budget_revenue_sum": 15261970980.36764,
     "cb_remittance_share": 0.00027113125340688085,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3254112.107435156,
     "budget_revenue_sum": 6898650274.613378,
     "cb_remittance_share": 0.00047170272124245736,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 166443.49018040675,
     "budget_revenue_sum": 240044216.96537733,
     "cb_remittance_share": 0.0006933867946688074,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5684750.276848032,
     "budget_revenue_sum": 8898791456.10545,
     "cb_remittance_share": 0.0006388227328271338,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6513.536694188,
     "budget_revenue_sum": 11724892396.843699,
     "cb_remittance_share": 5.555306158665833e-07,
     "bank_failures": 6
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4540560.797648345,
     "budget_revenue_sum": 12535127222.830973,
     "cb_remittance_share": 0.0003622269416921714,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12523281.21557922,
     "budget_revenue_sum": 3109902078.0654616,
     "cb_remittance_share": 0.004026905317664993,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2317921.9154542,
     "budget_revenue_sum": 7278837027.717872,
     "cb_remittance_share": 0.0003184467390364057,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4107279.95210628,
     "budget_revenue_sum": 3101089034.102092,
     "cb_remittance_share": 0.0013244637309471918,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 55144.286494,
     "budget_revenue_sum": 7522706473.986441,
     "cb_remittance_share": 7.330378592424048e-06,
     "bank_failures": 8
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 656990.9293583,
     "budget_revenue_sum": 6488510469.427601,
     "cb_remittance_share": 0.00010125450709433132,
     "bank_failures": 5
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3823542.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 429018.58894327,
     "budget_revenue_sum": 2018786402.6067696,
     "cb_remittance_share": 0.0002125131159934985,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 851840.228686173,
     "budget_revenue_sum": 2024022830.9049785,
     "cb_remittance_share": 0.0004208649308097475,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5381512.662684868,
     "budget_revenue_sum": 4994634362.759496,
     "cb_remittance_share": 0.0010774587831313492,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 465730.1220991174,
     "budget_revenue_sum": 1744707089.7981791,
     "cb_remittance_share": 0.0002669388602948769,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 999111.304779519,
     "budget_revenue_sum": 3413855137.324557,
     "cb_remittance_share": 0.0002926636499176482,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4137997.32136652,
     "budget_revenue_sum": 5606911480.89764,
     "cb_remittance_share": 0.0007380172373800426,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3279872.602670756,
     "budget_revenue_sum": 1838755379.2333777,
     "cb_remittance_share": 0.0017837460271840052,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 93508.11214934476,
     "budget_revenue_sum": 21487800.098477338,
     "cb_remittance_share": 0.004351683826208478,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5684750.276848032,
     "budget_revenue_sum": 3033215645.13545,
     "cb_remittance_share": 0.0018741662123380536,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6513.536694188,
     "budget_revenue_sum": 3378810789.5136986,
     "cb_remittance_share": 1.927760120336739e-06,
     "bank_failures": 6
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4540560.797648345,
     "budget_revenue_sum": 4431236211.100972,
     "cb_remittance_share": 0.0010246713515911197,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12536622.668051338,
     "budget_revenue_sum": 1306088259.7354617,
     "cb_remittance_share": 0.00959860298460269,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2254319.2640939998,
     "budget_revenue_sum": 2551886710.6378717,
     "cb_remittance_share": 0.0008833931595382258,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1165638.09729428,
     "budget_revenue_sum": 934459535.0080917,
     "cb_remittance_share": 0.0012473928015344041,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 289557.841897,
     "budget_revenue_sum": 1968748508.8164403,
     "cb_remittance_share": 0.00014707711045890495,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 655584.9377018,
     "budget_revenue_sum": 1979296609.4576004,
     "cb_remittance_share": 0.00033122116946456763,
     "bank_failures": 5
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5721.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 500.47061896593,
     "budget_revenue_sum": 67002.795352838,
     "cb_remittance_share": 0.007469399094924952,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 17.17393214,
     "budget_revenue_sum": 41754.513469191,
     "cb_remittance_share": 0.0004113072028170551,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 214.28532370291,
     "budget_revenue_sum": 131423.787878338,
     "cb_remittance_share": 0.001630491155081292,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 467.8056374988,
     "budget_revenue_sum": 65024.739173839,
     "cb_remittance_share": 0.007194271648643681,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 65133.393474458,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 308.91024044,
     "budget_revenue_sum": 58991.992980391,
     "cb_remittance_share": 0.005236477440975457,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 140553.180376318,
     "cb_remittance_share": 0.0,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 340.007355557,
     "budget_revenue_sum": 46122.369641939,
     "cb_remittance_share": 0.007371853575533374,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 144.215260563,
     "budget_revenue_sum": 82514.332751998,
     "cb_remittance_share": 0.0017477601254614517,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 151921.360792581,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 62426.759708818,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 460.4590262656,
     "budget_revenue_sum": 52527.721675239,
     "cb_remittance_share": 0.008766019381393719,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 56624.493078658,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 165.508586936,
     "budget_revenue_sum": 138373.560361191,
     "cb_remittance_share": 0.001196099793226246,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 54895.648586518,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 70795.530291339,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 68704.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1623.51054887,
     "budget_revenue_sum": 2014457.640965638,
     "cb_remittance_share": 0.0008059293558000872,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4544.709125895,
     "budget_revenue_sum": 1416817.918519491,
     "cb_remittance_share": 0.0032076874992123267,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4106.4170352104,
     "budget_revenue_sum": 2729161.025405838,
     "cb_remittance_share": 0.001504644466553511,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 910.7385299874,
     "budget_revenue_sum": 1702655.348577039,
     "cb_remittance_share": 0.0005348930602711417,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6872.698838025,
     "budget_revenue_sum": 2449200.855897058,
     "cb_remittance_share": 0.0028060984959552317,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 914.52605252,
     "budget_revenue_sum": 1955743.802324791,
     "cb_remittance_share": 0.0004676103543996426,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2956.7790780963,
     "budget_revenue_sum": 1273212.248446618,
     "cb_remittance_share": 0.002322298644003556,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 387.78634157317,
     "budget_revenue_sum": 163184.530890339,
     "cb_remittance_share": 0.0023763670456837895,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2422.079593732,
     "budget_revenue_sum": 1864872.184322098,
     "cb_remittance_share": 0.0012987912062254567,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 61704.884442288,
     "budget_revenue_sum": 5181200.818948581,
     "cb_remittance_share": 0.011909379041364729,
     "bank_failures": 6
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 731.755478345,
     "budget_revenue_sum": 928417.643126018,
     "cb_remittance_share": 0.0007881748949547653,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 895.5099629800001,
     "budget_revenue_sum": 581113.631955739,
     "cb_remittance_share": 0.0015410238441080097,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1194442.855120858,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1570.61525628,
     "budget_revenue_sum": 587995.182544691,
     "cb_remittance_share": 0.002671136265917662,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1842933.272030318,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8001.930903667,
     "budget_revenue_sum": 1934816.642290439,
     "cb_remittance_share": 0.0041357567062242665,
     "bank_failures": 5
    }
   }
  },
  "HIGH": {
   "final_pop_median": 28693.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1623.51054887,
     "budget_revenue_sum": 324284.735420638,
     "cb_remittance_share": 0.005006435306811784,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1155.569627347,
     "budget_revenue_sum": 417273.697601491,
     "cb_remittance_share": 0.0027693325363886316,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4106.4170352104,
     "budget_revenue_sum": 748356.744305838,
     "cb_remittance_share": 0.005487245309747876,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 910.7385299874,
     "budget_revenue_sum": 412074.892752039,
     "cb_remittance_share": 0.002210128658664545,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6857.625254779,
     "budget_revenue_sum": 739931.368217058,
     "cb_remittance_share": 0.00926792071446189,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 914.52605252,
     "budget_revenue_sum": 423163.305108791,
     "cb_remittance_share": 0.0021611657756687684,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2956.7790780963,
     "budget_revenue_sum": 350145.749513618,
     "cb_remittance_share": 0.008444423735554454,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2514.8191239263,
     "budget_revenue_sum": 124205.271841339,
     "cb_remittance_share": 0.020247281670449174,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2422.079593732,
     "budget_revenue_sum": 473106.542853098,
     "cb_remittance_share": 0.0051195225057034735,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1320.795127988,
     "budget_revenue_sum": 872460.208738581,
     "cb_remittance_share": 0.001513874346083508,
     "bank_failures": 6
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 731.755478345,
     "budget_revenue_sum": 323387.674729018,
     "cb_remittance_share": 0.0022627809762946994,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 895.5099629800001,
     "budget_revenue_sum": 196858.816638739,
     "cb_remittance_share": 0.004548995967111673,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 330986.077226858,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1570.61525628,
     "budget_revenue_sum": 255738.308083691,
     "cb_remittance_share": 0.006141493889003177,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 645965.202760318,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 451848.443121439,
     "cb_remittance_share": 0.0,
     "bank_failures": 5
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.83% [2.02% to 3.13%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [15 to 40]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 9]; 100.00% [96.18% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.57% [0.96% to 4.76%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.74% [-1.04% to 6.68%]; 0.84% [-1.93% to 4.09%]; -1.52% [-8.46% to 3.21%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.35% [-4.33% to 4.96%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "21.13% [16.46% to 24.10%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.80% [0.86% to 5.52%]; 0.26% [-0.95% to 1.31%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.57% [-4.33% to -1.37%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.19% [-3.01% to 1.62%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.26% [-4.93% to -0.05%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m747 [601 to 1,760])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "5,524,618 [377,655 to 7,946,424]",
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
   "value": "3,823,542 [91,441 to 6,287,826]",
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
   "value": "5,722 [2,858 to 8,367]",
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
   "value": "68,704 [6,025 to 161,756]",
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
   "value": "28,693 [4,732 to 69,245]",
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
