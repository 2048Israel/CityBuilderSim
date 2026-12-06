# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 094b95b32 (2026-12-06T00:48Z), label MA2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.284.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.54% [2.28% to 3.61%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (15/16 in band) | 2.66% [1.96% to 3.04%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.55% [1.51% to 4.40%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 27]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 21 [13 to 32] | < 12 in every seed* | FAIL | 18 [12 to 38] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 5]; 100.00% [98.79% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 8]; 100.00% [96.21% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.18% [4.77% to 6.13%]; 0.60% [0.00% to 2.82%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.62% [2.36% to 3.71%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.86% [1.80% to 8.01%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.52% [0.43% to 5.20%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.71% [1.73% to 10.31%]; 1.90% [0.88% to 3.30%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.86% [1.80% to 8.01%]; longest spell 130 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.16% [1.21% to 12.46%]; 17.09% [9.60% to 22.28%]; 10.49% [6.44% to 15.22%]; 11.36% [5.87% to 17.19%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 5.78% [0.21% to 9.19%]; 5.89% [0.16% to 9.56%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 104.87% [41.38% to 546.76%]; 58.95% [-0.34% to 247.13%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.23% [0.90% to 7.20%]; 2.18% [-1.84% to 11.23%]; 0.73% [-25.51% to 68.18%]; 15.86% [-16.58% to 157.74%]; 5.67% [-16.77% to 241.00%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.07% [-3.17% to 5.43%]; 1.49% [-2.00% to 7.94%]; -1.01% [-6.00% to 9.64%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.05% [-0.58% to 2.85%]; 1.66% [-1.69% to 5.76%]; -0.32% [-6.36% to 3.89%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | 0.28% [-4.03% to 4.58%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would fail) | -0.35% [-5.35% to 2.44%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.47% [2.29% to 10.40%]; 5.80% [1.08% to 9.32%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.50% [-8.51% to 2.88%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 35.08% [-20.08% to 237.32%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.74% [17.52% to 22.72%] | median ≥ 2.00%* | PASS | 20.54% [17.02% to 22.64%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.91% [-0.30% to 3.56%]; -0.35% [-1.79% to 1.39%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.76% [0.69% to 4.06%]; 0.00% [-1.99% to 0.81%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 22.93% [7.11% to 28.21%]; 1.12% [-2.97% to 4.41%]; -26.54% [-31.79% to -23.71%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -4.12% [-5.46% to -1.60%] | median ≤ -0.50%* | PASS | -2.94% [-5.28% to -1.36%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 1.77% [-0.73% to 7.21%] | median ≥ +0.50%* | PASS | 0.43% [-0.53% to 3.89%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.57% [-7.41% to 0.19%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.73% [-7.03% to 0.21%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.40% [0.52% to 1.90%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -19.29% [-44.91% to -11.26%]; -25.17% [-57.14% to 33.84%]; -48.25% [-61.43% to -31.02%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m738 [626 to 1,430]) | ≥ baseline 16 - 2* | PASS | 16/16 (m794 [667 to 1,503]) | PASS |
| AUTO2 | T2 | info | final population | 5,110,488 [968,331 to 8,177,836] | ≥ 75.00% of baseline 4,884,910* | PASS | 4,884,910 [527,961 to 8,076,048] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.20%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.46%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 79 total; 15/16 runs with failures (16/16 runs observed) | - | info | 41 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,125,596 [434,780 to 4,153,579] | ≥ 75.00% of baseline 2,885,064* | PASS | 2,885,064 [259,203 to 4,560,912] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 106.42% [90.60% to 118.67%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.22%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.29%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 14/16 runs with failures (16/16 runs observed) | - | info | 23 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 6,601 [3,396 to 8,739] | ≥ 75.00% of baseline 5,424* | PASS | 5,424 [3,311 to 7,713] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 117.90% [70.64% to 179.35%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 0.83%] (16/16 runs observed) | - | info | 0.00% [0.00% to 2.51%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 11/16 runs with failures (16/16 runs observed) | - | info | 18 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 70,195 [35,019 to 133,764] | ≥ 75.00% of baseline 51,169* | PASS | 51,169 [11,858 to 94,309] | FAIL |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 112.23% [84.35% to 282.06%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.00% to 1.37%] (16/16 runs observed) | - | info | 0.14% [0.00% to 1.19%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 35 total; 13/16 runs with failures (16/16 runs observed) | - | info | 22 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 24,418 [17,799 to 49,418] | ≥ 75.00% of baseline 24,701* | PASS | 24,701 [6,325 to 46,887] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 74.05% [50.53% to 117.67%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.60% [0.00% to 10.59%] (16/16 runs observed) | - | info | 0.19% [0.00% to 6.21%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 32 total; 12/16 runs with failures (16/16 runs observed) | - | info | 21 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict HIGH R2 (info) FAIL -> PASS
changed verdict SHOCK T2 (info) FAIL -> PASS
time per run (median s): AUTO2 343.9, ZERO_SLACK 298.7, ZERO_HOT 28.2, SHOCK 87.5, HIGH 73.2; total 219.9 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 5110487.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 844830.2086576594,
     "budget_revenue_sum": 2954633192.0261545,
     "cb_remittance_share": 0.00028593404113162106,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 377537.9469425738,
     "budget_revenue_sum": 2186773396.233993,
     "cb_remittance_share": 0.00017264612217834748,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9110463.554591978,
     "budget_revenue_sum": 4539291425.347866,
     "cb_remittance_share": 0.0020070232776239526,
     "bank_failures": 32
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 458826.4151939,
     "budget_revenue_sum": 3961296652.439233,
     "cb_remittance_share": 0.00011582733015245656,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 187159.469459749,
     "budget_revenue_sum": 3229781063.3874702,
     "cb_remittance_share": 5.794803603915237e-05,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4042.4470963521667,
     "budget_revenue_sum": 4208890255.2582035,
     "cb_remittance_share": 9.604543837421046e-07,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3386.6175727833,
     "budget_revenue_sum": 4907245483.608427,
     "cb_remittance_share": 6.901259747643664e-07,
     "bank_failures": 9
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 127225.367204863,
     "budget_revenue_sum": 5508472045.969292,
     "cb_remittance_share": 2.309630804025909e-05,
     "bank_failures": 6
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 290661.8564344482,
     "budget_revenue_sum": 6441745564.007469,
     "cb_remittance_share": 4.512159841557368e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 751381.7411090105,
     "budget_revenue_sum": 8591666916.2779,
     "cb_remittance_share": 8.745471029439368e-05,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3449473.4101114604,
     "budget_revenue_sum": 7188352903.737273,
     "cb_remittance_share": 0.00047986979163447245,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 612433.361527,
     "budget_revenue_sum": 2360647812.3629217,
     "cb_remittance_share": 0.0002594344477476192,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7159440.76411981,
     "budget_revenue_sum": 6785430480.632265,
     "cb_remittance_share": 0.0010551196102524501,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7706668.52836171,
     "budget_revenue_sum": 4938870884.4819765,
     "cb_remittance_share": 0.0015604110147070668,
     "bank_failures": 8
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 809675.6355404935,
     "budget_revenue_sum": 12508995634.480124,
     "cb_remittance_share": 6.472746967060108e-05,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2170614.49022254,
     "budget_revenue_sum": 2837012189.4092183,
     "cb_remittance_share": 0.0007651058033256285,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3125596.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 777514.3211117594,
     "budget_revenue_sum": 872233331.9621544,
     "cb_remittance_share": 0.0008914063389009482,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1122187.6123649739,
     "budget_revenue_sum": 502019126.16299295,
     "cb_remittance_share": 0.0022353483241605177,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1212497.786682278,
     "budget_revenue_sum": 1004834113.2778662,
     "cb_remittance_share": 0.001206664633157201,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 458826.4151939,
     "budget_revenue_sum": 1882660783.6492329,
     "cb_remittance_share": 0.00024371167614408972,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 384355.427005149,
     "budget_revenue_sum": 1047662195.4204702,
     "cb_remittance_share": 0.0003668696156883768,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4042.4470963521667,
     "budget_revenue_sum": 1708041025.1582034,
     "cb_remittance_share": 2.3667154575386996e-06,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 66482.9862147833,
     "budget_revenue_sum": 1581646757.9684274,
     "cb_remittance_share": 4.2034029330404016e-05,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 310984.208530863,
     "budget_revenue_sum": 1599124087.129292,
     "cb_remittance_share": 0.00019447159293881574,
     "bank_failures": 5
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 409737.3237178482,
     "budget_revenue_sum": 1913167877.2474687,
     "cb_remittance_share": 0.00021416694718257002,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 751381.7411090105,
     "budget_revenue_sum": 2414928389.777901,
     "cb_remittance_share": 0.0003111403817560464,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3449473.4101114604,
     "budget_revenue_sum": 2615278588.4172735,
     "cb_remittance_share": 0.0013189697745351974,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 275521.1812249,
     "budget_revenue_sum": 742392557.3549215,
     "cb_remittance_share": 0.00037112600132544084,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2107710.81771,
     "budget_revenue_sum": 2246025421.3522654,
     "cb_remittance_share": 0.0009384180595965872,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2947738.52955795,
     "budget_revenue_sum": 1905613388.841977,
     "cb_remittance_share": 0.0015468712314984639,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 809675.6355404935,
     "budget_revenue_sum": 4190122368.850123,
     "cb_remittance_share": 0.00019323436507719208,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1641697.90655184,
     "budget_revenue_sum": 1023176001.7132183,
     "cb_remittance_share": 0.0016045117397231376,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 6601.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 456.520369707621,
     "budget_revenue_sum": 57355.102183858,
     "cb_remittance_share": 0.007959542435199496,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 100.3616233167,
     "budget_revenue_sum": 34038.166576561,
     "cb_remittance_share": 0.002948502619580279,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 80220.423876888,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 90104.343670759,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 106797.235029298,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 58271.365792461,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 161368.879301128,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 67702.181029319,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 326.498685271,
     "budget_revenue_sum": 73887.788630288,
     "cb_remittance_share": 0.004418844998930744,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 193695.940556011,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 569.060183404,
     "budget_revenue_sum": 68165.967121588,
     "cb_remittance_share": 0.008348156821261912,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 911.86287713,
     "budget_revenue_sum": 177696.475398189,
     "cb_remittance_share": 0.00513157548615786,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 19.739481059,
     "budget_revenue_sum": 66500.492566758,
     "cb_remittance_share": 0.0002968321029980956,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66023.239259171,
     "cb_remittance_share": 0.0,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 90829.184940578,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66543.225755599,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 70195.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1840.04672675941,
     "budget_revenue_sum": 1303426.279948358,
     "cb_remittance_share": 0.0014116998828904333,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 214.8914817016,
     "budget_revenue_sum": 814076.397970961,
     "cb_remittance_share": 0.00026396967439076325,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2150.136188978,
     "budget_revenue_sum": 625002.367171188,
     "cb_remittance_share": 0.0034402048726786313,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1093539.831044959,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 702.446376637,
     "budget_revenue_sum": 798492.325982198,
     "cb_remittance_share": 0.0008797158767592973,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4042.4470963521667,
     "budget_revenue_sum": 838151.406152361,
     "cb_remittance_share": 0.004823051141689932,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2181.2062646693,
     "budget_revenue_sum": 1497054.115221428,
     "cb_remittance_share": 0.001456998943786798,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2279.106039013,
     "budget_revenue_sum": 1542650.049211919,
     "cb_remittance_share": 0.0014773966656775517,
     "bank_failures": 5
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2333.1373110272,
     "budget_revenue_sum": 1136582.820652788,
     "cb_remittance_share": 0.0020527648919479355,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 69581.5971390335,
     "budget_revenue_sum": 5973445.826098711,
     "cb_remittance_share": 0.011648485508150596,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 887.62627456061,
     "budget_revenue_sum": 994907.692343588,
     "cb_remittance_share": 0.0008921694760141339,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 535248.178837489,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 408585.727380558,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4284.631745236,
     "budget_revenue_sum": 1435660.735432971,
     "cb_remittance_share": 0.0029844319340138724,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 47919.569426793,
     "budget_revenue_sum": 5296270.840663883,
     "cb_remittance_share": 0.009047794357281458,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 24402.29807849,
     "budget_revenue_sum": 1777121.806728299,
     "cb_remittance_share": 0.013731359317128015,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 24418.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1840.04672675941,
     "budget_revenue_sum": 347233.210304358,
     "cb_remittance_share": 0.00529916687734611,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 271.2557490136,
     "budget_revenue_sum": 259016.404350961,
     "cb_remittance_share": 0.0010472531641125516,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2150.136188978,
     "budget_revenue_sum": 245692.292402188,
     "cb_remittance_share": 0.008751337569264554,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 285679.624181959,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 254.270185054,
     "budget_revenue_sum": 242359.629203198,
     "cb_remittance_share": 0.0010491441412497622,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4042.4470963521667,
     "budget_revenue_sum": 331223.471673361,
     "cb_remittance_share": 0.012204591286751144,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2181.2062646693,
     "budget_revenue_sum": 322108.537913428,
     "cb_remittance_share": 0.006771649950041173,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2279.106039013,
     "budget_revenue_sum": 494990.276431919,
     "cb_remittance_share": 0.004604345070052035,
     "bank_failures": 5
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2195.1812196442,
     "budget_revenue_sum": 328653.286052788,
     "cb_remittance_share": 0.006679322291308573,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 96102.4110211635,
     "budget_revenue_sum": 907531.717382711,
     "cb_remittance_share": 0.10589427254214256,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 887.62627456061,
     "budget_revenue_sum": 203921.522097588,
     "cb_remittance_share": 0.0043527836857545155,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 208689.665833489,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 195755.772471558,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4209.82871295,
     "budget_revenue_sum": 411438.515359971,
     "cb_remittance_share": 0.010231975266746202,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 45980.096175602,
     "budget_revenue_sum": 838704.403520883,
     "cb_remittance_share": 0.05482276709479222,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 24402.29807849,
     "budget_revenue_sum": 567730.987108299,
     "cb_remittance_share": 0.04298214934996154,
     "bank_failures": 2
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.54% [2.28% to 3.61%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "21 [13 to 32]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 5]; 100.00% [98.79% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.86% [1.80% to 8.01%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.07% [-3.17% to 5.43%]; 1.49% [-2.00% to 7.94%]; -1.01% [-6.00% to 9.64%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "0.28% [-4.03% to 4.58%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.74% [17.52% to 22.72%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.91% [-0.30% to 3.56%]; -0.35% [-1.79% to 1.39%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-4.12% [-5.46% to -1.60%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "1.77% [-0.73% to 7.21%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.57% [-7.41% to 0.19%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m738 [626 to 1,430])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "5,110,488 [968,331 to 8,177,836]",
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
   "value": "3,125,596 [434,780 to 4,153,579]",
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
   "value": "6,601 [3,396 to 8,739]",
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
   "value": "70,195 [35,019 to 133,764]",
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
   "value": "24,418 [17,799 to 49,418]",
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
