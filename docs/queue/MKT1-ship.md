<!-- readiness: provisional -->
<!-- MKT1 completes SPD1. Remove the SPD1 row at merge. -->
<!-- scope     simulation - AuctionTally.java, AutoBuilder.java, Bank.java, +50 more: the whole suite at the gate -->
## changelog
### {next} — MKT1, the city's borrowing rate at month end — 2026-12-15, ready, see docs/queue/MKT1-notes.md
The city prices its debt after settlement. Reading a quote leaves
the rate alone. The preview shows the rate and credit rating after
the sale. In the default playtest, the month 78 overdraft raised
the rate from 5.9907% to 6.0657%. Reloading keeps fares and payroll
deductions already collected. Cutting wage tax to zero still settles
the last levy. Currency reform converts earlier bills, surpluses,
grants, receipts and investment decisions. Small prices stay visible
and money controls keep working. Fit shows the city's actual quote.
Format 68 omitted the fare charged and the receipt. Saves now need
format 69. Older files stay untouched. The refusal names the build
that can open them.

## cost
One closing calculation replaces repeated pricing in previews.
The loader reuses the validated city. SaveFileCheck compares
115 policy changes through settlement. DenominationCheck tests
the next bills after reform. CurrencyCheck reuses one city's ten
refusals for three reform sizes. MoneyWordsCheck checks Build,
a funded Fit order and nine controls in place of a single Fit
refusal. The last city also tests the cumulative reform limit.
No new harness or timing allowance.

## pending

## queued

## known-reds
