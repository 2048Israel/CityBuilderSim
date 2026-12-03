# UX16 — buying on credit: how the gap is paid, and for how long

Jerus, 2026-11-27, through the desk chat: the page a short order opens "should
also be updated and show a few more options atleast no?", then "a quick
(change duration) dropdown or something". The brief is `docs/queue/UX16.md`.
The branch was cut from main at 4b63145c6 (UX18, 0.9.264) and merged with
origin/main at 0.9.266, then 0.9.267 and 0.9.268 after the review; GapFundingCheck and
FundingPageCheck rerun green on 0.9.268.

## What was there

The brief took every "on credit" button to put the gap past the cash on the
overdraft. On main, no player order did that. Game's OA1 comment
(`Game.java`, the `proceedsUnder` paragraph) says the cash may go under only
for the auto-builder's order paid from its own bond's proceeds: "0 at every
other moment, so every other purchase needs its cash as before". Every "on
credit" button opens a funding page instead:

- Build's "Build N on credit" buttons (`BuildScreen`'s `VerdictKind.BILL` and
  `Look.CREDIT` presses) go through `placeRun()` to `showBuildFunding()`.
- The land office's "Buy the best N on credit" goes through `buyOrFund()` to
  `showLandFunding()`.
- The map card offers "Issue a 20-year bond and buy" in one click and "All
  the ways to pay ›" to the same page.

Both pages offered the same two cards and nothing else: a 20-year bond
(`Game.BUILD_BOND_YEARS`) and a 6-month bill (`Game.BUILD_NOTE_MONTHS`) for the
gap, each quoted by the screen's own code ("TWO WAYS TO BORROW IT",
`build-funding-before.png`). The overdraft paid only the month's bills.

## What changed

- **One model, `GapFunding`.** It quotes the gap three ways:
  - the overdraft: `Game.overdraftRoom()` and the advances' rate,
    `CentralBank.advanceRate()` / `interestOn()`;
  - a bill of 3, 6 or 12 months: `Game.quoteTBill()`, the lot the page always
    used;
  - a bond of 5, 10, 20 or 30 years: `Game.quoteLongBondForCash()`.

  It books paper through the same calls (`handleTBillLogic()`,
  `handleLongBondForCash()`). Each quote's rate and monthly cost come from the
  quote: a bond's coupon bill, a bill's discount and cost over its months. Both
  pages read it, and neither recomputes a figure.
