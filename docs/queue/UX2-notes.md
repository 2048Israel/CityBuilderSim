# UX2 - the frame: the map as the ground, the top strip, the panel and the wide sheet: notes

Batch UX2, built by a headless Opus session from the orchestrator's brief (`docs/queue/UX2.md`), on
`batch/UX2` cut from main at 27da0c63a (0.9.222), merged with main at 7b41beaba (0.9.223, ASH4). Jerus's
four picks from UX1 were all A (P1 the panel, P2 the strip, P3 the wide sheet, P4 the keys). Every call
this batch took without him is marked ★.

## 1. What it builds

The window's frame, and nothing inside the pages.

1. **The map is the ground.** `ui/Frame` lays the land office's MapView at the bottom of the stage
   (`Frame.ground`); the city opens on it (`Frame.showGround()`, the screen `showGround`), and every page
   lies over it. The map on the plain ground pans, zooms and hovers, and a click picks nothing ★ (the
   land office's tools are where a click buys). The rail's minimap is gone (`ui/MiniMap.java` deleted,
   its pump with it); `MiniMapFrame`'s arithmetic stays, since `openMapOn()` and Infrastructure's map
   links still frame the built-up ground with it. The map's key is folded behind a door under the zoom,
   bottom right (`MapView.legendShown()`, hidden by default).
2. **The top strip.** `Palette.HEADER` 84 to 52: one band with the clock and speed (the play button
   36 px, the paused-because line beside the month ★), the treasury (its month line "+$x a month" ★),
   then population, GDP, inflation, out of work and the rate, each a label in its area's colour over a
   figure and its short line, coloured where it is bad; then "Needs you", the building chip, the rating,
   the inbox and Menu. Each figure keeps its click and its tooltip (FrameCheck 2 reads all six). The
   figures draw no sparkline ★ (the brief names a label, a figure and a short line; the Headline record
   lost its series). Menu moved from the rail's foot to the strip's end ★, still marked DROP for Follow.
3. **The panel.** 560 px (`Frame.PANEL_WIDTH`) beside the rail, under the strip, over the map, which
   keeps its place and zoom (FrameCheck 4). Its top is the path line (`Frame.drawPath()`): Back, the
   crumbs with "›" between them, each a link to its level but the page's own, then Wide and close. Back
   and Esc step up a level, at the top onto the map. The crumbs are read from each screen's own fields
   (`Frame.path()`: Build's category, Services' area and page, Finances' area and page, the sector open,
   the bank's side...) ★, so no screen learned about the frame.
4. **The wide sheet.** The page over the dimmed map from the rail's edge to the gutter, 44 px
   (`Frame.GUTTER`, the old construction tab's width ★), so a page keeps today's width (1,800 px at
   1920): today's page node, unchanged. "Back to the panel" and Esc fold it. No page has a narrow form
   yet (`Frame.NARROW` is empty), so every rail button opens its page wide; FrameCheck 8 proves the
   panel on a fixture page given one.
5. **The keys.** 1-9 and 0 press the first ten rail buttons (the same key again closes), Esc folds the
   sheet, steps the panel up and closes it, and on the map opens the game menu as before; Space pauses.
   0 stays the map's Fit while the land office's map head is up ★.
6. **What stays.** The toasts' corner (moved left of the zoom's column ★), "Needs you" and the inbox
   until UX3; the construction strip's right-edge tab is the strip's building chip (the same made-once
   box, `constructionTabBox()`); the bottom centre is clear for UX14's console, the zoom at the gutter's
   foot where UX14 can sit beside it.

## 2. The calls ★

- **Every page opens wide** (NARROW empty): the brief's rule until UX9-UX13 give pages their narrow
  form. FrameCheck 8 shows the panel works on a fixture.
- **The land office.** Expand's "map over the window" is now the ground itself with the office's map
  head (MapView's land tools); Esc from it goes back to the office. The office's own page keeps its hero
  map: that is the page's content, UX9's (the Land office row). While the office is open the hero holds
  the canvas and the ground is bare under the sheet.
- **The scroll under a crumb** is filed at the press (a scene filter on every mouse press and Esc,
  `Frame.file()`), not as the page leaves: Finances' chips put their scroller at the top before the page
  changes (`FinancesScreen.toTop()`), so filing at the leaving read 0. The page's own scroller is the
  largest on show with a run (an inner one where the page holds a fixed head). A rail press lands at the
  top, as before.
- **The wide sheet and the game menu cover the map** (its pump idles behind them); in cinematic mode the
  sheet stays and only the zoom goes.
- **UserInterface is 156 lines shorter than main's** (+179 -335): the panel, the path line and the sheet
  are all in Frame (648 lines), and the strip's figures moved to `HeadlineRow` and `HeadlineTile`, their own
  files ★ (nested classes of UserInterface until now; the row gained its narrow rule, the tile its two
  rows). What UserInterface gained is Menu in the strip and the frame's hooks (the layers, Esc, the number
  keys, the rail's toggle, the press filter, the stage's height).
- **The strip at the laptop's 1,536 window.** With a figure's line beside it (two rows, not three) and
  Building and Menu in the right block, the parts' least widths came to 1,625 px, so Menu stood off the
  window's edge (FrameCheck 10, which this batch added after the first green run). A figure's least
  width is now its label and its figure; its line is given when the row has room for it
  (`HeadlineRow`: every line while all fit, else the lines that cost least first) and left out when
  not, its longest wording at the head of the tooltip. At 1,536 in FrameCheck's young city (289 people)
  three of the six keep their line (treasury, population, out of work), at 1,920 all six; the least
  widths come to 1,440.
  UX3, when "Needs you" and the inbox leave the strip, gives the room back.
- **The stage and the page's scroller ask for no height** (`stagePane.setPrefHeight(0)`, and the page's
  `setPrefHeight(0)` in Frame): the column grows the stage to the window's foot, the sheet the scroller
  to its own. Its wanted height had been the page's, and at 125% the column's grow snapped it one physical
  pixel short on some pages and not others, so the stage, the sheet and the toasts' corner moved 0.8 px
  on a redraw that changed nothing (FrameCheck 11; UiSteadyCheck on Government, Finances and the
  sectors).
- **The strip's sparkline** went with the series; `UserInterface.sparkSeries` stays, since ClockCheck 5
  uses it (its prose about the header's sparklines is a later batch's to restate).

## 3. The checks

On the PC (the laptop, 125%), one JVM at a time, through `AllChecks -f` unless said.

- **FrameCheck** (new, in DISPLAY): green, its eleven sections. 1-9 the frame in the real window (the
  ground, the strip's six figures with their clicks and tooltips, the panel over a map that keeps its
  place and zoom, the path line, Back, Esc and the crumbs, a crumb's page at its scroll, the wide sheet
  and its fold, the keys, what stays); 10 the strip at the laptop's 1,536 x 864 (the parts fit, Menu
  at the edge and still across a month); 11 three unchanged redraws leave the ground and the sheet
  within half a pixel on Government, Finances, Sectors and Services. The scroll under a crumb was shown
  red by mutation (the restore taken out: 240 px came back as 0).
