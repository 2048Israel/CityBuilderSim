# Ensemble baseline: 0.9.304

The ensemble on the model of **0.9.304**: classes snapshot of commit ca296006e (2026-12-08T21:38Z), label PW8, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.303.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.68% [2.18% to 3.24%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (15/16 in band) | 2.54% [2.08% to 2.98%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.91% [1.14% to 3.89%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 4 [0 to 17]; 0 [0 to 12] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 18 [12 to 31] | < 12 in every seed* | FAIL | 23 [13 to 39] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 10]; 100.00% [87.66% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 16]; 100.00% [95.20% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.34% [4.83% to 5.98%]; 1.09% [0.00% to 6.85%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.75% [2.30% to 3.31%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.90% [1.52% to 5.55%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.71% [-0.02% to 5.10%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.16% [1.73% to 6.94%]; 2.13% [1.18% to 2.90%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.90% [1.52% to 5.55%]; longest spell 74 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 5.77% [1.34% to 8.99%]; 18.00% [6.45% to 23.00%]; 10.51% [5.90% to 14.16%]; 11.41% [6.36% to 15.93%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 4.39% [0.00% to 10.40%]; 3.98% [0.00% to 10.29%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 123.01% [41.41% to 265.77%]; 47.52% [-1.00% to 314.04%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.16% [0.25% to 7.49%]; 1.38% [-1.88% to 8.40%]; 19.22% [-6.36% to 68.69%]; 21.92% [-13.07% to 155.35%]; 16.67% [-14.31% to 191.23%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.81% [-0.66% to 5.47%]; 0.71% [-2.34% to 5.57%]; -3.17% [-6.95% to 6.67%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.48% [-1.41% to 5.32%]; 0.59% [-2.78% to 6.20%]; -4.10% [-7.52% to 6.53%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.78% [-3.32% to 1.86%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -1.14% [-4.43% to 3.77%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.14% [2.04% to 7.59%]; 6.48% [2.27% to 8.56%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.15% [-8.11% to 2.49%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 38.81% [-16.38% to 227.81%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.49% [16.30% to 23.19%] | median ≥ 2.00%* | PASS | 20.89% [16.63% to 23.49%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.62% [-0.89% to 3.60%]; 0.04% [-1.49% to 1.50%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.51% [-1.21% to 5.22%]; -0.21% [-0.68% to 1.07%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 19.54% [0.18% to 27.78%]; 1.70% [0.25% to 3.01%]; -26.62% [-29.93% to -24.12%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.59% [-4.46% to -2.67%] | median ≤ -0.50%* | PASS | -3.33% [-5.48% to 0.04%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.58% [-1.11% to 3.50%] | median ≥ +0.50%* | PASS | 0.56% [-3.68% to 5.89%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.24% [-4.88% to -1.43%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.80% [-4.95% to 2.53%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.91% [0.53% to 1.81%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -20.33% [-34.31% to -9.21%]; -19.72% [-36.22% to 65.69%]; -46.95% [-57.80% to -36.56%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m977 [656 to 2,163]) | ≥ baseline 15 - 2* | PASS | 15/16 (m734 [684 to 1,145]) | PASS |
| AUTO2 | T2 | info | final population | 4,137,795 [329,123 to 8,833,676] | ≥ 75.00% of baseline 5,140,877* | PASS | 5,140,877 [17,570 to 7,098,691] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 1.42%] (16/16 runs observed) | - | info | 0.03% [0.00% to 35.56%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 44 total; 16/16 runs with failures (16/16 runs observed) | - | info | 96 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,207,606 [22,087 to 4,520,614] | ≥ 75.00% of baseline 3,085,387* | FAIL | 3,085,387 [10,396 to 5,571,254] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.17% [68.93% to 155.21%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.12% [0.00% to 6.97%] (16/16 runs observed) | - | info | 0.08% [0.00% to 23.60%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 37 total; 16/16 runs with failures (16/16 runs observed) | - | info | 58 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,399 [3,916 to 7,241] | ≥ 75.00% of baseline 4,002* | PASS | 4,002 [2,797 to 7,966] | FAIL |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 103.97% [63.28% to 175.83%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.28% [0.00% to 2.47%] (16/16 runs observed) | - | info | 0.44% [0.00% to 1.69%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 24 total; 16/16 runs with failures (16/16 runs observed) | - | info | 27 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 26,336 [6,479 to 198,509] | ≥ 75.00% of baseline 68,319* | FAIL | 68,319 [5,664 to 156,909] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 111.02% [54.92% to 166.72%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.19% [0.00% to 6.49%] (16/16 runs observed) | - | info | 0.20% [0.00% to 6.21%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 16/16 runs with failures (16/16 runs observed) | - | info | 35 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 18,910 [6,539 to 72,974] | ≥ 75.00% of baseline 26,790* | FAIL | 26,790 [5,648 to 63,649] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 93.61% [72.31% to 173.39%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.41% [0.00% to 10.14%] (16/16 runs observed) | - | info | 0.35% [0.00% to 10.51%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 27 total; 16/16 runs with failures (16/16 runs observed) | - | info | 34 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 21/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) FAIL -> PASS
changed verdict ZERO_SLACK T2 (info) PASS -> FAIL
changed verdict ZERO_HOT T2 (info) FAIL -> PASS
changed verdict SHOCK T2 (info) PASS -> FAIL
changed verdict HIGH T2 (info) PASS -> FAIL
time per run (median s): AUTO2 335.1, ZERO_SLACK 313.9, ZERO_HOT 34.5, SHOCK 97.3, HIGH 84.5; total 232.4 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4137795.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 339543.46324535087,
     "budget_revenue_sum": 3390316290.05312,
     "cb_remittance_share": 0.00010015096946604673,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2029662.9553827445,
     "budget_revenue_sum": 142601976.0633585,
     "cb_remittance_share": 0.014233063323617333,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 149055.9115573775,
     "budget_revenue_sum": 1036233380.3023351,
     "cb_remittance_share": 0.00014384395869769068,
     "bank_failures": 7
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 13656.252797,
     "budget_revenue_sum": 18153017555.484497,
     "cb_remittance_share": 7.52285550061295e-07,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4382858.650337716,
     "budget_revenue_sum": 5798817335.647769,
     "cb_remittance_share": 0.0007558194018967351,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5015949.604262196,
     "budget_revenue_sum": 9977964633.6299,
     "cb_remittance_share": 0.0005027026842083962,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 909793.5839949,
     "budget_revenue_sum": 1013212032.0826917,
     "cb_remittance_share": 0.000897930102670404,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 31945.128391953,
     "budget_revenue_sum": 11094967259.410446,
     "cb_remittance_share": 2.879244944581339e-06,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1095.2400046980001,
     "budget_revenue_sum": 1159322345.9760654,
     "cb_remittance_share": 9.447243111456524e-07,
     "bank_failures": 5
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 684094.276734246,
     "budget_revenue_sum": 6339118866.051706,
     "cb_remittance_share": 0.0001079163036992129,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2771728.571302054,
     "budget_revenue_sum": 7194398225.72959,
     "cb_remittance_share": 0.00038526204476552596,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1962333.424631,
     "budget_revenue_sum": 2974943370.244551,
     "cb_remittance_share": 0.0006596204298402121,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4749629.038436702,
     "budget_revenue_sum": 4767302300.821698,
     "cb_remittance_share": 0.0009962928169287798,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2767743.813723898,
     "budget_revenue_sum": 800386395.0156586,
     "cb_remittance_share": 0.0034580095700774004,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2633962.4983955496,
     "budget_revenue_sum": 2053308032.454108,
     "cb_remittance_share": 0.001282789750375371,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1915581.3717413084,
     "budget_revenue_sum": 2577276374.468501,
     "cb_remittance_share": 0.0007432580342247343,
     "bank_failures": 3
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2207605.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 166358.93178505087,
     "budget_revenue_sum": 781492789.2401203,
     "cb_remittance_share": 0.00021287327800786101,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 289442.6933394946,
     "budget_revenue_sum": 4153477.863848481,
     "cb_remittance_share": 0.06968682699835221,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 149026.7150876775,
     "budget_revenue_sum": 434258631.5853352,
     "cb_remittance_share": 0.0003431750211702875,
     "bank_failures": 7
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 13656.252797,
     "budget_revenue_sum": 4844328945.104497,
     "cb_remittance_share": 2.819018475366028e-06,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4382858.650337716,
     "budget_revenue_sum": 2475880468.5377693,
     "cb_remittance_share": 0.0017702222324675427,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 914638.2908321959,
     "budget_revenue_sum": 3976170392.6099,
     "cb_remittance_share": 0.0002300299535784835,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 395999.89598696,
     "budget_revenue_sum": 310982206.58569163,
     "cb_remittance_share": 0.0012733844175031332,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1800528.740292753,
     "budget_revenue_sum": 1976459722.830447,
     "cb_remittance_share": 0.0009109868111626647,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 50404.93790835,
     "budget_revenue_sum": 436108619.1800655,
     "cb_remittance_share": 0.0001155788619888254,
     "bank_failures": 5
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 684094.276734246,
     "budget_revenue_sum": 2501376399.881706,
     "cb_remittance_share": 0.0002734871396270461,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1613304.935058254,
     "budget_revenue_sum": 1232772219.6595902,
     "cb_remittance_share": 0.0013086804758658025,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1071838.313534,
     "budget_revenue_sum": 874069098.734551,
     "cb_remittance_share": 0.0012262626777285377,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3654934.867918612,
     "budget_revenue_sum": 1047734290.7986977,
     "cb_remittance_share": 0.003488417721951642,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 336568.65890609595,
     "budget_revenue_sum": 115115570.92625858,
     "cb_remittance_share": 0.0029237457295998395,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1795537.3239747495,
     "budget_revenue_sum": 855416198.884108,
     "cb_remittance_share": 0.002099021887026492,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1603681.6563563084,
     "budget_revenue_sum": 608602463.7385013,
     "cb_remittance_share": 0.002635023273657603,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5399.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 619.30117165344,
     "budget_revenue_sum": 64692.667264368,
     "cb_remittance_share": 0.00957297322620278,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1352.5299958580001,
     "budget_revenue_sum": 54975.467299181,
     "cb_remittance_share": 0.02460242836131653,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 246.2103724054,
     "budget_revenue_sum": 88948.268331998,
     "cb_remittance_share": 0.002768017601943904,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 80171.590230859,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 55.176579767,
     "budget_revenue_sum": 81940.219223668,
     "cb_remittance_share": 0.0006733760330368086,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 151.3901774854,
     "budget_revenue_sum": 66841.924352881,
     "cb_remittance_share": 0.0022648985490926372,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 57.8839804159,
     "budget_revenue_sum": 114407.056244618,
     "cb_remittance_share": 0.0005059476427060242,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 60856.483851359,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 170.127795738,
     "budget_revenue_sum": 59142.541888808,
     "cb_remittance_share": 0.002876572265998506,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 148.6025765281,
     "budget_revenue_sum": 125186.551398891,
     "cb_remittance_share": 0.001187049046942725,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 464.87075469783,
     "budget_revenue_sum": 43889.165740498,
     "cb_remittance_share": 0.010591925065207567,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 114.900757201,
     "budget_revenue_sum": 86343.985948859,
     "cb_remittance_share": 0.001330732603299725,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 360.8105634387,
     "budget_revenue_sum": 71648.204957768,
     "cb_remittance_share": 0.005035863266237788,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 370.634669456114,
     "budget_revenue_sum": 68795.790033281,
     "cb_remittance_share": 0.005387461489675661,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 355.2170801916,
     "budget_revenue_sum": 117916.645985498,
     "cb_remittance_share": 0.00301244219781562,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1524.045716354,
     "budget_revenue_sum": 61785.120466359,
     "cb_remittance_share": 0.02466687294368582,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 26336.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1263.648527445864,
     "budget_revenue_sum": 286921.690312268,
     "cb_remittance_share": 0.004404158242866151,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 11940.3343746146,
     "budget_revenue_sum": 183970.978354481,
     "cb_remittance_share": 0.06490335857000007,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 563.28723043,
     "budget_revenue_sum": 482194.610088198,
     "cb_remittance_share": 0.0011681740497409738,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3341.9495139733,
     "budget_revenue_sum": 3559124.322726859,
     "cb_remittance_share": 0.0009389808309401319,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4039.834866296,
     "budget_revenue_sum": 3322002.339979358,
     "cb_remittance_share": 0.0012160842928006796,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2736.5806321959,
     "budget_revenue_sum": 1503965.933329981,
     "cb_remittance_share": 0.0018195762095067841,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 642.8410696,
     "budget_revenue_sum": 383920.526255618,
     "cb_remittance_share": 0.0016744118265038794,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6140.39010232,
     "budget_revenue_sum": 461181.528720059,
     "cb_remittance_share": 0.013314475363663723,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1095.2400046980001,
     "budget_revenue_sum": 486820.749350508,
     "cb_remittance_share": 0.002249780861146972,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6012.95170713,
     "budget_revenue_sum": 4177297.389396291,
     "cb_remittance_share": 0.0014394358712389878,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 730.234357744,
     "budget_revenue_sum": 359349.527132298,
     "cb_remittance_share": 0.0020321005110858466,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 386502.085535959,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1617.774430536,
     "budget_revenue_sum": 283382.887439768,
     "cb_remittance_share": 0.0057087936577675386,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2010.36879570146,
     "budget_revenue_sum": 251870.458724581,
     "cb_remittance_share": 0.00798175699477241,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1559.9028127915,
     "budget_revenue_sum": 1142630.893527898,
     "cb_remittance_share": 0.0013651852244037145,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2664.7780167512,
     "budget_revenue_sum": 426792.053413259,
     "cb_remittance_share": 0.006243738596910845,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 18909.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1263.648527445864,
     "budget_revenue_sum": 188897.364103268,
     "cb_remittance_share": 0.00668960381445578,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 15128.3155080646,
     "budget_revenue_sum": 149251.630687481,
     "cb_remittance_share": 0.10136114050064808,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 563.28723043,
     "budget_revenue_sum": 215422.806312198,
     "cb_remittance_share": 0.0026147984982317295,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 723510.614796859,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 780.318845276,
     "budget_revenue_sum": 927023.897249358,
     "cb_remittance_share": 0.0008417462026505924,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2736.5806321959,
     "budget_revenue_sum": 389260.581459981,
     "cb_remittance_share": 0.0070302022925926334,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 642.8410696,
     "budget_revenue_sum": 223112.969527618,
     "cb_remittance_share": 0.0028812357746886876,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7101.20111605,
     "budget_revenue_sum": 318577.002568059,
     "cb_remittance_share": 0.02229037582376317,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1110.217069502,
     "budget_revenue_sum": 259057.280739508,
     "cb_remittance_share": 0.004285604582634239,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 584.06542041,
     "budget_revenue_sum": 731086.239056291,
     "cb_remittance_share": 0.0007989008535626795,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 730.234357744,
     "budget_revenue_sum": 187064.603737298,
     "cb_remittance_share": 0.003903647954529635,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 178051.133062959,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1782.133674081,
     "budget_revenue_sum": 148817.39226076799,
     "cb_remittance_share": 0.011975305083684195,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 12454.98770895306,
     "budget_revenue_sum": 141913.130411581,
     "cb_remittance_share": 0.08776487188205001,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1559.9028127915,
     "budget_revenue_sum": 459307.848462898,
     "cb_remittance_share": 0.003396203261084719,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4914.653811663,
     "budget_revenue_sum": 209147.347149259,
     "cb_remittance_share": 0.02349852330737733,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.68% [2.18% to 3.24%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "18 [12 to 31]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 10]; 100.00% [87.66% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.90% [1.52% to 5.55%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.81% [-0.66% to 5.47%]; 0.71% [-2.34% to 5.57%]; -3.17% [-6.95% to 6.67%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.78% [-3.32% to 1.86%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.49% [16.30% to 23.19%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.62% [-0.89% to 3.60%]; 0.04% [-1.49% to 1.50%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.59% [-4.46% to -2.67%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.58% [-1.11% to 3.50%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.24% [-4.88% to -1.43%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m977 [656 to 2,163])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,137,795 [329,123 to 8,833,676]",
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
   "value": "2,207,606 [22,087 to 4,520,614]",
   "verdict": "FAIL"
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
   "value": "5,399 [3,916 to 7,241]",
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
   "value": "26,336 [6,479 to 198,509]",
   "verdict": "FAIL"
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
   "value": "18,910 [6,539 to 72,974]",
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
