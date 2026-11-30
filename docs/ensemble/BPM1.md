# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 7a2453013 (2026-11-30T00:41Z), label BPM1, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.226.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.83% [2.39% to 3.35%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (12/16 in band) | 2.76% [2.36% to 3.18%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.84% [1.25% to 7.50%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [1 to 27]; 0 [0 to 12] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 22 [7 to 35] | < 12 in every seed* | FAIL | 23 [12 to 37] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 11]; 98.41% [93.91% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 22]; 99.88% [91.42% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.57% [5.00% to 6.40%]; 0.83% [0.00% to 6.67%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.94% [2.50% to 3.49%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.02% [1.87% to 5.71%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.90% [0.45% to 4.89%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.15% [2.00% to 7.08%]; 2.06% [0.95% to 2.60%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.02% [1.87% to 5.71%]; longest spell 77 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.88% [-0.03% to 9.92%]; 17.61% [11.71% to 27.61%]; 9.56% [5.51% to 13.93%]; 11.98% [7.12% to 16.35%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.13% [7.93% to 11.36%]; 10.78% [9.38% to 11.59%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 123.77% [49.84% to 270.25%]; 50.37% [30.21% to 136.10%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 5.08% [0.45% to 11.11%]; 4.87% [1.41% to 10.25%]; 19.19% [-10.06% to 50.15%]; 65.13% [6.02% to 147.43%]; 33.86% [-6.50% to 131.52%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.86% [-1.10% to 4.26%]; 2.56% [0.91% to 6.48%]; -0.23% [-5.18% to 7.31%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.36% [-0.99% to 5.19%]; 4.19% [0.33% to 7.05%]; 0.32% [-5.53% to 7.20%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.63% [-6.32% to 3.32%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (16/16 below) | -1.97% [-6.74% to 1.37%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.74% [0.74% to 8.25%]; 5.76% [2.85% to 8.90%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.15% [-10.68% to 3.60%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 86.92% [-6.43% to 253.98%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.17% [10.96% to 20.77%] | median ≥ 2.00%* | PASS | 18.27% [15.14% to 22.35%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.92% [1.25% to 4.29%]; 0.05% [-1.73% to 0.91%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.84% [0.68% to 5.64%]; -0.26% [-3.21% to 1.76%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.64% [-0.02% to 28.51%]; 1.61% [0.21% to 11.21%]; -24.76% [-32.13% to -20.38%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.84% [-4.17% to -0.27%] | median ≤ -0.50%* | PASS | -2.88% [-5.33% to -1.72%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.35% [-0.59% to 1.25%] | median ≥ +0.50%* | FAIL | 0.31% [-1.45% to 4.14%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.77% [-4.80% to -0.91%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.69% [-5.70% to 0.20%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.88% [0.76% to 2.15%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -28.89% [-45.09% to -0.32%]; -1.44% [-22.53% to 37.89%]; -38.10% [-51.95% to -12.52%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m586 [511 to 877]) | ≥ baseline 16 - 2* | PASS | 16/16 (m598 [482 to 1,234]) | PASS |
| AUTO2 | T2 | info | final population | 7,837,372 [5,221,175 to 8,628,172] | ≥ 75.00% of baseline 6,772,330* | PASS | 6,772,330 [1,799,442 to 12,220,232] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.02% [0.00% to 0.39%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.72%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 47 total; 14/16 runs with failures (16/16 runs observed) | - | info | 102 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,227,002 [3,352,781 to 7,604,757] | ≥ 75.00% of baseline 5,199,684* | PASS | 5,199,684 [780,478 to 9,290,432] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 106.64% [96.22% to 153.13%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.06% [0.00% to 1.07%] (16/16 runs observed) | - | info | 0.09% [0.00% to 0.44%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 26 total; 14/16 runs with failures (16/16 runs observed) | - | info | 71 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 16,483 [8,733 to 32,503] | ≥ 75.00% of baseline 17,064* | PASS | 17,064 [11,176 to 24,058] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 116.17% [87.03% to 251.67%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 2/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 1 | FAIL | 1/16 ['the window lent beyond eligible collateral after haircuts'] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.52% [0.00% to 2.12%] (16/16 runs observed) | - | info | 0.35% [0.00% to 7.05%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 12/16 runs with failures (16/16 runs observed) | - | info | 24 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 204,140 [34,342 to 505,628] | ≥ 75.00% of baseline 170,916* | PASS | 170,916 [6,293 to 1,175,339] | FAIL |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 93.44% [81.38% to 107.31%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.19% [0.00% to 6.17%] (16/16 runs observed) | - | info | 0.40% [0.00% to 9.14%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 14/16 runs with failures (16/16 runs observed) | - | info | 64 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 86,758 [19,842 to 220,566] | ≥ 75.00% of baseline 71,440* | PASS | 71,440 [5,637 to 624,459] | FAIL |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 78.93% [59.86% to 100.89%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 0 | FAIL | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.09% [0.00% to 1.80%] (16/16 runs observed) | - | info | 0.10% [0.00% to 19.97%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 14/16 runs with failures (16/16 runs observed) | - | info | 57 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 19/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict FAIL (hard criteria passed 5/10)
changed verdict AUTO2 A3 (info) FAIL -> PASS
changed verdict AUTO2 F1 (hard) PASS -> FAIL
changed verdict ZERO_SLACK F1 (hard) PASS -> FAIL
changed verdict ZERO_HOT F1 (hard) PASS -> FAIL
changed verdict SHOCK T2 (info) FAIL -> PASS
changed verdict SHOCK F1 (hard) PASS -> FAIL
changed verdict HIGH T2 (info) FAIL -> PASS
changed verdict HIGH F1 (hard) PASS -> FAIL
time per run (median s): AUTO2 443.8, ZERO_SLACK 395.4, ZERO_HOT 28.8, SHOCK 96.8, HIGH 72.0; total 275.1 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7837372.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1667988.0401698994,
     "budget_revenue_sum": 7874532694.698618,
     "cb_remittance_share": 0.00021182057460918807,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 339136.362654012,
     "budget_revenue_sum": 10748704123.037521,
     "cb_remittance_share": 3.155137203257336e-05,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6379047.5587394005,
     "budget_revenue_sum": 19233380930.961098,
     "cb_remittance_share": 0.00033166543009974264,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2452979.866154118,
     "budget_revenue_sum": 11235483010.393406,
     "cb_remittance_share": 0.00021832438034795514,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3428045.670444981,
     "budget_revenue_sum": 13485337982.415668,
     "cb_remittance_share": 0.00025420539514211756,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2079897.8934754943,
     "budget_revenue_sum": 9608060291.549871,
     "cb_remittance_share": 0.00021647427580202944,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1701416.85441223,
     "budget_revenue_sum": 11914140303.456158,
     "cb_remittance_share": 0.00014280651487028973,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11491368.42223682,
     "budget_revenue_sum": 14057120355.213442,
     "cb_remittance_share": 0.0008174767044642222,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3773891.883857041,
     "budget_revenue_sum": 20370280318.398006,
     "cb_remittance_share": 0.00018526460239472216,
     "bank_failures": 17
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 30013553.58215065,
     "budget_revenue_sum": 17393965082.51301,
     "cb_remittance_share": 0.0017255153405088023,
     "bank_failures": 5
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8148662.542297067,
     "budget_revenue_sum": 15278721200.601576,
     "cb_remittance_share": 0.0005333340686900044,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 162599.721556625,
     "budget_revenue_sum": 8899855075.690126,
     "cb_remittance_share": 1.8269929136347926e-05,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 23360758.660321824,
     "budget_revenue_sum": 18736131243.195683,
     "cb_remittance_share": 0.0012468293671248512,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 13010353.61638291,
     "budget_revenue_sum": 8424373810.558734,
     "cb_remittance_share": 0.0015443704076944346,
     "bank_failures": 3
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 874851.783127453,
     "budget_revenue_sum": 15168946911.192097,
     "cb_remittance_share": 5.767386412842947e-05,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 17862001.3666533,
     "budget_revenue_sum": 4619215313.801962,
     "cb_remittance_share": 0.00386689083604365,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5227002.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1667988.0401698994,
     "budget_revenue_sum": 3313050783.3286176,
     "cb_remittance_share": 0.0005034598469070475,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 339136.362654012,
     "budget_revenue_sum": 3601314628.6075206,
     "cb_remittance_share": 9.417015663114722e-05,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6379047.5587394005,
     "budget_revenue_sum": 7154099798.761097,
     "cb_remittance_share": 0.0008916632054593486,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2452979.866154118,
     "budget_revenue_sum": 4432864191.0434065,
     "cb_remittance_share": 0.0005533622868732047,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3428045.670444981,
     "budget_revenue_sum": 5571825914.895668,
     "cb_remittance_share": 0.0006152463703649598,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2079897.8934754943,
     "budget_revenue_sum": 4301517765.059873,
     "cb_remittance_share": 0.00048352651484319614,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1701416.85441223,
     "budget_revenue_sum": 3810364946.496158,
     "cb_remittance_share": 0.0004465233326211383,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 11491368.42223682,
     "budget_revenue_sum": 4210176640.7434425,
     "cb_remittance_share": 0.0027294266732256745,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3773891.883857041,
     "budget_revenue_sum": 5997802891.388005,
     "cb_remittance_share": 0.0006292123886358145,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 30013553.58215065,
     "budget_revenue_sum": 7150770015.283009,
     "cb_remittance_share": 0.004197247781428304,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8317041.926187067,
     "budget_revenue_sum": 5301752080.221577,
     "cb_remittance_share": 0.0015687345994947904,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 162599.721556625,
     "budget_revenue_sum": 3875411116.3301263,
     "cb_remittance_share": 4.195676708245629e-05,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 25068274.895204827,
     "budget_revenue_sum": 7773426549.665684,
     "cb_remittance_share": 0.003224868046933942,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 13010353.61638291,
     "budget_revenue_sum": 3664429773.988734,
     "cb_remittance_share": 0.003550444248852703,
     "bank_failures": 2
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 874851.783127453,
     "budget_revenue_sum": 6111263256.672097,
     "cb_remittance_share": 0.0001431540004715581,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 18341201.7338323,
     "budget_revenue_sum": 1721825488.8719616,
     "cb_remittance_share": 0.010652183889929735,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 16483.0,
   "runs_with_findings": 2,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 909.0498702895001,
     "budget_revenue_sum": 126088.186287608,
     "cb_remittance_share": 0.007209635549963033,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 45.3704972969,
     "budget_revenue_sum": 291479.776944291,
     "cb_remittance_share": 0.00015565572943872336,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 264.699751492,
     "budget_revenue_sum": 521940.390988899,
     "cb_remittance_share": 0.0005071455592668049,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1367.613089422,
     "budget_revenue_sum": 159969.65135876,
     "cb_remittance_share": 0.00854920341330799,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1772.26381806,
     "budget_revenue_sum": 335115.174196838,
     "cb_remittance_share": 0.005288521542802529,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3012.7651224341,
     "budget_revenue_sum": 169931.162547541,
     "cb_remittance_share": 0.01772932684781245,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4673.70320308,
     "budget_revenue_sum": 309703.636334809,
     "cb_remittance_share": 0.015090889013739039,
     "bank_failures": 3
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2438.3206913948,
     "budget_revenue_sum": 272227.23096387,
     "cb_remittance_share": 0.00895693161467162,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 226147.227662808,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 66.213488803,
     "budget_revenue_sum": 233858.498128201,
     "cb_remittance_share": 0.00028313484150873936,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 181319.319448649,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 249144.19672644,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3002.4068925,
     "budget_revenue_sum": 141517.693971978,
     "cb_remittance_share": 0.021215770326885826,
     "bank_failures": 3
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 214563.300443651,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4118.67556484,
     "budget_revenue_sum": 476311.937683679,
     "cb_remittance_share": 0.008647013100005973,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 737.03736442825,
     "budget_revenue_sum": 142397.49289719,
     "cb_remittance_share": 0.005175915315871368,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 204140.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1539.2861518994,
     "budget_revenue_sum": 2945475.120997608,
     "cb_remittance_share": 0.0005225934997468444,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2469.892656362,
     "budget_revenue_sum": 10882936.37612069,
     "cb_remittance_share": 0.00022695094145560124,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1823764.3029601001,
     "budget_revenue_sum": 33842325.9939372,
     "cb_remittance_share": 0.05389004004295758,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 72928.028453618,
     "budget_revenue_sum": 7961567.25310626,
     "cb_remittance_share": 0.009160009095591653,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1222923.357218781,
     "budget_revenue_sum": 19824024.702081926,
     "cb_remittance_share": 0.06168895446797689,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2490.4143666944,
     "budget_revenue_sum": 8962269.806422312,
     "cb_remittance_share": 0.0002778776381971656,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 896.82673581,
     "budget_revenue_sum": 8192980.416367909,
     "cb_remittance_share": 0.00010946281941774479,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 63041.65873952,
     "budget_revenue_sum": 9179965.72914267,
     "cb_remittance_share": 0.0068673087241914515,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 67876.246318641,
     "budget_revenue_sum": 23589666.196785606,
     "cb_remittance_share": 0.002877372055730488,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 55395.7894382,
     "budget_revenue_sum": 21606959.3164088,
     "cb_remittance_share": 0.002563793851184383,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 130.874253867,
     "budget_revenue_sum": 4443650.605006349,
     "cb_remittance_share": 2.9451967650101282e-05,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 94054.978609835,
     "budget_revenue_sum": 15096724.79658634,
     "cb_remittance_share": 0.006230157857226267,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2067.8651408255,
     "budget_revenue_sum": 1819452.693394178,
     "cb_remittance_share": 0.0011365314131734363,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 806.57375056,
     "budget_revenue_sum": 6379363.649423851,
     "cb_remittance_share": 0.00012643482875174318,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 105487.104549183,
     "budget_revenue_sum": 39304553.70849748,
     "cb_remittance_share": 0.00268383926533116,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 794.519063299,
     "budget_revenue_sum": 774758.53722269,
     "cb_remittance_share": 0.0010255053995882981,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 86758.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1539.2861518994,
     "budget_revenue_sum": 849597.282597608,
     "cb_remittance_share": 0.001811783280653979,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2469.892656362,
     "budget_revenue_sum": 2947281.304320691,
     "cb_remittance_share": 0.0008380240639877695,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 291.4610128,
     "budget_revenue_sum": 4862467.518947199,
     "cb_remittance_share": 5.994096858524741e-05,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5291.386656318,
     "budget_revenue_sum": 1412306.07046626,
     "cb_remittance_share": 0.0037466288412759544,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 69307.029054781,
     "budget_revenue_sum": 3845721.871907928,
     "cb_remittance_share": 0.018021851647944735,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2490.4143666944,
     "budget_revenue_sum": 2177408.198942311,
     "cb_remittance_share": 0.001143751717249955,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1370633.773297909,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2045.49630732,
     "budget_revenue_sum": 1643267.14429267,
     "cb_remittance_share": 0.0012447740554080548,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2717.379661341,
     "budget_revenue_sum": 4814528.160645608,
     "cb_remittance_share": 0.0005644124555243251,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4528.4478372,
     "budget_revenue_sum": 4666323.533248801,
     "cb_remittance_share": 0.0009704530354429136,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 130.874253867,
     "budget_revenue_sum": 1448786.632346349,
     "cb_remittance_share": 9.033369783033241e-05,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 238.123738735,
     "budget_revenue_sum": 2621144.33521634,
     "cb_remittance_share": 9.084724390629411e-05,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2067.8651408255,
     "budget_revenue_sum": 742111.372284178,
     "cb_remittance_share": 0.0027864620029480545,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 85.58694679,
     "budget_revenue_sum": 1367238.381313851,
     "cb_remittance_share": 6.259840855824645e-05,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1109.452081183,
     "budget_revenue_sum": 7668265.769297479,
     "cb_remittance_share": 0.00014468096367043908,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 794.519063299,
     "budget_revenue_sum": 361529.00184469,
     "cb_remittance_share": 0.0021976634218693167,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.83% [2.39% to 3.35%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "22 [7 to 35]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 11]; 98.41% [93.91% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.02% [1.87% to 5.71%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.86% [-1.10% to 4.26%]; 2.56% [0.91% to 6.48%]; -0.23% [-5.18% to 7.31%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.63% [-6.32% to 3.32%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.17% [10.96% to 20.77%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.92% [1.25% to 4.29%]; 0.05% [-1.73% to 0.91%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.84% [-4.17% to -0.27%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.35% [-0.59% to 1.25%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.77% [-4.80% to -0.91%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m586 [511 to 877])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,837,372 [5,221,175 to 8,628,172]",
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
   "value": "5,227,002 [3,352,781 to 7,604,757]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "ZERO_SLACK/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "ZERO_HOT/T2": {
   "class": "info",
   "value": "16,483 [8,733 to 32,503]",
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
   "verdict": "FAIL"
  },
  "SHOCK/T2": {
   "class": "info",
   "value": "204,140 [34,342 to 505,628]",
   "verdict": "PASS"
  },
  "SHOCK/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "SHOCK/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "HIGH/T2": {
   "class": "info",
   "value": "86,758 [19,842 to 220,566]",
   "verdict": "PASS"
  },
  "HIGH/M1": {
   "class": "hard",
   "value": "0 (0)",
   "verdict": "PASS"
  },
  "HIGH/F1": {
   "class": "hard",
   "value": "1/16 ['the window lent beyond eligible collateral after haircuts']",
   "verdict": "FAIL"
  },
  "ALL/pairing": {
   "class": "info",
   "value": "64/64",
   "verdict": "PASS"
  }
 }
}
```
