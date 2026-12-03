# LQ2 with RB2 and OP2

Builder: Codex (GPT-6.1-Sol), branch `batch/LQ2`, initially main
`0b0ed123e` (0.9.245), 2026-12-01.

Status, 2026-12-02: the complete matched experiment passes the real-world
value-added/jobs median test. Its spending/wealth-base readings exceed
the three-case baseline range as recorded below. In mail `081331-805`, the
orchestrator explicitly restates that range as a screen, not a release law:
**the 80 is the judge**. Fixed values, all conservation/save laws and M1/F1
hard stops remain unchanged. Code and owning proofs are complete. The
orchestrator cleared the stranger's sole P1 record mend at 5920ef344 as
the review's SHIP (08:55). The 80 awaits its separate box go; no ensemble
or dry run has run.

P1 record correction, 08:45: the probe's `nw/gdp` field measures the
spending rule's wealth base, not aggregate financial net worth. It sums
the household-weighted positive part of each cell's savings + converted
foreign holdings + government paper + bonds less revolving debt. Negative
cell positions are dropped; company shares, student loans and mortgages
are omitted. All wealth-base labels below use this definition, including
historical measurements. Raw field names, data and receipts are unchanged.
No matching real comparator has been established; the Canadian comparison
is withdrawn. The 80 judges the movement.

## Scope and calls

- LQ2 implements luxury-budget section 9.1: ceiling 2.5, planner's settled
  price about 1.89 times landed cost against Census specialty stores' 1.92;
  Boutique coverage/stock 13/39 and Department Store 149/447 in the catalogue
  and built-ins. The margin per piece becomes 0.537 of the former margin,
  coverage rises about 1.86 times, preserving BEA's 41.7% payroll share.
- ★ Keep the Department Store's economics and planner unchanged, as the
  study recommends; this batch changes only the specified coverage/stock.
- RB2 strikes the withdrawal on value less `max(0, toRaise)`, through one
  method shared by settlement and preview. Idle cash already excludes it.
- OP2 retires the always-true production student-loan flag and its reads.
  Source inspection found four *test* assignments in HousingMarketCheck,
  including three false assignments. HO1 has been told; those obsolete
  fixtures must measure the founding-open facility without changing their
  paid-income and contractual-forbearance laws.
- LQ2 adds no save field and changes no money-audit law. Its original
  untouched-main format-67 continuation proof is historical after CRL2
  raises the format and floor to 68; see the integration record below.

## Evidence and checks

Initial source matches LQ2 and RB2's account. RB2 diagnosis delegated to
`LQ2-proof` in a detached worktree, with no JVM or source changes authorized.
Initial `./batch-check.sh --fast`: exit 0, compile 215 seconds, maps unchanged,
Stale 0 firm / 218 soft findings. Main's full default LongPlaytest passed:
`suite.txt` records one passed, zero failed in 3,345 seconds; the harness's
recorded exit is 0 and its log ends "All checks passed." It completed month
2,405 (the 2,400 target is followed by the advisor's final moves). All eight
trace CSVs are preserved in `target/LQ2-main-kept/op2-main-*`; the month CSV
has 2,404 ordered, consecutive rows, months 2 through 2,405. The trace-path
option required the laptop, while the box ran UX9 and HO1. Checks are serial.
The outer PowerShell invocation reported exit 1 after wrapping the JVM's
JDK_JAVA_OPTIONS NOTE on stderr, despite the recorded passing harness. Later
launches separate stderr and capture Bash's native exit explicitly; the
hour-long passing control was not replayed for that wrapper artefact.

New sections were compiled on unchanged main `0b0ed123e` and run before
editing their models. Archived logs: `target/LQ2-red-main/`. PolicyOpenCheck
8 rejects Household's surviving flag. LuxuryRetailCheck 4 rejects the
planner's settled 2.658537 against Census's 1.92. FundCheck 9f rejects the
city, both previews and settlement: the most-of-the-dial due is 118.416814
instead of 115.450075; the default preview is 33.708895 instead of 33.634727.
Full fixture figures and the green results follow below when completed.

FundCheck 9f's played fixture is month 74: raw value 1184.168135099, carried
withdrawal 29.667383451, adjusted value 1154.500751648, idle 785.067450339.
The 40-step oracle is 115.450075165; the old due is 118.416813510, an excess
of 2.966738345, exactly the dial's 10% share of the carried amount to the
printed precision. All 9f fixture assertions passed. Nine new assertions
failed. The tenth FundCheck failure is the untouched section 10 limit-posting
fixture. The helper confirmed theHand is byte-for-byte main's: Retail can
already be at the 10% ownership cap, so the actual limit ticket lawfully
lapses with no cap room. This exact assertion is already recorded under
**HT1-H**, the current queued owner (not the historical FS13 sweep). Its
archived suite line is [known]. No fixture or order-price rule is changed here.

## OP2 checkpoint

Removed Household's field and false historical opening javadoc, and the two
StudentHousehold reads. HouseholdBalance changes only a stale comment.
HousingMarketCheck's four artificial flag assignments retire, with the
existing funding, currency reform, paid-pool, fee and forbearance assertions
preserved. PolicyOpenCheck 8 is new: absence of the flag, planning room,
positive-shortfall funding and nonpositive-shortfall refusal.

PolicyOpenCheck's new section was red on main (only the field's presence),
then its full harness passed with OP2. HousingMarketCheck passed, native
exit 0 (`target/LQ2-OP2-housing-green.txt`). After correcting the new wage
observation, LuxuryRetailCheck on the OP2-only model has exactly one failure,
the intended 2.658537 Census-margin red; the first-decade wage, startup,
money-audit and net-profit assertions pass. Its native exit is 4, as expected
for that control (`target/LQ2-luxury-corrected-control.txt`).

The full default trace comparison is complete: **all eight raw CSV files
are byte-for-byte identical**, verified by streaming comparison, size and
SHA-256 by the helper. No columns, rows or precision were ignored. Both
runs have seven monthly series of 2,404 consecutive rows, months 2–2,405;
the borrow file has the same 34 events, months 106–2,348. The month file's
SHA-256 is `dd0826cded52ba85d174c699efa76c8d20d40ce92093a91bb94d140a3c2254f7`.
The control is main `0b0ed123e`; OP2's production code is `1c36c49a7`.
OP2's LongPlaytest passed, native exit 0, in 2,719 seconds (primary run
2,578 seconds), versus the control's 3,345 (primary 3,200). Only runtime moved.

The OP2 archive is `target/LQ2-OP2-kept/op2-after-*`, completed at 16:10:48.
Its compiled resource remained main's blob
`ef7aef3b8d6aa0c560e6a46fbfbb92a6feaa93a7` during play; there was no working-directory
catalogue override. LQ2/RB2 source edits were prepared while that compiled
snapshot ran, with no compilation until it ended. The first combined build
copied the new catalogue at 16:13:02 and compiled Game at 16:13:33, after
the archived trace completed. This isolates OP2 from both economic changes.

`./batch-check.sh --fast` on the combined economic changes passed, native
exit 0, compile 131 seconds. The named final-model checks now follow.

## LQ2 model proof

LuxuryRetailCheck and BuildingDataCheck both pass, native exit 0. The settled
planner multiple is 1.890244 against Census's 1.92, replacing the control's
2.658537. Both shops retain the existing BEA band, 20.8–83.4% (0.417, factor 2):

| Reading | Boutique | Department Store |
|---|---:|---:|
| Monthly capacity | 13 | 149 |
| Posts | 8 | 91 |
| Catalogue payroll / full margin | 33.5% | 32.9% |
| Full margin / own wage per post | 2.98 | 3.04 |

The town's unchanged two-Boutique fixture books 60.1% annual payroll over
value added: 18.934 payroll on 32.695 gross margin less 1.179 power/water/upkeep.
It sells and staffs all twelve measured months. The investor's additional
Boutique estimate is a positive 2.4904 per month after 0.7758 running costs.

The separate, naturally played first decade sells 1,449 pieces. All 87
opening-staffed months pay their bill, total 62.445116, maximum opening-bill
gap 0.000000000, with no missing snapshots. One newly staffed startup month
has a zero opening bill and is included. All 119 monthly money audits close;
net income after wages and tax is positive 108.048565. No household wealth,
queue or retail hold is imposed on this early-city fixture.

FundCheck passes its new value/preview/settlement sections, including the
cashless carried-promise case: native exit 3 is only the existing HT1-H
section-10 cap-room red. FundLedgerCheck passes, exit 0. Remaining related
checks and explicit rollback mutations are recorded below as they complete.

The helper confirms RB2's cause: `payTransfer` clears `toRaise` before striking
the due on the raw value. Both Game's due and PolicyPreview use that same raw
value. ★ Reserve the full positive carried `toRaise`, exactly as RB2 requests,
even if available cash pays less of it; subtracting only the late cash paid
would be a different rule. Capture the adjusted value before clearing the
carried amount, and use it for the due and the idle part. The preview's
one-year projection must use the same adjusted base.

HO1 confirmed by bus (2026-12-01 14:02) that its HousingMarketCheck hunks do
not overlap these assignments. ★ Keep every paid-income and recurring-fee
assertion, separating the always-available student facility from paid income;
keep enrolled-principal forbearance and the no-borrowing-on-a-quote assertion.
The helper's recommendation is diagnostic only; no helper changed code.

★ The housing assertions subtract the available facility before comparing
paid-income/fee components, retaining the original small-amount tolerance.
StudentHousehold's allowance is 1e15; comparing totals at that scale would
allow 64 ulps, or 8, and hide the fixture's recurring fee of 4. The contraction,
expansion, stale-receipt and forbearance cases keep their original expected
20, 10, 0, 96 and 100 amounts; the expansion also requires the paid component
to exhaust exactly the original paid pool. OP2 changes no conservation or save check.

★ The first draft of the new early-city check compared banked payroll with
closing staffing and failed on main (87 paid of 88 closing-staffed months,
maximum gap 0.492312390). The helper traced the phases: startOfMonthUpdate
banks Sector.strike's opening bill before the simulation refreshes labour.
The check now captures an independent bill before each press, using the
sector's offered posts times PopulationManager's wage and fill (LabourCheck's
filled-post law). Every completed month, including the zero-bill startup,
is compared at the original tolerance. The startup is explicitly counted;
all first-decade money audits and the after-tax profit assertion remain.
This fixes the new assertion's time of observation, without moving its city.

The study's launcher had an obsolete injected-source anchor (`g.simulateMonths(1)`
became `int completed = g.simulateMonths(1)`). The helper found that the existing
after callbacks run after GovernmentPlayer, later than the study's observation.
★ Preserve the original immediate-post-simulation point with an OUT-only
LongPlaytest copy, requiring exactly one current insertion anchor. The wrapper
tracks the primary city and last advanced month across reloads; its later
callback covers an advancing fallback without double sampling. Auxiliary
cities, founding snapshots and refused steps are excluded. The probe's economic
series and report.py's calculations are unchanged; its gate API repair is
recorded below. The launcher now propagates Java's exit status.
`bash -n` passes. Supporting script count: 29 added / 20 removed lines.

Historical pre-CRL2 proof (format 67 is no longer loadable under format 68):
an untouched main save was copied from this run's own TempDirs directory,
never the player's saves: month 384, format 67, with history and map. The data
JSON's SHA-256 is
`7262b17b8f4935201568ff4dc2d8a1897ada89e9bbcf2d97336ac530a72ab728`.
The kept scratch fixture is `target/LQ2-oldsave/`; it was loaded into
another GameFiles.scratch directory at slot 0 and played twelve months. The
probe passes: format 67, month 384 to 396, all twelve money audits close
(`target/LQ2-oldsave-proof.txt`, native exit 0).

### RB2's save assertion follows the reserved value

SaveFileCheck initially fails only its requirement for a positive *new*
`toRaise` after the real sale. The helper traces the native fixture: the old
withdrawal exceeds the whole lot's current earned value; proceeds pay part
of that old withdrawal, while value less the old withdrawal is nonpositive.
RB2 therefore correctly owes no new due. The final old assertion contradicts
the rule this batch is required to implement.

★ Keep the earned record, lot, buyer, cash and every conservation assertion.
Add an independent `dueAt` oracle on gross value less positive old `toRaise`,
prove that it is zero, and compare the actual due, payment and new carry.
Save and load *before* settlement too, proving that a positive carried amount,
dial, cash and monthly working survive exactly. Keep the existing second
round trip with positive `transferPaidLate` and zero new carry, and keep the
seven-slot old-save fallback. These two genuine phases preserve coverage of
both positive saved fields. No conservation or save comparison is relaxed.

The full repaired SaveFileCheck passes, native exit 0, 277 seconds; its kept
log and suite are `target/LQ2-save-repaired-kept/`. The earlier archived
`target/LQ2-model-checks/SaveFileCheck.log` deliberately remains the initial
red, not this green rerun. PolicyPreviewCheck, ReadPathCheck and FundLedgerCheck
also pass, native exit 0.

### Rollback mutations

All six named mutation runs return NEW-red exit 4; kept logs are
`target/LQ2-mutants-20261201164647/`. The helper checks the owning sections:

- OP2: reintroducing the inert true flag fails PolicyOpenCheck section 8.
- LQ2: setting the ceiling to its floor fails LuxuryRetailCheck section 4
  (1.250000 versus Census 1.92) and section 5 (net income -164.279278).
  The mutant still pays all 68 opening wage bills and closes all 119 audits;
  the actual after-tax profit law, rather than a missing fixture, rejects it.
- RB2: returning gross value from the shared helper fails twelve section-9f
  assertions, including both preview dials, settlement, and the cashless
  carried promise. Due 118.416814 differs from the oracle's 115.450075.
- The same gross-value mutation fails SaveFileCheck's new due oracle:
  3.074956 versus zero, plus zero-new-carry and the settlement premise.
- Clearing restored `toRaise` causes exactly the new positive-carry round
  trip to fail. Clearing restored `transferPaidLate` causes exactly the
  existing postsettlement round trip to fail. Each has one failure.

The controller restores production source bytes in `finally`. The helper
confirms all three files are byte-identical to their pre-mutation backups,
and the active marker is absent. A fresh restored compile and owning harness
rerun complete before any probe snapshot is made: `--fast`, PolicyOpenCheck,
LuxuryRetailCheck and SaveFileCheck return native 0; FundCheck returns native
3, only its recorded HT1-H section-10 red. The kept final logs and individual
suites are `target/LQ2-final-checks-20261201171010/`. The restored compile
takes 136 seconds; maps regenerate and Stale has zero firm findings.

LQ2's source checkpoint includes the calibrated catalogue/built-ins, decimal
ceiling display, two new luxury-check sections and the study launcher repair.
Its three study runs follow on the pinned, merged model; the ensemble and
dry run remain subject to the requested review/orchestrator sequence.

RB2's source checkpoint contains the shared reduced-value method, all three
quote/settlement callers, FundCheck 9f and the two-phase save coverage. The
restored checks above include its actual settlement, ledger, preview and
save laws. Implementation commits so far: OP2 `1c36c49a7`, LQ2 `1101430aa`.

RB2 is committed as `5426f5114`. Main `47a920150` (0.9.246, UX9+UX10)
is merged before the study snapshot. Both owned source files merge cleanly;
the six conflicts are generated maps, regenerated from the merged source.
The fractional ceiling remains `%.1f` in SectorScreen. The merged `--fast`
passes, native 0 (`target/LQ2-main246-fast.txt`), with zero firm Stale findings.
The orchestrator identifies this main update as interface-only with no trace
move. The study's three cases use one fresh, labelled compiled snapshot.

### The study's retired gate reader

The first seed-0 attempt stops at compilation, before any simulation JVM:
LuxuryProbe still reads the removed `Household.lockout` field. The kept error
is `target/LQ2-probe-api-red/LQ2-study-seed0.err`, native exit 1. The helper
traces HC1 `f25e5823e` (2026-11-22): the integer countdown became fractional
`shutOut`, and public `isLockedOut()` retains the positive-shut-out predicate.

★ Use `isLockedOut()` in the probe; retain `canInvest()` and `isGoingShort()`
separately. This preserves the legacy Boolean cell classification, CSV header
and aggregation. It is not today's actual fraction eligible to invest:
partly excluded cells are still wholly tagged by this legacy indicator.
Also, report.py's `gated/want` is the share of wanted luxury that *passes*
these tests, not the blocked share or actual funded spending. Comparisons
below use that meaning; the sector/GDP and employment series are unaffected.

The copied harness, wrapper and adapted probe compile together, native exit
0 (`target/LQ2-probe-compile-fixed.*`). No production file changes. A fresh
OUT is used after the failed partial compilation. Supporting measurement
files total 30 added / 21 removed lines: run.sh 29/20, LuxuryProbe.java 1/1.

### Trace movement before the ensemble

The helper compares complete raw prefixes through month 400 against main's
kept control, with identical headers and no numeric tolerance. All seven
monthly series have 399 consecutive rows, months 2–400. The first difference
is month 8's `luxMargin`, 1.5217 to 1.4343. The other first differences are
bank equity at month 30 (910.961 to 910.969), bond `yld0` at 30 (.061528 to
.061527), build `uPremium` at 30 (1.24313 to 1.23281), labour arrivals at 30,
house rent at 31 and adults at 32. OP2's isolated full trace was identical.
The changed 4,000-month endpoint cannot explain this early prefix: its
read-only layout windows start at month 1,000 rather than 600, both after
400, and both simulation loops are far from their endpoint. The eighth,
event-only borrow stream is still buffered during the live run; its final
comparison is recorded after close rather than treating an empty live file
as a completed comparison.

The slow period near month 2,000 is checked by the helper rather than called
a stall: owned Java PID 17984 advances 58.56 CPU seconds during observation
and the log proceeds through months 2,760, 2,880 and 2,958. Trace CSVs are
buffered until their shutdown hook; the probe flushes on annual output.
The 4,000-month harness also plans/decodes districts in layout windows
1,001–1,013, 2,001–2,013, 3,001–3,013 and 3,988–4,000. That is a possible
extra cost, not an exclusive profiled cause. ★ Keep the canonical checks:
no supported bypass preserves every layout finding, and the separate
banking WindowWatch is a money/collateral audit, not UI overhead. No audit,
save/reload, finding or player policy is disabled.

### Completed study results and current main

The pinned study model is `154e8c846` on 0.9.246. Seed 0 completes month
4,005 with 13,166,277 people in 5,308 seconds of primary simulation. Its raw
native exit is **1**, solely for CL7's registered ring finding at month
4,000: industry 74.72 km (23,178 boxes), homes 73.58 km (355,380), outer
kinds 75.70 km (15,236). All final money fixtures pass; no money/save failure
or unexplained layout move is recorded. Detailed packing causality for this
city is not claimed. CL7 is a current queued owner and the same finding is
already in the shared registry from independent main/RES2 runs.

★ Judge the complete saved output through the common pipeline, preserving
the raw native status. An ignored adapter uses AllChecks' own failure
selector, report and summary, retaining every recognised failure and an
identical full raw copy. `batch-check.sh --judge` returns **3, known-only**;
`new-reds.txt` is empty. Evidence is in
`target/lq2-luxury-154e8c846/seed0-judge/`, raw SHA-256
`5655eaf1ea5bd7d6824f6e724115171bdede3ba67baccb3af277dacf8507ed2e`.
This is an accepted known-finding run, not a native-green claim.

Its closed annual files contain 333 city rows and 38,674 cell rows, months
12–3,996; first period 11 samples and later periods 12, without missing or
duplicate periods. All seven monthly traces close with 4,004 consecutive
rows, months 2–4,005. The eighth stream has 20 borrow events, months 72–2,171;
through month 400 there are four against main's six, first at 72 against 106.
All eight early trace comparisons are therefore complete; the first overall
change remains month 8's luxury margin.

Seed 1 finishes natively **0**, month 2,405, 6,286,298 people, 1,631 seconds;
every month's money audit and every reload pass, with no finding or
conflicting failure. Its 200 annual city rows and 22,133 cell rows are
complete. The common m240–m2400 window contains 181 years, using unchanged
report.py `city_line` formulas and the median of yearly ratios:

| Seed 1 statistic | Median |
|---|---:|
| Luxury Retail value added / GDP | 2.7164% |
| Luxury Retail workers / staffed posts | 3.3686% |
| Luxury Retail payroll / value added | 12.8065% |
| Luxury spend / GDP | 6.5754% |
| Spending-rule wealth base / GDP | 1.9831 years |
| Annual mean charged multiple | 1.867875 |

