# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 33b6113fc (2026-12-10T10:42Z), label R3b-R, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.307.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.55% [2.20% to 2.78%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (16/16 in band) | 2.68% [2.39% to 3.04%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.82% [1.31% to 4.60%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 0 [0 to 13]; 0 [0 to 6] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 19 [12 to 43] | < 12 in every seed* | FAIL | 22 [12 to 34] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 8]; 100.00% [95.49% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 6]; 100.00% [93.83% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.13% [4.42% to 5.67%]; 1.48% [0.00% to 5.19%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.63% [2.28% to 2.87%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.47% [0.57% to 5.87%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.89% [-0.67% to 6.33%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.31% [0.64% to 6.69%]; 1.79% [1.06% to 2.12%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.47% [0.57% to 5.87%]; longest spell 91 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.11% [-0.54% to 9.54%]; 13.65% [5.57% to 21.26%]; 8.62% [4.66% to 14.32%]; 9.77% [3.75% to 13.39%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 5.02% [0.00% to 10.15%]; 6.09% [0.02% to 10.26%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 89.74% [13.71% to 250.28%]; 43.45% [-31.07% to 208.17%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.38% [0.25% to 7.41%]; 3.99% [-2.24% to 9.95%]; 17.34% [-1.09% to 55.17%]; 65.69% [-6.43% to 186.83%]; 24.81% [-6.25% to 179.32%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.63% [-0.11% to 4.57%]; 3.25% [-4.15% to 6.38%]; -0.71% [-6.83% to 7.17%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.49% [-0.18% to 6.05%]; 1.26% [-1.79% to 5.42%]; -1.36% [-6.25% to 6.35%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.58% [-7.90% to 2.92%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (14/16 below) | -1.19% [-4.92% to 3.57%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.26% [0.35% to 10.64%]; 6.83% [2.22% to 11.62%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.48% [-8.33% to 3.24%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 99.57% [-0.61% to 231.39%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 19.62% [15.47% to 22.86%] | median ≥ 2.00%* | PASS | 20.40% [17.81% to 22.48%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.82% [0.82% to 4.07%]; 0.04% [-0.96% to 1.34%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.59% [-0.77% to 3.60%]; -0.27% [-1.29% to 0.58%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 19.47% [0.58% to 28.33%]; 1.56% [0.66% to 4.15%]; -26.61% [-30.75% to -24.35%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.29% [-5.20% to -2.23%] | median ≤ -0.50%* | PASS | -3.87% [-4.77% to -2.58%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.26% [-0.72% to 3.84%] | median ≥ +0.50%* | FAIL | 0.16% [-0.26% to 4.88%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.45% [-6.73% to -0.71%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.55% [-4.73% to -1.69%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.91% [0.36% to 1.86%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -19.30% [-48.74% to -11.16%]; -17.53% [-35.38% to 0.62%]; -47.21% [-58.38% to -26.58%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m757 [621 to 1,097]) | ≥ baseline 16 - 2* | PASS | 16/16 (m808 [629 to 1,182]) | PASS |
| AUTO2 | T2 | info | final population | 4,946,555 [2,837,928 to 6,826,646] | ≥ 75.00% of baseline 4,401,560* | PASS | 4,401,560 [2,328,868 to 9,510,002] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.41%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.47%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 49 total; 15/16 runs with failures (16/16 runs observed) | - | info | 47 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,951,036 [962,837 to 4,773,068] | ≥ 75.00% of baseline 2,692,049* | PASS | 2,692,049 [948,662 to 6,446,208] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 100.19% [75.07% to 130.01%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 0.66%] (16/16 runs observed) | - | info | 0.11% [0.00% to 0.62%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 27 total; 15/16 runs with failures (16/16 runs observed) | - | info | 30 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,962 [2,858 to 12,638] | ≥ 75.00% of baseline 6,036* | PASS | 6,036 [3,699 to 11,250] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 106.98% [63.50% to 235.73%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.19% [0.00% to 6.81%] (16/16 runs observed) | - | info | 0.18% [0.00% to 0.92%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 12/16 runs with failures (16/16 runs observed) | - | info | 32 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 70,276 [17,351 to 97,369] | ≥ 75.00% of baseline 41,408* | PASS | 41,408 [19,107 to 185,204] | FAIL |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 107.73% [82.83% to 136.46%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 0.57%] (16/16 runs observed) | - | info | 0.08% [0.00% to 0.38%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 15/16 runs with failures (16/16 runs observed) | - | info | 33 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 25,166 [12,750 to 54,390] | ≥ 75.00% of baseline 21,759* | PASS | 21,759 [11,882 to 65,771] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 78.48% [55.32% to 157.17%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.17% [0.00% to 1.02%] (16/16 runs observed) | - | info | 0.22% [0.00% to 0.75%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 15/16 runs with failures (16/16 runs observed) | - | info | 28 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict SHOCK T2 (info) FAIL -> PASS
time per run (median s): AUTO2 379.3, ZERO_SLACK 350.9, ZERO_HOT 43.2, SHOCK 102.9, HIGH 85.5; total 256.7 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4946555.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4148492.874692756,
     "budget_revenue_sum": 2245872109.742102,
     "cb_remittance_share": 0.0018471634500902795,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4919155.02738179,
     "budget_revenue_sum": 2952183776.3848777,
     "cb_remittance_share": 0.0016662766954859375,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 475858.8299326227,
     "budget_revenue_sum": 4474619445.480511,
     "cb_remittance_share": 0.00010634621239427484,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 242516.755386989,
     "budget_revenue_sum": 6290524628.635561,
     "cb_remittance_share": 3.855270739788707e-05,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3333486.260867386,
     "budget_revenue_sum": 6481495601.493634,
     "cb_remittance_share": 0.0005143081883908396,
     "bank_failures": 10
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 200427.9509,
     "budget_revenue_sum": 6880450877.41136,
     "cb_remittance_share": 2.913006058338538e-05,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 174139.6678878,
     "budget_revenue_sum": 1572157287.2569082,
     "cb_remittance_share": 0.00011076478753066621,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 801840.159247994,
     "budget_revenue_sum": 5454507969.025621,
     "cb_remittance_share": 0.000147005039464858,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 19048.50384129,
     "budget_revenue_sum": 4316829582.9013195,
     "cb_remittance_share": 4.412614275240302e-06,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 454261.1432486481,
     "budget_revenue_sum": 4151861301.953683,
     "cb_remittance_share": 0.00010941144470189618,
     "bank_failures": 10
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2743276.759489174,
     "budget_revenue_sum": 2358207115.876765,
     "cb_remittance_share": 0.0011632891534504777,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7444061.50742527,
     "budget_revenue_sum": 4048527016.951959,
     "cb_remittance_share": 0.0018387086158139878,
     "bank_failures": 6
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 13391.546897119,
     "budget_revenue_sum": 4142161393.9407816,
     "cb_remittance_share": 3.2329853000678256e-06,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3055299.181193264,
     "budget_revenue_sum": 1809708997.4194853,
     "cb_remittance_share": 0.0016882820307297477,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3507388.783907645,
     "budget_revenue_sum": 1923270181.3764586,
     "cb_remittance_share": 0.001823658900278615,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7899965.800124903,
     "budget_revenue_sum": 1912209170.6185224,
     "cb_remittance_share": 0.004131329313502656,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2951035.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4004867.3573797564,
     "budget_revenue_sum": 755539450.7561023,
     "cb_remittance_share": 0.005300672722479157,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4812996.47905719,
     "budget_revenue_sum": 731104265.1938775,
     "cb_remittance_share": 0.006583187526311119,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 485348.0383767227,
     "budget_revenue_sum": 1833867876.0205102,
     "cb_remittance_share": 0.00026465812762363613,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 242516.755386989,
     "budget_revenue_sum": 2595555702.2755604,
     "cb_remittance_share": 9.343538848901264e-05,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3333486.260867386,
     "budget_revenue_sum": 2328370758.6036344,
     "cb_remittance_share": 0.0014316818953981957,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 200427.9509,
     "budget_revenue_sum": 2898212097.96136,
     "cb_remittance_share": 6.915572226097035e-05,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 315790.5937995,
     "budget_revenue_sum": 401747370.3219081,
     "cb_remittance_share": 0.0007860427152179404,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 801840.159247994,
     "budget_revenue_sum": 1815311353.105621,
     "cb_remittance_share": 0.0004417094389214345,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 82311.06492789,
     "budget_revenue_sum": 1845210790.1713197,
     "cb_remittance_share": 4.4607946889497524e-05,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 454261.1432486481,
     "budget_revenue_sum": 1450866907.0536828,
     "cb_remittance_share": 0.0003130963571090951,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 651703.706880874,
     "budget_revenue_sum": 857321042.7807648,
     "cb_remittance_share": 0.0007601629662174623,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7327842.53193907,
     "budget_revenue_sum": 1626886726.5239592,
     "cb_remittance_share": 0.004504211886709466,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 13391.546897119,
     "budget_revenue_sum": 1902466086.1737816,
     "cb_remittance_share": 7.039046317010533e-06,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1131050.7156699642,
     "budget_revenue_sum": 412633679.98948526,
     "cb_remittance_share": 0.002741052828501022,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 134764.2244414251,
     "budget_revenue_sum": 413344931.5464587,
     "cb_remittance_share": 0.0003260333299291418,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2022596.735280903,
     "budget_revenue_sum": 598784814.6185224,
     "cb_remittance_share": 0.003377835719781023,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5961.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 403.20673161999997,
     "budget_revenue_sum": 88483.240260168,
     "cb_remittance_share": 0.004556871227075861,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 535.62778457288,
     "budget_revenue_sum": 44990.002973381,
     "cb_remittance_share": 0.011905484533748355,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 355.816391467,
     "budget_revenue_sum": 160753.316207698,
     "cb_remittance_share": 0.0022134311120977114,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 114292.473940859,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 8184.876825,
     "budget_revenue_sum": 120176.099299168,
     "cb_remittance_share": 0.06810735972237257,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 76436.450679281,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 37758.770355938,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 104.01683829,
     "budget_revenue_sum": 65048.565046639,
     "cb_remittance_share": 0.0015990643024242155,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 63582.907140078,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 549.48742639,
     "budget_revenue_sum": 54245.360694741,
     "cb_remittance_share": 0.010129666746658243,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 48754.908321298,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 75616.047741159,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 361.6989776359,
     "budget_revenue_sum": 75060.838355268,
     "cb_remittance_share": 0.004818744175544035,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 719.337091056,
     "budget_revenue_sum": 45149.891246981,
     "cb_remittance_share": 0.015932199861148043,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 345.50299500498,
     "budget_revenue_sum": 267099.640475698,
     "cb_remittance_share": 0.001293535979268439,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 556.40407596214,
     "budget_revenue_sum": 73536.205678259,
     "cb_remittance_share": 0.0075663963190671,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 70276.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 494.7652676562,
     "budget_revenue_sum": 615123.080796368,
     "cb_remittance_share": 0.0008043353974226639,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 539.7092614827,
     "budget_revenue_sum": 464949.276786481,
     "cb_remittance_share": 0.0011607917001461453,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 347.87291463272,
     "budget_revenue_sum": 1776349.310540298,
     "cb_remittance_share": 0.00019583587111417306,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5779.006815029,
     "budget_revenue_sum": 2693443.79491857,
     "cb_remittance_share": 0.002145582850450278,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3425.14958919,
     "budget_revenue_sum": 1821600.131490568,
     "cb_remittance_share": 0.0018802971793745367,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1797406.621929981,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 418032.82011613797,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5314.076176794,
     "budget_revenue_sum": 1617030.123701039,
     "cb_remittance_share": 0.0032863186027921403,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 243.483542,
     "budget_revenue_sum": 1206828.931659678,
     "cb_remittance_share": 0.00020175481015785062,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3582.5676695641,
     "budget_revenue_sum": 2416264.947292741,
     "cb_remittance_share": 0.00148268825965386,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 656.46690275,
     "budget_revenue_sum": 311037.865745798,
     "cb_remittance_share": 0.00211056908192172,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 381.55871207,
     "budget_revenue_sum": 969400.560369259,
     "cb_remittance_share": 0.000393602735204381,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 528.287707986,
     "budget_revenue_sum": 936824.250435668,
     "cb_remittance_share": 0.0005639133570040709,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1939.47370846417,
     "budget_revenue_sum": 339980.277274281,
     "cb_remittance_share": 0.0057046653529830745,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 408.4499024251,
     "budget_revenue_sum": 867583.932022698,
     "cb_remittance_share": 0.00047079007269398577,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 551.387414903,
     "budget_revenue_sum": 447521.228567459,
     "cb_remittance_share": 0.0012320921996661982,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 25166.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 494.7652676562,
     "budget_revenue_sum": 278422.312464368,
     "cb_remittance_share": 0.0017770316727741394,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 539.7092614827,
     "budget_revenue_sum": 221757.414759481,
     "cb_remittance_share": 0.002433782257373765,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 347.87291463272,
     "budget_revenue_sum": 503687.772160298,
     "cb_remittance_share": 0.0006906518955993433,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5206.523201589,
     "budget_revenue_sum": 595077.82299057,
     "cb_remittance_share": 0.008749314796211967,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3559.385196545,
     "budget_revenue_sum": 349063.827744568,
     "cb_remittance_share": 0.010196946557148357,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 421498.136639981,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 180466.110922138,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4745.243859464,
     "budget_revenue_sum": 632606.970961039,
     "cb_remittance_share": 0.007501093217887177,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 243.483542,
     "budget_revenue_sum": 530555.931849678,
     "cb_remittance_share": 0.0004589215337789984,
     "bank_failures": 0
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 420.4518585841,
     "budget_revenue_sum": 747045.786015741,
     "cb_remittance_share": 0.000562819396688546,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 275.331474174,
     "budget_revenue_sum": 179831.020776798,
     "cb_remittance_share": 0.001531056616287214,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 381.55871207,
     "budget_revenue_sum": 328608.731562259,
     "cb_remittance_share": 0.0011611338209304672,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 528.287707986,
     "budget_revenue_sum": 241037.85705866799,
     "cb_remittance_share": 0.0021917208957654157,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1939.47370846417,
     "budget_revenue_sum": 244203.113281281,
     "cb_remittance_share": 0.007942051525896075,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 408.4499024251,
     "budget_revenue_sum": 321483.415493698,
     "cb_remittance_share": 0.0012705162466867808,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 551.387414903,
     "budget_revenue_sum": 244936.214680459,
     "cb_remittance_share": 0.0022511469593107488,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.55% [2.20% to 2.78%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "19 [12 to 43]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 8]; 100.00% [95.49% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.47% [0.57% to 5.87%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.63% [-0.11% to 4.57%]; 3.25% [-4.15% to 6.38%]; -0.71% [-6.83% to 7.17%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.58% [-7.90% to 2.92%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "19.62% [15.47% to 22.86%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.82% [0.82% to 4.07%]; 0.04% [-0.96% to 1.34%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.29% [-5.20% to -2.23%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.26% [-0.72% to 3.84%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.45% [-6.73% to -0.71%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m757 [621 to 1,097])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,946,555 [2,837,928 to 6,826,646]",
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
   "value": "2,951,036 [962,837 to 4,773,068]",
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
   "value": "5,962 [2,858 to 12,638]",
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
   "value": "70,276 [17,351 to 97,369]",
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
   "value": "25,166 [12,750 to 54,390]",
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
