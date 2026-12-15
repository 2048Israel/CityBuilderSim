# WGB1 notes: Policy > Wages, the offer card's credit line, the taxes' together row

Brief: `docs/queue/WGB1.md` (sections 1 and 2 his screenshot of Policy > Wages, 2026-12-14; section 3 his borrowing
screenshots; section 4 his three taxes pictures). Display and preview only: no rule, no save, no month changed.

## What was found (on main, before any change)

**1. The wage line's names on top of each other.** `PolicyScreen.Line.rows()` placed names in the order they were
given, the first row each fits, and the last row took whatever was left with no room test. A probe laid the line out
(`PolicyBench.layLine`, the line built in a Scene): with the picture's five marks (adult alone $22, binds from $15,
unskilled $20, going rate $22, average $41) names overlapped in 32 to 60 of the 120 orders at 480 and 590 px; with a
tighter cluster in all 120. Credit's bank rules use the same Line.

**2. "Workers lifted 0".** `FloorView.lifted` came from `PolicyPreview.floorMoveAt`, which compares where wages walk
to (targets), while `LabourMarket.advanceMonth` holds every wage at the floor the next month. A young town, the
unskilled band half-filled (tightness 2): wage 0.1039, its target 0.1273, the floor 0.0765, a staged floor 0.1156.
The page said 0 lifted and the payroll unchanged; the month pays 0.1156 to every unskilled worker.

**3. "+2.43 pts for asking this much".** Every home quote's `rateBefore` is `debtManager.getRate()`, the short end;
`DebtQuote.creditImpact()` subtracted it from the auction's stop at the bond's own term, so the term premium was
called the price of the ask. FundingPageCheck's town: Build's 20-year bond said +0.83 for asking, the land office's
+0.88; the bills +0.04 and +0.09. `rateBefore` keeps its meaning (CreditCheck, DebtMoneysCheck, the booked receipt
read it); a new figure carries the comparison.

**4. + on "Profit, sales and wage together" cut a rate that sat apart.** The row stepped the together key from
`TaxPolicy.getIncomeTaxRate()` (the staged Profit once they part), and `stage(EVERY_TAX)` dropped the three own keys:
15.00 / 15.75 / 15.00, then +, gave 15.25 all three, and the tray one line. PolicyPagesCheck asserted that behaviour
(REV-TXS1-B delta 2: all three a step over the staged Profit); it is restated.

## What changed

- **The line** (`PolicyScreen.Line`): names kept by worth (the order given, the first most worth keeping) as long as
  the kept set lays out in `LINE_ROWS`, laid by position, each in the first row it clears by `LINE_NAME_GAP` (the
  fewest rows any layout can use). A name that cannot be kept is hidden, and its tick carries it as a tooltip, as
  `apartNames()` does. `LINE_ROWS` 3 → 4.
- **The floor's hold** (`PolicyPreview.floorHoldAt`, `wageNextAt`; `FloorView`): next month's wage per job at a
  floor is `advanceMonth`'s two lines (the walk a twelfth of the way, then the floor's hold), held to the month by the
  check; the people paid under the staged floor today, their pay today and next month, the payroll next month at both
  floors, and those the market was taking there anyway. The Wages rows: "Workers raised to the floor next month" ("paid less" for a
  lowered floor), "Their pay next month", the anyway line, "The payroll, next month", then the year rows as before.
- **The credit line** (`Game.rateAskingNothing`, `DebtQuote.creditImpact(double)`, `askPoints`, `termPoints`,
  `ASK_NOTICED_POINTS`, `ASK_DEAR_POINTS`; `Pieces.offerCard`, `Pieces.askColour`): the stop against the same paper at
  the same term with nothing asked (`DebtManager.fairYield` at no face, Borrow's figure; plus the call's cost for
  callable paper, as `auctionNow` adds it). Computed when a card is drawn, not in the quote: a quote is run in the
  month and in every advice reading, and one more curve each would cost the month.
- **The together row** (`PolicyScreen.partedRates`, `eachSteps`, `stepEach`): once the three have parted, staged or
  applied, its - and + step each on its own key from where it stands staged; held when any is at the end it steps
  toward; one back at the city's rate is unstaged, as its own row's step leaves it. Its words say "moves each rate
  one step, keeping the gaps" while they are apart.

