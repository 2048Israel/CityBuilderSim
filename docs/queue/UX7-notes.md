# UX7 - the build screen: notes

Built 2026-12-01 on `batch/UX7`, cut at 0.9.244 (UX15). The brief is `docs/queue/UX7.md`; the look is UX1's P4 A, mockups 9 and 10
(`docs/studies/ux1/`), the icons UX6's, the lit set and the map's hooks UX5's. No month moves: `BuildCard` gained read-only figures and
nothing that a month runs reads them, so no ensemble is owed (section 5).

## 1. What was found (the brief against main's source, at 0.9.244)

Measured on main's classes, on copies of the saves in scratch: the young town (month 114) and the big city (months 605 and 2,405).

- **The page.** Industry on the big city: 76 cards open at once, 13,162 nodes, 13,507 px tall (fourteen screens). Homes 2,328 nodes and
  1,975 px, Utilities 463 and 984.
- **"Adds the most per $" on a loser.** Young town: 91 market cards, 29 wear the chip, 11 of those would lose. Month 605: 103 cards, 29
  chips, 9 lose. Month 2,405: 119 cards, 30 chips, **25 would lose** - the Bakery $15.2M a month, the Rail Terminal (the worst) about
  $1.2B. The chip was the least of the group's first bar, whoever would lose.
- **"You have N": the cause is not the brief's.** It is not that a count of the city's and a count of the market's are added up. The model
  keeps **no owner per building**: a kind has one owner (`MapBuildings.ownerOf()`, as UX5 found), and what the city orders of a market
  kind is its sector's once it stands. Only **what is on site** has a payer, on its contracts. So there is nothing to tell apart among
  what stands of one kind, and the page is built to that: what stands is drawn in its owner's colour, and what is on site is split by
  who pays (`BuildCard.onSite()`).
- **No plot either.** The model gives a building no place; the map gives it one when it opens (`CityMap`). So a click on the map can order
  one but cannot choose its plot. The ghost says so, and a row is left pending (section 4).
- **F3** (the scroller hold) was mended by UX2, as the brief says; the page is drawn through `keepMenu` as before.

## 2. What changed

