<!-- readiness: provisional -->
<!-- MKT1 completes SPD1. Remove the SPD1 row at merge. -->
<!-- scope     simulation - AuctionTally.java, AutoBuilder.java, Bank.java, +47 more: the whole suite at the gate -->
## changelog
### {next} — MKT1, the city's borrowing rate at month end — 2026-12-14, ready, see docs/queue/MKT1-notes.md
The city prices its debt after settlement. Opening Finances or
reading a quote leaves the rate alone. The preview shows the rate
and credit rating after the sale. In the default playtest, the
month 78 overdraft raised the rate from 5.9907% to 6.0657%.
Reloading keeps fares and payroll deductions already collected.
Cutting wage tax to zero still settles the last levy. Currency
reform converts earlier bills, surpluses, grants, land receipts
and investment decisions. Fit shows the city's actual quote.
Format 68 omitted the fare charged and the receipt. Saves now need
format 69. Older files stay untouched. The refusal names the build
that can open them.

## cost
One closing calculation replaces repeated pricing in previews.
SaveFileCheck compares 115 policy changes through settlement.
DenominationCheck adds a 100-to-1 reform and next-month bills.
CurrencyCheck follows ten investment refusals through reform
and reload. MoneyWordsCheck reads the Build order and tooltip,
then checks the Fit price and refusal on Investors. The loader
checks the format first and reuses the validated city. No new
harness or timing allowance.

## pending

## queued

## known-reds
