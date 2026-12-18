<!-- readiness: provisional -->
## changelog
### {next} — LST1, sale listings in a long city — 2026-12-18, ready, see docs/queue/LST1-notes.md
The housing market now looks up each class's asking prices in order.
Once a buyer has found the cheapest offers it can finance up to the
existing limit, it can skip the rest. Each seller keeps the same
prices, debts and place in line. In a city with 16,000 people and
114,000 unsold rows, the month fell from 192 to 108 ms of CPU time.
Sales and prices matched throughout the replay. All eight files of
the default playtest trace were byte-identical. The same checks now
count prices tested, check which offer wins a tie and verify loan
balances after partial sales. A partial sale also releases the
records used to settle it.
## pending
## queued
## known-reds
