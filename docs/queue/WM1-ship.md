<!-- readiness: provisional -->
## changelog
### {next} — WM1, the window's margin call is judged when it can be made — 2026-11-29, ready, see docs/queue/WM1-notes.md
The playtest's audit read the bank's window against its collateral at the month's end, after the month's reprices, so a window lent inside
its cap read as lent past it: a peg's break (ASH4, and the baseline's ZERO_HOT seed 15), the foreign debt's revaluation (BPM1's seed 4 at
m286 and ZERO_HOT seed 3 at m213; ASH4-A's m2366, which was the weaker D$ and not the rate's rise). It is now judged against the cap its
settle read, and the margin call at the next month's first settle, which must take the shortfall or leave it owed to the cent
(`LongPlaytest.WindowWatch`, read through `CentralBank.windowProbeForTest`, null in a game). A window lent past its own settle's cap, a call
never made or put off with the reserves there, principal written off, and anything lent outside a settle past the collateral of its moment
are each a finding; main's reading missed most of these. BankRulesCheck 3f to 3h prove it on fixtures for the peg's break, the dollar debt, a
rate rise and reserves short, and twenty-four mutations are red. The trace does not move: the 80-run ensemble passes hard 10 of 10 with F1 at 0 of 80
(0.9.228's 2 were this line), and its CSVs equal 0.9.228's in every column but the findings'. The same-month call is queued (WM2).
## queued
| WM2 | The same-month margin call: a third settle after the month's last reprice (`checkForeignSolvency()` in `Game.nextMonth`) and the audit struck again, so the call is made the month the collateral falls; moves the trace | docs/queue/WM1-notes.md |
