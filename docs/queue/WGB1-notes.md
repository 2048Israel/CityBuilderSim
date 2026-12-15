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
- ★ The preview uses today's cost of living for next month's floor under a tie to prices: the month's move is a few hundredths of a percent.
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
