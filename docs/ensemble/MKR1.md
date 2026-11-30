# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit c0b10ccb4 (2026-11-30T02:42Z), label MKR1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.227.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.83% [2.04% to 3.08%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (13/16 in band) | 2.83% [2.39% to 3.35%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.65% [1.15% to 5.88%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [1 to 27]; 0 [0 to 12] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 20 [12 to 31] | < 12 in every seed* | FAIL | 22 [7 to 35] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 3]; 100.00% [95.97% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 11]; 98.41% [93.91% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.48% [4.76% to 6.21%]; 0.37% [0.00% to 7.78%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.93% [2.15% to 3.16%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.87% [0.95% to 5.84%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 3.02% [1.87% to 5.71%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.54% [1.51% to 7.24%]; 1.80% [1.34% to 2.62%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.87% [0.95% to 5.84%]; longest spell 100 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.16% [-0.51% to 9.23%]; 15.68% [7.55% to 30.14%]; 9.23% [6.07% to 14.76%]; 10.38% [3.82% to 18.50%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.40% [3.91% to 11.74%]; 10.68% [6.40% to 11.71%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 98.69% [35.70% to 286.54%]; 47.89% [4.51% to 237.93%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 5.08% [0.45% to 11.11%]; 4.83% [1.17% to 10.59%]; 18.42% [-9.98% to 47.42%]; 62.90% [5.98% to 145.43%]; 50.14% [2.07% to 121.24%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.79% [-1.09% to 4.09%]; 2.46% [-0.14% to 6.39%]; -0.22% [-5.12% to 7.64%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.86% [-1.10% to 4.26%]; 2.56% [0.91% to 6.48%]; -0.23% [-5.18% to 7.31%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.49% [-7.55% to 1.42%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (15/16 below) | -1.63% [-6.32% to 3.32%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.65% [-0.40% to 9.51%]; 6.00% [2.70% to 8.69%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.88% [-11.33% to 3.50%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 90.89% [-0.27% to 217.09%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.88% [10.19% to 21.43%] | median ≥ 2.00%* | PASS | 17.17% [10.96% to 20.77%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 3.09% [0.72% to 4.09%]; -0.11% [-1.89% to 1.37%] | ≤ 3.00%; ≤ 1.00%* | FAIL | 2.92% [1.25% to 4.29%]; 0.05% [-1.73% to 0.91%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.54% [3.60% to 28.76%]; 1.63% [-0.04% to 28.12%]; -26.94% [-32.62% to -21.06%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.34% [-4.26% to -0.05%] | median ≤ -0.50%* | PASS | -2.84% [-4.17% to -0.27%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.63% [-1.09% to 3.85%] | median ≥ +0.50%* | PASS | 0.35% [-0.59% to 1.25%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.92% [-5.76% to 2.58%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (2 above +1 pt) | -2.77% [-4.80% to -0.91%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.10% [0.71% to 5.81%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -20.39% [-44.59% to -0.74%]; -0.56% [-29.05% to 37.86%]; -36.04% [-55.29% to -17.48%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m574 [482 to 804]) | ≥ baseline 16 - 2* | PASS | 16/16 (m586 [511 to 877]) | PASS |
| AUTO2 | T2 | info | final population | 6,978,388 [5,206,325 to 11,117,364] | ≥ 75.00% of baseline 7,837,372* | PASS | 7,837,372 [5,221,175 to 8,628,172] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.01% [0.00% to 0.23%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.39%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 55 total; 16/16 runs with failures (16/16 runs observed) | - | info | 47 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,063,351 [3,517,631 to 5,917,824] | ≥ 75.00% of baseline 5,227,002* | PASS | 5,227,002 [3,352,781 to 7,604,757] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 105.12% [85.29% to 139.74%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.53%] (16/16 runs observed) | - | info | 0.06% [0.00% to 1.07%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 28 total; 15/16 runs with failures (16/16 runs observed) | - | info | 26 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 17,402 [8,408 to 40,903] | ≥ 75.00% of baseline 16,483* | PASS | 16,483 [8,733 to 32,503] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 139.90% [51.99% to 222.14%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 2/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 2 | PASS | 2/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 12.45%] (16/16 runs observed) | - | info | 0.52% [0.00% to 2.12%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 24 total; 11/16 runs with failures (16/16 runs observed) | - | info | 23 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 165,664 [57,997 to 608,820] | ≥ 75.00% of baseline 204,140* | PASS | 204,140 [34,342 to 505,628] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 100.97% [87.77% to 133.28%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.73% [0.00% to 7.64%] (16/16 runs observed) | - | info | 0.19% [0.00% to 6.17%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 15/16 runs with failures (16/16 runs observed) | - | info | 25 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 71,205 [31,219 to 353,639] | ≥ 75.00% of baseline 86,758* | PASS | 86,758 [19,842 to 220,566] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 83.86% [62.08% to 118.38%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.17% [0.00% to 3.30%] (16/16 runs observed) | - | info | 0.09% [0.00% to 1.80%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 15/16 runs with failures (16/16 runs observed) | - | info | 25 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 24/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict SHOCK K2 (info) PASS -> FAIL
changed verdict HIGH R2 (info) FAIL -> PASS
changed verdict AUTO2 F1 (hard) FAIL -> PASS
changed verdict ZERO_SLACK F1 (hard) FAIL -> PASS
changed verdict ZERO_HOT F1 (hard) FAIL -> PASS
changed verdict SHOCK F1 (hard) FAIL -> PASS
changed verdict HIGH F1 (hard) FAIL -> PASS
read by name (docs/queue/MKR1-notes.md 6): SHOCK K2 3.09% for at most 3.00%; F1's two are WM1's line, ZERO_HOT seed 15 at m82 and seed 3 first at m204, the baseline's own two seeds
time per run (median s): AUTO2 440.5, ZERO_SLACK 384.4, ZERO_HOT 40.0, SHOCK 104.0, HIGH 76.2; total 279.6 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6978388.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 498081.1647565917,
     "budget_revenue_sum": 10701724924.48894,
     "cb_remittance_share": 4.654213860578907e-05,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 187603.3585446898,
     "budget_revenue_sum": 17242845786.43687,
     "cb_remittance_share": 1.0880069384617336e-05,
     "bank_failures": 9
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3821691.96874494,
     "budget_revenue_sum": 21567056786.11464,
     "cb_remittance_share": 0.00017720044077620422,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 730119.584328791,
     "budget_revenue_sum": 7564760905.699648,
     "cb_remittance_share": 9.651588377085182e-05,
     "bank_failures": 9
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2045860.16786265,
     "budget_revenue_sum": 6179151621.239306,
     "cb_remittance_share": 0.00033109078612515535,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1054701.029577687,
     "budget_revenue_sum": 10679541370.675217,
     "cb_remittance_share": 9.875901904118971e-05,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6386414.047751,
     "budget_revenue_sum": 11197178447.488441,
     "cb_remittance_share": 0.0005703592273447683,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3256547.865243223,
     "budget_revenue_sum": 5919752281.816768,
     "cb_remittance_share": 0.0005501155639985311,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 155990.040459975,
     "budget_revenue_sum": 6803819239.194505,
     "cb_remittance_share": 2.2926834910805545e-05,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 29697443.91257545,
     "budget_revenue_sum": 12745998999.785683,
     "cb_remittance_share": 0.002329942432372292,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 122025.18998435201,
     "budget_revenue_sum": 12390227991.761847,
     "cb_remittance_share": 9.848502389583588e-06,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3333976.8417774867,
     "budget_revenue_sum": 6120814917.767851,
     "cb_remittance_share": 0.0005446949281376616,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1201609.143759285,
     "budget_revenue_sum": 10060330412.567663,
     "cb_remittance_share": 0.00011944032596168007,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 201652.9321204101,
     "budget_revenue_sum": 10829906768.535782,
     "cb_remittance_share": 1.8620006287244693e-05,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1265890.552078286,
     "budget_revenue_sum": 24175298193.502796,
     "cb_remittance_share": 5.2362975709581894e-05,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6194836.582052855,
     "budget_revenue_sum": 4895910112.604701,
     "cb_remittance_share": 0.0012653084798481123,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5063351.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2273007.3681685915,
     "budget_revenue_sum": 4150865861.8489394,
     "cb_remittance_share": 0.0005475983671407092,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 187603.3585446898,
     "budget_revenue_sum": 5003033142.01687,
     "cb_remittance_share": 3.749792440292758e-05,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3821691.96874494,
     "budget_revenue_sum": 6525504942.43464,
     "cb_remittance_share": 0.0005856545972240245,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 772599.696778791,
     "budget_revenue_sum": 3929811309.0296483,
     "cb_remittance_share": 0.0001965996929683532,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2045860.16786265,
     "budget_revenue_sum": 2845924020.849307,
     "cb_remittance_share": 0.0007188737833036405,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1054701.029577687,
     "budget_revenue_sum": 4474337721.475217,
     "cb_remittance_share": 0.000235722266675468,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6386414.047751,
     "budget_revenue_sum": 3574534988.5584407,
     "cb_remittance_share": 0.0017866419179537953,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3256547.865243223,
     "budget_revenue_sum": 1956482096.8667674,
     "cb_remittance_share": 0.0016644915230548045,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 155990.040459975,
     "budget_revenue_sum": 2590994505.4045043,
     "cb_remittance_share": 6.020469751464098e-05,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 29697443.91257545,
     "budget_revenue_sum": 5597417529.875682,
     "cb_remittance_share": 0.0053055616726942695,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 122025.18998435201,
     "budget_revenue_sum": 4551384069.311848,
     "cb_remittance_share": 2.6810567538590907e-05,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3333976.8417774867,
     "budget_revenue_sum": 2887632775.8278513,
     "cb_remittance_share": 0.0011545709238674484,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1077266.275068685,
     "budget_revenue_sum": 3494612603.887664,
     "cb_remittance_share": 0.0003082648628549713,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 339577.7171314101,
     "budget_revenue_sum": 4241115581.2357826,
     "cb_remittance_share": 8.006801763050829e-05,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1265890.552078286,
     "budget_revenue_sum": 8024399369.762797,
     "cb_remittance_share": 0.00015775517814434328,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4305560.304604855,
     "budget_revenue_sum": 1713577763.5347006,
     "cb_remittance_share": 0.002512614481950043,
     "bank_failures": 2
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 17402.0,
   "runs_with_findings": 2,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5260.255535026,
     "budget_revenue_sum": 42260.283221608,
     "cb_remittance_share": 0.1244727941703995,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 45.3554097847,
     "budget_revenue_sum": 316792.807427291,
     "cb_remittance_share": 0.00014317057938605438,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 247.2206113489,
     "budget_revenue_sum": 526247.387078899,
     "cb_remittance_share": 0.0004697802163373684,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1286.760565733,
     "budget_revenue_sum": 165493.31284376,
     "cb_remittance_share": 0.007775302479731089,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 325193.459869038,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2539.906596665,
     "budget_revenue_sum": 189166.919437841,
     "cb_remittance_share": 0.013426801071841722,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 6295.50359778,
     "budget_revenue_sum": 354041.757918809,
     "cb_remittance_share": 0.01778181092193007,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 16807.1918825463,
     "budget_revenue_sum": 288858.84666297,
     "cb_remittance_share": 0.05818479190341821,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 172053.541040108,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 66.117647683,
     "budget_revenue_sum": 229373.428360201,
     "cb_remittance_share": 0.00028825330011273526,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 179758.829715649,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 274886.46362744,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 145.376935588,
     "budget_revenue_sum": 195727.284905078,
     "cb_remittance_share": 0.0007427525276228277,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 215551.162112651,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 17281.50532966,
     "budget_revenue_sum": 583500.3868046791,
     "cb_remittance_share": 0.02961695608171861,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 871.6751594132,
     "budget_revenue_sum": 144318.75317349,
     "cb_remittance_share": 0.0060399299484338856,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 165664.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3513.0427155917,
     "budget_revenue_sum": 1999428.953529508,
     "cb_remittance_share": 0.0017570230286954047,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 319369.4290262398,
     "budget_revenue_sum": 11779039.62451989,
     "cb_remittance_share": 0.027113367405728308,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1373148.980743533,
     "budget_revenue_sum": 80879935.0764396,
     "cb_remittance_share": 0.016977622193264253,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2011.651294691,
     "budget_revenue_sum": 4557866.72146826,
     "cb_remittance_share": 0.0004413580777199584,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 123977.05370629,
     "budget_revenue_sum": 10639013.118359858,
     "cb_remittance_share": 0.011653059576770469,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2939735.610349947,
     "budget_revenue_sum": 38457487.59851694,
     "cb_remittance_share": 0.0764411768402498,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 23210.66317324,
     "budget_revenue_sum": 6117842.032100609,
     "cb_remittance_share": 0.003793929796070664,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 84859.987948023,
     "budget_revenue_sum": 7654503.37200737,
     "cb_remittance_share": 0.011086282652687464,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 155653.168779245,
     "budget_revenue_sum": 5901442.738474408,
     "cb_remittance_share": 0.026375443374967517,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 479953.78110695,
     "budget_revenue_sum": 49546823.564622104,
     "cb_remittance_share": 0.009686872872505418,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 128.514982752,
     "budget_revenue_sum": 3832301.561903249,
     "cb_remittance_share": 3.353467379226158e-05,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 63853.5068399706,
     "budget_revenue_sum": 13152861.58715134,
     "cb_remittance_share": 0.004854723545661523,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2645.090233685,
     "budget_revenue_sum": 1679428.816783878,
     "cb_remittance_share": 0.0015749939546413003,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 24078.2310890151,
     "budget_revenue_sum": 6919865.935942651,
     "cb_remittance_share": 0.003479580574523814,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 879511.453581736,
     "budget_revenue_sum": 15329920.672737679,
     "cb_remittance_share": 0.05737221166094066,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 794.519063055,
     "budget_revenue_sum": 1524754.21245069,
     "cb_remittance_share": 0.000521080090526849,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 71205.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3513.0427155917,
     "budget_revenue_sum": 601802.210019508,
     "cb_remittance_share": 0.0058375370796292375,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8958.0914832398,
     "budget_revenue_sum": 2881694.219739891,
     "cb_remittance_share": 0.003108619721647073,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 501682.7339292,
     "budget_revenue_sum": 22016952.740239598,
     "cb_remittance_share": 0.022786202062027066,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2011.651294691,
     "budget_revenue_sum": 822681.86588826,
     "cb_remittance_share": 0.0024452359752928244,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 123922.08541079,
     "budget_revenue_sum": 3756117.921179858,
     "cb_remittance_share": 0.032992064682533725,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 9381.149697627001,
     "budget_revenue_sum": 6936948.304696941,
     "cb_remittance_share": 0.0013523453376861861,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1556949.106360609,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2154.542465023,
     "budget_revenue_sum": 1641974.68292737,
     "cb_remittance_share": 0.0013121654599337709,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 93.230897245,
     "budget_revenue_sum": 1006538.467634408,
     "cb_remittance_share": 9.2625269915529e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1035.74763685,
     "budget_revenue_sum": 8562544.864222102,
     "cb_remittance_share": 0.00012096259386362894,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 128.514982752,
     "budget_revenue_sum": 1125082.860233249,
     "cb_remittance_share": 0.000114227126991657,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2382.4409915066,
     "budget_revenue_sum": 2862443.75242134,
     "cb_remittance_share": 0.0008323101508951204,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2645.090233685,
     "budget_revenue_sum": 677990.801553878,
     "cb_remittance_share": 0.0039013659589816753,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3162.9297881751,
     "budget_revenue_sum": 1754519.802712651,
     "cb_remittance_share": 0.0018027324532244753,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 14338.366831736,
     "budget_revenue_sum": 1768869.150527679,
     "cb_remittance_share": 0.008105951097320376,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 794.519063055,
     "budget_revenue_sum": 510412.39050069,
     "cb_remittance_share": 0.001556621817655357,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.83% [2.04% to 3.08%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "20 [12 to 31]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 3]; 100.00% [95.97% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.87% [0.95% to 5.84%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.79% [-1.09% to 4.09%]; 2.46% [-0.14% to 6.39%]; -0.22% [-5.12% to 7.64%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.49% [-7.55% to 1.42%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.88% [10.19% to 21.43%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "3.09% [0.72% to 4.09%]; -0.11% [-1.89% to 1.37%]",
   "verdict": "FAIL"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.34% [-4.26% to -0.05%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.63% [-1.09% to 3.85%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.92% [-5.76% to 2.58%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m574 [482 to 804])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,978,388 [5,206,325 to 11,117,364]",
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
   "value": "5,063,351 [3,517,631 to 5,917,824]",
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
   "value": "17,402 [8,408 to 40,903]",
   "verdict": "PASS"
  },
  "ZERO_HOT/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "ZERO_HOT/F1": {
   "class": "hard",
   "value": "2/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "PASS"
  },
  "SHOCK/T2": {
   "class": "info",
   "value": "165,664 [57,997 to 608,820]",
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
   "value": "71,205 [31,219 to 353,639]",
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
