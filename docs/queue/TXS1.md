# TXS1 - the taxes, one place to manage each (and the staged tray that breaks the panel)

Jerus, 2026-12-13, desk chat, with five screenshots of Policy > Taxes:
"notice how hard and unintuitive it is to manage a specific tax", "the side
one screen is perfect, but getting to the side screen is purely by accident
basically", "and look at that" (the panel broken by a waiting change). A
fault a player hits, named by him: a launch row among the 12, given a lane at
once (Claude).

Pictures, outside the repository (a picture on main refuses the kept dry
runs): `C:\Users\Jerus\cbs\studies\2026-12-13\taxes-mockup.png` (the wanted
screen; the fonts and colours are the game's, the letter icons placeholders)
and `taxes-broken-tray.png` beside it (his broken shot). If he changes the
picture, the orchestrator mails the lane.

His rule for every screen drawn for him (12-13): "Basically let the batch
builder go off of yours but obviously do whats correct". The picture is the
starting point, not law. Where the game says otherwise, check the source, do
what is correct, and list each change in the ship file. What he asked for
himself stays: a plain way to each tax.

## Two ships

**TXS1-T first, alone** (it is a bug: ship it as soon as it is green), then
**TXS1** (parts 2 and 3). Each has its own ship file,
`docs/queue/TXS1-T-ship.md`, then `docs/queue/TXS1-ship.md`, and TXS1's
merge deletes this row.

## 1. TXS1-T: the staged tray breaks the narrow panel

`Pieces.stagedTray` (Pieces.java:6592) lays everything in one row: THE
BUDGET at minWidth 300, plus the buttons at 220, plus two 18 gaps, plus 36
padding, makes 592, and `Frame.PANEL_WIDTH` is 560. So one staged change in
the narrow panel widens the whole page:
- the tabs, the cards and Apply/Discard are cut at the right edge;
- "STAGED" shrinks to "...";
- the budget's caption lies over the chip.

Zoning, Promises > Schools and Research use the same tray.

The mend: stacked when narrow. The changes go first, then the budget line,
then Apply and Discard side by side. The check stages one change on each of
those pages at 560 and asserts that nothing is wider than the panel and that
no two parts of the tray overlap. It must be red on main first.

## 2. TXS1: a plain way to each tax

Today the side screen opens only from a part of the take's bar, the refund's
button, or a small "Profit >" link. A tax's own dial hides behind "Unlink,
set each". Wanted, as in the picture:
- One card, YOUR TAXES, with a row each for Profit, Sales, Wage and Property:
  - what the tax took, "- rate +", and a button "By sector >" (for Wage, "By pay band >");
  - the button or the row opens the side screen on that tax, and the row is marked while it is open.
- "Profit, sales and wage together" is the last row, in place of Link and Unlink.

## 3. TXS1: the side screen stays as he likes it, with two changes

The switch, the bars and a row that opens in place all stay. Two changes only:
- The tax's own city rate goes on top, so one tax is managed in one place.
- An opened row sets the sector's RATE: 15.00% -> 1.50%, "13.50 points under
  the city's 15.00%", with "Back to the city's rate". Today it reads "-13.50
  pts" and "it is 0.00 pts".
  - What is stored stays the offset, with its limits: this is display only, with no change to a rule, a figure or the save.
  - The tray's chip says the rate too.

## What must hold

- Every figure and (i) that stands now stays, unless a row replaces it. The
  tabs and Research stay. The wide sheet keeps working.
- No rule, figure, saved field or save format changes. A model figure is read
  through its public getter, never recomputed in the screen (CLAUDE.md, "A
  screen section"), and drawn through `Kept`.
- Files: ui/Pieces.java, ui/PolicyScreen.java, ui/ZoningScreen.java, the
  Promises and Research pages, PolicyPagesCheck and the new tray check.
  KAN1 (in flight) owns ui/Kept.java, ui/BottomConsole.java, KeptScrollReading
  and FrameBench, and touches ui/UserInterface.java: stay off them, and merge
  origin/main when KAN1 ships.
- UI-wide: a stranger's review at each "mends at". Before and after pictures
  of Policy > Taxes at 560 and wide, taken on the same main (the memory
  before-after-pictures-same-main), in each ship file.
