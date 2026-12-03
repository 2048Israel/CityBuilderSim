# SW3 with SW4 — first works at their opening, and the site clock

Builder: Codex (GPT-6.1-Sol), branch `batch/SW3`, initially main
`0b0ed123e` (0.9.245). Both queue rows are the requirement; SW4 landed first
in its own commit. This is the provisional review candidate; the ensemble
and dry run follow review and the orchestrator's go.

## Findings and calls

- The source agrees with SW4: the rule branch of `siteUnitMonthsAfter`
  omits the PW2 floor, as do shell waits. `handWait` does not account for
  capped sites as `ruleWait` does.
- ★ Keep the crews' allocation, the player's order and both owners' sites
  unchanged. This batch corrects quotations and the first-order decision;
  SW2 alone determines water's priority in the actual advance.
- ★ No newly saved state, no format bump, no change to the 30% share.
- ★ Reuse `BusinessInvestment.growthFactor`: the average population change
  over up to twelve saved monthly observations (actual intervals, not twelve
  presumed intervals), divided by the latest population. Growth is linear to
  the quote, never below today's demand and never beyond standing plus
  pending housing. No history, one sample, zero population or shrinkage gives
  no uplift. The warrant uses the opening itself, without the advice's extra
  six-to-twelve-month horizon or the player's slack.
- ★ Keep the smallest positive works' nameplate as the threshold's base.
  Among equally small works use the earliest finite opening; a stalled or
  invalid quote contributes no growth. Already-warranted demand keeps its
  existing fast path.
- A read-only MemWatch helper diagnoses the existing growth rule and the
  baseline reproduction, reporting to SW3. The builder retains decisions,
  changes, review and commits.

## Checks

Evidence is kept under `target/sw3/`. The initial `--fast` compile passed;
its Stale JVM overlapped a subsequent compile which replaced its classes,
so that incomplete initial result is superseded by serial final checks.
The first construction fixture used a bare manager without loading its
catalogue; its explicit fixture assertion failed. `initializeTemplates()`
now makes that premise real. The isolated main helper runs the corrected
fixtures before their results are counted as model findings.

`ConstructionControlCheck` on SW4's model passed whole (compile 245 s;
laptop admitted at 83% committed while HO1 held the box), including the
catalogue-wide section 11. Kept detail:
`target/sw3/ConstructionControlCheck-sw4.log`. `tools/pick.sh origin/main
HEAD` is ALL (BuildingManager, 137 readers); its review line says no money,
saves or threading in the diff. The requested stranger review is still owed.

`WaterFirstCheck` passed whole on SW4 (compile 170 s, laptop admitted at
82%), including new sections 3b/3c and the untouched money audit. Detail:
`target/sw3/WaterFirstCheck-sw4.log`. Section 3c calibrates the month to 10%
above the Wind Farm's cap onset, so its released crews are observed without
finishing every site in one month. The catalogue section also advances each
isolated site to compare its actual opening month with the quote.

## Main reproduction (before SW3's model line)

The isolated helper plays the unchanged ensemble policy/player at
`0b0ed123e`, ZERO_HOT, 402 months, each seed in its own JVM via a temporary
named harness. Seed 9: **91 months short, all 91 without a WATER works on
site and warranted false**, no water order or opening. Spans m148–165,
m316–321, m333–342 and m346–402; served 47.4234%–99.9393%. Both the live
service reading and settled-water reading give these counts. Thus the
brief's cause stands on main; its older 89-month count is not today's.
The probe's first bookkeeping assertion expected 402 observer advances;
the driver initializes m1 then observes m2–402 (401 advances), so it was
corrected without changing the model/player or replaying valid seed-9 data.

Seed 15: **7 months short, all 7 without a WATER works on site and warranted
false**, m80–86; served 50.2852%–57.8270%; no water order or opening through
m402. Initial m1 is not short. These are today's paired baselines, not the
brief's older 74-month path. Both main seeds completed before changing
`BuildAdvice.warranted`.

★ Power's existing forecast also includes committed works' electric draw
at their opening (PW9), even with flat population; the first-work read keeps
that. Other measures with no positive population trend retain today's
threshold without pricing a pointless quote. Among equally small works,
the earliest finite quote is used; MAX_VALUE, NaN, infinity and negative
leads cannot manufacture growth or an opening.

The copied new owner sections are red on main, with no failed fixture
premise: construction section 11 40 assertions; WaterFirst floor 3 and
capped-clock 2; Essential first-opening warrant 1; WaterStaff first-opening
case 4 (50 total before adding the clock-reader call). The first-water
fixture reads 14,479.1 demand today, 18,000 threshold, a 16.57-month quote,
and 28,958.2 at that opening. On main it orders nothing and sees no opening
in 60 months. On SW3 `WaterStaffCheck` passes whole (compile 128 s,
laptop 82%): the card and automatic pass order and the works opens after
17 played months. Detail: `target/sw3/WaterStaffCheck-sw3.log`.

The frozen regression at `a5d7b7f9c` stopped at the extra actual-opening
assertion: eight catalogue kinds' isolated two-unit sites did not finish
in their quoted month. All earlier floor checks passed. The helper traced
this before any assertion or model change. `target/sw3/regress.log` records
that exit 4; the named archive was superseded by the green replacement.
The independent diagnosis and the flat-cap mutation below retain the
per-kind failure evidence. No conservation or save assertion was changed.

★ Keep the existing advance and project its cap in the quote. The helper's
numeric diagnostic confirms the self-contained finding: two Coal plants
quote 60 months but finish at 90; two Wind Farms quote 36 but first open at
19 and last at 53; two Biomass plants quote 60 but first open at 31 and last
at 89; two Small Steam Stations quote 15 but finish at 22. The first unit
reduces the site's remaining points and therefore its PW2 cap. Floating
accumulation matters too: Wind's first quoted 18 is actually 19, then the
remaining work takes 34; the extra high-cap tick leaves progress. The
scalar projection uses the same monthly addition, prefix completion and
cap reduction, with the lots' own points; no live stack, crew share,
contract or cash pool is advanced. A positive hair left at a tick stays
in the next tick's quoted opening, including readers using
`ceil(months - 1e-9)`. The rule's per-unit read takes its own floor instead
of scaling the nonlinear whole-site floor. WorksValue uses its existing
per-unit search for build-time kinds; first-plus-interval interpolation
would place a third unit too soon. The catalogue check observes both the
first and last actual opening, printing their quoted dates.

Retained main traces also establish **no Water held line** in all 91 and
7 short/no-site snapshots. Their step is AHEAD, no building, wanted 0,
ordered 0, cut NONE: a recorded step, not an absent one. Evidence:
`.claude/worktrees/SW3-verify/target/sw3-verify/baseline-water-held.json`.

On final candidate `877ae509f`, the full construction check passes with
the stronger first-and-last opening assertions. Quoted/observed dates:
Coal 30/30, 90/90; Wind first `18 + next-tick hair`/19, last 53/53;
Oil-Fired Plant 24/24, 72/72; Diesel 15/15, 45/45; Oil-Fired Turbine
12/12, 36/36; Biomass first `30 + next-tick hair`/31, last 89/89;
Solar 12/12, 36/36; Small Steam first 7.5/8, last 22/22.
`WaterFirstCheck` also passes whole: slip 36 → 36 (zero), WorksValue
opens none before the floor and one at it; its three-unit ordinary and
prospective schedules both count two before the last quote and three at
it. Sixty-eight played months audited, worst relative residual 2.69e-13,
post-audit drift zero. The frozen run archives each named check under
`target/sw3/final-<Harness>/`, with its batch log beside that folder.

## Paired towns on candidate 877ae509f

Unchanged ensemble policy/player, model `877ae509f`, ZERO_HOT, 402 months;
one fresh named-harness JVM per seed, the same Earth/world data as main.

| seed | main short / no works / unwarranted without works | SW3 short / no works / unwarranted without works | first order / observed opening |
|---|---|---|---|
| 9 | 91 / 91 / 91 | 7 / 3 / 0 | m147 / m159 |
| 15 | 7 / 7 / 7 | 16 / 1 / 0 | m279 / m294 |

Seed 9's short span is m144–150 (no site m144–146), served
47.6998%–51.6216%. It orders one treatment plant; the post-placement
first-unit quote is 11.5893 months and its promise 12. Seed 15's short
span moves to m278–293, served 45.3671%–46.4161%, with no site only in
m278. It orders one treatment plant, post-placement quote 19.4898 months
and promise 24; it actually opens sooner as the live crews change. Its
total short months increase, even though the unwarranted/no-site defect
disappears. These are measured differences, not a claim that all shortage
vanished.
Both seeds have no audit failures or new findings. The kept paired
driver is byte-identical to main's Ensemble (SHA256
`f5792ad152d1e4d4a1dd8cb4176e938f74e1ab9d3564d3762ba374f123689a9b`).
Files: `.claude/worktrees/SW3-verify/target/sw3-probe/final877-ZERO_HOT-*`,
with traces, events, CSV and summaries; the baseline is retained alongside
and in `.claude/worktrees/SW3-diagnose/target/sw3-probe/`.

The paired context explains the different phases. Seed 9 recovers in m151,
before its plant opens: demand falls from 14,780 to 3,183. A non-distress
`Wood Products` retirement is recorded then; the approximately 11,600-unit
drop matches the Pulp Mill's draw. Main seed 15's early episode likewise
ends with a recorded retirement at m87, demand falling from 13,729 to
2,139. Candidate seed 15 has no such early load: its later m278 step
from 5,232 to 16,966 persists until the plant opens at m294, then supply is
64,340 against 17,156 demand. The later opening's Pulp Mill identity is an
inference from its unique draw, not a captured construction event.

The cities' end positions are mixed. Seed 15 population rises 12,865 →
13,594 and monthly GDP/price-index 1,176 → 3,105, with nominal cash
63,725 → 1,929 and debt 222 → 93,800 (model money units). Seed 9 population
15,343 → 15,212, GDP/index 1,827 → 1,501, debt 8,095 → 15,429. The paired
warrant finding is improved, not a claim of overall welfare: the 80-run
ensemble is still owed. Context extraction:
`.claude/worktrees/SW3-verify/target/sw3-verify/final-paired-city-context.json`.

## The existing native-wind finding under quotes of the current advance

★ Keep the fixture inputs and the actual clock; restate the plant-name
pin to the physical bridge law. Main's exact production classes make the
original three assertions pass. With the current advance projected, the growth-complete
five-Wind order finishes at +81, after pending coal's +37.5; two Diesel
Stations finish at +45. No complete reserve candidate survives that
window. The existing fallback chooses one Diesel Station (+30), whose
saving ratio is 0.5186648 against one Wind Farm's 0.5092941 (+36). Both
close their own calendar month's physical shortage. Thus requiring Wind
to win is unsupported by those current-model dates; restoring the flat quote or
moving the coal/load dates would hide the finding.

The earlier diagnostic always added Wind, even when printing a Diesel
card. The repaired check independently proves one eligible Wind Farm
closes the native gap before coal, its staffing agrees with native
dispatch, and the ordinary planner still considers a positive-saving,
positive-net wind option. It then evaluates the chosen template/count at
its own fresh quote, requires actual native closure before coal, keeps
the positive used/avoided-value assertions, and holds the automatic order
and saved first-opening deadline to that same choice. No shortlist,
fixture date, load, growth cap, price or staffing input was changed; no
conservation or save check was changed. `EssentialWorksCheck` passes
whole after this test-law repair (compile 183 s, laptop 84%). The
production model remains `877ae509f`, so its paired traces remain valid.

The +81 date is an inherited advance artefact, not a construction law:
PW2 reduces the site's cap as each unit leaves. Two Wind Farms take 53
months and five take 81 against an individual 36-month lead. ★ Queue
that advance defect as SW6 rather than describe its dates as physically
correct. `powerPlan` judges the whole order's opening, which excludes
five Wind here; the fallback Diesel comes from `spread()`, which hardcodes
`closes=true`. The flag proves no native closure. The retained independent
`withChosen == 0`, before pending coal, is the physical law; its positive
used and avoided values and the separate viable-wind assertion stay.

## REV-SW3: required mends and explicitly retained defects

Review at `9b614cad0` found the capped site ahead was still counted as
blocking the entire city pool; the shared `sitePaceMonths` reader did not
include the shrinking-cap floor; off-equipment shell points were counted
as built work; restart and first-group quotes omitted capped other sites;
and a reversed trend could drop the first works' warrant while on site.
The owning fixtures are reproduced on that commit before the mends.

The helper's `review-red3` run compiles (137 s) and shows all 1–8 assertion
reds on unchanged production `9b614cad0`, with their premises true. The
later `review-final` run compiles (135 s), adds the first-group case and
stronger rule-cap fixture, and has 11 expected regressions: Construction
6, WaterFirst 3, WaterStaff 2; all fixture premises and queued-gap
characterizations pass. Files and exact source patches are under
`.claude/worktrees/SW3-verify/target/sw3-verify/review-*`.

| finding | observation on 9b614cad0 | on b67ea84eb / production 058022c56 |
|---|---|---|
| 1, capped Wind ahead of Water | quote 18.555280270152 (ceil 19), actual Water 18, private mine still on site; output 20,636, Wind cap 77.833333333 | quote 17.999829787641, actual 18 |
| 2, visible Coal twins | site 90, visible 60, actual 90 | both twins visible/site/actual 90 |
| 3, real equipment-free Coal shell | own 62,983 of template 86,983 points, progress zero; prequote 43.445040985020, resumed and actual 60 | same fitted shell prequote/resumed/actual 60 |
| 4, rule restart | prequote 7.495610619744, resumed 3.852033017426, actual 4 | prequote and resumed 3.852033017426, actual 4 |
| 4, builders first | depot first with capped Wind beside School: quote 8.137665194383, actual School 5 | quote 4.494087592065, actual 5 |
| 5, combined crews/site clock (SW5) | two Coal, output 1,933: quote 90, actual 105 | unchanged; explicit SW5 characterization |
| 6, pending first works | supply 6,269.954548360, demand 14,479.1, shrinking history: warrant and lacksNow false; on-site first 16.572504708098 versus extra order 40.574202377833 | warrant and lacksNow true, same first/extra leads; promise 17 retained |
| 7, remaining-site cap (SW6) | two Wind quote/actual 53, five 81, individual lead 36 | unchanged; explicit SW6 characterization |
| 8, paid foreign choice (SW7) | city share 1, home 90 versus abroad 60, sold 30 months | unchanged; explicit SW7 characterization |

The existing saved promise is still 17 in case 6, so its getter alone
does not prove crew protection; the warrant and lacksNow assertions are
the red protection predicates. ★ Hold the warrant of a serving works
already on site until it opens, rather than read another order's lead.
★ Pass the shell's actual fitted points from Game.shellPoints; retain
the old four-argument manager API for whole-equipment callers. ★ The
player's prefix quote gives the capped site ahead its cap and the next
site the remainder of the held city pool; no live queue is advanced.
Restart and first-group quotes use the same capped-other rates as their
resumed sites. The shared visible reader takes its own site floor as a
minimum. These are quotation/warrant changes, not an advance or payment
change.

Finding 9 has a separate rule-only case: ten Wind's cap is 778.333333333333
against a raw 3,519.894091216104 share. Prospective and placed waits are
9.035431654860 versus an uncapped 18.185862295611, a 50.3% reduction. No
player order or water-first rule is on. Its dedicated rule-branch-only
mutation restores 18.185862295611 against the placed 9.035431654860 and
fails that assertion, with all premises true; the old 0.07% hand-only
mutation is not its proof.

Mend checkpoint `058022c56` passes fast: compile 95 s, maps regenerated,
Stale zero firm findings (219 soft). Full ConstructionControl passes.
Standalone WaterFirst then exposed a new test-plumbing error: the shared
physical advance utility used `quiet` and `out` initialized only by the
other harness's main; it installed a null System.out during the advance.
The helper traced the full stack. `b67ea84eb` makes that utility independent
with a local muted stream and finally restores its caller. The same output,
1,000-month bound and opened-condition hard failure remain. No fixture,
model, conservation or save law changed. The failed run is retained in
`target/sw3/review-WaterFirst-output-exception/`; it is not counted green.
The serial complete named checks restart on the corrected checkpoint.

On `b67ea84eb` (production model `058022c56`) full ConstructionControl and
standalone full WaterFirst pass. The fresh owner-section baseline also
passes with all four counters zero (compile 101 s). The capped-ahead Water
quote is now 17.999829787641 and its actual opening is 18; the first-group
School quote is 4.494087592065 and actual opening 5. The strong rule-only
prospective and placed waits both remain 9.035431654860, against uncapped
18.185862295611. Kept fresh owner evidence:
`.claude/worktrees/SW3-verify/target/sw3-verify/guard-green-owner-*`.

The on-site-warrant mend changes the played trace. The `877ae509f` pairs
above are the earlier candidate's evidence, not a final trace claim. The
post-SHIP ensemble must supply final paired words for seeds 9 and 15 as
well as the early-month window.

Seven new independent mutations of the mended model all compile and exit
4 on their intended owner assertions, with all fixture premises green.
Each restores production before the next; no test or fixture is mutated.

| removed model guard | owner assertions red |
|---|---|
| capped prefix ahead (`prefix`) | WaterFirst 1 |
| shared visible floor (`visible`) | Construction 4 |
| actual fitted-shell call (`shell`) | Construction 2 |
| capped other sites in rule restart (`rule-restart`) | WaterFirst 1 |
| capped other sites in first group (`first-group`) | WaterFirst 1 |
| on-site warrant held (`on-site`) | WaterStaff 2 |
| prospective rule capped rates alone (`rule-after`) | WaterFirst 1 |

The seven diffs, assertion labels and batch/compile/suite outputs are
`.claude/worktrees/SW3-verify/target/sw3-verify/guard-<case>-*`.
`guard-green-owner-*` is the prior zero-failure baseline. The helper
restored clean `b67ea84eb`, removed the temporary registry/wrapper and
ended every mutation job. Its last classes are a mutant and need a
recompile before reuse; the builder's named checks use a different
worktree and class tree.

HO1 shipped while the checks were running. `bfc11d374` merges main
`3f045f47b` (0.9.247, inherited format 67); all production merges are
automatic, with only generated-index conflicts. Those indexes are
regenerated from the merged source. SW3 adds no saved field or format
change; the published HO1 format policy is retained.

The pre-HO1 retry passes ConstructionControl, WaterFirst, WaterStaff,
EssentialWorks, BuildAdvice, WorksFinance, BuildersFirst, DeathCareFirst
and ReadPath whole. AutoBuild exits 3 with only the same FS12 replay-order
fixture (233.6 s, zero replay drift), independently confirmed from the
archive. SaveFile's inner batch finishes suite/maps/Stale green, but an
edit to the local scratch wrapper while Bash was reading it causes an
outer parse error after that result. That wrapper run is not counted as
the final save validation; its logs are retained under
`target/sw3/review-Save-wrapper-edit/`. The wrapper is restored and syntax
checked after its process ended. Fresh named validation follows the HO1
merge; no running script is edited again.

The newest published ensemble baseline is `docs/ensemble/0.9.247.md`
(HO1's label is resolved to its version by publication). The normal CSV
genuinely starts at month 2: its `pre` field is a policy phase, not a
before-month observation. An optional founding sidecar is being added
before delta review so the one final 80 can read literal months 1–24
without changing the scored CSV or manufacturing an unread M1 audit row.

The HO1 merge's fast check passes (compile 164 s, Stale zero firm / 219
soft). Refreshed complete ConstructionControl, WaterFirst, WaterStaff,
EssentialWorks and BuildAdvice pass. Refreshed AutoBuild has a **new**
coverage red: `after every pass every service it keeps is at the margin's
target, has works under way, or the pass said why not (1 otherwise)`.
The chain stops there. This is not the accepted FS12 replay-order line and
is not passed as known. Its whole output and suite/batch verdict are kept
in `target/sw3/ho1-AutoBuild-new-red/`. A helper runs the unchanged owning
603-month fixture with diagnostic output, then the same fixture on main,
before any mend or check-law decision. Telemetry work pauses for that
diagnosis; no coverage assertion or premise is weakened.

