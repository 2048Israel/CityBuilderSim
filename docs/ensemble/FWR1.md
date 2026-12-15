# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 0ff2ec466 (2026-12-15T10:30Z), label FWR1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.325.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.59% [2.10% to 2.82%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (16/16 in band) | 2.58% [2.08% to 3.02%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.73% [1.82% to 4.65%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 5 [0 to 20]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [13 to 46] | < 12 in every seed* | FAIL | 24 [15 to 46] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 13]; 99.48% [95.04% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 13]; 100.00% [92.43% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.38% [4.86% to 5.82%]; 1.25% [0.00% to 5.05%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.69% [2.20% to 2.92%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.72% [1.26% to 5.29%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.98% [0.39% to 5.45%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.58% [1.26% to 6.64%]; 2.01% [0.77% to 2.61%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.72% [1.26% to 5.29%]; longest spell 102 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.15% [-0.54% to 8.60%]; 18.18% [8.37% to 24.46%]; 10.32% [6.20% to 14.24%]; 11.12% [5.32% to 15.00%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.57% [7.00% to 12.97%]; 10.67% [4.21% to 13.00%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 100.45% [29.12% to 245.41%]; 43.91% [23.50% to 124.62%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.04% [0.72% to 8.12%]; 1.41% [-0.02% to 5.63%]; 0.98% [-1.19% to 98.01%]; 12.99% [-21.77% to 124.91%]; 5.99% [-11.07% to 100.54%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.10% [-0.12% to 7.14%]; 0.42% [-2.58% to 5.47%]; -0.35% [-6.49% to 3.92%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.10% [-0.12% to 7.14%]; 0.44% [-2.58% to 5.47%]; -0.35% [-6.49% to 4.42%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.26% [-5.41% to 3.20%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.63% [-5.53% to 3.20%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.60% [0.66% to 10.55%]; 6.06% [3.40% to 11.54%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.59% [-12.16% to 0.41%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 35.36% [-11.58% to 207.69%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 19.44% [15.79% to 22.20%] | median ≥ 2.00%* | PASS | 18.37% [15.79% to 22.45%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.73% [-1.73% to 3.77%]; -0.06% [-2.52% to 1.99%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.51% [0.32% to 3.77%]; -0.16% [-2.09% to 1.99%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 21.08% [4.32% to 48.14%]; 1.53% [0.69% to 10.75%]; -26.08% [-30.27% to -9.61%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.21% [-5.57% to -0.45%] | median ≤ -0.50%* | PASS | -3.29% [-5.03% to -1.65%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.94% [-0.22% to 5.73%] | median ≥ +0.50%* | PASS | 0.99% [-0.17% to 6.66%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.88% [-5.70% to 2.00%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.86% [-4.52% to -1.61%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.83% [0.49% to 2.39%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -19.23% [-40.94% to -11.23%]; -25.27% [-43.61% to 76.69%]; -40.14% [-54.54% to -16.17%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m738 [668 to 1,050]) | ≥ baseline 16 - 2* | PASS | 16/16 (m758 [676 to 1,050]) | PASS |
| AUTO2 | T2 | info | final population | 6,278,913 [4,767,497 to 8,153,694] | ≥ 75.00% of baseline 6,397,245* | PASS | 6,397,245 [4,634,004 to 10,141,073] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.49%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.18%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 15/16 runs with failures (16/16 runs observed) | - | info | 43 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,816,620 [1,326,494 to 6,172,076] | ≥ 75.00% of baseline 3,554,898* | PASS | 3,554,898 [1,832,688 to 9,116,229] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 101.49% [71.84% to 118.81%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 1.05%] (16/16 runs observed) | - | info | 0.07% [0.00% to 0.30%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 32 total; 15/16 runs with failures (16/16 runs observed) | - | info | 37 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 4,784 [3,644 to 7,829] | ≥ 75.00% of baseline 4,784* | PASS | 4,784 [3,594 to 7,829] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 101.22% [56.85% to 162.10%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 1.66%] (16/16 runs observed) | - | info | 0.00% [0.00% to 1.66%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 13/16 runs with failures (16/16 runs observed) | - | info | 19 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 62,622 [17,176 to 136,626] | ≥ 75.00% of baseline 59,608* | PASS | 59,608 [17,176 to 130,850] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 100.31% [67.70% to 153.65%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 0.89%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.69%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 14/16 runs with failures (16/16 runs observed) | - | info | 32 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 28,742 [6,445 to 44,359] | ≥ 75.00% of baseline 27,553* | PASS | 27,553 [6,445 to 39,372] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 76.77% [63.91% to 89.61%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.68%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.68%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 14/16 runs with failures (16/16 runs observed) | - | info | 31 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdicts none
time per run (median s): AUTO2 321.1, ZERO_SLACK 256.4, ZERO_HOT 39.2, SHOCK 97.2, HIGH 77.0; total 212.7 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6278913.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3977860.807979183,
     "budget_revenue_sum": 4275297994.7334275,
     "cb_remittance_share": 0.0009304288994309529,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 321705.146988208,
     "budget_revenue_sum": 7954548836.987224,
     "cb_remittance_share": 4.0442915567044715e-05,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 191508.0263705281,
     "budget_revenue_sum": 9994291939.371923,
     "cb_remittance_share": 1.9161740274575484e-05,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 90656.86992763,
     "budget_revenue_sum": 4162244479.857423,
     "cb_remittance_share": 2.178076524969899e-05,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 88938.65627209,
     "budget_revenue_sum": 3590004642.026969,
     "cb_remittance_share": 2.4773966927762503e-05,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4279696.3896830445,
     "budget_revenue_sum": 5431864994.42541,
     "cb_remittance_share": 0.0007878871058237257,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 17591.5366768,
     "budget_revenue_sum": 6860285478.0204315,
     "cb_remittance_share": 2.564257235819306e-06,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 695377.8020375092,
     "budget_revenue_sum": 5313452994.265126,
     "cb_remittance_share": 0.00013087116848272467,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9504302.831705123,
     "budget_revenue_sum": 5484504154.900109,
     "cb_remittance_share": 0.001732937484095721,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3986172.159154807,
     "budget_revenue_sum": 5846404055.271132,
     "cb_remittance_share": 0.0006818160567538716,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 81104.7011277,
     "budget_revenue_sum": 4935345659.824715,
     "cb_remittance_share": 1.643343885473273e-05,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11717038.93384193,
     "budget_revenue_sum": 2412594493.682028,
     "cb_remittance_share": 0.004856613477534613,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2003434.9583103,
     "budget_revenue_sum": 5594877328.658824,
     "cb_remittance_share": 0.00035808380427718037,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 123572.9646957133,
     "budget_revenue_sum": 3925205125.9973826,
     "cb_remittance_share": 3.148191259541214e-05,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1648242.3939877297,
     "budget_revenue_sum": 11353922063.052626,
     "cb_remittance_share": 0.00014516942998502331,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6199321.2758,
     "budget_revenue_sum": 3431971779.3628097,
     "cb_remittance_share": 0.0018063438962633268,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3816619.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 58485.8242329826,
     "budget_revenue_sum": 961407295.5154276,
     "cb_remittance_share": 6.083355566968868e-05,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 321705.146988208,
     "budget_revenue_sum": 2001261138.277224,
     "cb_remittance_share": 0.00016075120874287617,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 191508.0263705281,
     "budget_revenue_sum": 3161174974.0919237,
     "cb_remittance_share": 6.058128004304492e-05,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 90656.86992763,
     "budget_revenue_sum": 1619904551.7374227,
     "cb_remittance_share": 5.5964328163900955e-05,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 88938.65627209,
     "budget_revenue_sum": 1163801810.656969,
     "cb_remittance_share": 7.642079214663182e-05,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4279696.3896830445,
     "budget_revenue_sum": 2231566077.5754104,
     "cb_remittance_share": 0.001917799536697081,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 17591.5366768,
     "budget_revenue_sum": 2255154219.320431,
     "cb_remittance_share": 7.800591430106734e-06,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 695377.8020375092,
     "budget_revenue_sum": 1428583963.875126,
     "cb_remittance_share": 0.0004867601902454877,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6282975.353305223,
     "budget_revenue_sum": 1940458383.1601098,
     "cb_remittance_share": 0.003237882042630134,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3986172.159154807,
     "budget_revenue_sum": 1600835668.0511324,
     "cb_remittance_share": 0.0024900570612645073,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 81104.7011277,
     "budget_revenue_sum": 2260027546.034715,
     "cb_remittance_share": 3.58865984930142e-05,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 11570509.921723431,
     "budget_revenue_sum": 1101445497.203028,
     "cb_remittance_share": 0.010504841093912662,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1862731.9494203,
     "budget_revenue_sum": 2015851498.6288242,
     "cb_remittance_share": 0.0009240422475005349,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 146211.5517587133,
     "budget_revenue_sum": 1912157367.3473828,
     "cb_remittance_share": 7.646418346913754e-05,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1648242.3939877297,
     "budget_revenue_sum": 4367821087.782625,
     "cb_remittance_share": 0.0003773603270056281,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3687031.719254,
     "budget_revenue_sum": 1240234202.9828095,
     "cb_remittance_share": 0.0029728511843864257,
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
     "budget_revenue_sum": 46609.676382318,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 73245.094653639,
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
     "budget_revenue_sum": 57839.119459028,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 227.4919014503,
     "budget_revenue_sum": 46255.747772469,
     "cb_remittance_share": 0.004918132608499329,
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
     "budget_revenue_sum": 80056.344907731,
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
     "budget_revenue_sum": 116138.696351439,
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
   "final_pop_median": 62621.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 781.9866263426,
     "budget_revenue_sum": 429448.769619558,
     "cb_remittance_share": 0.0018209078280404664,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1058.3172366056,
     "budget_revenue_sum": 1748327.176665971,
     "cb_remittance_share": 0.0006053313422855969,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9776.7382374381,
     "budget_revenue_sum": 3317751.683753918,
     "cb_remittance_share": 0.0029467962552206643,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 15917.82851869,
     "budget_revenue_sum": 1793820.395902739,
     "cb_remittance_share": 0.008873702492762306,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 811444.725244178,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1004.7848417441,
     "budget_revenue_sum": 327363.248246571,
     "cb_remittance_share": 0.00306932695446403,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 712686.270164128,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 42.7935023092,
     "budget_revenue_sum": 761207.021885769,
     "cb_remittance_share": 5.621795527212285e-05,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 758.522329293,
     "budget_revenue_sum": 996097.785183728,
     "cb_remittance_share": 0.000761493841845148,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3360.85761019,
     "budget_revenue_sum": 3284207.392392431,
     "cb_remittance_share": 0.0010233390308952847,
     "bank_failures": 3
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
     "budget_revenue_sum": 379461.476322258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 603.2672526543,
     "budget_revenue_sum": 1411136.730452771,
     "cb_remittance_share": 0.0004275044647592288,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 500.3881272507,
     "budget_revenue_sum": 3714706.506924908,
     "cb_remittance_share": 0.00013470461968338087,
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
   "final_pop_median": 28742.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 781.9866263426,
     "budget_revenue_sum": 260630.788678558,
     "cb_remittance_share": 0.0030003616622096105,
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
     "cb_remitted_sum": 35.3290174581,
     "budget_revenue_sum": 854165.689563918,
     "cb_remittance_share": 4.1360848240271416e-05,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 551622.860727739,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 309508.934224178,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1004.7848417441,
     "budget_revenue_sum": 181960.763244571,
     "cb_remittance_share": 0.0055219862998353245,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 239168.258710128,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 42.7935023092,
     "budget_revenue_sum": 262540.757210769,
     "cb_remittance_share": 0.0001629975580318951,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 386.777233923,
     "budget_revenue_sum": 273127.759815728,
     "cb_remittance_share": 0.0014161037097948164,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 36.51627626,
     "budget_revenue_sum": 646247.769441431,
     "cb_remittance_share": 5.65050712539588e-05,
     "bank_failures": 3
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
     "budget_revenue_sum": 182348.743099258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 603.2672526543,
     "budget_revenue_sum": 496555.980362771,
     "cb_remittance_share": 0.0012149028035339912,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 500.3881272507,
     "budget_revenue_sum": 790661.601564908,
     "cb_remittance_share": 0.0006328726806263419,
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
   "value": "2.59% [2.10% to 2.82%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [13 to 46]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 13]; 99.48% [95.04% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.72% [1.26% to 5.29%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.10% [-0.12% to 7.14%]; 0.42% [-2.58% to 5.47%]; -0.35% [-6.49% to 3.92%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.26% [-5.41% to 3.20%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "19.44% [15.79% to 22.20%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.73% [-1.73% to 3.77%]; -0.06% [-2.52% to 1.99%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.21% [-5.57% to -0.45%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.94% [-0.22% to 5.73%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.88% [-5.70% to 2.00%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m738 [668 to 1,050])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,278,913 [4,767,497 to 8,153,694]",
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
   "value": "3,816,620 [1,326,494 to 6,172,076]",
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
   "value": "4,784 [3,644 to 7,829]",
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
   "value": "62,622 [17,176 to 136,626]",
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
   "value": "28,742 [6,445 to 44,359]",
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
