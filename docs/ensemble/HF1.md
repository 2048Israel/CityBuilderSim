# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit cef30d372 (2026-12-04T20:54Z), label HF1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.276.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.74% [1.96% to 2.97%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (16/16 in band) | 2.70% [2.25% to 3.40%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.62% [0.84% to 3.73%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 24]; 0 [0 to 6] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 18 [13 to 57] | < 12 in every seed* | FAIL | 19 [13 to 31] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 6]; 100.00% [97.49% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 1 [0 to 19]; 98.70% [91.74% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.30% [4.49% to 5.75%]; 1.23% [0.00% to 5.09%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.83% [2.03% to 3.06%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.67% [0.44% to 5.20%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.44% [0.78% to 6.21%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.56% [0.53% to 6.59%]; 1.79% [0.75% to 2.46%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.67% [0.44% to 5.20%]; longest spell 79 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.07% [-0.09% to 7.77%]; 16.56% [4.42% to 24.34%]; 10.95% [4.41% to 12.84%]; 9.70% [3.22% to 15.71%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 5.45% [0.01% to 8.26%]; 6.18% [0.03% to 9.13%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 100.00% [11.35% to 245.32%]; 41.88% [10.02% to 153.22%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.60% [0.41% to 6.80%]; 2.32% [-1.36% to 5.75%]; 0.52% [-5.52% to 31.12%]; 22.83% [-18.56% to 95.71%]; 8.90% [-18.53% to 109.97%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.05% [-0.58% to 2.85%]; 1.66% [-1.69% to 5.76%]; -0.32% [-6.36% to 3.89%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.24% [-0.18% to 6.24%]; 0.64% [-1.26% to 3.96%]; -1.47% [-10.30% to 3.80%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.35% [-5.35% to 2.66%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -1.61% [-9.77% to 3.79%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.08% [-1.59% to 8.05%]; 4.63% [1.17% to 9.95%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.45% [-6.75% to 7.06%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 50.25% [-8.16% to 113.13%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.29% [17.02% to 22.64%] | median ≥ 2.00%* | PASS | 20.52% [13.94% to 24.44%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.79% [0.59% to 4.06%]; 0.14% [-2.13% to 0.81%] | ≤ 3.00%; ≤ 1.00%* | PASS | 3.05% [-0.07% to 4.98%]; 0.23% [-0.87% to 1.58%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 21.12% [-0.75% to 27.19%]; 1.67% [0.20% to 5.12%]; -26.60% [-29.32% to -20.62%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.92% [-5.28% to -1.41%] | median ≤ -0.50%* | PASS | -3.49% [-4.79% to -0.12%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.54% [-0.53% to 3.89%] | median ≥ +0.50%* | PASS | 0.40% [-4.44% to 3.33%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.49% [-7.03% to -0.47%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.39% [-6.65% to 1.24%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.97% [0.44% to 2.08%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -17.58% [-34.97% to -5.10%]; -13.16% [-32.86% to 34.26%]; -44.64% [-60.81% to -29.26%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m783 [667 to 1,503]) | ≥ baseline 16 - 2* | PASS | 16/16 (m758 [637 to 1,536]) | PASS |
| AUTO2 | T2 | info | final population | 4,712,900 [527,961 to 6,411,134] | ≥ 75.00% of baseline 5,207,562* | PASS | 5,207,562 [746,432 to 7,759,423] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.46%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.17%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 44 total; 15/16 runs with failures (16/16 runs observed) | - | info | 36 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,914,473 [259,203 to 4,013,615] | ≥ 75.00% of baseline 3,506,902* | PASS | 3,506,902 [152,611 to 5,308,700] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 103.54% [95.64% to 134.37%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 0.30%] (16/16 runs observed) | - | info | 0.05% [0.00% to 0.52%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 15/16 runs with failures (16/16 runs observed) | - | info | 33 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,424 [3,311 to 7,713] | ≥ 75.00% of baseline 5,840* | PASS | 5,840 [2,764 to 8,636] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 110.41% [79.94% to 145.97%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 2.51%] (16/16 runs observed) | - | info | 0.29% [0.00% to 1.51%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 11/16 runs with failures (16/16 runs observed) | - | info | 22 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 53,116 [11,858 to 94,309] | ≥ 75.00% of baseline 78,424* | FAIL | 78,424 [5,993 to 125,178] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 103.87% [83.01% to 127.80%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.09% [0.00% to 1.19%] (16/16 runs observed) | - | info | 0.07% [0.00% to 2.25%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 14/16 runs with failures (16/16 runs observed) | - | info | 33 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 27,174 [6,325 to 46,887] | ≥ 75.00% of baseline 29,562* | PASS | 29,562 [3,591 to 76,197] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 88.80% [67.36% to 104.30%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.11% [0.00% to 6.21%] (16/16 runs observed) | - | info | 0.34% [0.00% to 4.57%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 21 total; 13/16 runs with failures (16/16 runs observed) | - | info | 33 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) FAIL -> PASS
changed verdict SHOCK K2 (info) FAIL -> PASS
changed verdict HIGH R2 (info) FAIL -> PASS
changed verdict SHOCK T2 (info) PASS -> FAIL
time per run (median s): AUTO2 337.2, ZERO_SLACK 286.4, ZERO_HOT 24.9, SHOCK 91.8, HIGH 72.7; total 216.3 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4712900.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 19352456.276080593,
     "budget_revenue_sum": 7490195395.843326,
     "cb_remittance_share": 0.002583705130952954,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 62592.948136589504,
     "budget_revenue_sum": 5933913950.087954,
     "cb_remittance_share": 1.0548341055006661e-05,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1793689.5208666236,
     "budget_revenue_sum": 1596929131.7744257,
     "cb_remittance_share": 0.0011232117225349679,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 266425.7622822023,
     "budget_revenue_sum": 5473727193.229848,
     "cb_remittance_share": 4.867355512560613e-05,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4496936.44677194,
     "budget_revenue_sum": 4375109582.053295,
     "cb_remittance_share": 0.0010278454430532162,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 284435.640319999,
     "budget_revenue_sum": 11113745032.374767,
     "cb_remittance_share": 2.5593140700225444e-05,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1626263.64801634,
     "budget_revenue_sum": 352156415.2610059,
     "cb_remittance_share": 0.0046180151135710844,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1287973.03456596,
     "budget_revenue_sum": 4958213555.748212,
     "cb_remittance_share": 0.0002597655425859527,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3132626.4395991154,
     "budget_revenue_sum": 8072774507.546937,
     "cb_remittance_share": 0.0003880483019401247,
     "bank_failures": 11
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 51002.464392394,
     "budget_revenue_sum": 6733823205.515796,
     "cb_remittance_share": 7.574072385894683e-06,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2417161.8813566808,
     "budget_revenue_sum": 6493696738.579258,
     "cb_remittance_share": 0.0003722320241714162,
     "bank_failures": 8
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4672788.573797472,
     "budget_revenue_sum": 2907717123.5169363,
     "cb_remittance_share": 0.0016070299741350526,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 87890.379658,
     "budget_revenue_sum": 9647776604.567211,
     "cb_remittance_share": 9.109910320310808e-06,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1124020.434402918,
     "budget_revenue_sum": 2294692649.352196,
     "cb_remittance_share": 0.0004898348520531649,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3447201.058303,
     "budget_revenue_sum": 3580463389.2055187,
     "cb_remittance_share": 0.000962780702826265,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6906053.645087188,
     "budget_revenue_sum": 5966947565.657614,
     "cb_remittance_share": 0.0011573846709889894,
     "bank_failures": 5
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2914473.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 660734.055980592,
     "budget_revenue_sum": 3050032633.073325,
     "cb_remittance_share": 0.00021663179889154564,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 271990.4805774895,
     "budget_revenue_sum": 1631182779.6579537,
     "cb_remittance_share": 0.00016674433053696396,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1341777.8738726235,
     "budget_revenue_sum": 619019777.3034257,
     "cb_remittance_share": 0.002167584822116148,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 175667.2192441023,
     "budget_revenue_sum": 2095987623.4598477,
     "cb_remittance_share": 8.381119109574147e-05,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4496936.44677194,
     "budget_revenue_sum": 1654493345.843295,
     "cb_remittance_share": 0.0027180142235506254,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 284435.640319999,
     "budget_revenue_sum": 4112675086.264767,
     "cb_remittance_share": 6.916073707595765e-05,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 267440.21281434,
     "budget_revenue_sum": 92241707.41170585,
     "cb_remittance_share": 0.0028993415269370952,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 660746.59357426,
     "budget_revenue_sum": 1453107407.2182117,
     "cb_remittance_share": 0.0004547128383573344,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3143939.8884111154,
     "budget_revenue_sum": 2200126852.7569366,
     "cb_remittance_share": 0.001428981190094337,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 51002.464392394,
     "budget_revenue_sum": 1959425250.6657958,
     "cb_remittance_share": 2.6029298323609845e-05,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2417161.8813566808,
     "budget_revenue_sum": 2056575346.6892579,
     "cb_remittance_share": 0.0011753334908190488,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2884446.0617184,
     "budget_revenue_sum": 976611151.1259364,
     "cb_remittance_share": 0.0029535256262361105,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 87890.379658,
     "budget_revenue_sum": 3022714733.167211,
     "cb_remittance_share": 2.9076637200860883e-05,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 324139.075493018,
     "budget_revenue_sum": 768846847.172196,
     "cb_remittance_share": 0.0004215912137575843,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2134066.322012,
     "budget_revenue_sum": 995638849.5855187,
     "cb_remittance_share": 0.0021434140731856786,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1433781.080126488,
     "budget_revenue_sum": 1958116114.6276143,
     "cb_remittance_share": 0.0007322247487857267,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5424.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 49002.605636758,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 476.5063284636,
     "budget_revenue_sum": 59835.444790861,
     "cb_remittance_share": 0.007963613041218329,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 63503.339030388,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 234.486829428,
     "budget_revenue_sum": 71705.274005289,
     "cb_remittance_share": 0.0032701475962661295,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 59898.881313958,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 64215.097496861,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 67598.955256558,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1763.868629474,
     "budget_revenue_sum": 70405.016142549,
     "cb_remittance_share": 0.025053167034330286,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 564.09583685,
     "budget_revenue_sum": 69493.755869308,
     "cb_remittance_share": 0.008117216141128638,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 68677.392255931,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 607.313111731,
     "budget_revenue_sum": 62979.376845388,
     "cb_remittance_share": 0.009643047329952643,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 145360.032801089,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 149.076752566,
     "budget_revenue_sum": 83224.083252858,
     "cb_remittance_share": 0.0017912693866877836,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 124619.413065561,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 81570.365969888,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 593.54978765083,
     "budget_revenue_sum": 96965.506320389,
     "cb_remittance_share": 0.006121246721382033,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 53115.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 14243.067687938,
     "budget_revenue_sum": 1196101.011951208,
     "cb_remittance_share": 0.011907913751116373,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1927.0245687894999,
     "budget_revenue_sum": 885334.996697761,
     "cb_remittance_share": 0.002176604986787114,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2318.06320692364,
     "budget_revenue_sum": 1126229.510141688,
     "cb_remittance_share": 0.002058251169987555,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 220.7319960023,
     "budget_revenue_sum": 855915.142858789,
     "cb_remittance_share": 0.0002578900465121423,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 65.55747773998,
     "budget_revenue_sum": 1590255.254755158,
     "cb_remittance_share": 4.1224499993916696e-05,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1377.319720999,
     "budget_revenue_sum": 1753979.364327061,
     "cb_remittance_share": 0.0007852542333229948,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1500.08899934,
     "budget_revenue_sum": 202361.480304858,
     "cb_remittance_share": 0.007412917700938502,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 384.667304433,
     "budget_revenue_sum": 1078410.576504749,
     "cb_remittance_share": 0.00035669837890476777,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2289.4782945155,
     "budget_revenue_sum": 1166991.027153708,
     "cb_remittance_share": 0.001961864522728627,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 15632.37449625,
     "budget_revenue_sum": 2884636.534815731,
     "cb_remittance_share": 0.005419183424870748,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 865.097180681,
     "budget_revenue_sum": 881940.704527788,
     "cb_remittance_share": 0.0009809017502420342,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 554018.847014389,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 771445.040029158,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2826.59785044,
     "budget_revenue_sum": 1456750.036790361,
     "cb_remittance_share": 0.001940345137500602,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 550194.749865688,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 290.893099308,
     "budget_revenue_sum": 894852.167457189,
     "cb_remittance_share": 0.00032507391710812024,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 27174.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 23868.521051594,
     "budget_revenue_sum": 384591.957553208,
     "cb_remittance_share": 0.06206193494904742,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1927.0245687894999,
     "budget_revenue_sum": 284803.405600761,
     "cb_remittance_share": 0.0067661570433986086,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2318.06320692364,
     "budget_revenue_sum": 435318.461942688,
     "cb_remittance_share": 0.005324982534806496,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 220.7319960023,
     "budget_revenue_sum": 328279.942937789,
     "cb_remittance_share": 0.0006723895283609515,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 65.55747773998,
     "budget_revenue_sum": 702563.259555158,
     "cb_remittance_share": 9.331185035421441e-05,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1377.319720999,
     "budget_revenue_sum": 512215.284722061,
     "cb_remittance_share": 0.0026889469371191516,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1500.08899934,
     "budget_revenue_sum": 148675.459717858,
     "cb_remittance_share": 0.01008968798338828,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 380.43465224,
     "budget_revenue_sum": 321514.641078749,
     "cb_remittance_share": 0.0011832576300835384,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2289.4782945155,
     "budget_revenue_sum": 295528.875730708,
     "cb_remittance_share": 0.007747054459076681,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 287.965270135,
     "budget_revenue_sum": 554899.3536537309,
     "cb_remittance_share": 0.0005189504515348499,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 865.097180681,
     "budget_revenue_sum": 276849.840331788,
     "cb_remittance_share": 0.0031247884399869356,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 231195.055691389,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 370883.002219158,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 371.093595939,
     "budget_revenue_sum": 378753.573228061,
     "cb_remittance_share": 0.0009797758283208362,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 191619.256691688,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 290.893099308,
     "budget_revenue_sum": 415990.071357189,
     "cb_remittance_share": 0.0006992789475934998,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.74% [1.96% to 2.97%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "18 [13 to 57]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 6]; 100.00% [97.49% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.67% [0.44% to 5.20%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.05% [-0.58% to 2.85%]; 1.66% [-1.69% to 5.76%]; -0.32% [-6.36% to 3.89%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.35% [-5.35% to 2.66%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.29% [17.02% to 22.64%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.79% [0.59% to 4.06%]; 0.14% [-2.13% to 0.81%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.92% [-5.28% to -1.41%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.54% [-0.53% to 3.89%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.49% [-7.03% to -0.47%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m783 [667 to 1,503])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,712,900 [527,961 to 6,411,134]",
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
   "value": "2,914,473 [259,203 to 4,013,615]",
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
   "value": "5,424 [3,311 to 7,713]",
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
   "value": "53,116 [11,858 to 94,309]",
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
   "value": "27,174 [6,325 to 46,887]",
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
