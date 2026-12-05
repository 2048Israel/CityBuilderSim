<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-UX20-C3yP2yon -->
<!-- readiness: provisional -->
## changelog
### {next} — UX20, People, Household money, Services and Government redone — 2026-12-04, ready, see docs/queue/UX20-notes.md
People, Household money, Services and Government are redrawn to the UX19A mockups. People has one head, its alarms with
doors, and six groups. Household money is everyone's month as one matrix of shapes and pay tiers, by what is left over or
by months of cover; a click opens a household's month as a Sankey (`HouseholdFlow`), and the statement now prints its fee
parts, home fuel and parking, so it foots. Health, Education (Overview, Schools, After school; the ladder moves here from
Policy › Wages), Utilities (the water works' power one internal line) and Safety (the forecast of one more station,
`Crime.oneMoreStation`) are new pages. Government's month is a Sankey (`GovernmentFlow`, `BudgetLines`). Each tax shows its
rate, and Spending's lines and the debt are a statement. Output moves to Sectors › The economy, its first tab. The playtest
trace is byte-identical to main's, so no ensemble. BooksPanelCheck, PanelPagesCheck 5-9, 11 and 12, KeptCheck, SankeyCheck,
HouseholdCheck, CrimeCheck and GovernmentViewCheck cover the new pages, and every new check is shown red by mutation.
## queued
| RSV1 | A pay tier's saving (`HouseholdAccounts.getRowSaving`) leaves out the fuel to work, the fares, the homes' fuel and the bays that a household's statement charges; `Game.burialShare()` reads it, so a commuting household counts as able to afford a burial on money it spent. Read `getRowLeftOver` there (a figure change, with its ensemble) | docs/queue/UX20-notes.md, "★ Findings and calls" |
| MKT1 | Drawing a page prices the debt market (`Game.rolloverPlan()` -> `quoteTBill()` -> `priceTheDebtMarket()`), so a draw changes the model and a page's figures depend on the order it reads them in (UX20's Finances hub, 9.66% then 9.71% in one month). Price the market at the month's end, in `Game.nextMonth()` and its `SimulationEngine` twin, so a page only reads | docs/queue/UX20-notes.md, "★ Findings and calls" |
| TXR1 | Government › Revenue shows no rate for the fuel duty, the port dues, the capital gains tax and the dividend tax, because `TaxPolicy` has no getter for them; add the getters and print each rate in its row as the other taxes do | docs/queue/UX20-notes.md, "★ Findings and calls" |
| NZF1 | Real Estate's Investors statement printed "$0.00000000000000048", cut short, once (BooksPanelCheck section 6 run alone): a near-zero figure formatted in full. Find the line and its formatter, and print it as $0 | docs/queue/UX20-notes.md, "★ Findings and calls" |
| BSK1 | A share of a basket under one prints with its leading zero cut, and nothing at all as "got .00 of a basket" (`PolicyScreen.basketShare`): the young town's orphans alarm reads "2 orphans, fed .00 of a basket". Say "no basket" for nothing and keep the zero (or say it in words) for a share. | docs/queue/UX20-notes.md, "★ Findings and calls" |
