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

## From the picture, as built
Kept current through every delta. Until the dry run of 2026-12-14 it stood in the ship file, whose headings
ship.sh limits to changelog, pending, queued, known-reds and cost. "Calls taken" above is the first build's.
Jerus's rule (12-13): the picture is the starting point; where the game says otherwise, the game's figures stand.
- "They owe" (cards plus student loan) is "Owed on cards", debt(), on the tile and in the column alike: no getter
  holds the sum; the loan has its line, and the worth takes both off.
- The flow is the game's HouseholdFlow (the fees by part), not a five-node flow. Where the month cost more than came
  in, its band says "Cost more than came in" and its centre "What the month cost": no getter says what paid it.
- "Spent at the shops" is "At the shops, by head": the city's shop spending shared by head, not the household's.
- "What they owe" is "What they have and owe": savings, shares, money abroad and bonds stand there too.
- "Savings, net" is not drawn: put in less drawn out is no model figure. The worth is "Worth, all debts off",
  HouseholdBooks.worth(): financialAssets() (savings, shares, money abroad, paper and bonds at their marks) less
  debt() and the student loan.
- "Card balance / behind" is two lines, "Hold a card balance" (the share of households holding one) and "Behind
  on payments": each share under its own name.
- "Interest rate" and "Interest this month" are one line, "Interest at R%", with its figure.
- A "Full basket" line is added (subsistence()); want() is "Wanted to spend", no longer "a full basket".
- A "Planned to spend" line is added (planned(), what of the want they could pay for). Where it held the plan below
  the want with no bill unpaid, the line's name says so, "Planned, capped": a label, not a sentence (WRD1). For the
  retired and those outside the families, the share of it is "Planned": their ledger keeps a plan, not a shopping bill.
- "Surprise bills" (emergencyBill()) moves from this month's column to the middle column, beside the savings and
  the cards: savings pay a surprise bill first, and the cards what the savings do not cover.
- The student loan, and money abroad, the city's paper and business bonds ("BONDS AND MONEY ABROAD"), each stand
  under their own head, under whichever column is shortest when the books open, and they stay there while the
  books are open: a month's rows coming and going never moves them. That keeps an ordinary family's books, and a
  well-off family's, in one frame.
- Money abroad is valued at the rate the worth marks it at, the month's closing rate, so the holdings add up to
  the worth's assets in a month the rate moves.
- The switch of the flow and the statement stands on the title's line, not on a row of its own.
- "Baskets got" is added (groceriesGot() of groceriesNeed()), and the shares' basis is named once, "Of take-home".
- Lines at nothing are named in one line across the card. A note stands in its column where it fits two of the
  column's lines, else across under the three.
- A card taller than its room scrolls, and the scroller stops above the console: at 1536 x 864 (598 px of room) an
  ordinary family's does, as the brief allows; at 958 only a ledger with every line at once does.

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

## REV-HHS1 (FIX, 7 P1 + 1 P2) and the mends, delta 2

Every figure now comes through its getter and says what that getter holds, no more.
1. Zero grouping. A holding is named among the lines of nothing only when both its local value and its face are
   nothing (`nothingIfBoth`): Kept abroad, City paper and Business bonds keep "$0 (US$2)" and "$0 ($2 of face)".
2. No Added/Drawn line: banked() and drawn() are the basket's own lines. No Worth total: netWorth() is savings less
   debt() alone, and a sum of the lines is no model figure. Bills come from Household.bills(), outside the families too.
3. The flow's short band says "Cost more than came in". Where the band closes into the take-home node, that node says
   "What the month cost" (`Sankey.Builder.relabel`, `HouseholdFlow.named`). Its figure is then the month's cost, not
   a take-home. Nothing names savings or loans: the statement is derived from the tier's totals, and no getter says
   what met the shortfall.
4. "Baskets got", groceriesGot() of groceriesNeed() at the last sale, is a line. The capped plan's note says a plan
   stops at what they could pay for and that what they ate is the baskets got. "Nothing funds" and "not bought" are gone.
5. The shares name their basis once, "Of take-home", with the statement's take-home (income less tax). They keep
   "They keep" only where a figure gives it (not outside the families).
