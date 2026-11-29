# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 70e49f354 (2026-11-29T09:19Z), label ASH3-2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.223.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.91% [2.31% to 3.36%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (12/16 in band) | 2.86% [2.29% to 3.47%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.97% [1.72% to 5.20%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 15]; 0 [0 to 7] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 13 [10 to 24] | < 12 in every seed* | FAIL | 12 [5 to 35] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 4]; 99.92% [91.56% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 9]; 98.33% [93.51% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.05% [4.12% to 5.87%]; 20.90% [16.99% to 25.51%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.98% [2.36% to 3.45%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.23% [1.29% to 5.37%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.71% [1.17% to 6.09%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.03% [1.78% to 6.60%]; 1.96% [1.49% to 2.72%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.23% [1.29% to 5.37%]; longest spell 99 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.39% [1.71% to 8.94%]; 15.73% [10.82% to 26.32%]; 8.17% [6.79% to 13.03%]; 9.21% [6.03% to 18.19%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.34% [5.75% to 11.44%]; 10.56% [6.88% to 11.81%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 81.02% [42.25% to 246.22%]; 34.10% [15.14% to 122.73%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.07% [0.52% to 10.69%]; 5.92% [0.45% to 11.96%]; 13.01% [-9.41% to 44.88%]; 69.92% [-18.46% to 151.87%]; 74.89% [-23.09% to 237.72%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.30% [-1.03% to 3.88%]; 3.22% [-1.06% to 8.94%]; 0.91% [-3.68% to 10.97%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.62% [-2.79% to 4.32%]; 2.53% [-0.71% to 9.31%]; -0.14% [-4.35% to 9.99%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | 0.71% [-5.45% to 3.36%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (13/16 below) | -0.62% [-5.93% to 6.19%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.39% [-0.14% to 10.83%]; 4.35% [1.08% to 9.49%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.42% [-10.88% to 4.77%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 85.64% [2.60% to 231.70%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.89% [15.95% to 19.86%] | median ≥ 2.00%* | PASS | 17.77% [13.10% to 21.26%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.62% [1.03% to 4.72%]; -0.20% [-1.14% to 0.42%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.91% [1.22% to 4.25%]; -0.04% [-1.28% to 1.92%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 27.35% [19.31% to 34.24%]; 1.76% [-0.05% to 5.21%]; -29.67% [-39.56% to -13.45%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.28% [-3.55% to -0.20%] | median ≤ -0.50%* | PASS | -2.72% [-6.39% to 1.04%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.30% [-0.19% to 2.10%] | median ≥ +0.50%* | FAIL | 0.45% [-0.95% to 5.43%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.01% [-4.23% to -0.55%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.58% [-7.06% to 1.60%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.22% [0.85% to 2.28%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -20.62% [-39.56% to -7.32%]; 7.21% [-11.40% to 70.12%]; -40.80% [-52.03% to -24.18%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m535 [492 to 716]) | ≥ baseline 16 - 2* | PASS | 16/16 (m590 [477 to 642]) | PASS |
| AUTO2 | T2 | info | final population | 7,881,476 [4,403,702 to 11,884,116] | ≥ 75.00% of baseline 7,492,648* | PASS | 7,492,648 [3,736,234 to 10,894,829] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.01% to 0.21%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.69%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 57 total; 16/16 runs with failures (16/16 runs observed) | - | info | 55 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,629,273 [2,323,877 to 9,739,773] | ≥ 75.00% of baseline 5,572,368* | PASS | 5,572,368 [4,132,441 to 8,262,303] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 101.55% [92.60% to 112.11%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.02% to 0.48%] (16/16 runs observed) | - | info | 0.07% [0.01% to 0.62%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 44 total; 16/16 runs with failures (16/16 runs observed) | - | info | 45 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 15,498 [9,520 to 21,463] | ≥ 75.00% of baseline 16,042* | PASS | 16,042 [8,257 to 22,185] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 93.71% [53.91% to 394.70%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.00% to 2.52%] (16/16 runs observed) | - | info | 0.24% [0.00% to 1.98%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 21 total; 12/16 runs with failures (16/16 runs observed) | - | info | 19 total; 10/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 340,984 [79,516 to 486,029] | ≥ 75.00% of baseline 224,030* | PASS | 224,030 [121,556 to 550,099] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 98.18% [80.37% to 119.04%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.64% [0.00% to 6.22%] (16/16 runs observed) | - | info | 0.70% [0.00% to 6.17%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 41 total; 16/16 runs with failures (16/16 runs observed) | - | info | 43 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 143,856 [29,355 to 188,956] | ≥ 75.00% of baseline 94,412* | PASS | 94,412 [40,112 to 257,763] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 76.11% [55.33% to 94.91%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 0.42%] (16/16 runs observed) | - | info | 0.09% [0.00% to 1.99%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 40 total; 16/16 runs with failures (16/16 runs observed) | - | info | 44 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict FAIL (hard criteria passed 9/10)
changed verdict ZERO_HOT F1 (hard) PASS -> FAIL
time per run (median s): AUTO2 455.2, ZERO_SLACK 397.3, ZERO_HOT 25.6, SHOCK 106.5, HIGH 70.1; total 281.0 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7881476.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6608584.057383687,
     "budget_revenue_sum": 7261996306.680943,
     "cb_remittance_share": 0.0009100230540332106,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2674127.35165998,
     "budget_revenue_sum": 10162112625.771944,
     "cb_remittance_share": 0.0002631467934018145,
     "bank_failures": 8
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3145141.60404874,
     "budget_revenue_sum": 29779650026.96919,
     "cb_remittance_share": 0.00010561378663619022,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7038547.903193335,
     "budget_revenue_sum": 16099368316.103918,
     "cb_remittance_share": 0.00043719404171608384,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 164267.4995505772,
     "budget_revenue_sum": 3109357904.048184,
     "cb_remittance_share": 5.2830039069066796e-05,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6029070.4108147435,
     "budget_revenue_sum": 11297203219.638912,
     "cb_remittance_share": 0.0005336781408281552,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7633045.972277072,
     "budget_revenue_sum": 8089320250.774352,
     "cb_remittance_share": 0.0009435954734943764,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2683911.243208821,
     "budget_revenue_sum": 11774836696.588957,
     "cb_remittance_share": 0.00022793617545339894,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2386119.0358157405,
     "budget_revenue_sum": 13115341309.212225,
     "cb_remittance_share": 0.00018193343044299798,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6951295.59486842,
     "budget_revenue_sum": 10862087433.092867,
     "cb_remittance_share": 0.0006399594587768025,
     "bank_failures": 8
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3319998.8271194715,
     "budget_revenue_sum": 14188798494.193636,
     "cb_remittance_share": 0.00023398731249006652,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2124245.070067791,
     "budget_revenue_sum": 12451774890.603167,
     "cb_remittance_share": 0.00017059777330787353,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 679249.1232080157,
     "budget_revenue_sum": 11434728737.799358,
     "cb_remittance_share": 5.940229442983174e-05,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 10705645.069925653,
     "budget_revenue_sum": 5023818595.867701,
     "cb_remittance_share": 0.002130977634967053,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8869302.721079176,
     "budget_revenue_sum": 24704846053.796337,
     "cb_remittance_share": 0.0003590106451894385,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5737269.51366021,
     "budget_revenue_sum": 9489773880.974684,
     "cb_remittance_share": 0.0006045738903392018,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5629273.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6608584.057383687,
     "budget_revenue_sum": 2617010716.1009426,
     "cb_remittance_share": 0.0025252414966147898,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2674127.35165998,
     "budget_revenue_sum": 3605701594.0319443,
     "cb_remittance_share": 0.0007416385637918902,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3145141.60404874,
     "budget_revenue_sum": 10906016021.169191,
     "cb_remittance_share": 0.00028838593285979435,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7038547.903193335,
     "budget_revenue_sum": 5949820498.333919,
     "cb_remittance_share": 0.0011829849161271813,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 172106.674059337,
     "budget_revenue_sum": 1031944857.0981841,
     "cb_remittance_share": 0.00016677894450997972,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6029070.4108147435,
     "budget_revenue_sum": 4496197857.8189125,
     "cb_remittance_share": 0.0013409264008099994,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7633045.972277072,
     "budget_revenue_sum": 3227198574.664352,
     "cb_remittance_share": 0.0023652235199288765,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2683911.243208821,
     "budget_revenue_sum": 3695151400.3689575,
     "cb_remittance_share": 0.0007263332276292751,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2386119.0358157405,
     "budget_revenue_sum": 4609774670.532226,
     "cb_remittance_share": 0.0005176216206551044,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6951295.59486842,
     "budget_revenue_sum": 3515339985.092868,
     "cb_remittance_share": 0.001977417724699758,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3319998.8271194715,
     "budget_revenue_sum": 5296133186.083636,
     "cb_remittance_share": 0.0006268722312050711,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2124245.070067791,
     "budget_revenue_sum": 4438046538.223167,
     "cb_remittance_share": 0.00047864416287041943,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 679249.1232080157,
     "budget_revenue_sum": 4094194268.109358,
     "cb_remittance_share": 0.00016590544530308365,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6894551.599684953,
     "budget_revenue_sum": 1442585832.1977003,
     "cb_remittance_share": 0.004779300784606683,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8869302.721079176,
     "budget_revenue_sum": 7423775620.046339,
     "cb_remittance_share": 0.0011947158932349056,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5737269.51366021,
     "budget_revenue_sum": 2788208746.164684,
     "cb_remittance_share": 0.0020576900928067536,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 15498.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 69145.937609408,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 54.50832328472,
     "budget_revenue_sum": 134396.864552091,
     "cb_remittance_share": 0.0004055773433880451,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 396.8715265392,
     "budget_revenue_sum": 334604.862782689,
     "cb_remittance_share": 0.0011860901340126381,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1077.4732817439,
     "budget_revenue_sum": 234131.10546366,
     "cb_remittance_share": 0.004602008262038199,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 95.533306386,
     "budget_revenue_sum": 240018.067482638,
     "cb_remittance_share": 0.00039802547944816914,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 143171.565316341,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 725.12192327,
     "budget_revenue_sum": 251657.387669209,
     "cb_remittance_share": 0.0028813854025344027,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 681.1592675313,
     "budget_revenue_sum": 206093.69433337,
     "cb_remittance_share": 0.003305095140026363,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5107.7274030339995,
     "budget_revenue_sum": 202724.873118108,
     "cb_remittance_share": 0.02519536613574904,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1590.708871061,
     "budget_revenue_sum": 159022.877925861,
     "cb_remittance_share": 0.010003019010903664,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 135758.217046449,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 313.62918764,
     "budget_revenue_sum": 316454.23909874,
     "cb_remittance_share": 0.0009910727962855366,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 305.99145884,
     "budget_revenue_sum": 172094.269335878,
     "cb_remittance_share": 0.0017780456026853144,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 143868.171680151,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 9097.06246314798,
     "budget_revenue_sum": 488935.541517279,
     "cb_remittance_share": 0.018605852286617805,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 929.05795657948,
     "budget_revenue_sum": 107649.73184129,
     "cb_remittance_share": 0.008630378735631291,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 340983.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 453.8408426977,
     "budget_revenue_sum": 2776602.701612808,
     "cb_remittance_share": 0.00016345184798461932,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 589060.9014844801,
     "budget_revenue_sum": 11047021.247593291,
     "cb_remittance_share": 0.05332305318167223,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1028645.32543,
     "budget_revenue_sum": 33770118.88442059,
     "cb_remittance_share": 0.030460222214513798,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 433516.1009994554,
     "budget_revenue_sum": 18416190.73207876,
     "cb_remittance_share": 0.02353994413428414,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1612.393513637,
     "budget_revenue_sum": 1251672.7733061379,
     "cb_remittance_share": 0.001288190929789152,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2102.03721904366,
     "budget_revenue_sum": 8601539.000012241,
     "cb_remittance_share": 0.0002443791999362752,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 117064.2891886993,
     "budget_revenue_sum": 12994294.98047171,
     "cb_remittance_share": 0.009008898856354091,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 995133.447919871,
     "budget_revenue_sum": 21312449.92496747,
     "cb_remittance_share": 0.046692588201888284,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1253122.9764988,
     "budget_revenue_sum": 23237254.90978551,
     "cb_remittance_share": 0.053927324090725266,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5344.946316854,
     "budget_revenue_sum": 12409743.22336778,
     "cb_remittance_share": 0.0004307056335210357,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 12519.1595587515,
     "budget_revenue_sum": 12131338.261156648,
     "cb_remittance_share": 0.001031968550315394,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 701104.9490612908,
     "budget_revenue_sum": 11277514.87843304,
     "cb_remittance_share": 0.06216839052033299,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8968.5695399157,
     "budget_revenue_sum": 5576636.955776978,
     "cb_remittance_share": 0.0016082398067216717,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 33.45397769297,
     "budget_revenue_sum": 1987721.975630151,
     "cb_remittance_share": 1.6830310326656404e-05,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 543526.5025732304,
     "budget_revenue_sum": 27282156.36083888,
     "cb_remittance_share": 0.01992241725267049,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 37737.419074192,
     "budget_revenue_sum": 10155668.95445299,
     "cb_remittance_share": 0.0037158969284485344,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 143856.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 453.8408426977,
     "budget_revenue_sum": 759106.780772808,
     "cb_remittance_share": 0.0005978616634614536,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5007.0477116801,
     "budget_revenue_sum": 2194033.340609291,
     "cb_remittance_share": 0.002282120156975201,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3426579.737000589,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1870.4801464554,
     "budget_revenue_sum": 2926728.29812876,
     "cb_remittance_share": 0.0006391027645618197,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1612.393513637,
     "budget_revenue_sum": 387416.826597138,
     "cb_remittance_share": 0.004161908835502581,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2102.03721904366,
     "budget_revenue_sum": 2985995.872712241,
     "cb_remittance_share": 0.000703965212495199,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 521.6560042026,
     "budget_revenue_sum": 2397486.787581709,
     "cb_remittance_share": 0.00021758451679676727,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5250.429023271,
     "budget_revenue_sum": 4221071.74917747,
     "cb_remittance_share": 0.0012438615913823578,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 20.76209297,
     "budget_revenue_sum": 3384961.439475508,
     "cb_remittance_share": 6.133627617695119e-06,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1919.07078704,
     "budget_revenue_sum": 3554276.804967781,
     "cb_remittance_share": 0.0005399328449482978,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1093.3613137515001,
     "budget_revenue_sum": 2993826.184326649,
     "cb_remittance_share": 0.00036520534140408405,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 354.1154982908,
     "budget_revenue_sum": 1902637.73879604,
     "cb_remittance_share": 0.00018611819321679118,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1075.6381768157,
     "budget_revenue_sum": 1129386.798247978,
     "cb_remittance_share": 0.0009524090227407842,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 33.45397769297,
     "budget_revenue_sum": 558265.957330151,
     "cb_remittance_share": 5.9924803319479083e-05,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1910.5279832904,
     "budget_revenue_sum": 5462140.295238879,
     "cb_remittance_share": 0.00034977643927522844,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1342.35663451,
     "budget_revenue_sum": 1968966.84332299,
     "cb_remittance_share": 0.0006817568508388535,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.91% [2.31% to 3.36%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "13 [10 to 24]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 4]; 99.92% [91.56% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.23% [1.29% to 5.37%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.30% [-1.03% to 3.88%]; 3.22% [-1.06% to 8.94%]; 0.91% [-3.68% to 10.97%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "0.71% [-5.45% to 3.36%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.89% [15.95% to 19.86%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.62% [1.03% to 4.72%]; -0.20% [-1.14% to 0.42%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.28% [-3.55% to -0.20%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.30% [-0.19% to 2.10%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.01% [-4.23% to -0.55%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m535 [492 to 716])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,881,476 [4,403,702 to 11,884,116]",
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
   "value": "5,629,273 [2,323,877 to 9,739,773]",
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
   "value": "15,498 [9,520 to 21,463]",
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
   "value": "340,984 [79,516 to 486,029]",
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
   "value": "143,856 [29,355 to 188,956]",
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
