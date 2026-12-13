# HHS1 notes - a household's books in a side screen

Builder: Claude (claude-opus-5-5), worktree cl-HHS1, branch batch/HHS1 cut from origin/main 6d2b17810.

## The account checked on main (red before the screen)

PanelPagesCheck 12b (new, `householdDock`) on the unchanged screen, commit 7ef620eea, fixture town of section 12 at
1536 x 958 and 1536 x 864: 27 FAIL, every one a new law, none an old one.
- No dock: a click on 1:SINGLE_ADULT put its books in the panel's column; PageDock.page() null.
- The list moved: scrolled to 812 px of a 2,437 px run, the click left it at 194 px of 3,740 (the card pushed in
  above the matrix, reveal() scrolled to it).
- The basket's words: on main `PeopleScreen.basketBlock` printed `Household.want()` as "A full basket would be": $61
  for the common household (1:SINGLE_ADULT), whose basket, `subsistence()`, is $8. `planned()` $61; the statement's
  shopping $7 (statementFor().shopping(), a head's share of the city's shopping, HouseholdAccounts "shopping per
  head"). The brief's account holds: want is subsistence plus a share of income and wealth (Household.plan(),
  `want = subsistence + spendFactor*fromIncome + spendFactor*fromWealth`), planned = min(want, spendable).
- What is between "planned" and the flow's shopping: no model figure. The plan has not reached the grocer since 0.7.43
  (what a household ate is the baskets it got at the sale); the shopping line is the city's shop spending split by
  head. The screen says so in words (PLAN_AND_SHOPS); nothing computed.
- The overlap of the flow's labels ("Take-home" under "Fuel, fares and fees") was not in the fixture's cells at the
  panel's width; section 2's words-over-words law (PanelBench.faults) now sweeps the docked books too.

## What was built

People > Household money, the panel's form (`PeopleScreen.drawPanelHousehold`):
- A click on any cell opens its books in the PageDock beside the panel (`BOOKS_DOCK`, "household books"), as Who pays
  docks its card: wide, from the panel to the Needs column (`PageDock.across()`, 744 px at 1536, capped at
  `BOOKS_MOST` 760). `PageDock.show(page, cards, width)` takes the width; every other dock keeps `WIDTH`, and
  `forget()` puts it back.
- The list stays where it was scrolled (the books are not in its column any more; the reveal is gone), the open cell
  outlined. Another cell swaps the books; the same cell again or the × (`CLOSE_BOOKS`) closes them. One line where the
  books stood says how: "Click a household below to open its books beside this list; click it again or the × to close
  them".
- Every kind that opens: a family cell, a retired cell, a kind outside the families, a tier's head.
- The card (`dockBooks`): the head (pictograms, title, who-line, ×); four figures (`DOCK_TILES`); The flow / The
  statement (the flow is `SankeyPane` of `HouseholdFlow.of`, the statement `statementLines` laid in two columns);
  the gap note where the ledger and the tier's month differ; three columns, THIS MONTH (the basket rows), WHAT THEY
  HAVE AND OWE (the position rows), WHERE IT GOES (the ratio rows); the lines at nothing named in one line; the notes
  across the card.
- Written once, drawn twice: `BookRow` (HEAD, LINE, TOTAL, NOTE) lists from `basketRows`, `positionRows` and
  `ratioRows`; Wide's `basketBlock`, `positionBlock` and `ratioBlock` draw the same lists through `drawRows`, label for
  label as before, and the dock draws them by their brief names. `statementLines` and `tierStatement` take separate
  boxes; Wide passes one box three times, so its order is unchanged. `gapWords` and `whoWords` split out for the dock.
- Wide: unchanged apart from the basket's words (below) and `note()`: a note past `NOTE_LONG` (200 characters) is body
  size, as the books' paragraph rule has it (the plan-and-shops note is one).

