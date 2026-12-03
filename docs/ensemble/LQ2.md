# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit bfc9e37da (2026-12-03T02:10Z), label LQ2-main258, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.255.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 3.09% [2.12% to 5.10%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (7/16 in band) | 2.68% [2.11% to 4.53%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.87% [1.70% to 9.17%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 29]; 0 [0 to 10] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 24 [11 to 41] | < 12 in every seed* | FAIL | 18 [12 to 35] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 6]; 99.61% [96.23% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 11]; 99.82% [93.70% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.85% [4.70% to 9.19%]; 0.76% [0.00% to 4.77%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 3.18% [2.20% to 5.21%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.30% [1.44% to 6.83%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.87% [1.39% to 4.35%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.65% [1.89% to 7.98%]; 2.00% [1.45% to 2.57%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.30% [1.44% to 6.83%]; longest spell 105 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 5.06% [1.07% to 11.05%]; 16.70% [8.81% to 28.98%]; 9.68% [6.71% to 14.54%]; 12.14% [3.94% to 17.03%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.12% [8.94% to 11.05%]; 10.50% [9.18% to 11.27%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 144.21% [45.01% to 338.13%]; 75.88% [-5.58% to 167.82%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 5.53% [0.53% to 7.99%]; 4.85% [1.08% to 10.05%]; 13.07% [-11.15% to 50.11%]; 51.89% [-2.43% to 150.96%]; 45.38% [-2.12% to 225.79%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.30% [-1.20% to 4.28%]; 2.91% [-0.38% to 7.05%]; -0.77% [-3.45% to 6.68%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 0.83% [-3.00% to 3.63%]; 2.79% [0.95% to 8.08%]; 1.23% [-5.92% to 6.04%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.74% [-5.19% to 5.07%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (13/16 below) | 0.53% [-3.50% to 3.22%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.57% [1.53% to 11.05%]; 5.46% [-0.79% to 9.82%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.73% [-7.94% to 0.90%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 94.67% [12.03% to 212.91%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.00% [13.50% to 21.27%] | median ≥ 2.00%* | PASS | 18.04% [11.49% to 22.22%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.09% [0.23% to 8.08%]; -0.31% [-1.41% to 1.53%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 2.41% [0.39% to 7.46%]; -0.40% [-1.39% to 0.52%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.52% [15.85% to 47.29%]; 1.36% [-1.94% to 12.07%]; -23.39% [-31.69% to -10.60%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -1.76% [-4.69% to -0.17%] | median ≤ -0.50%* | PASS | -2.43% [-4.86% to -0.11%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.31% [-0.33% to 2.55%] | median ≥ +0.50%* | FAIL | 0.35% [-2.18% to 6.05%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -1.60% [-6.05% to 1.56%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.42% [-5.59% to 1.53%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.25% [0.67% to 2.16%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -16.63% [-38.80% to -1.69%]; -1.73% [-26.13% to 24.86%]; -33.28% [-54.70% to -7.63%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m618 [467 to 901]) | ≥ baseline 16 - 2* | PASS | 16/16 (m640 [512 to 751]) | PASS |
| AUTO2 | T2 | info | final population | 6,610,017 [3,809,425 to 9,288,583] | ≥ 75.00% of baseline 6,259,108* | PASS | 6,259,108 [3,555,560 to 8,519,137] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.17%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.08%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 53 total; 13/16 runs with failures (16/16 runs observed) | - | info | 36 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,686,750 [2,795,172 to 7,853,032] | ≥ 75.00% of baseline 4,228,903* | PASS | 4,228,903 [2,284,188 to 6,457,949] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 106.26% [80.85% to 131.33%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.09% [0.01% to 0.45%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.21%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 40 total; 13/16 runs with failures (16/16 runs observed) | - | info | 28 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 10,547 [5,618 to 22,372] | ≥ 75.00% of baseline 12,722* | PASS | 12,722 [7,295 to 19,944] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 100.42% [33.59% to 306.68%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.45% [0.00% to 6.69%] (16/16 runs observed) | - | info | 0.20% [0.00% to 7.08%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 13/16 runs with failures (16/16 runs observed) | - | info | 14 total; 10/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 140,152 [26,707 to 354,299] | ≥ 75.00% of baseline 126,544* | PASS | 126,544 [55,397 to 499,915] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 96.92% [54.68% to 121.66%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 5.87%] (16/16 runs observed) | - | info | 0.13% [0.00% to 1.51%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 29 total; 13/16 runs with failures (16/16 runs observed) | - | info | 25 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 64,559 [12,585 to 168,916] | ≥ 75.00% of baseline 55,514* | PASS | 55,514 [23,042 to 254,014] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 87.20% [64.88% to 137.95%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 6.22%] (16/16 runs observed) | - | info | 0.10% [0.00% to 1.48%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 29 total; 13/16 runs with failures (16/16 runs observed) | - | info | 25 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict ZERO_HOT H2 (info) VACUOUS -> PASS
changed verdict SHOCK K2 (info) PASS -> FAIL
time per run (median s): AUTO2 414.9, ZERO_SLACK 389.8, ZERO_HOT 31.3, SHOCK 94.9, HIGH 76.0; total 271.0 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6610017.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4497169.086881194,
     "budget_revenue_sum": 8439396140.10136,
     "cb_remittance_share": 0.0005328780652340822,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1346079.9265401405,
     "budget_revenue_sum": 5231846518.943819,
     "cb_remittance_share": 0.00025728582091736913,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4479884.036068754,
     "budget_revenue_sum": 12699535125.724169,
     "cb_remittance_share": 0.0003527596870057318,
     "bank_failures": 8
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 867748.48372224,
     "budget_revenue_sum": 3176865062.037018,
     "cb_remittance_share": 0.0002731461572264062,
     "bank_failures": 5
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1422035.29280825,
     "budget_revenue_sum": 2893257679.1635394,
     "cb_remittance_share": 0.0004914997039666962,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 22908229.607251126,
     "budget_revenue_sum": 395885353303.2431,
     "cb_remittance_share": 5.7865817505260714e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 464350736.0403132,
     "budget_revenue_sum": 484031880985.14655,
     "cb_remittance_share": 0.0009593391557085527,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7471487.945399743,
     "budget_revenue_sum": 20171876174.015152,
     "cb_remittance_share": 0.00037039132507784797,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5400277.149792197,
     "budget_revenue_sum": 22940922199.77912,
     "cb_remittance_share": 0.000235399305344586,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 222166723.49652654,
     "budget_revenue_sum": 129659724277.44788,
     "cb_remittance_share": 0.0017134597866422325,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3766498.602607888,
     "budget_revenue_sum": 178222349757.13284,
     "cb_remittance_share": 2.113370521565096e-05,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 173787.12965815,
     "budget_revenue_sum": 7587380120.71531,
     "cb_remittance_share": 2.2904761181487503e-05,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1284928.4402131499,
     "budget_revenue_sum": 14872857704.767868,
     "cb_remittance_share": 8.639418635742301e-05,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3917951.01154634,
     "budget_revenue_sum": 7927290202.066034,
     "cb_remittance_share": 0.0004942358500418253,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1882538.2577828406,
     "budget_revenue_sum": 5416286475.377156,
     "cb_remittance_share": 0.0003475699201548885,
     "bank_failures": 14
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9048827.340043299,
     "budget_revenue_sum": 5835024908.436145,
     "cb_remittance_share": 0.0015507778427750517,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4686750.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4497169.086881194,
     "budget_revenue_sum": 2960629917.67136,
     "cb_remittance_share": 0.001518990624271735,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1388073.9223511405,
     "budget_revenue_sum": 1968694425.2738192,
     "cb_remittance_share": 0.0007050733239913949,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4479884.036068754,
     "budget_revenue_sum": 3415116552.804169,
     "cb_remittance_share": 0.0013117807157680458,
     "bank_failures": 8
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 867748.48372224,
     "budget_revenue_sum": 1624395595.817018,
     "cb_remittance_share": 0.000534197756972981,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1422035.29280825,
     "budget_revenue_sum": 993681639.7935394,
     "cb_remittance_share": 0.001431077355020579,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 22908229.607251126,
     "budget_revenue_sum": 161200944253.2431,
     "cb_remittance_share": 0.00014210977307467135,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 159838007.1983888,
     "budget_revenue_sum": 143764252566.34653,
     "cb_remittance_share": 0.00111180633812028,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7471487.945399743,
     "budget_revenue_sum": 5460347845.265151,
     "cb_remittance_share": 0.0013683172129553098,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5400277.149792197,
     "budget_revenue_sum": 7451518197.019123,
     "cb_remittance_share": 0.0007247217287817271,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 222166723.49652654,
     "budget_revenue_sum": 49453130612.14788,
     "cb_remittance_share": 0.0044924703602475784,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3766498.602607888,
     "budget_revenue_sum": 34827460091.63285,
     "cb_remittance_share": 0.00010814738119570119,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 173787.12965815,
     "budget_revenue_sum": 3410421518.11531,
     "cb_remittance_share": 5.0957668644487496e-05,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1284928.4402131499,
     "budget_revenue_sum": 6265250671.207869,
     "cb_remittance_share": 0.0002050881134122971,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3917951.01154634,
     "budget_revenue_sum": 3012099271.1160345,
     "cb_remittance_share": 0.0013007376779101546,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1361084.9270038407,
     "budget_revenue_sum": 1861458709.0671558,
     "cb_remittance_share": 0.0007311926503521152,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9048827.340043299,
     "budget_revenue_sum": 2281518850.316145,
     "cb_remittance_share": 0.003966141826436991,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 10547.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 620.255215654,
     "budget_revenue_sum": 82395.376232279,
     "cb_remittance_share": 0.007527791534144491,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 158.9825209913,
     "budget_revenue_sum": 123401.713018762,
     "cb_remittance_share": 0.0012883331770858666,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 6461.13769041,
     "budget_revenue_sum": 142725.708374023,
     "cb_remittance_share": 0.04526961375086066,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 12013.59266535,
     "budget_revenue_sum": 224171.775328924,
     "cb_remittance_share": 0.053591013622132526,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 33.260438774,
     "budget_revenue_sum": 233889.630390839,
     "cb_remittance_share": 0.00014220570069062261,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 271342.447725702,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1384.40372538,
     "budget_revenue_sum": 134349.206087683,
     "cb_remittance_share": 0.010304517352164097,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 588.41191657,
     "budget_revenue_sum": 75823.374030534,
     "cb_remittance_share": 0.0077602971919061145,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 35.16425208,
     "budget_revenue_sum": 151758.245325459,
     "cb_remittance_share": 0.00023171230007692264,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 14921.977158743,
     "budget_revenue_sum": 222969.537539032,
     "cb_remittance_share": 0.06692383777371753,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 146.8050804264,
     "budget_revenue_sum": 218230.077108733,
     "cb_remittance_share": 0.0006727078245646885,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 850.15074385629,
     "budget_revenue_sum": 270195.809088954,
     "cb_remittance_share": 0.0031464246122944227,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5485.5036084511,
     "budget_revenue_sum": 218646.612128475,
     "cb_remittance_share": 0.025088445483106146,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 210.800059861,
     "budget_revenue_sum": 134420.127649692,
     "cb_remittance_share": 0.0015682179711237836,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 119.41302915360001,
     "budget_revenue_sum": 222749.807883223,
     "cb_remittance_share": 0.0005360858906608015,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 507.780265538,
     "budget_revenue_sum": 86473.534086434,
     "cb_remittance_share": 0.005872088736774097,
     "bank_failures": 3
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 140151.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1347.622474194,
     "budget_revenue_sum": 1083249.478251179,
     "cb_remittance_share": 0.0012440555026803524,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3177.3085606706,
     "budget_revenue_sum": 2143828.907519262,
     "cb_remittance_share": 0.0014820718899379113,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 18826.1005528561,
     "budget_revenue_sum": 1131785.990784223,
     "cb_remittance_share": 0.01663397559799389,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9.84466074,
     "budget_revenue_sum": 3602058.109057924,
     "cb_remittance_share": 2.733065498095131e-06,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 889.16872615,
     "budget_revenue_sum": 1174507.557605439,
     "cb_remittance_share": 0.0007570566237673415,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 329.6201834282,
     "budget_revenue_sum": 24351594.120294202,
     "cb_remittance_share": 1.353587702718403e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4265.173376005,
     "budget_revenue_sum": 23202227.745720685,
     "cb_remittance_share": 0.00018382602837745395,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 335.669122743,
     "budget_revenue_sum": 3762061.331503734,
     "cb_remittance_share": 8.922478746746791e-05,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 41251.826586587,
     "budget_revenue_sum": 5232351.898953359,
     "cb_remittance_share": 0.007883993160864947,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9134458.45914507,
     "budget_revenue_sum": 155611672.61178243,
     "cb_remittance_share": 0.058700342370418275,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 396308.23368198803,
     "budget_revenue_sum": 7868701.885920633,
     "cb_remittance_share": 0.05036513511727993,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7348.37842145,
     "budget_revenue_sum": 9610468.066700354,
     "cb_remittance_share": 0.0007646223233300835,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 412.03831064999997,
     "budget_revenue_sum": 3384589.281338299,
     "cb_remittance_share": 0.00012173953067861636,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1233.07549474,
     "budget_revenue_sum": 8931121.159564292,
     "cb_remittance_share": 0.00013806502819856,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2572.9056588706,
     "budget_revenue_sum": 976422.228815823,
     "cb_remittance_share": 0.0026350338848706327,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1082.3787568895,
     "budget_revenue_sum": 3191681.683284934,
     "cb_remittance_share": 0.0003391249078998057,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 64559.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1347.622474194,
     "budget_revenue_sum": 313513.283372179,
     "cb_remittance_share": 0.004298454150646643,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3177.3085606706,
     "budget_revenue_sum": 662158.721689262,
     "cb_remittance_share": 0.004798409288583906,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 27835.9819413831,
     "budget_revenue_sum": 447172.023308223,
     "cb_remittance_share": 0.062248934393188876,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 9.84466074,
     "budget_revenue_sum": 2194446.118967924,
     "cb_remittance_share": 4.486171091149903e-06,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 889.16872615,
     "budget_revenue_sum": 407223.913268439,
     "cb_remittance_share": 0.002183488486747748,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 329.6201834282,
     "budget_revenue_sum": 8745888.434494201,
     "cb_remittance_share": 3.768858771719089e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4265.173376005,
     "budget_revenue_sum": 4306862.426300683,
     "cb_remittance_share": 0.0009903203199523856,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 335.669122743,
     "budget_revenue_sum": 1081922.262370734,
     "cb_remittance_share": 0.0003102525333081452,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1101.218300587,
     "budget_revenue_sum": 1149177.085423359,
     "cb_remittance_share": 0.0009582668455152054,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3849.09489507,
     "budget_revenue_sum": 15159778.995882433,
     "cb_remittance_share": 0.0002539017815573339,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3384.103331988,
     "budget_revenue_sum": 1867198.614760633,
     "cb_remittance_share": 0.0018123960168114346,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2134.78205245,
     "budget_revenue_sum": 1941168.198170354,
     "cb_remittance_share": 0.001099740895437158,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 412.03831064999997,
     "budget_revenue_sum": 1246745.412868299,
     "cb_remittance_share": 0.0003304911382846419,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 734.26624514,
     "budget_revenue_sum": 2925714.134264292,
     "cb_remittance_share": 0.00025096992099832765,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2572.9056588706,
     "budget_revenue_sum": 424900.257775823,
     "cb_remittance_share": 0.006055316775609165,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 594.9379842995,
     "budget_revenue_sum": 691909.0021949341,
     "cb_remittance_share": 0.000859850041569319,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "3.09% [2.12% to 5.10%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "24 [11 to 41]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 6]; 99.61% [96.23% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.30% [1.44% to 6.83%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.30% [-1.20% to 4.28%]; 2.91% [-0.38% to 7.05%]; -0.77% [-3.45% to 6.68%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.74% [-5.19% to 5.07%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.00% [13.50% to 21.27%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.09% [0.23% to 8.08%]; -0.31% [-1.41% to 1.53%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-1.76% [-4.69% to -0.17%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.31% [-0.33% to 2.55%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-1.60% [-6.05% to 1.56%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m618 [467 to 901])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,610,017 [3,809,425 to 9,288,583]",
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
   "value": "4,686,750 [2,795,172 to 7,853,032]",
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
   "value": "10,547 [5,618 to 22,372]",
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
   "value": "140,152 [26,707 to 354,299]",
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
   "value": "64,559 [12,585 to 168,916]",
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
