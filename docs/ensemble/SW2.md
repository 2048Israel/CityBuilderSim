# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit dd9d91f43 (2026-12-01T08:38Z), label SW2b, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.242.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.92% [2.35% to 4.00%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (11/16 in band) | 2.88% [2.34% to 3.52%] | FAIL |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.07% [0.60% to 6.57%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 26]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [12 to 43] | < 12 in every seed* | FAIL | 21 [13 to 43] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 11]; 98.06% [92.86% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 13]; 97.43% [93.97% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.56% [4.91% to 7.79%]; 0.53% [0.00% to 5.51%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.99% [2.45% to 4.12%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.61% [1.25% to 5.28%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.79% [1.34% to 5.82%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.47% [0.82% to 6.90%]; 1.85% [0.57% to 2.66%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.61% [1.25% to 5.28%]; longest spell 87 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.61% [0.50% to 8.70%]; 15.26% [9.87% to 30.16%]; 9.43% [7.01% to 14.63%]; 10.05% [6.15% to 18.14%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.64% [1.19% to 11.63%]; 10.00% [1.12% to 11.55%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 97.06% [17.79% to 262.71%]; 45.01% [-18.43% to 129.11%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.75% [0.68% to 9.29%]; 5.78% [1.58% to 9.58%]; 14.04% [-2.68% to 56.71%]; 57.21% [10.92% to 175.52%]; 68.79% [4.02% to 209.15%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.35% [-0.28% to 4.71%]; 3.71% [-0.16% to 8.17%]; 1.46% [-4.94% to 5.18%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.63% [-0.58% to 4.71%]; 4.22% [0.02% to 6.75%]; 2.29% [-5.24% to 6.58%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.20% [-2.70% to 4.62%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.68% [-2.26% to 3.37%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.68% [0.54% to 8.28%]; 3.63% [1.90% to 8.13%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.30% [-8.73% to 3.88%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 73.00% [12.85% to 203.71%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 19.40% [14.96% to 20.91%] | median ≥ 2.00%* | PASS | 17.88% [12.81% to 20.58%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.61% [1.32% to 5.69%]; -0.06% [-1.51% to 1.34%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.56% [1.23% to 5.20%]; 0.06% [-1.01% to 0.97%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 27.02% [0.02% to 28.61%]; 1.69% [0.47% to 18.12%]; -26.96% [-30.04% to -13.51%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.74% [-4.80% to 0.02%] | median ≤ -0.50%* | PASS | -2.91% [-4.85% to -1.52%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.31% [-1.57% to 3.76%] | median ≥ +0.50%* | FAIL | 0.46% [-1.88% to 2.18%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.66% [-6.61% to 2.03%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (2 above +1 pt) | -3.06% [-6.04% to -0.38%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.97% [0.60% to 2.72%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -18.12% [-42.50% to -0.88%]; -4.61% [-48.04% to 36.40%]; -41.44% [-56.31% to -18.23%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m624 [508 to 1,150]) | ≥ baseline 16 - 2* | PASS | 16/16 (m590 [478 to 745]) | PASS |
| AUTO2 | T2 | info | final population | 7,619,944 [1,213,035 to 13,243,531] | ≥ 75.00% of baseline 7,278,895* | PASS | 7,278,895 [6,058,776 to 8,990,712] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 2.61%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.18%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 40 total; 13/16 runs with failures (16/16 runs observed) | - | info | 32 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,065,058 [263,001 to 6,643,592] | ≥ 75.00% of baseline 5,081,386* | PASS | 5,081,386 [4,072,229 to 6,334,188] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 103.64% [58.67% to 112.18%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.30%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.48%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 21 total; 12/16 runs with failures (16/16 runs observed) | - | info | 25 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 12,973 [5,249 to 21,122] | ≥ 75.00% of baseline 14,697* | PASS | 14,697 [7,063 to 24,836] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 102.38% [63.94% to 277.26%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.16% [0.00% to 2.72%] (16/16 runs observed) | - | info | 0.05% [0.00% to 4.60%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 12 total; 9/16 runs with failures (16/16 runs observed) | - | info | 15 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 156,188 [11,397 to 493,471] | ≥ 75.00% of baseline 184,656* | PASS | 184,656 [70,657 to 688,324] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 92.01% [63.31% to 128.13%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.00% to 4.70%] (16/16 runs observed) | - | info | 0.06% [0.00% to 3.85%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 21 total; 12/16 runs with failures (16/16 runs observed) | - | info | 20 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 55,488 [9,153 to 246,876] | ≥ 75.00% of baseline 82,142* | FAIL | 82,142 [36,017 to 231,190] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 85.56% [65.51% to 133.56%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 6.18%] (16/16 runs observed) | - | info | 0.06% [0.00% to 1.33%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 20 total; 12/16 runs with failures (16/16 runs observed) | - | info | 20 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 21/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) FAIL -> PASS
changed verdict HIGH T2 (info) PASS -> FAIL
time per run (median s): AUTO2 376.6, ZERO_SLACK 348.9, ZERO_HOT 25.3, SHOCK 83.0, HIGH 66.4; total 233.8 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7619943.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 168041.735211938,
     "budget_revenue_sum": 11244876564.178074,
     "cb_remittance_share": 1.4943848805531174e-05,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1729022.7065638455,
     "budget_revenue_sum": 6768130413.237291,
     "cb_remittance_share": 0.0002554653354761274,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 324920.6954971,
     "budget_revenue_sum": 35994204232.12157,
     "cb_remittance_share": 9.027028168249868e-06,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 41208769.14981651,
     "budget_revenue_sum": 1576871242.1331108,
     "cb_remittance_share": 0.02613324921448336,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 685915.3362726,
     "budget_revenue_sum": 11201589004.72105,
     "cb_remittance_share": 6.123375317408204e-05,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6255772.113722918,
     "budget_revenue_sum": 8620207748.307625,
     "cb_remittance_share": 0.0007257101332564858,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 135203.498515599,
     "budget_revenue_sum": 11104611455.26086,
     "cb_remittance_share": 1.2175437120003486e-05,
     "bank_failures": 9
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7433685.60093698,
     "budget_revenue_sum": 4386883872.487336,
     "cb_remittance_share": 0.0016945252751179225,
     "bank_failures": 8
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5168909.138024441,
     "budget_revenue_sum": 20071178249.254353,
     "cb_remittance_share": 0.00025752893396861076,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 19506.370932,
     "budget_revenue_sum": 11118161461.733028,
     "cb_remittance_share": 1.7544601235679008e-06,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12266294.3499444,
     "budget_revenue_sum": 11599365209.314058,
     "cb_remittance_share": 0.0010574970378633144,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 58895.81490587,
     "budget_revenue_sum": 6805072822.587008,
     "cb_remittance_share": 8.654692821270976e-06,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9019191.541865554,
     "budget_revenue_sum": 11037268270.304287,
     "cb_remittance_share": 0.0008171579525824919,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 10978035.056117238,
     "budget_revenue_sum": 86504257422.32175,
     "cb_remittance_share": 0.00012690745384382021,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 103889.6788332191,
     "budget_revenue_sum": 8600955671.924585,
     "cb_remittance_share": 1.2078852954949869e-05,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 19275.340733901,
     "budget_revenue_sum": 8056863131.441758,
     "cb_remittance_share": 2.392412582842489e-06,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5065057.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 168041.735211938,
     "budget_revenue_sum": 4739176132.0780735,
     "cb_remittance_share": 3.545800589146993e-05,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1678700.5558978454,
     "budget_revenue_sum": 1862899527.1872914,
     "cb_remittance_share": 0.0009011224338182318,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 324920.6954971,
     "budget_revenue_sum": 8971517843.521564,
     "cb_remittance_share": 3.6216914591740904e-05,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 949.3952130113,
     "budget_revenue_sum": 85195197.33531068,
     "cb_remittance_share": 1.1143764469195097e-05,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 685915.3362726,
     "budget_revenue_sum": 2761719581.02105,
     "cb_remittance_share": 0.000248365308696188,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6255772.113722918,
     "budget_revenue_sum": 4364173802.167624,
     "cb_remittance_share": 0.0014334378962212188,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 135203.498515599,
     "budget_revenue_sum": 3783693526.57086,
     "cb_remittance_share": 3.573320554800144e-05,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3973340.81348948,
     "budget_revenue_sum": 1307742846.918336,
     "cb_remittance_share": 0.0030383196687732306,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5168909.138024441,
     "budget_revenue_sum": 6005979615.434352,
     "cb_remittance_share": 0.0008606271531027542,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 19506.370932,
     "budget_revenue_sum": 3345024075.3830285,
     "cb_remittance_share": 5.831459054526053e-06,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12266294.3499444,
     "budget_revenue_sum": 4352971554.014059,
     "cb_remittance_share": 0.0028179128206415986,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 58895.81490587,
     "budget_revenue_sum": 3022625056.2270083,
     "cb_remittance_share": 1.9484988647380134e-05,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7963915.719943554,
     "budget_revenue_sum": 3884775521.474286,
     "cb_remittance_share": 0.0020500324088021486,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 10978035.056117238,
     "budget_revenue_sum": 29106055974.42175,
     "cb_remittance_share": 0.0003771735705368216,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 506133.0811144591,
     "budget_revenue_sum": 3305331840.9045854,
     "cb_remittance_share": 0.00015312625342209007,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 19275.340733901,
     "budget_revenue_sum": 2544146146.001758,
     "cb_remittance_share": 7.57634963863734e-06,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 12973.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 367.2001615308,
     "budget_revenue_sum": 178840.767742318,
     "cb_remittance_share": 0.0020532240280911724,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4289.746850259,
     "budget_revenue_sum": 225723.155450241,
     "cb_remittance_share": 0.019004460759475088,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4612.40617363,
     "budget_revenue_sum": 169770.935734709,
     "cb_remittance_share": 0.027168408736566868,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1461.833364819,
     "budget_revenue_sum": 95017.19011928,
     "cb_remittance_share": 0.015384935746719987,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 126098.104523208,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1290.8279148227,
     "budget_revenue_sum": 98660.048769921,
     "cb_remittance_share": 0.013083592912395168,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 208990.329715989,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 165834.24708712,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 290370.316662998,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 176495.939738341,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 137582.515353659,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1762.09243760489,
     "budget_revenue_sum": 260120.9964695,
     "cb_remittance_share": 0.006774126124076649,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 216.084963325,
     "budget_revenue_sum": 115727.595893858,
     "cb_remittance_share": 0.0018671861422161302,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 196.65189156239,
     "budget_revenue_sum": 157400.765452811,
     "cb_remittance_share": 0.0012493706177137147,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3122.85802415282,
     "budget_revenue_sum": 360009.664829989,
     "cb_remittance_share": 0.008674372743930523,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 215.363528932634,
     "budget_revenue_sum": 151407.46615549,
     "cb_remittance_share": 0.0014224102311537494,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 156188.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9870.133105838,
     "budget_revenue_sum": 7345408.466013218,
     "cb_remittance_share": 0.0013437146690352942,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8740.2644696896,
     "budget_revenue_sum": 396789.604223741,
     "cb_remittance_share": 0.02202745328166702,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 89689.8724016,
     "budget_revenue_sum": 13753301.86035971,
     "cb_remittance_share": 0.006521333808582183,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 190.913381998,
     "budget_revenue_sum": 290216.40396168,
     "cb_remittance_share": 0.0006578311197846972,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 5303076.591380108,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2981.6810924775,
     "budget_revenue_sum": 1809957.076049021,
     "cb_remittance_share": 0.0016473766875103196,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 105940.617180398,
     "budget_revenue_sum": 9308309.05036009,
     "cb_remittance_share": 0.011381295636751523,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 761022.62100192,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 212451.495078,
     "budget_revenue_sum": 15966976.191991597,
     "cb_remittance_share": 0.01330568120872863,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 301212.9355396,
     "budget_revenue_sum": 15320343.27473854,
     "cb_remittance_share": 0.019660978226007833,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2963023.137539059,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1413.97804061,
     "budget_revenue_sum": 14850645.5408082,
     "cb_remittance_share": 9.521323748011622e-05,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 412.89508865398,
     "budget_revenue_sum": 2265700.158626058,
     "cb_remittance_share": 0.00018223730403248216,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3510687.865802139,
     "budget_revenue_sum": 74720248.3573482,
     "cb_remittance_share": 0.046984424476379405,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 27362.3208437391,
     "budget_revenue_sum": 4660348.071485489,
     "cb_remittance_share": 0.005871304122358686,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1861.112529001,
     "budget_revenue_sum": 2854902.98807819,
     "cb_remittance_share": 0.0006519004452245254,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 55488.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2141.764399838,
     "budget_revenue_sum": 1586331.120743218,
     "cb_remittance_share": 0.0013501370374897226,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 16051.9522343014,
     "budget_revenue_sum": 259930.977103041,
     "cb_remittance_share": 0.06175467200255296,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2683559.676653709,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 190.913381998,
     "budget_revenue_sum": 206305.26511368,
     "cb_remittance_share": 0.0009253926791097714,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 860332.456080108,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2981.6810924775,
     "budget_revenue_sum": 444119.045194021,
     "cb_remittance_share": 0.006713697880654727,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 74137.535123449,
     "budget_revenue_sum": 2937326.847060089,
     "cb_remittance_share": 0.025239797606334397,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 281512.61995592,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2412167.694851598,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3564163.001108541,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 849206.469799059,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1413.97804061,
     "budget_revenue_sum": 3474960.9568682,
     "cb_remittance_share": 0.0004069047273222731,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 412.89508865398,
     "budget_revenue_sum": 899052.630976058,
     "cb_remittance_share": 0.00045925574813759207,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 866.723139139,
     "budget_revenue_sum": 6080040.301948211,
     "cb_remittance_share": 0.00014255220296175968,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 19598.3845916391,
     "budget_revenue_sum": 1819706.607655489,
     "cb_remittance_share": 0.010770079368393167,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1861.112529001,
     "budget_revenue_sum": 903726.24773819,
     "cb_remittance_share": 0.00205937642472919,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.92% [2.35% to 4.00%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [12 to 43]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 11]; 98.06% [92.86% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.61% [1.25% to 5.28%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.35% [-0.28% to 4.71%]; 3.71% [-0.16% to 8.17%]; 1.46% [-4.94% to 5.18%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.20% [-2.70% to 4.62%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "19.40% [14.96% to 20.91%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.61% [1.32% to 5.69%]; -0.06% [-1.51% to 1.34%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.74% [-4.80% to 0.02%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.31% [-1.57% to 3.76%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.66% [-6.61% to 2.03%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m624 [508 to 1,150])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,619,944 [1,213,035 to 13,243,531]",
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
   "value": "5,065,058 [263,001 to 6,643,592]",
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
   "value": "12,973 [5,249 to 21,122]",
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
   "value": "156,188 [11,397 to 493,471]",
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
   "value": "55,488 [9,153 to 246,876]",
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
