# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 130614d1d (2026-12-03T04:57Z), label SW3-final-130614d1d-20261203, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.255.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.85% [2.29% to 3.32%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (12/16 in band) | 2.68% [2.11% to 4.53%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.17% [2.38% to 5.45%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 21]; 0 [0 to 1] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 21 [13 to 28] | < 12 in every seed* | FAIL | 18 [12 to 35] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 4]; 99.64% [93.70% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 11]; 99.82% [93.70% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.59% [4.53% to 6.23%]; 1.11% [0.00% to 5.74%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.94% [2.43% to 3.43%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.96% [1.29% to 4.37%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.87% [1.39% to 4.35%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.84% [1.71% to 5.54%]; 1.88% [1.03% to 2.32%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.96% [1.29% to 4.37%]; longest spell 73 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 5.05% [1.00% to 7.32%]; 16.93% [9.00% to 24.03%]; 9.68% [6.86% to 13.38%]; 10.51% [6.70% to 14.26%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.74% [2.54% to 11.15%]; 9.91% [6.41% to 12.21%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 108.95% [39.92% to 186.15%]; 42.01% [-34.31% to 77.56%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.38% [0.66% to 9.82%]; 4.08% [1.45% to 12.76%]; 13.77% [-2.88% to 54.12%]; 31.72% [-8.38% to 315.16%]; 34.15% [-16.71% to 555.49%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.35% [-0.30% to 4.65%]; 1.45% [-1.20% to 10.64%]; 1.13% [-2.83% to 4.45%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.83% [-3.00% to 3.63%]; 2.79% [0.95% to 8.08%]; 1.23% [-5.92% to 6.04%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.48% [-6.86% to 4.87%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | 0.53% [-3.50% to 3.22%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.70% [1.00% to 10.53%]; 5.79% [2.73% to 9.48%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.33% [-5.89% to 5.07%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 59.98% [2.08% to 398.13%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.70% [14.31% to 20.68%] | median ≥ 2.00%* | PASS | 18.04% [11.49% to 22.22%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.04% [1.08% to 4.85%]; -0.03% [-1.23% to 1.17%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 2.41% [0.39% to 7.46%]; -0.40% [-1.39% to 0.52%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 27.04% [15.99% to 29.50%]; 2.00% [-2.05% to 7.24%]; -26.79% [-30.09% to -22.86%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.90% [-5.41% to -0.32%] | median ≤ -0.50%* | PASS | -2.43% [-4.86% to -0.11%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.52% [-2.94% to 5.71%] | median ≥ +0.50%* | PASS | 0.35% [-2.18% to 6.05%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.76% [-7.09% to 0.73%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.42% [-5.59% to 1.53%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.90% [0.56% to 6.45%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -22.39% [-49.81% to -5.88%]; -13.62% [-35.94% to 54.33%]; -42.81% [-62.36% to -18.61%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m642 [508 to 747]) | ≥ baseline 16 - 2* | PASS | 16/16 (m640 [512 to 751]) | PASS |
| AUTO2 | T2 | info | final population | 6,639,468 [1,653,844 to 8,682,322] | ≥ 75.00% of baseline 6,259,108* | PASS | 6,259,108 [3,555,560 to 8,519,137] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.38%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.08%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 36 total; 14/16 runs with failures (16/16 runs observed) | - | info | 36 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,330,546 [1,565,524 to 6,412,635] | ≥ 75.00% of baseline 4,228,903* | PASS | 4,228,903 [2,284,188 to 6,457,949] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 101.75% [93.40% to 113.88%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 0.82%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.21%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 12/16 runs with failures (16/16 runs observed) | - | info | 28 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 12,122 [4,870 to 20,393] | ≥ 75.00% of baseline 12,722* | PASS | 12,722 [7,295 to 19,944] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 113.01% [43.67% to 259.45%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.38% [0.00% to 9.29%] (16/16 runs observed) | - | info | 0.20% [0.00% to 7.08%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 19 total; 13/16 runs with failures (16/16 runs observed) | - | info | 14 total; 10/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 108,063 [56,009 to 421,742] | ≥ 75.00% of baseline 126,544* | PASS | 126,544 [55,397 to 499,915] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 96.92% [87.47% to 146.68%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 6.86%] (16/16 runs observed) | - | info | 0.13% [0.00% to 1.51%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 28 total; 12/16 runs with failures (16/16 runs observed) | - | info | 25 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 51,046 [30,174 to 216,870] | ≥ 75.00% of baseline 55,514* | PASS | 55,514 [23,042 to 254,014] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 87.08% [56.08% to 170.60%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.23% [0.00% to 2.66%] (16/16 runs observed) | - | info | 0.10% [0.00% to 1.48%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 28 total; 12/16 runs with failures (16/16 runs observed) | - | info | 25 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict SHOCK K2 (info) PASS -> FAIL
changed verdict HIGH R2 (info) FAIL -> PASS
time per run (median s): AUTO2 420.4, ZERO_SLACK 346.4, ZERO_HOT 34.6, SHOCK 99.1, HIGH 81.9; total 268.5 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6639468.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5286121.773853193,
     "budget_revenue_sum": 6634782645.245143,
     "cb_remittance_share": 0.0007967287033346185,
     "bank_failures": 7
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 963945.725464933,
     "budget_revenue_sum": 5231187307.642155,
     "cb_remittance_share": 0.00018426901366286783,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5115269.19442653,
     "budget_revenue_sum": 17269228411.137844,
     "cb_remittance_share": 0.0002962071652910341,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1341550.293763726,
     "budget_revenue_sum": 5389769681.189767,
     "cb_remittance_share": 0.00024890679437485443,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2081618.008279365,
     "budget_revenue_sum": 10728027212.701895,
     "cb_remittance_share": 0.0001940354891917823,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1075627.2011791286,
     "budget_revenue_sum": 24088937801.67625,
     "cb_remittance_share": 4.4652330046046285e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2724858.66498577,
     "budget_revenue_sum": 8370084945.028378,
     "cb_remittance_share": 0.00032554731318518675,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6862322.671156473,
     "budget_revenue_sum": 7663882327.472811,
     "cb_remittance_share": 0.000895410756315637,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2093931.51625703,
     "budget_revenue_sum": 6418821686.663357,
     "cb_remittance_share": 0.00032621743031243186,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 13544129.422017913,
     "budget_revenue_sum": 5207226271.499992,
     "cb_remittance_share": 0.002601025712315819,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1539238.504062491,
     "budget_revenue_sum": 12772577687.573689,
     "cb_remittance_share": 0.00012051118746061733,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2995966.1518869,
     "budget_revenue_sum": 4237181405.0484962,
     "cb_remittance_share": 0.0007070658217081008,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3376851.764472723,
     "budget_revenue_sum": 886815886.2323875,
     "cb_remittance_share": 0.003807838602011499,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1614.0864225113,
     "budget_revenue_sum": 13422193816.346914,
     "cb_remittance_share": 1.2025503763367664e-07,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 268197.558119687,
     "budget_revenue_sum": 13898015866.321232,
     "cb_remittance_share": 1.9297542951408227e-05,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3328764.392937921,
     "budget_revenue_sum": 7581012757.991775,
     "cb_remittance_share": 0.00043909230853473956,
     "bank_failures": 4
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4330546.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5286121.773853193,
     "budget_revenue_sum": 2871904129.425143,
     "cb_remittance_share": 0.0018406330906705073,
     "bank_failures": 5
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 904436.291453933,
     "budget_revenue_sum": 1701879269.3921547,
     "cb_remittance_share": 0.0005314338729661844,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5115269.19442653,
     "budget_revenue_sum": 4987853360.767845,
     "cb_remittance_share": 0.0010255452244568534,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1332286.271792826,
     "budget_revenue_sum": 1831324089.8097665,
     "cb_remittance_share": 0.0007274989059589233,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3292693.354102063,
     "budget_revenue_sum": 4468837682.421895,
     "cb_remittance_share": 0.0007368120276674676,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1075627.2011791286,
     "budget_revenue_sum": 8318567505.196252,
     "cb_remittance_share": 0.0001293043784891125,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2866399.663958286,
     "budget_revenue_sum": 2983926588.148378,
     "cb_remittance_share": 0.0009606133325608989,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6862322.671156473,
     "budget_revenue_sum": 2349708991.9228106,
     "cb_remittance_share": 0.0029204989616781894,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2093931.51625703,
     "budget_revenue_sum": 2185212563.593357,
     "cb_remittance_share": 0.0009582278406883105,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 13544129.422017913,
     "budget_revenue_sum": 2381926459.779993,
     "cb_remittance_share": 0.005686208054999699,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1539238.504062491,
     "budget_revenue_sum": 4315603083.763688,
     "cb_remittance_share": 0.0003566682278667998,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2995966.1518869,
     "budget_revenue_sum": 1565028475.548496,
     "cb_remittance_share": 0.0019143205370987916,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3376851.764472723,
     "budget_revenue_sum": 412418911.40238756,
     "cb_remittance_share": 0.008187916875562496,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1614.0864225113,
     "budget_revenue_sum": 3807980957.066914,
     "cb_remittance_share": 4.2386935247558203e-07,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2277.847257082,
     "budget_revenue_sum": 3986294643.081232,
     "cb_remittance_share": 5.714196919777418e-07,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3328764.392937921,
     "budget_revenue_sum": 2484735996.071774,
     "cb_remittance_share": 0.0013396853421049591,
     "bank_failures": 4
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 12122.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 437.761087598,
     "budget_revenue_sum": 194029.366546179,
     "cb_remittance_share": 0.0022561589278487534,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 404.79895454260003,
     "budget_revenue_sum": 76243.944790322,
     "cb_remittance_share": 0.005309260370195103,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2820.56263586,
     "budget_revenue_sum": 274824.893810703,
     "cb_remittance_share": 0.010263126446626697,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 17.8599082459,
     "budget_revenue_sum": 160858.449013044,
     "cb_remittance_share": 0.0001110287234241065,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 195542.625660849,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2290.37347098,
     "budget_revenue_sum": 119789.763210872,
     "cb_remittance_share": 0.019119943220424766,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2193.893720379,
     "budget_revenue_sum": 324492.337954783,
     "cb_remittance_share": 0.006761003154055097,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 73.933925176,
     "budget_revenue_sum": 115555.206632644,
     "cb_remittance_share": 0.0006398147459598233,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1468.66541833,
     "budget_revenue_sum": 100771.438502689,
     "cb_remittance_share": 0.014574223015490743,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1058.066806712,
     "budget_revenue_sum": 217335.626923932,
     "cb_remittance_share": 0.004868354175002914,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1236.929067576,
     "budget_revenue_sum": 226608.683196083,
     "cb_remittance_share": 0.005458436323491159,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 500.51397704,
     "budget_revenue_sum": 182509.365833544,
     "cb_remittance_share": 0.0027424016008936723,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 204.3817583652,
     "budget_revenue_sum": 126835.205355549,
     "cb_remittance_share": 0.0016113961245402624,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 222.44555005,
     "budget_revenue_sum": 114883.874205922,
     "cb_remittance_share": 0.001936264350306298,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 174.1271582739,
     "budget_revenue_sum": 127366.526100383,
     "cb_remittance_share": 0.0013671343924122022,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 10716.68928517,
     "budget_revenue_sum": 115348.409350144,
     "cb_remittance_share": 0.09290712672629171,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 108063.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3687.1587958832,
     "budget_revenue_sum": 3271338.139472679,
     "cb_remittance_share": 0.0011271102645712893,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 275446.634300823,
     "budget_revenue_sum": 4015183.841787622,
     "cb_remittance_share": 0.06860125094002915,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7787.55124243,
     "budget_revenue_sum": 3003009.731975303,
     "cb_remittance_share": 0.0025932487529128144,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 13608.963103851,
     "budget_revenue_sum": 2486317.982966444,
     "cb_remittance_share": 0.005473540873325481,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 61777.395579301,
     "budget_revenue_sum": 11154957.272785049,
     "cb_remittance_share": 0.005538111358796545,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 914.3006178285,
     "budget_revenue_sum": 11161331.430492071,
     "cb_remittance_share": 8.191680567165014e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 173.22491008,
     "budget_revenue_sum": 3603021.968297783,
     "cb_remittance_share": 4.807767246610451e-05,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3217.88673357383,
     "budget_revenue_sum": 3840871.181010544,
     "cb_remittance_share": 0.0008378012648492927,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1976.09261643,
     "budget_revenue_sum": 2893694.732536889,
     "cb_remittance_share": 0.000682896020167811,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 464744.0277585134,
     "budget_revenue_sum": 22527503.704582833,
     "cb_remittance_share": 0.02063007219321727,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 599.082716091,
     "budget_revenue_sum": 1723072.514627783,
     "cb_remittance_share": 0.00034768282298346185,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1202540.757316044,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4073.3517701231,
     "budget_revenue_sum": 2057027.329898549,
     "cb_remittance_share": 0.0019802127618421066,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1087.0980951113,
     "budget_revenue_sum": 6388596.880514222,
     "cb_remittance_share": 0.0001701622618304567,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 61.349619687,
     "budget_revenue_sum": 2981175.110582183,
     "cb_remittance_share": 2.0579005731407455e-05,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3176.84906792099,
     "budget_revenue_sum": 1375887.217114244,
     "cb_remittance_share": 0.0023089458412034994,
     "bank_failures": 4
    }
   }
  },
  "HIGH": {
   "final_pop_median": 51045.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3687.1587958832,
     "budget_revenue_sum": 1090188.232392679,
     "cb_remittance_share": 0.003382130430623754,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 15204.209835523,
     "budget_revenue_sum": 571160.009667622,
     "cb_remittance_share": 0.026619878104510258,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3153.56632043,
     "budget_revenue_sum": 999000.070935303,
     "cb_remittance_share": 0.0031567228193262365,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 10245.889720221,
     "budget_revenue_sum": 950066.280986444,
     "cb_remittance_share": 0.01078439465253182,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 59102.643668201,
     "budget_revenue_sum": 3949690.971085049,
     "cb_remittance_share": 0.014963865300065354,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 914.3006178285,
     "budget_revenue_sum": 2302548.639752072,
     "cb_remittance_share": 0.00039708199950423104,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 173.22491008,
     "budget_revenue_sum": 1003394.497237783,
     "cb_remittance_share": 0.00017263888785205226,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3217.88673357383,
     "budget_revenue_sum": 1022332.465730544,
     "cb_remittance_share": 0.0031475932159450446,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1976.09261643,
     "budget_revenue_sum": 1333709.3318168889,
     "cb_remittance_share": 0.0014816516382456465,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3408.9783135134,
     "budget_revenue_sum": 4605444.310182832,
     "cb_remittance_share": 0.0007402061742394767,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 599.082716091,
     "budget_revenue_sum": 477062.742266783,
     "cb_remittance_share": 0.0012557734298101631,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 456067.645596044,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4073.3517701231,
     "budget_revenue_sum": 729974.133738549,
     "cb_remittance_share": 0.005580131653790943,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1087.0980951113,
     "budget_revenue_sum": 1920453.245674222,
     "cb_remittance_share": 0.0005660632965472938,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 61.349619687,
     "budget_revenue_sum": 887494.634352183,
     "cb_remittance_share": 6.91267499682198e-05,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3176.84906792099,
     "budget_revenue_sum": 463857.411914244,
     "cb_remittance_share": 0.006848762111638549,
     "bank_failures": 4
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.85% [2.29% to 3.32%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "21 [13 to 28]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 4]; 99.64% [93.70% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.96% [1.29% to 4.37%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.35% [-0.30% to 4.65%]; 1.45% [-1.20% to 10.64%]; 1.13% [-2.83% to 4.45%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.48% [-6.86% to 4.87%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.70% [14.31% to 20.68%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.04% [1.08% to 4.85%]; -0.03% [-1.23% to 1.17%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.90% [-5.41% to -0.32%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.52% [-2.94% to 5.71%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.76% [-7.09% to 0.73%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m642 [508 to 747])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,639,468 [1,653,844 to 8,682,322]",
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
   "value": "4,330,546 [1,565,524 to 6,412,635]",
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
   "value": "12,122 [4,870 to 20,393]",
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
   "value": "108,063 [56,009 to 421,742]",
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
   "value": "51,046 [30,174 to 216,870]",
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
