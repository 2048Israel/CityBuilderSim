# UX23 - Policy, History, Rankings, the city, Alerts, Construction, the map card and the opening redone: notes

The rest of UX23 (docs/queue/UX23.md, all of it but section 7's chart, which shipped as UX23-C at 0.9.268), built
on batch/UX23 from origin/main 30f6d8a1c (0.9.274). Interface only, apart from the brief's PromisesFlow (a pure model
of what a screen draws) and read-only getters; no save change.

## Where it stands (kept current; a resumed session reads this first)

- Slice 1 (d5ca3802e): PromisesFlow + PromisesFlowCheck (44 OK on five fixtures), SalesTaxLedger.totalRefunded /
  totalPaidIn, DecisionLog.latest(n), Icons.ofTax, research.json's E-fertiliser line without "Q11".
- Next: Policy's hub and its five areas (the bench and PolicyPagesCheck), then Taxes, Wages and Credit; Promises,
  Research and the opening; History and Rankings; Construction; the city and Alerts; the map card (after UX22 lands:
  it changes MapCards, MapLit, UserInterface, Pieces, KeptCheck, and brings PageDock and CentralDials).

## The calls (★ a design choice)

- What a payslip loses is `TaxPolicy.payslipShare(null)` (the wage tax and the three premiums, 0.7.36): already one
  getter, so none added; the mail chip's count is `Inbox.unreadLetters()` (UX3): already there.
- ★ PromisesFlow's Students promise is the schools' staff and buildings plus the students' grants (PolicyPreview.Promises
  counts the grants a students' cost): a second treasury band, so the head is what the six promises cost.
- ★ A source that raised more than its promise cost (tuition against a school cost of $0, a premium past the pensions)
  pays the promise's cost; the rest is `pastCost()`, the treasury's revenue, named and not drawn.
- research.json's E10 "requires" text keeps "(a new good, Q16)": no screen prints `requires` (ResearchCheck alone reads it).
