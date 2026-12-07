# Ensemble baseline: 0.9.292

The ensemble on the model of **0.9.292**: classes snapshot of commit 5b5ce7c13 (2026-12-07T13:03Z), label MED4, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.292.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.78% [1.93% to 2.97%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (16/16 in band) | 2.78% [2.32% to 3.12%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.69% [1.14% to 3.56%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 4 [0 to 23]; 0 [0 to 11] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 20 [11 to 40] | < 12 in every seed* | FAIL | 22 [13 to 44] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 11]; 99.99% [94.69% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 9]; 100.00% [96.75% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.25% [4.36% to 5.67%]; 0.14% [0.00% to 3.38%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.85% [2.01% to 3.06%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.92% [0.16% to 7.33%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 3.34% [0.22% to 6.08%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.79% [0.47% to 9.37%]; 1.98% [1.31% to 3.45%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.92% [0.16% to 7.33%]; longest spell 111 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.92% [1.31% to 11.77%]; 17.40% [7.75% to 27.77%]; 10.19% [6.15% to 19.36%]; 11.24% [3.77% to 17.11%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 5.64% [0.00% to 11.35%]; 6.68% [0.03% to 11.89%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 111.12% [9.85% to 456.43%]; 45.83% [-17.87% to 321.88%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.15% [0.74% to 7.13%]; 1.62% [-1.80% to 5.03%]; 2.16% [-16.47% to 44.11%]; 12.67% [-24.18% to 88.06%]; 7.50% [-45.26% to 49.09%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.22% [-1.91% to 3.78%]; 0.67% [-2.16% to 3.27%]; -3.06% [-6.96% to 3.47%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.56% [-1.91% to 3.45%]; 0.45% [-2.26% to 3.28%]; -2.40% [-6.86% to 3.50%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.72% [-2.82% to 5.41%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would fail) | -0.40% [-3.12% to 3.82%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.18% [0.13% to 13.32%]; 5.05% [0.19% to 8.37%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.64% [-9.47% to 4.06%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 23.52% [-20.57% to 89.40%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.26% [16.93% to 23.18%] | median ≥ 2.00%* | PASS | 21.35% [17.32% to 23.18%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.67% [0.85% to 3.23%]; -0.07% [-0.78% to 0.90%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.77% [-0.12% to 3.53%]; -0.13% [-1.15% to 0.95%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 22.68% [5.48% to 27.90%]; 1.63% [-0.51% to 4.50%]; -27.02% [-32.02% to -16.92%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.37% [-5.15% to -2.04%] | median ≤ -0.50%* | PASS | -3.70% [-4.82% to -1.78%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.97% [-3.02% to 6.61%] | median ≥ +0.50%* | PASS | 0.97% [-0.70% to 4.36%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.12% [-5.65% to -0.85%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.62% [-4.94% to -0.67%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.02% [0.36% to 3.29%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -18.76% [-36.89% to -7.70%]; -20.22% [-48.54% to 45.20%]; -47.04% [-53.41% to -26.20%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m746 [640 to 2,024]) | ≥ baseline 16 - 2* | PASS | 16/16 (m734 [617 to 2,149]) | PASS |
| AUTO2 | T2 | info | final population | 5,023,574 [284,761 to 8,225,705] | ≥ 75.00% of baseline 5,380,086* | PASS | 5,380,086 [154,891 to 7,068,395] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.80%] (16/16 runs observed) | - | info | 0.04% [0.00% to 6.28%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 36 total; 13/16 runs with failures (16/16 runs observed) | - | info | 71 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,936,628 [79,244 to 4,584,649] | ≥ 75.00% of baseline 3,093,878* | PASS | 3,093,878 [20,501 to 4,370,480] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.27% [77.39% to 189.20%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 1.58%] (16/16 runs observed) | - | info | 0.04% [0.00% to 15.61%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 27 total; 11/16 runs with failures (16/16 runs observed) | - | info | 45 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,932 [3,445 to 8,558] | ≥ 75.00% of baseline 5,726* | PASS | 5,726 [3,436 to 12,011] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 105.27% [64.67% to 174.62%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 0.81%] (16/16 runs observed) | - | info | 0.00% [0.00% to 0.88%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 11/16 runs with failures (16/16 runs observed) | - | info | 23 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 56,954 [5,754 to 126,030] | ≥ 75.00% of baseline 62,362* | PASS | 62,362 [6,623 to 182,189] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 97.08% [73.20% to 114.27%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.28% [0.00% to 11.00%] (16/16 runs observed) | - | info | 0.16% [0.00% to 7.37%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 27 total; 11/16 runs with failures (16/16 runs observed) | - | info | 39 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 26,980 [5,566 to 88,107] | ≥ 75.00% of baseline 29,688* | PASS | 29,688 [5,861 to 76,613] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 73.81% [60.58% to 135.09%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.39% [0.00% to 20.09%] (16/16 runs observed) | - | info | 0.34% [0.00% to 14.12%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 11/16 runs with failures (16/16 runs observed) | - | info | 38 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdicts none
time per run (median s): AUTO2 330.9, ZERO_SLACK 269.8, ZERO_HOT 37.5, SHOCK 89.5, HIGH 74.4; total 220.9 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 5023574.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2134.688698930159,
     "budget_revenue_sum": 671019305.082355,
     "cb_remittance_share": 3.181262718914124e-06,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 391919.859800465,
     "budget_revenue_sum": 239094580.41754192,
     "cb_remittance_share": 0.0016391833688410554,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 5560982353.278078,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 267409.55151238,
     "budget_revenue_sum": 4693679824.005258,
     "cb_remittance_share": 5.6972260899592304e-05,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 146055.45080155,
     "budget_revenue_sum": 1066723421.4410444,
     "cb_remittance_share": 0.0001369196999576916,
     "bank_failures": 8
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6533985.856498,
     "budget_revenue_sum": 5587545410.761219,
     "cb_remittance_share": 0.0011693839380551617,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 27679487.153144788,
     "budget_revenue_sum": 3458974518.384147,
     "cb_remittance_share": 0.008002223493128017,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 60751.916651902495,
     "budget_revenue_sum": 6418473126.698828,
     "cb_remittance_share": 9.465166473813475e-06,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7303953.387859265,
     "budget_revenue_sum": 5065203420.24191,
     "cb_remittance_share": 0.001441986191249637,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1647685.04150015,
     "budget_revenue_sum": 4582293519.6111555,
     "cb_remittance_share": 0.0003595764947069496,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2686719.5284448056,
     "budget_revenue_sum": 8416284130.206747,
     "cb_remittance_share": 0.00031922871030481785,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12710562.56472072,
     "budget_revenue_sum": 3313793532.399834,
     "cb_remittance_share": 0.003835653139052326,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 228256.524336189,
     "budget_revenue_sum": 7096185918.226744,
     "cb_remittance_share": 3.216608569258396e-05,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 170600.970441515,
     "budget_revenue_sum": 10670067913.69595,
     "cb_remittance_share": 1.5988742697929222e-05,
     "bank_failures": 8
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 172968.71696367,
     "budget_revenue_sum": 10620407727.225721,
     "cb_remittance_share": 1.6286447884694647e-05,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 805665.09094583,
     "budget_revenue_sum": 4703413332.85974,
     "cb_remittance_share": 0.00017129370393989475,
     "bank_failures": 3
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2936628.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 53164.23042303016,
     "budget_revenue_sum": 197004543.785355,
     "cb_remittance_share": 0.0002698629656022294,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 364097.543608045,
     "budget_revenue_sum": 23051156.63604192,
     "cb_remittance_share": 0.015795196282634937,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 552028.05005,
     "budget_revenue_sum": 1748629004.318078,
     "cb_remittance_share": 0.0003156919213205418,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 270006.88285338,
     "budget_revenue_sum": 2286612094.205258,
     "cb_remittance_share": 0.00011808162982153055,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 221907.65416675,
     "budget_revenue_sum": 224958470.56204447,
     "cb_remittance_share": 0.0009864383128687167,
     "bank_failures": 8
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1224749.497195,
     "budget_revenue_sum": 2481670988.541219,
     "cb_remittance_share": 0.0004935180782827843,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 14776360.971995287,
     "budget_revenue_sum": 1170693881.4831471,
     "cb_remittance_share": 0.012621882804474195,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 158256.1711689025,
     "budget_revenue_sum": 2156246370.6088276,
     "cb_remittance_share": 7.339428987616941e-05,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7060439.226886165,
     "budget_revenue_sum": 1612471959.7319105,
     "cb_remittance_share": 0.004378643104007858,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1669695.2269157881,
     "budget_revenue_sum": 1486031027.5211554,
     "cb_remittance_share": 0.0011235937850510448,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2172131.0165038058,
     "budget_revenue_sum": 3646861260.026747,
     "cb_remittance_share": 0.0005956165759066674,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 11094850.09559317,
     "budget_revenue_sum": 1266435072.6498342,
     "cb_remittance_share": 0.00876069396307762,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 231660.010213989,
     "budget_revenue_sum": 2230229940.5467434,
     "cb_remittance_share": 0.0001038727020933085,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 170600.970441515,
     "budget_revenue_sum": 4004471147.765949,
     "cb_remittance_share": 4.260262195588335e-05,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 985252.949573267,
     "budget_revenue_sum": 3881899349.2557216,
     "cb_remittance_share": 0.0002538069282404682,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 805763.76045803,
     "budget_revenue_sum": 1599482545.2097404,
     "cb_remittance_share": 0.0005037652726322,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5931.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 458.5756642931,
     "budget_revenue_sum": 59407.204288608,
     "cb_remittance_share": 0.00771919281145228,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 38305.561437621,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 69979.846149848,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 90507.443484099,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 70918.081263958,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 59137.836819721,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 185.803724887,
     "budget_revenue_sum": 97354.134874328,
     "cb_remittance_share": 0.0019085344975521517,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 72079.544594679,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 261.7553687192,
     "budget_revenue_sum": 57980.127306578,
     "cb_remittance_share": 0.00451457043781798,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 57712.043175811,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 546.494945195,
     "budget_revenue_sum": 67107.127684048,
     "cb_remittance_share": 0.008143619970862008,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 60765.793796039,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 67395.295501008,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 59871.304067311,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 385.94698173,
     "budget_revenue_sum": 97518.238384328,
     "cb_remittance_share": 0.003957690254913638,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 77715.016368959,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 56954.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2134.688698930159,
     "budget_revenue_sum": 238462.877832008,
     "cb_remittance_share": 0.008951870070250521,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 14689.062400555,
     "budget_revenue_sum": 133495.126781921,
     "cb_remittance_share": 0.11003444660980924,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1066935.710505048,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 98.948823924,
     "budget_revenue_sum": 2530203.234597899,
     "cb_remittance_share": 3.910706561867351e-05,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 787.76810749,
     "budget_revenue_sum": 285813.661064458,
     "cb_remittance_share": 0.0027562297216868824,
     "bank_failures": 8
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1135771.785116121,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3178.176307344,
     "budget_revenue_sum": 632354.522858028,
     "cb_remittance_share": 0.005025940659014696,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 71658.89600076,
     "budget_revenue_sum": 2047761.907890479,
     "cb_remittance_share": 0.03499376354479612,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 963.262358675,
     "budget_revenue_sum": 1126161.458512378,
     "cb_remittance_share": 0.0008553501377568344,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 226782.61902552,
     "budget_revenue_sum": 4212434.053994311,
     "cb_remittance_share": 0.05383647936529246,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 817.5984888458,
     "budget_revenue_sum": 991939.668653148,
     "cb_remittance_share": 0.0008242421537147842,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 603658.255695039,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 26.648153949999998,
     "budget_revenue_sum": 640477.175170608,
     "cb_remittance_share": 4.160671915107913e-05,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7972.91907638,
     "budget_revenue_sum": 2806213.240894811,
     "cb_remittance_share": 0.002841166508728215,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 127381.56985311,
     "budget_revenue_sum": 3373217.771791388,
     "cb_remittance_share": 0.037762628585186926,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 99263.002758846,
     "budget_revenue_sum": 3537007.055669859,
     "cb_remittance_share": 0.028064123479687828,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 26979.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2134.688698930159,
     "budget_revenue_sum": 136751.713083008,
     "cb_remittance_share": 0.015609959471837893,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 22122.303565205,
     "budget_revenue_sum": 110141.597997921,
     "cb_remittance_share": 0.2008533012715375,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 323350.670767048,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 561465.375797899,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1144.798846311,
     "budget_revenue_sum": 183083.560575458,
     "cb_remittance_share": 0.0062528762424803866,
     "bank_failures": 8
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 315344.104549121,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3178.176307344,
     "budget_revenue_sum": 356224.093428028,
     "cb_remittance_share": 0.008921845450597304,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1663.94651782,
     "budget_revenue_sum": 431573.844221479,
     "cb_remittance_share": 0.0038555314231834698,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 963.262358675,
     "budget_revenue_sum": 248617.344074378,
     "cb_remittance_share": 0.003874477712974136,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 703057.245724311,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 817.4580708057999,
     "budget_revenue_sum": 243726.773632148,
     "cb_remittance_share": 0.0033539937308634513,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 254089.838260039,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 550.71820521,
     "budget_revenue_sum": 241394.956976608,
     "cb_remittance_share": 0.002281398965858953,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7972.91907638,
     "budget_revenue_sum": 533806.9677408111,
     "cb_remittance_share": 0.014935959172888195,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6182.51267032,
     "budget_revenue_sum": 996879.898971388,
     "cb_remittance_share": 0.006201863109788161,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 30612.73962033,
     "budget_revenue_sum": 919234.428007559,
     "cb_remittance_share": 0.03330242937776289,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.78% [1.93% to 2.97%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "20 [11 to 40]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 11]; 99.99% [94.69% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.92% [0.16% to 7.33%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.22% [-1.91% to 3.78%]; 0.67% [-2.16% to 3.27%]; -3.06% [-6.96% to 3.47%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.72% [-2.82% to 5.41%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.26% [16.93% to 23.18%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.67% [0.85% to 3.23%]; -0.07% [-0.78% to 0.90%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.37% [-5.15% to -2.04%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.97% [-3.02% to 6.61%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.12% [-5.65% to -0.85%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m746 [640 to 2,024])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "5,023,574 [284,761 to 8,225,705]",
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
   "value": "2,936,628 [79,244 to 4,584,649]",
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
   "value": "5,932 [3,445 to 8,558]",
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
   "value": "56,954 [5,754 to 126,030]",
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
   "value": "26,980 [5,566 to 88,107]",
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
