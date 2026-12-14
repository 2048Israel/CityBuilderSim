# TXS1-T - the staged tray fits the panel

The first of TXS1's two ships (docs/queue/TXS1.md, part 1), alone because it is
a bug a player hits: Jerus's shot of 2026-12-13
(`C:\Users\Jerus\cbs\studies\2026-12-13\taxes-broken-tray.png`), Policy > Taxes
in the panel with one sector's rate waiting.

## What was found

The brief's account holds, to the pixel. `Pieces.stagedTray` laid the tray in
one row: the changes (min 0), THE BUDGET (min 300), the buttons (220), two 18
gaps and 36 of padding, so 592 px at the least, and the panel is
`Frame.PANEL_WIDTH` 560. One staged change made the page column 594 px: the
column and the scroller stood 34 px past the panel's side, the tabs' flow 16 px,
STAGED was cut to "...", and THE BUDGET's words (wrapping in what was left) lay
over the chip. The same tray on Promises > Schools, Research and a zone's page
of the Land office's Zoning broke the same way. Wide it fits.

Red on main, before the mend (PolicyPagesCheck -Dpolicy.only=10 with main's
Pieces, PolicyScreen and ZoningScreen; the young town at month 47, 1,175
people, window 1536 x 864): 6 FAILED of 21. Taxes, Schools and Zoning in the
panel: "past the side by 34: VBox/Column", "past the side by 16: Row/Flow
(the tabs)", 12 to 14 faults each, and none stacked; wide, all three clean.

## What changed

- `ui/Pieces.stagedTray(chips, budget, apply, discard, info)` returns a
  `TrayPane`, a Region that lays the tray's four parts by the width it is given
  (content bias horizontal, so the form is settled in the layout pass, with no
  redraw). Where the widest change, THE BUDGET at its narrowest
  (`TRAY_BUDGET_MIN` 300) and the buttons' column (`TRAY_BUTTONS` 220), with
  their gaps, fit, it is the wide sheet's row: the changes, THE BUDGET, Apply
  over Discard. Where they do not, it stacks: the changes, THE BUDGET across,
  then Apply and Discard side by side, each half (`TRAY_STACK_GAP` 10). The same
  nodes serve both forms (Kept); `stackedAt(width)` says which.
- The caption, STAGED and its (i), is the first thing in the changes' flow in
  both forms, never shrunk.
- Past `Pieces.TRAY_CHIPS_SHOWN` (6) changes the newest six show, and the
  earlier ones are one chip, "+N earlier", first, whose tooltip reads "Also
  staged:" and each one's words (drawn through `Kept.tip`, so a draw that hands
  the chip back keeps it). Each still shows staged on its own dial.
- Pressed, the chip opens the fold (REV delta 2): the earlier changes' own
  chips, each with its ×, in the order moved, in a scroller under the newest
  held to `Pieces.TRAY_FOLD_MAX` (100 px, about three rows), inside the tray in
  both forms; the chip says "Hide 19 earlier" (`Pieces.earlierWords`), and
  pressed again the fold shuts. Every draw with earlier changes makes the fold,
  open or shut, so the same scroller and its place last from draw to draw
  (delta 3); the press shows it or puts it away without a draw. Whether it is
  open is the `TrayPane`'s own (`foldOpen`), so it stays open through the
  draws a × in it makes, and shuts when nothing is folded.
- The tray's parts carry `Pieces.TRAY_PART` (changes, budget, earlier, fold,
  folded) so the bench finds them without guessing at the layout.
- `ui/PolicyScreen.tray()` and `ui/ZoningScreen.tray()` call the one form; the
  mode switch (`ui.narrowNow()`) is gone from both.
