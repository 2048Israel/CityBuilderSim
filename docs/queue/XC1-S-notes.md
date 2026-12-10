# XC1-S — the currency's balance pull, studied again

The study requested by XC1's queue row and `spec-wealth.md` §§2.5 and 4.
No game source changes ship. The measuring observer and candidate changes
exist only in `target/xc1-tree`, a detached scratch checkout. Main was fetched
and merged before work; its starting commit was `98a7b0ab5` (0.9.310).

## Decisions and source checks

- ★ Compare three rules, not two: main's capped level, the original
  `make-fx.py` pull at its defaults, and the existing level with only its
  clamp removed. Removing the cap and changing a level into accumulated
  pressure are different interventions. At a constant overall surplus/GDP
  `S`, the pull tends to `-.025*S/(1-2^(-1/120))`, about `-4.34*S` logs;
  main's unclamped rule tends to `-.5*S`. The old prototype multiplies the
  long-run balance sensitivity by 8.68 before any endogenous feedback.
- ★ Retain the historical prototype's ±4 guard for its faithful rerun;
  report any time it binds. It removes the ±.20 cap but is not literally an
  unbounded integrator. The proposed level prototype has no balance cap.
- ★ Use current `LongPlaytest`, 2,400 months, seeds 0–3, with the same
  autopilot at 2% as the wealth study. Its full audits, findings and save
  checks stay intact. The observer reads completed monthly flows; it never
  reconstructs them from ending stocks. Last-year ratios use the sum of
  those twelve GDP months.
- ★ Do not make a persistent current-account surplus a failing assertion.
  SNB's evidence permits appreciation alongside persistent surplus. Compare
  the overall balance including private capital flows, and distinguish a
  depressed real economy from mechanical accumulation in the exchange rule.
- The source helper read the float and external trade/income paths using
  guarded `Where` calls and reported in fifteen lines. It changed no source.
  It found: reserve interest is accumulated in vault units but is absent
  from `MoneyAudit`'s balance; business foreign interest has a matching
  reinvestment outflow; household foreign interest is paid home; fund
  transfers are domestic. None should be relabelled as an export.

## Runs and checks

`./batch-check.sh --fast`: green; compile, maps, Stale (zero firm findings),
no generated changes. The runner first used `07981aba1` as its scratch
checkout base; that was a docs/script-only commit over `98a7b0ab5`, later
amended to `deb6b19a2` to fix the commit-message newlines. The source and
experiment are identical. The result files preserve the actual scratch id.

The runner guards every Java/Maven launcher with a fresh PowerShell
`Get-Counter '\Memory\% Committed Bytes In Use'` reading below 80%, records
its PID, and tightens only scratch `tools/check-box.sh`'s admission from 85
to 80. `LongPlaytest` asks that admission again before the harness starts.
All runs are laptop-only and serial through `batch-check.sh --here
LongPlaytest`. Each run keeps its launcher log, full harness log, monthly
observations, detailed audit lines and result manifest under
`target/xc1-runs/<variant>-<seed>/`. Completed runs are resumable. No box,
ensemble, gate dry run or real save slot is used.

The only intended non-Markdown additions are
`docs/studies/wealth/xc1.py` and `docs/studies/wealth/out/xc1.txt`.

The main and branch `src` tree ids were both
`2c185d45076a47bee3017a03d05da7420eddb182` before the experiments.
Data SHA-256, checked while seed 0 ran:

- `earth-2.bin`: `c897b2421d0b742899c034eeba84a4668f6534cae85e9c5500fa9a26172ae33b`
- `world-1.bin`: `fbd11a6a3b880ffeeae4e5c07e7a9d950b3d28f17f7c77656aea7a1071a6fcc1`

Baseline seed 0 completed all LongPlaytest checks, exit 0, in 2,623 seconds,
through month 2,405. At exactly 2,400: population 4,430,535, rate/parity
.8307841; the last twelve months had trade +44.1494%, income −18.2010%,
financial +3.5768%, overall +29.5252% of GDP. Every monthly audit and reload
passed. Main's late surplus is principally trade, with foreign dividends
offsetting part of it, not treasury income abroad. Household repatriation
was +29.9913% of GDP and buybacks abroad −25.3215%: net financial flow is a
small difference between large flows.

