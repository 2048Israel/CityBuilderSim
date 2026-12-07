# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 72b609114 (2026-12-07T06:13Z), label RES5, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.288.md` for T1, T2 and F1.
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.68% [2.31% to 3.14%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (13/16 in band) | 2.55% [2.28% to 3.61%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.64% [1.77% to 3.36%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 5 [0 to 20]; 0 [0 to 10] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 21 [11 to 36] | < 12 in every seed* | FAIL | 21 [13 to 32] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 6]; 99.54% [93.63% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 5]; 100.00% [98.79% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.28% [4.67% to 5.79%]; 0.37% [0.00% to 2.64%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.76% [2.40% to 3.22%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.99% [0.19% to 6.00%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.86% [1.80% to 8.01%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.79% [0.78% to 7.80%]; 1.83% [1.46% to 2.85%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.99% [0.19% to 6.00%]; longest spell 92 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.90% [0.40% to 9.26%]; 15.20% [8.43% to 24.47%]; 10.06% [6.95% to 12.93%]; 9.70% [7.56% to 18.60%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 5.91% [0.00% to 8.33%]; 6.26% [0.00% to 8.73%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 107.71% [16.82% to 322.78%]; 60.57% [-17.82% to 217.41%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.54% [0.78% to 7.13%]; 1.55% [-1.85% to 4.41%]; 5.94% [-6.25% to 39.39%]; 11.30% [-12.08% to 87.85%]; 7.18% [-36.88% to 45.18%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.60% [-0.68% to 3.44%]; 0.31% [-2.28% to 3.26%]; -2.46% [-6.85% to 3.51%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.07% [-3.17% to 5.43%]; 1.49% [-2.00% to 7.94%]; -1.01% [-6.00% to 9.64%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.52% [-3.69% to 3.92%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would fail) | 0.28% [-4.03% to 4.58%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.04% [1.13% to 8.46%]; 5.22% [1.64% to 9.39%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.29% [-9.02% to 4.02%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 20.28% [-12.32% to 86.10%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.75% [16.66% to 22.68%] | median ≥ 2.00%* | PASS | 20.74% [17.52% to 22.72%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.82% [-1.03% to 4.31%]; -0.20% [-1.16% to 0.64%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.91% [-0.30% to 3.56%]; -0.35% [-1.79% to 1.39%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 23.92% [5.19% to 28.14%]; 1.63% [0.17% to 7.77%]; -26.48% [-32.80% to -22.64%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.32% [-5.12% to -0.85%] | median ≤ -0.50%* | PASS | -4.12% [-5.46% to -1.60%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 1.13% [-0.34% to 5.85%] | median ≥ +0.50%* | PASS | 1.77% [-0.73% to 7.21%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.18% [-6.25% to -0.13%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.57% [-7.41% to 0.19%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.09% [0.33% to 1.53%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -19.84% [-37.77% to -5.37%]; -21.24% [-40.98% to 41.47%]; -45.71% [-59.60% to -24.11%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m780 [643 to 1,522]) | ≥ baseline 16 - 2* | PASS | 16/16 (m738 [626 to 1,430]) | PASS |
| AUTO2 | T2 | info | final population | 4,684,328 [956,344 to 6,711,109] | ≥ 75.00% of baseline 5,030,442* | PASS | 5,030,442 [968,331 to 8,177,836] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.60%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.20%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 67 total; 13/16 runs with failures (16/16 runs observed) | - | info | 79 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,746,598 [285,387 to 4,095,009] | ≥ 75.00% of baseline 3,125,596* | PASS | 3,125,596 [434,780 to 4,153,579] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.77% [74.99% to 130.30%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 1.47%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.22%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 29 total; 13/16 runs with failures (16/16 runs observed) | - | info | 34 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,683 [3,497 to 7,605] | ≥ 75.00% of baseline 6,601* | PASS | 6,601 [3,396 to 8,739] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 95.94% [55.00% to 179.33%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 0.87%] (16/16 runs observed) | - | info | 0.00% [0.00% to 0.83%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 24 total; 13/16 runs with failures (16/16 runs observed) | - | info | 22 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 53,616 [5,857 to 119,107] | ≥ 75.00% of baseline 70,195* | PASS | 70,195 [35,019 to 133,764] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 100.03% [82.17% to 128.40%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.14% [0.00% to 8.14%] (16/16 runs observed) | - | info | 0.15% [0.00% to 1.37%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 24 total; 12/16 runs with failures (16/16 runs observed) | - | info | 35 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 23,384 [4,857 to 49,675] | ≥ 75.00% of baseline 24,418* | PASS | 24,418 [17,799 to 49,418] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 82.42% [63.97% to 113.42%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.40% [0.00% to 14.83%] (16/16 runs observed) | - | info | 0.60% [0.00% to 10.59%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 11/16 runs with failures (16/16 runs observed) | - | info | 32 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdicts none
time per run (median s): AUTO2 333.6, ZERO_SLACK 233.8, ZERO_HOT 56.5, SHOCK 95.2, HIGH 72.0; total 215.7 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4684328.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 50047.54935309807,
     "budget_revenue_sum": 824529010.7026182,
     "cb_remittance_share": 6.0698348637181726e-05,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2214585.775934163,
     "budget_revenue_sum": 1275323983.444802,
     "cb_remittance_share": 0.0017364887704474144,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2546272.93332106,
     "budget_revenue_sum": 4317801640.029641,
     "cb_remittance_share": 0.0005897151248716419,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8873925.41979523,
     "budget_revenue_sum": 4843026251.403122,
     "cb_remittance_share": 0.0018323099977466104,
     "bank_failures": 14
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7726.859454647,
     "budget_revenue_sum": 3959090985.6069465,
     "cb_remittance_share": 1.9516751402626424e-06,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1667750.3061339,
     "budget_revenue_sum": 9803799068.832392,
     "cb_remittance_share": 0.00017011265677974825,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 38328270.36634235,
     "budget_revenue_sum": 6438838787.947845,
     "cb_remittance_share": 0.0059526681174383225,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 33811.4796909957,
     "budget_revenue_sum": 3779554708.7786865,
     "cb_remittance_share": 8.945889739990412e-06,
     "bank_failures": 5
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2674581.652262743,
     "budget_revenue_sum": 1213713307.4539406,
     "cb_remittance_share": 0.0022036354350215785,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1181329.9843997166,
     "budget_revenue_sum": 4541292486.537985,
     "cb_remittance_share": 0.000260130786092638,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12857582.889728267,
     "budget_revenue_sum": 7358744463.726898,
     "cb_remittance_share": 0.0017472522592823444,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4929830.8916293,
     "budget_revenue_sum": 3122709380.587679,
     "cb_remittance_share": 0.0015787030718502307,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 8846447746.975052,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 16383825.135100039,
     "budget_revenue_sum": 7210332170.708541,
     "cb_remittance_share": 0.00227227050671232,
     "bank_failures": 16
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 16348.7944301913,
     "budget_revenue_sum": 7685179926.983362,
     "cb_remittance_share": 2.1273144657016035e-06,
     "bank_failures": 8
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 34055.68528524,
     "budget_revenue_sum": 4718483454.482841,
     "cb_remittance_share": 7.2175065598428805e-06,
     "bank_failures": 6
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2746598.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 114058.84994747807,
     "budget_revenue_sum": 211853479.27391827,
     "cb_remittance_share": 0.0005383855405084211,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1166670.4136000231,
     "budget_revenue_sum": 190581921.73950195,
     "cb_remittance_share": 0.006121621625763086,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1053087395.119641,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4172810.50146963,
     "budget_revenue_sum": 1911376594.433122,
     "cb_remittance_share": 0.002183144082449752,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1010395.058129847,
     "budget_revenue_sum": 1326361654.5539463,
     "cb_remittance_share": 0.0007617794548423082,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1667750.3061339,
     "budget_revenue_sum": 2646069288.222392,
     "cb_remittance_share": 0.0006302746166009437,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 33362785.201926284,
     "budget_revenue_sum": 2263903917.7978454,
     "cb_remittance_share": 0.014736837963679607,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 92868.4736409957,
     "budget_revenue_sum": 1138351067.5086868,
     "cb_remittance_share": 8.158157557162129e-05,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2675643.358402963,
     "budget_revenue_sum": 518035666.20794064,
     "cb_remittance_share": 0.005164979040900543,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1206297.1067554166,
     "budget_revenue_sum": 1333193443.897985,
     "cb_remittance_share": 0.0009048177609008117,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 389458.93497026636,
     "budget_revenue_sum": 2388796368.6318984,
     "cb_remittance_share": 0.00016303563588943148,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4064752.7367176,
     "budget_revenue_sum": 1034997888.927679,
     "cb_remittance_share": 0.00392730534062145,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3087217046.695052,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 10892322.38350704,
     "budget_revenue_sum": 2317390537.058541,
     "cb_remittance_share": 0.004700253241446581,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 16348.7944301913,
     "budget_revenue_sum": 2182378146.6633625,
     "cb_remittance_share": 7.4912748073412335e-06,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 21606.69300174,
     "budget_revenue_sum": 1543825186.292841,
     "cb_remittance_share": 1.3995556746696014e-05,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5683.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 471.8588616172,
     "budget_revenue_sum": 59776.240816558,
     "cb_remittance_share": 0.007893752687882227,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 107.2270487436,
     "budget_revenue_sum": 35120.799261061,
     "cb_remittance_share": 0.0030530924978829956,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 67820.288765488,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 92681.725469739,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 94893.569127078,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 57350.112357361,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 110651.667817098,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 56176.655086429,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 272.25518377202,
     "budget_revenue_sum": 57476.122310448,
     "cb_remittance_share": 0.004736839801082571,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 44.9493492403,
     "budget_revenue_sum": 75379.512286981,
     "cb_remittance_share": 0.0005963072441908506,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 569.83334197,
     "budget_revenue_sum": 65582.367128988,
     "cb_remittance_share": 0.008688819371970007,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 60916.319956389,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 70320.051457758,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 59313.173188061,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 99238.079029118,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 77574.972220409,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 53616.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2090.592097098066,
     "budget_revenue_sum": 177268.928904258,
     "cb_remittance_share": 0.011793336316863422,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 11605.115977527,
     "budget_revenue_sum": 142644.917489961,
     "cb_remittance_share": 0.08135667349202078,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1026276.519530988,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1130295.850702939,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8078.294126903,
     "budget_revenue_sum": 1314096.744875278,
     "cb_remittance_share": 0.006147412021532492,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1073269.961538261,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3213.5233097627,
     "budget_revenue_sum": 538997.049270398,
     "cb_remittance_share": 0.005962042490051881,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2917.5261288457,
     "budget_revenue_sum": 2042666.419125729,
     "cb_remittance_share": 0.0014282929907343438,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 920.396918743,
     "budget_revenue_sum": 839081.949097648,
     "cb_remittance_share": 0.0010969094493485391,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1572.6100979167,
     "budget_revenue_sum": 1112896.794465081,
     "cb_remittance_share": 0.0014130781090735212,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3675.75054455394,
     "budget_revenue_sum": 210036.522426488,
     "cb_remittance_share": 0.01750053039390061,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 611660.051475989,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 404556.861028358,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4329.1760949386,
     "budget_revenue_sum": 1336879.955848661,
     "cb_remittance_share": 0.00323826838453151,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 13461.7569942453,
     "budget_revenue_sum": 3751346.079792418,
     "cb_remittance_share": 0.003588513751573198,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 141.03847008,
     "budget_revenue_sum": 1529018.527666009,
     "cb_remittance_share": 9.22411779373858e-05,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 23384.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2090.592097098066,
     "budget_revenue_sum": 124823.745921258,
     "cb_remittance_share": 0.016748352500307633,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 16895.826829597,
     "budget_revenue_sum": 113964.734916961,
     "cb_remittance_share": 0.14825486885840553,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 383923.788095988,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 395405.756304939,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7726.859454647,
     "budget_revenue_sum": 454738.426325278,
     "cb_remittance_share": 0.016991877104135283,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 339844.100742261,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3213.5233097627,
     "budget_revenue_sum": 361197.884440398,
     "cb_remittance_share": 0.008896849755201072,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1678.8406043257,
     "budget_revenue_sum": 639336.610134729,
     "cb_remittance_share": 0.002625910322845291,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 920.396918743,
     "budget_revenue_sum": 255752.904580648,
     "cb_remittance_share": 0.0035987740598768686,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1572.6100979167,
     "budget_revenue_sum": 353876.870845081,
     "cb_remittance_share": 0.004443947111211888,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2744.61818759894,
     "budget_revenue_sum": 144191.269154488,
     "cb_remittance_share": 0.01903456571048229,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 246107.762104989,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 206986.722877358,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4329.1760949386,
     "budget_revenue_sum": 383199.005281661,
     "cb_remittance_share": 0.011297461724245722,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4679.6570273853,
     "budget_revenue_sum": 1043823.729447418,
     "cb_remittance_share": 0.004483187051000104,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 367500.011885009,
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
   "value": "2.68% [2.31% to 3.14%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "21 [11 to 36]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 6]; 99.54% [93.63% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.99% [0.19% to 6.00%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.60% [-0.68% to 3.44%]; 0.31% [-2.28% to 3.26%]; -2.46% [-6.85% to 3.51%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.52% [-3.69% to 3.92%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.75% [16.66% to 22.68%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.82% [-1.03% to 4.31%]; -0.20% [-1.16% to 0.64%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.32% [-5.12% to -0.85%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "1.13% [-0.34% to 5.85%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.18% [-6.25% to -0.13%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m780 [643 to 1,522])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,684,328 [956,344 to 6,711,109]",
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
   "value": "2,746,598 [285,387 to 4,095,009]",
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
   "value": "5,683 [3,497 to 7,605]",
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
   "value": "53,616 [5,857 to 119,107]",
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
   "value": "23,384 [4,857 to 49,675]",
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