The unchanged owning fixture reproduces that red on `bfc11d374` (one
unexplained service in 604 passes) and is green on main `3f045f47b` (601
passes). At m463 Police was AHEAD with no order or hold. Four later orders
in the same pass lengthen its quoted opening: two distribution substations,
three gravel roads, one walk-in clinic and one small childcare building.
At the end Police is warranted, with supply 4.32 against demand
29.9233126564, no police site, and cash 11973.0487564. The station's
120 capacity gives a threshold of 36; its new lead is 23.3764800829 months.
On main that pass remains below the threshold, demand 22.2032181616.
The finding is a stale decision after an actual queue change, not a
permitted unexplained shortage. Diagnostic logs and the test-only output
patches are under `SW3-verify/target/sw3-verify/auto-coverage-*`.

★ Reconsider unresolved AHEAD decisions after the pass's own commitments
move their quotes. Close the held planning scope and measure the current
queue afresh; each affected measure gets at most one further attempt,
through the original order and funding code. Existing orders and explained
holds keep their places. The ground link still gets at most its original
one attempt. This adds no saved state and changes no payment or allocation
formula. Commit `c9adb52bd` passes fast (147 s compile, Stale zero firm / 219
soft) and the complete AutoBuildCheck, including the formerly red coverage
law. The kept logs are `target/sw3/coverage-fast.log` and
`target/sw3/coverage-AutoBuildCheck.log`.

A source-only helper review identifies a second edge: the fresh round
must also use the original funding preparation which releases a lower
priority ask's held cash for a current unfunded shortage. The original
m463 case has cash available and does not prove this separate law.
AskProceedsCheck's new section 6 proves it red on `c9adb52bd`, before the
mend: all eight setup premises and three independent monetary checks are
green; exactly two ordering/release assertions fail. A genuine initial
Police AHEAD decision becomes warranted and physically short when four
paid University buildings move its raw quote from 4.533092 to 62.031632
months (supply 4.32, demand 17.597776). A valid lower Water expansion ask
has a real partial bond sale, proceeds 1937.998213 and principal
1949.488311. The debt limit stays 6 and the ratio is 0.379106; the sale
uses the market's available funding. Held funds are 2313.046876, free cash
375.048663, and the first Police cost 1925.447081. Police precedes Water
in the actual kept order (indices 1 and 4). Yet the old final round leaves
Water open and records Police HELD/DEBT with zero ordered. Cash remains
2436.459384; principal, borrowed total and bond count do not drift.

★ Share the original lower-ask release block with the fresh round, after
it has found an actual unresolved work to reconsider. Keep its priority,
cost, affordability and withdrawal rules verbatim. This releases the
reservation before the same normal ordering/funding helper; no new debit,
borrow, refund or price formula is introduced. The new owner section
keeps the independent cash/principal checks. Its first setup attempt had
standing Police and an inadmissible ask; those premise failures are
retained, never counted as model reds. The final fixture founds without
Police and uses a permitted real sale with unchanged policy. Exact run
source, owner patch, compile/suite output and diagnostics are under
`SW3-verify/target/sw3-verify/late-funding-*`.