These values **do not meet** the old study's 5–8% / 4–6% forecast bands or
reproduce its seed-1 prototype (6.7% / 5.4%). No parameter, fixture or
acceptance threshold is retuned. The historical comparison spans main
0.9.139 and many intervening model/founding/player changes; a matched-control
diagnosis is pending before any claim about that discrepancy's cause.
Kept validation and medians: `seed1-final-validation.json` and
`seed1-medians-m240-2400.json` in the study folder.

HO1 ships as main `3f045f47b`, 0.9.247, still format 67, while these studies
run. It moves the trace; the corrected ensemble baseline is
`docs/ensemble/0.9.247.md`. Merge it into the source branch, keeping the study
snapshot and resources immutable. All source hunks merge cleanly; twelve
generated-document conflicts are regenerated. The merged `--fast` and
PolicyOpenCheck pass, native 0. Remaining owning checks are still running
under the 85% JVM-start guard; their final results follow below. No Maven
dependency change lies between the pinned model and this integration.

### Restoring the study's actual founding fixture

The first probe set inherited the current `playtest.founded=1900` default.
That is not the documented historical study fixture. Source/history checks
show .139 `c471e961f` defaulted to `today`, and LQ1's launcher `f8a271655`
set no founding override. R1g `6e6834c47` (2026-11-20) changed the default to
`1900` and explicitly kept `-Dplaytest.founded=today` as the older mode.
Discarded historical external environment flags cannot be independently
recovered; the recorded recipe and source default are the available evidence.

`today` means all technology/equipment fitted and known, **not today's
calendar date**. Both modes still open January 1900 at month 1. Historical
mode uses unfitted equipment, discoveries and the 1901 wage assumptions.
This proves an experiment mismatch; it does not attribute every ratio change
to that one difference or remove other intervening model changes.

★ Keep the entire 1900 diagnostic set and its reported forecast miss, and
restore the original study's fully fitted mode explicitly for its three
scientific reruns. The runner now defaults `FOUNDED=today`; callers can
explicitly select `1900`, and later JOPTS remain an explicit override. The
default-playtest/first-decade/80-case checks remain in their current 1900
mode. No dial, coverage, assertion or acceptance band changes to make a
result pass. The restored runs use a fresh snapshot of merged 0.9.247.

Post-HO1 verification so far: merged HousingMarketCheck passes native 0;
FundCheck still has only the HT1-H known red, exit 3; the original main
format-67 save again loads at month 384 and advances twelve months, native
0 (`target/LQ2-oldsave247-proof.*`; the prior proof is archived separately).
SaveFileCheck's merged rerun passes, native 0, on the gate box in
`/home/jerus/cbs/runs/check-LQ2.O3xqJ8`. All post-HO1 owning checks are now
complete: `--fast`, PolicyOpenCheck, LuxuryRetailCheck, HousingMarketCheck
and SaveFileCheck exit 0; FundCheck exits 3 for the unchanged HT1-H finding.
Kept logs: `target/LQ2-final-checks-20261201192116/`.
Supporting measurement
files now total 33 added / 23 removed lines versus main (run.sh 32/22,
LuxuryProbe.java 1/1).

The completed **1900 diagnostic** set, all on the same immutable 0.9.246
snapshot, gives these common-window medians (181 yearly ratios, months
240 through 2,400). These are retained separately from the restored study:

| Statistic | Seed 0 | Seed 1 | Rotterdam seed 0 |
|---|---:|---:|---:|
| Luxury value added / GDP | 2.5814% | 2.7164% | 2.2086% |
| Luxury workers / staffed posts | 2.4296% | 3.3686% | 2.2294% |
| Luxury payroll / value added | 12.1382% | 12.8065% | 12.2765% |
| Luxury spend / GDP | 6.0250% | 6.5754% | 4.9976% |
| Spending-rule wealth base / GDP | 1.8608 years | 1.9831 years | 1.5671 years |
| Annual mean charged multiple | 1.871117 | 1.867875 | 1.871850 |

Seed 0's longer m240–m3996 window (314 yearly ratios) gives value added
3.8645%, workers 3.9813%, payroll/value added 13.6585%, spend 9.2924%,
wealth base/GDP 2.5070 years, and charged multiple 1.846992. None of the
common-window value-added/worker pairs meets the historical forecast bands.
Medians of ratios are not ratios of totals, and the earlier main trace
does not contain the columns needed for an equivalent value-added, spending
or wealth-base control. No causal conclusion is drawn from that mismatch.

Rotterdam finishes month 2,405 with 2,474,560 people in 1,481 seconds.
Its native exit is 1 solely for the registered DM5 map-movement finding,
seven occurrences in months 1,807–2,396: 84 unexplained moves in 3,133,716
compared boxes. The worst observed pair is district (0,1), months
2,391–2,392, 40 of 9,969 boxes; counts are unchanged and there is no spill.
Detailed packing causality is not asserted. All money audits, reloads and
final money fixtures pass. The common judge returns 3, known-only, with no
new reds. Full raw output and unaltered native status are kept in
`target/lq2-luxury-154e8c846/rotterdam-judge/`; raw SHA-256 is
`bf4937c26e28a3dfeb89c07e823e51b854e025f881ecde5b5269690574565504`.
Its 200 annual city rows and 20,164 cell rows are complete; all seven
monthly series close at 2,404 consecutive rows. These CL7/DM5 findings have
current queued owners in the shared registry; neither is a money/save red.

Ignored analysis utilities reject unfinished output, missing or changed
rows, timeouts, unexpected native status, modified evidence, new findings
and mixed snapshots. The 1900 known-finding acceptance is narrowly bound
to its complete raw records and actual common-judge exit 3; it is not used
for the restored fully fitted study, whose analysis requires native 0.
The checked-in report formulas and harness assertions are unchanged.

The orchestrator's 20:19 mail tightens laptop admission to **under 80%
committed memory**, replacing 85% until further notice. On receipt, all owned
java/javac/Maven admission wrappers are changed to 80%. The fully fitted
seed-1 probe is already running at receipt and may finish; no further laptop JVM is started above the new
limit. Its snapshot is `052f72ed5` on merged 0.9.247. Long pauses are checked
against its captured process's advancing CPU time, without disabling
layout windows, money audits or save/reload checks.

### Fully fitted seed 1 and UX11 integration

The restored fully fitted seed-1 run closes at month 2,405 in 4,958 seconds
of primary simulation. Its **native exit remains 1**: three moved-building
instances, months 1,802–1,806, under the single canonical failure family
`a building on the map moved`. The worst observed pair is district (-11,-7),
months 1,801–1,802, one Shared Services Centre of 15,059 boxes; drawn and
counted totals are unchanged. The existing registry assigns this family to
DM5; BMV1 also records the fully fitted founding variant on earlier main.
Matching the family does not prove the detailed cause of this particular
layout. Ring checks pass, industry 50.59 km against homes 70.34 km.

All 2,404 completed funding months have their money audits. Map counts have
no mismatches; all six reloads are identical, with no dropped boxes. All
terminal HA1/HL1 money assertions pass. The four layout windows are kept:
52 months, 48 pairs, 29,429,400 compared boxes, three outside-spill moves,
2,595.2 seconds. The final "All checks passed" footer describes the terminal
fixtures; it does not turn the red primary run green.

Closed files contain 200 annual city rows and 24,112 unique annual cell
rows, with every expected period and six city/cell reconciliations intact.
All seven monthly series have 2,404 consecutive rows; the borrow stream has
33 ordered events, months 69–2,402. Raw SHA-256 is
`9193e6c6ef238d93df22babfc4cec190b453e77d697b6bc313e0a10088774b8e`.
The common judge is run on the full unchanged saved output before economic
measurement. No partial or native-green economic verdict is claimed.

★ As with the 1900 diagnostics, economic measurement may use a complete
known-map run only after the common judge actually returns 3 with no new
reds. Preserve the native 1, full raw file, model/observer/resource hashes,
every completion/audit/save check, and all annual/cell/trace guards. A new
analysis utility may narrowly admit that proven dataset; the original
native-zero-only utility remains unchanged. This changes no harness or
gate verdict, and admits no unfinished run, money/save failure or new red.

Main UX11 `73ec4f53b` (0.9.248) merges with no source conflict. Its only two
conflicts are generated `docs/harnesses.md` and `docs/map/README.md`, both
regenerated by `--fast`, native exit 0. Its changes do not touch the model
files, probe/runner or Maven dependencies, so the immutable study snapshot
remains 0.9.247. The compile starts at 79.063% committed memory under the
new admission rule. Kept integration log: `target/LQ2-ux11-merge-fast.*`.

The seed-1 common judge returns **3, known-only**, with `new-reds.txt` empty.
Its full raw copy and native result are byte-identical to the originals in
`target/lq2-luxury-today-052f72ed5/seed1-judge/`. The classifier binary is
retained there, SHA-256
`b8a7c8e5b4dc2b685ab1040bde95c9c2e2ede492b4b34cee59db86a427ec6326`.
A separate ignored analysis utility admits only this exact complete
known-map dataset, with native 1 explicit. Its 33 negative controls reject
changed raw/native/frame/judge/adapter/class evidence, new findings, a
retired owner, incomplete output, timeouts, changed source/resources/CSVs,
and any allowance for the other two cases. The native-zero-only analysis
utility is unchanged.

The fully fitted seed-1 common-window medians (181 yearly ratios,
m240–m2400) are:

| Statistic | Median |
|---|---:|
| Luxury value added / GDP | 3.013204% |
| Luxury workers / staffed posts | 3.988933% |
| Booked luxury payroll / value added | 27.304163% |
| Luxury spend / GDP | 6.996093% |
| Spending-rule wealth base / GDP | 1.859572 years |
| Annual mean charged multiple | 1.865358 |

**Both literal section-9.1 bands are missed.** Value added is 1.986796
percentage points below 5%; workers are 0.011067 points below 4%.
Rounding the latter to 4.0 would hide its miss. Spend and wealth base are also
below the published .139 main ranges, 13.0–19.1% and 4.5–6.6 years.
Even interpreting the historical spread as its width does not rescue the
wealth comparison: the old seed-1 displacement is -3.040428 years against
a 2.1-year width. Those rounded historical values are not a matched
0.9.247 control, so none of these comparisons establishes LQ2's cause.
Kept medians, provenance, controls and comparison are the
`seed1-known-map-*` / `seed1-today-known-map-provenance.json` files in the
fully fitted study folder.

★ Keep the specified calibration and the recorded misses. Diagnose with
an isolated LQ2-off arm on the **same** `052f72ed5` source and compiled
snapshot, reversing only LQ2's model inputs while retaining RB2, OP2, HO1,
the observer phase, data, founding mode and all audits/layout/save checks.
The fresh detached `cl-LQ2-control` worktree is for that experiment, with
no tracked source changes. Start with the same seed-1/2,400-month case;
the full current seed spread requires all three matched cases. An old-main
versus final comparison would also include unrelated model changes. No
production parameter, acceptance band or harness fixture is retuned.

The fully fitted seed-0/4,000-month treatment starts at 77.562% committed
memory, with its actual command and Java PID captured. Remaining scientific
calls allow up to four hours for the retained layout checks, bounded before
04:45 on December 2; no call starts with less than two hours before that
protected restart window. This is an outer research-run deadline, not a
change to any check or simulated horizon. The original seed-1 run completed
within its original two-hour deadline.

### Measurement audit and the main-equivalent control

The delegated source audit finds no monthly/annual/currency-unit conversion
or successful-primary sampling-phase drift between .139 `c471e961f` and
`052f72ed5`. `report.py` is byte-unchanged; Probe's only source repair is the
obsolete lockout-field adapter. NationalAccounts still returns monthly GDP;
SectorMonth still supplies booked monthly revenue, inputs, utilities and
payroll. Workers and staffed posts are current counts, summed consistently
across each complete year. The wealth base is averaged before dividing by
annual GDP. No formula rescale is justified.

The study's stock is the **spending rule's wealth base**: the
household-weighted sum of `max(0, savings + converted foreign holdings +
government paper + bonds - revolving debt)` for each cell. It drops
negative cell positions and omits company shares, student loans and
mortgages, so it is not aggregate financial net worth. Wages and transfers
disposable income is also not comprehensive investment income.
The pre-existing seam between booked prior pending sales and live counter
spending/staffing remains; it is not new in LQ2. The old hook could sample a
refused step; the repaired hook samples each actual advance once. Historical
refusal incidence is unknown, so it is not claimed as a discrepancy's cause.

The background model has changed. GDP import accounting includes the PW1
utility fuel/upkeep change `1395e06c5`, R2c-P public IP `f40c29bc3`, and
HL1-F's bank-upkeep correction `7f625bf63`. HO1 `49492ec38` adds the home
market between cars and luxuries, changing household financial stocks and
choices. These source changes establish a different background, not their
individual contributions to the forecast miss. The matched control is still
needed for that comparison.

★ The initially prepared **LQ2-off** arm retains RB2 and therefore cannot
establish main's seed spread. Preserve it as an optional retail-only causal
diagnostic. Prepare a separate **main-equivalent** arm with both LQ2 and RB2
off on the same 0.9.247/HO1 background. Its additional experimental change
makes `valueAfterToRaise(value)` return `value`: all four settlement/preview
call sites use that helper, so this restores main's gross-value rule while
retaining RB1's idle-cash reservation and every other settlement operation.
OP2 remains behavior-equivalent, as its isolated full trace already proves.
This is a same-background semantic baseline, not literal old .245 binaries.

Both prepared arms have byte-identical base classes, observer, dependencies
and baked data. Their zero-fuzz scratch patch checks pass. An unchanged-line
SectorScreen hunk includes its unchanged source in the official PATCH
compile, because its bytecode embeds the ceiling: the old value must be
re-inlined as 4.0. No assertion is rewritten and no control JVM has started.
The main-equivalent patch SHA-256 is
`96cfacb2ef07fb6ec1abeff686dd9aea25672fa4a83efb6f6fdedbf6afd9c7d6`;
prepared manifest SHA-256 is
`39dcf8f4bd9fe63cf96e0152914dd5df22886b4ae2c2b6437b3722eb4896680c`.
Both are in the detached control worktree's ignored
`target/lq2-main-equivalent-inputs/`. The original retail-only arm is
unchanged. Three main-equivalent cases and the three treatments provide the
contemporary bundle difference and seed spread; extra separation is used
only if needed. All simulated horizons and checks stay intact.

### Done restated against the real figures

The acceptance conflict was sent once to the orchestrator at 22:52,
identifying section 9.1's fixed inputs and missed historical finish bands.
Reply `20261201-225243-966-orchestrator-43f8` explicitly keeps ceiling 2.5,
coverage 13/149 and stock 39/447, with **no other model change**. The
orchestrator restates done to section 4's real other-retail figures: the
common-window median-year value added and worker shares within about 25%
of BEA 4A0's **3.29% of GDP** and BLS CES's **4.35% of nonfarm jobs**.
The strict 25% comparison intervals are 2.4675–4.1125% and
3.2625–5.4375%. This supersedes the old prototype forecast as the finish
criterion; no harness, conservation or save assertion is weakened.

| Same seed 1, fully fitted study | Value added / GDP | Workers / staffed posts |
|---|---:|---:|
| Published prototype 2 on .139 | 6.7% | 5.4% |
| Prototype 2's historical forecast band | 5–8% | 4–6% |
| Current `052f72ed5` on .247 / HO1 | 3.013204% | 3.988933% |
| Section 4 real other retail | 3.29% | 4.35% |

The current seed-1 medians are about 8.4% and 8.3% below the real figures,
both inside the restated bounds. The .139 entries are the study's published
measurements, not a claim to have recovered its discarded raw files. Both
use its fully fitted seed-1 recipe; the background tree differs. The source
audit above names the changed GDP import accounting and HO1 household-home
transactions, while confirming stable measurement units and formulas. The
old prototype band therefore is not reproduced as if the background were
unchanged; individual background effects are not inferred from medians.

Source line: `docs/studies/luxury-budget.md`, section 4, value-added and jobs
rows (BEA GDP by industry 2023–25, 4A0; BLS CES 2025 nonfarm employment).
The exact requested dated note is added to section 9.1. The helper verifies
the extracts and primary source references separately. **The remaining
requirements stand**: spend and the wealth base relative to the
same-source main-equivalent seed spread, all three scientific cases,
no-home spells traced, and every original check. Finish that evidence
before the provisional mends/review handoff.

Main 0.9.249 / UX7 `62a04e49b` is fetched. Per the orchestrator's 22:34
instruction, merge it at the next completed study step; the active frozen
run is unchanged. The box is reserved for SFP1 until about 23:20, and the
under-80% laptop admission rule still applies.

### Verified benchmark sources and housing measures

The pinned real-data extracts, read for the original study on 2026-11-17,
give the following source line for the restated criterion:

