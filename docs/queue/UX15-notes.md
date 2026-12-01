# UX15 - the new borrow screen: notes

Built 2026-11-30 and 12-01 on `batch/UX15`, main merged at 0.9.240 (MWT1) and 0.9.241 (Bundle B). The brief is `docs/queue/UX15.md`, the mockups and Jerus's
pick `docs/studies/ux15/README.md`: **B, the ticket**, for quick borrowing ("i love ticket.png image for its wuick borrow") and **A ★**
as the whole page. No month moves: everything added to the model is read by the screens or run by the player's own press, so no ensemble
is owed (section 5, the trace).

## 1. What was found

- **The old page struck its own quote.** Finances' Borrow held the ask in seven fields, worked out its lot, its presets and its notes
  from several doors of `Game`, and said nothing of what the issue does to the debt, the rate or the rating. There was no getter for the
  debt after, the ratio after, the rate after or the rating after (the study's list), nor for a year's deficit, and the year's GDP the
  strip shows was worked out in the interface (`Pieces.annualGdp`).
- **A press could book another price than the one read.** Every booking door of `Game` strikes its quote again on the city as it is; the
  page drew a quote, a month turned, the button booked the next one. `Borrowing.issue()` is handed the quote that was shown and books
  nothing but it.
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
  central bank's advances stay owed, as the next month repays them. The rate after is the one the books are priced at on that debt, with the
  floor the central bank's share of the paper then makes.
- ★ **"Cover the gap" raises the ask** until what reaches the treasury covers the gap (the price and the fee come off a sale).
  "A year of the deficit" is the operating deficit of the last twelve months (`deficitOverLastYear()`).
- ★ **− and + step by one of the ask's leading digit**, a lot at the least; typing takes "40B", and the finer steps are under More.
- ★ **Changing the kind keeps the amount** and the years where the kind sells them; between bills and the rest the term goes to 6
  months or 10 years. A money pressed at home opens abroad in that money, the amount carried at the cross rate to a round lot.
- ★ **The quote is docked over the map beside the panel,** and is the page's second column wide; the Borrow button stands in the quote in both.
- ★ **At home and Abroad are one page,** so the switch keeps the scroll and the ask.
- ★ **A press books only the quote on show.** Where a month turned under it, nothing is booked, the button says so and today's is shown.
  What a press said clears when the ask or the month moves.
- ★ **More** (the rarer settings) holds the highest yield, the finer steps, the bids and the ladder. Who buys it is in the page's quote; Callable
  is a tile beside the kinds.
- ★ **The ticket's quote** is each month, interest in all, what reaches the treasury, debt to GDP and the rating, each a line; the real window
  showed "debt to GDP … · rating" cut short when the two shared one.
- ★ **The ticket closes when a page opens** over the map and hides for the menu; Esc and its × close it.
- Rates abroad in chips and terms are this ask's, which costs about 0.65 ms a draw for each row (measured on the fixture city).

## 5. The checks

CHECKS-GO-HERE

## 6. For the manual

- **Borrowing.** Finances > Borrow is one page: an amount (typed, stepped or one of six presets), a kind of paper by its icon, a term, at home or
  abroad and in which money, and a quote that says the rate, each month's cost, the interest in all, what reaches the treasury, and what it
  does to the debt, the debt to GDP, the rate and the rating. Borrow books exactly that quote; if the month turned under it, nothing
  is booked and today's is shown.
- **Quick borrow** (the ticket) is the same ask in one strip over the map; "the whole page" opens the page on it.
- **More** holds the highest yield the city takes, the finer steps, the bids and the ladder.
- **Debt to GDP** is everything the city owes (its paper at face, the overdraft, the central bank's advances, a linked bond's indexation)
  over a year's output.
- A sale abroad that would not cover its own fixed cost is refused.

## 7. Left

- The window's own strip keeps 1380 px, so at 1280x720 the whole window already overflows on main; the ticket and the dock are judged
  against the ground's box (`BorrowScreenCheck`, section 7). Not this batch's.
- Nothing for Jerus but the ★ choices.
