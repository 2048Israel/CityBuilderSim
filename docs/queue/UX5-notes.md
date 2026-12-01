# UX5 - the map's hooks: notes

Batch UX5, built by a headless Opus session from the orchestrator's brief (`docs/queue/UX5.md`), on
`batch/UX5`, cut from main at 0.9.229 (UX2) and merged with it through 0.9.239 (UX4's bundle and PL1). Every call this batch took
without Jerus is marked ★.

## 1. What was built

**No need has a figure by district** (the brief's "first job is to say so"). Every need of `CityNeeds.Kind` is
measured over the whole city: the road's load, a school's seats, the homes, the grid. What a district holds is the
map's own counts of buildings, which nothing in the model reads. So a need tints no district; it lights the kinds
that would answer it (`MapBuildings.need()`, `MapCards.lightNeed()`, for UX4's sidebar to call). 16 of the test
city's needs light buildings; 8 have none (the treasury's, the ground's). Out of scope and not done: giving a need a
figure by district, which is a model batch.

1. **A card on a building** (`ui/MapCards`, 264 px). A click on a building on the plain ground opens it beside the
   building: UX6's icon in its colour, the name, whose it is ("The city's" in Building pink; "The market's · " and
   the sector's name, or "the bank", in Business violet), what one does with its figure in the words of Build's card
   ("seats 300 children"), its staff and their bar, its cost a month, how many stand and are on site, and a link to
   its page (the sector's books, the system's page, Transit's, Ports'...). Esc, its ×, a click on no building and a
   click on another building close it. It follows its building as the map moves and hides while that is off the view.
2. **A page lights its buildings** (`ui/MapLit`, drawn over the map's picture). Each building of the set is outlined
   in its owner's colour with a light fill; past 4,000 in view the tiles that hold any are tinted; at the far nodes,
   where a building is under a pixel, the districts that hold any. A legend at the map's top left (224 px) says the
   set, its kinds and how many of each, six at most and the rest counted, and leads back to the page. The sets: a
   sector's books (its works; Freight's with the sea terminals it operates), Services' areas and pages (the kinds
   that serve the page's measures), Infrastructure's Transit, Freight and Ports, Build with kinds on its order.
3. **The way there.** Every page is wide today and covers the map, so a page with a set has an "On the map" button
   on its path line: the map comes forward with the set lit, where it was, and the legend's link leads back to the
   level the page was at. In the panel (the pages UX7 to UX13 will narrow) the set lights by itself while the page is up.
4. **The key folds by the zoom.** UX2 built the button; the key had a second fold of its own (its head, saved in
   GamePrefs). The head now folds it to that button, and the second fold is gone. The land office's rows are in the
   same box: it is one key, drawn for what the map shows (MapView's own), so nothing had to move.

| file | what |
|---|---|
| `MapBuildings` (new, 232) | the pure model the screens draw: whose, the card, the lit sets |
| `CityMap` (+369), `LandMap` (+8), `BuildCard` (+15, BMD1's lines in it) | read-only: what stands where, the building of a painted plot, one that stands' figure |
| `ui/MapCards` (new, 523), `ui/MapLit` (new, 406) | the card, the legend, the lit set |
| `ui/MapView` (+147), `ui/Frame` (+32) | the hooks: a click reported, a set lit, what follows a frame drawn, Esc |
| `InputLog`, `InputTimeline`, `ui/InputRecorder`, `ui/ReplayMode`, `ui/ReplayCamera`, `CameraPath`, `ui/FollowRules`, `ui/UserInterface` | REV-UX5 1: the plain ground's view and its card in a recording |
| `GamePrefs` (-6) | the key's saved fold |
| `MapHooksCheck` (new, 1,391), `ui/MapBench` (new, 646), `ReplayCheck`, `UiSteadyCheck`, `ui/SteadyBench`, `ui/PagePictures` | the checks and the pictures |

`ui/MiniMapFrame.java` is in the brief's list and is untouched: the hooks are the big map's, and the small one's
clicks move it. How the map draws its ground is untouched: one line of `MapView`'s draw calls `lit.draw()` after it.

## 2. The calls ★

1. ★ **Ownership is the kind's.** The model has no building with an owner, an age or a staff of its own: a kind is
   the city's, a sector's or the bank's, and its staff and wages are its kind's. So the card's staff and cost are one
   building's share of its kind's (the posts its employer offers, filled at the city's rate for their type); mockup
   1's "built 1906" is left out, and mockup 9's one kind with "the city's 2, the market's 9" cannot be.
   `MapHooksCheck` 2 adds a sector's kinds' filled posts up to its workers, so the share is the books'.
2. ★ **Its cost is its upkeep and its filled posts at today's wages**, `BuildCard.runningCost()` for a kind whose
   every post is offered. What it uses (power, goods) is its owner's books', and the tip says so.
3. ★ **On-site buildings have no place on the map**, so mockup 2's "its sites dashed" cannot be drawn: the legend and
   the card give how many are on site.
4. ★ **The card and the lit set are the plain ground's.** With the land office's tools a click is its offers' and
   nothing is lit. A click reads a building at the nearest scale (L0, 3.2 px a plot and closer), where the map draws
   them one by one; further out it opens nothing (REV-UX5 5: the next scale paints blocks, and was read too). A quay is its terminal's and is not clicked.
5. ★ **The card stays under a wide page** and is there when the map comes back; the land office's tools, the menu,
   another city and its building pulled down put it away. Its link closes it.
6. ★ **Esc closes the card first**, then a set lit by hand, then what Esc did before (Frame's, the menu's).
7. ★ **"On the map" holds the kinds, not the page**: next month's counts are read again for the same kinds, since the
   page's own state may have moved on. Esc, the legend's × or any page puts it out.
8. ★ **Build's "selected kind" is a kind on its order** today (`orderQty`). UX7's placing ghost takes
   `MapBuildings.kind(game, template)`.
9. ★ **A plan may hold a building another district counts** (carried over the line, or packed into a home's ground),
   so near views read every district in view, not those that count the kind; `MapHooksCheck` 6 has the case.
10. ★ **`GamePrefs.mapLegendFolded` is gone**: the key starts folded, as UX2 left it. An old preferences file's line is
   ignored.
11. ★ **Streets, rails and pipes are lines, not buildings**: Roads lights nothing and has no button.
12. ★ **The legend and the card keep below UX3's alert row always**, with no alert up too (`MapCards.TOP`), so an alert
   that comes or goes moves neither.
13. ★ **"On the map" stands with the path**, ten pixels after its last word, not at the line's right end: UX3's marks
   are drawn over that end on a wide page.

## 3. The checks

- **MapHooksCheck** (new, 13 sections since REV-UX5, section 9 below): all OK. 174 kinds' owners (the city's, the sectors', the bank's);
  every kind's card figure against its getter; what stands where against the painter's plots on the coast fixture,
  plot for plot (166 kinds painted); a click on each of the 149 kinds the young town draws (52 the city's, 96 the
  market's, 1 the bank's); closing, Esc, ×, pulled down, a month; the lit set pixel for pixel (the canvas differs
  inside the outlines alone, and is the picture before once put out); the pages; the needs; the key; another city.
- **Twelve mutations**, each red where it should be (compiled in front of the classes, the tree never edited for it):

  | mutation | red lines |
  |---|---|
  | the owner told wrong | 21 |
  | the cost of every post, filled or not | 2 |
  | the card shows the posts for the filled | 3 |
  | the set unfiltered in a plan | 9 |
  | only the districts that count the kind are read | 0, so section 6 gained the carried building; then 2 |
  | a box a plot off | 6 |
  | Esc leaves the card | 6 |
  | the card stays where it opened | 3 |
  | a set lit by hand outlives its page | 2 |
  | the office's tools keep the card | 2 |
  | a need lights every kind | 3 |
  | nothing forgotten with the city | 2 |
- **UiSteadyCheck** (5 new: a card open, a set lit, a set lit in the panel): an unchanged redraw moves neither, makes no node
  and grows nothing; a month keeps the map's place and zoom and the card and the legend where they were. Its one red is
  main's (`-government-revenue`, UX10).
- **The named harnesses on 0.9.235 with GB7** (one `batch-check.sh` call, the laptop beside seven other sessions, the box
  busy with an ensemble): FrameCheck, MapHooksCheck, MapCheck (13 wall-clock lines soft, none counted), BuildCardCheck,
  ReplayCheck, ToastCheck, AlertsCheck, StaleCheck, BridgeMapCheck green; **KeptCheck** (106 sections) and **UiSteadyCheck** (127
  pages) with main's own line each and no other ("suite known red only - 2 harnesses"): KeptCheck's
  `policyRow was found on ... Taxes › Profit page` and UiSteadyCheck's government-revenue, both in `docs/notes/gate.txt`.
- **On 0.9.236** (ASH4-A merged; no file of `ui/` in it): the compile, the maps, Stale (0 firm), MapHooksCheck and FrameCheck
  again. FrameCheck all OK. **MapHooksCheck went red once there and the check was mended**: "the map's plans are not drawn",
  its eight-second wait for the map's worker run out on the laptop (the worker is at the lowest priority, section 8). The
  bench now waits for the worker itself (`PagePictures`' measure: nothing queued or running and no frame drawn, 180 s at
  most), in `MapBench.all()` and `show()`; nothing a section asserts changed. All OK after it, on the same laptop.
- A two-hour call is not enough for ten long harnesses on a full laptop: the call was stopped at 16:08 and its runner
  finished by itself within twenty minutes, its logs whole.
- A slip of this session's: `sh tools/gate-box.sh --status` is no status call. It made a run named `--status` on the box
  (`~/cbs/runs/cbs-gate---status-YLvcoUYg`), which stopped at once (no such branch); no process of it is left.

## 4. The model is untouched

The default LongPlaytest with `-Dplaytest.trace`, main (8f78eaac8, 0.9.233) against this branch merged with it, at 4 GB:
both "All checks passed.", and the eight md5s are equal one for one (and are UX3's own):

| trace | md5, main and UX5 |
|---|---|
| t-bank | b17dc762fee390f0a29891d7594ebb5d |
| t-bonds | e7d8202f1966da022dc94abd5466c7fd |
| t-borrow | 85e65a1f353fea983a8471301c1d2bbe |
| t-build | 6f749e8b13e286303b690bdde7cdd00a |
| t-house | 666ae162b6ecb1cbfb5b7eecca2b903e |
| t-labour | c9d7ad5b039023e74215c6aca4edbd3f |
| t-month | e599abf6dfdaba032904fb9a5f5aa453 |
| t-pop | 8b933a09640ba7e95ac99d85e5028ebf |

Main's SW1 and WM1 moved its own figures after that (0.9.234, 0.9.235); what this batch adds to the model's classes is
readers alone (`CityMap`, `LandMap`, `BuildCard`, the new `MapBuildings`), and it deletes `GamePrefs.mapLegendFolded`.
No ensemble is owed.

## 5. The pictures

`ui.PagePictures`, main (8f78eaac8, 0.9.233) against this branch merged with it, 1,920x1,080, the two runs on the same
renderer (`-Dprism.order=sw`), compared by md5 of the pixels. Three reasons move a page: **the button** ("On the map",
about 2,880 pixels beside the path, y 58 to 85, and nothing else on the page); **a count-up** (the Sectors list's and a
sector's head's, which move main against main too: UX3's notes); **the mouse** (the real one on this screen hovers a cell or
a card in one run and not the other: cropped and looked at, not mine).

| city | pages the same | the button (mine) | count-up | the mouse |
|---|---|---|---|---|
| a copy of slot 1, month 114 | 118 of 133 | services-health overview, general-care, childcare, books; services-education overview, basic-ladder, books; sectors-construction's five | 048 sectors; 049, 050 as well as the button | 000-city, 002-city-alerts |
| the playtest's, month 601 | 99 of 137 | 026, 027 (services-health), 031 (its books), 045 (infrastructure-transit), 049 to 053 (sectors-construction) | 048, 049, 050 | 000, 002, 044, 046, 047, 054 to 073, 096, 121 |
| a fresh city, month 1 (on 0.9.232) | 125 of 125 | none: it has no such buildings | | |

Since then one margin was added (call 13), which moves the same twelve pages' button ten pixels and nothing else;
services-health general-care, services-education basic-ladder, map-card and map-lit drawn again on the final code and looked at.

New pages, the branch's alone: `124-map-card`, `125-map-lit`, `126-map-panel`. Looked at 1,920 and at 1,536x864:
- The card beside a school: "The city's" in pink, "seats 300 children", Staff 24 of 48 and its bar, $2,618 a month, "The only
  one", "Education › Basic ladder ›". Beside a Community Health Centre: serves 6,230 people, 36 of 69, $507k, "One of 11".
- A sector's works lit: the outlines stand clear of the neighbours, the legend under the alert marks at the left, the
  count of each kind, "Up close, click one for its card" (its words since REV-UX5 5), the link back.
- The panel: the legend beside the panel's edge, the page and the map in one picture.
- The button beside the path: clear of the alert marks on a wide page, and of the path's last word.
- At 1,536 nothing overlaps: the card, the legend, the marks, the key's button and the zoom.
- Utilities' and Safety's pages have no button in slot 1: the city has no such building. Right.

A few are in `docs/studies/ux5/`.

## 6. For the manual

Not this batch's to edit. What a manual edition would say:
- Click a building on the map for its card: what it is, whose, what it does, its staff and what it costs a month;
  the link at its foot opens its page. Esc closes it.
- The city's buildings are pink, the market's violet, here as on Build.
- A page about some buildings has "On the map" beside its path: they are lit there, with a list of what is lit and a
  way back. A business's books light its works; a service's page the buildings that provide it.
- The map's key folds to its button by the zoom.

## 7. Left for later

- **UX4**: `ui.frame.cards.lightNeed(need)` lights what answers a need; false where nothing does.
- **UX7**: `MapBuildings.kind()` for the placing ghost; its Build page in the panel lights its order by itself
  (`MapCards.pageSet()`, "build").
- **UX8 to UX13**: a page that gains a narrow form lights its set in the panel with nothing more to do; a new page with a
  set adds its case to `MapCards.pageSet()`.
- **A need by district** (the brief's item 3 as drawn) wants the model to measure one: a school's reach, a street's
  load by place. Nothing was queued: it is Jerus's to ask for.

## 8. Found, not built: EDL1

The first picture run stood still nine minutes on a full PC (another session's suite beside it). Thread dump: the FX
thread waiting on `EarthData`'s lock; its holder a `globe-picture` thread inside the inflater, runnable and not scheduled,
for it and `city-map` run at `Thread.MIN_PRIORITY`. Java's priorities are Windows' own, so a low thread beside a full set of
normal ones is starved, and the window waits on it. `-XX:-UseThreadPriorities` cleared it, and every picture here was run
with it. A player with a busy PC can meet it. Queued as **EDL1** (the ship file); not this batch's, which draws no terrain.

## 9. REV-UX5's findings

The review of a9f9c0343 (eight findings). Each was checked against the source and **all eight stand**; seven are mended
here and the eighth is the merge's one step.

1. **A recorded click had no view (P1).** The log kept the land office's map alone. Now the plain ground's view is logged too
   (`UserInterface.loggedMapView()`), as a MAP_VIEW with a bit of its own (`InputLog.PLAIN` beside `GLOBE`; a land office's
   view still writes 0 or 1 and reads as it did, so old logs play as before and no format moved), polled a frame as the land
   office's is and **logged again before a press or a release when it moved since**, to the last digit. Follow puts it on
   before the click it is for, also while catching up, and takes a page over the ground away when the log is on it.
   ★ The building opened is logged as well (a new kind, CARD, at the end of `InputLog.Kind`): a click is read off the painted
   tiles, and a month just loaded in Follow may have none under the point yet, so the card shown is the one the sitting had
   whatever the copy has painted. ★ A month loaded whole in Follow keeps the plain ground's view, card and lit set, as the
   land office's map was kept; before, every month of a sitting put them away.
2. **The lit frame and the pointer cost the city (P1).** Now by the tile: a district's plan is handed out as it stands
   (`CityMap.standOf()`, the same object until the plan or its packing is redrawn), a frame counts the lit on each tile in
   view once a plan and decides on the 4,000 **before one building is made**; the yards and the shore's works are indexed by
   tile once a change of the map (`changes()`), with their types; a pointer reads its own tile's boxes; the far districts are
   kept in rows. Measured on a copy of slot 7 (Rome, month 1,693, 280,783 buildings, 47 districts; the probe in front of the
   same classes, the branch before and after, 1,920x1,080, medians of 12 on the laptop beside other sessions):

   | Rome, Real Estate lit (250,283 standing) | before: first, again, panned (ms) | after |
   |---|---|---|
   | 8 px a plot, tiles tinted | 2.02, 1.99, 1.96 | 0.50, 0.13, 0.11 |
   | 3.2 px | 4.56, 2.91, 2.82 | 0.38, 0.06, 0.03 |
   | 1.6 px | 11.64, 9.32, 9.26 | 0.67, 0.11, 0.10 |
   | 0.8 px and out, districts | 0.20, 0.03, 0.02 | 0.20, 0.01, 0.01 |
   | Manufacturing (1,185), 1.6 px, 337 outlined | 0.86, 0.26, 0.38 | 0.60, 0.28, 0.30 |
   | the pointer on a building, 2,000 asked | median 204 us, mean 295, 95% 877 | median 4.1 us, mean 6.8, 95% 9.2 |

3. **Fractional layoffs (P2).** A card's posts are now its building's part of the whole posts its employer offers, job type by
   job type (`MapBuildings.offered()`, from `BuildingManager.getPostsOfferedBySector()` and the grid's own), so staff and pay
   add up to the books.
4. **A lab "exports 0 a month" (P2).** Not a third set of words: BMD1's own change to `BuildCard.figures()` (928338e59: a lab
   "holds 100 research posts", and a planted stand "grows" its wood, with `BuildCardCheck`'s lines) is applied here word for
   word, so the two branches merge as one change. `ResearchView.isLab()` is what the check asks by.
5. **L1 was clickable (P2).** `buildingAt()` reads L0 alone (call 4).
6. **The globe left the card up (P2).** `MapView.draw()` runs the hook whatever it drew (the globe's frame and a loading map's
   returned before it); `planeFrame()` is null in both, which hides the card; it is not closed.
7. **Later sites (P2).** A district with a works' later sites and none counted is tinted, in its sites' owner's colour.
8. **Where UX4 meets (P1 at integration; done in section 10).** UX4 (90a16d680) is not on main at this commit, so `MapCards.follow()`'s right
   boundary is still the view's width. **The merge's one step:** in `MapCards.follow()`, `double vw = f.width()` becomes
   `map.cardsWidth()` (UX4's, after `NeedsBar.place()` has reserved its width). `Frame.forget()` takes a boolean now
   (`forget(keepsCards)`, true for a replay's other month): keep it where UX4 touches that call.

**The checks, and what each mend's mutation turns red** (compiled in front of the classes, the tree never edited for it):

| mutation | what turned red |
|---|---|
| the plain ground's view not logged | 12: "the plain ground's view is logged before the press made in it..." (2 presses, 0 plain views) and what Follow opens |
| a view that moved not logged again before a press | 12: the same line (2 presses, 4 plain views, not the last digit) |
| the logged view not put on in Follow | 12: "each is the building under the recorded click in the copy's own view"; the cards' turn |
| a month loaded in Follow forgets the ground's card | 12: "followed, the same two cards open in their turn, and a month loaded closes none"; the building under the click |
| the card opened not logged | 12: "...and the cards as they opened" ([]) |
| the buildings made before they are counted | 11: "...not one building is made" (40,982 made); "each box of the tiles in view looked at, twice at most" (122,946 for 40,986) |
| the tiles' rows thrown away each frame | 11: "the same frame drawn again looks at no box" (81,964), the pan, the panned frame again, a building more elsewhere |
| the yards and the shore's works indexed at each call | 11: the same frame again ("indexes nothing"), a building more elsewhere (indexed 2, not 1), the pointer's "indexes nothing" |
| the pointer reads the whole district | 11: "the pointer on a building looks at its own tile's boxes alone" (400 of 400 past their tile's) |
| posts x share, unrounded | 2: the cards' posts job type by job type (NO_DIPLOMA 67.2980 for 67), their staff, their pay |
| a lab's card as an office's | 2: "a Research Lab's card says the research posts it holds", "no kind's card says it exports nothing" |
| a click read at L1 | 5: "at 2.0 px a plot, where the map draws blocks or less and no building, a click on one opens none" |
| the globe's frame without the hook | 13: "on the globe, which draws no building, the card is not shown, and not closed" |
| a district of later sites alone left out | 11: "far out every district with a site of theirs is tinted" (3 of 4; 5 of 8) |

`ReplayCheck` has the plain view and the card in its round trip of every kind, the codes 0 and 1, and the timeline's state on
the ground, under the land office's map and back; 13 sections of `MapHooksCheck`: 2 gained the lab and the layoffs, 5 the
blocks' scales, 6 its far districts without the skip that hid finding 7, and 11 to 13 are new (a grown city, a sitting
recorded and followed, the globe over a city on Earth).

Run on 670a471b8 (the mends, on 0.9.236): `MapHooksCheck` all OK on the gate box (122 s); `ReplayCheck FrameCheck BuildCardCheck
UiSteadyCheck KeptCheck MapCheck ToastCheck AlertsCheck BridgeMapCheck LabourCheck` on the box, exit 3: the only reds are main's
(KeptCheck's policy row, UiSteadyCheck's government-revenue), and MapCheck's two timings soft. `tools/pick.sh` says ALL
(`AllChecks` gained a row) and asks for a threading review of `ui/UserInterface.java`: every line added there runs on the window's
thread, in a frame's poll or a replay's event, and starts no thread.

Run again merged with origin/main (0.9.237, FC3; the box had an ensemble, so the laptop, one at a time): `MapHooksCheck ReplayCheck
BuildCardCheck UiSteadyCheck ForeignChoiceCheck`, exit 3, the one red UiSteadyCheck's government-revenue (main's). Stale 0 firm.

**The pictures.** The legend's hint changed (finding 5), so the study's three with a legend are drawn again (the same cities, the
classes of 670a471b8, the land office's page walked before as in the first set): **the hint's own line is
all that moved** (727 pixels of each), but for the panel's OWES tile, which the first set caught lit under the PC's own pointer.

## 10. REV-UX5's second look

The second look (at 1285163ba) cleared 3 and the index and plain-view format, and left two P1s. Both stand, and both are mended
with a check each. Main's 0.9.238 (UX4's bundle) and 0.9.239 (PL1) are merged, with the merge's one step of finding 8: `MapCards.follow()`'s right
boundary is `map.cardsWidth()`, the cards are placed after the sidebar (`Frame.place()`), `Frame.forget(boolean)` is kept, and
`NeedsBench.over()` asks `MapView.overCanvas()` for the key, the buying card, a nation's and the hover's by name: it took the last four of
the stack the card and the legend were added to, and read none.

1. **A replayed plain-map gesture could leave the recorded view (P1).** What the smooth hand had still to ease (a wheel's notches,
   a drag's glide) carried the copy's view past the one the log says. Now:
   * the log's view is **held**: Follow keeps the plain ground to it while it is the log's (`ReplayMode.holdGround()`), before and after
     each input re-enacted and at each frame's step, so a view moved by what was re-enacted is put back until the log has the next;
     ★ it was set once and let go;
   * what is easing is let go when a view is put on (`CameraPath.Smooth.settle()`, `ReplayCamera.settle()`, in
     `MapView.replayShowView()`): the zoom still to do and the velocity, the drift and the keys' ask kept;
   * ★ a wheel or a held key re-enacted on a held ground moves nothing of its own (`MapView.replayWheel()`, `replayCamera()`,
     `UserInterface.replayHoldsGround()`): the log has the view the turn left. An old log (no plain view) eases as it did.
   ★ The land office's map (and the globe) in Follow settles at its markers too: its views are put on by the same
   `CameraPath.Smooth.settle()`, which ends that map's own overshoot past the logged view. It is kept.
2. **What stands in no plan was made before it was counted (P1).** Yards, the shore's works, the works at sea and the mines' and
   wells' sites go by the tile now, as primitives (`CityMap.Apart`: the box, not a `Standing`): `count()` says how many a tile holds
   with none made, `into()` makes them once, when they are outlined. `MapLit` counts every tile in view, in plans and not, and
   decides on the 4,000 before any is made (`MapLit.Loose`, `Tile`); a box that reaches over several tiles is counted once, on the
   first of the view's it is on, and **tints every tile it reaches over**. `sitesOn(d, was)` gives the same one back by the
   district's version and the sites' generation, so a view of more districts than `SITE_LISTS_KEPT` (64) builds nothing a frame. The
   pointer reads its own tile's boxes there too (`apart().at()`, `sitesOn().at()`).

★ **Found on the way, not mended:** a Rail Depot whose count the model has let go (0) is drawn by the map a while longer, and a
click on it opens no card (`MapCards` refuses a kind the city has none of). It is the plan's lag; nothing is wrong with the card.

**The checks.** `MapHooksCheck` 11 gains a coast (`inNoPlan`: 53 districts, every plan drawn, 393 sites worked, 12 shore works, a
yard and 970 buildings in plans; truth from `siteList`, the shore's works and the plans, not the reader under test): for the
kinds that stand in no plan alone, and for every kind, one more than the most outlined tints each tile that holds any and makes
none, each box is looked at twice at most, the same frame again looks at no box and indexes nothing, a pan looks at the new
column's, at the most each is outlined once and those of its tiles alone are made; the sites held stand with their lists let go; the
pointer. 11's grown city counts a yard on each tile it reaches over. 12's sitting has a wheel (-2 notches), a drag of two points in
one frame and one after, and W held (which a window out of focus does not hear: said, and not counted against it), each followed by
a click on a found building; then a wheel more. Every press has its view to the last digit; followed, the five cards open in turn, each
click is in the view it was made in, the sitting ends in its last view and no view on the way is one the sitting did not have; the
same log with no card logged opens the last three buildings by the clicks alone. `ReplayCheck` has `settle()` beside the Smooth tests.

| mutation | what turned red |
|---|---|
| f1: the log's view set once, nothing let go (1285163ba) | 12: "each click is in the view it was made in", "the sitting ends in the view its last gesture left", "no view on the way..." (114 of 118), the building under the click, the clicks with no card |
| f2: the ground held at the marker alone | 12: the cards in turn, the building under the click, the click's view, no view on the way (1 of 13) |
| f3: held, but the wheel and the keys re-enacted on it and nothing let go | 12: the click's view, the last view, no view on the way (119 of 128) |
| f4: a key re-enacted on a held ground | 12: no view on the way (4 of 11) |
| g1: made before they are counted | 11: "not one is made" (360 made) |
| g2: the tiles' counts read again each frame | 11: drawn again (1,022), the pan, the frame again |
| g3: the sites rebuilt each call | 11: drawn again, panned, the lists let go (53 of 53), the pointer |
| g4: a box counted on each of its tiles | 11: at the most outlined each once (0 outlined, the line passed) |
| g5: the pointer reads every box | 11: the pointer's line (402 of 406) |
| g6: sites rebuilt when their lists are let go | 11: "with the sites' lists let go" (53 of 53) |
| g7: a box on its first tile alone | 11: the tiles tinted (58 of 70, 108 of 120) |
| g8: a tile's count reads every box | 11: "each box of the tiles in view looked at, twice at most" (10,813 for 1,465) |

With the wheel's suppression alone removed (the hold and the letting go still there) the check is green: the two cover one another, f3
has neither. Rome (slot 7's copy) read again against 1285163ba: Real Estate at 1.6 px first 0.70 ms, again 0.11 (0.64, 0.10);
Manufacturing 0.44, 0.15 (0.65, 0.28); the pointer's median 3.5 us (3.3): within the run's noise, and Rome has 109 oil works and no
mine, so the mining set is the check's.

Run merged with 0.9.239 (the gate box, the tree uncommitted or at 69306dc81): `MapHooksCheck NeedsBarCheck FrameCheck UiSteadyCheck
ReplayCheck`, exit 3, the one red UiSteadyCheck's government-revenue (main's); before the bench's mend, on the box with
`BuildCardCheck MapCheck ToastCheck AlertsCheck BridgeMapCheck` too, only NeedsBarCheck's three lines that read none (mended). `KeptCheck`
ran whole on the 0.9.238 merge on the laptop: two reds, both known (a policyRow on Policy's Profit page, and "nonrepeating content
blocks", HT1-H). Section 12's own flake, found by running it alone on the laptop and mended in `find()` (a kind the city has): it clicked a Rail Depot the city had let go, found
by the points' order (the line "found on the way").

**Mended in NGR1's bundle (REV-UX5-C's P2).** A Follow joined again mid-month put on the moment's view and card, then caught up from the
month's marker: a click made before that month's first logged view was made in the moment's, and could leave another card open. The card is
put on again after `player.start(moment)` (`ReplayMode.beginFollow()`). `MapHooksCheck` 12: a log with its first card alone, followed until a
click opens another, stopped and joined again, has the first; red without the line. REV-UX5-C's three P3s are in EDL1's row.
