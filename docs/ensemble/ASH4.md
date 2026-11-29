# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit ebca8552c (2026-11-29T02:47Z), label ASH4f, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.221.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.86% [2.18% to 3.52%] | median 2.00%±1.00%, ≥12/16 in band* | FAIL (10/16 in band) | 2.88% [2.33% to 3.57%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.94% [2.03% to 7.16%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 11 [0 to 28]; 0 [0 to 7] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 12 [8 to 28] | < 12 in every seed* | FAIL | 13 [9 to 24] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 6]; 98.35% [92.84% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 3]; 100.00% [93.77% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.14% [4.47% to 5.98%]; 21.13% [16.39% to 29.21%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.92% [2.24% to 3.60%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.94% [0.29% to 4.76%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.92% [1.39% to 5.50%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.21% [0.93% to 6.48%]; 2.00% [1.05% to 2.72%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.94% [0.29% to 4.76%]; longest spell 90 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 4.76% [0.51% to 8.46%]; 15.65% [9.50% to 24.68%]; 9.55% [5.40% to 13.33%]; 12.25% [5.56% to 15.32%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.16% [2.95% to 11.63%]; 10.42% [5.59% to 12.29%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 126.04% [20.21% to 237.97%]; 36.82% [-19.53% to 137.75%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 4.89% [0.90% to 9.21%]; 5.39% [0.95% to 10.80%]; 6.10% [-19.12% to 51.29%]; 64.84% [-21.84% to 165.36%]; 67.37% [-24.27% to 191.46%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 0.62% [-2.16% to 4.32%]; 2.73% [-0.34% to 7.71%]; 0.15% [-3.05% to 8.57%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.61% [-1.92% to 3.76%]; 3.33% [-0.49% to 6.04%]; 1.08% [-3.09% to 9.15%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | 0.66% [-4.27% to 2.61%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would pass) | -0.50% [-5.10% to 2.63%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.25% [2.13% to 11.17%]; 4.96% [-0.29% to 9.99%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.04% [-8.41% to 1.85%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 77.85% [-25.50% to 208.18%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 17.93% [14.64% to 21.52%] | median ≥ 2.00%* | PASS | 18.07% [13.25% to 23.46%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.44% [0.32% to 4.56%]; -0.22% [-1.03% to 0.60%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.68% [1.47% to 5.57%]; 0.11% [-1.08% to 1.15%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 21.11% [10.55% to 34.86%]; 2.16% [0.54% to 40.23%]; -23.90% [-32.01% to -2.13%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.08% [-4.55% to -0.82%] | median ≤ -0.50%* | PASS | -2.92% [-3.82% to -0.31%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.75% [-0.96% to 1.36%] | median ≥ +0.50%* | PASS | 0.54% [-0.63% to 4.21%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.17% [-5.05% to -0.18%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (0 above +1 pt) | -2.12% [-5.42% to 0.76%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.00% [0.58% to 3.88%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -28.62% [-43.98% to -11.54%]; 1.60% [-23.65% to 45.93%]; -39.42% [-59.52% to -25.74%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m571 [490 to 962]) | ≥ baseline 16 - 2* | PASS | 16/16 (m580 [488 to 671]) | PASS |
| AUTO2 | T2 | info | final population | 7,546,425 [3,708,293 to 9,894,080] | ≥ 75.00% of baseline 7,622,370* | PASS | 7,622,370 [6,223,372 to 8,802,266] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.04% [0.00% to 0.23%] (16/16 runs observed) | - | info | 0.03% [0.00% to 0.18%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 55 total; 15/16 runs with failures (16/16 runs observed) | - | info | 55 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 5,325,202 [1,407,910 to 7,569,505] | ≥ 75.00% of baseline 5,237,011* | PASS | 5,237,011 [4,305,264 to 7,821,837] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 103.54% [69.68% to 114.70%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.12% [0.01% to 0.56%] (16/16 runs observed) | - | info | 0.10% [0.01% to 0.42%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 53 total; 15/16 runs with failures (16/16 runs observed) | - | info | 46 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 15,599 [9,033 to 34,322] | ≥ 75.00% of baseline 18,944* | PASS | 18,944 [7,974 to 31,860] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 112.85% [47.87% to 258.36%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.13% [0.00% to 5.31%] (16/16 runs observed) | - | info | 0.09% [0.00% to 4.76%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 25 total; 9/16 runs with failures (16/16 runs observed) | - | info | 28 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 197,031 [22,126 to 521,655] | ≥ 75.00% of baseline 203,784* | PASS | 203,784 [97,462 to 463,337] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 98.64% [79.30% to 115.47%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.21% [0.00% to 22.79%] (16/16 runs observed) | - | info | 0.65% [0.00% to 13.34%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 52 total; 15/16 runs with failures (16/16 runs observed) | - | info | 47 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 81,704 [15,892 to 187,967] | ≥ 75.00% of baseline 84,324* | PASS | 84,324 [35,453 to 207,185] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 75.97% [61.20% to 90.88%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.07% [0.00% to 0.83%] (16/16 runs observed) | - | info | 0.10% [0.00% to 3.07%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 49 total; 15/16 runs with failures (16/16 runs observed) | - | info | 45 total; 15/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A1 (info) PASS -> FAIL
time per run (median s): AUTO2 420.8, ZERO_SLACK 361.1, ZERO_HOT 24.3, SHOCK 87.6, HIGH 67.2; total 255.5 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 7546425.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3486778.907559731,
     "budget_revenue_sum": 9273980855.662598,
     "cb_remittance_share": 0.00037597434821430966,
     "bank_failures": 4
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1411625.2894241428,
     "budget_revenue_sum": 10551048041.093613,
     "cb_remittance_share": 0.00013379005421321427,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 36592122.033048786,
     "budget_revenue_sum": 65820452942.1403,
     "cb_remittance_share": 0.0005559384719703345,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3143863.463617793,
     "budget_revenue_sum": 6915190910.433107,
     "cb_remittance_share": 0.00045463147790678835,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 16429577.440712353,
     "budget_revenue_sum": 7031115193.863928,
     "cb_remittance_share": 0.0023366958139230155,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7451433.5989412945,
     "budget_revenue_sum": 9381594938.030067,
     "cb_remittance_share": 0.00079426085310244,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 464625.349309129,
     "budget_revenue_sum": 20623300298.321297,
     "cb_remittance_share": 2.2529146285424973e-05,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 834526.352978438,
     "budget_revenue_sum": 12092031848.704006,
     "cb_remittance_share": 6.901456789231667e-05,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 6766204.01962443,
     "budget_revenue_sum": 29068894148.824295,
     "cb_remittance_share": 0.00023276441081602315,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3601136.69066395,
     "budget_revenue_sum": 7386045209.049248,
     "cb_remittance_share": 0.0004875595245818294,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 478379.436184059,
     "budget_revenue_sum": 20071280824.37942,
     "cb_remittance_share": 2.3834026356853084e-05,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 343410.0123070617,
     "budget_revenue_sum": 3715112413.510041,
     "cb_remittance_share": 9.243596803645779e-05,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1451847.3842680277,
     "budget_revenue_sum": 12568346620.023815,
     "cb_remittance_share": 0.00011551617950725143,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5069084.179998229,
     "budget_revenue_sum": 13221718602.52572,
     "cb_remittance_share": 0.00038339071737844213,
     "bank_failures": 7
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 89026643.25534613,
     "budget_revenue_sum": 48196466910.29382,
     "cb_remittance_share": 0.0018471611917331597,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12256007.358969437,
     "budget_revenue_sum": 6849106791.738261,
     "cb_remittance_share": 0.0017894314881691218,
     "bank_failures": 5
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 5325202.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3229259.496034731,
     "budget_revenue_sum": 2131388069.9825976,
     "cb_remittance_share": 0.001515096918066684,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1411625.2894241428,
     "budget_revenue_sum": 3304965001.3036127,
     "cb_remittance_share": 0.00042712261366378775,
     "bank_failures": 6
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 36592122.033048786,
     "budget_revenue_sum": 22762440153.440296,
     "cb_remittance_share": 0.001607565875467806,
     "bank_failures": 5
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3143863.463617793,
     "budget_revenue_sum": 2462746781.2531075,
     "cb_remittance_share": 0.0012765678905965784,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 16019958.174362533,
     "budget_revenue_sum": 2852021364.4339275,
     "cb_remittance_share": 0.005617054056515524,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9573123.338057294,
     "budget_revenue_sum": 4151370854.2900667,
     "cb_remittance_share": 0.0023060149704920573,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 464625.349309129,
     "budget_revenue_sum": 6057315524.761296,
     "cb_remittance_share": 7.67048286340406e-05,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 834526.352978438,
     "budget_revenue_sum": 3780983328.9340057,
     "cb_remittance_share": 0.00022071675021474396,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 6766204.01962443,
     "budget_revenue_sum": 9712057458.904295,
     "cb_remittance_share": 0.0006966808061273338,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3601136.69066395,
     "budget_revenue_sum": 2551050425.999248,
     "cb_remittance_share": 0.0014116289721138628,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 478379.436184059,
     "budget_revenue_sum": 8767752677.89942,
     "cb_remittance_share": 5.456123749816689e-05,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 316417.2916277317,
     "budget_revenue_sum": 1513790357.730041,
     "cb_remittance_share": 0.0002090231913633046,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1451847.3842680277,
     "budget_revenue_sum": 4900730858.803815,
     "cb_remittance_share": 0.0002962511972392622,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5069084.179998229,
     "budget_revenue_sum": 4906016165.965721,
     "cb_remittance_share": 0.0010332383768247141,
     "bank_failures": 7
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 89026643.25534613,
     "budget_revenue_sum": 16621263203.893824,
     "cb_remittance_share": 0.005356189969634202,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12265887.661486436,
     "budget_revenue_sum": 2755264685.028261,
     "cb_remittance_share": 0.004451800122194293,
     "bank_failures": 4
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 15599.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 98.609735022,
     "budget_revenue_sum": 107367.985040408,
     "cb_remittance_share": 0.0009184277322973712,
     "bank_failures": 2
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 623.5087469884,
     "budget_revenue_sum": 111937.614501191,
     "cb_remittance_share": 0.00557014502914716,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 566.324217419,
     "budget_revenue_sum": 340593.101924719,
     "cb_remittance_share": 0.0016627589173669587,
     "bank_failures": 0
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 48.9652197306,
     "budget_revenue_sum": 346514.67262776,
     "cb_remittance_share": 0.00014130778174348884,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 158498.086231338,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 5090.02842765,
     "budget_revenue_sum": 148609.401944841,
     "cb_remittance_share": 0.034251052497602096,
     "bank_failures": 4
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 260595.999534509,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 933.5975929934,
     "budget_revenue_sum": 230924.98526777,
     "cb_remittance_share": 0.004042860896627721,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 181259.08715060801,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 248844.917016301,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 23613.9896541609,
     "budget_revenue_sum": 526162.973035049,
     "cb_remittance_share": 0.04487961119337053,
     "bank_failures": 6
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 289599.78830424,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 10031.94758427,
     "budget_revenue_sum": 188945.070828278,
     "cb_remittance_share": 0.05309451863598758,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 112731.151114551,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 3616.358987419,
     "budget_revenue_sum": 560936.853801979,
     "cb_remittance_share": 0.006446998379421227,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 835.110701478,
     "budget_revenue_sum": 77824.01263639,
     "cb_remittance_share": 0.01073075871042285,
     "bank_failures": 2
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 197031.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1290.938990093,
     "budget_revenue_sum": 857427.506708608,
     "cb_remittance_share": 0.001505595493487846,
     "bank_failures": 4
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1661.3434849628,
     "budget_revenue_sum": 4865073.513472491,
     "cb_remittance_share": 0.00034148373716495,
     "bank_failures": 5
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 20194900.568281785,
     "budget_revenue_sum": 88604465.10289682,
     "cb_remittance_share": 0.22792192859388455,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 443.457322543,
     "budget_revenue_sum": 2026020.32894756,
     "cb_remittance_share": 0.0002188809836737221,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 298393.496225472,
     "budget_revenue_sum": 7196315.624577638,
     "cb_remittance_share": 0.0414647594397286,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 373.76699929406,
     "budget_revenue_sum": 3599631.508596741,
     "cb_remittance_share": 0.00010383479486759107,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 21300.524570729,
     "budget_revenue_sum": 13985706.157446709,
     "cb_remittance_share": 0.0015230210281078663,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 135595.52854123,
     "budget_revenue_sum": 16946050.04806577,
     "cb_remittance_share": 0.008001600854277363,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4978459.79394259,
     "budget_revenue_sum": 133583673.84469442,
     "cb_remittance_share": 0.03726847488661371,
     "bank_failures": 5
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 24847.616989399998,
     "budget_revenue_sum": 9156574.983973201,
     "cb_remittance_share": 0.002713636598061055,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 9159919.6478196,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 256.2364423267,
     "budget_revenue_sum": 2789810.92039614,
     "cb_remittance_share": 9.184724328569036e-05,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 59378.5956166583,
     "budget_revenue_sum": 8945014.338244507,
     "cb_remittance_share": 0.0066381778017710336,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 117297.3899246466,
     "budget_revenue_sum": 11211867.330050752,
     "cb_remittance_share": 0.010461895995706154,
     "bank_failures": 7
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 663593.940175377,
     "budget_revenue_sum": 39167899.10002288,
     "cb_remittance_share": 0.016942290891854072,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 677.866740911,
     "budget_revenue_sum": 4219394.14959099,
     "cb_remittance_share": 0.00016065499379258263,
     "bank_failures": 4
    }
   }
  },
  "HIGH": {
   "final_pop_median": 81704.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3261.64032206,
     "budget_revenue_sum": 392307.442441608,
     "cb_remittance_share": 0.00831399042995589,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 607.7593445428,
     "budget_revenue_sum": 1068411.947362491,
     "cb_remittance_share": 0.0005688436431688454,
     "bank_failures": 5
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 17025.5412617833,
     "budget_revenue_sum": 6887166.570296819,
     "cb_remittance_share": 0.0024720675894803487,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 443.457322543,
     "budget_revenue_sum": 503332.48332756,
     "cb_remittance_share": 0.0008810425260282787,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2946.804187486,
     "budget_revenue_sum": 2090773.836447638,
     "cb_remittance_share": 0.001409432304975087,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 373.76699929406,
     "budget_revenue_sum": 913287.079776741,
     "cb_remittance_share": 0.0004092546665451895,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1429.052259129,
     "budget_revenue_sum": 2827605.610106709,
     "cb_remittance_share": 0.0005053930626043249,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2596.83223793,
     "budget_revenue_sum": 2669916.30987577,
     "cb_remittance_share": 0.0009726268304083394,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 69222.29225201,
     "budget_revenue_sum": 18400030.65819442,
     "cb_remittance_share": 0.0037620748322602375,
     "bank_failures": 3
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1673529.507443201,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 1881446.599769599,
     "cb_remittance_share": 0.0,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 256.2364423267,
     "budget_revenue_sum": 886963.58780614,
     "cb_remittance_share": 0.00028889172661584453,
     "bank_failures": 4
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 12884.2423372083,
     "budget_revenue_sum": 1840646.835324508,
     "cb_remittance_share": 0.006999844886016276,
     "bank_failures": 5
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2343.7066601266,
     "budget_revenue_sum": 2226466.875580751,
     "cb_remittance_share": 0.0010526573226090634,
     "bank_failures": 7
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2523.739447217,
     "budget_revenue_sum": 8604446.51302288,
     "cb_remittance_share": 0.0002933064251602129,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 677.866740911,
     "budget_revenue_sum": 1163871.41359099,
     "cb_remittance_share": 0.0005824240831034083,
     "bank_failures": 4
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.86% [2.18% to 3.52%]",
   "verdict": "FAIL"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "12 [8 to 28]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 6]; 98.35% [92.84% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.94% [0.29% to 4.76%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "0.62% [-2.16% to 4.32%]; 2.73% [-0.34% to 7.71%]; 0.15% [-3.05% to 8.57%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "0.66% [-4.27% to 2.61%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "17.93% [14.64% to 21.52%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.44% [0.32% to 4.56%]; -0.22% [-1.03% to 0.60%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.08% [-4.55% to -0.82%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.75% [-0.96% to 1.36%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.17% [-5.05% to -0.18%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m571 [490 to 962])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "7,546,425 [3,708,293 to 9,894,080]",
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
   "value": "5,325,202 [1,407,910 to 7,569,505]",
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
   "value": "15,599 [9,033 to 34,322]",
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
   "value": "197,031 [22,126 to 521,655]",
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
   "value": "81,704 [15,892 to 187,967]",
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
