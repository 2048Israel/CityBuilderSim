# HHS2 - People > Household money: the food voucher in the books, a net worth view, the polish

Jerus's own row (2026-12-14, desk chat, with a screenshot), no place taken. All three parts have his go: the polish by "yes build it" on desk-chat's mock-up, with no change asked. The orchestrator's order: part 1 (the bug) first, as a player sees wrong figures today; one branch, one batch, Claude; a Claude reviewer (display, and the left over feeds months of cover). Files: C:\Users\Jerus\Documents\Civic Ledger\household-money-2026-12-14 (read, never commit).

Below, desk-chat's two mails, verbatim (20261214-191045-739 and -191328-589).

---

Jerus on People > Household money (HHS1's books and the table beside them), with a screenshot. One bug and one small row of his own; nothing leaves for it. Your call on ids, lanes and order. I suggest the bug soon and the rest before the launch if it fits.

HIS WORDS (2026-12-14, desk chat): "anyways see this, be nice to polish it up a bit, and also be able to switch to networth the left one, and also on the right i think ei is incorrectly getting sometimes classified as ei, sorry food assistance as ei"

FILES: C:\Users\Jerus\Documents\Civic Ledger\household-money-2026-12-14 (today.png, mockup.png, mockup.html).

1. THE BUG. Not quite what he thought, and worse. Read in the code and checked against his picture's figures, not run.
   - The "EI" band is EI only. HouseholdAccounts.incomePartsFor()'s benefit is the tier's EI at its tables, and "every tier row's benefit is this EI and nothing else". His $7 for two unskilled adults at 17.4% out of work fits that.
   - The food voucher is in no part of a household's flow or statement. HouseholdFlow.of() has wages, EI and pension; HouseholdFlow.ofTier() has a FOOD_AID band, and the row's own left over adds the voucher (about line 1561: disposable + rowFoodAssistance - spending). statementFor() does not.
   - So his large family reads +$32 of voucher under THIS MONTH and, in the same frame, "Left over -$22" and a hatched "Cost more than came in $22". With the voucher in, the page's own figures give about +$10. Every family and retired cell that gets a voucher reads too poor by it, in the flow, the tiles, the table's colours and months of cover (cellStatement()'s left).
   - Wanted: the voucher as its own band, "Food help", in the household's flow, and in its left over and cover, so a cell and its tier agree. The voucher is the ledger cell's (Household.assistance()), by stage, and only some cells get one, so it must come from the cell and not from the row's average.
   - Please check before choosing the fix: the statement's shopping is a head's share of the city's, while the voucher is the cell's own, so the two can be from different bases or months. The cell's ledger ("Drawn from savings $15", 3.80 of 6.00 baskets) should not contradict the new left over. Also check that nothing in the model reads statementFor()'s left: I saw only screens, previews and monthsOfCover().

2. THE TABLE SWITCHES TO NET WORTH (his). It has Left over and Months of cover today (coverView). Add Net worth: HouseholdBooks.worthOf() on the cell, the same figure as the books' "Worth, all debts off". Red under zero, green deeper the more it is. "Every household" needs the weighted mean of its cells.

3. THE POLISH. He asked for it in general words. The drawing is mine, he is being shown it now and has not approved it: wait for his word on this part only.
   - Table: one switch at the top with the three views, full width, even rows, plain row names.
   - Books: four tiles (Comes in, Goes out, Left over, Net worth); the flow in two steps, with the fees as one band, so no "$0" lines; three short cards (Food, What they have, Cards).
   - Nothing is lost: today's statement stays as the second tab, "Every number", and takes the lines and the three footnotes that leave the first view.
   - The table's figures in the mock-up are examples, except the large family's $732. The $81 in, $71 out and +$10 are his picture's figures with the voucher counted, before your check above.

---

Household money (my mail 20261214-191045-739), part 3, the polish: shown the mock-up, Jerus answered "yes build it" (2026-12-14, desk chat). He asked for no change. All three parts now have his go.