- `ui/PolicyBench`:
  - `trayFaults()`: what of the tray or its page column (the head's tabs, the
    page's scroller) reaches past either side of the sheet (`Frame.PANEL_WIDTH`
    in the panel); which of its words are cut short; which of its parts lie over
    another, the parts being each chip, bar and button whole, and each word,
    (i) and icon outside them.
  - `trayOrder()`: the changes, THE BUDGET, Apply and Discard each there; what
    THE BUDGET draws (its words, bars and (i)) between the changes and the
    buttons, below and above stacked or right and left in the row; both buttons
    above the window's foot, never pushed into the outer scroll.
  - `trayChips()`, `trayWidths()`, `trayGiven(width)` (laid till the page's
    scroller follows the tray's height, a pass after it), `stageAll(map)`.
  - The fold: `trayEarlierTip()`, `pressEarlier()`, `trayFold()`,
    `removeTrayChip(words)`; the fold's chips are chips, measured as seen
    through its view (`seen`), and the fold is the changes' in trayOrder, never
    the page's scroller.
- `PolicyPagesCheck` 10, "the staged tray in the panel":
  - one change staged on Taxes, Promises > Schools and a zone's page (a 2%
    Retail zone made where the town has none), in the panel at the laptop's
    window, and Taxes laid wide too;
  - every sector's property rate staged a step on Who pays > Property (25), in
    the panel: six chips and "+19 earlier"; the tooltip after a draw; the fold
    opened, one change taken out by its ×, the fold shut (`trayFold`); then the
    pile laid wide with the tray given 800 px, the review's case, shut and open;
  - Research at section 8's end, where the 1900 town has a grant open.
  - Each: the tray lists what is staged, trayFaults and trayOrder are empty, and
    it is stacked or its row as its width says.
- `PolicyPagesCheck` 7 sweeps Promises' six sub-pages in the city of millions
  only (`fitsPromises(city, subPages)`); in the young town, its list and flow.
- `ui/PagePictures`: two pages, `policy-taxes-staged` and `-staged-wide`, Taxes
  with its first dial a step up, never applied.

## The review (REV-TXS1-T, gpt-6.3-astra, on e74e260fa: FIX, 2 P1 + 2)

1. P1, the chips grew without limit: 25 rates staged on Who pays > Property made
   13 rows and put Apply under an 864 px window. Mended by the six-chip cap and
   "+N earlier"; asserted by `trayOfMany` and trayOrder's foot.
2. The form switched on the panel alone, so a wide sheet of 800 px kept the row.
   Mended by `TrayPane`, which lays by width; asserted by the pile laid wide
   with the tray given 800 px (`trayGiven`; one change there, `trayNarrowWide`,
   until delta 2 asked for the pile), since no window narrows the wide sheet that
   far today (the stage holds the content to about 1,380 px; a 900 x 720 window
   still gave the tray 1,254).
3. P1, the bench read the right edge only and left bars and (i)s out. Mended by
   both edges, the bars and the (i)s in trayFaults, and trayOrder. Each new
   assertion red by mutation of `Pieces` (section 10 alone, the reds of 29
   assertions; Pieces restored and recompiled after each):
   - every part 40 px left: 5 red, "past the left side";
   - THE BUDGET boxed 10 px tall, its bars spilling onto the buttons: 10 red,
     "over each other: SegmentBar and ActionButton" and "THE BUDGET not between";
   - the caption's (i) moved 60 px onto the chip: 6 red, "over each other";
   - no budget: 11 red, "no budget";
   - no cap on the chips: 2 red, the chip list and "a button under the window's
     foot by 250";
   - the row whatever the width: 15 red, the form and the overlaps.
4. Section 7's two-window fit of Promises' sub-pages in the grown city was gone.
   Put back on section 7's own city of millions (no new town grown); the young
   town's sweep stays out, as section 9 sweeps it docked in the same town.

## The review's delta 2 (on 3579dfb2f: FIX, 2 P1)

Confirmed there: the six-chip cap at 864 px, one threshold for measuring and
laying out, the bounds checks, section 7's grown-city sweep.

1. P1, "+N earlier" hid the earlier changes' × (stage "Every school at once",
   then six schools' prices: the only way back was the shared dial, which
   clears all six). Mended by the fold, above.
2. P1, the chip's tooltip went through `tipFor`, outside Kept, so the draw that
   handed the chip back took it off (staging an eighth change lost the list).
   Mended by `Kept.tip`.
