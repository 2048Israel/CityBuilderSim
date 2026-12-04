# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit d0677fa10 (2026-12-04T07:08Z), label MED2b, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.267.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.78% [2.06% to 3.54%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (13/16 in band) | 2.85% [2.29% to 3.32%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.31% [1.67% to 5.51%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 29]; 0 [0 to 6] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 21 [13 to 54] | < 12 in every seed* | FAIL | 21 [13 to 28] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 6]; 98.76% [95.28% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 4]; 99.64% [93.70% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.70% [4.93% to 6.91%]; 0.65% [0.00% to 6.20%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.87% [2.15% to 3.65%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.64% [1.34% to 5.34%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.96% [1.29% to 4.37%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.49% [1.43% to 6.82%]; 1.86% [0.89% to 2.91%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.64% [1.34% to 5.34%]; longest spell 82 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.78% [-0.31% to 8.92%]; 14.76% [8.41% to 31.83%]; 8.72% [5.71% to 16.71%]; 9.06% [4.52% to 20.94%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.49% [2.66% to 11.31%]; 9.64% [2.83% to 11.30%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 97.16% [33.46% to 254.64%]; 43.14% [16.24% to 113.35%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.88% [1.03% to 9.69%]; 4.85% [1.75% to 9.12%]; 13.88% [-1.57% to 54.57%]; 45.25% [4.97% to 182.95%]; 61.74% [-6.29% to 201.61%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.37% [-0.16% to 4.67%]; 2.77% [0.53% to 6.36%]; 0.67% [-7.91% to 4.24%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.35% [-0.30% to 4.65%]; 1.45% [-1.20% to 10.64%]; 1.13% [-2.83% to 4.45%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.40% [-3.36% to 2.97%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (14/16 below) | -0.48% [-6.86% to 4.87%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.30% [1.63% to 7.22%]; 4.38% [0.88% to 8.16%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -0.21% [-4.73% to 5.75%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 65.00% [16.90% to 296.34%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.24% [15.25% to 22.12%] | median ≥ 2.00%* | PASS | 18.70% [14.31% to 20.68%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.56% [0.66% to 5.35%]; -0.02% [-0.93% to 1.01%] | ≤ 3.00%; ≤ 1.00%* | PASS | 3.04% [1.08% to 4.85%]; -0.03% [-1.23% to 1.17%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.85% [9.12% to 30.06%]; 2.00% [0.65% to 12.95%]; -26.64% [-31.70% to -14.94%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.07% [-4.79% to -1.12%] | median ≤ -0.50%* | PASS | -2.90% [-5.41% to -0.32%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.23% [-0.24% to 0.85%] | median ≥ +0.50%* | FAIL | 0.52% [-2.94% to 5.71%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.95% [-4.79% to 0.20%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.76% [-7.09% to 0.73%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.98% [0.66% to 2.28%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -20.63% [-37.54% to -3.42%]; -18.82% [-32.06% to 8.04%]; -41.55% [-58.34% to -22.00%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m656 [521 to 1,956]) | ≥ baseline 16 - 2* | PASS | 16/16 (m642 [508 to 747]) | PASS |
| AUTO2 | T2 | info | final population | 6,157,532 [256,917 to 8,879,962] | ≥ 75.00% of baseline 6,639,468* | PASS | 6,639,468 [1,653,844 to 8,682,322] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 2.07%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.38%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 45 total; 16/16 runs with failures (16/16 runs observed) | - | info | 36 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,115,207 [44,492 to 5,860,407] | ≥ 75.00% of baseline 4,330,546* | PASS | 4,330,546 [1,565,524 to 6,412,635] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.16% [86.58% to 118.46%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.05% [0.00% to 2.12%] (16/16 runs observed) | - | info | 0.10% [0.00% to 0.82%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 15/16 runs with failures (16/16 runs observed) | - | info | 31 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 12,286 [5,953 to 21,510] | ≥ 75.00% of baseline 12,122* | PASS | 12,122 [4,870 to 20,393] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 133.90% [52.56% to 380.51%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.21% [0.00% to 5.59%] (16/16 runs observed) | - | info | 0.38% [0.00% to 9.29%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 37 total; 14/16 runs with failures (16/16 runs observed) | - | info | 19 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 96,871 [4,686 to 310,963] | ≥ 75.00% of baseline 108,063* | PASS | 108,063 [56,009 to 421,742] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 93.27% [82.69% to 121.08%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.19% [0.00% to 9.32%] (16/16 runs observed) | - | info | 0.10% [0.00% to 6.86%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 32 total; 15/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 42,230 [4,344 to 191,542] | ≥ 75.00% of baseline 51,046* | PASS | 51,046 [30,174 to 216,870] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 84.79% [65.34% to 112.17%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.00% to 10.18%] (16/16 runs observed) | - | info | 0.23% [0.00% to 2.66%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 15/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict ZERO_HOT H2 (info) VACUOUS -> PASS
changed verdict SHOCK K2 (info) FAIL -> PASS
changed verdict HIGH R2 (info) PASS -> FAIL
time per run (median s): AUTO2 372.3, ZERO_SLACK 300.6, ZERO_HOT 47.9, SHOCK 101.8, HIGH 79.4; total 247.3 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6157532.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1987590.7628573738,
     "budget_revenue_sum": 12577943824.864717,
     "cb_remittance_share": 0.00015802191443471097,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2227.08869177323,
     "budget_revenue_sum": 9608125011.640501,
     "cb_remittance_share": 2.317922267950357e-07,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 477996.019782688,
     "budget_revenue_sum": 16845079038.162367,
     "cb_remittance_share": 2.837600338352777e-05,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3970112.054015696,
     "budget_revenue_sum": 5852008760.957944,
     "cb_remittance_share": 0.0006784186791555331,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2213834.597115255,
     "budget_revenue_sum": 11967404267.942003,
     "cb_remittance_share": 0.0001849887032767517,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 162078.67064491,
     "budget_revenue_sum": 10879192145.902836,
     "cb_remittance_share": 1.4898042839141297e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 698051.94931582,
     "budget_revenue_sum": 11502015703.112541,
     "cb_remittance_share": 6.068953193368718e-05,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 15357981.4463999,
     "budget_revenue_sum": 741611233.176156,
     "cb_remittance_share": 0.02070893853727792,
     "bank_failures": 5
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 64636.518298610354,
     "budget_revenue_sum": 7673153967.06041,
     "cb_remittance_share": 8.423722314980816e-06,
     "bank_failures": 6
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 25850633.070319075,
     "budget_revenue_sum": 15349656877.745129,
     "cb_remittance_share": 0.0016841179758095377,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5141544.97575986,
     "budget_revenue_sum": 6033665865.461705,
     "cb_remittance_share": 0.0008521428084361482,
     "bank_failures": 7
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3758685.501787754,
     "budget_revenue_sum": 3350059182.028917,
     "cb_remittance_share": 0.0011219758510389534,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1978505.294079497,
     "budget_revenue_sum": 11031344688.755089,
     "cb_remittance_share": 0.00017935304805553816,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12918.7412038016,
     "budget_revenue_sum": 5671156793.406651,
     "cb_remittance_share": 2.27797285005787e-06,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1240552.82616888,
     "budget_revenue_sum": 8088028195.284859,
     "cb_remittance_share": 0.0001533813676480622,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 952858.6875739738,
     "budget_revenue_sum": 6439212067.905391,
     "cb_remittance_share": 0.00014797752854316676,
     "bank_failures": 5
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4115207.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1987590.7628573738,
     "budget_revenue_sum": 4734567353.974717,
     "cb_remittance_share": 0.00041980409491667095,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 123744.54006357324,
     "budget_revenue_sum": 2903333942.8205013,
     "cb_remittance_share": 4.262153183224908e-05,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 477996.019782688,
     "budget_revenue_sum": 6324830953.692368,
     "cb_remittance_share": 7.557451310277932e-05,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3611496.025989638,
     "budget_revenue_sum": 2232698327.517944,
     "cb_remittance_share": 0.0016175476917226351,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2213834.597115255,
     "budget_revenue_sum": 4369439825.022003,
     "cb_remittance_share": 0.0005066632533620272,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 162078.67064491,
     "budget_revenue_sum": 4021012208.132835,
     "cb_remittance_share": 4.030792801799812e-05,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 698051.94931582,
     "budget_revenue_sum": 3018701418.5625415,
     "cb_remittance_share": 0.00023124246241227177,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 418773.1853548995,
     "budget_revenue_sum": 19760986.054955985,
     "cb_remittance_share": 0.02119191745747286,
     "bank_failures": 5
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 64636.518298610354,
     "budget_revenue_sum": 2704399136.900409,
     "cb_remittance_share": 2.3900509882831925e-05,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 25850633.070319075,
     "budget_revenue_sum": 6172437071.885129,
     "cb_remittance_share": 0.004188075596277244,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5868131.83784486,
     "budget_revenue_sum": 2458576483.0517054,
     "cb_remittance_share": 0.0023868006052677475,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3760448.850992754,
     "budget_revenue_sum": 1585149539.2169168,
     "cb_remittance_share": 0.002372299116240138,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1978505.294079497,
     "budget_revenue_sum": 3499655209.7050886,
     "cb_remittance_share": 0.0005653429196661413,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12918.7412038016,
     "budget_revenue_sum": 2213433440.796651,
     "cb_remittance_share": 5.836516682946623e-06,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1240552.82616888,
     "budget_revenue_sum": 2481508249.8648586,
     "cb_remittance_share": 0.0004999188804778061,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1290932.119462974,
     "budget_revenue_sum": 2237859806.4253907,
     "cb_remittance_share": 0.0005768601392081945,
     "bank_failures": 5
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 12285.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 184.995329842,
     "budget_revenue_sum": 252619.005602129,
     "cb_remittance_share": 0.0007323096273024079,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 918.4994714430001,
     "budget_revenue_sum": 102842.275318522,
     "cb_remittance_share": 0.008931146929589347,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 236.568088935,
     "budget_revenue_sum": 222311.660540833,
     "cb_remittance_share": 0.0010641281179740389,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 497.69547426,
     "budget_revenue_sum": 178491.233338784,
     "cb_remittance_share": 0.00278834688376741,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 58.2238446953,
     "budget_revenue_sum": 160978.689582239,
     "cb_remittance_share": 0.00036168666080211355,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 111519.069208082,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 817.2054676602,
     "budget_revenue_sum": 275082.090969413,
     "cb_remittance_share": 0.00297076943388171,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 8755.3861655748,
     "budget_revenue_sum": 156652.813854584,
     "cb_remittance_share": 0.0558903855611694,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 910.9835827611599,
     "budget_revenue_sum": 91020.112187249,
     "cb_remittance_share": 0.01000859657134964,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5578.6845962215,
     "budget_revenue_sum": 217714.421671202,
     "cb_remittance_share": 0.025623863377533047,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 237.8595312392,
     "budget_revenue_sum": 267002.161046913,
     "cb_remittance_share": 0.0008908524571732115,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 382.3429286737,
     "budget_revenue_sum": 95997.699500984,
     "cb_remittance_share": 0.003982834283125513,
     "bank_failures": 3
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1119.9134352335,
     "budget_revenue_sum": 115025.673883639,
     "cb_remittance_share": 0.009736204078807783,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 162.4605633613,
     "budget_revenue_sum": 246638.313143622,
     "cb_remittance_share": 0.0006586996208764054,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 42.5064651583,
     "budget_revenue_sum": 195511.964292913,
     "cb_remittance_share": 0.00021741106899533512,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 121.575696976,
     "budget_revenue_sum": 92530.146695184,
     "cb_remittance_share": 0.0013139036445764952,
     "bank_failures": 4
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 96871.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 598263.6303586838,
     "budget_revenue_sum": 17642804.78981733,
     "cb_remittance_share": 0.033909780076690293,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 297.04310777323,
     "budget_revenue_sum": 2743181.205661122,
     "cb_remittance_share": 0.00010828417282832795,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1277.658187148,
     "budget_revenue_sum": 2787565.580257233,
     "cb_remittance_share": 0.00045834192967402734,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 28759.81051705521,
     "budget_revenue_sum": 3196006.7293840838,
     "cb_remittance_share": 0.008998670200734414,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1473071.609511132,
     "budget_revenue_sum": 15808202.60376294,
     "cb_remittance_share": 0.09318400367417394,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 724.02184401,
     "budget_revenue_sum": 2895114.580665082,
     "cb_remittance_share": 0.0002500840031843139,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3797302.254941313,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 10547.4457876715,
     "budget_revenue_sum": 191726.590306984,
     "cb_remittance_share": 0.055012952406775735,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 542.51150966035,
     "budget_revenue_sum": 1219550.909079449,
     "cb_remittance_share": 0.0004448453161089051,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 464823.2553081366,
     "budget_revenue_sum": 22376025.083619203,
     "cb_remittance_share": 0.020773271998538262,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2164.99916922,
     "budget_revenue_sum": 1037364.507066213,
     "cb_remittance_share": 0.0020870187426624692,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 883.956988054,
     "budget_revenue_sum": 945172.352813884,
     "cb_remittance_share": 0.000935233648574634,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7961.7614052659,
     "budget_revenue_sum": 3326028.450708649,
     "cb_remittance_share": 0.002393774293653307,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5921.5312954216,
     "budget_revenue_sum": 3524623.721180922,
     "cb_remittance_share": 0.0016800463719961562,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 740.60546288,
     "budget_revenue_sum": 7083574.699928513,
     "cb_remittance_share": 0.00010455250269153994,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4534.7256529738,
     "budget_revenue_sum": 1608593.243300784,
     "cb_remittance_share": 0.0028190629743468786,
     "bank_failures": 5
    }
   }
  },
  "HIGH": {
   "final_pop_median": 42230.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4299.1519749138,
     "budget_revenue_sum": 2348563.905977329,
     "cb_remittance_share": 0.0018305450253970224,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 297.04310777323,
     "budget_revenue_sum": 717848.640381122,
     "cb_remittance_share": 0.0004137962950177396,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1277.658187148,
     "budget_revenue_sum": 915840.586047233,
     "cb_remittance_share": 0.0013950661355404345,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 27390.06555008821,
     "budget_revenue_sum": 1221137.070124084,
     "cb_remittance_share": 0.022429968117588153,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3374.0542030318998,
     "budget_revenue_sum": 2861014.346352939,
     "cb_remittance_share": 0.0011793209661227163,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 724.02184401,
     "budget_revenue_sum": 704062.062875082,
     "cb_remittance_share": 0.0010283494626218191,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 933211.673661313,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 15536.4353557095,
     "budget_revenue_sum": 152571.015160984,
     "cb_remittance_share": 0.10183084473362364,
     "bank_failures": 5
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 542.51150966035,
     "budget_revenue_sum": 472760.551549449,
     "cb_remittance_share": 0.0011475397172676439,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 6355.779568136594,
     "budget_revenue_sum": 5130466.663769202,
     "cb_remittance_share": 0.0012388306921513434,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2164.99916922,
     "budget_revenue_sum": 408643.189677213,
     "cb_remittance_share": 0.005298018476534826,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 883.956988054,
     "budget_revenue_sum": 359820.169430884,
     "cb_remittance_share": 0.002456663253347155,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7480.8842749859,
     "budget_revenue_sum": 782608.121958649,
     "cb_remittance_share": 0.009558914691893744,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1498.4453863516,
     "budget_revenue_sum": 917942.269700922,
     "cb_remittance_share": 0.0016323961057374708,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 740.60546288,
     "budget_revenue_sum": 2922078.278518513,
     "cb_remittance_share": 0.00025345161638020363,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4534.7256529738,
     "budget_revenue_sum": 580512.016440784,
     "cb_remittance_share": 0.007811596529520542,
     "bank_failures": 5
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.78% [2.06% to 3.54%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "21 [13 to 54]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 6]; 98.76% [95.28% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.64% [1.34% to 5.34%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.37% [-0.16% to 4.67%]; 2.77% [0.53% to 6.36%]; 0.67% [-7.91% to 4.24%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.40% [-3.36% to 2.97%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.24% [15.25% to 22.12%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.56% [0.66% to 5.35%]; -0.02% [-0.93% to 1.01%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.07% [-4.79% to -1.12%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.23% [-0.24% to 0.85%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.95% [-4.79% to 0.20%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m656 [521 to 1,956])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,157,532 [256,917 to 8,879,962]",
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
   "value": "4,115,207 [44,492 to 5,860,407]",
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
   "value": "12,286 [5,953 to 21,510]",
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
   "value": "96,871 [4,686 to 310,963]",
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
   "value": "42,230 [4,344 to 191,542]",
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
