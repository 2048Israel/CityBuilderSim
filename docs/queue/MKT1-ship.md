<!-- readiness: provisional -->
<!-- MKT1 completes SPD1. Remove the SPD1 row at merge. -->
<!-- scope     simulation - AuctionTally.java, AutoBuilder.java, Bank.java, +45 more: the whole suite at the gate -->
## changelog
### {next} — MKT1, the city's borrowing rate at month end — 2026-12-14, ready, see docs/queue/MKT1-notes.md
The city prices its debt after settlement. Opening Finances or
reading a quote leaves the rate alone. The preview shows the rate
and rating after the sale. In the default playtest, including the
month 78 overdraft moved the rate from 5.9907% to 6.0657%. Reloading
keeps fares and payroll deductions already collected. Cutting wage
tax to zero still settles the last levy. Currency reform converts
past surpluses, grants, transit bills, receipts and saved messages.
An automatic order and its tooltip now agree on the land price.
Format 68 omitted the fare charged and the receipt. Saves now need
format 69. Older files stay untouched. The refusal names the build
that can open them.

## cost
One closing calculation replaces repeated pricing in previews.
SaveFileCheck compares 115 policy changes through settlement.
DenominationCheck adds a 100-to-1 reform and next-month bills.
MoneyWordsCheck reads an automatic order and its tooltip on Build
through reform and reload. The loader checks the format first and
reuses the validated city. No new harness or timing allowance.

## pending

## queued

## known-reds
