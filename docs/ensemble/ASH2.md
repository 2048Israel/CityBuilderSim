# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 6667cff64 (2026-11-29T12:08Z), label ASH2-3, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.224.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 3.36% [2.61% to 3.92%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (4/16 in band) | 2.91% [2.31% to 3.36%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.35% [2.10% to 6.38%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 22]; 0 [0 to 8] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 28 [13 to 54] | < 12 in every seed* | FAIL | 13 [10 to 24] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 5]; 99.93% [92.32% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 4]; 99.92% [91.56% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 6.19% [5.40% to 7.10%]; 1.11% [0.00% to 6.94%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 3.46% [2.71% to 4.04%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.71% [0.82% to 5.82%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.23% [1.29% to 5.37%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 5.01% [1.43% to 6.99%]; 2.15% [1.16% to 2.67%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.71% [0.82% to 5.82%]; longest spell 107 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 5.02% [-1.39% to 9.47%]; 16.99% [4.49% to 26.91%]; 10.45% [3.99% to 13.49%]; 11.06% [6.84% to 16.30%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.22% [0.00% to 11.73%]; 10.47% [0.50% to 11.92%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 159.99% [32.77% to 271.49%]; 68.29% [-6.63% to 133.73%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 5.35% [0.86% to 10.22%]; 5.82% [0.82% to 10.10%]; 15.41% [-9.18% to 58.17%]; 72.51% [8.60% to 128.08%]; 40.36% [1.25% to 174.14%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.56% [-1.00% to 4.79%]; 3.87% [0.37% to 6.86%]; 0.32% [-4.99% to 7.05%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.30% [-1.03% to 3.88%]; 3.22% [-1.06% to 8.94%]; 0.91% [-3.68% to 10.97%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.77% [-11.38% to 2.88%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (16/16 below) | 0.71% [-5.45% to 3.36%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.50% [0.56% to 8.89%]; 5.60% [1.47% to 12.88%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.88% [-13.54% to 4.45%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 100.87% [4.86% to 168.58%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.96% [14.64% to 19.90%] | median ≥ 2.00%* | PASS | 17.89% [15.95% to 19.86%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.44% [0.15% to 7.09%]; 0.05% [-0.87% to 0.61%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 2.62% [1.03% to 4.72%]; -0.20% [-1.14% to 0.42%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.61% [13.28% to 29.34%]; 1.31% [-1.26% to 10.17%]; -26.66% [-29.56% to -4.18%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.32% [-4.86% to -0.29%] | median ≤ -0.50%* | PASS | -2.28% [-3.55% to -0.20%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.54% [-0.29% to 4.76%] | median ≥ +0.50%* | PASS | 0.30% [-0.19% to 2.10%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.36% [-3.36% to -0.30%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.01% [-4.23% to -0.55%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.25% [0.67% to 2.01%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -17.12% [-31.79% to -6.23%]; -8.79% [-33.50% to 67.62%]; -35.62% [-57.75% to -18.10%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m594 [470 to 1,262]) | ≥ baseline 16 - 2* | PASS | 16/16 (m535 [492 to 716]) | PASS |
| AUTO2 | T2 | info | final population | 6,410,955 [2,075,393 to 9,570,527] | ≥ 75.00% of baseline 7,881,476* | PASS | 7,881,476 [4,403,702 to 11,884,116] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 1.40%] (16/16 runs observed) | - | info | 0.03% [0.01% to 0.21%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 115 total; 16/16 runs with failures (16/16 runs observed) | - | info | 57 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,388,238 [519,385 to 6,746,056] | ≥ 75.00% of baseline 5,629,273* | PASS | 5,629,273 [2,323,877 to 9,739,773] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.33% [72.39% to 112.09%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 2.81%] (16/16 runs observed) | - | info | 0.10% [0.02% to 0.48%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 91 total; 16/16 runs with failures (16/16 runs observed) | - | info | 44 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 18,187 [10,136 to 27,340] | ≥ 75.00% of baseline 15,498* | PASS | 15,498 [9,520 to 21,463] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 165.42% [71.41% to 349.06%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.35% [0.00% to 5.56%] (16/16 runs observed) | - | info | 0.15% [0.00% to 2.52%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 13/16 runs with failures (16/16 runs observed) | - | info | 21 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 157,566 [9,563 to 546,784] | ≥ 75.00% of baseline 340,984* | FAIL | 340,984 [79,516 to 486,029] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 100.06% [75.93% to 167.45%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.21% [0.00% to 2.88%] (16/16 runs observed) | - | info | 0.64% [0.00% to 6.22%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 49 total; 15/16 runs with failures (16/16 runs observed) | - | info | 41 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 76,265 [7,042 to 316,142] | ≥ 75.00% of baseline 143,856* | FAIL | 143,856 [29,355 to 188,956] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 94.72% [70.71% to 106.31%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.23% [0.00% to 6.29%] (16/16 runs observed) | - | info | 0.06% [0.00% to 0.42%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 46 total; 15/16 runs with failures (16/16 runs observed) | - | info | 40 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 21/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
changed verdict SHOCK K2 (info) PASS -> FAIL
changed verdict HIGH R2 (info) FAIL -> PASS
changed verdict ZERO_HOT F1 (hard) FAIL -> PASS
changed verdict SHOCK T2 (info) PASS -> FAIL
changed verdict HIGH T2 (info) PASS -> FAIL
time per run (median s): AUTO2 389.3, ZERO_SLACK 350.6, ZERO_HOT 33.6, SHOCK 90.0, HIGH 64.3; total 247.2 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6410955.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1811323.629928995,
     "budget_revenue_sum": 9992858621.547276,
     "cb_remittance_share": 0.00018126180891054504,
     "bank_failures": 5
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3835.2760950249,
     "budget_revenue_sum": 31014034993.72872,
     "cb_remittance_share": 1.2366259649221466e-07,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 35600532.05729992,
     "budget_revenue_sum": 68383281382.97686,
     "cb_remittance_share": 0.0005206028628243367,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 46939.011632311,
     "budget_revenue_sum": 2575281026.081279,
     "cb_remittance_share": 1.8226753180306912e-05,
     "bank_failures": 9
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1286982.689757779,
     "budget_revenue_sum": 21638982652.31599,
     "cb_remittance_share": 5.947519393292896e-05,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9383153.574952522,
     "budget_revenue_sum": 14332974477.585499,
     "cb_remittance_share": 0.0006546550117441629,
     "bank_failures": 30
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6474580.55489705,
     "budget_revenue_sum": 15053416692.554659,
     "cb_remittance_share": 0.00043010704394433883,
     "bank_failures": 18
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11433597.039076978,
     "budget_revenue_sum": 33799337946.16367,
     "cb_remittance_share": 0.0003382787277457524,
     "bank_failures": 7
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 311371.371849,
     "budget_revenue_sum": 20334715701.116756,
     "cb_remittance_share": 1.5312305144836613e-05,
     "bank_failures": 9
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 21333717.16048493,
     "budget_revenue_sum": 36179492518.029945,
     "cb_remittance_share": 0.0005896632505238522,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1640354.94954189,
     "budget_revenue_sum": 14589419993.42105,
     "cb_remittance_share": 0.00011243455533404286,
     "bank_failures": 6
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 463826.258710845,
     "budget_revenue_sum": 12329070986.493313,
     "cb_remittance_share": 3.762053598515037e-05,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3568.331808305,
     "budget_revenue_sum": 26345126005.677532,
     "cb_remittance_share": 1.3544561553951206e-07,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1058058.627029775,
     "budget_revenue_sum": 23834085777.01394,
     "cb_remittance_share": 4.439266674328191e-05,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9465310.474466376,
     "budget_revenue_sum": 47986429848.38776,
     "cb_remittance_share": 0.00019724973298434266,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 27680457.162319355,
     "budget_revenue_sum": 1974244387.4311953,
     "cb_remittance_share": 0.014020785541315892,
     "bank_failures": 4
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4388238.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1811323.629928995,
     "budget_revenue_sum": 3043510162.707275,
     "cb_remittance_share": 0.0005951429543832308,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3835.2760950249,
     "budget_revenue_sum": 8435986517.898722,
     "cb_remittance_share": 4.546327909471588e-07,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 35600532.05729992,
     "budget_revenue_sum": 19540803365.57686,
     "cb_remittance_share": 0.001821856112631169,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 712194.518729611,
     "budget_revenue_sum": 528634752.4202786,
     "cb_remittance_share": 0.0013472336343173243,
     "bank_failures": 9
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1286982.689757779,
     "budget_revenue_sum": 7273871932.405991,
     "cb_remittance_share": 0.000176932272346467,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4864605.733861712,
     "budget_revenue_sum": 2281223493.8054996,
     "cb_remittance_share": 0.002132454688052794,
     "bank_failures": 24
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6474580.55489705,
     "budget_revenue_sum": 4873042528.364659,
     "cb_remittance_share": 0.0013286525855685175,
     "bank_failures": 13
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 11433597.039076978,
     "budget_revenue_sum": 8380859649.073671,
     "cb_remittance_share": 0.001364251105236051,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1031994.9637893,
     "budget_revenue_sum": 6700071357.116757,
     "cb_remittance_share": 0.0001540274586319329,
     "bank_failures": 9
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 21333717.16048493,
     "budget_revenue_sum": 11758476842.459942,
     "cb_remittance_share": 0.0018143265872199302,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1640354.94954189,
     "budget_revenue_sum": 5835770456.671049,
     "cb_remittance_share": 0.00028108626988005493,
     "bank_failures": 5
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 463826.258710845,
     "budget_revenue_sum": 4491604789.383313,
     "cb_remittance_share": 0.00010326515365002255,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2751282.694060305,
     "budget_revenue_sum": 8380371525.357531,
     "cb_remittance_share": 0.000328300802146469,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1058058.627029775,
     "budget_revenue_sum": 6320929337.113937,
     "cb_remittance_share": 0.00016738972556096826,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9465310.474466376,
     "budget_revenue_sum": 15244710096.28776,
     "cb_remittance_share": 0.0006208914708565875,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 23009193.017709352,
     "budget_revenue_sum": 817764798.6201953,
     "cb_remittance_share": 0.028136688026352427,
     "bank_failures": 3
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 18187.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5361.685971385,
     "budget_revenue_sum": 96510.181591908,
     "cb_remittance_share": 0.05555565105096182,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 115.4407673929,
     "budget_revenue_sum": 140818.651431491,
     "cb_remittance_share": 0.0008197832191928251,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2352.3833492963,
     "budget_revenue_sum": 667884.603034599,
     "cb_remittance_share": 0.0035221404095977303,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1415.5041678497,
     "budget_revenue_sum": 154811.44930846,
     "cb_remittance_share": 0.009143407507472685,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4719.79100885,
     "budget_revenue_sum": 594055.769088638,
     "cb_remittance_share": 0.007945030171310008,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2040.977502049,
     "budget_revenue_sum": 207113.856036841,
     "cb_remittance_share": 0.009854374502524616,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 311548.140814709,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 730.6605050889,
     "budget_revenue_sum": 195437.87447827,
     "cb_remittance_share": 0.0037385819255322454,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 142143.688191408,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 46.6258732374,
     "budget_revenue_sum": 232934.931323701,
     "cb_remittance_share": 0.00020016694349979548,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 163.802393009,
     "budget_revenue_sum": 219279.249335249,
     "cb_remittance_share": 0.0007470036198389561,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 316327.79632644,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 847.4238676332,
     "budget_revenue_sum": 187034.750891778,
     "cb_remittance_share": 0.004530836454683954,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 623.8345816429,
     "budget_revenue_sum": 214196.154754751,
     "cb_remittance_share": 0.002912445288092003,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1703.54302818,
     "budget_revenue_sum": 485832.955789679,
     "cb_remittance_share": 0.003506437774298451,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 660.61070527528,
     "budget_revenue_sum": 159077.85685099,
     "cb_remittance_share": 0.004152750850132972,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 157566.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1158.160169955,
     "budget_revenue_sum": 1837110.554864808,
     "cb_remittance_share": 0.0006304248630481732,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3922.1582266849,
     "budget_revenue_sum": 5417229.218162191,
     "cb_remittance_share": 0.0007240155564278489,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2503976.4184609195,
     "budget_revenue_sum": 119524566.9370576,
     "cb_remittance_share": 0.020949470745872098,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1534.042881311,
     "budget_revenue_sum": 451655.65043486,
     "cb_remittance_share": 0.003396487744222846,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 23976.991191986,
     "budget_revenue_sum": 17821467.09429044,
     "cb_remittance_share": 0.0013453994031539433,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 10178.204066024,
     "budget_revenue_sum": 353421.107415691,
     "cb_remittance_share": 0.02879908373455601,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 202238.338128716,
     "budget_revenue_sum": 11139958.329219509,
     "cb_remittance_share": 0.01815431729203652,
     "bank_failures": 12
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1267.0836910389,
     "budget_revenue_sum": 41100229.68437097,
     "cb_remittance_share": 3.0829114600318864e-05,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2492224.078407108,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 886527.71194061,
     "budget_revenue_sum": 34923878.467042305,
     "cb_remittance_share": 0.02538457212812795,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 452.77941089,
     "budget_revenue_sum": 2666494.019709249,
     "cb_remittance_share": 0.00016980327259063962,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 34688.90300158,
     "budget_revenue_sum": 12050476.72167334,
     "cb_remittance_share": 0.002878633252673764,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3568.331808305,
     "budget_revenue_sum": 3192741.674170278,
     "cb_remittance_share": 0.0011176387482812336,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 39839.946052385,
     "budget_revenue_sum": 6640343.981537751,
     "cb_remittance_share": 0.005999681065190689,
     "bank_failures": 4
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8256.3662240375,
     "budget_revenue_sum": 16225475.59558978,
     "cb_remittance_share": 0.0005088520318185095,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5956.341250853,
     "budget_revenue_sum": 506780.58911529,
     "cb_remittance_share": 0.011753293987149858,
     "bank_failures": 2
    }
   }
  },
  "HIGH": {
   "final_pop_median": 76265.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1158.160169955,
     "budget_revenue_sum": 688530.277844808,
     "cb_remittance_share": 0.0016820758755594547,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3643.0861684849,
     "budget_revenue_sum": 1281060.806332191,
     "cb_remittance_share": 0.0028438042522863772,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 818.1606909195,
     "budget_revenue_sum": 11882881.1584576,
     "cb_remittance_share": 6.885204690759505e-05,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1534.042881311,
     "budget_revenue_sum": 339657.85257623,
     "cb_remittance_share": 0.0045164357887669095,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 30912.818310819,
     "budget_revenue_sum": 6442732.027890438,
     "cb_remittance_share": 0.004798091582421575,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 14511.635483807,
     "budget_revenue_sum": 230585.279857691,
     "cb_remittance_share": 0.062933919688035,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 9657.89656103,
     "budget_revenue_sum": 2517111.568689509,
     "cb_remittance_share": 0.0038368964972252777,
     "bank_failures": 12
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1267.0836910389,
     "budget_revenue_sum": 9669348.73857097,
     "cb_remittance_share": 0.00013104126506312792,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 619415.120177108,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 841.61710131,
     "budget_revenue_sum": 6636311.886542301,
     "cb_remittance_share": 0.00012682000419791985,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 452.77941089,
     "budget_revenue_sum": 670645.038219249,
     "cb_remittance_share": 0.0006751401786140945,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 34688.90300158,
     "budget_revenue_sum": 5370614.43828334,
     "cb_remittance_share": 0.006459019428821247,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3568.331808305,
     "budget_revenue_sum": 1058631.401690278,
     "cb_remittance_share": 0.003370702779652649,
     "bank_failures": 4
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 317.008369475,
     "budget_revenue_sum": 1374785.085117751,
     "cb_remittance_share": 0.00023058758267503903,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8256.3662240375,
     "budget_revenue_sum": 5937616.112979779,
     "cb_remittance_share": 0.001390518697560941,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 11607.923227109,
     "budget_revenue_sum": 237547.96305429,
     "cb_remittance_share": 0.04886559782647383,
     "bank_failures": 2
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "3.36% [2.61% to 3.92%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "28 [13 to 54]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 5]; 99.93% [92.32% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.71% [0.82% to 5.82%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.56% [-1.00% to 4.79%]; 3.87% [0.37% to 6.86%]; 0.32% [-4.99% to 7.05%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.77% [-11.38% to 2.88%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.96% [14.64% to 19.90%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.44% [0.15% to 7.09%]; 0.05% [-0.87% to 0.61%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.32% [-4.86% to -0.29%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.54% [-0.29% to 4.76%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.36% [-3.36% to -0.30%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m594 [470 to 1,262])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,410,955 [2,075,393 to 9,570,527]",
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
   "value": "4,388,238 [519,385 to 6,746,056]",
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
   "value": "18,187 [10,136 to 27,340]",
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
   "value": "157,566 [9,563 to 546,784]",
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
   "value": "76,265 [7,042 to 316,142]",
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
