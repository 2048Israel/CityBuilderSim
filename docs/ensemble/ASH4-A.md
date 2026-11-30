# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 41cd9e220 (2026-11-30T03:23Z), label ASH4-A-3, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.227.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.63% [2.26% to 3.41%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (13/16 in band) | 2.83% [2.39% to 3.35%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.33% [1.56% to 5.98%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 27]; 0 [0 to 5] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 17 [12 to 38] | < 12 in every seed* | FAIL | 22 [7 to 35] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 6]; 99.87% [96.38% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 11]; 98.41% [93.91% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.29% [4.74% to 6.42%]; 0.44% [0.00% to 7.41%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.73% [2.36% to 3.54%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.59% [0.41% to 4.75%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 3.02% [1.87% to 5.71%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.42% [0.41% to 5.63%]; 1.76% [1.01% to 2.56%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.59% [0.41% to 4.75%]; longest spell 82 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.51% [-1.00% to 7.63%]; 16.61% [4.27% to 24.58%]; 9.46% [3.08% to 13.39%]; 9.09% [2.53% to 15.19%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.52% [7.07% to 12.09%]; 10.77% [5.83% to 12.05%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 94.48% [8.80% to 190.22%]; 39.32% [5.01% to 155.33%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.80% [0.45% to 10.53%]; 4.90% [0.62% to 10.25%]; 15.77% [-10.06% to 54.39%]; 52.78% [3.01% to 115.04%]; 29.09% [-14.18% to 135.50%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.51% [-1.10% to 4.54%]; 2.06% [-1.22% to 5.50%]; 0.09% [-6.20% to 7.31%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.86% [-1.10% to 4.26%]; 2.56% [0.91% to 6.48%]; -0.23% [-5.18% to 7.31%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.89% [-6.53% to 3.40%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (13/16 below) | -1.63% [-6.32% to 3.32%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.75% [0.51% to 8.72%]; 5.37% [0.33% to 7.84%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.19% [-10.19% to 3.33%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 70.93% [5.58% to 138.08%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 16.78% [13.77% to 22.53%] | median ≥ 2.00%* | PASS | 17.17% [10.96% to 20.77%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.50% [-1.19% to 6.14%]; -0.00% [-1.20% to 0.87%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.92% [1.25% to 4.29%]; 0.05% [-1.73% to 0.91%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.11% [11.22% to 28.63%]; 1.52% [0.39% to 7.45%]; -26.47% [-30.68% to -17.41%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.21% [-6.92% to 0.20%] | median ≤ -0.50%* | PASS | -2.84% [-4.17% to -0.27%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.63% [-0.22% to 7.38%] | median ≥ +0.50%* | PASS | 0.35% [-0.59% to 1.25%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -1.72% [-7.01% to 3.03%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.77% [-4.80% to -0.91%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.20% [0.73% to 3.19%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -23.26% [-48.24% to -2.12%]; 0.29% [-45.76% to 106.98%]; -36.06% [-65.65% to -14.13%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m590 [464 to 890]) | ≥ baseline 16 - 2* | PASS | 16/16 (m586 [511 to 877]) | PASS |
| AUTO2 | T2 | info | final population | 7,072,951 [2,523,111 to 8,927,727] | ≥ 75.00% of baseline 7,837,372* | PASS | 7,837,372 [5,221,175 to 8,628,172] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 1.05%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.39%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 61 total; 15/16 runs with failures (16/16 runs observed) | - | info | 47 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,007,674 [2,178,146 to 6,425,047] | ≥ 75.00% of baseline 5,227,002* | PASS | 5,227,002 [3,352,781 to 7,604,757] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.57% [80.38% to 125.17%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 0.65%] (16/16 runs observed) | - | info | 0.06% [0.00% to 1.07%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 38 total; 14/16 runs with failures (16/16 runs observed) | - | info | 26 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 16,434 [10,875 to 21,603] | ≥ 75.00% of baseline 16,483* | PASS | 16,483 [8,733 to 32,503] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 127.46% [82.44% to 206.98%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 2/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 2 | PASS | 2/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.50% [0.00% to 3.47%] (16/16 runs observed) | - | info | 0.52% [0.00% to 2.12%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 19 total; 9/16 runs with failures (16/16 runs observed) | - | info | 23 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 206,656 [33,787 to 554,349] | ≥ 75.00% of baseline 204,140* | PASS | 204,140 [34,342 to 505,628] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 95.34% [73.91% to 156.84%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 1.04% [0.00% to 3.51%] (16/16 runs observed) | - | info | 0.19% [0.00% to 6.17%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 35 total; 14/16 runs with failures (16/16 runs observed) | - | info | 25 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 78,280 [18,182 to 208,251] | ≥ 75.00% of baseline 86,758* | PASS | 86,758 [19,842 to 220,566] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 79.40% [48.60% to 112.07%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.22% [0.00% to 2.52%] (16/16 runs observed) | - | info | 0.09% [0.00% to 1.80%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 14/16 runs with failures (16/16 runs observed) | - | info | 25 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 25/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict HIGH R2 (info) FAIL -> PASS
changed verdict AUTO2 F1 (hard) FAIL -> PASS
changed verdict ZERO_SLACK F1 (hard) FAIL -> PASS
changed verdict ZERO_HOT F1 (hard) FAIL -> PASS
changed verdict SHOCK F1 (hard) FAIL -> PASS
changed verdict HIGH F1 (hard) FAIL -> PASS
time per run (median s): AUTO2 446.8, ZERO_SLACK 411.5, ZERO_HOT 24.9, SHOCK 102.5, HIGH 76.7; total 280.3 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7072951.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12802143.778085569,
     "budget_revenue_sum": 6677661482.4185295,
     "cb_remittance_share": 0.0019171597439900266,
     "bank_failures": 5
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1069070.348009394,
     "budget_revenue_sum": 16596546865.336813,
     "cb_remittance_share": 6.441522785937063e-05,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2081834.379565222,
     "budget_revenue_sum": 8284502540.059709,
     "cb_remittance_share": 0.00025129262372707505,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3914530.761879068,
     "budget_revenue_sum": 6826050806.634686,
     "cb_remittance_share": 0.0005734693269605141,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 34165.1240757715,
     "budget_revenue_sum": 6774872649.597947,
     "cb_remittance_share": 5.0429175340733555e-06,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3497609.5652570417,
     "budget_revenue_sum": 10733874407.150558,
     "cb_remittance_share": 0.00032584781902488517,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 17868490.349012095,
     "budget_revenue_sum": 6184777321.980403,
     "cb_remittance_share": 0.002889108114775343,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2602504.999377225,
     "budget_revenue_sum": 6161654582.679521,
     "cb_remittance_share": 0.00042237112847787596,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 145981.72088089,
     "budget_revenue_sum": 20171273274.33632,
     "cb_remittance_share": 7.2371098688460524e-06,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 15973617.627170326,
     "budget_revenue_sum": 13361499253.71162,
     "cb_remittance_share": 0.0011954959038547339,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4663313.521353731,
     "budget_revenue_sum": 9977149942.16111,
     "cb_remittance_share": 0.00046739936238180156,
     "bank_failures": 12
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2267649.65594641,
     "budget_revenue_sum": 8425042044.003537,
     "cb_remittance_share": 0.00026915588600063937,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 19678053.257025998,
     "budget_revenue_sum": 16925882931.809725,
     "cb_remittance_share": 0.0011626012856347937,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 89084.9420329319,
     "budget_revenue_sum": 10733578751.05101,
     "cb_remittance_share": 8.29964954831201e-06,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6611392.6193234,
     "budget_revenue_sum": 27297125432.417583,
     "cb_remittance_share": 0.00024220105650655168,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 31235018.44026985,
     "budget_revenue_sum": 2972198176.6747036,
     "cb_remittance_share": 0.010509063186094677,
     "bank_failures": 6
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5007673.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12802313.257492568,
     "budget_revenue_sum": 2589521696.7685294,
     "cb_remittance_share": 0.004943891095204418,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1069070.348009394,
     "budget_revenue_sum": 5221570848.246813,
     "cb_remittance_share": 0.00020474113615988635,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2081834.379565222,
     "budget_revenue_sum": 3400712583.219709,
     "cb_remittance_share": 0.0006121759274328892,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3914530.761879068,
     "budget_revenue_sum": 2952051184.0046864,
     "cb_remittance_share": 0.0013260375643516802,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 34165.1240757715,
     "budget_revenue_sum": 2769088795.9679475,
     "cb_remittance_share": 1.2338038464320507e-05,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3497609.5652570417,
     "budget_revenue_sum": 4737961051.520558,
     "cb_remittance_share": 0.0007382098601537787,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 17868490.349012095,
     "budget_revenue_sum": 2758619204.5904026,
     "cb_remittance_share": 0.006477331238497338,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2602504.999377225,
     "budget_revenue_sum": 2174308302.54952,
     "cb_remittance_share": 0.0011969346740412186,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 145981.72088089,
     "budget_revenue_sum": 6364973337.746321,
     "cb_remittance_share": 2.293516612476157e-05,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 15973617.627170326,
     "budget_revenue_sum": 6033312687.161619,
     "cb_remittance_share": 0.002647569992710777,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4663313.521353731,
     "budget_revenue_sum": 3387332641.6011095,
     "cb_remittance_share": 0.0013766919327856434,
     "bank_failures": 6
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2267649.65594641,
     "budget_revenue_sum": 3370658540.553537,
     "cb_remittance_share": 0.0006727616068680785,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3521756.62275,
     "budget_revenue_sum": 5645785693.739724,
     "cb_remittance_share": 0.0006237850343230468,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 89084.9420329319,
     "budget_revenue_sum": 4320082106.121011,
     "cb_remittance_share": 2.06211224334625e-05,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6611392.6193234,
     "budget_revenue_sum": 9239622148.887583,
     "cb_remittance_share": 0.0007155479426308994,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3979289.00905474,
     "budget_revenue_sum": 1132929800.0388033,
     "cb_remittance_share": 0.003512387977541457,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 16434.0,
   "runs_with_findings": 2,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1123.4214469397,
     "budget_revenue_sum": 129691.426204608,
     "cb_remittance_share": 0.008662264575356982,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4485.0367054318,
     "budget_revenue_sum": 129114.879254991,
     "cb_remittance_share": 0.034736792005003785,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2125.369879403,
     "budget_revenue_sum": 519384.784403999,
     "cb_remittance_share": 0.004092091149419963,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2637.828119447,
     "budget_revenue_sum": 184249.57885976,
     "cb_remittance_share": 0.014316603249632178,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3077.77263235,
     "budget_revenue_sum": 149015.686926438,
     "cb_remittance_share": 0.020654017679825554,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 864.5956826111,
     "budget_revenue_sum": 146418.903878641,
     "cb_remittance_share": 0.005904945739299608,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 139.6580111195,
     "budget_revenue_sum": 254025.114831709,
     "cb_remittance_share": 0.0005497803286577513,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3201.149515326,
     "budget_revenue_sum": 167005.43752417,
     "cb_remittance_share": 0.019167935863541635,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 148279.630293258,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 66.213488803,
     "budget_revenue_sum": 233858.498128201,
     "cb_remittance_share": 0.00028313484150873936,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 123804.981952749,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 350482.56892614,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 117851.155043578,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 8.339217533,
     "budget_revenue_sum": 149621.959135551,
     "cb_remittance_share": 5.5735251571228456e-05,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 14904.631626108,
     "budget_revenue_sum": 573979.788448679,
     "cb_remittance_share": 0.025967171538202445,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 922.8956638797,
     "budget_revenue_sum": 143640.66003189,
     "cb_remittance_share": 0.0064250307933339055,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 206656.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 573.42113256824,
     "budget_revenue_sum": 4128021.286009508,
     "cb_remittance_share": 0.0001389094417976117,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 95886.79588087,
     "budget_revenue_sum": 15029704.26191269,
     "cb_remittance_share": 0.006379819204018549,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 109807.702535756,
     "budget_revenue_sum": 9292736.105088798,
     "cb_remittance_share": 0.011816509292201268,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 227875.109287918,
     "budget_revenue_sum": 7513076.21646626,
     "cb_remittance_share": 0.030330466871677494,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 210935.6185796315,
     "budget_revenue_sum": 9725313.893487537,
     "cb_remittance_share": 0.021689337834214534,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 101860.4377786516,
     "budget_revenue_sum": 13167971.077268641,
     "cb_remittance_share": 0.007735469434200788,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 285.597007431,
     "budget_revenue_sum": 4907511.507018509,
     "cb_remittance_share": 5.8195891547590177e-05,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 226552.799796365,
     "budget_revenue_sum": 7542370.69592217,
     "cb_remittance_share": 0.030037346204536484,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 73624.57786797,
     "budget_revenue_sum": 8202671.716070608,
     "cb_remittance_share": 0.008975682608841375,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1394065.495723026,
     "budget_revenue_sum": 42431396.8274196,
     "cb_remittance_share": 0.03285457467716846,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6868.8014980305,
     "budget_revenue_sum": 1624547.254048449,
     "cb_remittance_share": 0.004228132780325793,
     "bank_failures": 6
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 256910.9041778,
     "budget_revenue_sum": 15082725.69489704,
     "cb_remittance_share": 0.01703345332765158,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2356341.592013978,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 437024.5549132319,
     "budget_revenue_sum": 14474265.48808035,
     "cb_remittance_share": 0.03019321120461169,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2373542.4742566,
     "budget_revenue_sum": 67615418.91268317,
     "cb_remittance_share": 0.03510356827518486,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 794.3655046,
     "budget_revenue_sum": 709206.70879839,
     "cb_remittance_share": 0.0011200761283630476,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 78279.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 573.42113256824,
     "budget_revenue_sum": 738161.194109508,
     "cb_remittance_share": 0.0007768237305674072,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7885.66950147,
     "budget_revenue_sum": 3092035.334142691,
     "cb_remittance_share": 0.002550316749098991,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 49138.250618412,
     "budget_revenue_sum": 1950229.966048799,
     "cb_remittance_share": 0.02519613146851957,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5291.386656318,
     "budget_revenue_sum": 1412306.07046626,
     "cb_remittance_share": 0.0037466288412759544,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 17068.7062280715,
     "budget_revenue_sum": 2232343.160117538,
     "cb_remittance_share": 0.007646094262305439,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 50593.1415944516,
     "budget_revenue_sum": 4198619.339908641,
     "cb_remittance_share": 0.012049947256126455,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 285.597007431,
     "budget_revenue_sum": 891827.932196509,
     "cb_remittance_share": 0.00032023779152957774,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2131.154413275,
     "budget_revenue_sum": 1619061.34241017,
     "cb_remittance_share": 0.001316290098127176,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 83.05395297,
     "budget_revenue_sum": 1556424.603930608,
     "cb_remittance_share": 5.3362014941330815e-05,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1178.478884026,
     "budget_revenue_sum": 6468412.115819601,
     "cb_remittance_share": 0.00018218982695054783,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6868.8014980305,
     "budget_revenue_sum": 570866.498808449,
     "cb_remittance_share": 0.012032237856604872,
     "bank_failures": 6
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2612959.53898704,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 901268.833833978,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8422.7855848319,
     "budget_revenue_sum": 2778212.660720351,
     "cb_remittance_share": 0.003031728169667181,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 27863.8757366,
     "budget_revenue_sum": 14957294.73408318,
     "cb_remittance_share": 0.0018628954120364159,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 794.3655046,
     "budget_revenue_sum": 322306.93694539,
     "cb_remittance_share": 0.002464624286800855,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.63% [2.26% to 3.41%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "17 [12 to 38]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 6]; 99.87% [96.38% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.59% [0.41% to 4.75%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.51% [-1.10% to 4.54%]; 2.06% [-1.22% to 5.50%]; 0.09% [-6.20% to 7.31%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.89% [-6.53% to 3.40%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "16.78% [13.77% to 22.53%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.50% [-1.19% to 6.14%]; -0.00% [-1.20% to 0.87%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.21% [-6.92% to 0.20%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.63% [-0.22% to 7.38%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-1.72% [-7.01% to 3.03%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m590 [464 to 890])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,072,951 [2,523,111 to 8,927,727]",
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
   "verdict": "PASS"
  },
  "ZERO_SLACK/T2": {
   "class": "info",
   "value": "5,007,674 [2,178,146 to 6,425,047]",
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
   "verdict": "PASS"
  },
  "ZERO_HOT/T2": {
   "class": "info",
   "value": "16,434 [10,875 to 21,603]",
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
   "value": "206,656 [33,787 to 554,349]",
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
   "verdict": "PASS"
  },
  "HIGH/T2": {
   "class": "info",
   "value": "78,280 [18,182 to 208,251]",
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
