# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 8de7f11a7 (2026-12-12T21:17Z), label WD1, 80 of 80 runs.
Data files named for this snapshot — `JAVA_OPTS=; JDK_JAVA_OPTIONS=-Dcbs.earth="/home/jerus/cbs/main/data/earth-2.bin" -Dcbs.world="/home/jerus/cbs/main/data/world-2.bin"`.
Run on gatebox, NOTE: Picked up JDK_JAVA_OPTIONS: -Dcbs.earth="/home/jerus/cbs/main/data/earth-2.bin" -Dcbs.world="/home/jerus/cbs/main/data/world-2.bin".
Scored against `docs/ensemble/0.9.320.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.60% [2.18% to 3.10%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (15/16 in band) | 2.65% [2.33% to 2.97%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.90% [1.35% to 4.02%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 4 [0 to 13]; 0 [0 to 4] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 20 [14 to 32] | < 12 in every seed* | FAIL | 25 [15 to 44] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 15]; 99.24% [94.08% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 1 [0 to 21]; 98.92% [88.09% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.32% [4.90% to 5.81%]; 1.76% [0.00% to 3.66%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.68% [2.26% to 3.18%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.95% [1.80% to 5.29%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 3.31% [1.10% to 4.79%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.68% [2.16% to 5.85%]; 1.78% [0.72% to 2.24%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.95% [1.80% to 5.29%]; longest spell 81 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.97% [0.81% to 7.66%]; 16.58% [9.59% to 26.37%]; 9.76% [5.83% to 15.65%]; 11.53% [9.23% to 16.23%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 11.05% [6.52% to 13.01%]; 11.18% [8.12% to 13.42%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 103.67% [54.69% to 203.95%]; 76.75% [6.45% to 193.11%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.41% [-0.12% to 8.33%]; 0.50% [-2.10% to 4.39%]; 7.02% [-2.18% to 53.13%]; 15.24% [-6.75% to 135.08%]; 4.73% [-9.42% to 120.44%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.69% [-0.22% to 4.43%]; 0.88% [-1.45% to 5.03%]; -1.90% [-6.41% to 2.84%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.10% [-0.12% to 7.14%]; 0.44% [-2.58% to 5.47%]; -0.35% [-6.49% to 4.42%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.99% [-8.38% to 2.73%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.63% [-5.53% to 3.20%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.39% [1.45% to 7.06%]; 6.32% [2.66% to 11.85%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.53% [-8.13% to 7.61%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 39.18% [-0.72% to 121.10%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 19.74% [16.61% to 21.16%] | median ≥ 2.00%* | PASS | 18.37% [15.79% to 22.45%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.89% [-0.81% to 4.25%]; 0.04% [-2.77% to 2.32%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.51% [0.32% to 3.77%]; -0.16% [-2.09% to 1.99%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 22.71% [1.70% to 36.85%]; 1.78% [0.48% to 4.03%]; -27.16% [-29.69% to -10.80%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.47% [-4.61% to -0.34%] | median ≤ -0.50%* | PASS | -3.29% [-5.03% to -1.65%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.22% [-0.87% to 6.43%] | median ≥ +0.50%* | FAIL | 0.99% [-0.17% to 6.66%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.23% [-5.42% to -0.27%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.86% [-4.52% to -1.61%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.66% [0.36% to 1.39%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -18.17% [-37.41% to -2.71%]; -23.56% [-32.67% to 45.91%]; -43.82% [-51.51% to -19.36%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m750 [662 to 909]) | ≥ baseline 16 - 2* | PASS | 16/16 (m758 [676 to 1,050]) | PASS |
| AUTO2 | T2 | info | final population | 6,214,568 [4,014,841 to 9,873,227] | ≥ 75.00% of baseline 6,420,677* | PASS | 6,420,677 [4,879,511 to 10,280,815] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.26%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.11%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 41 total; 15/16 runs with failures (16/16 runs observed) | - | info | 39 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,780,540 [2,553,159 to 5,388,189] | ≥ 75.00% of baseline 3,764,492* | PASS | 3,764,492 [1,908,481 to 5,218,512] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 105.45% [87.62% to 123.04%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 0.76%] (16/16 runs observed) | - | info | 0.07% [0.00% to 0.40%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 41 total; 15/16 runs with failures (16/16 runs observed) | - | info | 37 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 4,534 [3,333 to 8,407] | ≥ 75.00% of baseline 4,784* | PASS | 4,784 [3,594 to 7,829] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 108.14% [55.58% to 221.53%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.30% [0.00% to 1.54%] (16/16 runs observed) | - | info | 0.00% [0.00% to 1.66%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 20 total; 13/16 runs with failures (16/16 runs observed) | - | info | 19 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 54,362 [34,400 to 116,198] | ≥ 75.00% of baseline 59,608* | PASS | 59,608 [17,176 to 130,850] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 103.40% [61.49% to 143.47%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.41%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.69%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 29 total; 15/16 runs with failures (16/16 runs observed) | - | info | 32 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 25,776 [13,261 to 33,205] | ≥ 75.00% of baseline 27,553* | PASS | 27,553 [6,445 to 39,372] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 71.43% [49.53% to 93.30%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.11% [0.00% to 1.31%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.68%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 27 total; 15/16 runs with failures (16/16 runs observed) | - | info | 31 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict HIGH R2 (info) PASS -> FAIL
time per run (median s): AUTO2 531.0, ZERO_SLACK 430.8, ZERO_HOT 56.6, SHOCK 117.5, HIGH 91.8; total 331.6 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6214568.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 630569.493576798,
     "budget_revenue_sum": 6195381564.89745,
     "cb_remittance_share": 0.00010178057428287479,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 10698752.975233559,
     "budget_revenue_sum": 5430873679.244828,
     "cb_remittance_share": 0.001969987447161768,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4698845.47302664,
     "budget_revenue_sum": 5190650194.588988,
     "cb_remittance_share": 0.0009052518079382363,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5975506.8620164115,
     "budget_revenue_sum": 4965316918.742588,
     "cb_remittance_share": 0.001203449237945046,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12256.24808032,
     "budget_revenue_sum": 3330258760.81061,
     "cb_remittance_share": 3.6802690002793467e-06,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3280873.436773711,
     "budget_revenue_sum": 7899237313.984676,
     "cb_remittance_share": 0.0004153405330620094,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 92464.7962927,
     "budget_revenue_sum": 2758078647.6962767,
     "cb_remittance_share": 3.352507600533165e-05,
     "bank_failures": 7
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4424363.28315097,
     "budget_revenue_sum": 13980769746.11503,
     "cb_remittance_share": 0.00031646063582303183,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1148171.388720395,
     "budget_revenue_sum": 7760991107.294584,
     "cb_remittance_share": 0.00014794133543604045,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 879200.7054433,
     "budget_revenue_sum": 4454058234.263827,
     "cb_remittance_share": 0.00019739317700874547,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6880769.521732738,
     "budget_revenue_sum": 9201045998.255253,
     "cb_remittance_share": 0.0007478247063472461,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4467355.4529755255,
     "budget_revenue_sum": 2738015845.7190027,
     "cb_remittance_share": 0.0016316032136776764,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 122309.644140379,
     "budget_revenue_sum": 5119225163.4419155,
     "cb_remittance_share": 2.3892218106332326e-05,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1682760.48364101,
     "budget_revenue_sum": 5560247964.960447,
     "cb_remittance_share": 0.00030264126604522397,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8127542.4420219,
     "budget_revenue_sum": 3121351917.852815,
     "cb_remittance_share": 0.0026038532840644427,
     "bank_failures": 9
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 88336.1438338596,
     "budget_revenue_sum": 5484343447.861901,
     "cb_remittance_share": 1.610696789390495e-05,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3780539.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 685893.347955798,
     "budget_revenue_sum": 2447843109.4174504,
     "cb_remittance_share": 0.000280203149179373,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 10804918.753983459,
     "budget_revenue_sum": 1422088290.8038285,
     "cb_remittance_share": 0.007597923999413589,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4279487.63490164,
     "budget_revenue_sum": 2059045140.3089883,
     "cb_remittance_share": 0.002078384563370691,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5975506.8620164115,
     "budget_revenue_sum": 1937681848.2925882,
     "cb_remittance_share": 0.0030838431331138296,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12256.24808032,
     "budget_revenue_sum": 1544118703.1706097,
     "cb_remittance_share": 7.937374280328114e-06,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3280873.436773711,
     "budget_revenue_sum": 3075887222.2946763,
     "cb_remittance_share": 0.001066642955240118,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 94759.97522179999,
     "budget_revenue_sum": 1061602447.5762765,
     "cb_remittance_share": 8.926126295031121e-05,
     "bank_failures": 7
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4424363.28315097,
     "budget_revenue_sum": 3295694987.63503,
     "cb_remittance_share": 0.0013424674612640248,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1148171.388720395,
     "budget_revenue_sum": 3251179171.774585,
     "cb_remittance_share": 0.00035315537165356867,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 879200.7054433,
     "budget_revenue_sum": 1469935576.091827,
     "cb_remittance_share": 0.0005981219311535162,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 156265.402829738,
     "budget_revenue_sum": 3748924966.0252533,
     "cb_remittance_share": 4.168272351297985e-05,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2410640.691112836,
     "budget_revenue_sum": 844932999.1150028,
     "cb_remittance_share": 0.002853055441837142,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 122309.644140379,
     "budget_revenue_sum": 1748641686.711915,
     "cb_remittance_share": 6.994551546484391e-05,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1682760.48364101,
     "budget_revenue_sum": 2364323410.3004475,
     "cb_remittance_share": 0.0007117302465093693,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3905509.8719823,
     "budget_revenue_sum": 1294712699.2928152,
     "cb_remittance_share": 0.003016506962599137,
     "bank_failures": 9
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 88336.1438338596,
     "budget_revenue_sum": 2391788819.6019015,
     "cb_remittance_share": 3.693308669640935e-05,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 4534.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 482.07804641297,
     "budget_revenue_sum": 72142.853104728,
     "cb_remittance_share": 0.0066822703243126415,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 674.53727938461,
     "budget_revenue_sum": 94649.942698231,
     "cb_remittance_share": 0.007126652802476732,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 188.25553776511,
     "budget_revenue_sum": 47661.450154408,
     "cb_remittance_share": 0.0039498491370955294,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 178.943004877,
     "budget_revenue_sum": 43855.528220549,
     "cb_remittance_share": 0.004080283880679705,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66829.937186228,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 740.7022556528,
     "budget_revenue_sum": 48083.164774431,
     "cb_remittance_share": 0.01540460697892083,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 34707.957918598,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 36347.854524739,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 308.602244036,
     "budget_revenue_sum": 57044.112571638,
     "cb_remittance_share": 0.005409887718885038,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 40133.927004651,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 198.97227942,
     "budget_revenue_sum": 101011.190773978,
     "cb_remittance_share": 0.00196980431470429,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 169.8020946944,
     "budget_revenue_sum": 83688.184448699,
     "cb_remittance_share": 0.0020289852840395767,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 338.97637026669,
     "budget_revenue_sum": 61101.417509828,
     "cb_remittance_share": 0.005547766059799948,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 58496.260853651,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 76546.175082638,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 285.163559216,
     "budget_revenue_sum": 49194.911128169,
     "cb_remittance_share": 0.005796606857832403,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 54362.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 520.593700888,
     "budget_revenue_sum": 872268.865211628,
     "cb_remittance_share": 0.000596827104176984,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3465.8370077588,
     "budget_revenue_sum": 836264.995814431,
     "cb_remittance_share": 0.004144424345279994,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1544.7983726399,
     "budget_revenue_sum": 727887.357678408,
     "cb_remittance_share": 0.0021223041674566573,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 214.303898412,
     "budget_revenue_sum": 564135.688739349,
     "cb_remittance_share": 0.0003798800584499381,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 615138.711185728,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 87.623099711,
     "budget_revenue_sum": 1165361.405544231,
     "cb_remittance_share": 7.518963584526765e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 436349.953065598,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1634303.753309639,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 648.237966095,
     "budget_revenue_sum": 992696.624352738,
     "cb_remittance_share": 0.0006530071224103,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1759411.4568569511,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 807.643123308,
     "budget_revenue_sum": 982456.670189378,
     "cb_remittance_share": 0.000822064878598991,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 947.67335252,
     "budget_revenue_sum": 422948.746489699,
     "cb_remittance_share": 0.0022406340257189548,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 391.744731649,
     "budget_revenue_sum": 789380.164365128,
     "cb_remittance_share": 0.0004962687806629486,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 159.976155938,
     "budget_revenue_sum": 1374281.491043251,
     "cb_remittance_share": 0.0001164071239994349,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 555614.457467138,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2698.52158155001,
     "budget_revenue_sum": 1881089.941604469,
     "cb_remittance_share": 0.0014345521295214176,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 25776.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 520.593700888,
     "budget_revenue_sum": 354533.711473628,
     "cb_remittance_share": 0.0014683898428844455,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3465.8370077588,
     "budget_revenue_sum": 265009.107769431,
     "cb_remittance_share": 0.013078180734732419,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1544.7983726399,
     "budget_revenue_sum": 364771.169233408,
     "cb_remittance_share": 0.00423497935948831,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 214.303898412,
     "budget_revenue_sum": 269422.260464349,
     "cb_remittance_share": 0.0007954201632880944,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 253504.476871728,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 87.623099711,
     "budget_revenue_sum": 298211.128143231,
     "cb_remittance_share": 0.00029382907424204026,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 164871.054376598,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 240374.049370639,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 648.237966095,
     "budget_revenue_sum": 235730.851576738,
     "cb_remittance_share": 0.002749907200347841,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 341997.236276951,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3190.310419673,
     "budget_revenue_sum": 271841.285559378,
     "cb_remittance_share": 0.011735930445988654,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 947.67335252,
     "budget_revenue_sum": 186591.503392699,
     "cb_remittance_share": 0.005078866589790716,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 388.702983379,
     "budget_revenue_sum": 220749.199319128,
     "cb_remittance_share": 0.0017608353034933011,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 159.976155938,
     "budget_revenue_sum": 289192.257289251,
     "cb_remittance_share": 0.0005531827077167953,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 238593.237029138,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2690.06073523861,
     "budget_revenue_sum": 323917.385865469,
     "cb_remittance_share": 0.008304774157308924,
     "bank_failures": 2
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.60% [2.18% to 3.10%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "20 [14 to 32]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 15]; 99.24% [94.08% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.95% [1.80% to 5.29%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.69% [-0.22% to 4.43%]; 0.88% [-1.45% to 5.03%]; -1.90% [-6.41% to 2.84%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.99% [-8.38% to 2.73%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "19.74% [16.61% to 21.16%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.89% [-0.81% to 4.25%]; 0.04% [-2.77% to 2.32%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.47% [-4.61% to -0.34%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.22% [-0.87% to 6.43%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.23% [-5.42% to -0.27%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m750 [662 to 909])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,214,568 [4,014,841 to 9,873,227]",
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
   "value": "3,780,540 [2,553,159 to 5,388,189]",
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
   "value": "4,534 [3,333 to 8,407]",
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
   "value": "54,362 [34,400 to 116,198]",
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
   "value": "25,776 [13,261 to 33,205]",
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