★ After that 44-minute baseline, take the two seed-0 counterfactuals before
the other baseline seeds, to establish whether the candidate is viable
early. The original runner PID 30300 and its tree were ended by their own
PID; the incomplete main-1 case has no completion manifest and will be
rerun. No completed case was discarded. The pair's runner PID is 32912;
all JVM admission remains below 80% and serial. The runner now has an
explicit `--base` option, so later reproduction can select the public
source commit rather than depend on the amended docs-only scratch commit.
The full first case took 44 minutes, so the brief's explicit exception was
asked by bus once: "XC1-S box?" (20261210-052306-410-XC1-S-6cce).
The laptop pair continues while that answer is pending; no box run is
authorized or started by the request alone.
The orchestrator's reply (20261210-052328-262-orchestrator-55e0) kept the
study on the laptop, prioritized uncapped seeds 0 and 1, and explicitly
allowed **two** study JVMs below **75%** committed memory. That resource
authorization replaces the brief's one-at-a-time limit for these runs.
Seed 1's historical pull started in its own scratch lane `target/xc1-one`
under runner PID 40928, at 49.44% committed. Both lanes now guard every
launcher and each LongPlaytest admission below 75%; assertions are unchanged.
Frozen input copies under `target/xc1-inputs` were checked against both
recorded SHA-256 values before the next variant starts. Guarded launchers
rewrite the two data properties to these copies, so WD1 cannot change the
dataset between cases; new preparations verify the hashes and refuse a
different input. The original data files are only read, never changed.

The source-only fixture audit found `WealthRun`'s "line for line" claim
stale: it retains `founding()`'s modern fitted city, no automatic works or
periodic ground look/childcare, no save/reload rounds, and direct retirement
instead of the current household-title-aware demolition. ★ Keep the
brief's full current LongPlaytest fixture for every controlled comparison;
do not attribute differences from the old §2.5 absolute figures solely to
HL1/RB1/GV1/household/wage prerequisites. The original currency patch itself
is unchanged. This limitation is explicit in the study.

## Historical pull seed 0

Historical pull seed 0 finished through 2,402, exit 4. Its sole new finding
was PW8's median modern household-power share: 5.93% against the existing
1–4% calibration band (no year exceeded its 8.71% country ceiling).
Conservation and save/reload checks passed. ★ Keep that rejected prototype
red; do not alter PW8 or queue a hypothetical fix for code that will not
ship. The helper traced the ratio to constrained consumption versus a home
bill in a stunted economy; a ratio over 4% is not physically impossible.

At 2,400 the pull had 57,582 people, rate/parity .4956428, trade +.65875%,
income −3.82166%, financial +12.11363%, overall +8.95071% of last-year GDP.
Its current account was in deficit, not persistent surplus. Household
principal coming home (+13.0519% of GDP) dominated the financial inflow;
buybacks abroad (−3.8557%) partly offset it. It grew from 7,744 at 1,200 to
57,582 at 2,400, its population peak through the horizon. Its deepest
drawdown was 22.50%, from 6,027 at 194 to 4,671 at 345. `balanceReached`
bottomed at −1.97115 at 351 and never reached the ±4 guard. This is a severe
growth penalty beside main, not a terminal population collapse.

Early pressure is financial too: months 109–120 had trade +32.726%, income
+2.830%, financial +120.484% of GDP, including households' repatriation
+89.748%. By 349–360, outward household investment of 190.836% of GDP helped
turn financial flow to −215.805% and overall balance to −175.860%, despite
trade +36.809%. The corrective outflow exists; the historical rule carries
the earlier pressure for its ten-year half-life. These figures are from
actual monthly flow sums, not inferred from ending wealth.

## Historical pull seed 1

Historical pull seed 1 passed the full harness, exit 0, through 2,405 in
1,667.8 seconds. At exactly 2,400: population 184,519, rate/parity .4519396;
last-year trade +29.4329%, income −8.6817%, financial +.1499%, overall
+20.9011% of GDP. Its population grew from 12,837 at 1,200 and was at its
maximum at 2,400. Its largest earlier drawdown was 8.3071% (6,344 at 318
to 5,817 at 339). The ±4 guard never bound; PW8's median was 3.20%, green.
Source helper: no uninterrupted terminal spiral on either priority seed;
seed 1's remaining pressure is trade, seed 0's is repatriated principal.

The seed-1/2 main and level cases then start under runner PID 30672 in the
same isolated `one` lane, at 50.90% committed; the `tree` lane continues
level seed 0. Only two simulations are admitted at once.

## Uncapped level seed 0

