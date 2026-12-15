<!-- readiness: provisional -->
<!-- scope     simulation - DebtQuote.java, FloorView.java, Game.java, +1 more: the whole suite at the gate -->
## changelog
### {next} — WGB1, Policy > Wages, the borrowing card's credit line and the taxes' together row — 2026-12-14, ready, see docs/queue/WGB1-notes.md
The names under the wage line and Credit's bank rules never overlap. A
name with no room goes in its tick's or its zone's tooltip, which the
mouse reaches under the dial's knob. The floor's card shows what the floor does next
month, as the month itself works it out: who is paid under it today,
their pay next month, and the payroll. Under the tie to the average
wage it shows the floor the month will set, and the knob on the wage
line stands there; where the setting and next month's floor differ,
each figure says which it is. The count of workers at the floor names
its limit: those paid up to 2% above the set minimum. Below that it
shows where wages walk to
in a year. On the borrowing cards, the credit line compares the
yield with the same paper at the same months left with nothing asked.
The term is no longer counted as the cost of asking. The line gives what
the term adds, names a shorter term only when the card offers a cheaper
one, and says when to ask for less. With the three income taxes apart,
- and + on the together row move each one a step, keep the gaps and stop
at an end. Display only.

## cost
model: the month is untouched. LabourMarket's month calls new functions of its own figures (marketTarget, wageStep, floorSetAt,
tieShareSetAt, floorStruck, livingTargetAt, costOfLivingNext, floorIndexedAt), the same expressions in the same order. Game's
strikeTheFloor() is startOfMonthUpdate's last lines, extracted. Game gains three readers: rateAskingNothing() and askBaseline(),
called only when a borrowing card is drawn, and costOfLivingNext(), called only by the Wages page. PolicyPreview gains floorHoldAt(), called only by the Wages page. FundingPageCheck's new section 8 reads section 1's pages and builds no town of
its own (33 s on the box with it). PolicyPagesCheck adds the names' layouts and the together row's presses (270 s on the box).
PolicyPreviewCheck plays one month on each of three copies of the played city, through a scratch save, and runs the month's
labour by hand on three more (about 35 s on the laptop in all). No new harness.
## pending
## queued
