# DistrictPlan.java - 8,017 lines · 295 methods · 109 constants · model

`ham/citybuildersim/DistrictPlan.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> One district's street plan: from its ground, the buildings and road plots the city map gives it and the city's highway and railway plots through it, the cells it opens and the layout of each, every street with its kind and width, and a box for every building - the same plan from the same inputs on any machine.
> 
> WHY THIS EXISTS (0.7.87, batch RD1; the project's spec-roads-and-ports.md
> 2.3 to 2.6 and 2.9, a port of its prototype roads-prototype/proto2.py).
> Jerus's screenshot of his city at 0.7.86 showed a tile of buildings with no
> road beside a tile that was a maze of road with a shop in each hole, walls
> of buildings along every tile edge and a highway crossing itself. The map
> dealt a district's road plots onto a few road tiles and drew them one for
> one as lanes and a fill, and no street grid that reaches every building
> fits in a paved city's 12% of road at 30 m plots (spec 1). The spec's fix is
> streets by need, road by surface: the plan lays the streets the buildings
> need - one network, + junctions on a grid, every building within reach -
> and draws the model's road plots exactly, as what those streets are made of.
> Nothing in the model reads it (CityMap's banner); the painter draws
> from it since 0.7.88 (batch RD2).
> 
> THE FRAME. A district is 256 x 256 plots and 8 x 8 cells; a CELL is a tile,
> its west column and north row its ARTERIALS, its interior 31 x 31. The plan
> works on 257 x 257 plots: the district and the first column and row of its
> east and south neighbours, where its own edge cells' east and south
> arterials run (the prototype's district held both its edge lines too).
> 
> THE PLAN, in the prototype's order:
>   ORDER   the cells with room (CELL_ROOM_LEAST) ranked outward from the hub,
>           its cell nearest the founding site: each next the nearest that
>           touches one taken, with a hashed nudge (NUDGE), so the open cells
>           are one piece - and, since ET2, a cell's foothill share of its room
>           ranks it further out (FOOTHILL_RANK), flat before foothill;
>   BANDS   the buildings in three bands - what follows people, industry, the
>           outer kinds - each largest first, the first band's types dealt
>           round its cells in turn from a hashed start a type (MIXED_SLOT);
>           each building at the first spot it fits in its band's open cells,
>           touching a street first, then within REACH; a cell opened when none
>           holds it: a HOMES cell (long blocks, streets every 8 plots across
>           them and 16 along) for the first band, an ESTATE cell (one spine)
>           for the others; in a homes cell two or four blocks MERGED for a
>           building wider than a block;
>   LAYOUT  (batch CL2) a homes cell's streets are one of three layouts, by
>           a hash of the world's seed and the cell's place: the comb (a
>           squared cell: the whole square) as before, DROPPED crossings, or
>           BRICK (see a homes cell's layout, in the builder); a cell a
>           highway, railway, yard or reserve crosses keeps the comb; a merge
>           in one of the last two takes up the dead ends it leaves, or is
>           undone; (batch CL4) far from the founding site (CRESCENT_FROM) a
>           long-block cell of one of those layouts may be a CRESCENT, its
>           cross street a quarter arc between its rings (see CURVES);
>   JOIN    the street pieces joined to the largest along the lattice, and
>           (0.7.88, ACROSS DISTRICTS) to the streets of the districts
>           before it in the map's order where they meet its frame's edge;
>           (FW11) a piece only buildings wall in is joined by the way over
>           the fewest of them, kept clear when the plan is made again;
>   SURFACE the model's gravel and paved (and any highway plots given:
>           none from the map since 0.7.89) as the streets' surface: every
>           street half width, arterials first, then by its cell's rank,
>           then full width; a street the surface does not reach is a TRACK;
>   LADDER  a road-rich district (surface left over) squares its homes cells
>           nearest the hub (SQUARE_PLOTS a cell) and then makes boulevards of
>           the arterials nearest the hub (BOULEVARD_PLOTS a cell), a step not
>           taken that would leave a building out.
> The spec's rules the prototype did not draw are added where its sections
> ... (232 more lines in the source)

**Uses:** [TilePainter](TilePainter.md) (38), [World](World.md) (36), [BuildingVisual](BuildingVisual.md) (36), [CityRuns](CityRuns.md) (9), [StreetCurves](StreetCurves.md) (6), [CityMap](CityMap.md) (2), [BuildingType](BuildingType.md) (1)

**Used by (23):** [BridgeMapCheck](BridgeMapCheck.md), [BuildingVisual](BuildingVisual.md), [CityMap](CityMap.md), [CityRuns](CityRuns.md), [CrossingCheck](CrossingCheck.md), [DistrictPicture](DistrictPicture.md), [EarthTerrainCheck](EarthTerrainCheck.md), [JunctionCheck](JunctionCheck.md), [LandmassCheck](LandmassCheck.md), [LongPlaytest](LongPlaytest.md), [MainLineCheck](MainLineCheck.md), [MapCheck](MapCheck.md), [MapLenses](MapLenses.md), [MapSiteHistory](MapSiteHistory.md), [PlanCheck](PlanCheck.md), [RailDrawCheck](RailDrawCheck.md), [RunWorksCheck](RunWorksCheck.md), [SaveFileCheck](SaveFileCheck.md), [SlopeCheck](SlopeCheck.md), [TilePainter](TilePainter.md), [TileRaster](TileRaster.md), [TruckRouteCheck](TruckRouteCheck.md), [TruckSchedule](TruckSchedule.md)

## Sections

| line | section |
|---:|---|
| 303 | THE GEOMETRY |
| 340 | · a homes cell's layout (CL2) |
| 464 | · the inputs' codes |
| 494 | · a street plot's code |
| 562 | · the avenues (CL4) |
| 576 | THE INPUTS |
| 824 | THE PLAN |
| 1296 | · THE GROUND KEPT: its switches (batch UP5; Builder.groundNear()) |
| 1322 | THE BUILDER: ONE PLAN AT A LADDER'S STEP |
| 1566 | · THE GROUND KEPT (batch UP5, FX7's star 3) |
| 1856 | · the order of arrival (batch CL3) |
| 2533 | · the ground bought (batch FX6) |
| 3048 | · the runs dated (batch FX7) |
| 3149 | · buildings move off a run (batch MF1) |
| 3269 | · the growth order (spec 2.4) |
| 3324 | · the bands (spec 2.4, R5, R6) |
| 3446 | · one build |
| 4006 | · opening a cell (spec 2.3) |
| 4146 | · the avenues (CL4) |
| 4917 | · the curves (CL4, slice C) |
| 5080 | · a homes cell's layout (CL2, 2026-10-20) |
| 5323 | · an estate cell's streets (0.7.90, ESTATE LINES) |
| 5822 | · a cell's room and reach, in bit rows |
| 6703 | · the join: one network |
| 6738 | · ramp joins (RR1, 2026-11-22) |
| 6803 | · access roads (batch FR7, slice 4; spec-freight 4.5, D17) |
| 6973 | · sidings (batch FR7, slice 5; spec-freight 4.3, D14) |
| 7596 | · THE WALL WAYS DATED (DM2) |
| 7875 | · the surface (spec 2.5) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 308 | `DistrictPlan.SIDE` | `CityMap.DISTRICT` | Plots on a district's side: CityMap.DISTRICT, 256. |
| 311 | `DistrictPlan.FRAME` | `SIDE + 1` | Plots on the plan's side: the district and the first column (row) of its east (south) neighbour, where its edge cells' last arterial runs - 257. |
| 314 | `DistrictPlan.AREA` | `FRAME * FRAME` | Plots in the frame. |
| 317 | `DistrictPlan.CELL` | `World.TILE` | A cell's side, arterial to arterial: a tile, World.TILE, 32 plots (960 m) - its west column and north row its arterials (spec 2.3). |
| 320 | `DistrictPlan.INTERIOR` | `CELL - 1` | A cell's interior: 31 plots a side, between its arterials. |
| 323 | `DistrictPlan.CELLS_A_SIDE` | `SIDE / CELL` | Cells on a district's side: 8. |
| 326 | `DistrictPlan.CELLS` | `CELLS_A_SIDE * CELLS_A_SIDE` | Cells in a district: 64. |
| 329 | `DistrictPlan.LATTICE` | `TilePainter.JUNCTION_APART` | The street lattice: lines every TilePainter.JUNCTION_APART (8) plots, the + junction floor - a cell's west arterial on one, so the lattice runs on from cell to cell. |
| 332 | `DistrictPlan.REACH` | `TilePainter.REACH` | A building is within reach of a street when one lies within this many plots of it, across corners: TilePainter.REACH, 4. |
| 335 | `DistrictPlan.STREETS_AT` | `{ LATTICE - 1, 2 * LATTICE - 1, 3 * LATTICE - 1 }` | Where a cell's streets run, in plots into its interior: 7, 15 and 23 - the lattice's lines inside it (spec 2.3's long blocks of 15 x 7, square blocks of 7 x 7). |
| 338 | `DistrictPlan.MIDDLE` | `2 * LATTICE - 1` | ...and a homes cell's cross street and an estate cell's spine: the middle line, 15 - long blocks 15 plots long either side of it. |
| 343 | `DistrictPlan.LAYOUT_TODAY` | `0, LAYOUT_DROPPED = 1, LAYOUT_BRICK = 2, LAYOUT_CRESCENT = 3` | A homes cell's street layout, chosen by layoutOf(): TODAY the comb (a squared cell: the whole square) as ever, DROPPED some of its crossings left out, BRICK its cross street's pieces at alternating lines (a squared ce... |
| 346 | `DistrictPlan.TODAY_SHARE` | `1.0 / 3` | The share of homes cells, long-block and squared alike, that keep today's layout: a third (Jerus, 2026-10-20: "A third stays"). |
| 349 | `DistrictPlan.DROPPED_SHARE` | `1.0 / 3` | ...and the share that drop crossings (the rest are brick), likewise: a third. |
| 352 | `DistrictPlan.CRESCENT_FROM` | `16` | How far from the founding site a long-block homes cell's middle must lie, in cells (Euclidean, CELL plots a cell), to be laid as a crescent (CL4, crescentOf()): 16 - two districts, 15 km, past where the city's own gro... |
| 355 | `DistrictPlan.CRESCENT_SHARE` | `0.5` | The share of the long-block homes cells beyond CRESCENT_FROM, whose layout is not the comb, that are crescents: a half - so beyond it a third of the cells keep the comb (Jerus's "a third stays"), a third are crescents... |
| 358 | `DistrictPlan.CRESCENT_SALT` | `120` | The salt of the crescent's hash in layoutHash(): 120, beyond the layouts' own (0, 11 to 16, 21, 22, 31, 40 to 111); the bulge's is the next, CRESCENT_SALT + 1. |
| 361 | `DistrictPlan.ARC_SHIFT` | `3` | How far the crescent's arc stands from the cell's cross line (the line u = MIDDLE) at its ends, in plots: 3 - its ends stand at MIDDLE - bulge x 3 and it bulges toward the other side, so the arc stands in the cell's m... |
| 364 | `DistrictPlan.ARC_RADIUS` | `(INTERIOR + 1) / Math.sqrt(2)` | The crescent's arc radius, in plots: (INTERIOR + 1) / sqrt 2 - a quarter of a circle whose chord runs from the ring at v = -1 to the ring at v = INTERIOR, so it turns 90 degrees and meets each ring at 45. |
| 367 | `DistrictPlan.HALF_DROP` | `0.25` | The chance a dropped long-block cell also loses half of a long street (its block beside it 15 deep): 0.25. |
| 370 | `DistrictPlan.HOLE_MOST` | `49` | The most plots of a long-block cell a lost half of a long street may leave beyond REACH of every street (a green hole in the block): 49, one 7 x 7. |
| 373 | `DistrictPlan.PIECE_DROP` | `0.22` | The chance a dropped squared cell loses each of its 24 street pieces: 0.22. |
| 376 | `DistrictPlan.BRICK_LINES` | `{ { 11, 19 }, { 9, 21 }, { 7, 23 }, { 7, 19 }, { 11, 23 } }` | The lines a brick long-block cell's cross street may alternate between, in plots into the interior: a pair for the cell's hash to pick from, 8 or more apart so no two junctions on a long street are nearer than the + f... |
| 379 | `DistrictPlan.BRICK_BAND_LINES` | `{ 11, 19 }` | ...and the two lines a brick squared cell's cross streets take in the bands between those at 7, 15 and 23: 11 and 19. |
| 382 | `DistrictPlan.DROPPED_TRIES` | `2` | The draws a dropped long-block cell makes to keep its holes within HOLE_MOST: 2, the second without the half of a long street. |
| 385 | `DistrictPlan.PIECES_TRIES` | `3` | ...and a dropped squared cell makes to leave nothing beyond REACH: 3, then the whole square. |
| 388 | `DistrictPlan.SEG_FROM` | `{ 0, 8, 16, 24 }, SEG_TO = { 6, 14, 22, 30 }` | The ends of a line's four pieces between its crossings (the ring, the lines at 7, 15, 23, the ring), in plots into the interior: from 0, 8, 16, 24 to 6, 14, 22, 30. |
| 391 | `DistrictPlan.LINE_FIRST` | `LATTICE - 1` | An estate cell's streets lie on interior lines from this one (0.7.90, ESTATE LINES): 7, LATTICE - 1 - so where one meets a neighbour's street across an arterial, the + it makes is LATTICE or more from the ring's corne... |
| 394 | `DistrictPlan.LINE_LAST` | `INTERIOR - LATTICE` | ...to this one: 23, INTERIOR - LATTICE, the same from the far corner. |
| 397 | `DistrictPlan.STRIP_LEAST` | `LINE_FIRST` | A strip's least depth between an estate cell's streets: 7, LINE_FIRST - so its streets are LATTICE or more apart, and so are the + junctions two of them could make on one arterial. |
| 400 | `DistrictPlan.STREET_BRIDGE` | `TilePainter.STREET_BRIDGE` | A street's longest crossing of bridgeable water (fresh, and since ET6 the shallow sea): TilePainter.STREET_BRIDGE, 6 plots (spec 2.4, today's street bridge). |
| 408 | `DistrictPlan.ARTERIAL_BRIDGE` | `14` | An arterial's: 14 plots (420 m; spec 2.4), its own since ET6 (spec-earth2-terrain 6.2, D12): it was a highway's, TilePainter.MAX_BRIDGE[HIGHWAY], until the highway's and the railway's widened to 34 plots, and only the... |
| 411 | `DistrictPlan.CELL_ROOM_LEAST` | `120` | A cell is opened only with at least this many plots of dry owned ground off the highways in its interior: 120 of 961, the prototype's. |
| 414 | `DistrictPlan.NUDGE` | `0.6` | The hashed nudge on a cell's distance from the hub, in cells: up to 0.6, the prototype's - the open cells' edge ragged, not a disc. |
| 423 | `DistrictPlan.FOOTHILL_RANK` | `1.0` | How much further from the hub, in cells, a cell wholly on foothill ranks than a cell wholly flat (ET2, spec-earth2-terrain 4.2, flat first): a cell's distance gains this times its foothill share of its room, so the or... |
| 426 | `DistrictPlan.MIXED_SLOT` | `640` | The first band's buildings are dealt round one slot for every this many plots of their footprints: 640, the prototype's - about a homes cell's room after its streets, so the slots are about its cells and a cell holds ... |
| 429 | `DistrictPlan.LONG_BLOCK_STREETS` | `121` | A long-block cell's street plots inside its ring: 121 - a square cell's 177 (3 rows and 3 columns) less SQUARE_PLOTS. |
| 432 | `DistrictPlan.SQUARE_PLOTS` | `56` | The surface the ladder's square blocks take a homes cell: 56 plots, the prototype's - a square cell's streets (3 rows and 3 columns, 177 plots) less a long-block cell's (121, LONG_BLOCK_STREETS). |
| 435 | `DistrictPlan.BOULEVARD_PLOTS` | `100` | ...and a boulevard a cell: 100 plots, the prototype's - its arterials' second row, less what neighbouring boulevards share. |
| 438 | `DistrictPlan.MERGE_GROUPS` | `{ { 15, 15 }, { 15, 23 }, { 15, 31 }, { 31, 15 }, { 31, 31 } }` | The groups of long blocks a homes cell merges for a building wider than a block, {across the blocks, along them} in plots: two blocks, three, four, two across, the whole cell (the prototype's; spec 2.3: 15 x 15, 15 x ... |
| 441 | `DistrictPlan.MERGE_DRY` | `0.95` | A group of blocks is merged only when more than this share of it is dry ground or street: 0.95, the prototype's. |
| 444 | `DistrictPlan.BLOCK_DEPTH` | `LATTICE - 1` | A building wider than this, in a homes cell, may merge blocks: 7, a block's depth. |
| 447 | `DistrictPlan.JOIN_ROUNDS` | `40` | The most pieces the join joins, one at a time: 40, the prototype's. |
| 450 | `DistrictPlan.JOIN_DX` | `{ 0, 0, 1, - 1 }, JOIN_DY = { 1, - 1, 0, 0 }` | The join's steps in the prototype's order: south, north, east, west - so of two ways as short it takes the prototype's. |
| 453 | `DistrictPlan.WALL_MOST` | `2 * LATTICE` | The most plots of buildings the way to a street piece they wall in may cross, to be kept clear of them (FW11): 16, two lattice blocks' depth; a piece that needs more is left apart, as it was before. |
| 456 | `DistrictPlan.WALL_TRIES` | `3` | The most times a plan is made again with the ways to the pieces its buildings wall in kept clear (FW11): 3; a piece still walled in then is left apart, as before. |
| 459 | `DistrictPlan.HALF` | `0.5` | A street's least surface, in plots of its right of way: a half, 15 m (spec 2.5). |
| 462 | `DistrictPlan.FULL` | `1.0` | ...and its full width, a whole plot, 30 m. |
| 467 | `DistrictPlan.FIXED_HIGHWAY` | `BuildingVisual.HIGHWAY` | A fixed plot: an Elevated Highway's (BuildingVisual.HIGHWAY). |
| 470 | `DistrictPlan.FIXED_RAIL` | `TilePainter.RAIL` | ...a railway's track (TilePainter.RAIL). |
| 473 | `DistrictPlan.FIXED_YARD` | `CityRuns.F_YARD` | ...a railway yard's ground, a Rail Terminal the city's runs drew on its track (0.7.89, CityRuns.F_YARD): no street crosses it, no building stands on it. |
| 476 | `DistrictPlan.FIXED_RESERVE` | `CityRuns.F_RESERVE` | ...an interchange's reserve (batch FR7, D19, CityRuns.F_RESERVE): a cloverleaf's 19 x 19 plots or a trumpet's 11 x 11, street ground - no lot, no building, no street across it but the highways and their slips, which t... |
| 482 | `DistrictPlan.SITE_FIELD` | `1` | A site with nothing on it: a field, built on last. |
| 485 | `DistrictPlan.SITE_MINED` | `2` | A site a mine or well stands on: its own. |
| 488 | `DistrictPlan.CLOSED` | `0` | A cell's layout: not opened. |
| 490 | `DistrictPlan.HOMES` | `1` | ...homes: long blocks (or square, the ladder's), for what follows people. |
| 492 | `DistrictPlan.ESTATE` | `2` | ...an estate: one spine, two strips, for industry and the outer kinds. |
| 497 | `DistrictPlan.NONE` | `0` | A plot's street, its low three bits: none. |
| 499 | `DistrictPlan.TRACK` | `1` | ...a track: a street the city has bought no road for (spec 2.5, R4). |
| 501 | `DistrictPlan.GRAVEL` | `2` | ...gravel. |
| 503 | `DistrictPlan.PAVED` | `3` | ...paved. |
| 505 | `DistrictPlan.HIGHWAY` | `4` | ...an Elevated Highway's plots given to the plan as a street's surface (Input.highway: CityMap's deal did so from 0.7.72, its plans to 0.7.88; since 0.7.89 the runs lay every one and the map gives none). |
| 507 | `DistrictPlan.SEAM` | `5` | ...a seam: a street on the district's edge whose surface is the neighbour's (SEAMS). |
| 509 | `DistrictPlan.UNDER` | `6` | ...a street passing beneath a highway (spec 2.7: elevated). |
| 511 | `DistrictPlan.KIND_MASK` | `7` | The kind's bits. |
| 513 | `DistrictPlan.WIDTH_SHIFT` | `3` | Its width, bits 3 and 4: 1 half, 2 full; 0 for none (a track, a seam, beneath a highway). |
| 515 | `DistrictPlan.ROLE_SHIFT` | `5` | Its role, bits 5 to 7. |
| 517 | `DistrictPlan.ROLE_STREET` | `1` | ...a cell's street. |
| 519 | `DistrictPlan.ROLE_ARTERIAL` | `2` | ...an arterial: a cell's ring. |
| 521 | `DistrictPlan.ROLE_BOULEVARD` | `3` | ...an arterial of a boulevard cell, either row (spec 2.5). |
| 523 | `DistrictPlan.ROLE_SHORE` | `4` | ...a street along a cut, joining a dead end to its neighbour (H2). |
| 525 | `DistrictPlan.ROLE_JOIN` | `5` | ...a street the join laid along the lattice. |
| 527 | `DistrictPlan.ROLE_ACCESS` | `6` | ...an access road (batch FR7, D17): the street from a sea terminal's, a yard's or a Truck Depot's gate to the nearest highway ramp or, failing one, the arterial grid - an arterial in all but its name, paved first. |
| 530 | `DistrictPlan.ACCESS_NEW` | `3` | The cost of laying a plot of access road where there is no street, against 1 for a plot that already is one: 3 - so a road follows the streets there are, and crosses open ground only where that is a good deal shorter. |
| 533 | `DistrictPlan.ACCESS_RAMP_DISTRICTS` | `2` | How far from the work it serves a highway ramp may lie, in districts, for its access road to go there and not to the arterial grid: 2 (spec-freight 4.5: "the nearest highway ramp if one lies within two districts"). |
| 535 | `DistrictPlan.RAMP_JOIN_REACH` | `CELL` | (RR1) How far, in plots each way, the street beneath a waiting arm's end ramp is laid to find a street of the plan: a cell's side, as far as the cells' own streets lie apart (rampJoins()). |
| 538 | `DistrictPlan.SIDING_PLOT` | `TilePainter.SIDING_PLOT` | A plot of a siding the plan laid (batch FR7 slice 5, D14), by plot in DistrictPlan.siding... |
| 540 | `DistrictPlan.SIDING_END` | `TilePainter.SIDING_END` | ...and the first plot of a siding, beside the works' box, where its loading shed stands. |
| 543 | `DistrictPlan.DEFAULT_SIDING_PLOTS` | `72` | The plots a siding may have when its input does not say (Input.sidingPlots): 72, a Rail Spur's track in buildings.json. |
| 546 | `DistrictPlan.SIDING_CROSSING` | `3` | What a siding pays to cross a street at grade, over the 1 of a plot of open ground: 3 - a level crossing is a cost, so a siding takes the open ground beside a street where that is not much longer. |
| 549 | `DistrictPlan.SIDING_ALONG` | `8` | ...to run along a street plot after street plot, over a plot's own cost: 8 - a siding never takes a street's place, so it crosses and leaves it (the search also never turns on a street). |
| 552 | `DistrictPlan.SIDING_TURN` | `2` | ...and what a turn costs it, so a siding is straight or turns few times, not a staircase: 2. |
| 555 | `DistrictPlan.SIDING_EDGE` | `2` | The room a siding's plots keep from the frame's edge, in plots: 2, so no siding plot lies on the edge row or column the districts share or beside it, and the tile beside a district's never needs the siding of the dist... |
| 558 | `DistrictPlan.BRIDGE` | `1<<8` | A bridge over bridgeable water (fresh, or since ET6 the shallow sea), bit 8. |
| 560 | `DistrictPlan.CROSSING` | `1<<9` | A level crossing of a railway, bit 9. |
| 565 | `DistrictPlan.AVENUE_DX` | `{ 1, - 1, - 1, 1 }, AVENUE_DY = { 1, 1, - 1, - 1 }` | The four avenues' headings, (dx, dy) in plots by arm: south-east, south-west, north-west, north-east - CityRuns.diagCode()'s numbering, 0 to 3, the arm in a plot's mark. |
| 568 | `DistrictPlan.AVENUE_BRIDGE_STEPS` | `(int)(ARTERIAL_BRIDGE / Math.sqrt(2))` | The longest run over bridgeable water a bridge on an avenue carries, in steps along it: ARTERIAL_BRIDGE / sqrt 2 rounded down, 9 - a step is sqrt 2 plots, so 9 steps are 12.7 plots and 10 are over 14. |
| 571 | `DistrictPlan.AVENUE_APART` | `LATTICE` | The least steps between two junctions kept on one arm (the + floor along an avenue): LATTICE. |
| 574 | `DistrictPlan.FRONTAGE_GAP` | `4` | A frontage staircase's normal offset from its highway's: four plots of x -/+ y, beyond H5's one-plot verge. |
| 797 | `DistrictPlan.ARCS` | `{ new ArcShape(- 1), new ArcShape(1) }` | The two crescent shapes, bulge -1 and +1 (arc()). |
| 879 | `DistrictPlan.ACCESS_RAMP` | `1, ACCESS_ARTERIAL = 2, ACCESS_HAD = 3` |  |
| 931 | `DistrictPlan.Curve.CRESCENT` | `1, SHORE = 2` | A crescent's arc (geom: its circle {centre x, centre y, radius, the angle from the centre to the arc's start, the signed sweep}, as TrackCurves.Bend has them; radius = the circle's) and a street along a cut (geom: the... |
| 979 | `DistrictPlan.NO_CURVES` | `List.of()` | No curves: a plan that lays none (the prototype's, Input.latticeOnly) has this list. |
| 1136 | `DistrictPlan.BUILDERS` | `new ThreadLocal<>()` | KEPT (0.7.94, batch RD7): each thread's builder, its arrays - about 4 MB - and the ladder's turns - about 0.4 MB each, one a step of the longest chain it has climbed - made once and used plan after plan, rather than m... |
| 1314 | `DistrictPlan.groundDiffers` | `new java.util.concurrent.atomic.AtomicLong()` | How many entries of the arrays ground() writes differed between a limited pass and the whole ground worked out after it (verifyGround): 0, or the kept ground is wrong. |
| 1317 | `DistrictPlan.groundLimited` | `new java.util.concurrent.atomic.AtomicLong(), groundWhole = new java.util.con...` | How many passes of the ground were limited to the plots a record or a purchase touches, and how many were worked whole because they touched too many (GROUND_NEAR_MOST): a harness's figures. |
| 1320 | `DistrictPlan.GROUND_NEAR_MOST` | `AREA / 10` | The most plots a pass may work again before it works the whole ground out instead: 6,400 (a tenth of the frame) - past it the whole is the cheaper, a plot worked alone costing a few times what one plot of a whole pass... |
| 1387 | `DistrictPlan.Builder.WORDS` | `(FRAME + 63) / 64` | The streets row by row as bits, WORDS longs a row: what a cell's reach is read from. |
| 1461 | `DistrictPlan.Builder.WORN` | `1<<30` | The stamps' ceiling: a builder is replaced past it, half the int's range, far beyond what a plan stamps (a dense plan some tens of thousands). |
| 4188 | `DistrictPlan.Builder.AV_PLOTS` | `0, AV_UNDER = 1, AV_RAIL = 2, AV_BRIDGED = 3, AV_BROKEN = 4, AV_WATER = 5, AV...` | The slots of avN, the counts the plan's avenue* fields are made from: plots laid, beneath a highway, across the railway, bridging, not laid at a yard, reserve or mine, at water too wide, cell streets stopped, open cel... |
| 4190 | `DistrictPlan.Builder.AVK_OFF` | `0, AVK_BROKEN = 1, AVK_WATER = 2, AVK_UNDER = 3, AVK_STREET = 4` | What avKind() makes of a staircase plot: not laid (unowned, salt water), not laid at a yard, reserve or mine's site, not laid at water too wide, beneath a highway, a street. |
| 5326 | `DistrictPlan.Builder.FLIP` | `1<<31` | estateLines()'s flag: the cell's streets run the other way from its own direction (a cell the ground cuts). |
| 5342 | `DistrictPlan.Builder.FULL_LINES` | `new java.util.concurrent.ConcurrentHashMap<>()` | Each layout a full cell takes for a building's shape, its ring whole: {across, down, boulevard, the cell's direction} to estateLines()'s answer - the same whatever lies about it (no street beyond its ring is nearer it... |
| 5451 | `DistrictPlan.Builder.H_STREET` | `1, H_ARTERIAL = 2, V_STREET = 4, V_ARTERIAL = 8, LAY_REFUSED = 15, LAY_UNDER ...` | LAY CODES (0.7.94, batch RD7): what layPlot() makes of each plot, read from the input once a plan - the plot refused to a street running east-west (H_STREET), to an arterial so (H_ARTERIAL), and north-south (V_STREET,... |
| 5998 | `DistrictPlan.Builder.LAST_WORD` | `(1L<<(FRAME - 64 *(WORDS - 1))) - 1` | A row's last word's plots in the frame: bit 0 to FRAME - 1 - 64 x (WORDS - 1). |
| 6060 | `DistrictPlan.Builder.WINDOW` | `(1L<<(INTERIOR + 2 * REACH)) - 1` | A window's row as bits, one a plot: a cell's interior and the REACH plots either side of it. |
| 6634 | `DistrictPlan.Builder.SPLIT_NEAR` | `CELL` | splits()'s first walk keeps within this many plots of the box: a cell (NEAR FIRST). |
| 6980 | `DistrictPlan.Builder.SD_BUCKETS` | `16` |  |
| 7961 | `DistrictPlan.Builder.PARTED_BUCKETS` | `2 *(CELLS + 1) + 1` | surface()'s buckets a side of the river: the access roads', the arterials' by cell rank and the rest's (FW3). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 593 | `public long seed` | The world's seed. |
| 595 | `public long x0, y0` | The frame's first plot in the world: the district's north-west plot. |
| 597 | `public double hubX, hubY` | The hub, in the frame's plots: the founding site (spec 2.4; on another landmass, later, its first port). |
| 599 | `public final byte[] terrain` | The ground, a World class a plot, row by row over the frame. |
| 601 | `public final byte[] relief` | The ground's relief beside it (ET2, spec-earth2-terrain 3.2): a World relief a plot (FLAT to VERY_STEEP), row by row over the frame, read as terrain is (CityMap.readGround()); FLAT everywhere where nothing fills it - ... |
| 603 | `public final boolean[] owned` | Which plots the city owns. |
| 605 | `public int[] boughtAt` | Per plot of the frame (AREA, row by row), the month the city bought it (0 for the centre's ground, and for any plot it does not own), or null when it bought none of the frame's ground (or for a harness's input): with ... |
| 618 | `public int[] fixedLogMonth, fixedLog` | THE RUNS DATED (batch FX7): what the city's runs laid on the frame's plots, month by month - a record for each change of a plot's kind of fixed ground, `fixedLog[i] = plot << 8 \| before << 4 \| after` (the plot's index... |
| 620 | `public int month` | The month this picture is of, set by CityMap beside the dated runs. |
| 622 | `public int[] wallMonth, wallChange` | Wall-way changes in month order, plot << 1 \| kept (DM2). |
| 624 | `public int[] siteLogMonth, siteLog` | The resource plots' source transitions, packed as plot, before-class and after-class. |
| 626 | `public final byte[] fixed` | The city's highway and railway plots: FIXED_HIGHWAY, FIXED_RAIL or a yard's FIXED_YARD, and (batch FR7) an interchange's reserve FIXED_RESERVE, laid before the plan (the city's runs since 0.7.89, CityRuns; CityMap's n... |
| 628 | `public final byte[] site` | The resource sites: SITE_FIELD, or SITE_MINED where a mine or well stands. |
| 630 | `public final List<int[]> mines` | The mines and wells of the district standing on their sites, each {x0, y0, x1, y1} inclusive in the frame's plots: counted apart from the reach (PlanCheck), as MapCheck 8 counted them. |
| 632 | `public final List<int[]> works` | The works that need an access road (batch FR7, D17), each box {x, y, w, h} in the frame's plots: the railway's yards and the shore's sea terminals (the map's; they stand on FIXED_YARD ground). |
| 634 | `public boolean[] ramp` | A highway's plot of the frame that carries a ramp (CityRuns.M_RAMP), by plot; null for none: where a street beneath it makes a ramp an access road can end at. |
| 636 | `public boolean[] rampJoin` | ...and (RR1) the end ramps among them of the arms that wait at the city's own water (CityRuns.waitingEnds()), by plot; null for none: where the plan lays a street beneath, joined to its streets (rampJoins()). |
| 638 | `public int sidings` | How many sidings this district's share of the city's Rail Spurs lays (batch FR7 slice 5, D14; CityMap.sidingsOf()): the plan lays one to each of this many of the largest bulk works it placed, to the runs' railway in i... |
| 640 | `public int sidingPlots` | ...and the plots one may have: a Rail Spur's own track (CityMap: the model's spur track over its spurs, 72), as the runs' sidings are paid for out of the spurs' plots - a works whose siding would be longer is passed o... |
| 642 | `public BuildingVisual.Type[] types` | The types, by id (BuildingVisual.table()). |
| 644 | `public int[] counts` | The buildings to place, by type id: every drawn type the district holds but its mines and wells on sites (and, with a log, the plan's own: the log is squared with them, THE ORDER OF ARRIVAL). |
| 646 | `public double gravel, paved, highway` | The road plots its streets are made of, by kind: the model's Gravel and Paved Roads, and Elevated Highway plots to lay as a street's surface (none from the map since 0.7.89: the city's runs lay them, and count what th... |
| 648 | `public final boolean[] surfaces` | Whether this district surfaces its seams: north, east, south and west, then its corners north-west, north-east, south-east and south-west (SEAMS). |
| 650 | `public final boolean[] seamOpen` | A seam's plot this district does not surface, which the district that does leaves without a street (0.7.88, ONE-SIDED SEAMS): set by the map from the plans before this one in its order; false for all, every seam is la... |
| 652 | `public final boolean[] anchor` | A plot of the frame's edge a district before this one in the map's order lays a street on (0.7.88, ACROSS DISTRICTS), a street on the city's network: what this district's streets join to; none for the first district, ... |
| 654 | `public final boolean[] partedAnchor` | ...and one whose street is not on the network yet - the ground parted its piece from it in that district's frame, and no district before this one laying the plot has it on (0.7.88, PARTED): joined here, where this dis... |
| 656 | `public boolean root` | Whether this is the first district in the map's order: its largest piece is the network's (0.7.88). |
| 658 | `public boolean asPrototype` | The prototype's own rules only - no water rule, no streets along a cut, every seam surfaced: PlanCheck's replay of proto2.py. |
| 660 | `public boolean bandsApart` | The estate bands kept apart, as 0.7.87 to 0.7.91 drew them - no outer kind in industry's cells (SHARED ESTATES): PlanCheck's comparison. |
| 662 | `public boolean combOnly` | Every homes cell laid as 0.8.11 laid them all, the comb or the whole square (CL2, a homes cell's layout): PlanCheck's comparison. |
| 664 | `public boolean moveFirstFit` | A building moved off a run placed as any arrival, at the first place in its band's cells, and not tried first in the cell it stood in (MF1, BUILDINGS MOVE OFF A RUN): PlanCheck's comparison. |
| 666 | `public boolean mineMovesToField` | A building a mine took the ground of built again on a resource's field like any arrival, in the way of the mine's next ring, as 0.9.244 placed it (DM5, A MINE'S GROUND LEFT ONCE): PlanCheck's comparison. |
| 668 | `public boolean latticeOnly` | No avenue, no crescent and no curve along a cut (no building kept off the plots their bands reach): every street on the lattice as 0.8.18 laid it (CL4); asPrototype implies it. |
| 670 | `public Hashes hashes` | The hashes, or null for the world's. |
| 676 | `public int[] logMonth, logType, logChange` | THE LOG (batch CL3): the district's count changes in the order they came, a record each - its month, the type id and the change (+ come, - gone) - months never falling, every type the district counts (its roads among ... |
| 678 | `public int firstBatch` | ...how many of its first records are one batch, placed in today's order (the bands, largest first, the ladder): a canonical map's deal, or a sidecar's from before FORMAT 9 - so its first plan is today's, box for box. |
| 687 | `public int[] carry` | What the district before it in the map's order could not place (R7), as {month, code} pairs in the order they came - the month each came in, so the spill keeps its time; null for none. |
| 737 | `final int bulge, a` |  |
| 738 | `final double cu, cv` |  |
| 739 | `final int[] stairU, stairV, keepU, keepV` |  |
| 829 | `public final byte[] cellKind` | Each cell's layout (CLOSED, HOMES or ESTATE), by ci + cj x 8. |
| 831 | `public final boolean[] cellAcross` | ...whether its long blocks run east-west (else north-south). |
| 833 | `public final int[] cellRank` | ...its rank in the order opened, or -1. |
| 835 | `public final boolean[] cellSquare` | ...whether the ladder squared it (a homes cell's + grid at 8). |
| 837 | `public final byte[] cellLayout` | ...a homes cell's street layout (CL2: LAYOUT_TODAY, LAYOUT_DROPPED or LAYOUT_BRICK); LAYOUT_TODAY for every other cell. |
| 839 | `public final boolean[] cellBoulevard` | ...whether its arterials are a boulevard. |
| 841 | `public final boolean[] cellMerged` | ...whether blocks were merged in it for a building wider than one (homes), or its spine closed for one wider than a strip (an estate). |
| 843 | `public final int[] cellStreets` | ...an estate cell's streets (0.7.90, ESTATE LINES): bit o for a street o plots into its interior, running north-south where cellAcross, else east-west; 0 for a homes cell, or an estate cell whose spine was closed. |
| 846 | `public short[] street` | Each plot's street: its kind, width, role and flags (KIND_MASK, WIDTH_SHIFT, ROLE_SHIFT, BRIDGE, CROSSING); 0 for none. |
| 849 | `public int buildings` | The buildings placed: each one's box {x, y, w, h} in the frame's plots and its type id. |
| 850 | `public int[] bx` |  |
| 853 | `public int[] overflow` | What the plan could not place, by type id (R7: the map carries it to the next district with room since 0.7.88, and packs what none holds at the city's edge). |
| 856 | `public int movedOff, movedOver` | Buildings a run laid after them lay across or beside moved off it and were placed again in the district, and those of them that found no place and went on to the next district (MF1, BUILDINGS MOVE OFF A RUN). |
| 870 | `public int[] overflowLog` | ...and what leaves this district for the next as {month, code} pairs (batch CL3): what the map carries on (Input.carry); null for none. |
| 878 | `public final List<int[]> accessRoads` | The access roads laid (batch FR7, D17), one for each work that had none: its box {x, y, w, h}, the gate (the road's first plot, beside the box), the road's end plot, and what it ends on - ACCESS_RAMP (a ramp's plot, a... |
| 882 | `public final List<int[]> rampJoins` | (RR1) The end ramps of waiting arms the plan laid a street beneath and joined to its streets (rampJoins()), each {rampX, rampY, plots}: the ramp's plot and how many plots the street took, the ramp's own among them, in... |
| 885 | `public boolean[] accessAt` | The plots the access roads run over, by plot (a boulevard's among them, which keeps its own role); null when none was laid. |
| 894 | `public final List<int[]> sidings` | The sidings laid (batch FR7 slice 5, D14), one for each works that was given one: its box {x, y, w, h}, the siding's first plot (beside the box, where its shed stands), its last (beside the railway), the railway plot ... |
| 903 | `public final List<int[]> sidingWays` | Each siding's way as its corners (MF1, 2026-10-28), in the order of `sidings`: {the railway plot it meets, then the frame plots (y x FRAME + x) of the siding's first plot beside the railway, of each plot where its hea... |
| 906 | `public byte[] siding` | The plots the sidings run over, by plot: SIDING_PLOT, SIDING_END at each shed's; null when none was laid. |
| 909 | `public int sidingsAsked, sidingsNoWorks, sidingsNoRail, sidingsAtDoor, sidingsNoGate, sidingsNoWay` | The sidings the plan was asked for and the bulk works that got none, by why (batch FR7 slice 5): the plan placed no bulk works to serve, there is no railway plot in its frame, the works has the railway at its door, no... |
| 917 | `public byte[] avenue` | The avenues the plan laid (batch CL4), by plot over the frame (AREA): each avenue plot's mark in CityRuns' bits - M_DIAG, its arm's CityRuns.diagCode() at M_DIAG_SHIFT, M_CORNER on a corner - 0 elsewhere; null when it... |
| 920 | `public int avenuePlots, avenueUnder, avenueRail, avenueBridged, avenueBroken, avenueWater, avenueStops, ave...` | The avenues' counts (CL4): plots laid; of them beneath a highway, crossing the railway, bridging fresh water; plots not laid at a yard, an interchange's reserve or a mine's site; plots not laid at fresh water too wide... |
| 932 | `public final byte kind` |  |
| 933 | `public final double[] geom` |  |
| 934 | `public final double radius` |  |
| 936 | `private final int[] path, band` | A shore curve's plots in order, the dead end's last plot first and the plot it meets last, and the plots its band reaches that are not its own; null for a crescent's. |
| 938 | `private final int x0, y0` | A crescent's cell: its interior's north-west plot in the frame, whether its long streets run east-west, and its bulge. |
| 939 | `private final boolean across` |  |
| 940 | `private final byte bulge` |  |
| 982 | `public List<Curve> curves` | The plan's curves (CL4, slice C): a crescent's arc for each homes cell laid as one whose arc is still whole, and a street along a cut for each dead end the cut's join (shore()) still joins - in the order the cells ope... |
| 985 | `public int crescents, crescentsOff, shoreCurves` | The curves' counts (CL4): homes cells laid as a crescent (LAYOUT_CRESCENT); cells the hash and the distance made a crescent whose arc the ground could not lay whole, which keep the comb; streets along a cut drawn as a... |
| 988 | `public double surplus` | The surface left over when every step of the ladder is taken: road the plan has no street for (0 where the ladder holds it). |
| 991 | `public final double[] leftover` | ...by kind, [0, gravel, paved, highway] (BuildingVisual's): each kind's road less its surface, so surface and leftover make the input's road kind by kind (0.7.88; MapCheck sums it). |
| 994 | `public double budget` | The road its streets are made of: the input's, by kind, and in all. |
| 997 | `public int squares, boulevards, cellsOpen, homesCells` | How many cells the ladder squared and made boulevards of, as it asked (the prototype's figures; in a plan that goes on past its first batch, the first batch's as it asked and every cell opened after it by the road of ... |
| 1000 | `public int joins, shoreJoins, strays, mergesRefused, onFields` | Pieces the join joined; dead ends joined along a cut; street plots taken up as strays; merges refused for splitting the network; buildings placed on a field. |
| 1003 | `public int boughtStreets` | Street plots laid on ground the city bought inside a cell already open, after the stray pieces were taken up (Builder.cellsOnGrown(), FX9): a harness's figure. |
| 1006 | `public int boughtCells` | Cell layings of an open cell's own ring and streets on ground bought inside it (Builder.cellsOnGrown(), FX9): a harness's figure. |
| 1009 | `public int boughtFloored` | Street plots laid on ground bought and taken up again for the + floor (Builder.floorBought(), FB5): a harness's figure. |
| 1012 | `public int joinsFloored` | Dead ends whose join along the cut was refused a street it would meet in a T fewer than LATTICE plots from a + (Builder.shore(), PX2): a harness's figure. |
| 1015 | `public int wallTries, wallClear` | The most wall retries at one source month (for an unlogged plan, its rebuilds), and the plots kept clear in the returned picture. |
| 1017 | `public int[] wallMonth, wallChange` | The wall-way journal returned for the map to keep, including this plan's discoveries (DM2). |
| 1019 | `public int[] wallWay` | The plots kept clear in this picture, in plot order. |
| 1022 | `public int wallField` | ...and the plots of buildings on a resource field's plots (SITE_FIELD) the ways found over all those plans crossed (LC3): what wallJoinable() refused until then, so a district with some was left with its piece apart; ... |
| 1025 | `public int mergesUndone` | Merges in a homes cell of a varied layout made and then undone (CL2): the stubs they left could not all be taken up, or a building near them would have lost its street within REACH. |
| 1028 | `public int seamsSurfaced` | One-sided seams this district surfaced from its road left over (0.7.88, ONE-SIDED SEAMS). |
| 1031 | `public int joinsOut, partedOut` | Its pieces joined to the streets of the districts before it (0.7.88, ACROSS DISTRICTS), and those no way over its ground joins. |
| 1034 | `public boolean[] parted` | Each street plot of the frame that is not on the city's network (0.7.88, PARTED): its piece - with the parted streets of the districts before it that it touches - touches no anchor, nor is the first district's largest. |
| 1037 | `public int builds` | The plans drawn to climb the ladder (1 to a few). |
| 1040 | `public int mixedSlots` | The slots the first band's types are dealt round (MIXED_SLOT): one more building moves only those placed after it while they are as many (MapCheck 2). |
| 1233 | `int g, i, kNext, opened, homes, placed, nMine, nShared` |  |
| 1234 | `boolean exhausted` |  |
| 1235 | `int[] mine, px, py, pw, ph, pt, fails, failsF, mergeFails, cellRank` |  |
| 1236 | `byte[] occ` |  |
| 1237 | `boolean[] str, art, under, blvd, reachStale, cellCut, holdsNone, cellAcross, cellSquare, cellBoulevard, cel...` |  |
| 1238 | `byte[] role, cellKind, cellLayout` |  |
| 1239 | `int[] cellStreets` |  |
| 1240 | `long[] rowBits` |  |
| 1241 | `int[][] free, freeF, near, touch, failW, failH, failFW, failFH, mergeFailW, mergeFailH` |  |
| 1243 | `byte[] avDone` | The avenues' state (CL4): the plots decided, the counts, the cell-street junctions kept. |
| 1245 | `boolean[] avOwn` | The plots the avenue made a street of (MF2's avOwn), kept with the rest so a plan resumed here takes up only those. |
| 1246 | `int[] avN` |  |
| 1247 | `long[] avKept` |  |
| 1248 | `int avKeptN` |  |
| 1250 | `int[] cvKeepList` | The curves' state (CL4, slice C): the plots kept free of buildings, the curves laid, the crescents the ground refused. |
| 1251 | `int cvKeepN, cvCurveN, cvOff` |  |
| 1252 | `Curve[] cvCurves` |  |
| 1253 | `final List<int[]> unplacedAt` |  |
| 1254 | `int shoreJoins, joinsFloored, strays, mergesRefused, mergesUndone, onFields, boughtStreets, boughtCells` |  |
| 1299 | `static volatile boolean keepGround` | Whether a plan works its ground out again only where the records it lays and the land it adds touch (Builder.groundNear(), THE GROUND KEPT): true in play; a harness sets it false to make the plan with the whole ground... |
| 1302 | `static volatile boolean streetsOnBought` | Whether an open cell's own ring and streets are laid on the ground the city buys inside it (Builder.cellsOnGrown(), FX9): true in play; a harness sets it false for FX6's way, the bought ground with no streets of its own. |
| 1305 | `static volatile boolean floorOnBought` | Whether a + the streets laid on ground bought make against the plan's rules is stopped a plot short (Builder.floorBought(), FB5): true in play; a harness sets it false to show the case its fixture causes. |
| 1308 | `static volatile boolean floorOnJoins` | Whether a join along a cut keeps the + floor where it meets a street in a T (Builder.shore(), PX2): true in play; a harness sets it false to show the case its fixture causes. |
| 1311 | `static volatile boolean verifyGround` | Whether each limited pass of the ground is followed by the whole ground worked out, every array it writes compared with what the pass left, the plots that differ counted in groundDiffers: false in play (a harness's ch... |
| 1328 | `Input in` | The plan's input, its rules and hashes: set by start() for each plan (KEPT). |
| 1329 | `boolean proto` |  |
| 1330 | `Hashes hash` |  |
| 1332 | `boolean busy` | Whether a plan is being made on it: a make() within a make() is given a builder of its own. |
| 1334 | `final boolean[] owns` | The plots the plan has as ground so far: Input.owned, less what the city bought after the month the plan stands on (THE GROUND BOUGHT, FX6), which growGround() adds as the events reach its month; every read of the cit... |
| 1336 | `final boolean[] dry` | Buildable owned ground (ET2: World.buildable() - dry, and flat or foothill): grass, forest, sand or desert off the steep slopes. |
| 1338 | `final boolean[] unfit` | Land no street lays on and no building stands on that is not water (ET2, spec-earth2-terrain 3.2): steep and very steep ground, and ice - owned or not. |
| 1340 | `final boolean[] blocked` | Plots no building may take: not dry, a highway, its verge (H5), track, a mine's site; and a field, until the last pass. |
| 1342 | `final boolean[] fieldOk` | A field's plots a building may take once nothing else holds it: dry, off the highways, their verges and the track. |
| 1344 | `final boolean[] cellField` | ...and the cells with any in their interior. |
| 1346 | `final short[] hRun` | Bridgeable water's run (fresh or shallow, ET6) along its row and its column, at each plot of it. |
| 1348 | `final int[][] openRows` | Each cell's interior plots no building is barred from (not `blocked`), a bit a plot by row as free[] holds them: a cell's free ground until it opens (0.7.90, ESTATE LINES). |
| 1350 | `final int[][] fieldRows` | ...and its field plots a building may take once nothing else holds it (fieldOk), likewise (0.7.94, BITS). |
| 1352 | `int[] order` | The cells in the order they open (spec 2.4), each ci + cj x 8. |
| 1354 | `final int[][] bandType` | Each band's buildings in the order placed: type id, across, down. |
| 1356 | `int mixedSlots` | The first band's slots (MIXED_SLOT). |
| 1360 | `final byte[] occ` | Each plot: -1 no building may stand there (blocked, or a street), 0 free, 1 a building's (since 0.7.94 a byte: no reader asks which building). |
| 1361 | `final boolean[] str` |  |
| 1362 | `final byte[] role` |  |
| 1363 | `final int[][] free` |  |
| 1365 | `final int[][] freeF` | Each cell's free rows with its fields' plots free too: where a building with no other place may stand (spec 2.6). |
| 1366 | `final boolean[] reachStale` |  |
| 1368 | `final int[][] failW` | Shapes a cell is known to hold no box of, {across, down} pairs (a larger one holds none either), until its streets change. |
| 1369 | `final int[] fails` |  |
| 1371 | `final int[][] failFW` | ...and those it holds none of on its fields too. |
| 1372 | `final int[] failsF` |  |
| 1374 | `final int[][] mergeFailW` | ...and shapes no group of its blocks merges for: for good (a building in a group stays, the ground does not dry). |
| 1375 | `final int[] mergeFails` |  |
| 1376 | `final int[] changed` |  |
| 1377 | `int nChanged` |  |
| 1379 | `final boolean[] stub` | A dead end's stub, while the cut's join looks for its neighbour. |
| 1381 | `final boolean[] cellCut` | Whether each cell's layout was laid whole, or the ground cut it (a plot refused): only a cut cell's merge can part the network. |
| 1382 | `boolean refused` |  |
| 1384 | `final int[] markA` | Marks for walks, by stamp, so none needs clearing; and a queue. |
| 1385 | `int stamp` |  |
| 1388 | `final long[] rowBits` |  |
| 1390 | `final int[] runF` | tryPlace()'s free runs, worked out a row at a time as asked. |
| 1391 | `int tryStamp` |  |
| 1403 | `int[] shapeSlot, scanFrom, scanNFrom, scanEpochAt` | SCAN (0.7.89): for each cell, with its fields or not, and each shape the bands place (shapeSlot, nShapes), the first row tryPlace() need look from for a box touching a street - the row it found one at, past the last r... |
| 1404 | `int nShapes` |  |
| 1405 | `final int[] scanEpoch` |  |
| 1406 | `int scanClock` |  |
| 1414 | `int[] shapeW, shapeH` | Each shape's across and down, by shapeSlot. |
| 1422 | `boolean[] holdsNone` | The fails memo (failW, failFW) as a table (0.7.89): whether cell c, with its fields or not, is known to hold no box of each shape - a shape no smaller than one it held none of, either way round, as the lists say - rea... |
| 1440 | `int[] skipFrom` | SKIP (0.7.94): for each shape (shapeSlot), how far into its band's cells the table (holdsNone, without fields) says no cell holds a box of it - every cell before is known to hold none - so a building looks from there. |
| 1442 | `final int[][][] anyT` | Each cell's touch and reach rows over a box's width, by width, kept until its reach moves: worked out again when its epoch (anyAt) is not the cell's (anyEpoch; 0.7.89, the arrays kept from build to build). |
| 1443 | `final int[][] anyAt` |  |
| 1444 | `final int[] anyEpoch` |  |
| 1446 | `final long[][] reachRows` | reachCell()'s rows: the streets, two to step between and those one plot from one (0.7.89: kept, not made at each call). |
| 1448 | `int[] shoreFrom, shoreQueue` | shore()'s walk over a cell's ring box: where each plot was reached from, and the queue (kept, as reachRows). |
| 1538 | `final int[] cellRoom` | Each cell's room - its interior plots that are dry, off the highways and the works' ground and not a mine's site - and the foothill among them, and which plots count: what growthOrder() ranks the cells by (worked out ... |
| 1539 | `final boolean[] roomy` |  |
| 1588 | `int[] touchAt` | The plots the records of this pass named, their kind of fixed ground before the pass (touchWas) and the marks to find them by (touched); cleared by groundKept(). |
| 1589 | `byte[] touchWas` |  |
| 1590 | `int nTouch` |  |
| 1591 | `final boolean[] touched` |  |
| 1594 | `int[] dirty` | The plots of the pass to be worked again (dirty, isDirty), and the occStart and fieldOk each had before it, in the same order: what runsLaid() compares the ground with. |
| 1595 | `byte[] dirtyOcc` |  |
| 1596 | `boolean[] dirtyField` |  |
| 1597 | `int nDirty` |  |
| 1598 | `final boolean[] isDirty` |  |
| 1601 | `boolean wholePass` | Whether the last pass was worked whole (so occWas and fieldWas hold what runsLaid() compares the ground with) rather than limited (dirty does). |
| 1604 | `int[] hwMoved` | The rows of the highways' bits the pass moved on, and the rows of vergeRows that follow; the cells with a dirty plot in the interior. |
| 1605 | `int nHwMoved` |  |
| 1606 | `final boolean[] verged` |  |
| 1880 | `boolean logged, goesOn` | Whether the plan reads a log and runs its temporal pass, even for the first batch alone. |
| 1882 | `boolean replayExtendsBatch` | Whether that pass extends the batch with later events or source ground, rather than replacing its accepted ladder pass. |
| 1884 | `boolean ev` | Whether the events are being placed (the far side, the homes' rule and the ladder decided once apply). |
| 1886 | `int batchBuildings` | The buildings of the first batch. |
| 1888 | `int[] bcount` | The first batch's counts by type, the carry that joins it included: what bands() sorts - the input's own counts for a plan with neither a log nor a carry. |
| 1890 | `boolean[] evType` | The types the events place (for SCAN's shapes, which bands() makes). |
| 1892 | `double rG, rP, rH` | The road the surface spends, by kind: the input's, or the first batch's while the ladder climbs on it. |
| 1894 | `int[] fpW, fpH` | Each type's footprint, bands()'. |
| 1896 | `int nInst` | The instances, by id in the order made: type, month, band and index in it, and where the placed box is in the placed arrays (-1 unplaced, -2 gone). |
| 1897 | `int[] iType, iMonth, iG, iI, iAt` |  |
| 1899 | `boolean[] iCarried, iBatch, iGone, iExcl` | ...whether carried here, in the first batch, gone within it, or the plan's newest beyond its counts (never placed). |
| 1901 | `int nEv` | The events: the instance, whether it leaves (else it comes), the road at its month and the month, in all. |
| 1902 | `int[] evInst, evMonth` |  |
| 1903 | `boolean[] evGone` |  |
| 1904 | `double[] evRoad` |  |
| 1909 | `int[] ofl, iOver` | The overflow log being built (OVERFLOW LOG below): its {month, code} pairs, nOfl of them, or null when it is made from the first batch alone; and each instance's pair in it (-1 for none), while the events are placed. |
| 1910 | `int nOfl` |  |
| 1912 | `int[][] live` | Each type's live instances of its own, the newest last; and readLog()'s tally of a month's arrivals by type and the types it has. |
| 1913 | `int[] nLive, want, dealTypes` |  |
| 1915 | `int[][] bandInst` | Each band's index to its instance. |
| 1917 | `int[][] batchAt` | Where each first-batch building went in the placed arrays, while place() makes it for the events (-1 for none). |
| 1919 | `final int[][] keepMine` | Each band's cells as place() left them (bMine, bNMine, bNShared after its last building). |
| 1920 | `final int[] keepN` |  |
| 1922 | `int bFar` | The order's last cell the far pointer has not taken: the near pointer (bNext) stops where they meet. |
| 1924 | `double evRoadNow` | The road at the event being placed, all kinds. |
| 1926 | `final boolean[] mineAt` | Each cell that holds a mine or a site, or a site-bound building the plan placed (homesCell()). |
| 1928 | `boolean[] placedGone` | Which placed boxes have left (the events); null when none can. |
| 2175 | `double batchG, batchP, batchH` | The first batch's road, when the plan goes on past it. |
| 2339 | `int[][] mineB` | The band's cells the events place in, apart from the first batch's as it left them (buildArrivals()): each band's, the outer kinds' with industry's before them (SHARED ESTATES). |
| 2340 | `int[] nB, combined` |  |
| 2546 | `int dueMonth` | The smallest Input.boughtAt among the owned plots the plan does not have as ground yet (Integer.MAX_VALUE for none): growGround() has nothing to add for a month no later than it. |
| 2548 | `int[] grown` | growGround()'s plots added, kept between calls. |
| 2733 | `int[] rsvAt` | The plots the records just laid made a reserve's (rsvNote()), and how many: what streetsOffReserve() looks at. |
| 2734 | `int nRsv` |  |
| 2762 | `int[] grownMark` | The plots of the call (grown[0..n)) stamped grownStamp, and cellsOnGrown()'s laying under way: while onBought, lay() lays only the plots just bought. |
| 2763 | `int grownStamp` |  |
| 2764 | `boolean onBought` |  |
| 2766 | `int[] laidMark` | The plots cellsOnGrown() laid, stamped laidStamp, and whether shore() joins only those dead ends. |
| 2767 | `int laidStamp` |  |
| 2768 | `boolean shoreLaid` |  |
| 2965 | `int[] floorSeen, floorQueue` | floorBought()'s walks: a stamp a plot, and the queue. |
| 2966 | `int floorStamp` |  |
| 3076 | `final byte[] fx` | The runs' ground the plan has so far (THE RUNS DATED): every read of a highway, a railway, a yard or a reserve in a build is of this, never of Input.fixed; with no records it is Input.fixed from the start. |
| 3078 | `final byte[] site` | Resource ground replayed from its actual source months, independently of the caller's viewing schedule. |
| 3079 | `int siteNext, siteN` |  |
| 3080 | `boolean initialLadder, endWays, endLand` |  |
| 3081 | `int temporalTries` |  |
| 3099 | `int fxNext, fxN` | The next record of Input.fixedLog not yet laid on fx, and how many the plan reads (0 for none: no log, no records, or a prototype's). |
| 3101 | `final byte[] occWas` | occStart and fieldOk as they stood before the records growGround() laid: the plots whose room they changed are found by comparing the ground worked out again with them. |
| 3102 | `final boolean[] fieldWas` |  |
| 3172 | `boolean[] runHit` | The plots a month's records put a run on (a highway's, a track's, a yard's) or, for a highway, beside it - its verge (H5): marked while that month's boxes are found; runHitAt lists them to clear. |
| 3173 | `int[] runHitAt` |  |
| 3174 | `int nRunHit` |  |
| 3176 | `int movePrefer` | The cell the building being moved off a run stood in, tried first for its new place; -1 for none (placeOne()). |
| 3178 | `boolean moveOffField` | Whether the building being placed is one a mine's or a well's ground took the place of: no resource's field is built on for it (placeOne(); DM5). |
| 3180 | `int movedOff, movedOver` | The boxes the plan moved off a run and placed again, and those among them with no place, gone on to the next district (DistrictPlan.movedOff, movedOver). |
| 3629 | `DistrictPlan bOut` | A BUILD'S RUNNING STATE (0.7.94, batch RD7): what build() kept in its locals until 0.7.93 - the plan so far, the ladder's step, the buildings placed, the next cell in the order, the cells opened and homes cells, wheth... |
| 3630 | `int bSquares, bBoulevards, bLimit, bPlaced, bNext, bOpened, bHomes, bNMine, bNShared` |  |
| 3631 | `boolean bExhausted, bShare, bByHomes` |  |
| 3632 | `int[] bMine, bTurnAt` |  |
| 3633 | `Turn[] bTurns` |  |
| 3634 | `List<int[]> bUnplaced` |  |
| 3804 | `int campusGroup` | campusStands()' reading: the group read, how far, whether one stood, and the undoing it was read at. |
| 3805 | `boolean campusAny` |  |
| 3820 | `final boolean[] campusCells` | The cells the refinery's units stand in (campusStands()), kept from call to call. |
| 3960 | `Turn[] turnPool` | The builder's turns (KEPT): the next one free, made the first time. |
| 3961 | `int turnsUsed` |  |
| 4158 | `boolean avOn` | Whether this plan lays avenues: the game's rules (not asPrototype) and not Input.latticeOnly. |
| 4160 | `int avOx, avOy` | The origin, in the frame's plots (it may lie outside the frame). |
| 4162 | `final ArrayList<int[]> avArms` | Each avenue arm's origin and heading; frontage arms have their own node and dated extent (FA1). |
| 4164 | `final byte[] avMark` | A staircase plot's mark in CityRuns' bits (M_DIAG, heading at M_DIAG_SHIFT, M_CORNER on a corner); the first arm's where two share it. |
| 4166 | `final boolean[] avOuter` | The outer plots of the arms in the frame (no building stands on one): by plot, and listed. |
| 4167 | `int[] avOuterList` |  |
| 4168 | `int nOuter` |  |
| 4170 | `int[] avList` | The staircase plots in the frame, listed (the plan's `avenue` is filled from them). |
| 4171 | `int nAvList` |  |
| 4173 | `final boolean[] avWet` | The plots where an avenue would run over fresh water too wide for a bridge (AVENUE_BRIDGE_STEPS): a run of more than twice that many staircase plots. |
| 4175 | `final byte[] avDone` | One build's state: each staircase plot decided (0 not yet, 1 laid, 2 not laid), the counts (AV_PLOTS...), and junction keys with the arm above the step's 32 bits. |
| 4177 | `final byte[] avFx` | ...and the kind of fixed ground each laid plot was laid on (THE RUNS DATED: the ground may be another by the time it is taken up, and the counts of what lies beneath and across are given back as they were taken). |
| 4179 | `final boolean[] avOwn` | The plots an avenue made a street of, where none was (MF2): a plot it ran along a street of a cell's is that street's still when the avenue is taken up there. |
| 4180 | `final int[] avN` |  |
| 4181 | `long[] avKept` |  |
| 4182 | `int avKeptN` |  |
| 4184 | `final int[] avBuf` | avPlots()'s results (the plot, its step, whether a corner) and avFloor()'s steps, kept from call to call. |
| 4185 | `final boolean[] avBufC` |  |
| 4186 | `final int[] avRun` |  |
| 4362 | `boolean frontageProtect` |  |
| 4363 | `boolean[] frontageGrid` |  |
| 4377 | `int[] frontageWas` | The grid before a late frontage pass; only that pass's avenue plots may be taken back. |
| 4378 | `boolean[] frontageHad` |  |
| 4691 | `int[] avTakenAt` | The cell-street plots avFloor() took up last, and how many: what avOnGrown() gives back to the ground. |
| 4692 | `int nAvTaken` |  |
| 4761 | `final int[] avNow` | The avenue plots made streets since avBegin() (avNow[p] == avNowStamp, listed), and avAlone()'s walks: what avAlone() looks at. |
| 4762 | `int[] avNowList` |  |
| 4763 | `int nAvNow, avNowStamp, avWalkStamp` |  |
| 4932 | `boolean cvOn` | Whether this plan lays curves: the avenues' switch - the game's rules and not Input.latticeOnly. |
| 4934 | `final boolean[] cvKeep` | The plots kept free of buildings by a curve's band, by plot, and listed in the order kept (a new build clears only those). |
| 4935 | `int[] cvKeepList` |  |
| 4936 | `int cvKeepN` |  |
| 4938 | `Curve[] cvCurves` | The curves laid so far, in the order their cells opened, and the crescents the ground would not lay whole. |
| 4939 | `int cvCurveN, cvOff` |  |
| 4941 | `final List<int[]> cvPending` | shore()'s joins of the cell being opened, each its plots in order (the dead end's first, the street it meets last), until the cell's pruning is done. |
| 4943 | `int[] shoreTmp` | shore()'s walk back along a join (kept, as stubAt). |
| 5345 | `final java.util.HashMap<LinesKey, Integer> cutLines` | ...and each answer for a cell that is not full, by everything it is worked out from - the cell, the building's shape, its direction and boulevard, its free ground and the streets in its window (LinesKey) - for the lad... |
| 5349 | `final long[] v` |  |
| 5350 | `final int hash` |  |
| 5357 | `final int[] linesFree` | estateLines()'s working rows: the cell's free ground, the window's streets, its touch and reach. |
| 5358 | `final long[] simS` |  |
| 5454 | `final byte[] layCode` | Each plot's lay code (LAY CODES). |
| 5819 | `int[] stubAt` | shore()'s stub, its plots (stubAt, nStub), and its walk's stamp a plot (shoreSeen against shoreStamp). |
| 5820 | `int nStub, shoreStamp` |  |
| 5994 | `final long[] openBits` | start()'s rows of the plots no building is barred from and of the fields, and each column's fresh run's first row. |
| 5995 | `final int[] runFrom` |  |
| 6001 | `final long[] vergeRows` | The verges' bits a row (VERGES), and the highways' rows spread along (vergeWideRow()). |
| 6004 | `int[] fixedList` | The plots of the city's runs (Input.fixed not 0), in plot order: their lay codes made apart (fixedCodes()). |
| 6005 | `int nFixed` |  |
| 6026 | `final byte[] occStart` | occ as a build begins: -1 where blocked, else 0 (start()). |
| 6028 | `final long[] hwRows` | The highways' plots, a bit each by row as rowBits (start()), and in plot order (hwList, nHighway); the parted streets of the districts before it likewise (paRows); whether a plot of the edge is an anchor. |
| 6029 | `int[] hwList` |  |
| 6030 | `int nHighway` |  |
| 6031 | `boolean anyAnchor` |  |
| 6034 | `final int[] laidRows` | freshCell()'s rows of the plots laid. |
| 6377 | `int[] undoAt` | The plots a tentative merge has taken up, in the order taken (the group's streets, row by row, then its stubs'), and each as it was (stateOf()), to be put back. |
| 6378 | `int nUndo` |  |
| 6417 | `int[] cellBuilding` | Each cell's placed buildings as a list - cellBuilding[c] the newest, nextBuilding[b] the one placed before b in its cell, -1 for the end - built on as buildings are placed and read like campusStands()' cells: from the... |
| 6418 | `int buildingsSeen, buildingsGen` |  |
| 6443 | `int[] mergeStub` | The dead ends a merge would leave (stubsFree()) and take up, by plot, in the order taken: the first nMergeStub. |
| 6444 | `int nMergeStub` |  |
| 6637 | `int[] splitEdge` | splits()'s streets about the box. |
| 6693 | `int[] placedX, placedY, placedW, placedH, placedT` | A build's buildings placed so far, each one's box and type: kept from build to build (0.7.89), the plan's own copies made of them. |
| 6696 | `final int[] targetMark` | reachFrom()'s targets: each plot's mark (its call's stamp) and how many times it is a target. |
| 6697 | `int targetStamp` |  |
| 6700 | `final int[] scratchLab` | The join's, the parting's and the surface's working arrays, a plot each, kept from build to build (0.7.90): each written before it is read (pieces() and markParted() set a label of -1 on each plot they label - the onl... |
| 6701 | `final boolean[] scratchParted` |  |
| 6806 | `int[] accDist, accPrev, accSeen` | access()'s search: each plot's distance from the work and the plot it was reached from, stamped (accSeen) so none is cleared; the queue by distance modulo 4 (an edge costs 1 to ACCESS_NEW, so four buckets are a Dial's... |
| 6807 | `int accStamp` |  |
| 6808 | `int[][] accQ` |  |
| 6809 | `int[] accN` |  |
| 6976 | `int[] sdDist, sdPrev, sdSeen` | sidings()'s search: the cost to each state (a plot and the heading it was entered going, plot x 4 + heading) and the state it was reached from, stamped (sdSeen) so none is cleared; the queue by cost modulo SD_BUCKETS ... |
| 6977 | `int sdStamp` |  |
| 6978 | `int[][] sdQ` |  |
| 6979 | `int[] sdN` |  |
| 6982 | `byte[] sdLaid` | The siding being laid, a byte a plot as DistrictPlan.siding. |
| 6984 | `int[] sdWay` | The way being laid, plot by plot from the railway's end to the shed (sidings()'s scratch). |
| 6986 | `int sdLast, sdState, sdRail` | A search's end: the last plot of the way before the railway, the state it was entered in, and the railway plot it meets. |
| 7250 | `final int[] ordered` | streetsInOrder()'s plots and their count; and each piece's first plot (pieces()) and its place among them. |
| 7251 | `int nOrdered` |  |
| 7252 | `int[] pieceRep` |  |
| 7255 | `final int[] joinSeen` | The join's walks' marks, by stamp (0.7.94: no clearing of the way back before each): a plot reached when joinSeen holds the walk's. |
| 7256 | `int joinStamp` |  |
| 7305 | `int joinTail` | The join's walk's queue (queue[]) end: its steps add to it. |
| 7487 | `int[] wallRank` | The arrival rank of the building on each plot (rankArrivals(): 0 for the first batch's, the box's place in the order placed, from 1, after it), Integer.MAX_VALUE for a plot with none. |
| 7490 | `int wallBatchBoxes` | The first batch's boxes still standing, the first of the placed arrays: what ranks 0; every box when the plan has no events (set by the events' pass, start() resets it). |
| 7493 | `final int[] cellOpenBox` | Each cell's boxes placed before it was opened in the events (-1: opened in the first batch's build, or never), and the same as arrival ranks once the boxes are placed in a row (cellBorn: 0 for a cell of the first batch). |
| 7589 | `int[] wallPend` | The ways found by the plan being made (complete() begins them afresh), and those kept clear of buildings in this make() (keepClear): ground() bars them. |
| 7590 | `int nWallPend` |  |
| 7591 | `final boolean[] keepClear` |  |
| 7594 | `int wallField` | The plots of buildings on a field's plots the ways of this make() crossed (wallRoute()), over all its plans. |
| 7599 | `int[] wMonth, wRec` | The input's journal copied once for this make. |
| 7600 | `int wN, wNext` |  |
| 7601 | `boolean probingWall` |  |
| 7602 | `int[] probeUndo` |  |
| 7603 | `int nProbe` |  |
| 7794 | `int partedOutCount` |  |
| 7797 | `int[] partedAt` | The join's parted pieces' first plots (scratchParted), listed so they are cleared one by one rather than the frame (0.7.94). |
| 7798 | `int nPartedAt` |  |
| 7842 | `int[] partSize` | markParted()'s pieces: each one's plots with a street code, and whether it touches an anchor. |
| 7843 | `boolean[] partOn` |  |
| 7975 | `int sN, sOpen, sAll` | surface()'s counts: the streets it surfaces, its one-sided seams, every street. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 301 | 7717 | **type** `public final class DistrictPlan` | One district's street plan: from its ground, the buildings and road plots the city map gives it and the city's highway and railway plots through it, the cells it opens and the layout of each, every street with its kin... |

### THE GEOMETRY (lines 303-339)

### a homes cell's layout (CL2) (lines 340-463)

### the inputs' codes (lines 464-493)

| line | len | member | says |
|---:|---:|---|---|
| 479 | 1 | `static boolean works(byte f)` | Whether a fixed code is a works' own ground (a yard's, an interchange's reserve): no building and no street on it. |

### a street plot's code (lines 494-561)

### the avenues (CL4) (lines 562-575)

### THE INPUTS (lines 576-823)

| line | len | member | says |
|---:|---:|---|---|
| 581 | 8 | **type** `public interface Hashes` | The hashes a plan is drawn with: the world's, or (PlanCheck's replay) the prototype's own. |
| 583 | 1 | `double cell(int ci, int cj)` _(in DistrictPlan.Hashes)_ | A cell's nudge on its distance from the hub. |
| 585 | 1 | `double dir(int ci, int cj)` _(in DistrictPlan.Hashes)_ | A cell's direction: under a half its long blocks run east-west. |
| 587 | 1 | `double deal(int type)` _(in DistrictPlan.Hashes)_ | A type's start in the first band's deal. |
| 591 | 98 | **type** `public static final class Input` | Everything a plan is drawn from: filled by CityMap.planInput(), or by hand in a harness. |
| 691 | 8 | `static Hashes worldHashes(long seed, long x0, long y0)` | The world's hashes for a district: its cells' by their place in the world, its types' by the district. |
| 701 | 3 | `static double unit(long h)` | A hash as a number in [0, 1). |
| 706 | 3 | `static double layoutHash(long seed, long cellX, long cellY, int salt)` | A hash in [0, 1) of the world's seed, a homes cell's place in the world (its north-west plot, cellX and cellY) and a salt: a pure function of the plan's inputs (CL2, a homes cell's layout). |
| 711 | 4 | `static byte layoutOf(long seed, long cellX, long cellY, boolean square)` | A homes cell's street layout (LAYOUT_TODAY, LAYOUT_DROPPED or LAYOUT_BRICK) from the world's seed and the cell's north-west plot in the world, by the shares TODAY_SHARE and DROPPED_SHARE: the same layout for the same ... |
| 717 | 3 | `static boolean crescentOf(long seed, long cellX, long cellY)` | Whether a long-block homes cell is, by its place, a crescent (CL4): its CL2 layout is not the comb and the crescent's hash is under CRESCENT_SHARE; how far the cell lies from the founding site (CRESCENT_FROM) and whet... |
| 722 | 3 | `static int crescentBulge(long seed, long cellX, long cellY)` | Which way a crescent bulges (+1 toward the cell's +u, -1 toward -u, u along its long streets), by the hash of its place. |
| 736 | 59 | **type** `static final class ArcShape` | A crescent's arc worked out in the cell's own axes (CL4) for one bulge, once: u along the long streets, v across them, plot (u, v) the square [u, u + 1] by [v, v + 1] in plots into the interior (the rings at v = -1 an... |
| 741 | 44 | `ArcShape(int s)` _(in DistrictPlan.ArcShape)_ |  |
| 787 | 7 | `double circleDistance(int u, int v)` _(in DistrictPlan.ArcShape)_ | The distance from the arc's circle to the closed square of plot (u, v): 0 where the circle crosses it. |
| 800 | 3 | `static ArcShape arc(int bulge)` | The crescent shape of a bulge (+1 or -1). |
| 813 | 10 | `static boolean along(byte[] fixed, int p, boolean horizontal)` | Whether a highway or railway plot p runs along a street through it going east-west (horizontal) or north-south, rather than across it. |

### THE PLAN (lines 824-1295)

| line | len | member | says |
|---:|---:|---|---|
| 929 | 48 | **type** `public static final class Curve` | A curve the painter draws smooth (batch CL4, slice C; CURVES in the class javadoc): a crescent's arc or a street along a cut, with the plots it is laid on and the ground its band reaches. |
| 942 | 11 | `Curve(byte kind, double[] geom, double radius, int[] path, int[] band, int x0, int y0, boolean across, byte bulge)` _(in DistrictPlan.Curve)_ |  |
| 955 | 3 | `private int crescentPlot(int u, int v)` _(in DistrictPlan.Curve)_ | The frame plot of a crescent's cell-axes plot (u, v). |
| 960 | 7 | `public int[] plots()` _(in DistrictPlan.Curve)_ | The plots the curve is drawn over, as frame indices: a shore curve's path in order (its first plot the dead end's, its last the street it meets); a crescent's staircase by row from its ring at v = -1 to its ring at v ... |
| 969 | 7 | `public int[] band()` _(in DistrictPlan.Curve)_ | The plots its band reaches that are not its own, as frame indices, sorted for a shore curve and by row for a crescent: open ground no building stands on - a street of the cell's own may be among them, and a plot of wa... |
| 1042 | 1 | `private DistrictPlan()` |  |
| 1045 | 3 | `public boolean isStreet(int p)` | Whether frame plot p is a street of any kind (beneath a highway included). |
| 1050 | 3 | `public int kindAt(int p)` | A plot's street kind (NONE to UNDER). |
| 1055 | 4 | `public double widthAt(int p)` | A plot's surface in plots of its right of way: 0, HALF or FULL. |
| 1061 | 3 | `public int roleAt(int p)` | A plot's role (ROLE_STREET to ROLE_JOIN), 0 for none. |
| 1066 | 5 | `public int overflowCount()` | The buildings it could not place. |
| 1084 | 38 | `public static DistrictPlan make(Input in)` | The plan of a district (spec 2.9): the first plan with long blocks; the surface it leaves over squares the homes cells nearest the hub and then makes boulevards of the arterials nearest it - the prototype's plan_ladde... |
| 1144 | 18 | `private static DistrictPlan ladder(Builder b)` | The ladder (make()) on builder b, started on its input. |
| 1164 | 41 | `private static DistrictPlan ladderOn(Builder b)` | The ladder proper: the plan at the first step, then the steps its surplus pays for. |
| 1207 | 3 | `static void forgetFullLines()` | The layouts full estate cells were found to take, forgotten (ESTATE LINES' FULL_LINES): for PlanCheck, which shows a plan is the same worked out afresh. |
| 1212 | 6 | `static int[] chain(int k, boolean squares)` | The steps after step k of a chain of the ladder, by what each halves: the boulevards (3 to 1, as make() halves them) or, with none, the squares. |
| 1232 | 24 | **type** `static final class Turn` | A build's state where a later step of the ladder turns from it (THE LADDER'S TURNS, 0.7.89): every array and count a build changes, as they stood just before it opened a cell - the cell a boulevard's step after it wou... |
| 1258 | 5 | `static int[] copyInto(int[] src, int n, int[] dst)` | src's first n into dst, a new array where dst is null or shorter (KEPT): dst, or the array made. |
| 1264 | 5 | `static byte[] copyInto(byte[] src, byte[] dst)` |  |
| 1270 | 5 | `static boolean[] copyInto(boolean[] src, boolean[] dst)` |  |
| 1276 | 5 | `static long[] copyInto(long[] src, long[] dst)` |  |
| 1283 | 5 | `static int[][] copyRows(int[][] rows, int[][] dst)` | Each row of rows into dst's (rows all made: a cell's free, reach or touch rows). |
| 1290 | 5 | `static int[][] copyLists(int[][] lists, int[] counts, int[][] dst)` | Each cell's list of shapes, its first counts[c] of them, into dst's (a list with none left as it is: a build makes it afresh before it adds one). |

### THE GROUND KEPT: its switches (batch UP5; Builder.groundNear()) (lines 1296-1321)

### THE BUILDER: ONE PLAN AT A LADDER'S STEP (lines 1322-8017)

| line | len | member | says |
|---:|---:|---|---|
| 1326 | 6691 | **type** `private static final class Builder` |  |
| 1409 | 3 | `void rescan(int c)` _(in DistrictPlan.Builder)_ | Cell c's rows to be scanned from the top again (SCAN): its room grew, or its reach moved. |
| 1425 | 7 | `void forgetFails(int c)` _(in DistrictPlan.Builder)_ | What cell c was known not to hold, forgotten: its reach grew or its streets were taken up. |
| 1451 | 1 | `Builder()` _(in DistrictPlan.Builder)_ | A builder, its arrays made: start() sets it on a plan's input. |
| 1454 | 5 | `boolean worn()` _(in DistrictPlan.Builder)_ | Whether a count it stamps with has grown so far it could come round (KEPT): replaced by a new builder before the next plan. |
| 1464 | 30 | `void start(Input in)` _(in DistrictPlan.Builder)_ | The plan of input `in` begun on this builder (KEPT): every array its plan reads of the ground filled afresh - what the constructor did until 0.7.93. |
| 1504 | 32 | `void ground()` _(in DistrictPlan.Builder)_ | THE GROUND, A ROW AT A TIME (0.7.94, batch RD7): dry, barred, the highways' and the parted streets' plots as bits a row, and the plots of the city's runs; then H5's verges from the highways' bits (VERGES), the fresh w... |
| 1542 | 4 | `boolean roomAt(int p)` _(in DistrictPlan.Builder)_ | Whether plot p counts as its cell's room (growthOrder()'s rule). |
| 1548 | 17 | `void roomCounts()` _(in DistrictPlan.Builder)_ | Every cell's room and foothill counted afresh, and the plots that count noted (roomy). |
| 1609 | 9 | `void noteTouch(int p)` _(in DistrictPlan.Builder)_ | Plot p, whose kind of fixed ground the records of this pass are about to change, noted with the kind it has now. |
| 1620 | 10 | `void addDirty(int p)` _(in DistrictPlan.Builder)_ | Plot p added to the pass's plots to be worked again, once. |
| 1632 | 4 | `void addAround(int p)` _(in DistrictPlan.Builder)_ | The plot p and every plot of the three by three about it that lies in the frame, to be worked again. |
| 1638 | 5 | `int freshBits(int p)` _(in DistrictPlan.Builder)_ | The lay-code bits fresh water's runs give plot p (freshRow(), columnRun()): from the run lengths hRun and vRun ground() left, which stand for the plan; none for a prototype's. |
| 1649 | 132 | `void groundKept(int nGrown)` _(in DistrictPlan.Builder)_ | The ground after the plots noted by noteTouch() had their kind of fixed ground changed (fx now holds the new) and the `nGrown` plots of grown[] were added to owns: ground() for the plots they move, as THE GROUND KEPT ... |
| 1783 | 12 | `int mergeInto(int[] list, int n, int[] adds, int nAdd, boolean hw)` _(in DistrictPlan.Builder)_ | list[0 .. |
| 1800 | 26 | `void verifyWhole()` _(in DistrictPlan.Builder)_ | verifyGround's check: every array ground() writes, copied, the whole ground worked out, and the entries that differ counted in groundDiffers - the limited pass left what the whole would have, or not. |
| 1827 | 1 | `static long differ(boolean[] a, boolean[] b)` _(in DistrictPlan.Builder)_ |  |
| 1828 | 1 | `static long differ(byte[] a, byte[] b)` _(in DistrictPlan.Builder)_ |  |
| 1829 | 1 | `static long differ(short[] a, short[] b)` _(in DistrictPlan.Builder)_ |  |
| 1830 | 1 | `static long differ(int[] a, int[] b)` _(in DistrictPlan.Builder)_ |  |
| 1831 | 1 | `static long differ(long[] a, long[] b)` _(in DistrictPlan.Builder)_ |  |
| 1834 | 21 | `void finish()` _(in DistrictPlan.Builder)_ | The plan made: what it held of its input let go (KEPT). |
| 1931 | 5 | `void spendInput()` _(in DistrictPlan.Builder)_ | The road spent is the input's. |
| 1938 | 3 | `static double dealHash(long seed, long x0, long y0, int month)` _(in DistrictPlan.Builder)_ | A hash in [0, 1) of the world's seed, the district's place and the month, for the start of a month's deal (the same for the same inputs on any machine). |
| 1943 | 18 | `int newInst(int t, int month, boolean carried, boolean batch)` _(in DistrictPlan.Builder)_ | A new instance (the first batch's when `batch`); its id. |
| 1963 | 5 | `void push(int t, int id)` _(in DistrictPlan.Builder)_ | Instance id of an own building of type t standing now, on the type's stack. |
| 1970 | 3 | `int pop(int t)` _(in DistrictPlan.Builder)_ | The newest live instance of type t, taken off its stack; -1 for none. |
| 1975 | 14 | `void addEvent(int id, boolean gone, double road, int month)` _(in DistrictPlan.Builder)_ | An event: instance id coming or (gone) leaving, at `month`, whose road is `road`. |
| 1991 | 4 | `double roadTotal(long[] road)` _(in DistrictPlan.Builder)_ | The road of a month, all kinds: the log's gravel and paved, and its highway to the input's own. |
| 1997 | 3 | `boolean placeable(int t)` _(in DistrictPlan.Builder)_ | Whether type t is one the plan places: a drawn type of the table (not a road, a railway line or a building at sea). |
| 2006 | 17 | `void deal(int month, int k, double road)` _(in DistrictPlan.Builder)_ | The month's arrivals dealt (the tally in want[] of the types in dealTypes[0 .. |
| 2029 | 144 | `void readLog()` _(in DistrictPlan.Builder)_ | The log read (batch CL3; see the section's note): the instances and events, the first batch's counts (bcount) and road, whether the plan goes on past the first batch (goesOn). |
| 2178 | 17 | `void mapBatch()` _(in DistrictPlan.Builder)_ | Each band's index to the instance it is, for the first batch: the type's first-batch instances in the order made, taken in turn by the band's buildings of the type (bands() makes them in an order of its own). |
| 2209 | 18 | `int[] firstBatchLog(boolean mark)` _(in DistrictPlan.Builder)_ | The buildings left out of the first batch as {month, type} pairs, by month and then in the order they were left out: each its instance's month (the first batch's record's, a carried one's pair's), 0 for a plan with no... |
| 2229 | 7 | `void beginOverflow()` _(in DistrictPlan.Builder)_ | The overflow log begun from the first batch's, for the events to add to (buildArrivals()). |
| 2238 | 6 | `int appendOverflow(int month, int code)` _(in DistrictPlan.Builder)_ | A pair appended to the overflow log; its place in the list. |
| 2246 | 4 | `int[] overflowLog()` _(in DistrictPlan.Builder)_ | What the district sends on as {month, code} pairs (DistrictPlan.overflowLog); null for none. |
| 2252 | 15 | `int streetPlotsLaid()` _(in DistrictPlan.Builder)_ | The street plots laid so far that this district surfaces (the seams it does not are the other district's). |
| 2269 | 7 | `boolean nearMine(int c)` _(in DistrictPlan.Builder)_ | Whether cell c, or any of the eight about it, holds a mine, a site or a site-bound building the plan placed. |
| 2278 | 9 | `int homesCell(DistrictPlan out)` _(in DistrictPlan.Builder)_ | The cell a homes cell opens in (HOMES KEEP OFF MINES): the first closed cell from bNext in the order that is not near a mine, and with none, the first closed one - taken off the order; -1 when no closed cell is left. |
| 2289 | 3 | `static int cellOfPlot(int x, int y)` _(in DistrictPlan.Builder)_ | Cell of plot (x, y) of the frame, or -1 off the cells' interiors and rings (the column and row 0). |
| 2294 | 14 | `void markMines()` _(in DistrictPlan.Builder)_ | The cells that hold a mine or a site, from the input and the first batch's site-bound buildings (mineAt). |
| 2310 | 10 | `void vacate(int k)` _(in DistrictPlan.Builder)_ | Placed box k taken away: its plots free again, its cell's free rows given back and what it was known not to hold forgotten. |
| 2322 | 15 | `void leave(int id, int month)` _(in DistrictPlan.Builder)_ | Instance id leaving at `month`: its box freed, or it taken off the list of those without a place - and, if the overflow log has a pair for it, the departure appended there (the next district's carry), the pair itself ... |
| 2347 | 33 | `void placeInst(int id, int overMonth)` _(in DistrictPlan.Builder)_ | Instance id, its band slot (iG, iI) set, placed as an arrival at the first place it fits in its band's cells (a cell opened in the growth order when none holds it); with no place it goes on to the next district, its p... |
| 2382 | 6 | `void growPlaced()` _(in DistrictPlan.Builder)_ | The placed arrays (and the gone flags, while the events are placed) given room for more boxes. |
| 2395 | 137 | `DistrictPlan buildArrivals(int nSquare, int nBlvd)` _(in DistrictPlan.Builder)_ | The plan with its events placed (batch CL3): the first batch at the ladder's step (nSquare, nBlvd), built again but not finished, then each event in its order - a building at the first place it fits in its band's cell... |
| 2555 | 10 | `int startMonth()` _(in DistrictPlan.Builder)_ | The month the first batch stands on, the one the plan's ground is dated from (THE GROUND BOUGHT, THE RUNS DATED): its last record's; with no first batch, the month before the first event (never before month 0, whose g... |
| 2567 | 15 | `void groundAtStart()` _(in DistrictPlan.Builder)_ | owns filled for a new plan (start()): the input's owned ground, less the plots bought after the month the first batch stands on, which the events add; dueMonth set. |
| 2590 | 3 | `void growGround(int month)` _(in DistrictPlan.Builder)_ | The plan's ground grown to the month an arrival comes in (Integer.MAX_VALUE: to all of Input.owned and every record of Input.fixedLog): the plots bought before it added and the records of its month and the months befo... |
| 2595 | 118 | `void growGround(int month, boolean withLand)` _(in DistrictPlan.Builder)_ | growGround(), the land bought left out when `withLand` is false: the runs and sites alone, with wall records enabled only by the end-of-month phase. |
| 2737 | 4 | `void rsvNote(int p)` _(in DistrictPlan.Builder)_ | Plot p just made a reserve's: listed. |
| 2743 | 17 | `void streetsOffReserve()` _(in DistrictPlan.Builder)_ | The avenue plots on the reserve plots just laid taken up: each given back to the avenue's counts, decided not laid and counted not laid at a reserve; the street the avenue made of it (avOwn) no street, no room. |
| 2785 | 85 | `boolean[] cellsOnGrown(int n)` _(in DistrictPlan.Builder)_ | THE STREETS ON GROUND BOUGHT (FX9, on FX6's THE GROUND BOUGHT): each open cell whose box - interior and ring lines - holds one of the `n` plots just bought (grown[]) has its own ring and streets laid on them, the layo... |
| 2879 | 28 | `int pruneApart()` _(in DistrictPlan.Builder)_ | NO STREET APART ON GROUND BOUGHT (FX9): of the plots cellsOnGrown() laid (the ring and streets and the joins along the cut), those not in the district's main network - the piece that holds the most streets standing be... |
| 2922 | 41 | `int floorBought()` _(in DistrictPlan.Builder)_ | THE + FLOOR ON GROUND BOUGHT (FB5, 2026-11-17; PX1). |
| 2975 | 25 | `boolean keepsJoined(int c, int now)` _(in DistrictPlan.Builder)_ | Whether street plot c can be taken up without parting any street: the streets beside it stay one piece without it, and that piece holds a street that stood before this call (laidMark != now). |
| 3002 | 4 | `static int stepOf(int p, int d)` _(in DistrictPlan.Builder)_ | The plot a step from p in direction d (TilePainter.DX, DY), or -1 past the frame. |
| 3008 | 6 | `boolean plusAt(int p)` _(in DistrictPlan.Builder)_ | Whether plot p is a + junction as PlanCheck and MapCheck 8 count one: a street with streets on its four sides and none on its corners, off the frame's edge. |
| 3016 | 6 | `boolean teeAt(int p)` _(in DistrictPlan.Builder)_ | Whether plot p is a T junction: a street with streets on three of its four sides and none on its corners, off the frame's edge. |
| 3024 | 3 | `boolean road(int p)` _(in DistrictPlan.Builder)_ | A street plot, beneath a highway included. |
| 3034 | 13 | `boolean plusBreaks(int p)` _(in DistrictPlan.Builder)_ | Whether the + at p breaks the plan's rules: inside an estate cell's interior (ESTATE LINES), or another junction fewer than LATTICE plots from it along a street - a +, the + floor (spec 2.4), or a T, which a street la... |
| 3083 | 14 | `void sitesAtStart()` _(in DistrictPlan.Builder)_ |  |
| 3105 | 14 | `void fixedAtStart()` _(in DistrictPlan.Builder)_ | fx set for a new plan (start()): Input.fixed less the records dated later than the month the first batch stands on, undone latest first; fxNext the first record growGround() lays. |
| 3126 | 8 | `void runsLaid(boolean[] roomed, boolean[] refree)` _(in DistrictPlan.Builder)_ | The room the records just laid (growGround()) made and took, once ground() has worked the runs' ground out again: where a plot's room changed (occStart: barred or free again, a verge counted) a plot nothing stands on ... |
| 3136 | 12 | `void runsLaidAt(int p, byte occBefore, boolean fieldBefore, boolean[] roomed, boolean[] refree)` _(in DistrictPlan.Builder)_ | runsLaid() for plot p, whose occStart and fieldOk were `occBefore` and `fieldBefore` before the records were laid. |
| 3183 | 12 | `void markRunHits(int m)` _(in DistrictPlan.Builder)_ | Marks the plots the records of month m put a run on, and the ring of plots about a highway's (runHit). |
| 3196 | 6 | `void markRun(int p)` _(in DistrictPlan.Builder)_ |  |
| 3204 | 4 | `boolean boxHit(int k)` _(in DistrictPlan.Builder)_ | Whether placed box k has a plot marked by markRunHits(). |
| 3223 | 39 | `void moveOff(int month)` _(in DistrictPlan.Builder)_ | The boxes the records just laid (month `month`) lie across or beside, taken away and placed again as arrivals of the same instances, in the order they were placed: the cell each stood in first (movePrefer), then as an... |
| 3264 | 4 | `boolean onMined(int k)` _(in DistrictPlan.Builder)_ | Whether placed box k has a plot of a mine's or a well's ground. |
| 3271 | 45 | `int[] growthOrder()` _(in DistrictPlan.Builder)_ |  |
| 3318 | 5 | `static boolean nearer(double[] dist, int a, int b)` _(in DistrictPlan.Builder)_ | Whether cell a comes before cell b in the growth order: nearer the hub (with its nudge), then the west column, then the north row. |
| 3326 | 4 | `static int bandOf(BuildingVisual.Type t)` _(in DistrictPlan.Builder)_ |  |
| 3353 | 7 | `static int campusFirst(BuildingVisual.Type[] types, int a, int b)` _(in DistrictPlan.Builder)_ | The order of two types in a band: a refinery unit before anything else, then (0.8.0) each works group in turn, else none (0). |
| 3361 | 84 | `void bands()` _(in DistrictPlan.Builder)_ |  |
| 3455 | 4 | `DistrictPlan build(int nSquare, int nBlvd, int limit, Turn from, int[] turnAt, boolean byHomes, Turn[] turns)` _(in DistrictPlan.Builder)_ | A plan at a ladder's step: nSquare homes cells squared, nBlvd boulevards; null as soon as more than `limit` buildings have no place. |
| 3465 | 101 | `DistrictPlan place(int nSquare, int nBlvd, int limit, Turn from, int[] turnAt, boolean byHomes, Turn[] turns)` _(in DistrictPlan.Builder)_ | build()'s placing (CL3: split from its finish, complete(), so the order of arrival can place its events on the state it leaves): the plan so far with every building of the first batch placed, or null as soon as more t... |
| 3572 | 36 | `DistrictPlan complete(DistrictPlan out, int nSquare, int nBlvd)` _(in DistrictPlan.Builder)_ | build()'s finish (CL3: split from its placing, place()): the plan returned with the buildings placed (the first bPlaced of the placed arrays), those left out counted by type and as {month, type} pairs, the streets joi... |
| 3610 | 8 | `DistrictPlan let(DistrictPlan p)` _(in DistrictPlan.Builder)_ | A build's plan returned, what the build held let go (its turns, its plan so far). |
| 3637 | 131 | `boolean placeOne(int g, int i, boolean looked)` _(in DistrictPlan.Builder)_ | Building i of band g placed (`looked`: gone on with from a turn, its look over its band's cells made before it): whether the build is to stop, more than bLimit left out. |
| 3777 | 5 | `int campusNext(DistrictPlan out, int group)` _(in DistrictPlan.Builder)_ | The campus's next cell (THE CAMPUS): the index in the order, from the next to open on, of the first closed cell touching (eight ways: a side or a corner) a cell a refinery unit already stands in - since 0.8.0 a unit o... |
| 3784 | 18 | `boolean campusStands(int group)` _(in DistrictPlan.Builder)_ | Whether a unit of a group stands yet (the refinery's, or since 0.8.0 a works group's), the cells they stand in marked in campusCells - read on from the last look while the same group's and nothing placed was undone (c... |
| 3808 | 10 | `boolean nearCampus(int c)` _(in DistrictPlan.Builder)_ | Whether cell c is one of campusCells or touches one, eight ways (a side or a corner). |
| 3823 | 70 | `Turn turn(DistrictPlan out, int g, int i, int kNext, int opened, int homes, int placed, boolean exhausted, int[] mine, int nMin...` _(in DistrictPlan.Builder)_ | This build's state as it stands, at building i of band g with the cell order[kNext] about to open (THE LADDER'S TURNS). |
| 3895 | 63 | `void resume(Turn t, DistrictPlan out)` _(in DistrictPlan.Builder)_ | This build put back as turn t stood, out its plan so far; what is stamped (walks, SCAN, the touch rows by width) worked out afresh. |
| 3963 | 7 | `Turn nextTurn()` _(in DistrictPlan.Builder)_ |  |
| 3972 | 3 | `void freeTurns()` _(in DistrictPlan.Builder)_ | Every turn free again: a new chain of the ladder begins (the last chain's are done with). |
| 3977 | 5 | `void setStr(int p, boolean on)` _(in DistrictPlan.Builder)_ | A street laid on plot p, or taken up: the plot and its bit. |
| 3984 | 10 | `long window(int y, int wx, int n)` _(in DistrictPlan.Builder)_ | The street bits of row y from plot wx, n of them (n < 64), bit b for plot wx + b; none past the frame. |
| 3996 | 9 | `void put(int c, int x, int y, int w, int h)` _(in DistrictPlan.Builder)_ | A building on box (x, y, w, h) of cell c: its plots taken, the cell's free rows with them. |
| 4009 | 84 | `void openCell(DistrictPlan out, int c, byte kind, int rank, boolean square, boolean bl, int w, int h)` _(in DistrictPlan.Builder)_ | Cell c opened as `kind` at its rank, squared or a boulevard as the ladder's step asks: its ring and its streets laid - a homes cell's by the layout its place hashes to (a homes cell's layout, CL2), an estate cell's si... |
| 4095 | 13 | `void layRing(int x0, int y0, int x1, int y1, boolean bl)` _(in DistrictPlan.Builder)_ | A cell's arterials laid: the ring of plots round its interior (box x0 - 1 to x1, y0 - 1 to y1), two deep on a boulevard (openCell(); cellsOnGrown() lays it again on ground bought). |
| 4115 | 30 | `void layLayout(int c, int x0, int y0, byte kind, boolean square, boolean across, byte layout, ArcShape crescent, int lines, byt...` _(in DistrictPlan.Builder)_ | Cell c's streets laid by what its opening chose (interior from (x0, y0)): a crescent by its arc, a homes cell or a square by its layout (CL2), the comb or the whole square for LAYOUT_TODAY, an estate cell by its `line... |
| 4193 | 48 | `void avSetup()` _(in DistrictPlan.Builder)_ | The arms' staircase plots and outer plots in the frame, worked out from the founding site (start()): a pure function of the input. |
| 4248 | 19 | `boolean frontage()` _(in DistrictPlan.Builder)_ | FRONTAGE AVENUES (FA1): a diagonal staircase already in fx supplies two further avenue arms. |
| 4269 | 5 | `boolean highwayStep(int x, int y, int dy)` _(in DistrictPlan.Builder)_ | Whether (x,y), its horizontal corner and the next diagonal plot form a highway step, on current ground. |
| 4276 | 40 | `boolean frontageArm(int code, long line, int fromX, int toX)` _(in DistrictPlan.Builder)_ | Adds or extends one frontage arm; an open cell's standing buildings and curved bands keep their plots. |
| 4318 | 11 | `void frontageWet(int a)` _(in DistrictPlan.Builder)_ | The same bridge-length law as the founding arms, over the frontage extent currently known. |
| 4331 | 22 | `void frontageLate()` _(in DistrictPlan.Builder)_ | Existing cells keep their grid: later frontage takes only free plots, without flooring their old streets. |
| 4355 | 6 | `void frontageKeepGrid()` _(in DistrictPlan.Builder)_ | A new cell may floor its new feet, while the neighbouring cells keep the grid they already had. |
| 4366 | 9 | `void frontageSnapshot()` _(in DistrictPlan.Builder)_ | Street and avenue state before the current pass, for taking back its new band at a protected crossing. |
| 4381 | 16 | `boolean frontageTails()` _(in DistrictPlan.Builder)_ | Stops at unavailable plots leave no new dangling street: trim only this pass's new tips, never old grid. |
| 4409 | 50 | `boolean frontageEnds()` _(in DistrictPlan.Builder)_ | (RR1) NO FRONTAGE PAST ITS LAST CROSSING: a frontage arm's extent runs LATTICE steps past its highway's diagonal (frontageArm()), so where the highway turns the arm's run ended wherever its extent did - a stair step p... |
| 4461 | 18 | `boolean frontageEndsLeave(int[] path, int from, int to)` _(in DistrictPlan.Builder)_ | Whether taking up path[from..to) (frontageEnds()) leaves every street beside those plots, off the frame's edge, two streets beside it. |
| 4480 | 4 | `static boolean frontageEndsIn(int[] path, int from, int to, int p)` _(in DistrictPlan.Builder)_ |  |
| 4486 | 9 | `void frontageTakeUp(int p)` _(in DistrictPlan.Builder)_ | Gives back one new frontage plot exactly as it stood before the pass, retaining every existing street. |
| 4501 | 20 | `void frontageStops()` _(in DistrictPlan.Builder)_ | A frontage arriving in an open cell cannot floor its old grid. |
| 4523 | 13 | `boolean frontageStopAt(int[] arm, int j)` _(in DistrictPlan.Builder)_ | Stops the new band at step j's feet; an older band is retained and the other crossing is stopped instead. |
| 4538 | 4 | `int wetRun(int run)` _(in DistrictPlan.Builder)_ | A run of `run` bridgeable (fresh or shallow) staircase plots (avRun) ended: all of them barred to the avenue when it is longer than the bridge (AVENUE_BRIDGE_STEPS, two plots a step). |
| 4544 | 14 | `int avPlots(int a, int bx0, int by0, int bx1, int by1)` _(in DistrictPlan.Builder)_ | Arm a's staircase plots, corner before step, inside the box (inclusive, within the frame), in the order of the path: into avBuf, avBufK (the step) and avBufC (a corner). |
| 4560 | 8 | `boolean avAny(int bx0, int by0, int bx1, int by1)` _(in DistrictPlan.Builder)_ | Whether any arm has a staircase plot inside the box (inclusive): the cell's interior, for a homes cell to keep the comb and an estate cell to keep its streets. |
| 4570 | 8 | `int avKind(int p)` _(in DistrictPlan.Builder)_ | What an avenue makes of staircase plot p, by the ground the plan has now (owns): AVK_OFF to AVK_STREET. |
| 4588 | 47 | `boolean layAvenues(int x0, int y0, int x1, int y1, boolean opening)` _(in DistrictPlan.Builder)_ | Cell c's avenues laid as it opens: every staircase plot of every arm inside its box - the interior and the four ring lines - that has not been decided, as a street of the role ROLE_ARTERIAL (art, so the surface takes ... |
| 4637 | 7 | `void avUnlay(int p)` _(in DistrictPlan.Builder)_ | Staircase plot p taken up again (a stray piece of avenue, prune()): its counts given back, and it is decided not laid. |
| 4646 | 5 | `boolean avRing(int a, int m)` _(in DistrictPlan.Builder)_ | Whether step m of arm a is a junction of the ring, by geometry alone: its column or its row is a cell's arterial line (a multiple of CELL in the frame, as every district's are). |
| 4653 | 5 | `boolean avFloorFoot(int a, int p, int foot)` _(in DistrictPlan.Builder)_ | A new frontage may floor a ring's foot too: its two ring crossings need not share a lattice step. |
| 4660 | 5 | `boolean avKeptHas(int a, int m)` _(in DistrictPlan.Builder)_ | Whether a cell-street junction at step m of arm a was kept. |
| 4673 | 16 | `int avFoot(int a, int j, int f, int bx0, int by0, int bx1, int by1)` _(in DistrictPlan.Builder)_ | The FOOT f (0 to 3) of arm a's junction at step j, inside the box, when it is a street plot of the avenue's neighbourhood that belongs to a street whose line runs through S_j: 0 beyond the corner C_j in its column, 1 ... |
| 4703 | 56 | `void avOnGrown(int n, boolean[] laidIn)` _(in DistrictPlan.Builder)_ | THE AVENUES ON GROUND BOUGHT (CL4 with FX6's THE GROUND BOUGHT): the open cells whose box the ground just grew into (growGround(), the `n` plots in grown[]) lay the staircase plots of it they could not lay when they o... |
| 4766 | 4 | `void avBegin()` _(in DistrictPlan.Builder)_ | A laying of avenues begun: what it makes streets of is marked anew (avNow). |
| 4780 | 40 | `boolean avAlone()` _(in DistrictPlan.Builder)_ | NO AVENUE ALONE (CL4): each piece of the plots made avenue since avBegin() that touches no other street - no plot of a ring, a cell's street or an avenue laid before, and not the frame's edge, where the next district'... |
| 4827 | 73 | `void avFloor(int bx0, int by0, int bx1, int by1)` _(in DistrictPlan.Builder)_ | THE + FLOOR ALONG AN AVENUE, for the staircase plots just laid in the box: of each arm's junctions with a cell's street (ROLE_STREET) there, in order outward from the origin, those that keep every other junction kept ... |
| 4902 | 14 | `void avOutput(DistrictPlan out)` _(in DistrictPlan.Builder)_ | The plan's avenue marks and counts, from this build's state (complete()). |
| 4946 | 7 | `void cvReset()` _(in DistrictPlan.Builder)_ | This build's curves forgotten (a new build, or a ladder's turn put back). |
| 4955 | 7 | `boolean cvKeepPlot(int p)` _(in DistrictPlan.Builder)_ | Plot p kept free of buildings. |
| 4964 | 4 | `boolean crescentFar(int ci, int cj)` _(in DistrictPlan.Builder)_ | Whether the middle of cell (ci, cj) lies CRESCENT_FROM cells or more from the founding site, in a straight line (Euclidean; the cell's tile is CELL plots a side). |
| 4970 | 11 | `boolean arcWhole(int x0, int y0, boolean across, ArcShape arc)` _(in DistrictPlan.Builder)_ | Whether the ground lays the arc whole: every plot of its staircase a street (lineKind) or, at either end, the ring's own arterial plot the ground lays. |
| 4983 | 8 | `void crescentLayout(int x0, int y0, boolean across, ArcShape arc, byte st)` _(in DistrictPlan.Builder)_ | A crescent cell's streets: the comb's three long streets whole, and in place of its cross street the arc's staircase (the ring plots at its ends are the ring's own). |
| 4997 | 5 | `void cvRecord(int x0, int y0, ArcShape arc, boolean across)` _(in DistrictPlan.Builder)_ | The curves of the cell just opened recorded (interior from (x0, y0)): its crescent's, if it is one (`arc`), and each join shore() laid that is still laid - and the ground their bands reach in its interior, not a stree... |
| 5004 | 4 | `boolean cvKeepable(int p, int x0, int y0)` _(in DistrictPlan.Builder)_ | Whether plot p is buildable ground in the curve's cell, owned or not yet. |
| 5010 | 20 | `void recordCrescent(int x0, int y0, boolean across, ArcShape arc)` _(in DistrictPlan.Builder)_ | The crescent's arc recorded, if all its plots are streets still, and its band's ground kept free. |
| 5032 | 22 | `void recordShore(int[] path, int x0, int y0)` _(in DistrictPlan.Builder)_ | A street along a cut recorded (the join's plots in order, the dead end's first, the street it meets last), if all its plots are streets still: its line, the plots its band reaches that are not its own, and those kept ... |
| 5055 | 4 | `void cvAdd(Curve cv)` _(in DistrictPlan.Builder)_ |  |
| 5061 | 18 | `void cvOutput(DistrictPlan out)` _(in DistrictPlan.Builder)_ | The plan's curves and counts from this build's state (complete()): the curves whose plots are all still streets (a merge may have taken a street along a cut up), and the crescents the cells hold. |
| 5102 | 7 | `boolean crossed(int x0, int y0)` _(in DistrictPlan.Builder)_ | Whether a highway, railway, yard or reserve (the runs' ground the plan has now, fx) has a plot in the cell whose interior starts at (x0, y0), its ring included: such a cell keeps the comb, which crosses them as it alw... |
| 5111 | 3 | `double cellHash(long cellX, long cellY, int salt)` _(in DistrictPlan.Builder)_ | A hash for the homes cell whose north-west plot in the world is (cellX, cellY): layoutHash on this plan's seed. |
| 5116 | 7 | `void layStretch(int x0, int y0, boolean across, boolean alongLong, int line, int from, int to, byte st)` _(in DistrictPlan.Builder)_ | Street plots from..to of the cell's line `line`, along its long streets (alongLong) or across them, in the cell's own axes, laid in the map's. |
| 5125 | 6 | `static void mark(long[] g, boolean alongLong, int line, int from, int to)` _(in DistrictPlan.Builder)_ | The same plots marked in g, a bit row a line of the cell and its ring (bit u + 1 of row v + 1). |
| 5133 | 9 | `static long[] ringMarks()` _(in DistrictPlan.Builder)_ | A cell's marks with its ring on every side. |
| 5144 | 17 | `static int uncovered(long[] g)` _(in DistrictPlan.Builder)_ | How many plots of the cell's interior lie more than REACH from every marked plot, across corners. |
| 5170 | 55 | `void homesLayout(int x0, int y0, boolean across, byte layout, long cellX, long cellY, byte st)` _(in DistrictPlan.Builder)_ | The streets of a long-block homes cell of the layout LAYOUT_DROPPED or LAYOUT_BRICK, in place of the comb. |
| 5231 | 45 | `static long settle(long e)` _(in DistrictPlan.Builder)_ | The 24 pieces of a squared cell's three long streets and three cross streets (bit 4j + k the kth of the jth long street, bit 12 + 4i + k of the ith cross street) left once every junction with one street is taken out, ... |
| 5278 | 3 | `static int node(long e, int i, int j)` _(in DistrictPlan.Builder)_ | The streets that meet junction (i, j) of a squared cell, of the pieces e. |
| 5290 | 32 | `void squareLayout(int x0, int y0, boolean across, byte layout, long cellX, long cellY, byte st)` _(in DistrictPlan.Builder)_ | The streets of a squared cell (a boulevard's interior too) of the layout LAYOUT_DROPPED or LAYOUT_BRICK, in place of the whole square. |
| 5335 | 5 | `static int sizedLines(int depth)` _(in DistrictPlan.Builder)_ | The lines strips sized to two rows of a building `depth` plots deep back to back would put streets on (ESTATE LINES): a strip of max(2 x depth, STRIP_LEAST) plots from the arterial, a street, the next, while a street'... |
| 5348 | 7 | **type** `static final class LinesKey` _(in DistrictPlan.Builder)_ | What estateLines() reads of a cell that is not full, as a key. |
| 5351 | 1 | `LinesKey(long[] v)` _(in DistrictPlan.Builder.LinesKey)_ |  |
| 5352 | 1 | `public int hashCode()` _(in DistrictPlan.Builder.LinesKey)_ |  |
| 5353 | 1 | `public boolean equals(Object o)` _(in DistrictPlan.Builder.LinesKey)_ |  |
| 5372 | 54 | `int estateLines(int c, boolean across, boolean bl, int w, int h)` _(in DistrictPlan.Builder)_ | ESTATE LINES: which lines of cell c's interior its streets take - and FLIP when they run the other way from `across` - for the w x h building it opens for, its ring laid: of the prototype's spine (MIDDLE) and the stri... |
| 5428 | 3 | `boolean streetAt(int x, int y)` _(in DistrictPlan.Builder)_ | Whether plot (x, y) is a street now (not beneath a highway): what estateLines() reads a ring whole by. |
| 5433 | 6 | `int lineKind(int x, int y, boolean horizontal)` _(in DistrictPlan.Builder)_ | What lay() would make of plot (x, y) on a cell's street running east-west (horizontal) or north-south, laying nothing: 0 refused, 1 a street, 2 a street beneath a highway (layPlot()'s rules, the game's). |
| 5465 | 70 | `int holds(int x0, int y0, boolean across, int lines, int w, int h)` _(in DistrictPlan.Builder)_ | How many w x h boxes cell c (its interior from x0, y0) holds with its streets on `lines`, running north-south when `across`: its free ground (linesFree) less the streets, its touch and reach from the streets about it ... |
| 5543 | 14 | `boolean lay(int x, int y, boolean horizontal, boolean arterial, byte r)` _(in DistrictPlan.Builder)_ | A street plot at (x, y) of a line running east-west (horizontal) or north-south: owned, not the sea - the prototype's _street - and, with the spec's rules, not a mine's site, fresh water only as a bridge no wider than... |
| 5558 | 17 | `boolean layPlot(int x, int y, boolean horizontal, boolean arterial, byte r)` _(in DistrictPlan.Builder)_ |  |
| 5583 | 48 | `int prune()` _(in DistrictPlan.Builder)_ | NO STRAY ROADS (Jerus: "all roads connected, no stray roads"): of the plots a cell's opening laid, each piece of the whole network smaller than LATTICE plots - a street the ground cut down to less than a block, touchi... |
| 5633 | 8 | `int streetNeighbours(int p)` _(in DistrictPlan.Builder)_ | A plot's street neighbours, beneath a highway included. |
| 5643 | 7 | `boolean cutAt(int x, int y)` _(in DistrictPlan.Builder)_ | Whether a plot is ground the cut runs along: not the city's, the deep sea, bridgeable water (fresh or shallow) no street crosses, or past the frame. |
| 5669 | 108 | `int shore(int bx0, int by0, int bx1, int by1)` _(in DistrictPlan.Builder)_ | WHERE THE GROUND CUTS A CELL (spec 2.4, H2: streets favour the grid but need not keep it). |
| 5783 | 11 | `boolean joinBreaks(int s)` _(in DistrictPlan.Builder)_ | Whether street plot s, made a T by a join (shore()), would stand fewer than LATTICE plots along a street from a + (plusAt()): the + floor (spec 2.4) the T keeps for when a street comes to its open side, as plusBreaks(... |
| 5805 | 12 | `boolean estatePlusToBe(int s, int a)` _(in DistrictPlan.Builder)_ | Whether street plot s, made a T by a join from plot a (shore()), stands inside an estate cell's interior with its open side on the cut (cutAt()): a + to be where ESTATE LINES allow none (GDV2). |
| 5832 | 15 | `void freshCell(int c)` _(in DistrictPlan.Builder)_ | A cell's free rows as it opens (BITS, 0.7.94): its ground no building is barred from (openRows) less the streets its opening laid (the changed plots) - what refreeCell() reads of occ, since a cell not open holds no bu... |
| 5849 | 14 | `void groundRow(int y)` _(in DistrictPlan.Builder)_ | Row y of the ground (THE GROUND, A ROW AT A TIME): dry, barred, its lay code from the ground, the runs' plots, the highways' and the parted streets' bits, an anchor. |
| 5865 | 13 | `void groundPlot(int p)` _(in DistrictPlan.Builder)_ | Plot p's own ground (THE GROUND, A ROW AT A TIME; one plot, so THE GROUND KEPT works it again alone): dry, unfit, barred by the ground and the runs and a site, and its lay code from the ground (LAY CODES; bridgeable w... |
| 5880 | 8 | `void fixedPlot(int p, int x, int base, byte f)` _(in DistrictPlan.Builder)_ | A plot of the city's runs: listed, and a highway's in its row's bits and listed too. |
| 5890 | 12 | `void freshRow(int y)` _(in DistrictPlan.Builder)_ | Row y's runs of bridgeable water, fresh and shallow in any mix (THE GROUND, A ROW AT A TIME; ET6): each plot of a run its length along the row, a street refused along one wider than its bridge. |
| 5904 | 12 | `void freshColumns(int y)` _(in DistrictPlan.Builder)_ | ...and down each column, read at row y: a column's run goes on where its plot is bridgeable water, and ends where it is not (runFrom, its first row). |
| 5918 | 3 | `void freshColumnsEnd()` _(in DistrictPlan.Builder)_ | ...the runs still open at the frame's last row ended there. |
| 5923 | 5 | `void columnRun(int x, int end)` _(in DistrictPlan.Builder)_ | Column x's run from runFrom[x] to the row before `end`: its length on each plot, a street refused down one wider than its bridge. |
| 5930 | 5 | `void fieldRow(int y)` _(in DistrictPlan.Builder)_ | Row y's fields (spec 2.6) and the rest (THE GROUND, A ROW AT A TIME): barred with the verges, occ as a build begins, the field plots, both as bits. |
| 5937 | 10 | `void fieldPlot(int p, int x, int base, boolean rowIn)` _(in DistrictPlan.Builder)_ | Plot p's (column x, row of word `base`, `rowIn` its row inside a cell's interior or not) share of fieldRow(): barred with the verge, occ as a build begins, a field plot, both as bits - set where it holds, and cleared ... |
| 5949 | 9 | `void cellRows(int c)` _(in DistrictPlan.Builder)_ | Cell c's interior rows of free ground and of fields, from the rows' bits, and whether it has a field. |
| 5966 | 12 | `void vergeWideRow(int y)` _(in DistrictPlan.Builder)_ | VERGES (H5, 0.7.94): the plots on or beside a highway plot, corners included - no building's - as bits a row: the highways' bits (hwRows) spread a plot either way along the row (vergeWideRow()), then a row either way ... |
| 5979 | 5 | `void vergeRow(int y)` _(in DistrictPlan.Builder)_ |  |
| 5986 | 6 | `static long bitsOf(long[] rows, int y, int x0)` _(in DistrictPlan.Builder)_ | The INTERIOR bits of row y of `rows` (WORDS longs a row) from plot x0: a cell's interior row (x0 from 1 to SIDE - INTERIOR). |
| 6008 | 4 | `void fixedCodes()` _(in DistrictPlan.Builder)_ | Each plot of a run's lay code (LAY CODES): a run along a line refuses it that way, a highway crossed is laid beneath - worked out for those plots alone, after start() gave them the ground's. |
| 6014 | 10 | `void fixedCode(int p)` _(in DistrictPlan.Builder)_ | fixedCodes() for plot p of the runs (fx not 0): its lay code from the ground's, the run along it and what it is. |
| 6037 | 14 | `void refreeCell(int c)` _(in DistrictPlan.Builder)_ | A cell's free rows from occ: bit i of row j for interior plot (x0 + i, y0 + j). |
| 6053 | 5 | `void staleAround(int c)` _(in DistrictPlan.Builder)_ | The cells whose reach a change of c's streets may move: it and the eight about it, their reach worked out again when next asked (reachCell() forgets what a cell was known not to hold if its reach grew). |
| 6063 | 3 | `static long spread(long a)` _(in DistrictPlan.Builder)_ | A window's row of bits spread a plot either way along it, kept to the window. |
| 6068 | 34 | `void reachCell(int c)` _(in DistrictPlan.Builder)_ | A cell's reach rows: plots within REACH of a street, across corners, and those one plot from one - the prototype's reach_map, over the cell's interior and the REACH plots about it. |
| 6104 | 5 | `static int runs(int r, int w)` _(in DistrictPlan.Builder)_ | Rows where a run of w set bits starts: bit i set where bits i .. |
| 6111 | 7 | `static int anyIn(int r, int w)` _(in DistrictPlan.Builder)_ | ...and where a box w wide starting there holds any set bit. |
| 6126 | 99 | `long tryPlace(int c, int w, int h, boolean fields)` _(in DistrictPlan.Builder)_ | The first spot in cell c where a w x h building fits on free ground within reach of a street - touching one first (a plot of it one from a street, across corners), then within REACH - in rows from the cell's north-wes... |
| 6227 | 13 | `int frontageNext(DistrictPlan out)` _(in DistrictPlan.Builder)_ | Small homes take frontage cells before their square hinterland, so the avenue's wedges are built too. |
| 6248 | 33 | `boolean closeSpine(DistrictPlan out, int c)` _(in DistrictPlan.Builder)_ | An estate cell taken whole (spec 2.3: "a building over 15 plots ... |
| 6283 | 15 | `static int remember(int[][] ws, int[][] hs, int n, int c, int w, int h)` _(in DistrictPlan.Builder)_ | A shape a cell holds no box of, kept with the others it is no larger than: those larger than it go (they hold none either). |
| 6310 | 56 | `boolean mergeFor(DistrictPlan out, int c, int w, int h)` _(in DistrictPlan.Builder)_ | In a homes cell: the street segments inside the first group of long blocks (MERGE_GROUPS, in order) that holds the building, has no building in it and is more than MERGE_DRY dry ground or street, returned to ground - ... |
| 6368 | 7 | `void takeUp(int p)` _(in DistrictPlan.Builder)_ | Plot p taken up as a merge takes up a street: no street, no arterial, no role, free ground unless blocked. |
| 6381 | 3 | `int stateOf(int p)` _(in DistrictPlan.Builder)_ | Plot p's state as takeUp() changes it: its role (bits 0 to 2), art (8), blvd (16), under (32), str (64) and occ + 1 (bits 7 and 8). |
| 6386 | 9 | `void takeUpKept(int p)` _(in DistrictPlan.Builder)_ | Plot p taken up, its state kept for putBack(). |
| 6397 | 12 | `void putBack()` _(in DistrictPlan.Builder)_ | Every plot takeUpKept() took up put back as it was, the last first. |
| 6411 | 4 | `boolean reaches(int x, int y, int w, int h)` _(in DistrictPlan.Builder)_ | Whether some street lies within REACH of the box (x, y, w, h), across corners - the reach PlanCheck holds every building to (a street beneath a highway is not one) - read from the street bits a row at a time. |
| 6421 | 15 | `void indexBuildings()` _(in DistrictPlan.Builder)_ | cellBuilding and nextBuilding brought up to the buildings placed so far. |
| 6438 | 3 | `static boolean nearBox(int bx, int by, int bw, int bh, int x0, int y0, int x1, int y1)` _(in DistrictPlan.Builder)_ | Whether the box (bx, by, bw, bh) lies within REACH + 1 of the plots x0..x1 by y0..y1: a street taken up there may have been the box's. |
| 6454 | 37 | `boolean stubsFree(int c, int gx, int gy, int gw, int gh)` _(in DistrictPlan.Builder)_ | The dead ends a merge of the blocks in box (gx, gy, gw, gh) of cell c, a homes cell of a varied layout (CL2), would leave, found before anything is taken up: each street plot beside the box that would lose a street to... |
| 6499 | 33 | `boolean mergeVaried(int c, int gx, int gy, int gw, int gh)` _(in DistrictPlan.Builder)_ | A merge of the blocks in box (gx, gy, gw, gh) of cell c, a homes cell of a varied layout (CL2), whose stubs stubsFree() has found: the box's streets taken up as mergeFor() takes them up, then the stubs, tentatively - ... |
| 6539 | 59 | `boolean splits(int gx, int gy, int gw, int gh)` _(in DistrictPlan.Builder)_ | Whether taking up the streets inside box (gx, gy, gw, gh) would part streets outside it that reach each other now: the streets beside the box, each that the first reaches through the network, must still reach it witho... |
| 6606 | 26 | `boolean meets(int p, int gx, int gy, int gw, int gh, int near, int apart)` _(in DistrictPlan.Builder)_ | Whether a walk from street plot p, round box (gx, gy, gw, gh), meets a plot joined to the near walk's first (markB holding `near`). |
| 6640 | 12 | `boolean ringWhole(int gx, int gy, int gw, int gh)` _(in DistrictPlan.Builder)_ | Whether every plot of the ring just outside the box (its corners among them) is in the frame and a street or beneath a highway: a closed loop of street round the box, joining every street that meets it. |
| 6654 | 3 | `boolean reachFrom(int p0, int gx, int gy, int gw, int gh, int[] mark, int st, int[] targets)` _(in DistrictPlan.Builder)_ | Marks the streets reached from plot p0 with stamp st in mark, four-connected, none inside box (gx, gy, gw, gh) when gx >= 0; whether every plot of targets (when given) was reached, the walk stopping when they are. |
| 6659 | 32 | `boolean reachFrom(int p0, int gx, int gy, int gw, int gh, int[] mark, int st, int[] targets, int rx0, int ry0, int rx1, int ry1)` _(in DistrictPlan.Builder)_ | ...keeping within plots (rx0, ry0) to (rx1, ry1), inclusive. |
| 6706 | 11 | `boolean joinable(int a, boolean horizontal)` _(in DistrictPlan.Builder)_ | Whether a lattice step onto plot a going horizontally (or not) may be laid: the join's ground. |
| 6719 | 7 | `boolean groundJoinable(int a, boolean horizontal)` _(in DistrictPlan.Builder)_ | Whether a step onto plot a going horizontally (or not) may be laid off the lattice, where the join's lattice finds no way: as joinable(), on any plot (H2: a street follows the ground where it must). |
| 6728 | 9 | `void layJoin(int a)` _(in DistrictPlan.Builder)_ | Lays a plot the join or the mines' reach took: a street, or beneath a highway. |
| 6757 | 32 | `void rampJoins(DistrictPlan out)` _(in DistrictPlan.Builder)_ | RAMP JOINS (RR1, a call the orchestrator took as a star). |
| 6791 | 11 | `void rampJoinStep(int from, int rx, int ry, int reach, int w, int s, int c, int d, int nd, int[] dist, int[] prev, java.util.Pr...` _(in DistrictPlan.Builder)_ | rampJoins()'s step from plot `from` (entered going `d`, state `s`, cost `c`; -1 for the ramp itself) going `nd` (0 east, 1 south, 2 west, 3 north), pushed if it may be taken and is cheaper so. |
| 6838 | 55 | `void access(DistrictPlan out, int placed)` _(in DistrictPlan.Builder)_ | ACCESS ROADS. |
| 6895 | 7 | `int gate(int[] gates, int n, int x, int y)` _(in DistrictPlan.Builder)_ | Adds plot (x, y) to the gates if it is one the road may use (inside the frame's own plots, ground a street may take either way); the count. |
| 6904 | 6 | `boolean accessible(int a, boolean horizontal)` _(in DistrictPlan.Builder)_ | Whether the access road may enter plot a going horizontally (or not): a plot of the frame's own, the ground a street may take, and a highway's only where a street passes beneath it already. |
| 6912 | 5 | `boolean accessEnd(int a, boolean ramps, int cx, int cy)` _(in DistrictPlan.Builder)_ | Whether plot a is where a road ends: a ramp's (a highway plot carrying a ramp with a street beneath, within reach of the work at (cx, cy)), or an arterial street. |
| 6923 | 39 | `int accessSearch(int[] gates, int n, boolean ramps, int cx, int cy)` _(in DistrictPlan.Builder)_ | The nearest end from the gates, by plot cost (Dial's algorithm: costs 1 and ACCESS_NEW), as the plot it ends on with accPrev leading back to a gate (its own accPrev -1); -1 for none. |
| 6964 | 1 | `int accCost(int a)` _(in DistrictPlan.Builder)_ | What entering plot a costs the access road: 1 where a street (or one beneath a highway) already is, ACCESS_NEW where it would be laid. |
| 6966 | 6 | `void accPush(int d, int a)` _(in DistrictPlan.Builder)_ |  |
| 7025 | 75 | `void sidings(DistrictPlan out, int placed)` _(in DistrictPlan.Builder)_ | SIDINGS (D14). |
| 7102 | 6 | `boolean sidingBefore(int a, int b)` _(in DistrictPlan.Builder)_ | Whether the work at plot index `a` comes before the one at `b` in the sidings' order: more plots, then further north, then further west. |
| 7110 | 3 | `boolean railAt(int x, int y)` _(in DistrictPlan.Builder)_ | Whether plot (x, y) of the frame is a plot of the runs' railway (FIXED_RAIL). |
| 7115 | 8 | `int sidingGate(int[] gates, int[] heads, int n, int x, int y, int heading)` _(in DistrictPlan.Builder)_ | Adds plot (x, y) to the gates, entered going `heading` (0 north, 1 east, 2 south, 3 west: away from the box), if the siding may start there: open ground, not a street. |
| 7131 | 12 | `boolean sidingOpen(int a)` _(in DistrictPlan.Builder)_ | Whether a siding may take plot a: SIDING_EDGE inside the frame's edge, dry owned ground, no building's, no runs' plot (track, yard, reserve, highway), no mine's site, no other siding's nor one beside another's (MF1), ... |
| 7145 | 3 | `boolean crossesStreet(int b, int heading)` _(in DistrictPlan.Builder)_ | Whether the street at plot b goes across a siding moving `heading` (a street at right angles to it beside b), so that the siding crosses it and does not run along it. |
| 7157 | 46 | `boolean sidingSearch(int[] gates, int[] heads, int n)` _(in DistrictPlan.Builder)_ | The cheapest way from the gates to the railway, by Dial's algorithm over states (plot, heading): true with sdState the state of the way's last plot (the railway beside it at sdRail), sdLast its plot, and sdPrev leadin... |
| 7205 | 6 | `boolean sidingEnd(int b, int heading)` _(in DistrictPlan.Builder)_ | Whether plot b, entered going `heading`, is a plot of the railway the siding may meet: one the frame's own (not its edge row or column), met from the side. |
| 7212 | 6 | `void sdPush(int d, int s)` _(in DistrictPlan.Builder)_ |  |
| 7227 | 5 | `int streetsInOrder(long[] alsoRows)` _(in DistrictPlan.Builder)_ | THE STREETS IN ORDER (0.7.94, batch RD7): every street plot - and beneath a highway, and with `alsoRows` its plots too - into ordered[], in plot order, read from the street bits a row of 64 at a time (rowBits; a highw... |
| 7234 | 14 | `int streetsInRow(int y, long[] alsoRows, int n)` _(in DistrictPlan.Builder)_ | ...row y's, into ordered[] from n: the count after them (a row a call, THE GROUND, A ROW AT A TIME's reason). |
| 7259 | 3 | `int[] pieces(int[] lab)` _(in DistrictPlan.Builder)_ | The street pieces, four-connected (beneath a highway included): each plot's label into lab, the sizes returned. |
| 7264 | 26 | `int[] pieces(int[] lab, boolean parted)` _(in DistrictPlan.Builder)_ | ...with the parted streets of the districts before it (Input.partedAnchor) as streets of the pieces too (joinOut()) when `parted`; each piece's first plot in plot order into pieceRep, its place in ordered[] into pieceAt. |
| 7292 | 11 | `int pieceStep(int[] lab, int u, int n, int sp, boolean[] also)` _(in DistrictPlan.Builder)_ | pieces()'s step (a plot a call): plot u's neighbours of piece n - streets, beneath a highway, or of `also` - not yet labelled, labelled and stacked above sp. |
| 7308 | 15 | `int joinStep(int u, int way, int pc, int st, int[] lab, int[] prev)` _(in DistrictPlan.Builder)_ | joinFromSmall()'s walk's step (a plot a call): plot u's neighbours along the lattice (way 0) or over the ground, from piece pc, by walk st - the first street of another piece reached, or -1, the rest queued. |
| 7325 | 18 | `int joinOutStep(int u, int way, int pc, int st, int[] lab, int[] prev, boolean[] touches)` _(in DistrictPlan.Builder)_ | joinOut()'s walk's step: as joinStep(), the walk ending at a street of a piece that touches an anchor, or beside an anchor. |
| 7345 | 8 | `int seedPiece(int pc, int[] lab, int[] prev, int[] q, int st)` _(in DistrictPlan.Builder)_ | A walk's start: piece pc's plots, in plot order, into queue q from its first (pieces()), each reached by walk st with no way back. |
| 7364 | 31 | `int join()` _(in DistrictPlan.Builder)_ | ONE NETWORK (the prototype's _join): while the streets are in more than one piece, breadth first from the largest along the lattice's lines to the nearest other piece, and the way laid - over a long block's middle lin... |
| 7407 | 39 | `int joinFromSmall()` _(in DistrictPlan.Builder)_ | The join with the game's rules: each piece but the largest, the smallest first, looks for the nearest other piece - along the lattice, then over the ground (H2) - from its own plots, which is the same way back as the ... |
| 7479 | 6 | `boolean wallJoinable(int a, boolean horizontal)` _(in DistrictPlan.Builder)_ | The join's ground over a building (FW11): as groundJoinable(), on a plot a building stands on too - a house on a resource field's plots (SITE_FIELD, built on last) among them, a plan's box like any other that finds an... |
| 7496 | 19 | `void rankArrivals()` _(in DistrictPlan.Builder)_ | wallRank filled from the placed boxes: for the walk of wallJoin(), when the plots a way crosses are told apart by when their buildings came. |
| 7517 | 10 | `int pieceBorn(int pc, int[] lab)` _(in DistrictPlan.Builder)_ | The rank of the last boxes placed before piece pc's latest cell was opened: boxes of that rank or before stood when the piece was born (0 where all its streets are the first batch's). |
| 7528 | 28 | `int wallWalk(int pc, int[] lab, int[] prev, int least, boolean levels)` _(in DistrictPlan.Builder)_ |  |
| 7557 | 19 | `int wallJoin(int pc, int[] lab, int[] prev)` _(in DistrictPlan.Builder)_ |  |
| 7578 | 9 | `void wallRoute(int pc, int[] lab, int[] prev)` _(in DistrictPlan.Builder)_ | The way over the buildings from piece pc (wallJoin()), plot by plot, added to those make() keeps clear when it plans the district again (wallPend); none when the ground parts the piece. |
| 7606 | 31 | `void probeWall(int month, boolean release, boolean keep)` _(in DistrictPlan.Builder)_ | The internal join is examined at a source boundary. |
| 7639 | 12 | `void wallMonthEnd(int month, boolean groundChanged)` _(in DistrictPlan.Builder)_ | Saved and newly discovered ways take effect after this month's arrivals, at the same replay boundary. |
| 7652 | 10 | `void applyWalls(int month)` _(in DistrictPlan.Builder)_ |  |
| 7663 | 7 | `void releaseClear(Input in)` _(in DistrictPlan.Builder)_ |  |
| 7672 | 10 | `void waysAtStart()` _(in DistrictPlan.Builder)_ | A build starts with the ways kept at the first batch's month. |
| 7684 | 8 | `int[] clearPlots()` _(in DistrictPlan.Builder)_ | The final kept plots, independent of the order their ways were discovered. |
| 7694 | 3 | `void wallRecord(int p, boolean kept)` _(in DistrictPlan.Builder)_ | One wall event, dated at the map's month. |
| 7698 | 14 | `void wallRecord(int p, boolean kept, int month)` _(in DistrictPlan.Builder)_ |  |
| 7714 | 15 | `boolean releaseUnused(DistrictPlan p)` _(in DistrictPlan.Builder)_ | A cured way is released for arrivals from this month onward. |
| 7731 | 7 | `void keepWallClear()` _(in DistrictPlan.Builder)_ | The ways the last plan found, kept from this month's event onward. |
| 7756 | 37 | `int joinOut()` _(in DistrictPlan.Builder)_ | ACROSS DISTRICTS (spec 2.4: "a district whose first cell does not touch an open cell of its inner neighbour opens an arterial run to it along the lattice"; 0.7.88, batch RD2 - RD1 had no neighbour's plan to join to). |
| 7800 | 5 | `void markPartedPiece(int p)` _(in DistrictPlan.Builder)_ |  |
| 7806 | 4 | `void clearParted()` _(in DistrictPlan.Builder)_ |  |
| 7812 | 28 | `void markParted(DistrictPlan out)` _(in DistrictPlan.Builder)_ | PARTED (0.7.88): out.parted - each street plot whose piece, over the plan's final streets and the parted streets of the districts before it, touches no anchor, nor is the first district's largest piece. |
| 7846 | 13 | `int partedStep(DistrictPlan out, int u, int n, int sp)` _(in DistrictPlan.Builder)_ | markParted()'s step (a plot a call): plot u of piece n counted, whether it touches an anchor, its neighbours of the piece not yet labelled labelled and stacked above sp. |
| 7861 | 5 | `boolean onStreet(int p)` _(in DistrictPlan.Builder)_ | Whether plot p will have a street code once surfaced: a street, or beneath a highway (streetsInRow's plots). |
| 7868 | 6 | `boolean nearAnchor(int p)` _(in DistrictPlan.Builder)_ | Whether plot p is, or is beside (four ways), a plot of the frame's edge a district before this one lays a street on. |
| 7878 | 13 | `boolean surfaces(int x, int y)` _(in DistrictPlan.Builder)_ | Whether this district surfaces a plot: off its seams, or on a seam it comes first on (Input.surfaces). |
| 7900 | 59 | `void surface(DistrictPlan out)` _(in DistrictPlan.Builder)_ | The model's road as the streets' surface (the prototype's, over its street plots): arterials first, then by their cell's rank from the hub, then row by row - every street HALF while the road lasts, a TRACK where it do... |
| 7964 | 9 | `static double widths(byte[] w, int from, int to, double left)` _(in DistrictPlan.Builder)_ | surface()'s widths over w[from, to): each HALF while the road lasts, then each FULL; the road left after. |
| 7978 | 23 | `void surfaceRow(DistrictPlan out, int y, int[] start)` _(in DistrictPlan.Builder)_ | surface()'s row y (a row a call): each street every street's (scratchLab); one it surfaces with its bucket (scratchPrev, pieceStack), counted in start[]; a one-sided seam (ordered). |
| 8003 | 13 | `void code(DistrictPlan out, int p)` _(in DistrictPlan.Builder)_ | Plot p's street code made whole: its kind (a seam with none, beneath a highway), role, bridge and crossing. |

