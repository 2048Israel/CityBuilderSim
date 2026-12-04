# UX27 — the bottom console drawn to its mockup

Jerus, 2026-12-03 morning, of UX14's console (0.9.260): "needs a polish, and
clean buttons, and this moment it feels off"; at 13:00, of the mockup: "yes
match the mockup but with liberty to improve it or match how the game actually
operates". Brief: `docs/queue/UX27.md` (restated at 4d87cbb45). Builder: UX27
(Claude Opus 5.5, desktop), cut from main at 0.9.266 (HT1-H2); main merged at
0.9.267 (SW3 with SW4), 0.9.268 (UX23-C) and 0.9.269 (UX16). The target is UX14's `mock-01-console.png` (unfolded)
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
    site / built most, then "More ›". Tiles are 32 px framed squares in the
    building's colour with its look, a count badge at the corner, the
    advice's marks (★, ▲) at the other, and the name under it on two lines,
    whole: `twoLines` drops a generic last word ("Small Childcare Centre"
    is "Small Childcare"), else its last whole word and any "&", "of" or
    "and" left hanging ("Magnetite Mine & Concentrator" is "Magnetite
    Mine"), before it would cut one with an ellipsis.
    A tile still orders one through `ui.buildScreen.placeRun(Map.of(t, 1L),
    ...)`, as UX14's did.
  - **The money wing is a row of figures**: each cell a 9 px caption in the
    money blue, the figure at 15 px semibold, its sub-line at 9.5 px, cells
    split by hairlines and spread across the whole wing. Each cell is as wide
    as its widest line measures in its font (`cellWidth`), and the wing shows
    the player's chosen figures in order while they fit: all five at 1920 and
    at 1536, where a fixed 120 px cell had dropped the fifth. RATED is the rating
    in the top strip's colours (`UserInterface.ratingColour`). The three
    lines stand on fixed baselines in a 34 px block (`Lines`,
    `FIGURE_LINES`; a gauge's four in 56, `GAUGE_LINES`), each at its own
    height: a line pinned to a box of 9 or 10 px had its descenders cut.
  - **Nothing stands within 8 px of an edge** (`PAD`; Jerus, 16:10: "some
    words are right on the edge, and sometimes outside, which is
    unprofessional"): the wings run from `WING_TOP` (30) to `PAD` over the
    foot; a wing's head stands `HEAD_EASE` (30) in from its outer end, where
    the shoulder curves down over it (on the left the whole wing, so its
    rows keep the head's line); the wing's chooser stands at its inner end
    beside the knob, where the crown is high; folded, the icons stand `PAD`
    under the cap's shoulders. `pastInset()` finds any word or door nearer
    than `PAD` to the outline, the foot or an open card's edge.
  - **A thin line along the crowned edge** (Jerus, 16:10: "a little border
    would suit it nicely, something minimalist"): 1 px of the accent at
    `LINE` (.42) opacity along the crown and the shoulders, not the foot,
    with a 4 px inner highlight of white at .05 under it, clipped to the
    shell; no glow. The cards take the same accent line as their border.
  - **The knob is a 36 px round button** with a chevron (down to fold, up to
    unfold); folded, the cap is 168 × 44 with the build icon left of the knob
    and the money icon right of it, as mock-02 draws them, either icon
    unfolding it.
  - **The cards** (the book, rollover, buy back, the wing's chooser, lenses)
    take the same buttons and a sentence-case title at 15 px; "Open in
    Finances › The book" is the card's head link. The book draws each piece
    as a row of four cells like the wing's (COUPON with its issue yield, LEFT
    with its time to run, A MONTH, IF CLOSED NOW) under its kind and date and
    its Buy back. The card is laid out again whenever its body's height
    changes: it stands outside the layout (unmanaged), so a body that grew
    after the first pass had left it 3 px short until the next redraw, which
    UiSteadyCheck found on `console-debt`.
- **`ui/BuildPanel`**: `consoleTile()` (the console's compact tile, its only
  caller `BottomConsole`) moves into `BottomConsole.tile()`.
- **`ui/ConsoleBench`** (UiSteadyCheck's console part): presses the chooser
  and the close by their accessible names; two new sections, 6b and 6c,
  below.
- **`ui/PagePictures`**: pages `console`, `console-folded`, one per card
  (`console-debt`, `-rollover`, `-buyback`, `-settings-left`,
  `-settings-right`, `-lenses`), then `console-gauges` (gauges beside
  lenses) and `console-swapped` (money left, quick build right), before the
  opening policies, whose popup would stand over the console; the opening
  policies' pages move down ten numbers. Under each console picture it
  prints `pastInset()`'s line ("inset 213-console: nothing within 8 px of an
  edge"), so any city's run checks its own console.

## ★ Calls, each with its reason

- ★ **The shell stays as shipped** (crown 110, shoulders 82, the same path's
  curve): Jerus confirmed that shape at UX14 and ConsoleBench asserts it, so
  the polish is inside it. The cost is height: between `WING_TOP` (30, `PAD`
  under the shoulders' edge where a head starts) and `PAD` over the foot
  the wings have 72 px: the head 12, a tile 32 and its two-line name 23, a
  figure's block 34, a door 20, with 2 between. They sum to 70-71, for a
  screen at 125% or 150% rounds every box up to its pixels (a 22 px line is
  22.4 at 125%): the first sizes, at 72 exactly, stood the doors 6.4 px off
  the foot on this laptop.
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
- ★ **The "⋯" menus become a sliders icon button** at the wing's inner end,
  beside the knob, framed like the others (mock-01's faint dots read as
  decoration, which desk chat named; at the head's right end, as first
  drawn, the right wing's stood under the shoulder, within 8 px of the
  edge); a reader names it "Choose this wing and its figures".
- ★ **A long tile name loses a generic last word, not its middle.** Two
  lines of 64 px at 9.5 px hold most names; past them `twoLines` drops the
  last of Centre, Station, Plant, Service... ("Small Childcare Centre" is
  "Small Childcare", "Community Health Centre" stays whole), then the last
  whole word and a hanging "&" or "of" ("Sulphide Leach & SX-EW Plant" is
  "Sulphide Leach"), and only a single word too long for a line takes an
  ellipsis. ConsoleBench asserts every
  template's name is whole; the tile's tip and reader name keep the full
  name.
- ★ **The border is the accent, faint, on the crown only**: the shell's foot
  is the window's, so a line there would draw a rule along the screen's
  edge; the cards, which float, take the line all round.
- ★ **The card titles are sentence case at 15 px** ("The city's paper",
  "Rolling what falls due"), the top strip's and Finances' headings, where
  UX14's were small capitals; the wings' group captions stay capitals, as
  mock-01 draws them.
- ★ **The young town's pictures come from `PagePictures playtest 115`**
  (drawn at month 119), not slot 1: slot 1's save is format 67, which the
  floor (68) refuses. The big city is `playtest 2400`.

## ConsoleBench (UiSteadyCheck's console part)

- The chooser and a card's close are pressed by the names a reader hears
  (`BottomConsole.CHOOSE`, `BottomConsole.CLOSE`), no longer by the glyphs
  "⋯" and "×"; RATED's choice is its plain label (the tick is an icon now);
  the quick-build card's title is "Quick build", the lenses card's "Map
  lenses". The three debt-card checks prove the same facts from the cells:
  after the piece's kind and date, COUPON, its coupon and "issue yield X"
  (" real" for an inflation-linked bond), LEFT, its face and time to run; A
  MONTH and its coupon, IF CLOSED NOW and the gain; the bill's COUPON reads
  "discount" over its issue yield, and nothing reads "Rate ".
- **New section 6b**, "the console's doors": at 1920 and 1536, Borrow, Buy
  back and Rollover stand `BUTTON_TALL` (20) on one line; the quick-build
  tiles are `TILE` (32) squares on one line; nothing in either wing stands
  within `PAD` (8) px of the window's foot or outside the shell. At 1920,
  Borrow, Buy back, a tile, the chooser and the knob each look different
  under the pointer and pressed and rest again (`KeptBench.hover`, and
  `Node.setPressed` by reflection, beside it in ConsoleBench). Folded, the
  build icon and then the money icon each unfold the console with the map's
  place and zoom unchanged.
- **New section 6c**, "nothing in the console within 8 px of an edge": at
  1920 and 1536, `pastInset()` is empty for the wings as they open, folded,
  with each card open (the book, rollover, buy back, either chooser,
  lenses), and with the wings gauges | lenses, money | quick build and
  lenses | gauges. Shown red by mutation at 1920: Borrow pushed `PAD` down
  and THE ADVICE `PAD` up are each found, and the console is clean again
  after. Every template's name is whole on a tile (`nameWhole`). The big
  city is not built in the harness (2,400 months); its pictures print the
  same check (below).
- Shared pieces: nothing in `ui/Pieces`, `ui/Kept` or `KeptCheck` changed.
  `BottomConsole.button`, `iconButton`, `link` and `twoLines` are the
  console's own; `TimeChart.textWidth` and `TimeChart.fit` are read as they
  stand (unchanged by UX23-C, 0.9.268).

## The trace

The traced playtest (`LongPlaytest` with `-Dplaytest.trace`) on main at
638be585e (0.9.268) and on this branch (its console work, before merging
0.9.269) wrote eight byte-identical files (t-month, -borrow, -house, -pop,
-bank, -bonds, -build, -labour: equal md5s), LongPlaytest green on both.
The diff is `ui/` only (`git diff origin/main -- src/main/java
':!src/main/java/ham/citybuildersim/ui'` is empty after the merge too), so
the playtest does not move and no 80 is owed.

## Pictures

`docs/studies/ux27/` (its README): before and after, the young town
(playtest month 119) and the big city (month 2,406), at 1920 × 1080 and,
after, at 1536 × 864. PagePictures printed "nothing within 8 px of an edge"
under all ten console pages of both cities at both sizes.

## For the manual

(Not this batch's to publish; for the next edition.)

- The console's money wing: five figures, each with a line under it; the
  rating in the top strip's colours. Its doors: **Borrow** opens the
  borrowing form over the map, **Buy back** the first piece's buy-back (or
  the city's paper when there is none), **Rollover** the card that chooses
  how what falls due rolls; its words say the mode in force.
- Quick build: **The advice** (the advice's first picks, with the total of
  all of them as Build's Overview counts it) and **Your last** (your orders
  this session; before any, the city's own orders on site, then the kinds it
  has built most). A click on a tile orders one; the map chooses its site.
- The sliders button at a wing's corner chooses the wing and its figures.
  Folded, the console is a small cap: the knob or either icon unfolds it.
