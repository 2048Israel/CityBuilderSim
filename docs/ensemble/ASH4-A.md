# Ensemble baseline: 0.9.225

The ensemble on the model of **0.9.225**: classes snapshot of commit 427263b27 (2026-11-29T19:24Z), label ASH4-A-2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.226.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.74% [2.26% to 3.40%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (12/16 in band) | 2.76% [2.36% to 3.18%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.92% [1.92% to 5.80%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 11 [0 to 21]; 0 [0 to 7] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [11 to 29] | < 12 in every seed* | FAIL | 23 [12 to 37] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 7]; 99.83% [90.96% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 22]; 99.88% [91.42% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.43% [4.49% to 6.52%]; 1.13% [0.00% to 5.32%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.81% [2.31% to 3.52%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.13% [0.93% to 6.35%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.90% [0.45% to 4.89%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.37% [1.66% to 7.92%]; 1.91% [1.32% to 2.56%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.13% [0.93% to 6.35%]; longest spell 93 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.87% [-0.23% to 10.44%]; 14.93% [6.08% to 34.07%]; 9.71% [4.41% to 15.93%]; 10.68% [3.32% to 18.14%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.27% [1.85% to 11.87%]; 10.57% [2.10% to 12.05%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 92.14% [39.69% to 331.60%]; 34.36% [-2.95% to 196.49%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.50% [0.54% to 10.62%]; 5.90% [-0.34% to 10.26%]; 13.32% [-11.17% to 81.73%]; 71.49% [-27.13% to 155.35%]; 79.08% [-37.92% to 175.29%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.28% [-1.20% to 6.29%]; 3.20% [-2.27% to 7.39%]; -0.24% [-4.86% to 7.20%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.36% [-0.99% to 5.19%]; 4.19% [0.33% to 7.05%]; 0.32% [-5.53% to 7.20%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.34% [-5.86% to 3.16%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (14/16 below) | -1.97% [-6.74% to 1.37%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.94% [1.94% to 10.44%]; 6.01% [1.59% to 8.27%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.53% [-8.88% to 5.70%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 87.54% [-33.40% to 278.05%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.52% [13.87% to 21.13%] | median ≥ 2.00%* | PASS | 18.27% [15.14% to 22.35%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.89% [1.24% to 4.97%]; -0.26% [-1.36% to 1.08%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.84% [0.68% to 5.64%]; -0.26% [-3.21% to 1.76%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.94% [10.10% to 29.61%]; 1.60% [0.22% to 8.24%]; -27.03% [-31.64% to -21.18%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.38% [-4.88% to -1.94%] | median ≤ -0.50%* | PASS | -2.88% [-5.33% to -1.72%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.46% [-0.37% to 5.09%] | median ≥ +0.50%* | FAIL | 0.31% [-1.45% to 4.14%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.86% [-7.19% to 0.02%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.69% [-5.70% to 0.20%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.19% [0.60% to 3.04%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -24.43% [-37.21% to -7.65%]; -22.81% [-54.43% to 11.20%]; -42.38% [-52.16% to -27.98%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m584 [509 to 1,173]) | ≥ baseline 16 - 2* | PASS | 16/16 (m598 [482 to 1,234]) | PASS |
| AUTO2 | T2 | info | final population | 7,359,811 [2,143,633 to 16,967,250] | ≥ 75.00% of baseline 6,772,330* | PASS | 6,772,330 [1,799,442 to 12,220,232] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 6.67%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.72%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 74 total; 16/16 runs with failures (16/16 runs observed) | - | info | 102 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,265,193 [1,094,244 to 7,349,016] | ≥ 75.00% of baseline 5,199,684* | PASS | 5,199,684 [780,478 to 9,290,432] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 105.09% [73.40% to 131.30%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 1.07%] (16/16 runs observed) | - | info | 0.09% [0.00% to 0.44%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 57 total; 16/16 runs with failures (16/16 runs observed) | - | info | 71 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 16,766 [8,178 to 20,817] | ≥ 75.00% of baseline 17,064* | PASS | 17,064 [11,176 to 24,058] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 108.60% [66.52% to 241.49%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.11% [0.00% to 3.12%] (16/16 runs observed) | - | info | 0.35% [0.00% to 7.05%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 11/16 runs with failures (16/16 runs observed) | - | info | 24 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 150,040 [13,766 to 372,896] | ≥ 75.00% of baseline 170,916* | PASS | 170,916 [6,293 to 1,175,339] | FAIL |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 101.09% [65.14% to 191.49%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 1.04% [0.06% to 6.79%] (16/16 runs observed) | - | info | 0.40% [0.00% to 9.14%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 52 total; 16/16 runs with failures (16/16 runs observed) | - | info | 64 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 70,386 [11,253 to 149,376] | ≥ 75.00% of baseline 71,440* | PASS | 71,440 [5,637 to 624,459] | FAIL |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 77.25% [56.31% to 118.97%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.38% [0.02% to 11.59%] (16/16 runs observed) | - | info | 0.10% [0.00% to 19.97%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 49 total; 16/16 runs with failures (16/16 runs observed) | - | info | 57 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict FAIL (hard criteria passed 9/10)
changed verdict AUTO2 A3 (info) FAIL -> PASS
changed verdict AUTO2 F1 (hard) PASS -> FAIL
changed verdict SHOCK T2 (info) FAIL -> PASS
changed verdict HIGH T2 (info) FAIL -> PASS
time per run (median s): AUTO2 430.0, ZERO_SLACK 401.1, ZERO_HOT 27.7, SHOCK 96.5, HIGH 70.2; total 266.5 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7359811.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 626596.6015664259,
     "budget_revenue_sum": 8316164000.466608,
     "cb_remittance_share": 7.534683076611625e-05,
     "bank_failures": 4
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 20053963.387665648,
     "budget_revenue_sum": 4040166116.4182568,
     "cb_remittance_share": 0.004963648228762475,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8708056.003909042,
     "budget_revenue_sum": 30320523266.761578,
     "cb_remittance_share": 0.00028720005678315976,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3254979.683139573,
     "budget_revenue_sum": 7928626226.038802,
     "cb_remittance_share": 0.0004105351406842373,
     "bank_failures": 12
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 64092284.914435655,
     "budget_revenue_sum": 960342554.7906684,
     "cb_remittance_share": 0.06673898245444954,
     "bank_failures": 8
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 906974.22545782,
     "budget_revenue_sum": 14228413138.764122,
     "cb_remittance_share": 6.374387759284586e-05,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1538419.6278159,
     "budget_revenue_sum": 7655894510.8727045,
     "cb_remittance_share": 0.00020094577134403772,
     "bank_failures": 6
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4997748.79407659,
     "budget_revenue_sum": 11681830656.708344,
     "cb_remittance_share": 0.00042782239710062995,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1271872.700326072,
     "budget_revenue_sum": 4719995231.699211,
     "cb_remittance_share": 0.0002694648273761485,
     "bank_failures": 8
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4700620.173403556,
     "budget_revenue_sum": 54754811944.25716,
     "cb_remittance_share": 8.584853105127999e-05,
     "bank_failures": 9
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 17373888.080592953,
     "budget_revenue_sum": 15958603484.356844,
     "cb_remittance_share": 0.0010886847397156912,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1603916.035742581,
     "budget_revenue_sum": 6438217345.913549,
     "cb_remittance_share": 0.0002491242450459699,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 60789379.0320061,
     "budget_revenue_sum": 10484528285.337675,
     "cb_remittance_share": 0.005798008015011832,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8699.3971750572,
     "budget_revenue_sum": 8024650688.04562,
     "cb_remittance_share": 1.0840842191444862e-06,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1630676.710785703,
     "budget_revenue_sum": 27751472273.323547,
     "cb_remittance_share": 5.8760007207012635e-05,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 816577.8565992292,
     "budget_revenue_sum": 5333103089.112789,
     "cb_remittance_share": 0.00015311495820626906,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5265193.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 626596.6015664259,
     "budget_revenue_sum": 4134007058.7266083,
     "cb_remittance_share": 0.00015157124616991714,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5658743.869975646,
     "budget_revenue_sum": 982039555.0272566,
     "cb_remittance_share": 0.005762236196095571,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8708056.003909042,
     "budget_revenue_sum": 9604436803.161577,
     "cb_remittance_share": 0.0009066701340616386,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3254979.683139573,
     "budget_revenue_sum": 3662772376.448802,
     "cb_remittance_share": 0.0008886655649334672,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2961559.8184586526,
     "budget_revenue_sum": 393048519.5588684,
     "cb_remittance_share": 0.007534845371717749,
     "bank_failures": 9
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 906974.22545782,
     "budget_revenue_sum": 5064181710.144121,
     "cb_remittance_share": 0.00017909590875087467,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1538419.6278159,
     "budget_revenue_sum": 2647411807.1127043,
     "cb_remittance_share": 0.0005811032585420539,
     "bank_failures": 6
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4997748.79407659,
     "budget_revenue_sum": 3036248199.2483435,
     "cb_remittance_share": 0.0016460277507332362,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1271872.700326072,
     "budget_revenue_sum": 1753266974.5992107,
     "cb_remittance_share": 0.0007254301362841884,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4700620.173403556,
     "budget_revenue_sum": 10514113654.757154,
     "cb_remittance_share": 0.0004470771695792675,
     "bank_failures": 9
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 17373888.080592953,
     "budget_revenue_sum": 6039093557.736843,
     "cb_remittance_share": 0.002876903282668109,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1383767.1075820078,
     "budget_revenue_sum": 2160469203.6335487,
     "cb_remittance_share": 0.000640493789615118,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 52114913.36587803,
     "budget_revenue_sum": 4853978910.127675,
     "cb_remittance_share": 0.010736534775036187,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8699.3971750572,
     "budget_revenue_sum": 3306013552.0656195,
     "cb_remittance_share": 2.6313858180108665e-06,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1630676.710785703,
     "budget_revenue_sum": 8623948561.753548,
     "cb_remittance_share": 0.00018908701728783618,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 816577.8565992292,
     "budget_revenue_sum": 1915653580.332789,
     "cb_remittance_share": 0.0004262659308461045,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 16766.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 182.495167467,
     "budget_revenue_sum": 128159.247977308,
     "cb_remittance_share": 0.0014239718970519611,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 920.179386583,
     "budget_revenue_sum": 74687.754065181,
     "cb_remittance_share": 0.012320351550268163,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 182.866959563,
     "budget_revenue_sum": 397009.185085059,
     "cb_remittance_share": 0.0004606114075769326,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 164249.88030088,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 873.1004593912,
     "budget_revenue_sum": 170693.466308828,
     "cb_remittance_share": 0.00511501979701753,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2310.0239868,
     "budget_revenue_sum": 180791.511970651,
     "cb_remittance_share": 0.012777281198771103,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 322465.267589499,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 678.0940707945,
     "budget_revenue_sum": 193978.04708177,
     "cb_remittance_share": 0.003495725835968719,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 119.471806239,
     "budget_revenue_sum": 170695.991647108,
     "cb_remittance_share": 0.0006999098519313364,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 8588.6385469119,
     "budget_revenue_sum": 274843.046618701,
     "cb_remittance_share": 0.031249248080222333,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 174820.410761249,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 16.568627955,
     "budget_revenue_sum": 408295.52271174,
     "cb_remittance_share": 4.057998932968361e-05,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 54.792234675,
     "budget_revenue_sum": 99119.838742538,
     "cb_remittance_share": 0.0005527877705423013,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 514.159279456,
     "budget_revenue_sum": 188489.035025541,
     "cb_remittance_share": 0.0027277941095423903,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 497498.304343099,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 648.78980954981,
     "budget_revenue_sum": 212388.07801095,
     "cb_remittance_share": 0.0030547374204137794,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 150039.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 37600.5137630259,
     "budget_revenue_sum": 3954138.766133108,
     "cb_remittance_share": 0.009509153822589987,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 14289.24969973,
     "budget_revenue_sum": 409548.272218581,
     "cb_remittance_share": 0.0348902697655715,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 82045.2146785159,
     "budget_revenue_sum": 31829778.62997646,
     "cb_remittance_share": 0.0025776244199589827,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 177553.65971727303,
     "budget_revenue_sum": 6852447.74582188,
     "cb_remittance_share": 0.025910983389188517,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 10077.5494951927,
     "budget_revenue_sum": 891140.181418428,
     "cb_remittance_share": 0.01130860183989489,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 110491.61077212,
     "budget_revenue_sum": 13342747.718511552,
     "cb_remittance_share": 0.008281023751863749,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 49922.08257001,
     "budget_revenue_sum": 5216272.287974099,
     "cb_remittance_share": 0.009570451811939211,
     "bank_failures": 6
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 444686.75624429,
     "budget_revenue_sum": 6547262.63450447,
     "cb_remittance_share": 0.0679194926289903,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 537747.863208932,
     "budget_revenue_sum": 12455849.939021807,
     "cb_remittance_share": 0.043172313879944094,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 77749.1358492403,
     "budget_revenue_sum": 6149233.062565141,
     "cb_remittance_share": 0.012643712648095239,
     "bank_failures": 7
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 6068.6195834227,
     "budget_revenue_sum": 4422102.088543209,
     "cb_remittance_share": 0.0013723381916363468,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7204.2884019338,
     "budget_revenue_sum": 4960468.72606894,
     "cb_remittance_share": 0.001452340252458972,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 24852.734954003,
     "budget_revenue_sum": 8985477.237027138,
     "cb_remittance_share": 0.002765878127384314,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 107973.064400274,
     "budget_revenue_sum": 6043227.459169621,
     "cb_remittance_share": 0.017866788091261125,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1635903.990754573,
     "budget_revenue_sum": 31660591.32191799,
     "cb_remittance_share": 0.05167003907542528,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1187.90454728921,
     "budget_revenue_sum": 2099704.73948785,
     "cb_remittance_share": 0.0005657483764021783,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 70385.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 37600.5137630259,
     "budget_revenue_sum": 1667405.648453108,
     "cb_remittance_share": 0.022550309696928752,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 30303.931825544,
     "budget_revenue_sum": 276730.805922581,
     "cb_remittance_share": 0.10950689687226912,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1306.3224526159,
     "budget_revenue_sum": 4940363.573076459,
     "cb_remittance_share": 0.00026441828284359,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1238.68151017304,
     "budget_revenue_sum": 1405508.04779188,
     "cb_remittance_share": 0.000881305170837739,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 10077.5494951927,
     "budget_revenue_sum": 441377.901142428,
     "cb_remittance_share": 0.022832020971391545,
     "bank_failures": 6
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 15115.94075272,
     "budget_revenue_sum": 4346510.484611551,
     "cb_remittance_share": 0.0034777186909445393,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 295.3814899,
     "budget_revenue_sum": 1367772.999734099,
     "cb_remittance_share": 0.0002159579769138764,
     "bank_failures": 6
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2565.03006699,
     "budget_revenue_sum": 1257578.83555247,
     "cb_remittance_share": 0.002039657470748663,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 31303.208175462,
     "budget_revenue_sum": 2446093.595437808,
     "cb_remittance_share": 0.01279722420836447,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 97195.378655892,
     "budget_revenue_sum": 838436.264677141,
     "cb_remittance_share": 0.11592458812992697,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5536.1289867527,
     "budget_revenue_sum": 604070.535133209,
     "cb_remittance_share": 0.009164706213541568,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7204.2884019338,
     "budget_revenue_sum": 1724896.22131894,
     "cb_remittance_share": 0.004176650347361217,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 12385.316270003,
     "budget_revenue_sum": 2414528.209487138,
     "cb_remittance_share": 0.005129497440261311,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3603.301656674,
     "budget_revenue_sum": 1597525.204579621,
     "cb_remittance_share": 0.002255552304492239,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7079.843573673,
     "budget_revenue_sum": 3703041.489677989,
     "cb_remittance_share": 0.0019118996083105331,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 570.02561182921,
     "budget_revenue_sum": 589232.17540785,
     "cb_remittance_share": 0.000967404082159387,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.74% [2.26% to 3.40%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [11 to 29]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 7]; 99.83% [90.96% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.13% [0.93% to 6.35%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.28% [-1.20% to 6.29%]; 3.20% [-2.27% to 7.39%]; -0.24% [-4.86% to 7.20%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.34% [-5.86% to 3.16%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.52% [13.87% to 21.13%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.89% [1.24% to 4.97%]; -0.26% [-1.36% to 1.08%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.38% [-4.88% to -1.94%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.46% [-0.37% to 5.09%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.86% [-7.19% to 0.02%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m584 [509 to 1,173])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,359,811 [2,143,633 to 16,967,250]",
   "verdict": "PASS"
  },
  "AUTO2/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "AUTO2/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/T2": {
   "class": "info",
   "value": "5,265,193 [1,094,244 to 7,349,016]",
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
   "value": "16,766 [8,178 to 20,817]",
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
   "value": "150,040 [13,766 to 372,896]",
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
   "value": "70,386 [11,253 to 149,376]",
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
