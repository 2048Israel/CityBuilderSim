# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 0bdf0f60d (2026-12-08T03:41Z), label MA3w, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.300.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.47% [1.81% to 3.20%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (13/16 in band) | 2.61% [1.82% to 3.17%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.86% [1.60% to 4.23%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 11 [0 to 22]; 1 [0 to 11] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [6 to 33] | < 12 in every seed* | FAIL | 18 [12 to 29] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 12]; 99.95% [93.17% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 10]; 100.00% [93.35% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.13% [4.33% to 6.02%]; 0.86% [0.00% to 8.89%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.56% [1.92% to 3.30%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.60% [0.57% to 4.50%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.16% [0.86% to 5.97%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.26% [1.08% to 5.98%]; 1.66% [0.83% to 2.48%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.60% [0.57% to 4.50%]; longest spell 71 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.39% [0.96% to 7.81%]; 15.45% [7.05% to 27.66%]; 9.06% [5.70% to 14.45%]; 10.58% [4.99% to 19.79%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 3.83% [0.02% to 11.42%]; 4.41% [0.04% to 11.50%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 88.21% [23.84% to 207.63%]; 45.32% [-10.39% to 155.64%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.36% [0.95% to 10.06%]; 1.68% [-2.45% to 4.50%]; 10.76% [-0.10% to 56.69%]; 22.73% [-10.41% to 97.77%]; 8.89% [-30.33% to 121.64%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.05% [-0.01% to 4.83%]; 1.01% [-1.95% to 3.92%]; -3.89% [-7.48% to 2.60%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 0.72% [-2.03% to 5.05%]; 0.77% [-2.09% to 6.92%]; -1.85% [-7.08% to 5.35%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.74% [-5.66% to 4.46%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (13/16 below) | -0.49% [-2.95% to 1.52%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.70% [1.29% to 10.64%]; 6.48% [-1.10% to 9.42%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -0.54% [-5.94% to 3.02%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 40.42% [17.09% to 143.76%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 21.11% [18.39% to 23.36%] | median ≥ 2.00%* | PASS | 19.26% [17.29% to 22.62%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.67% [-1.55% to 4.09%]; 0.04% [-0.83% to 1.35%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.88% [-1.57% to 2.79%]; -0.11% [-2.12% to 0.85%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 24.12% [5.19% to 29.02%]; 0.91% [-1.07% to 2.30%]; -26.95% [-30.72% to -20.91%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.42% [-4.77% to -1.85%] | median ≤ -0.50%* | PASS | -3.75% [-4.87% to -3.16%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.39% [-1.17% to 3.20%] | median ≥ +0.50%* | FAIL | 1.80% [-1.45% to 7.62%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.90% [-6.37% to -0.94%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.18% [-5.35% to -2.44%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.12% [0.42% to 1.98%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -20.81% [-45.14% to -10.35%]; 4.29% [-40.54% to 44.35%]; -47.81% [-58.64% to -31.15%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 14/16 (m838 [683 to 1,649]) | ≥ baseline 15 - 2* | PASS | 15/16 (m773 [640 to 1,296]) | PASS |
| AUTO2 | T2 | info | final population | 4,664,710 [13,418 to 6,953,991] | ≥ 75.00% of baseline 4,522,988* | PASS | 4,522,988 [30,891 to 5,794,602] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 31.02%] (16/16 runs observed) | - | info | 0.05% [0.00% to 21.60%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 56 total; 16/16 runs with failures (16/16 runs observed) | - | info | 40 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,778,391 [6,639 to 4,192,150] | ≥ 75.00% of baseline 2,239,528* | PASS | 2,239,528 [12,657 to 4,072,382] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 107.16% [91.09% to 121.82%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.14% [0.00% to 23.20%] (16/16 runs observed) | - | info | 0.07% [0.00% to 15.02%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 16/16 runs with failures (16/16 runs observed) | - | info | 34 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 4,978 [3,129 to 9,603] | ≥ 75.00% of baseline 6,310* | PASS | 6,310 [3,556 to 7,746] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 121.40% [60.50% to 160.08%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.24% [0.00% to 1.31%] (16/16 runs observed) | - | info | 0.00% [0.00% to 0.68%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 14/16 runs with failures (16/16 runs observed) | - | info | 23 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 44,191 [5,936 to 128,904] | ≥ 75.00% of baseline 41,585* | PASS | 41,585 [6,567 to 125,845] | FAIL |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 108.88% [82.34% to 133.36%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.28% [0.02% to 9.08%] (16/16 runs observed) | - | info | 0.13% [0.00% to 7.10%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 16/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 23,119 [5,990 to 59,428] | ≥ 75.00% of baseline 22,032* | PASS | 22,032 [5,871 to 46,267] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 92.89% [67.27% to 126.65%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.65% [0.04% to 16.45%] (16/16 runs observed) | - | info | 0.31% [0.00% to 13.23%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 32 total; 16/16 runs with failures (16/16 runs observed) | - | info | 27 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) PASS -> FAIL
changed verdict ZERO_HOT H2 (info) VACUOUS -> PASS
changed verdict HIGH R2 (info) PASS -> FAIL
changed verdict SHOCK T2 (info) FAIL -> PASS
time per run (median s): AUTO2 385.6, ZERO_SLACK 318.1, ZERO_HOT 36.4, SHOCK 103.3, HIGH 80.2; total 242.3 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4664709.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1102096.2000620675,
     "budget_revenue_sum": 4093964.072742638,
     "cb_remittance_share": 0.2692002617706776,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 373731.89883764193,
     "budget_revenue_sum": 373089615.0801548,
     "cb_remittance_share": 0.0010017215267633466,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7945730.466752183,
     "budget_revenue_sum": 6910526233.565574,
     "cb_remittance_share": 0.0011498010713219566,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1466876.26092186,
     "budget_revenue_sum": 3689880563.291738,
     "cb_remittance_share": 0.00039754030943843385,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6870050.79046858,
     "budget_revenue_sum": 2836179652.0103817,
     "cb_remittance_share": 0.0024222904164758574,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4306.1969596868,
     "budget_revenue_sum": 6458937799.170423,
     "cb_remittance_share": 6.667035809262449e-07,
     "bank_failures": 6
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5520632.704484485,
     "budget_revenue_sum": 3188836292.14709,
     "cb_remittance_share": 0.0017312374166336907,
     "bank_failures": 11
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 536709.4930482794,
     "budget_revenue_sum": 5286097503.65124,
     "cb_remittance_share": 0.00010153227266004092,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4774166.47904313,
     "budget_revenue_sum": 11806077343.327694,
     "cb_remittance_share": 0.00040438211102702043,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 54448.8980608445,
     "budget_revenue_sum": 2597260589.6734576,
     "cb_remittance_share": 2.0963971916152674e-05,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3252.8504800718,
     "budget_revenue_sum": 12305687349.559013,
     "cb_remittance_share": 2.6433716278257054e-07,
     "bank_failures": 5
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1484099.083168782,
     "budget_revenue_sum": 3565441326.7693863,
     "cb_remittance_share": 0.00041624554919082366,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1255.87825674,
     "budget_revenue_sum": 10598190130.311283,
     "cb_remittance_share": 1.184993136845256e-07,
     "bank_failures": 6
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9239636.337062277,
     "budget_revenue_sum": 2042050117.1296005,
     "cb_remittance_share": 0.004524686372560696,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2725295.219294658,
     "budget_revenue_sum": 2483158199.1300654,
     "cb_remittance_share": 0.0010975117172355032,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3066130.8370153746,
     "budget_revenue_sum": 9884837.326750759,
     "cb_remittance_share": 0.3101852600768334,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2778391.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 324203.2778327674,
     "budget_revenue_sum": 1397578.534748638,
     "cb_remittance_share": 0.23197499802118604,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 136734.5673421419,
     "budget_revenue_sum": 52650351.709554754,
     "cb_remittance_share": 0.0025970304642300786,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3250327.0001683426,
     "budget_revenue_sum": 1952415254.3855736,
     "cb_remittance_share": 0.001664772385314733,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1117565.57903636,
     "budget_revenue_sum": 1475456127.961738,
     "cb_remittance_share": 0.0007574373496148717,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6580134.876167454,
     "budget_revenue_sum": 980459406.4993817,
     "cb_remittance_share": 0.006711277216117569,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4306.1969596868,
     "budget_revenue_sum": 2853024314.600423,
     "cb_remittance_share": 1.5093446409305839e-06,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4662569.510934465,
     "budget_revenue_sum": 1047577449.36409,
     "cb_remittance_share": 0.004450811263419979,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1330303.3808373795,
     "budget_revenue_sum": 1426485126.4312398,
     "cb_remittance_share": 0.0009325743088296431,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1449669.2619816596,
     "budget_revenue_sum": 2645572842.827694,
     "cb_remittance_share": 0.000547960441124046,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 54448.8980608445,
     "budget_revenue_sum": 898931890.8094574,
     "cb_remittance_share": 6.057066015514827e-05,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3252.8504800718,
     "budget_revenue_sum": 4980269756.569014,
     "cb_remittance_share": 6.531474476420209e-07,
     "bank_failures": 5
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1537380.513908652,
     "budget_revenue_sum": 1463750707.3693862,
     "cb_remittance_share": 0.0010503021492447927,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 429259.02768474,
     "budget_revenue_sum": 4251203057.6912823,
     "cb_remittance_share": 0.0001009735413386392,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4070786.838937676,
     "budget_revenue_sum": 560352750.5736004,
     "cb_remittance_share": 0.007264686101336433,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2723496.34746548,
     "budget_revenue_sum": 1175185427.4260657,
     "cb_remittance_share": 0.0023175035053239063,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 427075.2513607745,
     "budget_revenue_sum": 4034623.347610759,
     "cb_remittance_share": 0.10585257025632437,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 4978.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 485.1358169295,
     "budget_revenue_sum": 64634.356300038,
     "cb_remittance_share": 0.007505850521315005,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 515.9764239374,
     "budget_revenue_sum": 56835.745395951,
     "cb_remittance_share": 0.009078378762217454,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 224.187115161,
     "budget_revenue_sum": 121007.336630458,
     "cb_remittance_share": 0.0018526737419702144,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 101701.565486659,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 111.36590036202,
     "budget_revenue_sum": 78368.368502638,
     "cb_remittance_share": 0.0014210567667779284,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 37.5056562,
     "budget_revenue_sum": 74363.418656151,
     "cb_remittance_share": 0.0005043562665323712,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66888.357013328,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 111.36162473,
     "budget_revenue_sum": 56849.547116459,
     "cb_remittance_share": 0.0019588832344059033,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 491.183656661,
     "budget_revenue_sum": 60937.366217678,
     "cb_remittance_share": 0.008060467446302382,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 82496.326510631,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 763.355627778,
     "budget_revenue_sum": 58280.599134058,
     "cb_remittance_share": 0.013097937205863596,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 281.32443751752,
     "budget_revenue_sum": 97924.413922759,
     "cb_remittance_share": 0.002872873334114857,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 364.19134925584,
     "budget_revenue_sum": 70715.793175738,
     "cb_remittance_share": 0.005150070909206616,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 463.980728882,
     "budget_revenue_sum": 58182.528159951,
     "cb_remittance_share": 0.007974571465964135,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 95.1630457984,
     "budget_revenue_sum": 86321.574742258,
     "cb_remittance_share": 0.0011024248119029475,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 561.07194818598,
     "budget_revenue_sum": 77366.395759959,
     "cb_remittance_share": 0.007252140191806155,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 44191.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 14584.76926643743,
     "budget_revenue_sum": 182382.547632638,
     "cb_remittance_share": 0.07996800930654088,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 15222.1692231409,
     "budget_revenue_sum": 170167.930958751,
     "cb_remittance_share": 0.08945380682116173,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 15650.976761519,
     "budget_revenue_sum": 1844675.519465558,
     "cb_remittance_share": 0.008484406388205024,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1563.03550334,
     "budget_revenue_sum": 854547.257856159,
     "cb_remittance_share": 0.0018290802398234327,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 925.6145019852,
     "budget_revenue_sum": 749961.138031638,
     "cb_remittance_share": 0.0012342166214299919,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4325.417109394,
     "budget_revenue_sum": 1159880.403743251,
     "cb_remittance_share": 0.0037291923334808463,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 621.8337261651,
     "budget_revenue_sum": 442575.651663928,
     "cb_remittance_share": 0.0014050337469474993,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 106.39785424777,
     "budget_revenue_sum": 553456.846116959,
     "cb_remittance_share": 0.00019224236721300856,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2769.3182501876,
     "budget_revenue_sum": 669525.706257878,
     "cb_remittance_share": 0.00413623886925255,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1700.099925165,
     "budget_revenue_sum": 1549029.323942431,
     "cb_remittance_share": 0.0010975259789389135,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3252.8504800718,
     "budget_revenue_sum": 4730999.676505158,
     "cb_remittance_share": 0.0006875609178808308,
     "bank_failures": 5
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1402.009525962,
     "budget_revenue_sum": 1571363.534455259,
     "cb_remittance_share": 0.0008922248068127859,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1255.87825674,
     "budget_revenue_sum": 1058839.779402338,
     "cb_remittance_share": 0.0011860890393151648,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2904.225783076163,
     "budget_revenue_sum": 717250.1315674341,
     "cb_remittance_share": 0.004049111537601879,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 10219.58493307333,
     "budget_revenue_sum": 1627254.705091858,
     "cb_remittance_share": 0.006280261412730983,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 16224.1441599485,
     "budget_revenue_sum": 178658.765622759,
     "cb_remittance_share": 0.09081079287319187,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 23119.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 14370.76112726743,
     "budget_revenue_sum": 136333.718549638,
     "cb_remittance_share": 0.10540870798616964,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 18634.7512742309,
     "budget_revenue_sum": 140398.476962751,
     "cb_remittance_share": 0.1327275884849867,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2547.17597751,
     "budget_revenue_sum": 362734.256696558,
     "cb_remittance_share": 0.007022154457390598,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1563.03550334,
     "budget_revenue_sum": 297115.991931159,
     "cb_remittance_share": 0.005260691264649771,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 917.1636262102,
     "budget_revenue_sum": 309516.066424638,
     "cb_remittance_share": 0.0029632181514994606,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3077.619755561,
     "budget_revenue_sum": 407132.349614851,
     "cb_remittance_share": 0.007559261155426342,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 621.8337261651,
     "budget_revenue_sum": 264979.413612928,
     "cb_remittance_share": 0.002346724666971493,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 104.216535365,
     "budget_revenue_sum": 252529.534848959,
     "cb_remittance_share": 0.00041269048163943743,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2769.3182501876,
     "budget_revenue_sum": 260697.512248878,
     "cb_remittance_share": 0.010622726033318788,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1686.513857794,
     "budget_revenue_sum": 471639.910104431,
     "cb_remittance_share": 0.0035758506047984156,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4391.3658382058,
     "budget_revenue_sum": 445383.212141158,
     "cb_remittance_share": 0.009859747108775213,
     "bank_failures": 5
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1405.537832379,
     "budget_revenue_sum": 237352.923267259,
     "cb_remittance_share": 0.00592172117802976,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1255.87825674,
     "budget_revenue_sum": 560045.643692338,
     "cb_remittance_share": 0.002242456969150034,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2904.225783076163,
     "budget_revenue_sum": 250502.476118434,
     "cb_remittance_share": 0.01159360110158387,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 990.9150112670001,
     "budget_revenue_sum": 585842.994563758,
     "cb_remittance_share": 0.0016914344294666778,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 24840.0055276385,
     "budget_revenue_sum": 150981.905138759,
     "cb_remittance_share": 0.16452306324264118,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 14,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.47% [1.81% to 3.20%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [6 to 33]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 12]; 99.95% [93.17% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.60% [0.57% to 4.50%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.05% [-0.01% to 4.83%]; 1.01% [-1.95% to 3.92%]; -3.89% [-7.48% to 2.60%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.74% [-5.66% to 4.46%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "21.11% [18.39% to 23.36%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.67% [-1.55% to 4.09%]; 0.04% [-0.83% to 1.35%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.42% [-4.77% to -1.85%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.39% [-1.17% to 3.20%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.90% [-6.37% to -0.94%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "14/16 (m838 [683 to 1,649])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,664,710 [13,418 to 6,953,991]",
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
   "value": "2,778,391 [6,639 to 4,192,150]",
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
   "value": "4,978 [3,129 to 9,603]",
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
   "value": "44,191 [5,936 to 128,904]",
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
   "value": "23,119 [5,990 to 59,428]",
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
