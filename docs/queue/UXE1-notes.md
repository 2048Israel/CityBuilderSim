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
  - `itemAt` (changed, REV-UXE1's N1): the pointer finds a flag whose pennant the last frame turned to the left from the
    pennant's tip (`PENNANT` and 2 px left of the stem), where main reached 6 px left of the stem and hovering the tip found
    nothing; every other reach as on main. `drawFlags` keeps the turned flags' months (`turnedFlags`, new); `flagTurned()` and
    `foundAtPennantTip()` (new, package-private) read them for `ui.EdgeBench`.
  - Not changed: `fit()` (still the index words', the pane titles' and the episodes' names, each inside its own box), the time
    row and the strip (both clamped already).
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
    over the money wing's caption and its DEBT / GDP (Jerus's picture; section 4's m5, his case at 1536 x 864: More and its
    chooser 40 px past the wing beside the panel, 14 on the map).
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
- **New**: `ui.EdgeBench` (the drawn words and the toasts read in the window, a chart drawn by hand and its pennant's tip
  (`byHandTip`), and the console's wings:
  `wingFaults`, `quickOn`, `quickAs`, `tiledKinds`, `picture`; `cutOf`, frameCuts()' rule for a cut word, shared by both),
  `DrawnEdgeCheck` (in `AllChecks` and `DISPLAY`), `ui.BorrowBench.consoleLift()`.
- `CLAUDE.md`: "the interface is 103 files" made 104 (Stale's firm count; `EdgeBench`).
- `NewGameCheck.SHOWN`: `BorrowTicket.underToasts` named "the window itself, its layers and how it is laid", beside
  `BorrowTicket.over` (the dry run's red, section 4).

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

## 4. The checks

**DrawnEdgeCheck** (new; in `AllChecks` and `DISPLAY`), its sections from the brief:

1. **The placement**, pure, at the chart's own dials (`TimeChart.placeFlagWords` through `EdgeBench`): words to the right to the
   pixel, the threshold from both sides, turned at the edge, the room taken from the flag before, crowded (the latest bare, the one
   before whole), a plot too narrow; and 400 seeded lanes: no drawn word past the plot, over another or over a stem, the turned and
   bare cases both caused. **A chart drawn by hand** (`EdgeBench.byHand`) at 760, 420 and 260 px: a band starting three months
   from the end, the basket's mark and a flag at the last month, each word too wide to stand to its right there (the condition
   caused; the city's pages need not put a mark or a band at the edge): the late band's name left off and the mid-plot one drawn,
   the mark's word turned, the flag's words turned whole (bare at 260), every word inside the plot; and the flag's pennant turned
   at each width (a premise), the pointer at its tip finds the flag (REV-UXE1's N1).
2. **The charts in the window**: the young town and a city of millions (PanelPagesCheck's inflation), at 1920 x 1080 and
   1536 x 864; a decision of the fund's and of the bank's recorded in the game's own words, so a flag stands at the right edge of
   the fund's WHAT IT IS WORTH and Bank History's ITS RATES with words that would pass it, each page beside the map and laid wide:
   the words turned whole where the room on the left holds them, else the flag bare; every word every chart on show drew inside
   its plot and canvas, and whole. The turned case is caused on both charts.
3. **The toast**: the bank-failed toast up, on the map, with the quick card open, beside the fund's page and folded: the shell
   reaches the corner where it must (a premise), the toasts stand lifted CROWN over it, none meets the shell or the card, each
   inside the stage; folded, the console stands clear and nothing is lifted. At 1920: on the map the shell [423, 970, 1106 x 110]
   against the corner from 1528, lifted 110; the quick card [1300, 810, 560 x 130], lifted 270; beside the panel [703, 970,
   1106 x 110], lifted 110. At 1536: [346, 754, 876 x 110] against 1144; the card [916, 594, 560 x 130], 270; [652, 754, 824 x 110].
4. **The shared frame** (`EdgeBench.frameCuts`): no word of the strip, the rail, the needs bar, the alerts' row, the console or the
   toasts cut by an ellipsis or emptied, none past the window (a scroller's excepted), in the same cities, windows and places.
5. **The console's wings** (the orchestrator's addition, from Jerus's 1928 city): the same cities at 1920 x 1080, 1536 x 864,
   1920 x 1200 and 1536 x 960 (his own window: 1916 x 1197 at 125%), on the map and beside the fund's page, quick build in the
   left wing and in the right, as the city has it and with the advice given empty or as three of the city's tiled kinds
   (`EdgeBench.quickAs`), YOUR LAST given none, his three (Gravel Road, Paved Road and Diesel Station where the city's Build
   tiles them, else the next tiled kind) and nine: no word, icon or control past its own wing, no word cut, and no icon or
   control over words not its own (a word by its ink, a control by its box; a control's own words, a tile's name, are its).
   Premises: the empty advice shows none of its tiles (12 of 12 a window), its three stand whole somewhere, nine are cut to the
   room in every case (8 of 8), and the three of YOUR LAST stand whole in some window of each city (8 of 32: the 1920 windows).
   His case shows the empty advice and three of YOUR LAST at 1920 x 1080 and 1920 x 1200, two at 1536 x 864 and 1536 x 960 (★7).

**Each assertion shown red by mutation**, each reverted after: m1 to m4 by `./batch-check.sh DrawnEdgeCheck` on the gate box
before the console was the batch's (logs `target/uxe1/m1..m4-DrawnEdgeCheck.log`), m5 to m9 the whole check on the laptop while
the box held a dry run (`target/uxe1/mutate.sh`, logs `target/uxe1/m5..m9.log`):

| mutation | red lines | what went red |
|---|---|---|
| m1: `placeFlagWords` puts every word to the right; a toast 120 px wide, unwrapped | 57 | every placement line of section 1 (695 words past, 4,194 overlaps, 2,330 over a stem in the 400 lanes); the hand chart's flag at all three widths; every window page's turned/bare and inside lines; the frame's "The bank fail..." cut |
| m2: main's own `drawFlags` (right, `fit()` to `plotRight + AXIS_W`) | 55 | main's words back: "Bough…" past the hand chart's plot, "Paid $1.0M…", "Bought $1.0M of t…"; every page's "whole, none cut" and inside lines |
| m3: main's mark (always right), main's band bound, no lift over the console | 24 | the late band named (2 names) at 760 and 420; the mark at [750.5, 784.0] past [64, 746]; lifted 0 over CROWN; the toast over the shell at 1536 everywhere and at 1920 beside the panel |
| m4: the lift always the console's height; the toasts' corner 120 px past the stage | 24 | every toast past the stage, and past the window in the frame; folded, lifted 44 |
| m5: quick build's fit undone (the row's width never weighed against the wing) | 54 | More and its chooser past the wing and over the money wing's words wherever the advice is empty and YOUR LAST holds more than the room; his case at 1536 x 864 14 px past on the map, 40 beside the panel (19 cases at each 1536 window, 8 at each 1920) |
| m6: the money wing's chooser moved over its caption | 224 | every case: "Choose this wing and its figures" over "MONEY AND DEBT" and "no city paper ›" |
| m7: the empty advice's words back on its caption's line (the fit still reckons them under) | 48 | YOUR LAST's tiles and More past the wing where the advice is empty (16 cases at each 1536 window, 8 at each 1920) |
| m8: `wings` alone a plain HBox | 0 | none: `foldIcons`, made the same way, asks through the box at the same resize, and the box's pass lays the wings out too. Hence m8b |
| m8b: the box's request taken out of `inShell` (both boxes as on main) | 108 | after a resize every word of both wings 0 x 0 at its wing's corner ("" for "YOUR LAST", "Rollover"): 28 cases at 1536 x 864, 38 at 1920 x 1200, 42 at 1536 x 960; none at 1920 x 1080, the first window, laid fresh |
| m9: the caption's width set on the empty advice's label (the first draft) | 96 | `Kept` hands that label to the advice's next draw: "· all three ..." for "· all three ≈ $5.14M", cut |
| m10: `itemAt`'s reach main's, 6 px left of every stem (section 1's hand chart alone, a scratch driver calling `DrawnEdgeCheck.byHand()`) | 3 | the pointer at the turned pennant's tip finds nothing, at 760, 420 and 260 px |

**The rest**, on the merge of 0.9.275 (`cd69b09ee`):

- `UiSteadyCheck`, `BorrowScreenCheck`, `ToastCheck`, `FrameCheck`, `PanelPagesCheck`, `MoneyPagesCheck`,
  `FinancesPanelCheck`, `KeptCheck` and `DrawnEdgeCheck` (416 OK): all OK (`./batch-check.sh` exit 0), on the laptop one at a
  time, UX22's dry run having taken the box as they began. `KeptCheck` holds; UiSteadyCheck has no red.
- After REV-UXE1's SHIP, N1 built and 0.9.276 merged (`024a5f9e4`): `DrawnEdgeCheck` (422 OK, the six lines of the pennant's
  tip added) and `ChartCheck` all OK, on the laptop (the box held HF1's ensemble).
- `--fast`: compile, maps, Stale (0 firm) and the tree green.
- **Timing.** No `KeptTimingCheck` budget raised, none of its dials touched. `--timing` on the laptop is load noise, so no
  verdict from it; instead an A/B, the timing driver compiled against main's classes (A) and the branch's (B), one JVM at a
  time, the kept month's median of 9:
  - every section, before the console's fit: within each other's spread but City History, 2.9 ms dearer on B while the chart
    measured each word as it drew it; measured when read, the warm pairs A 22.4 and 24.3 ms, B 21.6 and 24.2.
  - the chrome after the console's fit and `inShell`, both on 0.9.275, run B A B A: the chrome's month A 4.3 and 4.2 ms, B 3.2
    and 4.3; the whole chrome's A 10.3 and 9.7, B 10.2 and 9.3.
  - Build's pages (the console stands under them), two rounds on 0.9.275, B A B A then A B Bx Bx B A, Bx the branch
    without `inShell`'s request: the Build Overview A 18.1, 17.4, 16.9, 17.1 ms, B 22.0, 18.8, 16.9, 17.1, Bx 15.8, 20.8;
    Healthcare with a card open A 13.8, 15.4, 22.2, 15.7, B 19.6, 17.1, 16.6, 20.4, Bx 19.8, 19.9; Industry (two sections) and
    the construction page even or lower on B. The first round leaned to B on the first two; the second did not, and Bx reads
    as B: the laptop's spread (A's own Healthcare runs 13.8 to 22.2). The gate's `KeptTimingCheck` on the box is the verdict.
  - REV-UXE1's N2: `inShell` makes each month's change in a wing mark the console's box, the stage's pane and the root as
    needing layout, where main's request stopped at the shell. No change made for it: the A/Bs above find no cost, and the
    gate's `KeptTimingCheck` on the box settles it.
- **The pick**: `sh tools/pick.sh origin/main HEAD` says ALL (`AllChecks` changed); review needed - threading:
  `ui/UserInterface.java` (UI-wide).
- **The dry run** at `f1f11d734` (`/home/jerus/cbs/runs/cbs-gate-UXE1-ahHjyAIo`, the suite 2,786 s): one NEW red, this
  batch's own. MapHooksCheck section 10 found `BorrowTicket.underToasts`, the field this batch added, still holding its value
  after another city opened, and not named as the window's. It is the window's: the console's `lay()` sets it at each layout
  from where the shell stands against the toasts' corner, as `BorrowTicket.over` is set from the ticket's own place, and the
  next city's first layout sets it again. Restated to that (`NewGameCheck.SHOWN`, beside `over`), not reset on another city.
  MapHooksCheck all OK on the mend, on the laptop (the box held HF1's ensemble); the dry run is its red without it.
- **The dry run again** at `4eeb65b70` (`/home/jerus/cbs/runs/cbs-gate-UXE1-VNB2Gukm`, the suite 2,792 s): green, known red
  only (exit 3: AutoBuildCheck, GroundSkipCheck, HousingDoorCheck, MonetaryCheck, OilCheck, OrderDoorCheck, PlanCheck,
  PowerPlanCheck, RailDrawCheck, RoadCheck, ScaleCheck, each main's by `docs/notes/gate.txt` and `known-reds.txt`).

## 5. The pictures

`ui.PagePictures playtest 2400 1 OUT finances bank-commercial-history`, at 1920 x 1080 and 1536 x 864: before on a spare worktree
at main `30f6d8a1c`, after on this branch's classes at `59bc1147b` (the charts unchanged since). In `docs/studies/uxe1/`, cropped
to the chart:

| picture | before | after |
|---|---|---|
| `fund-worth-*.png`, the fund's WHAT IT IS WORTH beside the map | three flags, the latest's "2" at the plot's very edge | the oldest's words whole, turned to its left; the other two bare (★2) |
| `fund-worth-wide-*.png`, its flag lane laid wide | "Bou…", and "Bougl" chopped at the canvas past the plot | the oldest's words whole, turned; the rest bare |
| `bank-rates-*.png`, Bank History's ITS RATES | the flags bare, the "2" | the oldest's words whole, turned; the "2" kept |

At 1536 the panel is as wide as at 1920 and the crops are the same pixels (their checksums match), so one pair stands for both.
No picture holds a toast (none is up at the playtest's month): the toasts' evidence is the check's measured boxes (sections 1, 4).

**The console** (the orchestrator's addition; Jerus is shown the first): in `docs/studies/uxe1/`,
- `console-advice-empty-last-three-1920x1200.png` (and its `-crop.png`): **his case after the mend**, the young town at
  1920 x 1200 on the map, quick build left, the advice empty and three of YOUR LAST, by `DrawnEdgeCheck
  -Ddrawnedge.pictures=DIR`. "nothing to / suggest" under THE ADVICE, the divider, YOUR LAST's three, More with its chooser, all
  inside the left wing; the money wing untouched. The young town tiles no Diesel Station, so his third is the next tiled kind
  (Coal Power Plant). The before is his own screenshot of the 1928 city (1916 x 1197).
- `console-advice-empty-last-three-1536x960-crop.png`: the same at his own window (125%): two of the three (★7).
- `console-after-resize-before.png`: main's console at 1536 x 864 after the window shrank from 1920 x 1080, its wings unlaid,
  every word 0 x 0 and the icons in the wings' corners (section 1). After the mend the same steps draw the 1536 pictures above.

## 6. The sweep: other words at an edge

Mended, being shared: the chart's flags, mark and bands (every chart), the toasts, quick build's row and the wings after a resize
in the console. The rest, each one screen's, named and not
mended (the screen's own lane is beside this batch: UX22 has Finances, UX23 Rankings); the sweep's reading, the first three seen:

- `ui/ResearchScreen.java:1112`: a research line's words (`p.ahead()`, "+1.5y") drawn at its dot's right, unbounded: past the plot
  where the dot stands at its right edge.
- `ui/RankingsScreen.java:1641` and `:1643`: the first and last rank ("#12") beside their dots, unbounded at both edges (UX23's).
- `ui/FinancesScreen.java:4398`: the time axis's words centred on their tick in a 56 px box; the last can stand about 5 px past
  the plot's right edge (UX22's).
- Unsure, from code alone: `ui/IslandChip.java:36-46` (y never clamped), `ui/NeedsBar.java:169-177` (words in its fixed 112 px),
  `ui/MapCards.java:466-468` and `:510-512` (the legend's row and title), `ui/MapView.java:5201-5206` (the trade arrows' names),
  `ui/LandMap.java:1151`, `ui/Pieces.java:3022-3025`, `ui/SankeyPane.java:515-523` (its 160 px heads). DrawnEdgeCheck's section 4
  found nothing cut in the shared frame (the needs bar with it) at either size in either city.
- The benches' own rule: `ui/FinancesBench.java:95` counts a word cut only by "…", never JavaFX's own "..."
  (`Labeled.getEllipsisString()`); `ui/BorrowBench.java:146` only by "...". Each misses the other's; `ui/PanelBench.java:126`
  takes both and an emptied text, as `EdgeBench.frameCuts()` does.

Queued as UXE2 (the ship file's row lands at the end of Queued, before "### UI"; the orchestrator places it).

## 7. For the manual

(The manual is not this batch's; for whoever writes its next edition.)

- **Charts, the decisions' flags**: a flag's words stand to its right, or, near the chart's right edge, turned to its left with
  the flag's pennant pointing to them. Where neither side has room the flag stands bare; point at it (or click it) for its card,
  which says every decision in it. Words are never cut.
- **Charts, the basket's mark and a recession's name**: both stand inside the chart; the mark's word turns to its line's left at
  the edge, and a recession starting too near the edge for its name leaves it to its card.
- **Notices (toasts)** stand at the bottom right, and above the bottom console wherever it reaches that corner (above its open
  card too); folded, the console stands clear of them.
- **The bottom console, quick build**: the advice's picks, then your last orders, as many as the wing holds; More opens the rest
  on Build. With nothing to suggest, THE ADVICE says so under its name.

## 8. Left for Jerus

Nothing to decide. The calls in section 3 stand unless he overturns them.
