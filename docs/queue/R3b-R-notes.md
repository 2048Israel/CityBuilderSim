# R3b-R: the labs' stake reserved from the Exchange's buyback

## Requirement and reality

The requirement is QUEUE.md's R3b-R row and FB10-notes.md's RT2-P section
20 and R3b-R brief. The original Exchange subtracts only six months of
operating costs and debt service from spare money and the buyback's cash.
The labs' committed stake therefore remains available to a qualified buyer.

Real firms fund committed investment before discretionary payouts.
[Texas Instruments' investor overview](https://investor.ti.com/node/29556)
says that after investment in its business, remaining cash is returned by
dividends and share repurchases; its
[capital management policy](https://investor.ti.com/resources/capital-management)
expressly includes R&D projects and manufacturing capacity in capital
allocation. Accessed 2026-12-10. The model's reserve implements that ordering
for the lab investment already committed by its owners.

## What changed and calls taken

- ★ `Exchange.Companies.reserved(company)` defaults to zero for companies
  with no committed investment. Game computes Business Services' reserve
  once, over every field's on-site and standing labs, using Research's own
  `labStake` for the next month at current wages. No target means no stake.
  `Game.getCompanyReserved` exposes precisely that computation to the check.
- ★ Spare money is floored at zero after subtracting both the operating
  cushion and reserve. The buyback likewise asks for cash only above both.
  The operating cushion itself retains its existing meaning.
- No saved field or load interpretation changes; no format bump is needed.
- ★ Keep the original village's active-lab, no-buyback and no-qualification
  laws. Beside it, an Exchange-boundary Business Services raises capital
  through `Equity.offer` and retains a full year's profits through
  `recordMonth`. Its all-cash, debt-free balance and that record cause GOOD
  and equity headroom; no regime, target or equity field is assigned. Each
  village month tests reserve-only cash and additional free cash, using the
  same real Game reserve. The first must buy nothing; the second must
  actually retire shares, with both leaving the reserve and operating
  cushion. `spareOf` is checked in both cases as well.

## Checks and evidence

Initial `./batch-check.sh --fast`: exit 0, compile OK, maps regenerated,
Stale 0 firm findings (258 soft). Initial main is `98a7b0ab5`.

Model/harness `./batch-check.sh --fast`: exit 0, compile OK (98 seconds),
maps regenerated, Stale 0 firm findings (258 soft). Generated month-order
Markdown retains the generator's existing two-space hard line breaks;
source whitespace and LF checks pass.

The source diagnosis helper (`R3b-R-probe2`, report on cbs-bus at 00:30)
confirmed both cushion-only paths and recommended the separate qualified
boundary fixture with reserve-only/free-cash twins. No different cause was
found. The first helper request used an unsupported CLI model name and
exited before doing work; it was replaced with the requested Sol model.

The first named PrizeCheck run exited green but is **not accepted as
section 20 coverage**: its unchanged active-lab premise was OBSERVED/not
reached (stake in 10 rather than at least 12 of 36 months; 586 raised,
stake at order about 340). It consequently skipped the old and new laws.
The helper traced this against current main before the fixture decision below.
Its review also strengthened the qualified fixture: positive foreign
shares and GOOD/headroom are required before the Exchange step, and the
free-cash case must actually reduce outstanding shares as well as pay cash.

Current main's exact isolated section 20 also misses that premise: 586
raised, stake at order about 340, and 10 of 36 stake months, so the old
cushion-only assertion is skipped there too (`R3b-R-probe/target/probe2/section20.log`,
PID 36456, committed memory 50.35%). The older brief's red has become an
inert exemption on this played city; this batch must cause its premise
again before claiming a mend. The reserve change did not cause this miss.

★ The new reserve law requires the native lab premise as part of its
assertion, rather than being skipped when that premise is only OBSERVED.
The original active-lab and no-buyback laws are retained. An absent lab or
insufficient stake window therefore cannot make this regression pass.

The monthly observer finds a different city from FB10's old calibration:
ordered m84, standing m88, shed m94, and no lab at m116. Both main and the
compiled model have 10 stake months (m84-93), no qualification or buyback,
and 586.489060651626 raised. The native idle rule, not reserve subtraction,
retires the standing lab. Renewing the minimum prize still retires it;
a generous engineering purse also exhausts the chase and leaves no lab.
Neither experiment is adopted (`target/probe2/monthly.csv` and
`renew-monthly.csv` in the helper worktree). The fixture must sustain
native demand, rather than bypass lab retirement or lower its threshold.

★ Adopt the verified `medical-renew` scenario: local Field.MEDICINE,
`labCityWithAMarket` at its native first-lab month, the existing section 12
owner-liquidity buffer quoted from lab cost and stake, `playHandedMore`,
and renew the prize with `justWantsALab` before each month. No calendar,
regime, equity, target or retirement state is set by hand. The first
unrenewed medical candidate had only 11 stake months and was rejected.
The adopted case preserves the original 36-month exposure, >=12 stake
months, exactly-one-lab premise and original no-buyback/qualification laws.
The pre-order `Research.labStake` call quotes a prospective lab's funding;
once a lab exists, every reserve assertion reads `Game.getCompanyReserved`
and never rebuilds the reserve formula.

On main `98a7b0ab5`, the working fixture plays m157-192: 25 stake months
(157-158, 170-192), never more than one lab, exactly one at the end,
4,061.4180766466 raised, BAD throughout, qualification and buyback both 0.
**The old third law is red in 28 of 36 months**, reproducing the finding on
current main with a caused premise: maximum cash 2,533.55301238393,
minimum cushion 277.65527288568. At m192 cash is 1,148.373775080170,
cushion 550.768301596778 and reserve 78.497884391989. Evidence is
`../R3b-R-probe/target/probe2/medical-renew-monthly.csv`, scratch source
`StakeBaselineProbe.java`, and `launches.log` (working PID 15636, 55.596%
committed at launch). The helper finished with no JVM or job running.

★ Cash can legitimately exceed cushion plus reserve while Business Services
is BAD. The new law tests what a **qualified buyback** leaves, through the
two boundary fixtures, rather than imposing an upper bound on native cash.
The free-cash twin gets the larger of stake and operating cushion as extra
cash, so its required actual retirement has a meaningful cash budget.

Final `./batch-check.sh --here PrizeCheck`: exit 0; all **289** assertions
pass, including the required native premise and qualified reserve/free-cash
laws, with no OBSERVED skip. Compile 135 seconds; maps regenerated; Stale
0 firm findings (258 soft). Kept harness output
`target/R3b-R-prize-final.log`, runner `target/R3b-R-prize.log`.

`./batch-check.sh --here ExchangeCheck`: exit 0; the name selects both
ExchangeCheck and DebtExchangeCheck, both green. Compile 13 seconds;
one CPU start hold resolved; maps regenerated and Stale 0 firm findings
(258 soft). Runner `target/R3b-R-exchange.log`; harness logs remain in
`target/checks/`.

Final `./batch-check.sh --fast`: exit 0, compile 16 seconds, maps
regenerated, Stale 0 firm findings (258 soft). Log
`target/R3b-R-fast-final.log`. Final model/harness code is `32f303d08`;
origin/main was refreshed before verification and remains `98a7b0ab5`.

`sh tools/pick.sh origin/main HEAD` at checkpoint `a8d882854` picks ALL
319 harnesses (Game has 271 readers), so `--pick` is not run. Its automatic
review line says not needed, but ★ this batch requires the stranger's money
review explicitly: it changes Exchange valuation and buyback cash, as the
brief and contract require. The review request will name that scope.

The ship file's empty `## known-reds` retires R3b-R's existing PrizeCheck
row, `never stood above the six months of costs it keeps`. Its derived
nonzero exit and `PrizeCheck: 1 FAILED` tally retire with that row, rather
than being carried as separate exceptions. No conservation or save law is
changed, and no new exception or follow-up row is needed for this mend.
`sh tools/known-reds.sh R3b-R docs/queue/R3b-R-ship.md` exits 0 and emits
that row with `!`, confirming that it is retired rather than accepted.

★ Versioned, even if the default trace is unchanged: the existing Bank,
Fund and Sector screens display `Exchange.fairSpare`, whose spare-money
component now excludes a held lab stake. A player with that city sees the
valuation change. No new screen or control is needed. The paired trace
decides whether an ensemble is owed; it does not erase this visible change.

The verification helper's fresh main run, `./batch-check.sh --here
LongPlaytest` on `98a7b0ab5`, exits 0: suite OK 1, all checks passed,
maps green, Stale 0, tree 0. The default 2,400-month target ends at its
native chunk boundary m2405. Its eight CSVs, SHA256 manifest and full
verdict are preserved at `../R3b-R-probe/target/verify/main`. The helper
ended that job before checking out `a8d882854` for the identical branch run.

The paired default trace is complete. Both named LongPlaytest runs exit 0,
suite 1 passed / 0 failed, with maps, Stale and tree green. The command and
options are byte-identical on the same laptop, default seed and 2,400-month
target (native end m2405). **All eight raw CSVs are byte-identical.** The
compared commits are main `98a7b0ab5dd8316c90f68a2cdb1beae429156f45` and
branch `a8d882854b1d2ff327d4cc73ff50fa3c57ac6e1b` (final code `32f303d08`).
★ No ensemble is owed: the default played-city trace did not move. This
does not change the versioned decision for the existing valuation display.

Kept evidence is in the helper worktree's `target/verify/main/` and
`target/verify/branch/`: CSVs, `run.log`, `exit.txt`, `checks/suite.txt`, full
verdicts and `manifest.sha256`; `target/verify/comparison.txt` records the
eight byte matches. The helper worktree is
`C:\Users\Jerus\Documents\NetBeansProjects\CityBuilderSim\.claude\worktrees\R3b-R-probe`.
`target/verify/launches.log` records owned PIDs and committed-memory reads;
the branch harness was PID 29608 / runner 3136, admitted at 56.662%.
The common SHA256 manifest is:

```text
ba62d2c81332ae0ff4e25f946ef6649ae900cde9880ef9c36931311e7ad49c39  default-bank.csv
efc168c9fd8b99daa30f2f6ea9e37eb7d5d29bc1dd011d147b8bc7c75c04dc08  default-bonds.csv
cc81341983e085fba0bf2aff317a7585a0cc4fb16bd3847cd67323fcaa3e613a  default-borrow.csv
b25ed3639037e27a9bf606de3dcfb9b6228c1c549b4b8b291bddd8ad53596f75  default-build.csv
de5021b854ef3cacb5260502ea7a1ba8b76416bc03bf38dd52c2726b1c5182fc  default-house.csv
a5a9928849c549d5b965cb9aa8090a556db926514bf97968069cf050f26b926e  default-labour.csv
f5fe1a7f6bdc821f26810c42933667bfe174552b37af6705f3b174a783ed9c78  default-month.csv
45611704218a23ffb03b4a39be7373f9257b21a0c136274b5d6d6831afd5df09  default-pop.csv
```

## Mutation proof and player-visible value

The helper compiled main's `Exchange.java` from `98a7b0ab5` in scratch,
adding **only** the `Companies.reserved` default declaration for interface
compatibility. Both main cash calculations remain cushion-only. Its classes
precede final classes on the short section 20 driver's classpath; tracked
source and `target/classes` are untouched. `source-proof.txt` records that
diff and the observer's three output-only print statements.

**Red on main's Exchange:** exit 1, two failures: the new third reserve law
and spare-money law. There are 25 reserve-only and 25 free-cash qualifying
months; `reserve left false`. **Green on final:** the same driver exits 0,
no failures. The actual-buyback positive control passes on both models.
The native fixture remains 36 months, 25 with stake, one funded lab at the
end, BAD, no native qualifying months and no native buybacks. Thus the red
comes from the qualified buyer taking the reserve, not an absent premise.

At m170, amounts in the model's thousands: reserve **2,473.942127**, cushion
**474.176621**, protected floor **2,948.118748**. Main's reserve-only buyer
pays **196.099443** and ends with **2,752.019305**, below that floor. Final
pays **0** and leaves **2,948.118748**. Final's free-cash twin still buys
**343.357903** and leaves **5,078.702972**, above the floor, with spare
**2,473.942127**. Holding the reserve does not suppress a funded buyback.

The native city's m170 spare is **1,881.589287** on the mutation versus
**0** on final. Its per-share spare is **0.019034819899526215** versus **0**;
the UI's actual `Money.unitPrice` formats these **$19.03** and **$0**.
The qualified reserve-only twin likewise shows **$43.81** versus **$0**.
This confirms the versioned decision with a real native-city display value,
even though the default city trace is unchanged.

Kept under the helper worktree's `target/verify/mutation/`:
`main-mutation.log` (red), `final-green.log` (green), `source-proof.txt`, and
`quiescence.txt`. The first scratch driver attempts lacked PrizeCheck's
quiet-stream bootstrap; `bootstrap-*-failure.log` keeps those setup failures.
The corrected driver matches `PrizeCheck.main` initialization; no model or
law was changed to repair the driver. The helper reports its tracked tree
clean and no jobs running; MemWatch confirms its exit 0 at 02:45 on 12-10.

## First provisional handoff (621e3741c)

The provisional ship marker is retained for the required stranger's money
review. The pick is ALL, so no `--pick` run is started: the dry run waits
for that review and the orchestrator's explicit go. No dry run or ensemble
has been run. The named checks and trace comparison above are the completed
local evidence; the mends handoff is not a ready declaration.

## Stranger review: 621e3741c returned NOT SHIP

REV-R3b-R's two findings arrived through the orchestrator at 02:56 on
2026-12-10. Both are accepted. The provisional marker stays in place.

- P1: the posting limit alone did not protect a resting bid. Its old budget
  survives `startMonth`, while new commitments or spending can use cash
  before a sale fills it. ★ Every company fill now takes the lesser of the
  remaining buyback budget and current till less the current operating
  cushion and `Companies.reserved`, floored at zero. The fill brings no
  extra money home. No saved state is added or reinterpreted.
- The delayed fixture posts two native-qualified bids before the native
  city orders its lab. That actual lab commitment changes the same Game
  reserve getter; current costs are read from the new books. Other spending
  leaves one till at the protected floor and another with half its old
  budget free. The check calls `startMonth`, verifies both bids and budgets
  were retained without another `takeMonth`, then submits sales through the
  clearing path. It requires zero buyback from the reserve-only case and
  an actual partial buyback of only the remaining free cash from the other.
  It does not assign a regime, target or equity balance.
- P2: the Sector and Fund fair-value explanations omitted the stake.
  They now say it is held back beside the operating cushion and display
  `Game.getCompanyReserved`, the same model computation, without rebuilding
  the lab formula. These are the two localized UI edits requested by review;
  no Portfolio behavior or loan-package code changes.
  For an eye check, read Business Services' Investors FAIR VALUE tooltip
  and the fund security's FAIR VALUE fact while a lab is on site or standing;
  both name the retained stake and show the model's formatted amount.

The first PrizeCheck run of the review delta exited 1
(`target/R3b-R-mend-prize.log`, owned Bash PID 274670). Its cause was
traced by the verification helper before another change. The earlier
eight-CSV proof names its original checkpoint; the per-fill revision needs
a fresh comparison before its final ensemble decision.

The helper reproduced all four new delayed assertions failing, with the
existing immediate laws green. At m156 the prospective stake was only
0.0000230928194271 (model thousands). `takeMonth`'s normal world-price sale
filled the entire tiny initial budget of 0.000046185638837: its 10% premium
bid exceeds the world's 5% selling band. Both bids were gone, budgets zero,
and tills 277.410575, already under m157's new 277.656381 floor. This was
a missing resting-order premise, not a failed fill-time protection law.
Evidence: helper `target/fillverify/diagnosis/observer.log`, its output-only
diff and quiescence report (all owned JVMs ended). A scratch printf format
error was corrected and its failed log retained.

★ The corrected fixture buys the native offering from the world through a
real household trade, before the company posts. The owner uses the existing
debt-free saver fixture; the company's cash comes from its native offering
and retained profits as before. The world's holding is then zero, so its
normal selling rule cannot consume the bid. Household orders are posted
only at the later sale, attached without refreshing the company book.
The model-quoted owner liquidity buffer funds the company instead of twice
the tiny near-completed find's stake, so the new costs and stake are funded.
The same four delayed assertions are retained. The partial-fill case also
checks that the household's buyback proceeds equal the company payment.

Corrected-fixture `./batch-check.sh --fast` exits 0, owned Bash PID 278467,
log `target/R3b-R-mend-fast.log`. The code is checkpointed for the verifier's
short delayed-law mutation, then named checks and fresh default trace.

The corrected short proof passes on code checkpoint
`ae04aba00654cb15a328ec056f88fa39405a1047`. The scratch mutant is **unchanged
621e3741c Exchange**, blob `139190a7f67e333fc748b221ea37fcc040aaf017`, with
no compatibility or instrumentation edit. Both initial-bid and actual
commitment/spending premises pass on both versions. All immediate laws
pass on both; **only the two delayed laws fail on 621** (exit 1, fails 2).
The identical driver on final passes all 10 section-20 assertions (exit 0).

On 621 the bid rested at m156 with budget **258.466155728269**, world
holding 0 and no prior buyback. At m157 the reserve was **0.000023148827**
and cushion **277.655272885680**, floor **277.655296034507** (all thousands).
The reserve-only till fell **277.655296034507 -> 19.189140306237**, paying
**258.466155728269**. The second till fell **406.888373898642 ->
148.422218170372**, also paying the full old budget despite only
**129.233077864135** being free.

On final the bid's m156 budget was **258.467490334153**, with no prior
buyback or world holding. At m157 reserve **0.000023148946** and cushion
**277.656357452605** gave floor **277.656380601551**. The reserve-only
till stayed at that floor and paid **0**. The partial case fell
**406.890125768628 -> 277.656380601551**, paying **129.233745167077** to the
household, exactly its free cash, leaving **129.233745167076** of the old
budget unspent. These are each model's own amounts, not pinned expectations.

Evidence: helper `target/fillverify/mutation/621-mutation.log`,
`final-green.log`, `source-proof.txt`, `final-vs621.diff`, the output-only
observer diff (four print statements) and class SHA256 manifest. Probe PIDs
38636/40084 ended; fresh admissions 53.631%/53.880%, both under 80%.
The helper confirms the parent's fast log: compile OK 95 seconds, maps
green and Stale 0 firm, exit 0. A later named-check launcher initially
failed before any assertion: its scratch wrapper suppressed Git Bash path
conversion for Maven's Unix-form classpath. It retried with the previous
working wrapper; that setup failure and logs are retained, with no model or
fixture edit.

Full corrected `./batch-check.sh --here PrizeCheck` on `ae04aba00` exits 0:
**all 293 assertions pass**, one harness passed / zero failed (305 seconds).
Both resting-bid/commitment premises and both delayed-sale laws pass, as do
all native and immediate laws. Compile 116 seconds; maps regenerated,
Stale 0 firm / 258 soft, tracked tree 0 changed. Kept helper evidence:
`target/fillverify/prize/{run.log,exit.txt,checks/suite.txt,checks/PrizeCheck.log}`.
The wrapper was restored to its prior verified behavior before this run;
`target/fillverify/prize-launch-failure` retains the pre-assertion launch
failure. No model or fixture edit was made for the retry. Runner PID 40268
and harness PID 11164 ended; admission 55.321%, data paths and parallel=1.

`./batch-check.sh --here ExchangeCheck` on `ae04aba00` also exits 0: it
selects ExchangeCheck and DebtExchangeCheck, **2 passed / 0 failed** in 59
seconds, 351 and 128 OK assertion lines respectively, no reds. Compile 23
seconds, maps regenerated, Stale 0 firm / 258 soft, tree 0 changed.
Kept helper `target/fillverify/exchange/{run.log,exit.txt,checks/suite.txt}`
and both harness logs in `checks/`. Runner 32720 and sequential harnesses
37044/38572 ended; fresh admissions 52.858%/53.075%, parallel=1.

The fresh default LongPlaytest started at 03:56:35 on the same checkpoint,
with main still `98a7b0ab5` and its preserved eight-file manifest validated.
Its default seed and 2,400-month target are unchanged; only the trace output
prefix is `fillverify/active/default`. Owned Bash 35700, runner 12828,
harness 30648; admission 54.772%. The completed run and comparison follow.

The static picker on `ae04aba00` remains **ALL 319**, Game's 271 readers,
17 changed files. Its review line now reads `needed - money:
ui/FundScreen.java`; the re-review also explicitly covers Exchange's
fill-time money limit and the caused delayed laws. `--pick` is not run.
The provisional ship file's known-reds validator exits 0 and still vetoes
the retired R3b-R PrizeCheck row (`!`); its exit and tally follow that row.

## Review-delta default trace: moved, ensemble owed

Fresh `./batch-check.sh --here LongPlaytest` on final code checkpoint
`ae04aba00654cb15a328ec056f88fa39405a1047` exits **0**, all checks passed,
1 harness passed / 0 failed, 2,077 seconds. The default seed and 2,400-month
target are unchanged (native end m2405); compile 20 seconds, maps green,
Stale 0 firm, tracked tree 0 changed. The preserved main baseline remains
`98a7b0ab5dd8316c90f68a2cdb1beae429156f45`, confirmed unchanged remotely
before and after the run, its eight-file SHA manifest revalidated.

**All eight raw CSVs differ:** bank, bonds, borrow, build, house, labour,
month and pop. The first difference in `default-month.csv` is row/month
313, column 39 `bankPaidForPaper`, main `-0.000` versus final `0.000`.
This is a first difference, not a claim that all later movement is signed
zero or formatting. No normalization or noise exemption is taken.

The earlier `a8d882854` comparison really was byte-identical. Since that
checkpoint, the only production model change is the reviewer-requested
fill-time cash limit in Exchange; UI explanations and harness setup do not
drive LongPlaytest. That limit protects the **current operating cushion as
well as the lab reserve**, across company fills. The original expectation
that Business Services' lack of qualification would leave the default city
unchanged no longer describes this broader per-fill correction.

★ The ensemble is now **owed against `docs/ensemble/0.9.307.md`**. Per the
brief's final ordering, the same stranger rechecks the delta first; its
SHIP is the ensemble go. The ensemble and its committed baseline precede
the ALL dry run, which separately waits for the orchestrator's go. No
ensemble, box run or dry run has been started in this turn.

Kept full trace/verdict: helper `target/fillverify/branch/` (`run.log`,
`exit.txt`, `checks/suite.txt`, `checks/LongPlaytest.log`, eight CSVs and
their SHA manifest). `target/fillverify/comparison.txt` records all eight
raw differences; the `first-difference` diff/rows/fields files preserve the
first row and field. The main eight CSVs and manifest remain in
`target/verify/main/`. The code commits of the paired comparison are the
two full hashes above. All evidence stays in the helper worktree already
named in these notes.

The verifier finished with a clean tracked tree, no edits/commits/pushes,
and no owned jobs or JVMs running. Its 34 admissions ranged
45.592-55.321%, below 80%; `target/fillverify/quiescence.txt` records PID
reuse by later unrelated processes, which it left alone. MemWatch confirms
the helper ended exit 0. Both review findings are mended for the requested
delta re-review; the provisional ship marker remains.

## SHIP and the ensemble slot

REV-R3b-R approved **26abfd49b** through the orchestrator's 04:52 mail,
confirming that the per-fill correction protects every company's current
cushion and genuinely moves the trace. The requested order is the 80,
then the ALL dry run, then publication. The branch waited for the explicit
ensemble go; no model job was started while LP4 held the box.

The 06:26 ensemble go names main's newly shipped LP4, **1c938305f**
(0.9.311), and `docs/ensemble/0.9.307.md` as the comparison. Merging it
produced five conflicts, all generated: dials, harnesses, Game's map, map
README and month order. ★ Resolve those through regeneration, preserving
the clean source merges in Game and FundScreen. The reserve getter and
both P2 consumers remain intact. No R3b-R model code changed in the merge.

Post-merge `./batch-check.sh --fast` exits 0, owned Bash PID 401938,
`target/R3b-R-LP4-fast.log`. The merged, regenerated snapshot is committed
and pushed before the box reads it. The ensemble is label **R3b-R**, all
seeds 0-15 and five standard policies, with explicit baseline 0.9.307.
The local launcher unsets Windows data JVM options for box routing; the
box uses its own earth-2/world-1 copies. A task-local Maven stub prevents
an unrequested laptop fallback; it does not change repository tools or
the remote build. The sole helper reads progress and scores, starting no
JVM or competing box job.

## Ensemble attempt: box transport interruption

The authorized run started at 06:42:31 on pushed merge snapshot
**33b6113fc9e45d18d2e411c384a453c41ddea153**, main **1c938305f** included.
Owned local Bash PID 407519, launch `target/R3b-R-ensemble.log`.
Read-only preflight showed the box answering with no job, check or
reservation; source/host startup was then verified. It ran eight cities
at once on `jerus@192.168.0.16`, JDK 21.0.13, using
`/home/jerus/cbs/main/data/earth-2.bin` and `world-1.bin`. No laptop
fallback occurred. Its exact retained remote directory is
`/home/jerus/cbs/tools/33b6113fc9e45d18d2e411c384a453c41ddea153/target/ensemble/R3b-R`.

At 06:56:56 a read-only progress check confirmed **14/80 DONE, 0 NO DONE**,
all 14 completed AUTO2 cities at 2400/2400. This is the last verified count,
not an all-80 or M1/F1 claim. The client then ended exit 1, before transfer
or scoring, with `Connection reset by peer` and `gave no exit`. The helper's
07:04 diagnostic SSH timed out on port 22. There is no score, baseline or
summary copied locally, and remote live-process state is unobservable
while the host is unreachable. The normal dead-caller TERM handling is
present in the runner, but remote quiescence has not been verified.

★ Preserve the same HEAD and label for resume: the box's directory is
keyed by source commit. Once access returns, verify this owned run stopped
and its snapshot/data stayed unchanged, then resume `R3b-R` with RESUME=1
to keep valid CSV/time pairs. Do not start a competing label, change the
model, run the 80 on the laptop, or claim a model/scoring failure from this
transport exit. The orchestrator was sent the real block with the exact
evidence and recovery path. All owned local launcher/helper/read processes
ended; the remote state remains explicitly unknown. Dry-run scheduling
waits for the actual completed-80 verdict.

## Ensemble resume: original snapshot retained

The orchestrator confirmed the box rebooted at 10:13, ending the old run,
and authorized resume at 13:38 after the intervening gates finished. Resume
started with owned Bash PID 505301, the same **33b6113fc** snapshot, label
`R3b-R`, `RESUME=1`, data and `docs/ensemble/0.9.307.md` comparison. The
interrupted launch log is retained as
`target/R3b-R-ensemble-attempt1-disconnect.log`; the resumed launch uses
`target/R3b-R-ensemble.log`.

The helper verified at 13:46 that the runner kept its first snapshot and
skipped **16 AUTO2 CSV/time paths**, leaving **64/80** to run,
eight at a time. The reboot left NUL padding in `progress.txt`, whose last
readable count was only 14: completed CSV/time pairs and the final score,
not that interrupted progress file alone, establish completion. Snapshot
version 0.9.311, JDK 21.0.13 and both box data paths were unchanged. No
laptop fallback occurred. Main's subsequent 0.9.312 SSP1 changes are suite
and tools only; the orchestrator explicitly accepted this model snapshot
for the 80 and requires main merged before the dry run.

At 13:57 the helper checked the actual files: **46 nonempty CSV/time
pairs**, 14 AUTO2, 16 ZERO_SLACK and 16 ZERO_HOT, with SHOCK running and no
NO DONE or obvious fatal matches. AUTO2 seeds **12 and 15** had been skipped
because the runner tests time-file existence, but both time files were
empty after the reboot. Their CSVs stopped at months 2386 and 2306. Thus
the startup's 16 skipped paths were only 14 valid completed pairs; the
earlier progress count was accurate for those complete cities.

★ Treat these as incomplete artifacts, not a model verdict. After the
current runner ends and is quiescent, preserve the two damaged results,
invalidate only their completion markers, and resume the same label,
snapshot and data for those two cities. Accept the score only after all
80 actual results are complete; keep the interrupted evidence.

The first resumed pass finished the other 64 cities, then its scorer
returned **exit 4**, 22/26 active criteria and 9/10 hard criteria passing.
AUTO2 M1 read `0 failed (2 unread)` because the two damaged final rows had
only 29/30 fields instead of 81, omitting `audit_ok`; this was incomplete
data, not a money-conservation failure. AUTO2 F1 and every other policy's
M1/F1 passed. The helper audited every CSV's field widths, month continuity,
endpoint and matching four-field time record: precisely 78 were valid.
Expected endpoints are AUTO2 2400, ZERO_SLACK 2040, ZERO_HOT 402, SHOCK 840
and HIGH 720. The runner's `-f` completion test had counted the two empty
time markers as completed; the final endpoint audit remains required.

At 14:05 the helper verified no owned remote serve/ensemble/JVM processes
remained. The parent also checked the recorded remote parents had gone,
then preserved the two CSVs, sidecars, logs, snapshot, progress file and
empty markers under the run's `recovery-before-AUTO2-12-15/`. Only those
two empty time markers were moved out of `times/`. Local provisional score,
baseline, summary, snapshot and times are retained under
`target/R3b-R-ensemble-provisional-score/`, with launch evidence at
`target/R3b-R-ensemble-attempt2-incomplete.log`.

The same `R3b-R` label resumed again on **33b6113fc**, all original seeds,
policies and data, owned Bash PID 507640 (59.86% laptop committed at launch).
This completes the same 80 after a reboot; it changes neither the model
nor scorer and starts no control ensemble or laptop JVM.

## Final ensemble: 80 complete, hard criteria green

The recovery finished **exit 0** at 14:13. The helper independently audited
all **80/80** final CSVs: 16 per policy, continuous integer months from 2
through each policy's endpoint, 81 fields in every row, no NULs or gaps,
and a matching nonempty positive four-field time record. `times.txt` has
80 rows; final progress is 80 DONE / 0 NO DONE. Both repaired AUTO2 cities
reach month 2400. At 14:19 the exact remote run had no remaining owned
serve, ensemble or JVM processes; the helper's read processes also ended.

The final score is **24/26 active criteria**, against **23/26** in
`docs/ensemble/0.9.307.md`; **10/10 hard criteria pass on both**. In each
of AUTO2, ZERO_SLACK, ZERO_HOT, SHOCK and HIGH, M1 is **0 failures, 0 unread**
and F1 is **0/16 findings**. No missing or short runs remain. One criterion
is retired and none is vacuous. AUTO2 takeoffs remain 16/16. The only changed
informative verdict is **SHOCK T2 FAIL to PASS**. AUTO2 A2 still fails
(longest high-inflation spell median 19 months, range 12–43), and HIGH R2
still fails (unemployment difference median 0.26 percentage points, range
−0.72 to 3.84). These retain their informational scores under EI1.

| Policy | R3b-R final population median | 0.9.307 median | Ratio |
|---|---:|---:|---:|
| AUTO2 | 4,946,555 | 4,401,560 | 1.123819 |
| ZERO_SLACK | 2,951,035.5 | 2,692,049 | 1.096204 |
| ZERO_HOT | 5,961.5 | 6,036.5 | 0.987576 |
| SHOCK | 70,276 | 41,407.5 | 1.697180 |
| HIGH | 25,166.5 | 21,759 | 1.156602 |

★ No population control or mechanism hunt is warranted: AUTO2 does not
lag; ZERO_HOT's 1.24% fall is small beside the baseline history (medians
4,001.5–6,601). The helper read the lag guidance and 13 latest baseline
histories before this call. No extra ensemble or selected-seed experiment
was run.

The committed baseline is `docs/ensemble/R3b-R.md`, the final generated
baseline with only its heading and introductory model version changed to
the publisher's `0.9.313` token. Its snapshot remains **33b6113fc**, main
**1c938305f** included, reviewed source **26abfd49b**, label `R3b-R`, and
the original snapshot time 2026-12-10T10:42Z. It names gatebox, JDK 21.0.13
LTS, and `-Dcbs.earth=/home/jerus/cbs/main/data/earth-2.bin
-Dcbs.world=/home/jerus/cbs/main/data/world-1.bin`. It compares with
`docs/ensemble/0.9.307.md`. Final outputs are retained under
`target/ensemble/R3b-R/`: `score.md`, `baseline.md`, `summary.json`, all
CSVs/logs/time records, and the preserved reboot evidence. The root launch
is `target/R3b-R-ensemble.log`; the provisional score and interrupted launch
logs remain separate as recorded above. This retires the owed ensemble.

## Main merged before the dry-run request

Merged origin/main **c73b3ca55** (0.9.312, SSP1 published), refreshed again
before committing and still at that commit. The orchestrator accepted the
80 on the preserved 0.9.311 snapshot because SSP1 changes suite/tools and
performance without changing the model's behavior. The five R3b-R source
files are byte-identical to ensemble-record commit **0debf01a2**. Only two
generated indexes conflicted, `docs/harnesses.md` and `docs/map/README.md`;
both were regenerated from the merged source. No new R3b-R source change,
extra ensemble, or named-harness replay was needed; the ALL dry run is next.

★ Guard every local `--fast` JVM with a fresh committed-memory reading
below 80%, including Maven's launcher, and retain each owned PID. A private
ignored wrapper needed three corrections before a trustworthy full run:
explicit native Java rather than resolving its own shell script, retained
process/exit handling rather than PowerShell's lost exit status, and
concurrent stdout/stderr draining so the checks could read the child's
actual output. Helpers traced each failure. No repository runner, check,
law or model was changed to accommodate them. The first run started no
JVM; the second's child exit was unknown; the third genuinely compiled and
regenerated maps but did not capture Stale's report. These were not claimed
as full green runs. Their launch evidence is retained at
`target/R3b-R-SSP1-fast-{wrapper,exitstatus,stream}-failure.log`.

The final guarded `./batch-check.sh --fast` finished **exit 0** at 14:47:35:
compile 16 s, maps regenerated, **Stale 0 firm findings / 258 soft**. Both
tools scanned 823 source files. Captured Java PIDs 28476, 11124 and 10552
all ended; their pre-launch committed readings were 58.61%, 59.23% and
59.59%. Each used the required main-checkout earth/world data paths. The
kept log is `target/R3b-R-SSP1-fast.log`, with fresh compiler/maps/Stale
output under `target/checks/`. The informational tree count was 58 changed,
20 generated docs while this upstream merge was pending, not zero. The
known-reds parser passes; the old PrizeCheck row is retired. The static
picker requires **ALL**; `batch-check.sh --pick` was not run.

## First ALL dry run: four harnesses to mend or trace

The orchestrator ran **883629234** against main **c73b3ca55** on the box,
14:54–15:33, pool 5. Kept run:
`/home/jerus/cbs/runs/cbs-gate-R3b-R-GZgWneoF`, copied to
`C:/Users/Jerus/AppData/Local/Temp/cbs-gate-R3b-R-GZgWneoF`.
Its `ship.log`, `unnamed.txt` and `checks/*.log` retain the evidence.
It stopped with 36 unnamed lines across FinancesPanelCheck, PackageCheck,
KeptCheck and SectorPictureCheck, including exits/tallies and the sector
check's printed zero-failure section summaries. This run is not a green
reuse candidate. The orchestrator explicitly authorized source mends,
matched fixture probes against main c73b3ca55, four final laptop harnesses,
then a stranger's delta review and a fresh dry run.

The finance failures were ours: the added fair-value explanation became a
three-line 9 px paragraph at both 1920×1080 and 1536×864. ★ Shorten that
sentence, preserving its cost cushion, the model's `getCompanyReserved(c)`
amount, spare cash per share, and capitalized annual income explanation.
Keep the existing font, layout and harness laws. The new text says
“spare cash … after its cost cushion and … lab stake, plus yearly net
income …”. It changes neither the reserve computation nor any money flow.

The guarded fast check passed, followed by **full FinancesPanelCheck exit
0 on the laptop**, owned Bash PID 512095, all jobs ended. Kept launches:
`target/R3b-R-mend-finance-fast.log` and
`target/R3b-R-mend-FinancesPanelCheck.log`. The sole helper then received
the laptop JVM slot for matched branch/main fixture probes; the parent
starts no competing JVM. The other three harnesses remain under diagnosis
until the probes establish their causes; no red has been named unrelated
or covered with `--red-ok`.

## Package red: a fully paid offer keeps its face

The helper reproduced PackageCheck's **original section 9 fixture** on
isolated exact snapshots **883629234** and **c73b3ca55**, same JDK 21.0.4
and main-checkout earth/world data. Branch exit 1 matched the dry run to
the bit; main exit 0. No full-prefix fallback or substitute fixture was
needed. The original PackageCheck and LoanPackage source blobs are the
same on both trees; the changed city path exposes the defect.

Branch UNINSURED offer: **1.0324753359025758**, bid **99.76123385306738**,
full cost **1.0300101343250114**. The accepted order spend equals that cost
exactly (both bits `3ff07aebe8179784`). Converting the paid cost back to face
returns **1.0324753359025756** instead of the offered face (bits ending
`...0d03` rather than `...0d04`), and **2.220446049250313E-16** is actually
sold abroad. Thus the strict zero-abroad law is correct: this is a wrong
buyer for a remainder of a fully paid offer, not a harmless comparison.
Main's native offer **1.0324753346199782**, bid **99.76123580626188**, and
cost/spend **1.0300101532117278** round-trip exactly, so abroad receives 0.
Both monthly audits close: branch residual −2.603428583825007E-11 and main
+2.290789780090563E-11 against native tolerance 0.0002588346384297842;
offered minus fund minus abroad is exactly 0 in all four paired controls.

★ Mend the model: compute the offered face's full cost once. If a positive
accepted order spend covers it, place the original offered face with the
fund. Otherwise retain the existing cash-limited conversion and cap. Apply
the same rule to the mortgage and card order paths. Positive spend is
required so a zero order never acquires a free lot even if cost underflows.
No epsilon, assertion change, forced state or new saved field is involved.
This is R3b-R's moved path to answer, not a queued-owner exemption.

The guarded fast check and **full PackageCheck both passed, exit 0**, on
the laptop; owned Bash phases 513073 and 513215 ended. Existing whole-offer,
buyer, cash/reserve, denomination, save and conservation laws are unchanged.
Kept root evidence: `target/R3b-R-mend-package-fast.log`,
`target/R3b-R-mend-PackageCheck.log`, and `target/mend-package-evidence/`.
Matched 17-digit/hex operands, audit/cash/equity records, source-only observer
diffs and isolated classes are retained in the helper worktree
`R3b-R-probe/target/matched/`, especially `package-pair.json` and
`883/package-capture.log`, `c73/package-capture.log`. All helper probe PIDs
ended before the parent tests; readings were 62.42–66.85%, all below 80%.
The next dry run's default CSVs must still be compared with the original
run to establish whether this hand-order repair moves the default trace.

## KPB1 matched diagnosis and rejected preparation trial

The unchanged original `paperOnly` fixture was replayed on isolated exact
883629234 and c73b3ca55 snapshots. Branch **exit 5** matched the dry run's
m616→1555 preparation and every m1555→1558 loan/loss operand exactly;
main **exit 0**. Both used JDK 21.0.4 and the same required earth/world
files. These are fixture replays, not a substitute fresh-city example.

Before the sequence, eligible uninsured RE principal less interim credit
was 228,635.55631939773 on the branch and 549,202.6291777692 on main.
At the model's .25 loss-given-default, available loss was 57,158.88907984943
versus 137,300.6572944423. Both passed the old preparation criterion of
`2 * (equity + allowance)`, but that early criterion did not establish
the final closing condition after two further preparation losses.

At the branch's final settle, all **44,714.34905644332** of available native
loss was used (slice 1), while paid native bank shares raised
**33,651.40211188759**. The completed month closed at equity
**13,249.510324532981**, above the strict floor
**9,815.008715542199** on weighted assets **245,375.21788855497**. Zero paper
room did not prove the stricter floor. Native household means remained
32,535.19365642913; lacks 53,204.24185435258 was less than three home offers
112,180.07206199368. `scarceBankMonth` ignored the false closing result,
then `buyNonbankShares` correctly refused to start without that result.
The five new premise failures followed. This remains ours to mend, not an
exception under a shipped KPB1 row.

Main's final available loss was 134,734.52731264447; it needed only
19,195.059729650744 (slice .14246578150758346). Paid bank capital was
9,232.021759426998, and it closed at equity **1,561.772809211514**, below
the strict floor **19,768.76100778104** and above zero. Its real Retail
subscription then paid 3,712.557276084168 and reduced eligible means to
2,602.4422472010474: three home offers 7,807.326741603142 were short of
lacks 67,380.41744273374, with world room zero. All original assertions
remain required. Raw phase tables and all 17-digit/hex operands are kept
in `R3b-R-probe/target/matched/{883,c73}/kpb-{capture.log,phases.tsv}`.

Reality check before any fixture restatement: paid-in common shares and
share premium, together with retained profit or loss, form common equity
under [BIS CAP10.6–10.7](https://www.bis.org/committees/bcbs/basel-framework/standard/cap/10/inforce/2019-12-15/published/2020-06-05)
(checked 2026-12-10). Thus fresh subscriptions can legitimately offset a
loss. The model's paid capital must remain active; no bank cash, equity,
floor or subscriber capacity may be forced to obtain this test condition.

★ An attempted bounded native retry honored `underFloorMonth`'s false
return, re-prepared credit and repeated the same paid-offer/loss operation.
It was not accepted: retry 1 closed at equity 14,317.181521309423 on
weighted assets 219,862.6824205327, still above 4%, then spent a long
CPU-active interval in native preparation without a completed outcome.
The private JVM guard had also overwritten `JDK_JAVA_OPTIONS`, dropping
the intended `keptcheck.paperOnly` flag; this was a full KeptCheck run.
The parent verified and stopped only its owned tree: Bash 5604, guard
6324, AllChecks 15332 and KeptCheck 8748. Outer session 95703 ended exit 1;
no result from it was called green or a completed focused trial.
Evidence and the candidate source are preserved under
`target/mend-kpb-attempt1-incomplete/`. The unproven source retry and its
map were reverted. The private guard now preserves requested JVM flags
and appends the mandatory data settings. Further fixture work must qualify
an uninjured native credit state for the complete sequence; no arbitrary
new ratio or moved loss phase has been adopted.

## Sector picture: the homes precede Real Estate's money

The helper replayed both original sector fixtures, including young/big
construction, sections 1–7 and the entire section 8 GOODS→MONEY cadence.
Branch **218 OK / 1 FAIL**, 758.6 s, reproduced the single dry-run red;
main **219 OK / 0 FAIL**, 687.7 s. All 26 branch native model, month, total
and count rows match the gate digits. The laptop pane was 1376×524 versus
1375×524 on the box, so 24 renderer geometry lines differ; this is not
claimed as pixel-identical output. The wrong child-index finding is exact.

The original advisor overshot the requested big-city stopping point to
m2405 on the branch and m2411 on main. GOODS then advanced the branch to
m2413 before MONEY selection, and main to m2419. Native money selection
was **Real Estate 167,877,200.49970517** on the branch, ahead of Freight
145,923,731.73227617; main selected **Construction 182,591,574.50277138**,
ahead of Real Estate 45,254,659.051506214. No age or sector was forced.

At the branch assertion, the page had seven children: **THE HOMES first**,
with 54,133 homes, then **THE OFFICES THIS MONTH**, the money picture,
at index 1. Main's Construction picture was at index 0. Both versions of
`SectorScreen.monthPage` deliberately place the RE homes before its money
picture; even the old harness's comment acknowledges the REU1 exception.
Its unconditional picture-first assertion was incomplete. This is ours
to restate to the existing UI contract, not to exempt with a queued row.

★ Keep native selection and all pane, paint, scroll, camera and reuse laws.
Require **homes first and money picture second** for Real Estate MONEY,
with separate assertions for both; retain picture first for other sectors.
Do not accept an arbitrary child index. The implementation checks the
actual first card's homes heading and the actual picture's second position.
The other printed zero-failure section summaries and exit/tally derive
from the one real failure. Paired sources, captures, canonical rows and
comparison are kept in `R3b-R-probe/target/matched/sector/` and
`target/matched/{883,c73}/sector-*` in that worktree.

The guarded fast check and **full SectorPictureCheck passed, exit 0**, on
the laptop with the new order laws. Kept launches:
`target/R3b-R-mend-sector-fast.log` and
`target/R3b-R-mend-SectorPictureCheck.log`; compiler, suite and harness
evidence is copied under `target/mend-sector-evidence/`. Both owned Bash
phases (4138 and 4212) ended before handing the JVM slot to the next study.

## Finance text: matched font, width and line count

Original fresh/fixture/walk probes on 883629234 and c73b3ca55 produced
**124 OK / 2 FAIL** and **126 OK / 0 FAIL** respectively. All 126 original
branch judgment rows match the gate digits. Both are m88, security
`S:Real Estate`, with IBM Plex Sans Regular 9 px in unchanged four-column
grids. At 1920×1080 the paragraph wraps at 240.8 px; at 1536×864 at
221.6 px. The longer branch note is 39 px / three lines; main's is 26 px /
two. The existing law rejects three-line paragraphs below 11 px; neither
that law, the font nor the geometry was changed. Both have fair spare 0
and required return .05; the branch reserve getter returns 0, while the
getter is absent on main and was explicitly recorded as absent.

This confirms the sentence-length cause addressed by commit 116d3b7f1.
The paired observer initially hit a nested FX call and a compile against
main's absent new getter; those observer-only faults were corrected and
retained, and neither was accepted as a case result. Sources and captures
are in `R3b-R-probe/target/matched/finance/` and per-snapshot finance files.
All paired compiler/JVM processes ended before the next parent check.

After the loan-package model fix and final bank-fixture source, the guarded
**full FinancesPanelCheck passed 1,231 OK / 0 FAIL**, with no exception,
234 s, named exit 0. The final fast check also passed: compile, regenerated
maps, Stale 0 firm / 258 soft and tree 0. Retained evidence is
`target/mend-finance-final-evidence/`. Actual recorded admission counters
were 52.6413177728283% and 52.4221699108421%; all owned runs ended before
handing the laptop slot to the helper's full main KeptCheck replay.

## Bank fixture: disposable replay and bounded preparation

Before using a saved candidate, the helper measured the existing scratch
save/load path on the exact original 883629234 paper fixture. Preparing and
writing the slot-10 checkpoint changed none of 265 observed opening fields.
The whole save, history and map were retained and hashed. A separate replay
then completed the original three loss/paid-paper/paid-capital settlements.
After the first completed month every recorded non-counter field matched
the live run to the bit, including loan contracts, capital, allowances,
losses and household means. All ten observed audit/loss rows matched.

This is not a claim that loading makes a bit-identical game. The study kept
55 differences: counters and audit history, `hasMonthRun`, and two cached
Real Estate asset/cash values which converged at the first settlement.
Both original and replay ended above the floor and failed the same premise.
Evidence is retained in the helper worktree under
`target/matched/fidelity/runs/R3b-R-fidelity-883-a1/`, including checkpoint
payloads, hashes, original/replay observations and every difference.

★ Test a disposable copy of each uninjured native candidate with the
original three-settlement sequence. Keep playing the live city when that
candidate does not finish below the floor; the selected live city must
still pass every original paid-paper, paid-capital, floor, scarcity and
money-audit assertion. Use scratch slot 10 only. The trial's audit callback
reads the trial city, and the original callback and play cadence are
restored afterward. No failed assertion or audit counter is reset.

The first qualification attempt reproduced and rejected the original m1555
candidate, then exceeded the existing ten-minute FX dispatch wait during
native preparation. It was not accepted as a proof; its raw evidence and
source are retained in `target/mend-kpb-qualifier-a1/`. The processes ended
naturally: both attempted ownership checks refused to terminate an already
ended tree. Native preparation had reached m2493 after starting at m1660.
The next implementation gives each original 100-month preparation window
its own FX dispatch, retaining the original credit criterion, 6000-month
bound, loss rules and ten-minute wait.

The guarded focused named run then passed **390 OK / 0 FAIL**, 2438 s,
with **72 detailed pool/household audits OK** and no exception. Native
uninjured preparation advanced 616→1555, 1660→2490 and 2595→2700. The
first two disposable closes, m1558 and m2493, failed qualification. The
m2700 candidate qualified; its actual live m2703 close matched all 18
recorded fields of the disposable replay exactly. Final equity was
434,492.7247669399 on weighted assets 137,465,134.11909184, below the
5,498,605.364763674 floor, with zero bank paper room.

Paid bank capital **8,935,530.074789368** and bank write-off
**10,626,567.672535816** remain native. Five paid Retail subscriptions
reduced household offering means from 2,612,514.131050544 to
448,626.0015951572 after the completed floor. Actual paper lacks
1,592,112.0607835557 exceed the three home offers 1,345,878.0047854716;
the native world offer is zero. All original nonbank, floor, three-home,
eight-ask, issuer, panel and completed loss/settlement audit laws passed,
as did the high-scale treasury-payer controls. The 0→51 probe cadence was
restored to 0. Evidence is copied to `target/mend-kpb-evidence/`; macro
launch is `target/R3b-R-mend-KeptCheck.log` and fast launch is
`target/R3b-R-mend-kpb-fast.log` (Stale 0 firm / 258 soft).

The helper's static review confirmed all 35 original assertion sites and
the original loss/floor methods are retained. Its two failure-path mends
were taken: guard the first candidate at the same 6000-month bound as later
candidates, and stop this already-failed fixture if preparation exhausts
the bound, before any unqualified destructive proof. A new assertion makes
the observed 18-field replay/live equality a standing law. These final
edits are included in the following full named check, rather than claiming
the focused run executed them. This focused proof does not stand in for
the full KeptCheck replay or the remaining Lending scroll diagnosis.

## Lending: full original main replay, 2026-12-11

The helper ran the original **full named `--here KeptCheck`** at
c73b3ca551e4603fd40ac4ce4c951acd4c38f167 on JERUSALEM, actual JDK
21.0.4+8-LTS-274 and the same required C:/ earth/world files. Passive
hooks retained the original native prefix, all 795 assertion sites and
the draw cadence; startup checked the source, token, CodeSources and all
48 observer class hashes. No earlier probe overlays were on its classpath.
The full child completed in **5632.7 s**, **8736 OK / 2 FAIL**, native
exit 2; named exit 4. This main probe is not called green.

Its two reds are separate picture laws: Government Overview at m2712,
eight pixels in 440,879–443,880, and The Chain at m6045/m6058, 1307/1198
pixels respectively. Kept/new structural signatures differed by zero,
and wrong-figure and recovery controls passed. No queued exemption is
inferred from these measurements. All original bank loss, paid capital,
paper, scarcity and payer controls passed, including the exact three
previously matched main loss rows. All 302 detailed KCP audits passed.

Lending's actual section-115 entry was **m7374**, panel draws m7379–7382
and wide draws m7387–7390. No age was forced: the failed original branch
gate entered at m7375. Both main layouts passed scroll 4/4, view 4/4,
nodes 4/4 and fresh view equality. Panel content shrank 3136→3121 with
viewport 715; its offset clamped from 2421 to 2406 at the first draw,
then stayed 2406. Wide stayed at offset 1769, content 2398, viewport 629.
The original shrinking-clamp law accepts this. The actual selected
`grownUnder` mark was “HOW THE NEXT LOAN IS PRICED”. The positive 62-pixel
branch case still needs its own matched trace before a classification.

Immutable evidence is in the helper worktree under
`target/matched/lending/runs/R3b-R-c73-Lending-full-a1/`: full logs,
guards, observer events, raw and structured draw/anchor/footer decisions,
source, token and manifest. All compiler/JVM starts had fresh native memory
checks below 80%; recorded values were 48.1432–53.8046%. Every captured
process ended and the laptop slot was returned before the next GO.

★ Give the final named laptop replay a **10800-second builder controller
budget**, using the existing `cbs.harness.seconds` property in its private
launcher, rather than the usual 7200. Main alone measured 5633 s, while
the restored bank proof's focused run measured 2438 s. The original named
command, all harness laws, FX wait and hard timing assertions stay intact;
no repository launcher or timing constant is edited. Current source is
135dd8462 (c33fa91ae's code plus finance proof notes); the final observer
must be regenerated from it and execute its new equality/bound guards.

For the interpretation, [W3C CSS Scroll Anchoring, section 2](https://www.w3.org/TR/css-scroll-anchoring-1/#description)
describes holding the visible anchor stable by adjusting the scroll offset.
That supports measuring words and anchors alongside the offset; it does
not settle this branch's result before those observations are obtained.

## Restart during final validation, 2026-12-11

The final135 full named run's startup verified its source, 48 isolated
observer classes and 3469 final model classes, with actual JDK 21.0.4,
required C:/ data and effective builder budget 10800 s. Native memory
admission was below 54%. It reproduced and rejected the original
m1555→1558 bank state to the digit, with no failure or exception observed.

Windows restarted at **01:30:07**, during the next native preparation.
The interrupted child, controller and launcher did not survive; there is
**no exit code or suite verdict**. Its 175 printed OK observations and
empty suite file are not a pass. Evidence is preserved under the helper's
`target/matched/final-lending/runs/R3b-R-final135-Lending-full-a1/reboot-incomplete-20261211-0130/`.
The old model PID had been reused by a system process after boot and was
left untouched. The completed main replay and the other named checks
precede the restart and retain their original evidence.

MemWatch's explicit recovery instruction authorised redoing the interrupted
work. The helper verified the same135 source is clean and prepares a fresh
a2 full named run with the same data, isolated observer and 10800-second
builder controller. No model or harness law changed during recovery.
An intervening workspace-routing network failure likewise made no source
change. The final full KeptCheck result remains owed.

Recovery **a2 passed the complete bank phase in the full named run** on
the same135 source. The retained `KPB1-completed.log` has 453 printed OK
rows, including 70 detailed KCP audit rows, with no failure or exception.
Both early candidates were rejected; native preparation again selected
m2700→2703. All 18 live closing fields match the replay, and the **new
`Arrays.equals` assertion explicitly passes**. Equity, weighted book,
paid capital, write-off, five native Retail subscriptions, remaining
household means and three-home/world scarcity reproduce the focused
proof's digits. All eight actual asks total 81,494,180.54494712; the native
bank-share control funds them, and every original issuer/panel/control law
passes. The run continues from main UI section 17; this completed bank
phase is not yet a full-harness verdict. Evidence is under the helper's
`target/matched/final-lending/runs/R3b-R-final135-Lending-full-a2/`.

## Final full replay: original scroll case still owed

Recovery a2 completed the **full original named KeptCheck** at source135
in **6845.6 s**, **8880 printed OK / 4 FAIL**, native exit 4, named exit 4.
All 328 detailed audits passed and no exception was observed. Compilation,
maps and Stale passed. All eight captured launcher/compiler/controller/
child processes ended and the helper returned the laptop JVM slot. This
is a completed red run, not a green verdict.

The restored bank phase passes, including the new replay/live equality law.
Lending also passes scroll/view/nodes 4/4 in both layouts on this path.
However, the original failed gate entered at **m7375, 2957 owners and
8905 households**; final135 enters at **m7377, 2753 owners and 8368
households**. Its panel offset stays 2740 and its wide offset clamps
1994→1934. No +62-pixel growth occurs. These are different native fixture
states; a passing final path does not explain or mend the original
m7380/2723→2785 failure. The original883 native prefix remains necessary.

The four actual final reds are Government Overview's picture (eight pixels
at both m2699 and m2712), Household Money's picture (470/554 pixels at
m5262/m5275), The Chain's picture (818/937 pixels at m6048/m6061), and the
registered **CKP1 Profit policyRow hover premise**. Structural signatures
match for the three pictures, and wrong-figure/recovery controls pass.
The existing source uses **SHADE_LEVELS 64 throughout**; parenthetical
numbers in the failure label count alike pictures, not shade tolerance.
Main reproduced Government and The Chain on its own native path, with
different draw counts/geometry; Household Money was absent from that
main run. Neither this nor matching signatures supplies the missing paint
mechanism. No antialiasing explanation or blanket exemption is assumed.

Full evidence, summaries, native model/draw/anchor/footer observations and
individual failure excerpts remain under the helper's final a2 directory.
The old sweep index names FS4/FS5 for KeptCheck; FS4 is shipped and FS5 is
absent from the current queue, so an eligible queued owner must be settled
from a traced cause. The helper is preparing a static capture plan using
the original883 prefix, retained original image pairs and paint/node
operands, with no extra render or altered assertion. No diagnostic JVM
starts before that plan is reviewed. This probe serves both the missing
original scroll fixture and the picture mechanisms, not a search for the
already known assertion lines.

## Original-snapshot observer approved

The original883 observer's compact diff and static inverse audit preserve
all 795 literal-label assertion sites, 942 check calls, original model
actions, FX dispatches and snapshot cadence. It binds the existing single
`alike` result and retains the original result counters. Only the three
identified picture pages retain their existing pixel arrays and bounded
FX-thread metadata. No extra render or layout is requested. A single worker
exports immutable data after the first original failed pixel decision;
the driver joins it after the original verdict. Capture limits and missing
Canvas, raster and effect operands are explicit, as is the possibility
that observation changes later timing. Native timing and heap laws remain.

Root reviewed the diff, metadata reads, queue admission, export and join
on 2026-12-11 and authorised one full original883 diagnostic. Fresh model
and isolated observer compilation must precede it; retained final135
classes cannot represent883. The run keeps the original native prefix,
including its five expected KPB failures, and records the actual Lending
entry, anchor and footer route without forcing the old +62-pixel outcome.
Preparation is under the helper's `target/matched/original883/`.

## Original883 full diagnostic completed

The full named original883 diagnostic completed on 2026-12-11 in
**4637.7 s**, with **8646 printed OK / 9 FAIL**, native exit 9,
AllChecks exit 1 and named exit 4. The five original bank failures remain,
alongside registered CKP1 Profit hover and the three picture failures.
All recorded launcher, controller, model and later-check processes ended;
the helper awaited their handles before returning the JVM slot.

Fresh compilation and startup verified 3469 model and 52 isolated observer
classes from exact883, with JDK 21.0.4, required data paths and native
memory admissions below 40%. Each picture family's failing months, pixel
counts and bounds reproduce final135 exactly: Government m2699/m2712,
8/8 pixels; Household m5262/m5275, 470/554; Chain m6048/m6061, 818/937.
Each family's first scheduled pair is byte-identical. All nine pairs
exported with hashes, no partial files, eviction or writer error, and zero
outstanding retained bytes at completion. Peak estimated retained capture
memory was about 43 MB. Every side's metadata reached its 524288-character
cap, at 263-284 nodes; omitted operands remain missing evidence.

Lending passes on this run, but enters at **m7377**, rather than the old
gate's **m7375**. The original m7380/2723-to-2785 failure remains
unexplained. No retry, forced match, blanket exemption or mend is inferred.
The helper continues offline image/source analysis and comparison of the
native prefix checkpoints, with no further model run authorised. Evidence:
`R3b-R-probe/target/matched/original883/runs/R3b-R-original883-LendingPixels-full-a1/`.

The static prefix comparison aligns 153 month checkpoints. The first 94
match through Household entry m5225. Section 84 then collects 76 occupied
cells on the laptop, against 74 in the gate: two additional OUT choices,
`ELDER_ALONE:ELITE` and `UNEMPLOYED:ON_EI`. The unchanged harness plays
one month per choice, causing 88 rather than 86 choices and the later
two-month shift. No wall-clock loop causes this difference. The gate lacks
the earlier cell counts needed to explain their different membership.

Original883 and final135 match on 160 aligned Lending observer events and
all 741 recorded numeric bitfields. This proves the mended source did not
change this laptop path; it does not reconstruct the older gate's anchors.
The picture crops localise all three failures to Sankey label pictograms,
whose affected SVG descendants fall beyond the metadata quota. ★ Root
chose a further capture prioritising those SVGs, their ancestors and
existing stored Sankey inputs before generic metadata, to establish the
missing paint state. No assertion, tolerance or model action is changed,
and no renderer, antialiasing or fixture exemption is inferred meanwhile.

Root reviewed and authorised the priority capture on 2026-12-11. It retains
the exact original observed hooks and native actions, raw-array admission,
hashing, writer and join protocol. Separate SVG, ancestor/clip and stored
input quotas precede the generic metadata, with a maximum 2621952
characters per side. Actual metadata bytes remain charged to the original
64 MiB per-pair and 96 MiB outstanding gates. Additional FX reads and
transient memory remain inside the native timing and heap laws. The fresh
isolated compilation and one full named diagnostic use a separate label;
the first run's source, classes and evidence remain preserved.

The focused original883 full diagnostic completed in **4714.2 s**, with
the same **8646 printed OK / 9 FAIL**, native exit 9, AllChecks exit 1 and
named exit 4. Startup verified the 58 isolated observer classes and all
3469 model classes; root independently checked that all five compiled
observer source hashes match the approved preparation. Compiler and model
admissions were below 40%. All recorded processes and handles ended.

All nine pairs exported, with no eviction, writer error or outstanding
retained bytes; peak estimated capture retention was 44,965,266 bytes.
All 18 priority frames fit their SVG, ancestor/clip, stored-input and
discovery quotas. Unsupported operands still need checking individually.
Government and Household reproduce the original printed months, counts
and bounds. Chain remains red but differs: 1185/1252 changed pixels against
the first capture's 818/937, with its left bound now 570 rather than 793.
This mismatch is retained, not forced into agreement. Exact raw hashes,
affected-node coverage and parameter/source comparisons remain the next
offline step; no further model run is authorised. Evidence is under
`R3b-R-probe/target/matched/original883-priority/runs/R3b-R-original883-PriorityPixels-full-a1/`.

## Remaining reds: rendering and scroll-law classes

The priority capture verifies every exported raw-image hash. Sixteen of
18 images are byte-identical to the first original883 diagnostic. Only
the retained Chain images at m6048 and m6061 differ; both fresh Chain
images, all Government and Household images, and all first-shot controls
match. All changed-pixel rectangles intersect captured SVG pictograms,
and every pixel exceeding the native 64-channel bound lies inside one.
The changed shares remain below .001; the channel law is what fails.

After identity normalisation, the captured SVG content, stroke, paint,
smooth flag, bounds, transforms, ancestors and clips have zero parameter
differences between kept and fresh. The expanded stored Sankey inputs
also match (1832 Government, 1430 Household and 4760 Chain leaf values).
This is equality of recorded operands only. Private raster/cache state,
resolved Region background/border/image paint and unsupported stored
objects, including `ChainPane.Paint.nodes`, remain missing. Observation
can affect later rendering history or timing. The changed retained Chain
images make that limitation concrete; no antialiasing or private-cache
cause is claimed.

★ Classify the three picture lines as a retained Sankey SVG pictogram
paint-variance class, and add member **SRP1** to the existing **UIW1**
combined brief. The original883 and final135 diagnostics reproduce all
three native failures at the same months and original pixel counts. Main's
full native replay independently fails Government and Chain through the
same shared component. The affected source route is `SankeyPane.tag` to
`Pieces.makeIcon`; the existing SVG is retained while a fresh page creates
one. No renderer or picture law is changed by these mends. This names a
latent rendering failure class under contract 5.3, not an exact native
paint mechanism. SRP1 must establish that remaining mechanism and mend it
while preserving both channel and changed-share bounds; it cannot turn
observed parameter equality into a weaker law. UIW1 is the open combined
interface-and-checks row, and the actual red satisfies the follow-up filter.

★ Name the old Lending line under existing **KAN1**, whose queued scope
explicitly owns `KeptCheck.scrollLost`, the pixel law at the foot and
`Kept.grownUnder`'s repeated marks. The original gate records +62 pixels
at the foot; current main and branch Lending paths pass. The two-month
prefix divergence and the matching 741 laptop bitfields are traced above.
The gate's original anchors and growth operands were not recorded, so its
exact cause remains unproved. This is a known foot/pixel-law class
assignment, not a claim that the old words stayed anchored, that +62 was
correct, or that Lending was mended. KAN1 retains its reality-based law
work and hard timing requirement; no tolerance is changed here.

The completed final-source KeptCheck remains **8880 OK / 4 FAIL**, native
and named exit 4. Its three picture lines print the identical full body,
`the kept page and the new page are the same picture at 3 months, to SHADE_LEVELS (1) FAIL`.
One exact-body UIW1 registry row names these three occurrences; the receipt
retains each page's heading and context. This is the registry's harness/body
scope, not a page-specific matcher. The fourth, Profit hover's missing policyRow premise, is already
registered under CKP1. The five bank failures are mended, not exempted.
The old gate's Lending line is named separately under KAN1 in case it
recurs. This classification does not retroactively turn the recorded run
into an observed exit 3. The provisional ship goes back for the required
stranger review, followed by a fresh ALL dry run on the orchestrator's go.
That dry run must also compare the eight default CSVs for the whole-offer
loan-package mend; no claim that its trace is unchanged is made yet.

The helper's final static receipt verifies all seven renderer blobs
(`SankeyPane`, `Pieces`, `GovernmentScreen`, `PeopleScreen`, `ChainPane`,
`Kept`, `Icons`) identical across original883, final135, main3003617b8,
ad7c669fc and f8bf3cd03. The last two main updates are queue/manual
documentation only, merged here without changing the final Java source.
Every over-64 pixel centre is covered on both sides: Government 4/4 in
each failed pair; Household 58/58 then 54/54; Chain 4/4 then 29/29.
The exact labels, node coordinates, colours and source pins are in the
priority run's `static-source-scope/`. The final 97-file, 212331823-byte
evidence manifest has SHA-256
`8e0e4789f4f3f0010dbae075366a8ce293d57fa48ebc55ec0cfac33a0986c823`.
The helper completed quiescent with no owned job left. Its recommendation
allows this observed known-class assignment under UIW1, with root owning
the classification and every missing-state limitation above.

## Mends ready for the delta review, 2026-12-11

Root rejudged a byte-identical **copy** of the completed final135 a2
AllChecks suite through the repository's common `KnownReds` source-mode
judge, using main's gate record plus `tools/known-reds.sh`'s combined
registry and this provisional ship file. The common rejudge flag ignores
the old tags; no approval override is used. The classified judgment is
**exit 3**, `known red only - 1 harnesses`. The native run remains exit 4.
The initial judgment before the new rows identifies exactly the three
identical picture bodies, with their exit and tally. CKP1 was already
registered. The old Lending line is not present on this final laptop path.

Evidence is in root's `target/R3b-R-kept-rejudge/{initial,classified}/`.
The retained original and both copies have SHA-256
`F96EEF06B02A5BAD6C94BD7C15F356BEC1D0809A04B0FE6479EF95B9456BC427`;
the original is checked again after judgment. Classified judge PID 24348
started immediately after a native **53.4409720807897%** committed-memory
sample on JDK 21.0.4, with both required C:/ data properties. Its handle
was captured, exit 3 awaited and its absence confirmed. No model was run.
Root also verified the helper's final manifest hash independently.

The final Java source is identical to checked source135 after merging
main's queue and ME2 documentation updates (root merge 93a3532fe, main
f8bf3cd03). The final named results are PackageCheck **372 OK / 0 FAIL**
(108 s), FinancesPanelCheck **1231 / 0** (234 s), SectorPictureCheck
**220 / 0** (807.9 s), and full KeptCheck **8880 / 4** (6845.6 s), now
classified as known reds only. The final-source fast check passed in
101 s, with compile, maps, Stale (0 firm, 258 soft) and tree green.

`sh tools/pick.sh origin/main HEAD` selects **ALL 319 harnesses**, because
Game has 271 readers. Its review floor says money in `ui/FundScreen`.
The delta also needs money review of `LoanPackage`'s whole paid offer;
the fixture's save work is scratch slot 10 only, with no saved-field or
format change. Its FX preparation retains the native 600-second guard;
there is no new production thread. The original failed ALL run is not
reusable. The marker stays provisional for the stranger's delta review
and a fresh ALL dry run on the orchestrator's go.

`cbs-gate-R3b-R-Ig60r7Sy` (71fd07dfb / f8bf3cd03, ALL green, 2446 s): month +4.3% (25.41/24.36 yardsticks) is consistent with the larger played path (+14.3% endpoint people, 4.61× home-market cohorts; earlier paired CSVs: +6.97% m2000–2399 mean people, +19.81% homes); reserve-only CPU cost is not isolated, and fresh eight-CSV equality remains unverified because the kept copy contains no CSVs.

## For the manual

Business Services keeps the remaining stake for its labs' unfinished research
beside its operating cushion before it buys back shares. This is derived
from the labs and current research opportunities, not a new player control.
The spare-money part of its displayed share valuation excludes that same
committed stake.
The protection is checked again whenever a resting buyback bid fills, so
new lab commitments and other spending cannot make an earlier bid spend it.
The Sector and Fund fair-value explanations name the retained stake.
When an order pays the whole cost of a loan-package offer, the fund receives
that whole offer; no face is left for abroad by converting its cost back.