## Calls taken (★ design)

- ★ Names kept by worth, laid out by position: the order the screen gives the marks is the order of worth (wageLine's
  order unchanged, so the average is the first to go to a tooltip on a crowded line). Recommended: keep.
- ★ `LINE_ROWS` 4: the picture's five marks are all drawn, in every order, at 480 and 590 px (PolicyPagesCheck); the
  line grows by one row's height.
- ★ A cut name lives in its tick's tooltip, as the young-town cluster's fifth name does at 480 px.
- ★ Next-month rows above the year rows, not instead of them: the floor's hold is what the player sees first; where
  wages walk to in a year still matters for a floor that binds.
- ★ "Workers paid less next month" for a staged floor under the floor in force (the same figure, its true name).
- ★ Plain words (the contract's new rule, 12-14, merged before mends): this batch's new lines say "paid the floor",
  "settle", "rising to", not "held", "walk", "taking them there"; main's older sentences are left to WRD1-A.
- ★ The anyway line is a words-only row of the effects list, shown only when the staged floor is over the floor in
  force and some of those lifted were heading there anyway.
- ★ "The city's own payroll" keeps its label (KeptCheck reads it).
- ★ `wageNextAt` mirrors `advanceMonth` rather than calling into LabourMarket: the brief leaves the wage rule alone.
  PolicyPreviewCheck runs the labour market's month at each floor from the same wages and holds the two equal.
- ★ The credit line's words: "+X pts for asking this much" is the ask's alone; when the term costs more, "N years add
  Y pts over the short rate: a shorter term costs less"; past `ASK_DEAR_POINTS` (0.25), "ask for less and it falls";
  nothing moved, "unchanged by this ask". I read the brief's "tells the player to ask for less when the term is the
  cost" as: ask for less when the SIZE is the cost, a shorter term when the term is.
- ★ Its colour is the ask's cost (good under 0.05 points, warning to 0.25, bad past it), not the rate's verdict; the
  rate line above keeps `rateColour`.
- ★ Dollar paper (no auction) has no "nothing asked" figure here: the line gives the rate alone. No offer card shows
  dollar paper today.
- ★ The together row, apart: held at an end rather than clamping the one at its end (which would close a gap). One
  rate for all three stays the opened card's dial, unchanged.

## Checks

- PolicyPreviewCheck and PolicyPagesCheck green on the laptop at 563365466 (parts 1 and 2); FundingPageCheck green on the
  box, 302 assertions (part 3); PolicyPagesCheck green on the box, 1394 assertions, 270 s (part 4).
- Each new check red under its own one-site mutation, in a scratch worktree, one box run (the tree and target/ untouched):
  M1, no row test in the names' layout: 6 reds, PolicyPagesCheck (Wages > The floor in both towns, Credit > Bank rules,
  both sizes). M2, `wageNextAt` without the floor's hold: 7 reds, PolicyPreviewCheck. M3, `askPoints` against the short
  end: 7 reds, FundingPageCheck section 8. M4, the together row never parted: 5 reds, PolicyPagesCheck (and a Discard
  with nothing staged stopped the section: those presses now discard only what is staged, e7d9f8d28).
- FundingPageCheck prints `java.nio.BufferOverflowException` on the JavaFX thread 12 times on the box, in sections 1 to
  3, from Monocle's headless framebuffer (`Framebuffer.composePixels`), on the clean tree as on the mutated one; no
  assertion reads it and the harness is green. Not this batch's: noted for whoever owns the box display.
- The pick is ALL (Game.java, 275 readers): the whole suite comes at the dry run on the box. Before mends, the 26
  harnesses that read the classes changed (PolicyScreen, PolicyPreview, FloorView, PolicyBench, FundingBench, Pieces,
  BuildScreen, the land office): known reds only, run on the box and then the laptop when TOUR2's dry run took the box:
  25 green; KeptCheck's three reds are known-reds rows (CKP1, Services > Health; UIW1, "the same picture at 3 months" on
  Household money and Sectors > The chain), new-reds empty.

## For the manual

