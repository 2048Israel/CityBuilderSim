# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 56110aaac (2026-11-29T05:45Z), label ASH2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.222.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.95% [2.30% to 3.63%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (9/16 in band) | 2.83% [1.86% to 3.59%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.39% [1.96% to 5.95%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 4 [0 to 18]; 0 [0 to 20] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 19 [12 to 43] | < 12 in every seed* | FAIL | 13 [5 to 21] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 9]; 99.16% [89.40% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 11]; 97.82% [95.64% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.66% [5.08% to 6.56%]; 1.18% [0.00% to 6.25%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 3.05% [2.40% to 3.72%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.91% [1.36% to 5.07%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.51% [1.09% to 5.50%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.87% [2.05% to 6.20%]; 1.96% [1.32% to 2.44%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.91% [1.36% to 5.07%]; longest spell 87 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.01% [-0.35% to 8.92%]; 16.68% [9.64% to 26.66%]; 9.82% [6.72% to 15.29%]; 11.00% [7.15% to 16.92%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.15% [6.38% to 12.10%]; 10.61% [7.63% to 12.98%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 112.06% [51.38% to 219.59%]; 39.59% [6.23% to 116.57%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.17% [-0.08% to 7.90%]; 5.16% [0.36% to 10.24%]; 10.45% [-28.70% to 52.10%]; 31.08% [-37.77% to 141.84%]; 27.92% [-50.28% to 209.81%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.05% [-3.49% to 4.36%]; 3.02% [-2.23% to 5.48%]; 1.30% [-6.01% to 8.77%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.46% [-1.92% to 4.93%]; 2.02% [-3.22% to 7.50%]; -0.23% [-2.35% to 7.34%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | 0.00% [-3.53% to 6.72%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.10% [-3.70% to 2.92%] | FAIL |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.46% [1.30% to 10.65%]; 4.62% [0.72% to 9.29%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -3.63% [-15.76% to 3.91%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 55.77% [-27.08% to 163.08%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 14.74% [12.32% to 21.76%] | median ≥ 2.00%* | PASS | 17.58% [13.37% to 21.59%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.95% [-0.26% to 4.83%]; 0.11% [-1.42% to 1.69%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.90% [0.91% to 5.06%]; 0.08% [-1.71% to 0.72%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 19.48% [12.06% to 27.19%]; 1.59% [0.78% to 4.93%]; -27.62% [-32.76% to -21.03%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.06% [-5.21% to -1.21%] | median ≤ -0.50%* | PASS | -2.13% [-4.04% to -0.68%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.59% [-0.18% to 2.87%] | median ≥ +0.50%* | PASS | 0.41% [-0.64% to 3.82%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.22% [-7.31% to -0.76%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.22% [-4.16% to 1.44%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.10% [0.74% to 2.84%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -26.08% [-44.13% to -5.01%]; -14.30% [-30.65% to 12.18%]; -42.88% [-57.18% to -24.26%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m628 [483 to 1,111]) | ≥ baseline 16 - 2* | PASS | 16/16 (m594 [484 to 660]) | PASS |
| AUTO2 | T2 | info | final population | 6,364,526 [3,241,467 to 8,714,626] | ≥ 75.00% of baseline 7,771,988* | PASS | 7,771,988 [3,997,257 to 8,873,521] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.18%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.14%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 108 total; 15/16 runs with failures (16/16 runs observed) | - | info | 58 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,669,856 [1,479,886 to 6,372,889] | ≥ 75.00% of baseline 4,912,754* | PASS | 4,912,754 [2,301,055 to 7,383,250] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.13% [85.58% to 158.55%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 0.47%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.33%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 92 total; 15/16 runs with failures (16/16 runs observed) | - | info | 46 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 14,553 [9,531 to 23,429] | ≥ 75.00% of baseline 16,140* | PASS | 16,140 [8,343 to 28,077] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 116.83% [81.92% to 302.76%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 3.44%] (16/16 runs observed) | - | info | 0.33% [0.00% to 1.87%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 8/16 runs with failures (16/16 runs observed) | - | info | 31 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 123,094 [10,000 to 343,907] | ≥ 75.00% of baseline 159,928* | PASS | 159,928 [98,755 to 803,864] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 98.62% [85.35% to 118.05%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 1.91%] (16/16 runs observed) | - | info | 0.64% [0.00% to 5.84%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 64 total; 15/16 runs with failures (16/16 runs observed) | - | info | 47 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 58,922 [8,696 to 130,925] | ≥ 75.00% of baseline 81,021* | FAIL | 81,021 [38,160 to 392,442] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 83.97% [68.89% to 106.91%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.17% [0.00% to 1.97%] (16/16 runs observed) | - | info | 0.08% [0.00% to 1.88%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 62 total; 16/16 runs with failures (16/16 runs observed) | - | info | 42 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict ZERO_HOT H2 (info) FAIL -> VACUOUS
changed verdict HIGH R2 (info) FAIL -> PASS
changed verdict HIGH T2 (info) PASS -> FAIL
time per run (median s): AUTO2 405.6, ZERO_SLACK 361.8, ZERO_HOT 25.6, SHOCK 92.3, HIGH 64.5; total 251.4 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6364526.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3688760.089169277,
     "budget_revenue_sum": 8454936507.872583,
     "cb_remittance_share": 0.00043628477703346307,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 23956706.04713536,
     "budget_revenue_sum": 13866813808.075611,
     "cb_remittance_share": 0.0017276287385631227,
     "bank_failures": 10
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 146974.135643347,
     "budget_revenue_sum": 12976430478.19795,
     "cb_remittance_share": 1.1326237665302657e-05,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6193700.507727628,
     "budget_revenue_sum": 14328979424.88591,
     "cb_remittance_share": 0.0004322499407718246,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 453416.6772656891,
     "budget_revenue_sum": 5108137305.738056,
     "cb_remittance_share": 8.87636040551139e-05,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6213328.876745135,
     "budget_revenue_sum": 20795336527.942806,
     "cb_remittance_share": 0.00029878472360359503,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2448534.227072463,
     "budget_revenue_sum": 8236462521.03275,
     "cb_remittance_share": 0.0002972798359513991,
     "bank_failures": 13
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5221346.957903566,
     "budget_revenue_sum": 7767559128.419045,
     "cb_remittance_share": 0.0006721991904510011,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1446940.5537195874,
     "budget_revenue_sum": 9067216664.43695,
     "cb_remittance_share": 0.0001595793513344305,
     "bank_failures": 24
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9507146.325084621,
     "budget_revenue_sum": 5375388832.48367,
     "cb_remittance_share": 0.001768643464010006,
     "bank_failures": 7
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5190649.70711473,
     "budget_revenue_sum": 28553156522.902317,
     "cb_remittance_share": 0.00018178899775761538,
     "bank_failures": 15
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2326703.1845190492,
     "budget_revenue_sum": 14259096605.037949,
     "cb_remittance_share": 0.0001631732534652294,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1500574.97348885,
     "budget_revenue_sum": 29856138630.49578,
     "cb_remittance_share": 5.0260182405373964e-05,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1770940.33883456,
     "budget_revenue_sum": 14992150616.286276,
     "cb_remittance_share": 0.00011812450289225029,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 27423837.811188515,
     "budget_revenue_sum": 20453428504.038704,
     "cb_remittance_share": 0.001340794175693989,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9760456.55498144,
     "budget_revenue_sum": 16288907942.518776,
     "cb_remittance_share": 0.0005992087738125045,
     "bank_failures": 15
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4669856.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3688760.089169277,
     "budget_revenue_sum": 3226761992.342583,
     "cb_remittance_share": 0.001143176998465663,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 23956706.04713536,
     "budget_revenue_sum": 5123040089.9656105,
     "cb_remittance_share": 0.004676267533814317,
     "bank_failures": 9
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 146974.135643347,
     "budget_revenue_sum": 3313145616.23795,
     "cb_remittance_share": 4.4360904308889065e-05,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6193700.507727628,
     "budget_revenue_sum": 6070158364.56591,
     "cb_remittance_share": 0.001020352375628762,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 298896.0708515801,
     "budget_revenue_sum": 1664229796.118056,
     "cb_remittance_share": 0.00017960024003222283,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6213328.876745135,
     "budget_revenue_sum": 8481717334.262805,
     "cb_remittance_share": 0.0007325555228828161,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3046447.740873239,
     "budget_revenue_sum": 2741282236.0027504,
     "cb_remittance_share": 0.0011113221764846334,
     "bank_failures": 9
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5221346.957903566,
     "budget_revenue_sum": 2602396770.6490455,
     "cb_remittance_share": 0.0020063608350548894,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1616185.3194854704,
     "budget_revenue_sum": 1774514301.1599507,
     "cb_remittance_share": 0.000910776159103939,
     "bank_failures": 22
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9507146.325084621,
     "budget_revenue_sum": 2625756268.1236706,
     "cb_remittance_share": 0.0036207268894299536,
     "bank_failures": 6
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5190649.70711473,
     "budget_revenue_sum": 12343550559.602316,
     "cb_remittance_share": 0.0004205151250485875,
     "bank_failures": 10
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2326703.1845190492,
     "budget_revenue_sum": 5920949083.247948,
     "cb_remittance_share": 0.0003929611877767967,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1500574.97348885,
     "budget_revenue_sum": 7620945833.375782,
     "cb_remittance_share": 0.00019690140912918073,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1770940.33883456,
     "budget_revenue_sum": 5652550563.876276,
     "cb_remittance_share": 0.0003132993360823871,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 28070242.103497814,
     "budget_revenue_sum": 7572636808.998703,
     "cb_remittance_share": 0.003706798940910705,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9760456.55498144,
     "budget_revenue_sum": 6748267707.208775,
     "cb_remittance_share": 0.0014463647529209492,
     "bank_failures": 14
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 14553.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4226.84689304,
     "budget_revenue_sum": 122833.604387023,
     "cb_remittance_share": 0.03441116064397239,
     "bank_failures": 5
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 107671.364903271,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 226237.290786519,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1390.761609079,
     "budget_revenue_sum": 160183.68588279,
     "cb_remittance_share": 0.008682292465767403,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 244114.761934468,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3357.0272892,
     "budget_revenue_sum": 100548.818338381,
     "cb_remittance_share": 0.03338703870096673,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 295038.544298669,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1517.845718015,
     "budget_revenue_sum": 110216.65503277,
     "cb_remittance_share": 0.013771473263852084,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 137085.731591758,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 186.836175707,
     "budget_revenue_sum": 214537.599945861,
     "cb_remittance_share": 0.0008708784649131364,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 140.1553543836,
     "budget_revenue_sum": 116862.660688149,
     "cb_remittance_share": 0.001199316818206015,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 325140.09606624,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 339.429109238,
     "budget_revenue_sum": 288033.473143448,
     "cb_remittance_share": 0.0011784363307974128,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3649.29518407,
     "budget_revenue_sum": 210130.736852091,
     "cb_remittance_share": 0.017366784311229552,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 231631.790652429,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 942.5337714701,
     "budget_revenue_sum": 110042.27138223,
     "cb_remittance_share": 0.008565197352172281,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 123094.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 602.676120887,
     "budget_revenue_sum": 2986527.063453348,
     "cb_remittance_share": 0.00020179831224771165,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 112156.444967362,
     "budget_revenue_sum": 14289403.25722027,
     "cb_remittance_share": 0.007848924335639464,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 39.710993347,
     "budget_revenue_sum": 1795057.698209619,
     "cb_remittance_share": 2.2122404971498985e-05,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1491.820111628,
     "budget_revenue_sum": 3346908.81711049,
     "cb_remittance_share": 0.00044573073039854826,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 20125.2767604381,
     "budget_revenue_sum": 2902060.847366138,
     "cb_remittance_share": 0.006934822465457079,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 17618.385275765,
     "budget_revenue_sum": 13145050.18579497,
     "cb_remittance_share": 0.0013403056684259814,
     "bank_failures": 6
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 27914.393050663,
     "budget_revenue_sum": 3589615.220630469,
     "cb_remittance_share": 0.007776430434725035,
     "bank_failures": 9
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1367.023020466,
     "budget_revenue_sum": 1871937.51885227,
     "cb_remittance_share": 0.0007302717140389145,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3069.6122308473,
     "budget_revenue_sum": 679703.950260578,
     "cb_remittance_share": 0.0045161017964814,
     "bank_failures": 8
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1209.4534015904,
     "budget_revenue_sum": 13648835.927390661,
     "cb_remittance_share": 8.861220165767055e-05,
     "bank_failures": 5
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 181329.90457983039,
     "budget_revenue_sum": 9509643.290605849,
     "cb_remittance_share": 0.0190680027671446,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9581.88870193909,
     "budget_revenue_sum": 15238698.14543787,
     "cb_remittance_share": 0.0006287865676247216,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 142.35027185,
     "budget_revenue_sum": 2936695.427951948,
     "cb_remittance_share": 4.8472943600172776e-05,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 113260.36815206,
     "budget_revenue_sum": 14546279.37960609,
     "cb_remittance_share": 0.0077862087752041415,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 207.90255315230002,
     "budget_revenue_sum": 5785229.032263029,
     "cb_remittance_share": 3.5936788672128685e-05,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 18360.364894541,
     "budget_revenue_sum": 3404390.04258503,
     "cb_remittance_share": 0.005393143754056912,
     "bank_failures": 7
    }
   }
  },
  "HIGH": {
   "final_pop_median": 58921.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 602.676120887,
     "budget_revenue_sum": 934955.184793348,
     "cb_remittance_share": 0.0006446042876592089,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 34.857418362000004,
     "budget_revenue_sum": 2942785.122400271,
     "cb_remittance_share": 1.1845043695738374e-05,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 39.710993347,
     "budget_revenue_sum": 765877.160419619,
     "cb_remittance_share": 5.185034284772588e-05,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1491.820111628,
     "budget_revenue_sum": 943251.62458049,
     "cb_remittance_share": 0.0015815717383911054,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 13613.3988759891,
     "budget_revenue_sum": 913661.843661338,
     "cb_remittance_share": 0.014899822040762713,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 17687.943985605,
     "budget_revenue_sum": 3465429.68392497,
     "cb_remittance_share": 0.0051041127937622765,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 27914.393050663,
     "budget_revenue_sum": 1444084.118700469,
     "cb_remittance_share": 0.019330171067723643,
     "bank_failures": 9
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 935.806090566,
     "budget_revenue_sum": 496664.85114927,
     "cb_remittance_share": 0.0018841802241502858,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3069.6122308473,
     "budget_revenue_sum": 378240.513651578,
     "cb_remittance_share": 0.008115503548821108,
     "bank_failures": 8
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1209.4534015904,
     "budget_revenue_sum": 3709502.664110661,
     "cb_remittance_share": 0.0003260419282864599,
     "bank_failures": 5
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 617.2734862304,
     "budget_revenue_sum": 2035714.618255849,
     "cb_remittance_share": 0.0003032220138789714,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 9581.88870193909,
     "budget_revenue_sum": 4248702.33544787,
     "cb_remittance_share": 0.002255250649591349,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 142.35027185,
     "budget_revenue_sum": 995923.674341948,
     "cb_remittance_share": 0.00014293291295044,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 14059.63895456,
     "budget_revenue_sum": 3039880.960776091,
     "cb_remittance_share": 0.0046250623415762075,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 207.90255315230002,
     "budget_revenue_sum": 1884498.373983029,
     "cb_remittance_share": 0.00011032249007086291,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 18360.364894541,
     "budget_revenue_sum": 929931.48633503,
     "cb_remittance_share": 0.01974378238003465,
     "bank_failures": 7
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.95% [2.30% to 3.63%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "19 [12 to 43]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 9]; 99.16% [89.40% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.91% [1.36% to 5.07%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.05% [-3.49% to 4.36%]; 3.02% [-2.23% to 5.48%]; 1.30% [-6.01% to 8.77%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "0.00% [-3.53% to 6.72%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "14.74% [12.32% to 21.76%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.95% [-0.26% to 4.83%]; 0.11% [-1.42% to 1.69%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.06% [-5.21% to -1.21%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.59% [-0.18% to 2.87%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.22% [-7.31% to -0.76%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m628 [483 to 1,111])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,364,526 [3,241,467 to 8,714,626]",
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
   "value": "4,669,856 [1,479,886 to 6,372,889]",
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
   "value": "14,553 [9,531 to 23,429]",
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
   "value": "123,094 [10,000 to 343,907]",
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
   "value": "58,922 [8,696 to 130,925]",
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
