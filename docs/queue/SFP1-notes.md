# SFP1 — The sector flow counts the power sold (with FRW1 and AU1)

Builder: Codex (GPT-6.1-Sol). Branch `batch/SFP1`, cut from main
`149f4ad1a`. Requirements: the SFP1, FRW1 and AU1 rows in `QUEUE.md`,
FC2b notes sections 3 and 8, and RES3 notes.

## SFP1: the power sold

Main `149f4ad1a` reproduces the two recorded SectorFlowCheck failures at
month 61 (native builder verdict 3, known reds). The additional catalogue
fixture causes finished generating works explicitly, including the Pulp Mill,
instead of relying on a played city's investment timing. Final figures and
the green regression verdict follows below. On unchanged main with this
fixture, month 6 finishes every generating works and establishes a positive
tariff. Iron & Steel's 14,400 kW books powerSold 288.558874327 D$ thousand,
and Wood Products' 13,500 kW books 270.523944681; each flow is short by exactly
that power revenue, including after reload. At month 9 the same standing
works have a zero tariff, zero power revenue and zero gap. The fixture's
positive-tariff, native surplus and finished-works premises pass on main.

The fixture-only builder run exits 4 with fourteen failing assertions: the two
existing lines and twelve new paid/reload row-and-total failures. Every fixture
premise and unpaid assertion passes. Red logs are kept in the power helper's
`target/SFP1-power-red2-checks/`.

★ Add the statement's saved `powerSold` as a null-good output with home
revenue and uncounted units, in the same way as the existing work rows. The
screen's work branch calls its shared `outputWords` helper, which names the
grid-power row itself. No model ledger or production figure changes.

Review kept the catalogue-derived coverage and both tariff sides. It moved the
caption assertion to the JavaFX harness: loading SectorScreen by reflection in
the model-only SectorFlowCheck would introduce a JavaFX runtime dependency.
Two development compiles stopped before running the model check: the new
fixture first passed a double to an integer consumption setter, corrected by
rounding its excess-demand requirement upward; the temporary caption assertion
then referenced a package-private screen type, removed as above. Neither is
reported as a model-test result.

Final power helper run: `./batch-check.sh SectorFlowCheck`, exit 0, one
passed and zero failed; maps regenerated and Stale had zero firm findings.
It ran locally while the box was reserved, after waiting at 85–87% committed
memory. The adopted tree is exactly that tested tree. Its baseline, red2,
green2 and memory logs plus the helper report are copied under
`target/SFP1-evidence/power/`. The two SFP1 lines are removed from
`docs/notes/known-reds.txt` in this mend.

## FRW1: the rent weights on load

The source differs from the queue's historical account: RES3 already carries
an exact family weight for typed rents. Live `updateWorkforce` always calls
`clearTypedHousing`, activating the housing market and billing typed weights.
`FamilyModel.house` is now called only by the rebuild, never the live month.
Native founding's inactive market has zero weights. Save format and its floor
are both 67, introduced by RES3, so the old positive untyped path is not reached
by a supported native city. The historical FC2b red is not reproducible honestly
on present main by manufacturing an inactive market with positive weights.

★ Regression only, using real typed takes/billing with carry dust and an
ordinary save/load continuation; no Game or save-schema change. An initial
recommendation to reuse the extras family key and retain missing-key
subtraction was superseded by that reachability evidence. Changing the
unsupported fallback would add work outside the present cause. Existing old
format refusals and native founding behavior remain. Results follow.

The empirical native fixture starts from ParkingCheck's mixed rental city at
month 19, adds family apartments and studios, and migrates 450 residents.
After exactly two presses, at month 21, it has total
837.5040493078409 (`408a2c084b00e5fc`), studio 41.55161678216829
(`4044c69b60f3ab35`) and family 795.9524325256727 (`4088df9e94f1ab4a`).
Total minus studio is 795.9524325256726 (`4088df9e94f1ab49`), one ulp below
the actual family half. Both readers and the file retain the exact weights
on unchanged main. The shipped fixture uses two presses and asserts this
condition rather than searching for a month that happens to carry dust.

The empirical continuation failed because the new fixture omitted restoring
ParkingCheck's harness-only investment hold after load. That control is
explicitly unsaved, and ParkingCheck's own reload reapplies it. Applying the
same fixture inputs to both loaded twins preserves the exact-bit and native
audit assertions; it changes no production or save behavior.
The exploratory `SaveFileCheck` run finished with fifteen new continuation
failures from that omitted control, and all preexisting assertions and new
opening/file/founding assertions passed. The next fixed-count test initially
reapplied the hold to both readers' cities and continued both with the live city.

The next fixed-fixture run proved ordinary `loadGameSave` continuation at
months 22 and 23 bitwise, with both native money audits closing. Ten remaining
new failures came only from advancing the low-level `loadGame` reader after
initializing a founding city. `loadGameSave` rebuilds the runtime with
`buildWorld` and initialization before calling that reader; a direct reader
call does not clear/rebuild that state. ★ Keep its opening-bit coverage and
the supported wrapper's full continuation. The additional raw-reader
continuation was outside that method's contract. No preexisting assertion or
requested ordinary continuation/audit assertion is removed, and Game stays
unchanged.

`ReloadCheck` passed, builder exit 0, in 495 seconds on the laptop; Stale had
zero firm findings. Its log has a trailing autosave-history rename warning
after "All checks passed", naming only `reloadcheck-earth` scratch. Source/log
inference: the harness calls `System.exit` without a final `awaitSaves`, while
TempDirs' shutdown hook removes its PID directory and SaveWriter is finishing
the history file. `saveForQuit` waits for production quit. Record this as
scratch shutdown noise, with the passing verdict and warning both retained;
it needs no FRW1 production change or extra replay.

Final `./batch-check.sh SaveFileCheck`: exit 0, all assertions passed on the
laptop, Stale zero firm findings. `ReloadCheck` also exited 0 as above. The
ninety-line harness regression is the only source diff for FRW1;
Game and the save schema are unchanged. Reports, all exploratory/final logs
and final suite verdicts are copied under `target/SFP1-evidence/rent/`.
The stale FRW1 SaveFileCheck approval is removed from known-reds.

| month | total | studio | family | result |
|---:|---:|---:|---:|---|
| 21 | 837.50404930784090 | 41.551616782168290 | 795.95243252567270 | one-ulp subtraction dust; file and both opening readers exact |
| 22 | 836.26062147004050 | 41.218126054334995 | 795.04249541570550 | supported live/load twins exact; audits close |
| 23 | 837.10313106608200 | 40.890573501508480 | 796.21255756457360 | supported live/load twins exact; audits close |

## AU1: the auction chart's drawn figures

