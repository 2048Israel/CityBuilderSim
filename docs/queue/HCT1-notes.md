# HCT1 — the served order of the homes turns on no money unit

Builder: Codex (GPT-6.1-Sol), `batch/HCT1`, based on main `3f045f47b`
(0.9.247). Requirement: HCT1's queue row and the orchestrator's complete brief;
MKR2 notes D2/D3 and HO1's first dry run/counterfactual are the prior findings.

## Successful retained dry run, December3 20:34

**Gate and caller exit0; suite exit3, recorded reds only.** The orchestrator's
new go is mail `20261203-194440-046-orchestrator-3cbe`, after REV-HCT1's
delta **SHIP** at `02e884977` (mail
`20261203-190507-886-orchestrator-2ac8`). A fresh fetch still has main
`9af2fa2ff` (0.9.269), so no merge or model change is made before this run.

The retained run is
**`/home/jerus/cbs/runs/cbs-gate-HCT1-aJyh8ZUy`**, copied completely to
**`C:/Users/Jerus/AppData/Local/Temp/cbs-gate-HCT1-aJyh8ZUy`**.
Its exact two commits are branch
`02e8849770845eaa3637e88e46cf0cd12997f598` and main
`9af2fa2ff0296f24fb9aeeaca4f6e747567b7474`; the helper independently
verifies both markers. `checks.complete` is present and `unnamed.txt` is
empty. Compile10s; the check suite finishes in2679s. Gate exit0 is logged
at2026-12-04 00:34:16 UTC (December3 20:34 local), then the caller exits0
after the complete copy. Publisher reports three Queued rows prepared,
HCT1's Queued row removed, and the dry tree restored; no publication occurs.

The helper's final audit counts **284 harnesses:269 pass,15 recorded
failures, no NEW red**. HousingChoiceCheck passes2931 assertions, including
2632 native and51 strict phase controls; HousingMarket, HomeMarket,
SaveFile and Parking each have0 failures. All twelve required denomination
gaps match the final named-run table below, within the unchanged1e-9/1e-12
bounds. The eight decade failures retain exactly the recorded figures.
The real month2 acceptance `.0650053797418411`, native save/load and paired
months3–5 continuation all pass; owner-bill comparisons remain0 while actual
landlord receipts are nonzero. No native rare dust-boundary hit is claimed.
Maps regenerate, and Stale reports0 firm/227 soft. The copy includes the
checksum manifest, stages and all logs. The helper finishes with no process
or runtime of its own left running.

The exact command remains `sh tools/gate.sh HCT1 --dry-run`, under a
7200-second background Bash timeout, with no laptop Java/javac/Maven
fallback. Native committed memory at launch is82.19%; no local JVM starts.
Owner PID16632/Bash575465 and exec68968 finish and are reaped. The bounded
`tools/wait.sh --line` snapshots observe the actual gate-exit line while
keeping waits short. Caller/owner are `target/HCT1-dry.txt` and
`target/HCT1-dry-owner.txt`; the preceding failed run's caller/owner were
archived before this launch as `target/HCT1-dry-v1-caller.txt` and
`target/HCT1-dry-v1-owner.txt`, alongside its already retained full copy.

The suite names only these recorded-red harnesses: AutoBuildCheck,
DeathRecordCheck, DenominationCheck, GroundSkipCheck, HousingDoorCheck,
KeptCheck, MonetaryCheck, MoneyPagesCheck, OilCheck, OrderDoorCheck,
PlanCheck, PowerPlanCheck, RailDrawCheck, RoadCheck and SankeyCheck.
No new waiver, source or check change is taken during this run. The twelve
required HCT1 denomination rows are green at their unchanged bounds;
the eight decade lines remain strictly asserted under HCT2 with the
residual cause unlocated. KFS1, UX22, FS11 and RTS1 retain their explicit
earlier dispositions, not exemptions for an HCT1-caused defect.

After this successful run only the notes and ship file change. The
`gate-run` comment is the ship file's **first line**, and the known-reds
validator exits0. The provisional marker is removed last in its own commit,
then checked absent on origin before the ready mail and workflow state.
No code, generated map, save format or ensemble is changed after this run.

## Earlier dry run and reopened proof, December3 evening

### Final reopened-mend verdict, December3 18:56

**Final box verdict obtained on source `4054e441b`, main `9af2fa2ff`.**
The repaired HousingChoiceCheck passes **2931 assertions**, including
**2632 native and51 strict phase controls**, with no failure. The current
production HousingMarket still hashes
`ceb14181c09b64e1b966e66413eb2682fd90dfeb452f156664079fbce259bc9e`;
this reopening changes the harness, not the accepted production repair.
The harness hashes
`97e515d809ab6c86969970b87059751e409d7e52b4ddf5cbed06204452d1d114`.

| Native month | House standing / sites | Offered stock / funded occupied doors | Census | Sponsored | Landlord receipts |
|---|---|---|---:|---:|---:|
| 2 | 5 / 7 | 5 / 5 | 8.74475464898366 | 3.744754648983659 | .282272730051097 |
| 3 | 5 / 27 | 5 / 5 | 9.054259422846417 | 4.054259422846417 | .2887954137052214 |
| 4 | 16 / 16 | 16 / 12.838283240160171 | 17.15637601091388 | 4.318092770753708 | .7601896025772052 |
| 5 | 24 / 16 | 24 / 18.51352346693995 | 24.76721968701217 | 6.253696220072218 | 1.0742782870295389 |

Month2 accepts `.0650053797418411` into
`SHARED_ADULTS:UNSKILLED`, targetCount0, sponsored exactlyq, physicalq/2,
bill/full/half0. Month3 has a new empty-target transfer
`.04376294671077367`; months4/5 have no current sharing. Transfer controls
execute on live and loaded month2 and month3, four sets. Eight snapshots
check all32 catalogue classes; native market/title/home-position parity
holds immediately and after each of months3–5. Seven played-state audit sets
pass and every post-audit drift is exactly0. Unit identities miss by at most
2ULP (3.5527136788005e-15); monetary identities by at most
2.77555756156289e-17, within the unchanged model bounds. All423 owner-cell
bill comparisons and aggregate owner bills are0: they do **not** establish
nonzero owner-billing coverage. Actual landlord contracts/receipts and new
sponsored transfers are nonzero and checked.

**Old-model mutation is red.** An isolated detached worktree
`hct1-mut269` starts at the same `4054e441b`, replacing only HousingMarket
with the exact `7f6f596b3` blob (SHA-256
`ddac57a2ffc2deb127c30bcd3e783187ffa7021086ba43c1e29ff65b15466436`).
The harness hash is identical. It fails exactly21 phase assertions:
12/16 original (six in each order),9/35 additional;2910 assertions pass.
Every native2632 control passes on that old model too. This is the accepted
combined proof: the exact phase controls demonstrate the original debit,
funding, census and save-reconciliation defect, while the native town proves
production sharing, native load and subsequent clearing. It does **not**
claim the rare below-boundary case was reached natively. The old phase save
guard still reports **Saved housing contracts do not reconcile to occupancy**.

Mutation caller4, compile141s, maps/Stale0 firm/227 soft, owner39072 /
Bash555097, exec26811 finished/reaped. The first wrapper attempt exits before
any JVM because the new checkout lacks `target`; creating that owned output
directory fixes the launcher, not the test. The successful wrapper initially
reports80.45% and retains its native80% start guard. Frozen old-model evidence
is `target/HCT1-native269-old7f-v1-kept`; full caller remains in that isolated
worktree's `target/HCT1-native269-old7f-v1.txt`. No mutant is put on the batch
branch. The worktree checkout itself finishes/reaps before its hash is used.

At18:30 the orchestrator grants45 minutes for named box checks; reservation
starts18:31:16. Repaired HousingChoice runs first on the box after the already
started mutation ends. Final named callers, all on the box:

| Named call | Caller | Result |
|---|---:|---|
| HousingChoiceCheck | 0 | 2931 pass, including2632 native and51 phase |
| DenominationCheck | 3 | only the eight inherited HCT2 decade lines |
| HousingMarketCheck | 0 | 1816 ok assertions |
| HomeMarketCheck | 0 | 1599 checks |
| SaveFileCheck | 0 | all pass |
| ParkingCheck | 0 | all pass |
| TimingCheck | 0 | TimingCheck and KeptTimingCheck pass; display actually starts |

The final box twelve required denomination gaps match the table below,
including second-year `[3e-16,2e-16,1e-16,6e-16,4e-16]` at1e-9,
year-turned `[7.2e-16,0,7.2e-16]` and moved-price
`[1.5e-15,0,1.1e-15,0]` at1e-12. All twelve are green. All eight decade
rows remain red at the recorded current figures; no further row is retired.

Every named caller regenerates maps and reports Stale0 firm/227 soft.
Evidence is `target/HCT1-native269-box-kept/<Harness>` and
`target/HCT1-native269-box-<Harness>.txt`. HCC owner12672, exec64380,
finishes/reaps0; neighbors controller34056, outer44612, exec46327,
finishes/reaps3, with each child PID retained by its wrapper. The original
HCC box call has no original run manifest: provenance is its caller/owner
logs, clean source at launch and gatebox temp `check-HCT1.weJifh`. Neighbor
`controller-run.json` files are our post-call records, not original box
manifests. The source-only helper verifies the captured results and states
these limitations. No extra runtime is started by the helper.

Reservation is released18:51:19 and the orchestrator is mailed immediately
(`20261203-185119-135-HCT1-a7c1`), returning the heavy slot to MED2.
The final **`--fast` exits0**, compile11s, maps/Stale0 firm/227 soft,
native precheck78.15% (wrapper77.68%), owner25820/Bash561285,
exec64757 finished/reaped; `target/HCT1-native269-final-fast.txt`.
Every temporary admission/routing edit is restored. A fresh fetch still has
main `9af2fa2ff`; the pick is **54/297**,37 changed files,29 outside a
harness, review line **not needed - no money, saves or threading in the diff**.
That mechanical line does not replace the ordered stranger's delta review.
The provisional marker stays; the failed old dry run is not reused as green.
Next is **mends**, delta SHIP, then a newly authorized dry run and gate.

### Reopened native proof: cause the first clearing, continue through month five

★ Follow actual construction, not the old month-four pin. The diagnostic
proves the old40-House program completes10/10/19 houses in absolute
months2/3/4, with30/30/21 sites, and no current sharing in any of those
clearings. Thus the reopening's quoted twelve-house count is an old premise,
not this source's result. The model's completed stock really changed; no
physical, funding or persistence law is relaxed to hide it.

The first attempted program caps the paid House order at12, keeping the
three stores/two farms and the same three bootstrap months. Actual
completed/standing/sites are5/5/7,5/5/7,10/10/2 in months2/3/4.
Standing+sites always equals12: AutoBuilder adds no House order, and its
remit excludes housing. This program causes current new sharing in month2
(.0650053797418411 groups) and month3 (.04376294671077367), both with an
initially empty target; month4 has no sharing once its extra houses complete.
The three old checkpoint controls still fail. This is measured production
behavior, not an inferred recovery or a chosen quiet seed/month.

★ Put acceptance and native save at this program's first actual clearing,
month2, hard-asserting **five paid completed/standing houses plus seven real
sites**. Keep every current five-person transfer, empty-target, exact
acceptance/sponsorship, stock/funding/census/bill and native load assertion.
Keep the additional20 paid House orders on both live and loaded cities.
Then continue both through months3,4,5, with all existing book, audits,
bit-preservation, per-cell bills, aggregate bills and bill-closure controls
at every month. Original total live coverage remains four production months;
loaded continuation expands from one to three. No old physical/money/save
law is weakened, and no market, lease, household or result is injected.
No cancellation path is introduced merely to hold an obsolete calendar pin.

The accepted source-only helper proposal and builder's diff review produce
only a HousingChoiceCheck fixture change; production remains unchanged.
The first-clearing laptop named run **exits0**, compile85s, maps regenerated,
Stale0 firm/227 soft, native admission77.23%. Owner PID12692/Bash553181
finishes and is reaped (exec19783). Frozen evidence:
`target/HCT1-native269-first-clearing-v1-kept`, caller
`target/HCT1-native269-first-clearing-v1.txt`. Old-model mutation, fast and
the required final box verdict remain pending at this checkpoint; no mends
or readiness claim is made from a laptop-only result.

The preceding laptop diagnostics are also frozen:
`target/HCT1-native269-here-diag-v1-kept` (original40 order, caller4,
compile76s, owner19508/Bash549120, exec3735 reaped) and
`target/HCT1-native269-cap12-v1-kept` (three-month cap12 trial, caller4,
compile161s, owner23328/Bash550493, exec73444 reaped). Both keep maps/Stale
green and all three native failures visible. Temporary admission edits are
restored after each run. A native80.95% reading starts no new JVM.
At18:03 the orchestrator explicitly allows these serial laptop named
diagnostics under native80% while MED2 uses the box, but requires the final
mends verdict on the box after that80 (mail
`20261203-180347-091-orchestrator-7e83`).

**18:03 diagnostic checkpoint:** the reopened fixture has logging only:
actual absolute/elapsed month, completed/standing House/sites, physical and
funded stock, census/sponsorship/receipts, current sharing list and accepted
target contracts. No program, timing, phase, assertion or production change.
An HCT1 twenty-minute check reservation is taken at17:59, and the named
diagnostic compiles in81s with maps regenerated and Stale0 firm/227 soft.
The router then refuses the box because MED2's ensemble has begun and offers
the laptop at74% committed. The box-only wrapper declines that fallback:
**HousingChoiceCheck does not run**, caller1. No stale checks log is treated
as new native data. Owner PID11384/Bash547917 finishes and is reaped
(exec92382); temporary short-check routing is restored, reservation released
at18:02:58, native memory74.83%. Log
`target/HCT1-native269-diag-v1.txt`, owner file beside it. The source helper
ends without semantic edits. Mail `20261203-180318-843-HCT1-35b3` reports
the routing block, recommending one named laptop check under native80%
or waiting for the box, because the reopening specifically requires the box.
No heavy guard is bypassed and no other session's job is stopped.

**STOPPED, then reopened for an owning-harness mend.** The full dry run
ends17:51 local, caller/gate1, batch-check4. It runs284 harnesses in2659s
(268 pass,16 fail); compile10s, maps regenerated, Stale0 firm/227 soft.
Both exact commits are source `875d983fe413e04fc22a752f28a06c7323d783ee`
and main `9af2fa2ff0296f24fb9aeeaca4f6e747567b7474`. The kept run is
`/home/jerus/cbs/runs/cbs-gate-HCT1-YpSBgsT5`, complete local copy
`C:/Users/Jerus/AppData/Local/Temp/cbs-gate-HCT1-YpSBgsT5`.
`checks.complete` is present. Client PID31232/Bash526344 finish and are
reaped (exec43805); caller log `target/HCT1-dry.txt`, owners
`target/HCT1-dry-owner.txt`. A new native reading is76.28%, with no new JVM.

