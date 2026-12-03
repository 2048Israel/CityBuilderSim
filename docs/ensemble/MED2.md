# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 7ffe8acdf (2026-12-03T21:59Z), label MED2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.267.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.80% [2.46% to 3.16%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (12/16 in band) | 2.85% [2.29% to 3.32%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.04% [1.91% to 5.06%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 4 [0 to 16]; 0 [0 to 4] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 20 [12 to 33] | < 12 in every seed* | FAIL | 21 [13 to 28] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 11]; 99.88% [93.02% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 4]; 99.64% [93.70% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.64% [5.21% to 5.99%]; 0.53% [0.00% to 4.91%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.89% [2.54% to 3.24%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.91% [0.63% to 7.14%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.96% [1.29% to 4.37%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.82% [0.60% to 9.39%]; 1.92% [0.86% to 3.25%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.91% [0.63% to 7.14%]; longest spell 108 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.32% [-0.68% to 11.95%]; 16.09% [8.35% to 29.74%]; 9.96% [6.11% to 14.93%]; 10.40% [5.49% to 19.42%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.09% [6.98% to 10.91%]; 9.40% [7.41% to 10.95%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 108.81% [12.75% to 449.73%]; 49.31% [-33.95% to 174.65%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.05% [0.61% to 8.26%]; 5.45% [1.59% to 9.35%]; 16.98% [-17.60% to 45.16%]; 74.63% [0.98% to 229.03%]; 59.74% [-1.13% to 227.29%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.62% [-1.99% to 3.95%]; 3.07% [0.17% to 8.59%]; 1.89% [-2.18% to 6.67%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.35% [-0.30% to 4.65%]; 1.45% [-1.20% to 10.64%]; 1.13% [-2.83% to 4.45%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.92% [-3.65% to 1.96%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.48% [-6.86% to 4.87%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.40% [-0.15% to 8.46%]; 4.90% [2.31% to 7.18%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.64% [-4.82% to 3.61%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 85.35% [-6.20% to 293.69%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.08% [13.81% to 21.85%] | median ≥ 2.00%* | PASS | 18.70% [14.31% to 20.68%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.19% [-0.14% to 4.85%]; 0.08% [-1.01% to 0.62%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 3.04% [1.08% to 4.85%]; -0.03% [-1.23% to 1.17%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 25.21% [13.15% to 53.22%]; 1.56% [0.79% to 15.78%]; -25.55% [-29.98% to -11.96%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.13% [-4.85% to -1.29%] | median ≤ -0.50%* | PASS | -2.90% [-5.41% to -0.32%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.25% [-0.42% to 5.67%] | median ≥ +0.50%* | FAIL | 0.52% [-2.94% to 5.71%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.29% [-5.13% to -0.67%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.76% [-7.09% to 0.73%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.13% [0.65% to 3.62%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -20.07% [-43.33% to -5.02%]; -16.48% [-34.23% to 18.18%]; -39.80% [-56.30% to -20.46%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m669 [607 to 828]) | ≥ baseline 16 - 2* | PASS | 16/16 (m642 [508 to 747]) | PASS |
| AUTO2 | T2 | info | final population | 6,196,299 [891,059 to 9,249,867] | ≥ 75.00% of baseline 6,639,468* | PASS | 6,639,468 [1,653,844 to 8,682,322] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.18%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.38%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 55 total; 16/16 runs with failures (16/16 runs observed) | - | info | 36 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,748,264 [706,344 to 5,569,103] | ≥ 75.00% of baseline 4,330,546* | PASS | 4,330,546 [1,565,524 to 6,412,635] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.00% [63.65% to 114.41%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.50%] (16/16 runs observed) | - | info | 0.10% [0.00% to 0.82%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 46 total; 14/16 runs with failures (16/16 runs observed) | - | info | 31 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 10,470 [4,972 to 21,842] | ≥ 75.00% of baseline 12,122* | PASS | 12,122 [4,870 to 20,393] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 135.12% [60.45% to 255.47%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.44% [0.00% to 7.68%] (16/16 runs observed) | - | info | 0.38% [0.00% to 9.29%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 12/16 runs with failures (16/16 runs observed) | - | info | 19 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 90,957 [38,552 to 138,038] | ≥ 75.00% of baseline 108,063* | PASS | 108,063 [56,009 to 421,742] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 93.53% [81.74% to 124.23%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 1.73%] (16/16 runs observed) | - | info | 0.10% [0.00% to 6.86%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 37 total; 13/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 40,700 [23,909 to 59,003] | ≥ 75.00% of baseline 51,046* | PASS | 51,046 [30,174 to 216,870] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 77.90% [64.26% to 90.27%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.20% [0.00% to 3.70%] (16/16 runs observed) | - | info | 0.23% [0.00% to 2.66%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 37 total; 13/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict HIGH R2 (info) PASS -> FAIL
time per run (median s): AUTO2 352.6, ZERO_SLACK 286.2, ZERO_HOT 33.5, SHOCK 101.5, HIGH 80.4; total 227.5 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6196299.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5504567.801156618,
     "budget_revenue_sum": 2990627670.518474,
     "cb_remittance_share": 0.0018406061896037735,
     "bank_failures": 10
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 18971.1303736286,
     "budget_revenue_sum": 7690156310.655631,
     "cb_remittance_share": 2.466936900533716e-06,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 961650.640217902,
     "budget_revenue_sum": 13276645348.183723,
     "cb_remittance_share": 7.243174875869213e-05,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 30793.4940614733,
     "budget_revenue_sum": 7605762853.471805,
     "cb_remittance_share": 4.048705521684387e-06,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2612512.574051228,
     "budget_revenue_sum": 5337553053.66603,
     "cb_remittance_share": 0.0004894588489864016,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 140355.910532337,
     "budget_revenue_sum": 24015946256.42313,
     "cb_remittance_share": 5.844279839475342e-06,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3564987.233109985,
     "budget_revenue_sum": 9230615446.809551,
     "cb_remittance_share": 0.00038621338454113363,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 317183.4630991212,
     "budget_revenue_sum": 5973241335.862994,
     "cb_remittance_share": 5.310072794058564e-05,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2294548.863200207,
     "budget_revenue_sum": 6184082167.330622,
     "cb_remittance_share": 0.00037104113449880886,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1202705.60325871,
     "budget_revenue_sum": 10914238261.184496,
     "cb_remittance_share": 0.00011019601867553359,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 618896.49435702,
     "budget_revenue_sum": 7633253373.8130455,
     "cb_remittance_share": 8.107899267175277e-05,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7993713.798154979,
     "budget_revenue_sum": 5136706358.148473,
     "cb_remittance_share": 0.0015561944251445035,
     "bank_failures": 6
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 663564.7359774061,
     "budget_revenue_sum": 8864644046.329893,
     "cb_remittance_share": 7.4855203718206e-05,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 8979273496.356007,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 183094.322605649,
     "budget_revenue_sum": 7720858172.199039,
     "cb_remittance_share": 2.3714245038838792e-05,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 836192.220716012,
     "budget_revenue_sum": 5233210476.870973,
     "cb_remittance_share": 0.00015978570409344318,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3748264.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3413563.695330018,
     "budget_revenue_sum": 1180794961.9314742,
     "cb_remittance_share": 0.0028909029978806088,
     "bank_failures": 6
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 18971.1303736286,
     "budget_revenue_sum": 2864441454.495631,
     "cb_remittance_share": 6.622977175481851e-06,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 961650.640217902,
     "budget_revenue_sum": 4374853155.703723,
     "cb_remittance_share": 0.00021981323852302294,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 30793.4940614733,
     "budget_revenue_sum": 3860322715.8518047,
     "cb_remittance_share": 7.976922223373886e-06,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2612512.574051228,
     "budget_revenue_sum": 2292836499.72603,
     "cb_remittance_share": 0.0011394238421986898,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 140355.910532337,
     "budget_revenue_sum": 6516368938.363129,
     "cb_remittance_share": 2.1538975441681105e-05,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1694036.343890885,
     "budget_revenue_sum": 2761969228.1295514,
     "cb_remittance_share": 0.0006133436703920531,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 317183.4630991212,
     "budget_revenue_sum": 1788776093.952994,
     "cb_remittance_share": 0.00017731870644479677,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2299128.753305647,
     "budget_revenue_sum": 2135687073.7106214,
     "cb_remittance_share": 0.001076528851818659,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1202705.60325871,
     "budget_revenue_sum": 2775233397.1444955,
     "cb_remittance_share": 0.00043337097503085784,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 618896.49435702,
     "budget_revenue_sum": 2384905560.593045,
     "cb_remittance_share": 0.00025950566118145213,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8286061.79765608,
     "budget_revenue_sum": 1662284229.2384727,
     "cb_remittance_share": 0.004984744276526102,
     "bank_failures": 6
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 663964.4525925061,
     "budget_revenue_sum": 3351489876.8498926,
     "cb_remittance_share": 0.00019811023663797385,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2854153266.2760057,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 196059.10495121,
     "budget_revenue_sum": 2134977215.0390394,
     "cb_remittance_share": 9.183194254727675e-05,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 848383.227378672,
     "budget_revenue_sum": 1865287557.6909726,
     "cb_remittance_share": 0.0004548270446991455,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 10470.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5053.81724996,
     "budget_revenue_sum": 327079.195183719,
     "cb_remittance_share": 0.015451356504412615,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 790.2814638001,
     "budget_revenue_sum": 77295.855349622,
     "cb_remittance_share": 0.01022411176156245,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 455.702920489,
     "budget_revenue_sum": 207648.546471123,
     "cb_remittance_share": 0.0021945875771028963,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66674.928511284,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 420.493403607,
     "budget_revenue_sum": 172658.072369339,
     "cb_remittance_share": 0.002435411202248961,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 195401.455511612,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1704.5754438473,
     "budget_revenue_sum": 125956.975897913,
     "cb_remittance_share": 0.013532997531068411,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1067.42978424352,
     "budget_revenue_sum": 230375.351067384,
     "cb_remittance_share": 0.0046334374719251125,
     "bank_failures": 6
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1534.0637787271,
     "budget_revenue_sum": 86621.260849379,
     "cb_remittance_share": 0.017710014420069458,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 115296.203924112,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 375.0004599,
     "budget_revenue_sum": 165838.432510713,
     "cb_remittance_share": 0.0022612397755012266,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1007.268789179,
     "budget_revenue_sum": 241102.831764084,
     "cb_remittance_share": 0.004177755946743088,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 44.462885494,
     "budget_revenue_sum": 147781.455306339,
     "cb_remittance_share": 0.0003008691814668629,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4647.60607078734,
     "budget_revenue_sum": 200116.519316822,
     "cb_remittance_share": 0.02322449983966245,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1525.10633418942,
     "budget_revenue_sum": 174616.209811113,
     "cb_remittance_share": 0.00873404786324917,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 19093.851854735,
     "budget_revenue_sum": 248608.804625684,
     "cb_remittance_share": 0.07680279820935351,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 90957.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1282.461410268,
     "budget_revenue_sum": 5819016.905944219,
     "cb_remittance_share": 0.00022039142195272627,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 18951.0892614246,
     "budget_revenue_sum": 3474643.151501122,
     "cb_remittance_share": 0.0054541109504258915,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5024.886931802,
     "budget_revenue_sum": 3702948.990252523,
     "cb_remittance_share": 0.0013569959902308367,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 25579.3579096773,
     "budget_revenue_sum": 3469350.773854784,
     "cb_remittance_share": 0.007372952340952298,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3614.1105981678,
     "budget_revenue_sum": 3300631.423779839,
     "cb_remittance_share": 0.0010949755165419134,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 102.450504137,
     "budget_revenue_sum": 4920046.769359112,
     "cb_remittance_share": 2.082307525510479e-05,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 83.394859445,
     "budget_revenue_sum": 2175525.729651513,
     "cb_remittance_share": 3.8333198411934486e-05,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1221.2621357132,
     "budget_revenue_sum": 1756129.669976984,
     "cb_remittance_share": 0.0006954282229792325,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 283.696029387,
     "budget_revenue_sum": 2034232.724331279,
     "cb_remittance_share": 0.0001394609505558222,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 45556.01209492,
     "budget_revenue_sum": 3129362.528995612,
     "cb_remittance_share": 0.014557601323852202,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1271.24872102,
     "budget_revenue_sum": 1578774.313125113,
     "cb_remittance_share": 0.000805212442621783,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 234.26097077949998,
     "budget_revenue_sum": 722793.889946784,
     "cb_remittance_share": 0.0003241048022649272,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 786.9496364061,
     "budget_revenue_sum": 2537873.722782639,
     "cb_remittance_share": 0.0003100822666398283,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2070656.038475722,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7099.82735895,
     "budget_revenue_sum": 1805965.219429413,
     "cb_remittance_share": 0.003931320095518318,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 38977.543899332,
     "budget_revenue_sum": 2250546.670702444,
     "cb_remittance_share": 0.01731914490232112,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 40699.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1282.461410268,
     "budget_revenue_sum": 2033526.371714219,
     "cb_remittance_share": 0.000630658853559353,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 18951.0892614246,
     "budget_revenue_sum": 1064291.587151122,
     "cb_remittance_share": 0.017806294337205614,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5024.886931802,
     "budget_revenue_sum": 936014.480652523,
     "cb_remittance_share": 0.005368385891101818,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 25579.3579096773,
     "budget_revenue_sum": 1043218.349884784,
     "cb_remittance_share": 0.024519658720058325,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3614.1105981678,
     "budget_revenue_sum": 541554.915789839,
     "cb_remittance_share": 0.006673581003131964,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 102.450504137,
     "budget_revenue_sum": 1032568.402619112,
     "cb_remittance_share": 9.921909664980457e-05,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 83.394859445,
     "budget_revenue_sum": 674614.150131513,
     "cb_remittance_share": 0.00012361860395122536,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1004.6083957692,
     "budget_revenue_sum": 612891.526447984,
     "cb_remittance_share": 0.0016391291972845717,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 283.696029387,
     "budget_revenue_sum": 533155.922391279,
     "cb_remittance_share": 0.0005321070581277304,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 43199.39396138,
     "budget_revenue_sum": 1597068.198455612,
     "cb_remittance_share": 0.02704918550325806,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1271.24872102,
     "budget_revenue_sum": 555057.929885113,
     "cb_remittance_share": 0.002290299178831884,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 234.26097077949998,
     "budget_revenue_sum": 313101.873530784,
     "cb_remittance_share": 0.0007481940881981583,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 786.9496364061,
     "budget_revenue_sum": 702440.143422639,
     "cb_remittance_share": 0.0011203084615461875,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 656899.149675722,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7099.82735895,
     "budget_revenue_sum": 586391.901959413,
     "cb_remittance_share": 0.0121076490572706,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 37923.988249962,
     "budget_revenue_sum": 1025371.637342444,
     "cb_remittance_share": 0.03698560294514612,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.80% [2.46% to 3.16%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "20 [12 to 33]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 11]; 99.88% [93.02% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.91% [0.63% to 7.14%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.62% [-1.99% to 3.95%]; 3.07% [0.17% to 8.59%]; 1.89% [-2.18% to 6.67%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.92% [-3.65% to 1.96%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.08% [13.81% to 21.85%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.19% [-0.14% to 4.85%]; 0.08% [-1.01% to 0.62%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.13% [-4.85% to -1.29%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.25% [-0.42% to 5.67%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.29% [-5.13% to -0.67%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m669 [607 to 828])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,196,299 [891,059 to 9,249,867]",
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
   "value": "3,748,264 [706,344 to 5,569,103]",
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
   "value": "10,470 [4,972 to 21,842]",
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
   "value": "90,957 [38,552 to 138,038]",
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
   "value": "40,700 [23,909 to 59,003]",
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