- **`BuildCard`** (read only): `cityGroups()` and `ringless()` (a city category's groups at once), `supply()`/`supplyOf()` (what the city
  used and what is made here, the group's note's own two figures, a mine's by the same two getters), `needed()`, `staffed()`, `loses()`
  (the LOSS gate's own test), `bestThatPays()` (★ among those that pay), `onSite()` (a site by its contracts' payer).
- **`ui/BuildTiles`** (new, no toolkit): a category's page before it is drawn - families (`BuildingLook.Family`, never a second list), groups, a tile a kind, the
  filters and the sorts. Each kind is figured once and weighed once a draw, as the old cards were.
- **`ui/BuildPanel`** (new): the page in the panel. Two labelled sets of category buttons, each with its dot (UX4's reading, the Overview's
  own `worst`); the families as folds that keep their counts; each group's supply line and bar; a tile a building; the filters, the toggle,
  the sort and a search; and the one card at the foot.
- **`ui/BuildCatalogue`** (new): the page opened wide, one sortable table by family and group with the same tiles as rows, the same card at its foot.
- **`ui/PlaceGhost`** (new): the kind being placed. Its footprint follows the pointer, its tag says "fits" or why not, every one of its kind is lit, a
  click where it fits orders one through `placeRun()`, Esc stops it.
- **`ui/BuildScreen`**: the category page is these four; its old cards, the stepper, the constraints bar's cells and the page's strip of chips are cut (about
  900 lines). The Overview stays, in the panel as a compact form of itself and wide as it was. Construction is reached from the head's "n on site" chip.
  The refusal and funding pages stay wide, and are the same.
- **The harnesses** say the same things of the new page: `KeptCheck` (36 to 39, 45 to 47, 97), `KeptTimingCheck`, `StepsCheck`, `NewUnitCheck`, with
  `KeptBench`'s handles for tiles, the foot's count, filters, sorts and folds; `BuildCardCheck` 16 and `MapHooksCheck` 14 are new (section 5).

## 3. For the batches that follow

- **UX14, the console's place tool:** `ui.buildScreen.placing.start(template)` from anywhere on the ground. It needs no page: it brings the map
  closer, lights the kind and takes the clicks; Esc stops it (`MapCards.escape()`), and `placing.on()`/`kind()` say what is being placed.
  `BuildScreen.openCategory(name)` opens a category beside the map, `openOnBuilding(category, kind)` one with the kind's card at its foot.
- **UX16, buying on credit:** one verdict and one button. `BuildScreen.orderPress(verdict, n, template)` says what a press does
  (`BuildCard.VerdictKind.BILL` is the credit case, its look CREDIT), and the foot's Build button, the order bar's and the ghost's click
  (`PlaceGhost.fit()`, "fits, on credit") all read it and all go through `BuildScreen.placeRun()`. A change there reaches every way in.
- **UX14, the funds and the land beside the order:** the foot's idle lines are `BuildScreen`'s limits; nothing of them is kept.
- **Shared pieces added beside what is there:** `MapView.Ghost`/`ghost()`/`ghosting()`/`standsUnder()`; `UserInterface.narrowNow()` and `benchNarrow`,
  `ToastRoom.beside()`/`moved()`, `FrameBench.opensAs()` and `NeedsBarCheck`'s line are **UX9's and UX10's text, taken as it stands**, so whichever
  ships second merges clean (`Frame.NARROW` is a set: the union). `KeptBench.narrow()` is UX10's shape.
- **The borrow ticket** (UX15) is untouched: its place is judged on the ground's box, and the panel is the frame's own 560 px.

## 4. The calls taken (★ a design choice, Jerus may overturn it)

- ★ **Two counts by the kind's owner.** On a tile: what stands in Building pink (the city's) or Business violet (the market's); "+n" in its payer's colour
  for what is on site; a family's head sums both. "The city's own" shows the city's kinds and every kind it has an order on.
- ★ **The map picks the plot.** The ghost says "fits" where the map shows the city's bare, dry ground, and why not elsewhere; a kind the map places by a rule
  of its own (a mine on its field, a road, a port, a work at sea) says "the map picks where it stands". One click, one order, and it goes on.
- ★ **The best plot** is the card's second button, "Build n · $X / on the best plot"; where the order is held, "Place on the map" goes away and the button says
  why, with the Land office's best offer beside it when land is what is short.
- ★ **No stepper.** One field for how many (empty is one; "2k", "1.5m" and commas are read; Up and Down step it by its leading digit). Enter still builds
  everything typed and Backspace clears it; the order bar shows in the foot while anything is.
- ★ **Nothing is picked until the player picks it.** A category opens on its tiles with a line of hint and the land and cash limits at its foot; another category
  puts the pick away. The picked kind is lit on the map (`MapCards.pageSet()`).
- ★ **Families keep their order** under every sort (the groups move inside them, the tiles inside the groups), open at first, with the filter on All; all of it
  is put back by another city. A fold's closing is the player's and is kept in the sitting.
- ★ **The Overview** keeps its wide page as it was and has a compact form in the panel. Its city dots are the Building pink now, as everywhere on Build (they
  were the money's blue).
- ★ **A bar is empty where nothing is made or used** (it was full: the share of nothing). Its words: "none made, none used", "X made, none used", "X made of Y used" when short,
  "X made, Y used" when not.
- **Cut, and said elsewhere:** who builds this (the market set's label's tip), the constraints bar (the foot's limits), the page's key line (the wide Overview keeps it).
- **The checks' `MapHooksCheck` 14** is the ghost's: a harness of its own would have made the pick ALL for one registry line. DM5 holds the map harnesses; the section is
  one method and one call.

## 5. The checks

- **New:** `BuildCardCheck` 16 (the tiles: every kind once, in its family and group; the counts by owner; ★ never on a loser; the filters, the toggle, the
  sorts, the fold's counts; 167 kinds in 53 groups, Industry's 18 in five families; 77 kinds would lose, 7 groups whose cheapest loses, 30 stars).
  `MapHooksCheck` 14 (the ghost: the button starts it; "fits" on bare dry ground of the city's; why not over a building, by its name, over water and
  off the city's land; a click that fits orders one through the order's own road, and one that does not orders none; the card of a building does not
  open under the click; Esc, another category and another city stop it, another tile's goes on with that kind). `KeptCheck` 107 (the pages wide, every filter,
  sort and fold), last of its pages: a choice there is a month of the played city, and section 44's covered-funding fixture went red when the new choices stood in 38.
- **Mutations** (the mechanism reverted, the section rerun): `BuildCardCheck` 16: 13 of 13 red - a group dropped 1, a site's owner 3, a star that ignores the loss 2,
  a loser past a thousand months 3, the city's-own toggle 1, the shortfall's order reversed 1, the groups unordered 1, the supply's two figures swapped 1,
  every count the city's 3, needed whatever the ring 1, staffed with fewer posts 1, the fold's count 4, the dearest first 1.
  `MapHooksCheck` 14: 13 of 13 red (the thirteenth, "the click opens the card too", stayed green until its assertion clicked a building's own point).
- **The draw** (`ui.redraw()` with its layout, big city, month 2,405, before on main's classes, after on the branch's, a loaded machine): Industry 784.69 ms
  (median; p90 1,664.76; 13,162 nodes, 13,507 px) to 125.50 (p90 161.54; 1,363 nodes, 984 px; 42.33 in a quieter run); Homes 189.31 (2,328 nodes) to 67.43 (361
  nodes; 23.23 quieter); Utilities 503.46 (463 nodes; noisy) to 31.43 (360 nodes; 13.79 quieter). The Overview after is 23.69 (396 nodes). Nothing is weighed a month:
  the page's figures are asked when it draws, once a kind, as the old cards were.
- **No ensemble, and no trace:** no model file a month runs is in the batch. `BuildCard` is the one model class changed, and it gained readers only; what calls them is
  the screen and the harnesses. `LongPlaytest` runs in the pick (below).
- **The pick** (`tools/pick.sh origin/main HEAD`): 60 of 288 harnesses; "read by no harness": Frame, MapCards, MapView. The 60 ran on the gate box
  at the merge of 0.9.245: two harnesses red, both mended and green since, `KeptCheck` (46: a category page had no door, a group's "why" was a plain label and is `Pieces.door` again;
  97: the NEW card's mark is the tile's, so its bench draws the panel) and `FrameCheck` (12: the page that opens wide over the map is Build, its narrow form taken away for
  the line, as UX9 and UX10 do for theirs). `UiSteadyCheck`'s one red is main's known government-revenue line. Rerun on the laptop: `FrameCheck`, `BuildMenuCheck`,
  `UiSteadyCheck` green, and `KeptCheck` with one red, section 87's "the read of the saved cities landed" - its worker, at priority 1, had 0.0 s of CPU in 618 s under a
  dozen builders (KS1-Saved prints it; the saved city reads in 14.9 s); on the box at the merge it was green.

## 6. The pictures

`docs/studies/ux7/README.md`: six pairs (the Overview, Homes and Industry; the young town at month 114 and the big city at month 2,405; main f8cbfa658 against
the branch) and six states (the card, the folds, a filter, the ghost, the wide tables).

## 7. For the manual

Not this batch's. What its chapter on building should say next time:

- Build opens beside the map. The two labelled sets are the categories: the city's job, each with a dot for its need, and the market's, which you may add to. The path's "Build" is the
  Overview. Wide opens a category as one table.
- A building is a tile: its icon, its name, how many stand (pink the city's, violet the market's) and how many are on site (+n, in the payer's colour). ▲ its
  owner would lose at today's prices; ★ the most per money of those that pay; dashed, none standing. A family folds and keeps its counts.
- Filters: Needed now, Can staff, All; the city's own. Sort: the game's order, the price in months, the shortfall, how many stand.
- Pick a tile for the card at the foot: what it makes, what it costs all in, its price in months, its staff, and what its owner would make. "Place on the map" hands you the ghost: a click
  where it fits orders one; the map chooses the plot when it opens. "Build n" orders n on the best plot. Esc stops placing.
- Construction (Sites, Timeline, Demolish) is the "n sites" chip.