The basket, true to its sources (the brief's wording to check), in Wide and in the dock:
- "The full basket" / "Full basket": `Household.subsistence()`. New line: the basket was nowhere on the page.
- "What they wanted to spend" / "Wanted to spend": `want()`; it was "A full basket would be".
- "What they planned to spend" / "Planned to spend": `planned()`, unchanged.
- "Spent at the shops, a head's share of the city's" / "At the shops, by head": `statementFor().shopping()`, family
  cells only, with the note `PLAN_AND_SHOPS`: the shops' figure is everyone's spending shared out by head, and the
  model keeps no figure between it and the plan. Nothing is computed in the screen.

## Calls taken (★ = Jerus may want another)

- ★ The fourth figure is "Owed to lenders", `Household.debt()` (cards and loans), not the picture's "They owe" (cards
  plus student loan): no getter holds the sum and the screen may not add it; the student loan keeps its own line in
  the middle column. Recommend: keep; a total-owed getter would be a model change.
- ★ The flow is the game's own (`HouseholdFlow.of`: the wage, the short funding, take-home, rent, the basket, the fees
  by part), 170 px tall (`DOCK_FLOW_TALL`), not the picture's five-node flow: the picture's drops the fees' parts and
  what funded the shortfall, which the model has. Recommend: keep.
- ★ The shops' figure says what it is, "At the shops, by head", not the picture's "Spent at the shops", which would
  read as this household's own spending. Recommend: keep.
- The middle column is WHAT THEY HAVE AND OWE, not the picture's WHAT THEY OWE: savings, shares, money abroad and the
  bonds are there too (every line kept).
- The picture's "Savings, net +$145" is not drawn: put in less drawn out is not a model figure. Its "Interest rate"
  and "Interest this month" are Wide's one line, "Interest at 34.4% a year" with its figure ("Interest at 34.4%"). Its "Surprise bills" stands in
  the middle column, where Wide has it.
