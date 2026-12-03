<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-UX16-hBmf1Qzo -->
<!-- readiness: provisional -->
## changelog
### {next} — UX16, buying on credit: how the gap is paid, and for how long — 2026-12-03, ready, see docs/queue/UX16-notes.md
Every "on credit" button opens a funding page. On Build and in the land office it now offers three ways
to pay the gap: a bond of 5, 10, 20 or 30 years, a bill of 3, 6 or 12 months, each with a term dropdown,
and the overdraft (the central bank's advances at the policy rate, within the ceiling's room). Each
card shows its rate and what it costs a month. Below the cards, "only what the cash covers" builds or
buys what the treasury pays outright, and "More ways to borrow" opens UX15's Borrow page with the gap
filled in. One model, GapFunding, quotes and books every way through Game's own doors. The pages open
at today's terms (the 20-year bond and the 6-month bill), to the bit, and nothing is saved. The playtest
trace is byte-identical, so no ensemble is owed. GapFundingCheck and FundingPageCheck prove each way
books what it quoted; 18 of 19 mutations go red.
