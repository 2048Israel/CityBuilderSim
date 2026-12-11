# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 165735b13 (2026-12-11T18:31Z), label WRS1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.313.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.69% [2.25% to 3.07%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (15/16 in band) | 2.55% [2.20% to 2.78%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.76% [1.04% to 4.46%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 2 [0 to 13]; 0 [0 to 11] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [13 to 44] | < 12 in every seed* | FAIL | 19 [12 to 43] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 12]; 100.00% [97.79% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 8]; 100.00% [95.49% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.26% [4.74% to 5.70%]; 0.88% [0.00% to 2.22%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.78% [2.34% to 3.14%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.14% [0.58% to 5.78%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.47% [0.57% to 5.87%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.85% [0.88% to 6.73%]; 1.85% [1.04% to 2.52%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.14% [0.58% to 5.78%]; longest spell 76 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.82% [0.48% to 7.75%]; 15.65% [7.77% to 22.20%]; 9.55% [5.33% to 13.58%]; 9.78% [5.47% to 16.57%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 4.25% [0.00% to 11.20%]; 4.40% [0.00% to 10.84%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 110.68% [19.18% to 263.97%]; 60.58% [-20.75% to 171.79%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.41% [0.19% to 7.53%]; 3.65% [-2.69% to 8.74%]; 20.87% [-0.35% to 56.99%]; 31.63% [-4.97% to 124.82%]; 12.09% [-8.35% to 106.18%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.95% [-0.04% to 4.69%]; 2.54% [-2.88% to 4.61%]; -2.87% [-6.92% to 5.25%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.63% [-0.11% to 4.57%]; 3.25% [-4.15% to 6.38%]; -0.71% [-6.83% to 7.17%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.92% [-9.40% to 2.64%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (12/16 below) | -1.58% [-7.90% to 2.92%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.06% [0.03% to 11.58%]; 6.82% [3.80% to 11.09%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.44% [-7.93% to 2.85%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 65.62% [3.47% to 145.31%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.35% [15.80% to 23.34%] | median ≥ 2.00%* | PASS | 19.62% [15.47% to 22.86%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.67% [0.77% to 3.40%]; -0.16% [-0.83% to 0.47%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.82% [0.82% to 4.07%]; 0.04% [-0.96% to 1.34%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 18.46% [1.29% to 25.89%]; 0.82% [0.72% to 3.20%]; -26.38% [-29.05% to -23.66%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.82% [-4.64% to -2.83%] | median ≤ -0.50%* | PASS | -3.29% [-5.20% to -2.23%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | -0.01% [-1.70% to 5.71%] | median ≥ +0.50%* | FAIL | 0.26% [-0.72% to 3.84%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.57% [-4.85% to -2.32%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.45% [-6.73% to -0.71%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.78% [0.29% to 2.00%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -19.79% [-40.73% to -14.26%]; -23.59% [-31.14% to -9.08%]; -47.04% [-54.39% to -30.51%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m771 [656 to 1,264]) | ≥ baseline 16 - 2* | PASS | 16/16 (m757 [621 to 1,097]) | PASS |
| AUTO2 | T2 | info | final population | 4,758,072 [1,407,118 to 7,547,670] | ≥ 75.00% of baseline 4,946,555* | PASS | 4,946,555 [2,837,928 to 6,826,646] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 0.33%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.41%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 43 total; 16/16 runs with failures (16/16 runs observed) | - | info | 49 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,563,418 [503,326 to 4,262,671] | ≥ 75.00% of baseline 2,951,036* | PASS | 2,951,036 [962,837 to 4,773,068] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.18% [68.71% to 107.69%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 0.49%] (16/16 runs observed) | - | info | 0.06% [0.00% to 0.66%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 16/16 runs with failures (16/16 runs observed) | - | info | 27 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,898 [3,475 to 9,532] | ≥ 75.00% of baseline 5,962* | PASS | 5,962 [2,858 to 12,638] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 103.00% [54.25% to 181.78%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.11% [0.00% to 1.26%] (16/16 runs observed) | - | info | 0.19% [0.00% to 6.81%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 13/16 runs with failures (16/16 runs observed) | - | info | 22 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 58,706 [13,342 to 152,445] | ≥ 75.00% of baseline 70,276* | PASS | 70,276 [17,351 to 97,369] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 101.07% [70.39% to 155.35%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 0.94%] (16/16 runs observed) | - | info | 0.10% [0.00% to 0.57%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 27 total; 15/16 runs with failures (16/16 runs observed) | - | info | 25 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 24,332 [9,861 to 56,824] | ≥ 75.00% of baseline 25,166* | PASS | 25,166 [12,750 to 54,390] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 75.96% [51.57% to 104.55%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.12% [0.00% to 0.94%] (16/16 runs observed) | - | info | 0.17% [0.00% to 1.02%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 15/16 runs with failures (16/16 runs observed) | - | info | 25 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) PASS -> FAIL
time per run (median s): AUTO2 365.1, ZERO_SLACK 298.1, ZERO_HOT 30.2, SHOCK 95.2, HIGH 83.1; total 229.7 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4758071.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2056976.9612359847,
     "budget_revenue_sum": 3129828256.5258627,
     "cb_remittance_share": 0.0006572171993613629,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2145803.142570066,
     "budget_revenue_sum": 3859434723.848641,
     "cb_remittance_share": 0.000555988971470481,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1585488.9448995874,
     "budget_revenue_sum": 6000379722.633039,
     "cb_remittance_share": 0.000264231435040557,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 471232.902281,
     "budget_revenue_sum": 7936773164.941344,
     "cb_remittance_share": 5.9373361501945175e-05,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 126639.135189369,
     "budget_revenue_sum": 4879647076.004891,
     "cb_remittance_share": 2.5952519355775242e-05,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9951.5525547702,
     "budget_revenue_sum": 4078434952.6405272,
     "cb_remittance_share": 2.44004199412993e-06,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5401802.07215,
     "budget_revenue_sum": 1955797846.7277312,
     "cb_remittance_share": 0.002761942948852214,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 362.774144816,
     "budget_revenue_sum": 5138946063.7107725,
     "cb_remittance_share": 7.059310222727752e-08,
     "bank_failures": 7
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6634146.9541743,
     "budget_revenue_sum": 4519556509.461467,
     "cb_remittance_share": 0.0014678756511365756,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3904180.71517562,
     "budget_revenue_sum": 5758080296.477044,
     "cb_remittance_share": 0.0006780351287501683,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 202721.7009742292,
     "budget_revenue_sum": 1498976014.7528956,
     "cb_remittance_share": 0.00013524012324349808,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3849679.77831028,
     "budget_revenue_sum": 5555269433.976102,
     "cb_remittance_share": 0.0006929780497711933,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 64541.774260273,
     "budget_revenue_sum": 4465902002.209195,
     "cb_remittance_share": 1.4452125064174144e-05,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 10050572.870242972,
     "budget_revenue_sum": 3076847814.796642,
     "cb_remittance_share": 0.0032665160824365456,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1726433.689896838,
     "budget_revenue_sum": 4093594492.7032647,
     "cb_remittance_share": 0.0004217402805710642,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7054686.107124157,
     "budget_revenue_sum": 2527155719.960888,
     "cb_remittance_share": 0.002791551803239628,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2563418.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1136016.9069091848,
     "budget_revenue_sum": 821512040.6808627,
     "cb_remittance_share": 0.0013828365874804013,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 951385.801417766,
     "budget_revenue_sum": 634318093.4036409,
     "cb_remittance_share": 0.0014998560049151283,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1202985.0534955875,
     "budget_revenue_sum": 2474984743.913039,
     "cb_remittance_share": 0.00048605756316446024,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 471232.902281,
     "budget_revenue_sum": 3499968850.771344,
     "cb_remittance_share": 0.0001346391703392294,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 172929.616435769,
     "budget_revenue_sum": 1839793691.844891,
     "cb_remittance_share": 9.39940261792942e-05,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 343610.7578997702,
     "budget_revenue_sum": 1896288667.430527,
     "cb_remittance_share": 0.00018120171459198937,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1442313.97777,
     "budget_revenue_sum": 321921245.9707312,
     "cb_remittance_share": 0.004480331745178241,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 27788.143547816002,
     "budget_revenue_sum": 1381305511.8607728,
     "cb_remittance_share": 2.011730446972753e-05,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 128845.689826,
     "budget_revenue_sum": 1145609013.8444664,
     "cb_remittance_share": 0.00011246916554332622,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3904180.71517562,
     "budget_revenue_sum": 1964642059.1870441,
     "cb_remittance_share": 0.0019872224036530826,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 18668.5491556292,
     "budget_revenue_sum": 564250529.8008955,
     "cb_remittance_share": 3.308556779240719e-05,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4122516.79514878,
     "budget_revenue_sum": 1789527241.6561015,
     "cb_remittance_share": 0.002303690438002852,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 76537.273203873,
     "budget_revenue_sum": 1557511324.300195,
     "cb_remittance_share": 4.9140749097450025e-05,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6323783.296307972,
     "budget_revenue_sum": 1301638827.646642,
     "cb_remittance_share": 0.0048583241080333685,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 414821.084711838,
     "budget_revenue_sum": 903878015.7162645,
     "cb_remittance_share": 0.0004589348092321056,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1502204.408184157,
     "budget_revenue_sum": 604994591.7858881,
     "cb_remittance_share": 0.0024830046889341415,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5897.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 403.18273501,
     "budget_revenue_sum": 86470.697036068,
     "cb_remittance_share": 0.004662651612971588,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 559.4967379496001,
     "budget_revenue_sum": 44292.487561081,
     "cb_remittance_share": 0.012631865328810742,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 182.1130022442,
     "budget_revenue_sum": 168762.053006298,
     "cb_remittance_share": 0.0010791110856977059,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 110584.719665659,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 89323.835960668,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 57751.742785281,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 125334.782546178,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 65138.423440239,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 40355.232628178,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 188.104080396,
     "budget_revenue_sum": 104019.349957541,
     "cb_remittance_share": 0.001808356622808939,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 171.18471729646,
     "budget_revenue_sum": 55316.770845798,
     "cb_remittance_share": 0.003094626000018286,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 83293.496644459,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 377.4990239218,
     "budget_revenue_sum": 73245.127169868,
     "cb_remittance_share": 0.005153913147646192,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 549.4786888931,
     "budget_revenue_sum": 56036.835318081,
     "cb_remittance_share": 0.009805669534585648,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 207.66327249546,
     "budget_revenue_sum": 178551.157751598,
     "cb_remittance_share": 0.0011630463510315797,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 577.63348902965,
     "budget_revenue_sum": 68566.829670559,
     "cb_remittance_share": 0.00842438671592355,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 58706.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 494.7351453848,
     "budget_revenue_sum": 408005.334187668,
     "cb_remittance_share": 0.0012125702875179552,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 539.712267066,
     "budget_revenue_sum": 350533.901225881,
     "cb_remittance_share": 0.0015396863617998936,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 502.99383028754,
     "budget_revenue_sum": 1601065.347769298,
     "cb_remittance_share": 0.0003141619615891017,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2192428.411474359,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4167.0981967384,
     "budget_revenue_sum": 1774333.015418168,
     "cb_remittance_share": 0.002348543458600027,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1390.4337417322,
     "budget_revenue_sum": 1422945.727147081,
     "cb_remittance_share": 0.000977151633548199,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 339990.443114178,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 362.774144816,
     "budget_revenue_sum": 1010918.150992839,
     "cb_remittance_share": 0.00035885609973439854,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 447638.508341378,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 36275.28274266983,
     "budget_revenue_sum": 3843221.933001241,
     "cb_remittance_share": 0.009438768662090197,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 271.6007121292,
     "budget_revenue_sum": 288794.868316498,
     "cb_remittance_share": 0.0009404623901818974,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1583750.928181459,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 525.9797902729999,
     "budget_revenue_sum": 819070.893048968,
     "cb_remittance_share": 0.0006421663799027886,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 522.215633424,
     "budget_revenue_sum": 1224452.637811881,
     "cb_remittance_share": 0.0004264890427752344,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 547.817817318,
     "budget_revenue_sum": 643919.996135498,
     "cb_remittance_share": 0.0008507544735460032,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 549.306924157,
     "budget_revenue_sum": 495220.063205059,
     "cb_remittance_share": 0.0011092178305577756,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 24332.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 494.7351453848,
     "budget_revenue_sum": 223659.092137668,
     "cb_remittance_share": 0.002212005515430947,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 539.712267066,
     "budget_revenue_sum": 234475.961416881,
     "cb_remittance_share": 0.002301780804329154,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 502.99383028754,
     "budget_revenue_sum": 487565.284659298,
     "cb_remittance_share": 0.0010316440610389707,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 526836.181704359,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3876.5896233749,
     "budget_revenue_sum": 412819.019603168,
     "cb_remittance_share": 0.009390530569791486,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 279.9646671022,
     "budget_revenue_sum": 549380.395807081,
     "cb_remittance_share": 0.0005096007597630252,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 219962.704226178,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 362.774144816,
     "budget_revenue_sum": 424183.250472839,
     "cb_remittance_share": 0.0008552297725372561,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 200421.063434378,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 706.35672934983,
     "budget_revenue_sum": 603596.191246241,
     "cb_remittance_share": 0.0011702471612543147,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 271.6007121292,
     "budget_revenue_sum": 182195.886432498,
     "cb_remittance_share": 0.001490707158362907,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 316532.850011459,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 525.9797902729999,
     "budget_revenue_sum": 242237.269675968,
     "cb_remittance_share": 0.002171341309190712,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 388.34052397199997,
     "budget_revenue_sum": 319176.927868881,
     "cb_remittance_share": 0.0012166935955080426,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 523.378539893,
     "budget_revenue_sum": 286859.870176498,
     "cb_remittance_share": 0.001824509435812607,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 549.306924157,
     "budget_revenue_sum": 229244.332063059,
     "cb_remittance_share": 0.002396163600703115,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.69% [2.25% to 3.07%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [13 to 44]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 12]; 100.00% [97.79% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.14% [0.58% to 5.78%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.95% [-0.04% to 4.69%]; 2.54% [-2.88% to 4.61%]; -2.87% [-6.92% to 5.25%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.92% [-9.40% to 2.64%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.35% [15.80% to 23.34%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.67% [0.77% to 3.40%]; -0.16% [-0.83% to 0.47%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.82% [-4.64% to -2.83%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "-0.01% [-1.70% to 5.71%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.57% [-4.85% to -2.32%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m771 [656 to 1,264])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,758,072 [1,407,118 to 7,547,670]",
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
   "value": "2,563,418 [503,326 to 4,262,671]",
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
   "value": "5,898 [3,475 to 9,532]",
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
   "value": "58,706 [13,342 to 152,445]",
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
   "value": "24,332 [9,861 to 56,824]",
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
