# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit db8573057 (2026-12-01T10:33Z), label EDU2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.243.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.96% [2.38% to 3.78%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (8/16 in band) | 2.92% [2.35% to 4.00%] | FAIL |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 4.19% [1.22% to 6.27%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 25]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 23 [14 to 33] | < 12 in every seed* | FAIL | 22 [12 to 43] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 1]; 99.37% [92.30% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 11]; 98.06% [92.86% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.71% [5.09% to 6.70%]; 1.16% [0.00% to 4.63%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 3.05% [2.46% to 3.89%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.19% [0.10% to 6.05%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.61% [1.25% to 5.28%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.27% [0.01% to 7.16%]; 1.95% [0.92% to 2.57%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.19% [0.10% to 6.05%]; longest spell 105 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.68% [-0.99% to 9.12%]; 17.34% [6.57% to 27.19%]; 10.07% [3.60% to 13.52%]; 10.57% [3.75% to 23.36%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.53% [6.60% to 11.82%]; 10.74% [8.39% to 12.21%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 127.67% [0.28% to 285.45%]; 56.41% [-13.52% to 251.77%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 5.28% [2.19% to 10.05%]; 5.90% [2.36% to 9.75%]; 23.99% [1.41% to 69.72%]; 68.16% [30.95% to 141.68%]; 81.29% [21.19% to 137.88%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 2.32% [0.15% to 5.44%]; 3.94% [0.42% to 5.72%]; -0.36% [-6.50% to 6.67%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.35% [-0.28% to 4.71%]; 3.71% [-0.16% to 8.17%]; 1.46% [-4.94% to 5.18%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.45% [-5.63% to 2.89%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (13/16 below) | -0.20% [-2.70% to 4.62%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.68% [1.30% to 11.21%]; 4.79% [1.97% to 8.45%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.57% [-5.24% to 2.99%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 153.58% [35.69% to 187.16%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.55% [12.34% to 20.64%] | median ≥ 2.00%* | PASS | 19.40% [14.96% to 20.91%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.56% [0.95% to 6.36%]; -0.08% [-1.36% to 0.78%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 2.61% [1.32% to 5.69%]; -0.06% [-1.51% to 1.34%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.45% [4.51% to 29.29%]; 1.46% [0.28% to 32.33%]; -25.32% [-31.21% to -19.36%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.04% [-4.48% to -0.62%] | median ≤ -0.50%* | PASS | -2.74% [-4.80% to 0.02%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.32% [-1.18% to 2.38%] | median ≥ +0.50%* | FAIL | 0.31% [-1.57% to 3.76%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.66% [-4.82% to 1.89%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.66% [-6.61% to 2.03%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.29% [0.75% to 3.07%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -26.41% [-38.72% to -8.24%]; -6.27% [-29.80% to 35.79%]; -44.73% [-51.45% to -25.20%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m564 [489 to 611]) | ≥ baseline 16 - 2* | PASS | 16/16 (m624 [508 to 1,150]) | PASS |
| AUTO2 | T2 | info | final population | 7,915,435 [5,185,184 to 9,926,889] | ≥ 75.00% of baseline 7,619,944* | PASS | 7,619,944 [1,213,035 to 13,243,531] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.07%] (16/16 runs observed) | - | info | 0.01% [0.00% to 2.61%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 35 total; 15/16 runs with failures (16/16 runs observed) | - | info | 40 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,596,892 [3,451,117 to 8,817,110] | ≥ 75.00% of baseline 5,065,058* | PASS | 5,065,058 [263,001 to 6,643,592] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.92% [91.92% to 158.75%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.19%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.30%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 24 total; 13/16 runs with failures (16/16 runs observed) | - | info | 21 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 12,663 [5,470 to 21,606] | ≥ 75.00% of baseline 12,973* | PASS | 12,973 [5,249 to 21,122] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 93.13% [32.91% to 215.19%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 1.25%] (16/16 runs observed) | - | info | 0.16% [0.00% to 2.72%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 12 total; 9/16 runs with failures (16/16 runs observed) | - | info | 12 total; 9/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 263,777 [121,441 to 621,088] | ≥ 75.00% of baseline 156,188* | PASS | 156,188 [11,397 to 493,471] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 99.53% [69.96% to 130.43%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 1.10% [0.00% to 6.69%] (16/16 runs observed) | - | info | 0.15% [0.00% to 4.70%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 13/16 runs with failures (16/16 runs observed) | - | info | 21 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 137,766 [54,823 to 211,282] | ≥ 75.00% of baseline 55,488* | PASS | 55,488 [9,153 to 246,876] | FAIL |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 90.10% [56.73% to 126.91%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.09% [0.00% to 5.60%] (16/16 runs observed) | - | info | 0.04% [0.00% to 6.18%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 24 total; 13/16 runs with failures (16/16 runs observed) | - | info | 20 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict ZERO_HOT H2 (info) VACUOUS -> PASS
changed verdict SHOCK K2 (info) PASS -> FAIL
changed verdict HIGH T2 (info) FAIL -> PASS
time per run (median s): AUTO2 402.6, ZERO_SLACK 353.1, ZERO_HOT 30.3, SHOCK 98.7, HIGH 69.5; total 254.5 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7915435.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5810282.349947998,
     "budget_revenue_sum": 14014967453.151928,
     "cb_remittance_share": 0.00041457694207069185,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1712128.2805944139,
     "budget_revenue_sum": 20259518248.911114,
     "cb_remittance_share": 8.450982197893256e-05,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6471071.612408581,
     "budget_revenue_sum": 8722492343.888031,
     "cb_remittance_share": 0.0007418833238578821,
     "bank_failures": 6
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12453148.086988386,
     "budget_revenue_sum": 29437128715.98448,
     "cb_remittance_share": 0.0004230422133605128,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 927.42858782,
     "budget_revenue_sum": 4299860412.778089,
     "cb_remittance_share": 2.1568806863216274e-07,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7460086.012291127,
     "budget_revenue_sum": 37933448745.78033,
     "cb_remittance_share": 0.00019666247754815538,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 23467.793201887,
     "budget_revenue_sum": 10784402863.07504,
     "cb_remittance_share": 2.1760864741281972e-06,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1858691.7060827615,
     "budget_revenue_sum": 29564263820.35492,
     "cb_remittance_share": 6.286954132790065e-05,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 408012.6280134347,
     "budget_revenue_sum": 16508720504.43751,
     "cb_remittance_share": 2.4714975815585573e-05,
     "bank_failures": 5
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6597720.11994284,
     "budget_revenue_sum": 10755413589.399046,
     "cb_remittance_share": 0.000613432488216521,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 230963.38184750002,
     "budget_revenue_sum": 36001193831.25934,
     "cb_remittance_share": 6.41543674718247e-06,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 637121.078237549,
     "budget_revenue_sum": 9603234278.133879,
     "cb_remittance_share": 6.634442728198815e-05,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4556369.993439999,
     "budget_revenue_sum": 8307394997.992456,
     "cb_remittance_share": 0.0005484715719598117,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 710491.998173468,
     "budget_revenue_sum": 18108449017.14582,
     "cb_remittance_share": 3.9235386614322695e-05,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1648481.47751379,
     "budget_revenue_sum": 25653789048.023453,
     "cb_remittance_share": 6.425879133986254e-05,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 196887.9958519588,
     "budget_revenue_sum": 5007164831.416671,
     "cb_remittance_share": 3.932125314042309e-05,
     "bank_failures": 3
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5596891.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5810282.349947998,
     "budget_revenue_sum": 6118734143.421927,
     "cb_remittance_share": 0.0009495889531651679,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1712128.2805944139,
     "budget_revenue_sum": 7528370690.721113,
     "cb_remittance_share": 0.00022742348257434383,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6478086.761709649,
     "budget_revenue_sum": 3363672500.808031,
     "cb_remittance_share": 0.0019258969950711506,
     "bank_failures": 6
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12453148.086988386,
     "budget_revenue_sum": 10422118379.58448,
     "cb_remittance_share": 0.001194876860291898,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 927.42858782,
     "budget_revenue_sum": 1564295492.3280888,
     "cb_remittance_share": 5.928730168746692e-07,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7460086.012291127,
     "budget_revenue_sum": 17489989281.580326,
     "cb_remittance_share": 0.000426534624589379,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 23467.793201887,
     "budget_revenue_sum": 3721198117.5050406,
     "cb_remittance_share": 6.306515391236815e-06,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1858691.7060827615,
     "budget_revenue_sum": 9908512439.174921,
     "cb_remittance_share": 0.00018758534315747746,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 408012.6280134347,
     "budget_revenue_sum": 5059021524.78751,
     "cb_remittance_share": 8.065050247647881e-05,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6597720.11994284,
     "budget_revenue_sum": 4040421384.649046,
     "cb_remittance_share": 0.0016329287200116933,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 230963.38184750002,
     "budget_revenue_sum": 10596445317.45934,
     "cb_remittance_share": 2.179630762279789e-05,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 637121.078237549,
     "budget_revenue_sum": 5158272482.563879,
     "cb_remittance_share": 0.0001235144285981715,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8795.470359999,
     "budget_revenue_sum": 3163815046.7524567,
     "cb_remittance_share": 2.7800203962703945e-06,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 710491.998173468,
     "budget_revenue_sum": 6962588098.205821,
     "cb_remittance_share": 0.0001020442381700784,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1648481.47751379,
     "budget_revenue_sum": 8366828461.293452,
     "cb_remittance_share": 0.0001970258485804962,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 197758.5878919588,
     "budget_revenue_sum": 1551988857.4766705,
     "cb_remittance_share": 0.000127422685375131,
     "bank_failures": 3
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 12663.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 946.7087154497,
     "budget_revenue_sum": 172757.402722329,
     "cb_remittance_share": 0.005479989282840366,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 224531.261570302,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1434.522078842,
     "budget_revenue_sum": 327285.933191863,
     "cb_remittance_share": 0.004383085043869112,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 203581.768359234,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 13.38832849393,
     "budget_revenue_sum": 123453.747016079,
     "cb_remittance_share": 0.00010844813395729708,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 211137.416920622,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 222781.719981643,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 788.0971984,
     "budget_revenue_sum": 121208.405527714,
     "cb_remittance_share": 0.0065020012017219676,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 127784.064808309,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 203670.330374742,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 141852.773869383,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 249244.201734344,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 410.80170284,
     "budget_revenue_sum": 175274.780095949,
     "cb_remittance_share": 0.002343758198499058,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1981.2330615,
     "budget_revenue_sum": 158507.769739242,
     "cb_remittance_share": 0.01249928041230589,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 609.4127500980001,
     "budget_revenue_sum": 289895.280239593,
     "cb_remittance_share": 0.002102182379769453,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 215495.480094304,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 263777.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 28076.0618274482,
     "budget_revenue_sum": 7430552.024077729,
     "cb_remittance_share": 0.003778462452920241,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 673979.855716914,
     "budget_revenue_sum": 22199013.386922903,
     "cb_remittance_share": 0.03036080225592121,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 902735.122972901,
     "budget_revenue_sum": 19485540.621280964,
     "cb_remittance_share": 0.046328461730591484,
     "bank_failures": 6
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 182277.5435880565,
     "budget_revenue_sum": 12605705.159680534,
     "cb_remittance_share": 0.01445992439765075,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 318.67725148,
     "budget_revenue_sum": 2664438.368978879,
     "cb_remittance_share": 0.00011960391172498018,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5188835.592772579,
     "budget_revenue_sum": 77529135.69982742,
     "cb_remittance_share": 0.06692755627848601,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 181160.496895407,
     "budget_revenue_sum": 7682627.137840543,
     "cb_remittance_share": 0.023580540047701465,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 183798.7056536476,
     "budget_revenue_sum": 12689000.421240214,
     "cb_remittance_share": 0.014484884510365809,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 388.01771592069997,
     "budget_revenue_sum": 18849175.21090971,
     "cb_remittance_share": 2.058539493527119e-05,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 133047.49115986,
     "budget_revenue_sum": 23039670.129485942,
     "cb_remittance_share": 0.005774713370986467,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 103700.680303,
     "budget_revenue_sum": 13679552.648578983,
     "cb_remittance_share": 0.007580706984140473,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 24424.084460000002,
     "budget_revenue_sum": 19849912.343978543,
     "cb_remittance_share": 0.0012304379000146583,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8795.470359999,
     "budget_revenue_sum": 2147961.884196649,
     "cb_remittance_share": 0.004094798154804577,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 512342.200841408,
     "budget_revenue_sum": 29434951.323961243,
     "cb_remittance_share": 0.01740591296389679,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 198436.9548534,
     "budget_revenue_sum": 56266463.61255209,
     "cb_remittance_share": 0.0035267358585004817,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 55395.7321314788,
     "budget_revenue_sum": 2736782.926590404,
     "cb_remittance_share": 0.020241185953499448,
     "bank_failures": 3
    }
   }
  },
  "HIGH": {
   "final_pop_median": 137766.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5059.8097204482,
     "budget_revenue_sum": 2575525.807297729,
     "cb_remittance_share": 0.0019645734886877373,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 59.361070914,
     "budget_revenue_sum": 3331898.723672902,
     "cb_remittance_share": 1.7815988971166453e-05,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8541.639586701,
     "budget_revenue_sum": 3620762.390720963,
     "cb_remittance_share": 0.0023590721138152886,
     "bank_failures": 6
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3724.3180550565,
     "budget_revenue_sum": 4311884.508480534,
     "cb_remittance_share": 0.0008637332580990007,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 318.67725148,
     "budget_revenue_sum": 951490.568618879,
     "cb_remittance_share": 0.00033492423571005115,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5855.263697179,
     "budget_revenue_sum": 6228316.376027422,
     "cb_remittance_share": 0.0009401037686068278,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 21607.048179457,
     "budget_revenue_sum": 2109145.469170543,
     "cb_remittance_share": 0.010244456105701584,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1437.6760236476,
     "budget_revenue_sum": 3520619.555060214,
     "cb_remittance_share": 0.00040835881331773466,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 388.01771592069997,
     "budget_revenue_sum": 3106819.422749709,
     "cb_remittance_share": 0.0001248922654079723,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 14938.6135404,
     "budget_revenue_sum": 6533951.061085942,
     "cb_remittance_share": 0.002286306310031836,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2103302.486998983,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3987678.503278544,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8795.470359999,
     "budget_revenue_sum": 790738.197616649,
     "cb_remittance_share": 0.011123113043620864,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4513.009236208,
     "budget_revenue_sum": 4925199.269061242,
     "cb_remittance_share": 0.0009163099784728494,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 11951430.948752092,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 54421.9834283488,
     "budget_revenue_sum": 971938.327050404,
     "cb_remittance_share": 0.05599324763074861,
     "bank_failures": 3
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.96% [2.38% to 3.78%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "23 [14 to 33]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 1]; 99.37% [92.30% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.19% [0.10% to 6.05%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "2.32% [0.15% to 5.44%]; 3.94% [0.42% to 5.72%]; -0.36% [-6.50% to 6.67%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.45% [-5.63% to 2.89%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.55% [12.34% to 20.64%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.56% [0.95% to 6.36%]; -0.08% [-1.36% to 0.78%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.04% [-4.48% to -0.62%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.32% [-1.18% to 2.38%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.66% [-4.82% to 1.89%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m564 [489 to 611])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,915,435 [5,185,184 to 9,926,889]",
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
   "value": "5,596,892 [3,451,117 to 8,817,110]",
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
   "value": "12,663 [5,470 to 21,606]",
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
   "value": "263,777 [121,441 to 621,088]",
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
   "value": "137,766 [54,823 to 211,282]",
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
