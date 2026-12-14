<!-- readiness: provisional -->
<!-- MKT1 completes SPD1. Remove the SPD1 row at merge. -->
<!-- scope     simulation - Borrowing.java, BuildAdvice.java, DataSave.java, +8 more: the whole suite at the gate -->
## changelog
### {next} — MKT1, the city's borrowing rate at month end — 2026-12-14, ready, see docs/queue/MKT1-notes.md
Finances now shows the same borrowing rate in either reading order.
The city prices its debt after the treasury settles and foreign debt
is revalued. Opening a page or asking for a quote leaves that price
alone. On the default playtest, month 78 had an overdraft of 3,640.314
that the rate had missed. Including it moved the rate from 5.9907%
to 6.0657%. The borrowing transactions and final population matched.
Borrowing previews show the rate and rating after the sale. Reloading
keeps paid fares, riders and payroll deductions when policy changes
between months. The next tuition grant uses the new fees with or
without a reload. The save format number stays the same.

## cost
One closing calculation replaces repeated pricing in previews. The
existing checks now compare the posted market before and after reads,
including on a restored city. SaveFileCheck follows 39 policy changes
through the next settlement. No new harness or timing allowance.

## pending

## queued

## known-reds