- Policy > Wages: the line under the dial now never draws one name over another; a name with no room is in its tick's
  tooltip. The floor's card gives what the floor does next month (the workers paid under it today, their pay next month,
  those whose wages rise past it on their own, those it keeps up as their wages fall, the payroll next month) above where
  wages settle in about a year. Under the tie to the average wage it gives the floor the month will strike (at most 70%
  of the average).
- Build > Funding, the land office and the Bank's preferred offer: the line under each card sets the yield struck
  against the same paper at the same months left with nothing asked, so its points are what the size of the ask costs;
  it gives what the term adds over the short rate, names a shorter term only when the card offers one that costs less,
  says when to ask for less, and its colour follows the ask's cost.
- Policy > Taxes: with the three income rates apart, - and + on "Profit, sales and wage together" move each a step and
  keep the gaps; they stop when one reaches its end. The card opened under the row still sets one rate for all three.

## Left for Jerus

Nothing waits on him. The manual is not this batch's.

## Delta 2: REV-WGB1 on 4da24d3b1, its six mended

The review's class behind 1 and 2: the preview re-implemented next month instead of asking the month. Mended at the root.

1. **Today's group, by band** (P1). `PolicyPreview.floorHoldAt` counted the jobs whose wage next month differed at the two floors, so a wage
   under the staged floor walking past it ($20 heading to $30, $21 staged: $21.20 unaided) left the count and the words, and one over it falling
   toward it ($22 toward $12: $21) was counted as raised. Now `FloorHold` carries today's group (the posts filled paid under the staged floor today,
   as the month strikes it), split into those passing it on their own (`passing`), those it raises whose targets are over it (`anyway`) and the rest;
   those paid over it today falling under it (`falling`) are apart from the group, in the payroll's change. Wages: "Workers paid under the new floor
   today", "Their pay next month", one line ("rise past it next month on their own: $X at either floor" / "were rising to $X anyway"), "Kept at the
   floor as their wages fall" when anyone does, then "Everyone else above it".