On `c6846d8ef`, full AskProceedsCheck exits 0 (compile 124 s; the laptop
waits at 85% admission while UX11's dry run holds the box). The formerly
red section closes Water and orders one Police Station for 1925.447081,
cash 2436.459384 to 511.012303. It borrows nothing more and principal stays
1949.488311. All existing owner checks and the independent monetary
assertions pass. Maps regenerate; Stale is zero firm / 219 soft. The
complete output is archived in `target/sw3/reviewfinal-AskProceedsCheck/`.
The helper's isolated removal of only the new final-round call compiles
(119 s), exits 4 and reproduces exactly the two ordering/release reds.
All eight setup and three monetary assertions remain green. The initial
release stage and its funding rules stay intact; the only model mutation
is that final-round call. It is restored afterward with the tracked helper
tree clean at `c6846d8ef`, and every helper job ends. Exact diff, compile,
suite and assertion outputs plus `funding-guard-proof.json` are retained
under `SW3-verify/target/sw3-verify/funding-guard-*`. The already-open call
finishes under the orchestrator's explicit allowance; later local JVM
starts use the stricter under-80 admission rule.

The same serial sequence passes full AutoBuildCheck (413 s on the laptop,
including an admission hold) and HeldQuotesCheck (the box, back in 34 s).
Both exit 0, with Stale zero firm / 219 soft. PowerWiresCheck then exits 4
and the sequence stops: new reds include frontier contiguity, timing and
promise premises, and the cancelled-grid comparison. Its complete owner,
suite and batch outputs are kept under
`target/sw3/reviewfinal-PowerWiresCheck/`. A helper diagnoses unchanged
owner fixtures against current main before any mend or law restatement;
none is silently accepted or passed as a global known red. Telemetry
remains paused for that diagnosis.

The helper classifies nine new assertions (plus the harness's exit line),
zero known: section 8 has three, 8b two frontier laws and a timing premise,
9 and 9b a promise premise each, and 12 the cancellation comparison.
PowerWiresCheck source is byte-unchanged from current main `73ec4f53b`.
Its unchanged complete main control exits 0 on the box (22 s), retained as
`SW3-verify/target/sw3-verify/power-wires-main73-*`. A bounded print-only
probe of the existing failing SW3 fixtures follows; no load, date, count,
model line or assertion is changed for that diagnosis.

The initial diagnosis finds a P1 in Wires.dates: its window starts at
`wait(game, suggestion, count)`, the whole batch's last completion. The
current advance can open earlier units well before that. Section 8's
physical premises remain true: SW3 orders seven plants against main's
zero; the native law-on/off results become identical, first plants at 2
and wires at 10, with 8163.809 kW-months idle. The current quote exposes
that missed window; it must not be reverted to conceal it. The initial
oracle also has disconnected counts (reserve .5 with two grid units:
one disallowed, 2–17 allowed; reserve 0: one disallowed, 2–9 allowed),
so its prefix search is not proof of physical safety. Other timing/search
premises are now false and need classification after the model mend.
No cancelled-capacity leak is shown: the cancelled case holds zero while
the no-site case orders a fresh grid and seven plants through the changed
window. The zero-carry law stays.

★ Mend the wire window against the same prospective batch's per-unit
commissioning and availability in each month, retaining final-count
rechecks and every protected carry month. A quote for a separate one-unit
order would have different crews and is not that batch's first unit.
★ Add a narrow read-only prospective-unit BuildingManager entry reusing
its quote/site-prefix/clock arithmetic: siteUnitMonthsAfter needs an
existing stack, and BuildQuote only exposes the whole completion. Keep
the old reader's null-stack contract, the actual advance, allocation,
payments and saved state. The new entry gets actual first/last-opening
guards in the owning construction section, including a queue-ahead case.
This addresses wire safety; powerPlan's whole-order economic horizon and
the wider physical clock defects remain explicitly queued.

The print-only diagnostic fixture completes with all nine reds unchanged
and all 122 native money audits closing (worst 4.80e-08). For section 8's
seven-unit batch, the whole quote is 38 months and a different one-unit
order quotes 15; the placed batch's unit quotes are first 2.320847752 and
last 38, with the grid's first 21.215447290. Wires reads only 38, 39 and
40. The saved promise counter-case still has predicted and placed carry
15000 at deadlines 42/43, so no prospective/placed carry inconsistency
is established by it. Data and the 33-line read/print-only diagnostic
patch are retained in `power-wires-probe-owner-early.log` and
`power-wires-diagnostic.patch` under the helper's artifact directory.

The first model-only prototype compiles in 132 s and runs the original
power assertions unchanged. It clears the three native-idle comparison
reds and the cancellation comparison; six assertions remain, including
two contiguity laws, a whole-order cash timing premise and promise
expectations/search premises. All 122 native audits close (worst
4.21e-08), and save round-trip remains green. This is not a complete green
wrapper verdict: only the captured own controller is stopped after the
fixture ends, while the post-judge waits for the under-80 gate. The outer
diagnostic is labelled interrupted; its raw owner data and exact source
remain under `power-wires-v1-*`.

★ The parent diff review catches another necessary case before accepting
that prototype: adding units can accelerate an older pending unit of the
same template before any newly added unit opens. The independent old
schedule supplies the exemption; the accelerated unit must not exempt
itself or be skipped because the new-unit count is zero. The first
prototype still reports native idle 1743 against 8164 with the law off
(first plants 6, wires 10), despite the comparison assertions passing.
The fuller model and an independent pending-Wind/grid-between guard are
therefore required. Quote and credited capacity must use the same prefix
curve, including full queue-ahead time for old and new units.

The source bounds are explicit: generated power counts are at most
MOST (2^22), and powerPlan rejects a lead beyond
Integer.MAX_VALUE minus the current month and twelve. Its planning date
is no more than eleven months past the rounded lead. Thus generated dates
stay below 2^31; a double increment at 2^53 cannot stall this path.
★ Stream every integer month and the final planning date, with bounded
read memoization that recomputes evicted values. This avoids allocating
the entire widened window before a short-circuit, without omitting a
month or adding an economic horizon/cap. Exact descending feasibility
matches the existing final-count recheck. These are finite bounds, not a
worst-case runtime guarantee; no concrete generated pathological runtime
has been established by this review.

The fuller model-only run (actual source v3, retained label
`power-wires-model-v2`) finishes normally with batch exit 4 and the
original assertions unchanged. Its native rule-on result is first plants
9, first wires 9, idle zero; rule-off remains 2/10 and 8163.809 idle.
All 122 native audits close (worst 4.96e-08), and the actual nonempty
promise/save case remains green, reporting 10.59 MW at m24. Nine assertion
reds remain: the earlier seven timing/oracle/promise expectations plus
the section-8 premise that even the corrected run opens plants before
wires and that same premise embedded in its idle assertion. That premise
requires the failure the model now prevents. Full outputs, native fixture
44776, launch IDs and the exact frozen source are retained as
`power-wires-model-v2-*`.

★ Keep the old physical data and restate that test to positive corrected
commissioning, the rule-off early-opening premise and strict idle
reduction. The independent frontier must read actual placed unit
schedules and verify the chosen feasible count, not assume contiguity or
copy Wires' answer. Promise expectations must follow independently
commissioned capacity and every protected carry month; positive nonempty
promise and save coverage stays. A changed WIRES hold is accepted only
with its independently true wire constraint, while the original builder
effect is still measured. If an old setup no longer causes second-unit
slippage, retain its actual effect and add a genuine separate positive
scenario. No existing load, date, quantity, staffing or cash is retuned.
The new construction reader guards compare prospective first/last dates,
old/new combined prefixes and legacy hand readers with actual openings
for the catalogue and the school-ahead Wind queue.

Main UX7 (`62a04e49b`, 0.9.249) is merged as `8f86880` at a clean boundary.
Incoming simulation classes do not change; BuildCard adds read-only
grouping, comparison and owner-label helpers. Four generated pages
conflict and temporarily retain ours for the later regeneration. The
orchestrator reserves the box for SFP1 until about 23:20 and reiterates
the 80% laptop ceiling; new box calls wait until that reservation ends.

The first new clock-owner run has eight reds in its added HAND fixtures,
but their ownership premise is wrong: zero-value City contracts disappear
on the first advance, after which the physical queues run in parallel
(School 502, old Wind 179). These are fixture-plumbing failures, not model
proof. Only the new fixtures' contract bookkeeping is corrected to positive
owed amounts; their quantities, work points, output and order stay fixed.
The separate oracle's copied queue likewise books the positive complete
quote, with no real-city money action. All eight catalogue prospective
FIRST/LAST checks already pass (Wind first 18.000000001, actual 19; last
53, actual 53). The failed run and correction remain in
`clock-reader-green2-*`.

Source review also finds the new reader's likely empty-site HAND defect:
handOn requires the key among live city sites, so a prospective empty Wind
site routes as ordinary shares (207.731) instead of keeping School's full
wait ahead (258). The old Wind site routes HAND. The corrected ownership
fixture is rerun before that route is mended; no normative red is claimed
from its invalid predecessor. ★ Reuse the existing quote's prospective
HAND routing against projected keys, without mutating the actual queue.

The corrected fixture then proves that defect before the route change:
`clock-reader-routing-red-*` compiles in 86 seconds and exits 4 with three
normative failures and zero failed fixture premises. School really opens
at 111; an empty Wind batch first opens at 258 and last at 406, against
the prospective reader's 207.731078699095 and 415.462157398189. With two
old plus two new Wind units, the first opens at 258, the first new unit
at 553 and the last at 701; the existing-site and independent legacy
readers agree. All eight catalogue FIRST/LAST laws stay green. The
native child is admitted at 79.607% committed, and this call ends normally
before the narrow prospective-route mend begins. HEAD, exact source patch
and source hashes are retained beside its output.

That isolated prospective-route mend passes in `clock-reader-route-green-*`
(compile 87 seconds, batch exit 0). School remains 111; empty Wind first
258 and last 406 match quotes 258 and 405.473684210526. Old two plus new
two first 258, first-new 553 and last 701 match 258, 552.947368421053 and
700.421052631579. Every old-site, legacy and catalogue guard remains green.
The exact route-only delta is `reader-route-isolated.patch`. The intended
v4 model and these construction guards are checkpointed on the builder
branch before the independent mutations; the PowerWires owner update and
its full named run remain owed. No actual queue, allocation, advance,
payment or saved-state path changes in this reader.

The independent first-prefix mutation replaces only the requested prefix
with the combined site's last unit. `reader-prefix-first-*` compiles and
exits 4 with **12 normative failures, zero failed fixture premises**: all
eight catalogue FIRST laws, plus FIRST/first-NEW in both HAND cases. LAST,
actual queue setup and the legacy baseline remain green. The intended v4
source is restored byte for byte after the call. Its compile initially
waits above 80%; the last recorded JVM admission is 77.165% at 00:10:12
on December 2. The tool result is not delivered until about 01:15, so no
progress through that interval is inferred from the late receipt. At
01:16 the builder reads 62.211% and the box has no active runs, with seven
minutes of DM5's reservation remaining.

The next owner call, `power-owner-v4-red-*`, exits 4 with seven assertions
still under diagnosis. Its 110 native money audits close (worst residual
4.96e-8), the enabled rule's native idle remains zero against 8,163.809
kW-months disabled, exact final-frontier comparisons pass, and the primary
nonempty promise and save/reload laws pass. The added old-Wind and
same-cancel cases have no real same-template card yet, so they establish
no model red. The added later-carry map incorrectly assumes two pending
grid units before the pass: the pass really pays for two more, leaving
four. That expected queue must include the paid order. Its later baseline
also needs the already-delivered carry distinguished from the pending
second deadline. The original heavy search reaches a nominal 37-unit
countercard only after an earlier draw has made the promise late; its
BUILDERS hold is retained while that incomplete placement law is traced.
No production mend is inferred from these failed setup assumptions; all
original inputs and monetary/save laws remain fixed.

The cancellation addition to WaterStaff's existing shrinking-town fixture
then shows **two predicate reds with every fixture, no-replacement and
money assertion green**, before the mend (`water-cancel-red-*`, compile
159 seconds, normal exit 4). The real first Water site is still physically
pending and marked cancelling, demand remains below the 30% threshold,
and growth is nonpositive; both warranted and lacksNow incorrectly stay
true. The next pass is AHEAD, orders zero and keeps raw deadline **17**
(the helper's first report said 47 and is corrected against the log).
★ Only a live committed site gets the on-site warrant bonus. Add the
existing cancellation flag to that condition; do not change pending
capacity, remembered deadlines, pause policy or cancellation settlement.
`water-cancel-green-*` compiles in 151 seconds and exits 0 with the same
owning section and wrapper. Its test source is unchanged between runs.
The raw deadline stays an observation, while the predicates end the
cancelled work's protection. The local checkpoint includes both the
two-line model delta and this addition to WaterStaffCheck.

The focused old/cancel/cash diagnostic (`power-cancel-cash-v4-red-*`)
still has no real Wind card in its two new 20,000-demand setups and finds
no cash hazard in six bounded scenarios. All 108 native setup audits close.
The real foreign API refuses the care-two/four cases as nothing left;
care-three has a zero-owed/pace record and no usable card. Those outcomes
do not prove a cash-cut guard. Only the new cancellation fixture changes
to the firm Small Steam template, after Wind's eligibility fails; original
fixtures stay fixed. `same-plant-cancel-red-*` then compiles in 121 seconds
and shows two normative reds with every fixture/invariant green: raw old
one is cancelled, the actual card is real, the NEW slot/date is finite,
and independent NEW capacity is exactly one. The model credits OLD one
and combined two. That is the guarded defect before the filtered-old clamp.

The filtered-old clamp then passes that guard (`same-plant-cancel-green-*`,
exit 0). ★ Credit at most the old units in the existing cancellation-filtered
plants map, retaining the raw physical old count only as the NEW-slot prefix
offset. No cancellation or replacement policy changes. The self-contained
owning addition and main call are extracted against the original
PowerWiresCheck, without the other still-unproved owner rewrites. That
portable version compiles in 139 seconds; its runtime waits above 80%
committed in `same-plant-cancel-standalone-green-*`. The builder checkpoints
the checked model delta and compiling isolated guard, explicitly leaving
that portable runtime and the full named owner pass owed.

★ Stop the speculative foreign cash search after its six inconclusive
cases. The actual post-money wiresFinal call and the crewLimit call/late
protection loop are unchanged by this batch. Retain the original inputs,
their actual hold/effect and every monetary/save law; call-site-specific
mutation coverage remains **unproved**, not a claimed model finding or a
hypothetical queued bug. The changed unit-window, prefix, filtered-old
capacity and full relied-map laws still require independent owning reds.

★ Prepare passive final-ensemble evidence in `tools/ensemble/Ensemble.java`
while the helper owns the power diagnosis; start no overlapping parent JVM.
`ensemble.initial=true` writes one separate unplayed founding row, keeping
the scored CSV's first month at two. `ensemble.waterTrace=true` writes
before/after `.water.tsv` only for ZERO_HOT seeds 9 and 15 through literal
month 402: current and settled service, warrant, pending/standing works,
first pending versus additional-unit quote, actual controller outcome/cut/
wanted/ordered/held words, debt/GDP and its limit. Both are off by default,
compose the prior passive observer and restore it without clobbering a
deliberate replacement. No model getter, player, scorer or primary writer
changes. This source is checkpointed **unverified**: the same-platform
OFF/ON byte comparison, observer lifecycle and schema proof remain owed
on the final model before mends. These are sidecars, never unaudited scored
rows or a substitute for the final reviewed 80-town run.

Main `222cb4ea1` (DM5, 0.9.250) arrives before the passive proof. The
builder first restores its temporary AllChecks registration byte for byte,
then merges main; production merges automatically. The two generated
harness/map indexes temporarily retain ours for final regeneration. The
incoming source is DistrictPlan, LongPlaytest's layout watch, MapCheck,
PlanCheck and GameVersion. A static helper comparison checks the incoming
player/observer and money/save paths before the two-run proof. The
temporary proof wrapper is not part of this merge or its committed source.

The portable cancellation guard then completes normally with exit 0:
`same-plant-cancel-standalone-green-*`, compile 139 seconds, final child
admission 79.4543%. Its independent NEW quote is 22.4166667 months and
the card date is 472; credited capacity is OLD zero/NEW one. Both real
fixture premises, both capacity laws and cash/principal/progress/cancel
invariants pass. The earlier "runtime owed" checkpoint is superseded by
this result, not by an inferred timeout or an unexecuted source review.

DM5's static comparison (`dm5-static-review.txt` under the helper's kept
target) finds no incoming player/deciding/action, economic quote, money,
passiveObserver, saved-schema or SAVE_FORMAT change. DistrictPlan changes
map-box relocation, including avoiding resource fields; LongPlaytest
changes layout-watch classification/counters and mine sent-on counting.
Map/log bytes are not claimed identical. The merged own-model files
AutoBuilder, BuildingManager and BuildAdvice remain byte-identical to the
helper's intended model (`ddde-parent-model-identity.json`).

The first Windows OFF telemetry call passes functionally, but `--here`
omits the canonical per-child admission property. Its OFF data remains
diagnostic evidence. Its queued ON call is stopped before the AllChecks
JVM or city starts; the MSYS descendants require separate cleanup by
their captured numeric IDs, each verified by creation time and the owned
proof command. No other session's process is stopped. ★ Supply the
existing cbs.admit shell and parallel=1 explicitly even with --here, then
repeat both calls; the final child hook records a fresh under-80 reading.

The corrected **same-Windows, fresh-JVM OFF and ON calls both exit 0**
on merged model `2b849904c`, source feature `8fc04d669`, series
`final-2b849904c-r2-20261202`. OFF compiles in 254 seconds including
admission waits; ON compiles in 12 seconds. Each retains exactly 23
clean audited scored rows for literal m2–24 and forwards 23 before/23
after callbacks to the prior observer, restoring its identity. ON adds
exactly one unplayed m1 row (audit explicitly unavailable), and exactly
46 complete water rows: before m1–23 and after m2–24. All requested fields
and policy/seed/phase keys pass. `Files.mismatch` reports **-1** for both
raw primary CSV and retirement streams; no normalization is used.
Primary SHA256 is
`a5ede84eea4aa5773f469227d4ec6815b07e8423670227c5721abb89899138c6`;
retirements are
`f0730856909944bf3a0dec4e8622ab59ab5edc83884199b1ed7bdcdc266b04cc`.
Final proof source, source hashes, controller/PID/admission records,
driver/compile/suite logs and raw sidecars are kept in `target/sw3/`,
under `passive-{off,on}-r2-2b849904c*`; the wrapper's source is
`Sw3InitialTelemetryCheck-final-source.java`. The temporary registry is
restored hash-exact, the owned temporary source/map removed, and temporary
generated-doc changes preserved separately then restored for final
regeneration. The helper receives the JVM slot only after both calls end.
This bounded passive proof is not the final reviewed ensemble or a new
baseline. Full owning greens, remaining changed-law mutations, the final
named suite/fast check, stranger SHIP and the 80-town run are still owed.

The next unmutated Power owner attempt, `power-owner-event-green-*`,
compiles in 148 seconds but is **interrupted for the restart cutoff**.
Its timeout is stopped at 04:20:49; escaped MSYS AllChecks/JDK/owner
processes are ended by their captured numeric IDs and verified absent at
04:24. The owner briefly enters during cleanup, so its output is partial,
not a no-entry claim, completed green, model red or diagnosed exception.
The batch's incomplete-summary result records that interruption. No
mutants start. The helper preserves exact source, registry patches,
wrapper proof sources and partial logs in its `target/sw3-verify/reboot-0424/`,
updates `resume-0314.txt`, restores its registry and intended unmutated
production, and removes temporary source wrappers. Test cleanup remains
unproved and is not copied into the parent. All helper jobs are ended
before the scheduled 05:00 restart; fresh owner greens and the remaining
matrix resume afterward. The permanent parent tree is clean and pushed,
with the provisional marker intact and no mends/readiness claim.

At 04:34 committed memory falls to 71.700%, leaving a safe short-check
window. The builder applies the helper's exact two test-only cleanup
patches and runs **one full named PowerWiresCheck** on the merged parent;
production remains unchanged. Compile is 94 seconds, final child admission
77.3828%, and the run completes before the cutoff with **eight assertions
red**. Three original native capacity/wire-bound-month laws, the added
old-unit fixture premise, three heavy-order laws and the added later-map
premise require diagnosis. The summary reports no monetary/save law red;
neither a model defect nor an incomplete law is inferred from that alone.
Exact source, test diff, complete driver/batch/suite/compile output and
PID/admission evidence are kept in `target/sw3/power-owner-parent-preboot*`.
The WaterFirst five-line API assertion compiles in that call but is not
run and is not called green. After archiving, both unproved test files and
their generated-doc changes are restored to the committed parent. The
helper receives the new full findings for post-boot source/native tracing;
no successor JVM starts. The branch remains a clean provisional checkpoint.

The machine resumes after the 05:01 restart. At 05:06 the parent is
hash-clean at pushed checkpoint `9505608d1`, with no edit, commit, push,
gate or JVM left in flight; only the passive clock wait was cut off.
Committed memory is 44.624%. Per the orchestrator's instruction, main
`76d154f91` (0.9.251 UX17 with EIF1/EDL1, followed by KBQ1 records) is
merged after boot. Production merges automatically; the generated
harness table, map index and month-order document temporarily retain ours
for final regeneration. A helper checks incoming Alerts, CityNeeds,
Unemployment, Inbox and the display changes for deciding/quote/observer/
money/save effects while tracing the eight preserved full-owner findings.
No new fixture or production mend is assumed from the incomplete pre-boot
attempt or from the merge itself.

The post-boot source account corrects the count above from seven to eight:
the driver footer counts eight assertion failures, and the suite's ninth
failure is the owner's nonzero exit. The additional assertion compares
wire-bound months for equality even though the enabled rule reduces them
from eight to seven. The two final native capacity deficits remain actual
observations, requiring diagnosis rather than dismissal: 13,628 against
15,000 kW, and 17,271 against 20,000 kW. All 393 money audits close, with
worst residual 5.15e-8 against the fixture's 0.000259 tolerance; save checks
remain green. A single print-only diagnostic preserves every fixture input
and assertion while recording the remaining plants, commitments and actual
unit completion sequence.

The incoming 0.9.251 source review finds no change to automatic ordering,
quote algorithms, economic flow, saved schema or the ensemble observer.
CityNeeds records the struck/delivered verdict for display; Alerts and
Inbox use that reading. BuildAdvice's display consumes the verdict for its
rings, while the deciding actor still reads raw service/level. The extracted
Unemployment helper preserves its old arithmetic. Visible readings and
stories can differ; no byte-identical played trace is inferred from this
source comparison.

The post-boot native diagnostic keeps the original section-3 towns, fixed
16-month window and all assertions unchanged. In 3a, crew output falls
from 242 to 56. At m19 the enabled rule has ordered 13 plants: seven stand
and six remain on site, with 145.097 of 1,614 construction points done.
The first and last remaining plants quote another 16.255 and 192.713
months; the two pending grid units quote 92.005 months to their first.
The actual final offer remains 13,628 against 15,000 kW, and delivered
shares are .8730 enabled versus .9262 disabled. The protected care centre
has received 3,324 versus 3,064 points. Those delivery costs remain visible:
the purported 16-month completion law has no fulfilled completion premise.
The last plant step is 0/9 BUILDERS, explicitly preserving the wires, with
59 recorded promise dates. No wrong commissioning window is established
by this observation.

In 3b the pass at m18 reads 15 MW of carry and crew output 14. It holds
0/20 plants for WIRES, with 15 standing and two pending (234.384 of 538
points). At the end of the next month the grid reaches 20 MW and a plant
opens: 16 stand and one remains, with 1.250 of 269 points done. The struck
dispatch offered 17,270.885 kW; current-state power is 17,628.485 kW, and
the fresh card permits four units. Comparing that dispatch to the newly
commissioned end-state grid conflates phases. Fewer wire-bound months
(seven versus eight) also cannot establish an adverse effect merely by
failing equality. The original native output, delivery and care effects
are retained while the unsupported deadline/phase laws are restated.

★ Limited crews can delay one work while another protected work advances;
there is no physical promise that every allowed plant finishes within a
fixed 16-month observation window. [GAO's Schedule Assessment Guide,
resource assignments and leveling](https://www.gao.gov/assets/gao-16-89g.pdf)
describes the schedule delays caused by competing finite resources. This
supports the finite-crews account, not the inherited harmonic site-cap
artefact left to SW6. The diagnostic's first old-unit drain is interrupted
by a formatting exception in its added print-only code; it is not a model
finding or a green run. A corrected section-only diagnostic follows.

The corrected old-unit diagnostic completes normally, with one false
bounded-horizon premise and no formatting exception. At constant output
24, the baseline opens its first and second old Small Steam units in
months 117 and 318, with grid in 296. Adding one unit opens the old units
in 82 and 198, grid in 303, and the new unit in 364. The required native
ordering 198 < 303 < 318 < 364 therefore holds with the same fixture data.
The earlier loop stopped at the quoted 244.209 + 1, before those events.

The added site's weight falls from 150.642617 to 100.428411 to 50.214206;
its ordinary rule shares fall from 3.304547683 to 2.309007124 to
1.212846723 points per month as units open. The caps 53.8, 35.8667 and
17.9333 never bind. Grid's first opening in m303 halves the other weight
from 943.432321 to 471.716160 and raises the plant's share again. The new
prospective reader equals the existing held-share reader: both give
81.40297/162.80594/244.20891 against native 82/198/364. The baseline's last
held quote is 233.00058 against native 318. This identifies the same
changing crew-share approximation already assigned to SW5, even without
a cap-held phase. Its brief now includes this quantified characterization.
No independent SW3 cap or wire-window defect is established by that gap.
The new fixture must observe the actual completion events rather than
use the known optimistic quote as its loop bound. The original native
ordering and all old/new capacity-window assertions remain its laws.

The passive proof is repeated on the final intended production model
after merging 0.9.251, at records checkpoint `e8fab9e24` (production is
unchanged from `927999a86`). Fresh same-platform OFF and ON named calls
both exit 0; compile takes 100 and 12 seconds. Immediately preceding
committed-memory readings are 49.3621% and 51.5907%, with the stricter
child-admission hook active. Each has 23 scored rows for literal months
2–24 and 23 before/23 after calls to the previous observer, whose identity
is restored. OFF and ON scored CSV bytes and retirement bytes are exactly
equal (`Files.mismatch == -1`); their SHA-256 values remain
`a5ede84eea4aa5773f469227d4ec6815b07e8423670227c5721abb89899138c6` and
`f0730856909944bf3a0dec4e8622ab59ab5edc83884199b1ed7bdcdc266b04cc`.
The ON sidecars contain the single unplayed m1 row with unavailable audit
and exactly 46 correctly shaped water rows, before m1–23 and after m2–24.
Logs and frozen evidence are `target/sw3/passive-{off,on}-final-e8fab9e24*`;
the actual CSVs and sidecars are under
`target/checks/initial-telemetry/final-e8fab9e24-20261202/`.
Both jobs end normally. The temporary registry entry is restored
hash-exactly, the temporary source/map are deleted, and generated docs are
archived then restored for final regeneration without that entry. No
normal ensemble run has been substituted by this bounded passive proof.

The reviewed owner cleanup passes both full named checks, each batch exit
0: PowerWires compiles in 102 seconds and WaterFirst in nine. The final
saved-ledger comparison is **eight wire-bound months in each run**, zero
new bound months and zero months with extra unserved load. The earlier
seven/eight count was an end-state comparison, not a measured dispatch
benefit. Actual ending deficits remain 1,371.508 and 2,729.115 kW, and the
care-progress comparison remains 3,324/3,064 points. All 393 native money
audits close (worst 5.15e-8), with both save laws green. The old-unit native
sequence and the asserted model window at its first accelerated old unit
pass. Water's prospective School prefix is 3.627261703663, identical to
the placed-site quote against uncapped 7.300689593228. Full frozen output,
source hashes and diffs are in the helper's
`target/sw3-verify/owners-final-{PowerWires,WaterFirst}-green-*`.

★ Keep the original towns and their observed effects; restate only laws
whose missing completion/phase premises the native traces disproved.
The independent oracle actually places the full prospective batch on a
separate queue and reads existing-unit clocks, rather than calling the
new prospective reader it guards. Every final cut is compared with the
greatest feasible count, since changing crew weights can disconnect the
feasible set. Every dated carry and the actual paid/save map remain
asserted. The unchanged two-unit crew-protection branch is not claimed
caused by the later one-unit contribution fixture. Mutations of the new
prefix/window/map lines follow this fresh full-owner baseline.

Main `53211b7ee`, 0.9.252 UX12, is merged as `8ada7aac0` before final
checks. Production merges automatically; four generated conflicts
(`harnesses`, Alerts/BuildingManager maps and map index) retain ours until
regeneration. The delegated incoming-source account isolates the only
non-UI production delta to SectorStatements' label “Lent to the families”;
its `Bank.Sheet.FAMILIES` key, amounts and arithmetic are unchanged.
There is no direct caller from Game, AutoBuilder, BuildAdvice, LongPlaytest,
DataSave or Ensemble. All deciding, quote and passive-observer source
remains unchanged; VERSION provenance and presentation change. No new
economic or byte-identical trace claim is inferred from the merge itself.

The remaining prospective-reader mutations compile and exit 4 on true
fixture premises. LAST-prefix gives 11 normative reds (the eight catalogue
last openings and three HAND old/new/last observations); scaling HAND's
entire queue wait gives four prefix/ahead reds. Disabling capped rates in
the new API alone gives one red: 7.300689593 against placed 3.627261704,
with every other WaterFirst assertion green. FIRST-prefix's prior 12-red
proof remains retained. The pure BuildingManager wrapper has no money or
save fixture; those are covered by the unchanged full owner baseline.
Artifacts are `reader-prefix-last-final-*`, `reader-hand-scale-final-*`
and `reader-ordinary-rates-final-*` with their isolated `.patch` files in
the helper's target folder. The HAND call's box attempt is preempted by
UX12 and canonical fallback runs below 44% committed; the ordinary-rate
call uses box run `check-check.Dq3xSq`. Production is restored exactly
between these cases. Wire-window and carry-map mutations follow.

The completed changed-law matrix keeps every immutable physical and
independent fixture premise true. Each mutant changes only production
code; the approved owner sources stay frozen. Counts below exclude suite
exit/footer lines.

| isolated model defect | actual assertion reds |
|---|---:|
| FIRST prefix replaced by whole LAST | 12 |
| LAST prefix replaced by FIRST | 11 |
| HAND's whole wait scaled, including the queue ahead | 4 |
| ordinary capped rates disabled only in the new prefix API | 1 |
| Wires' window starts at the whole batch's LAST | 18 |
| accelerated OLD units omitted from window start | 1 |
| whole new batch credited at FIRST | 4 |
| only the first relied carry retained | 6 |

The whole-LAST mutation restores native idle capacity to 8,163.809
kW-months, equal to law off, and first orders seven plants in both runs.
It also breaks final feasible cuts, the cash hold and dated maps. Its 103
native audits still close (worst 4.03e-8). Omitting OLD fails the targeted
native-first window assertion while the same 198 < 303 < 318 < 364 ordering
and all other assertions remain green. Crediting the whole batch at FIRST
breaks three original queue maps and the independent EVERY-date map.
Keeping only the first relied entry breaks six model-effect assertions;
its 103 audits close (worst 4.96e-8), with cash/principal/pending,
no-phantom and cancelled-capacity laws green.

An optional projected-exemption mutation causes **zero** failures in the
full PowerWires owner: it is explicitly uncaused, not counted as proof,
and no fixture is changed to make it fail. No every-line coverage claim
is made. Assertions about actual paid-map multiplicity are model effects,
despite an inherited `fixture` label; the save assertion's additional
`paid.size() > 1` clause can also fail from that effect. Neither establishes
a serialization defect: the actual map's round trip remains green.

The helper's `target/sw3-verify/final-mutant-matrix.{md,json}` lists all
nine attempted cases and exact labels. Isolated `reader-*.patch` and
`wires-*.patch`, per-case logs/hashes/source diffs, restored-source hashes
and `final-process-evidence.json` are retained beside it. All temporary
source wrappers and intended-source backups are removed; its registry is
restored to its original HEAD. Root verifies AutoBuilder, BuildingManager,
BuildAdvice and both owner files byte-identical to the approved manifest.
All helper jobs end, and no successor is queued. The parent then starts
the 15 remaining named checks serially at 43.5737% committed, on merged
0.9.252; the two full green owners above are not repeated gratuitously.

The final parent named call on `19af8653c` completes normally with **15
passed, zero failed**, in 1,193 seconds after a 92-second compile. SFP1
holds the gate box, so the canonical script chooses the laptop at 38%
committed and runs one harness at a time. The complete list is
AutoBuildCheck, AskProceedsCheck, HeldQuotesCheck,
ConstructionControlCheck, WaterStaffCheck, EssentialWorksCheck,
BuildAdviceCheck, WorksFinanceCheck, BuildersFirstCheck,
DeathCareFirstCheck, ReadPathCheck, SaveFileCheck, ReloadCheck,
NewUnitCheck and EnsembleCheck. Combined with the full PowerWiresCheck
and WaterFirstCheck owners above, all 17 named checks pass. The call's
actual source is frozen; subsequent parent commit `bb4c99897` changes only
these notes. Output, source patch, head and per-harness logs are retained
as `target/sw3/final-combined-remaining-8ada7aac0*`.

The required final `--fast` on `bb4c99897` also exits 0, with compile 11
seconds, maps regenerated and Stale zero firm findings (223 soft).
Immediately preceding memory is 40.6604%. Both parent jobs end normally;
no helper or check remains active. Its log and frozen source/head records
are `target/sw3/final-fast-8ada7aac0*`. The 17 generated documents are
committed verbatim from the merged 0.9.252 source. No publisher-owned
record or VERSION differs from main, and SW3 introduces no saved field
or format; the full read/save/reload checks and actual paid-map round
trips above remain green.

The current-main queue-only preview applies the publisher's exact queue
transform in scratch: SW5/SW6/SW7 land at lines 134–136, before `### UI`
at 138. It is retained as `target/sw3/queued-preview-final252.md` and
does not write QUEUE.md or run ship.sh. The ship-file known-red validator
exits 0, with no SW3 known-red exemptions. Main is still `53211b7ee`.
The final pick is **ALL 293 harnesses**, BuildingManager 140 readers;
its review line is `not needed - no money, saves or threading in the diff`.
The explicitly ordered stranger review still applies. The marker stays
provisional for the second “mends at” handoff. The 80-town ensemble and
ALL dry run are still owed in the requested order; neither is implied by
these named or bounded passive runs.

At 20:19 the orchestrator tightens admission: no new laptop JVM until
committed memory reads strictly under 80%; an active run may finish.
Future local check starts use that guard, and named harnesses use the box
when available. The active PowerWires call finishes before any new call.
The wrapper for future calls is replaced atomically, preserving the open
old script's contents rather than editing its live inode. All model
source remains committed and no other session's process is stopped.
UX11 ships interface-only as main `73ec4f53b`, 0.9.248; it has no trace
change. Merge `4596ab33a` brings it in after this sequence ends. Production
merges automatically; only the generated harness table and map index
conflict, temporarily retaining ours until regeneration below the memory
limit. The merged simulation model is still `c6846d8ef`.

★ Keep the actual advance and the player's order unchanged. The three
broader defects are explicit Queued rows in the ship file, each with a
brief and measured figures: SW5 combines the crew and site clock (two Coal
quote 90 months but open in 105 at 4/3 of one plant's cap: 45 crew-held,
then 60 cap-held); SW6 removes the inherited remaining-site cap artefact
(two Wind 53 months, five 81, individual lead 36); SW7 gives foreign crews
the same build-time law (two Coal home 90 versus abroad 60, a sold 30-month
difference). These are model defects left for their queued fixes, not
real-world lead times endorsed by this batch.

Seed 9's m145–146 are explicitly HELD by the DEBT limit: debt/GDP is 273%
and 248% against 240%. Its shortage ends in m151 with the mill retirement,
before the water works opens in m159. The warrant fix does not remove
those financing limits. A flat or housing-full town below the unchanged
30% threshold still shows the physical Water alert and orders nothing;
that outcome is left deliberately under Jerus's share. The alert reads
physical service, while the advice and automatic player share the warrant.

The scope includes every essential first-work measure below its share,
including established towns, and every multi-unit power quotation in any
town. The default trace has not yet been measured. The final ensemble
must read months 1–24 explicitly: two observations suffice, and a single
month's jump is extended linearly to the existing housing bound. That
early window is part of the later evidence, not inferred from the two
ZERO_HOT examples.

## Earlier named checks and mutation proof (before the review mends)

The serial final checks pass whole: `ConstructionControlCheck`,
`WaterFirstCheck`, `EssentialWorksCheck`, `WaterStaffCheck`,
`WorksFinanceCheck`, `BuildAdviceCheck`, `ReadPathCheck`, `SaveFileCheck`,
`ReloadCheck`, `NewUnitCheck`, `DeathCareFirstCheck` and `BuildersFirstCheck`.
Each full output and suite verdict is archived under
`target/sw3/final-<Harness>/`; batch output is the adjacent `.log`.
`AutoBuildCheck` exits 3, known-red-only: the saved-city replay's sole
failure is `fixture: ...and it placed orders in those months (0)`.
The existing FS12 entry records debt/GDP above the borrowing limit, no
new-order/debt-room premise, and identical replay orders with zero drift.
Its false-hold and borrowing checks remain zero. The helper traced that
existing class without changing its fixture or any conservation law.

`LongPlaytest` exits 3, known-red-only, after 2,028.5 seconds. It reached
2,404 completed months and 2,404 collateral/funding audits; electricity and
water revenue matched sector bills every month. Its only finding is DM5's
recorded `a building on the map moved` class, three occurrences in
m2390–2397: the worst draws 688 → 684 boxes with the count unchanged at
688. All money fixtures pass, maximum post-strike drift is $0.00, and the
save/reload upkeep audit passes. The households' identity passes all 240
sampled months; the fund identity's worst relative error is 7.3e-12. A quiet
late stretch prompted a read-only helper diagnosis; the run completed
before any diagnostic JVM was needed. No process was killed or restarted.

Main `47a920150` (0.9.246, UX9 with UX10) was fetched and merged in
`ebcea240f`. A helper compared the incoming non-UI production changes:
they are read-only display helpers with no simulation callers. The shared
BuildingManager addition is `getFoundingOfficers`, away from SW3's quote
methods; there is no production conflict. The generated indexes conflicted
and are regenerated from the combined source. The named evidence above
is from the same production model, with the pre-merge UI; the merged tree
gets its own final fast check and the later full dry run. No allocation,
booking or saved-state path changed in the merge.

The merged tree's final `./batch-check.sh --fast` exits 0: compile 90 s,
maps regenerated, Stale zero firm findings (219 soft). Its kept batch log
is `target/sw3/final-fast.log`. The indexes are generated verbatim; their
Markdown blockquote blanks and hard-break spaces are generator output.
The ensemble and full ALL dry run are deliberately still owed at this
provisional handoff. The stranger's SHIP releases the ensemble; the
orchestrator places the later dry run.
Final `sh tools/pick.sh origin/main HEAD`: ALL 290 harnesses,
BuildingManager 138 readers. Its review line is `not needed - no money,
saves or threading in the diff`; the explicitly requested stranger review
still precedes the ensemble.

Independent mutations restore the production source between runs. The
owner wrapper calls the new sections of their existing harnesses; it does
not duplicate their laws in a separate check. Final green owner run:
construction, water, essential and staff all zero failures. The mutation
artifacts include the exact diff, compile output and assertion output in
`.claude/worktrees/SW3-verify/target/sw3-verify/final-<mutation>-*`.

| Model line restored to the defect | Failing owner assertions |
|---|---|
| First-work demand read today (`now`) | Essential 1, WaterStaff 4 |
| Advice's extra horizon used for the warrant (`horizon`) | Essential 2 |
| Player slack used for the warrant (`slack`) | Essential 1 |
| Rule's after-order floor removed (`unitfloor`) | Construction 8, WaterFirst 18 |
| Restarted shell's floor removed (`shellfloor`) | Construction 24 |
| Capped other sites ignored (`cappedrates`) | WaterFirst 2 |
| Flat whole-site cap substituted (`flatcap`) | Construction 10, WaterFirst 1 |
| Ordinary WorksValue interval interpolation restored (`schedule`) | WaterFirst 1 |
| Prospective WorksValue interval interpolation restored (`after-schedule`) | WaterFirst 1 |
| Within-tick positive remainder rounded away (`precision`) | Construction 2 |

The flat-cap mutation fails all eight last-opening observations and the
Wind/Biomass first-opening observations. It also falsifies the asserted
three-unit nonlinear schedule premise; the actual-site observations are
independent of that premise. The precision mutation fails the Wind and
Biomass first openings only. The other mutations above leave their fixture
premises true and fail the guarded model laws. All ten mutated builds
compile and exit 4; each restores the final model before the next.

## REV-SW3B 11: existing preparation in a prospective prefix

The second stranger clears findings 1–10 but correctly finds that the new
`cityOrderUnitMonths` reader discards preparation still owed: it clamps
negative existing progress before computing the crew target. The actual
advance and the existing-unit quote retain that debt. This is SW3's reader
defect. ★ Keep signed progress in the crew target and clamp it only at the
site-floor call. The production change is two lines; no allocation,
advance, order, payment or saved field changes.

The owning fixtures are frozen and run against exact production
`df5b6a962` before the mend. ConstructionControlCheck section 11's one
pending Wind owes its own 2,802 points in preparation, then appends one
full Wind at output 70. No other work or cap binds. FIRST quotes
40.028571428571 against independently placed 80.057142857143 and native
month 81; LAST quotes 80.057142857143 against placed 120.085714285714 and
native 121. Four law assertions fail, with all premises and the independent
native observations true.

The caller owner uses the established real Small Steam card pattern. Its
actual full quote has 41 new units, own points 11,029, no new preparation,
existing signed progress -269, and actual Game output 8 below the derived
single-unit cap 17.9333. The independently placed queue quotes FIRST
67.25 and LAST 1,445.875, observed natively in months 68 and 1,446. Before
the mend, all 42 prefix comparisons and 83 opening-boundary capacity
comparisons disagree. These are two owning assertions about mismatch
counts, not 125 separate failing assertions. The quote reads leave real
cash, principal, progress and pending count unchanged. An initial Wind
town yielded no valid same-template planner card; that unproved setup is
retained and is not used as a finding or replaced by a synthetic card.

With the two-line mend, the same Wind quotes and native openings agree,
and both caller mismatch counts become zero. One isolated model-line
mutation restores the old progress clamp and reproduces the same six
law failures, leaving physical premises and native observations true.
The intended source is restored byte-exactly with owner hashes unchanged.
Full canonical ConstructionControlCheck, PowerWiresCheck and WaterFirstCheck
then pass, batch exit 0; PowerWires' 393 money audits pass, maps regenerate
and Stale has zero firm findings. All original fixture inputs, numerical
tolerances, conservation and save assertions remain unchanged.

Exact source patches, hashes, RED `prep-red4`, narrow GREEN `prep-green`,
isolated mutation `prep-reclamp`, full `prep-full`, and result records are
under `.claude/worktrees/SW3-prep/target/sw3/`. Root reviews and applies
`prepared-site.patch`, verifying all three files byte-identical to the
helper's intended source. Temporary wrapper/map and registry changes are
removed/restored; all helper processes end before parent validation.

Operational mistake: two initial Where JVMs were attempted during Maven
compilation. Both fail class lookup and provide no proof. Admission,
timestamps, PIDs and errors are retained in `lookup-slip.txt`; compilation
counts as an active JVM, and no further lookup overlaps it. The validation
calls themselves remain serial under the stricter 80% admission rule.

★ After these full direct owners, recheck the coupled automatic pass,
proceeds, held quotations, finance and advice. The earlier 17-check result
is evidence for `df5b6a962`, not relabelled as a result of this mend. No
new saved state or money path is introduced; the direct full PowerWires
save/conservation laws remain intact. The 80 and gate stay on hold for the
same stranger's delta verdict.

On mend commit `348b6edd5`, the five coupled named checks also pass,
batch exit 0: AutoBuildCheck, AskProceedsCheck, HeldQuotesCheck,
WorksFinanceCheck and BuildAdviceCheck; five passed, zero failed, in
331 seconds after a 78-second compile. AP12 holds the box, so canonical
fallback runs on the laptop at 51% committed, serially. The immediately
preceding parent reading is 45.7678%. The final pre-merge fast check exits
0 (compile eight seconds, maps regenerated, Stale zero firm/223 soft),
admitted at 58.1605%. Both parent jobs end normally. Logs and frozen
source/head records are `target/sw3/review11-coupled*` and
`target/sw3/review11-fast*`. These eight fresh named passes are distinct
from the earlier 17-check baseline.

Main has advanced to SFP1 0.9.253 (`1ab71eed3`) while this validation runs.
★ Merge it before the handoff, after retaining the requested exact-df5
RED control; delegate its incoming source account, then validate the
combined tree appropriately. The prepared-site mend itself stays the
same two lines.

Merge `79947de16` brings in SFP1 0.9.253, main `1ab71eed3`. All production
merges automatically; five generated-document conflicts retain ours until
regeneration. The delegated source account finds SectorFlow.of adds an
observed output from existing Statement.powerSold to a local list. Its
only production caller is SectorScreen; the other production changes are
presentation and VERSION. There is no simulation, deciding, quote,
payment, saved-schema or observer change, and no intersection with the
P1 prefix/Wires/planner path. Root verifies the model and both new owners
remain byte-identical to the fully tested mend. Thus the eight P1/core
results above still apply to unchanged mechanics; they are not claimed
to cover SFP1's new harness assertions.

Those incoming assertions receive a separate merged-source named call:
SaveFileCheck and SectorFlowCheck both pass, zero failures, in 260 seconds
after a 76-second compile, actual source `79947de16`. The script chooses
the laptop (57% committed) because AP12 holds the box; the parent admission
is 57.9094%. Output and both logs are `target/sw3/review11-merged-checks*`.
The full new save/continue and paid/unpaid-flow assertions remain intact.

The final merged `--fast` also exits 0: compile eight seconds, maps
regenerated and Stale zero firm findings (223 soft), admitted at 51.9880%.
Its kept output/source/head records are `target/sw3/review11-final-fast*`.
Five generated documents are committed verbatim. All helper and parent
jobs end normally. No publisher-owned record or VERSION differs from
main. Final pick: ALL 293 harnesses, BuildingManager 141 readers; review
line `not needed - no money, saves or threading in the diff`. The explicit
same-stranger delta review remains required. Ten named checks have fresh
results in this mend's sequence: three direct owners, five coupled checks
and two merged-source integration checks, with their provenance above.
The marker remains provisional; no 80 or dry run has started.

The final SFP1-based queue-only scratch preview places SW5–SW7 at lines
132–134, before `### UI` at 136, without writing QUEUE.md or invoking the
publisher. Its artifact is `target/sw3/queued-preview-review11-final253.md`.
The final ship-file validator exits 0 with no own known-red exemption;
the ship wording now explicitly retains preparation already owed in the
power window's commissioning dates.

## AP12 integration before the box slot

Main `75302b9c3` (AP12 source `026584c4f`, 0.9.254) is merged as
`1bed152c6`. Production merges automatically; ten generated conflicts
retain ours and are regenerated from the combined tree. The fast check
passes: compile 106 seconds, Stale zero firm findings (223 soft), fresh
admission 57.4136%. No 80 or dry run starts; the explicit box go remains
pending.

The delegated incoming-source account identifies advice-reading caches
for cloned job fill, base point price, historical life share, standing
plants/pavings, share-keyed firm supply, template/NewUnit running parts
and works-on-site loads. Road Flow snapshots are reused only for an
unchanged road, with mix-dependent wear still recomputed. These inputs
feed the opening warrant, power frontier, valuation and funding, so the
older green result is not treated as merged-runtime proof.

The merge preserves SW3's saved BusinessInvestment growth and housing
bound for the warrant, separately from AP12's historical valuation
lifeTrend. Root verifies signed preparation in the crew target, zero-only
floor clamp, both buildMonths nonlinear flags and the binary prefix
schedule remain. AutoBuilder has no incoming change. Reading closes
before ordering/funding; the outer works scope refreshes its site stamp
after orders. No saved schema, format or thread is added by AP12.

★ Run HeldQuotes first, the prior 17 SW3 harnesses and RoadCheck, serially
through normal GB7 routing. Admission is 48.9433%. The gate box runs the
call as `check-SW3.E1MsVH`, returns after 527 seconds, and the actual batch
exit is **3, known red only**. It runs 19 harnesses: 18 pass and RoadCheck
alone fails two known assertions. InterestAbroadCheck is the extra passing
one because AllChecks' lowercase substring matching also matches
RoadCheck inside its name. NewUnitCheck starts under Monocle and cannot
skip its display. Kept output, exact head/source patch and named logs are
`target/sw3/ap12-integration*`; the implicit InterestAbroad log is archived
with them too. All original SW3 core harnesses pass on this merged model.

The Road failure is traced rather than accepted merely from its label.
Its 36-month five-gravel town has 378 vehicles/day, advice `-`, first move
`-`, paved 0 and placed 0. The direct first-road comparison passes because
the player and advice agree on no action; the two failing assertions both
require a non-null positive card. There is no action or downstream crew,
money, priority or wire cut in that path. The log exposes no candidate
quote/valuation for the null card, so none is invented. Positive controls
still pave four in the different 462-vehicles/day four-gravel town, place
one matching its card in the paved town, and order none in the 5.8% town.

The independent shipped AP12 gate is kept at
`C:/Users/Jerus/AppData/Local/Temp/cbs-kept-AP12/cbs-gate-AP12-LeCO4OWx`:
exit 0, head.before `1ab71eed3`, head.after `026584c4f`. There is no
production source delta from that AP12 source to current main. Its entire
Road section 9 is text-identical to this run after newline normalization
(1,145 characters), including 378/day, null card/no move and both failures;
the earlier kept `XFa6ZSwh` also reproduces them. This is baseline evidence,
not an inferred label match. The queued owner is existing FS12 after SZ1,
the played-town positive-premise class in `docs/studies/flaky-suite.md#611-fs12`.
Its older 399/457 figures are not substituted for today's 378. No new SW3
model defect is identified, no fixture/tolerance changes, no rerun is
warranted, and no own known-red exemption is added. The kept gate folders
are read only throughout.

The two source-account/diagnostic helper turns use no JVM and make no
edits. All helper and integration jobs end. Because AP12 changes scoped
read reuse, repeat the bounded passive OFF/ON byte proof on this merged
model before the ensemble, with the temporary wrapper removed afterward.

The repeated AP12 passive proof passes both full temporary named calls,
OFF then ON, on production model `6cb91a184`. Compile is 80 and eight
seconds, with immediately preceding memory 42.2431% and 41.1249%. Each
retains 23 scored/audited rows for literal m2–24 and 23 before/23 after
calls to the previous observer; its identity is restored. ON adds the
single unplayed m1 row with explicitly unavailable audit and exactly 46
water phase rows (before m1–23, after m2–24). Scored CSV and retirement
streams are **byte-identical**, `Files.mismatch == -1`, with SHA-256
`a5ede84eea4aa5773f469227d4ec6815b07e8423670227c5721abb89899138c6` and
`f0730856909944bf3a0dec4e8622ab59ab5edc83884199b1ed7bdcdc266b04cc`.
No normalization is used for these data comparisons. The raw ON streams,
sidecars and full proof logs are archived as `target/sw3/ap12-passive-on/`;
OFF CSV/events are `target/sw3/ap12-passive-off.csv*`, with logs/source/head
records in `ap12-passive-{off,on}*`. The series is
`target/checks/initial-telemetry/final-ap12-6cb91a184-20261202/`.

Both jobs end normally. The registry backup is restored hash-exactly;
temporary source/map are deleted, generated-doc changes are archived and
restored, and no temporary source or registered harness remains. The
post-cleanup fast check passes, compile 78 seconds, Stale zero firm/223
soft, admitted at 39.5584%; output/source/head records are
`target/sw3/ap12-final-fast*`. The tree is clean. This bounded observability
proof does not substitute for the requested 80.

Main's subsequent records/study commits through `b4002327a` are merged in
`d8e7c98d7`. The source/resource/tool/build diff from `75302b9c3` is empty:
only queue records and UX19 study assets change, so the runtime/proof
evidence above remains applicable. No main model change is silently
treated as a documentation-only merge.

The records-merge fast check also exits 0, compile 13 seconds, maps
regenerated, zero firm/223 soft Stale findings, admitted at 47.3763%.
Its artifact is `target/sw3/ap12-prepared-records-fast*`. The ship-file
validator exits 0 without a new exemption. Current-records scratch
publication places SW5–SW7 at 133–135 before `### UI` at 137
(`target/sw3/queued-preview-ap12-prepared.md`); no publisher-owned file
is written. Pick remains ALL 293, BuildingManager 141 readers, review
line `not needed - no money, saves or threading in the diff`.
All helper and parent jobs have ended, all temporary proof source and
registry changes are removed, and only Main inheritance and validation
records follow the accepted `62bcd6ecc` own-code review. The prepared
branch is pushed with its provisional marker. The 80 still waits for
the orchestrator's explicit box go; no ensemble or dry run has started.

## HT1-H harness-only integration

Main `29b348201` is merged as `fd6fbc221`, untagged at 0.9.254. The
production/resource/tool/build diff from `b4002327a` is empty; nine harness
files and the main known-red ownership/records change. Five generated
conflicts retain ours and are regenerated. The fast check passes, compile
92 seconds, Stale zero firm/223 soft, admitted at 54.8684%; artifacts are
`target/sw3/ht1h-merge-fast*`.

The delegated exact-boundary caller scan finds changed scenario/helpers
local to those nine checks. NewUnitCheck borrows KeptCheck.fx/startJavaFx
and KeptBench borrows alike, but those bodies are byte-identical. An
apparent PlanCheck borrower is actually unchanged PowerPlanCheck.dueIn.
No changed helper is borrowed by the prior SW3 core, Road, Ensemble,
save/new-unit/read scenarios. Thus the existing model and passive proof
remain applicable; the new main-only assertions are not misreported as
rerun by those prior harnesses. RoadCheck's three known rows, including
the two section-9 FS12 lines, remain byte-identical. HT1-H2 now owns the
remaining Holders/OrderDoor lines and RTS1 the Monetary rent line; no own
Road exemption is added.

The revised TownGrid paced-site assertion overlaps the shared display
floor, so one additional named call is attempted at 43.2085% committed.
Its compile passes in nine seconds, but its test JVM never starts:
canonical routing reports WM2 reserving the box and a gate/dry run on the
laptop, and waits for either. ★ Defer this additional coverage to the
required ALL dry run, without forcing local admission or rerunning the
unchanged core. This is an interrupted resource wait, neither red nor
green and not a completed TownGrid test.

The waiting controller's captured native PIDs are 25500 and 25948, with
command/creation-time identity checked. Native timeout 25948 maps to
MSYS PID/group 84359; TERM is sent to that timeout only, allowing its own
group cleanup. The controller ends and afterward neither its captured
PIDs nor its MSYS group remains. No process is selected for termination
by image/name, and no other builder's process is ended. The compile/wait
log and cancellation census are `target/sw3/ht1h-towngrid*`. No check,
fixture, numerical tolerance or model source is changed. All own jobs
and the static helper have ended; the explicit 80 box go is still pending.

## WM2 integration at 0.9.255

Main `b7c721154` is merged as `d5185e7d3`. Production merges
without a conflict; five generated indexes are retained for regeneration.
The incoming production change is confined to Game.nextMonth and Main's
version. After foreign repricing/solvency, the price index and handed-on
expectations, WM2 settles the window a third time and strikes both money
audits again. The foreign-owner wipe declaration now survives both
strikes and is reset afterward. Interest is not billed again and foreign
refinancing is not repeated. These are Main's changes, retained intact.

The delegated exact-ref comparison confirms AutoBuilder's pass, native
construction/fitting, finalUpdateEconomy and settled water all precede
this late settlement. The quote clocks, signed preparation target,
site floors, first-works warrant, WorksValue and Wires are untouched.
The final reserves/window/deferred money and expectation/index state can
change next month's funding, so an old funding-path verdict is not
represented as a fresh execution on this merge. No saved field, save
format, load path, new thread or observer lifecycle changes. BankRules'
helpers borrowed by SaveFile/CentralBank are byte-identical; new watch
and reprice fixtures belong to BankRules itself.

The fast check exits 0, compile 115 seconds, maps regenerated, Stale zero
firm/223 soft. The immediately preceding counter is 51.4356%; artifacts
`target/sw3/wm2-merge-fast*` preserve the source/head and raw compile.
The named call exits 0 with all five requested harnesses passing:
BankRulesCheck, AutoBuildCheck, AskProceedsCheck, WorksFinanceCheck and
WaterFirstCheck. Compile is nine seconds and Stale remains zero firm/223
soft. It is routed canonically to the laptop at 53% committed while
HCT1 reserves the box, one harness at a time; the parent pre-counter is
57.3332%, and every JVM retains the strict below-80 admission hook.
Logs, compile, suite, source/head and owned PIDs are in
`target/sw3/wm2-integration*`.

★ Take the five checks at the actual late-settlement/next-funding
boundary rather than rerunning the unchanged 17: direct construction
clock proofs remain relevant, while these checks execute the changed
money-audit and funding sequence. Also repeat the bounded passive
OFF/ON pair on this merged model: the unchanged source/lifecycle proof
survives, but previous byte identity names the earlier source only.
The fresh bounded pair below completes that check; it is not
an ensemble and does not substitute for the requested 80.

The newest published ensemble baseline is now
`docs/ensemble/0.9.255.md` (WM2), with earth-2/world-1 on the box. The
forthcoming 80 compares against it, retaining literal months 1-24 and
the same run's ZERO_HOT seeds 9 and 15 observations. No 80 or dry run
has started; the explicit box go remains pending. The ship validator
exits 0, pick is ALL 293 (BuildingManager 141 readers), and the current
scratch publication places SW5-SW7 at 133-135 before UI at 137
(`target/sw3/queued-preview-wm2-prepared.md`). Own exemptions remain
empty and the provisional marker remains.
### Fresh WM2 observation proof

Both bounded named calls exit 0 on the same Windows platform and merged
model `9d11f2d6f` (production inherited from Main `b7c721154`). The
unchanged fixture plays ZERO_HOT seed 9 to month 24 with both optional
flags off, then both on. The source/head, command, admission and PID
records are `target/sw3/wm2-passive-{off,on}*`; the preserved fixture
source is `target/sw3/Sw3InitialTelemetryCheck-final-source.java`.
Compilation takes 102/11 seconds, with fresh parent counters
55.4254%/61.7905%, retaining native admission and the stricter below-80
hook for each JVM. No two own calls run together.

Both executions retain 23 scored and audited rows at literal months
2-24, all clean, and 23 before/23 after callbacks with the sentinel's
identity restored. ON adds the one unplayed month-1 row with its audit
explicitly unavailable, and 46 water observations (before 1-23, after
2-24) with the real schema and boolean warrant. The scored CSV and
retirement-event streams are each byte-identical, Files.mismatch -1,
without normalization. Their SHA256 values are respectively
`a5ede84eea4aa5773f469227d4ec6815b07e8423670227c5721abb89899138c6`
and `f0730856909944bf3a0dec4e8622ab59ab5edc83884199b1ed7bdcdc266b04cc`.
The raw OFF files are `target/sw3/wm2-passive-off.csv` and its
`.retirements.tsv`; the four raw ON files and the named harness log are
in `target/sw3/wm2-passive-on/`. The native output series is
`target/checks/initial-telemetry/final-wm2-9d11f2d6f-20261202/`.
This is fresh bounded identity evidence, not a claim that WM2 or SW3
leaves the default trace unchanged, nor a substitute for the 80.

AllChecks is restored hash-for-hash from its pre-proof backup. The
owned temporary source/map are removed; the temporary generated-doc
diff is archived as `target/sw3/wm2-passive-generated-docs.patch` and
restored to the already committed WM2 indexes. No assertion, fixture
input, tolerance, conservation law or save check changes. The final
cleanup fast check exits 0: compile 115 seconds, Stale zero firm/223
soft, tree zero changed; fresh counter 60.9226%. Its raw compile and
source/head records are `target/sw3/wm2-final-fast*`. All parent and
helper jobs have ended. Own code remains the reviewed SHIP source,
with Main inheritance and validation records following it. The
provisional marker remains, and the explicit 80 box go is still pending.
Main advances during final validation to `77376cddf`, changing only
`docs/queue/UX21.md`. This records-only update is merged as well; the
source, fixture, resource, tool and build diff from the validated model
is empty. ★ Retain the completed checks and byte proof without another
JVM for an unrelated inherited brief. No new runtime verdict is claimed.
## CRL2 integration: credits and format 68

Main `2323f9252` (0.9.256) is merged as `54834b770`. Production
merges automatically; five generated conflicts are retained and
regenerated. The BuildingManager production hunk adds only the hydro
attribution comment, preserving every signed preparation, prefix and
floor change reviewed at `62bcd6ecc`.

The delegated comparison finds an actual removal beyond attribution:
ForeignAccounts.COFER_SHARES and Mix.WORLD_MIX are removed, with no
replacement production reserve vector. ALL_USD (the default),
MATCH_TRADE and CHOSEN retain their expressions, currency order, gold
index, valuation and cash operations. The explicit synthetic CHOSEN
vector in the changed reserve fixtures is test data, not a production
replacement. The remaining Bank, BuildingManager, World, Resource,
WorldMoneys, VaultView and TradeScreen hunks are credits/comments.
Earth-2/world-1 and their paths are unchanged.

Main sets SAVE_FORMAT and OLDEST_LOADABLE_FORMAT to 68: format 67 and
earlier are refused. This is required before reading the saved mix
ordinal at slot 121, because removal of old WORLD_MIX ordinal 2 shifts
old CHOSEN ordinal 3. The genuine, hashed 0.9.249/format-67 save/history
pair now owns that refusal in SaveFileCheck and its ReadPath borrower.
SW3 introduces no saved field and makes no additional format bump or
conversion. Its earlier old-save continuation evidence describes the
pre-CRL2 floor; it is not a promise to admit those older saves now.
Current-format continuation and the inherited refusal are both kept.

★ Run the six checks at these boundaries: CreditsCheck,
VaultMoneysCheck, InterestAbroadCheck, SaveFileCheck, ReadPathCheck and
ConstructionControlCheck. All six pass, full call exit 0; compilation
is ten seconds and Stale zero firm/223 soft. Native routing chooses
the laptop at 66% committed while HCT1 reserves the box, one harness
at a time. The parent counter is 65.2080%, with strict below-80 checks
for each new JVM. `target/sw3/crl2-integration*` preserves the suite,
individual logs, raw compile, source/head and owned PIDs. The preceding
fast check also exits 0: compile 125 seconds, Stale zero firm/223 soft,
parent counter 68.6179%, artifacts `target/sw3/crl2-merge-fast*`.
No fixture, assertion, numerical tolerance, conservation or save law
is weakened and no exemption is added.

★ Retain the completed WM2 passive proof without another OFF/ON pair
or full-17 rerun for CRL2 alone. The exact-ref review finds no change
to Game's month phase, AutoBuilder, LongPlaytest, the ensemble observer,
growth/warrant, clocks, queues, Wires or WorksValue. The default player
and selected water/funding fixtures do not select the removed mix;
ALL_USD reaches the same expressions. This is source-path reasoning,
not a newly measured trace-equality claim. The six current checks
exercise the changed load and explicit-mix fixtures and preserve the
construction clock's signed-preparation assertion.

The newest published ensemble baseline remains `docs/ensemble/0.9.255.md`
(WM2); CRL2 publishes no new ensemble. The future 80 still requires
literal months 1-24 and the same run's ZERO_HOT seeds 9/15 observations.
No ensemble or dry run has started and the explicit box go remains
pending. Ship validation, pick and scratch publication pass; pick is
ALL 293, BuildingManager 141 readers, review line unchanged. SW5-SW7
remain before UI, no own known-red row is added, and the provisional
marker remains. The helper and all parent jobs have ended.
## Shutdown checkpoint: 2026-12-02 16:18 Atlantic

The orchestrator's urgent 16:16 instruction holds all new harnesses,
merges and JVMs while Jerus uses the laptop; it will be offline until
21:30. This checkpoint is committed and pushed on batch/SW3 before
ending the turn. No harness, merge or JVM is started for this checkpoint.

Standing source before this note is `8a19b6f22`, already pushed with a
clean tree: CRL2 Main `2323f9252` merged, format/oldest-loadable 68,
no SW3 saved field or additional format bump. Own code remains the
reviewed SHIP source at `62bcd6ecc`, with subsequent Main inheritance.
The latest fast and six named integration checks pass as recorded
above. The fresh WM2 passive proof remains recorded with the bounded
scope and CRL2 source-path qualification above. The ship file retains
its provisional marker; pick remains ALL 293. No ensemble, 80, dry run
or gate has started. The newest published baseline is still
`docs/ensemble/0.9.255.md`.

All SW3 parent runs and helper SW3-prep turn 8 have already ended.
There is no active own job to stop, so no termination is issued against
an old PID that another process could now own. The latest completed
calls are crl2-merge-fast and crl2-integration; their logs, source/head,
raw compile, suite and PID records remain under `target/sw3/`.
No temporary source, registry change or uncommitted model work remains.

Next step on MemWatch's resume after 21:30: read the bus and this
checkpoint, then follow the orchestrator's current instruction. Box
runs still require its explicit go after 21:30; the time alone is not
a go. Before the authorized 80, merge any subsequently shipped Main
when allowed, assess actual changed boundaries and validate as needed,
then push the final source. Run the 80 on the box only, comparing to
the newest published baseline, capturing literal months 1-24 and the
same run's ZERO_HOT seeds 9/15. Commit its baseline and notes, then ask
for the separate ALL dry-run go. Keep the marker until those stages
are complete; after the dry run only notes/ship may change, gate-run
on the first line, marker removal last in its own commit. Do not call
this batch ready at this shutdown checkpoint.
### Resume: 2026-12-02 20:05 Atlantic

The orchestrator reports the laptop back earlier than planned. The
shutdown checkpoint `4e4dd2234` is intact, pushed and clean, and a
fresh fetch confirms Main remains `2323f9252`; no merge, harness or
JVM is needed for this resume. All own runs and the helper remain ended.
The earlier 21:30 shutdown timing is superseded by this instruction.
The 80 still waits for the orchestrator's explicit go, after MWT2's
pick, KPZ1's dry run and LQ2's 80. The specified comparison baseline is
`docs/ensemble/0.9.255.md`. Keep the provisional marker and resume the
remaining 80/ALL-dry-run steps above only on their respective go.
## MWT2 integration: map workers and shared cold-cache locking

Main `fda9674de` (0.9.257, format/floor 68) is merged as
`b93e4e0ea`. Production merges automatically; four generated conflicts
are retained for regeneration. CLAUDE's only change is the interface
file count. No SW3 saved field, format bump or clock/warrant/prefix
change follows the reviewed SHIP source at `62bcd6ecc`.

The delegated exact-ref review traces MapView's copied city/parcels
and listing/link identities through LandReads and the existing city-map
worker. LandReads lazily opens a private Earth World; complete immutable
answers publish through the current MapRead ticket on FX. Ownership
and live listings compose on FX, and purchase actions retain their
original model path. Reset/forget clear requests without interrupting
I/O; retained/replay island answers are distinguished and pinned.
No build, purchase, payment or Game method is invoked by that worker.

There is a real shared headless boundary: native EarthTerrain/CityLand
field reads can reach Geology.of. Cold construction moves outside its
monitor, followed by a locked recheck publishing one cached winner.
Redundant cold construction may race; the formula, tables and counting
arithmetic are unchanged. The CityLand field-reader overload delegates
the same arithmetic and LandMap retains its original pick signature.
No Game month phase, native order/funding path, AutoBuilder, BuildAdvice,
WorksValue, SW3 clocks, Wires, water or passive collector changes. No
numeric/data-bin/build/save/load schema change or borrowed SW3 fixture
change is found. This is a source-boundary argument, not a newly
measured default trace-equality claim or a full MWT2 concurrency review.

The fast check exits 0, compile 162 seconds, maps regenerated, Stale
zero firm/224 soft. The initial pre-helper counter was 84.4747% for the
static-only request; no JVM starts there. Before the fast call it falls
to 75.7177%; the individual admission records show Maven 75.5739%, Maps
70.4719% and Stale 72.2083%, all below the strict 80 ceiling. Artifacts
`target/sw3/mwt2-merge-fast*` preserve the raw compile/source/head.

★ Run MapWaitCheck at the actual shared cache/worker boundary rather
than repeat the unchanged core 17 or passive OFF/ON pair. The full named
call exits 0, compile 17 seconds, Stale zero firm/224 soft. Canonical
routing uses the laptop at 69% committed while KPZ1 owns the box's dry
run, one harness at a time; parent pre-counter 70.7557%. Its real FX
assertions run and finish ALL PASS, including the private reader,
separate geology, cold/retained/current-ticket and office purchase laws.
The observed purchase is id 7, price 39.11, cash 64,438.04 to 64,398.93,
blocks 1 to 2; the generated world's real-click office rows also pass.
The purchase's own model work retains 51 screen-thread reads, while the
answered office draw adds none: no broader zero-I/O claim is made.
Logs, suite, raw compile, source/head and owned PIDs are preserved under
`target/sw3/mwt2-integration*`. No assertion, fixture, tolerance,
conservation/save law or exemption changes.

★ Keep substantive regenerated indexes without replacing every page's
generation date across time zones. The box is on December 3 UTC and
the laptop on December 2. The canonical run regenerates 751 files;
strict whole-diff comparison restores 747 whose sole changed line is
that date, retaining meaningful dials, harnesses, the index and
Landmasses' added LandReads caller. No generator/tool is changed and no
source/value change is filtered. The complete pre-filter diff and exact
restored paths are archived at
`target/sw3/mwt2-generated-final-before-date-filter.patch` and
`target/sw3/mwt2-final-date-paths.txt`.

The native/passive evidence remains relevant to unchanged collector
and default value paths; no new passive identity or ensemble verdict
is claimed. The newest published baseline remains the orchestrator's
specified `docs/ensemble/0.9.255.md` (WM2); earth-2/world-1 paths remain.
The 80 still waits for the explicit box go, with all literal months
1-24 and the same run's ZERO_HOT seeds 9/15 required. No ensemble,
dry run or gate has started. All parent calls and helper turn 9 have
ended. Ship validator and scratch queue preview pass, pick remains
ALL 293 (BuildingManager 141 readers), own known-red rows remain empty,
and the provisional marker remains.
## KPZ1 with KBQ1 and FPA1 integration

Main `8b804ae18` (records after KPZ1 `f4f1073cc`, 0.9.258,
format/floor 68) is merged as `b543151f9`. Production merges
automatically; three generated conflicts are retained and regenerated.
No SW3 saved field or clock/warrant/prefix change follows the reviewed
SHIP source at `62bcd6ecc`.

The delegated exact-ref review distinguishes SectorFlow from native
flow: its only production caller is SectorScreen. The new POWER_SOLD
constant substitutes the identical row text and still reads the same
Statement.powerSold values; the added words explain the displayed row.
No revenue, payment or native power arithmetic changes. FinancesPanel
reads its figures once within the draw, before alert bands, and reuses
them for the head. This fixes the real UI read order after page/head
quotes reprice the displayed market; it adds no persistent native book
or funding cache. Its band-read callback is bench-only in play.

WalkRows normalizes a nonnegative zero axis to +0.0 and projects the
auction picture on a 1/256-pixel grid. The cache retains the latest raw
auction result/bidders/money before a picture-equality return, so a
width redraw uses current raw values. This is drawing/tooltip retention,
not changed ledger precision or a frozen auction decision. Exact
KeptCheck.fx, startJavaFx and alike bodies are byte-identical; NewUnit
and indirect KeptBench fixture borrowing remain valid. Added UI probes
do not change those borrowed helpers.

No Game month phase, AutoBuilder, BuildAdvice, WorksValue, BuildingManager,
growth/warrant, queues, Wires, water, initial/water collector, saved
field/schema/load floor, numeric data/bin/resource, runner, build or
tool changes are found. ★ Take fast as sufficient at these boundaries;
no core-17, NewUnit, Read/Save, whole KeptCheck or passive OFF/ON repeat
is warranted for these inherited render changes. This preserves the
scope of the prior native/passive evidence by source-path reasoning;
it is not newly measured merged trace equality. Changed UI owners
remain covered by their shipped checks and the forthcoming ALL run.

The fast call exits 0, reported compile 236 seconds including the
resource-admission wait, maps regenerated, Stale zero firm/224 soft.
Parent counter is 81.9227%, so its launcher waits rather than starting a
JVM. Maven then admits at 79.4831%, its Java startup at 79.4756%, and
Maps at 79.3551%; Stale also waits above 80 before starting below the
ceiling. No JVM is started above 80 and no companion JVM is run.
The static helper request is sent at 78.3094%; its turn 10 ends normally
without a JVM or edit. Raw compile, Stale, source/head and own PID records
are preserved under `target/sw3/kpz1-merge-fast*`, with per-JVM counters
in `target/sw3/admission-memory.txt`.

As in MWT2, strict whole-diff filtering restores 747 generated pages
whose only difference is the UTC/local generation date, retaining the
three meaningful dials, harnesses and index changes. The complete
pre-filter diff and exact restored paths are archived as
`target/sw3/kpz1-generated-before-date-filter.patch` and
`target/sw3/kpz1-final-date-paths.txt`. No generator, source, fixture,
assertion, numerical tolerance, conservation/save law or exemption is
changed. No additional test is needed for this metadata restoration.

The newest published and explicitly requested ensemble baseline remains
`docs/ensemble/0.9.255.md` (WM2), with unchanged earth-2/world-1 paths.
No 80, ensemble, dry run or gate has started. The explicit box go is
still pending; all literal months 1-24 and the same run's ZERO_HOT
seeds 9/15 remain required. All parent jobs and helper turn 10 have
ended. Ship validator, pick and scratch publication pass: ALL 293,
BuildingManager 141 readers, own known-red rows empty, SW5-SW7 before
UI. The provisional marker remains.
## MSB1 integration checkpoint: static review queued

Main `621594042` (0.9.259, format/floor 68) is merged as
`fa16574ab`. Production merges automatically; three generated conflicts
are retained and regenerated. Own code remains the reviewed SHIP source
at `62bcd6ecc` with subsequent Main inheritance. The actual new source
files are CityMap, GameVersion, MapCheck and MapHooksCheck. No additional
SW3 saved field or format bump is introduced.

The fast call exits 0: compile 127 seconds, maps regenerated, Stale zero
firm/224 soft. Its initial guard waits while committed memory is above
80 rather than starting a JVM. Maven's actual Java start admits at
79.0270%, Maps at 77.6518%, and Stale at 76.4250%; no JVM starts above
the ceiling. Artifacts `target/sw3/msb1-merge-fast*` retain raw compile,
Stale, source/head and captured own PIDs, with admission readings in
`target/sw3/admission-memory.txt`. The fast call has ended; no named
harness, standalone probe or model mutation is run for this integration.

As in the prior merges, strict whole-diff comparison restores 747
pages whose sole difference is the generation date, retaining the
three substantive generated indexes. The complete diff and exact
restored paths are `target/sw3/msb1-generated-before-date-filter.patch`
and `target/sw3/msb1-final-date-paths.txt`. Ship validator, pick and
scratch publication pass: ALL 293, BuildingManager 141 readers,
SW5-SW7 before UI, own known-red rows empty. The provisional marker
remains. No generator, fixture, assertion, tolerance, conservation or
save law changes.

The separate static task is queued to SW3-prep at 23:49:23 on December 2,
after a fresh 82.0988% reading. It is explicitly forbidden to start any
JVM; the stricter 80% JVM guard remains unchanged. Its brief is
`target/sw3/msb1-static-brief.txt`. At this checkpoint there is no
turn-11 start/output or report and no active parent run. The pending
review must trace CityMap.siteListWithRuns/siteList callers, actual
native/order/save/observer boundaries and changed MapCheck fixture
borrowers before choosing any additional named check. No boundary or
trace-equality verdict is claimed for this uncompleted review.

Next step when the queued helper reports: read its short result,
confirm it has ended, run only any necessary named owner/check at the
actual shared boundary, retain all conservation/save laws, then record
that outcome and push the completed integration. This checkpoint yields
the parent turn only while that helper has not started and no own job
is running, allowing the queued task to take a freed slot. If a start
arrives before yielding, wait for its report instead.

The orchestrator gives the UI line first use of the box (UX24 and
UX23-C), superseding the earlier queue timing. SW3's 80 still requires
an explicit go. No ensemble, 80, dry run or gate has started. The last
specified published baseline remains `docs/ensemble/0.9.255.md` (WM2).
On the eventual authorized 80, merge then-current Main, validate its
actual boundaries as needed and push source first; capture all literal
months 1-24 and the same run's ZERO_HOT seeds 9/15. Commit baseline/notes
before asking for the separate ALL dry-run go. Keep the marker until
those steps complete. This checkpoint is not a ready or mends verdict.
### MSB1 static result and deferred MapHooks coverage

SW3-prep turn 11 reports and ends on December 3 at 00:10. Its exact-ref
review finds CityMap.walkSites still consumes physical sites/siteRuns
before siteListWithRuns merges the derived DrawnSite output. The full
inclusive SiteBox extent is the dedup key; corner hashes only shortlist
candidates. Distinct boxes remain, the no-repeat walk order is kept,
and the winner preference preserves a worked site and the occupied
plot union. Neighbour-run versions and captured historical overrides
are included in the cache/mask path.

This is not literally screen-only execution: Game can reconcile or
write map sidecars headlessly and LongPlaytest reads map/reload totals.
Glyphs, counts, images or sidecar bytes can change. No dependency is
found from siteList/DrawnSite into native queues, money, capacity,
AutoBuilder, BuildAdvice, WorksValue, ConstructionControl, Wires or
water decision inputs. The optional initial/water collectors also
have no CityMap call. Both MapCheck.coastal overloads are byte-identical;
changed MapCheck sections add new helpers rather than altering the
fixtures borrowed by the selected Power/Water/NewUnit/MapWait/Save/Read
checks. No new native saved field, sidecar-codec format, data/bin,
resource, runner, tool or thread change is found. Retain the prior
native/passive argument by these boundaries, with no newly measured
trace/picture/sidecar-byte equality claim.

The recommended additional MapHooksCheck call compiles successfully
in 13 seconds at a fresh 75.3627% parent counter. Canonical routing
then reports LQ2's reserved box/dry run and a gate/dry run on the
laptop, and waits for either. Its test JVM never starts. ★ Defer
this additional derived-map coverage to the required ALL dry run,
which includes MapHooksCheck, honoring the UI line's box priority.
The unchanged native inputs and borrowed fixtures do not warrant a
full MapCheck/core-17 or repeated passive pair. This scheduling choice
is not a green MapHooks verdict or a weakened assertion.

The waiting call is interrupted through its own captured timeout:
native PID 23104, verified command/creation time 00:12:32.068451,
MSYS PID/group 112010. TERM goes only to that verified timeout and
its own group cleanup. The controller (native 46252/MSYS 111946)
ends; afterward neither captured native PID nor its group remains.
Recorded exit is 143. No other builder's process is selected or ended.
The wait/compile/head/source/PID logs and cancellation census remain
`target/sw3/msb1-integration*` and `target/sw3/msb1-maphooks-*`.
Any generic older suite/Stale/timing files copied by the interruption
wrapper are explicitly renamed `preexisting-not-this-run-*` and
labelled in PROVENANCE.txt; none is used as this attempt's result.

The earlier fast check remains the completed current-source result.
No source, fixture, assertion, tolerance, conservation/save law or
known-red exemption changes in this follow-up. All parent jobs and
the helper are ended; no helper task remains queued. MapHooks coverage
remains explicitly owed in the ALL dry run. Keep the provisional
marker and wait for the orchestrator's 80 go behind the UI work; the
last specified baseline remains `docs/ensemble/0.9.255.md`. No 80,
ensemble, dry run or gate has started.
## Final 80: accepted hard 10/10, physical-water remainder retained

The orchestrator's 00:53 go is run on the box alone as its heavy job.
Main `621594042` is already merged; an explicit merge says up to date.
The pushed clean model is `130614d1d`, version 0.9.259, and the fresh
label is `SW3-final-130614d1d-20261203`. The box snapshots those classes
once and runs all 16 seeds of AUTO2, ZERO_SLACK, ZERO_HOT, SHOCK and HIGH.
JAVA_OPTS sets `ensemble.initial=true` and `ensemble.waterTrace=true`;
Windows data overrides are unset. An ignored PATH guard rejects local
Java/javac/Maven fallback before any local JVM could start. The actual
snapshot records gatebox, OpenJDK 21.0.13, earth-2/world-1 under
`/home/jerus/cbs/main/data/`. No second heavy run is started.

All 80 runs finish their full horizons, none missing or short, in
33.9 minutes; the canonical call exits 0. The raw scan independently
confirms zero failed/unread money-audit rows and zero new findings in
every policy. Canonical hard score is 10/10, total counted 23/25,
with one vacuous and one retired criterion excluded. The 01:44 verdict
mail is accepted by the orchestrator; both info FAILs are retained:

| Criterion | Final | WM2 baseline | Witnessed failure condition |
|---|---|---|---|
| AUTO2 A2 | longest >10% yoy spell median 21 months, range 13-28 | displayed 18, range 12-35 (exact old median 18.5), also FAIL | Every current seed exceeds the strict <12-month bound; native windows/boundary rows retained |
| SHOCK K2 | m720-840 annual inflation 3.044978%; paired excess -0.027554 percentage points | 2.411529%; -0.397027 points, PASS | Absolute median exceeds 3.00% by 0.044978 points; the <=1.00-point twin-excess condition passes |

SHOCK's central sorted seeds are 4/8 at 2.994129/3.095827%; 8/16 exceed
3%. These are native criterion causes, not an isolated attribution to
one SW3 production decision. HIGH R2 improves FAIL to PASS, +0.52
percentage points versus +0.35, against a +0.50 minimum. Retired H1 and
the historical S1 'would fail' reading are not extra counted failures.
★ Retain the info scores and their arithmetic without a model mend,
threshold change, exception or queue row unsupported by a real defect.

T1 passes: all 16 AUTO2 seeds reach 40,000 people, median m642 [508,747],
against WM2 m640 [512,751]. Every T2 passes. AUTO2's final population
median is 6,639,468 against 6,259,108; SHOCK/HIGH medians are 108,063/
51,046 against 126,544/55,514. The README's lag rule and baseline history
are read first. AUTO2 current/WM2 median population ratios at m480,
600,720,960,1200 are .914/.926/.901/1.003/1.078, within the 1.5x weak-
evidence band. Independent log SD/Welch t/df are retained, with no
paired-seed causal claim or separately unauthorized control run.

### Literal early observations

Coverage verifies every expected normal month of all 80 runs, 80
unplayed initial month-1 rows with audit explicitly unavailable, plus
1,840 normal rows at months 2-24: 1,920 early source observations.
There are no duplicate/missing keys. Each selected water sidecar has
401 before rows (1-401) and 401 after rows (2-402), 802 per seed.
The 162 raw CSV/initial/water hashes and both canonical score hashes
are rechecked unchanged. No raw values are normalized or repaired.

All initial populations are zero; m2 is 24/25 and m3 is 45/46, matching
WM2 at those two months. Every final run first increments the cumulative
automatic-order counter in m4, versus WM2 m10-12. In each policy,
population differs on 331/368 available m2-24 seed-month rows and
order count on 120/368. The five policies share their founding setup;
these are not 80 independent replicates, and the cumulative counter
alone does not name a Water order or its payment.

Saved BI history/growth factor, the standing-plus-pending housing bound,
projected opening demand and payment amounts are absent from this
telemetry. Its observations do not reconstruct those missing states.
The rate/bound law remains owned by the recorded firstWorkOpening
fixtures and their red mutations; the 80 measures changed outcomes,
not a second copied forecast formula. ★ Do not add a native rerun or
backfill missing state from a month's end to embellish this account.

### Paired words for seeds 9 and 15, from this same 80

Important correction to the measurement's meaning: Ensemble.columns
copies LongPlaytest.worksShares. In both exact snapshots (WM2
`611c8b39e` and final `130614d1d`), it returns 1 when a work is not
warranted and otherwise caps supply/demand at 1. Thus normal
`served_water` is a warrant-masked reported share. WM2 has no physical,
warrant, site, quote or held-word sidecar. Its hidden physical shortages
cannot be recovered, and the older 0b/877 fixture evidence above is
historical evidence on those models, not this WM2 comparison.

The literal masked-short comparisons are WM2/final seed 9: 11/18 rows
(WM2 m392-402); seed 15: 27/18 (WM2 m257-283). These are neither full
physical shortage counts nor proof of physical improvement/worsening,
because the warrant predicate itself changed. The final sidecars expose
the physical data separately; all 1,604 live/settled served strings agree.

| Same-80 town | Final physical-short months | No-site/unwarranted states | Site/first standing | Verified new Water order |
|---|---|---|---|---|
| ZERO_HOT 9 | 92, m132-223 | 74 distinct states: 133,135-136,138-140,142-209 | Site m213-223; standing/recovery m224 | Pass start 212, observed after 213, cumulative automatic counter +1 |
| ZERO_HOT 15 | 18, m267-284 | 0 | Site m269-284; standing/recovery m285 | Pass start 268, observed after 269, cumulative automatic counter +1 |

Before/after appearances describe the same month state; the 74 flags
are not 148 separate months. An after-m step describes the pass at
start m-1, not a new decision using its after-state debt/warrant. A
positive counter delta is required to call ORDERED a newly placed
order; stale steps when the auto-builder is off and repeated before/
after words are not counted as extra payments. No cash amount is inferred.

Seed 9 is held DEBT at starts 132,134,137,210,211 and CASH at 141.
The pass-132 words quote borrowing $3.85M plus missing land to reach
257% against 240%, even though its before/after existing-debt ratios
are about 204.5%/199.3%. At 137 the bond is sold short, $952k of $4.42M;
at 141 existing debt is 278% and free cash insufficient. Seed 15 start
267 quotes 244% against 240% and is held DEBT. Full words and both
states are retained, rather than treating an after-state ratio as the
quote that actually held the pass.

Observed pending-first/full-additional quotes at the order excerpts
are 11.389106/23.682158 months for seed 9 and 34.189705/55.996059 for
seed 15. Native standing transitions above are observations under
changing output, not a duplicated constant-crew opening law. No on-site
row loses its warrant in either trace. Seed 9's 92 physical-short states
split into 74 unwarranted/no-site, seven warranted/no-site (132,134,137,
141,210-212) and eleven warranted/on-site. Seed 15's 18 split into two
warranted/no-site and sixteen on-site.

### What the remaining 74 states establish, and what they do not

Every one has standing/site zero, empty pending-first fields and a
finite full quote, 11.581995-16.438076 months. Recorded demand is
14,220.571429-15,162.682540. The exact selected catalog template is
Water Treatment Plant id 10, nameplate production 60,000, so its 30%
share is 18,000; recorded current demand is 23.700952-25.271138% of that
nameplate. Resolved NewUnit output is not itself captured: this is a
source-constrained inference (the unfitted 1,000-unit alternative's
300 threshold would force a warrant at these demands), not a separate
runtime capacity witness. The multiplier needed to reach 18,000 is
1.187125-1.265772, a diagnostic rather than measured BI growth.

The rule can deliberately leave a physically short town under the
share when saved trend/opening demand do not cross it, including flat,
shrinking, young or housing-bound cases. For these 74 actual states,
the missing history, factor, bound and projected opening demand leave
each input-level cause UNKNOWN. Population grows on many, so they are
not all labelled flat or housing-bound. A finite quote or current
shortage alone does not prove a false-negative growth warrant. The
violating premise (opening demand >=share while false, or a live site
losing its warrant) is not observed. ★ Keep these remaining physical
states and uncertainty explicit; do not claim that all unwarranted
shortages disappeared or that this proves every remaining state correct.
Jerus's 30% share and the funding limits stay unchanged.

### Kept evidence and next gate

Raw/provenance/score/baseline: `target/ensemble/SW3-final-130614d1d-20261203/`;
box source folder is the same label under
`/home/jerus/cbs/tools/130614d1d6a0dbda68048bee354274770d5638c3/target/ensemble/`.
The publication copy is `docs/ensemble/SW3.md`; only its heading/intro
version uses `0.9.267`, with actual source snapshot/data provenance kept.
The copied analysis dossier is
`target/sw3/final-80-analysis/ensemble-results-1306/`, including criterion
arithmetic/raw witnesses, coverage, all early rows, water-dossier,
seed9-warrant-limits/source rows and the artifact hash manifest. WM2
raw reference remains its exact `/home/jerus/cbs/tools/611c8b39edea6a2a8308a0b48ad2898199a3af14/target/ensemble/WM2`;
no baseline native rerun is made. Prepared readers/source copies remain
in the helper's `target/sw3/ensemble-prep/`. One no-argument Python prep
launcher was stopped only by its verified own PID 41280; corrected
synthetic validation and all final read-only Python/SSH jobs exit 0.
No JVM, model/harness/scorer edit or extra heavy run is used for analysis.

All helper turns and parent jobs have ended. The orchestrator accepts
the 80 at hard 10/10 and retains both info FAILs. ALL dry go is still
pending behind UX14's gate and UX24's dry run (about 03:30, not permission
by the clock); merge Main when UX14 ships. The full pick remains ALL
293 and must execute the explicitly owed MapHooks/TownGrid coverage.
After that dry run change only notes/ship, put gate-run on its first
line, and drop the provisional marker last in its own commit only on
completion/go. Nothing here is a ready verdict.
## UX14 integration after the accepted 80

Main `56ac9503d` (0.9.260, format/floor 68) is merged as
`a111a4662`. Production merges automatically; four generated conflicts
are retained and regenerated. CLAUDE changes only the interface count.
The accepted 80 remains the immutable `130614d1d`/Main-259 snapshot;
its baseline, raw files and score are not rewritten or rerun.

The delegated review compares the actual merged sources against both
Main and that accepted snapshot. The only accepted-to-merged Java delta
is the 15 UX14 files; 32 native/fixture/collector/build blob identities
are recorded in `target/sw3/ux14-static/`. Game, AutoBuilder, BuildAdvice,
WorksValue, BuildingManager, BI, construction/water/NewUnit, DataSave,
HistorySave, LongPlaytest, Ensemble/runner/scorer/resources/build remain
unchanged. This source boundary preserves the accepted 80's relevance;
it is not a newly measured trace-equality claim.

GamePrefs' new wing/figure choices are window preferences with validated
defaults, independent lists and detached replay copies through the
existing preferences JSON/atomic-save path. Their production readers
are BottomConsole and Frame; native decision/collector paths have no
GamePrefs reference. No new native saved field or city-format bump is
introduced. Drawing quick suggestions calls existing read APIs; a
player click uses existing BuildScreen.placeRun. Borrow, buyback/call
and rollover route through the existing guarded tickets/handlers/mode
and cap setters. The changed callbacks choose redraw, navigation and
width; no price, funding or payment law changes. Gauge limits bound
pictures rather than model policy rates.

InputRecorder and UserInterface now end their existing recorder/timer,
toast/receipt/clock pumps when a scene/window is disposed. These UI
lifetime boundaries are absent from the headless 80. FrameCheck's
console-preference scenario and MoneyPagesCheck's expected-page changes
have internal callers only; native setup and FrameCheck.box are kept.
ConsoleBench/RendererBench observe separate scratch UI fixtures. Shared
FrameBench.shut does change scene/root detachment and is used by
MapHooksCheck. The selected native NewUnit/Read/Save/Kept/MapWait owners
borrow none of these changed helpers.

The fast call exits 0: reported compile 321 seconds including admission
waiting, maps regenerated, Stale zero firm/224 soft. Initial memory is
87.1509%, so no JVM starts there. The actual compiler admits at 79.7812%,
Maps at 78.3060%, Stale at 78.5177%; the strict below-80 hook remains
for each start. The static-only helper request admits at 84.5839% and
its turn 16 ends normally without JVMs or edits. Raw compile, Stale,
source/head and captured own PID records remain in
`target/sw3/ux14-merge-fast*`. No other own run is active beside it.

★ The forthcoming required ALL dry run will execute FrameCheck,
UiSteadyCheck, MoneyPagesCheck and MapHooksCheck together, including the
new console/prefs/action parity and changed frame-disposal helper.
Retain these as owed UI integration coverage, with no separate pass
claimed now. Main's UI owners already shipped, native/collector blobs
and borrowed core fixtures are unchanged, and UI work has box priority;
no additional core-17/Kept/NewUnit/Read/Save/pair or 80 repeat is justified
solely by this merge. No assertion, fixture, tolerance, conservation or
save law or known-red exemption changes.

Regeneration has five changed generated files; strict date-only
comparison restores one, retaining meaningful dials, harnesses,
BuildingsTemplate's reader link and index changes. The complete diff
and exact path are under `target/sw3/ux14-generated-before-date-filter.patch`
and `target/sw3/ux14-final-date-paths.txt`; no generator is edited.
Ship validation, pick and scratch publication pass: ALL 293,
BuildingManager 141 readers, SW5-SW7 before UI, own exemptions empty.
All parent jobs and helper turn 16 have ended. The marker remains
provisional. The ALL dry go is still pending behind the UI work;
03:30 is an estimate, not permission to start.
## UX24 and HO4 integration; first ALL dry run, December 3

The orchestrator's explicit dry go at 05:49 requires Main `49d6b1684`
(UX24 0.9.261 and HO4 0.9.262) before the run. Merge `4232a1797`
does that; production merges automatically and eight generated conflicts
retain the branch copies for regeneration in the gate clone. The branch
is pushed before the snapshot. No SW3 production or assertion is changed
by this merge.

The delegated static account and 24 unchanged native/owner/collector
blob identities are kept in `target/sw3/pre-dry-ho4-ux24-static/`.
BuildingManager, AutoBuilder, BuildAdvice, WorksValue, BI and the SW3
collectors keep the accepted 80's sources. Game gains HO4 credit-rule
wiring, logging and save/load hooks; its shared site floor and actual
shell-points restart remain. UX24's SectorFlow.sankey and river/panel
readers derive display data; they do not change native orders or payments.
Changed KeptBench and MoneyBench borrowers are covered by this ALL run.

HO4's default seven levers retain the former constants: card cap 35%,
minimum 3%, mortgage stress +2 percentage points without a floor,
GDS 39%, TDS 44%, minimum down payment 5% with no first tier, and
amortization 360 months. Default operands and order of the lending
formulas are unchanged; month snapshots use those same untouched values.
Existing mortgages retain their original amortization. LP1 retention
is deferred in HO4, rather than an eighth implemented lever.

HO4, not SW3, adds native `DataSave.creditRules[7]`; absent or short
arrays restore missing dials to the former defaults. The format and
oldest-loadable floor remain 68, with moved/absent/short/new-city save
scenarios added upstream. The card and monthly rules caches are transient.
Research L9 gates no lever, but DOES add native research work/count/event
state in the founded 1900 path. This merge is therefore not labelled
UI-only or a full-state trace identity. HO4's notes retain its narrower
2,405-month, eight-standard-CSV equality against Main 259; the accepted
SW3 80 remains the measured `130614d1d` snapshot, not a new measurement
of `4232a1797` or all of its research state. No numeric ensemble drift
was established by the static comparison.

The ALL dry run starts at 05:53 Atlantic with branch
`4232a1797dc12ab32cb92a69a71ba01f5e2ae15e` and Main
`49d6b1684d6f65f9ad7891e33e9bd2201630507b`. Pick is ALL 294
(BuildingManager 142 readers, 46 changed files); SankeyCheck is the new
294th owner. It runs only on the box, with its Linux earth-2/world-1
paths. Local java/javac/mvn wrappers reject fallback; no laptop JVM is
started. The captured own controller/timeout PIDs are 23564/41804 and
the two-hour timeout is retained.

The suite ends after 2,733 seconds with exit 4 and gate exit 1:
PowerPlanCheck has two NEW failed assertions, four unnamed lines including
its exit and summary. One reports the first mill-town order, six Diesel,
on line in 73 months against the mill's 40-month opening. The other is
9c's premise, native first 0, lead 15, peak 23 and last 23.2. This is a
stopped dry run, not a reusable green verdict. The exact run is
`/home/jerus/cbs/runs/cbs-gate-SW3-JA04NFzy`, copied home to
`C:/Users/Jerus/AppData/Local/Temp/cbs-gate-SW3-JA04NFzy`;
the client log is `target/SW3-dry.txt`. The root job and home copy end.
The provisional marker stays and no failed gate-run comment is published.

The dry result is mailed at 06:39. The orchestrator's 06:40 direction
requires reality-first diagnosis of both assertions, correction of the
defect or of the asserted law with evidence, and NO known-red exemption
for either. SW3-prep owns that diagnosis against the exact Main source
and kept output; parent retains the decision and edits. A corrected
snapshot must request `SW3 re-dry?`, after OBK1 or when the box is idle.
Nothing in this entry is a ready verdict.

The completed delegated audit counts 283 actually run, 272 pass and
11 fail; the 294 above is the pick's registered ALL selection, not a
claim that all 294 executed. Owed MapHooks, TownGrid, Frame, UiSteady,
MoneyPages and Sankey are present and pass, including TownGrid's 36
cent audits and zero UI renderer faults. ConstructionControl, PowerWires,
WaterFirst, EssentialWorks, WaterStaff, HeldQuotes, GapOrder, WorksFinance,
AskProceeds, NewUnit, ReadPath, SaveFile and Dispatch pass. PowerPlan
is the native-owner exception.

The other ten failing harnesses have the exact same assertion lists
and numbers as the published Main HO4 gate `HO4-HyqwwP79`: HousingDoor
(FS11, no watched refused order), OrderDoor (HT1-H2, m200 negative-NOI
fixture), Road (FS12, no-op card and zero of five gravel ways paved),
Monetary (RTS1, paid-rent sign/timing), Holders (HT1-H2, early desk
sales/household departure), Denomination (HCT1, nineteen scaling
assertions), RailDraw (PW2-T, three of four T pixels), Plan (PW2-B,
one box on a band), Kept (HT1-H2, PAPER zero of six at m6298), and
GroundSkip (LP-G2, landlord land-hold prerequisite). No own exemption
is added, tolerance changed, or money/save law waived. Exact raw
comparators and classifications are retained in
`target/sw3/dry-live-audit-0636/`, copied from the helper's worktree
to the parent before the next diagnostic task.

Main PowerPlan's same first six-Diesel order at step 8 has plan 40,
quote 30 and ten months spare. Its 9c fixture has native FIRST 3.2,
lead 15, peak 23 and LAST 23.2. Both pass there. The fixture fixes
the mill's initial 48-month date from ONE unit's 30-month lead, the
12-month horizon and six extra months; that alone does not establish
feasibility of the whole six-unit batch under the inherited shrinking
cap. Likewise 9c calibrates LAST by bisection, not FIRST independently.
Neither observation proves a model defect or a valid restatement.
The follow-up therefore requires native first/required/all-unit and
mill dates, actual service deficits, and the exact progress/prefix
reason for zero. No production mend is made on a guessed cause.
Post-STOP the gate clone resets to Main, so its current source hashes
are NOT the checked compile's provenance; frozen branch metadata,
the log, exact `4232a1797` refs and kept source copies are used.

## PowerPlan's commissioning laws after the stopped dry run

The focused native witness is at exact `7b8fd7654` (the stopped dry
run's `4232a1797` production plus notes). It retains both original
PowerPlan failures and every original fixture input. The corrected
single-name canonical call exits 4 with those two failures; it completes
Maps/Stale and reports no diagnostic exception. The earlier attempt's
integer/decimal print error is archived separately, corrected, and never
used as model evidence. Only PowerPlanCheck is run, with individually
guarded starts below 80%; its admission waiting is retained. All helper
jobs and captured PIDs are ended before parent validation starts.

The native oracle copies saved stacks/lots/controls with the existing
`PowerWiresCheck.queueCopy`, appends the actual quote's fitout and
preparation, and books the ACTUAL quantity's City contract on the copy.
It calls unchanged `advanceConstruction` at held output and reads
commissioned quantities. The source town's cash and progress stay put.
These are fixed-load construction/capacity witnesses, not a played
dispatch/payment ledger or another ensemble.

For section 9 the six-Diesel order at step 8 has native prefix dates
5, 11, 19, 29, 43, 73. Four cover the section's seasonal service test:
firm 286,491.650253 against seasonal demand 286,292.034158. Its fourth
unit is available at 29; the mill opens at 42 after placement, versus
40 without the order. Fixed-load reserve is covered through states
0-100. The last two units finishing later is not failure of the needed
capacity to serve the mill. The original assertion instead required
the WHOLE six-unit order to finish by the prior 40-month quote.

The smaller-batch control is important: four ordered alone open at
8, 18, 32, 62, with the mill at 41 and reserve deficient at 41-61.
Five alone open at 6, 14, 24, 38, 68, mill 42, without that deficit.
Thus neither unit count alone nor one plant's lead establishes the
placed batch's feasibility. This is the unchanged advance's SW6
shrinking-cohort harmonic artefact, NOT a corrected real-world build
calendar. SW6 remains queued; these figures are explicitly conditional
model witnesses, not a justification for the artefact or a claim that
six is the only feasible or cheapest order.

Section 9c's calibration to LAST 23.2 leaves three pending old Diesels
with 9,330 points and 6,717.600000000022 already credited, no preparation
owed. Prefix points are 3,110 / 6,220 / 9,330; the first two are therefore
work-complete. Their quotes are 0 / 0 / 23.2. A ZERO-work advance of a
copy opens exactly two old units and leaves 497.6 points toward the
third. Ordinary monthly advancement opens the prefixes at 1 / 1 / 24
and the mill at 23. Zero is waiting work, not already-standing output,
an elapsed ordinary monthly tick, or calendar year zero. At the mill,
firm 250,330.575719 covers seasonal 231,558.714443; no fixed-load
reserve deficit appears in states 0-100. The positive continuous
load-23.1 to last-unit-23.2 gap of 0.1 remains, in one monthly bucket.

★ Restate the deadline as required commissioned capacity by the load's
opening, and own work-complete pending prefixes by a zero-work advance;
do not increase the old deadline or merely delete `first > 0`.
[EIA's generator data](https://www.eia.gov/tools/faqs/faq.php?id=767&t=3)
records capacity, operating status and initial operation for individual
generators. That supports measuring which units are available when the
load arrives, rather than treating an entire order as one indivisible
plant. [GAO's Schedule Assessment Guide](https://www.gao.gov/assets/gao-16-89g.pdf),
Best Practice 3 (printed pp. 51, 58-59), requires realistic resource
assignments and explains that resource conflicts can move completion
dates. It supports reading the mill after placement as well as before.
Neither source endorses SW6's remaining-site cap; the specific readiness
and date figures above are proved by the unchanged native advance.

The parent restatement keeps the original forecast/read/twin/card tests
and every 9c A/B/C/promise/no-money assertion, with no input, growth,
calendar, depot, output, threshold or fixture-date change. New owning
assertions follow every quoted prefix against native completion,
require the needed prefix before both the prior mill date and its
actual placed-queue opening, retain the late tail and common-pool delay,
and assert the reserve interval plus the four-unit negative control.
The old-ready assertion independently reads points, checks every ready
quote, and commissions exactly those units with zero new work; a separate
ordinary-month replay retains the phase distinction and reserve test.
No production, conservation or save assertion, saved field or money
path changes, and neither red is exempted or entered as known.

The kept dossier is `target/sw3/pp7-evidence/`, copied to the parent:
`decision.md`, `diagnostic.patch`, `native-summary.json`, `completed-native/`,
source hashes and `cleanup.json`. Corrected raw log SHA256 is
`c590c7f9ce4a3e42f69fbf450f62bfccca8b61d7ed3e971ef801938e8d89da84`.
Main's HO4 comparator is reused, with no Main rerun. The accepted 80's
production is unchanged by this harness-only restatement; its measured
snapshot and limits remain as recorded above. Parent fast exits 0:
compile 124 seconds, Maps regenerated, Stale zero firm/225 soft. Its
admission waits until below 80%; Maps starts at 77.6257% and Stale at
78.2226%. The initial true-model PowerPlanCheck also exits 0, one of
one on the box (37-second round trip), with Maps/Stale zero firm/225
soft. Every new prefix, readiness, monthly phase and reserve assertion
passes. These calls are on candidate `869874041`; its only source delta
from the native witness is PowerPlanCheck itself.

Each new law is shown red by a quote-only model-line mutation in
`BuildingManager.siteUnitMonths`, with the native advance unchanged:

- Positive-wait return `priorityWait(wait, siteOutput) + 1`: five
  assertions fail, including the new quoted-prefix/native check
  (`quotesMatch=false`, native last 73) and ordinary-month boundary
  (native last 23 against the retuned reported ceil 24). The three
  other failures are the existing held-plant fixtures/path. This call
  exits 4; no conservation/save assertion is changed or exempted.
- Ready-prefix early return `owed > 0 ? 1 : 0`: exactly ONE assertion
  fails, the new points/native zero-work guard. Native progress remains
  6,717.6, two ready old units still open with zero work and leave 497.6.
  ★ Keep the fully completed return zero in this mutation so section 9's
  progress walk still terminates; the wrong quote is confined to the
  ready prefix with more units still owed. This call exits 4.

Both mutation calls run alone on the laptop because UX18 has the box,
with the canonical runner's location lines reporting 70% and 72%
committed; every JVM still passes the stricter fresh below-80 wrapper
and normal admission. Each completes Maps/Stale at zero firm/225 soft.
The first mutation is restored before the second, and the final restore
matches the pre-mutation BuildingManager bytes, SHA256
`2970bc977433e1510dcf9b3e41364934f3cb6296bebf3b37d2386ab3ff896273`.
No mutation is committed or pushed. PIDs, fresh admissions, exact source
patches, exits and output remain under the labels
`target/sw3/powerplan-restated-fast`, `powerplan-restated-green`,
`powerplan-clock-plus-one`, `powerplan-ready-delay`; each `-completed/`
folder keeps its raw PowerPlan/suite/Stale before the next call.
The restored true-model owning call `powerplan-restated-restored`
exits 0: one of one, local because UX18 occupies the box, compile 80
seconds, location line 79% committed, Maps regenerated and Stale zero
firm/225 soft. The guard remains fresh below 80% for every start.
All parent calls and helper turns 19-21 have ended, with no queued
native job or uncommitted model mutation. The marker remains provisional
until a new green ALL dry run, never reuse of the stopped first run.

The final regeneration has ten meaningful generated files after the
strict date-only filter restores one Landmasses map. No generator is
edited. Compare the first dry run's kept `generated/docs` directly:
BuildingManager, BuildingsStacks, Game, Sector and MonthOrder outputs
are byte-identical. That accounts for the large inherited HO4 line
shifts from retaining generated conflicts before that dry run. Remaining
differences are the new PowerPlan helper/reader/line/assertion references
and the trial gate's generated VERSION 0.9.263 versus the working
source's 0.9.262; no own VERSION edit is made. Exact comparisons are in
`target/sw3/powerplan-generated-vs-first-dry/`, with the pre-filter diff
and date-only path kept separately. Canonical MonthOrder's intentional
Markdown hard-break spaces are preserved; hand-edited source/notes
whitespace and all changed files' LF endings are checked separately.

Prepared validation on Main `49d6b1684` passes: ALL 294 (47 files,
BuildingManager 142 readers), no money/save/threading review required,
known-reds validator exit 0, and SW5-SW7 at preview lines 131-133 before
UI at 135. The fresh fetch at 09:10 then finds Main `d9a529ccd`, MTI1
0.9.263. The results above remain attached to their exact old base;
integration and appropriate validation of that incoming change are
required before requesting the re-dry. No marker or gate-run shortcut
is taken.

## MTI1 integration before the re-dry request

Main `d9a529ccd` is MTI1 0.9.263, source `cd4952360` plus the
TPF1/CCB1 record cleanup. Merge `959675b0e` has parents `724a0e9c7`
and that Main. Production merges automatically, including LongPlaytest;
only five generated conflicts retain the branch copies for regeneration.
Protected queue/changelog/gate/VERSION differences against Main are
empty after the merge: those incoming records are inherited.

The delegated one-pass source account checks actual merged sources.
BusinessInvestment IS on native planMaker's path, but `forecastTerms`
preserves the exact ordered expression
`min(min(trend, max(demand, localFilled + imported)), visibleDemandOver)`.
Only the refusal words gain the book explanation. GrowthFactor,
population history, housing bounds, warrant gates, leadTime/quote inputs
and maker first-share arithmetic are unchanged. Materials' existing
`visibleDemandOver` body is unchanged; its new words getter is String-only.
This is a bounded no-numerical-change account, not a claim that all of
BusinessInvestment is UI-only.

ForeignAccounts, PartnerTrade and SectorFlow changes are documentation;
Sector adds a default null words getter. The new immutable TradeFoot
and SalesFoot results read existing snapshots and ledgers, with callers
in the new harnesses/playtest collectors rather than auto-order or payment
paths. There is no new native saved field, state hook, format/default or
thread/listener. Forecast is local, and foot results/TradeWindow are
ephemeral; PartnerTrade's saved shape is unchanged. Format/floor stays 68.

LongPlaytest adds 124 lines, including unconditional `partnersMonth`
observations after conservation, young towns up to 240 months and the
last 400 months, reset windows at play setup, and new trade-foot findings
at the end. These new default F1 observations CAN change finding counts
despite the unchanged numerical play. The initial/monthObserved callbacks
keep their phases and order, and SW3's initial/water flags and collector
code are not changed or wrapped by this observer. Actual merged
LongPlaytest is byte-identical to incoming Main. A whole-file BI or
LongPlaytest identity from the older 31-blob account must not be reused
for this merge; the unaffected core Game/SimulationEngine/AutoBuilder/
BuildAdvice/BuildingManager/WorksValue/DataSave/HistorySave blobs remain
unchanged from before it.

MTI1's notes section 6 report eight-CSV identity `b76501363` versus
`dced614b5`, and its published gate `MTI1-Po1AhFR7` exits 0. That supports
the static numerical account, but is not an SW3 merged-80 measurement.
The accepted 80 remains `130614d1d`/Main 259; its old F1 result is not
represented as a fresh observation under MTI1's new finding collectors.
No extra ensemble or dry run is started without the orchestrator's go.

★ Run the affected owners InvestCheck, PartnersCheck and
SectorStatementCheck, one per canonical call, plus PowerPlanCheck for
the actual merged commissioning restatement. Their new scenarios own
the investor read, TradeFoot/month observer and sales/audit bridge;
existing borrowed fixture/helper inputs are unchanged. No additional
construction/WaterFirst/PowerWires or old core-17 repeat is justified by
the changed methods. The optional old temporary telemetry harness is
not restored: callback phases/read-only boundaries are accounted for
directly, with the F1 coverage limit above retained.

Merged fast exits 0 (compile 83 seconds, regenerated maps, Stale zero
firm/225 soft). Merged PowerPlanCheck exits 0, one of one, local because
UX18 has the box (location line 71% committed, compile 12 seconds),
and Maps/Stale again zero firm/225 soft. Every actual start remains
fresh below 80%. BuildingManager and PowerPlanCheck are unchanged by
the merge, so the two quote-line mutation proofs above still guard the
same model/harness lines; the new merged true-model pass is recorded
separately under `target/sw3/mti1-merge-powerplan-completed/`.
The three affected-owner checks each exit 0, one of one: InvestCheck
(compile 9 seconds, local location 74% committed), PartnersCheck
(compile 10 seconds, local 73%; its cached four-second box runtime is
below the runner's trip threshold), and SectorStatementCheck (compile
11 seconds, local 70%). All complete Maps/Stale at zero firm/225 soft.
Their `target/sw3/mti1-invest`, `mti1-partners` and
`mti1-sector-statement` labels retain source snapshots, admissions,
captured PIDs, exit files and output; the corresponding `-completed/`
directories retain raw harness/suite/Stale before the next call.
All parent calls and helper turn 22 have ended, with no native or
helper job left running. No second 80 or ALL run has started.

Regeneration replaces the five retained generated conflicts with the
actual merged source's output; a strict date-only comparison restores
one other map and keeps all meaningful output. The pre-filter diff and
path list are `target/sw3/mti1-generated-before-date-filter.patch` and
`mti1-final-date-paths.txt`. No generator, conservation/save assertion,
numeric tolerance, native model line or known-red exemption is changed
by the restatement/integration step. All results remain provisional
until the fresh ALL re-dry; the orchestrator's explicit go is required.

Prepared publication checks on `d9a529ccd` pass: ALL 294 (48 files,
BuildingManager 142 readers), review not needed for money/save/threading,
known-reds validator exit 0, and SW5-SW7 at preview lines 128-130 before
UI at 132. Hand-edited whitespace and all changed files' LF checks pass.
The source tree has no remaining model mutation; the provisional ship
record is pushed last, then the repeat ALL question goes to the
orchestrator. The first failed client log is archived as
`target/sw3/first-all-dry-client.log`; a fresh dry run must use a new
client-log label and the new box run, without overwriting that proof.

## UX18 integration and REV-SW3-2's bounded-obligation mend

The orchestrator's 09:40 instruction holds the re-dry for a stranger's
look and orders UX18 0.9.264 merged meanwhile. Main `4b63145c6` merges
as `83d0c9689`, parents `d7570944d` and Main. Production merges without
conflict; five generated conflicts retain our copies for regeneration.
The first fast exits 0 (compile 79 seconds, Maps, Stale zero firm/227
soft). A fresh static helper in its own short detached worktree checks
the actual merge and ends with no edits or JVMs.

UX18 retires PlaceGhost/PlaceBench and their transient pointer/terrain
machinery. The old ghost's coordinates never entered Game.buildStack:
it called the existing one-unit placeRun, while CityMap still packs a
completed count. Typed count, BuildCard verdict/quote, funding/admission,
payment and the standard buildStack queue path remain. Native core,
growth inputs, resources, month order, DataSave/HistorySave/load and
CityMap sidecar machinery are unchanged; format/floor stays 68. This is
the actual call boundary, rather than an inference from the UI label.

ConsoleBench removes obsolete ghost assertions but retains the real
card/quick-build cash-to-cent and identical queue checks. KeptBench's
fixture reset loses only placing.stop; its order, pins and filter reset
remain. MapBench adds card/button/buy-card readers and bareGround(fromX),
leaving old bareGround() at 40; MapWaitBench removes ghostProbe and
MapWaitCheck its optional mwt2.probe. NewGameCheck's shown-call register
loses MapView.pressClicks, exercised by MapHooks section 10. Optional
PagePictures kind-picking changes no walk when unset. The source account
therefore selects MapHooksCheck and MapWaitCheck, rather than a fresh
Kept/core-17 or ensemble. UX18's upstream eight 2,400-month trace claim
is on older snapshots `56ac9503d`/`8d19921f8`; it is not a measurement
of this merge, the accepted 80 or MTI1's newer F1 observations.

REV-SW3-2's HOLD, relayed in message
`20261203-094417-978-orchestrator-6445`, accepts the prefix law and 9c,
but correctly rejects my pass conditions requiring a late tail, a
late/deficient four-unit control, and a positive shared-pool delay.
Those conditions made the inherited artefact necessary and allowed it
to get worse. That was wrong. They are removed; the timings/deficits
remain printed observations, with quote and source-state checks. An
improved advance need not preserve any lateness or delay.

★ Restore the exact original `firstLead < firstM + 1` as a separate
whole-order delivery assertion, and keep its current failure visible.
Per the reviewer's explicit instruction (superseding the earlier
no-exemption direction for this restored guard only), the global
known-reds row is `PowerPlanCheck | 9 whole-order delivery obligation:`
under queued SW6. It cites the unchanged PW2 native prefixes
5/11/19/29/43/73, with whole 73 missing the prior mill 40. The narrow
line does not cover prefix honesty, readiness or the new bound. SW6's
brief carries the obligation and the requirement to remove this row
when it is met; no conservation or save law is changed.

The passing seasonal-service prefix does not discharge that full-order
commitment. [PJM Manual 18, section 9.1.3](https://www.pjm.com/-/media/DotCom/documents/manuals/m18.ashx)
(revision 63, effective September 24, 2026) assesses a deficiency when
a capacity resource cannot cover its committed unforced capacity.
This supports retaining the delivery obligation alongside per-unit
availability. The review also cites Tariff Attachment DD section 8;
the model's restored assertion is its existing whole-order commitment,
not a new market-price or penalty implementation.

★ Add `MILL_BATCH_LAST_LIMIT = 73` as a regression ceiling for this held
fixture's measured sixth unit, not a desired lead time or a model
parameter. Earlier completion passes. The independent native bound
cannot be satisfied by merely making a worse quote honest; the 240-month
replay remains only a termination safeguard. Section 9c is unchanged.
The true-model PowerPlan baseline is known-red-only: exactly the restored
whole-order obligation, all prefix/readiness/bound checks passing. A
paired physical-cap/quote-tail mutation tests the bound with an honest
longer quote; no model mutation is committed.

The physical mutation is on the actual advance path, not a quote reader:
advanceConstruction uses siteShares/homeCapOf, waterFill and the stack's
advanceConstruction grant. In homeCapOf, the last pending Diesel after
five completed units temporarily gets one fifth of its normal cap. The
corresponding one-remaining-unit siteFloor tail is scaled identically,
leaving the first five, the fresh one-unit lead and 9c untouched.

Measured mutant: the sixth unit and its honest quote are 193 months,
the required fourth still 29, the mill 42/without 40, and
`quotesMatch=true`. The four-unit control remains 62/41 with its observed
21 service-short states; 9c remains first 1/last 24/mill 23, with its
zero-work ready-unit check passing. The bound is the SOLE NEW red; the
whole-order delivery assertion is separately known. The canonical call
exits 4 with those two failed assertions and zero firm/227 soft Stale.
Thus the new ceiling detects an actually worsened advance even when
its quote agrees. All three old artefact predicates remain true on
these observed numbers; their removal does not hide a physical worsening.

Both temporary model edits are restored byte-exact to the pre-mutation
SHA256 `2970bc977433e1510dcf9b3e41364934f3cb6296bebf3b37d2386ab3ff896273`.
The true baseline is exit 3, known SW6 delivery obligation only, with
all other PowerPlan assertions passing. The restored call also exits 3,
the same single known obligation: local compile 96 seconds, box compile
11 seconds, 34-second round trip, then Maps/Stale zero firm/227 soft.
Its source model matches the pre-mutation bytes. The selected UX18
checks remain pending: before the next check the orchestrator requires
OBK1 0.9.265, newly shipped as `91c727ba0`, merged first. Evidence is under the distinct labels
`target/sw3/delivery-bound-baseline`, `delivery-advance-mutant` and
`delivery-bound-restored`, with raw harness/suite/Stale/registry copies
in each completed call's `-completed/` directory, the exact paired
model patch and pre-mutation hash retained. All actual starts keep the
fresh strict below-80 guard; the mutant's initial 81.73% waits before
admission. Helpers SW3-ux18 and SW3-advance end without any native runs.

## OBK1 integration before further checks

The 10:30 instruction requires Main `91c727ba0` (OBK1 0.9.265)
before the next check. After preserving the completed delivery-bound
proof, merge `cfb984a52` incorporates it. Production merges without
conflict; two generated indexes retain our copies for regeneration.
Fast exits 0: compile 103 seconds, Maps, Stale zero firm/227 soft.

A fresh static helper checks the exact incoming and actual sources.
BondFaces retains signed-int ascending ids, raw stored doubles and
forward sums from positive zero. Household's positive-put/otherwise-remove
filter and recount call sites are unchanged. Settlement reads live faces;
AP11 still defers totals only at its existing postHouseholds/sellForCell
boundaries. Census/fold/recount order remains, with TreeSet ids collected
as before. The native-used subset preserves semantics; full TreeMap
compatibility is narrower for null/wrong-type/removed-entry cases, with
no native dependency found. Arrays remain private and immediate native
walk callbacks are pure; no cached total or new thread is introduced.

The save export stays detached LinkedHashMap cell -> string-id -> Double
in numeric-id walk order. Arrays are never serialized; fresh outer and
inner export maps detach live holdings before the existing shallow
DataSave snapshot/SaveWriter handoff. Load clear/filter/recount, both
restoreCellBonds paths and absent-map pooled fallback are unchanged.
There is no new save boundary or format bump; format/floor remains 68.

The helper verifies existing upstream eight-CSV MD5 equality through
m2405 (`8b804ae18` versus `e2ab8a200` classes). The reported m1200+24
raw-bit/save equivalence and founding-to1200 saves have corresponding
end logs; savedAt is excluded. These are bounded upstream-city proofs,
not a new SW3 merged measurement or all-seed result. Growth/warrant/
quote/construction/AutoBuilder inputs and the PowerPlan/BuildingManager
blobs are unchanged by the incoming optimization. The accepted 80 and
the MTI1 F1-coverage limit remain attached to their original snapshots.

★ Select BondFacesCheck's independent 400,000 map/20,000 cell operation
twins and BondCheck, together with the still-pending UX18 MapHooks and
MapWait checks. BondCheck 9d reconstructs TreeMap from played final
holdings; that is an additional structural check, not an independent
behavioral replay. Source/save-shape evidence gives no reason to repeat
SaveFile/ReadPath/Kept/core-17 or another ensemble. PowerPlanCheck will
also run on the final merge, expecting only its targeted SW6 deadline.
Every call has one name; the serial driver stops before the next check
if Main advances, mail arrives or an error occurs. On `cfb984a52`,
BondFacesCheck, BondCheck, MapHooksCheck and MapWaitCheck each exit 0.
Their harness times are 5, 28, 256 and 71 seconds respectively. The
driver then exits 43 on the final helper's start notice; that mailbox
notice is read and done before the last call is resumed separately.
PowerPlanCheck exits 3: known red only, one harness, with the targeted
SW6 whole-order obligation. Its compile takes 12 seconds; Maps and
Stale finish with zero firm/227 soft findings. The gate box is reserved
for LQ2, so these owner calls run serially on the laptop under the fresh
strict below-80 admission. Routing text rounded to 80% is not an actual
admission at that level. All five integration-call source patches are empty.

Evidence is under `target/sw3/obk1-ui-series`, the individual labels
`obk1-bondfaces`, `obk1-bond`, `ux18-maphooks`, `ux18-mapwait` and
`obk1-powerplan-final`, and each label's `-completed/` raw-log copies.
The series captures native controller/timeout PIDs 7228/47040; the
separate final call captures 39088/21960. Both calls end; no process is
stopped by name or image. The integration helper ends without native
runs or edits.

A fresh read-only helper, SW3-final-evidence, independently audits the
three kept delivery runs, exact physical/quote patch, owning assertions
and four completed integration calls. It confirms the native 193-month
tail with an honest quote makes the bound the sole NEW assertion; the
73-month baseline/restoration retain only the known deadline. It also
confirms section 9c and conservation/save laws unchanged, the exact
restored model hash above, no unexpected owner red and no guard failure.
The last PowerPlan call is still pending at its inspection and completes
afterward as recorded above. The helper ends with no edits or native
runs; its report is `20261203-110915-003-SW3-final-evidence-13df`.

The final ship validator exits 0. The committed-range pick remains ALL,
295 harnesses, because BuildingManager has 142 readers; its review line
is "not needed - no money, saves or threading in the diff". A scratch
publisher preview puts SW5, SW6 and SW7 at lines 127-129, before `### UI`
at 131. Neither `--pick` nor another ALL/80 is run here. The provisional
marker remains: the reviewer's SHIP and the orchestrator's reserved
re-dry order still precede the fresh ALL run. The failed first run is
not reused. Hand-edited files pass whitespace checks; the two blank
blockquote lines with a space in regenerated harnesses.md are canonical
generator output and are retained. All owned helpers and checks end
before the mends handoff.

## Review SHIP and SW6 handoff

REV-SW3-2 gives SHIP on `dbf8dde87`, relayed in
`20261203-111435-226-orchestrator-1619`: the known-red row matches only
the restored assertion, the 73-month ceiling is a regression bound
caused red by the 193-month physical mutant, no pass condition still
requires the artefact, and the model is unchanged. Its remaining note
belongs to SW6: `required() < first.count()` also gates the smaller-batch
control, so resizing the order to four requires restating both places.
That sentence is added beside the earlier review handoff in SW6.md.
This is documentation only; no harness, JVM, ensemble or dry run starts.
The provisional marker remains, the failed JA04NFzy run is not reused,
and a fresh ALL re-dry waits for the explicit "SW3 re-dry go" after
LQ2 and HT1-H2.

## Main 0.9.266 merged while the re-dry waits

The 11:34 instruction names LQ2/RB2/OP2 Main `cde1165fc` and its
records `44feb2387`. Merge that tip before any next check or run.
Game and BuildingManager merge automatically; no native source is
manually resolved. Five generated indexes keep our side pending the
next regeneration: dials, harnesses, BuildingManager's map, map README
and month-order. The registry conflict takes Main's complete current
file and adds only the explicitly approved SW6 delivery row; the diff
against Main is exactly that one row, retaining Main's additions and
retirements. No other exemption is introduced.

Memory is 86.5668% committed during this integration, so no JVM or
helper starts. The native merge account, fresh fast/index regeneration
and appropriate integration checks remain due before the next run;
they are not claimed green by this merge. Main now includes the
0.9.266 ensemble baseline. The accepted SW3 80 stays attached to its
original source and baseline, not a new measurement of this merge.
No heavy job starts: the explicit "SW3 re-dry go" still precedes the
fresh box run, and the provisional marker remains.

## Fresh ALL re-dry authorized

The explicit go is `20261203-120141-788-orchestrator-1685` after
HT1-H2's untagged Main `b04a86979`. Merge it before starting. Incoming
native production is unchanged by this checks-only step. The two
generated conflicts keep our side for the box's regeneration; the
known-red registry takes current Main plus only the approved SW6 row,
preserving HT1-H2's retirements and new OrderDoor key. No laptop JVM
starts: the fresh launcher uses the box-only java/javac/mvn guards,
clears inherited Windows Java options, and has a 7,200-second timeout
with captured controller and timeout PIDs. The failed JA04NFzy run is
not reused. The box performs the merged compile, ALL checks, indexes
and Stale; no fresh local validation is claimed before it. This run's
source/base hashes, client output and exit are captured separately as
`target/sw3/re-all-dry-*` and `target/SW3-redry.txt`.

## Fresh ALL re-dry: green kept run

The fresh box run is `/home/jerus/cbs/runs/cbs-gate-SW3-KQKptuDE`,
copied home to
`C:/Users/Jerus/AppData/Local/Temp/cbs-gate-SW3-KQKptuDE`.
Its two input commits are branch
`a7659218085f14124c26edf6fc5159c98f6e1f31` and Main
`b04a86979ad4c78f7a910b4779af5f4e0121ffd5`.
The gate reports exit 0 at 16:58:15 UTC on December 3; the client also
exits 0 after returning the logs. The check suite finishes in 3,047
seconds with exit 3, known red only. This is a fresh run; JA04NFzy is
not reused. The gate-run comment is on the ship file's FIRST line.

During the run, a fresh read-only integration helper verifies that the
complete native merge delta equals the incoming Main patch after blob
ids and line offsets are ignored. LQ2 changes luxury templates 69/70,
their stock/coverage/input/output and margin; RB2 carries a positive
withdrawal through the fund previews. Bank.HeldBooks adds nullable
cityWeighted through its existing save boundary; absent weight keeps
the re-derived legacy behavior, with DataSave/HistorySave and
format/floor 68 unchanged. SW3's clock, signed preparation, growth,
warrant and wire methods are preserved. HT1-H2 changes only its holder
and Kept fixtures and their existing consumers. PowerPlanCheck is the
reviewed `76c8dc84511e167a45c08ff168fe7a15d7cf30a6` blob, identical to
20c561634, and the registry is Main plus exactly the approved SW6 row.
The static report is `20261203-121641-845-SW3-redry-static-83ed`.
This is source evidence. The accepted 80 remains source 130614d1d
against baseline 0.9.255; no new merged 80 or equality against the
newly present 0.9.266 baseline is claimed by this dry run.

A separate read-only phase helper confirms compile PASS in 11 seconds,
live AllChecks and actively updating harness logs, with 24.3 GiB
available on the box; the quiet client is normal during the suite.
Its report is `20261203-122115-598-SW3-dry-progress-0380`. Both helpers
end without edits, workloads or signals. The parent waits through six
bounded log-watch windows; their deadlines do not cancel the gate.
Client native controller/timeout PIDs are 10736/41860; recorded box
process/guardian PIDs are 2641002/2641003. All client/watch jobs end
normally. No laptop JVM starts, and no tracked file or push changes
the checked input while the dry runs. After its exit, the only tracked
edits are these notes and the ship file.

The final audit first waits at 83.2827% committed. Its admission guard
completes at 79.5185%, sending one request; SW3-final-dry-audit finishes
at 13:11:15 local time. During a check of the canonical 85% limit for a
non-JVM helper, the parent ends only its captured pending-admission
timeout PID 30648. The guard child completes naturally below 80%; no
replacement helper or duplicate request is started. No JVM, game check
or other session's process is started or stopped by that operation.

The audit verifies all 1,068 SHA256 evidence entries, all 284 harness
logs, checks.complete, the archived branch/Main commits and an empty
new-reds/unnamed result. Actual suite time is 3,026 seconds: **284 run,
267 passed, 17 known-red harnesses, 27 failed assertions, zero NEW**.
The pick's 295 names are not the actual execution count. Its report is
`20261203-131108-589-SW3-final-dry-audit-6e6e`.

| Known harness | Assertions | Existing owner |
|---|---:|---|
| AutoBuildCheck | 1 | FS12 |
| DenominationCheck | 8 | HCT1 |
| ForeignDebtCheck | 1 | HT1-H3 |
| GroundSkipCheck | 1 | LP-G2 |
| HealthCheck | 3 | FS11 |
| HousingDoorCheck | 1 | FS11 |
| IssueCapCheck | 1 | HT1-H3 |
| KeptCheck | 1 | HT1-H3 |
| MapCheck | 1 | MSNC1 |
| MonetaryCheck | 1 | RTS1 |
| MoneyPagesCheck | 1 | KNC1 |
| OilCheck | 1 | FS8 |
| OrderDoorCheck | 1 | HT1-H3 |
| PlanCheck | 1 | PW2-B |
| PowerPlanCheck | 1 | SW6 |
| RailDrawCheck | 1 | PW2-T |
| RoadCheck | 2 | FS12 |

These are existing registry classes, with only the explicitly retained
SW6 obligation added by this batch. The played-city premises retain
their owners: no new exemption or queue row is invented for this run.
ForeignDebt's history is 81.18 against the fixture's greater-than-101.04
separation, while live/reloaded values both remain 50.52. IssueCap has
zero qualifying bids among 402 over-par sales. Health has 66/67 paying
cells and the recorded fee exclusions; Monetary's later paid rents are
0.03640720963 at 3% versus 0.03640438725 at 10%, with the asking-rent
law passing. Denomination retains eight numerical comparisons under
HCT1. Map has 1,198 road plots in three pieces, largest 1,135 with one
joinable; MoneyPages retains 160/258 nodes with 98 made by the month.
The complete figures and exact matched lines remain in the kept logs.

PowerPlan's sole known line is whole-order 73 against prior mill 40.
The independent native bound passes at 73; prefixes remain
5/11/19/29/43/73, required fourth at 29, mill 42, zero service-short
months. Every prefix law and all 28 section-9c OK assertions pass.
ConstructionControlCheck, EssentialWorksCheck, WaterFirstCheck,
WaterStaffCheck and PowerWiresCheck pass. The wire's 393 audits have
worst error 5.15e-08, below its 0.000259 cent; water's 68 audits have
worst error 2.68e-13 and zero drift. No tolerance is changed.

ReloadCheck, ReadPathCheck and SaveFileCheck pass: 156,689 save numbers
and 830,026 history numbers across 350 series match. LongPlaytest has
no M1/F1 findings, audits every month, records 2,404 CBK audits and
passes all six map reloads. No save, conservation or audit error is
present. Maps regenerate in two seconds; Stale is zero firm/227 soft.
Three SOFT timing results and seven OBSERVED assertions are not failed
laws. The ship dry validation passes and would publish 0.9.267.

Main advances after the checked input through UX27 records
`9e6353de0` and `4d87cbb45`, changing only QUEUE.md and
docs/queue/UX27.md. There is no code, data, check, publisher or registry
delta from b04. The records-only ancestor advance is explicitly allowed
by tools/gate-reuse.sh; the checked base remains b04, not a false claim
to a later measured run. No post-dry merge or load of the kept run into
this workspace is performed. The metadata validator passes, and the
scratch publisher preview places SW5-SW7 at lines 127-129 before UI
at 131. All helper and owned jobs end before the final marker commit;
the gate-run line stays first and the marker is dropped last, in its
own commit.

## For the manual

The first works' 30% threshold is evaluated at their quoted opening, using
recent population growth and the housing standing or on site as its bound.
A shrinking town or one with fewer than two observations gets no trend
uplift. The player's reserve margin and the advice's extra planning months
do not lower that threshold. A committed first works keeps its warrant
while live on site even if that trend reverses; cancelling it ends that
bonus before physical cancellation is settled. A flat or housing-full town
below the share can still have a physical Water alert with no first order.
The site clock respects a building's build
time before and after another order, and when a shell resumes.
An additional order keeps preparation already owed by the existing site
in every prospective prefix's crew work.
Power's wire check begins with the actual batch's first commissioning,
including old units brought forward by that order. It keeps the dated
carry needed by each commissioned part of the final paid order. Limited
crews can leave plants unfinished while protected care progresses; the
physical service tradeoff remains visible. The wider crew/site and
parallel-cap timing defects, and the foreign pace, await SW5–SW7.
