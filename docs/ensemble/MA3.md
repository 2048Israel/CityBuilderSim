# Ensemble baseline: 0.9.302

The ensemble on the model of **0.9.302**: classes snapshot of commit e84b510d5 (2026-12-08T12:16Z), label MA3f, 80 of 80 runs.
Data files named for this snapshot — `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin -Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`.
Run on gatebox, openjdk version "21.0.13" 2026-10-20 LTS.
Scored against `docs/ensemble/0.9.300.md` for T1, T2 and F1. 
| policy | id | class | measure | median [min to max] | threshold | verdict | baseline value | baseline verdict |
|---|---|---|---|---|---|---|---|---|
| AUTO2 | A1 | info | inflation m240-end, a year | 2.54% [2.08% to 2.98%] | median 2.00%±1.00%, ≥12/16 in band* | PASS (16/16 in band) | 2.61% [1.82% to 3.17%] | PASS |
| AUTO2 | info | info | inflation m240-600 (the young city), a year | 2.89% [1.97% to 4.01%] | - | info | - | - |
| AUTO2 | info | info | the founding, m120-240: longest spell of yoy > 10.00%; of yoy < -10.00%, months | 8 [0 to 24]; 2 [0 to 10] | - | info | - | - |
| AUTO2 | A2 | info | longest spell of yoy > 10.00% from m240, months | 23 [13 to 39] | < 12 in every seed* | FAIL | 18 [12 to 29] | FAIL |
| AUTO2 | A3 | info | deflation spell from m240 (months); final/peak population | 0 [0 to 16]; 100.00% [95.20% to 100.00%] | < 12; all finish; ≥ 50.00%* | FAIL | 0 [0 to 10]; 100.00% [93.35% to 100.00%] | PASS |
| AUTO2 | info | info | policy rate, mean from m240; share of months at 0% | 5.19% [4.62% to 5.62%]; 0.60% [0.00% to 5.97%] | - | info | - | - |
| AUTO2 | info | info | mean yoy reading from m240 | 2.62% [2.16% to 3.08%] | - | info | - | - |
| ZERO_SLACK | S1 | info | inflation m1800-2040 at 0% minus the AUTO2 twin's, a year | 2.71% [-0.02% to 5.10%] | every seed ≤ the currency's extra fall + 1.00%* | PASS (16/16 seeds within) | 2.16% [0.86% to 5.97%] | PASS |
| ZERO_SLACK | info | info | the currency's extra fall, a year (fx's growth over the twin's); each seed's margin (that fall + the tolerance - the excess) | 3.46% [0.24% to 6.63%]; 1.62% [1.03% to 2.95%] | - | info | - | - |
| ZERO_SLACK | info | info | S1 as it was until RN1: median ≤ +1.00%, all ≤ +3.00%, no spell of yoy > 10.00% of 12 | 2.71% [-0.02% to 5.10%]; longest spell 72 months | - | would fail | - | - |
| ZERO_SLACK | info | info | the window's own inflation, a year; peak yoy; the twin's peak yoy; yoy over the twin's same month, at most | 3.82% [-0.18% to 8.47%]; 14.46% [8.82% to 25.07%]; 8.29% [6.30% to 12.79%]; 10.02% [5.48% to 14.24%] | - | info | - | - |
| ZERO_SLACK | info | info | unemployment in the window: the run's; the twin's (the spec's section 8: read S1 beside it) | 6.21% [0.24% to 12.01%]; 6.94% [0.08% to 11.78%] | - | info | - | - |
| ZERO_SLACK | info | info | at m2040 against twin: fx; rent | 94.49% [4.79% to 249.11%]; 48.47% [-28.43% to 108.09%] | - | info | - | - |
| ZERO_HOT | info | info | inflation m42-162 (1st half); m162-282 (2nd half); index over twin at m162, m282, m402 | 3.84% [1.32% to 9.20%]; 1.47% [-2.53% to 8.27%]; 15.45% [-12.75% to 66.35%]; 22.08% [-34.02% to 138.91%]; 7.62% [-28.33% to 98.44%] | - | info | - | - |
| ZERO_HOT | H1 | info | at 0%, minus the AUTO2 twin: m42-162 (1st half); m162-282 (2nd half); 2nd minus 1st | 1.48% [-1.41% to 5.32%]; 0.59% [-2.78% to 6.20%]; -4.10% [-7.52% to 6.53%] | ≥ +1.00%; ≥ +1.00%; < +1.00%* | RETIRED (Jerus, 2026-10-21, on CD1: "Keep D9 as decided: H1's premise is retired"; the numbers alone would fail) | 0.72% [-2.03% to 5.05%]; 0.77% [-2.09% to 6.92%]; -1.85% [-7.08% to 5.35%] | RETIRED |
| ZERO_HOT | H2 | info | inflation m342-402 (autopilot back) minus the AUTO2 twin's | -1.14% [-4.43% to 3.77%] | median ≤ +1.00%, below the 2nd half's excess in ≥ 12* | VACUOUS (no burst to stop; the numbers alone would fail) | -0.49% [-2.95% to 1.52%] | VACUOUS |
| ZERO_HOT | info | info | inflation m342-402: the run's; the twin's (H2 until EN1: the run's at most 4.00%) | 5.03% [1.68% to 7.49%]; 5.53% [3.21% to 9.72%] | - | info | - | - |
| ZERO_HOT | info | info | unemployment at 0% minus twin (points) | -0.65% [-7.07% to 9.26%] | - | info | - | - |
| ZERO_HOT | info | info | fx at m282 against twin (+ = weaker) | 34.64% [-19.40% to 195.53%] | - | info | - | - |
| SHOCK | K1 | info | index over its twin, highest within 36 months | 20.89% [16.63% to 23.49%] | median ≥ 2.00%* | PASS | 19.26% [17.29% to 22.62%] | PASS |
| SHOCK | K2 | info | inflation m720-840; minus the twin's, a year | 1.51% [-1.21% to 5.22%]; -0.21% [-0.68% to 1.07%] | ≤ 3.00%; ≤ 1.00%* | PASS | 1.88% [-1.57% to 2.79%]; -0.11% [-2.12% to 0.85%] | PASS |
| SHOCK | info | info | at the step's peak against twin: shelf; rent; fx | 23.82% [0.04% to 29.19%]; 0.84% [0.20% to 19.63%]; -26.60% [-28.49% to -22.38%] | - | info | - | - |
| SHOCK | info | info | world level at the shock against twin | 30.00% [30.00% to 30.00%] | - | info | - | - |
| HIGH | R1 | info | inflation m600-720 at 15% minus twin | -3.33% [-5.48% to 0.04%] | median ≤ -0.50%* | PASS | -3.75% [-4.87% to -3.16%] | PASS |
| HIGH | R2 | info | unemployment minus twin (points) | 0.56% [-3.68% to 5.89%] | median ≥ +0.50%* | PASS | 1.80% [-1.45% to 7.62%] | PASS |
| HIGH | R3 | info | inflation m660-720 minus twin | -3.80% [-4.95% to 2.53%] | median ≤ 0, ≤ 2 seeds > +1 pt* | PASS (1 above +1 pt) | -3.18% [-5.35% to -2.44%] | PASS |
| HIGH | info | info | deposit rate in the window | 1.07% [0.47% to 1.91%] | - | info | - | - |
| HIGH | info | info | at m720 against twin: shelf; rent; fx | -21.26% [-37.95% to -6.07%]; -16.56% [-54.64% to 87.60%]; -46.12% [-55.27% to -8.22%] | - | info | - | - |
| ALL | T1 | info | AUTO2 seeds reaching 40,000 people (month reached) | 15/16 (m734 [684 to 1,145]) | ≥ baseline 15 - 2* | PASS | 15/16 (m773 [640 to 1,296]) | PASS |
| AUTO2 | T2 | info | final population | 5,140,877 [17,570 to 7,098,691] | ≥ 75.00% of baseline 4,522,988* | PASS | 4,522,988 [30,891 to 5,794,602] | PASS |
| AUTO2 | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| AUTO2 | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| AUTO2 | info | info | central bank remittance / budget revenue over recorded months | 0.03% [0.00% to 35.56%] (16/16 runs observed) | - | info | 0.05% [0.00% to 21.60%] (16/16 runs observed); matching windows 16/16 | - |
| AUTO2 | info | info | bank failures, cumulative at recorded end; runs with failures | 96 total; 16/16 runs with failures (16/16 runs observed) | - | info | 40 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | T2 | info | final population | 3,085,387 [10,396 to 5,571,254] | ≥ 75.00% of baseline 2,239,528* | PASS | 2,239,528 [12,657 to 4,072,382] | PASS |
| ZERO_SLACK | info | info | final population over the AUTO2 twin's, same month | 101.66% [95.52% to 119.85%] | - | info | - | - |
| ZERO_SLACK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_SLACK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_SLACK | info | info | central bank remittance / budget revenue over recorded months | 0.08% [0.00% to 23.60%] (16/16 runs observed) | - | info | 0.07% [0.00% to 15.02%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_SLACK | info | info | bank failures, cumulative at recorded end; runs with failures | 58 total; 16/16 runs with failures (16/16 runs observed) | - | info | 34 total; 13/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | T2 | info | final population | 4,002 [2,797 to 7,966] | ≥ 75.00% of baseline 6,310* | FAIL | 6,310 [3,556 to 7,746] | PASS |
| ZERO_HOT | info | info | final population over the AUTO2 twin's, same month | 102.29% [63.11% to 139.88%] | - | info | - | - |
| ZERO_HOT | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| ZERO_HOT | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| ZERO_HOT | info | info | central bank remittance / budget revenue over recorded months | 0.44% [0.00% to 1.69%] (16/16 runs observed) | - | info | 0.00% [0.00% to 0.68%] (16/16 runs observed); matching windows 16/16 | - |
| ZERO_HOT | info | info | bank failures, cumulative at recorded end; runs with failures | 27 total; 16/16 runs with failures (16/16 runs observed) | - | info | 23 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | T2 | info | final population | 68,319 [5,664 to 156,909] | ≥ 75.00% of baseline 41,585* | PASS | 41,585 [6,567 to 125,845] | FAIL |
| SHOCK | info | info | final population over the AUTO2 twin's, same month | 101.23% [84.07% to 129.25%] | - | info | - | - |
| SHOCK | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| SHOCK | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| SHOCK | info | info | central bank remittance / budget revenue over recorded months | 0.20% [0.00% to 6.21%] (16/16 runs observed) | - | info | 0.13% [0.00% to 7.10%] (16/16 runs observed); matching windows 16/16 | - |
| SHOCK | info | info | bank failures, cumulative at recorded end; runs with failures | 35 total; 16/16 runs with failures (16/16 runs observed) | - | info | 28 total; 12/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| HIGH | T2 | info | final population | 26,790 [5,648 to 63,649] | ≥ 75.00% of baseline 22,032* | PASS | 22,032 [5,871 to 46,267] | PASS |
| HIGH | info | info | final population over the AUTO2 twin's, same month | 80.52% [55.03% to 127.67%] | - | info | - | - |
| HIGH | M1 | hard | months the money audit failed (unread) | 0 (0) | 0 | PASS | 0 (0) | PASS |
| HIGH | F1 | hard | runs with a LongPlaytest finding | 0/16 [] | ≤ baseline 0 | PASS | 0/16 [] | PASS |
| HIGH | info | info | central bank remittance / budget revenue over recorded months | 0.35% [0.00% to 10.51%] (16/16 runs observed) | - | info | 0.31% [0.00% to 13.23%] (16/16 runs observed); matching windows 16/16 | - |
| HIGH | info | info | bank failures, cumulative at recorded end; runs with failures | 34 total; 15/16 runs with failures (16/16 runs observed) | - | info | 27 total; 11/16 runs with failures (16/16 runs observed); matching windows 16/16 | - |
| ALL | pairing | info | runs identical to their AUTO2 twin before the switch | 64/64 | all | PASS | 64/64 | PASS |

criteria passed: 22/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict AUTO2 A3 (info) PASS -> FAIL
changed verdict ZERO_HOT T2 (info) PASS -> FAIL
changed verdict SHOCK T2 (info) FAIL -> PASS
time per run (median s): AUTO2 404.1, ZERO_SLACK 336.9, ZERO_HOT 33.7, SHOCK 93.2, HIGH 80.0; total 260.6 min

## summary.json

What `--baseline` reads: T1, T2 and F1 compare with it.

```json
{
 "seeds": 16,
 "policies": {
  "AUTO2": {
   "final_pop_median": 5140877.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 868198.1053085693,
     "budget_revenue_sum": 2353862237.404755,
     "cb_remittance_share": 0.00036883981208084586,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2121211.26625285,
     "budget_revenue_sum": 5964749.319991251,
     "cb_remittance_share": 0.35562454555189277,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 287438.21055738,
     "budget_revenue_sum": 7938264328.559554,
     "cb_remittance_share": 3.6209201238520285e-05,
     "bank_failures": 2
    },
    "3": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2016.812178472,
     "budget_revenue_sum": 7936778967.95386,
     "cb_remittance_share": 2.541096566523061e-07,
     "bank_failures": 9
    },
    "4": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 529390.6414175649,
     "budget_revenue_sum": 4199040483.156474,
     "cb_remittance_share": 0.0001260741932689382,
     "bank_failures": 9
    },
    "5": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1183349.3360189553,
     "budget_revenue_sum": 5598493050.394143,
     "cb_remittance_share": 0.00021136926050763707,
     "bank_failures": 6
    },
    "6": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 629.3764206853,
     "budget_revenue_sum": 6287407997.132122,
     "cb_remittance_share": 1.0010109427802009e-07,
     "bank_failures": 14
    },
    "7": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2173403.30272778,
     "budget_revenue_sum": 1936624593.929947,
     "cb_remittance_share": 0.0011222636072783438,
     "bank_failures": 11
    },
    "8": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 3881030.5503861387,
     "budget_revenue_sum": 7961216816.522831,
     "cb_remittance_share": 0.00048749213089277867,
     "bank_failures": 16
    },
    "9": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 511252.608954112,
     "budget_revenue_sum": 7234081574.331363,
     "cb_remittance_share": 7.06727735512668e-05,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 7980623.548335713,
     "budget_revenue_sum": 10983051872.056257,
     "cb_remittance_share": 0.0007266307799784227,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1333937.4532868,
     "budget_revenue_sum": 2305686846.7480736,
     "cb_remittance_share": 0.000578542335516281,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1250.0875288286,
     "budget_revenue_sum": 5524191172.908879,
     "cb_remittance_share": 2.2629331420663705e-07,
     "bank_failures": 8
    },
    "13": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 9666467.841451978,
     "budget_revenue_sum": 4338522933.051508,
     "cb_remittance_share": 0.002228055029468993,
     "bank_failures": 5
    },
    "14": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 1306519.33325969,
     "budget_revenue_sum": 6613574485.531115,
     "cb_remittance_share": 0.0001975511633108594,
     "bank_failures": 6
    },
    "15": {
     "window_start": 2,
     "window_end": 2400,
     "months_recorded": 2399,
     "cb_remitted_sum": 2294280.759677094,
     "budget_revenue_sum": 1777692243.4618628,
     "cb_remittance_share": 0.0012905950217846657,
     "bank_failures": 1
    }
   }
  },
  "ZERO_SLACK": {
   "final_pop_median": 3085387.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1202830.6477365692,
     "budget_revenue_sum": 807901969.4057553,
     "cb_remittance_share": 0.0014888324243364575,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 450007.42559165,
     "budget_revenue_sum": 1906522.338711251,
     "cb_remittance_share": 0.23603574763033766,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 287438.21055738,
     "budget_revenue_sum": 2542225192.2795544,
     "cb_remittance_share": 0.00011306559758368252,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2016.812178472,
     "budget_revenue_sum": 3401988485.19386,
     "cb_remittance_share": 5.928333347539456e-07,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 529390.6414175649,
     "budget_revenue_sum": 1949901817.186474,
     "cb_remittance_share": 0.00027149605008390944,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1681908.6606490554,
     "budget_revenue_sum": 2539385513.734143,
     "cb_remittance_share": 0.0006623289971343596,
     "bank_failures": 6
    },
    "6": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 257853.5895136853,
     "budget_revenue_sum": 2083417157.172122,
     "cb_remittance_share": 0.0001237647432373442,
     "bank_failures": 6
    },
    "7": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1477326.12167568,
     "budget_revenue_sum": 530982956.922947,
     "cb_remittance_share": 0.0027822477207871295,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1694786.051824139,
     "budget_revenue_sum": 1731084948.122831,
     "cb_remittance_share": 0.0009790311293861955,
     "bank_failures": 17
    },
    "9": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 511252.608954112,
     "budget_revenue_sum": 2351181328.661363,
     "cb_remittance_share": 0.00021744499359613062,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 5609688.396535713,
     "budget_revenue_sum": 6008805122.366258,
     "cb_remittance_share": 0.0009335780213032815,
     "bank_failures": 2
    },
    "11": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 729818.900803,
     "budget_revenue_sum": 751528314.6480734,
     "cb_remittance_share": 0.0009711129794820312,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 349776.7071951286,
     "budget_revenue_sum": 1329817866.5398798,
     "cb_remittance_share": 0.0002630260248384467,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 9666783.626136178,
     "budget_revenue_sum": 1903978594.8615077,
     "cb_remittance_share": 0.005077149318918328,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 2142684.2319369,
     "budget_revenue_sum": 3062871754.8811145,
     "cb_remittance_share": 0.0006995670741101821,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 2040,
     "months_recorded": 2039,
     "cb_remitted_sum": 1185762.4588610937,
     "budget_revenue_sum": 429687170.24786276,
     "cb_remittance_share": 0.002759594749308184,
     "bank_failures": 1
    }
   }
  },
  "ZERO_HOT": {
   "final_pop_median": 4001.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 468.1477584184,
     "budget_revenue_sum": 70030.327652638,
     "cb_remittance_share": 0.0066849288602573755,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 453.4710928072,
     "budget_revenue_sum": 44114.072068751,
     "cb_remittance_share": 0.010279511084364947,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 238.8742154726,
     "budget_revenue_sum": 76298.750245858,
     "cb_remittance_share": 0.003130774943270682,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 72999.766939259,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "4": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 636.2633836225,
     "budget_revenue_sum": 106197.167214038,
     "cb_remittance_share": 0.0059913404501659205,
     "bank_failures": 1
    },
    "5": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 426.344515848,
     "budget_revenue_sum": 45056.317569951,
     "cb_remittance_share": 0.009462480265638442,
     "bank_failures": 2
    },
    "6": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 426.887090978,
     "budget_revenue_sum": 98406.194554208,
     "cb_remittance_share": 0.004338010355057934,
     "bank_failures": 2
    },
    "7": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 43417.936594719,
     "cb_remittance_share": 0.0,
     "bank_failures": 4
    },
    "8": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 88.2530204398,
     "budget_revenue_sum": 51359.632745018,
     "cb_remittance_share": 0.0017183343361885845,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 135.79241519081,
     "budget_revenue_sum": 115722.367441521,
     "cb_remittance_share": 0.0011734327441877748,
     "bank_failures": 3
    },
    "10": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 632.6901307859,
     "budget_revenue_sum": 58591.907842258,
     "cb_remittance_share": 0.010798251056941818,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 71247.640387159,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 236.383533759,
     "budget_revenue_sum": 75202.105564138,
     "cb_remittance_share": 0.0031433100441236234,
     "bank_failures": 2
    },
    "13": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 496.39212212842,
     "budget_revenue_sum": 44476.084512851,
     "cb_remittance_share": 0.011160877302159807,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 398.8884305537,
     "budget_revenue_sum": 89717.473533058,
     "cb_remittance_share": 0.0044460506392517,
     "bank_failures": 4
    },
    "15": {
     "window_start": 2,
     "window_end": 402,
     "months_recorded": 401,
     "cb_remitted_sum": 897.15549023886,
     "budget_revenue_sum": 53234.505482659,
     "cb_remittance_share": 0.016852894229121864,
     "bank_failures": 1
    }
   }
  },
  "SHOCK": {
   "final_pop_median": 68319.0,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2134.1337365692198,
     "budget_revenue_sum": 1226551.215548238,
     "cb_remittance_share": 0.0017399466973055135,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7816.14574887,
     "budget_revenue_sum": 125832.172594251,
     "cb_remittance_share": 0.062115638534457784,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2664.36122906,
     "budget_revenue_sum": 1978296.792924358,
     "cb_remittance_share": 0.0013467955054011322,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 49715.135687372,
     "budget_revenue_sum": 2960848.225690159,
     "cb_remittance_share": 0.016790842318769532,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 29456.983374754,
     "budget_revenue_sum": 4555009.898214138,
     "cb_remittance_share": 0.006466941682454535,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 3690.3384029044,
     "budget_revenue_sum": 1282452.759979951,
     "cb_remittance_share": 0.0028775628374507083,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 629.3764206853,
     "budget_revenue_sum": 1541691.405951908,
     "cb_remittance_share": 0.00040823761373742323,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 712.099836188,
     "budget_revenue_sum": 689788.203292319,
     "cb_remittance_share": 0.0010323456283960627,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1363.1741778389999,
     "budget_revenue_sum": 707053.019237018,
     "cb_remittance_share": 0.0019279659951243872,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 7015.924728692,
     "budget_revenue_sum": 3239983.821726121,
     "cb_remittance_share": 0.0021654196794582215,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 2184.300300713,
     "budget_revenue_sum": 2041106.023607958,
     "cb_remittance_share": 0.0010701552371355629,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 362420.868620459,
     "cb_remittance_share": 0.0,
     "bank_failures": 1
    },
    "12": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1250.0875288286,
     "budget_revenue_sum": 518297.671963738,
     "cb_remittance_share": 0.002411910368210299,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 1361.891176788,
     "budget_revenue_sum": 1435330.817188751,
     "cb_remittance_share": 0.0009488343456983733,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 14409.899631679,
     "budget_revenue_sum": 3587605.976468258,
     "cb_remittance_share": 0.0040165781098024924,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 840,
     "months_recorded": 839,
     "cb_remitted_sum": 4231.2982262397,
     "budget_revenue_sum": 291437.471786759,
     "cb_remittance_share": 0.014518717172154465,
     "bank_failures": 1
    }
   }
  },
  "HIGH": {
   "final_pop_median": 26790.5,
   "runs_with_findings": 0,
   "audit_months_failed": 0,
   "bank_observations": {
    "0": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2134.1337365692198,
     "budget_revenue_sum": 289730.720915238,
     "cb_remittance_share": 0.007365921466069074,
     "bank_failures": 1
    },
    "1": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 10881.46539573,
     "budget_revenue_sum": 103516.315730251,
     "cb_remittance_share": 0.1051183605112606,
     "bank_failures": 1
    },
    "2": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1306.19456064,
     "budget_revenue_sum": 383987.220790358,
     "cb_remittance_share": 0.0034016615395467313,
     "bank_failures": 1
    },
    "3": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2016.812178472,
     "budget_revenue_sum": 875842.126830159,
     "cb_remittance_share": 0.0023027120033278494,
     "bank_failures": 4
    },
    "4": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 993.267507334,
     "budget_revenue_sum": 1052313.267361138,
     "cb_remittance_share": 0.0009438895604013378,
     "bank_failures": 5
    },
    "5": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 3725.5567591754,
     "budget_revenue_sum": 396152.276716951,
     "cb_remittance_share": 0.009404355289966675,
     "bank_failures": 5
    },
    "6": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 705.0832291253,
     "budget_revenue_sum": 334962.153277908,
     "cb_remittance_share": 0.0021049638659932837,
     "bank_failures": 1
    },
    "7": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 123.85313289,
     "budget_revenue_sum": 175987.893692919,
     "cb_remittance_share": 0.0007037593910073788,
     "bank_failures": 2
    },
    "8": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1885.9926586689999,
     "budget_revenue_sum": 233216.798624018,
     "cb_remittance_share": 0.008086864538902772,
     "bank_failures": 1
    },
    "9": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2454.535885982,
     "budget_revenue_sum": 712052.272485121,
     "cb_remittance_share": 0.0034471287865081414,
     "bank_failures": 4
    },
    "10": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 2184.300300713,
     "budget_revenue_sum": 325409.642007958,
     "cb_remittance_share": 0.006712463365358984,
     "bank_failures": 1
    },
    "11": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 0.0,
     "budget_revenue_sum": 196919.539748459,
     "cb_remittance_share": 0.0,
     "bank_failures": 0
    },
    "12": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1250.0875288286,
     "budget_revenue_sum": 184389.508444738,
     "cb_remittance_share": 0.006779602263559666,
     "bank_failures": 1
    },
    "13": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 854.823506798,
     "budget_revenue_sum": 243465.841694751,
     "cb_remittance_share": 0.00351106134991104,
     "bank_failures": 1
    },
    "14": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 1378.09007898,
     "budget_revenue_sum": 668361.138183258,
     "cb_remittance_share": 0.0020618943865077645,
     "bank_failures": 5
    },
    "15": {
     "window_start": 2,
     "window_end": 720,
     "months_recorded": 719,
     "cb_remitted_sum": 9236.9323583873,
     "budget_revenue_sum": 138161.162233759,
     "cb_remittance_share": 0.0668562149380233,
     "bank_failures": 1
    }
   }
  }
 },
 "takeoffs": 15,
 "criteria": {
  "AUTO2/A1": {
   "class": "info",
   "value": "2.54% [2.08% to 2.98%]",
   "verdict": "PASS"
  },
  "AUTO2/A2": {
   "class": "info",
   "value": "23 [13 to 39]",
   "verdict": "FAIL"
  },
  "AUTO2/A3": {
   "class": "info",
   "value": "0 [0 to 16]; 100.00% [95.20% to 100.00%]",
   "verdict": "FAIL"
  },
  "ZERO_SLACK/S1": {
   "class": "info",
   "value": "2.71% [-0.02% to 5.10%]",
   "verdict": "PASS"
  },
  "ZERO_HOT/H1": {
   "class": "info",
   "value": "1.48% [-1.41% to 5.32%]; 0.59% [-2.78% to 6.20%]; -4.10% [-7.52% to 6.53%]",
   "verdict": "RETIRED"
  },
  "ZERO_HOT/H2": {
   "class": "info",
   "value": "-1.14% [-4.43% to 3.77%]",
   "verdict": "VACUOUS"
  },
  "SHOCK/K1": {
   "class": "info",
   "value": "20.89% [16.63% to 23.49%]",
   "verdict": "PASS"
  },
  "SHOCK/K2": {
   "class": "info",
   "value": "1.51% [-1.21% to 5.22%]; -0.21% [-0.68% to 1.07%]",
   "verdict": "PASS"
  },
  "HIGH/R1": {
   "class": "info",
   "value": "-3.33% [-5.48% to 0.04%]",
   "verdict": "PASS"
  },
  "HIGH/R2": {
   "class": "info",
   "value": "0.56% [-3.68% to 5.89%]",
   "verdict": "PASS"
  },
  "HIGH/R3": {
   "class": "info",
   "value": "-3.80% [-4.95% to 2.53%]",
   "verdict": "PASS"
  },
  "ALL/T1": {
   "class": "info",
   "value": "15/16 (m734 [684 to 1,145])",
   "verdict": "PASS"
  },
  "AUTO2/T2": {
   "class": "info",
   "value": "5,140,877 [17,570 to 7,098,691]",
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
   "value": "3,085,387 [10,396 to 5,571,254]",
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
   "value": "4,002 [2,797 to 7,966]",
   "verdict": "FAIL"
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
   "value": "68,319 [5,664 to 156,909]",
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
   "value": "26,790 [5,648 to 63,649]",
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
