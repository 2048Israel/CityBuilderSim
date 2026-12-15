<!-- readiness: provisional -->
<!-- MKT1 completes SPD1. Remove the SPD1 row at merge. -->
<!-- scope     simulation - AuctionTally.java, AutoBuilder.java, Bank.java, +67 more: the whole suite at the gate -->
## changelog
### {next} — MKT1, the city's borrowing rate at month end — 2026-12-15, ready, see docs/queue/MKT1-notes.md
The city prices its debt after settlement. Reading a quote leaves
the rate alone. The preview shows the rate and rating after the sale.
In the default playtest the month 78 overdraft raised the rate from
5.9907% to 6.0657%. Reloading keeps fares and deductions already
collected. Cutting wage tax to zero still settles the last levy.
Currency reform converts earlier bills, grants and investment
decisions. Small prices stay visible. Payment checks, loan minimums
and money controls follow the new unit. Buying back part of a bond
keeps the balance owing. Format 68 omitted the fare charged and
the receipt. Saves now need format 69. Older files stay untouched.
The refusal names the build that can open them.

## cost
One closing calculation replaces repeated pricing in previews.
The loader reuses the validated city. SaveFileCheck compares
115 policy changes through settlement. DenominationCheck adds
a rollover, small purchases, a partial retirement and a basket
reload. FundLedgerCheck trades a small bond. MoneyWordsCheck
parses the sources once and tests bad examples separately.
It exercises orders, dials and payments through the last reform.
No new harness or timing allowance.

## pending

## queued

## known-reds