The saved suite is copied into this worktree's
`target/checks/HCT1-dry-judge/suite.txt`; the kept folder is never edited.
With all dispositions below, `CBS_REJUDGE=1` and the validated combined
registry, saved-log judging still exits4 with **only HousingChoiceCheck's
three assertions**, plus its exit/summary lines, NEW. Evidence:
`target/HCT1-dry-judge.txt`. Nothing in that judge starts a JVM.
This is not a green run or a reusable successful gate; no gate-run comment
is put in the ship file and the provisional marker remains.

Mandatory owner results from `checks/times.tsv`: HousingMarket0,
HomeMarket0 (1599 checks), SaveFile0, Parking0, Denomination1 (eight
inherited decade lines), HousingChoice1. HousingChoice's exact phase controls
pass16/16 and35/35. Native controls pass1940/1943, failing:

- the month-four twelve-completed-house/twenty-eight-site count;
- current recorded five-person sharing;
- new shared-target acceptance, with **groups0**.

The failed boolean does not print actual stock counts. Native book figures
are census19.66315671969283, sponsored4.6422448977999125 and landlord
receipts.8367872853724513; its current sharing list is empty. Native
save/load/next-month parity and audits pass, but cannot stand in for that
missing acceptance cause. With no new target cells, fewer dependent native
assertions run than the earlier2023-control fixture; this is an owning
proof failure, not an exemption. The source-only helper reports the actual
figures and limits rather than inferring unlogged construction counts.

The twelve required denomination controls are all green in
`DenominationCheck.log:1216–1246`:

| Controls, in listed order | Actual gaps | Unchanged bound |
|---|---|---|
| Second-year output, annual output, rent, FX, bank | 3e-16, 2e-16, 1e-16, 6e-16, 4e-16 | 1e-9 each |
| Year-turned card money, tonnes, lanes | 7.2e-16, 0, 7.2e-16 | 1e-12 each |
| Moved-price card money, tonnes, lanes, floor | 1.5e-15, 0, 1.1e-15, 0 | 1e-12 each |

RTS1's current original floor effect is.602280pp against unchanged1pp;
pooled16 floor effect1.256716pp passes, observed pooled effect−1.285256pp
(`MonetaryCheck.log:223,1698`). The earlier.568497/1.213 figures below
remain historical, not current-run readings.

At17:53 the orchestrator explicitly **reopens HCT1** in mail
`20261203-175321-732-orchestrator-4257`, overriding the post-dry notes/ship
restriction for a native-fixture mend. Cause real sharing through the
current game's construction paths; log actual stock counts and current
sharing; keep native stock/funding/census/bills, scratch save/load/next
month, exact phase controls and old-model mutation hard. No native failure
may be filed as known. Named checks use a reserved box check slot while
MED2's80 takes the heavy slot. Push the dispositions with the mend, then
mail **mends**, obtain the delta review, and take a new authorized dry run.
The completed80's production model remains unchanged so far. No source edit
has been made as of this failed-run checkpoint.

At17:02 the orchestrator gives the box go and requires the dry run before
ready, retaining the explicit scheduling exception for the non-ALL pick.
UX16 main0.9.269 `9af2fa2ff` is merged at `648cdc3a1`. The four HCT1
housing/denomination sources remain unchanged; Java has no merge conflict.
Five conflicts are generated indexes only, kept at branch versions for the
publisher's authoritative regeneration in the box run. The actual pick stays
**54/297**, with the same mechanical review line as above. Main's published
UX16 finding says its trace does not move, so the completed model ensemble
against0.9.267 stands; no second80 is run. Native committed memory is84.98%
on this return, and no local JVM starts. The private dry launcher refuses a
local Java, javac or Maven fallback and gives the box call a7200-second
timeout. Its owner, exact two commits, retained directory and final verdict
will be recorded after it ends. The provisional marker remains in place.

### KFS1: the dry run's three Kept findings

At17:27 the orchestrator assigns **KFS1** in mail
`20261203-172710-200-orchestrator-8a1e`: these are main's latent faults exposed
by this batch's moved played city, and UX16's gate on `9af2fa2ff` passes the
same Kept assertions. ★ Carry exactly these named findings under the new
queued owner, with every assertion hard; change no model or harness after
the dry run. FS4/FS5 and KBQ1/KPZ1 have shipped and are not used as owners.
The current study's Kept mapping to FS4/FS5 is historical, not an exemption.

The read-only helper traces run `cbs-gate-HCT1-YpSBgsT5`:

- `KeptCheck.log:2076`, **bond3505's book, its levels opened adds to the
  page**, fails344 lines to317. Both adjacent fresh-page equalities pass.
  `KeptCheck:4861` supplies `Choice(...,true)` without a baseline;
  `pageReshapedCaused:1773–1809` then borrows a prior month's size for the
  next month's opened book. This played city changes that book's line
  count (the next bond3506 comparison is289 to317). The current month's
  closed size is unlogged, so this is no proof that opening itself shrinks
  the page. KFS1 must cause the same-month premise, not lower the growth law.
- `KeptCheck.log:5622`, **a door to the debt card: the redraw and the next
  equal a page built new**, and `:5644`, the same **forces card** assertion,
  fail signature lines168/170: kept lights **own**, fresh lights **left**.
  These are automatic pane-history chips: their rule uses CONTROL
  `#1a2839`, not explicit-selection ACCENT_FILL `#2f6fa8`. `TimeChart:1563–1587`
  retains `apartKeys`, while initialization at1595–1596 starts empty;
  `ChartModel:73–76,887–895` deliberately splits at1/3 and rejoins at.4.
  `KeptBench.showFresh:1663–1675` constructs an empty pool without replaying
  that history. The moved city changes the chart series seen by this path;
  a retained pane can differ from a new pool within that hysteresis band.
  The actual ratio is unlogged, so no numeric crossing is claimed. KFS1
  must make fresh reproduce the choice or state the correct retained law,
  preserving its strict assertions.

The helper verifies exact main/source blob equality for KeptCheck
`b01c9bd6`, TimeChart `4f8b1950`, ChartModel `4c6e79cd`, TradeScreen
`fe461d8d` and KeptBench `65f3d5a`; HCT1's diff has no UI code. These are
findings of the kept run, not results of a new main rerun. All new source
diagnosis and log reading are delegated; the builder retains the named
disposition, notes, diff and commits.

### UX22: the four Partners clipping findings

At17:28 the orchestrator assigns the four new MoneyPages findings to
**UX22**, already queued/in flight, in mail
`20261203-172805-170-orchestrator-94b6`. ★ Name the exact four lines in
the ship file; keep the clipping assertions hard and make no UI change in
HCT1. KNC1's unchanged-node finding is a different class and is not used.

`MoneyPagesCheck.log:500,514,516` fail **...its currency on a peg, a month
on, trade/Partners wide**, **trade/Partners/year wide** and
**trade/Partners/all wide**, each **nothing past its side, cut short or over
other words**. Each observes one `$376,361,067,238` rendered as
`$376,361,...`. Line581, **...and in a band, trade/Partners/year wide**,
with the same law, observes one `$601,602,999,970` as `$601,602,...`.
The harness finishes with exactly four failures at line1255.

These are real layout findings of a caused large-figure fixture:
`MoneyPagesCheck:253–275` scales existing stacks10,000x, plays every page
and month, then pegs and plays a month. HCT1's moved city presents these
larger trade figures to `PartnersPage:198–225`, whose sold/bought columns
are fixed84px by `Pieces.grid:329–337`. Its nonwrapping `gridCell:374–381`
has no fitting/width protection. The log proves the truncation but does
not identify the exact nation or figure cell, so none is invented here.
The helper verifies main/source-identical PartnersPage `c89a1a9d`,
MoneyPagesCheck `dc70ebe1` and TradeScreen `fe461d8d`. The orchestrator
classifies these as main's latent layout fault within UX22's Partners
redraw scope. There is no new main run, source repair, fixture movement
or weakened layout law in this batch.

### KFS1(c): cause both Sankey balance signs

At17:47 the orchestrator assigns the one new Sankey fixture line to
**KFS1**, widening that queued row rather than UX22's trailer-page work
(mail `20261203-174713-425-orchestrator-a89c`). The stable key is
**the young town ran months with a deficit and months with a surplus,
each its side's closing band (**; the current count suffix is6 and0.
★ Carry that exact premise with the explicit owner, retaining every closing
band, width and conservation law. A young town's surplus within24 months
is not made a model duty; KFS1 must cause each sign with a fixture.

The source-only helper verifies main/source-identical SankeyCheck blob
`aedb909c`. Source283–309 takes `LongPlaytest.probeTodayCity`, plays24
more months and counts `ForeignAccounts.balance()` below−CENT or aboveCENT;
it never causes a surplus. `SankeyCheck.log:29–39` records months20–44,
6 deficit/0 surplus,156 Sankeys and150 sector-months. The refused, foot,
getter, band, scale and tone assertions pass. Later model/UI closure checks
also pass, including the millions city of2,530,915 people at month47.
Exactly one assertion fails. Actual monthly balances are unlogged, so no
mechanism or specific missing-surplus month is inferred. There is no
new run, check weakening or model change.

### HCT2: current-main comparison, eight inherited decade lines

The new dry run completes DenominationCheck with all twelve required
world-city lines green, but eight decade lines red. These are materially
different from the older main256 magnitudes below. The source-only helper
reads the actual main269 evidence rather than rerunning main: UX16 publishes
`9af2fa2ff` by reusing `/home/jerus/cbs/runs/cbs-gate-UX16-hBmf1Qzo`
(publish wrapper ending `452iosgC`, `ship.log` confirms reuse and publication).
Its `DenominationCheck.log:216–227` already fails population and the same
seven money lines. HCT1's is the new `cbs-gate-HCT1-YpSBgsT5` log.

| Decade line | Actual main269 saved run | HCT1 on main269 | Unchanged law |
|---|---:|---:|---|
| People, plain / redenominated | 8,451 / 8,452 | 8,892 / 8,889 | equal to the person |
| Output gap | .0151 | .00609 | 1e-9 |
| Annual output gap | .00200 | .0188 | 1e-9 |
| Rent gap | .00504 | 5.79e-5 | 1e-9 |
| Price-level gap | .0329 | .000114 | 1e-9 |
| Currency gap | .000432 | .00143 | 1e-9 |
| Treasury gap | .000267 | .00155 | 1e-9 |
| Bank gap | .00355 | .0136 | 1e-9 |

None is green to retire. Four money gaps are smaller and three larger;
neither that comparison nor the population's one-versus-three difference
locates a mechanism. `sameCity:117–119` uses exact integer population
equality. Current month/year population checkpoints pass, then the fixture
steps88 further native months before its failed endpoint; it plays120 months
before reform and1+11+88 afterwards (`DenominationCheck:197–264,543–596`).
`denom.trace` is off. There is no current first-divergence month/state in this
run; the older MKR2/emergency split traces later in these notes are historical
and cannot establish this source's cause. **HCT2's residual cause remains
unlocated.** No same-cause proof or changed money/population law is claimed.

At17:43 the orchestrator explicitly assigns **all eight** to HCT2 in mail
`20261203-174344-467-orchestrator-d3d0`, confirming the people failure is
inherited on actual main. ★ Extend the queued row's original seven-line
brief to include the exact people line, retain that unlocated-cause caveat,
and re-file all eight with today's date and the two sets of figures. This
is ownership for tracing the remaining equality law, not a waiver of any
HCT1-caused new defect. The ship file has no row owned by HCT1. Its twelve
green world-city findings are to retire through the gate's green-line veto;
they are not carried as exemptions. Only notes and the ship file change.

### FS11: the recovery fixture, with orphan laws still hard

At17:38 report the next new line to the orchestrator, mail
`20261203-173802-007-HCT1-40e5`: **DeathRecordCheck, fixture: the wave is
over within the two years: after its widest, a month with no more out of
work than its twin has**. The queued sweep **FS11** owns this harness
(`docs/studies/flaky-suite/by-harness.md:146`, current queue row60).
★ Apply the brief's moved-played-city fixture rule with that live owner,
not a shipped batch; preserve every orphan/placement and recovery assertion.

The helper verifies main/source-identical DeathRecordCheck blob `df23a4a6`.
`layoffsBesideTwin:69–155` starts identical independently played60-month
towns, permanently retires all six Industrial Bakeries in only one twin,
funds both unemployed cohorts with `keepHoused`, and observes24 months.
It neither reopens those mills nor causes replacement jobs. The search at
135–153 requires a nonpositive unemployment excess *after* the widest
observed excess. Actual closed/open unemployment crosses earlier (month10
254/301, month12 274/377), then reaches its widest at month13,375/223
(+152), and ends month24 at385/350 (+35), without a later crossing.
The printed **over month25** is search exhaustion, not a measured recovery.
This demonstrates the missing caused-recovery premise; it does not prove
why HCT1 changes that hiring path or that a real permanent closure must
recover after its global maximum within an arbitrary two-year window.
No real-world law is replaced, no gap is dismissed as noise, and no fixture
is moved to make it green. FS11 must cause and state the recovery premise.

The strict orphan controls pass: nobody evicted0, greatest same-month orphan
excess.378 (<1), and all returned/arrived children placed386.5/246.3.
Evidence is the kept `DeathRecordCheck.log:41–54`, failed line48, and the
bounded source windows above. No new run or model change is made.

## Completed ensemble, December3 afternoon

**PASS:** the authorized eighty runs finish on the box, source
`20d3ee635aa457c1a3dca14da28d6248b496269d` over main
`638be585e9fb76d447e7d3561616c48e85ed7e8e`. The comparison is
`docs/ensemble/0.9.267.md` (SW3 snapshot `130614d1d`), not the older
HO1 or WM2 baselines. The new artifact is `docs/ensemble/HCT1.md`.
All eighty runs are DONE, with no missing or short run, seeds0–15 once per
policy, and all64 pre-switch twins paired. The policy endpoints are
AUTO2/SLACK/HOT/SHOCK/HIGH months2400/2040/402/840/720. Every policy has
zero failed money-audit months, zero unread audit months and zero of sixteen
LongPlaytest findings: **M1/F1 pass10/10**, as on the baseline. Overall
criteria are **22/26**, no vacuous and one retired, beside baseline23/25,
one vacuous and one retired. These denominators exclude vacuous/retired rows.

| Policy | Final population median | Baseline median | Ratio | T2 |
|---|---:|---:|---:|---|
| AUTO2 | 6,375,831.5 | 6,639,468 | .960293 | PASS |
| ZERO_SLACK | 4,127,647.5 | 4,330,546.5 | .953147 | PASS |
| ZERO_HOT | 10,479.5 | 12,122.5 | .864467 | PASS |
| SHOCK | 100,662.5 | 108,063 | .931517 | PASS |
| HIGH | 44,879 | 51,045.5 | .879196 | PASS |

