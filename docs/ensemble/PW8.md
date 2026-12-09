# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 3f3df21ba (2026-12-09T11:55Z), label PW8f, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.303.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.68% [2.39% to 3.04%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (13/16 in band) | 2.54% [2.08% to 2.98%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.66% [1.35% to 4.23%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 4 [0 to 15]; 0 [0 to 5] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [12 to 34] | < 12 in every seed* | FAIL | 23 [13 to 39] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 6]; 100.00% [93.83% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 16]; 100.00% [95.20% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.21% [4.90% to 6.12%]; 1.30% [0.00% to 3.38%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.76% [2.47% to 3.12%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.89% [-0.67% to 6.33%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.71% [-0.02% to 5.10%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.77% [-0.48% to 7.98%]; 1.91% [1.20% to 2.65%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.89% [-0.67% to 6.33%]; longest spell 107 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.41% [-1.54% to 9.75%]; 15.95% [6.96% to 24.32%]; 10.25% [5.47% to 14.87%]; 11.04% [5.96% to 20.46%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 5.50% [0.00% to 11.14%]; 6.21% [0.00% to 11.81%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 107.42% [-9.19% to 345.35%]; 57.66% [-39.91% to 204.29%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.62% [0.58% to 8.54%]; 2.03% [-1.66% to 8.29%]; 15.59% [-1.72% to 77.52%]; 35.16% [-15.37% to 194.05%]; 19.46% [-15.38% to 223.78%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.49% [-0.18% to 6.05%]; 1.26% [-1.79% to 5.42%]; -1.36% [-6.25% to 6.35%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.48% [-1.41% to 5.32%]; 0.59% [-2.78% to 6.20%]; -4.10% [-7.52% to 6.53%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.19% [-4.92% to 3.57%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (14/16 below) | -1.14% [-4.43% to 3.77%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.27% [-0.19% to 9.92%]; 5.89% [2.22% to 12.48%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -4.17% [-10.02% to 0.28%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 51.49% [-15.66% to 242.38%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.40% [17.81% to 22.48%] | median ≥ 2.00%* | PASS | 20.89% [16.63% to 23.49%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.59% [-0.77% to 3.60%]; -0.27% [-1.29% to 0.58%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.51% [-1.21% to 5.22%]; -0.21% [-0.68% to 1.07%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 17.04% [0.88% to 49.06%]; 1.21% [0.25% to 4.67%]; -26.60% [-29.63% to -2.33%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.87% [-4.77% to -2.58%] | median ≤ -0.50%* | PASS | -3.33% [-5.48% to 0.04%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.16% [-0.26% to 4.88%] | median ≥ +0.50%* | FAIL | 0.56% [-3.68% to 5.89%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.55% [-4.73% to -1.69%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.80% [-4.95% to 2.53%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.69% [0.44% to 2.00%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -19.91% [-34.39% to -14.44%]; -23.80% [-40.11% to 3.06%]; -46.10% [-49.46% to -39.55%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m808 [629 to 1,182]) | ≥ baseline 15 - 2* | PASS | 15/16 (m734 [684 to 1,145]) | PASS |
| AUTO2 | T2 | info | final population | 4,401,560 [2,328,868 to 9,510,002] | ≥ 75.00% of baseline 5,140,877* | PASS | 5,140,877 [17,570 to 7,098,691] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 0.47%] (16/16 runs observed) | - | info | 0.03% [0.00% to 35.56%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 47 total; 16/16 runs with failures (16/16 runs observed) | - | info | 96 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,692,049 [948,662 to 6,446,208] | ≥ 75.00% of baseline 3,085,387* | PASS | 3,085,387 [10,396 to 5,571,254] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 102.21% [63.46% to 160.71%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.11% [0.00% to 0.62%] (16/16 runs observed) | - | info | 0.08% [0.00% to 23.60%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 30 total; 15/16 runs with failures (16/16 runs observed) | - | info | 58 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 6,036 [3,699 to 11,250] | ≥ 75.00% of baseline 4,002* | PASS | 4,002 [2,797 to 7,966] | FAIL |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 121.38% [60.87% to 191.51%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.18% [0.00% to 0.92%] (16/16 runs observed) | - | info | 0.44% [0.00% to 1.69%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 32 total; 16/16 runs with failures (16/16 runs observed) | - | info | 27 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 41,408 [19,107 to 185,204] | ≥ 75.00% of baseline 68,319* | FAIL | 68,319 [5,664 to 156,909] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 99.41% [82.10% to 124.59%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 0.38%] (16/16 runs observed) | - | info | 0.20% [0.00% to 6.21%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 33 total; 16/16 runs with failures (16/16 runs observed) | - | info | 35 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 21,759 [11,882 to 65,771] | ≥ 75.00% of baseline 26,790* | PASS | 26,790 [5,648 to 63,649] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 71.56% [58.62% to 109.55%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.22% [0.00% to 0.75%] (16/16 runs observed) | - | info | 0.35% [0.00% to 10.51%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 28 total; 15/16 runs with failures (16/16 runs observed) | - | info | 34 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) FAIL -> PASS
changed verdict ZERO_HOT H2 (info) VACUOUS -> PASS
changed verdict HIGH R2 (info) PASS -> FAIL
changed verdict ZERO_HOT T2 (info) FAIL -> PASS
changed verdict SHOCK T2 (info) PASS -> FAIL
time per run (median s): AUTO2 373.1, ZERO_SLACK 319.7, ZERO_HOT 43.0, SHOCK 83.2, HIGH 81.3; total 247.4 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4401560.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 506.3972790491,
     "budget_revenue_sum": 2326047393.353381,
     "cb_remittance_share": 2.1770720600797594e-07,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7492675.717183171,
     "budget_revenue_sum": 3241833020.8366475,
     "cb_remittance_share": 0.0023112466524415473,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 357069.2820508221,
     "budget_revenue_sum": 2723807656.681638,
     "cb_remittance_share": 0.0001310919591458351,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1416.408338315,
     "budget_revenue_sum": 5574691492.723398,
     "cb_remittance_share": 2.540783360234063e-07,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 22000638.81840669,
     "budget_revenue_sum": 10756622542.3803,
     "cb_remittance_share": 0.0020453110380814978,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 106501.29884315,
     "budget_revenue_sum": 8248182665.525294,
     "cb_remittance_share": 1.2912092658700516e-05,
     "bank_failures": 9
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9029781.085572306,
     "budget_revenue_sum": 1939395722.9079745,
     "cb_remittance_share": 0.004655976590498429,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5282878.261013,
     "budget_revenue_sum": 3385655322.4289694,
     "cb_remittance_share": 0.0015603709645265681,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3957750.6980419266,
     "budget_revenue_sum": 3975052167.1013165,
     "cb_remittance_share": 0.0009956474862889645,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 206532.843802508,
     "budget_revenue_sum": 10974453213.326094,
     "cb_remittance_share": 1.8819419955403213e-05,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4827915.811217987,
     "budget_revenue_sum": 5356724345.7674465,
     "cb_remittance_share": 0.0009012813614411032,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4720427.0357343005,
     "budget_revenue_sum": 3429984921.8274937,
     "cb_remittance_share": 0.0013762238445116138,
     "bank_failures": 12
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4013663.8564157165,
     "budget_revenue_sum": 5029809127.491543,
     "cb_remittance_share": 0.0007979753813078397,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3116.834247502,
     "budget_revenue_sum": 2004603422.9572184,
     "cb_remittance_share": 1.5548383345090787e-06,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5351424.735048875,
     "budget_revenue_sum": 14065778226.937216,
     "cb_remittance_share": 0.00038045706740921174,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2896343.564012814,
     "budget_revenue_sum": 3432856626.6086936,
     "cb_remittance_share": 0.0008437123594276354,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2692049.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 621084.654160049,
     "budget_revenue_sum": 787412322.3613809,
     "cb_remittance_share": 0.0007887667445912839,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7809330.503749971,
     "budget_revenue_sum": 1250809058.4306476,
     "cb_remittance_share": 0.006243423367550681,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 353686.8077124221,
     "budget_revenue_sum": 707128788.8856378,
     "cb_remittance_share": 0.0005001731131181862,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1416.408338315,
     "budget_revenue_sum": 2478071065.8733983,
     "cb_remittance_share": 5.715769647694852e-07,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 20937033.09716669,
     "budget_revenue_sum": 4962038189.1003,
     "cb_remittance_share": 0.00421944215245206,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 106501.29884315,
     "budget_revenue_sum": 3325639029.035294,
     "cb_remittance_share": 3.202431109128643e-05,
     "bank_failures": 6
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 466871.1958797758,
     "budget_revenue_sum": 417983520.7129745,
     "cb_remittance_share": 0.0011169607717629903,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1775001.19715,
     "budget_revenue_sum": 933308000.5889695,
     "cb_remittance_share": 0.0019018386170801867,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1824977.5804048267,
     "budget_revenue_sum": 1346192890.9883165,
     "cb_remittance_share": 0.0013556583106489348,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 206532.843802508,
     "budget_revenue_sum": 3388389002.5860944,
     "cb_remittance_share": 6.095310888002455e-05,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3624143.233926987,
     "budget_revenue_sum": 2218447598.1374464,
     "cb_remittance_share": 0.0016336393237188598,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1822250.896318339,
     "budget_revenue_sum": 1145976203.2174935,
     "cb_remittance_share": 0.0015901297873394812,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1097521.4882315167,
     "budget_revenue_sum": 1539768213.1505427,
     "cb_remittance_share": 0.0007127835727858426,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 366348.495565802,
     "budget_revenue_sum": 415578658.3812184,
     "cb_remittance_share": 0.0008815382796431847,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5565537.258800937,
     "budget_revenue_sum": 4917674091.447216,
     "cb_remittance_share": 0.001131741785914703,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2467971.954705514,
     "budget_revenue_sum": 1053175406.8096936,
     "cb_remittance_share": 0.002343362690343823,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 6036.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 399.390046393,
     "budget_revenue_sum": 103264.397196068,
     "cb_remittance_share": 0.0038676451636538243,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 592.9097234701,
     "budget_revenue_sum": 68163.376559881,
     "cb_remittance_share": 0.008698361985475196,
     "bank_failures": 4
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 160.22524115,
     "budget_revenue_sum": 210886.245392498,
     "cb_remittance_share": 0.0007597709412095199,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 67477.284821959,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66123.732702468,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66808.411993481,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 68188.584159618,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 67447.957363659,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 183.17704975007,
     "budget_revenue_sum": 88480.914745508,
     "cb_remittance_share": 0.0020702436257234733,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 188.32495810929998,
     "budget_revenue_sum": 121728.684645391,
     "cb_remittance_share": 0.0015470877604396305,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 199.1378998835,
     "budget_revenue_sum": 75786.031022598,
     "cb_remittance_share": 0.002627633314431267,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 89159.544813759,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 612.0705524909,
     "budget_revenue_sum": 209887.020819468,
     "cb_remittance_share": 0.0029161905776792446,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 541.244378674485,
     "budget_revenue_sum": 65811.769230481,
     "cb_remittance_share": 0.00822412746235373,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 521.2975934853,
     "budget_revenue_sum": 234338.771266098,
     "cb_remittance_share": 0.002224546926950268,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 525.635357095,
     "budget_revenue_sum": 56886.441189959,
     "cb_remittance_share": 0.00924008157479501,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 41407.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 504.4820119341,
     "budget_revenue_sum": 339522.313772968,
     "cb_remittance_share": 0.0014858581939078011,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 509.66339422880003,
     "budget_revenue_sum": 995222.929073681,
     "cb_remittance_share": 0.0005121097789649772,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 324.9859467221,
     "budget_revenue_sum": 566664.543601798,
     "cb_remittance_share": 0.0005735067605543916,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1416.408338315,
     "budget_revenue_sum": 1433151.269218159,
     "cb_remittance_share": 0.0009883174014754961,
     "bank_failures": 5
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3299962.884070168,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4059.25369285,
     "budget_revenue_sum": 1727321.545303881,
     "cb_remittance_share": 0.00235002782422648,
     "bank_failures": 6
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 74.6829197979,
     "budget_revenue_sum": 596792.932522518,
     "cb_remittance_share": 0.00012514042262905332,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 590055.326060459,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1490.1190097085,
     "budget_revenue_sum": 550903.890542608,
     "cb_remittance_share": 0.0027048620191097586,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 18786.130016594,
     "budget_revenue_sum": 4894450.337226191,
     "cb_remittance_share": 0.003838251227867311,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3386.9919275454,
     "budget_revenue_sum": 931157.780319198,
     "cb_remittance_share": 0.003637398515195083,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 583608.622102559,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 373.3597767167,
     "budget_revenue_sum": 481995.554538768,
     "cb_remittance_share": 0.0007746124900964617,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1466.912224014,
     "budget_revenue_sum": 511535.350480381,
     "cb_remittance_share": 0.0028676653971938166,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 418.368389775,
     "budget_revenue_sum": 1595148.427496398,
     "cb_remittance_share": 0.0002622755240599356,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 532.297853114,
     "budget_revenue_sum": 652472.180267559,
     "cb_remittance_share": 0.0008158169332150235,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 21759.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 504.4820119341,
     "budget_revenue_sum": 182364.259084968,
     "cb_remittance_share": 0.0027663425633147193,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 509.66339422880003,
     "budget_revenue_sum": 216541.632364681,
     "cb_remittance_share": 0.002353650836853711,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 324.9859467221,
     "budget_revenue_sum": 316248.810768798,
     "cb_remittance_share": 0.0010276274112527477,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1416.408338315,
     "budget_revenue_sum": 504935.475078159,
     "cb_remittance_share": 0.002805127403844529,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 740009.700390168,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4059.25369285,
     "budget_revenue_sum": 558055.576833881,
     "cb_remittance_share": 0.0072739237118283236,
     "bank_failures": 6
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 196.6842464369,
     "budget_revenue_sum": 222774.039058518,
     "cb_remittance_share": 0.000882886745996625,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 199710.133138459,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1490.1190097085,
     "budget_revenue_sum": 199975.954696608,
     "cb_remittance_share": 0.00745149091534141,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2057.787198876,
     "budget_revenue_sum": 847581.822077091,
     "cb_remittance_share": 0.002427833095609778,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 967.7669906094,
     "budget_revenue_sum": 241315.550864198,
     "cb_remittance_share": 0.004010379717111632,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 202968.248963559,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 373.3597767167,
     "budget_revenue_sum": 178266.339299768,
     "cb_remittance_share": 0.0020943930199232284,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1466.912224014,
     "budget_revenue_sum": 226820.235002381,
     "cb_remittance_share": 0.006467289939976481,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 418.368389775,
     "budget_revenue_sum": 596688.590386398,
     "cb_remittance_share": 0.0007011503094169723,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 532.297853114,
     "budget_revenue_sum": 305114.700801559,
     "cb_remittance_share": 0.0017445827805596186,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.68% [2.39% to 3.04%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [12 to 34]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 6]; 100.00% [93.83% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.89% [-0.67% to 6.33%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.49% [-0.18% to 6.05%]; 1.26% [-1.79% to 5.42%]; -1.36% [-6.25% to 6.35%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.19% [-4.92% to 3.57%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.40% [17.81% to 22.48%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.59% [-0.77% to 3.60%]; -0.27% [-1.29% to 0.58%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.87% [-4.77% to -2.58%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.16% [-0.26% to 4.88%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.55% [-4.73% to -1.69%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m808 [629 to 1,182])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,401,560 [2,328,868 to 9,510,002]",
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
   "value": "2,692,049 [948,662 to 6,446,208]",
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
   "value": "6,036 [3,699 to 11,250]",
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
   "value": "41,408 [19,107 to 185,204]",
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
   "value": "21,759 [11,882 to 65,771]",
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