The comparison must include rendered geometry and exact formatted text, and
the draw must consume the same prepared values. Whole-pixel rounding would
miss changes in antialiasing. OpenJFX 21's own
[Polygon](https://raw.githubusercontent.com/openjdk/jfx/jfx21/modules/javafx.graphics/src/main/java/javafx/scene/shape/Polygon.java),
[Polyline](https://raw.githubusercontent.com/openjdk/jfx/jfx21/modules/javafx.graphics/src/main/java/javafx/scene/shape/Polyline.java)
and [Line](https://raw.githubusercontent.com/openjdk/jfx/jfx21/modules/javafx.graphics/src/main/java/javafx/scene/shape/Line.java)
convert their geometry to floats for their drawing peers. That is evidence
for a shared float-coordinate representation, rather than an arbitrary
tolerance on raw auction amounts; label layout still needs its actual drawn
values. The helper's proposed implementation and red/green results follow.

The unchanged-main KeptCheck run reaches an existing unrelated retention red
before the AU1 watch: "nonrepeating content blocks still hand back at least
three in four of the nodes drawn again", one reading at 32.7%. The origin is
section 38, Build → Safety (seen later in the progress report): the next month
removes prison/prisoner cards and adds officer/street cards, with 202 nodes
new on the page and 200 gone. The held-still draw creates zero nodes and fresh
page equality passes. This is changed month content, before section 64 or
`pictureSpots` executes. Its exact assertion part is already approved in
known-reds to queued `HT1-H`; FS4 has shipped and is not used as an owner.
The result stays separate from the auction chart's finding. No other fixture
or retention bound is changed.

The same baseline also hits the preexisting Profit-page hover premise:
"Profit page: a policyRow was found on the page of this city, to put the
pointer on". Main's known-red record already names `HT1-H` for that exact
assertion part (plain-main UX2 reproduction, 2026-11-30). It is kept separate
from AU1, with no unrelated hover fixture change.

Main `0f89da9c0` reproduces AU1 on Borrow's own native city. At months 2–4
the raw ask-face value is 4,313,910,641, at month 5 4,313,910,650, and at
months 6–7 4,313,910,642. The chart paints at months 5 and 6 only, both wasted: all six
consecutive 1380×240 rasters are exactly identical, and all six kept/fresh
rasters are exactly identical. Fair and stop stay 0.13379902074047045 and
sold equals face. Identity, held-still quiet and full-page fresh equality
pass. This is two wasted months on present main, versus the older brief's
three; the underlying cause remains raw `Auction.Result` invalidation.

★ For the new steady own-city watch only, zero natural repaints is valid.
Keep its strict unchanged-frame quiet and exact fresh-equality laws, preserve
all existing played-city positive-paint assertions, and cause the positive
case with deliberate geometry/text mutations that move pixels and must paint.
An unconditional natural `repainted > 0` on this new fixture would be satisfied
only by the very wasted paints AU1 removes. No conservation/save or existing
positive assertion is weakened.

The completed main baseline call exits 4: native KeptCheck ran 3,243 seconds,
four assertions failed (AU1, the two existing HT1-H cases, and the independent
Partners controlled-pixel case below); compile, Maps and Stale passed.
The helper's watch diff was reviewed: only the new own-city chart gets exact
rasters and diagnostic sale/paint fields, with full-page fresh equality kept.
After every owned job ended, the parent fast-forwarded that worktree to
`b553395b0` before the production fix, preserving its watch patch. Main's
engine remains `0f89da9c0`; the later merged GB8 commit is records only.

On integrated main `883902655`, AU1 replaces raw Result/bidder invalidation
with immutable drawing commands. The equality comparison and painter consume
the same geometry and exact displayed text, including the current Money
formatter. Lines, polygons, the total and dot use the float coordinates their
JavaFX peers draw; label layout retains its actual doubles. The four bid
bands, axes, fair/ceiling/stop marks, branch choices, colours and words remain.
Every telling retains the latest raw inputs for a later resize. The same
tooltip is refreshed independently when only its displayed detail changes.

★ Divide the vertical coordinate by face before applying the fixed 1.4 scale.
The mathematical axis is unchanged, and its zero/half/whole-face label
positions no longer acquire cancellation dust as face moves. This is a
shared drawing representation, not a money epsilon or whole-pixel bucket.
Keep all existing played-city positive repaint assertions; only the newly
added steady own-city watch can legitimately paint zero of six months.

The focused native gate-box check passed in 17 seconds: 122 AU1 and four
SFP1 assertions. A 0.0777893-pixel dot move changed 595 pixels while every
displayed label stayed identical. Unused fields, raw face/bidder dust and
tooltip-only changes had zero changed pixels and zero chart paints. Four
fractional/narrow/wide resizes repainted and matched fresh exactly. Geometry,
each bid band, current formatter text and short/fill states have caused
positive controls. The actual SectorScreen output rows show their Out's
name, total money and appropriate power/work caption without a Good.

The temporary focused selector was removed before freezing the two source
files. Review additionally made the SFP1 name/money assertion inspect the
row header alone, so its matching caption cannot satisfy the name assertion.
That stricter final form is covered by the full KeptCheck, whose result is
recorded below when complete. The frozen source blobs are
`c5e79e6f0391cd8c7f100fe2e80f5b5de94d041e` (FinancesScreen) and
`4efe418f0d1a308b6357e589f0acd15a2a5eeb8b` (KeptCheck); the parent's
adopted copies match both. Focus, fast and frozen-source evidence is retained
in the chart helper's `target/SFP1-chart-phase2-{focus,fast,frozen}/`.

## PJC1: historical controlled Partners finding (retired)

A separate unshipped PJC1 draft, ID checked unused by
`tools/batch-id.sh`, recorded the strict section 103 BF1-K Partners probe. It changes only
three `Join.share` values; both chart dimensions match, and state 1 differs
by three pixels while the other four states match. It calls no game, month,
save or load method. PartnersPage, KeptBench and committed KeptCheck are
unchanged between the tested model base and the later main records commit.

★ Keep this exact law and input sequence. No current known/queued class
matches, and no node attribution, channel magnitude or load cause is proved.
Queue a trace-and-mend in `PartnersPage.CurveChart` rather than relax the
comparison, call it timing noise, or change unrelated code in SFP1.
The former FB2 direct-triangle-points remedy is already present. The brief
gives the five input triples, fixed 877.3×250 chart, source methods and next
diagnostics. Source-only classification and baseline evidence are retained in
`target/SFP1-evidence/auction-main/`.

Current disposition, 2026-12-01: the final 0.9.238 KeptCheck passed, and the
fresh native gatebox KeptCheck on merged 0.9.246 also passes. The controlled
Partners case has exactly `0 0 0 0 0` differing pixels with its size and exact
comparison laws intact. PJC1 is not a current reproduced red; its unshipped
brief is retired from the branch and archived as
`target/SFP1-evidence/auction-main/PJC1-unshipped-draft.md`. No queued or
known-red PJC1 row is carried in the ship file. This records the measured
current result, not an invented mechanism or a Partners code mend.

## Decisions and validation

- Merged main `0f89da9c0` (FC3, 0.9.237) after it shipped. Only the two
  generated aggregate indexes conflicted; retained main's copies and will
  regenerate them from the combined sources. No production source conflict.
  The final integration checks run on this merged model, separately from the
  component proofs against `149f4ad1a`.
- `./batch-check.sh --fast` on the combined FC3/SFP1/FRW1 tree: exit 0,
  compile passed, maps regenerated and Stale had zero firm findings. Kept in
  `target/SFP1-evidence/merged/fast.txt` (owned runner PID 28572, finished).
- Regeneration preserves the generator's empty-label rows. Full diff checking
  flags five shifted rows' existing trailing spaces in `docs/harnesses.md`;
  main and this branch both have 41 such empty-label rows. Source, notes and
  known-red record diffs are clean. Generated output is kept as produced.
- Merged-model named call on `9c802da3c`: `SectorFlowCheck SaveFileCheck
  ReloadCheck ReadPathCheck IndustryViewCheck`, exit 0, five passed, none
  failed. It ran locally while PL1's ensemble occupied the box, admitted at
  81% and holding ReadPathCheck's start at 85% until below the ceiling.
  Maps regenerated and Stale had zero firm findings. Kept under
  `target/SFP1-evidence/model/` (owned runner PID 37472, finished).
- Merged main's later GB8 queue record `5514bd914`. It changes no model or
  harness source, so the preceding model verdicts remain applicable.
- On the orchestrator's instruction, merged `883902655` (0.9.238: UX4,
  UX8, FAR1, KT4 and KT3) at `a35c98d27`. Four generated indexes conflicted;
  kept main's copies pending regeneration. The two power-caption changes
  merged cleanly while retaining the new formatter code. CLAUDE's only
  changed instruction text is its interface-file count. The helper's idle
  worktree was fast-forwarded and its watch patch reapplied cleanly with a
  three-way apply; no production chart edit was lost. Current figures must
  use Formats/ui/Money. Prior model results remain recorded on their actual
  earlier engine; affected checks will be rerun on this model.
- `--fast` on 0.9.238 plus the SFP1/FRW1 mends: exit 0, compile passed,
  combined indexes regenerated and Stale zero firm findings. Kept at
  `target/SFP1-evidence/merged-0238/fast.txt` (owned runner PID 45416,
  finished). The queued chart resume is waiting on the launcher's configured
  15-session ceiling; that ceiling is not bypassed.
- The repeated five-model call on 0.9.238 completed green: SectorFlowCheck,
  SaveFileCheck, ReloadCheck, ReadPathCheck and IndustryViewCheck, five passed,
  zero failed in 1,334 seconds; Maps regenerated and Stale had zero firm
  findings. It ran locally while the box held PL1's dry run, with memory
  admission holds recorded. Kept at `target/SFP1-evidence/model-0238/`
  (owned runner PID 47604, finished). AU1's later UI/harness source adoption
  changed none of the model classes compiled for this call.
- Each mend has its own commit. No publisher records, game version, real save
  slots or manual files are edited.
- The source account is checked against main before each mend, using a fixture
  that causes the condition. Existing conservation and save checks remain.
- Worktree data paths name main's `earth-2.bin` and `world-1.bin` explicitly.
- Diagnostic helpers work in separate scratch worktrees and report in at
  most fifteen lines (contract section 4). Once the model was final, a
  separate MemWatch trace helper was prepared alongside the UI helper's
  long check; the native runners still enforce gate and memory admission.
- Initial unchanged-source `./batch-check.sh --fast`: exit 0; compile passed,
  maps regenerated without a diff, Stale reported zero firm findings. Log:
  `target/SFP1-evidence/initial/fast.txt` (owned runner PID 39476, finished).

## What is next

Current successor state, 2026-12-02 06:57: final integration is green on main
`53211b7ee` / 0.9.252 plus records. Fast passes (80-second compile, Stale zero
firm / 223 soft). Because UX12 changes shared KeptCheck, one post-merge native
KeptCheck is run: exit 0, 429 seconds, one passed / zero failed. Its genuine
saved-suite native rejudge also returns 0, zero NEW. AU1 122/122, SFP1 4/4,
Partners pixels `0 0 0 0 0`; all book comparisons pass. All own jobs have
ended, and all 808 source hashes and three record hashes retain parity.

The latest go is `20261202-063945-324-orchestrator-07c9`: merge, fast, ready,
with no new check only if none of our files move. That exception does not
apply to KeptCheck; its changed fixture is now verified. The integration and
records are committed/pushed first; the provisional marker is removed last
in its own commit, verified gone on origin, and readiness is mailed. The
orchestrator's gate is next. No ensemble, SFP1 dry run or other builder work
is owed. Older live states below are historical.

### Final UX12 integration, main 0.9.252

UX12 ships as 0.9.252; main `53211b7ee0246d0e7dcad3a54d073c05625223d1`
includes its records line. The latest go requires merging it and fast before
ready. Main changes only one of SFP1's six Java files, KeptCheck. Its central
walk now measures scrollable pages, the held-offer probe moves to commercial
Capital & owners, trade walks gain vault/door checks, and Money's new panel
walks substantially change the shared city's timeline. The AU watch, power
rows/captions, bothForms and its unique N3 label remain intact. Other five
owned Java files do not move. ★ Run one targeted KeptCheck after this merge,
not only fast: the changed shared fixture is materially exercised.

Production changes are screen/read/controller composition. SectorStatements'
bankBalance changes a label with the same FAMILIES figures; numeric writers,
save paths, month sequence and default numeric trace collection remain
unchanged. The closed CSV proof extends by source review, not a new numeric
trace execution. No ensemble is needed. The CLAUDE change updates only its
interface-file count. No queued N1/N2 mend is made.

Only five generated indexes conflict: dials, harnesses, BuildingManager,
KeptCheck and the map index. Regenerate them from the merged source; fast
returns 0 (compile 80 seconds, Stale zero firm / 223 soft). Trim only five
generated empty-description trailing spaces. The check uses the exact
uncommitted merge of HEAD `f8f9cb01a` and MERGE_HEAD `53211b7ee`; all source,
records, index and refs are frozen until its run and saved judge finish.

The sole post-UX12 call starts 06:47:10, native run `check-SFP1.Jh3X4m`.
Actual snapshot commit `c3be2c6d9d03f3b85d7b99be15a6ad5f1a87a311`, tree
`33eb16e03ca5f4013259106f8082ecaedb6ae479`, contains all 808 tracked source
files; remote hashes match, including Kept blob
`8c296f450ccf31d3d4fc8232918a9fccad7a8d3f`. Native compile passes in ten
seconds. Kept completes in 429 seconds, exit 0: one passed / zero failed.
AU1 is 122/122, SFP1 is 4/4, Partners pixels are five zeros. There are no raw
FAIL lines. The book premise has one piece; the uniquely named panel,
section 60 and wide comparisons all pass. The FPA1 part matches only its
single panel label and neither unprefixed/wide label. KBQ1 is absent.

The unchanged native common judge rejudges the genuine new saved suite on
the box: exit 0, zero NEW. No failure is forced to obtain the earlier expected
3. All three judge inputs, all 808 after-source hashes and all three record
hashes retain parity. All caller/judge/launcher jobs end and are reaped,
and freeze is released. Evidence, original/rejudged suites, control/exclusion
proof, tree/source manifests, inputs and cleanup are under
`target/SFP1-evidence/merged-0252/final-kept/`; fast evidence is in the adjacent
`fast/` folder. Source bytes are unchanged when the merge is committed.

The two reviewed known-red rows remain narrowly scoped historical approvals
for the still-queued HT1-H premise and FPA1 empty-book ordering. Today's book
has paper and does not cause the empty-book fault; a shifted played fixture
is not the caused regression/fix that retires FPA1. Its brief still requires
that caused empty-book transition and names the new label for retirement.
These unused approvals do not change today's all-green native verdict.

### Post-boot main 0.9.251 and completed N3 validation

The 05:08 go reserves the box and requires main `76d154f91843bf49575740a212cd4f9fb32f4033`
(0.9.251 plus KBQ1 queue records), one KeptCheck and its saved-suite rejudge.
None of our six Java files moved upstream. The read-only main review finds
unchanged numeric rules: insuredCapAt extracts the same arithmetic;
CityNeeds/Alerts/Inbox and UI changes read the existing need/delivery verdicts
and constants, and Policy's first-month preview remains a pure reader.
Probe setup, month sequence and numeric CSV writers do not change. The
closed 32-CSV proof extends by source review, not a newly executed trace.

Only four generated indexes conflict in the merge: dials, harnesses, map
index and UtilitiesHandler. Regenerate them from the actual merged source.
The merged-source fast check passes 0 with compile 96 seconds and Stale zero
firm / 223 soft; trim only the five generated empty descriptions flagged
for trailing spaces. Logs and owned PIDs are under
`target/SFP1-evidence/merged-0251/fast/`. The first reservation expires during
the handoff; the box is still free when source-ready is issued, then other
callers take capacity before launch. No Kept attempt starts in those failed
preflights. The orchestrator protects a new 15-minute slot from 05:39.

The sole actual Kept call starts 05:40:20, run `check-SFP1.vA0vJC`; remote
compile passes in ten seconds. Actual snapshot commit
`4b37a65d85c6ae110bd953cb6d74fce8ebeead70`, tree
`988c4e56b765acd86f8c61b9c57e0e1ab3cbad25`, contains the uncommitted merge
of HEAD `34eeb6cd9` and MERGE_HEAD `76d154f91`, not bare HEAD alone. All 801
remote source hashes match; the exact Kept blob is `aed4a38b`. The current
251 registry and normal fork-222 gate entries are retained separately and
combined through the normal runner. No source, index, refs or records change
while the run and saved judge are active.

Kept completes in 394.8 seconds, native exit 2 for exactly two assertions:
the HT1-H zero-paper premise and the uniquely named FPA1 panel comparison.
The wrapper returns 3, known-only. AU1 is 122/122, SFP1 is 4/4 and Partners'
controlled pixel differences are `0 0 0 0 0`. KBQ1 does not occur. The exact
new FPA1 part matches one raw failure and one suite failure; it matches
neither section 60 nor the wide-form comparison, both of which actually
pass. Thus N3's exclusion is demonstrated on the genuine renamed-label run.

The unchanged native KnownReds tool rejudges that saved new suite on the
box, exit 3 with zero NEW. All three judge inputs retain their hashes;
remote source parity, all 801 local after-source hashes and all three record
hashes pass. No result is relabeled and no other harness is rerun. All native
caller, judge and local launcher processes end and are reaped; freeze is
released. Full original/rejudged suites, source tree/801 manifests, control
counts, exclusion proof, inputs, commands and PID cleanup are in
`target/SFP1-evidence/merged-0251/final-kept-label/`. The previous 57 unaffected
outcomes remain the earlier bounded-pick evidence; this fresh Kept result
replaces the affected historical Kept result, not a claim of another full
58-harness execution.

### Safe-start cutoff and resumption after boot

The later order mail `20261202-032031-600-orchestrator-c3a1` puts UX17's gate
after the nightly and before our check, estimating a 04:10 end and extending
SFP1's reservation to 04:36. It explicitly moves the check after the boot if
that gate is late, and puts SFP1's gate first after the boot. The native
observer records the nightly ending at 04:08:12; UX17 remains active at
04:35:01. No native SFP1 check starts during either heavy job or their gap.

★ Hold a new Kept start after 04:35, leaving the prior 7–10-minute run plus
compilation/rejudgment inside the hard 04:50 limit. This guard is rechecked
after DNS/main lookup, admission and source/record parity, immediately before
the native caller; a slow lookup cannot cause an unsafe late start. At the
cutoff the guarded launcher ends naturally. The remaining status observer
and its own child are reaped only after creation-time/PID verification.
All own jobs are ended: no native caller PID file exists, no source is
uploaded, no harness or judge JVM starts, and no result is relabeled.

The final read-only check still sees main `222cb4ea1`, merge HEAD `5aff820ad`,
the exact `aed4a38b` Kept blob, all 801 source hashes and all three record
hashes equal to the approved snapshot. Artifacts, including
`HOLD-after-boot.txt`, `final-state.txt`, status history and cleanup proof,
are in `target/SFP1-evidence/merged-0250/final-kept-label/`. The obsolete
08:35 UTC start guard must be replaced after the reboot; it must not silently
remain an expired cutoff. The first native Kept and its real saved-suite
rejudge remain the only required validation before readiness. The completed
label/record step is committed and pushed with the marker retained so the
forced restart loses no work.

### Main 0.9.250 and the reserved final check, 2026-12-02

The original ship-only N3 instruction was impossible because both labels
were identical. The approved exception changes one Choice diagnostic-name
expression in bothForms: only the panel's Every piece gains the prefix;
the following wide/back choices are untouched. The comparison is written
constant-first so null names retain the old behavior. The source still has
the same line count; no fixture, month, action or assertion changes.

Native status-only admission waits launch no Kept caller: DM5's first two
gates die at their ends in DNS outages, followed by competing UX12/UX17
checks and DM5's retries. No laptop fallback or saved-log relabeling is used.
The 02:15 resource-block mail `20261202-021535-339-SFP1c2-4a3f` requests a
short reserved slot. The reply `20261202-021643-735-orchestrator-19e5`
reserves SFP1 for 110 minutes from about 02:18: third DM5 gate, then nightly,
then our first new check around 03:55, with no check between the heavy jobs.
The obsolete autonomous waiters are stopped only by their captured own PIDs
before any native caller starts. The replacement observer is status-only and
records the nightly's appearance and both heavy-job transitions. Admission
will also recheck the expected remote-main identity and source/record parity.

At 03:07 main advances to `222cb4ea1` / 0.9.250, DM5. Read-only source review
confirms no shared SFP1 Java file moves. DistrictPlan's mine-displaced boxes
avoid resource fields; LongPlaytest changes only its layout watch/counters
and report, not probe setup, month advancement, numeric trace collection or
CSV writers. DM5 itself records eight byte-identical CSVs across 4,000
months. Our complete 32-file / 16-pair proof remains evidence for SFP1's
unchanged numeric behavior; its extension to 0.9.250 is source-reviewed,
not a claim that those 32 CSVs were newly executed on 0.9.250. The old DM5
layout failures are the watch/placement class now mended; CL7 remains.

Preserve the four pending N3 files in stash
`e4f12a27e27fcf3c0dc98b2387e00a2cdaf8d288`, verifying its exact Kept blob
before applying it. Main merges without a Java conflict; only dials,
harnesses and the map index conflict. ★ Regenerate the indexes from the
merged source, rather than hand-merging their numbers. The merged-source
`--fast` passes 0: compile 112 seconds, Stale zero firm / 223 soft. Its scoped
80% wrapper samples Maven's probe at 78.623% and main at 79.106%; later
Stale starts at 75.356%. All own fast processes end and the session is reaped.
Trim only the five generated blank-description lines flagged for trailing
spaces, then pass diff --check. Logs, owned PIDs and Stale output are in
`target/SFP1-evidence/merged-0250/fast/`. Merge commit `5aff820ad` is pushed
as the completed main/index step; applying the exact saved stash restores
the same four pending N3 files and the verified `aed4a38b` Kept blob.

The 03:05 mail `20261202-030500-371-orchestrator-097e` sets the hard schedule:
no new turns from 04:30, start no run that cannot finish by 04:50, laptop
restarts at 05:00. The launcher will hold new Kept starts after 04:35, with
the expected 7–10-minute run well inside the reserved window. The existing
observer, patches and exact source manifests are retained for resumption.

### Stranger review and the N3 record distinction

The review mail `20261201-232539-722-orchestrator-4dd7` approves all three
mends and both newly traced Kept ownership classes, with no P1. N1 is the
shared power-row identifier and a real caption; N2 is a steady mid-height
auction band with face dust larger than one ulp. Both are FPA1 items, not
SFP1 code changes. The orchestrator explicitly requires N3's ship-file part
to exclude section 60's walk and to pass a saved-suite rejudge without
rerunning harnesses, before readiness.

The read-only helper checks actual saved labels and native matcher semantics:
section 60 / log 1997 is `The book, Every piece: the redraw and the next equal
a page built new    OK`; the empty-book panel / log 7112 has precisely the
same label and four padding spaces, followed by FAIL. The label matches two
log lines. Adding the whole padded FAIL string matches one current failure
but would also excuse a later failure of the identical section-60 assertion.
Five-column KnownReds entries use only harness equality plus literal
`contains(part)`; its exact-entry alternative also lacks section identity.
`reds()` drops section headers. There is no supported ship-row regex,
occurrence or section qualifier. No unique substring is invented.

★ Recommend making only the panel diagnostic label unique, keeping every
fixture, month, assertion and model line, then narrowing the row and obtaining
one genuine Kept result. This conflicts with the present ship-only and
rerun-nothing instructions, so the exception is asked once by bus. Changing
the matcher would be a much broader process change; relabeling a saved result
would not be a genuine new native result. N3 is left honestly blocked until
the orchestrator chooses. No partial narrowing is claimed and no ready mail
is sent. The provisional marker stays in place.

The orchestrator's immediate reply approves precisely the recommended label
change and one Kept run on the box after DM5's gate, followed by its saved
suite's rejudge (3, zero NEW), commit/push and ready. The one source line is
the panel's Choice diagnostic name: only `The book, Every piece` gets the
`Finances panel, ` prefix. The wide walk is byte-unchanged and the new part
matches `[wide FAIL, panel FAIL]` as `[false, true]`. No month, fixture action,
assertion, pixel comparison or production source changes; line count stays
the same. No saved result is relabeled. At 23:31 the box reports DM5's gate
active since 03:23 UTC and reserved to DM5; no check starts during that gate.

### Final reserved box verification, 2026-12-01

The starter's 22:34 urgent go reserved SFP1's box until 23:20, required the
whole bounded pick after merging UX7, and explicitly required a box-release
mail. Merged and pushed main `62a04e49b` (0.9.249) without conflicts as
`f70d40440960713568efea75a0c319c7f1e7fc90`. UX7 changed BuildCard's grouping
and UI checks; it changes no simulation, save reader, SectorFlow or AU chart
code. UX11's preceding merge likewise changes no model writer. The complete
32-file / 16-pair zero-and-1,200-month byte-equality proof against 0.9.247
therefore still applies to this unchanged simulation. No runtime columns
were excluded; no ensemble was started.

`sh tools/pick.sh origin/main HEAD` selected 54 of 292 literal names, bounded,
with review `not needed - no money, saves or threading in the diff`. Native
substring matching expands these to 58: BankCheck also selects
CentralBankCheck and YoungBankCheck, CardCheck selects BuildCardCheck, and
BridgeCheck selects BridgeMapCheck. The exact saved list is
`target/SFP1c2-final-pick-0249.txt`; the mends mail carries the whole list.

★ Partition that exact union into three independent native box calls, with
no missing, duplicate or skipped harnesses. Each snapshots the same frozen
801 source inputs, compiles remotely and uses the repository's native
batch-check runner and common judge. Separate read-only SFP1 worktrees
preserve the reservation owner; no branch ref or source changes occur during
the calls. A final source-hash audit matches all 801 inputs in every lane.
The front-end compile/maps/Stale remain covered by the final exact-source
fast run; no local named harness was started under this latest go.

- `check-SFP1.2HvCo1`: 53 native outcomes, 52 pass plus FundCheck's existing
  `a limit posts at its limit` / HT1-H. OilCheck is green on this final run.
  MapCheck's two timing bounds are soft. Native cohort exit 3.
- `check-SFP1.w99mmh`: BankCheck, CentralBankCheck and YoungBankCheck all
  pass, native exit 0 (23.6, 880.6 and 8.9 seconds respectively).
- `check-SFP1.e8bBYy`: LongPlaytest completes with main's map-box movement
  at m1802–1804 / DM5 and outer-industry finding at m2400 / CL7. KeptCheck
  completes with exactly two new failed assertions, native exit 2; the cohort
  exits 4 before their new ownership records. LongPlaytest takes 502.5 seconds
  and KeptCheck 550.8 seconds. AU1 is 122/122, SFP1 4/4, and Partners pixels
  `0 0 0 0 0`, so the retired PJC1 draft stays retired.

All three calls ended and were reaped at 22:58:32. Complete suites, harness
logs, native times, commands, registry/fork records and before/after source
manifests are under
`.claude/worktrees/SFP1-ui248/target/SFP1-ui248-evidence/root-native-audit/boxed-groups/full-*-0249/`.
Their original verdicts remain preserved even after a later rejudgment.

The later native rejudgment runs only the unchanged f70 KnownReds.java on
copies of those three suites and the exact combined draft ownership record,
on isolated box scratch, fourth argument `1` to ignore old tags. No harness
is rerun and no laptop JVM starts. Actual native verdicts are bank 0,
long/Kept 3, rest 3: 58 unique outcomes, 55 pass / three known-failed
harnesses, zero NEW or omitted/extra names. All five judge input hashes are
unchanged. Its three captured remote judge PIDs end, scratch is removed,
and script, arguments, inputs, hashes, audit and outputs are retained in
`target/SFP1-evidence/merged-0249/rejudge/`. The original
raw 0/4/3 cohort verdicts are not rewritten. This is the repository's common
judge with new exact ownership rows, not a substitute classifier.

The additional true-main counterfactual uses a coherent, unadapted 0.9.249
source snapshot: all 801 source inputs equal `62a04e49b`. Native KeptCheck
passes, 397.3 seconds (415 seconds caller), run `check-SFP1.g1Di3Y`; compile
takes ten seconds. Its paper premise is one piece / OK and its book-panel
comparisons are OK. This quantifies the changed shared fixture path: main
does not run the extra six AU watch months. It is not claimed to reproduce
the empty-book failure on that earlier path. The main-owned empty-book code
and its ordering are unchanged by AU1; the actual hard failing path remains
the final f70 fixture above. Native log, suite, times, command and before/after
801-source manifests are retained in
`target/SFP1-evidence/merged-0249/main-kept/`. The original main-Finances-only
overlay was rejected before launch because unchanged current Kept requires
AU1's added stopTip probe field; no adapter or false main result was used.
The true-main call ends normally and its captured session is reaped; no
cutoff, cancellation or other process termination is needed.

The native judge's archived SHA256SUMS hashes to
`FE920FAC9A6547DCF18C9D8E9E33D98CBB143942ADD7FCC2EE7D0689F3D7CA4F`.
The starter's box-release mail is `20261201-231141-355-SFP1c2-d6d6`, with
both raw/rejudged verdicts and the green-main/different-path qualification.
No more run is started. A final fetch still names `62a04e49b`, so no further
merge or model trace run is needed before these publication records.

### The two final Kept findings

The red-tracing helper finds no model mutation in the AU record probes or
synthetic sector captions. Adding AuctionChart to the existing private
Borrow spot does add one ordinary six-month picture watch; moneyPictures'
existing mirror loop also advances the shared city those six months. This
changes the later harness fixture's path, not the game's default trace.

At section 92 / m5386 the books contain zero paper: all previously sold
paper has matured, and three native sale attempts (Term 10, Note 12, Serial
10, default cap then Fill) return Nothing issued. The fixture assumes willing
bidders instead of causing them. This is current HT1-H's played-city premise
class; keep the hard premise and all following laws, and name this exact line
under HT1-H in the ship file. It is not a failed debt-conservation law.

The final Finances panel sweep's `The book, Every piece` hard kept/fresh
comparison then fails: content height 189 versus 281 pixels, column height
165 versus 257. Both held comparisons retain the difference; wide and return
are green. Source trace: an empty bookPage returns before bookDesk prices the
market; FinancesPanel draws its page and reads alertBands before its head
figures call bookDesk and update the rate. An alert can be one draw late.
UX11's notes document the same mechanism for a nonempty page's quote, fixed
by moving bands after the page, but the empty-book head still prices later.
The exact missing band's words are clipped in the log: PINNED is an inference
from that ordering and the height delta, while the hard mismatch is observed.

★ Keep this new exposure and every AU/panel assertion. Separating the added
AU watch from the shared fixture could restore the previous six-month path,
but would hide this discovered main UI fault. Queue FPA1's empty-book ordering
mend with a fixture that causes the rate/pin transition, and give this exact
panel mismatch its own FPA1 known-red row. No existing queued UI row owns it;
HT1-H covers only the first premise. FPA1's brief records the evidence and
requires hard panel/wide/return equality; no check or model law is weakened.

### Final indexes and local admission

The exact-f70 fast run ends 0 at 22:51:28. Scoped ignored wrappers sample the
exact committed-memory counter below the starter's tightened 80% cap before
each local JVM, including Maven's probe and main separately. The temporary
tracked ROOM=80 edit from the older call was restored to its original blob
before f70; no process-policy or tools change ships. The box calls start no
local harness JVM. At 22:43 committed memory is 93.485%, so no new local JVM
is admitted; a real scheduling/restart risk was mailed once to the starter.

Fast regenerates 742 documents. A byte audit normalizing only generated
header dates finds 733 date-only differences (main's UTC Dec 2 versus the
laptop's Halifax Dec 1); leave those alone. The nine structural indexes are
reviewed and adopted: dials, harnesses, BuildingManager, FamilyModel,
FinancesScreen, JobType, KeptCheck, the map index and SaveFileCheck. Their
39 new static assertion sites reconcile as Kept 15, SaveFile 13, SectorFlow
11; the map's +581 source lines / +34 methods / +1 constant reconcile with
the tested sources. Fast log and full before/after generated manifest are in
`target/SFP1-evidence/merged-0249/fast/`. No additional test is needed for
discarding header-only date churn. Trim only the five generated blank
assertion-description lines flagged for trailing spaces by git diff --check;
the final whitespace check passes. FPA1's queued row goes through the ship
file's ordinary Queued insertion, before QUEUE.md's `### UI`; QUEUE.md itself
is not edited by this branch. FRW1 and AU1's carried rows go out through the
orchestrator's records push as the ship file says.

### Historical 20:45 checkpoint

At 20:45, CentralBankCheck exited 0 at
20:39:11, observed through its verified open process handle; the read-only
watcher also exited 0. The original native 54/58 call remains active.
At 20:19 the orchestrator tightened new laptop starts to below 80%, and
required new named calls on the box. ★ Temporarily tighten this worktree's
`tools/check-box.sh` `ROOM` from 85 to 80 so the existing AllChecks rechecks
the new cap before each remaining harness. It is an operational working
copy change, explicitly approved by the orchestrator, and MUST be restored
before final pick/ship; original script blob is
`62a570f714fb147340a1146a57dc9be132a360ce`. No source/check law changed.
The runner has no supported cap for its compile or final Maps/Stale JVMs,
so one bus clarification was necessary. At 20:33 the orchestrator explicitly
allowed this already-running call to finish whole, Maps and Stale included;
the stricter child cap is approved. New calls remain boxed, with every local
pre/post JVM admitted below 80 through ignored scoped wrappers.

Main `73ec4f53b` (0.9.248, UX11) is available, explicitly interface-only
with no trace moves. Its simulation code, SectorFlow, SectorScreen and
SaveFileCheck are unchanged; FundView's added getter is pure, and AuctionChart
is identical upstream. The existing model trace proof therefore applies.
Finances layouts and Kept's new panel/hover sweeps changed. An isolated
uncommitted UI merge is being prepared for review and boxed UI refresh;
root classes stay fixed until the original native call ends. No new local
harness is authorized. The final root merge/pick/fast/ship remain pending.

Completed trace state at 19:50: the complete latest-main trace
proof is done, archived and exact at both required month counts. Both
1,200-month full batches exited 0; all 32 current CSVs / 16 pairs match,
with no runtime columns excluded. The source model remains `484cebcb3`,
main `3f045f47b`; subsequent commits change only these notes. The integration
helper ended normally at 19:48, all owned jobs ended and both tracked trees
clean. No other helper is active. Its full report and final matrix are in
`target/SFP1-evidence/trace-0247/`, with canonical `closed-matrix/` copied
separately and verified. Native root `--pick` (54 literal / 58 native names)
is still active: guard 43840, AllChecks 41136, CentralBankCheck 10448.
The fresh SFP1 component is green, while the full current FRW1/AU1/Partners
and remaining suite results must still be collected. After the complete
pick, run current `--fast`, regenerate/review/commit the indexes and final
notes, then write/validate/push the provisional ship file last and mail
mends. No ensemble is owed for the exact trace, and the bounded pick owes
no dry run. No readiness claim or provisional ship file exists yet.

Integration and live call began at 18:09: main HO1/0.9.247 shipped at
`3f045f47b` and is merged and pushed in `484cebcb3`. The source conflict
was adjacent SaveFileCheck additions: both complete unchanged FRW1 methods
and HO1's complete home-save methods, with both main calls, are retained.
Generated conflicts take main temporarily and will be regenerated. The
old 0.9.246 bank call was deliberately stopped as superseded after verifying
its owned AllChecks 34172 and child CentralBankCheck 4488; only that process
tree was ended. It is an incomplete historical result, not a pass, archived
under `target/SFP1-evidence/bank-0246-superseded/`. Its wrapper ended exit 1;
all its owned native jobs are gone. A new full native `--pick` is running
on 0.9.247, guard PID 43840, admitted at 78.214% committed, 14,400-second
timeout. The resumed integration helper owns the shared-file comparison
and a fresh 0/1,200-month matrix against main `3f045f47b`; no model/fixture
edit is delegated. Final latest-main trace, named harness verdicts, fast
and provisional ship file are pending. Earlier proofs below are retained
as evidence for their recorded models; no ensemble is authorized or started.

The bounded HO1 shared-path review completed at 18:25 with no SFP defect.
`strikeHousingBudgets` removes owners from the renter census;
`clearTypedHousing` accepts the native result and passes studio/family
weights to Real Estate. Both typed load readers still restore independent
saved total/studio/family weights, the existing family extra is unchanged,
and format 67 is unchanged. ★ Keep that one saved truth, with no new rent
field or format. `Sector.strike` still adds the saved `powerSold` to revenue
once, the books read that revenue, and HO1's homes bought/sold are investing
cash. SectorFlow, both caption edits, AuctionChart and the Kept controls are
unchanged by main's merge. The helper also compared each complete save-test
method to its own merge parent: FRW1 and HO1 are both retained exactly, with
both main calls. The fresh matrix is now running after guarded lookups.
The full native pick is 54 of 291 and runs on gatebox (local compile 169
seconds, box compile 15); do not carry the old 52-name count forward.

At 18:33 UX11's dry run took priority on the box and stopped that check
attempt. The same native client stayed active, waited while laptop commit
was 88%, then admitted its standard laptop fallback at 84% around 18:34,
one harness at a time. This is the runner's handoff, not a completed gate
verdict or a manual duplicate. Guard 43840 and its original 14,400-second
timeout remain in force. At 18:43 the native call is still active; a bounded
read-only helper is identifying current native PIDs and attributable fresh
progress. The separate local trace matrix compiled main in 225 seconds,
admitted its first native harness at 83.0507%, and preserves the complete
trace directory. It discovers all CSV names and columns, rather than
silently limiting equality to the old eight-file expectation. All latest
verdicts remain pending; stale previous logs are not evidence for this run.

The read-only fallback audit ended at 18:48: all 54 literal queries are
present on the actual native command and expand to 58 native names. The
verified active chain is launcher 19404, AllChecks 41136 (18:33:36), then
LandCheck 44820 followed by LandmassCheck 30100. Seven fresh logs have green
terminal markers and no FAIL lines: NewGame, Water, Substation, PowerPrice,
EarthFounding, MoneyDates and Land. Landmass output/CPU were advancing;
this is log-level progress, not a completed suite. No current NEW assertion
was observed in those logs. The root `.started` marks the earlier box
stage, the suite is not finished, and the old bank/new-red files are stale.
Report, owned PID proofs and fresh-log attribution are archived in
`target/SFP1-evidence/merged-0247/progress/`. No JVM or process signal was
made by this audit; its owned work ended. The native call and separate
matrix continue under their guards.

At 18:50 the new zero-month pair completed: discovery found eight CSVs on
each side, with all filenames, columns and whole bytes exactly equal,
main `3f045f47b` versus merged model `484cebcb3`. No output was excluded.
Both native calls are batch 4 / LongPlaytest 1 with precisely the same
three m19 shortened-run assertions (bread sales, bread stock, and own-line
plus the UnsettledShopping bound), not green harness verdicts. Native
times were 386 seconds main and 344 final. The latest 1,200-month pair is
now running locally; all current files are retained in the helper's
`target/matrix-0247/` pending the complete report and archive.

At 19:06 the helper verified the fresh parent SectorFlowCheck log ends
`All checks passed.` on the merged HO1 model. Its staffed physical-grid
premise passes, Iron & Steel and Wood Products both have positive paid
power with exactly one named row on reload, unpaid reloads have neither
sales nor a row, and every output-to-statement and SectorBooks law passes.
No fixture or model change was needed after HO1. The read-only snapshot is
in `target/SFP1-evidence/merged-0247/component-progress/`; this is the
completed native component log, while the full picked call remains active.
The first 1,200-month trace side was writing m926 at that observation.

At 19:39 the latest-main trace equality is complete: all eight current CSV
pairs at 1,200 months match in whole bytes and filename sets, without any
excluded columns or files. Together with the zero-month pair, all 16 pairs
are exact for main `3f045f47b` versus model `484cebcb3`. Both 1,200-month
native LongPlaytests end `All checks passed.` Main's complete batch exited
0 (native 1,053 seconds); the final side's batch is still waiting for a
post-suite JVM while committed memory is 90-91%, so its wrapper exit is
explicitly pending. The helper compared and archived the already closed
native CSVs with shell tools, starting no JVM and bypassing no guard. A
read-only snapshot of the full current matrix directory and concrete
closed comparison is preserved at
`target/SFP1-evidence/trace-0247/closed-1940/`; refresh the final evidence
after the post-suite steps end. ★ This complete latest-main model trace
is equal, so no ensemble is owed under the resume. The root 58-name native
call and helper's post-suite job still have to finish before mends.

The canonical closed model archive is now copied to
`target/SFP1-evidence/trace-0247/closed-matrix/`: all 32 actual CSVs,
discovery/headers/comparison, commands, commits, native logs and unchanged
input hashes. `hashes.tsv` SHA256 is
`B47E95CE65F5E00EF12FB42BC40A7DE6B555FFCE36CE497E03ADD78798DEDF0A`.
Final's 1,200-month native suite passed in 982 seconds; main's was 1,053.
Same JERUSALEM Oracle JDK 21.0.4+8 and Earth2/World1 for every case.
The helper retained insufficient-256MB source lookup attempts and their
successful reruns in execution notes; no harness or assertion changed.
Its full final batch still waits at the exact post-suite guard and is not
called exit 0 or finished. All model CSV figures are already exact.

At 19:47 the post-suite guard cleared naturally; maps and Stale finished,
the final batch exited 0 and original matrix session 33449 returned 0.
All helper-owned jobs ended and both tracked source trees are clean. The
final discovery verification has 32 CSVs / 16 exact pairs, zero runtime
headers, and unchanged start/snapshot/end input hashes. Its final
`all-hashes.tsv` SHA256 is
`CDC3F5135715DAEDF20C96F91648ED3A7BB7294F5738F14898D5FA4CC5E0CC82`.
The 14-line final report and completed matrix are copied to
`target/SFP1-evidence/trace-0247/SFP1c2-247-report.md` and `matrix-0247/`.
The earlier pending snapshot remains historical; it is not the final
verdict. No ensemble or other check was started by the helper.

The second bounded read-only progress audit ended at 20:08. Twenty fresh
logs have explicit green terminal markers and zero FAIL lines; no current
NEW assertion was observed. CentralBankCheck is in final section 21,
`howStrict`'s finite 24-city shape loop, with 15 rows printed at 20:08.
The nine unfinished shapes have an upper bound of 9,720 full-city month
steps less in-flight work (branch 600, two horizons of 240). Later checks
are bounded rules/trust/save reads, with no further full-city loop. The
current internal month is suppressed, so a reliable completion estimate
and whether the complete suite meets the original outer deadline are
unknown; do not infer a hang or alter any timer. The current checker blob
equals main exactly (`8c100cf3e59cbff0cf7d0cdc6476359bc6be9918`). Report,
source slice, snapshots, fresh-log attribution and verified own PID chain
are in `target/SFP1-evidence/merged-0247/cb-progress/`. No check/JVM, source
edit, timer/flag/law change or signal was made; all audit-owned work ended.
The root native job is still active, so mends remains pending.

The native bank process 10448 completed with actual exit code 0 at
20:39:11. The observer held the verified original process handle, rather
than guessing from a later reused PID, and made no signal or mutation.
Its `target/SFP1c2-cb-exit-status.json` records source model `484cebcb3`;
observer 34128/session 35114 ended 0. The full picked call continues.

For new calls, ignored `target/SFP1c2-*-80.sh` and usage/admission logs
provide per-JVM exact-counter guards, scoped to this workspace. Maven's
capability probe and main JVM are gated separately; the installed launcher
contains two starts. The earlier trace shim gated the Maven invocation as
a unit, so no separate counter sample between those two starts is claimed.
This changes no completed model trace or check result. The new box-only
mode refuses a local AllChecks execution before creating its JVM if a
handoff races or falls back; compile/Maps/Stale/Where remain guarded.
No global binary, PATH folder, source assertion or model field is changed.
The operational helper used syntax/resolution validation only, no JVM.

At 20:58 the current SaveFileCheck native log completed with its terminal
`All checks passed.` markers and no real FAIL assertion. The helper checked
the FRW1 rows specifically: the native dust premise, both readers, exact
aggregate weights and continuation through m23 pass, including both money
audits on month-on 2. Ordinary narration containing the word "failed" is
not an assertion. The closed fresh log is archived as
`target/SFP1-evidence/merged-0247/component-progress/SaveFileCheck-fresh-2058.log`.
Thus FRW1 is also green on the HO1 model; the original full selected call
continues and is currently held between harnesses by the approved 80% cap.
The isolated 0.9.248 UI merge has no source conflicts and retains exactly
all six own-file patch lines. Its proposed 16 queries expand to 17 native
checks, including 14 display checks. Preparation waits below 80 before its
first JVM and for a free box slot; no native UI call or local harness has
been started. Normal batch-check compile/maps/Stale remain owed; an
inspected internal offload path was not invoked or approved as an exception.

The isolated 0.9.248 local `--fast` completed 0 at 21:35:51: compile,
regenerated maps, Stale zero firm / 220 soft, and endings pass. All six
local JVM starts (both Maven phases' probe/main, Maps and Stale) have exact
below-80 admissions and ended 0; compile's actual main-JVM runtime was
about 102 seconds, while its displayed 991 seconds includes guard waits.
The original successful local compile/admission evidence is preserved
separately from returned box artifacts in the UI evidence directory.

★ Overlap the independently ready remote suite with guarded local metadata
after the local compile passed, using the existing check-box caller entry.
It packs the same uncommitted overlay and still runs remote compile,
classpath, all selected native harnesses and common judge; no check is
waived and local fast remained owed until its 0 above. No custom SSH,
new local harness, source assertion change or model change was used. Exact
normal record/environment prerequisites preserve SFP1 ownership. The
availability waiter observed YES at 21:39:58 and started the 16-query /
17-native UI group on gatebox, owned timeout 29448 / MSYS 1147052, attached
through helper session 9018. Remote compile passed in 11 seconds. Attempt
01, all 796 source-input hashes, commands and judge input are retained in
`.claude/worktrees/SFP1-ui248/target/SFP1-ui248-evidence/box-attempt-01/`.
The detached caller's label is `check`; no random remote directory ID is
exposed or invented. At 21:50 its native verdict and all AU/Partners/control
assertions remain pending. Root's original selected call is still active
and its outer deadline remains 22:09; audit actual completed coverage if
that deadline cuts it, rather than claim an incomplete suite green.

At 21:50:47 UX7's gate preempted UI attempt 01. The boxed caller returned
9, with no local harness launched; its fallback text is an announcement,
not evidence that a laptop JVM ran. The supported worker exits before
returning native logs on preemption and deletes that remote run, so none
of the 17 native outcomes can be certified. All AU/SFP/Partners outcomes
from this attempt remain unknown. Source hashes are unchanged and local
fast remains 0. The helper reaped every owned job and preserved the attempt
and `NO-NATIVE-RESULTS.txt`; it did not silently replay or mark it green.

★ Retry the unproven work in smaller boxed calls to retain completed
evidence between preemptions. The original native call still runs under
80 and reaches its existing outer deadline at 22:09. A bounded audit will
identify actual fresh complete/unrun names and source applicability before
the remaining calls are chosen. One scheduling-block mail asks the
orchestrator for an unpreempted window after UX7; without it, normal boxed
availability waits/retries continue. No local harness, law weakening,
timer change, source mend or readiness claim is used to resolve this.

Previous successor state, 2026-12-01 17:56: the final source is committed at
`06d03170d`, containing main `47a920150` (0.9.246). Its final native
`./batch-check.sh --fast` exited 0: compile 121 seconds, indexes regenerated,
Stale zero firm findings and 219 soft. Evidence is in
`target/SFP1-evidence/merged-0246/fast/`. The generated harness index retains
the generator's empty-label trailing spaces; source whitespace checks pass.
The 53-harness nonbank group is complete, with its one new dust-fixture
premise repaired and the full SaveFileCheck green. The latest-main trace
matrix is exact at zero and 1,200 months. Only the three native bank
harnesses remain: their separate native call is running on the laptop
through the standard runner while HO1's dry run holds the gate box.
The read-only helper's evidence audit is complete and sound; no ensemble
or dry run is owed for this unchanged model and bounded pick. Finish the
bank verdict and records, then push the provisional ship file last and
mail mends for the stranger's review. Earlier pending statements below are
the historical checkpoints for their respective steps.

### Successor integration, 2026-12-01

SFP1c2 preserved the predecessor's uncommitted checkpoint in `4088ecab7`,
then merged main `0b0ed123e` (0.9.245) at `4698caaeb` and pushed it.
The only source conflict was adjacent additions to `SaveFileCheck.main`:
both FRW1's `rentWeightsCrossASave` and MKR2's `hungerMeasuredChecks` run.
Generated conflicts take main temporarily and are regenerated by the checks.
No branch-owned publisher record or version is changed by this resolution.

The shared source review finds no upstream edit to `SectorFlow` or to
`AuctionChart` itself. UX15 moved Borrow into `BorrowScreen`, retaining the
chart and routing its auction card there; the integrated checks cover that
caller. SectorScreen's upstream edits clear city-specific page state, away
from the two output-caption changes. The saved rent and PL1 power readers
are being checked by a bounded comparison helper, together with the old run
evidence and the new default-trace comparison. The current pick is bounded:
52 of 288 harnesses, review line "not needed - no money, saves or threading
in the diff". The orchestrator still requests a stranger's review at mends.

The final integrated `--pick` uses the automatic runner, which found the box
occupied by UX9's dry run and HO1's ensemble. Laptop admission waits below
85% committed. An initial shell wrapper had incorrect argument quoting and
started no check; its captured PID 8000 and descendants alone were ended.
The corrected admission runner is PID 33600, with a 7,200-second check
timeout and logs at `target/SFP1c2-pick-run.txt`. This is pending evidence,
not a pass. No ensemble or dry run is owed if the model trace is equal.

The integrated SectorFlowCheck finished with ten new failures in the old
fixture's assumptions, while every output/statement/SectorBooks revenue
comparison passed. At paid m6 Iron & Steel sold zero; Wood Products sold
2.627698555. At supposed unpaid m9 Iron & Steel still sold 3.776031656 and
Wood Products 43.928604223: setting only House draw to zero did not clear
PL1's remaining standing loads at a zero tariff. The nameplate-equality
premises also failed. These are not approved away. A fixture-only repair
must explicitly cause production, provide adequate generation and wires,
and cause a genuine zero-price book while retaining every generating sector,
the finished pulp mill, both reloads and all cent-level revenue laws.

The same-host zero-month comparison is complete: all eight CSVs are exactly
equal, including the header-only borrowing trace; the headers have no runtime
column, so no figure was suppressed. Both native shortened calls exit 1
(batch 4), with the same three short-run assertions about bread liveness and
household own-line/UnsettledShopping coverage at m19. This is trace evidence,
not a passing full default-playtest verdict. The 1,200-month pair remains
pending. No model source has changed in this continuation.

The complete trace matrix now passes: main `0b0ed123e` versus final model
`4698caaeb`, all eight CSVs exactly equal at both zero and 1,200 months
(16 comparisons, 32 file hashes). Both pairs ran on JERUSALEM with the same
JDK 21.0.4+8 and the same hashed Earth/world assets, via guarded
`./batch-check.sh --here LongPlaytest` and explicit trace/month properties.
At 1,200 months both native harness and batch verdicts are zero: main 863
seconds, branch 839. The zero-month shortened verdicts above remain separate.
Commands, asset hashes, all CSVs, file hashes and native logs are copied to
`target/SFP1-evidence/trace-0245/matrix/`. ★ No ensemble: the trace is equal,
as the orchestrator's 2026-12-01 resume explicitly requires. Subsequent
fixture/record repairs change no model class used by this comparison.

### PL1 fixture repair, reproduced on newest main

★ Use PL1's native market fixture operations with explicit staffing and
physical coal/hydro/wires; retain the statement's preceding kW and tariff
snapshot. An idle works does not make its nameplate by-product power, and a
standing load is not removed by switching only the houses off. The old
fixture's conditions must be caused at the new model's actual run. No power
law, aggregate surplus, price, activity map or conservation tolerance is
substituted. The utility's native struck book supplies the invoice prices.
The same standing generating works, finished pulp mill, positive paid and
zero-price unpaid cases, both reloads and both revenue totals remain.

The helper ran the repaired fixture on unchanged main `0b0ed123e`, with only
SectorFlowCheck copied in (source `b270b26b2e218c92433dd678021e56c2487d82fb`;
main SectorFlow `33aced4cf820cd80dafe8df83010d536364ee788`). All generator,
dispatch, paid/unpaid, invoice and reload premises passed. Main failed
fourteen assertions: twelve paid-row/totals assertions, live and reloaded,
plus the original two aggregate-output totals. The native verdict is 1,
batch 4; summary/exit lines are not counted as assertions.

The pre-invoice m5 surplus was 6,281.969866163 kW for Iron & Steel and
8,100.246018585 for Wood Products; their m6 receipts were 3.193053293 and
4.117262224 D$ thousand. Before the unpaid invoice, m8 surplus was
6,283.070693014 and 8,100.978239835; at m9 both receipts and rows were zero.
Baseline evidence is the helper's `target/baseline/r1/`. Parent review kept
the concrete +85/-6 fixture-only patch without alteration and adopted its
exact source blob. The running picked call still uses the earlier compiled
fixture; the repaired branch's native green check is pending after that run.

The repaired fixture's green proof is complete on the identical integrated
model in the isolated tree: SectorFlowCheck native 0 (33.6 seconds), batch
0, one of one passing. The automatic box attempt yielded to a newly arriving
UX9 gate and fell back to the laptop at 82% committed memory. The final
source is `f5970584f03d37094c95a6def257862d990e6088`; parent review adopted
only the additional two diagnostic print lines recording the actual tariff.
Full `src/` comparison then showed no difference between the parent and the
tested helper tree. SectorFlow's source is
`d98451d79c3bb79fbc755f4cd1802f14e5e837df` in both. No production source
has changed since the exact trace comparison.

A second red-on-main call with that final diagnostic source reproduces the
same fourteen assertions and no premise failure (native 1, batch 4; six
seconds on gatebox). The direct paid tariff is
`0.00050828854015431040`, unpaid exactly zero. Both red runs and the green
run, commands, hashes and native logs are copied to
`target/SFP1-evidence/pl1-fixture-0245/{baseline,green}/`. The parent accepts
the exact tested source; it does not replay the same green fixture alone.
The current picked call retains its earlier compiled fixture and is still
in the extra CentralBankCheck selected by BankCheck's native substring
filter (parent AllChecks 42528, child 24976, verified owned at 15:40).
SaveFileCheck/FRW1 and KeptCheck/Partners have not yet run on this main in
that call. Their verdicts and final `--fast` remain required.

The original picked call reached its whole-call 7,200-second limit at
16:02:45 and exited 124, still in the extra CentralBankCheck. The native
process was actively using CPU (about 2,803 CPU seconds at 15:50), not
waiting for input. AllChecks 42528 and child 24976 were gone at 16:02:52;
no other session's process was ended. This incomplete caller is not a
passing suite or a named native CentralBankCheck finding. Its full frozen
logs and wrapper are retained under
`target/SFP1-evidence/integrated-0245/old-pick/`. Required coverage is still
pending and must be completed by subsequent checked calls, never waived
because of time.

Parent `./batch-check.sh --fast` on final source `c67348019`: exit 0,
compile 136 seconds, indexes regenerated and Stale zero firm findings
(218 soft). Evidence: `target/SFP1-evidence/integrated-0245/fast/`, owned
guard PID 8168, finished. The fifteen generated index changes are retained
as produced. Main remains `0b0ed123e` after the fresh fetch. Further named
calls use at least a 14,400-second whole-call budget; the first minimum
budget was insufficient for these native substring-selected nightlies on
the loaded laptop. No game code, fixture law or check bound is relaxed.

### Main 0.9.246 integration and current coverage

Merged main `47a920150` (UX9/UX10, 0.9.246) at `178dd2e13` and pushed.
Only six generated index files conflicted; no source conflict. The two power
caption changes remain in outputRow/outputWords. The integration helper read
their new panel route: pageOf -> operationsPage -> flowCard -> outputsColumn
-> the same outputRow/outputWords, the same columns stacked in the narrow
form. SFP1's row probe and AU1's moneyPictures calls remain, and the main
Kept additions do not overlap AU1's body. The five changed model-file diffs
add view/read helpers; no existing month method changes. A fresh same-host
0/1,200 trace matrix is in progress against this new main (the zero pair is
already exact); the preceding measured matrix remains labelled 0.9.245.

The fresh pick is still 52 literal names, now of 290 registered harnesses.
Native substring selection expands them to 56: BuildCardCheck,
CentralBankCheck, BridgeMapCheck and YoungBankCheck are the four extras.
★ Split the fresh picked coverage into 51 nonbank queries (53 native) and
BankCheck (three native), keeping the long bank loop from holding the FRW1
and AU1 verdicts behind it. All selected native harnesses remain required;
no selector or script is changed. The bank group has a separately compiled
identical-model worktree and waits for a free native check slot.

The nonbank call ran on gatebox, returned in 1,169 seconds, and exited 4:
53 native, 49 passed, three main-known harnesses (FundCheck, OilCheck and
LongPlaytest), and one new SaveFileCheck fixture premise. At m21 the new
household-formation path's native total is 907.42929340628970, studio
29.458443628383280, family 877.97084977790640: family equals total minus
studio exactly, so the old 450-migrant setup no longer causes dust. All its
file, reader and continuation bit laws and audits pass. The fix is to cause
the required native dust with a fixed input, preserving every strict law;
this is delegated to a fresh bounded fixture helper, not approved away.
KeptCheck passed, including AU1/SFP1 and the exact Partners case above.
Full nonbank logs, commands and requested names are copied to
`target/SFP1-evidence/merged-0246/nonbank/`. The current bank verdict,
repaired rent proof and final-source fast check remain pending.

The latest-main trace matrix is complete: main `47a920150` versus merged
model `178dd2e13`, all eight CSVs byte-for-byte equal at both zero and
1,200 months, all 32 archived files verified. The whole-byte manifest is
also unchanged from the preceding measured model. Both 1,200-month native
harness/batch verdicts are zero (main 624 seconds, branch 796); both zero
calls retain the same three deliberately shortened-run assertions. Same
JERUSALEM Oracle JDK 21.0.4+8, same pinned asset hashes, all observed starts
67.1236-82.7207% committed. Evidence and report are copied under
`target/SFP1-evidence/trace-0246/`. All helper-owned jobs ended normally.
No ensemble is owed, as the resume and unchanged trace require.

### Native rent-dust cause on 0.9.246, repaired and green

★ Change only the dedicated native fixture's input stock and cohort mass:
one C08 family apartment stack, eight C07 studio stacks, migration 451.5,
and the same two fixed native billings from m19 to m21. Both housing kinds
still stand, and every opening/file/continuation/audit law is unchanged.
Nearby migrations with the old stock split did not cause dust; the helper
stopped those bounded probes and caused it with actual typed takes. This
does not search for a later played month, invent an aggregate, turn off the
typed market, change a reader, or relax a tolerance/equality.

The actual addition order is the cause: family additions sum to
410.88768708134466, then studio 46.684260805422210 is added, then family
324.68638645744960 crosses the 512 binary boundary, with a final family
116.69526286574089. The total and family accumulators round independently.
At m21 total is 898.95359720995750 (`408c17a0f792f298`), studio
46.684260805422210 (`40475795dbaa9c8c`), family 852.26933640453510
(`408aa22799d848ce`), while total minus studio is 852.26933640453520
(`408aa22799d848cf`): one ulp above the actual saved family weight.
At m22/m23 all five live/load aggregate comparisons and both native money
audits pass, including the second m23 subtraction dust. Founding, both
opening readers, exact JSON/extras and old-format laws all pass.

Full final `./batch-check.sh SaveFileCheck`: exit 0, native one passed,
zero failed, 246 seconds after a 105-second compile. It routed to the
laptop at 76% committed while HO1's dry run held the box; Stale zero firm
findings (219 soft). Source SHA256
`9475f9c5192f449c12f80f20603edd99d58129c3babcae774783697743425431`,
git blob `6576be53207fadf534f9b517fcf510c7244fc6c9`. Parent diff review
kept the exact +5/-3 input/comment patch, with no assertion changed, and
adopted that tested source. The helper restored generated docs and every
owned process ended. Probe/strict/full logs, commands, bits, patch and
report are copied under `target/SFP1-evidence/rent-0246/`. No model or
shared fixture method changes, so the completed native group and latest
trace proof remain applicable. The separate bank group and final fast
check are the remaining verification steps.

### Accepted-evidence audit and bank admission, 2026-12-01 17:56

The bounded read-only rent helper independently recomputed the selection:
52 literal queries expand to 56 native names, split into 53 nonbank and
three bank names. All 53 current nonbank logs share the fresh native JVM
scratch prefix; old bank logs are excluded. Replacing only the dust-fixture
premise result with the exact-source full SaveFileCheck green gives 50
passes and three already-recorded main reds: FundCheck/HT1-H, OilCheck/FS8,
LongPlaytest/DM5. Twelve display harnesses started; none skipped. Native
KeptCheck has 122 AU1 and four SFP1 assertion lines green, and Partners
`0 0 0 0 0`. The helper verified all 32 CSV byte sizes and SHA256s with no
mismatch, the accepted rent source hash, and final fast evidence. Its
15-line report and native PID proof are in `target/SFP1-evidence/final-audit/`.
No model/source/JVM/check/process changes were made by that audit; all its
owned work ended. The bank group's native result remains a real gap.

★ End the artificial box-only admission wait and let the prescribed native
runner choose its ordinary fallback while HO1 owns the dry-run slot.
Before any bank JVM/check started, confirmed the bank run file was absent
and the captured waiter PID 24060 was still the admission-only script, then
ended only that owned process tree (its conhost 6624). The replacement
guard PID 36128 admitted at 83.874% committed, compile passed in eight
seconds, and `./batch-check.sh BankCheck` chose laptop at 84%, one harness
at a time, with a 14,400-second timeout. BankCheck has passed; the native
CentralBankCheck is still running. Native identities were verified through
MSYS and Win32 ancestry: launcher 45996, AllChecks 34172, CentralBankCheck
4488 created 17:49:27. The proof distinguishes unrelated builders' JVMs and
corrects an intermediate shell mapping explicitly. No native run is killed
or duplicated; wait for all three native verdicts before mends.

### Predecessor checkpoint (historical)

Successor recovery of the completed jobs: the predecessor's other-picks
call finished exit 3, 46 harnesses run, 44 passing and only the already
recorded FundCheck and UiSteadyCheck reds. These are the native counts,
distinct from the 42 requested names. The chart's full phase-2 call finished
exit 0: KeptCheck passed in 482 seconds. In that final integrated run the
controlled Partners case had identical dimensions and exactly `0 0 0 0 0`
differing pixels, so the old PJC1 finding did not persist. Its phase-1
finding above remains historical; a current queued/known-red row is owed
only if the fresh 0.9.245 check reproduces it. The phase-2 focus/fast/frozen
directories are empty; their existing launcher logs, not nonexistent copied
directory contents, are the retained evidence. The comparison helper
preserves the prior full chart log, suite verdict and other-pick verdict.

The integrated source review confirms PL1 changed the catalogue fixture's
nameplate expectation: `Sector.powerSold(t)` reads the settled activity and
actual run. The statement books cached surplus times its tariff before the
next month settles. The required correction is to snapshot the preceding
settled kW and tariff, require actual positive sales for every catalogue
sector, and preserve all row/reload/revenue laws. This changes a superseded
fixture expectation, not the model or its cent tolerance (PL1 notes 1-2).
The exact-family extras and rent restore path are unchanged; both readers
continue to restore total, studio and saved family separately. Whether the
two-press fixture still causes dust remains a native check, not an inference
from that unchanged reader.

At the orchestrator's 2026-11-30 20:18 warning of the weekly Codex limit,
all three source mends are committed, AU1's focused controls and the merged
five-model checks pass, and the source/generated indexes are pushed for
continuation. Next collect SFP1-chart's full KeptCheck result (owned launcher
43808, frozen sources adopted at `e34a1572c`), determine whether PJC1's
controlled Partners failure remains after UX8, and collect the queued
SFP1-trace helper's same-host eight-CSV comparison against main `883902655`
at zero and 1,200 months (the helper started at 20:20). The other 42 final
picked names are running from `target/SFP1-other-picks.sh`, owned launcher
22384, started 20:21 at 83.37% committed memory with a 7,200-second timeout
(the saved pick is 48, bounded, review not needed); collect that verdict,
then run final `--fast`, finish these notes and the provisional ship file with
FRW1/AU1's carried rows and any required PJC1 queued/known-red rows before
`### UI`. Validate, push that ship file last and mail mends only after those
checks are complete. No ship file or readiness claim is made yet; no ensemble
or dry run has been started. Continuation paths, jobs and frozen hashes are
also in `target/SFP1-resume-current.md`.

## For the manual

The sector's output flow includes power sold to the grid in its revenue.
The rent regression and chart correction do not change the player's rules.