Passed the full harness, exit 0, through 2,405 in 1,960.6 seconds. At exactly
2,400: population 4,265,634, rate/parity .7426833; last-year trade +52.9362%,
income −12.1214%, financial −.5716%, overall +40.2432% of GDP; treasury
1.4853 years of GDP. Money audits and every reload pass; PW8 median 2.09%.
The raw target passed the former ±.20 boundary in 307 months through 2,400,
ranging from −2.83620 to +.50084; reached pressure −2.11444 to +.49730.
Hence the experiment genuinely removes an active bound. Population at 2,400
is 96.096% of its 4,438,931 peak at 2,385 and 96.278% of paired main0's.
The minimum pressure can be sharp, but is not accumulated for ten years.
Remaining matched seeds must establish the proposal's scope.

Runner PID 36380 then takes main/pull/level seed 3 in the `tree` lane,
starting at 52.29% committed. After its trio, that lane still owes pull
seed 2; the `one` lane owns main and level seeds 1 and 2.

## Main seed 1

Passed the full harness, exit 0, through 2,405 in 2,242.8 seconds; PW8
median 2.00%. Every audit and reload passed. At exactly 2,400: population
4,260,074, rate/parity .9125967; last-year trade +36.7543%, income
−14.4408%, financial −3.7825%, overall +18.5310% of GDP; treasury 1.5982
years of GDP. Pull1 ends 95.6686% smaller and with rate/parity 50.4776%
lower. Its smaller trade surplus does not imply a smaller overall balance:
income and financial outflows offset less in the pull run.
The `one` lane has moved to main seed 2 without starting a third simulation.

## Main seeds 2 and 3

Both passed the full harness, exit 0, through 2,405: no findings, every
monthly audit and reload green. PW8 medians were 2.29% and 3.69%, with no
year over the 8.71% ceiling. Main2 took 2,274.6 seconds; main3 3,198.5.

At exactly 2,400, main2: population 5,122,595, rate/parity 1.0697965;
last-year trade +51.1695%, income −19.2532%, financial +10.1121%, overall
+42.0285% of GDP; treasury 1.5713 years of GDP.
Main3: population 6,719,648, rate/parity .6999844; trade +65.3935%, income
−18.4454%, financial −4.9252%, overall +42.0229%; treasury .7493 years.
Thus every matched baseline is green; residual prototype findings can be
compared with their own seed rather than assigned to a different city.

## Main moved while the study ran

Fetched and merged `origin/main` again at 07:25, including LP4's
`1c938305f` (0.9.311), merge `07d1620bf`. ★ Keep every experiment on the
same recorded 0.9.310 source and hashed inputs instead of mixing releases
within a comparison. The publication branch includes shipped main; the
scratch checkouts remain at their controlled source base. XC1's actual
implementation must revalidate on its own build-time main. This study
changes no game source relative to the main it publishes onto.

## Historical pull seed 3 and uncapped level seed 1

Both passed every unchanged check, exit 0, through 2,405, with every audit
and reload matching. Pull3 took 1,905.4 seconds, PW8 median 1.62%; level1
took 2,215.2 seconds, median 2.45%. Neither had a numerical-rate-guard
finding; pull3's ±4 guard bound zero times.

At 2,400 pull3: population 1,943,893 (28.9285% of main3), rate/parity
.3101096; last-year trade +37.8191%, income −10.0328%, financial −1.8843%,
overall +25.9020% of GDP; treasury 2.2245 years. Population grew from
106,439 at 1,200 to 427,406 at 1,800 and its peak at 2,400.

Level1: population 4,212,568 (98.8849% of main1), rate/parity .9668979;
trade +11.7009%, income −15.3209%, financial −8.8831%, overall −12.5031%;
treasury .4710 years. Its population grows from 110,255 at 1,200 through
1,014,827 at 1,800 to its peak at 2,400. Its reached pressure ranges from
−2.08899 to +.49412; it has no ±4 balance clamp. The final currency is
slightly weaker than main1's, consistent with the changed overall flow.
The three remaining cases are level2, level3 and the unscheduled pull2;
the first lane to become free takes that last pull.

## Final cases and admission conditions

All twelve currency cases reached the requested horizon. **Every money,
household, goods/utility and reload identity passed in every case.** Nine
complete harness verdicts are green. The three original findings remain:

