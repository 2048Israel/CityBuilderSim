# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit b2d7f119c (2026-11-29T03:29Z), label ASH3, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.222.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.79% [2.44% to 3.29%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (10/16 in band) | 2.83% [1.86% to 3.59%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.48% [2.07% to 4.53%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 32]; 0 [0 to 1] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 14 [9 to 36] | < 12 in every seed* | FAIL | 13 [5 to 21] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 5]; 98.68% [94.66% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 11]; 97.82% [95.64% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.05% [4.34% to 5.68%]; 21.37% [17.59% to 25.93%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.87% [2.51% to 3.37%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.71% [1.43% to 5.98%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.51% [1.09% to 5.50%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.44% [2.00% to 7.46%]; 1.90% [1.31% to 2.48%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.71% [1.43% to 5.98%]; longest spell 107 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.48% [1.43% to 9.78%]; 18.28% [8.00% to 28.57%]; 9.05% [6.43% to 12.17%]; 11.62% [6.35% to 19.34%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.74% [7.20% to 12.15%]; 10.88% [8.84% to 11.86%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 94.91% [48.24% to 300.23%]; 41.57% [-2.63% to 180.20%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.26% [0.54% to 6.89%]; 4.40% [1.60% to 13.46%]; 13.80% [-25.38% to 48.25%]; 41.06% [-36.22% to 226.63%]; 31.77% [-43.95% to 372.71%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.32% [-3.00% to 4.10%]; 2.40% [-2.45% to 9.47%]; 1.36% [-3.05% to 8.18%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.46% [-1.92% to 4.93%]; 2.02% [-3.22% to 7.50%]; -0.23% [-2.35% to 7.34%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.37% [-4.75% to 3.93%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.10% [-3.70% to 2.92%] | FAIL |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.94% [0.68% to 12.08%]; 4.99% [1.57% to 8.61%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.53% [-5.70% to 2.61%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 40.35% [-45.73% to 349.70%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.69% [14.29% to 19.84%] | median ≥ 2.00%* | PASS | 17.58% [13.37% to 21.59%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.78% [0.29% to 5.51%]; 0.09% [-1.69% to 1.30%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.90% [0.91% to 5.06%]; 0.08% [-1.71% to 0.72%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.68% [17.26% to 29.05%]; 1.58% [0.83% to 28.47%]; -25.09% [-34.54% to -12.64%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.53% [-5.58% to 0.34%] | median ≤ -0.50%* | PASS | -2.13% [-4.04% to -0.68%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.65% [0.05% to 4.46%] | median ≥ +0.50%* | PASS | 0.41% [-0.64% to 3.82%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.41% [-6.44% to 0.80%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.22% [-4.16% to 1.44%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.94% [0.73% to 2.70%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -27.39% [-46.29% to -0.73%]; -7.12% [-30.36% to 36.30%]; -42.11% [-59.48% to -21.37%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m586 [460 to 658]) | ≥ baseline 16 - 2* | PASS | 16/16 (m594 [484 to 660]) | PASS |
| AUTO2 | T2 | info | final population | 7,260,428 [5,060,357 to 8,500,675] | ≥ 75.00% of baseline 7,771,988* | PASS | 7,771,988 [3,997,257 to 8,873,521] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.79%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.14%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 42 total; 14/16 runs with failures (16/16 runs observed) | - | info | 58 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,365,240 [3,108,702 to 7,935,378] | ≥ 75.00% of baseline 4,912,754* | PASS | 4,912,754 [2,301,055 to 7,383,250] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 103.59% [96.14% to 147.78%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 1.73%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.33%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 42 total; 14/16 runs with failures (16/16 runs observed) | - | info | 46 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 14,299 [7,152 to 19,603] | ≥ 75.00% of baseline 16,140* | PASS | 16,140 [8,343 to 28,077] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 96.61% [40.81% to 304.76%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 4.41%] (16/16 runs observed) | - | info | 0.33% [0.00% to 1.87%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 17 total; 10/16 runs with failures (16/16 runs observed) | - | info | 31 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 172,659 [101,005 to 696,197] | ≥ 75.00% of baseline 159,928* | PASS | 159,928 [98,755 to 803,864] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 97.76% [86.44% to 148.30%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.46% [0.00% to 10.21%] (16/16 runs observed) | - | info | 0.64% [0.00% to 5.84%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 41 total; 14/16 runs with failures (16/16 runs observed) | - | info | 47 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 75,214 [34,125 to 266,334] | ≥ 75.00% of baseline 81,021* | PASS | 81,021 [38,160 to 392,442] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 77.50% [58.71% to 88.43%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.12% [0.00% to 2.34%] (16/16 runs observed) | - | info | 0.08% [0.00% to 1.88%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 39 total; 14/16 runs with failures (16/16 runs observed) | - | info | 42 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict ZERO_HOT H2 (info) FAIL -> VACUOUS
changed verdict HIGH R2 (info) FAIL -> PASS
time per run (median s): AUTO2 439.9, ZERO_SLACK 377.2, ZERO_HOT 25.7, SHOCK 95.6, HIGH 75.8; total 265.9 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7260427.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 982280.0796266096,
     "budget_revenue_sum": 10241407170.877447,
     "cb_remittance_share": 9.59126088082729e-05,
     "bank_failures": 4
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 255234.183110753,
     "budget_revenue_sum": 17887276299.995983,
     "cb_remittance_share": 1.4269035644672762e-05,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1393798.09221192,
     "budget_revenue_sum": 17549136529.52787,
     "cb_remittance_share": 7.942260235235732e-05,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2448388.811974788,
     "budget_revenue_sum": 10498225187.55771,
     "cb_remittance_share": 0.00023321930785753865,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 94452971.98287442,
     "budget_revenue_sum": 11939289040.719439,
     "cb_remittance_share": 0.007911105230867488,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1934060.3686181651,
     "budget_revenue_sum": 10055504835.78646,
     "cb_remittance_share": 0.00019233846536824807,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2247407.3502719128,
     "budget_revenue_sum": 13384262778.443306,
     "cb_remittance_share": 0.00016791416811477933,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2302692.183483774,
     "budget_revenue_sum": 22617324086.731106,
     "cb_remittance_share": 0.00010181099119655332,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 337738.092202082,
     "budget_revenue_sum": 9982694211.14793,
     "cb_remittance_share": 3.383235878595993e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4725591.36041903,
     "budget_revenue_sum": 9339858588.864098,
     "cb_remittance_share": 0.0005059596262039071,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2700280.45705033,
     "budget_revenue_sum": 8681958909.80275,
     "cb_remittance_share": 0.0003110220268379132,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 879759.231942023,
     "budget_revenue_sum": 10599147320.95276,
     "cb_remittance_share": 8.300283082233271e-05,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2644482.2594372346,
     "budget_revenue_sum": 11193835677.96148,
     "cb_remittance_share": 0.00023624451309783956,
     "bank_failures": 6
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1778038.91782104,
     "budget_revenue_sum": 5300645142.031133,
     "cb_remittance_share": 0.0003354382099118826,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 21114106.30626739,
     "budget_revenue_sum": 14356926907.71647,
     "cb_remittance_share": 0.0014706563906039746,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2584851.163777995,
     "budget_revenue_sum": 8200273065.920695,
     "cb_remittance_share": 0.0003152152547846622,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5365240.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 982280.0796266096,
     "budget_revenue_sum": 6431798155.467448,
     "cb_remittance_share": 0.00015272246670110557,
     "bank_failures": 4
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 255234.183110753,
     "budget_revenue_sum": 5888922225.065985,
     "cb_remittance_share": 4.334140838613183e-05,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1404050.834467848,
     "budget_revenue_sum": 3741077853.7178693,
     "cb_remittance_share": 0.00037530649972240154,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2448388.811974788,
     "budget_revenue_sum": 4083605394.8177104,
     "cb_remittance_share": 0.0005995654759105544,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 94452971.98287442,
     "budget_revenue_sum": 5469567620.539439,
     "cb_remittance_share": 0.017268818768815027,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1934060.3686181651,
     "budget_revenue_sum": 4975780536.546461,
     "cb_remittance_share": 0.0003886948699631632,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2247407.3502719128,
     "budget_revenue_sum": 4955771495.493306,
     "cb_remittance_share": 0.00045349293289968404,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2302692.183483774,
     "budget_revenue_sum": 7930068967.331107,
     "cb_remittance_share": 0.00029037479913100343,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 337738.092202082,
     "budget_revenue_sum": 3443233987.607931,
     "cb_remittance_share": 9.808746469673237e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4725591.36041903,
     "budget_revenue_sum": 3293466600.484097,
     "cb_remittance_share": 0.0014348381002936023,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2700280.45705033,
     "budget_revenue_sum": 3298168471.41275,
     "cb_remittance_share": 0.0008187212025265895,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 879759.231942023,
     "budget_revenue_sum": 3507247376.9427605,
     "cb_remittance_share": 0.00025084037063530495,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2644482.2594372346,
     "budget_revenue_sum": 3938554344.5514803,
     "cb_remittance_share": 0.0006714347519656699,
     "bank_failures": 6
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1837153.26977677,
     "budget_revenue_sum": 1831463046.7511325,
     "cb_remittance_share": 0.0010031069275657685,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 21114106.30626739,
     "budget_revenue_sum": 3817465276.466471,
     "cb_remittance_share": 0.0055309229494317925,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2584851.163777995,
     "budget_revenue_sum": 2896875245.7806954,
     "cb_remittance_share": 0.0008922894306694207,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 14299.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2840.470035,
     "budget_revenue_sum": 139966.611471148,
     "cb_remittance_share": 0.020293911563226776,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 632.5348282,
     "budget_revenue_sum": 112854.110615371,
     "cb_remittance_share": 0.005604889576027967,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 208974.614552419,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 58.09389320388,
     "budget_revenue_sum": 76991.39346389,
     "cb_remittance_share": 0.0007545504840242543,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 102832.970939968,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 6463.2130093,
     "budget_revenue_sum": 146564.168509581,
     "cb_remittance_share": 0.0440981794870108,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 250293.50615866898,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 542.144316294,
     "budget_revenue_sum": 110697.02782227,
     "cb_remittance_share": 0.004897550792099329,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 152646.483188258,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 421952.970820961,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 159.8993897,
     "budget_revenue_sum": 207476.625488049,
     "cb_remittance_share": 0.0007706862848953096,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 492.09361081,
     "budget_revenue_sum": 267275.76416744,
     "cb_remittance_share": 0.0018411456509828499,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 589.93301003,
     "budget_revenue_sum": 166231.160066048,
     "cb_remittance_share": 0.003548871401701126,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 179628.459275591,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 159015.731214229,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 296.471996569,
     "budget_revenue_sum": 74923.71233553,
     "cb_remittance_share": 0.003956984876047157,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 172659.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 42731.5118430136,
     "budget_revenue_sum": 12128587.903637748,
     "cb_remittance_share": 0.0035232058490664905,
     "bank_failures": 4
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 29588.798256923,
     "budget_revenue_sum": 9142277.20379427,
     "cb_remittance_share": 0.0032364801019862883,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 60558.1142438,
     "budget_revenue_sum": 4131711.388309119,
     "cb_remittance_share": 0.014656908131374368,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 36740.8967117961,
     "budget_revenue_sum": 6458220.21741029,
     "cb_remittance_share": 0.005689012680730326,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 318991.4584161829,
     "budget_revenue_sum": 23176142.408439066,
     "cb_remittance_share": 0.013763785741152048,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 46083.0727524982,
     "budget_revenue_sum": 6015009.591571581,
     "cb_remittance_share": 0.00766134651174476,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 934257.8344658467,
     "budget_revenue_sum": 9147157.419370368,
     "cb_remittance_share": 0.10213641152468053,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1385879.659719564,
     "budget_revenue_sum": 19952283.20814017,
     "cb_remittance_share": 0.06945970269478484,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 159174.64395983,
     "budget_revenue_sum": 10158958.568010958,
     "cb_remittance_share": 0.015668401725846895,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1452904.57073281,
     "budget_revenue_sum": 48909051.03493686,
     "cb_remittance_share": 0.029706251501280753,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3752.3236988,
     "budget_revenue_sum": 5681261.691782549,
     "cb_remittance_share": 0.0006604736592625912,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 11848.434423175,
     "budget_revenue_sum": 8304062.77187024,
     "cb_remittance_share": 0.001426823802839161,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 12640.6734583546,
     "budget_revenue_sum": 5507034.633440048,
     "cb_remittance_share": 0.002295368433239437,
     "bank_failures": 6
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 70.53847184,
     "budget_revenue_sum": 1997726.755342591,
     "cb_remittance_share": 3.530936933760159e-05,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2505072.804251029,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1625.2392599429,
     "budget_revenue_sum": 3960306.38619553,
     "cb_remittance_share": 0.0004103822031568084,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 75213.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 42721.6826565636,
     "budget_revenue_sum": 2919399.929377748,
     "cb_remittance_share": 0.014633720521350242,
     "bank_failures": 4
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3780.675152123,
     "budget_revenue_sum": 1163412.698564271,
     "cb_remittance_share": 0.0032496423296639325,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 903541.517309119,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1883.315150214,
     "budget_revenue_sum": 1224233.51150029,
     "cb_remittance_share": 0.0015383626836893314,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 17182.7368362829,
     "budget_revenue_sum": 6146625.963639068,
     "cb_remittance_share": 0.0027954746128898947,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 26284.8100161652,
     "budget_revenue_sum": 1121965.891171581,
     "cb_remittance_share": 0.023427459090327632,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1481.2840115517,
     "budget_revenue_sum": 1654548.058822419,
     "cb_remittance_share": 0.0008952801362602696,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3128.1620518639997,
     "budget_revenue_sum": 3506928.57675897,
     "cb_remittance_share": 0.0008919947992653394,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1766477.327480958,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 128088.97223841,
     "budget_revenue_sum": 6435313.532316861,
     "cb_remittance_share": 0.019904076405162348,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3545.09387315,
     "budget_revenue_sum": 1387101.990882549,
     "cb_remittance_share": 0.002555755738548411,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1751326.86017024,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 942.5958951946,
     "budget_revenue_sum": 1051403.672500048,
     "cb_remittance_share": 0.0008965118915299936,
     "bank_failures": 6
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 70.53847184,
     "budget_revenue_sum": 534968.804942591,
     "cb_remittance_share": 0.00013185529920304358,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 915265.497251029,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1202.3447884949,
     "budget_revenue_sum": 633654.29564553,
     "cb_remittance_share": 0.0018974775311355247,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.79% [2.44% to 3.29%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "14 [9 to 36]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 5]; 98.68% [94.66% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.71% [1.43% to 5.98%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.32% [-3.00% to 4.10%]; 2.40% [-2.45% to 9.47%]; 1.36% [-3.05% to 8.18%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.37% [-4.75% to 3.93%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.69% [14.29% to 19.84%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.78% [0.29% to 5.51%]; 0.09% [-1.69% to 1.30%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.53% [-5.58% to 0.34%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.65% [0.05% to 4.46%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.41% [-6.44% to 0.80%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m586 [460 to 658])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,260,428 [5,060,357 to 8,500,675]",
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
   "value": "5,365,240 [3,108,702 to 7,935,378]",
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
   "value": "14,299 [7,152 to 19,603]",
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
   "value": "172,659 [101,005 to 696,197]",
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
   "value": "75,214 [34,125 to 266,334]",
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
