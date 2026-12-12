# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit fb9875e8c (2026-12-11T23:34Z), label WRS1b, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.316.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.65% [2.33% to 2.97%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (16/16 in band) | 2.69% [2.15% to 3.07%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.74% [1.82% to 4.65%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 5 [0 to 20]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 25 [15 to 44] | < 12 in every seed* | FAIL | 20 [13 to 36] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 1 [0 to 21]; 98.92% [88.09% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 8]; 99.07% [92.85% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.43% [5.01% to 5.85%]; 0.83% [0.00% to 7.31%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.76% [2.42% to 3.08%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.31% [1.10% to 4.79%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.82% [1.62% to 5.06%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.84% [1.11% to 6.00%]; 1.87% [1.02% to 2.29%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.31% [1.10% to 4.79%]; longest spell 89 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.30% [-0.01% to 8.09%]; 16.66% [7.51% to 24.43%]; 9.77% [5.90% to 14.64%]; 10.97% [4.57% to 16.83%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.31% [2.13% to 12.64%]; 10.36% [4.35% to 12.85%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 111.22% [24.85% to 211.71%]; 60.87% [15.93% to 143.03%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.04% [0.72% to 8.12%]; 1.42% [-0.02% to 6.13%]; 0.98% [-1.19% to 98.01%]; 14.28% [-21.77% to 124.91%]; 5.99% [-11.07% to 100.54%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.10% [-0.12% to 7.14%]; 0.44% [-2.58% to 5.47%]; -0.35% [-6.49% to 4.42%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.23% [-0.31% to 5.18%]; 1.55% [-4.35% to 5.32%]; -0.61% [-6.97% to 4.36%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.63% [-5.53% to 3.20%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -2.22% [-6.90% to 2.65%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.78% [0.63% to 10.55%]; 6.22% [3.67% to 11.54%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.64% [-12.16% to 0.50%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 37.53% [-11.58% to 163.91%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.37% [15.79% to 22.45%] | median ≥ 2.00%* | PASS | 18.78% [13.61% to 22.95%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.51% [0.32% to 3.77%]; -0.16% [-2.09% to 1.99%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.85% [0.41% to 3.27%]; -0.09% [-0.82% to 1.51%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 20.09% [4.32% to 48.14%]; 1.64% [0.69% to 10.75%]; -26.56% [-29.51% to -10.42%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.29% [-5.03% to -1.65%] | median ≤ -0.50%* | PASS | -3.17% [-5.36% to -1.73%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.99% [-0.17% to 6.66%] | median ≥ +0.50%* | PASS | 0.18% [-4.18% to 6.03%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.86% [-4.52% to -1.61%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.94% [-6.01% to -0.92%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.96% [0.49% to 1.91%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -20.01% [-39.01% to -8.76%]; -20.17% [-38.29% to 12.45%]; -40.14% [-59.62% to -30.47%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m758 [676 to 1,050]) | ≥ baseline 16 - 2* | PASS | 16/16 (m781 [623 to 1,207]) | PASS |
| AUTO2 | T2 | info | final population | 6,420,677 [4,879,511 to 10,280,815] | ≥ 75.00% of baseline 6,628,887* | PASS | 6,628,887 [4,756,295 to 8,896,020] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.11%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.29%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 39 total; 15/16 runs with failures (16/16 runs observed) | - | info | 31 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,764,492 [1,908,481 to 5,218,512] | ≥ 75.00% of baseline 3,499,552* | PASS | 3,499,552 [2,166,168 to 6,252,129] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 105.22% [83.35% to 112.50%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 0.40%] (16/16 runs observed) | - | info | 0.11% [0.00% to 0.46%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 37 total; 15/16 runs with failures (16/16 runs observed) | - | info | 23 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 4,784 [3,594 to 7,829] | ≥ 75.00% of baseline 5,591* | PASS | 5,591 [4,014 to 9,415] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 99.66% [58.23% to 138.43%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 1.66%] (16/16 runs observed) | - | info | 0.15% [0.00% to 0.78%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 19 total; 14/16 runs with failures (16/16 runs observed) | - | info | 18 total; 10/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 59,608 [17,176 to 130,850] | ≥ 75.00% of baseline 55,907* | PASS | 55,907 [22,167 to 271,640] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 100.75% [67.70% to 153.65%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 0.69%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.20%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 32 total; 14/16 runs with failures (16/16 runs observed) | - | info | 18 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 27,553 [6,445 to 39,372] | ≥ 75.00% of baseline 22,732* | PASS | 22,732 [13,635 to 91,248] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 74.41% [64.19% to 89.61%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.68%] (16/16 runs observed) | - | info | 0.10% [0.00% to 0.53%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 14/16 runs with failures (16/16 runs observed) | - | info | 17 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) PASS -> FAIL
changed verdict HIGH R2 (info) FAIL -> PASS
time per run (median s): AUTO2 347.2, ZERO_SLACK 279.4, ZERO_HOT 34.5, SHOCK 97.7, HIGH 76.9; total 228.0 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6420677.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3827318.3987344527,
     "budget_revenue_sum": 4800010156.819028,
     "cb_remittance_share": 0.0007973563125272261,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 107788.842802808,
     "budget_revenue_sum": 7231890836.228134,
     "cb_remittance_share": 1.4904655676332962e-05,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 693689.5778453,
     "budget_revenue_sum": 9767136168.165499,
     "cb_remittance_share": 7.102282244270087e-05,
     "bank_failures": 10
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2881.22052235,
     "budget_revenue_sum": 5379745474.694335,
     "cb_remittance_share": 5.355681855029962e-07,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 854.3099898207,
     "budget_revenue_sum": 3860985690.794202,
     "cb_remittance_share": 2.2126732866626322e-07,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4100279.085806744,
     "budget_revenue_sum": 6560515175.240411,
     "cb_remittance_share": 0.0006249934610747226,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8830806.919431001,
     "budget_revenue_sum": 9387310311.78655,
     "cb_remittance_share": 0.0009407174820185913,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5643144.98197821,
     "budget_revenue_sum": 6019550218.003126,
     "cb_remittance_share": 0.000937469541345602,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 964708.362045923,
     "budget_revenue_sum": 5269147812.603439,
     "cb_remittance_share": 0.00018308622121748167,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5466062.463231257,
     "budget_revenue_sum": 4873674452.604217,
     "cb_remittance_share": 0.0011215485392772802,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 128184.0395737,
     "budget_revenue_sum": 9210057024.889715,
     "cb_remittance_share": 1.3917833432224046e-05,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1653963.73681516,
     "budget_revenue_sum": 2750575512.917918,
     "cb_remittance_share": 0.0006013155170790313,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1616497.8154193999,
     "budget_revenue_sum": 5650698878.151824,
     "cb_remittance_share": 0.00028607042248694525,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1503156.7454536543,
     "budget_revenue_sum": 5221549511.4607725,
     "cb_remittance_share": 0.00028787560898434027,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2446464.7972976607,
     "budget_revenue_sum": 13577881363.889376,
     "cb_remittance_share": 0.00018018015710492792,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2709415.892516,
     "budget_revenue_sum": 3394389094.1698093,
     "cb_remittance_share": 0.0007982042769256134,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3764491.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1249834.8674311826,
     "budget_revenue_sum": 1557989758.4660275,
     "cb_remittance_share": 0.0008022099379278016,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 107788.842802808,
     "budget_revenue_sum": 2360699911.588134,
     "cb_remittance_share": 4.565969705581693e-05,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 693689.5778453,
     "budget_revenue_sum": 3208022171.3654995,
     "cb_remittance_share": 0.0002162359051122237,
     "bank_failures": 10
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2881.22052235,
     "budget_revenue_sum": 2168740271.274335,
     "cb_remittance_share": 1.3285226269427906e-06,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 854.3099898207,
     "budget_revenue_sum": 1188400643.8842018,
     "cb_remittance_share": 7.188737184022802e-07,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4100279.085806744,
     "budget_revenue_sum": 2428071836.0904107,
     "cb_remittance_share": 0.001688697601471651,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9074881.619694,
     "budget_revenue_sum": 2265860788.8165503,
     "cb_remittance_share": 0.004005048176165215,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3582832.5841942094,
     "budget_revenue_sum": 2298973982.823126,
     "cb_remittance_share": 0.0015584485126684702,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1493263.567375923,
     "budget_revenue_sum": 2107545341.9934397,
     "cb_remittance_share": 0.0007085321191540805,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5466062.463231257,
     "budget_revenue_sum": 1884226425.8442168,
     "cb_remittance_share": 0.0029009583923982063,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 128184.0395737,
     "budget_revenue_sum": 3095630991.239715,
     "cb_remittance_share": 4.140804893620923e-05,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1400421.69800736,
     "budget_revenue_sum": 1097359342.415918,
     "cb_remittance_share": 0.0012761742155711982,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 866897.377372,
     "budget_revenue_sum": 2288008344.3518243,
     "cb_remittance_share": 0.00037888733208164306,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 461527.69618675427,
     "budget_revenue_sum": 2130610689.2207727,
     "cb_remittance_share": 0.00021661756346277818,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2446464.7972976607,
     "budget_revenue_sum": 4064311608.419375,
     "cb_remittance_share": 0.0006019382943546249,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2527997.062482,
     "budget_revenue_sum": 1177349147.2998095,
     "cb_remittance_share": 0.0021471940318467404,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 4784.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 395.1319002103,
     "budget_revenue_sum": 108843.180411258,
     "cb_remittance_share": 0.0036302862404177802,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 53.169521037,
     "budget_revenue_sum": 49235.180207071004,
     "cb_remittance_share": 0.0010799091384124549,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 59128.103178718,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 74376.150192639,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 40136.249784778,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 831.7815405206,
     "budget_revenue_sum": 50202.555144371,
     "cb_remittance_share": 0.016568510071421415,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 58882.008385028,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 227.4919014503,
     "budget_revenue_sum": 46255.747772469,
     "cb_remittance_share": 0.004918132608499329,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 323.24268606472003,
     "budget_revenue_sum": 112648.399239028,
     "cb_remittance_share": 0.0028694831728485835,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 77168.705160231,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 26855.090423708,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 116417.562453439,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 62427.776328458,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 178.964879533,
     "budget_revenue_sum": 71726.568832771,
     "cb_remittance_share": 0.0024950988517274944,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 274.65031428341,
     "budget_revenue_sum": 95853.033239708,
     "cb_remittance_share": 0.0028653273141244066,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 56345.078907539,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 59608.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 781.9866263426,
     "budget_revenue_sum": 429448.769619558,
     "cb_remittance_share": 0.0018209078280404664,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1058.3705570556,
     "budget_revenue_sum": 1799626.631355971,
     "cb_remittance_share": 0.0005881056318099415,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2315.56610104,
     "budget_revenue_sum": 2844606.555826818,
     "cb_remittance_share": 0.0008140198145493459,
     "bank_failures": 10
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5383.2294578,
     "budget_revenue_sum": 1633017.428429739,
     "cb_remittance_share": 0.003296492348508707,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 883.876701248,
     "budget_revenue_sum": 865827.282068678,
     "cb_remittance_share": 0.001020846443110683,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1004.7848417441,
     "budget_revenue_sum": 327363.248246571,
     "cb_remittance_share": 0.00306932695446403,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 883184.960400128,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 42.7935023092,
     "budget_revenue_sum": 761207.021885769,
     "cb_remittance_share": 5.621795527212285e-05,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 758.522329293,
     "budget_revenue_sum": 996097.785183728,
     "cb_remittance_share": 0.000761493841845148,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6020.87885924,
     "budget_revenue_sum": 2699652.898271931,
     "cb_remittance_share": 0.002230241844458601,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2679.51263974,
     "budget_revenue_sum": 387704.646410008,
     "cb_remittance_share": 0.006911221375733381,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1711.0567999352,
     "budget_revenue_sum": 896198.121834039,
     "cb_remittance_share": 0.0019092394396381688,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 379461.476322258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 603.2672526543,
     "budget_revenue_sum": 1418165.873152771,
     "cb_remittance_share": 0.0004253855378095912,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 500.3881272507,
     "budget_revenue_sum": 3561966.168144908,
     "cb_remittance_share": 0.00014048087590660778,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 954465.756639539,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 27553.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 781.9866263426,
     "budget_revenue_sum": 260630.788678558,
     "cb_remittance_share": 0.0030003616622096105,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 997.133652965,
     "budget_revenue_sum": 385732.483178971,
     "cb_remittance_share": 0.002585039363932316,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 801882.974141668,
     "cb_remittance_share": 0.0,
     "bank_failures": 10
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 481448.086776739,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1026.977740379,
     "budget_revenue_sum": 316481.526333678,
     "cb_remittance_share": 0.0032449847935080416,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1004.7848417441,
     "budget_revenue_sum": 181960.763244571,
     "cb_remittance_share": 0.0055219862998353245,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 279295.699614128,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 42.7935023092,
     "budget_revenue_sum": 262540.757210769,
     "cb_remittance_share": 0.0001629975580318951,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 386.777233923,
     "budget_revenue_sum": 273127.759815728,
     "cb_remittance_share": 0.0014161037097948164,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 462808.375341931,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 67662.731652008,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1603.15438313,
     "budget_revenue_sum": 234465.875731039,
     "cb_remittance_share": 0.006837474230019783,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 182348.743099258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 603.2672526543,
     "budget_revenue_sum": 524360.788892771,
     "cb_remittance_share": 0.0011504812438934387,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 500.3881272507,
     "budget_revenue_sum": 805423.064334908,
     "cb_remittance_share": 0.0006212736503441258,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 295697.922003539,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.65% [2.33% to 2.97%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "25 [15 to 44]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "1 [0 to 21]; 98.92% [88.09% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.31% [1.10% to 4.79%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.10% [-0.12% to 7.14%]; 0.44% [-2.58% to 5.47%]; -0.35% [-6.49% to 4.42%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.63% [-5.53% to 3.20%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.37% [15.79% to 22.45%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.51% [0.32% to 3.77%]; -0.16% [-2.09% to 1.99%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.29% [-5.03% to -1.65%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.99% [-0.17% to 6.66%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.86% [-4.52% to -1.61%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m758 [676 to 1,050])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,420,677 [4,879,511 to 10,280,815]",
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
   "value": "3,764,492 [1,908,481 to 5,218,512]",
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
   "value": "4,784 [3,594 to 7,829]",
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
   "value": "59,608 [17,176 to 130,850]",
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
   "value": "27,553 [6,445 to 39,372]",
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
