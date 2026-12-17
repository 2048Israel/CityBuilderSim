# GlobePicture.java - 513 lines · 45 methods · 11 constants · model

`ham/citybuildersim/GlobePicture.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The planet's picture: a code a texel on a latitude-longitude grid at ARCMIN - a World class and, since ET1, its relief - made from the Earth's data by the far rule through the grid's camera - ice and desert, the forest dithered, the rivers wide enough for a texel - and a frame of the globe drawn from it, each pixel's orthographic inverse then its texel.
> 
> WHY THIS EXISTS (0.7.132, batch E8; docs/studies/spec-globe.md 3.6,
> Jerus's Q5). The globe's widest views (GlobeFrame's PICTURE tier) show the
> whole planet at 17.6 km a pixel and more; drawing every pixel through the
> far rule would read the data afresh at every turn. The founding globe
> (E4) kept a picture of the planet at 12' of colours blended from the
> shares - no rivers, and a desert in the beach's colour - so both globes
> drew the planet unlike the map. This picture is the map's own ground: the
> far rule (EarthTerrain.farTerrain()) through a latitude-longitude grid's
> camera (EarthTerrain.grid()), a texel the 4' far layers' own cell, its
> class what the far view would draw there - the sea at the far land's
> half-contour, the large lakes, ice and the desert by land cover's bits,
> the forest dithered from the fixed grid (EarthTerrain.globeDither()), and
> the rivers stroked at least FAR_RIVER_SHARE of a texel wide (89 m and
> wider at 4') with the small lakes.
> 
> Made once for each Earth file and never saved (of()): FIRST_ARCMIN first,
> a ninth of the texels, then ARCMIN (★E8). It is a pure function of the
> data: the seed's detail is below a texel (every noise octave at its mean),
> and the globe's dither is the point's, not the city's.
> 
> A FRAME (frame()) is a view's pixels, each through the view's orthographic
> inverse (EarthProj.Ortho) to its texel and the texel's colour, space off
> the disc - in bands of rows, one a core. GlobeCheck holds the picture's
> land per 1-degree cell against the far layers', and a frame's time.
> 
> ON SCREEN (0.7.135, batch E9): every frame of the globe - this picture's,
> and the GROUND tier's composed by GlobeFrame.ground() - is cut into bands
> on one pool of daemon threads, a core each (bands(); E8's frame() made a
> pool a call); the pictures are made on a thread of their own the first
> time a screen asks (prepare(), best()); and the founding screen's globe
> is drawn by view(), the picture and then the far rule through the camera,
> so both screens draw the same planet in the same colours (spec-globe 3.8,
> Jerus's Q7) - MapCheck 13 holds it.
> 
> THE RELIEF (ET1 slice D; spec-earth2-terrain 9.3): the picture's byte is a
> CODE, the texel's World class in its low CLASS_BITS bits and its relief
> (World.FLAT to VERY_STEEP, the far rule's: the shares of the 4' blocks
> under the texel against the camera's dither, so a range is grey in as many
> texels as the data's shares say) above them: relief x World.CLASSES +
> class, 0 to CODES - 1, the order TileRaster's colour table is in
> (TileRaster.codeColours()), so a frame colours a texel by one lookup and
> mountains read grey from orbit while snow stays white (ice has no relief:
> its code is its class). WHY NOT MORE CLASSES: World's classes are what
> every reader that counts them knows; a code is this picture's own, and
> texel(), at() and the class counts read the class alone, as they did. An
> earth-1 file or a generated world has all FLAT: its codes are its classes.

**Uses:** [World](World.md) (8), [EarthData](EarthData.md) (8), [EarthTerrain](EarthTerrain.md) (5), [TileRaster](TileRaster.md) (5), [EarthMemory](EarthMemory.md) (4), [GlobeFrame](GlobeFrame.md) (4), [EarthProj](EarthProj.md) (2)

**Used by (12):** [Arrival](Arrival.md), [EarthTerrainCheck](EarthTerrainCheck.md), [FoundingScreen](FoundingScreen.md), [FrameCheck](FrameCheck.md), [GlobeCheck](GlobeCheck.md), [GlobeFrame](GlobeFrame.md), [LandMap](LandMap.md), [MapCheck](MapCheck.md), [MapView](MapView.md), [MapWaitCheck](MapWaitCheck.md), [MenuGlobe](MenuGlobe.md), [ReliefRenders](ReliefRenders.md)

## Sections

| line | section |
|---:|---|
| 162 | · making it |
| 262 | · a frame |
| 302 | THE FRAMES' POOL (0.7.135, batch E9; E8's notes 7: frame() made a pool |
| 358 | · what both screens draw it with |
| 397 | · made away from the screen |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 67 | `GlobePicture.ARCMIN` | `4` | The picture's texel, in minutes of arc: 4, the far layers' own cell (spec-globe 3.6) - 5,400 x 2,700 texels, a byte each, 14.6 MB. |
| 70 | `GlobePicture.FIRST_ARCMIN` | `12` | The picture made first, in minutes of arc: 12, three far cells a side, a ninth of the texels (spec-globe 3.6's est., ★E8) - the founding globe's own picture's texel until 0.7.135, when it came to draw this one. |
| 73 | `GlobePicture.BAND_DEG` | `1` | The picture is made a band of this many degrees of latitude at a time, one camera each, a thread a band: 1 (10 until MWT1, ★E8), since a thread told to go (run()) goes at its band's end - 18 bands were all begun at on... |
| 79 | `GlobePicture.CLASS_BITS` | `3` | The bits of a texel's code that hold its World class: 3 (World.CLASSES is 8, 1 << CLASS_BITS - checked below); its relief is above them. |
| 82 | `GlobePicture.CLASS_MASK` | `(1<<CLASS_BITS) - 1` | A code's class: its low CLASS_BITS bits. |
| 85 | `GlobePicture.CODES` | `World.RELIEFS<<CLASS_BITS` | How many codes there are: World.RELIEFS x World.CLASSES, 32 - the length of a table of colours a texel indexes (TileRaster.codeColours()). |
| 234 | `GlobePicture.KEPT` | `new HashMap<>()` | The pictures made, by the data's identity and texel: once for each Earth file, never saved. |
| 368 | `GlobePicture.SPACE` | `TileRaster.VOID` | Space round the globe: the map's own void (TileRaster.VOID), as the plane draws past the planet's rim. |
| 403 | `GlobePicture.PLAY_CORES_SHARE` | `4` | The share of the cores a picture is made on once a city's clock may run (MWT1): one in 4, one at least - the screen, the month and the month's own threads have the rest. |
| 416 | `GlobePicture.MAKING` | `new HashMap<>()` | The identities whose pictures are being made, and who to tell as each is kept. |
| 455 | `GlobePicture.MADE` | `new AtomicInteger()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 100 | `private final int arcmin, cols, rows` |  |
| 101 | `private final double perDeg` |  |
| 102 | `private final byte[] texels` |  |
| 103 | `private final String identity` |  |
| 104 | `private final double madeMs` |  |
| 312 | `private static volatile ExecutorService frames` |  |
| 400 | `private static volatile boolean played` | Whether a city's map has been open in this run (inPlay()). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 64 | 450 | **type** `public final class GlobePicture` | The planet's picture: a code a texel on a latitude-longitude grid at ARCMIN - a World class and, since ET1, its relief - made from the Earth's data by the far rule through the grid's camera - ice and desert, the fores... |
| 76 | 1 | `public static double texelKm(int arcmin)` | A texel's height on the ground, km: its arc on the sphere (EarthTerrain.M_A_DEGREE). |
| 87 | 3 | `static { ... }` |  |
| 92 | 1 | `public static byte code(int cover, int relief)` | The code of a texel of World class `cover` and relief `relief`: relief x World.CLASSES + class (the class alone at FLAT). |
| 95 | 1 | `public static int classOf(int code)` | A code's World class. |
| 98 | 1 | `public static int reliefOf(int code)` | A code's relief (World.FLAT to VERY_STEEP). |
| 106 | 9 | `private GlobePicture(int arcmin, byte[] texels, String identity, double madeMs)` |  |
| 117 | 1 | `public int arcmin()` | The picture's texel, minutes of arc. |
| 119 | 1 | `public int cols()` | Its texels across (from 180 W) and down (from 90 N). |
| 120 | 1 | `public int rows()` |  |
| 122 | 1 | `public String identity()` | The data it was made from, by identity. |
| 124 | 1 | `public double madeMs()` | How long it took to make, ms on the wall clock. |
| 126 | 1 | `public long bytes()` | What it holds, bytes: a byte a texel. |
| 129 | 1 | `public byte texel(int row, int col)` | Texel (row, col)'s World class (its code without the relief). |
| 132 | 1 | `public byte texelCode(int row, int col)` | Texel (row, col)'s code: its class and relief (code()). |
| 135 | 1 | `byte[] texels()` | Its texels' codes, row by row from the north: shared, do not write into it (GlobeCheck's); classOf() reads a code's class. |
| 138 | 3 | `public byte at(double lat, double lon)` | The World class of the texel (lat, lon) lies in. |
| 143 | 3 | `public byte codeAt(double lat, double lon)` | The code of the texel (lat, lon) lies in: its class and its relief. |
| 148 | 3 | `public int reliefAt(double lat, double lon)` | The relief of the texel (lat, lon) lies in: World.FLAT to VERY_STEEP. |
| 152 | 4 | `private int row(double lat)` |  |
| 157 | 4 | `private int col(double lon)` |  |

