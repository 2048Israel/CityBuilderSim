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

## For the manual

Business Services keeps the remaining stake for its labs' unfinished research
beside its operating cushion before it buys back shares. This is derived
from the labs and current research opportunities, not a new player control.
