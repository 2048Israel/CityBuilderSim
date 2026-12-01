# BKH1 — the bank's stance holds across its minimum

Builder: Codex (GPT-6.1-Sol), bus BKH1, branch `batch/BKH1`, starting at
`149f4ad1a` (main 0.9.236). Brief: `docs/queue/BKH1.md`.

## Reality and the proposed rule

[12 U.S.C. 1831o(e)(2)](https://uscode.house.gov/us/usc/119-118/t12/s1831o/)
requires an undercapitalized bank to submit a capital restoration plan.
[12 CFR 324.404(a), (g), (h)(1)(ii)](https://www.ecfr.gov/current/title-12/chapter-III/subchapter-B/part-324/subpart-H/section-324.404)
gives the plan a continuing life: revised capital calculations do not by themselves
require another plan; the approved plan remains in force pending an approved
amendment; its controlling companies' guarantee expires after the supervisor
finds four consecutive calendar quarters of adequate capital.
[12 CFR 324.405(a)(2)](https://www.ecfr.gov/current/title-12/chapter-III/subchapter-B/part-324/subpart-H/section-324.405)
applies the undercapitalization restrictions immediately upon notice.

★ The intended game counterpart is a restoration hold, entered on the first
under-minimum close, released after twelve consecutive adequate monthly closes.
This is an explicit monthly abstraction of the guarantee's four-quarter period,
not a claim that the regulation freezes the published statutory capital category.
Equity and both capital requirements remain unsmoothed. A renewed shortfall
resets the adequate-month count; screen and preview reads never advance it.

## Source and reproduction

The initial source matches the brief's cause: `payoutStance()` computes a fresh
classification at every read, rather than being struck once per month.
`wantsPreferred()` independently repeats the raw minimum comparison. The current
source has no `payoutShareOfProfit()`; its payout reader is `dividendDue()`, which
uses room over the live target directly. `PolicyPreview.realDepositAt()` reads
the bank's pure deposit-rate preview and has no capital-stance write.

The BKH1-trace helper reproduced main before any model edit: equity 79.2 / 80.8
against minimum 80 and target 105 alternates `UNDER_MINIMUM` / `REBUILDING`,
and `wantsPreferred()` true / false, on twelve closes. It gives twelve stance
changes against the required one. The committed `BankStanceCheck` fixture uses
the same relative crossings at a larger scale. Its initial run on the unchanged
model fails both hold assertions, exit 4 from batch-check (harness exit 1,
two failed assertions); preserved log `target/BKH1-red-main-suite.txt`.

The helper's source trace confirms that BPM1's later world-paper purchases
are equity-neutral purchases at cost. Provisions, window costs, desk marks,
preferred settlement and household-paper sales precede the existing late
resolution boundary. The Danzik founding replay completed on starting main,
through m2262:

| month | equity | minimum | target | stance / pending |
|---|---:|---:|---:|---|
| 2255 | 397776.629466 | 231322.629152 | 477102.922627 | REBUILDING / false |
| 2256 | 399203.168130 | 234656.785532 | 483979.620160 | REBUILDING / false |
| 2259 | 403763.912827 | 232828.451881 | 480208.682005 | REBUILDING / false |
| 2260 | 414515.757401 | 237617.988797 | 490087.101895 | REBUILDING / false |

The exact historical months do not reproduce on this current main path. The
probe uses `probeTodayCity`, going-rate minimum wage, `probePlay(CITY_MONTHS)`
(which returns m605), then native presses. It does not replay KeptCheck's
intervening mutations. The source cause and synthetic crossing do reproduce;
the full KeptCheck run is still required. Since UX3, the under-minimum action
card has already moved into Alerts, leaving the capital offer as the bank page's
conditional card. BKH1 does not restore that removed card. Probe artifacts:
`../codex-BKH1-trace/target/bkh1-trace/`, main `149f4ad1a`, exit 0.

## What is being built and the calls taken

★ The named strike is **FINAL BANK CAPITAL DECISION**, after the existing late
resolution, hot-money flows, world-paper purchases and final funding settlement,
immediately before the money audit. Only the bank's distributions move to that
boundary; the other companies' dividends retain their phase. Its cash movement
is settled again before the audit. This lets the bank's payout and the final
screen read one decision which includes all losses and minimum changes. The
bank's already filed dividend ring is amended in place, without adding a second
month. Existing raw solvency/rescue and live capital headroom checks remain.

★ Equity-neutral is not capital-neutral. The helper verified the final review's
late threshold path: hot deposits add cash and a matching liability, increasing
exposure; world-paper purchases can increase gross assets and capital required
despite carrying the premium at cost since BPM1. Therefore the final strike
must follow these flows, not merely follow the late resolution pair. Neither
funding-settlement method changes the commercial bank's assets or equity;
settling the bank payout afterward keeps all its funding inside the audit.

★ The completed-month credit/advice caches must publish the same decision.
`BusinessDebtManager.projectLoanRoom()` otherwise retains its opening
`keepGoingOnly`, and a zero project allowance survives even when the held plan
releases. A narrow final/load refresh updates growth, the held restriction and
the remaining project allowance. It retains lending/refusal evidence, settled
amounts, the spending baseline and `principalAtRule`; the opening insurance
measure stays paired with that principal basis. The allowance includes already
charged spending against its unchanged baseline, so no lending flow is erased
or counted twice. Household capital ceilings receive the same closed decision.
No preview or advice reader performs this refresh.

★ One restoration spell makes one offer, including when declined or accepted.
This brief's explicit requirement replaces the old quarterly retry. Its issue
funds the full room to target, at least the existing minimum issue. The old TARP
program's 3% ceiling is removed: retaining it would leave a deep shortfall needing
successive inadequate offers. The program's dividend and warrant terms remain.
This follows the restoration plan's adequate-capital objective, rather than
treating the TARP program's purchase budget as a bank capital law.

★ The complete issue also covers the leverage requirement on its own cash:
`equity + issue >= leverageTarget × (exposure + issue)`. Cash is an asset in
`totalAssets()` / `exposure()`, so merely quoting the pre-issue target less
equity would still leave a leverage-bound bank short. The offer takes the
larger risk-side and leverage-side requirement. The available capital dials
keep the leverage target below one; no requirement or conservation tolerance
is reduced.

The held enum, consecutive adequate closes, struck month and whether the plan
has offered are appended to the existing saved capital record. An old record
keeps all its existing rings and initializes the missing decision only after
the load's final books/deposits restoration, including a warm load. No format
bump: the old record is incomplete in these newly introduced fields, and none
of its old fields changes meaning or offset.

★ Legacy initialization also ends an inherited pending offer when the old
save's own equity initializes a released stance. That keeps the loaded offer
and stance coherent before any press. A new-format record is left untouched;
the full save/byte law remains. The legacy full-loader proof now asserts that
there is no pending offer immediately after that adequate load.

## Checks

- Initial `./batch-check.sh --fast`: compile OK, maps regenerated with no diff,
  Stale zero firm findings, tree zero changed. Log: `target/BKH1-fast-initial.txt`.
- Every local JVM start, including Where lookups, is guarded by an immediately
  preceding committed-memory reading below 85%; process IDs are captured.
- The first model check names `BankStanceCheck FundCheck SaveFileCheck
  ReadPathCheck PolicyPreviewCheck`: the new stance proof, read purity and policy
  preview pass; FundCheck and SaveFileCheck expose fixtures which mutate capital
  after their closed-month decision. SaveFileCheck also finds a real load defect:
  a present new-format, unstruck null decision must not be initialized as if its
  tail were missing. The helper diagnosed the exact field/JSON/byte mismatch;
  the model now distinguishes an absent legacy tail with a transient load flag,
  and preserves a new save's unstruck state. No save assertion is weakened.
- `BKH1-current-fast`: exit 0, compiled checkpoint `8e6a260a4`, zero firm Stale
  findings. Further persistence/native-close proofs and final checks follow.
- BKH1-proof's `SaveFileCheck` passes on `458bc1231`, including a mid-hold full
  Game save resumed cold and warm, full JSON/bytes, every capital bit and money
  pool through release and the next native close, and the legacy-tail load's
  own first month. Existing assertions remain. Logs in the proof worktree's
  `target/proof-second-suite.txt` and `target/SaveFile-proof.log`.
- The same helper's native `BankStanceCheck` proofs pass for late hard marks,
  pending-offer release cancellation, accepted/declined no-repeat spells,
  actual payouts, preferred accrual, preview/advice purity and automatic/button
  failure handling. Its new leverage fixture initially failed its own premise
  because domestic deposits are not a liability in the net cash/book model;
  the final patch correctly uses matching foreign deposits and cash, preserving
  its positive-under-minimum and post-issue-target assertions. That correction
  still needs its named rerun on the final strike boundary.
- Core rerun on `688e5d6dd`: FundCheck, SaveFileCheck, ReadPathCheck and
  PolicyPreviewCheck pass. The only red is the corrected cash-only leverage
  issue's actual post-issue target. BKH1-late-ui's target-only probe found:
  equity 149.08875173555498, assets/cash 10088.338867439268, foreign liability
  9939.250115703713, leverage target .039375, issue 258.310569858026. After the
  issue, equity is 407.3993215935807 against target 407.39932159358096:
  a real shortfall of 2.8421709430404007e-13 (five target ulps), after cash
  addition and liability subtraction. The sizing equation is correct; the
  monetary quote now rounds outward at cash/book precision, funding those
  bits as actual capital. The target and all assertions remain strict.
- The mended short leverage probe on `130bf2b4a` passes the strict target:
  quote 258.31056985803355, actual equity 407.39932159358796 versus target
  407.39932159358125. The harness now also requires the actual minimum with
  no target tolerance.
- BKH1-late-ui's native late-minimum fixture fires the actual hot-money writer:
  arrival 4.58893306543, final equity .0511860951242, minimum without that
  arrival .00339806890069, actual final minimum .139203574817. It enters
  UNDER_MINIMUM and posts its offer with zero common payout in that close.
  Three raw-equity bounds on copies caused the premise; no held-field reset
  or held-enum stopping criterion. This directly covers hot deposits; no
  separate world-paper purchase fixture is claimed.
- The focused section 106 UI proof passes on `130bf2b4a`: the real waiting
  bank page is 726 px and the same saved city's declined copy 543 px. A
  viewport between them (634.5 px) demonstrably overflows with the offer and
  fits without it. Four alternate native raw-minimum crossings retain the
  actual offer title/card, content and scroller above that boundary. The
  full named `BankStanceCheck` passes on `130bf2b4a` plus the helper's proof
  patch. Section 106 also passes in the full `KeptCheck`, including the
  existing page navigation, scroll and reshape laws. The full `KeptCheck`
  finishes with one failed assertion: its later Finances fixture has sold 0
  of its six paper types.
  The exact assertion is already recorded under HT1-H in
  `docs/notes/known-reds.txt`: the native default-cap and Fill-it attempts issue
  nothing in a moved played city. No paper premise or sale check is changed.
  Logs: `../codex-BKH1-late-ui/target/late-KeptCheck.log`,
  `late-BankStanceCheck.log`, `late-final.txt` and `late-final.exit`.
  The wrapper exits 1 because Stale also finds an orphaned `refreshBank`
  javadoc on that older checkpoint; `47eefad9f` already places the new method
  above the original method's complete javadoc. The final `--fast` will verify
  that correction on the integrated source.
- The UI fixture now restores `Currency.writing()` in its final cleanup, even
  when bench release fails. The paper fixture's direct double-valued native
  Fill-it calls bypass that formatter, so this is proper fixture isolation,
  not a claimed paper-sale mend. The helper correctly started no cleanup JVM
  at 85.25% or 86.01% committed memory; the integrated compile must verify it.
- Integrated `BKH1-final-fast` on `86813d470`: exit 0, compile 106 seconds,
  maps regenerated, zero firm Stale findings. This verifies the fixture cleanup
  compiles and the javadoc finding is mended. PID 35552 ended. Memory prevented
  starts at 86.72%, 87.89%, 85.48% and 86.53%; the run began at 84.24%.
- The helper's cleanup verification subsequently finishes: guarded javac PID
  30732 exits 0 (84.488% committed), and focused probe PID 34340 exits 0
  (83.218%). The probe deliberately installs a distinct prior currency, runs
  the actual native viewport fixture, and asserts that exact formatter object
  is restored. All four crossings remain green. Logs in the helper's target:
  `currency-compile.txt`, `viewport-currency.txt`, corresponding `.err` files,
  and `viewport-currency.exit` (0). All owned jobs ended before the next helper
  request.
- Final native baseline on `21f902507`: BankStanceCheck, ReadPathCheck and
  PolicyPreviewCheck pass. FundCheck's BKH1 offer assertions pass; section 10
  has the already recorded HT1-H `a limit posts at its limit` red. SaveFileCheck
  finds 18 pre-press every-field mismatches, all exactly
  `economyManager.businessDebtManager.projectBank`: a bank reference after
  loading versus the untouched founding city's null. Every saved JSON/byte
  comparison and the new hold/legacy/continuation proofs pass. No mutant was
  applied before this baseline diagnosis.

★ `refreshCapitalDecision` now preserves an unopened project budget. It updates
the stance scalars, then rebinds and refreshes the project allowance only when
`projectBank` already exists. `setProjectBudget(Bank)` owns opening that desk;
`restoreMoved` restores flow evidence and never opens it. The previous refresh
unconditionally created a bank reference on load, explaining all 18 mismatches.
This mends the lifecycle rather than excluding a field from the save law. The
full save and native-credit checks must be rerun on the merged model.

`BKH1-merged-fast` on `a169d2102` exits 0: compile 135 seconds, merged indexes
regenerated, zero firm Stale findings (218 soft). PID 23752 ended. It began at
83.892% committed memory; local `java`, `javac` and `mvn` wrappers read committed
memory immediately before each JVM, wait at 85%, and fail on a counter error.
These are scratch-only guards, with no shared tool change. The diagnostic
helper's clean handoff retains the baseline and method extracts at
`../codex-BKH1-mutations/target/bkh1-mutations/`; its baseline command took 878
seconds and started no mutant. PIDs 34392, 37148, 12340 and 35156 all ended.

The mended five-check baseline on `d579452c3` exits 3: BankStanceCheck,
SaveFileCheck, ReadPathCheck and PolicyPreviewCheck pass; FundCheck has only its
existing HT1-H limit-order red (34.3 seconds on the box). All 18 pre-press
reference comparisons are mended with the complete save law intact. The local
compile took 247 seconds including memory holds; the gate box compiled in 16
seconds and returned the suite in 117 seconds. Maps regenerate unchanged,
Stale has zero firm findings, and PID 43508 ends. Logs are preserved at
`target/BKH1-mended-baseline.txt` and `target/BKH1-mended-baseline-checks/`.
The current pick is ALL, 279 harnesses against `883902655`; review names Bank,
TreasuryFund and BankScreen, with the load/capital-record path also requiring
the save review. While the fresh mutation helper is queued, the root runs this
required pick; the helper's heavy JVM lane remains on hold until root sends go.

★ The duration proof also holds equity strictly between minimum and target:
eleven adequate closes retain the plan; the twelfth releases to REBUILDING,
with no dividend. This distinguishes the chosen adequate-capital duration
from a hidden requirement to reach the bank's higher target.

Main's FC3, 0.9.237 (`0f89da9c0`), merged cleanly at `d660ae7d6`; only its
construction sources, harness, generated indexes and publisher records came
in. Final integration checks and the ensemble must use this newer baseline
(or a newer main if one ships).

Main `883902655`, 0.9.238 (UX4, UX8, FAR1, KT4, KT3), is merged next on the
orchestrator's instruction. Source conflicts retain the held restoration rule
and adopt UX8's `cityK` log door and `ui/Money` page formatters. The old issue-cap
paragraph stays removed; the restoration-duration alert remains. No incoming
dividend-transfer change conflicts with the extracted holder transfer. Generated
index conflicts temporarily retain this branch's copies; they must be regenerated
from the merged source at the next guarded `--fast`. The active mutation helper
continues its controlled experiment on `21f902507` (0.9.237); final integration
checks and paired traces use the newer main.

The helper's first native under-minimum fixture did not cause its premise:
ordinary running costs exceeded half the young bank's small minimum. The final
fixture bounds pre-close cash on fresh copies of one snapshot, using only raw
positive-under-minimum equity as the stopping condition. The real late desk
mark writer, early healthy-capital premise and every final assertion remain.
This follows the existing FundCheck's `startThatLeavesUnder` fixture pattern.

Own diff review caught a phase requirement: the preferred dividend still accrues
before anniversary redemption at the original dividend phase. Only its cash
settlement waits for the final stance. The accrual and settlement now have
separate methods; the standalone monthly payment API still does both.

The FundCheck market-mix fixture still causes equity between the actual minimum
and target and asserts no ordinary payout. Its old exact enum assertion was
incomplete: under the new sourced law a prior restoration plan can still be in
force there. The separate stance harness asserts that additional restriction.
Its save fixture now causes the under-minimum condition before a native close,
instead of changing equity after a decision had already been struck. The cash
for its preferred purchase covers the model's actual quote; the purchase and
all saved funds, shares, arrears and flow assertions remain.

## Immediate provisional handoff, 2026-11-30

The orchestrator's urgent bus instruction `20261130-201827-341-orchestrator-918c`
says that an ALL pick is checked by the box dry run, orders the waiting pick
stopped, and requests `BKH1 mends at` now before the Codex week ends. This
supersedes the earlier instruction to finish `--pick` before mends. The guarded
ALL-279 run compiled successfully (257 seconds), then waited for either a box
slot or laptop memory. It had just selected the laptop at 82% when the stop
arrived. Its own captured PID 42288 and descendants 10100, 34424 and 31868 were
ended by `/PID 42288 /T`; no other process tree was ended. This run is incomplete,
not a passing full suite. Log: `target/BKH1-final-pick.txt`.

The two guarded fast checks and the final five-check baseline above are the
completed verification. **The independent mutation suite, paired default/1900
stance-month traces, and current full KeptCheck/LongPlaytest remain unfinished.**
The original synthetic main fixture is red and the earlier full section 106 is
green; neither is claimed as the missing mutation evidence. The fresh helper
never started before this handoff; stop requests were sent for the queued
`BKH1-mutations2` and any residual diagnostic-helper resume. No owned JVM job
remains. Review, the 80-run ensemble and the dry run have not run or received
their go. The provisional ship marker remains until that process is complete.

## For the manual

The bank's capital restoration status is a monthly decision. A temporary rise
above minimum does not end its plan; twelve consecutive adequate monthly closes
do. The bank's actual equity and minimum remain visible separately. The plan
makes one capital offer, sufficient for the bank's target including the added
cash exposure. Accepting or declining it makes no second offer in that spell;
release ends any unanswered offer. Preferred dividends still accrue during the
hold, while cash dividends and redemption wait for release.

## Left for Jerus

Nothing so far. BKH1 builds no queued sibling or manual changes.
