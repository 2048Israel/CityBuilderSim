# PLN2 build notes

The land at scale: buying and owning land costs what the land changed, not what
the city owns. Brief `docs/queue/PLN2.md`; PLN1's study `docs/studies/PLN1.md`.

## Step 0: PLN1's step probe on main (the baseline)

Laptop, JDK 21, `-Xmx6g`, main `ec6a128c6` (0.9.359 plus queue edits), 2026-12-18
22:44-23:20 UTC, about a dozen builders beside it. PLN1's driver (`PLN.java`)
copied to `target/pln2/` (never committed): its line-number agent dropped
(main's `Game` lines moved), so a month is its wall and model-thread CPU only;
JFR sampling kept. Seed 4127 at 49.61 N, 6.13 E, `probeTodayCity` and
`probePlay` to month 125, then nested centred squares, one JVM throughout
(PLN1 restarted the JVM at the country step). Each step has its own 30-minute cap.

| step | owned km2 after | draft s | buy s | the 3 months, ms | heap GB | save s | load s | first map ms | step s |
|---|---:|---:|---:|---|---:|---:|---:|---:|---:|
| city | 0.7776 | - | - | 763 / 582 / 336 | 0.151 | 9.8 | 4.1 | 3.2 | 26.6 |
| x10 | 8.2944 | 0.04 | 0.05 | 283 / 230 / 219 | 0.180 | 11.1 | 3.7 | 2.5 | 19.3 |
| x100 | 74.6496 | 0.06 | 0.03 | 183 / 3,387 / 166 | 0.195 | 10.0 | 3.5 | 2.7 | 20.9 |
| x1e3 | 829.44 | 0.30 | 0.25 | 544 / 156 / 124 | 0.216 | 10.4 | 3.1 | 103 | 19.0 |
| x1e4 | 7,136.87 | 1.4 | 2.0 | 3,566 / 136 / 129 | 0.253 | 11.7 | 3.7 | 251 | 26.6 |
| country | 15,099.49 | 0.5 | 4.5 | 6,215 / 136 / 144 | 0.286 | 10.7 | 4.0 | 365 | 30.3 |
| c1e1 | 159,488.41 | 63.5 | 25.8 | 63,183 / 3,385 / 151 | 0.348 | 10.6 | 18.4 | 1,364 | 190.7 |
| c1e2 (x100 of the country) | 1,509,949 target | 944.7 | capped | - | - | - | - | - | cap at 1,800 s in the buy |

It reproduces PLN1 to within the laptop's noise: the first month after each
purchase grows with the land (3.6 s at 7,137 km2, 6.2 s at 15,099, 63 s at
159,488) against a steady 0.12-0.15 s; the 1.51 million km2 draft took 15.7
minutes and the purchase was still drawing ground (`EarthTerrain.draw` under
the buy) when the cap stopped it. The 3.4 s second months at x100 and c1e1 are
the autosave's close (PLN1 saw the same).

## His answer on a country or continent order (item 4's question)

Asked through the orchestrator as options A (rectangles only), B and C.
Jerus, 2026-12-18 about 22:10: "Steps, first just rectangles then
municipalities then provinces then countries then continents. In the queue
but not urgent, everything else taking priority". So PLN2 stays rectangles
only and builds no order type; the steps are a row of their own at the bottom
of the queue (the orchestrator's, not this batch's) and build on the region
totals, so those are kept by square region of the world's tiles
(`TileGround`, 16 x 16 tiles), which a municipality or province, a region
whose border comes from data, can sum and finish at its border tile by tile.

## Equivalence, before any harness

A driver (`target/pln2/src/Equiv.java`, never committed) bought the same
squares on main's classes and the branch's - x10, x100 and x1000 of the start,
each followed by the lowest-numbered listed offer, two months, x4000, one more
month - in Copenhagen, Charlottetown, Luxembourg and Rotterdam, and printed
every figure the land holds: the owned and dry areas and cash as bits, the
landmass books and rows, the unlinked sums, every listed offer (its bounds,
areas, price and each seller's share as bits) and every district's room. The
two outputs, 1,245 lines each, are byte for byte the same, Copenhagen's and
Charlottetown's off-home islands (and Afro-Eurasia across the Sound) and
their shores included. Rerun on the branch's last classes (items 1 to 12,
2026-12-19 01:17): the same 1,245 lines, no line different.

## What changed, and the calls made (★)

1. **Terrain totals by region (item 1).** ★ `TileGround` keeps each tile's
   exact figures - its plots by class, its dry ground by relief and its
   shallow sea (`CityLand.WIDE`), and its buildable plots inside the edge ring
   (the map's inner) - as shorts, a region of 16 x 16 tiles at a time, drawn
   once a tile on demand; up to 16,384 regions (4.2 million tiles, 3.9
   million km2, about 120 MB) by `EarthMemory`. It replaces `CityLand`'s
   65,536-tile cache, which a purchase past 60,000 km2 cycled, so the draft,
   the buy and the month after drew the same tiles three times. A region of
   data (a municipality, a province) can sum the regions inside it and finish
   its border tile by tile, which is what his later steps need.
2. **The offer's ground counted once (item 1).** `LandMarket.readGround`
   counts the rectangle once and walks its fields once, and hands both to
   `LandSellers.split`, whose one-seller rectangle takes them as its part
   instead of counting them again. The split's tiles that one nation sells
   whole no longer project their corners (`proj.blend`) for nothing.
3. **The fields split in one pass (item 1).** `CityLand.fieldsOn` hands each
   field (or part field's site) to a visitor; `LandSellers.withFields` adds
   each to its seller's sums in one walk, in the order a walk for that seller
   alone would add them, so every sum is the same to the bit. It walked the
   fields once for each seller (16 at PLN1's x100).
4. **The cover drawn once (found on the way).** Every reader that wanted a
   tile's cover and relief called `tileTerrain`, which draws the cover, then
   `tileRelief`, which for a tile not kept draws the same cover again to lay
   the relief on. `World.tileGround` gives both from one drawing, kept as
   `tileRelief` keeps them, byte for byte (EarthTerrainCheck holds it on tiles
   not kept, kept, and off the square); the land's seven paired readers use it.
5. **The landmass recount on the changed tiles (item 2).** ★ The books are
   kept as the sum of each owned tile's share (whole numbers, the same in any
   order); a fill since the last recount reads again only the tiles it
   claimed plots in and the four beside each (a tile's shore reads one plot
   across its edges), found by a quadtree of the fills already counted, never
   a set of tiles. ★ Until the city owns ground off home, no shore is counted
   (as before) and an inland tile of home's keeps nothing; the first ground
   off home joins every owned tile's shore once. A new grid (a redraw) counts
   afresh. No sorted object per tile and no array as long as the city's tiles.
6. **The map's room on demand (item 3).** ★ `CityMap.measureRoom` sets a
   district's room (free and inner plots) from the tiles' kept figures where
   the city owns the tile whole and the island rule masks none of it, and
   plot by plot elsewhere; the tiles' detail (`tileFree` and the sites'
   counts) is left to `tileFree()`, which nothing in the game reads but the
   checks, as after a sidecar is read. `roomAstray()` compares every
   district's room with `measure()`'s count; LandmassCheck asserts it.
7. **Where the ground can reach (item 4).** ★ A city's world is its square,
   22,610 km a side: a rectangle is clipped to it (as before), and the
   planet beyond - 9%, 45.6 million km2 round the antipode - is not this
   city's to buy. ★ The square's corners lie past the antipode's circle, off
   the planet, drawn as sea that is no one's: a rectangle reaching any of it
   is not drafted, quoted or listed (`LandMarket.onThePlanet`,
   `EarthProj.wholeOnPlanet`; LandNationsCheck 15). Nothing a city can afford
   comes near either edge.
8. **Paying foreign sellers (item 4).** The rule stands as WN5 set it, and
   holds at any size: each seller's part is paid in that seller's money, from
   the vault's holding of it first when the toggle says so, the rest
   converted from cash at usd x rate through the treasury's land line; a
   purchase whose parts are all paid in full costs its price exactly, not the
   sum of its parts. LandNationsCheck 8 holds it; 15 holds the parts adding
   up to the price at the square's edge. MoneyAudit and MoneyCheck are
   untouched.
9. **The territorial sea's search by block (found at c1e2).** A foreign
   nation's sea plot asks whether that nation has a land cell within 22.2 km;
   the search read every cell of the window round it (about 15,000 at 52 N),
   and in open sea found none. At c1e2 it was 31% of the draft and 22% of the
   buy. `LandSellers.coastBlocks` files each degree tile's land cells by the
   nation that sells them, a bit for every 16 x 16 block, read once a tile and
   kept (4,096 tiles); the search reads only the blocks that hold the nation's
   land. Its answer is whether one such cell lies in the radius, so the cells
   passed over could not have made it true: the same answer. LandNationsCheck
   5 adds a raster of 21 walks over the Strait (476 sea plots, Spain,
   Gibraltar and Morocco) against the brute force.
10. **The bridge survey seeded from the shore (found at c1e2).** The month
    after c1e2 surveyed Great Britain's crossing from every owned dry plot of
    it, about 110 million seeds: 4.6 GB, still in the survey when the step's
    half hour ran out. A seed no neighbour of which is water, deep water or a
    landing is taken off the heap first (every seed costs 0, nothing else
    does) and touches nothing, so `BridgeSurvey` leaves it off and counts it
    as expanded; it still sets the window. The tiles' codes read to tell are
    kept (8,192) and a cell the search then enters takes them unread.
    BridgeCheck 1 and 3 compare the survey seeded both ways on five grounds,
    the real Rotterdam crossing included: every field the same but the tiles.
11. **A window of cells, its degree tile looked up once (found at c1e1).**
    `EarthTerrain.idsNear` looked up the landmass layer by name for every cell
    of a tile's window, to learn which degree tile the cell is in: half of a
    load's recount at c1e1. It now looks up only where the cells cross into
    another degree tile. The same ids (LandmassCheck 14 compares them).
12. **A region's window read as one (found at c1e2).** ★ The recount, the
    offers' landmass split and the bridge's seeds ask of each tile only
    whether its window holds any landmass but home's. `nearOnlyByRegion`
    reads the union of the windows of a 16 x 16-tile region once (kept,
    65,536 regions); where it holds home's alone, or none, every tile in the
    region is answered without its own window. A superset's answer, so a yes
    is the tile's own; a no says ask the tile. At Rotterdam 7,313 of the
    8,595 tiles whose windows hold home's alone were answered by their
    region (LandmassCheck 14).

## Checks red before, by mutation (one site each, file copied, compiled apart)

| # | the mutation | the check that went red |
|---|---|---|
| M1 | the map's room from the tiles' figures wrong | LandmassCheck (14 FAILs, `roomAstray`) |
| M2 | the recount without the four neighbour tiles | LandmassCheck kept-over-purchases (4) |
| M3 | the recount walking every owned tile | LandmassCheck's tiles-looked count (4) |
| M5 | `tileGround` giving flat relief | EarthTerrainCheck PLN2 (254 of 288 tiles differ) |
| M6 | the draft without the reach rule | LandNationsCheck 15 (the corner drafted) |
| M7 | the coast blocks transposed | LandNationsCheck 5's raster (a seller misread at 19.7 km); the two old walks stayed green, so the raster was added |
| M8 | the bridge seeds blind past their tile | BridgeCheck 1 (the first channel's survey throws: its seeds lie on a tile's edge) |
| M9 | the region's window without its columns' union | LandmassCheck 14 (362 of 18,818 answers unsound) |

## The probe on the branch, before items 9 to 12

Laptop, the same driver and seed as Step 0, branch at `66e9627e7` plus the
cover-drawn-once change not yet in it, 2026-12-19 02:58-03:37 UTC, the
laptop about twice as loaded as for Step 0 (main's own save took 10.6 s at
c1e1, the branch's 21.1 s).

| step | draft s | buy s | first month ms | step s |
|---|---:|---:|---:|---:|
| x1e4 | - | - | 649 (main 3,566) | - |
| country | - | - | 529 (main 6,215) | - |
| c1e1 | 28.6 (main 63.5) | 36.1 (main 25.8) | 2,170 (main 63,183) | - |
| c1e2 | 804.6 (main 944.7) | 713.5 (main capped) | capped after 282 s, 4.6 GB, in the bridge survey | cap |

The c1e2 purchase finished where main's never did; the month after it was
the next break: `Inbox.takeIslands` asked the bridge survey for Great
Britain, seeded from 110 million plots (item 10). The recording of the step
(draft, buy, month): tile drawing about 35%, the territorial sea's search
23% (item 9), the offers' landmass split and its windows 22% (items 11, 12),
the survey the rest.

## For the manual

Not this batch's to write; what a page on land would say, in plain words:

- Buying land no longer slows the months after it. A large purchase, up to a
  region the size of a large country, is drafted, bought and played through at
  about the speed of a small one; the price is the same as before, to the cent.
- A draft whose square would reach past the edge of the world's map, where
  the map's square leaves the planet, is not offered.

## Threading, for the review

The pick asks for a review on threading; what each addition guards:
`TileGround` writes a tile's figures, then sets its bit in an
`AtomicLongArray`, so a reader that sees the bit sees the figures; a region
is made under `KEPT`'s lock, and one let go while a thread fills it costs only
that draw. `LandSellers`' coast blocks are read and kept under the map's own
lock (an access-ordered map changes on a read); two threads may draw the same
tile once each, the same blocks. `EarthTerrain`'s region ids sit in a
`ConcurrentHashMap` cleared at its most, as its tile ids already were.
`BridgeSurvey.everySeedForTest` is a check's switch, set and read on
BridgeCheck's own thread, volatile so no other thread reads it stale; the
game never sets it.

## The probe on the branch's last classes (items 1 to 12): done means

Laptop, the same driver and seed as Step 0, the classes of `6da3e49bb` (the
branch's source since), 2026-12-19 11:02-11:54 UTC, the box back and the
laptop's builders on it (committed 60-71%). Main's column is Step 0's.

| step | owned km2 after | draft s | buy s | the 3 months, ms | heap GB | save s | load s | first map ms | step s | main's step s |
|---|---:|---:|---:|---|---:|---:|---:|---:|---:|---:|
| city | 0.7776 | - | - | 703 / 429 / 319 | 0.150 | 12.7 | 6.2 | 5.3 | 35.5 | 26.6 |
| x10 | 8.2944 | 0.05 | 0.02 | 403 / 464 / 287 | 0.179 | 11.3 | 4.0 | 2.5 | 20.9 | 19.3 |
| x100 | 74.6496 | 0.04 | 0.02 | 211 / 3,138 / 168 | 0.194 | 10.4 | 4.2 | 3.0 | 24.5 | 20.9 |
| x1e3 | 829.44 | 0.40 | 0.36 | 427 / 239 / 243 | 0.216 | 11.5 | 2.6 | 49 | 19.1 | 19.0 |
| x1e4 | 7,136.87 | 1.4 | 1.4 | 371 / 119 / 116 | 0.249 | 7.7 | 3.1 | 219 | 17.0 | 26.6 |
| country | 15,099.49 | 0.3 | 2.9 | 259 / 123 / 129 | 0.278 | 12.2 | 5.1 | 468 | 26.9 | 30.3 |
| c1e1 | 159,488.41 | 10.5 | 12.7 | 1,297 / 2,882 / 116 | 0.321 | 9.2 | 9.2 | 1,583 | 51.2 | 190.7 |
| c1e2 | 1,509,949.44 | 196.1 | 224.7 | 302,801 / 4,113 / 5,612 | 0.895 | 16.7 | 260.7 | 35,660 | **1,052** | cap in the buy |
| continent | 7,308,155 target | 1,687.0 | cap | - | - | - | - | - | cap at 1,800 s in the buy | - |

Heap is after the step's months and a collection; the peak inside c1e2 was
2.30 GB (JFR's heap summaries), against 4.6 GB at the cap before items 9 to 12;
inside the continent's draft 2.41 GB. The c1e2 step finishes in 17.5 minutes
of its 30, purchase, three months, save, load and first map; the first month
after the purchase is 1.3 s at c1e1 (main 63 s), and the later months are
main's, 0.1-0.5 s, to c1e1 and 4-6 s at c1e2 (nearly all a mine's search for a
free site, `ExtractionSector.plan` through `LandManager.freeSites`, each
piece's landmass read from its tile's ground).

**The next first breaks**, by the recordings (`target/pln2/final-*-stats.txt`):

- **The continent's draft, 28 minutes for 7.3 million km2**: two thirds of it
  draws each tile's ground once for its figures (`TileGround.fill`), about 7.9
  million tiles, past `TileGround`'s 4.2 million kept, so the sea test
  (`LandSellers.hasSea`) and the split draw the far half twice; the buy then
  meets the cap. The draw per tile is the floor: a continent drawn once is
  about 16 minutes on this laptop.
- **At c1e2, the load, 261 s**: the city's landmass books are recounted whole
  on a load (`Landmasses.recount` from `LandManager.install`), each owned tile's
  salt edges and relief drawn again, and `HydroSites.recount` beside it; the
  purchase's recount is by changed tiles (item 3), the load's has no earlier
  count to change.
- **At c1e2, the first month after the purchase, 303 s**: 69% the bridge
  survey (`Inbox.takeIslands`, from Great Britain's owned shore), now seeded
  from the shore alone (item 10) but searching the sea within a bridge's reach
  of it; the rest is the map's reconcile. The second and third months are 4-6 s.

None is this batch's to mend: they are the planet-scale study's, when he
asks for it (his word of 12-18).

## Normal play, and the trace

LongPlaytest's own run, default flags, 2,400 months, on main's classes and the
branch's at once on the laptop (the same load on both), 2026-12-19 11:57-12:45
UTC, through a driver (`target/pln2/src/play/.../PlnPlay.java`, never
committed) that sets the harness's `passiveObserver` to time each month's
iteration on the model thread and read `LandManager.getBlocksPurchased()`
before and after it, nothing else.

- **The trace**, `-Dplaytest.trace`: all eight files byte for byte the same
  on both trees (month, house, pop, bank, bonds, build and labour 2,405 lines
  each, borrow 30). The playtest's path does not move; no 80 is owed.
- **Purchases**: 363 over the run on both, 15.1 a hundred months (290 offers
  kept ahead, 196 km2 dry; the city ends with about 3,300 km2 of sea and lake
  beside it, between the probe's x1e3 and x1e4 steps).
- **The month after a purchase against its steady neighbours** (the steady
  months within 12 either side, no purchase near; `target/pln2/play.awk`):

  | the month | months | main | branch |
  |---|---:|---:|---:|
  | after the advisor bought between months | 142 | 1.325x, +337 ms | 1.301x, +324 ms |
  | with a purchase inside it | 32 | 1.166x, +82 ms | 1.167x, +77 ms |
  | after a month with one inside | 27 | 1.006x | 1.005x |

  Steady months 426.5 ms (main) and 425.2 ms (branch) of CPU, the harness's
  audit included. At the playtest's size a purchase was already cheap on main
  (PLN1's x1e3 step, a first month of 0.5 s), and the 1.3x follows the advisor's
  whole look (its builds as well as its land) and is the same on both trees; the
  branch's gain is at the larger steps, where main's first month grew with the
  land owned. The worst month, 1799 (40 s), is the harness's money-reform
  twin, on both.
- **The month's cost on the laptop** (SSP1's line, months 2000-2400): branch
  498.9 ms, 23.43 yardsticks; main 500.1 ms, 24.48 yardsticks. The gate box's
  dry run records the measured pair (below).

## The checks at mends

- `./batch-check.sh --fast` on the merged tree (main at `382f13793`, WRD1-C):
  compile OK, maps regenerated (the three indexes main's merge changed,
  committed; the rest date lines only, restored), Stale 0 firm, tree clean.
- `./batch-check.sh --pick` on the gate box, the pick ALL (330 harnesses, a
  simulation diff) with the nightly tier's nine the diff reads (BridgeMapCheck,
  CopperRefiningCheck, GatewayCheck, GlobeCheck, IslandLinkCheck, KeptCheck,
  LandmassCheck, MainLineCheck, TruckRouteCheck): exit 3, known red only, nine
  harnesses, all main's (PowerPlanCheck, HousingDoorCheck, OrderDoorCheck,
  RoadCheck, DenominationCheck, KeptCheck, SectorStatementCheck,
  Village1900Check, GroundSkipCheck); 6 timing assertions soft (SaveSlotCheck 1,
  MapCheck 5), 3 path assertions observed (AutoBuildCheck 1, PriceLevelCheck 2).
- `sh tools/known-reds.sh PLN2 docs/queue/PLN2-ship.md`: exit 0.
