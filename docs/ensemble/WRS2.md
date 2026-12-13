# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit cf319079b (2026-12-13T03:40Z), label WRS2-r3, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.324.md` for T1, T2 and F1.
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.63% [2.16% to 2.98%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (16/16 in band) | 2.58% [2.08% to 3.02%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.91% [1.82% to 4.65%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 5 [0 to 20]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 26 [15 to 45] | < 12 in every seed* | FAIL | 24 [15 to 46] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 18]; 99.95% [94.57% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 13]; 100.00% [92.43% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.32% [5.07% to 6.12%]; 1.53% [0.00% to 6.20%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.72% [2.26% to 3.08%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.75% [0.39% to 5.77%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.98% [0.39% to 5.45%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.41% [0.53% to 6.75%]; 1.96% [1.13% to 2.38%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.75% [0.39% to 5.77%]; longest spell 98 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 2.80% [-0.07% to 8.63%]; 17.90% [8.42% to 26.44%]; 10.31% [6.82% to 16.84%]; 11.99% [5.55% to 17.27%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.83% [4.67% to 13.64%]; 11.00% [3.99% to 14.71%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 96.00% [11.15% to 261.61%]; 61.11% [-5.37% to 221.12%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.04% [0.72% to 8.12%]; 1.42% [-0.02% to 6.13%]; 0.98% [-1.19% to 98.01%]; 14.28% [-21.77% to 124.91%]; 5.99% [-11.07% to 100.54%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.10% [-0.12% to 7.14%]; 0.44% [-2.58% to 5.47%]; -0.35% [-6.49% to 4.42%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.10% [-0.12% to 7.14%]; 0.44% [-2.58% to 5.47%]; -0.35% [-6.49% to 4.42%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.63% [-5.53% to 3.20%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.63% [-5.53% to 3.20%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.78% [0.63% to 10.55%]; 6.22% [3.78% to 11.54%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.64% [-12.16% to 0.50%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 37.53% [-11.58% to 163.91%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.19% [15.73% to 22.18%] | median ≥ 2.00%* | PASS | 18.37% [15.79% to 22.45%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.64% [0.14% to 4.33%]; -0.18% [-2.09% to 0.43%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.51% [0.32% to 3.77%]; -0.16% [-2.09% to 1.99%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 19.83% [4.32% to 27.29%]; 1.70% [0.58% to 3.01%]; -26.61% [-29.46% to -22.71%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.22% [-5.03% to -1.51%] | median ≤ -0.50%* | PASS | -3.29% [-5.03% to -1.65%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 1.66% [0.01% to 6.66%] | median ≥ +0.50%* | PASS | 0.99% [-0.17% to 6.66%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.97% [-3.91% to -1.15%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.86% [-4.52% to -1.61%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.96% [0.45% to 1.82%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -19.15% [-39.01% to -7.99%]; -20.85% [-38.29% to 0.81%]; -38.94% [-59.62% to -30.47%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m758 [676 to 1,068]) | ≥ baseline 16 - 2* | PASS | 16/16 (m758 [676 to 1,050]) | PASS |
| AUTO2 | T2 | info | final population | 6,475,821 [4,982,152 to 10,141,073] | ≥ 75.00% of baseline 6,397,245* | PASS | 6,397,245 [4,634,004 to 10,141,073] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.24%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.18%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 57 total; 15/16 runs with failures (16/16 runs observed) | - | info | 43 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,607,626 [1,415,932 to 6,729,511] | ≥ 75.00% of baseline 3,554,898* | PASS | 3,554,898 [1,832,688 to 9,116,229] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.25% [77.09% to 122.76%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 0.70%] (16/16 runs observed) | - | info | 0.07% [0.00% to 0.30%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 36 total; 15/16 runs with failures (16/16 runs observed) | - | info | 37 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 4,784 [3,594 to 7,829] | ≥ 75.00% of baseline 4,784* | PASS | 4,784 [3,594 to 7,829] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 99.12% [58.23% to 138.43%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 1.66%] (16/16 runs observed) | - | info | 0.00% [0.00% to 1.66%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 19 total; 14/16 runs with failures (16/16 runs observed) | - | info | 19 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 59,608 [17,720 to 137,735] | ≥ 75.00% of baseline 59,608* | PASS | 59,608 [17,176 to 130,850] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 99.53% [81.90% to 154.46%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 0.69%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.69%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 14/16 runs with failures (16/16 runs observed) | - | info | 32 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 28,136 [6,445 to 37,303] | ≥ 75.00% of baseline 27,553* | PASS | 27,553 [6,445 to 39,372] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 77.75% [59.03% to 89.61%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.09% [0.00% to 0.68%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.68%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 30 total; 14/16 runs with failures (16/16 runs observed) | - | info | 31 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdicts none
time per run (median s): AUTO2 343.6, ZERO_SLACK 279.4, ZERO_HOT 42.2, SHOCK 93.3, HIGH 78.3; total 226.2 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6475821.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5061984.033590259,
     "budget_revenue_sum": 4615668133.52238,
     "cb_remittance_share": 0.001096695838426165,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4683.602726908,
     "budget_revenue_sum": 6758580672.366134,
     "cb_remittance_share": 6.929861392433896e-07,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 108651.5639498,
     "budget_revenue_sum": 11533878550.9233,
     "cb_remittance_share": 9.420210510288606e-06,
     "bank_failures": 10
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2250.08548797,
     "budget_revenue_sum": 4348909604.510351,
     "cb_remittance_share": 5.173907237888748e-07,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 854.3099898207,
     "budget_revenue_sum": 4125398551.4882016,
     "cb_remittance_share": 2.0708544378397454e-07,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5163756.922470366,
     "budget_revenue_sum": 8214604781.968423,
     "cb_remittance_share": 0.0006286068605278661,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3634940.3895528,
     "budget_revenue_sum": 5126704561.606894,
     "cb_remittance_share": 0.000709020842896685,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 25706867.733776107,
     "budget_revenue_sum": 10930817586.454004,
     "cb_remittance_share": 0.0023517790440152706,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2250271.949016923,
     "budget_revenue_sum": 5430997862.668746,
     "cb_remittance_share": 0.00041433858121814077,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1176415.699373511,
     "budget_revenue_sum": 5296698182.215245,
     "cb_remittance_share": 0.00022210359339023107,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 81104.7011277,
     "budget_revenue_sum": 4937466739.024715,
     "cb_remittance_share": 1.642637923748736e-05,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1504100.39516816,
     "budget_revenue_sum": 2127062426.7703881,
     "cb_remittance_share": 0.0007071256472015734,
     "bank_failures": 16
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3372775.716138877,
     "budget_revenue_sum": 4432543539.603174,
     "cb_remittance_share": 0.0007609120330131775,
     "bank_failures": 7
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1617712.7354305543,
     "budget_revenue_sum": 4251715423.040363,
     "cb_remittance_share": 0.00038048471604285847,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2654238.957298101,
     "budget_revenue_sum": 16849643954.557375,
     "cb_remittance_share": 0.00015752492838759367,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 299572.391046,
     "budget_revenue_sum": 3049399591.11921,
     "cb_remittance_share": 9.8239795111945e-05,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3607626.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 245831.1267712586,
     "budget_revenue_sum": 1399683674.9493797,
     "cb_remittance_share": 0.0001756333457130228,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4683.602726908,
     "budget_revenue_sum": 1978808490.486134,
     "cb_remittance_share": 2.366880246080498e-06,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 108651.5639498,
     "budget_revenue_sum": 3415567611.5332994,
     "cb_remittance_share": 3.181069043485416e-05,
     "bank_failures": 10
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2250.08548797,
     "budget_revenue_sum": 1448026877.5803506,
     "cb_remittance_share": 1.5538975987309624e-06,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 854.3099898207,
     "budget_revenue_sum": 1250982172.3882017,
     "cb_remittance_share": 6.829114024780783e-07,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6064577.335724366,
     "budget_revenue_sum": 3027014473.8984227,
     "cb_remittance_share": 0.0020034847497487963,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3634940.3895528,
     "budget_revenue_sum": 2300355364.426893,
     "cb_remittance_share": 0.001580164719662087,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 25732389.459417608,
     "budget_revenue_sum": 3676476277.734005,
     "cb_remittance_share": 0.0069991991013954695,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2068928.8718139231,
     "budget_revenue_sum": 1684941297.0087457,
     "cb_remittance_share": 0.001227893740563464,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1176415.699373511,
     "budget_revenue_sum": 1671438590.6052456,
     "cb_remittance_share": 0.0007038342335673358,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 81104.7011277,
     "budget_revenue_sum": 2265053004.924715,
     "cb_remittance_share": 3.5806977122107445e-05,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1292481.01686316,
     "budget_revenue_sum": 919949291.6573881,
     "cb_remittance_share": 0.00140494810810128,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 744330.5630867,
     "budget_revenue_sum": 1463341310.4131742,
     "cb_remittance_share": 0.0005086513705244461,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1621718.9544255543,
     "budget_revenue_sum": 1683813862.1103628,
     "cb_remittance_share": 0.000963122463187835,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2654238.957298101,
     "budget_revenue_sum": 6080571980.197375,
     "cb_remittance_share": 0.00043651139497109353,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 308529.81995195,
     "budget_revenue_sum": 1071292080.7092096,
     "cb_remittance_share": 0.0002879978537204337,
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
     "budget_revenue_sum": 59128.103178718,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 74376.150192639,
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
     "budget_revenue_sum": 58882.008385028,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 227.4919014503,
     "budget_revenue_sum": 46255.722272469,
     "cb_remittance_share": 0.004918135319782936,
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
     "budget_revenue_sum": 77168.705160231,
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
     "budget_revenue_sum": 116417.562453439,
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
     "budget_revenue_sum": 56345.078907539,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 59608.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 807.4944619586,
     "budget_revenue_sum": 401183.95299455797,
     "cb_remittance_share": 0.002012778566867438,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1058.3705570556,
     "budget_revenue_sum": 1799626.631355971,
     "cb_remittance_share": 0.0005881056318099415,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2315.56610104,
     "budget_revenue_sum": 2844606.555826818,
     "cb_remittance_share": 0.0008140198145493459,
     "bank_failures": 10
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1282.116710962,
     "budget_revenue_sum": 1611147.272152739,
     "cb_remittance_share": 0.0007957787181359878,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 883.876701248,
     "budget_revenue_sum": 865827.282068678,
     "cb_remittance_share": 0.001020846443110683,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1004.7867183661,
     "budget_revenue_sum": 329845.489031571,
     "cb_remittance_share": 0.0030462345303437733,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 878415.965443128,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 42.7935023092,
     "budget_revenue_sum": 677963.954651769,
     "cb_remittance_share": 6.312061580203117e-05,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 404.418231479,
     "budget_revenue_sum": 1000314.632099728,
     "cb_remittance_share": 0.0004042910285437881,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5998.622932984,
     "budget_revenue_sum": 2807056.622039531,
     "cb_remittance_share": 0.0021369796696959977,
     "bank_failures": 1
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
     "cb_remitted_sum": 1711.0567999352,
     "budget_revenue_sum": 896198.121834039,
     "cb_remittance_share": 0.0019092394396381688,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 676536.150797258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 603.2672526543,
     "budget_revenue_sum": 1420742.507102771,
     "cb_remittance_share": 0.0004246140659819521,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 500.3881272507,
     "budget_revenue_sum": 3561966.168144908,
     "cb_remittance_share": 0.00014048087590660778,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 954465.756639539,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 28135.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 807.4944619586,
     "budget_revenue_sum": 247547.903098558,
     "cb_remittance_share": 0.0032619725388548597,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 997.133652965,
     "budget_revenue_sum": 385732.483178971,
     "cb_remittance_share": 0.002585039363932316,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 801882.974141668,
     "cb_remittance_share": 0.0,
     "bank_failures": 10
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 507960.757068739,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1026.977740379,
     "budget_revenue_sum": 316481.526333678,
     "cb_remittance_share": 0.0032449847935080416,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1004.7867183661,
     "budget_revenue_sum": 148710.849515571,
     "cb_remittance_share": 0.006756647020975374,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 288041.041536128,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 42.7935023092,
     "budget_revenue_sum": 263476.766236769,
     "cb_remittance_share": 0.00016241850437295993,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1144.271223185,
     "budget_revenue_sum": 265380.561872728,
     "cb_remittance_share": 0.004311812497155587,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1089.574312594,
     "budget_revenue_sum": 316247.318840531,
     "cb_remittance_share": 0.003445323478436895,
     "bank_failures": 1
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
     "budget_revenue_sum": 234465.875731039,
     "cb_remittance_share": 0.006837474230019783,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 212295.960028258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 603.2672526543,
     "budget_revenue_sum": 524360.788892771,
     "cb_remittance_share": 0.0011504812438934387,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 500.3881272507,
     "budget_revenue_sum": 805423.064334908,
     "cb_remittance_share": 0.0006212736503441258,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 295697.922003539,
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
   "value": "2.63% [2.16% to 2.98%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "26 [15 to 45]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 18]; 99.95% [94.57% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.75% [0.39% to 5.77%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.10% [-0.12% to 7.14%]; 0.44% [-2.58% to 5.47%]; -0.35% [-6.49% to 4.42%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.63% [-5.53% to 3.20%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.19% [15.73% to 22.18%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.64% [0.14% to 4.33%]; -0.18% [-2.09% to 0.43%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.22% [-5.03% to -1.51%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "1.66% [0.01% to 6.66%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.97% [-3.91% to -1.15%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m758 [676 to 1,068])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,475,821 [4,982,152 to 10,141,073]",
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
   "value": "3,607,626 [1,415,932 to 6,729,511]",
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
   "value": "4,784 [3,594 to 7,829]",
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
   "value": "59,608 [17,720 to 137,735]",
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
   "value": "28,136 [6,445 to 37,303]",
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
