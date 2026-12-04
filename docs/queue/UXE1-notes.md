# UXE1 - no word at or past a drawn edge: notes

Built 2026-12-04 on `batch/UXE1`, cut from 0.9.274 (`30f6d8a1c`), by one Opus session; the brief is `docs/queue/UXE1.md`.
Jerus, 2026-12-03, on UX27's console: "loving it, just some words are right on the edge, and sometimes outside, which is
unprofessional". **Interface only:** no model change, no save change, nothing the month runs; the playtest's trace is the same, so
no ensemble is owed (`moves_playtest=no`). `★` is a design choice Jerus may overturn.

## 1. What was found

- **The flags' words** (`ui.TimeChart.drawFlags`, every chart since UX23-C): the last flag's words had room to
  `plotRight + AXIS_W`, into the right axis's gutter, and past the canvas where no axis stands (`NO_AXIS_W` is 14), cut by
  `fit()`'s ellipsis. Main's own drawing, put back as a mutation (section 4), reads "Bough…", "Paid $1.0M…", "Bought $1.0M of t…";
  main's wide fund chart chops "Bougl" at the canvas (`docs/studies/uxe1/fund-worth-wide-before.png`). The same chart drew the
  basket's mark word always to its line's right ("ba" at the last month) and a band's name up to `plotRight + AXIS_W - 4`.
- **The toast over the console**: the toasts were lifted over the borrow ticket alone. UX27's console (110 px unfolded) reaches
  the toasts' corner at 1920 x 1080 on the map by 1 px (the shell ends at 1529, the corner starts at 1528), beside a panel by 281 px
  (the shell to 1809), and at 1536 x 864 everywhere. Main's toast at 1536 on the map: [1216, 811, 268 x 37] over the shell
  [346, 754, 876 x 110]; at 1920 beside the panel: [1600, 1027, 268 x 37] over [703, 970, 1106 x 110] (mutation 3, section 4).
- **Quick build's row past its wing** (the orchestrator's addition, Jerus's 1928 city at 16:10): the row counted its tiles and
  never its captions' words, so the advice empty ("THE ADVICE · nothing to suggest") and three of YOUR LAST put More and quick
  build's chooser past the seam, over the money wing's "MONEY AND DEBT" and its DEBT / GDP (his crop: "1[icon]0.6%").
- **The wings unlaid after a window's resize** (main's; found by section 5 once it counted cut words). Shrink the window from
  1920 x 1080 to 1536 x 864 and every word of both wings stands 0 x 0 at its wing's corner, the icons piled there, and stays so
  through every later draw while nothing else changes: main's classes and the branch's alike (a scratch probe, the same steps on
  each; `docs/studies/uxe1/console-after-resize-before.png`). Traced: JavaFX forces a request for layout on the stage's pane
  when its own children move in its parent's pass, and that request stops at the clean BorderPane over it, so the pane stands
  "needs layout" where no pulse looks. A managed node's request climbs past that regardless; the console's shell and wings are
  unmanaged (placed by `lay()`), and theirs stop at the first parent not clean. Something managed in the stage asking clears it.
- **A kept label's width carried into its next role** (this batch's own, found the same way before it shipped): the empty
  advice's words stood under the caption in a label given the caption's width; a draw later that label, handed back by `Kept`,
  was the advice's "· all three ≈ $5.14M" and drew "· all three ...".

## 2. What was built

Shared code, each changed method named (the brief: "change no shared method's meaning"):

