# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 29493a1fb (2026-12-01T13:36Z), label HO1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/EDU2.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.85% [2.34% to 3.32%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (11/16 in band) | 2.96% [2.38% to 3.78%] | FAIL |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.07% [1.38% to 8.00%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 6 [0 to 17]; 0 [0 to 6] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 18 [11 to 34] | < 12 in every seed* | FAIL | 23 [14 to 33] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 1]; 99.71% [91.08% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 1]; 99.37% [92.30% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.60% [4.83% to 6.31%]; 0.53% [0.00% to 5.32%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.94% [2.41% to 3.44%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.81% [0.79% to 5.45%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 3.19% [0.10% to 6.05%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.04% [1.17% to 6.86%]; 2.05% [1.23% to 2.44%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.81% [0.79% to 5.45%]; longest spell 99 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.78% [0.06% to 8.58%]; 16.54% [10.36% to 26.01%]; 9.89% [5.65% to 13.83%]; 10.14% [7.04% to 15.77%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.64% [4.90% to 12.33%]; 9.68% [6.94% to 12.73%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 116.94% [25.77% to 263.86%]; 48.01% [-25.70% to 202.17%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.90% [0.43% to 7.94%]; 4.79% [-0.67% to 11.24%]; 22.94% [-8.99% to 65.16%]; 56.20% [18.47% to 144.69%]; 44.15% [-10.85% to 226.97%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 2.15% [-0.96% to 5.27%]; 3.03% [-0.94% to 6.91%]; 0.92% [-5.63% to 10.10%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 2.32% [0.15% to 5.44%]; 3.94% [0.42% to 5.72%]; -0.36% [-6.50% to 6.67%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.26% [-2.97% to 5.80%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (14/16 below) | -0.45% [-5.63% to 2.89%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.74% [0.91% to 8.81%]; 4.84% [0.58% to 9.40%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.86% [-10.07% to 4.35%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 80.90% [11.54% to 213.88%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.26% [13.45% to 19.73%] | median ≥ 2.00%* | PASS | 17.55% [12.34% to 20.64%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.76% [0.65% to 6.62%]; -0.02% [-1.50% to 0.78%] | ≤ 3.00%; ≤ 1.00%* | PASS | 3.56% [0.95% to 6.36%]; -0.08% [-1.36% to 0.78%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 25.40% [16.66% to 28.47%]; 1.54% [0.03% to 9.94%]; -27.00% [-29.78% to -15.45%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.29% [-4.55% to 0.76%] | median ≤ -0.50%* | PASS | -3.04% [-4.48% to -0.62%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.36% [-0.55% to 1.46%] | median ≥ +0.50%* | FAIL | 0.32% [-1.18% to 2.38%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -1.85% [-4.26% to 1.05%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.66% [-4.82% to 1.89%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.95% [0.56% to 3.35%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -18.79% [-38.44% to 55.26%]; 1.68% [-41.35% to 34.83%]; -38.18% [-51.87% to -3.78%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m620 [505 to 1,135]) | ≥ baseline 16 - 2* | PASS | 16/16 (m564 [489 to 611]) | PASS |
| AUTO2 | T2 | info | final population | 6,563,586 [626,513 to 10,133,042] | ≥ 75.00% of baseline 7,915,435* | PASS | 7,915,435 [5,185,184 to 9,926,889] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.08%] (16/16 runs observed) | - | info | 0.01% [0.00% to 0.07%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 63 total; 15/16 runs with failures (16/16 runs observed) | - | info | 35 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,676,092 [591,873 to 6,549,478] | ≥ 75.00% of baseline 5,596,892* | PASS | 5,596,892 [3,451,117 to 8,817,110] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.10% [78.51% to 161.39%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.29%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.19%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 51 total; 14/16 runs with failures (16/16 runs observed) | - | info | 24 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 12,730 [6,464 to 19,963] | ≥ 75.00% of baseline 12,663* | PASS | 12,663 [5,470 to 21,606] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 128.85% [58.40% to 249.51%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.34% [0.00% to 3.71%] (16/16 runs observed) | - | info | 0.00% [0.00% to 1.25%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 12/16 runs with failures (16/16 runs observed) | - | info | 12 total; 9/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 146,080 [8,582 to 427,667] | ≥ 75.00% of baseline 263,777* | FAIL | 263,777 [121,441 to 621,088] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 97.78% [72.78% to 172.42%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 5.14%] (16/16 runs observed) | - | info | 1.10% [0.00% to 6.69%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 13/16 runs with failures (16/16 runs observed) | - | info | 25 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 69,975 [8,302 to 175,836] | ≥ 75.00% of baseline 137,766* | FAIL | 137,766 [54,823 to 211,282] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 86.99% [50.05% to 148.67%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 4.31%] (16/16 runs observed) | - | info | 0.09% [0.00% to 5.60%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 24 total; 13/16 runs with failures (16/16 runs observed) | - | info | 24 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 21/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict SHOCK K2 (info) FAIL -> PASS
changed verdict SHOCK T2 (info) PASS -> FAIL
changed verdict HIGH T2 (info) PASS -> FAIL
time per run (median s): AUTO2 412.2, ZERO_SLACK 349.1, ZERO_HOT 38.1, SHOCK 100.8, HIGH 82.3; total 264.2 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6563585.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 187917.318861652,
     "budget_revenue_sum": 13012635352.49308,
     "cb_remittance_share": 1.444114230294243e-05,
     "bank_failures": 17
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 16846.40926795315,
     "budget_revenue_sum": 393865755.8985739,
     "cb_remittance_share": 4.2771957235833785e-05,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1195538.2608306457,
     "budget_revenue_sum": 7505293578.287306,
     "cb_remittance_share": 0.00015929267101413844,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 953424.0903824648,
     "budget_revenue_sum": 6115687572.956902,
     "cb_remittance_share": 0.00015589810287210102,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 780083.4899417635,
     "budget_revenue_sum": 2557933729.7447314,
     "cb_remittance_share": 0.00030496626275756245,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 34778726.95207752,
     "budget_revenue_sum": 56441334670.14665,
     "cb_remittance_share": 0.0006161924971358434,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 679.09981496,
     "budget_revenue_sum": 8001273619.762332,
     "cb_remittance_share": 8.487396472515233e-08,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1007119.752084,
     "budget_revenue_sum": 9325976796.042782,
     "cb_remittance_share": 0.00010799080612245822,
     "bank_failures": 5
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1092531.39838681,
     "budget_revenue_sum": 9436907983.172123,
     "cb_remittance_share": 0.00011577217880422379,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4748122.1354378,
     "budget_revenue_sum": 8791507965.473936,
     "cb_remittance_share": 0.0005400805133868562,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 15517802163.52207,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 58.409110878,
     "budget_revenue_sum": 7832985564.254992,
     "cb_remittance_share": 7.456813292819517e-09,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9833779.664512467,
     "budget_revenue_sum": 12884467465.947731,
     "cb_remittance_share": 0.0007632274822767875,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 249674.5947793463,
     "budget_revenue_sum": 8919913444.218613,
     "cb_remittance_share": 2.799069703318381e-05,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2395675.561178918,
     "budget_revenue_sum": 9613028504.307346,
     "cb_remittance_share": 0.0002492113239969567,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3138936.681249306,
     "budget_revenue_sum": 4927170592.084451,
     "cb_remittance_share": 0.000637066775461771,
     "bank_failures": 9
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4676091.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 188813.147917652,
     "budget_revenue_sum": 5661091118.783081,
     "cb_remittance_share": 3.335278375774309e-05,
     "bank_failures": 17
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 16846.40926795315,
     "budget_revenue_sum": 251426994.1045739,
     "cb_remittance_share": 6.700318447487927e-05,
     "bank_failures": 5
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1530432.4189966435,
     "budget_revenue_sum": 3201013942.7573056,
     "cb_remittance_share": 0.00047810863881409774,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 953424.0903824648,
     "budget_revenue_sum": 2838843257.096902,
     "cb_remittance_share": 0.0003358495006721396,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 797645.4002632155,
     "budget_revenue_sum": 956018404.2437315,
     "cb_remittance_share": 0.0008343410510953514,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 34778726.95207752,
     "budget_revenue_sum": 19125938345.546654,
     "cb_remittance_share": 0.0018184063089472164,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 16145.07713496,
     "budget_revenue_sum": 2556196015.2723317,
     "cb_remittance_share": 6.316055982600355e-06,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1007119.752084,
     "budget_revenue_sum": 2015097497.0727816,
     "cb_remittance_share": 0.0004997871088356698,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1002654.84493681,
     "budget_revenue_sum": 3045271969.2321224,
     "cb_remittance_share": 0.00032924968773466673,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4748122.1354378,
     "budget_revenue_sum": 2641784234.4839354,
     "cb_remittance_share": 0.0017973164020964531,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 5986556500.2120695,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 58.409110878,
     "budget_revenue_sum": 2725700571.8749914,
     "cb_remittance_share": 2.1429026900713734e-08,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9833779.664512467,
     "budget_revenue_sum": 5959412920.877731,
     "cb_remittance_share": 0.0016501255736217889,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 249674.5947793463,
     "budget_revenue_sum": 2943104064.9886136,
     "cb_remittance_share": 8.483376369510477e-05,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 10431275.093308918,
     "budget_revenue_sum": 3630643050.997346,
     "cb_remittance_share": 0.002873120531759084,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3056121.558693306,
     "budget_revenue_sum": 1749405825.3144505,
     "cb_remittance_share": 0.0017469483149480066,
     "bank_failures": 7
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 12730.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1157.70813372147,
     "budget_revenue_sum": 119027.215504859,
     "cb_remittance_share": 0.009726415331241696,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2267.025317089,
     "budget_revenue_sum": 97605.747894592,
     "cb_remittance_share": 0.023226350558137654,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1061.0914975218,
     "budget_revenue_sum": 225064.689794533,
     "cb_remittance_share": 0.0047146067136986086,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 72.7215478952,
     "budget_revenue_sum": 96955.254788464,
     "cb_remittance_share": 0.000750052671759392,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 216718.801583999,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5330.0249790902,
     "budget_revenue_sum": 292707.930458342,
     "cb_remittance_share": 0.01820936306967865,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1001.817877,
     "budget_revenue_sum": 266302.220457113,
     "cb_remittance_share": 0.0037619584068069724,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 89874.092383874,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 119.3902887412,
     "budget_revenue_sum": 225180.598957049,
     "cb_remittance_share": 0.0005301979357643174,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 198286.343140812,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 119367.946843173,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 186663.051754334,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4074.23837913632,
     "budget_revenue_sum": 148623.400416079,
     "cb_remittance_share": 0.0274131689069842,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2092.7604364561,
     "budget_revenue_sum": 156044.075670912,
     "cb_remittance_share": 0.013411341811332918,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3962.70920102,
     "budget_revenue_sum": 106795.845436183,
     "cb_remittance_share": 0.03710546215384342,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 373.959494408,
     "budget_revenue_sum": 121708.013539104,
     "cb_remittance_share": 0.003072595497484225,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 146080.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2279.486421652,
     "budget_revenue_sum": 4665307.970530959,
     "cb_remittance_share": 0.0004886036326113261,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6795.02736219593,
     "budget_revenue_sum": 357531.458959892,
     "cb_remittance_share": 0.019005397124951175,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7480.4812422536,
     "budget_revenue_sum": 3596505.002095733,
     "cb_remittance_share": 0.0020799307210457433,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 55572.8367172648,
     "budget_revenue_sum": 8312559.650811964,
     "cb_remittance_share": 0.00668540606644988,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 16291.5646880555,
     "budget_revenue_sum": 2355291.727741499,
     "cb_remittance_share": 0.00691700501308072,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8242276.939529812,
     "budget_revenue_sum": 160508688.12865284,
     "cb_remittance_share": 0.051350970689657396,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 679.09981496,
     "budget_revenue_sum": 2311313.156211513,
     "cb_remittance_share": 0.00029381557974303944,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3458517.290391574,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 99285.92086881,
     "budget_revenue_sum": 10568220.617442248,
     "cb_remittance_share": 0.009394762322140041,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1627.7834618000002,
     "budget_revenue_sum": 10007219.257415311,
     "cb_remittance_share": 0.00016266091707682119,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2921968.009179573,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 58.409110878,
     "budget_revenue_sum": 3030479.035101234,
     "cb_remittance_share": 1.927388713185697e-05,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 9132.1605653674,
     "budget_revenue_sum": 9865563.52892088,
     "cb_remittance_share": 0.0009256603070464743,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2686.5214554463,
     "budget_revenue_sum": 1682929.075683612,
     "cb_remittance_share": 0.0015963367050123756,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 229.4175066181,
     "budget_revenue_sum": 1146881.828815983,
     "cb_remittance_share": 0.00020003587192147414,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 417.270160206,
     "budget_revenue_sum": 1354645.324230404,
     "cb_remittance_share": 0.00030802908535712694,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 69975.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2279.486421652,
     "budget_revenue_sum": 1098789.814720959,
     "cb_remittance_share": 0.0020745427297493495,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 10622.572037898,
     "budget_revenue_sum": 246247.996722892,
     "cb_remittance_share": 0.04313769930827824,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1442.3919547936,
     "budget_revenue_sum": 954502.087445733,
     "cb_remittance_share": 0.001511145940658412,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 285.5977911648,
     "budget_revenue_sum": 2458251.575711964,
     "cb_remittance_share": 0.0001161792364892859,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 16291.5646880555,
     "budget_revenue_sum": 1301084.920801499,
     "cb_remittance_share": 0.012521522944113066,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4597.788896812,
     "budget_revenue_sum": 22757812.59305284,
     "cb_remittance_share": 0.00020203123116566759,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 679.09981496,
     "budget_revenue_sum": 644324.275311513,
     "cb_remittance_share": 0.0010539721084257985,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 897296.271121574,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 629.86078581,
     "budget_revenue_sum": 2427939.268642249,
     "cb_remittance_share": 0.0002594219690520638,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1675870.346425312,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 999685.093049573,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 58.409110878,
     "budget_revenue_sum": 1094787.695571234,
     "cb_remittance_share": 5.33519979392201e-05,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 9132.1605653674,
     "budget_revenue_sum": 1286640.792080879,
     "cb_remittance_share": 0.007097676850893242,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2686.5214554463,
     "budget_revenue_sum": 473033.576793612,
     "cb_remittance_share": 0.005679346218203976,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 229.4175066181,
     "budget_revenue_sum": 413419.644988983,
     "cb_remittance_share": 0.0005549264757948637,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 417.270160206,
     "budget_revenue_sum": 497497.657430404,
     "cb_remittance_share": 0.000838737939714566,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.85% [2.34% to 3.32%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "18 [11 to 34]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 1]; 99.71% [91.08% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.81% [0.79% to 5.45%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "2.15% [-0.96% to 5.27%]; 3.03% [-0.94% to 6.91%]; 0.92% [-5.63% to 10.10%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.26% [-2.97% to 5.80%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.26% [13.45% to 19.73%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.76% [0.65% to 6.62%]; -0.02% [-1.50% to 0.78%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.29% [-4.55% to 0.76%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.36% [-0.55% to 1.46%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-1.85% [-4.26% to 1.05%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m620 [505 to 1,135])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,563,586 [626,513 to 10,133,042]",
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
   "value": "4,676,092 [591,873 to 6,549,478]",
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
   "value": "12,730 [6,464 to 19,963]",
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
   "value": "146,080 [8,582 to 427,667]",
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
   "value": "69,975 [8,302 to 175,836]",
   "verdict": "FAIL"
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
