package ham.citybuildersim;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * The reader of earth-2.bin (and of earth-1.bin, whose layers it holds), the
 * real Earth's ground as data: its layers' 1-degree tiles inflated into an
 * LRU, the sea, lake, land-cover and far-view shares, rivers and small lakes,
 * geology, places, and since ET1 the slope, the shallow sea, the sea's depth
 * and the landmasses, with the file's identity.
 *
 * WHY. "The world as planet Earth" (the project's spec-earth.md) needs the
 * Earth's coasts, lakes, rivers, forest and geology in the game, and E0 baked
 * them on 2026-10-08 into one file of 52.8 MB outside the game (tools/earth/,
 * whose FORMAT.txt is the layout and earthread.py the reference reader this
 * is ported from). The Earth 2 study (docs/studies/spec-earth2-terrain.md)
 * added the ground's relief, the sea's depth and the landmasses as six layers
 * more in the same container, earth-2.bin of 281.8 MB, which ET1 made the
 * game's file (tools/earth/FORMAT-2.txt has the new layers' bytes); earth-1.bin
 * still opens and reads as it always did, it is simply not this build's
 * Earth. Each layer is a deflated blob a tile, java.util.zip reads them, and
 * no library is added. A tile is inflated the first time it is asked for and
 * kept while it is among the CACHE_BYTES most recently read, so a screen that
 * reads the same few tiles over and over inflates each once (spec-earth 5:
 * 126-130 microseconds a 15" tile).
 *
 * WHAT IT HOLDS, a layer each (FORMAT.txt and FORMAT-2.txt have every byte):
 *   - sea, lake: a 15" cell's share of sea and of lakes of 10 km2 or more, in
 *     SHARE_LEVELS levels; sea + lake never passes it, and dry ground is the
 *     rest. landcover: a 2' cell's forest level and its beach, desert, ice and
 *     no-data bits (LC_ masks), shares of the cell's land.
 *   - far.land, far.lake: 4' bands of latitude, the dry and lake shares in
 *     FAR_LEVELS levels, for the far view.
 *   - rivers: GRWL's centrelines, a run of vertices each with its width and
 *     kind; lakes.small: a point and an area a lake under 10 km2.
 *   - geology: the 0.25-degree index of USGS provinces, provinces: the table
 *     it indexes; places: Natural Earth's 7,342, for search; meta: the build.
 *   - earth-2's six (hasRelief()): slope, a byte a cell of the land's shares
 *     at or above foothill, steep and very steep (slope() and the static
 *     decoders), and slope.est, the 1-degree tiles whose shares are an
 *     estimate; shallow, a cell's share of sea no deeper than 30 m; depth, a
 *     1' cell's mean sea depth in a code (depthM()); landmass, a land cell's
 *     landmass in a PALETTE (a tile's ids, then an index a cell: not a byte
 *     grid, so grid(), cell() and at() refuse it and landmassAt() reads it,
 *     kept in the LRU as the bytes it is stored in, never widened); and
 *     landmasses, the text a landmass's area, cells and name come from.
 *
 * WHERE A POINT FALLS. A cell holds its north and west edges: rows are counted
 * from 90 N and columns from 180 W, so a point on a whole degree of latitude
 * is in the tile south of it (at(), tileAt()). The longitude wraps.
 *
 * A RIVER CROSSING A TILE'S EDGE is stored in every tile its box touches, so
 * that a tile read alone has all of it up to its edge (rivers()). Read over
 * several tiles (riversIn()), a segment is kept from the first tile it was
 * read in, in tile order, and dropped from the later ones; only a segment
 * whose box touches its tile's edge can be one of those, so only those are
 * looked up.
 *
 * THE IDENTITY (identity()) is the file's own name (its meta layer's: "earth-2"
 * here, "earth-1" for earth-1.bin and for a file whose meta has none), a colon
 * and the file's SHA-256: the name an Earth city's save carries (DataSave's
 * earthData, since 0.7.121; spec-earth 6: the data is frozen per version, and
 * a load refuses a city on another, so every city on earth-1 is refused since
 * ET1); EARTH_2 is the file this build is made for.
 *
 * E1 (0.7.111) built it pure; since 0.7.115 (batch E2) EarthTerrain lays
 * the Earth's ground on a world with an Earth key from it (World.Key's data
 * is its identity) - and since 0.7.121 (batch E4) the founding screen
 * founds a city on one, the game's file found by locate(). EarthCheck holds it,
 * on a fixture of the file and, when it is named, on the file itself.
 */
    public final class EarthData implements AutoCloseable {

    /** The file this build reads, as a save will name it: earth-2 as the Earth 2 study baked it on 2026-10-12 at 15" (tools/earth/earth-2.sha256); the earth-1 it holds the layers of is "earth-1:b754a28f9fc1100b5e2986d6b0a17fec9678cc341e680ffb050782660b68c13a" (tools/earth/earth-1.sha256). */
    public static final String EARTH_2 = "earth-2:c897b2421d0b742899c034eeba84a4668f6534cae85e9c5500fa9a26172ae33b";

    /**
     * Where the game looks for the file, from the folder it runs in: beside the game, not in the repository (data/ is git-ignored); the game runs without it and offers the generated world (EarthSite.gameData(), 0.7.121), and EarthCheck, EarthTerrainCheck, EarthFoundingCheck and EarthTerrain.source() (for a key whose data nothing registered) look here.
     * How it gets here (since f99d62c, 2026-10-11; earth-2 since ET1): it is the asset of the GitHub release earth-2, and tools/earth/get-earth.bat checks data/earth-2.bin against tools/earth/earth-2.sha256 and downloads it when it is missing or bad; Play CityBuilderSim.bat and Build EXE.bat call that script first, and the EXE build carries the file into the built game and its zip.
     * A new Earth is a new file, hash file and release: change the three names at the top of get-earth.bat together with this (and EARTH_2, the identity the new file has).
     */
    public static final String DATA_FILE = "data/earth-2.bin";

    /** The system property that names the file instead (-Dcbs.earth=<path>), as the harnesses' runs on the full file and LongPlaytest --earth take it. */
    public static final String PROPERTY = "cbs.earth";

    /** The bytes the first eight of the file are: they name the container's layout, which earth-2.bin shares with earth-1.bin, not the file. */
    public static final String MAGIC = "EARTH-1\n";

    /** The layout's version this reads (FORMAT.txt). */
    public static final int FORMAT = 1;

    /**
     * The inflated tiles kept, in bytes: 24 MB since MT1 (ET1-C 1), 83 tiles of earth-2's 296 KB, about five cities
     * (spec-earth 5's 10 MB was 64 1-degree tiles of sea and lake at 115 KB, and the rest). WHY: earth-2's tile with
     * every layer inflated is 296 KB, so 10 MB kept 33 tiles where earth-1 kept 83, and a far node (Rotterdam's
     * 54 of 80 ms, MP1-C) re-inflated what a city's own ring had just pushed out.
     */
    public static final long CACHE_BYTES = 24_000_000;

    /** A layer of 64,800 1-degree tiles, numbered (lat0 + 90) x 360 + (lon0 + 180) from the south-west corner. */
    public static final int KIND_TILES = 0;
    /** A layer of 180 1-degree bands of latitude, numbered lat0 + 90. */
    public static final int KIND_BANDS = 1;
    /** A layer held whole, one blob. */
    public static final int KIND_WHOLE = 2;

    /** The tiles in a KIND_TILES layer. */
    public static final int TILES = 180 * 360;

    /** The sea and lake layers' levels: a cell's share is its value over this. */
    public static final int SHARE_LEVELS = 15;
    /** The far view's levels: a cell's share is its value over this. */
    public static final int FAR_LEVELS = 255;

    /** The slope layer's levels in each of the foothill and steep shares (3 bits): a share is the value over this (FORMAT-2.txt). */
    public static final int SLOPE_LEVELS = 7;
    /** The slope layer's levels in the very steep part of the steep ground (2 bits): the part is the value over this. */
    public static final int VERY_STEEP_LEVELS = 3;
    /** A sea depth code of this or less is that many metres (0 is no sea, 1 to this the metres). */
    public static final int DEPTH_METRE_CODES = 200;
    /** Above DEPTH_METRE_CODES each code is this many metres deeper: 201 is 210 m, 254 is 740 m. */
    public static final int DEPTH_STEP_M = 10;
    /** The sea depth code for the deepest sea the layer tells apart. */
    public static final int DEPTH_DEEPEST_CODE = 255;
    /** What the deepest code, 255, stands for and depthM() answers for it: 750 m or deeper (the layer does not say how much deeper). */
    public static final double DEPTH_DEEPEST_M = 750;
    /** The slope layer's name: a file has the earth-2 layers when it has this one (hasRelief()). */
    public static final String SLOPE = "slope";
    /** The landmass layer's name: a palette blob a tile, not a byte grid (landmassAt()). */
    public static final String LANDMASS = "landmass";

    /** Land cover's forest level, 0 to SHARE_LEVELS: the forest's share of the cell's land. */
    public static final int LC_FOREST = 0x0F;
    /** Land cover's bit for bare ground at 2% of the land or more (the beach rule). */
    public static final int LC_BEACH = 0x10;
    /** Land cover's bit for bare ground at half the land or more: the founding card's desert warning (EarthSite, 0.7.121). */
    public static final int LC_DESERT = 0x20;
    /** Land cover's bit for snow and ice at half the land or more: what the founding card refuses (EarthSite, 0.7.121). */
    public static final int LC_ICE = 0x40;
    /** Land cover's bit for land WorldCover has no data on (south of 60 S, and GEBCO-only land). */
    public static final int LC_NO_DATA = 0x80;

    /** A river vertex's position is stored in these units a degree. */
    public static final int RIVER_UNITS = 100_000;
    /** A small lake's position is stored in these units a degree. */
    public static final int LAKE_UNITS = 10_000;
    /** A small lake's area at code 0, km2; each code is an eighth of an octave more (FORMAT.txt). */
    public static final double SMALL_LAKE_KM2 = 0.1;
    /** A small lake's area codes an octave. */
    public static final int LAKE_CODES_AN_OCTAVE = 8;

    /** GRWL's flag for a river. */
    public static final int RIVER = 0;
    /** GRWL's flag for a tidal river. */
    public static final int TIDAL = 2;
    /** GRWL's flag for a canal. */
    public static final int CANAL = 3;

    /**
     * 2^(k/8) for k = 0 to 7, each the double nearest the true value (worked
     * to 60 digits): a small lake's area is SMALL_LAKE_KM2 x 2^(code/8), and
     * StrictMath.pow misses the nearest double by one unit at 63 of the 256
     * codes, where earthread.py's (C's) pow does not; a power of two times
     * these is exact, so every code's area is the nearest double times 0.1,
     * as earthread.py's is.
     */
    private static final double[] EIGHTH_OCTAVES = { 0x1.0p0, 0x1.172b83c7d517bp0, 0x1.306fe0a31b715p0, 0x1.4bfdad5362a27p0,
            0x1.6a09e667f3bcdp0, 0x1.8ace5422aa0dbp0, 0x1.ae89f995ad3adp0, 0x1.d5818dcfba487p0 };

    /** The area a small lake's code stands for, km2, code by code. */
    private static final double[] LAKE_AREA = new double[256];
    static {
        if (EIGHTH_OCTAVES.length != LAKE_CODES_AN_OCTAVE) throw new IllegalStateException("a small lake's codes an octave");
        for (int c = 0; c < 256; c++) LAKE_AREA[c] = SMALL_LAKE_KM2 * Math.scalb(EIGHTH_OCTAVES[c % LAKE_CODES_AN_OCTAVE], c / LAKE_CODES_AN_OCTAVE);
    }

    /* =====================================================================
       THE FILE - where the bytes come from, the header and the layer table
       ===================================================================== */

    /** Where the bytes are read from: the file, or a copy in memory. */
    private interface Source extends AutoCloseable {
        long size();
        void read(long pos, byte[] into, int off, int len) throws IOException;
        /** The handles of the file opened so far: none for one held in memory. */
        default int opened() { return 0; }
        @Override void close() throws IOException;
    }

    /** One layer of the file: its header row, and for tiles and bands its index. */
    public static final class Layer {
        public final String name;
        public final int kind;
        public final int cellsPerDegree;
        public final long indexOffset;
        public final int indexLength;
        public final long dataOffset;
        public final long dataLength;
        final int number;
        final int[] entries;
        final long[] offsets;

        Layer(String name, int kind, int cpd, long io, int il, long dof, long dl, int number, int[] entries, long[] offsets) {
            this.name = name; this.kind = kind; this.cellsPerDegree = cpd;
            this.indexOffset = io; this.indexLength = il; this.dataOffset = dof; this.dataLength = dl;
            this.number = number; this.entries = entries; this.offsets = offsets;
        }

        /** Tiles or bands in the layer; 1 for a whole one. */
        public int count() { return entries == null ? 1 : entries.length; }

        /** Whether the layer is the landmass layer, whose tiles are a palette and an index a cell, not a byte a cell. */
        public boolean palette() { return name.equals(LANDMASS); }

        /** A share tile's or band's bytes inflated, 0 for a list, a palette layer or a whole layer. */
        int gridBytes() {
            if (cellsPerDegree == 0 || kind == KIND_WHOLE || palette()) return 0;
            return kind == KIND_TILES ? cellsPerDegree * cellsPerDegree : cellsPerDegree * 360 * cellsPerDegree;
        }
    }

    private final Source source;
    private final int version;
    private final List<Layer> layers;
    private final Map<String, Layer> byName = new LinkedHashMap<>();
    private final long cacheBytes;
    /** The LRU, and the lock over it, `cached`, `inflations` and `reading`: held for a look-up or to keep a tile, never over a read (THREADS below). */
    private final LinkedHashMap<Long, byte[]> cache = new LinkedHashMap<>(64, 0.75f, true);
    private long cached;
    private int inflations;
    /** The blobs being read now, each by one thread (blob()). */
    private final Map<Long, Reading> reading = new HashMap<>();
    /** Held by the one thread working out identity() or fileName(): nothing else takes it. */
    private final Object identityLock = new Object();
    private volatile String identity;
    private volatile String fileName;
    private volatile List<Province> provinces;
    private volatile List<Place> places;

    /** The map worker's immutable bytes, held independently of the LRU and valid for another reader of the same file. */
    record PurchaseBlobs(String identity, Map<Long, byte[]> bytes) {
        PurchaseBlobs { bytes = Map.copyOf(bytes); }
    }

    /** Retains a limited amount of the rows' existing world and field reads, without reading any extra tiles. */
    static final class PurchaseCapture {
        final String identity;
        final Map<Long, byte[]> bytes = new HashMap<>();
        private final boolean seaOnly;
        private long left;

        PurchaseCapture(String identity, long limit) {
            this(identity, limit, false);
        }

        PurchaseCapture(String identity, long limit, boolean seaOnly) {
            this.identity = identity;
            this.left = limit;
            this.seaOnly = seaOnly;
        }

        private void keep(long key, byte[] blob) {
            if (blob.length <= left && bytes.putIfAbsent(key, blob) == null) left -= blob.length;
        }
    }

    private record PurchaseScope(PurchaseBlobs warm, PurchaseCapture capture) { }
    private static final ThreadLocal<PurchaseScope> PURCHASE = new ThreadLocal<>();

    static int withPurchaseBlobs(PurchaseBlobs warm, IntSupplier buy) {
        if (warm == null) return buy.getAsInt();
        return purchaseScope(new PurchaseScope(warm, null), buy::getAsInt);
    }

    static <T> T capturePurchaseBlobs(PurchaseCapture capture, Supplier<T> read) {
        return capturePurchaseBlobs(null, capture, read);
    }

    static <T> T capturePurchaseBlobs(PurchaseBlobs warm, PurchaseCapture capture, Supplier<T> read) {
        return purchaseScope(new PurchaseScope(warm, capture), read);
    }

    private static <T> T purchaseScope(PurchaseScope scope, Supplier<T> action) {
        PurchaseScope before = PURCHASE.get();
        PURCHASE.set(scope);
        try {
            return action.get();
        } finally {
            if (before == null) PURCHASE.remove();
            else PURCHASE.set(before);
        }
    }

    static long blobKey(Layer l, int i) { return ((long) l.number << 32) | i; }

    /** Opens an earth file (earth-2.bin, or earth-1.bin), reading tiles from the file as they are asked for. */
    public static EarthData open(Path file) throws IOException {
        return open(file, CACHE_BYTES);
    }

    /** Opens an earth file with an LRU of the given bytes. */
    public static EarthData open(Path file, long cacheBytes) throws IOException {
        return open(file, cacheBytes, null);
    }

    /** Opens an earth file with an LRU of the given bytes and each read told to `tap` first, on the thread reading it with the file's handle in hand: a harness's (MapWaitCheck). */
    static EarthData open(Path file, long cacheBytes, Tap tap) throws IOException {
        return SaveInputs.nonSave(SaveInputs.External.RESOURCE, "EarthData resource", () -> openResource(file, cacheBytes, tap));
    }

    static EarthData openResource(Path file, long cacheBytes, Tap tap) throws IOException {
        FileSource s = new FileSource(file, tap);
        try {
            return new EarthData(s, cacheBytes);
        } catch (IOException | RuntimeException e) {
            s.close();
            throw e;
        }
    }

    /**
     * The file, read by as many threads at once as ask (MWT1): a read borrows a handle and gives it back, and one is opened
     * when none is idle. WHY more than one: a handle has one position, so through one every thread's read waits for every
     * other's (a FileChannel's read at a position does too, on Windows). WHY a RandomAccessFile: a FileChannel is
     * interruptible, so the hover's superseded quote, which the screen's thread interrupts (LandMap.Quotes), shut the channel
     * it was in - the Earth's file, for the rest of the run, when there was one - and on Windows the thread that interrupts
     * waits for that read to come back from the disk first. A read through this knows nothing of interrupts: whoever cancels
     * waits for nothing, and the thread keeps its interrupt. A handle opened later must be of the file first opened - the same
     * size and time - or the read is refused: a file swapped under a running game is not read half of each.
     */
    private static final class FileSource implements Source {
        private final Path file;
        private final Tap tap;
        private final long size;
        private final FileTime modified;
        private final ConcurrentLinkedDeque<RandomAccessFile> idle = new ConcurrentLinkedDeque<>();
        private final AtomicInteger opened = new AtomicInteger();
        private volatile boolean closed;

        FileSource(Path file, Tap tap) throws IOException {
            this.file = file;
            this.tap = tap;
            RandomAccessFile first = handle();
            try {
                size = first.length();
                modified = SaveInputs.getLastModifiedTime(file);
            } catch (IOException | RuntimeException e) {
                first.close();
                throw e;
            }
            idle.push(first);
        }

        public long size() { return size; }

        public int opened() { return opened.get(); }

        public void read(long pos, byte[] into, int off, int len) throws IOException {
            RandomAccessFile f = take();
            boolean whole = false;
            try {
                if (tap != null) tap.reading(pos, len);
                f.seek(pos);
                for (int done = 0; done < len; ) {
                    int n = f.read(into, off + done, len - done);
                    if (n < 0) throw new IOException("earth data: the file ends at " + (pos + done));
                    done += n;
                }
                whole = true;
            } finally {
                if (whole) give(f);
                else f.close();
            }
        }

        private RandomAccessFile handle() throws IOException {
            RandomAccessFile f = SaveInputs.nonSave(SaveInputs.External.RESOURCE, "Earth data handle", () -> SaveInputs.randomAccessFile(file));
            opened.incrementAndGet();
            return f;
        }

        /** A handle for this thread alone until give(): an idle one, or one opened. */
        private RandomAccessFile take() throws IOException {
            if (closed) throw new IOException("earth data: " + file + " is closed");
            RandomAccessFile f = idle.poll();
            if (f != null) return f;
            f = handle();
            try {
                BasicFileAttributes now = SaveInputs.nonSave(SaveInputs.External.RESOURCE, "Earth data identity", () -> SaveInputs.readAttributes(file, BasicFileAttributes.class));
                if (now.size() != size || !now.lastModifiedTime().equals(modified)) throw new IOException("earth data: " + file + " is not the file that was opened ("
                        + size + " bytes, " + modified + "; now " + now.size() + ", " + now.lastModifiedTime() + ")");
            } catch (IOException | RuntimeException e) {
                f.close();
                throw e;
            }
            return f;
        }

        private void give(RandomAccessFile f) throws IOException {
            idle.push(f);
            if (closed) close();        // closed while this read was out: its handle goes too
        }

        public void close() throws IOException {
            closed = true;
            for (RandomAccessFile f; (f = idle.poll()) != null; ) f.close();
        }
    }

    /** Reads a file of the earth container's layout held in memory (EarthCheck's fixture, cut from earth-2.bin). */
    public static EarthData of(byte[] bytes) throws IOException {
        return of(bytes, CACHE_BYTES);
    }

    /** Reads a file of the earth container's layout held in memory, with an LRU of the given bytes. */
    public static EarthData of(byte[] bytes, long cacheBytes) throws IOException {
        return of(bytes, cacheBytes, null);
    }

    /** Told of each read, on the thread reading it and before its bytes are: how a harness makes a read slow, or fail (MapWaitCheck). */
    interface Tap { void reading(long pos, int len) throws IOException; }

    /** ...and with each read told to `tap` first; null for none. */
    static EarthData of(byte[] bytes, long cacheBytes, Tap tap) throws IOException {
        Source s = new Source() {
            public long size() { return bytes.length; }
            public void read(long pos, byte[] into, int off, int len) throws IOException {
                if (tap != null) tap.reading(pos, len);
                if (pos < 0 || pos + len > bytes.length) throw new IOException("earth data: " + len + " bytes at " + pos + " past the end, " + bytes.length);
                System.arraycopy(bytes, (int) pos, into, off, len);
            }
            public void close() { }
        };
        return new EarthData(s, cacheBytes);
    }

    /** The handles of the file opened so far: a harness's (MapWaitCheck). */
    int openedForTest() { return source.opened(); }

    /** Where the game (EarthSite.gameData()), EarthTerrain and the harnesses find the file: the PROPERTY if it is set, else DATA_FILE if it is there; null if neither. */
    public static Path locate() {
        try { return SaveInputs.nonSave(SaveInputs.External.RESOURCE, "EarthData resource", () -> locateResource()); }
        catch (java.io.IOException failure) { throw new UncheckedIOException(failure); }
    }

    public static Path locateResource() throws java.io.IOException {
        String named = System.getProperty(PROPERTY);
        if (named != null && !named.isBlank()) return Path.of(named);
        Path here = Path.of(DATA_FILE);
        return SaveInputs.isRegularFile(here) ? here : null;
    }

    private EarthData(Source source, long cacheBytes) throws IOException {
        this.source = source;
        this.cacheBytes = cacheBytes;
        long size = source.size();
        byte[] head = new byte[(int) Math.min(size, 16 + 64 * (2 + 255 + 33))];
        source.read(0, head, 0, head.length);
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(head));
        byte[] magic = new byte[8];
        in.readFully(magic);
        if (!MAGIC.equals(new String(magic, StandardCharsets.ISO_8859_1))) throw new IOException("earth data: not an earth file (it begins " + Arrays.toString(magic) + ")");
        version = in.readInt();
        if (version != FORMAT) throw new IOException("earth data: layout version " + version + ", and this build reads " + FORMAT);
        int n = in.readInt();
        if (n < 1 || n > 64) throw new IOException("earth data: " + n + " layers");
        List<Layer> list = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            String name = in.readUTF();
            int kind = in.readByte();
            int cpd = in.readInt();
            long io = in.readLong();
            int il = in.readInt();
            long dof = in.readLong();
            long dl = in.readLong();
            if (kind < KIND_TILES || kind > KIND_WHOLE) throw new IOException("earth data: layer " + name + " of kind " + kind);
            if (io < 0 || il < 0 || io + il > size || dof < 0 || dl < 0 || dof + dl > size) throw new IOException("earth data: layer " + name + " lies past the end of the file");
            int[] entries = null;
            long[] offsets = null;
            if (kind != KIND_WHOLE) {
                int count = kind == KIND_TILES ? TILES : 180;
                byte[] z = new byte[il];
                source.read(io, z, 0, il);
                byte[] raw;
                try {
                    raw = inflate(z, 4 * count);
                } catch (DataFormatException e) {
                    throw new IOException("earth data: layer " + name + "'s index does not inflate", e);
                }
                if (raw.length != 4 * count) throw new IOException("earth data: layer " + name + "'s index holds " + raw.length + " bytes, not " + 4 * count);
                entries = new int[count];
                offsets = new long[count];
                ByteBuffer b = ByteBuffer.wrap(raw);
                long at = dof;
                for (int i = 0; i < count; i++) {
                    entries[i] = b.getInt();
                    offsets[i] = at;
                    if (entries[i] > 0) at += entries[i];
                }
                if (at != dof + dl) throw new IOException("earth data: layer " + name + "'s blobs come to " + (at - dof) + " bytes, and its header says " + dl);
            }
            Layer layer = new Layer(name, kind, cpd, io, il, dof, dl, k, entries, offsets);
            list.add(layer);
            byName.put(name, layer);
        }
        layers = Collections.unmodifiableList(list);
    }

    /** The layout's version (FORMAT). */
    public int version() { return version; }

    /** The layers, in the file's order. */
    public List<Layer> layers() { return layers; }

    /** A layer by name (sea, lake, landcover, lakes.small, rivers, far.land, far.lake, geology, provinces, places, meta; earth-2 adds slope, shallow, depth, slope.est, landmass and landmasses). */
    public Layer layer(String name) {
        Layer l = byName.get(name);
        if (l == null) throw new IllegalArgumentException("earth data has no layer " + name);
        return l;
    }

    /** Whether the file has a layer of that name. */
    public boolean has(String name) { return byName.containsKey(name); }

    /** The file's length, bytes. */
    public long size() { return source.size(); }

    /** The file's own name, from its meta layer ("earth-2" for earth-2.bin, "earth-1" for earth-1.bin and for a file whose meta has none), the prefix of identity(). */
    public String fileName() {
        if (fileName != null) return fileName;
        int was = EarthMemory.ceiling();
        try {
            synchronized (identityLock) {
                if (fileName == null) fileName = readFileName();
                return fileName;
            }
        } finally {
            EarthMemory.backTo(was);
        }
    }

    private String readFileName() {
        if (has("meta")) {
            try {
                Layer m = layer("meta");
                byte[] z = new byte[(int) m.dataLength];
                source.read(m.dataOffset, z, 0, z.length);
                var n = com.google.gson.JsonParser.parseString(new String(inflate(z, 0), StandardCharsets.UTF_8)).getAsJsonObject().get("name");
                if (n != null && n.isJsonPrimitive() && !n.getAsString().isBlank()) return n.getAsString();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            } catch (DataFormatException e) {
                throw new UncheckedIOException(new IOException("earth data: the meta does not inflate", e));
            }
        }
        return "earth-1";
    }

    /** The file's name (fileName(): "earth-2" here), a colon and the file's SHA-256 in hex: the name a save carries (spec-earth 6). Read once, then kept and answered with no lock (the globe asks it every frame it draws). */
    public String identity() {
        if (identity != null) return identity;
        int was = EarthMemory.ceiling();
        try {
            synchronized (identityLock) {
                if (identity == null) identity = readIdentity();
                return identity;
            }
        } finally {
            EarthMemory.backTo(was);
        }
    }

    private String readIdentity() {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[1 << 20];
            long size = source.size();
            for (long pos = 0; pos < size; pos += buf.length) {
                int len = (int) Math.min(buf.length, size - pos);
                source.read(pos, buf, 0, len);
                md.update(buf, 0, len);
            }
            return fileName() + ":" + hex(md.digest());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Bytes as lower-case hex. */
    public static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) sb.append(Character.forDigit((x >> 4) & 15, 16)).append(Character.forDigit(x & 15, 16));
        return sb.toString();
    }

    @Override
    public void close() throws IOException {
        source.close();
    }

    /* =====================================================================
       TILES AND THE LRU
       ===================================================================== */

    /** The number of the 1-degree tile whose south-west corner is (lat0, lon0). */
    public static int tile(int lat0, int lon0) {
        return (lat0 + 90) * 360 + (lon0 + 180);
    }

    /** A tile's south edge, degrees. */
    public static int tileLat0(int tile) { return tile / 360 - 90; }

    /** A tile's west edge, degrees. */
    public static int tileLon0(int tile) { return tile % 360 - 180; }

    /** The tile a point is in, a cell holding its north and west edges (see WHERE A POINT FALLS). */
    public static int tileAt(double lat, double lon) {
        int row = (int) Math.min(179, Math.max(0, StrictMath.floor(90 - lat)));
        int col = (int) StrictMath.floor(wrap360(lon + 180)) % 360;
        return tile(89 - row, col - 180);
    }

    /** A number of degrees brought into [0, 360). */
    private static double wrap360(double d) {
        double t = d % 360;
        if (t < 0) t += 360;
        return t >= 360 ? t - 360 : t;
    }

    /** A tile's (or band's) entry in its layer's index: its blob's length; 0 or less, no blob - a share tile uniform at minus this, a list tile empty. */
    public int entry(String layer, int i) {
        Layer l = layer(layer);
        if (l.kind == KIND_WHOLE) throw new IllegalArgumentException(layer + " is held whole");
        return l.entries[i];
    }

    /** The bytes of a whole layer (geology, provinces, places, meta), inflated. */
    public byte[] raw(String layer) {
        Layer l = layer(layer);
        if (l.kind != KIND_WHOLE) throw new IllegalArgumentException(layer + " is held a tile at a time");
        return blob(l, 0, l.dataOffset, (int) l.dataLength, 0);
    }

    /** A tile's (or band's) bytes inflated, null where it has no blob. Kept in the LRU and shared: do not write into them. */
    public byte[] raw(String layer, int i) {
        Layer l = layer(layer);
        return raw(l, i, true);
    }

    /** The office pins these bytes itself; a miss need not displace any of the ordinary reader's tiles. */
    byte[] rawForPurchase(Layer l, int i) {
        return raw(l, i, false);
    }

    private byte[] raw(Layer l, int i, boolean store) {
        if (l.kind == KIND_WHOLE) return blob(l, 0, l.dataOffset, (int) l.dataLength, 0, store);
        int e = l.entries[i];
        if (e <= 0) return null;
        return blob(l, i, l.offsets[i], e, l.gridBytes(), store);
    }

    /** A share layer's tile or band, every cell, a uniform one filled with its value: rows from the north, a byte a cell. Shared when it came from the LRU: do not write into it. */
    public byte[] grid(String layer, int i) {
        Layer l = layer(layer);
        if (l.gridBytes() == 0) throw new IllegalArgumentException(layer + " is not a share layer");
        byte[] b = raw(layer, i);
        if (b != null) return b;
        byte[] u = new byte[l.gridBytes()];
        Arrays.fill(u, (byte) -l.entries[i]);
        return u;
    }

    /** One cell of a share layer's tile (or band), 0 to 255: row r from the north, column c from the west (a band's columns run all round, from 180 W). The landmass layer is no byte grid: landmassCell() reads it. */
    public int cell(String layer, int i, int r, int c) {
        Layer l = layer(layer);
        if (l.palette()) throw new IllegalArgumentException(layer + " holds ids in a palette: landmassCell() reads it");
        int cpd = l.cellsPerDegree;
        int cols = l.kind == KIND_TILES ? cpd : 360 * cpd;
        if (r < 0 || r >= cpd || c < 0 || c >= cols) throw new IndexOutOfBoundsException(layer + " cell " + r + ", " + c);
        int e = l.entries[i];
        if (e <= 0) return -e;
        return raw(layer, i)[r * cols + c] & 0xFF;
    }

    /** A share layer's value at a point, 0 to 255 (sea, lake and shallow over SHARE_LEVELS, far.land and far.lake over FAR_LEVELS, land cover by its LC_ masks, slope packed as slope() says, depth a code depthOfCode() reads). */
    public int at(String layer, double lat, double lon) {
        Layer l = layer(layer);
        int cpd = l.cellsPerDegree;
        if (l.gridBytes() == 0) throw new IllegalArgumentException(layer + " is not a share layer");
        long g = Math.min(180L * cpd - 1, Math.max(0, (long) StrictMath.floor((90 - lat) * cpd)));
        long c = (long) StrictMath.floor(wrap360(lon + 180) * cpd) % (360L * cpd);
        int lat0 = 89 - (int) (g / cpd);
        int r = (int) (g % cpd);
        if (l.kind == KIND_TILES) return cell(layer, tile(lat0, (int) (c / cpd) - 180), r, (int) (c % cpd));
        return cell(layer, lat0 + 90, r, (int) c);
    }

    /** How many blobs this reader has inflated (an LRU hit inflates none, and neither does a thread that waits for another's read). */
    public int inflations() {
        synchronized (cache) { return inflations; }
    }

    /** The inflated bytes the LRU holds now. */
    public long cachedBytes() {
        synchronized (cache) { return cached; }
    }

    /* =====================================================================
       THREADS - a read outside the lock, one reader a tile (MWT1, 2026-11-30)

       WHY. blob() was one synchronized method over the look-up, the read of
       the file and the inflate. Since the map is the main view (UX2) a city
       opened with the planet's picture being made: 19 threads at the least
       priority reading the whole planet, inside that lock nearly all the time.
       The screen and the month want it for tiles already in memory, and on a
       busy machine the thread that held it was the one run last: on a city of
       700,000 the screen's thread waited there 110 s of 616, 67 of them in one
       month (docs/queue/MWT1-notes.md).

       So the lock (`cache`) is held for a look-up or to keep a tile, never over
       a read. The first thread to want a tile that is not kept marks it in
       `reading`, reads and inflates it with no lock, keeps it, and hands the
       bytes to the threads that waited for that tile - and only they wait. A
       tile is inflated once however many ask at once, and the LRU's bytes, order
       and bound are as they were; a tile being read stands outside the bound,
       one a reading thread. A read that fails gives its mark up and throws; the
       threads that waited for it ask again, so one of them reads, and throws for
       itself if it fails too. A thread reading a tile waits for no other, so
       there is no ring to wait in.

       THE CEILING. A thread at the least priority that another waits for holds
       it up for as long as the machine leaves it unrun. So a thread that holds a
       lock of the Earth's - the cache's, for a look-up; a world's build, the
       geology, the ranking, over work - runs at NORM_PRIORITY while it does
       (EarthMemory.ceiling(), backTo()), whoever it is; and one that reads a tile
       at the least priority is lifted to it by the first that waits for that tile
       and is not at the least itself (Reading.await()). A land quote's threads are
       at the least priority the rest of the time, a tile nobody else wants
       included, as WN5d measured they must be.
       ===================================================================== */

    /** One blob being read by one thread; the threads that want it wait here for its bytes, or for the mark given up. */
    private static final class Reading {
        private final Thread by = Thread.currentThread();
        private byte[] bytes;
        private boolean over;
        /** Whether one that is not at the least priority waits. */
        private boolean waited;

        /** The reader, at its own priority for the read - unless one waits already. In the monitor, as await()'s lift is: setting a priority is two steps, and two threads setting one thread's at once can leave it at the lesser. */
        synchronized void begin(int own) {
            if (!waited) EarthMemory.backTo(own);
        }

        /** The bytes once they are in, null when the read failed; the reader is lifted for a waiter whose own priority is normal or over. An interrupt is kept for after. */
        synchronized byte[] await(int own) {
            if (!over && own >= Thread.NORM_PRIORITY) {
                waited = true;
                if (by.getPriority() < Thread.NORM_PRIORITY) by.setPriority(Thread.NORM_PRIORITY);
            }
            boolean interrupted = false;
            while (!over) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
            if (interrupted) Thread.currentThread().interrupt();
            return bytes;
        }

        synchronized void end(byte[] got) {
            bytes = got;
            over = true;
            notifyAll();
        }
    }

    /** A blob: from the LRU, from the thread that is reading it, or from the file. */
    private byte[] blob(Layer l, int i, long pos, int len, int expect) {
        return blob(l, i, pos, len, expect, true);
    }

    private byte[] blob(Layer l, int i, long pos, int len, int expect, boolean store) {
        long key = blobKey(l, i);
        PurchaseScope scope = PURCHASE.get();
        if (scope == null) return readOrKeep(l, i, pos, len, expect, key, store);
        PurchaseCapture capture = scope.capture;
        boolean seaFootprint = capture != null && capture.seaOnly && l.name.equals("sea");
        boolean collect = capture != null && capture.identity.equals(identity) && (!capture.seaOnly || seaFootprint);
        byte[] bytes = collect && seaFootprint ? capture.bytes.get(key) : null;
        if (bytes != null) return bytes;
        if (scope.warm != null && scope.warm.identity.equals(identity)) {
            bytes = scope.warm.bytes.get(key);
        }
        if (bytes == null) {
            boolean keptByPurchase = collect && seaFootprint && expect > 0 && expect <= capture.left;
            bytes = readOrKeep(l, i, pos, len, expect, key, store && !keptByPurchase);
        }
        if (collect) capture.keep(key, bytes);
        return bytes;
    }

    private byte[] readOrKeep(Layer l, int i, long pos, int len, int expect, long key, boolean store) {
        int was = EarthMemory.ceiling();
        try {
            while (true) {
                Reading r;
                boolean mine = false;
                synchronized (cache) {
                    byte[] hit = cache.get(key);
                    if (hit != null) return hit;
                    r = reading.get(key);
                    if (r == null) {
                        mine = true;
                        reading.put(key, r = new Reading());
                    }
                }
                byte[] got = mine ? readBlob(l, i, pos, len, expect, key, r, was, store) : r.await(was);
                if (got != null) return got;
            }
        } finally {
            EarthMemory.backTo(was);
        }
    }

    /** A list read out of the data published under the cache's lock, the first made kept. */
    private void publish(Runnable list) {
        int was = EarthMemory.ceiling();
        try {
            synchronized (cache) { list.run(); }
        } finally {
            EarthMemory.backTo(was);
        }
    }

    /** A blob read and inflated on this thread with no lock held, at its own priority until one waits (Reading), kept, and handed to the threads that waited; its mark is given up whatever happens. */
    private byte[] readBlob(Layer l, int i, long pos, int len, int expect, long key, Reading r, int own, boolean store) {
        byte[] out = null;
        try {
            r.begin(own);
            out = inflated(l, i, pos, len, expect);
            return out;
        } finally {
            EarthMemory.ceiling();        // for the cache's lock; blob() puts it back
            try {
                synchronized (cache) {
                    reading.remove(key);
                    if (out != null && store) keep(key, out);
                }
            } finally {
                r.end(out);
            }
        }
    }

    private byte[] inflated(Layer l, int i, long pos, int len, int expect) {
        byte[] z = new byte[len];
        byte[] out;
        try {
            source.read(pos, z, 0, len);
            out = inflate(z, expect);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (DataFormatException e) {
            throw new UncheckedIOException(new IOException("earth data: " + l.name + " " + i + " does not inflate", e));
        }
        if (expect > 0 && out.length != expect) throw new UncheckedIOException(new IOException("earth data: " + l.name + " " + i + " inflates to " + out.length + " bytes, not " + expect));
        return out;
    }

    /** A blob just read into the LRU, the least recently used let go past the bound; under `cache`'s lock. */
    private void keep(long key, byte[] out) {
        inflations++;
        cache.put(key, out);
        cached += out.length;
        var it = cache.entrySet().iterator();
        while (cached > cacheBytes && cache.size() > 1 && it.hasNext()) {
            var eldest = it.next();
            if (eldest.getKey() == key) break;
            cached -= eldest.getValue().length;
            it.remove();
        }
    }

    /** A zlib stream inflated (java.util.zip's default, as the file's blobs are written); expect is its length if known, else 0. */
    public static byte[] inflate(byte[] z, int expect) throws DataFormatException {
        Inflater inf = new Inflater();
        try {
            inf.setInput(z);
            byte[] out = new byte[expect > 0 ? expect : Math.max(256, 4 * z.length)];
            int n = 0;
            while (!inf.finished()) {
                if (n == out.length) out = Arrays.copyOf(out, out.length * 2);
                int k = inf.inflate(out, n, out.length - n);
                if (k == 0 && (inf.needsInput() || inf.needsDictionary())) throw new DataFormatException("the stream ends before its end");
                n += k;
            }
            if (inf.getRemaining() != 0) throw new DataFormatException(inf.getRemaining() + " bytes after the stream's end");
            return n == out.length ? out : Arrays.copyOf(out, n);
        } finally {
            inf.end();
        }
    }

    /* =====================================================================
       THE LISTS - rivers and small lakes
       ===================================================================== */

    /** One river run: its vertices, each a position in RIVER_UNITS a degree, a width in metres and GRWL's flag (RIVER, TIDAL, CANAL). */
    public static final class Run {
        final int[] lat, lon, width, flag;

        Run(int[] lat, int[] lon, int[] width, int[] flag) {
            this.lat = lat; this.lon = lon; this.width = width; this.flag = flag;
        }

        /** Its vertices. */
        public int size() { return lat.length; }
        /** Vertex k's latitude in RIVER_UNITS a degree, as stored. */
        public int latUnits(int k) { return lat[k]; }
        /** Vertex k's longitude in RIVER_UNITS a degree, as stored. */
        public int lonUnits(int k) { return lon[k]; }
        /** Vertex k's latitude, degrees. */
        public double lat(int k) { return lat[k] / (double) RIVER_UNITS; }
        /** Vertex k's longitude, degrees. */
        public double lon(int k) { return lon[k] / (double) RIVER_UNITS; }
        /** The river's width at vertex k, metres. */
        public int width(int k) { return width[k]; }
        /** GRWL's flag at vertex k: RIVER, TIDAL or CANAL. */
        public int flag(int k) { return flag[k]; }
    }

    /** A tile's small lakes (under 10 km2): each a point in LAKE_UNITS a degree and an area code. */
    public static final class SmallLakes {
        final int[] lat, lon, code;

        SmallLakes(int[] lat, int[] lon, int[] code) {
            this.lat = lat; this.lon = lon; this.code = code;
        }

        /** How many. */
        public int size() { return lat.length; }
        /** Lake k's latitude in LAKE_UNITS a degree, as stored. */
        public int latUnits(int k) { return lat[k]; }
        /** Lake k's longitude in LAKE_UNITS a degree, as stored. */
        public int lonUnits(int k) { return lon[k]; }
        /** Lake k's latitude, degrees: its polygon's area centroid. */
        public double lat(int k) { return lat[k] / (double) LAKE_UNITS; }
        /** Lake k's longitude, degrees. */
        public double lon(int k) { return lon[k] / (double) LAKE_UNITS; }
        /** Lake k's area code, 0 to 255. */
        public int code(int k) { return code[k]; }
        /** Lake k's area, km2. */
        public double areaKm2(int k) { return areaOfCode(code[k]); }
    }

    /** The area a small lake's code stands for, km2: SMALL_LAKE_KM2 x 2^(code / LAKE_CODES_AN_OCTAVE). */
    public static double areaOfCode(int code) { return LAKE_AREA[code & 0xFF]; }

    /** A cursor over a list blob's varints (FORMAT.txt: LEB128, signed ones zigzagged). */
    private static final class Varints {
        final byte[] b;
        int pos;

        Varints(byte[] b) { this.b = b; }

        long u() {
            long n = 0;
            int s = 0;
            while (true) {
                int x = b[pos++] & 0xFF;
                n |= (long) (x & 0x7F) << s;
                if ((x & 0x80) == 0) return n;
                s += 7;
                if (s > 63) throw new IllegalStateException("earth data: a varint runs past 64 bits");
            }
        }

        long z() {
            long n = u();
            return (n >>> 1) ^ -(n & 1);
        }

        int byteAt() { return b[pos++] & 0xFF; }
    }

    /** A tile's river runs as stored: a segment crossing the tile's edge is in it whole, both ends, as it is in every tile its box touches. */
    public List<Run> rivers(int tile) {
        byte[] b = raw("rivers", tile);
        if (b == null) return List.of();
        Varints v = new Varints(b);
        long lat0 = (long) tileLat0(tile) * RIVER_UNITS, lon0 = (long) tileLon0(tile) * RIVER_UNITS;
        int runs = (int) v.u();
        List<Run> out = new ArrayList<>(runs);
        for (int r = 0; r < runs; r++) {
            int n = (int) v.u();
            int[] la = new int[n], lo = new int[n], w = new int[n], f = new int[n];
            long pa = lat0, po = lon0, pw = 0;
            for (int k = 0; k < n; k++) {
                pa += v.z();
                po += v.z();
                pw += v.z();
                la[k] = Math.toIntExact(pa);
                lo[k] = Math.toIntExact(po);
                w[k] = Math.toIntExact(pw);
                f[k] = Math.toIntExact(v.u());
            }
            out.add(new Run(la, lo, w, f));
        }
        if (v.pos != b.length) throw new IllegalStateException("earth data: rivers " + tile + " has " + (b.length - v.pos) + " bytes after its runs");
        return out;
    }

    /**
     * The river runs of several tiles, each segment once: read in tile
     * order, a segment already read in an earlier tile is dropped from a
     * later one, splitting its run there (see A RIVER CROSSING A TILE'S EDGE).
     */
    public List<Run> riversIn(int... tiles) {
        int[] order = tiles.clone();
        Arrays.sort(order);
        Set<List<Integer>> seen = new HashSet<>();
        List<Run> out = new ArrayList<>();
        int last = -1;
        for (int t : order) {
            if (t == last) continue;
            last = t;
            long south = (long) tileLat0(t) * RIVER_UNITS, west = (long) tileLon0(t) * RIVER_UNITS;
            long north = south + RIVER_UNITS, east = west + RIVER_UNITS;
            Set<List<Integer>> here = new HashSet<>();
            for (Run run : rivers(t)) {
                int start = 0;                                  // the first vertex of the part being kept
                for (int k = 0; k + 1 < run.size(); k++) {
                    boolean inside = Math.min(run.lat[k], run.lat[k + 1]) > south && Math.max(run.lat[k], run.lat[k + 1]) < north
                            && Math.min(run.lon[k], run.lon[k + 1]) > west && Math.max(run.lon[k], run.lon[k + 1]) < east;
                    boolean keep = true;
                    if (!inside) {
                        List<Integer> key = List.of(run.lat[k], run.lon[k], run.width[k], run.flag[k],
                                run.lat[k + 1], run.lon[k + 1], run.width[k + 1], run.flag[k + 1]);
                        keep = !seen.contains(key);
                        here.add(key);
                    }
                    if (!keep) {
                        if (k > start) out.add(part(run, start, k));
                        start = k + 1;
                    }
                }
                if (run.size() - 1 > start) out.add(part(run, start, run.size() - 1));
            }
            seen.addAll(here);
        }
        return out;
    }

    /** Vertices from..to of a run, as a run. */
    private static Run part(Run r, int from, int to) {
        return new Run(Arrays.copyOfRange(r.lat, from, to + 1), Arrays.copyOfRange(r.lon, from, to + 1),
                Arrays.copyOfRange(r.width, from, to + 1), Arrays.copyOfRange(r.flag, from, to + 1));
    }

    /** A tile's small lakes, sorted by latitude then longitude as stored. */
    public SmallLakes smallLakes(int tile) {
        byte[] b = raw("lakes.small", tile);
        if (b == null) return new SmallLakes(new int[0], new int[0], new int[0]);
        Varints v = new Varints(b);
        int m = (int) v.u();
        int[] la = new int[m], lo = new int[m], c = new int[m];
        long pa = (long) tileLat0(tile) * LAKE_UNITS, po = (long) tileLon0(tile) * LAKE_UNITS;
        for (int k = 0; k < m; k++) {
            pa += v.z();
            po += v.z();
            la[k] = Math.toIntExact(pa);
            lo[k] = Math.toIntExact(po);
            c[k] = v.byteAt();
        }
        if (v.pos != b.length) throw new IllegalStateException("earth data: lakes.small " + tile + " has " + (b.length - v.pos) + " bytes after its lakes");
        return new SmallLakes(la, lo, c);
    }

    /* =====================================================================
       GEOLOGY, PROVINCES, PLACES AND THE META
       ===================================================================== */

    /** One USGS geologic province (WEP_PRVG): its row in the table, its code, name and class by the name rules (ocean, shield, fold belt, rift, shelf, basin, other - the game reads Geology's class, its hand-checked table over these, since 0.7.117), and its known petroleum, million barrels of oil equivalent. */
    public record Province(int row, String code, String name, String kind, double knownMmboe) { }

    /** One of Natural Earth's places, for search: its name, its ASCII name (the name when they are the same), country, position and population (Natural Earth's pop_max). */
    public record Place(String name, String ascii, String country, double lat, double lon, long population) { }

    /** The province at a point in the raw grid: its row in provinces(), 0 for none. Not the model's province since EG1 (0.8.12): Geology.provinceAt() holds the patches over this grid (the Sydney coalfield), and every model reader asks that. */
    public int provinceAt(double lat, double lon) {
        Layer l = layer("geology");
        int cpd = l.cellsPerDegree;
        long g = Math.min(180L * cpd - 1, Math.max(0, (long) StrictMath.floor((90 - lat) * cpd)));
        long c = (long) StrictMath.floor(wrap360(lon + 180) * cpd) % (360L * cpd);
        byte[] b = raw("geology");
        int at = (int) (2 * (g * 360 * cpd + c));
        return ((b[at] & 0xFF) << 8) | (b[at + 1] & 0xFF);
    }

    /** The provinces, in their rows' order (row 1 first). */
    public List<Province> provinces() {
        if (provinces == null) {
            List<Province> list = new ArrayList<>();
            for (String line : new String(raw("provinces"), StandardCharsets.UTF_8).split("\n")) {
                if (line.isEmpty()) continue;
                String[] f = line.split("\t", -1);
                list.add(new Province(Integer.parseInt(f[0]), f[1], f[2], f[3], Double.parseDouble(f[4])));
            }
            publish(() -> { if (provinces == null) provinces = Collections.unmodifiableList(list); });
        }
        return provinces;
    }

    /** A province by its row, null for 0 or a row the table does not hold. */
    public Province province(int row) {
        List<Province> p = provinces();
        if (row >= 1 && row <= p.size() && p.get(row - 1).row() == row) return p.get(row - 1);
        for (Province x : p) if (x.row() == row) return x;
        return null;
    }

    /** The places, most populous first. */
    public List<Place> places() {
        if (places == null) {
            List<Place> list = new ArrayList<>();
            for (String line : new String(raw("places"), StandardCharsets.UTF_8).split("\n")) {
                if (line.isEmpty()) continue;
                String[] f = line.split("\t", -1);
                list.add(new Place(f[0], f[1].isEmpty() ? f[0] : f[1], f[2], Double.parseDouble(f[3]), Double.parseDouble(f[4]), Long.parseLong(f[5])));
            }
            publish(() -> { if (places == null) places = Collections.unmodifiableList(list); });
        }
        return places;
    }

    /** The meta layer: the build's date, sources, credits, fallbacks and counts, JSON. */
    public String meta() {
        return new String(raw("meta"), StandardCharsets.UTF_8);
    }

    /* =====================================================================
       EARTH-2'S LAYERS - slope, shallow sea, depth and landmasses (ET1)
       ===================================================================== */

    /** One landmass: its id (1 is Afro-Eurasia, ids by area, largest first), its area in km2, its count of 15" cells and the name of the most populous Natural Earth place on it (empty when none). */
    public record Landmass(int id, double areaKm2, long cells, String name) {

        /**
         * The landmass as a sentence names it (MT1, ET1-C): the six biggest by hand (HAND_NAMES: "Afro-Eurasia",
         * "North and South America"), else the data's place as a possessive ("Charlottetown's"), else "" where the data
         * names none. WHY by hand: the data names a landmass by its most populous place, so the Americas read "New
         * York's, 36.8 million km²" and Afro-Eurasia "Mumbai's" on the founding card and the bridge card. A hand name
         * is no possessive, so BridgeView.landmassWords() lets it stand as "Island 2" stands.
         */
        public String words() {
            String hand = handName(id, name);
            if (hand != null) return hand;
            String place = name == null ? "" : name.trim();
            return place.isEmpty() ? "" : place + "'s";
        }
    }

    /**
     * The six biggest landmasses of earth-2, named by hand (MT1; ET1-C 2): {id, the data's most populous place on it,
     * the name}. The ids are by area, largest first; the place is the guard, so a file baked another way (a landmass
     * of another id under the same place) keeps the data's words rather than a wrong hand name. The Americas and
     * Afro-Eurasia are one landmass each in this layer (so the six "continents" are four, with Antarctica and
     * Australia, and the next two landmasses by area, Greenland and New Guinea). None ends in 's and none opens with
     * an article, so each reads in any
     * sentence ("On Greenland, which no port links", "Greenland becomes the city's 2nd linked landmass").
     */
    private static final String[][] HAND_NAMES = {
        {"1", "Mumbai", "Afro-Eurasia"},
        {"2", "New York", "North and South America"},
        {"3", "McMurdo Station", "Antarctica"},
        {"4", "Sydney", "Australia"},
        {"5", "Nuuk", "Greenland"},
        {"6", "Port Moresby", "New Guinea"},
    };

    /** The hand name of landmass `id` whose data place is `place`, or null where it has none. */
    private static String handName(int id, String place) {
        if (place == null) return null;
        for (String[] h : HAND_NAMES) if (Integer.parseInt(h[0]) == id && h[1].equals(place.trim())) return h[2];
        return null;
    }

    /** A landmass tile's palette read: the ids the tile holds, ascending, and where its indexes begin in the inflated blob (a byte each, or a big-endian short each when the palette passes 256). */
    private static final class Palette {
        final int[] ids;
        final int start;
        final boolean wide;

        Palette(int[] ids, int start, boolean wide) {
            this.ids = ids; this.start = start; this.wide = wide;
        }
    }

    private volatile List<Landmass> landmasses;
    /** The palette read of the landmass tile last asked for, with the inflated bytes it was read from (the LRU's own array: a palette of a few ints kept beside it, not the cells widened). */
    private volatile PaletteOf paletteRead;

    /** Whether the file has earth-2's ground layers (the slope and, with it, the shallow sea, the depth and the landmasses): earth-2.bin does, earth-1.bin does not. */
    public boolean hasRelief() { return has(SLOPE); }

    /** The slope layer's byte at a point, the land's shares by slope packed (slopeFoothill(), slopeSteep(), slopeVerySteep() unpack it): 0 where the cell holds no land. Needs hasRelief(). */
    public int slope(double lat, double lon) { return at(SLOPE, lat, lon); }

    /** The share of a slope byte's land at or above foothill (a 10% grade): bits 0 to 2 over SLOPE_LEVELS. */
    public static double slopeFoothill(int b) { return (b & 7) / (double) SLOPE_LEVELS; }

    /** The share of a slope byte's land at or above steep (a 30% grade, never more than the foothill share): bits 3 to 5 over SLOPE_LEVELS. */
    public static double slopeSteep(int b) { return ((b >> 3) & 7) / (double) SLOPE_LEVELS; }

    /** The share of a slope byte's land at or above very steep (a 60% grade): the steep share times bits 6 and 7 over VERY_STEEP_LEVELS. */
    public static double slopeVerySteep(int b) { return slopeSteep(b) * ((b >> 6) & 3) / VERY_STEEP_LEVELS; }

    /** Whether a 1-degree tile's slope shares are an estimate from GEBCO (north of 61 N, south of 56 S, and where NASADEM has no heights), not a measure. */
    public boolean slopeEstimated(int tile) {
        if (tile < 0 || tile >= TILES) throw new IndexOutOfBoundsException("tile " + tile);
        return ((raw("slope.est")[tile >> 3] >> (7 - (tile & 7))) & 1) != 0;
    }

    /** Whether the slope shares at a point are an estimate (slopeEstimated() of its tile). */
    public boolean slopeEstimatedAt(double lat, double lon) { return slopeEstimated(tileAt(lat, lon)); }

    /** The depth, in metres, the shallow layer's share counts the sea to: 30 (FORMAT-2's depth.SHALLOW_M; the study's D11, ET1): the sea World.SHALLOW is drawn of. */
    public static final double SHALLOW_M = 30;

    /** The share of the cell's sea no deeper than SHALLOW_M (30 m), 0 to 1: the shallow layer's level over SHARE_LEVELS, 0 where the cell has no sea. */
    public double shallowShare(double lat, double lon) { return at("shallow", lat, lon) / (double) SHARE_LEVELS; }

    /** The metres a depth code stands for: 0 for none, 1 to DEPTH_METRE_CODES that many, above that DEPTH_STEP_M more a code, and the deepest code, DEPTH_DEEPEST_CODE, DEPTH_DEEPEST_M (750 m or deeper: the layer does not say how much). */
    public static double depthOfCode(int code) {
        int v = code & 0xFF;
        if (v <= DEPTH_METRE_CODES) return v;
        if (v >= DEPTH_DEEPEST_CODE) return DEPTH_DEEPEST_M;
        return DEPTH_METRE_CODES + DEPTH_STEP_M * (v - DEPTH_METRE_CODES);
    }

    /** The mean depth of the sea in the 1' cell at a point, metres: 0 where there is no sea (or under half a metre), DEPTH_DEEPEST_M for 750 m or deeper. */
    public double depthM(double lat, double lon) { return depthOfCode(at("depth", lat, lon)); }

    /** The id of the landmass a tile's cell r (from the north), c (from the west) is land of, 0 for no land. A uniform tile holds one id for every cell (its index entry is minus the id). */
    public int landmassCell(int tile, int r, int c) {
        Layer l = layer(LANDMASS);
        int cpd = l.cellsPerDegree;
        if (r < 0 || r >= cpd || c < 0 || c >= cpd) throw new IndexOutOfBoundsException(LANDMASS + " cell " + r + ", " + c);
        int e = l.entries[tile];
        if (e <= 0) return -e;
        byte[] b = raw(LANDMASS, tile);
        return idAt(paletteOf(b, cpd * cpd), b, r * cpd + c);
    }

    /** The id of the landmass at a point, the cell holding its north and west edges (WHERE A POINT FALLS), 0 for no land. Needs hasRelief(). */
    public int landmassAt(double lat, double lon) {
        int cpd = layer(LANDMASS).cellsPerDegree;
        long g = Math.min(180L * cpd - 1, Math.max(0, (long) StrictMath.floor((90 - lat) * cpd)));
        long c = (long) StrictMath.floor(wrap360(lon + 180) * cpd) % (360L * cpd);
        return landmassCell(tile(89 - (int) (g / cpd), (int) (c / cpd) - 180), (int) (g % cpd), (int) (c % cpd));
    }

    /* ----- the landmass layer a tile at a time, lock-free (ET5, 2026-10-25) ----- */

    /**
     * One landmass tile read out of its blob into arrays of its own (ET5): the ids it holds and an index a cell,
     * copied, so a read takes no lock and shares nothing with the blob LRU or with paletteOf()'s one-slot memory.
     * WHY: the books count plots in parallel from PARALLEL_TILES tiles, and landmassCell() goes through the blob LRU's
     * lock and a palette cache that keeps the last tile only, which threads on two tiles thrash.
     */
    public static final class LandmassGrid {
        private final int cells;
        private final int uniform;
        private final int[] ids;
        private final byte[] narrow;
        private final char[] wide;

        private LandmassGrid(int cells, int uniform, int[] ids, byte[] narrow, char[] wide) {
            this.cells = cells; this.uniform = uniform; this.ids = ids; this.narrow = narrow; this.wide = wide;
        }

        /** The id of the cell at row r from the north, column c from the west of the tile (0 for no land); no bounds check beyond the arrays'. */
        public int id(int r, int c) {
            if (ids == null) return uniform;
            int at = r * cells + c;
            return ids[narrow != null ? narrow[at] & 0xFF : wide[at]];
        }

        /** Whether every cell of the tile holds the one id (a uniform tile: no blob), which then is id(0, 0). */
        public boolean isUniform() { return ids == null; }

        /** The ids the tile holds, ascending, 0 among them where a cell has no land: a copy. */
        public int[] ids() { return ids == null ? new int[] { uniform } : ids.clone(); }
    }

    /** How many landmass tiles landmassGrid() keeps read out: 16, about a megabyte (a 15" tile is 57,600 cells, a byte each). */
    static final int LANDMASS_GRIDS_KEPT = 16;

    private final EarthMemory<Integer, LandmassGrid> landmassGrids = new EarthMemory<>(32, LANDMASS_GRIDS_KEPT);
    /** The grid landmassGrid() last answered and its tile, read with no lock: the next plot asked is nearly always on it. */
    private volatile GridOf lastGrid;

    /** A landmass tile and what was read out of it, together. */
    private record GridOf(int tile, LandmassGrid grid) { }

    /**
     * A 1-degree tile of the landmass layer read out for lock-free reads (ET5): decoded once and kept
     * (LANDMASS_GRIDS_KEPT). Taking another tile's than the last is a look-up under a lock, reading a cell of it is not. Needs hasRelief().
     */
    public LandmassGrid landmassGrid(int tile) {
        GridOf last = lastGrid;
        if (last != null && last.tile == tile) return last.grid;
        LandmassGrid hit = landmassGrids.get(tile);
        if (hit != null) {
            lastGrid = new GridOf(tile, hit);
            return hit;
        }
        Layer l = layer(LANDMASS);
        int cpd = l.cellsPerDegree;
        int e = l.entries[tile];
        LandmassGrid g;
        if (e <= 0) {
            g = new LandmassGrid(cpd, -e, null, null, null);
        } else {
            byte[] b = raw(LANDMASS, tile);
            Palette p = palette(b, cpd * cpd);
            int n = cpd * cpd;
            if (p.wide) {
                char[] idx = new char[n];
                for (int i = 0; i < n; i++) idx[i] = (char) (((b[p.start + 2 * i] & 0xFF) << 8) | (b[p.start + 2 * i + 1] & 0xFF));
                for (char k : idx) if (k >= p.ids.length) throw new IllegalStateException("earth data: a landmass cell indexes id " + (int) k + " of a palette of " + p.ids.length);
                g = new LandmassGrid(cpd, 0, p.ids.clone(), null, idx);
            } else {
                byte[] idx = Arrays.copyOfRange(b, p.start, p.start + n);
                for (byte k : idx) if ((k & 0xFF) >= p.ids.length) throw new IllegalStateException("earth data: a landmass cell indexes id " + (k & 0xFF) + " of a palette of " + p.ids.length);
                g = new LandmassGrid(cpd, 0, p.ids.clone(), idx, null);
            }
        }
        landmassGrids.put(tile, g);
        lastGrid = new GridOf(tile, g);
        return g;
    }

    /** The landmass layer's cells a degree (240, 15"): the grid landmassRow() and landmassCol() number in. Needs hasRelief(). */
    public int landmassCellsPerDegree() { return layer(LANDMASS).cellsPerDegree; }

    /** The row, counted in 15" cells from the north pole, of the cell holding a latitude: landmassAt()'s arithmetic, clamped to the planet. Needs hasRelief(). */
    public long landmassRow(double lat) {
        int cpd = layer(LANDMASS).cellsPerDegree;
        return Math.min(180L * cpd - 1, Math.max(0, (long) StrictMath.floor((90 - lat) * cpd)));
    }

    /** The column, counted in 15" cells east from the 180th meridian, of the cell holding a longitude: landmassAt()'s arithmetic. Needs hasRelief(). */
    public long landmassCol(double lon) {
        int cpd = layer(LANDMASS).cellsPerDegree;
        return (long) StrictMath.floor(wrap360(lon + 180) * cpd) % (360L * cpd);
    }

    /** The 1-degree tile that holds the cell at row g, column c (as landmassRow() and landmassCol() number them; the column wraps round the planet). Needs hasRelief(). */
    public int landmassTileOf(long g, long c) {
        int cpd = layer(LANDMASS).cellsPerDegree;
        long cc = Math.floorMod(c, 360L * cpd);
        return tile(89 - (int) (g / cpd), (int) (cc / cpd) - 180);
    }

    /**
     * The id of the landmass at the cell in row g, column c (landmassRow(), landmassCol()), read through the kept
     * grids without a lock: 0 for no land, and for a row off the planet's north or south. The column wraps. Needs hasRelief().
     */
    public int landmassOfCell(long g, long c) {
        int cpd = layer(LANDMASS).cellsPerDegree;
        if (g < 0 || g >= 180L * cpd) return 0;
        long cc = Math.floorMod(c, 360L * cpd);
        return landmassGrid(tile(89 - (int) (g / cpd), (int) (cc / cpd) - 180)).id((int) (g % cpd), (int) (cc % cpd));
    }

    /** The ids a landmass tile holds, ascending, 0 (no land) among them where it has a cell without land: a uniform tile holds just its one. */
    public int[] landmassIds(int tile) {
        Layer l = layer(LANDMASS);
        int e = l.entries[tile];
        if (e <= 0) return new int[] { -e };
        return paletteOf(raw(LANDMASS, tile), l.cellsPerDegree * l.cellsPerDegree).ids.clone();
    }

    /** A landmass tile's blob and its palette, together: what paletteOf() keeps. */
    private record PaletteOf(byte[] blob, Palette palette) { }

    /** The palette read of an inflated landmass tile, the last one kept so that a scan of a tile reads it once. */
    private Palette paletteOf(byte[] blob, int cells) {
        PaletteOf last = paletteRead;
        if (last == null || last.blob != blob) paletteRead = last = new PaletteOf(blob, palette(blob, cells));
        return last.palette;
    }

    /** An inflated landmass tile's palette (uvarint n, then n uvarints, the ids ascending as deltas from 0) and where its cells' indexes begin; the indexes must fill the rest of the blob. */
    private static Palette palette(byte[] b, int cells) {
        Varints v = new Varints(b);
        int n = (int) v.u();
        int[] ids = new int[n];
        long id = 0;
        for (int k = 0; k < n; k++) {
            id += v.u();
            ids[k] = Math.toIntExact(id);
        }
        boolean wide = n > 256;
        if (b.length - v.pos != (long) cells * (wide ? 2 : 1))
            throw new IllegalStateException("earth data: a landmass tile of " + n + " ids holds " + (b.length - v.pos) + " bytes of indexes, not " + cells * (wide ? 2 : 1));
        return new Palette(ids, v.pos, wide);
    }

    /** The id of the cell numbered index (row x cells a row + column) in a palette's tile. */
    private static int idAt(Palette p, byte[] b, int index) {
        int k = p.wide ? ((b[p.start + 2 * index] & 0xFF) << 8) | (b[p.start + 2 * index + 1] & 0xFF) : b[p.start + index] & 0xFF;
        if (k >= p.ids.length) throw new IllegalStateException("earth data: a landmass cell indexes id " + k + " of a palette of " + p.ids.length);
        return p.ids[k];
    }

    /** The id of cell number index in an inflated landmass tile of that many cells, read without the LRU (EarthCheck holds the short-index form to it, which no tile of the file needs). */
    static int landmassCellOf(byte[] blob, int cells, int index) { return idAt(palette(blob, cells), blob, index); }

    /** The landmasses, in id order (id 1 first): from the landmasses layer's text, a line each, read once. Needs hasRelief(). */
    public List<Landmass> landmasses() {
        if (landmasses == null) {
            List<Landmass> list = new ArrayList<>();
            for (String line : new String(raw("landmasses"), StandardCharsets.UTF_8).split("\n")) {
                if (line.isEmpty()) continue;
                String[] f = line.split("\t", -1);
                if (f.length < 3) throw new IllegalStateException("earth data: landmass line " + (list.size() + 1) + " has " + f.length + " fields: " + line);
                list.add(new Landmass(list.size() + 1, Double.parseDouble(f[0]), Long.parseLong(f[1]), f[2]));
            }
            publish(() -> { if (landmasses == null) landmasses = Collections.unmodifiableList(list); });
        }
        return landmasses;
    }

    /** A landmass by its id (1 and up), null for 0 (no land) or an id the layer does not hold. */
    public Landmass landmass(int id) {
        List<Landmass> all = landmasses();
        return id >= 1 && id <= all.size() ? all.get(id - 1) : null;
    }
}
