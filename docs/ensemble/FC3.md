# Ensemble baseline: 0.9.236

The ensemble on the model of **0.9.236**: classes snapshot of commit d85f3f734 (2026-11-30T19:30Z), label FC3, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.236.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.59% [1.85% to 3.72%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (15/16 in band) | 2.76% [2.37% to 3.04%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.49% [1.65% to 6.40%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 27]; 0 [0 to 12] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 24 [12 to 32] | < 12 in every seed* | FAIL | 23 [12 to 36] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 12]; 99.00% [93.56% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 3]; 99.19% [94.04% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.24% [4.73% to 7.70%]; 1.57% [0.00% to 6.02%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.68% [1.91% to 3.86%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.80% [1.34% to 5.54%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 3.06% [0.22% to 5.64%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.69% [1.83% to 7.36%]; 1.92% [1.35% to 2.82%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.80% [1.34% to 5.54%]; longest spell 87 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.99% [0.44% to 8.57%]; 17.60% [12.84% to 34.92%]; 10.43% [6.22% to 13.32%]; 11.67% [8.28% to 22.18%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.27% [7.08% to 11.50%]; 10.61% [7.49% to 11.75%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 104.83% [44.63% to 297.86%]; 34.53% [-6.25% to 113.79%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.78% [0.59% to 10.53%]; 5.39% [0.64% to 10.09%]; 13.76% [-9.44% to 54.26%]; 60.38% [4.50% to 117.08%]; 34.00% [-16.61% to 138.52%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.36% [-1.03% to 4.53%]; 3.41% [0.80% to 5.84%]; 0.33% [-6.19% to 7.14%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.36% [-1.09% to 4.53%]; 2.70% [0.06% to 5.90%]; 0.08% [-6.19% to 7.64%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.10% [-6.61% to 3.24%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (13/16 below) | -1.63% [-6.86% to 3.20%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.97% [1.02% to 10.32%]; 6.39% [2.60% to 8.30%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.44% [-10.90% to 2.26%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 104.59% [1.46% to 213.56%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.99% [13.17% to 21.73%] | median ≥ 2.00%* | PASS | 17.78% [12.73% to 21.14%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.95% [0.43% to 5.82%]; 0.17% [-2.02% to 1.90%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.48% [0.21% to 4.55%]; -0.21% [-1.16% to 0.76%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.21% [6.32% to 28.13%]; 1.53% [0.28% to 16.37%]; -26.39% [-30.17% to -6.62%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.96% [-4.46% to -1.02%] | median ≤ -0.50%* | PASS | -2.91% [-4.51% to -1.47%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.44% [-0.36% to 6.51%] | median ≥ +0.50%* | FAIL | 0.33% [-0.54% to 1.70%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.80% [-6.48% to 0.35%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.81% [-4.74% to -1.69%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.04% [0.63% to 2.27%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -22.85% [-40.10% to -3.21%]; -7.34% [-54.71% to 21.84%]; -41.19% [-50.91% to -21.41%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m600 [486 to 960]) | ≥ baseline 16 - 2* | PASS | 16/16 (m575 [473 to 1,168]) | PASS |
| AUTO2 | T2 | info | final population | 7,087,680 [5,218,108 to 10,152,588] | ≥ 75.00% of baseline 6,827,312* | PASS | 6,827,312 [2,949,579 to 10,462,039] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.40%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.31%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 51 total; 13/16 runs with failures (16/16 runs observed) | - | info | 61 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,384,918 [3,402,932 to 9,673,737] | ≥ 75.00% of baseline 4,901,198* | PASS | 4,901,198 [1,679,447 to 9,923,052] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.35% [79.23% to 157.51%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 1.11%] (16/16 runs observed) | - | info | 0.10% [0.00% to 1.12%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 13/16 runs with failures (16/16 runs observed) | - | info | 36 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 15,124 [8,421 to 20,182] | ≥ 75.00% of baseline 15,933* | PASS | 15,933 [8,417 to 23,069] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 108.27% [43.83% to 223.77%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.49% [0.00% to 3.89%] (16/16 runs observed) | - | info | 0.54% [0.00% to 12.56%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 15 total; 11/16 runs with failures (16/16 runs observed) | - | info | 18 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 175,006 [30,438 to 376,349] | ≥ 75.00% of baseline 160,302* | PASS | 160,302 [9,127 to 419,135] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 99.38% [89.91% to 148.38%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.56% [0.02% to 16.04%] (16/16 runs observed) | - | info | 0.82% [0.00% to 9.34%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 13/16 runs with failures (16/16 runs observed) | - | info | 30 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 81,414 [8,823 to 172,338] | ≥ 75.00% of baseline 71,072* | PASS | 71,072 [8,677 to 189,800] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 77.15% [45.53% to 117.22%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.18% [0.00% to 69.27%] (16/16 runs observed) | - | info | 0.18% [0.00% to 12.42%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 29 total; 13/16 runs with failures (16/16 runs observed) | - | info | 29 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) PASS -> FAIL
time per run (median s): AUTO2 442.2, ZERO_SLACK 405.2, ZERO_HOT 35.0, SHOCK 95.3, HIGH 82.2; total 280.9 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7087679.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 14137658.083932986,
     "budget_revenue_sum": 5675697765.5515375,
     "cb_remittance_share": 0.0024909110153364827,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 21887434.848817296,
     "budget_revenue_sum": 8647691393.411034,
     "cb_remittance_share": 0.0025310147937857804,
     "bank_failures": 7
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2225922.81620261,
     "budget_revenue_sum": 34953326660.73667,
     "cb_remittance_share": 6.368271717904909e-05,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1740334.2033413653,
     "budget_revenue_sum": 6579392726.073591,
     "cb_remittance_share": 0.00026451289287604985,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8698415.405691162,
     "budget_revenue_sum": 4634885717.9187155,
     "cb_remittance_share": 0.0018767270511250414,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2254592.5901801437,
     "budget_revenue_sum": 10943149896.823467,
     "cb_remittance_share": 0.0002060277535661462,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1397202.0040116734,
     "budget_revenue_sum": 5196494870.1709175,
     "cb_remittance_share": 0.00026887393116308765,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2145215.2600672506,
     "budget_revenue_sum": 8866188724.744259,
     "cb_remittance_share": 0.00024195461281804922,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 65029.957182280996,
     "budget_revenue_sum": 5554667159.234625,
     "cb_remittance_share": 1.170726441712512e-05,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4200106.368724331,
     "budget_revenue_sum": 17848437584.417965,
     "cb_remittance_share": 0.00023532067436485906,
     "bank_failures": 12
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 139467864.27026096,
     "budget_revenue_sum": 44605819157.29931,
     "cb_remittance_share": 0.003126674207650739,
     "bank_failures": 6
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 470698.7238224,
     "budget_revenue_sum": 5517862409.808761,
     "cb_remittance_share": 8.530454166194289e-05,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 86789.83879758,
     "budget_revenue_sum": 11028313561.615402,
     "cb_remittance_share": 7.869728976482531e-06,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 138326.2245010192,
     "budget_revenue_sum": 9129081712.97986,
     "cb_remittance_share": 1.515226052849817e-05,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 22529003.51602447,
     "budget_revenue_sum": 12678600959.797852,
     "cb_remittance_share": 0.0017769313497176013,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 14656259.31042645,
     "budget_revenue_sum": 3620152780.9321685,
     "cb_remittance_share": 0.004048519550783309,
     "bank_failures": 3
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5384917.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 13760296.019287987,
     "budget_revenue_sum": 2497113357.3315372,
     "cb_remittance_share": 0.005510481123689355,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 19878136.678375296,
     "budget_revenue_sum": 3608050055.441033,
     "cb_remittance_share": 0.005509384951131305,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2225922.81620261,
     "budget_revenue_sum": 12279755438.296669,
     "cb_remittance_share": 0.00018126768300781148,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1740334.2033413653,
     "budget_revenue_sum": 2659417127.7935915,
     "cb_remittance_share": 0.0006544043749862018,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8698415.405691162,
     "budget_revenue_sum": 2282019738.3287153,
     "cb_remittance_share": 0.003811717865359757,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2254592.5901801437,
     "budget_revenue_sum": 4221756927.6634674,
     "cb_remittance_share": 0.0005340413076382275,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1397202.0040116734,
     "budget_revenue_sum": 1535384812.3009174,
     "cb_remittance_share": 0.0009100011885084598,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2145215.2600672506,
     "budget_revenue_sum": 3253811641.9142594,
     "cb_remittance_share": 0.0006592930065260915,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 198873.468208539,
     "budget_revenue_sum": 2449057634.8846245,
     "cb_remittance_share": 8.120407840785992e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4200106.368724331,
     "budget_revenue_sum": 6910648059.417965,
     "cb_remittance_share": 0.0006077731542124107,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 143686584.31955934,
     "budget_revenue_sum": 32506857218.699314,
     "cb_remittance_share": 0.004420193048896304,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 470698.7238224,
     "budget_revenue_sum": 2104477283.3087611,
     "cb_remittance_share": 0.00022366538596337075,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 319613.52408058,
     "budget_revenue_sum": 3534533048.165403,
     "cb_remittance_share": 9.042595435526489e-05,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 138326.2245010192,
     "budget_revenue_sum": 3603056357.38986,
     "cb_remittance_share": 3.839135744222053e-05,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 22532042.216768853,
     "budget_revenue_sum": 4766296566.167852,
     "cb_remittance_share": 0.0047273689129429955,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 14370241.79953245,
     "budget_revenue_sum": 1290968792.7481685,
     "cb_remittance_share": 0.011131362648156343,
     "bank_failures": 3
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 15124.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 97.59049502,
     "budget_revenue_sum": 76707.651862008,
     "cb_remittance_share": 0.001272239374444141,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1170.1832218905,
     "budget_revenue_sum": 95651.161699171,
     "cb_remittance_share": 0.012233863145026933,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3424.1980101621,
     "budget_revenue_sum": 515711.150229999,
     "cb_remittance_share": 0.006639759502261997,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1449.932352277,
     "budget_revenue_sum": 126120.52489816,
     "cb_remittance_share": 0.011496402773837119,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3459.362174479,
     "budget_revenue_sum": 179535.597658338,
     "cb_remittance_share": 0.01926839144770764,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5418.8962905692,
     "budget_revenue_sum": 139188.081037141,
     "cb_remittance_share": 0.038932186220192365,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 136.0300874373,
     "budget_revenue_sum": 252994.684931709,
     "cb_remittance_share": 0.0005376796254593992,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 641.7992346508,
     "budget_revenue_sum": 197401.32628707,
     "cb_remittance_share": 0.0032512407425138896,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1930.08254555,
     "budget_revenue_sum": 208292.735672408,
     "cb_remittance_share": 0.009266201912031794,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 66.326894443,
     "budget_revenue_sum": 247986.424787001,
     "cb_remittance_share": 0.0002674617955396917,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 151882.106675749,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 418617.91715984,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 121406.215078178,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1572.5646811889999,
     "budget_revenue_sum": 146357.193832651,
     "cb_remittance_share": 0.010744703693807598,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 161.4695153179,
     "budget_revenue_sum": 359628.819146079,
     "cb_remittance_share": 0.00044898936548328205,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 944.073760956,
     "budget_revenue_sum": 143141.36333689,
     "cb_remittance_share": 0.006595394503362928,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 175005.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2831.6014819859,
     "budget_revenue_sum": 2510292.931939288,
     "cb_remittance_share": 0.0011279964365745914,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 23259.724428696,
     "budget_revenue_sum": 8406752.85205309,
     "cb_remittance_share": 0.002766790559688635,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 741469.81274804,
     "budget_revenue_sum": 54021421.2719892,
     "cb_remittance_share": 0.013725477695502647,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7983.8044221653,
     "budget_revenue_sum": 4626238.39289156,
     "cb_remittance_share": 0.0017257658910169445,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 431675.9426697872,
     "budget_revenue_sum": 8574499.737945238,
     "cb_remittance_share": 0.05034415486182433,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 19077.0164920437,
     "budget_revenue_sum": 6887069.359977241,
     "cb_remittance_share": 0.0027699759498438885,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3333.9993547734002,
     "budget_revenue_sum": 1647094.154028409,
     "cb_remittance_share": 0.0020241704741767274,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 688639.0486179207,
     "budget_revenue_sum": 9053782.62207952,
     "cb_remittance_share": 0.07606092142509939,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 111531.311506245,
     "budget_revenue_sum": 6058360.629874408,
     "cb_remittance_share": 0.018409487041143188,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1281271.139566381,
     "budget_revenue_sum": 31551101.449535,
     "cb_remittance_share": 0.04060939494032353,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 167223.862622579,
     "budget_revenue_sum": 1042402.194962449,
     "cb_remittance_share": 0.16042163325318304,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7217.6388009,
     "budget_revenue_sum": 7637530.57741604,
     "cb_remittance_share": 0.0009450225734273787,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 378.95415758,
     "budget_revenue_sum": 2330443.198712678,
     "cb_remittance_share": 0.0001626103385782292,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 90384.7789883092,
     "budget_revenue_sum": 10747979.01806035,
     "cb_remittance_share": 0.008409467383257008,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2677515.077754872,
     "budget_revenue_sum": 29535358.27959238,
     "cb_remittance_share": 0.09065456570421615,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 794.36543123,
     "budget_revenue_sum": 681074.49817839,
     "cb_remittance_share": 0.0011663414697725715,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 81413.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2831.6014819859,
     "budget_revenue_sum": 919407.087589288,
     "cb_remittance_share": 0.003079812544637263,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7959.497456896,
     "budget_revenue_sum": 1237017.658113091,
     "cb_remittance_share": 0.00643442509061445,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3543.1749454,
     "budget_revenue_sum": 8883014.860409198,
     "cb_remittance_share": 0.00039887076640968074,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7584.2730195653,
     "budget_revenue_sum": 903276.82444156,
     "cb_remittance_share": 0.008396399436301475,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1419.0698076472,
     "budget_revenue_sum": 2044988.645677238,
     "cb_remittance_share": 0.0006939255191694461,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6102.4100291437,
     "budget_revenue_sum": 1542084.601417241,
     "cb_remittance_share": 0.003957247237625826,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3333.9993547734002,
     "budget_revenue_sum": 757320.533837409,
     "cb_remittance_share": 0.004402362283615546,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1749.0074006507,
     "budget_revenue_sum": 1694089.58159952,
     "cb_remittance_share": 0.0010324173052285274,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 93.230897245,
     "budget_revenue_sum": 1006140.786634408,
     "cb_remittance_share": 9.266188040826978e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1154.163250381,
     "budget_revenue_sum": 5111299.015935001,
     "cb_remittance_share": 0.00022580624744957732,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 226363.825997579,
     "budget_revenue_sum": 326793.240312449,
     "cb_remittance_share": 0.692682093978294,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1299482.45629604,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 378.95415758,
     "budget_revenue_sum": 785354.169682678,
     "cb_remittance_share": 0.00048252644756838345,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8360.2075238092,
     "budget_revenue_sum": 3102174.169110351,
     "cb_remittance_share": 0.0026949510466095982,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 9555.730498372,
     "budget_revenue_sum": 7947480.7781923795,
     "cb_remittance_share": 0.0012023596866811688,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 794.36543123,
     "budget_revenue_sum": 329670.84430939,
     "cb_remittance_share": 0.0024095713798836962,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.59% [1.85% to 3.72%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "24 [12 to 32]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 12]; 99.00% [93.56% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.80% [1.34% to 5.54%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.36% [-1.03% to 4.53%]; 3.41% [0.80% to 5.84%]; 0.33% [-6.19% to 7.14%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.10% [-6.61% to 3.24%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.99% [13.17% to 21.73%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.95% [0.43% to 5.82%]; 0.17% [-2.02% to 1.90%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.96% [-4.46% to -1.02%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.44% [-0.36% to 6.51%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.80% [-6.48% to 0.35%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m600 [486 to 960])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,087,680 [5,218,108 to 10,152,588]",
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
   "value": "5,384,918 [3,402,932 to 9,673,737]",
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
   "value": "15,124 [8,421 to 20,182]",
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
   "value": "175,006 [30,438 to 376,349]",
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
   "value": "81,414 [8,823 to 172,338]",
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