- BEA GDP by industry, 4A0, 2023–25: the retained
  [value-added extract](../studies/labour-share/bea-va-gross-output.csv),
  rows 47 and 96, sums 2,899.4 billion of other-retail value added and
  88,068.2 billion for all industries. Their ratio is **3.292221%**, rounded
  to the instructed **3.29%**. The extractor `labour-share/bea.py` records
  the DBnomics GDPbyIndustry-25 lineage; the
  [BEA industry-account guide](https://www.bea.gov/resources/guide-interactive-gdp-industry-accounts-tables)
  supplies the primary definitions. These are the retained extract's
  values, not a claim to have downloaded a later revision.
- BLS CES, 2025: the retained
  [employment extract](../studies/luxury-budget/real/employment.csv),
  rows 2, 4, 9 and 28–31, gives
  `(15441.5 - 2049.8 - 3254.0 - 3238.6) / 158438.9 * 100` =
  **4.354423%**, rounded to the instructed **4.35%**. This is retail less
  441, 445 and 455, 6,899.1 thousand jobs, over total nonfarm. Its annual
  values are means of twelve seasonally adjusted monthly observations.
  The [BLS series format](https://www.bls.gov/help/hlpforma.htm#CE) and
  [seasonal-code table](https://download.bls.gov/pub/time.series/ce/ce.seasonal)
  identify the CES prefix's `S`; the original API/table references remain
  in `real/sources.md`. Model staffed posts are the study's nonfarm-job
  proxy, rather than an assertion of identical industry populations.

The source notes and extraction script had incorrectly labeled those CES
series NSA. Correct only the labels, including seventeen CSV note cells:
all other columns in all 32 rows, including the header, are identical.
Their verification SHA-256 is
`8ab39a78483e454e8dc03ccba692e64b092a44ceb3af523a8b95a6b2298f4c94`.
No series, value, averaging operation, benchmark or model changes. Supporting
measurement code is now 35 added / 25 removed lines; the additional CSV and
source-label metadata is 18/18. The original monthly downloads are not
retained in the checked trees; do not claim a fresh reconstruction of them.

The same-seed historical comparison is anchored by
`docs/studies/luxury-budget/out/cmp-margin.txt`, rows 7–12. Published .139
prototype 2 has value added 6.7%, jobs 5.4%, spend 15.0% of GDP and a wealth
base of 5.1 years of GDP; current fully fitted seed 1 has 3.013204%,
3.988933%, 6.996093% and 1.859572 years. Its value-added and job medians are
8.413263% and 8.300386% below the real benchmarks, inside the new bounds.
The source audit names the changed background without allocating those
differences to individual commits. No new .139 JVM is needed to cite the
published comparison, and its discarded raw output is not reconstructed.

For the specified HN1 placement class, all 2,404 closed seed-1 build-trace
rows print `stillUnplaced=0.000`; the finding's threshold is greater than
one. There is no `households with no home` failure. This rules out that
printed threshold-crossing spell, not mathematical sub-millihousehold zero.
The final summary also records a **different** unhoused/evicted people
measure: 27,551 at the end, peak 311,110 at month 2,043. It must not be
silently described as no homelessness, or mislabeled as an HN1 placement
finding. The existing eight trace schemas do not contain its monthly
chronology. The helper traces its source meaning and mechanism separately;
the matched baselines will preserve the same built-in summary for comparison.

### Seed-1 no-home trace completed to the retained evidence

The separately retained `target/LQ2-seed1-housing-trace.json` verifies the
original raw/native, all ten CSVs and seven source hashes. Its SHA-256 is
`c37ef472f783e9209315930109d5c37841737bd91f1b841f11b623837dec74b2`.
The HN1 family-placement condition is absent in all 2,404 recorded months.
The different end/peak unhoused figures are **current people stocks**,
not that month's evictions or unique cumulative victims. LongPlaytest sums
Unemployment's stock and FamilyModel's unhoused families/seekers; the latter
explicitly excludes the evicted adults already in Unemployment.

Its other totals are cumulative flows: 3,532,706 booked eviction shares and
883,177 departures when broke. UnemployedHousehold permits the destitution
transition only off EI. HouseholdBalance books an unfunded share after
savings/credit funding, including a refused or unfunded typed door/guest;
these are model transitions, not a count of court-ordered physical evictions.
HO1 owner arrears are excluded. The next demographics pass caps pending
evictions by the off-EI group; 25% depart and 75% enter the unhoused stock.
Hires, deaths, ageing and other pool exits subsequently reduce it. Job loss
first enters the EI ring; it does not itself immediately create homelessness.
Only housed unemployment groups enter family door demand, so spare vacant
homes alone do not directly clear the unhoused unemployment stock.

Source anchors on `052f72ed5`: LongPlaytest 2018–2023, 2098–2100 and
7690–7696; HouseholdBalance 1679–1682; Unemployment 204–222 and 303–412;
FamilyModel 340–351; Game's eviction/demographic/family phases. This is a
permitted mechanism distinct from the HN1 finding, not proof of a new bug.
The qualitative income/employment-loss trigger also appears in
[HUD's rental-counseling and evictions report](https://www.huduser.gov/portal/sites/default/files/pdf/Final-Eviction-Counseling-Report.pdf).
That evidence does not calibrate these magnitudes or the model's 25/75 rule.

Annual cells provide bounded extra chronology for **UNEMPLOYED:UNHOUSED
only**: 154 positive annual windows in eight blocks of year-end rows:
228–348 (11), 444–480 (4), 528–540 (2), 564–576 (2), 612–888 (24),
948–1284 (29), 1356–1716 (31), and 1800–2400 (51). The first positive
window covers samples 217–228. Those blocks do not establish continuous
monthly spells, and they omit FamilyModel's separate component. Cell
values have six-significant-digit precision, the HN1 trace three decimals,
and summary people counts are rounded integers.

★ Keep this source/mechanism and bounded existence trace without inventing
missing chronology. No original seed-1 scratch history or journal remains;
the eight trace schemas lack the total stock series. A replay could print
monthly PEOPLE through existing bank-window diagnostic flags, but it is
not needed to establish absence of the specified HN1 placement class.
No new failure, owner or queue row follows merely from the permitted
positive stock. Bundle attribution awaits the same-case main-equivalent
summaries and annuals; nothing here claims it is unchanged by the bundle.

### Main 0.9.249 integration

UX7 `62a04e49b` merges without source conflicts. The same two generated
indexes, `docs/harnesses.md` and `docs/map/README.md`, are regenerated by
`--fast`, native 0; Stale reports zero firm and 223 soft findings. The fresh
LuxuryRetailCheck also passes, native 0. Its check first attempts the box,
then correctly returns to the laptop when DM5's gate arrives; the reported
committed memory is 63%, with owned admission wrappers still enforcing 80%.
Kept logs: `target/LQ2-ux7-merge-fast.*` and `target/LQ2-ux7-luxury.*`.

The active study's immutable 0.9.247 snapshot is not changed by this merge.
UX7's changed BuildCard grouping/display queries do not alter the existing
`worksValue` call used by LongPlaytest. No LQ2/RB2/OP2 model input, probe,
report formula or dependency changes in the integration.

The fully fitted seed-0 treatment has now closed, native 1, at the recorded
00:14:19 December 2 exit-file time. The next tool response is observed at
01:16; no simulated month is inferred from that response gap. Its complete
saved output is classified through the common pipeline: actual judge exit
3, known-only, with the native result retained. Detailed final-log and CSV
validation is delegated before economic measurements are accepted.

### Fully fitted seed 0 closes

Seed 0 reaches month 4,005 in 8,325 seconds of primary simulation. Its
native exit remains **1**, solely for one moved Assembly Plant at month
3,994, district (-18,-7), one of 1,941 boxes; drawn 108/108 and counted
64/64 are unchanged. DM5 is the current registered owner. The actual common
judge returns **3**, with no new reds, on the full unchanged raw/native
records. Raw SHA-256 is
`c7350a56cdfe1fc891e707f1af40e7305e6e4a5485604c3df8905028e5f787e7`.
Evidence is in the fully fitted study's `seed0-judge/` directory, including
the exact classifier binary used after the 0.9.249 integration.

All 4,004 completed funding months have their money audits; all ten reloads
match, with no map-count mismatches or dropped boxes. All terminal money
and save fixtures pass. The retained four layout windows compare 56,649,175
boxes in 48 pairs and take 6,274.6 seconds, explaining most of the primary
runtime. The 333 annual city rows and 40,494 unique cell rows are complete;
all six cell aggregates reconcile. Seven traces have 4,004 consecutive rows,
months 2–4,005; the borrow stream has 38 ordered events, months 79–3,072.

A separate exact-seed-0 analysis utility retains native 1 and the actual
known-only judgment. Its 67 negative controls reject changed evidence,
partial output, timeouts, new findings, removed owners, altered source,
data/CSV mutations and other-case acceptance before economic output.
The original native-zero and seed-1 utilities and `report.py` are unchanged.
Kept diagnosis, provenance, rejection controls and target comparisons are
the `seed0-closed-diagnosis.json` / `seed0-known-map-*` /
`seed0-today-known-map-provenance.json` files in the fully fitted folder.

| Seed 0 median statistic | Common m240–m2400 (181 years) | Full m240–m3996 (314 years) |
|---|---:|---:|
| Luxury value added / GDP | 2.721931% | 3.710907% |
| Luxury workers / staffed posts | 2.741090% | 4.694683% |
| Booked luxury payroll / value added | 27.846939% | 31.930920% |
| Luxury spend / GDP | 6.117034% | 8.826796% |
| Spending-rule wealth base / annual GDP | 2.166989 years | 2.363619 years |
| Annual mean charged multiple | 1.876533 | 1.844013 |

Against the instructed real figures, **common-window value added passes**
the strict 25% comparison, 17.2665% below BEA. **Common-window workers
miss**, 36.9864% below BLS. The full-window medians pass both (+12.7935%
and +7.9237%) but do not replace the common window. Both common medians
also miss the old prototype bands. Keep that outlier explicit while the
remaining treatment and paired main-equivalent controls complete. A
closed-data employment-definition/composition audit is delegated; it may
not rescale the report or infer an explanation without actual evidence.

The HN1 placement trace prints 0.000 in all 4,004 months and has no finding.
The separate current people stock ends at 537,275, peaks at 719,852 in month
2,427; cumulative eviction shares are 8,442,011 and departures 2,110,503.
Their definitions remain the separately traced stock/flow mechanisms above,
not unique victims or a reconstructed monthly-spell history.

Rotterdam's fully fitted treatment starts on the same frozen model at
01:25 December 2, admitted at 71.243% committed memory, with exact command
and Java PID retained. Its horizon is still 2,400 with `--earth rotterdam`;
the controller bounds the outer run before the protected restart window.

### Rotterdam and the three-case calibration median

Rotterdam closes natively **0** at month 2,405: 2,404 money audits, six
matching reloads, no count mismatch, dropped box, unexplained layout move
or failure family. The primary run takes 1,395 seconds, of which layout is
117.5 seconds; the whole captured call takes about 25 minutes. All 52 layout
months / 48 pairs remain, comparing 13,575,892 boxes. Raw SHA-256 is
`ba7083ffa35f9c88d3ab940a43d48c64e21bd1eed473aa4f458280d2bb337347`.

The unchanged original native-zero-only analysis utility passes, with all
ten CSVs validated: 200 annual city rows, 22,843 unique cells, all six cell
aggregates reconciled, seven consecutive 2,404-row monthly series and 46
ordered borrow events. Its common m240–m2400 medians are value added
2.550109%, workers 3.475393%, payroll/value added 31.546554%, spend/GDP
5.924312%, wealth base/GDP 1.601807 years and charged multiple 1.871333.
Both real-benchmark comparisons pass, 22.4891% and 20.1059% below the
reference values. Both old prototype bands are missed. Kept evidence:
`rotterdam-closed-diagnosis.json`, `rotterdam-final-medians-m240-2400.*` and
the original helper's provenance in the fully fitted folder.

All 2,404 HN1 placement readings print 0.000, with no finding. The separate
current unhoused people stock ends at 24,610, peak 191,822 at month 2,031;
eviction shares 1,850,780 and departures 462,695 are cumulative flows.
The UNEMPLOYED:UNHOUSED cell is positive in 123 annual windows, first
year-end 264 and last 2400; this is bounded annual presence, not exact
monthly spells or the total stock's full chronology.

The completed treatments, all using the same common 181-year window, are:

| Case | Value added / GDP | Workers / all staffed posts |
|---|---:|---:|
| Seed 0 | 2.721931% | 2.741090% |
| Seed 1 | 3.013204% | 3.988933% |
| Rotterdam, seed 0 | 2.550109% | 3.475393% |
| **Three-case median** | **2.721931%** | **3.475393%** |
| BEA / BLS reference | 3.29% | 4.35% |

The three-case median is 17.2665% below BEA and 20.1059% below BLS, meeting
the instructed about-25% comparison. **Seed 0's jobs reading is still an
individual outlier: 2.74%, about 37% below BLS.** Its full-window result
does not replace the common window. Reply
`20261202-024243-737-orchestrator-1e2e` explicitly confirms using this
three-case median with the model unchanged, keeping that outlier beside it.
`tools/ensemble/README.md`, “Reading a lag”, is read: one seed is a draw,
and an isolated gap is not a mechanism.

The denominator caveat is real and uncorrected. Probe sums all staffed
JobType posts, including farms; BLS CES counts nonfarm establishment payroll
jobs ([BLS concepts](https://www.bls.gov/opub/hom/ces/concepts.htm)). Excluding
actual farm employment would raise the model share, but none of the ten
retained CSV schemas contains that employment by industry. Household cells
group shape/stage/pay tier; labour traces group JobTypes into WageBands.
No imputation, subtraction or rescaling is justified, and no numerical
agriculture contribution is claimed. The closed T0/T1 composition audit is
kept as `closed-T0-T1-employment-composition.json`. Retail fills are near
100% in both; the observed cross-seed composition differences are descriptive,
not a paired causal result. The original metrics and windows remain intact.

### First main-equivalent baseline starts

The same-source seed-1/2,400-month baseline starts with both economic
changes reversed, on the unchanged 052 / HO1 background. Its owned Java
starts at 02:16:26 December 2, admitted at 75.287% committed memory; the
official four-source PATCH compile starts at 75.866%. The exact command
records probe/proto/base/dependencies in that order. The compiled overlay
is frozen with manifest SHA-256
`284f7bc13cc447757c11164b924f306d0db38b0b120d013bb52c1e9bcc4492ba`.
Source/resource/class/dependency/data checks pass, and the unchanged UI
source's compiled ceiling is independently read as 4.0. An earlier freeze
attempt, made before the actual runtime appeared, correctly rejects the
partial compiler output and writes no accepted manifest.

★ Keep the 04:45 protected cutoff. The original two-hour minimum start
budget was a conservative controller choice, not a simulated check. The
matched Rotterdam treatment now completes with every check in 25m22s;
allow its Earth-only control with at least one hour available, more than
twice that measured call. The 4,000-month case keeps the longer admission
budget. No horizon, heap, audit, reload, layout comparison, assertion or
completion requirement changes, and an incomplete timed-out run cannot
be accepted. This may finish the short control before the planned restart;
it does not manufacture the missing full three-case baseline spread.

### DM5 integration and the first control's pre-fix finding

DM5 ships as main `222cb4ea1`, 0.9.250, during the first baseline. Its
changes are the map plan and layout watch; no money-model source changes.
Merge it at the completed baseline step: no code conflicts, the two
generated indexes regenerated, and `--fast` exits 0. Kept integration log:
`target/LQ2-dm5-merge-fast.*`. Its admission wrappers wait above 80%; the
bounded controller prevents a check from extending into the restart.

The scientific arms retain the same frozen 052 / .247 snapshot, which
predates the map fix. This preserves their controlled comparison. Their
native map findings are not erased, and shipped DM5 is **not** named as a
current queued fix or shipping waiver. The provisional ship template drops
that open row and names the historical context instead.

The first main-equivalent seed-1 control closes at month 2,405, native **1**.
Its entire raw output has one failure family: four moved-building findings,
months 603–2396, 17 boxes outside spill districts. The worst is 14 Duplex
boxes of 763 at month 603, district (-4,1), with drawn and counted totals
unchanged. All 2,404 money audits, six reload comparisons and 79 terminal
money/save assertions pass; there is no count mismatch, dropped box, other
failure family or exception. Layout compares 31,737,976 boxes in 48 pairs,
taking 1,755.5 seconds of the 3,175-second primary run.

All ten CSVs are complete: 200 annual rows, 24,349 unique cell rows, every
annual sample count and six cell aggregates reconciled, seven monthly
series of 2,404 consecutive rows, and 29 ordered borrow events. HN1 prints
0.000 throughout, with no finding. The separate people stock ends at
236,215, peak 284,492 at month 2400; cumulative eviction shares/departures
are 1,073,538 / 268,385, retaining their distinct stock/flow definitions.
Raw SHA-256 is
`564fe8d9f0f5032ef892c29d77b918f40a4f694e6086d9ad8084dfd04f8c106c`.

★ Classify this old-source run in its explicit historical context, without
claiming a current gate pass. The genuine 052 combined registry and queue
are archived with the full raw/native/frame and classifier binary. The
registry is byte-identical to that source's record, SHA-256
`a0748cb8f67d93a5af3aaa8fc700caea448e2bdb9dc936bc88c709ce2eb706f2`.
The common judge actually returns 3 with no new reds **as of that source**;
the current branch includes the shipped fix. A separate, exact-data
scientific allowance may measure this complete pre-DM5 known-fixed dataset
only after all final guards and rejection controls pass. The original
native-zero control utility correctly refuses native 1 and remains
unchanged. No conservation/save check, raw status or gate verdict changes.
Detailed diagnosis is `target/LQ2-B1-closed-diagnosis.json`; economic
acceptance and the paired differences are still being verified.

The orchestrator's 03:05 instruction makes the restart sharp at 05:00,
holds new turns from 04:30, and forbids runs extending beyond 04:50.
Owned controllers stop by 04:45. Commit/push every completed step; the
remaining long control resumes after boot rather than crossing that window.

### Seed-1 paired measurements, with historical status retained

The separate scientific validator accepts the exact completed B1 and T1
datasets as **PRE-DM5 KNOWN-FIXED measurements**, retaining native 1 for
both. It verifies the actual as-of-source B1 judge 3 and T1's retained
pre-fix judge 3, the byte-proven source registry/map row and queue, raw/native/
frame/class hashes, and shipped fix `222cb4ea1` lineage. It makes no new
T1 judge-run claim and no current gate/queued-owner exemption. The original
four current/native-zero validators remain unchanged.

Positive validation covers both complete primary runs, all 4,808 monthly
audits, twelve matching reload comparisons, all terminal money/save
fixtures, twenty CSVs, every annual sample/aggregate/trace/event guard,
and the control's frozen source/overlay/command/dependency/data inputs.
There are 172 exact-data rejection controls plus eight receipt controls:
changed money/save/unknown failures, incomplete/timeout data, relabeled
native zero, wrong source/fix/registry/judge/class/frame/CSV and other-case
acceptance all fail before metrics. The scientific acceptance receipt is
`target/LQ2-B1-pre-dm5-measurement-acceptance.json`, SHA-256
`9f224e22bf20e68b3044f033108be641cfc7f4733455605e51fe7d47a27043e5`.
Native results and all twenty CSV hashes are rechecked unchanged afterward.

The common window is the same 181 yearly endpoints, m240–m2400:

| Seed-1 statistic | Main-equivalent B1 | Treatment T1 | T1 minus B1, difference of medians |
|---|---:|---:|---:|
| Luxury value added / GDP | 3.367148% | 3.013204% | -0.353944 pp |
| Luxury workers / staffed posts | 3.861218% | 3.988933% | +0.127716 pp |
| Booked payroll / value added | 27.956862% | 27.304163% | -0.652699 pp |
| Luxury spend / GDP | 5.790086% | 6.996093% | +1.206007 pp |
| Spending-rule wealth base / annual GDP | 1.470237 years | 1.859572 years | +0.389334 years |
| Annual mean charged multiple | 2.591842 | 1.865358 | -0.726483 |

The relative changes of those medians are respectively -10.5117%, +3.3077%,
-2.3347%, +20.8288%, +26.4811% and -28.0296%. A different descriptive
statistic, the **median of same-endpoint T1-minus-B1 differences**, is
-0.474921 pp, -0.615862 pp, +0.076955 pp, +0.782723 pp, +0.238618 years
and -0.733325. In particular the jobs signs differ: the median of paired
differences is not the difference of marginal medians. Both are retained
with their names; neither is an isolated-retail causal claim from one draw.

Kept summary, commands, positive validation, negative/receipt controls and
metric output are `target/LQ2-B1-pre-dm5-*`. **Baseline case count is one;
the three-case spend/wealth-base spread is incomplete.** The treatment
medians remain the previously reported values, not recomputed on a selected
window. No model, harness law or native status changes.

### Short Earth control admitted

The Earth controller starts while memory is above 85% and correctly admits
no JVM. An owned watchdog allows admission only before 03:45, leaving the
reserved hour before the hard 04:45 cutoff; otherwise it stops only the
captured waiting Bash tree. Admission succeeds at 03:28:53, **78.517%
committed memory**, actual Java PID and full command captured, and the
watchdog closes. The unchanged frozen overlay, sources, data and dependencies
revalidate; its UI's compiled ceiling remains 4.0. Every simulated month and
check remains. A complete baseline-0/4,000-month run will not fit before
the restart and must resume afterward.

### Earth control closed, native zero

The Rotterdam main-equivalent control closes at 03:56 with controller and
native exit 0. Its captured Bash/Java processes are gone. The primary run
reaches m2405 in 1,467 seconds: all 2,404 monthly audits pass, all six
reload comparisons match, the map drops no district and all 79 terminal
money/save fixture assertions pass. The 52 layout months compare 48 pairs
and 15,826,408 boxes with no moved box inside or outside the spill; the
layout windows take 168.2 seconds. The full raw log contains no failure.
Its SHA-256 is
`5804bf323da4d32e29c01ef38cfa0822883e0fd8cc251c3cffd09591bbe6ed76`;
the actual native result is retained, never relabeled.

The whole-run diagnostic reconciles all six city/cell aggregates and all
ten complete CSVs: 200 annual endpoints, 23,063 unique annual cells, seven
2,404-row consecutive monthly traces and 45 ordered borrowing events.
All 2,404 monthly build-trace rows print
`stillUnplaced=0.000`, so there is no HN1 placement spell at its greater
than one-household threshold. The separate unhoused-people stock ends at
zero and peaks at 153,278 in m1795. Cumulative eviction shares/departures
are 1,746,731 / 436,683; these remain flows/episodes rather than unique
people or placement spells. The unemployment-unhoused cell is present in
122 annual windows, m276 through m2340; this does not supply missing monthly
chronology. Diagnostic: `target/LQ2-Rdm-control-closed-diagnosis.json`,
SHA-256 `cd0b3306fb30ff8f3c43c2df978cbf6dab9e64996c3642ba3db2b97ebb33e8a4`.

The dedicated Rotterdam validator requires **native zero for both arms**;
no historical allowance is needed or added here. It checks the complete
closed runs, all source/observer/overlay/command/dependency/data pins and
the previously accepted B1 receipt. Positive validation and 128 rejection
controls pass before economics is emitted, including wrong native status,
money/save/unknown findings, incomplete raw/CSV, source/command changes and
receipt tampering. The original validators and money/save laws stay intact.
Eight additional receipt rejection controls pass. The exact native-zero
acceptance receipt is SHA-256
`0329395e19a76831d268031416ad19249711b4242fc7162ed3e1c2603e6bea04`.
★ Preserve the complete first proof set in `target/LQ2-Rdm-before-lf/`
while normalizing the temporary validation scripts to LF. Full positive
validation and all 128 plus eight rejection controls run again to bind the
exact normalized source bytes. Raw/native/CSV data and all numerical
measurements remain unchanged. The original receipt is retained in that
archive, SHA-256
`febad504f6b2b5565658dcec4b882bed6eaff85c11c51c3c7484762a881309a9`.
Tracked repository changes are also verified UTF-8/LF. The helper's first
completed proof turn 44 ends exit 0 at 04:05:42 with its owned watcher
already closed and no JVM started. The LF refresh turn 45 ends exit 0 at
04:14:06; captured metadata PIDs 41152, 14972, 32096 and 49520 are checked
absent. It starts no JVM and leaves no owned proof process.
An equality comparison of the whole proof object flags its expected
`proof.B.helper_sha256` change under LF normalization. The delegated
read-only comparison finds exactly that changed proof field and the
dependent guard receipt hash; all four metric/delta dictionaries, all 128
rejection outcomes and every model/source/command/class/resource/data/
native/CSV binding otherwise match. Turn 46 ends exit 0 at 04:16:47 with
no artifact edits, retests, JVM or persistent process. All helpers and
owned jobs are closed for the restart checkpoint.

The identical 181 yearly endpoints m240–m2400 give:

| Rotterdam statistic | Main-equivalent B_Rdm | Treatment T_Rdm | T minus B, difference of medians |
|---|---:|---:|---:|
| Luxury value added / GDP | 3.180894% | 2.550109% | -0.630785 pp |
| Luxury workers / staffed posts | 3.771107% | 3.475393% | -0.295713 pp |
| Booked payroll / value added | 28.325349% | 31.546554% | +3.221205 pp |
| Luxury spend / GDP | 5.418918% | 5.924312% | +0.505394 pp |
| Spending-rule wealth base / annual GDP | 1.397846 years | 1.601807 years | +0.203961 years |
| Annual mean charged multiple | 2.610258 | 1.871333 | -0.738925 |

The relative changes of those medians are -19.8304%, -7.8416%, +11.3722%,
+9.3265%, +14.5911% and -28.3085%. The separately named **median of
same-endpoint differences** is -0.697060 pp, -0.704259 pp, +4.422545 pp,
+0.239964 pp, +0.070664 years and -0.749600. These compare the bundle on
its identical background; they do not isolate LQ2 from RB2 or equate the
two statistical summaries. Kept output and native-zero receipt:
`target/LQ2-Rdm-control-medians-m240-2400.*` and
`target/LQ2-Rdm-control-native0-acceptance.json`.

The 4,000-month default seed-zero control has not started. The
unchanged under-80% controller refuses it with fewer than two hours before
the protected cutoff. It resumes only after the reboot window, using the
same frozen compiled overlay and original complete fixture/check set.
`target/LQ2-resume-20261202.md` records its exact relaunch point. Baseline
spread remains incomplete until that actual closed third control is proved.

Pre-restart metadata pick against main `222cb4ea1` is **ALL 292 harnesses**
(`BuildingManager.java`, 139 readers), with **money review needed for
TreasuryFund.java**. `--pick` is not run. Latest integrated main 0.9.250's
`--fast` is already exit 0; this checkpoint changes only the records.
There is no provisional ship file or mends claim before the third baseline
control and its spread verdict. The protected restart window is the next
external prerequisite; all city simulations have stopped.

### Post-restart integration: main 0.9.251

Windows reports the new boot at 05:01:04; LQ2 resumes at 05:04 and reads
the orchestrator's instruction to merge main `e7c11341a` (0.9.251,
UX17 with EIF1 and EDL1). Incoming source merges cleanly. Only generated
`docs/harnesses.md`, `docs/map/README.md` and `docs/month-order.md` conflict.
★ Regenerate these from the combined Java source with the owning Maps
tool. The conflict copies are kept in `target/LQ2-main251-conflicts/`;
no generated outline is resolved by hand.

The delegated read-only source audit finds no incoming change to the
luxury study's observer/report/runner/fixture, resource data, LongPlaytest,
households or sectors. UX17 changes alert/display verdicts; automatic
construction still reads the unchanged `CityNeeds.biting()` level.
EIF1 extracts `Unemployment.insuredCapAt()` with exactly the prior
`max(0, wage) * MAX_INSURABLE_MULTIPLE` arithmetic. EDL1 changes visible
map-site lookup. There is no LQ2 source-file overlap or economic formula
change found. This keeps the two immutable matched arms comparable; it
does not label an old-source experiment a latest-main replay.

Integrated `--fast` is exit 0 (`target/LQ2-main251-merge-fast.*`): compile
143 seconds, Maps regenerated, Stale 0 firm / 223 soft findings. Captured
Bash PID 30936 closes; committed memory immediately before launch is
39.956%, with the per-JVM wrappers still requiring under 80%. All three
generated conflicts disappear after regeneration. No owning model or
harness law changes in this integration.

The detached 052 control's full input verifier also exits 0 after boot
(`target/LQ2-B0-preflight-postboot.txt` in that worktree): original model,
observer, compiled overlay, dependencies and baked data all match, with
the existing `proto` overlay present. Completed control outputs are kept.
The seed-zero baseline is still unstarted while its controller's protected
window remains closed until 05:30; its original 4,000-month horizon,
complete checks and four-hour admission/run budget remain intact.

The shared remote main ref then advances to `76d154f91`, adding only
`QUEUE.md`'s KBQ1 record and its brief. Merge `03c9985f7` adopts those
publisher records without editing them on LQ2. Executable source is
unchanged, so the preceding green fast result still applies; the protected
publication files match that main parent.

### Final matched control admitted after boot

The default-world B0 control starts after the protected window opens:
actual Java PID **34688**, born **05:36:49**, admitted at **43.8918%**
committed memory. Captured outer Bash PID is **17460**, its budget 14,400
seconds; Java's observed wrapper parent is **1808**. Root execution session
is 19408. The exact actual command and process metadata are retained in
`seed0-command.txt` in the control output and root's
`target/LQ2-main-equivalent-seed0-java.*` / `*-lineage.json`.

It uses the same detached 052 inputs and frozen overlay as B1 and B_Rdm,
both LQ2 and RB2 off, TODAY founding, seed 0, 4,000 months and the default
world. The official study runner and all month/audit/layout/reload/final
money/save checks remain intact. No heap, horizon, observation phase or
check changes. Its result is not accepted and its economic ratios are not
computed while it is live. Only the actual closed third control, with
native status, full data and source-specific finding guards proved, can
complete the baseline spread verdict.

### B0 closed: full native-zero control

The final control closes with outer and native exit 0; execution session
19408 is collected and PIDs 17460, 1808 and 34688 are all gone at 07:17.
The primary reaches m4005, with all 4,004 monthly audits and ten reload
comparisons passing. All ten journal checkpoints match. Map discrepancies
and drops are zero. Four layout windows (m1000, m2000, m3000 and m3987)
cover 52 planned months and 48 comparisons: 63,936,431 boxes compared,
none moved inside or outside the spill. Layout takes 4,042.9 seconds of
the primary run's 5,834 seconds. All 79 terminal money/save assertions
pass; the full raw has no failure or exception and both clean footers.

Raw SHA-256:
`b53c20d67e7646e973c6c8b1c49ac68fedfb60baf9afe2f412c36b3abd7a717f`.
Actual native-result SHA-256:
`3c04e4e8d4ce0e5c1f64a19ef1d0bcfc0ecc1e520a1b0ff050d717512e54f855`.
The complete data has 333 annual city rows, m12–m3996, 41,232 unique
annual cells and all six city/cell aggregates reconciled. Seven monthly
traces are consecutive m2–m4005, with 55 ordered borrowing events. Exact
command, source/observer/class/resource/dependency/data and frozen overlay
checks all pass. Fifty-nine older validators and receipts remain unchanged.

HN1's `stillUnplaced` prints 0.000 in every monthly row, at its greater
than one-household threshold. The separate current unhoused-people stock
ends at 38,318 and peaks at 601,859 in m3454. Cumulative eviction shares
and departures are 8,646,668 / 2,161,667; these count episodes/flows rather
than unique people or placement spells. No new HN1 treatment finding is
introduced by this control.

The phase-one diagnostic is
`target/LQ2-B0-phase1-v2-closed-diagnosis.json`, SHA-256
`31ba9d01a89b3ec7de1b600beadb5515783b92fd8c216d6d9d287bed7d076d4b`;
its handoff records reproduction and all ten CSV hashes. The first new
diagnostic attempt stops on one Windows-encoded square-metre byte in the
raw display text. Match the original validators' UTF-8 replacement display
decoding, while hashing and retaining the complete original raw bytes.
No data, existing validator or check law changes. New scripts are LF.
Root reviews the complete structural evidence before authorizing the
independent B0/T0 measurement validator and final three-case comparison;
no economic result or spread acceptance is claimed in phase one.

### Main 0.9.252 integration

The orchestrator's 06:39 mail announces UX12 (`fbc481dd7`), with publisher
records `53211b7ee`, and keeps the box order SFP1 gate then AP12. Merge
that main after B0 closes. Source merges without conflict; regenerate the
two conflicting generated documents from the combined source. The updated
CLAUDE.md changes only the interface file count. The non-UI reporting change
is the families' balance-sheet caption, now including their homes; AllChecks
adds MoneyPagesCheck and its display tag. No LQ2 model formula changes.

Integrated `--fast` is exit 0 (`target/LQ2-main252-merge-fast.*`): compile
88 seconds, Maps regenerated, Stale 0 firm / 223 soft. Captured Bash PID
20500 closes; committed memory immediately before launch is 37.832%, with
per-JVM under-80% guards. This build runs after the model JVM is gone; no
parallel model JVM is started. The matched scientific snapshots stay on 052.

### Complete six-case comparison: retained spread requirement fails

All six actual datasets pass the independent positive data/provenance
validation before economics. The new validator retains B0's native zero
and T0's historical native one, binding T0's original actual pre-fix judge
3, full raw/native/frame/class/registry and genuine 052 queue evidence to
the shipped DM5 fix's lineage. This is an exact historical scientific
measurement, with no new T0 judge-run claim, current gate pass or currently
queued DM5 waiver. B1/T1 and Rotterdam's existing receipt bindings reproduce
exactly. All 59 older validators/receipts and 3,277 inventory files remain
unchanged; all twelve metadata subprocesses close.

The complete positive pass, 160 rejection controls, a fresh positive pass
and physical hash verification precede every calculation. Controls reject
changed money/save/unknown failures, native/source/command/case/window
changes and incomplete or altered data. Initial attempts catch two errors
in the new diagnostic's assumptions before computing any economics: the
2,400-month schedule is m600/m1200/m1800/m2387, and B1's four affected map
months differ from its seventeen moved boxes. Correct the new checker to
the exact retained evidence; no old guard, data or model law changes.

The same 181 annual endpoints m240–m2400 give these **median years**:

| Case | Luxury VA / GDP | Luxury jobs / staffed | Payroll / VA | Luxury spend / GDP | Spending-rule wealth base / annual GDP | Charged multiple |
|---|---:|---:|---:|---:|---:|---:|
| B0, both off | 3.712328% | 3.897291% | 25.677169% | 6.430740% | 1.710126 years | 2.619358 |
| T0 | 2.721931% | 2.741090% | 27.846939% | 6.117034% | 2.166989 years | 1.876533 |
| B1, both off | 3.367148% | 3.861218% | 27.956862% | 5.790086% | 1.470237 years | 2.591842 |
| T1 | 3.013204% | 3.988933% | 27.304163% | 6.996093% | 1.859572 years | 1.865358 |
| B_Rdm, both off | 3.180894% | 3.771107% | 28.325349% | 5.418918% | 1.397846 years | 2.610258 |
| T_Rdm | 2.550109% | 3.475393% | 31.546554% | 5.924312% | 1.601807 years | 1.871333 |
| Median of three B cases | 3.367148% | 3.861218% | 27.956862% | 5.790086% | 1.470237 years | 2.610258 |
| Median of three T cases | 2.721931% | 3.475393% | 27.846939% | 6.117034% | 1.859572 years | 1.871333 |

B0/T0's difference of medians is -0.990397 pp VA, -1.156201 pp jobs,
+2.169770 pp payroll/VA, -0.313706 pp spending, +0.456863 years wealth
base/GDP and -0.742825 charged multiple. Relative changes of those medians
are -26.678588%, -29.666778%, +8.450192%, -4.878227%, +26.715173% and
-28.359045%. The distinct median of same-endpoint T0-minus-B0 differences
is -0.548987 pp, -0.451248 pp, -0.135671 pp, +0.585794 pp, +0.154198 years
and -0.744050. In particular the spending and payroll signs differ between
the two summaries; they cannot be substituted for one another.

The common-window main-equivalent seed ranges are:

| Required measure | Baseline range | Outside treatments | Gap above baseline maximum |
|---|---:|---|---:|
| Luxury spending / GDP | 5.418918–6.430740% | T1, 6.996093% | 0.565353 percentage points |
| Spending-rule wealth base / annual GDP | 1.397846–1.710126 years | T0, 2.166989 years | 0.456863 years |
| Spending-rule wealth base / annual GDP | Same range | T1 and treatment median, 1.859572 years | 0.149446 years |

T0, T_Rdm and the treatment median are inside the spending range; T_Rdm
is inside the wealth-base range. Thus the wealth-base condition also
fails under the aggregate-median interpretation, independently of the
per-case spending miss. No rounding, full-window substitution or farm
denominator adjustment removes these failures.

The real-world VA/jobs **three-case median** criterion remains green:
2.721931% / 3.475393%, 17.2665% / 20.1059% below the rounded 3.29% / 4.35%
references, within the instructed 25%. T0's 2.741090% jobs outlier remains
below that band. The fixed model is unchanged; the retained spread
requirement is **false**, so this is not a mends result.

Exact measurement receipt:
`target/LQ2-B0-phase2-measurement-receipt.json`, SHA-256
`f5ee164d0bcab841e14cd6335f89ae9b518f0c8a773c1db9260b12ddb5f2aeea`.
It binds positive proof `a4bbfd1ff7d885b4fae5291e1fb8b36d4b77d31665fb3cb6b51ca85d69f6858e`,
negative proof `0f92e81d5c0e967fefe5c8fcb99ea6b59c0c852d32d64c6aabe2772da2805cf1`
and summary `731a772d12c314f7c7757f4c450d3c6b1a5bbad97f01d05742cb2f5eef1bbde1`.
The compact handoff and exact reproduction commands are
`target/LQ2-B0-phase2-compact.txt` and `target/LQ2-B0-phase2-commands.txt`.
The supplementary 314-endpoint seed-zero results remain explicitly
supplementary and never replace this common-window decision.

### Reality check and source audit of the spread miss

Before treating this as a calibration decision, audit all four RB2 call
sites, settlement order, idle reservation and annual projection against
the brief, and decompose the validated stock/flow ratios. No additional
simulation or standalone LQ2/RB2 arm is authorized here. The fixed
2.5 / 13 / 149 / 39 / 447 model and all conservation/save laws stay intact.

[BEA's industry-accounting definition](https://www.bea.gov/help/faq/1197)
measures retail gross output through sales less goods resold, then subtracts
intermediate inputs for value added. Thus retail sales/quantity and domestic
value added are different measures. [BEA's expenditure explanation](https://www.bea.gov/news/blog/2025-06-03/expenditures-approach-measuring-gdp)
subtracts imports to exclude foreign production already included in final
expenditures; it does not establish that imports alone cause a GDP loss.
The [Federal Reserve's financial-accounts discussion](https://www.federalreserve.gov/econresdata/notes/feds-notes/2015/us-net-wealth-in-the-financial-accounts-of-the-united-states-20151008.html)
distinguishes households' financial claims from nonfinancial and national
wealth. These definitions support checking numerator, denominator and
domestic-margin effects separately. They do **not** settle the acceptable
magnitude of this game's measured spillover or waive the retained spread
requirement. The pending source/data audit must distinguish accounting
identities, implementation defects and plausible bundle-level inference.

### Follow-up result: no own RB2 defect; nominal denominator effects

The source and retained runtime-proof audit finds one reduced value base
per path at all four RB2 call sites. `payTransfer` receives gross value,
deducts positive carried `toRaise` before clearing it, and treats the cash/
idle reservation separately as a liquidity constraint. Game's quotes and
PolicyPreview read the same helper. The annual preview remains the static
earning-nothing illustration intended by the brief. Replacing only the
helper body by identity restores the former gross bases at every dynamic
call site. No extra subtraction or own integration defect is found.

The probe's ratio is the monthly-average **spending-rule wealth base**
divided by annual nominal GDP. Exact matched-endpoint log identities over
the 181 observations give the following geometric changes, treatment
versus its own baseline:

| Pair | Nominal wealth base | Nominal GDP | Wealth base / GDP | Nominal luxury spending | Retail pieces sold |
|---|---:|---:|---:|---:|---:|
| Seed 0 | -35.136079% | -42.978124% | +13.752696% | -38.579298% | +5.145293% |
| Seed 1 | -38.089375% | -47.233066% | +17.328449% | -40.967712% | +24.013940% |
| Rotterdam | -70.149294% | -72.602596% | +8.954505% | -71.375267% | +8.326279% |

Wealth base/GDP is higher at 108 / 118 / 105 of the 181 respective
endpoints; in 65 / 78 / 88 it rises while the nominal wealth base falls. The
ratio pattern therefore does not establish a rising nominal wealth base.
These matched-year geometric summaries are a different statistic
from the marginal medians above. The logarithmic identity decomposes each
matched ratio, without dividing unrelated marginal medians.

These are **nominal current-local-unit comparisons**, not real-output or
real-wealth losses. Sales-weighted unit prices fall, and price indexes,
exchange rates and populations differ between arms. Year-end price indexes
are not annual real deflators. The probe has no annual-accumulator rebasing
hook, but no primary reform call, raw reform marker or large joint index/
parity reset is found; a direct denomination series was not recorded.
No evidence here licenses rescaling the ratios or replacing the study's
observation phase. The measured spread failures remain.

The source candidates are lower retail multiples/counter capacity, the
wealth/surplus plans and savings/cushion/eligibility gates, and the fund's
budget transfers. These identify plausible bundle mechanisms, not isolated
LQ2 or RB2 causes. End-month flags cannot reconstruct purchase-phase gating;
actual carry/due/late series and import-purchase quantities are unavailable.
Retail sell-through is not an import-purchase measure. No additional arm
or simulation is run to fill these gaps without the required later go.

Evidence/handoff: `target/LQ2-B0-phase3-handoff.json`, SHA-256
`29e5c401e2ef1ca9765263cdcde5afdf052dc87068f9a7491affc0a0a575e68f`,
binding evidence `61e26e679939aa47cfc5b09138286a212a108a6af7a37f8da112824316348574`
and addendum `f2171acd6ad6918b3c40033ce163e53a74ae10e54190d56fead5dce6a9d9e048`.
All 3,277 protected files stay unchanged; five metadata processes close.
No model run or acceptance change is made.

### Main 0.9.253, final integration checks and disposition

The orchestrator's 07:47 mail announces SFP1 (`361473a75`, publisher records
`1ab71eed3`), then AP12's ALL dry run/gate and WM2's 80 on the box. Merge
that main. SaveFileCheck and SectorScreen merge without source conflicts;
regenerate four conflicting generated documents. `--fast` is exit 0
(`target/LQ2-main253-merge-fast.*`), compile 80 seconds, Maps regenerated,
Stale 0 firm / 223 soft; captured Bash 3052 closes, admission memory 42.038%.

SFP1's `SectorFlow.of()` adds an Out presentation row from existing
`Statement.powerSold`; its actual consumers are UI/checks, with no monthly
simulation or luxury-probe consumer. The GDP, wealth-base, budget and
observation sources have no incoming change. This supplies no mechanism invalidating
the immutable matched experiment and does not itself call for a replay.

Rerun SaveFileCheck because the incoming batch changed the shared harness:
exit 0 (`target/LQ2-main253-save.*`), one harness, on the laptop because
AP12 reserves the box. Admission memory is 38.135%, captured Bash 16120;
the whole check, regeneration and wrapper close. All conservation/save
assertions are retained. All owned runs and helpers are closed.

★ Keep the exact required implementation and the failed quantitative
finding intact. Generic accounting definitions cannot determine an
acceptable magnitude of the game's spillover, and the source audit
identifies no additional RB2 defect to mend. The 12-01 instruction fixes
2.5 / 13 / 149 / 39 / 447 while explicitly retaining the spread requirement;
this builder cannot report mends under that instruction with these results.
Request the orchestrator's calibration disposition before creating a ship
file or starting the review/ensemble/dry-run sequence. A possible explicit
restatement would allow provisional review and the still-required M1/F1
ensemble gates on this fixed implementation, with the measured spillover
retained as a finding; alternatively scope additional cause-isolation work
before mends. No requirement is silently waived, no queued row is invented,
and no new run is placed on the box.

### 08:13 disposition: readings retained; the 80 judges

The orchestrator replies in cbs-bus mail
`20261202-081331-805-orchestrator-1baa`, read/done at 08:16:

> The retained spread over three paired cases was my screen, not a law,
> and three seeds cannot show a spread has moved. The 80 is the judge.

Keep 2.5 / 13 / 149 / 39 / 447, every conservation/save law and the M1/F1
hard stops. Record the readings beside real comparators, make the ship
file and mail mends; the orchestrator orders the stranger's review. Only
on SHIP run the 80 on the box against main's newest baseline. Run LQ2-only
and RB2-only paired arms only if that verdict changes past the ensemble's
own rule. No additional model run is made for this disposition.

★ Adopt that explicit revised acceptance rule. The immutable phase-two
receipt still says `scientific_requirements_met=false` for the old screen;
do not rewrite it or pretend the three-case range test passed. It is now
a recorded reading rather than a stop to provisional review. The first
80 and its M1/F1 judgment remain outstanding.

#### Real figures beside the readings

The spending line is the households' **gross purchases at the Luxury Retail
counter**, including the imported goods' cost, not the sector's value added
and not jewelry alone. The study's broad real comparator is BEA's other
goods: goods less motor vehicles/parts, food/beverages bought for use off
premises, gasoline/other energy, pharmaceutical/other medical products and
tobacco. In the saved 2025 [NIPA 2.4.5U extract](../studies/luxury-budget/real/pce.csv),
rows 2 minus 4/73/113/121/141 give $2,940.675 billion; [NIPA 1.1.5 GDP](../studies/luxury-budget/real/income.csv)
is $30,861.292 billion. Their derived share is **9.529% of GDP (9.5% rounded)**,
in the 2026-10-29 BEA vintage documented in the study's sources. Thus seed
1's **6.996%** against the three-case baseline maximum **6.431%** is also
shown against real other goods' **9.5%**, with the category difference
explicit. Retail VA's 3.29% and jewelry's 0.34% are different comparisons.

The spending rule's wealth base / annual GDP remains **2.167 years** in
seed 0, **1.860** in seed 1 and the treatment median, against the baseline
maximum **1.710**. In `LuxuryProbe.java`, lines 66 and 74, it is the
household-weighted sum of the positive part of each cell's savings +
converted foreign holdings + government paper + bonds less revolving debt.
Negative cell positions are dropped; company shares, student loans and
mortgages are omitted. The annual-average stock and annual GDP denominator
are unchanged. This restricted numerator is not aggregate financial net
worth, regardless of the original `nw/gdp` field name.

**No real comparator measuring this same restricted base has been
established. The 80 judges its movement.** The Canadian household
net-financial-worth comparison is withdrawn: it subtracts all financial
liabilities, including mortgages, and has different asset coverage.
Matching annual GDP denominators cannot reconcile those numerators. The
Canadian CSV/extractor remain a record of a different quantity; they do not
validate this probe ratio. No Canadian ratio is placed beside these readings.
The remaining CES-source caution was corrected to **seasonally adjusted**,
matching the already verified `S` series; no employment number changed.

#### Which arm the saved evidence identifies

The contemporary 052 paired cases switch **both LQ2 and RB2 off versus
both on**. They establish the bundle readings above, not separate component
effects. The retail-OFF/RB2-only kit was only prepared: zero completed raw
logs, CSVs or results. Initial 154 studies already contain both changes;
589's empty result is no experiment. Source checkpoints alone do not
constitute isolated macro runs. OP2's actual isolated pair is byte-identical
in all eight traces and moves neither line.

The saved historical **LQ2 retail-only** prototype 2 on .139 changes the
ceiling and the same coverage/stock, with no fund change. Its retained
`cmp-margin.txt` reports spending 13.6→12.1 / 13.0→15.0 / 19.1→17.6% and
wealth base/GDP 4.5→3.8 / 4.9→5.1 / 6.6→7.1 years (seed 0 / seed 1 /
Rotterdam). This shows the margin arm can move **both** paths, with different
directions by case. The original CSVs/completion logs were not retained;
these are historical reports, not current 052 contribution estimates.

**LQ2** directly changes the price multiple and counter capacity; **RB2**
directly changes the fund's withdrawal base and fiscal transfer. FundCheck
9f measures RB2's corrected due identity, not an isolated spending/wealth
effect. No executed RB2-only macro pair exists. Therefore the current
6.996 / 2.167 / 1.860 readings cannot truthfully be assigned uniquely to
one arm from the available pairs, and cross-version medians are not
subtracted to manufacture attribution. Record that identification limit
in the ship file; make no new run. Conditional ensemble arms remain the
later rule if the 80's verdict changes. The read-only inventory and OP2
trace recheck leave no job running and change no evidence.

### P1 review mend: correct the wealth-base label

The orchestrator's mail `20261202-084513-513-orchestrator-ed9c` relays the
stranger's sole P1 finding and directs a record-only mend. Source inspection
of LuxuryProbe's accumulation confirms the restricted, zero-clipped cell
positions above. ★ Correct every descriptive probe-wealth label in these
notes and the ship file; withdraw the mismatched Canadian comparator and
state that no matching comparator is established. Preserve all original
model readings, immutable raw field names, receipts and numerical evidence.
No model, probe, constant, conservation/save law or M1/F1 rule changes.
No simulation or JVM is run for this text-only correction. The provisional
marker remains; mail mends for the orchestrator's read before the box's 80.
`git diff --check` and `sh tools/known-reds.sh LQ2 docs/queue/LQ2-ship.md`
pass; the latter output is `target/LQ2-P1-known-reds.txt`. The metadata-only
pick remains **ALL, 293 harnesses**, with money review for TreasuryFund
(`target/LQ2-P1-pick.txt`). No `--pick` harness run is started.

### Review SHIP and main 0.9.254 integration

The orchestrator clears the P1 mend at `5920ef344` as the review's **SHIP**
in mail `20261202-085511-224-orchestrator-20a1`. Its separate box go is
still required for the 80. Mail `20261202-093855-208-orchestrator-e478`
announces AP12, main 0.9.254 (`026584c4f`), and places LQ2 after HCT1/HT1-H,
WM2, CRL2 and MWT2. No ensemble or dry run starts from either notice.

Fetch and merge main through publisher records `75302b9c3`. All source
merges cleanly; regenerate four conflicting generated documents. The
delegated integration audit finds AP12's BuildingManager change confined
to `basePricePerPoint()` memoization within a WorksValue reading. The
luxury templates remain 13/39 and 149/447, with ceiling 2.5. AP12 does not
touch LuxuryRetail, TreasuryFund, Household, LuxuryProbe or the catalogue.
Its held advice inputs have no direct LQ2/RB2/OP2 formula intersection.
The frozen .247 paired studies retain their historical source; this
integration does not turn them into newest-main experiments or substitute
for the pending newest-baseline 80.

`--fast` passes, exit 0, compile 94 seconds, maps regenerated, Stale
0 firm / 223 soft (`target/LQ2-main254-merge-fast.*`). Captured Bash
37688 closes; memory admission is 52.878%, with each JVM separately
guarded below 80%. Generated month-order links keep their existing
Markdown hard-break spaces; the documentation diff check reports those
when regenerated line numbers change. The two hand-edited records pass
`git diff --check`.

LuxuryRetailCheck also passes, exit 0, one harness, 30 seconds
(`target/LQ2-main254-luxury.*`). The box has three checks, so the runner
uses the laptop at 58% committed; captured Bash 38676 closes. Compile is
8 seconds, maps regenerate, Stale remains 0 firm / 223 soft. The natural
first decade records 88 staffed months and 1,505 pieces, startup once,
88/88 wage bills paid (payroll 94.799279, largest gap 0, no missing
snapshots), net income 141.159102 and 119 money audits with zero failures.
No unexpected red is found. ★ This focused rerun covers the shared
BuildingManager merge; no incoming save field or save-path change calls
for another SaveFileCheck before the eventual ALL gate. The known-reds
ship-file validator passes. No ensemble, dry run or `--pick` suite starts;
the provisional marker remains and the newest-baseline 80 awaits box go.

### Main HT1-H integration, 11:33 notice

Mail `20261202-113322-577-orchestrator-287d` announces untagged main
`29b348201` (HT1-H), including the new known-red ownership in HT1-H2 and
RTS1. Merge it at this whole step. The incoming Java changes are harnesses
only; the FundCheck source merges cleanly and four generated-document
conflicts are regenerated. The delegated source audit confirms RB2's
section 9f, its invocation and the adjusted-value section-9d oracle are
untouched. Incoming section 10 causes live Retail paper and cap room in a
fresh scratch fixture; its world holdings clear through the real ledger,
and the cap rejection still requires no purchase, unchanged capped holdings
and the precise cap reason. The cash, tax, draw and money-audit laws remain.
No model or retained measurement changes; review SHIP and the outstanding
separate box go for the newest-baseline 80 remain as recorded above.

`--fast` passes, exit 0, compile 94 seconds, maps regenerated and Stale
0 firm / 223 soft (`target/LQ2-ht1h-merge-fast.*`). Captured Bash 10276
closes; admission committed memory is 56.549%, and each subsequent JVM
uses the existing below-80% guard.

The full FundCheck passes, exit 0 with **all checks passed**
(`target/LQ2-ht1h-fund.*`), compile 9 seconds, maps regenerated, Stale
0 firm / 223 soft. WM2 reserves the box, so the runner uses the laptop at
53% committed. Captured Bash 20832 closes. Section 9f's funded carry,
both preview dials, stopped-dial projection, late-first settlement and
cash conservation pass; its illiquid case retains the whole unpaid
promise and reduces all three value bases even when nothing is paid late.
Section 10's actual fair/limit posting, cancellation, cash/world/ledger
cap acquisitions and zero-purchase cap rejection all pass, with closing
audits. No unexpected red is found.

Retire the old `FundCheck | a limit posts at its limit | HT1-H` ship-file
row after that unqualified pass. Main's registry has no replacement
FundCheck exemption; the incoming HT1-H2/RTS1 rows retain their own owners.
`tools/known-reds.sh LQ2 docs/queue/LQ2-ship.md` passes and its combined
record contains no FundCheck row (`target/LQ2-ht1h-known-reds.txt`). The
hand-edited records pass `git diff --check`. No conservation/save law,
M1/F1 stop, model or fixture in LQ2's own proof is changed. Both launchers
and the read-only helper have finished; no ensemble or dry run starts.

### Main 0.9.255 integration, WM2

Mail `20261202-123333-335-orchestrator-7e9b` announces main 0.9.255,
WM2 at `b7c721154`. Merge it at this whole step. All source merges
cleanly; regenerate three conflicting generated documents. The delegated
integration audit and the narrow Game diff confirm that RB2's shared
adjusted-value callers and TreasuryFund's capture before clearing
`toRaise` are preserved. WM2 retains the currency's first money audit,
settles the window again after the expectations handoff, and strikes
both final audits. It introduces no second foreign funding settlement,
foreign month or interest bill. Foreign-owner wipes remain available to
both audit strikes and clear afterward. There is no incoming save/schema
change.

The global industry-ring known-red entry still belongs to CL7. LQ2's
sole historical LongPlaytest row keeps its original distances and source;
the updated main registry supplies its own current reading. The frozen
paired studies retain their historical provenance: WM2's changed trace
does not establish the combined LQ2/WM2 outcome. The newest-main baseline
and the 80 still await the separate box go; no ensemble is started here.

`--fast` passes, exit 0, compile 119 seconds, maps regenerated, Stale
0 firm / 223 soft (`target/LQ2-main255-merge-fast.*`). Captured Bash
15584 closes; admission committed memory is 53.729%, and each JVM uses
the existing below-80% guard. The error log is empty.

FundCheck passes unqualified, exit 0 and all checks passed
(`target/LQ2-main255-fund.*`), compile 6 seconds, maps regenerated, Stale
0 firm / 223 soft. HCT1 reserves the box, so the runner uses the laptop at
56% committed; captured Bash 29644 closes. Section 9f's funded and
illiquid carry, adjusted due/previews, late-first payment and exact cash
conservation all pass, including the entire unpaid promise with no cash.
Section 10's real cap acquisitions and zero-purchase cap rejection pass.
No unexpected red is found and the error log is empty.

BankRulesCheck passes, exit 0 with zero failures
(`target/LQ2-main255-bankrules.*`), compile 4 seconds, maps regenerated,
Stale 0 firm / 223 soft. It runs on the laptop at 58% committed while
HCT1 reserves the box; captured Bash 14800 closes. All three WM2 reprice
fixtures observe the same-month third settle and funded collateral limit.
Calls repay or remain owed to the cent, and next month's opening matches
the prior close. Both audits preserve every foreign gross/net figure and
households to the bit; repayment destroys domestic money, with the money,
bank and central bank conserved to the cent. Rescue valuation survives
both strikes, clears afterward and does not recur next month. No unexpected
red is found. Raw named-harness logs are retained as
`target/LQ2-main255-fund-native.log` and
`target/LQ2-main255-bankrules-native.log`.

★ Verify this shared financial-phase merge with `--fast`, FundCheck and
BankRulesCheck, sequentially. Those directly cover RB2's settlement and
WM2's final audit/late-call interaction; the diff supplies no reason to
repeat unrelated harnesses or the historical probes. The ship-file
known-red validator and hand-edited-record diff check pass. No model law,
fixed luxury value, conservation/save check or M1/F1 stop changes. All
three launchers and the read-only helper finish; no ensemble or dry run
starts, and the provisional marker remains pending box go.

### Main 0.9.256 integration, CRL2 and format 68

Mail `20261202-155212-935-orchestrator-2d5d` explicitly announces CRL2
at `2323f9252` and the **68/68 save format/load floor**, directing its
merge. All source merges cleanly; regenerate six conflicting generated
documents. The delegated audit confirms the only incoming BuildingManager
change is an attribution comment; the fixed luxury values and IDs remain
unchanged, as do TreasuryFund and RB2's settlement callers. Removing the
WORLD_MIX preset changes saved reserve-policy ordinals, so the incoming
floor deliberately rejects format 67 and earlier rather than reinterpreting
their policy. LQ2 adds no saved field and needs no bump from 68.

The untouched-main **format-67 month 384→396/twelve-audit proof above is
historical pre-CRL2 evidence, not a claim that format 67 still loads**.
Keep that fixture and reading unchanged. SaveFileCheck's current-format
roundtrips and `rentWeightsCrossASave()` cover native format-68 save/load,
two-month continuation and both money audits. The RB2 positive-toRaise
roundtrip, independent net-value due oracle, positive-paidLate roundtrip
and cash-conservation laws remain intact. Seven-field fund compatibility
is missing-field compatibility inside a current-format file; it does not
permit an older file through the new floor. Preserve all authentic
format-67 refusal, file-preservation and running-city assertions.

The sole LQ2 LongPlaytest known-red still belongs to CL7. Keep its original
74.72/73.58 km reading; main's refreshed 48.36/43.36 km reading has its own
source. The historical paired studies retain their provenance, and the
newest-main 80 still awaits the orchestrator's separate box go.

`--fast` passes, exit 0, compile 141 seconds, maps regenerated, Stale
0 firm / 223 soft (`target/LQ2-main256-merge-fast.*`). Captured Bash 3344
closes; admission committed memory is 59.125%, and each JVM uses the
existing below-80% guard. No unresolved source or generated-doc conflict
remains.

SaveFileCheck passes, exit 0 with all native checks passed
(`target/LQ2-main256-save.*`), compile 4 seconds, maps regenerated, Stale
0 firm / 223 soft. HCT1 reserves the box, so the runner uses the laptop at
59% committed; captured Bash 31336 closes. Native format-68 save/load and
both continued months pass, with both money audits closing each month.
The authentic format-67 old-policy fixture is refused while both files
and the running loaded twin remain intact. RB2's positive-toRaise and
positive-paidLate roundtrips pass. The independent net-value due oracle
finds zero new due/payment/carry after reserving the old withdrawal; exact
sale proceeds and cash conservation pass, as do the seven-field fund and
default-rule fallbacks. The full native log is retained as
`target/LQ2-main256-save-native.log`. No save or conservation assertion is
weakened to accommodate the floor; the incoming refusal is verified.

CreditsCheck also passes, exit 0, native `CreditsCheck: all ok`
(`target/LQ2-main256-credits.*`), compile 7 seconds, maps regenerated,
Stale 0 firm / 223 soft. Its estimated box duration is below five seconds,
so it runs on the laptop at 76% committed, still under the guarded 80%
limit; captured Bash 10776 closes. Live Credits entries, historical/modern
source notices, licence references, ECB/Bank of Canada README notices and
missing-resource negative controls all pass. WORLD_MIX/COFER_SHARES
absence and the old-ordinal save floor guards pass. The raw native log is
retained at `target/LQ2-main256-credits-native.log`.

★ Use `--fast`, SaveFileCheck and CreditsCheck sequentially for this
integration: they cover the shared save harness, accepted-format
continuation, explicit new floor and credit/resource changes. No incoming
RB2 settlement, caller or fixture change justifies repeating FundCheck;
there is no need to replay the historical probes. Ship-file known-red
validation and the hand-edited-record diff check pass. All three
launchers and the read-only helper finish. No ensemble, dry run or
`--pick` suite is started; review SHIP remains recorded and the provisional
marker remains until the separately ordered box work is complete.

### Laptop shutdown checkpoint, 2026-12-02 16:16

The orchestrator's urgent mail `20261202-161552-024-orchestrator-8758`
requires an immediate pushed checkpoint and stop before the laptop goes
offline until 21:30. The completed model/integration state is pushed at
`638b383d2a3432eafdfa6d7a85b390197fc96745`, with main 0.9.256/CRL2
`2323f9252` merged. Code and owning proofs are complete; review **SHIP**
was cleared at `5920ef344`. The current `--fast`, SaveFileCheck and
CreditsCheck all exited 0; their detailed receipts and retained log paths
are directly above. The pick remains **ALL, 293 harnesses**, money review
TreasuryFund (`target/LQ2-main256-pick.txt`). The ship file remains
**provisional**, confirmed on origin; the tree is clean before this note.

No ensemble or dry run has started. No owned run or helper remains active:
the latest Bash PIDs 3344, 31336 and 10776 and their launcher sessions
2046, 3066 and 22723 all closed with exit 0. There is nothing to terminate.
Saved PID files are historical; do not kill a later process reusing a PID.
Start no harness, merge or JVM during this shutdown checkpoint. Push this
notes-only commit, then end the turn; no reply mail is requested.

**Next step after the 21:30 resume:** read the bus and wait for the
orchestrator's explicit post-21:30 **box go**. Resume itself is not that
go. Before the authorized 80, fetch and merge main if it moved, then run
the 80 on the box against its newest baseline. Keep the fixed luxury
values and all conservation/save laws and M1/F1 hard stops. Isolated
LQ2-only/RB2-only arms run only if the ensemble verdict changes past its
own rule. Record/commit the ensemble result and baseline as required;
then, with the pick ALL, mail `LQ2 dry run?` and wait for a separate go.
No `--pick` suite may substitute for that dry run. The provisional marker
is dropped only at the end in its own commit and verified absent on origin.
The format-67 continuation proof stays historical; accepted format 68 and
the authentic format-67 refusal are green, with no LQ2 save-field bump.

### Laptop resumed, 2026-12-02 20:05

Mail `20261202-200429-745-orchestrator-baeb` reports the laptop back at
20:05, superseding the earlier expected 21:30 return. It places LQ2's 80
after MWT2's pick and KPZ1's dry run, approximately 21:05, then SW3.
That estimate is **not box go**; the orchestrator still gives a separate
explicit go. It names **`docs/ensemble/0.9.255.md` (WM2)** as the newest
baseline to compare against. Use that assigned comparator.

The clean pushed shutdown checkpoint is `4c1c2fb1f`; the completed code
state remains `638b383d2` with main 0.9.256 merged, the green checks and
format-68/current-versus-historical-save distinction above. No owned run
survives the shutdown and no new harness, merge, JVM or box run is started
for this resume notice. Next: await explicit box go, fetch/merge any newer
main before the authorized 80, and compare it against the assigned WM2
baseline. The conditional isolated arms, M1/F1 stops, separate ALL dry-run
go and last-commit marker removal remain as recorded in the checkpoint.

### Main 0.9.257 integration, MWT2

Mail `20261202-210300-558-orchestrator-0dae` announces MWT2 at
`fda9674de`, main 0.9.257, still save format 68. Merge it at this whole
step. All source merges cleanly; regenerate the two conflicting generated
documents. Incoming source is confined to the map's land/geology reads,
worker/UI plumbing and its harnesses, plus the version. CLAUDE.md changes
only the interface count from 97 to 98. No new LQ2 field or format bump
is introduced. The assigned 80 comparator remains WM2's
`docs/ensemble/0.9.255.md`; the ensemble still requires explicit box go.

The delegated audit finds no LQ2 interaction: worker reads use copied land
and private Earth worlds, and supplied-world overloads preserve arithmetic.
The luxury values, RB2 withdrawal, monthly economics, save fields and
SectorScreen's decimal ceiling remain untouched. The frozen .247 studies
keep their historical provenance; no new paired run is implied.

`--fast` passes, exit 0, compile 168 seconds, maps regenerated, Stale
0 firm / 224 soft (`target/LQ2-main257-merge-fast.*`). Captured Bash
37684 and launcher session 2219 close; admission committed memory is
75.065%, with every JVM guarded below 80%. Stderr is empty. ★ No named
harness repeat is warranted by this unrelated UI/worker merge; MWT2's
shipped 49-harness pick already has its own known-only verdict. The
hand-edited-record diff check and ship-file known-red validation pass.

The read-only helper also prepares the 80 command for the later explicit
go: 16 seeds (0–15) × AUTO2/ZERO_SLACK/ZERO_HOT/SHOCK/HIGH, assigned WM2
baseline, stock box runner and Python scorer. Its stock script can fall
back locally, so prepend a separate owned guard directory whose java,
javac and mvn shims refuse laptop fallback before any local model JVM.
This guard must not replace the active short-check memory shims. It is
preparation only: no ensemble, dry run or `--pick` suite starts. The helper
and owned fast job finish; the provisional marker remains pending box go.

The first post-merge pick reports 777 changed files rather than 43. A
delegated diff audit finds exactly **734 date-only map pages**: the box's
CodeMap stamp is 2026-12-03 UTC, the laptop's 2026-12-02. All 15 own source
blobs match the pre-merge branch. ★ Restore only maps whose bytes become
identical to main after normalizing that one CodeMap date line; retain all
14 substantive map differences and aggregate generated documents. The
metadata-only cleanup restores 734 pages and returns the meaningful diff
to 43 files. It changes no source, fixture, result or line-number mapping;
no JVM or harness repeat is warranted. The metadata pick still requires
ALL, 293 harnesses, with money review for TreasuryFund. Its guard-based
box-only launch protocol is retained in `target/LQ2-ensemble-next.md`.

### Authorized 80 and main 0.9.258 integration

Mail `20261202-220149-076-orchestrator-8f9f` gives explicit **LQ2 80 GO**
at 22:04, reserves the box for LQ2 for 50 minutes, directs a merge of
KPZ1/main 0.9.258 plus its records first, and fixes the comparator at
`docs/ensemble/0.9.255.md`. The ALL dry run still requires a later go.
Mail `20261202-220202-201-orchestrator-2d54` announces that main.

Merge `8b804ae18`, including KPZ1 `f4f1073cc`. All source merges cleanly;
regenerate two conflicting generated documents. The delegated source
audit finds the SectorScreen overlap disjoint: retain LQ2's decimal
ceiling and KPZ1's power caption. SectorFlow centralizes the display name
and caption; monthly calculations are unchanged. Finances/WalkRows changes
are display ordering/geometry. No LQ2 economics, save or assigned-baseline
source changes arrive. Save format/load floor remain 68.

`--fast` passes, exit 0, compile 151 seconds, maps regenerated, Stale
0 firm / 224 soft (`target/LQ2-main258-merge-fast.*`). Captured Bash 30940
and launcher session 24333 close. Admission memory is 73.634%; each JVM
uses the below-80% guard. ★ No unrelated named harness repeat is needed
before the authorized 80. Remove only CodeMap date-only regeneration as
in the preceding merge, retaining every substantive mapping. Commit and
push this exact model before dispatch. The owned launcher uses the
configured box addresses, 16×5 arms, WM2's assigned baseline and separate
java/javac/mvn refusal shims to prevent laptop fallback. It captures its
controller PID and waits with a 7,200,000 ms timeout. No ALL suite/dry run
is started by this authorization.

### Final-model 80: hard PASS against WM2, 2026-12-02 22:45

The authorized run `LQ2-main258` finishes on the box in 34.2 minutes,
native and controller exit **0**. All **80/80** runs complete, 16 per
policy, at their intended horizons: AUTO2 2400, ZERO_SLACK 2040, ZERO_HOT
402, SHOCK 840, HIGH 720. There are 80 CSVs and 80 timing markers, no
missing/short runs, and 64/64 paired policy comparisons. **M1/F1 pass all
10 hard criteria**: every policy has zero failed/unread money-audit
months and zero finding runs out of 16, as in the assigned baseline.

Provenance: pushed model `bfc9e37da6d8182defd75f8542ff621f5890b111`,
main `8b804ae18` (KPZ1/main 0.9.258), snapshot 2026-12-03T02:10Z,
gatebox/OpenJDK 21.0.13. The explicit comparator is
`docs/ensemble/0.9.255.md`, WM2's `611c8b39e`, not a rerun of main.
Real `/home/jerus/cbs/main/data/earth-2.bin` (281,761,695 bytes) and
`world-1.bin` (8,712,947 bytes) are present and named in the snapshot;
there is no generated-data fallback or local model JVM. Owned Windows
controller PID 3776 and launcher session 31123 close normally.

Complete retained evidence is `target/ensemble/LQ2-main258/`: `score.md`,
`summary.json`, `baseline.md`, `snapshot.txt`, `progress.txt`, the 80
policy/seed CSVs, `logs/` and `times/`. Controller output/status is
`target/LQ2-main258-ensemble.*`. The generated baseline is committed as
`docs/ensemble/LQ2.md`; only its heading/intro version becomes `0.9.266`.
Its fenced JSON, model commit, date, host, data paths and table remain
unchanged.

The full scored record is **22/26**, against WM2's **23/25**. H2 becomes
non-vacuous and adds a scored row; these are different denominators.
Rounded readings and every verdict follow; the baseline artifact retains
all ranges, thresholds and per-seed information.

| Measure | WM2 baseline | LQ2 bundle | Verdict baseline → bundle |
|---|---|---|---|
| M1/F1, five policies | All 10 pass, zero audits/findings | All 10 pass, zero audits/findings | PASS → PASS |
| A1 AUTO2 annual inflation, in-band seeds | 2.68%, 13/16 | 3.09%, 7/16 | PASS → FAIL, info |
| A2 longest high-inflation spell | 18 months | 24 months | FAIL → FAIL, info |
| A3 deflation spell; final/peak people | 0 months; 99.82% | 0 months; 99.61% | PASS → PASS |
| S1 ZERO_SLACK excess inflation | 2.87% | 3.30%, 16/16 within currency allowance | PASS → PASS |
| H1 | Retired | Retired | RETIRED → RETIRED |
| H2 recovery excess inflation | +0.53% | −1.74%, 13/16 below prior excess | VACUOUS → PASS, info |
| K1 SHOCK peak index over twin | 18.04% | 18.00% | PASS → PASS |
| K2 recovery inflation; twin excess | 2.41%; −0.40% | 3.09%; −0.31% | PASS → FAIL, info |
| R1 HIGH excess inflation | −2.43% | −1.76% | PASS → PASS |
| R2 HIGH unemployment difference | +0.35 percentage points | +0.31 percentage points | FAIL → FAIL, info |
| R3 HIGH inflation difference, m660–720 | −2.42% | −1.60% | PASS → PASS |
| T1 reaches 40k people; median month | 16/16; 640 | 16/16; 618 | PASS → PASS |
| T2 AUTO2 ending people | 6.259m | 6.610m | PASS → PASS |
| T2 ZERO_SLACK ending people | 4.229m | 4.687m | PASS → PASS |
| T2 ZERO_HOT ending people | 12.72k | 10.55k | PASS → PASS |
| T2 SHOCK ending people | 126.5k | 140.2k | PASS → PASS |
| T2 HIGH ending people | 55.51k | 64.56k | PASS → PASS |

★ Apply the README/contract's M1/F1-only batch rule: the hard verdict
remains PASS, and the A1/H2/K2 informational verdict changes remain visible
rather than being treated as new ship stops. No isolated arm is started
on the unchanged hard batch verdict. These are bundle measurements; they
do not identify separate LQ2/RB2 contributions. Fixed 2.5/13/149/39/447,
all conservation/save laws and all score thresholds remain unchanged.

The delegated lag assessment compares all 721 common monthly endpoints,
m480–1200, using the same AUTO2 seeds 0–15. Fresh/base population medians
are 15,566/16,915.5 at m480 (0.920221×), 34,093.5/32,844 at m600
(1.038043×), 82,104.5/66,265 at m720 (1.239033×),
229,563.5/186,648 at m960 (1.229927×), and 691,350/484,816.5 at m1200
(1.426003×). The largest symmetric difference is **1.473869× at m1172**;
no endpoint exceeds 1.5× or 2×. Under "Reading a lag" this difference is
inconclusive; its mandatory 32-seed control threshold is not triggered.
No mechanism is inferred or extra simulation launched.

The ensemble and read-only helpers have finished. Commit the baseline and
records, mail the M1/F1 and score verdict, then ask `LQ2 dry run?` because
the metadata pick remains ALL. The later ALL dry run still needs explicit
box go. The readiness marker remains provisional; no dry run has started.

### Ensemble accepted; waiting for ALL dry go

Mail `20261202-225052-380-orchestrator-01e2` reads the 80 PASS, explicitly
accepting the hard 10/10 and the recorded A1/K2 informational changes.
The verdict mail is `20261202-225015-763-LQ2-25a2`; the ALL dry-run
request is `20261202-225015-855-LQ2-28db`. The baseline/full result was
pushed at `6b13c4762`; a notes-only R3 label correction at `b96548c79`
names its actual m660–720 inflation difference, with all numbers and the
baseline unchanged.

The orchestrator schedules LQ2's ALL dry run immediately after MSB1's
current gate, approximately 23:40, and will mail **LQ2 dry go**. Merge
main 0.9.259/MSB1 first when it lands. The estimate is not authorization
to start. No control arms or new model runs are requested or started;
all owned launchers/helpers are finished. Keep the provisional marker.
Next: integrate that main, wait for the explicit dry go, then run
`sh tools/gate.sh LQ2 --dry-run` with timeout at least 7,200 seconds and
wait for `gate exit`. After the dry run change only notes and ship file;
put its gate-run comment on the ship file's first line, validate known
reds, and drop the readiness marker last in its own commit when ordered.

### ALL dry go and main 0.9.259 integration

Urgent mail `20261202-233707-349-orchestrator-8280` authorizes the ALL
dry run on the free box, requires main `621594042`/MSB1 (0.9.259) first,
a 60-minute LQ2 reservation before the run and release afterward. Its
gate-run identity must be the **box** path, not the laptop copy. Merge
that main: all source merges cleanly, with two generated-index conflicts.
The delegated audit confirms MSB1 changes site-box deduplication,
geometry/cache invalidation and map harnesses; no economic monthly path,
money formula, save field, LQ2 value/helper or OP2 file changes. Save/load
floor remain 68. The accepted bfc9 80 is retained; no new 80 is requested.

The local `--fast` attempt never reaches compilation: its below-80%
guard waits while committed memory ranges above 82–89%. Stop only its
captured Bash PID **40408** and children; launcher session 60953 closes
exit 1, with no compiler diagnostics, JVM start or updated maps/Stale.
This is an intentionally stopped resource waiter, not a red finding.
★ The authorized ALL dry run supplies the same compile/maps/Stale and
all 293 harnesses on the box; no check is omitted or called green here.

Resolve the two generated indexes with a date-normalized three-way merge.
Only aggregate totals also conflict: disjoint harness assertion counts
36,128 + 36,108 − 36,094 give **36,142**; source-tree totals combine to
747 files, 806,077 lines, 36,612 methods and 8,080 constants, with main's
version 0.9.259 and format 68. All body merges are clean and preserve both
sets of labelled assertions/mappings. This changes metadata, not a fixture
or law. The remote dry run will regenerate and validate the actual maps.

`bash tools/check-box.sh --reserve LQ2 60` succeeds at 23:47; refresh that
owned reservation immediately before dispatch and release after terminal
gate exit. The owned launcher captures its controller PID, waits at least
7,200 seconds and refuses laptop fallback: its `CBS_GATE_MAIN` is a
validated nonexistent absolute sentinel, which the client fallback would
fail before creating a local gate; the variable is not serialized to the
box. Separate java/javac/mvn refusal shims provide a second guard. The
box uses its own real main and data. Commit/push before dispatch; afterward
change only these notes and the ship file. The readiness marker remains
provisional pending the actual ALL verdict.

### First ALL dry stopped on NEW reds; investigation reopened

The first dry run finishes at 2026-12-03T04:39:14Z: gate/native/controller
exit **1**, suite exit **4**, reservation-release exit **0**. The full
selected suite completes in 2,963 seconds: **291 checks, 272 passed,
19 failed**. Registry/pick count 293 is not the run count: standard nightly
selection omits unpicked GlobeCheck and IslandLinkCheck, so 291 is the
complete gate-selected set. The ship suite stage is 2,987 seconds.

Kept remote run: `/home/jerus/cbs/runs/cbs-gate-LQ2-7a37HKao`, branch
`8544e904d2b95aa654e713a8a4cc05c11732ef15`, main
`621594042168aa4951421c6d0fec7ef5da403978`. Main is unchanged before/after.
The evidence copy is
`C:\Users\Jerus\AppData\Local\Temp\cbs-gate-LQ2-7a37HKao`; this laptop
copy is not a gate-run identity. Controller PID 45268/session 55525 close;
no dry process remains. This **failed** run is not claimed green/reusable
in the ship file.

The judge reports **33 unnamed rows across nine NEW harnesses**:
ForeignDebtCheck, MonetaryCheck, HealthCheck, ReloadCheck, MapCheck,
KeptCheck, Village1900Check, IssueCapCheck and MoneyPagesCheck. Ten other
failed harnesses are known-only. Raw labels and logs remain in that run;
the automatic stop mail is `20261203-003916-153-LQ2-d970`.

ReloadCheck's **five save/continuation identity failures are blocking**,
not fixture exemptions. First reported at month 1202+1:
`bankMonthLines[5]` (lentToHouseholds) is 43.3944519544499 versus
43.39445171705886, 279 encoded home-position loan arrays differ, and
housingInventory length differs. At +2 the differences amplify. Caused
1209+2 also differs in history fundValue, 1.11260459330223e12 versus
1.11260459330052e12. SaveFileCheck/Determinism/AutoBuild passing does not
clear this law. Read-only tracing establishes that packed loan doubles
are lossless; the initial whole-save identity is not asserted, so an
initial PASS is unproven. Exact root cause remains under investigation.

The real-block mail is `20261203-002011-447-LQ2-ee0d`. The orchestrator's
reply `20261203-002206-253-orchestrator-89fc` states main's prior full
suite was green on these new lines, and requires isolated scratch
rollback checks before attribution: revert LQ2, RB2 and OP2 separately,
run ReloadCheck alone on the box for each, then trace the first field to
the unsaved/re-derived state read. A latent main-path cause must be
reproduced by a main fixture and mailed before mending; HCT1 is not on
main and cannot be named as the cause. No identity tolerance will change.

Prepared private scratch branches/worktrees (no rollback on batch/LQ2):
`check/LQ2-rd-lqoff` restores only the four Luxury Retail production/data
files from main; `check/LQ2-rd-rboff` makes the shared value helper identity
and restores all four gross-base callers; `check/LQ2-rd-opoff` restores the
three dormant-flag production files. `check/LQ2-money-lqonly` starts on
main with only those four Luxury Retail files for the requested Monetary
attribution. The source manifest is `target/LQ2-controls-prepared.txt`.
Checks use direct `tools/check-box.sh`, avoiding its batch wrapper's local
compile/fallback. UX14's gate has priority when ready; no extra ALL run
starts without a new go.

Other instructions from that reply remain open: identify Money page's
re-made node with a Kept diff, allocate a new queued id ahead of UX22 and
name that main fault; isolate Monetary annual phase sensitivity with only
Luxury Retail and check the real CPI law with a source before any bound
restatement; trace MapCheck's disconnected plot/building to placer or data.
No Luxury Retail footprint dimensions were changed (coverage/stock only),
but the actual map cause still needs proof. Health's three moved-fixture
lines may use existing FS11. New ForeignDebt/Kept/Village1900/IssueCap
findings also need attribution and valid owners. No shipped sweep id or
unrelated queued owner will be borrowed. Keep the provisional marker;
only when every line is mended or named ask for a new dry run.

### Isolated Reload controls, 2026-12-03

The three requested box controls finish, each running ReloadCheck alone:

| Scratch treatment | Remote source commit | Native exit | Reading |
|---|---|---:|---|
| LQ2 production rolled back | fda59567dc5e1181e47e977e01f7083ff437381b | 0 | all assertions pass |
| RB2 production rolled back | 200c482f345fd8803aecda93e686eb325c8c80ec | 4 | the same five continuation/identity assertions fail |
| OP2 production rolled back | a20863a34b90861d500d3ffc21134ae51f91898a | 4 | the same five assertions fail |

The LQ2 rollback restores LuxuryRetail, BuildingManager, SectorScreen and
buildings.json from main 621594042. RB2's control makes the common value
helper return gross value, restoring all its callers together. OP2 restores
the three dormant-flag files. No control changes a harness law, comparison
or threshold. These are private scratch branches, not changes to batch/LQ2.
The Luxury Retail change exposes the failing state; this alone does not
identify the defective field or establish whether its owner is LQ2 or a
latent main path. No save check is waived.

An OS-only observer captures ten stable OP2-rollback save bundles outside
the temporary check directory before its ordinary cleanup. The kept box
artifact is `/home/jerus/cbs/artifacts/LQ2-reload-trace/opoff-FPT18B`;
the observer finishes naturally, and no observer remains. It calls no
Game.save, changes no game state and writes no user save. At m1203 every
old mortgage principal is bit-identical. All 279 differing principal
arrays contain new contracts (uninsured 1149 and insured 1197); the full
contract definitions themselves match. Inventory has 39 live entries
versus 38 reloaded: the extra live entry is recipe 161, dwelling F,
OUTBOUND ownership, quantity 6.046690277762632e-22. It arises after
advancing; initial m1202 inventory contains no exact-zero row to prune.

The first phase-localized numerical difference found so far precedes home
origination: the bank's chosen deposit rate at fundToCover differs before
household settlement. Tracing its unsaved or re-derived input continues.
The packed-loan codec is lossless; neither a small float difference nor
passing other save harnesses licenses relaxing identity. Initial whole-save
equality before the first advance has not been established by ReloadCheck.

The requested main-plus-Luxury-only MonetaryCheck is still pending behind
SW3's ensemble. Direct check-box attempts that return 9 are infrastructure
fallback refusals, not harness verdicts; the wrapper retries without a
laptop JVM. Its terminal result will be recorded separately.

For the forthcoming reality decision, official BLS releases report
year-over-year CPI-U at 3.7% in October 2008 and 1.1% in November 2008,
an adjacent-window difference of 2.6 percentage points ([October release](https://www.bls.gov/news.release/archives/cpi_11192008.htm),
[November release](https://www.bls.gov/news.release/archives/cpi_12162008.htm)).
This disproves a universal two-point limit for raw year-over-year CPI.
MonetaryCheck instead compares pooled responses to differently timed
shocks; those readings alone do not settle its law or authorize widening
its bound. No assertion or model formula has changed.

### Other fixture misses and targeted probes, 01:34 checkpoint

The Luxury-only Monetary control reaches the box at attempt 56 and
compiles successfully, then UX14's gate preempts it. This attempt is
incomplete: no annual-phase verdict is inferred from it. The remote-only
wrapper continues waiting and refuses laptop fallback. UX14 has priority.

The delegated source/log review distinguishes four more misses from
established production defects:

- ForeignDebtCheck.main (689–705): history since founding is 81.18, which
  misses the fixture's `> 2 * 50.52` separation. The live twin and loaded
  twin both book 50.52, so their actual reload equality passes.
- IssueCapCheck section 6 (817–889): 402 sales clear above par, but zero
  cause household bids whose face cost exceeds the cap share. The cap,
  settlement, stop-price, price and monotonicity laws pass. Auction's
  householdsAt (351–354) also limits appetite by the positive yield/deposit
  spread; an over-par sale alone does not force the tested binding case.
- Village1900Check.rent (187–193): the independently played schoolless
  city has housing burden .511 against .45, while today's city has .423
  despite 34 students. HousingMarket.asked (145–153) weights the actual
  cells' suitable asks and disposable income; these twins do not hold
  pay, housing stock or population fixed. No production violation is
  established by these comparisons.
- KeptCheck.kp6Hover (9246–9277) gives the Profit page no setup before
  requiring a clickable policyRow. PolicyScreen.paidNothing/payers
  (2215–2256) folds sector payments below .0005, and the bank has no
  zero-payer toggle. KeptBench.hoverTarget (3180) requires a clickable
  HBox. The absent-row reading is established; exact payer amounts were
  not logged, so the folded-zero-payer explanation remains an inference.

No current queued sweep explicitly owns these four harnesses. The
by-harness table's FS13 and FS4/FS5 are historical shipped owners; current
FS3/FS8/FS11/FS12 exclude them, and HT1-H2's transferred Kept premise is
PAPER. The brief forbids inventing new rows for a moved-played-city
fixture miss. Ask the orchestrator to assign current owners, with no
line passed by an unrelated or shipped name. This is a naming block,
not permission to weaken a law.

Three scratch-only diagnostic diffs are prepared and reviewed; none has
run yet. The bank trace reads raw fields immediately after load and at
monthly phases, including exactly before fundToCover. The Money page
trace records actual old/new node identities, lost/added counts, tree
paths, Kept scopes and text. The map trace reads the existing network
raster, its flood parents, covering boxes and cached road journals.
★ Do not paint the map every month for the trace: CityMap.plan writes
wall journals, so that observer could change the failing fixture. The
prepared trace adds no painting, planning or save. All three leave the
assertions, calculations and fixture sequence intact and remain off the
shipping branch. KNC1 validates unused for the Money page's new queued
fix, but no row is written before its actual remade node is identified.

### Orchestrator assigns the moved-fixture successors

Question mail `20261203-013551-599-LQ2-423f` gives the four readings and
asks for current owners. Reply `20261203-013641-595-orchestrator-c2b2`
settles row ownership/order under contract section 6: Village1900's
played housing comparisons belong to FS11, which runs after LQ2. The
other three belong to one **new HT1-H successor after LQ2**, not HT1-H2,
whose main fixtures are green and which is already in flight. This is
the class's successor, expressly permitted rather than a new moved-city
row. Validate unused HT1-H3 with tools/batch-id.sh and put its exact
requested scope in the ship file, with three named reds. Its brief is
HT1-H-notes plus the evidence above. The Queued row uses the publisher's
normal insertion before `### UI`; QUEUE.md is not edited here.

FS11 also names the three already accepted Health fixture lines. These
records alter no test. Money's node and Map's actual street cause still
need their probes and separate queued ids if main faults; Reload still
comes first and cannot pass by name before its cause is found. UX14's
gate currently reserves the box, so no local fallback is used.

### Annual measurement definition and pending diagnostic, 01:43

The source review narrows the relevance of the CPI evidence. MonetaryCheck
heldRun computes each annual row as `(P_Dec / P_Jan)^(12 / 11) - 1` over
49–60, 61–72 and 73–84. Moving the held rate from m25 to m26 changes the
policy history; it does **not** move those measurement windows. The phase
score takes the absolute value after averaging late-minus-on-time annual
rates over 16 towns, then the maximum across rate rows. The .02 limit is
RES3's frozen empirical calibration (twice .961207 percentage points,
rounded), not a universal CPI identity. Keep it intact pending attribution.
The whole-window .75-point bound also remains intact.

[BLS calculation guidance](https://www.bls.gov/cpi/factsheets/calculating-percent-changes.htm)
identifies January-to-December as eleven months, distinct from a twelve-month
change. The current calculation annualizes those eleven intervals; it is
not a year-over-year observation. The [ECB base-effect identity](https://www.ecb.europa.eu/pub/pdf/other/mb200501_focus03.en.pdf)
concerns consecutive rolling annual observations, so it does not by itself
explain this fixed-window pooled causal score. No assertion is restated
on that basis.

Stop only the owned infrastructure waiter PID 30428 and its children,
after checking its captured PID and exact command line. UX14 had already
preempted its remote check; controller session 86484 closes with exit 1,
not a MonetaryCheck verdict. This permits adding a default-off diagnostic
to the isolated main-plus-Luxury scratch harness without editing a running
control's input tree. Its 19 inserted lines print full-precision native
CPI, component bases/prices/weights and fee inputs at 48, 49, 60, 61, 72,
73 and 84. Pure observations leave both loops, fixtures and assertions
unchanged. These will allow proper twelve-interval 60/48, 72/60 and 84/72
readings beside the original eleven-interval annualized readings; none
has run yet, and no result is predicted.

Reload remains first. Its reviewed raw-state diagnostic now waits through
UX14's gate in the remote-only launcher (owned PID 29708, session 36505),
with no laptop JVM. The Money node and existing-raster map probes are
also reviewed and ready. All diagnostic code remains in private scratch
worktrees; the shipping model and harness laws are unchanged.

### Runtime probes resume; process-ownership correction, 02:24

Main 0.9.260/UX14 ships at 56ac9503d; its mail is read. Integrate it at
the next whole merge step, with the diagnostic scratch sources retained
against their recorded main 621594042. The gate releases the box.

The raw Reload probe completes in 78 seconds (compile 15), native **4**,
reproducing exactly the original five identity assertions. Its kept local
logs are `target/LQ2-diagnostics/reload-raw-v2/`; the fresh helper is
tracing its raw initial-load and pre-funding differences. No field-level
cause is claimed yet. The scratch initial-load log now preserves every
mismatch, rather than allowing the general 30-line cap to hide one; all
pre-funding bank differences are also preserved. This is observation
only, off the shipping branch.

Correct the earlier process-stop record: Windows `taskkill /T` on the
captured bootstrap PID did **not** stop the Git Bash timeout/case children.
The original Money control continued waiting and entered the freed box.
Status exposed it; full command path, creation time and native PID identify
the owned timeout 3756 and case 40304. They finish naturally, with native
4, before further termination; no other builder's process is ended.
No owned old control process remains. For any later cancellation inspect
the POSIX parent tree using the Bash PID captured at launch; a Windows
bootstrap's exit alone is insufficient proof that its descendants stopped.

That Money run reports the annual timing assertion plus the existing rent
red. Its original pre-loop source manifest predates the default-off
endpoint logging edit, made while I believed the waiter had stopped.
The model scope remains Luxury only and the diagnostic flag was absent,
but retain this as a provisional reading, not the definitive new control
receipt. The already planned endpoint-enabled run will supply an exact
fresh manifest, actual timing verdict and attribution inputs together.

MoneyPagesCheck's reviewed identity diagnostic is now on the box, owned
launcher PID 1764/session 53150, with laptop fallback disabled. All other
owned models have ended. No model or assertion has changed; the shipping
branch remains provisional.

### Concrete Reload input candidate and main reproducer preparation

The raw trace's first retained bank-stock mismatch is `cityWeighted`:
live **4336.33070051441**, reloaded **4336.333943517031**. Other raw
bank stock primitives match at load. The mismatch survives before the
automatic builder. Game's final load refresh (24171, calculation at
5353–5359) re-derives it; Bank.restoreHeldBooks (562) restores cityBook
but not cityWeighted. Game's lendingGrowthLimit read (15737, Bank 5524)
feeds household credit ceilings before settlement. A producer candidate
is Bank.addToCityBook (3178), which scales the old weighted book
proportionally; native household paper purchases can occur after the
month's last full refresh. This is a concrete unsaved/re-derived input,
but its causal role in the five failures is not yet established.

Prepare a scratch-only one-field intervention: after each successful
checkpoint load copy only raw cityWeighted from the live twin, leaving
all assertions and other state intact. It is default off, enabled by
`cbs.reload.restoreCityWeighted`, and logs the old/new values. Root
reviews this 17-line delta. This is a causal probe, not a production
repair or a proposed save-check exemption.

Also prepare a native reproducer on untouched main 56ac9503d in private
worktree `cl-LQ2-cityweight-main`: BankCheck's own new section, two city
papers of different maturities and holder mixes, a genuine household
spread sale, then weighted-book parity across save/load. No private
weight tamper is permitted in that fixture. The main fixture must cause
its preconditions and fail its law before any main-path mend is mailed
or implemented.

UX24's dry run preempts the 300-second Money page probe; it supplies no
terminal verdict. Stop its **captured POSIX process group 189412** only
after checking the root's exact script and group membership; this ends
the complete owned Git Bash group (unlike the earlier Windows bootstrap
stop). The controller closes as a signal stop, not a harness result.
Queue the shorter Reload intervention first (owned native PID 20920,
session 41529), remote only. Ask for a short no-heavy window after UX24
to finish these targeted probes. No gate, reservation or another
builder's process is stopped or displaced by LQ2.

### Main 0.9.260 integrated; explicit diagnostic window pending

Integrate UX14 56ac9503d after its read-only merge audit. Its production
changes are the bottom console, UI/frame/finance/build helpers, input
recorder disposal, GamePrefs and the published version. No Game, monthly
engine, fund, household, building model, Luxury Retail, bank or city-save
class changes; no production overlap with LQ2. Save/load floor stays 68.
Console preferences use their separate settings file and retain the
detached replay-write guard. Console actions reuse existing commands;
rolloverCard exposes the existing Game.rolloverPlan preview. The incoming
Frame check tests saved-model JSON equality across console-wing choices.
★ Retain the accepted 80: this merge adds no economic monthly change.

Resolve three generated-index files, five conflict blocks. Assertion
counts combine as 36,142 + 36,129 - 36,108 = **36,163**. MoneyAudit's
reader list takes the sorted union, retaining both LuxuryRetailCheck and
ConsoleBench. The code-map table retains LQ2's BuildingManager/Luxury
check sizes and UX14's new readers. Its totals are **750 files, 807,742
lines, 36,707 methods, 8,092 constants**, version 0.9.260, format 68;
independently summing all 750 merged table rows confirms the line/method
totals. Two empty-label trailing spaces in the incoming generated
harness index remain the generator's existing output. No JVM/maps/fast
run is claimed during high laptop memory and UX24's box reservation;
the final preflight is still owed before mends.

Reply `20261203-023733-571-orchestrator-9d53` grants a **15-minute
no-heavy window after UX24**, before SW3's dry run. It requires an
explicit **LQ2 window go**, then window done mail, or expires after 15
minutes. LE1 is in flight on Bank's exposures/connected groups; mail the
orchestrator before any Bank mend so ownership can be settled with LE1.
No Bank production change is made here.

Stop the waiting carrier by its verified POSIX group 195610 so it cannot
start ahead of that explicit go. No LQ2 job or helper remains running.
The main-only BankCheck fixture is prepared and reviewed (+87 lines),
unconditional in that scratch harness, with different-maturity native
auctions, genuine settlement and household sale, exact weighted-book
save parity and unweighted stock controls. Runtime premises/red remain
unproved. All diagnostic edits stay in private worktrees.

The prepared window launcher is `target/lq2-window-launch.ps1 -Go`, used
only after the explicit mail. It captures native and POSIX identities,
runs carrier Reload, main BankCheck, Luxury-only Monetary endpoints,
Money page identity and Map trace **one at a time**, archives each source
manifest/verdict separately, and stops only its owned POSIX group at
15 minutes. A sequence exit 0 means calls completed, not green laws.
After completion mail window done and the actual individual readings;
the provisional marker and every blocking law stay until resolved.

### LE1 takes the main held-weight repair

Mail `20261203-024817-500-orchestrator-4146` confirms LE1's independent
reading: live addToCityBook proportionally reweights cityWeighted, load
refreshBank re-derives it paper by paper using maturityWeight, and
restoreHeldBooks omits the weighted field. bondWeighted may share the
shape. The orchestrator assigns the repair **inside LE1**, whose Bank
ownership is already in flight; HeldBooks will carry the weighted fields.
LQ2 makes no competing Bank production edit.

The window's one-field intervention is still required to establish that
this explains **all five** Reload reds. If all disappear, the orchestrator
permits merging LE1 after it ships, or naming these main-path reds with
LE1 if LQ2 ships first. If any remain, trace the second cause. This is
conditional authority; no Reload known-red row is added before the
intervention actually supplies that proof. The native main fixture also
remains in the prepared probe sequence.

All owned jobs and helpers are stopped/finished. The branch is pushed,
scratch probes are ready, and the next action waits for explicit
**LQ2 window go**. No runtime or green verdict is inferred from the wait.

### LE1's isolated held-weight repair imported, 2026-12-03 03:54

LE1 mail `20261203-033229-396-LE1-c0f0`, at the orchestrator's word,
offers isolated commit 9ac10823f for cherry-pick or waiting for LE1's
ship. Import that repair as **6d9d873**, retaining its author and original
commit reference. The delegated review finds no dependency on LE1's
exposure or connected-group changes, no missing LQ2 symbol and no
constructor collision. No other LE1 production change is imported.

Bank.HeldBooks gains nullable Double cityWeighted; existing constructor
forms remain compatible. The save supplies the live weight and the final
held-book restore overlays the load's reconstruction. A missing old key
stays null and retains the pre-fix reconstruction; a legitimate saved
zero remains distinguishable from absence. No additional Game/DataSave
transport change or format/floor bump is needed. Cash, principal,
deposits and equity are not moved by this repair. Continuous simulation
arithmetic is unchanged; resumed capital decisions should now read the
same held snapshot as the live city. This is static scope analysis,
not an executed trace verdict.

The imported SaveFileCheck section causes desk purchases onto three
maturities, asserts a material live/re-derived discrepancy, exact new
save parity and a missing-key legacy fallback. LE1 reports it red on
main at seed 22/m49: live 214.247130, loaded 214.109945. Its premises
and green result on LQ2 remain unverified. Its legacy continuation
assertion tests an above-target fixture; it compares the saved live
ratio with the target after the following step, without separately
checking both opening growth limits. Do not present that as proof of
legacy convergence at a binding capital threshold. No existing save or
conservation assertion is removed or relaxed.

The original carrier/control worktrees are deliberately unchanged, so
they still test whether cityWeighted explains all five original Reload
failures. The prepared 15-minute runner retains the five ordered probes,
then attempts native ReloadCheck and SaveFileCheck on the repaired
shipping tree only if its remaining budget is sufficient. Deferred
checks are explicitly reported; the window cannot be extended by LQ2.

An attempted local `--fast` preflight uses the existing below-80% JVM
guards. Maven never starts: each sampled committed-memory reading stays
above the guard, and no new JVM PID is logged. Stop only the verified
owned POSIX group 226541; launcher session 6257 closes as an intentional
resource stop, not a compiler verdict. Full fast validation is still
owed. The gate box is running the nightly; explicit LQ2 window go has
not arrived. No owned job or helper remains running.

### Authorized 04:42 window: whole Reload cause proved and repaired

Urgent go `20261203-044204-311-orchestrator-db20` grants 15 minutes from
04:42:04, asks for the cityWeighted-only intervention and bondWeighted
comparison, requires a reservation and main 0.9.261. Reserve LQ2 and
merge UI-only UX24 at **87606b218**. The private carrier client routes
its otherwise different scratch label into that reservation; this
one-line scheduling change is not on the shipping branch or in the model.

The old-source carrier runs with **only cityWeighted copied live to
loaded after each checkpoint load**, and every original assertion
unchanged. It passes unqualified, native/controller **0**, returning at
04:47:21. Thus it removes **all five original failures**, including
encoded home loan principal arrays, inventory length and fund history.
There is no second cause needed to explain these five observations.

| Checkpoint | Live city weight | Re-derived loaded weight before intervention |
|---|---:|---:|
| 1202 | 4336.33070051441 | 4336.333943517031 |
| 1209 | 4709.45154236836 | 4709.452561843844 |

bondWeighted is read before intervention and never modified. Both sides
are **bit-identical at all seven checkpoints**:

| Month | Common value | Common raw bits |
|---|---:|---|
| 35 | 16.42479831984353 | 40306cbf952b1fab |
| 125 | 53.967700452389145 | 404afbdd9bc1aafb |
| 362 | 45.01300608604754 | 404681aa2ef51c90 |
| 1202, 1209 | 0.0 | 0 |
| 1228 | 200.01593689184554 | 406900828e15a8d9 |
| 124 | 244.64999289553376 | 406e94ccbde69e65 |

On clean actual shipping source **87606b218**, with no intervention:
**ReloadCheck passes native/controller 0**, all original five removed,
finishing 04:51:19. **SaveFileCheck passes native/controller 0**, finishing
04:54:08. The imported LE1 fixture causes three maturities [39, 91, 323]
at m49 and desk buys 6.61 from households/.01 from firms. Its live city
weight is 214.349204 versus reconstructed 214.213686; new saves retain
city/total weight, ratio and growth exactly. Deleting the new key gives
the old reconstruction and exact following-month bank/weight parity
in this above-target case. Its "rest of held books" predicate checks
city face, not every held book; do not overstate that assertion. The
native FRW1 money audits close at +1/+2. No save or conservation test is
weakened, and no Reload known-red row is used.

The guarded **fast preflight passes 0**: compile 91 seconds, maps
regenerated, Stale zero firm/225 soft. Generated docs are clean after
the merge commit. LE1's offered tip fe150b9ce contains 9ac10823f; its
later HomeMarketCheck/maps work is not needed for the isolated repair.

Logs are kept in target/LQ2-diagnostics/go-0442-carrier,
go-0442-native-reload and go-0442-native-save; fast is
target/LQ2-LE1-fast.txt. Window done mail is
`20261203-045818-394-LQ2-053d`. **Release/mail were late at 04:58:18**
against the grant's 04:57:04 deadline; every model and helper had finished
earlier (last model 04:54:08). The reservation is released, and no owned
run continues. Other diagnostic probes were not run in this window.

### Orchestrator disposition and remaining Monetary finding

Mail `20261203-045843-435-orchestrator-d0b5` accepts the whole Reload
cause and green repair. Whichever of LQ2/LE1 ships second merges the
other; both carry the same repair. It directs the remaining Monetary
trace on the **laptop**, and explicitly passes MoneyPages/Map by their
queued fixes. Validate unused **KNC1** and **MSNC1**, add their briefs,
Queued and named-red rows. Their exact node/plot remains unlocalized;
the briefs say so and retain the required investigation. This updated
instruction defers those probes, rather than claiming they ran. The
four moved-fixture NEWs remain under HT1-H3 and FS11 as already assigned.
The next request is **LQ2 re-dry?** with the completed commit; current
box order is HO4, SW3, MTI1, OBK1, then LQ2 or sooner if idle.

The fresh main-plus-Luxury-only laptop control completes native **4**,
with the same annual timing NEW and known rent-sign line. Its 896 native
endpoint readings reproduce the box's result exactly. No basket, link,
base or weight changes appear; CPI reconstruction error is at most
4.44e-16. For each rate the late-minus-on-time pooled annual readings are:

| Held rate | Original eleven-interval annualized years 1 / 2 / 3 (pp) | Proper December-to-December years 1 / 2 / 3 (pp) |
|---|---|---|
| 3% | 0 / 0 / 0 | 0 / 0 / 0 |
| 10% | -.008537 / +.281995 / -.009681 | -.039633 / +.279081 / +.013601 |
| 20% | -.084530 / -.296709 / **+2.435228** | -.081058 / -.209855 / **+2.396173** |
| 40% | -.029062 / +.041612 / -.419330 | -.037605 / +.043214 / -.253643 |

The original whole-window phase is **.666066pp**, within unchanged .75pp.
Correcting the year definition alone does not fix the unchanged 2pp
annual bound. Original maximum decomposes as groceries **+3.178097pp**,
rent **-.748968pp**, services **+.006100pp**. Seeds 19, 29, 25, 17 and 24
contribute +2.444976pp to the 16-town mean; the remaining eleven net
-.009748pp. These timing results isolate LQ2; they do not supply missing
single-arm attribution for the earlier luxury-spending/wealth readings.

Native endpoint data identify grocery price dynamics, not an index relink
or a January-only artifact. Retained late-run physical supply/floor/
credit readings were not printed, so their trigger is still unmeasured.
A separate scratch native paired probe is being prepared for seed 17 at
20%, with both original held-from dates and the native heldRun setup.
It will read GrocerySale's retained flows, without reconstructing them
from closing stocks or changing a fixture to get green. Neither timing
bound nor any shipping model code is changed on this evidence alone.
Logs/parser are target/LQ2-laptop-monetary/, including phase-analysis.json.

### Native grocery trigger and retirement decision, 2026-12-03

The scratch seed-17, 20% pair keeps the native heldRun fixture, founding,
policy dates and every model operation. Both diagnostic runs reproduce
all fourteen CPI endpoints **bit for bit** against the full sample. The
intentional diagnostic-only exit 42 is not a full harness verdict. Logs
are target/LQ2-laptop-grocery/ and
target/LQ2-laptop-grocery-retirement/. No shipping model is changed.

At late-run m72 the retained completed sale records demand **665.334874**,
supply **616.739756**, exactly equal to building handover. The shelf is
not inventory-bound; closing inventory is 1540 baskets. The clearing
price .014970269 exceeds the closing floor .008256434. The posted next
price .008833700 becomes m73's charged price exactly. The on-time m72
sale can hand over 769.658881 against demand 681.350571. Late groceries
then cost .01223264 at m84 against .00850602 on time.

The extended probe observes the retirement chooser **before mutation**.
Late m72 selects one ordinary store retirement after six loss months,
not a distress sale. Capacity **885.765638** and one-store units
**177.153128** both use current operating rate **.369069016**. The
remaining **708.612510** exceeds the demand-derived keep requirement
**698.601618**. Thus neither a nominal-capacity/current-unit mismatch
nor stale retained handover explains this decision. The actual callback
confirms distress=false and running income -.475855654.

Later in the same month's native sequence, staffing fill falls from 1
to .945762712 and road service from .380549683 to .350194553. Together
with the other measured factors these reduce operating rate to
**.321218623**; coverage 1920 then hands over only **616.739756**. Power,
water and freight are all 1, and health barely moves. The on-time path's
road/staff deterioration happened at m71, so it has no corresponding
spare-capacity retirement at m72. The construction/infrastructure/staff
refresh lies after private retirement and before the sale. The completed
building responsible for the network/staff change is not identified by
these observations; do not call that change exogenous or unforeseeable.

★ Do not patch a consistent retirement calculation to suppress an
observed physical supply effect. First measure the annual paired
estimate on the **same native CPI quantities with grocery floors** for
all sixteen paths, four rates and both dates. Keep the original 2.435228pp
reading, all seeds, .75pp whole-window and 2pp annual constants. A floor
decomposition alone cannot excuse the observed excess: any restated
annual law must also assert the actual shortage, clearing pressure and
posted-to-paid price chain carrying its adverse grocery contribution.
The full-sample floor measurement remains to be made at this checkpoint.

Reality check: [Comin, Johnson and Jones, FEDS 2023-075](https://www.federalreserve.gov/econres/feds/supply-chain-constraints-and-inflation.htm)
find that binding capacity constraints raise price pressure and that
prices together with quantities distinguish demand growth from capacity
loss. [Datta et al., FEDS Notes, 2022-06-24](https://www.federalreserve.gov/econres/notes/feds-notes/bottlenecks-shortages-and-soaring-prices-in-the-us-economy-20220624.html)
describe price responses near capacity and slower supply adjustment.
These support the measured physical mechanism, **not a numerical waiver
of this harness's empirical two-point bound**. The proposed decomposition
must still be measured and proved; no check has yet been restated.

### Complete native floor and verified-premium measurement

The completed laptop control is kept at
target/LQ2-laptop-monetary-floor/ (parser analyze_floor.py and
floor-analysis.json/.txt). It is **main 621594042 plus the four Luxury
production files**, without RB2/OP2, as the earlier endpoint control was;
do not relabel it as the newer merged main. Native/controller 4 retains
the original annual NEW and the existing RTS1 rent-sign red. Compilation
takes 78 seconds; the controller finishes at 10:16:42 UTC on December 3.

All **896/896** CPI endpoints and their original price/base/weight/fee/
link fields match the earlier control exactly, including the CPI's raw
bits. All **7680/7680** monthly sale observations are present; there are
zero duplicate, missing, endpoint-identity or posted-to-paid chain errors.
Native CPI reconstruction differs by at most 4.44e-16.

For the original January-to-December eleven intervals, annualized by
12/11, the pooled late-minus-on-time figures are:

| Held rate | Observed years 1 / 2 / 3 (pp) | All grocery floors (pp) | Only verified positive premia removed (pp) |
|---|---|---|---|
| 3% | 0 / 0 / 0 | 0 / 0 / 0 | 0 / 0 / 0 |
| 10% | -.008537 / +.281995 / -.009681 | -.011203 / +.283191 / -.010633 | -.008537 / +.281995 / -.009681 |
| 20% | -.084530 / -.296709 / **+2.435228** | -.087684 / -.086175 / **-.710832** | -.084530 / -.088633 / **-.635777** |
| 40% | -.029062 / +.041612 / -.419330 | -.028961 / +.041804 / -.097751 | -.029062 / +.038185 / -.101027 |

Both adjusted maxima occur in the 20%, third-year cell: .710832pp at
all floors and .635777pp with only verified premia removed. Its observed
excess is carried by **+3.071005pp** of verified endpoint premium
accounting. The remaining **+.075055pp** versus all-floor pricing is
retained, not called a physical shortage. For proper twelve-interval
December-to-December years the corresponding maxima are 2.396173pp
observed, .734726pp all-floor and .714926pp verified-only; that independent
reading still does not make the original observed two-point claim true.
The original raw whole-window maximum remains **.666066pp < .75pp**.

Verification substitutes a floor at only **82 of 896 endpoints**. It
leaves all **765 at/below-floor endpoints** and all **49 positive premia
without qualifying evidence** at their native prices. Each removed
positive premium has a positive acquired quantity and a CPI price equal
to the retained charged price, a preceding actual handover-bound shortage
with clearing pressure and an above-floor posting, and an unbroken chain
of that month's posting becoming subsequent months' charged prices.
The floor is the **closing reprice input**, not a separately observed
sale-time floor. These are price-accounting substitutions, not replayed
cities or a claim that the entire residual has a measured causal elasticity.

Each arm retains its own native fixed quantities, including fee lines.
Paired arms are **not generally one common basket**: 112 of 448
metric/seed/rate/year comparisons match, while 336 differ already in the
original exact control. No common-basket assumption or replacement is
introduced to fix this timing reading.

★ Restate the annual finding as the original **2pp bound on both the
all-floor and the conservatively verified-premium-only estimate**. Keep
the original observed miss and assert that verified physical scarcity
accounting carries any excess. Retain every seed, date, native basket,
model operation and the raw .75pp whole-window law. Unsupported premia
and negative-price catch-up stay in the second estimate. This preserves
a quantitative test of the remaining transmission response and adds the
positive physical/paid-price evidence required by the capacity mechanism
in the cited Federal Reserve research. It does not grant a general
headline exception merely because some shortage occurred.

Incoming **main 0.9.262/HO4, 49d6b1684**, is merged at **25d7b00c2**.
HO4 changes credit rules and their save wiring; its defaults retain the
previous constants and arithmetic. It changes no Retail, CPI, investment
or Monetary method. The SaveFileCheck conflict joins the complete LE1
and HO4 sections, with both calls and separate closing braces; neither
section loses an assertion. Generated indexes temporarily use incoming
main and will be refreshed by the next check. The new owning Monetary
section still requires a fresh native post-merge run and a red mutation
before it counts as proved. No shipping model or timing constant changes.

### Fresh post-HO4 native Monetary proof

On **2b3680473/main 0.9.262**, the full named laptop MonetaryCheck
finishes at **10:44:01 UTC**, December 3. Compilation takes 79 seconds;
the wrapper exits **3, known-red-only**, and new-reds.txt is empty. The
harness's own exit is 1 for the unchanged RTS1 line, "that higher-rate
supply shortage raises the same class's actual paid rent per door later";
used-reds.txt identifies RTS1, dated 2026-12-01. That assertion is retained.

**All nine new annual-section assertions pass.** The complete fixed
sample, original dates and history, own native CPI reconstruction,
fixed links/quantities/fees, retained endpoint paid prices/floors and
monthly posted-to-paid chain all pass. So do the positive physical
fixture, both unchanged 2pp bounds and directional excess carriage.
The original raw whole-window reading remains **.666066pp < .75pp**;
the original annual maximum remains **2.435228047192pp**. Adjusted
maxima are **.710832414pp** all-floor and **.635777117pp** verified-only.

The strict carry condition also requires **every intervening posting to
remain above that month's own reprice floor**. A premium that expires
cannot qualify a later one. Its offline receipt,
target/LQ2-laptop-monetary-floor/strict-premium-check.json, changes none
of the earlier 82 qualifying endpoints. The shipping section uses six
January/December endpoints per arm, omitting diagnostic m48: **82 removed,
43 unsupported positive and 643 at/below-floor prices retained**, out of
768. There are **126 exact witnessed paid transitions**. Each arm keeps
its own quantities; 48 of 192 pairs also match across arms and the other
144 inherited native baskets remain different. This is not an imposed
common basket or a claim of cross-arm CPI bit identity.

Logs are kept in target/LQ2-annual-native/. Maps regenerate, with **zero
firm/225 soft** Stale findings. This call tests the full new owning
section against the actual merged source. The private negative-evidence
control follows: it corrupts only GrocerySale.read's handover observation
to NaN, keeping every production operation and native inflation formula.
That is an **observation mutation**, explicitly not a production economic
mechanic mutation. It must demonstrate that missing physical evidence
cannot waive the observed excess. Its result is still pending here.

The publisher-placement preview uses the current ship rows and the
publisher's first Queued-table end: **HT1-H3, KNC1 and MSNC1 land on
lines 131-133, before `### UI` on line 135** of the scratch preview.
QUEUE.md is not edited. The known-reds validator exits 0. Preview and
validator receipts are target/LQ2-queue-preview.md and
target/LQ2-known-reds-current.txt.

### Annual section red by an observation mutation

The private negative-evidence control finishes at **11:00:50 UTC**,
December 3, wrapper exit **4**, after a 97-second compile. Its base is
exactly **2b3680473**, in privatecheck/LQ2-annual-proof. Its sole source
diff replaces the retained handover observation in GrocerySale.read with
NaN; no production operation, native CPI/years expression or other
observation changes. This deliberately tests the **evidence prerequisite**,
not a production economic mechanic. The shipping tree contains no mutation.

Exactly three new annual assertions turn red: the positive physical
fixture, the 2pp bound with only verified premia removed, and directional
excess carriage. The other six annual assertions remain green, including
coverage, reconstruction, fixed own quantities, retained endpoint prices/
floors, consecutive paid chains and the all-floor bound. Thus a shortage
claim without the retained handover proof cannot make the excess pass.

All twelve observed and all-floor cells agree with the native report at
its printed precision. The raw annual maximum remains **2.435228047192pp**,
whole-window **.666066pp**, and all-floor maximum **.710832414pp**. With
no qualifying evidence, verified-only now equals observed: **2.435228047pp
> 2pp**, rather than .635777117pp. Removed premia fall **82 to 0**;
unsupported positive premia rise **43 to 125**; all **643 at/below-floor**
prices stay untouched. Witness transitions fall **126 to 0** while the
ordinary monthly paid-price chain still passes.

Two existing originalHeadlineLaw physical predicates also fail as
expected when that same observation is unavailable. The existing RTS1
rent line remains separately known: six failing assertions total, five
intentional evidence failures and that known rent assertion. The wrapper's
seven NEW lines include its exit/summary rows, not seven annual failures.
**All 356 comparable native economic-report lines are identical** between
the two runs; there is no unexpected economic or matrix difference.
Receipts are target/LQ2-annual-mutation/. The control proves the new
owning section red without inventing a different city or moving a bound.

### Fresh merged save proof

The post-HO4 **SaveFileCheck passes 0**, finishing **11:07:50 UTC**,
December 3, on source 567daa3e8/model 2b3680473/main 0.9.262. This
explicitly verifies the joined LE1 and HO4 sections after resolving their
source conflict. Compile takes 13 seconds; the suite has one passed and
zero failed harnesses, with every native assertion green.

LE1 again causes m49's three maturities [39, 91, 323] and desk purchases
6.61 from households/.01 from firms. Live proportional city weight is
214.349204 against re-derived 214.213686; weighted book 636.878504,
capital ratio 1.26675251 against target .1050. Current save/load retains
city weight, weighted book, ratio and allowed growth exactly. Removing
cityWeighted gives the old reconstruction and passes its named following-
month bank/funding/weight comparisons. Its missing-key "rest held books"
predicate checks city face only, and LE1 still has no independent
MoneyAudit assertion; those limits remain unchanged.

HO4's four rule cases pass: moved rules round-trip, including household
reads; partial one-dial-short defaults; absent-key full defaults; and a
new city founded over moved rules returning to defaults. The genuine
shipped format-67 pair is refused with both files and the running city
intact. Compatible format-68 saves and loads pass. Native post-load
outgoings and FRW1's two audits at +1/+2 pass under their unchanged laws,
as do housing/market next-month books (logged residual -9.373479770147242e-11)
and audit-pool/person equality. These broad native assertions are distinct
from LE1's narrower predicates. Logs: target/LQ2-save-postHO4/.

### Final merged reload, preflight and re-dry request

Fresh **ReloadCheck passes 0** on source 567daa3e8/model 2b3680473,
finishing **11:15:20 UTC**, December 3: compile 9 seconds, harness 286
seconds. All **134** OK-labelled assertions pass, with no original five
failures and no new failure. Danzik checkpoints 35/125/362/1202, caused
1209, all-homes-closed 1228 and Rotterdam 124 all continue correctly.
All 15 history and 15 full-save comparisons pass. Autosave 1227 also
continues with 830026 history numbers in 350 series and 156689 save
numbers matching. The retained revaluation, construction/market draws,
investment/share/timing state, hot-money peaks and other native retained-
state sections pass. This receipt contains no standalone MoneyAudit/pool
assertion or direct bondWeighted output; the earlier seven-checkpoint
raw bond proof remains a separate receipt. Logs: target/LQ2-reload-postHO4/.
This repeat verifies the repaired continuation on the actual HO4 merge.

Final **--fast passes 0** at **11:20:50 UTC**: compile 81 seconds,
regenerated maps, zero firm/225 soft Stale findings. Maps finishes at
07:19:47 local and Stale at 07:20:45. The final owned Java receipt passed
the conservative 80% guard at 79.922224%; no threshold change or process
termination was needed. Only the notes and ship file remain changed.
Logs: target/LQ2-final-fast/. All owned runs have ended naturally.

The selector on main **49d6b1684/0.9.262** is **ALL, 294 harnesses**,
Bank's 58 readers exceeding 50. Its review line names money changes in
Bank.java and TreasuryFund.java. The LE1 held-weight addition also changes
saved state semantically, even though the selector's filename heuristic
does not label it as a save class. There is no threading change. The
core review SHIP and the orchestrator's acceptance of the isolated LE1
carry are recorded above. The new annual section changes the harness
only; it introduces no continuous model-flow change or new ensemble run.

The provisional marker remains. The next required action is the
orchestrator's **LQ2 re-dry** go, then the fresh ALL on its reserved box;
the failed earlier run cannot be reused. No --pick/ALL run is launched
locally. The bundle consumes **LQ2, RB2 and OP2**, so the publisher must
retire all three existing queue rows; the three new follow-up rows still
land before UI. QUEUE.md and the publisher's version/changelog/gate
records remain untouched by this branch. The eventual fresh gate-run
comment belongs on the ship file's first line, and the provisional marker
is dropped only after that run, in its own final commit.

### REV-LQ2-2 SHIP: requested comment clarifications

Orchestrator receipt `20261203-073346-337-orchestrator-6154`, reviewing
the annual law at 2b3680473; comments and notes only:

- This section no longer caps the raw annual reading; its only remaining raw backstop is the unchanged whole-window .75pp timing bound above.
- The chain requires above-floor postings, not continuing shortages, so an old shortage's slowly decaying premium still counts as price persistence (126 transitions over 82 premia in these short chains).
- This global fixture can go red without a regression when a later model loses the shortages, and that batch must restate the check back to the raw annual law.

### Main 0.9.263 merged while the box go is pending

Orchestrator receipt `20261203-074249-015-orchestrator-07bc` names
MTI1/TPF1/CCB1 at cd4952360 plus records d9a529ccd and states that the
model does not move. Main d9a529ccd is merged at **5056179fb** before
any further check or run. Source files merge without conflict; the four
generated-index conflicts use incoming main, retaining the new main
entries until the next regeneration. The LQ2 algorithm and the three
reviewed comments are unchanged.

Committed memory reads **86.02017555%**, above the standing 85% ceiling,
so no JVM or helper is started. The existing native proofs remain
explicitly on main 0.9.262; they are not relabelled as a fresh 0.9.263
run. The next permitted preflight must regenerate the indexes, followed
by the already-required fresh ALL on the reserved box. The orchestrator
has not yet sent **LQ2 re-dry go**; no box run is started.

### Main 0.9.263 guarded preflight complete

The queued local **--fast passes 0** on ca962dea0/main 0.9.263,
finishing **12:02:05 UTC (08:02:05 local)**, December 3. Its JVM guard
waits for memory headroom; recorded starts are below 80%, including
78.748499% for Maven. No JVM starts at the earlier 86.02% reading.
Maps regenerate and Stale reports **zero firm/225 soft** findings.
The five generated files replace the temporary merge resolutions and
include the reviewed annual section's comment offsets. No model or
harness statement changes. Logs: target/LQ2-main263-fast/.

The box go remains pending; no box run is started and all owned JVM
runs have ended. The fresh ALL is still required on the reserved box.

### Authorized fresh ALL re-dry on main 0.9.265

The orchestrator's go is receipt
`20261203-102942-579-orchestrator-8f31`, which also confirms the carried
LE1 repair 6d9d873 stands. Main 0.9.265/UX18+OBK1 is merged before
the run; source files, including Household and HouseholdBalance, merge
without conflict. Generated-index conflicts use incoming main for the
fresh gate regeneration. No source changes follow the dry run.

The exact launcher pair is **source
9cdb061d5faa71a4ac7ef5ce2f51110e9043b1f2 / main
91c727ba081da89f76f4dd752fa626d03d6b0b69**. The retained box directory
is **/home/jerus/cbs/runs/cbs-gate-LQ2-MhVm9ycv**, with client log
target/LQ2-redry.txt. The launcher explicitly uses the box's earth-2.bin
and world-1.bin. The box is reserved for LQ2 before launch and its
reservation is released after completion; the release receipt confirms
it is gone. All owned run processes end naturally.

**Gate exit 0; suite exit 3, known reds only.** Compilation passes in
11 seconds. The publisher records the check suite finishing in 3061
seconds, then reports gate exit 0 at **15:23:08 UTC**; the client and
release finish at **15:23:15 UTC**, December 3. The fresh run, rather
than the failed earlier 7a37HKao run, is the one offered for reuse.

The incoming-source audit confirms OP2 flag removal survives, with no
incoming diff to Bank/save carry or the annual-law/floor/witness files.
OBK1 changes household bond storage to id-sorted arrays, preserving
sum order and recount call sites. Its and UX18's reported byte-equality
controls cover eight CSV files from a default founding, not eighty paths;
that scope is retained. The present ALL is the fresh combined check.

### Final reusable receipt and readiness

The completed launcher is **cbs-gate-v1**, with checks.complete,
checks.sha256, exact source/main receipts and exit 0. Its head.before
and head.after match; the dry-run tree is restored. The actual local
copy is **C:/Users/Jerus/AppData/Local/Temp/cbs-gate-LQ2-MhVm9ycv**;
the client's /tmp path maps there. Only the **box path** is placed in
the ship file's first-line gate-run comment for normal reuse/revalidation.
No command is run inside the kept directory and no kept file is modified.

The selector reports **ALL 295**; the runner actually executes **293**:
**275 pass, 18 known failures**, in 3039 seconds (3061 seconds for the
whole check phase). **new-reds.txt and unnamed.txt are both zero bytes**.
Compilation takes 11 seconds, Maps regenerates, and Stale reports
**zero firm/227 soft** findings. This is a fresh combined result, not
the earlier main-0.9.262 local proof relabelled.

ReloadCheck, SaveFileCheck, FundCheck, LuxuryRetailCheck and PolicyOpenCheck
pass; the latter reports zero failures. MonetaryCheck has only the known
RTS1 actual-paid-rent line. Its annual proof remains green, retaining
the observed 2.435228047pp reading, .710832414pp all-floor and .635777117pp
verified maxima, 82 removed/43 unsupported/643 at-or-below-floor endpoint
prices and 126 witnessed paid transitions. LongPlaytest and BondFacesCheck
also pass. No M1/F1 owner row is used as a waiver; the accepted ensemble's
hard stops remain unchanged.

After this green dry, **only LQ2-notes.md and LQ2-ship.md change**. The
run/proof record is committed first with the provisional marker retained;
the marker is then removed in its own last commit, pushed and verified
absent on origin. The orchestrator has authorized immediate gating with
this retained run. All owned jobs and helpers have ended, and the box
reservation release is confirmed.

## For the manual

Luxury Retail's displayed ceiling is 2.5 times landed cost. The planner's
settled price is about 1.89 times; the Boutique serves 13 pieces a month and
the Department Store 149, with three months' stock each. The fund's preview
and withdrawal exclude last month's carried withdrawal from this month's
base. Student loans remain available from founding.
