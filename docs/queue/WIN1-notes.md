# WIN1 — The game window's minimum size, 1280x720

Jerus, desk chat 2026-12-16 19:05, to "make 1280×720 the minimum, and checks
test that size instead": "Yes, 1280×720". His own row. Built by Claude
(Opus 5.5) on batch/WIN1 from main f793590a6.

## The account against the source

Nothing to reproduce red on main: this is a new requirement, not a fault.
The brief's account holds. `ui/LeastWindow.java` (`WIDE`, `HIGH`) is the one
place the minimum lives. `UserInterface.start` keeps it on the game's stage
(`LeastWindow.keep(stage)`). Nothing else in `ui/` names 960 or 540 as a
window.

One thing the brief did not say: every bench that starts `UserInterface`
(FrameBench, BooksBench, FirstHourBench, FollowBench, LaunchNoteBench and
everything built on them) keeps the least too, read from the real screen.
The gate box runs Monocle's headless screen, 1280 x 800 (its default
`headless.geometry`, read from openjfx-monocle 21.0.2's HeadlessScreen). The
laptop's is 1536 x 960 logical at 125% (work area 1536 x 912). Both hold
1280 x 720, so on both a bench window asked for below 1280 x 720 is held at
1280 x 720. FirstHourCheck already asserts that hold. So it was not enough to
move the 960s. Every bench window below 1280 wide or 720 high would silently
run at the least under a label naming a size it no longer is. I found them by
a sweep: literal sizes in `size(`/`resize(` calls, `{w, h}` arrays and width
loops in every `*Check` and `*Bench`, filtered to under 1280 or under 720.
Each is restated below.

## What changed

- `ui/LeastWindow.java`: `WIDE, HIGH` 960, 540 -> 1280, 720. The line above
  it now says 1080p at 150%, the smallest real screen, and names Jerus's
  words. The second rule is unchanged: where the screen's visual bounds are
  smaller, the least is the screen's. The class, its rounding and its
  following between screens are untouched.
- `docs/tree.md`: LeastWindow's entry says 1280 x 720 since WIN1.
- `docs/queue/GLB1.md`: the Fit line. The stage minimum is 1280x720, and
  B's proof includes founding at 1280x720. The 960x540 findings stay as the
  past.