6. The statement half at 958 is now measured: 12b asserts one frame on it too. 12c draws the fullest ledger the game
   makes (every line at once, all eight fee parts, a short month) at 1536 x 958 and at KeptCheck's 1280 x 560, on
   both halves: no faults, no spills, and it fits or the dock scrolls. ★ The fullest scrolls at 958 (cards 1,074 px
   on the flow and 1,122 on the statement, in a room of 692). The real cells of the fixture town fit on both halves.
7. The card line is two lines ("Card balance", "Behind on payments"). A docked row stacks its figure under its name
   where both do not fit, and column heads and tile captions wrap. `PanelBench.dockSpills` reads any name or figure
   past its fixed-width box.
8. KeptCheck section 114 makes every comparison UX20 made, on the docked books (`ux20Docked`), for the cell and the
   tier: four months on each half, each month against a fresh draw (`PageDock.drawFresh`/`putBack`), the switch,
   and the camera held through a redraw. This costs 18.1 s on the box: the 16 months UX20's panel case played
   before delta 1.

Restated by reality. REV-HHS1 7 put the columns at 145 px at 1280. The frame has a floor:
- At a 1280 x 560 window, the box lays the stage about 1,388 px wide (the Needs column starts at 1,266), so the
  card is 672 px and its columns 207 px. 6317d55a3's card line fit there.
- No window this harness can make gives less, but the books' own floor is PageDock.WIDTH (392 px, 113 px columns).
  12c draws them there through `PanelBench.dockAtLeast` and holds them to their spills only. At 392 the flow's labels
  and the statement's lines are not drawn, and no window reaches 392.
- That draw found the stacking's 2 px slack 5 px short (pixel snapping across a row's three nodes):
  `PeopleScreen.DOCK_ROW_SLACK` is now 8.

Red on 6317d55a3. The scratch tree was 6317d55a3 plus:
- the new PanelPagesCheck, KeptCheck, PanelBench and PageDock;
- the bare names `HouseholdFlow.COST_WORDS`, `PeopleScreen.BASKETS_GOT` and `OF_TAKE_HOME`;
- the `booksAt` hook.