2. **The tie's reset** (P1). `LabourMarket`'s month through functions of its figures: `marketTarget`, `wageStep` (advanceMonth's walk and max()),
   `floorSetAt`, `tieShareSetAt` (setMinimumWage's), `floorStruck` (followAverageWage's, the 70% cap); the three methods call them, the same
   expressions in the same order (behaviour unchanged). `PolicyPreview.floorNextAt` and `wageNextAt` read them in the month's order: the dial set,
   the tie struck on the average wage, the step. A floor staged at a $40 average under the tie now previews $28; `FloorView.tieWords`: "Tied to the
   average wage, the floor can be at most 70% of it: $28.00 from next month."
3. **Remaining months** (P2). `DebtQuote.termMonths()` is the auction's months (a reopened 20-year line with 216 left reads "18 years").
4. **A cheaper term only among the real choices** (P2). `DebtQuote.Baseline` (nothing asked, and the cheapest shorter choice), `Game.askBaseline(q,
   choices)`, `GapFunding.termsInMonths(way)`: Build and the land office pass the card's dropdown terms, the Bank's preferred offer none. The line
   gives the measured spread ("20 years add 2.40 pts over the short rate") and names a term only where one is cheaper: ": 5 years cost 1.51 pts less".
5. **The callable spread kept** (P2). `Game.tinySaleQuote` keeps a callable sale's call terms (callable, the first call month): an empty quote
   books nothing, so only the baseline and `callSpread()` read them.
6. **The knob** (P2). `PolicyScreen.Line`'s knob is mouse-transparent. `PolicyBench.layLine` takes a knob, and `hoverTick` picks as a Parent picks
   (the last child first, the mouse-transparent passed over with all it holds) and reads the tooltip reached.

Calls (★):

- ★ The month Game plays is the reference: `PolicyPreviewCheck.theMonthHolds` plays `Game.simulateMonths(1)` on fresh copies of the played city
  (slot 14 of the scratch folder), three wages set by hand around a staged floor half-way between the targets; within `HOLD_TOLERANCE` (1%) where
  the month's own moves enter (the cost of living and the bands' tightness move before the wages walk; the preview reads today's).
  Delta 3: the cost of living is now read as the month moves it, and the fixed-figure checks are exact again beside the played month.
- ★ (Withdrawn in delta 3.) The preview used today's cost of living for next month's floor under a tie to prices.
- ★ No shorter term named for callable paper: its call at another term is not the card's to quote. A shorter bond choice is priced at its
  benchmark line's months left, and named by the card's term.
- ★ Months in words: whole years as years, else months ("213 months").
- ★ The falling row and the tie line appear only when they say something.

Checks (delta 2):

- Green: PolicyPreviewCheck on the box (all passed); FundingPageCheck, 309 assertions; PolicyPagesCheck, 1396 (the knob's
  hover at both widths); AuctionCheck (the tiny callable sale). Stale: no firm findings.
- The month against the preview (`theMonthHolds`): the floor and every job's wage within `HOLD_TOLERANCE`, the furthest
  0.059% apart at F and 0.095% at the floor in force; the payroll's move 299.04 previewed, 300.78 played. The tie: one
  job (2,383 filled) paid half the average under a floor at 40% of it, the dial staged at the average: the month struck
  0.06009 at a share of 0.700 where the preview put it, every wage within 0.155%, the group that job and nobody else.
- Each new check red under its own one-site mutation, its classes compiled apart and first on the classpath (the tree
  and target/classes untouched), on the laptop: M5, the group by the two futures again: 2 reds, PolicyPreviewCheck (the
  wage passing F left the group; the falling one counted as raised). M6, `floorNextAt` without the tie: 4 reds,
  PolicyPreviewCheck (the struck floor, its line, the wages, the group's pay). M7, `termMonths` without the auction's
  months: 1 red, FundingPageCheck (the reopened line's 18 years). M8, a shorter term always named: 4 reds,
  FundingPageCheck. M9, `tinySaleQuote` without the call terms: 1 red, AuctionCheck. M10, the knob taking the mouse:
  2 reds, PolicyPagesCheck (both widths).
- The trace does not move: LabourMarket's month calls the same expressions in the same order, and nothing else in the
  month changed. No ensemble.

## Delta 3: REV-WGB1 delta 2 on 64f98d492, its four mended

The same class, one step further: every input the month uses before it strikes the floor goes through the month's own
functions, and the capped dial is what the page describes and projects.

1. **Next month's cost of living** (P1). `LabourMarket.updateCostOfLiving`, both forms, through `livingTargetAt`,
   `costOfLivingNext(index)`, `costOfLivingNext(index, expected)` and `floorIndexedAt` (holdTheCashFloor's); `baseWage`,
   `marketTarget`, `cashAt`, `floorForCash` and `floorStruck` take a cost of living, the old forms passing today's (the
   same expressions, order and guards). `Game.strikeTheFloor()` is startOfMonthUpdate's last lines, extracted unchanged:
   the cost of living moved on the price index and expected inflation, then the tie struck. `Game.costOfLivingNext()`
   makes the same choice of form and reads the result without moving it. `PolicyPreview.floorNextAt` indexes the floor
   and strikes the tie at it; `wageNextAt` and `floorHoldAt` take each job's target at it. A $21 floor indexed to $21.02
   now counts the worker paid $21.01.
2. **The exact checks back** (P1). `theFloorsHold`'s twin again runs the month's labour on fixed figures, and checks
   exactly the cost of living where `costOfLivingNext()` put it, the floor, every job's wage and the bill.
   `theMonthHolds` adds the played city twice:
   - ON FIXED FIGURES, on two copies: the floor set, `strikeTheFloor()`, `advanceMonth` on today's posts and hands.
     Every figure is exact: the cost of living, the floor, every job's wage, the bills at F and at the floor in force,
     the group, those passing and those falling.
   - PLAYED, on two copies with `simulateMonths(1)`: the cost of living and the floor are exact. Every job's wage, posts
     or none, is exactly the step from today's wage toward the month's own target at the previewed floor, with the
     preview's base, so the preview parts from the month only by the refreshed multiples. Wages are within
     `HOLD_TOLERANCE` (1%) for every job, and the payroll's move is within `HOLD_TOLERANCE` of the move.
   - The tie is checked the same two ways.
3. **The capped dial everywhere** (P1). `PolicyPreview.floorCappedAt(g, floor)` is the floor the dial holds: under the
   tie, the share held to its bounds; otherwise the dial. These read it:
   - `FloorView.held()` and `heldNow()`, and the share over the average and over the going rate;
   - the job rows' year, `floorMoveAt` and `cityPayrollAt`, which take targets at it;
   - the gauge's staged words, the "moves" line and the card's floor row, which print it.

   At a steady average, the dial at the average and at 1.5 averages read the same everywhere: 70%, one floor, one
   year, one city payroll, the same card.
4. **Each count its own share** (P2). `FloorView.ofFilled(count)`: the under and falling rows print their count over
   the posts filled, and "0" before.

What the preview cannot know, and why. Before the month reprices labour, SimulationEngine's updatePopulation refreshes
three inputs, in this order: strikeBuildersCrews, updatePopulation, updateJobs, then repriceLabour on the posts, the
supply by band and the licensed heads.
- Next month's posts: what the work ahead and the businesses offer.
- The supply by band and the licences, after the month's births, deaths, moves and schooling.
- The fill, after the month's hires and moves.

All three come out of the month's own play, so the preview reads today's. That covers the bands' tightness and licence
multiples, hence each job's target, and the posts filled the payroll is weighed at. Nothing else: the cost of living,
the floor and the step are the month's own functions, read in its order.

Checks (delta 3):

- PolicyPreviewCheck, green on the laptop (31 s). On fixed figures, every figure is exact. Played:
  - the cost of living (1.057597 to 1.058225) and the floor (F 0.24270 indexed to 0.24284) are exact;
  - the month's targets are at most 0.906% from the preview's (the refreshed multiples);
  - every wage at F is exact, and the furthest at the floor in force is 0.065% off;
  - the payroll's move was 301.31 previewed and 300.72 played (0.197% of the move);
  - the tie: 70% of the average at both dials, every card row the same, the furthest wage 0.106% off.
- Green on the laptop: PolicyPagesCheck, LabourCheck, WageLadderCheck, StaffingDrawCheck, PopulationCheck,
  OpeningPoliciesCheck, WantedPostsCheck, ExpectationsCheck, MonetaryCheck, PolicyOpenCheck, DiscoveryCheck and
  ReadPathCheck.
- Each new check turns red under its own one-site mutation, compiled apart and first on the classpath (the tree and
  target/classes untouched). The red counts are PolicyPreviewCheck's.
  - M11, `floorNextAt` without the cost of living's move: 17 reds, among them the job paid between F and F'.
  - M12, `wageNextAt` at today's cost of living: 3 reds, every job's wage, fixed and played.
  - M13, `floorCappedAt` uncapped: 2 reds, the two dials reading differently and the card's rows.
  - M14, the falling row with the group's share again: 1 red.
  - M15, `Game.costOfLivingNext()` without expected inflation: 19 reds.
  - M16, `FloorView.held()` as the uncapped dial: 2 reds.
- The trace does not move. The month calls the same expressions in the same order: `strikeTheFloor` is an extraction,
  and the new functions return what the old lines assigned. No ensemble.

## Delta 4: REV-WGB1 delta 3 on 3836c2aa0, its three mended

One rule covers them: the page shows the floor the month will strike, never the raw setting.

1. **The knob and its zone** (P1). `PolicyScreen.wageKnob(view, moved)`: while a floor is staged, `FloorView.held()`; otherwise
   `heldNow()`, which under the tie to prices is the floor in force exactly. `wageZones(view, top)` gives the line's zones and
   `zoneOf(zones, at)` the one a figure stands in. `PolicyBench.wageKnob(g, floor)` reads where the knob stands, its words and
   its zone. Example: the played city tied to its $86 average with a $95 going rate. The dial at the average or at 1.5 averages
   puts the knob at $60, in "never binds"; the raw settings would stand in "binds in a glut" and "binds when hands are short".
2. **Equal floors read unchanged** (P1). `FloorView.nextUnchanged()` is true when the staged dial and the floor in force give
   the same floor next month (`PolicyPreview.floorMoves()`). The card then has one row, "Workers paid under the floor:
   unchanged", with no count, pay, "anyway" or falling row; the payroll rows read the same before and after.
3. **"At least the floor"** (P2). `FLOOR_CAVEAT`: "a wage under the floor as staged is paid at least the floor from next
   month. A wage the market was raising toward it gets the raise sooner; a wage rising past it next month on its own is paid
   what the market pays, at either floor, and is counted apart." The year's sentence now reads "a wage whose target is over
   the floor is not moved".

Calls (★):

- ★ With nothing staged, the knob is at `heldNow()`, not at the floor in force. After Apply under the tie, the floor in force
  keeps the raw setting until the month strikes it, so the knob shows the floor that will be paid. The "THE FLOOR" tile and
  the card's head still give the floor in force, which is the model's figure today.
- ★ Equal floors read "unchanged" (the review's first choice), rather than counting the group apart from the payroll's
  change. The group is the people whose pay the floor moves, and two equal floors move nobody's.

Checks (delta 4):

- PolicyPreviewCheck, green on the laptop (35 s):
  - at both dials the knob is at $60, the same as `held()`, with the same words, in "never binds";
  - fixture: the raw settings stand in other zones;
  - applied at the average and staged at 1.5 averages, both strike the same floor; the card says unchanged, with no count,
    pay or falling row; the knob is the same staged and unstaged, and not at the average the floor in force reads;
  - the caveat's words.
- PolicyPagesCheck, green (311 s): on the drawn line the knob is at `heldNow()`, and when staged at `held()`.
- Each new check turns red under its own one-site mutation; the red counts are PolicyPreviewCheck's.
  - M17, the knob at the raw setting again (`staged()`, `floor()`): 2 reds.
  - M18, `nextUnchanged()` always false: 1 red.
  - M19, the caveat's old words: 1 red. PolicyBench is compiled with it, because the caveat is a constant and is inlined
    where it is read.
- Nothing in the month changed (display only). No ensemble.

## Delta 5: REV-WGB1 delta 4 on 32fa70562, its three mended

Words and labels only; the model is unchanged.

1. **Each figure names its date** (P1). `PolicyScreen.floorFigures(view, moved, founding)` makes all the floor figures the
   Wages page prints. Where the floor in force as set and the floor the month strikes from it print differently
   (`datesDiffer()`), each figure says which it is: "$40 set", "$28 from next month". The figures are THE FLOOR,
   OF THE GOING RATE (next month's share with its zone), the count's tile, the head of AGAINST THE AVERAGE WAGE and its
   ticks, the dial card's head, the knob ("the floor $28 from next month") and the line on what the dial moves ("set at
   $60, the floor is $28 from next month"). The Policy overview's wages tile does the same: "the floor as set", and the zone
   it binds in from next month. The knob stays at the floor the month strikes. `PolicyBench.floorFigures(g, floor)`
   reads the figures.
2. **The count says whom it counts** (P1). `LabourMarket.isPaidTheFloor` counts everyone paid up to 2% over the floor as
   set (`PINNED_TOLERANCE`), anyone paid less included. `FloorView.paidUpTo()` is that limit, and `holdsWords`: "2,383
   workers are paid $87 or less, 2% over the floor as set." The tile is "PAID THE FLOOR OR LESS", captioned "workers paid
   $X or less", and the verdict line says "paid the floor or at most 2% over it". In the played city's tie fixture, those
   2,383 are paid half the average, $43: neither the $86 set nor the $60 from next month.
3. **One zone boundary** (P2). The knob's zone is `FloorView.zoneAt()`, `zoneOf()`'s boundary (`PolicyScreen.wageZone`),
   where a floor exactly at the going rate binds in a glut. The check takes its zone names from the same function and
   asserts at equality, a hair over it and around where the floor starts to bind.

Checks (delta 5):

- PolicyPreviewCheck, green on the laptop (30 s).
  - Applied at the average with nothing staged: "$86 set | a month · $60 from next month | 90% set | 63% from next month:
    never binds | AGAINST THE AVERAGE WAGE · 100% set · 70% from next month | $86 a month set · $60 from next month | the
    floor $60 from next month".
  - Tied to prices, nothing is dated.
  - The count's words and its limit are exact, in the twin and in the tie.
  - The zones at the going rate itself and a hair either side.
- PolicyPagesCheck, green on the laptop (297 s): PAID THE FLOOR OR LESS on the page; nothing dated where the setting is the floor.
- Each new check turns red under its own one-site mutation; the red counts are PolicyPreviewCheck's.
  - M20, no dates (`datesDiffer` false): 2 reds.
  - M21, "they are paid the floor itself" again: 2 reds.
  - M22, the line's old boundary (the going rate in the last zone): 1 red.
- Nothing in the month changed. No ensemble.

## Delta 6: REV-WGB1 delta 5 on 2c0250157, its three mended

Words, labels and the line's layout; the model is unchanged.

1. **One limit, the same words everywhere** (P1). `FloorView.PAID_LIMIT` is "paid up to 2% above the set minimum" and
   `NEAR_LIMIT` is "paid more than 2% and up to 10% above the set minimum". Both are built from `PINNED_TOLERANCE` and
   `NEAR_FLOOR`, the limits `LabourMarket.isPaidTheFloor` and `isNearTheFloor` count by. They are not compile-time
   constants, so every reader takes them at run time.
   - The tile's title is `PAID_LIMIT` in capitals, wrapped where the tile is narrow. Its caption is "workers, $87 a month or
     less: 7% of the workforce".
   - The sentence under the knob: "2,383 workers are paid up to 2% above the set minimum: $87 a month or less." Where
     nobody is: "Nobody is paid up to 2% above the set minimum: unskilled work goes for $X."
   - The near block: "N are paid more than 2% and up to 10% above the set minimum", then "N are paid up to 2% above the set
     minimum. The 12% of the workforce paid just above that come next: ..."
   - The verdict line names the same limit.
   - The Policy overview's THE FLOOR cell always gives the unskilled wage. It said "the unskilled job is paid it" of a job
     paid under the floor.
2. **Dates are decided on everything printed** (P1). `PolicyScreen.datesDiffer(view, set, next)` dates the figures when
   any of these print differently: the money, either share of the going rate (`FORMAT.pct` and `pct0`), the share of the
   average wage, or the zone (`view.zoneAt`). `FloorView.overGoing(cash)` and `overAverage(cash)` give the shares.
   Every caller passes the view: the figures, the knob's words, the average's ticks and the overview's tile.
3. **A zone too narrow for its name** (P2). `Line.layoutChildren` measures each zone's name against its room. A name that
   fits is drawn and its bar has no tooltip. A name that does not fit is hidden and goes to the zone bar's tooltip, never
   drawn cut. `PolicyBench.ZoneView` carries `shown`, `nameWidth` and `tip`. `PolicyBench.layZones` lays out a line alone.

Checks (delta 6):

- PolicyPreviewCheck, green on the laptop (30 s).
  - The two limits' words.
  - The count's words in the twin and in the tie: "workers are paid up to 2% above the set minimum: $X a month or less".
  - Two floors a billionth either side of the going rate, and of where the floor starts to bind, print the same money
    and share but are dated: two zones.
  - A pair found by search prints the same money and zone but a different share, and is dated: "$29 30% / 33% against $29
    30% / 34%". A pair that prints the same everywhere is not dated.
- PolicyPagesCheck, green on the laptop (338 s with PolicyPreviewCheck).
  - The tile, its caption and the near sentence name the limits, in both cities.
  - Every zone's name is whole or tipped, in both cities.
  - A line 560 px wide whose last zone is 10.7% of it gives "binds when hands are short" to that zone's tooltip.
  - The dated layout: the city of millions, the floor tied to the average wage and set at it ($171 set, $120 from next
    month), at 1920 and 1536. In the panel, nothing cut or overlapping, every FloorFigures string on the page, the knob
    at $120, every zone's name whole or tipped.
- Each new check turns red under its own one-site mutation, run alone. Two runs of one harness at once share
  `target/checks/NAME.log` and print each other's reds.
  - M23, dates on dollars alone (`datesDiffer` money only): 2 reds in PolicyPreviewCheck, the zone pair and the share pair.
  - M24, every zone name drawn whatever its room: 1 red in PolicyPagesCheck, the 560 px line.
  - M25, "Nobody here is paid it" again: 1 red in PolicyPreviewCheck.
  - M26, "paid it" in the near sentence: 2 reds in PolicyPagesCheck, one in each city.
  - M27, the tile's title PAID THE FLOOR OR LESS again: 2 reds in PolicyPagesCheck, one in each city.
- Nothing in the month changed. No ensemble.
