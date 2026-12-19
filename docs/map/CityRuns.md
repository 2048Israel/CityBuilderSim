# CityRuns.java - 5,709 lines · 284 methods · 66 constants · model

`ham/citybuildersim/CityRuns.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The city's highways and railway as runs on corridors: each laid month by month from its hub's lines out, straight by preference, never moved, with the railway's yards on its track nearest the mines - what the city map draws them from and keeps in its sidecar.
> 
> WHY THIS EXISTS (0.7.89, batch RD3; the project's spec-roads-and-ports.md
> 2.7 and 2.8, a port of its prototype roads-prototype/hw.py). From 0.7.72 to
> 0.7.88 each district laid its own highway and track from its first road
> tile's hub, both ways and across itself once (CityMap's THE NETWORK): a
> city's six highways were six stubs, each crossing itself - the dark + with
> buildings inside its arms in Jerus's screenshot, and at 0.7.88 a short
> highway floating inside a block. Jerus: "highways that prefer going
> straight and must be connected". Here a NET (the highways, or the railway)
> is laid city-wide:
> 
>   LINES     a highway rides the street line through the middle of a cell,
>             HIGHWAY_AT plots in, so it never takes an arterial's row; the
>             railway the line a quarter in, RAIL_AT, so it never shares a row
>             with a highway;
>   SPINE     from its HUB - the highways' line crossing at the founding site,
>             the railway's at the city's mine nearest it (spec 2.8: "laid as
>             runs from the rail terminals, which sit in estate cells nearest
>             the mines") - four ARMS along its row and its column; then
>             parallel CORRIDORS one district (APART) apart, nearest the hub
>             first, each starting where it crosses the net already laid on
>             the city's ground (an interchange);
>   GROWTH    each plot the model adds goes to the shortest arm of the
>             earliest corridor that can still grow, the gateway's arm before
>             the rest (GATEWAY); what it takes away comes off the newest end -
>             the latest corridor's longest arm, the gateway's last - so no
>             plot laid ever moves (H4);
>   THE COST  (H2: "heavily favours being straight and few junctions"): a step
>             costs STRAIGHT_COST, a 45-degree turn TURN_COST plots of
>             straight, a junction JUNCTION_COST. An arm goes straight while it
>             can; at the deep sea, or water wider than it bridges (fresh or
>             shallow, ET6), it turns 45 degrees to the side with more
>             ground and runs along the shore (the alternative is a dead
>             end; the railway's arm, (MF2) turns no corner of more than
>             RAIL_CORNER 45 degrees: where its next way would be sharper it
>             waits); it turns back onto its heading
>             where the way home runs TURN_COST plots (each step home lays one
>             plot where the staircase lays two, so the turn pays); at the
>             city's edge it waits for the ground ahead, unless the ground
>             beside it runs JUNCTION_COST plots at 45 degrees (a coast or a
>             valley: what another corridor's junction would serve); meeting
>             the net running across it, it crosses (an interchange) only where
>             the way beyond runs JUNCTION_COST plots, else waits there in a T;
>             meeting it running its own way, it joins it and stops; a new
>             corridor opens only when no arm can grow. The prototype's rule -
>             45 degrees at the sea alone, waiting at every edge - is this
>             one's stiffest case;
>   LINKS     (CL5) a corridor opens where its line crosses the net, and a net
>             whose arms stop at the sea or the city's edge before they are
>             APART long has no line crossing it: Jerus's Bergen laid 8% of its
>             highways. Where no line crosses, the HIGHWAYS open a LINK
>             corridor all the same: one arm, the link, over a PLANNED way -
>             a search of the piece's dry ground, from its net to the nearest
>             plot on a line it has no corridor on, straightened into a few
>             legs of the eight headings and laid plot by plot (openLink();
>             the first version ran straight from the net toward the line
>             and left a stub at every sea); where it stands on the line the
>             corridor's two arms open, along the line, as any corridor's do.
>             The highways' alone: the railway grows no corridors (WAYS below);
> ... (77 more lines in the source)

**Uses:** [World](World.md) (74), [CityMap](CityMap.md) (45), [Pieces](Pieces.md) (19), [InterchangeGround](InterchangeGround.md) (14), [DistrictPlan](DistrictPlan.md) (6), [TilePainter](TilePainter.md) (6), [TrainSchedule](TrainSchedule.md) (6), [BuildingVisual](BuildingVisual.md) (2), [TileRaster](TileRaster.md) (2)

**Used by (21):** [BridgeMapCheck](BridgeMapCheck.md), [CityMap](CityMap.md), [CrossingCheck](CrossingCheck.md), [DistrictPlan](DistrictPlan.md), [EarthTerrainCheck](EarthTerrainCheck.md), [GatewayCheck](GatewayCheck.md), [InterchangeGround](InterchangeGround.md), [IslandNetCheck](IslandNetCheck.md), [IslandRailCheck](IslandRailCheck.md), [JunctionCheck](JunctionCheck.md), [LandMap](LandMap.md), [MainLineCheck](MainLineCheck.md), [MapCheck](MapCheck.md), [MapTiles](MapTiles.md), [MapView](MapView.md), [PlanCheck](PlanCheck.md), [QuayRailCheck](QuayRailCheck.md), [RailDrawCheck](RailDrawCheck.md), [TilePainter](TilePainter.md), [TileRaster](TileRaster.md), [TruckRouteCheck](TruckRouteCheck.md)

## Sections

| line | section |
|---:|---|
| 154 | THE DIALS |
| 237 | THE GROUND THE RUNS READ |
| 316 | THE WITNESS (batch FX7) |
| 408 | A NET: ITS HUB, CORRIDORS AND ARMS |
| 578 | · pieces: whose a corridor, an arm and a plot is (CL5) |
| 746 | · UP9-B: the reserves kept, and counted (2026-11-09) |
| 966 | WHERE A NET'S PLOTS ARE |
| 1096 | GROWING A NET |
| 1612 | · links: a corridor that opens where no line crosses the net (CL5) |
| 1704 | · (SPD1-L, AP3) a link's search that found no way, kept with what it read |
| 2215 | TAKING FROM THE NEWEST END |
| 2371 | THE RAILWAY'S YARDS |
| 2464 | · a yard whose building left stays laid, idle (MF1, 2026-10-28) |
| 2553 | · the station's yard laid short is laid again longer (TN1, 2026-11-21) |
| 2903 | THE RAILWAY'S WAYS: THE MAIN LINE, ITS SIDINGS AND ITS BRANCHES |
| 3557 | · boxes: a grid of them, the works merged where they touch, the works in groups |
| 3740 | · the sidings |
| 3795 | · (RLY1) a siding's search reads first the plot that blocked each way last time |
| 4005 | · the quay spur (HB2, 2026-11-09) |
| 4129 | · a further yard, and its branch |
| 4322 | THE MAIN LINE (0.8.1, batch FR0; spec-freight 4.2, D14) |
| 4566 | · the trains' way (0.8.2, batch FR1; spec-freight 4.4) |
| 4738 | THE MONTH: TO THE MODEL'S COUNTS |
| 4966 | LONG BRIDGES (ET6, 2026-10-26; docs/studies/spec-earth2-terrain.md 6.5 and 6.6) |
| 5240 | READING THEM: A BOX OF PLOTS |
| 5497 | THE SIDECAR |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 159 | `CityRuns.CELL` | `World.TILE` | A cell's side: a tile, 32 plots (DistrictPlan.CELL). |
| 162 | `CityRuns.HIGHWAY_AT` | `DistrictPlan.MIDDLE + 1` | Where a highway rides in its cell: 16 plots in, the street line through its middle (spec 2.7; DistrictPlan's MIDDLE line, 15 into the interior), so it never takes an arterial's row. |
| 165 | `CityRuns.RAIL_AT` | `DistrictPlan.LATTICE` | ...and the railway: 8 plots in, the street line a quarter in (spec 2.8; the lattice's first line, DistrictPlan.LATTICE) - never a highway's row. |
| 168 | `CityRuns.GATEWAY_UNKNOWN` | `- 2` | A city whose gateway has not been looked for yet (a map's runs read from a sidecar older than FORMAT 8). |
| 171 | `CityRuns.NO_GATEWAY` | `- 1` | A city looked for and found to have no gateway: an island founding with no land route to the world (spec 4.1). |
| 174 | `CityRuns.APART` | `CityMap.DISTRICT` | Parallel corridors lie one district apart: 256 plots, 7.68 km (spec 2.7; hw.py's APART). |
| 177 | `CityRuns.LOOK` | `6` | How far ahead an arm must see its way clear to step: 6 plots (hw.py's _ahead(..., 6)) - so it stops short of the sea and the city's edge. |
| 180 | `CityRuns.SIDE_LOOK` | `159` | How far an arm at the sea looks along each 45-degree way, to turn toward the one with more ground: 159 plots (hw.py's score, range(1, 160)). |
| 188 | `CityRuns.RAIL_CORNER` | `1` | The sharpest corner a railway arm turns, in 45-degree steps: 1, so no corner of the railway is sharper than 45 degrees; a highway's arm is not held to it. |
| 191 | `CityRuns.STRAIGHT_COST` | `1` | What a step straight on costs, in plots of straight: 1 (spec 2.7, H2). |
| 194 | `CityRuns.TURN_COST` | `40` | ...a 45-degree turn: about 40 (spec 2.7, H2: "est., dials to tune"). |
| 197 | `CityRuns.JUNCTION_COST` | `200` | ...a junction: about 200 (spec 2.7, H2). |
| 200 | `CityRuns.TWIN_NEAR` | `40` | A run off its heading stops short of another arm's plot this near beside it, either side: 40 plots (hw.py's no parallel twin, range(2, 40)). |
| 203 | `CityRuns.RAMP_EVERY` | `2` | Ramps where a highway crosses every RAMP_EVERY-th arterial: every other one, 1.92 km (spec 2.7); and (FX2) where each arm of the spine first crosses one. |
| 206 | `CityRuns.HUB_REACH` | `CityMap.TILES_A_SIDE` | A hub is sought among its lines' crossings within this many cells of where its net starts, each way, the nearest first: 8 - a district - where its own crossing is not the city's dry ground. |
| 209 | `CityRuns.READ_AHEAD` | `CELL` | An arm reads its way ahead this far at a time and steps on what it read: a cell, 32 plots - so a step reads a plot, not LOOK. |
| 212 | `CityRuns.DX` | `{ 1, 1, 0, - 1, - 1, - 1, 0, 1 }, DY = { 0, 1, 1, 1, 0, - 1, - 1, - 1 }` | The eight headings, hw.py's DIRS: east, south-east, south, south-west, west, north-west, north, north-east. |
| 215 | `CityRuns.HIGHWAYS` | `0, RAILWAY = 1` | A net's kinds. |
| 218 | `CityRuns.F_HIGHWAY` | `BuildingVisual.HIGHWAY` | What a plot carries (fill()): a highway's plot (BuildingVisual.HIGHWAY, DistrictPlan.FIXED_HIGHWAY)... |
| 220 | `CityRuns.F_RAIL` | `TilePainter.RAIL` | ...the railway's track (TilePainter.RAIL, DistrictPlan.FIXED_RAIL)... |
| 222 | `CityRuns.F_RAIL_OVER` | `6` | ...the railway on a bridge over a highway (spec 2.8)... |
| 224 | `CityRuns.F_YARD` | `7` | ...a yard's ground, its track among it (DistrictPlan.FIXED_YARD): no street crosses it, no other building stands on it. |
| 226 | `CityRuns.F_RESERVE` | `8` | ...and (batch FR7, D19) an interchange's reserve, a plan's ground only (fill() with yardsOver; InterchangeGround): street ground the plan keeps clear of lots, buildings and streets (DistrictPlan.FIXED_RESERVE) - never... |
| 229 | `CityRuns.M_RAMP` | `1` | A plot's marks (fill()'s second array): a highway's ramp (spec 2.7)... |
| 231 | `CityRuns.M_DIAG` | `2` | ...a plot of a 45-degree stretch, drawn smooth, its heading's two bits from M_DIAG_SHIFT (diagCode())... |
| 233 | `CityRuns.M_DIAG_SHIFT` | `2` | ...the bit that heading's two bits start at: bits 2 and 3, between M_DIAG and M_CORNER... |
| 235 | `CityRuns.M_CORNER` | `16` | ...and of those, a staircase's corner: the plot beside the stretch's line, (x + dx, y) of a step from (x, y). |
| 282 | `CityRuns.ONE_PIECE` | `new Pieces() { @ Override public int count() { return 1; } @ Override public ...` | The city as one piece (what a caller with no pieces passes): the founding site's net alone, as before CL5. |
| 290 | `CityRuns.SPINE` | `0` | A corridor's role (CL5), in its fourth entry: a piece's SPINE, the row and the column through its hub (a home net's corridors 0 and 1)... |
| 292 | `CityRuns.CROSSING` | `1` | ...a CROSSING, a line one district out that crosses the net already laid (newCorridor(); and the railway's placeholder corridors, which run along no line of their own)... |
| 294 | `CityRuns.LINK` | `2` | ...or a LINK, a line opened by a link arm from the net's plot nearest it, where no line crosses the net (openLink()). |
| 314 | `CityRuns.LINK_SEARCH` | `1<<21` | The most plots a link's search visits (CL5, linkWay()): 1 << 21, about 2 million, the net's own plots among them - its visited table holds up to twice that many slots, an index of 4 bytes each, and the plots found 9 b... |
| 744 | `CityRuns.RESERVES_KEPT` | `8192` | The most regions' sites kept at once: 8,192 - a screen's tiles and the plans' frames, many times over. |
| 803 | `CityRuns.RESERVE_COUNTS` | `10` | The entries of reserveCounts(): for MapCheck 18 (UP9). |
| 1101 | `CityRuns.OPEN` | `0, EDGE = 1, SEA = 2` | What stops a way: nothing, the city's edge, or the sea (and bridgeable water wider than the net bridges, or with deep sea in it). |
| 1250 | `CityRuns.STEPPED` | `0, WAITS = 1, JOINED = 2, HELD = 3, YIELDS = 4` | What a step did: stepped on; waits on the ground (tried again when the ground moves); stopped for good (joined); held for want of a second plot; or waits on the other net (tried again next time). |
| 1707 | `CityRuns.LINK_SEARCHES` | `new java.util.concurrent.atomic.AtomicLong()` | Link searches run (linkWay()), every city's: a harness's count. |
| 1709 | `CityRuns.KEPT_HELD` | `new java.util.concurrent.atomic.AtomicLong()` | ...searches not run, a kept failure holding (openLink()): a harness's count... |
| 1711 | `CityRuns.KEPT_ASTRAY` | `new java.util.concurrent.atomic.AtomicLong()` | ...and of those, with verifyKept on, the searches run anyway that found a way: none, or the kept answer was not the search's. |
| 1818 | `CityRuns.LinkSearch.SOURCE` | `9` | The move of a plot the search began from; the others hold 1 + the heading that found them. |
| 1820 | `CityRuns.LinkSearch.ORDER` | `{ 0, 2, 4, 6, 1, 3, 5, 7 }` | The order a plot's neighbours are tried in: straight ways, then the 45-degree ones. |
| 2399 | `CityRuns.YARD_LONG` | `(int) Math.ceil(2 * TrainSchedule.LOCO_PLOTS + Math.ceil(TrainSchedule.UNIT_T...` | How long a yard is laid along its line (FX5 Y1; Jerus, 2026-10-20: "a long train will be out of the depot", "the rail depots would have to be redesigned to accomdoate such large trains"): a unit train's length rounded... |
| 2409 | `CityRuns.TIER_LENGTHS` | `tierLengths()` | The lengths, longest first, a yard of footprint {w, h} is laid at along a row (w along) or a column (h along): each kind of train's length rounded up and its two ladders - a unit train's YARD_LONG (48), an intermodal ... |
| 2412 | `CityRuns.TIERS` | `TIER_LENGTHS.length + 1` | ...how many: one for each length and one for the footprint's own. |
| 2469 | `CityRuns.YARD_IDLE_MONTHS` | `120` | How many months a yard whose building has left stays laid, idle, before it is taken up: 120, ten years - the default playtest's Freight sector sold its only Rail Depot and bought another 3 to 93 months later, sixteen ... |
| 2560 | `CityRuns.YARD_REWEIGH_MONTHS` | `12` | How often, in months, the freight station's yard laid short of YARD_LONG is weighed for a longer box on the track (TN1): 12, each January (a month that is a multiple of it), not each month the railway is laid, since e... |
| 2963 | `CityRuns.BRANCH` | `2, SIDING = 3` | The corridors of the arms laid for a train's way: a branch to a further yard (2) and a siding into a works (3). |
| 2966 | `CityRuns.SIDING_REACH` | `CityMap.DISTRICT` | A siding serves a works within this of the main line, in plots: one district (CityMap.DISTRICT, 256; spec-freight 4.3, "the largest BULK works within one district of the line"). |
| 2969 | `CityRuns.MAIN_LINE_REACH` | `1L<<20` | How far past the plots it has the main line of a city with a station is grown, at most, in plots: 1,048,576 (2^20) - some four thousand districts, past any city's ground, so the line waits at the city's edge and not a... |
| 2972 | `CityRuns.SERVED_WITHIN` | `1` | A works the main line touches or runs beside, within this many plots, has the railway at its door and needs no siding: 1. |
| 2975 | `CityRuns.GROUP_LINK` | `CityMap.DISTRICT / 2` | A group of rail-served works is the works whose box middles lie within this of each other, link by link: half a district, 128 plots. |
| 2978 | `CityRuns.YARD_APART` | `CityMap.DISTRICT` | A further yard goes beside a group of works that lies more than this from every yard laid: a district, 256 plots (FR7: "more than one district from every yard laid"). |
| 2981 | `CityRuns.BRANCH_FROM` | `CityMap.DISTRICT` | A group of works farther than this from the track is reached by a branch off the main line, else the yard sits on the track nearest it: a district, 256 plots. |
| 3560 | `CityRuns.BOX_GRID` | `64` | The boxes' grid: 64 plots a side. |
| 3809 | `CityRuns.SIDING_SEARCHES` | `new java.util.concurrent.atomic.AtomicLong()` | (RLY1) Siding searches run (sidingTo()), every city's: a harness's count... |
| 3811 | `CityRuns.SIDING_WAYS` | `new java.util.concurrent.atomic.AtomicLong()` | ...the ways they looked at... |
| 3813 | `CityRuns.SIDING_HELD` | `new java.util.concurrent.atomic.AtomicLong()` | ...of those, the ways passed over unwalked, still blocked at the plot kept for them (sidingBlocks)... |
| 3815 | `CityRuns.SIDING_PLOTS` | `new java.util.concurrent.atomic.AtomicLong()` | ...the plots they read (plotBlocked())... |
| 3817 | `CityRuns.SIDING_ASTRAY` | `new java.util.concurrent.atomic.AtomicLong()` | ...and, with verifySidings on, the searches whose answer the bare search (nothing kept) did not give: none. |
| 3869 | `CityRuns.SIDING_TRIES` | `200` | The most works laySidings() tries in one run: 200. |
| 4018 | `CityRuns.QUAY` | `Integer.MAX_VALUE` | The corridor of the arms laid to a harbour's quay lines: one the net never lists, so a quay spur is no siding, branch or spine to anything that reads the net (sidings(), the Rail Spurs, the loading sheds, the sidecar'... |
| 4021 | `CityRuns.STATION_WAY` | `QUAY - 1` | Track behind the hub serving the freight station alone, with no route out to the world. |
| 4024 | `CityRuns.QUAY_REACH` | `CityMap.DISTRICT / 2` | How far from the main line a quay spur's end may lie, in plots, counted along its way: half a district. |
| 5010 | `CityRuns.BRIDGE_ROAD` | `CityMap.BridgeRun.ROAD, BRIDGE_HIGHWAY = CityMap.BridgeRun.HIGHWAY, BRIDGE_RA...` | A long bridge's kinds (CityMap.BridgeRun's): a street-sized deck that belongs to no net, a highway's and the railway's. |
| 5013 | `CityRuns.BRIDGE_LEGS` | `1024, BRIDGE_LEG = 1<<20` | The most corners a bridge's path may have and the longest leg of it, in plots: 1,024 legs of 1,048,576 plots, so that its steps fit an int. |
| 5016 | `CityRuns.BRIDGE_NET` | `new Net(RAILWAY, RAIL_AT, 0)` | A net for a bridge's stretches to be read as, so that stretchInto() marks no highway's ramp on them: the railway's, which never takes one. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 301 | `static boolean linkArms` | Whether the highways grow link arms (CL5, openLink()): true; a harness turns it off to show its fixture stalls without one (the premise: a net whose arms stop short of APART opens no corridor). |
| 307 | `static boolean islandRail` | Whether the railway grows on each piece of the city's ground the water parts, as the highways do (RI1; CL5-C's call 1, "the railway on other islands: its own track and yards from each piece's hub"): true; a harness tu... |
| 353 | `private Witness witness` | The witness of the month being laid, or null for none (the default): the map sets it for the length of layTo() and clears it. |
| 414 | `final int corridor, home` |  |
| 415 | `final long sx, sy` |  |
| 416 | `int head` |  |
| 417 | `long x, y` |  |
| 418 | `int steps` |  |
| 419 | `boolean joined` |  |
| 421 | `int segs` | Its stretches: each one's heading, steps, and start (the plot before its first step). |
| 422 | `int[] segHead` |  |
| 423 | `long[] segX` |  |
| 425 | `final List<long[]> crossings` | Where it crossed the net (interchanges), each {x, y, the step that made it}, in the order made. |
| 427 | `int known` | Steps known clear ahead along `head`, read at the ground's version knownAt; and the version it waits at (transient). |
| 428 | `long knownAt` |  |
| 434 | `int stoppedBy` | What stopped it the last time it waited with no way along: OPEN (nothing, or another reason), EDGE or SEA. |
| 440 | `int[][] plan` | A link arm's way (CL5, openLink()): its legs as {heading, steps} each, the leg it is on and the step it is at in it, and the ground's version it was last known to hold at (transient, never saved: a link read back from... |
| 441 | `int planLeg, planStep` |  |
| 442 | `long planAt` |  |
| 471 | `final int kind, at, bridge` |  |
| 473 | `boolean started, hubLaid` | Its hub chosen, and whether the hub's plot is laid (a railway may stand for its yards with no track). |
| 474 | `long hubX, hubY` |  |
| 479 | `final List<long[]> corridors` | Its corridors, {0 a row \| 1 a column, the line's coordinate, the piece, the role (SPINE, CROSSING or LINK)}, in the order opened (CL5: the piece and the role; an entry a harness adds with two entries is piece 0, a CRO... |
| 480 | `final List<Arm> arms` |  |
| 481 | `final List<Interchange> interchanges` |  |
| 483 | `long plots` | Plots laid: the union of its arms' plots and its hub's. |
| 488 | `final List<long[]> pieceHubs` | Its pieces' hubs (CL5), {x, y} each, piece 0's first (the net's own, hubX and hubY, kept as start() and the sidecar set it): a net on another piece of the city's ground is opened by layTo(), the highways' alone, from ... |
| 495 | `long[] piecePlots` | The plots laid by each piece's arms (CL5): credited in lay() to the piece of the arm that lays a plot nothing of the net covered yet, debited in trim() to the piece of the arm taken back, never below 0. |
| 497 | `long stuckAt` | The ground's version at which it last could lay no more (transient): it waits until the ground moves. |
| 499 | `long[] pieceStuck` | ...for each piece but piece 0 (CL5, transient). |
| 501 | `KeptSearch[] keptSearch` | (SPD1-L, AP3) Each piece's last link search that found no way, with what it read (KeptSearch), or null: transient, never saved. |
| 503 | `int[][] byPiece` | armsOf()'s index of the arms by piece, and the arms' count and last arm it was built at (transient, never saved). |
| 504 | `int byPieceSize` |  |
| 505 | `Arm byPieceLast` |  |
| 507 | `final Map<Long, long[]> buckets` | Its stretches by district: district key -> {arm << 24 \| stretch} entries, and how many. |
| 508 | `final Map<Long, Integer> bucketN` |  |
| 510 | `Witness witness` | The witness told of each change to its plots (THE WITNESS, batch FX7), or null: set by CityRuns.setWitness() for the length of a month's layTo(), never saved. |
| 713 | `final Net highways` |  |
| 714 | `final Net rail` |  |
| 717 | `int gateway` | The gateway's bearing, city-wide (the highway's and the railway's share it): GATEWAY_UNKNOWN until the map looks, NO_GATEWAY where it finds none. |
| 720 | `final List<long[]> yards` | The railway's yards: each {x0, y0, w, h} in world plots, in the order laid (FX5 Y1: up to YARD_LONG plots along its line, so its box is not always its type's footprint: yardAsked()). |
| 732 | `long highwayShort, trackSurplus` | What the model has that the runs could not lay: highway plots, yards (counted: the legend says so; a yard with no place is drawn by its district's plan) - and (FR7 2026-10-18, batch FR7 slice 3) the track plots the mo... |
| 733 | `int yardsShort` |  |
| 736 | `private Ground reserveGround` | The ground the interchanges' reserves are found over, and the works they keep clear of (batch FR7, InterchangeGround): bound by layTo() and the map, never saved. |
| 737 | `private InterchangeGround.Guard reserveGuard` |  |
| 740 | `private final Map<List<Long>, List<InterchangeGround.Site>> reserveKept` | The sites found, by the region asked about, against the stamp they were found at: the runs, the ground's and the works' versions - none kept past a change of any. |
| 741 | `private long reserveStamp` |  |
| 756 | `private long reserveAsked, reserveFound, reserveClears, clearsByRuns, clearsByGround, clearsByGuard, clears...` | Reserve counters, never saved: reservesIn() calls with a ground bound, those answered from the cache, the cache emptied by reservesIn(), and the clears by cause. |
| 759 | `private long reserveRebinds, reserveMissNanos` | The cache emptied by setReserveGuard() or layReserves(), and the nanoseconds the misses spent in InterchangeGround.sitesIn(). |
| 762 | `private long lastRunsVersion, lastGroundVersion, lastGuardVersion` | The versions the stamp was last taken at (the runs', the ground's, the guard's): a clear counts each that moved. |
| 893 | `long version` | A stamp of everything laid: what the map's plans and views are kept against. |
| 896 | `private boolean doubleMain` | Whether the main line is double track: the city has a Freight Line (spec 4.3). |
| 899 | `private List<int[]> mainLineCache` | mainLine()'s last answer, and the version and the main arm it was computed at. |
| 900 | `private long mainLineCacheAt` |  |
| 901 | `private int mainLineCacheArm` |  |
| 904 | `private boolean highwaysReachCache` | highwaysReach()'s last answer, and the version it was computed at. |
| 905 | `private long highwaysReachCacheAt` |  |
| 908 | `private int mainArm` | The rail net's arm the main line runs out along and the trains come in on: the arm the railway's world line leaves the city's ground from (CityMap.worldLines() sets it, FX2), or -1 for the gate arm. |
| 1713 | `static volatile boolean verifyKept` | A harness's switch, -Dcbs.verifyKept: a kept failure that holds is checked by running its search anyway (KEPT_ASTRAY); false in play. |
| 1726 | `final Object ground` |  |
| 1727 | `final long x0, y0, x1, y1` |  |
| 1728 | `final long[] xs, ys` |  |
| 1729 | `final long hubX, hubY, most, reach` |  |
| 1730 | `final long[] lines, own, near` |  |
| 1822 | `final Net n, other` |  |
| 1823 | `final Ground g` |  |
| 1824 | `final int p, goalKind` |  |
| 1825 | `final long goalV, hubX, hubY, most` |  |
| 1826 | `long[] ekey` |  |
| 1827 | `byte[] emove` |  |
| 1828 | `int used` |  |
| 1829 | `int[] slot` |  |
| 1830 | `final Map<Long, byte[]> tiles` |  |
| 1831 | `long lastTile` |  |
| 1832 | `byte[] lastDry` |  |
| 1834 | `int foundKind` | The line the goal found is on. |
| 1835 | `long foundV` |  |
| 1837 | `long minX` | (SPD1-L, AP3) The box of the plots popped, whose ground and neighbours it read (empty while none is), and the farthest line, in APART steps from the hub, the goal test weighed against `most`. |
| 2454 | `private final List<int[]> yardAsked` | The footprints the yards were laid for, in the order of `yards` (the first yardAsked.size() of them; the rest were added by hand and were asked for their boxes' own). |
| 2482 | `private int month` | WHY (MF1 item 6; Jerus, "Into MF1"): the founding district's yard was "taken up and laid again on the same spot eleven times" over the playtest's run. |
| 2488 | `private final List<Integer> idleSince` | The month each idle yard went idle, for the trailing yards of `yards` past the first yardsActive() of them, in order. |
| 2990 | `private long railStamp` | layRail()'s last stamp, and whether it has one: everything it reads, so it lays nothing twice for the same inputs. |
| 2991 | `private boolean railStampSet` |  |
| 2999 | `private long[][] railMiss` | (RI1) Each map piece whose rail hub search found no crossing: {the ground's version, the anchor's x, y} it was searched at; it is not searched again till one of them moves. |
| 3008 | `final List<long[]> mines, works` |  |
| 3009 | `private List<long[]> bulk, line` |  |
| 3010 | `private BoxGrid blocked` |  |
| 3011 | `private Groups groups` |  |
| 3012 | `private final Map<Long, List<long[]>> spots` |  |
| 3013 | `private final Map<Long, Integer> spotAt` |  |
| 3015 | `private final Map<Long, List<List<long[]>>> spotTiers` | Each size's boxes by tier, unsorted (spotsOnTrack()), and how many tiers are sorted into `spots` so far: a tier is sorted - each box weighed against every mine - only once every box before it failed to fit (FX5: five ... |
| 3016 | `private final Map<Long, Integer> tiersSorted` |  |
| 3564 | `private final Map<Long, List<long[]>> cells` |  |
| 3668 | `final double[][] g` |  |
| 3669 | `final boolean[] served` |  |
| 3670 | `private final Map<Long, List<Integer>> cells` |  |
| 3671 | `private int next` |  |
| 3806 | `private Map<Long, int[]> sidingBlocks` | (RLY1) Where each way of a siding's search was found blocked, for each works the last laySidings() tried (by its box, boxKey()): the step along the way, in sidingTo()'s order of the ways, 0 for one not looked at. |
| 3819 | `static volatile boolean verifySidings` | A harness's switch, -Dcbs.verifySidings: each siding search is run again with nothing kept and its answer compared (SIDING_ASTRAY); false in play. |
| 4027 | `private List<long[]> quayEnds` | The plots the railway lays a quay spur to, {line, x, y} as QuayRail.ends() gives them: handed over by the map every month and not saved. |
| 4348 | `private long[] station` | freightStation()'s last answer, the version, the gateway and the main arm it was found at. |
| 4349 | `private long stationAt` |  |
| 4350 | `private int stationAtGateway` |  |
| 4351 | `private int stationAtArm` |  |
| 4860 | `int[] mp` | The map piece each net's hub lies on (-1 - j for a hub on none), whether the net is its map piece's owner, and its target in plots. |
| 4861 | `boolean[] owner` |  |
| 4862 | `long[] tgt` |  |
| 5020 | `final int kind` |  |
| 5021 | `final long[] corners` |  |
| 5022 | `final Arm path` |  |
| 5023 | `final long hash, x0, y0, x1, y1` |  |
| 5040 | `private List<Bridge> bridges` | The bridges that stand, in the order handed (ET6); empty in every city with none, and then nothing in this section runs. |
| 5043 | `private long bridgeStamp` | A stamp of the list they were handed as (stampOf()): 0 for none. |
| 5046 | `private int bridgesRefused` | How many of the runs handed were no path (a leg off the eight headings, fewer than two corners, an unknown kind) and so are not laid. |
| 5049 | `private boolean roadBridges` | Whether a road bridge stands: a tile's street pass asks it of every plot, so the answer is kept. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 152 | 5558 | **type** `public final class CityRuns` | The city's highways and railway as runs on corridors: each laid month by month from its hub's lines out, straight by preference, never moved, with the railway's yards on its track nearest the mines - what the city map... |

### THE DIALS (lines 154-236)

### THE GROUND THE RUNS READ (lines 237-315)

| line | len | member | says |
|---:|---:|---|---|
| 242 | 14 | **type** `public interface Ground` | The ground runs are laid on: the city map's (CityMap.RunGround). |
| 244 | 1 | `int at(long x, long y, int dir)` _(in CityRuns.Ground)_ | The ground at world plot (x, y), read along heading `dir` (0 to 7, or -1): a World class, or -1 where the city does not own it. |
| 246 | 1 | `long version()` _(in CityRuns.Ground)_ | A number that moves whenever the city's ground does (a purchase): what a waiting arm and a stuck net wait on. |
| 248 | 1 | `long[] box()` _(in CityRuns.Ground)_ | The city's owned box, {x0, y0, x1, y1} in plots, inclusive: how far out a corridor is sought. |
| 250 | 1 | `default void searching(boolean on)` _(in CityRuns.Ground)_ | (AP2) A link's search (linkWay()) begins (true) or ends (false): a ground that keeps what it reads may keep all of it meanwhile. |
| 252 | 1 | `default Object mark()` _(in CityRuns.Ground)_ | (SPD1-L, AP3) A mark of the ground as it stands, for unchangedWithin(): null where the ground can say nothing of its changes (a harness's own), and then no search is kept against it. |
| 254 | 1 | `default boolean unchangedWithin(Object mark, long x0, long y0, long x1, long y1)` _(in CityRuns.Ground)_ | (SPD1-L, AP3) Whether at() answers now as it did when `mark` was taken, at every plot of [x0, x1] x [y0, y1] inclusive: false where it cannot say. |
| 258 | 3 | `static boolean dry(int g)` | Whether a ground class is the city's dry ground: owned (a class at all, not -1), and dry by World.dry() - not water, and since 0.7.127 not ice. |
| 268 | 12 | **type** `public interface Pieces` | The city's ground in pieces the water parts (CL5): the map's, worked out again when its ground moves. |
| 270 | 1 | `int count()` _(in CityRuns.Pieces)_ | The pieces: piece 0 is the home piece, the founding site's. |
| 272 | 1 | `int pieceOf(long x, long y)` _(in CityRuns.Pieces)_ | The piece of world plot (x, y), -1 for none. |
| 274 | 1 | `long weight(int p)` _(in CityRuns.Pieces)_ | Piece p's built weight (the map: the buildings drawn on it); 0 for none. |
| 276 | 1 | `long[] hub(int p)` _(in CityRuns.Pieces)_ | Piece p's hub {x, y}: a highway line crossing (both coordinates HIGHWAY_AT mod CELL) on its dry ground, nearest its anchor (the map's: the island's port, RI1, else the founding site); null for none. |
| 278 | 1 | `default long[] anchor(int p)` _(in CityRuns.Pieces)_ | (RI1) Where piece p's nets start from: its hub unless the map says otherwise. |

### THE WITNESS (batch FX7) (lines 316-407)

| line | len | member | says |
|---:|---:|---|---|
| 347 | 4 | **type** `public interface Witness` | Told, before a change, which district it reaches. |
| 349 | 1 | `void before(long districtX, long districtY)` _(in CityRuns.Witness)_ | District (districtX, districtY) in the world's districts (plot / CityMap.DISTRICT, rounded down) is about to change. |
| 356 | 5 | `public void setWitness(Witness w)` | Sets the witness for the runs' nets and yards (null for none). |
| 363 | 4 | `static void saw(Net n, long x, long y)` | Tells net n's witness, if it has one, that plot (x, y) is about to change. |
| 369 | 6 | `static void sawBox(Witness wit, long x0, long y0, long w, long h)` | ...that every district the w x h plots from (x0, y0) touch is about to change. |
| 377 | 24 | `static void sawStretch(Net n, Arm a, int s)` | ...that every district stretch s of arm a lies in is about to change (its plots, and a 45-degree step's corners). |
| 403 | 4 | `static void sawArm(Net n, Arm a)` | ...that everything of arm a (all its stretches) is about to go. |

### A NET: ITS HUB, CORRIDORS AND ARMS (lines 408-577)

| line | len | member | says |
|---:|---:|---|---|
| 413 | 52 | **type** `static final class Arm` | One arm: from its start along its corridor, its straight stretches in the order laid. |
| 444 | 4 | `Arm(int corridor, int home, long sx, long sy)` _(in CityRuns.Arm)_ |  |
| 450 | 4 | `void push(int h)` _(in CityRuns.Arm)_ | A step along h from where it stands: its stretch lengthened, or a new one begun. |
| 455 | 9 | `void append(int h, int steps, long fromX, long fromY)` _(in CityRuns.Arm)_ |  |
| 467 | 1 | **type** `record Interchange(long x, long y, int corridor)` | A corridor's start: where it began on the net (an interchange; the spine's at the hub). |
| 470 | 107 | **type** `public static final class Net` | One net: the highways or the railway. |
| 512 | 1 | `Net(int kind, int at, int bridge)` _(in CityRuns.Net)_ |  |
| 515 | 1 | `public long plots()` _(in CityRuns.Net)_ | Plots laid. |
| 517 | 1 | `public int corridors()` _(in CityRuns.Net)_ | Corridors opened. |
| 519 | 1 | `public int interchanges()` _(in CityRuns.Net)_ | Interchanges: corridors' starts (the hub's among them) and arms' crossings. |
| 521 | 6 | `public List<long[]> interchangePlots()` _(in CityRuns.Net)_ | ...as {x, y}: a harness's. |
| 528 | 1 | `public int arms()` _(in CityRuns.Net)_ | Arms. |
| 530 | 1 | `public long[] hub()` _(in CityRuns.Net)_ | Its hub, {x, y}, or null before it starts. |
| 532 | 5 | `public int bends()` _(in CityRuns.Net)_ | Stretches off their arms' headings: 45-degree runs along a shore or the city's edge. |
| 538 | 1 | `public int joined()` _(in CityRuns.Net)_ | Arms ended where they met the net (joined). |
| 541 | 5 | `public List<long[]> stretches()` _(in CityRuns.Net)_ | Each arm's stretches as {x0, y0, heading, steps} (x0, y0 the plot before its first step), arm by arm: a harness's. |
| 553 | 11 | `void reset()` _(in CityRuns.Net)_ | Back to a net never started, the hub with it (FR6's playtest): a reset that kept its hub read back from a save as a fresh net's 0, 0, and the map was not the same map across the save (the default run, m1186, after its... |
| 566 | 1 | `public int pieces()` _(in CityRuns.Net)_ | The pieces: one for a net not opened on another piece of the ground (CL5). |
| 569 | 4 | `public long[] pieceHub(int p)` _(in CityRuns.Net)_ | Piece p's hub {x, y}: the net's own for piece 0; null for a piece the net has not got. |
| 575 | 1 | `public long piecePlots(int p)` _(in CityRuns.Net)_ | The plots piece p's arms laid (CL5; piecePlots): a net of one piece's are all of them. |

### pieces: whose a corridor, an arm and a plot is (CL5) (lines 578-745)

| line | len | member | says |
|---:|---:|---|---|
| 581 | 3 | `static int corridorPiece(long[] c)` | The piece of corridor entry c: its third entry; an entry a harness adds with two is piece 0. |
| 586 | 3 | `static int corridorRole(long[] c)` | The role of corridor entry c: its fourth entry; an entry a harness adds with two is a CROSSING. |
| 591 | 7 | `static int pieceOf(Net n, Arm a)` | The piece arm a belongs to: its corridor's (0 for an arm whose corridor the net does not list), and (HB2) a quay spur's the piece of the arm it leaves, for it has a corridor of no piece's. |
| 600 | 3 | `static boolean isSpine(Net n, int ci)` | Whether corridor ci is a SPINE: corridors 0 and 1, the home piece's, or one a piece opened with its hub. |
| 611 | 22 | `static int[] armsOf(Net n, int p)` | The indexes of piece p's arms, in index order (CL5): kept on the net and built again when its arms change (their count, or the last arm). |
| 635 | 4 | `static long count(Net n, int p)` | The plots piece p has: the net's own for a net of one piece (every plot is its), else the count piecePlots keeps. |
| 641 | 4 | `static void credit(Net n, int p, long d)` | Credits piece p with d plots newly laid. |
| 647 | 3 | `static void debit(Net n, int p, long d)` | Debits piece p of d plots taken back, never below 0 (the drift at a meeting of two pieces' arms: piecePlots). |
| 652 | 3 | `static long[] hubOf(Net n, int p)` | Piece p's hub {x, y}: the net's own for piece 0. |
| 657 | 3 | `static long stuckAt(Net n, int p)` | The ground's version at which piece p last could lay no more. |
| 662 | 4 | `static void setStuck(Net n, int p, long v)` | ...set. |
| 671 | 8 | `static boolean hubArm(Net n, Arm a)` | Whether arm a is the arm that lays its piece's hub plot, a piece but the home piece: the first arm of the piece's row spine, east from the plot before the hub, so that its first step lays the hub (openPiece()) and the... |
| 681 | 4 | `static int linkArm(Net n, int ci)` | The link arm of LINK corridor ci: the first arm of that corridor, which openLink() laid before the line's two; -1 for none. |
| 687 | 4 | `static boolean isLink(Net n, int i)` | Whether arm i is the link arm of a LINK corridor. |
| 693 | 7 | `static boolean linkReaches(Net n, int link)` | Whether the link arm at index link stands on its corridor's line: it has stepped, and its row (or column) is the line's. |
| 705 | 7 | `static boolean dormant(Net n, int i)` | Whether arm i is not grown now (CL5): a LINK corridor's link once it stands on its line, and the corridor's two line arms while it does not (a link taken back is grown again first). |

### UP9-B: the reserves kept, and counted (2026-11-09) (lines 746-965)

| line | len | member | says |
|---:|---:|---|---|
| 765 | 7 | `public void setReserveGuard(InterchangeGround.Guard guard)` | Sets the works a reserve may not take (the map's mines and shore works): the sites kept are let go when it is not the guard already set. |
| 780 | 5 | `public void layReserves(Ground g)` | Binds the ground the interchanges' reserves are found over and forgets the sites kept, whatever was bound: called by the map when it has read its runs back, and by a harness that lays an arm by hand (the runs' version... |
| 787 | 3 | `private void bindReserves(Ground g)` | layTo()'s bind, every month: the sites kept are let go only when g is not the ground already bound (the map binds one RunGround for its life); the stamp, the runs', the ground's and the guard's versions, decides the r... |
| 798 | 3 | `long[] reserveCounts()` | The reserve counters since the runs were made, for MapCheck 18 (UP9), in this order: [0] reservesIn() calls with a ground bound, [1] those answered from the cache (found again), [2] times reservesIn() emptied the cach... |
| 806 | 1 | `long guardVersion()` | The guard's version, 0 with none set: for MapCheck 18 (UP9). |
| 813 | 9 | `int reservesStale()` | How many of the regions kept would be found differently now, for MapCheck 18 (UP9): each found afresh (InterchangeGround.sitesIn()) and its list compared with the one kept. |
| 824 | 3 | `private long reserveStampOf(long groundV, long guardV)` | The stamp reservesIn() keeps its sites against: the runs', the ground's and the guard's versions (the guard's term is 0 with none set). |
| 829 | 1 | `public long groundVersion()` | The ground the interchanges' reserves are found over, by its version (Ground.version(): it moves with a purchase), 0 with none bound: a tile's key (CityMap.tileKey(), batch UP5) folds it, as reservesIn() is kept again... |
| 838 | 31 | `public List<InterchangeGround.Site> reservesIn(long x0, long y0, int w, int h)` | The interchange sites whose box meets the w x h plots from (x0, y0), each with whether it got its reserve (InterchangeGround): found when asked, over the region and a margin, and kept against the runs, the ground and ... |
| 871 | 13 | `public List<InterchangeGround.Site> reserves()` | Every interchange site of the highways, over the box their plots lie in: a harness's, for a city a screen's size - a city of billions asks reservesIn() of a plan or a tile. |
| 886 | 5 | `public List<InterchangeGround.Site> reservesLaid()` | The reserves that were laid (Site.got()), of reserves(). |
| 910 | 1 | `public Net highways()` |  |
| 911 | 1 | `public Net rail()` |  |
| 912 | 1 | `public List<long[]> yards()` |  |
| 913 | 1 | `public long highwayShort()` |  |
| 916 | 1 | `public long highwayUndrawn()` | The highway plots the model has that the map draws nowhere: those the runs could not lay (highwayShort()), and (FX2) all the net's while it reaches no street (highwaysReach()), laid but not drawn - the legend's. |
| 918 | 1 | `public long trackSurplus()` | The track plots the model has that the railway's ways do not use and the map does not draw (FR7): the model's less the main line's, the sidings' and the branches' - the legend's "plots of track more than the line uses". |
| 930 | 1 | `public long stationLine(long track)` | (HL1-M) The railway's plots past the model's `track` plots (the Rail Spurs', Freight Lines' and so on, BuildingVisual.cells()): a STATION'S OWN main line, laid to the city's edge whatever track the model has (layRail(... |
| 932 | 1 | `public int yardsShort()` |  |
| 933 | 1 | `public long version()` |  |
| 936 | 1 | `public boolean doubleMain()` | Whether the main line is double track: the city has a Freight Line (spec 4.3). |
| 939 | 1 | `public void setDoubleMain(boolean doubleMain)` | Sets whether the main line is double track (the map's, from its Freight Line count). |
| 942 | 1 | `public int gateway()` | The gateway's bearing: GATEWAY_UNKNOWN until the map looks, NO_GATEWAY where it finds none. |
| 945 | 5 | `void setGateway(int bearing)` | Sets the gateway's bearing (the map's, once it has looked). |
| 952 | 1 | `public void setMainArm(int arm)` | Sets the arm the main line runs out along (the map's, from where the railway's world line leaves the city's ground): -1 for the gate arm. |
| 959 | 6 | `public int mainArm()` | The rail net's main arm: -1 with no gateway or before the railway starts; else the arm the map set (setMainArm()) while it is an arm of the net with steps laid, else the gate arm. |

### WHERE A NET'S PLOTS ARE (lines 966-1095)

| line | len | member | says |
|---:|---:|---|---|
| 970 | 3 | `static long districtKey(long x, long y)` |  |
| 975 | 12 | `static void file(Net n, int a, int s, long x, long y)` | Files stretch s of arm a under the district of plot (x, y). |
| 989 | 20 | `static boolean onStretch(Arm a, int s, long px, long py)` | Whether stretch s of arm a covers world plot (px, py): one of its steps' plots, or a 45-degree step's corner. |
| 1011 | 14 | `static int coverer(Net n, long x, long y, int not)` | The arm of net n covering plot (x, y) other than `not` (-1 for any): its index, -2 for the hub, -1 for none. |
| 1027 | 3 | `public static boolean covered(Net n, long x, long y)` | Whether net n has a plot at (x, y). |
| 1043 | 14 | `public boolean highwaysReach()` | Whether the highways net is drawn: it has started and it has a ramp onto an arterial where stretchInto() marks M_RAMP - a straight stretch's step on a multiple of CELL that is every RAMP_EVERY-th cell line, or an arm ... |
| 1059 | 12 | `static boolean onRampLine(Arm a, int s)` | Whether straight stretch s of arm a has a step (1 to its steps) on a ramp line: its coordinate along the stretch (x going east or west, y going north or south) a multiple of CELL whose cell line is every RAMP_EVERY-th... |
| 1079 | 16 | `static long firstLineStep(Arm a)` | The step (1 to its steps) at which arm a's straight stretches first put a plot on a cell line along their heading - x a multiple of CELL going east or west, y going north or south - or -1 for none: where an arm of the... |

### GROWING A NET (lines 1096-1611)

| line | len | member | says |
|---:|---:|---|---|
| 1114 | 38 | `static int clear(Net n, Ground g, long x, long y, int d, int k, int[] why)` | The steps along heading d from (x, y) the net may take, up to k (or a bridge's past it), and into why[0] what stops it: ground the city does not own, the deep sea, water wider than its bridge, a staircase's corner off... |
| 1154 | 9 | `static void lay(Net n, int a, int s, long x, long y)` | Lays net n's plot (x, y) on arm a's stretch s: counted where nothing else of the net covers it yet (an arm never covers its own new plot: it never turns back), and credited to the piece of the arm. |
| 1172 | 39 | `static boolean start(Net n, Ground g, long ax, long ay, int gateway)` | Chooses net n's hub: the line crossing nearest (ax, ay) that is the city's dry ground, within HUB_REACH cells; false where none is. |
| 1216 | 16 | `static long[] crossingNear(int at, Ground g, long ax, long ay, Pieces pieces, int m)` | The line crossing nearest (ax, ay), {x, y}: both coordinates `at` mod CELL, on the city's dry ground, within HUB_REACH cells, the first in the row-by-row search on a tie (start()'s search); with `pieces` (RI1) only a ... |
| 1234 | 14 | `static int gateArm(Net n, int gateway)` | The spine's arm toward the gateway: -1 when there is none or the net has not started; else the index of the arm of corridor 0 or 1 whose home heading's angle (heading h is h * 45 degrees, x = cos, y = sin, as DX/DY) i... |
| 1260 | 3 | `static boolean grow(Net n, Net other, long target, Ground g, long ax, long ay, int gateway)` | Grows net n toward `target` plots (hw.py's grow()): its hub laid first, then each plot to the shortest arm of the earliest corridor that can still grow - the gateway's arm (gateArm()) before the rest of its corridor -... |
| 1272 | 60 | `static boolean growPiece(Net n, Net other, int p, long target, Ground g, long ax, long ay, int gateway)` | ...piece p's net grown to `target` plots of its own (CL5; count()): only the arms of that piece's corridors, its lines measured from its hub, its wait on the ground its own (stuckAt()). |
| 1339 | 13 | `static List<Integer> spineOrder(Net n, int gate)` | The spine's arms in the order the railway's main line is grown (FR7, batch FR7 slice 3): the gate arm, then the other arm of its corridor, then the other corridor's by index. |
| 1368 | 30 | `static boolean growMainLine(Net n, Net other, long target, Ground g, long ax, long ay, int gateway)` | Grows the railway's main line toward `target` plots (FR7, batch FR7 slice 3): its hub laid first, then the gate arm alone, until it waits - at the city's edge, where the world line takes it on. |
| 1408 | 89 | `static int step(Net n, Net other, int i, Arm a, Ground g, long target, int[] why)` | One step of arm i (hw.py's _step, with the cost rule): STEPPED; WAITS (the city's edge, the sea with no way along it, a T it does not cross, the other net's run along its way); JOINED (it met the net running its own w... |
| 1506 | 3 | `static boolean newCorridor(Net n, Ground g)` | The next corridor (hw.py's _new_corridor()): the parallel line k districts out, k from 1, that crosses the net already laid on the city's ground - at its plot there nearest the hub, an interchange - the nearest of tho... |
| 1511 | 35 | `static boolean newCorridor(Net n, Ground g, int p)` | ...piece p's: the lines measured from its hub, the net those of its corridors' arms, a line "had" when a corridor of this piece is on it. |
| 1548 | 7 | `static boolean before(double d, int kind, long v, long[] p, double d2, int kind2, long v2, long[] p2)` | hw.py's order of candidates (distance, kind - 'col' before 'row' -, line, plot): whether the first comes before the second. |
| 1557 | 3 | `static long[] nearestOnLine(Net n, Ground g, int kind, long v)` | The plot of net n on the row (kind 0) or column (1) at v, on the city's ground, nearest its hub; null for none. |
| 1562 | 49 | `static long[] nearestOnLine(Net n, Ground g, int kind, long v, int piece)` | ...among piece p's arms, nearest its hub (CL5). |

### links: a corridor that opens where no line crosses the net (CL5) (lines 1612-1703)

| line | len | member | says |
|---:|---:|---|---|
| 1615 | 4 | `static boolean hasLine(Net n, int p, int kind, long v)` | Whether piece p of net n has a corridor on the row (kind 0) or column (1) at v already. |
| 1634 | 33 | `static boolean openLink(Net n, Net other, Ground g, int p)` | The next corridor, where no line crosses piece p's net (CL5; the highways': growPiece() calls it when newCorridor() finds none): a LINK corridor, over a way planned by linkWay() from the piece's net to the nearest plo... |
| 1669 | 1 | **type** `record LinkWay(long sx, long sy, int kind, long v, int[][] legs)` | A planned way for a link: where it starts (a plot of the net), the line it ends on (a row, kind 0, or a column, kind 1, at v) and its legs, {heading, steps} each. |
| 1688 | 3 | `static LinkWay linkWay(Net n, Net other, Ground g, int p, long[][] from, int goalKind, long goalV, long[] hub, long most)` | The way a link takes (CL5): a search of the piece's dry ground, from `from` (every plot of the piece's net, or the end of one link arm replanning) to the nearest plot on a line; the way then straightened into legs. |
| 1693 | 10 | `private static LinkWay search(LinkSearch s, Ground g, long[][] from)` | Runs search s from the plots `from` on ground g. |

### (SPD1-L, AP3) a link's search that found no way, kept with what it read (lines 1704-2214)

| line | len | member | says |
|---:|---:|---|---|
| 1725 | 29 | **type** `static final class KeptSearch` | A piece's link search that found no way (SPD1-L, AP3), kept with everything it read, so openLink() runs it again only once something it read has moved. |
| 1732 | 10 | `KeptSearch(Net n, Net other, int p, LinkSearch s, Object ground, long[][] from, long[] hub, long most)` _(in CityRuns.KeptSearch)_ |  |
| 1744 | 9 | `boolean holds(Net n, Net other, Ground g, int p, long[][] from, long[] hub, long most)` _(in CityRuns.KeptSearch)_ | Whether the search, run now with these inputs, reads all it read before: then it finds no way again. |
| 1756 | 10 | `static long[] linesOf(Net n, int p)` | Piece p's lines, {kind, coordinate} by corridor in the order opened: what hasLine() reads for it. |
| 1772 | 35 | `static long[] coverWithin(Net n, long x0, long y0, long x1, long y1)` | What coverer() reads of net n for a plot of [x0, x1] x [y0, y1] (SPD1-L, AP3): whether it has started, its hub, and for each district meeting the box, in order, its bucket's entries and, for each, the stretch it names... |
| 1816 | 234 | **type** `private static final class LinkSearch` | One search for a link's way (linkWay()): its visited plots in a table of open addressing - the plots found in order, each a long key (x in the high word, y in the low) and a byte for the move that found it, the order ... |
| 1839 | 7 | `LinkSearch(Net n, Net other, Ground g, int p, int goalKind, long goalV, long[] hub, long most)` _(in CityRuns.LinkSearch)_ |  |
| 1847 | 3 | `static long key(long x, long y)` _(in CityRuns.LinkSearch)_ |  |
| 1852 | 6 | `int probe(long key)` _(in CityRuns.LinkSearch)_ | The slot key hashes to, probing on: the one holding it, or the empty one it would go in. |
| 1860 | 18 | `void insertAt(int h, long key, byte move)` _(in CityRuns.LinkSearch)_ | Enters key at the empty slot h (from probe()) with its move, growing the table at half full. |
| 1880 | 20 | `boolean dry(long x, long y)` _(in CityRuns.LinkSearch)_ | Whether plot (x, y) is the city's dry ground, read once. |
| 1902 | 3 | `boolean alongOther(long x, long y, long nx, long ny)` _(in CityRuns.LinkSearch)_ | Whether a move from (x, y) to (nx, ny) runs along the other net: both plots are its. |
| 1907 | 15 | `boolean goal(long x, long y)` _(in CityRuns.LinkSearch)_ | Whether plot (x, y), popped, is a goal: sets foundKind and foundV. |
| 1923 | 44 | `LinkWay run(long[] xs, long[] ys)` _(in CityRuns.LinkSearch)_ |  |
| 1969 | 5 | `int parent(int e)` _(in CityRuns.LinkSearch)_ | The entry that found entry e: the plot one step back along its move. |
| 1986 | 22 | `int[][] legs(long[] px, long[] py, int m)` _(in CityRuns.LinkSearch)_ | The path px[0..m], py[0..m] straightened into legs {heading, steps}: from the plot it is at, the farthest later plot of the path that one or two legs reach - an octile way, the 45-degree leg of min(\|dx\|, \|dy\|) steps a... |
| 2010 | 4 | `static int heading(int sx, int sy)` _(in CityRuns.LinkSearch)_ | The heading of the move (sx, sy), each -1, 0 or 1 and not both 0. |
| 2016 | 18 | `int[][] octile(long x, long y, long dx, long dy, int first)` _(in CityRuns.LinkSearch)_ | The octile way from (x, y) by (dx, dy) as one or two legs, or null where neither order is free; `first` is the path's heading there. |
| 2036 | 13 | `boolean free(long x, long y, int h, int steps)` _(in CityRuns.LinkSearch)_ | Whether `steps` steps along heading h from (x, y) are all free: each plot, and a 45-degree step's corner, dry and not covered by the net, and no move along the other net. |
| 2063 | 28 | `static int stepLink(Net n, Net other, int i, Arm a, Ground g, long target)` | Link arm i's next step along its plan (CL5): one plot a step, laid as step() lays it - the witness first, push(), lay() of a 45-degree step's corner and its plot - and HELD where a 45-degree step needs two plots and t... |
| 2093 | 12 | `static boolean planHolds(Ground g, Arm a)` | Whether every plot left of arm a's plan, and each 45-degree step's corner, is still the city's dry ground. |
| 2107 | 10 | `static boolean replan(Net n, Net other, Ground g, Arm a)` | Plans link arm a's way again, from its end to its own corridor's line (the search of linkWay(), one source, the one line); false where it finds none. |
| 2119 | 18 | `static long[][] plotsOf(Net n, int p)` | Piece p's plots as {xs, ys}: its hub's if laid (the home piece's) and every step of its arms and each 45-degree step's corner, in arm order. |
| 2147 | 28 | `static void openLine(Net n, int i, PriorityQueue<Integer> live)` | The link arm i stands on its line: the link stops (growPiece() does not grow it again while it stands there) and the corridor's two arms open, both ways along the line, with an interchange at the meeting. |
| 2177 | 8 | `static void dropMeeting(Net n, int ci)` | Takes off the interchanges of LINK corridor ci past its first (its start's): the meeting with the line, once its link is taken back off the line. |
| 2195 | 19 | `static int openPiece(Net n, long hx, long hy)` | Opens a net on another piece of the city's ground (CL5), from its hub (hx, hy) - a highway line crossing on dry ground: two SPINE corridors of the new piece, the row y = hy and the column x = hx, four arms, and an int... |

### TAKING FROM THE NEWEST END (lines 2215-2370)

| line | len | member | says |
|---:|---:|---|---|
| 2223 | 3 | `static boolean trim(Net n, long target, int gateway)` | Takes net n back to `target` plots, each from the newest end - the latest corridor's longest arm, the gateway's arm after the rest of its corridor, its last step (the reverse of grow()'s order); the hub last. |
| 2239 | 69 | `static boolean trimPiece(Net n, int p, long target, int gateway)` | ...piece p's net taken back to `target` plots of its own (CL5; count()): only its arms, in the reverse of growPiece()'s order - the latest corridor first, in it the longest arm, and the arm that grew first last of its... |
| 2310 | 13 | `static boolean[] lateArms(Net n, int p, int gate)` | The arms taken back after the rest of their corridor (trimPiece()): the gate arm, a piece's hub arm and a LINK corridor's link, which grew first. |
| 2325 | 11 | `static PriorityQueue<Integer> newestQueue(Net n, int p, boolean[] late)` | Piece p's arms that have steps, the newest end first: the latest corridor, in it the late arm last, then the longest, then the higher index. |
| 2338 | 4 | `static boolean corridorEmpty(Net n, int ci)` | Whether every arm of corridor ci has no steps. |
| 2344 | 5 | `static void closeCorridor(Net n, int ci)` | Closes the net's last corridor ci: its arms (not always the net's last: a link's two line arms are laid after the corridors opened since), and its interchanges. |
| 2351 | 19 | `static void rebuildBuckets(Net n)` | Files every stretch of net n again (after a corridor is closed, or the runs read back). |

### THE RAILWAY'S YARDS (lines 2371-2463)

| line | len | member | says |
|---:|---:|---|---|
| 2414 | 10 | `private static int[] tierLengths()` |  |
| 2426 | 3 | `static int tierAlong(int own, int t)` | The footprint's own length along the line, `own`, at tier t: TIER_LENGTHS[t] (never less than the footprint's), the footprint's own at the last. |
| 2431 | 3 | `static boolean sameTier(int own, int t)` | Whether tier t is a length the tier before it already is (so it adds no boxes): a yard whose footprint is already as long as the interior has two tiers. |
| 2440 | 5 | `static int[] boxSize(boolean row, int w, int h, int along)` | A yard's box on a row (its line along x) or a column, `along` plots long, as {w, h}: across the footprint's own across where the length is the footprint's own (a Rail Depot is 8 x 7 whichever way its line runs, as it ... |
| 2447 | 5 | `public int[] yardAsked(int i)` | The footprint yard i was laid for, {w, h}: the size it was asked for, which it keeps whatever length the ground gave it (a yard added to `yards` by hand, as a harness does, was asked for its box's own). |
| 2457 | 6 | `private void addYard(long[] box, int[] asked)` | Lays a yard: its box, and the footprint it was asked for. |

### a yard whose building left stays laid, idle (MF1, 2026-10-28) (lines 2464-2552)

| line | len | member | says |
|---:|---:|---|---|
| 2485 | 1 | `public void setMonth(int month)` | The month the runs are laid in, the map's (CityMap.layRuns()): what an idle yard's time is counted from. |
| 2491 | 1 | `public int yardsActive()` | How many of the yards the model asks for now: the first of them. |
| 2494 | 4 | `public int yardIdleSince(int i)` | The month yard i went idle, or -1 where it is the model's, active (or there is no such yard). |
| 2500 | 3 | `private boolean idleExpired()` | Whether the oldest-idle yard's time is up (idle YARD_IDLE_MONTHS): layRail() runs for it though nothing it is stamped by moved. |
| 2523 | 20 | `private void keepYards(List<int[]> sizes)` | Takes the yards back to the longest run, from the first, that were laid for the sizes the model now asks (FR7 slice 3, 2026-10-18): a Rail Terminal's box and a Rail Depot's are not one size, and until now every yard w... |
| 2545 | 7 | `private void takeYards(int from)` | Takes the yards from index `from` on (the newest last), the witness told of each box first, and the idle months of those that were idle. |

### the station's yard laid short is laid again longer (TN1, 2026-11-21) (lines 2553-2902)

| line | len | member | says |
|---:|---:|---|---|
| 2563 | 5 | `private boolean reweighDue()` | Whether this is a month the station's yard, short of YARD_LONG, is weighed (lengthenStation()): layRail() runs for it though nothing it is stamped by moved. |
| 2584 | 30 | `private void lengthenStation(List<int[]> sizes, Ground g, List<long[]> mines, Pieces pieces, boolean inPieces)` | (TN1) Lays the freight station's yard, the first, again at a longer box where the ground now allows one: of the boxes on the track longer along than its own (the tiers, THE RAILWAY'S YARDS), the nearest a mine that fi... |
| 2616 | 24 | `private long[] stationThroughHub(long[] y, int[] asked, Ground g, List<long[]> mines, List<long[]> others, Pieces pieces, boole...` | A full-length box through the hub that extends the shorter platform and its approach. |
| 2642 | 8 | `private int straightStationArm()` | The gate's straight quarter line through the hub, eligible to grow through the station. |
| 2652 | 33 | `private boolean stationTrack(int gate, long[] box, Ground g)` | Lay the track across a full-length station spanning the hub, with an approach outside its box. |
| 2687 | 5 | `List<long[]> yardSpots(int w, int h, List<long[]> mines)` | Every box a yard could take, the nearest a mine first: the YARD_LONG boxes, then (where none fits, in the order of the tiers) the cell's interior's, then the footprint's own; two a cell the track runs straight through... |
| 2694 | 11 | `private List<long[]> nearestMineFirst(List<long[]> tier, List<long[]> mines)` | One tier's boxes, the nearest a mine first (the hub with no mine): yardSpots()'s order within a tier. |
| 2707 | 12 | `List<long[]> yardSpotsNear(int w, int h, double gx, double gy)` | ...the nearest the point (gx, gy) first (FR7 slice 3: a further yard goes beside a group of works, not beside the mine nearest the hub), the tiers in order as above. |
| 2721 | 9 | `private static List<long[]> sortedBy(List<long[]> out, double[] key)` | The boxes by key, the least first; on a tie the northern, then the western. |
| 2736 | 71 | `private List<List<long[]>> spotsOnTrack(int w, int h)` | Every box a yard of footprint w x h could take on the track, unsorted, by tier (TIERS lists, the longest first): two a cell the track runs straight through on its line, one at either end of it; a siding is no line for... |
| 2813 | 3 | `static void spotsIn(List<long[]> out, long cx, long cy, boolean row, int w, int h, int along)` | A cell's yard boxes across its quarter line (a row's, or a column's), `along` plots long (boxSize()): covering the line across, inside the interior across, at either end of the cell along - from the interior's first p... |
| 2825 | 36 | `List<List<long[]>> spotsOffLine(int w, int h)` | (TN1) The boxes a yard of footprint w x h could take on the spine's straight stretches that run off a cell's quarter line, by tier (TIER_LENGTHS, the longest first; not the footprint's own): spotsOnTrack()'s boxes, ac... |
| 2867 | 17 | `static void spotsIn(List<long[]> out, long cx, long cy, boolean row, int w, int h, int along, int at, boolean far)` | ...across a line `at` plots into the cell (TN1: a stretch of the spine off the quarter line, spotsOffLine()); RAIL_AT is the quarter line. |
| 2886 | 16 | `boolean yardFits(long[] b, Ground g, List<long[]> mines, List<long[]> laid)` | Whether a yard's box is free, the yards `laid` before it: owned dry ground, off the highways and their verges, no other yard's, no mine's site, and (FR7) no siding laid across it. |

### THE RAILWAY'S WAYS: THE MAIN LINE, ITS SIDINGS AND ITS BRANCHES (lines 2903-3556)

| line | len | member | says |
|---:|---:|---|---|
| 2984 | 1 | **type** `private record Way(long sx, long sy, int[][] legs, int plots)` | A way laid for a train: its start plot on the net, its legs {heading, steps}, and the plots it lays. |
| 2987 | 1 | **type** `private record Branch(long px, long py, int heading, int steps, long[] box)` | A branch to a yard: where it leaves the main line, its heading, its steps, and the yard's box. |
| 3007 | 92 | **type** `private final class Ctx` | What one layRail() run builds on demand and its steps share: the bulk works merged where they touch, a grid of every box a way must keep clear of (a city of billions has some two hundred thousand mined sites), the mai... |
| 3018 | 4 | `Ctx(List<long[]> mines, List<long[]> works)` _(in CityRuns.Ctx)_ |  |
| 3024 | 4 | `List<long[]> bulk()` _(in CityRuns.Ctx)_ | The bulk works' boxes, merged where they touch (mergeTouching()). |
| 3030 | 4 | `BoxGrid blocked()` _(in CityRuns.Ctx)_ | Every mine's and works' box, in a grid. |
| 3036 | 4 | `List<long[]> line()` _(in CityRuns.Ctx)_ | The main line's plots a siding or a branch may leave from (linePlots()), as the yards stand now. |
| 3042 | 7 | `Groups groups()` _(in CityRuns.Ctx)_ | The works' groups, served as the yards laid are. |
| 3051 | 4 | `void yardLaid(long[] y)` _(in CityRuns.Ctx)_ | Another yard laid: the line has a box on it, and the groups beside it are served. |
| 3057 | 18 | `long[] nearestMineSpot(int w, int h, Ground g)` _(in CityRuns.Ctx)_ | The next yard box of w x h on the track nearest a mine that fits (yardSpots(), kept for the run: the old rule, each size's list gone through once); null for none. |
| 3082 | 16 | `long[] homeFirstSpot(int w, int h, Ground g, Pieces pieces)` _(in CityRuns.Ctx)_ | (RI1) The first yard's box with the railway on more than one piece: nearestMineSpot()'s order, but the first that fits on home's ground (map piece 0) before any on an island's line; an island's only where home's track... |
| 3115 | 68 | `private void layRail(long trackPlots, List<int[]> sizes, long spurs, Ground g, long rx, long ry, List<long[]> mines, List<long[...` | Lays the railway to the model's track plots, yards and spurs (layTo()'s rail half; each yard YARD_LONG along its line, or as short as the ground allows, THE RAILWAY'S YARDS): the derived arms off, the main line grown ... |
| 3191 | 25 | `private void openRailPieces(Ground g, Pieces pieces, long rx, long ry)` | (RI1) Opens the railway on each map piece but the home piece that has weight and no rail net's hub on it yet (as openPieces() finds that for the highways): its RAIL HUB is the railway line crossing nearest pieces.anch... |
| 3229 | 43 | `private Deal layPieces(long trackPlots, List<int[]> sizes, boolean idle, Ground g, long rx, long ry, Pieces pieces)` | (RI1) The railway's lines on its pieces (the net has more than the home piece), the model's track dealt between them as layHighways() deals the highways (deal(): owners, frozen nets, shares by built weight, the home p... |
| 3274 | 5 | `private boolean[] piecesWithYards(Pieces pieces)` | The map pieces a yard stands on, by the yard box's middle (RI1). |
| 3281 | 4 | `private static void markYard(boolean[] on, Pieces pieces, long[] y)` | ...a yard laid: its map piece has one. |
| 3291 | 12 | `private boolean[] yardedPieces(Deal d, List<int[]> sizes, Pieces pieces)` | (RI1) Whether each piece of the railway holds a yard on its map piece or is dealt a new one this run: the walk islandYardSpot() takes, worked out before the lines grow. |
| 3309 | 12 | `private long[] islandYardSpot(int[] size, Deal d, Pieces pieces, boolean[] on, java.util.Set<Integer> passed, Ground g, Ctx ctx)` | (RI1) The box for a new yard of `size` on the first piece of the railway, in order, whose map piece holds no yard: the first box of yardSpotsNear() the piece's hub whose middle lies on that map piece and that yardFree... |
| 3327 | 31 | `private long railStampOf(long trackPlots, List<int[]> sizes, long spurs, Ground g, long rx, long ry, List<long[]> mines, List<l...` | A hash of everything layRail() reads: the track plots, the yards' sizes, the spurs, the ground's version, the gateway, the hub's seed, the mines and works, and the highways laid. |
| 3368 | 15 | `private void dropWays()` | Takes off what an earlier run laid beyond the main line: the arms of the BRANCH and SIDING corridors and any corridor past the spine's (a net grown before FR7 has them as dead ends), and then the spine's arms past the... |
| 3385 | 3 | `static boolean pieceSpine(Net n, int ci)` | Whether corridor ci is the SPINE of a piece but the home piece (RI1: the railway's pieces' corridors, which dropWays() keeps). |
| 3398 | 17 | `private boolean cleanSpine()` | Takes the spine's arms past the main line's end back to nothing: the main line is the gate arm and, where the gate arm waits at the sea, the arms after it as far as the first that waits anywhere else (spineOrder(), gr... |
| 3426 | 23 | `private boolean cutDeadSpine()` | (RR1) Takes the main line's arms past its gate arm back to the last plot a train's way uses, where none of them reaches the city's edge. |
| 3451 | 9 | `private boolean trainsUse(long x, long y, int arm)` | (RR1) Whether plot (x, y) of spine arm `arm` is one a train's way uses: a yard's, an interchange's, or where an arm of another corridor (a siding, a branch, a quay's spur) leaves it. |
| 3462 | 18 | `private static void stepBack(Net n, int i)` | (RR1) Takes arm i of net n back one step as trimPiece() does - its plot and a 45-degree step's corner seen going, its stretch shorter - but keeps its wait: what stopped it still does. |
| 3482 | 15 | `static long countPlots(Net n)` | The plots of net n: its hub's, if laid, and the union of its arms' (each 45-degree step's corner too). |
| 3504 | 24 | `static void recountPieces(Net n)` | Counts each piece's plots afresh (CL5; piecePlots): the hub's to piece 0, each other plot to the piece of the lowest-index arm covering it. |
| 3530 | 3 | `private void wayCorridors()` | The corridors a branch and a siding belong to, there once a way is laid: placeholders after the spine's two (they run along no line of their own). |
| 3535 | 21 | `private int layWay(int corridor, long sx, long sy, int[][] legs)` | Lays a way from the net's plot (sx, sy) as an arm of `corridor`: each leg's plots, one by one, counted where nothing else of the net has them; the arm's index. |

### boxes: a grid of them, the works merged where they touch, the works in groups (lines 3557-3739)

| line | len | member | says |
|---:|---:|---|---|
| 3563 | 39 | **type** `private static final class BoxGrid` | A grid of boxes {x0, y0, x1, y1} (inclusive) BOX_GRID plots a side: whether one covers a plot, or meets another box. |
| 3567 | 3 | `BoxGrid(List<long[]>...lists)` _(in CityRuns.BoxGrid)_ |  |
| 3571 | 3 | `private static long key(long gx, long gy)` _(in CityRuns.BoxGrid)_ |  |
| 3575 | 7 | `void add(long[] b)` _(in CityRuns.BoxGrid)_ |  |
| 3583 | 6 | `boolean covers(long x, long y)` _(in CityRuns.BoxGrid)_ |  |
| 3591 | 10 | `boolean meets(long x0, long y0, long x1, long y1)` _(in CityRuns.BoxGrid)_ | Whether any box meets the plots x0..x1, y0..y1. |
| 3610 | 44 | `static List<long[]> mergeTouching(List<long[]> boxes)` | The works boxes {x0, y0, x1, y1} with those that touch (a gap of at most one plot between them) merged, transitively, into their bounding box - a large pit on twenty sites is one works. |
| 3656 | 3 | `private static long areaOf(long[] w)` | A works box's plots. |
| 3667 | 72 | **type** `private static final class Groups` | The works' groups (FR7 slice 3): works are one group while their box middles lie within GROUP_LINK of each other, link by link; a group is as large as its boxes' plots, its middle their plots' mean. |
| 3673 | 47 | `Groups(List<long[]> works)` _(in CityRuns.Groups)_ |  |
| 3722 | 10 | `void serve(double x, double y)` _(in CityRuns.Groups)_ | Marks every group within YARD_APART of (x, y) served. |
| 3734 | 4 | `double[] largest()` _(in CityRuns.Groups)_ | The largest group no yard serves, its middle {x, y}; null for none. |

### the sidings (lines 3740-3794)

| line | len | member | says |
|---:|---:|---|---|
| 3755 | 39 | `private void laySidings(long wanted, Ctx ctx, Ground g, long[] budget)` | Lays a siding for each of `wanted` Rail Spurs (FR7, D14): the largest bulk works (by its box's plots) within SIDING_REACH of the main line that has none and that the line does not already touch, a track from the neare... |

### (RLY1) a siding's search reads first the plot that blocked each way last time (lines 3795-4004)

| line | len | member | says |
|---:|---:|---|---|
| 3822 | 3 | `private static long boxKey(long[] w)` | (RLY1) A works box's key in sidingBlocks, its corners mixed: two boxes on one key share hints, which costs a walk and changes no answer. |
| 3832 | 22 | `private Way firstClear(List<long[]> cands, List<long[]> line, Ground g, BoxGrid blocked, int[] was, int[] now, long[] tally)` | (RLY1) The first of the ways `cands` (sidingTo()'s, in its order) whose plots are all free, or null. |
| 3856 | 11 | `private boolean stepBlocked(long px, long py, int[][] legs, int k, Ground g, BoxGrid blocked)` | (RLY1) Whether the k-th plot of a way (1 its first after the start) is blocked (plotBlocked()); false where the way is shorter. |
| 3872 | 15 | `private List<long[]> linePlots()` | The plots of the main line a siding or a branch may leave from, {x, y, axis (0 east-west, 1 north-south)}: the spine's arms past their start plots - (RI1) and those of every other piece of the railway - on a stretch r... |
| 3888 | 4 | `private boolean inAYard(long x, long y)` |  |
| 3894 | 4 | `private static double distanceTo(long[] w, long x, long y)` | The distance from plot (x, y) to a works box {x0, y0, x1, y1}: 0 inside it, else along the axes or the corner. |
| 3907 | 39 | `private Way sidingTo(long[] w, List<long[]> line, Ground g, Ctx ctx, Map<Long, int[]> kept)` | The shortest siding from the line to works w, or null: every plot of the line, its nearest plot beside the box, and the two ways of one turn, in order of length (then straight before turned, then the line's order), th... |
| 3948 | 8 | `private static int[][] legsOf(long px, long py, long ex, long ey, boolean northSouthFirst)` | The legs from (px, py) to (ex, ey): east-west then north-south, or (`northSouthFirst`) the other way; a leg of no length left out. |
| 3958 | 3 | `private boolean wayClear(long px, long py, int[][] legs, Ground g, BoxGrid blocked)` | Whether a way's plots, after its start, are all free (plotBlocked()). |
| 3963 | 13 | `private int blockedAt(long px, long py, int[][] legs, Ground g, BoxGrid blocked)` | (RLY1) The step at which a way is first blocked, walked from its start (1 its first plot after the start), or 0 where every plot is free. |
| 3982 | 5 | `private boolean plotBlocked(long x, long y, Ground g, BoxGrid blocked)` | Whether a way may not run on plot (x, y): it runs only on owned dry ground, in no works' or mine's box, no yard, off every highway's plot and its verge (the plots beside it), and on no track of the net. |
| 3989 | 8 | `public List<long[]> sidings()` | The sidings laid, each {arm index, start x, start y, end x, end y, plots}, in the order laid: the arms of the SIDING corridor with steps. |
| 3999 | 5 | `public int sidingsLaid()` | How many sidings the runs have laid, into mined sites: the Rail Spurs they took (batch FR7 slice 5; the map deals the rest of the spurs to the plans' works, CityMap.sidingsOf()). |

### the quay spur (HB2, 2026-11-09) (lines 4005-4128)

| line | len | member | says |
|---:|---:|---|---|
| 4030 | 5 | `public void setQuayEnds(List<long[]> ends)` | Sets the plots a quay spur may end at ({line, x, y} as QuayRail.ends(), kept as a copy; none by default): one spur a line, laid at the next layTo(). |
| 4037 | 3 | `static boolean endsAtADoor(int c)` | Whether corridor c is a siding's or a quay spur's: a track that ends at a door, and is no line for a yard, no ground for a box and no distance to the net. |
| 4046 | 31 | `private void layQuaySpurs(Ctx ctx, Ground g)` | Lays the quay spurs, one for each line among the ends, in the order of the ends: the shortest clear way (layWay(), checked by wayClear() as a siding's is) from a plot of the main line to one of the line's ends, as the... |
| 4079 | 8 | `public List<long[]> quaySpurs()` | The quay spurs laid, each {arm index, start x, start y, end x, end y, plots}, in the order laid: the arms of the QUAY corridor with steps. |
| 4089 | 5 | `public long quayPlots()` | The plots the quay spurs lay in all: the railway's plots that are no part of the model's track. |
| 4103 | 15 | `public java.util.Set<Long> mainLineCells(int side)` | The cells of a grid of `side` plots a side, each as (cx << 32) ^ (cy & 0xffffffff), whose own plots (not their first row or column, which the districts share) hold a plot of the main line - the spine arms of the corri... |
| 4120 | 8 | `public List<long[]> branches()` | The branches laid, each {arm index, start x, start y, end x, end y, plots}, in the order laid: the arms of the BRANCH corridor with steps. |

### a further yard, and its branch (lines 4129-4321)

| line | len | member | says |
|---:|---:|---|---|
| 4132 | 13 | `private double distanceToNet(double x, double y)` | The distance from the point (x, y) to the railway laid (its hub and its spine's and branches' stretches), the segment each stretch is. |
| 4156 | 26 | `private boolean placeFurther(int[] size, Ground g, Ctx ctx, long[] budget)` | A further yard (FR7): beside the largest group of works a district from every yard laid (Groups.largest()), not beside the mine nearest the hub. |
| 4184 | 16 | `private boolean yardFree(long[] b, Ground g, Ctx ctx)` | yardFits() with the mines' boxes in the run's grid, for the many boxes a further yard weighs. |
| 4207 | 8 | `private void reachYard(long[] yard, Ground g, Ctx ctx, long[] budget)` | The branch for a yard laid already that the track does not reach (the branches are laid afresh with the rest): the shortest straight arm off the main line to its box, paid for out of `budget`; none if the yard has tra... |
| 4223 | 8 | `private Branch bestBranch(int w, int h, double gx, double gy, Ground g, Ctx ctx, long budget)` | The best branch to a new yard of w x h beside the point (gx, gy): from each plot of the main line whose cross line is a railway line (RAIL_AT), along that line toward the point, to a yard box in the cells beside the p... |
| 4233 | 27 | `private Branch bestBranchAt(int w, int h, int tier, double gx, double gy, Ground g, Ctx ctx, long budget)` | ...at one tier (tierAlong()): the yard boxes of that length only; null where none is free, within `budget` and reached by a branch. |
| 4262 | 21 | `private Branch branchTo(long[] box, Ground g, Ctx ctx)` | The shortest branch to a yard's box from the main line, or null: from a plot of the line on a railway line through the box, along it, as branchSteps() clears. |
| 4291 | 24 | `private int branchSteps(long px, long py, int heading, long[] box, Ground g, BoxGrid blocked)` | The steps of a branch from (px, py) along `heading` to the far edge of a yard's box, or -1: the box wholly beyond the plot, its line through it, and every plot owned dry ground, in no mine's or works' box nor another ... |
| 4317 | 4 | `private boolean trackIn(long[] box)` | Whether any plot of the box holds track of the net. |

### THE MAIN LINE (0.8.1, batch FR0; spec-freight 4.2, D14) (lines 4322-4565)

| line | len | member | says |
|---:|---:|---|---|
| 4334 | 12 | `public long[] freightStation()` | The freight station: the yard nearest the rail net's main arm's end (mainArm(): the arm the railway's world line leaves from, else the gate arm; its x, y), by the yard box's middle, the first in yards' order on a tie. |
| 4354 | 23 | `private long[] findStation()` | The freight station found afresh (freightStation()'s rule). |
| 4379 | 13 | `private long[] anchorInYard(long[] y)` | The rail net's plot inside a freight station's box nearest its middle; null when the box has none. |
| 4398 | 29 | `static int[] locate(Net n, long x, long y)` | The arm and step of the lowest-index arm of n covering plot (x, y); null if none. |
| 4441 | 16 | `static List<int[]> chain(Net n, int a, int k)` | The arms from step k of arm a back toward the hub, as {arm, step}: a's first, then each next the arm and step its predecessor starts on (locate() of its start plot), ending on an arm of corridor 0 or 1. |
| 4470 | 45 | `public List<int[]> mainLine()` | The main line as ranges of steps, each {arm, from, to} inclusive (step 0 an arm's start plot). |
| 4521 | 44 | `private static long mainInto(Arm a, int from, int to, long x0, long y0, int w, int h, byte[] marks, boolean doubleMain)` | Marks one main-line range's plots inside the box with M_MAIN, and with M_DOUBLE where doubleMain; returns a hash of the range when any of it lies in the box, else 0. |

### the trains' way (0.8.2, batch FR1; spec-freight 4.4) (lines 4566-4737)

| line | len | member | says |
|---:|---:|---|---|
| 4583 | 5 | `public double[][] wayTo(long[] yard)` | The railway's way from its main arm's end (mainArm(): the arm the railway's world line leaves from, else the gate arm) to a yard, as points in plots, each a plot's middle, at the ends and every turn: in along the main... |
| 4595 | 3 | `public double[][] wayToPlot(long px, long py)` | ...to a plot of the net (FR7 slice 3): the way wayTo() finds to a yard's anchor, to any plot - the end of a siding, where a bulk unit train runs straight in from the world line without a yard. |
| 4606 | 38 | `public double[][] wayOn(Net n, int fromArm, long px, long py)` | ...on any net, from the end of arm fromArm (FR5, slice B: the trucks' highway way is this walk on the highways net, from the arm its world line leaves from): wayToPlot() is wayOn(rail, mainArm(), px, py) exactly. |
| 4652 | 3 | `public double[][] highwayWayTo(int fromArm, long px, long py)` | The highways' way from the end of arm fromArm (the arm their world line leaves the city's ground from) to a plot of the highways net, as wayToPlot() finds the railway's (FR5, slice B: the trucks' routes): wayOn(highwa... |
| 4664 | 16 | `public List<double[][]> highwayPolylines()` | The highways' arms as polylines (FX5 slice D), each {xs, ys} in plots: the points of the arm at its ends and at every turn (armPoints()) at the middles of their plots (x + 0.5, y + 0.5), the corners the map rounds wit... |
| 4687 | 9 | `public List<long[]> highwayRamps()` | The highways' ramps at their arms' ends (fill() marks one at each arm that has steps): {x, y, the arm's index} in plots, in the arms' order; none while the highways reach no street (highwaysReach()). |
| 4705 | 5 | `public List<long[]> waitingEnds()` | (RR1) The ramps among highwayRamps() at the ends of arms that wait at the city's own water (stoppedBy SEA: the sea, or water wider than the net bridges), {x, y, the arm's index}: such an arm grows on only if the groun... |
| 4712 | 10 | `static void armPoints(Arm a, int from, int to, List<long[]> out)` | Adds to out arm a's plots at steps from and to (from <= to) and at every turn between, in the order of its steps. |
| 4724 | 13 | `static long[] plotAt(Arm a, int k)` | The plot at step k of arm a: its start at 0, its end at a.steps and past. |

### THE MONTH: TO THE MODEL'S COUNTS (lines 4738-4965)

| line | len | member | says |
|---:|---:|---|---|
| 4751 | 5 | `public boolean layTo(long highwayPlots, long trackPlots, int yardCount, int yardW, int yardH, Ground g, long fx, long fy, long ...` | Lays the runs to the model's plots of highway and of track, and its yards (w x h each), over the ground: the highways grown, or taken back from their newest end, from the founding site (fx, fy); the railway laid from ... |
| 4763 | 4 | `public boolean layTo(long highwayPlots, long trackPlots, List<int[]> yardSizes, long spurs, Ground g, long fx, long fy, long rx...` | ...with a yard of its own size each (`yardSizes`, {w, h} in the order the map lays them: Rail Terminals, then Rail Depots), `spurs` Rail Spurs, each a siding into a bulk works, and the bulk works' boxes `works`, each ... |
| 4778 | 13 | `public boolean layTo(long highwayPlots, long trackPlots, List<int[]> yardSizes, long spurs, Ground g, long fx, long fy, long rx...` | ...with the city's ground in pieces (CL5; ONE_PIECE for none): the highways are dealt between the pieces that hold buildings, each with a net of its own from its own hub (layHighways()). |
| 4814 | 42 | `private void layHighways(long plots, Ground g, long fx, long fy, Pieces pieces)` | The highways to the model's `plots`, dealt between the city's pieces of ground (CL5). |
| 4858 | 6 | **type** `private static final class Deal` | A net's `plots` dealt between its pieces (deal()): each piece's map piece, whether it owns it, and its target. |
| 4871 | 49 | `private static Deal deal(Net n, long plots, Pieces pieces)` | (CL5; RI1 lifted it out of layHighways() for layRail() to deal the railway as the highways are) Net n's `plots` dealt between its pieces: each map piece's OWNER is the oldest net whose hub lies on it, and a net that i... |
| 4926 | 17 | `private static void openPieces(Net n, Ground g, Pieces pieces)` | Opens a net for each map piece but the home piece (piece 0) that has weight and a hub on dry ground of its own, and none yet: no net's hub lies on it already (openPiece()). |
| 4945 | 20 | `long signature()` | A hash of everything laid. |

### LONG BRIDGES (ET6, 2026-10-26; docs/studies/spec-earth2-terrain.md 6.5 and 6.6) (lines 4966-5239)

| line | len | member | says |
|---:|---:|---|---|
| 5019 | 19 | **type** `static final class Bridge` | One long bridge that stands (ET6): its kind, its corners as the map was handed them, its legs as the stretches of an Arm, a hash of it and the box of plots it lies in. |
| 5025 | 12 | `Bridge(int kind, long[] corners, Arm path)` _(in CityRuns.Bridge)_ |  |
| 5052 | 5 | `static long hashOf(int kind, long[] corners)` | A hash of a bridge: its kind and its corners, each plot in order. |
| 5062 | 6 | `static long stampOf(List<CityMap.BridgeRun> list)` | A stamp of a list of bridges the map is handed: the sum of their hashes, so that the same bridges in another order are the same stamp, mixed with how many; 0 for none (null or empty), and never 0 for any. |
| 5070 | 4 | `static int headingOf(long sx, long sy)` | The heading (0 to 7) of a step of (sx, sy), each -1, 0 or 1 and not both 0: its index in DX and DY. |
| 5080 | 27 | `static Bridge bridgeOf(CityMap.BridgeRun r)` | The bridge a run is, or null when it is no path: a kind that is not one, fewer than two corners, a leg that stands still or is off the eight headings (a leg runs from one corner to the next along a row, a column or a ... |
| 5115 | 23 | `public boolean setBridges(List<CityMap.BridgeRun> list)` | Hands the runs the long bridges that stand (ET6): the bridges laid before are replaced by these, each laid whole. |
| 5140 | 5 | `private void sawBridge(Bridge b)` | Tells the witness that every district a highway's or a railway's bridge lies in is about to change (a road bridge's ground is not dated). |
| 5147 | 1 | `public int bridgeCount()` | How many long bridges stand. |
| 5150 | 1 | `public boolean roadBridges()` | Whether a road bridge stands. |
| 5153 | 5 | `public int bridgeCount(int kind)` | ...of a kind (BRIDGE_ROAD, BRIDGE_HIGHWAY or BRIDGE_RAIL). |
| 5160 | 1 | `public long bridgeStamp()` | The stamp of the bridges that stand, 0 for none: what CityMap folds into its sidecar's land stamp. |
| 5163 | 1 | `public int bridgesRefused()` | How many runs the map handed were no path, and are not laid. |
| 5166 | 8 | `public boolean onBridge(int kind, long x, long y)` | Whether a bridge of the kind stands on plot (x, y): one of its stretches' plots, a 45-degree step's corner or its first landing. |
| 5176 | 4 | `public boolean bridgeNear(int kind, long x0, long y0, long w, long h)` | Whether a bridge of the kind lies in the box of plots w x h from (x0, y0) (by its own box: it may still miss the plots). |
| 5186 | 27 | `private long bridgesInto(long x0, long y0, int w, int h, byte[] fixed, byte[] marks, boolean roadGround)` | The bridges' plots in the box, into fixed (fill()): a highway's F_HIGHWAY and a railway's F_RAIL, mixed with what the nets laid there as put() mixes any two; a road bridge's only when `roadGround` and only on a plot n... |
| 5215 | 15 | `private long bridgesHash(long x0, long y0, int w, int h)` | A hash of the bridges' stretches in the box, of every kind and without laying them: frameHash()'s part; 0 where no bridge has a plot in the box. |
| 5232 | 7 | `private static boolean reaches(Arm a, int s, long x0, long y0, int w, int h)` | Whether stretch s of a bridge's path may put a plot in the box: range() clips a straight stretch along its heading alone, so the row or column it runs in is tested here. |

### READING THEM: A BOX OF PLOTS (lines 5240-5496)

| line | len | member | says |
|---:|---:|---|---|
| 5254 | 3 | `public long fill(long x0, long y0, int w, int h, byte[] fixed, byte[] marks, boolean yardsOver)` | What the runs lay on the w x h plots from world plot (x0, y0), row by row: into fixed, F_HIGHWAY, F_RAIL, F_RAIL_OVER (the railway over a highway) and, `yardsOver`, F_YARD over every plot of a yard (a plan's ground: n... |
| 5264 | 3 | `public long fill(long x0, long y0, int w, int h, byte[] fixed, byte[] marks, boolean yardsOver, boolean reserves)` | ...with or without the interchanges' reserves (F_RESERVE; THE RUNS DATED, batch FX7): the reserves are derived from the runs, the ground and the works about them and found when asked, so the map's dated record of what... |
| 5273 | 80 | `public long fill(long x0, long y0, int w, int h, byte[] fixed, byte[] marks, boolean yardsOver, boolean reserves, boolean reach)` | ...and with the highways filled in as if highwaysReach() were `reach` (batch FX7): what the runs lay today, as they were drawn the month before the highways first reached a street, or the month they ceased to. |
| 5361 | 37 | `public long frameHash(long x0, long y0, int w, int h)` | A hash of what the runs lay on the w x h plots from (x0, y0) - each stretch's steps there, the hub, the arms' ends (their ramps), the yards - without drawing them: what a district's plan is kept against (CityMap.ownSt... |
| 5400 | 14 | `static long[] range(Arm a, int s, long x0, long y0, int w, int h)` | The steps of stretch s of arm a whose plots (or corners) may fall in the box: {first, last}; first > last for none. |
| 5415 | 6 | `private static void put(byte[] fixed, int w, long x, long y, byte code)` |  |
| 5423 | 34 | `private static long stretchInto(Net n, Arm a, int s, long x0, long y0, int w, int h, byte[] fixed, byte[] marks, byte code)` | One stretch's plots inside the box, into fixed and marks; a hash of its part there. |
| 5459 | 3 | `static int diagCode(int h)` | A 45-degree heading's two bits: south-east 0, south-west 1, north-west 2, north-east 3. |
| 5464 | 7 | `public byte at(long x, long y)` | What the runs carry at world plot (x, y): F_YARD, F_RAIL_OVER, F_HIGHWAY, F_RAIL, or 0 - no highway while the net reaches no street (highwaysReach(), FX2). |
| 5478 | 7 | `public List<long[]> highwayDistricts()` | The districts the highways' stretches are filed under (batch FX7, THE RUNS DATED), each {world column, world row} (plot / CityMap.DISTRICT, rounded down): every district a highway plot lies in, and - after a net was t... |
| 5487 | 9 | `public boolean highwaysNear(long wx, long wy)` | Whether a highway stretch is filed under world district (wx, wy) or one of the eight beside it (batch UP5, THE RESERVES DATED): where an interchange's reserve can lie. |

### THE SIDECAR (lines 5497-5709)

| line | len | member | says |
|---:|---:|---|---|
| 5502 | 3 | `public int runs()` | The sidecar's count of runs: the arms of both nets, and one for the yards (0: none laid). |
| 5507 | 3 | `void write(DataOutputStream out) throws IOException` | Writes the runs after their count (CityMap's FORMAT 5): each net's hub, corridors, arms stretch by stretch and interchanges; the yards (and since FORMAT 10 the footprints they were laid for); what was short. |
| 5520 | 54 | `void write(DataOutputStream out, int format) throws IOException` | ...in the sidecar format given: from FORMAT 10 (FX5 Y1) each yard's box is followed, after all the boxes, by the footprint it was laid for, two ints (w, h) each - the size it was asked for, which a box laid long or sh... |
| 5576 | 3 | `static CityRuns read(DataInputStream in) throws IOException` | The runs write() wrote, read back; null when they do not add up. |
| 5581 | 100 | `static CityRuns read(DataInputStream in, int format) throws IOException` | ...from a sidecar of the format given: before FORMAT 10 a yard's footprint is its box's own width and height, as it was laid then; before FORMAT 12 the net is one piece (CL5); before FORMAT 13 each arm reads as stoppe... |
| 5683 | 26 | `public boolean same(CityRuns o)` | Whether two cities' runs are the same: the gateway, each net's hub, plots, corridors and arms stretch for stretch, and the yards. |

