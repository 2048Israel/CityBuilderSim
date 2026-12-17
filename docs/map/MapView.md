# MapView.java - 7,226 lines · 372 methods · 84 constants · interface

`ham/citybuildersim/ui/MapView.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The city map on screen: one Canvas the land office shows small, 600 x 400, and Expand lays over the window to pan and zoom, drawn from the model's map by levels of detail - painted tiles a few at a time each frame, the far nodes from the world's ground and the district pictures (0.7.128), and expanded on the real Earth a globe (0.7.135) - with the city's block lines, its edge, its offers hatched and numbered by place, and its deposits over it, a scale bar, and what is under the pointer.
> 
> WHY THIS EXISTS (0.7.61, batch J4; the project's spec-land.md 2.6 and
> 2.8). Jerus: click a side to see its ten offers (six since 0.7.67), the
> map always in view in the land office, an Expand that fills the window
> and pans and zooms.
> The model's map (CityMap, J3 and J3b) counts the city's buildings by
> district and paints any tile from them; this draws it. What it draws by -
> the transform, the level of detail, the tiles a screen asks for, what a
> click picks, a tile's stamp - is arithmetic in the model's package
> (MapFrame, LandMap, MapTiles), which MapCheck holds; this class is the
> toolkit's half, checked by eye on the PC.
> 
> TWO VIEWS, ONE CANVAS AND ONE SET OF CACHES (spec-land 2.6): the small map
> opens on the city's ground with MapFrame.OPENING_MARGIN round it and stays
> there (star: the page scrolls under the wheel, so the small map neither
> pans nor zooms; a click selects a side or an offer, a hover names what is
> under the pointer and lights an offer). Expand moves the canvas
> into UserInterface's pane over the window (City History's, 0.7.23; since
> MS1 under the window's own header, which stays in view - the clock, the
> money block, the five tiles - rather than over it): a drag from anywhere
> but ground that may be picked pans (an offer's free ground, a block that
> may be picked or is, BL1; and a right or middle drag from
> anywhere), the wheel zooms by MapFrame.ZOOM_STEP a notch at the pointer,
> + and - zoom, 0 fits, Esc closes, and since 0.7.135 W, A, S and D pan
> (the arrows stay the clock's speed, as on City History's full screen);
> a legend and a hover
> card (the ground, whose it is - the centre, a purchase, an offer and its
> price - the fields and their tonnes, and at L0 the building or road; on
> Earth, since 0.7.119, how far and which way from the nearest place, and
> the geologic province: LandMap.earthWords()).
> 
> PAINTING IN THE BACKGROUND ON THE FX THREAD (spec-land 2.6): each frame
> paints the tiles in view that have no picture, or whose stamp moved, from
> the middle out, for at most FRAME_MS; a tile not painted yet shows another
> level's picture of it meanwhile, the coarser first. A month, or a
> purchase, changes the map's version (MapTiles.version()); the view then
> stamps the tiles it shows again, and repaints only those whose stamp moved;
> the far nodes, since batch UP3, only those whose key moved
> (MapTiles.nodeKey()), and the minimap's stamp at most every
> MiniMap.STAMP_EVERY_MS, from its kept layers.
> 
> OFF THE FX THREAD, ONLY ARITHMETIC (the orchestrator's brief): CityMap is
> not thread-safe, so the first draw of a city's map is a draft - the land
> copied, the counts as they stood (Game.mapDraft()) - drawn on WORKER and
> kept back on the FX thread (Game.adoptMap()); the far nodes' ground is
> read from the world (MapTiles.nodeTerrain(), World is safe) on WORKER and
> coloured on the FX thread; and since 0.7.88 (batch RD2) the district plans
> the tiles are painted from: a tile whose plans are not drawn
> (MapTiles.ready()) hands out their jobs (MapTiles.jobs(): the inputs read
> here, the ground read and the plan drawn on WORKER, in order) and shows
> another level's picture until they come back and are kept here
> (CityMap.adopt()); and since 0.7.128 (batch MM1) the far nodes' district
> pictures, drawn with those plans: a node drawn without a picture it would
> sample (MapTiles.nodePixels()) hands out its district's plan jobs
> (CityMap.pictureJobs()) while the view's districts fit what the map keeps
> (MapTiles.picturesFit()), the frame's in one task on WORKER, and is drawn
> again once they are kept. Nothing on WORKER touches a node of the scene.
> 
> THE OVERLAY ON THE BLOCK GRID (0.7.69, batch M5; the project's
> ... (142 more lines in the source)

**Uses:** [Palette](Palette.md) (137), [MapFrame](MapFrame.md) (127), [LandMap](LandMap.md) (76), [NationsMap](NationsMap.md) (56), [Kept](Kept.md) (52), [Game](Game.md) (48), [GlobeFrame](GlobeFrame.md) (48), [CityLand](CityLand.md) (47), [World](World.md) (43), [CityMap](CityMap.md) (33), [MapTiles](MapTiles.md) (28), [LandReads](LandReads.md) (24), [LandMarket](LandMarket.md) (24), [LandParcel](LandParcel.md) (22), [GlobePicture](GlobePicture.md) (20), [TradeLanes](TradeLanes.md) (19), [HarbourYard](HarbourYard.md) (17), [CameraPath](CameraPath.md) (15), [ShipShapes](ShipShapes.md) (14), [Nations](Nations.md) (14), [ReplayCamera](ReplayCamera.md) (14), [BoatSchedule](BoatSchedule.md) (13), [TrainSchedule](TrainSchedule.md) (13), [TilePainter](TilePainter.md) (12), [MapRead](MapRead.md) (12), [QuayCrane](QuayCrane.md) (12), [CityShore](CityShore.md) (11), [DepositMarks](DepositMarks.md) (10), [CallPartners](CallPartners.md) (10), [TruckSchedule](TruckSchedule.md) (10)... and 38 more

**Used by (21):** [AlertsBench](AlertsBench.md), [Arrival](Arrival.md), [BottomConsole](BottomConsole.md), [FirstHourBench](FirstHourBench.md), [FoundingScreen](FoundingScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FundingBench](FundingBench.md), [GoalCard](GoalCard.md), [InputTimeline](InputTimeline.md), [LandScreen](LandScreen.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapWaitBench](MapWaitBench.md), [NeedsBar](NeedsBar.md), [NeedsBench](NeedsBench.md), [PagePictures](PagePictures.md), [RankingsScreen](RankingsScreen.md), [ReplayMode](ReplayMode.md), [ReplayMoveProbe](ReplayMoveProbe.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 420 | · what it draws from |
| 493 | · what the player is doing |
| 505 | · MWT2: complete Earth reads handed back for the current input |
| 589 | · buying from the map (0.7.137, batch M6) |
| 616 | · the boats (0.7.97) |
| 674 | · the globe (0.7.135, batch E9) |
| 882 | A FRAME OF THE CLOCK (tick()) |
| 1374 | THE DRAWING |
| 1446 | THE BUILDINGS (UX5, 2026-11-30; docs/queue/UX5.md) |
| 1501 | · UXM1: the traffic lens and The chain's call-outs (MapLenses), beside what a page lights |
| 1577 | THE WORLD LINE (0.8.1, batch FR0; spec-freight 4.1, D13) |
| 1662 | THE BOATS (0.7.97, batch O13) |
| 1771 | · the harbour's quay and its boats alongside (HB1, 2026-11-08) |
| 1800 | · the harbour's yards, their stock and the quay's rail (HB2, 2026-11-09) |
| 1884 | · the quay's crane (HB2, 2026-11-09) |
| 1951 | THE TRAINS (0.8.2, batch FR1; spec-freight 4.4, D16) |
| 2021 | · a boat or a train names its partner (WN7) |
| 2101 | · the trucks (0.8.8, batch FR5; spec-freight 4.7, D21; whole trips since FR9) |
| 2362 | · the zones by district (0.8.0, batch I14; spec-zoning 4: "the map tints a zone's districts") |
| 2389 | · the ground no port links (ET5, slice D; the ET5 design, section 5) |
| 2964 | THE GLOBE (0.7.135, batch E9; docs/studies/spec-globe.md 3) |
| 3820 | · the hover's quote lifecycle (WN5d) |
| 3866 | · the keys (0.7.135; spec-globe 3.11) |
| 3908 | THE POINTER AND THE KEYS |
| 4253 | BUYING FROM THE MAP (0.7.137, batch M6; docs/studies/spec-earth.md 3) |
| 4356 | · (LND1-B) Quick picks, unified block set, and Land office panel sync |
| 4913 | THE NATIONS AND THEIR BORDERS (WN2; docs/studies/spec-nations.md 6.1, 8) |
| 5153 | · the city's trade (WN3) |
| 5230 | · the map layers (LND1-B: driven from Frame's bottom-right layers menu on every page) |
| 5266 | · the legend |
| 5294 | · drawing |
| 5564 | · the pointer |
| 5605 | · the card |
| 5762 | EXPAND: THE MAP OVER THE WHOLE WINDOW |
| 6245 | REPLAY: CINEMATIC (TR1, 2026-10-31) |
| 6315 | REPLAY: THE CAMERA, THE PAINT BUDGET AND THE QUICK STEP (TR1, 2026-10-31) |
| 6493 | · the move loaded before it runs (CM1) |
| 7027 | · CM1: what a camera move shows unpainted (MoveTally) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 249 | `MapView.SMALL_W` | `600, SMALL_H = 400` | The land office's small map, in pixels (spec-land 2.8). |
| 252 | `MapView.FRAME_MS` | `8` | The most a frame spends painting tiles, in ms (spec-land 2.6): about 40 tiles at the design's 0.19 ms each. |
| 255 | `MapView.CLICK_SLOP` | `5` | A press that moves less than this many pixels is a click, not a drag: 5 (the mockup's). |
| 258 | `MapView.FIELDS_MOST` | `4000` | The most deposits marked in the far views: 4,000 - far more than a city's land and offers hold (Jerus's: a few dozen fields)... |
| 261 | `MapView.FIELD_CELLS_MOST` | `64` | ...and none once its land and offers span more than this many world cells (star): 64, a box about 490 km across - a city of billions spans a continent, where a dot a field would be the world's iron, not the city's. |
| 264 | `MapView.PANE_TOP` | `14, PANE_SIDE = 22, PANE_BOTTOM = 12` | The expanded pane's padding, as City History's full screen lays it (top, right, bottom, left)... |
| 267 | `MapView.PANE_HEAD` | `36` | ...and its head line's height with the gap under it. |
| 270 | `MapView.DRAFTS_MOST` | `3` | Drafts a city may fail to keep before its map is drawn on the FX thread instead: 3. |
| 276 | `MapView.BOAT_GAME_MONTHS` | `BoatSchedule.MONTH_SECONDS / UserInterface.SECONDS_PER_MONTH` | Game months a boat-month spans (0.7.97): BoatSchedule.MONTH_SECONDS over UserInterface.SECONDS_PER_MONTH, 12 - so at 1x a month of ships plays as the research's 60 s (Q8), at every speed in step with the game's clock,... |
| 279 | `MapView.LANE_BAND_ALPHA` | `0.10, LANE_BAND_PX = 8` | A lane's band: the import blue at 10%, 8 px wide (mockup 3's trade lanes, quieter: the playtest's 23 lanes overlap)... |
| 282 | `MapView.LANE_DASH_ALPHA` | `0.45` | ...and its dashes, the blue at 45%, 5 px on and 6 off (mockup 3's). |
| 285 | `MapView.HIT_PX` | `4` | How near the pointer must be to a boat's hull or a train's vehicle, in pixels, for its label to show (WN7): 4. |
| 288 | `MapView.HIT_ALPHA` | `0.3` | A boat or a vehicle fainter than this, out in the abyss or past the world line's far end, is not named (WN7): 0.3. |
| 291 | `MapView.LABEL_OFF_PX` | `10` | A boat's or a train's label stands this many pixels off it, up and to the right, or the other way where the view's edge is in the road (WN7): 10. |
| 297 | `MapView.WORKER` | `new Worker(new LinkedBlockingQueue<>(), r -> { Thread t = new Thread(r, "city...` | The one thread the view's arithmetic runs on away from the screen: the first draw of a map, the far nodes' ground, the district plans (0.7.88) and their pictures (0.7.128) - and since 0.7.134 the minimap's (MiniMap), ... |
| 317 | `MapView.Worker.OPEN` | `new java.util.concurrent.atomic.AtomicLong()` | The jobs handed to any Worker and not yet done: one comes in at execute(), and goes once its end has reached the FX thread (afterExecute()) or when shutdownNow() drops it unbegun. |
| 382 | `MapView.Worker.IDLE_S` | `10` | How long a page's own worker's thread outlives its last job (s): newSingleThreadExecutor() ended it with its page. |
| 391 | `MapView.QUOTES` | `Worker.named("land-quote", Thread.MIN_PRIORITY, false)` | The thread a hover's block is quoted on (WN5b): its own, not WORKER's, because one quote can take seconds at a big level near a foreign coast and would hold the map's own jobs (plans, nodes, the minimap) behind it. |
| 592 | `MapView.DRAFTS` | `Worker.named("land-drafts", Thread.MIN_PRIORITY, false)` | Pick measurements have their own queue: a slow hover cannot hold the clicked block behind it (WN5c). |
| 645 | `MapView.YARD_IMAGES_KEPT` | `256` | The most yard pictures kept at once (HB2): each is one box of pixels, so the cap bounds what a pan over a big harbour holds. |
| 647 | `MapView.YARDS_A_FRAME` | `12` | The most new yard pictures painted in one frame (HB2): a first frame over a big harbour paints them over several, the rest left as the tile drew them. |
| 703 | `MapView.MODE_PICTURE` | `0, MODE_GROUND = 1, MODE_FADE = 2` | How the globe's picture was drawn: the planet's picture, the GROUND tier, or the plane's nodes alone for the crossfade. |
| 760 | `MapView.DRAWING` | `"Drawing the city's map…"` | The note while the map is drawn away from the screen. |
| 763 | `MapView.EXPAND_TIP` | `"The map under the window's header: drag along the city's edge to pick the ex...` | The Expand button's tooltip (since MS1 it says the drag picks; since BL1 the ground it picks is the player's own: a drag along the city's edge picks the exact ground, one from elsewhere pans). |
| 767 | `MapView.HINT` | `"drag along the city's edge to pick the exact ground · drag elsewhere to pan"` | The expanded map's hint, at the right of its head: since 0.7.137 how to buy (spec-earth 3.1, "its hint becomes"), since MS1 by a click or a drag, since BL1 of the exact ground - blocks of the city's grid, the offers i... |
| 770 | `MapView.KEYS_TIP` | `"Click an offer to open its card beside it, or a free block along the city's ...` | ...the hint's tooltip: every key and gesture the expanded map takes - the panning and zooming the hint said until 0.7.137, and the buying since. |
| 2273 | `MapView.OFFER_EDGE` | `"#f6a6c9"` | The offers' pink: the mockup's band edge (rgba(246, 166, 201)). |
| 2276 | `MapView.BLOCK_LINE_ALPHA` | `0.08` | The block lines' white, its alpha: 0.08 (0.7.69, star) - faint, so the ground under them reads first; at 0.08 a line shows on the dimmed world and on the city's own ground alike (the M5 renders). |
| 2279 | `MapView.EDGE_ALPHA` | `MapTiles.EDGE_ALPHA` | The city's edge's white, its alpha: 0.55, as since 0.7.61 - the far nodes' too (MapTiles.EDGE_ALPHA, 0.7.128). |
| 2282 | `MapView.WORLD_LINE_ALPHA` | `LandMap.WORLD_ALPHA` | The world line's opacity (spec-freight 4.1: "faded, to the edge of the view"): the model's dial, LandMap.WORLD_ALPHA, so the line and its legend swatch are one. |
| 2695 | `MapView.DASH_ON` | `5, DASH_PERIOD = 9` | A run's dashes: 5 px on and 4 off, as the offers' edge has been drawn since 0.7.61. |
| 2756 | `MapView.PICKED_ALPHA` | `0.22` | The tint of a picked offer's ground and of picked blocks: the building pink at 0.22 (the picked offer's since 0.7.137). |
| 2813 | `MapView.NEW_TAG` | `"NEW"` | The words under an offer's number on the expanded map while it is NEW (0.7.137, board 6): the office's tag (LandScreen.isNew()), in the building pink. |
| 2875 | `MapView.ICON_EDGE` | `Color.rgb(11, 17, 24, 0.85), ICON_DARK_INK = Color.rgb(11, 17, 24)` | An icon's edge, the dots' dark (11, 17, 24) at 0.85, and the mark written dark on a light colour: the same, whole. |
| 2969 | `MapView.DIMMED` | `GlobePicture.colours(true)` | The ground's colours on the globe, by code - a class and its relief (ET1 slice D): the world off the city's land dimmed, as the far nodes dim it (GlobePicture.colours()). |
| 2972 | `MapView.PIECE_PX` | `MapFrame.NODE_PX` | A GROUND-tier piece past the plane, in pixels a side: 128, a far node's (MapFrame.NODE_PX) - 9 to 50 ms on the worker from 0.48 to 7.3 km a pixel (E9's probe on the full file). |
| 2975 | `MapView.RING_PX` | `6` | The city's ring on the globe, its radius in pixels: 6, the founding globe's site mark's arms (FoundingScreen, 6 px each way). |
| 2978 | `MapView.NODE_SAMPLE_PX` | `16` | The screen is sampled every this many pixels for the part of it the plane draws (globeNodes()): 16, an eighth of a node - the part's edge found to 16 px, and padded by as much. |
| 3023 | `MapView.PICTURE_NOTCHES` | `4` | The planet's picture is asked for this many notches of the wheel before the plane hands over to the globe: 4, about two and a half times closer in than the handoff. |
| 3026 | `MapView.PICTURE_KM` | `GlobeFrame.HANDOFF_KM / Math.pow(GlobeFrame.ZOOM_STEP, PICTURE_NOTCHES)` | The plane's scale, km a pixel, from which the picture is asked for: PICTURE_NOTCHES notches under GlobeFrame.HANDOFF_KM. |
| 3046 | `MapView.ZOOMED_OUT` | `1.01` | How much over the scale the map opened at is zoomed out (pictureUp()): 1.01, a rounding's worth and under the least notch. |
| 3159 | `MapView.CHART_NODE_OFFSET` | `1L<<19` | A chart node's indexes run negative west and north of the chart's anchor: this many are added to each to key it. |
| 3527 | `MapView.DRAWING_EARTH` | `"Drawing the Earth…"` | The note while the planet's picture is made, the first time an Earth map is expanded. |
| 3655 | `MapView.BLOCK_LINE_SAG_PX` | `0.25` | The most the camera may bend a block line from its chord before the line is split in two, in pixels: a quarter (the line is drawn a pixel wide, so a quarter is not seen). |
| 3658 | `MapView.BLOCK_LINE_SPLITS` | `6` | ...and how many times a line is split at most: 6 (64 pieces - far more than the 64 px a line bends by at the widest near scale 12,000 km from the city needs). |
| 3785 | `MapView.CLICK_TO_DROP` | `"Click to drop · Enter buys"` | The hover card's last line over a block that is picked already (LND1-B), in blue: click drops it, Enter buys. |
| 3786 | `MapView.CLICK_TO_DROP_PRICING` | `"Click to drop"` |  |
| 3787 | `MapView.CLICK_TO_ADD` | `"Click to add · drag to pick more"` |  |
| 4208 | `MapView.CLICK_TO_BUY` | `"Click to buy it here"` | The hover card's last line over an offer on the expanded map (kept for hint styling). |
| 4245 | `MapView.CARD_FIELDS` | `LandMap.CARD_FIELDS` | The most fields a hover card lists: 3 (LandMap.CARD_FIELDS since 0.7.135). |
| 4289 | `MapView.CARD_GAP` | `14` | The card stands off its offer's box by this many pixels: 14, as the hover card stands off the pointer (showCard()). |
| 4292 | `MapView.CARD_MARGIN` | `10` | ...and at least this far inside the view: 10, the hover card's (showCard()). |
| 4295 | `MapView.BOX_FILL_ALPHA` | `0.12` | The box's fill (B7), the offers' pink at this alpha: 0.12 (star M6) - under the lit offer's 0.34 and the picked one's 0.22 (overlays()), so the offers under the box read through it. |
| 4934 | `MapView.NATIONS_TIP` | `"A dot at each nation's largest port or city, by its output; its name, output...` | The Nations chip's tooltip (WN2). |
| 4938 | `MapView.BORDERS_TIP` | `"The nations' borders, dashed white, at the far views; up close only where on...` | ...and the Borders chip's. |
| 4941 | `MapView.RESOURCES_TIP` | `"The deposits: zoomed out, an icon at each one in its resource's colour with ...` | ...and the Resources chip's (LM1): what it shows, on every world, and how wide the map may be for it. |
| 4953 | `MapView.TRADE_SELL_WORDS` | `"What we sell, a month", TRADE_BUY_WORDS = "What we buy"` | The legend's words for the two kinds of route (the board's, less its "it"). |
| 4956 | `MapView.TRADE_ALPHA` | `0.78` | A route's colours: the business violet for what we sell and the ore's sand for what we buy (Palette's), at the board's stroke opacity, .78. |
| 4957 | `MapView.TRADE_SELL` | `Color.web(Palette.BUSINESS, TRADE_ALPHA), TRADE_BUY = Color.web(Palette.ORE, ...` |  |
| 4960 | `MapView.ARROW_LEN_PX` | `34` | A generated world's arrow is this many pixels long from its tip inward... |
| 4963 | `MapView.ARROW_HEAD_PX` | `9, ARROW_HEAD_WIDE_PX = 3` | ...with a head this many pixels long, and this much wider than the shaft either side. |
| 4966 | `MapView.NO_FIGURES` | `new double [ 0 ]` | A stand-in for a feed that gave no figures. |
| 4969 | `MapView.LABEL_NAME_PX` | `11` | A dot's label, the name: sans semibold, 11 px (the board's .lbl)... |
| 4972 | `MapView.LABEL_FIGURES_PX` | `9.5` | ...and the figures under it, mono, 9.5 px (the board's .lbl2). |
| 4975 | `MapView.DOT_EDGE_PX` | `1.2` | A dot's edge, in pixels: 1.2, in NationsMap.DOT_EDGE_ARGB (the board's). |
| 4978 | `MapView.HALO_PX` | `3, HALO_ALPHA = 0.75` | A label's halo, drawn under its words: 3 px wide in NationsMap.DOT_EDGE_ARGB at 0.75 (the board's .lbl stroke). |
| 4981 | `MapView.WIDTHS_MOST` | `600` | The widths of label words kept, by string (the names never change and the figures change once a year): the 600 most recently used. |
| 4984 | `MapView.NATION_CARD_W` | `330` | A nation's card is this wide, in pixels: 330 (the board's .card)... |
| 4987 | `MapView.NATION_CARD_GAP` | `4` | ...and its head, its distance line and its rows stand this many pixels apart: 4. |
| 5356 | `MapView.ROW_BAND_PX` | `AlertRow.TOP + AlertRow.MARK + AlertRow.GAP` | How far down the map the alert row's band runs: a label's top is kept below it (AlertRow's marks stand over the map there, with the figure under each icon), held with no alert up too, as MapCards.TOP is. |
| 6087 | `MapView.LEGEND_ROWS` | `17` | Rows a column of the legend holds: 17, its 52 entries in three columns and the first row of a fourth, and the zones set after them (since 0.8.2 the train, 51 in three columns before; since 0.8.1 the transport class, t... |
| 6090 | `MapView.SHIP_SIZE_WORDS` | `"Ships are drawn 1.6\u00d7 their size until 6 px a plot"` | The legend's line under the boats' entries (0.7.97; the research's 4.4, mockup 3's legend). |
| 6093 | `MapView.TRUCK_WORDS` | `"Trucks: one per %s"` | The legend's line for the trucks (0.8.8, batch FR5; spec-freight 4.7): "Trucks: one per 12 loads", the unit's words filled in by trucksWords(). |
| 6101 | `MapView.TRACK_ENTRY` | `LandMap.TRACK_ENTRY` | The legend's unmade streets (0.7.88; spec 5): a street the city has bought no road for - the model's words since 0.7.135. |
| 6119 | `MapView.LEGEND_NOTE_WIDTH` | `300` | The legend's note's widest, in pixels: the legend's own width at most, so it wraps under the entries. |
| 6174 | `MapView.LEGEND_FOLD_WORDS` | `"· click to fold"` | The head line's words after its chevron and "Legend" (the board's .lh). |
| 6334 | `MapView.REPLAY_FRAME_MS` | `24` | The most a frame spends painting tiles in a replay, in ms: 24 - a replay computes no month, so a frame's whole share is the picture's, and a view reached by the camera comes in over two or three frames, not eight. |
| 6337 | `MapView.CAMERA_PAUSE_S` | `0.25` | A gap between two camera frames longer than this, in seconds, is not time the camera moved in: 0.25 - the pump stops when the view is idle and a glide or a fly must not find the minutes gone by in its first frame. |
| 6508 | `MapView.STUCK_S` | `2` | How long the worker may sit idle while a view of the load still lacks something before the load passes it, in seconds: 2 - a far node or chart the worker cannot ground never comes back, and the load is not held by it;... |
| 6511 | `MapView.LOAD_MAX_S` | `120` | The overall seconds allowed for a replay move to load, including busy worker time: 120 leaves room for CM2's whole-disc and multi-month loads. |
| 6514 | `MapView.LOAD_HEAP_SHARE` | `0.8` | The share of the heap still available at a load's start that it may add before stopping: 0.8 leaves headroom even for a city already using most of the heap. |
| 6517 | `MapView.LOAD_WORDS_PX` | `28` | The height of the words written over the map while a move loads or waits for its click, in pixels: 28. |
| 6742 | `MapView.NO_MOVE` | `new MoveLoad(0, 0, false, null)` | A move with nothing passed and nothing kept, for viewSettled(). |
| 7060 | `MapView.MoveTally.WHERES` | `{ "L0", "L1", "L2", "FAR", "GROUND", "PICTURE" }` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 273 | `static Game.MapDraft drafting` | The draft of the city's map on WORKER, this view's or the minimap's (0.7.134), until it comes back: the other waits for it rather than draw the same map aside twice. |
| 315 | `private final java.util.concurrent.atomic.AtomicLong asked` |  |
| 393 | `private final UserInterface ui` |  |
| 394 | `private final Picker picker` |  |
| 395 | `private final Runnable onClose` |  |
| 396 | `private final Canvas canvas` |  |
| 397 | `private final StackPane smallBox` |  |
| 398 | `private final Label readout` |  |
| 399 | `private final MapFrame small` |  |
| 400 | `private MapFrame big` |  |
| 402 | `private boolean expanded` | The canvas is in the big pane and the big pane is on the frame's ground (UX2): grounded(), with the land office's tools (landTools) or plain. |
| 404 | `private boolean landTools` | The land office's tools are on the grounded map: its head, the card, the buy box, the picks and the canvas's focus - what Expand opened until UX2. |
| 406 | `private boolean bigOpen` | The big view has been opened on the city (openBig()) since the last forget(): the ground keeps its centre and zoom from one page to the next. |
| 408 | `private boolean legendOut` | The legend out (Frame's legend button): hidden on the ground until it is asked for. |
| 410 | `private boolean covered` | The wide sheet is over the map (Frame.place(), cover()): the pump draws nothing from time alone. |
| 412 | `private boolean groundWatched` | The ground's size listeners are in (watchGround(), once). |
| 414 | `private VBox bigPane` |  |
| 415 | `private StackPane bigBox` |  |
| 416 | `private VBox legendBox` |  |
| 417 | `private String plainStyle` |  |
| 418 | `private VBox card` |  |
| 422 | `private CityMap shownMap` |  |
| 423 | `private volatile MapTiles tiles` | (TR1) volatile: WORKER's queue skips the plans of a map a replay has stepped past (ask()) |
| 424 | `private Game.MapDraft draft` | (TR1) volatile: WORKER's queue skips the plans of a map a replay has stepped past (ask()) |
| 425 | `private int draftsFailed` |  |
| 426 | `private long version` |  |
| 427 | `private long fittedFor` |  |
| 429 | `private long farRecoloured` | How many far nodes have been coloured (batch UP3): a node whose version moved but whose key did not (MapTiles.nodeKey()) is not counted. |
| 430 | `private final TilePainter.Input in` |  |
| 431 | `private int[] buffer` |  |
| 435 | `WritableImage image` |  |
| 436 | `long stamp, version` |  |
| 438 | `long key` | A tile's key (MapTiles.tileKey(), batch UP5) at the moment `stamp` was taken, and whether it was: while the key holds the stamp does, and the tile's inputs are not read again. |
| 439 | `boolean keyed` |  |
| 440 | `byte[] ground` |  |
| 442 | `byte[] relief` | The node's relief beside its ground (ET1 slice D): null on a generated world, whose ground is all flat. |
| 443 | `boolean partial` |  |
| 444 | `long pictures` |  |
| 446 | `int[] pixels` | A far node's colours as drawn (0.7.135): what the globe reprojects near the city. |
| 451 | `long most` |  |
| 453 | `long evicted` | How many pictures this level has let go for want of room, since it was made (CM1: the camera tally's evictions). |
| 455 | `boolean pinned` | Whether a replay's loaded move holds this level whole (CM1): nothing is let go for room until it is taken off (MapView.pin()). |
| 474 | `private final Pictures l0small` |  |
| 476 | `private final Set<Long> nodesAsked` |  |
| 482 | `private final Pictures charts` | The globe's chart nodes (MS3; GlobeFrame.chart()) kept as the plane's far nodes are - their colours (Img.pixels), classes and relief (for the hover) - and those asked of WORKER and not back. |
| 483 | `private final Set<Long> chartsAsked` |  |
| 485 | `private final Set<CityMap.District> picturesAsked` | The districts whose pictures' jobs are on WORKER (0.7.128), and those the far nodes drawn this frame lacked. |
| 488 | `private final DepositMarks.Near nearFields` | The deposits the middle views dot, and the land they were found for (DepositMarks.Near). |
| 491 | `private final DepositMarks.Search farFields` | ...and (LM1) those the FAR view's icons are drawn from: found for a box twice the view and kept until the view leaves it (DepositMarks.Search), thinned each frame. |
| 495 | `private int side` | the side the office shows, and the offer picked |
| 496 | `private int litSide` | the side the office shows, and the offer picked |
| 497 | `private int overSide` | a row hovered in the office |
| 498 | `private double pressX, pressY, lastX, lastY, moved` | the offer under the pointer |
| 499 | `private boolean pressed` |  |
| 501 | `private javafx.scene.input.MouseButton pressButton` | The button the press was made with (MS1): only the primary clicks or draws a box; the others pan. |
| 503 | `private double[] hoverAt` |  |
| 507 | `private LandReads landReads` |  |
| 508 | `private World.Key readsWorld` |  |
| 509 | `private final LandReads.Purchase purchaseReads` |  |
| 510 | `private final MapRead<LandReads.Point> pointerRead` |  |
| 511 | `private final MapRead<List<String>> globeRead` |  |
| 512 | `private final MapRead<LandReads.Offers> offerRead` |  |
| 513 | `private final MapRead<LandMap.Islands> islandRead` |  |
| 515 | `private final MapRead<List<java.util.Map<Resource, long[]>>> rowRead` | The land office's rows: their answer draws the office again while it is the page on show. |
| 517 | `private final MapRead<List<LandQuickPicks.Pick>> quickPickRead` | (LND1-B) The land office's "Pick it for me" patches on Earth, computed off the FX thread on QUOTES. |
| 518 | `private QuickPickKey genQuickKey` |  |
| 519 | `private List<LandQuickPicks.Pick> genQuickPicks` |  |
| 523 | `private long hoveredBlock` | (LND1-B) The pickable or picked block currently under the pointer (-1 for none), and its cached free shape. |
| 524 | `private long hoveredShapeKey` |  |
| 525 | `private long hoveredShapesFor` |  |
| 526 | `private List<double[]> hoveredCells` |  |
| 527 | `private double[][] hoveredEdge` |  |
| 529 | `private double besideLeft` | (LND1-B) The panel's right edge on the canvas (Frame.place()): floating pick tag and hover cards stay clear of it. |
| 531 | `private String panelSyncFor` | (LND1-B) Last pick key synced to the Land office panel, so syncCard() refreshes the panel on month/cash/pick changes. |
| 532 | `private PurchaseShelf officeShelf, warmedShelf` |  |
| 587 | `private boolean hoverShift` | Whether Shift was held when the pointer last moved over the map: the cursor says a press would box from anywhere (MS1). |
| 594 | `private final LandMap.Picks picks` | The picks belong to this view; only the FX dispatcher installs measured ground and updates the panel (WN5c, LND1-B). |
| 599 | `private VBox buyBox` | Unused popup container kept empty/hidden (LND1-B moved Your pick into the Land office panel). |
| 600 | `private String cardFor` |  |
| 602 | `private List<double[]> rings` | The sites of the fields the active pick holds, each its square of plots and its resource's colour, {x0, y0, x1, y1, argb}: ringed wherever they lie (board 7). |
| 604 | `private double[] cardAt` | The box of plots of the active pick or purchase. |
| 606 | `private Bought bought` | A purchase from the map and its outline while its receipt stands. |
| 607 | `private boolean receiptShown` |  |
| 609 | `private boolean backFromFunding` | Kept while the panel is on its funding view so the pick stays until funding finishes or cancels. |
| 611 | `private boolean boxing` | A drag that boxes (B7; since MS1 a plain drag from a pickable or picked block, or Shift and a drag from anywhere): a box drawn from the press to (boxX, boxY), in the screen's pixels. |
| 612 | `private double boxX, boxY` |  |
| 614 | `private boolean running, dirty` |  |
| 619 | `private CityMap.RoutesJob routesAsked` | The routes being found on WORKER, or null. |
| 621 | `private BoatSchedule schedule` | The schedule drawn from: its boat-month, the routes and the game month it was made on. |
| 622 | `private int scheduleMonth` |  |
| 623 | `private List<BoatSchedule.Route> scheduleRoutes` |  |
| 625 | `private TrainSchedule trainSchedule` | The trains' schedule drawn from (0.8.2, batch FR1): its boat-month, the routes and the game month it was made on. |
| 626 | `private int trainMonth` |  |
| 627 | `private List<TrainSchedule.Route> trainRoutes` |  |
| 629 | `private CallPartners callPartners` | The partners the month's boats and trains go to (WN7; partnersNow()), and those each schedule was made with: a schedule is made again when they change. |
| 631 | `private double[] pointerAt` | The pointer over the canvas in pixels, or null when it is off the map or pressed: the boat or train it is on is named (partnerLabel()). |
| 637 | `private Object labelCall` | The call (a BoatSchedule.Call or a TrainSchedule.Call) of the boat or vehicle nearest the pointer in the frame being drawn, within HIT_PX, how near (labelScore: its distance from the pointer in plots to its hull or bo... |
| 638 | `private double labelScore, labelX, labelY, hitX, hitY, hitTol` |  |
| 639 | `private final Map<String, Double> callWidths` |  |
| 641 | `private boolean boatsLive` | Whether boats - or since 0.8.2 trains, and since 0.8.8 trucks - are in view (the frame goes on), and the clock they were last drawn at. |
| 642 | `private double drawnClock` |  |
| 651 | `private final Map<YardKey, WritableImage> yardImages` | The yard pictures, the latest used kept (YARD_IMAGES_KEPT): the screen's thread's. |
| 655 | `private final WritableImage[] gapImages` | The one-plot pictures of the quay track between two boxes, by sea side, and of a lead behind a box, by sea side and end (side * 2, one more for the high end); made when first drawn. |
| 657 | `private double[] yardBerths` | The tonnes a month the terminals standing handle by kind (Ports.berths()), the game month and the shore (and its version) they were found for: found once a month, not once a work. |
| 658 | `private int yardBerthsMonth` |  |
| 659 | `private CityShore yardBerthsShore` |  |
| 660 | `private long yardBerthsVersion` |  |
| 662 | `private Map<Long, CityShore.Work> craneWorks` | The works by their berth (QuayCrane.worksByBerth()), and the shore (and its version) they were found for: found again only when the shore moves. |
| 663 | `private CityShore craneShore` |  |
| 664 | `private long craneVersion` |  |
| 665 | `private final AnimationTimer pump` |  |
| 669 | `private final ImagePattern hatch` |  |
| 672 | `private final ImagePattern islandHatch` | The amber hatch over the city's ground that no port links (ET5): the offers' hatch drawn in the warning colour. |
| 677 | `private GlobeFrame globe` | The expanded map's view on an Earth world, and the world and data it is of; null on a generated world. |
| 678 | `private World.Key globeKey` |  |
| 679 | `private EarthData globeData` |  |
| 681 | `private long reachFor` | The land and offers its reach was found for. |
| 684 | `private WritableImage globeImg` | The globe's picture of the view: its pixels, the view it was drawn for (a copy, its size the picture's), how, and what moved since. |
| 685 | `private int[] globePx` |  |
| 686 | `private GlobeFrame globeDrawn` |  |
| 687 | `private int globeMode` |  |
| 688 | `private long globeInputs` |  |
| 690 | `private long inputs` | Bumped when a far node is coloured or the planet's picture kept: a still view is drawn again from them. |
| 692 | `private double[] patch` | The screen's box a still picture is to be drawn again over (a piece in, a node coloured), or null. |
| 695 | `private byte[] pieceCls` | The GROUND tier's pieces past the plane, for one view at rest: its codes - class and relief (GlobePicture.code()) - a pixel (-1 not in yet), the view and its number. |
| 696 | `private GlobeFrame pieceView` |  |
| 697 | `private volatile int pieceGen` |  |
| 699 | `private int[] carryPx` | The last whole picture at rest, carried pixel by pixel while the next is drawn. |
| 700 | `private GlobeFrame carryView` |  |
| 706 | `private boolean keyW, keyA, keyS, keyD` | W, A, S and D held, and when the keys last moved the view (0 when none is held). |
| 707 | `private long keyNanos` |  |
| 710 | `private int legendTier` | The tier the legend was laid out for, and whether with the relief's entries (LandMap.reliefDrawn()). |
| 711 | `private boolean legendRelief` |  |
| 1316 | `private volatile long[] nodesWanted` | The far nodes the view being painted wants - {plots a pixel, nx0, nx1, ny0, ny1} - which WORKER's queue reads from its own thread (MS2). |
| 1456 | `private final MapLit lit` |  |
| 1459 | `private java.util.function.Consumer<CityMap.Standing> onBuilding` | Told the building a click on the plain ground found, null for none (MapCards). |
| 1462 | `private Runnable onDrawn` | Run when a frame has been drawn: what stands beside a building follows it (MapCards). |
| 1465 | `private java.util.function.BooleanSupplier onEscape` | Takes Esc on the plain ground before the frame does, true when it had something to close (MapCards). |
| 1503 | `private final MapLenses lenses` |  |
| 1509 | `private int layer, swapLayer, streetsLayer` | The layers the last frame laid, counted in their order: the swap's globe picture, the lens's streets (0 for not laid). |
| 1582 | `private javafx.scene.text.Font worldLabelFont` | The world line's label as measured: its font, its width (and the shared label's) and its height above the baseline, kept until the font changes (FX2, FX5). |
| 1583 | `private double worldLabelW, worldLabelBothW, worldLabelH` |  |
| 2107 | `private final Map<Long, DistrictTrucks> districtTrucks` | The districts' schedules by CityMap.DistrictTrips.key(): thrown out with the shares when the month, the game month or the trips turn. |
| 2110 | `private int truckMonth` | The boat-month and the game month the schedules were made on, and the trips (CityMap.tripsDrawn()) they were made against. |
| 2111 | `private List<CityMap.DistrictTrips> truckTrips` |  |
| 2114 | `private double[][] truckPerBuilding` | What one building of each type carries in the month billed and the city's truck tonnes by load (TruckSchedule.perBuilding(), Freight.truckedIn() and the others): what a district's share is made of, kept with the sched... |
| 2115 | `private double[] truckCityTonnes` |  |
| 2117 | `private Map<Long, double[]> truckShares` | ...and each district with trips' catchment's shares of them by CityMap.DistrictTrips.key() (TruckSchedule.sharesByTrips()): its own works' tonnes and those of the districts about it that have no trips. |
| 2120 | `private int trucksStand` | Loads each truck drawn this frame stands for (the legend's N), or 0 when none is drawn: the largest of the districts' drawn, which is the city's N. |
| 2353 | `private double[][] edge` | The city's edge and each offer's own ground cut out of its rectangle (by offer id), for the land and listing below: found once each time either moves, not every frame... |
| 2354 | `private final Map<Integer, List<double[]>> ownedIn` |  |
| 2355 | `private long shapesFor` |  |
| 2358 | `private final Map<Integer, double[]> labelAt` | ...and the square each offer's number stands on, for those and the view's scale. |
| 2359 | `private long labelsFor` |  |
| 2360 | `private double labelsAtScale` |  |
| 2365 | `private List<CityMap.Tinted> tints` | The zones' districts as last worked out (CityMap.zoneTint()), and what from: the map, its changes and the zones. |
| 2366 | `private CityMap tintsMap` |  |
| 2367 | `private long tintsAt` |  |
| 2368 | `private String tintsKey` |  |
| 2392 | `private List<long[]> islandRuns` | The runs of owned dry ground on landmasses no port links, as LandMap.unlinkedRuns() gave them, the chips beside them, and what they were worked out for: the linked set's version and the land's stamp. |
| 2393 | `private List<LandMap.Chip> islandChips` |  |
| 2444 | `private final Map<String, Double> chipWidths` | The chip lines' widths kept by string, as nameW keeps the names' (the plate is IslandChip's). |
| 2508 | `private final Map<Integer, List<double[]>> freeCells` | Each offer's free ground as rectangles of plots (LandMap.freeCells()) and its edge as runs (LandMap.freeOutline()), by offer id, for the land and listing above: found with the holes, not every frame. |
| 2509 | `private final Map<Integer, double[][]> freeEdge` |  |
| 2512 | `private java.util.Set<Long> groundFor` | The picked blocks' free ground as cells and its edge as runs (LandMap.freeCells(), freeOutline() of the blocks): worked out again only when the pick's blocks (the set picks.blocks() hands out is a new one at every cha... |
| 2513 | `private long groundShapesFor` |  |
| 2514 | `private List<double[]> groundCells` |  |
| 2515 | `private double[][] groundEdge` |  |
| 2518 | `private String previewFor` | ...and the blocks a box being drawn would take: its cells and edge, for the box of plots, the pick and the land it was found for. |
| 2519 | `private List<double[]> previewCells` |  |
| 2520 | `private double[][] previewEdge` |  |
| 2981 | `private boolean globeHalf` | The globe drawn while it was half its resolution (the view on the move). |
| 3049 | `private double openedKm` | Km a pixel where the plane's view was last opened (globeOpens()). |
| 3058 | `private boolean pictureAsked` | Whether this globe's picture has been asked for (pictureUp()). |
| 3116 | `private GlobeFrame globeNodesFor` |  |
| 3117 | `private long[] globeNodesAt` |  |
| 3154 | `private GlobeFrame chartNodesFor` |  |
| 3155 | `private long[] chartNodesAt` |  |
| 3156 | `private boolean chartWholeDisc` |  |
| 3167 | `private volatile long[] chartsWanted` | The chart nodes WORKER's queue reads from its own thread (chartNodes()'s range for the view being painted): a node asked for a view that has moved on is dropped unread. |
| 3170 | `private int chartGen` | The globe's generation as far as chart nodes go: moved by resetGlobe(), so a node that comes back from WORKER after it is dropped. |
| 3624 | `private final Map<Integer, double[]> globeLabelAt` | The squares the globe's numbers stand on, by offer id, for the land they were found for and the scale (their last element). |
| 3625 | `private long globeLabelsFor` |  |
| 3822 | `private final LandMap.Quotes hoverQuotes` |  |
| 3823 | `private boolean quoteUsed` |  |
| 4994 | `private static volatile CompletableFuture<NationsMap> nationsBuild` | The nations' map, built once for the process on WORKER from the world file, which is kept open for the game's life - the map's exact ownerAt() reads it, so it is never closed. |
| 5027 | `private Nations nations` | The nations' figures of the game on the screen (Game.getNations(), asked on WORKER: its first build is the path to 2100), and the game they are of; and the game they were asked for. |
| 5028 | `private Game nationsOf, nationsAskedOf` |  |
| 5030 | `private boolean nationsWaiting` | Whether this view waits for the map's build to come back (it draws again when it does). |
| 5033 | `private List<NationsMap.Mark> marks` | The dots and labels of the last view drawn, and what they were made for: the view (a copy), the year, the figures and the map. |
| 5034 | `private GlobeFrame marksView` |  |
| 5035 | `private int marksYear` |  |
| 5036 | `private Nations marksFrom` |  |
| 5037 | `private NationsMap marksOf` |  |
| 5040 | `private javafx.scene.text.Font nameFont, figuresFont` | The label fonts, and the width of words in them kept by string (the names never change, the figures once a year). |
| 5041 | `private final javafx.scene.text.Text measure` |  |
| 5042 | `private final Map<String, Double> nameWidths` |  |
| 5043 | `private final java.util.function.ToDoubleFunction<String> nameW` |  |
| 5047 | `private EarthProj planeProj` | The plane's projection round the city's spot, kept per world (the borders that cross the city's ground are found on it). |
| 5048 | `private World.Key planeProjKey` |  |
| 5051 | `private TradeLanes lanes` | The city's trade as the screen holds it (WN3): the lanes of the last figures and the map they were made for, a generated world's arrows. |
| 5052 | `private NationsMap lanesOf` |  |
| 5053 | `private TradeLanes.Arrows arrows` |  |
| 5056 | `private VBox nationBox` | A nation's card in the pane, the nation it is of (0 for none), what it was drawn for, and the point on the screen it stands beside. |
| 5057 | `private int nationShown` |  |
| 5058 | `private String nationKey` |  |
| 5059 | `private double nationX, nationY` |  |
| 5371 | `private final List<double[]> arrowLabelBoxes` |  |
| 5372 | `private final Map<String, Double> arrowWidths` |  |
| 5811 | `private double besideRight` | How much of the picture's right the needs sidebar covers (UX4): hover cards and the pick tag stay clear of it. |
| 6121 | `private final Label legendNote` |  |
| 6123 | `private String legendZones` | The zones the legend was laid out with (0.8.0): their words, joined. |
| 6124 | `private final GridPane legendGrid` |  |
| 6125 | `private final Label shipsLine` |  |
| 6127 | `private final Label trucksLine` | The legend's trucks line: shown while trucks are drawn this frame (legendTrucks()). |
| 6169 | `private HBox legendHead` | The legend's head line, its chevron and its "click to fold" (WN2), and its body. |
| 6170 | `private VBox legendBody` |  |
| 6171 | `private final Label legendChevron` |  |
| 6262 | `private boolean cinematic` | Whether the replay's cinematic mode is on for this view: the scale bar is not drawn, the head and the legend are hidden, the cursor is none. |
| 6265 | `private final javafx.beans.value.ChangeListener<javafx.scene.Cursor> cursorOff` | Holds the canvas's cursor at none while cinematic mode is on, whatever cursorFor() or a press asks for. |
| 6340 | `private boolean keepPictures` | Set while reset() runs for a replay's quick step: the pictures are kept, stale (staleAll()), not thrown out. |
| 6343 | `private long camNanos` | When the camera's last frame was taken, for its dt (0 when it has not run). |
| 6527 | `final int serial, of` |  |
| 6528 | `final boolean months` |  |
| 6529 | `final ReplayCity city` |  |
| 6531 | `int next, passed` | The plan's next view, the views passed, whether the view {@code next} is taken, and since when the worker has sat idle on it (0 for not idle). |
| 6532 | `boolean applied` |  |
| 6533 | `long idleSince` |  |
| 6534 | `final long started` |  |
| 6535 | `final LoadMemory memory` |  |
| 6536 | `boolean passing` |  |
| 6537 | `boolean deficient` |  |
| 6539 | `boolean running` | From the click's wait to the move's end: the run takes pictures from the store. |
| 6541 | `final Set<Long> stuckNodes` | The far nodes and chart nodes that were asked and never came back, when their view was passed. |
| 6542 | `final Set<Long> stuckTiles` |  |
| 6543 | `final Set<CityMap.District> stuckPictures` |  |
| 6545 | `boolean stuckDeposits` | Whether a view was passed whose deposits never came back: no view waits for them after (MWT1). |
| 6547 | `final HashMap<Integer, HashMap<Long, TileCopy>> tilesAt` | Month, then (cache index and tile key) to the tile's picture; and (cache index and tile key) to the copies by stamp. |
| 6548 | `final HashMap<Long, List<TileCopy>> tileCopies` |  |
| 6550 | `final HashMap<Integer, HashMap<Long, NodeCopy>> nodesAt` | Month, then node key to the node's picture; and node key to the copies. |
| 6551 | `final HashMap<Long, List<NodeCopy>> nodeCopies` |  |
| 6553 | `final Set<CameraPath.View> planned` | Every view the load painted, so the run's tally can count a frame that showed any other (MoveTally.offPlan). |
| 6564 | `private MoveLoad move` | The loaded move, or null (always, outside a replay's glide or fly). |
| 6712 | `final long limit` |  |
| 6713 | `boolean collected` |  |
| 6774 | `private long framesDrawn` |  |
| 7046 | `long frames, unpaintedFrames, halfFrames` | Frames tallied; of them the ones with anything black, coarse or stale; and those a globe drew at half resolution. |
| 7048 | `long black, coarse, stale` | Cells drawn as nothing, from a stand-in, from an older version: each summed over the frames. |
| 7050 | `long asks, evicted` | WORKER tasks submitted, and pictures let go by the caches, during the frames (from the camera's frame to the tally's, summed). |
| 7052 | `long asksBelowNothing` | Frames whose asks came out below nothing: none can, Worker.asked() only grows (FB7: getTaskCount() could, under load). |
| 7054 | `long offPlan` | Frames of a loaded move's run that showed a view its load never painted (CM1: the run stays on the plan, at any frame rate). |
| 7056 | `long frameNanosSum, worstFrameNanos` | The gaps between consecutive tallied frames, summed and the worst, in nanoseconds (the first frame after reset() has no gap). |
| 7058 | `final Map<String, long[]> byWhere` | By where the frame drew: {frames, unpainted frames, black, coarse, stale}. |
| 7061 | `private long lastNanos` |  |
| 7062 | `private boolean timed` |  |
| 7119 | `private final MoveTally moveTally` |  |
| 7125 | `private boolean tallyThisFrame` | Set by replayCamera() for a frame of a glide or fly, and cleared by tick() when it has tallied the frame; WORKER's asks (Worker.asked()) and the caches' evictions as that frame began. |
| 7126 | `private long tallyTasks, tallyEvicted` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 246 | 6981 | **type** `final class MapView` | The city map on screen: one Canvas the land office shows small, 600 x 400, and Expand lays over the window to pan and zoom, drawn from the model's map by levels of detail - painted tiles a few at a time each frame, th... |
| 294 | 1 | **type** `interface Picker` | Who hears a click: a side, and an offer's place on it or -1. |
| 294 | 1 | `void picked(int side, int place)` _(in MapView.Picker)_ |  |
| 314 | 75 | **type** `static final class Worker extends ThreadPoolExecutor` | The map's one worker thread, counting each job as it is handed in (FB7, 2026-11-17). |
| 319 | 3 | `Worker(java.util.concurrent.BlockingQueue<Runnable> queue, java.util.concurrent.ThreadFactory threads)` _(in MapView.Worker)_ |  |
| 325 | 10 | `public void execute(Runnable job)` _(in MapView.Worker)_ | Every job comes through here, submit()'s too: counted before it is queued, so a count read after a hand-in has it. |
| 343 | 7 | `protected void afterExecute(Runnable job, Throwable thrown)` _(in MapView.Worker)_ | A job is done once the replies it handed the toolkit have run: its count goes on the FX thread, queued behind them (runLater keeps its order), so a reply that hands in a further job (RankingsScreen.arrived()'s read as... |
| 352 | 5 | `public List<Runnable> shutdownNow()` _(in MapView.Worker)_ |  |
| 359 | 3 | `static long open()` _(in MapView.Worker)_ | The jobs handed to the interface's workers and not yet done, all of them together (Arrival). |
| 367 | 13 | `static Worker named(String name, int priority, boolean idleEnds)` _(in MapView.Worker)_ | A worker of one daemon thread of that name and priority, as Executors.newSingleThreadExecutor() builds one; with idleEnds its thread ends when it has had no job for IDLE_S, for a worker made with a page and dropped wi... |
| 385 | 3 | `long asked()` _(in MapView.Worker)_ | The jobs handed in since the worker was made; it never goes down, so a difference of two readings is the asks between them. |

### what it draws from (lines 420-492)

| line | len | member | says |
|---:|---:|---|---|
| 434 | 14 | **type** `private static final class Img` | A picture: its image, the stamp it was painted at, the map's version it is current against, and a far node's ground - and (0.7.128) whether it was drawn without a district picture it would sample, and the map's count ... |
| 450 | 23 | **type** `private static final class Pictures extends LinkedHashMap<Long, Img>` | A level's pictures, the most recently drawn kept: `most` of them. |
| 456 | 1 | `Pictures()` _(in MapView.Pictures)_ |  |
| 457 | 6 | `protected boolean removeEldestEntry(Map.Entry<Long, Img> e)` _(in MapView.Pictures)_ |  |
| 464 | 8 | `void trim()` _(in MapView.Pictures)_ | The pictures over `most` let go, the eldest first (what a pin that is taken off leaves to do). |

### what the player is doing (lines 493-504)

### MWT2: complete Earth reads handed back for the current input (lines 505-588)

| line | len | member | says |
|---:|---:|---|---|
| 520 | 2 | **type** `private record QuickPickKey(Game game, World.Key world, long stamp, int level, int month, double pricePerSq...` |  |
| 534 | 3 | `private void rowsReady()` |  |
| 538 | 1 | **type** `private record ReadKey(Game game, CityLand land, long stamp, int month, Object at)` |  |
| 539 | 1 | **type** `private record Plot(long x, long y)` |  |
| 540 | 1 | **type** `private record GlobePoint(double lat, double lon, byte drawn)` |  |
| 541 | 1 | **type** `private record OfferRead(int listing, List<Integer> ids)` |  |
| 542 | 1 | **type** `private record RowRead(int listing, List<Integer> ids)` |  |
| 544 | 1 | **type** `private record PurchaseShelf(CityLand land, long stamp, int listing)` | The worker warms the whole shelf, independent of the month and the rows on display. |
| 545 | 1 | **type** `private record IslandRead(Game game, World.Key world, long stamp, Set<Integer> unlinked)` |  |
| 547 | 5 | `private ReadKey readKey(Object at)` |  |
| 553 | 7 | `private LandReads landReads(CityLand land)` |  |
| 561 | 8 | `private LandReads.Point point(CityLand land, long x, long y)` |  |
| 570 | 6 | `private void pointerReady()` |  |
| 577 | 4 | `private void forgetPointer()` |  |
| 582 | 4 | `private void waitingPointer()` |  |

### buying from the map (0.7.137, batch M6) (lines 589-615)

### the boats (0.7.97) (lines 616-673)

| line | len | member | says |
|---:|---:|---|---|
| 649 | 1 | **type** `private record YardKey(long x0, long y0, int w, int h, int type, int side, HarbourYard.Kind kind, int level...` | What a yard picture is made from (HB2): the box, its side and type, and the kind, stock level and rail bits it is drawn at. |

### the globe (0.7.135, batch E9) (lines 674-881)

| line | len | member | says |
|---:|---:|---|---|
| 713 | 45 | `MapView(UserInterface ui, Picker picker, Runnable onClose)` |  |
| 780 | 1 | `Region smallNode()` | The small map, its Expand button and its readout: kept for collapse() and legacy callers. |
| 783 | 1 | `private MapFrame frame()` | The map's frame on screen now: the expanded one while expanded. |
| 786 | 33 | `void forget()` | A new city or a load: everything drawn is another city's. |
| 820 | 35 | `private void reset()` |  |
| 857 | 5 | `void refresh(int side, int place)` | The office drawn again: the side it shows and the offer picked, and whatever moved since - a month, a purchase. |
| 864 | 1 | `int[] litOffer()` | The offer lit from its row as it is drawn now, {side, place}; -1 and -1 with none, and wherever the office is not on show. |
| 867 | 6 | `void light(int side, int place)` | An offer lit from its row in the office (-1 for none). |
| 874 | 7 | `private void requestDraw()` |  |

### A FRAME OF THE CLOCK (tick()) (lines 882-1373)

| line | len | member | says |
|---:|---:|---|---|
| 886 | 55 | `private void tick()` |  |
| 951 | 58 | `private boolean keepUp()` | The map caught up with the city: drawn away from the screen the first time (a draft, kept when drawn), a new map (a load, the land drawn again) thrown out with its pictures, the small map fitted again when the land gr... |
| 1011 | 9 | `private void kept(Game.MapDraft d)` | A draft drawn on WORKER, back on the FX thread: kept as the city's map when it still is the city's. |
| 1022 | 9 | `private void size()` | Each level's pictures sized to a screen of the larger view (MapTiles.tilesKept()): the small map's and the expanded one's share them. |
| 1032 | 7 | `private Pictures picturesFor(int level, int px)` |  |
| 1048 | 61 | `private boolean paint(long deadline)` | The frame's painting, until the deadline: the tiles in view with no picture at this level, or one from an older version - keyed (MapTiles.tileKey(), batch UP5), stamped again only if the key moved, and painted only wh... |
| 1111 | 27 | `private void ask(long tx, long ty)` | A tile's plans' jobs handed to WORKER, each kept on the FX thread when it has run, and the view drawn again. |
| 1140 | 24 | `private void askGround(long tx, long ty)` | An Earth tile's ground read on WORKER (MapTiles' groundAway(), MWT1), kept on the FX thread when it is, and the view drawn again. |
| 1166 | 9 | `private static List<long[]> tilesInView(MapFrame f)` | The tiles in view, nearest the view's middle first. |
| 1176 | 4 | `private static double dist(long[] t, double mx, double my)` |  |
| 1181 | 3 | `private static long nodeKey(long plots, long nx, long ny)` |  |
| 1185 | 8 | `private boolean paintNodes(MapFrame f, long deadline)` |  |
| 1204 | 37 | `private void askPictures(MapFrame f)` | The district pictures the far nodes drawn this frame lacked (0.7.128, batch MM1; MapTiles.wanted()): their plans' jobs (CityMap.pictureJobs()) handed to WORKER as one task, in order, while the view's districts fit wha... |
| 1252 | 62 | `private boolean paintNodes(long plots, long nx0, long nx1, long ny0, long ny1, long deadline, long picturesKept, MapFrame asker)` | The far nodes nx0 to nx1 across and ny0 to ny1 down at `plots` plots a pixel: their ground asked of WORKER, coloured here until the deadline (0.7.135: the plane's view's, or the globe's near the city). |
| 1325 | 45 | `private void askNodes(List<long[]> asking, long plots, long span, World.Key world, long[] wanted)` | The far nodes a call of paintNodes() found it lacked, each {nx, ny, key}, their ground asked of WORKER from the middle of `wanted` out (MS2). |
| 1372 | 1 | `long farRecoloured()` | How many far nodes this view has coloured (batch UP3): the figure a probe reads against the nodes in view. |

### THE DRAWING (lines 1374-1445)

| line | len | member | says |
|---:|---:|---|---|
| 1378 | 5 | `private void draw()` |  |
| 1384 | 61 | `private void drawView()` |  |

### THE BUILDINGS (UX5, 2026-11-30; docs/queue/UX5.md) (lines 1446-1500)

| line | len | member | says |
|---:|---:|---|---|
| 1468 | 5 | `void cardsOn(java.util.function.Consumer<CityMap.Standing> clicked, Runnable drawn, java.util.function.BooleanSupplier escape)` | The map's cards (MapCards): what a click reports to, what a frame drawn runs, and what Esc closes first. |
| 1475 | 3 | `void light(MapBuildings.Lit set)` | Lights a set of buildings on the plain ground, or none (null). |
| 1480 | 9 | `void lookAt(double x, double y, double scale)` | The view on a plot of the plane at a scale, on the globe too. |
| 1491 | 1 | `javafx.scene.Node legendHead()` | The key's head, which folds it (the checks press it). |
| 1494 | 3 | `void markBuilding(CityMap.Standing s)` | The building whose card is open, outlined; null for none. |
| 1499 | 1 | `MapLit lit()` | What is lit and what the last frame drew of it (MapCards, the checks). |

### UXM1: the traffic lens and The chain's call-outs (MapLenses), beside what a page lights (lines 1501-1576)

| line | len | member | says |
|---:|---:|---|---|
| 1506 | 1 | `MapLenses lenses()` | The traffic lens and the call-outs, and what the last frame drew of them (the console, Roads, the checks). |
| 1512 | 1 | `boolean streetsOverSwap()` | Whether the last frame laid the swap's globe picture and the traffic lens's streets after it, over it (the checks'). |
| 1515 | 3 | `void traffic(boolean on)` | The traffic lens on or off (the console's Traffic, Roads' "Traffic on the map"). |
| 1520 | 4 | `void lensRoom(double left, double foot, boolean chainBeside)` | The free part of the map at the frame's place (BottomConsole.place()): past the panel, over the console; and The chain's call-outs, on while The chain is the page beside the map. |
| 1526 | 6 | `private void lensStreets(GraphicsContext gc, MapFrame f)` | The traffic lens's streets in the frame's scale, with another frame asked while pictures of them are owed. |
| 1534 | 1 | `MapFrame planeFrame()` | The view's frame where the plane is drawn - where a building has a place on the screen - or null on the globe and behind a loading move's words. |
| 1541 | 17 | `CityMap.Standing buildingAt(double sx, double sy)` | The building under a point of the plain ground as the map draws it - off the painter's own plots, so it is the one the hover names - or null: none there, a scale its buildings are not drawn one by one at (L0 alone dra... |
| 1560 | 7 | `private int atSeaAt(int work)` | The kind that a plot's work at sea is: a platform's jacket, or one of its wells; -1 for the rest. |
| 1569 | 7 | `boolean stillStands(CityMap.Standing s)` | Whether a building the map drew still stands where it was: true while the map, or the plans about it, are being drawn. |

### THE WORLD LINE (0.8.1, batch FR0; spec-freight 4.1, D13) (lines 1577-1661)

| line | len | member | says |
|---:|---:|---|---|
| 1597 | 40 | `private void worldLines(GraphicsContext gc, MapFrame f)` | The highway's and the main line's faded runs past the city's ground (CityMap.worldLines()): each from its point along its way out over dry ground, as far as the land runs (CityMap.WorldLine.reach(), at most CityMap.WO... |
| 1639 | 22 | `private static double[] rayRect(double x, double y, double dx, double dy, double tMax, double w, double h)` | The part of the segment (x, y) + t (dx, dy), 0 <= t <= tMax, that lies on the canvas, {x0, y0, x1, y1}; null when it misses it. |

### THE BOATS (0.7.97, batch O13) (lines 1662-1770)

| line | len | member | says |
|---:|---:|---|---|
| 1667 | 3 | `private double boatClock()` | The boats' clock, in boat-months: the game's clock (UserInterface.clockMonths()) over BOAT_GAME_MONTHS. |
| 1684 | 86 | `private void boats(GraphicsContext gc, MapFrame f, int level)` | The lanes and the boats over the tiles: the lanes on screen as a band and dashes (from L2 in), and from L1 in the boats the month's schedule puts on them at the clock - each one's hull, deck and bridge (ShipShapes), a... |

### the harbour's quay and its boats alongside (HB1, 2026-11-08) (lines 1771-1799)

| line | len | member | says |
|---:|---:|---|---|
| 1779 | 20 | `private void harbourQuay(GraphicsContext gc, MapFrame f)` | The harbour's quays as walls (CityShore.walls()) over the tiles and under the boats, from MapFrame.DETAIL_FROM in and not below it (HB1; Jerus, 2026-10-31, HB2's "at 500m is where the detail would be"): in the colour ... |

### the harbour's yards, their stock and the quay's rail (HB2, 2026-11-09) (lines 1800-1883)

| line | len | member | says |
|---:|---:|---|---|
| 1812 | 64 | `private void harbourYards(GraphicsContext gc, MapFrame f)` | The terminals' yards and the quay's rail as pictures over the tiles' flat boxes and under the walls and the boats, from MapFrame.DETAIL_FROM in and not below it: each work of the shore that meets the frame as HarbourY... |
| 1878 | 5 | `private static WritableImage imageOf(int[] argb, int w, int h)` | An image of w by h ARGB pixels (non-premultiplied, row by row) for the canvas to draw: a yard's picture or a plot of the quay's rail. |

### the quay's crane (HB2, 2026-11-09) (lines 1884-1950)

| line | len | member | says |
|---:|---:|---|---|
| 1894 | 49 | `private void cranes(GraphicsContext gc, MapFrame f, List<BoatSchedule.Boat> boats, List<BoatSchedule.Route> routes, double t)` | The cranes over the boats docked in the frame (the caller's test is MapView's DETAIL_FROM: not below it), over their ships: for each docked boat the terminal at the berth its route ends in (QuayCrane.worksByBerth(), f... |
| 1945 | 5 | `private static void fillSpan(GraphicsContext gc, boolean vertical, double across0, double across1, double along0, double along1)` | Fills, in the colour set, the rectangle from across0 to across1 and along0 to along1 (the along pair either way round): x is across for a vertical line and y along it, the other way for a horizontal one. |

### THE TRAINS (0.8.2, batch FR1; spec-freight 4.4, D16) (lines 1951-2020)

| line | len | member | says |
|---:|---:|---|---|
| 1964 | 56 | `private void trains(GraphicsContext gc, MapFrame f, int level)` | The trains over the tiles, from L1 in, as the boats: the month's schedule (TrainSchedule, from the railway's tonnes by kind) on the map's routes (CityMap.trainRoutes()) at the boats' clock. |

### a boat or a train names its partner (WN7) (lines 2021-2100)

| line | len | member | says |
|---:|---:|---|---|
| 2027 | 12 | `private void aimLabel(MapFrame f)` | The pointer and the reach of it in plots for the frame about to be drawn, and nothing named yet: boats() and trains() offer the boats and vehicles they draw to nameable() as they draw them, so no second walk of the sc... |
| 2044 | 9 | `private void nameable(Object call, double gap, double middle, double sx, double sy)` | A boat or a vehicle the pointer may be on, `gap` plots from its hull or body (0 inside), its middle `middle` plots off, drawn at (sx, sy) on the canvas: kept if it is within the reach and nearer than the one kept, the... |
| 2055 | 9 | `private static double polygonGap(double px, double py, double[] xs, double[] ys)` | How far a point is from a polygon's outline in plots: 0 inside it. |
| 2066 | 5 | `private static double segmentGap(double px, double py, double ax, double ay, double bx, double by)` | How far a point is from the segment (ax, ay) to (bx, by). |
| 2077 | 23 | `private void partnerLabel(GraphicsContext gc, MapFrame f)` | The label of the boat or train under the pointer, in the world lines' style (the mono font at Palette.SIZE_BODY, white at WORLD_LINE_ALPHA, a halo under it to read on the tiles): CallPartners.words() of its call, up a... |

### the trucks (0.8.8, batch FR5; spec-freight 4.7, D21; whole trips since FR9) (lines 2101-2361)

| line | len | member | says |
|---:|---:|---|---|
| 2104 | 1 | **type** `private record DistrictTrucks(List<TruckSchedule.Route> trips, TruckSchedule schedule)` | A district's trucks' schedule, with the trips it was made on: made again when its district's trips are another list. |
| 2132 | 37 | `private void trucks(GraphicsContext gc, MapFrame f, int level)` | The trucks over the tiles, at the near view alone and while the setting is on (TruckSchedule.drawnAt()): each district's trips (CityMap.tripsDrawn(), a truck's whole way from the world line to a works' gate and back, ... |
| 2171 | 7 | `private int fillTrucks(GraphicsContext gc, MapFrame f, TruckSchedule schedule, long x0, long y0, long x1, long y1, double t)` | One schedule's trucks in the box filled in their colours, or nothing when it has none or no route of it crosses the view; the loads a truck of it stands for, or 0 when none was drawn. |
| 2180 | 4 | `private static void fillShape(GraphicsContext gc, MapFrame f, double[][] pts, Color c)` | A shape in plots filled on the screen. |
| 2185 | 5 | `private static double[] screenXs(MapFrame f, double[] xs)` |  |
| 2191 | 5 | `private static double[] screenYs(MapFrame f, double[] ys)` |  |
| 2198 | 3 | `static Color colour(int argb, double alpha)` | A colour from the model's 0xAARRGGBB at an opacity. |
| 2203 | 23 | `private void askRoutes()` | The sea routes found on WORKER (CityMap.routesJob()), kept on the FX thread when they are still the city's, and the view drawn again. |
| 2227 | 29 | `private void drawTiles(GraphicsContext gc, MapFrame f, int level)` |  |
| 2257 | 14 | `private void drawNodes(GraphicsContext gc, MapFrame f)` |  |
| 2304 | 47 | `private void overlays(GraphicsContext gc, MapFrame f)` | Over the ground (spec-grid 2.4, since 0.7.69): the city's block lines, faint, where a block is at least MapFrame.BLOCK_LINES_FROM px; the offers as hatched shapes - each its free ground only, the city's own ground in ... |

### the zones by district (0.8.0, batch I14; spec-zoning 4: "the map tints a zone's districts") (lines 2362-2388)

| line | len | member | says |
|---:|---:|---|---|
| 2371 | 17 | `private void zoneTints(GraphicsContext gc, MapFrame f, Game g)` | The city's zones over the ground, under the offers and the city's edge: each zone's districts in its sector's colour at LandMap.ZONE_ALPHA, the districts the map picks for it (CityMap's ZONES BY DISTRICT); nothing wit... |

### the ground no port links (ET5, slice D; the ET5 design, section 5) (lines 2389-2963)

| line | len | member | says |
|---:|---:|---|---|
| 2401 | 31 | `private void islandHatch(GraphicsContext gc, MapFrame f, Game g, CityLand land)` | The city's ground that no port links, hatched in amber over the ground (under the offers and the city's edge) and named on a chip at the middle of each landmass: "Island 2 · 12.0 km² · not linked: needs a port here (h... |
| 2434 | 8 | `private LandMap.Islands islands(Game g, CityLand land)` | Hatch geometry depends on owned ground and unlinked ids, not the month or a replay's replacement land object. |
| 2452 | 15 | `private void islandChips(GraphicsContext gc, MapFrame f, Game g, Landmasses lms)` | Each such landmass's chip (LandmassView.chipLines()): two lines of amber mono caption on a dark rounded plate the width of the longer, centred on the middle of its owned tiles, kept inside the view (MT1, BK1-L). |
| 2469 | 7 | `private List<String[]> islandEntries()` | The amber legend entry for that hatch (LandMap.unlinkedLegend()) while any landmass is unlinked, as the zones' entries are given: {css colour, words}. |
| 2478 | 10 | `private List<String[]> zoneEntries()` | The zones' legend entries on the plane (0.8.0): each zone set, by its sector's label. |
| 2489 | 17 | `private void shapes(CityLand land, LandMarket market)` |  |
| 2523 | 14 | `private void groundShapes(CityLand land)` | The picked ground's shapes (both free blocks and any standing offer wholeOffers() absorbed), kept as one solid shape. |
| 2539 | 13 | `private void hoveredBlockOutline(GraphicsContext gc, MapFrame f, CityLand land, int level)` | (LND1-B) Hover outline on the plane: crisp white outline and faint tint around the pickable or picked block under the pointer. |
| 2554 | 10 | `private void hoveredBlockOnGlobe(GraphicsContext gc, CityLand land, int level)` | (LND1-B) Hover outline on the globe, matching the plane's white square highlight. |
| 2565 | 8 | `private void hoverBlockShape(CityLand land, int level)` |  |
| 2575 | 94 | `private void drawPickTag(GraphicsContext gc)` | (LND1-B) Dark rounded price-and-area tag centered on the picked solid shape, clamped clear of the panel and right sidebar. |
| 2674 | 19 | `private boolean previewShapes(CityLand land)` | The blocks the box being drawn would take, as cells and an edge (previewCells, previewEdge): worked out when the plots it covers, the pick or the land change, not every frame. |
| 2702 | 6 | `private static void edgeRuns(GraphicsContext gc, MapFrame f, double[][] runs, int width, boolean dashed, Color colour)` | Runs of an outline on whole pixels as one shape (BL1), `width` px deep inside the ground they bound - one the city's edge's, two the picked ground's - solid or dashed (DASH_ON on and the rest off, from each run's own ... |
| 2710 | 29 | `private static void runRects(GraphicsContext gc, MapFrame f, double x0, double y0, double x1, double y1, int width, boolean das...` | One run of an outline added to the path as its pixels' boxes (MapFrame.runOnScreen()), `width` deep inside the ground it bounds and cut into dashes when asked. |
| 2741 | 13 | `private void pickedGround(GraphicsContext gc, MapFrame f)` | The picked blocks (BL1): their free ground tinted as a picked offer's is and its edge solid in the offers' pink, two px deep, as one shape - the city's ground inside a block it owns part of left clear. |
| 2759 | 11 | `private void boxPreview(GraphicsContext gc, MapFrame f)` | The blocks a box being drawn would take, tinted under it and edged a pixel wide (BL1), so the snap to the block grid is seen before the release. |
| 2772 | 10 | `private void blockLines(GraphicsContext gc, MapFrame f, int level)` | The city's block lines in view, one shape: a pixel wide, faint, none where a block is under MapFrame.BLOCK_LINES_FROM px. |
| 2784 | 27 | `private void placeLabels(GraphicsContext gc, MapFrame f, CityLand land, List<LandParcel> listing)` | Each offer's place, 1 to 6, at the middle of its free ground on screen - its whole box, or its freest square where it takes in the city's own (LandMap.labelBlock()) - or of its whole box where that square is too small... |
| 2816 | 10 | `private void newTag(GraphicsContext gc, LandParcel p, double x, double y, double boxH)` | ...under the number at (x, y), where the offer's box on the screen is at least two numbers tall (MapFrame.PLACE_LABEL_FROM each). |
| 2828 | 10 | `private boolean dotsFound(CityLand land, LandMarket market)` | The dots' deposits found, if they are not in hand, or asked for (DepositMarks.Near): whether those in hand are this city's as it stands. |
| 2840 | 13 | `private void deposits(GraphicsContext gc, MapFrame f, CityLand land, LandMarket market)` | The fields in and about the city's land and offers, each a dot in its resource's colour, sized by its sites - the far views' deposits (spec-land 2.6). |
| 2855 | 13 | `private void readAway(Runnable world, Runnable back)` | The world's part of a search for deposits (DepositMarks.Away) read on WORKER, then kept on the FX thread and the view drawn again (MWT1): the drawing waits for no disk. |
| 2870 | 3 | `private static long landKey(CityLand land, LandMarket market)` | What the land's deposits are found again by (deposits(), depositIcons()): its purchases, its stamp and the next offer's number - any of which moving makes the fields in and about it a new list. |
| 2883 | 22 | `private void depositIcons(GraphicsContext gc, MapFrame f, CityLand land, LandMarket market)` | (LM1) The far view's deposits: an icon DepositMarks.ICON_PX across at each deposit in view's centre plot, in its resource's colour, edged dark like the dots, with its mark in the caption font - dark on a light colour,... |
| 2907 | 5 | `private void scaleBar(GraphicsContext gc, MapFrame f)` | The scale bar at the bottom left: the longest of 1, 2 or 5 times a power of ten metres in MapFrame.SCALE_BAR_PX, its length in words. |
| 2914 | 17 | `private static void scaleBar(GraphicsContext gc, double h, double px, String words)` | ...drawn: `px` long at the bottom left of a view `h` high, and its words. |
| 2933 | 3 | `static Color colour(int argb)` | A colour from the model's 0xAARRGGBB. |
| 2938 | 3 | `static String css(int argb)` | ...as CSS. |
| 2943 | 9 | `private static ImagePattern hatchPattern()` | The offers' hatch: white diagonals at 34%, eight pixels apart (the mockup's). |
| 2954 | 9 | `private static ImagePattern islandHatchPattern()` | The hatch over the ground no port links (ET5): the offers' diagonals drawn in the warning amber (Palette.WARN, #e3b341) at the same weights. |

### THE GLOBE (0.7.135, batch E9; docs/studies/spec-globe.md 3) (lines 2964-3819)

| line | len | member | says |
|---:|---:|---|---|
| 2984 | 1 | `private boolean onGlobe()` | Whether the expanded map draws the globe: on an Earth world, wider than the handoff - or, since MS1, closer than it with the view's centre past the city's reach, where the plane is not drawn (GlobeFrame.tier()). |
| 2987 | 1 | `private boolean globeShown()` | ...or lays its picture over the plane's in the crossfade's notch (GlobeFrame.crossfade(), the view's: whole where there is no plane under it). |
| 2990 | 15 | `private void resetGlobe()` | A new city, or another world: no globe until the map is over the window on Earth again - and no chart nodes (MS3): those in flight come back to another generation and are dropped. |
| 3007 | 14 | `private void resetGlobePicture()` | What the globe drew from and drew: another map, or another view of the world. |
| 3035 | 9 | `private void pictureUp()` | The planet's picture asked for, once a globe, when the view comes near needing it (MWT1): on the globe, or within PICTURE_NOTCHES notches of it and further out than the map opened. |
| 3052 | 4 | `private void globeOpens()` | The globe's view the plane's, as the map opens; where the player has not zoomed out from, the planet's picture is not asked for (pictureUp()). |
| 3061 | 21 | `private void globeUp(CityLand land, LandMarket market, long landKey)` | The globe made for the city's world while the map is over the window on Earth (none on a generated world), and its reach found again when the land or the offers move. |
| 3084 | 4 | `private void follow()` | The view moved on the globe: where it draws the plane (the plane's scales, its centre within the reach) the plane's frame follows it - past the reach, closer than the handoff, there is no plane to follow (MS1); the vi... |
| 3090 | 25 | `private long[] globeNodes(GlobeFrame v)` | The far nodes the globe reprojects for a view - {plots a pixel, nx0, nx1, ny0, ny1} - over the part of it the plane draws (GlobeFrame.drawsHold(): since MS2 at the plane's scales the part of it the world's square hold... |
| 3127 | 26 | `private long[] chartNodes(GlobeFrame v)` | The chart nodes the globe draws for a view (MS3) - {plots a pixel, the chart's id, nx0, nx1, ny0, ny1} - over the part of it the view's chart draws (GlobeFrame.chartHolds(): at the plane's scales the ground past Globe... |
| 3162 | 3 | `private static long chartKey(long id, long plots, long nx, long ny)` | A chart node's key (MS3): the chart's id (GlobeFrame.chartFor()'s row and column, 13 bits) in the top 20 bits, the stride's power of two in 4, and the node's two indexes in 20 bits each (a chart reaches some 400 nodes... |
| 3177 | 18 | `private boolean paintGlobe(long deadline)` | A frame's work on the globe: in the GROUND tier the plane's far nodes near the city, their ground asked of WORKER and coloured here until the deadline, and the district pictures they lack; and the chart nodes past the... |
| 3203 | 60 | `private void askCharts(long[] r)` | The chart nodes `r` (chartNodes()) the cache lacks asked of WORKER, each once, from the middle of the range out (MS3; askNodes()'s rule for the plane's far nodes): WORKER makes the node's classes and relief (MapTiles.... |
| 3265 | 18 | `private void chartColoured(int id, long plots, long nx, long ny)` | A chart node come in: where the globe's still picture shows it, laid over again next frame - nodeColoured()'s rule for the plane's, the node's corners and mid-points from its chart (east and south of the anchor on its... |
| 3285 | 14 | `private void nodeColoured(long x0, long y0, long span)` | A far node coloured (the plane's or the globe's): where the globe's still picture shows it, laid over again next frame. |
| 3301 | 9 | `private void addPatch(double x0, double y0, double x1, double y1)` | The still picture's box to be drawn again, grown to take in another. |
| 3319 | 32 | `private void composeGlobe(int mode)` | The globe's picture of the view, drawn again when the view, the way it is drawn or what it is drawn from moved: at half resolution while the view moves (its frame a copy of half the size at twice the km a pixel), at i... |
| 3353 | 49 | `private void drawGlobePart(GlobeFrame t, int mode, int i0, int i1, int j0, int j1)` | The picture of frame t (the view, or its half) over its pixels [i0, i1) x [j0, j1), in bands on the frames' pool, into the image: the plane's nodes and, past the hand-over at the plane's scales, the view's chart nodes... |
| 3404 | 18 | `private GlobeFrame.Beyond beyond(GlobeFrame t, GlobePicture pic)` | Past the plane and the charts, in the GROUND tier: the piece drawn for this view where it is in, else the last whole picture carried, else the planet's picture; space where there is none yet. |
| 3424 | 7 | `private void drawGlobeImage(GraphicsContext gc)` | The globe's picture on the canvas: at its own size, or doubled while it was drawn at half (no smoothing - the far nodes' way). |
| 3444 | 39 | `private void askPieces(GlobeFrame view)` | The GROUND tier's pieces past the plane for a view come to rest: the far rule through the camera (GlobeFrame.groundCodes()) a PIECE_PX square at a time on WORKER, from the middle out, each one with some of its pixels ... |
| 3485 | 7 | `private void pieceIn(int gen, int[] q, byte[] b)` | A piece back from WORKER: kept while its view is the one shown, and laid over the still picture. |
| 3494 | 31 | `private void drawGlobe()` | The globe on the canvas: its picture, then over it the city - its offers and centre where the plane draws in the GROUND tier, its block lines past the reach at the plane's scales, its edge through the camera in the PI... |
| 3530 | 10 | `private double[][] onGlobe(double[] xs, double[] ys)` | A shape of plots through the camera: its corners on the screen, or null where one is not seen. |
| 3545 | 28 | `private void globeOffers(GraphicsContext gc, CityLand land, LandMarket market)` | Picked ground, hover square, drag preview and centre box through the globe camera (LND1-B: standing offers stay in the model and are not drawn on the map). |
| 3575 | 4 | `private double plotPx(double x, double y, long span)` | Pixels a plot spans on the globe where the plane's plot (x, y) is: the camera's step over `span` plots east of it over the span, 0 where either end is not seen. |
| 3581 | 15 | `private boolean cellsPath(GraphicsContext gc, List<double[]> cells)` | Cells of plots (rectangles {x0, y0, x1, y1}) as one path through the camera, each a quadrilateral of its four corners - a cell with a corner not seen left out, as boxPicks() does; false when none is in the path. |
| 3598 | 10 | `private void runsOnGlobe(GraphicsContext gc, double[][] runs, int width, boolean dashed, Color colour)` | The runs of an outline through the camera, a line each between its ends where both are seen: `width` px, solid or dashed as the plane's offers' edges are. |
| 3610 | 12 | `private double[] labelSquare(CityLand land, LandParcel p, double plotPx)` | Where an offer's number stands on the globe, the square of plots (LandMap.labelBlock()) found for the camera's scale - a number's PLACE_LABEL_FROM px in plots, to a power of two - and kept until the land moves; null w... |
| 3636 | 17 | `private void globeBlockLines(GraphicsContext gc, int level)` | The city's block lines through the camera past the reach at the plane's scales (MS2): the plane draws them faint over its whole ground where a block is at least MapFrame.BLOCK_LINES_FROM px across (blockLines()), and ... |
| 3661 | 17 | `private boolean blockLine(GraphicsContext gc, double ax, double ay, double bx, double by, int depth)` | One block line from plot (ax, ay) to (bx, by) through the camera onto the path: its ends, and its middle's plot against the chord, in two where it strays more than BLOCK_LINE_SAG_PX. |
| 3680 | 4 | `static double distanceFromChord(double[] m, double[] a, double[] b)` | How far a point is from the chord a to b, in pixels. |
| 3686 | 12 | `private void globeEdge(GraphicsContext gc, CityLand land)` | The city's edge through the camera in the PICTURE tier (spec-globe 3.7), once the city's ground is EDGE_FROM_PX across on the screen: each run of LandMap.outline() a line, white at the edge's alpha. |
| 3700 | 11 | `private void ring(GraphicsContext gc, CityLand land)` | The city's ring at its centre, at every scale on the globe (spec-globe 3.7): RING_PX round, the founding globe's light blue on a dark halo. |
| 3713 | 5 | `private void globeScaleBar(GraphicsContext gc)` | The scale bar on the globe: GlobeFrame.scaleBar() at the view's centre, its words saying so. |
| 3720 | 63 | `private void globeHover(double sx, double sy)` | The hover on the globe (spec-globe 3.7): never names undrawn standing offers (LND1-B); lights pickable squares when land tools are on. |
| 3794 | 25 | `private List<String> groundLines(long x, long y)` | What the hover card says over a pickable or picked square while the Land office is open (LND1-B): over a picked square, the current pick's area and price and how to drop it; over a pickable square, the single square's... |

### the hover's quote lifecycle (WN5d) (lines 3820-3865)

| line | len | member | says |
|---:|---:|---|---|
| 3826 | 7 | `private static void groundInto(List<String> lines, List<String> ground)` | The ground lines in the hover card where "Not the city's" stood (after its first line when the card has not that line), their last line, the blue one, at the card's foot. |
| 3839 | 14 | `private byte drawnAt(double sx, double sy)` | The ground drawn at a screen point on the globe, past the plane, as a code - its class and relief (GlobePicture.code()): where the view's chart draws it (GlobeFrame.chartHolds(), MS3: at the plane's scales the ground ... |
| 3855 | 10 | `private byte chartCode(double sx, double sy)` | The code (GlobePicture.code()) of the pixel of the view's chart node under a screen point - the node ground() lays there (GlobeFrame.chartAt()) - or -1 where the node is not in yet. |

### the keys (0.7.135; spec-globe 3.11) (lines 3866-3907)

| line | len | member | says |
|---:|---:|---|---|
| 3869 | 24 | `private boolean keys()` | A frame of the keys held: the expanded map panned by their velocity over the time since the last frame (MapFrame.keyPan(), GlobeFrame.keyPan()); all let go when the window loses the focus, whose key-ups it would not h... |
| 3895 | 12 | `boolean panKey(KeyCode k, boolean down)` | W, A, S or D pressed (`down`) or let go while the map is over the window: from UserInterface's key filter. |

### THE POINTER AND THE KEYS (lines 3908-4252)

| line | len | member | says |
|---:|---:|---|---|
| 3912 | 102 | `private void handlers()` |  |
| 4016 | 7 | `private void zoomBig(double sx, double sy, double notches)` | The wheel's or + and -'s notches at a point of the expanded map: the globe's view on Earth, the plane's elsewhere. |
| 4029 | 4 | `private long[] plotAt(double sx, double sy)` | The plot of the city's plane under a screen point as the map draws it - the plane's own frame, or on the globe the camera's, where the plane is drawn (GlobeFrame.planeHolds()) - or null where there is none (the globe'... |
| 4035 | 9 | `private double[] plotXY(double sx, double sy)` | ...as the plane's own fractions of plots {x, y} (what a box's corners are read by: LandMap.plotBox()), or null where there is none. |
| 4050 | 12 | `private long[] boxPlots(double sx0, double sy0, double sx1, double sy1)` | The plots a box between two screen points covers (LandMap.plotBox()), its four corners read through plotXY() - the plane's frame, or on the globe the camera where the plane is drawn, a corner it does not hold left out... |
| 4067 | 11 | `private boolean pressBoxes(double sx, double sy, boolean shift)` | Whether a left press at a screen point draws a box rather than pans (LND1-B): when buying tools are on, over a pickable or picked block (never invisible standing offers), or Shift anywhere. |
| 4083 | 16 | `private void click(double sx, double sy, boolean shift)` | A click on the main map (LND1-B): nation dots open their card on every page; plain ground reports buildings; with Land office buying tools on, clicking a pickable square adds it and clicking a picked square drops it. |
| 4105 | 27 | `private boolean blockClick(long x, long y)` | A click on a free square while the Land office is open (LND1-B): adds a pickable square to the pick, or drops an already-picked square (expanding any absorbed standing offer seamlessly so single squares can always be ... |
| 4134 | 5 | `private void hover(double sx, double sy)` | What the pointer is over: the hovered pickable square and the hover card. |
| 4140 | 56 | `private void hoverHere(double sx, double sy)` |  |
| 4201 | 5 | `private void cursorFor(boolean boxHere)` | The cursor says what a left press would do (MS1, BL1): the crosshair over a pickable or picked square (or anywhere with Shift held while buying tools are on), open hand where it would pan. |
| 4211 | 4 | `private static boolean isHint(String line)` | Whether a hover card's line is the blue last line telling the player what a click does. |
| 4217 | 26 | `private void showCard(List<String> lines, double sx, double sy, double vw, double vh)` | The expanded map's hover card: clamped clear of both the left panel and the right needs sidebar. |
| 4248 | 4 | `private String nameOf(int id)` | A model building's name, by its type id: the catalogue's. |

### BUYING FROM THE MAP (0.7.137, batch M6; docs/studies/spec-earth.md 3) (lines 4253-4355)

| line | len | member | says |
|---:|---:|---|---|
| 4286 | 1 | **type** `record Bought(List<Integer> ids, List<int[]> places, String title, double[] at, double[][] edge)` | A purchase from the card: the offers and drafts found listed when it was asked for, their places ({side, place, 1 for a draft or 0} each - a draft's place is where its middle lies, which no "next ground" line is about... |
| 4298 | 1 | `private boolean canPick()` | Whether the offers are drawn to be picked where the expanded map looks (star M6; with the land office's tools only, UX2: the plain ground picks nothing): on the plane at every scale, and on Earth in the globe's GROUND... |
| 4301 | 1 | `private boolean offersDrawn()` | Whether the offers are drawn where the map is now: not on the globe's picture, whose plots are under a pixel. |
| 4304 | 1 | `javafx.scene.Node buyCard()` | The buy card over the map, shown or not, and the offers it is for (UX18: MapHooksCheck 14 reads them, buying from the map staying where placing on it went). |
| 4305 | 1 | `List<Integer> buyCardOffers()` |  |
| 4308 | 7 | `private LandMap.ToScreen toScreen()` | A plot of the city's plane on the screen, as the expanded map draws it now: through the globe's camera, or the plane's frame. |
| 4317 | 3 | `private static double[] box(LandParcel p)` | An offer's box in plots, {x0, y0, x1, y1}. |
| 4322 | 11 | `private static double[] bounds(List<LandParcel> ps)` | ...and the bounds of several, or null with none. |
| 4335 | 9 | `private List<LandParcel> listed(List<Integer> ids)` | The listed offers among these ids, in their order. |
| 4346 | 9 | `private void boxed(double x0, double y0, double x1, double y1)` | A drag let go (B7, MS1, BL1, LND1-B): adds the joined blocks covered by the box and refreshes the panel's pick. |

### (LND1-B) Quick picks, unified block set, and Land office panel sync (lines 4356-4912)

| line | len | member | says |
|---:|---:|---|---|
| 4359 | 17 | `Set<Long> pickedBlocks()` | All currently picked block keys at the market's block level, including any standing offer absorbed by wholeOffers(). |
| 4377 | 14 | `private boolean isBlockPicked(Game g, long key)` |  |
| 4393 | 21 | `private void setPickedBlocks(Game g, java.util.Collection<Long> wanted)` | Replaces the current pick with the connected blocks in {@code wanted}, using merged rectangles so Earth queues one draft. |
| 4416 | 6 | `void applyQuickPick(LandQuickPicks.Pick pick)` | Lays a "Pick it for me" patch onto the main map and pans gently if it lies hidden behind the panel or off-screen. |
| 4423 | 27 | `private void centerOnPickIfHidden()` |  |
| 4452 | 26 | `List<LandQuickPicks.Pick> quickPicks()` | Up to three compact dry-land quick picks (computed off FX thread on Earth; cached synchronously on generated worlds). |
| 4479 | 1 | `boolean quickPicksPending()` |  |
| 4481 | 5 | `private void quickPicksReady()` |  |
| 4487 | 6 | `private void offersReady()` |  |
| 4494 | 1 | `List<Integer> pickIds()` |  |
| 4495 | 1 | `boolean pickPricing()` |  |
| 4496 | 1 | `boolean hasPick()` |  |
| 4497 | 1 | `String pickDropNote()` |  |
| 4498 | 1 | `LandReads.Offers pickFields(List<Integer> ids)` |  |
| 4500 | 7 | `void clearPick()` |  |
| 4508 | 9 | `void afterPurchase()` |  |
| 4519 | 4 | `private void onPickChanged()` | Updates deposit rings, warms Earth purchase ground, and refreshes the Land office panel's Your pick card (LND1-B). |
| 4524 | 3 | `private void syncLandPanel()` |  |
| 4529 | 28 | `private void showBuyCard()` | Updates deposit rings and warms Earth purchase data for the active pick (no floating buyBox popup since LND1-B). |
| 4559 | 11 | `private LandReads.Offers offerFields(List<Integer> ids)` | Drawing and Enter must use the same complete answer for the current selection (MWT2). |
| 4572 | 5 | `private List<LandReads.Purchase.Ground> purchaseGround()` | The whole shelf for Best N, and every current draft for the offer card and its funding. |
| 4578 | 5 | `int buyParcels(List<Integer> ids)` |  |
| 4584 | 3 | `boolean officePurchaseReady()` |  |
| 4589 | 6 | `boolean liveOfficePurchaseReady()` | A clock month can land between the last office draw and a press. |
| 4601 | 27 | `List<java.util.Map<Resource, long[]>> rowTypes(List<LandParcel> offers)` | The office's rows' sites by type, one map per offer in their order, or null while the worker reads them (MWT2): every redraw that draws an offer row - a click on the map, the panel's, the wide page's, the one after a ... |
| 4630 | 9 | `private void hideBuyCard()` | The card put away. |
| 4641 | 5 | `private String cardKey(List<Integer> ids)` | What the card was drawn from: the picks, the toggle, the cash and the vault, the month and the listing. |
| 4648 | 12 | `private void syncCard()` | Keeps the active pick, deposit rings, and Land office panel in sync across months, cash changes, and async Earth reads. |
| 4662 | 1 | `private void layoutBuyCard()` | The card sized to what it says, then placed (kept empty since LND1-B). |
| 4665 | 1 | `private void placeBuyCard()` | Kept as no-op since LND1-B moved Your pick into the Land office panel. |
| 4668 | 15 | `private double[] screenBox(double[] b)` | A box of plots on the screen, {x0, y0, x1, y1} round its corners as drawn now, or null when none is seen. |
| 4685 | 16 | `private void drawRings(GraphicsContext gc)` | The active pick's deposit sites, ringed wherever they lie (board 7): each a ring in its resource's colour on a dark halo. |
| 4703 | 11 | `private void drawBox(GraphicsContext gc)` | The box Shift and a drag draws (B7): the offers' pink, faint inside, dashed round. |
| 4716 | 7 | `void closeCard()` | The card's ×, Esc, a click off the offers: no picks, no card. |
| 4725 | 5 | `void dropPick(int id)` | A chip's × on a card of several: that one dropped. |
| 4732 | 5 | `void dropGround(List<Integer> drafts)` | The "Your ground" chip's ×: every draft of the picked blocks dropped, which drops the blocks they were cut from - one chip for all of them, as the card names them as one (blocks that joined through them go too, said i... |
| 4739 | 3 | `void paidOtherwise()` | The toggle moved on the panel: redraw the pick tag in the other currency. |
| 4744 | 12 | `private Bought boughtOf(List<Integer> ids)` | What a purchase from the card is of, asked for now. |
| 4758 | 11 | `void buy(List<Integer> ids)` | The card's Buy, or Enter (B2): the offers bought as the office's Buy buys them (LandScreen.buyOrFund()) - the office drawn again under the map, which stays - and the receipt by the ground; short after all, the funding... |
| 4771 | 11 | `void buyOnLoan(List<Integer> ids, Runnable issue)` | The card's bond or note (B1): issued as the funding page issues it, the offers bought on it (LandScreen.offers()' own action), and the receipt; what falls short shows the office's page, which comes back here. |
| 4784 | 12 | `void toFunding(List<Integer> ids)` | "All the ways to pay" (B5): the funding page for the picks, the map put away until the page is done and brought back at the view it left (back()). |
| 4802 | 11 | `private boolean pickOffer(long[] at)` | (UX9) An offer picked from the plain ground while the land office is drawn in the panel: the side and the place its row lights, the office told. |
| 4815 | 6 | `boolean clickOnPlot(long x, long y)` | A click on a plot while buying tools are on beside the panel (LND1-B): toggles the block if pickable or picked. |
| 4823 | 3 | `private boolean officeShown()` | Whether the land office's own page is on show - under the map's tools, which the office is drawn again beneath when something is bought; the funding page and what it falls short with are the sheet's. |
| 4828 | 4 | `private void toPage()` | (UX2) The funding page, or what it fell short with, is on show: the land tools off, the map staying on the ground under the sheet, the picks kept for the purchase (backFromFunding; back() brings the tools again). |
| 4834 | 6 | `void toOffice(int s, int p)` | "Open in the land office": the map put away on the offer's row, the office's side and pick. |
| 4842 | 9 | `void back(boolean fromFunding)` | (LND1-B) Leaving the panel's funding view keeps land tools on beside the panel and clears picks when bought. |
| 4853 | 27 | `private void showBought()` | The receipt by the ground just bought (board 6): the card's purchase, those of it no longer listed - "2 of 3 offers" when it fell short - in the office's words (LandScreen.mapReceiptNode()); with none bought, the card... |
| 4886 | 26 | `boolean cardKey(javafx.scene.input.KeyEvent e)` | Esc and Enter on the main map, from UserInterface's key filter (LND1-B): Esc closes a nation card on any page, clears an active land pick when buying tools are on, or closes a building card on plain ground; Enter buys... |

### THE NATIONS AND THEIR BORDERS (WN2; docs/studies/spec-nations.md 6.1, 8) (lines 4913-5152)

| line | len | member | says |
|---:|---:|---|---|
| 4946 | 5 | `String tradeTip()` | ...and the Trade routes chip's (WN3, MKT1). |
| 4997 | 4 | `private static synchronized CompletableFuture<NationsMap> askNationsBuild()` | The build asked of WORKER the first time it is wanted. |
| 5003 | 22 | `private static NationsMap buildNations()` | The world file opened and the map made of it, on WORKER; null (and a line in the log) where there is no file or it will not open. |
| 5062 | 5 | `private static Map<String, Double> widths()` | A bounded map of widths by string, the most recently used kept. |
| 5069 | 10 | `private double widthOf(String words, javafx.scene.text.Font font, Map<String, Double> kept)` | The width of words in a font, kept: a Text measured once per string. |
| 5081 | 11 | `private void forgetNations()` | Another city or another game: the nations of the last one are not this one's. |
| 5099 | 36 | `private void nationsUp(CityLand land)` | Asked every frame (keepUp()): on an Earth world, once a chip is on or the map is over the window - the chips are shown only once the map is built, so a player who turned both off can turn them on - the nations' map is... |
| 5137 | 6 | `private NationsMap nationsMap()` | The nations' map when it is built and this city stands on the real Earth; null on a generated world, before the build and where the world file is not here. |
| 5145 | 1 | `private Nations nationsNow()` | The game's nations when they are in for the game on the screen, else null. |
| 5148 | 4 | `private NationsMap builtMap()` | The nations' map when it is built, whatever world this is: a generated world's arrows stand by its nodes though it draws no nations. |

### the city's trade (WN3) (lines 5153-5229)

| line | len | member | says |
|---:|---:|---|---|
| 5160 | 4 | `private TradeLanes.Feed tradeFeed()` | The city's trade by partner - THE ONE SEAM the wiring filled (WN3): the game's feed over last month's trade by partner and the year to date (Game.getTradeFeed(), an immutable snapshot published through a volatile, so ... |
| 5171 | 29 | `private CallPartners partnersNow()` | The partners the month's boats and trains go to (WN7): CallPartners over the feed's snapshot when it is one (PartnerTrade.Snapshot), the city's place - the real Earth's, the spot the globe is centred on, else a genera... |
| 5202 | 6 | `private boolean standsIn()` | Whether this is a generated world whose feed names the place the city stands in, so its partners can be drawn as arrows. |
| 5210 | 9 | `private TradeLanes lanesNow(NationsMap nm)` | The lanes of the feed's figures now: the ones kept while the month, the city, the map and every figure are the same, else made again (a fraction of a millisecond; never in a frame that has them). |
| 5221 | 8 | `private TradeLanes.Arrows arrowsNow()` | A generated world's arrows of the feed's figures now, kept the same way; null where the map is not built or the feed names no stand-in. |

### the map layers (LND1-B: driven from Frame's bottom-right layers menu on every page) (lines 5230-5265)

| line | len | member | says |
|---:|---:|---|---|
| 5233 | 1 | `boolean hasEarthLayers()` | Whether Borders and Nations apply on this world (real Earth with nations map built). |
| 5236 | 1 | `boolean hasTradeRoutes()` | Whether Trade routes apply on this world (real Earth or generated world with a stand-in place). |
| 5238 | 4 | `void flipResources()` |  |
| 5243 | 4 | `void flipNations()` |  |
| 5248 | 4 | `void flipBorders()` |  |
| 5253 | 4 | `void flipTrade()` |  |
| 5259 | 6 | `private void layersFlipped()` | A layer switch flipped: saved at once, nation card closed if Nations turned off, layers menu synced, map redrawn. |

### the legend (lines 5266-5293)

| line | len | member | says |
|---:|---:|---|---|
| 5273 | 20 | `private List<String[]> nationsEntries()` | The legend's nations entries - {colour, words} - on an Earth world with the map built: the border's white while Borders is on, the dot's colour while Nations is on and the view is a globe's, and (WN3) the violet and t... |

### drawing (lines 5294-5563)

| line | len | member | says |
|---:|---:|---|---|
| 5297 | 19 | `private static void strokeRuns(GraphicsContext gc, NationsMap.Runs r)` | Runs of border stroked as ONE path - the runs are many and short, about 6,000 on the planet - 1 px, dashed NationsMap.BORDER_DASH_PX, white at BORDER_ALPHA; the width and dashes put back. |
| 5323 | 31 | `private void tradeLanes(GraphicsContext gc, NationsMap nm)` | The city's trade lanes on the globe, between the borders and the dots (WN3, board 1): TradeLanes.runs() of the view - the edges in view, each shared lane once - stroked a path to each colour and whole width (at most T... |
| 5359 | 1 | `static double clearOfRow(double top)` | A label's top, pushed down out of the alert row's band where it stands in it (UX23, CHECK 5: "Mozambique" under the marks); as it was where it clears the band. |
| 5362 | 8 | `List<double[]> placeLabelBoxes()` | The boxes of the labels the last draw wrote, {x, y, width, height} in the window: the trade arrows' names and the nations' marks'. |
| 5379 | 40 | `private void tradeArrows(GraphicsContext gc)` | A generated world's partners as arrows at the edge of its map (WN3, the study 6.4): the biggest TradeLanes.ARROWS_MAX over the floor, each at the edge on its bearing from the stand-in place the feed names - a violet a... |
| 5424 | 18 | `private static void arrow(GraphicsContext gc, double tipX, double tipY, double ux, double uy, double width, double off, boolean...` | One arrow of the edge: a shaft ARROW_LEN_PX long inward from its tip, a head at the outer end if it points out (what we sell) and at the inner end if it points in (what we buy), the whole moved `off` pixels sideways (... |
| 5444 | 8 | `private void globeNations(GraphicsContext gc)` | The globe's nations (after its picture, under the city's own drawing): the borders with Borders on, the trade's lanes with Trade routes on, the dots and labels with Nations on - each only when the map is built, and th... |
| 5457 | 19 | `private List<NationsMap.Mark> nationMarks(NationsMap nm, Nations ns)` | The dots and labels of the globe's view now (NationsMap.marks()), made again only when the view is not the one they were made for (GlobeFrame.sameView()), the year moved, the figures or the map are another's, or a fon... |
| 5478 | 41 | `private void drawMarks(GraphicsContext gc, List<NationsMap.Mark> list)` | The dots (NationsMap.DOT_ARGB at DOT_ALPHA, edged), then the labels of those that fit: the name as the board's .lbl and the figures as its .lbl2, centred, each on its halo. |
| 5526 | 15 | `private void planeBorders(GraphicsContext gc, MapFrame f)` | The borders on the city's plane (the plane's tier on Earth, and the land office's small map), after the tiles and what runs over them and before the world lines and the overlays: only the lines that cross the box of p... |
| 5543 | 20 | `private static double[] crossingBox(CityLand land, LandMarket market)` | The box of plots {x0, y0, x1, y1} of the city's land and its listed offers, as the reach is found from them (GlobeFrame.reachKm()); null with neither. |

### the pointer (lines 5564-5604)

| line | len | member | says |
|---:|---:|---|---|
| 5571 | 8 | `private List<String> nationHoverWords(double sx, double sy)` | What hovering a dot says (NationsMap.hoverWords(), its last line the blue CLICK_FOR_CARD), or null where the pointer is over no dot, Nations is off, or the city's plane is drawn under it: there the land office's hover... |
| 5581 | 6 | `private String ownerWords(double sx, double sy)` | Whose land is under the pointer, where the city's plane is not drawn: a nation's or an area's name (NationsMap.ownerName() of the exact ownerAt()); null elsewhere or with Nations off. |
| 5594 | 10 | `private boolean nationClick(double sx, double sy)` | A click on the expanded globe with Nations on, where the city's plane is not drawn under the pointer (plotAt() is null): on a dot or on a nation's land (NationsMap.nationAt(): the dot, else the exact owner) opens that... |

### the card (lines 5605-5761)

| line | len | member | says |
|---:|---:|---|---|
| 5608 | 7 | `private void showNationCard(int nation, double sx, double sy)` | A nation's card opened beside the point clicked: the buying card (and its picks) goes, as there is only ever one. |
| 5617 | 12 | `HBox nationDoors(int nation, String iso3)` | The card's doors, the row fillNationCard() puts under its grid (UX12: a row of its own, which a check presses in). |
| 5631 | 6 | `private Label tradeDoor(int nation)` | The card's door to Trade > Partners, on this nation's page: the map is put away first. |
| 5639 | 1 | `private String nationCardKey()` | What the card was drawn for: the nation and the month, which moves the year and the D$ it is struck in. |
| 5642 | 86 | `private void fillNationCard()` | The card made (again) for the nation shown, from NationsMap.card(): its head - the name, the region as a tag, a "×" - the distance under it, and its rows in a grid of three columns. |
| 5730 | 12 | `private void placeNationCard()` | The card beside the point clicked, as the buying card stands beside its offer: CARD_GAP off it, at its right else its left, level with it and CARD_MARGIN at least inside the view. |
| 5744 | 7 | `private void hideNationCard()` | The card put away. |
| 5753 | 8 | `private void syncNationCard()` | A frame's look at the card (tick()): made again when the month moved - the year's figures and the D$ it is struck in - and put away if its nation is not shown any more (Nations off, another game). |

### EXPAND: THE MAP OVER THE WHOLE WINDOW (lines 5762-6244)

| line | len | member | says |
|---:|---:|---|---|
| 5774 | 6 | `void expand()` | (LND1-B) Opens the Land office on the Buy land tab so buying tools turn on directly over the main map beside the panel. |
| 5782 | 15 | `void setLandTools(boolean on)` | (LND1-B) Turns buying tools on or off over the grounded main map (called by Frame.place() when the Land office Buy land panel opens or closes). |
| 5799 | 1 | `boolean grounded()` | The canvas is in the big pane on the frame's ground, the land office's hero left without it. |
| 5802 | 1 | `boolean landTools()` | The map is grounded with the land office's buying tools active beside the panel (LND1-B). |
| 5805 | 1 | `double headRoom()` | No separate map head since LND1-B: the map fills the ground edge-to-edge. |
| 5808 | 1 | `double sideRoom()` | No separate map side padding since LND1-B. |
| 5814 | 5 | `void besideRight(double px)` | ...as the sidebar stands now (NeedsBar.place()). |
| 5821 | 5 | `void besideLeft(double px)` | How much of the picture's left an open side panel covers (Frame.place()): hover cards and the pick tag stay clear of it. |
| 5828 | 1 | `double cardsWidth()` | The width the cards stand in: the canvas's, less what the sidebar covers. |
| 5835 | 15 | `void ground()` | The map as the ground of the window (UX2): the canvas in the big pane and the pane on the frame's ground, plain - no head, no cards, no padding, no picks, no focus taken. |
| 5855 | 15 | `void plainGround()` | The land office's buying tools off, the map staying on the ground (UX2, LND1-B): the picks dropped unless funding holds them, hover outline cleared, hover card hidden. |
| 5872 | 1 | `List<javafx.scene.Node> overCanvas()` | What stands over the canvas of the expanded map besides the map's own cards (MapCards): the key, a nation's and the hover's. |
| 5875 | 8 | `private void putOnGround()` | The canvas into the big pane and the big pane onto the ground: what both expand() and ground() begin with. |
| 5885 | 6 | `private void watchGround()` | The ground's size moves the canvas: a listener on it, put in once. |
| 5895 | 7 | `private void layMode()` | The big pane fills the ground edge-to-edge in every mode (LND1-B: no separate map head or padding). |
| 5904 | 3 | `private void layLegend()` | The legend shown while it is asked for and the replay is not filming the picture alone. |
| 5909 | 1 | `boolean legendShown()` | Whether the legend is out (Frame's legend button). |
| 5912 | 1 | `javafx.scene.Node legendNode()` | The legend's node, null before the pane is built: the goal card (FG1, GoalCard) stands aside where it covers its place. |
| 5915 | 6 | `void legendShown(boolean out)` | The legend out or put away: hidden on the ground by default, plain and with the land office's tools alike. |
| 5923 | 5 | `void cover(boolean covered)` | The wide sheet is over the map (Frame.place()): while covered no frame is drawn from time alone, input that still reaches the canvas draws as ever; uncovered, it draws once. |
| 5930 | 5 | `void zoomStep(int dir)` | One zoom step about the canvas's centre, as the + and - keys take it (Frame's buttons). |
| 5942 | 11 | `void expandOn(MiniMapFrame.Box box)` | Expanded on a box of plots (0.7.134, batch MM2): the minimap's click, the map over the window fitted on what the stamp frames (MiniMapFrame.open()) rather than on the land office's opening; Fit goes back to that. |
| 5955 | 29 | `void collapse(boolean redraw)` | Esc, the button, or the frame (UX2: Frame.place() on the office's page): the land tools off, the pane off the ground and the canvas back in the office, and the office drawn again when asked - the card's picks dropped ... |
| 5985 | 33 | `private void buildPane()` |  |
| 6025 | 22 | `private void fitPane()` | The canvas sized to the pane, which fills the frame's ground (UX2): the ground's own size - not the window's less the header - inside the padding and under the head with the land office's tools, and the whole ground p... |
| 6049 | 11 | `private void openBig()` | The expanded map on the city, as the small map opens - on Earth too (spec-globe 3.7), the globe's view on the plane's. |
| 6062 | 10 | `private void fitBig()` | Fit (0): on Earth the whole planet, facing the city, north up (spec-globe 3.7); on a generated world the city, as it opens. |
| 6074 | 1 | `static List<String[]> legendEntries(int tier)` | The legend's entries in a tier (since 0.7.135 the model's, LandMap.legend(): on the globe the kinds of ground, the city's ring and edge, in the GROUND tier its offers; on the plane the plane's), as CSS colours and words. |
| 6077 | 5 | `static List<String[]> legendEntries(int tier, boolean relief)` | ...on an Earth world with earth-2's layers (`relief`, LandMap.reliefDrawn(); ET1 slice D) also the three greys, forest on a slope and, on the plane, the shallow sea. |
| 6084 | 1 | `static List<String[]> legendEntries()` | ...the plane's, at every scale on a generated world. |
| 6096 | 3 | `static String trucksWords(int loads)` | ...and its words for N loads a truck: "Trucks: one per load" for one, "Trucks: one per 1,200 loads" for more. |
| 6104 | 3 | `static String packedWords(int packed)` | The legend's note under its entries, when the city has buildings its plans hold none of (R7; spec 5): how many are packed at its edge. |
| 6109 | 3 | `static String surplusWords(long plots)` | ...and when the city has road its streets have no room for (star RD2-4): how much, in plots. |
| 6114 | 3 | `static String trackWords(long plots)` | ...and (FR7 slice 3) when the model has track the railway's ways do not use - its main line, its sidings and its branches - how much, in plots; the model's words (LandMap.trackSurplusWords()). |
| 6129 | 38 | `private VBox legend()` |  |
| 6177 | 31 | `private void legendFor(int tier)` | The legend laid out for a tier (0.7.135, spec-globe 3.7): its entries (legendEntries()), and the ships' line on the plane alone. |
| 6210 | 1 | `private int shownTier()` | The tier the legend and the hover are for (MS2): the globe's on Earth - the plane at every scale closer than the handoff, past the reach too, where the plane's own ground is what is drawn - and the plane at every scal... |
| 6213 | 5 | `private void legendTrucks()` | The trucks' line: how many loads a truck stands for while any is drawn this frame, on the plane; hidden otherwise. |
| 6220 | 14 | `private void legendNote()` | The legend's note, from the map's packing at the city's edge once it is drawn (never planned here): what the city has no room for - on the plane. |
| 6236 | 8 | `private static void clip(Region box)` | A box's corners rounded off its contents. |

### REPLAY: CINEMATIC (TR1, 2026-10-31) (lines 6245-6314)

| line | len | member | says |
|---:|---:|---|---|
| 6270 | 1 | `private double padded(double px)` | No separate map head or padding since LND1-B. |
| 6277 | 15 | `void setCinematic(boolean on)` | Cinematic mode on or off for the expanded map: the head, the legend, the hover card and the padding gone and the cursor none, or all of it back as it was. |
| 6298 | 5 | `double[] replayView()` | The expanded map's view for the input log (InputRecorder): {1 on Earth else 0, a, b, scale, roll} - the globe's centre latitude and longitude, its km a pixel and its roll, or the plane's centre x and y, its scale and ... |
| 6305 | 4 | `void replayMonth()` | Another month of a replay's city, loaded whole, with the ground kept (UX5): what is worked out against a version that starts again at every load is worked out again. |
| 6311 | 3 | `void replayChanged()` | The city's map is another object (a replay's quick step swapped it): the view draws again, and the frame's keepUp() takes the new map, so a small map in the office and the expanded one both follow. |

### REPLAY: THE CAMERA, THE PAINT BUDGET AND THE QUICK STEP (TR1, 2026-10-31) (lines 6315-6492)

| line | len | member | says |
|---:|---:|---|---|
| 6350 | 3 | `private boolean takingSameLand(CityMap next)` | Whether the city's new map is a replay's quick step on the land on show: a replay is on and the new map is of the same world as the one shown. |
| 6361 | 12 | `private void staleAll()` | Every kept picture made stale against the new map, none thrown out: a tile picture's version and key forgotten, so the next paint() reads its inputs again and repaints it only if their stamp (a hash of the content, th... |
| 6375 | 5 | `CameraPath.View cameraView()` | The expanded map's view as a camera view (month 0: the camera puts the month on), or null when it is not expanded: on Earth the globe's centre and km a pixel, elsewhere the plane's centre and pixels a plot. |
| 6382 | 5 | `CameraPath.View cameraWhole()` | The widest view as a camera view, what Fit shows: on Earth the whole planet facing the city, on a generated world the whole world from its middle; null when the map is not expanded. |
| 6389 | 12 | `private void applyCameraView(CameraPath.View v)` | A view taken whole (a glide's, a fly's, or one of a move's load): the globe set to it and the plane following, or the plane set. |
| 6403 | 6 | `void replayShowView(CameraPath.View v)` | A view put on the expanded map by hand (TR2: Follow's logged view), as the camera's is, and what the smooth hand had still to ease let go (UX5); nothing when the map is not over the window or the view is of the other ... |
| 6411 | 13 | `private void applyMove(CameraPath.Move m)` | The smooth hand's step: the zoom about its anchor as the wheel's notch is applied, then the pan as a drag's. |
| 6430 | 50 | `private boolean replayCamera()` | One frame of the replay's camera (tick()): W A S D's velocity to the smooth hand, then the camera's Shot applied. |
| 6482 | 10 | `private boolean replayWheel(double sx, double sy, double notches)` | The wheel's notches in a replay: eased in by the smooth hand about the pointer, and a glide in flight let go; on a plain ground held to its log (UX5) nothing. |

### the move loaded before it runs (CM1) (lines 6493-7026)

| line | len | member | says |
|---:|---:|---|---|
| 6520 | 1 | **type** `private record TileCopy(long stamp, WritableImage image)` | A tile's picture as a month showed it: the stamp it was painted at and its own copy of the image (the cache paints a picture in place when its stamp moves). |
| 6523 | 1 | **type** `private record NodeCopy(long stamp, boolean partial, WritableImage image, int[] pixels)` | A far node as a month showed it: the stamp and whether it was partial, and its own copies of the image and the colours. |
| 6526 | 36 | **type** `private static final class MoveLoad` | What a loaded move holds: where the walk is, whether the run has begun, the views given up, and (for a move across months) the pictures each month showed. |
| 6555 | 6 | `MoveLoad(int serial, int of, boolean months, ReplayCity city)` _(in MapView.MoveLoad)_ |  |
| 6567 | 1 | `private boolean moveRunning()` | Whether a loaded move is running across months: the pictures come from its store. |
| 6569 | 5 | `private void beginMove(ReplayCamera cam)` |  |
| 6576 | 7 | `private void endMove()` | The move ran out, was let go, cancelled, failed or replaced: the caches are let go of for room again, down to their sizes. |
| 6585 | 6 | `void cancelMove(ReplayCamera cam)` | Release a cancelled move synchronously, restoring a load's starting month and view before its map can detach. |
| 6593 | 6 | `private void backToStart(ReplayCamera cam)` | A load that did not reach its click, ended: the view and the month back to where the move begins. |
| 6600 | 9 | `private void pin(boolean on)` |  |
| 6616 | 73 | `private boolean loadStep(ReplayCamera cam)` | One frame of the load, within REPLAY_FRAME_MS: the plan's views from the next one on, each taken (and its month shown), painted with the real paint() and left only when loadSettled() says it lacks nothing. |
| 6691 | 13 | `private void passView(MoveLoad m)` | Give an idle, incomplete view up once, remembering requests and visible cells that were never requested (CM1b). |
| 6705 | 4 | `private static long heapUsed()` |  |
| 6711 | 17 | **type** `static final class LoadMemory` | A load's incremental heap budget, with at most one collection across all its views (CM1b). |
| 6715 | 3 | `LoadMemory(long start, long most)` _(in MapView.LoadMemory)_ |  |
| 6719 | 8 | `boolean over(java.util.function.LongSupplier used, Runnable collect)` _(in MapView.LoadMemory)_ |  |
| 6730 | 1 | `boolean viewSettled()` | The view as it stands lacks nothing, outside a move: loadSettled() with nothing passed (ReplayMoveProbe's and ReplayCheck's wait for a still view). |
| 6733 | 7 | `boolean onShow()` | Whether the map is in sight (Arrival, REV-SSP1): its pane on the ground, or the land office's hero, in a window that shows, it and every parent visible. |
| 6745 | 1 | `boolean moveHeld()` | Whether a loaded move is held (CM1: ReplayMoveProbe.check(), which ReplayCheck 5d runs). |
| 6748 | 5 | `int cachesPinned()` | How many of the six picture caches are pinned (CM1: as moveHeld(); 6 while a move is loaded, 0 otherwise). |
| 6755 | 1 | `long framesDrawn()` | The frames tick() has drawn since this view was made (CM1: ReplayCheck 5d's "the normal game draws its map"). |
| 6758 | 1 | `boolean pumping()` | Whether the map's pump is running, a frame asked for (FrameBench: the map gone idle). |
| 6761 | 1 | `boolean panHeld()` | Whether W, A, S or D is held on the map (FrameBench: the keys handed away). |
| 6765 | 1 | `void wake()` | A frame asked for though no input came (Frame.place(), REV-UX2): a redraw of the window with the map in sight, a month or a building, reaches a map whose pump has stopped with nothing to draw. |
| 6769 | 4 | `void releaseKeys()` | W, A, S and D let go: the keys handed to the page or to nothing (UserInterface.panKeysTo(), REV-UX2), whose key-ups the map no longer hears, as keys() lets them go when the window loses the focus. |
| 6783 | 12 | `private boolean loadSettled(MoveLoad m)` | Whether the view as it stands lacks nothing: no far node, district picture or chart node is asked of WORKER and not back (but those a passed view left stuck), and everything the draw would read is in and current - on ... |
| 6797 | 4 | `private boolean islandsLoaded()` | A loaded plane move waits for the hatch as well as the deposits; complete answers are pinned across its months. |
| 6803 | 8 | `private boolean depositsLoaded()` | Whether the deposits the view as it stands draws are in hand, or the world's cells they are found in; else they are asked of WORKER (MWT1). |
| 6813 | 5 | `private boolean pictureComing()` | Whether the view as it stands is the planet's and the planet's first picture is being made: what a move's load waits for since it is no longer made as the city opens (MWT1). |
| 6820 | 42 | `private boolean scanView(MoveLoad m, boolean record, int month)` | The cells of the view being loaded, as loadSettled() reads them; with {@code record} (the view settled, a move across months) each is copied into the month's store. |
| 6864 | 24 | `private boolean nodesHold(MoveLoad m, long plots, long nx0, long nx1, long ny0, long ny1, MapFrame asker, boolean record, int m...` | The far nodes nx0 to nx1 and ny0 to ny1 at `plots` a pixel all coloured and current (and, with `record`, copied into the month's store); `asker` is the frame the pictures they lack are asked for by (paintNodes()). |
| 6889 | 1 | `private int cacheIndex(Pictures p)` |  |
| 6892 | 19 | `private void storeTile(MoveLoad m, int month, int cache, long key, Img img)` | A tile's picture kept as the month showed it: one copy for each stamp the tile was painted at, whatever month showed it. |
| 6913 | 19 | `private void storeNode(MoveLoad m, int month, long key, Img img)` | A far node kept as the month showed it: one copy for each stamp (and partial or not) the node was coloured at. |
| 6934 | 12 | `private boolean takeTile(Img img, int cacheIndex, long key)` | A stale tile picture given the month's copy from the store, current against the map; false where the store has none for it (the month on screen is the camera's). |
| 6948 | 18 | `private boolean takeNode(Img img, long key, long picturesKept)` | ...and a stale far node given the month's colours; on a miss its image and colours are let go (they may be the store's, not to be painted over) and the node is coloured the normal way. |
| 6971 | 12 | `private boolean drawLoading()` | The map while a move loads: nothing but the words (ReplayCamera.overlay()) on the plain ground - the walk jumps through the move's views and what it paints is not for the eye. |
| 6985 | 1 | `private boolean loading()` | Whether a replay's move is being loaded, and the canvas holds its words alone. |
| 6988 | 6 | `private void drawReady()` | The map as usual, and over it the words of a loaded move waiting for its click ("Ready - click to run"). |
| 6996 | 19 | `private void overWords(GraphicsContext gc, String words)` | Words in a box in the middle of the canvas. |
| 7017 | 9 | `private boolean replayRunsOnClick()` | A press on the map while a loaded move waits for it runs the move; one while it loads does nothing (the map under the words is not the eye's; Escape cancels); nothing outside a replay. |

### CM1: what a camera move shows unpainted (MoveTally) (lines 7027-7226)

| line | len | member | says |
|---:|---:|---|---|
| 7044 | 74 | **type** `static final class MoveTally` | What each frame of a replay's glide or fly showed that was not painted, counted (CM1, 2026-11-02): per frame the cells (a plane tile or far node, a globe plane node or chart node, a sampled screen point on the globe) ... |
| 7065 | 6 | `void reset()` _(in MapView.MoveTally)_ | Back to nothing counted: a move is about to begin. |
| 7073 | 25 | `void frame(long now, String where, long blackCells, long coarseCells, long staleCells, boolean half, long asked, long letGo)` _(in MapView.MoveTally)_ | One frame taken at {@code now} (System.nanoTime()): what it drew from, what it showed unpainted, and what it cost the worker and the caches. |
| 7100 | 17 | `String report()` _(in MapView.MoveTally)_ | The tally in a few lines: the totals, a line for each place the frames drew, and the frame rate. |
| 7122 | 1 | `MoveTally moveTally()` | The camera move tally (CM1), for ReplayMoveProbe: reset it before a move, read it after. |
| 7129 | 3 | `private long evictedNow()` | Every cache's evictions summed (Pictures.evicted). |
| 7141 | 85 | `private void tallyMove()` | The frame tick() has just painted and drawn, counted into the move tally (CM1): its cells looked up as the draw looked them up (drawTiles(), drawNodes(), drawGlobePart()), in the draw's order, so the caches' access or... |

