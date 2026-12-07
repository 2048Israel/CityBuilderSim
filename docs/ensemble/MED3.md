# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit dcf3b2829 (2026-12-07T09:10Z), label MED3, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.288.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.68% [2.04% to 3.40%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (14/16 in band) | 2.55% [2.28% to 3.61%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.62% [1.76% to 4.28%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 27]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [12 to 28] | < 12 in every seed* | FAIL | 21 [13 to 32] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 10]; 100.00% [94.84% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 5]; 100.00% [98.79% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.38% [4.74% to 5.95%]; 0.46% [0.00% to 5.46%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.77% [2.14% to 3.48%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.21% [0.82% to 4.52%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.86% [1.80% to 8.01%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.29% [1.22% to 6.27%]; 1.98% [1.06% to 2.91%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.21% [0.82% to 4.52%]; longest spell 87 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.76% [-0.85% to 7.87%]; 15.35% [8.06% to 25.33%]; 9.66% [5.63% to 13.14%]; 10.58% [5.60% to 13.82%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 5.72% [0.18% to 9.71%]; 6.85% [0.58% to 10.27%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 127.28% [27.96% to 226.15%]; 44.38% [3.57% to 288.22%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.23% [0.90% to 7.20%]; 2.20% [-1.84% to 11.24%]; 0.73% [-25.51% to 68.18%]; 15.55% [-16.62% to 157.14%]; 8.11% [-16.44% to 222.70%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.07% [-3.17% to 5.43%]; 1.37% [-1.97% to 7.92%]; -1.01% [-6.00% to 9.64%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.07% [-3.17% to 5.43%]; 1.49% [-2.00% to 7.94%]; -1.01% [-6.00% to 9.64%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | 0.22% [-5.54% to 5.39%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would fail) | 0.28% [-4.03% to 4.58%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.48% [2.57% to 13.39%]; 5.69% [1.08% to 9.94%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.49% [-8.52% to 2.93%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 39.17% [-19.78% to 238.63%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 21.02% [16.85% to 23.10%] | median ≥ 2.00%* | PASS | 20.74% [17.52% to 22.72%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.77% [-0.05% to 3.34%]; -0.23% [-1.53% to 0.84%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.91% [-0.30% to 3.56%]; -0.35% [-1.79% to 1.39%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 21.03% [9.78% to 28.01%]; 1.63% [0.28% to 4.99%]; -26.78% [-29.35% to -21.94%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.90% [-5.26% to -0.95%] | median ≤ -0.50%* | PASS | -4.12% [-5.46% to -1.60%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 1.46% [-4.53% to 8.05%] | median ≥ +0.50%* | PASS | 1.77% [-0.73% to 7.21%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.43% [-5.42% to -0.24%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.57% [-7.41% to 0.19%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.14% [0.56% to 2.71%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -18.62% [-40.28% to -9.19%]; -21.50% [-48.40% to 66.07%]; -48.09% [-60.67% to -21.99%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m758 [627 to 1,256]) | ≥ baseline 16 - 2* | PASS | 16/16 (m738 [626 to 1,430]) | PASS |
| AUTO2 | T2 | info | final population | 4,815,034 [3,439,486 to 9,043,274] | ≥ 75.00% of baseline 5,030,442* | PASS | 5,030,442 [968,331 to 8,177,836] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.28%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.20%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 54 total; 14/16 runs with failures (16/16 runs observed) | - | info | 79 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,004,578 [1,111,552 to 4,511,855] | ≥ 75.00% of baseline 3,125,596* | PASS | 3,125,596 [434,780 to 4,153,579] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.11% [60.38% to 111.52%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 1.25%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.22%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 36 total; 13/16 runs with failures (16/16 runs observed) | - | info | 34 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 6,342 [3,500 to 8,714] | ≥ 75.00% of baseline 6,601* | PASS | 6,601 [3,396 to 8,739] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 120.52% [72.05% to 162.92%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 0.88%] (16/16 runs observed) | - | info | 0.00% [0.00% to 0.83%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 21 total; 12/16 runs with failures (16/16 runs observed) | - | info | 22 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 54,477 [17,266 to 108,037] | ≥ 75.00% of baseline 70,195* | PASS | 70,195 [35,019 to 133,764] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 95.51% [73.28% to 211.73%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.31% [0.00% to 2.76%] (16/16 runs observed) | - | info | 0.15% [0.00% to 1.37%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 13/16 runs with failures (16/16 runs observed) | - | info | 35 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 21,935 [9,343 to 49,015] | ≥ 75.00% of baseline 24,418* | PASS | 24,418 [17,799 to 49,418] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 67.37% [50.08% to 125.29%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.87% [0.00% to 9.59%] (16/16 runs observed) | - | info | 0.60% [0.00% to 10.59%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 13/16 runs with failures (16/16 runs observed) | - | info | 32 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdicts none
time per run (median s): AUTO2 346.0, ZERO_SLACK 291.5, ZERO_HOT 33.0, SHOCK 80.5, HIGH 77.1; total 220.6 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4815033.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7034527.652616764,
     "budget_revenue_sum": 4181309341.70872,
     "cb_remittance_share": 0.0016823743659544828,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8383392.098198822,
     "budget_revenue_sum": 6177674726.273403,
     "cb_remittance_share": 0.0013570465376793943,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2360968.924706024,
     "budget_revenue_sum": 2977531560.755882,
     "cb_remittance_share": 0.0007929282617265236,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 804057.0456063,
     "budget_revenue_sum": 5747998762.004443,
     "cb_remittance_share": 0.00013988469359480326,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 155129.3234288499,
     "budget_revenue_sum": 2160557409.514481,
     "cb_remittance_share": 7.180060235645876e-05,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1380120.7235509362,
     "budget_revenue_sum": 5206700696.380328,
     "cb_remittance_share": 0.0002650662682628155,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 697950.6203874726,
     "budget_revenue_sum": 5864876008.072696,
     "cb_remittance_share": 0.00011900517921040103,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1572.092552025,
     "budget_revenue_sum": 6346845012.708792,
     "cb_remittance_share": 2.4769669794631417e-07,
     "bank_failures": 9
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 276318.5162974641,
     "budget_revenue_sum": 6403361535.99194,
     "cb_remittance_share": 4.315210296097389e-05,
     "bank_failures": 6
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 282179.5322811067,
     "budget_revenue_sum": 9098812139.805965,
     "cb_remittance_share": 3.101278803709033e-05,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 22865209.97741128,
     "budget_revenue_sum": 8052829035.710322,
     "cb_remittance_share": 0.002839400895761646,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 220797.9038072,
     "budget_revenue_sum": 2880250660.4628925,
     "cb_remittance_share": 7.66592667916323e-05,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 118625.72007045,
     "budget_revenue_sum": 5053471194.598422,
     "cb_remittance_share": 2.347410631275532e-05,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1652699.03265339,
     "budget_revenue_sum": 4187549086.5671096,
     "cb_remittance_share": 0.0003946697694732572,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 671923.585310225,
     "budget_revenue_sum": 19025642084.256805,
     "cb_remittance_share": 3.5316736346376626e-05,
     "bank_failures": 6
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1034785.032185269,
     "budget_revenue_sum": 2984743931.467235,
     "cb_remittance_share": 0.000346691393280291,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3004578.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2230319.336993764,
     "budget_revenue_sum": 1481261833.2787204,
     "cb_remittance_share": 0.0015056887897104806,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8467541.554473722,
     "budget_revenue_sum": 677424996.9484036,
     "cb_remittance_share": 0.012499600092434523,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 240405.107231829,
     "budget_revenue_sum": 663485581.6898818,
     "cb_remittance_share": 0.0003623365961013395,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 804057.0456063,
     "budget_revenue_sum": 2327672638.104443,
     "cb_remittance_share": 0.0003454339035669078,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 395907.7067636499,
     "budget_revenue_sum": 786874437.8024813,
     "cb_remittance_share": 0.0005031396214487646,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3653.7777789362,
     "budget_revenue_sum": 2187371424.330328,
     "cb_remittance_share": 1.6703965948786305e-06,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 457733.5653244726,
     "budget_revenue_sum": 1890561825.452696,
     "cb_remittance_share": 0.00024211509994647652,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7578.795032025,
     "budget_revenue_sum": 1883874509.6487913,
     "cb_remittance_share": 4.02298294987701e-06,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 480666.4368444641,
     "budget_revenue_sum": 2511050768.36194,
     "cb_remittance_share": 0.00019142043757164746,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 282179.5322811067,
     "budget_revenue_sum": 2698081564.0959654,
     "cb_remittance_share": 0.00010458524902884297,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 407343.1509812826,
     "budget_revenue_sum": 1660161358.1203227,
     "cb_remittance_share": 0.0002453635901045709,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 494925.254984,
     "budget_revenue_sum": 855373808.8868927,
     "cb_remittance_share": 0.0005786069784250837,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 151086.32171305,
     "budget_revenue_sum": 1653588574.2184217,
     "cb_remittance_share": 9.136875040664928e-05,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1688365.01362077,
     "budget_revenue_sum": 1624908952.2671099,
     "cb_remittance_share": 0.001039052071973094,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 671923.585310225,
     "budget_revenue_sum": 5136866425.156805,
     "cb_remittance_share": 0.0001308041770406195,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 861090.006215269,
     "budget_revenue_sum": 1102243148.8172352,
     "cb_remittance_share": 0.0007812160203846708,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 6342.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 456.356236071,
     "budget_revenue_sum": 57966.111950858,
     "cb_remittance_share": 0.007872810866767908,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 18.94174049,
     "budget_revenue_sum": 43311.913977271,
     "cb_remittance_share": 0.0004373332589259424,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 80835.685478988,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 90611.627826669,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 91774.189464008,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 56893.748587371,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 163049.743934498,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66268.103240399,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 337.012111408,
     "budget_revenue_sum": 73532.453470098,
     "cb_remittance_share": 0.004583175122057448,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 193195.610140331,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 569.082457423,
     "budget_revenue_sum": 64868.180794788,
     "cb_remittance_share": 0.008772906075835633,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 959.91050752,
     "budget_revenue_sum": 183145.162457789,
     "cb_remittance_share": 0.005241255049481521,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 109.92833777,
     "budget_revenue_sum": 68945.645207658,
     "cb_remittance_share": 0.0015944203210936073,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66681.721464681,
     "cb_remittance_share": 0.0,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 90998.893269318,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66009.468044639,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 54477.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2669.12964676428,
     "budget_revenue_sum": 974764.225770358,
     "cb_remittance_share": 0.002738231026743787,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1998.92776106468,
     "budget_revenue_sum": 358534.324934571,
     "cb_remittance_share": 0.005575275844033803,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2150.13527489,
     "budget_revenue_sum": 461064.846006788,
     "cb_remittance_share": 0.004663411868226329,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1152074.674472269,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 32986.1888146547,
     "budget_revenue_sum": 1195568.758260268,
     "cb_remittance_share": 0.027590373691810544,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3653.7777789362,
     "budget_revenue_sum": 800551.598028171,
     "cb_remittance_share": 0.004564075304996924,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2658.8865982726,
     "budget_revenue_sum": 1101243.767623998,
     "cb_remittance_share": 0.0024144396331153032,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1603.307769085,
     "budget_revenue_sum": 1801161.060161299,
     "cb_remittance_share": 0.0008901523603566131,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5765.6428929241,
     "budget_revenue_sum": 2254252.638667998,
     "cb_remittance_share": 0.002557673791315124,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7943.7521328067,
     "budget_revenue_sum": 2754686.820335231,
     "cb_remittance_share": 0.0028837224159804806,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2031.3195065206,
     "budget_revenue_sum": 432599.823087688,
     "cb_remittance_share": 0.004695608731464625,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 367116.513446689,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 86.669469684,
     "budget_revenue_sum": 652099.935513758,
     "cb_remittance_share": 0.00013290826292708852,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4185.50934449,
     "budget_revenue_sum": 1225247.819919781,
     "cb_remittance_share": 0.0034160512481173255,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 48550.571496223,
     "budget_revenue_sum": 2804941.756647748,
     "cb_remittance_share": 0.017308941043484245,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 16468.80491277,
     "budget_revenue_sum": 2071510.659145239,
     "cb_remittance_share": 0.007950142491453783,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 21935.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2669.12964676428,
     "budget_revenue_sum": 400944.446720358,
     "cb_remittance_share": 0.006657105912295841,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 137.37002857628,
     "budget_revenue_sum": 241380.249109571,
     "cb_remittance_share": 0.0005691021907675756,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2150.13527489,
     "budget_revenue_sum": 180852.293939788,
     "cb_remittance_share": 0.011888902418931188,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 328638.893489269,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3322.417244536,
     "budget_revenue_sum": 302394.870156268,
     "cb_remittance_share": 0.010987015893553621,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3653.7777789362,
     "budget_revenue_sum": 372635.018428171,
     "cb_remittance_share": 0.009805245342609958,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2658.8865982726,
     "budget_revenue_sum": 321184.721552998,
     "cb_remittance_share": 0.008278371976774938,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1572.092552025,
     "budget_revenue_sum": 572844.562464299,
     "cb_remittance_share": 0.002744361481345084,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2802.3968525241,
     "budget_revenue_sum": 336574.999671998,
     "cb_remittance_share": 0.00832621809479348,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6.6844628067,
     "budget_revenue_sum": 459943.429465231,
     "cb_remittance_share": 1.4533228172151344e-05,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5221.4631167846,
     "budget_revenue_sum": 142801.273125688,
     "cb_remittance_share": 0.036564541775400534,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 185345.189089689,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1579.12996772,
     "budget_revenue_sum": 175138.435712758,
     "cb_remittance_share": 0.009016467238007699,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4185.50934449,
     "budget_revenue_sum": 447030.179529781,
     "cb_remittance_share": 0.009362923435935857,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 49646.266902122,
     "budget_revenue_sum": 517548.122503718,
     "cb_remittance_share": 0.09592589508768887,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 14264.103796846,
     "budget_revenue_sum": 649647.786025239,
     "cb_remittance_share": 0.02195667268277558,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.68% [2.04% to 3.40%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [12 to 28]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 10]; 100.00% [94.84% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.21% [0.82% to 4.52%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.07% [-3.17% to 5.43%]; 1.37% [-1.97% to 7.92%]; -1.01% [-6.00% to 9.64%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "0.22% [-5.54% to 5.39%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "21.02% [16.85% to 23.10%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.77% [-0.05% to 3.34%]; -0.23% [-1.53% to 0.84%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.90% [-5.26% to -0.95%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "1.46% [-4.53% to 8.05%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.43% [-5.42% to -0.24%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m758 [627 to 1,256])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,815,034 [3,439,486 to 9,043,274]",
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
   "value": "3,004,578 [1,111,552 to 4,511,855]",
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
   "value": "6,342 [3,500 to 8,714]",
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
   "value": "54,477 [17,266 to 108,037]",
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
   "value": "21,935 [9,343 to 49,015]",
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