### making it (lines 162-261)

| line | len | member | says |
|---:|---:|---|---|
| 165 | 3 | `public static GlobePicture make(EarthData d, int arcmin, int threads)` | The data's picture at `arcmin` (a divisor of 60), made on `threads` threads a band each: the far rule through the grid's camera (EarthTerrain.grid()). |
| 169 | 9 | `private static GlobePicture make(EarthData d, int arcmin, IntSupplier threads)` |  |
| 180 | 14 | `static List<Runnable> jobs(EarthTerrain e, int arcmin, int deg, byte[] texels)` | The jobs a picture is made by, into `texels`: a band of `deg` degrees of latitude each, from the north (make()'s: BAND_DEG). |
| 196 | 36 | `static void run(List<Runnable> jobs, IntSupplier threads)` | Jobs run in their order on `threads` threads (on this one alone at one), waited for: asked again before each job, so a making told to use fewer (inPlay()) lets threads go as they finish one. |
| 237 | 3 | `public static GlobePicture of(EarthData d, int arcmin)` | The data's picture at `arcmin`, made the first time it is asked for (on as many threads as there are cores) and kept - FIRST_ARCMIN then ARCMIN, as the globe asks. |
| 241 | 10 | `private static GlobePicture of(EarthData d, int arcmin, IntSupplier threads)` |  |
| 253 | 8 | `static<T> T locked(Supplier<T> what)` | Something done under the pictures' one lock, KEPT's and MAKING's, which the screen takes every frame: at normal priority for as long, whoever does it. |

### a frame (lines 262-301)

| line | len | member | says |
|---:|---:|---|---|
| 273 | 18 | `public void frame(GlobeFrame f, int[] colours, int space, int[] out, int j0, int j1)` | Rows j0 to j1 - 1 of a frame of the view `f` into out (width x height, a pixel an int): each pixel's centre through the view's orthographic inverse to its texel, the texel's colour from `colours` - by its code from a ... |
| 293 | 8 | `public void frame(GlobeFrame f, int[] colours, int space, int[] out, int threads)` | ...the whole frame, in bands of rows, one a thread (`threads`; this one alone at one) - on the one pool the globe's frames share (FRAMES, since 0.7.135). |

### THE FRAMES' POOL (0.7.135, batch E9; E8's notes 7: frame() made a pool (lines 302-357)

| line | len | member | says |
|---:|---:|---|---|
| 310 | 1 | **type** `public interface Rows` | Rows j0 to j1 - 1 of a frame. |
| 310 | 1 | `void run(int j0, int j1)` _(in GlobePicture.Rows)_ |  |
| 315 | 15 | `static ExecutorService frames()` | The pool: as many threads as there are cores, daemons, made once. |
| 332 | 1 | `public static int cores()` | The threads a frame is cut into bands for: one a core. |
| 335 | 22 | `public static void bands(int rows, int threads, Rows job)` | A frame's `rows` rows cut into `threads` bands, run on the pool and waited for (on this thread alone at one). |

### what both screens draw it with (lines 358-396)

| line | len | member | says |
|---:|---:|---|---|
| 361 | 5 | `public static int[] colours(boolean dimmed)` | The ground's colours as the globe draws them, by code (CODES of them: a class and its relief, TileRaster.codeColours(), whose FLAT row is TileRaster.GROUND), or (`dimmed`) the world off the city's land as the expanded... |
| 379 | 17 | `public void view(GlobeFrame f, World.Key key, int[] colours, int space, int[] out)` | A view of the globe in its own tier, into out (a pixel an int, the view's width a row), on the calling thread and the pool - the founding screen's globe (0.7.135, spec-globe 3.8): in the PICTURE tier this picture's fr... |

### made away from the screen (lines 397-513)

| line | len | member | says |
|---:|---:|---|---|
| 406 | 3 | `static int threads()` | The threads a picture is made on, asked again as it goes: every core before any city's map has been open - the founding screen's, where no clock runs and the globe is what the player waits for - and a quarter of them ... |
| 411 | 3 | `public static void inPlay()` | A city's map is open, so its clock may run: from now on a picture, the one being made too, is made on a share of the cores (threads()). |
| 419 | 4 | `public static EarthData dataOf(World.Key key)` | The Earth's data an Earth world is drawn from (the screen's way to its picture); null for a generated world. |
| 425 | 7 | `public static GlobePicture best(EarthData d)` | The finest picture kept of the data: ARCMIN's once it is made, FIRST_ARCMIN's before, null before either. |
| 434 | 4 | `public static boolean making(EarthData d)` | Whether the data's pictures are being made (prepare()). |
| 440 | 4 | `static void forgetForTest()` | As at the game's start - no picture kept, no city's map opened: a check's, to see one made again. |
| 446 | 3 | `public static boolean making()` | Whether a planet's picture is being made (prepare()), for a bench's wait for a page (Arrival, REV-SSP1). |
| 451 | 3 | `public static int made()` | The pictures prepare() has finished, ever, each counted after those who asked were told: a bench's wait looks once more after one (Arrival, REV-SSP1's re-check). |
| 458 | 9 | `public static void prepare(EarthData d, Runnable kept)` | The data's pictures made on a thread of their own if they are not kept - FIRST_ARCMIN, then ARCMIN (spec-globe 3.6) - and `kept` run on that thread after each (every caller's, while they are made); the screens draw be... |
| 475 | 28 | `static void prepare(String id, Runnable kept, java.util.function.BooleanSupplier isKept, java.util.function.Consumer<Runnable> ...` | prepare()'s making for any id: none begun while `isKept` says the pictures are kept (asked under the lock), else `make` run on a thread of its own, handed the step that tells every caller, and then, under the lock in ... |
| 505 | 8 | `private static void tell(List<Runnable> told)` | Those who asked told, at normal priority: what they do may be behind a lock of the screen's. |