- A line whose figure is nothing is named in one line across the card ("Nothing this month: Minimum paid, Surprise
  bills"), not drawn as $0; the notes run across the card under the columns.
- Brief names in the dock ("Cards and loans", "Minimum due"); Wide keeps its long labels. A share in WHERE IT GOES
  drops " of take-home" (the column says it).
- An outside kind's figures are "Money to spend" (`disposable()`) and "Left for the shopping" (`afterFixed()`), its
  statement's own lines; a tier's head has no four figures (a tier is many households: its flow and statement say it).
- ★ At 1536 x 864 the card does not fit (about 670 px in a room of about 600 for a family): the dock scrolls there and
  stops above the console, as the brief allows. Making it fit would mean dropping lines or shrinking type below the
  books' floor. Recommend: keep.
- The list keeps the words in view, not the pixel (KAN1's law, merged 12-13): the open cell's outline grows its row by
  1.6 px, and when that row is above the window the scroller moves 1.6 px so nothing in view moves. 12b reads it so.

## For the manual

People > Household money: clicking a household (a cell of the grid, a retired row, a kind outside the families, or a
tier's head) opens its books in a wide card beside the panel, over the map, without moving the list. The card shows
take-home, what is left this month, savings and what is owed to lenders; the month as a flow or as a statement; and
three columns: this month's shopping and how it was paid for, what they have and owe, and where the money goes. Click
another household to swap the books, the same one again or the × to close them. "Full basket" is what the basket
costs; "Wanted to spend" is the basket plus a share of income and wealth; "Planned to spend" is what of it they could
pay for; "At the shops, by head" is the city's shop spending shared out by head, not this household's own.

## The suite's budget

PanelPagesCheck 12b is new: 5.7 s on the laptop (timed in a copy, `System.nanoTime` around `householdDock`, a dozen
builders' load). It replaces section 12's panel-form passes over the books, which the dock made 12b's: the four family
cells opened, flipped to the statement and closed (6.0 s: 1.51 + 1.50 + 1.47 + 1.53), the tier's head clicked open
and shut (0.58 s, Wide's same block as the measure) and the three outside kinds opened (0.06 s). Wide still reads every
one of them in section 12. Net about 0.9 s less on the laptop; the assertions went from 1,668 to 1,632 (the panel's
duplicates of Wide's lines). 12b keeps its own cost down: the basket and the statement are read in the 958 pass
(one resize and one redraw fewer), the words and the faults once (the dock's width is the same at both heights), the
laptop's height measures the tallest kind (asserted the tallest at 958), and the × is pressed on the last card open.

KeptCheck adds one block to section 114, the household's books: one PanelBench frame at 1280 x 560, one month played.
It replaces UX20's panel case, which played the cell's and the tier's books for 16 months on KeptBench (2 books, the
flow half and the statement half, 4 months each), each month redrawn and compared with a page built new. The books
left that page, so it now does one draw. Net, KeptCheck plays 15 fewer months. On the box it ran 1,196 s next to
PanelPagesCheck with SAVE1's two checks running; that is not compared with a gate's time.

## Checks restated, by reality

- PanelPagesCheck 12b, "the list stays where it was": first written as the scroller's pixel within a pixel. After
  KAN1 merged (12-13, Kept holds the words in view), the open cell's outline grows its row 1.6 px above the window and
  the pixel moves 1.6 px so the words do not: right by KAN1's law. Restated as the words in the window keeping their
  height on screen (`PanelBench.wordInView`, `wordY`), which main still fails (the old card above the list moved them
  hundreds of px). A bound on the pixel by the run's change was tried and dropped: main passes it.
- KeptCheck UX20, "Household money in the panel, the cell's / the tier's books: the card and a SankeyPane are on the
  page": they are not, by design; they dock beside the panel. KeptBench has no frame to dock on, so its panel case now
  asserts the books are not on the page, and section 114 (the docked pages on real frames, beside Who pays, promises
  and Pull down) holds the household's books across a month through `PanelBench.docked`, `dockScroll`,
  `dockScrollTo` and `monthKeeps`, as PolicyBench reads Who pays. Wide's UX20 case is unchanged.

## Checks run and results

- Red before, on main: the account above (12b, 27 FAIL on the unchanged screen, every one a new law).
- On the gate box, 12-13 20:15, the final test code: PanelPagesCheck OK (12b and section 12 in both forms);
  KeptCheck only its known red (CKP1, Services in the panel, General care: 24 of 25 nodes kept). Section 114's new
  lines: the household's books dock under their key, a month keeps 369 of 369 dock nodes, the scroll stays at its
  pixel (177 before, 178 of a run of 353 after), and the same cell stays open. UX20's panel case (restated) is OK.
- The pick after merging main 89589fa9c (AP4, 0.9.330), on the box: 30 harnesses, 29 passed, and KeptCheck had only
  the same known red; batch-check exit 3. `--fast`: compile OK, Stale 0 firm, maps regenerated and committed.
- On the laptop, before the restatements: MoneyPagesCheck, FinancesPanelCheck, ConstructionPageCheck,
  PolicyPagesCheck and DrawnEdgeCheck OK. They share PageDock and PanelBench; since then PanelBench has only gained
  methods, and PageDock is unchanged. KeptCheck's laptop run also had 83's picture line and 108's chain picture red,
  both judged [known] (UIW1, the Sankey paint variance). Both were green on the box.
- The first-TextField benches are unaffected: Household money gained no TextField, and the dock's cards hold none.
- Pictures (never committed): `cbs\studies\2026-12-13\HHS1-pictures`. Before and after at 1536x958 and 1536x864, a
  family's cell open, taken on main bd978151e after the KAN1 merge. Also the 864 dock drawn whole, to show what scrolls.
- No ensemble: the diff touches only `ui/` and three harnesses. The model never imports `ui/`, so the default
  trace cannot move (contract, section 4, "the ensemble").
