# EarthTerrain.java - 3,423 lines · 181 methods · 68 constants · model

`ham/citybuildersim/EarthTerrain.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The real Earth's ground on the world's plots: a tile, a plot, a line or a region at a time, each world cell's land and forest (the cells pass), the founding site snapped to dry ground, and a point's sea - spec-earth 3's detail below the data, drawn from earth-1 through EarthData and EarthProj.
> 
> WHY THIS EXISTS (0.7.115, batch E2; the project's spec-earth.md 2, 3 and
> 8; Jerus's answers of 2026-10-10, "all rec"). E1 built the reader of the
> real Earth's data and the projection that lays it on the world's square;
> nothing drew ground from them. The data is coarse: a 15" cell (463 m) of
> sea and lake shares, a 2' cell (3.7 km) of land cover, so at a new city's
> zoom it holds two or three samples, and a world drawn straight from it would
> be squares. This draws the ground the world's way - a plot at a time, 30 m -
> keeping the data's shares and making only the detail below them from the
> seed, so the coasts, lakes and rivers are the real ones and the seed decides
> where within a cell the sea's edge, a patch of forest or a beach falls. The
> study's prototype of it (EarthWorld) was lost with the workspace on
> 2026-10-09; this is built from the spec's words.
> 
> THE RULE (spec-earth 3), a tile at a time (tileTerrain()):
>   - the tile and a ring of one plot (34 x 34, the ring for the beaches)
>     read their shares at a 10 x 10 lattice (LATTICE points LATTICE_STEP
>     plots apart, on the world's own grid of them, so two tiles read a
>     shared point alike), each point's latitude and longitude from the
>     tile's four corners (EarthProj.blend()), each share interpolated
>     between the data's cell centres, and blended between the points;
>   - each class has its own value noise, octaves of 2^NOISE_HI plots (480 m)
>     down to 2^NOISE_LO (60 m), each World.OCTAVE_FALLOFF of the one above;
>     fresh water's, forest's and a small lake's are ranked through one table
>     of the noise's distribution (QUANTILE_SAMPLES fixed samples), so each
>     covers in expectation what the data gives it;
>   - SEA where the sea share plus COAST_FRAY x the coast noise about its
>     mean, unranked, reaches SEA_LEVEL: the data's half-contour, frayed by a
>     plot or two;
>   - SHALLOW (ET1, spec-earth2-terrain 6.1) for a sea plot where the shallow
>     sea's share of the sea there - earth-2's shallow layer, interpolated
>     between the 15" cells' centres WEIGHTED BY EACH CELL'S SEA, so a coast
>     grows no fringe of deep sea - ranks over the shallow noise (its own,
>     ranked as the forest's is, so it covers in expectation what the data
>     gives it); the rest of the sea is SALT. Only on data that has the
>     layer (EarthData.hasRelief()): an earth-1 file draws none;
>   - FRESH where a river's centreline (GRWL) passes within half its width,
>     at least RIVER_MIN_HALF; where a small lake (under 10 km2, a point and
>     an area in the data) lies, drawn as a blob of its own area in
>     expectation, its edge frayed by BLOB_FRAY of its own noise; or where the
>     fresh noise ranks under the lake share of the ground that is not sea;
>   - ICE (0.7.127, batch E7; spec-globe 3.9) where its 2' cell's snow and
>     ice bit (EarthData.LC_ICE), read 0 or 1 at each cell and interpolated
>     between the cells' centres as the shares are, plus COVER_FRAY x its
>     own noise about its mean, unranked, reaches COVER_LEVEL: the bit's
>     half-contour, frayed as the coast is - land, never dry (World.dry());
>   - SAND where a dry plot has the sea on one of its eight sides and its 2'
>     cell's bare ground is 2% of its land or more (EarthData.LC_BEACH);
>   - FOREST where the forest noise ranks under the forest share of the dry
>     ground;
>   - DESERT (0.7.127) where the bare-ground bit (EarthData.LC_DESERT) passes
>     the same test as ice's, with its own noise: dry ground every rule
>     treats as grass, only its colour and name its own (spec-globe Q1);
>   - GRASS the rest. Real land use is ignored: the city starts on
>     unsettled ground.
> A plot (terrainAt()) is its tile's, from a kept tile, and a line
> (lineTerrain()) its tile's byte for byte, drawn alone where the tile is not
> kept (draw()); a region at a stride (regionTerrain()) classes each pixel's
> centre from the shares there and the octaves wider than a pixel, the
> ... (61 more lines in the source)

**Uses:** [World](World.md) (204), [EarthData](EarthData.md) (95), [EarthProj](EarthProj.md) (37), [EarthMemory](EarthMemory.md) (26), [Resource](Resource.md) (13), [Geology](Geology.md) (7), [MapFrame](MapFrame.md) (4)

**Used by (31):** [BridgeCheck](BridgeCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [EarthDepositsCheck](EarthDepositsCheck.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EarthSite](EarthSite.md), [EarthTerrainCheck](EarthTerrainCheck.md), [FB13Check](FB13Check.md), [GatewayCheck](GatewayCheck.md), [Gateways](Gateways.md), [GlobeCheck](GlobeCheck.md), [GlobeFrame](GlobeFrame.md), [GlobePicture](GlobePicture.md), [HydroSites](HydroSites.md), [IslandLinkCheck](IslandLinkCheck.md), [IslandRailCheck](IslandRailCheck.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandMap](LandMap.md), [LandReads](LandReads.md), [LandSellers](LandSellers.md), [LandmassCheck](LandmassCheck.md), [Landmasses](Landmasses.md), [MapCheck](MapCheck.md), [MapTiles](MapTiles.md), [MapWaitCheck](MapWaitCheck.md), [NewGameCheck](NewGameCheck.md), [ReadPathCheck](ReadPathCheck.md), [ReliefRenders](ReliefRenders.md), [SaveFileCheck](SaveFileCheck.md), [SlopeCheck](SlopeCheck.md), [World](World.md)

## Sections

| line | section |
|---:|---|
| 141 | THE DIALS |
| 298 | THE DATA A KEY NAMES |
| 345 | ONE EARTH WORLD'S STATE |
| 391 | THE RANKING TABLE (spec-earth 3's QUANTILE) |
| 457 | · the sphere's noise (MS3): the same fields on the planet, not on the city's plane |
| 519 | READING THE DATA: a layer's cells, a few tiles kept in hand |
| 738 | A TILE, OR A LINE OF ONE |
| 976 | A PLOT, A LINE, A REGION AND A POINT'S SEA |
| 1167 | THE RELIEF: a second plane beside the cover (ET1, spec-earth2-terrain 3.1) |
| 1322 | THE LANDMASS OF A PLOT (ET5, 2026-10-25; the ET5 design, D2 to D4) |
| 1558 | · (PLN2) a region's window of cells: whether its tiles can hold any landmass but one |
| 1842 | RIVERS AND SMALL LAKES, PROJECTED: a 1-degree tile's, and a district's |
| 1975 | THE FAR VIEW'S NODES (0.7.119, batch E5; spec-earth 3, "Far views") |
| 2350 | · the camera: where the far rule's pixels lie on the planet (0.7.132, batch E8; spec-globe 3.5) |
| 2933 | THE CELLS PASS AND THE SNAP (the world's build) |
| 2953 | THE SEA'S DEPTH (0.7.121, batch E4; ET1, 2026-10-24: spec-earth2-terrain 7) |
| 3106 | FIELD LAND AT A POINT (0.8.12, batch EG1; spec-earth2-terrain 8.5) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 146 | `EarthTerrain.NOISE_HI` | `4` | The noise's widest octave, 2^4 plots (480 m): just over the data's 15" cell (463 m), so the detail drawn lives below what the data resolves (spec-earth 3). |
| 149 | `EarthTerrain.NOISE_LO` | `1` | ...down to 2^1 plots (60 m), two plots, the finest a plot-centred noise can carry (spec-earth 3). |
| 152 | `EarthTerrain.SEA_LEVEL` | `0.5` | The sea's share from which the coast is drawn, 0.5: the data's half-contour (spec-earth 3) - and what an Earth world gives as its sea's level (World.seaTheta()), having no heights. |
| 164 | `EarthTerrain.COAST_FRAY` | `1.0` | How far the coast noise frays the coast: 1.0 (spec-earth 3's COAST_FRAY) - sea where share + 1.0 x (noise - 0.5) reaches SEA_LEVEL, the noise unranked, so the coast is the interpolated share's half-contour moved by th... |
| 173 | `EarthTerrain.BLOB_FRAY` | `1.0` | How far a small lake's edge is frayed: 1.0 (★E2, the coast's own rule on a lake's disc) - a plot at distance d from a lake of radius r is in it where (d/r)^2 + 1.0 x (rank - 0.5) is under 1, so the blob reaches from 0... |
| 176 | `EarthTerrain.COVER_LEVEL` | `0.5` | The bit's share from which a plot is ice, or desert (0.7.127, batch E7; spec-globe 3.9): 0.5, its half-contour - each kind's land-cover bit read 0 or 1 at its 2' cell and interpolated between the cells' centres, as th... |
| 185 | `EarthTerrain.COVER_FRAY` | `COAST_FRAY` | How far each kind's own noise frays the edge of ice and of the desert (0.7.127, batch E7; spec-globe 3.9: "tested against 1/2 plus its own noise, as the coast is"): COAST_FRAY, 1.0 - ice where the bit's share + 1.0 x ... |
| 188 | `EarthTerrain.QUANTILE_SAMPLES` | `1<<18` | The noise's samples the ranking table holds: 2^18 (spec-earth 3's QUANTILE), at fixed places, one table for every class and every world. |
| 191 | `EarthTerrain.LATTICE_STEP` | `4` | Plots between the points a tile reads its shares at: 4 (120 m), so a tile's 34 x 34 region holds 10 x 10 of them on the world's own grid of them (spec-earth 3: a 10 x 10 lattice). |
| 194 | `EarthTerrain.LATTICE` | `World.TILE / LATTICE_STEP + 2` | Points a side of a tile's lattice: TILE / LATTICE_STEP + 2, 10 - the region's ring and its far edge. |
| 197 | `EarthTerrain.RIVER_MIN_HALF` | `0.75` | A river's least half-width, in plots: 0.75, so a 30 m river - half a plot each side of its line - leaves no gaps (spec-earth 3). |
| 200 | `EarthTerrain.SNAP_PLOTS` | `167` | How far the founding snaps from the spot, in plots: 167 (5 km, the founding card's reach, spec-earth 2); a spot with no site within it has none, and E4's screen refuses it. |
| 203 | `EarthTerrain.BEYOND_PLOTS` | `1667` | How far past the spot the nearest buildable ground is looked for when the snap finds none (ET2, spec-earth2-terrain 3.4): 1,667 plots (50 km); past it the founding card says there is none. |
| 206 | `EarthTerrain.BEYOND_STEP` | `8` | The step of that search (ET2): a lattice of spots 8 plots (240 m) apart, each tried by the founding's test 1, so the nearest it reports is within a lattice step of the true nearest - cheap where the snap's ring of one... |
| 209 | `EarthTerrain.CELL_SAMPLES` | `4` | Points a side of a world cell the cells pass reads: 4, so 16 a cell of the 4' layers (spec-earth 4). |
| 212 | `EarthTerrain.FAR_STRIDE` | `256` | The stride, in plots, from which a region reads the 4' far layers instead of the 15" shares: 256 (7.68 km, a district), about a 4' cell's 7.4 km (★E2: wider pixels would inflate a 15" tile for every few). |
| 215 | `EarthTerrain.WATER_STRIDE` | `16` | The stride under which a region draws rivers and small lakes: 16 plots (480 m), the noise's widest octave (★E2): past it a pixel is wider than any detail of the ground's own, and the far view's rivers are stroked from... |
| 224 | `EarthTerrain.WATER_PAD_DEG` | `0.25` | How far round a district its rivers are looked for, in degrees of latitude: 0.25 (27.8 km; ★E2) - a river is stored in every 1-degree tile its centreline's box touches, so a district reads the tiles within this of it ... |
| 227 | `EarthTerrain.WIDEST_RIVER_M` | `40_650` | The widest river in earth-1, in metres: 40,650, measured over all its tiles (EarthTerrainCheck 9 holds it, and WATER_PAD_DEG to it, when the file is named). |
| 230 | `EarthTerrain.TILES_KEPT` | `1024` | Tiles of ground kept for terrainAt(), lineTerrain() and the snap: 1,024 (1 MB), the snap's 5 km disc and a screen's worth. |
| 233 | `EarthTerrain.DISTRICTS_KEPT` | `256` | Districts' rivers and small lakes kept, projected: 256. |
| 236 | `EarthTerrain.DATA_TILES_KEPT` | `64` | 1-degree tiles' rivers and small lakes kept, projected: 64. |
| 248 | `EarthTerrain.RELIEF_SHIFT` | `2` | How much wider the relief's noise is than the cover noises' (ET1, spec-earth2-terrain 3.1): its octaves are theirs scaled by 2^RELIEF_SHIFT, 2^3 plots (240 m) down to 2^6 (1.9 km) at 2, so a slope is drawn as a connec... |
| 251 | `EarthTerrain.RELIEF_SCALE` | `1<<RELIEF_SHIFT` | The relief noise's lattice scale as a divisor of plot coordinates: 2^RELIEF_SHIFT, 4 (the noise is the cover noises' at x / 4, y / 4). |
| 254 | `EarthTerrain.RELIEF_KEPT` | `1024` | Tiles of relief kept for reliefAt() and tileRelief(): 1,024 (1 MB), a tile of ground's partner (TILES_KEPT). |
| 257 | `EarthTerrain.FAR_BLOCK` | `16` | Cells a side of the block a far pixel reads the slope of from FAR_STRIDE: 16 (4', 7.4 km), the 4' far layers' cell - 15 of them a side of a 1-degree tile, 225 a tile. |
| 260 | `EarthTerrain.F_COAST` | `0xC0A57L, F_FRESH = 0xF4E54L, F_FOREST = 0xF0E57L, F_BLOB = 0xB10BL, F_ICE = ...` | The fields' keys: what makes one class's noise another's. |
| 263 | `EarthTerrain.F_RELIEF_DITHER` | `0x4E11D17L` | The stream a far pixel's relief dither is drawn from: the camera's dither (the forest's) remixed with it, for the two must not be one number, or the steep ground would be the forested. |
| 266 | `EarthTerrain.SHARE_AREA` | `(double) EarthData.SHARE_LEVELS * EarthData.SHARE_LEVELS` | A share layer's levels squared, 15 x 15: what bilinearProduct() of two of them is over to be a share of the area (ET1). |
| 269 | `EarthTerrain.QUANTILE_SALT` | `0x0A1E5A3DL` | The stream the ranking table's samples are drawn from. |
| 272 | `EarthTerrain.AMP_N` | `new double [ NOISE_HI + 1 ]` | Each octave's amplitude over the sum of them, octave k at AMP_N[k]. |
| 275 | `EarthTerrain.SLOPE_F` | `new double [ 256 ], SLOPE_S = new double [ 256 ], SLOPE_V = new double [ 256 ]` | A slope byte's shares of the land at or above foothill, steep and very steep, by byte (ET1): EarthData's decoders, the steep share held within the foothill share and the very steep within the steep - the file promises... |
| 278 | `EarthTerrain.SMOOTH` | `new double [ NOISE_HI + RELIEF_SHIFT + 1 ][]` | The smoothstep at a plot's centre within octave k's lattice cell, SMOOTH[k][f] for f = 0 .. |
| 303 | `EarthTerrain.SOURCES` | `new HashMap<>()` | The readers use() has made available, by their identity: where source() looks for a key's data first. |
| 358 | `EarthTerrain.COAST` | `0, FRESH = 1, FOREST = 2, BLOB = 3, ICE = 4, DESERT = 5, SHALLOW = 6, RELIEF = 7` | Each noise field's row in os: the coast's, fresh water's, the forest's, the small lakes' blobs', (0.7.127) the ice's and the desert's edges', and (ET1) the shallow sea's and the relief's. |
| 466 | `EarthTerrain.SPHERE_GAIN` | `Math.sqrt(35.0 / 26)` | The gain on each octave's deviation from its mean in the sphere's noise: sqrt(35 / 26), 1.160 (MS3). |
| 469 | `EarthTerrain.LATTICE_Z` | `0x165667B19E3779F9L` | The third lattice coordinate's hash constant, beside World.lattice()'s two: an odd number the other two are not. |
| 680 | `EarthTerrain.Scratch.RING` | `World.TILE + 2, RING_AREA = RING * RING, AREA = World.TILE * World.TILE` | A tile with its ring of one plot each side, RING plots a side (RING_AREA in all); a tile alone, AREA plots. |
| 730 | `EarthTerrain.SCRATCH` | `ThreadLocal.withInitial(Scratch : : new)` | Each thread's own working arrays and readers, so tiles drawn on several threads at once share none. |
| 1347 | `EarthTerrain.LANDMASS_REACH` | `8` | How many 15" cells either way (east-west and north-south, about 3.7 km north-south) a dry plot on a cell the layer calls no land looks for the nearest land cell: 8. |
| 1350 | `EarthTerrain.RESOLVED_KEPT` | `65_536` | Cells whose nearest land cell is kept (resolvedCell()) before the memory is cleared: 65,536. |
| 1511 | `EarthTerrain.IDS_KEPT` | `100_000` | Tiles whose landmass ids (idsNear()) are kept before the memory is cleared: 100,000 (about 8 MB), Landmasses.NEAR_KEPT's size. |
| 1561 | `EarthTerrain.IDS_REGION` | `16` | (PLN2) The side, in tiles, of the regions whose windows of cells are read as one (nearOnlyByRegion()): 16, TileGround's. |
| 1564 | `EarthTerrain.REGION_IDS_KEPT` | `65_536` | (PLN2) Regions whose landmass ids are kept before the memory is cleared: 65,536 (a few MB; a region of the Earth's is 15 km a side). |
| 1567 | `EarthTerrain.REGION_CELLS_MOST` | `1_000_000` | (PLN2) The most cells a region's window may hold to be read as one: 1,000,000 (near a pole a window runs wide, and the tiles answer alone). |
| 1571 | `EarthTerrain.NO_REGION` | `new int[] { Integer.MIN_VALUE }` |  |
| 1782 | `EarthTerrain.FarShares.OF` | `new WeakHashMap<>()` |  |
| 1784 | `EarthTerrain.FarShares.NONE` | `new byte [ 0 ]` | A tile built and found flat or without land, kept in place of an array. |
| 1878 | `EarthTerrain.NO_WATER` | `new Water()` | A district's water where it lies off the world or off the planet: no river and no small lake. |
| 1980 | `EarthTerrain.DITHER_STRIDE` | `1<<NOISE_HI` | A far node's forest is dithered by a hash from this stride, in plots: 2^NOISE_HI, 16 (480 m) - where no octave of the forest's noise is wider than a pixel, so the ranked noise stands at its mean and would draw forest ... |
| 1983 | `EarthTerrain.FAR_RIVER_HALF_PX` | `RIVER_MIN_HALF` | A river's least half-width on a far node, in pixels: RIVER_MIN_HALF, 0.75 - a far pixel is to the node what a plot is to a tile, so a river is stroked at least 1.5 px wide, past the 0.71 px (half a pixel's diagonal) u... |
| 1998 | `EarthTerrain.FAR_RIVER_SHARE` | `30.0 / 2500` | The least width, as a share of a far pixel, at which a river is stroked: 30 / 2,500, 0.012 (★E5) - the narrowest river in the data, GRWL's 30 m (spec-earth 1), at the study's far render of 2.5 km a pixel (spec-earth 3... |
| 2001 | `EarthTerrain.FAR_BLEND_PX` | `8` | From WATER_STRIDE a far node's pixels take their latitude and longitude from blocks of this many a side, each blended from its four corners (EarthProj.blend(), the tile's way): 8 - measured, at worst 0.15 of a pixel o... |
| 2013 | `EarthTerrain.FAR_TILE_BLEND_STRIDE` | `64` | From this stride, in plots, a far node places a 1-degree tile's river vertices and small lakes bilinear between the tile's four corners, projected exactly, rather than projecting each: 64 (★E5) - measured at worst 0.0... |
| 2016 | `EarthTerrain.NODE_EDGE_POINTS` | `32` | Points along each edge of a far node its box of 1-degree tiles is found from: 32 - at the widest node (1,024 plots a pixel, 3,932 km a side) one every 123 km, where a straight edge strays from its chord by a fraction ... |
| 2019 | `EarthTerrain.LONGEST_SEGMENT_M` | `17_915` | The longest river segment in earth-1, in metres on the sphere: 17,915, measured over all its tiles (MapCheck 10 holds it when the file is named). |
| 2031 | `EarthTerrain.RIM_M` | `(double) LONGEST_SEGMENT_M * LONGEST_SEGMENT_M /(4 * EarthProj.RADIUS_M)` | A river segment with an end this close to the planet's rim is not stroked, in metres: LONGEST_SEGMENT_M^2 / 4R, 12.6 (★E5). |
| 2034 | `EarthTerrain.F_DITHER` | `0xD17E4L` | The far view's dither's stream. |
| 2169 | `EarthTerrain.FAR_COUNTS` | `ThreadLocal.withInitial(() -> new long [ 3 ])` | How many river segments and small lakes the last far node on this thread drew from, and how many 1-degree tiles it read: what a harness prints. |
| 2428 | `EarthTerrain.Camera.NO_SHIFT` | `{ 0 }` | The one shift a camera whose x does not wrap draws a shape at: none, the shape where it is. |
| 2508 | `EarthTerrain.GLOBE_DITHER_DEG` | `4.0 / 60` | The globe's dither cell (spec-globe 3.5: "the dither's hash comes from a fixed latitude-longitude grid at the pixel's scale, so the forest does not shimmer as the globe turns"): rows of GLOBE_DITHER_DEG x 2^level degr... |
| 2511 | `EarthTerrain.DITHER_WIDENS` | `new double [ 30 ]` | The latitudes past which a dither cell is 2^m times as wide in longitude as tall, m = 1, 2, ...: where cos lat falls to 2^-m. |
| 2518 | `EarthTerrain.F_GLOBE_DITHER` | `0x610BED17L` | The globe's dither's stream (the far node's F_DITHER is the plane's, by plot and the world's seed). |
| 2541 | `EarthTerrain.M_A_DEGREE` | `Math.PI * EarthProj.RADIUS_M / 180` | How many metres of ground a degree of latitude is on the sphere: pi R / 180. |
| 2905 | `EarthTerrain.FOOTPRINT_POINTS` | `3` | Points a side of a 1-degree tile its footprint is read at: 3, its corners, the middles of its edges and its centre. |
| 2986 | `EarthTerrain.COAST_BELOW` | `(int) Math.ceil(SEA_LEVEL * EarthData.SHARE_LEVELS)` | The sea layer's levels under which a 15" cell is the coast's land side: the share under SEA_LEVEL, 0 to 7 of 15 - the land of the landmass layer (tools/earth/FORMAT-2.txt). |
| 2989 | `EarthTerrain.SEA_LEAST_DEPTH_M` | `1` | The shallowest a sea plot is, metres: 1 (FORMAT-2: "a sea plot is never shallower than 1 m in the game"), so World.depthAt() over 0 is still how a sea plot is told from land. |
| 2992 | `EarthTerrain.DEPTHS_KEPT` | `4096` | Depths kept, by plot: 4,096 (a field's depth is asked again every time the city's ground changes). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 349 | `private final World.Key key` |  |
| 350 | `private final long seed` |  |
| 351 | `private final EarthData data` |  |
| 352 | `private final EarthProj proj` |  |
| 354 | `private final boolean relief` | Whether its data has the slope layer (EarthData.hasRelief()): without it every plot's relief is FLAT. |
| 356 | `private final long[][] os` | Each field's octave streams: COAST, FRESH, FOREST, BLOB, ICE, DESERT, SHALLOW, RELIEF, octave k at [f][k] (the relief's octave k is the lattice 2^(k + RELIEF_SHIFT) wide). |
| 360 | `private volatile boolean built` |  |
| 361 | `private double[] cellLand, cellForest` |  |
| 363 | `private float[][] cellFields` | Each resource's field land a cell, by Resource's ordinal (null for forest): cellFieldLand(). |
| 364 | `private long siteX, siteY` |  |
| 365 | `private int siteTests` |  |
| 366 | `private double cellsMs` |  |
| 395 | `private static volatile double[] quantile` |  |
| 525 | `EarthData data` |  |
| 526 | `EarthData.Layer layer` |  |
| 527 | `int cpd, cols` |  |
| 528 | `boolean tiles` |  |
| 529 | `final int[] ids` |  |
| 530 | `final byte[][] bytes` |  |
| 531 | `final int[] uniform` |  |
| 532 | `int next` |  |
| 681 | `final double[] coast` |  |
| 682 | `final double[] ice` |  |
| 683 | `final double[] lat` |  |
| 684 | `final double[] seaL` |  |
| 685 | `final double[] iceL` |  |
| 687 | `final double[] shalL` | The shallow sea's share of the area at each lattice point (ET1): over seaL, the shallow share of the sea there. |
| 688 | `final double[] shal` |  |
| 690 | `final double[] rel` | The relief's noise over a tile (ET1), and the slope shares at the lattice's points: at or above foothill, steep, very steep. |
| 691 | `final double[] sh` |  |
| 692 | `final boolean[] sea` |  |
| 693 | `final byte[] sample` |  |
| 694 | `final double[] ll` |  |
| 696 | `Chart chart` | The chart camera this thread is drawing (farTerrain(Camera)), or null: every noise read goes through the sphere at its aimed pixel while it is set (noise()). |
| 697 | `int[] segs` |  |
| 698 | `final Reader seaR` |  |
| 699 | `EarthData bound` |  |
| 701 | `boolean shallow` | Whether the data bound has earth-2's layers (EarthData.hasRelief()): an earth-1 file draws no SHALLOW and no relief. |
| 703 | `FarShares far` | The far shares of the bound data's slope (FarShares), the last 1-degree tile read from them and its number: one thread's, so a far view's neighbouring pixels take the lock once a tile. |
| 704 | `int farTile` |  |
| 705 | `byte[] farBlocks` |  |
| 980 | `private final EarthMemory<Long, byte[]> tiles` |  |
| 1217 | `private final EarthMemory<Long, byte[]> reliefTiles` |  |
| 1352 | `private final Map<Long, Integer> resolved` |  |
| 1354 | `private final EarthMemory<Long, int[]> landmassTiles` |  |
| 1514 | `private final Map<Long, int[]> idsKept` | idsNear() by tile, (tx << 32 \| ty): the data is frozen, so a tile's window of cells never changes; shared, do not write into one. |
| 1570 | `private final Map<Long, int[]> regionIdsKept` | A region's ids, (rx << 32 \| ry); NO_REGION where its windows cannot be read as one. |
| 1785 | `private final AtomicReferenceArray<byte[]> tiles` |  |
| 1848 | `double[] ax` |  |
| 1849 | `double[] minX` |  |
| 1850 | `double[] lx` |  |
| 1851 | `int segs, lakes` |  |
| 1880 | `private final EarthMemory<Integer, Water> dataTiles` |  |
| 1882 | `private final EarthMemory<Long, Water> districts` |  |
| 2037 | `private volatile int[] widestRun` | Each 1-degree tile's widest river run, by its median width in metres, once a far node has read it: -1 until then. |
| 2050 | `final double least` |  |
| 2051 | `final List<EarthData.Run> runs` |  |
| 2052 | `final int[] medians` |  |
| 2053 | `final int most` |  |
| 2066 | `private final FarRivers[] farRivers` | Each 1-degree tile's FarRivers, once a far node has read it: null until then, and made again (not kept) for a node whose narrowest is under the kept one's `least`. |
| 2376 | `final int w, h, stride` |  |
| 2377 | `final double ox, oy, step, unitM` |  |
| 2379 | `final double wrap` | Units round the planet across, where the camera's x wraps (the grid's columns at the date line); 0 where it does not. |
| 2449 | `private final long x0, y0` |  |
| 2450 | `private final long ds` |  |
| 2451 | `private final double rim` |  |
| 2452 | `private final double[] corners` |  |
| 2453 | `private boolean blended` |  |
| 2454 | `private int tile` |  |
| 2455 | `private EarthProj.Blend blend` |  |
| 2456 | `private int blendX` |  |
| 2556 | `private final double perDeg` |  |
| 2557 | `private final int level` |  |
| 2614 | `final EarthProj.Ortho view` |  |
| 2615 | `final double viewW, viewH, m` |  |
| 2616 | `private final int level` |  |
| 2676 | `private final double cosLat0, sinLat0, cosLon0, sinLon0` |  |
| 2677 | `private final double cityX, cityY, cityZ, eastX, eastY, northX, northY, northZ` |  |
| 2678 | `private final double fromUp, c0, bandRad, cosEnd` |  |
| 2679 | `private double t, sx, sy, sz, planeX, planeY` |  |
| 2994 | `private final EarthMemory<Long, Double> depths` |  |
| 3121 | `final EarthData.Layer farLand` |  |
| 3122 | `final int fcpd` |  |
| 3123 | `final byte[][] landBands` |  |
| 3124 | `final int[] landUniform` |  |
| 3125 | `final boolean[] bandRead` |  |
| 3126 | `int dry, wet` |  |
| 3148 | `private final Geology geo` |  |
| 3149 | `private final double[][] mult` |  |
| 3150 | `private final boolean[] seaOil` |  |
| 3151 | `private final int oil` |  |
| 3173 | `private volatile PointWeights pointWeights` |  |
| 3291 | `private volatile long[] site` |  |
| 3344 | `private volatile long[] snapGround, beyond` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 139 | 3285 | **type** `public final class EarthTerrain` | The real Earth's ground on the world's plots: a tile, a plot, a line or a region at a time, each world cell's land and forest (the cells pass), the founding site snapped to dry ground, and a point's sea - spec-earth 3... |

### THE DIALS (lines 141-297)

| line | len | member | says |
|---:|---:|---|---|
| 280 | 17 | `static { ... }` |  |

### THE DATA A KEY NAMES (lines 298-344)

| line | len | member | says |
|---:|---:|---|---|
| 306 | 10 | `public static String use(EarthData data)` | Makes a reader of Earth's data available to the worlds whose keys name it: returns its identity, the key's `data`. |
| 318 | 26 | `static EarthData source(String identity)` | The reader a key's data names: one use() made available, else the file EarthData.locate() finds when its identity is that. |

### ONE EARTH WORLD'S STATE (lines 345-390)

| line | len | member | says |
|---:|---:|---|---|
| 369 | 12 | `EarthTerrain(World.Key key)` | The ground of an Earth world's key; the data it names is found here (source()). |
| 383 | 1 | `public World.Key key()` | Its key. |
| 386 | 1 | `public EarthProj projection()` | The projection it is laid through, centred on the key's spot. |
| 389 | 1 | `public EarthData data()` | The data it is drawn from. |

### THE RANKING TABLE (spec-earth 3's QUANTILE) (lines 391-456)

| line | len | member | says |
|---:|---:|---|---|
| 398 | 24 | `static double[] quantile()` | The noise's distribution: QUANTILE_SAMPLES values of it at plot centres hashed from QUANTILE_SALT, sorted - built once, the same everywhere. |
| 424 | 5 | `static double below(double p)` | The noise value under which share p of its samples lie: minus infinity at p of nought or less, plus infinity at one or more. |
| 431 | 5 | `private static double below(double[] q, double p)` | ...from a table in hand. |
| 438 | 3 | `static boolean sea(double share, double coastNoise)` | Whether a plot is sea (spec-earth 3): its sea share plus COAST_FRAY x its coast noise about the noise's mean, 0.5, reaches SEA_LEVEL - the share's half-contour, frayed. |
| 443 | 3 | `static boolean covered(double share, double noise)` | Whether a plot is ice, or desert (0.7.127, batch E7; spec-globe 3.9): its kind's bit interpolated there plus COVER_FRAY x its own noise about the noise's mean reaches COVER_LEVEL - the bit's half-contour, frayed as th... |
| 448 | 8 | `static double noiseAt(long[] os, double x, double y, double stride)` | One field's noise at a point in plots, its octaves no wider than `stride` at their mean (World.regionTerrain()'s rule): at a stride of one, every octave. |

### the sphere's noise (MS3): the same fields on the planet, not on the city's plane (lines 457-518)

| line | len | member | says |
|---:|---:|---|---|
| 472 | 3 | `private static double lattice3(long s, long ix, long iy, long iz)` | The value at one lattice point of one octave of the sphere's noise: World.lattice()'s hash with a third coordinate. |
| 477 | 10 | `private static double vnoise3(long s, double x, double y, double z)` | 3D value noise at (x, y, z) in lattice units, smoothstep-interpolated along each axis (World.vnoise()'s, a dimension more). |
| 495 | 8 | `static double sphereNoise(long[] os, double x, double y, double z, double stride)` | One field's noise at a point of the planet (MS3), noiseAt()'s octaves on the sphere: the point (x, y, z) in plots (the point's unit vector times RADIUS_M / PLOT_M), each octave k 3D value noise at the point over 2^k a... |
| 505 | 3 | `static double blendNoise(double plane, double sphere, double t)` | Two independent noises mixed at share t of the second (0 to 1) with the spread held at the plane's: 0.5 + ((1 - t) (plane - 0.5) + t (sphere - 0.5)) / sqrt((1 - t)^2 + t^2) - the plane's alone at 0, the sphere's alone... |
| 510 | 3 | `private static double noise(Scratch s, long[] os, double x, double y, double stride)` | A cover's noise at a point: the plane's noiseAt() at (x, y), unless a chart is drawing on this thread (the scratch's), when the sphere's at the pixel it is aimed at, blended in from the plane's near the hand-over. |
| 515 | 3 | `private static double reliefNoise(Scratch s, long[] os, double x, double y, double stride)` | ...the relief's, at the point over RELIEF_SCALE and the stride over it: noiseAt()'s arithmetic as the relief has always read it, unless a chart is drawing. |

### READING THE DATA: a layer's cells, a few tiles kept in hand (lines 519-737)

| line | len | member | says |
|---:|---:|---|---|
| 524 | 152 | **type** `private static final class Reader` | One share layer read cell by cell, the last few of its tiles (or bands) in hand: one thread's. |
| 534 | 9 | `void bind(EarthData d, String name)` _(in EarthTerrain.Reader)_ |  |
| 545 | 12 | `int value(long r, long c)` _(in EarthTerrain.Reader)_ | The value of the cell in global row r (from 90 N) and column c (from 180 W), rows clamped to the globe and columns wrapped round it. |
| 558 | 14 | `private int slot(int id)` _(in EarthTerrain.Reader)_ |  |
| 574 | 8 | `double bilinear(double lat, double lon)` _(in EarthTerrain.Reader)_ | The layer's value at (lat, lon) interpolated between the four cell centres about it, 0 to 255 (bilinear; columns wrap at the date line). |
| 593 | 8 | `double bilinearProduct(Reader sea, double lat, double lon)` _(in EarthTerrain.Reader)_ | ...the product of this layer's level and `sea`'s at each cell, both 0 to 15, interpolated the same way, so 0 to 15 x 15 (ET1): the shallow sea's share of a cell's AREA when this is the shallow layer and `sea` the sea ... |
| 615 | 25 | `void shares(Reader sea, Reader lake, double lat, double lon, double[] out)` _(in EarthTerrain.Reader)_ | ...the slope layer's (ET1, spec-earth2-terrain 3.1): the shares of the LAND at a point at or above foothill, steep and very steep into out[0..2], 0 to 1, each interpolated between the four cell centres about it WEIGHT... |
| 649 | 13 | `void cover(double lat, double lon, double[] out)` _(in EarthTerrain.Reader)_ | ...land cover's: the forest level, 0 to 15, interpolated the same way, and (0.7.127, batch E7) its ice and desert bits each read 0 or 1 at its cell and interpolated from the same four cells: out[0] the level, out[1] i... |
| 664 | 6 | `private static double bit(int a, int b, int d, int e, int bit, double fr, double fc)` _(in EarthTerrain.Reader)_ | A bit of four cells' values, each 0 or 1, interpolated between their centres. |
| 672 | 3 | `int at(double lat, double lon)` _(in EarthTerrain.Reader)_ | The value of the cell (lat, lon) lies in: a cell holds its north and west edges (EarthData's WHERE A POINT FALLS). |
| 678 | 50 | **type** `private static final class Scratch` | One thread's working arrays and readers. |
| 707 | 20 | `void bind(EarthData d)` _(in EarthTerrain.Scratch)_ |  |
| 732 | 5 | `private Scratch scratch()` |  |

### A TILE, OR A LINE OF ONE (lines 738-975)

| line | len | member | says |
|---:|---:|---|---|
| 747 | 3 | `public void tileTerrain(long tx, long ty, byte[] out)` | One tile's ground, a byte a plot in rows (out[py x 32 + px]): spec-earth 3's rule (the class header). |
| 758 | 150 | `private void draw(long tx, long ty, int ox, int oy, int w, int h, byte[] out)` | Plots (ox, oy) to (ox + w - 1, oy + h - 1) of tile (tx, ty), row by row (out[(py - oy) x w + px - ox]): each the tile's, byte for byte - the same lattice points from the same corners, the same shares, octaves and sums... |
| 915 | 4 | `private static double shallowShare(Scratch s, int px, int py)` | The shallow share of the sea at the tile's plot (px, py) - -1 to 32 (ET1): the lattice's blend of the shallow sea's area over its blend of the sea's, so the share is weighted by the sea share (no fringe of deep sea al... |
| 921 | 8 | `private static double lattice(double[] at, int px, int py)` | A share at the tile's plot (px, py) - -1 to 32, the ring included - blended between the lattice's points about it. |
| 931 | 4 | `private static boolean beach(Scratch s, EarthProj.Blend b, double x, double y)` | Whether the 2' cell under the point (plot coordinates) has bare ground on 2% of its land or more (EarthData.LC_BEACH). |
| 937 | 20 | `private static void octave(double[] lat, long os, int k, long gx0, long gy0, int w, int h, double amp, double[] acc)` | Adds `amp` x octave k's value noise at the plot centres of a w x h rectangle from plot (gx0, gy0), row by row: its lattice hashed once, the smoothstep from SMOOTH (World.octaveTile()'s way) - a plot's value the same w... |
| 959 | 7 | `private static boolean onRiver(Water w, int k, double x, double y)` | Whether a point lies within a river segment's half-width, interpolated along it. |
| 968 | 7 | `private static boolean inLake(Water w, int k, double x, double y, double n, double[] q)` | Whether a point is in small lake k's blob, its blob noise there `n` (a stride's noise, at a region's pixel). |

### A PLOT, A LINE, A REGION AND A POINT'S SEA (lines 976-1166)

| line | len | member | says |
|---:|---:|---|---|
| 983 | 3 | `byte[] cachedTile(long tx, long ty)` | A tile's cached cover array, or null, without drawing. |
| 988 | 9 | `byte[] keptTile(long tx, long ty)` | A tile's ground, kept (TILES_KEPT): shared, do not write into it. |
| 999 | 5 | `public byte terrainAt(long x, long y)` | One plot's ground: its tile's (tileTerrain()), from a kept tile; sea off the world. |
| 1006 | 11 | `byte sampleTerrain(long x, long y)` | One scattered plot's ground: its kept tile's byte, or just that plot drawn by the tile rule. |
| 1019 | 13 | `public void lineTerrain(long tx, long ty, boolean column, int at, byte[] out)` | One row (or, `column`, one column) of a tile's ground, its `at`-th: the tile's, byte for byte (World.lineTerrain()'s contract) - from the tile if it is kept, else the line drawn alone (draw()). |
| 1041 | 17 | `public void regionTerrain(long x0, long y0, int stride, int n, byte[] out)` | A region's ground at a stride (World.regionTerrain()'s contract): n x n pixels from plot (x0, y0), each `stride` plots wide. |
| 1060 | 3 | `private byte pointClass(Scratch s, double[] q, double x, double y, int stride)` | A point's class at a stride: see regionTerrain(). |
| 1070 | 6 | `private byte pointClass(Scratch s, double[] q, double x, double y, int stride, boolean water, double dither)` | ...with the rivers and small lakes drawn (`water`) or left to the caller, and the forest ranked through its noise or, where `dither` is a number (0 to 1), drawn where it is under the forest's share - the far node's (f... |
| 1078 | 40 | `private byte classAt(Scratch s, double[] q, double x, double y, double lat, double lon, int stride, boolean water, double dither)` | ...at a point on the planet whose latitude and longitude are known. |
| 1126 | 3 | `byte pointTerrain(long x, long y)` | A plot's class by the point rule (classAt(), the regions' and the far views') at its centre, at a stride of one, rather than its tile's (draw()): the rule's two copies, which agree but for the lattice's blend of the s... |
| 1141 | 6 | `private boolean shallowAt(Scratch s, double[] q, double x, double y, double lat, double lon, double sea, int stride)` | Whether a point of the sea is SHALLOW (ET1), the tile rule's other copy (draw()): the shallow share of the sea there, interpolated between the 15" cells' centres weighted by each cell's sea (Reader.bilinearProduct() o... |
| 1155 | 8 | `public boolean seaAt(double x, double y)` | Whether a point (plot coordinates) is sea, by the coast's rule at the point itself: the sea share there, read through the exact projection, and the coast noise at every octave - what a field drawn off the sea asks (Wo... |
| 1165 | 1 | `void clearSeaReader()` | The purchase worker collects its pool tiles through EarthData, including the sea reader's previous four. |

### THE RELIEF: a second plane beside the cover (ET1, spec-earth2-terrain 3.1) (lines 1167-1321)

| line | len | member | says |
|---:|---:|---|---|
| 1220 | 9 | `byte[] keptRelief(long tx, long ty)` | A tile's relief, kept (RELIEF_KEPT): shared, do not write into it. |
| 1231 | 5 | `public byte reliefAt(long x, long y)` | One plot's relief: its tile's (tileRelief()), from a kept tile; FLAT off the world, and for data with no slope layer. |
| 1243 | 8 | `public void tileRelief(long tx, long ty, byte[] out)` | One tile's relief, a byte a plot in rows (out[py x 32 + px], as tileTerrain()'s cover): the rule above, on the plots whose cover tileTerrain() draws dry. |
| 1258 | 10 | `public void tileGround(long tx, long ty, byte[] cover, byte[] reliefOut)` | (PLN2) A tile's cover and relief together, tileTerrain()'s and tileRelief()'s byte for byte, its cover drawn once: kept as tileRelief() keeps it (keptTile(), keptRelief()), so the caches stand as after the two calls. |
| 1274 | 47 | `private void drawRelief(long tx, long ty, byte[] cover, byte[] out)` | A tile's relief given its cover (the rule's tile copy): FLAT but on dry plots, and on those the nested classes over the relief noise. |

### THE LANDMASS OF A PLOT (ET5, 2026-10-25; the ET5 design, D2 to D4) (lines 1322-1557)

| line | len | member | says |
|---:|---:|---|---|
| 1357 | 1 | `public boolean hasLandmasses()` | Whether the data has the landmass layer (EarthData.hasRelief()): without it every plot's landmass is 0. |
| 1360 | 1 | `static boolean onLand(byte cover)` | Whether a plot of this cover class has a landmass: dry ground and ice, never water. |
| 1367 | 35 | `int resolvedCell(long g, long c)` | The landmass a plot of the layer's cell (row g, column c) belongs to when it is dry: the cell's own id, or - for a cell with no land - the nearest land cell's within LANDMASS_REACH (least dr squared + dc squared, the ... |
| 1404 | 9 | `int[] keptLandmass(long tx, long ty)` | A tile's landmass, kept (RELIEF_KEPT): shared, do not write into it. |
| 1415 | 28 | `private void drawLandmass(long tx, long ty, byte[] cover, int[] out)` | A tile's landmass given its cover: 0 on water and where the layer places nothing (see the section above), the plot's landmass on the rest. |
| 1448 | 8 | `public void tileLandmass(long tx, long ty, int[] out)` | One tile's landmass, an id a plot in rows (out[py x 32 + px], as tileTerrain()'s cover): 0 on water, off the world's square and for data with no landmass layer. |
| 1458 | 5 | `public int landmassAt(long x, long y)` | One plot's landmass: its tile's (tileLandmass()), from a kept tile; 0 off the world and for data with no landmass layer. |
| 1470 | 9 | `public int landmassOfPlot(long x, long y)` | A plot's landmass by its 15" cell alone, whether the plot is dry or water: the cell's own id, or the nearest land cell's within LANDMASS_REACH (resolvedCell(), the rule landmassAt() gives a dry plot), read at the plot... |
| 1487 | 11 | `int[] idsNear(long tx, long ty)` | The landmass ids a tile's plots can take, the non-zero ones ascending: those of the land cells under the tile's blend box widened by LANDMASS_REACH cells every way. |
| 1500 | 9 | `private static<V> void keep(Map<Long, V> memory, long key, V thing, int most)` | A thing kept in a memory that is cleared at its most, at normal priority for as long: a map keeps it under a lock of its own (EarthMemory). |
| 1517 | 4 | `int[] idsNearDrawn(long tx, long ty)` | idsNear() read from the cells, never kept: a harness's (LandmassCheck, AP2) beside idsNear(). |
| 1526 | 31 | `private long[] window(long tx, long ty)` | (PLN2) A tile's window of cells, as idsNear() reads it: rows gTop..gBottom (before the clamp to the planet) and columns cLeft..cRight counted on (they may run below 0 or past the last: the planet wraps); null where no... |

### (PLN2) a region's window of cells: whether its tiles can hold any landmass but one (lines 1558-1841)

| line | len | member | says |
|---:|---:|---|---|
| 1579 | 13 | `boolean nearOnlyByRegion(long tx, long ty, int id)` | (PLN2) Whether the IDS_REGION square of tiles round this one shows that the tile's window of cells (idsNear()) holds no landmass but `id`: true when the union of every window in the region holds none, false when it ho... |
| 1594 | 28 | `int[] regionIdsDrawn(long rx, long ry)` | (PLN2) A region's ids read from the union of its tiles' windows (window()), null where that union runs round the planet or past REGION_CELLS_MOST. |
| 1624 | 29 | `private int[] idsIn(long gTop, long gBottom, long cLeft, long cRight)` | The non-zero landmass ids, ascending, of the cells in rows g0..g1 (clamped to the planet) and columns c0..c1 counted on. |
| 1663 | 20 | `private byte reliefOf(Scratch s, double[] q, double x, double y, double lat, double lon, int stride, double dither)` | A point's relief at a stride, the rule's point copy (the regions' and the far views'): the shares at the point (Reader.shares(), a 15" cell's own land-weighted blend; from FAR_STRIDE the 4' block's - FarShares) agains... |
| 1689 | 7 | `byte pointRelief(long x, long y, byte cover)` | A plot's relief by the point rule at its centre, at a stride of one, given its cover: the rule's other copy (drawRelief() is the tile's) for a plot of dry cover, FLAT for any other. |
| 1703 | 8 | `double[] reliefShares(double lat, double lon, boolean far)` | The shares the tile and point rules draw against at a point (ET1): of the land there, at or above foothill, at or above steep and very steep (Reader.shares(): the four 15" cells' about it, weighted by each cell's land... |
| 1720 | 27 | `public void regionRelief(long x0, long y0, int stride, int n, byte[] out)` | A region's relief at a stride (World.regionRelief()'s contract), as regionTerrain() lays its cover: n x n pixels from plot (x0, y0), each `stride` plots wide, FLAT where the pixel's cover is not dry ground. |
| 1749 | 21 | `private void farShares(Scratch s, double lat, double lon, double[] out)` | The far shares of the slope at a point into out[0..2] (the 4' block it lies in, FarShares), the last tile read kept in hand. |
| 1781 | 60 | **type** `private static final class FarShares` | The slope's shares summarised for the far views (ET1): per 1-degree tile, built the first time a far pixel lies in it and kept, the land-weighted shares at or above foothill, steep and very steep of each FAR_BLOCK x F... |
| 1787 | 8 | `static FarShares of(EarthData d)` _(in EarthTerrain.FarShares)_ |  |
| 1797 | 7 | `byte[] blocks(EarthData d, int t)` _(in EarthTerrain.FarShares)_ | Tile t's blocks, three planes of (cpd / FAR_BLOCK)^2; null where the tile has no slope to speak of. |
| 1805 | 35 | `private static byte[] build(EarthData d, int t)` _(in EarthTerrain.FarShares)_ |  |

### RIVERS AND SMALL LAKES, PROJECTED: a 1-degree tile's, and a district's (lines 1842-1974)

| line | len | member | says |
|---:|---:|---|---|
| 1847 | 29 | **type** `private static final class Water` | Rivers' segments and small lakes in plots: each segment's ends, half-widths and box widened by them, each lake's centre and radius. |
| 1853 | 13 | `void addSeg(double ax0, double ay0, double bx0, double by0, double h0, double h1)` _(in EarthTerrain.Water)_ |  |
| 1867 | 8 | `void addLake(double x, double y, double r)` _(in EarthTerrain.Water)_ |  |
| 1885 | 25 | `private Water dataTile(int tile)` | A 1-degree tile's rivers and small lakes through the projection, kept: every run's segments as stored (one crossing the tile's edge is in each tile it touches), each half-width at least RIVER_MIN_HALF. |
| 1912 | 1 | `private static double halfWidth(int widthM)` | A river's half-width in plots from its width in metres: at least RIVER_MIN_HALF. |
| 1915 | 8 | `private Water water(long dx, long dy)` | A district's rivers and small lakes, kept: those of the 1-degree tiles within WATER_PAD_DEG of it whose reach touches it. |
| 1924 | 50 | `private Water districtWater(long dx, long dy)` |  |

### THE FAR VIEW'S NODES (0.7.119, batch E5; spec-earth 3, "Far views") (lines 1975-2349)

| line | len | member | says |
|---:|---:|---|---|
| 2049 | 10 | **type** `private static final class FarRivers` | A tile's rivers as a far node draws them: the runs of two vertices or more whose median width is `least` or more, in the order EarthData.rivers() gives them, each with its median, and `most`, the largest median over a... |
| 2055 | 3 | `FarRivers(double least, List<EarthData.Run> runs, int[] medians, int most)` _(in EarthTerrain.FarRivers)_ |  |
| 2087 | 3 | `public void farTerrain(long x0, long y0, int stride, int n, byte[] out)` | A far node's ground (spec-earth 3, "Far views"; MapTiles.nodeTerrain()): n x n pixels from plot (x0, y0), `stride` plots each. |
| 2097 | 8 | `public void farTerrain(long x0, long y0, int stride, int n, byte[] out, byte[] relief)` | ...and, where `relief` is not null, its relief beside it (ET1, spec-earth2-terrain 3.1): n x n bytes laid as `out` is, FLAT where the pixel's cover is not dry ground - the cover is the same byte for byte as without it. |
| 2116 | 3 | `public void farTerrain(Camera c, byte[] out)` | The far rule through a camera (0.7.132, batch E8; spec-globe 3.5): the camera's w x h pixels, each classed at its centre on the planet as a far node's are (classAt(), the camera's stride picking the layers and the oct... |
| 2128 | 9 | `public void farTerrain(Camera c, byte[] out, byte[] relief)` | ...and, where `relief` is not null, the relief of its pixels beside the cover (ET1, spec-earth2-terrain 3.1; w x h bytes laid as `out` is): on each pixel whose cover is dry ground, once the rivers and small lakes are ... |
| 2139 | 28 | `private void farTerrain(Camera c, byte[] out, byte[] relief, Scratch s)` | ...on this thread's scratch, whose chart (if the camera is one) is set. |
| 2172 | 83 | `private void strokeWater(Camera c, byte[] out, double[] q)` | The rivers and small lakes over a camera's pixels (farTerrain()): fresh water on every pixel that is not sea whose centre a river's stroke or a small lake's blob covers. |
| 2257 | 5 | `private static double unwrapped(double v, double ref, double wrap)` | A wrapped coordinate moved by whole turns to within half a turn of a reference: a river's next vertex across the grid's date line. |
| 2264 | 11 | `private boolean tileCorners(int t, double[] c, double rim)` | Tile t's four corners in plots into c (south-west, south-east, north-west, north-east, x then y), projected exactly: false - the tile's points then each projected - where the tile reaches past EarthProj.BLEND_MAX_LAT ... |
| 2277 | 8 | `private boolean place(double lat, double lon, boolean blended, double[] c, int t, double[] out)` | A point's plot in tile t: bilinear between the tile's corners where `blended` (tileCorners()), else projected; false off the planet. |
| 2287 | 4 | `private static boolean nearRim(double[] p, double rim)` | Whether a point in plots lies within RIM_M of the rim: `rim` metres or more from the spot. |
| 2299 | 19 | `private static void stroke(double ax, double ay, double bx, double by, double ha, double hb, Camera c, double xs, byte[] out)` | One river segment stroked onto a camera's pixels: every pixel not sea whose centre lies within the segment's half-width there, interpolated along it (onRiver()'s rule) - the camera's x units xs of its y units on the g... |
| 2320 | 17 | `private void blob(double lx, double ly, double r, Camera c, double xs, byte[] out, double[] q)` | One small lake drawn onto a camera's pixels: every pixel not sea whose centre its blob holds - inLake()'s rule, its noise at the camera's stride (at DITHER_STRIDE and up, at its mean: the lake's disc) - x scaled as st... |
| 2339 | 4 | `private static int first(double v, double o, double step, int n)` | The first pixel of a run (from `o`, `step` units each, n of them) whose centre is at `v` or past it, clamped to the run: n when none is. |
| 2345 | 4 | `private static int last(double v, double o, double step, int n)` | ...and the last whose centre is at `v` or before it: -1 when none is. |

### the camera: where the far rule's pixels lie on the planet (0.7.132, batch E8; spec-globe 3.5) (lines 2350-2932)

| line | len | member | says |
|---:|---:|---|---|
| 2375 | 66 | **type** `public abstract static class Camera` | Where the far rule's pixels lie on the planet, and where a river's vertex lands among them (0.7.132, batch E8; docs/studies/spec-globe.md 3.5). |
| 2381 | 10 | `Camera(int w, int h, int stride, double ox, double oy, double step, double unitM, double wrap)` _(in EarthTerrain.Camera)_ |  |
| 2393 | 1 | `public int width()` _(in EarthTerrain.Camera)_ | Its pixels across and down. |
| 2394 | 1 | `public int height()` _(in EarthTerrain.Camera)_ |  |
| 2397 | 1 | `public int stride()` _(in EarthTerrain.Camera)_ | The rule's stride: a pixel's ground, in plots. |
| 2400 | 1 | `public double pixelM()` _(in EarthTerrain.Camera)_ | Metres of ground a pixel stands for, down. |
| 2403 | 1 | `abstract boolean latLon(int px, int py, double[] ll)` _(in EarthTerrain.Camera)_ | Pixel (px, py)'s centre on the planet into ll; false off the planet (or off the plane's square), where it is drawn as sea. |
| 2406 | 1 | `abstract double x(int px)` _(in EarthTerrain.Camera)_ | Where pixel column px and row py stand for the rule's noise, in plots. |
| 2407 | 1 | `abstract double y(int py)` _(in EarthTerrain.Camera)_ |  |
| 2410 | 1 | `abstract double dither(int px, int py, double lat, double lon)` _(in EarthTerrain.Camera)_ | The dither at pixel (px, py), whose centre is (lat, lon): a number in [0, 1), or NaN where the forest is ranked through its noise. |
| 2413 | 1 | `abstract int[] tiles()` _(in EarthTerrain.Camera)_ | The 1-degree tiles whose rivers and small lakes may reach its pixels. |
| 2416 | 1 | `void tile(int t)` _(in EarthTerrain.Camera)_ | Ready to place tile t's vertices and small lakes. |
| 2419 | 1 | `boolean aim(int px, int py)` _(in EarthTerrain.Camera)_ | Ready for the noise at pixel (px, py) when a rule reads it away from latLon() (a small lake's fray); false where the pixel is not on the planet. |
| 2422 | 1 | `abstract boolean place(double lat, double lon, double[] xy, boolean river)` _(in EarthTerrain.Camera)_ | A point of tile t's - a river's vertex (`river`) or a small lake's - in the camera's units into xy; false where it is not drawn. |
| 2425 | 1 | `double xScale(double lat)` _(in EarthTerrain.Camera)_ | A unit's ground across over a unit's ground down, at a latitude: 1 but on the grid. |
| 2431 | 9 | `double[] shifts(double x0, double x1)` _(in EarthTerrain.Camera)_ | The whole turns a shape spanning x0 to x1 is drawn at: none but where x wraps (the grid's). |
| 2443 | 3 | `public Camera plane(long x0, long y0, int stride, int n)` | The city's plane's camera: a far node of n x n pixels from plot (x0, y0), stride plots each (MapTiles.nodeTerrain()). |
| 2448 | 50 | **type** `private final class Plane extends Camera` | The city's plane: the far node as it was drawn before the camera, the same arithmetic in the same order. |
| 2458 | 6 | `Plane(long x0, long y0, int stride, int n)` _(in EarthTerrain.Plane)_ |  |
| 2465 | 1 | `double x(int px)` _(in EarthTerrain.Plane)_ |  |
| 2466 | 1 | `double y(int py)` _(in EarthTerrain.Plane)_ |  |
| 2468 | 12 | `boolean latLon(int px, int py, double[] ll)` _(in EarthTerrain.Plane)_ |  |
| 2481 | 5 | `double dither(int px, int py, double lat, double lon)` _(in EarthTerrain.Plane)_ |  |
| 2487 | 1 | `int[] tiles()` _(in EarthTerrain.Plane)_ |  |
| 2489 | 4 | `void tile(int t)` _(in EarthTerrain.Plane)_ |  |
| 2494 | 3 | `boolean place(double lat, double lon, double[] xy, boolean river)` _(in EarthTerrain.Plane)_ |  |
| 2513 | 3 | `static { ... }` |  |
| 2521 | 3 | `public static int ditherLevel(double degrees)` | The dither level of a pixel `degrees` of latitude tall: the least whose cell, GLOBE_DITHER_DEG x 2^level, is no shorter than the pixel. |
| 2526 | 13 | `public static double globeDither(int level, double lat, double lon)` | The globe's dither at (lat, lon) at a level: its cell's hash, a number in [0, 1) - a function of the point and the level alone, not of the view, the city or its seed. |
| 2544 | 3 | `public Camera grid(int arcmin, int row0, int rows)` | A latitude-longitude grid's camera: rows row0 to row0 + rows - 1 of the planet at `arcmin` minutes a texel, every column (360 x 60 / arcmin), row 0 at the north pole - the planet's picture (GlobePicture). |
| 2555 | 45 | **type** `private final class Grid extends Camera` | The planet on a latitude-longitude grid: a pixel a texel, its centre the texel's; the rule's stride at least FAR_STRIDE, so each pixel reads the 4' far layers at its centre - at 4' its own cell of them (★E8); a vertex... |
| 2559 | 7 | `Grid(int arcmin, int row0, int rows)` _(in EarthTerrain.Grid)_ |  |
| 2567 | 1 | `double x(int px)` _(in EarthTerrain.Grid)_ |  |
| 2568 | 1 | `double y(int py)` _(in EarthTerrain.Grid)_ |  |
| 2570 | 5 | `boolean latLon(int px, int py, double[] ll)` _(in EarthTerrain.Grid)_ |  |
| 2576 | 1 | `double dither(int px, int py, double lat, double lon)` _(in EarthTerrain.Grid)_ |  |
| 2578 | 13 | `int[] tiles()` _(in EarthTerrain.Grid)_ |  |
| 2592 | 5 | `boolean place(double lat, double lon, double[] xy, boolean river)` _(in EarthTerrain.Grid)_ |  |
| 2598 | 1 | `double xScale(double lat)` _(in EarthTerrain.Grid)_ |  |
| 2608 | 3 | `public Camera globe(EarthProj.Ortho view, double kmPx, double viewW, double viewH, int sx0, int sy0, int w, int h)` | The globe's camera: pixels sx0 to sx0 + w - 1 across and sy0 to sy0 + h - 1 down of a view viewW x viewH pixels at kmPx km a pixel, orthographic round its centre with its roll (EarthProj.Ortho) - GlobeFrame's GROUND t... |
| 2613 | 38 | **type** `private class Globe extends Camera` | The globe round a view centre with a roll: a pixel's centre through the orthographic inverse, a vertex through the forward (hidden on the far side), the forest dithered by globeDither() at the pixel's scale. |
| 2618 | 3 | `Globe(EarthProj.Ortho view, double kmPx, double viewW, double viewH, int sx0, int sy0, int w, int h)` _(in EarthTerrain.Globe)_ |  |
| 2623 | 8 | `Globe(EarthProj.Ortho view, double m, int stride, double viewW, double viewH, double ox, double oy, int w, int h)` _(in EarthTerrain.Globe)_ | ...a pixel `m` metres, its rule's stride given (a chart's is not raised to DITHER_STRIDE), the first pixel at (ox, oy). |
| 2632 | 1 | `double x(int px)` _(in EarthTerrain.Globe)_ |  |
| 2633 | 1 | `double y(int py)` _(in EarthTerrain.Globe)_ |  |
| 2635 | 4 | `boolean latLon(int px, int py, double[] ll)` _(in EarthTerrain.Globe)_ |  |
| 2640 | 1 | `double dither(int px, int py, double lat, double lon)` _(in EarthTerrain.Globe)_ |  |
| 2642 | 1 | `int[] tiles()` _(in EarthTerrain.Globe)_ |  |
| 2644 | 6 | `boolean place(double lat, double lon, double[] xy, boolean river)` _(in EarthTerrain.Globe)_ |  |
| 2675 | 71 | **type** `private final class Chart extends Globe` | A chart's camera (MS3; GlobeFrame.chart()): node (nx, ny) of an anchor's chart - MapFrame.NODE_PX square pixels of `plots` x World.PLOT_M metres each, pixel (i, j)'s centre at (nx NODE_PX + i + 0.5) such pixels east a... |
| 2681 | 23 | `Chart(EarthProj.Ortho anchor, int plots, long nx, long ny, double fromUp, double bandRad)` _(in EarthTerrain.Chart)_ |  |
| 2706 | 21 | `boolean aim(int px, int py)` _(in EarthTerrain.Chart)_ | Aims the noise at the pixel: its point on the planet, planet-fixed, in plots; t, the share of the sphere's noise it reads (0 to 1, by its angle from the city); and, where t is under 1, its plot on the city's plane. |
| 2729 | 6 | `double noise(long[] os, double scale, double stride)` _(in EarthTerrain.Chart)_ | The aimed pixel's noise in the field `os` at `scale` (1, or the relief's RELIEF_SCALE) and a stride: the sphere's, blended in from the plane's at its plot within the band. |
| 2736 | 4 | `boolean latLon(int px, int py, double[] ll)` _(in EarthTerrain.Chart)_ |  |
| 2741 | 1 | `double x(int px)` _(in EarthTerrain.Chart)_ |  |
| 2742 | 1 | `double y(int py)` _(in EarthTerrain.Chart)_ |  |
| 2744 | 1 | `double dither(int px, int py, double lat, double lon)` _(in EarthTerrain.Chart)_ |  |
| 2757 | 3 | `public Camera chart(EarthProj.Ortho anchor, int plots, long nx, long ny, double fromUp, double bandRad)` | The camera of node (nx, ny) of the chart about an anchor (MS3): the far rule through the planet's own orthographic camera, true in shape, `plots` plots a pixel, MapFrame.NODE_PX pixels a side. |
| 2769 | 60 | `private int[] globeTiles(EarthProj.Ortho view, double m, double viewW, double viewH, double sx0, double sy0, int w, int h)` | The 1-degree tiles whose rivers and small lakes may reach a piece of the globe's screen: (NODE_EDGE_POINTS + 1)^2 points over the piece - those past the disc taken at its limb - give a box of latitude and its arc of l... |
| 2831 | 4 | `private static boolean inPiece(double[] xy, double m, double viewW, double viewH, double sx0, double sy0, int w, int h)` | Whether a point of the view's plane (metres) lies on the piece's pixels. |
| 2847 | 56 | `int[] nodeTiles(double x0, double y0, double side)` | The 1-degree tiles whose rivers and small lakes may reach a box of plots [x0, x0 + side)^2. |
| 2914 | 18 | `private boolean footprint(int t, double x0, double y0, double side)` | Whether 1-degree tile t, widened by WATER_PAD_DEG (the reach of its widest river past its edge), may reach a box of plots: its FOOTPRINT_POINTS x FOOTPRINT_POINTS points projected, their box widened by an eighth of it... |

### THE CELLS PASS AND THE SNAP (the world's build) (lines 2933-2952)

| line | len | member | says |
|---:|---:|---|---|
| 2938 | 14 | `void build()` | The cells pass and the snap, once (World.build() asks). |

### THE SEA'S DEPTH (0.7.121, batch E4; ET1, 2026-10-24: spec-earth2-terrain 7) (lines 2953-3105)

| line | len | member | says |
|---:|---:|---|---|
| 3005 | 11 | `public double depthAt(long x, long y)` | The sea's depth at a plot's centre, metres below its level (ET1, the study's 7): 0 where the plot is not the sea's (World.salt()), else the depth layer's metres there (EarthData.depthM()), at least SEA_LEAST_DEPTH_M, ... |
| 3022 | 4 | `public double depthOf(double lat, double lon)` | The depth layer's metres at a point of the planet (ET1 slice D; the globe's hover, which has a point and no plot): what depthAt() gives the plot there if it is sea - at least SEA_LEAST_DEPTH_M - whether or not the poi... |
| 3051 | 54 | `public void cellsPass()` | Each world cell's land and forest, as shares of its area (spec-earth 4): CELL_SAMPLES x CELL_SAMPLES points a cell, each read from the 4' far layers - its land the ground that is not sea, dry and lake (the generated w... |

### FIELD LAND AT A POINT (0.8.12, batch EG1; spec-earth2-terrain 8.5) (lines 3106-3423)

| line | len | member | says |
|---:|---:|---|---|
| 3120 | 25 | **type** `private final class FarReader` | Reads the 4' far layers at a point, keeping the bands it has inflated (a band of a layer is a row of degrees all round the planet): the cells pass's reader, and pointFieldWeights()'s - dry and wet, 0 to FAR_LEVELS each. |
| 3129 | 15 | `void read(double lat, double lon)` _(in EarthTerrain.FarReader)_ | The point's dry land and its lakes, in the layers' levels, left in dry and wet. |
| 3147 | 25 | **type** `private static final class PointWeights` | What a point contributes to each resource's field land: its land share (and oil's sea share on a province whose sea holds oil) times the multiplier there. |
| 3153 | 12 | `PointWeights(Geology geo)` _(in EarthTerrain.PointWeights)_ |  |
| 3167 | 4 | `double of(int k, int row, double lat, double lon, double pl, int levels)` _(in EarthTerrain.PointWeights)_ | Resource k's weight at a point in province `row`: `pl` the point's land share, `levels` its dry and lake levels added (FAR_LEVELS less them is the sea). |
| 3175 | 15 | `private PointWeights pointWeights()` |  |
| 3200 | 19 | `double[] pointFieldWeights(int cell, Resource r)` | The weights a cell's CELL_SAMPLES x CELL_SAMPLES points carry for a resource (EG1), in the cells pass's order - rows from the north, each from the west, j x CELL_SAMPLES + i - each the point's land (oil's with a sea t... |
| 3228 | 9 | `boolean fieldGround(Resource r, double x, double y)` | Whether a point (plot coordinates) is ground a resource's fields lie on (EG1): the province under it (Geology.provinceAt(), the patches in) gives the resource a multiplier above nought there (Geology.multiplierAt(), a... |
| 3239 | 1 | `public Geology geology()` | The geology of its data (Geology.of()): the provinces, their classes and multipliers. |
| 3248 | 5 | `double cellFieldLand(int cell, Resource r)` | A cell's FIELD LAND for a resource, as a share of its area (0.7.117): its 16 points' land each times the multiplier there (Geology.multiplier(), and since EG1 iron's at the point, Geology.multiplierAt()), oil's with a... |
| 3255 | 5 | `public int provinceAt(double x, double y)` | The province under a point in plot coordinates, its row in the data; 0 off the planet or in none. |
| 3262 | 1 | `public double cellsPassMs()` | How long the cells pass took, in ms (the last time it ran). |
| 3265 | 1 | `double cellLand(int cell)` | A cell's land, as a share of its area: the ground that is not sea (World.cellLandShare()). |
| 3268 | 1 | `double cellForest(int cell)` | A cell's forest, as a share of its area. |
| 3283 | 7 | `private void snap()` | THE SNAP (spec-earth 2): from the spot's plot - the projection's centre is the corner of four, and this is the one south-east of it, (SIDE/2, SIDE/2) - the nearest plot that passes the founding's test 1, buildable gro... |
| 3299 | 27 | `public long[] siteNear()` | The snap's answer without the cells pass (0.7.121, batch E4: the founding card's first question, and Random spot's test): {x, y, plots tested}, x and y -1 when no plot within SNAP_PLOTS passes - a spot in the sea, or ... |
| 3328 | 9 | `boolean siteBuildable(long px, long py)` | The founding's test 1 at plot (px, py) (ET2: buildable ground, spec-earth2-terrain 3.4): it and eight points World.SITE_DRY_PLOTS round its centre are ground a building may stand on - dry, and flat or foothill (World.... |
| 3339 | 4 | `private boolean buildable(long x, long y)` | Whether plot (x, y) is ground a building may stand on: its cover is dry, and its relief - read only where it is - flat or foothill. |
| 3351 | 24 | `long[] snapGround()` | What the snap's disc holds when it found no site (ET2): {dry plots, and of them the steep and very steep} within SNAP_PLOTS of the spot, counted plot by plot from the tiles drawn for them - what tells a spot among ste... |
| 3383 | 28 | `long[] siteBeyond()` | The nearest buildable ground past a snap that found none (ET2, spec-earth2-terrain 3.4): {x, y} of the nearest spot that passes the founding's test 1 (siteBuildable()) on a lattice of BEYOND_STEP plots from the spot, ... |
| 3413 | 1 | `long siteX()` | The founding site, as a plot: the snap's. |
| 3416 | 1 | `long siteY()` | ...and its row. |
| 3419 | 1 | `int siteTests()` | How many plots the snap tested. |
| 3422 | 1 | `public static long spotPlot()` | The plot the snap starts from: the spot's, (SIDE/2, SIDE/2). |

