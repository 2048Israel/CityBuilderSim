# SW3 with SW4 — first works at their opening, and the site clock

Builder: Codex (GPT-6.1-Sol), branch `batch/SW3`, initially main
`0b0ed123e` (0.9.245). Both queue rows are the requirement; SW4 lands first
in its own commit. Work in progress; evidence and final checks follow below.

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
in their quoted month. All earlier floor checks passed. This is being
traced by the helper before changing the assertion or the model; its kept
run is `target/sw3/final-ConstructionControlCheck/` (gate box, local compile
130 s, box compile 13 s). No conservation or save assertion was changed.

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

## For the manual

The first works' 30% threshold is evaluated at their quoted opening, using
recent population growth and the housing standing or on site as its bound.
A shrinking town or one with fewer than two observations gets no trend
uplift. The player's reserve margin and the advice's extra planning months
do not lower that threshold. The site clock respects a building's build
time before and after another order, and when a shell resumes.