3. The pile at 800 px wide, asked for in the same section: added; the one
   change at 800 px went, the pile covering it.

Each new assertion red by mutation of `Pieces` (section 10 alone, 45 assertions
then; Pieces restored and recompiled after):
- `tipFor` for `Kept.tip`: 1 red, the tooltip after a draw;
- the press not opening the fold: 4 red, the fold, the × in it, the shut, and
  the fold at 800 px;
- the fold not held (`TRAY_FOLD_MAX` 100,000): 1 red, Apply under the window's
  foot with the fold open;
- the fold shut at every draw: 2 red, the × leaving the fold open, the shut;
- no chip cap: 9 red, among them the pile at 800 px.

## The review's delta 3 (on ca6b8f5cf: FIX, 1 P1 + 1)

Confirmed there: each × in the fold, the tooltip through the redraw, and the
layouts.

1. P1, the fold's place: opened, scrolled down, and the clock's first redraw or
   a × taken put it back at its top. The press built the fold's scroller
   outside a Kept draw (`Kept.of` hands out a fresh node there), so the next
   draw, whose scope had none to hand back, made another. Mended: every draw
   with earlier changes makes the fold, open or shut, in its own scope; the
   press only shows the last draw's or puts it away (`TrayPane.showFold`). The
   same scroller is handed back draw after draw, filed for Kept's hold of the
   words in view (`Kept.Places`, the page's `keepMenu` takes every kept
   scroller under the menu). Checked: scrolled to its foot, the fold's last
   change stays in view through a redraw and through a change above it taken
   out by its ×, its first out of view throughout.
2. The pile at 800 px had 24, the fold's × having taken one: that one is
   staged again before Wide is pressed, and the fixture asserts all 25.

Red by mutation, `Pieces` alone (the fold made only while open, the press
building it, as on ca6b8f5cf): 2 red, the fold's place through the redraw and
after the × (section 10 alone, 44 assertions; restored and recompiled after).

## Calls

- ★ The form is the width's (REV finding 2), decided in `TrayPane`'s layout.
  The first mend chose it by the panel, to keep a layout pass from changing the
  tray's height; a Region with a horizontal content bias reports its height for
  the width it is offered, so the scroller's height still follows it.
- ★ Six chips, the newest, and "+N earlier" first, rather than a scroll inside
  the tray: a scroller inside the stage's foot under the page's scroller is two
  wheels in one place, and the earlier changes still show staged on their dials.
  The fold (delta 2) is that scroller, but only while the player has opened it,
  held to three rows: the way to take one earlier change back.
- ★ The fold opens in place under the newest, not in a popup: it stays inside
  the tray's bounds, the budget and the buttons move down with it and stay in
  the window.
- The fold is made at every draw that has earlier changes, shut or open (delta
  3), rather than the press asking the page for a redraw: the tray has no hold
  on the page's draw, and a shut fold costs one flow and one scroller off the
  scene.
- ★ The caption stays STAGED, not the mockup's "1 CHANGE WAITING": the brief
  asks for the layout, and every word that stands stays unless a row replaces it.
- The caption and the changes share one flow, as in the mockup, in both forms,
  so the tray is one line shorter in the panel, where height is short. In the
  wide row STAGED now sits beside the first change rather than above it.
- The page's own measure (MoneyBench.faults) is not asserted with a tray up: it
  sweeps the window's scroller, which holds the tray, and takes page words that
  the page's scroller clips under the tray for words over words (seen on main's
  wide page, where nothing is wrong). The tray's own measure stops at the page's
  scroller; the page's fit is section 2's and 4's, unchanged.

## Checks

- PolicyPagesCheck 10 alone: all OK (44 assertions, 42 of them section 10's;
  twice). Delta 2's: 41; before delta 2: 29, and sections 7, 8 and 10 all OK.
