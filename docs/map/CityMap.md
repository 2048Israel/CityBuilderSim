# CityMap.java - 12,443 lines · 631 methods · 79 constants · model

`ham/citybuildersim/CityMap.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The city map's data: the city's buildings counted by type in each 7.68 km district of its land, placed month by month so nothing placed ever moves, each district's street plan kept for the painter with what it cannot hold carried to the next, the city's highways and railway laid on corridors across it, one drawn building for each the model has, summed up a pyramid, each built district's picture drawn with its plan for the far view (0.7.128), and written beside the save as a sidecar - what the tile painter paints the city from.
> 
> WHY THIS EXISTS (0.7.60, batch J3; the project's spec-land.md 2.5). The
> model counts buildings by type and nothing else: a city of ten billion has
> 279 million of them and no places. Jerus's mockup placed every building on
> a 30 m plot as it grew; stored that way a 10B city is gigabytes. So the map
> keeps counts by type in districts of 256 x 256 plots - 29,929 of them at
> 10B, 10.8 MB - and paints a tile from its district's counts when the screen
> needs it (TilePainter), so its cost follows the screen, never the
> population. NOTHING IN THE MODEL READS IT.
> 
> A DISTRICT holds its free plots - owned and buildable (World.buildable(),
> since ET2: dry, flat or foothill), a resource's sites among
> them (a mine or well takes its own site's; the painter builds on a site
> last) - counted plot by plot on each of its tiles since 0.7.64 (32 x 32
> samples before), recounted in every district a purchase touches; the
> ground its buildings use (a type's land / 9,687.5 sq ft a plot) and the
> whole plots they are drawn on (BuildingVisual.cells(), roads by their own
> plots); its owned sites of each SITED resource's types of field (iron's
> and oil's until 0.8.0: SLOTS); and its count of every type.
> 
> EACH MONTH, ONCE CONSTRUCTION COMPLETES (reconcile(), star 12): each type's
> change is placed - new buildings into the first district with room for
> their whole plots,
> districts tried nearest the founding site first, but farms, utilities,
> mines and wells, the railway and the car plants farthest first; removals in
> reverse - and nothing placed ever moves. Running totals and a cursor each
> way keep a month's work to the districts it changes: measured 0.76 ms a
> month at 10B in the design. Mines and wells are the exception the design
> names: they stand on their resource's sites, the first in acquisition order
> (the centre, then each purchase) not worked out, so they go to the
> districts holding those sites - since 0.8.0 every works on a SITED
> resource, by the type of its field and on as many sites as it takes
> (THE WORKS ON THEIR SITES BY TYPE).
> 
> CANONICALLY (canonical()), for a save with no sidecar, a lost one or one
> that does not match: each type in proportion in every district, inner
> first, the remainders by largest remainder - exact. The picture shifts
> once.
> 
> THE DRAWN PLANS (0.7.88, batch RD2; the deal of 0.7.64 to 0.7.87 before
> them, which dealt a district's buildings and road plots onto its tiles
> for each to grow its own roads): each district is painted from its
> street plan (DistrictPlan) - its streets with the model's road as their
> surface, a box for every building - kept for the last PLANS_KEPT districts
> asked and made away from the screen's thread; what a district's plan
> cannot hold goes to the next district in the map's order, and what none
> can is packed at the city's edge, beside a street since MF1 (R7). A city is drawn
> as what it has, not more, not less (Jerus, 2026-10-07). Since 0.7.89 the
> order is cut into bands of CHAIN_BAND districts (THE CHAIN'S BANDS), so a
> screen at the edge of a city of ten billion plans one band, not the city;
> a city of CHAIN_BAND districts or fewer is one band, drawn as before. Since
> MB1 the bands are cut of the chain's own order (chainOrder()), by the rank of
> a district's first purchase, not of the map's order, so a district bought
> nearer the site than some on the map joins the last band and moves no other.
> Since 0.8.14 (batch CL3) a district's plan places its buildings in the
> order its LOG has them (THE SIDECAR, below; DistrictPlan's THE ORDER OF
> ARRIVAL), since 0.8.16 (batch FX6) on its ground as the city bought it
> (DistrictPlan's THE GROUND BOUGHT), so what is placed never moves; and a
> district is full at PLAN_FILL of its owned plots.
> ... (62 more lines in the source)

**Uses:** [World](World.md) (406), [DistrictPlan](DistrictPlan.md) (135), [CityShore](CityShore.md) (113), [TilePainter](TilePainter.md) (105), [BuildingVisual](BuildingVisual.md) (87), [CityRuns](CityRuns.md) (82), [Resource](Resource.md) (44), [CityLand](CityLand.md) (28), [TrackCurves](TrackCurves.md) (27), [TrainSchedule](TrainSchedule.md) (22), [Deposit](Deposit.md) (19), [LandGrid](LandGrid.md) (16), [Landmasses](Landmasses.md) (15), [TruckSchedule](TruckSchedule.md) (15), [SeaRoutes](SeaRoutes.md) (14), [DistrictPicture](DistrictPicture.md) (12), [TileRaster](TileRaster.md) (12), [BoatSchedule](BoatSchedule.md) (9), [InterchangeGround](InterchangeGround.md) (6), [QuayRail](QuayRail.md) (5), [SeaLanes](SeaLanes.md) (5), [LandParcel](LandParcel.md) (4), [MapSiteHistory](MapSiteHistory.md) (3), [TileGround](TileGround.md) (2), [Gateways](Gateways.md) (2), [BuildingType](BuildingType.md) (1), [Pieces](Pieces.md) (1)

**Used by (48):** [BridgeCheck](BridgeCheck.md), [BridgeMapCheck](BridgeMapCheck.md), [CityRuns](CityRuns.md), [CrossingCheck](CrossingCheck.md), [DistrictPicture](DistrictPicture.md), [DistrictPlan](DistrictPlan.md), [EarthTerrainCheck](EarthTerrainCheck.md), [Game](Game.md), [GatewayCheck](GatewayCheck.md), [HarbourRenders](HarbourRenders.md), [InputLog](InputLog.md), [InputRecorder](InputRecorder.md), [InputTimeline](InputTimeline.md), [IslandNetCheck](IslandNetCheck.md), [IslandRailCheck](IslandRailCheck.md), [IslandRailRenders](IslandRailRenders.md), [LandMap](LandMap.md), [LandmassCheck](LandmassCheck.md), [LongPlaytest](LongPlaytest.md), [MainLineCheck](MainLineCheck.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MapLenses](MapLenses.md), [MapLit](MapLit.md), [MapSiteHistory](MapSiteHistory.md), [MapTiles](MapTiles.md), [MapView](MapView.md), [MiniMapFrame](MiniMapFrame.md), [NightMap](NightMap.md), [NightPictures](NightPictures.md), [PlanCheck](PlanCheck.md), [RailDrawCheck](RailDrawCheck.md), [ReadPathCheck](ReadPathCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayMode](ReplayMode.md), [ReplayMoveProbe](ReplayMoveProbe.md), [RunRenders](RunRenders.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [SavedBackups](SavedBackups.md), [SlopeCheck](SlopeCheck.md), [SlopeRenders](SlopeRenders.md), [SteadyBench](SteadyBench.md), [TilePainter](TilePainter.md), [TruckRouteCheck](TruckRouteCheck.md), [TruckSchedule](TruckSchedule.md)

## Sections

| line | section |
|---:|---|
| 150 | THE GEOMETRY |
| 250 | A DISTRICT |
| 521 | THE STATE |
| 633 | BUILDING ONE: CANONICALLY, FROM A SIDECAR, OR A HARNESS'S SQUARE |
| 804 | · THE ROOM TREE (UP8, 2026-11-08) |
| 965 | MEASURING THE GROUND: OWNED DRY PLOTS |
| 1253 | THE LAND CHANGED: A PURCHASE, OR THE LAND DRAWN AGAIN |
| 1301 | PLACING: THE MONTH'S CHANGE, AND THE CANONICAL ALLOCATION |
| 1492 | · ROADS FOLLOW THEIR BUILDINGS (0.7.72, batch N3) |
| 2083 | MINES AND WELLS ON THEIR SITES (spec-land 2.4, 2.5) |
| 2658 | THE DRAWN PLANS: EVERY DISTRICT FROM ITS STREET PLAN (0.7.88, batch |
| 3425 | · UP9-A: the lazy try backs off (2026-11-09) |
| 4884 | THE DISTRICT PICTURES (0.7.128, batch MM1; docs/studies/spec-globe.md |
| 4989 | THE RUNS: THE CITY'S HIGHWAYS AND RAILWAY ON CORRIDORS (0.7.89, batch |
| 5039 | · UP9-B: the reserves' guard moves with the mines and the works (2026-11-09) |
| 5082 | · UP9-C: the digest kept by district (2026-11-09) |
| 5376 | THE TRAINS' ROUTES (0.8.2, batch FR1; spec-freight 4.4, D16) |
| 5950 | · the plans' sidings' trains (MF1, 2026-10-28) |
| 5995 | THE TRUCKS' ROUTES (0.8.8, batch FR5; spec-freight 4.7, D21) |
| 6192 | · the trips (batch FR9) |
| 6865 | THE CITY'S GROUND IN PIECES (batch CL5, slice B) |
| 7747 | · the Rail Spurs the runs' sidings left: dealt to the plans' works (batch FR7 slice 5, D14) |
| 7903 | THE SHORE: TERMINALS AND TANK FARMS AT THE WATER (0.7.97, batch O13; |
| 8680 | · THE HARBOUR (MF1, 2026-10-28) |
| 9047 | THE OIL AT SEA (0.7.97, batch O13; docs/studies/spec-oil.md 2.12, the |
| 9092 | THE ISLAND RULE ON THE MAP (ET5, 2026-10-25) |
| 9395 | LONG BRIDGES ON THE MAP (ET6, 2026-10-26; docs/studies/spec-earth2-terrain.md 6.5 and 6.6) |
| 9505 | THE SEA ROUTES (0.7.97, batch O13; spec-roads-and-ports.md 4.1) |
| 9663 | A TILE'S INPUTS FOR THE PAINTER |
| 9689 | WHAT STANDS WHERE (UX5, 2026-11-30; docs/queue/UX5.md) |
| 10917 | THE RUNS DATED (batch FX7, 0.8.24) |
| 11158 | · THE RESERVES DATED (batch UP5, FX7's star 2) |
| 11455 | THE DISTRICT PLAN'S INPUTS (0.7.87, batch RD1; the project's |
| 11480 | · THE WALL WAYS DATED (DM2) |
| 11763 | ZONES BY DISTRICT (0.8.0, batch I14; docs/studies/spec-zoning.md 4: |
| 11834 | THE PYRAMID (spec-land 2.5): TEN CLASSES, USED AND OWNED, 2 x 2 |
| 11966 | THE SIDECAR (spec-land 2.5) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 155 | `CityMap.DISTRICT` | `World.DISTRICT` | Plots on a district's side: World.DISTRICT, 256 (7.68 km). |
| 162 | `CityMap.RECORD_PLOTS` | `1<<(Integer.SIZE - 1 - 8)` | The plots a journal record's plot field may number while the record stays a positive int: 1 << 23, an int's 31 value bits less the 8 of a run record's kinds (`plot << 8 \| before << 4 \| after`, jRec and the plan's fixe... |
| 174 | `CityMap.DISTRICT_MOST` | `(int) Math.sqrt(RECORD_PLOTS) - 1` | The longest side a district may have while the map's journals keep a plot in an int: 2,895 plots, worked out from the plan's frame, not the district: fixedLogInto() packs the frame's plots, DISTRICT + 1 a side (Distri... |
| 181 | `CityMap.TILES_A_SIDE` | `DISTRICT / World.TILE` | Tiles on a district's side: 8. |
| 184 | `CityMap.TILES` | `TILES_A_SIDE * TILES_A_SIDE` | Tiles in a district: 64. |
| 187 | `CityMap.HALF_SQ_FT_PER_PLOT` | `Math.round(2 * BuildingVisual.SQ_FT_PER_PLOT)` | Half square feet in a plot: 9,687.5 sq ft twice, so a district's room and use are whole numbers and a month's change is exact however it is added up. |
| 190 | `CityMap.MIN_ROOM` | `1` | A district with less room than this many whole plots is passed by the cursors: one, the least a building is drawn on (0.7.64; half a plot of ground before). |
| 193 | `CityMap.PLAN_FILL` | `0.68` | The share of a district's owned plots its buildings' boxes may take: 0.68 (CL3), a full plan's boxes over its ground on Jerus's densest districts (the CL1 study, section 5.3) - so a district is full where its plan is,... |
| 196 | `CityMap.NO_LOG` | `new int [ 0 ]` | A district's empty log: the one array every district without records shares. |
| 199 | `CityMap.TOUCHED_MAX` | `8` | How many types a district notes as changed between two logs (District.touch()) before the log compares them all: 8. |
| 202 | `CityMap.SITED` | `{ Resource.IRON, Resource.OIL, Resource.COAL, Resource.STONE, Resource.COPPER...` | The resources a district counts its owned sites of, and mines and wells stand on: iron and oil (spec-land 2.5); since 0.8.0 (batch I14) coal, stone and copper after them, every resource a works on dry ground stands on... |
| 205 | `CityMap.SLOTS` |  | The site slots (0.8.0, batch I14): each SITED resource's types of field in Resource.typesOf()'s order - iron's hematite and magnetite, oil's one, coal's thermal and coking, stone's limestone and hard rock, copper's su... |
| 208 | `CityMap.SLOT_RESOURCE` |  | ...each slot's resource... |
| 211 | `CityMap.SLOT_TYPE` |  | ...and its type of field. |
| 223 | `CityMap.OLD_SITED` | `2` | The sites a district the sidecar wrote before FORMAT 7: iron's and oil's, SITED's until 0.8.0. |
| 226 | `CityMap.SITE_LISTS_KEPT` | `64` | How many districts' lists of sites are kept: 64. |
| 229 | `CityMap.COARSE_ABOVE` | `1024` | Above this many districts under the land's box, a canonical build looks at the ground coarsely first and measures only districts with land in or beside them: 1,024 (a box 246 km across). |
| 232 | `CityMap.COARSE_STRIDE` | `32` | The coarse look's stride, in plots: 32, a sample a tile. |
| 235 | `CityMap.MAGIC` | `0x434D4150` | The sidecar's magic: "CMAP". |
| 242 | `CityMap.FORMAT` | `16` | The sidecar's current format: 16 (DM2), with district counts and arrival logs, runs, shore works and gateway, dated run and wall journals, first-batch site/yard/shore exclusions, and compact site-mask histories. |
| 245 | `CityMap.OLDEST_READ` | `16` | The oldest sidecar read: FORMAT 16 (DM2); earlier maps lack the source history needed to replay dated walls faithfully. |
| 248 | `CityMap.STAMP_AT` | `4 + 4 + 8 + 4` | Where the stamp sits in the sidecar's raw bytes: after the magic, the format, the seed and the month. |
| 1028 | `CityMap.NONE` | `0, SOME = 1, ALL = 2` |  |
| 1788 | `CityMap.CAMPUS_REACH` | `64` | The most districts a works group's units may stand across, in the map's order, and still have a campus a new one goes to first: 64 (0.8.0) - past it, a city whose works of a group stand in every district (a city of bi... |
| 2260 | `CityMap.DISTRICT_ORDER` | `Comparator.comparingDouble((District d) -> d.order).thenComparingInt(d -> d.d...` | Nearest the founding site first, then north to south, west to east. |
| 2712 | `CityMap.PLANS_KEPT` | `64` | How many districts' plans are kept, packed for the painter (Drawn): 64, as the deals and road tiles were (spec 2.9) - each tile's street rows once a pattern and four bytes a building (RD1's plan was 140 KB as District... |
| 2715 | `CityMap.PACKED_BIT` | `1<<20` | A packed box's flag (Drawn.boxes): drawn dimmed, R7's packing at the city's edge (since MF1 beside a street). |
| 2718 | `CityMap.SIDING_END_BIT` | `1<<24` | A siding plot of a Drawn (Drawn.siding) whose bit this is: the siding's first, beside the works' box, where its loading shed stands (batch FR7 slice 5). |
| 2721 | `CityMap.AVENUE_MARK_SHIFT` | `17` | Where a Drawn avenue plot's mark starts (Drawn.avenue): above the frame's plot, which is under 2^17 (a frame has 66,049 of them). |
| 2724 | `CityMap.CURVE_BAND_BIT` | `1<<20` | A band plot of a DrawnCurve (DrawnCurve.plots) whose bit this is: a plot the curve's band reaches that is not its own. |
| 2781 | `CityMap.BOX_TYPE_SHIFT` | `21` | Where a Drawn box's type id starts: above the box's 20 bits and PACKED_BIT, eleven bits for ids under 2,048 (buildings.json's ids are under 128). |
| 3220 | `CityMap.M_WEST` | `0, M_NORTH = 1, M_EAST = 2, M_SOUTH = 3, M_PARTED = 4` | A plan frame's edges' street codes (Link.margins): its west column (x 0) and north row (y 0), its east column (x 256, the next district's first) and south row (y 256), each 257 long; and M_PARTED, a byte along them wi... |
| 3241 | `CityMap.AROUND` | `{ { 0, - 1 }, { 1, 0 }, { 0, 1 }, { - 1, 0 }, { - 1, - 1 }, { 1, - 1 }, { 1, ...` | The eight districts about one, by offset {dx, dy}: north, east, south, west, then north-west, north-east, south-east, south-west - the order of a frame's seam parts (DistrictPlan.Input.surfaces). |
| 3244 | `CityMap.CORNER_DIRS` | `{ { 3, 0, 4 }, { 1, 0, 5 }, { 1, 2, 6 }, { 3, 2, 7 } }` | Each corner seam part's districts sharing it besides its own, as AROUND's directions: north-west, north-east, south-east, south-west. |
| 3401 | `CityMap.CHAIN_BAND` | `128` | THE CHAIN'S BANDS (0.7.89, batch RD3). |
| 3404 | `CityMap.BANDS_KEPT` | `16` | The bands whose links are kept, the last used: 16 (2,048 districts' links, about 4 MB) - a band let go is planned again when a screen asks for it. |
| 4476 | `CityMap.LAID_MOST` | `TilePainter.JUNCTION_APART` | The longest street laid to a packed building, in plots: 8, one lattice width (MF1). |
| 4479 | `CityMap.AGAINST` | `0, REACHED = 1, LAID = 2, FIELD = 3, WAYS = 4` | The ways a packed building may stand, in the order they are tried: against a street (within a plot of one, across corners), within REACH of one, with a street laid to it, or - none of these held it, its district havin... |
| 4482 | `CityMap.INTERIOR_MOST` | `World.TILE - 1` | A tile's interior holds a box no larger than this a side: 31 plots, off its arterial lines. |
| 4485 | `CityMap.LAID_CODE` | `(byte) DistrictPlan.TRACK` | The code a laid street is drawn with: an unmade street (TRACK), no width. |
| 4901 | `CityMap.PICTURES_KEPT` | `128` | How many districts' pictures are kept, the last used: 128 (star MM1-2) - a far view of up to 128 built districts (Jerus's city has 93) in DistrictPicture.BYTES each, 0.14 MB, within the view's 48 MB with the rest (Map... |
| 5240 | `CityMap.WORLD_GAP` | `2 * CityRuns.LOOK` | How far ahead of a track's end the city's edge may lie for its line to the world to start there, in plots: 12, twice CityRuns.LOOK - an arm waits LOOK short of the edge, a 45-degree arm sooner (FX2). |
| 5243 | `CityMap.WORLD_REACH` | `4 * DISTRICT` | How far the world line is drawn at most, in plots: 1,024 (30.7 km), four districts; it stops sooner at the first plot that is not dry ground (FX2). |
| 5246 | `CityMap.WORLD_STEP` | `0.25` | How finely a way out is read, in plots: a quarter, as MapCheck reads the trains' routes (FX2). |
| 5527 | `CityMap.PORTAL_FADE` | `2` | How far a train fades in from the portal at the main line's end, where the railway has no line to the world (TN1), in plots: 2, about 60 m - a locomotive and a wagon or two out of the tunnel's mouth. |
| 6022 | `CityMap.TRUCK_ROUTE_LEAST` | `4` | The least a highway route runs along the highways, in plots, past the world line's own: shorter is the arm the line leaves from, where the trucks have no road to drive. |
| 6025 | `CityMap.TRUCK_ROUTES_MOST` | `40` | The most highway routes kept, 40: one to each ramp, the arms' order, a city of many arms is cut here (a route is a lane of trucks, and the legend would not read more). |
| 6028 | `CityMap.TRUCK_ACCESS_FADE` | `3` | How far an access road's trucks fade in off the street grid, in plots: 3. |
| 6204 | `CityMap.TRIP_REACH` | `DISTRICT` | The plots about a district's frame, on every side, its trips look for a ramp over: DISTRICT (256), the three districts across about it. |
| 6207 | `CityMap.TRIP_STREET_COST` | `3` | What a truck pays to cross a street plot that is not an arterial's, boulevard's or access road's (those cost 1) in the trips' street search: 3, so a truck takes the arterials unless the other way is under a third as l... |
| 6210 | `CityMap.TRIP_BOX` | `DistrictPlan.FRAME + 2 * TRIP_REACH` | The side of the box a district's street search runs in, in plots: its frame grown by TRIP_REACH on every side. |
| 6216 | `CityMap.NO_PLOT` | `Long.MIN_VALUE` |  |
| 6645 | `CityMap.RUN_LINES_KEPT` | `4096` | Terrain lines (a tile's row or column, World.lineTerrain()) the runs' ground keeps: 4,096, about 460 KB - a corridor's way ahead and back, at any size. |
| 6648 | `CityMap.RUN_TILES_KEPT` | `256` | ...whole tiles, for a 45-degree way: 256. |
| 6654 | `CityMap.RUN_SEARCH_TILES_KEPT` | `8192` | ...and while a link's search runs (CityRuns.linkWay(), AP2): 8,192 tiles, so a search of LINK_SEARCH plots, 2,048 tiles' worth and the ground beside them, reads each tile once (slot 9 at 17 million people: two searche... |
| 6904 | `CityMap.CHUNK_CACHE` | `256` | How many chunks of the pieces' tables are kept at hand (MapPieces.cacheChunk): 256 (a city of billions keeps about 250: its 4 MB of tables in chunks of 16 KB). |
| 6907 | `CityMap.PIECE_CHUNK_SHIFT` | `6` | Tiles a side of a chunk of the pieces' tables (CL5): 2^6 = 64, a table of 4,096 per chunk, and a district (8 tiles) is never split by one. |
| 6909 | `CityMap.PIECE_CHUNK_MASK` | `(1L<<PIECE_CHUNK_SHIFT) - 1` |  |
| 6912 | `CityMap.PIECE_SAMPLE_AT` | `8, PIECE_SAMPLE_EVERY = 16` | Where in a tile its four samples lie (CL5; IslandProbe's tile rule): the first 8 plots in and each of the others 16 further, the centres of its four quarters. |
| 6915 | `CityMap.PIECE_HOME_REACH` | `8` | How many tiles from the founding site's tile the home piece is looked for, ring by ring, when its own tile is not land (CL5). |
| 6921 | `CityMap.PIECE_PORT_REACH` | `2` | How many tiles round a sea terminal's box the piece it stands on is sought, ring by ring (RI1; ET5's "a linked island's hub at its port"): 2 - the box is blocked from the pieces with its clear verge and quay, so the n... |
| 7468 | `CityMap.WAYS_WORKS_DISTRICTS` | `1000` | Up to this many districts the map weighs its mined sites each month for the railway's sidings and further yards: 1,000 (Jerus's city has 93). |
| 7999 | `CityMap.SHORT_ANY` | `0x7fff_fffeL` | The landmass half of the key of a search that asked for no landmass: not any landmass's id (an int). |
| 8204 | `CityMap.ANY_LANDMASS` | `Integer.MIN_VALUE` | ET5: no landmass asked for: the search runs as it always did, over the ground the runs can use. |
| 8308 | `CityMap.SHUT_REACH` | `SeaRoutes.OPEN_M / World.PLOT_M / SeaRoutes.CELL` | The flood's reach in cells (SeaRoutes.opensToSea()): a water whose cells all lie within it of one another opens to nothing, whichever of them a flood starts from. |
| 9156 | `CityMap.MASK_TILES_KEPT` | `1<<16` | The tiles whose masks are kept: 65,536 (a tile's mask is a reference, and a boolean array only for a tile holding masked ground). |
| 9348 | `CityMap.AtSea.NONE` | `new AtSea(List.of(), List.of())` | None. |
| 9442 | `CityMap.BridgeRun.ROAD` | `0` | A street-sized deck that belongs to no net... |
| 9444 | `CityMap.BridgeRun.HIGHWAY` | `1` | ...a highway's, which joins the highways... |
| 9446 | `CityMap.BridgeRun.RAIL` | `2` | ...and the railway's. |
| 9468 | `CityMap.ROAD_BRIDGE_STREET` | `(byte)(DistrictPlan.PAVED \|(1<<TilePainter.S_WIDTH_SHIFT))` | A road bridge's plot as a plan's street code: paved, half a plot wide (a street's surface, so that its deck shows beside it), a cell's street, no bridge bit - the painter reads the water under it. |
| 10112 | `CityMap.NO_PLAN` | `0x4E4F504C414EL` | tileKey()'s fixed mark for a district whose plan is not kept drawn. |
| 10653 | `CityMap.SITE_KEPT` | `Comparator.comparing((Walked w) -> w.site().mine()<0).thenComparing((Walked w...` | The order that picks the one site kept of those on a box (MSB1): a works first, then a holding, then the field site's own ids - an order of its own, never the walk's. |
| 11081 | `CityMap.KINDS_KEPT` | `16` | How many kinds arrays are kept: 16, eight districts' pair. |
| 11183 | `CityMap.SITE_MARGIN` | `32` | How far a mine's site (a few plots across, centred in its district) can reach beyond its district's box: 32 plots. |
| 11186 | `CityMap.RESERVE_PAD` | `InterchangeGround.REACH + 1` | How far a reserve's box can be from a plot that moves it: the longest reach of a box from its junction plot, and one for the highway beside the junction. |
| 11839 | `CityMap.NODE_WIDTH` | `BuildingVisual.CLASSES + 2` | How many numbers a node sums: the ten classes, the ground used (in half square feet, exact) and the owned buildable plots. |
| 11842 | `CityMap.NODE_USED` | `BuildingVisual.CLASSES` | Where a node keeps the ground used, in half square feet. |
| 11845 | `CityMap.NODE_OWNED` | `BuildingVisual.CLASSES + 1` | ...and its owned buildable plots. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 257 | `public final int dx, dy` | Its column and row, in districts from the founding site's. |
| 258 | `final long key` |  |
| 259 | `final double order` |  |
| 261 | `int owned` | Its free plots: owned and buildable (since ET2: dry, flat or foothill), counted plot by plot (0.7.64; from 32 x 32 samples before) - or, for a harness's square city, given. |
| 263 | `long usedHalf` | The ground its buildings use, in half square feet: each type's count x its land, kept exactly. |
| 265 | `long usedCells` | The whole plots its buildings and roads are drawn on (BuildingVisual.cells()), a mine or well on its site taking its own: what its room is kept in (0.7.64). |
| 267 | `int inner` | Its free plots inside its tiles' edge rings, where alone the painter laid a road until 0.7.87, and the road plots it holds: its room for roads, by which its counts are still placed (0.7.64). |
| 268 | `long usedRoad` |  |
| 270 | `final int[] counts` | Its count of every type, by id. |
| 272 | `final int[] sites` | Its owned sites of each slot (SLOTS; of each SITED resource until 0.8.0). |
| 274 | `short[] tileFree` | Each tile's free plots, row by row: owned and buildable (World.buildable()); null until measured or asked for. |
| 276 | `short[] tileInner` | ...and those inside its edge ring, where alone the painter laid a road until 0.7.87 (the counts' room for roads still measures it). |
| 278 | `long[][] tileSiteKey` | Each tile's sites, by key (TilePainter.Input.siteKey), and their free plots on it, all and inside the edge ring: what a mine standing on one takes of the tile. |
| 279 | `short[][] tileSiteFree, tileSiteInner` |  |
| 281 | `int[] sited` | How many of each site-bound type stand on sites, each counted in the district of its first site (the rest of its count has none); null when none. |
| 283 | `int[][] siteRuns` | For painting (0.8.0, batch I14; pairs of {holding, mines} by resource before): per slot, the works on its sites here in the walk's order, triples of {holding, type, sites} - which type each holding's sites here carry,... |
| 285 | `long version` | Bumped whenever its counts change: what its sites' list is kept against (its deal's until 0.7.87). |
| 287 | `int index` | Its place in the map's order, nearest first. |
| 289 | `int chainIndex` | The district's place in the chain's own order (MB1): bands are cut of it, never of index. |
| 291 | `int groundFirst` | The smallest holding owning a plot of the square, once found (-1 until then); purchases only append, so it never changes after. |
| 293 | `int siteFirst` | The smallest holding of a site tallied in it (tallySites), Integer.MAX_VALUE when none. |
| 295 | `int chainRank` | The rank the chain was last sorted by (rebuildChain). |
| 297 | `long weighedBuild` | (CL5) What the map's pieces last credited it with: the pieces' build it was weighed in, its piece then, its built cells and the version they were read at (MapPieces.weigh()). |
| 298 | `int weighedPiece` |  |
| 300 | `long ownKept, ownKeyKept` | (UP5) Its own stamp as last worked out (CityMap.ownStamp()) and the key of the inputs it was worked out from; ownHas false until the first. |
| 301 | `boolean ownHas` |  |
| 303 | `long guardKey, guardPart` | (UP9-C) The part of the reserves' guard's digest its mined sites' boxes made (CityMap.digestOfBlockers()), the key of what those read when it was worked out, and whether there is one yet. |
| 304 | `boolean guardKept` |  |
| 306 | `boolean guardListed` | (UP9-C) Whether it is in the map's list of the districts that have site runs (CityMap.guardRunDistricts). |
| 314 | `int[] logMonth` | ITS LOG (batch CL3): the changes to its counts, month by month, in the order they came - a record {month, type, change} (+ come, - gone) for each type a month moved, the types in id order, months never falling, one re... |
| 316 | `int logN` | How many records the log holds. |
| 318 | `int firstBatch` | How many of its first records are one batch, placed in today's order (a canonical map's deal; a sidecar's from before FORMAT 9). |
| 320 | `int[] logged` | Its counts as last logged; null before the first (the same as none). |
| 322 | `boolean logDirty` | Whether its counts may have moved since they were logged: set wherever they change (a new district is dirty), cleared by logChanges(). |
| 324 | `boolean weighQueued` | Whether it stands in the map's weighQueue: its version moved since the pieces last weighed it (moved()). |
| 326 | `int[] touched` | The types add() has changed here since it was logged, first touchedN of them in the order they came; touchedN is -1 when more than TOUCHED_MAX came (every type is compared then). |
| 327 | `int touchedN` |  |
| 329 | `int builtAt` | The map's builtEpoch when the month's new buildings first went into it: it stands in builtInAt when this is the epoch. |
| 331 | `long logHash` | A hash of its log, kept with it: what its plan's stamp folds, so a plan is drawn again when its log moved and its counts did not. |
| 339 | `int[] jMonth` | ITS JOURNAL OF THE RUNS (batch FX7, THE RUNS DATED): a record {month, plot, before, after} for each plot of its own DISTRICT x DISTRICT box whose kind of fixed ground a month changed - the plot's index in the box, row... |
| 341 | `int[] wallMonth` | The wall ways kept and released over its plan's frame, dated by month (DM2, FORMAT 16). |
| 342 | `long wallHash` |  |
| 344 | `int[] excludeMonth` | Dated changes in units drawn on sites or the shore instead of by the plan (DM2, MF2-S). |
| 346 | `int excludeBatch` | The exclusion records belonging to the canonical first batch, independently of their month. |
| 347 | `int[] excluded` |  |
| 348 | `long excludeHash` |  |
| 351 | `int jN` | How many records its journal holds. |
| 353 | `long jHash, jHashCol, jHashRow, jHashCorner` | Hashes of its journal, kept with it: of every record, of those on its first column, of those on its first row, and of the one on its first plot - what the plans of it and of its west, north and north-west neighbours (... |
| 525 | `private final long seed` |  |
| 527 | `private final World.Key worldKey` | The world it is drawn on (0.7.115, batch E2): its land's key, whose ground every tile and plan reads. |
| 528 | `private final long siteX, siteY` |  |
| 529 | `private final long baseDX, baseDY` |  |
| 530 | `private final BuildingVisual.Type[] types` |  |
| 531 | `private CityLand land` |  |
| 532 | `private Function<Resource, double[]> remaining` |  |
| 534 | `private final List<District> districts` |  |
| 536 | `private List<District> chainOrder` | The districts in the chain's own order (MB1): by the rank of their first purchase, each band's slice in the map's order; what the bands are cut of. |
| 542 | `private final Map<Long, District> byKey` | The districts by key(dx, dy), stored under spread(key): a Long's hash is its halves xor-ed (dx ^ dy), which only a few hundred values of a city round the origin share, so the HashMap's bins grew into trees and every l... |
| 555 | `private final long[] have` |  |
| 556 | `private final int[] lo, hi` |  |
| 557 | `private int innerCursor, outerCursor` |  |
| 558 | `private int purchasesSeen` |  |
| 559 | `private long centreSeen` |  |
| 560 | `private boolean measured` |  |
| 561 | `private Pyramid pyramid` |  |
| 562 | `private SiteIndex siteIndex` |  |
| 563 | `private boolean sitedPlaced` |  |
| 565 | `private int month` | The month of its last change (CL3): what its districts' logs date their records by; 0 for a map drawn canonically with no month given, a harness's square city. |
| 567 | `private final MapSiteHistory siteHistory` | Actual monthly site-mask changes; planning only reads this source history. |
| 621 | `private long[] totalsCache` | totals()'s last answer, kept against the map's changes. |
| 622 | `private long totalsAt` |  |
| 760 | `private final List<District> weighQueue` | The districts whose version moved since the pieces last weighed them, each once (District.weighQueued): what MapPieces.weigh() reads instead of every district (GT1). |
| 784 | `private long[] freeOf, freeRoadOf` | Each district's free whole plots (District.freeCells()) and free plots for roads (District.freeRoad()), by its index, kept as its counts and ground move (moved()): what the walks of place() and placeRoad() read first. |
| 813 | `private long[] freeTree, roadTree` | A max tree over a keepFree() array: leaf i at treeSize + i, the leaves past the last district -1 so none ever has room; node k is the larger of 2k and 2k + 1. |
| 814 | `private int treeSize` |  |
| 902 | `private int lastOverflows` |  |
| 1408 | `private final List<District> logQueue` | The districts add() dirtied since logChanges() last ran, each once, in the order they first moved. |
| 1411 | `private boolean logAll` | Whether the next logChanges() reads every district: a new district starts dirty and the canonical deal dirties all, and neither passes through add(). |
| 1465 | `private long changes` | How many changes the map has taken since it was drawn - a district's count, a purchase measured, a site's state: what the view stamps its tiles again on (MapTiles). |
| 1484 | `private int[][] lastStates` | Each resource's holdings' states at the last month: when they move, the sites are drawn again. |
| 1487 | `int lastTouched` | How many district-types the last month's change touched. |
| 1490 | `double lastRunsMs` | How long the last month's runs took to lay, in ms (0.7.89): a harness's. |
| 1507 | `private double roadShare` | The city's road plots for each plot of its other buildings, this month: its roads' whole plots over everything else's (0 with no road). |
| 1543 | `private int[] builtInAt` | The districts the month's new buildings went into, by index, the first change to each in order (ROADS FOLLOW THEIR BUILDINGS): where its new roads are looked for, so a month's work stays with the districts it changes. |
| 1544 | `private int builtInN` |  |
| 1547 | `private int builtEpoch` | The month builtInAt was started in (a count of reconcile()s): a district stands in it when its builtAt is this (GT1: a hash set of the month's districts made a month's first change a hash and a node for each). |
| 1588 | `private double[] lackOf` | THE LACKING HEAP (0.7.94, batch RD7): placeRoad()'s districts, the one whose buildings lack road the most first, the lower index on a tie - the order the PriorityQueue it replaces kept, entry for entry (no two entries... |
| 1589 | `private int[] lackAt` |  |
| 1590 | `private int lackN` |  |
| 1720 | `private long[] passedSize` | WALKS PASSED (0.7.94, batch RD7). |
| 1721 | `private int[] passedTo` |  |
| 1722 | `private int nPassed` |  |
| 1791 | `private int[][] campusTypes` | Each group's types, by id: worked out once a table. |
| 2100 | `District[][][] where` | [resource][holding]: the districts, and the sites in each. |
| 2101 | `int[][][] how` |  |
| 2103 | `final List<List<Map<District, int[]>>> tally` | The tallies they are read from: [resource] then holding, district to sites. |
| 2300 | `District[] at` |  |
| 2301 | `int[] holding` |  |
| 2302 | `int length, slot` |  |
| 2304 | `int pos, partial` | The next free site: its entry, and the sites of that entry taken. |
| 2306 | `long total, taken` | Its sites, and those taken. |
| 2313 | `SiteIndex ix` |  |
| 2314 | `int[] states` |  |
| 2316 | `Walk[] walks` | By the resource's own slots, in SLOTS' order. |
| 2318 | `long[][] on` | By claim (claims()): its works on each of the resource's slots, on none, and its count at the last month. |
| 2319 | `long[] over, count` |  |
| 2322 | `private final Lay[] lays` |  |
| 2325 | `private int[][] claims` | Each SITED resource's claims (the types standing on its sites) in the order they are laid: worked out once a table. |
| 2733 | `final byte kind` | Its kind (DistrictPlan.Curve.CRESCENT or SHORE), its radius and its geometry as DistrictPlan.Curve has them, in the frame's plots. |
| 2734 | `final double radius` |  |
| 2735 | `final double[] geom` |  |
| 2737 | `final int[] plots` | Its own plots, in the order DistrictPlan.Curve.plots() gives them (the first and the last are its ends), then the plots its band reaches, each with CURVE_BAND_BIT; all frame plots (y x FRAME + x). |
| 2739 | `final int own` | How many of those are its own. |
| 2741 | `final int x0, y0, x1, y1` | The box of all its plots, in the frame's plots (inclusive). |
| 2786 | `long stamp` | Its link's stamp: its own inputs (ownStamp()) and what was carried to it. |
| 2788 | `private long digest` | A hash of everything the painter reads of the plan (batch UP5, tileKey()), worked out the first time it is asked: its tiles' street codes, the east column and south row, its buildings' boxes, sidings, avenues and curves. |
| 2789 | `private boolean digested` |  |
| 2844 | `final byte[][] tiles` | Each tile's street codes (TilePainter's S_ codes), null where it has none, packed by row (pack()): a byte for each of its 32 rows saying which of its patterns that row is, then the patterns, 32 codes each - a tile's s... |
| 2846 | `byte[] east, south` | The frame's east column and south row: the first column and row of the districts east and south of it, where its edge cells' last arterials run (null where it lays none). |
| 2848 | `final int[][] boxes` | Each tile's buildings, an int each: the box - x, y, w - 1 and h - 1 in the tile's plots, five bits each, PACKED_BIT when packed at the city's edge - and the type id from BOX_TYPE_SHIFT. |
| 2850 | `int[] siding` | The plots its plan's sidings run over (batch FR7 slice 5, D14), each a plot of its frame (y x FRAME + x) with SIDING_END_BIT set on the first of a siding, the loading shed's; null for none. |
| 2852 | `int[][] sidingWays` | Its plan's sidings' ways as corners (MF1; DistrictPlan.sidingWays), each {the railway plot it meets, then the frame plots of its first plot beside the railway, its corners and its shed}; null for none: what the trains... |
| 2854 | `int sidingsStub` | How many sidings its plan laid that are not drawn, as no unit train fits on them (MF1, sidingLeast()): the stubs. |
| 2856 | `int[] avenue` | The plots its plan's avenues run over (batch CL4, DistrictPlan.avenue), each a plot of its frame (y x FRAME + x) with the avenue's mark - CityRuns' M_DIAG, the arm's heading and M_CORNER - above it at AVENUE_MARK_SHIF... |
| 2858 | `DrawnCurve[] curves` | Its plan's curves (batch CL4, slice D; DistrictPlan.curves) as the painter reads them, in the order the plan has them; null for none. |
| 2860 | `byte[][] laid` | The streets the city's packing has laid to the buildings packed in its ground (MF1; Pack.laid): each tile's codes, a byte a plot row by row, null for none - the packing's, shared, taken up from it when this plan is as... |
| 2861 | `Object laidFor` |  |
| 2863 | `int[][] access` | Its plan's access roads (batch FR7, D17) as the trucks drive them (FR5, slice B): each a way of plots of its frame (y x FRAME + x), the road's end first and its gate last, 4-connected over the plots the roads run over... |
| 2865 | `int placed, refused` | Buildings its plan placed, and what it could not hold (carried on, R7). |
| 2867 | `final long[] halves` | Its streets' surface in half plots by kind, [0, gravel, paved, highway], the plots of street it lays and how many of them are tracks: what its own road is drawn as. |
| 2868 | `int streets, tracks` |  |
| 2870 | `int joinsOut, partedOut, seamsSurfaced` | Its pieces joined to the streets of the districts before it, those no way over its ground joins, and its one-sided seams surfaced (DistrictPlan's figures). |
| 2876 | `double surplus` | Road it has no street for (the plan's surplus), in plots, and by kind [0, gravel, paved, highway]. |
| 2877 | `final double[] leftover` |  |
| 3123 | `final long own, serial` |  |
| 3124 | `final int[] in, out` |  |
| 3125 | `final long[] free, streets` |  |
| 3126 | `final byte[][] margins` |  |
| 3128 | `final long marginsHash` | Its margins hashed (marginsHashOf()), worked out once: what the plans after it that read it keep of it. |
| 3129 | `final District[] earlier` |  |
| 3130 | `final long[] read` |  |
| 3132 | `final double surplus` | Its plan's road with no street to carry it (DistrictPlan.surplus), in plots: what the legend counts (star RD2-4); by kind [0, gravel, paved, highway]. |
| 3133 | `double[] leftover` |  |
| 3135 | `long picture` | Its plan's picture's stamp (0.7.128, batch MM1; DistrictPicture.stampOf()): the picture kept for it is current when it bears this. |
| 3137 | `private final long stamp` | Its plan's stamp, worked out once (batch UP3): `own` and `in` are final and a carry is never written after it is made (a job's carry on is its overflow log's clone), so the stamp cannot move - where stampOf() folds ev... |
| 3344 | `long stamp` |  |
| 3345 | `final Map<District, int[][]> boxes` |  |
| 3346 | `final Map<District, byte[][]> laid` |  |
| 3347 | `private final Map<District, Long> digests` |  |
| 3361 | `int packed, smaller, none, beyond` |  |
| 3362 | `int touching, reached, laidTo, field, laidStreets, laidPlots, laidLongest` |  |
| 3365 | `private final Map<District, Drawn> drawn` |  |
| 3380 | `private long drawnMoves` | How many times the plans kept (the map above) were put, replaced, evicted, removed or cleared: what the trips (tripsDrawn()) are kept against besides changes(), since a plan is drawn in the background without the map ... |
| 3381 | `private final Map<District, Link> links` |  |
| 3382 | `private final Map<District, PlanJob> pending` |  |
| 3384 | `private final Map<Integer, Pack> packs` | Each band's packing at its edge, and the job making it. |
| 3385 | `private final Map<Integer, PackJob> packings` |  |
| 3407 | `static int chainBand` | The size of a band, CHAIN_BAND: a harness (MapCheck 2i) sets it small to cut a few districts in bands; the game never changes it. |
| 3410 | `static boolean chainByOrder` | Whether the chain is the map's order, as before MB1 (MapCheck 2i's old rule); the game never sets it. |
| 3419 | `private long[] bandEpoch` | Each band's links checked at an epoch (bandEpoch): those of its districts up to bandValidTo (an index in the chain's own order) hold, and (when all do) the stamp of the packing they make. |
| 3420 | `private int[] bandValidTo` |  |
| 3423 | `private long[] bandFull` | Each band's epoch (planEpoch()) at which a job that tried to take its district's link as it stood could not (PlanJob, lazy), Long.MIN_VALUE for none: the chain is handed out in full for the band at that epoch (batch U... |
| 3439 | `boolean eager` | Whether the band's jobs that could take their links are handed out with the input gathered. |
| 3441 | `boolean moved` | Whether something at the epoch `seen` broke the quiet: a lazy try failed, or an eager job that could take its link made a plan or made none. |
| 3443 | `boolean took` | Whether an eager job of that epoch took its link as it stood. |
| 3445 | `long seen` | The epoch (planEpoch()) the rest is of, Long.MIN_VALUE for none. |
| 3447 | `int out` | The eager jobs that could take their links, handed out at `seen` and not adopted yet. |
| 3451 | `private Backoff[] backoff` | Each band's Backoff (UP9-A). |
| 3454 | `private long jobsPlanned, jobsReused, jobsFailed, jobsWasted` | How the chain's jobs came out since the map was drawn (batch UP5), counted as adopt() keeps them: plans made, links taken as they stood, jobs that could do neither (a lazy job whose carry in or edges had moved: its ba... |
| 3457 | `private long jobsLazy` | The chain's jobs handed out lazy since the map was drawn (UP9-A), however they came out: a harness reads it (chainJobs()). |
| 3458 | `private int bandsSized` |  |
| 3461 | `private final LinkedHashMap<Integer, Boolean> bandsUsed` | The bands used, the last last: those past BANDS_KEPT are let go (forgetBand()). |
| 3464 | `private long jobsHanded` | Jobs handed out so far: each job's serial, which keeps a later job's link over an earlier one's adopted after it. |
| 3509 | `private long ownServed, ownMade` |  |
| 3758 | `final CityMap map` |  |
| 3760 | `final long epoch, serial` | The epoch it was handed out at (planEpoch()), and its place among every job the map handed out: a later job's inputs are the newer. |
| 3761 | `private boolean done` |  |
| 3789 | `final District d` |  |
| 3791 | `final DistrictPlan.Input in` | Its input, gathered on the map's thread; null for a lazy job (see above). |
| 3792 | `final long own` |  |
| 3793 | `final PlanJob after` |  |
| 3794 | `final int[] given` |  |
| 3795 | `final boolean edge` |  |
| 3797 | `final District[] earlier` | The districts about it before it in the map's order (earlierOf()), and each one's link or job: whose frames' edges it reads (readNeighbours()). |
| 3798 | `final Object[] sources` |  |
| 3800 | `final Link old` | Its district's link and plan (null where the plan was let go) as they stood when the job was made, which it takes where it can; null for a job with none to take (the first that broke, a district whose own stamp moved). |
| 3801 | `final Drawn oldDrawn` |  |
| 3803 | `int[] carryIn, carryOut` | What was carried to it and what it carries on: {month, code} pairs in the order they came (CL3; an arrival, or the departure ~k of the k-th pair's, DistrictPlan.Input.carry), null for none. |
| 3804 | `Drawn result` |  |
| 3805 | `int[] wallMonth, wallChange` |  |
| 3806 | `long[] free, streets, read` |  |
| 3807 | `byte[][] margins` |  |
| 3809 | `long marginsHash` | Its margins hashed (marginsHashOf()): what the plans that read it keep of it (Link.read). |
| 3811 | `volatile boolean failed` | Whether it made no plan and took no link (see above): volatile, as chainTo() looks at a job that may still run. |
| 3813 | `boolean reused` | Whether it took its link's work (the inputs it would be planned from were its link's). |
| 3815 | `boolean watched` | Whether it is an eager job that may take its link (UP9-A): adopt() tells its band's Backoff how it came out. |
| 3816 | `double ms` |  |
| 3818 | `final int[] extras` | Its picture's (0.7.128, batch MM1): the boxes the runs and the shore stand on its ground (extrasIn()), the stamp of the picture kept for it when it was handed out (0 for none), its plan's plots' stamp (DistrictPicture... |
| 3819 | `final long keptPicture` |  |
| 3820 | `long pictureStamp` |  |
| 3821 | `DistrictPicture picture` |  |
| 3822 | `double pictureMs` |  |
| 3941 | `long stamp` |  |
| 3942 | `int band` |  |
| 3943 | `final District[] edges` |  |
| 3944 | `final Object[] from` |  |
| 3945 | `final Object last` |  |
| 3946 | `final BuildingVisual.Type[] types` |  |
| 3947 | `final long[] tileOrder` |  |
| 3948 | `Pack result` |  |
| 4548 | `final long[] free, street, against, reach, near` |  |
| 4549 | `byte[][] laid` |  |
| 4562 | `final int[][] w, h` |  |
| 4563 | `final int[] n` |  |
| 4903 | `private final Map<District, DistrictPicture> pictures` |  |
| 4908 | `private long picturesKept` | How many pictures have been kept since the map was drawn, each drawn for plots the one kept before it was not: what the far view repaints a waiting node on, and a harness counts a month's redraws by. |
| 5034 | `private long landVersion` | Bumped whenever free ground is measured again (a purchase): what a run waiting on the ground is tried again on. |
| 5037 | `private CityRuns runs` | The city's highways and railway (spec 2.7, 2.8). |
| 5051 | `private long guardDigestKept` | The guard's digest as last worked out, and the `changes` it was worked out at (Long.MIN_VALUE for never). |
| 5052 | `private long guardDigestAt` |  |
| 5098 | `private final ArrayList<District> guardRunDistricts` | The districts that have site runs, as markRun() gives them (District.guardListed says one is in it), for the kept digest to walk. |
| 5101 | `private long guardPartsBuilt, guardPartsKept` | How many districts' parts of the digest were built (their mined sites' boxes folded) and how many were kept, cumulative: never saved. |
| 5249 | `private List<WorldLine> worldLinesCache` | worldLines()'s last answer, kept against the map's changes: recomputed when a purchase or a month's runs move changes(). |
| 5250 | `private long worldLinesAt` |  |
| 5381 | `private List<TrainSchedule.Route> trainRoutesCache` | trainRoutes()'s last answer, kept against the map's changes and the wagon tracks the railway's picture gave (FX5, slice T). |
| 5382 | `private long trainRoutesAt` |  |
| 5383 | `private int trainRoutesWagons` |  |
| 5384 | `private long trainRoutesSidings` |  |
| 5385 | `private long trainRoutesRoutable` |  |
| 5389 | `private final Map<Long, PlanSidings> planSidings` |  |
| 5391 | `private long planSidingsVersion` | Moved whenever a plan adopted has other sidings than the ones kept: trainRoutes() is made again. |
| 5421 | `private Map<Long, List<DrawnBend>> trainBends` | The railway's bends the tiles draw, by the tiles they reach (bendKey()), made with the routes and kept with them. |
| 5652 | `private Map<Long, List<TrackCurves.Bend>> highwayBends` | The highways' bends the tiles draw (FX5 slice D), by the tiles they reach (bendKey()), kept against changes() and whether the highways reach a street. |
| 5653 | `private long highwayBendsAt` |  |
| 5654 | `private boolean highwayBendsReach` |  |
| 5721 | `private volatile YardLayouts yardLayouts` |  |
| 6031 | `private List<TruckSchedule.Route> truckRoutesCache` | truckRoutes()'s last answer, kept against the map's changes. |
| 6032 | `private long truckRoutesAt` |  |
| 6087 | `long stamp, x0, y0` |  |
| 6088 | `DistrictRoutes routes` |  |
| 6091 | `private final Map<Long, AccessRoutes> accessRoutesCache` |  |
| 6189 | `private int accessRoadCountCache` | accessRoadCount()'s last answer, kept against the map's changes. |
| 6190 | `private long accessRoadCountAt` |  |
| 6223 | `final int[] way` |  |
| 6224 | `final long ox, oy, end, gate` |  |
| 6225 | `long ramp` |  |
| 6226 | `long[] leg` |  |
| 6240 | `long stamp, met, hash` |  |
| 6241 | `int arm` |  |
| 6242 | `final List<TripRoad> roads` |  |
| 6248 | `private final Map<Long, TripLegs> tripLegs` |  |
| 6250 | `private List<DistrictTrips> tripsCache` | tripsDrawn()'s last answer, kept against the map's changes and the plans kept (drawnMoves). |
| 6251 | `private long tripsAt` |  |
| 6253 | `private final Map<Long, Boolean> tripReach` | Whether the highways have a way to a ramp plot, by the plot, for the pass being made. |
| 6365 | `private int[] tripSeen, tripDist, tripPrev` | The street search's scratch, kept and stamped (as DistrictPlan's accSeen) so none is cleared or allocated per search: made on the first search, TRIP_BOX squared a plot. |
| 6366 | `private byte[] tripCost, tripEnd, tripFixed, tripMarks` |  |
| 6367 | `private int tripStamp` |  |
| 6368 | `private final int[][] tripQ` |  |
| 6369 | `private final int[] tripN` |  |
| 6371 | `private final Map<Long, Drawn> tripPlans` | The drawn plans the search box meets by district key, read by streetAt() without planning (its `plan` false): a district missing here has none. |
| 6380 | `private int tripSearches` | How many street searches were made: a harness's, to tell legs kept from legs made again. |
| 6664 | `private final Map<Long, byte[]> lines` |  |
| 6668 | `private int tilesKept` | How many tiles the three maps below keep: RUN_TILES_KEPT, or RUN_SEARCH_TILES_KEPT while a link's search runs (searching(), AP2). |
| 6670 | `private long drawn` | The tiles whose terrain it has drawn (a miss of `tiles`): a harness's (GatewayCheck, AP2). |
| 6671 | `private final Map<Long, byte[]> tiles` |  |
| 6674 | `private final Map<Long, boolean[]> owned` |  |
| 6678 | `private final Map<Long, boolean[]> rawOwned` | ET5: ownership with no mask (atRaw()), kept only while the city holds a picture of its landmasses; the same size and the same version as `owned`. |
| 6704 | `private long rawAt` |  |
| 6705 | `private boolean[] lastRaw` |  |
| 6706 | `private long ownedAt` |  |
| 6707 | `private byte[] lastLine` |  |
| 6708 | `private boolean[] lastOwn` |  |
| 6709 | `private int lastCover` |  |
| 6710 | `private final boolean[] ALL_OWNED` |  |
| 6854 | `private final RunGround runGround` |  |
| 6930 | `private final Map<Long, byte[]> terrain` |  |
| 6931 | `private final Map<Long, int[]> labels` |  |
| 6932 | `private final HashSet<Long> blocked` |  |
| 6933 | `private World world` |  |
| 6934 | `private int[] lastChunk` |  |
| 6935 | `private long lastKey` |  |
| 6941 | `private final long[] cacheKey` | The chunks looked up lately, by a hash of their column and row (GT1): pieceOf() is asked of every net's hub a few times a month, and the one chunk remembered above holds for a run of neighbours only, so nearly every a... |
| 6942 | `private final int[][] cacheChunk` |  |
| 6943 | `private int[] parent` |  |
| 6944 | `private long[] first` |  |
| 6945 | `private int nLabels` |  |
| 6947 | `private boolean built` |  |
| 6948 | `private long builtVer` |  |
| 6949 | `private CityLand seenLand` |  |
| 6950 | `private CityShore seenShore` |  |
| 6951 | `private long seenShoreVer, seenCentre` |  |
| 6952 | `private int seenPurchases` |  |
| 6954 | `private long seenLinks` | The picture's stamp the labels were read under (ET5; 0 for none): a purchase adds ground the labels can be extended by only under the same linked set, else they are read from the start. |
| 6956 | `private int count` |  |
| 6957 | `private int[] pieceOfLabel` |  |
| 6958 | `private long[] tilesOf` |  |
| 6959 | `private long[][] hubs` |  |
| 6960 | `private boolean[] hubDone` |  |
| 6962 | `private long[][] anchors` | (RI1) Each piece's port anchor {x, y}, the middle of the box of the first berthed terminal on its shore (null for none: the home piece's, any piece's with no port), worked out at the first ask after the pieces were. |
| 6963 | `private boolean anchorsDone` |  |
| 6964 | `private long buildId` |  |
| 6966 | `private long weighedBuild` |  |
| 6967 | `private long[] weights` |  |
| 6968 | `private boolean weightsValid` |  |
| 6969 | `private int[] undrawn, undrawnCells` |  |
| 6972 | `int floods, updates` | How many times the whole ground was read (the first time, a restatement, a work on the shore), how many times only a purchase's was, and the last of either in ms: what a harness times. |
| 6973 | `double lastMs` |  |
| 7348 | `private long[] nearestKey` | Each piece's nearest tile's key, once found: nearest its reference tile first, then the northern, then the western; Long.MAX_VALUE for a piece with no tile. |
| 7350 | `private long[] refTx, refTy` | Each piece's reference tile (RI1), found with nearestKey: its port's tile, else the founding site's. |
| 7451 | `private final MapPieces pieces` |  |
| 7564 | `private int[] yardSeqCache` | yardSequence() of a set of counts, the last kept against the terminal types' counts in it (a month and a tile ask for it again and again; a city of billions has thousands of yards). |
| 7565 | `private long yardSeqKey` |  |
| 7588 | `private int[][] footprints` |  |
| 7646 | `private List<long[]> minesKept, worksKept` | layRuns()'s mined sites and bulk works, kept against a digest of the districts' mines (their site runs): a city of billions has some two hundred thousand sites, and walking every district's site list costs seconds the... |
| 7647 | `private long minesKey` |  |
| 7670 | `private Map<District, int[]> yardShare` | Each district's Rail Terminals and Depots the runs draw as yards, by its index and then the terminal type's place among the terminal types (terminalTypes()), so the rest are their plans' (kept against the runs' version). |
| 7671 | `private long yardShareAt` |  |
| 7685 | `private int[] terminalTypesKept` |  |
| 7750 | `private int spurCount` | The Rail Spurs the model has and the track plots they are, as layRuns() last saw them: the runs lay a siding into a mined site for each spur they can; the rest are dealt (sidingsOf()). |
| 7751 | `private long spurTrack` |  |
| 7754 | `private int[] sidingShare` | Each district's share of the spurs, by its index, how many are dealt in all, and what they were kept against (the runs' version, the map's changes and the spurs). |
| 7755 | `private long sidingsDealt` |  |
| 7756 | `private long sidingShareAt` |  |
| 7942 | `private CityShore shore` | The city's works on its shore. |
| 7951 | `private QuayRailKept quayRailKept` | The quay rail last worked out: the screen's thread's alone, as trainRoutes()' cache is (the month that moves the shore and the runs is that thread's too). |
| 7968 | `private int[] shoreTypes` | The shore's types, by id: worked out once a table. |
| 7983 | `private int shoreShort` | How many works the model has that the shore holds no place for (drawn by their districts' plans). |
| 7996 | `private final Map<Long, Long> shoreShortBy` | The searches that came up short, by template and landmass (ET5) - or by template alone, with SHORT_ANY (MF1) - with the ground's key they came up short at: none is made again until the ground moves (a purchase) or a w... |
| 8247 | `int nearFrom, anyFrom` | The tiles before these (positions in the district's order) hold no near spot, no spot at all. |
| 8249 | `int countedNear, countedAny` | The tiles the search counts (SEARCH_TILES_MOST) before those positions; once the position is TILES, the district's all. |
| 8254 | `final CityShore shore` |  |
| 8255 | `final long removals, stamp` |  |
| 8256 | `final DTrack[] at` |  |
| 8258 | `boolean used` | Whether a search has been through and left its marks. |
| 8260 | `int from` | A harbour's search (MF1): the first of its tiles, in their order, that may hold a spot - the tiles before it held none and were not unsteady. |
| 8262 | `java.util.BitSet empty` | A harbour's search with bundleHarbour (HB1): the positions, in harbourTiles()'s order, of the tiles found to hold no spot and not unsteady - every spot of them looked at, none passed over for being too far. |
| 8273 | `private final Map<Long, ShoreTrack> shoreTracks` | The marks of the searches, by type and landmass. |
| 8276 | `private long shoreLooked` | How many tiles the searches have looked at, ever (a tile with no salt water or no dry ground too): what the marks save, which MapCheck 9 counts. |
| 8281 | `private long shoreTouched` | How many spots have been asked of a water as wide as the flood's reach that had been found shut, or shut it (ShutSet.touched): what the lagoons MapCheck 9 makes cause. |
| 8294 | `private SeaRoutes.Grid shoreSea` | The routes' grid of the sea as the searches read it, kept: the terrain's cells never change, and a grid made for each search read the same cells again (half of a search with 300 terminals standing). |
| 8315 | `final HashSet<Long> hot` |  |
| 8317 | `boolean touched` | Whether the flood in hand put a hot water in the set or met one there. |
| 8344 | `final int t, landmass, quay` |  |
| 8346 | `final boolean harbour` | MF1: a harbour's search: the quay is the common one, and no work may stand on a spine arm's walk to the world (worldWalks()). |
| 8347 | `final long[][] walks` |  |
| 8348 | `final boolean island` |  |
| 8349 | `final World world` |  |
| 8350 | `final int tile` |  |
| 8351 | `final int[] fp, tileLm, windowLm` |  |
| 8352 | `final List<long[]> mines` |  |
| 8353 | `final byte[] fixed` |  |
| 8354 | `final int[] ground` |  |
| 8357 | `final SeaRoutes.Grid sea` | A terminal's water must open to the sea (SeaRoutes.opensToSea(), star O13-5): the routes' own grid, and the water found shut, kept for the search. |
| 8358 | `ShutSet shut` |  |
| 8360 | `CityShore.Work near, far, first` | The tile last looked at: its first near spot, its first other spot, the first of either (stopAtAny), and whether an interchange's reserve lies inside it. |
| 8361 | `boolean firstIsNear, unsteady` |  |
| 8364 | `long ax, ay, reachSq` | MF1: the harbour the search is for, as its first work's shore plot and the reach about it; reachSq is MAX_VALUE for a search of the whole coast. |
| 8371 | `long[] nearTo` | HB1: a harbour's search for the spot nearest its works (nearestTo()): their shore plots, flat {x, y, ...}; null for any other search. |
| 8372 | `CityShore.Work pick` |  |
| 8373 | `long pickSq` |  |
| 8374 | `boolean pruned` |  |
| 8695 | `static int harbourReachDefault` | The reach a new map starts with: CityShore.HARBOUR_REACH. |
| 8698 | `private int harbourReach` | The harbour rule's reach in plots, 0 for the rule off (the whole coast is searched, as before MF1). |
| 8925 | `static boolean keepWorldWalks` | MF1 test switch, true: a harbour's works keep off the spine arms' walks (worldWalks()). |
| 8928 | `public static boolean bundleHarbour` | HB1 test switch (public for tools.HarbourRenders), true: a harbour's next work takes the spot nearest the harbour's works, so its quay grows along the shore; false: MF1's order (the tiles nearest its first work, the f... |
| 9020 | `private Map<District, int[]> shoreShare` | Each district's works the shore holds, by its index and the shore's type: the works dealt to the districts holding their type in the map's order, so the rest are their plans' (kept against the shore and the counts). |
| 9021 | `private long shoreShareAt` |  |
| 9068 | `private RailPicture railPicture` |  |
| 9159 | `private Landmasses.Picture landmasses` | The landmasses as the game last handed them, or null while the city owns nothing off its home landmass. |
| 9162 | `private final LinkedMask mask` | Which plots of a tile the island rule masks, for the picture held. |
| 9270 | `private Landmasses.Picture p` |  |
| 9271 | `private final Map<Long, boolean[]> tiles` |  |
| 9274 | `private final boolean[] NONE` |  |
| 9275 | `private final int[] ids` |  |
| 9351 | `private AtSea atSea` |  |
| 9366 | `private long atSeaMoves` | How many times the oil at sea was handed over changed (atSea()): what a tile's key (tileKey(), batch UP5) holds the sea's plots, rings and pipes against. |
| 9462 | `private List<BridgeRun> bridgeRuns` | The bridges as the game last handed them, in any order; empty while the city has none. |
| 9465 | `private long bridgeStamp` | Their stamp (CityRuns.stampOf()), 0 for none: what a cache of anything the bridges touch keys on. |
| 9530 | `private List<BoatSchedule.Route> routes` | The routes found, the lanes drawn of them, and the berths they were found for (the shore's, in the order laid). |
| 9531 | `private SeaLanes lanes` |  |
| 9532 | `private List<BoatSchedule.Berth> routesBerths` |  |
| 9534 | `private long routesKey` | What they were found at: the world, the site and the radius's band (routesKeyNow()). |
| 9536 | `private CityShore routesShore` | The shore and its version the berths were read from: while both hold, the berths are the same. |
| 9537 | `private long routesShoreVersion` |  |
| 9585 | `final long key, seed, siteX, siteY` |  |
| 9587 | `final World.Key world` | The world the routes are found on (0.7.115). |
| 9589 | `final CityShore shore` | The shore and its version the berths were read from: the routes are the city's only while they hold. |
| 9590 | `final long shoreVersion` |  |
| 9591 | `final List<BoatSchedule.Berth> berths` |  |
| 9593 | `final List<BoatSchedule.Route> kept` | The routes of the berths' first ones that are kept (SeaRoutes.extend()). |
| 9594 | `final double radius` |  |
| 9595 | `private volatile SeaRoutes.Found found` |  |
| 9596 | `private volatile SeaLanes lanes` |  |
| 9720 | `private long boxesRead, buildingsMade, apartBuilds, siteBuilds` | What the readers below have read since the map was made: the boxes looked at, the buildings made of them, the times the yards and the shore's works were indexed, and the times a district's sites or the oil at sea were. |
| 9762 | `private final CityMap map` |  |
| 9763 | `private final int[][] boxes, packed` |  |
| 9764 | `private final long x0, y0` |  |
| 9855 | `private final CityMap map` |  |
| 9857 | `private final Object from` | What it was read from: another is made when that is no longer the one that stands. |
| 9859 | `private long version, gen` | A district's sites: the version of it and the sites' generation they were read at, so one held on to is known without its list. |
| 9860 | `private int n` |  |
| 9861 | `private int[] types` |  |
| 9862 | `private long[] xs` |  |
| 9863 | `private Standing[] made` |  |
| 9865 | `private int[] ofType` | How many of each type. |
| 9867 | `private final Map<Long, int[]> byTile` | A tile's boxes: how many, then each one's place in the lists above. |
| 9970 | `private Apart apart` |  |
| 9971 | `private long apartAt` |  |
| 9990 | `private final Map<Long, Apart> siteBoxes` | Each district's sites (sitesOn()) as they were last asked for, as many as the lists they are read from are kept. |
| 10014 | `private Apart seaBoxes` |  |
| 10015 | `private int seaJacket, seaWell` |  |
| 10115 | `private final boolean[] keyFlags` | The scratch flags tileKey() reads a part-owned tile's ownership into. |
| 10581 | `private final Map<Long, List<DrawnSite>> siteLists` |  |
| 10584 | `private final Map<Long, Long> siteListVersion` |  |
| 10586 | `private final Map<Long, Map<Long, Long>> siteListConsulted` | Beside siteListVersion (MSB1): for a kept list that asked other districts' runs to tell which of two sites on one box to keep, those districts' keys and the versions they had - the list is stale when one moved. |
| 10589 | `private long siteGen` | How many times the site lists were all let go because the holdings' states moved (reconcile(), forgetPainted()): a list is kept against its district's version and this, so is a stamp worked out from them (ownKey(), ba... |
| 10648 | `final List<Integer> own` |  |
| 10649 | `final List<Walked> edge` |  |
| 10858 | `private final Map<District, List<DrawnSite>> minedBySource` |  |
| 10859 | `private byte[] scratch` |  |
| 11009 | `private boolean journalling` | Whether the month's runs are being journalled: only inside reconcile()'s layRuns() and layShore(), never the canonical deal, a square city, a sidecar's read or a harness's own laying. |
| 11012 | `private boolean reachAtStart` | highwaysReach() as the month began: the districts the month changes are read as the highways were drawn then. |
| 11015 | `private final Map<Long, byte[]> journalWas` | The districts the month has read so far, by key: each one's kinds as they were before the month's first change to it. |
| 11018 | `private long lastWitnessed` | The key of the district the witness was told of last: a stretch is told of one district plot by plot. |
| 11021 | `private final CityRuns.Witness witness` | The witness set on the runs for the length of a month's laying. |
| 11024 | `private long journalDropped` | How many plots' records a plan's input has left out because the journal did not end on the runs as they stand (rule (b) of fixedLogInto()): a journal that disagrees with today's runs is a bug, and MapCheck holds this ... |
| 11067 | `private final java.util.ArrayDeque<byte[]> kindsPool` | The 64 KB arrays kindsOf() fills, kept from month to month (GT1): each month's journal made a pair for every district the runs changed, about half a megabyte a month at 10 billion people and all the garbage the month ... |
| 11161 | `private final java.util.Set<Long> journalTouched` | The world districts the witness was told of this month that the map does not hold, as column << 32 ^ row: not journalled, but a reserve beside a district it holds may have moved. |
| 11168 | `private List<long[]> reserveLaid` | The interchanges' reserves that were laid (Site.got()) as the last journalled month ended, each {x0, y0, w, h} in world plots, over the districts the highways lie in and the margin about them; null until first asked (... |
| 11171 | `private CityRuns reserveRuns` | The runs (and their version) the reserves were last found against, and the purchases then: what the next month's changes are found against. |
| 11172 | `private long reserveRunsAt` |  |
| 11173 | `private int reservePurchasesSeen` |  |
| 11180 | `private final java.util.Set<Long> minedTouched` | The world districts a mine or well came to or left since the last journalled month, as column << 32 ^ row (markRun(), relay()): where a mined site's box may have moved, which a reserve may not take (reserveBlocked()). |
| 11329 | `private List<long[]> reservesMovedNow` | The reserves that came or went as the last month ended, when reservesEnded() knew them without comparing the whole sets; null when it did not. |
| 11524 | `private final java.util.Set<District> planAllocationOwners` | Sites, yards and shore works take units out of the plan at the month they do so, and return them as arrivals at the month they stop. |
| 11525 | `private final java.util.Set<District> siteExclusionDirty` |  |
| 11854 | `private final CityMap map` |  |
| 11855 | `private final int minX, minY` |  |
| 11857 | `private final int[] widths, heights` | Each level's grid: its width, height and nodes (NODE_WIDTH numbers each, row by row). |
| 11858 | `private final long[][] nodes` |  |
| 11859 | `private final int count` |  |
| 12126 | `private long lastStamp` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 148 | 12296 | **type** `public final class CityMap` | The city map's data: the city's buildings counted by type in each 7.68 km district of its land, placed month by month so nothing placed ever moves, each district's street plan kept for the painter with what it cannot ... |

### THE GEOMETRY (lines 150-249)

| line | len | member | says |
|---:|---:|---|---|
| 176 | 3 | `static { ... }` |  |
| 213 | 8 | `static { ... }` |  |

### A DISTRICT (lines 250-520)

| line | len | member | says |
|---:|---:|---|---|
| 255 | 263 | **type** `public static final class District` | One district: where it is, its free plots, the ground and the plots used, its owned sites, its counts by type. |
| 355 | 7 | `District(int dx, int dy, int types, double order)` _(in CityMap.District)_ |  |
| 364 | 12 | `void touch(int t)` _(in CityMap.District)_ | Notes that type t was changed here (add()): what logChanges() reads of a district that was logged before. |
| 378 | 1 | `public int owned()` _(in CityMap.District)_ | Its free plots (owned and buildable, its sites' plots among them). |
| 380 | 1 | `public double used()` _(in CityMap.District)_ | The plots of ground its buildings use: each type's count x its land in plots. |
| 382 | 1 | `public long usedCells()` _(in CityMap.District)_ | The whole plots its buildings and roads are drawn on. |
| 383 | 1 | `public int count(int t)` _(in CityMap.District)_ |  |
| 384 | 5 | `public int sites(Resource r)` _(in CityMap.District)_ |  |
| 390 | 1 | `long room()` _(in CityMap.District)_ | Its room in whole plots: PLAN_FILL of its owned plots, what its plan can draw (CL3; every owned plot before). |
| 392 | 1 | `long freeCells()` _(in CityMap.District)_ | Its room left in whole plots, never below nothing (0.7.64; in ground, half square feet, before). |
| 394 | 1 | `long freeRoad()` _(in CityMap.District)_ | ...and for roads: its whole room, no more than its plots inside the edge rings less its road. |
| 397 | 1 | `public int logSize()` _(in CityMap.District)_ | How many records its log holds. |
| 400 | 1 | `public int journalSize()` _(in CityMap.District)_ | How many records its journal of the runs holds (batch FX7). |
| 407 | 28 | `void logAdd(int month, int t, int change)` _(in CityMap.District)_ | Adds a change of type t, made in a month, to its log: a record at the end, or - when the month's records after the first batch already hold the type - into that one (one record to a type and month; gone when the two c... |
| 437 | 5 | `void rehash()` _(in CityMap.District)_ | Its log's hash worked out again from its records. |
| 443 | 4 | `private static long fold(long h, int month, int t, int change)` _(in CityMap.District)_ |  |
| 449 | 7 | `boolean sameLog(District b)` _(in CityMap.District)_ | Whether its log and b's are the same: the count of records, the first batch and every record. |
| 458 | 5 | `boolean sameJournal(District b)` _(in CityMap.District)_ | Whether its journal of the runs and b's are the same: the count of records and every record. |
| 469 | 19 | `void jAdd(int month, int plot, int before, int after)` _(in CityMap.District)_ | Adds the change of a plot's kind from `before` to `after`, made in a month, to its journal (batch FX7): a record at the end - the month never falls, one before the journal's last is the last's - or, when the plot has ... |
| 490 | 11 | `void jAppend(int month, int plot, int before, int after)` _(in CityMap.District)_ | ...a record at the end, for a month later than the journal's last (a month's first records need no look for a plot's own). |
| 503 | 8 | `private void jFold(int month, int rec)` _(in CityMap.District)_ | Folds one record into its journal's hashes. |
| 513 | 4 | `void jRehash()` _(in CityMap.District)_ | Its journal's hashes worked out again from its records. |
| 519 | 1 | `static long key(int dx, int dy)` |  |

### THE STATE (lines 521-632)

| line | len | member | says |
|---:|---:|---|---|
| 545 | 1 | `private static long spread(long k)` | A key() spread over all 64 bits: multiplied by an odd constant, which is one-to-one on 64 bits, so equal keys stay equal and different ones different. |
| 548 | 1 | `private District districtAt(long k)` | The district under a key() (null for none): byKey, through spread(). |
| 551 | 1 | `private void indexDistrict(District d)` | Files a district in byKey under its key. |
| 554 | 1 | `private void unindexDistrict(District d)` | Takes a district out of byKey. |
| 569 | 12 | `private CityMap(World.Key worldKey, long siteX, long siteY, BuildingVisual.Type[] types)` |  |
| 583 | 1 | `public long seed()` | The world's seed. |
| 586 | 1 | `public int month()` | The month of its last change (CL3): the month its districts' newest log records are dated. |
| 589 | 1 | `public World.Key worldKey()` | The world's key (0.7.115): World.of(worldKey()) is the ground it is drawn on. |
| 592 | 1 | `public BuildingVisual.Type[] types()` | The types it counts, by id. |
| 595 | 1 | `public List<District> districts()` | Its districts, nearest the founding site first. |
| 598 | 1 | `List<District> chainOrder()` | Its districts in the chain's own order (MB1), the order its bands are cut of. |
| 601 | 1 | `public District district(int dx, int dy)` | The district at (dx, dy) from the founding site's, or null. |
| 604 | 1 | `public Pyramid pyramid()` | The pyramid. |
| 607 | 1 | `public boolean measured()` | Whether its districts were measured on the ground (false for a harness's square city, whose capacities were given). |
| 610 | 9 | `public long[] totals()` | Every type's count over all districts, a copy: kept against changes() (FR9: the screen reads it once a month), since a count never moves without one. |
| 625 | 1 | `public CityLand land()` | The land it was drawn on. |
| 628 | 1 | `long baseDX()` | The founding site's district's column, absolute. |
| 631 | 1 | `long baseDY()` | ...and row. |

### BUILDING ONE: CANONICALLY, FROM A SIDECAR, OR A HARNESS'S SQUARE (lines 633-803)

| line | len | member | says |
|---:|---:|---|---|
| 647 | 4 | `public static CityMap canonical(CityLand land, Function<Resource, double[]> remaining, BuildingVisual.Type[] types, long[] counts)` | A map drawn canonically (spec-land 2.5): the land's districts measured, then each type in proportion in every district, inner first, the remainders by largest remainder; mines and wells on their sites. |
| 656 | 4 | `public static CityMap canonical(CityLand land, Function<Resource, double[]> remaining, BuildingVisual.Type[] types, long[] coun...` | ...in a given month (CL3): the month its districts' logs date the deal by, each log one batch (firstBatch) of its counts as the deal gave them. |
| 665 | 4 | `public static CityMap canonical(CityLand land, Function<Resource, double[]> remaining, BuildingVisual.Type[] types, long[] coun...` | ...on the landmasses the game hands over (ET5): the districts are measured with the island rule's mask from the start, so nothing is dealt to ground that is no room; null for a city on one landmass, and then the same ... |
| 673 | 18 | `public static CityMap canonical(CityLand land, Function<Resource, double[]> remaining, BuildingVisual.Type[] types, long[] coun...` | ...and the long bridges that stand (ET6, bridgePicture()), laid with the runs; null or empty for none, and then the same map as the form above. |
| 702 | 4 | `static CityMap square(long seed, long siteX, long siteY, BuildingVisual.Type[] types, int side, int capacity, long[] counts)` | A HARNESS'S SQUARE CITY (the design's scale case): side x side districts round the founding site, every one owned and holding `capacity` plots - a city of any size at one density without measuring its ground; a distri... |
| 708 | 33 | `static CityMap square(World.Key world, long siteX, long siteY, BuildingVisual.Type[] types, int side, int capacity, long[] counts)` | ...on the world a key names (0.7.115): EarthTerrainCheck's screen on Earth. |
| 742 | 16 | `private District newDistrict(int dx, int dy)` |  |
| 763 | 14 | `private void moved(District d)` | District d's counts or ground moved: its version bumped (what its sites' list, its plan and its weight are kept against), and it is queued for the pieces' next weighing. |
| 787 | 16 | `private void keepFree()` | freeOf and freeRoadOf, current. |

### THE ROOM TREE (UP8, 2026-11-08) (lines 804-964)

| line | len | member | says |
|---:|---:|---|---|
| 816 | 7 | `private long[] treeOver(long[] leaves)` |  |
| 825 | 9 | `private void setLeaf(long[] tree, int i, long v)` | Leaf i of a room tree to v, the nodes above it to the larger of their children (stopping where one does not change). |
| 836 | 18 | `private int firstAtLeast(long[] tree, int from, long x)` | The least district index j >= from, below the districts' count, whose value in the room tree is at least x; the count when there is none. |
| 856 | 16 | `private int lastAtLeast(long[] tree, int from, long x)` | The greatest district index j <= from, not below 0, whose value in the room tree is at least x; -1 when there is none. |
| 874 | 5 | `private int leftmostMax(long[] tree)` | The least district index holding the room tree's maximum (the districts are not empty). |
| 881 | 10 | `boolean freeKept()` | True when the room the walks read is each district's own: freeOf and freeRoadOf equal freeCells() and freeRoad() of every district and every tree node is the larger of its children (a harness's exactness check); true ... |
| 892 | 6 | `private boolean treeKept(long[] tree, long[] leaves)` |  |
| 900 | 1 | `int lastOverflows()` | How many place()s of the last reconcile() put buildings into roomiest(): the districts had no room for them (a harness reads it). |
| 904 | 10 | `private void sortDistricts()` |  |
| 922 | 12 | `private void rebuildChain()` | The chain's own order (MB1), what the bands are cut of: the districts by the rank of their first purchase - the smaller of the first holding to own a plot of the square and the first to have a site tallied in it - the... |
| 936 | 7 | `private int rankOf(District d)` | A district's rank in the chain (MB1): the smaller of the first holding owning a plot of its square - found once it is, as purchases only append - and the first to have a site tallied in it; Integer.MAX_VALUE for neither. |
| 945 | 13 | `private void rangeTypes()` | Each type's lowest and highest district index holding it. |
| 959 | 5 | `private void advanceCursors()` |  |

### MEASURING THE GROUND: OWNED DRY PLOTS (lines 965-1252)

| line | len | member | says |
|---:|---:|---|---|
| 970 | 27 | `private void measureAll()` | Every district the land's owned box reaches, measured; the coarse look first when there are many. |
| 999 | 28 | `private boolean[] coarseLand(int dx0, int dy0, int nx, int ny)` | Which districts have land in or beside them, by a sample a tile (COARSE_STRIDE): a district all sea there, with all-sea neighbours, is taken as sea and not measured. |
| 1031 | 3 | `int ownership(int dx, int dy)` | Whether the city owns none, some or all of a district: the grid's cover of it, a level-8 block (spec-grid 2.4; by its radii and lanes until 0.7.66). |
| 1036 | 3 | `private static int cover(int c)` | LandGrid's NONE, SOME or ALL as this class's. |
| 1041 | 5 | `double[] ownedBox()` | The land's owned box from the site, in plots, inclusive {dx0, dy0, dx1, dy1}: its reach each way (an empty land, the site's plot). |
| 1062 | 64 | `private void measure(District d, int own)` | Counts a district's free plots, tile by tile and plot by plot (0.7.64): owned and buildable - the ground the model builds on, a resource's sites with it (a mine stands on its site; another building takes a site's plot... |
| 1134 | 43 | `private void measureRoom(District d, int own)` | (PLN2) A district's room alone, its free plots (owned) and those inside the tiles' edge rings (inner), exactly as measure() counts them, its tiles' detail left to be measured on demand (tileFree(), as after a sidecar ... |
| 1179 | 12 | `String roomAstray()` | (PLN2) The first district whose room measureRoom() set differs from measure()'s plot-by-plot count, as "dx,dy owned/inner against owned/inner"; null for none: a harness's. |
| 1193 | 18 | `private List<long[]> siteSquares(long bx0, long by0, long bx1, long by1)` | Every site's square, {x0, y0, x1, y1} in plots inclusive, of every resource in fields, owned or not, that reaches into a box of plots: the plots the painter keeps as fields. |
| 1213 | 10 | `private District measureNew(int dx, int dy, int own)` | A district not on the map yet, measured, and kept only when it holds free ground (or, since ET5, owned ground the island rule masks): a district of water joins the map only when a site in it needs one (tallySites()). |
| 1225 | 1 | `public short[] tileFreeOf(District d)` | A district's tiles' free plots (a copy), counted if they were not: for a harness and a probe. |
| 1232 | 12 | `short[] tileFree(District d)` | A district's tiles' free plots, counted if they were not (after a sidecar is read, for a harness's square city, or after measureRoom()); its room stands as it was. |
| 1246 | 6 | `private boolean roomBehind(District d)` | (PLN2 review) Whether a district's room predates its ground: the land drawn again since the map measured it, or a purchase syncLand() has not yet measured reaching it (the districts it recounts). |

### THE LAND CHANGED: A PURCHASE, OR THE LAND DRAWN AGAIN (lines 1253-1300)

| line | len | member | says |
|---:|---:|---|---|
| 1263 | 37 | `boolean syncLand()` | Catches the map up with its land: every district a new purchase touches recounted (new ones added); true when the land was drawn again (a restatement, a conversion), which the caller answers with a canonical map. |

### PLACING: THE MONTH'S CHANGE, AND THE CANONICAL ALLOCATION (lines 1301-1491)

| line | len | member | says |
|---:|---:|---|---|
| 1316 | 3 | `public boolean reconcile(long[] model)` | THE MONTH (spec-land 2.5, star 12): the land caught up, then each type's change placed - new buildings into the first district with room (nearest first; farms, utilities, mines and wells, the railway and the car plant... |
| 1321 | 60 | `public boolean reconcile(long[] model, int month)` | ...in a given month, the game's: what the districts' logs date the month's changes by. |
| 1389 | 3 | `void logChanges()` | THE LOG (CL3): into the log of every district whose counts may have moved (logDirty), a record {month, type, change} for each type whose count is not what was last logged, the types in id order, at the map's month; th... |
| 1394 | 12 | `void logChanges(boolean all)` | ...of every district, dirty or not (all): what a sidecar is written after, so a count moved by hand (a harness's) is a record too and what is written always adds up. |
| 1417 | 38 | `private void logOne(District d, boolean all, boolean queued)` | District d's change since it was logged, into its log (a district not dirty is passed unless `all`). |
| 1457 | 6 | `private void batchLogs()` | Every district's whole log becomes one batch in today's order after a canonical deal or a square city's construction. |
| 1468 | 1 | `public long changes()` | How many changes the map has taken since it was drawn: when it moves, a view stamps the tiles it shows again (batch J4). |
| 1477 | 5 | `void rebind(CityLand live, Function<Resource, double[]> liveRemaining)` | A map drawn away from the screen's thread, on a copy of the land (Game.MapDraft, batch J4), bound to the city's own land and what remains of its resources before it is kept: the copy was the land as it stood, field fo... |

### ROADS FOLLOW THEIR BUILDINGS (0.7.72, batch N3) (lines 1492-2082)

| line | len | member | says |
|---:|---:|---|---|
| 1510 | 9 | `double roadShareOf(long[] model)` | The model's road plots over its other whole plots. |
| 1521 | 9 | `long buildingRoom(District d, long each)` | How many buildings of `each` whole plots district d has room for, keeping room for the road they and its buildings need at the city's share: k with k x each plus the road short of share(d's other plots + k x each) no ... |
| 1532 | 4 | `boolean hasRoomFor(District d, int t)` | Whether district d has room for one more of type t, as the month places it (MapCheck 2 asks). |
| 1538 | 3 | `double roadLacking(District d)` | The road a district's buildings lack, in plots, at the city's share: share x its other plots less its road plots. |
| 1550 | 28 | `private int placeRoad(int t, long n)` | Places n more roads of type t, one at a time: each into the district, of those the month's buildings went into, whose buildings lack road the most and that has room for it inside its tiles' edge rings, the nearer on a... |
| 1593 | 4 | `private boolean lackFirst(int i, int j)` | Whether heap entry i comes before entry j: more lacking, then the lower index. |
| 1599 | 6 | `private void lackAdd(double lack, int index)` | An entry added at the end, the heap not kept (placeRoad() makes it a heap after). |
| 1606 | 10 | `private void lackPush(double lack, int index)` |  |
| 1618 | 10 | `private int lackPoll()` | The first entry's district index, taken off the heap. |
| 1630 | 10 | `private void lackDown(int k)` | Entry k sifted down to its place below. |
| 1641 | 4 | `private void lackSwap(int i, int j)` |  |
| 1647 | 59 | `private int place(int t, long n)` | Places n more of type t: into the first districts with room for its whole plots in its direction (a road's inside its tiles' edge rings; since 0.7.72 a building's keeping room for its road, buildingRoom()), the rest i... |
| 1725 | 8 | `private int passed(int kind, long each, int i)` | Where a walk of `kind` for buildings of `each` plots from cursor i may start (WALKS PASSED). |
| 1735 | 17 | `private void notePassed(int kind, long each, int to)` | A walk of `kind` for `each` plots found no room before district index `to` (WALKS PASSED). |
| 1793 | 15 | `private int[] campusTypes(int g)` |  |
| 1810 | 3 | `private int[] campusTypes()` | The refinery's unit types, by id. |
| 1815 | 3 | `long campusCells(District d)` | The refinery's ground in district d, in the whole plots its units are drawn on. |
| 1820 | 6 | `long campusCells(District d, int g)` | ...a group's (0.8.0). |
| 1828 | 3 | `District campusDistrict()` | The district holding the most of the refinery's ground, the nearer on a tie; null when it has none. |
| 1833 | 17 | `District campusDistrict(int g)` | ...of a group's (0.8.0). |
| 1852 | 24 | `int gatherCampus()` | The refinery's units in other districts moved into its campus district while it has room, the largest kinds first, then by district in the map's order (a sidecar older than FORMAT 6, read). |
| 1878 | 5 | `District roomiest()` | The district with the most room left, the nearer on a tie: where what no district has room for goes, to be drawn smaller there. |
| 1885 | 21 | `private int remove(int t, long n)` | Takes n of type t away: an inner type from the outermost district holding it in, an outer type from the innermost out. |
| 1908 | 3 | `private void add(District d, int i, int t, long k)` | Adds k (negative to take away) of type t to the district at index i, keeping its ground and plots used, the running total, the type's range, the cursors and the pyramid. |
| 1913 | 29 | `private void add(District d, int i, int t, long k, boolean sited)` | ...a mine or well on a site (sited) taking its whole plots too: its site is its ground, the land the model gives it. |
| 1944 | 5 | `long usedOf(District d)` | The ground a district's buildings use, in half square feet: each type's count x its land, twice. |
| 1951 | 7 | `long roadOf(District d)` | The road plots a district holds. |
| 1960 | 5 | `long cellsOf(District d)` | The whole plots a district's buildings and roads are drawn on, a mine or well on its site taking its own. |
| 1976 | 106 | `private void allocate(long[] counts)` | THE CANONICAL ALLOCATION (spec-land 2.5): the mines and wells on their sites first (0.7.64), then the city's footprint F, in the whole plots it is drawn on, shared inner first - each district its share of F, min(its r... |

### MINES AND WELLS ON THEIR SITES (spec-land 2.4, 2.5) (lines 2083-2657)

| line | len | member | says |
|---:|---:|---|---|
| 2098 | 7 | **type** `static final class SiteIndex` | Every owned site of the SITED resources: per resource and holding, the districts holding them, nearest first, and how many in each. |
| 2107 | 3 | `int holdingOf(long dx, long dy)` | The holding a plot (dx, dy) from the site lies in: 0 the centre, k the k-th purchase, -1 none - the grid's owner (spec-grid 2.4). |
| 2112 | 17 | `private List<Deposit> fieldsNear(Resource r, double bx0, double by0, double bx1, double by1)` | The fields of a resource that reach into a box of plots: the world's as the city sees them (CityLand.fieldsIn(): its old world's ground's own, 0.7.99), and a converted centre's legacy iron field. |
| 2131 | 4 | `Deposit legacyField()` | A converted centre's legacy iron field, as a field of its sites at its plot (cell -1). |
| 2143 | 9 | `SiteIndex siteIndex()` | The site index: every owned site of the SITED resources by holding and district, built with the map and extended by each purchase (a new holding's sites are those of the fields centred on its ground, wherever they lie). |
| 2158 | 73 | `private void tallySites(SiteIndex ix, int from, double bx0, double by0, double bx1, double by1)` | Adds to the index the sites of holdings `from` on that lie in a box of plots from the site, and lays its lists out again: a new index object, so the walks lay themselves out again too. |
| 2233 | 3 | `public long ownedSites(Resource r)` | The owned sites of a SITED resource on the map. |
| 2238 | 9 | `public long ownedSites(Resource r, Deposit.FieldType type)` | ...of one type of its fields (0.8.0, batch I14), or of all of them (null): what a works of that type may stand on. |
| 2249 | 3 | `private boolean onSites(int t)` | Whether type t stands on its resource's sites (placeSited()): a site of a SITED resource, and sites to take - any other building, a site on none, placed as any building is, so the districts always sum to the counts. |
| 2254 | 4 | `static int slotOf(Resource r, Deposit.FieldType type)` | The slot of a resource's fields of a type, or -1 (not SITED, or a type not the resource's). |
| 2264 | 5 | `static int holdingState(double listed, double left)` | A holding's state for a resource from what remains in it: UNWORKED, WORKING or WORKED_OUT (one that listed none, unworked). |
| 2271 | 7 | `int[] holdingStates(Resource r)` | Each holding's state for a resource, the centre first. |
| 2299 | 11 | **type** `private static final class Walk` | One slot's sites in the order works take them (layWalk()), and how far its claims have filled them. |
| 2308 | 1 | `long free()` _(in CityMap.Walk)_ |  |
| 2312 | 9 | **type** `private static final class Lay` | One SITED resource's works on its sites: its slots' walks, laid against an index and its holdings' states, and each claim's works on each slot and on none. |
| 2328 | 19 | `int[] claims(int k)` | A SITED resource's claims: its typed works first, by their type's slot, then those on ANY of its fields; within each the larger first (BuildingVisual.Type.sites()), then by id - first fit decreasing, as LandManager.fi... |
| 2349 | 4 | `private int claimSlot(int t)` | A claim's slot to sort by: its type's, or past every slot for ANY (or a type not its resource's). |
| 2355 | 9 | `private int[] slotsOf(int k, int t)` | The resource's own slots (indexes into Lay.walks) a claim stands on, in order: its type's alone, or every one for ANY. |
| 2366 | 8 | `private boolean lastOnItsSlots(int k, int c)` | Whether claim c is the last laid on each of its slots: no later claim stands on any of them. |
| 2384 | 26 | `private void placeSited(long[] model)` | Puts each SITED resource's works on its sites (spec-land 2.4, 2.5; since 0.8.0 every type of them, by the type of its field and on as many sites as it takes): in each slot the first sites in acquisition order whose ho... |
| 2412 | 35 | `private void relay(int k, SiteIndex ix, int[] states, long[] want)` | Lays a resource's works on its sites again: every one of its types taken off the map, then each claim in order on its slots' walks from their first site. |
| 2449 | 36 | `private void restand(int k, Lay lay, int c, long n)` | One claim to a new count: more filled onto its slots in order from where they stand, then on none; fewer taken off what stands on none first, then off its slots from the last back. |
| 2487 | 23 | `private Walk layWalk(SiteIndex ix, int[] states, int k)` | The walk's order: holdings not worked out in acquisition order, then the worked-out; within each, its districts nearest first. |
| 2512 | 36 | `private long fill(Walk w, int t, int each, long n)` | Up to n works of type t, `each` sites apiece, onto a walk from its next free site - only while a whole one has room - each counted in the district of its first site. |
| 2550 | 28 | `private void empty(Walk w, int t, int each, long n)` | n works of type t, `each` sites apiece, taken back off a walk from its last taken site: the last claim on it, so they are the ones there. |
| 2580 | 30 | `private void markRun(District d, int slot, int holding, int t, int m)` | m more (or fewer) sites of a district's slot, of one holding, under a works of type t: its painting's runs. |
| 2612 | 6 | `private void count(District d, int t, long q)` | q more (or fewer) works of type t counted on sites in a district. |
| 2620 | 3 | `private void sitedNow()` | The mines and wells stood on their sites (placeSited()), once, before anything reads a district's counts less them: a plan's inputs and its stamp (0.7.88), as the sites' lists do. |
| 2624 | 11 | `private District home()` |  |
| 2636 | 1 | `private static int indexOf(District d)` |  |
| 2639 | 4 | `static int siteSlot(Resource r)` | Where a resource sits among SITED, or -1. |
| 2645 | 12 | `private void clearType(int t)` | Takes every one of type t off the map (its sites' runs are its resource's lay's to clear: relay()). |

### THE DRAWN PLANS: EVERY DISTRICT FROM ITS STREET PLAN (0.7.88, batch (lines 2658-3424)

| line | len | member | says |
|---:|---:|---|---|
| 2731 | 38 | **type** `static final class DrawnCurve` | A district plan's curve as the painter reads it (batch CL4, slice D; DistrictPlan.Curve): kept small - the map keeps up to PLANS_KEPT of these for a city - its geometry as numbers and the plots it is laid on and reach... |
| 2743 | 22 | `DrawnCurve(DistrictPlan.Curve c)` _(in CityMap.DrawnCurve)_ |  |
| 2767 | 1 | `long bytes()` _(in CityMap.DrawnCurve)_ | The bytes it holds, about. |
| 2776 | 3 | `public static int sidingLeast()` | The fewest plots a siding must have to be drawn: those of a unit train of hoppers (TrainSchedule.Kind.HOPPER.length(), 41.4, so 42), the only train that runs to a works' siding. |
| 2784 | 176 | **type** `public static final class Drawn` | A district's plan as the painter reads it (0.7.88): each tile's street codes and its buildings' boxes, and the figures a harness reads. |
| 2791 | 20 | `long digest()` _(in CityMap.Drawn)_ |  |
| 2813 | 13 | `private static long hashOf(byte[] a)` _(in CityMap.Drawn)_ | An array of bytes folded into one number, eight a word; a fixed number for none. |
| 2828 | 7 | `private static long hashOf(int[] a)` _(in CityMap.Drawn)_ | ...ints, two a word. |
| 2837 | 6 | `private static long hashOf(double[] a)` _(in CityMap.Drawn)_ | ...doubles. |
| 2871 | 1 | `public int joinsOut()` _(in CityMap.Drawn)_ |  |
| 2872 | 1 | `public int partedOut()` _(in CityMap.Drawn)_ |  |
| 2873 | 1 | `public int seamsSurfaced()` _(in CityMap.Drawn)_ |  |
| 2880 | 20 | `long bytes()` _(in CityMap.Drawn)_ | The bytes it holds, about: what the view's budget counts. |
| 2902 | 5 | `public long[] buildingsByType(int types)` _(in CityMap.Drawn)_ | Its plan's buildings, by type id: the boxes counted. |
| 2909 | 6 | `public byte codeAt(int x, int y)` _(in CityMap.Drawn)_ | The street code its plan lays on plot (x, y) of its frame: the district's 256 x 256 and its east column and south row (x or y = DISTRICT); 0 for none. |
| 2917 | 6 | `byte codeBase(int x, int y)` _(in CityMap.Drawn)_ | ...its plan's alone, the streets laid to the packed buildings (laid) left out: what the trucks' trips look for their way over (MF1). |
| 2925 | 1 | `static byte codeIn(byte[] t, int x, int y)` _(in CityMap.Drawn)_ | A packed tile's code at plot (x, y) of it. |
| 2928 | 3 | `static void unpack(byte[] t, byte[] out)` _(in CityMap.Drawn)_ | A packed tile's codes, a byte a plot row by row, into out. |
| 2933 | 14 | `static byte[] pack(byte[] plots)` _(in CityMap.Drawn)_ | A tile's codes (a byte a plot row by row) packed by row: each row's pattern once, in the order first met. |
| 2949 | 1 | `public double surface(int kind)` _(in CityMap.Drawn)_ | Its surface in plots of kind (BuildingVisual's GRAVEL to HIGHWAY). |
| 2951 | 1 | `public int streets()` _(in CityMap.Drawn)_ | The plots of street it lays, and those of them tracks. |
| 2952 | 1 | `public int tracks()` _(in CityMap.Drawn)_ |  |
| 2954 | 1 | `public int placed()` _(in CityMap.Drawn)_ | Buildings its plan placed, and refused (carried on). |
| 2955 | 1 | `public int refused()` _(in CityMap.Drawn)_ |  |
| 2957 | 1 | `public double surplus()` _(in CityMap.Drawn)_ | Road it has no street for, in plots; of a kind. |
| 2958 | 1 | `public double leftover(int kind)` _(in CityMap.Drawn)_ |  |
| 2962 | 9 | `static byte paintCode(short code)` | A plan's street code as the painter reads it (TilePainter's S_ codes): DistrictPlan's kind and width, its role - an arterial, a boulevard's, or a street (a cell's, along a cut, the join's) - and a bridge. |
| 2973 | 97 | `static Drawn drawnOf(DistrictPlan p, long stamp)` | A plan packed for the painter, with its stamp. |
| 3080 | 35 | `static int[][] accessWays(DistrictPlan p)` | A plan's access roads as ways of plots (FR5, slice B; Drawn.access): for each road the plan laid (DistrictPlan.accessRoads, those that have a gate and an end - a work that already stood on one has neither) the shortes... |
| 3117 | 3 | `static int box(int x, int y, int w, int h, boolean packed)` | A box packed into an int: x, y, w - 1 and h - 1 at five bits each, PACKED_BIT when packed at the city's edge. |
| 3122 | 24 | **type** `static final class Link` | A district's link in the chain (R7): the stamp of its own inputs, what was carried to it and what it carried on ({month, code} pairs in the order they came, since CL3 - the month each came in, so the spill keeps its t... |
| 3138 | 5 | `Link(long own, int[] in, int[] out, long[] free, long[] streets, byte[][] margins, long marginsHash, District[] earlier, long[]...` _(in CityMap.Link)_ |  |
| 3144 | 1 | `long stamp()` _(in CityMap.Link)_ | Its plan's stamp: its own inputs and what came in. |
| 3148 | 5 | `int linksAstray()` | How many of the links kept bear a stamp other than stampOf()'s of their own inputs and carry worked out afresh, or a margins' hash other than marginsHashOf()'s of their margins: none (batch UP3, UP5; MapCheck 18's - L... |
| 3155 | 9 | `static long marginsHashOf(byte[][] m)` | A plan's margins hashed, all five arrays (Link.marginsHash; batch UP5): everything the plans after it read of it (readNeighbours()), so a link's `read` holds these and a plan made again whose margins did not move leav... |
| 3166 | 8 | `static long stampOf(long own, int[] in)` | A plan's stamp: its own inputs' and the carry in's, {month, code} pairs (CL3): the list's length and every entry folded, zeros included, in order - so two different lists never stamp alike, a list of none and no list ... |
| 3180 | 21 | `static int[] countsOf(int[] pairs, int types)` | A carry's {month, code} pairs as counts by type (CL3): the arrivals (code >= 0, a type id) less the departures (code < 0, ~k: the building the k-th pair brought, so the type of that pair) - what the packing at the edg... |
| 3203 | 14 | `static int[] arrivalsOf(int[] pairs, int types)` | The carry's buildings still standing, in arrival order. |
| 3223 | 16 | `static byte[][] marginsOf(DistrictPlan p)` | A plan's frame edges' street codes (M_WEST to M_SOUTH) and which of them are parted (M_PARTED). |
| 3247 | 8 | `District[] earlierOf(District d)` | The districts about d (AROUND's order) that come before it in the map's order, in its band (0.7.89; CHAIN_BAND; the bands are of the chain's own order, MB1), null for the rest: whose plans its plan reads - which of it... |
| 3257 | 4 | `static byte marginAt(byte[][] m, int x, int y, int ox, int oy)` | Where district d's frame plot (x, y) lies in the frame of its neighbour at offset (ox, oy), read from that plan's margins - a plot of its frame's edge - or 0 when it is not on them. |
| 3263 | 4 | `static boolean partedAt(byte[][] m, int x, int y, int ox, int oy)` | ...whether the street there is parted from the network (M_PARTED); false where it is not on them. |
| 3269 | 9 | `private static int marginOf(int x, int y, int ox, int oy)` | ...which margin and place: the margin (M_WEST to M_SOUTH) << 16 \| the index along it, or -1. |
| 3291 | 46 | `static void readNeighbours(District d, District[] earlier, byte[][][] margins, DistrictPlan.Input in)` | What district d's plan reads of the plans before it (0.7.88), from their frames' edges (margins, AROUND's order; null for a district after it or none): ONE-SIDED SEAMS, its seams no district before it sharing them lay... |
| 3338 | 3 | `private static void open(DistrictPlan.Input in, int x, int y, byte code)` |  |
| 3343 | 21 | **type** `static final class Pack` | What the city has no room for, packed at its edge (R7): each edge district's packed boxes by tile, an int each as Drawn.boxes; how many were packed, how many drawn smaller than their own land, how many found no ground... |
| 3350 | 11 | `long digestOf(District d)` _(in CityMap.Pack)_ | A hash of what the packing holds for district d (batch UP5, tileKey()): its packed buildings' boxes and the streets laid to them, by tile. |
| 3413 | 1 | `static int band(int i)` | The band of the district at index i in the chain's own order (MB1; its chainIndex). |
| 3416 | 1 | `int bands()` | Bands in the chain's own order. |

### UP9-A: the lazy try backs off (2026-11-09) (lines 3425-4883)

| line | len | member | says |
|---:|---:|---|---|
| 3437 | 12 | **type** `static final class Backoff` | WHY (UP5-B; Jerus took the recommended way, 2026-10-31): at x 80 a grown month's carry nearly always moves, so the lazy try (a job that takes its old link if the carry arriving is its link's, else fails) failed in 24 ... |
| 3467 | 3 | `private long planEpoch()` | What the plans hang on, cheaply: the map's changes, and the land's purchases (a purchase owns ground at once, before the month measures it; the land drawn again draws a new map). |
| 3472 | 4 | `boolean isEdge(District d)` | Whether district d is at the city's edge: a neighbour of its eight is not on the map - where what the city has no room for is packed (R7). |
| 3491 | 14 | `long ownStamp(District d)` | A stamp of everything district d's own plan is drawn from but what is carried to it: its buildings and road by type (its mines and wells on sites apart) and the log they came in (CL3), the ground the city owns over it... |
| 3507 | 1 | `long[] ownStampCalls()` | How many own stamps were asked for since the map was drawn, and of those how many were worked out ({asked, worked out}): a harness's. |
| 3515 | 12 | `int[] ownStampsKept()` | How the own stamps kept stand (batch UP5; a harness's): {districts with one kept, those of them whose key is unmoved so that ownStamp() would hand the kept one out, and of those, how many differ from ownStampFresh() -... |
| 3543 | 30 | `private long ownKey(District d)` | A key of everything district d's own stamp is worked out from (ownStampFresh(), line by line), itself worked out from the version counters those inputs move and the few values that have none: equal keys, equal stamps ... |
| 3575 | 8 | `private long ownGlobalKey()` | The part of ownKey() that is the same for every district: the land, the landmasses, the site lists' generation, the runs and the shore. |
| 3585 | 43 | `long ownStampFresh(District d)` | ownStamp() worked out afresh, the kept one bypassed: what it is checked against. |
| 3630 | 17 | `private void sizeBands()` | The bands' arrays sized to the districts, every band to be checked again. |
| 3649 | 4 | `private void bandsStale()` | Every band to be checked again (a plan adopted). |
| 3655 | 22 | `private void checkBand(int b)` | Band b's links walked in the chain's own order (MB1) at the current epoch: its bandValidTo is the first whose own stamp moved, whose carry in is not the one before's carry on (none for the band's first), or (an edge d... |
| 3679 | 8 | `private void useBand(int b)` | Marks band b used, letting go of the bands used longest ago past BANDS_KEPT. |
| 3689 | 11 | `private void forgetBand(int b)` | Lets go of band b's links, plans and packing: drawn again when a screen asks for it. |
| 3702 | 8 | `private boolean allDrawn()` | Whether every band's links hold and its packing is current: the whole city drawn. |
| 3712 | 8 | `int[][] packedIn(District d)` | District d's band's packing of what the band cannot hold, by tile, when current; null for none. |
| 3722 | 8 | `int packedDrawnInBand(District d)` | Boxes drawn by this district's band, or -1 when its packing is out of date. |
| 3732 | 10 | `private boolean readHolds(Link l)` | Whether the edges of the plans a link read its neighbours' from are those standing: each such district's link bears the margins it read (they are before it in the map's order, walked first). |
| 3744 | 11 | `public boolean planned(District d)` | Whether district d's plan is drawn and current, and every link before it in its band holds; for an edge district, its band's packing too: its tiles paint without planning. |
| 3757 | 16 | **type** `public abstract static class Job` | A job to run away from the screen's thread (0.7.88): run() on any one thread, in the order handed out, then adopt() on the map's. |
| 3762 | 1 | `Job(CityMap map, long epoch)` _(in CityMap.Job)_ |  |
| 3764 | 5 | `public final synchronized void run()` _(in CityMap.Job)_ | Does the work: any thread, the jobs handed out in their order on one; safe to call twice. |
| 3769 | 1 | `abstract void work()` _(in CityMap.Job)_ |  |
| 3771 | 1 | `public final synchronized boolean done()` _(in CityMap.Job)_ | Whether it has run. |
| 3788 | 150 | **type** `public static final class PlanJob extends Job` | One district's plan: its inputs gathered on the map's thread, its ground read and its plan drawn by run(), with what the job before it carried on (R7). |
| 3824 | 4 | `PlanJob(CityMap map, District d, DistrictPlan.Input in, PlanJob after, int[] given, boolean edge, District[] earlier, Object[] ...` _(in CityMap.PlanJob)_ |  |
| 3830 | 10 | `PlanJob(CityMap map, District d, DistrictPlan.Input in, PlanJob after, int[] given, boolean edge, District[] earlier, Object[] ...` _(in CityMap.PlanJob)_ | A job with an input gathered, that takes its district's link (`old`, and its plan `oldDrawn`: both may be null) where it can. |
| 3842 | 9 | `PlanJob(CityMap map, District d, Link old, Drawn oldDrawn, long own, PlanJob after, boolean edge, District[] earlier, Object[] ...` _(in CityMap.PlanJob)_ | A lazy job (see above): `old` is its district's link, `oldDrawn` its plan or null, `after` the job before it in the chain (never null: the first that broke is planned). |
| 3853 | 16 | `private long[] readSources(byte[][][] m)` _(in CityMap.PlanJob)_ | Runs the jobs it reads (any thread, in the chain's order) and gives a hash of each one's margins, and their margins into m unless that is null; null when one of them made no plan. |
| 3871 | 12 | `private void takeOld()` _(in CityMap.PlanJob)_ | Its link's work taken as the job's own, nothing planned. |
| 3884 | 44 | `void work()` _(in CityMap.PlanJob)_ |  |
| 3930 | 1 | `public double ms()` _(in CityMap.PlanJob)_ | How long it took, in ms: a harness's figure (its plan's; its picture's apart, pictureMs()). |
| 3933 | 1 | `public double pictureMs()` _(in CityMap.PlanJob)_ | How long its picture took, in ms - its plots, and its pixels when it drew them: a harness's figure. |
| 3936 | 1 | `public boolean drewPicture()` _(in CityMap.PlanJob)_ | Whether it drew a picture (the one kept was not of its plots): a harness's figure. |
| 3940 | 55 | **type** `public static final class PackJob extends Job` | A band's packing at its edge (R7; the city's, in a city of one band): what its last link carried on, into its edge districts' free ground - their links', or the jobs' that make them. |
| 3950 | 4 | `PackJob(CityMap map, District[] edges, Object[] from, Object last, long[] tileOrder, long epoch)` _(in CityMap.PackJob)_ |  |
| 3955 | 39 | `void work()` _(in CityMap.PackJob)_ |  |
| 4004 | 8 | `public List<Job> planJobs(District d)` | The jobs that make district d's plan current (R7: every district before it in the map's order whose link does not hold, each after the one before it), and, for an edge district, the city's packing after them: to run i... |
| 4014 | 60 | `private PlanJob chainTo(int i, List<Job> out)` | The plan jobs up to the district at chain index i from its band's first, into out; the last job of the chain to it (handed out now or before), or null when its link holds. |
| 4076 | 1 | `long[] chainJobs()` | How the chain's jobs came out since the map was drawn, as adopt() kept them (batch UP5): {plans made, links taken as they stood, jobs that could do neither, plans made that were not needed, jobs handed out lazy (UP9-A... |
| 4079 | 8 | `java.util.Map<District, Object[]> linkSnapshot()` | The links kept as a harness compares them month to month (batch UP5): each district's {own, carry in, carry out, read, margins' hash, the link}. |
| 4089 | 1 | `Drawn drawnKept(District d)` | District d's plan as kept, null where it was let go (the plans kept are a harness's to compare, never made here). |
| 4092 | 5 | `void dropLink(District d)` | District d's link and plan let go, as a band's forgetting lets go all of its: a harness's, to see the chain plan one district and take the links of those after it (batch UP5, MapCheck 18). |
| 4099 | 1 | `void epochMoves()` | The map's epoch moved (planEpoch()) with nothing else: a harness's, for a chain handed out at a new epoch, the first time lazy. |
| 4102 | 4 | `boolean backingOff(District d)` | Whether district d's band hands its jobs out eager (the lazy try backing off, UP9-A) as of the last epoch its chain was asked at: for MapCheck 18 (UP9). |
| 4108 | 11 | `void carryMoves(District d)` | District d's link replaced by a copy whose carry in is a clone with its first entry one more, every other field as it was but the serial (a new one: it is a link made now), as a month that moved the carry arriving wou... |
| 4121 | 4 | `long[] linkDigest(District d)` | District d's link's margins hash, carry out and stamp as {stamp, margins' hash, hash of the carry out}, null for no link: a harness's. |
| 4127 | 10 | `private Object[] sources(District[] earlier)` | Each earlier district's plan as a job reads it: its job handed out at this epoch, else its link (it is before the job's district in the map's order, so one or the other holds). |
| 4139 | 24 | `private void packAfter(int b, List<Job> out)` | Band b's packing at its edge, after the chain to its last district, into out - unless it is current or handed out at this epoch. |
| 4165 | 21 | `private long[] tileOrder(List<District> edges)` | The edge districts' tiles in the order the packing spreads over them: each a district's index in `edges` and the tile, the farthest tile from the founding site first. |
| 4188 | 75 | `public boolean adopt(Job j)` | Keeps a job's work: a plan's link and its packed plan, the city's packing. |
| 4265 | 16 | `Drawn drawnOf(District d)` | District d's plan for the painter, made here when it is not current - every district before it in the map's order first where its link does not hold, and for an edge district the city's packing - on this thread: a har... |
| 4283 | 6 | `private void useLaid(District d, Drawn got)` | Takes up, into the plan got, the streets its band's packing has laid in district d (MF1): a plan lives past a packing, so it keeps which packing it took them from and takes the new one's when that moves. |
| 4291 | 7 | `void packed()` | Every band's packing at its edge, made here when it is not current (a harness's): the whole city drawn. |
| 4300 | 12 | `private int[] packSums()` | The bands' packings summed: {packed, smaller, none, beyond}; null when one is not current. |
| 4314 | 5 | `public int[] packedCounts()` | How many buildings the city has no room for in any district's plan, packed at its edge (R7; since 0.7.89 at its band's edge) - and how many of them drawn smaller than their own land, with no ground at all, or past the... |
| 4321 | 3 | `public int[] packedCountsIfDrawn()` | ...the same, or null when the packing is not current: the screen's thread, which never plans. |
| 4326 | 16 | `int[] packedWays()` | How the packed buildings stand (MF1), summed over the bands: {against a street, within REACH of one, at the end of a street laid to them, in the field (no street near), the streets laid, their plots, the longest}; eve... |
| 4344 | 7 | `public long[] legendFiguresIfDrawn()` | The legend's figures once every plan and the packing are drawn (never planned here: the screen's thread): {buildings packed at the city's edge, plots of road its streets do not carry (star RD2-4) - since 0.7.89 with t... |
| 4353 | 4 | `long dealtSpurTrack()` | The track plots of the Rail Spurs dealt to the plans' works (sidingsOf()), a spur's share of the model's spur track each: used by a siding the plans lay, so no longer the legend's "track more than the line uses" (batc... |
| 4359 | 10 | `public double[] leftoverByKind()` | The road the plans have no street for, by kind [0, gravel, paved, highway], over every district (made now if need be), and (0.7.89) the Elevated Highway plots the runs could not lay: a harness's - with the surface dra... |
| 4371 | 4 | `public long[] legendFigures()` | ...the same, made now if need be: a harness's. |
| 4377 | 1 | `public Drawn drawn(District d)` | District d's plan as drawn (made now if need be): a harness's and a probe's. |
| 4380 | 5 | `public int[][] carried(District d)` | What was carried to district d and what it carried on (R7), counted by type id, null for none - its link's, once planned. |
| 4395 | 5 | `public int[] carriedLog(District d)` | What was carried to district d as {month, code} pairs, in the order they came (CL3; Link.in), null for none - its link's, once planned. |
| 4407 | 5 | `public int[] carriedOnLog(District d)` | ...and what district d carried on as {month, code} pairs (Link.out: its plan's overflow log, DistrictPlan's OVERFLOW LOG - an arrival that found no place at {its month, its type}, the departure of one at {the month, ~... |
| 4414 | 1 | `int linksKept()` | The links kept (0.7.89: a band's let go past BANDS_KEPT): a harness's. |
| 4417 | 5 | `public long plansBytes()` | The bytes the kept plans hold: what MapTiles' budget counts. |
| 4434 | 25 | `static long[] freeGround(DistrictPlan.Input in, DistrictPlan p)` | A plan's free ground (R7), for an edge district: a bit a plot of the district's 256 x 256, set where the city owns ground a building may stand on (ET2: World.buildable(), dry and flat or foothill) no street, building,... |
| 4488 | 11 | `static long[] streetsOf(DistrictPlan p)` | The plots of a plan's streets (MF1), for an edge district: a bit a plot of the district as freeGround() has them, set where the plan lays a street of any kind but one beneath a highway - the streets a building is with... |
| 4501 | 25 | `static long[] dilate(long[] src, int steps)` | A district's plot mask grown by `steps` plots every way, across corners (a plot within `steps` of a set one, as the plan's reach is). |
| 4527 | 3 | `private static boolean bit(long[] m, int x, int y)` |  |
| 4531 | 5 | `private static void set(long[] m, int x, int y, boolean on)` |  |
| 4538 | 7 | `private static boolean anySet(long[] m, int x, int y, int w, int h)` | Whether any plot of the w x h box at (x, y) is set in m. |
| 4547 | 12 | **type** `private static final class Ground` | An edge district's ground as the packing works it: its free plots and its streets, the plots against a street and within REACH of one, and within LAID_MOST + 1 of one, where a street may be laid from (all as freeGroun... |
| 4551 | 7 | `Ground(long[] free, long[] street)` _(in CityMap.Ground)_ |  |
| 4561 | 28 | **type** `private static final class Fails` | The shapes each tile is known to hold no box of, at one way of standing: free ground only shrinks, so a shape that did not fit does not later (until a street is laid near the tile, which clear() answers). |
| 4565 | 5 | `Fails(int tiles)` _(in CityMap.Fails)_ |  |
| 4571 | 7 | `boolean holds(int ti, int ww, int hh)` _(in CityMap.Fails)_ |  |
| 4579 | 7 | `void add(int ti, int ww, int hh)` _(in CityMap.Fails)_ |  |
| 4587 | 1 | `void clear(int ti)` _(in CityMap.Fails)_ |  |
| 4591 | 1 | **type** `private record Spot(int di, int k, int x, int y, int w, int h, int[] laid)` | Where a packed building stands: district (an index in the edges), tile, its box in the tile's plots, and the street laid to it (plots of the district, y x DISTRICT + x, from the box outward; null for none). |
| 4623 | 118 | `static Pack packAtEdge(int[] carry, BuildingVisual.Type[] types, District[] edges, long[][] free, long[][] streets, long[] tile...` | PACKED AT THE CITY'S EDGE (R7; spec 2.6: "a city with no room anywhere packs them at its edge, without a street, and the map's legend says how many"; since MF1 beside a street, above). |
| 4743 | 14 | `private static Spot place(Ground[] gr, long[] tileOrder, Fails[] fails, int[] cursor, int lo, int hi, int w, int h)` | The first spot for a w x h building (or h x w) in the ways lo to hi, each way over the tiles from the cursor's: the tile the last of its kind took first. |
| 4765 | 50 | `private static Spot fitTile(Ground[] gr, long key, int w, int h, int way, Fails fails, int ti)` | The first spot, in rows, on tile key (edge index << 32 \| tile) of the free ground where a w x h box - or h x w - fits inside the tile's interior and stands the way asked: against a street, within REACH of one (some pl... |
| 4817 | 3 | `private static int rowOf(long[] m, int bx, int y)` | A tile's row y (a plot row of the district) of mask m, its 32 plots as the bits of an int: bit x the plot x from the tile's west edge bx. |
| 4822 | 9 | `private static int runOf(int row, int w, boolean all)` | A row's w-wide runs: bit x set where all of plots x to x + w - 1 are set (`all`), or where any is. |
| 4833 | 8 | `private static void down(int[] rows, int h, boolean all)` | The rows of a tile in place as the and (`all`) or the or of themselves and the h - 1 rows below: row y holds what rows y to y + h - 1 do, and none where they run off the tile. |
| 4848 | 14 | `private static int[] laidTo(Ground g, int x, int y, int w, int h)` | The street laid to the w x h box at (x, y) of a district (MF1): straight out from a side - west, east, north, south, from the middle of the side and then the plots beside it - over free ground, to the first street it ... |
| 4864 | 19 | `private static int[] walkOut(Ground g, int sx, int sy, int dx, int dy)` | ...one walk of it: from (sx, sy) in direction (dx, dy). |

### THE DISTRICT PICTURES (0.7.128, batch MM1; docs/studies/spec-globe.md (lines 4884-4988)

| line | len | member | says |
|---:|---:|---|---|
| 4911 | 18 | `int[] extrasIn(District d)` | The boxes the runs and the shore stand on district d's ground, as the painter draws them over its plan (fillInput()): its yards as Rail Terminals and its terminals and tank farms, each {x, y, w, h, type id} in the dis... |
| 4931 | 10 | `public DistrictPicture pictureIfCurrent(District d)` | District d's picture when it is its plan's, the plan current - every link before it in its band holding - else null: the screen's thread, which never plans. |
| 4950 | 16 | `public List<Job> pictureJobs(District d)` | The jobs that draw district d's picture: its plan's chain, as planJobs() hands it out but for its band's packing at the edge, which a picture does not draw (star MM1-3); or, where its plan is current and its picture i... |
| 4968 | 11 | `public DistrictPicture picture(District d)` | District d's picture, drawn here when it is not current (pictureJobs() run and kept on this thread): a harness's and a probe's. |
| 4981 | 1 | `public long picturesKept()` | How many pictures have been kept since the map was drawn (picturesKept). |
| 4984 | 1 | `public int picturesHeld()` | The pictures kept now: what MapTiles' budget counts PICTURES_KEPT of, DistrictPicture.BYTES each. |
| 4987 | 1 | `public static int bandOf(District d)` | The band district d's links are kept in (CHAIN_BAND districts of the chain's own order, MB1, a band): what a far view counts the bands it would plan by (MapTiles.picturesFit()). |

### THE RUNS: THE CITY'S HIGHWAYS AND RAILWAY ON CORRIDORS (0.7.89, batch (lines 4989-5038)

### UP9-B: the reserves' guard moves with the mines and the works (2026-11-09) (lines 5039-5081)

| line | len | member | says |
|---:|---:|---|---|
| 5055 | 9 | `private CityRuns guarded(CityRuns r)` | The runs given the works an interchange's reserve may not take (batch FR7, InterchangeGround.Guard): the mines on their sites and the shore's works. |
| 5066 | 9 | `private long guardDigest()` | The guard's version: the digest of the blockers, kept against `changes`, which is read after sitedNow() as placeSited() may move it. |
| 5077 | 4 | `long guardDigestFresh()` | The guard's digest worked out afresh, every district's part built again and the kept ones ignored: for MapCheck 18 (UP9). |

### UP9-C: the digest kept by district (2026-11-09) (lines 5082-5375)

| line | len | member | says |
|---:|---:|---|---|
| 5104 | 1 | `long[] guardPartCounts()` | {parts built, parts kept} of the digest so far (the fresh digest builds every part it meets): for MapCheck 5 and 18 (UP9). |
| 5111 | 5 | `private long guardLandKey()` | The land's part of every district's key, worked out once a recompute: what siteList() reads of the land beyond a district's own runs - the ground's key as groundKey() folds it without the linked set (a purchase, a cen... |
| 5122 | 13 | `private long guardKeyOf(District d, long landKey)` | A district's key: the land's, its dx and dy, and each slot's run array element by element (a null slot has a marker of its own, and each array's length is mixed in so that a run moved from one array to the next cannot... |
| 5142 | 47 | `private long digestOfBlockers(boolean fresh)` | A digest of what reserveBlocked() reads, through the same calls: the shore works' boxes, and the boxes of the mined sites of every district that has any site runs (siteList()), each with its district's dx and dy. |
| 5197 | 19 | `boolean reserveBlocked(long x0, long y0, long x1, long y1)` | Whether a mine on its site or a work on the shore stands in the box (x0, y0) to (x1, y1), inclusive: ground an interchange's reserve may not take. |
| 5218 | 1 | `public CityRuns runs()` | The city's runs. |
| 5221 | 1 | `public int gateway()` | The gateway's bearing, as CityRuns keeps it: GATEWAY_UNKNOWN until it is looked for, NO_GATEWAY where the land has none. |
| 5237 | 1 | **type** `public record WorldLine(int net, double x, double y, int bearing, int arm, int way, double reach)` | A net's line out to the world (spec-freight 4.1): the highway's or the railway's run, from the first plot past the city's ground, faded to the edge of the view and labelled "to the world". |
| 5263 | 14 | `public List<WorldLine> worldLines()` | The world lines (spec-freight 4.1): for each net whose gateway is found and which has started, the line to the world that worldLine() finds - where an arm's track ends at the city's edge on dry ground, and the way out... |
| 5279 | 1 | **type** `private record WayOut(double score, int arm, int which, int way, long ex, long ey)` | One way out of the city from an arm at its edge: the score it is tried by, the arm, 0 for the gateway's bearing, 1 for the arm's heading, 2 and 3 for that heading turned a railway corner one way and the other (TN1), t... |
| 5294 | 59 | `private WorldLine worldLine(CityRuns.Net n, int gateway, List<WorldLine> out)` | Adds net n's line to the world to out and returns it; null (none added) for a net that has not started, for the highways while they reach no street (CityRuns.highwaysReach(), FX2: they are not drawn), or that has no a... |
| 5358 | 17 | `private static double dryRun(World w, double x, double y, int deg, double most, int fromStep)` | How far from (x, y) the way out along deg degrees runs over dry ground, in plots: the distance to the first point, read every WORLD_STEP, that lies on a plot that is not World.dry(); `most` where none does. |

### THE TRAINS' ROUTES (0.8.2, batch FR1; spec-freight 4.4, D16) (lines 5376-5949)

| line | len | member | says |
|---:|---:|---|---|
| 5388 | 1 | **type** `private record PlanSidings(long stamp, int[][] ways)` | A district's plan's sidings' ways (Drawn.sidingWays) with the stamp of the link they came with (MF1): kept when its plan is adopted, so the trains' routes do not wait on a plan being kept drawn (PLANS_KEPT); valid whi... |
| 5402 | 14 | `private long planSidingsRoutable()` | Which plans' sidings the trains' routes may run to now (RR1): a sum over the kept sidings whose district's link holds, with the stamp they came with, and whose band holds up to it - what planSidingRoutes() reads - so ... |
| 5418 | 1 | **type** `private record DrawnBend(TrackCurves.Bend bend, boolean doubled)` | A bend of the routes the tiles draw (FX5), with whether it lies on double track (its corner plot's M_DOUBLE). |
| 5424 | 1 | `private static long bendKey(long tx, long ty)` | A tile's key in trainBends. |
| 5462 | 63 | `public List<TrainSchedule.Route> trainRoutes()` | The trains' routes (TrainSchedule.Route): for each yard the railway's way reaches, from TrainSchedule.WORLD_PLOTS out along the railway's world line (along line.way(), over dry ground: FX2), in to the main arm's end (... |
| 5544 | 6 | `long[] portal()` | The portal (TN1): the plot where the main line ends - the main arm's end (CityRuns.mainArm(): the gate arm while no line leaves the city), where that arm has steps - which the trains come out of and go back into when ... |
| 5563 | 16 | `long[] highwayPortal()` | The highways' portal (HWW1), as the railway's (portal()): the plot where their gate arm ends (CityRuns.gateArm(): of the home piece's arms, the one heading nearest the gateway), which the world's trucks come out of an... |
| 5586 | 9 | **type** `private record TruckGate(int arm, List<double[]> in, double fade, boolean portal)` | Where the world's trucks come in (HWW1): the highways' arm they come in at, the points they run before its end - the world line's far point, TruckSchedule.WORLD_PLOTS out along its way, and the point where it leaves t... |
| 5588 | 6 | `double fadeOver(List<double[]> pts)` _(in CityMap.TruckGate)_ | How far a truck on the way through pts fades in: at the portal PORTAL_FADE plots, no more than the way's length. |
| 5597 | 12 | `private TruckGate truckGate()` | The trucks' way in from the world: the highways' world line where they have one, their portal where they have none (HWW1), else null. |
| 5611 | 4 | `private static TrainSchedule.Route fromPortal(TrainSchedule.Route r)` | A route from the portal (TN1): the route itself, faded in over PORTAL_FADE plots of its track (no more than its length) rather than over the first straight of its way. |
| 5625 | 25 | `private Map<Long, List<DrawnBend>> drawnBends(List<TrackCurves.Bend> found, java.util.Set<Long> sidingPlots)` | The bends the routes make (TrackCurves.bends() of each route's points before it is rounded) that the tiles draw (FX5), by the tiles they reach: those whose corner and both tangent points lie on plots the runs lay trac... |
| 5667 | 29 | `private List<TrackCurves.Bend> highwayBendsIn(long tx, long ty)` | The highways' bends that reach tile (tx, ty) (FX5 slice D): the turns of each arm's polyline (CityRuns.highwayPolylines()) rounded by TrackCurves.bends() at TrackCurves.HIGHWAY_RADIUS, of net HIGHWAY - a 45-degree str... |
| 5698 | 4 | `private boolean highwayPlot(long x, long y)` | Whether the runs lay highway on plot (x, y): a highway, or a highway under the railway's bridge. |
| 5704 | 13 | `private boolean railPlot(List<long[]> yards, boolean[][] yardRails, java.util.Set<Long> sidingPlots, long x, long y)` | Whether the runs lay track on plot (x, y): track, track bridging a highway, a plot of a district plan's siding (MF1; sidingPlots), or the track in a yard's box (yardRails caches each yard's, by index). |
| 5719 | 1 | **type** `private record YardLayouts(long at, int[][] by)` | The yard layouts (TileRaster.yardLayout() of yardRail()) as the map's changes left them: valid at `at`, one per yard of the runs, made when first asked. |
| 5728 | 15 | `int[] yardLayoutOf(int yi)` | Where yard yi's fan lies in its box (FX5 Y2): TileRaster.yardLayout() of the box's track as the runs lay it (yardRail()), the layout trainRoutesInto() lays the routes on and the tiles draw the yard from. |
| 5745 | 8 | `static boolean[] yardRail(CityRuns runs, long[] yard)` | The track in a yard's box, plot by plot (row by row, yard[2] across and yard[3] down): where the runs lay the railway, as the tile the yard is drawn on carries it (TileRaster.yardLayout()'s input; FX3, 0.8.4). |
| 5768 | 4 | `static void trainRoutesInto(List<TrainSchedule.Route> out, int yardAt, boolean station, long[] yard, double[][] way, double fx,...` | Adds one yard's routes to out: the world line's part (far end, then where it leaves the city's ground), the way to the box's edge, and the ladder onto each siding. |
| 5774 | 4 | `static void trainRoutesInto(List<TrainSchedule.Route> out, int yardAt, boolean station, long[] yard, double[][] way, double fx,...` | ...with the yard's own number of sidings (TileRaster.tracksOf(): a Rail Depot's three, FR7 slice 3), one route to each. |
| 5786 | 5 | `static void trainRoutesInto(List<TrainSchedule.Route> out, int yardAt, boolean station, long[] yard, double[][] way, double fx,...` | ...and (FX5) the bends of the routes' points before they are rounded (TrackCurves.bends()) added to bendsOut, where it is not null: the turns the tiles draw. |
| 5796 | 112 | `static void trainRoutesInto(List<TrainSchedule.Route> out, int yardAt, boolean station, long[] yard, double[][] way, double fx,...` | ...and (FX5, slice T) with the yard's first `standing` sidings from the shed's side left without a route, the wagons standing on them (TileRaster.wagonTracksOn()): the routes are those of the sidings after, each with ... |
| 5910 | 1 | **type** `private record Rounded(double[] xs, double[] ys, double fadeTo)` | A polyline's points rounded by TrackCurves (RADIUS), with the world line's part: how far along the rounded polyline its first straight lasts. |
| 5920 | 10 | `private static Rounded rounded(List<double[]> pts, List<TrackCurves.Bend> bendsOut)` | The route's points rounded (FX5): every turn replaced by its arc of TrackCurves.RADIUS plots, less where the legs beside it are short; the turns found are added to bendsOut where it is not null. |
| 5932 | 5 | `private static void addNew(List<double[]> pts, double x, double y)` | Adds the point (x, y) to pts unless the last one is there (no leg of no length); the first point of a way from the highways' portal (HWW1) to an empty pts. |
| 5939 | 4 | `private static TrainSchedule.Route route(int yard, boolean station, int siding, List<double[]> pts, List<TrackCurves.Bend> bend...` | A route through points, rounded at every turn (FX5), the world line's part its first leg's straight. |
| 5945 | 4 | `private static TrainSchedule.Route routeToWorks(List<double[]> pts, List<TrackCurves.Bend> bendsOut, double holds)` | ...to a works' siding (FR7 slice 3): through the points, rounded, the world line's part its first leg's straight, no yard; a bulk unit train's alone. |

### the plans' sidings' trains (MF1, 2026-10-28) (lines 5950-5994)

| line | len | member | says |
|---:|---:|---|---|
| 5962 | 32 | `private void planSidingRoutes(List<TrainSchedule.Route> out, List<TrackCurves.Bend> found, java.util.Set<Long> sidingPlots, dou...` | Adds a route to every siding a district's plan laid (DistrictPlan.sidings(), kept at adopt() against its link): from the world line along the main line to the railway plot the siding meets, then through its corners to... |

### THE TRUCKS' ROUTES (0.8.8, batch FR5; spec-freight 4.7, D21) (lines 5995-6191)

| line | len | member | says |
|---:|---:|---|---|
| 6052 | 22 | `public List<TruckSchedule.Route> truckRoutes()` | The trucks' highway routes (TruckSchedule.Route, world true): for each ramp the highways have (CityRuns.highwayRamps(): their arms' ends), from TruckSchedule.WORLD_PLOTS out along the highways' world line (along line.... |
| 6076 | 5 | `private static TruckSchedule.Route truckRoute(boolean world, List<double[]> pts, double fadeTo)` | A truck route through points, fadeTo plots faded in. |
| 6083 | 1 | **type** `public record DistrictRoutes(long key, List<TruckSchedule.Route> routes)` | One district's access roads' routes, with the stable key it is told apart by: the district's own, the same every call. |
| 6086 | 4 | **type** `private static final class AccessRoutes` | A district's routes as last made, and what they were made against: its Drawn's stamp and its frame's origin in world plots. |
| 6108 | 18 | `public List<DistrictRoutes> accessRoutesIn(long x0, long y0, long x1, long y1)` | The access roads' routes (TruckSchedule.Route, world false) of the districts already drawn whose frame meets the box (x0, y0) to (x1, y1), in world plots, the corners inclusive: for each district its roads, each from ... |
| 6128 | 21 | `private void accessRoutesOf(District d, List<DistrictRoutes> out)` | Adds district d's access routes to out when its plan is drawn and current and it has any. |
| 6151 | 14 | `private static void accessRouteInto(List<TruckSchedule.Route> out, int[] way, long ox, long oy)` | Adds the route of one access road (Drawn.access: frame indices, the end first) to out: its plots' middles in world plots from the frame's origin (ox, oy), a straight run kept to its two ends. |
| 6175 | 12 | `public int accessRoadCount()` | How many works the city has that need an access road (batch FR7, D17): the railway's yards the runs draw, the shore's berthed works (sea terminals) and the Truck Depots among its buildings - read from what the map hol... |

### the trips (batch FR9) (lines 6192-6864)

| line | len | member | says |
|---:|---:|---|---|
| 6213 | 1 | `private static long plot(long x, long y)` | A plot packed into a long (x high, y low), and none. |
| 6214 | 1 | `private static long plotX(long p)` |  |
| 6215 | 1 | `private static long plotY(long p)` |  |
| 6219 | 1 | **type** `public record DistrictTrips(long key, District district, List<TruckSchedule.Route> trips)` | One district's trips (TruckSchedule.Route: each road's world trip, then its home trip, road by road) with the stable key it is told apart by, the district's own, and the district: the tonnes its trips carry are its ca... |
| 6222 | 15 | **type** `private static final class TripRoad` | One access road as the trips see it: its way (Drawn.access, in its frame's plots, the end first and the gate last), where that frame starts, and, once the search settled it, the ramp its street leg comes from and the ... |
| 6228 | 8 | `TripRoad(int[] way, long ox, long oy)` _(in CityMap.TripRoad)_ |  |
| 6239 | 5 | **type** `private static final class TripLegs` | A district's street legs as last made, and what they were made against: its plan's stamp, the stamps of the drawn plans its box meets, the runs over the box, and the arm the highways' line leaves from. |
| 6246 | 1 | **type** `private record TripPlan(District d, Drawn dr, long ox, long oy)` | A drawn, current plan and where its frame starts, in world plots. |
| 6294 | 54 | `public List<DistrictTrips> tripsDrawn()` | The trucks' trips (FR9; TruckSchedule.Route) of the districts whose plan is drawn and current, by district key, those with a trip. |
| 6350 | 8 | `private static long metStamps(List<TripPlan> plans, TripPlan p)` | A fold of the keys and stamps of the drawn plans whose frame meets p's search box, in key order: what its street legs were read from. |
| 6360 | 3 | `private static boolean meetsBox(TripPlan q, long x0, long y0)` | Whether plan q's frame meets the search box starting at world plot (x0, y0). |
| 6374 | 4 | `void forgetTrips()` | Forgets the street legs kept and the trips asked last, so the next tripsDrawn() makes them all again: a harness's, to time a warm remake. |
| 6382 | 1 | `int tripSearches()` |  |
| 6385 | 8 | `long tripScratchBytes()` | The bytes the street search's scratch holds (0 before the first search). |
| 6398 | 81 | `private void tripSearch(TripPlan p, List<TripPlan> plans, int arm, TripLegs legs)` | The street legs of one district's roads (legs.roads), settled from the ramps in its search box by a Dial's search over the drawn plans' streets; each road's ramp and leg are set when a ramp reached its end. |
| 6484 | 11 | `private int tripCostOf(int i, long bx0, long by0, int bw)` | What it costs a truck to drive box plot i (the world plot (bx0 + i % bw, by0 + i / bw)): 1 on an arterial, a boulevard or an access road, TRIP_STREET_COST on any other street, 0 where no street is drawn. |
| 6497 | 6 | `private void tripPush(int d, int a)` | Queues plot a at distance d in its bucket (d modulo the buckets: an edge costs at most TRIP_STREET_COST, one more buckets than that are Dial's whole circle). |
| 6508 | 72 | `private void tripTrips(List<TripPlan> plans, Map<Long, TripLegs> kept, TruckGate gate, List<DistrictTrips> out)` | The trips of every district in `plans` whose street legs are in `kept`, into out: the world trips, and the home trips among the roads whose legs come to one ramp. |
| 6582 | 5 | `private static TruckSchedule.Route homeRoute(List<double[]> pts)` | A home trip through points, TRUCK_ACCESS_FADE faded in. |
| 6589 | 3 | `private static void addLeg(List<double[]> pts, long[] leg, int from, int to, int step)` | Adds the middles of leg plots from index `from` to `to` (inclusive) stepping `step`, no point twice running. |
| 6594 | 5 | `private static void addWay(List<double[]> pts, int[] way, long ox, long oy, boolean reversed, int from)` | Adds the middles of an access way's plots (Drawn.access: frame indices, the end first) in the world from frame origin (ox, oy): from index `from` to the gate, or, when `reversed`, the gate to the end. |
| 6600 | 7 | `private static void addPoint(List<double[]> pts, double x, double y)` |  |
| 6609 | 3 | `private static void appendStraight(List<double[]> out, List<double[]> piece)` | Adds the points of `piece` straightened (straight()) to out, none twice running. |
| 6614 | 12 | `private static List<double[]> straight(List<double[]> pts)` | The points with those dropped that lie on the straight line between their neighbours, going on: a run along a row or a column is kept to its two ends. |
| 6631 | 12 | `int[] tripRoadCounts()` | What the trips made of the roads of the districts last asked (tripsDrawn()): {roads, roads whose leg is a ramp alone (the road ends at one), roads with a street leg of more than a plot, roads no ramp reached}. |
| 6663 | 190 | **type** `private final class RunGround implements CityRuns.Ground` | The ground the runs read (CityRuns.Ground): a plot's World class where the city owns it, -1 where it does not - the terrain a tile's row or column at a time (World.lineTerrain(), byte for byte the painter's tileTerrai... |
| 6687 | 8 | `public void searching(boolean on)` _(in CityMap.RunGround)_ | (AP2) A link's search keeps every tile it reads, so its breadth-first ring, wider than RUN_TILES_KEPT tiles on a large city, does not draw the same tile's terrain again at every step; once it ends the maps keep their ... |
| 6697 | 7 | `private void trim(Map<Long, ?> m)` _(in CityMap.RunGround)_ | Lets go the eldest tiles of an access-ordered map until it holds tilesKept. |
| 6712 | 3 | `public int at(long x, long y, int dir)` _(in CityMap.RunGround)_ |  |
| 6721 | 3 | `int atRaw(long x, long y, int dir)` _(in CityMap.RunGround)_ | ...with the ownership unmasked (ET5): a plot the city owns whatever landmass it lies on, as at() reads it where the city is on one landmass. |
| 6725 | 36 | `private int read(long x, long y, int dir, boolean masked)` _(in CityMap.RunGround)_ |  |
| 6763 | 32 | `private boolean ownedAt(long tx, long ty, int ix, int iy)` _(in CityMap.RunGround)_ | Whether the city owns plot (ix, iy) of tile (tx, ty): the grid's cover of the tile, its leaves where it owns some. |
| 6797 | 23 | `private boolean rawOwnedAt(long tx, long ty, int ix, int iy)` _(in CityMap.RunGround)_ | Whether the city owns plot (ix, iy) of tile (tx, ty), whatever landmass it is on: ownedAt() without the island rule's mask (ET5; atRaw()). |
| 6821 | 6 | `public long version()` _(in CityMap.RunGround)_ |  |
| 6828 | 5 | `public long[] box()` _(in CityMap.RunGround)_ |  |
| 6838 | 1 | **type** `private record Mark(LandGrid grid, int fills, long centre, long shore, long links)` _(in CityMap.RunGround)_ | (SPD1-L, AP3) What at() reads besides the frozen terrain: the land's grid and the fills it has had (LandGrid.fills()), the centre's stamp, the shore's works and the linked landmasses (the island mask). |
| 6840 | 4 | `public Object mark()` _(in CityMap.RunGround)_ |  |
| 6846 | 6 | `public boolean unchangedWithin(Object mark, long x0, long y0, long x1, long y1)` _(in CityMap.RunGround)_ | (SPD1-L, AP3) The same grid with no fill since meeting the box, and the centre, the shore and the linked set as they were. |
| 6857 | 1 | `CityRuns.Ground runGround()` | The ground the runs read: a harness's, to lay runs of its own on the city's ground. |
| 6860 | 1 | `int runTilesHeld()` | (AP2) The tiles the runs' ground keeps now, and the tiles' terrain it has drawn since the map was made: a harness's (GatewayCheck, AP2). |
| 6861 | 1 | `long runTilesDrawn()` |  |
| 6863 | 1 | `int[] runOwnedHeld()` | (AP2) The tiles each ownership keep holds now, the masked and the raw (ET5), which searching(false) trims as it trims the tiles: a harness's (GatewayCheck, AP2). |

### THE CITY'S GROUND IN PIECES (batch CL5, slice B) (lines 6865-7746)

| line | len | member | says |
|---:|---:|---|---|
| 6929 | 521 | **type** `final class MapPieces implements CityRuns.Pieces` | The city's ground in pieces (CL5): what CityRuns.layTo() is handed so that a net is laid on every piece of ground the city builds on. |
| 6976 | 3 | `void begin()` _(in CityMap.MapPieces)_ | A month's runs are about to ask: the weights are worked out again at the first ask. |
| 6980 | 4 | `public int count()` _(in CityMap.MapPieces)_ |  |
| 6985 | 6 | `public int pieceOf(long x, long y)` _(in CityMap.MapPieces)_ |  |
| 6992 | 6 | `public long weight(int p)` _(in CityMap.MapPieces)_ |  |
| 7003 | 9 | `public long[] hub(int p)` _(in CityMap.MapPieces)_ | Piece p's hub: the highway line crossing on its dry ground nearest its anchor - since RI1 (ET5's "a linked island's hub at its port") the piece's port when it has one, else the founding site (the home piece, and an is... |
| 7017 | 4 | `public long[] anchor(int p)` _(in CityMap.MapPieces)_ | (RI1) Where piece p's nets start from - ET5's "a linked island's hub at its port": the middle of the box of the first berthed sea terminal (the oldest) on the piece's shore; the piece's hub() where it has none, and al... |
| 7023 | 13 | `private long[] portOf(int p)` _(in CityMap.MapPieces)_ | The port anchor of piece p, null where it has none. |
| 7042 | 14 | `private int pieceOfWork(CityShore.Work w)` _(in CityMap.MapPieces)_ | The piece a work on the shore stands on: the piece of the nearest labelled land tile to its box, sought in rings of tiles round it out to PIECE_PORT_REACH (the ring, then the northern, then the western); -1 where ther... |
| 7058 | 4 | `long tiles(int p)` _(in CityMap.MapPieces)_ | The land tiles piece p holds. |
| 7064 | 6 | `long landTiles()` _(in CityMap.MapPieces)_ | The land tiles of every piece. |
| 7073 | 43 | `private void ensure()` _(in CityMap.MapPieces)_ | ----- keeping it against the ground ----- |
| 7118 | 16 | `private void indexShore()` _(in CityMap.MapPieces)_ | The tiles a work on the shore may block a sample of: its box and clear verge and its quay, tile by tile (a few; blocks() is asked of a sample in none of them never). |
| 7138 | 18 | `private void scan(long tx0, long ty0, long tx1, long ty1)` _(in CityMap.MapPieces)_ | Reads the tiles tx0..tx1 by ty0..ty1 (inclusive) that are not yet land, a district's block of them at a time so ground the city owns none of is passed over whole. |
| 7158 | 22 | `private boolean isLand(LandGrid g, long tx, long ty, int c8)` _(in CityMap.MapPieces)_ | Whether tile (tx, ty) is land: one of its four samples owned, dry (the terrain's verdict, kept) and not blocked by a work on the shore. |
| 7182 | 9 | `private byte[] terrainChunk(long tx, long ty)` _(in CityMap.MapPieces)_ | A chunk of the kept terrain verdicts: per tile a byte, the four samples' dryness in its low bits and, in its high bits, which of them have been read. |
| 7193 | 19 | `private int labAt(long tx, long ty)` _(in CityMap.MapPieces)_ | The label of tile (tx, ty), -1 where it is not land. |
| 7213 | 12 | `private void setLab(long tx, long ty, int l)` _(in CityMap.MapPieces)_ |  |
| 7226 | 7 | `private int find(int l)` _(in CityMap.MapPieces)_ |  |
| 7235 | 34 | `private void join(long tx, long ty)` _(in CityMap.MapPieces)_ | A land tile joins the pieces round it: the labels of its eight neighbours that are land, merged into one (the smaller joined to the larger), or a new label when it has none. |
| 7273 | 37 | `private void finish()` _(in CityMap.MapPieces)_ | The pieces from the labels: the home piece 0, the others by their first tile (row by row); every label's piece. |
| 7319 | 27 | `private long[] findHub(int p)` _(in CityMap.MapPieces)_ | The first tile of piece p, nearest the piece's reference tile (ties: the northern, then the western), whose highway line crossing is owned dry ground by the runs' own ground; null when none is. |
| 7352 | 1 | **type** `private interface TileSink` _(in CityMap.MapPieces)_ |  |
| 7352 | 1 | `void at(long key, int piece)` _(in CityMap.MapPieces.TileSink)_ |  |
| 7355 | 14 | `private void eachTile(int only, TileSink sink)` _(in CityMap.MapPieces)_ | Gives the sink each land tile's hub key (squared distance from its piece's reference tile << 30 \| row << 15 \| column: tile coordinates are under 2^15, the world being 23,552 tiles a side, the squared distance under 2^... |
| 7371 | 6 | `private long[] hubAt(long key)` _(in CityMap.MapPieces)_ | The highway line crossing of the tile a hub key names if it is owned dry ground by the runs' own ground, else null. |
| 7381 | 18 | `private void weigh()` _(in CityMap.MapPieces)_ | Each piece's built ground this month: the plots its districts' buildings stand on, each district whole to the piece holding most of its 8 x 8 tiles' land. |
| 7401 | 12 | `private void weighOne(District d)` _(in CityMap.MapPieces)_ | District d weighed again if its counts moved or the pieces did. |
| 7415 | 13 | `long builtCells(District d)` _(in CityMap.MapPieces)_ | The plots a district's buildings stand on: its used cells less those of its roads, highways, track and works at sea (the types a district does not draw on its ground). |
| 7430 | 19 | `int pieceOfDistrict(District d)` _(in CityMap.MapPieces)_ | The piece holding most of the land tiles of a district's 8 x 8 (ties: the lower index), -1 for none. |
| 7454 | 1 | `MapPieces pieces()` | The city's ground in pieces (CL5): what the runs are laid on. |
| 7457 | 1 | `long[] site()` | The founding site, {x, y} in plots. |
| 7460 | 6 | `private boolean hasFreightLine(long[] counts)` | Whether the counts have any Freight Line, whose track makes the main line double. |
| 7482 | 60 | `boolean layRuns(long[] model)` | Lays the runs to the model's counts (CityRuns.layTo()): its Elevated Highways' plots, its track's, its Rail Terminals and Rail Depots as yards, each asked for its type's footprint (FR7 slice 3: Terminals first, then D... |
| 7549 | 13 | `private int[] yardSequence(long[] counts)` | The type of each yard the model has, in the order the runs lay them (FR7 slice 3): every Rail Terminal (by type index), then every Rail Depot - each yard is asked for its type's footprint (laid YARD_LONG along its lin... |
| 7567 | 9 | `private int[] yardSequenceOf(long[] counts)` |  |
| 7577 | 3 | `private int[] haveSequence()` |  |
| 7582 | 5 | `private int[] footprintOf(int t)` | A type's footprint, {across, down} in whole plots (BuildingVisual.footprint()), kept: the size a yard is asked for, every yard every month (FX5 Y1: laid so long along its line as the ground allows, CityRuns.YARD_LONG,... |
| 7594 | 9 | `int yardTypeOf(int i)` | The type index of the runs' yard i: the model's sequence (yardSequence() of the map's counts); past it (MF1) the terminal type whose footprint the yard was laid for, where the yard stands idle (CityRuns.yardIdleSince(... |
| 7605 | 4 | `private int firstTerminal()` | The first Rail Terminal type's index, or -1. |
| 7611 | 5 | `List<long[]> minedSites()` | The city's mines and wells standing on their sites, each {x0, y0, x1, y1} inclusive: where the railway starts and its yards are drawn near. |
| 7618 | 5 | `List<long[]> bulkSites()` | ...and (FR7 slice 3) of those, the BULK works' (BuildingVisual.Type.bulk(): a mine, a quarry - not a well): the works a siding is laid into and a further yard stands beside. |
| 7625 | 14 | `private void scanMinedSites(List<long[]> all, List<long[]> bulk)` | The mined sites into `all` and the bulk works' among them into `bulk` (either null to leave out): one pass over the districts' site lists. |
| 7649 | 12 | `private void refreshMines()` |  |
| 7674 | 10 | `private int[] terminalTypes()` | The terminal types' indices (BuildingVisual.Type.terminal()), in type order; worked out once (the types are the map's for life). |
| 7688 | 5 | `private District yardFrame(long[] yard)` | The district whose frame holds more of a yard's plots than any other frame does (workIn(): the plan the yard's ground is given to), or null where the map has none there. |
| 7695 | 44 | `int yardsOf(District d, int t)` | How many of district d's buildings of terminal type t are the runs' yards. |
| 7741 | 5 | `int yardsOf(District d)` | How many of district d's Rail Terminals and Depots are the runs' yards. |

### the Rail Spurs the runs' sidings left: dealt to the plans' works (batch FR7 slice 5, D14) (lines 7747-7902)

| line | len | member | says |
|---:|---:|---|---|
| 7759 | 3 | `int spursLeft()` | The Rail Spurs the runs' sidings did not take: the model's less the sidings the runs laid into mined sites. |
| 7764 | 4 | `long sidingsDealt()` | How many Rail Spurs are dealt to the districts' plans in all (sidingsOf()). |
| 7782 | 10 | `int sidingsOf(District d)` | How many sidings district d's plan lays (batch FR7 slice 5, D14): its share of the Rail Spurs the runs' sidings left (spursLeft()). |
| 7793 | 26 | `private void dealSidings(int[] share)` |  |
| 7821 | 3 | `long runsInto(District d, byte[] fixed)` | The runs' frame for district d's plan: their plots over its 257 x 257 (DistrictPlan's codes), a hash of them returned. |
| 7826 | 3 | `long runsInto(District d, byte[] fixed, boolean[] ramp)` | ...and (batch FR7) the frame's highway plots that carry a ramp into `ramp` (null to leave them): where an access road may end. |
| 7831 | 19 | `long runsInto(District d, byte[] fixed, boolean[] ramp, boolean[] join)` | ...and (RR1) the end ramps of the highways' arms that wait at the city's own water into `join` (null to leave them): where the plan lays a street beneath (CityRuns.waitingEnds()). |
| 7861 | 8 | `void worksInto(District d, DistrictPlan.Input in)` | The works of the city that need an access road and stand in district d's frame (batch FR7, D17): each Rail Terminal and Rail Depot the runs draw as a yard, each sea terminal on the shore (a tank farm has no berth and ... |
| 7876 | 6 | `static int[] workIn(long[] yard, long x0, long y0)` | A yard's box as the district frame whose first plot is (x0, y0) holds it, {x, y, w, h} in the frame's plots, or null when another frame holds more of it. |
| 7884 | 4 | `private static boolean holdsMost(long p, long n, long f)` | Whether the frame whose first plot is f holds more of the n plots from p than any other frame does; a tie to the first. |
| 7890 | 8 | `private static long frameHolding(long p, long n)` | The first plot of the frame that holds more of the n plots from p than any other frame does (a tie to the first), Long.MIN_VALUE for none. |
| 7899 | 3 | `private static void addWork(DistrictPlan.Input in, long x, long y, long w, long h)` |  |

### THE SHORE: TERMINALS AND TANK FARMS AT THE WATER (0.7.97, batch O13; (lines 7903-8679)

| line | len | member | says |
|---:|---:|---|---|
| 7945 | 1 | `public CityShore shore()` | The city's works on its shore (0.7.97). |
| 7948 | 1 | **type** `private record QuayRailKept(CityShore shore, long shoreVersion, CityRuns runs, long runsVersion, QuayRail r...` | The quay rail as it was worked out, and what it was worked out from: the shore and the runs, with their versions. |
| 7954 | 12 | `public QuayRail quayRail()` | The terminals the railway reaches (HB2): QuayRail.of() the shore and the ends of the quay spurs laid, worked out again only when the shore or the runs move. |
| 7970 | 11 | `int[] shoreTypes()` |  |
| 7986 | 1 | `public int shoreShort()` | How many of the model's terminals and tank farms the shore has no place for: their districts' plans draw them. |
| 7989 | 5 | `private long groundKey()` | The ground's key, without the shore's own works: what a search that came up short waits on. |
| 8006 | 95 | `boolean layShore(long[] model)` | Lays the shore to the model's counts: one fewer of a type takes its newest work; one more is laid where shoreSpot() finds it, the first types first. |
| 8102 | 4 | `private static boolean anyOf(long[] model, int[] ids)` |  |
| 8115 | 30 | `private LinkedHashMap<Integer, Long> portWants(int t, long total)` | How many of a terminal's `total` the city has on each landmass (ET5), the home landmass first and then the others ascending, only those with any: what the picture says stands off home (Landmasses.picture()'s triples o... |
| 8147 | 12 | `private List<Integer> shoreLandmasses(int t, LinkedHashMap<Integer, Long> wants)` | The landmasses a terminal type is to be taken from or laid on (ET5): those it is wanted on, and those its works stand on now, the home landmass first. |
| 8161 | 4 | `private int workLandmass(World world, CityShore.Work w)` | The landmass a work stands on (ET5): its shore plot's, a derived read - CityShore's sidecar carries none. |
| 8167 | 6 | `private int shoreOn(int t, int at)` | How many works of type t stand on a landmass. |
| 8175 | 14 | `private boolean takeNewest(int t, int at)` | The newest work of type t on a landmass taken away (the districts it lies in read first, as layShore() reads them); false when there is none. |
| 8199 | 3 | `CityShore.Work shoreSpot(int t, List<long[]> mines)` | Where the next work of type t goes (CityShore's rule), or null: the districts in the map's order, each one's tiles nearest the founding site first; on each tile with owned salt water and owned dry ground, its shore pl... |
| 8213 | 3 | `CityShore.Work shoreSpot(int t, List<long[]> mines, int landmass)` | ...for a terminal on a landmass (ET5, 2026-10-25): while the city holds a picture of its landmasses and asks for one, the ground is read with the ownership unmasked (RunGround.atRaw(): an island no port links is owned... |
| 8218 | 3 | `CityShore.Work shoreSpotFull(int t, List<long[]> mines)` | ...searched from the nearest tile every time, nothing kept or read of where the last search found room: the search as it was before SL1, which MapCheck 9 holds shoreSpot() equal to. |
| 8222 | 3 | `CityShore.Work shoreSpotFull(int t, List<long[]> mines, int landmass)` |  |
| 8245 | 6 | **type** `private static final class DTrack` | WHERE THE LAST SEARCH FOUND ROOM (SL1, 2026-10-28). |
| 8253 | 18 | **type** `private static final class ShoreTrack` | What the searches for one type on one landmass kept, and what it is kept against. |
| 8264 | 6 | `ShoreTrack(CityShore shore, long removals, long stamp, int districts)` _(in CityMap.ShoreTrack)_ |  |
| 8278 | 1 | `long shoreLooked()` |  |
| 8283 | 1 | `long shoreTouched()` |  |
| 8286 | 6 | `private long shoreStamp(List<long[]> mines)` | What the kept marks are valid against besides the shore: the ground, the runs, the mined sites and the districts in their order. |
| 8296 | 4 | `private SeaRoutes.Grid shoreSea()` |  |
| 8302 | 4 | `void shoreSeaIs(SeaRoutes.Grid grid)` | A harness's sea for the searches (a mask of the cells, SeaRoutes.grid(): a lagoon as wide as the flood's reach, say), in place of the world's; the marks of the searches are forgotten. |
| 8314 | 27 | **type** `private static final class ShutSet extends HashSet<Long>` | The water found shut (SeaRoutes.opensToSea()), noting when a flood touches a water as wide as the reach (hot): where a flood that starts in another part of it may open, so that what a terminal's water is told depends ... |
| 8319 | 15 | `public boolean addAll(java.util.Collection<? extends Long> cells)` _(in CityMap.ShutSet)_ |  |
| 8335 | 5 | `public boolean contains(Object k)` _(in CityMap.ShutSet)_ |  |
| 8343 | 186 | **type** `private final class ShoreScan` | One search for a type's spot: the scratch its tiles are read into, and what the tile last looked at held. |
| 8376 | 3 | `ShoreScan(int t, List<long[]> mines, int landmass)` _(in CityMap.ShoreScan)_ |  |
| 8381 | 13 | `ShoreScan(int t, List<long[]> mines, int landmass, boolean harbour)` _(in CityMap.ShoreScan)_ | `harbour`: a terminal's quay is the harbour's common one (MF1), not its pier of its own. |
| 8396 | 6 | `ShoreScan within(long x, long y, int reach)` _(in CityMap.ShoreScan)_ | The search is for the harbour whose first work's shore plot is (x, y): no spot farther from it than `reach` plots is one (MF1). |
| 8408 | 4 | `ShoreScan nearestTo(long[] plots)` _(in CityMap.ShoreScan)_ | HB1: the search is for the spot nearest the shore plots `plots` ({x, y, ...}): look() then tries every spot of a tile, weighing each by the squared distance of its shore plot from the nearest of them before it asks wh... |
| 8414 | 8 | `private long nearestSq(long x, long y)` _(in CityMap.ShoreScan)_ | The squared distance from plot (x, y) to the nearest of nearestTo()'s plots. |
| 8429 | 99 | `boolean look(long tx, long ty, boolean stopAtAny)` _(in CityMap.ShoreScan)_ | Looks at tile (tx, ty): false when it has no salt water or no dry ground (nothing to stand on: no window is read), else its spots are tried in the order of the plots, the first near one ending the look (near) and the ... |
| 8536 | 16 | `private CityShore.Work shoreSpot(int t, List<long[]> mines, int landmass, boolean kept)` | Where the next work of type t goes, by the harbour rule (MF1): in the first harbour of its coast that has room, else in a harbour opened at the best shore the search weighs - the first on a coast, or a second once the... |
| 8558 | 121 | `private CityShore.Work shoreSpotWholeCoast(int t, List<long[]> mines, int landmass, boolean kept)` | The districts in the map's order, each one's tiles nearest the site first: the first district with a spot gives its first near spot, else its first spot. |

### THE HARBOUR (MF1, 2026-10-28) (lines 8680-9046)

| line | len | member | says |
|---:|---:|---|---|
| 8701 | 5 | `void harbourReachLike(CityMap o)` | A harness's map read back from another's sidecar takes the other's harbour rule (its reach), so that both lay what they lay alike. |
| 8708 | 4 | `List<CityShore.Harbour> harbours()` | The shore's harbours in the order opened (CityShore.harbours()), each work on the landmass its shore plot is on - ANY_LANDMASS for all while the city holds no picture of its landmasses. |
| 8721 | 33 | `private CityShore.Work harbourSpot(int t, List<long[]> mines, int landmass, boolean kept, CityShore.Harbour h, List<CityShore.H...` | The spot in harbour h's reach for a work of type t, or null. |
| 8766 | 29 | `private CityShore.Work harbourSpotBundled(ShoreScan sc, ShoreTrack tr, long[] order, CityShore.Harbour h, List<CityShore.Harbou...` | HB1 (2026-11-08; Jerus, 2026-10-31, of his Bergen's 27 works scattered over 3.7 x 4.9 km: "you still want ports.. |
| 8801 | 28 | `long[] harbourPlots(CityShore.Harbour h, List<CityShore.Harbour> all)` | The shore plots of harbour h's works, flat {x, y, ...} in the order laid: the works CityShore.harbours() counts to h - each on h's landmass within the reach of h's first work's shore plot that no harbour opened before... |
| 8831 | 20 | `private long[] harbourTiles(CityShore.Harbour h)` | The tiles of harbour h's reach, as pairs (tx, ty) in a flat array: a tile whose square lies within HARBOUR_REACH of its first work's shore plot, the nearest that plot first (the tile's middle's distance, then its row ... |
| 8861 | 62 | `private CityShore.Work openHarbour(int t, List<long[]> mines, int landmass, List<CityShore.Harbour> all, int coast)` | A harbour opened: the first work on a coast, or a second once the first has none left in its reach. |
| 8937 | 14 | `List<long[]> worldWalks()` | The walks the world line reads (worldLine()), as {x, y, dx, dy}: from the end of each spine arm that has steps - the railway's trunk and corridor arms (not its branches and sidings), the highways' of the home piece - ... |
| 8953 | 10 | `private static boolean onAWalk(CityShore.Work c, long[][] walks)` | Whether any plot of c's box, verge or quay lies on one of the walks (worldWalks(), as arrays). |
| 8970 | 16 | `double harbourScore(World world, CityShore.Work c)` | What a shore costs as a harbour's, in plots of distance, the least the best: its distance from the founding site (the built middle, where the freight yard stands), and a reach more for water open all round it (CitySho... |
| 8988 | 20 | `private static boolean shoreFits(CityShore.Work c, int[] ground, byte[] fixed, long wx0, long wy0, int ww)` | Whether a work fits where c puts it, on the window's ground and runs from (wx0, wy0), ww a side: its box in one cell's interior on owned dry ground no run, mine or other work takes (and, since ET2, not steep: shoreSpo... |
| 9010 | 8 | `static boolean nearRing(CityShore.Work c)` | Whether a work's box lies within TilePainter.REACH of its cell's ring on a side away from the sea: where an arterial runs when the cell is open. |
| 9024 | 22 | `int shoreOf(District d, int t)` | How many of district d's buildings of type t the shore holds. |

### THE OIL AT SEA (0.7.97, batch O13; docs/studies/spec-oil.md 2.12, the (lines 9047-9091)

| line | len | member | says |
|---:|---:|---|---|
| 9060 | 1 | **type** `public record Jacket(double x, double y, long wells, List<Long> wellPlots)` | A platform as the map draws it: its jacket's middle in plots, its wells, and the plots its wells stand on (each x << 32 \| y). |
| 9063 | 1 | **type** `public record Pipe(double x0, double y0, double x1, double y1)` | A pipe as the map draws it: from its field's middle (x0, y0) toward the founding site, to (x1, y1), in plots - its kilometres standing. |
| 9066 | 1 | **type** `public record RailPicture(boolean goodsByRail, double wagonShare)` | The railway as the map draws its yard: whether it carries goods, and the share of the track's wagon sets the fleet has standing. |
| 9071 | 1 | `public RailPicture railPicture()` | The railway's picture, as the game last handed it. |
| 9074 | 3 | `static int wagonTracksOf(double share)` | The whole wagon tracks a share of the fleet gives: its share of YARD_TRACKS, rounded to a whole track. |
| 9079 | 8 | `public void railPicture(RailPicture r)` | The railway's picture handed over by the game (Game.mapRail()); a change of goods or of the whole wagon tracks restamps the tiles. |
| 9088 | 3 | `private static double clamp(double v, double lo, double hi)` |  |

### THE ISLAND RULE ON THE MAP (ET5, 2026-10-25) (lines 9092-9394)

| line | len | member | says |
|---:|---:|---|---|
| 9165 | 1 | `public Landmasses.Picture landmassPicture()` | The picture of the landmasses the game last handed over: null while the city is on one landmass. |
| 9168 | 1 | `private long linksStamp()` | The picture's stamp, 0 for none: what a cache of anything the mask touches keys on. |
| 9176 | 3 | `public void landmassPicture(Landmasses.Picture p)` | The landmasses handed over by the game (Game.reconcileMap(), beside railPicture()). |
| 9181 | 29 | `void landmassPicture(Landmasses.Picture p, boolean fullMeasure)` | The same transition with the original full measurement pass available for an exactness check. |
| 9212 | 10 | `private boolean extendsInto(District d, List<CityLand.Purchase> pending)` | A pending purchase reaches this existing district in the same half-open bounds syncLand() uses. |
| 9224 | 19 | `private boolean linkEligibilityChanged(District d, int own, World world, Landmasses.Picture before, int[] ids, boolean[] owns)` | A tile's nearby ids include every nonzero plot id. |
| 9245 | 3 | `private boolean linkedLandmass(int id)` | Whether a landmass is one the picture lets the city's buildings stand on: 0 (the sea), home and the linked ids. |
| 9249 | 3 | `private static boolean linkedLandmass(Landmasses.Picture picture, int id)` |  |
| 9254 | 4 | `private int landmassOfShorePlot(World world, long x, long y)` | A plot's landmass as the map reads it, 0 (no landmass) as home: the id a terminal's shore plot is laid for. |
| 9260 | 3 | `private boolean onLandmass(int id, int landmass)` | Whether a dry plot whose landmass is `id` (World.tileLandmass()) is on `landmass`, 0 read as home - the test a terminal's search puts to every plot. |
| 9269 | 46 | **type** `private final class LinkedMask` | Which plots of each tile are masked, kept for the picture held: the plots whose landmass the picture does not link. |
| 9277 | 4 | `void reset(Landmasses.Picture picture)` _(in CityMap.LinkedMask)_ |  |
| 9282 | 4 | `private boolean unlinkedNear(World w, long tx, long ty)` _(in CityMap.LinkedMask)_ |  |
| 9288 | 3 | `boolean masksDryPlot(World w, long x, long y)` _(in CityMap.LinkedMask)_ | A dry sample has its cell's id. |
| 9293 | 21 | `boolean[] of(long tx, long ty)` _(in CityMap.LinkedMask)_ | The mask of tile (tx, ty), a boolean a plot in rows (true = masked), or null when no plot of it is masked or there is no picture. |
| 9317 | 7 | `public void buildableOwnership(long tx, long ty, boolean[] out)` | Which plots of tile (tx, ty) the city owns and may build on: tileOwnership() less the plots the island rule masks (ET5; all of it while the city is on one landmass). |
| 9326 | 12 | `private boolean holdsMasked(int dx, int dy)` | Whether the city owns ground in district (dx, dy) that the island rule masks: such a district stays on the map with no room, so the shore reaches it. |
| 9340 | 4 | `public long[] freightStation()` | The freight station's yard, {x0, y0, w, h} in world plots: the yard nearest the rail main arm's end (spec 4.2; CityRuns.freightStation()); null for none. |
| 9346 | 4 | **type** `public record AtSea(List<Jacket> jackets, List<Pipe> pipes)` | The oil at sea: its jackets and pipes. |
| 9354 | 1 | `public AtSea atSea()` | The oil at sea, as the game last handed it. |
| 9357 | 7 | `public void atSea(AtSea a)` | The oil at sea handed over by the game (Game.mapAtSea()); a change restamps the tiles it crosses. |
| 9369 | 25 | `private void atSeaInto(long px0, long py0, TilePainter.Input in)` | The oil at sea over tile (px0, py0)'s plots, into its inputs: the jackets' and wells' plots, the rings and pipes that may cross it. |

### LONG BRIDGES ON THE MAP (ET6, 2026-10-26; docs/studies/spec-earth2-terrain.md 6.5 and 6.6) (lines 9395-9504)

| line | len | member | says |
|---:|---:|---|---|
| 9440 | 20 | **type** `public record BridgeRun(int kind, long[] corners)` | One long bridge that stands, as the model hands it to the map (ET6): its kind (ROAD, HIGHWAY or RAIL) and the plots of its path where its heading changes, x0, y0, x1, y1, ... |
| 9448 | 3 | `public boolean equals(Object o)` _(in CityMap.BridgeRun)_ |  |
| 9452 | 3 | `public int hashCode()` _(in CityMap.BridgeRun)_ |  |
| 9456 | 3 | `public String toString()` _(in CityMap.BridgeRun)_ |  |
| 9471 | 1 | `public List<BridgeRun> bridgePicture()` | The long bridges as the game last handed them: empty while the city has none. |
| 9474 | 1 | `public long bridgeStamp()` | The bridges' stamp, 0 for none; the same bridges in another order are the same stamp. |
| 9481 | 6 | `public void bridgePicture(List<BridgeRun> runs)` | The long bridges that stand, handed over by the game (Game.reconcileMap(), beside landmassPicture()); null or empty for none. |
| 9489 | 3 | `private boolean applyBridges()` | The bridges noted laid on the runs, if they are not: true when they moved. |
| 9494 | 10 | `private void roadBridgesInto(long px0, long py0, TilePainter.Input in)` | A road bridge's plots on the tile whose first plot is (px0, py0), as the street the plan draws none on: paved and whole, the deck under it the painter's. |

### THE SEA ROUTES (0.7.97, batch O13; spec-roads-and-ports.md 4.1) (lines 9505-9662)

| line | len | member | says |
|---:|---:|---|---|
| 9540 | 6 | `double cityRadius()` | The city's radius for the offing, in plots: the farthest corner of its owned box from the founding site. |
| 9548 | 3 | `private long routesKeyNow()` | What the routes are found at: the world, the founding site and the city's radius's band (SeaRoutes.band()). |
| 9553 | 3 | `private boolean routesCurrent()` | Whether the routes kept are the city's: found, the shore and its version those they were read from, the band the same. |
| 9558 | 8 | `public List<BoatSchedule.Route> seaRoutes()` | The routes now, found here when they are not (a harness's way; the view hands a RoutesJob to its worker). |
| 9568 | 3 | `public List<BoatSchedule.Route> seaRoutesIfFound()` | The routes when they are found and current, else null: the screen's thread, which never finds them itself. |
| 9573 | 4 | `public SeaLanes seaLanes()` | The lanes of the routes now (SeaLanes), found here when they are not. |
| 9579 | 3 | `public SeaLanes seaLanesIfFound()` | The lanes when the routes are found and current, else null: the screen's thread. |
| 9584 | 44 | **type** `public static final class RoutesJob implements Runnable` | The berths' routes found away from the screen's thread: what they are found from, copied here, and the routes already found for the berths' first ones. |
| 9598 | 13 | `RoutesJob(long key, World.Key world, CityShore shore, long shoreVersion, List<BoatSchedule.Berth> berths, List<BoatSchedule.Rou...` _(in CityMap.RoutesJob)_ |  |
| 9612 | 6 | `public void run()` _(in CityMap.RoutesJob)_ |  |
| 9620 | 1 | `public boolean done()` _(in CityMap.RoutesJob)_ | Whether it has run. |
| 9623 | 1 | `public SeaRoutes.Found found()` _(in CityMap.RoutesJob)_ | What it found, with how many berths it searched and how many joined a lane; null before it has run. |
| 9626 | 1 | `public int kept()` _(in CityMap.RoutesJob)_ | How many routes it was handed, those kept. |
| 9634 | 16 | `public RoutesJob routesJob()` | The job that finds the routes now, or null when they are current. |
| 9652 | 10 | `public boolean adoptRoutes(RoutesJob j)` | A job run: its routes kept when they are still the city's. |

### A TILE'S INPUTS FOR THE PAINTER (lines 9663-9688)

| line | len | member | says |
|---:|---:|---|---|
| 9668 | 3 | `public District districtOfTile(long tx, long ty)` | The district holding tile (tx, ty), or null. |
| 9673 | 3 | `static int tileIn(long tx, long ty)` | The tile in district d at its column and row of tiles (tile = row x 8 + column), from world tile (tx, ty). |
| 9678 | 10 | `public void tileCounts(long tx, long ty, int[] out)` | A tile's buildings by type id as its district's plan draws them (0.7.88; the deal's until 0.7.87), packed ones among them: into out, zeros where no district is. |

### WHAT STANDS WHERE (UX5, 2026-11-30; docs/queue/UX5.md) (lines 9689-10916)

| line | len | member | says |
|---:|---:|---|---|
| 9714 | 4 | **type** `public record Standing(int type, long x, long y, int w, int h)` | A building as the map draws it: its type's id and its box in plots, w x h from (x, y); one on a deposit's sites is a box a site, the site's square. |
| 9716 | 1 | `public boolean holds(long px, long py)` _(in CityMap.Standing)_ | Whether a plot is in its box. |
| 9723 | 1 | `long[] standCounts()` | {boxes looked at, buildings made of them, times the yards and the shore's works were indexed, times a district's sites or the oil at sea were} by the readers of what stands where, cumulative: for MapHooksCheck. |
| 9726 | 1 | `public long[] originOf(District d)` | A district's square's first plot. |
| 9729 | 13 | `public List<District> districtsWith(boolean[] wanted)` | The districts that count any building of the types wanted, or have sites worked by one, in the map's order: what the far view tints. |
| 9744 | 5 | `public static long countOf(District d, boolean[] wanted)` | How many buildings of the types wanted a district counts (a works on several sites once, in its first site's district). |
| 9751 | 8 | `public static long sitesOf(District d, boolean[] wanted)` | How many of a district's sites a works of the types wanted is on: a works on several sites is on each, and is counted by its first one's district alone (countOf()). |
| 9761 | 68 | **type** `public static final class Stand` | A district's buildings as the map draws them, a tile at a time (row x 8 + column): its plan's boxes and its band's packing as they stood when it was handed out. |
| 9766 | 7 | `private Stand(CityMap map, int[][] boxes, int[][] packed, long[] from)` _(in CityMap.Stand)_ |  |
| 9775 | 1 | `public int count(int tile, boolean[] wanted)` _(in CityMap.Stand)_ | How many buildings of the types wanted stand on a tile. |
| 9777 | 10 | `private int count(int[][] from, int tile, boolean[] wanted)` _(in CityMap.Stand)_ |  |
| 9789 | 4 | `public void into(int tile, boolean[] wanted, List<Standing> out)` _(in CityMap.Stand)_ | Those buildings, into out. |
| 9794 | 8 | `private void into(int[][] from, int tile, boolean[] wanted, List<Standing> out)` _(in CityMap.Stand)_ |  |
| 9804 | 4 | `private Standing at(int tile, int type, long x, long y)` _(in CityMap.Stand)_ | The building of a type on a plot of a tile, or null. |
| 9809 | 11 | `private Standing at(int[][] from, int tile, int type, long x, long y)` _(in CityMap.Stand)_ |  |
| 9821 | 1 | `private long left(int tile)` _(in CityMap.Stand)_ |  |
| 9822 | 1 | `private long top(int tile)` _(in CityMap.Stand)_ |  |
| 9824 | 4 | `private Standing made(int tile, int b)` _(in CityMap.Stand)_ |  |
| 9831 | 6 | `public Stand standOf(District d, Stand was)` | District d's buildings by the tile, its sites' apart (sitesIn()): `was` itself while what it was read from stands, and null while d's plan is not drawn - what was read of it last is then the asker's to keep. |
| 9839 | 1 | `public void sitesIn(District d, boolean[] wanted, List<Standing> out)` | The mines and wells of the types wanted on the sites of district d's ground, a box a site, into out. |
| 9842 | 7 | `public boolean standingIn(District d, boolean[] wanted, List<Standing> out)` | District d's buildings of the types wanted, its sites' too, into out: false, and nothing added, while its plan is not drawn. |
| 9854 | 115 | **type** `public static final class Apart` | Buildings no district's plan holds, by the tiles each reaches over: a tile's are counted by their types with none of them made, and each is made once, when it is asked for. |
| 9869 | 4 | `private Apart(CityMap map, Object from)` _(in CityMap.Apart)_ |  |
| 9874 | 28 | `private void add(int type, long x, long y, int w, int h)` _(in CityMap.Apart)_ |  |
| 9903 | 1 | `private static long tileOf(long plot)` _(in CityMap.Apart)_ |  |
| 9905 | 1 | `private static boolean wants(boolean[] wanted, int type)` _(in CityMap.Apart)_ |  |
| 9908 | 4 | `public boolean any(boolean[] wanted)` _(in CityMap.Apart)_ | Whether it holds any of the types wanted. |
| 9918 | 16 | `public int[] count(long tx, long ty, boolean[] wanted)` _(in CityMap.Apart)_ | Of the types wanted on a tile, how many: {that reach over it, whose first column is this tile's, whose first row is, whose both are}. |
| 9936 | 6 | `public void into(long tx, long ty, boolean[] wanted, List<Standing> out)` _(in CityMap.Apart)_ | Those of the types wanted that reach over a tile, into out. |
| 9944 | 4 | `private void all(boolean[] wanted, List<Standing> out)` _(in CityMap.Apart)_ | All of the types wanted, into out. |
| 9950 | 10 | `private Standing at(int type, long x, long y)` _(in CityMap.Apart)_ | The one of a type on a plot, or null. |
| 9961 | 7 | `private Standing made(int b)` _(in CityMap.Apart)_ |  |
| 9974 | 14 | `public Apart apart()` | The railway's yards and the works on the shore, worked out again only when the map has changed (changes()). |
| 9995 | 7 | `public Apart sitesOn(District d, Apart was)` | The mines and wells on the sites of district d's ground, a box a site: a site is under a tile across and is its middle's district's, so it may reach a tile past the district. |
| 10003 | 10 | `private Apart sitesOn(int dx, int dy)` |  |
| 10018 | 13 | `public Apart atSeaApart(int jacket, int well)` | The platforms' jackets and their wells, which stand on the water and in no district, as the types given (-1 for none asked): the same one while the oil at sea stands. |
| 10033 | 1 | `public void standingApart(boolean[] wanted, List<Standing> out)` | The yards and the shore's works of the types wanted, all of the city's, into out. |
| 10036 | 21 | `public Standing standingAt(int type, long x, long y)` | The building of a type that stands on a plot, as the map draws it, or null: no such building there, or the plans about it not drawn. |
| 10059 | 8 | `public void tileOwnership(long tx, long ty, boolean[] out)` | Which of a tile's plots the city owns: a tile owned wholly or not at all in one test (the grid's cover at level 5), the rest from the grid's leaves under it (spec-grid 2.4). |
| 10078 | 6 | `public void tileInput(long tx, long ty, TilePainter.Input in)` | Everything the painter needs for tile (tx, ty), into in: its ground, what the city owns of it, and from its district's plan (0.7.88; the deal's counts and road plots until 0.7.87) the streets through it and every buil... |
| 10086 | 6 | `public void tileInput(long tx, long ty, TilePainter.Input in, byte[] terrain, byte[] relief)` | ...with the tile's ground given (a view keeps it: MapTiles.terrain(), batch J4; its relief too since MWT1, null for FLAT) rather than read from the world. |
| 10094 | 10 | `public List<District> tileDistricts(long tx, long ty)` | The districts a tile's picture is drawn from (0.7.88): those of the tiles about it - its own, the ones whose plans lay the street on its first column or row (west, north, north-west) and those its edges look across to... |
| 10106 | 4 | `public boolean tileReady(long tx, long ty)` | Whether tile (tx, ty) paints without planning: every plan it is drawn from current (planned()). |
| 10133 | 6 | `public long tileKey(long tx, long ty)` | A key of everything tileInput() reads for tile (tx, ty) (batch UP5): equal keys, equal inputs, so equal MapTiles.stamp()s, and a view that holds a picture against it asks fillInput() for nothing (ui/MapView.paint(): a... |
| 10141 | 35 | `long[] tileKeyParts(long tx, long ty)` | The four parts tileKey() folds, in order (a harness's: which of them moved when a key did): what the city owns of the tile, its plans', the railway's bends on it, and the whole map's (tileWorldKey()). |
| 10178 | 12 | `private long tileWorldKey()` | The part of tileKey() that is the whole map's and not a tile's: see tileKey(). |
| 10192 | 5 | `public List<Job> tileJobs(long tx, long ty)` | The jobs that make tile (tx, ty)'s plans current (planJobs()), in order; empty when they are. |
| 10206 | 3 | `byte streetAt(long x, long y)` | The street a plan draws on world plot (x, y) (TilePainter's S_ codes): the district's own; on its first column or row the district west or north of it (or north-west, at its corner) lays the same plot as its frame's m... |
| 10211 | 3 | `private byte streetAt(long x, long y, Map<Long, Drawn> seen)` | ...the plans looked up through `seen`, by district key (null for none), which it fills. |
| 10220 | 28 | `private byte streetAt(long x, long y, Map<Long, Drawn> seen, boolean plan)` | ...and, `plan` false, from the plans in `seen` alone, a district missing there having none: the trips' way (FR9), which plans nothing. |
| 10253 | 9 | `private Drawn drawnAt(long dk, Map<Long, Drawn> seen, boolean plan)` | The plan drawn for the district keyed `dk`, looked up in `seen` once (a plan already seen is one lookup, a district with none is looked for once) and, `plan` true, made and kept there when not seen: null for none. |
| 10269 | 8 | `private static byte interiorCode(Drawn dr, int lx, int ly)` | What streetAt() answers for a plot inside its district's frame, off its first column and row (where no other district lays a code) and with no road bridge to ask about (MF1: the ring of CROSS_REACH about a tile reads ... |
| 10285 | 43 | `private void fillAvenues(long px0, long py0, TilePainter.Input in, Map<Long, Drawn> seen)` | The avenues' marks on the tile at world plot (px0, py0) and the CROSS_REACH plots about it (batch CL4), into in.avenue and in.avenueRing, and their origin when it lies near: each plan of the districts the ring reaches... |
| 10337 | 40 | `private void fillCurves(long px0, long py0, TilePainter.Input in, Map<Long, Drawn> seen)` | The curves that reach the tile at world plot (px0, py0) and the REACH plots about it (batch CL4, slice D), into the input's curves: each plan of the districts the ring reaches (seen, looked up as fillAvenues() has the... |
| 10379 | 198 | `private void fillInput(long tx, long ty, TilePainter.Input in)` | Everything tileInput() fills but the ground, which is in `in` already. |
| 10579 | 1 | **type** `record DrawnSite(long x0, long y0, long x1, long y1, int kind, int state, int mine)` | One site as the map draws it: its square of plots (inclusive), resource, state and the mine on it (-1 for none). |
| 10604 | 17 | `List<DrawnSite> siteList(int dx, int dy)` | The sites whose centres lie in district (dx, dy) - every resource's, owned or not - each with its holding's state (its field's holding, the one holding the field's centre, since 0.7.64) and, for the SITED resources, t... |
| 10627 | 9 | `private boolean consultedStand(long k)` | Whether the districts a kept site list asked (siteListConsulted) are as they were: each still at the version the list saw, a district that is not on the map at -1. |
| 10641 | 1 | **type** `private record Walked(DrawnSite site, int dx, int dy, int cell, int index, int k, int h)` | One site the walk made (MSB1): the site as drawn, the district its centre lies in (dx, dy), the field site behind it - its field's cell and index, its place k in the field - and its holding h (-1 for none). |
| 10644 | 1 | **type** `private record SiteBox(long x0, long y0, long x1, long y1)` | A box of plots, inclusive, as a key (MSB1). |
| 10647 | 4 | **type** `private static final class SiteGroup` | The sites standing on one box, as the merge in siteListWithRuns() sees them (MSB1): the district's own, by their place in its walk, and those centred in another district. |
| 10658 | 1 | `private static long corner(long x0, long y0)` | A box's first plot as one number: the key a site is told by in the painter (tileInput()) and, here, a hash's first look at a repeat. |
| 10664 | 7 | `List<DrawnSite> sitesWalked(int dx, int dy)` | A district's sites before the merge (MSB1) - every site of the fields near it whose centre lies in it, with the district's own runs, as siteList() listed them before MSB1: the harness's "before". |
| 10684 | 52 | `private List<DrawnSite> siteListWithRuns(int dx, int dy, Function<District, int[][]> runsOf, Map<Long, Long> consulted)` | A district's sites from explicit runs (`runsOf` gives a district's, null for none), each box once on the whole map, bypassing the current-state cache for the month's before-mask: the district's own walk (walkSites()) ... |
| 10742 | 11 | `private int worksOfEdge(Walked e, Function<District, int[][]> runsOf, Map<Long, Long> consulted, Map<Long, List<Walked>> walkedBy)` | The works on a site centred in another district (MSB1): what that district's runs (`runsOf`) give the same field site when that district is walked - once a call, kept in `walkedBy` - or -1 where the district is not on... |
| 10760 | 49 | `private List<Walked> walkSites(int dx, int dy, int[][] siteRuns, List<Walked> edges)` | The walk of a district's sites (MSB1: siteListWithRuns() before its merge): every resource's fields near it, each field's sites whose centres lie in it, in the field's order, each with its holding's state and, from `s... |
| 10814 | 11 | `private boolean askedOverridden(District source, Map<District, int[][]> overrides)` | Whether a district's kept site list asked (siteListConsulted) a district whose runs `overrides` replace (MSB1): such a list is worked out again from the overrides, as its pick of the one site on a box may differ - els... |
| 10827 | 19 | `private byte[] siteMask(District d, Map<District, int[][]> overrides)` | A district's own site classes, including boxes centred in its neighbours and any claims captured before the month. |
| 10847 | 8 | `private static void stampSite(byte[] out, DrawnSite site, long x0, long y0, byte mark)` |  |
| 10857 | 43 | **type** `final class SidecarMasks implements MapSiteHistory.MaskReader` | Keeps the mined boxes needed for compact histories for one sidecar pass. |
| 10862 | 3 | `public byte[] mask(District d, Map<District, int[][]> overrides)` _(in CityMap.SidecarMasks)_ |  |
| 10867 | 19 | `public byte[] mined(District d)` _(in CityMap.SidecarMasks)_ |  |
| 10887 | 12 | `private List<DrawnSite> minedSites(District source)` _(in CityMap.SidecarMasks)_ |  |
| 10902 | 14 | `public void forgetPainted()` | Forgets the painted state of every district - the plans, their links, the packing and the site lists - after the ground's states moved (what is worked out). |

### THE RUNS DATED (batch FX7, 0.8.24) (lines 10917-11157)

| line | len | member | says |
|---:|---:|---|---|
| 11004 | 3 | `private static boolean journalKind(int k)` | The kinds a journal's record holds: 0, a highway's, the railway's, a yard's and (since UP5, FORMAT 15) an interchange's reserve. |
| 11027 | 1 | `public long journalDropped()` | How many plots' records the plans' inputs have left out because the journal did not end on the runs as they stand: 0. |
| 11030 | 14 | `private void beginJournal()` | Starts a month's journalling: the witness set on the runs, the highways' reach noted, the reserves as the month begins found if they are not known. |
| 11046 | 15 | `private void witnessed(long wx, long wy)` | The runs tell the map that world district (wx, wy) is about to change: its kinds are read, once a month, as they are now. |
| 11070 | 4 | `private byte[] takeKinds()` | A kinds array: one kept, or a new one. |
| 11076 | 3 | `private void giveKinds(byte[] b)` | An array kindsOf() gave and nothing holds any more, kept for the next month (no more than KINDS_KEPT). |
| 11088 | 8 | `byte[] kindsOf(District d, boolean reach)` | What a district's own DISTRICT x DISTRICT plots carry in a plan's input, the interchanges' reserves left out: the runs as runsInto() maps them (a railway over a highway is a highway's) with the shore's works over them... |
| 11102 | 55 | `private void endJournal()` | Ends a month's journalling, the runs and the shore laid: each district read is read again, and a record made of every plot whose kind differs, at the map's month - the interchanges' reserves laid over what the runs le... |

### THE RESERVES DATED (batch UP5, FX7's star 2) (lines 11158-11454)

| line | len | member | says |
|---:|---:|---|---|
| 11189 | 3 | `private static List<Long> boxKey(long[] b)` | The key of a reserve's box, for comparing sets of them. |
| 11194 | 3 | `private static boolean meets(long[] b, long[] r)` | Whether the world plot box b = {x0, y0, w, h} meets the box r. |
| 11199 | 7 | `private static void addLaid(List<InterchangeGround.Site> sites, List<long[]> out, java.util.Set<List<Long>> have)` | The sites that got their reserve, as boxes, into out unless already in `have`. |
| 11208 | 13 | `private long[] changedBox(byte[] was, byte[] now, District d)` | The box {x0, y0, w, h}, in world plots, about the plots of district d whose kind differs between `was` and `now` (kindsOf()); null where none does. |
| 11223 | 9 | `private boolean heldBeside(long wx, long wy)` | Whether a district the map holds lies beside world district (wx, wy). |
| 11234 | 3 | `private static long[] districtRegion(long wx, long wy)` | The region of world district (wx, wy) and a margin about it, {x0, y0, w, h}: where a change in it can move a reserve. |
| 11239 | 10 | `private List<long[]> laidReserves()` | The reserves that are laid now, found over every district the highways lie in and the margin about it (while the highways reach a street: none before). |
| 11256 | 71 | `private List<long[]> reservesEnded(boolean reach, List<long[]> changed)` | The reserves as the month ended: those found afresh in the regions the month could have moved one in - a margin about the plots the runs changed, the districts a mine came to or left, the districts under the land boug... |
| 11332 | 4 | `private static boolean meetsAny(long[] b, List<long[]> rs)` | Whether the world plot box b meets any of the boxes r. |
| 11338 | 9 | `private static List<long[]> reservesMoved(List<long[]> a, List<long[]> b)` | The boxes in one of two sets of reserves and not the other: the reserves that came or went. |
| 11349 | 13 | `private void laidOver(byte[] kinds, District d, List<long[]> reserves)` | `kinds` (district d's own plots, as kindsOf() has them) with every reserve of the set that meets d laid over the plots the runs leave at 0. |
| 11364 | 8 | `private long journalStamp(District d, long h)` | `h` with district d's journal over its frame folded in (ownStamp()): its own, and its east neighbour's first column, its south neighbour's first row and its south-east neighbour's first plot - nothing where there is n... |
| 11384 | 70 | `private void fixedLogInto(District d, DistrictPlan.Input in)` | District d's frame's records for its plan's input (Input.fixedLogMonth and fixedLog): its own journal's, and its east neighbour's records on its first column (the frame's last), its south neighbour's on its first row ... |

### THE DISTRICT PLAN'S INPUTS (0.7.87, batch RD1; the project's (lines 11455-11479)

| line | len | member | says |
|---:|---:|---|---|
| 11474 | 5 | `DistrictPlan plan(District d)` | District d's own plan, drawn now from planInput(d) - its own buildings alone, none carried to it (R7): not kept (THE DRAWN PLANS keep the painter's). |

### THE WALL WAYS DATED (DM2) (lines 11480-11762)

| line | len | member | says |
|---:|---:|---|---|
| 11483 | 10 | `boolean keepWays(District d, int[] months, int[] changes)` | Keeps a plan's appended wall events on the map's thread. |
| 11495 | 5 | `private static long wallHash(int[] months, int[] changes)` | A wall journal's stable stamp, also used when the sidecar is read. |
| 11502 | 9 | `private long siteHistoryFrameHash(District d)` | The source histories feeding a plan's own plots and its east/south seams. |
| 11513 | 5 | `DistrictPlan.Input planInput(District d)` | The inputs of district d's plan (DistrictPlan.Input), its ground read from the world. |
| 11528 | 26 | `private void syncPlanExclusions()` | Updates source flows once the month's sites, yards and shore stand; no plan or view is needed. |
| 11556 | 16 | `void recordPlanExclusion(District d, int t, int now)` | Records an actual change in units drawn elsewhere, at the map's month; harnesses may supply the source count directly. |
| 11574 | 49 | `void planExclusionsInto(District d, DistrictPlan.Input in)` | A pure merge: the initial prefix stays a prefix, and later departures and arrivals retain their separate records. |
| 11625 | 17 | `static void readGround(DistrictPlan.Input in, World.Key world)` | The ground over a plan's frame, a World class a plot, read from the world the key names (0.7.115; the input's seed's until then), and its relief beside it (ET2: World.tileRelief(), a tile at a time as the cover is; FL... |
| 11644 | 118 | `DistrictPlan.Input planInputHere(District d)` | ...everything but the ground: what the map's own thread reads (the land, the counts, the sites, the runs). |

### ZONES BY DISTRICT (0.8.0, batch I14; docs/studies/spec-zoning.md 4: (lines 11763-11833)

| line | len | member | says |
|---:|---:|---|---|
| 11781 | 1 | **type** `public record ZoneArea(String sector, double sqFt)` | A zone as the map tints it: its sector and the ground it covers, in square feet - what it holds free and what its sector has built in it (LandManager.heldBy() and usedBy()). |
| 11784 | 1 | **type** `public record Tinted(long x0, long y0, int zone)` | A district a zone's tint covers: its box's first plot, {x, y} in the world, a district (DISTRICT plots) a side, and the zone's index in the list given. |
| 11787 | 46 | `public List<Tinted> zoneTint(List<ZoneArea> zones)` | Each zone's districts (ZONES BY DISTRICT), in the map's order: none with no zone. |

### THE PYRAMID (spec-land 2.5): TEN CLASSES, USED AND OWNED, 2 x 2 (lines 11834-11965)

| line | len | member | says |
|---:|---:|---|---|
| 11853 | 112 | **type** `public static final class Pyramid` | The districts summed two by two, level by level, to one node - level 0 is the districts themselves, each level above a grid of nodes over the districts' box, a node NODE_WIDTH numbers. |
| 11861 | 45 | `Pyramid(CityMap map)` _(in CityMap.Pyramid)_ |  |
| 11908 | 11 | `long[] vector(District d)` _(in CityMap.Pyramid)_ | A district's numbers: its buildings by class, its ground used (half square feet) and its owned buildable plots. |
| 11921 | 15 | `void add(District d, int t, long k)` _(in CityMap.Pyramid)_ | k more (or fewer) of type t in a district: its ancestors take them. |
| 11938 | 1 | `public int levels()` _(in CityMap.Pyramid)_ | How many levels above the districts. |
| 11941 | 1 | `public int nodes()` _(in CityMap.Pyramid)_ | How many nodes above the districts hold anything (and the top). |
| 11944 | 11 | `public long[] root()` _(in CityMap.Pyramid)_ | The top node: the whole city's numbers. |
| 11957 | 7 | `public long[] node(int level, int dx, int dy)` _(in CityMap.Pyramid)_ | The node at a level (1 up) covering district (dx, dy), or null. |

### THE SIDECAR (spec-land 2.5) (lines 11966-12443)

| line | len | member | says |
|---:|---:|---|---|
| 12001 | 3 | `public byte[] writeSidecar(int month)` | The map as its sidecar's bytes, deflated: the header (magic, format, the world - its seed, or since 0.7.121 an Earth world's key folded, worldId() - month, stamp, the founding site, the stamp of the land's rectangles ... |
| 12006 | 3 | `byte[] writeSidecar(int month, int format)` | ...in a given format, FORMAT or OLDEST_READ (a harness writes the older one to read it back). |
| 12011 | 114 | `byte[] writeSidecar(int month, int format, boolean withRuns)` | ...and with its runs or (a harness's, as 0.7.88 wrote FORMAT 5) a count of none. |
| 12129 | 6 | `private static long landStampOf(CityLand land, int bought, Landmasses.Picture landmasses, long bridges)` | The land's stamp over its first `bought` purchases, with the picture's stamp folded in when the city holds one (ET5): the sidecar's land stamp. |
| 12137 | 7 | `static void writeVarint(DataOutputStream out, int v) throws IOException` | An unsigned varint (CL3): seven bits a byte, the low first, the high bit set where more follow. |
| 12146 | 9 | `static int readVarint(DataInputStream in) throws IOException` | ...read back; an IOException for one more than five bytes long. |
| 12164 | 7 | `static long worldId(World.Key key)` | The world a sidecar names in its header (0.7.121, batch E4): a generated world's seed, as every sidecar has carried it, so theirs are the bytes they were; an Earth world's whole key - its seed, spot and data - folded ... |
| 12173 | 1 | `public long lastStamp()` | The stamp of the sidecar last written: what the save carries as mapStamp. |
| 12176 | 13 | `static long stampOf(byte[] raw)` | The stamp of a sidecar's raw bytes: SplitMix64 folded over them, the stamp's own eight bytes read as zero. |
| 12191 | 7 | `public static long stampIn(byte[] deflated)` | The stamp a sidecar carries, or 0 when it is not one. |
| 12199 | 7 | `private static byte[] inflate(byte[] deflated)` |  |
| 12213 | 4 | `public static CityMap readSidecar(byte[] deflated, CityLand land, Function<Resource, double[]> remaining, BuildingVisual.Type[]...` | Reads the current sidecar, or returns null for an unsupported format, a different city, month, stamp or land, or invalid counts and histories. |
| 12222 | 4 | `public static CityMap readSidecar(byte[] deflated, CityLand land, Function<Resource, double[]> remaining, BuildingVisual.Type[]...` | ...on the landmasses the game hands over (ET5): a sidecar written under another linked set - or under none - is not this city's, and the map is drawn again; the picture is the map's own from the first district read, s... |
| 12231 | 175 | `public static CityMap readSidecar(byte[] deflated, CityLand land, Function<Resource, double[]> remaining, BuildingVisual.Type[]...` | ...and the long bridges the game hands over (ET6): a sidecar written under another list of them - or none - is not this city's and the map is drawn again; the bridges are laid on the runs read back, none in the file. |
| 12408 | 3 | `public boolean same(CityMap o)` | Whether two maps hold the same districts with the same figures, in the same order, and (0.7.89) the same runs, and (0.7.97) the same works on the shore. |
| 12413 | 3 | `public boolean sameDistricts(CityMap o)` | Whether two maps hold the same districts with the same figures, in the same order, and (CL3) the same logs: the count of records, the first batch and every record. |
| 12418 | 3 | `public boolean sameDistricts(CityMap o, boolean withLogs)` | Compares district figures, optionally including their arrival logs and dated histories. |
| 12427 | 3 | `boolean sameSources(CityMap o)` | Whether two maps hold the same districts, logs and dated source histories (the runs' journal, the sites', the units' exclusions) and the same runs and shore, the wall ways' journals left out: what a city reconciled un... |
| 12431 | 12 | `private boolean sameDistricts(CityMap o, boolean withLogs, boolean withWalls)` |  |

