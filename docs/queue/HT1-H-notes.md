# HT1-H — Harness fixtures that cause their condition

Harness-only batch, started 2026-11-30 on `batch/HT1-H` from
`149f4ad1aa839978dcab903b60dc00f9b4eadc6b` (origin/main).
The worktree is `codex-HT1-H`; the launch brief's `cl-HT1-H` path is stale.
No model, save format or version change is authorized. The default playtest's
trace is unchanged by construction. Publication is untagged (`--no-tag`).

## Scope and calls

- ★ Cause each premise with deterministic inputs, starting with the cheapest
  harness. Keep each existing law, threshold, conservation and save comparison.
  A missing premise must fail; it cannot become an Observation or an early pass.
- ★ Reproduce the original fixture before editing; record the source commit,
  phase/month and figures. For each completed harness retain a mutation that
  makes its guarded law red, with all temporary model edits restored.
- ★ Delegate diagnosis and source tracing to one foreground helper at a time,
  as the launch brief permits. The builder keeps decisions, diff review,
  records and commits. Helpers cannot commit or weaken assertions.
- ★ Real model defects are queued separately, without a model mend here.
  FC3's TownGridCheck, HO1's CreditCrunchCheck, and MKR2/DK1's old-label
  rows remain with their builders and are not repaired by this batch.
- ★ Stop taking new harnesses at 2026-12-01 09:00 local machine time.
  Any unfinished rows transfer by the ship file to a checked-unused HT1-H2
  queue row before the UI queue section. Never edit QUEUE.md directly.
- Memory is read immediately before every JVM, including Where. Above 85%
  committed, no new local JVM starts. Named checks use batch-check.sh's box
  selection, own processes only, scratch saves and the main Earth/world files.

The initial registry has 59 HT1-H rows. Retirement/reassignment happens through
the ship file and `tools/known-reds.sh`, not a direct registry edit.

## Completed harnesses

### FundCheck — complete

The untouched full harness fails only `a limit posts at its limit`. A
target-only, state-preserving full observer confirms the cause: at month 74
Retail has 4530.6282870249215 issued shares, zero fund holdings, fair value
2.8234961836206672e-11, `atFloor=true`, and real cap room
453.0628287024922. At month 76 the actual named limit is
2.5470786649490234e-11; its S:Retail ticket lapses with zero units because
“the company was worth nothing”. The split unit stays 1. This differs from
FS13H's older at-cap figures; the current defect is the uncaused live issuer,
not missing room on this path. Evidence: `target/ht1-h/original-observer.log`
(exit 1), `original-focus.log` (exit 1), and the original named check (exit 4).

★ Use a fresh scratch city with a declared opening issuer endowment, then
native listing, fund pay-in and settled trades. Opening state is established
before the tested interval; holdings cannot be silently discarded. Cause
live paper and available ownership room before both hand phases, and cause
a separate at-cap rejection through a native world-to-fund acquisition.
Keep the existing played-city money/tax/draw checks intact. This is routine
fixture construction under FS1's state-first order, not a premise waiver.
The initial scratch attempt had no household seller and correctly failed its
cap premise. The final setup instead issues through `Equity.offer`, credits
its actual proceeds without replacing existing cash, and proves real world
ownership. Withdrawing only the fresh fixture's opening book cancels orders,
not assets; the purchases then assert actual fund cash, world holdings and
ledger cost. The original fair-price check now also requires a matching bid,
so an empty book cannot satisfy its `allMatch` comparison.
The real-model focused confirmation passes. A target-only shadow Exchange
mutation ignores the hand ticket's named limit and posts at fair value;
`a limit posts at its limit` then fails, as does the new exact-limit ledger
control (exit 1, two failures). The mutant lives only under target, never in
tracked model source or the normal compiled classes. Evidence:
`target/ht1-h/mutant-limit.log`.
Final native check: exit 0, 345 labelled assertions; laptop compile 142 seconds,
then gate-box compile 10 seconds and one harness passed (30-second round trip).
Generated maps and Stale 0 firm / 218 soft pass. Full green evidence is kept at
`target/ht1-h/final-native.log`, `final-FundCheck.log`, `final-suite.txt`, and
`final-stale.txt`. All owned jobs ended. The control really purchases 5000
shares to reach the ownership cap. The one FundCheck known-red row is mended
and will retire at ship; no other registry row is retired by this change.

### PlanCheck — complete

Untouched section 15b (`movingOff`) reproduces the strict-comparison red:
74 crossed boxes, 74 retained by near placement and 74 by first fit; one
failure, exit 1. Evidence: `target/ht1-h/plan/baseline.txt`. The original
`pick(types, 4)` now chooses a 2×2 catalogue home, so its geometry no longer
forces the intended choice. PlanCheck was byte-identical to launch main;
the unrelated FundCheck commit is `926d5f644`.
★ Raise only that fixture's minimum home footprint to nine plots: the actual
3×3 catalogue home spans cells 36 and 35. The same 400 houses, 35 shops and
60 departures then leave an early hole and crossed homes in a later cell.
The unchanged strict comparison reads 51 crossed, 51 retained near and 25
retained first-fit. Every count, placement, overflow and run-standing law
stays. This is a geometry input, not a relaxed bound or a played-city search.
The repaired whole section passes. A target-only DistrictPlan mutation
disables `movePrefer`, making that same existing strict comparison fail at
25 versus 25 (exit 1, exactly one failure). Real model source is unchanged.
`--fast` exits 0 (compile 133 seconds, maps, Stale 0 firm). The named
PlanCheck call runs PowerPlanCheck and PlanCheck locally because FC3 holds
the box: two harnesses in 336 seconds, PlanCheck 152 seconds. Its exit 3 is
only the existing PW2-B crescent red; the full repaired comparison passes
at 51 versus 25. Full logs are preserved in
`target/ht1-h/plan/named-checks/` and `target/ht1-h/plan/named.txt`.
All owned jobs ended. The one HT1-H PlanCheck row retires at ship; PW2-B,
PX2 and every other PlanCheck exemption remain untouched.

## Checks and integration

Initial tree clean; branch and origin/main both at the launch commit above.
`tools/batch-id.sh HT1-H` accepts the unmerged batch.
Initial `batch-check.sh --fast`: exit 0, compile 150 seconds, generated maps,
Stale 0 firm / 218 soft. An initial invocation could not compile with an unset
JAVA_HOME; the target-only wrapper selects installed JDK 21 and Maven. It also
names the required main data files, records launched PIDs and checks committed
memory immediately before each local Java/Maven launch. A reading above 85%
held further JVM starts; it did not stop the already admitted compiler.
The first working-tree pick (FundCheck only) names AuctionCheck, BankCheck,
ExchangeCheck, FundCheck, FundLedgerCheck, SaveFileCheck and TimingCheck.
Its review floor says no money, saves or threading changed. The launch brief
still requires a stranger's review at the final mends handoff.

## For the manual

No gameplay or player-facing change; no manual update.
