<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-BPM1-ROFVrqxv -->
<!-- readiness: provisional -->
## changelog
### {next} — BPM1, the bank's purchased bond premiums carried — 2026-11-29, ready, see docs/queue/BPM1-notes.md
The bank now carries a premium it pays for the city's paper at cost and earns it off over the paper's life by the interest method,
to the first call on a callable line, as a real bank's book at amortised cost does (the OCC's Bank Accounting Advisory Series, 1A
questions 16 and 17). Main floored the bank's own discount at nothing and lost the premium to its equity the month it bought, at
the auction's settle and at the desks, the channel of ASH2's extra falling-rate failures. Its discounts move from straight-line to
the interest method with it. The desks buy at cost; a sale to the central bank or a buyback books its real gain or loss against
what the bank carried, each line's own whole. The Bank tab's balance sheet draws a net premium as the
tick at the net of what the bank owes, where the sheet nets it. No new saved field; old saves load as they were. BondPremiumCheck proves each path on a fixture of its own
and replays CBK3's ZERO_HOT seed 4; BankCheck, HoldersCheck and CentralBankCheck are restated to the real law. The central bank's
amortised cost is queued (CBAC1). The 80-run ensemble on 0.9.226 fails F1 and ships by name (the orchestrator,
2026-11-29): in two cities not on the baseline (seed 4 at m286, ZERO_HOT seed 3 at m213) the month's last reprice, of the dollar debt,
left the bank's window over its collateral cap by 0.0038 and 0.136. That is main's order of the month, which WM1, widened, is to
mend next; whether BPM1 makes it commoner over all seeds was not counted. M1 passes, and bank failures are 146 for 318.
## queued
| CBAC1 | The central bank's paper at amortised cost: its purchase premiums and discounts amortised into its profit by the interest method, not marked at purchase (BPM1's call 4) | docs/queue/BPM1-notes.md |
