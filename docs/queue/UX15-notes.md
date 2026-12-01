# UX15 - the new borrow screen: notes

Built 2026-11-30 and 12-01 on `batch/UX15`, main merged at 0.9.240 (MWT1) and 0.9.241 (Bundle B) and 0.9.242. The brief is `docs/queue/UX15.md`, the mockups and Jerus's
pick `docs/studies/ux15/README.md`: **B, the ticket**, for quick borrowing ("i love ticket.png image for its wuick borrow") and **A ★**
as the whole page. No month moves: everything added to the model is read by the screens or run by the player's own press, so no ensemble
is owed (section 5, the trace).

## 1. What was found

- **The old page struck its own quote.** Finances' Borrow held the ask in seven fields, worked out its lot, its presets and its notes
  from several doors of `Game`, and said nothing of what the issue does to the debt, the rate or the rating. There was no getter for the
  debt after, the ratio after, the rate after or the rating after (the study's list), nor for a year's deficit, and the year's GDP the
  strip shows was worked out in the interface (`Pieces.annualGdp`).
- **A press could book another price than the one read.** Every booking door of `Game` strikes its quote again on the city as it is; the
  page drew a quote, a month turned, the button booked the next one. `Borrowing.issue()` is handed the quote that was shown, and books that
  or one no worse within a tolerance (the mends, section 8).
- **Abroad, a sale could cost more than it raised, and was booked.** At home a sale whose fee eats its face is no sale
  (`Game.isTinySale`); abroad there is no such guard, and once prices have risen a thousandfold against a lot the fee passes one lot's face: the
  treasury paid to borrow. Both doors now refuse it and say why (`Borrowing.NOTHING_RAISED`); no model rule changed, and the
  auto-borrower's own path is untouched.
- **The rates on the page abroad were not the quote's.** The old chips and terms read the money's curve with nothing asked; the quote
  prices the ask on the books. They agree now (`Borrowing.terms()` and `moneys()`, the quote's own door at each term and money).
- **The debt market is priced on the month's last books.** Reading "before" needs `Game.priceTheDebtMarket()` first, and a booking has
  to be followed by it and `updateInterest()`, or the strip keeps the rate from before the issue until the month turns while the quote named
  another. `effect()` and `issue()` do that; both are the player's path only.

## 2. What changed

- **`Borrowing`** (new, pure): the ask as one value (`Ask`), what is on offer and why not (`kinds`, `callable`, `abroad`, `moneys`,
  `terms`), the presets, the quote - Game's own -, what it does to the city (`effect`), and the one door that books it (`issue`).
- **`Game`**: `getCityDebt()`, `getDebtToGdp()`, `debtToGdp(double)`, `deficitOverLastYear()`, `ratingOf(rate, floor, ceiling)` (which
  `getCreditRating()` now reads). **`DebtManager`**: `rateOwing(debt, soldAtHome)` and `floorOwing(soldAtHome)`; `quoteRate` and
  `floorRate` are the same arithmetic through them, unchanged in value. **`NationalAccounts`**: `getAnnualisedGdp()`, which
  `Pieces.annualGdp` hands on.
- **`ui/BorrowScreen`** (new): the page and every piece the ticket shares. **`ui/BorrowTicket`** (new): the strip over the map.
  `FinancesScreen`'s old Borrow page is cut (about 900 lines); its `borrow*` fields stay as the one ask both doors share. Another city puts
  them back through NGR1's `leaveCity()` (`BorrowScreen.leaveCity()`); a replay's other month keeps the ask and the ticket; whether More is open is
  the player's and named so (`NewGameCheck` 19, `MapHooksCheck` 10).
- **`ui/Frame`**: the quote's dock at the panel's right, the ticket's layer, Borrow as the one page of Finances with a narrow form, Esc.
  **`UserInterface`**: `openBorrowTicket()`, the toasts lifted over the ticket, the ask forgotten with another city.
- **`ui/Icons`**: bill, bond, amortizing, floating, linked, callable, home, abroad and a ticket, in the outline style.
- **`BorrowCheck`, `BorrowScreenCheck`** (new), **`ui/BorrowBench`**; `KeptCheck` drives the new page (its Borrow choices are the same ones,
  with the rarer settings folded and opened added), `PagePictures` draws `finances-borrow-asked`, `-more`, `-wide`, `-abroad-asked` and
  `-ticket` beside the two it had, and `UiSteadyCheck` walks those pages.

## 3. For the batches that follow

- **UX14, the console's debt to GDP:** `Game.getDebtToGdp()` (a fraction; 0 with no output recorded), over `Game.getCityDebt()` and
  `NationalAccounts.getAnnualisedGdp()`; `Game.debtToGdp(double debt)` at any other debt. The borrow quote's "before" is exactly
  `getDebtToGdp()`; both at today's cash and today's debt, so the console and the quote cannot differ.
- **UX14, the console's Borrow:** call `UserInterface.openBorrowTicket()`; nothing else is needed. It opens over the plain map (from a page
  it closes the page first). `BorrowTicket.standOver(double)` takes the height of the console's crown, so the ticket stands clear of it; until
  UX14 ships it stands 24 px off the stage's foot. `Frame.ticket`'s `showing()` and `close()` are there for a toggle.
- **UX16, "more…":** `FinancesScreen.open("Borrow", …)` with the ask's fields set, or the ticket; the ask is
  `FinancesScreen.borrowType/Term/Money/Ask/Cap/Callable/Hold`, read and written through `BorrowScreen`.
- **The door that works today:** ★ **Quick borrow** on Finances' NEXT DUE card, and at the foot of the Borrow page. Finances > Borrow is the page.

## 4. The calls taken (★ a design choice, Jerus may overturn it)

- ★ **The figures "after" are the books right after the press.** The debt with the face on it and the overdraft the cash clears off it; the
  central bank's advances stay owed, as the next month repays them. The strip reads the same state (overdrawn, the standing rate of the last
  month's end parts from it). The rate after is the one the books are priced at on that debt, with the
  floor the central bank's share of the paper then makes.
- ★ **"Cover the gap" raises the ask** until what reaches the treasury covers the gap (the price and the fee come off a sale).
  "A year of the deficit" is the operating deficit of the last twelve months (`deficitOverLastYear()`).
- ★ **− and + step by one of the ask's leading digit**, a lot at the least; typing takes "40B", and the finer steps are under More.
- ★ **Changing the kind keeps the amount** and the years where the kind sells them; between bills and the rest the term goes to 6
  months or 10 years. A money pressed at home opens abroad in that money, the amount carried at the cross rate to a round lot.
- ★ **The quote is docked over the map beside the panel,** and is the page's second column wide; the Borrow button stands in the quote in both.
- ★ **At home and Abroad are one page,** so the switch keeps the scroll and the ask.
- ★ **A press books the quote on show, to within a quarter of a point** (`Borrowing.PRESS_TOLERANCE`). Where a month turned under it, today's
  is booked if no figure the player read is worse for the city by more than that - the rate, what reaches the treasury, the face, each month -,
  saying what it booked; past it nothing is, the words say so until the next press or ask, and today's is shown. Section 8 has the measurement.
- ★ **No month lands while Borrow is held down** (`UserInterface.HOLDS_CLOCK`), as none lands under a confirmation (0.7.22).
- ★ **After a press that booked nothing the button is off for 0.8 s** (`BorrowScreen.IDLE_MS`), so a second click books no quote unread.
- ★ **An amount typed and not entered is taken by the press** as the ask, its quote drawn, and the next press books it: the button's own figure was
  another amount's.
- ★ **The coupon the city pays already** stands under the strip's four figures, in the hub's own words (the review's 8). The sparklines, the term
  tile's "reopens" and the linker's inflation stay in tooltips, the auto-borrower's door under More.
- ★ **More** (the rarer settings) holds the highest yield, the finer steps, the bids and the ladder. Who buys it is in the page's quote; Callable
  is a tile beside the kinds.
- ★ **The ticket's quote** is each month, interest in all, what reaches the treasury, debt to GDP and the rating, each a line; the real window
  showed "debt to GDP … · rating" cut short when the two shared one.
- ★ **The ticket closes when a page opens** over the map and hides for the menu and the bare map (Cinematic); Esc and its × close it.
- Rates abroad in chips and terms are this ask's, which costs about 0.65 ms a draw for each row (measured on the fixture city).

## 5. The checks

All on the laptop, one harness at a time under 85% committed (the gate box had gates and an ensemble throughout), in the real window where
a harness has one.

| check | result |
|---|---|
| `BorrowCheck` (new) | all OK. Every option's quote is `Game`'s own for the same terms, every option issued to the cent with the effect's every figure the books' after it, a moved quote is booked inside the tolerance and not past it, figure by figure, each preset its getter's, what is not on offer says why; the months after close in the money audit |
| `BorrowScreenCheck` (new, 10 sections) | all OK. 104 options pressed on the panel's page, 48 on the wide page and 48 on the ticket, each quote on show compared line for line with `Game`'s; 8 sales pressed on each surface, booked as shown to the cent; the doors; a quote that moved; the amount; what is not to be had; where they stand at 1920x1080 (1536x960 on this laptop), 1536x864 and 1280x720; a draw that sets nothing again and months that keep every node; another city; the press at speed |
| mutations of `BorrowCheck` | 8 of 8 red: the floor without the new paper, the overdraft not cleared, a stale quote booked, the books not priced again, the cap not passed, hold ignored, the gap not raised, the fee's refusal dropped |
| mutations of `BorrowScreenCheck` | 12 of 12 red: the ratio after drawn as the one before, the ticket's month twelvefold, the ticket's term tile asking another, Callable ignored, a money carried to but not asked in, the ticket over the needs bar, a page leaving the ticket open, another city keeping the ask, the button on with nothing raised, the quote's dot and the ticket's tile sized again at every draw, a replay's month closing the ticket. One more was no change at all (a term one longer falls to the same term) and was made sharper |
| mutations of the mends, `BorrowCheck` | 11 of 11 red: the rate, the cash, the face, the month's cost, the call and the paper each unguarded, a moved quote never booked, always booked, the tolerance priced by the years alone, the move not said |
| mutations of the mends, `BorrowScreenCheck` (its sections 1 and 7 cut short, green unmutated) | 17 of 17 red: the clock not held by the button, the held flag not read by the clock, the words cleared by a month, no beat, a beat never drawn off, the amount typed dropped at the press, booked unread, the interest, the button and the ticket over the term asked and not the months left, the strip at the standing rate and at the standing rating, the button new at each draw, Cinematic closing the ticket, the move not said, Finances' OWED unnamed, no coupon on the strip |
| the mends' re-run, one batch-check | `BorrowCheck`, `BorrowScreenCheck`, `GdpCheck`, `NewGameCheck`, `MapHooksCheck`, `FrameCheck`, `KeptCheck` (whole), `ToastCheck`, `NeedsBarCheck`, `MoneyWordsCheck`, `ReplayCheck`, `ClockCheck` green; `UiSteadyCheck` the known red alone; `KeptTimingCheck` skipped (every section a clock's verdict, and the soft timing is the gate's) |
| on main at 0.9.243, the box's Monocle (a 1280x800 window) | `BorrowScreenCheck` red in one line of section 7, the ticket beside the open construction panel: the check read the rail's width from the window's edge, where that window overflows by the strip's 1380 px (section 7 here) and the ticket lies on the ground as it should. It reads the ground's box now, as the rest of the section does: green under Monocle and on the laptop. `BorrowCheck`, `GdpCheck`, `WaterFirstCheck`, `NewGameCheck` green there |
| the dry run on the box (ALL, at `db5afdd54` on 0.9.243) | exit 0: known reds only, no unnamed line; no new red |
| `KeptCheck` (whole) | green; it found the page setting eight sizes and styles again at every draw, mended, and held on the docked quote and the ticket by `BorrowScreenCheck` 8 |
| `KeptTimingCheck`, `FrameCheck`, `NeedsBarCheck`, `ToastCheck`, `MoneyWordsCheck`, `MapWaitCheck`, `MapHooksCheck`, `OpeningPoliciesCheck`, `NewGameCheck`, `ReplayCheck`, `CreditsCheck`, `GdpCheck`, `AuctionCheck`, `DebtMoneysCheck`, `FloatLinkCheck` | green |
| `UiSteadyCheck` (walks the five new pictures' pages) | main's one known red alone (the government-revenue line, UX10's) |
| `--fast` | green: 0 firm findings of `Stale` |
| the trace | the History page after 2,406 months, drawn from main's classes at 0.9.240 and from this branch's: the same picture to the pixel. No ensemble owed |
| before and after | `docs/studies/ux15/pictures/` and `pictures/after/` |

`tools/pick.sh` says ALL (`AllChecks.java`), and a review is needed (money: `DebtManager`; `Platform.runLater` in `ui/BorrowScreen` and
`ui/FinancesScreen`; `ui/UserInterface`).

## 6. For the manual

- **Borrowing.** Finances > Borrow is one page: an amount (typed, stepped or one of six presets), a kind of paper by its icon, a term, at home or
  abroad and in which money, and a quote that says the rate, each month's cost, the interest in all, what reaches the treasury, and what it
  does to the debt, the debt to GDP, the rate and the rating. Borrow books that quote; if a month turned under the press, today's, where it is
  no worse by more than a quarter of a point of rate, and it says so; past that nothing is booked and today's is shown.
- **Quick borrow** (the ticket) is the same ask in one strip over the map; "the whole page" opens the page on it.
- **More** holds the highest yield the city takes, the finer steps, the bids and the ladder.
- **Debt to GDP** is everything the city owes (its paper at face, the overdraft, the central bank's advances, a linked bond's indexation)
  over a year's output.
- A sale abroad that would not cover its own fixed cost is refused.

## 7. Left

- The window's own strip keeps 1380 px, so at 1280x720 the whole window already overflows on main; the ticket and the dock are judged
  against the ground's box (`BorrowScreenCheck`, section 7). Not this batch's.
- Nothing for Jerus but the ★ choices.

## 8. The mends of REV-UX15 (SHIP, no P1)

**1, the press at speed, measured first.** The window's own clock, the mouse down on Borrow for 100 ms and up, a ten-year bond asked, 20 presses on the
page and 20 on the ticket at each speed (`BorrowCheck`'s trading town; the ladder's top is 50x, there is no Unlimited rung in the tree):

| speed | booked nothing, as reviewed | with the mends |
|---|---|---|
| 10x | 9 of 40 | 0 of 40 |
| 20x | 17 of 40 | 0 of 40 |
| 50x | 40 of 40 | 4 of 40, each a rate 0.29 to 0.71 points up on the one drawn |

Two causes: a month landing between the press and the release (every one at 10x and 20x), and, at 50x, the quote drawn being a month old when the press
begins, as a redraw waits its gap. And how far a quote moves, the playtest's city, months 600-840 and 1,500-1,740, ten asks (bonds of 10, 20
callable and 30 years, a bill, amortizing, floating, linked, euros, a dollar bill), today's against the one a month before, no worse in any
figure by more than:

| | nothing | 0.01 points | 0.05 | 0.10 | 0.25 |
|---|---|---|---|---|---|
| at home, 600-840 | 0-40% | 24-46% | 39-65% | 55-81% | 86-91% |
| at home, 1,500-1,740 | 5-45% | 39-66% | 53-75% | 63-90% | 88-96% |
| abroad, both | 41-51% | 49-92% | 65-92% | 73-92% | 87-95% |

So a hundredth of a point, the orchestrator's example, would still have lost about half of the presses a month turned under; a quarter of a point
loses one in ten of them. The first cause needs no tolerance: the clock waits for the release. What is compared is every figure the player read, so a coupon that
stepped up an eighth, a face that grew or a price that fell counts as the rate does.

**2.** `NationalAccounts.getDebtToGdp(double)` is `debtToRecordedYear(double)`, `GdpCheck`'s three lines the same in value: the output recorded, a
first year's unscaled. The city's debt to GDP is `Game.getDebtToGdp()` alone.
**3.** Each OWED says which debt: Borrow's "all that is owed, ...", Finances' own "the paper at face, ...".
**4.** The strip reads the look's own effect, so it and the quote's "before" are one figure, overdrawn or not, with or without an ask.
**5, 6.** In section 4 here. **7.** The interest in all, the button and the ticket say the months a reopened line has left ("9 years 11 months").
**8.** The coupon is on the strip. **9.** The clock lands two months and every node of the docked quote and of the ticket is the node it was.
Also mended: Cinematic hides the ticket and no longer closes it; the ticket opened anew says nothing of an older press.
