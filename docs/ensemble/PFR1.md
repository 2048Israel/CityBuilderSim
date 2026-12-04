# Ensemble baseline: 0.9.271

The ensemble on the model of **0.9.271**: classes snapshot of commit 067837c1a (2026-12-04T01:25Z), label PFR1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.267.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.86% [2.02% to 3.43%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (11/16 in band) | 2.85% [2.29% to 3.32%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.30% [1.63% to 6.17%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 3 [0 to 32]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [12 to 44] | < 12 in every seed* | FAIL | 21 [13 to 28] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 7]; 99.93% [93.04% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 4]; 99.64% [93.70% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.73% [4.56% to 6.73%]; 1.23% [0.00% to 7.18%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.95% [2.10% to 3.54%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.97% [1.24% to 6.09%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.96% [1.29% to 4.37%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.80% [1.12% to 7.28%]; 1.96% [0.88% to 2.59%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.97% [1.24% to 6.09%]; longest spell 102 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.79% [-0.69% to 9.89%]; 17.92% [7.32% to 28.60%]; 9.76% [5.59% to 13.86%]; 11.15% [5.08% to 16.53%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.18% [1.40% to 12.06%]; 9.88% [0.07% to 12.04%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 107.59% [25.59% to 284.27%]; 54.31% [12.96% to 153.53%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.11% [0.63% to 10.05%]; 5.11% [-1.19% to 9.90%]; 18.67% [-1.31% to 95.99%]; 56.17% [-14.21% to 349.32%]; 49.73% [-21.84% to 418.24%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.76% [-0.13% to 7.16%]; 2.93% [-3.06% to 8.75%]; 0.49% [-5.48% to 6.59%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.35% [-0.30% to 4.65%]; 1.45% [-1.20% to 10.64%]; 1.13% [-2.83% to 4.45%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.52% [-6.57% to 3.50%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (14/16 below) | -0.48% [-6.86% to 4.87%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.23% [0.91% to 7.85%]; 5.52% [0.68% to 7.63%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.28% [-5.84% to 4.13%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 75.64% [3.12% to 462.49%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.04% [17.23% to 22.88%] | median ≥ 2.00%* | PASS | 18.70% [14.31% to 20.68%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.97% [-1.04% to 4.33%]; -0.27% [-2.16% to 2.93%] | ≤ 3.00%; ≤ 1.00%* | PASS | 3.04% [1.08% to 4.85%]; -0.03% [-1.23% to 1.17%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.53% [16.05% to 55.83%]; 2.67% [0.27% to 32.57%]; -24.59% [-30.46% to -9.21%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.07% [-4.71% to 0.28%] | median ≤ -0.50%* | PASS | -2.90% [-5.41% to -0.32%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.36% [-1.27% to 4.80%] | median ≥ +0.50%* | FAIL | 0.52% [-2.94% to 5.71%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.47% [-4.89% to 3.95%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (2 above +1 pt) | -2.76% [-7.09% to 0.73%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.10% [0.68% to 2.91%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -18.82% [-39.96% to -3.71%]; -17.52% [-29.55% to 53.53%]; -42.18% [-55.77% to -21.95%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m656 [601 to 1,883]) | ≥ baseline 16 - 2* | PASS | 16/16 (m642 [508 to 747]) | PASS |
| AUTO2 | T2 | info | final population | 6,210,022 [364,024 to 7,069,149] | ≥ 75.00% of baseline 6,639,468* | PASS | 6,639,468 [1,653,844 to 8,682,322] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 1.07%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.38%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 49 total; 13/16 runs with failures (16/16 runs observed) | - | info | 36 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,880,494 [75,175 to 5,185,222] | ≥ 75.00% of baseline 4,330,546* | PASS | 4,330,546 [1,565,524 to 6,412,635] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 106.02% [77.95% to 120.78%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 2.90%] (16/16 runs observed) | - | info | 0.10% [0.00% to 0.82%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 36 total; 12/16 runs with failures (16/16 runs observed) | - | info | 31 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 9,728 [4,714 to 20,178] | ≥ 75.00% of baseline 12,122* | PASS | 12,122 [4,870 to 20,393] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 136.40% [76.40% to 309.75%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.32% [0.00% to 3.13%] (16/16 runs observed) | - | info | 0.38% [0.00% to 9.29%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 16/16 runs with failures (16/16 runs observed) | - | info | 19 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 104,122 [6,192 to 224,809] | ≥ 75.00% of baseline 108,063* | PASS | 108,063 [56,009 to 421,742] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 99.29% [78.26% to 144.03%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.19% [0.00% to 7.13%] (16/16 runs observed) | - | info | 0.10% [0.00% to 6.86%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 35 total; 12/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 47,212 [5,767 to 96,586] | ≥ 75.00% of baseline 51,046* | PASS | 51,046 [30,174 to 216,870] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 80.08% [58.15% to 112.52%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.28% [0.00% to 14.80%] (16/16 runs observed) | - | info | 0.23% [0.00% to 2.66%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 12/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict ZERO_HOT H2 (info) VACUOUS -> PASS
changed verdict SHOCK K2 (info) FAIL -> PASS
changed verdict HIGH R2 (info) PASS -> FAIL
time per run (median s): AUTO2 362.4, ZERO_SLACK 310.8, ZERO_HOT 45.2, SHOCK 95.1, HIGH 78.6; total 234.1 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6210022.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 674151.7242895426,
     "budget_revenue_sum": 13809493946.567766,
     "cb_remittance_share": 4.8817989051445104e-05,
     "bank_failures": 5
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 980485.8860251704,
     "budget_revenue_sum": 7888269823.895954,
     "cb_remittance_share": 0.00012429669723707754,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1418117.865999802,
     "budget_revenue_sum": 15585210582.722328,
     "cb_remittance_share": 9.099125472015881e-05,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 996628.506741333,
     "budget_revenue_sum": 7673872716.040898,
     "cb_remittance_share": 0.00012987295249998793,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 190299.3846359981,
     "budget_revenue_sum": 9971417810.260706,
     "cb_remittance_share": 1.908448610388964e-05,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11494326.071072439,
     "budget_revenue_sum": 15706102934.272392,
     "cb_remittance_share": 0.0007318381981306511,
     "bank_failures": 10
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 74852.12387697,
     "budget_revenue_sum": 19569727342.92206,
     "cb_remittance_share": 3.824893549374993e-06,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1480948.3434472,
     "budget_revenue_sum": 4875830669.0490265,
     "cb_remittance_share": 0.00030373252148562446,
     "bank_failures": 6
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1998380.1699372465,
     "budget_revenue_sum": 16507585762.570827,
     "cb_remittance_share": 0.00012105829396739275,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1710673.1551607046,
     "budget_revenue_sum": 5059167355.003973,
     "cb_remittance_share": 0.0003381333399593304,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2722470.33762289,
     "budget_revenue_sum": 16779674625.18943,
     "cb_remittance_share": 0.00016224810065958923,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4348152.62176505,
     "budget_revenue_sum": 2119168586.344028,
     "cb_remittance_share": 0.0020518200627286792,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2762966.43981221,
     "budget_revenue_sum": 10060397395.559519,
     "cb_remittance_share": 0.00027463790257746025,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5164454.582026,
     "budget_revenue_sum": 8088732350.307533,
     "cb_remittance_share": 0.0006384751476947618,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2985731.5810175957,
     "budget_revenue_sum": 278177713.2050543,
     "cb_remittance_share": 0.01073318040693185,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 86000.7358066228,
     "budget_revenue_sum": 6262987110.139153,
     "cb_remittance_share": 1.3731584353318591e-05,
     "bank_failures": 8
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3880494.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 674151.7242895426,
     "budget_revenue_sum": 5596719272.637766,
     "cb_remittance_share": 0.00012045480422529948,
     "bank_failures": 5
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 980485.8860251704,
     "budget_revenue_sum": 2616425388.6759543,
     "cb_remittance_share": 0.00037474253623618394,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1418117.865999802,
     "budget_revenue_sum": 5331588940.672329,
     "cb_remittance_share": 0.00026598409625723567,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 996628.506741333,
     "budget_revenue_sum": 3309082114.490898,
     "cb_remittance_share": 0.0003011797447929648,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 98137.9024285381,
     "budget_revenue_sum": 3536360331.6307063,
     "cb_remittance_share": 2.775110374097093e-05,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 11494326.071072439,
     "budget_revenue_sum": 6035668148.712392,
     "cb_remittance_share": 0.001904399941790133,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 74852.12387697,
     "budget_revenue_sum": 6082528553.022058,
     "cb_remittance_share": 1.2306086724373912e-05,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1504927.37933976,
     "budget_revenue_sum": 1564690726.4290261,
     "cb_remittance_share": 0.0009618050097186557,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1998380.1699372465,
     "budget_revenue_sum": 4657625742.860827,
     "cb_remittance_share": 0.00042905554895653606,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1710673.1551607046,
     "budget_revenue_sum": 1297370137.3939734,
     "cb_remittance_share": 0.001318569855937129,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6902215.39700489,
     "budget_revenue_sum": 6976508299.139431,
     "cb_remittance_share": 0.0009893509906461796,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4288349.000680373,
     "budget_revenue_sum": 885657043.219028,
     "cb_remittance_share": 0.0048419972872274,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2762966.43981221,
     "budget_revenue_sum": 4447567043.3395195,
     "cb_remittance_share": 0.0006212309815430229,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5164454.582026,
     "budget_revenue_sum": 2920689495.7075334,
     "cb_remittance_share": 0.0017682312993613576,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 646820.8218968858,
     "budget_revenue_sum": 22318685.277654283,
     "cb_remittance_share": 0.02898113458970139,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 86006.7730086228,
     "budget_revenue_sum": 2176814698.2291527,
     "cb_remittance_share": 3.951037866410478e-05,
     "bank_failures": 8
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 9727.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 482.1946938975,
     "budget_revenue_sum": 231740.478457249,
     "cb_remittance_share": 0.002080752991913988,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 311.1734966824,
     "budget_revenue_sum": 114529.915816622,
     "cb_remittance_share": 0.0027169625897624093,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5084.35283706,
     "budget_revenue_sum": 162434.215860903,
     "cb_remittance_share": 0.03130099659183798,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 165.18452164869998,
     "budget_revenue_sum": 109841.938856444,
     "cb_remittance_share": 0.0015038383641842394,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 174.427336523,
     "budget_revenue_sum": 249415.187934049,
     "cb_remittance_share": 0.0006993452883435572,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1825.836297599,
     "budget_revenue_sum": 132318.487077402,
     "cb_remittance_share": 0.013798799683455761,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1080.8247383205,
     "budget_revenue_sum": 259272.009145983,
     "cb_remittance_share": 0.004168690410818478,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 138717.795604744,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 289.6756603509,
     "budget_revenue_sum": 71466.993584599,
     "cb_remittance_share": 0.004053278944887988,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3048.5143777662,
     "budget_revenue_sum": 126393.701486592,
     "cb_remittance_share": 0.024119195354758958,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 255.026029847162,
     "budget_revenue_sum": 151176.725009383,
     "cb_remittance_share": 0.0016869397708630972,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 733.9900414531,
     "budget_revenue_sum": 343458.126206344,
     "cb_remittance_share": 0.002137058306234778,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 824.1456603337,
     "budget_revenue_sum": 200891.613395349,
     "cb_remittance_share": 0.004102439352268054,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 87178.958807622,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1931.6697679485,
     "budget_revenue_sum": 70929.749123983,
     "cb_remittance_share": 0.027233562670185132,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 376.090522633,
     "budget_revenue_sum": 101208.072458444,
     "cb_remittance_share": 0.0037160130955702433,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 104122.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8886.3741765427,
     "budget_revenue_sum": 3997981.982456249,
     "cb_remittance_share": 0.0022227149135582544,
     "bank_failures": 5
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2215.4278883704,
     "budget_revenue_sum": 1435904.824157222,
     "cb_remittance_share": 0.001542879340676848,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2671.834421602,
     "budget_revenue_sum": 3331594.330009103,
     "cb_remittance_share": 0.0008019687143586596,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2971.591121028,
     "budget_revenue_sum": 3786552.053708044,
     "cb_remittance_share": 0.000784774929508237,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 18778.8357894181,
     "budget_revenue_sum": 4354320.230446249,
     "cb_remittance_share": 0.004312690568349302,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3069.5480711703,
     "budget_revenue_sum": 8132092.490521802,
     "cb_remittance_share": 0.00037746103782611306,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 64352.00229587,
     "budget_revenue_sum": 5104797.609017783,
     "cb_remittance_share": 0.01260618093500714,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 32032.45292605,
     "budget_revenue_sum": 2585520.607206044,
     "cb_remittance_share": 0.012389169452671583,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 84540.27248254654,
     "budget_revenue_sum": 10915005.575877499,
     "cb_remittance_share": 0.007745325634041193,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 11409.7028245307,
     "budget_revenue_sum": 478395.650934892,
     "cb_remittance_share": 0.023849930078238775,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 188.79918289,
     "budget_revenue_sum": 1729063.529100883,
     "cb_remittance_share": 0.00010919158244473295,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 819.34761841,
     "budget_revenue_sum": 2638646.437617944,
     "cb_remittance_share": 0.0003105181530685375,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 45410.12128704,
     "budget_revenue_sum": 3106444.979883349,
     "cb_remittance_share": 0.01461803495027464,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 85.80706502,
     "budget_revenue_sum": 2481822.507453422,
     "cb_remittance_share": 3.457421502234901e-05,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 13317.5872377557,
     "budget_revenue_sum": 186758.425735283,
     "cb_remittance_share": 0.07130916415322781,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4440.6881090928,
     "budget_revenue_sum": 3552711.432762644,
     "cb_remittance_share": 0.0012499433723046995,
     "bank_failures": 8
    }
   }
  },
  "HIGH": {
   "final_pop_median": 47212.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1783.4736405427,
     "budget_revenue_sum": 1313083.483296249,
     "cb_remittance_share": 0.001358233245052801,
     "bank_failures": 5
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2215.4278883704,
     "budget_revenue_sum": 341216.473940222,
     "cb_remittance_share": 0.006492734253969587,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2671.834421602,
     "budget_revenue_sum": 1038708.430129103,
     "cb_remittance_share": 0.0025722660412700344,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2410.823503933,
     "budget_revenue_sum": 1471066.303528044,
     "cb_remittance_share": 0.0016388272222340665,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 12605.6975529181,
     "budget_revenue_sum": 1314399.787356249,
     "cb_remittance_share": 0.009590459215055783,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3069.5480711703,
     "budget_revenue_sum": 2088107.263991802,
     "cb_remittance_share": 0.00147001455533577,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 64352.00229587,
     "budget_revenue_sum": 2052434.209447783,
     "cb_remittance_share": 0.03135399030070942,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 28570.63410029,
     "budget_revenue_sum": 1081393.543176044,
     "cb_remittance_share": 0.026420200379945198,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2574.13323254654,
     "budget_revenue_sum": 2813406.241057499,
     "cb_remittance_share": 0.0009149525564352835,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 688.4726685697,
     "budget_revenue_sum": 232017.049356392,
     "cb_remittance_share": 0.0029673365404805445,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 188.79918289,
     "budget_revenue_sum": 641120.389100883,
     "cb_remittance_share": 0.0002944831986310322,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 819.34761841,
     "budget_revenue_sum": 587062.509087944,
     "cb_remittance_share": 0.001395673553882588,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 45410.12128704,
     "budget_revenue_sum": 1406851.660713349,
     "cb_remittance_share": 0.03227783181065062,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 454165.05773342197,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 23272.5725024957,
     "budget_revenue_sum": 157210.533319283,
     "cb_remittance_share": 0.1480344351687353,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4440.6881090928,
     "budget_revenue_sum": 948600.574712644,
     "cb_remittance_share": 0.004681304468361724,
     "bank_failures": 8
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.86% [2.02% to 3.43%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [12 to 44]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 7]; 99.93% [93.04% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.97% [1.24% to 6.09%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.76% [-0.13% to 7.16%]; 2.93% [-3.06% to 8.75%]; 0.49% [-5.48% to 6.59%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.52% [-6.57% to 3.50%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.04% [17.23% to 22.88%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.97% [-1.04% to 4.33%]; -0.27% [-2.16% to 2.93%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.07% [-4.71% to 0.28%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.36% [-1.27% to 4.80%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.47% [-4.89% to 3.95%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m656 [601 to 1,883])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,210,022 [364,024 to 7,069,149]",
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
   "value": "3,880,494 [75,175 to 5,185,222]",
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
   "value": "9,728 [4,714 to 20,178]",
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
   "value": "104,122 [6,192 to 224,809]",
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
   "value": "47,212 [5,767 to 96,586]",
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
