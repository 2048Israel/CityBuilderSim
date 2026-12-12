# TilePainter.java - 950 lines · 45 methods · 51 constants · model

`ham/citybuildersim/TilePainter.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Paints one tile of the city map: from the tile's ground, what the city owns of it, its district's street plan through it - each street's kind, width and role, and every building's box - the city's highways and railway through it and the resource sites under it, what each plot is - the same picture from the same inputs, on any machine.
> 
> WHY THIS EXISTS (0.7.60, batch J3; the project's spec-land.md 2.6, a port
> of the design's MapProto). Jerus's mockup (city-map.html) grew a whole city
> step by step - roads from their ends, plots beside them - and stamped every
> object with the step it appeared. A city of ten billion people cannot be
> grown that way or stored plot by plot, so the map stores only counts by
> district (CityMap), and this paints a 32 x 32-plot tile when the screen
> needs it.
> 
> ON THE DISTRICT'S PLAN SINCE 0.7.88 (batch RD2; the project's
> spec-roads-and-ports.md 2.9). From 0.7.64 to 0.7.87 a tile was painted from
> what CityMap's deal gave it - its share of its district's buildings and
> road plots - and grew its roads itself: main streets to "ports" on its
> edges, a grid, then lanes every two plots and a fill beside every road,
> none of it on the tile's edge ring. Jerus's screenshot of his city showed
> what that made: a tile of buildings with no road beside a tile that was a
> maze of road with a shop in each hole, walls of buildings along every tile
> edge, and a highway crossing itself (spec 1). Now the district is planned
> whole (DistrictPlan: cells, one street network, the model's road drawn as
> the streets' surface, a box for every building; CityMap's THE DRAWN PLANS),
> and a tile only paints its share of the plan, in order:
> 
>   SITES     a resource's sites are its fields on the ground; a mine or
>             well stands on its own site, the whole of it;
>   RUNS      the city's highways and railway track through it, plot for
>             plot (since 0.7.89 the city's runs, CityRuns: elevated
>             highways with their ramps, the track bridging them, a mine on
>             its site beneath; THE NETWORK's plan's in CityMap until 0.7.88);
>             since ET4 a run's plot on steep ground is a viaduct (a
>             bridge) and on very steep ground a tunnel (Painted.tunnel);
>   STREETS   the plan's: each plot's surface - gravel, paved (or, to
>             0.7.88, an Elevated Highway's plots no run took), half or
>             full width - or a TRACK where the city has bought no road;
>             an arterial's, a boulevard's or a cell's street; a bridge
>             over fresh water. A street crossing the track keeps the track
>             and takes the street's surface (a level crossing); one
>             beneath a highway passes under it (spec 2.7: elevated);
>   BUILDINGS every box the plan placed on the tile, each on its type's own
>             land, the Rail Terminals the runs set on their track as yards
>             (since 0.7.89), the terminals and tank farms the city's shore
>             holds (since 0.7.97, CityShore), and those the city had no
>             room for, packed at its edge (R7; since MF1 beside a street);
>   AT SEA    (since 0.7.97) a terminal's quay, a platform's jacket, its
>             wells and its 500 m ring, a crude pipeline (AT SEA below).
> 
> No deal, no road tiles, no lanes, no fill and no edge ring: a street
> crosses a tile's edge wherever its line does (spec 8.5), so nothing is a
> "port" any more (spec 8.3).
> 
> Pure: no state between calls, nothing read from the game. MapCheck holds
> what it draws, on the drawn plots themselves.

**Uses:** [BuildingVisual](BuildingVisual.md) (11), [DistrictPlan](DistrictPlan.md) (9), [TrackCurves](TrackCurves.md) (8), [World](World.md) (7), [CityRuns](CityRuns.md) (1), [CityMap](CityMap.md) (1)

**Used by (28):** [BridgeMapCheck](BridgeMapCheck.md), [CityMap](CityMap.md), [CityRuns](CityRuns.md), [CrossingCheck](CrossingCheck.md), [DistrictPlan](DistrictPlan.md), [EarthTerrainCheck](EarthTerrainCheck.md), [HarbourRenders](HarbourRenders.md), [IslandRailRenders](IslandRailRenders.md), [JunctionCheck](JunctionCheck.md), [LandMap](LandMap.md), [LandmassCheck](LandmassCheck.md), [MainLineCheck](MainLineCheck.md), [MapBench](MapBench.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MapTiles](MapTiles.md), [MapView](MapView.md), [PlanCheck](PlanCheck.md), [QuayRailCheck](QuayRailCheck.md), [RailDrawCheck](RailDrawCheck.md), [ReadPathCheck](ReadPathCheck.md), [ReliefRenders](ReliefRenders.md), [ReplayCheck](ReplayCheck.md), [RunRenders](RunRenders.md), [RunWorksCheck](RunWorksCheck.md), [SlopeRenders](SlopeRenders.md), [TileRaster](TileRaster.md), [TruckRouteCheck](TruckRouteCheck.md)

## Sections

| line | section |
|---:|---|
| 69 | · what a plot is |
| 98 | · the works at sea (0.7.97) |
| 122 | · a site's state |
| 133 | · a street's code (0.7.88) |
| 155 | THE NETWORK'S RULES, IN PLOTS (0.7.72, batch N3; the plan's since |
| 206 | · the crossings' ring (MF1, slice C) |
| 233 | THE INPUTS AND THE PICTURE |
| 727 | THE PAINT |
| 830 | AT SEA (0.7.97, batch O13; docs/studies/spec-oil.md 2.12, the research's |
| 903 | · the mines on their sites |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 64 | `TilePainter.TILE` | `World.TILE` | Plots on a tile's side: World.TILE, 32. |
| 67 | `TilePainter.PLOTS` | `TILE * TILE` | Plots on a tile: 1,024. |
| 72 | `TilePainter.EMPTY` | `0` | Nothing on it. |
| 74 | `TilePainter.ROAD` | `1` | A road: a street of the plan, or a highway. |
| 76 | `TilePainter.BUILDING` | `2` | A building. |
| 78 | `TilePainter.FIELD` | `4` | A resource's site with nothing on it. |
| 80 | `TilePainter.RAIL` | `5` | A railway's track (0.7.72): its Painted.road is 0, or the kind of the street that crosses the track there. |
| 83 | `TilePainter.RAIL_OVER` | `CityRuns.F_RAIL_OVER` | A plot of the runs where the railway bridges a highway (0.7.89, CityRuns.F_RAIL_OVER; spec 2.8): Input.fixed's code, the highway's plot with the track over it. |
| 86 | `TilePainter.M_MAIN` | `32` | A plot of the main line, from the rail gateway to the freight station: drawn as the main line, and an arterial or boulevard crossing it on a bridge (spec 4.3, D18). |
| 88 | `TilePainter.M_DOUBLE` | `64` | A main-line plot drawn as double track: the city has a Freight Line (spec 4.3). |
| 90 | `TilePainter.SIDING_PLOT` | `1, SIDING_END = 2` | A plot of a siding laid inside a district's plan (Input.siding; batch FR7 slice 5, D14), and (SIDING_END) its first plot, beside the works' box, which carries the loading shed. |
| 93 | `TilePainter.M_SHED` | `128` | A siding's last plot, beside the works' box: drawn with the siding's loading shed, a small mark in TRANSPORT's colours (FR7 2026-10-18, CityRuns.SIDING; and a district plan's siding's SIDING_END, slice 5, set by CityM... |
| 96 | `TilePainter.TRACK` | `4` | A road plot's kind past BuildingVisual's GRAVEL, PAVED and HIGHWAY (Painted.road, 0.7.88): a TRACK, a street the city has bought no road for (spec 2.5, R4). |
| 101 | `TilePainter.QUAY` | `1` | A plot's work at sea (Input.sea, Painted.sea's low two bits): a terminal's quay, out over the water from its box (CityShore)... |
| 103 | `TilePainter.JACKET` | `2` | ...an offshore platform's jacket... |
| 105 | `TilePainter.WELL` | `3` | ...a platform well, on the middle of its sea site. |
| 107 | `TilePainter.SEA_WORK` | `3` | The low two bits of Painted.sea. |
| 109 | `TilePainter.SEA_RING` | `4` | Painted.sea's bit for a plot a platform's safety ring crosses... |
| 111 | `TilePainter.SEA_PIPE` | `8` | ...and for one a crude pipeline crosses (buried: it takes no plot, and is drawn over what stands there). |
| 114 | `TilePainter.PLATFORM_ZONE_M` | `500` | A platform's safety zone, drawn as a faint ring about its jacket: 500 m (the research's 3.3 [W32]). |
| 117 | `TilePainter.RING_PLOTS` | `PLATFORM_ZONE_M / World.PLOT_M` | ...its radius in plots: 16.7. |
| 120 | `TilePainter.JACKET_PLOTS` | `2` | A jacket's side, in plots: 2, 60 m - mockup 3's platform, 12 px at 6 m a pixel (72 m), in whole plots (star O13-6). |
| 125 | `TilePainter.UNOWNED` | `0` | A site on ground the city does not own. |
| 127 | `TilePainter.UNWORKED` | `1` | ...on the city's ground, its holding not yet worked. |
| 129 | `TilePainter.WORKING` | `2` | ...in the holding being worked: drawn half grey. |
| 131 | `TilePainter.WORKED_OUT` | `3` | ...in a holding worked out: drawn grey (the mockup's star 7). |
| 136 | `TilePainter.S_KIND` | `7` | A plot's street as its district's plan gives it the painter (CityMap.Drawn, Input.street), a byte: its kind in the low three bits - DistrictPlan's NONE to UNDER... |
| 138 | `TilePainter.S_WIDTH_SHIFT` | `3` | ...its surface's width in bits 3 and 4: 1 half (15 m), 2 full (30 m), 0 none... |
| 140 | `TilePainter.S_ROLE_SHIFT` | `5` | ...its role in bits 5 and 6: 0 a cell's street (or one along a cut, or the join's), S_ARTERIAL, S_BOULEVARD, S_ACCESS... |
| 142 | `TilePainter.S_ARTERIAL` | `1, S_BOULEVARD = 2, S_ACCESS = 3` | ...those roles' values, an arterial's 1 and a boulevard's 2 (DistrictPlan's ROLE_ARTERIAL and ROLE_BOULEVARD), and (batch FR7) an access road's 3 (ROLE_ACCESS)... |
| 144 | `TilePainter.S_BRIDGE` | `0x80` | ...and a bridge over fresh water in bit 7. |
| 147 | `TilePainter.STREET` | `1` | A painted street plot's role (Painted.role): a cell's street... |
| 149 | `TilePainter.ARTERIAL` | `2` | ...an arterial, on a cell's ring (every 32 plots, 960 m)... |
| 151 | `TilePainter.BOULEVARD` | `3` | ...a boulevard's, either row of a boulevard cell's arterials... |
| 153 | `TilePainter.ACCESS` | `4` | ...and (batch FR7, D17) an access road, the street from a port's, a yard's or a depot's gate to the highway's ramp or the arterial grid: an arterial for the junctions it makes. |
| 167 | `TilePainter.JUNCTION_APART` | `8` | The + junction floor: 8 plots - eight House footprints (a House's 8,000 sq ft is drawn on one whole plot, BuildingVisual.footprint()), Jerus's "about 8 houses' length" from one + junction to the next (star N3-1). |
| 170 | `TilePainter.REACH` | `JUNCTION_APART / 2` | A building is near a road when one lies within this many plots of it, across corners: 4, half the junction floor - a block between streets at the floor is 7 plots across, and its middle plot 4 from them (star N3-2). |
| 180 | `TilePainter.STREET_BRIDGE` | `6` | A street's longest crossing of bridgeable water (fresh, and since ET6 the shallow sea; World.bridgeable()), gravel or paved: 6 plots (180 m), the mockup's paved bridge (its star 1); gravel's too since 0.7.77 (batch N5... |
| 190 | `TilePainter.MAX_BRIDGE` | `{ 0, STREET_BRIDGE, STREET_BRIDGE, 34 }` | The longest crossing of bridgeable water, in plots, by road kind: gravel and paved STREET_BRIDGE, a highway 34 plots (1,020 m; est., spec-earth2-terrain 6.2 / D12, Jerus 2026-10-12 "all rec" - 14 plots, 420 m, refused... |
| 193 | `TilePainter.RAIL_BRIDGE` | `34` | The longest crossing of bridgeable water a railway's track makes: 34 plots (1,020 m; est., spec-earth2-terrain 6.2 / D12), as a highway's (star N3-6) - 14 until ET6, which Halifax's two bridges outspan. |
| 196 | `TilePainter.PART_BIT` | `1<<21` | A building's box in Input.boxes with this bit set is the part, on the tile, of a building counted on another (FX5 Y2): a yard whose box spans tiles is counted on the tile holding its first plot, and on the others is o... |
| 199 | `TilePainter.RING` | `TILE + 2 * REACH` | Plots: the side of Input.curveRing, the tile and REACH plots about it on every side (FX5). |
| 217 | `TilePainter.CROSS_REACH` | `8` | How far past the tile the street ring and the avenue ring reach, in plots: 8 (MF1, 2026-10-28). |
| 220 | `TilePainter.CROSS_RING` | `TILE + 2 * CROSS_REACH` | Plots: the side of Input.ring and Input.avenueRing, the tile and CROSS_REACH plots about it on every side. |
| 228 | `TilePainter.DX` | `{ 0, 1, 0, - 1 }, DY = { - 1, 0, 1, 0 }` | North, east, south, west. |
| 231 | `TilePainter.RESERVE_INTS` | `8` | The ints Input.reserve holds a reserve in: kind, stub, junction x and y, box x0, y0, w, h. |
| 339 | `TilePainter.Input.CV_OWN` | `1, CV_BAND = 2, CV_END = 4` | A plot's curve mark (curve, curveRing; batch CL4, slice D): CV_OWN, a plot a curve is laid on (DistrictPlan.Curve.plots()); CV_BAND, a plot its band reaches that is not its own, kept free of buildings (Curve.band()); ... |
| 352 | `TilePainter.Input.CURVE_HEAD` | `3` | The numbers before a curve's geometry in curveGeom: its kind, its radius and the count of numbers after. |
| 417 | `TilePainter.Input.YARD_INTS` | `10` | The ints Input.yard holds a yard in (FX5 Y2): its box (x0, y0, w, h), its type id, its layout (TileRaster.yardLayout()'s east-west, line, span start and end), and 1 when it is the freight station. |
| 442 | `TilePainter.Input.YARD_STATION` | `1, YARD_IDLE = 2` | The bits of a yard's last int (YARD_INTS): the freight station, and (MF1) idle. |
| 452 | `TilePainter.Input.BEND_DOUBLES` | `10` | The ints Input.bend holds a bend in (FX5): its net, corner x and y, incoming and outgoing headings (4), radius, tangent length, and 1 on double track. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 240 | `public long seed` | The world's seed. |
| 242 | `public long tx, ty` | The tile's column and row: plots / TILE. |
| 244 | `public final byte[] terrain` | Its ground, a World class a plot, in rows. |
| 246 | `public final byte[] relief` | Its relief, a World relief a plot (FLAT, FOOTHILL, STEEP, VERY_STEEP) in rows as terrain is (ET1 slice D; spec-earth2-terrain 9.3): the second plane the ground is coloured by (TileRaster.colour()). |
| 248 | `public final boolean[] owned` | Whether the city owns each plot. |
| 250 | `public final byte[] street` | Each plot's street from its district's plan, in the S_ codes (0.7.88): the district's own, and on its first column and row the street the district west or north of it lays there where it lays it (CityMap.tileInput());... |
| 252 | `public final byte[] beyond` | ...and the street on each plot just outside the tile, north, east, south and west (TILE each, along the edge): what a street at the edge joins to, as the plans have it. |
| 254 | `public final byte[] ring` | ...and the street on every plot within CROSS_REACH of the tile, corners too (FX5; CROSS_REACH since MF1, once REACH): CROSS_RING * CROSS_RING S_ codes row by row from plot (-CROSS_REACH, -CROSS_REACH), the tile's own ... |
| 256 | `public final byte[] fixed` | Each plot of the city's runs (CityRuns.fill(); CityMap's network's until 0.7.88): a highway's (BuildingVisual.HIGHWAY), the railway's track (RAIL) or the track bridging a highway (RAIL_OVER), 0 for none... |
| 258 | `public final byte[] fixedBeyond` | ...and those just outside the tile, as beyond. |
| 260 | `public final byte[] marks` | Each plot's marks from the runs (0.7.89): a highway's ramp (CityRuns.M_RAMP), a 45-degree stretch's (M_DIAG and its heading), (0.8.1) the main line's and its double track's (M_MAIN, M_DOUBLE)... |
| 262 | `public final byte[] marksBeyond` | ...and those just outside the tile, as beyond. |
| 264 | `public final byte[] siding` | Each plot's siding from its district's plan (batch FR7 slice 5, D14): SIDING_PLOT where a siding the plan laid runs, SIDING_END at its first plot, beside the works' box, which carries the loading shed; 0 for none. |
| 266 | `public final byte[] avenue` | Each plot's avenue mark from the district plans (batch CL4, DistrictPlan.avenue): CityRuns.M_DIAG, its arm's heading at M_DIAG_SHIFT and M_CORNER on a corner of the staircase, 0 for none - the plots of the four 45-deg... |
| 268 | `public final byte[] avenueRing` | ...and the mark on every plot within CROSS_REACH of the tile, corners too (CL4; MF1 widened it with the street ring): CROSS_RING * CROSS_RING bytes row by row from plot (-CROSS_REACH, -CROSS_REACH), the tile's own plo... |
| 270 | `public int avenueMarks` | How many plots of avenueRing hold a mark: 0 when no avenue lies about the tile (the raster's fast path). |
| 272 | `public int avenueOx` | The avenues' origin, the lattice node nearest the founding site, in the tile's plots (it may lie off the tile); Integer.MIN_VALUE for none - a harness's input without one draws the avenues from the marks alone. |
| 274 | `public long stationX` | The freight station's yard, its box's first plot in the world: the yard nearest the rail gateway, spec 4.2; MIN_VALUE for none. |
| 276 | `public boolean goodsByRail` | The railway carries goods, so the freight station is a container yard, spec 4.3. |
| 278 | `public int wagonTracks` | How many of a yard's tracks have wagons standing, 0 to YARD_TRACKS. |
| 280 | `public BuildingVisual.Type[] types` | The types, by id (BuildingVisual.table()). |
| 283 | `public int buildings` | The plan's buildings on it (0.7.88): how many, and each one's box as CityMap.box() packs it (x, y, w - 1, h - 1 at five bits each, PACKED_BIT when packed at the city's edge, PART_BIT when it is the part of a building ... |
| 284 | `public int[] boxes` |  |
| 286 | `public int[] counts` | ...its buildings by type id (a mine or well standing on a site is the site's, not counted): what a hover and a harness read. |
| 289 | `public int sites` | How many sites lie on it. |
| 291 | `public int[] siteX0` | Each site's square, in plots of the tile (clipped to it): its first column and row, its last. |
| 293 | `public int[] siteKind` | ...its resource's ordinal, its state (UNOWNED to WORKED_OUT), and the type id of the mine or well on it, or -1. |
| 295 | `public long[] siteKey` | ...and the site itself, its square's first plot in the world packed (x << 32 \| y), unclipped: one site seen from the tiles it spans (0.7.64). |
| 297 | `public int[] siteFX0` | ...and its whole square in plots of the tile, unclipped (0.8.0, batch I14): what a pit's benches step down to the middle of, whichever tiles it spans. |
| 300 | `public final byte[] sea` | Each plot's work at sea (0.7.97): a terminal's QUAY, a platform's JACKET, a platform WELL; 0 for none. |
| 302 | `public int rings` | The platforms whose safety ring (RING_PLOTS about its jacket's middle) may cross the tile: how many, and each one's middle in the tile's plots (it may lie off the tile). |
| 303 | `public double[] ringX` |  |
| 305 | `public int pipes` | The crude pipelines that may cross it: how many, and each one's ends in the tile's plots, {from, to}. |
| 306 | `public double[] pipeAX` |  |
| 309 | `public int reserves` | The interchanges' reserves whose box reaches the tile (batch FR7, InterchangeGround.Site, the ones that got their ground): how many, and each as RESERVE_INTS ints - its kind, its stub's side, its junction plot (x, y) ... |
| 310 | `public int[] reserve` |  |
| 342 | `public final byte[] curve` | The curve marks of the tile's own plots (CL4, slice D), by plot: what CityMap's fill sets from the district plans' curves - the crescents' arcs and the shore's streets, which TileRaster draws as smooth bands along the... |
| 344 | `public final byte[] curveRing` | ...and on every plot within REACH of the tile, corners too: RING * RING bytes row by row from plot (-REACH, -REACH), the tile's own plots among them - what a bar's neighbour across the tile's edge is read from (curveA... |
| 346 | `public int curveMarks` | How many plots of curveRing hold a mark: 0 when no curve lies about the tile (the raster's fast path). |
| 348 | `public int curves` | The curves reaching the tile (CL4, slice D): how many, and each as CURVE_HEAD numbers - its kind (DistrictPlan.Curve.CRESCENT or SHORE), its radius, the count n of the numbers after - then its geometry as DistrictPlan... |
| 349 | `public double[] curveGeom` |  |
| 350 | `public int curveLen` |  |
| 420 | `public int yards` | The yards whose box reaches the tile (FX5 Y2): how many, and each as YARD_INTS ints - its whole box in the tile's plots (it may lie off the tile, a yard a unit train long spanning two or three), its type, the layout o... |
| 421 | `public int[] yard` |  |
| 455 | `public int bends` | The bends of the routes that reach the tile (FX5, TrackCurves): how many, and each as BEND_DOUBLES numbers in the tile's plots (the corner may lie off the tile). |
| 456 | `public double[] bend` |  |
| 459 | `public final boolean[] curved` | The plots of the tile the bends replace (FX5): the plot's middle on a bend's path strictly inside its tangent points, the corner's included, with the bend's two legs its only track (a highway bend's, FX5 slice D: the ... |
| 632 | `public final byte[] use` | Each plot's use: EMPTY, ROAD, BUILDING, FIELD or RAIL. |
| 634 | `public final byte[] road` | A road plot's kind: BuildingVisual's GRAVEL, PAVED or HIGHWAY, or TRACK (0.7.88); on a RAIL plot the kind of the street crossing the track there, or 0. |
| 636 | `public final byte[] width` | A street plot's surface (0.7.88): 1 half width (15 m), 2 full (30 m), 0 for a track, a highway's own plot or none. |
| 638 | `public final byte[] role` | A street plot's role (0.7.88): STREET, ARTERIAL or BOULEVARD; 0 for a highway's own plot or none. |
| 640 | `public final boolean[] beneath` | A highway's plot a street passes beneath (0.7.88; spec 2.7: elevated). |
| 642 | `public final byte[] run` | What the city's runs lay on each plot, as Input.fixed (0.7.89): their track and highways under a building too - a yard over its track, a mine on its site beneath a highway or across a track. |
| 644 | `public final boolean[] bridge` | A road plot (or the track) that bridges fresh water - and, since ET4, a run's plot on STEEP ground: a viaduct, drawn as the bridge it is. |
| 646 | `public final boolean[] tunnel` | A run's plot (a highway's, the track, the track over a highway) on VERY_STEEP dry ground (ET4; spec-earth2-terrain 4.3): a tunnel, drawn as its ground with a dashed line and a portal at each end (TileRaster's THE WAYS... |
| 648 | `public final short[] bld` | The building on a plot, its index + 1; 0 for none. |
| 650 | `public final short[] site` | The site a plot lies in, its index + 1; 0 for none. |
| 652 | `public int[] bx` | The buildings: each one's box in plots and type id. |
| 654 | `public int[] bsite` | The site a mine or well stands on, or -1. |
| 656 | `public boolean[] bpacked` | Whether it was packed at the city's edge, the city having no room for it in any district's plan (R7). |
| 658 | `public boolean[] bpart` | Whether it is the part of a building counted on another tile (PART_BIT, FX5 Y2): a yard's, on a tile its first plot is not on. |
| 660 | `public int buildings, packed` | How many buildings were drawn, and how many of them packed (R7). |
| 662 | `public final int[] streets` | Street plots laid by kind [0, gravel, paved, highway, track] - a crossing of the track among them - and their surface in half plots by kind [0, gravel, paved, highway]. |
| 664 | `public int highwayPlots, railLaid, crossings` | A highway's own plots laid, the railway's track laid (since 0.7.89 under a building too: a yard, a mine), and the plots where a street crosses the track. |
| 666 | `public int sidingLaid` | The plots of siding the district plans lay on the tile (Input.siding; batch FR7 slice 5): track drawn beside the runs', and not among them. |
| 668 | `public final byte[] sea` | What each plot carries at sea (0.7.97): its work (SEA_WORK's QUAY, JACKET or WELL), and SEA_RING and SEA_PIPE where a platform's ring or a pipe crosses it. |
| 670 | `public int quayPlots, jacketPlots, wellPlots, ringPlots, pipePlots` | The plots of quay, of jacket and of platform well drawn, and those a ring or a pipe crosses: what MapCheck sums over the tiles to see each drawn once. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 59 | 892 | **type** `public final class TilePainter` | Paints one tile of the city map: from the tile's ground, what the city owns of it, its district's street plan through it - each street's kind, width and role, and every building's box - the city's highways and railway... |
| 61 | 1 | `private TilePainter()` |  |

### what a plot is (lines 69-97)

### the works at sea (0.7.97) (lines 98-121)

### a site's state (lines 122-132)

### a street's code (0.7.88) (lines 133-154)

### THE NETWORK'S RULES, IN PLOTS (0.7.72, batch N3; the plan's since (lines 155-205)

| line | len | member | says |
|---:|---:|---|---|
| 202 | 3 | `public static int ringIndex(int x, int y)` | Where plot (x, y) is in Input.curveRing, for x and y from -REACH to TILE + REACH - 1. |

### the crossings' ring (MF1, slice C) (lines 206-232)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 3 | `public static int crossIndex(int x, int y)` | Where plot (x, y) is in Input.ring and Input.avenueRing, for x and y from -CROSS_REACH to TILE + CROSS_REACH - 1. |

### THE INPUTS AND THE PICTURE (lines 233-726)

| line | len | member | says |
|---:|---:|---|---|
| 238 | 390 | **type** `public static final class Input` | What a tile is painted from: filled by CityMap (tileInput()), or by hand in a harness. |
| 313 | 4 | `public int avenueAt(int x, int y)` _(in TilePainter.Input)_ | The avenue mark on plot (x, y) of the tile or within CROSS_REACH of it: 0 for none or for a plot farther out. |
| 319 | 8 | `public void clearAvenues()` _(in TilePainter.Input)_ | Clears the avenues (the marks, their count and the origin); the arrays are reused. |
| 329 | 8 | `public void setAvenue(int x, int y, int mark)` _(in TilePainter.Input)_ | Sets the mark on plot (x, y) within CROSS_REACH of the tile (a harness's hand-built avenue, or CityMap's fill); the tile's own plots go to avenue too. |
| 355 | 4 | `public int curveAt(int x, int y)` _(in TilePainter.Input)_ | The curve mark on plot (x, y) of the tile or within REACH of it: 0 for none or for a plot farther out. |
| 361 | 9 | `public void clearCurves()` _(in TilePainter.Input)_ | Clears the curves (the marks, the count and the geometry); the arrays are reused. |
| 372 | 7 | `public void setCurvePlot(int x, int y, int mark)` _(in TilePainter.Input)_ | Adds `mark` to the curve marks of plot (x, y) within REACH of the tile (CityMap's fill, or a harness's hand-built curve); the tile's own plots go to curve too. |
| 381 | 9 | `public void addCurve(int kind, double radius, double[] geom, int n)` _(in TilePainter.Input)_ | Adds a curve: its kind, its radius and its geometry (n numbers), in the tile's plots. |
| 392 | 11 | `public void copyCurves(Input from)` _(in TilePainter.Input)_ | Copies the curves of `from` (marks, count and geometry), the arrays reused. |
| 405 | 1 | `public void clearReserves()` _(in TilePainter.Input)_ | Clears the reserves; the array is reused. |
| 408 | 7 | `public void addReserve(int kind, int stub, int x, int y, int x0, int y0, int w, int h)` _(in TilePainter.Input)_ | Adds a reserve: its kind (InterchangeGround.CLOVERLEAF or TRUMPET), its stub's side (-1 for none), its junction plot and its box, in the tile's plots. |
| 424 | 1 | `public void clearYards()` _(in TilePainter.Input)_ | Clears the yards; the array is reused. |
| 427 | 3 | `public void addYard(int x0, int y0, int w, int h, int type, int[] layout, boolean station)` _(in TilePainter.Input)_ | Adds a yard: its whole box in the tile's plots, its type id, its layout (TileRaster.yardLayout()'s four ints) and whether it is the freight station. |
| 432 | 8 | `public void addYard(int x0, int y0, int w, int h, int type, int[] layout, boolean station, boolean idle)` _(in TilePainter.Input)_ | ...and (MF1) whether it stands idle, its building gone (CityRuns.yardIdleSince()): the last int is 1 for the station, 2 for idle, 3 for both, and an idle yard is drawn with no wagons. |
| 445 | 5 | `public void copyYards(Input from)` _(in TilePainter.Input)_ | Copies the yards of `from`, the array reused. |
| 462 | 4 | `public void clearBends()` _(in TilePainter.Input)_ | Clears the bends and the plots they replace; the arrays are reused. |
| 468 | 7 | `public void addBend(int net, double x, double y, double ux, double uy, double vx, double vy, double r, double t, boolean doubled)` _(in TilePainter.Input)_ | Adds a bend: its net (TrackCurves.RAILWAY or HIGHWAY), its corner, the unit headings in and out of it, its radius and tangent length, all in the tile's plots, and whether it lies on double track. |
| 477 | 4 | `public TrackCurves.Bend bendAt(int k)` _(in TilePainter.Input)_ | Bend k as TrackCurves works it (its circle worked out). |
| 483 | 1 | `public boolean bendDoubled(int k)` _(in TilePainter.Input)_ | Whether bend k lies on double track. |
| 486 | 6 | `public void copyBends(Input from)` _(in TilePainter.Input)_ | Copies the bends and the curved plots of `from`, the arrays reused. |
| 501 | 37 | `public void markCurved()` _(in TilePainter.Input)_ | Marks the plots the bends replace (curved), from the track the input holds (fixed, fixedBeyond, and the plan's sidings): TrackCurves names the plots of each bend (TrackCurves.replaced(); for a highway bend, FX5 slice ... |
| 540 | 5 | `public void clearSea()` _(in TilePainter.Input)_ | Clears the works at sea; the arrays are reused. |
| 547 | 6 | `public void addRing(double x, double y)` _(in TilePainter.Input)_ | Adds a platform's ring about (x, y), in the tile's plots. |
| 555 | 8 | `public void addPipe(double ax, double ay, double bx, double by)` _(in TilePainter.Input)_ | Adds a pipe from (ax, ay) to (bx, by), in the tile's plots. |
| 565 | 4 | `public void clearBuildings()` _(in TilePainter.Input)_ | Clears the buildings; the arrays are reused. |
| 571 | 7 | `public void addBuilding(int box, int type)` _(in TilePainter.Input)_ | Adds a building: its packed box and type id. |
| 580 | 6 | `public void addBuildingPart(int box, int type)` _(in TilePainter.Input)_ | Adds the part of a building that lies on this tile when the building is counted on another (FX5 Y2: a yard across a seam, counted in the tile holding its first plot): its packed box (marked PART_BIT) and type id, not ... |
| 588 | 7 | `public void copyBuildings(Input from)` _(in TilePainter.Input)_ | Copies the buildings of `from` as they stand, parts and counts included, the arrays reused. |
| 597 | 1 | `public void clearSites()` _(in TilePainter.Input)_ | Clears the sites; the arrays are reused. |
| 600 | 3 | `public void addSite(int x0, int y0, int x1, int y1, int kind, int state, int mine)` _(in TilePainter.Input)_ | Adds a site: its square (clipped to the tile, and since 0.8.0 kept unclipped too), resource, state and the mine on it (-1 for none). |
| 605 | 16 | `public void addSite(int x0, int y0, int x1, int y1, int kind, int state, int mine, long key)` _(in TilePainter.Input)_ | ...with the site's own key (siteKey). |
| 623 | 4 | `public boolean anyOwned()` _(in TilePainter.Input)_ | Whether any of its plots is owned. |
| 630 | 78 | **type** `public static final class Painted` | A painted tile: what each plot is, and every building on it. |
| 672 | 17 | `void reset()` _(in TilePainter.Painted)_ |  |
| 690 | 12 | `int add(int x0, int y0, int w, int h, int type, int siteIndex, boolean packedOne)` _(in TilePainter.Painted)_ |  |
| 704 | 3 | `public boolean isRoad(int i)` _(in TilePainter.Painted)_ | Whether plot i holds a street or a highway: a road plot, or the track where a street crosses it. |
| 710 | 10 | `public static int kindOf(int code)` | A street code's painted kind: GRAVEL, PAVED, HIGHWAY (a highway's plots laid as a street) or TRACK - a seam no district surfaced is a track - and 0 for none or a street beneath a highway. |
| 722 | 4 | `public static byte roleOf(int code)` | A street code's role as painted: STREET, ARTERIAL or BOULEVARD. |

### THE PAINT (lines 727-829)

| line | len | member | says |
|---:|---:|---|---|
| 732 | 97 | `public static void paint(Input in, Painted p)` | Paints a tile from its inputs into p. |

### AT SEA (0.7.97, batch O13; docs/studies/spec-oil.md 2.12, the research's (lines 830-902)

| line | len | member | says |
|---:|---:|---|---|
| 846 | 34 | `static void atSea(Input in, Painted p)` | The works at sea on the tile, into p.sea and its counts. |
| 882 | 5 | `public static boolean ringCrosses(double cx, double cy, double x, double y)` | Whether a ring of RING_PLOTS about (cx, cy) crosses the plot whose corner is (x, y): it passes between the plot's nearest point and its farthest corner. |
| 889 | 13 | `public static boolean segmentCrosses(double ax, double ay, double bx, double by, double x, double y)` | Whether the segment from (ax, ay) to (bx, by) runs through the plot whose corner is (x, y): some length of it inside the plot (Liang-Barsky). |

### the mines on their sites (lines 903-950)

| line | len | member | says |
|---:|---:|---|---|
| 924 | 4 | `static boolean acrossMine(Input in, Painted p, int i, int code)` | Whether plot i, a mine's, carries the plan's street `code` across it: a mine stands there (Painted.bsite), no run lies on it, and the street is one the loop paints (kindOf()), not one passing under a highway. |
| 930 | 20 | `private static void standMines(Input in, Painted p)` | Each site with a mine or well on it: the mine on the whole of the site's plots here, whoever owns the ground and whatever it is - the field is the city's (0.7.64: an offshore well stands on its water, and a site of a ... |

