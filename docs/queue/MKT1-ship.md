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
rise: 1.71 yardsticks
content: 2.14 yardsticks
Timing Game.reconcileMap on both trees in months 2000–2399 gave 5.76% of model CPU on main and 20.39% on MKT1. At matched gate costs that is 0.71 and 2.85 yardsticks. Railway siding requests rose from 4,543 to 8,518. The rest of the month fell by 0.43 yardsticks.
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
