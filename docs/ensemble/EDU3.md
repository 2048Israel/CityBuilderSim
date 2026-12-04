# Ensemble baseline: 0.9.271

The ensemble on the model of **0.9.271**: classes snapshot of commit ed8e52093 (2026-12-04T04:08Z), label EDU3, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.267.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.92% [2.05% to 3.51%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (10/16 in band) | 2.85% [2.29% to 3.32%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.49% [1.28% to 6.27%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 26]; 0 [0 to 7] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 24 [12 to 33] | < 12 in every seed* | FAIL | 21 [13 to 28] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 13]; 99.34% [95.11% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 4]; 99.64% [93.70% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.66% [4.90% to 6.81%]; 0.37% [0.00% to 3.94%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 3.01% [2.13% to 3.61%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.98% [1.24% to 6.10%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.96% [1.29% to 4.37%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.66% [1.49% to 7.38%]; 1.75% [1.10% to 3.14%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.98% [1.24% to 6.10%]; longest spell 106 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.37% [0.15% to 10.05%]; 15.66% [10.05% to 28.05%]; 9.78% [6.95% to 16.37%]; 10.95% [6.28% to 21.70%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 8.92% [3.43% to 12.48%]; 9.63% [4.19% to 12.34%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 104.24% [33.75% to 294.88%]; 49.69% [22.63% to 146.00%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.80% [1.06% to 8.97%]; 2.04% [-0.50% to 8.59%]; 11.84% [-0.18% to 78.07%]; 28.14% [-40.24% to 148.46%]; 23.06% [-33.32% to 152.69%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.17% [-0.02% to 6.11%]; 1.40% [-5.89% to 4.74%]; -1.44% [-5.41% to 3.50%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.35% [-0.30% to 4.65%]; 1.45% [-1.20% to 10.64%]; 1.13% [-2.83% to 4.45%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.15% [-3.91% to 3.69%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (12/16 below) | -0.48% [-6.86% to 4.87%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 6.51% [-1.50% to 9.12%]; 6.53% [2.25% to 11.07%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.09% [-9.20% to 2.03%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 61.63% [-31.98% to 193.10%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.97% [15.89% to 27.30%] | median ≥ 2.00%* | PASS | 18.70% [14.31% to 20.68%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.12% [0.72% to 4.78%]; -0.12% [-0.80% to 0.90%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 3.04% [1.08% to 4.85%]; -0.03% [-1.23% to 1.17%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 24.95% [4.69% to 43.98%]; 0.96% [-1.12% to 29.86%]; -25.73% [-30.02% to -6.72%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.50% [-5.45% to 0.12%] | median ≤ -0.50%* | PASS | -2.90% [-5.41% to -0.32%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.21% [-1.19% to 2.97%] | median ≥ +0.50%* | FAIL | 0.52% [-2.94% to 5.71%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -1.96% [-6.56% to 1.63%] | median ≤ 0, ≤ 2 seeds > +1 pt* | FAIL (3 above +1 pt) | -2.76% [-7.09% to 0.73%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.50% [0.45% to 4.16%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -15.37% [-43.81% to 0.90%]; 2.47% [-44.34% to 88.52%]; -37.62% [-64.33% to -15.36%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m685 [657 to 991]) | ≥ baseline 16 - 2* | PASS | 16/16 (m642 [508 to 747]) | PASS |
| AUTO2 | T2 | info | final population | 6,292,754 [3,526,080 to 9,470,096] | ≥ 75.00% of baseline 6,639,468* | PASS | 6,639,468 [1,653,844 to 8,682,322] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.18%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.38%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 40 total; 15/16 runs with failures (16/16 runs observed) | - | info | 36 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,054,550 [2,233,776 to 6,897,059] | ≥ 75.00% of baseline 4,330,546* | PASS | 4,330,546 [1,565,524 to 6,412,635] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.21% [88.87% to 121.89%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.09% [0.00% to 0.40%] (16/16 runs observed) | - | info | 0.10% [0.00% to 0.82%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 15/16 runs with failures (16/16 runs observed) | - | info | 31 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,850 [3,500 to 8,049] | ≥ 75.00% of baseline 12,122* | FAIL | 12,122 [4,870 to 20,393] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 119.07% [54.49% to 217.25%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 1.05%] (16/16 runs observed) | - | info | 0.38% [0.00% to 9.29%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 14/16 runs with failures (16/16 runs observed) | - | info | 19 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 88,592 [25,104 to 143,417] | ≥ 75.00% of baseline 108,063* | PASS | 108,063 [56,009 to 421,742] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 100.88% [66.14% to 190.69%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.16% [0.00% to 5.99%] (16/16 runs observed) | - | info | 0.10% [0.00% to 6.86%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 14/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 41,297 [17,633 to 86,666] | ≥ 75.00% of baseline 51,046* | PASS | 51,046 [30,174 to 216,870] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 97.28% [59.30% to 140.68%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.27% [0.00% to 5.11%] (16/16 runs observed) | - | info | 0.23% [0.00% to 2.66%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 14/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 19/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict AUTO2 A3 (info) PASS -> FAIL
changed verdict ZERO_HOT H2 (info) VACUOUS -> PASS
changed verdict HIGH R2 (info) PASS -> FAIL
changed verdict HIGH R3 (info) PASS -> FAIL
changed verdict ZERO_HOT T2 (info) PASS -> FAIL
time per run (median s): AUTO2 381.2, ZERO_SLACK 325.4, ZERO_HOT 37.7, SHOCK 103.5, HIGH 71.9; total 241.0 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6292754.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 285061.3722437812,
     "budget_revenue_sum": 14504096722.991714,
     "cb_remittance_share": 1.96538521279926e-05,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3481798.6650493024,
     "budget_revenue_sum": 10330228789.289097,
     "cb_remittance_share": 0.0003370495209805428,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5327299.151096291,
     "budget_revenue_sum": 44887042938.80075,
     "cb_remittance_share": 0.00011868233686856051,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 15205534.626712801,
     "budget_revenue_sum": 9373541658.868483,
     "cb_remittance_share": 0.0016221760333594464,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2472619.50902614,
     "budget_revenue_sum": 4177491546.698005,
     "cb_remittance_share": 0.0005918909664773735,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 98879.9186121508,
     "budget_revenue_sum": 10204394220.832365,
     "cb_remittance_share": 9.689935185989437e-06,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 558015.155451866,
     "budget_revenue_sum": 10994836936.241398,
     "cb_remittance_share": 5.075247215468248e-05,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9951182.420289734,
     "budget_revenue_sum": 7361933998.020475,
     "cb_remittance_share": 0.0013517076386402639,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4490791.21179943,
     "budget_revenue_sum": 10087323867.612244,
     "cb_remittance_share": 0.00044519153650039776,
     "bank_failures": 6
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6565985.019097807,
     "budget_revenue_sum": 14281539293.715506,
     "cb_remittance_share": 0.0004597533139853576,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1983628.2257530817,
     "budget_revenue_sum": 7082272743.806742,
     "cb_remittance_share": 0.0002800835688639232,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2968883.230571833,
     "budget_revenue_sum": 1693106938.1330273,
     "cb_remittance_share": 0.0017535119393259305,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1989859.9125416656,
     "budget_revenue_sum": 18743127373.448547,
     "cb_remittance_share": 0.00010616477564787265,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2360545.76562505,
     "budget_revenue_sum": 7798685864.716323,
     "cb_remittance_share": 0.000302685068558139,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4057.7120395869997,
     "budget_revenue_sum": 10157752045.044363,
     "cb_remittance_share": 3.994694910441947e-07,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2627901.39084326,
     "budget_revenue_sum": 5575439548.423199,
     "cb_remittance_share": 0.0004713352854101812,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4054549.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 285061.3722437812,
     "budget_revenue_sum": 5430900720.451714,
     "cb_remittance_share": 5.248878352172701e-05,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3481798.6650493024,
     "budget_revenue_sum": 3196172556.759097,
     "cb_remittance_share": 0.0010893650462288646,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5327299.151096291,
     "budget_revenue_sum": 11959077786.000751,
     "cb_remittance_share": 0.00044546069909607964,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 15261770.6179691,
     "budget_revenue_sum": 3863195486.138482,
     "cb_remittance_share": 0.00395055613228215,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2472619.50902614,
     "budget_revenue_sum": 1882340150.058005,
     "cb_remittance_share": 0.001313588040370889,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 98879.9186121508,
     "budget_revenue_sum": 3805711162.7823644,
     "cb_remittance_share": 2.5981981916846115e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 558015.155451866,
     "budget_revenue_sum": 3250948971.101398,
     "cb_remittance_share": 0.0001716468515538755,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3527220.941082535,
     "budget_revenue_sum": 1859247276.6904757,
     "cb_remittance_share": 0.0018971230913195742,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4490791.21179943,
     "budget_revenue_sum": 3060137813.212243,
     "cb_remittance_share": 0.0014675127350181076,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6565985.019097807,
     "budget_revenue_sum": 3499880051.995506,
     "cb_remittance_share": 0.0018760600139293682,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1983628.2257530817,
     "budget_revenue_sum": 2884847758.0767417,
     "cb_remittance_share": 0.0006876023943376197,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1846056.117181533,
     "budget_revenue_sum": 568964077.6540272,
     "cb_remittance_share": 0.0032445916880961215,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2008827.1116316656,
     "budget_revenue_sum": 8038968512.918546,
     "cb_remittance_share": 0.000249886177362618,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2360545.76562505,
     "budget_revenue_sum": 2547058020.136323,
     "cb_remittance_share": 0.0009267734566559694,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1100677.03910334,
     "budget_revenue_sum": 3548327032.5643635,
     "cb_remittance_share": 0.0003101960526755293,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1647485.54150616,
     "budget_revenue_sum": 1721847780.9231992,
     "cb_remittance_share": 0.0009568125357880541,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5850.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 81.5202016602,
     "budget_revenue_sum": 102513.109734048,
     "cb_remittance_share": 0.0007952173324142604,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 44801.945237361,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 173840.451848118,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 622.189804968,
     "budget_revenue_sum": 59408.165325179,
     "cb_remittance_share": 0.010473136168443446,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 102058.138701938,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 43431.192911471,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 127918.915421868,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 100603.437362779,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 372.7346331623,
     "budget_revenue_sum": 101298.640338298,
     "cb_remittance_share": 0.003679562054510421,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 88.574179593,
     "budget_revenue_sum": 143094.864956351,
     "cb_remittance_share": 0.0006189892252249461,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 62387.971597468,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 207.46984672465,
     "budget_revenue_sum": 86535.335542179,
     "cb_remittance_share": 0.002397515944495589,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 55730.711979338,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 79770.441318461,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 99160.180235968,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 11.0728221,
     "budget_revenue_sum": 60111.047879879,
     "cb_remittance_share": 0.00018420610670649132,
     "bank_failures": 3
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 88591.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1870.0539877812,
     "budget_revenue_sum": 2741733.611183948,
     "cb_remittance_share": 0.0006820699064828784,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 10013.848512881,
     "budget_revenue_sum": 2181235.307713301,
     "cb_remittance_share": 0.004590907032116138,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 18449.452138651,
     "budget_revenue_sum": 17622946.662111837,
     "cb_remittance_share": 0.0010468993915935803,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 594.1815837,
     "budget_revenue_sum": 2114130.786832079,
     "cb_remittance_share": 0.0002810524246659082,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 367.75843582,
     "budget_revenue_sum": 2992536.091268038,
     "cb_remittance_share": 0.00012289189657330697,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1594.9387921508,
     "budget_revenue_sum": 2093164.994724371,
     "cb_remittance_share": 0.000761974711105286,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3343.564247436,
     "budget_revenue_sum": 2636009.784303768,
     "cb_remittance_share": 0.0012684187544922615,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 161188.345878401,
     "budget_revenue_sum": 2692806.797055679,
     "cb_remittance_share": 0.059858860299463267,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8221.648765850001,
     "budget_revenue_sum": 2225788.901872898,
     "cb_remittance_share": 0.0036938133526193185,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 56076.873339237,
     "budget_revenue_sum": 5200547.274886451,
     "cb_remittance_share": 0.01078287925773377,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3708.4055801818,
     "budget_revenue_sum": 1688767.689344668,
     "cb_remittance_share": 0.0021959240478013047,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 728.950711233,
     "budget_revenue_sum": 312982.442722279,
     "cb_remittance_share": 0.0023290466547985413,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 107585.308449845,
     "budget_revenue_sum": 5554511.974181338,
     "cb_remittance_share": 0.019368993882797714,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8261.615806150001,
     "budget_revenue_sum": 4325351.838313261,
     "cb_remittance_share": 0.001910044804441099,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2412715.729513668,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1729047.078979079,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 41297.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1870.0539877812,
     "budget_revenue_sum": 710218.658823948,
     "cb_remittance_share": 0.0026330679496337434,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 659.937174501,
     "budget_revenue_sum": 471445.550263301,
     "cb_remittance_share": 0.0013998163184113773,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2792.987898171,
     "budget_revenue_sum": 3123710.605421838,
     "cb_remittance_share": 0.0008941250490116463,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 594.1815837,
     "budget_revenue_sum": 843724.006282079,
     "cb_remittance_share": 0.0007042369059976107,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 367.75843582,
     "budget_revenue_sum": 609450.852455038,
     "cb_remittance_share": 0.0006034259109468245,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1594.9387921508,
     "budget_revenue_sum": 401615.730894371,
     "cb_remittance_share": 0.003971305577595229,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3312.118542236,
     "budget_revenue_sum": 627042.769048768,
     "cb_remittance_share": 0.005282125407905631,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 31524.620275031,
     "budget_revenue_sum": 779057.295785679,
     "cb_remittance_share": 0.040465085746021326,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1074.62177195,
     "budget_revenue_sum": 390417.391287898,
     "cb_remittance_share": 0.002752494627365517,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 66662.964407027,
     "budget_revenue_sum": 1304651.763955051,
     "cb_remittance_share": 0.051096366286232785,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3708.4055801818,
     "budget_revenue_sum": 353051.942134668,
     "cb_remittance_share": 0.01050385265623965,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 728.950711233,
     "budget_revenue_sum": 175095.015157279,
     "cb_remittance_share": 0.004163172267229997,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8599.190625705,
     "budget_revenue_sum": 1348710.210903338,
     "cb_remittance_share": 0.006375862328457825,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7.98968385,
     "budget_revenue_sum": 1151235.110484561,
     "cb_remittance_share": 6.940097445983123e-06,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 789425.083143668,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 424765.839330079,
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
   "value": "2.92% [2.05% to 3.51%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "24 [12 to 33]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 13]; 99.34% [95.11% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.98% [1.24% to 6.10%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.17% [-0.02% to 6.11%]; 1.40% [-5.89% to 4.74%]; -1.44% [-5.41% to 3.50%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.15% [-3.91% to 3.69%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.97% [15.89% to 27.30%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.12% [0.72% to 4.78%]; -0.12% [-0.80% to 0.90%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.50% [-5.45% to 0.12%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.21% [-1.19% to 2.97%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-1.96% [-6.56% to 1.63%]",
   "verdict": "FAIL"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m685 [657 to 991])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,292,754 [3,526,080 to 9,470,096]",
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
   "value": "4,054,550 [2,233,776 to 6,897,059]",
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
   "value": "5,850 [3,500 to 8,049]",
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
   "value": "88,592 [25,104 to 143,417]",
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
   "value": "41,297 [17,633 to 86,666]",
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