| case | exact finding | owner/status |
|---|---|---|
| pull0 | PW8 median household-power share 5.93%, outside 1–4% | rejected historical treatment; kept red |
| level2 | same PW8 median, 5.31%; no year over 8.714% | actual cost/basket context unresolved; PWP1 with HDY1 |
| level3 | a building on the map moved, m1802: 77/17,797 boxes in district (−4,3), including 43 Houses, 8 Convenience Stores, 4 Low-Rise Apartments and 1 Large Childcare Centre | unchanged-carry placement class, MPL1/BMV1 |

Level2, exit 4: 1,719,419 people, rate/parity 1.0328716 at 2,400;
last-year trade +51.1613%, income −15.4423%, financial −12.9902%, overall
+22.7289% of GDP; treasury 1.0306 years. It is 33.5654% of main2, a material
growth lag. Yet it grows 55,905→290,172→1,719,419 at 1,200/1,800/2,400,
ending at its population peak. Its largest earlier drawdown is 12.7694%
(2,459 at 86 to 2,145 at 107). Raw target crosses the former ±.20 in 283
months, range −2.76593 to +.49849; reached −2.06408 to +.49312. No numeric
rate-guard finding. The power red is neither waived nor called noise.

Level3, exit 4 solely for the MPL1 class: 6,240,540 people (92.8700% of
main3), rate/parity .6155098. Trade +69.1939%, income −13.0786%, financial
−4.2277%, overall +51.8876%; treasury 1.0567 years. Target crosses the old
bound in 236 months, reached −2.04045 to +.27895. PW8 median 2.29%, green.
This layout finding cannot be mended by changing an FX coefficient or
relaxing standing-box stability; its source area is unchanged by the prototype.

Pull2, exit 0 through 2,405 in 2,090.6 seconds: 652,677 people at 2,400,
rate/parity .4947430, trade +35.7582%, income −6.0029%, financial +2.4661%,
overall +32.2214%; treasury 2.0095 years. It is 12.7411% of main2, but grows
43,106→144,631→652,677 at 1,200/1,800/2,400, its peak. The ±4 guard never
binds. PW8 median 2.03%, every original check green. Runner 28804 started
in freed lane `one` at 57.21% committed; the seed-3 runner finished too.

★ Recommend only the direct unclamped level, without a new response curve
or slower/stronger accumulation. Do **not** call it unconditionally
ship-admitted: PWP1/HDY1 must settle the power context, and MPL1 owns the
map class. These are existing queued owners, not new duplicate rows. The
implementation brief is concrete about those admission conditions and
requires fresh validation on its build-time main. No decision waits on
Jerus and no check weakening was requested or performed.

## Power control and the corrected source reading

The helper corrected its early wording: the log's Diesel label is the
dearest plant that actually generated, not the tariff setter. The tariff
is annual kWh-weighted actual service cost, including both wires and
used/useful capital and repairs. No duplicate charge was demonstrated;
tariff divided by kept cost is not a valid independent ordinary-price
control. Do not qualify a city solely by that label or markup.

The separate scratch `HomePowerCheck` retains all 159 original assertions
and adds nine matched coal/diesel controls; **168/168 passed, batch-check
exit 0**. Both serve 100 MW mean / 187.519730 MW peak-plus-reserve demand,
full staffing, common wires/free 10 MW, their own fuel quotes and independent
catalog capital/repairs sums. At EIA's 899.25 kWh/home/month and the archived
BLS 2023 US$77,280 annual CU budget, model-CPI adjusted to 2025:

| fleet | tariff US$/kWh | bill/home/month | share of common US$6,804.395508 budget |
|---|---:|---:|---:|
| coal | .172469481 | 155.093181 | 2.27931% |
| diesel | .300119599 | 269.882550 | 3.96630% |

This positively proves higher diesel cost/bill/burden and holds billing,
settlement and saved-tariff equalities. The existing live-town cash,
utility receipts, conservation and reload assertions also ran. The pair
is a dispatch/billing control, not dynamically matched cities; the BLS
budget is broader than the played city's endogenous consumption. It does
**not** reproduce >4%, validate 5.31%, or remove level2's red. DOE rural
Alaska full-cost/subsidy evidence supports investigating context, not an
automatic exception. Sources and caveats are in the study.

The tested helper payload is embedded in `xc1.py` as `power-control`, with
no extra tracked non-Markdown file. Full control log:
`target/xc1-power-control.txt`; the measured extract is appended to
`docs/studies/wealth/out/xc1.txt`. An integrated CLI replay validates that
entry point after embedding; it retains every original assertion.

