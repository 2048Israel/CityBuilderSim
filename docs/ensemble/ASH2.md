# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit ff494d898 (2026-11-29T18:52Z), label ASH2-6, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.225.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.76% [2.36% to 3.18%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (13/16 in band) | 2.99% [2.22% to 3.34%] | FAIL |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.56% [0.44% to 5.46%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 20]; 0 [0 to 7] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 23 [12 to 37] | < 12 in every seed* | FAIL | 12 [7 to 33] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 22]; 99.88% [91.42% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 13]; 98.89% [91.66% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.51% [4.66% to 6.00%]; 1.13% [0.00% to 4.49%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.84% [2.46% to 3.25%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.90% [0.45% to 4.89%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.76% [1.13% to 5.85%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.15% [0.74% to 6.17%]; 1.94% [1.14% to 2.70%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.90% [0.45% to 4.89%]; longest spell 83 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.54% [0.42% to 7.85%]; 16.35% [8.90% to 28.80%]; 9.37% [7.96% to 13.87%]; 11.33% [3.64% to 17.47%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.65% [0.01% to 12.79%]; 10.86% [0.31% to 12.32%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 121.20% [16.09% to 221.26%]; 46.68% [-4.77% to 130.72%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 5.35% [0.86% to 10.22%]; 5.82% [0.82% to 10.26%]; 13.93% [-9.08% to 64.41%]; 64.60% [8.16% to 138.05%]; 34.89% [5.26% to 126.56%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.36% [-0.99% to 5.19%]; 4.19% [0.33% to 7.05%]; 0.32% [-5.53% to 7.20%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.32% [-0.69% to 3.88%]; 3.22% [-1.99% to 9.04%]; 0.91% [-4.69% to 10.97%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.97% [-6.74% to 1.37%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (16/16 below) | 1.19% [-8.19% to 4.63%] | FAIL |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.20% [0.02% to 8.86%]; 6.10% [2.74% to 9.83%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.54% [-11.49% to 4.45%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 94.86% [2.38% to 232.35%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.27% [15.14% to 22.35%] | median ≥ 2.00%* | PASS | 18.57% [15.73% to 19.87%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.84% [0.68% to 5.64%]; -0.26% [-3.21% to 1.76%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.39% [1.35% to 3.91%]; -0.06% [-1.61% to 0.72%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.81% [4.40% to 29.71%]; 1.86% [-0.19% to 65.13%]; -27.59% [-31.04% to -16.47%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.88% [-5.33% to -1.72%] | median ≤ -0.50%* | PASS | -2.64% [-4.47% to -1.21%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.31% [-1.45% to 4.14%] | median ≥ +0.50%* | FAIL | 0.43% [-0.32% to 2.07%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.69% [-5.70% to 0.20%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -1.90% [-4.29% to -0.39%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.07% [0.00% to 2.35%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -20.41% [-39.21% to -10.49%]; -10.40% [-39.30% to 12.50%]; -40.88% [-58.49% to -23.60%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m598 [482 to 1,234]) | ≥ baseline 16 - 2* | PASS | 16/16 (m538 [450 to 731]) | PASS |
| AUTO2 | T2 | info | final population | 6,772,330 [1,799,442 to 12,220,232] | ≥ 75.00% of baseline 7,360,622* | PASS | 7,360,622 [4,695,390 to 12,706,385] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.72%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.42%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 102 total; 16/16 runs with failures (16/16 runs observed) | - | info | 84 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,199,684 [780,478 to 9,290,432] | ≥ 75.00% of baseline 5,998,940* | PASS | 5,998,940 [3,505,766 to 8,122,052] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.55% [95.90% to 140.43%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.09% [0.00% to 0.44%] (16/16 runs observed) | - | info | 0.08% [0.02% to 0.83%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 71 total; 15/16 runs with failures (16/16 runs observed) | - | info | 60 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 17,064 [11,176 to 24,058] | ≥ 75.00% of baseline 15,555* | PASS | 15,555 [9,548 to 21,763] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 134.09% [62.25% to 379.43%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.35% [0.00% to 7.05%] (16/16 runs observed) | - | info | 0.15% [0.00% to 3.72%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 24 total; 13/16 runs with failures (16/16 runs observed) | - | info | 22 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 170,916 [6,293 to 1,175,339] | ≥ 75.00% of baseline 245,108* | FAIL | 245,108 [58,095 to 775,621] | FAIL |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 95.79% [65.72% to 115.79%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.40% [0.00% to 9.14%] (16/16 runs observed) | - | info | 0.70% [0.01% to 7.19%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 64 total; 15/16 runs with failures (16/16 runs observed) | - | info | 54 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 71,440 [5,637 to 624,459] | ≥ 75.00% of baseline 114,255* | FAIL | 114,255 [23,546 to 312,328] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 83.14% [63.94% to 151.78%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 19.97%] (16/16 runs observed) | - | info | 0.12% [0.00% to 2.68%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 57 total; 15/16 runs with failures (16/16 runs observed) | - | info | 53 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 21/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) FAIL -> PASS
changed verdict ZERO_HOT H2 (info) FAIL -> PASS
changed verdict HIGH T2 (info) PASS -> FAIL
time per run (median s): AUTO2 400.2, ZERO_SLACK 354.8, ZERO_HOT 33.6, SHOCK 97.6, HIGH 71.4; total 247.5 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6772330.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 273999.807542998,
     "budget_revenue_sum": 8650424571.172173,
     "cb_remittance_share": 3.167472362641153e-05,
     "bank_failures": 10
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2196830.06572846,
     "budget_revenue_sum": 8814597079.776232,
     "cb_remittance_share": 0.0002492263736897012,
     "bank_failures": 14
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8592573.83804117,
     "budget_revenue_sum": 19939901633.390152,
     "cb_remittance_share": 0.0004309235820728707,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 945.3512514828,
     "budget_revenue_sum": 7104135050.386323,
     "cb_remittance_share": 1.3307056309851426e-07,
     "bank_failures": 9
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 535505.334901566,
     "budget_revenue_sum": 14741458103.218407,
     "cb_remittance_share": 3.6326483523678884e-05,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 763240.1522039192,
     "budget_revenue_sum": 1319519786.8008552,
     "cb_remittance_share": 0.0005784226654564818,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 34671603.1204974,
     "budget_revenue_sum": 4804496422.842663,
     "cb_remittance_share": 0.007216490568221373,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9229354.640598202,
     "budget_revenue_sum": 16954771848.753675,
     "cb_remittance_share": 0.0005443514500182814,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1878541.268379379,
     "budget_revenue_sum": 9549424302.04745,
     "cb_remittance_share": 0.00019671775061629732,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6070178.144768738,
     "budget_revenue_sum": 11140598127.431402,
     "cb_remittance_share": 0.000544870039771221,
     "bank_failures": 6
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9584423.355061118,
     "budget_revenue_sum": 14924606603.798126,
     "cb_remittance_share": 0.0006421893460576711,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 312106.7380294601,
     "budget_revenue_sum": 6158473359.985067,
     "cb_remittance_share": 5.06792381464839e-05,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 17151444.275771167,
     "budget_revenue_sum": 3316430512.167568,
     "cb_remittance_share": 0.005171657965648509,
     "bank_failures": 8
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3821368.6362864086,
     "budget_revenue_sum": 7890491781.290902,
     "cb_remittance_share": 0.0004843004393398182,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2408537.098679073,
     "budget_revenue_sum": 29736731670.381577,
     "cb_remittance_share": 8.0995353671568e-05,
     "bank_failures": 7
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 805.884480637,
     "budget_revenue_sum": 4414035302.808509,
     "cb_remittance_share": 1.8257318425256853e-07,
     "bank_failures": 14
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5199683.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 273999.807542998,
     "budget_revenue_sum": 3106904572.632172,
     "cb_remittance_share": 8.819060937905317e-05,
     "bank_failures": 7
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2196830.06572846,
     "budget_revenue_sum": 2937695891.546232,
     "cb_remittance_share": 0.0007478071750211614,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8592573.83804117,
     "budget_revenue_sum": 8234695279.170151,
     "cb_remittance_share": 0.0010434598423789015,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 945.3512514828,
     "budget_revenue_sum": 3321717182.576323,
     "cb_remittance_share": 2.8459715247328367e-07,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 535505.334901566,
     "budget_revenue_sum": 4282727492.578406,
     "cb_remittance_share": 0.00012503838636232406,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2007988.7466140094,
     "budget_revenue_sum": 669257626.0725551,
     "cb_remittance_share": 0.003000322549027362,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4588775.213137647,
     "budget_revenue_sum": 1052130354.4726624,
     "cb_remittance_share": 0.004361413197167555,
     "bank_failures": 5
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9229354.640598202,
     "budget_revenue_sum": 5965308685.293675,
     "cb_remittance_share": 0.00154717134141799,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1878541.268379379,
     "budget_revenue_sum": 3061352946.5674486,
     "cb_remittance_share": 0.0006136310648158682,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6070178.144768738,
     "budget_revenue_sum": 4005677141.651403,
     "cb_remittance_share": 0.0015153937599339852,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9584423.355061118,
     "budget_revenue_sum": 5547885307.438126,
     "cb_remittance_share": 0.0017275813799198679,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 312081.2287117601,
     "budget_revenue_sum": 2631858437.025068,
     "cb_remittance_share": 0.00011857827317814342,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1027223.311495166,
     "budget_revenue_sum": 491633207.9165681,
     "cb_remittance_share": 0.0020894099400817724,
     "bank_failures": 7
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3821368.6362864086,
     "budget_revenue_sum": 2815275430.2209024,
     "cb_remittance_share": 0.001357369369712633,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2408537.098679073,
     "budget_revenue_sum": 11061354616.681578,
     "cb_remittance_share": 0.00021774341228033404,
     "bank_failures": 7
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 805.884480637,
     "budget_revenue_sum": 1972033190.231509,
     "cb_remittance_share": 4.0865665173839815e-07,
     "bank_failures": 14
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 17064.0,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 6889.29629918,
     "budget_revenue_sum": 97670.325892708,
     "cb_remittance_share": 0.07053622721345244,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 115.4407673929,
     "budget_revenue_sum": 138859.520204491,
     "cb_remittance_share": 0.0008313493178062011,
     "bank_failures": 2
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2352.3843824963,
     "budget_revenue_sum": 666517.131704599,
     "cb_remittance_share": 0.003529368219658724,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1410.7550191397,
     "budget_revenue_sum": 151145.29649546,
     "cb_remittance_share": 0.009333767254755924,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4667.31334326,
     "budget_revenue_sum": 580949.648906638,
     "cb_remittance_share": 0.008033937798299735,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1408.26655687,
     "budget_revenue_sum": 173633.540639841,
     "cb_remittance_share": 0.008110567530216375,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 310495.674320709,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 735.73015006447,
     "budget_revenue_sum": 169469.15882027,
     "cb_remittance_share": 0.0043413807868412585,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 141292.451171808,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 267.3066144419,
     "budget_revenue_sum": 253753.528348001,
     "cb_remittance_share": 0.001053410434062269,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 154.829271513,
     "budget_revenue_sum": 218396.032228249,
     "cb_remittance_share": 0.0007089381154653286,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 316895.71682944,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1430.328007217,
     "budget_revenue_sum": 183631.269912778,
     "cb_remittance_share": 0.007789130946468887,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 540.7599605806,
     "budget_revenue_sum": 217722.201979751,
     "cb_remittance_share": 0.002483715283344841,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1704.2068306,
     "budget_revenue_sum": 485133.045359679,
     "cb_remittance_share": 0.0035128648664543073,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 606.0770606338,
     "budget_revenue_sum": 163113.56128699,
     "cb_remittance_share": 0.0037156754830914287,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 170916.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 380.775105998,
     "budget_revenue_sum": 2772047.497766908,
     "cb_remittance_share": 0.00013736240317120934,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 32913.5677793598,
     "budget_revenue_sum": 5607132.171662291,
     "cb_remittance_share": 0.005869946841221373,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5968053.10992885,
     "budget_revenue_sum": 76646848.78065068,
     "cb_remittance_share": 0.07786429846592038,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 945.3512514828,
     "budget_revenue_sum": 2718432.48912316,
     "cb_remittance_share": 0.0003477560157426335,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 391.504579576,
     "budget_revenue_sum": 13824404.563555839,
     "cb_remittance_share": 2.831981498921783e-05,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 26134.26483146,
     "budget_revenue_sum": 285818.313359581,
     "cb_remittance_share": 0.09143663512764882,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2215.164956647,
     "budget_revenue_sum": 500058.757993409,
     "cb_remittance_share": 0.004429809339878008,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1468811.603004933,
     "budget_revenue_sum": 29092972.21098497,
     "cb_remittance_share": 0.050486818340627876,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 200926.426355116,
     "budget_revenue_sum": 15609597.958439108,
     "cb_remittance_share": 0.012871979591664497,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 845.56788170794,
     "budget_revenue_sum": 18701034.0775638,
     "cb_remittance_share": 4.521503346825048e-05,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 71439.8358903169,
     "budget_revenue_sum": 20227489.210295748,
     "cb_remittance_share": 0.0035318192558448716,
     "bank_failures": 7
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 28699.8225263291,
     "budget_revenue_sum": 6182486.72541059,
     "cb_remittance_share": 0.0046421163200189635,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7610.8472697257,
     "budget_revenue_sum": 383609.109111078,
     "cb_remittance_share": 0.019840110907068945,
     "bank_failures": 6
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3366.010661408838,
     "budget_revenue_sum": 2413401.721132551,
     "cb_remittance_share": 0.0013947162761735543,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 508888.156435714,
     "budget_revenue_sum": 139910653.57357728,
     "cb_remittance_share": 0.0036372366466581904,
     "bank_failures": 7
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 805.884480637,
     "budget_revenue_sum": 1593175.77043689,
     "cb_remittance_share": 0.0005058352603592545,
     "bank_failures": 13
    }
   }
  },
  "HIGH": {
   "final_pop_median": 71440.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 380.775105998,
     "budget_revenue_sum": 804425.845581908,
     "cb_remittance_share": 0.0004733501640820028,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2056.7317111598,
     "budget_revenue_sum": 970974.035972291,
     "cb_remittance_share": 0.002118214941865339,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 46.02766785,
     "budget_revenue_sum": 10500206.068750668,
     "cb_remittance_share": 4.3835013854615185e-06,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 945.3512514828,
     "budget_revenue_sum": 819673.47991316,
     "cb_remittance_share": 0.0011533266290169042,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 344.982714766,
     "budget_revenue_sum": 3026440.462995838,
     "cb_remittance_share": 0.00011398959238884404,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 44584.87903733,
     "budget_revenue_sum": 223224.645436781,
     "cb_remittance_share": 0.19973098826113622,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2215.164956647,
     "budget_revenue_sum": 395184.997821409,
     "cb_remittance_share": 0.005605387271426917,
     "bank_failures": 4
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1267.159672433,
     "budget_revenue_sum": 7916968.68798497,
     "cb_remittance_share": 0.0001600561682599654,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 9265.404340086001,
     "budget_revenue_sum": 3158840.087549108,
     "cb_remittance_share": 0.0029331666318300003,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 845.56788170794,
     "budget_revenue_sum": 6511335.985902801,
     "cb_remittance_share": 0.0001298608893072965,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 395.8333323169,
     "budget_revenue_sum": 3090072.119425749,
     "cb_remittance_share": 0.0001280984122760412,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 27091.7956163191,
     "budget_revenue_sum": 2218942.82130759,
     "cb_remittance_share": 0.012209325700584887,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 7604.148042959,
     "budget_revenue_sum": 286385.240645078,
     "cb_remittance_share": 0.026552164580237386,
     "bank_failures": 6
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3366.010661408838,
     "budget_revenue_sum": 709328.747552551,
     "cb_remittance_share": 0.00474534646033004,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 31059.24557754,
     "budget_revenue_sum": 34066086.62957728,
     "cb_remittance_share": 0.0009117350611846727,
     "bank_failures": 7
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 805.884480637,
     "budget_revenue_sum": 996103.56791989,
     "cb_remittance_share": 0.0008090368377255044,
     "bank_failures": 10
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.76% [2.36% to 3.18%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "23 [12 to 37]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 22]; 99.88% [91.42% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.90% [0.45% to 4.89%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.36% [-0.99% to 5.19%]; 4.19% [0.33% to 7.05%]; 0.32% [-5.53% to 7.20%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.97% [-6.74% to 1.37%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.27% [15.14% to 22.35%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.84% [0.68% to 5.64%]; -0.26% [-3.21% to 1.76%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.88% [-5.33% to -1.72%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.31% [-1.45% to 4.14%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.69% [-5.70% to 0.20%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m598 [482 to 1,234])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,772,330 [1,799,442 to 12,220,232]",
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
   "value": "5,199,684 [780,478 to 9,290,432]",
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
   "value": "17,064 [11,176 to 24,058]",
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
   "value": "170,916 [6,293 to 1,175,339]",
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
   "value": "71,440 [5,637 to 624,459]",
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
