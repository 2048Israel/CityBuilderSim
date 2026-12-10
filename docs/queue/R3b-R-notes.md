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

## For the manual

Business Services keeps the remaining stake for its labs' unfinished research
beside its operating cushion before it buys back shares. This is derived
from the labs and current research opportunities, not a new player control.
The spare-money part of its displayed share valuation excludes that same
committed stake.
The protection is checked again whenever a resting buyback bid fills, so
new lab commitments and other spending cannot make an earlier bid spend it.
The Sector and Fund fair-value explanations name the retained stake.
