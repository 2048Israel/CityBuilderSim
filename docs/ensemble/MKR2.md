# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit ab921334d (2026-12-01T03:18Z), label MKR2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.239.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.88% [2.34% to 3.52%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (11/16 in band) | 2.89% [2.14% to 3.44%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.60% [1.90% to 6.49%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 12 [0 to 28]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 21 [13 to 43] | < 12 in every seed* | FAIL | 20 [12 to 33] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 13]; 97.43% [93.97% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 9]; 98.84% [92.59% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.76% [5.10% to 6.40%]; 0.49% [0.00% to 6.16%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.96% [2.47% to 3.62%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.79% [1.34% to 5.82%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.65% [1.54% to 5.58%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.60% [1.54% to 6.79%]; 1.97% [1.15% to 2.45%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.79% [1.34% to 5.82%]; longest spell 90 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.01% [1.81% to 9.20%]; 17.66% [11.55% to 26.02%]; 10.04% [6.75% to 14.85%]; 11.53% [4.65% to 17.01%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.32% [6.37% to 11.48%]; 10.50% [7.32% to 11.65%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 101.98% [35.64% to 259.17%]; 61.80% [2.30% to 142.64%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 5.19% [0.73% to 10.32%]; 6.98% [1.73% to 9.30%]; 16.40% [-5.46% to 56.71%]; 84.01% [-5.26% to 175.52%]; 81.42% [-28.70% to 264.07%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.63% [-0.58% to 4.71%]; 4.22% [0.02% to 6.75%]; 2.29% [-5.24% to 6.58%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.38% [-1.38% to 3.64%]; 2.52% [-1.40% to 8.05%]; 0.26% [-3.17% to 6.25%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.68% [-2.26% to 3.37%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -1.48% [-3.94% to 1.95%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.02% [1.80% to 8.51%]; 4.69% [1.71% to 7.57%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.88% [-10.80% to 2.71%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 110.03% [-13.66% to 242.68%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.88% [12.81% to 20.58%] | median ≥ 2.00%* | PASS | 17.80% [14.62% to 21.25%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.56% [1.23% to 5.20%]; 0.06% [-1.01% to 0.97%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.68% [0.96% to 5.61%]; -0.32% [-1.92% to 0.95%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 27.30% [14.63% to 28.48%]; 1.78% [1.13% to 8.32%]; -26.68% [-30.83% to -17.46%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.91% [-4.85% to -1.52%] | median ≤ -0.50%* | PASS | -2.63% [-4.03% to -1.26%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.46% [-1.88% to 2.18%] | median ≥ +0.50%* | FAIL | 0.46% [-2.19% to 3.69%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.06% [-6.04% to -0.38%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.05% [-4.95% to 3.14%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.97% [0.65% to 2.52%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -25.47% [-44.10% to -3.40%]; -10.38% [-25.07% to 6.13%]; -40.06% [-50.06% to -28.14%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m590 [478 to 745]) | ≥ baseline 16 - 2* | PASS | 16/16 (m614 [491 to 872]) | PASS |
| AUTO2 | T2 | info | final population | 7,278,895 [6,058,776 to 8,990,712] | ≥ 75.00% of baseline 7,565,202* | PASS | 7,565,202 [6,041,669 to 12,959,318] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.18%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.11%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 32 total; 13/16 runs with failures (16/16 runs observed) | - | info | 42 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,081,386 [4,072,229 to 6,334,188] | ≥ 75.00% of baseline 5,747,831* | PASS | 5,747,831 [3,396,976 to 12,862,492] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.16% [82.52% to 122.05%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.48%] (16/16 runs observed) | - | info | 0.05% [0.00% to 0.38%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 11/16 runs with failures (16/16 runs observed) | - | info | 29 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 14,697 [7,063 to 24,836] | ≥ 75.00% of baseline 16,621* | PASS | 16,621 [8,155 to 21,372] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 111.23% [35.80% to 220.35%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 4.60%] (16/16 runs observed) | - | info | 0.15% [0.00% to 7.31%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 15 total; 11/16 runs with failures (16/16 runs observed) | - | info | 14 total; 9/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 184,656 [70,657 to 688,324] | ≥ 75.00% of baseline 198,361* | PASS | 198,361 [55,095 to 591,796] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 97.77% [72.83% to 111.00%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 3.85%] (16/16 runs observed) | - | info | 0.27% [0.00% to 11.09%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 20 total; 11/16 runs with failures (16/16 runs observed) | - | info | 27 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 82,142 [36,017 to 231,190] | ≥ 75.00% of baseline 75,056* | PASS | 75,056 [15,490 to 428,345] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 81.58% [58.28% to 104.26%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 1.33%] (16/16 runs observed) | - | info | 0.08% [0.00% to 3.78%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 20 total; 11/16 runs with failures (16/16 runs observed) | - | info | 27 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 21/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict AUTO2 A3 (info) PASS -> FAIL
changed verdict ZERO_HOT H2 (info) PASS -> VACUOUS
time per run (median s): AUTO2 444.0, ZERO_SLACK 358.8, ZERO_HOT 29.9, SHOCK 85.8, HIGH 72.2; total 261.0 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7278895.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1405.3127759736,
     "budget_revenue_sum": 11805824854.494421,
     "cb_remittance_share": 1.190355433266151e-07,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5768905.72628599,
     "budget_revenue_sum": 16182620672.609972,
     "cb_remittance_share": 0.00035648773106634077,
     "bank_failures": 5
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 192148.84613421,
     "budget_revenue_sum": 37249658017.2854,
     "cb_remittance_share": 5.158405643483892e-06,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4254537.982929559,
     "budget_revenue_sum": 7308578905.661087,
     "cb_remittance_share": 0.0005821293082892044,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 404714.08964774,
     "budget_revenue_sum": 11498460649.567928,
     "cb_remittance_share": 3.519724091615235e-05,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1844811.527594583,
     "budget_revenue_sum": 12343856593.447086,
     "cb_remittance_share": 0.00014945179520101746,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 356314.80900545,
     "budget_revenue_sum": 13983972960.017866,
     "cb_remittance_share": 2.54802272590346e-05,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 689804.467792079,
     "budget_revenue_sum": 7629665287.592991,
     "cb_remittance_share": 9.041084265043803e-05,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 404813.64013523,
     "budget_revenue_sum": 17498785833.23621,
     "cb_remittance_share": 2.3133813053837696e-05,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1772795.9452478,
     "budget_revenue_sum": 7669536556.063232,
     "cb_remittance_share": 0.00023114772741337255,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 851965.21735293,
     "budget_revenue_sum": 25559643889.983246,
     "cb_remittance_share": 3.3332436907965406e-05,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4550784.086913552,
     "budget_revenue_sum": 6278201615.39029,
     "cb_remittance_share": 0.0007248547220525425,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 113056.218207,
     "budget_revenue_sum": 22117671205.954506,
     "cb_remittance_share": 5.1115787532171596e-06,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 50787233.3912358,
     "budget_revenue_sum": 31722976227.38068,
     "cb_remittance_share": 0.0016009605475604905,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 14904958.8528054,
     "budget_revenue_sum": 8261054150.7101,
     "cb_remittance_share": 0.0018042441776663825,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 224355.354133731,
     "budget_revenue_sum": 10423158954.585485,
     "cb_remittance_share": 2.1524698520982433e-05,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5081385.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1405.3127759736,
     "budget_revenue_sum": 5163232956.19442,
     "cb_remittance_share": 2.7217690696826337e-07,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5768905.72628599,
     "budget_revenue_sum": 5880828086.0899725,
     "cb_remittance_share": 0.000980968265324961,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 192148.84613421,
     "budget_revenue_sum": 12857810594.2854,
     "cb_remittance_share": 1.4944134129616884e-05,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4254537.982929559,
     "budget_revenue_sum": 3211610308.291087,
     "cb_remittance_share": 0.0013247366817655468,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 404714.08964774,
     "budget_revenue_sum": 3878612356.6279273,
     "cb_remittance_share": 0.00010434507304040024,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1844811.527594583,
     "budget_revenue_sum": 4188060590.0870857,
     "cb_remittance_share": 0.0004404930367915767,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 356314.80900545,
     "budget_revenue_sum": 4615279911.557865,
     "cb_remittance_share": 7.720329337190248e-05,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 689804.467792079,
     "budget_revenue_sum": 2294856305.6329913,
     "cb_remittance_share": 0.0003005872158962083,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 404813.64013523,
     "budget_revenue_sum": 4838252640.026212,
     "cb_remittance_share": 8.366938856938998e-05,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1772795.9452478,
     "budget_revenue_sum": 2166673242.1632323,
     "cb_remittance_share": 0.0008182110300479917,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 851965.21735293,
     "budget_revenue_sum": 10045136638.773245,
     "cb_remittance_share": 8.481370119590286e-05,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4543873.484836862,
     "budget_revenue_sum": 2627567863.1702905,
     "cb_remittance_share": 0.0017293077558630415,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 460548.460367,
     "budget_revenue_sum": 4612795470.074506,
     "cb_remittance_share": 9.984150898404374e-05,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 50787233.3912358,
     "budget_revenue_sum": 17678314010.48068,
     "cb_remittance_share": 0.0028728550336376154,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 14691039.3046322,
     "budget_revenue_sum": 3044452546.5901003,
     "cb_remittance_share": 0.004825511017107725,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 224355.354133731,
     "budget_revenue_sum": 2862343459.3954854,
     "cb_remittance_share": 7.838170272588946e-05,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 14697.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 693.5384534644,
     "budget_revenue_sum": 153182.889915518,
     "cb_remittance_share": 0.004527519058080794,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 71.1119723521,
     "budget_revenue_sum": 142698.504054041,
     "cb_remittance_share": 0.0004983371957786563,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 39878.419014094,
     "budget_revenue_sum": 865981.255921709,
     "cb_remittance_share": 0.046049979420916355,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 55.0763226214,
     "budget_revenue_sum": 133621.48436368,
     "cb_remittance_share": 0.0004121816404276559,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 19.289683313,
     "budget_revenue_sum": 183943.482161908,
     "cb_remittance_share": 0.00010486744670855541,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 433.3464960176,
     "budget_revenue_sum": 100269.823224921,
     "cb_remittance_share": 0.00432180372997702,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 250122.586817889,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 189326.42259312,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 290370.316662998,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 249290.304505641,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 152794.958412959,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2983.46729803,
     "budget_revenue_sum": 491811.567103,
     "cb_remittance_share": 0.006066281270292232,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2043.0957385674,
     "budget_revenue_sum": 299213.270140258,
     "cb_remittance_share": 0.00682822569202792,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1341.5142866975,
     "budget_revenue_sum": 211229.152538211,
     "cb_remittance_share": 0.006350990242480012,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 85.7717596141,
     "budget_revenue_sum": 309826.614207889,
     "cb_remittance_share": 0.00027683793347897624,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 219.17451435108,
     "budget_revenue_sum": 159604.34741849,
     "cb_remittance_share": 0.0013732364932165302,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 184655.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1405.3127759736,
     "budget_revenue_sum": 4753990.852700118,
     "cb_remittance_share": 0.00029560695834646513,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3950.53288012,
     "budget_revenue_sum": 10184551.999822741,
     "cb_remittance_share": 0.0003878946153143268,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6163.0205639999995,
     "budget_revenue_sum": 26307659.51188131,
     "cb_remittance_share": 0.00023426715558701064,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5995.1596440813,
     "budget_revenue_sum": 3042982.57015728,
     "cb_remittance_share": 0.001970159048190484,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 622687.60417985,
     "budget_revenue_sum": 25048729.731727507,
     "cb_remittance_share": 0.024859049175301465,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 21868.252058983002,
     "budget_revenue_sum": 9938159.22119572,
     "cb_remittance_share": 0.0022004328540383257,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 315209.073013,
     "budget_revenue_sum": 11665571.664545389,
     "cb_remittance_share": 0.027020456611740667,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 380.053359179,
     "budget_revenue_sum": 4899668.67747112,
     "cb_remittance_share": 7.756715488263546e-05,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 11942988.721211597,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 75217.48893118,
     "budget_revenue_sum": 7063656.141143541,
     "cb_remittance_share": 0.010648520741696662,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 166.16128743,
     "budget_revenue_sum": 1753583.397084759,
     "cb_remittance_share": 9.475528093287975e-05,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 55856.799054932,
     "budget_revenue_sum": 11336728.7316606,
     "cb_remittance_share": 0.004927064974125928,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2814774.425846258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1697943.630569999,
     "budget_revenue_sum": 44125002.05177821,
     "cb_remittance_share": 0.03848030711879758,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1796558.392790289,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2060.067855631,
     "budget_revenue_sum": 2564264.91956519,
     "cb_remittance_share": 0.000803375595053695,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 82141.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1405.3127759736,
     "budget_revenue_sum": 1664370.366720118,
     "cb_remittance_share": 0.0008443509954716219,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3950.53288012,
     "budget_revenue_sum": 1789429.388872741,
     "cb_remittance_share": 0.0022077053750685608,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 4497955.138921309,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1274.8645372813,
     "budget_revenue_sum": 1122223.37527728,
     "cb_remittance_share": 0.0011360167372795147,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3193.82197724,
     "budget_revenue_sum": 4505975.420627508,
     "cb_remittance_share": 0.0007087970259711766,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 11407.670425483,
     "budget_revenue_sum": 1602269.268385721,
     "cb_remittance_share": 0.007119696202484228,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2782.16107144,
     "budget_revenue_sum": 2468898.221055389,
     "cb_remittance_share": 0.0011268836632118027,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 380.053359179,
     "budget_revenue_sum": 1559563.83203112,
     "cb_remittance_share": 0.0002436920832435772,
     "bank_failures": 0
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2168792.992051598,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 35152.4768698,
     "budget_revenue_sum": 2634458.336673541,
     "cb_remittance_share": 0.013343341354255795,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 166.16128743,
     "budget_revenue_sum": 706434.093964759,
     "cb_remittance_share": 0.00023521130824454386,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 843.572618832,
     "budget_revenue_sum": 1978176.7257806,
     "cb_remittance_share": 0.0004264394620754227,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 895172.326976258,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 866.723139139,
     "budget_revenue_sum": 5588042.111278211,
     "cb_remittance_share": 0.00015510318674759332,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 742084.172700289,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2060.067855631,
     "budget_revenue_sum": 979684.47485519,
     "cb_remittance_share": 0.0021027870794170793,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.88% [2.34% to 3.52%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "21 [13 to 43]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 13]; 97.43% [93.97% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.79% [1.34% to 5.82%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.63% [-0.58% to 4.71%]; 4.22% [0.02% to 6.75%]; 2.29% [-5.24% to 6.58%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.68% [-2.26% to 3.37%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.88% [12.81% to 20.58%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.56% [1.23% to 5.20%]; 0.06% [-1.01% to 0.97%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.91% [-4.85% to -1.52%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.46% [-1.88% to 2.18%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.06% [-6.04% to -0.38%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m590 [478 to 745])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,278,895 [6,058,776 to 8,990,712]",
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
   "value": "5,081,386 [4,072,229 to 6,334,188]",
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
   "value": "14,697 [7,063 to 24,836]",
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
   "value": "184,656 [70,657 to 688,324]",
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
   "value": "82,142 [36,017 to 231,190]",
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