- **`ui.TimeChart`**
  - `drawFlags` (changed): each flag's words placed by `placeFlagWords`, drawn whole or not at all; the pennant points to them.
  - `placeFlagWords` and the record `FlagPlace` (new, pure, static): from the right, so the latest decision has its room first.
    Words to the flag's right where they end `EDGE_PAD` inside the plot and `FLAG_WORDS_GAP` clear of the next flag and its words;
    else turned to its left where they clear the pennant of the flag before (or the plot's left edge); else the flag stands bare
    and its card says them. A bare flag at the plot's right edge turns its pennant in.
  - `drawMarks` (changed): the mark's word turned to its line's left where the plot's edge is nearer than the word; left off where
    neither side holds it. `drawBands` (changed): a band's name only whole inside `plotRight - EDGE_PAD`. `paint` (one line:
    the frame's list of words cleared).
  - `Drawn`, `drawnWords()`, `plotEdges()`, `chartKey()` (new, package-private): what the last frame drew, for `ui.EdgeBench`.
    A frame keeps each word as drawn (its baseline and font) and `drawnWords()` measures it when read, so the check costs a
    frame nothing; the mark's word's width is measured once per font (section 4, the timing A/B).
  - Dials `EDGE_PAD` 4, `FLAG_WORDS_GAP` 8, `PENNANT` 10 and `WORDS_OFF` 13 (the last two main's literals, named).
  - Not changed: `fit()` (still the index words', the pane titles' and the episodes' names, each inside its own box), the hit test
    (`itemAt`), the time row and the strip (both clamped already).
- **`ui.UserInterface`**: `TOAST_RIGHT` and `TOAST_FOOT` (new dials: main's literals `Frame.GUTTER + 8` and 16, named);
  `toastsOver` (changed: the lift is now a translation of the toast stack, not its margin; same meaning, see ★5);
  `toastsLifted` (changed: reads the translation).
- **`ui.ToastRoom.wanted`** (changed): what a page gives up under the toasts counts their lift, as the margin did.
- **`ui.BorrowTicket`**: `consoleUnderToasts(double)` and `underToasts()` (new); `toasts()` (changed: with the ticket closed, the
  toasts stand over the console's height under their corner instead of nothing).
- **`ui.BottomConsole`**, the toasts: `lay()` (changed: whether the shell, or an open card, reaches the toasts' corner, handed to
  the ticket); `place()` (changed: a hidden console lifts nothing).
- **`ui.BottomConsole`**, quick build's row (the orchestrator's addition from Jerus's 1928 city, 2026-12-04):
  - `quick()` (changed): the picks as before (the advice's, up to three; then the receipts, else what is on site, else what the
    city built most), then **fitted to the wing**: the advice's tiles as many as fit with its words where they fit too, then
    YOUR LAST's in what is left, a tile before its words. Main counted tiles alone (`(room - TILE_WIDTH - 17) / TILE_WIDTH`) and
    never the captions' words, so "THE ADVICE · nothing to suggest" and three of YOUR LAST put More and its chooser past the wing,
    over the money wing's caption and its DEBT / GDP (Jerus's picture; section 4's m5 measures 41 px past at 1536 x 864).
  - `group()` (changed): a group with no tiles and words ("THE ADVICE", nothing to suggest) says them under its caption, broken
    into lines no wider than the caption (`underCaption`), where main put them on its line; no width is set on the label.
  - `readBuilds()` (changed: the fixture's advice in place of the city's); `moreTile()` and `divider()` (changed: the dials).
  - New: `quickWidth`, `groupWidth`, `captionWidth`, `wordsWidth`, `linesWidth`, `underCaption` (the row's width as `quick()`
    and `group()` lay it), `adviceWords`, `lastWords`, `quickTile`, `invoiceOf`; `ADVICE_HEAD`, `LAST_HEAD`; dials
    `MORE_WIDTH` 54 and `DIVIDER_SIDE` 8 (main's literals, named); `quickAs()` and `quickShown()`, package-private, for
    `ui.EdgeBench`.
- **`ui.BottomConsole`**, after a resize: `wings` and `foldIcons` made by `inShell()` (new): an HBox whose request for layout
  asks the console's box as well, a managed node whose request climbs to the window (section 1). The box's pass lays the shell
  out as before; a draw that changes nothing asks nothing.
- **New**: `ui.EdgeBench` (the drawn words and the toasts read in the window, a chart drawn by hand, and the console's wings:
  `wingFaults`, `quickOn`, `quickAs`, `tiledKinds`, `picture`; `cutOf`, frameCuts()' rule for a cut word, shared by both),
  `DrawnEdgeCheck` (in `AllChecks` and `DISPLAY`), `ui.BorrowBench.consoleLift()`.
- `CLAUDE.md`: "the interface is 103 files" made 104 (Stale's firm count; `EdgeBench`).

## 3. The calls (★)

1. ★ **Whole or bare, never cut, never wrapped.** The lane is one line (18 px on a big chart, 13 on a small one); a second line
   would stand on the strip or the time row. The card on the pointer says every flag's words, as before.
2. ★ **From the right.** The latest decision has its room first; words turned left take theirs from the flag before. In a crowded
   lane the latest may stand bare while an older one keeps its words: the fund's chart at 2100 (pictures) draws its oldest of three,
   "Bought $28.5B of the bank's preferred shares", whole and turned, while the latest, a group of two whose "2" main drew at the
   plot's very edge, now stands bare (no side holds even the "2" clear of the pennant before it). Bank History, whose plot runs
   further, keeps the "2".
3. ★ **The toasts' corner is the widest toast's** (`TOAST_WIDTH` 340): the toasts lift where the console reaches that column, though
   the bank-failed toast itself is 268 wide (at 1920 on the map it would have cleared the shell by 71 px). So the stack does not
   jump when a wider toast arrives.
4. ★ **Over an open console card** that reaches the corner the toasts stand over the card: lifted 270 with the quick card open
   (the card [1300, 810, 560 x 130] at 1920).
5. **The lift is a translation, not the margin** (a fix, not a choice). Set from inside a layout pass (`BottomConsole.lay()`), the
   margin's request for the stage's layout stopped at its parent, itself laying out, and the toasts stood where they were until
   something else asked: UiSteadyCheck's 005-build-overview saw the empty stack move 110 px on an unchanged redraw. Asking again
   after the pass laid the whole stage out once more and moved an open console card (ConsoleBench's bill card: kept 73.6 px tall
   against 88 fresh). A translation is drawn in the same pulse and lays nothing out; `ToastRoom` counts it as it counted the margin.
6. **BorrowScreenCheck restated to the real law** (`docs/contract.md`, check reality): "closed, the toasts back down" asserted a
   lift of 0 on the ground; the console now reaches their corner there, so they come back down to the console's own lift
   (`consoleLift()`, 0 or `CROWN`), and the line asserts that. A toast left at the ticket's height stays red.
7. ★ **Quick build fits by dropping tiles, the advice's first claim.** Where the wing is too narrow for all, YOUR LAST loses its
   last tiles first (More opens the rest), then the advice its own; words go before the tile they describe. At Jerus's own size
   (1916 x 1197 at 125%, a 1533 x 958 window: `DrawnEdgeCheck` runs 1536 x 960) the wing is 352 px and his case shows the empty
   advice and **two** of his three (364 px would be wanted); at 1920 x 1200 all three. Narrower tiles or a shorter More would hold
   the third; not taken, since the tile's 70 px is UX27's and his other pages' size.
8. ★ **The empty advice says "nothing to suggest" under its caption**, in lines no wider than "THE ADVICE", not beside it: beside it, the
   advice's group is about 180 px of a 352 px wing, under it 83 (its 30 px ease and the caption's 53), so a YOUR LAST tile more.
9. **The resize mended in the console, not in the frame** (a fix): the stranded request is JavaFX's, on the stage's pane, and
   every managed node climbs past it; only the console's unmanaged boxes were left behind, so they ask through the box. The
   frame itself is unchanged.

