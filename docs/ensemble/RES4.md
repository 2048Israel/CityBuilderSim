# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 643e01499 (2026-11-29T16:27Z), label RES4, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.224.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.99% [2.22% to 3.34%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (9/16 in band) | 2.91% [2.31% to 3.36%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.99% [1.94% to 4.97%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 15]; 0 [0 to 7] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 12 [7 to 33] | < 12 in every seed* | FAIL | 13 [10 to 24] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 13]; 98.89% [91.66% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 4]; 99.92% [91.56% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.06% [4.14% to 5.73%]; 21.18% [16.20% to 25.79%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 3.05% [2.31% to 3.42%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.76% [1.13% to 5.85%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.23% [1.29% to 5.37%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.85% [1.63% to 7.69%]; 2.07% [1.14% to 2.84%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.76% [1.13% to 5.85%]; longest spell 92 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.79% [1.45% to 9.55%]; 17.00% [9.95% to 33.45%]; 8.79% [5.92% to 12.67%]; 10.81% [7.09% to 22.36%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.42% [7.89% to 11.25%]; 10.64% [8.72% to 11.53%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 112.19% [38.34% to 319.86%]; 50.17% [-8.92% to 165.18%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.58% [0.52% to 10.69%]; 5.92% [-0.10% to 11.96%]; 13.23% [-6.50% to 44.88%]; 70.12% [-19.91% to 139.59%]; 82.25% [-20.06% to 245.48%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.32% [-0.69% to 3.88%]; 3.22% [-1.99% to 9.04%]; 0.91% [-4.69% to 10.97%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.30% [-1.03% to 3.88%]; 3.22% [-1.06% to 8.94%]; 0.91% [-3.68% to 10.97%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | 1.19% [-8.19% to 4.63%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | FAIL (13/16 below) | 0.71% [-5.45% to 3.36%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.14% [-0.33% to 11.28%]; 4.27% [0.62% to 12.24%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.44% [-10.88% to 4.77%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 84.61% [-31.46% to 231.75%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.57% [15.73% to 19.87%] | median ≥ 2.00%* | PASS | 17.89% [15.95% to 19.86%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.39% [1.35% to 3.91%]; -0.06% [-1.61% to 0.72%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.62% [1.03% to 4.72%]; -0.20% [-1.14% to 0.42%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.74% [19.05% to 34.11%]; 2.08% [-0.84% to 22.08%]; -28.94% [-39.76% to -11.78%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.64% [-4.47% to -1.21%] | median ≤ -0.50%* | PASS | -2.28% [-3.55% to -0.20%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.43% [-0.32% to 2.07%] | median ≥ +0.50%* | FAIL | 0.30% [-0.19% to 2.10%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -1.90% [-4.29% to -0.39%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.01% [-4.23% to -0.55%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.15% [0.51% to 3.32%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -23.60% [-44.95% to -9.47%]; -2.23% [-30.66% to 59.62%]; -41.09% [-57.40% to -20.89%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m538 [450 to 731]) | ≥ baseline 16 - 2* | PASS | 16/16 (m535 [492 to 716]) | PASS |
| AUTO2 | T2 | info | final population | 7,360,622 [4,695,390 to 12,706,385] | ≥ 75.00% of baseline 7,881,476* | PASS | 7,881,476 [4,403,702 to 11,884,116] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.42%] (16/16 runs observed) | - | info | 0.03% [0.01% to 0.21%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 84 total; 16/16 runs with failures (16/16 runs observed) | - | info | 57 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,998,940 [3,505,766 to 8,122,052] | ≥ 75.00% of baseline 5,629,273* | PASS | 5,629,273 [2,323,877 to 9,739,773] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.58% [94.65% to 138.48%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.02% to 0.83%] (16/16 runs observed) | - | info | 0.10% [0.02% to 0.48%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 60 total; 16/16 runs with failures (16/16 runs observed) | - | info | 44 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 15,555 [9,548 to 21,763] | ≥ 75.00% of baseline 15,498* | PASS | 15,498 [9,520 to 21,463] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 103.16% [54.07% to 462.22%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.00% to 3.72%] (16/16 runs observed) | - | info | 0.15% [0.00% to 2.52%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 12/16 runs with failures (16/16 runs observed) | - | info | 21 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 245,108 [58,095 to 775,621] | ≥ 75.00% of baseline 340,984* | FAIL | 340,984 [79,516 to 486,029] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 98.70% [83.60% to 120.17%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.70% [0.01% to 7.19%] (16/16 runs observed) | - | info | 0.64% [0.00% to 6.22%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 54 total; 16/16 runs with failures (16/16 runs observed) | - | info | 41 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 114,255 [23,546 to 312,328] | ≥ 75.00% of baseline 143,856* | PASS | 143,856 [29,355 to 188,956] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 77.66% [61.11% to 97.40%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.12% [0.00% to 2.68%] (16/16 runs observed) | - | info | 0.06% [0.00% to 0.42%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 53 total; 16/16 runs with failures (16/16 runs observed) | - | info | 40 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 20/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict AUTO2 A3 (info) PASS -> FAIL
changed verdict ZERO_HOT H2 (info) PASS -> FAIL
changed verdict ZERO_HOT F1 (hard) FAIL -> PASS
changed verdict SHOCK T2 (info) PASS -> FAIL
time per run (median s): AUTO2 469.1, ZERO_SLACK 419.9, ZERO_HOT 31.5, SHOCK 107.0, HIGH 75.7; total 293.6 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7360622.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5222607.934754598,
     "budget_revenue_sum": 8113876128.199786,
     "cb_remittance_share": 0.0006436637498819359,
     "bank_failures": 7
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2927759.5397922904,
     "budget_revenue_sum": 11138685972.763098,
     "cb_remittance_share": 0.000262846043685171,
     "bank_failures": 9
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5894640.9978752,
     "budget_revenue_sum": 24123451645.531097,
     "cb_remittance_share": 0.00024435313339445726,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1087027.2427549139,
     "budget_revenue_sum": 5256765018.292792,
     "cb_remittance_share": 0.0002067863484428568,
     "bank_failures": 14
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 126326.840539764,
     "budget_revenue_sum": 2934993907.40711,
     "cb_remittance_share": 4.3041602308253555e-05,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 23960443.634552084,
     "budget_revenue_sum": 5669905540.404855,
     "cb_remittance_share": 0.004225898203030947,
     "bank_failures": 6
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6033415.828088106,
     "budget_revenue_sum": 9554790428.115444,
     "cb_remittance_share": 0.0006314545435067295,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2821831.54202064,
     "budget_revenue_sum": 13559452974.124172,
     "cb_remittance_share": 0.00020810806655737575,
     "bank_failures": 9
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1608619.964153534,
     "budget_revenue_sum": 15101040874.164762,
     "cb_remittance_share": 0.0001065237805498296,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6525328.68644716,
     "budget_revenue_sum": 10457861697.323484,
     "cb_remittance_share": 0.0006239639493527831,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7517971.655952262,
     "budget_revenue_sum": 20061468691.75556,
     "cb_remittance_share": 0.0003747468229502977,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 742923.1494638508,
     "budget_revenue_sum": 6531181698.654974,
     "cb_remittance_share": 0.00011375018851746962,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1344965.0289490807,
     "budget_revenue_sum": 16922091794.329855,
     "cb_remittance_share": 7.947983294829679e-05,
     "bank_failures": 7
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2067616.3306900093,
     "budget_revenue_sum": 5289081683.901552,
     "cb_remittance_share": 0.0003909216106423995,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3637676.1159740663,
     "budget_revenue_sum": 30240393609.884266,
     "cb_remittance_share": 0.00012029195660948899,
     "bank_failures": 9
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7465268.296325422,
     "budget_revenue_sum": 14410910263.48219,
     "cb_remittance_share": 0.0005180289211322552,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5998940.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5399477.326924598,
     "budget_revenue_sum": 3614088710.309786,
     "cb_remittance_share": 0.0014940079670766509,
     "bank_failures": 4
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2927759.5397922904,
     "budget_revenue_sum": 4340771506.553097,
     "cb_remittance_share": 0.0006744790725271679,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5894640.9978752,
     "budget_revenue_sum": 7951358892.641097,
     "cb_remittance_share": 0.0007413375597133001,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1087027.2427549139,
     "budget_revenue_sum": 1976200173.2627926,
     "cb_remittance_share": 0.0005500592791469017,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 153179.19696795617,
     "budget_revenue_sum": 986527321.8771105,
     "cb_remittance_share": 0.0001552711147183386,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 23672985.707702983,
     "budget_revenue_sum": 2852886534.294855,
     "cb_remittance_share": 0.00829790649685064,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5688947.261508825,
     "budget_revenue_sum": 3557170701.665444,
     "cb_remittance_share": 0.0015992899241088704,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2821831.54202064,
     "budget_revenue_sum": 3641125803.2141714,
     "cb_remittance_share": 0.0007749887519760216,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1608619.964153534,
     "budget_revenue_sum": 5105986942.554763,
     "cb_remittance_share": 0.00031504584368338917,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6525328.68644716,
     "budget_revenue_sum": 3563708134.933485,
     "cb_remittance_share": 0.0018310502542231767,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9696063.176212262,
     "budget_revenue_sum": 8244887562.715562,
     "cb_remittance_share": 0.001176009145359253,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 742923.1494638508,
     "budget_revenue_sum": 2737428977.664974,
     "cb_remittance_share": 0.00027139449298062295,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1344965.0289490807,
     "budget_revenue_sum": 4190001611.339855,
     "cb_remittance_share": 0.00032099391687799263,
     "bank_failures": 7
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2067616.3306900093,
     "budget_revenue_sum": 2170304025.7815523,
     "cb_remittance_share": 0.0009526851105321228,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3637676.1159740663,
     "budget_revenue_sum": 8289539731.364266,
     "cb_remittance_share": 0.00043882727314890245,
     "bank_failures": 9
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7465268.296325422,
     "budget_revenue_sum": 4459704126.00219,
     "cb_remittance_share": 0.0016739380204169529,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 15555.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 69165.471769408,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 54.51047300172,
     "budget_revenue_sum": 134781.739270091,
     "cb_remittance_share": 0.0004044351504656407,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 396.8715265392,
     "budget_revenue_sum": 334604.862782689,
     "cb_remittance_share": 0.0011860901340126381,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1077.4732817439,
     "budget_revenue_sum": 234131.07465366,
     "cb_remittance_share": 0.004602008867630065,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 95.533306386,
     "budget_revenue_sum": 240018.067482638,
     "cb_remittance_share": 0.00039802547944816914,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 143807.205610341,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 725.12192327,
     "budget_revenue_sum": 251657.387669209,
     "cb_remittance_share": 0.0028813854025344027,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 680.9559642633,
     "budget_revenue_sum": 208810.91895337,
     "cb_remittance_share": 0.0032611128176461193,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4197.484132023,
     "budget_revenue_sum": 226638.703254408,
     "cb_remittance_share": 0.018520597196107373,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1636.810369549,
     "budget_revenue_sum": 158126.287356451,
     "cb_remittance_share": 0.010351285652203253,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 137034.683107449,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 344709.73573974,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 305.99145884,
     "budget_revenue_sum": 170200.655488878,
     "cb_remittance_share": 0.0017978277343355794,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 143868.171680151,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 19393.47082667798,
     "budget_revenue_sum": 521166.467597279,
     "cb_remittance_share": 0.037211662745853975,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 680.36984420568,
     "budget_revenue_sum": 116686.48634929,
     "cb_remittance_share": 0.005830750976330344,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 245107.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 453.8408426977,
     "budget_revenue_sum": 3505554.667572808,
     "cb_remittance_share": 0.00012946334766815443,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 107280.2419274105,
     "budget_revenue_sum": 11567867.75506719,
     "cb_remittance_share": 0.009273985854516486,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1417729.382572,
     "budget_revenue_sum": 34798139.07094659,
     "cb_remittance_share": 0.040741528726048463,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 77786.42484399697,
     "budget_revenue_sum": 6771268.42410053,
     "cb_remittance_share": 0.011487718396620767,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2966.571974784,
     "budget_revenue_sum": 1165296.186587438,
     "cb_remittance_share": 0.0025457664831733343,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2242.89781395786,
     "budget_revenue_sum": 15972089.88616524,
     "cb_remittance_share": 0.00014042607009747803,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 116152.52324904,
     "budget_revenue_sum": 14842059.22491671,
     "cb_remittance_share": 0.00782590350091342,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6563.71845651,
     "budget_revenue_sum": 10839877.96571147,
     "cb_remittance_share": 0.0006055158994660502,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1702773.058911512,
     "budget_revenue_sum": 23689011.17908251,
     "cb_remittance_share": 0.07188029276692931,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 57021.65353531,
     "budget_revenue_sum": 16215646.141784862,
     "cb_remittance_share": 0.003516458921015503,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1093.3613137515001,
     "budget_revenue_sum": 10704151.33001465,
     "cb_remittance_share": 0.00010214367118350556,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 48560.4085102408,
     "budget_revenue_sum": 10339012.94345404,
     "cb_remittance_share": 0.004696812817222165,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 175569.8844213208,
     "budget_revenue_sum": 8148032.664994278,
     "cb_remittance_share": 0.021547518479596583,
     "bank_failures": 7
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6793.56760070917,
     "budget_revenue_sum": 1090169.242979441,
     "cb_remittance_share": 0.006231663243536661,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1938332.5641037154,
     "budget_revenue_sum": 76779513.63176648,
     "cb_remittance_share": 0.02524543947230419,
     "bank_failures": 7
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 133184.8965304971,
     "budget_revenue_sum": 9613264.89831999,
     "cb_remittance_share": 0.013854283423914848,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 114255.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 453.8408426977,
     "budget_revenue_sum": 759106.780772808,
     "cb_remittance_share": 0.0005978616634614536,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 26870.8068886105,
     "budget_revenue_sum": 2539875.640017191,
     "cb_remittance_share": 0.010579575812786105,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3984373.119276589,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 59008.92646999696,
     "budget_revenue_sum": 2198488.61269253,
     "cb_remittance_share": 0.026840678695955415,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2966.571974784,
     "budget_revenue_sum": 370987.666257438,
     "cb_remittance_share": 0.007996416713016595,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2242.89781395786,
     "budget_revenue_sum": 3044825.965955241,
     "cb_remittance_share": 0.0007366259480955932,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1740.03638796,
     "budget_revenue_sum": 3214247.591837709,
     "cb_remittance_share": 0.0005413510746274385,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4101.28282411,
     "budget_revenue_sum": 2019073.20977147,
     "cb_remittance_share": 0.0020312699927181968,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 114.132123012,
     "budget_revenue_sum": 3517753.859792508,
     "cb_remittance_share": 3.2444601743321515e-05,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5468.61036018,
     "budget_revenue_sum": 3642550.828384861,
     "cb_remittance_share": 0.0015013133976238375,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1093.3613137515001,
     "budget_revenue_sum": 2801124.065266649,
     "cb_remittance_share": 0.000390329484976746,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 354.1154982908,
     "budget_revenue_sum": 2059145.26925404,
     "cb_remittance_share": 0.0001719720816099023,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5104.9530959708,
     "budget_revenue_sum": 1311262.014005278,
     "cb_remittance_share": 0.0038931602085975256,
     "bank_failures": 7
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6793.56760070917,
     "budget_revenue_sum": 363541.381748441,
     "cb_remittance_share": 0.018687192000084604,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 130859.4455590953,
     "budget_revenue_sum": 17328613.86216648,
     "cb_remittance_share": 0.007551639536777977,
     "bank_failures": 7
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1417.0943463470999,
     "budget_revenue_sum": 1515167.19471999,
     "cb_remittance_share": 0.0009352725899064793,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.99% [2.22% to 3.34%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "12 [7 to 33]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 13]; 98.89% [91.66% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.76% [1.13% to 5.85%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.32% [-0.69% to 3.88%]; 3.22% [-1.99% to 9.04%]; 0.91% [-4.69% to 10.97%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "1.19% [-8.19% to 4.63%]",
   "verdict": "FAIL"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.57% [15.73% to 19.87%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.39% [1.35% to 3.91%]; -0.06% [-1.61% to 0.72%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.64% [-4.47% to -1.21%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.43% [-0.32% to 2.07%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-1.90% [-4.29% to -0.39%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m538 [450 to 731])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,360,622 [4,695,390 to 12,706,385]",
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
   "value": "5,998,940 [3,505,766 to 8,122,052]",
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
   "value": "15,555 [9,548 to 21,763]",
   "verdict": "PASS"
  },
  "ZERO_HOT/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "ZERO_HOT/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "PASS"
  },
  "SHOCK/T2": {
   "class": "info",
   "value": "245,108 [58,095 to 775,621]",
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
   "value": "114,255 [23,546 to 312,328]",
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
