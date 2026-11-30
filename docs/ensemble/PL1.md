# Ensemble baseline: 0.9.237

The ensemble on the model of **0.9.237**: classes snapshot of commit 58cf13ef4 (2026-11-30T22:02Z), label PL1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.237.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.89% [2.14% to 3.44%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (12/16 in band) | 2.59% [1.85% to 3.72%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.42% [2.17% to 6.30%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 18]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 20 [12 to 33] | < 12 in every seed* | FAIL | 24 [12 to 32] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 9]; 98.84% [92.59% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 12]; 99.00% [93.56% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.65% [4.94% to 6.52%]; 1.34% [0.00% to 5.74%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.98% [2.22% to 3.53%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.65% [1.54% to 5.58%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.80% [1.34% to 5.54%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.47% [1.84% to 6.99%]; 2.09% [1.19% to 2.45%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.65% [1.54% to 5.58%]; longest spell 102 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.41% [1.41% to 9.87%]; 16.87% [9.66% to 25.87%]; 8.85% [6.63% to 14.93%]; 11.09% [4.34% to 15.13%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.93% [8.27% to 11.53%]; 10.64% [8.09% to 12.24%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 97.55% [44.44% to 266.48%]; 47.78% [12.94% to 264.91%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.18% [0.63% to 10.71%]; 4.91% [1.08% to 11.15%]; 13.93% [-12.23% to 42.44%]; 43.64% [0.63% to 174.81%]; 41.06% [-21.18% to 159.95%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.38% [-1.38% to 3.64%]; 2.52% [-1.40% to 8.05%]; 0.26% [-3.17% to 6.25%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.36% [-1.03% to 4.53%]; 3.41% [0.80% to 5.84%]; 0.33% [-6.19% to 7.14%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.48% [-3.94% to 1.95%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (15/16 below) | -1.10% [-6.61% to 3.24%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.37% [0.36% to 9.12%]; 5.72% [2.31% to 10.00%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -3.09% [-7.33% to 3.33%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 72.58% [-5.35% to 264.99%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.80% [14.62% to 21.25%] | median ≥ 2.00%* | PASS | 17.99% [13.17% to 21.73%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.68% [0.96% to 5.61%]; -0.32% [-1.92% to 0.95%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.95% [0.43% to 5.82%]; 0.17% [-2.02% to 1.90%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 25.67% [19.16% to 28.48%]; 1.39% [-1.58% to 19.13%]; -27.17% [-32.56% to -20.67%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.63% [-4.03% to -1.26%] | median ≤ -0.50%* | PASS | -2.96% [-4.46% to -1.02%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.46% [-2.19% to 3.69%] | median ≥ +0.50%* | FAIL | 0.44% [-0.36% to 6.51%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.05% [-4.95% to 3.14%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.80% [-6.48% to 0.35%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.08% [0.65% to 3.58%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -15.35% [-37.58% to -7.06%]; -9.12% [-36.65% to 29.19%]; -40.10% [-53.21% to -23.33%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m614 [491 to 872]) | ≥ baseline 16 - 2* | PASS | 16/16 (m600 [486 to 960]) | PASS |
| AUTO2 | T2 | info | final population | 7,565,202 [6,041,669 to 12,959,318] | ≥ 75.00% of baseline 7,087,680* | PASS | 7,087,680 [5,218,108 to 10,152,588] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.11%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.40%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 42 total; 12/16 runs with failures (16/16 runs observed) | - | info | 51 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,747,831 [3,396,976 to 12,862,492] | ≥ 75.00% of baseline 5,384,918* | PASS | 5,384,918 [3,402,932 to 9,673,737] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.46% [85.66% to 185.92%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 0.38%] (16/16 runs observed) | - | info | 0.07% [0.00% to 1.11%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 29 total; 12/16 runs with failures (16/16 runs observed) | - | info | 34 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 16,621 [8,155 to 21,372] | ≥ 75.00% of baseline 15,124* | PASS | 15,124 [8,421 to 20,182] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 114.67% [53.21% to 235.73%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.00% to 7.31%] (16/16 runs observed) | - | info | 0.49% [0.00% to 3.89%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 14 total; 9/16 runs with failures (16/16 runs observed) | - | info | 15 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 198,361 [55,095 to 591,796] | ≥ 75.00% of baseline 175,006* | PASS | 175,006 [30,438 to 376,349] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 97.89% [85.29% to 156.95%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.27% [0.00% to 11.09%] (16/16 runs observed) | - | info | 0.56% [0.02% to 16.04%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 27 total; 12/16 runs with failures (16/16 runs observed) | - | info | 31 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 75,056 [15,490 to 428,345] | ≥ 75.00% of baseline 81,414* | PASS | 81,414 [8,823 to 172,338] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 82.32% [57.92% to 108.41%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 3.78%] (16/16 runs observed) | - | info | 0.18% [0.00% to 69.27%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 27 total; 12/16 runs with failures (16/16 runs observed) | - | info | 29 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) FAIL -> PASS
time per run (median s): AUTO2 440.2, ZERO_SLACK 372.9, ZERO_HOT 23.1, SHOCK 87.8, HIGH 68.4; total 271.8 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7565202.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8010813.40551709,
     "budget_revenue_sum": 7186584618.772491,
     "cb_remittance_share": 0.0011146899160682786,
     "bank_failures": 9
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1844100.425102362,
     "budget_revenue_sum": 8164577914.946651,
     "cb_remittance_share": 0.00022586598404878002,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6975459.6905884,
     "budget_revenue_sum": 37688515230.69382,
     "cb_remittance_share": 0.00018508183853598807,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9966.200645596819,
     "budget_revenue_sum": 8436794822.467632,
     "cb_remittance_share": 1.1812780629743772e-06,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 496667.09966943,
     "budget_revenue_sum": 9034907933.161858,
     "cb_remittance_share": 5.4972015580419565e-05,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 602511.1143776791,
     "budget_revenue_sum": 10093736735.492605,
     "cb_remittance_share": 5.9691582034140964e-05,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 15903780.783117771,
     "budget_revenue_sum": 16294958290.624687,
     "cb_remittance_share": 0.0009759939546619164,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2282832.2596624047,
     "budget_revenue_sum": 11544111309.053747,
     "cb_remittance_share": 0.00019774863552052193,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2173642.495802035,
     "budget_revenue_sum": 20256844406.529427,
     "cb_remittance_share": 0.00010730410187192832,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 13850474.248115765,
     "budget_revenue_sum": 12763212400.913198,
     "cb_remittance_share": 0.0010851871623733828,
     "bank_failures": 5
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9468100.326052,
     "budget_revenue_sum": 11760766106.729933,
     "cb_remittance_share": 0.0008050581263268227,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5076654.888348629,
     "budget_revenue_sum": 5883819703.128257,
     "cb_remittance_share": 0.000862816188206705,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 157766.892742,
     "budget_revenue_sum": 25671131663.444775,
     "cb_remittance_share": 6.14569294452481e-06,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 367953.125683994,
     "budget_revenue_sum": 9346741123.217861,
     "cb_remittance_share": 3.936699656417963e-05,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1347947.736230244,
     "budget_revenue_sum": 26466382206.81119,
     "cb_remittance_share": 5.093056261702992e-05,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11022409.237279274,
     "budget_revenue_sum": 10652444184.949423,
     "cb_remittance_share": 0.0010347305318766716,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5747831.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8043661.257861391,
     "budget_revenue_sum": 2663444140.6224914,
     "cb_remittance_share": 0.003020022509644769,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1844100.425102362,
     "budget_revenue_sum": 3166824807.8166513,
     "cb_remittance_share": 0.000582318422083401,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6975459.6905884,
     "budget_revenue_sum": 15405588177.793816,
     "cb_remittance_share": 0.0004527876255087154,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9966.200645596819,
     "budget_revenue_sum": 3250751483.147632,
     "cb_remittance_share": 3.0658143808479516e-06,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 496667.09966943,
     "budget_revenue_sum": 2836987939.0618567,
     "cb_remittance_share": 0.0001750684565242351,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 602511.1143776791,
     "budget_revenue_sum": 4927143827.4626045,
     "cb_remittance_share": 0.00012228405248075781,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 22337890.088284787,
     "budget_revenue_sum": 5900842350.084686,
     "cb_remittance_share": 0.003785542599348414,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2282832.2596624047,
     "budget_revenue_sum": 3681071166.0537467,
     "cb_remittance_share": 0.0006201543400503421,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2173642.495802035,
     "budget_revenue_sum": 5682142838.909427,
     "cb_remittance_share": 0.00038253922110469547,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 13850474.248115765,
     "budget_revenue_sum": 5142650587.873199,
     "cb_remittance_share": 0.002693255940968718,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9468100.326052,
     "budget_revenue_sum": 4375903049.789933,
     "cb_remittance_share": 0.0021636906070180233,
     "bank_failures": 5
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5076654.888348629,
     "budget_revenue_sum": 3063269421.498257,
     "cb_remittance_share": 0.0016572668576653035,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 157766.892742,
     "budget_revenue_sum": 5286658172.414775,
     "cb_remittance_share": 2.9842461456125725e-05,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 367953.125683994,
     "budget_revenue_sum": 3942520973.4778614,
     "cb_remittance_share": 9.332940221733488e-05,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1347947.736230244,
     "budget_revenue_sum": 13116156190.711191,
     "cb_remittance_share": 0.00010277002779098156,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 11022409.237279274,
     "budget_revenue_sum": 3626687441.6794233,
     "cb_remittance_share": 0.0030392498428745453,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 16621.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 76965.487798308,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1138.138489457,
     "budget_revenue_sum": 88238.116066891,
     "cb_remittance_share": 0.012898490359814654,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1219.0789332371,
     "budget_revenue_sum": 582248.380417999,
     "cb_remittance_share": 0.002093743794292596,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2302.318820731,
     "budget_revenue_sum": 167770.38598516,
     "cb_remittance_share": 0.01372303465365246,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4804.37223313,
     "budget_revenue_sum": 158041.991702838,
     "cb_remittance_share": 0.030399339956203086,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3507.22006157374,
     "budget_revenue_sum": 181323.029367841,
     "cb_remittance_share": 0.019342386203237416,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 89.9296629582,
     "budget_revenue_sum": 326378.383692709,
     "cb_remittance_share": 0.00027553804863152446,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 685.4882514087,
     "budget_revenue_sum": 235260.06070307,
     "cb_remittance_share": 0.0029137468100625835,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 132462.892843008,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 257.750991877,
     "budget_revenue_sum": 263915.049202601,
     "cb_remittance_share": 0.0009766437823677534,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 118898.743593749,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 445872.77401784,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 121185.155294178,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 12425.9373926,
     "budget_revenue_sum": 169992.455603851,
     "cb_remittance_share": 0.07309699332514674,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 89.3209926686,
     "budget_revenue_sum": 347263.401266079,
     "cb_remittance_share": 0.00025721395443040304,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 595.9062285678,
     "budget_revenue_sum": 167115.76143849,
     "cb_remittance_share": 0.003565829000438921,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 198361.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9499.5190379,
     "budget_revenue_sum": 1108704.617079508,
     "cb_remittance_share": 0.008568124360231437,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9541.217203262,
     "budget_revenue_sum": 5194458.104671291,
     "cb_remittance_share": 0.0018368070376160585,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1163527.5304143,
     "budget_revenue_sum": 39770017.4425783,
     "cb_remittance_share": 0.02925639980154025,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 728.789357396819,
     "budget_revenue_sum": 2388383.68081196,
     "cb_remittance_share": 0.0003051391462987464,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 82724.141732705,
     "budget_revenue_sum": 7539869.576956788,
     "cb_remittance_share": 0.010971561363014158,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 157327.8936404021,
     "budget_revenue_sum": 17570914.69272251,
     "cb_remittance_share": 0.008953881820709305,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9155.6106020645,
     "budget_revenue_sum": 3223245.370026709,
     "cb_remittance_share": 0.0028404944554340996,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 189508.5068980048,
     "budget_revenue_sum": 9153384.29646677,
     "cb_remittance_share": 0.020703654600316035,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2459.220793456,
     "budget_revenue_sum": 14848064.347056407,
     "cb_remittance_share": 0.0001656256826462053,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2178764.1690533655,
     "budget_revenue_sum": 19650828.560579102,
     "cb_remittance_share": 0.11087390856506246,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3908826.391753449,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 793.032095,
     "budget_revenue_sum": 17061997.61045704,
     "cb_remittance_share": 4.647944004598633e-05,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2121100.574054678,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 20077.538461094002,
     "budget_revenue_sum": 7608732.870681351,
     "cb_remittance_share": 0.00263874929010303,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 204392.858083924,
     "budget_revenue_sum": 46817248.119991876,
     "cb_remittance_share": 0.004365759763582607,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 500.720816074,
     "budget_revenue_sum": 5259212.22423329,
     "cb_remittance_share": 9.520833058738131e-05,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 75056.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 9684.664770219,
     "budget_revenue_sum": 256338.966601508,
     "cb_remittance_share": 0.03778069678058079,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4462.786101162,
     "budget_revenue_sum": 770491.064321291,
     "cb_remittance_share": 0.005792132197007595,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3631.0543878,
     "budget_revenue_sum": 5457646.112165299,
     "cb_remittance_share": 0.0006653151034667203,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 728.789357396819,
     "budget_revenue_sum": 907177.28780196,
     "cb_remittance_share": 0.0008033593512494509,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 57079.75083989,
     "budget_revenue_sum": 2316531.107796788,
     "cb_remittance_share": 0.024640183180694494,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 58266.9871916791,
     "budget_revenue_sum": 3865458.461334511,
     "cb_remittance_share": 0.015073758462162598,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8774.0819492215,
     "budget_revenue_sum": 1037431.341516709,
     "cb_remittance_share": 0.008457506148208251,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1029.1823580048,
     "budget_revenue_sum": 1932207.98178677,
     "cb_remittance_share": 0.0005326457439913299,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1595.814885376,
     "budget_revenue_sum": 1935137.184916408,
     "cb_remittance_share": 0.0008246520700520434,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1381.6816133657,
     "budget_revenue_sum": 3376035.884579101,
     "cb_remittance_share": 0.0004092615305651462,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 939794.926463449,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 5651203.66555704,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 796103.819814678,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7288.435310494,
     "budget_revenue_sum": 1856431.831531351,
     "cb_remittance_share": 0.003926045215720013,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 172150.164411924,
     "budget_revenue_sum": 18316129.44679188,
     "cb_remittance_share": 0.009398828770675487,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 500.720816074,
     "budget_revenue_sum": 1274318.01001329,
     "cb_remittance_share": 0.00039293238590324715,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.89% [2.14% to 3.44%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "20 [12 to 33]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 9]; 98.84% [92.59% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.65% [1.54% to 5.58%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.38% [-1.38% to 3.64%]; 2.52% [-1.40% to 8.05%]; 0.26% [-3.17% to 6.25%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.48% [-3.94% to 1.95%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.80% [14.62% to 21.25%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.68% [0.96% to 5.61%]; -0.32% [-1.92% to 0.95%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.63% [-4.03% to -1.26%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.46% [-2.19% to 3.69%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.05% [-4.95% to 3.14%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m614 [491 to 872])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,565,202 [6,041,669 to 12,959,318]",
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
   "value": "5,747,831 [3,396,976 to 12,862,492]",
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
   "value": "16,621 [8,155 to 21,372]",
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
   "value": "198,361 [55,095 to 591,796]",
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
   "value": "75,056 [15,490 to 428,345]",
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
