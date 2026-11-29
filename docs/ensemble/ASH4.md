# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 99b6dd564 (2026-11-29T04:36Z), label ASH4g, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.222.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.86% [2.29% to 3.47%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (12/16 in band) | 2.83% [1.86% to 3.59%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.53% [2.15% to 7.34%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 12 [0 to 28]; 0 [0 to 3] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 12 [5 to 35] | < 12 in every seed* | FAIL | 13 [5 to 21] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 9]; 98.33% [93.51% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 11]; 97.82% [95.64% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 4.93% [4.43% to 6.05%]; 21.76% [17.41% to 25.83%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.91% [2.35% to 3.58%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.71% [1.17% to 6.09%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.51% [1.09% to 5.50%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.84% [1.16% to 7.49%]; 1.97% [0.78% to 2.45%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.71% [1.17% to 6.09%]; longest spell 91 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.68% [0.25% to 9.24%]; 17.10% [9.28% to 37.71%]; 9.33% [4.79% to 12.43%]; 10.08% [5.83% to 26.74%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.18% [7.55% to 11.67%]; 10.58% [8.14% to 11.99%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 109.91% [25.87% to 306.80%]; 44.58% [2.13% to 166.84%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.84% [0.93% to 9.21%]; 5.26% [-0.07% to 12.63%]; 16.95% [-23.86% to 51.29%]; 69.14% [-26.53% to 172.77%]; 57.59% [-31.01% to 325.39%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.62% [-2.79% to 4.32%]; 2.53% [-0.71% to 9.31%]; -0.14% [-4.35% to 9.99%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.46% [-1.92% to 4.93%]; 2.02% [-3.22% to 7.50%]; -0.23% [-2.35% to 7.34%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.62% [-5.93% to 6.19%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (14/16 below) | -0.10% [-3.70% to 2.92%] | FAIL |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.52% [-0.46% to 9.47%]; 4.49% [0.88% to 11.70%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.12% [-6.03% to 3.36%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 61.43% [-35.60% to 223.05%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.77% [13.10% to 21.26%] | median ≥ 2.00%* | PASS | 17.58% [13.37% to 21.59%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.91% [1.22% to 4.25%]; -0.04% [-1.28% to 1.92%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.90% [0.91% to 5.06%]; 0.08% [-1.71% to 0.72%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 21.74% [16.25% to 29.37%]; 4.56% [-0.28% to 44.51%]; -27.06% [-37.82% to -2.62%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.72% [-6.39% to 1.04%] | median ≤ -0.50%* | PASS | -2.13% [-4.04% to -0.68%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.45% [-0.95% to 5.43%] | median ≥ +0.50%* | FAIL | 0.41% [-0.64% to 3.82%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.58% [-7.06% to 1.60%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.22% [-4.16% to 1.44%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.03% [0.64% to 3.17%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -28.28% [-44.81% to -14.35%]; 6.86% [-48.97% to 135.96%]; -45.28% [-60.11% to -9.07%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m590 [477 to 642]) | ≥ baseline 16 - 2* | PASS | 16/16 (m594 [484 to 660]) | PASS |
| AUTO2 | T2 | info | final population | 7,492,648 [3,736,234 to 10,894,829] | ≥ 75.00% of baseline 7,771,988* | PASS | 7,771,988 [3,997,257 to 8,873,521] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.69%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.14%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 55 total; 16/16 runs with failures (16/16 runs observed) | - | info | 58 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,572,368 [4,132,441 to 8,262,303] | ≥ 75.00% of baseline 4,912,754* | PASS | 4,912,754 [2,301,055 to 7,383,250] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 103.93% [94.61% to 152.46%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.01% to 0.62%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.33%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 45 total; 16/16 runs with failures (16/16 runs observed) | - | info | 46 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 16,042 [8,257 to 22,185] | ≥ 75.00% of baseline 16,140* | PASS | 16,140 [8,343 to 28,077] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 119.20% [50.54% to 251.22%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.24% [0.00% to 1.98%] (16/16 runs observed) | - | info | 0.33% [0.00% to 1.87%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 19 total; 10/16 runs with failures (16/16 runs observed) | - | info | 31 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 224,030 [121,556 to 550,099] | ≥ 75.00% of baseline 159,928* | PASS | 159,928 [98,755 to 803,864] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 100.81% [87.19% to 120.19%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.70% [0.00% to 6.17%] (16/16 runs observed) | - | info | 0.64% [0.00% to 5.84%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 43 total; 16/16 runs with failures (16/16 runs observed) | - | info | 47 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 94,412 [40,112 to 257,763] | ≥ 75.00% of baseline 81,021* | PASS | 81,021 [38,160 to 392,442] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 74.33% [58.14% to 118.63%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.09% [0.00% to 1.99%] (16/16 runs observed) | - | info | 0.08% [0.00% to 1.88%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 44 total; 16/16 runs with failures (16/16 runs observed) | - | info | 42 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict ZERO_HOT H2 (info) FAIL -> PASS
time per run (median s): AUTO2 389.4, ZERO_SLACK 335.8, ZERO_HOT 30.2, SHOCK 94.1, HIGH 67.3; total 256.7 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7492648.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1392733.992277967,
     "budget_revenue_sum": 3977329808.393271,
     "cb_remittance_share": 0.00035016809250741827,
     "bank_failures": 6
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1328875.315979939,
     "budget_revenue_sum": 10077316832.76016,
     "cb_remittance_share": 0.00013186797021801707,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9269892.788964793,
     "budget_revenue_sum": 36822305656.84172,
     "cb_remittance_share": 0.00025174666886299153,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5122353.252115303,
     "budget_revenue_sum": 14987331871.138973,
     "cb_remittance_share": 0.0003417788633865773,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3831774.2613031287,
     "budget_revenue_sum": 11117839113.728983,
     "cb_remittance_share": 0.00034465099036839103,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1250871.468255623,
     "budget_revenue_sum": 7697583650.64029,
     "cb_remittance_share": 0.0001625018349948785,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 248246.766931,
     "budget_revenue_sum": 9803274579.52173,
     "cb_remittance_share": 2.5322841354415183e-05,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2574428.80029653,
     "budget_revenue_sum": 12699571168.202642,
     "cb_remittance_share": 0.00020271777418299128,
     "bank_failures": 9
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1830804.704119965,
     "budget_revenue_sum": 39557532510.946594,
     "cb_remittance_share": 4.6282075445765834e-05,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1678304.85101325,
     "budget_revenue_sum": 5127914021.250038,
     "cb_remittance_share": 0.0003272880247325456,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6466709.224551094,
     "budget_revenue_sum": 21627443680.113667,
     "cb_remittance_share": 0.0002990047885547011,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 43122077.66063612,
     "budget_revenue_sum": 6288106426.127467,
     "cb_remittance_share": 0.006857720709283998,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2186254.177913125,
     "budget_revenue_sum": 7304461559.578232,
     "cb_remittance_share": 0.00029930394733152134,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2317281.7505148933,
     "budget_revenue_sum": 10820834545.717945,
     "cb_remittance_share": 0.00021415000300803005,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2763683.32318365,
     "budget_revenue_sum": 82132374375.14793,
     "cb_remittance_share": 3.3649134634294716e-05,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 28388091.686367996,
     "budget_revenue_sum": 7265170801.519315,
     "cb_remittance_share": 0.003907422476623866,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5572368.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1392733.992277967,
     "budget_revenue_sum": 2245242701.483271,
     "cb_remittance_share": 0.0006203044291638884,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1328875.315979939,
     "budget_revenue_sum": 3600193353.2101607,
     "cb_remittance_share": 0.0003691122074860311,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9269892.788964793,
     "budget_revenue_sum": 12915788049.461723,
     "cb_remittance_share": 0.0007177179397389634,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5122353.252115303,
     "budget_revenue_sum": 5819183169.028974,
     "cb_remittance_share": 0.0008802529673541883,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3438042.7272649794,
     "budget_revenue_sum": 4418992365.968983,
     "cb_remittance_share": 0.0007780150863671149,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1260059.554365623,
     "budget_revenue_sum": 4117560085.88029,
     "cb_remittance_share": 0.0003060209269772528,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 246744.057591,
     "budget_revenue_sum": 3397151763.2317305,
     "cb_remittance_share": 7.263262720893897e-05,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2574428.80029653,
     "budget_revenue_sum": 4194562341.9426417,
     "cb_remittance_share": 0.0006137538533052834,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1830804.704119965,
     "budget_revenue_sum": 15976379680.896593,
     "cb_remittance_share": 0.00011459446637395014,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1678304.85101325,
     "budget_revenue_sum": 1700508666.5300379,
     "cb_remittance_share": 0.0009869428389553017,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6466709.224551094,
     "budget_revenue_sum": 8099535931.093668,
     "cb_remittance_share": 0.0007984049061040345,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 19960970.54599212,
     "budget_revenue_sum": 3229235260.717467,
     "cb_remittance_share": 0.0061813305425004,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2186254.177913125,
     "budget_revenue_sum": 2725080973.9582324,
     "cb_remittance_share": 0.000802271271498237,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1816270.1494970934,
     "budget_revenue_sum": 3260136923.2479444,
     "cb_remittance_share": 0.0005571146832960672,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2763683.32318365,
     "budget_revenue_sum": 19768076129.347935,
     "cb_remittance_share": 0.00013980537636035562,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 15504181.006815694,
     "budget_revenue_sum": 3229901197.2293153,
     "cb_remittance_share": 0.004800202873114367,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 16042.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 117.9981104565,
     "budget_revenue_sum": 95498.478798808,
     "cb_remittance_share": 0.0012356019901122533,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 130008.336271391,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 351599.065349719,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 480.1484550269,
     "budget_revenue_sum": 363347.05787866,
     "cb_remittance_share": 0.0013214595924628237,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 177459.73255633799,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2786.902218234,
     "budget_revenue_sum": 140695.13415884099,
     "cb_remittance_share": 0.019808092404159927,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 570.089720352,
     "budget_revenue_sum": 228029.369641509,
     "cb_remittance_share": 0.0025000714655671464,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 513.41436555057,
     "budget_revenue_sum": 228703.21799487,
     "cb_remittance_share": 0.0022448934914509437,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1886.94612927,
     "budget_revenue_sum": 154966.740469608,
     "cb_remittance_share": 0.012176458790782059,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 300479.624189301,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1223.2321829025,
     "budget_revenue_sum": 275768.276846649,
     "cb_remittance_share": 0.004435724793619836,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 314108.93270324,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1511.375395144,
     "budget_revenue_sum": 168488.479711478,
     "cb_remittance_share": 0.00897020020438252,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 653.4816952734,
     "budget_revenue_sum": 125148.541011951,
     "cb_remittance_share": 0.005221648530532977,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1980.9954697,
     "budget_revenue_sum": 602363.076757979,
     "cb_remittance_share": 0.0032887066723313392,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 299.970050038,
     "budget_revenue_sum": 83012.46019739,
     "cb_remittance_share": 0.0036135545112712052,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 224030.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 264484.80994677497,
     "budget_revenue_sum": 8447064.205421109,
     "cb_remittance_share": 0.03131085588020456,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 17278.863645766,
     "budget_revenue_sum": 3653868.576770791,
     "cb_remittance_share": 0.004728923135225811,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 200844.535512613,
     "budget_revenue_sum": 59497541.07952412,
     "cb_remittance_share": 0.0033756779165741518,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 12835.4974377025,
     "budget_revenue_sum": 16481483.52605316,
     "cb_remittance_share": 0.0007787828939920816,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 456421.56998851,
     "budget_revenue_sum": 11648967.983962739,
     "cb_remittance_share": 0.039181288043444756,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 261659.504767433,
     "budget_revenue_sum": 7849946.990580241,
     "cb_remittance_share": 0.033332646077918554,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3846941.643660409,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 609062.4607153801,
     "budget_revenue_sum": 23512985.86183157,
     "cb_remittance_share": 0.025903237653201083,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 11641.93353214,
     "budget_revenue_sum": 41551220.50928331,
     "cb_remittance_share": 0.0002801827091827297,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 38407.3020597,
     "budget_revenue_sum": 9181386.918558002,
     "cb_remittance_share": 0.00418316997207347,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 740551.60933061,
     "budget_revenue_sum": 27890231.43876834,
     "cb_remittance_share": 0.02655236515180792,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 5487889.45475684,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 351447.546225575,
     "budget_revenue_sum": 5697749.978170278,
     "cb_remittance_share": 0.06168181257023769,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 275468.0246252661,
     "budget_revenue_sum": 10116515.58760455,
     "cb_remittance_share": 0.027229535924680276,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 523853.158619395,
     "budget_revenue_sum": 56045520.91093368,
     "cb_remittance_share": 0.009346922824607001,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1253.6767929652,
     "budget_revenue_sum": 4405588.17556516,
     "cb_remittance_share": 0.000284565134780074,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 94411.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 25955.954977165,
     "budget_revenue_sum": 1304136.939451108,
     "cb_remittance_share": 0.019902783359613662,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 765.52430774,
     "budget_revenue_sum": 823555.626820791,
     "cb_remittance_share": 0.0009295356413205361,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6468.528867623,
     "budget_revenue_sum": 13634333.719624119,
     "cb_remittance_share": 0.0004744294074533867,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 12835.4974377025,
     "budget_revenue_sum": 2822622.23375316,
     "cb_remittance_share": 0.004547366375923251,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6261.55713066,
     "budget_revenue_sum": 2175152.137752738,
     "cb_remittance_share": 0.002878675482961453,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 157.950187913,
     "budget_revenue_sum": 1120536.637700241,
     "cb_remittance_share": 0.00014095941408678316,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 966492.567040409,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6887.7861472801,
     "budget_revenue_sum": 2869823.40414157,
     "cb_remittance_share": 0.0024000731673384603,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 300.18910370000003,
     "budget_revenue_sum": 6927585.255943308,
     "cb_remittance_share": 4.3332430076188825e-05,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1403280.438018001,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 51.53639322,
     "budget_revenue_sum": 4781909.312168339,
     "cb_remittance_share": 1.0777367335021879e-05,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1647431.84370684,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6429.895690575,
     "budget_revenue_sum": 1040272.976612278,
     "cb_remittance_share": 0.006180969644635399,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3088.8343237993,
     "budget_revenue_sum": 2148066.524174551,
     "cb_remittance_share": 0.0014379602721969994,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 13688.971599855,
     "budget_revenue_sum": 11218027.114833679,
     "cb_remittance_share": 0.0012202655119057408,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 582.2744870752,
     "budget_revenue_sum": 745005.37213516,
     "cb_remittance_share": 0.0007815708568737178,
     "bank_failures": 2
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.86% [2.29% to 3.47%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "12 [5 to 35]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 9]; 98.33% [93.51% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.71% [1.17% to 6.09%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.62% [-2.79% to 4.32%]; 2.53% [-0.71% to 9.31%]; -0.14% [-4.35% to 9.99%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.62% [-5.93% to 6.19%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.77% [13.10% to 21.26%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.91% [1.22% to 4.25%]; -0.04% [-1.28% to 1.92%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.72% [-6.39% to 1.04%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.45% [-0.95% to 5.43%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.58% [-7.06% to 1.60%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m590 [477 to 642])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,492,648 [3,736,234 to 10,894,829]",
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
   "value": "5,572,368 [4,132,441 to 8,262,303]",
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
   "value": "16,042 [8,257 to 22,185]",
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
   "value": "224,030 [121,556 to 550,099]",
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
   "value": "94,412 [40,112 to 257,763]",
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