- **Build's funding page and the land office's** are now "WAYS TO PAY IT":
  - three cards: the bond, the bill and the overdraft. Each paper card has a
    term dropdown (a kept chip row, `Pieces.termDropdown()`). The overdraft
    card shows what the order adds, the room left under the central bank's
    ceiling, and the month's interest at the policy rate.
  - a row with "only what the cash covers" ("Build 39 of 45 · $759k, nothing
    borrowed"; "Buy 16 of 17 plots") and "More ways to borrow ›". That button
    opens Finances' Borrow page with UX15's ask for the gap at the dropdown's
    bond term (`GapFunding.moreAsk()`, the screen's own "cover the gap",
    `Borrowing.raising()`).
- **The overdraft pays one order.** `Game.onTheOverdraft(invoice, order)`
  sets `proceedsUnder` around that order, the same door as OA1's
  auto-builder, and restores it after, even if the order throws. It lets the
  cash go only as far under as the card's invoice takes it, so the overdraft
  grows by the card's figure and no more, and never past `overdraftUnder()`.
  An order dearer than its card is refused (the review's P3-2). The
  cash goes under, and `settleTreasury()` turns that into an advance at the
  next month's top, as every overdraft is turned. The card is held, and its
  press places nothing, when the order would pass the room, the ceiling is
  reached or arrears are owed.
- **Only what the cash covers.**
  - Build: `Game.buildRunCovered()` takes whole orders in turn, then the first
    order that does not fit, cut by halving to the most the cash buys. What is
    left of a cut order goes back on its card when the run came from the cards.
  - Land: `Game.landCovered()`, the longest prefix of plots whose price is
    within the cash.

## ★ Calls

1. **Built to the cause.** The brief's premise was false (above). The choice
   sits on the page that every on-credit button opens. "The default stays the
   overdraft" is read as "the default stays today's order": each page opens
   with today's two cards, at today's terms, quoted and booked to the bit. The
   overdraft is one more card and never a default, because no order went on
   it before. The map card's one-click bond stays at today's term whatever the
   page's dropdowns say.
2. **The dropdown is an inline chip row**, a "▾" chip that unfolds the terms
   under it. The game has no dropdown widget, and an inline kept row stays
   steady under UiSteadyCheck where a popup would not be walked.
3. **Bond terms are 5, 10, 20 and 30 years:** Jerus's three and 20, today's
   default. Bills are 3, 6 and 12 months. The brief's "overdraft" in the
   dropdown is the overdraft card itself.
4. **Nothing is saved.** Each new press opens at today's terms
   (`startFunding()`). No SaveFileCheck work, no format bump, and an old save
   reads as before.
5. **A bill's month's cost** is its discount and cost over its months, "paid
   when it falls due". A bill pays no coupon, so the card's figures still say
   "Monthly cost: none - it pays no coupon" and the headline carries the
   spread.
6. **The auto-builder is untouched.** It never opens the page.
   `AutoBuilder.place()` keeps `allowProceeds()`.

## The trace: the default is today's, byte for byte

`LongPlaytest -Dplaytest.trace` ran on main's classes (4b63145c6) and on the
branch's (90f49b6e6: every model and screen change; since then only
harnesses, a bench and the merge), one after the other, each 2,400 months.
All eight CSVs are the same, compared by `cmp`:

| file | lines | bytes | sha256 (first 16) |
|---|---|---|---|
| bank.csv | 2405 | 901370 | b0e96ef7ee01c15b |
| bonds.csv | 2405 | 5354207 | 06015de382a880a9 |
| borrow.csv | 34 | 2841 | 931fb832f68e0e8d |
| build.csv | 2405 | 696215 | 41a5472b08abe81f |
| house.csv | 2405 | 974623 | f84c3e74abd187dc |
| labour.csv | 2405 | 797648 | d22454ca18f0d638 |
| month.csv | 2405 | 946023 | f7dd148a3d013dd6 |
| pop.csv | 2405 | 459297 | 074a7243fa50fdfd |

Both playtests exit 1 on the same single line, main's known "industry stands
farther out than the homes, 1 time(s), months 2400-2400" (gate.txt, CL7).
The default trace did not move, so **no ensemble is owed**.

## Checks

- **`GapFundingCheck`** (new, 164 assertions, about 2 minutes): the model on
  BorrowCheck's trading town, in seven sections.
  1. The default is today's: twin towns, one paying the old page's way and one
     GapFunding's. The cash, the paper and the debt are the same to the bit
     after the order and after the month.
  2. Every term is Game's quote and the borrow screen's (`Borrowing.quote()`).
  3. Each way books what it quoted, to the cent.
  4. The overdraft: within the room, past it, at the ceiling, overdrawn, with
     advances outstanding, and nothing else goes under after it, even when
     the order throws.
  5. What the cash covers, on Build and the land office.
  6. "More…".
  7. The money audit closes.
- **`FundingPageCheck`** (new, display, 262 assertions, about 75 s): both
  pages in the real window through `ui/FundingBench`, in seven sections.
  1. The press opens today's page, quoted to the bit.
  2. The dropdown re-quotes its card; the pick survives a redraw; a new press
     opens at today's terms; the map card stays at today's.
  3. Each button books its card's quote at a term off the default.
  4. The overdraft card and its hold.
  5. What the cash covers.
  6. More ways to borrow.
  7. The money audit.
- **Mutations**, each restored with `git checkout` and its harness rerun:

| id | change | harness | red on |
|---|---|---|---|
| G1 | `bill()`: `issueLot("Note")` → `issueLot("Term")` | GapFundingCheck | **green**: see below |
| G2 | `issue()`: the bill's `q.term()` → `BUILD_NOTE_MONTHS` | GapFundingCheck | 3-month bill: the cash raised is the quote's |
| G3 | `onTheOverdraft()`: `proceedsUnder = was` removed | GapFundingCheck | once placed, nothing else goes under |
| G4 | `overdraftRoom()` without the overdrawn cash | GapFundingCheck | overdrawn, the room is the headroom left |
| G5 | `buildRunCovered()`: `fits + 1` | GapFundingCheck | what it covers is within the cash |
| G6 | `defaultTerm(BOND)` → 30 | GapFundingCheck | the cards open at today's terms |
| G7 | `landCovered()`: the plot past the cash kept | GapFundingCheck | the cash covers the first two plots |
| G8 | a bill's month's cost → `monthlyInterest()` | GapFundingCheck | a month's cost is its cost over its months |
| G9 | `moreAsk()`: the gap as the bond's face | GapFundingCheck | its sale raises the gap |
| G10 | `overdraftUnder()`: `headroom()` → `ceiling()` | GapFundingCheck | with advances outstanding, the room is the ceiling less them (2) |
| U1 | Build's bond card books at `BUILD_BOND_YEARS` | FundingPageCheck | 10-year bond: the cash is up by the card's cash |
| U2 | `startFunding()` keeps the last bond term | FundingPageCheck | a new press opens at today's terms |
| U3 | Build's overdraft press without `onTheOverdraft()` | FundingPageCheck | the cash is under by what the card said |
| U4 | `placeCovered()` places the whole run | FundingPageCheck | exactly what the model says the cash covers |
| U5 | the map card at the page's bond term | FundingPageCheck | the map's card stays at today's terms |
| U6 | Build's "more" at `BUILD_BOND_YEARS` | FundingPageCheck | the ask is `moreAsk()` for the page's gap |
| U7 | the land office's overdraft press without `onTheOverdraft()` | FundingPageCheck | the cash is under by what the card said |
| G11 | `overdraftUnder()` without `\|\| hasArrears()` (P3-1) | GapFundingCheck | with arrears owed, the overdraft has no room, whatever the headroom (3) |
| G12 | `onTheOverdraft()` lets the order under by all of `overdraftUnder()` again (P3-2) | GapFundingCheck | an order dearer than the invoice it is let under for is refused (3) |

  G10 was green at first because no fixture had advances outstanding, so
  `headroom() == ceiling()`. The fixture "gap-overdraft-owing" added that
  case, and G10 is now red on two assertions.

  G1 stays green, and is left so: `BondMarket.issueLot()` is
  `roundDown125(min(referenceLot(kind) * level, minimumIssueSize))`. In the
  trading town both kinds' lots are the minimum issue, so a swapped lot cannot
  move a quote there. The wiring is the old page's (`issueLot("Note")` for the
  bill, as `BuildScreen` and `LandScreen` had it), and §1's twin towns pin
  each card to the old page's quote to the bit in that town.