T1 still reaches40,000 in16/16: median month657 [598–1815], beside
baseline642 [508–747]. The three informational PASS-to-FAIL changes are
recorded without changing their laws: AUTO2 A1 inflation2.93% [1.90–3.47],
eleven of sixteen in band, beside2.85% [2.29–3.32], twelve in band; AUTO2
A3 deflation spell median0 [0–12] months, beside0 [0–4], while final/peak
population is99.13% [96.50–100] beside99.64% [93.70–100]; HIGH R2
unemployment excess+.20pp [−.13–4.49], beside+.52pp [−2.94–5.71].
A2 remains FAIL (inflation spell19 [12–34] months, beside21 [13–28]).
H2 changes VACUOUS-to-PASS (−.65%, fourteen of sixteen below the earlier
excess); K2 changes FAIL-to-PASS (2.47% inflation, −.22pp over its twin).

★ Read these beside the thirteen-main history and **Reading a lag** before
looking for a mechanism. Every population median ratio above is within1.5x;
there is no greater-than2x lag requiring the same-block32-seed control.
A1 is one fewer seed in band; A3's twelve-month maximum is not a tripling
of its zero median or a population collapse; R2 is a .32pp median change,
not a factor applied to population. No control, seed-picked switch or
mechanism attribution is justified by these scores. The source-only helper
`HCT1-ensread` independently verifies the score, provenance, five policies,
completion and history, and finishes before publication.

The snapshot is2026-12-03T19:19Z on gatebox, OpenJDK21.0.13 LTS
(2026-10-20), naming `/home/jerus/cbs/main/data/earth-2.bin` and
`world-1.bin`, as does the baseline. Eight cities run at once,29.7min elapsed,
234.5 city-minutes; caller exit0. Kept local artifacts are
`target/ensemble/HCT1/{baseline.md,score.md,summary.json,snapshot.txt,progress.txt}`
and the CSVs/logs/times; box artifacts are
`/home/jerus/cbs/tools/20d3ee635aa457c1a3dca14da28d6248b496269d/target/ensemble/HCT1`.
Caller log `target/HCT1-ensemble.txt`; owner PID45212 and Bash488940/488952
are finished and reaped. No local JVM starts at the91.20% launch reading.
The read-only helper is admitted at84.59%, below the standing85% limit;
the private80% limit for actual JVMs remains unchanged. At15:56 the
orchestrator gives UX16's dry run the box first, then HCT1's dry run and gate.
No HCT1 check or control runs beside it.

The baseline/records land at `577ac309a`; adding the artifact changes the pick
from53 to **54/295** by adding EnsembleCheck, not ALL. The review line is
`review not needed - no money, saves or threading in the diff`; this mechanical
line does not replace REV-HCT1's completed source review. The provisional
marker remains. ★ Follow the orchestrator's explicit15:56 instruction to
request the reserved dry run after UX16 even though this pick is not ALL;
the ordinary pick-only rule would not require one. No check law is relaxed.
The dry run will provide the pending final-main runtime integration results;
the older six-check figures remain labelled by the main they actually ran on.
The generated artifact's sole trailing space is removed without changing
its provenance, readings or fenced summary. Known-reds validation exits0.

### Authorization and integration limits

At15:07 the orchestrator gives the HCT1 box go: merge UX23-C main0.9.268,
then run the80 against **`docs/ensemble/0.9.267.md`**. Main `638be585e`
is merged as `f9d244fa8`; Java sources merge cleanly and the four HCT1
housing/denomination sources are unchanged. The model includes SW3/SW4;
UX23-C is interface-only. The three generated-index conflicts are kept
temporarily at branch versions; authoritative regeneration and the remaining
targeted runtime checks stay pending native admission. No267/268 local
owning result is claimed from the completed266 checks below.

Native committed memory reads91.20%, so no local JVM starts. The authorized
ensemble compiles on the box from the pushed final model; its private launcher
sets the267 baseline, exact16seeds/five policies and output root, clears
check-only data overrides and refuses all local Java/javac/Maven fallback.
Both local output paths are resolved inside this worktree before the runner's
copy/replace steps. LabelHCT1 has no prior snapshot. The launch follows this
pushed checkpoint; the completed verdict and owned processes are recorded above.

## Latest checkpoint, December3 midday

**Update13:29:** SW3/SW4 main0.9.267 (`c29243943` plus records
`ab09a5d90`) is merged at `d6bfdcb39`, including checks-only HT1-H2.
The Java merge is clean; the four HCT1 housing/denomination source files
remain unchanged and format/floor remain68. Three generated conflicts are
temporarily kept at the branch versions for authoritative regeneration:
their headers came from different regeneration points, so arithmetic alone
would double-count prior main additions. Fast is **not started** at native
committed86.72%; it must wait for admission. No267 JVM has run.

The required baseline is now **`docs/ensemble/0.9.267.md`**, superseding266
and all older choices below. The prepared box-only launcher is updated and
syntax-checked. The orchestrator's order is UX23-C's dry run, then HCT1's80;
wait for the explicit HCT1 go. Before the final80, admit fast regeneration
and refresh the owning native HCC against SW3's changed construction model;
the completed HCC result below is evidence of266, not267. The other five
targeted runtimes and their latest denomination-gap measurements remain
pending. Source SHIP is retained; no new HCT1 production change is made.

### Completed266 integration and admission interruption

Main0.9.266 (`cde1165fc` plus records `44feb2387`) is merged at
`727d95de8`. The required ensemble baseline is now
**`docs/ensemble/0.9.266.md`**, per the orchestrator's11:39 mail, superseding
0.9.255 below. The private prepared launcher is updated and syntax-checked;
the80 remains unstarted and needs the explicit box go.

This merge auto-merges Java, including HomeMarketCheck and SaveFileCheck.
A fresh source-only helper finds HCT1's physical conservation, four-month
FRW1 prelude, hard dust/five-aggregate checks, both readers and continuation
audits intact, with no skipped assertion or duplicate signature. The four
HCT1 housing/denomination source files remain unchanged. Format/floor68
remain main's. Generated conflicts are first kept at HCT1's versions, then
fully regenerated by the admitted fast: **exit0**, compile112s,
Stale0firm/227soft, root9332 reaped, initial73.36% (native precheck72.98%).
No JVM starts during the earlier85.05–86.15% memory readings.

After native admission72.16% and laptop `--admit`0, a six-name sequential
integration refresh starts, using the standard automatic router, one harness
per call and the stricter80% guards. **HousingChoiceCheck completes caller0**
on the box, round trip21s, then completes maps/Stale0firm227soft at12:11:16.
Fresh source727/main44feb evidence is
`target/HCT1-main266-named-kept/HousingChoiceCheck` with actual `run.json`.
This is executable native/phase validation on the new financial model.

DenominationCheck then compiles8s at75.11%, but **its suite never starts**:
the box is held by SW3's dry run and its gate.sh excludes laptop harnesses.
With native memory subsequently89.66%, stop only owned controller14016 and
its process tree, after verifying its recorded PID/start. Reap it and restore
both temporary admission patches only after exact-owned-change verification.
The five remaining runtime refreshes are pending; there is no combined green
verdict and no new denomination-gap measurement. Earlier main256 numbers
below remain explicitly those of their named model. The interrupted-call
receipt is `target/HCT1-main266-interrupted-kept`; its final lifecycle note
corrects an earlier observation made before HCC's caller0 became visible.

The first source-helper request was sent at85.05% without waiting for a
parent admission check; that request should have been held too. It performed
no JVM/check or source edit and is now idle. Subsequent result-reader requests
are explicitly withheld at80% or above. All actual build/check JVMs use the
native80% guard. No helper or owned check process remains running.

Next: keep the queued80 held; admit and finish the remaining five targeted
refreshes when SW3's gate/memory permits, measure the twelve required and
seven decade denomination rows on the latest model and retire where green.
Merge new main before the final run (including the checks-only HT1-H2
`b04a86979`, required before any dry run). No direct edit to KeptCheck is
planned; its new paper section belongs to main. Source/ensemble review
remains SHIP, with no new HCT1 production change. Do not drop the marker.

## Current validation: reviewer cent-bound mend, owning rerun green

REV-HCT1's16:22 review closes everything except one harness P1:
`nativeMoney` used literal.01 rather than the model's priced cent, about
38.6times too loose at this founding. ★ Use
`MoneyAudit.tolerance(max(abs(actual),abs(expected)))`, which applies
`MoneyAudit.CENT`, the model's relative allowance and its ULP allowance
at the compared magnitude. Every assertion, label, fixture and physical
bound is retained; production remains unchanged since d192's accepted repair.

The source correction is checkpointed at16:49, without starting a JVM past
the announced shutdown. The orchestrator resumes HCT1 early at20:05 and
authorizes the owning rerun. Native Get-Counter reads38.18%; `--admit`
returns0, and the actual named laptop call starts at38.06% with stricter
80% native-counter guards before every JVM. HousingChoiceCheck on source
`ccb063e80` finishes **exit0 on the stricter bound**, compile75s,
Stale0firm/223soft, root30068/Bash1245 reaped. The explicit final fast also
finishes0, compile6s, Stale0firm/223soft, root9168 reaped, initial55.07%.
All temporary admission edits restore and production remains unchanged.

The changed bound is private to HousingChoiceCheck: its nine call sites
cover contract bills, landlord receipts, post-audit drift, per-cell owner
bills and billed/paid/unpaid closure. The full owning run exercises them.
MoneyAudit's shared implementation and its other harness users are unchanged.
The independent fresh-log read confirms16/16 phase,35/35 additional and
2023/2023 native assertions. All451 actual money-helper evaluations fit
the model's64ULP floor alone: the largest mismatch is5.551115123125783e-17
at compared magnitude.07609003714134804, whose64ULP allowance is
8.881784197001252e-16. No guessed price factor or unscaled cent is needed.
Fresh frozen evidence is `target/HCT1-native-cent-HCC-kept`, with source,
admission/PID/actual-exit metadata in `run.json`; the HCC log SHA256 is
`945c7018fe388ffc14a91359d07cfdad8b00ba080f49d1d727734d57196ecf6d`.
The earlier six named results below retain their named source/allowance;
this new run is the verdict on the stricter private helper.

The same20:05 instruction changes the required ensemble baseline to
`docs/ensemble/0.9.255.md` (WM2), superseding0.9.247 in the older instructions
and checkpoints below. The provisional marker remains for the one-line
stranger look.

At20:21 REV-HCT1 gives **SHIP at b4fca9818**: the cent-bound P1 is closed
and nothing else is found. The orchestrator holds the box start until after
MWT2's gate, KPZ1's dry run, and LQ2/SW3's80s, about22:00. Wait for that
explicit box go. MWT2 ships0.9.257 at `fda9674de` and is merged at21:10
as `fa56b31fb`, then pushed before any ensemble. Format/floor remain68;
the Java merge is clean, and HousingChoice, HousingMarket, HousingChoiceCheck
and DenominationCheck are unchanged by it. The80 has **not started**.

Only four generated index files conflict. Resolve the date from main and
combine independently generated header/reference-count changes against
their merge base, retaining every nonconflicting entry. The exact metadata
receipt is `target/HCT1-MWT2-merge-metadata.json`; no source or check law is
edited and no JVM starts while held. The normal next regeneration can refresh
these indexes from the merged source. CLAUDE's incoming change is only its
interface-file count. No new housing finding or code change is involved.

KPZ1 with KBQ1/FPA1 then ships0.9.258 at `f4f1073cc`; origin/main also
contains the follow-up queue record `8b804ae18`. It is merged at22:30 as
`57f4f14ef`, with format/floor68 and the four HCT1 housing/denomination
source files unchanged. Again only generated totals conflict; independent
metadata deltas are combined, receipt `target/HCT1-KPZ1-merge-metadata.json`.
Main's SectorFlow delta names the same displayed power-sold row with constants;
HCT1 makes no new sector-flow or model edit. No JVM starts for this merge.

Retire HCT1's exact carried KeptCheck rows owned by KBQ1 (unchanged book draw)
and KPZ1 (Profit redraw/fresh axis): their fixes are now shipped on main,
and main's known-reds registry no longer carries either as an owner. FPA1
had no HCT1 ship-file row. Main's separate HT1-H2 played-city fixture rows
remain main's record; no class-wide waiver is added or retained. The eight
remaining HCT1 ship rows are RTS1 and the seven HCT2 decade findings.
The baseline stays0.9.255 and the80 remains held for the explicit box go.

