# UX5 - the map's hooks: notes

Batch UX5, built by a headless Opus session from the orchestrator's brief (`docs/queue/UX5.md`), on
`batch/UX5`, cut from main at 0.9.229 (UX2) and merged with it through 0.9.236 (ASH4-A). Every call this batch took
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
| `MapBuildings` (new, 214) | the pure model the screens draw: whose, the card, the lit sets |
| `CityMap` (+111), `LandMap` (+8), `BuildCard` (+7) | read-only: what stands where, the building of a painted plot, one that stands' figure |
| `ui/MapCards` (new, 515), `ui/MapLit` (new, 240) | the card, the legend, the lit set |
| `ui/MapView` (+142), `ui/Frame` (+26) | the hooks: a click reported, a set lit, what follows a frame drawn, Esc |
| `GamePrefs` (-6) | the key's saved fold |
| `MapHooksCheck` (new, 725), `ui/MapBench` (new, 437), `UiSteadyCheck`, `ui/SteadyBench`, `ui/PagePictures` | the checks and the pictures |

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
   nothing is lit. A click reads a building at the two nearest scales, where the map draws them one by one; further
   out it opens nothing. A quay is its terminal's and is not clicked.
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

- **MapHooksCheck** (new, 10 sections, about 60 s): all OK. 174 kinds' owners (the city's, the sectors', the bank's);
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
  count of each kind, "Click one for its card", the link back.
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