- **Named, on the laptop** (the box held SW3's dry run): UiSteadyCheck
  (it walks PagePictures' pages, so it walks the three new funding pages:
  the choice and the unfolded dropdown), KeptCheck, PanelPagesCheck,
  MapWaitCheck, BuildCardCheck, BuildMenuCheck, LandCheck, MoneyWordsCheck,
  BorrowScreenCheck, BorrowCheck, FinancesPanelCheck, FrameCheck,
  GapFundingCheck, FundingPageCheck: green, `suite OK - 14 harnesses`,
  exit 0 (13:10). KeptCheck ALL OK; UiSteadyCheck all OK.
- **`--fast`** is green. The one firm Stale finding was this batch's (ui/ holds 102 files);
  CLAUDE.md says so now.
- **The pick** is ALL (AllChecks gained two names), so a dry run is owed.
  The suite's timing harnesses, KeptTimingCheck among them, run in it on the
  box. No budget was raised.

## Pictures

By `ui.PagePictures playtest 120 0`, on today's main (b04a86979, its
PagePictures given the same two page builders) and on the branch: the same
city at month 123, $774k in the treasury.

- `UX16/build-funding-before.png`: 45 × Terrace, short $102k, "TWO WAYS TO BORROW IT".
- `UX16/build-funding-after.png`: the same run with three cards at today's
  terms, the cash-only row and "More ways to borrow".
- `UX16/build-funding-term-after.png`: the bond's dropdown unfolded at 10
  years and the bill at 12 months.
- `UX16/land-funding-before.png`: 17 plots, short $104k.
- `UX16/land-funding-term-after.png`: the same, the bond at 10 years and the
  bill at 12 months, unfolded, and "Buy 16 of 17 plots · $546k, nothing borrowed".

## Shared pieces added

- `Game`:
  - `overdraftUnder()`, `overdraftRoom()`, `overdraftDrawn(invoice)` and
    `onTheOverdraft(invoice, order)`, under the banner "AN ORDER PAID ON THE OVERDRAFT";
  - `buildRunCovered(run)` and `landCovered(ids)`.
- `CentralBank.advanceRate(policy)` and `interestOn(advance, policy)`, the
  advances' own arithmetic. `advancesInterestDue()` now calls them, and the
  trace shows it unchanged.
- `Pieces`:
  - an `offerCard` overload with a node under the figures;
  - `figuresCard`;
  - `termDropdown`.
- `UserInterface.openBorrowFor(Borrowing.Ask)`: Finances' Borrow page with an
  ask set (`BorrowScreen.askFor()`). Beside `openBorrowTicket()`.

## Review

Money moves: a new way to issue for the gap, and an order paid on the
overdraft. A stranger's review is owed at "mends at". The pick's review line
is "money: CentralBank.java, ui/FundingBench.java; threading:
ui/UserInterface.java (UI-wide)".

REV-UX16 (Claude, a stranger) said SHIP on e38d720b6: no P1, no P2, three
P3s. What it held:

- the overdraft door restores in a `finally` and cannot pass the ceiling;
- nothing is counted twice, and the auto-builder is untouched;
- each card's issue re-quotes through the call that made its quote;
- `interestOn` is the same to the bit, a negative rate still floored;
- the covered cuts never spend past the cash;
- everything runs on FX, nothing is saved, and no existing harness is edited;
- G1 staying green is acceptable.

