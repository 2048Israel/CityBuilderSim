# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 069f1abb5 (2026-12-07T10:51Z), label RES5b, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.291.md` for T1, T2 and F1.
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.78% [2.32% to 3.12%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (14/16 in band) | 2.68% [2.04% to 3.40%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.69% [1.67% to 3.37%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 6 [0 to 23]; 0 [0 to 10] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [13 to 44] | < 12 in every seed* | FAIL | 22 [12 to 28] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 9]; 100.00% [96.75% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 10]; 100.00% [94.84% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.33% [4.63% to 5.86%]; 0.39% [0.00% to 2.08%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.87% [2.43% to 3.19%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.34% [0.22% to 6.08%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 3.21% [0.82% to 4.52%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.52% [0.61% to 7.65%]; 2.22% [1.32% to 2.63%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.34% [0.22% to 6.08%]; longest spell 72 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 5.06% [0.08% to 9.31%]; 17.54% [9.51% to 24.74%]; 10.14% [6.25% to 21.65%]; 12.02% [4.55% to 18.84%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 6.25% [0.29% to 10.33%]; 6.75% [0.02% to 10.68%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 138.11% [12.87% to 315.23%]; 57.76% [-28.68% to 149.52%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.57% [0.78% to 7.13%]; 1.59% [-1.87% to 4.40%]; 5.52% [-16.47% to 39.50%]; 11.88% [-25.00% to 88.28%]; 7.74% [-47.58% to 44.36%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.56% [-1.91% to 3.45%]; 0.45% [-2.26% to 3.28%]; -2.40% [-6.86% to 3.50%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.07% [-3.17% to 5.43%]; 1.37% [-1.97% to 7.92%]; -1.01% [-6.00% to 9.64%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.40% [-3.12% to 3.82%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would fail) | 0.22% [-5.54% to 5.39%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.17% [-0.12% to 8.13%]; 4.93% [1.31% to 8.07%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.20% [-9.67% to 4.06%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 20.85% [-19.62% to 85.30%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 21.35% [17.32% to 23.18%] | median ≥ 2.00%* | PASS | 21.02% [16.85% to 23.10%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.77% [-0.12% to 3.53%]; -0.13% [-1.15% to 0.95%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.77% [-0.05% to 3.34%]; -0.23% [-1.53% to 0.84%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 25.50% [-0.32% to 28.48%]; 1.81% [-0.06% to 9.42%]; -26.31% [-28.78% to -22.02%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.70% [-4.82% to -1.78%] | median ≤ -0.50%* | PASS | -3.90% [-5.26% to -0.95%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.97% [-0.70% to 4.36%] | median ≥ +0.50%* | PASS | 1.46% [-4.53% to 8.05%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.62% [-4.94% to -0.67%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.43% [-5.42% to -0.24%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.12% [0.32% to 2.24%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -20.26% [-34.84% to -14.94%]; -11.43% [-31.60% to 26.74%]; -44.55% [-54.41% to -35.18%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m734 [617 to 2,149]) | ≥ baseline 16 - 2* | PASS | 16/16 (m758 [627 to 1,256]) | PASS |
| AUTO2 | T2 | info | final population | 5,380,086 [154,891 to 7,068,395] | ≥ 75.00% of baseline 4,815,034* | PASS | 4,815,034 [3,439,486 to 9,043,274] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 6.28%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.28%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 71 total; 14/16 runs with failures (16/16 runs observed) | - | info | 54 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,093,878 [20,501 to 4,370,480] | ≥ 75.00% of baseline 3,004,578* | PASS | 3,004,578 [1,111,552 to 4,511,855] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.96% [81.12% to 119.61%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 15.61%] (16/16 runs observed) | - | info | 0.03% [0.00% to 1.25%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 45 total; 13/16 runs with failures (16/16 runs observed) | - | info | 36 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,726 [3,436 to 12,011] | ≥ 75.00% of baseline 6,342* | PASS | 6,342 [3,500 to 8,714] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 100.57% [64.80% to 165.72%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 0.88%] (16/16 runs observed) | - | info | 0.00% [0.00% to 0.88%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 13/16 runs with failures (16/16 runs observed) | - | info | 21 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 62,362 [6,623 to 182,189] | ≥ 75.00% of baseline 54,477* | PASS | 54,477 [17,266 to 108,037] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 98.69% [85.76% to 120.53%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.16% [0.00% to 7.37%] (16/16 runs observed) | - | info | 0.31% [0.00% to 2.76%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 39 total; 13/16 runs with failures (16/16 runs observed) | - | info | 31 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 29,688 [5,861 to 76,613] | ≥ 75.00% of baseline 21,935* | PASS | 21,935 [9,343 to 49,015] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 83.77% [68.23% to 127.23%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.34% [0.00% to 14.12%] (16/16 runs observed) | - | info | 0.87% [0.00% to 9.59%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 38 total; 12/16 runs with failures (16/16 runs observed) | - | info | 31 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdicts none
time per run (median s): AUTO2 344.4, ZERO_SLACK 280.9, ZERO_HOT 31.5, SHOCK 88.2, HIGH 71.8; total 216.6 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 5380085.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 169389.64297637512,
     "budget_revenue_sum": 965641478.4634863,
     "cb_remittance_share": 0.0001754167014924683,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3892810.72535009,
     "budget_revenue_sum": 61976918.01311447,
     "cb_remittance_share": 0.06281065354889641,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1020156.40757104,
     "budget_revenue_sum": 5139074498.313785,
     "cb_remittance_share": 0.00019850975266184022,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 6151682398.36095,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 85709.702093007,
     "budget_revenue_sum": 4273631742.2388773,
     "cb_remittance_share": 2.005547208148198e-05,
     "bank_failures": 12
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 20650988.75517092,
     "budget_revenue_sum": 11203096084.115973,
     "cb_remittance_share": 0.0018433287191431307,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 13563925.84305775,
     "budget_revenue_sum": 3993019377.29141,
     "cb_remittance_share": 0.003396909596832106,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7041.96811483,
     "budget_revenue_sum": 6885540320.49023,
     "cb_remittance_share": 1.0227183034386229e-06,
     "bank_failures": 11
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11344440.91758564,
     "budget_revenue_sum": 10973181757.587208,
     "cb_remittance_share": 0.0010338333191047102,
     "bank_failures": 11
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 268750.7763152697,
     "budget_revenue_sum": 5343635245.4908085,
     "cb_remittance_share": 5.029362296800727e-05,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3982091.02139932,
     "budget_revenue_sum": 10860705966.95547,
     "cb_remittance_share": 0.0003666512134215895,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4907009.2972603,
     "budget_revenue_sum": 4453955332.212744,
     "cb_remittance_share": 0.0011017194675866848,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7283358.4915882,
     "budget_revenue_sum": 7813509591.489705,
     "cb_remittance_share": 0.0009321494273867747,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11362798.1208759,
     "budget_revenue_sum": 13778801733.996067,
     "cb_remittance_share": 0.0008246579303656554,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1733966.695950068,
     "budget_revenue_sum": 4851347671.291726,
     "cb_remittance_share": 0.0003574195900679243,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 198802.486550399,
     "budget_revenue_sum": 6520727643.930799,
     "cb_remittance_share": 3.0487776427134698e-05,
     "bank_failures": 11
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3093878.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 83295.26142987511,
     "budget_revenue_sum": 260982422.05648637,
     "cb_remittance_share": 0.0003191604276392488,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 595921.17660479,
     "budget_revenue_sum": 3816349.274224471,
     "cb_remittance_share": 0.1561495381540749,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1192202.011191,
     "budget_revenue_sum": 1590189662.3037846,
     "cb_remittance_share": 0.0007497231553271447,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2660872918.7309504,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 178572.934820058,
     "budget_revenue_sum": 1598495990.7088776,
     "cb_remittance_share": 0.0001117130952207563,
     "bank_failures": 12
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1864612.03119992,
     "budget_revenue_sum": 4113924539.815972,
     "cb_remittance_share": 0.0004532441013814341,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1738109.08037475,
     "budget_revenue_sum": 1284164608.27241,
     "cb_remittance_share": 0.0013534939907065596,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7041.96811483,
     "budget_revenue_sum": 1563318349.97023,
     "cb_remittance_share": 4.504500388525535e-06,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6650540.253782539,
     "budget_revenue_sum": 2692589695.3272085,
     "cb_remittance_share": 0.002469941954143278,
     "bank_failures": 6
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 268750.7763152697,
     "budget_revenue_sum": 1630935526.8008084,
     "cb_remittance_share": 0.0001647832007451838,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 569831.0532653203,
     "budget_revenue_sum": 4935894511.14547,
     "cb_remittance_share": 0.00011544635971830766,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1775051.2742037,
     "budget_revenue_sum": 1050206263.532744,
     "cb_remittance_share": 0.0016901929990711356,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8052893.4804462,
     "budget_revenue_sum": 3162634512.4497046,
     "cb_remittance_share": 0.0025462611783770776,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 11364407.07699146,
     "budget_revenue_sum": 5079886399.306067,
     "cb_remittance_share": 0.002237138034926112,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 671006.402249838,
     "budget_revenue_sum": 1657892744.0517256,
     "cb_remittance_share": 0.00040473450689576263,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 198802.486550399,
     "budget_revenue_sum": 2083784801.7007985,
     "cb_remittance_share": 9.540451892543565e-05,
     "bank_failures": 4
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5726.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 463.9688481547,
     "budget_revenue_sum": 59263.930331958,
     "cb_remittance_share": 0.007828857208015875,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 97.99156729399999,
     "budget_revenue_sum": 35502.749817471,
     "cb_remittance_share": 0.0027601120419629603,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 68361.310366088,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 90474.532360339,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 58848.553671577996,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 55687.961003871,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 99113.882246578,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 57556.388976199,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 255.50746712071,
     "budget_revenue_sum": 56971.388943728,
     "cb_remittance_share": 0.004484838299678473,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 44.3329757851,
     "budget_revenue_sum": 82251.420675811,
     "cb_remittance_share": 0.0005389934352603555,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 569.687948448,
     "budget_revenue_sum": 64531.420219588,
     "cb_remittance_share": 0.008828070829829277,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 61788.027707689,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 69585.409457358,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 59045.808163351,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 244.85072615,
     "budget_revenue_sum": 147205.384723778,
     "cb_remittance_share": 0.0016633272390778884,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 77241.910461229,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 62362.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2226.89695447511,
     "budget_revenue_sum": 258084.618903358,
     "cb_remittance_share": 0.008628553549365104,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 11105.90954335,
     "budget_revenue_sum": 150645.376911471,
     "cb_remittance_share": 0.0737222062239358,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 679.7626624,
     "budget_revenue_sum": 1077652.481877588,
     "cb_remittance_share": 0.0006307809556710278,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 92.1056466,
     "budget_revenue_sum": 1637068.700030439,
     "cb_remittance_share": 5.626254206575901e-05,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2807.186553097,
     "budget_revenue_sum": 1889392.290797478,
     "cb_remittance_share": 0.0014857616212206187,
     "bank_failures": 12
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 35.1075744268,
     "budget_revenue_sum": 897565.893206971,
     "cb_remittance_share": 3.911420285964954e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3198.82451444,
     "budget_revenue_sum": 493924.882194978,
     "cb_remittance_share": 0.0064763380622263455,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3338.366587381,
     "budget_revenue_sum": 1667836.551738999,
     "cb_remittance_share": 0.002001614956753522,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 954.0658409389999,
     "budget_revenue_sum": 792950.831936328,
     "cb_remittance_share": 0.0012031841099267666,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2548.6971149297,
     "budget_revenue_sum": 2088142.958347411,
     "cb_remittance_share": 0.0012205568132877163,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1609.4619473652,
     "budget_revenue_sum": 914002.927518488,
     "cb_remittance_share": 0.0017608936458604993,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 460080.039722089,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 499045.239265758,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9031.72915517,
     "budget_revenue_sum": 3288211.237633051,
     "cb_remittance_share": 0.0027466998019480336,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 10697.925016222,
     "budget_revenue_sum": 4397108.094195678,
     "cb_remittance_share": 0.0024329456513347033,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8430.150414949,
     "budget_revenue_sum": 3400825.192168629,
     "cb_remittance_share": 0.002478854377567488,
     "bank_failures": 4
    }
   }
  },
  "HIGH": {
   "final_pop_median": 29687.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2226.89695447511,
     "budget_revenue_sum": 145908.628368358,
     "cb_remittance_share": 0.015262270500227925,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 16960.52333974,
     "budget_revenue_sum": 120151.982094471,
     "cb_remittance_share": 0.14115891426913438,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 317483.05167058797,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 553018.999030439,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1424.241826897,
     "budget_revenue_sum": 732388.949197478,
     "cb_remittance_share": 0.0019446522622407483,
     "bank_failures": 12
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 34.53555992,
     "budget_revenue_sum": 308139.502997971,
     "cb_remittance_share": 0.00011207767775307731,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3198.82451444,
     "budget_revenue_sum": 316588.985004978,
     "cb_remittance_share": 0.010104029722921983,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3312.67881067,
     "budget_revenue_sum": 415956.882329999,
     "cb_remittance_share": 0.007963995672132886,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 954.0658409389999,
     "budget_revenue_sum": 258181.986289328,
     "cb_remittance_share": 0.0036953230341556036,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2465.3238836097,
     "budget_revenue_sum": 389730.412412411,
     "cb_remittance_share": 0.0063257159438738,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1722.8021865632,
     "budget_revenue_sum": 179836.798243488,
     "cb_remittance_share": 0.009579809045702823,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 216600.403260089,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 193493.467637758,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7924.53898517,
     "budget_revenue_sum": 699277.178836051,
     "cb_remittance_share": 0.011332471908150097,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2877.839528812,
     "budget_revenue_sum": 921539.895355678,
     "cb_remittance_share": 0.0031228594044767507,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 994.689416249,
     "budget_revenue_sum": 655425.680508629,
     "cb_remittance_share": 0.0015176235015342896,
     "bank_failures": 4
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.78% [2.32% to 3.12%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [13 to 44]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 9]; 100.00% [96.75% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.34% [0.22% to 6.08%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.56% [-1.91% to 3.45%]; 0.45% [-2.26% to 3.28%]; -2.40% [-6.86% to 3.50%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.40% [-3.12% to 3.82%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "21.35% [17.32% to 23.18%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.77% [-0.12% to 3.53%]; -0.13% [-1.15% to 0.95%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.70% [-4.82% to -1.78%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.97% [-0.70% to 4.36%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.62% [-4.94% to -0.67%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m734 [617 to 2,149])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "5,380,086 [154,891 to 7,068,395]",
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
   "value": "3,093,878 [20,501 to 4,370,480]",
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
   "value": "5,726 [3,436 to 12,011]",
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
   "value": "62,362 [6,623 to 182,189]",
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
   "value": "29,688 [5,861 to 76,613]",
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