- `ui/PeopleScreen.java` (finding 3, with the orchestrator's go): the
  docked books' column head. `dockColumn` draws the pictogram beside a
  wrapping label, as `dockHead` does, where the pictogram was inside the
  label. `DOCK_HEAD_ICON` (11 px) and `DOCK_HEAD_GAP` (5 px) are its sizes.
  `tallOf` counts the head's lines at the column's width, where it counted
  one. `headLines` does the count: a `Text` in the label's font, wrapped at
  the width less the pictogram. `tallOf(DockBlock, wide)` is a shorthand for
  `dockColumns`' four calls. All of it is at line 4856 or later. MKT1's lines
  (around 3988 and 4573-4726, the dock head and its callers) are untouched.
- `PanelPagesCheck.java`: `-Dcbs.dockPicture=DIR` writes each fullest window
  and half as it stands (`EdgeBench.picture`), for the before and after.
  The pictures are never committed.

## Every 960 in the checks: changed or kept

Changed (each stood for the window's minimum):

- **FirstHourCheck** (SVS1 holds it, so the edits are only the sizes and
  their labels):
  - The header: the least window is 1280 x 720, and the tour's other windows
    are as below.
  - `LEAST`'s line says LeastWindow's 1080p at 150%. `LEAST` follows the
    constant.
  - ★ `SHORT` was `{1536, LeastWindow.HIGH}`, the window "as short as it is
    let be" for `belowTheFold`'s fixture (automatic building's control
    wholly below Build's view, so the tour must scroll it in). At 1536 x 720
    it went red: the control is at 582-710 in a view of 174-717. Nothing at
    or above the least can cause it. Build is the fixed 560 px panel
    (`Frame.PANEL_WIDTH`, so width changes nothing), its advice is capped at
    `BuildAdvice.MAX_SUGGESTIONS` = 3 (so more months unbuilt add no line),
    there is no text-size setting, and Wide does not outlive a page change.
    (A helper's read of BuildScreen, BuildAdvice and Frame.) The scroll-in
    still matters on a screen smaller than the least, which LeastWindow's
    second rule follows. So the fixture is now that window: `SHORT =
    {1536, 540}` on a screen that size, through `FirstHourBench.onScreen`
    (new, 13 lines). That method sets the stage's least to
    `LeastWindow.least` of that room. The least holds through the resize,
    because LeastWindow writes again only when the room changes. If it ever
    stops holding, the fixture check goes red. The label says "on a screen
    that size, smaller than the least". At 540 the control is wholly below
    again and the tour scrolls it in: both OK.
  - `leastWindow`'s `visuals`: the screen smaller than the least,
    `{960, 540 - TASKBAR}`, is now `{1280, 720 - TASKBAR}`. That is the
    least's own size under its taskbar, which is what 960 x 540 was.
  - ★ The screen that holds the least, `{1366, 768 - TASKBAR}`, is now
    `{1920, 1080 - TASKBAR}`. Its 720 px work height no longer holds the
    720 px scene and its 39 px frame. Kept, the "grows once, to the scene
    and the frame" check (REV-TOUR2 delta 12) would compare a least already
    clamped to the screen's edge in height, and a frame-by-frame climb to
    that edge would pass unseen. At 1920 x 1080 the scene and frame fit with
    room, and the delta 13 step (a 200% window onto it) is still clamped, to
    960 x 516. The four labels name 1920 x 1080 and 1280 x 720.
  - ★ `SMALL`, "windows a player may shrink the game to above the least",
    was `{1024, 640}, {1280, 720}, {1100, 620}`. Two are now below the least
    and one is the least itself. It is now `{1280, 800}` (the Steam Deck),
    `{1366, 768}` (an old laptop) and an odd `{1470, 830}`. The tour is
    still walked in four windows, as before.
  - `MENU_LEAST` was already `{1280, 720}` and is kept. It now equals
    `LEAST`.
- **LaunchNoteCheck** 469: `{960, 540}` -> `{1280, 720}`. ★ `{1366, 690}`
  and `{1366, 625}` became `{1366, 720}`. The bench holds both at 1366 x 720,
  so as written they tested 1366 x 720 under labels saying 690 and 625.
  (See the findings.)
- **PolicyPagesCheck** 2763 (MKT1 holds it, so the edit is only the size):
  `{960, 540}` -> `{1280, 720}`, and the closed Taxes panel's fit check
  "at 1280 x 720". The fit check is restated to the new size, not loosened.

Kept (the 960 is something else):

- DrawnEdgeCheck 46, 367, 370: 1536 x 960 is Jerus's own 16:10 window (and
  the laptop's screen).
- BooksCheck 252 (a 960 premium), GdpCheck 175-194 (960 pieces), InvestCheck
  308, 329 (960 baskets), SkipReportCheck 109, 124 (a snapshot's 960):
  figures, not windows.
- BuildingDataCheck, CausesOfDeathCheck, DialysisCheck, FB13Check,
  HomePowerCheck, IndustryRingCheck, ResearchCheck, SaveFileCheck 1870: the
  year 1960. ResearchPreviewCheck 85, 88 (9600 workers), 328 (1.960),
  SaveFileCheck 3807 (a hash's digits), MoneySignCheck 66 (999.95e6),
  PopulationCheck 1192-1220 (960 months): not windows.

## Bench windows below the new least, not 960 (the sweep)

Each would be held at 1280 x 720 on both machines.

- **ConsoleBench** (UiSteadyCheck, MoneyReformCheck): `size(1024,
  LeastWindow.HIGH)` three times -> `size(LeastWindow.WIDE,
  LeastWindow.HIGH)`, "as small as the window is let be". `layout`'s widths
  1920, 1536, 1024 (1024 x 768) -> 1920, 1536, 1280 (1280 x 720).
- **KeptCheck** 6531, 14498, 14510, 14523, 14543: `size(1280, 560)` ->
  `size(LeastWindow.WIDE, LeastWindow.HIGH)` (alerts, Taxes, Pull down,
  household books).
- **PanelPagesCheck** 3496: `{1280, 560}` -> `{1280, 720}`, with its two
  comments. Its header's "a page in 560 px" is the panel's width
  (`Frame.PANEL_WIDTH`) and is kept.
- **MoneyPagesCheck** `jumpSizes`: the least window follows the constant.
  ★ The expected page scale was `.75` at the least (960 / 1280). The city
  pane scales by `min(1, w / 1280, h / rail)` (UserInterface.CityPane), so
  at 1280 x 720 it is 1. The expectation is now `Math.min(1, size[0] /
  1280)`, and the line above says neither window scales the city now.
- Not windows, so kept: LaunchNoteCheck 282, 319 (HTTP codes), PolicyPagesCheck
  1463 (column widths), MapCheck (offsets), SankeyCheck 248 (a chart's size),
  FrameBench 401, 417 (a node), KeptBench 639 (a stand-in scroller 1456 wide),
  KeptCheck's household column 1000 wide.

## Findings

1. **The scaled city is no longer tested.** CityPane scales the city only
   below 1280 px wide (and below the rail's height). No bench window reaches
   that now, so MoneyPagesCheck's landing at a scaled city (`12 * scale`,
   .75 before) runs at scale 1 only. A player still sees a scaled city on a
   screen smaller than the least.
2. **Windows below the least on a small screen cannot be made by a bench.**
   On a 1366 x 768 laptop the least is the screen's own: a scene of about
   1366 x 690, LaunchNoteCheck's old case. A 1080p laptop at 150%, windowed,
   has a scene of about 1264 x 633 under its 48 px taskbar and the title bar.
   Full screen, the game's default, it is 1280 x 720 exactly. A bench's
   screen holds the least, so a bench makes neither size unless it sets the
   least of a smaller screen itself. FirstHourBench.onScreen now does that,
   for FirstHourCheck's fixture alone. LaunchNoteBench and FrameBench have no
   such step. Walking the tour or the menu at those small-screen windows is a
   coverage choice for its own row if wanted. No row is queued (contract 1).
3. **The docked household statement overlapped itself at 1280 x 720:
   main's latent fault, exposed, and mended.** PanelPagesCheck 12c, "fullest
   at 1280 x 720, the statement": "WHAT THEY HAVE AND OWE" overlapped
   "Savings" and "$2,500". The cards are 846 px tall and 488 wide, in a room
   of 454. Main's own tree, with only this one size moved from 560 to 720,
   gives the same red with the same figures (a probe in a scratch worktree
   of f793590a6, run on the box; its log is kept at
   `%TEMP%/cbs-kept-WIN1/PanelPagesCheck-main-at-1280x720.log`). Any
   1280 x 720 window showed it on main. The 560-tall window only hid it:
   `PanelBench.seen()` skips text outside the view, and the columns start
   about 350 px down the card.
   - Cause: in `PeopleScreen.dockColumn` the heading Label held its
     pictogram and wrapped. The columns are 146 px wide, `(inner - 24) / 3`
     at a 1280-wide dock, but the head was laid out a line short, so it
     stood lower than its neighbours and its words ran into "Savings". The
     before picture shows it.
   - ★ The mend (the orchestrator lifted the brief's "a layout change is its
     own row" for this one red, 12-16 20:26: "the check is right (check
     reality)"): the pictogram out of the label, as `dockHead` does, and
     `tallOf` counting the head's lines (What changed). No known-reds row.
     After it the head stands level with "THIS MONTH" and "WHERE IT GOES".
   - Pictures, never committed: `target/WIN1-pictures/before/` and
     `after/`, `fullest-1280x720-statement.png` the one that shows it. Each
     holds both windows (1280 x 720, 1536 x 958) and both halves. Kept in
     `%TEMP%/cbs-kept-WIN1/pictures`.
4. Every other screen the pick draws at 1280 x 720 fits. That is
   PolicyPagesCheck's closed Taxes panel (both cities), MoneyPagesCheck's
   landings, LaunchNoteCheck's menu column, KeptCheck's alerts, Taxes, Pull
   down and household books, ConsoleBench's console, and FirstHourCheck's
   tour in all four windows (64 cards, 48 ringed).

## Checks

- `./batch-check.sh --fast` at 8709c45a4: exit 0 (compile OK, maps
  regenerated, 0 firm Stale findings).
- `sh tools/pick.sh origin/main HEAD`: scope "leaves the simulation alone",
  38 of 326, review "not needed". MoneyReformCheck named besides
  (ConsoleBench's other harness).
- The pick plus MoneyReformCheck at 8709c45a4, on the gate box (980 s):
  exit 4, two NEW reds. One was FirstHourCheck's `belowTheFold` fixture at
  1536 x 720 (mended above). The other was PanelPagesCheck 12c at
  1280 x 720 (finding 3, main's). The other 37 were green, among them
  KeptCheck, MoneyPagesCheck (its landings "at 1280 x 720"), PolicyPagesCheck
  (1,538 assertions), LaunchNoteCheck, UiSteadyCheck, MoneyReformCheck and
  LongPlaytest. FirstHourCheck's leastWindow section, restated, was all OK
  on the box: its screen was 1280 x 800 with no frame, and a scene asked at
  1120 x 630 was held at 1280 x 720.
- The fixture's mend at 8169aea11: `sh tools/pick.sh 8709c45a4 HEAD` picks
  AlertsCheck, BuildAdviceCheck, FirstHourCheck, LaunchNoteCheck and
  TimingCheck. All are OK on the box (6 harnesses by substring, 198 s),
  exit 0.
- The mend at 33d7df710 (finding 3). PanelPagesCheck on the laptop, before
  and after, took the pictures. Before: 12c red ("words over words: WHAT
  THEY HAVE AND OWE and Savings"). After: 12c OK for the statement and the
  flow, and the whole 1280 x 720 section OK. Both laptop runs also showed
  one red that is the laptop's, at the dock's least width (392 px): "−$120"
  ends 0.6 px past its 176 px box. It came before the mend as well as
  after, and the box, main's and this branch's, has it OK.
  `sh tools/pick.sh 203affd15 HEAD` picks DrawnEdgeCheck, PanelPagesCheck
  and TimingCheck. I named besides the harnesses that draw the docked books
  (FloatLinkCheck, KeptCheck, MapHooksCheck, MoneyWordsCheck). All 8 by
  substring (KeptTimingCheck too) are OK on the box, 753 s, exit 0. There
  the statement's cards are 846 px tall, as on main.
- No review: the orchestrator's "No review (a heading's layout)". The rest
  of the diff is the minimum, harnesses and two benches (ConsoleBench's
  sizes, FirstHourBench.onScreen). `pick.sh` says "not needed".
- Display only: no model, save or trace change. The model never imports
  `ui/`, and the diff is `ui/LeastWindow.java`, `ui/PeopleScreen.java`'s
  column head, `ui/ConsoleBench.java`, `ui/FirstHourBench.java` and
  harnesses. LongPlaytest's default trace is byte-identical by
  construction. No 80.

## For the manual

The game's window can be made no smaller than 1280 x 720, or the screen's own
size where the screen is smaller (it was 960 x 540 from 0.9.338). Not this
batch's to write.
