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
The helper is tracing this against current main before a fixture decision.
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

`sh tools/pick.sh origin/main HEAD` at checkpoint `e5722ae32` picks ALL
319 harnesses (Game has 271 readers), so `--pick` is not run. Its automatic
review line says not needed, but ★ this batch requires the stranger's money
review explicitly: it changes Exchange valuation and buyback cash, as the
brief and contract require. The review request will name that scope.

## For the manual

Business Services keeps the remaining stake for its labs' unfinished research
beside its operating cushion before it buys back shares. This is derived
from the labs and current research opportunities, not a new player control.
