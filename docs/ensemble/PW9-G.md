# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 30278c59f (2026-11-28T22:06Z), label PW9-G, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.221.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.83% [1.86% to 3.59%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (12/16 in band) | 2.88% [2.33% to 3.57%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 4.09% [1.76% to 5.93%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 19]; 0 [0 to 6] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 13 [5 to 21] | < 12 in every seed* | FAIL | 13 [9 to 24] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 11]; 97.82% [95.64% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 3]; 100.00% [93.77% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 4.93% [4.03% to 6.14%]; 21.13% [16.39% to 29.31%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.90% [1.94% to 3.69%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.51% [1.09% to 5.50%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.92% [1.39% to 5.50%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.50% [1.35% to 6.54%]; 1.99% [1.27% to 2.42%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.51% [1.09% to 5.50%]; longest spell 90 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.30% [1.52% to 9.11%]; 14.55% [7.03% to 29.84%]; 7.77% [5.85% to 13.97%]; 8.44% [4.58% to 18.13%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.44% [5.90% to 12.47%]; 10.79% [7.86% to 12.97%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 97.86% [30.95% to 238.77%]; 41.10% [14.81% to 139.08%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.38% [0.24% to 9.23%]; 4.55% [0.01% to 10.66%]; 15.20% [-16.99% to 58.70%]; 57.66% [-36.65% to 222.33%]; 34.64% [-42.72% to 253.49%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.46% [-1.92% to 4.93%]; 2.02% [-3.22% to 7.50%]; -0.23% [-2.35% to 7.34%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 0.61% [-1.92% to 3.76%]; 3.33% [-0.49% to 6.04%]; 1.08% [-3.09% to 9.15%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.10% [-3.70% to 2.92%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | FAIL (10/16 below) | -0.50% [-5.10% to 2.63%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.82% [2.86% to 7.72%]; 5.49% [1.33% to 7.26%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.33% [-9.58% to 2.12%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 72.53% [-42.04% to 252.24%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.58% [13.37% to 21.59%] | median ≥ 2.00%* | PASS | 18.07% [13.25% to 23.46%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.90% [0.91% to 5.06%]; 0.08% [-1.71% to 0.72%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.68% [1.47% to 5.57%]; 0.11% [-1.08% to 1.15%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 24.65% [14.37% to 47.77%]; 3.33% [0.43% to 31.04%]; -19.12% [-34.27% to -5.77%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.13% [-4.04% to -0.68%] | median ≤ -0.50%* | PASS | -2.92% [-3.82% to -0.31%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.41% [-0.64% to 3.82%] | median ≥ +0.50%* | FAIL | 0.54% [-0.63% to 4.21%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.22% [-4.16% to 1.44%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.12% [-5.42% to 0.76%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.05% [0.63% to 2.40%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -26.95% [-35.74% to -3.51%]; 2.18% [-12.08% to 62.91%]; -38.68% [-48.37% to -30.30%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m594 [484 to 660]) | ≥ baseline 16 - 2* | PASS | 16/16 (m580 [488 to 671]) | PASS |
| AUTO2 | T2 | info | final population | 7,771,988 [3,997,257 to 8,873,521] | ≥ 75.00% of baseline 7,622,370* | PASS | 7,622,370 [6,223,372 to 8,802,266] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.14%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.18%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 58 total; 14/16 runs with failures (16/16 runs observed) | - | info | 55 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,912,754 [2,301,055 to 7,383,250] | ≥ 75.00% of baseline 5,237,011* | PASS | 5,237,011 [4,305,264 to 7,821,837] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 101.68% [96.88% to 108.00%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 0.33%] (16/16 runs observed) | - | info | 0.10% [0.01% to 0.42%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 46 total; 14/16 runs with failures (16/16 runs observed) | - | info | 46 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 16,140 [8,343 to 28,077] | ≥ 75.00% of baseline 18,944* | PASS | 18,944 [7,974 to 31,860] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 129.09% [40.66% to 301.44%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.33% [0.00% to 1.87%] (16/16 runs observed) | - | info | 0.09% [0.00% to 4.76%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 14/16 runs with failures (16/16 runs observed) | - | info | 28 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 159,928 [98,755 to 803,864] | ≥ 75.00% of baseline 203,784* | PASS | 203,784 [97,462 to 463,337] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 99.29% [80.69% to 122.37%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.64% [0.00% to 5.84%] (16/16 runs observed) | - | info | 0.65% [0.00% to 13.34%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 47 total; 14/16 runs with failures (16/16 runs observed) | - | info | 47 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 81,021 [38,160 to 392,442] | ≥ 75.00% of baseline 84,324* | PASS | 84,324 [35,453 to 207,185] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 82.27% [66.35% to 113.09%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 1.88%] (16/16 runs observed) | - | info | 0.10% [0.00% to 3.07%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 42 total; 14/16 runs with failures (16/16 runs observed) | - | info | 45 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict ZERO_HOT H2 (info) VACUOUS -> FAIL
changed verdict HIGH R2 (info) PASS -> FAIL
time per run (median s): AUTO2 423.9, ZERO_SLACK 362.7, ZERO_HOT 28.0, SHOCK 86.4, HIGH 72.8; total 266.6 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7771987.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2358372.699226177,
     "budget_revenue_sum": 6111548434.616035,
     "cb_remittance_share": 0.000385887917678647,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8450363.246072838,
     "budget_revenue_sum": 6160608039.430998,
     "cb_remittance_share": 0.0013716768202077217,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4144138.3540595095,
     "budget_revenue_sum": 12920340761.635494,
     "cb_remittance_share": 0.00032074528300095177,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1022853.654474271,
     "budget_revenue_sum": 6507678658.926359,
     "cb_remittance_share": 0.00015717642312766285,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 953795.6387788099,
     "budget_revenue_sum": 7224040691.424323,
     "cb_remittance_share": 0.00013203076775454258,
     "bank_failures": 9
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3553226.992775099,
     "budget_revenue_sum": 14722390627.970554,
     "cb_remittance_share": 0.00024134850667692837,
     "bank_failures": 7
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 194273.9710931219,
     "budget_revenue_sum": 10610462098.586992,
     "cb_remittance_share": 1.8309661661106503e-05,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2770363.9963995665,
     "budget_revenue_sum": 10406483137.47523,
     "cb_remittance_share": 0.00026621520063998286,
     "bank_failures": 12
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5652388.60526648,
     "budget_revenue_sum": 15612044829.889252,
     "cb_remittance_share": 0.0003620530601119582,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 15614859.891540766,
     "budget_revenue_sum": 16467864236.150246,
     "cb_remittance_share": 0.0009482018838401057,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2451791.4284170093,
     "budget_revenue_sum": 9274678109.308157,
     "cb_remittance_share": 0.0002643532637489993,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3218791.383415037,
     "budget_revenue_sum": 6014786183.794893,
     "cb_remittance_share": 0.0005351464349783774,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 313277.416166395,
     "budget_revenue_sum": 5884662364.03284,
     "cb_remittance_share": 5.323626009219358e-05,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 107754.3358125206,
     "budget_revenue_sum": 6549501205.81879,
     "cb_remittance_share": 1.6452296507219227e-05,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1696596.63420689,
     "budget_revenue_sum": 23314529979.78,
     "cb_remittance_share": 7.276992655130933e-05,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11971542.35503227,
     "budget_revenue_sum": 19307747875.534878,
     "cb_remittance_share": 0.0006200382578126361,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4912754.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2358372.699226177,
     "budget_revenue_sum": 2561886711.0360355,
     "cb_remittance_share": 0.0009205608854860109,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7791234.803751239,
     "budget_revenue_sum": 2388453583.860998,
     "cb_remittance_share": 0.0032620415386747864,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4144138.3540595095,
     "budget_revenue_sum": 4666594424.285494,
     "cb_remittance_share": 0.000888043394663341,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1018517.507718271,
     "budget_revenue_sum": 2721771224.896359,
     "cb_remittance_share": 0.00037421128506384834,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 953795.6387788099,
     "budget_revenue_sum": 2665457243.3143225,
     "cb_remittance_share": 0.00035783565509114195,
     "bank_failures": 9
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3553226.992775099,
     "budget_revenue_sum": 5787027439.870555,
     "cb_remittance_share": 0.000613998642600972,
     "bank_failures": 7
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 194273.9710931219,
     "budget_revenue_sum": 4070179205.9969926,
     "cb_remittance_share": 4.773106078643394e-05,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2770363.9963995665,
     "budget_revenue_sum": 3019431281.835229,
     "cb_remittance_share": 0.0009175118549860562,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5652388.60526648,
     "budget_revenue_sum": 6671819981.319252,
     "cb_remittance_share": 0.0008472034049319185,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 15614859.891540766,
     "budget_revenue_sum": 6478300405.800245,
     "cb_remittance_share": 0.002410332789995389,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2451791.4284170093,
     "budget_revenue_sum": 3374110256.0081577,
     "cb_remittance_share": 0.0007266482842554394,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3122091.475519011,
     "budget_revenue_sum": 2963933026.324893,
     "cb_remittance_share": 0.0010533610064024372,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 313292.169507695,
     "budget_revenue_sum": 1737464179.3128393,
     "cb_remittance_share": 0.00018031575743426313,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 107754.3358125206,
     "budget_revenue_sum": 2419952462.05879,
     "cb_remittance_share": 4.452745973400151e-05,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1696596.63420689,
     "budget_revenue_sum": 5314377628.56,
     "cb_remittance_share": 0.0003192465332326421,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 11971542.35503227,
     "budget_revenue_sum": 6598021819.504878,
     "cb_remittance_share": 0.0018144138777538366,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 16140.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 457.881851847,
     "budget_revenue_sum": 102351.884205348,
     "cb_remittance_share": 0.004473604520346243,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2365.9423679209,
     "budget_revenue_sum": 163668.110198771,
     "cb_remittance_share": 0.014455732182937284,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 133985.448786819,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 854.2181479139999,
     "budget_revenue_sum": 96922.63665479,
     "cb_remittance_share": 0.008813401877999609,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 201.591294292,
     "budget_revenue_sum": 264296.354681968,
     "cb_remittance_share": 0.0007627471613620173,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1123.5575566048,
     "budget_revenue_sum": 178791.096362011,
     "cb_remittance_share": 0.0062841918835256395,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 270143.780786569,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2079.5284607102,
     "budget_revenue_sum": 111170.37566707,
     "cb_remittance_share": 0.018705778839300812,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1348.3508686,
     "budget_revenue_sum": 154411.867936748,
     "cb_remittance_share": 0.008732171215960727,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 257.8688949,
     "budget_revenue_sum": 276089.844553761,
     "cb_remittance_share": 0.0009340035498835127,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 142.19460371601,
     "budget_revenue_sum": 123465.719309349,
     "cb_remittance_share": 0.0011516929922850481,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 614.514637928,
     "budget_revenue_sum": 302797.84640534,
     "cb_remittance_share": 0.00202945511410732,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 203808.481532348,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 144.368610341619,
     "budget_revenue_sum": 205204.790392091,
     "cb_remittance_share": 0.0007035343086570714,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3380.7159615333003,
     "budget_revenue_sum": 230196.496105929,
     "cb_remittance_share": 0.014686218160234741,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2069.707778337,
     "budget_revenue_sum": 160303.00377443,
     "cb_remittance_share": 0.01291122268207391,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 159928.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 75237.1232348069,
     "budget_revenue_sum": 11420369.647875547,
     "cb_remittance_share": 0.006587976182434931,
     "bank_failures": 4
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 38730.3233280088,
     "budget_revenue_sum": 6052347.613258271,
     "cb_remittance_share": 0.006399223211034041,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1146961.3587484693,
     "budget_revenue_sum": 19626427.52906362,
     "cb_remittance_share": 0.05843963997268488,
     "bank_failures": 6
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 887.841060671011,
     "budget_revenue_sum": 3715328.65937889,
     "cb_remittance_share": 0.00023896703147102894,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 21560.80172266196,
     "budget_revenue_sum": 5725038.853492668,
     "cb_remittance_share": 0.0037660533446875013,
     "bank_failures": 8
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 566395.521385119,
     "budget_revenue_sum": 11567402.501878882,
     "cb_remittance_share": 0.04896479752417363,
     "bank_failures": 7
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 37077.7900188299,
     "budget_revenue_sum": 20831004.884472568,
     "cb_remittance_share": 0.0017799328560701212,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 45967.93403863442,
     "budget_revenue_sum": 7165394.931257757,
     "cb_remittance_share": 0.006415268729725909,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 837844.5787754,
     "budget_revenue_sum": 48394066.26975226,
     "cb_remittance_share": 0.017312960934201926,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3499964.3718201662,
     "budget_revenue_sum": 87119464.16124506,
     "cb_remittance_share": 0.04017431013283389,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 755.5609544092999,
     "budget_revenue_sum": 3322681.144564349,
     "cb_remittance_share": 0.00022739496254262602,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 106529.0083137,
     "budget_revenue_sum": 6757538.07360314,
     "cb_remittance_share": 0.01576447030758621,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 568.644181595,
     "budget_revenue_sum": 1809052.019519348,
     "cb_remittance_share": 0.0003143326866554587,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 49494.6645924306,
     "budget_revenue_sum": 4046403.920322991,
     "cb_remittance_share": 0.012231765678123367,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3773989.874990429,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4301.8770229903,
     "budget_revenue_sum": 9503477.43343763,
     "cb_remittance_share": 0.00045266346483386244,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 81021.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 499.9171134969,
     "budget_revenue_sum": 1352110.395615548,
     "cb_remittance_share": 0.00036973098876982814,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 281.7882772788,
     "budget_revenue_sum": 1620757.681188271,
     "cb_remittance_share": 0.00017386206497704506,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2422.4394373393,
     "budget_revenue_sum": 2963225.767183619,
     "cb_remittance_share": 0.0008175008007039889,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 887.841060671011,
     "budget_revenue_sum": 1448041.35959889,
     "cb_remittance_share": 0.0006131323907191052,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6411.81296526196,
     "budget_revenue_sum": 1414341.705362668,
     "cb_remittance_share": 0.004533425650216425,
     "bank_failures": 7
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 12790.999238219,
     "budget_revenue_sum": 2537108.278303881,
     "cb_remittance_share": 0.0050415661592378294,
     "bank_failures": 7
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7458.1510935719,
     "budget_revenue_sum": 3840912.705202569,
     "cb_remittance_share": 0.0019417653214221016,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 40719.68027995442,
     "budget_revenue_sum": 2166328.6484887577,
     "cb_remittance_share": 0.018796631022887814,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2596.26782659,
     "budget_revenue_sum": 9559841.099552259,
     "cb_remittance_share": 0.0002715806465351812,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2714.772904166,
     "budget_revenue_sum": 14744743.82584506,
     "cb_remittance_share": 0.00018411801088110183,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 755.5609544092999,
     "budget_revenue_sum": 949530.040934349,
     "cb_remittance_share": 0.0007957209586184539,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1183421.12053114,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 568.644181595,
     "budget_revenue_sum": 478548.814539348,
     "cb_remittance_share": 0.0011882678721968582,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1986.7428400006,
     "budget_revenue_sum": 1468649.707272991,
     "cb_remittance_share": 0.0013527683491590457,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1071663.271690429,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1898.7207421903,
     "budget_revenue_sum": 1588756.37398763,
     "cb_remittance_share": 0.0011950987409257018,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.83% [1.86% to 3.59%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "13 [5 to 21]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 11]; 97.82% [95.64% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.51% [1.09% to 5.50%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.46% [-1.92% to 4.93%]; 2.02% [-3.22% to 7.50%]; -0.23% [-2.35% to 7.34%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.10% [-3.70% to 2.92%]",
   "verdict": "FAIL"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.58% [13.37% to 21.59%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.90% [0.91% to 5.06%]; 0.08% [-1.71% to 0.72%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.13% [-4.04% to -0.68%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.41% [-0.64% to 3.82%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.22% [-4.16% to 1.44%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m594 [484 to 660])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,771,988 [3,997,257 to 8,873,521]",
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
   "value": "4,912,754 [2,301,055 to 7,383,250]",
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
   "value": "16,140 [8,343 to 28,077]",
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
   "value": "159,928 [98,755 to 803,864]",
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
   "value": "81,021 [38,160 to 392,442]",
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
