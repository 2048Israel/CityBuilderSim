# EarthData.java - 1,474 lines · 135 methods · 38 constants · model

`ham/citybuildersim/EarthData.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The reader of earth-2.bin (and of earth-1.bin, whose layers it holds), the
> real Earth's ground as data: its layers' 1-degree tiles inflated into an
> LRU, the sea, lake, land-cover and far-view shares, rivers and small lakes,
> geology, places, and since ET1 the slope, the shallow sea, the sea's depth
> and the landmasses, with the file's identity.
> 
> WHY. "The world as planet Earth" (the project's spec-earth.md) needs the
> Earth's coasts, lakes, rivers, forest and geology in the game, and E0 baked
> them on 2026-10-08 into one file of 52.8 MB outside the game (tools/earth/,
> whose FORMAT.txt is the layout and earthread.py the reference reader this
> is ported from). The Earth 2 study (docs/studies/spec-earth2-terrain.md)
> added the ground's relief, the sea's depth and the landmasses as six layers
> more in the same container, earth-2.bin of 281.8 MB, which ET1 made the
> game's file (tools/earth/FORMAT-2.txt has the new layers' bytes); earth-1.bin
> still opens and reads as it always did, it is simply not this build's
> Earth. Each layer is a deflated blob a tile, java.util.zip reads them, and
> no library is added. A tile is inflated the first time it is asked for and
> kept while it is among the CACHE_BYTES most recently read, so a screen that
> reads the same few tiles over and over inflates each once (spec-earth 5:
> 126-130 microseconds a 15" tile).
> 
> WHAT IT HOLDS, a layer each (FORMAT.txt and FORMAT-2.txt have every byte):
>   - sea, lake: a 15" cell's share of sea and of lakes of 10 km2 or more, in
>     SHARE_LEVELS levels; sea + lake never passes it, and dry ground is the
>     rest. landcover: a 2' cell's forest level and its beach, desert, ice and
>     no-data bits (LC_ masks), shares of the cell's land.
>   - far.land, far.lake: 4' bands of latitude, the dry and lake shares in
>     FAR_LEVELS levels, for the far view.
>   - rivers: GRWL's centrelines, a run of vertices each with its width and
>     kind; lakes.small: a point and an area a lake under 10 km2.
>   - geology: the 0.25-degree index of USGS provinces, provinces: the table
>     it indexes; places: Natural Earth's 7,342, for search; meta: the build.
>   - earth-2's six (hasRelief()): slope, a byte a cell of the land's shares
>     at or above foothill, steep and very steep (slope() and the static
>     decoders), and slope.est, the 1-degree tiles whose shares are an
>     estimate; shallow, a cell's share of sea no deeper than 30 m; depth, a
>     1' cell's mean sea depth in a code (depthM()); landmass, a land cell's
>     landmass in a PALETTE (a tile's ids, then an index a cell: not a byte
>     grid, so grid(), cell() and at() refuse it and landmassAt() reads it,
>     kept in the LRU as the bytes it is stored in, never widened); and
>     landmasses, the text a landmass's area, cells and name come from.
> 
> WHERE A POINT FALLS. A cell holds its north and west edges: rows are counted
> from 90 N and columns from 180 W, so a point on a whole degree of latitude
> is in the tile south of it (at(), tileAt()). The longitude wraps.
> 
> A RIVER CROSSING A TILE'S EDGE is stored in every tile its box touches, so
> that a tile read alone has all of it up to its edge (rivers()). Read over
> several tiles (riversIn()), a segment is kept from the first tile it was
> read in, in tile order, and dropped from the later ones; only a segment
> whose box touches its tile's edge can be one of those, so only those are
> looked up.
> 
> THE IDENTITY (identity()) is the file's own name (its meta layer's: "earth-2"
> here, "earth-1" for earth-1.bin and for a file whose meta has none), a colon
> and the file's SHA-256: the name an Earth city's save carries (DataSave's
> earthData, since 0.7.121; spec-earth 6: the data is frozen per version, and
> a load refuses a city on another, so every city on earth-1 is refused since
> ET1); EARTH_2 is the file this build is made for.
> 
> ... (5 more lines in the source)

**Uses:** [SaveInputs](SaveInputs.md) (12), [EarthMemory](EarthMemory.md) (12), [Palette](Palette.md) (9)

**Used by (47):** [BridgeCheck](BridgeCheck.md), [BridgeView](BridgeView.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [EarthCheck](EarthCheck.md), [EarthDepositsCheck](EarthDepositsCheck.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EarthSite](EarthSite.md), [EarthTerrain](EarthTerrain.md), [EarthTerrainCheck](EarthTerrainCheck.md), [FB13Check](FB13Check.md), [Founding](Founding.md), [FoundingScreen](FoundingScreen.md), [Game](Game.md), [GatewayCheck](GatewayCheck.md), [Gateways](Gateways.md), [Geology](Geology.md), [GlobeCheck](GlobeCheck.md), [GlobePicture](GlobePicture.md), [HarbourRenders](HarbourRenders.md), [HydroCheck](HydroCheck.md), [HydroSites](HydroSites.md), [IslandLinkCheck](IslandLinkCheck.md), [IslandRailCheck](IslandRailCheck.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandClassRenders](LandClassRenders.md), [LandMap](LandMap.md), [LandNationsCheck](LandNationsCheck.md), [LandReads](LandReads.md), [LandSellers](LandSellers.md), [LandmassCheck](LandmassCheck.md), [Landmasses](Landmasses.md), [LongPlaytest](LongPlaytest.md), [MapCheck](MapCheck.md), [MapView](MapView.md), [MapWaitCheck](MapWaitCheck.md), [NewGameCheck](NewGameCheck.md), [PartnerCallsCheck](PartnerCallsCheck.md), [ReadPathCheck](ReadPathCheck.md), [ReliefRenders](ReliefRenders.md), [ReloadCheck](ReloadCheck.md), [RunRenders](RunRenders.md), [SaveFileCheck](SaveFileCheck.md), [SlopeCheck](SlopeCheck.md), [SlopeRenders](SlopeRenders.md), [WorldData](WorldData.md), [WorldDataCheck](WorldDataCheck.md)

## Sections

| line | section |
|---:|---|
| 205 | THE FILE - where the bytes come from, the header and the layer table |
| 631 | TILES AND THE LRU |
| 738 | THREADS - a read outside the lock, one reader a tile (MWT1, 2026-11-30) |
| 937 | THE LISTS - rivers and small lakes |
| 1112 | GEOLOGY, PROVINCES, PLACES AND THE META |
| 1174 | EARTH-2'S LAYERS - slope, shallow sea, depth and landmasses (ET1) |
| 1296 | · the landmass layer a tile at a time, lock-free (ET5, 2026-10-25) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 102 | `EarthData.EARTH_2` | `"earth-2:c897b2421d0b742899c034eeba84a4668f6534cae85e9c5500fa9a26172ae33b"` | The file this build reads, as a save will name it: earth-2 as the Earth 2 study baked it on 2026-10-12 at 15" (tools/earth/earth-2.sha256); the earth-1 it holds the layers of is "earth-1:b754a28f9fc1100b5e2986d6b0a17f... |
| 109 | `EarthData.DATA_FILE` | `"data/earth-2.bin"` | Where the game looks for the file, from the folder it runs in: beside the game, not in the repository (data/ is git-ignored); the game runs without it and offers the generated world (EarthSite.gameData(), 0.7.121), an... |
| 112 | `EarthData.PROPERTY` | `"cbs.earth"` | The system property that names the file instead (-Dcbs.earth=<path>), as the harnesses' runs on the full file and LongPlaytest --earth take it. |
| 115 | `EarthData.MAGIC` | `"EARTH-1\n"` | The bytes the first eight of the file are: they name the container's layout, which earth-2.bin shares with earth-1.bin, not the file. |
| 118 | `EarthData.FORMAT` | `1` | The layout's version this reads (FORMAT.txt). |
| 126 | `EarthData.CACHE_BYTES` | `24_000_000` | The inflated tiles kept, in bytes: 24 MB since MT1 (ET1-C 1), 83 tiles of earth-2's 296 KB, about five cities (spec-earth 5's 10 MB was 64 1-degree tiles of sea and lake at 115 KB, and the rest). |
| 129 | `EarthData.KIND_TILES` | `0` | A layer of 64,800 1-degree tiles, numbered (lat0 + 90) x 360 + (lon0 + 180) from the south-west corner. |
| 131 | `EarthData.KIND_BANDS` | `1` | A layer of 180 1-degree bands of latitude, numbered lat0 + 90. |
| 133 | `EarthData.KIND_WHOLE` | `2` | A layer held whole, one blob. |
| 136 | `EarthData.TILES` | `180 * 360` | The tiles in a KIND_TILES layer. |
| 139 | `EarthData.SHARE_LEVELS` | `15` | The sea and lake layers' levels: a cell's share is its value over this. |
| 141 | `EarthData.FAR_LEVELS` | `255` | The far view's levels: a cell's share is its value over this. |
| 144 | `EarthData.SLOPE_LEVELS` | `7` | The slope layer's levels in each of the foothill and steep shares (3 bits): a share is the value over this (FORMAT-2.txt). |
| 146 | `EarthData.VERY_STEEP_LEVELS` | `3` | The slope layer's levels in the very steep part of the steep ground (2 bits): the part is the value over this. |
| 148 | `EarthData.DEPTH_METRE_CODES` | `200` | A sea depth code of this or less is that many metres (0 is no sea, 1 to this the metres). |
| 150 | `EarthData.DEPTH_STEP_M` | `10` | Above DEPTH_METRE_CODES each code is this many metres deeper: 201 is 210 m, 254 is 740 m. |
| 152 | `EarthData.DEPTH_DEEPEST_CODE` | `255` | The sea depth code for the deepest sea the layer tells apart. |
| 154 | `EarthData.DEPTH_DEEPEST_M` | `750` | What the deepest code, 255, stands for and depthM() answers for it: 750 m or deeper (the layer does not say how much deeper). |
| 156 | `EarthData.SLOPE` | `"slope"` | The slope layer's name: a file has the earth-2 layers when it has this one (hasRelief()). |
| 158 | `EarthData.LANDMASS` | `"landmass"` | The landmass layer's name: a palette blob a tile, not a byte grid (landmassAt()). |
| 161 | `EarthData.LC_FOREST` | `0x0F` | Land cover's forest level, 0 to SHARE_LEVELS: the forest's share of the cell's land. |
| 163 | `EarthData.LC_BEACH` | `0x10` | Land cover's bit for bare ground at 2% of the land or more (the beach rule). |
| 165 | `EarthData.LC_DESERT` | `0x20` | Land cover's bit for bare ground at half the land or more: the founding card's desert warning (EarthSite, 0.7.121). |
| 167 | `EarthData.LC_ICE` | `0x40` | Land cover's bit for snow and ice at half the land or more: what the founding card refuses (EarthSite, 0.7.121). |
| 169 | `EarthData.LC_NO_DATA` | `0x80` | Land cover's bit for land WorldCover has no data on (south of 60 S, and GEBCO-only land). |
| 172 | `EarthData.RIVER_UNITS` | `100_000` | A river vertex's position is stored in these units a degree. |
| 174 | `EarthData.LAKE_UNITS` | `10_000` | A small lake's position is stored in these units a degree. |
| 176 | `EarthData.SMALL_LAKE_KM2` | `0.1` | A small lake's area at code 0, km2; each code is an eighth of an octave more (FORMAT.txt). |
| 178 | `EarthData.LAKE_CODES_AN_OCTAVE` | `8` | A small lake's area codes an octave. |
| 181 | `EarthData.RIVER` | `0` | GRWL's flag for a river. |
| 183 | `EarthData.TIDAL` | `2` | GRWL's flag for a tidal river. |
| 185 | `EarthData.CANAL` | `3` | GRWL's flag for a canal. |
| 195 | `EarthData.EIGHTH_OCTAVES` | `{ 0x1.0p0, 0x1.172b83c7d517bp0, 0x1.306fe0a31b715p0, 0x1.4bfdad5362a27p0, 0x1...` | 2^(k/8) for k = 0 to 7, each the double nearest the true value (worked to 60 digits): a small lake's area is SMALL_LAKE_KM2 x 2^(code/8), and StrictMath.pow misses the nearest double by one unit at 63 of the 256 codes... |
| 199 | `EarthData.LAKE_AREA` | `new double [ 256 ]` | The area a small lake's code stands for, km2, code by code. |
| 296 | `EarthData.PURCHASE` | `new ThreadLocal<>()` |  |
| 1205 | `EarthData.HAND_NAMES` | `{ { "1", "Mumbai", "Afro-Eurasia" }, { "2", "New York", "North and South Amer...` | The six biggest landmasses of earth-2, named by hand (MT1; ET1-C 2): {id, the data's most populous place on it, the name}. |
| 1261 | `EarthData.SHALLOW_M` | `30` | The depth, in metres, the shallow layer's share counts the sea to: 30 (FORMAT-2's depth.SHALLOW_M; the study's D11, ET1): the sea World.SHALLOW is drawn of. |
| 1330 | `EarthData.LANDMASS_GRIDS_KEPT` | `16` | How many landmass tiles landmassGrid() keeps read out: 16, about a megabyte (a 15" tile is 57,600 cells, a byte each). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 220 | `public final String name` |  |
| 221 | `public final int kind` |  |
| 222 | `public final int cellsPerDegree` |  |
| 223 | `public final long indexOffset` |  |
| 224 | `public final int indexLength` |  |
| 225 | `public final long dataOffset` |  |
| 226 | `public final long dataLength` |  |
| 227 | `final int number` |  |
| 228 | `final int[] entries` |  |
| 229 | `final long[] offsets` |  |
| 250 | `private final Source source` |  |
| 251 | `private final int version` |  |
| 252 | `private final List<Layer> layers` |  |
| 253 | `private final Map<String, Layer> byName` |  |
| 254 | `private final long cacheBytes` |  |
| 256 | `private final LinkedHashMap<Long, byte[]> cache` | The LRU, and the lock over it, `cached`, `inflations` and `reading`: held for a look-up or to keep a tile, never over a read (THREADS below). |
| 257 | `private long cached` |  |
| 258 | `private int inflations` |  |
| 260 | `private final Map<Long, Reading> reading` | The blobs being read now, each by one thread (blob()). |
| 262 | `private final Object identityLock` | Held by the one thread working out identity() or fileName(): nothing else takes it. |
| 263 | `private volatile String identity` |  |
| 264 | `private volatile String fileName` |  |
| 265 | `private volatile List<Province> provinces` |  |
| 266 | `private volatile List<Place> places` |  |
| 275 | `final String identity` |  |
| 276 | `final Map<Long, byte[]> bytes` |  |
| 277 | `private final boolean seaOnly` |  |
| 278 | `private long left` |  |
| 360 | `private final Path file` |  |
| 361 | `private final Tap tap` |  |
| 362 | `private final long size` |  |
| 363 | `private final FileTime modified` |  |
| 364 | `private final ConcurrentLinkedDeque<RandomAccessFile> idle` |  |
| 365 | `private final AtomicInteger opened` |  |
| 366 | `private volatile boolean closed` |  |
| 774 | `private final Thread by` |  |
| 775 | `private byte[] bytes` |  |
| 776 | `private boolean over` |  |
| 778 | `private boolean waited` | Whether one that is not at the least priority waits. |
| 943 | `final int[] lat, lon, width, flag` |  |
| 967 | `final int[] lat, lon, code` |  |
| 994 | `final byte[] b` |  |
| 995 | `int pos` |  |
| 1223 | `final int[] ids` |  |
| 1224 | `final int start` |  |
| 1225 | `final boolean wide` |  |
| 1232 | `private volatile List<Landmass> landmasses` |  |
| 1234 | `private volatile PaletteOf paletteRead` | The palette read of the landmass tile last asked for, with the inflated bytes it was read from (the LRU's own array: a palette of a few ints kept beside it, not the cells widened). |
| 1305 | `private final int cells` |  |
| 1306 | `private final int uniform` |  |
| 1307 | `private final int[] ids` |  |
| 1308 | `private final byte[] narrow` |  |
| 1309 | `private final char[] wide` |  |
| 1332 | `private final EarthMemory<Integer, LandmassGrid> landmassGrids` |  |
| 1334 | `private volatile GridOf lastGrid` | The grid landmassGrid() last answered and its tile, read with no lock: the next plot asked is nearly always on it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 99 | 1376 | **type** `public final class EarthData implements AutoCloseable` | The reader of earth-2.bin (and of earth-1.bin, whose layers it holds), the real Earth's ground as data: its layers' 1-degree tiles inflated into an LRU, the sea, lake, land-cover and far-view shares, rivers and small ... |
| 200 | 4 | `static { ... }` |  |

### THE FILE - where the bytes come from, the header and the layer table (lines 205-630)

| line | len | member | says |
|---:|---:|---|---|
| 210 | 7 | **type** `private interface Source extends AutoCloseable` | Where the bytes are read from: the file, or a copy in memory. |
| 211 | 1 | `long size()` _(in EarthData.Source)_ |  |
| 212 | 1 | `void read(long pos, byte[] into, int off, int len) throws IOException` _(in EarthData.Source)_ |  |
| 214 | 1 | `default int opened()` _(in EarthData.Source)_ | The handles of the file opened so far: none for one held in memory. |
| 215 | 1 | `void close() throws IOException` _(in EarthData.Source)_ |  |
| 219 | 30 | **type** `public static final class Layer` | One layer of the file: its header row, and for tiles and bands its index. |
| 231 | 5 | `Layer(String name, int kind, int cpd, long io, int il, long dof, long dl, int number, int[] entries, long[] offsets)` _(in EarthData.Layer)_ |  |
| 238 | 1 | `public int count()` _(in EarthData.Layer)_ | Tiles or bands in the layer; 1 for a whole one. |
| 241 | 1 | `public boolean palette()` _(in EarthData.Layer)_ | Whether the layer is the landmass layer, whose tiles are a palette and an index a cell, not a byte a cell. |
| 244 | 4 | `int gridBytes()` _(in EarthData.Layer)_ | A share tile's or band's bytes inflated, 0 for a list, a palette layer or a whole layer. |
| 269 | 3 | **type** `record PurchaseBlobs(String identity, Map<Long, byte[]> bytes)` | The map worker's immutable bytes, held independently of the LRU and valid for another reader of the same file. |
| 270 | 1 | `{ ... }` _(in EarthData.PurchaseBlobs)_ |  |
| 274 | 20 | **type** `static final class PurchaseCapture` | Retains a limited amount of the rows' existing world and field reads, without reading any extra tiles. |
| 280 | 3 | `PurchaseCapture(String identity, long limit)` _(in EarthData.PurchaseCapture)_ |  |
| 284 | 5 | `PurchaseCapture(String identity, long limit, boolean seaOnly)` _(in EarthData.PurchaseCapture)_ |  |
| 290 | 3 | `private void keep(long key, byte[] blob)` _(in EarthData.PurchaseCapture)_ |  |
| 295 | 1 | **type** `private record PurchaseScope(PurchaseBlobs warm, PurchaseCapture capture)` |  |
| 298 | 4 | `static int withPurchaseBlobs(PurchaseBlobs warm, IntSupplier buy)` |  |
| 303 | 3 | `static<T> T capturePurchaseBlobs(PurchaseCapture capture, Supplier<T> read)` |  |
| 307 | 3 | `static<T> T capturePurchaseBlobs(PurchaseBlobs warm, PurchaseCapture capture, Supplier<T> read)` |  |
| 311 | 10 | `private static<T> T purchaseScope(PurchaseScope scope, Supplier<T> action)` |  |
| 322 | 1 | `static long blobKey(Layer l, int i)` |  |
| 325 | 3 | `public static EarthData open(Path file) throws IOException` | Opens an earth file (earth-2.bin, or earth-1.bin), reading tiles from the file as they are asked for. |
| 330 | 3 | `public static EarthData open(Path file, long cacheBytes) throws IOException` | Opens an earth file with an LRU of the given bytes. |
| 335 | 3 | `static EarthData open(Path file, long cacheBytes, Tap tap) throws IOException` | Opens an earth file with an LRU of the given bytes and each read told to `tap` first, on the thread reading it with the file's handle in hand: a harness's (MapWaitCheck). |
| 339 | 9 | `static EarthData openResource(Path file, long cacheBytes, Tap tap) throws IOException` |  |
| 359 | 78 | **type** `private static final class FileSource implements Source` | The file, read by as many threads at once as ask (MWT1): a read borrows a handle and gives it back, and one is opened when none is idle. |
| 368 | 13 | `FileSource(Path file, Tap tap) throws IOException` _(in EarthData.FileSource)_ |  |
| 382 | 1 | `public long size()` _(in EarthData.FileSource)_ |  |
| 384 | 1 | `public int opened()` _(in EarthData.FileSource)_ |  |
| 386 | 17 | `public void read(long pos, byte[] into, int off, int len) throws IOException` _(in EarthData.FileSource)_ |  |
| 404 | 5 | `private RandomAccessFile handle() throws IOException` _(in EarthData.FileSource)_ |  |
| 411 | 15 | `private RandomAccessFile take() throws IOException` _(in EarthData.FileSource)_ | A handle for this thread alone until give(): an idle one, or one opened. |
| 427 | 4 | `private void give(RandomAccessFile f) throws IOException` _(in EarthData.FileSource)_ |  |
| 432 | 4 | `public void close() throws IOException` _(in EarthData.FileSource)_ |  |
| 439 | 3 | `public static EarthData of(byte[] bytes) throws IOException` | Reads a file of the earth container's layout held in memory (EarthCheck's fixture, cut from earth-2.bin). |
| 444 | 3 | `public static EarthData of(byte[] bytes, long cacheBytes) throws IOException` | Reads a file of the earth container's layout held in memory, with an LRU of the given bytes. |
| 449 | 1 | **type** `interface Tap` | Told of each read, on the thread reading it and before its bytes are: how a harness makes a read slow, or fail (MapWaitCheck). |
| 449 | 1 | `void reading(long pos, int len) throws IOException` _(in EarthData.Tap)_ |  |
| 452 | 12 | `static EarthData of(byte[] bytes, long cacheBytes, Tap tap) throws IOException` | ...and with each read told to `tap` first; null for none. |
| 466 | 1 | `int openedForTest()` | The handles of the file opened so far: a harness's (MapWaitCheck). |
| 469 | 4 | `public static Path locate()` | Where the game (EarthSite.gameData()), EarthTerrain and the harnesses find the file: the PROPERTY if it is set, else DATA_FILE if it is there; null if neither. |
| 474 | 6 | `public static Path locateResource() throws java.io.IOException` |  |
| 481 | 55 | `private EarthData(Source source, long cacheBytes) throws IOException` |  |
| 538 | 1 | `public int version()` | The layout's version (FORMAT). |
| 541 | 1 | `public List<Layer> layers()` | The layers, in the file's order. |
| 544 | 5 | `public Layer layer(String name)` | A layer by name (sea, lake, landcover, lakes.small, rivers, far.land, far.lake, geology, provinces, places, meta; earth-2 adds slope, shallow, depth, slope.est, landmass and landmasses). |
| 551 | 1 | `public boolean has(String name)` | Whether the file has a layer of that name. |
| 554 | 1 | `public long size()` | The file's length, bytes. |
| 557 | 12 | `public String fileName()` | The file's own name, from its meta layer ("earth-2" for earth-2.bin, "earth-1" for earth-1.bin and for a file whose meta has none), the prefix of identity(). |
| 570 | 16 | `private String readFileName()` |  |
| 588 | 12 | `public String identity()` | The file's name (fileName(): "earth-2" here), a colon and the file's SHA-256 in hex: the name a save carries (spec-earth 6). |
| 601 | 17 | `private String readIdentity()` |  |
| 620 | 5 | `public static String hex(byte[] b)` | Bytes as lower-case hex. |
| 627 | 3 | `public void close() throws IOException` |  |

### TILES AND THE LRU (lines 631-737)

| line | len | member | says |
|---:|---:|---|---|
| 636 | 3 | `public static int tile(int lat0, int lon0)` | The number of the 1-degree tile whose south-west corner is (lat0, lon0). |
| 641 | 1 | `public static int tileLat0(int tile)` | A tile's south edge, degrees. |
| 644 | 1 | `public static int tileLon0(int tile)` | A tile's west edge, degrees. |
| 647 | 5 | `public static int tileAt(double lat, double lon)` | The tile a point is in, a cell holding its north and west edges (see WHERE A POINT FALLS). |
| 654 | 5 | `private static double wrap360(double d)` | A number of degrees brought into [0, 360). |
| 661 | 5 | `public int entry(String layer, int i)` | A tile's (or band's) entry in its layer's index: its blob's length; 0 or less, no blob - a share tile uniform at minus this, a list tile empty. |
| 668 | 5 | `public byte[] raw(String layer)` | The bytes of a whole layer (geology, provinces, places, meta), inflated. |
| 675 | 4 | `public byte[] raw(String layer, int i)` | A tile's (or band's) bytes inflated, null where it has no blob. |
| 681 | 3 | `byte[] rawForPurchase(Layer l, int i)` | The office pins these bytes itself; a miss need not displace any of the ordinary reader's tiles. |
| 685 | 6 | `private byte[] raw(Layer l, int i, boolean store)` |  |
| 693 | 9 | `public byte[] grid(String layer, int i)` | A share layer's tile or band, every cell, a uniform one filled with its value: rows from the north, a byte a cell. |
| 704 | 10 | `public int cell(String layer, int i, int r, int c)` | One cell of a share layer's tile (or band), 0 to 255: row r from the north, column c from the west (a band's columns run all round, from 180 W). |
| 716 | 11 | `public int at(String layer, double lat, double lon)` | A share layer's value at a point, 0 to 255 (sea, lake and shallow over SHARE_LEVELS, far.land and far.lake over FAR_LEVELS, land cover by its LC_ masks, slope packed as slope() says, depth a code depthOfCode() reads). |
| 729 | 3 | `public int inflations()` | How many blobs this reader has inflated (an LRU hit inflates none, and neither does a thread that waits for another's read). |
| 734 | 3 | `public long cachedBytes()` | The inflated bytes the LRU holds now. |

### THREADS - a read outside the lock, one reader a tile (MWT1, 2026-11-30) (lines 738-936)

| line | len | member | says |
|---:|---:|---|---|
| 773 | 36 | **type** `private static final class Reading` | One blob being read by one thread; the threads that want it wait here for its bytes, or for the mark given up. |
| 781 | 3 | `synchronized void begin(int own)` _(in EarthData.Reading)_ | The reader, at its own priority for the read - unless one waits already. |
| 786 | 16 | `synchronized byte[] await(int own)` _(in EarthData.Reading)_ | The bytes once they are in, null when the read failed; the reader is lifted for a waiter whose own priority is normal or over. |
| 803 | 5 | `synchronized void end(byte[] got)` _(in EarthData.Reading)_ |  |
| 811 | 3 | `private byte[] blob(Layer l, int i, long pos, int len, int expect)` | A blob: from the LRU, from the thread that is reading it, or from the file. |
| 815 | 19 | `private byte[] blob(Layer l, int i, long pos, int len, int expect, boolean store)` |  |
| 835 | 22 | `private byte[] readOrKeep(Layer l, int i, long pos, int len, int expect, long key, boolean store)` |  |
| 859 | 8 | `private void publish(Runnable list)` | A list read out of the data published under the cache's lock, the first made kept. |
| 869 | 18 | `private byte[] readBlob(Layer l, int i, long pos, int len, int expect, long key, Reading r, int own, boolean store)` | A blob read and inflated on this thread with no lock held, at its own priority until one waits (Reading), kept, and handed to the threads that waited; its mark is given up whatever happens. |
| 888 | 14 | `private byte[] inflated(Layer l, int i, long pos, int len, int expect)` |  |
| 904 | 12 | `private void keep(long key, byte[] out)` | A blob just read into the LRU, the least recently used let go past the bound; under `cache`'s lock. |
| 918 | 18 | `public static byte[] inflate(byte[] z, int expect) throws DataFormatException` | A zlib stream inflated (java.util.zip's default, as the file's blobs are written); expect is its length if known, else 0. |

### THE LISTS - rivers and small lakes (lines 937-1111)

| line | len | member | says |
|---:|---:|---|---|
| 942 | 22 | **type** `public static final class Run` | One river run: its vertices, each a position in RIVER_UNITS a degree, a width in metres and GRWL's flag (RIVER, TIDAL, CANAL). |
| 945 | 3 | `Run(int[] lat, int[] lon, int[] width, int[] flag)` _(in EarthData.Run)_ |  |
| 950 | 1 | `public int size()` _(in EarthData.Run)_ | Its vertices. |
| 952 | 1 | `public int latUnits(int k)` _(in EarthData.Run)_ | Vertex k's latitude in RIVER_UNITS a degree, as stored. |
| 954 | 1 | `public int lonUnits(int k)` _(in EarthData.Run)_ | Vertex k's longitude in RIVER_UNITS a degree, as stored. |
| 956 | 1 | `public double lat(int k)` _(in EarthData.Run)_ | Vertex k's latitude, degrees. |
| 958 | 1 | `public double lon(int k)` _(in EarthData.Run)_ | Vertex k's longitude, degrees. |
| 960 | 1 | `public int width(int k)` _(in EarthData.Run)_ | The river's width at vertex k, metres. |
| 962 | 1 | `public int flag(int k)` _(in EarthData.Run)_ | GRWL's flag at vertex k: RIVER, TIDAL or CANAL. |
| 966 | 22 | **type** `public static final class SmallLakes` | A tile's small lakes (under 10 km2): each a point in LAKE_UNITS a degree and an area code. |
| 969 | 3 | `SmallLakes(int[] lat, int[] lon, int[] code)` _(in EarthData.SmallLakes)_ |  |
| 974 | 1 | `public int size()` _(in EarthData.SmallLakes)_ | How many. |
| 976 | 1 | `public int latUnits(int k)` _(in EarthData.SmallLakes)_ | Lake k's latitude in LAKE_UNITS a degree, as stored. |
| 978 | 1 | `public int lonUnits(int k)` _(in EarthData.SmallLakes)_ | Lake k's longitude in LAKE_UNITS a degree, as stored. |
| 980 | 1 | `public double lat(int k)` _(in EarthData.SmallLakes)_ | Lake k's latitude, degrees: its polygon's area centroid. |
| 982 | 1 | `public double lon(int k)` _(in EarthData.SmallLakes)_ | Lake k's longitude, degrees. |
| 984 | 1 | `public int code(int k)` _(in EarthData.SmallLakes)_ | Lake k's area code, 0 to 255. |
| 986 | 1 | `public double areaKm2(int k)` _(in EarthData.SmallLakes)_ | Lake k's area, km2. |
| 990 | 1 | `public static double areaOfCode(int code)` | The area a small lake's code stands for, km2: SMALL_LAKE_KM2 x 2^(code / LAKE_CODES_AN_OCTAVE). |
| 993 | 25 | **type** `private static final class Varints` | A cursor over a list blob's varints (FORMAT.txt: LEB128, signed ones zigzagged). |
| 997 | 1 | `Varints(byte[] b)` _(in EarthData.Varints)_ |  |
| 999 | 11 | `long u()` _(in EarthData.Varints)_ |  |
| 1011 | 4 | `long z()` _(in EarthData.Varints)_ |  |
| 1016 | 1 | `int byteAt()` _(in EarthData.Varints)_ |  |
| 1020 | 25 | `public List<Run> rivers(int tile)` | A tile's river runs as stored: a segment crossing the tile's edge is in it whole, both ends, as it is in every tile its box touches. |
| 1051 | 35 | `public List<Run> riversIn(int...tiles)` | The river runs of several tiles, each segment once: read in tile order, a segment already read in an earlier tile is dropped from a later one, splitting its run there (see A RIVER CROSSING A TILE'S EDGE). |
| 1088 | 4 | `private static Run part(Run r, int from, int to)` | Vertices from..to of a run, as a run. |
| 1094 | 17 | `public SmallLakes smallLakes(int tile)` | A tile's small lakes, sorted by latitude then longitude as stored. |

### GEOLOGY, PROVINCES, PLACES AND THE META (lines 1112-1173)

| line | len | member | says |
|---:|---:|---|---|
| 1117 | 1 | **type** `public record Province(int row, String code, String name, String kind, double knownMmboe)` | One USGS geologic province (WEP_PRVG): its row in the table, its code, name and class by the name rules (ocean, shield, fold belt, rift, shelf, basin, other - the game reads Geology's class, its hand-checked table ove... |
| 1120 | 1 | **type** `public record Place(String name, String ascii, String country, double lat, double lon, long population)` | One of Natural Earth's places, for search: its name, its ASCII name (the name when they are the same), country, position and population (Natural Earth's pop_max). |
| 1123 | 9 | `public int provinceAt(double lat, double lon)` | The province at a point in the raw grid: its row in provinces(), 0 for none. |
| 1134 | 12 | `public List<Province> provinces()` | The provinces, in their rows' order (row 1 first). |
| 1148 | 6 | `public Province province(int row)` | A province by its row, null for 0 or a row the table does not hold. |
| 1156 | 12 | `public List<Place> places()` | The places, most populous first. |
| 1170 | 3 | `public String meta()` | The meta layer: the build's date, sources, credits, fallbacks and counts, JSON. |

### EARTH-2'S LAYERS - slope, shallow sea, depth and landmasses (ET1) (lines 1174-1295)

| line | len | member | says |
|---:|---:|---|---|
| 1179 | 16 | **type** `public record Landmass(int id, double areaKm2, long cells, String name)` | One landmass: its id (1 is Afro-Eurasia, ids by area, largest first), its area in km2, its count of 15" cells and the name of the most populous Natural Earth place on it (empty when none). |
| 1188 | 6 | `public String words()` _(in EarthData.Landmass)_ | The landmass as a sentence names it (MT1, ET1-C): the six biggest by hand (HAND_NAMES: "Afro-Eurasia", "North and South America"), else the data's place as a possessive ("Charlottetown's"), else "" where the data name... |
| 1215 | 5 | `private static String handName(int id, String place)` | The hand name of landmass `id` whose data place is `place`, or null where it has none. |
| 1222 | 9 | **type** `private static final class Palette` | A landmass tile's palette read: the ids the tile holds, ascending, and where its indexes begin in the inflated blob (a byte each, or a big-endian short each when the palette passes 256). |
| 1227 | 3 | `Palette(int[] ids, int start, boolean wide)` _(in EarthData.Palette)_ |  |
| 1237 | 1 | `public boolean hasRelief()` | Whether the file has earth-2's ground layers (the slope and, with it, the shallow sea, the depth and the landmasses): earth-2.bin does, earth-1.bin does not. |
| 1240 | 1 | `public int slope(double lat, double lon)` | The slope layer's byte at a point, the land's shares by slope packed (slopeFoothill(), slopeSteep(), slopeVerySteep() unpack it): 0 where the cell holds no land. |
| 1243 | 1 | `public static double slopeFoothill(int b)` | The share of a slope byte's land at or above foothill (a 10% grade): bits 0 to 2 over SLOPE_LEVELS. |
| 1246 | 1 | `public static double slopeSteep(int b)` | The share of a slope byte's land at or above steep (a 30% grade, never more than the foothill share): bits 3 to 5 over SLOPE_LEVELS. |
| 1249 | 1 | `public static double slopeVerySteep(int b)` | The share of a slope byte's land at or above very steep (a 60% grade): the steep share times bits 6 and 7 over VERY_STEEP_LEVELS. |
| 1252 | 4 | `public boolean slopeEstimated(int tile)` | Whether a 1-degree tile's slope shares are an estimate from GEBCO (north of 61 N, south of 56 S, and where NASADEM has no heights), not a measure. |
| 1258 | 1 | `public boolean slopeEstimatedAt(double lat, double lon)` | Whether the slope shares at a point are an estimate (slopeEstimated() of its tile). |
| 1264 | 1 | `public double shallowShare(double lat, double lon)` | The share of the cell's sea no deeper than SHALLOW_M (30 m), 0 to 1: the shallow layer's level over SHARE_LEVELS, 0 where the cell has no sea. |
| 1267 | 6 | `public static double depthOfCode(int code)` | The metres a depth code stands for: 0 for none, 1 to DEPTH_METRE_CODES that many, above that DEPTH_STEP_M more a code, and the deepest code, DEPTH_DEEPEST_CODE, DEPTH_DEEPEST_M (750 m or deeper: the layer does not say... |
| 1275 | 1 | `public double depthM(double lat, double lon)` | The mean depth of the sea in the 1' cell at a point, metres: 0 where there is no sea (or under half a metre), DEPTH_DEEPEST_M for 750 m or deeper. |
| 1278 | 9 | `public int landmassCell(int tile, int r, int c)` | The id of the landmass a tile's cell r (from the north), c (from the west) is land of, 0 for no land. |
| 1289 | 6 | `public int landmassAt(double lat, double lon)` | The id of the landmass at a point, the cell holding its north and west edges (WHERE A POINT FALLS), 0 for no land. |

### the landmass layer a tile at a time, lock-free (ET5, 2026-10-25) (lines 1296-1474)

| line | len | member | says |
|---:|---:|---|---|
| 1304 | 24 | **type** `public static final class LandmassGrid` | One landmass tile read out of its blob into arrays of its own (ET5): the ids it holds and an index a cell, copied, so a read takes no lock and shares nothing with the blob LRU or with paletteOf()'s one-slot memory. |
| 1311 | 3 | `private LandmassGrid(int cells, int uniform, int[] ids, byte[] narrow, char[] wide)` _(in EarthData.LandmassGrid)_ |  |
| 1316 | 5 | `public int id(int r, int c)` _(in EarthData.LandmassGrid)_ | The id of the cell at row r from the north, column c from the west of the tile (0 for no land); no bounds check beyond the arrays'. |
| 1323 | 1 | `public boolean isUniform()` _(in EarthData.LandmassGrid)_ | Whether every cell of the tile holds the one id (a uniform tile: no blob), which then is id(0, 0). |
| 1326 | 1 | `public int[] ids()` _(in EarthData.LandmassGrid)_ | The ids the tile holds, ascending, 0 among them where a cell has no land: a copy. |
| 1337 | 1 | **type** `private record GridOf(int tile, LandmassGrid grid)` | A landmass tile and what was read out of it, together. |
| 1343 | 33 | `public LandmassGrid landmassGrid(int tile)` | A 1-degree tile of the landmass layer read out for lock-free reads (ET5): decoded once and kept (LANDMASS_GRIDS_KEPT). |
| 1378 | 1 | `public int landmassCellsPerDegree()` | The landmass layer's cells a degree (240, 15"): the grid landmassRow() and landmassCol() number in. |
| 1381 | 4 | `public long landmassRow(double lat)` | The row, counted in 15" cells from the north pole, of the cell holding a latitude: landmassAt()'s arithmetic, clamped to the planet. |
| 1387 | 4 | `public long landmassCol(double lon)` | The column, counted in 15" cells east from the 180th meridian, of the cell holding a longitude: landmassAt()'s arithmetic. |
| 1393 | 5 | `public int landmassTileOf(long g, long c)` | The 1-degree tile that holds the cell at row g, column c (as landmassRow() and landmassCol() number them; the column wraps round the planet). |
| 1403 | 6 | `public int landmassOfCell(long g, long c)` | The id of the landmass at the cell in row g, column c (landmassRow(), landmassCol()), read through the kept grids without a lock: 0 for no land, and for a row off the planet's north or south. |
| 1411 | 6 | `public int[] landmassIds(int tile)` | The ids a landmass tile holds, ascending, 0 (no land) among them where it has a cell without land: a uniform tile holds just its one. |
| 1419 | 1 | **type** `private record PaletteOf(byte[] blob, Palette palette)` | A landmass tile's blob and its palette, together: what paletteOf() keeps. |
| 1422 | 5 | `private Palette paletteOf(byte[] blob, int cells)` | The palette read of an inflated landmass tile, the last one kept so that a scan of a tile reads it once. |
| 1429 | 14 | `private static Palette palette(byte[] b, int cells)` | An inflated landmass tile's palette (uvarint n, then n uvarints, the ids ascending as deltas from 0) and where its cells' indexes begin; the indexes must fill the rest of the blob. |
| 1445 | 5 | `private static int idAt(Palette p, byte[] b, int index)` | The id of the cell numbered index (row x cells a row + column) in a palette's tile. |
| 1452 | 1 | `static int landmassCellOf(byte[] blob, int cells, int index)` | The id of cell number index in an inflated landmass tile of that many cells, read without the LRU (EarthCheck holds the short-index form to it, which no tile of the file needs). |
| 1455 | 13 | `public List<Landmass> landmasses()` | The landmasses, in id order (id 1 first): from the landmasses layer's text, a line each, read once. |
| 1470 | 4 | `public Landmass landmass(int id)` | A landmass by its id (1 and up), null for 0 (no land) or an id the layer does not hold. |

