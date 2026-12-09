# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 1fcfae47d (2026-12-09T17:29Z), label LP1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.307.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.68% [2.02% to 3.01%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (15/16 in band) | 2.68% [2.39% to 3.04%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.67% [0.69% to 4.28%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 0 [0 to 13]; 0 [0 to 6] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 24 [12 to 43] | < 12 in every seed* | FAIL | 22 [12 to 34] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 13]; 99.99% [93.70% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 6]; 100.00% [93.83% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.24% [4.98% to 5.70%]; 1.41% [0.00% to 3.15%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.77% [2.16% to 3.10%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.02% [0.97% to 4.76%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.89% [-0.67% to 6.33%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.89% [1.55% to 6.09%]; 1.87% [1.36% to 2.69%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.02% [0.97% to 4.76%]; longest spell 73 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.37% [1.37% to 7.77%]; 16.55% [8.19% to 26.35%]; 10.63% [7.44% to 13.41%]; 10.44% [5.55% to 27.86%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 3.39% [0.02% to 8.68%]; 5.24% [0.03% to 9.57%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 110.12% [36.09% to 219.66%]; 51.38% [9.41% to 129.95%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.37% [0.25% to 7.41%]; 3.51% [-2.29% to 9.95%]; 17.25% [-1.09% to 55.17%]; 53.31% [-6.41% to 186.83%]; 19.16% [-8.60% to 167.16%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.62% [-0.11% to 4.57%]; 3.03% [-4.15% to 6.33%]; -0.67% [-6.83% to 7.17%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.49% [-0.18% to 6.05%]; 1.26% [-1.79% to 5.42%]; -1.36% [-6.25% to 6.35%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.51% [-6.78% to 2.99%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (13/16 below) | -1.19% [-4.92% to 3.57%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.06% [2.04% to 10.73%]; 6.65% [1.14% to 10.79%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.44% [-8.33% to 0.12%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 74.83% [-0.31% to 231.40%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 19.42% [16.08% to 23.28%] | median ≥ 2.00%* | PASS | 20.40% [17.81% to 22.48%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.08% [-1.32% to 4.32%]; -0.05% [-2.28% to 0.59%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.59% [-0.77% to 3.60%]; -0.27% [-1.29% to 0.58%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 20.03% [0.77% to 43.52%]; 1.49% [0.60% to 3.67%]; -26.30% [-30.16% to -8.85%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.43% [-5.50% to -2.47%] | median ≤ -0.50%* | PASS | -3.87% [-4.77% to -2.58%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.20% [-4.03% to 6.36%] | median ≥ +0.50%* | FAIL | 0.16% [-0.26% to 4.88%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.12% [-4.77% to -0.47%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.55% [-4.73% to -1.69%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.90% [0.54% to 2.83%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -18.31% [-44.73% to -7.48%]; -20.32% [-38.61% to 39.44%]; -45.35% [-56.41% to -37.97%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m824 [648 to 1,554]) | ≥ baseline 16 - 2* | PASS | 16/16 (m808 [629 to 1,182]) | PASS |
| AUTO2 | T2 | info | final population | 4,993,938 [694,073 to 8,922,673] | ≥ 75.00% of baseline 4,401,560* | PASS | 4,401,560 [2,328,868 to 9,510,002] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.29%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.47%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 15/16 runs with failures (16/16 runs observed) | - | info | 47 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,754,018 [241,010 to 4,607,879] | ≥ 75.00% of baseline 2,692,049* | PASS | 2,692,049 [948,662 to 6,446,208] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.89% [84.15% to 119.27%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 0.86%] (16/16 runs observed) | - | info | 0.11% [0.00% to 0.62%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 14/16 runs with failures (16/16 runs observed) | - | info | 30 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,714 [2,937 to 12,766] | ≥ 75.00% of baseline 6,036* | PASS | 6,036 [3,699 to 11,250] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 107.13% [60.06% to 249.24%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 1.57%] (16/16 runs observed) | - | info | 0.18% [0.00% to 0.92%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 12/16 runs with failures (16/16 runs observed) | - | info | 32 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 40,680 [12,538 to 109,640] | ≥ 75.00% of baseline 41,408* | PASS | 41,408 [19,107 to 185,204] | FAIL |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 102.56% [78.55% to 143.46%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 3.29%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.38%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 21 total; 13/16 runs with failures (16/16 runs observed) | - | info | 33 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 22,504 [11,275 to 43,246] | ≥ 75.00% of baseline 21,759* | PASS | 21,759 [11,882 to 65,771] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 80.31% [65.43% to 143.63%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.14% [0.00% to 1.04%] (16/16 runs observed) | - | info | 0.22% [0.00% to 0.75%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 21 total; 13/16 runs with failures (16/16 runs observed) | - | info | 28 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) PASS -> FAIL
changed verdict SHOCK T2 (info) FAIL -> PASS
time per run (median s): AUTO2 399.7, ZERO_SLACK 284.6, ZERO_HOT 59.3, SHOCK 98.2, HIGH 76.3; total 244.4 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4993937.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2916753.850366699,
     "budget_revenue_sum": 4332898899.361366,
     "cb_remittance_share": 0.0006731645298247334,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4686802.310818483,
     "budget_revenue_sum": 4820922876.603408,
     "cb_remittance_share": 0.0009721794832197317,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 347.87291463272,
     "budget_revenue_sum": 7799782887.033499,
     "cb_remittance_share": 4.460033306965893e-08,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 161956.087580827,
     "budget_revenue_sum": 8125720042.370551,
     "cb_remittance_share": 1.9931290610103134e-05,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8096178.200739369,
     "budget_revenue_sum": 6130530812.716187,
     "cb_remittance_share": 0.0013206324946521695,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 987095.22563359,
     "budget_revenue_sum": 5275942079.636333,
     "cb_remittance_share": 0.00018709364332173065,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 66938.34347713999,
     "budget_revenue_sum": 3127799187.4743896,
     "cb_remittance_share": 2.140110009146426e-05,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 550663.355161,
     "budget_revenue_sum": 5248664745.945616,
     "cb_remittance_share": 0.00010491494157373369,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 361182.306723563,
     "budget_revenue_sum": 3503160051.470272,
     "cb_remittance_share": 0.00010310185701391953,
     "bank_failures": 5
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2183927.7207737,
     "budget_revenue_sum": 6383285198.686609,
     "cb_remittance_share": 0.00034213224895905534,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 811776.5041261623,
     "budget_revenue_sum": 3693175585.4597898,
     "cb_remittance_share": 0.0002198044705272518,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4418206.1972521,
     "budget_revenue_sum": 1519523508.4520724,
     "cb_remittance_share": 0.002907626089808176,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 152271.738270586,
     "budget_revenue_sum": 4220513461.382547,
     "cb_remittance_share": 3.607896045442423e-05,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1943.79503897305,
     "budget_revenue_sum": 372371463.6083854,
     "cb_remittance_share": 5.220042964992868e-06,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2814497.422127116,
     "budget_revenue_sum": 2714214159.72426,
     "cb_remittance_share": 0.0010369474391118216,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1613372.024394893,
     "budget_revenue_sum": 2238349694.728194,
     "cb_remittance_share": 0.0007207864026763731,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2754018.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1779999.3480162993,
     "budget_revenue_sum": 1541817501.961366,
     "cb_remittance_share": 0.001154481218271254,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2451088.4939954826,
     "budget_revenue_sum": 1313036429.0834074,
     "cb_remittance_share": 0.0018667330469319243,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 347.87291463272,
     "budget_revenue_sum": 2038363684.8434982,
     "cb_remittance_share": 1.7066282980773818e-07,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 161956.087580827,
     "budget_revenue_sum": 3252303125.590551,
     "cb_remittance_share": 4.979735323761346e-05,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8100823.136278129,
     "budget_revenue_sum": 2332103404.5261865,
     "cb_remittance_share": 0.00347361232806226,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 987095.22563359,
     "budget_revenue_sum": 2093109366.1063335,
     "cb_remittance_share": 0.0004715927612850039,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 66938.34347713999,
     "budget_revenue_sum": 1032083727.7203895,
     "cb_remittance_share": 6.485747394253542e-05,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 478031.7652981,
     "budget_revenue_sum": 1397830572.1456153,
     "cb_remittance_share": 0.0003419811920155244,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 361182.306723563,
     "budget_revenue_sum": 1155586800.7322724,
     "cb_remittance_share": 0.00031255316043302757,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1194662.7512525,
     "budget_revenue_sum": 2714202907.1166096,
     "cb_remittance_share": 0.0004401523364815902,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4001030.064613162,
     "budget_revenue_sum": 1530125525.7137897,
     "cb_remittance_share": 0.0026148378008050794,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3871335.5168775,
     "budget_revenue_sum": 451323411.93007237,
     "cb_remittance_share": 0.008577741403491209,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 152271.738270586,
     "budget_revenue_sum": 1577081129.9265466,
     "cb_remittance_share": 9.655288835881142e-05,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 41666.41009757305,
     "budget_revenue_sum": 60796294.706985384,
     "cb_remittance_share": 0.0006853445641447233,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 299827.1357792758,
     "budget_revenue_sum": 587447470.4692599,
     "cb_remittance_share": 0.0005103896958476481,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 781547.696128693,
     "budget_revenue_sum": 475016069.26019436,
     "cb_remittance_share": 0.0016453079099953418,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5713.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 403.20673161999997,
     "budget_revenue_sum": 83131.430944168,
     "cb_remittance_share": 0.004850232060732819,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 536.15435583953,
     "budget_revenue_sum": 45077.983191481,
     "cb_remittance_share": 0.0118939295389962,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 612.3923755923,
     "budget_revenue_sum": 159851.117914798,
     "cb_remittance_share": 0.00383101715884596,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 114450.951074459,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 232.73786457,
     "budget_revenue_sum": 104051.164095268,
     "cb_remittance_share": 0.002236763678654359,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 76705.332281781,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 35986.291286237996,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 58164.463610939,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 63659.214734078,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 59045.506609841,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 15.9646790638,
     "budget_revenue_sum": 52565.204314198,
     "cb_remittance_share": 0.00030371191878898296,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 115363.349203059,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 366.3056658607,
     "budget_revenue_sum": 73580.515230268,
     "cb_remittance_share": 0.004978297103714991,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 743.681588404,
     "budget_revenue_sum": 47284.037444981,
     "cb_remittance_share": 0.015727962936103686,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 327.51210092798,
     "budget_revenue_sum": 274633.134941698,
     "cb_remittance_share": 0.0011925440132979864,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 556.40407606001,
     "budget_revenue_sum": 73536.255287159,
     "cb_remittance_share": 0.007566391215968948,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 40680.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 494.7652676562,
     "budget_revenue_sum": 554058.960491868,
     "cb_remittance_share": 0.0008929830630605997,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 539.7092614827,
     "budget_revenue_sum": 435239.936681381,
     "cb_remittance_share": 0.0012400269736225886,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 347.87291463272,
     "budget_revenue_sum": 1177915.158458298,
     "cb_remittance_share": 0.00029532934705418833,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 163761.272021837,
     "budget_revenue_sum": 4980073.959530759,
     "cb_remittance_share": 0.032883301202471946,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4157.738406068,
     "budget_revenue_sum": 1030613.857979568,
     "cb_remittance_share": 0.00403423491143317,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3059.063594049,
     "budget_revenue_sum": 1770469.852911481,
     "cb_remittance_share": 0.0017278258587789383,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 124.67036214000001,
     "budget_revenue_sum": 570622.334316538,
     "cb_remittance_share": 0.00021848139240698272,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1051026.746893339,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 254.243188949,
     "budget_revenue_sum": 1344614.259092278,
     "cb_remittance_share": 0.000189082621450582,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2908861.313829541,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 279.1275247623,
     "budget_revenue_sum": 327832.627415598,
     "cb_remittance_share": 0.0008514330222795248,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 437359.832044359,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 581.044677846,
     "budget_revenue_sum": 906607.233085668,
     "cb_remittance_share": 0.0006409001126853964,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1943.79503897305,
     "budget_revenue_sum": 247518.556663381,
     "cb_remittance_share": 0.007853128529739135,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 553.3131539926,
     "budget_revenue_sum": 739574.326515898,
     "cb_remittance_share": 0.0007481508404966324,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 551.387414893,
     "budget_revenue_sum": 383810.883965359,
     "cb_remittance_share": 0.0014366122429784083,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 22504.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 494.7652676562,
     "budget_revenue_sum": 253206.407516868,
     "cb_remittance_share": 0.0019539997921389093,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 539.7092614827,
     "budget_revenue_sum": 232758.173624381,
     "cb_remittance_share": 0.002318755354876038,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 347.87291463272,
     "budget_revenue_sum": 435897.833075298,
     "cb_remittance_share": 0.0007980606652215856,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1446.689364967,
     "budget_revenue_sum": 1186858.356440759,
     "cb_remittance_share": 0.001218923350976305,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2983.484626273,
     "budget_revenue_sum": 385076.000318568,
     "cb_remittance_share": 0.007747781279032722,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 277.3852978,
     "budget_revenue_sum": 505092.185501481,
     "cb_remittance_share": 0.0005491775675060145,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 124.67036214000001,
     "budget_revenue_sum": 318110.339272538,
     "cb_remittance_share": 0.00039190917976793536,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 267907.364915339,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 243.307562763,
     "budget_revenue_sum": 483774.624962278,
     "cb_remittance_share": 0.0005029357684520385,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 551956.393829541,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 279.1275247623,
     "budget_revenue_sum": 182237.855156598,
     "cb_remittance_share": 0.001531665989607067,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 218930.477088359,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 528.287707986,
     "budget_revenue_sum": 239362.447896668,
     "cb_remittance_share": 0.002207061770249192,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1943.79503897305,
     "budget_revenue_sum": 187250.677180381,
     "cb_remittance_share": 0.010380710330358736,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 514.7936268238,
     "budget_revenue_sum": 327146.663091898,
     "cb_remittance_share": 0.0015735866658654883,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 551.387414893,
     "budget_revenue_sum": 209560.985290359,
     "cb_remittance_share": 0.002631154907622812,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.68% [2.02% to 3.01%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "24 [12 to 43]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 13]; 99.99% [93.70% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.02% [0.97% to 4.76%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.62% [-0.11% to 4.57%]; 3.03% [-4.15% to 6.33%]; -0.67% [-6.83% to 7.17%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.51% [-6.78% to 2.99%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "19.42% [16.08% to 23.28%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.08% [-1.32% to 4.32%]; -0.05% [-2.28% to 0.59%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.43% [-5.50% to -2.47%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.20% [-4.03% to 6.36%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.12% [-4.77% to -0.47%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m824 [648 to 1,554])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,993,938 [694,073 to 8,922,673]",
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
   "value": "2,754,018 [241,010 to 4,607,879]",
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
   "value": "5,714 [2,937 to 12,766]",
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
   "value": "40,680 [12,538 to 109,640]",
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
   "value": "22,504 [11,275 to 43,246]",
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
