# LQ2 with RB2 and OP2

Builder: Codex (GPT-6.1-Sol), branch `batch/LQ2`, initially main
`0b0ed123e` (0.9.245), 2026-12-01.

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
- No save fields or money-audit laws change. Old-save continuation is owed.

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
fixture; diagnosis is delegated, not attributed to RB2.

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

The full default trace comparison against the preserved main control is
the next check, before either economic model change is compiled. OP2 is a
local checkpoint, not a readiness declaration.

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
to exhaust exactly the original paid pool. No conservation/save check changed.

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
became `int completed = g.simulateMonths(1)`). ★ Use the existing primaryCreated
and monthObserved hooks, retaining the last advanced month across reloads and
excluding auxiliary cities/refused steps. LuxuryProbe and report.py are unchanged.
`bash -n` passes. Supporting script count: 25 added / 20 removed lines.

An untouched main save was copied from this run's own TempDirs directory,
never the player's saves: month 384, format 67, with history and map. The data
JSON's SHA-256 is
`7262b17b8f4935201568ff4dc2d8a1897ada89e9bbcf2d97336ac530a72ab728`.
The kept scratch fixture is `target/LQ2-oldsave/`; it will be loaded into
another GameFiles.scratch directory at slot 0 and played twelve months.

## For the manual

Luxury Retail's displayed ceiling is 2.5 times landed cost. The planner's
settled price is about 1.89 times; the Boutique serves 13 pieces a month and
the Department Store 149, with three months' stock each. The fund's preview
and withdrawal exclude last month's carried withdrawal from this month's
base. Student loans remain available from founding.