- Delta 2's pick, the same 11 harnesses, on the laptop (the box held by AP14):
  ten all OK (PolicyPagesCheck 1311 assertions, PanelPagesCheck, the rest);
  KeptCheck red there under six lanes' load only: the two known SHADE_LEVELS
  lines, the saved-cities read's 600 s timeout (its worker had 0.0 s of CPU),
  a played-city fixture ("cannot pay for the best plot", the land office) and
  AllChecks' 7200 s limit. Rerun on the box once free (`tools/check-box.sh
  KeptCheck`, 710 s): suite OK, no line red, the known two included.
- Delta 3's pick, the ten on the laptop (`batch-check.sh --here`, the box on
  MSC1's dry run and CUR1's ensemble; the name TimingCheck pulls
  KeptTimingCheck too): suite OK, 11 harnesses, PolicyPagesCheck 1314
  assertions, section 10 at 42 in 4.8 s (delta 2's pick: 39 in 4.7 s). KeptCheck:
  on the laptop, running at the mends-at mail (the box's run was stopped by
  GM1's gate before it began).
- Red on main, before the first mend: 6 FAILED of 21 (above).
- `--pick` (11 harnesses: BondPremiumCheck GatewayCheck HouseholdFlowCheck
  HungerCheck IslandNetCheck IslandRailCheck KeptCheck PanelPagesCheck
  PolicyPagesCheck ResearchViewCheck TimingCheck), on the laptop (the box on
  AP4's dry run): exit 3, known red only: KeptCheck alone, its two lines the known "same picture at 3 months, to SHADE_LEVELS" (Household money and Sectors, The chain; docs/notes/known-reds.txt, UIW1), neither a page this batch draws; the other ten all OK.
- The pick's scope: leaves the simulation alone, so the pick at the gate; no
  dry run owed. Review line: not needed (no money, saves or threading); the
  brief asks a stranger's review (UI-wide), and REV-TXS1-T is it.

## Suite seconds

Added: section 10, 27 assertions in 5.4 s on the laptop (the first mend's was
2.6 s; the narrow wide sheet and the 25 rates are the rest; after delta 2, 39
assertions in 5.2-5.4 s, the fold's checks and the pile at 800 px in place of
the one change at 800 px; after delta 3, 42 assertions in 6.6 s where delta
2's section took 6.9 s on the same laptop at the same hour, its control: the
fold's place shares the tooltip's redraw, its scroll lays out the fold alone,
and the restaged change draws with Wide's press), and Research's
case at section 8's end on the town that section already grew (one page, one
change: about 1 s).

Replaced: section 7 swept Promises' six sub-pages in the panel at both windows
in both towns, and section 9 sweeps the same six, docked, at both windows in the
young town with the dock's key asserted too (`promiseDocked`). Section 7's
young-town sweep went: 12 assertions, 6.5 s on the laptop, timed in place. Its
sweep in the city of millions (6.1 s) stays, the review's finding 4: no other
section has that city. Net about 0.1 s less.

## Pictures

Before and after on the same main (6c29d0619; the before from main's Pieces,
PolicyScreen and ZoningScreen compiled over this branch's classes, the same
PagePictures), the playtest city at month 185, 1920 x 1080, in
`C:\Users\Jerus\cbs\studies\2026-12-13\txs1\` (never committed):

- `T-before-107-policy-taxes-staged.png`: Jerus's fault, reproduced (STAGED as
  "...", THE BUDGET over the chip, the tabs cut at Promises);
  `T-after-107-policy-taxes-staged.png`: stacked, inside the panel.
- `*-108-policy-taxes-staged-wide.png`: the row, STAGED now beside the chip.
- `*-089-policy-taxes-taxes.png` and `*-171-policy-taxes-taxes-wide.png`: the
  Taxes page with nothing staged, the same before and after.

## For the manual

Policy > Taxes, Promises > Schools, Research and Zoning: when the tray of
changes waiting has too little room for one row, as in the narrow panel, it
stacks - the changes, then the budget before and after, then Apply and Discard
side by side. With room it keeps one row. Past six changes the newest six show,
and the rest are one chip, "+N earlier", whose tip lists them. Press it to open
them under the newest, each with its own × to take just that change back, and
press it again ("Hide N earlier") to fold them away.
