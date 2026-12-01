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

## For the manual

The first works' 30% threshold is evaluated at their quoted opening, using
the town's recent demand growth. The site clock respects a building's build
time before and after another order, and when a shell resumes.
