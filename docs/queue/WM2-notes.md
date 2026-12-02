# WM2 — the same-month margin call

Builder WM2 on `batch/WM2`, starting at `62a04e49b` (0.9.249).
Requirement: QUEUE WM2 and WM1 notes, sections 1–8.

## Reality and finding

The Eurosystem revalues collateral daily; when the value after haircuts no
longer covers outstanding credit, it calls the margin that day. Civic Ledger's
monthly foreign settle should therefore call a foreign reprice in month m during m.
Sources: [ECB collateral manual, sections 11.1–11.4](https://www.ecb.europa.eu/pub/pdf/other/ecb.collateralmanagementeurosystemcreditoperations_202603.en.pdf),
[monetary-policy guideline, Article 140](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX%3A02014O0060-20250616).
The model already permits an unpayable call to remain owed; this batch changes
when that call is made.

## Calls

★ Keep the currency's first audit before its repricing. Re-settle after the
late reprices, then strike the money and households audits again. The required
bit equality concerns every foreign/city-edge component: a window repayment
is domestic monetary destruction, so its MONEY line must change, while it
cannot change what the currency read as the month's balance of payments.

★ Place the extra settle after `handOnExpectations()`: foreign revaluation and
solvency, then the CPI's first-rate flip and the expectation-driven curve, have
all run. Keep `bank.settleForeignFunding()` out of it: it would create a new
foreign borrowing after the currency consumed its audit. No second interest
bill and no second call to `foreign.takeMonth()`.

★ Preserve the separate callable-history control. `recordMonth()` later adds
the rate's rounded point to history and can move a callable's collateral.
WM2's queued scope is the foreign settle; this distinct later reprice remains
judged under WM1's own-settle law and called at the next settle. No history
preview or ordering change is introduced or claimed by this batch.

★ Retain `ownersWipedAbroadThisMonth` until both strikes have read it. Clearing
it after the first would lose a resolution's foreign valuation in the second.
The rescue fixture issues and finances real foreign shares if needed, takes a
real bank loss between presses, then resolves the bank while its old shares
still have a positive quote. Both audits must retain the valuation and its
no-cash counterpart; the following month must not repeat it.

★ Keep every WM1 unlawful-lending, missed-call and principal-write-off law.
The new settle pays the peg's excess, so the four missed-call/write-off fixtures
use WM1's existing later callable-history fall to cause an actual remaining
claim. Their assertions are unchanged. The real-month bad lender now corrupts
settle index 2, the third and final one, preserving its original last-settle
premise. Call counters sum all three observed settles. The first branch run
showed nine obsolete fixture failures, all from the now-paid peg claim; the
mended BankRulesCheck passed before the additional rescue coverage.

The mechanism trace was delegated to a foreground helper after the MemWatch
request stayed queued; the request later started, and that helper was narrowed
to a read-only diff/fixture review. Neither ran a JVM. Builder keeps placement,
diff review, records, checks and commits.

## Checks

Initial `--fast`: exit 0, compile 78 s, maps, Stale and tree green.
Main model `62a04e49b`, regression harness `1efffdca0`: all old BankRulesCheck
assertions green, exactly the three new WM2 timing assertions red. In the
unchanged peg fixture, month **6** closes after two settles with principal
**1037.849299754513**, repriced cap **389.766393787152**, deferred **0**.
Month **7** first opens on that principal against **384.958503477494** and
repays **652.890796277019**, deferring **0**. One month-6 measure:
**0.113485 s**. The runner used the laptop (box occupied by DM5), 76% committed;
logs `target/WM2-main-red.txt`, `target/checks/BankRulesCheck.log`.

No conservation, money, save, or Kept assertion is weakened. Data paths point to main's
earth-2.bin and world-1.bin; fixtures use scratch folders.
No saved field, format, key, restore path or enum order changes. Existing
BankRulesCheck's native/missing-key save checks remain intact; the named
save/load/continuation checks and gate supply the old-save regression coverage.

Final BankRulesCheck on `295d30663`: **0 failures**, all old laws, all three
same-month fixtures and the positive foreign-owner rescue green. The full
Households audit (month, both stocks, both flows, own, residual, detail and all
figures) matches across the settlement to the bit. All 19 foreign gross/net
readings match to the bit. The final `--fast` passed (compile 3 s, maps/Stale/tree).

| caused fall | month | principal before call | cap / funded after | repaid | deferred |
|---|---:|---:|---:|---:|---:|
| peg break | 6 | 1037.849299754513 | 389.766393787152 | 648.082905967361 | 0 |
| peg break, short reserves | 6 | 1037.849299754513 | 389.766393787152 | 169.378625197727 | 478.704280769635 |
| foreign debt revaluation | 18 | 11628.746931361415 | 11469.453916237697 | 159.293015123718 | 0 |

The short-reserve case holds total principal 868.470674556786: its deferred
part is still owed, not forgiven. In the funded peg case month 7 now opens on
389.766393787152 and pays only that month's further 4.807890309658.
Final measured month 6: **0.090874 s**, versus main **0.113485 s** (19.9% less).
Short-reserve and dollar cases measured 0.095182 s and 0.091807 s. These are
single local measures under other builders' load, not a hard speed benchmark;
an earlier branch sample read 0.177749 s. No timing bound was changed.
The actual final compile took 108 s, local admission 75% committed; logs
`target/WM2-BankRulesCheck.txt` and `target/WM2-BankRulesCheck.log`.

`BankCheck` also selects `CentralBankCheck` and `YoungBankCheck` (substring
selection). **All three passed**, outer suite exit 0; the laptop admission was
76%, the box busy with gates/reservations. CentralBankCheck took about 79m45s
(02:27:55–03:47:40). Its monthly central-bank audit/M0 identities and cumulative
holdings, ceiling, rollover and surplus cases passed; 480/480 policy-twin
months matched the ruled dial to the bit. The 24 founding-shape comparisons
completed (very strict prices lower in 22/24, median −0.457 percentage points).
BankCheck and YoungBankCheck also reported all passed. Logs are retained as
`target/WM2-BankCheck.log`, `target/WM2-CentralBankCheck.log`,
`target/WM2-YoungBankCheck.log`; outer verdict `target/WM2-BankCheck.txt`.

At that whole step the helper sequence deliberately paused with exit 75
**before** starting LongPlaytest, to avoid repeating CentralBankCheck and to
merge main. This was a launcher pause, not a harness red. Main `222cb4ea1`
(0.9.250, DM5's map plan and LongPlaytest layout watch) is merged in `fca984321`
and pushed. The two conflicts were generated index/summary files; main's
copies were taken for regeneration by the following fast check. LongPlaytest
and the save/load continuation checks are then run on that merged source.

The orchestrator's 03:05 instruction sets a 04:50 finish boundary before the
05:00 restart. Remaining named-check admission uses six times each cached box
duration plus a minute (the observed central-bank multiplier was about 5.4),
or 20 minutes without a measurement. A check that cannot fit is left unstarted
and explicitly recorded for after the boot. ForeignCheck can instead remain
in the required ALL dry run; no incomplete run is reported as passed.

On the merged source, `--fast` passed again (compile 127 s, regenerated indexes,
Stale 0 firm findings). Those generated files and the bank-check record are
committed and pushed in `4778262bc`.

**LongPlaytest completed, exit 3, existing known red only.** Main play funded
and audited **2404 months**. No money or window failure was reported. Its
default-policy summary records **0 collateral margin calls, 0 called repayment,
0 deferred and 0 months over repriced collateral**; these counters are not
claimed as evidence that this policy caused the fall. The three BankRulesCheck
fixtures do cause it. The required 80-policy/seed ensemble remains after the
stranger's SHIP.

The one main-play finding at m2400 is **CL7**, `industry stands farther out than
the homes`: industry 48.36 km, homes 43.36 km, outer kinds 47.72 km. This is the
existing industry-ring layout class already named by the common known-reds
record and still queued as CL7, not a money or bank-window finding. It is also
named in this ship file; the known-reds parser passes. No finding was removed
or tolerance changed. The money fixtures also completed without a new red;
the outer runner judged the entire harness known-red-only. Full log
`target/WM2-LongPlaytest.log`, runner `target/WM2-LongPlaytest.txt`.
The runner used the laptop at 81% committed because the box had the nightly,
UX17 gate and SFP1 reservation; GB7 made the choice under its 85% admission rule.

HA1's concluding money fixtures report **all checks passed**, 79 OK assertions
and no new red. Pooled worst residuals print ±0.00 in the founding, stress,
restructuring, maximum-pay and utility cases. The 240-month households run
prints −0.000000; the 24-payroll-press fixture reports 7.019e−11. Old-steel and
old-copper carrier fixtures close every tested month (worst 0.000000).
Main's `gate.txt` records the same industry-finding label/month; it is evidence
of the existing class, not of identical distances or an identical main trace.

**SaveFileCheck, SaveSlotCheck, ReloadCheck and ReplayCheck all passed, exit 0.**
The standard builder runner reported one SaveSlotCheck timing assertion SOFT,
not counted; that is its existing loaded-builder timing mode, not a changed
save assertion or threshold. The named runs remained serial on the laptop
while the box's gate was busy. Full copied logs and each runner's output are
`target/WM2-<Harness>.log` and `target/WM2-<Harness>.txt`.
ReloadCheck's live/reloaded continuation at m1230 matched **836,783 history
numbers across 358 series**, and 197,991 saved numbers **matched to the cent
within ReloadCheck's tolerance**. Its immediate post-autosave market state
matched 69 figures. SaveFileCheck's
omitted-key loads and unchanged obsolete-format refusals passed; ReplayCheck
reported 0 failures, kept recording/save folders unchanged, and retained the
player's preferences. ReloadCheck printed a trailing scratch-folder autosave
warning after “All checks passed”; the outer runner still exited 0.

ForeignCheck was **not started**: its conservative unmeasured estimate crossed
the 04:50 restart boundary by the time the selected save checks completed.
It remains in the required ALL dry run. No skipped or incomplete test is
reported green. All owned check jobs and read-only helpers finished before
the provisional review handoff.

## Review, ensemble and dry run

Pick against main `222cb4ea1`: **ALL 292**, `Game.java` has 248 readers. The
picker's filename floor says `review not needed - no money, saves or threading
in the diff`; **a stranger's money review is requested anyway** for the changed
settlement/audit order in Game.nextMonth. A provisional ship marker is retained.
On the stranger's SHIP, merge current main and run the required 80 on the box
against `docs/ensemble/0.9.247.md`; then ask the orchestrator for the ALL dry run.
Neither an ensemble nor a dry run has been started without that handoff/go.
`tools/ensemble/README.md`'s “Reading a lag” was read before any lag diagnosis.

## Post-boot integration

Per the orchestrator's mail, main `e7c11341a` (0.9.251, UX17/EIF1/EDL1) was
merged after the boot in `147b80a14`. The three conflicts were generated
documentation; main's copies were taken and regenerated from the combined
source. Post-boot `--fast` passed (compile 124 s, maps regenerated, Stale 0 firm).

An independent scoped comparison found no incoming change to Game, Bank,
CentralBank, MoneyAudit, ForeignAccounts, DataSave or HistorySave. VERSION
changed, but SAVE_FORMAT and oldest-loadable format did not. Unemployment
extracts exactly the former insured-cap arithmetic into `insuredCapAt`; the
other model changes concern alert/need readings and episodes. Those displayed
and saved alert values may differ as intended; the financial audit inputs and
save schema are unchanged. The earlier long-run and continuation results
remain evidence for their recorded source commits.

★ Recheck BankRulesCheck on the integrated source, complete the ForeignCheck
deferred at curfew, and recheck SaveFileCheck for integrated records. The
incoming diff does not justify repeating the 80-minute central-bank run;
incoming UI checks already passed their main gate. The full ALL dry run is
still required after review and the ensemble. **All three focused checks passed,
exit 0.** BankRulesCheck and ForeignCheck ran on the box (back in 20 s and 34 s);
SaveFileCheck used the laptop at 44% committed when SFP1's reservation arrived.
Their logs use `target/WM2-postboot-<Harness>.log` and `.txt`. ForeignCheck's
curfew deferral is now discharged. No new red or changed threshold.

The stranger's read-only review of `222cb4ea1...d63079e09` returned **SHIP**
(orchestrator mail `20261202-053956-464-orchestrator-108e`). It confirmed the
domestic-money accounting, unchanged foreign cash-flow getters, correct wipe
retention, causal fixtures, unchanged conservation/save/Kept thresholds and no
new saved schema. It explicitly accepted the later callable-history control
outside WM2. The review ran no builds, JVMs or harnesses and does not establish
cent closure for every possible month. Our results above are the measured
tested runs, and the whole-month timing samples remain explicitly noisy.

The review clarifies that ReloadCheck's 197,991-number comparison is within its
tolerance, not bitwise; the ship wording now says exactly that. The bitwise
claim concerns the separately asserted foreign audit readings. The
orchestrator clears the review step only and explicitly schedules the 80 on
the box after SFP1, UX12 and AP12 (about 08:30), **waiting for its go**. Therefore
the earlier SHIP-as-ensemble-go instruction is superseded by this slot hold.
The ensemble and ALL dry run remain unstarted; their explicit scheduling gos
are still required. The provisional readiness marker stays in place.

## Main 0.9.254 preparation

Main `75302b9c3` (including UX12, SFP1 and AP12, version 0.9.254) was merged in
`a5d3855d0` before the next ensemble slot. The three generated-documentation
conflicts were regenerated; `--fast` passed (compile 87 s, maps, Stale 0 firm).
The only incoming CLAUDE.md change was the interface-file count, not a rule.

A scoped independent comparison again found no incoming edits to Game, Bank,
CentralBank, MoneyAudit, ForeignAccounts, DataSave or HistorySave, and no save
format change. SFP1 adds already-struck grid sales to SectorFlow's read model
and changes a SectorStatements display label; its rent-weight save change is
test coverage. AP12's caches are scoped to one WorksValue.Reading; arrays are
cloned for callers and throughput retains stream order/arithmetic. Construction
reads can influence decisions indirectly, but AP12 records matching traces.
No direct new financial-audit input or WM2 integration conflict was found.

Minimal rechecks **BankRulesCheck and ForeignCheck both passed, exit 0**, on
the box (back in 35 s and 45 s). Logs are
`target/WM2-main254-<Harness>.log` and `.txt`; fast output is
`target/WM2-main254-fast.txt`. WM2's Game/BankRulesCheck code remains identical
to the reviewed `d63079e09`; the changed base is distinguished here.

The orchestrator's latest order is HCT1/HT1-H checks, then WM2's 80, then the
other heavy runs (mail `20261202-093854-855-orchestrator-84e0`). This is not a
new ensemble go: the explicit scheduling hold remains. The branch is prepared,
no ensemble or dry run has started, and the provisional marker is retained.

## Authorized 80-run ensemble

The orchestrator gave the explicit go in mail
`20261202-102534-962-orchestrator-8ce8`: box now, baseline
`docs/ensemble/0.9.247.md`; the newer main `3c34931d6` is docs-only since the
merged `75302b9c3`, and no further merge is required for this run. The ALL dry
run still waits for a separate go.

The 80 were started on the box with label **WM2**, pushed model commit
**611c8b39edea6a2a8308a0b48ad2898199a3af14** (0.9.254), **8 runs at once**.
`BASELINE` is explicitly 0.9.247. Laptop data overrides were unset so the runner
uses the box's own main data files, rather than falling back to a laptop run.
The runner confirms the box and keeps its source snapshot; no model code
changed during the run. Remote folder:
`/home/jerus/cbs/tools/611c8b39edea6a2a8308a0b48ad2898199a3af14/target/ensemble/WM2`.
Console log: `target/WM2-ensemble.txt`; returned artifacts belong under
`target/ensemble/WM2/`. The command has a 7200-second limit and its owned
launcher PID is 33976. It completed normally, **exit 0**, at about 11:05 local:
**80/80 done, none missing or short, 33.1 minutes on the box**. All our
launchers and the read-only helper finished; no run was stopped or restarted.

The generated baseline is committed as `docs/ensemble/WM2.md`; only its heading
and introductory version become `0.9.255`, retaining snapshot, host, Java and
data provenance. Java was OpenJDK 21.0.13. ★ The explicit brief/go chooses
0.9.247 rather than the newest baseline; the comparison was not changed after
seeing results. No model code, threshold or fixture changed for this run.

| Reading | 0.9.247 | WM2 |
|---|---:|---:|
| Counted criteria passed | 21/25 | 23/25 |
| Hard criteria passed | 10/10 | 10/10 |
| M1, each of five policies: failed months (unread) | 0 (0) | 0 (0) |
| F1, each of five policies: finding runs | 0/16 | 0/16 |
| T1: AUTO2 reaching 40,000; median month | 16/16; 640 | 16/16; 640 |
| AUTO2 final population median | 6,259,108 | 6,259,108 |
| ZERO_SLACK final population median | 4,228,903 | 4,228,903 |
| ZERO_HOT final population median | 12,722 | 12,722 |
| SHOCK final population median | 126,544 | 126,544 |
| HIGH final population median | 55,514 | 55,514 |

The scorer's lines are:

```text
criteria passed: 23/25 (vacuous, not counted: 1; retired, not counted: 1); missing runs: none; short runs: none
batch verdict PASS (hard criteria passed 10/10)
changed verdict SHOCK T2 (info) FAIL -> PASS
changed verdict HIGH T2 (info) FAIL -> PASS
```

The T2 verdicts improve because this run compares with 0.9.247's own population
figures, whereas that baseline compared with 0.9.245; these changes are not new
population growth. Population medians and displayed ranges match 0.9.247 in
all five policies. This is aggregate agreement, not a bitwise trace comparison.
There is no population lag here requiring the README's control or mechanism
hunt. AUTO2 A2 (median 18-month inflation spell) and HIGH R2 (+0.35-point
unemployment, below +0.50 wanted) remain informational failures. ZERO_HOT H2
is VACUOUS and H1 RETIRED, excluded from the counted criteria. No new red.

Median seconds per run, baseline to WM2: AUTO2 399.4 to 411.8, ZERO_SLACK
359.4 to 333.5, ZERO_HOT 39.5 to 34.6, SHOCK 96.5 to 97.1, HIGH 72.2 to 74.8.
Summed run time is 266.5 to 261.0 minutes; these box suite figures supplement
the explicit before/after month-6 measures above, not a new timing bound.
The helper found no progress warnings; compiler/classpath/scorer diagnostic
files were empty. Full readings and provenance are in the committed baseline;
returned CSVs, times, snapshot and score remain in `target/ensemble/WM2/`.

The final picker still says **ALL 293**, Game has 249 readers (base
`75302b9c3`). Its filename-based `review not needed` line does not override the
money review already received. The provisional marker remains. The ensemble
verdict and exact scorer lines are mailed with **WM2 dry run?**; the ALL dry
run waits for the orchestrator's next explicit go.

## ALL dry-run preparation

The orchestrator acknowledged the ensemble PASS, then explicitly gave **WM2
dry go** in mail `20261202-113422-881-orchestrator-2f56`, reserving the box
for 120 minutes from 11:34. Its instruction also authorizes ready after a
green verdict and removal of the marker; no further readiness go is needed.

While waiting, docs-only main `4900d053f` was merged and pushed in `976f4bb80`.
Before the dry run, main `29b348201` (HT1-H, untagged) was merged too. A scoped
helper confirmed nine incoming harness changes plus records/generated maps,
with no production model, save/load, VERSION, publisher or standing-rule
change. The approved WM2 model/ensemble is unchanged. Two generated-document
conflicts were taken from main and regenerated by `--fast`; no model conflict.
HoldersCheck's four outstanding rows and OrderDoorCheck's one now belong to
HT1-H2, MonetaryCheck's paid-rent row to RTS1. CL7 is unchanged.

`./batch-check.sh --fast` passed, **exit 0**, compile 95 seconds, maps regenerated,
Stale 0 firm. Actual launcher PID 14536, committed memory immediately before
start 55.4%; log `target/WM2-dry-prep-fast.txt`. An initial inline shell launcher
(PID 16892, 54.4%) returned an empty log and establishes no check result; a
script-file launcher supplied the actual run above. No additional harness was
started before the ALL run. The dry run uses `sh tools/gate.sh WM2 --dry-run`
with a 7200-second limit; its log is `target/WM2-dry.txt`. Box data discovery
uses the box's native Earth/world paths, as for the approved ensemble.

## ALL dry-run result

The authorized dry run completed on the box at 12:26 local, **gate exit 0**.
The suite took **2769 seconds**, **exit 3: known reds only**. Its tested pair is:

- Branch: `e6956d153a54409e8bd1eba5c2b08a48e07870d5`.
- Main: `29b3482012a64133eec3667bcbb3117ad64def5c`.
- Remote kept run: `/home/jerus/cbs/runs/cbs-gate-WM2-lH6VAR6G`.
- Home copy: `C:/Users/Jerus/AppData/Local/Temp/cbs-gate-WM2-lH6VAR6G`.

Owned launcher PID **360**, committed memory immediately before launch **56.8%**.
Box compile passed in 10 seconds; data paths are the box's Earth/world files.
`checks.complete` is present; `unnamed.txt` and `checks/new-reds.txt` are empty.
No source or retained-run file was edited during or after this dry run.

The picker reports ALL **293 registered harnesses**. The existing gate plan
excludes its **15 NIGHTLY harnesses** unless directly picked; the retained
manifest is `full version=0.9.255` with no nightly names. Therefore **278 were
selected and completed: 268 passed, 10 known-red harnesses**. KeptCheck is
NIGHTLY and **was not selected or run**. KeptTimingCheck's launcher exited 0
but **skipped under soft timing**; this supplies no full Kept coverage. No
selection rule or Kept assertion was changed for WM2. Nineteen selected display
harnesses started under Monocle, with no selected-display skip permitted.

BankRulesCheck, BankCheck, CentralBankCheck, ForeignCheck, SaveFileCheck,
SaveSlotCheck, ReloadCheck and ReplayCheck each exited **0** in this suite.
The causal same-month checks and native save continuations therefore passed
again on the exact merge above. No conservation, money, save or Kept law was
loosened. The source blobs match the kept run:

- Game: `2eba72e083e637192745ef15bb5da37581e817b3`.
- BankRulesCheck: `41be9b9f798aa2634982b93d6b4bcd6c8a281a20`.

Known-red harnesses and current queued owners, all already covered by the
combined record: DenominationCheck (HCT1), GroundSkipCheck (LP-G2),
HoldersCheck and OrderDoorCheck (HT1-H2), HousingDoorCheck (FS11),
LongPlaytest (CL7), MonetaryCheck (RTS1), PlanCheck (PW2-B), RailDrawCheck
(PW2-T), RoadCheck (FS12). There is **no new or unnamed red**. The ship file
retains WM2's existing LongPlaytest/CL7 row; no duplicate global rows are added.

Stale reported 0 firm findings. Three soft timing assertions, six observed
path assertions and 64 CPU-admission waits were recorded; none stops this
gate, and no bound was changed. Console log: `target/WM2-dry.txt` (PowerShell
UTF-16); `target/WM2-dry-utf8.txt` is a text-equivalent UTF-8 copy. The latter
lets the official `tools/wait.sh --line` lookup observe the gate-exit marker;
earlier polling misses on the UTF-16 console were not a failed dry run.

The ship file's **first line** names the remote kept run for reuse. After
the dry run only these notes and the ship file changed. The orchestrator's
11:34 go authorizes ready on this verdict: the provisional marker is removed
last in its own commit, verified absent on origin, then ready is mailed. No
additional ensemble, harness or JVM was started after the completed dry run.

## For the manual

The central bank calls a shortfall caused by the month's foreign repricing in
that month. If reserves cannot repay it, the unpaid amount remains owed.
