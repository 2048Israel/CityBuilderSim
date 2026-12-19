package ham.citybuildersim;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;

/**
 * Whole tiles' exact counts, kept by region (PLN2): each 32-plot tile's plots by World's classes, its dry ground by
 * relief and its shallow sea after them (CityLand.WIDE), and its buildable plots inside the tile's edge ring (the map's
 * inner room, CityMap.measure()), drawn once a world and read alike by an offer's count, the sellers' split, the
 * landmass recount and the map's room.
 *
 * WHY. Until PLN2 the counts were kept 65,536 tiles at most (CityLand.TILE_COUNTS_KEPT, about 60,000 km2), one object
 * of some 200 bytes a tile, so a purchase larger than that was drawn again by every reader in turn: PLN1's 1.51 million
 * km2 square was drawn by the draft's count, again tile by tile by the sellers' split, again by the landmass recount,
 * and the map drew the 159,488 km2 square a fourth time in the month after (62 s, against a steady 0.1 s). The draft
 * alone took 14.5 minutes and the purchase never returned. Kept compactly by region (REGION x REGION tiles, FIELDS
 * shorts a tile: 7 KB a region), REGIONS_KEPT regions hold about 4.2 million tiles, so a tile is drawn once between the
 * draft and the month after it, whatever the purchase's size. The figures are a pure function of the world and the tile,
 * so nothing a reader gets depends on what was kept: only how often a tile is drawn.
 */
final class TileGround {

    private TileGround() { }

    /** A region's side, in tiles: 16 (512 plots, about 15 km). */
    static final int REGION = 16;

    /** The figures kept a tile: CityLand.WIDE counts, then the inner buildable plots (INNER). */
    static final int FIELDS = CityLand.WIDE + 1;

    /** Where a tile's buildable plots inside its edge ring sit among its FIELDS: after the WIDE counts. */
    static final int INNER = CityLand.WIDE;

    /** Regions kept before the least recently asked are let go: 16,384 (about 4.2 million tiles, some 120 MB when all are full). */
    static final int REGIONS_KEPT = 16_384;

    /** Tiles drawn for their figures since the game's start (or forgetForTest()): a harness's count of how often the ground is drawn. */
    static final AtomicLong DRAWN = new AtomicLong();

    /** Tiles whose figures were written since the game's start (or forgetForTest()): a harness's, to see a tile written once however many readers drew it. */
    static final AtomicLong WRITTEN = new AtomicLong();

    private record Key(World.Key world, long rx, long ry) {
        @Override public int hashCode() { return world.hashCode() ^ (int) World.mix(rx << 32 ^ ry); }
    }

    /** One region's tiles: their FIELDS figures one after another, and a bit a tile once they are written. */
    private static final class Region {
        final short[] values = new short[REGION * REGION * FIELDS];
        final AtomicLongArray filled = new AtomicLongArray(REGION * REGION / 64);
    }

    private static final EarthMemory<Key, Region> KEPT = new EarthMemory<>(1024, REGIONS_KEPT);

    /** A whole tile's plots by World's classes, and its dry ground by relief and shallow sea after them (CityLand.WIDE): a new array. */
    static long[] counts(World world, long tx, long ty) {
        long[] c = new long[CityLand.WIDE];
        addCounts(world, tx, ty, c);
        return c;
    }

    /** Adds a whole tile's counts (CityLand.WIDE) into `into`, from its first entry. */
    static void addCounts(World world, long tx, long ty, long[] into) {
        Region r = region(world, tx, ty);
        int at = slot(tx, ty);
        if (!filled(r, at)) fill(world, tx, ty, r, at);
        int base = at * FIELDS;
        for (int k = 0; k < CityLand.WIDE; k++) into[k] += r.values[base + k];
    }

    /** A whole tile's buildable plots (World.buildable(): dry, flat or foothill). */
    static int buildable(World world, long tx, long ty) {
        Region r = region(world, tx, ty);
        int at = slot(tx, ty);
        if (!filled(r, at)) fill(world, tx, ty, r, at);
        int base = at * FIELDS + World.CLASSES;
        return r.values[base + World.FLAT] + r.values[base + World.FOOTHILL];
    }

    /** A whole tile's buildable plots inside its edge ring: neither in its first or last row nor in its first or last column (CityMap.measure()'s inner). */
    static int innerBuildable(World world, long tx, long ty) {
        Region r = region(world, tx, ty);
        int at = slot(tx, ty);
        if (!filled(r, at)) fill(world, tx, ty, r, at);
        return r.values[at * FIELDS + INNER];
    }

    /** Everything kept let go, and the count of tiles drawn back to zero, as at the game's start: a check's. */
    static void forgetForTest() {
        KEPT.forgetForTest();
        DRAWN.set(0);
        WRITTEN.set(0);
    }

    /** Draws a tile as a reader that found it unwritten would, whether or not another has written it since: a check's, for two cold readers of one tile. */
    static void drawAsColdReaderForTest(World world, long tx, long ty) {
        fill(world, tx, ty, region(world, tx, ty), slot(tx, ty));
    }

    private static int slot(long tx, long ty) {
        return (int) (Math.floorMod(ty, (long) REGION) * REGION + Math.floorMod(tx, (long) REGION));
    }

    private static boolean filled(Region r, int at) {
        return (r.filled.get(at >> 6) & 1L << (at & 63)) != 0;
    }

    private static Region region(World world, long tx, long ty) {
        Key key = new Key(world.key(), Math.floorDiv(tx, REGION), Math.floorDiv(ty, REGION));
        Region r = KEPT.get(key);
        if (r != null) return r;
        synchronized (KEPT) {
            r = KEPT.get(key);
            if (r == null) {
                r = new Region();
                KEPT.put(key, r);
            }
            return r;
        }
    }

    /** Draws the tile and writes its figures: the same plots CityLand.tally() counts, and the map's inner rule. */
    private static void fill(World world, long tx, long ty, Region r, int at) {
        int t = World.TILE;
        byte[] cover = new byte[t * t], relief = new byte[t * t];
        world.tileGround(tx, ty, cover, relief);
        long[] c = new long[CityLand.WIDE];
        int inner = 0;
        for (int i = 0; i < cover.length; i++) {
            CityLand.tally(cover, relief, i, c, c, World.CLASSES);
            int x = i % t, y = i / t;
            if (x >= 1 && y >= 1 && x < t - 1 && y < t - 1 && World.buildable(cover[i], relief[i])) inner++;
        }
        DRAWN.incrementAndGet();
        int base = at * FIELDS;
        synchronized (r) {
            // (PLN2 review) Two readers that found the tile unwritten may both draw it: the first to get here writes, and the
            // second leaves the figures as written, so no reader reading them unlocked sees them rewritten.
            if (filled(r, at)) return;
            WRITTEN.incrementAndGet();
            for (int k = 0; k < CityLand.WIDE; k++) r.values[base + k] = (short) c[k];
            r.values[base + INNER] = (short) inner;
            r.filled.getAndAccumulate(at >> 6, 1L << (at & 63), (a, b) -> a | b);
        }
    }
}
