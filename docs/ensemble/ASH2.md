# Ensemble baseline: {next}

The ensemble on the model of **{next}**: classes snapshot of commit 8ccd64cc0 (2026-11-29T15:57Z), label ASH2-5, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.224.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.83% [2.31% to 3.17%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (12/16 in band) | 2.91% [2.31% to 3.36%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 3.49% [0.44% to 5.72%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 10 [0 to 20]; 0 [0 to 10] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 20 [11 to 41] | < 12 in every seed* | FAIL | 13 [10 to 24] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 9]; 99.10% [93.27% to 100.00%] | < 12; all finish; ≥ 50.00%* | PASS | 0 [0 to 4]; 99.92% [91.56% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.74% [4.90% to 6.32%]; 0.69% [0.00% to 4.03%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.92% [2.42% to 3.27%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 3.08% [1.01% to 5.62%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.23% [1.29% to 5.37%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 4.30% [1.48% to 6.88%]; 1.94% [1.08% to 2.59%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 3.08% [1.01% to 5.62%]; longest spell 87 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 5.07% [0.45% to 9.41%]; 18.29% [9.90% to 26.83%]; 9.70% [6.44% to 14.50%]; 11.82% [6.63% to 16.38%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 10.71% [0.21% to 12.91%]; 10.86% [1.60% to 14.03%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 129.15% [34.11% to 260.51%]; 51.48% [13.26% to 145.21%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 5.35% [0.86% to 10.22%]; 5.82% [0.82% to 10.10%]; 13.93% [-9.08% to 58.94%]; 64.88% [8.16% to 138.05%]; 35.80% [5.14% to 119.80%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.36% [-0.99% to 4.84%]; 4.19% [0.33% to 7.05%]; 0.32% [-4.99% to 7.05%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would pass) | 1.30% [-1.03% to 3.88%]; 3.22% [-1.06% to 8.94%]; 0.91% [-3.68% to 10.97%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.99% [-6.16% to 1.22%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | PASS (16/16 below) | 0.71% [-5.45% to 3.36%] | PASS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 3.35% [0.78% to 8.90%]; 6.25% [3.06% to 9.83%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -2.54% [-12.00% to 4.45%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 94.82% [2.38% to 232.37%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 18.01% [13.68% to 22.51%] | median ≥ 2.00%* | PASS | 17.89% [15.95% to 19.86%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 2.93% [0.31% to 4.10%]; -0.16% [-2.61% to 1.06%] | ≤ 3.00%; ≤ 1.00%* | PASS | 2.62% [1.03% to 4.72%]; -0.20% [-1.14% to 0.42%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 26.07% [3.81% to 29.77%]; 1.65% [-0.55% to 4.26%]; -27.56% [-32.06% to -23.77%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.18% [-5.34% to 0.96%] | median ≤ -0.50%* | PASS | -2.28% [-3.55% to -0.20%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.44% [-2.42% to 2.86%] | median ≥ +0.50%* | FAIL | 0.30% [-0.19% to 2.10%] | FAIL |
| HIGH | R3 | info | inflation m660-720 minus twin | -2.55% [-5.70% to 1.34%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -2.01% [-4.23% to -0.55%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.02% [0.59% to 2.39%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -24.79% [-41.61% to 4.34%]; -11.73% [-39.37% to 35.49%]; -43.62% [-57.89% to 0.04%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 16/16 (m576 [471 to 1,229]) | ≥ baseline 16 - 2* | PASS | 16/16 (m535 [492 to 716]) | PASS |
| AUTO2 | T2 | info | final population | 6,805,680 [1,971,316 to 9,837,410] | ≥ 75.00% of baseline 7,881,476* | PASS | 7,881,476 [4,403,702 to 11,884,116] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 0.23%] (16/16 runs observed) | - | info | 0.03% [0.01% to 0.21%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 70 total; 16/16 runs with failures (16/16 runs observed) | - | info | 57 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 4,616,448 [788,287 to 8,230,916] | ≥ 75.00% of baseline 5,629,273* | PASS | 5,629,273 [2,323,877 to 9,739,773] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 106.59% [95.95% to 133.98%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.10% [0.00% to 0.37%] (16/16 runs observed) | - | info | 0.10% [0.02% to 0.48%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 55 total; 16/16 runs with failures (16/16 runs observed) | - | info | 44 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 18,224 [10,147 to 26,312] | ≥ 75.00% of baseline 15,498* | PASS | 15,498 [9,520 to 21,463] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 134.60% [81.95% to 416.39%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 1/16 ['the window lent beyond eligible collateral after haircuts'] | ≤ baseline 1 | PASS | 1/16 ['the window lent beyond eligible collateral after haircuts'] | FAIL |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.35% [0.00% to 6.54%] (16/16 runs observed) | - | info | 0.15% [0.00% to 2.52%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 23 total; 13/16 runs with failures (16/16 runs observed) | - | info | 21 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 161,578 [6,293 to 1,447,694] | ≥ 75.00% of baseline 340,984* | FAIL | 340,984 [79,516 to 486,029] | PASS |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 96.13% [84.12% to 152.91%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.23% [0.00% to 9.14%] (16/16 runs observed) | - | info | 0.64% [0.00% to 6.22%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 54 total; 15/16 runs with failures (16/16 runs observed) | - | info | 41 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 78,926 [5,634 to 603,332] | ≥ 75.00% of baseline 143,856* | FAIL | 143,856 [29,355 to 188,956] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 83.03% [61.45% to 108.35%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.15% [0.00% to 19.98%] (16/16 runs observed) | - | info | 0.06% [0.00% to 0.42%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 47 total; 15/16 runs with failures (16/16 runs observed) | - | info | 40 total; 16/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/26 (vacuous, not counted: 0; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict ZERO_HOT F1 (hard) FAIL -> PASS
changed verdict SHOCK T2 (info) PASS -> FAIL
changed verdict HIGH T2 (info) PASS -> FAIL
time per run (median s): AUTO2 383.0, ZERO_SLACK 346.1, ZERO_HOT 33.2, SHOCK 89.5, HIGH 69.2; total 242.3 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 6805680.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3050961.307783598,
     "budget_revenue_sum": 6969519540.261592,
     "cb_remittance_share": 0.0004377577665373881,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 11099660.46147553,
     "budget_revenue_sum": 9993353971.609285,
     "cb_remittance_share": 0.0011107042233277453,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 12619835.61556554,
     "budget_revenue_sum": 23381785077.153145,
     "cb_remittance_share": 0.0005397293480341096,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 368247.1502714828,
     "budget_revenue_sum": 12897266023.573402,
     "cb_remittance_share": 2.8552341992357682e-05,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 589800.105583357,
     "budget_revenue_sum": 14055171104.010862,
     "cb_remittance_share": 4.19632106374748e-05,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1335286.832084872,
     "budget_revenue_sum": 2087494652.019115,
     "cb_remittance_share": 0.00063966000142483,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 583448.8773189,
     "budget_revenue_sum": 4194831411.1099777,
     "cb_remittance_share": 0.00013908756279778974,
     "bank_failures": 7
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2681743.294058581,
     "budget_revenue_sum": 9960200408.28758,
     "cb_remittance_share": 0.0002692459171631912,
     "bank_failures": 10
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1320322.158246386,
     "budget_revenue_sum": 10046692623.12899,
     "cb_remittance_share": 0.0001314185879646409,
     "bank_failures": 6
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 8914483.015920628,
     "budget_revenue_sum": 16925569052.912317,
     "cb_remittance_share": 0.000526687344339938,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 341.8784673515,
     "budget_revenue_sum": 13374829716.08387,
     "cb_remittance_share": 2.556133233908577e-08,
     "bank_failures": 8
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1611991.6113092303,
     "budget_revenue_sum": 6898335847.2893,
     "cb_remittance_share": 0.0002336783315562495,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 259315.2733686707,
     "budget_revenue_sum": 3028773240.827981,
     "cb_remittance_share": 8.561726241934877e-05,
     "bank_failures": 6
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 4349619.904605217,
     "budget_revenue_sum": 10903550133.255077,
     "cb_remittance_share": 0.00039891777003337435,
     "bank_failures": 7
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 5865287.96056889,
     "budget_revenue_sum": 36203050336.06817,
     "cb_remittance_share": 0.00016201087770566818,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7962914.065183415,
     "budget_revenue_sum": 3422497496.6537848,
     "cb_remittance_share": 0.0023266383899385895,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 4616448.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3050961.307783598,
     "budget_revenue_sum": 2972343399.571592,
     "cb_remittance_share": 0.001026449806648632,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 11099140.183678731,
     "budget_revenue_sum": 3483212630.7092853,
     "cb_remittance_share": 0.0031864664493418014,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 12619835.61556554,
     "budget_revenue_sum": 8956295122.353144,
     "cb_remittance_share": 0.0014090464241256324,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 368247.1502714828,
     "budget_revenue_sum": 5314257226.893403,
     "cb_remittance_share": 6.92941900531134e-05,
     "bank_failures": 2
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 589800.105583357,
     "budget_revenue_sum": 4239768447.210862,
     "cb_remittance_share": 0.00013911139556957596,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1511465.578716972,
     "budget_revenue_sum": 610783532.5270151,
     "cb_remittance_share": 0.0024746338076004357,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 749135.6448699,
     "budget_revenue_sum": 1394564259.3289778,
     "cb_remittance_share": 0.0005371825929558538,
     "bank_failures": 6
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2681743.294058581,
     "budget_revenue_sum": 2594891466.01758,
     "cb_remittance_share": 0.0010334703124112907,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1320322.158246386,
     "budget_revenue_sum": 3267411080.418989,
     "cb_remittance_share": 0.0004040881682010693,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 8914483.015920628,
     "budget_revenue_sum": 5910058831.912318,
     "cb_remittance_share": 0.0015083577455752954,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 341.8784673515,
     "budget_revenue_sum": 6387811214.57387,
     "cb_remittance_share": 5.3520440079929106e-08,
     "bank_failures": 5
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1611991.6113092303,
     "budget_revenue_sum": 2565232351.7893,
     "cb_remittance_share": 0.0006283998446319431,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2368109.354858671,
     "budget_revenue_sum": 646620656.9989811,
     "cb_remittance_share": 0.003662285343387046,
     "bank_failures": 6
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 4349619.904605217,
     "budget_revenue_sum": 3285658730.8550777,
     "cb_remittance_share": 0.0013238197454162406,
     "bank_failures": 6
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5865287.96056889,
     "budget_revenue_sum": 11590581990.168167,
     "cb_remittance_share": 0.0005060391243118061,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 3106092.633133415,
     "budget_revenue_sum": 1005969698.4237847,
     "cb_remittance_share": 0.0030876602327090294,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 18224.5,
   "runs_with_findings": 1,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 6385.566430138,
     "budget_revenue_sum": 97601.073185708,
     "cb_remittance_share": 0.06542516615558135,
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
     "budget_revenue_sum": 667884.587374599,
     "cb_remittance_share": 0.0035221420391558,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1410.7527835397,
     "budget_revenue_sum": 151628.74048846,
     "cb_remittance_share": 0.009303993286464501,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 4667.31884436,
     "budget_revenue_sum": 581842.590484638,
     "cb_remittance_share": 0.008021617737664098,
     "bank_failures": 2
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 2130.53149022,
     "budget_revenue_sum": 214064.553074841,
     "cb_remittance_share": 0.009952752380610748,
     "bank_failures": 0
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 309595.328416709,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 730.6605050889,
     "budget_revenue_sum": 195735.42451627,
     "cb_remittance_share": 0.0037328986661183845,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 142021.928187298,
     "cb_remittance_share": 0.0,
     "bank_failures": 2
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 46.6258732374,
     "budget_revenue_sum": 232136.093774701,
     "cb_remittance_share": 0.0002008557673183413,
     "bank_failures": 1
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 163.708865382,
     "budget_revenue_sum": 219899.389878249,
     "cb_remittance_share": 0.0007444716671230428,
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
     "cb_remitted_sum": 1876.695348342,
     "budget_revenue_sum": 180558.014762778,
     "cb_remittance_share": 0.010393863439447166,
     "bank_failures": 0
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 578.294073815,
     "budget_revenue_sum": 214298.655629751,
     "cb_remittance_share": 0.002698542704878806,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 1704.2068306,
     "budget_revenue_sum": 485103.018269679,
     "cb_remittance_share": 0.003513082307091719,
     "bank_failures": 0
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 660.61070398518,
     "budget_revenue_sum": 158113.69039299,
     "cb_remittance_share": 0.0041780740323196465,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 161578.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 380.775105998,
     "budget_revenue_sum": 2867535.113026908,
     "cb_remittance_share": 0.00013278829761078742,
     "bank_failures": 3
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2200.88832773103,
     "budget_revenue_sum": 4409346.190335291,
     "cb_remittance_share": 0.000499141648835623,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3207649.56378345,
     "budget_revenue_sum": 90227199.48504321,
     "cb_remittance_share": 0.03555080488024208,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 945.3512514828,
     "budget_revenue_sum": 3002015.76647316,
     "cb_remittance_share": 0.0003149054918500382,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 13490.738820887,
     "budget_revenue_sum": 13004605.851181937,
     "cb_remittance_share": 0.0010373815996630824,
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
     "cb_remitted_sum": 111030.39916362701,
     "budget_revenue_sum": 1775657.894255879,
     "cb_remittance_share": 0.06252916145773467,
     "bank_failures": 10
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 8812.1649972307,
     "budget_revenue_sum": 10706249.26528697,
     "cb_remittance_share": 0.0008230861040945975,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 45227.639552786,
     "budget_revenue_sum": 13872694.204549309,
     "cb_remittance_share": 0.003260191487386378,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 637887.239151708,
     "budget_revenue_sum": 35258206.2295478,
     "cb_remittance_share": 0.018091880085979326,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 341.8784673515,
     "budget_revenue_sum": 14118945.661229748,
     "cb_remittance_share": 2.4214164113563324e-05,
     "bank_failures": 4
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 84385.0266736304,
     "budget_revenue_sum": 6788771.77829974,
     "cb_remittance_share": 0.01243008741925403,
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
     "cb_remitted_sum": 4064.550888717688,
     "budget_revenue_sum": 3518427.367887551,
     "cb_remittance_share": 0.001155218074363157,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4052325.90118054,
     "budget_revenue_sum": 149774549.34896728,
     "cb_remittance_share": 0.02705617155114132,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 806.776668015,
     "budget_revenue_sum": 606748.86003869,
     "cb_remittance_share": 0.0013296715019185286,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 78926.0,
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
     "cb_remitted_sum": 2200.88832773103,
     "budget_revenue_sum": 1183600.212435291,
     "cb_remittance_share": 0.0018594862560920298,
     "bank_failures": 3
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 46.05303944,
     "budget_revenue_sum": 15474249.259243209,
     "cb_remittance_share": 2.976108156748943e-06,
     "bank_failures": 4
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 945.3512514828,
     "budget_revenue_sum": 750359.33744316,
     "cb_remittance_share": 0.00125986471322403,
     "bank_failures": 0
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 344.982274487,
     "budget_revenue_sum": 2703742.287091938,
     "cb_remittance_share": 0.00012759436287030607,
     "bank_failures": 3
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 44598.95406333,
     "budget_revenue_sum": 223243.274327781,
     "cb_remittance_share": 0.19977736931884799,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4576.870361965,
     "budget_revenue_sum": 496668.537087009,
     "cb_remittance_share": 0.009215140521702102,
     "bank_failures": 6
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1267.1597932307,
     "budget_revenue_sum": 2007838.56078897,
     "cb_remittance_share": 0.0006311064136216091,
     "bank_failures": 1
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4701.341206586,
     "budget_revenue_sum": 2778962.819449308,
     "cb_remittance_share": 0.0016917611037047412,
     "bank_failures": 4
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 845.56788170794,
     "budget_revenue_sum": 5168990.082347801,
     "cb_remittance_share": 0.0001635847367158955,
     "bank_failures": 2
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 341.8784673515,
     "budget_revenue_sum": 3470018.589309749,
     "cb_remittance_share": 9.852352618649975e-05,
     "bank_failures": 3
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 4245.9920172304,
     "budget_revenue_sum": 2184324.12529474,
     "cb_remittance_share": 0.0019438470545929034,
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
     "cb_remitted_sum": 3366.332189597688,
     "budget_revenue_sum": 700988.379917551,
     "cb_remittance_share": 0.00480226532427489,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 8755.3543228,
     "budget_revenue_sum": 27339149.35046728,
     "cb_remittance_share": 0.00032024969799034195,
     "bank_failures": 3
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 806.776668015,
     "budget_revenue_sum": 291046.60158669,
     "cb_remittance_share": 0.0027719844987597175,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 16,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.83% [2.31% to 3.17%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "20 [11 to 41]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 9]; 99.10% [93.27% to 100.00%]",
   "verdict": "PASS"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "3.08% [1.01% to 5.62%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.36% [-0.99% to 4.84%]; 4.19% [0.33% to 7.05%]; 0.32% [-4.99% to 7.05%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.99% [-6.16% to 1.22%]",
   "verdict": "PASS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "18.01% [13.68% to 22.51%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "2.93% [0.31% to 4.10%]; -0.16% [-2.61% to 1.06%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.18% [-5.34% to 0.96%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.44% [-2.42% to 2.86%]",
   "verdict": "FAIL"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-2.55% [-5.70% to 1.34%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "16/16 (m576 [471 to 1,229])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "6,805,680 [1,971,316 to 9,837,410]",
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
   "value": "4,616,448 [788,287 to 8,230,916]",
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
   "value": "18,224 [10,147 to 26,312]",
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
   "value": "161,578 [6,293 to 1,447,694]",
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
   "value": "78,926 [5,634 to 603,332]",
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
