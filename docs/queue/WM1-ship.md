<!-- readiness: provisional -->
## changelog
### {next} — WM1, the window's margin call is judged when it can be made — 2026-11-29, ready, see docs/queue/WM1-notes.md
The playtest's audit read the bank's window against its collateral at the month's end, after the month's reprices, so a window lent inside
its cap read as lent past it: a peg's break (ASH4, and the baseline's ZERO_HOT seed 15), the foreign debt's revaluation (BPM1's seed 4 at
m286 and ZERO_HOT seed 3 at m213; ASH4-A's m2366, which was the weaker D$ and not the rate's rise). It is now judged against the cap its
settle read, and the margin call at the next month's first settle, which must take the shortfall or leave it owed to the cent
(`LongPlaytest.WindowWatch`, read through `CentralBank.windowProbeForTest`, null in a game). A window lent past its own settle's cap, a call
never made or put off with the reserves there, and principal written off are each a finding; main's reading missed the last three and
a window lent past a cap that rose after. BankRulesCheck 3f to 3h prove it on fixtures for the peg's break, the dollar debt, a rate
rise and reserves short, and ten mutations are red. The trace does not move: the seed-3 and seed-4 replays of 0.9.227's ensemble
equal its own in every other column, and the F1 finding is gone from each. No ensemble was owed. The same-month call is queued (WM2).
## queued
| WM2 | The same-month margin call: a third settle after the month's last reprice (Game.java 15312) and the audit struck again, so the call is made the month the collateral falls; moves the trace | docs/queue/WM1-notes.md |
