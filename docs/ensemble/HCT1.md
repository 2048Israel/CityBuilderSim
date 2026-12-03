# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 20d3ee635 (2026-12-03T19:19Z), label HCT1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.267.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.93% [1.90% to 3.47%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (11/16 in band) | 2.85% [2.29% to 3.32%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.39% [2.16% to 6.22%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 6 [0 to 32]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 19 [12 to 34] | < 12 in every seed* | FAIL | 21 [13 to 28] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 12]; 99.13% [96.50% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 4]; 99.64% [93.70% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.70% [4.49% to 6.61%]; 1.32% [0.00% to 6.71%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 3.03% [1.99% to 3.57%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.83% [1.02% to 5.36%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.96% [1.29% to 4.37%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.30% [1.13% to 6.57%]; 1.67% [1.10% to 2.61%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.83% [1.02% to 5.36%]; longest spell 98 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.31% [-1.79% to 8.78%]; 14.56% [6.20% to 26.32%]; 9.86% [5.94% to 14.26%]; 11.59% [6.03% to 16.08%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.36% [0.00% to 11.65%]; 9.88% [0.00% to 11.71%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 87.94% [25.43% to 243.69%]; 48.80% [-5.07% to 119.86%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.11% [0.63% to 10.40%]; 5.48% [-1.19% to 9.81%]; 18.67% [-1.10% to 84.13%]; 55.04% [-14.21% to 264.07%]; 44.93% [-21.84% to 365.77%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.76% [-0.11% to 6.54%]; 3.28% [-3.06% to 7.17%]; 0.49% [-5.48% to 6.59%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.35% [-0.30% to 4.65%]; 1.45% [-1.20% to 10.64%]; 1.13% [-2.83% to 4.45%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.65% [-6.57% to 2.40%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (14/16 below) | -0.48% [-6.86% to 4.87%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.19% [0.91% to 8.75%]; 4.75% [1.73% to 8.25%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.26% [-5.84% to 4.13%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 83.19% [3.12% to 370.03%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 19.33% [16.07% to 22.01%] | median ≥ 2.00%* | PASS | 18.70% [14.31% to 20.68%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.47% [-1.04% to 5.41%]; -0.22% [-2.02% to 0.95%] | ≤ 3.00%; ≤ 1.00%* | PASS | 3.04% [1.08% to 4.85%]; -0.03% [-1.23% to 1.17%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.51% [6.93% to 28.29%]; 1.45% [0.29% to 24.14%]; -25.76% [-29.46% to -16.21%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.22% [-5.38% to 0.03%] | median ≤ -0.50%* | PASS | -2.90% [-5.41% to -0.32%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.20% [-0.13% to 4.49%] | median ≥ +0.50%* | FAIL | 0.52% [-2.94% to 5.71%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.99% [-6.76% to 0.65%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.76% [-7.09% to 0.73%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.05% [0.67% to 3.54%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -23.78% [-49.09% to -0.36%]; -13.41% [-33.22% to 25.67%]; -45.92% [-53.89% to -8.26%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m657 [598 to 1,815]) | ≥ baseline 16 - 2* | PASS | 16/16 (m642 [508 to 747]) | PASS |
| AUTO2 | T2 | info | final population | 6,375,832 [332,219 to 9,387,600] | ≥ 75.00% of baseline 6,639,468* | PASS | 6,639,468 [1,653,844 to 8,682,322] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.26%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.38%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 40 total; 12/16 runs with failures (16/16 runs observed) | - | info | 36 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,127,648 [143,408 to 6,028,587] | ≥ 75.00% of baseline 4,330,546* | PASS | 4,330,546 [1,565,524 to 6,412,635] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 106.11% [73.95% to 124.23%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.11% [0.00% to 1.06%] (16/16 runs observed) | - | info | 0.10% [0.00% to 0.82%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 35 total; 12/16 runs with failures (16/16 runs observed) | - | info | 31 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 10,480 [4,656 to 19,746] | ≥ 75.00% of baseline 12,122* | PASS | 12,122 [4,870 to 20,393] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 133.83% [61.72% to 298.75%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.26% [0.00% to 2.43%] (16/16 runs observed) | - | info | 0.38% [0.00% to 9.29%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 15/16 runs with failures (16/16 runs observed) | - | info | 19 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 100,662 [6,192 to 362,398] | ≥ 75.00% of baseline 108,063* | PASS | 108,063 [56,009 to 421,742] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 100.41% [80.99% to 131.75%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.20% [0.00% to 11.53%] (16/16 runs observed) | - | info | 0.10% [0.00% to 6.86%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 35 total; 12/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 44,879 [5,910 to 100,970] | ≥ 75.00% of baseline 51,046* | PASS | 51,046 [30,174 to 216,870] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 81.04% [53.32% to 140.82%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.42% [0.00% to 14.80%] (16/16 runs observed) | - | info | 0.23% [0.00% to 2.66%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 35 total; 12/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict AUTO2 A3 (info) PASS -> FAIL
changed verdict ZERO_HOT H2 (info) VACUOUS -> PASS
changed verdict SHOCK K2 (info) FAIL -> PASS
changed verdict HIGH R2 (info) PASS -> FAIL
time per run (median s): AUTO2 347.9, ZERO_SLACK 295.9, ZERO_HOT 51.5, SHOCK 90.2, HIGH 79.7; total 234.5 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6375831.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 496497.2638429137,
     "budget_revenue_sum": 8259504602.298484,
     "cb_remittance_share": 6.0112232845629344e-05,
     "bank_failures": 6
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 139886.2551189404,
     "budget_revenue_sum": 6007133967.1478,
     "cb_remittance_share": 2.3286688108498882e-05,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 16938535.790057443,
     "budget_revenue_sum": 23794166654.50742,
     "cb_remittance_share": 0.0007118776646396529,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 13882.98851425782,
     "budget_revenue_sum": 9235175444.81346,
     "cb_remittance_share": 1.5032728503338403e-06,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 56789.747672349,
     "budget_revenue_sum": 7899589817.551216,
     "cb_remittance_share": 7.18894891810385e-06,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 15767049.949678961,
     "budget_revenue_sum": 16684182974.83577,
     "cb_remittance_share": 0.0009450297909978515,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7856494.77446883,
     "budget_revenue_sum": 15112988009.114521,
     "cb_remittance_share": 0.0005198505265623609,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1831248.520557164,
     "budget_revenue_sum": 5491630178.625224,
     "cb_remittance_share": 0.0003334617337643809,
     "bank_failures": 7
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1082935.1030529866,
     "budget_revenue_sum": 16930137074.415386,
     "cb_remittance_share": 6.396493414631029e-05,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5793578.733320857,
     "budget_revenue_sum": 5906581259.526441,
     "cb_remittance_share": 0.000980868370172115,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3475880.4335688897,
     "budget_revenue_sum": 10420174014.365305,
     "cb_remittance_share": 0.0003335722060665228,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3390477.6281225304,
     "budget_revenue_sum": 1300457441.0957403,
     "cb_remittance_share": 0.002607142318525841,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1871235.858812501,
     "budget_revenue_sum": 14234769012.997547,
     "cb_remittance_share": 0.00013145530195143347,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3250902.5914239,
     "budget_revenue_sum": 9817274309.305834,
     "cb_remittance_share": 0.00033114105697773527,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 884036.2572308357,
     "budget_revenue_sum": 487297604.78632426,
     "cb_remittance_share": 0.0018141608917172452,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 13005659.497177772,
     "budget_revenue_sum": 10047433518.70327,
     "cb_remittance_share": 0.0012944260315798828,
     "bank_failures": 7
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4127647.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 496497.2638429137,
     "budget_revenue_sum": 4086807400.958484,
     "cb_remittance_share": 0.00012148780579345861,
     "bank_failures": 6
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 10233.835523850401,
     "budget_revenue_sum": 2266038653.9378004,
     "cb_remittance_share": 4.516178709514328e-06,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12344385.703076337,
     "budget_revenue_sum": 14222098395.00742,
     "cb_remittance_share": 0.0008679721768350132,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 13882.98851425782,
     "budget_revenue_sum": 4126896864.0934587,
     "cb_remittance_share": 3.36402603977055e-06,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 56789.747672349,
     "budget_revenue_sum": 3378364068.321216,
     "cb_remittance_share": 1.680983651373284e-05,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 15767049.949678961,
     "budget_revenue_sum": 7163421361.395769,
     "cb_remittance_share": 0.0022010501901575706,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7856494.77446883,
     "budget_revenue_sum": 4284381159.1945214,
     "cb_remittance_share": 0.0018337525263382212,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 382439.320913364,
     "budget_revenue_sum": 1691230394.3752244,
     "cb_remittance_share": 0.00022613082297083778,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1082935.1030529866,
     "budget_revenue_sum": 5155972539.105387,
     "cb_remittance_share": 0.00021003507967497567,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2800509.300357258,
     "budget_revenue_sum": 1457921471.8214402,
     "cb_remittance_share": 0.001920891731471976,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6737715.54218989,
     "budget_revenue_sum": 5181494532.925304,
     "cb_remittance_share": 0.0013003421116003751,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3363063.411619981,
     "budget_revenue_sum": 729280553.3087403,
     "cb_remittance_share": 0.004611480995018704,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1871235.858812501,
     "budget_revenue_sum": 5405848010.097547,
     "cb_remittance_share": 0.0003461502904479061,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5334122.5736487,
     "budget_revenue_sum": 3736706006.0858335,
     "cb_remittance_share": 0.001427493242701249,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 628536.2428650197,
     "budget_revenue_sum": 59240017.17572428,
     "cb_remittance_share": 0.01060999427128095,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12633543.572634572,
     "budget_revenue_sum": 3675643545.2232695,
     "cb_remittance_share": 0.0034370970463261214,
     "bank_failures": 7
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 10479.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 558.1967859775,
     "budget_revenue_sum": 241460.071905249,
     "cb_remittance_share": 0.002311756066222581,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 304.6394479398,
     "budget_revenue_sum": 112558.850380622,
     "cb_remittance_share": 0.002706490399552325,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3928.67255389528,
     "budget_revenue_sum": 172501.675078803,
     "cb_remittance_share": 0.022774692199948585,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 173.53270325774,
     "budget_revenue_sum": 109436.466928444,
     "cb_remittance_share": 0.0015856935821146883,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 174.427336523,
     "budget_revenue_sum": 249415.187934049,
     "cb_remittance_share": 0.0006993452883435572,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1825.836297599,
     "budget_revenue_sum": 132681.608760402,
     "cb_remittance_share": 0.01376103526824216,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 283.263200778,
     "budget_revenue_sum": 314532.133111983,
     "cb_remittance_share": 0.0009005858891916448,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 138657.202748744,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 289.6756603509,
     "budget_revenue_sum": 71466.993584599,
     "cb_remittance_share": 0.004053278944887988,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2242.577472845,
     "budget_revenue_sum": 139206.627061592,
     "cb_remittance_share": 0.016109703396899138,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 311.952791983688,
     "budget_revenue_sum": 150659.811809383,
     "cb_remittance_share": 0.002070577337361706,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1178.7951499483,
     "budget_revenue_sum": 182716.698420344,
     "cb_remittance_share": 0.006451491079575301,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 374.02138441,
     "budget_revenue_sum": 155569.259729349,
     "cb_remittance_share": 0.0024042113786534834,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 87178.958807622,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1780.8023635806999,
     "budget_revenue_sum": 73307.851393483,
     "cb_remittance_share": 0.024292109640782784,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 774.920786395,
     "budget_revenue_sum": 105409.021032444,
     "cb_remittance_share": 0.0073515604148954765,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 100662.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4453.1134574187,
     "budget_revenue_sum": 6165730.137294249,
     "cb_remittance_share": 0.0007222361923502691,
     "bank_failures": 6
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2447.8755632704,
     "budget_revenue_sum": 1202242.8533202219,
     "cb_remittance_share": 0.002036090758626784,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2568.8121953434998,
     "budget_revenue_sum": 7349170.251389103,
     "cb_remittance_share": 0.0003495377175209617,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5685.37508736782,
     "budget_revenue_sum": 3983950.544488844,
     "cb_remittance_share": 0.001427069694736202,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 110256.054590929,
     "budget_revenue_sum": 5090912.159590249,
     "cb_remittance_share": 0.0216574262400558,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3070.0888958803,
     "budget_revenue_sum": 9698794.375338802,
     "cb_remittance_share": 0.00031654335343850966,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 734885.22827985,
     "budget_revenue_sum": 6375622.964901283,
     "cb_remittance_share": 0.11526485056056456,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 44470.539343938,
     "budget_revenue_sum": 3217970.265534444,
     "cb_remittance_share": 0.013819437618871933,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 497372.40981704654,
     "budget_revenue_sum": 16019844.432176499,
     "cb_remittance_share": 0.031047268400313185,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 10251.666977952,
     "budget_revenue_sum": 510203.415582192,
     "cb_remittance_share": 0.020093293507754833,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 188.79918289,
     "budget_revenue_sum": 1803577.594444883,
     "cb_remittance_share": 0.00010468037719669602,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 921.2591585806,
     "budget_revenue_sum": 676377.042324244,
     "cb_remittance_share": 0.0013620497162571694,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 25671.827870185,
     "budget_revenue_sum": 4142441.224576949,
     "cb_remittance_share": 0.0061972702757675845,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2313454.100783422,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 13317.5872377557,
     "budget_revenue_sum": 186758.425735283,
     "cb_remittance_share": 0.07130916415322781,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5179.6438289028,
     "budget_revenue_sum": 2751727.583194644,
     "cb_remittance_share": 0.001882324347997211,
     "bank_failures": 7
    }
   }
  },
  "HIGH": {
   "final_pop_median": 44879.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1773.1192182187,
     "budget_revenue_sum": 1275703.576914249,
     "cb_remittance_share": 0.0013899147500296511,
     "bank_failures": 6
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2215.4278883704,
     "budget_revenue_sum": 347824.312007222,
     "cb_remittance_share": 0.006369387681917992,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2568.8121953434998,
     "budget_revenue_sum": 1132141.728099103,
     "cb_remittance_share": 0.0022689846435186216,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5685.37508736782,
     "budget_revenue_sum": 1050015.044128844,
     "cb_remittance_share": 0.005414565361856078,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 25090.679039829,
     "budget_revenue_sum": 1554574.211980249,
     "cb_remittance_share": 0.016139904320082582,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3070.0888958803,
     "budget_revenue_sum": 2253308.692618802,
     "cb_remittance_share": 0.0013624803853715369,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 67486.17682286,
     "budget_revenue_sum": 2076136.029761283,
     "cb_remittance_share": 0.03250566237252751,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 44048.277773838,
     "budget_revenue_sum": 1761084.911964444,
     "cb_remittance_share": 0.025012012467191775,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2574.13323254654,
     "budget_revenue_sum": 3238887.387856499,
     "cb_remittance_share": 0.0007947584847184532,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 679.7102376978,
     "budget_revenue_sum": 232187.767544192,
     "cb_remittance_share": 0.00292741622389057,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 188.79918289,
     "budget_revenue_sum": 413421.136404883,
     "cb_remittance_share": 0.0004566752066229627,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 921.2591585806,
     "budget_revenue_sum": 317269.858654244,
     "cb_remittance_share": 0.0029037084155686364,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 25671.827870185,
     "budget_revenue_sum": 1575928.693826949,
     "cb_remittance_share": 0.01628996792224407,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 455227.698083422,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 23272.5725024957,
     "budget_revenue_sum": 157210.533319283,
     "cb_remittance_share": 0.1480344351687353,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4530.0236361728,
     "budget_revenue_sum": 791395.723319644,
     "cb_remittance_share": 0.005724094157561081,
     "bank_failures": 7
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.93% [1.90% to 3.47%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "19 [12 to 34]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 12]; 99.13% [96.50% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.83% [1.02% to 5.36%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.76% [-0.11% to 6.54%]; 3.28% [-3.06% to 7.17%]; 0.49% [-5.48% to 6.59%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.65% [-6.57% to 2.40%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "19.33% [16.07% to 22.01%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.47% [-1.04% to 5.41%]; -0.22% [-2.02% to 0.95%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.22% [-5.38% to 0.03%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.20% [-0.13% to 4.49%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.99% [-6.76% to 0.65%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m657 [598 to 1,815])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,375,832 [332,219 to 9,387,600]",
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
   "value": "4,127,648 [143,408 to 6,028,587]",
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
   "value": "10,480 [4,656 to 19,746]",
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
   "value": "100,662 [6,192 to 362,398]",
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
   "value": "44,879 [5,910 to 100,970]",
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
