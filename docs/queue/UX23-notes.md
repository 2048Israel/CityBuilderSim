# UX23 - Policy, History, Rankings, the city, Alerts, Construction, the map card and the opening redone: notes

The rest of UX23 (docs/queue/UX23.md, all of it but section 7's chart, which shipped as UX23-C at 0.9.268), built
on batch/UX23 from origin/main 30f6d8a1c (0.9.274). Interface only, apart from the brief's PromisesFlow (a pure model
of what a screen draws) and read-only getters; no save change.

## Where it stands (kept current; a resumed session reads this first)

- Slice 1 (d5ca3802e): PromisesFlow + PromisesFlowCheck (44 OK on five fixtures), SalesTaxLedger.totalRefunded /
  totalPaidIn, DecisionLog.latest(n), Icons.ofTax, research.json's E-fertiliser line without "Q11".
- Slice 2 (83ccca95e): the hub (needs(), tiles(), the latest three decisions; HistoryScreen.openAtMonth), five areas, homeOf. Slice 3
  (9b3c9eff8): PolicyPagesCheck + ui.PolicyBench (doors, fit, hub). Slice 4 (a52584c0f, in progress): Frame.policyPanel(),
  Taxes one page, Who pays a sub-page; left: a Who pays row press lands on the hub, the hub overflows the panel by 73 px,
  section 4 not yet green, PolicyCheck not run, KeptBench still names the old tax pages.
- Slice 4b (990dabe2c): Taxes finished, the hub in the panel. Slice 5 (8a2ea35cf): Wages and Credit; the ladder an old door
  (wide) until UX20. Slice 6 (d79fa7ba5): Promises (by whom, The money as PromisesFlow's Sankey); PolicyPagesCheck 863
  assertions, the only reds Money › The policy rate's words over words (main's drawing, a page that leaves with UX22).
- Next: Research and the opening; History and Rankings; Construction; the city and Alerts; the map card (after UX22 lands:
  it changes MapCards, MapLit, UserInterface, Pieces, KeptCheck, and brings PageDock and CentralDials).

## The calls (â a design choice)

- What a payslip loses is `TaxPolicy.payslipShare(null)` (the wage tax and the three premiums, 0.7.36): already one
  getter, so none added; the mail chip's count is `Inbox.unreadLetters()` (UX3): already there.
- â PromisesFlow's Students promise is the schools' staff and buildings plus the students' grants (PolicyPreview.Promises
  counts the grants a students' cost): a second treasury band, so the head is what the six promises cost.
- â A source that raised more than its promise cost (tuition against a school cost of $0, a premium past the pensions)
  pays the promise's cost; the rest is `pastCost()`, the treasury's revenue, named and not drawn.
- research.json's E10 "requires" text keeps "(a new good, Q16)": no screen prints `requires` (ResearchCheck alone reads it).
- â Policy goes into the panel through `Frame.policyPanel()`, a predicate beside Finances' `borrowing()` in
  `narrowPage()`, not through `Frame.NARROW`: the old doors' pages (Money until UX22 lands, Zoning until UX21) stay
  wide and unchanged, as today, since they have no narrow form and are leaving.
- â Who pays is a sub-page of Taxes (Policy âº Taxes âº Who pays) built as one Node; it docks beside the panel once
  UX22's PageDock is on main.
- â The research row of "what needs a decision" is red when something is in reach and nobody works at it, amber
  (the quiet line) when nothing is: a young town would otherwise open on a red row it cannot answer.
