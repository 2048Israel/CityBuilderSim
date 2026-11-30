# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit d498d7fd0 (2026-11-30T13:01Z), label ASH4-A-4, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.228.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.76% [2.37% to 3.04%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (14/16 in band) | 2.83% [2.04% to 3.08%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.28% [1.66% to 5.71%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 7 [0 to 27]; 0 [0 to 12] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 23 [12 to 36] | < 12 in every seed* | FAIL | 20 [12 to 31] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 3]; 99.19% [94.04% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 3]; 100.00% [95.97% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.46% [4.80% to 5.80%]; 0.88% [0.00% to 4.77%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.86% [2.46% to 3.13%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.06% [0.22% to 5.64%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.87% [0.95% to 5.84%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.07% [0.50% to 7.29%]; 1.97% [1.08% to 2.65%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.06% [0.22% to 5.64%]; longest spell 91 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.29% [-0.39% to 9.37%]; 17.21% [9.23% to 26.22%]; 10.63% [7.35% to 14.35%]; 11.74% [5.90% to 16.88%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.72% [2.52% to 12.56%]; 10.17% [1.87% to 12.29%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 118.51% [10.31% to 286.87%]; 52.20% [-27.99% to 128.89%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.78% [0.45% to 10.53%]; 4.89% [0.64% to 10.59%]; 13.76% [-9.98% to 54.26%]; 56.30% [-1.64% to 116.13%]; 41.19% [-12.81% to 159.19%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.36% [-1.09% to 4.53%]; 2.70% [0.06% to 5.90%]; 0.08% [-6.19% to 7.64%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.79% [-1.09% to 4.09%]; 2.46% [-0.14% to 6.39%]; -0.22% [-5.12% to 7.64%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.63% [-6.86% to 3.20%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (15/16 below) | -1.49% [-7.55% to 1.42%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 2.96% [-0.38% to 11.07%]; 6.07% [0.72% to 8.13%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.34% [-10.90% to 3.05%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 83.36% [3.85% to 139.81%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.78% [12.73% to 21.14%] | median ≥ 2.00%* | PASS | 17.88% [10.19% to 21.43%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.48% [0.21% to 4.55%]; -0.21% [-1.16% to 0.76%] | ≤ 3.00%; ≤ 1.00%* | PASS | 3.09% [0.72% to 4.09%]; -0.11% [-1.89% to 1.37%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 25.88% [6.32% to 28.58%]; 1.72% [-1.93% to 6.29%]; -28.02% [-31.48% to -21.03%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.91% [-4.51% to -1.47%] | median ≤ -0.50%* | PASS | -2.34% [-4.26% to -0.05%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.33% [-0.54% to 1.70%] | median ≥ +0.50%* | FAIL | 0.63% [-1.09% to 3.85%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.81% [-4.74% to -1.69%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.92% [-5.76% to 2.58%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.06% [0.64% to 2.53%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -22.59% [-41.14% to -6.37%]; -5.14% [-33.95% to 24.55%]; -42.74% [-58.20% to -14.19%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m575 [473 to 1,168]) | ≥ baseline 16 - 2* | PASS | 16/16 (m574 [482 to 804]) | PASS |
| AUTO2 | T2 | info | final population | 6,827,312 [2,949,579 to 10,462,039] | ≥ 75.00% of baseline 6,978,388* | PASS | 6,978,388 [5,206,325 to 11,117,364] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.31%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.23%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 61 total; 14/16 runs with failures (16/16 runs observed) | - | info | 55 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,901,198 [1,679,447 to 9,923,052] | ≥ 75.00% of baseline 5,063,351* | PASS | 5,063,351 [3,517,631 to 5,917,824] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 107.82% [65.68% to 174.34%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 1.12%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.53%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 36 total; 13/16 runs with failures (16/16 runs observed) | - | info | 28 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 15,933 [8,417 to 23,069] | ≥ 75.00% of baseline 17,402* | PASS | 17,402 [8,408 to 40,903] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 114.18% [44.33% to 214.84%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 2/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 2 | PASS | 2/16 ['the window lent beyond eligible collateral after haircuts'] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.54% [0.00% to 12.56%] (16/16 runs observed) | - | info | 0.06% [0.00% to 12.45%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 11/16 runs with failures (16/16 runs observed) | - | info | 24 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 160,302 [9,127 to 419,135] | ≥ 75.00% of baseline 165,664* | PASS | 165,664 [57,997 to 608,820] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 96.19% [76.24% to 111.85%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.82% [0.00% to 9.34%] (16/16 runs observed) | - | info | 0.73% [0.00% to 7.64%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 30 total; 13/16 runs with failures (16/16 runs observed) | - | info | 26 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 71,072 [8,677 to 189,800] | ≥ 75.00% of baseline 71,205* | PASS | 71,205 [31,219 to 353,639] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 79.11% [66.11% to 91.39%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.18% [0.00% to 12.42%] (16/16 runs observed) | - | info | 0.17% [0.00% to 3.30%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 29 total; 13/16 runs with failures (16/16 runs observed) | - | info | 26 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 20/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict FAIL (hard criteria passed 6/10)
changed verdict SHOCK K2 (info) FAIL -> PASS
changed verdict HIGH R2 (info) PASS -> FAIL
changed verdict AUTO2 F1 (hard) PASS -> FAIL
changed verdict ZERO_SLACK F1 (hard) PASS -> FAIL
changed verdict SHOCK F1 (hard) PASS -> FAIL
changed verdict HIGH F1 (hard) PASS -> FAIL
time per run (median s): AUTO2 459.0, ZERO_SLACK 413.6, ZERO_HOT 57.8, SHOCK 125.8, HIGH 76.5; total 297.1 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6827312.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3257857.943007743,
     "budget_revenue_sum": 5521059295.809821,
     "cb_remittance_share": 0.000590078419458432,
     "bank_failures": 16
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11782849.397897089,
     "budget_revenue_sum": 3794559530.1002016,
     "cb_remittance_share": 0.0031051955581221156,
     "bank_failures": 5
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 16070453.62083932,
     "budget_revenue_sum": 26635074755.227673,
     "cb_remittance_share": 0.0006033568055852807,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 130309.591763668,
     "budget_revenue_sum": 6115563740.208171,
     "cb_remittance_share": 2.1307862578051115e-05,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 489989.3129373772,
     "budget_revenue_sum": 10702515651.433105,
     "cb_remittance_share": 4.578262988774661e-05,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 73867.1086576871,
     "budget_revenue_sum": 12680915544.805592,
     "cb_remittance_share": 5.82506116350131e-06,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3064665.0521105835,
     "budget_revenue_sum": 8479185388.683007,
     "cb_remittance_share": 0.0003614339009736629,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1729590.742285636,
     "budget_revenue_sum": 8865367219.442335,
     "cb_remittance_share": 0.0001950952170929287,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 79565.128780695,
     "budget_revenue_sum": 7196209131.746144,
     "cb_remittance_share": 1.1056533700458021e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 28492433.449324194,
     "budget_revenue_sum": 18424273812.461967,
     "cb_remittance_share": 0.001546461680896874,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3858189.178015127,
     "budget_revenue_sum": 9104737215.02606,
     "cb_remittance_share": 0.0004237562366597182,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 39846581.42167841,
     "budget_revenue_sum": 13738634356.826263,
     "cb_remittance_share": 0.0029003305850322735,
     "bank_failures": 7
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 250145.9209657,
     "budget_revenue_sum": 9652058111.772692,
     "cb_remittance_share": 2.5916329768113916e-05,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1401762.3238635238,
     "budget_revenue_sum": 10408006303.710197,
     "cb_remittance_share": 0.00013468115630981413,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2273201.605174246,
     "budget_revenue_sum": 18624528829.83539,
     "cb_remittance_share": 0.00012205418058859626,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4526652.08947573,
     "budget_revenue_sum": 3360988118.482538,
     "cb_remittance_share": 0.0013468218065345262,
     "bank_failures": 6
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4901197.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4484698.275057743,
     "budget_revenue_sum": 2327769593.2018213,
     "cb_remittance_share": 0.0019266074649978955,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12215193.37645479,
     "budget_revenue_sum": 1086674100.5552018,
     "cb_remittance_share": 0.011240898600798365,
     "bank_failures": 5
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 16070453.62083932,
     "budget_revenue_sum": 7815112433.997674,
     "cb_remittance_share": 0.0020563304439394714,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 134013.149683668,
     "budget_revenue_sum": 2946564882.068171,
     "cb_remittance_share": 4.548114670721427e-05,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 489989.3129373772,
     "budget_revenue_sum": 3168777228.503106,
     "cb_remittance_share": 0.0001546304071267397,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 73867.1086576871,
     "budget_revenue_sum": 4510546325.16559,
     "cb_remittance_share": 1.63765325378795e-05,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3064665.0521105835,
     "budget_revenue_sum": 2617161422.0130076,
     "cb_remittance_share": 0.0011709881653969114,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1771006.076899636,
     "budget_revenue_sum": 2897120164.3023357,
     "cb_remittance_share": 0.0006112987989664962,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 79565.128780695,
     "budget_revenue_sum": 2522258627.616144,
     "cb_remittance_share": 3.154519045332563e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 28492433.449324194,
     "budget_revenue_sum": 6687967544.701966,
     "cb_remittance_share": 0.004260252948131478,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3858189.178015127,
     "budget_revenue_sum": 3606622724.3760595,
     "cb_remittance_share": 0.0010697512528656814,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 37738105.912289746,
     "budget_revenue_sum": 6052891216.916263,
     "cb_remittance_share": 0.006234723962463016,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2991850.2555547,
     "budget_revenue_sum": 3270220581.712692,
     "cb_remittance_share": 0.0009148772019494162,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1401762.3238635238,
     "budget_revenue_sum": 3836549848.950198,
     "cb_remittance_share": 0.0003653705488140837,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2273201.605174246,
     "budget_revenue_sum": 9074329628.79539,
     "cb_remittance_share": 0.00025050904013457264,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4519257.00801173,
     "budget_revenue_sum": 1224004722.0425384,
     "cb_remittance_share": 0.00369218919390302,
     "bank_failures": 6
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 15933.0,
   "runs_with_findings": 2,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5348.897903426,
     "budget_revenue_sum": 42571.357940608,
     "cb_remittance_share": 0.12564546122508788,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2496.7946065511,
     "budget_revenue_sum": 134083.249131491,
     "cb_remittance_share": 0.018621226907341543,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2523.696668506,
     "budget_revenue_sum": 474306.271038999,
     "cb_remittance_share": 0.005320816574863488,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1942.854111993,
     "budget_revenue_sum": 172455.58612876,
     "cb_remittance_share": 0.011265823019165134,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4538.3052312459995,
     "budget_revenue_sum": 179994.453970438,
     "cb_remittance_share": 0.025213583702925445,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 888.5697161064,
     "budget_revenue_sum": 145113.970207641,
     "cb_remittance_share": 0.006123254121122601,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 386.5992147627,
     "budget_revenue_sum": 309572.065192709,
     "cb_remittance_share": 0.0012488181532853797,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1077.89731213661,
     "budget_revenue_sum": 219345.32226187,
     "cb_remittance_share": 0.0049141568236852565,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 144.0217566,
     "budget_revenue_sum": 194549.476204008,
     "cb_remittance_share": 0.0007402834456823531,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 66.117647683,
     "budget_revenue_sum": 229373.428360201,
     "cb_remittance_share": 0.00028825330011273526,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 151882.106675749,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 343555.69981914,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 121406.215078178,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 982.6002902399999,
     "budget_revenue_sum": 176381.971444351,
     "cb_remittance_share": 0.005570865787436859,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3554.66707904,
     "budget_revenue_sum": 350122.084918079,
     "cb_remittance_share": 0.010152650267325224,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 944.073760956,
     "budget_revenue_sum": 143141.36333689,
     "cb_remittance_share": 0.006595394503362928,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 160302.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 596.51781330309,
     "budget_revenue_sum": 2111553.935888508,
     "cb_remittance_share": 0.00028250181213206136,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 17278.558154247,
     "budget_revenue_sum": 398037.818769691,
     "cb_remittance_share": 0.0434093378555181,
     "bank_failures": 5
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2067522.62936555,
     "budget_revenue_sum": 45729684.9791943,
     "cb_remittance_share": 0.0452118275099908,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2012.699990668,
     "budget_revenue_sum": 3791423.44848126,
     "cb_remittance_share": 0.0005308560275624799,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 149456.0034408472,
     "budget_revenue_sum": 8913006.555120237,
     "cb_remittance_share": 0.01676830399670126,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 147155.0189929271,
     "budget_revenue_sum": 15498833.565970741,
     "cb_remittance_share": 0.00949458669689962,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 19561.7849039533,
     "budget_revenue_sum": 3712747.578457709,
     "cb_remittance_share": 0.005268816285129555,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 50245.694033136,
     "budget_revenue_sum": 7243559.16395587,
     "cb_remittance_share": 0.00693660297318476,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 114223.285010245,
     "budget_revenue_sum": 5749471.245374408,
     "cb_remittance_share": 0.019866746025061083,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4090528.085935724,
     "budget_revenue_sum": 43797286.6890166,
     "cb_remittance_share": 0.09339683791328421,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8267.2079402271,
     "budget_revenue_sum": 1294546.650169549,
     "cb_remittance_share": 0.006386180010696662,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 16696573.43831304,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 682.5719897,
     "budget_revenue_sum": 2207856.107741678,
     "cb_remittance_share": 0.0003091560121633895,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 499413.5081175537,
     "budget_revenue_sum": 8108835.651848221,
     "cb_remittance_share": 0.061588806279940324,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1572068.291100916,
     "budget_revenue_sum": 29038371.406301178,
     "cb_remittance_share": 0.054137619121428594,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 794.36543123,
     "budget_revenue_sum": 681074.49817839,
     "cb_remittance_share": 0.0011663414697725715,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 71071.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 596.51781330309,
     "budget_revenue_sum": 723222.129768508,
     "cb_remittance_share": 0.000824805808270864,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 35457.543147363,
     "budget_revenue_sum": 285522.520583691,
     "cb_remittance_share": 0.12418475108330326,
     "bank_failures": 5
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3237.14035095,
     "budget_revenue_sum": 7705442.160694299,
     "cb_remittance_share": 0.0004201109142656023,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2012.699990668,
     "budget_revenue_sum": 907777.52881126,
     "cb_remittance_share": 0.0022171731804197033,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1419.0698076472,
     "budget_revenue_sum": 2080955.207927238,
     "cb_remittance_share": 0.0006819319331052217,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 69293.1702554271,
     "budget_revenue_sum": 4035866.793130741,
     "cb_remittance_share": 0.017169340269943434,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 19969.066762953298,
     "budget_revenue_sum": 1655035.074717709,
     "cb_remittance_share": 0.012065645657908079,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1927.928739736,
     "budget_revenue_sum": 1428631.46945587,
     "cb_remittance_share": 0.0013494934004710814,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 93.230897245,
     "budget_revenue_sum": 1006538.467634408,
     "cb_remittance_share": 9.2625269915529e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1179.377385724,
     "budget_revenue_sum": 8876968.747016601,
     "cb_remittance_share": 0.00013285812075438126,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8267.2079402271,
     "budget_revenue_sum": 526000.1749695489,
     "cb_remittance_share": 0.015717120133478476,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2662399.76316304,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 682.5719897,
     "budget_revenue_sum": 788512.489181678,
     "cb_remittance_share": 0.0008656451217511804,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8358.2976722537,
     "budget_revenue_sum": 1924253.634558221,
     "cb_remittance_share": 0.00434365694945024,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 55640.850363616,
     "budget_revenue_sum": 7418848.3169293795,
     "cb_remittance_share": 0.007499930984792724,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 794.36543123,
     "budget_revenue_sum": 329670.84430939,
     "cb_remittance_share": 0.0024095713798836962,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.76% [2.37% to 3.04%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "23 [12 to 36]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 3]; 99.19% [94.04% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.06% [0.22% to 5.64%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.36% [-1.09% to 4.53%]; 2.70% [0.06% to 5.90%]; 0.08% [-6.19% to 7.64%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.63% [-6.86% to 3.20%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.78% [12.73% to 21.14%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.48% [0.21% to 4.55%]; -0.21% [-1.16% to 0.76%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.91% [-4.51% to -1.47%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.33% [-0.54% to 1.70%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.81% [-4.74% to -1.69%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m575 [473 to 1,168])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,827,312 [2,949,579 to 10,462,039]",
   "verdict": "PASS"
  },
  "AUTO2/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "AUTO2/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/T2": {
   "class": "info",
   "value": "4,901,198 [1,679,447 to 9,923,052]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "ZERO_SLACK/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "ZERO_HOT/T2": {
   "class": "info",
   "value": "15,933 [8,417 to 23,069]",
   "verdict": "PASS"
  },
  "ZERO_HOT/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "ZERO_HOT/F1": {
   "class": "hard",
   "value": "2/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "PASS"
  },
  "SHOCK/T2": {
   "class": "info",
   "value": "160,302 [9,127 to 419,135]",
   "verdict": "PASS"
  },
  "SHOCK/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "SHOCK/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "HIGH/T2": {
   "class": "info",
   "value": "71,072 [8,677 to 189,800]",
   "verdict": "PASS"
  },
  "HIGH/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "HIGH/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "ALL/pairing": {
   "class": "info",
   "value": "64/64",
   "verdict": "PASS"
  }
 }
}
```
