package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The city's land on the world: whole blocks of a grid lined up with the world - the centre it was founded or converted with, and every purchase since, each a rectangle of blocks - and what all of it holds: its area dry, fresh, sea and forest, counted plot by plot, and the sites and amounts of the eight resources.
 *
 * WHY THIS EXISTS (0.7.57, batch J1b; the project's spec-land.md 2.2). Until
 * then the city's land was one number, the square feet it owned, and the land
 * office sold parcels drawn by a generator seeded with the parcel's id: a
 * size, a price and some iron, and no place. The world (World, 0.7.56) is
 * real ground, so the city's land is a piece of it.
 *
 * ON THE BLOCK GRID SINCE 0.7.67 (batch M3; the project's spec-grid.md). From
 * 0.7.57 to 0.7.66 the land was a square centre and forty lanes of wedges
 * pushed out band by band. HA1 removes those obsolete converters: the save
 * floor already refuses the formats they served. Jerus, 2026-10-07: the block grid, six offers a
 * side, never rerolled; "the generation should only put what the city has,
 * not more not less". The ground is now whole blocks of LandGrid - squares of
 * 2^k plots lined up with the world's tiles and districts - held as a region
 * quadtree: the CENTRE's blocks (holding 0) and each purchase's rectangle
 * (holdings 1, 2, ... in the order bought). A purchase claims only the plots
 * of its rectangle no holding owns yet, so the tree is the same whatever its
 * history, given its rectangles in order: it is never saved, only its
 * rectangles are, and it is replayed at load (LandGrid.replay()).
 *
 * THE BOOKS ARE THE PLOTS DRAWN (spec-grid star 8; exact at every size, the
 * orchestrator's decision of 2026-10-07). A holding's five areas are its
 * plots counted one by one with World.tileTerrain(), as the map counts them:
 * the centre's when it is drawn, an offer's when it is listed (groundOf(),
 * every plot of its rectangle no holding owns). Nothing is sampled. Its
 * forest's timber is its forest's area x World.FOREST_M3_PER_KM2. Since
 * 0.7.127 (batch E7) the Earth's ground has two classes more, and the five
 * areas stay five: the desert is dry ground and counts with the grass, and
 * ice, never dry, counts in the whole area only (LandDrawing.km2Of()).
 *
 * A FIELD GOES WHOLE WITH ITS CENTRE (spec-land star 12). Jerus, 2026-10-07:
 * "Yes whole iron fields as one offer, yes that means significant
 * investment." A field - every one of its sites and all its amount - belongs
 * to the holding whose ground holds the field's centre plot, wherever its
 * sites lie. The holdings never share a plot, so every field's centre is on
 * one holding's ground or none, and the world's totals are kept to the tonne.
 * A city converted from a save written by 0.7.58 to 0.7.63 (which held a
 * field site by site) keeps exactly the sites it held of a field it held
 * only part of (a PART FIELD, PartField); that field's other
 * sites go a site at a time to the holding whose ground holds each site's
 * plot (siteHolding()).
 *
 * THE BOOKS BY RELIEF (ET1; the project's spec-earth2-terrain.md 3.3). The
 * five areas stay as they are. Beside them each holding - the centre, each
 * purchase, each offer - keeps its dry ground split by relief, flat, foothill,
 * steep and very steep, and its shallow sea, in square kilometres
 * (RELIEF_FLAT to RELIEF_SHALLOW), counted in the same pass over the same
 * plots (tally(): World.tileRelief() read beside tileTerrain()), so the four
 * reliefs are its dry ground and the shallow sea part of its sea, plot for
 * plot. A generated world has no slope and no shallow sea: all flat, with
 * nothing to measure. They are saved in keys of their own, parallel to the
 * land's (DataSave's landCentreRelief, landHoldingsRelief and
 * landOffersRelief), never in its rows, which a save from before would refuse
 * for their width; a save without the keys reads all flat.
 *
 * NOTHING ROLLS INTO THE CENTRE. The centre is the land the city was founded
 * or converted with, fixed; the purchases are kept in the order they were
 * made, which is the order the ground is worked out in (LandManager's
 * depletion). Only a restatement (LandDrawing.restate()) - a harness's
 * ground by fiat - draws the centre again, and folds everything into it.
 */
public final class CityLand {

    /** Sides of the city, seen from the founding site: north, east, south and west, in that order (spec-land star 1). */
    public static final int SIDES = 4;

    /** The sides' names, in their order. */
    static final String[] SIDE_NAMES = new String[] { "North", "East", "South", "West" };

    /** Where a record keeps its whole area, in square kilometres - its ice (0.7.127) counted here and nowhere else. */
    public static final int TOTAL = 0;

    /** ...its dry ground: what buildings stand on, and what the city's square feet count (World.dry(): the desert's too, since 0.7.127). */
    public static final int DRY = 1;

    /** ...its fresh water: lakes and the founding river. */
    public static final int FRESH = 2;

    /** ...its sea. */
    public static final int SEA = 3;

    /** ...and its forest, which is dry ground too. */
    public static final int FOREST = 4;

    /** How many areas a record keeps: total, dry, fresh, sea and forest. */
    public static final int AREAS = 5;

    /** How many resources a record keeps the sites and amounts of: Resource's seven, in its order. */
    public static final int KINDS = Resource.values().length;

    /**
     * Where a record keeps its dry ground by relief, in square kilometres (ET1, spec-earth2-terrain 3.3), beside
     * the five areas, which stay as they are: its flat ground (World.FLAT; all of a generated world's)...
     */
    public static final int RELIEF_FLAT = World.FLAT;

    /** ...its foothill (World.FOOTHILL)... */
    public static final int RELIEF_FOOTHILL = World.FOOTHILL;

    /** ...its steep ground (World.STEEP)... */
    public static final int RELIEF_STEEP = World.STEEP;

    /** ...its very steep (World.VERY_STEEP): these four add up to the DRY area, plot for plot... */
    public static final int RELIEF_VERY_STEEP = World.VERY_STEEP;

    /** ...and its shallow sea (World.SHALLOW), a part of its SEA. */
    public static final int RELIEF_SHALLOW = World.RELIEFS;

    /** How many figures a relief record keeps: flat, foothill, steep, very steep and shallow sea, 5 - the width of landCentreRelief and of a row of landHoldingsRelief and landOffersRelief. */
    public static final int RELIEF_AREAS = World.RELIEFS + 1;

    /** The centre's holding on the grid: 0; the k-th purchase is holding k. */
    public static final int CENTRE = 0;

    /* =====================================================================
       THE STATE
       ===================================================================== */

    private final long seed;
    /** The world it lies on (0.7.115, batch E2): its key - Key.generated(seed) but on an Earth world. */
    private final World.Key key;
    private final long siteX, siteY;
    private LandGrid grid = new LandGrid();
    private final List<LandGrid.Fill> centreRects = new ArrayList<>();
    /** (AP2) Counts the changes to centreRects, each counted once it is made, so centreStamp() keeps its hash between them; never saved. */
    private transient volatile int centreEdits;
    /** (AP2) centreStamp() as last hashed, {centreEdits then, the stamp}: the map's ground asks it at every plot a highway's search reads (CityMap's RunGround.version()). */
    private transient volatile long[] centreStampKept;
    private final double[] centreKm2 = new double[AREAS];
    /** The centre's dry ground by relief and its shallow sea (RELIEF_FLAT to RELIEF_SHALLOW), km2: counted with the five areas, or all flat where a save has none. */
    private final double[] centreRelief = new double[RELIEF_AREAS];
    private final int[] centreSites = new int[KINDS];
    private final double[] centreAmounts = new double[KINDS];
    private long legacyX = -1, legacyY = -1;
    private int legacySites;
    private final List<Purchase> purchases = new ArrayList<>();
    /** A saved field held site by site: its resource, world cell, field index and owned site indices. */
    public record PartField(Resource kind, int cell, int index, int[] owned) { }

    private final List<PartField> parts = new ArrayList<>();
    private final Map<FieldKey, PartField> partIndex = new HashMap<>();
    private double[][] converted;
    /** How many holdings, the centre and the purchases after it in order, hold the old world's fields (0.7.99): see oldWorldHoldings(). */
    private int oldWorldHoldings;

    /* What the whole holds, kept in step: the centre's and every purchase's, added in acquisition order. */
    private final double[] totalKm2 = new double[AREAS];
    private final double[] totalRelief = new double[RELIEF_AREAS];
    private final long[] totalSites = new long[KINDS];
    private final double[] totalAmounts = new double[KINDS];

    /**
     * One purchase: the offer bought, as it was listed, the month it was
     * bought in and what the treasury paid for it in local money.
     */
    public record Purchase(LandParcel offer, int month, double paidLocal) { }

    /** A field by its kind, the world cell it was drawn in and its index there. */
    record FieldKey(int kind, int cell, int index) { }

    private CityLand(World.Key key, long siteX, long siteY) {
        this.seed = key.seed();
        this.key = key;
        this.siteX = siteX;
        this.siteY = siteY;
    }

    /* =====================================================================
       FOUNDING: A NEW CITY'S CENTRE OF WHOLE BLOCKS
       ===================================================================== */

    /**
     * A city's land at founding (spec-grid 2.1, 3): round the site (x, y),
     * L-infinity rings of whole blocks of the level dryKm2 makes
     * (LandGrid.levelFor() of its plots) round the site's block - each ring's
     * north row west to east, east column, south row, west column - until
     * their dry plots reach dryKm2 rounded up to a whole plot; nothing bought.
     * Its books are its plots counted, so it holds a little more dry ground
     * than asked: the default city 315 plots for 309.7 (+1.7%), 21 blocks of
     * 120 m, 0.3024 km2. These are the rings alone; since 0.7.106 a new
     * city's founding takes its water after them, since LM1 as one patch of
     * blocks within FRESH_PATCH of the one it starts from, widened to
     * FRESH_PATCH_MOST where that is too little (the next found()).
     */
    public static CityLand found(World world, long x, long y, double dryKm2) {
        return found(world, x, y, dryKm2, 0);
    }

    /*
     * ...AND THE FRESH WATER ONE PLANT NEEDS (0.7.106, batch P5; Jerus's
     * A24, 2026-10-10: "found with fresh water for one plant"). The default
     * city's rings held 0.011 km2 of river, a limit of 1,324 units a month,
     * so the first Water Treatment Plant it built idled about 98% until it
     * bought lake or river (fixJ2 section 8.4, which asked "should a city
     * start with lake?"). Now, once the rings hold the dry ground, the
     * centre takes the founding's water as well: whole blocks of the same
     * level, in one patch (freshPatch()). The patch starts from a block
     * holding fresh water - the nearest the lake's centre (World.river()),
     * then north first, then west - and each time takes the block edge to
     * edge with it that holds the most fresh plots, the nearer the lake's
     * centre on a tie (then north to south and west to east), until the
     * centre's lake and river reach freshKm2 or no block beside it holds
     * any. Within FRESH_REACH plots of the site, which the founding lake's
     * far shore never lies beyond; a world with too little nearer founds
     * with what there is. The rings are what they were, so the city's dry
     * ground is what it was and the lake an island of its own ground, 1.9 to
     * 2.7 km off: on the default world 33 blocks of open lake and no dry
     * plot. Every block is holding 0's, drawn plot by plot like the rings
     * (drawnBooks()); the world's fields and its totals are untouched - a
     * field whose centre plot the lake's blocks hold goes with them whole,
     * as with any of the centre's.
     *
     * ONE PATCH, NOT A STRIP (LM1, 2026-11-11; Jerus's city 7.8 km west-
     * northwest of Stockholm). A24 let the water run on where the lake was
     * smaller than freshKm2: along the river that leaves it, and, while no
     * block beside those taken held any, in steps through dry blocks toward
     * the nearest fresh one. On Earth the nearest water is 0.4 to 1.5 km off
     * and a river is 1 to 5 plots (30 to 150 m) wide, so 514 fresh plots
     * meant kilometres of river: that city got a strip one or two blocks
     * wide winding 5 km between two lakes (113 blocks in a box of 37 by 32),
     * beside its 5 x 5 blocks of dry ground, and Jerus wants the start
     * compact. So the water is one patch. Every block holding fresh plots
     * within FRESH_REACH is a seed, nearest the lake's centre first; from
     * each in turn the patch grows by the rule above but only among blocks
     * within FRESH_PATCH of the seed, L-infinity, and never through a dry
     * block. The first seed whose patch reaches freshKm2 is taken (the
     * default world's 33 blocks of lake are the same, from its first seed;
     * the Stockholm city takes a lake of 36 to 41 blocks); where none
     * does, the square widens a block at a time, to FRESH_PATCH_MOST
     * (freshWater()): A24 is Jerus's own word, and a river 1 to 5 plots wide
     * holds 0.14 to 0.18 km2 in 3 blocks of its seed, a plant's water a
     * third full. Where none does at FRESH_PATCH_MOST either, the patch
     * holding the most fresh plots there, the earliest seed on a tie: a
     * city on a river alone founds short and buys the rest (Paris 0.33 km2
     * of the 0.49, Rome 0.25, the full file; they would hold it at 10 and
     * 14 blocks).
     */

    /** How far the founding takes blocks for its fresh water, in plots from the site, L-infinity: the founding lake's far shore at the most (World.RIVER_LAKE_NEAR + RIVER_LAKE_SPAN + LAKE_R_MIN + LAKE_R_SPAN, 107 plots, 3.2 km). */
    static final long FRESH_REACH = (long) Math.ceil(World.RIVER_LAKE_NEAR + World.RIVER_LAKE_SPAN
            + World.LAKE_R_MIN + World.LAKE_R_SPAN);

    /** The founding's water is one patch within this many blocks of the block it starts from, L-infinity (a 7 x 7 square, 840 m at the default level), so it is never a strip along a river (LM1, Jerus's Stockholm city). */
    static final int FRESH_PATCH = 3;

    /** Where no patch within FRESH_PATCH holds one plant's water, the square widens a block at a time up to this many blocks (a 13 x 13 square, 1.56 km at the default level), so a city on a river alone founds with A24's water where the river holds it that near (LM1; A24 is Jerus's own word). */
    static final int FRESH_PATCH_MOST = 6;

    /** A city's land at founding with at least freshKm2 of lake and river in its centre as well (0.7.106): the rings, then the water as one patch (LM1) - see above. freshKm2 0 is the rings alone. */
    public static CityLand found(World world, long x, long y, double dryKm2, double freshKm2) {
        CityLand land = new CityLand(world.key(), x, y);
        int level = LandGrid.levelFor(dryKm2 / World.KM2_PER_PLOT);
        long b = 1L << level;
        long target = (long) Math.ceil(dryKm2 / World.KM2_PER_PLOT - LandDrawing.WHOLE_PLOT);
        long cbx = Math.floorDiv(x, b), cby = Math.floorDiv(y, b), last = World.SIDE / b - 1;
        long dry = 0;
        byte[] t = new byte[World.TILE * World.TILE];
        outer:
        for (int ring = 0; target > 0; ring++) {
            if (ring > World.SIDE / b) throw new IllegalStateException("the world holds less dry ground than " + dryKm2 + " km2");
            for (long[] p : LandDrawing.ringOf(cbx, cby, ring)) {
                if (p[0] < 0 || p[1] < 0 || p[0] > last || p[1] > last) continue;
                dry += dryPlots(world, t, p[0] * b, p[1] * b, b);
                LandGrid.Fill f = new LandGrid.Fill(p[0] * b, p[1] * b, p[0] * b + b, p[1] * b + b, CENTRE);
                land.grid.fill(f.x0(), f.y0(), f.x1(), f.y1(), CENTRE);
                land.centreRects.add(f);
                land.centreEdits++;
                if (dry >= target) break outer;
            }
        }
        if (freshKm2 > 0) land.takeFresh(world, level, x, y, freshKm2);
        land.drawnBooks(world);
        return land;
    }

    /** The founding's water (0.7.106, one patch since LM1): blocks of `level` added to the centre from the founding lake until its fresh plots reach freshKm2 rounded up to a whole plot - see ...AND THE FRESH WATER ONE PLANT NEEDS. */
    private void takeFresh(World world, int level, long x, long y, double freshKm2) {
        long b = 1L << level, last = World.SIDE / b - 1;
        long target = (long) Math.ceil(freshKm2 / World.KM2_PER_PLOT - LandDrawing.WHOLE_PLOT);
        long sbx = Math.floorDiv(x, b), sby = Math.floorDiv(y, b), reach = (FRESH_REACH + b - 1) / b;
        World.River river = world.river();
        Map<Long, byte[]> tiles = new HashMap<>();
        Map<Long, Long> fresh = new HashMap<>();
        java.util.Set<Long> owned = new java.util.HashSet<>();
        for (LandGrid.Fill f : centreRects) owned.add(blockKey(f.x0() >> level, f.y0() >> level));
        for (long k : freshWater((bx, by) -> freshPlots(world, tiles, fresh, blockKey(bx, by), b), owned, sbx, sby, reach, last,
                river.lakeX(), river.lakeY(), b, target)) {
            long bx = k >> 32, by = (int) k;
            grid.fill(bx * b, by * b, bx * b + b, by * b + b, CENTRE);
            centreRects.add(new LandGrid.Fill(bx * b, by * b, bx * b + b, by * b + b, CENTRE));
            centreEdits++;
        }
    }

    /**
     * The founding's water, widened where it must be (LM1): freshPatch() within FRESH_PATCH of its seed, and where no
     * patch that near brings the owned blocks' fresh plots to `target`, within one block more at a time up to
     * FRESH_PATCH_MOST - the first square whose patch reaches it, else the widest square's best patch. The arguments are
     * freshPatch()'s.
     */
    static List<Long> freshWater(java.util.function.LongBinaryOperator freshOf, java.util.Set<Long> owned, long sbx, long sby,
            long reach, long last, double lx, double ly, long b, long target) {
        long have = 0;
        for (long k : owned) have += freshOf.applyAsLong(k >> 32, (int) k);
        List<Long> taken = List.of();
        for (int patch = FRESH_PATCH; patch <= FRESH_PATCH_MOST; patch++) {
            taken = freshPatch(freshOf, owned, sbx, sby, reach, last, lx, ly, b, target, patch);
            long held = have;
            for (long k : taken) held += freshOf.applyAsLong(k >> 32, (int) k);
            if (held >= target) return taken;
        }
        return taken;
    }

    /** A block with its distance from the lake's centre and its fresh plots, for freshPatch(). */
    private record Block(long bx, long by, double near, long fresh) {
        long key() { return blockKey(bx, by); }
    }

    /** The order the founding's blocks come in: the nearer the lake's centre, then north first, then west first. */
    private static final java.util.Comparator<Block> NEARER = java.util.Comparator.comparingDouble(Block::near)
            .thenComparingLong(Block::by).thenComparingLong(Block::bx);

    /**
     * The founding's water as one patch (LM1; see ...AND THE FRESH WATER ONE PLANT NEEDS): the keys of the blocks it
     * takes, in the order taken. Every block not in `owned` that holds fresh plots (`freshOf`, a block's column and
     * row to its fresh plots; it is asked once of each block in reach) and lies within `reach` blocks of the site's
     * block (sbx, sby), L-infinity, is a seed, the nearest the lake's centre (lx, ly) first, then north, then west.
     * From each seed in that order a patch grows: the block edge to edge with the patch that holds the most fresh
     * plots, the nearer the lake's centre on a tie, then north, then west - among blocks not owned, in reach and
     * within `patch` blocks of the seed, L-infinity - until the owned blocks' fresh plots and the patch's reach
     * `target`, or none beside it holds any: never a step through dry blocks. The first seed whose patch reaches
     * `target` is taken; where none does, the patch holding the most fresh plots, the earliest seed on a tie; none
     * where the owned blocks hold `target` already or no block in reach holds any. `b` is the block's side, `last`
     * the world's last block.
     */
    static List<Long> freshPatch(java.util.function.LongBinaryOperator freshOf, java.util.Set<Long> owned, long sbx, long sby,
            long reach, long last, double lx, double ly, long b, long target, long patch) {
        long have = 0;
        for (long k : owned) have += freshOf.applyAsLong(k >> 32, (int) k);
        if (have >= target) return List.of();
        Map<Long, Block> seeds = new HashMap<>();
        for (long by = Math.max(0, sby - reach); by <= Math.min(last, sby + reach); by++) {
            for (long bx = Math.max(0, sbx - reach); bx <= Math.min(last, sbx + reach); bx++) {
                long k = blockKey(bx, by), f;
                if (owned.contains(k) || (f = freshOf.applyAsLong(bx, by)) <= 0) continue;
                seeds.put(k, new Block(bx, by, fromLake(bx, by, b, lx, ly), f));
            }
        }
        List<Block> order = new ArrayList<>(seeds.values());
        order.sort(NEARER);
        long[][] steps = { { 0, -1 }, { 1, 0 }, { 0, 1 }, { -1, 0 } };
        List<Long> best = List.of();
        long bestHeld = 0;
        for (Block seed : order) {
            List<Long> taken = new ArrayList<>();
            java.util.Set<Long> met = new java.util.HashSet<>();
            List<Block> beside = new ArrayList<>();
            long held = 0;
            Block next = seed;
            met.add(seed.key());
            while (next != null) {
                taken.add(next.key());
                held += next.fresh();
                if (have + held >= target) return taken;
                for (long[] d : steps) {
                    long nk = blockKey(next.bx() + d[0], next.by() + d[1]);
                    Block nb = seeds.get(nk);
                    if (nb == null || !met.add(nk) || !within(nb.bx(), nb.by(), seed.bx(), seed.by(), patch, last)) continue;
                    beside.add(nb);
                }
                next = null;
                for (Block c : beside) {
                    if (next == null || c.fresh() > next.fresh() || (c.fresh() == next.fresh() && NEARER.compare(c, next) < 0)) next = c;
                }
                if (next != null) beside.remove(next);
            }
            if (held > bestHeld) { best = taken; bestHeld = held; }
        }
        return best;
    }

    /** Whether block (bx, by) is on the world and within `reach` blocks of the site's, L-infinity. */
    private static boolean within(long bx, long by, long sbx, long sby, long reach, long last) {
        return bx >= 0 && by >= 0 && bx <= last && by <= last && Math.abs(bx - sbx) <= reach && Math.abs(by - sby) <= reach;
    }

    /** How far block (bx, by)'s middle lies from the lake's centre (lx, ly), in plots. */
    private static double fromLake(long bx, long by, long b, double lx, double ly) {
        return Math.hypot(bx * b + b / 2.0 - lx, by * b + b / 2.0 - ly);
    }

    /** A block's key: its column in the high half, its row in the low. */
    static long blockKey(long bx, long by) { return (bx << 32) | (by & 0xffffffffL); }

    /** The fresh plots of block k, `b` plots a side, read a tile at a time and kept. */
    private static long freshPlots(World world, Map<Long, byte[]> tiles, Map<Long, Long> fresh, long k, long b) {
        Long known = fresh.get(k);
        if (known != null) return known;
        long x0 = (k >> 32) * b, y0 = (int) k * b, n = 0;
        for (long y = y0; y < y0 + b; y++) {
            for (long x = x0; x < x0 + b; x++) {
                long tx = Math.floorDiv(x, World.TILE), ty = Math.floorDiv(y, World.TILE);
                byte[] t = tiles.computeIfAbsent(blockKey(tx, ty), q -> {
                    byte[] out = new byte[World.TILE * World.TILE];
                    world.tileTerrain(tx, ty, out);
                    return out;
                });
                if (t[(int) ((y - ty * World.TILE) * World.TILE + (x - tx * World.TILE))] == World.FRESH) n++;
            }
        }
        fresh.put(k, n);
        return n;
    }

    /** The dry plots of a square of `b` plots at (x0, y0), read a tile at a time. */
    private static long dryPlots(World world, byte[] t, long x0, long y0, long b) {
        long n = 0;
        for (long ty = Math.floorDiv(y0, World.TILE); ty <= Math.floorDiv(y0 + b - 1, World.TILE); ty++) {
            for (long tx = Math.floorDiv(x0, World.TILE); tx <= Math.floorDiv(x0 + b - 1, World.TILE); tx++) {
                world.tileTerrain(tx, ty, t);
                long px0 = tx * World.TILE, py0 = ty * World.TILE;
                for (long y = Math.max(y0, py0); y < Math.min(y0 + b, py0 + World.TILE); y++) {
                    for (long x = Math.max(x0, px0); x < Math.min(x0 + b, px0 + World.TILE); x++) {
                        if (World.dry(t[(int) ((y - py0) * World.TILE + (x - px0))])) n++;
                    }
                }
            }
        }
        return n;
    }

    /** The centre's books from its plots drawn (LandDrawing.drawnClasses()), and every field whose centre plot is on it, whole. */
    private void drawnBooks(World world) {
        long[] relief = new long[RELIEF_AREAS];
        double[] k = LandDrawing.km2Of(LandDrawing.drawnClasses(world, grid, relief));
        System.arraycopy(k, 0, centreKm2, 0, AREAS);
        for (int i = 0; i < RELIEF_AREAS; i++) centreRelief[i] = relief[i] * World.KM2_PER_PLOT;
        Arrays.fill(centreSites, 0);
        Arrays.fill(centreAmounts, 0);
        for (Resource r : Resource.values()) {
            if (!r.inFields()) continue;
            for (int cell : cellsUnder(grid.minX(), grid.minY(), grid.maxX() - 1, grid.maxY() - 1)) {
                for (Deposit d : fields(world, cell, r)) {
                    if (grid.owner(d.x(), d.y()) != CENTRE) continue;
                    centreSites[r.ordinal()] += d.sites();
                    centreAmounts[r.ordinal()] += d.amount();
                }
            }
        }
        centreAmounts[Resource.FOREST.ordinal()] = Math.rint(centreKm2[FOREST] * World.FOREST_M3_PER_KM2);
        recount();
    }

    /* =====================================================================
       A CENTRE DRAWN AGAIN FOR A HAND-SET AREA
       ===================================================================== */

    /** Draws the centre again from a conversion's result round the same site - a restatement - and folds every purchase into it: the same object, so the map and the office bound to it see the land drawn again (centreStamp()). */
    void redraw(LandDrawing.Result r) {
        if (r.siteX() != siteX || r.siteY() != siteY) throw new IllegalArgumentException("a restatement keeps the site");
        take(r);
    }

    private void take(LandDrawing.Result r) {
        grid = LandGrid.replay(r.fills());
        centreRects.clear();
        centreRects.addAll(r.fills());
        centreEdits++;
        for (int a = 0; a < AREAS; a++) centreKm2[a] = r.km2(a);
        for (int i = 0; i < RELIEF_AREAS; i++) centreRelief[i] = r.relief(i);
        for (Resource res : Resource.values()) {
            centreSites[res.ordinal()] = (int) Math.min(Integer.MAX_VALUE, r.sites(res));
            centreAmounts[res.ordinal()] = r.amount(res);
        }
        legacyX = r.legacyX();
        legacyY = r.legacyY();
        legacySites = r.legacySites();
        purchases.clear();
        parts.clear();
        partIndex.clear();
        // Everything is the centre now: on the old world's fields when the centre was (LandDrawing.fromFigure()'s `legacy`).
        oldWorldHoldings = Math.min(oldWorldHoldings, 1);
        recount();
    }

    private void addPart(PartField p) {
        parts.add(p);
        partIndex.put(new FieldKey(p.kind().ordinal(), p.cell(), p.index()), p);
    }

    /** Sets one purchase's ground by relief by fiat (ET1): the k-th, from 0, its offer kept but for RELIEF_AREAS figures in square kilometres - a fixture's hills; a row of another width reads it flat, as a save's does. */
    void setPurchaseRelief(int k, double[] relief) {
        Purchase p = purchases.get(k);
        purchases.set(k, new Purchase(LandParcel.fromOfferRow(p.offer().offerRow(), relief), p.month(), p.paidLocal()));
        recount();
    }

    /** Sets the centre's ground by relief by fiat (ET1): a fixture's hills - RELIEF_AREAS figures in square kilometres, ignored when of another width. The five areas are not touched, so a fixture keeps its four reliefs adding up to its DRY area. */
    void setCentreRelief(double[] relief) {
        if (relief == null || relief.length != RELIEF_AREAS) return;
        System.arraycopy(relief, 0, centreRelief, 0, RELIEF_AREAS);
        recount();
    }

    /** Sets what the centre holds of one resource - a restatement keeping the city's, or a fixture's ore (LandManager.restoreSites()). */
    void setCentre(Resource r, int sites, double amount) {
        centreSites[r.ordinal()] = Math.max(0, sites);
        centreAmounts[r.ordinal()] = Math.max(0, amount);
        recount();
    }

    /** Adds the totals up again, in acquisition order. */
    private void recount() {
        System.arraycopy(centreKm2, 0, totalKm2, 0, AREAS);
        System.arraycopy(centreRelief, 0, totalRelief, 0, RELIEF_AREAS);
        for (int k = 0; k < KINDS; k++) {
            totalSites[k] = centreSites[k];
            totalAmounts[k] = centreAmounts[k];
        }
        for (Purchase p : purchases) add(p.offer());
    }

    private void add(LandParcel o) {
        for (int a = 0; a < AREAS; a++) totalKm2[a] += o.getKm2(a);
        for (int i = 0; i < RELIEF_AREAS; i++) totalRelief[i] += o.getReliefKm2(i);
        for (Resource r : Resource.values()) {
            totalSites[r.ordinal()] += o.getSites(r);
            totalAmounts[r.ordinal()] += o.getAmount(r);
        }
    }

    /**
     * Buys an offer: its rectangle's plots no holding owns are claimed for
     * the next holding (LandGrid.fill()), and the purchase is kept, after
     * every one before it. Its books are as it was listed: its ground could
     * not change while it stood.
     */
    public void extend(LandParcel offer, int month, double paidLocal) {
        grid.fill(offer.getX0(), offer.getY0(), offer.getX1(), offer.getY1(), purchases.size() + 1);
        purchases.add(new Purchase(offer, month, paidLocal));
        add(offer);
    }

    /* =====================================================================
       WHAT IT IS
       ===================================================================== */

    /** The seed of the world it lies on. */
    public long seed()                  { return seed; }
    /** The key of the world it lies on (0.7.115): World.of(key()) is its ground. */
    public World.Key key()              { return key; }

    /** The founding site, as a plot: east from the world's west edge... */
    public long siteX()                 { return siteX; }

    /** ...and south from its north edge. */
    public long siteY()                 { return siteY; }

    /** The ground on the grid: which holding owns each plot. Read it; only this class fills it. */
    public LandGrid grid()              { return grid; }

    /** The city's block level: LandGrid.levelFor() of every plot it owns (spec-grid star 2). */
    public int level()                  { return grid.level(); }

    /** The centre's blocks, as rectangles for holding 0, in the order drawn. */
    public List<LandGrid.Fill> centreRects() { return Collections.unmodifiableList(centreRects); }

    /** One of the centre's areas, in square kilometres (TOTAL, DRY, FRESH, SEA or FOREST). */
    public double centreKm2(int area)   { return centreKm2[area]; }

    /** The centre's dry ground by relief, or its shallow sea, in square kilometres (RELIEF_FLAT, RELIEF_FOOTHILL, RELIEF_STEEP, RELIEF_VERY_STEEP; RELIEF_SHALLOW): the four reliefs add up to centreKm2(DRY). */
    public double centreReliefKm2(int relief) { return centreRelief[relief]; }

    /** The centre's sites of a resource. */
    public int centreSites(Resource r)  { return centreSites[r.ordinal()]; }

    /** The centre's amount of a resource, in its unit. */
    public double centreAmount(Resource r) { return centreAmounts[r.ordinal()]; }

    /** A converted centre's legacy iron field: its plot east, -1 when there is none... */
    public long legacyX()               { return legacyX; }

    /** ...south... */
    public long legacyY()               { return legacyY; }

    /** ...and its sites. */
    public int legacySites()            { return legacySites; }

    /** The purchases, in the order they were made. */
    public List<Purchase> purchases()   { return Collections.unmodifiableList(purchases); }

    /** The fields the city holds only part of, a converted 0.7.58-0.7.63 save's (spec-grid 2.6). */
    public List<PartField> partFields() { return Collections.unmodifiableList(parts); }

    /**
     * THE OLD WORLD'S GROUND (0.7.99, batch W1): how many holdings - the
     * centre, then the purchases after it in the order made - hold the
     * fields the world had to 0.7.98 (World.legacyFieldsInCell()). A city
     * founded on 0.7.99 holds none; a save from before (format 35 and older)
     * holds all it had when it was first loaded, the ground and deposits it
     * owned as saved, and buys the new world's from then on (Game's load,
     * NEW_FIELDS_FORMAT). Saved (DataSave's landOldWorldHoldings).
     */
    public int oldWorldHoldings() { return oldWorldHoldings; }

    /** Whether a holding (0 the centre, k the k-th purchase; -1 none) holds the old world's fields. */
    public boolean onOldWorld(int holding) { return holding >= 0 && holding < oldWorldHoldings; }

    /** Sets how many holdings hold the old world's fields, 0 to every holding the city has: a load's (Game). */
    void setOldWorldHoldings(int holdings) {
        oldWorldHoldings = Math.max(0, Math.min(holdings, 1 + purchases.size()));
    }

    /** The first save format whose land says which holdings hold the old world's fields (oldWorldHoldings()): 36. An older save's are all of them. */
    public static final int NEW_FIELDS_FORMAT = 36;

    /** A converted city's purchase records as its save had them (the old 28-wide rows), kept as history; null for a city founded on the grid. */
    public double[][] convertedHistory() { return converted == null ? null : deepCopy(converted); }

    /** One of the whole city's areas, centre and purchases, in square kilometres. */
    public double totalKm2(int area)    { return totalKm2[area]; }

    /** ...and one of the whole city's reliefs, or its shallow sea: the four reliefs add up to totalKm2(DRY). */
    public double totalReliefKm2(int relief) { return totalRelief[relief]; }

    /** The whole city's sites of a resource. */
    public long totalSites(Resource r)  { return totalSites[r.ordinal()]; }

    /** The whole city's amount of a resource, as listed: O, what conservation counts the city's (spec-land 2.1). */
    public double totalAmount(Resource r) { return totalAmounts[r.ordinal()]; }

    /** What the purchases alone hold of a resource's sites. */
    public long purchasedSites(Resource r) { return totalSites[r.ordinal()] - centreSites[r.ordinal()]; }

    /** ...and of its amount. */
    public double purchasedAmount(Resource r) {
        double sum = 0;
        for (Purchase p : purchases) sum += p.offer().getAmount(r);
        return sum;
    }

    /** What each holding listed of a resource, in acquisition order: the centre first, then each purchase - the order it is worked out in. */
    public double[] amountsInOrder(Resource r) {
        double[] out = new double[1 + purchases.size()];
        out[0] = centreAmounts[r.ordinal()];
        for (int i = 0; i < purchases.size(); i++) out[i + 1] = purchases.get(i).offer().getAmount(r);
        return out;
    }

    /** ...and each holding's sites of it, in the same order (0.7.79). */
    public long[] sitesInOrder(Resource r) {
        long[] out = new long[1 + purchases.size()];
        out[0] = centreSites[r.ordinal()];
        for (int i = 0; i < purchases.size(); i++) out[i + 1] = purchases.get(i).offer().getSites(r);
        return out;
    }

    /** A side's name: North, East, South or West. */
    public static String sideName(int side) { return SIDE_NAMES[side]; }

    /** The holding owning plot (x, y): 0 the centre, k the k-th purchase, -1 none. */
    public int holdingOf(long x, long y) { return grid.owner(x, y); }

    /** Whether the city owns a plot. */
    public boolean ownsPlot(long x, long y) { return grid.owner(x, y) >= 0; }

    /** Whether the city owns the point (dx, dy) from the site plot's centre: the plot it lies in. */
    public boolean owns(double dx, double dy) {
        return ownsPlot(siteX + (long) Math.floor(dx + 0.5), siteY + (long) Math.floor(dy + 0.5));
    }

    /** The stamp of the centre's blocks: what a map tells a restatement by (CityMap.syncLand()). */
    public long centreStamp() {
        // (AP2) Kept between the centre's changes: the count is read before the blocks and raised after they change, so a hash
        // kept is never older than its count (slot 9: every block hashed again at each of the millions of plots a highway's search read).
        int edits = centreEdits;
        long[] kept = centreStampKept;
        if (kept != null && kept[0] == edits) return kept[1];
        long h = centreStampDrawn();
        centreStampKept = new long[] {edits, h};
        return h;
    }

    /** centreStamp() hashed from the blocks, never kept: a harness's (LandCheck, AP2). */
    long centreStampDrawn() {
        long h = World.mix(seed ^ World.mix(siteX * 0x9E3779B97F4A7C15L ^ siteY));
        for (LandGrid.Fill f : centreRects) h = World.mix(h ^ World.mix(f.x0() * 31 + f.y0()) ^ (f.x1() * 0xC2B2AE3D27D4EB4FL + f.y1()));
        return h;
    }

    /** The stamp of all its ground: the centre's blocks, then every purchase's rectangle, in order (the sidecar's land stamp, spec-grid 2.4). */
    public long stamp() { return stamp(purchases.size()); }

    /** ...of the centre and its first n purchases: the ground a map has measured when it has seen n of them. */
    public long stamp(int n) {
        long h = centreStamp();
        for (int i = 0; i < Math.min(n, purchases.size()); i++) {
            LandParcel o = purchases.get(i).offer();
            h = World.mix(h ^ World.mix(o.getX0() * 31 + o.getY0()) ^ (o.getX1() * 0xC2B2AE3D27D4EB4FL + o.getY1()));
        }
        return World.mix(h ^ n);
    }

    /* =====================================================================
       THE FIELDS ON A PIECE OF GROUND (spec-land star 12; spec-grid 2.6)
       ===================================================================== */

    /** Whether a field is one the city holds only part of. */
    public boolean isPart(Deposit d) { return d.cell() >= 0 && partIndex.containsKey(new FieldKey(d.kind().ordinal(), d.cell(), d.index())); }

    /** The part field record of a field, or null when the city does not hold it in part. */
    PartField partOf(Deposit d) {
        return d.cell() < 0 ? null : partIndex.get(new FieldKey(d.kind().ordinal(), d.cell(), d.index()));
    }

    /**
     * The holding a field's k-th site is the city's by, or -1: a whole
     * field's holding is the one whose ground holds its centre plot; a part
     * field's site is the converted centre's when the save held it, else
     * the holding whose ground holds the site's plot (LandDrawing.sitePlot()).
     * A converted centre's legacy field (cell -1) is the centre's.
     */
    public int siteHolding(Deposit d, int k) {
        if (d.cell() < 0) return CENTRE;
        PartField p = partOf(d);
        if (p == null) return grid.owner(d.x(), d.y());
        for (int s : p.owned()) if (s == k) return CENTRE;
        long[] at = LandDrawing.sitePlot(d, k);
        int h = grid.owner(at[0], at[1]);
        return h > CENTRE ? h : -1;
    }

    /**
     * What the plots of [x0, x1) x [y0, y1) no holding owns hold of the
     * fields (spec-land star 12): every field whose centre plot is one of
     * them, whole, and each site there of a field the city holds in part
     * (its share, Deposit.siteAmount()) - added into sites and amounts.
     * Forest's timber is the caller's, from the ground's area.
     */
    void fieldsOn(long x0, long y0, long x1, long y1, int[] sites, double[] amounts) {
        fieldsOn(x0, y0, x1, y1, EVERY_PLOT, sites, amounts);
    }

    /** A test of one plot, by its plot coordinates: fieldsOn()'s filter, for the fields whose centre or site plot is one the test passes. */
    @FunctionalInterface
    interface PlotTest {
        boolean passes(long x, long y);
    }

    /** The test that passes every plot: fieldsOn(...) without a filter is this one (WN5: LandSellers asks for one seller's fields at a time). */
    private static final PlotTest EVERY_PLOT = (x, y) -> true;

    /**
     * ...of the fields whose centre plot passes `keep` (a whole field), and the part field's sites whose plot passes it - fieldsOn()'s own arithmetic
     * with a filter (WN5: the land office splits an offer's fields by the nation that sells the ground they stand on, LandSellers.split()).
     */
    void fieldsOn(long x0, long y0, long x1, long y1, PlotTest keep, int[] sites, double[] amounts) {
        World world = World.of(key);
        for (Resource r : Resource.values()) {
            if (!r.inFields()) continue;
            for (int cell : cellsUnder(x0, y0, x1 - 1, y1 - 1)) {
                for (Deposit d : fields(world, cell, r)) {
                    if (d.x() < x0 || d.x() >= x1 || d.y() < y0 || d.y() >= y1) continue;
                    if (isPart(d) || grid.owner(d.x(), d.y()) >= 0 || !keep.passes(d.x(), d.y())) continue;
                    sites[r.ordinal()] += d.sites();
                    amounts[r.ordinal()] += d.amount();
                }
            }
        }
        for (PartField p : parts) {
            Deposit d = fieldOf(world, p);
            if (d == null) continue;
            boolean[] mine = new boolean[d.sites()];
            for (int s : p.owned()) if (s >= 0 && s < mine.length) mine[s] = true;
            for (int k = 0; k < d.sites(); k++) {
                if (mine[k]) continue;
                long[] at = LandDrawing.sitePlot(d, k);
                if (at[0] < x0 || at[0] >= x1 || at[1] < y0 || at[1] >= y1 || grid.owner(at[0], at[1]) >= 0 || !keep.passes(at[0], at[1])) continue;
                sites[p.kind().ordinal()]++;
                amounts[p.kind().ordinal()] += d.siteAmount(k);
            }
        }
    }

    /**
     * ...and fieldsOn()'s twin by type (0.7.142, batch I13; I1's note): what
     * the plots of [x0, x1) x [y0, y1) no holding owns hold of one resource's
     * fields, split by each field's type (Deposit.type()) in
     * Resource.typesOf()'s order - added into sites and amounts, each array
     * as long as the resource's types. The same fields fieldsOn() counts, by
     * the same rules, so the types add up to its count of the resource: the
     * land office's hover reads it (an offer's fields by type), and
     * BuildCardCheck 12 holds the two together.
     */
    public void fieldsOnByType(long x0, long y0, long x1, long y1, Resource r, long[] sites, double[] amounts) {
        if (r == null || !r.inFields()) return;
        fieldsOnByType(World.of(key), x0, y0, x1, y1, r, sites, amounts);
    }

    /** The same count on a reader's private world: no first-build monitor shared with the month (MWT2). */
    void fieldsOnByType(World world, long x0, long y0, long x1, long y1, Resource r, long[] sites, double[] amounts) {
        if (r == null || !r.inFields()) return;
        java.util.List<Deposit.FieldType> types = r.typesOf();
        for (int cell : cellsUnder(x0, y0, x1 - 1, y1 - 1)) {
            for (Deposit d : fields(world, cell, r)) {
                if (d.x() < x0 || d.x() >= x1 || d.y() < y0 || d.y() >= y1) continue;
                if (isPart(d) || grid.owner(d.x(), d.y()) >= 0) continue;
                int t = Math.max(0, types.indexOf(d.type()));
                sites[t] += d.sites();
                amounts[t] += d.amount();
            }
        }
        for (PartField p : parts) {
            if (p.kind() != r) continue;
            Deposit d = fieldOf(world, p);
            if (d == null) continue;
            int t = Math.max(0, types.indexOf(d.type()));
            boolean[] mine = new boolean[d.sites()];
            for (int s : p.owned()) if (s >= 0 && s < mine.length) mine[s] = true;
            for (int k = 0; k < d.sites(); k++) {
                if (mine[k]) continue;
                long[] at = LandDrawing.sitePlot(d, k);
                if (at[0] < x0 || at[0] >= x1 || at[1] < y0 || at[1] >= y1 || grid.owner(at[0], at[1]) >= 0) continue;
                sites[t]++;
                amounts[t] += d.siteAmount(k);
            }
        }
    }

    /**
     * ...and field by field (0.7.142): each field of a resource an offer's
     * ground holds, by fieldsOn()'s rules and in its order - {its type's
     * index in Resource.typesOf(), its sites there} - a whole field all its
     * sites, a field the city holds in part the sites of it on the offer.
     * What Build's field payback weighs, the best mine that fits each field
     * (BuildAdvice.fieldMines()).
     */
    public java.util.List<int[]> fieldSitesOn(LandParcel p, Resource r) {
        java.util.List<int[]> out = new java.util.ArrayList<>();
        if (p == null || r == null || !r.inFields()) return out;
        long x0 = p.getX0(), y0 = p.getY0(), x1 = p.getX1(), y1 = p.getY1();
        World world = World.of(key);
        java.util.List<Deposit.FieldType> types = r.typesOf();
        for (int cell : cellsUnder(x0, y0, x1 - 1, y1 - 1)) {
            for (Deposit d : fields(world, cell, r)) {
                if (d.x() < x0 || d.x() >= x1 || d.y() < y0 || d.y() >= y1) continue;
                if (isPart(d) || grid.owner(d.x(), d.y()) >= 0) continue;
                out.add(new int[] { Math.max(0, types.indexOf(d.type())), d.sites() });
            }
        }
        for (PartField pf : parts) {
            if (pf.kind() != r) continue;
            Deposit d = fieldOf(world, pf);
            if (d == null) continue;
            boolean[] mine = new boolean[d.sites()];
            for (int s : pf.owned()) if (s >= 0 && s < mine.length) mine[s] = true;
            int n = 0;
            for (int k = 0; k < d.sites(); k++) {
                if (mine[k]) continue;
                long[] at = LandDrawing.sitePlot(d, k);
                if (at[0] < x0 || at[0] >= x1 || at[1] < y0 || at[1] >= y1 || grid.owner(at[0], at[1]) >= 0) continue;
                n++;
            }
            if (n > 0) out.add(new int[] { Math.max(0, types.indexOf(d.type())), n });
        }
        return out;
    }

    /** ...an offer's (0.7.142): its rectangle's sites of each of a resource's types, in Resource.typesOf()'s order. */
    public long[] sitesOnByType(LandParcel p, Resource r) {
        int n = r == null ? 0 : r.typesOf().size();
        long[] sites = new long[n];
        if (p == null || n == 0) return sites;
        fieldsOnByType(p.getX0(), p.getY0(), p.getX1(), p.getY1(), r, sites, new double[n]);
        return sites;
    }

    /** A field the city holds, and how much of it: every site and all its amount of a whole field, the sites a holding has of a part field. */
    public record Held(Deposit field, int sites, double amount) { }

    /**
     * The fields of a resource the city holds, holding by holding in
     * acquisition order - the centre first, then each purchase (0.7.79, batch
     * O3): each whole field in the holding whose ground holds its centre plot
     * (in the world's order, its cell row by row and then its index), then
     * the sites a holding has of each part field (siteHolding()). What the
     * ground is worked out in and what its sites lie on (LandManager's oil
     * by grade, and its dry and sea sites). A holding's books are as it was
     * listed, so the fields here can fall short of them - a fixture's ground
     * by fiat (setCentre()) - and the reader reconciles them.
     */
    public List<List<Held>> heldFields(Resource r) {
        int n = 1 + purchases.size();
        List<List<Held>> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) out.add(new ArrayList<>());
        if (!r.inFields() || grid.ownedPlots() == 0) return out;
        World world = World.of(key);
        // The cells under the holdings' rectangles, each once, in the world's order.
        java.util.TreeSet<Integer> cells = new java.util.TreeSet<>();
        for (LandGrid.Fill f : centreRects) for (int c : cellsUnder(f.x0(), f.y0(), f.x1() - 1, f.y1() - 1)) cells.add(c);
        for (Purchase p : purchases) {
            LandParcel o = p.offer();
            for (int c : cellsUnder(o.getX0(), o.getY0(), o.getX1() - 1, o.getY1() - 1)) cells.add(c);
        }
        for (int cell : cells) {
            for (Deposit d : fieldsIn(cell, r)) {
                if (isPart(d)) continue;
                int h = grid.owner(d.x(), d.y());
                if (h >= 0 && h < n) out.get(h).add(new Held(d, d.sites(), d.amount()));
            }
        }
        for (PartField p : parts) {
            if (p.kind() != r) continue;
            Deposit d = fieldOf(world, p);
            if (d == null) continue;
            int[] sites = new int[n];
            double[] amounts = new double[n];
            for (int k = 0; k < d.sites(); k++) {
                int h = siteHolding(d, k);
                if (h < 0 || h >= n) continue;
                sites[h]++;
                amounts[h] += d.siteAmount(k);
            }
            for (int h = 0; h < n; h++) if (sites[h] > 0) out.get(h).add(new Held(d, sites[h], amounts[h]));
        }
        return out;
    }

    /* ----- the ground by type (0.7.110, batch I1; docs/studies/spec-materials.md 2.4) ----- */

    /**
     * A piece of a resource's ground as a holding listed it, of one type: a
     * field it holds (`field`), or with `field` null what it listed past its
     * fields - ground by fiat (setCentre()), or a converted centre's legacy
     * field - which is the resource's first type.
     */
    public record Piece(int holding, Deposit field, Deposit.FieldType type, int sites, double amount) { }

    /**
     * The city's ground of a resource piece by piece, in the order it is
     * worked out (0.7.110): each holding in acquisition order, its fields as
     * heldFields() lists them, each as far as what the holding listed goes
     * (sites and amount each), then what it listed past them as one piece of
     * the first type - so each holding's pieces add up to what it listed,
     * sites to the site and whole tonnes to the tonne, as its sea sites are
     * counted (LandManager.getSites(r, dry)). What the ground by type, its
     * runs and the packing of the works on it read (LandManager, THE GROUND
     * BY TYPE). A resource of one type: its NONE pieces the same way.
     */
    public List<Piece> typedPieces(Resource r) {
        Deposit.FieldType first = r.typesOf().get(0);
        long[] listedSites = sitesInOrder(r);
        double[] listed = amountsInOrder(r);
        List<List<Held>> held = heldFields(r);
        List<Piece> out = new ArrayList<>();
        for (int h = 0; h < listed.length; h++) {
            long sitesLeft = listedSites[h];
            double left = listed[h];
            if (h < held.size()) {
                for (Held f : held.get(h)) {
                    if (sitesLeft <= 0 && !(left > 0)) break;
                    int s = (int) Math.min(sitesLeft, f.sites());
                    double a = Math.min(left, f.amount());
                    if (s <= 0 && !(a > 0)) continue;
                    sitesLeft -= s;
                    left -= a;
                    out.add(new Piece(h, f.field(), f.field().type(), s, a));
                }
            }
            if (sitesLeft > 0 || left > 0) out.add(new Piece(h, null, first, (int) Math.min(Integer.MAX_VALUE, sitesLeft), Math.max(0, left)));
        }
        return out;
    }

    /** The city's sites of a resource by type, in Resource.typesOf()'s order (0.7.110): its pieces' (typedPieces()), so they add up to totalSites(r) exactly. */
    public long[] sitesByType(Resource r) {
        List<Deposit.FieldType> types = r.typesOf();
        long[] out = new long[types.size()];
        for (Piece p : typedPieces(r)) out[types.indexOf(p.type())] += p.sites();
        return out;
    }

    /** The world's field a part field record names, or null: the old world's (a part field is a 0.7.58-0.7.63 save's, converted). */
    static Deposit fieldOf(World world, PartField p) {
        for (Deposit d : legacyFields(world, p.cell(), p.kind())) if (d.index() == p.index()) return d;
        return null;
    }

    /** The world cells under a box of plots, clipped to the world, row by row. */
    static int[] cellsUnder(double bx0, double by0, double bx1, double by1) {
        long cx0 = Math.max(0, (long) Math.floor(bx0 / World.CELL)), cx1 = Math.min(World.CELLS - 1, (long) Math.floor(bx1 / World.CELL));
        long cy0 = Math.max(0, (long) Math.floor(by0 / World.CELL)), cy1 = Math.min(World.CELLS - 1, (long) Math.floor(by1 / World.CELL));
        if (cx0 > cx1 || cy0 > cy1) return new int[0];
        int[] out = new int[(int) ((cx1 - cx0 + 1) * (cy1 - cy0 + 1))];
        int at = 0;
        for (long cy = cy0; cy <= cy1; cy++) for (long cx = cx0; cx <= cx1; cx++) out[at++] = (int) (cy * World.CELLS + cx);
        return out;
    }

    private record CellKey(World.Key world, int cell, Resource kind, boolean legacy) { }

    /** How many cells' fields are kept: 256 - the nine round a site for every resource, and the cells a large holding reaches. */
    static final int CELLS_KEPT = 256;

    private static final EarthMemory<CellKey, List<Deposit>> CELLS = new EarthMemory<>(64, CELLS_KEPT);

    /** What is kept of the worlds' cells and tiles let go, as at the game's start: a check's. */
    static void forgetForTest() {
        CELLS.forgetForTest();
        TILE_COUNTS.forgetForTest();
    }

    /** A cell's fields of a resource (World.fieldsInCell()), kept: drawing them places every field again, and the offers of one city ask for the same few cells. */
    static List<Deposit> fields(World world, int cell, Resource r) {
        return kept(world, cell, r, false);
    }

    /** ...and the old world's (World.legacyFieldsInCell(), to 0.7.98), kept the same way: what an older save's ground holds, and its conversion reads. */
    static List<Deposit> legacyFields(World world, int cell, Resource r) {
        return kept(world, cell, r, true);
    }

    private static List<Deposit> kept(World world, int cell, Resource r, boolean legacy) {
        CellKey key = new CellKey(world.key(), cell, r, legacy);
        List<Deposit> got = CELLS.get(key);
        if (got == null) {
            got = Collections.unmodifiableList(new ArrayList<>(legacy ? world.legacyFieldsInCell(cell, r) : world.fieldsInCell(cell, r)));
            CELLS.put(key, got);
        }
        return got;
    }

    /**
     * A cell's fields of a resource as this city sees them (0.7.99, batch
     * W1): the world's (fields()), but on ground held under the old world -
     * the holdings an older save brought with it, oldWorldHoldings() - the
     * fields that ground held then (legacyFields()), as saved: each field
     * whose centre plot such a holding owns, of the old world's, and every
     * other field of the new. What the city's holdings hold (heldFields()),
     * the map draws and the hover names; a city founded on 0.7.99 sees the
     * world's alone.
     */
    public List<Deposit> fieldsIn(int cell, Resource r) {
        return fieldsIn(worldFields(World.of(key), cell, r, oldWorldHoldings > 0), r);
    }

    /** ...from the world's part in hand (worldFields(), its old world's where oldWorldHoldings() is over nought): this reads the city's ground alone, so on the screen's thread it waits for nothing (MWT1). */
    List<Deposit> fieldsIn(CellFields w, Resource r) {
        if (oldWorldHoldings <= 0 || !r.inFields()) return w.now();
        List<Deposit> out = new ArrayList<>();
        for (Deposit d : w.legacy()) if (onOldWorld(grid.owner(d.x(), d.y()))) out.add(d);
        for (Deposit d : w.now()) if (!onOldWorld(grid.owner(d.x(), d.y()))) out.add(d);
        return out;
    }

    /** The world's part of a cell's fields of a resource: its fields, and the old world's where they were asked for (null where not). */
    record CellFields(List<Deposit> now, List<Deposit> legacy) { }

    /** ...read from the world, which reads the Earth's data: on any thread, for it asks nothing of a city. `old` for the old world's too. */
    static CellFields worldFields(World world, int cell, Resource r, boolean old) {
        return new CellFields(fields(world, cell, r), old && r.inFields() ? legacyFields(world, cell, r) : null);
    }

    /* =====================================================================
       THE GROUND AN OFFER HOLDS: EXACT AT EVERY SIZE (spec-grid star 8)

       The orchestrator's decision (2026-10-07): the books stay exact at
       every size, never estimated from samples. An offer's ground is every
       plot of its rectangle no holding owns, counted by its class
       (World.tileTerrain(), as the map and the centre are counted). Three
       things keep that affordable without giving up a plot: a tile the city
       owns wholly is passed over (LandGrid.cover() at level 5); a tile it
       owns none of and the rectangle holds whole is counted once a world
       and kept (TILE_COUNTS_KEPT); and a rectangle of PARALLEL_TILES tiles or
       more is counted over the machine's cores, a sum of whole numbers,
       which is the same in any order - so a listing is the same on every
       machine and every run. The rest - a tile the city owns part of, or the
       rectangle's edge through a tile - is read plot by plot.
       ===================================================================== */

    /** Tiles' counts kept, by world and tile: 65,536 (a few megabytes) - the whole tiles an offer's count reads, which the next city on the same world's ground, or the same city drawn again, reads again. */
    static final int TILE_COUNTS_KEPT = 65_536;

    /** A rectangle of this many tiles or more is counted over the machine's cores: 2,048 (about an eighth of a second's reading on one core). */
    static final int PARALLEL_TILES = 2_048;

    /** Low-priority ground counts use two workers, preserving room for FX and the month (WN5d). */
    static final int QUOTE_COUNT_WORKERS = 2;

    private static final java.util.concurrent.ForkJoinPool QUOTE_COUNTS = new java.util.concurrent.ForkJoinPool(
            QUOTE_COUNT_WORKERS, pool -> {
                java.util.concurrent.ForkJoinWorkerThread t = java.util.concurrent.ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(pool);
                t.setName("land-quote-count-" + t.threadId());
                t.setPriority(Thread.MIN_PRIORITY);
                return t;
            }, null, false);

    /** A superseded background measurement stops between tiles or seller rows. */
    static void checkInterrupted() {
        if (Thread.currentThread().isInterrupted()) throw new java.util.concurrent.CancellationException();
    }

    private record TileKey(World.Key world, long tx, long ty) {
        /** Every tile of a block on a hash of its own (a record's, 31 times one and the other, gives eight of a block's the same). */
        @Override public int hashCode() { return world.hashCode() ^ (int) World.mix(tx << 32 ^ ty); }
    }

    private static final EarthMemory<TileKey, long[]> TILE_COUNTS = new EarthMemory<>(1024, TILE_COUNTS_KEPT);

    /**
     * How wide a count of plots is (ET1): World.CLASSES plots by class, then RELIEF_AREAS more - the dry plots by
     * relief (World.dry() classes, FLAT to VERY_STEEP) and the shallow sea's (SHALLOW), counted in the same pass.
     */
    static final int WIDE = World.CLASSES + RELIEF_AREAS;

    /**
     * Counts one plot: its class into `cls`, then - on dry ground - its relief into relief[from + relief], or - on
     * the shallow sea - into relief[from + RELIEF_SHALLOW]. `r` is the tile's relief beside its cover `t`; a wide
     * count (WIDE) is its own relief array, from World.CLASSES. The one rule every counting of the books reads by.
     */
    static void tally(byte[] t, byte[] r, int at, long[] cls, long[] relief, int from) {
        byte c = t[at];
        cls[c]++;
        if (World.dry(c)) relief[from + r[at]]++;
        else if (c == World.SHALLOW) relief[from + RELIEF_SHALLOW]++;
    }

    /** A whole tile's plots by World's classes, and its dry ground by relief and shallow sea after them (WIDE), kept. */
    static long[] tileCounts(World world, long tx, long ty) {
        TileKey key = new TileKey(world.key(), tx, ty);
        long[] got = TILE_COUNTS.get(key);
        if (got != null) return got;
        byte[] t = new byte[World.TILE * World.TILE];
        byte[] r = new byte[World.TILE * World.TILE];
        world.tileTerrain(tx, ty, t);
        world.tileRelief(tx, ty, r);
        long[] c = new long[WIDE];
        for (int at = 0; at < t.length; at++) tally(t, r, at, c, c, World.CLASSES);
        TILE_COUNTS.put(key, c);
        return c;
    }

    /** The five areas, in square kilometres, of the plots of [x0, x1) x [y0, y1) no holding owns, each counted by its class. */
    public double[] groundOf(long x0, long y0, long x1, long y1) {
        return LandDrawing.km2Of(unownedClasses(x0, y0, x1, y1));
    }

    /** What a rectangle's unowned plots hold: the five areas (groundOf()) and the dry ground by relief with the shallow sea (RELIEF_FLAT to RELIEF_SHALLOW), in square kilometres, counted plot by plot in one pass. */
    public record Ground(double[] km2, double[] relief) { }

    /** The five areas and the relief of the plots of [x0, x1) x [y0, y1) no holding owns (ET1, spec-earth2-terrain 3.3): groundOf() and what it splits, from the same plots. */
    public Ground groundWithRelief(long x0, long y0, long x1, long y1) {
        long[] wide = unownedCounts(x0, y0, x1, y1);
        return new Ground(LandDrawing.km2Of(Arrays.copyOf(wide, World.CLASSES)), reliefKm2(wide, World.CLASSES));
    }

    /** A count's relief plots from index `from` on (RELIEF_AREAS of them), in square kilometres. */
    static double[] reliefKm2(long[] counts, int from) {
        double[] km2 = new double[RELIEF_AREAS];
        for (int i = 0; i < RELIEF_AREAS; i++) km2[i] = counts[from + i] * World.KM2_PER_PLOT;
        return km2;
    }

    /** ...as plots by World's classes (GRASS, FOREST, FRESH, SALT, SAND, and on Earth since 0.7.127 ICE and DESERT and since ET1 SHALLOW), World.CLASSES of them. */
    long[] unownedClasses(long x0, long y0, long x1, long y1) {
        return Arrays.copyOf(unownedCounts(x0, y0, x1, y1), World.CLASSES);
    }

    /** ...and the same count with the dry ground's relief and the shallow sea after the classes (WIDE of them, ET1). */
    long[] unownedCounts(long x0, long y0, long x1, long y1) {
        checkInterrupted();
        long[] cls = new long[WIDE];
        x0 = Math.max(0, x0);
        y0 = Math.max(0, y0);
        x1 = Math.min(World.SIDE, x1);
        y1 = Math.min(World.SIDE, y1);
        if (x0 >= x1 || y0 >= y1) return cls;
        World world = World.of(key);
        world.seaTheta();                          // built on this thread before any other reads it
        long tx0 = Math.floorDiv(x0, World.TILE), tx1 = Math.floorDiv(x1 - 1, World.TILE);
        long ty0 = Math.floorDiv(y0, World.TILE), ty1 = Math.floorDiv(y1 - 1, World.TILE);
        long rows = ty1 - ty0 + 1, tiles = rows * (tx1 - tx0 + 1);
        final long fx0 = x0, fy0 = y0, fx1 = x1, fy1 = y1;
        if (tiles >= PARALLEL_TILES) {
            long[][] byRow = new long[(int) rows][];
            java.util.concurrent.atomic.AtomicBoolean stopped = new java.util.concurrent.atomic.AtomicBoolean();
            Runnable count = () -> java.util.stream.IntStream.range(0, (int) rows).parallel()
                    .forEach(j -> byRow[j] = rowClasses(world, ty0 + j, tx0, tx1, fx0, fy0, fx1, fy1, stopped));
            if (Thread.currentThread().getPriority() < Thread.NORM_PRIORITY) {
                java.util.concurrent.ForkJoinTask<?> task = QUOTE_COUNTS.submit(count);
                try { task.get(); }
                catch (InterruptedException e) {
                    stopped.set(true);
                    task.cancel(false);
                    Thread.currentThread().interrupt();
                    throw new java.util.concurrent.CancellationException();
                } catch (java.util.concurrent.ExecutionException e) {
                    throw new IllegalStateException("The ground count failed", e.getCause());
                }
            } else count.run();
            for (long[] r : byRow) for (int c = 0; c < WIDE; c++) cls[c] += r[c];
        } else {
            for (long ty = ty0; ty <= ty1; ty++) {
                long[] r = rowClasses(world, ty, tx0, tx1, x0, y0, x1, y1, null);
                for (int c = 0; c < WIDE; c++) cls[c] += r[c];
            }
        }
        return cls;
    }

    /** One row of tiles' unowned plots of the rectangle, by class and by relief (WIDE). */
    private long[] rowClasses(World world, long ty, long tx0, long tx1, long x0, long y0, long x1, long y1,
                              java.util.concurrent.atomic.AtomicBoolean stopped) {
        long[] cls = new long[WIDE];
        byte[] t = null, rel = null;
        boolean[] owned = null;
        int n = World.TILE;
        for (long tx = tx0; tx <= tx1; tx++) {
            checkInterrupted();
            if (stopped != null && stopped.get()) throw new java.util.concurrent.CancellationException();
            int cov = grid.cover(5, tx, ty);
            if (cov == LandGrid.ALL) continue;
            long px0 = tx * n, py0 = ty * n;
            boolean whole = px0 >= x0 && py0 >= y0 && px0 + n <= x1 && py0 + n <= y1;
            if (whole && cov == LandGrid.NONE) {
                long[] c = tileCounts(world, tx, ty);
                for (int k = 0; k < WIDE; k++) cls[k] += c[k];
                continue;
            }
            if (t == null) {
                t = new byte[n * n];
                rel = new byte[n * n];
                owned = new boolean[n * n];
            }
            world.tileTerrain(tx, ty, t);
            world.tileRelief(tx, ty, rel);
            if (cov == LandGrid.SOME) grid.tileFlags(tx, ty, owned);
            else Arrays.fill(owned, false);
            int i0 = (int) (Math.max(x0, px0) - px0), i1 = (int) (Math.min(x1, px0 + n) - px0);
            int j0 = (int) (Math.max(y0, py0) - py0), j1 = (int) (Math.min(y1, py0 + n) - py0);
            for (int j = j0; j < j1; j++) {
                for (int i = i0; i < i1; i++) {
                    int at = j * n + i;
                    if (!owned[at]) tally(t, rel, at, cls, cls, World.CLASSES);
                }
            }
        }
        return cls;
    }

    /* =====================================================================
       SAVE AND RESTORE (DataSave's landCentre, landCentreRects, landHoldings,
       landPartFields and landConverted; SAVE_FORMAT 32; since ET1 landCentreRelief and
       landHoldingsRelief beside them, and landOffersRelief the market's)
       ===================================================================== */

    /** The centre's record: its five areas, its sites and amounts, the legacy field's plot and sites, and the site's plot - CENTRE_FIELDS doubles. */
    public double[] centreState() {
        double[] s = new double[CENTRE_FIELDS];
        int i = 0;
        for (int a = 0; a < AREAS; a++) s[i++] = centreKm2[a];
        for (int k = 0; k < KINDS; k++) s[i++] = centreSites[k];
        for (int k = 0; k < KINDS; k++) s[i++] = centreAmounts[k];
        s[i++] = legacyX;
        s[i++] = legacyY;
        s[i++] = legacySites;
        s[i++] = siteX;
        s[i] = siteY;
        return s;
    }

    /** How wide the centre's record is: 24 (spec-grid 3, M3; 25 with a half-side before, format 31). */
    public static final int CENTRE_FIELDS = AREAS + 2 * KINDS + 3 + 2;

    /** How wide a centre rectangle's record is: x0, y0, x1, y1 - its plots, half-open. */
    public static final int RECT_FIELDS = 4;

    /** The centre's blocks, a record each: {x0, y0, x1, y1}. */
    public double[][] centreRectsState() {
        double[][] rows = new double[centreRects.size()][];
        for (int i = 0; i < rows.length; i++) {
            LandGrid.Fill f = centreRects.get(i);
            rows[i] = new double[] { f.x0(), f.y0(), f.x1(), f.y1() };
        }
        return rows;
    }

    /** The purchases, one record each in the order they were made (LandParcel.purchaseRow(), 31 wide). */
    public double[][] holdingsState() {
        double[][] rows = new double[purchases.size()][];
        for (int i = 0; i < rows.length; i++) {
            Purchase p = purchases.get(i);
            rows[i] = p.offer().purchaseRow(p.month(), p.paidLocal());
        }
        return rows;
    }

    /**
     * The centre's dry ground by relief and its shallow sea (ET1, spec-earth2-terrain 3.3), RELIEF_AREAS km2 in
     * the order RELIEF_FLAT to RELIEF_SHALLOW: DataSave's landCentreRelief, a key of its own beside landCentre
     * (a wider landCentre would refuse every save, and a save without it reads all flat).
     */
    public double[] centreReliefState() { return centreRelief.clone(); }

    /** The purchases' relief, a record each in the order they were made (LandParcel.reliefRow(), RELIEF_AREAS wide): landHoldingsRelief, parallel to holdingsState(). */
    public double[][] holdingsReliefState() {
        double[][] rows = new double[purchases.size()][];
        for (int i = 0; i < rows.length; i++) rows[i] = purchases.get(i).offer().reliefRow();
        return rows;
    }

    /** The fields held in part, a record each: {kind, cell, index, then each owned site's index}. */
    public double[][] partFieldsState() {
        double[][] rows = new double[parts.size()][];
        for (int i = 0; i < rows.length; i++) {
            PartField p = parts.get(i);
            double[] r = new double[3 + p.owned().length];
            r[0] = p.kind().ordinal();
            r[1] = p.cell();
            r[2] = p.index();
            for (int k = 0; k < p.owned().length; k++) r[3 + k] = p.owned()[k];
            rows[i] = r;
        }
        return rows;
    }

    /** A converted city's purchase history (convertedHistory()), or null. */
    public double[][] convertedState() { return convertedHistory(); }

    /**
     * A city's land as saved (format 32): its centre's record (CENTRE_FIELDS
     * wide), its blocks, its holdings, its part fields and its history. The
     * grid is replayed from the rectangles - the centre's, then each
     * purchase's - and nothing is counted again: the books are as saved.
     * Null when the centre's record is missing or the wrong width; a record
     * of another width elsewhere is passed over.
     */
    public static CityLand restore(long seed, double[] centre, double[][] rects, double[][] holdings, double[][] partRows,
                                   double[][] history) {
        return restore(World.Key.generated(seed), centre, rects, holdings, partRows, history);
    }

    /** Whether the saved centre has the shape restore() can read (HA1). */
    static boolean hasSavedCentre(double[] centre) {
        return centre != null && centre.length == CENTRE_FIELDS;
    }

    /** ...on the world a key names (0.7.115): since 0.7.121 an Earth city's, its save's kind, spot and data (Founding.getWorldKey()). Its ground by relief reads all flat (restore() with no relief rows). */
    public static CityLand restore(World.Key key, double[] centre, double[][] rects, double[][] holdings, double[][] partRows,
                                   double[][] history) {
        return restore(key, centre, rects, holdings, partRows, history, null, null);
    }

    /**
     * ...with the ground by relief a save kept beside them (ET1, spec-earth2-terrain 3.3; DataSave's landCentreRelief
     * and landHoldingsRelief): the centre's RELIEF_AREAS figures, and a row of them for each row of `holdings`, by its
     * place in it. A key a save has not (null), or a row of the wrong width or not a figure, reads as ground
     * all flat - its dry ground flat, no shallow sea: what every generated city is, and an older save's.
     */
    public static CityLand restore(World.Key key, double[] centre, double[][] rects, double[][] holdings, double[][] partRows,
                                   double[][] history, double[] centreRelief, double[][] holdingsRelief) {
        if (!hasSavedCentre(centre)) return null;
        CityLand land = new CityLand(key, (long) centre[CENTRE_FIELDS - 2], (long) centre[CENTRE_FIELDS - 1]);
        int i = 0;
        for (int a = 0; a < AREAS; a++) land.centreKm2[a] = centre[i++];
        for (int k = 0; k < KINDS; k++) land.centreSites[k] = (int) centre[i++];
        for (int k = 0; k < KINDS; k++) land.centreAmounts[k] = centre[i++];
        land.legacyX = (long) centre[i++];
        land.legacyY = (long) centre[i++];
        land.legacySites = (int) centre[i];
        double[] kept = LandParcel.keptRelief(centreRelief);
        System.arraycopy(kept != null ? kept : LandParcel.flatRelief(land.centreKm2[DRY]), 0, land.centreRelief, 0, RELIEF_AREAS);
        if (rects != null) {
            for (double[] r : rects) {
                if (r == null || r.length != RECT_FIELDS) continue;
                LandGrid.Fill f = new LandGrid.Fill((long) r[0], (long) r[1], (long) r[2], (long) r[3], CENTRE);
                land.centreRects.add(f);
                land.centreEdits++;
                land.grid.fill(f.x0(), f.y0(), f.x1(), f.y1(), CENTRE);
            }
        }
        if (holdings != null) {
            for (int h = 0; h < holdings.length; h++) {
                double[] row = holdings[h];
                LandParcel offer = LandParcel.fromPurchaseRow(row, holdingsRelief != null && h < holdingsRelief.length ? holdingsRelief[h] : null);
                if (offer == null) continue;
                land.grid.fill(offer.getX0(), offer.getY0(), offer.getX1(), offer.getY1(), land.purchases.size() + 1);
                land.purchases.add(new Purchase(offer, LandParcel.purchaseMonth(row), LandParcel.purchasePaid(row)));
            }
        }
        if (partRows != null) {
            for (double[] r : partRows) {
                if (r == null || r.length < 3 || r[0] < 0 || r[0] >= KINDS) continue;
                int[] owned = new int[r.length - 3];
                for (int k = 0; k < owned.length; k++) owned[k] = (int) r[3 + k];
                land.addPart(new PartField(Resource.values()[(int) r[0]], (int) r[1], (int) r[2], owned));
            }
        }
        land.converted = history == null ? null : deepCopy(history);
        land.recount();
        return land;
    }

    /** A copy, field for field: restore() of its own records and its old world's holdings - what the map's draft is drawn on (Game.MapDraft). */
    public CityLand copy() {
        CityLand c = restore(key, centreState(), centreRectsState(), holdingsState(), partFieldsState(), convertedState(),
                centreReliefState(), holdingsReliefState());
        if (c != null) c.setOldWorldHoldings(oldWorldHoldings);
        return c;
    }

    /** Whether two cities' land is the same, field for field. */
    public boolean same(CityLand o) {
        return o != null && key.equals(o.key) && siteX == o.siteX && siteY == o.siteY && oldWorldHoldings == o.oldWorldHoldings
                && Arrays.equals(centreState(), o.centreState()) && Arrays.deepEquals(centreRectsState(), o.centreRectsState())
                && Arrays.deepEquals(holdingsState(), o.holdingsState()) && Arrays.deepEquals(partFieldsState(), o.partFieldsState())
                && Arrays.equals(centreRelief, o.centreRelief) && Arrays.deepEquals(holdingsReliefState(), o.holdingsReliefState())
                && Arrays.deepEquals(convertedState(), o.convertedState()) && grid.sameAs(o.grid);
    }

    private static double[][] deepCopy(double[][] rows) {
        double[][] out = new double[rows.length][];
        for (int i = 0; i < rows.length; i++) out[i] = rows[i] == null ? null : rows[i].clone();
        return out;
    }
}
