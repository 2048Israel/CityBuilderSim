# UX27 — the bottom console drawn to its mockup

Jerus, 2026-12-03 morning, of UX14's console (0.9.260): "needs a polish, and
clean buttons, and this moment it feels off"; at 13:00, of the mockup: "yes
match the mockup but with liberty to improve it or match how the game actually
operates". Brief: `docs/queue/UX27.md` (restated at 4d87cbb45). Builder: UX27
(Claude Opus 5.5, desktop), cut from main at 0.9.266 (HT1-H2); main merged at
0.9.267 (SW3 with SW4). The target is UX14's `mock-01-console.png` (unfolded)
and `mock-02-console-folded.png` (folded), no new mockups.

## What changed

- **`ui/BottomConsole`** is redrawn inside the same shell (crown 110 px,
  shoulders 82 px, Jerus's confirmed shape, which ConsoleBench asserts):
  - **Doors are buttons.** One `button(icon, words, tail, look, tip, run)`:
    20 px tall, radius 6, an icon at 13 px, 11 px words, outlined; Borrow in
    the money fill (`#1d5799`), Buy back and "Rollover: same structure ›"
    plain. Each answers the pointer (lighter ground, brighter edge) and the
    press (the field's ground, the accent's edge), and rests again. The
    wing's chooser and a card's close are the same button with its icon
    alone (`iconButton`), named for a reader (`CHOOSE`, `CLOSE`).
  - **The quick-build wing has two labelled groups** with a hairline between:
    THE ADVICE · all three ≈ $X (Build Overview's own figure,
    `g.buildRunInvoice(BuildAdvice.run(shown))`) and YOUR LAST · ordered / on
    site / built most, then "More ›". Tiles are 36 px framed squares in the
    building's colour with its look, a count badge at the corner, the
    advice's marks (★, ▲) at the other, and the name under it on two lines.
    A tile still orders one through `ui.buildScreen.placeRun(Map.of(t, 1L),
    ...)`, as UX14's did.
  - **The money wing is a row of figures**: each cell a 9 px caption in the
    money blue, the figure at 15 px semibold, its sub-line at 9.5 px, cells
    split by hairlines and spread across the whole wing; RATED is the rating
    in the top strip's colours (`UserInterface.ratingColour`).
  - **The knob is a 36 px round button** with a chevron (down to fold, up to
    unfold); folded, the cap is 168 × 44 with the build icon left of the knob
    and the money icon right of it, as mock-02 draws them, either icon
    unfolding it.
  - **The cards** (the book, rollover, buy back, the wing's chooser, lenses)
    take the same buttons and a sentence-case title at 15 px; "Open in
    Finances › The book" is the card's head link.
- **`ui/BuildPanel`**: `consoleTile()` (the console's compact tile, its only
  caller `BottomConsole`) moves into `BottomConsole.tile()`.
- **`ui/ConsoleBench`** (UiSteadyCheck's console part): presses the chooser
  and the close by their accessible names; a new section, 6b, below.
- **`ui/PagePictures`**: pages `console`, `console-folded` and one per card
  (`console-debt`, `-rollover`, `-buyback`, `-settings-left`,
  `-settings-right`, `-lenses`), before the opening policies, whose popup
  would stand over the console; the opening policies' pages move down eight
  numbers.

## ★ Calls, each with its reason

- ★ **The shell stays as shipped** (crown 110, shoulders 82, the same path's
  curve): Jerus confirmed that shape at UX14 and ConsoleBench asserts it, so
  the polish is inside it. The cost is height: under the shoulders' edge
  (y 24 at the wings' outer ends) and above a 10 px foot (`FOOT`, asserted;
  the orchestrator's look at the first pictures found the doors 4 px off the
  window's edge) the wings have 76 px, so every line has a fixed height: the
  head 14; a tile 36 and its two-line name 22; a figure's caption 10, figure
  17, sub-line 11; a door 20.
- ★ **Two button looks, not one per door.** The money fill for the one door
  that adds money (Borrow), plain for the rest: mock-01 draws Borrow filled
  and the other two outlined, and Finances uses the same two weights.
- ★ **Rollover's door says the mode in words** ("Rollover: same structure ›",
  from `FinancesScreen.ROLLOVER_CHIPS`), where mock-01 printed "Dec 2106
  rolls: same structure ›": the date is NEXT DUE's, already a figure in the
  money wing, so the door carries only what it changes.
- ★ **YOUR LAST in a young town.** mock-01 shows a big city's last orders. A
  town with no orders this session and few sites would leave the group half
  empty, so it fills, in order, from the player's receipts ("ordered"), the
  city's own orders on site ("on site"), and then the kinds the city has
  built most ("built most", no badge; a click orders one more, as every tile
  does). All three are the game's own state; nothing new is computed.
- ★ **"all three ≈ $X"** is Build Overview's own figure for the advice's first
  three (`Game.buildRunInvoice` over `BuildAdvice.run`, as
  `BuildScreen.adviceTotal`), so the console and the page never disagree; it
  says "both" or "it" when the advice has two or one.
- ★ **RATED is a chip** in the top strip's rating colours rather than a bare
  figure: it is the one word-figure in the row, and the strip already teaches
  its colour.
- ★ **The "⋯" menus become a sliders icon button** at the wing head's right,
  framed like the others (mock-01's faint dots read as decoration, which
  desk chat named); a reader names it "Choose this wing and its figures".
- ★ **The card titles are sentence case at 15 px** ("The city's paper",
  "Rolling what falls due"), the top strip's and Finances' headings, where
  UX14's were small capitals; the wings' group captions stay capitals, as
  mock-01 draws them.
- ★ **The young town's pictures come from `PagePictures playtest 115`**
  (drawn at month 119), not slot 1: slot 1's save is format 67, which the
  floor (68) refuses. The big city is `playtest 2400`.