## Publication checks

The branch changes no game source relative to the publication main.
`tools/pick.sh origin/main HEAD` reported NONE and "review not needed — no
money, saves or threading in the diff". This is the study, not XC1's model
change: no ensemble or box run is owed. The twelve
currency runs and power control were laptop-only; the later dual-lane
authorization and all fresh admission readings are recorded above.
Final `./batch-check.sh --fast`: exit 0, compile OK, maps regenerated,
Stale zero firm findings. The guarded final wrapper PID was 38084,
started at 47.97% committed. The integrated `power-control` CLI replay
also returned exit 0 (runner PID 39460, started at 55.97%): same 168 checks
and unchanged fixture payload, verified byte-for-byte as a Python literal
against the tested helper payload. Python compilation, CLI help and the
explicit UTF-8/LF `report --output` path pass. There are no prototype
assertion waivers. Final `./batch-check.sh --pick`: exit 0, NONE of 319
harnesses selected, compile/maps green, Stale zero firm findings and no
generated changes. Wrapper PID 35148 started at 51.40% committed. Review
line: "not needed — no money, saves or threading in the diff". LF endings
and `git diff --check` pass. Both final wrappers and every study/helper
job had ended at the provisional handoff; no ensemble was requested or run.
The orchestrator subsequently requested the laptop gate dry run recorded below.

For the publisher: retain the existing XC1 id; its build brief is now
`docs/studies/spec-xc1.md#xc1s-implementation-brief`, also linked from its
existing spec-wealth entry. Its stated admission owners are PWP1/HDY1 and
MPL1. No new Queued rows are introduced; no row belongs after `### UI`.

## Final placement-owner correction

The last owner audit corrected the helper's initially broad RIM1 attribution.
The 77 level3 moves are outside spill districts with unchanged carry;
`layoutCompare()` already excludes count reductions, new run/highway
collisions and new mine-ground displacement. BMV1 documents the same
district (−4,3) and recurring first pair of a layout window at 2,001→2,002.
**MPL1's BMV1 member is the correct existing owner.** The placement root
cause remains that owner's fixture work; no evidence ties this residual
specifically to RIM1's packed-rim mechanism. The study/ship references use
MPL1 and preserve the original red. No new queue row or waiver is added.

## Laptop gate dry run

The orchestrator's 09:58 mail accepted `771408a55`, confirmed that the study
needs no review, and explicitly requested a local fresh-clone dry run because the
box was down. Ran `CBS_GATE_HOST= sh tools/gate.sh XC1-S --branch-gate
--dry-run --no-tag` with a 7,200-second outer timeout. The empty host
kept this run on the laptop without a box-unreachable mail. Wrapper PID
11396 started at 46.98% committed; temporary Java/Maven wrappers read
`Get-Counter` afresh before each start, admitted below 85%, and recorded
their exact child PIDs in `target/xc1-gate-pids.jsonl`. The gate used
main's ordinary Earth/world paths, preserving the study's frozen inputs
as separate evidence.

**Gate exit 0 at 10:14:51 AST on 2026-12-10.** The fast check returned 0
in 171 seconds: compile OK in 98 seconds, maps regenerated, Stale zero
firm findings (258 soft). The pick was NONE of 319 harnesses; review was
not needed because no money, saves or threading changed. No harness
suite, ensemble or box run was owed. The log's missing XC1-S Queued-row
notice is informational: this study was started under the existing XC1
requirement. No assertion was weakened or waived.

Kept run:
`C:/Users/Jerus/AppData/Local/Temp/cbs-gate-XC1-S-DCgSaayN`, including
`ship.log` and the completion evidence. It tested main
`1c938305f3998b12306ad79d6b4e977747577a9d` and branch
`771408a55cc8bfa4860eabc34b21720c747304c6`. The local wrapper log is
`target/XC1-S-dry.txt`. Only this notes file and the ship file change after
the dry run; the readiness marker is removed last in its own commit.
The completion record says `fast 0`; `checks.complete` exists, unnamed
reds are empty, and before/after HEAD and refs match. The wrapper, ship
and all recorded Java/launcher PIDs have ended; the read-only verdict
helper has ended too. The fresh clone was restored without publication.

## For the manual

This study changes no player behaviour. XC1's proposed implementation should
explain that a continuing surplus can support a continuing premium without
forcing another appreciation of the same amount every month.
