# BRW1 - one way to borrow (and the wrong "for asking this much" figure)

Jerus's own row (2026-12-14, desk chat, with two screenshots: "also it conflicts so much, the difference doesnt it"), no place taken.

- Part 1, the wrong figure, is NOT this row's: the orchestrator gave it to WGB1 on 2026-12-14 (display only, small, running).
- Part 2, one way to borrow, WAITS for his yes on desk-chat's drawing. Start only on the orchestrator's word. It touches the money screens CUR1 rewrote: it starts after CUR1 ships. Claude builds; money paths unchanged, but a review for money (the screens hand sums to issue calls: CUR1's MoneyDraft and press rules hold).

Files: C:\Users\Jerus\Documents\Civic Ledger\borrow-one-screen-2026-12-14 (read, never commit). Below, desk-chat's mail, verbatim (20261214-191447-404).

---

Jerus on the two borrowing screens, with two screenshots taken in the same month: Build > Funding and Finances > Borrow. One wrong figure to fix now, and one row of his own that waits for his word on my drawing. Nothing leaves for it.

HIS WORDS (2026-12-14, desk chat): "also it conflicts so much, the difference doesnt it"

FILES: C:\Users\Jerus\Documents\Civic Ledger\borrow-one-screen-2026-12-14 (today-build-funding.png, today-finances-borrow.png, mockup.png, mockup.html).

1. A WRONG FIGURE, to fix whatever he says on the rest. Build > Funding's 20-year bond says "Market rate: 6.11% -> 8.54% (+2.43 pts for asking this much)". Finances > Borrow, the same month with nothing asked, gives 20 years a fair yield of 8.51%. So asking this much costs about 0.03 points; the other 2.40 is what 20 years costs anybody.
   Cause, read in the code, not run: every quote's rateBefore is debtManager.getRate() (Game's quote methods, about lines 13531 to 14025), which its own comment calls the short end, "the T-bill rate", with no term premium. DebtQuote.creditImpact() subtracts it from the auction's stop at the bond's own term. The bill has the same fault, smaller (6 months, +0.45).
   Wanted: the same paper at the same term with nothing asked, against the stop. It also tells the player to ask for less when the term is the cost, and the line is coloured by it. creditImpact() is drawn in one place, Pieces (about line 1979), for the offer cards. Check who else reads rateBefore. Display only.

2. ONE WAY TO BORROW (my answer to his words; he is being shown the drawing now, so wait for his yes).
   Today there are four surfaces for one job: the map's ticket (BorrowTicket, UX15), Finances > Borrow, Build > Funding and the land office's funding page (UX16). The last two are full pages of cards with their own words, colours, term lists and buttons.
   - The ticket he picked ("i love ticket.png image for its wuick borrow", 2026-11-29) becomes the one quick way everywhere. When an order or a plot is short of cash, it opens over the map with a strip on top: what is being bought, what the treasury has, how much it is short. The amount starts at the gap, and the button is "Borrow and build" (or "Borrow and buy").
   - The overdraft joins the kinds, with its ceiling, as UX16 has it. UX16's default and one-click orders stay as they are.
   - "The whole borrow page" opens Finances > Borrow on the same ask, with the same strip and the same last button. That page keeps everything it has.
   - Build > Funding and the land office's funding page go. "Only what the cash covers" stays, as a link in the strip when the cash covers some of the order. Cancel is Esc or the x.
   - The money paths do not change: the same quotes, the same issues, buildFor() and the land office's purchase as they are.
   - The ticket lies over the plain map only today, and a page opened over the map puts it away. An order starts from Build's panel, so it has to stand with that panel open or come back to it after.
   The drawing's quote is his own ($996k, $7,083 a month, 8.54%); the other terms' rates are Borrow's of the same month with nothing asked.

---

Added 2026-12-14: part 2 has his go. Shown the mock-up, he answered "yes" (desk chat), with no change asked. He then gave the land office as another example of the same trouble: "when on credit i press and nothing happens cause you gotta scroll to choose borrowing option which is wierd". So the land office end of the ticket matters to him as much as Build (LND1 takes the rest of the land office, after this).
