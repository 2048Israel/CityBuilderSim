<!-- readiness: provisional -->
<!-- scope     simulation - DebtQuote.java, FloorView.java, Game.java, +1 more: the whole suite at the gate -->
## changelog
### {next} — WGB1, Policy > Wages, the borrowing card's credit line and the taxes' together row — 2026-12-14, ready, see docs/queue/WGB1-notes.md
The names under the wage line and Credit's bank rules never overlap. A
name with no room goes in its tick's tooltip. The floor's card shows
what the floor does next month: who is lifted, their pay, and the
payroll. Below that it shows where wages walk to in a year. On the
borrowing cards, the credit line compares the yield with the same paper
at the same term with nothing asked. The term is no longer counted as the
cost of asking. The line says when a shorter term saves more, or when to
ask for less. With the three income taxes apart, - and + on the together
row move each one a step, keep the gaps and stop at an end. Display only.

## cost
model: the month is untouched. Game gains one reader, rateAskingNothing(), called only when a borrowing card is drawn. PolicyPreview
gains floorHoldAt(), called only by the Wages page. FundingPageCheck's new section 8 reads section 1's pages and builds no town of
its own (33 s on the box with it). PolicyPagesCheck adds the names' layouts and the together row's presses (270 s on the box).
PolicyPreviewCheck adds one labour-market month at two floors. No new harness.
## pending
## queued
