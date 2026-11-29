# Ensemble baseline: 0.9.225

The ensemble on the model of **0.9.225**: classes snapshot of commit 6f6bfdaa8 (2026-11-29T18:17Z), label ASH4-A, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.225.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.80% [2.20% to 3.16%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (13/16 in band) | 2.99% [2.22% to 3.34%] | FAIL |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.67% [1.25% to 5.63%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [3 to 21]; 0 [0 to 5] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 14 [7 to 24] | < 12 in every seed* | FAIL | 12 [7 to 33] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 3]; 98.70% [93.50% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 13]; 98.89% [91.66% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 4.87% [4.38% to 5.49%]; 21.44% [18.06% to 27.55%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.85% [2.27% to 3.22%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.34% [0.93% to 5.08%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.76% [1.13% to 5.85%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.31% [0.89% to 6.68%]; 1.96% [0.96% to 2.59%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.34% [0.93% to 5.08%]; longest spell 91 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.98% [0.77% to 8.77%]; 15.66% [9.48% to 27.40%]; 8.62% [6.07% to 12.10%]; 9.66% [6.66% to 16.71%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.72% [1.20% to 13.82%]; 10.83% [4.54% to 14.28%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 90.94% [19.31% to 247.96%]; 38.87% [14.90% to 110.76%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.66% [0.72% to 10.91%]; 5.15% [-1.57% to 9.70%]; 8.38% [-8.20% to 49.03%]; 32.80% [-22.03% to 179.05%]; 16.16% [-7.14% to 179.38%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.83% [-0.87% to 4.25%]; 3.24% [-3.73% to 6.75%]; -0.00% [-7.00% to 8.27%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.32% [-0.69% to 3.88%]; 3.22% [-1.99% to 9.04%]; 0.91% [-4.69% to 10.97%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | 0.13% [-2.47% to 2.94%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | 1.19% [-8.19% to 4.63%] | FAIL |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.53% [0.68% to 11.30%]; 4.59% [2.59% to 8.36%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.52% [-7.99% to 5.94%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 58.48% [-9.60% to 257.85%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.02% [14.69% to 20.93%] | median ≥ 2.00%* | PASS | 18.57% [15.73% to 19.87%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.40% [1.02% to 5.11%]; 0.23% [-1.12% to 1.84%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.39% [1.35% to 3.91%]; -0.06% [-1.61% to 0.72%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.62% [16.35% to 29.55%]; 1.95% [0.31% to 25.11%]; -28.55% [-36.59% to -13.95%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.24% [-4.31% to -1.44%] | median ≤ -0.50%* | PASS | -2.64% [-4.47% to -1.21%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.88% [0.02% to 3.70%] | median ≥ +0.50%* | PASS | 0.43% [-0.32% to 2.07%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.29% [-5.45% to -0.76%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -1.90% [-4.29% to -0.39%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.45% [0.74% to 4.14%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -22.97% [-42.99% to -11.04%]; -7.79% [-27.36% to 17.24%]; -45.40% [-58.20% to -29.72%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m543 [458 to 1,035]) | ≥ baseline 16 - 2* | PASS | 16/16 (m538 [450 to 731]) | PASS |
| AUTO2 | T2 | info | final population | 6,951,929 [3,139,353 to 9,609,154] | ≥ 75.00% of baseline 7,360,622* | PASS | 7,360,622 [4,695,390 to 12,706,385] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.01% to 0.70%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.42%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 32 total; 16/16 runs with failures (16/16 runs observed) | - | info | 84 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,336,256 [1,295,266 to 7,703,510] | ≥ 75.00% of baseline 5,998,940* | PASS | 5,998,940 [3,505,766 to 8,122,052] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.42% [82.64% to 138.03%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.01% to 0.57%] (16/16 runs observed) | - | info | 0.08% [0.02% to 0.83%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 29 total; 15/16 runs with failures (16/16 runs observed) | - | info | 60 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 13,095 [5,838 to 35,891] | ≥ 75.00% of baseline 15,555* | PASS | 15,555 [9,548 to 21,763] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 97.04% [24.16% to 278.76%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.19% [0.00% to 10.04%] (16/16 runs observed) | - | info | 0.15% [0.00% to 3.72%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 14/16 runs with failures (16/16 runs observed) | - | info | 22 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 277,120 [14,542 to 1,166,826] | ≥ 75.00% of baseline 245,108* | PASS | 245,108 [58,095 to 775,621] | FAIL |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 103.24% [92.96% to 145.49%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 2.15% [0.04% to 9.01%] (16/16 runs observed) | - | info | 0.70% [0.01% to 7.19%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 15/16 runs with failures (16/16 runs observed) | - | info | 54 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 132,642 [12,646 to 430,516] | ≥ 75.00% of baseline 114,255* | PASS | 114,255 [23,546 to 312,328] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 83.63% [61.64% to 98.23%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.23% [0.05% to 9.51%] (16/16 runs observed) | - | info | 0.12% [0.00% to 2.68%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 29 total; 15/16 runs with failures (16/16 runs observed) | - | info | 53 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) FAIL -> PASS
changed verdict AUTO2 A3 (info) FAIL -> PASS
changed verdict ZERO_HOT H2 (info) FAIL -> VACUOUS
changed verdict HIGH R2 (info) FAIL -> PASS
changed verdict SHOCK T2 (info) FAIL -> PASS
time per run (median s): AUTO2 456.5, ZERO_SLACK 402.7, ZERO_HOT 26.6, SHOCK 104.2, HIGH 71.4; total 277.9 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6951929.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 16114494.21381185,
     "budget_revenue_sum": 15020934529.06791,
     "cb_remittance_share": 0.001072802373422754,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 15450177.492406897,
     "budget_revenue_sum": 6568205306.843938,
     "cb_remittance_share": 0.002352267746001807,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2081841.381353926,
     "budget_revenue_sum": 16298955671.939491,
     "cb_remittance_share": 0.00012772851360888434,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2112478.646508051,
     "budget_revenue_sum": 11536229183.192947,
     "cb_remittance_share": 0.0001831169104706854,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 10560389.547419036,
     "budget_revenue_sum": 7345508634.73005,
     "cb_remittance_share": 0.0014376662083669491,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 760430.9402383988,
     "budget_revenue_sum": 6388595864.939457,
     "cb_remittance_share": 0.00011902943249417848,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4491340.357253718,
     "budget_revenue_sum": 9191270553.803106,
     "cb_remittance_share": 0.0004886528288948386,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2171104.571797331,
     "budget_revenue_sum": 17635225495.562477,
     "cb_remittance_share": 0.00012311181234079724,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8580334.189116955,
     "budget_revenue_sum": 10719620476.712194,
     "cb_remittance_share": 0.0008004326466368166,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5422471.1318941,
     "budget_revenue_sum": 11340772665.83133,
     "cb_remittance_share": 0.00047813947882329843,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1608885.3247665514,
     "budget_revenue_sum": 11582373203.869253,
     "cb_remittance_share": 0.0001389080887351377,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 54273004.68981673,
     "budget_revenue_sum": 7800268290.7431345,
     "cb_remittance_share": 0.006957838200799388,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1604107.523801619,
     "budget_revenue_sum": 12576031879.303564,
     "cb_remittance_share": 0.0001275527558451491,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 656556.022242519,
     "budget_revenue_sum": 13043454558.269136,
     "cb_remittance_share": 5.033605317590372e-05,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3456708.012672062,
     "budget_revenue_sum": 20407326404.103554,
     "cb_remittance_share": 0.00016938563848211782,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7817786.070920683,
     "budget_revenue_sum": 4303855857.044936,
     "cb_remittance_share": 0.001816460943533653,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5336256.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 16114494.21381185,
     "budget_revenue_sum": 7073904261.94791,
     "cb_remittance_share": 0.0022780198341805762,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8365695.420543187,
     "budget_revenue_sum": 1691522529.9439383,
     "cb_remittance_share": 0.004945660062133757,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2081841.381353926,
     "budget_revenue_sum": 6167342802.039493,
     "cb_remittance_share": 0.0003375588885160522,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2112478.646508051,
     "budget_revenue_sum": 4313203102.332948,
     "cb_remittance_share": 0.000489770269655385,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6354588.173001936,
     "budget_revenue_sum": 3197629125.3200502,
     "cb_remittance_share": 0.0019872811773835423,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4478558.581144399,
     "budget_revenue_sum": 1942292575.0194569,
     "cb_remittance_share": 0.0023058104833148193,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4491340.357253718,
     "budget_revenue_sum": 3265372902.5431056,
     "cb_remittance_share": 0.0013754448546307886,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2171104.571797331,
     "budget_revenue_sum": 5965724359.392478,
     "cb_remittance_share": 0.0003639297495163565,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8580334.189116955,
     "budget_revenue_sum": 3705297771.432194,
     "cb_remittance_share": 0.002315693560520625,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5422471.1318941,
     "budget_revenue_sum": 3245448316.2513304,
     "cb_remittance_share": 0.0016707926312495866,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1608885.3247665514,
     "budget_revenue_sum": 4199359721.3692527,
     "cb_remittance_share": 0.0003831263410418088,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 21489996.15639373,
     "budget_revenue_sum": 3766885370.9631343,
     "cb_remittance_share": 0.005704977465480737,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1604107.523801619,
     "budget_revenue_sum": 4908025016.183564,
     "cb_remittance_share": 0.00032683360792014836,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 658172.085566519,
     "budget_revenue_sum": 4777072608.2291355,
     "cb_remittance_share": 0.00013777728319069947,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3456708.012672062,
     "budget_revenue_sum": 6917085891.733554,
     "cb_remittance_share": 0.0004997347245323486,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7600255.192266784,
     "budget_revenue_sum": 1635914524.5949364,
     "cb_remittance_share": 0.004645875489215219,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 13095.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 507.3806225,
     "budget_revenue_sum": 109885.713924008,
     "cb_remittance_share": 0.004617348373883084,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1713.5071048121,
     "budget_revenue_sum": 110333.223968981,
     "cb_remittance_share": 0.015530291268329421,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 133.38100745,
     "budget_revenue_sum": 286004.561973659,
     "cb_remittance_share": 0.0004663597200323133,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 135857.59623978,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 225.0793691302,
     "budget_revenue_sum": 302667.32381002797,
     "cb_remittance_share": 0.0007436526886908783,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3394.5486244664103,
     "budget_revenue_sum": 133334.819005451,
     "cb_remittance_share": 0.025458831007432757,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 22717.475367395,
     "budget_revenue_sum": 502662.710998999,
     "cb_remittance_share": 0.045194272163626314,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 615.5066019902999,
     "budget_revenue_sum": 214468.36844567,
     "cb_remittance_share": 0.0028699178645834786,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 221884.623611208,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2464.14111882,
     "budget_revenue_sum": 154970.242166401,
     "cb_remittance_share": 0.015900737356879788,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 160995.308864449,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 310922.69436044,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 30.460232926,
     "budget_revenue_sum": 75694.652238538,
     "cb_remittance_share": 0.0004024093119552236,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 132.7300374573,
     "budget_revenue_sum": 131516.881824681,
     "cb_remittance_share": 0.001009224333908982,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 34768.3811109,
     "budget_revenue_sum": 346237.395463699,
     "cb_remittance_share": 0.10041775257792819,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1813.8909051301,
     "budget_revenue_sum": 104274.54228945001,
     "cb_remittance_share": 0.017395337973242015,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 277119.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 478790.96491015,
     "budget_revenue_sum": 38562191.69544012,
     "cb_remittance_share": 0.01241607242377683,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9571.3946812952,
     "budget_revenue_sum": 411642.210182281,
     "cb_remittance_share": 0.023251732802272274,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2457988.491692786,
     "budget_revenue_sum": 39095374.44449216,
     "cb_remittance_share": 0.06287159354830205,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 458107.47461093,
     "budget_revenue_sum": 8973799.59878778,
     "cb_remittance_share": 0.051049443389934085,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 62081.2768735029,
     "budget_revenue_sum": 10114635.310799329,
     "cb_remittance_share": 0.006137767202265725,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 598.9056532418,
     "budget_revenue_sum": 746691.336956751,
     "cb_remittance_share": 0.0008020792844372977,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2376.4269456893,
     "budget_revenue_sum": 4753874.779475799,
     "cb_remittance_share": 0.0004998926256848827,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1198354.123737831,
     "budget_revenue_sum": 20564736.97507817,
     "cb_remittance_share": 0.05827228061268582,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2503278.3384668143,
     "budget_revenue_sum": 27795544.890304208,
     "cb_remittance_share": 0.09006041609711422,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 24379.90258375,
     "budget_revenue_sum": 16394882.459730241,
     "cb_remittance_share": 0.001487043450517738,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 112427.6852589953,
     "budget_revenue_sum": 10705157.06478265,
     "cb_remittance_share": 0.010502198573886871,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 302742.606791625,
     "budget_revenue_sum": 8565165.87572424,
     "cb_remittance_share": 0.03534579612166894,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 178058.148192559,
     "budget_revenue_sum": 9021096.402344238,
     "cb_remittance_share": 0.019737971999311356,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 672312.864055666,
     "budget_revenue_sum": 18777048.09683588,
     "cb_remittance_share": 0.035805034986780344,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4631794.347639078,
     "budget_revenue_sum": 106588567.7735536,
     "cb_remittance_share": 0.04345488868449083,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 430.82978111884,
     "budget_revenue_sum": 1039224.46924645,
     "cb_remittance_share": 0.00041456854978716786,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 132641.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3566.23897115,
     "budget_revenue_sum": 5131425.210840118,
     "cb_remittance_share": 0.0006949802101015391,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 26417.8681047262,
     "budget_revenue_sum": 277659.482756281,
     "cb_remittance_share": 0.09514484375782983,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 61321.159062686,
     "budget_revenue_sum": 6714497.983992159,
     "cb_remittance_share": 0.009132649858392988,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2606.80028757,
     "budget_revenue_sum": 1242307.71429778,
     "cb_remittance_share": 0.0020983531355140183,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5052.4447016059,
     "budget_revenue_sum": 1958592.828050328,
     "cb_remittance_share": 0.0025796299410711784,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 547.1424103518,
     "budget_revenue_sum": 376918.066767751,
     "cb_remittance_share": 0.001451621608493863,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2094.6196272893,
     "budget_revenue_sum": 1289228.211495799,
     "cb_remittance_share": 0.0016247081847976805,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 10763.193668831,
     "budget_revenue_sum": 4354414.04507817,
     "cb_remittance_share": 0.002471789213751211,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2586.233200814019,
     "budget_revenue_sum": 4908588.522484208,
     "cb_remittance_share": 0.0005268792014175882,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 10326.805510709999,
     "budget_revenue_sum": 3539145.816930241,
     "cb_remittance_share": 0.002917880766966304,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4203.0445191553,
     "budget_revenue_sum": 2152706.372612649,
     "cb_remittance_share": 0.001952446730602763,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 782.119291325,
     "budget_revenue_sum": 1440294.39898924,
     "cb_remittance_share": 0.0005430273782039771,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 43982.771504839,
     "budget_revenue_sum": 2315051.114964238,
     "cb_remittance_share": 0.01899861787955314,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 12676.393052629,
     "budget_revenue_sum": 2761946.322975881,
     "cb_remittance_share": 0.004589659453979077,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 354868.363679658,
     "budget_revenue_sum": 19449288.773953598,
     "cb_remittance_share": 0.018245827279550507,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 430.41251354384,
     "budget_revenue_sum": 382516.00851645,
     "cb_remittance_share": 0.0011252143804729945,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.80% [2.20% to 3.16%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "14 [7 to 24]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 3]; 98.70% [93.50% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.34% [0.93% to 5.08%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.83% [-0.87% to 4.25%]; 3.24% [-3.73% to 6.75%]; -0.00% [-7.00% to 8.27%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "0.13% [-2.47% to 2.94%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.02% [14.69% to 20.93%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.40% [1.02% to 5.11%]; 0.23% [-1.12% to 1.84%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.24% [-4.31% to -1.44%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.88% [0.02% to 3.70%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.29% [-5.45% to -0.76%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m543 [458 to 1,035])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,951,929 [3,139,353 to 9,609,154]",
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
   "value": "5,336,256 [1,295,266 to 7,703,510]",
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
   "value": "13,095 [5,838 to 35,891]",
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
   "value": "277,120 [14,542 to 1,166,826]",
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
   "value": "132,642 [12,646 to 430,516]",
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
