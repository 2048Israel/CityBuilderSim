# CBAC1: the central bank's paper at amortised cost

Builder: Claude (Opus); finishing builder: Codex (GPT-6.1-Sol), bus CBAC1cx.
Branch batch/CBAC1. Brief: docs/queue/BPM1-notes.md, call4 and section2.
★ marks a design call.

## Scope after the split go (12-05, 22:10)

CBAC1 ships the paper accounting alone. The starter's split go is
20261205-220914-520-orchestrator-72db. Before any removal, the complete head
**5f41fee52588cee739a46ec9f5839d0facc47f8a** was pushed and verified as
**origin/wip/ASH2-N**. It preserves the learning code, all three gate trials,
full diagnostic sources/results, probes and prior notes. The immutable
[checkpoint](https://github.com/2048Israel/CityBuilderSim/tree/5f41fee52588cee739a46ec9f5839d0facc47f8a)
is the record of that work. No trial or finding is discarded.

Main **d76c762e4 /0.9.285** is merged. ★ Split by file/hunk rather than whole
commit: 6ca15e9c3 contains both accounting-check repairs and the neutral.
Keep the purchase/sale/call accounting, interest method, carried column,
cost labels and PAPER_ACCRETED ratio row from the first review's mends.
ASH2-N's state, gates, rule/path changes, UI, native save keys and its
learning/shock/stock harness leave this tree. Their experiments are preserved
on wip/ASH2-N and summarized in the existing ASH2-N brief.

The code split is **55e70ef38**, removing only the neutral half,32 insertions/
993 deletions across11 files. The [static proof](CBAC1-neutral-proof.txt)
and [paired bytes/hashes](CBAC1-neutral-proof.json) compare against main
d76c762e4:18 neutral ranges match exactly; each of the four shared files
equals main plus only the17 retained paper hunks. Root independently checked
the applied shared-file hashes and that the ten paper-only files match the
preserved WIP bytes. The seven exclusive ASH2-N paths have no diff from main
(six files restored whole; NeutralRateCheck absent in both).

Named restored members: NEUTRAL_RATE declaration/documentation;
ruleMonth(double,double); advisedPolicyRate(double,Strictness);
ruleRate(double,double) and static ruleRate(double,double,Strictness);
neutralRate(); PathEntry fields/constructor; pathFor(double); expected-policy
path lookup/generation; Game's policy call, save and load neutral ranges;
CentralBankCheck.LooseMonths/tallies and the AllChecks registry range.
No learning state, labour trend, annual gate or learned-neutral save key
remains. DataSave, PolicyPreview, RateRuleCheck, SaveFileCheck,
CurrencyCheck and ui/PolicyScreen are main's whole bytes. The paper's native
save/old-width and accounting-check repairs from6ca15e9c3 remain unchanged.

Runtime validation follows below.
The ship file retires CBAC1 alone; ASH2-N already has its own queued row.
The publisher appends queued rows and cannot update an existing one in place,
so no duplicate ASH2-N row is added: its proposed wording is in the brief and
in an explicit ship-file comment for the orchestrator's existing-row update.

## Accounting evidence retained from the build

The following records describe the paper implementation and its earlier
fixtures. Their checks are rerun on the split tree; earlier timings/results
are not represented as the new split's validation.

## 1. The cause, on main (0.9.256, 2323f9252)

Main's central bank carried its paper at face and booked what it paid over face as a loss on paper the month it bought
(`CentralBank.buyPaper()`: `paperGains -= price - face`). A probe on a copy of main (`target/cbac1/probe/CbacProbe.java`, not
committed): HoldersCheck's reopening town (`reopeningFixture(label, false, PREMIUM_RISE)`), the rates taken back down four points,
then the dial at 30%. **At m64 it bought $47.560865k of face for $48.918353k, a premium of $1.357488k. That month's gains on paper
were -$1.357488k, the whole premium**, beside coupons of $0.153582k and reserves' interest of $2.196641k: a struck loss of
-$3.400547k, all of it carried, its equity $509.681811k to $506.281264k. Its lines' own discount, $0.215801k, was booked nowhere
(main's line carried the bank's discount passed across, not the central bank's cost). The same probe on this tree: gains $0, the
month's step -$0.003885k, the struck loss -$2.046944k, equity $507.634867k, the lines' own -$1.353603k (-1.357488 + 0.003885).
CentralBankCostCheck's own town (the builders' rule off, as HoldersCheck's main has it) bought $7.570913k for $7.646206k at m64;
main would have struck -$1.904883k that month, this tree -$1.829802k.

## 2. The real law

The Federal Reserve carries its securities held outright at amortised cost: face, plus "unamortized premiums" and less
"unamortized discounts", amortised on an effective-interest basis over the life (the H.4.1 release, table 1's lines; the Fed's
annual financial statements, note on SOMA securities). IFRS 9's effective interest rate and ASC 310-20-35-18 are the same method:
a premium or discount is a yield adjustment from the date of purchase, not a gain or loss; a premium on a callable bond is amortised
to the first call (ASC 310-20-35-33), the case BPM1 already wrote for the commercial bank. A sale or a call books its gain against
the carrying amount.

## 3. What changed

Reality rechecked for this split: the [Federal Reserve's2026 SOMA accounting manual](https://www.federalreserve.gov/aboutthefed/chapter-4-system-open-market-account.htm)
records premiums/discounts separately, uses the effective-interest method and realizes gains/losses against cost.
The [FFIEC glossary's callable-security guidance](https://www.ffiec.gov/sites/default/files/data/reporting-forms/FFIEC031_FFIEC041_202503_i.pdf)
requires eligible fixed-date callable premiums to amortise to the earliest call. These support the existing paper laws;
no new calibration or accounting exception is introduced.

- `Debt`: the central bank's own discount is `centralBankCostDiscount` (★ renamed from `centralBankDiscount`: an old save's key is
  not read, so an old save's paper is carried at face, the figure it carried it at, with no conversion code and no format bump),
  signed in `setDiscount`, `reopenForCentralBank`, `addOnForCentralBank` and `sell()`; `bankStep()` generalised to
  `holderStep(own, face)`; `centralBankAccrete()` steps it by the interest method (the straight-line line on it dropped from
  `accrete()`).
- `DebtManager`: `accretedForCentralBank`, struck beside the bank's in `processAllDebts()`; `centralBankUnearnedDiscount()`;
  `centralBankMarkGain()` against what it carries; `centralBankCarriedLadder()` for the ladder.
- `CentralBank`: ★ `paperDiscount`, signed, its book's own discount held beside the lines' (the held pair, as the bank's
  unearned discount is), saved as the array's last slot; `buyPaper` books nothing; `sellPaper(price, face, own)` and
  `paperBoughtBack(price, face, own)` against carrying (two-argument forms pro rata to the book); `takeAccretion(step)` into
  ★ a line of its own, `Line.PAPER_ACCRETED`, in `monthProfit()`; ★ `Sheet.PAPER` stays at face with `Sheet.PAPER_PREMIUM` beside it
  (the H.4.1's shape: face, then the unamortized premiums and discounts); `totalAssets()` at carrying; `redenominate()`.
- `Game`: the open-market operation and the households', businesses' and world's purchases through `Debt.sell()` at cost, the
  sale passing the central bank's own; `callLine` passes its own; `centralBank.takeAccretion(...)` after `bank.takeDiscount(...)`.
- `CentralBankStatements`: the step's income line, the premium's sheet line, the mark and ★ the ladder's gain against what it
  carries (the ladder gains a `carried` column in its record; the screen's columns are unchanged). `ui/CentralBankScreen`: words and
  the figure the ratio and the book card read (`getPaperCarried()`), and the ladder card's sentence, which said "the central bank
  carries its paper at face". No redraw.
- `LongPlaytest`: the held pair joins its monthly audit beside the face pair.

## 4. The checks

**CentralBankCostCheck** (new), ten sections, every one on a fixture of its own in scratch: the purchase books nothing (red on
main: the probe's figures); the interest method struck apart (the treasury's own solver, `Debt.effectiveRateOf`) agrees to 1.7e-15,
the yield level to 2.7e-15 over 21 months, the first step -0.006351 against straight-line's -0.006516; a two-year line carried to its
face exactly, the steps summing to the premium; a sale against carrying (gain $0.336162k where against face it would be $0.603769k:
the premium it still carried counted again); a discount accreting and a call booking the unearned $0.485748k; every purchase path
alone and the played city's (the bank's, the households', the world's); a save to the bit and an old save at face; the statements
under a cent; 58 months each holding the audit, the remittance and the held pair (worst gap 7.1e-15).

Restated to the real law (they asserted the mark against face by name):
- CentralBankCheck 11: "...and the central bank its own against face" is now nothing booked and its own discount the face less the
  price less the step; 12's profit sum carries the step.
- HoldersCheck 4: "...its gain against face in the month's profit" the same.
- CentralBankStatementCheck 5: each rung's gain against what it carries, and the mark against `getPaperCarried()`.
- HoldersCheck and ScaleCheck's lists of Debt's save keys: the renamed key.
- CentralBankPaceCheck 3: a sale's PAPER_GAINS line is the price less what it carried the face at (the face less the own discount
  that went with it, read per piece at the probe); against face it would be $12.328414k where it is $4.710009k, the premium it
  still carried counted again. 7: a save from before CBK2 is from before CBAC1 too, so both sides of its comparison are cut to
  main 0.9.256's width first (`CentralBankCostCheck.beforeCbac1()`: the last slot, PAPER_ACCRETED from both line blocks,
  PAPER_PREMIUM from every month's sheet, main's key on the lines) and only CBK2's parts differ; CBK2's lines are the last of the
  enum before CBAC1's. CentralBankCostCheck's own old save is cut the same way, faithfully.
- CentralBankStatementCheck 6: an array cut where CBK1's slots begin has no slot for the own discount, so it carries its paper at
  face: its assets are the bank's with that discount put back.

Red by mutation (each mutated class compiled apart and put ahead of `target/classes`, `target/cbac1/mut/`): main's booking
(`paperGains -= price - face` in `buyPaper()`) fails CentralBankCostCheck's 25 lines; straight-line for the central bank's step
fails 6 (the step struck apart, the yield level, not straight-line's).

## Validation on the split tree

The static neutral proof above passes. On the source at55e70ef38, local
**--fast and all seven named short calls exit0**: CentralBankCostCheck,
BondPremiumCheck, HoldersCheck, CentralBankStatementCheck, RateRuleCheck,
full SaveFileCheck and CentralBankPaceCheck. Each named suite reports
**1 passed,0 failed** and its exact native success marker. Parent26664
exits0; it ran one named harness per call. Logs are
target/cbac1/split-checks/NAME.txt, NAME-suite.txt and NAME-native.txt;
PID/admission records are beside them. The fresh paper helper's exact-marker
reports are20261205-224509-208-CBAC1-paper-fc29 and
20261205-224532-416-CBAC1-paper-4802.

The printed native OK-status counts are92,193,694,72,190,2228 and157 in
that order. CostCheck audits60 months, its held-pair gap at most
2.84e-14k; Pace audits79 months with worst residual0.000000; Statements'
299 comparisons have none off by more than a cent. Current cost
and every line's own discount cross the save to the bit and play on equally;
SaveFileCheck preserves its cash value through three loads.

**Paper laws red by mutation:** the full unmodified control exits0 with92
OK statuses. Restoring immediate premium booking gives **24 failures**;
straight-line accretion **5**; sale/call gains against face **4**; discarding
saved paperDiscount **3**. Each mutant exits1 on actual assertions, with
no fixture, tolerance or law changed. The control causes a0.500070k purchase
premium on37.466314k face. [Patches, manifest and report](CBAC1-paper-mutations/README.md)
are retained; complete sources/classes, PID/admission records and native
logs are in ../cl-CBAC1-paper/target/paper-mutations/.

All nine mutation JVMs finish (explicit JDK21); OS/counter maxima
51.331/51.402%, all below80% at start. PIDs37516,25420,33680,6780,21924,
36432,13592,37208,36540;3336 frozen class/resource hashes remain unchanged.
Helper report20261205-225121-334-CBAC1-paper-e2e3. No live class/source was
mutated.

**CentralBankCheck exits0 on gatebox**, with the exact native success marker,
**490 OK statuses,0 FAIL**, and suite **1 passed,0 failed in585s**. Box
round trip603s; local/box compiles7s/11s. Remote Earth2/World1 and scratch
tmp=/home/jerus/cbs/runs/check-CBAC1.XAL4pj verify actual box execution,
without fallback. Money/M0 audits pass through the original flow, arrears,
holdings, ceiling, rollover and surplus cases; section22's cumulative119
months are green. Term-face conservation, saves and reform assertions pass.

Parent26692 exits0. Server3798685, runner3798723, watchdog3798724,
AllChecks3800465 and CentralBankCheck3800489 have all exited. The two
status rows were one run's server/watchdog, not duplicate checks; no process
was ended. Other builders' checks were left alone. Native/suite/client logs
are in target/cbac1/split-checks/CentralBankCheck*.txt. Final delegated
report20261205-231610-332-CBAC1-paper-600e.

All requested retained harnesses and --fast exit0, with four meaningful
paper mutants red. Every owned runner/helper JVM has ended. NeutralRateCheck
does not remain in the source or registry. Final pick is **ALL**;
the money review line names CentralBank, CentralBankStatements, Debt,
DebtManager and ui/CentralBankScreen. Paper serialization is also explicitly
part of the split review despite DataSave being main's whole bytes.
No full --pick,80 or dry run has run in this split. Regenerated indexes
retain15 semantic map changes;774 date-only changes are restored. Introduced
Markdown hard breaks use equivalent backslashes where needed for clean
whitespace checks. Source has not changed after validation.
NeutralRateCheck is entirely ASH2-N and is removed rather than run from
stale compiled classes. Paper mutations are rerun after compilation.
No conservation, money or save check is weakened. Long checks run on the
box; the starter's17:20 override covers short local starts below80% on
both committed-memory measures. Every owned runner retains its PID.
The borrowed native save fixtures keep their scratch-local file numbers3/4:
each Game is constructed with a unique GameFiles.scratch directory and every
read/write/reload uses that passed directory. They never address Jerus's
real slots or save folder. The helper verified those paths; the fixtures
and their save laws remain unmodified.

## Review and eighty

REV-CBAC1d said **SHIP on38fe0d524**: the paper is whole, neutral is
main's bytes, old saves read at face and nothing is weakened. The starter's
go20261205-235504-332-orchestrator-5ec7 moves this80 ahead of MA2 (out for
harness mends) and explicitly authorizes the ALL dry run immediately after
a passing80. HF1's0.9.284 is the baseline; main0.9.285 adds only UX25.
Main was fetched before admission and remainsd76c762e4; no MA2 change had
shipped. The box admitted the run only with checks:none, no heavy job or
reservation, so the UI check lanes went first.

The ensemble **CBAC1-285-paper** has completed on gatebox from38fe0d524,
80/80, no missing/short runs, hard10/10 PASS and23/25 counted criteria.
Generated baseline is retained as docs/ensemble/CBAC1.md, with heading/intro
publication tokens changed to0.9.286 and one trailing space removed; figures,
JSON and source metadata remain intact. Complete output is
target/ensemble/CBAC1-285-paper/. Hidden parent28732 exits0; all80 unique
policy/seed pairs0-15 have CSV/DONE/time records and contiguous m2-end data:
AUTO2 2400, ZERO_SLACK 2040, ZERO_HOT402, SHOCK840, HIGH720. Actual execution
is gatebox/OpenJDK21.0.13, with its main earth-2/world-1 files. Initial
Windows OS/counter admission was below80%; no local simulation JVM ran.

**Reading by the contract: PASS.** Each policy's M1 has0 failed/0 unread
audits and F1 has0/16 findings (no labels/seeds), for10/10 hard passes.
All80 raw CSVs are **byte-identical to HF1's retained box CSVs**, and all59
table readings are unchanged. Thus no trace movement is observed across
these five policies/seeds; no economic improvement or general immunity to
different seeds is claimed.

| reading | this80 and HF1 |
|---|---|
| AUTO2 A1 |2.66%,15/16 in band, PASS |
| mean yoy / mean policy / zero-rate share |2.75% /5.27% /0.72% |
| longest hot spell / deflation spell |18 [12-38] /0 [0-8] months; A2 FAIL,A3 PASS |
| T1 40k people |16/16,median m794 [667-1503],PASS |
| final populations AUTO2 / ZERO_SLACK / ZERO_HOT |4,884,910 /2,885,064 /5,424 |
| SHOCK late inflation / excess / final people |1.76% /0.00% /51,169; K1/K2 PASS |
| HIGH inflation/unemployment tests |R1/R3 PASS; R2 FAIL (+0.43 points vs twin); final24,701 |

Only **SHOCK T2 changes FAIL->PASS**, with the same51,169 people: HF1's
earlier comparison used77,594, while this comparison uses HF1's51,169.
This is the rolling threshold, not a population gain. H1 remains RETIRED
and H2 VACUOUS; counted criteria23/25. The helper read Reading a lag and
the latest13 baselines: ratios here are1.0x, so no new lag or causal
mechanism is inferred. All informational failures keep their readings.
Report20261206-003956-120-CBAC1-ensemble-6764; no new controls or reruns.

The passing80 reading/baseline is pushed before the already-authorized
ALL dry run. Keep the provisional marker until its green result.

## Authorized ALL dry run (12-06)

The80/baseline/reading commit is **9588dd793872c7bee3321584bba5cc330d7db8eb**,
pushed after a transient GitHub connection/DNS failure recovered on retry.
Main was fetched again and stayed **d76c762e4 /0.9.285**, already merged.
The starter explicitly authorized this dry run in the80 go; no additional
permission was needed. Ensemble verdict mail20261206-004457-605-CBAC1-7b39.

Hidden controller **18568**, started00:45:05, runs
sh tools/gate.sh CBAC1 --dry-run on gatebox with a7200000ms timeout.
The retained run is **/home/jerus/cbs/runs/cbs-gate-CBAC1-EFIN9hdW**,
branch9588dd793 / main d76c762e4. Helper verification is
20261206-004916-737-CBAC1-dry-40e9. The controller log is
target/cbac1/CBAC1-dry.txt; PID/admission records are beside it.
Source and baseline stayed unchanged. The gate completed at01:41:23
Halifax on12-06, **exit0**; its check stage took3335s. The exact snapshots
are branch **9588dd793872c7bee3321584bba5cc330d7db8eb** and main
**d76c762e40468eb6dc363e242d1137e99a2613e5**.

The final runner reports **301 harnesses:291 passed,10 registered known
reds**, in3313s (batch-check exit3, gate exit0). The inventory has307;
the existing selection excludes15 nightly harnesses and adds9 direct
picks, leaving301. The six not run are GlobeCheck, MainLineCheck,
BridgeMapCheck, GatewayCheck, TruckRouteCheck and PrizeCheck. No check
selection was changed by this batch. The gate accepted only registered reds:
DenominationCheck, GroundSkipCheck, HealthCheck, HousingDoorCheck,
MonetaryCheck, OrderDoorCheck, PlanCheck, PowerPlanCheck, RailDrawCheck
and RoadCheck. No new known-red row or weakened assertion is introduced.
All24 display harnesses started under Monocle with no allowed skip.
There were99 CPU-admission holds, no memory-admission holds;3 timing
assertions were soft and3 path assertions observed under the runner's
existing policy. These are not additional passed assertions.

**unnamed.txt was read in full and is empty (0 bytes).** The copied run is
**C:/Users/Jerus/AppData/Local/Temp/cbs-gate-CBAC1-EFIN9hdW**, including
ship.log, checks/suite.txt, commits, hashes and the empty unnamed.txt.
The remote run above is the reusable gate-run; its path goes on the ship
file's first line. Parent18568 and final waiter34516 have exited0 and
their unified sessions are reaped. Only the notes and ship file change
after this dry run; the readiness marker is dropped last in its own commit.
Final delegated report20261206-014919-352-CBAC1-dry-4a87 verifies the full
147-row ship.log and empty unnamed.txt against both retained copies.
All10 known harnesses'22 assertions match the existing registered parts;
owners are FS11, FS12, HT1-H3, SW6, LP-G2, PW2-T, PW2-B, RTS1 and HCT2.
The helper preserves the exact causes and queued owners in
../cl-CBAC1-paper/target/cbac1-dry-reading/EFIN9hdW/report.txt; no residual
cause is invented for DenominationCheck's unlocated decade drift.
Box gate516236, ship517737, guardian517738 and AllChecks521633 have ended;
guardian exit is unrecorded. The verifier owns no ongoing jobs and ran
no checks, city, JVM or process stop. The full-read artifacts are beside
its report; all four CentralBank harnesses are green in this dry run.

## For the manual

The central bank carries the city's paper at amortised cost. What it pays
over face is a premium earned off by the interest method over the paper's
life; a discount is earned the same way. The balance sheet keeps face and
unamortised premium separately, income shows the month's amortisation,
and a sale or call books its gain against carrying amount.
