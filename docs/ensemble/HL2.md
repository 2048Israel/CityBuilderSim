# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 1538f9a49 (2026-12-11T15:38Z), label HL2, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.309.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.69% [2.15% to 3.07%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (15/16 in band) | 2.68% [2.02% to 3.01%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.82% [1.10% to 4.84%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 4 [0 to 18]; 0 [0 to 4] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 20 [13 to 36] | < 12 in every seed* | FAIL | 24 [12 to 43] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 8]; 99.07% [92.85% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 13]; 99.99% [93.70% to 100.00%] | FAIL |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.40% [5.00% to 6.09%]; 0.28% [0.00% to 3.75%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.80% [2.24% to 3.16%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.82% [1.62% to 5.06%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 3.02% [0.97% to 4.76%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.74% [1.79% to 7.65%]; 1.84% [1.17% to 3.59%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.82% [1.62% to 5.06%]; longest spell 83 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.31% [1.53% to 8.92%]; 16.12% [6.73% to 26.48%]; 9.69% [5.82% to 13.24%]; 11.01% [6.90% to 18.84%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 9.77% [6.11% to 13.72%]; 9.86% [7.96% to 13.47%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 106.97% [42.75% to 312.72%]; 64.64% [4.26% to 147.50%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.62% [0.25% to 6.79%]; 2.15% [-1.27% to 5.89%]; 2.29% [-2.91% to 64.69%]; 14.76% [-33.36% to 142.46%]; 6.80% [-55.97% to 125.18%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.23% [-0.31% to 5.18%]; 1.55% [-4.35% to 5.32%]; -0.61% [-6.97% to 4.36%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 1.62% [-0.11% to 4.57%]; 3.03% [-4.15% to 6.33%]; -0.67% [-6.83% to 7.17%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -2.22% [-6.90% to 2.65%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -1.51% [-6.78% to 2.99%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 4.08% [1.82% to 9.01%]; 7.10% [2.28% to 11.74%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -1.99% [-11.95% to -0.20%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 37.14% [-29.02% to 186.26%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.78% [13.61% to 22.95%] | median ≥ 2.00%* | PASS | 19.42% [16.08% to 23.28%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.85% [0.41% to 3.27%]; -0.09% [-0.82% to 1.51%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.08% [-1.32% to 4.32%]; -0.05% [-2.28% to 0.59%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 24.30% [-0.10% to 47.57%]; 1.51% [0.34% to 7.28%]; -26.84% [-29.62% to -20.74%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.17% [-5.36% to -1.73%] | median ≤ -0.50%* | PASS | -3.43% [-5.50% to -2.47%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.18% [-4.18% to 6.03%] | median ≥ +0.50%* | FAIL | 0.20% [-4.03% to 6.36%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.94% [-6.01% to -0.92%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -3.12% [-4.77% to -0.47%] | PASS |
| HIGH | info | info | deposit rate in the window | 0.68% [0.50% to 2.45%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -19.12% [-42.09% to -11.59%]; -20.98% [-37.25% to -4.33%]; -43.45% [-61.47% to -28.76%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m781 [623 to 1,207]) | ≥ baseline 16 - 2* | PASS | 16/16 (m824 [648 to 1,554]) | PASS |
| AUTO2 | T2 | info | final population | 6,628,887 [4,756,295 to 8,896,020] | ≥ 75.00% of baseline 4,993,938* | PASS | 4,993,938 [694,073 to 8,922,673] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.29%] (16/16 runs observed) | - | info | 0.02% [0.00% to 0.29%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 31 total; 13/16 runs with failures (16/16 runs observed) | - | info | 33 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,499,552 [2,166,168 to 6,252,129] | ≥ 75.00% of baseline 2,754,018* | PASS | 2,754,018 [241,010 to 4,607,879] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 100.74% [69.12% to 123.04%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.11% [0.00% to 0.46%] (16/16 runs observed) | - | info | 0.05% [0.00% to 0.86%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 12/16 runs with failures (16/16 runs observed) | - | info | 25 total; 14/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 5,591 [4,014 to 9,415] | ≥ 75.00% of baseline 5,714* | PASS | 5,714 [2,937 to 12,766] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 97.63% [65.04% to 221.17%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.00% to 0.78%] (16/16 runs observed) | - | info | 0.07% [0.00% to 1.57%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 10/16 runs with failures (16/16 runs observed) | - | info | 22 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 55,907 [22,167 to 271,640] | ≥ 75.00% of baseline 40,680* | PASS | 40,680 [12,538 to 109,640] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 99.78% [77.44% to 176.43%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.20%] (16/16 runs observed) | - | info | 0.08% [0.00% to 3.29%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 18 total; 11/16 runs with failures (16/16 runs observed) | - | info | 21 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 22,732 [13,635 to 91,248] | ≥ 75.00% of baseline 22,504* | PASS | 22,504 [11,275 to 43,246] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 70.88% [56.51% to 152.62%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 0.53%] (16/16 runs observed) | - | info | 0.14% [0.00% to 1.04%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 17 total; 11/16 runs with failures (16/16 runs observed) | - | info | 21 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) FAIL -> PASS
changed verdict ZERO_HOT H2 (info) PASS -> VACUOUS
time per run (median s): AUTO2 337.6, ZERO_SLACK 286.4, ZERO_HOT 26.9, SHOCK 102.8, HIGH 81.7; total 223.8 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6628887.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7215569.326497842,
     "budget_revenue_sum": 7518843650.716329,
     "cb_remittance_share": 0.000959664765181067,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 15622.528506095001,
     "budget_revenue_sum": 6812999779.421397,
     "cb_remittance_share": 2.293046970775297e-06,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 128164.75068046,
     "budget_revenue_sum": 10314705976.291971,
     "cb_remittance_share": 1.2425439074564285e-05,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1275775.2950752228,
     "budget_revenue_sum": 5346302837.379516,
     "cb_remittance_share": 0.00023862757757668338,
     "bank_failures": 7
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2754380.475790325,
     "budget_revenue_sum": 5264813317.664679,
     "cb_remittance_share": 0.0005231677382650464,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 15191074.591494188,
     "budget_revenue_sum": 6194764532.004703,
     "cb_remittance_share": 0.0024522440704583437,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6222173.5704724,
     "budget_revenue_sum": 4064773060.9826775,
     "cb_remittance_share": 0.0015307554633734364,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 17864613.0350706,
     "budget_revenue_sum": 6221662391.313135,
     "cb_remittance_share": 0.002871356867581515,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8714186.068843452,
     "budget_revenue_sum": 6173371386.212314,
     "cb_remittance_share": 0.0014115765152742676,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 68573.728282866,
     "budget_revenue_sum": 8469781971.135549,
     "cb_remittance_share": 8.096280224988162e-06,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 8877323082.846924,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 3024042304.3351145,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 5300623307.72306,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 14943491.886067854,
     "budget_revenue_sum": 5249429157.177886,
     "cb_remittance_share": 0.002846688932954671,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4913206.791565643,
     "budget_revenue_sum": 13230504855.088678,
     "cb_remittance_share": 0.00037135444530493025,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5137290.0694329385,
     "budget_revenue_sum": 3136842687.6929054,
     "cb_remittance_share": 0.0016377263959039426,
     "bank_failures": 2
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3499552.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 7254623.509682741,
     "budget_revenue_sum": 2848944718.5363293,
     "cb_remittance_share": 0.002546424808625233,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 17311.178016395,
     "budget_revenue_sum": 2094252164.521397,
     "cb_remittance_share": 8.266042795448727e-06,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 128164.75068046,
     "budget_revenue_sum": 3853451515.141971,
     "cb_remittance_share": 3.325972836996707e-05,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1275775.2950752228,
     "budget_revenue_sum": 1888888786.0595157,
     "cb_remittance_share": 0.000675410487102667,
     "bank_failures": 7
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2653418.420404925,
     "budget_revenue_sum": 1751222549.4646788,
     "cb_remittance_share": 0.00151518059267569,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5093684.495680988,
     "budget_revenue_sum": 2935238457.464703,
     "cb_remittance_share": 0.0017353562817791067,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6222505.3156194,
     "budget_revenue_sum": 1418872168.3626773,
     "cb_remittance_share": 0.0043855291930913875,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6241283.799498322,
     "budget_revenue_sum": 1880366592.6831355,
     "cb_remittance_share": 0.0033191845801687535,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9867069.300613454,
     "budget_revenue_sum": 2247106585.0123134,
     "cb_remittance_share": 0.0043910108075978895,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 68573.728282866,
     "budget_revenue_sum": 2309263206.3455486,
     "cb_remittance_share": 2.9695068147465606e-05,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 2985638234.926923,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 675217.8842738,
     "budget_revenue_sum": 654538818.8431145,
     "cb_remittance_share": 0.0010315933369196273,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1387049456.7690594,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 10452173.265104655,
     "budget_revenue_sum": 2275755792.3278856,
     "cb_remittance_share": 0.004592836059273767,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4913206.791565643,
     "budget_revenue_sum": 5309831259.028678,
     "cb_remittance_share": 0.0009253037529603926,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1235228.791960238,
     "budget_revenue_sum": 1010904445.5219057,
     "cb_remittance_share": 0.0012219045998185507,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 5591.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 374.2501420725,
     "budget_revenue_sum": 89520.911418658,
     "cb_remittance_share": 0.00418058905055449,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 29.507643307520002,
     "budget_revenue_sum": 91660.240540471,
     "cb_remittance_share": 0.00032192413126486846,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 314.43224500819997,
     "budget_revenue_sum": 124292.127710018,
     "cb_remittance_share": 0.0025297840724216405,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 496.1979912426,
     "budget_revenue_sum": 63978.567762739,
     "cb_remittance_share": 0.007755690828883868,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 53771.492796278,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 80.03830325,
     "budget_revenue_sum": 44823.862863171,
     "cb_remittance_share": 0.0017856181537571705,
     "bank_failures": 3
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 60.1248427444,
     "budget_revenue_sum": 49297.014755428,
     "cb_remittance_share": 0.0012196446994344576,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 132.236089216538,
     "budget_revenue_sum": 50738.251663819,
     "cb_remittance_share": 0.0026062405557981494,
     "bank_failures": 3
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 303.3308594808,
     "budget_revenue_sum": 115087.765121328,
     "cb_remittance_share": 0.002635648186938221,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 48394.224498311,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 9.031150160400001,
     "budget_revenue_sum": 48431.389437608,
     "cb_remittance_share": 0.00018647307593837317,
     "bank_failures": 0
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 118811.122986039,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 66728.263719858,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 190.8325419376,
     "budget_revenue_sum": 61207.294837471,
     "cb_remittance_share": 0.0031178071575346383,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 263.9602015124,
     "budget_revenue_sum": 93458.675054708,
     "cb_remittance_share": 0.0028243520610353756,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 64.466113507,
     "budget_revenue_sum": 71096.292829239,
     "cb_remittance_share": 0.0009067436703322416,
     "bank_failures": 0
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 55907.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 491.3512848415,
     "budget_revenue_sum": 837363.375935058,
     "cb_remittance_share": 0.0005867838252333679,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1814.07851675,
     "budget_revenue_sum": 1246713.789136071,
     "cb_remittance_share": 0.0014550881947067362,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 5937.54565331,
     "budget_revenue_sum": 5715029.010760588,
     "cb_remittance_share": 0.0010389353478574552,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 603.8928017628,
     "budget_revenue_sum": 1348607.797132739,
     "cb_remittance_share": 0.00044778978962358823,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 82.40331702492,
     "budget_revenue_sum": 687799.131301778,
     "cb_remittance_share": 0.00011980724207801421,
     "bank_failures": 4
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1120.5924470874,
     "budget_revenue_sum": 897682.167840971,
     "cb_remittance_share": 0.0012483175975106578,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 533558.422571428,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 181.977022602,
     "budget_revenue_sum": 469444.349108419,
     "cb_remittance_share": 0.0003876434404793998,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 295.7329515527,
     "budget_revenue_sum": 851120.193387528,
     "cb_remittance_share": 0.00034746320654860586,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 11924.600609088,
     "budget_revenue_sum": 6034359.077098411,
     "cb_remittance_share": 0.0019761171744558962,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1320434.316665908,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 286061.012717539,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 626095.519493358,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 614.8188398551,
     "budget_revenue_sum": 876222.120853771,
     "cb_remittance_share": 0.0007016700734010623,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 529.9243560744,
     "budget_revenue_sum": 3751537.704798108,
     "cb_remittance_share": 0.00014125523925739625,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.799346138,
     "budget_revenue_sum": 916613.418508639,
     "cb_remittance_share": 8.720646260018353e-07,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 22732.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 491.3512848415,
     "budget_revenue_sum": 311946.782208058,
     "cb_remittance_share": 0.001575112528372821,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1503.54133494,
     "budget_revenue_sum": 286287.548587071,
     "cb_remittance_share": 0.005251857240597789,
     "bank_failures": 0
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1289.0484503,
     "budget_revenue_sum": 974551.357899588,
     "cb_remittance_share": 0.0013227096138660513,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 535.9755719228,
     "budget_revenue_sum": 262282.283502739,
     "cb_remittance_share": 0.002043506579113655,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 82.40331702492,
     "budget_revenue_sum": 276209.386758778,
     "cb_remittance_share": 0.0002983364106191123,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1120.5924470874,
     "budget_revenue_sum": 210149.743261971,
     "cb_remittance_share": 0.0053323522060670725,
     "bank_failures": 1
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 305461.464023428,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 181.977022602,
     "budget_revenue_sum": 251664.790804419,
     "cb_remittance_share": 0.0007230928967867549,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 295.7329515527,
     "budget_revenue_sum": 247140.136702528,
     "cb_remittance_share": 0.0011966204902955973,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 5862.02110456,
     "budget_revenue_sum": 1139713.577578411,
     "cb_remittance_share": 0.005143416047578586,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 288033.533738908,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 149922.042200539,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 199999.631610358,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 823.2142741521,
     "budget_revenue_sum": 275424.969263771,
     "cb_remittance_share": 0.0029888875956040066,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 437.1190777624,
     "budget_revenue_sum": 848509.654898108,
     "cb_remittance_share": 0.0005151609946204924,
     "bank_failures": 1
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.799346138,
     "budget_revenue_sum": 281816.470181639,
     "cb_remittance_share": 2.8364067489909227e-06,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.69% [2.15% to 3.07%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "20 [13 to 36]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 8]; 99.07% [92.85% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.82% [1.62% to 5.06%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.23% [-0.31% to 5.18%]; 1.55% [-4.35% to 5.32%]; -0.61% [-6.97% to 4.36%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-2.22% [-6.90% to 2.65%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.78% [13.61% to 22.95%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.85% [0.41% to 3.27%]; -0.09% [-0.82% to 1.51%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.17% [-5.36% to -1.73%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.18% [-4.18% to 6.03%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.94% [-6.01% to -0.92%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m781 [623 to 1,207])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,628,887 [4,756,295 to 8,896,020]",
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
   "value": "3,499,552 [2,166,168 to 6,252,129]",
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
   "value": "5,591 [4,014 to 9,415]",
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
   "value": "55,907 [22,167 to 271,640]",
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
   "value": "22,732 [13,635 to 91,248]",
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