MSB1 main0.9.259 (`621594042`, CityMap's unique site list) is merged at
December3 00:03 as `c07d3fea0`, then pushed. Java sources merge cleanly;
the four HCT1 housing/denomination sources and format/floor68 remain
unchanged. Only the three generated index totals conflict, reconciled as
before; receipt `target/HCT1-MSB1-merge-metadata.json`. No JVM starts.
The orchestrator's23:37 update puts the UI line first on the box, with
UX24/UX23-C started23:34. That supersedes the earlier rough22:00 window:
wait for an explicit new HCT1 box go, regardless of the clock. The80 still
has not started and still compares with `docs/ensemble/0.9.255.md`.

UX14 main0.9.260 (`56ac9503d`, bottom console) is merged at02:22 as
`31f11a138`, then pushed. Java sources merge cleanly and the four HCT1
housing/denomination sources remain unchanged; format/floor remain68.
Generated totals and four class-reference lists conflict. Reconcile their
independent additions/deletions against the merge base and synchronize
README's Game/GameFiles/LongPlaytest/MoneyAudit reader counts; keep every
source and assertion unchanged. Receipt is
`target/HCT1-UX14-merge-metadata.json`. CLAUDE's change is its interface-file
count. No JVM starts. The80 remains unstarted, held for the explicit box go
against0.9.255 while the UI line has priority.

The runner README, including `Reading a lag`, is read. `BASELINE` will be
explicitly `docs/ensemble/0.9.255.md`; labelHCT1 has no local snapshot yet.
The private launcher clears check-only JDK/data overrides so the runner
uses the box's named Earth/world data, and refuses any local JVM/build
fallback. It is syntax-checked only, never executed before the box go.
Only M1/F1 stop a ship; any people lag is read against the README's sampling
rules before hunting a mechanism. No control or ensemble JVM starts now.

## Validation before the cent-bound mend (main 0.9.256)

CRL2 main `2323f9252` (0.9.256) is merged at `769539226` before either
comparison. SAVE_FORMAT and OLDEST_LOADABLE_FORMAT remain main's68; HCT1
adds no saved field. Two generated-index conflicts use HCT1's versions and
the named checks regenerate them. The old comparison is the same merged
tree and permanent HousingChoiceCheck, with only HousingMarket replaced by
the exact unobserved7f6 blob. Its private check routing alone temporarily
disables the under-five-second laptop optimization for the explicitly
reserved box; memory/reservation/gate guards remain and routing restores.

**Actual old result:21 existing phase assertions red,2023 native assertions
green.** Twelve reds are the exact rejected split-host control; nine are the
additional35 normal-host/clipped-guest/mixed-stage controls. All other old
sections pass. **Actual repaired result:16/16 exact phase,35/35 additional
controls and2023/2023 native assertions green, with zero failures anywhere.**
Both runs write fresh native format68 scratch saves, load them through the
catalogue-aware Game path, and continue the same live/loaded city. This is
not a native old-red proof: the478-month search found zero rejected pools;
the nearest q was1003.9002699440202 and5028.993112971267 times the bound.
The old-red proof remains at phase level, and the native section proves
that the real city carries on. REV-HCT1 judges that combination.

All six repaired named calls finish on the reserved box: HousingChoice0,
Denomination3 (only known reds), HousingMarket0, HomeMarket0, SaveFile0 and
Parking0. The five-call controller's actual combined exit is3, with each
completed caller frozen separately; no NEW failure or exception occurs.
HousingMarket has1816passes (8.8s), Home1468checks (11.1s), Save2101passes
(53.9s), Parking614passes (8.5s); Denomination has1192passes and seven known
failures (23.0s). The explicit final fast passes, compile6s,
Stale0firm/223soft, root28432 reaped0; all temporary tool edits restore.

All12 mandatory denomination labels appear once and pass: card3 gaps
1.0e-15/1.4e-16/1.0e-15; second-year output/annual/rent/FX/bank
1e-16/2e-16/2e-15/6e-16/1e-16; moved-price4 gaps
4.5e-16/1.3e-16/1.6e-16/3.5e-16. The seven older decade gaps repeat on
main256 at1.77e-8/2.76e-8/2.47e-9/3.69e-8/2.89e-7/4.49e-7/8.24e-8
(output/annual/rent/price/FX/treasury/bank), still red against unchanged1e-9;
HCT2 keeps their exact rows. People/till/debt pass. SaveFile's39 FRW1
assertions remain green, including actual one-ULP m23 dust, both readers'
five exact aggregates, and m24/m25 continuation audits. Format/floor68's
new tests pass too. No conservation, money or save guard changes in this delta.

Both native runs produce month4 groups .0698544393038251 and
.03709219791670606 in newly created sponsored targets:12completed houses,
28sites, physical12/funded12.000000000000004, hosted5.248501151376094/
sponsored5.248501151376093, exact census17.248501151376097 and rent
.6684978610841754. After native load, saved contracts/titles/positions,
family/cohort/balance/afterFixed arrays agree. Month5 live and loaded have
physical/funded15.999999999999996, census22.99115828501367 versus
22.99115828501368 and rent.9009728593408249; hard packing/cent laws and
both audits pass, post-audit drift0. Actual next-month owner bills, paid,
unpaid and all per-cell bill caches agree too.

The old receipt is `target/HCT1-native-old-main256-kept`; repaired receipts
are frozen per named call under `target/HCT1-native-named-main256-kept`.
The source pair is merged `769539226` and main `2323f9252`; the HM old/new
SHA256 values are `ddac57a2ffc2deb127c30bcd3e783187ffa7021086ba43c1e29ff65b15466436`
and `ceb14181c09b64e1b966e66413eb2682fd90dfeb452f156664079fbce259bc9e`.
The kept v4 diagnostic saves predate CRL2's floor raise; they are evidence
of their named earlier model, not format68 replay inputs.

The first comparison wrapper failed before any JVM because its generated
launcher used the parent rather than the selected worktree's path; absolute
paths correct that. An early attempt to freeze HCC's log also refuses before
its caller-exit line exists; it is frozen after actual exit0. Neither changes
the source, an assertion, or the actual box harness result. The remaining
five checks run sequentially in one controller and freeze each only after
its completed call. No helper starts a JVM or changes these results.
This is the explicitly authorized named validation of the proof delta,
not a new execution of the full earlier53-name pick. The provisional marker
stays for REV-HCT1; stranger SHIP, the80-game ensemble and publication remain
pending. No dry-run or ensemble acceptance is claimed from these named runs.

The final committed pick against main2323 is53 of293, not ALL. Its exact
automatic review line is `review not needed - no money, saves or threading
in the diff`; the orchestrator's stranger review of this P1 proof is still
required. The provisional ship file parses through `tools/known-reds.sh`.
The branch diff against origin/main passes `git diff --check`; the five
whitespace lines seen while committing the regenerated index are inherited
generator output already on main, not new branch whitespace.

### Offline checkpoint, December2 at16:17

The orchestrator orders the laptop stopped until21:30. Code and all records
are committed/pushed provisionally, and the completed fast plus six named
results above are the current verdict. All owned runs are reaped and
HCT1-native is idle; no process needs termination and no new JVM starts.
Next: receive REV-HCT1's judgement on the native proof/phase-red combination.
If it requests mends, address those first. After SHIP, wait for the
orchestrator's post21:30 box go for the80 against `docs/ensemble/0.9.247.md`,
merging main before it as required. The marker stays provisional; no ensemble,
dry run, marker drop or ready mail is authorized by this offline checkpoint.

## Previous validation (main 0.9.255, native proof preparation)

At13:00 REV-HCT1 accepts the source repair on `d192f95c6` and finds no
further source defect, but returns MENDS for one proof P1. The strict phase
controls inject isolated HousingMarket state and JSON restoration; they do
not prove a real catalogue city finishes the affected clearing, saves through
the native loader, and continues through the next month's later passes.
The general SaveFileCheck continuation is a different city/condition.

The source repair and every phase control stay unchanged. A native fixture
must use production household/construction/clearing paths, native scratch
save/load, and continued live/loaded months with stock, funding, census and
bills checked to the unit/cent. It must be tried against7f6's old HousingMarket
with the figures reported. If a bounded few-hundred-month native search finds
no exact split-host rejection, the reviewer expressly allows the nearest
native forced-sharing cause, with search/figures and the equivalence explained;
an old-model green must never be described as red.

Fresh focused helper HCT1-native starts from d192 in its own detached worktree
at13:12, admitted49.84%, for a read-only native API/search plan first. No JVM
is authorized in that helper yet. Parent `--admit` at13:08 refuses while the
gate/dry run is active. No market state, offer, lease or private-phase injection
will be used for the new native proof, and the existing16+35 phase controls
remain beside it. The marker stays provisional; SHIP/80 remain unrun.

At13:58 the orchestrator grants a20-minute box slot after CRL2's dry run
and short kept-run gate, to be opened by `HCT1 slot go`. Until that mail no
check is started. The isolated native diagnostic compiles (`--fast` exit0,
73seconds, Stale0firm/223soft); it has played **zero search months**. Its
two towns use native wealthy founding, paid catalogue orders and actual work
completion. A calendar correction keys player inputs to elapsed months from
`Game.FOUNDING_MONTH`, so the initial paid orders occur at founding.
The old observed model's exact reverse manifest reproduces7f6's HousingMarket
SHA256 `ddac57a2ffc2deb127c30bcd3e783187ffa7021086ba43c1e29ff65b15466436`.
Only guarded read-only observations accompany it in the helper worktree;
parent production code and all phase controls are unchanged. No native hit,
native continuation, old-model red, or measured search runtime is claimed.
The single named HousingMarketCheck diagnostic will return its native slot10
scratch bytes and figures under `target/checks/HCT1-native-search`.

The25-minute slot opens14:35. The first wrapper attempt has no harness:
the detached helper checkout's label is `check`, so HCT1's reservation sends
it to the laptop fallback, which the private guard refuses. A temporary local
helper branch `HCT1` supplies the correct reservation label; it is not pushed.
The v2 named box attempt completes one native C02 month1->2, then its diagnostic
calls `inventory.owned` for an unbuilt quoted studio class and throws. Paid
House40/store3/farm2 starts are all real sites. Source9.534468883712849,
bound1.9068937767425698e-12, two zero proposals; no boundary or continuation
is established. The frozen receipt is `target/HCT1-native-old-search-v2-kept`.
★ Keep the complete quote catalogue, but require exactly zero stock,
occupancy, leases, funding and bills for a never-built inventory key; only
existing stock keys admit the inventory's ownership getter. This repairs a
new diagnostic premise, with no change to existing laws or the old model.
Retain rolling native pre-month bytes before any diagnostic assertion too.

The v3 box attempt plays478 native months,239 per town, with six native
save/load plus live/loaded continuations. C02 sharing27months/groups
10.46982692263479; C03 sharing31/groups17.202872089867817. Paid construction
completion laws pass, including12Large houses in C03. Three observed clips
are only one ULP: C02m31 1.3552527156068805e-20; C03m20
2.7755575615628914e-17 and m27 5.551115123125783e-17. No positive pool rejection,
stock/funding failure, native load refusal or next-month divergence is observed.
Diagnostic25.335s; the five failed assertions do not establish an old-model red.
Four demand immediate restoration of an unsaved monthly owner-bill quote
cache; the fifth counts235 rather than239 source observations in C03 because
stock completion narration prefixes four source lines. Until corrected,
zero-hit/minimum figures do not have complete observation coverage.
★ Compare persisted contract bills, positions, balances and census immediately
after native load; compare the monthly owner-bill cache and flow only after
both live and loaded cities have actually settled their next month. Preserve
all count/cent tolerances and laws. The observer must find its token anywhere
in a captured line, retain that raw line, and still count all239 source rows.
The corrected v4 single named box diagnostic changes none of old7f6's model
arithmetic, mutation, ordering or conditions. It finishes **green**, caller0,
diagnostic25.045s, box84s, Stale0firm/223soft. Both towns have239 source rows
for239 live months,478 total, and all six native continuations pass.
Old-model positive pool rejections and sub-bound allocations are **zero**.
C02's nearest q is3.637223951052926e-8 at month31, against bound
3.6230929106690505e-11 (1003.9002699440202 times); C03's is
1.8353346212113263e-7 at month35 against3.649507127932733e-11
(5028.993112971267 times). Accepted groups total10.46982692263479 and
17.202872089867817 in27/31 sharing months. The earlier three one-ULP clips
are observed again. All native stock/funding/bill/audit/load laws pass.
This is an observed old-model green, **not** a native old-red proof.
Frozen receipt: `target/HCT1-native-old-search-v4-kept/HousingMarketCheck.log`;
figures and native bytes: the same directory's
`HCT1-native-search/{c02,c03}/{summary.json,months.jsonl,observer.log,orders.csv}`
and `first-sponsored-sharing/{pre,month}/slot-10.json` with native sidecars.

The earliest genuine native sponsored-sharing event is C02 absolute month4:
12paid Houses complete,28remain on-site; groups.0698544393038251 and
.03709219791670606 share with actual hosts. Its native load is not refused
and live/loaded month5 agrees. ★ Use this nearest production cause for the
new permanent section if the completed bounded search finds no exact rejected
pool, as the reviewer expressly permits. Keep the exact synthetic rejected-pool
old-red controls beside it, and never call a native old-model green red.

C02 month4 is the same guest/host accounting transaction at an ordinary
quantity: the normal placements leave singles unplaced, emergency sharing
creates five-person target cells, and their actual half-door leases are paid
entirely by sponsors. Thus the host debit, hosted total, sponsored funding,
family census transfer and final native saved contracts must all describe
the same accepted guests after the entire clearing, including its later
passes. Twenty-eight paid construction sites have not yet become homes;
the12 actual completed houses and native households cause this emergency
placement without an injected market, lease, household or stock. The new
section asserts that the newly created target cells themselves carry the
sponsored leases; aggregate sponsorship alone is insufficient.
It does **not** cause a split below the acceptance bound or a rejected group.
The exact rejected-group old-red proof remains the phase-level control.
This is the expressly permitted nearest native cause, and REV-HCT1 judges
the combination; no equivalence to the missing native rejection is claimed.

The permanent HousingChoiceCheck section adds130 lines, retaining every
pre-existing byte and assertion. It uses paid production orders, three full
months to the caused sharing event, a whole native scratch slot10 save and
catalogue-aware load, then identical paid House20 orders and live/loaded
month5. It asserts physical/funded occupancy, actual five-to-one census
transfers, target-cell sponsorship, persisted contracts/titles/positions,
family/cohort/balance/afterFixed arrays and actual next-month bills/audits.
Parent fast passes at15:01 (compile92s, Stale0firm/223soft, root11112
reaped0); temporary admission files restore. The new section is compiled,
**not yet executed**. Orchestrator reserves its old-model HousingChoiceCheck
then the repaired six named checks in a20-minute slot after CRL2's full gate,
about15:55, on a new `HCT1 slot go`. No harness runs while that gate runs.
The controlled old-model checkout is prepared from native-section commit
`948f0ee59` at `hct1-native-old-proof`: its only changed tracked file is
HousingMarket, the exact unobserved7f6 blob with the SHA recorded above.
Thus its new section and all controls match the repaired parent byte for byte;
there is no diagnostic HMC branch or observer in that comparison tree.

The P1 mend accepts normal groups before their leases can supply host rooms,
then accepts sponsored edges before committing the same host debit, lease and
hosted count. It preserves one aggregate Sharing transfer per pool. No
FamilyModel, HousingChoice, save schema or conservation guard is changed by
this delta. The same stranger's review is still required; the marker stays.

The original7f6 model fails the caused split-host regression in both orders,
including the unchanged market-state reconciliation refusing its isolated
result. That is a phase control, not a native city load. On merged model `cf627919f`, main
`b7c721154` (WM2 0.9.255), all16 split-host assertions and all35 additional
clipped-normal-host, clipped-guest and mixed-stage assertions print OK. Both
funding/physical exact controls, census/sponsorship, one aggregate transfer,
unchanged save guards and exact JSON round-trips pass. No premise is skipped.

The reserved box run executes all six requested harnesses: HousingChoiceCheck0,
HousingMarketCheck0, HomeMarketCheck0 (1468 checks), SaveFileCheck0 and
ParkingCheck0; DenominationCheck has only its seven strict known decade reds.
Actual caller exit3; native suite68s, box84s. The final explicit fast also
exits0 (compile5s), regenerated maps, Stale0firm/223soft; root31356 is reaped
and temporary admission files restore. Frozen named evidence is
`target/HCT1-P1-named-main255-kept/checks` and its adjacent `caller.txt`.
The source did not change during or after these checks; only records follow.

All12 mandatory denomination labels occur exactly once and print OK: card3
gaps1.0e-15/1.4e-16/1.0e-15; second-year output/annual/rent/FX/bank
1e-16/2e-16/2e-15/6e-16/1e-16; moved-price4
4.5e-16/1.3e-16/1.6e-16/3.5e-16. All seven older decade lines still fail
at unchanged1e-9: output1.77e-8, annual2.76e-8, rent2.47e-9, price3.69e-8,
FX2.89e-7, treasury4.49e-7, bank8.24e-8. People passes to the person;
till/debt gaps are0. Both P1 and WM2 changed since the previous box receipt;
these sizes do not isolate a cause. HCT2 retains the seven actual red rows.

Fresh FRW1 has all39 literal assertions OK: typed and direct readers' five
exact aggregates, native dust and both m24/m25 continuation audits. The actual
m23 family bits `408c9d886f4813de` exceed subtraction `408c9d886f4813dd`
by one ULP. Fresh SaveFile log SHA256:
`64ccb72321f1a32bc96231450022ba0f5b5c5625b7bfde961bb84a34b462fadf`.
There are zero new assertions across these six logs; no P1 exemption exists.

This is the requested named validation, not a new execution of the full
53-name pick; the earlier55-harness receipt belongs to the pre-P1 model.
No stranger SHIP, 80-game ensemble or dry-run acceptance is claimed. No box
reservation is released by HCT1; the orchestrator owns that handoff.

## Earlier validation and P1 preparation (main 0.9.254)

Both matching passes use physical attributes and eligible
preference profiles; emergency passes and outcome reporting ignore only
source-bounded residues. Actual affordability, leases, bills and existing
positive claims remain exact. New sections fail with the old keys and old
positive-residue conditions; the corrected owning harnesses pass. REV-HCT1
has since found an untested sharing-transaction boundary, described below;
readiness is withdrawn until it is caused and mended.

The P1 candidate is now applied and fast passes, but no named harness has
executed on that candidate yet. The required split-host regression is proven
red on7f6; the additional clamp/mixed controls have compiled but remain unrun.
Both box and laptop admission are blocked by other gates. The old55-harness
receipt below belongs to the pre-P1 model and is not a verdict on this mend.

Before P1, fast, HousingChoiceCheck, LongPlaytest, HomeMarketCheck and ParkingCheck pass,
with zero firm Stale findings. Main253 SaveFileCheck passes after the same
native fixture reaches its observed one-ULP dust at m23 through four fixed
native billings; every save tolerance, bit law and continuation check stays
hard. Its earlier failed dust premise and the caused repair are recorded below.
The repaired played-city
checks keep their original inputs and strengthen the actual conservation laws.
All twelve required denomination rows pass. The seven older decade failures
remain strict and are carried to HCT2; the exact rent-floor line belongs to
RTS1 by the orchestrator's decision, and the book-node finding to queued KBQ1.
The controlled timing measurement is about .79ms per clearing on both models;
all samples and the much larger between-process drift are recorded below.

The final pick is 53 of 293, not ALL, after the two-line SaveFileCheck fixture
repair includes its borrowing harnesses. The final box run finishes all53
requested plus two selector-added harnesses:55 total,50 exit0/five failed,
last actual caller exit4. That is the recorded verdict, not a claimed rerun3.
The exact new Profit signature assertion is now owned by live queued KPZ1,
assigned by the orchestrator at main `b4002327a`; the ship carries that exact
part, not a class-wide exemption. No shared UI or Kept source was edited.
The helper reconciles every actual failed assertion in the frozen55-harness
run against the final live canonical parts:12 failed assertions, all assigned,
zero unassigned. The new exact Profit line is KPZ1, the seven decade lines
HCT2, the book-node line KBQ1, the floor line RTS1, the HousingDoor MC1
fixture FS11, and Fund's limit-post line HT1-H. No retired row is used for
matching, and neither the original NEW tags nor the exit4 artifact is altered.
Final canonical SHA256:
`3e0a55e41860194948fed456f2033ea3635da70c2993bc8311f874dfc2f5d8ef`.

At10:28:59 the orchestrator explicitly directs, "Then go on to ready: mail
'ready' with the pick's last verdict" (mail20261202-102859-169-orchestrator-8023).
The readiness handoff follows that latest instruction. Records-only merge
`74bbe5bd2` changes no Java source from boxed model `593ed6eb3`; fast is green
and the picked receipts remain valid. The committed pick stays53, not ALL.
No dry run was performed; the original stranger SHIP and 80-game ensemble
have NOT run and are explicitly left for the starter's review/box scheduling.
No ensemble score, baseline comparison or dry-run acceptance is claimed.

At10:54:49 REV-HCT1's stranger review returns NOT YET with one P1 on
`7f6f596b3`: emergencySharing debits host doors and increments hosted before
the new global packing cutoff rejects allocated pool fragments. Its static
counterexample has source1024, packing(source/5)=2.048e-10, one real host room
of2^-32 and two equivalent pools allocated2^-33 each. Both are then rejected,
leaving the host debit and hosted count without guests. This is a real
conservation/save defect, not covered by any known-red entry.

The provisional marker is restored first and pushed in `6ae4f2474`; no model
change precedes it. The helper designs a caused owning-harness regression
against unchanged7f6 model source, including physical/funded/hosted claims
and save loading. A named check must show that regression red before the
transaction mend. All conservation, funding, rent and save guards remain
hard. The next handoff is mends for the same stranger's delta review, with
the marker kept; the original SHIP/80-game acceptance still has not run.

The new `HousingChoiceCheck.emergencySharingCommit` is now actually red
against the unchanged7f6 model (only the harness and records differ): root28576,
admitted46.85%, compile67s; HCC runs here as one short named check. Both
demand orders give six intended failures each: funded physical stock, hosted
versus sponsorship, retained allocated claims, real seeker movement, exact
stock/bill, and production save validation/JSON round-trip. The initial book
passes restore; after the phase both orders are refused with `Saved housing
contracts do not reconcile to occupancy`. No previous HCC assertion fails.
The general HCC near1e-8 floor is not used: the actual tiny book's existing
packing bound is2.328e-22; stock, bills, positive claims and census controls
are exact. Frozen evidence: `target/HCT1-P1-red-7f6-kept/HousingChoiceCheck.log`
and `caller.txt`. The caller reports NEW14 lines (HCC exit1/12 assertions/
FAILED metadata), maps regenerate, Stale remains0firm/223soft, admission edits
restore and root is reaped. No model change precedes this red receipt.

Main's HT1-H harness-only update29b348201 merges as077d12788 at the next
whole step; only three generated indexes conflict and take main pending
regeneration. HousingChoice, HousingMarket and FamilyModel remain identical
to7f6 for the red proof. Fund's inherited owner moves toHT1-H2; the new P1
has no exemption.

★ Use two accepted placement stages within HousingMarket, not a new
FamilyModel preflight API, duplicated clamp or serialization clone. First
accept normal flows through the existing mutator and scale those claims
before they can host. Build rooms only from that committed host book. Then
accept sheltered flows before deriving their host debits, sponsorship and
hosted count. Allocated positive flow from a real retained node is not a
subtraction residue; input/proposal/missing/room residue guards stay hard.
Accumulate one final Sharing transfer per source from both accepted stages,
preserving its original count/budget receipt. Controlled clamp and mixed-stage
regressions are required before accepting the model patch.

The reviewed candidate uses the same two matches. `acceptSharing` accepts
positive allocated flow through the existing FamilyModel mutator, scales its
leases/funding/bills/households consistently, and accumulates actual groups.
Normal accepted leases alone form hosts. Sheltered accepted edges alone form
taken, the host debit, sponsorship and hosted. Final source/target counts and
budgets use one aggregate Sharing record; no normal lease is rescaled by a
later guest clamp. The original input residue checks and full save validator
are unchanged; no FamilyModel, HousingChoice or save-format change is added.

The additional HCC controls cover a proposed normal host clipped within the
existing availability tolerance, a clipped sponsored guest, and one pool
with normal plus hosted contracts. They retain exact physical/funding,
hosting, census and single-transfer controls plus production JSON restoration.
Their old-model call (root17084) compiles90s, then starts NO harness: WM2's
box reservation and a laptop gate both block admission. To avoid changing
model identity under that waiter, only its verified Bash child7564 and own
descendant8272 are ended; the parent wrapper restores its admission files
and is reaped. This is a resource wait, not a hung harness or a red verdict.

Candidate `--fast` (root27872, admitted45.07%) compiles77s and exits0;
maps regenerate, Stale0firm/223soft, guard edits restore, root reaped.
At11:49 production `check-box.sh --admit` still refuses because a laptop
gate/dry run is active, while box status names WM2's dry run/reservation.
No gate process is ended and no `--here` bypass is used. Named tests and
the same stranger's delta review remain required before mends acceptance.

## Build record

The chronology below preserves intermediate models, failed experiments and
their actual checks. Its earlier pending statements are historical.

The complete preference-profile, census/stock residue and stable-room model is
committed and pushed. Fast checks and HousingChoiceCheck pass; the preserved
monthly-input clearing measurement before the later classification mend is
.811379 ms versus main's .853183 ms. Its final timing remains to be measured.
All twelve required world-city denomination rows and every direct key/unit
fixture pass. Of the seven older decade rows, rent and treasury are green;
output 4.18e-7, annual output 3.00e-8, price level 1.33e-9, currency 5.06e-8
and bank 1.21e-7 remain red. No outside-batch exemption is yet claimed.

The committed pick is 19 of 292 (listed by `sh tools/pick.sh origin/main HEAD`),
review line `not needed - no money, saves or threading in the diff`; the brief
still requires the stranger's SHIP. Remaining selected checks and the bounded
first-divergence diagnostic are pending. The extended diagnostic's two observed
sources independently strip exactly to b824fbf37. After the box-only queue
remained unadmitted, its owned PID 38100/tree was stopped and reaped.
The reader also found an exit-2 shell fragment in that obsolete queue while
the temporary admission script was being rewritten; it is no model result.
Both rewritten scripts pass bash syntax checking. The normal
one-name DenominationCheck caller completed on the laptop, admitted at 75%
(root 37932, stricter 80% guard), with known reds only and zero firm Stale
findings. Its temporary admission scripts are restored. The reader is parsing
the complete actual trace, `hct1-read/target/checks/DenominationCheck.log`;
`hct1-read/target/HCT1-graph2-named.txt` is its batch summary.
Its copy and manifest remain confined to the helper checkout.
No ship file or ensemble
has been published/run, and there is no dry run for this non-ALL pick.

The unchanged bridge, nonfinite-area and two-budget fixtures now also assert
their premises through the model's score, affordability, BUDGET_WEIGHT and
packingRounding, so a future constant change cannot silently stop causing the
condition. Their named rerun passes in full, with zero firm Stale findings.
The 80% guard held JVM starts during the resource contention (observed above
82% from approximately 23:33); its reported 2181-second compile wall time
includes admission waiting. The sequence ends at the requested one-harness
boundary, so no other selected harness started. The resource block was mailed
to the orchestrator at 23:53; the caller was kept alive. At 01:17 on December 2,
the bounded observed full DenominationCheck starts in the helper checkout with
64.91% committed, parent PID 4524/Bash 1227891. No outside cause is claimed until
that actual run is read.

The actual observer's 1,253 non-trace lines match the anchored parent log
byte for byte. It stops at m151 on a 1.586e-12 emergency-sharing flow difference
which exactly equals the incoming need difference: an observation false positive,
not matching amplification. Through that point used graph/order differences
are not seen; unused forecast dust nodes alone do not establish a cause. A
second diagnostic now covers the complete comparison, pairs by call site,
bounds flow changes by incoming quantity differences, and captures returned
metrics and lease presence. Its production source strips exactly to b824fbf37.

The complete second observation covers m121–221, 100 month rows, 6,812 graph
pairs and 4,079 returned Result pairs. There is no STOP: the largest flow gap
divided by incoming quantity L1 plus packing bound is .192; six used-order
differences are forecasts, maximum local ratio .0302. Eight unmatched graph
calls carry no flow. Three one-twin lease keys contain only 1e-17–9e-16 HH.
The 1,253 non-trace lines are byte-identical to the anchored run, including the
five remaining decade reds. This does not identify their remaining cause.

It does expose 40 returned Results whose unaffordable/noSuitable split differs
despite zero lease/flow gap; the two classifications' sum agrees to 1.9e-10.
At m140, about 654 HH change class. The strict free-door tests in clear and
summarize admit a subtraction residue; readers of this split save, validate or
audit it, rather than making a subsequent matching decision. ★ A residue is
also nobody when classifying an unplaced household: cause both paths in a new
HousingChoiceCheck section, then require free stock beyond its original
offer's packingRounding. Preserve every raw lease, bill and unplaced total.
The caused section and its red-before-green proof are recorded in the restart
checkpoint below; the post-mend DenominationCheck remains to be run.

Current selected results: HousingChoiceCheck and PriceLevelCheck green;
MonetaryCheck has one rent-led single-city floor-transmission pin (pooled law,
sign, physical-shortage and timing laws green); KeptCheck has one unchanged
book-panel draw creating a node. Neither has an exemption yet. The remaining
sequence stopped at that boundary for the extended diagnosis. After merging
main 222cb4ea1 (DM5, 0.9.250), HousingMarketCheck, HousingCheck, HouseholdCheck
and CreditCrunchCheck pass; HousingDoorCheck exits 3 with known findings only.
HomeMarketCheck exits 4: its defaulted-cell conservation fixture reports 175
households before and zero after. This new red is being diagnosed by the reader;
no moved-city or outside-batch exemption is assumed. ExchangeCheck and
BuildCardCheck then pass. ParkingCheck exits 4: the shortage premise has demand
122.04654337742323 against 128 bays, so shortage and fullPool are zero; the actual
car total is exactly 480.6628849086435 before and after. Its composite assertion
also expects the absent shortage. No premise is moved. The sequence stops after
ParkingCheck, restores its temporary admission scripts and exits 4.

The HomeMarket reader identifies a changed selected cell: biggestOwners now
chooses UNEMPLOYED:OFF_EI instead of COUPLE_TEEN:SKILLED near a .254/.256
owner-household tie. The unemployed cell empties at m48, when DEFAULT cohorts
first appear. Existing logs contain neither its household outflows nor city
totals, so they do not establish whether the 175 departed, transferred or were
lost. All twelve money audits, arrears, bills, defaults and title agreement pass.
The isolated HomeMarket observer's 28 added print-only lines independently
strip exactly to 1c58275db, with no other changed source. Its named call starts
at 69.45% committed, root PID 34640, with the same strict 80% admission and
04:45 deadline. Its model and assertions remain unchanged. The full run
completes with the same single failure; all non-observer lines equal the parent
apart from one wall-clock timestamp. At m48, selected-cell HH fall 171 to zero,
UNEMPLOYED:UNHOUSED gains 127, the other seven largest gains total about 17,
and city HH fall 28.30. The observation prints only the eight largest changes:
it does not close all 175 to the bit. The income-less cell's savings were zeroed
by the fixture, affecting its renters as well as its .254 owner households.
Exact flow closure remains required; this approximate receipt grants no waiver.
PopulationCheck then passes. TimingCheck, Village1900Check, ScaleCheck and
LongPlaytest remain unrun on this candidate. No readiness claim is made.

The first reader's workspace-routing network failure required stopping that
owned session through MemWatch's PID-checked stop. Its sole replacement is a
read-only Opus/xhigh helper in hct1-read, with no JVM permission. No model or
check law is changed by either observer.

The additional paid-door fixture uses 2^20 doors and nextDown occupancy: the
positive vacancy is within packingRounding(original stock), but large enough
not to be concealed by a tiny-flow cutoff. Full HousingChoiceCheck passes,
including exact absence of a new guest lease and exact incumbent HH/rent bits.
Its reported 719-second compile includes memory admission waiting; the run
eventually starts at 75%. The old-n-only mutation is prepared separately.

That final old-n-only mutation completes with exactly two intended assertion
failures: the original .25 guest-share gap and the scaled residue's new guest
lease. Every other HousingChoice assertion passes. Its full call exits 4 after
maps and zero firm Stale findings; original admission scripts are restored.
Kept run: `hct1-ncheck/target/HCT1-final-old-n.txt`, root PID 12420, model code
b824fbf37 with only the paid-half condition changed to `n > 0` and the stronger
current harness. The isolated key mutation adds nominal budget, rent and
recurring doubles back to the two signatures, preserving all current guards,
profiles and graph code. Its full DenominationCheck exits 4 with eight intended
direct key/unit assertion failures (gaps 1, .5, 1, .5, .5, .5, .5, .5), plus the
seven older decade findings. Actual lease-bill and other conservation guards
pass. Kept run: `hct1-ncheck/target/HCT1-final-old-key.txt`, root PID 39576.
Both mutation calls have finished and restored their admission scripts.

★ KBQ1 records the real unchanged-draw book finding separately. There is no
evidence for naming its exact node or rate feedback yet; the missing receipt is
the first task. FS5H is not a class-wide exemption and does not cover this line.
The orchestrator accepted publication of its row before `### UI` after UX17's
active gate and the restart (mail 20261202-042339-898-orchestrator-c4e5).
It is therefore excluded from HCT1's ship file to avoid duplicate publication.

The Monetary finding is rent-led: fixed weights .22/.73/.05, +.568497 points
at grocery floors against the 1-point pin, rent growth 14.27% versus 13.58%;
the 16-town pooled floor effect is +1.213 points and passes. The physical
shortage and +2.997492 adverse offset remain explicitly asserted. Reality does
not make a universal single-town CPI response follow from tightening alone:
[Dias and Duarte (2019)](https://www.federalreserve.gov/econres/ifdp/monetary-policy-housing-rents-and-inflation.htm?category=11)
find opposing shelter/other-component responses, and their
[2022 model](https://www.federalreserve.gov/econres/ifdp/monetary-policy-and-homeownership-empirical-evidence-theory-policy-implications.htm)
identifies tenure as a transmission channel. This supports investigating the
changed rent-led pin under the live RTS1 town/pooled/shortage question; it does
not prove this model's quantitative magnitude correct or waive a check.
No fixture, response bound, conservation or save assertion is changed here.

## Restart checkpoint

The new residualOutcomes section is actually red on the unchanged model:
only `summary vacancy residue gives the actual unplaced reason` fails.
Its exact HH/door/bill, all ten unplaced HH, and four-packing genuine-vacancy
guards pass. Log `target/HCT1-outcome-before.txt`, root PID 33568. The initial
two-site packing mend passes the full HousingChoiceCheck assertions in
`target/HCT1-outcome-after.txt`, root PID 33972. No lease or budget changes.
★ Compute available stock once per offer, outside the household loop: a local
boolean array in clear and a filtered offer list in summarize. This keeps the
same packing comparison without repeating it for every household. Its final
named rerun is `target/HCT1-outcome-final.txt`, root PID 23784, admitted at
64.67%, with a hard 04:49 timeout. It completes green at 04:48, compile 76s,
zero firm Stale findings, and restores both admission scripts. All owned jobs
are reaped; the reader is idle. No later job is started before the restart.
Final fast/Denomination reruns, final clearing timing, outstanding selected
checks and the household/Parking receipts still precede readiness. Resume after
the scheduled 05:00 boot: merge any newer main, recompute the pick, finish the
exact household and parking-budget receipts, then fast, the final picked
harnesses and preserved-input timing. No provisional ship, stranger review,
ensemble or ready request has been made. KBQ1 publication belongs to the
orchestrator's postboot records push, not this ship file.

## Postboot validation on main 0.9.251

Main e7c11341a merges as 054207dab; only generated indexes conflict and are
regenerated by the check. The final model's fast check passes (115s compile,
zero firm Stale findings). Final DenominationCheck again has exactly the five
older decade failures at 4.18e-7, 3.00e-8, 1.33e-9, 5.06e-8 and 1.21e-7;
all twelve required rows and direct unit laws pass. Its batch summary is
`target/HCT1-postboot-DenominationCheck.txt`, root PID 29928, admitted 41.94%.

The final timing replay, same immutable 24 inputs and sampling, is 1.306 ms per
clear (31.34ms median round, 291.19ms total; 25.91–42.93ms range). This is above
the original .853183ms main measurement, so the timing requirement is unresolved.
JVM PID 23800, native committed 46.62%, exited zero; no heavy box job ran or
waited at its start (SFP1 had a reservation). No repeat is used to shop for green.

The exact flow observer strips its two sources byte-exact to 054207dab; its
named HomeMarket run is on the box, root PID 17208. It records the plan and
census routing, rather than only the eight largest state changes. Its closure
formula alone cannot establish physical population conservation. The first
reader failed with ENOTFOUND and was stopped through MemWatch; its sole
replacement HCT1-read2 reads the actual receipt and timing mechanism, without
JVM permission. The production model remained unchanged for that observation.

The exact ledger accounts for all 175 source-cell weights: 44.7642955664 to
city departures, .2734701126 to estates, .8092514749 to other planned cells,
128.4116793287 routed against the census, .7413035174 unrouted and zero remaining.
These financial-route weights are not persistent people. The independent
physical receipt is PopulationCohorts: the last migration counter is replaced
after earlier directed leave(), whose actual per-band departures remain in
getLeft(). ★ Preserve the SAME fixture and twelve plays, replace same-cell
survival with twelve population closures: opening + births - deaths + final
migration - directed departures. Use PopulationCheck's existing absolute 1e-6
bound. Retain remaining-renter credit exclusion and every audit, arrears,
default-cohort, title and bill law; separately assert actual unhoused/departing
people and their split at Unemployment.LEAVE_WHEN_BROKE. The full named
HomeMarketCheck passes, zero firm Stale findings, root PID 13784 (41.05%).
No fixture input, model law, money/save check or conservation bound is relaxed.

The fixed A/B/B/A timing sequence verifies every cached-main class hash and
the unchanged snapshot SHA. Every process warms 240 clears and measures 216;
all 36 round times are retained, and the predeclared pooled median uses all
18 rounds per model. Main is .783920833ms/clear, final .785308333ms/clear,
a .1767% difference. Process medians are A1 .935120833, B1 .761925,
B2 .7882125, A2 .636916667ms/clear. ★ Treat this as observational parity,
about .79ms per clear: the A1–A2 drift dwarfs the pooled difference. The earlier
1.306/.853 comparison does not establish a model regression under those loads;
retain it, and make no implementation change on that evidence. Probe PIDs
30888, 16204, 29360 and 29704 all exit zero, below 80%, with no heavy job
running/waiting at each start; root 28688 is reaped. Logs are the four
`hct1-trace/target/HCT1-paired-{A1,B1,B2,A2}.out.txt` files.

TimingCheck and Village1900Check pass; ScaleCheck passes, all with zero firm
Stale findings. ★ Carry the five persistent older denomination failures into
HCT2, not a wider tolerance: the full observation bounds matching response but
does not identify their remaining cause. `tools/batch-id.sh HCT2` passes;
its brief and publication rows preserve that uncertainty and the strict law.

The orchestrator assigns the exact single-town grocery-floor effect line to
RTS1 (mail 20261202-060107-296-orchestrator-30f2): the rent-led .568497pp and
pooled 1.213pp readings are the existing town-versus-pooled question. The 1pp
bound stays strict. This is a named ownership decision, not a class-wide
MonetaryCheck exemption or a changed response test. The publisher confirms the
third-line queue extension follows UX12's ship, about 07:15; the ship file
carries the named part (20261202-060437-342-orchestrator-f3d4). Branch QUEUE
and registry files remain publisher-owned, as ship.sh requires.

SaveFileCheck passes on this model and the new physical-population harness,
zero firm Stale findings, root PID 33172 (51.07%). The pick is now 20 of 292,
adding SaveFileCheck; the committed review line remains no money/saves/threading.

The actual Parking observation, two sources independently reversible to their
parent bytes, completes with the same three original failures and zero firm
Stale findings, root PID 19032 (43.34%). In the fourth play, raw C08 need
404.74454803761921 partitions into funded 122.04654337742323 and priced-out
282.698004660196, against 128 bays. ON_EI's actual remaining budget
.000510566379627625 is below the actual bay fee .0006581198824593431; it accounts
for 196.31982023881346 excluded cars. No hypothetical affordability is inferred.
The pure re-strike has the same funded/priced counts and bit-exact actual
480.6628849086435 cars. The repair proposal leaves the city unchanged and
separately funds copies to cause physical full-pool scarcity; it is reviewed
but not applied while LongPlaytest holds the source fixed.

★ Queue PKC1's observed lease/live-census seam, not a claimed car deletion.
The attempted whole-car partition overcounts .74038025831021 because lease HH
times live car rates differs from live HH times that rate. STUDENT alone has
5.16471799216091 leased versus 4.9214805100587204 live HH. The positive
overclaims exactly explain the attempted partition difference; whether their
projection/phase meaning is valid remains unproved. No zero-assignment law or
tolerance is introduced in HCT1. Its exact car-stock conservation remains hard.
`tools/batch-id.sh PKC1` passes and its queued publication row precedes UI.

LongPlaytest passes on the fixed model, root PID 20956, harness JVM 31760,
started 06:10:40 at 53.60% committed; the full caller finishes about 06:42,
zero firm Stale findings, admission scripts restored. It is not killed or
rerun to find an assertion. The source remains fixed throughout that run.

★ Apply the Parking harness law to the unchanged original city, after reading
its actual budget receipt. Raw need, not funded demand, is the pressure
premise. Exact actual-car before/after conservation stands separately from
whether the last pool is full; finite-budget exclusion is explicitly asserted.
Two copies retain actual pool/stock/incumbents/needs; only the funded copy's
slack covers its model-quoted per-household cost plus one bay of headroom.
Its full pool, zero price exclusion, raw-demand closure and unchanged original
cars/books/budgets are asserted, with every original unserved/supply/money
law kept. The full ParkingCheck passes on gatebox (25s round trip), root PID
31200 (46.60%), zero firm Stale findings. The observer never enters production.

Main 53211b7ee (0.9.252 plus the exact RTS1 ownership row) merges as c337ac6a9;
only generated indexes/maps conflict, then are regenerated. Final fast passes
(77s compile, zero firm Stale findings). The pick is 20 of 293, not ALL, with
review line `not needed - no money, saves or threading in the diff`; the brief
still requires the stranger's SHIP and the 80-game box ensemble. The ship's
HCT2/PKC1 rows validate and publish at Queue line 135, before UI line 136.

The final pick launcher initially fails before any JVM/test because exported
admission functions interfere with Maven's automatic JDK lookup. Set the
verified JAVA_HOME explicitly in the ignored local wrapper; no tracked tool
or check changes. The next call, root PID 25264/Bash 24067, compiles and starts
the 20 on the free box. At 06:59 SFP1's priority reservation stops it. The
orchestrator confirms the external cancellation and promises release after its
gate, about 07:40 (mails 20261202-065942-632-orchestrator-ac99 and
20261202-070002-663-orchestrator-7c50). No combined verdict is claimed from it;
the caller is reaped and declines multi-harness laptop fallback.

While the box is reserved, refresh single named checks on the laptop, under
80%. DenominationCheck completes with known findings only, all twelve required
rows green and the five older gaps named to HCT2; zero firm Stale findings,
root PID 26992 (36.73%). MonetaryCheck and KeptCheck follow one at a time.
The combined pick will be rerun after the explicit box release.

The refreshed main252 MonetaryCheck is known-only, zero firm Stale findings,
root PID 29388 (40.36%). Its KeptCheck reaches current bank pixel comparisons
without a logged failure in the bounded read, but is deliberately stopped
before completion when main253 ships and the box window opens. Only owned
PID 36552/tree is ended after PID/start-time verification; preserve
`target/HCT1-main252-KeptCheck-partial.log`, reap the caller and restore its
two exact admission-script backups before any merge/build. No partial pass
is claimed. This avoids replacing classes beneath the older running JVM.

Main 1ab71eed3 (0.9.253) merges as 111e43ac4 with generated-index conflicts
only. The pick stays 20 of 293. Root PID 3000/Bash 32249 needs an 80s compile;
AP12 is reserved before box admission, so no remote test starts. The caller
declines laptop multi-harness fallback and exits after zero firm Stale findings.
The orchestrator confirms AP12 already started at 07:58 and promises HCT1
the first slot after its gate, about 09:30 (20261202-075913-928-orchestrator-733f).
The main253 fast check then passes (5s compile), zero firm Stale findings,
root PID 2492 (49.33%). No new box check is started during the reservation.

Use the wait for explicit single-name laptop checks under the native 80%
guard, root PID 15428. Results are retained per harness in
`target/HCT1-main253-NAME.txt` and `target/HCT1-main253-local-results.tsv`.
The sequence stops at the next harness boundary if the box is released.

The main253 sequence completes sixteen names green/known-only, then stops at
SaveFileCheck's one new failure: `FRW1 fixture: the native typed match really
carries subtraction dust`. All other save assertions pass; no failure is
silently accepted or relabelled. The caller restores its admission scripts
and is reaped (root 15428). The reader traces the exact new main253 fixture
and native predicate in parent source, with no JVM or edit permission yet.

The reader checks the actual completed main253 DenominationCheck log, not
only its suite classification: all required 3 card, 5 second-year and 4
moved-price labels are present and print OK. Card gaps are 1.3e-15, 1.4e-16,
1.3e-15; second-year output/annual/rent/currency/bank are 3e-16, 2e-16, 2e-15,
6e-16, 1e-16; moved-price gaps are 5.7e-16, 1.2e-16, 1.4e-16, 1.8e-16.
The older rent and treasury rows are 6e-10 and green, people is explicitly
green, and the five older failures retain the measured sizes. Exactly five
FAIL assertions are printed. The raw log is byte-identical to the retained
main252 log, SHA256 342a263741ce696cd02151096dd9551b38ae13416045d58ae0e3f05ae29434a4.

The read-only helper traces FRW1 against SFP1's actual kept green gate, not a
new baseline JVM: `/home/jerus/cbs/runs/cbs-gate-SFP1-J0AzoPOK/checks/SaveFileCheck.log`,
SHA256 `be57b7cb3e03b190fbbd899a9de51e0b6aacc0044dab438dc99070ddaadba289`.
Its native m21 family weight is 920.3498187298944 (`408cc2cc6dc32366`), while
total minus studio is 920.3498187298945 (`408cc2cc6dc32367`). HCT1's changed
native match makes both m21 readings 920.280452807023 (`408cc23e5e0a91e2`),
so the old two-press setup no longer causes the dust it expressly asserts.
Billing and save/load production sources remain identical to main. This
read-only trace attributes the changed billing inputs to matching; it does
not isolate one allocation subcommit as the unique cause.

The failed run itself already plays the same live city to m23. Its total
963.1981786504718 minus studio 47.506560147753916 gives 915.6916185027179
(`408c9d886f4813db`), while the independently accumulated family weight is
915.6916185027178 (`408c9d886f4813da`): exactly one ULP of native dust.
★ Use four fixed billings from m19 to cause that observed condition. Keep
the same city, one C08/eight C07, 451.5 migrants and exact dust predicate;
there is no search until green or injected aggregate. The only source edit
is `simulateMonths(2)` to `(4)` and its comment. Every founding, JSON, extras,
both-reader, five-aggregate, two-month continuation and money-audit assertion
remains untouched. The full named SaveFileCheck starts at 08:59, root PID
32968, with the native 80% guard, and exits zero at 09:08. Every assertion
passes, including the m24/m25 native continuation; maps regenerate and Stale
reports zero firm findings. Frozen receipt:
`target/HCT1-final-save-m23/SaveFileCheck.log` and `caller.txt`. The temporary
admission edits restore and the root is reaped before the next fast call.
The helper confirms all 39 expected literal FRW1 assertion labels occur once,
all green, with no missing or bailed block and no FAIL in the full raw log.
The actual m23 family/subtraction bits are `408c9d886f4813da` and
`408c9d886f4813db`; both readers' five comparisons and both m24/m25 native
money audits pass. Frozen raw SHA256:
`c8d31346827cf7ec9ffdd012b98d6a7385c02634507e46e983c2091a01561672`.

Final main253 `--fast` also exits zero: root7312, compile10s, regenerated maps,
zero firm Stale findings (223 soft); its guard edits restore and root is reaped.
The actual working-tree pick, with the temporary tools clean, is now **53 of
293**, not ALL, because SaveFileCheck's borrowed fixtures add readers. Full
names and exact review line are retained in `target/HCT1-picked-frw1.txt`
and `target/HCT1-review-frw1.txt`; review says no money, saves or threading
change, but the brief's stranger review remains required. The provisional
ship's known-red rows validate with `tools/known-reds.sh`; no own-exemption
row survives. The fresh combined pick still awaits the orchestrator's
explicit release after AP12, whose gate owns the box. No box JVM is started
against that reservation and no readiness is claimed from these partial runs.
★ State the observation's limit explicitly in HCT2 and the ship records:
bounded local flow gaps do not rule out accumulated matching rounding.
The residual source is unlocated; the legacy failures are reproduced before
HCT1, and their original strict threshold remains in force.

AP12 ships 0.9.254 (`026584c4f`); the orchestrator releases the box at 09:38
for HCT1 and HT1-Hc2 together. Fetch includes the later records commit
`75302b9c3`; merge `593ed6eb3` takes main for four generated-index conflicts,
with no production source conflict. The merged pick remains 53 of 293.
The captured root27660/Bash57233 call has a 7200-second timeout and native
80% admission before each local JVM. Its local compile passes in95s; the box
accepts the check by09:45 and compiles in14s. The uploaded merged model is
fixed while this full pick runs. The caller completes at10:05 with exit4,
box1176s, regenerated maps and zero firm Stale findings (223 soft). All logs
are frozen in `target/HCT1-final-pick-main254-kept/checks`, with `caller.txt`
beside them, before another call. Root27660 is reaped. The helper reads the
actual assertions before any diagnosis or source change. This is neither a
dry run nor an ensemble, and no readiness or stranger SHIP is claimed.
The helper confirms all53 requested harnesses finish, plus two selector-added
harnesses (DebtExchangeCheck and KeptTimingCheck), both green:55 total in1154s,
50 exit0 and five failed harnesses. There is no missing/bailed/timeout process.
All12 required denomination labels occur once and print OK: card gaps
1.3e-15/1.4e-16/1.3e-15; second-year output/annual/rent/currency/bank
3e-16/2e-16/2e-15/6e-16/1e-16; moved-price card gaps
5.7e-16/1.2e-16/1.4e-16/1.8e-16. All53 include actual green
HousingChoice/HousingMarket/HomeMarket/Parking/SaveFile/LongPlaytest; LongPlaytest
takes481.8s and SaveFile80.5s. Fresh FRW1 has all39 labels once and green,
the same m23 one-ULP bits, both readers' exact aggregates and m24/m25 audits;
fresh raw SHA256 `d0acb5dd1cbe82a9ccd59c2eb451b7fe4b88e479d31dc796eea5c58d388f1d5a`.

All seven older decade lines fail on this final box run: output9.88e-7,
annual4.35e-7, rent4.87e-8, price1.58e-6, currency4.20e-6,
treasury7.65e-9, bank2.38e-7; the separate to-the-person line passes and
till/debt gaps are0. ★ Restore rent and treasury's strict known rows under
HCT2 rather than shipping their earlier laptop greens as a universal verdict.
Main and host both changed; these receipts do not isolate that difference's
cause. All seven are pre-existing main findings, with initial sizes and the
local graph bounds preserved; no cause outside matching is asserted.

The only additional new assertion is KeptCheck section57, `Profit: the redraw
and the next equal a page built new`; the printed kept/fresh styles include
an apparent signed-zero translation difference, not yet a proven sole cause.
The exact KBQ1 book-node assertion persists. HousingDoor's MC1, Monetary's
RTS1 and Fund's limit-post findings are globally known. The helper traces the
Profit mismatch before root assigns ownership or changes any source. Kept is
also in HT1-H's active scope; no shared parent source is edited.
The bounded trace identifies the shown mechanism without declaring the whole
page equal. All six printed kept/fresh pairs (first look and two held-still
looks, two pairs each) become byte-equal by removing only the exact
` -fx-translate-x=-0.0` token; their printed0,0 bounds and1x16 size match.
`firstDifference` reports11 differing signature lines but prints only two,
leaving nine unexposed. This `pageReshapedCaused` call has pixels=false;
neighboring pixel tests cannot establish this exact picture's equality.

The route is BankScreen.profitPage -> waterfallCard's narrow branch ->
WalkRows.rows. WalkRows starts low=+0 and computes zero=-low*scale, then sets
the one-pixel axis's translateX to that -0. Kept.region reuses the axis.
The helper verifies [OpenJFX21's DoublePropertyBase.set](https://github.com/openjdk/jfx/blob/jfx21/modules/javafx.base/src/main/java/javafx/beans/property/DoublePropertyBase.java#L131):
primitive `value != newValue` retains fresh default+0 when asked for-0,
while a previous nonzero value becomes-0. KeptBench.codeSet uses boxed
Objects.equals against the initial value, so the latter emits the token.
The previous axis value and actual bank ledger/low values are not logged;
the source mechanism and shown pairs do not invent that missing history.
These four source files have no diff from main; WalkRows comes from UX12.

★ Keep the Profit assertion hard and coordinate its exact ownership through
the orchestrator/active HT1-H. KBQ1 covers the distinct book-node allocation;
FS5H's explicit Lending/Government scope does not cover this Profit line.
Recommended caused proof for that owner: a retained nonzero axis -> zero-range
walk versus a fresh same walk; expose ALL property bits/signatures, exact
bounds and pixels, with a genuine nonzero-translation control still red.
Then decide exact-zero canonicalization in UI or signature, keeping every
nonzero/content/geometry/pixel law. No arbitrary-small-number normalization,
tolerance, dropped assertion or parent Kept/UI edit is taken in HCT1.
Main254's explicit `--fast` then passes (root35212, native admission41.33%,
compile5s, maps regenerated, Stale0firm/223soft). The guard edits restore;
the root is reaped. The helper reads the frozen picked logs independently.

## Finding and calls

Reality first: a currency reform changes the unit on the money axis. It changes
neither the number of homes nor which household can obtain the last home. The
reported difference is a numerical defect, not an economic response to a new price.

Main `3f045f47b` has exact nominal budgets in both allocation signatures and
exact nominal rent/recurring costs in both offer signatures. A group's first
rotated cell key determines its position. A final-bit split can therefore move
an entire group. The emergency doubling still includes a vacant paid half where
`n > 0`, even when the vacancy is a subtraction residue.

- ★ Both matching passes group by physical attributes, exact eligible edges
  and the complete ordinal preference profile, including ties. Demand keys use
  a row and offer keys a column of the same profile. The graph consumes utility
  only as an ordering, so these are the actual equivalent choices. Nominal money
  is no longer an identity. A common monetary scale was tried and rejected:
  the caused 48-rotation fixture below exposes its own unit-dependent boundary.
  The score formula, budgets, asks, bills and quantities remain unchanged.
  Resolve last-bit utility ties with the existing packing bound on the final
  cost subtraction's operand magnitude, `abs(score) + costPenalty`; this also
  covers cancellation. Each tie class stays within its highest score's summed
  arithmetic bounds; nonfinite scores keep their exact order.
  Both graph edge sorts consume these same ranks, then the original rotated key,
  so a representative cannot reintroduce a last-bit preference after grouping.
- ★ Emergency graph membership uses `FamilyModel.packingRounding` against the
  original source quantity, including the five-to-one group's source and later
  doubling guests. A subtraction residue represents nobody; retaining it as a
  graph node can change everybody else's served order.
- Keep every conservation, money and save guard, including HO1's `stillCrowded`,
  unchanged. No saved field changes and no save format change are needed.
- ★ Retained/completed free-offer subsets resolve their subtraction against the
  original class stock before rebasing `Offer.count`. Host places and `giveUp`
  use the same eligible room, measured against the original lease's doors and
  households. A discarded host residue cannot dilute real hosts' share.
- ★ As the queue row directs, DenominationCheck measures an emptied shop till's
  difference against the larger of its closing balance and that month's sales
  takings, in the reformed unit, with the same relative band. A last subtraction
  from takings is not an economically different cash holding because its tiny
  residue is large relative to itself (MKR2 D2). All other money comparisons,
  model affordability, money audit, stock and save checks remain unchanged.
- Delegate main's reproduction and mechanism diagnosis to `HCT1-trace` in its
  own detached worktree through MemWatch; its report is limited to 15 lines.
  The builder keeps the decisions, diff review, records and commits.

## Checks and evidence

- Main `--fast`: compile green (139 s), maps regenerated with no changes,
  Stale 0 firm findings. Baseline named checks and regression mutations pending.
- Main's DenominationCheck reproduced all 19 known reds: twelve HO1 world-city
  rows and seven decade rows, no new red (helper's gate-box suite, 39.1 s).
- The new HousingChoiceCheck section is red on the unchanged model:
  `one ULP of a paid door cannot change either free guest's share` reads .25
  against 0. Its zero-vacancy, real-vacancy, exact resident/rent and conservation
  assertions pass. This is the required old-`n > 0` mutation before the mend.
- The new DenominationCheck section, called against the still-compiled original
  model before compiling the mend, is red on all three grouping assertions:
  normal equal-budget shares differ by 1 home, completion shares by .5 home,
  and equal offered costs by 1 home. Actual rental bills pass. This is the old
  exact-key mutation; scratch launcher `target/Hct1Keys.java`, PID 27044.

The baseline and measured candidate sizes (main `3f045f47b` and candidate
`9e919e9a1`, before the later active-demand guard, the harness's own fixtures):

| When | Relative gaps before | Relative gaps after |
|---|---|---|
| World city, a year turned on | Card YTD money 5.4e-10; tonnes 1.1e-9; lanes money 5.4e-10 | 1.4e-16; 0; 1.4e-16 |
| With its second year turned | Output 3.68e-7; annual output 8.88e-8; rent 3.89e-6; currency 4.25e-9; bank 1.27e-6 | 6e-16; 2e-16; 1e-16; 0; 1e-16 |
| With prices moved | Card YTD money 5.2e-7; tonnes 7.6e-7; lanes money 6.2e-8; plain-times-scale cross-check 2.3e-5 | 7.3e-16; 0; 5.6e-16; 1.8e-16 |
| A decade on, output | 5.89e-6 | 1.35e-5 |
| A decade on, annual output | 2.35e-6 | 4.96e-5 |
| A decade on, rent | 4.97e-6 | 1.16e-7 |
| A decade on, price level | 9.47e-6 | 2.70e-6 |
| A decade on, currency | 5.73e-6 | 2.10e-5 |
| A decade on, treasury | 2.20e-7 | 2.26e-6 |
| A decade on, bank | 1.38e-7 | 2.72e-4 |

Main HousingChoiceCheck is green (0.4 s harness time). Main has no monthly
clearing timing hook; a separate read-only helper captures actual monthly
inputs for a paired measurement of the same clearing inputs before and after.
The prior trace's first splits are MKR2's month 137 (+16), emergency splits at
+14 and +57, and HO1's world fixture at +2 after July's reform. The baseline
named run reproduces the exact nineteen recorded red sizes; it does not enable
the optional per-month trace and does not claim a newly measured first split.

First mend run: the four new bare grouping assertions pass and all twelve HO1
world rows pass. The seven decade rows remain red: output 1.34e-7; annual output
2.89e-8; rent 8.75e-9; price level 4.47e-7; currency 3.15e-7; treasury 1.57e-9;
bank 5.17e-8. This is intermediate evidence, not a ship verdict. `HCT1-perf`
also traces the first remaining split after saving its unchanged-main timing
inputs. No outstanding HCT1 row is excused as a known red for shipping.

HousingChoiceCheck after the mend: green, including HO1's paid-excess and
`stillCrowded` sections, all prior conservation assertions, exact unaffordable
edges and the new paid-door/guest residue contrasts. Compile 208 s, local suite
under the script's 85% admission rule, Stale 0 firm findings. The extra later-guest
fixture tries 48 prospective first keys, compares the same actual waiting cells
with and without census dust, and requires a guest above the census's own bound
to remain placeable. Source keys, not a fixed enum position, cause the condition.
- New DenominationCheck section causes rationed normal and residual emergency
  allocations with equal budgets reached one ULP apart, and equivalent offers
  with one-ULP rent/recurring differences, over 24 rotations and five money units.
- New HousingChoiceCheck section contrasts no vacancy, a one-ULP paid-door
  residue and a vacancy above the model's own packing bound. It checks free
  guests' shares, real paid vacancy, exact resident household/rent retention,
  physical doors, household accounting and rental bills.

Fresh current-source trace (the later local compile, after host/free-subset
guards): all twelve world rows still green; three decade rows (rent, treasury,
bank) now green. Four remain: output 1.80e-9; annual output 1.81e-9; price level
1.74e-9; currency 4.55e-9. This supersedes the first intermediate seven-red
run. The old month-137 split is gone. `HCT1-red` reads a maximum housing-count
gap 2.27e-12 at month 170 (+49), 1.49e-9 at 171, and 5.61e-8 at 175. An end-month
gap alone does not establish the cause; the helper prepares a per-phase
comparison around 169–171 before any further model mend. Parent's named
`--here DenominationCheck` began at 80.86% committed, PID 1053180 (Bash), with
`-Ddenom.trace=true`; no standalone probe ran beside UX11's gate-box dry run.

The hard-budget refinement's own counterexample is now caused: the new bare
DenominationCheck cases both fail by .5 of a home on the first guard. An
incompatible studio's ask straddles the child families' almost-equal budgets;
an incompatible child family's budget straddles almost-equal studio asks.
Neither is a real purchasing boundary, yet the original all-opposite rank key
splits the group. ★ Refine only by actual `suitable && affordable` graph
adjacency for the current pass (including emergency completion). This preserves
every genuine exact budget boundary and prevents an impossible placement from
creating a new priority class. Actual budgets and bills remain unchanged.

The added host-room section is red on the old room builder: a census-sized host
residue receives a guest, and both that residue and a genuinely incompatible
host can change another allocation by .5 door. All prior household, rent,
funding and stock checks pass, as do the fixture's exact small-host claim and
its four-household/three-door accounting. ★ Skip new free-host offers at the
original census resolution (fifths for sharing groups), and name temporary
rooms by actual home and host size/paid-half kind. Their identity must not be
their position in a list: a new unfit node can renumber every later tie key.
Existing leases, household quantities, funding and bills are retained as held.

The original fixed grid has a further caused failure: adjacent budget, rent and
recurring-cost sums on the grid boundary each part by .5 home (the two unfit
boundary cases are green with actual eligibility). The fixture uses
`MONEY_GROUP_STEPS` to put equal sums either side of its half step, over the same
five units/24 rotations. ★ Build one sorted catalog of the clearing's actual
monetary amounts and join adjacent values within the widest's billionth (at
least its arithmetic resolution). Signatures use those bands' ordinal identity
in both passes. A fixed grid's origin must not split one economic amount. This
is grouping only; every original budget, ask, recurring bill and lease is kept.

Monthly clearing timing before (read-only `HCT1-perf`, main `3f045f47b`):
24 exact post-month inputs from DenominationCheck's city, months 121–144
(its 120-month warmup begins at month 1), including original leases and sitting
cells. Dataset SHA-256 `5934c8f53288b3dc86b53e4802004f6186c10eb77b4aa8a632ce46be24ada6ca`;
3,116 demand, 768 offer and 10,121 retained rows. After 240 warmup clears, nine
rounds/216 measured clears take 212.378401 ms total; median 24-clear round
20.476400 ms, **0.853183 ms per clear** (round range 17.843700–43.294901 ms).
Only `HousingChoice.clear` is timed, using `-Xms32m -Xmx512m`. Saved input,
probe, full instructions and original model bytecode are in helper worktree
`hct1-trace/target/HCT1-perf-*`; final model must replay that exact input.

Latest candidate (adjacent-value bands and stable emergency room identities):
HousingChoiceCheck is green, including all original conservation and funding
guards and the paid-door, guest, host-room and unrelated-host counterexamples.
DenominationCheck's nine bare served-order assertions and all twelve world-city
rows are green. The changed decade city leaves seven reds: output 1.35e-5;
annual output 4.96e-5; rent 1.16e-7; price level 2.70e-6; currency 2.10e-5;
treasury 2.26e-6; bank 2.72e-4. These supersede the intermediate figures above;
their disposition is still under investigation, not a claim of rounding noise.
Kept logs: `target/HCT1-choice-final.txt`, `target/HCT1-denom-final.txt`.

The preceding candidate's phase trace isolates an upstream ownership boundary:
at month 171, EI raw owners part by 1.62994e-9 while raw households part by
1.14e-13. Undoing HomeMarket's actual one-ninth default removes the owner gap
to 2.01e-12, before projection attenuates it to 1.49054e-9 renters. Eligible
housing graph traversal agrees in that default block. This establishes the
owner/default boundary, but not yet the upstream cash first cause; HCT1-owner
prepares the final-model boundary trace before any queued disposition.

Final clearing timing (candidate `9e919e9a1`, merged main at `52f5faeb8`):
the identical saved inputs, compiled probe and JVM limits take 138.048400 ms
for 216 measured clears, median 24-clear round 11.730100 ms, **0.488754 ms per
clear** (range 9.769200–30.418700 ms), against main's 0.853183 ms. The saved
inputs remain unchanged and their SHA-256 agrees. Launcher PID 49752 admitted
at 78.71% committed and exited 0. Logs are
`hct1-trace/target/HCT1-perf-final.{out,err}.txt`; only clearing is timed.

After merging main `73ec4f53b` (UX11, 0.9.248), `--fast` is green: compile
132 seconds, regenerated maps, Stale zero firm findings (220 soft). Parent
PowerShell PID 25920/Bash 1104053 admitted at 77.60% committed and finished;
`target/HCT1-fast-final.txt`. The selected set remains 19/292, not ALL; there
is no dry run owed for that pick. Ensemble awaits the required stranger's SHIP.

The final-model phase observation supersedes the intermediate default-path
attribution. It observes 100 default-twin cycles, months 122–221 (700 paired
phase rows), with no bus-fixture overlap. At m180 the maximum owner-position
gap is 4.45031e-11 opening, 4.42970e-11 after live routing, 6.14898e-11 after
payment (arrears), then 4.53714e-9 after HomeMarket. The affected working
couple's owned-home counts are 13.360626871592929 and 13.360626867055785;
its unfunded bills are both zero and arrears differ only 4.26e-16. A one-ninth
default of the largest observed arrears gap cannot produce the new owner gap.
At m204 another owned-home gap grows from 8.08363e-7 before HomeMarket to
1.02110e-6 after it. Incoming rental demand is downstream of that boundary.
Parent and observed runs reproduce all twelve green and seven red values
exactly. The source/trace establishes the owner purchase boundary; the exact
executed purchase branch is still being observed before any known-red transfer.

Selected suite on the box (`1e6d186cb` model, local uncommitted notes only):
compile 17 seconds, returned after 641 seconds; PowerShell PID 32692/Bash
1116885. HousingChoiceCheck remains green; Denomination's nine bare keys and
twelve world rows pass. The initial verdict is 4: the seven
older denomination rows, three MonetaryCheck effect/timing bounds, PriceLevel's
twin-town/real-import/retail-cash comparisons, and three Kept redraw/reuse/issuer
fixture lines require disposition. Logs: `target/HCT1-pick-final.txt` and
`target/checks/`. Eleven starts were held for box CPU, with no memory refusal;
both selected display checks used Monocle and none skipped.

★ The ordinary selected-run admission waits were ended before any JVM start
(PIDs 12700 and 5044). The fast compile/maps/Stale had already passed, so the
same 19 names from `tools/pick.sh` were dispatched through `tools/check-box.sh`,
which invokes the normal `batch-check.sh` on the box. Exit 9 never ran a local
fallback. This keeps the orchestrator's new 80% laptop limit while the standard
runner still admits at 85%. The focused purchase diagnostic follows the same
box-only route; optional scratch mutation replays separately wait below 80%.

Final-section mutation replays are complete, each admitted by a fresh
`Get-Counter` reading below 80%, with no heavy box job. Original HousingChoice
bytecode from `3f045f47b` is loaded ahead of the final DenominationCheck section:
all eight order assertions turn red (normal 1, completion .5, offered costs 1,
two incompatible boundaries .5 each, three grid boundaries .5 each); the actual
lease-money row stays green. PID 24984, exit 1, no exception. A scratch copy of
the final HousingMarket changes exactly one condition back to `n > 0`:
compile PID 25496 exits 0, then PID 50744 exits 1 on the paid-door assertion
(.25 against zero), with the other rounding guards green and no exception.
Logs `target/HCT1-old-{key,n}-final.{out,err}.txt`; scratch sources, classes and
the admission runner are under `target/`. Production sources/classes are
unchanged. Parent admission/run PID 12144 is finished.

The focused m180 purchase trace excludes the suspected nominal closing-slack
guard: its 20 executions per side all allow the same asks. All 56 asks and eight
grouped positions are accepted in each twin, with no cash, room or ownership
reject. Before loan rationing, the affordability distribution already receives
different savings means: 1.1299824827491658 and 1.129982456636768 original
dollars. Its resulting new purchases differ 4.53558e-9 homes, accounting for
the later owner gap. This is a valid response to already different cash, not
proof of a loan or purchase-guard bug. The earlier cash source remains under
investigation; no known-red transfer is based on the excluded guard.

The additional normal-clearing fixture is red on the current candidate:
an input below the full census's packing bound can become a real group's first
rotated key, and a below-bound budget can partition equivalent paid offers
through OfferSignature's eligibility bits, moving .5 door. The existing tiny
incumbent's household/rent bits, original census accounting and every earlier
HousingChoice assertion pass. Kept box log:
`hct1-trace/target/HCT1-owner-normal-check.txt` (compile 13 seconds, returned
46 seconds, parent PID 18108/Bash 1147184). This is an own-code membership gap;
the normal and completion passes need the same original-census participation
guard before grouping and exact-eligibility signatures. It is not evidence for
an outside-batch cash exemption.

★ The shared Grouping now defines active demand against
`packingRounding(sum(original Demand.count))` in both matching passes. Only
active demands enter groups or supply OfferSignature's exact eligibility bits;
below-bound input census rows also supply no budget to the monetary catalog.
Budgets of real original census rows still define its scale, including retained
claims. No count, remaining-need array, bill or claim is zeroed by this guard.
Original per-stock vacancy guards stay in place; no wider stock cutoff is added
that could erase an independently resolved real door vacancy. The positive
tiny incumbent fixture specifically protects the existing household/rent bits.

This mend's `--fast` passes: compile 98 seconds, maps regenerated, Stale zero
firm findings (220 soft), PID 30888/Bash 1151121 admitted at 79.76% committed.
The post-mend sequential HousingChoiceCheck/DenominationCheck pair is pending
on the box while UX7's gate runs; its exit-9 laptop fallback is declined.
The old cash trace and timing numbers above remain evidence of their named
earlier model, not attribution or timing of this changed model.

The adjacency-width strategy has a caused unit boundary too. With widest 2,
budgets/asks A=1 and B=1+2/1e9 lie inside the same band at units 1, 10, 100 and
1000, but outside it at 1e6. The full named DenominationCheck, with its new
actual-clear 48-rotation fixture, is red by 1 household for demand priority and
.5 door for offered allocation. Exact affordability, positive incumbent bits
and census guards stay green. It exits 4 (two new assertions plus the seven
older rows); log `hct1-trace/target/HCT1-denom-active-node80.txt`, parent PID
17132/Bash 1176462. Compilation's 452 seconds include memory admission waits.
The temporary 80% runner edits are restored; no monetary/check law was changed.

★ Replace approximate monetary identities with the allocator's actual ordinal
choices: physical attributes, exact eligible edges and the complete preference
order including ties. `score` includes cost/budget, so physical attributes and
affordability alone are insufficient. The graph uses score only for ordering
row edges; its completion cost counts loss of normal placements, not utility
magnitude. A group's representative must preserve every member's choices and
preferences. Original score, affordability, bills and retained claims stay as
they are; no second numeric monetary cutoff will be added to move this defect.

Main 0.9.249 (`62a04e49b`, UX7) is merged at `e193675d9`, source unaffected;
generated indexes will be regenerated. The orchestrator reserves the box for
SFP1 until about 23:20. One named laptop check at a time uses temporary stricter
admission guards: Get-Counter below 80% before Maven and every top-level Java,
plus the same bound before AllChecks starts each child. These temporary edits
are restored in `finally` in the checkout running each check; original bytes and owned PID
recovery are also saved in its `target/HCT1-admission-*` files. None is shipped.

The preference-profile model's fast check passes (compile 83 seconds, maps
regenerated, Stale zero firm findings, 223 soft). Its full HousingChoiceCheck
passes, including the new normal-demand, paid-door, host-room and later-guest
sections. The named DenominationCheck completes with three direct failures:
the incompatible-family studio, rent-sum and recurring-sum cases each move .5
door. Exact raw score ties are themselves unstable in the last bit after a unit
change; the profile must resolve utility arithmetic's rounding too. Five older
decade assertions remain red. This intermediate candidate is not ready.

Read-only source review by HCT1-owner confirms the profile contains every
physical/suitability field and complete eligible order needed for the graph's
quotient, including completion's original residual capacities and normal-cost
classification. It also identifies raw-score tie arithmetic as a remaining
unit-invariance risk. The utility-rounding mend above addresses that risk;
hard affordability is still compared exactly before a score is admitted.

The utility-rounded profile passes all nine original key assertions, the new
48-rotation former-band-edge fixture and all twelve world-city rows. Seven
older decade gaps remain: output 9.88e-7, annual output 4.35e-7, rent 4.87e-8,
price level 1.58e-6, currency 4.20e-6, treasury 7.65e-9 and bank 2.38e-7.
Kept log `target/HCT1-denom-ordinal-rounding.txt`, box round trip 59 seconds.
These are measured sizes, not yet grounds for an outside-batch exemption.

The same saved 24 inputs give this intermediate profile a median .938483 ms
per clear (22.523600 ms/24, 223.098300 ms/216), slower than main's .853183 ms.
★ Omit inactive demand rows from profile storage and offer-column hashing:
they are uniformly unavailable and cannot distinguish any offer. This removes
work, not an edge or capacity. No faster timing is claimed until measured.

The helper's bound review identifies two further analytical counterexamples:
neighbor-to-neighbor overlap can chain into an over-wide tie; a nonfinite
area penalty can make both the score gap and its error infinite. The new
actual-clear fixtures are run before their mend. ★ Bound each class against
its first/highest score and preserve exact ordering for nonfinite scores.
The dimensionless tie policy applies to all physical classes: a physical-versus-
cost preference within the final subtraction's arithmetic bound is unresolved,
while a difference outside it retains its order. Physical attributes still
remain in both signatures, and a separate two-budget fixture protects different
cost sensitivities' genuinely different preferred homes.

Both analytical counterexamples reproduce as the only two new assertion
failures in the full HousingChoiceCheck (box return 21 seconds, compile 13):
`a negligible bridge cannot erase the endpoints' strict preference` and
`an infinite area penalty never ties a finite alternative`. The different-
budget preference guard and every earlier assertion pass. Kept log:
`target/HCT1-choice-ordinal-counterexamples.txt`. Neither fixture nor premise
is moved by the following anchor/nonfinite mend.

The bounded-class/inactive-row candidate's `--fast` passes (compile 79 seconds,
Stale zero firm findings). Its one fixed-sampling replay gives **.811379 ms per
clear**, median 19.473100 ms/24, total 154.618700 ms/216, range
5.869000–23.366900 ms/24; main's median is .853183 ms/clear. Snapshot SHA and
sampling are unchanged. PID 41308, admitted at 77.16%, exits zero. I mistakenly
allowed this short manual probe after status reported DM5's gate; it had exited
before the mistake was corrected. No further manual JVM is started while the
gate runs; only fast and one-name checks are used under the 80% admission bound.

The bounded-class mend's full HousingChoiceCheck is green: both newly caused
bridge/nonfinite assertions and the different-budget preference guard pass,
along with every existing household, door, budget, rental and tenure assertion.
Compile 64 seconds; the box identifies the check as too short for its trip,
so the laptop runs this one harness, admitted below 80%.

## For the manual

A reform changes the money unit only. Households keep the same priority for
homes and the same share of a rationed home. A rounding residue is no additional
household, door, group or guest. No manual files are changed in this batch.
Hosts give up space only for guests whose placement is actually accepted.