The orchestrator asked for the first two P3s, and the third if simple. All
three are mended:

1. **P3-1, the arrears branch was unpinned.** No fixture owed arrears while
   there was headroom, so dropping `|| hasArrears()` from `overdraftUnder()`
   stayed green. The new fixture "gap-overdraft-arrears" (GapFundingCheck §4)
   uses CentralBankCheck's §9 way: the treasury broke past the ceiling, a
   construction subsidy left unpaid, then the ceiling raised to its most. So
   arrears are owed while the headroom holds the order and the ceiling no
   longer binds. Then the room is nothing, the quote does not cover, and the
   order is refused with nothing moved. G11 shows it red.
2. **P3-2, the overdraft let the whole run go under by the full headroom.**
   It was not capped at the card's figure, so an under-counted invoice would
   have taken the cash further under than "Adds to the overdraft" says, though
   never past the ceiling. `onTheOverdraft()` now takes the card's invoice:
   `proceedsUnder` is `min(overdraftUnder(), max(0, invoice - cash) +
   SHORTFALL_DUST * invoice)`. The dust is Game's existing share for rounding,
   needed because the run is charged piece by piece. Build's press passes
   `runWords(run).invoice()`, the figure its card quotes; the land office's
   passes `landPriceLocal(ids)`. The new assertion in §4 lets an order under
   for an invoice that adds half its real gap: it is refused, and nothing
   moves. G12 shows it red.
3. **P3-3, "More ways to borrow" drew a page for nothing.** `take()`'s
   `redraw()` drew Finances' last page before `open()` drew Borrow. Now
   `BorrowScreen.askFor()` sets the ask through `adopt()`, which draws nothing,
   and `open()` draws Borrow once. `take()` is `adopt()` plus `redraw()`, as
   before.

Two per-redraw costs are left for KeptTimingCheck to judge on the box in
this batch's ALL dry run, as the review asked:

- `Game.buildRunCovered()`'s halving search of `buildRunInvoice()`, which
  Build's page runs once per draw for the cash-only row;
- the land page's second quote set: the map card's at today's terms beside
  the page's at its own.

The short look said SHIP on bc2073524, with one P3 on wording, not
blocking. In a run of several orders or plots, an order dearer than its card
leaves the earlier ones placed and shows the fell-short card, whose words
blamed only the central bank's room. Build's `fellShortWords` and the land
office's alert now say the overdraft "goes no further than its card showed
and the central bank's room allows".

The trace above stands after the mends. `onTheOverdraft()` has no caller
outside `ui/` and the harnesses, so the playtest and the auto-builder never
reach it.

## The dry run

`sh tools/gate.sh UX16 --dry-run` ran at 409194236 on the box, in run
`/home/jerus/cbs/runs/cbs-gate-UX16-hBmf1Qzo`, and exited 0:

- the pick is ALL, 297 harnesses;
- the suite is known red only: 16 harnesses, all main's;
- timing is soft in it: 3 soft assertions, SaveSlotCheck 1 and MapCheck 2;
- Stale has 0 firm findings.

KeptTimingCheck is soft in every run but `--timing` (GR1), so the dry run
did not judge the review's per-redraw costs. They were judged after it, with
`./batch-check.sh --timing KeptTimingCheck` on the quiet box, in a scratch
clone at 409194236 (since removed): OK, no assertion failed. Every kept page
it times is within its dial, the Build Overview, the land office and Borrow
at home among them.

The same run on the laptop gave 26 FAILs across the window. Untouched pages
(Rankings, Trade, Policy, the Bank) were as red as touched ones, so that run
measured the laptop's load. The laptop A/B through `pageCost` was dropped at
the orchestrator's word, because the box gives the verdict.

The funding pages themselves are not among KeptTimingCheck's pages. So the
cash-only row's halving search and the land page's second quote set are
timed only as part of the pages that open them.

## For the manual

- **Building or buying land on credit.** When the treasury is short, the
  funding page offers three ways to pay the gap:
  - a bond, 5, 10, 20 or 30 years, 20 unless changed;
  - a bill, 3, 6 or 12 months, 6 unless changed;
  - the overdraft, the central bank's advances at the policy rate, as far as
    its ceiling allows.

  Each card says its rate and what it costs a month. A term chip under a card
  changes its term, and the figures follow.
- **Only what the cash covers** builds or buys what the treasury can pay
  without borrowing.
- **More ways to borrow** opens Finances' Borrow page with the gap filled in.
- **A new order** opens at the usual terms: the 20-year bond and the 6-month
  bill.
- **The overdraft card** cannot be pressed when the order would pass the
  ceiling's room, when the ceiling is reached, or while arrears are owed.