- **UiSteadyCheck**: 3 reds, all main's. Section 2's `054-government-revenue` (F2, UX10's, by its
  known-reds row; the line's node count is 565 here, 540 in `gate.txt`, so the row is what passes it),
  and section 4 on `015-build-freight` and `024-people-household`: a month moves the place 0.6 px. That
  is F3 (UX7's, "its place is held as a fraction of a page that grew"): main's own run on the PC the same
  day (7b41beaba) is red on exactly these two pages (79.7 px to 80.3, 519.5 to 518.9), with
  `012-build-industry`, F3's row, green there as here, so which pages show it varies by run. Two
  known-reds rows in the ship file named them for UX7 until F3 was mended here (section 9). Main's
  run had 22 reds; F1 (`-services-`, `-infrastructure-`, UX9's) is green on the branch: its cause was the frame's, not the pages'
  content (UX1-notes 3 guessed the content). The page's scroller and the stage were sized from the
  page's wanted height, and a VBox grow at 125% snapped them one physical pixel short or long as the
  page's content changed. Both now ask for none and are grown to the window's foot. UX9's queue row
  ("mends UiSteadyCheck's -services- and -infrastructure-") has nothing left to mend there, and the two
  rows can leave `known-reds.txt`.
- **UiSteadyCheck after merging ASH3** (0.9.224): the same 3 reds on two runs; the first run also had
  two on `020-construction-timeline` (a toast, "[!] Your businesses have nowhere to build", gone between
  the two measures of an unchanged redraw). A toast fades on the wall clock (`TOAST_SECONDS`, 8 s): the
  month section 4 plays on the page before can raise one, and the walk's own pace decides whether its 8 s
  end between that page's two measures. The second run was green there, and the earlier three runs
  never showed it. It is a race in the harness, not the frame's, and it is not in the ship file's rows.
  If a gate run shows it, it goes to UX3, the toasts' batch.
- **ToastCheck, ClockCheck, ChartFitCheck, MoneyWordsCheck, NewUnitCheck, StepsCheck**: green.
- **KeptCheck**, run directly with the suite's flags (`AllChecks` stops it at 1,740 s here; it took
  2,359 s): 5 reds, each line main's on the PC. Main's classes (7b41beaba, a detached scratch worktree)
  gave the same lines the same day: section 106's "a month landing leaves the kept scroller where it was
  put" twice, section 59's "the kept page's signature equals the new page's at every month (7 differ)"
  and "...and the next kept draw sets it right again", and section 71's fixture "(3 of 6)", which is
  HT1-H's known-reds row. Main's run had a sixth, section 102's "soft-only renderer images have zero GC
  retention age", from a run without `-XX:SoftRefLRUPolicyMSPerMB=0`; with it the branch's is green.
  The first four are not in `known-reds.txt`: they are the PC's (the gate box runs main green), and the
  dry run says whether the box agrees.
- **ReplayCheck**: green (its section 10 was red while Menu stood off the 1,536 window's edge, until the
  strip fit). It logs 26 CSS warnings (a `String` cast to `Paint` in modena's scroll-bar buttons);
  main's ReplayCheck on the PC logs the same 26.
- **The wall clock, the PC's.** KeptTimingCheck (also run by `AllChecks -f TimingCheck`'s name match)
  misses 22 of its budgets here, and main's classes 22 the same hour. Its 29 kept-month medians, paired:
  677 ms on the branch, 681 on main, 15 higher and 14 not, from -15% to +11%. The strip's month
  ("the chrome's") is 4.1 ms, main's 4.7. MapCheck's 12 reds are its wall-clock budgets, as main's 12
  on the PC. TimingCheck's own sections are green. The gate box judges timing (`tools/nightly.sh`).

## 4. The model is untouched

The default `LongPlaytest` ran traced (`-Dplaytest.trace`, both data files named, one JVM each) on
main's classes (7b41beaba, a detached scratch worktree) and on the branch (bebb92bde). The eight CSVs
over the run's 2,405 months are byte for byte the same, by md5:

| file | md5, main and the branch |
|---|---|
| t-bank.csv | 479a397b8532b50323bebe98d59877b3 |
| t-bonds.csv | cfd3c3975ac954c9cfdb0ceae0e62e0f |
| t-borrow.csv | cb54f2229eece362e3346cdbb0bb3a1f |
| t-build.csv | 370a3f7b011261a16b184ad0bd99289e |
| t-house.csv | db935e436562e14e598d93923e69f821 |
| t-labour.csv | 18d7242471580f0f8d74f73f45463afe |
| t-month.csv | 872503b8741b1554e75cbe82d5d60254 |
| t-pop.csv | d0086a75ccca058998a49b474f5930ee |

Both runs end with the same two findings, main's known ones: "a building on the map moved" (DM5's row)
and "industry stands farther out than the homes" (CL7's), and took 1,774 s and 1,763 s. No ensemble:
the trace did not move. The later commits moved the strip's two classes into their own files and
touched no model class. The trace was taken before merging ASH3 (0.9.224, a model change of its own);
the merge adds none of UX2's, so the branch's trace is main's at every merge.

## 5. The pictures

`ui.PagePictures` on main's classes (7b41beaba) and the branch: `playtest 2400 1` (the default playtest
city at month 2,406) and a copy of slot 1 (UX1's scratch copy, copied again into this batch's scratch and
loaded through `GameFiles.scratch`, month 115). Each walk drew 123 pages, the same pages on both sides,
no page failing. Main has four more files, the `-whole` shots of the city, its drawer, the inbox and the
map: on main the city was a scrolling page (Build), and under UX2 it is the map, which does not scroll.

- **Three pairs** in `docs/studies/ux2/` (JPEG, quality 85; its README lays them side by side): the city
  as it opens, Services > Health > General care under its path line, and Sectors wide. No page opens in
  the panel yet (NARROW is empty), so the "panel page" of the brief is the page three levels down, its
  path line the panel's own.
- **The full sets** stay on the PC's scratch:
  `C:\Users\Jerus\AppData\Local\Temp\cbs-UX2-scratch\pics\` (`main-playtest`, `branch-playtest`,
  `main-slot`, `branch-slot`, 1920x1080 PNG). The branch's pictures were drawn at bebb92bde; the later
  commit only moved the strip's two classes into their own files (FrameCheck green on it).

## 6. For the manual

Not this batch's to edit (`docs/manual.*` untouched). What a manual edition would say:
- The city opens on its map; every tab's page lies over it, and the same rail button, the close on the
  path line, Back at the top or Esc puts it away.
- The path line over a page names where it is; each crumb goes back to its level, where the page is as
  it was left.
- The number keys 1-9 and 0 open the first ten tabs; Esc closes the page, then opens the game menu.
- The top strip: six figures, each opens its page; on a narrow window a figure's short line may
  give way, and its tooltip opens with it; Menu is at the strip's right end; the building chip
  opens the construction panel.
- The map's zoom and its key are at the bottom right.

## 7. Left for later

- Each page's narrow form for the panel: UX9-UX13.
- ClockCheck 5's prose on the header's sparklines.
- UX3: with "Needs you" and the inbox out of the strip, the laptop's 1,536 window has room for every
  figure's line again.
- UX7: F3 was not Build's alone. A month moved the place 0.6 px on whichever page grew a little that month
  (Build > Freight and People > Household money on this day's runs, main's and the branch's). It is mended
  here for every page, where the window holds the place across a month (section 9).
- `known-reds.txt`: F1's two rows (`-services-`, `-infrastructure-`, UX9) can go; the branch is green there.

## 8. The review's mends (REV-UX2's first look on fbce7a41a, 2026-11-29)

Each mend is at its cause, and each cause has a fixture in FrameCheck 12. All four were red on fbce7a41a's
frame (run with the new section and the old Frame, MapView and UserInterface) and are green after:

| P1 | the cause | the mend | FrameCheck 12, red before |
|---|---|---|---|
| 1 | On the ground no page redraws the map: a month's redraw reached `Frame.place()`, which never woke a map whose pump (`MapView.tick()`) had stopped with nothing to draw | `place()` wakes the map (`MapView.wake()`) at every redraw with the map in sight, on the ground or beside the panel; under the wide sheet the map stays covered | "a month on the map draws the map again": 83 frames, then 83 |
| 2 | `panKeysTo(null)` dropped the map that had W held; the key-up then went nowhere, and `keys()` panned the map under the sheet | `panKeysTo()` has the map it takes the keys from let them go (`MapView.releaseKeys()`, as `keys()` does when the window loses the focus) | "W let go under it leaves the map still" |
| 3a | `jump()`'s deferred `restore()` read whatever scroller was on show when it ran | each restore holds a ticket, the level and the city it was made for, and runs only while all three hold; every change of level moves the ticket | "People's crumb and Household money in one turn": 240 px on Household money, now 0 |
| 3b | `placeOf` outlived `anotherCity()` (a load, a founding) | `Frame.forget()` from `anotherCity()`: the scrolls, `shownKey`, Wide, and any pending restore | "another city forgets the last one's scrolls": People at 240 px, now 0 |

**The bare ground in `000-city--ux2.jpg`** (the desk chat's question). It was not P1 1 and not the frame's
size. The picture tool drew the ground before its tiles were painted. UX2 had given the city's pages the
map's wait with `name.startsWith("city")`, but a page's file name is numbered (`000-city`), so the ground
was drawn `SETTLE_MS` (400 ms) after the load. The drawer and inbox pictures, 4 and 8 s later in the
same run, show the whole ground at the right size, both before the mends and after. With the mends alone,
the redrawn picture at 400 ms was still bare. `PagePictures.shoot()` now reads the name past its number.
It also waits, after `MAP_SETTLE_MS` and capped at `MAP_WAIT_MS`, until the map's worker is idle and its
frames hold still, because the playtest's month-2,400 city draws its plans for longer than 4 s (main's
own land office map picture has holes). The slot's town is now whole at its first picture, and so is the playtest's city: `docs/studies/ux2/000-city--ux2.jpg` is redrawn at a7f1d398e (after ASH3's merge, which grows a different city by month 2,406; its README says so).

The checks after the mends (a7f1d398e, then the docs-only merge of d5a283570):
- `--fast`: exit 0. **FrameCheck**: green, 12 sections. **ReplayCheck**, **ToastCheck**: green.
- **UiSteadyCheck**: known reds only: F3's two rows in the ship file (UX7) and section 2's
  `054-government-revenue`, main's.
- **KeptCheck**, run directly (1,897 s here; `AllChecks` stops it at 1,740 s): one red, section 102's "soft-only
  renderer images have zero GC retention age". That red comes from running without the suite's
  `-XX:SoftRefLRUPolicyMSPerMB=0`, as main's direct run above did. The four page lines the PC gave before
  the mends are green on this run.

## 9. F3 mended at its cause (the orchestrator's word after the first dry run, 2026-11-29)

The first dry run (`cbs-gate-UX2-87ZRO1sN`) stopped on one new red,
`UiSteadyCheck | 4. 016-build-vehicles: a month keeps the page's scroller at its pixel` (68.3 px before,
67.5 after, of 254.0). F3 was the mechanism, not one page's fault. A kept draw left each scroller's vvalue
alone, and a vvalue is a fraction of the run. JavaFX's ScrollPaneSkin turns it back into pixels only when
the content's height changes, and only to the pixel grid's step. It does nothing when the window's height
changes, or for a page at its foot. A probe on the PC (the four F3 pages, a month each) showed the skin
holding a growing Industry page to 0.3 px, and the other three pages unchanged that month. Which page goes
red depends on the run and the machine.

