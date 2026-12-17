<!-- readiness: provisional -->
<!-- MKT1 completes SPD1. Remove the SPD1 row at merge. -->
<!-- scope     simulation - AuctionTally.java, AutoBuilder.java, Bank.java, +91 more: the whole suite at the gate -->
## changelog
### {next} — MKT1, the city's borrowing rate at month end — 2026-12-17, ready, see docs/queue/MKT1-notes.md
The city prices its debt after settlement. Reading a quote leaves
the rate alone. The preview shows the rate and rating after the sale.
In the default playtest the month 78 overdraft raised the rate from
5.9907% to 6.0657%. Reloading keeps fares and deductions already
collected. Cutting wage tax to zero still settles the last levy.
Currency reform converts earlier bills, grants and investment
decisions. Small prices stay visible. Payment checks, loan minimums
and money controls follow the new unit. A rollover that raises
nothing books no new debt. A partial buyback leaves the balance
owing. Saves now need format 69 to keep the full receipts. Older
files stay untouched. The refusal names the build that opens them.

## cost
One closing calculation replaces repeated pricing in previews.
The loader reuses the validated city. SaveFileCheck compares
115 policy changes through settlement. DenominationCheck tests
five issues, a short rollover, partial retirement and small
payments before and after reform. FundLedgerCheck trades a small
bond. MoneyWordsCheck parses the sources once and tests bad
examples separately. It also checks orders, dials and receipts.
No new harness or timing allowance.

## pending

## queued

## known-reds
