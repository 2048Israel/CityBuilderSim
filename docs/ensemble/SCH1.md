# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 2c723e2ae (2026-12-17T21:22Z), label SCH1-R11, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.351.md` for T1, T2 and F1.
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.59% [2.09% to 3.24%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (12/16 in band) | 2.54% [2.29% to 2.87%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.10% [1.64% to 5.21%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 9 [0 to 13]; 2 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 26 [12 to 45] | < 12 in every seed* | FAIL | 22 [13 to 44] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 5 [0 to 16]; 98.92% [95.61% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 3 [0 to 23]; 98.91% [95.36% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.64% [4.72% to 6.29%]; 1.09% [0.00% to 7.13%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.71% [2.17% to 3.38%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.65% [1.33% to 6.56%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.72% [1.46% to 5.39%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.11% [1.43% to 7.16%]; 1.40% [0.34% to 2.15%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.65% [1.33% to 6.56%]; longest spell 88 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.70% [0.30% to 11.28%]; 15.11% [8.95% to 27.64%]; 9.27% [5.42% to 14.42%]; 10.19% [5.49% to 18.56%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.21% [2.87% to 12.61%]; 10.39% [6.47% to 12.51%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 95.59% [37.64% to 334.73%]; 35.52% [4.54% to 216.51%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 1.11% [-0.20% to 7.33%]; 2.87% [0.36% to 8.18%]; 1.86% [-12.44% to 50.60%]; 34.51% [2.99% to 173.70%]; 10.05% [-21.28% to 202.67%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.19% [-1.33% to 4.23%]; 2.39% [-1.54% to 6.71%]; 1.99% [-6.54% to 5.27%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.10% [-0.12% to 7.14%]; 0.48% [-2.58% to 5.47%]; -0.35% [-6.49% to 3.92%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.78% [-8.62% to 0.82%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.26% [-5.41% to 3.20%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.30% [2.74% to 6.36%]; 5.83% [3.29% to 11.36%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | 0.03% [-0.99% to 0.86%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 58.74% [0.72% to 204.46%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 14.10% [9.56% to 19.59%] | median ≥ 2.00%* | PASS | 19.41% [15.79% to 22.18%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.49% [-1.02% to 6.19%]; -0.10% [-2.69% to 4.02%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.73% [-0.27% to 3.77%]; 0.01% [-1.53% to 1.99%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 18.42% [0.12% to 30.86%]; 1.68% [0.08% to 3.95%]; -26.51% [-33.80% to -22.52%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.65% [-4.42% to -1.26%] | median ≤ -0.50%* | PASS | -3.38% [-4.62% to -0.33%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.19% [-0.21% to 1.05%] | median ≥ +0.50%* | FAIL | 1.03% [-0.22% to 6.82%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -1.72% [-5.86% to 1.91%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -3.06% [-3.90% to 2.25%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.84% [0.01% to 1.84%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -16.73% [-44.35% to -6.98%]; -15.33% [-39.63% to 0.79%]; -37.05% [-56.67% to -25.49%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m586 [492 to 918]) | ≥ baseline 16 - 2* | PASS | 16/16 (m738 [673 to 1,049]) | PASS |
| AUTO2 | T2 | info | final population | 6,471,938 [4,312,434 to 10,088,107] | ≥ 75.00% of baseline 6,241,213* | PASS | 6,241,213 [4,433,191 to 9,587,503] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 0.31%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.29%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 13/16 runs with failures (16/16 runs observed) | - | info | 44 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,305,882 [2,203,245 to 7,468,904] | ≥ 75.00% of baseline 3,641,496* | PASS | 3,641,496 [2,608,881 to 5,039,026] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 103.98% [86.79% to 123.41%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.13% [0.00% to 0.51%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.40%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 24 total; 14/16 runs with failures (16/16 runs observed) | - | info | 42 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 15,100 [6,767 to 34,409] | ≥ 75.00% of baseline 4,784* | PASS | 4,784 [3,644 to 7,829] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 98.97% [49.40% to 337.96%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.41% [0.00% to 1.10%] (16/16 runs observed) | - | info | 0.00% [0.00% to 1.66%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 14 total; 12/16 runs with failures (16/16 runs observed) | - | info | 18 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 114,610 [37,072 to 176,366] | ≥ 75.00% of baseline 57,292* | PASS | 57,292 [17,176 to 129,673] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 104.17% [63.24% to 177.77%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 0.23%] (16/16 runs observed) | - | info | 0.05% [0.00% to 1.04%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 13/16 runs with failures (16/16 runs observed) | - | info | 26 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 61,467 [19,277 to 123,354] | ≥ 75.00% of baseline 27,004* | PASS | 27,004 [6,445 to 44,359] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 87.92% [61.82% to 113.72%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.62%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.86%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 21 total; 13/16 runs with failures (16/16 runs observed) | - | info | 26 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict HIGH R2 (info) PASS -> FAIL
time per run (median s): AUTO2 384.6, ZERO_SLACK 313.6, ZERO_HOT 44.5, SHOCK 108.1, HIGH 90.5; total 255.6 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6471938.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 37163.044129,
     "budget_revenue_sum": 982098816.1040338,
     "cb_remittance_share": 3.784043267298198e-05,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1402076.074053839,
     "budget_revenue_sum": 1457123983.7167227,
     "cb_remittance_share": 0.000962221533460405,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 10816.2311653612,
     "budget_revenue_sum": 1777517795.064481,
     "cb_remittance_share": 6.0850199055075174e-06,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1052915.85457366,
     "budget_revenue_sum": 1482018855.3447359,
     "cb_remittance_share": 0.000710460498377896,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2350596.238106948,
     "budget_revenue_sum": 1974751065.6156003,
     "cb_remittance_share": 0.0011903253422851975,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4046356.883284742,
     "budget_revenue_sum": 1578293827.8479857,
     "cb_remittance_share": 0.00256375385361671,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1353570.114543493,
     "budget_revenue_sum": 586601468.939686,
     "cb_remittance_share": 0.002307478221952196,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1259779.0883812201,
     "budget_revenue_sum": 897380599.6254427,
     "cb_remittance_share": 0.001403840342555922,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1852914.5393896033,
     "budget_revenue_sum": 1425324545.6141498,
     "cb_remittance_share": 0.0012999948293118124,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9548.0054568589,
     "budget_revenue_sum": 954862965.9432954,
     "cb_remittance_share": 9.99934629093774e-06,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1796593.056762173,
     "budget_revenue_sum": 1287264119.5572448,
     "cb_remittance_share": 0.0013956677805795693,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 684765474.4175893,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7238316.9189819,
     "budget_revenue_sum": 2328681999.066683,
     "cb_remittance_share": 0.003108332061605217,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 219532.126749041,
     "budget_revenue_sum": 1209885058.6915364,
     "cb_remittance_share": 0.00018144874603746248,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 30268.2628727265,
     "budget_revenue_sum": 622142196.100651,
     "cb_remittance_share": 4.86516797324412e-05,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 515769.9404222,
     "budget_revenue_sum": 1455170762.2744038,
     "cb_remittance_share": 0.00035443946084792244,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4305881.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 37163.044129,
     "budget_revenue_sum": 602379713.6440339,
     "cb_remittance_share": 6.16937179112258e-05,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1412434.498298139,
     "budget_revenue_sum": 956594384.0317227,
     "cb_remittance_share": 0.001476523928925031,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 10816.2311653612,
     "budget_revenue_sum": 1216064186.600481,
     "cb_remittance_share": 8.894457450965706e-06,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1052915.85457366,
     "budget_revenue_sum": 957971179.7357358,
     "cb_remittance_share": 0.0010991101578485018,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2350596.238106948,
     "budget_revenue_sum": 1675415353.6756003,
     "cb_remittance_share": 0.0014029931341801936,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4046356.883284742,
     "budget_revenue_sum": 1350724173.3249857,
     "cb_remittance_share": 0.0029956944305839293,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1066025.1128384,
     "budget_revenue_sum": 422009778.6726859,
     "cb_remittance_share": 0.002526067325243706,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1259820.64600982,
     "budget_revenue_sum": 599181325.8834428,
     "cb_remittance_share": 0.0021025699426668876,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1852914.5393896033,
     "budget_revenue_sum": 1036367164.4971498,
     "cb_remittance_share": 0.0017878939075502706,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9548.0054568589,
     "budget_revenue_sum": 662417408.1832954,
     "cb_remittance_share": 1.4413880642184004e-05,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1796593.056762173,
     "budget_revenue_sum": 1228404626.3597448,
     "cb_remittance_share": 0.0014625417539220755,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 557146047.3720893,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7238316.9189819,
     "budget_revenue_sum": 1410417721.5826828,
     "cb_remittance_share": 0.005132037699341662,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 219532.126749041,
     "budget_revenue_sum": 858049414.1625365,
     "cb_remittance_share": 0.000255850214597846,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 14982.1319629585,
     "budget_revenue_sum": 568998293.455451,
     "cb_remittance_share": 2.6330715109836276e-05,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 292235.9760917,
     "budget_revenue_sum": 1156704950.0304039,
     "cb_remittance_share": 0.0002526452195817253,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 15100.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 788.36392147,
     "budget_revenue_sum": 94282.242891558,
     "cb_remittance_share": 0.008361743391878831,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 886.100189559,
     "budget_revenue_sum": 193050.697438891,
     "cb_remittance_share": 0.004589986989503053,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 152639.071834138,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1179.9106185515,
     "budget_revenue_sum": 163539.730766049,
     "cb_remittance_share": 0.007214825492402306,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 82643.973116408,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1126.8643151774,
     "budget_revenue_sum": 102256.882785541,
     "cb_remittance_share": 0.011019936110713686,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 875.904597643,
     "budget_revenue_sum": 96324.178432448,
     "cb_remittance_share": 0.009093299438388365,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 979.166311073,
     "budget_revenue_sum": 93998.012190019,
     "cb_remittance_share": 0.010416883168695039,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 226.0246993491,
     "budget_revenue_sum": 160184.126588548,
     "cb_remittance_share": 0.0014110305694001212,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2014.169614443,
     "budget_revenue_sum": 341734.965907101,
     "cb_remittance_share": 0.005893952376504962,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 662.6850586232,
     "budget_revenue_sum": 186748.798626228,
     "cb_remittance_share": 0.0035485371980868473,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 316.9871151145,
     "budget_revenue_sum": 344408.608240899,
     "cb_remittance_share": 0.0009203809298888986,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 414.227844208,
     "budget_revenue_sum": 246444.563996608,
     "cb_remittance_share": 0.0016808155046735029,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 646.349766769,
     "budget_revenue_sum": 103736.915810721,
     "cb_remittance_share": 0.006230663035599918,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 285.46776039938,
     "budget_revenue_sum": 129842.955858408,
     "cb_remittance_share": 0.0021985617819011974,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 50.2566726841,
     "budget_revenue_sum": 86799.629498119,
     "cb_remittance_share": 0.000578996396352004,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 114609.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 831358.444574858,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1177.329284799,
     "budget_revenue_sum": 727565.361123691,
     "cb_remittance_share": 0.0016181766583563979,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 10336.9339350112,
     "budget_revenue_sum": 8213386.914161138,
     "cb_remittance_share": 0.0012585470577538168,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 61.75457471,
     "budget_revenue_sum": 3403583.694475749,
     "cb_remittance_share": 1.8143985943472443e-05,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 245.079906948,
     "budget_revenue_sum": 2244005.227730408,
     "cb_remittance_share": 0.00010921539037405648,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2269.267834742,
     "budget_revenue_sum": 1688664.866545741,
     "cb_remittance_share": 0.0013438236797002328,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 601554.130865948,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5436.6543799,
     "budget_revenue_sum": 2328013.006502719,
     "cb_remittance_share": 0.0023353195900169253,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3264.5365479034,
     "budget_revenue_sum": 2358601.675999848,
     "cb_remittance_share": 0.0013840982905769842,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9487.0649272589,
     "budget_revenue_sum": 4467998.133875401,
     "cb_remittance_share": 0.002123336815055945,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1565.0564631729999,
     "budget_revenue_sum": 4038981.223354828,
     "cb_remittance_share": 0.0003874879274316221,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2217920.259689299,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5016.2290849,
     "budget_revenue_sum": 4128790.254182908,
     "cb_remittance_share": 0.0012149391894679129,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 541.273791041,
     "budget_revenue_sum": 1984275.535356521,
     "cb_remittance_share": 0.0002727815675778856,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3030.1522673095,
     "budget_revenue_sum": 1472230.430631008,
     "cb_remittance_share": 0.002058205158828809,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2666399.768393919,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 61467.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 336386.826741858,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1177.329284799,
     "budget_revenue_sum": 268409.037347691,
     "cb_remittance_share": 0.004386325052363697,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 632.6507992212,
     "budget_revenue_sum": 2021432.921341138,
     "cb_remittance_share": 0.0003129714533398725,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 61.75457471,
     "budget_revenue_sum": 1030957.282005749,
     "cb_remittance_share": 5.990022650585016e-05,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 245.079906948,
     "budget_revenue_sum": 701912.827500408,
     "cb_remittance_share": 0.00034916003433183804,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2269.267834742,
     "budget_revenue_sum": 845653.492015741,
     "cb_remittance_share": 0.0026834487838900333,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 325641.312897948,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 663971.773352719,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3264.5365479034,
     "budget_revenue_sum": 826065.993779848,
     "cb_remittance_share": 0.003951907683508178,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 352.2364504589,
     "budget_revenue_sum": 1184077.756855401,
     "cb_remittance_share": 0.0002974774658332805,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1565.0564631729999,
     "budget_revenue_sum": 1655145.383784828,
     "cb_remittance_share": 0.0009455703882605035,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 638514.815729299,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5016.2290849,
     "budget_revenue_sum": 1592544.806552908,
     "cb_remittance_share": 0.003149819750288671,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 548.322854311,
     "budget_revenue_sum": 615527.008266521,
     "cb_remittance_share": 0.0008908185131554424,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3030.1522673095,
     "budget_revenue_sum": 490697.725601008,
     "cb_remittance_share": 0.006175191180269199,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 647955.905473919,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.59% [2.09% to 3.24%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "26 [12 to 45]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "5 [0 to 16]; 98.92% [95.61% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.65% [1.33% to 6.56%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.19% [-1.33% to 4.23%]; 2.39% [-1.54% to 6.71%]; 1.99% [-6.54% to 5.27%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.78% [-8.62% to 0.82%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "14.10% [9.56% to 19.59%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.49% [-1.02% to 6.19%]; -0.10% [-2.69% to 4.02%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.65% [-4.42% to -1.26%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.19% [-0.21% to 1.05%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-1.72% [-5.86% to 1.91%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m586 [492 to 918])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,471,938 [4,312,434 to 10,088,107]",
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
   "value": "4,305,882 [2,203,245 to 7,468,904]",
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
   "value": "15,100 [6,767 to 34,409]",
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
   "value": "114,610 [37,072 to 176,366]",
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
   "value": "61,467 [19,277 to 123,354]",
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