PanelPagesCheck on the laptop gave 8 FAIL:
- items 1 (two lines), 2, 3, 4 and 5;
- item 7 on both halves at 392 (9 spills, "10 months" past the card's own box).

Items 6 and 8 are coverage the review found cut. 12c's fit and fault lines pass on 6317d55a3 too. 12b's statement-half fit was written after that
run, and UX20's docked comparisons (8) were not run on 6317d55a3. Both are green on the mended tree.

Suite cost of delta 2:
- PanelPagesCheck 12c: 3.8 s on the box. 12b's added checks are one more dockFit and word reads.
- KeptCheck section 114: +18.1 s on the box (item 8), which puts back what delta 1 had saved.

Checks, delta 2. These ran on the gate box after merging main f53e0174f (WRD1's records).
- The pick: 32 harnesses, known reds only, exit 1 from Stale's one firm finding. That finding is main's PW8, in
  UtilitiesHandler's call to DispatchRecord.firmKw(); neither file is in this diff.
  - KeptCheck: CKP1 only.
  - HomePowerCheck: premise (i), judged known.
- PanelPagesCheck (1,660 OK) includes 12b's statement-half fit, 12c at both windows and the 392 px draw.
- KeptCheck section 114 makes UX20's docked comparisons for the cell and the tier. All are OK: fresh draws at each
  month on both halves, the switch, and the camera held through the redraw.

## REV-HHS1 delta 2 (FIX, 4) and the mends, delta 3

1. Every figure through a model getter. The screen computed the take-home basis, the portfolio, paper and bond
   values, the stake in each company, the tax split and the student loan's months. They now come from:
   - `HouseholdAccounts`: `Statement.takeHome()`, `wageTaxOf()`, `contributionsOf()`, `rowWageTaxRate()`;
   - `HouseholdBalance`: `shareValue()`, `sharesValue()`, `stakeIn()`, `paperValue()`, `bondsValue()`,
     `studentMonthsToRun()`. Household.java, with 54 harness readers, is main's.
   The holdings getters write `financialAssets()`'s terms again rather than being read by it. That method is
   byte-identical to main's, so nothing a month runs changes. 12c and 12d hold `financialAssets()` to the savings
   and the getters' sum; 12d's family, with nothing abroad, no paper and no bonds, holds it to the cent. The
   statement check reads `takeHome()`, and the split law holds wage tax plus contributions to `tax()`.
2. Planned, not spent. For the retired and those outside the families, the share line is "Planned" and its long
   name "Planned spending takes" (`PeopleScreen.PLAN_SHARE`, `PLAN_TAKES`), in Wide too. 12b's outside kinds have
   nothing to spend in the fixture town, so its check drew no shares and passed on the old label. 12d forces a
   students' ledger with money to spend, and that check bites. The capped plan's note (`CAPPED_PLAN`) says the
   baskets got are the shops' groceries alone and a meal out feeds them as well: HouseholdBalance counts meals out
   in what was eaten. This corrects delta 2's item 4.
3. An ordinary family in one frame at 1536 x 958, both halves, in a room of 693 px:
   - Before, on 901984607 with 12d's family: the flow 786 px, the statement 846. Blocks: head 34, tiles 42, switch
     30, flow 244 or statement 305, gap note 34, columns and notes 365 (columns 124, 246, 124).
   - After: the flow 678 px, the statement 642. Blocks: 34, 42, 30, 244 or 208, then 294 (columns 124, 237, 214).
   - The student loan moves to the third column under "STUDENT LOAN", below the shares of take-home.
   - The dock's middle column drops "...borrowed this month": this month's column carries "Borrowed". Wide keeps
     both.
   - A note stands in its column where it fits two of the column's lines (`PeopleScreen.inColumn`, twice the
     width at SIZE_LABEL), else across under the three. A longer note in a 231 px column breaks the type floor:
     a paragraph of more than three lines must be SIZE_BODY.
   - The gap note (this household's ledger against the tier's totals) stands beside the switch, in place of its
     "says" label, not in a block of its own.
   - The statement's bar and key sit under the take-home in its left half. In the dock alone its lines keep 1 px
     above and below, not 3, and its heads 4 px above, not 12 (`PeopleScreen.tight`).
   - A household holding every listed company says "A slice of every listed company, all N." in one line, in
     Wide too.
   - ★ The flow half keeps 15 px to spare. The type is the bundled IBM Plex, so the box measures as the laptop.
   - The fullest ledger now takes 966 px on the flow and 919 on the statement at 958. It scrolls, as before (1,074
     and 1,122 px in delta 2).
   - 12d checks exactly that family: savings, a card balance and arrears, a surprise bill, a student loan being
     repaid, a share in every listed company, seven fee parts (no parking), and no bonds, paper or money abroad.
     It must be one frame on both halves, with no faults and no spills, and the loan a line under its head with
     "left to run".
4. The ship file says what holds: one frame for the ordinary family; the fullest ledger scrolls at 958; at 864 the
   card fits or scrolls; Worth removed. Its departures add "Planned to spend", Surprise bills' move and the student
   loan's move. Its cost names the display getters. `tools/cost.sh` counts their files as the model's, so it no
   longer says "model: untouched".

Red on 901984607. The scratch tree was 901984607 plus:
- this tree's PanelPagesCheck, PanelBench and the three model files (getters only);
- the bare names `PLAN_SHARE`, `SHOPPING_SHARE` and `STUDENT_HEAD`;
- `CAPPED_PLAN` holding 901984607's own text.

PanelPagesCheck (people-household) gave 5 FAIL there:
- the capped note;
- one frame on the flow (786 px) and on the statement (846);
- the loan under its head;
- the students' "Planned".

All five are OK on this tree. Item 1's getters do not exist on 901984607, so their laws are new coverage.

Suite cost of delta 3: 12d is new, 1.8 s on the laptop. The review asked for exactly that family, and no other
section draws it. 12c is 4.1 s on the laptop, as in delta 2.

Checks, delta 3. These ran after merging main 534be608f (MSC1).
- The pick is ALL: `HouseholdBalance.java` has 66 harness readers, past pick.sh's 50, and the gate runs the whole
  suite anyway, since HouseholdAccounts was already changed. Without HouseholdBalance, whose change is new getters
  alone, the pick is 43 harnesses. 41 of them ran on the laptop; the box was held by CUR1's reservation.
  LongPlaytest and BankCheck were left to the gate: neither reads the screen, the model's behaviour is unchanged,
  and the name BankCheck also runs CentralBankCheck (about 70 min here).
- That run found one red of this batch's. KeptCheck 114's docked statement differed from a fresh draw: the label
  beside the switch kept the gap note's wrap into a month without the note. `dockSwitch` now sets the wrap and the
  sizes both ways.
- MoneyPagesCheck's renderer fault was a D3D texture NullPointerException inside Prism, under the laptop's load.
- The rerun of KeptCheck, MoneyPagesCheck and PanelPagesCheck went to the box, which a gate (TXS1-T) took; it ran
  on the laptop. Exit 3, known reds only.
  - KeptCheck: the picture class (UIW1: Household money, and Sectors' chain, which this diff does not touch) and
    General care's node (CKP1). The docked books and statement equal fresh draws for the cell and the tier.
  - MoneyPagesCheck: all OK.
  - PanelPagesCheck: all OK. 12c took 4.1 s and 12d 2.1 s, on the loaded laptop.

## REV-HHS1 delta 3 (FIX, 3) and the mends, delta 4

1. The books' figures from the model, the screen formats. `HouseholdBooks`, a pure view model beside Household,
   puts the getters together: the shares of take-home (`taxShare`, `billsShare`, `feesShare`, `shoppingShare`,
   `keepShare`), `monthsOwed`, the ledger's gap (`ledgerTakeHome`, `ledgerApart`, `ledgerDiffers`), a tier's
   take-home (`tierTakeHome`, the row's take-home plus its vouchers), the plan below the want (`planBelowWant`,
   `planCapped`), `groceriesShort`, and a cell's part of the households and people. `HouseholdBooks.of(statement,
   ledger)` for a family, `outside(ledger)` for the retired and those outside the families. PeopleScreen's
   `shareOf(part, whole)`, which divided, is gone; `pct(share)` keeps its rounding words.
   Scope: "the People screen" is taken as the household books, docked and in Wide. The rest of PeopleScreen
   predates HHS1 and is not in this diff.
   The arithmetic left in the lines this branch adds to PeopleScreen, and why each is formatting:
   - a model share or rate as a percentage (`100 * own.revolving()`, `lateShare()`, `rate()`, `shutOut()`,
     `rowWageTaxRate()`, the contribution rate);
   - `pct` and `stakePct`: a share in words ("under 1%", one decimal under 10%);
   - `toDollars`, x 1000: the model's thousands as dollars;
   - presence tests (`> .005`) and `tierLine`'s `< .005`: a figure that rounds to nothing is left out;
   - tone thresholds (`burden > .35` and `.25`): a colour;
   - geometry: the tiles', halves' and columns' widths, a figure's fit in its column, the flow bar's parts;
   - counts: the companies held and listed, for the shares' note (names, no money).
   The months of cover are `HouseholdBalance.monthsOfCover()`, as before.
2. The capped plan is a label. With a plan held below the want and no bill unpaid, the planned line is named
   "Planned, capped" (`CAPPED_PLAN`; Wide's long name "What they planned to spend, capped at what they could pay
   for"), not a sentence across the card: Jerus's WRD1, a label where a label will do. The shops' note is shorter
   ("The shops' line is the city's spending shared by head, not theirs alone."), so it stands in its column.
   12d's ordinary family now plans 0.6 of its want with no bill unpaid, the short month the review named, with the
   same seven fees, card debt and student loan.
3. The ship file says what holds: only a family has all three parts (the retired and the outside kinds the
   figures and the columns, a tier's head the month); savings pay a surprise bill first and the cards the rest
   (`Household`'s card shock: `emergencyBill = fromSavings + financed`); at 1536 x 864 the room is 598 px and
   the ordinary family's card scrolls on either half, measured by a new line in 12d.

Measures, ordinary family with the capped plan, 1536 x 958, room 693 px:
- on 3a1376160's screen: the flow 732 px, the statement 696 (columns 124, 255, 214, then the note across, 348);
- on this tree: the flow 660, the statement 624 (columns 158, 255, 214; the shops' note in its column, 276);
- at 1536 x 864 on this tree: the statement 624 in a room of 598, scrolling, the scroller stopping above the
  console. The flow keeps 33 px to spare at 958.

Red before. 3a1376160's PeopleScreen compiled apart (javac into its own folder, first on the classpath) with this
tree's PanelPagesCheck, PanelBench (its `booksShare` shimmed to the base's `shareOf(share, 1)`) and model.
PanelPagesCheck (people) gave 4 FAIL there: one frame on the flow (732 px) and on the statement (696), and the
capped label in 12c and 12d. All four are OK on this tree. The shares check is OK on both: the getters preserve
the shown figures, as the review found, so it is new coverage.

Suite cost of delta 4: 12d took 2.7 s on the laptop with its 1536 x 864 line, from 2.1 s.

Checks, delta 4, after merging main 62ae0bda8 (GM1). The box was held by HA1-CLOCK's gate, so these ran on the
laptop.
- `batch-check.sh --fast`: compile, maps, Stale (0 firm) and tree are all clean.
- PanelPagesCheck and MoneyPagesCheck: all OK.
- KeptCheck: exit 4. Three reds are known: UIW1's picture class (Household money, Sectors' chain) and General
  care's node (CKP1). One is new by the record: "Retail's The month page, wide … the same picture at 3 months,
  to SHADE_LEVELS (2)". It is not this batch's. Its signatures are equal at every month, and one month's pixels
  differ by 508 in the band 36,376 to 1214,586. CUR1's tree, which has none of this diff, gave the same red on
  this laptop two minutes later (492 and 509 pixels, 36,369 to 1214,584). That is UIW1's paint-variance class on
  a fourth Sankey page. The docked books and statement equal fresh draws.

## REV-HHS1-c (FIX, 2 P1 + 4 P2) and the mends, delta 5

1. Lost lines.
   - (a) The worth is back in Wide and the dock: "Worth, all debts off", `HouseholdBooks.worth()`, is
     `financialAssets()` less `debt()` and `studentDebt()`. Main's was `financialAssets()` less `debt()` and said
     nothing of the loan. The ship file's "the model keeps neither figure" is gone.
   - (b) "Short $X a month, with N of savings behind it" is in the books of every kind.
     - Families: the matrix's `monthsOfCover()` (5 args).
     - The retired: their matrix cell's `monthsOfCover()` (4 args), through `RetiredHousehold.formerTier()`.
       Their `tier()` is null, so the review's `(families, hh, shape, tier)` needs the former tier.
     - Everyone else: against a full basket, as the grid measures them (`afterFixed() - subsistence()`), the
       savings over that by `cover()`'s rule (`HouseholdBooks.coverOf`).
     - `HouseholdBooks.of`/`outside` carry the shortfall and the cover, and `PeopleScreen.shortNote` words them.
2. One frame for a well-off cell.
   - 12d gives the ordinary family money abroad, paper and bonds, each paying, and a small card balance.
   - The holdings leave the middle column for a block of their own ("BONDS AND MONEY ABROAD"). That block, and
     the student loan's, goes under whichever column is shortest by `tallOf`, the tallest first.
   - The switch stands on the title's line.
   - At 958 the well-off card measures the flow 682 and the statement 646 in 693 (columns 247, 289, 241). The
     ordinary card measures 687 and 651 (columns 158, 274, 214).
   - 12c's fullest ledger measures 810/763, from 966/919.
   - Tried and dropped: the card lines as a block of their own. The best placement of five blocks over these
     heights still leaves a 271 px column, so it gained 2 to 5 px and was reverted.
3. One name for `debt()`: "Owed on cards" on the tile and in the column. The share line is "Hold a card balance".
4. 864 and the width.
   - The card follows the window: `PageDock.show(page, cards, width, resized)` keeps a redraw, run on the
     stage's width and height. 12d narrows 1536 x 958 to 1400 with no month drawn: the card is the width a draw
     gives at once.
   - The flow's height is taken from the room: `booksFlowTall`, measured and drawn once more at fit, between
     110 and 170. For this family it changes nothing. `Sankey.tallFor` gives the drawing at least one label
     height per node in its fullest column, so 12d's flow is 204 px plus 40 for the heads and foot, whatever
     the room.
   - ★ The statement at 864 is 651 in 598, not the 594 the review expected. The switch row's 30 px did go.
     But the gap note sat beside the switch, and with the switch on the title's line it takes two lines of its
     own under the who-line (head 77, from 34 + 30). The worth line that 1a restores adds 19.
   - The brief lets the dock scroll at 864 ("At 1536 x 864 too if it fits; otherwise the dock scrolls there").
     12d now holds 864 to 12b and 12c's rule: one frame, or the scroller stops above the console.
   - Getting under 598 would take about 50 px more. Each way of finding them drops or squeezes something: the
     four figures, the card's padding, or the gap note into a column, where its five lines break the type floor.
5. KeptCheck's UX20 panel case plays one month with the cell open and outlined and compares the page with one
   built new.
6. The pictures are retaken after the mends, outside the repository.

Red before. Five one-site mutations of this tree, compiled apart (javac into target/rb, first on the classpath;
the tree and target/classes untouched). PanelPagesCheck (people, Household) gave 10 FAIL, each on its own check:
- every block under the middle column: ordinary 758/722 and well-off 870/834 at 958;
- no worth line: 12b's and 12d's worth checks;
- the tile "Owed to lenders": the one name;
- `followStage` a no-op: 744 wide narrowed against 679 drawn;
- no cover outside the families: the retired's and the students' notes.
All are OK on this tree. KeptCheck's new month is a comparison, with no mutation that would leave the rest standing.

Suite cost of delta 5: 12d 6.3 s on the laptop, from 2.7 s. That buys 864 on both halves, the narrowed window,
the well-off family and two outside kinds' notes.

Pictures, delta 5 (`cbs\studies\2026-12-13\HHS1-pictures`, never committed; the first build's are in `first-build\`).
Both pairs are on main ece4ac632, month 302 of PagePictures' playtest, with the most common household open. In
that played city the family's card is one frame at 1536 x 864 too, on the flow: its flow has few labels, so it is
drawn shorter, from the room (`booksFlowTall`). 12d's family has more labels and cannot shrink.

Checks, delta 5, after merging main ece4ac632 (QUEUE.md only). The box was gating TXS1-B, so these ran on the laptop.
- `batch-check.sh --fast`: compile, maps, Stale (0 firm; the one firm finding, 12d's javadoc left above the new
  helpers, is mended) and tree are all clean.
- `batch-check.sh --here PanelPagesCheck MoneyPagesCheck KeptCheck`: exit 3, known reds only.
  - PanelPagesCheck and MoneyPagesCheck: all OK.
  - KeptCheck's three reds are delta 4's: UIW1's picture class (Household money, Sectors' chain) and CKP1's General
    care node.
  - UX20's panel case month with the cell open is OK. Section 114's household books took 18.9 s on the laptop.
    The new month was not timed apart: it is one month and one page built new, like each of UX20's months.
- Main then took TXS1-B (0.9.336: Taxes' page, a line of Pieces, KeptCheck's Taxes dials), merged at 91014a9a4. It
  touches nothing the books draw. `--fast` after it is clean; the three harnesses above ran before it.

## REV-HHS1-c round 2 (FIX, 1 P1 + 1 P2) and the mends, delta 6

1. A block keeps its column (P1, Kept). `dockColumns` placed STUDENT LOAN and BONDS AND MONEY ABROAD at every draw,
   under whichever column `tallOf` found shortest. The month's own rows come and go, so an ordinary month could move a
   block, or swap both, at the clock's redraw, as new nodes under a new scope.
   - Mend: PeopleScreen keeps the placement per open household (`placedFor`, `placed`). A block is placed when the
     books open, or when it first shows, and stays in that column until another household opens or the dock closes.
   - Proof (12d, well-off at 958): the books open with none of THIS MONTH's five rows that come and go and no
     baskets, so the holdings go under THIS MONTH (column 0). The next month brings all five rows (Food voucher,
     Could not fund, Drawn from savings, Borrowed, Put into savings). The month after has none again. Both are
     drawn by the clock's redraw, and each block keeps its column and its very nodes (`PanelBench.dockBlockAt`).
   - The cost: a block that stays can leave the month's tallest column taller than placing it again would. In the
     five-row month the columns are 305/304/214; placed fresh they were 278/304/241. The flow card is 698 in 693,
     and its scroller stops above the console; placed fresh it would be 697, which scrolls too. The statement is
     662 and fits. 12d asserts that month by the brief's scroll rule and prints its measures.
2. Money abroad at the closing rate (P2). The Kept abroad line was valued at `getExchangeRate()`, the opening rate,
   but `financialAssets()` marks it at the closing rate.
   - Mend: `HouseholdBalance.abroadValue(c)` is `financialAssets()`' own term, as `paperValue()` and `bondsValue()`
     are. `paperRows` reads it and does no arithmetic but formatting.
   - Proof (12d, well-off, closing rate 1.25 x the opening): savings, `sharesValue()`, `abroadValue()`,
     `paperValue()` and `bondsValue()` sum to `financialAssets()` to 1e-9. The card's holding lines sum to its
     dollars within their rounding: $13,109. Kept abroad reads $3,046, the closing rate's, not $2,437.

Red before. Two one-site mutations of PeopleScreen, compiled apart (javac into target/rb2, first on the classpath;
the tree and target/classes untouched). PanelPagesCheck (people, Household) gave 2 FAIL each, both on the new checks.
- The placement reset at every draw: the five-row month swaps the blocks (the loan to column 0, the holdings to 2)
  as new nodes, and the month after puts them back, again as new nodes.
- The opening rate for Kept abroad: the lines sum to $12,499 against $13,109, and Kept abroad reads $2,437.
All are OK on this tree.

Suite cost of delta 6: 12d took 8.7 s on the laptop, from 6.3 s. That buys a month the rate moves, two months drawn
by the clock and the five-row month's measures on both halves. No other section draws a month whose rows change
under an open card.

Checks, delta 6, on 0e1d9e325. Main has not moved since TXS1-B (0.9.336).
- `batch-check.sh --fast`: compile, maps, Stale (0 firm) and tree are clean.
- `batch-check.sh PanelPagesCheck MoneyPagesCheck KeptCheck` on the box (it ran beside CUR1's checks): exit 3,
  known reds only.
  - PanelPagesCheck and MoneyPagesCheck: all OK. 12d took 8.9 s on the busy box.
  - KeptCheck's one red is CKP1's General care node, which is known. Section 114's household books, and UX20's
    panel month with the cell open, are OK. The two UIW1 picture reds that delta 4 and 5 saw on the laptop did
    not come up on the box.

REV-HHS1-c round 3: SHIP. Its one small point, financialAssets() summing the five getters so they could never drift,
is not taken. That sum would change financialAssets()'s order of addition, and the getters clamp the rate and the
ratios at zero. Proving main's traces byte-identical would take a run of its own, and the ship file's
"financialAssets() is byte-identical to main's" holds as it is. 12d holds the five to financialAssets() to 1e-9.
Main was already in (TXS1-B, 0.9.336, 8dbf4fe7f), so the dry run needed no merge.

## The dry run, 2026-12-14
- The first start (`cbs-gate-HHS1-OYsBVGAj`) stopped at the records: the ship file had a `## from the picture`
  heading, which ship.sh does not know. That section is now the notes' "From the picture, as built".
- The second (`cbs-gate-HHS1-CT58K78t`) had one new red, NewGameCheck 19 (NGR1). `PeopleScreen.booksFlowTall`
  and `placedFor` held the last city's state after a new city opened. The check is right: the placement is a
  household's of the last city, which a new city's household under the same cell key would inherit, and the
  flow's height was converged on the last city's card. Mend: `forget()`, which `anotherCity()` calls, resets both,
  and `placed`, to the first city's start. Red before: the dry run itself, naming exactly those two fields.
- On a3d7b6789, on the box: `batch-check.sh NewGameCheck PanelPagesCheck KeptCheck` exit 3. NewGameCheck passes all,
  19 included; PanelPagesCheck all OK; KeptCheck's one red is CKP1's known General care node.