**The mend** is `Kept.Places`, called once from `UserInterface.keepMenu()` for every kept draw. Before
the draw it takes the place of `menuScroller` and of every scroller Kept has made under the page's
column, in pixels, with its end: at the top, at the foot, or between. `Kept.of()` files each ScrollPane
it hands out, in a weak set, so no page is walked: a walk of Industry's 12,725 nodes cost 1.8 ms a month,
the filed set 0.03 ms. After the draw each place is put back as the layout measures the new content: in
the scroller's own content-height and window listeners, and once more in the scene's post-layout pulse.
- The place is clamped to the new run.
- A scroller at its top or foot is put back at that end.
- A page that has come to fit its window stands at its top. That is ASH2's restated KeptCheck 106: the
  orchestrator's mail of 13:29, and a bank page that shrinks from 1096 to 469 px.

The layout is the pulse's own. A first version forced `applyCss()` and `layout()` on the scene root
inside the draw, which restyles every node on the page every month, so it was dropped. Both versions
were green on FrameCheck 13 and on UiSteadyCheck section 4.

What the hold leaves alone:
- a scroller the draw moved itself (a tab's body sent to its top);
- one that moved while its sizes stood still between the draw and the frame: the wheel, a key, a
  dragged bar, or a jump a click queued (`Frame.jump`'s restore, `bringToTop`, the reveals, City
  History's `holdInPlace` and `scrollTarget`);
- one whose bar the player holds as the month lands.

The skin's own move as the content's height changes is the only move it overrides. City History keeps a
new scroller's place from the bottom (`keptScrollerFromBottom`); on a kept month the skin held it from
the top before this, as the hold does now.

**FrameCheck 13** causes each case on People, 240 px down. Red on 88b18f423 with the new section and the
old keepMenu; green after:

| case | 88b18f423 | after |
|---|---|---|
| a month grows the page 60 px, the next takes it away | 240.0, 239.7, 240.0 px (the skin's) | 240.0, 240.0, 240.0 px |
| a month makes the window 30 px shorter (986.4 to 956.0 px high), the next gives it back | 240.0 to 247.5 px FAIL | 240.0, 240.0, then 240.3 px |
| a scroll the player makes between months | 360.0 px, two months on 360.0 | the same |
| a page at its foot as a month grows it | 1012.8 of 1012.8, then 1012.8 of 1023.2 FAIL | 1012.8 of 1012.8, then 1023.2 of 1023.2 |
| a page at its top as a month grows it | 0.0 px | 0.0 px |

The checks after the mend, on the PC:
- **UiSteadyCheck**: section 4 green on all 123 pages ("lose their place 0, of 123"), the build rows
  with them. The one red left is section 2's `054-government-revenue`, F2, UX10's row. The ship file's
  two F3 rows are gone, and main's `UiSteadyCheck | -build-industry` row is retired through it (fix
  id UX2).
- **FrameCheck**: green, 13 sections. One AllChecks run printed a bare `NullPointerException` from
  "Thread-1" after "FrameCheck: all OK", at the JVM's exit. A direct run and a second AllChecks run
  did not show it.
- **ToastCheck**, **ReplayCheck**, **ChartFitCheck**, **MoneyWordsCheck**, **NewUnitCheck**,
  **StepsCheck**: green.
- **MapCheck**: 11 reds, every one a wall-clock budget (the sidecar, the screen's paint, a month's
  change, the stamp). The box's run at 88b18f423 is green, and the mend touches nothing of the map's.
- **KeptTimingCheck**: red on all 20 budgets, as it was on the branch's own run this morning before
  the mend. An A/B against 88b18f423, built in a scratch worktree and run the same hour, moved the 27
  medians by +0.8 ms on average, within the PC's noise. The chrome's lines, which the hold never
  reaches, moved by as much. KeptBench draws through `Kept.draw()`, not `keepMenu()`, so this harness
  never times the hold. Timed on the real window instead, `Places.of` plus `hold` costs 0.17 ms a
  month on Industry and under 0.04 ms elsewhere. The gate skips this harness as soft timing; the
  nightly judges it on the box.
- **KeptCheck**, run directly as the suite starts it (`-XX:SoftRefLRUPolicyMSPerMB=0`): all OK in 1,894 s,
  section 106 with it. ASH2's restated 106 is run again on the merged head once ASH2 ships.

## 10. The second dry run: a toast's room lands a frame late (2026-11-29)

ASH2 shipped as 0.9.226 and was merged at `e285dcb8e`. KeptCheck passed in full on the merged head (all OK in
1,853 s, section 106's nine "a month landing leaves the kept scroller where it was put" lines with it). Dry run 2,
`cbs-gate-UX2-fjGJH1Zv`, stopped on one new red, the first dry run's row with the same figures:
`UiSteadyCheck | 4. 016-build-vehicles`, 68.3 px before, 67.5 after, of 254.0.

**The cause.** The box runs the display harnesses under Monocle (`-Dglass.platform=Monocle
-Dmonocle.platform=Headless -Dprism.order=sw`). Under those flags the PC shows the same red with the same figures.
A probe (scratch, not committed) logged every change to the page scroller's value, content and window across the
month, with the stack that made it, and the page box's padding at each frame:
- the first frame after the draw laid the page out at its old height, 1,191 px, and the hold let go after it;
- the next frame grew the content to 1,240 px, and the skin's step moved the place from 68.3 to 67.5 px.

The 49 px is the page box's (`rootMenu`) bottom padding, 14 px and then 63. `ToastRoom` (TS1) sets it, from a
`runLater`, while a toast shows: 33 px of toast and its 16 px corner. Toasts come with a month's notices and leave on
an 8.7 s timer, so whether one lands after the first frame is timing, on any machine. Nothing else on the page changed:
its column is 1,169 px at its own width before and after.

A correction. This section, the mails of 17:53 and 18:46 and `8e7b51f11`'s message first gave another cause: the
column's height asked at two widths, under the box's fonts. That was inferred and never measured, and it was wrong. So
was the line that the page does not grow that month in the PC's own window: not measured. The figures, the late
landing and the mend are as they were.

**The toast's own leaving, closed too** (the orchestrator's word, 19:53). What the settled hold left: a toast leaves
8.7 s after it came, long after its month's hold, and the skin's own step alone followed the foot back, up to 0.8 px
off. It is F3 again, on a wall clock, so UiSteadyCheck's row could have flaked in another batch's gate. It was small,
so it is closed here and not queued, by arming the same hold where the padding changes. No wait and no tolerance was
added to UiSteadyCheck.
- `Kept.Places.across(page, change)` makes a change to the page's own box under the hold. A hold still waiting (a month's)
  keeps the place it took, which is the true one, and waits for this layout too; otherwise the page's place is taken then
  and there. `ToastRoom.fit()` sets the padding through it, coming and going.
- The holds waiting are now a weak set (`PENDING`), not one: a toast's hold can stand beside a month's whose place on the
  page the player has taken. A kept draw, or a page drawn new, lets all of them go, as before.
- The rules are the hold's: a page at its top stays there, one at its foot follows its foot (before, it kept its pixel as a
  toast came; a month's hold already moved it to its foot, so the two now agree), and a place the player takes hold of,
  or holds as the toast goes, is theirs.
- A page being drawn new (`settlingScroll`) is left to the rebuild, which puts the place back from `pageScrollAt`.
- FrameCheck 13 raises a real toast with no month and no redraw and runs its timer to its end (`life.jumpTo`), so nothing
  waits for the clock, at eight places 2.125 px apart, since the skin's step depends on how a place falls on the pixel
  grid. The furthest of the eight:

| case | without the arming, own window | without, Monocle | armed, both |
|---|---|---|---|
| a toast comes | 248.500 to 249.077 px FAIL | 248.500 to 249.257 px FAIL | 240.000, 240.000 px |
| a toast leaves | 254.998 to 255.522 px FAIL | 250.525 to 251.305 px FAIL | 240.000, 240.000 px |

The tolerance was tightened after those runs from 0.5 to 0.1 px, since the hold is exact. ToastCheck 3 gains the foot.

**The mend**, still in `Kept.Places`, still once for every scroller Kept keeps:
- The hold lasts until `QUIET_PULSES` (2) frames in a row move no held scroller's content or window, or until every
  place is the player's.
- It never lasts past `MAX_PULSES` (60) frames.
- The next kept draw, or a page drawn new, lets it go at once, as before.
- A waiting hold is held weakly, so a window dropped while its hold waits for a frame is never kept by it.

What the hold leaves alone is unchanged (section 9).

**FrameCheck 13** gains two cases. The bench's `monthWithLateHead` and `monthGrowingLate` make the month's change in
the scene's post-layout pulse of the first frame after the draw, so the next frame is the first to lay it out. With
the first-frame hold (`e285dcb8e`'s `Kept.java`, the new section) both are red; with the mend both are green:

| case | first-frame hold | settled hold |
|---|---|---|
| the window 30 px shorter a frame late | 240.3 to 247.5 px FAIL | 240.0, 240.0 px |
| ...given back as late | 240.3 px | 240.0 px |
| a page at its foot grown a frame late | 976.0 of 976.0, then 963.2 of 1023.2 FAIL | 976.0 of 976.0, then 1023.2 of 1023.2 |

The checks after the mend, on the PC:
- **UiSteadyCheck** under Monocle: section 4 green on all 123 pages (`016-build-vehicles` OK, "lose their place 0, of
  123"); the one red is section 2's `054-government-revenue`, F2, UX10's row.
- **FrameCheck**: all OK in its own window and under Monocle.
- **KeptCheck**, run directly as the suite starts it: all OK in 1,774 s, section 106's nine lines with it.
- **ChartFitCheck**, **MoneyWordsCheck**, **NewUnitCheck**, **ReplayCheck**, **StepsCheck** and **ToastCheck** under Monocle: green. UiSteadyCheck in its own window: "lose their place 0, of 123", F2 the one red.

## 11. The thumb taken hold of while the hold waits (REV-UX2 on 779bc1f6a, 2026-11-29)

P1. With the hold lasting some frames, a press on the page's thumb after the first frame and before the late layout
left it in force: a thumb's press only notes where the drag starts (ScrollBarSkin), so the value had not moved and
`theirs` was still false, and the putting-back moved the value under the held thumb. `dragged()` was read only as the
hold began.

**The mend**, in `Kept.Places`:
- While the hold waits, each held scroller hears MOUSE_PRESSED (an event filter, off when the hold lets go). A press on
  its own vertical bar, or anywhere in it where it pans, makes the place the player's at the press (`grips()`). The
  event says so for any button. Node's pressed flag is set for the first button alone, and the thumb starts a drag with
  any.
- Every putting-back looks for a held bar first (`dragged()`), not only the start. A toast's hold (section 10) starts
  and puts back through the same two, so the rule is its rule.

**FrameCheck 13**: the toasts cleared, the bench draws the page again in place (no month, so no toast comes), presses the
thumb in the post-layout pulse of the first frame after the draw, through the scene's own mouse entry, then makes the
window 30 px shorter; the pointer never moves. The scroller's value after, 240 px down:

| the press | 779bc1f6a | mended | without the filter | without the second look |
|---|---|---|---|---|
| with the first button | 0.2495 to 0.2418 FAIL | 0.2495 | 0.2495 | 0.2495 |
| with the second button | 0.2492 to 0.2415 FAIL | 0.2492 | 0.2492 to 0.2415 FAIL | 0.2492 |
| its press unheard (the pressed flag alone) | 0.2492 to 0.2415 FAIL | 0.2492 | 0.2492 | 0.2492 to 0.2415 FAIL |

So each half is needed on its own. Under Monocle (the box's flags) the mended values stand at 0.2563, 0.2561 and 0.2561.

The checks with both mends in, on the PC:
- **FrameCheck** and **ToastCheck**: all OK in their own window and under Monocle.
- **UiSteadyCheck** under Monocle: "lose their place 0, of 123", F2 (054) the one red. In its own window the same.
- **ReplayCheck** under Monocle: green.
- **KeptCheck**, run directly as the suite starts it: all OK in 1,873 s, section 106's nine lines with it.

## 12. A thumb held before the toast's timer ends (REV-UX2 on 0df7c2f56, 2026-11-29)

P1. A toast can arm a fresh hold over a thumb already held with the second button: the press filter was on only while a
hold waited, so it missed that press, and `dragged()` read the first button's flag alone. `across()` also took a fresh
hold over one whose place was already the player's. A toast that left before the pointer moved could put the place back
under the held thumb.

**The mend**, in `Kept.Places`:
- Presses are tracked for every button on each scroller Kept keeps (from `Kept.of()`) and on the page's (from `ToastRoom`'s
  constructor), hold or no hold: one static filter, `GRIP`, added once however often it is asked for. `GRIPPED` holds a
  scroller from the press that takes it to the first mouse event through it with no button down, so a release that went
  elsewhere is not remembered past the pointer's return. `dragged()` reads it, at arming and at every putting-back.
- A press still marks the place the player's in every hold that waits, so letting go at once does not bring the hold back.
- `across()` leaves a waiting hold's place theirs once it is theirs, and makes the padding's change alone.

**FrameCheck 13**: the bench's `toastLeavesTaken` raises a toast, ends its timer, has the player take the place, and once
the foot's first frame is laid out makes the window 30 px shorter, which the skin does not follow and a hold would. The
value at the foot's first frame and after the window's, on the PC's window:

| the player's hand | 0df7c2f56 | mended | red with this taken out |
|---|---|---|---|
| thumb, first button, then the toast leaves | 0.2464 | 0.2464 | |
| thumb, second button, then the toast leaves | 0.2459 to 0.2385 FAIL | 0.2464 | `GRIPPED.add` |
| thumb, press unheard, then the toast leaves | 0.2464 | 0.2464 | |
| thumb in the foot's first frame (the toast's own hold): first button | 0.2459 | 0.2459 | |
| ...second button | 0.2459 | 0.2459 | |
| ...press unheard | 0.2459 | 0.2459 | the second look (`put`'s `dragged()`) |
| ...pressed and let go at once | 0.2459 | 0.2459 | the press's mark (`taken`) |
| thumb, second button, as a redraw's hold waits and the toast leaves | 0.2459 to 0.2385 FAIL | 0.2464 | |
| the page scrolled 40 px on, as a redraw's hold waits and the toast leaves | 0.2869 to 0.2782 FAIL | 0.2870 | `across()`'s keeping |

The pressed-thumb cases of section 11 gain the press let go at once (red without the mark, 0.2459 to 0.2385); the second
look is still what the unheard press needs there (0.2492 to 0.2415 without it). Under Monocle every case is green (0.2529,
0.2526 and 0.2951). Where the mended value differs from 0df7c2f56's, the toast's foot was followed by the skin's own step,
which is all that moves a place the player has.

The checks on the mend, on the PC: **FrameCheck** and **ToastCheck** all OK in their own window and under Monocle;
**UiSteadyCheck** "lose their place 0, of 123" in both, F2 (054) the one red; **ReplayCheck** green under Monocle;
**KeptCheck** in full, ALL OK in 2,389 s.

## 13. A press whose release is lost (REV-UX2 on 7e3b14d81, 2026-11-29)

`GRIPPED` was cleared only by a no-button event through the same scroller, so a press whose release never came (the focus
taken mid-press, a scene replaced) left a live scroller marked, and its holds refused, until the pointer moved over it.

**The mend**, in `Kept.Places` alone: the press that takes hold of a scroller hears what ends it (`heed()`). `GRIPPED` is
cleared by any mouse event in the scene with no button down (`LOOSE`, a scene-wide filter), by the window losing its focus
and by the scroller leaving its scene (`GONE`). The scroller's own filter hears presses alone now.

**FrameCheck 13**: the thumb pressed with the second button, the window's focus taken before the release
(`WindowHelper.setFocused`, as its peer tells it), then Space: the clock starts, its redraw finds the window 30 px shorter,
a month lands, Space pauses it. No mouse event comes between. The place, 240 px down:

| | own window | Monocle |
|---|---|---|
| 7e3b14d81's `Kept.java` | 240.0 to 247.5 px FAIL | |
| the focus and scene clears taken out | 240.0 to 247.5 px FAIL | |
| mended | 240.0, 240.0 px | 240.0, 240.0 px |

The scene-wide filter and the scroller leaving its scene have no case of their own: one case was asked for, and the focus
is the one it takes. FrameCheck all OK in both displays; UiSteadyCheck under Monocle "lose their place 0, of 123", F2 (054)
its one red. KeptCheck was last run in full before this (section 12).

## 14. Dry run 3 (2026-11-30)

`cbs-gate-UX2-Ykco5ox9`, on `f05d35bbd` (main `ddbe3a946`, 0.9.228, merged). FrameCheck all OK and UiSteadyCheck "lose their
place 0, of 123" on the box: F3's red is gone there. It stopped on one new red, KeptCheck's section 80: "Policy's Taxes ›
Profit page: a policyRow was found on the page of this city, to put the pointer on".

**The cause is main's.** KeptCheck run on plain `ddbe3a946`, on the PC, is red on the same line, with the page at the same
month (3681): section 80 wants a row with a click on that month's Profit page, and main's played city has none.
0.9.226 and 0.9.227 had one (dry run 2, BPM1's gate). KeptCheck is nightly, so MKR1's gate (0.9.228) did not run it. The
same red is in ASH4-A's dry run, whose own model change moved the city. UX2 touches no model and not PolicyScreen.

It is named in the ship file under HT1-H (a fixture that finds its condition in main's played city instead of causing it).
The kept run judged again with that row: exit 3, known reds only.
