# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit fb6d93891 (2026-12-05T15:48Z), label HF1-282, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.282.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.66% [1.96% to 3.04%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (15/16 in band) | 2.72% [2.25% to 3.06%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.56% [0.84% to 3.73%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 24]; 0 [0 to 6] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 18 [12 to 38] | < 12 in every seed* | FAIL | 18 [13 to 31] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 8]; 100.00% [96.21% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 19]; 99.39% [91.74% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.27% [4.49% to 5.91%]; 0.72% [0.00% to 3.19%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.75% [2.03% to 3.12%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.52% [0.43% to 5.20%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.59% [0.78% to 5.59%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.43% [0.72% to 5.95%]; 1.79% [0.90% to 2.20%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.52% [0.43% to 5.20%]; longest spell 79 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.21% [1.09% to 7.77%]; 16.56% [5.54% to 26.82%]; 10.95% [6.12% to 16.65%]; 8.98% [4.53% to 16.11%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 4.82% [0.01% to 10.55%]; 5.62% [0.03% to 10.72%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 95.33% [15.34% to 206.57%]; 35.70% [-4.51% to 151.37%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 2.60% [0.41% to 6.80%]; 2.32% [-1.36% to 5.75%]; 0.52% [-5.52% to 31.12%]; 22.83% [-18.56% to 95.71%]; 8.90% [-18.53% to 107.71%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.05% [-0.58% to 2.85%]; 1.66% [-1.69% to 5.76%]; -0.32% [-6.36% to 3.89%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.24% [-0.18% to 6.24%]; 0.64% [-1.26% to 3.96%]; -1.47% [-10.30% to 3.80%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -0.35% [-5.35% to 2.44%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -1.54% [-9.77% to 3.79%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.08% [-1.59% to 8.05%]; 4.63% [1.39% to 9.95%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.45% [-6.75% to 7.06%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 50.25% [-8.16% to 113.13%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.54% [17.02% to 22.64%] | median ≥ 2.00%* | PASS | 20.52% [13.94% to 24.44%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.76% [0.69% to 4.06%]; 0.00% [-1.99% to 0.81%] | ≤ 3.00%; ≤ 1.00%* | PASS | 3.08% [0.39% to 4.98%]; 0.25% [-0.87% to 1.58%] | FAIL |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 21.53% [-0.75% to 27.19%]; 1.74% [0.20% to 5.12%]; -26.30% [-29.32% to -20.62%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -2.94% [-5.28% to -1.36%] | median ≤ -0.50%* | PASS | -3.38% [-4.79% to -0.12%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.43% [-0.53% to 3.89%] | median ≥ +0.50%* | FAIL | 0.62% [-4.44% to 3.33%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.73% [-7.03% to 0.21%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.40% [-6.65% to 1.24%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.96% [0.44% to 2.08%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -14.19% [-34.97% to -5.10%]; -14.63% [-32.86% to 35.00%]; -43.25% [-60.81% to -29.26%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m794 [667 to 1,503]) | ≥ baseline 16 - 2* | PASS | 16/16 (m758 [637 to 1,536]) | PASS |
| AUTO2 | T2 | info | final population | 4,884,910 [527,961 to 8,076,048] | ≥ 75.00% of baseline 5,244,328* | PASS | 5,244,328 [557,133 to 10,539,856] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.46%] (16/16 runs observed) | - | info | 0.04% [0.00% to 0.52%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 41 total; 14/16 runs with failures (16/16 runs observed) | - | info | 37 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 2,885,064 [259,203 to 4,560,912] | ≥ 75.00% of baseline 3,658,870* | PASS | 3,658,870 [125,726 to 6,742,844] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 104.51% [91.97% to 116.21%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.29%] (16/16 runs observed) | - | info | 0.09% [0.00% to 1.14%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 14/16 runs with failures (16/16 runs observed) | - | info | 33 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,424 [3,311 to 7,713] | ≥ 75.00% of baseline 5,840* | PASS | 5,840 [2,764 to 8,636] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 110.41% [79.94% to 145.97%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.00% [0.00% to 2.51%] (16/16 runs observed) | - | info | 0.29% [0.00% to 1.51%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 11/16 runs with failures (16/16 runs observed) | - | info | 22 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 51,169 [11,858 to 94,309] | ≥ 75.00% of baseline 77,594* | FAIL | 77,594 [6,003 to 125,178] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 103.66% [83.01% to 127.80%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.14% [0.00% to 1.19%] (16/16 runs observed) | - | info | 0.07% [0.00% to 2.25%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 22 total; 14/16 runs with failures (16/16 runs observed) | - | info | 32 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 24,701 [6,325 to 46,887] | ≥ 75.00% of baseline 29,562* | PASS | 29,562 [3,591 to 76,197] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 88.25% [67.36% to 113.09%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.19% [0.00% to 6.21%] (16/16 runs observed) | - | info | 0.34% [0.00% to 4.57%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 21 total; 13/16 runs with failures (16/16 runs observed) | - | info | 33 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) FAIL -> PASS
changed verdict SHOCK K2 (info) FAIL -> PASS
changed verdict HIGH R2 (info) PASS -> FAIL
changed verdict SHOCK T2 (info) PASS -> FAIL
time per run (median s): AUTO2 333.1, ZERO_SLACK 281.3, ZERO_HOT 38.5, SHOCK 93.7, HIGH 79.4; total 216.9 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 4884909.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 19352456.276080593,
     "budget_revenue_sum": 7490195395.843326,
     "cb_remittance_share": 0.002583705130952954,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 62592.948136589504,
     "budget_revenue_sum": 6025588860.737954,
     "cb_remittance_share": 1.0387855790234541e-05,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1658914.4410739236,
     "budget_revenue_sum": 1639542068.0524256,
     "cb_remittance_share": 0.0010118157218402513,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 266425.7622822023,
     "budget_revenue_sum": 5473727193.229848,
     "cb_remittance_share": 4.867355512560613e-05,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4496936.44677194,
     "budget_revenue_sum": 4629228577.1532955,
     "cb_remittance_share": 0.0009714224242384015,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 284435.640319999,
     "budget_revenue_sum": 10830545103.604767,
     "cb_remittance_share": 2.626235684345466e-05,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1626263.64801634,
     "budget_revenue_sum": 352156415.2610059,
     "cb_remittance_share": 0.0046180151135710844,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1283909.91832026,
     "budget_revenue_sum": 5605974728.098211,
     "cb_remittance_share": 0.00022902527759981854,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 50221.641788494,
     "budget_revenue_sum": 5369789632.40567,
     "cb_remittance_share": 9.352627426112904e-06,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 51002.464392394,
     "budget_revenue_sum": 6733823205.515796,
     "cb_remittance_share": 7.574072385894683e-06,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2417161.8813566808,
     "budget_revenue_sum": 6636767272.109258,
     "cb_remittance_share": 0.00036420772075505863,
     "bank_failures": 10
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 541597.2354931,
     "budget_revenue_sum": 3609440652.1406593,
     "cb_remittance_share": 0.000150050184416218,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 87890.379658,
     "budget_revenue_sum": 9647776604.567211,
     "cb_remittance_share": 9.109910320310808e-06,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1124020.434402918,
     "budget_revenue_sum": 2294692649.352196,
     "cb_remittance_share": 0.0004898348520531649,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3447201.058303,
     "budget_revenue_sum": 3585272583.7855186,
     "cb_remittance_share": 0.0009614892529770399,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6962154.589598907,
     "budget_revenue_sum": 3828304507.534977,
     "cb_remittance_share": 0.0018186000031856918,
     "bank_failures": 11
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 2885064.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 660734.055980592,
     "budget_revenue_sum": 3050032633.073325,
     "cb_remittance_share": 0.00021663179889154564,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 271990.4805774895,
     "budget_revenue_sum": 1631182779.6579537,
     "cb_remittance_share": 0.00016674433053696396,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 943780.7775623236,
     "budget_revenue_sum": 588307363.4954257,
     "cb_remittance_share": 0.0016042307748025694,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 175667.2192441023,
     "budget_revenue_sum": 2095987623.4598477,
     "cb_remittance_share": 8.381119109574147e-05,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4496936.44677194,
     "budget_revenue_sum": 1635852802.613295,
     "cb_remittance_share": 0.0027489859965322237,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 284435.640319999,
     "budget_revenue_sum": 4112675086.264767,
     "cb_remittance_share": 6.916073707595765e-05,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 267440.21281434,
     "budget_revenue_sum": 92241707.41170585,
     "cb_remittance_share": 0.0028993415269370952,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 636518.92116126,
     "budget_revenue_sum": 1394650878.0582118,
     "cb_remittance_share": 0.00045640018672450303,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 50221.641788494,
     "budget_revenue_sum": 1628029113.4856696,
     "cb_remittance_share": 3.084812266100551e-05,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 51002.464392394,
     "budget_revenue_sum": 1959425250.6657958,
     "cb_remittance_share": 2.6029298323609845e-05,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2417161.8813566808,
     "budget_revenue_sum": 1993544087.3792577,
     "cb_remittance_share": 0.0012124948209870378,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 880342.15575357,
     "budget_revenue_sum": 960293169.1636592,
     "cb_remittance_share": 0.0009167431197290299,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 87890.379658,
     "budget_revenue_sum": 3022714733.167211,
     "cb_remittance_share": 2.9076637200860883e-05,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 324139.075493018,
     "budget_revenue_sum": 768846847.172196,
     "cb_remittance_share": 0.0004215912137575843,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2134066.322012,
     "budget_revenue_sum": 995638849.5855187,
     "cb_remittance_share": 0.0021434140731856786,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1998194.2716859074,
     "budget_revenue_sum": 813290814.9169772,
     "cb_remittance_share": 0.002456924675695358,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5424.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 49002.605636758,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 476.5063284636,
     "budget_revenue_sum": 59835.444790861,
     "cb_remittance_share": 0.007963613041218329,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 63503.339030388,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 234.486829428,
     "budget_revenue_sum": 71705.274005289,
     "cb_remittance_share": 0.0032701475962661295,
     "bank_failures": 3
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 59898.881313958,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 64215.097496861,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 67598.955256558,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1763.868629474,
     "budget_revenue_sum": 70405.016142549,
     "cb_remittance_share": 0.025053167034330286,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 564.09583685,
     "budget_revenue_sum": 69493.755869308,
     "cb_remittance_share": 0.008117216141128638,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 68677.392255931,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 607.313111731,
     "budget_revenue_sum": 62979.376845388,
     "cb_remittance_share": 0.009643047329952643,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 145360.032801089,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 149.076752566,
     "budget_revenue_sum": 83224.083252858,
     "cb_remittance_share": 0.0017912693866877836,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 124619.413065561,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 81570.365969888,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 593.54978765083,
     "budget_revenue_sum": 96965.506320389,
     "cb_remittance_share": 0.006121246721382033,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 51169.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 14243.067687938,
     "budget_revenue_sum": 1196101.011951208,
     "cb_remittance_share": 0.011907913751116373,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1927.0245687894999,
     "budget_revenue_sum": 885334.996697761,
     "cb_remittance_share": 0.002176604986787114,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2318.06320692364,
     "budget_revenue_sum": 1126229.510141688,
     "cb_remittance_share": 0.002058251169987555,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 220.7319960023,
     "budget_revenue_sum": 855915.142858789,
     "cb_remittance_share": 0.0002578900465121423,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 65.55747773998,
     "budget_revenue_sum": 1590255.254755158,
     "cb_remittance_share": 4.1224499993916696e-05,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1377.319720999,
     "budget_revenue_sum": 1753979.364327061,
     "cb_remittance_share": 0.0007852542333229948,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1500.08899934,
     "budget_revenue_sum": 202361.480304858,
     "cb_remittance_share": 0.007412917700938502,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 384.667304433,
     "budget_revenue_sum": 1078410.576504749,
     "cb_remittance_share": 0.00035669837890476777,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2394.839672494,
     "budget_revenue_sum": 1359497.144439708,
     "cb_remittance_share": 0.0017615628560080495,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 15632.37449625,
     "budget_revenue_sum": 2884636.534815731,
     "cb_remittance_share": 0.005419183424870748,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 865.097180681,
     "budget_revenue_sum": 881940.704527788,
     "cb_remittance_share": 0.0009809017502420342,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 469883.782994189,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 771445.040029158,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2826.59785044,
     "budget_revenue_sum": 1456750.036790361,
     "cb_remittance_share": 0.001940345137500602,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 550194.749865688,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2271.4642506126,
     "budget_revenue_sum": 331809.714892189,
     "cb_remittance_share": 0.006845683380158535,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 24701.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 23868.521051594,
     "budget_revenue_sum": 384591.957553208,
     "cb_remittance_share": 0.06206193494904742,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1927.0245687894999,
     "budget_revenue_sum": 284803.405600761,
     "cb_remittance_share": 0.0067661570433986086,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2318.06320692364,
     "budget_revenue_sum": 435318.461942688,
     "cb_remittance_share": 0.005324982534806496,
     "bank_failures": 3
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 220.7319960023,
     "budget_revenue_sum": 328279.942937789,
     "cb_remittance_share": 0.0006723895283609515,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 65.55747773998,
     "budget_revenue_sum": 702563.259555158,
     "cb_remittance_share": 9.331185035421441e-05,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1377.319720999,
     "budget_revenue_sum": 512215.284722061,
     "cb_remittance_share": 0.0026889469371191516,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1500.08899934,
     "budget_revenue_sum": 148675.459717858,
     "cb_remittance_share": 0.01008968798338828,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 380.43465224,
     "budget_revenue_sum": 321514.641078749,
     "cb_remittance_share": 0.0011832576300835384,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2394.839672494,
     "budget_revenue_sum": 307667.319855708,
     "cb_remittance_share": 0.007783861066612953,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 287.965270135,
     "budget_revenue_sum": 554899.3536537309,
     "cb_remittance_share": 0.0005189504515348499,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 865.097180681,
     "budget_revenue_sum": 276849.840331788,
     "cb_remittance_share": 0.0031247884399869356,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 223811.63596018899,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 370883.002219158,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 371.093595939,
     "budget_revenue_sum": 378753.573228061,
     "cb_remittance_share": 0.0009797758283208362,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 191619.256691688,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4099.7004815006,
     "budget_revenue_sum": 212495.689531189,
     "cb_remittance_share": 0.01929309950025536,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.66% [1.96% to 3.04%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "18 [12 to 38]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 8]; 100.00% [96.21% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.52% [0.43% to 5.20%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.05% [-0.58% to 2.85%]; 1.66% [-1.69% to 5.76%]; -0.32% [-6.36% to 3.89%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-0.35% [-5.35% to 2.44%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.54% [17.02% to 22.64%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.76% [0.69% to 4.06%]; 0.00% [-1.99% to 0.81%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-2.94% [-5.28% to -1.36%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.43% [-0.53% to 3.89%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.73% [-7.03% to 0.21%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m794 [667 to 1,503])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "4,884,910 [527,961 to 8,076,048]",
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
   "value": "2,885,064 [259,203 to 4,560,912]",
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
   "value": "5,424 [3,311 to 7,713]",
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
   "value": "51,169 [11,858 to 94,309]",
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
   "value": "24,701 [6,325 to 46,887]",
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
