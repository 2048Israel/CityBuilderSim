# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 74b19045a (2026-11-29T06:30Z), label ASH2-2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.223.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 3.08% [2.26% to 4.62%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (7/16 in band) | 2.86% [2.29% to 3.47%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.59% [1.93% to 9.22%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 40]; 0 [0 to 5] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 26 [16 to 39] | < 12 in every seed* | FAIL | 12 [5 to 35] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 11]; 99.26% [92.67% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 9]; 98.33% [93.51% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.77% [5.07% to 7.95%]; 0.49% [0.00% to 7.04%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 3.17% [2.36% to 4.75%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.98% [1.80% to 4.99%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.71% [1.17% to 6.09%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.91% [2.13% to 6.52%]; 1.89% [1.33% to 2.71%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.98% [1.80% to 4.99%]; longest spell 89 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.51% [0.18% to 10.12%]; 15.84% [11.25% to 26.97%]; 9.78% [6.99% to 16.18%]; 9.60% [7.36% to 13.78%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.00% [8.54% to 10.81%]; 10.57% [8.82% to 11.74%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 112.99% [53.44% to 230.55%]; 53.66% [12.79% to 113.06%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.41% [1.00% to 9.64%]; 6.08% [0.34% to 10.26%]; 1.75% [-11.34% to 69.03%]; 63.35% [-11.83% to 205.94%]; 25.19% [-9.99% to 354.40%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.18% [-1.24% to 5.59%]; 3.35% [-0.06% to 7.74%]; 0.10% [-2.19% to 5.78%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.62% [-2.79% to 4.32%]; 2.53% [-0.71% to 9.31%]; -0.14% [-4.35% to 9.99%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.19% [-5.64% to 2.60%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.62% [-5.93% to 6.19%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.90% [-0.72% to 9.96%]; 5.25% [2.41% to 10.37%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.57% [-9.07% to 3.29%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 91.59% [-21.72% to 278.19%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.54% [12.38% to 31.65%] | median ≥ 2.00%* | PASS | 17.77% [13.10% to 21.26%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.09% [1.66% to 8.48%]; 0.11% [-0.78% to 5.67%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 2.91% [1.22% to 4.25%]; -0.04% [-1.28% to 1.92%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 23.37% [10.17% to 28.81%]; 1.87% [0.33% to 66.32%]; -26.26% [-30.44% to -14.88%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.13% [-4.78% to 2.23%] | median ≤ -0.50%* | PASS | -2.72% [-6.39% to 1.04%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.68% [-0.09% to 5.47%] | median ≥ +0.50%* | PASS | 0.45% [-0.95% to 5.43%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.42% [-6.82% to 2.90%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.58% [-7.06% to 1.60%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.22% [0.52% to 3.14%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -23.91% [-45.27% to 4.13%]; -10.81% [-34.52% to 140.77%]; -37.70% [-58.15% to -9.40%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m612 [499 to 889]) | ≥ baseline 16 - 2* | PASS | 16/16 (m590 [477 to 642]) | PASS |
| AUTO2 | T2 | info | final population | 6,742,782 [3,052,392 to 10,474,646] | ≥ 75.00% of baseline 7,492,648* | PASS | 7,492,648 [3,736,234 to 10,894,829] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.76%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.69%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 102 total; 16/16 runs with failures (16/16 runs observed) | - | info | 55 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,658,822 [1,909,738 to 6,205,789] | ≥ 75.00% of baseline 5,572,368* | PASS | 5,572,368 [4,132,441 to 8,262,303] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.04% [94.83% to 116.51%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 1.49%] (16/16 runs observed) | - | info | 0.07% [0.01% to 0.62%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 91 total; 16/16 runs with failures (16/16 runs observed) | - | info | 45 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 16,446 [8,169 to 21,634] | ≥ 75.00% of baseline 16,042* | PASS | 16,042 [8,257 to 22,185] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 118.45% [72.44% to 267.47%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.17% [0.00% to 2.22%] (16/16 runs observed) | - | info | 0.24% [0.00% to 1.98%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 12/16 runs with failures (16/16 runs observed) | - | info | 19 total; 10/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 155,536 [41,339 to 653,836] | ≥ 75.00% of baseline 224,030* | FAIL | 224,030 [121,556 to 550,099] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 95.91% [69.79% to 132.17%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.36% [0.02% to 14.05%] (16/16 runs observed) | - | info | 0.70% [0.00% to 6.17%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 79 total; 16/16 runs with failures (16/16 runs observed) | - | info | 43 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 69,888 [20,545 to 247,751] | ≥ 75.00% of baseline 94,412* | FAIL | 94,412 [40,112 to 257,763] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 78.89% [41.22% to 102.21%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.16% [0.03% to 2.89%] (16/16 runs observed) | - | info | 0.09% [0.00% to 1.99%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 66 total; 16/16 runs with failures (16/16 runs observed) | - | info | 44 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 15/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict FAIL (hard criteria passed 5/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict ZERO_HOT H2 (info) PASS -> VACUOUS
changed verdict SHOCK K2 (info) PASS -> FAIL
changed verdict HIGH R2 (info) FAIL -> PASS
changed verdict AUTO2 F1 (hard) PASS -> FAIL
changed verdict ZERO_SLACK F1 (hard) PASS -> FAIL
changed verdict ZERO_HOT F1 (hard) PASS -> FAIL
changed verdict SHOCK T2 (info) PASS -> FAIL
changed verdict SHOCK F1 (hard) PASS -> FAIL
changed verdict HIGH T2 (info) PASS -> FAIL
changed verdict HIGH F1 (hard) PASS -> FAIL
time per run (median s): AUTO2 424.4, ZERO_SLACK 365.6, ZERO_HOT 26.1, SHOCK 91.0, HIGH 68.7; total 261.4 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6742782.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 304104.234027339,
     "budget_revenue_sum": 10465985211.303373,
     "cb_remittance_share": 2.905643643552097e-05,
     "bank_failures": 6
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3557216.3463853174,
     "budget_revenue_sum": 22653171709.118454,
     "cb_remittance_share": 0.00015702950527468306,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 15265791.72679229,
     "budget_revenue_sum": 81560935815.08994,
     "cb_remittance_share": 0.00018717038462385939,
     "bank_failures": 23
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12295880.62981745,
     "budget_revenue_sum": 18409332754.17695,
     "cb_remittance_share": 0.0006679156053077264,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 16068.345991582,
     "budget_revenue_sum": 13127290903.444817,
     "cb_remittance_share": 1.2240412823765033e-06,
     "bank_failures": 8
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1743381.8659747238,
     "budget_revenue_sum": 8747412834.820116,
     "cb_remittance_share": 0.0001993025708167088,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 41161942.51397525,
     "budget_revenue_sum": 5421743141.433077,
     "cb_remittance_share": 0.0075920126498459145,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1811844.8909176511,
     "budget_revenue_sum": 10043241232.970463,
     "cb_remittance_share": 0.00018040439823048705,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 183175.987752668,
     "budget_revenue_sum": 24220611364.318993,
     "cb_remittance_share": 7.562814373154794e-06,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2877177.76035171,
     "budget_revenue_sum": 18887838654.35306,
     "cb_remittance_share": 0.00015232964517560666,
     "bank_failures": 5
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 67037411.582894266,
     "budget_revenue_sum": 181298073107.46988,
     "cb_remittance_share": 0.0003697635084249121,
     "bank_failures": 10
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12447319.190280762,
     "budget_revenue_sum": 6035007721.9128275,
     "cb_remittance_share": 0.0020625191820525988,
     "bank_failures": 8
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12350350.875523511,
     "budget_revenue_sum": 13233390004.688787,
     "cb_remittance_share": 0.0009332718880912296,
     "bank_failures": 9
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2659.9742356957,
     "budget_revenue_sum": 10624703402.088945,
     "cb_remittance_share": 2.50357505054938e-07,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5967585.741134179,
     "budget_revenue_sum": 31076386016.44635,
     "cb_remittance_share": 0.00019202959243639183,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5093419.0777155645,
     "budget_revenue_sum": 13458880567.071587,
     "cb_remittance_share": 0.00037844299548783365,
     "bank_failures": 6
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4658822.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3549529.917260739,
     "budget_revenue_sum": 2542779505.145373,
     "cb_remittance_share": 0.0013959251716785445,
     "bank_failures": 4
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3557216.3463853174,
     "budget_revenue_sum": 7387834803.418456,
     "cb_remittance_share": 0.00048149646561389584,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 15265791.72679229,
     "budget_revenue_sum": 28177789052.58994,
     "cb_remittance_share": 0.0005417668397723046,
     "bank_failures": 23
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12295880.62981745,
     "budget_revenue_sum": 7539915629.216949,
     "cb_remittance_share": 0.0016307716471217898,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 16068.345991582,
     "budget_revenue_sum": 3649401632.374817,
     "cb_remittance_share": 4.40300838609689e-06,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1743381.8659747238,
     "budget_revenue_sum": 3623603927.850116,
     "cb_remittance_share": 0.0004811182184055839,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 35981399.89392164,
     "budget_revenue_sum": 2417760525.353077,
     "cb_remittance_share": 0.01488211901741886,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1811844.8909176511,
     "budget_revenue_sum": 3452383757.210462,
     "cb_remittance_share": 0.0005248098178927907,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 183175.987752668,
     "budget_revenue_sum": 7497276168.478992,
     "cb_remittance_share": 2.4432338310118536e-05,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2877177.76035171,
     "budget_revenue_sum": 4701531709.90306,
     "cb_remittance_share": 0.0006119660438089514,
     "bank_failures": 5
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 67037411.582894266,
     "budget_revenue_sum": 36189611229.06989,
     "cb_remittance_share": 0.0018523938032538293,
     "bank_failures": 10
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12012652.05230176,
     "budget_revenue_sum": 2481809870.4228277,
     "cb_remittance_share": 0.004840278941374005,
     "bank_failures": 8
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12355660.153201826,
     "budget_revenue_sum": 4560995710.598787,
     "cb_remittance_share": 0.0027089830679932216,
     "bank_failures": 9
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 10104.534112695701,
     "budget_revenue_sum": 4447899609.398946,
     "cb_remittance_share": 2.2717540862081525e-06,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5967585.741134179,
     "budget_revenue_sum": 10414373860.556349,
     "cb_remittance_share": 0.0005730143569875053,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5093419.0777155645,
     "budget_revenue_sum": 4378350894.961587,
     "cb_remittance_share": 0.0011633190669064113,
     "bank_failures": 6
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 16445.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 95675.480249208,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3037.749975127,
     "budget_revenue_sum": 136924.754540491,
     "cb_remittance_share": 0.022185542602003974,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3288.59824083392,
     "budget_revenue_sum": 656935.228487709,
     "cb_remittance_share": 0.005005970296956679,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 291.2375428087,
     "budget_revenue_sum": 243577.76611306,
     "cb_remittance_share": 0.001195665546392761,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 417576.569173438,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1494.010908561,
     "budget_revenue_sum": 130863.696563341,
     "cb_remittance_share": 0.011416542156425062,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 83.134878548,
     "budget_revenue_sum": 262847.071878609,
     "cb_remittance_share": 0.0003162861125057322,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 462.4554690657,
     "budget_revenue_sum": 218003.12346827,
     "cb_remittance_share": 0.002121324968690229,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 184114.795384608,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 67.50541895306,
     "budget_revenue_sum": 205555.879764301,
     "cb_remittance_share": 0.0003284042228831622,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 159675.273242819,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 314967.17888914,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1226.5646602407,
     "budget_revenue_sum": 230284.922771878,
     "cb_remittance_share": 0.005326291645483644,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3432.76748296,
     "budget_revenue_sum": 167637.880928751,
     "cb_remittance_share": 0.020477277951389674,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 7953.7764323559995,
     "budget_revenue_sum": 462383.607762579,
     "cb_remittance_share": 0.017201683404918715,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 311.78361348,
     "budget_revenue_sum": 79373.09679099,
     "cb_remittance_share": 0.003928076717240947,
     "bank_failures": 3
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 155536.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 193708.607222021,
     "budget_revenue_sum": 1378850.983979708,
     "cb_remittance_share": 0.1404855270603134,
     "bank_failures": 12
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 886.5519458173,
     "budget_revenue_sum": 2484697.547625791,
     "cb_remittance_share": 0.00035680477354856695,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3030942.111241871,
     "budget_revenue_sum": 194031199.0993405,
     "cb_remittance_share": 0.015620900789723424,
     "bank_failures": 19
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1371.98379123,
     "budget_revenue_sum": 6026156.5094994595,
     "cb_remittance_share": 0.00022767145013031842,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 17490.961712282002,
     "budget_revenue_sum": 6650117.911076738,
     "cb_remittance_share": 0.0026301731707866808,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 29144.1960698239,
     "budget_revenue_sum": 4566397.843077031,
     "cb_remittance_share": 0.006382316449717249,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 663.217979613,
     "budget_revenue_sum": 3435420.964276009,
     "cb_remittance_share": 0.00019305289992394532,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 456816.6242428512,
     "budget_revenue_sum": 19367474.57689207,
     "cb_remittance_share": 0.023586793540335566,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 112382.119765368,
     "budget_revenue_sum": 8046258.206402908,
     "cb_remittance_share": 0.013967003902004855,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 12693.8192036,
     "budget_revenue_sum": 4110504.628738801,
     "cb_remittance_share": 0.003088141323294109,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 76529.455420269,
     "budget_revenue_sum": 18497683.72629105,
     "cb_remittance_share": 0.004137245319612449,
     "bank_failures": 7
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6001.100722361,
     "budget_revenue_sum": 4385676.19212764,
     "cb_remittance_share": 0.001368341040118984,
     "bank_failures": 7
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 295451.9261489007,
     "budget_revenue_sum": 5630174.979756478,
     "cb_remittance_share": 0.05247650867179263,
     "bank_failures": 8
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2181.245930649,
     "budget_revenue_sum": 4072648.888366051,
     "cb_remittance_share": 0.0005355840855517789,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1879383.0693146486,
     "budget_revenue_sum": 56913635.12807838,
     "cb_remittance_share": 0.033021666338572245,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2152.65886253465,
     "budget_revenue_sum": 9180683.4170465,
     "cb_remittance_share": 0.0002344769735265719,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 69888.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2949.255894452,
     "budget_revenue_sum": 510313.211634908,
     "cb_remittance_share": 0.005779305389729902,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 886.5519458173,
     "budget_revenue_sum": 700400.280265791,
     "cb_remittance_share": 0.0012657789706778347,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 104539.05499057099,
     "budget_revenue_sum": 20072008.801440507,
     "cb_remittance_share": 0.005208200934181961,
     "bank_failures": 13
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1371.98379123,
     "budget_revenue_sum": 1936114.89999946,
     "cb_remittance_share": 0.0007086272572099841,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 810.502320882,
     "budget_revenue_sum": 1565487.531466738,
     "cb_remittance_share": 0.0005177315721720399,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2736.0088337239,
     "budget_revenue_sum": 836447.185256031,
     "cb_remittance_share": 0.0032709881531688407,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 663.217979613,
     "budget_revenue_sum": 897994.931086009,
     "cb_remittance_share": 0.0007385542575512352,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3890.7767958512,
     "budget_revenue_sum": 3703915.31185207,
     "cb_remittance_share": 0.0010504497182754681,
     "bank_failures": 6
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 532.230615368,
     "budget_revenue_sum": 1745204.649722908,
     "cb_remittance_share": 0.000304967452070738,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1610.98788131,
     "budget_revenue_sum": 1333320.594729801,
     "cb_remittance_share": 0.0012082524545692394,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 23334.329148269,
     "budget_revenue_sum": 4784518.142691049,
     "cb_remittance_share": 0.004877048942517882,
     "bank_failures": 7
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6001.100722361,
     "budget_revenue_sum": 1477748.08938764,
     "cb_remittance_share": 0.004060976810227364,
     "bank_failures": 7
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7031.3338573007,
     "budget_revenue_sum": 1290309.235536478,
     "cb_remittance_share": 0.005449340098985844,
     "bank_failures": 8
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2143.94268022,
     "budget_revenue_sum": 1193591.193976051,
     "cb_remittance_share": 0.001796211878103901,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 381654.5156887986,
     "budget_revenue_sum": 13207645.610158378,
     "cb_remittance_share": 0.028896483669675177,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2152.65886253465,
     "budget_revenue_sum": 1578089.4374265,
     "cb_remittance_share": 0.0013640918008076526,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "3.08% [2.26% to 4.62%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "26 [16 to 39]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 11]; 99.26% [92.67% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.98% [1.80% to 4.99%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.18% [-1.24% to 5.59%]; 3.35% [-0.06% to 7.74%]; 0.10% [-2.19% to 5.78%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.19% [-5.64% to 2.60%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.54% [12.38% to 31.65%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.09% [1.66% to 8.48%]; 0.11% [-0.78% to 5.67%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.13% [-4.78% to 2.23%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.68% [-0.09% to 5.47%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.42% [-6.82% to 2.90%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m612 [499 to 889])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,742,782 [3,052,392 to 10,474,646]",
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
   "verdict": "FAIL"
  },
  "ZERO_SLACK/T2": {
   "class": "info",
   "value": "4,658,822 [1,909,738 to 6,205,789]",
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
   "verdict": "FAIL"
  },
  "ZERO_HOT/T2": {
   "class": "info",
   "value": "16,446 [8,169 to 21,634]",
   "verdict": "PASS"
  },
  "ZERO_HOT/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "ZERO_HOT/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "SHOCK/T2": {
   "class": "info",
   "value": "155,536 [41,339 to 653,836]",
   "verdict": "FAIL"
  },
  "SHOCK/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "SHOCK/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "HIGH/T2": {
   "class": "info",
   "value": "69,888 [20,545 to 247,751]",
   "verdict": "FAIL"
  },
  "HIGH/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "HIGH/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "ALL/pairing": {
   "class": "info",
   "value": "64/64",
   "verdict": "PASS"
  }
 }
}
```
