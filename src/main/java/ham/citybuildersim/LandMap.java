package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * The city's land as the map view sees it: the outlines it draws - the centre's blocks, the city's edge as runs along block lines, an offer's rectangle - what lies under a plot (its ground, whose it is, the fields there), the box the land office opens on, and the hover card's words; pure, so MapCheck holds the hit-testing.
 *
 * WHY THIS EXISTS (0.7.61, batch J4; the project's spec-land.md 2.6 and
 * 2.8). The land office's map is how a player now chooses ground: a click
 * on a side selects it, a click on an offer selects that offer, a hover
 * names what is under the pointer. Each of those is a question about the
 * land - which side and place a point lies in, whose it is - that CityLand
 * already answers for the model; this class asks it the view's way and keeps
 * the answers out of the toolkit, so a harness can check that the map and
 * the model agree on every plot.
 *
 * ON THE BLOCK GRID SINCE 0.7.67 (batch M3; the project's spec-grid.md 2.4).
 * A plot's holding is the grid's owner (CityLand.holdingOf()); an offer is a
 * rectangle, so pick() is the owner and then 24 rectangle tests; the city's
 * edge is the horizontal and vertical runs where owned ground meets unowned,
 * read from the grid's leaves (outline()). Since 0.7.69 (batch M5) it also
 * says which of an offer's rectangle is the city's own ground (ownedIn()),
 * so the map hatches only what is on offer, and where on the offer its
 * number stands (labelBlock()). Until 0.7.66 the land was a centre and
 * forty lanes of wedges, and these were radii and bands.
 *
 * THE PLAYER'S GROUND SINCE BL1 (2026-10-26; docs/queue/BL1-notes.md 1).
 * An offer is drawn as the ground it is - its free ground's own edge on the
 * block grid, in the city's edge's run shape (freeOutline()) - and the player
 * picks whole blocks of the city's grid, not only the office's twenty-four
 * rectangles: Picks holds them (a block joins the city through its owned
 * ground or the ground picked, pickable()), cuts them into rectangles
 * (rectangles()) for the office to draft and price as an offer of them
 * (LandMarket.draft()), and outlines them as one shape (outline() of a block
 * set); an offer whose whole free ground is picked is the offer.
 *
 * COORDINATES: the world's plots. A plot x covers x to x + 1, so a rectangle
 * [x0, x1) is drawn from x0 to x1 and the outlines lie on plot edges.
 */
public final class LandMap {

    private LandMap() { }

    /** Whose a plot is: nobody's, the centre's, a purchase's, or an offer's. */
    public static final int OUTSIDE = 0, CENTRE = 1, BOUGHT = 2, OFFER = 3;

    /** What lies under a plot: its ground (a World class), whose it is, its side and place, the purchase (from 0, in the order bought) or the offer. */
    public record Pick(long x, long y, byte ground, int owner, int side, int place, int purchase, LandParcel offer) { }

    /** The plot (x, y) on this land, against these offers: its holding on the grid, else the offer whose rectangle holds it. */
    public static Pick pick(CityLand land, LandMarket market, long x, long y) {
        return pick(land, market, x, y, World.of(land.key()).terrainAt(x, y));
    }

    /** Ownership from the city's records alone, with ground already read by the map's worker (MWT2). */
    public static Pick pick(CityLand land, LandMarket market, long x, long y, byte ground) {
        int sp = sidePlaceOf(land, x, y), side = sp / GridOffers.PLACES, place = sp % GridOffers.PLACES;
        int h = land.holdingOf(x, y);
        if (h == CityLand.CENTRE) return new Pick(x, y, ground, CENTRE, side, place, -1, null);
        if (h > CityLand.CENTRE) {
            LandParcel o = land.purchases().get(h - 1).offer();
            return new Pick(x, y, ground, BOUGHT, o.getSide(), o.getPlace(), h - 1, o);
        }
        if (market != null) {
            for (LandParcel o : market.getListing()) {
                if (o.contains(x, y)) return new Pick(x, y, ground, OFFER, o.getSide(), o.getPlace(), -1, o);
            }
        }
        return new Pick(x, y, ground, OUTSIDE, side, place, -1, null);
    }

    /** The side and place a plot lies in, seen from the site: side x GridOffers.PLACES + place (GridOffers.sidePlace()). */
    public static int sidePlaceOf(CityLand land, long x, long y) {
        return GridOffers.sidePlace(x - land.siteX(), y - land.siteY());
    }

    /* ----------------------------- the outlines ----------------------------- */

    /** An offer's rectangle as its four corners in plots, x then y: north-west, north-east, south-east, south-west. */
    public static double[] rect(LandParcel o) {
        return new double[] { o.getX0(), o.getY0(), o.getX1(), o.getY0(), o.getX1(), o.getY1(), o.getX0(), o.getY1() };
    }

    /** The centre's box: {x0, y0, x1, y1} in plots, the extent of its blocks. */
    public static double[] centre(CityLand land) {
        double x0 = Double.MAX_VALUE, y0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
        for (LandGrid.Fill f : land.centreRects()) {
            x0 = Math.min(x0, f.x0());
            y0 = Math.min(y0, f.y0());
            x1 = Math.max(x1, f.x1());
            y1 = Math.max(y1, f.y1());
        }
        if (x0 > x1) return new double[] { land.siteX(), land.siteY(), land.siteX() + 1, land.siteY() + 1 };
        return new double[] { x0, y0, x1, y1 };
    }

    /** The four edges a run of the outline lies on, by the side of the city's ground it bounds: its north edge, east, south and west. */
    static final int NORTH_EDGE = 0, EAST_EDGE = 1, SOUTH_EDGE = 2, WEST_EDGE = 3;

    /**
     * The city's edge (spec-grid 2.4): every run along plot edges with owned
     * ground on one side and none on the other, from the grid's leaves - each
     * FULL leaf's four edges, the unowned stretches beyond them - joined
     * where they meet end to end on one line, so a run is the whole straight
     * stretch of edge it lies on (0.7.69, batch M5: one per leaf's side
     * until then). As {x0s, y0s, x1s, y1s}, each run horizontal or vertical,
     * in plots, and running with the city's ground on its right: east along
     * a north edge, south down an east one, west along a south one, north up
     * a west one (clockwise, y south) - MapFrame.runOnScreen() draws it on
     * the pixels just inside that ground, crisp.
     */
    public static double[][] outline(CityLand land) {
        LandGrid g = land.grid();
        List<long[]> raw = new ArrayList<>();
        g.leaves((level, x, y, h) -> {
            long b = 1L << level;
            edge(g, raw, NORTH_EDGE, x, y - 1, b, true, y);     // the row above
            edge(g, raw, SOUTH_EDGE, x, y + b, b, true, y + b); // the row below
            edge(g, raw, WEST_EDGE, x - 1, y, b, false, x);     // the column left
            edge(g, raw, EAST_EDGE, x + b, y, b, false, x + b); // the column right
        });
        return runsOf(raw);
    }

    /**
     * Stretches of edge as the outline's runs (BL1: the city's edge's, an offer's free ground's and the picked blocks'
     * are one shape, so MapFrame.runOnScreen() draws them alike): {edge, the line, from, to} each, joined where they
     * meet end to end on one line, as {x0s, y0s, x1s, y1s} - each run horizontal or vertical, in plots, with the
     * ground on its right (outline()).
     */
    private static double[][] runsOf(List<long[]> raw) {
        // {edge, line, from, to}: by edge, then line, then where it starts, so stretches that meet are neighbours.
        raw.sort((a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0]) : a[1] != b[1] ? Long.compare(a[1], b[1]) : Long.compare(a[2], b[2]));
        List<long[]> runs = new ArrayList<>();
        for (long[] r : raw) {
            long[] last = runs.isEmpty() ? null : runs.get(runs.size() - 1);
            if (last != null && last[0] == r[0] && last[1] == r[1] && last[3] == r[2]) last[3] = r[3];
            else runs.add(r.clone());
        }
        double[][] out = new double[4][runs.size()];
        for (int i = 0; i < runs.size(); i++) {
            long[] r = runs.get(i);
            long line = r[1], from = r[2], to = r[3];
            double[] run;
            switch ((int) r[0]) {
                case NORTH_EDGE: run = new double[] { from, line, to, line }; break;   // east
                case EAST_EDGE:  run = new double[] { line, from, line, to }; break;   // south
                case SOUTH_EDGE: run = new double[] { to, line, from, line }; break;   // west
                default:         run = new double[] { line, to, line, from }; break;   // north
            }
            for (int k = 0; k < 4; k++) out[k][i] = run[k];
        }
        return out;
    }

    /** The unowned stretches of a strip one plot thick and `n` long beside a leaf (a row at (x, y) along x, or a column along y), as {edge, the line `at`, from, to}. */
    private static void edge(LandGrid g, List<long[]> runs, int side, long x, long y, long n, boolean row, long at) {
        long un = row ? g.unowned(x, y, x + n, y + 1) : g.unowned(x, y, x + 1, y + n);
        if (un == 0) return;
        if (un == n) {
            runs.add(row ? new long[] { side, at, x, x + n } : new long[] { side, at, y, y + n });
            return;
        }
        long half = n / 2;
        if (row) {
            edge(g, runs, side, x, y, half, true, at);
            edge(g, runs, side, x + half, y, n - half, true, at);
        } else {
            edge(g, runs, side, x, y, half, false, at);
            edge(g, runs, side, x, y + half, n - half, false, at);
        }
    }

    /**
     * The city's own ground inside an offer's rectangle (0.7.69, batch M5):
     * a coarse offer takes in the finer steps beside it (spec-grid 2.1), so
     * its rectangle may cover ground the city owns, which is not on offer.
     * The grid's leaves there, clipped to the rectangle, as {x0, y0, x1, y1}
     * each in plots - they never overlap; none for most offers. The map
     * hatches the rectangle less these: exactly the offer's free plots.
     */
    public static List<double[]> ownedIn(CityLand land, LandParcel o) {
        return ownedIn(land, o.getX0(), o.getY0(), o.getX1(), o.getY1());
    }

    /** ...in any rectangle of plots [ox0, ox1) x [oy0, oy1) (BL1: the picked blocks' too, not only an offer's). */
    public static List<double[]> ownedIn(CityLand land, long ox0, long oy0, long ox1, long oy1) {
        List<double[]> out = new ArrayList<>();
        LandGrid g = land.grid();
        if (g.owned(ox0, oy0, ox1, oy1) == 0) return out;
        g.leaves((level, x, y, h) -> {
            long b = 1L << level;
            long x0 = Math.max(x, ox0), y0 = Math.max(y, oy0), x1 = Math.min(x + b, ox1), y1 = Math.min(y + b, oy1);
            if (x0 < x1 && y0 < y1) out.add(new double[] { x0, y0, x1, y1 });
        });
        return out;
    }

    /* ----------------------- the player's ground, as the map draws it (BL1) -----------------------
     *
     * Jerus (2026-10-26): "revamp how buy land works, cause currently those blocks are wierd and sometimes overlap with
     * land already bought like uiwise, on map view. perhaps more freedom on the exact selection?" (docs/queue/BL1-notes.md
     * 1.) An offer is drawn as the ground it is - its free ground's own edge on the block grid, the city's edge's run
     * shape (freeOutline()) - and the player picks blocks of the city's grid (Picks), drawn as one shape (outline()
     * of a block set) and bought as the rectangles they cut into (rectangles(), LandMarket.draft()).
     * -------------------------------------------------------------------------------------------------- */

    /** The block a plot lies in at `level` as a key (blockKey()), or -1 for a plot outside the world. */
    public static long blockAt(int level, long px, long py) {
        if (px < 0 || py < 0 || px >= World.SIDE || py >= World.SIDE) return -1;
        return blockKey(px >> level, py >> level);
    }

    /** ...at the city's own level now: the blocks its map and its offers are drawn on (LandGrid.level()). */
    public static long blockAt(CityLand land, long px, long py) {
        return blockAt(land.level(), px, py);
    }

    /** A block of the grid as one number: its column over its row, each from the world's north-west corner (both under 2^31: the world is 753,664 plots across and a block at least four). */
    public static long blockKey(long bx, long by) { return (bx << 32) | by; }

    /** A block key's column. */
    public static long blockX(long key) { return key >>> 32; }

    /** A block key's row. */
    public static long blockY(long key) { return key & 0xffffffffL; }

    /** A block's plots at `level`: {x0, y0, x1, y1}, half-open. */
    public static long[] blockRect(int level, long key) {
        long x0 = blockX(key) << level, y0 = blockY(key) << level, b = 1L << level;
        return new long[] { x0, y0, x0 + b, y0 + b };
    }

    /**
     * Picked blocks cut into rectangles of whole blocks, as plots {x0, y0, x1, y1} half-open, by row and then column
     * from the north-west: each row's runs of consecutive blocks, a run merged with the run under it when they span
     * the same columns - what LandMarket.draft() is handed. Together exactly the blocks, none twice.
     */
    public static List<long[]> rectangles(java.util.Set<Long> blocks, int level) {
        java.util.TreeMap<Long, java.util.TreeSet<Long>> rows = new java.util.TreeMap<>();
        for (long key : blocks) rows.computeIfAbsent(blockY(key), k -> new java.util.TreeSet<>()).add(blockX(key));
        List<long[]> done = new ArrayList<>();
        java.util.Map<Long, long[]> open = new java.util.HashMap<>();      // the previous row's runs by their first column: {bx0, bx1, by0, by1}
        long last = Long.MIN_VALUE;
        for (java.util.Map.Entry<Long, java.util.TreeSet<Long>> row : rows.entrySet()) {
            long by = row.getKey();
            if (by != last + 1) { done.addAll(open.values()); open.clear(); }
            java.util.Map<Long, long[]> next = new java.util.HashMap<>();
            long from = Long.MIN_VALUE, prev = Long.MIN_VALUE;
            for (long bx : row.getValue()) {
                if (from != Long.MIN_VALUE && bx != prev + 1) { run(open, next, from, prev, by); from = Long.MIN_VALUE; }
                if (from == Long.MIN_VALUE) from = bx;
                prev = bx;
            }
            if (from != Long.MIN_VALUE) run(open, next, from, prev, by);
            done.addAll(open.values());       // the runs the row did not carry on end above it
            open = next;
            last = by;
        }
        done.addAll(open.values());
        done.sort((a, b) -> a[2] != b[2] ? Long.compare(a[2], b[2]) : Long.compare(a[0], b[0]));
        List<long[]> out = new ArrayList<>(done.size());
        long b = 1L << level;
        for (long[] r : done) out.add(new long[] { r[0] * b, r[2] * b, (r[1] + 1) * b, (r[3] + 1) * b });
        return out;
    }

    /** One run of a row: carried on from the run above when that spans the same columns, else a new rectangle. */
    private static void run(java.util.Map<Long, long[]> open, java.util.Map<Long, long[]> next, long from, long to, long by) {
        long[] up = open.get(from);
        if (up != null && up[1] == to) {
            open.remove(from);
            up[3] = by;
            next.put(from, up);
        } else {
            next.put(from, new long[] { from, to, by, by });
        }
    }

    /**
     * The edge of some picked blocks as runs on the block grid, in the shape the city's edge has (outline()): every
     * run along a block line with a picked block on one side and none on the other, joined where they meet end to end
     * on one line - the picked ground on its right, east along its north edge - so MapFrame.runOnScreen() draws the
     * picked ground as it draws the city's.
     */
    public static double[][] outline(java.util.Set<Long> blocks, int level) {
        List<long[]> raw = new ArrayList<>();
        long b = 1L << level;
        for (long key : blocks) {
            long bx = blockX(key), by = blockY(key), x0 = bx * b, y0 = by * b;
            if (!blocks.contains(blockKey(bx, by - 1))) raw.add(new long[] { NORTH_EDGE, y0, x0, x0 + b });
            if (!blocks.contains(blockKey(bx, by + 1))) raw.add(new long[] { SOUTH_EDGE, y0 + b, x0, x0 + b });
            if (!blocks.contains(blockKey(bx - 1, by))) raw.add(new long[] { WEST_EDGE, x0, y0, y0 + b });
            if (!blocks.contains(blockKey(bx + 1, by))) raw.add(new long[] { EAST_EDGE, x0 + b, y0, y0 + b });
        }
        return runsOf(raw);
    }

    /**
     * An offer's free ground's own edge, as runs in the city's edge's shape (outline()): its rectangle less the
     * city's own ground in it (freeCells(): ownedIn() cut out), so the edge runs along the city where the city's
     * finer steps bite into the rectangle, and nowhere inside the city's ground. Its fill and its edge are one shape.
     */
    public static double[][] freeOutline(CityLand land, LandParcel o) {
        List<long[]> cells = new ArrayList<>();
        for (double[] c : freeCells(land, o)) cells.add(new long[] { (long) c[0], (long) c[1], (long) c[2], (long) c[3] });
        return outlineOf(cells);
    }

    /**
     * The picked blocks' own free ground as rectangles of plots {x0, y0, x1, y1} (BL1): each rectangle they are cut
     * into (rectangles()) less the city's own ground in it (freeCells()) - a block on the city's frontier is partly the
     * city's, and what is picked, drafted and bought is the rest, so what is tinted and edged is the rest. Together
     * exactly the plots of the blocks the city does not own, none twice.
     */
    public static List<double[]> freeCells(CityLand land, java.util.Set<Long> blocks, int level) {
        List<double[]> out = new ArrayList<>();
        for (long[] r : rectangles(blocks, level)) out.addAll(freeCells(land, r[0], r[1], r[2], r[3]));
        return out;
    }

    /** ...and that ground's edge as runs in the city's edge's shape (outline()): the picked ground drawn clear of the city's own as an offer's free ground is (freeOutline()), on the block grid and along the city's edge where a block is partly the city's. */
    public static double[][] freeOutline(CityLand land, java.util.Set<Long> blocks, int level) {
        List<long[]> cells = new ArrayList<>();
        for (double[] c : freeCells(land, blocks, level)) cells.add(new long[] { (long) c[0], (long) c[1], (long) c[2], (long) c[3] });
        return outlineOf(cells);
    }

    /**
     * The plots a box on the screen covers (BL1: a box takes ground, not offers): the plots under its corners - each
     * corner's plot as the plane's frame or the globe's camera reads it, as fractions of plots - as the half-open
     * rectangle {x0, y0, x1, y1} from the least corner's plot to the greatest's inclusive, so the plot under every
     * corner is in the box and a drag that ends inside a block takes that block.
     */
    public static long[] plotBox(double[] xs, double[] ys) {
        double x0 = Double.POSITIVE_INFINITY, y0 = x0, x1 = Double.NEGATIVE_INFINITY, y1 = x1;
        for (int i = 0; i < xs.length; i++) {
            x0 = Math.min(x0, xs[i]);
            x1 = Math.max(x1, xs[i]);
            y0 = Math.min(y0, ys[i]);
            y1 = Math.max(y1, ys[i]);
        }
        return new long[] { (long) Math.floor(x0), (long) Math.floor(y0), (long) Math.floor(x1) + 1, (long) Math.floor(y1) + 1 };
    }

    /** The box of plots {x0, y0, x1, y1} that holds all of some blocks at `level`, or null for none: where the card for a pick of blocks stands. */
    public static double[] blocksBounds(java.util.Set<Long> blocks, int level) {
        if (blocks.isEmpty()) return null;
        double[] b = { Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE };
        for (long key : blocks) {
            long[] r = blockRect(level, key);
            b[0] = Math.min(b[0], r[0]);
            b[1] = Math.min(b[1], r[1]);
            b[2] = Math.max(b[2], r[2]);
            b[3] = Math.max(b[3], r[3]);
        }
        return b;
    }

    /** How many whole blocks of `level` a draft's rectangle is: its plots over a block's (a draft is always whole blocks, LandMarket.draft()). */
    public static int draftBlocks(LandParcel d, int level) {
        return (int) (((d.getX1() - d.getX0()) >> level) * ((d.getY1() - d.getY0()) >> level));
    }

    /** What the card and the hover call the picked ground: "Your ground - 1 block", "Your ground - 12 blocks". */
    public static String groundTitle(int blocks) {
        return YOUR_GROUND + " - " + blocks + (blocks == 1 ? " block" : " blocks");
    }

    /** "Your ground", the picked ground's name on the card and the hover card. */
    public static final String YOUR_GROUND = "Your ground";

    /** The hover card's line over one block that may be picked (BL1). */
    public static final String ONE_BLOCK = YOUR_GROUND + ": one block";

    /** What the hover card says in place of a block's area and price while its quote is worked out away from the screen's thread (WN5b). */
    public static final String QUOTING = "Pricing the block…";

    /** The hover card's first line over a picked block (BL1): what is picked in all - "Your ground - 12 blocks picked", or with offers "3 offers and 12 blocks picked". */
    public static String pickedWords(int offers, int blocks) {
        if (offers == 0) return groundTitle(blocks) + " picked";
        return offers + (offers == 1 ? " offer" : " offers") + " and " + blocks + (blocks == 1 ? " block" : " blocks") + " picked";
    }

    /**
     * The card's title for the picks as the land office holds them, offers by their places and the drafts of the picked blocks
     * as one (BL1): "North 3" for one offer, "3 offers" for more (as before BL1), "Your ground - 12 blocks" for drafts alone
     * - `level` the city's block level, what a draft's blocks are counted at (draftBlocks()) - and an offers' title and
     * "your ground - 12 blocks" joined with "and" for both. "" for none.
     */
    public static String pickTitle(List<LandParcel> parcels, int level) {
        int offers = 0, blocks = 0;
        String only = "";
        for (LandParcel p : parcels) {
            if (p.getId() < 0) blocks += draftBlocks(p, level);
            else if (offers++ == 0) only = p.where();
        }
        String named = offers == 0 ? "" : offers == 1 ? only : offers + " offers";
        if (blocks == 0) return named;
        String ground = groundTitle(blocks);
        return offers == 0 ? ground : named + " and " + Character.toLowerCase(ground.charAt(0)) + ground.substring(1);
    }

    /** The edge of the free ground of several parcels - offers or drafts - as runs in the city's edge's shape (outline()), one shape where they touch: what a purchase outlines on the map until its receipt goes. */
    public static double[][] freeOutline(CityLand land, List<LandParcel> parcels) {
        List<long[]> cells = new ArrayList<>();
        for (LandParcel p : parcels) {
            for (double[] c : freeCells(land, p)) cells.add(new long[] { (long) c[0], (long) c[1], (long) c[2], (long) c[3] });
        }
        return outlineOf(cells);
    }

    /** The hover card's last line over ground the player may pick (BL1), in blue as CLICK_TO_BUY is: how to pick it and more. */
    public static final String CLICK_TO_PICK = "Click to pick it, drag to pick more";

    /** Ground as one line by kind, in the map card's words: "0.0864 km² · 0.0819 dry, 0.0045 fresh" - the whole in km² or m², its parts in the whole's unit, a kind with none left out (LandScreen.sizeWords()'s). */
    public static String kindWords(double km2, double dryKm2, double freshKm2, double seaKm2) {
        double whole = LandManager.sqFt(km2);
        StringBuilder w = new StringBuilder(area(km2) + " · " + LandManager.partFigure(LandManager.sqFt(dryKm2), whole) + " dry");
        if (freshKm2 > 0) w.append(", ").append(LandManager.partFigure(LandManager.sqFt(freshKm2), whole)).append(" fresh");
        if (seaKm2 > 0) w.append(", ").append(LandManager.partFigure(LandManager.sqFt(seaKm2), whole)).append(" sea");
        return w.toString();
    }

    /** The edge of the union of some rectangles of plots {x0, y0, x1, y1} as runs (outline()): the lines they cut on, the cells between them told covered or not. */
    private static double[][] outlineOf(List<long[]> rects) {
        java.util.TreeSet<Long> xs = new java.util.TreeSet<>(), ys = new java.util.TreeSet<>();
        for (long[] r : rects) { xs.add(r[0]); xs.add(r[2]); ys.add(r[1]); ys.add(r[3]); }
        long[] cx = xs.stream().mapToLong(Long::longValue).toArray(), cy = ys.stream().mapToLong(Long::longValue).toArray();
        boolean[][] in = new boolean[Math.max(0, cx.length - 1)][Math.max(0, cy.length - 1)];
        for (long[] r : rects) {
            int i0 = java.util.Arrays.binarySearch(cx, r[0]), i1 = java.util.Arrays.binarySearch(cx, r[2]);
            int j0 = java.util.Arrays.binarySearch(cy, r[1]), j1 = java.util.Arrays.binarySearch(cy, r[3]);
            for (int i = i0; i < i1; i++) for (int j = j0; j < j1; j++) in[i][j] = true;
        }
        List<long[]> raw = new ArrayList<>();
        for (int i = 0; i < in.length; i++) {
            for (int j = 0; j < in[i].length; j++) {
                if (!in[i][j]) continue;
                if (j == 0 || !in[i][j - 1]) raw.add(new long[] { NORTH_EDGE, cy[j], cx[i], cx[i + 1] });
                if (j == in[i].length - 1 || !in[i][j + 1]) raw.add(new long[] { SOUTH_EDGE, cy[j + 1], cx[i], cx[i + 1] });
                if (i == 0 || !in[i - 1][j]) raw.add(new long[] { WEST_EDGE, cx[i], cy[j], cy[j + 1] });
                if (i == in.length - 1 || !in[i + 1][j]) raw.add(new long[] { EAST_EDGE, cx[i + 1], cy[j], cy[j + 1] });
            }
        }
        return runsOf(raw);
    }

    /* ----------------------- the ground no port links (ET5) ----------------------- */

    /** A landmass the city owns and has not linked, as the map labels it: its id, the middle of its owned tiles in plots (x, y) and how many owned dry plots it holds. */
    public record Chip(int id, double x, double y, long plots) { }

    /** What unlinkedRuns() and unlinkedChips() are worked out from: the land (weakly), the linked set's version, the land's stamp and the world; one answer kept. */
    private static final class UnlinkedKept {
        final java.lang.ref.WeakReference<CityLand> land;
        final int version;
        final long landStamp;
        final World.Key world;
        final List<long[]> runs;
        final List<Chip> chips;

        UnlinkedKept(CityLand land, int version, long landStamp, World.Key world, List<long[]> runs, List<Chip> chips) {
            this.land = new java.lang.ref.WeakReference<>(land);
            this.version = version;
            this.landStamp = landStamp;
            this.world = world;
            this.runs = runs;
            this.chips = chips;
        }
    }

    private static UnlinkedKept unlinkedKept;

    /**
     * The owned dry ground on landmasses the city has not linked (ET5), as row runs: {y, x0, x1, landmass id} with x1 exclusive, in
     * plots, by row and then by column, a run ending where the landmass or the city's ground does. What the view hatches: the
     * plots the map draws as owned and the island rule leaves no room on. Empty for a city on one landmass and for a world with no
     * landmasses; kept against the linked set (Landmasses.version()) and the land's stamp, so the view may ask it every frame.
     */
    public static List<long[]> unlinkedRuns(Landmasses lm, World world, CityLand land) {
        return unlinked(lm, world, land).runs;
    }

    /** ...and one chip for each such landmass, in the order its id ascends: the mean of the tiles holding its owned dry plots (their middles), and the count of those plots. Where the view writes its name. */
    public static List<Chip> unlinkedChips(Landmasses lm, World world, CityLand land) {
        return unlinked(lm, world, land).chips;
    }

    private static final UnlinkedKept NO_UNLINKED = new UnlinkedKept(null, 0, 0, null, List.of(), List.of());

    private static synchronized UnlinkedKept unlinked(Landmasses lm, World world, CityLand land) {
        if (lm == null || world == null || land == null || !lm.anyUnlinked() || !world.hasLandmasses()) return NO_UNLINKED;
        long stamp = land.stamp(land.purchases().size());
        UnlinkedKept k = unlinkedKept;
        if (k != null && k.land.get() == land && k.version == lm.version() && k.landStamp == stamp && k.world.equals(world.key())) return k;
        java.util.Set<Integer> bad = new java.util.TreeSet<>(lm.unlinkedIds());
        Islands read = unlinkedOn(world, land, bad);
        UnlinkedKept made = new UnlinkedKept(land, lm.version(), stamp, world.key(), read.runs(), read.chips());
        unlinkedKept = made;
        return made;
    }

    /** Complete hatch geometry, read on a private world and copied land without the shared cache's monitor (MWT2). */
    public record Islands(List<long[]> runs, List<Chip> chips) { }

    static Islands unlinkedOn(World world, CityLand land, java.util.Set<Integer> bad) {
        if (bad.isEmpty() || !world.hasLandmasses()) return new Islands(List.of(), List.of());
        java.util.TreeSet<Long> tiles = new java.util.TreeSet<>();
        land.grid().leaves((level, x, y, holding) -> {
            long size = 1L << level;
            for (long ty = Math.floorDiv(y, World.TILE); ty <= Math.floorDiv(y + size - 1, World.TILE); ty++) {
                for (long tx = Math.floorDiv(x, World.TILE); tx <= Math.floorDiv(x + size - 1, World.TILE); tx++) tiles.add((tx << 32) ^ (ty & 0xffffffffL));
            }
        });
        int n = World.TILE * World.TILE;
        byte[] cover = new byte[n];
        int[] ids = new int[n];
        boolean[] own = new boolean[n];
        List<long[]> pieces = new ArrayList<>();
        java.util.TreeMap<Integer, long[]> plots = new java.util.TreeMap<>();
        for (long key : tiles) {
            long tx = key >> 32, ty = (int) key;
            boolean near = false;
            for (int id : world.idsNear(tx, ty)) if (bad.contains(id)) { near = true; break; }
            if (!near) continue;
            world.tileTerrain(tx, ty, cover);
            world.tileLandmass(tx, ty, ids);
            land.grid().tileFlags(tx, ty, own);
            for (int iy = 0; iy < World.TILE; iy++) {
                int ix = 0;
                while (ix < World.TILE) {
                    int i = iy * World.TILE + ix;
                    if (!own[i] || !World.dry(cover[i]) || !bad.contains(ids[i])) { ix++; continue; }
                    int id = ids[i], e = ix + 1;
                    while (e < World.TILE) {
                        int j = iy * World.TILE + e;
                        if (!own[j] || !World.dry(cover[j]) || ids[j] != id) break;
                        e++;
                    }
                    pieces.add(new long[] { ty * World.TILE + iy, tx * World.TILE + ix, tx * World.TILE + e, id });
                    plots.computeIfAbsent(id, v -> new long[1])[0] += e - ix;
                    ix = e;
                }
            }
        }
        pieces.sort((a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0]) : a[1] != b[1] ? Long.compare(a[1], b[1]) : Long.compare(a[3], b[3]));
        List<long[]> runs = new ArrayList<>();
        for (long[] p : pieces) {
            long[] last = runs.isEmpty() ? null : runs.get(runs.size() - 1);
            if (last != null && last[0] == p[0] && last[2] == p[1] && last[3] == p[3]) last[2] = p[2];
            else runs.add(p.clone());
        }
        // The chip of a landmass: the mean of the middles of the tiles that hold some of its owned dry plots.
        java.util.Map<Integer, java.util.Set<Long>> held = new java.util.TreeMap<>();
        for (long[] p : pieces) {
            for (long tx = Math.floorDiv(p[1], World.TILE); tx <= Math.floorDiv(p[2] - 1, World.TILE); tx++) {
                held.computeIfAbsent((int) p[3], v -> new java.util.TreeSet<>()).add((tx << 32) ^ (Math.floorDiv(p[0], World.TILE) & 0xffffffffL));
            }
        }
        List<Chip> chips = new ArrayList<>();
        for (java.util.Map.Entry<Integer, java.util.Set<Long>> e : held.entrySet()) {
            double x = 0, y = 0;
            for (long t : e.getValue()) {
                x += ((t >> 32) + 0.5) * World.TILE;
                y += ((int) t + 0.5) * World.TILE;
            }
            int count = e.getValue().size();
            chips.add(new Chip(e.getKey(), x / count, y / count, plots.get(e.getKey())[0]));
        }
        return new Islands(java.util.Collections.unmodifiableList(runs), java.util.Collections.unmodifiableList(chips));
    }

    /** What the map writes on an offer: its number, one to each place across the city (LandParcel.number(), LM1), as its row in the land office and its name read it. */
    public static String placeLabel(LandParcel o) {
        return String.valueOf(o.number());
    }

    /**
     * Where the map writes it (0.7.69): the offer's whole rectangle when it
     * is all free; else - a coarse rectangle takes in the finer steps of the
     * city's own ground beside it - the block of it with the most free
     * ground, the farthest from the site on a tie, and while that holds some
     * of the city's ground the freest of its quarters, and so down, as long
     * as a quarter is still `leastPlots` across (what holds a number at the
     * view's scale). So the number stands on what is on offer. As {x0, y0,
     * x1, y1} in plots.
     */
    public static double[] labelBlock(CityLand land, LandParcel o, double leastPlots) {
        LandGrid g = land.grid();
        if (g.owned(o.getX0(), o.getY0(), o.getX1(), o.getY1()) == 0) return new double[] { o.getX0(), o.getY0(), o.getX1(), o.getY1() };
        long b = 1L << o.getLevel();
        long bestFree = -1, bestReach = -1, bx = o.getX0(), by = o.getY0();
        for (long y = o.getY0(); y + b <= o.getY1(); y += b) {
            for (long x = o.getX0(); x + b <= o.getX1(); x += b) {
                long free = g.unowned(x, y, x + b, y + b), reach = reach(land, x, y, b);
                if (free > bestFree || (free == bestFree && reach > bestReach)) {
                    bestFree = free;
                    bestReach = reach;
                    bx = x;
                    by = y;
                }
            }
        }
        if (bestFree < 0) return new double[] { o.getX0(), o.getY0(), o.getX1(), o.getY1() };
        long side = b;
        while (side > 1 && side / 2 >= leastPlots && g.owned(bx, by, bx + side, by + side) > 0) {
            long h = side / 2, qx = bx, qy = by;
            bestFree = -1;
            bestReach = -1;
            for (int q = 0; q < 4; q++) {
                long x = bx + (q & 1) * h, y = by + (q >> 1) * h;
                long free = g.unowned(x, y, x + h, y + h), reach = reach(land, x, y, h);
                if (free > bestFree || (free == bestFree && reach > bestReach)) {
                    bestFree = free;
                    bestReach = reach;
                    qx = x;
                    qy = y;
                }
            }
            bx = qx;
            by = qy;
            side = h;
        }
        return new double[] { bx, by, bx + side, by + side };
    }

    /** How far a square of plots lies from the site: twice the L-infinity reach of its middle from the site plot's middle, in plots (a whole number). */
    private static long reach(CityLand land, long x, long y, long side) {
        return Math.max(Math.abs(2 * x + side - 2 * land.siteX() - 1), Math.abs(2 * y + side - 2 * land.siteY() - 1));
    }

    /** The farthest the city's own ground reaches from the site (L-infinity), in plots: its owned box's farthest edge. */
    public static double ownedReach(CityLand land) {
        LandGrid g = land.grid();
        if (g.ownedPlots() == 0) return 0;
        return Math.max(Math.max(land.siteX() - g.minX(), g.maxX() - land.siteX()),
                Math.max(land.siteY() - g.minY(), g.maxY() - land.siteY()));
    }

    /** ...and the farthest any offer standing reaches. */
    public static double offersReach(CityLand land, LandMarket market) {
        double r = ownedReach(land);
        if (market != null) {
            for (LandParcel p : market.getListing()) {
                r = Math.max(r, Math.max(Math.max(land.siteX() - p.getX0(), p.getX1() - land.siteX()),
                        Math.max(land.siteY() - p.getY0(), p.getY1() - land.siteY())));
            }
        }
        return r;
    }

    /** The box the land office opens on: the city's own ground - its owned box - with MapFrame.OPENING_MARGIN of its half-size round it on each axis, {x0, y0, x1, y1}. */
    public static double[] openingBox(CityLand land) {
        LandGrid g = land.grid();
        double x0 = g.ownedPlots() == 0 ? land.siteX() : g.minX(), y0 = g.ownedPlots() == 0 ? land.siteY() : g.minY();
        double x1 = g.ownedPlots() == 0 ? land.siteX() + 1 : g.maxX(), y1 = g.ownedPlots() == 0 ? land.siteY() + 1 : g.maxY();
        double mx = MapFrame.OPENING_MARGIN * (x1 - x0) / 2 + 1, my = MapFrame.OPENING_MARGIN * (y1 - y0) / 2 + 1;
        return new double[] { x0 - mx, y0 - my, x1 + mx, y1 + my };
    }

    /**
     * Opens a view on the city as the land office does (0.7.79, star O3-2):
     * openingBox() fitted (MapFrame.fit()), then drawn closer if the smallest
     * offer standing would be drawn under MapFrame.OPENING_OFFER_PX across -
     * to that size, about the same centre, so every offer the view shows
     * whole holds its number. ui/MapView opens both its maps here, and
     * MapCheck its mirror.
     *
     * A CITY TALLER THAN ITS SMALLEST OFFERS ALLOW then opens on its middle:
     * a town whose offers are still one block of 120 m across while its own
     * ground is more than 125 plots tall or 188 wide does not fit the 600 x
     * 400 map at 3 px a plot, FIT_MARGIN of it (the playtest's town of month
     * 420, 80 x 192 plots, fits at 1.96 - runs/fixO3-notes.md). The real
     * cities measured open at their fit.
     *
     * WHY. The number's size was set on MapCheck's town of ten years, which
     * opened at 2.98 px a plot (0.7.69); from 0.7.78 the same town grew to
     * open at 2.74, where its offers one block of 120 m across were 10.96 px
     * and one was drawn 10 px - whole and unnumbered. Any town opening under
     * 2.75 px a plot with offers that small did the same (runs/fixO2-notes.md).
     */
    public static void open(MapFrame f, CityLand land, LandMarket market) {
        double[] box = openingBox(land);
        f.fit(box[0], box[1], box[2], box[3]);
        long side = smallestOfferSide(market);
        if (side <= 0) return;
        double wanted = MapFrame.OPENING_OFFER_PX / side;
        if (wanted > f.scale()) f.set(f.centreX(), f.centreY(), wanted);
    }

    /** The shorter side of the smallest offer standing, in plots: the least of every listed offer's width and height (0.7.79); 0 with none listed. */
    public static long smallestOfferSide(LandMarket market) {
        long least = 0;
        if (market == null) return 0;
        for (LandParcel p : market.getListing()) {
            long side = Math.min(p.getX1() - p.getX0(), p.getY1() - p.getY0());
            if (side > 0 && (least == 0 || side < least)) least = side;
        }
        return least;
    }

    /* ----------------------------- the fields ----------------------------- */

    /** A field one of whose sites lies under a plot, and which site. */
    public record FieldAt(Deposit field, int site) { }

    /** The fields with a site on plot (x, y): the world's as the city sees them (CityLand.fieldsIn(): its old world's ground's own, 0.7.99), and a converted centre's legacy iron field. */
    public static List<FieldAt> fieldsAt(CityLand land, long x, long y) {
        return fieldsAt(land, x, y, land::fieldsIn);
    }

    /** The same sites with the world's fields supplied by a private reader (MWT2). */
    static List<FieldAt> fieldsAt(CityLand land, long x, long y, java.util.function.BiFunction<Integer, Resource, List<Deposit>> fields) {
        List<FieldAt> out = new ArrayList<>();
        for (Resource r : Resource.values()) {
            if (!r.inFields()) continue;
            double reach = Deposit.mostReach(r);
            List<Deposit> near = new ArrayList<>();
            for (int cell : CityLand.cellsUnder(x - reach, y - reach, x + reach, y + reach)) near.addAll(fields.apply(cell, r));
            if (r == Resource.IRON && land.legacySites() > 0 && land.legacyX() >= 0) {
                near.add(new Deposit(Resource.IRON, -1, 0, land.legacyX(), land.legacyY(),
                        Math.min(World.LEGACY_MAX_SITES, land.legacySites()), land.centreAmount(Resource.IRON)));
            }
            double w = Deposit.siteWidth(r);
            for (Deposit f : near) {
                double o = f.reach();
                if (Math.abs(f.x() - x) > o + 1 || Math.abs(f.y() - y) > o + 1) continue;
                for (int s = 0; s < f.sites(); s++) {
                    double[] at = f.siteAt(s);
                    double cx = f.x() + at[0], cy = f.y() + at[1];
                    // A site's square of plots, as the map draws it (CityMap.siteList()).
                    long sx0 = Math.round(cx - w / 2), sy0 = Math.round(cy - w / 2);
                    long sx1 = Math.max(sx0, Math.round(cx + w / 2) - 1), sy1 = Math.max(sy0, Math.round(cy + w / 2) - 1);
                    if (x >= sx0 && x <= sx1 && y >= sy0 && y <= sy1) {
                        out.add(new FieldAt(f, s));
                        break;
                    }
                }
            }
        }
        return out;
    }

    /** The fields of a resource whose centres lie in a box of plots - the deposits the far views mark - at most `most` of them: the world's as the city sees them (CityLand.fieldsIn(), 0.7.99). */
    public static List<Deposit> fieldsIn(CityLand land, Resource r, double x0, double y0, double x1, double y1, int most) {
        return fieldsIn(land, r, x0, y0, x1, y1, most, cell -> land.fieldsIn(cell, r));
    }

    /** ...with each cell's fields as `cellFields` gives them: the world's read now (above), or those a search of the map's has in hand (DepositMarks, MWT1). */
    static List<Deposit> fieldsIn(CityLand land, Resource r, double x0, double y0, double x1, double y1, int most, IntFunction<List<Deposit>> cellFields) {
        List<Deposit> out = new ArrayList<>();
        if (!r.inFields()) return out;
        for (int cell : CityLand.cellsUnder(x0, y0, x1, y1)) {
            for (Deposit f : cellFields.apply(cell)) {
                if (f.x() < x0 || f.x() > x1 || f.y() < y0 || f.y() > y1) continue;
                out.add(f);
                if (out.size() >= most) return out;
            }
        }
        if (r == Resource.IRON && land.legacySites() > 0 && land.legacyX() >= x0 && land.legacyX() <= x1
                && land.legacyY() >= y0 && land.legacyY() <= y1) {
            out.add(new Deposit(Resource.IRON, -1, 0, land.legacyX(), land.legacyY(),
                    Math.min(World.LEGACY_MAX_SITES, land.legacySites()), land.centreAmount(Resource.IRON)));
        }
        return out;
    }

    /* ----------------------------- the words ----------------------------- */

    /** The shallow sea's words (ET1, spec-earth2-terrain 9.3): its depth (bridges over it are ET6's), the hover's and the legend's. */
    public static final String SHALLOW_WORDS = "Shallow sea · 30 m or less";

    /** A World class as the hover card names it; since 0.7.127 ice and the desert by their own names (spec-globe 3.9), since ET1 the shallow sea by its own. */
    public static String groundWords(byte ground) {
        switch (ground) {
            case World.FOREST: return "Forest";
            case World.FRESH:  return "Lake or river";
            case World.SALT:   return "Sea";
            case World.SHALLOW: return SHALLOW_WORDS;
            case World.SAND:   return "Beach";
            case World.ICE:    return "Snow and ice"; // the study's words (spec-earth2-terrain board 2; MT1, ET1-C 3), on the hover and the legend alike
            case World.DESERT: return "Desert";
            default:           return "Grass";
        }
    }

    /* ----- the relief and the depth (ET1 slice D; spec-earth2-terrain 9.3, board 2) ----- */

    /** Each relief's name as the legend and the hover's first line give it, by World's relief (FLAT, FOOTHILL, STEEP, VERY_STEEP): flat ground is named by its cover, so FLAT's is only for completeness. */
    public static final String[] RELIEF_NAMES = { "Flat", "Foothill", "Steep", "Very steep" };

    /** Each relief's grade, the hover's words after its name (World's thresholds: 10%, 30% and 60%): only what is true now - what may be built on it and what preparing it costs are later batches'. */
    public static final String[] GRADE_WORDS = { "flat, under 10% grade", "10–30% grade", "30–60% grade", "60% grade or more" };

    /** Forest as the hover names it on each relief (FLAT: the forest's own word). */
    public static final String[] FOREST_ON_WORDS = { "Forest", "Forest on a foothill", "Forest on steep ground", "Forest on very steep ground" };

    /** The legend's entry for forest on a slope: its swatch the steep slope's shading (TileRaster.colour()), the three being one family. */
    public static final String FOREST_SLOPE_WORDS = "Forest on a slope";

    /**
     * The sea's words with its depth, the hover's first line on the sea: "Sea · about 51 m here", "Shallow sea · 30 m or less, about 15 m here" - the
     * depth layer's metres at the plot (World.depthAt()), at least a metre. The depth is the layer's cell's mean, not the plot's class's:
     * a deep plot (SALT) may stand over a cell whose mean is under 30 m, and says so.
     */
    public static String seaWords(byte ground, double metres) {
        String depth = "about " + Math.max(1, Math.round(metres)) + " m here";
        return ground == World.SHALLOW ? SHALLOW_WORDS + ", " + depth : groundWords(ground) + " · " + depth;
    }

    /**
     * A ground class as the hover card's first line names it on an Earth world with earth-2's layers (ET1 slice
     * D; board 2): open dry ground (grass, the beach, the desert) on a slope by the slope's name and grade -
     * "Foothill · 10-30% grade" - and flat by its own name with the grade after it - "Grass · flat, under 10%
     * grade"; forest as "Forest on a foothill · 10-30% grade" and so on, flat "Forest · flat, under 10% grade";
     * the sea (SALT or SHALLOW) with the depth `depthM` metres (seaWords()): "Sea · about 51 m here", "Shallow sea ·
     * 30 m or less, about 15 m here". A relief or depth below zero is "not asked for": groundWords(ground)'s words
     * unchanged, as they are for water's relief and ice's. Nothing is said of buildable ground or its price (ET2).
     */
    public static String groundWords(byte ground, int relief, double depthM) {
        if (World.salt(ground)) return depthM < 0 ? groundWords(ground) : seaWords(ground, depthM);
        if (relief < 0 || relief >= World.RELIEFS || !World.dry(ground)) return groundWords(ground);
        if (ground == World.FOREST) return FOREST_ON_WORDS[relief] + " · " + GRADE_WORDS[relief];
        return (relief == World.FLAT ? groundWords(ground) : RELIEF_NAMES[relief]) + " · " + GRADE_WORDS[relief];
    }

    /** Whether the world a key names is drawn with a relief and a shallow sea: the real Earth from a file with earth-2's layers (EarthData.hasRelief()). A generated world's and an earth-1 file's are not, and their words, legends and colours stay as they were (D19). */
    public static boolean reliefDrawn(World.Key key) {
        World w = World.of(key);
        return w.isEarth() && w.earthTerrain().data().hasRelief();
    }

    /** The hover's first line for plot (x, y) of ground class `ground`: groundWords() with the plot's relief and, on the sea, its depth where the world has them (reliefDrawn()); groundWords(ground) on any other. */
    public static String plotGroundWords(CityLand land, byte ground, long x, long y) {
        if (!reliefDrawn(land.key())) return groundWords(ground);
        World w = World.of(land.key());
        return groundWords(ground, w.reliefAt(x, y), World.salt(ground) ? w.depthAt(x, y) : -1);
    }

    /** ...for the globe's point (lat, lon), where `drawn` is the code the globe drew there (GlobePicture.code(): a class and its relief): its class's words with its relief and, on the sea, the depth layer's metres there. */
    public static String pointGroundWords(EarthTerrain e, byte drawn, double lat, double lon) {
        byte cover = (byte) GlobePicture.classOf(drawn);
        if (!e.data().hasRelief()) return groundWords(cover);
        return groundWords(cover, GlobePicture.reliefOf(drawn), World.salt(cover) ? e.depthOf(lat, lon) : -1);
    }

    /** Tonnes to three figures in their unit: "449 Mt", "12.8 Mt", "150 kt", "200 t", "1.12 Pt". */
    public static String tonnes(double t) {
        double a = Math.abs(t);
        double[] at = { 1e15, 1e12, 1e9, 1e6, 1e3 };
        String[] unit = { " Pt", " Tt", " Gt", " Mt", " kt" };
        for (int i = 0; i < at.length; i++) if (a >= at[i]) return three(t / at[i]) + unit[i];
        return String.format("%,.0f t", t);
    }

    /** A figure to three significant figures, no trailing zeros: 449, 12.8, 1.12. */
    static String three(double v) {
        if (v == 0) return "0";
        return new java.math.BigDecimal(v).round(new java.math.MathContext(3)).stripTrailingZeros().toPlainString();
    }

    /** What a resource's amount is, in its unit: tonnes for the fields, cubic metres for forest. */
    public static String amountWords(Resource r, double amount) {
        return r == Resource.FOREST ? String.format("%,.0f m³", amount) : tonnes(amount);
    }

    /** A plot's price in thousands of US dollars as the screens write one: "US$12.1M", "US$948,454". */
    public static String usd(double thousands) {
        return Formats.INSTANCE.usdPrice(thousands, Currency.writing());
    }

    /** An area given in km2, as the player reads it (LandManager.areaWords(), since 0.7.68): "0.842 km²", "7,200 m²". */
    public static String area(double km2) {
        return LandManager.areaWords(LandManager.sqFt(km2));
    }

    /** Whose a plot is, in the hover card's words: "The city's centre", "The city's: North 3, bought in month 1,204", "On offer: North 3 · 0.842 km², 0.79 dry · US$12.1M", "Not the city's". */
    public static String ownerWords(CityLand land, Pick p) { return ownerWords(land, p, null); }

    /** ...with an offer's US$ in today's units (CUR1: the model keeps the founding dollar; `reform` null says the model's figure). */
    public static String ownerWords(CityLand land, Pick p, MoneyReform reform) {
        switch (p.owner()) {
            case CENTRE:
                return "The city's centre, its land at the founding";
            case BOUGHT: {
                if (p.purchase() < 0) return "The city's: " + CityLand.sideName(p.side()) + " " + LandParcel.number(p.side(), p.place());
                CityLand.Purchase bought = land.purchases().get(p.purchase());
                return String.format("The city's: %s, bought in month %,d", bought.offer().where(), bought.month());
            }
            case OFFER: {
                LandParcel o = p.offer();
                return "On offer: " + o.where() + " · " + area(o.getKm2()) + ", "
                        + LandManager.partFigure(LandManager.sqFt(o.getDryKm2()), LandManager.sqFt(o.getKm2())) + " dry · " + usd(reform == null ? o.getPriceUsd() : reform.shownUsd(o.getPriceUsd()));
            }
            default:
                return "Not the city's";
        }
    }

    /**
     * Whose a field is (0.7.64, batch L): it goes whole with the piece of
     * ground holding its centre plot (CityLand, THE FIELDS ON A PIECE OF
     * GROUND), wherever the site under the pointer lies - "the city's,
     * whole", "all of it with South 3, on offer", or "" for a field no offer
     * holds yet. A converted centre's legacy field is the city's. A field a
     * converted city holds only part of (0.7.67) is the city's site by site:
     * "6 of its 8 sites the city's".
     */
    public static String fieldOwnerWords(CityLand land, LandMarket market, Deposit d) {
        if (d.cell() < 0) return "the city's, whole";
        if (land.isPart(d)) {
            int mine = 0;
            for (int k = 0; k < d.sites(); k++) if (land.siteHolding(d, k) >= 0) mine++;
            return String.format("%,d of its %,d sites the city's", mine, d.sites());
        }
        Pick p = pick(land, market, d.x(), d.y(), (byte) 0); // only ownership is wanted: no terrain read
        switch (p.owner()) {
            case CENTRE:
            case BOUGHT: return "the city's, whole";
            case OFFER:  return "all of it with " + p.offer().where() + ", on offer";
            default:     return "";
        }
    }

    /** ...and the hover card's line for it: fieldWords() and, when it has one, whose it is - "Iron ore: a field of 35 sites, 449 Mt · this site 12.8 Mt · all of it with South 3, on offer". */
    public static String fieldWords(FieldAt f, CityLand land, LandMarket market) {
        String whose = fieldOwnerWords(land, market, f.field());
        return fieldWords(f) + (whose.isEmpty() ? "" : " · " + whose);
    }

    /** A field under the pointer: "Iron ore: a field of 35 sites, 449 Mt · this site 12.8 Mt". */
    public static String fieldWords(FieldAt f) {
        Deposit d = f.field();
        return d.kind().label() + ": a field of " + d.sites() + (d.sites() == 1 ? " site, " : " sites, ")
                + amountWords(d.kind(), d.amount()) + " · this site " + amountWords(d.kind(), d.siteAmount(f.site()));
    }

    /** The hover card's lines for a plot: its ground, whose it is, on Earth where it is and its geology (earthWords(), 0.7.119), and each field with a site on it. */
    public static List<String> hoverWords(CityLand land, LandMarket market, long x, long y) {
        return hoverWords(land, market, x, y, Integer.MAX_VALUE);
    }

    /** The most fields the expanded map's hover card lists: 3 (MapView's since 0.7.61; the model's since 0.7.135, its card being hoverWords()'s). */
    public static final int CARD_FIELDS = 3;

    /** ...with no more than `fieldsMost` fields (the expanded map's card lists CARD_FIELDS; since 0.7.135 its card is this). */
    public static List<String> hoverWords(CityLand land, LandMarket market, long x, long y, int fieldsMost) {
        return hoverWords(land, market, null, x, y, fieldsMost);
    }

    /**
     * ...and, once the city owns ground on a landmass no port links (ET5), a line under whose it is for a plot of owned or
     * offered ground on such a landmass: "On Island 2, which no port links: only a port can be built here"
     * (LandmassView.hoverWords()). `lms` null, or the city owning nothing off its home landmass, adds nothing: the card is the old one.
     */
    public static List<String> hoverWords(CityLand land, LandMarket market, Landmasses lms, long x, long y, int fieldsMost) {
        Pick p = pick(land, market, x, y);
        List<String> lines = new ArrayList<>();
        lines.add(plotGroundWords(land, p.ground(), x, y));
        lines.add(ownerWords(land, p));
        String island = islandWords(land, lms, p);
        if (island != null) lines.add(island);
        lines.addAll(earthWords(land, x, y));
        List<FieldAt> under = fieldsAt(land, x, y);
        for (int i = 0; i < under.size() && i < fieldsMost; i++) lines.add(fieldWords(under.get(i), land, market));
        return lines;
    }

    /* ----------------------------- on Earth (0.7.119, batch E5) ----------------------------- */

    /**
     * The hover card's lines for a plot on the real Earth (spec-earth 2 and
     * 4; Jerus's answer to the study's sixth question, 2026-10-10: names for
     * finding a place, and no borders): where it is - its distance and
     * direction from the nearest of the data's places, by name alone
     * (placeWords()) - and the geologic province under it with its class
     * (provinceWords()); past the planet's rim OFF_PLANET_WORDS; none on a
     * generated world, and no province line where the data has none. The
     * province's deposit multipliers are the founding card's (EarthSite, 0.7.121; ★E5).
     */
    public static List<String> earthWords(CityLand land, long x, long y) {
        List<String> out = new ArrayList<>();
        World w = World.of(land.key());
        if (!w.isEarth()) return out;
        EarthTerrain e = w.earthTerrain();
        double[] ll = new double[2];
        if (!e.projection().latLonOfPlot(x + 0.5, y + 0.5, ll)) {
            out.add(OFF_PLANET_WORDS);
            return out;
        }
        return earthWords(e, ll[0], ll[1]);
    }

    /**
     * ...by latitude and longitude (0.7.135, batch E9; spec-globe 3.7): the
     * nearest place and the province under the point, the plot's lines at
     * its centre's - what the globe's hover says wherever the pointer is on
     * the planet, beyond the world's square too.
     */
    public static List<String> earthWords(EarthTerrain e, double lat, double lon) {
        List<String> out = new ArrayList<>();
        EarthData.Place near = nearestPlace(e.data(), lat, lon);
        if (near != null) out.add(placeWords(near, lat, lon));
        Geology geo = e.geology();
        int row = geo.provinceAt(lat, lon);
        if (row > 0) out.add(provinceWords(e.data().province(row), geo.kindOf(row)));
        return out;
    }

    /** Whose a point on the globe is beyond the city's plane and its reach (spec-globe 3.7). */
    public static final String NOT_THE_CITYS = "Not the city's";

    /**
     * The hover card's lines on the globe (0.7.135, batch E9; spec-globe
     * 3.7) at a screen point of the view `f`: where the globe draws the
     * city's plane - within the world's square and GlobeFrame.planeDrawsKm()
     * of the city, the reach and more (GlobeFrame.planeHolds(), ★E9) - the
     * plane's own card for the plot under it (hoverWords()), so at the
     * handoff the globe and the plane say the same of the same point;
     * elsewhere on the planet the ground drawn there (`drawn`, a World
     * class, or since ET1 slice D the code the globe drew - GlobePicture.code(),
     * a class and its relief - said as pointGroundWords()), NOT_THE_CITYS, and the nearest place and the province by its
     * latitude and longitude (earthWords()). None off the planet. No
     * more than `fieldsMost` fields.
     */
    public static List<String> globeHoverWords(GlobeFrame f, CityLand land, LandMarket market, double sx, double sy, byte drawn, int fieldsMost) {
        double[] ll = f.latLonAt(sx, sy);
        if (ll == null) return new ArrayList<>();
        double[] xy = new double[2];
        if (f.planeHolds(sx, sy) && f.plotAt(sx, sy, xy)) return hoverWords(land, market, (long) Math.floor(xy[0]), (long) Math.floor(xy[1]), fieldsMost);
        List<String> lines = new ArrayList<>();
        World w = World.of(land.key());
        lines.add(w.isEarth() ? pointGroundWords(w.earthTerrain(), drawn, ll[0], ll[1]) : groundWords(drawn));
        lines.add(NOT_THE_CITYS);
        if (w.isEarth()) lines.addAll(earthWords(w.earthTerrain(), ll[0], ll[1]));
        return lines;
    }

    /* ----------------------------- the legend by tier (0.7.135, batch E9) ----------------------------- */

    /** A legend's entry: its swatch's colour (0xAARRGGBB) and its words. */
    public record Entry(int colour, String words) { }

    /** The city's ring on the globe: the founding globe's site mark's light blue (Palette.ACCENT_LIGHT, #8cc4ff). */
    public static final int RING = 0xff8cc4ff;

    /** The ring's legend words. */
    public static final String CITY_RING_WORDS = "The city";

    /** The city's edge's legend words (its swatch white, as it is drawn). */
    public static final String EDGE_WORDS = "The city's edge";

    /** The offers' legend words (their swatch the offers' pink, #f6a6c9). */
    public static final String OFFER_WORDS = "On offer";

    /** The offers' pink: the mockup's band edge (rgba(246, 166, 201)). */
    public static final int OFFER_EDGE = 0xfff6a6c9;

    /** The world line's label (spec-freight 4.1: "labelled 'to the world ›'"). */
    public static final String WORLD_WORDS = "to the world ›";

    /** The label two world lines share where their labels would be drawn on one spot and nothing along either line clears them (FX5; the highway's and the railway's, which leave together): one label naming both, the same width in the monospaced font as WORLD_WORDS' twice. */
    public static final String WORLD_BOTH_WORDS = "road and rail to the world ›";

    /** The world line's opacity (spec-freight 4.1: "faded, to the edge of the view"); ui/MapView's WORLD_LINE_ALPHA reads this one, so the line and its legend swatch are one dial. */
    public static final double WORLD_ALPHA = 0.45;

    /** The gap kept between the world line's label and the view's edge, in pixels: 6 (FX2). */
    public static final double WORLD_LABEL_PAD = 6;

    /** How far back from the far end of the world line's part in view its label first sits, in pixels: 60, as FR0 drew it (FX2). */
    public static final double WORLD_LABEL_BACK = 60;

    /**
     * Where the world line's label goes on a w x h view: the left end of its
     * baseline {x, y} for a label tw pixels wide and th high above its
     * baseline, on the line's part in view from (x0, y0) to its far end
     * (x1, y1). It starts the point min(WORLD_LABEL_BACK, length) back from
     * the far end along the part and slides back toward (x0, y0), a pixel at
     * a time, until the whole label lies WORLD_LABEL_PAD inside the view; the
     * first place that fits wins. Where none fits anywhere on the part, the
     * starting point is moved inside the view. Null when the part has no
     * length or the view is smaller than the label and its pads. FX2: FR0 put
     * the label 60 px back from the view's edge, and the text ran off the edge.
     */
    public static double[] worldLabelAt(double x0, double y0, double x1, double y1, double tw, double th, double w, double h) {
        double len = Math.hypot(x1 - x0, y1 - y0);
        if (len <= 0) return null;
        if (w < tw + 2 * WORLD_LABEL_PAD || h < th + 2 * WORLD_LABEL_PAD) return null;
        double ux = (x1 - x0) / len, uy = (y1 - y0) / len;
        double start = Math.min(WORLD_LABEL_BACK, len);
        double back = start;
        while (true) {
            double x = x1 - ux * back, y = y1 - uy * back;
            if (x >= WORLD_LABEL_PAD && x + tw <= w - WORLD_LABEL_PAD
                    && y - th >= WORLD_LABEL_PAD && y <= h - WORLD_LABEL_PAD) {
                return new double[] { x, y };
            }
            if (back >= len) break;
            back = Math.min(len, back + 1);
        }
        double x = x1 - ux * start, y = y1 - uy * start;
        x = Math.max(WORLD_LABEL_PAD, Math.min(x, w - WORLD_LABEL_PAD - tw));
        y = Math.max(WORLD_LABEL_PAD + th, Math.min(y, h - WORLD_LABEL_PAD));
        return new double[] { x, y };
    }

    /** One world line's label as worldLabels() places it: the left end of its baseline {x, y}, and whether it names both lines (WORLD_BOTH_WORDS) or its own (WORLD_WORDS). */
    public record WorldLabel(double x, double y, boolean both) {
        /** The words to draw at (x, y). */
        public String words() {
            return both ? WORLD_BOTH_WORDS : WORLD_WORDS;
        }
    }

    /**
     * Every world line's label on a w x h view, apart (FX5; Jerus, 2026-10-20:
     * the highway's and the railway's labels, their lines leaving a few pixels
     * apart on one bearing, were drawn on one spot and read "tetohe wodld").
     * parts[i] is the line's part in view, {x0, y0, x1, y1}, as worldLabelAt()
     * takes it (null for a line with no part). Each label in turn goes where
     * worldLabelAt() puts it; one whose box, padded by WORLD_LABEL_PAD, would
     * overlap a label already placed slides back along its own part, a pixel
     * at a time as worldLabelAt() does and inside the view, to the first place
     * that is clear. Where none is, it has no label (null) and the label it
     * collided with names both lines (WORLD_BOTH_WORDS, twBoth wide). The first
     * label never moves; null too for a part of no length. Pure. tw is the
     * width of WORLD_WORDS, twBoth of WORLD_BOTH_WORDS in the font drawn.
     */
    public static WorldLabel[] worldLabels(double[][] parts, double tw, double twBoth, double th, double w, double h) {
        WorldLabel[] out = new WorldLabel[parts.length];
        for (int i = 0; i < parts.length; i++) {
            double[] p = parts[i];
            if (p == null) continue;
            double[] first = worldLabelAt(p[0], p[1], p[2], p[3], tw, th, w, h);
            if (first == null) continue;
            int hit = overlapping(out, first[0], first[1], tw, tw, twBoth, th, -1);
            if (hit < 0) {
                out[i] = new WorldLabel(first[0], first[1], false);
                continue;
            }
            double[] clear = clearPlace(p, tw, tw, twBoth, th, w, h, out, -1);
            if (clear != null) {
                out[i] = new WorldLabel(clear[0], clear[1], false);
                continue;
            }
            // Nowhere along its part is clear: it shares the label it collided with, which now names both and, being wider, may move.
            WorldLabel j = out[hit];
            double[] wide = clearPlace(parts[hit], twBoth, tw, twBoth, th, w, h, out, hit);
            if (wide == null) wide = worldLabelAt(parts[hit][0], parts[hit][1], parts[hit][2], parts[hit][3], twBoth, th, w, h);
            if (wide == null) wide = new double[] { j.x(), j.y() };
            out[hit] = new WorldLabel(wide[0], wide[1], true);
        }
        return out;
    }

    /** ...with the shared label's width taken from the font being monospaced (as MapView draws it): WORLD_BOTH_WORDS is that many characters to WORLD_WORDS'. */
    public static WorldLabel[] worldLabels(double[][] parts, double tw, double th, double w, double h) {
        return worldLabels(parts, tw, tw * WORLD_BOTH_WORDS.length() / WORLD_WORDS.length(), th, w, h);
    }

    /** The first place from worldLabelAt()'s starting point back along the part, a pixel at a time, where a label `width` wide lies inside the view and clear of the labels placed (all but `skip`); null where there is none. */
    private static double[] clearPlace(double[] p, double width, double tw, double twBoth, double th, double w, double h, WorldLabel[] placed, int skip) {
        double x1 = p[2], y1 = p[3];
        double len = Math.hypot(x1 - p[0], y1 - p[1]);
        if (len <= 0 || w < width + 2 * WORLD_LABEL_PAD || h < th + 2 * WORLD_LABEL_PAD) return null;
        double ux = (x1 - p[0]) / len, uy = (y1 - p[1]) / len;
        double back = Math.min(WORLD_LABEL_BACK, len);
        while (true) {
            double x = x1 - ux * back, y = y1 - uy * back;
            if (x >= WORLD_LABEL_PAD && x + width <= w - WORLD_LABEL_PAD && y - th >= WORLD_LABEL_PAD && y <= h - WORLD_LABEL_PAD
                    && overlapping(placed, x, y, width, tw, twBoth, th, skip) < 0) {
                return new double[] { x, y };
            }
            if (back >= len) return null;
            back = Math.min(len, back + 1);
        }
    }

    /** The index of the first label placed (not `skip`) whose box, padded by WORLD_LABEL_PAD, a label `width` wide with its baseline's left end at (x, y) would overlap; -1 for none. A placed label is tw wide, or twBoth where it names both. */
    private static int overlapping(WorldLabel[] placed, double x, double y, double width, double tw, double twBoth, double th, int skip) {
        for (int k = 0; k < placed.length; k++) {
            WorldLabel b = placed[k];
            if (b == null || k == skip) continue;
            double bw = b.both() ? twBoth : tw;
            if (x < b.x() + bw + WORLD_LABEL_PAD && b.x() < x + width + WORLD_LABEL_PAD
                    && y - th < b.y() + WORLD_LABEL_PAD && b.y() - th < y + WORLD_LABEL_PAD) return k;
        }
        return -1;
    }

    /**
     * The expanded map's legend in a tier (spec-globe 3.7: "the legend on the
     * globe lists the kinds of ground and the city's ring; the whole legend
     * is back from the handoff in"): on the globe (GlobeFrame.PICTURE and
     * GROUND) the eight kinds of ground (ET1: the shallow sea last), the city's ring and its edge - and
     * in the GROUND tier, where the city's plane draws within the reach, the
     * offers; on the plane (GlobeFrame.PLANE, and a generated world at every
     * scale) the plane's legend, planeLegend().
     */
    public static List<Entry> legend(int tier) {
        return legend(tier, false);
    }

    /**
     * ...on an Earth world with earth-2's layers (`relief`, reliefDrawn(); ET1 slice D): the three greys and forest on a slope
     * after the desert (board 2's order), and on the plane the same with the shallow sea; false is the legend as it was, a
     * generated world's (D19).
     */
    public static List<Entry> legend(int tier, boolean relief) {
        if (tier == GlobeFrame.PLANE) return planeLegend(relief);
        List<Entry> out = new ArrayList<>();
        for (byte g : new byte[] { World.GRASS, World.FOREST, World.DESERT, World.ICE, World.SAND, World.FRESH, World.SALT, World.SHALLOW }) {
            out.add(new Entry(TileRaster.GROUND[g], groundWords(g)));
            if (relief && g == World.DESERT) reliefEntries(out);
        }
        out.add(new Entry(RING, CITY_RING_WORDS));
        out.add(new Entry(0xffffffff, EDGE_WORDS));
        if (tier == GlobeFrame.GROUND) out.add(new Entry(OFFER_EDGE, OFFER_WORDS));
        return out;
    }

    /** The legend's train (0.8.2, batch FR1): its wagons in the ships' four colours, a locomotive at each end. */
    public static final String TRAIN_WORDS = "Train: wagons in the ships' colours";

    /** The plane's legend (the expanded map's since 0.7.61; ui/MapView's until 0.7.135): the ten classes and flats, the three roads, (0.7.88) the tracks, (0.8.1) the eleventh transport class, the railway's four - ballast, the main line, the freight yard and the level crossing - and the gateway to the world, (0.7.97) the nine of the shore and the sea, (0.8.2) the train, (0.8.0) the four industries' works and the seven looks of the materials, (0.7.127) ice and the desert, the land, the six resources in fields. */
    public static List<Entry> planeLegend() {
        return planeLegend(false);
    }

    /** The three greys' entries, then forest on a slope's: what an Earth world with relief (reliefDrawn()) adds to either legend. */
    private static void reliefEntries(List<Entry> out) {
        for (int r = World.FOOTHILL; r < World.RELIEFS; r++) out.add(new Entry(TileRaster.RELIEF_GREY[r], RELIEF_NAMES[r]));
        out.add(new Entry(TileRaster.colour(World.FOREST, World.STEEP), FOREST_SLOPE_WORDS));
    }

    /** ...for an Earth world with earth-2's layers (`relief`, reliefDrawn(); ET1 slice D): the three greys, forest on a slope and the shallow sea with ice and the desert; false is the plane's legend as it was. */
    public static List<Entry> planeLegend(boolean relief) {
        List<Entry> out = new ArrayList<>();
        for (int c = 0; c < BuildingVisual.CLASSES; c++) {
            out.add(new Entry(BuildingVisual.FILL[c], BuildingVisual.CLASS_NAMES[c]));
            if (c == BuildingVisual.HOME) out.add(new Entry(BuildingVisual.FLATS_FILL, "Flats"));
        }
        out.add(new Entry(TileRaster.ROAD[BuildingVisual.GRAVEL], "Gravel road"));
        out.add(new Entry(TileRaster.ROAD[BuildingVisual.PAVED], "Paved road"));
        out.add(new Entry(TileRaster.TRACK_DASH, TRACK_ENTRY));
        out.add(new Entry(TileRaster.ROAD[BuildingVisual.HIGHWAY], "Highway"));
        out.add(new Entry(TileRaster.blend(TileRaster.ROAD[BuildingVisual.HIGHWAY], TileRaster.VOID, 1 - WORLD_ALPHA), "Gateway: to the world"));
        out.add(new Entry(TileRaster.BALLAST, "Railway"));
        out.add(new Entry(TileRaster.RAIL_DARK, "Main line, double with a Freight Line"));
        out.add(new Entry(TileRaster.YARD_GROUND, "Freight yard"));
        out.add(new Entry(TileRaster.BARRIER, "Level crossing"));
        // At sea and on the shore (0.7.97).
        out.add(new Entry(BuildingVisual.CAMPUS_FILL, "Refinery"));
        // The materials as themselves (0.8.0, batch I14): each processing industry's works, then each look of the mines, quarries and forest.
        for (int g = BuildingVisual.STEEL; g < BuildingVisual.GROUPS; g++) out.add(new Entry(BuildingVisual.GROUP_FILL[g], BuildingVisual.GROUP_NAMES[g]));
        out.add(new Entry(BuildingVisual.pitColours(Resource.IRON)[1], BuildingVisual.LOOK_NAMES[BuildingVisual.PIT]));
        for (int k = BuildingVisual.SHAFT; k <= BuildingVisual.STAND; k++) out.add(new Entry(BuildingVisual.LOOK_FILL[k], BuildingVisual.LOOK_NAMES[k]));
        out.add(new Entry(BuildingVisual.TERMINAL_FILL, "Sea terminal"));
        out.add(new Entry(TileRaster.QUAY_DECK, "Quay"));
        out.add(new Entry(BuildingVisual.TANKS_FILL, "Tank farm"));
        out.add(new Entry(TileRaster.OIL_TAN, "Platform, pipeline"));
        out.add(new Entry(ShipShapes.IMPORT, "Ship in, full"));
        out.add(new Entry(ShipShapes.EXPORT, "Ship out, full"));
        out.add(new Entry(ShipShapes.EMPTY, "Ship, empty leg"));
        out.add(new Entry(ShipShapes.BOXES, "Box ship, both ways"));
        // The trains (0.8.2, batch FR1; spec-freight 4.9): the ships' four colours, reused, between two locomotives.
        out.add(new Entry(TrainShapes.LOCO, TRAIN_WORDS));
        // The two kinds of ground the real Earth has and the map's colours alone would not name (0.7.127; spec-globe 3.9) - and (ET1) the slope's, and the shallow sea.
        if (relief) {
            reliefEntries(out);
            out.add(new Entry(TileRaster.GROUND[World.SHALLOW], SHALLOW_WORDS));
        }
        out.add(new Entry(TileRaster.GROUND[World.ICE], groundWords(World.ICE)));
        out.add(new Entry(TileRaster.GROUND[World.DESERT], groundWords(World.DESERT)));
        out.add(new Entry(0xffffffff, EDGE_WORDS));
        out.add(new Entry(OFFER_EDGE, OFFER_WORDS));
        for (Resource r : Resource.values()) if (r.inFields()) out.add(new Entry(0xff000000 | r.colour(), r.label()));
        return out;
    }

    /* ----------------------------- the zones by district (0.8.0, batch I14) ----------------------------- */

    /** A zone's districts are tinted in its sector's colour this much over the map: 22%, a low alpha (spec-zoning 4: "the map tints a zone's districts"). */
    public static final double ZONE_ALPHA = 0.22;

    /**
     * Each sector's zone colour, in Sectors.KEYS' order: bright, so a low alpha shows over the ground - its industry's own where the map has one
     * (Forestry's green, Quarrying's stone, Copper's teal). ZT1 moved two so that Policy > Zoning, which paints a zone by this table too,
     * can tell them from its own ground: Luxury Retail's pink was the land office's pink (ZONE_GROUND_APART) and Forestry's green the open forest's.
     */
    static final int[] ZONE_COLOURS = { 0xfff2c94c, 0xffeaa572, 0xffb39ddb, 0xffffb74d, 0xffe57373, 0xffd4825a, 0xffbdbdbd,
            0xff64b5f6, 0xff9575cd, 0xffdce775, 0xffffd54f, 0xffb0bec5, 0xff4fc3f7, 0xffe91e63, 0xffff8a65, 0xffc9b68f, 0xffa48fd0,
            0xff90a4ae, 0xffe0d8c0, 0xffcfd8dc, 0xff4db6ac, 0xffd08a5a, 0xff4caf50, 0xffbcaaa4 };

    /** A sector's zone colour (ZONE_COLOURS), white for one past them. */
    public static int zoneColour(String sector) {
        for (int i = 0; i < Sectors.KEYS.length; i++) if (Sectors.KEYS[i].equals(sector)) return i < ZONE_COLOURS.length ? ZONE_COLOURS[i] : 0xffffffff;
        return 0xffffffff;
    }

    /** ...as the "#rrggbb" a screen paints with: Policy > Zoning reads this, so a zone is one colour there and on the map (ZT1). */
    public static String zoneColourHex(String sector) {
        return String.format("#%06x", zoneColour(sector) & 0xffffff);
    }

    /**
     * The least a zone's colour may differ from each colour of Policy > Zoning's own ground (built ground's grey, the land office's pink, the
     * forest's three greens), in CIE76 units (colourGap): a zone's part of the ground bar has to read against its neighbours' (ZT1).
     */
    public static final double ZONE_GROUND_APART = 20;

    /** How far apart two colours look: the CIE76 distance of their L*a*b* (D65), about 2.3 a just-noticeable step; alpha is ignored. */
    public static double colourGap(int a, int b) {
        double[] x = lab(a), y = lab(b);
        return Math.sqrt((x[0] - y[0]) * (x[0] - y[0]) + (x[1] - y[1]) * (x[1] - y[1]) + (x[2] - y[2]) * (x[2] - y[2]));
    }

    /** An sRGB colour as L*a*b*. */
    private static double[] lab(int argb) {
        double r = linear((argb >> 16) & 255), g = linear((argb >> 8) & 255), b = linear(argb & 255);
        double x = (0.4124 * r + 0.3576 * g + 0.1805 * b) / 0.95047, y = 0.2126 * r + 0.7152 * g + 0.0722 * b, z = (0.0193 * r + 0.1192 * g + 0.9505 * b) / 1.08883;
        double fx = labF(x), fy = labF(y), fz = labF(z);
        return new double[] { 116 * fy - 16, 500 * (fx - fy), 200 * (fy - fz) };
    }

    private static double linear(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static double labF(double t) { return t > 0.008856 ? Math.cbrt(t) : 7.787 * t + 16.0 / 116; }

    /** The city's zones as the map tints them (CityMap's ZONES BY DISTRICT), in Zoning's order: each its sector's and the ground it covers - what it holds free and what its sector has built in it; none with no zone set. */
    public static List<CityMap.ZoneArea> zoneAreas(LandManager lm) {
        List<CityMap.ZoneArea> out = new ArrayList<>();
        for (Zoning.Zone z : lm.getZoning().zones()) out.add(new CityMap.ZoneArea(z.sector(), lm.heldBy(z.sector()) + lm.usedBy(z.sector())));
        return out;
    }

    /** A zone's legend words: "Zoned for Forestry". */
    public static String zoneWords(String label) { return "Zoned for " + label; }

    /** The zones' legend entries (0.8.0): each zone's colour and its words, its sector by the label given; none with no zone. */
    public static List<Entry> zoneLegend(List<CityMap.ZoneArea> zones, java.util.function.Function<String, String> labelOf) {
        List<Entry> out = new ArrayList<>();
        for (CityMap.ZoneArea z : zones) {
            String label = labelOf == null ? null : labelOf.apply(z.sector());
            out.add(new Entry(zoneColour(z.sector()), zoneWords(label != null ? label : z.sector())));
        }
        return out;
    }

    /* ----- the ground no port links (ET5, slice D) ----- */

    /** The legend's colour for the hatch over ground no port links: the warning amber (Palette.WARN's #e3b341). */
    public static final int UNLINKED_COLOUR = 0xffe3b341;

    /** The hover's line for a plot of owned or offered dry ground on a landmass no port links, or null: none for a city that owns nothing off home, for water, for home's own ground and for ground that is nobody's. */
    public static String islandWords(CityLand land, Landmasses lms, Pick p) {
        if (lms == null || !lms.anyUnlinked() || (p.owner() != BOUGHT && p.owner() != OFFER) || !World.dry(p.ground())) return null;
        World world = World.of(land.key());
        if (!world.hasLandmasses()) return null;
        int id = world.landmassAt(p.x(), p.y());
        return id == 0 || lms.linked(id) ? null : LandmassView.hoverWords(lms, id);
    }

    /** The legend's entry for the hatch, "Not linked: only a port", while the city owns ground on a landmass no port links; none otherwise. */
    public static List<Entry> unlinkedLegend(Landmasses lms) {
        List<Entry> out = new ArrayList<>();
        if (lms != null && lms.anyUnlinked()) out.add(new Entry(UNLINKED_COLOUR, LandmassView.LEGEND_WORDS));
        return out;
    }

    /** The legend's unmade streets (0.7.88; spec 5): a street the city has bought no road for, brown dashes on its verge. Called "Track" until FX5 (Jerus, 2026-10-20: the railway's own entry is "Railway", and a street is not track). */
    public static final String TRACK_ENTRY = "Unmade street";

    /**
     * The legend's note when the model has track the railway's ways do not use
     * (FR7 2026-10-18, slice 3): how much, in plots. It said "with no ground left
     * for the railway's lines" while the railway's arms ran out into the
     * country until the ground stopped them; now the railway is its main line,
     * its sidings and its branches (CityRuns THE RAILWAY'S WAYS), and the
     * rest is not drawn - as the road's surplus is not (MapView.surplusWords()).
     */
    public static String trackSurplusWords(long plots) {
        return String.format("%,d plots of track more than the line uses", plots);
    }

    /** The hover past the planet's rim, where the map's square runs on beyond the antipode (spec-earth 2: the far node draws it as the void). */
    public static final String OFF_PLANET_WORDS = "Off the planet: the map runs on past the antipode, the point opposite the city";

    /** The eight directions a place is named from, clockwise from north. */
    static final String[] COMPASS = { "north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west" };

    /** A geologic class in the hover's words, in Geology.Kind's order: ocean, shield, fold belt, rift, shelf, basin, other. */
    static final String[] KIND_WORDS = { "oceanic", "a shield", "a fold belt", "a rift", "a shelf", "a basin", "unclassed" };

    /**
     * Where a point lies from a place: "4.1 km south-west of Rotterdam" - the
     * great-circle distance (EarthProj.distanceM()), to a tenth of a km under
     * ten and to the km from there, and the direction from the place, of the
     * eight; the place's name alone at under a twentieth of a km, where the
     * tenth would read 0.0.
     */
    public static String placeWords(EarthData.Place p, double lat, double lon) {
        double km = EarthProj.distanceM(p.lat(), p.lon(), lat, lon) / 1000;
        String name = p.name().trim();
        if (km < 0.05) return name;
        double f1 = StrictMath.toRadians(p.lat()), f2 = StrictMath.toRadians(lat), dl = StrictMath.toRadians(EarthProj.normaliseLon(lon - p.lon()));
        double bearing = StrictMath.toDegrees(StrictMath.atan2(StrictMath.sin(dl) * StrictMath.cos(f2),
                StrictMath.cos(f1) * StrictMath.sin(f2) - StrictMath.sin(f1) * StrictMath.cos(f2) * StrictMath.cos(dl)));
        String toward = COMPASS[(int) Math.floorMod(Math.round(bearing / 45), 8L)];
        return (km < 10 ? String.format("%.1f km", km) : String.format("%,.0f km", km)) + " " + toward + " of " + name;
    }

    /** The province under a point and its class: "Geology: Anglo-Dutch Basin, a basin" (Geology's class, the hand table's over the rules'). */
    public static String provinceWords(EarthData.Province p, Geology.Kind kind) {
        return "Geology: " + p.name().trim() + ", " + KIND_WORDS[kind.ordinal()];
    }

    /** A reader's places as unit vectors, for the nearest (nearestPlace()): built once a reader. */
    private record Places(EarthData data, List<EarthData.Place> list, double[] xyz) {
        static Places of(EarthData d) {
            List<EarthData.Place> list = d.places();
            double[] xyz = new double[3 * list.size()];
            for (int i = 0; i < list.size(); i++) unit(list.get(i).lat(), list.get(i).lon(), xyz, 3 * i);
            return new Places(d, list, xyz);
        }
    }

    private static volatile Places places;

    /** A point's unit vector on the sphere into v at k. */
    private static void unit(double lat, double lon, double[] v, int k) {
        double f = StrictMath.toRadians(lat), l = StrictMath.toRadians(lon), c = StrictMath.cos(f);
        v[k] = c * StrictMath.cos(l);
        v[k + 1] = c * StrictMath.sin(l);
        v[k + 2] = StrictMath.sin(f);
    }

    /** The nearest of a reader's places to a point - the least angle between them, the first in the data's order (by population) on a tie; null when it has none. For naming only: the place a point is nearest, never whose ground it is. */
    public static EarthData.Place nearestPlace(EarthData d, double lat, double lon) {
        Places p = places;
        if (p == null || p.data() != d) {
            p = Places.of(d);
            places = p;
        }
        double[] v = new double[3];
        unit(lat, lon, v, 0);
        int best = -1;
        double most = Double.NEGATIVE_INFINITY;
        double[] xyz = p.xyz();
        for (int i = 0, k = 0; i < p.list().size(); i++, k += 3) {
            double c = xyz[k] * v[0] + xyz[k + 1] * v[1] + xyz[k + 2] * v[2];
            if (c > most) {
                most = c;
                best = i;
            }
        }
        return best < 0 ? null : p.list().get(best);
    }

    /** One building of each class, as the hover card names a type it has no name for. */
    public static final String[] CLASS_ONE = { "Home", "Shop", "Offices", "Industry", "Farm", "Utility", "School",
            "Health", "Safety", "Mine", "Transport" };

    /** What carries a run's plot over its ground (ET4; spec-earth2-terrain 4.3), appended to "Highway" or "Railway": ", a tunnel" on very steep ground, ", a viaduct" on steep, ", a bridge" over fresh water, else nothing. */
    private static String runWorksWords(TilePainter.Input in, TilePainter.Painted p, int plot) {
        if (p.tunnel[plot]) return ", a tunnel";
        if (!p.bridge[plot]) return "";
        return in.terrain[plot] == World.FRESH ? ", a bridge" : ", a viaduct";
    }

    /**
     * What a painted plot holds, in the hover card's words, or null for bare
     * ground: a building by its type's name (nameOf, by type id; its class
     * when null) - since 0.7.64 every drawn building is one of the model's -
     * and since 0.7.88 "packed at the city's edge" (MF1; "without a street" till then) when the city had no room
     * for it by one (R7); a street by its surface, its width and its role
     * (spec-roads-and-ports.md 5: "Paved street, 15 m · arterial"), a track
     * as one the city has bought no road for, "a bridge" over water and
     * "crossing the railway" across the track - since 0.8.1 "bridging the
     * railway" where an arterial or boulevard crosses the main line; a
     * highway, a street beneath it, its ramp and (0.7.89) the railway
     * bridging it; the railway's track; and (ET4) a highway's or the railway's plot on steep ground "a viaduct", on very steep "a tunnel".
     */
    public static String plotWords(TilePainter.Input in, TilePainter.Painted p, int plot,
                                   java.util.function.IntFunction<String> nameOf) {
        if (plot < 0 || plot >= TilePainter.PLOTS) return null;
        if (p.use[plot] == TilePainter.BUILDING) {
            int b = p.bld[plot] - 1;
            if (b < 0 || b >= p.buildings || p.btype[b] < 0 || p.btype[b] >= in.types.length) return null;
            BuildingVisual.Type t = in.types[p.btype[b]];
            if (t == null) return null;
            String name = nameOf == null ? null : nameOf.apply(t.id());
            String what = name != null ? name : CLASS_ONE[t.cls()];
            return p.bpacked[b] ? what + PACKED_WORDS : what;
        }
        boolean road = p.use[plot] == TilePainter.ROAD || (p.use[plot] == TilePainter.RAIL && p.road[plot] != 0);
        if (road && p.road[plot] == BuildingVisual.HIGHWAY && p.role[plot] == 0) {
            String w = "Highway" + runWorksWords(in, p, plot);
            if (p.beneath[plot]) w += " · a street beneath";
            if ((in.marks[plot] & CityRuns.M_RAMP) != 0 && p.beneath[plot]) w += RAMP_WORDS;
            if (p.run[plot] == TilePainter.RAIL_OVER) w += RAIL_OVER_WORDS;
            return w;
        }
        if (road) {
            String role = p.role[plot] == TilePainter.BOULEVARD ? " · boulevard" : p.role[plot] == TilePainter.ARTERIAL ? " · arterial"
                    : p.role[plot] == TilePainter.ACCESS ? ACCESS_WORDS : "";
            boolean mainBridge = p.use[plot] == TilePainter.RAIL && (in.marks[plot] & TilePainter.M_MAIN) != 0
                    && (p.role[plot] == TilePainter.ARTERIAL || p.role[plot] == TilePainter.BOULEVARD || p.role[plot] == TilePainter.ACCESS);
            String railWords = p.use[plot] == TilePainter.RAIL ? (mainBridge ? " · bridging the railway" : " · crossing the railway") : "";
            String more = (p.bridge[plot] ? " · a bridge" : "") + railWords;
            if (p.road[plot] == TilePainter.TRACK) return TRACK_WORDS + role + more;
            String kind = p.road[plot] == BuildingVisual.PAVED ? "Paved street" : p.road[plot] == BuildingVisual.GRAVEL ? "Gravel street"
                    : "Street of highway plots";
            return kind + ", " + (p.width[plot] >= 2 ? FULL_WORDS : HALF_WORDS) + role + more;
        }
        if (p.use[plot] == TilePainter.RAIL) return "Railway" + runWorksWords(in, p, plot);
        // The works at sea (0.7.97): a quay, a platform and its wells, its safety zone's ring, a pipe.
        int sea = p.sea[plot];
        switch (sea & TilePainter.SEA_WORK) {
            case TilePainter.QUAY:   return QUAY_WORDS;
            case TilePainter.JACKET: return JACKET_WORDS;
            case TilePainter.WELL:   return WELL_WORDS;
            default: break;
        }
        if ((sea & TilePainter.SEA_PIPE) != 0) return PIPE_WORDS;
        if ((sea & TilePainter.SEA_RING) != 0) return RING_WORDS;
        return null;
    }

    /** The type id of the building a painted plot holds (UX5, the map's card), as plotWords() names it; -1 for a plot with none. */
    public static int buildingAt(TilePainter.Input in, TilePainter.Painted p, int plot) {
        if (plot < 0 || plot >= TilePainter.PLOTS || p.use[plot] != TilePainter.BUILDING) return -1;
        int b = p.bld[plot] - 1;
        if (b < 0 || b >= p.buildings || p.btype[b] < 0 || p.btype[b] >= in.types.length || in.types[p.btype[b]] == null) return -1;
        return in.types[p.btype[b]].id();
    }

    /** A terminal's quay in the hover (0.7.97): where its ships come alongside. */
    public static final String QUAY_WORDS = "Quay: a terminal's berth, where its ships come alongside";

    /** An offshore platform's jacket in the hover (0.7.97). */
    public static final String JACKET_WORDS = "Offshore platform: its wells drilled from the jacket";

    /** ...a platform well, on its sea site. */
    public static final String WELL_WORDS = "Platform well, on its sea site";

    /** ...the ring of a platform's safety zone (the research's 3.3 [W32]). */
    public static final String RING_WORDS = "A platform's 500 m safety zone";

    /** ...a crude pipeline, buried (spec-roads-and-ports.md 2.8). */
    public static final String PIPE_WORDS = "Crude pipeline, buried: the platforms' crude ashore without tankers";

    /** An access road in the hover (batch FR7, D17): the street from a port's, a yard's or a depot's gate to the highway's ramp or the arterial grid. The spec's "to the highway at the Harbour interchange, 2.1 km" needs the road's end, which a plot's hover does not hold, and is not said. */
    public static final String ACCESS_WORDS = " · access road";

    /** A highway's ramp in the hover (0.7.89; spec 2.7). */
    public static final String RAMP_WORDS = " · a ramp";

    /** ...and the railway bridging it (0.7.89; spec 2.8). */
    public static final String RAIL_OVER_WORDS = " · the railway over it";

    /** An unmade street's words in the hover (0.7.88; spec 5; "Track: ..." until FX5, with TRACK_ENTRY). */
    public static final String TRACK_WORDS = "Unmade street: the city has bought no road here";

    /** A street's widths in the hover: half (15 m) and full (30 m), a plot's 30 m right of way (spec 2.1). */
    public static final String HALF_WORDS = "15 m", FULL_WORDS = "30 m";

    /** A building packed at the city's edge, in the hover (R7; "packed without a street" until MF1: it stands beside one now, or has one laid to it). */
    public static final String PACKED_WORDS = " · packed at the city's edge";

    /* ----------------------------- buying from the map (0.7.137, batch M6) -----------------------------
     *
     * Jerus (2026-10-08): "click brings up menu, and to issue bond if doesnt
     * have cash"; "you should be able to drag and select in the map to buy
     * all the land parcel or specific ones" (docs/studies/spec-earth.md 3,
     * decisions B1 to B7). The expanded map's card and the box that picks
     * offers are ui/MapView's and ui/LandScreen's; what they work out is
     * here, so MapCheck 14 holds it: the picks (Picks - the view's, never
     * saved, dropped on a load but NOT on a month (MS1, Jerus 2026-10-26,
     * superseding "dropped on a month"): a pick is keyed to the ground it
     * covers and a pick whose offer left the shelf is dropped, said so, or
     * carried onto the ground's new offer, MapCheck 14b); the offers a box on the screen meets on their free ground
     * (boxPicks(), through a ToScreen: the plane's MapFrame, the globe's
     * camera); and the card's figures (card()) - what the land office's rows
     * and "Buy the best N" read from the model, summed, the cash before and
     * after in the money the toggle pays in, and when the city is short the
     * funding page's two loans for the gap, the bond first: the funding page
     * takes its quotes from here (LandScreen.offers()), so the card and the
     * page issue the same paper.
     * --------------------------------------------------------------------------------------------------- */

    /* ----- the hover's asynchronous quotes (WN5d) ----- */

    /**
     * The hover's quote lifecycle, with the worker and owner dispatcher supplied by the screen.
     * WHY: these transitions need fixtures that can hold a worker across a month or a pointer move.
     * All collections and live game reads belong to the owner thread. The worker reads only its copied quoter.
     */
    public static class Quotes {
        /** The latest blocks whose prices the pointer keeps. */
        public static final int KEPT = 16;
        /** Milliseconds before a failed measurement may be asked again. */
        public static final long RETRY_MS = 2_000;
        /** The failure line stays distinct from a successful empty quote. */
        public static final String FAILED = "Price could not be worked out";
        private final java.util.function.Supplier<Game> game;
        private final java.util.concurrent.Executor worker;
        private final java.util.function.Consumer<Runnable> dispatcher;
        private final Runnable changed;
        private final java.util.function.LongSupplier clock;
        private final java.util.Map<Long, Answer> answers = new java.util.LinkedHashMap<>(32, 0.75f, true) {
            @Override protected boolean removeEldestEntry(java.util.Map.Entry<Long, Answer> e) { return size() > KEPT; }
        };
        private long wanted = -1;
        private Request pending;
        private Scope scope;
        private LandMarket.Quoter quoter;
        private int quoterMonth = Integer.MIN_VALUE;
        private int seenMonth = Integer.MIN_VALUE;

        private record Scope(Game game, LandMarket market, CityLand land, LandGrid grid, long owned, int level, LandSellers sellers) { }
        private record Answer(LandParcel parcel, int month, boolean failed, long failedAt, int attemptedIn) { }

        /** Only cancellation crosses threads. The task carries no mutable live office state to the worker. */
        private static final class Request {
            final long block;
            final Scope scope;
            volatile boolean cancelled;
            java.util.concurrent.FutureTask<Void> task;

            Request(long block, Scope scope) { this.block = block; this.scope = scope; }
        }

        public Quotes(java.util.function.Supplier<Game> game, java.util.concurrent.Executor worker,
                      java.util.function.Consumer<Runnable> dispatcher, Runnable changed) {
            this(game, worker, dispatcher, changed, System::nanoTime);
        }

        Quotes(java.util.function.Supplier<Game> game, java.util.concurrent.Executor worker,
               java.util.function.Consumer<Runnable> dispatcher, Runnable changed, java.util.function.LongSupplier clock) {
            this.game = game;
            this.worker = worker;
            this.dispatcher = dispatcher;
            this.changed = changed;
            this.clock = clock;
        }

        private void sync() {
            Game g = game.get();
            CityLand land = g == null ? null : g.getCityLand();
            LandMarket office = g == null ? null : g.getLandManager().getMarket();
            Scope now = land == null ? null : new Scope(g, office, land, land.grid(), land.grid().ownedPlots(), office.getLevel(), office.getSellers());
            if (java.util.Objects.equals(scope, now)) return;
            boolean hovered = wanted >= 0;
            leave();
            scope = now;
            answers.clear();
            quoter = null;
            if (hovered) changed.run();
        }

        /** The current hover's lines, including its action. A successful empty measurement returns no card. */
        public List<String> words(long block, java.util.function.DoubleFunction<String> money) {
            sync();
            if (scope == null) return null;
            int month = game.get().getMonth();
            if (wanted != block) cancel();
            wanted = block;
            Answer answer = answers.get(block);
            boolean due = answer == null || (answer.failed()
                    ? answer.attemptedIn() != month || clock.getAsLong() - answer.failedAt() >= java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(RETRY_MS)
                    : answer.month() != month);
            if (due && pending == null) {
                if (quoter == null || quoterMonth != month) {
                    quoter = scope.market().quoter();
                    quoterMonth = month;
                }
                if (quoter == null) return null;
                ask(block, quoter);
            }
            List<String> lines = new ArrayList<>();
            lines.add(ONE_BLOCK);
            if (answer == null) lines.add(QUOTING);
            else if (answer.parcel() != null) {
                LandParcel p = answer.parcel();
                lines.add(kindWords(p.getKm2(), p.getKm2(CityLand.DRY), p.getKm2(CityLand.FRESH), p.getKm2(CityLand.SEA)));
                String age = answer.month() == month ? "" : answer.month() == month - 1 ? " · Last month" : " · Earlier";
                lines.add("Price " + money.apply(p.getPriceUsd()) + age);
            }
            else if (!answer.failed()) return null;
            if (answer != null && answer.failed()) lines.add(FAILED);
            lines.add(CLICK_TO_PICK);
            return List.copyOf(lines);
        }

        LandMarket.MeasuredQuote measure(LandMarket.Quoter use, long[] rect) { return use.measure(rect); }

        private void ask(long block, LandMarket.Quoter use) {
            Request request = new Request(block, scope);
            long[] rect = blockRect(scope.level(), block);
            pending = request;
            request.task = new java.util.concurrent.FutureTask<>(() -> {
                LandMarket.MeasuredQuote got = null;
                boolean failed = false;
                try {
                    if (!request.cancelled) got = measure(use, rect);
                } catch (java.util.concurrent.CancellationException e) {
                    // A superseded quote yields its worker at the next row or tile.
                    failed = !request.cancelled;
                } catch (RuntimeException | Error e) {
                    failed = true;
                    System.out.println("A block's price could not be worked out: " + e);
                } finally {
                    LandMarket.MeasuredQuote result = got;
                    boolean failure = failed;
                    dispatcher.accept(() -> finish(request, result, failure));
                }
                return null;
            });
            try { worker.execute(request.task); }
            catch (RuntimeException e) { finish(request, null, true); }
        }

        private void finish(Request request, LandMarket.MeasuredQuote measured, boolean failed) {
            sync();
            if (pending != request || request.cancelled || !request.scope.equals(scope)) return;
            pending = null;
            int month = game.get().getMonth();
            Answer old = answers.get(request.block);
            LandParcel priced = null;
            try { if (!failed) priced = scope.market().priceQuote(measured); }
            catch (RuntimeException | Error e) {
                failed = true;
                System.out.println("A block's price could not be worked out: " + e);
            }
            if (failed) answers.put(request.block, new Answer(old == null ? null : old.parcel(), old == null ? month : old.month(), true, clock.getAsLong(), month));
            else answers.put(request.block, new Answer(priced, month, false, 0, month));
            if (request.block == wanted) changed.run();
        }

        private void cancel() {
            if (pending == null) return;
            pending.cancelled = true;
            pending.task.cancel(true);
            pending = null;
        }

        /** The pointer left quoteable ground. */
        public void leave() { cancel(); wanted = -1; }

        /** A new map picture under a stationary pointer must ask its hover again. Owner thread only. */
        public void redraw() {
            cancel();
            if (wanted >= 0) changed.run();
        }

        /** Owner-thread clock work, called by the map's frame. */
        public boolean tick() {
            sync();
            if (scope == null) return false;
            int month = game.get().getMonth();
            if (seenMonth != month) {
                seenMonth = month;
                if (wanted >= 0) changed.run();
            }
            Answer answer = answers.get(wanted);
            boolean retry = pending == null && answer != null && answer.failed();
            if (retry && clock.getAsLong() - answer.failedAt() >= java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(RETRY_MS)) changed.run();
            return retry;
        }
    }

    /**
     * The ground picked on the expanded map: offers, in the order picked (B1 a click
     * takes one, B3 shift adds or drops one, B7 a box or Ctrl+A adds what it
     * takes), and since BL1 BLOCKS of the city's grid - whole blocks at the
     * city's level (LandMarket.getLevel()) that are not wholly the city's and
     * join it: touch ground it owns (GridOffers.onFrontier(), the frontier's own
     * rule), or join a picked block or a picked offer's free ground across an
     * edge (pickable()). The view's own, never saved (spec-earth 3.2, "no new
     * model state"). They belong to one city: live() drops them all only when
     * another city has been founded or loaded since - into another Game, or
     * into this one, which builds its world again and so its land office
     * (Game.loadGameSave(): a new LandManager). A MONTH DROPS NOTHING (MS1,
     * Jerus 2026-10-26: "on monthly update it doesnt reset cause currently it
     * does so its a race against time unless paused, and at 50x its
     * impossible to buy land like that"; spec-earth 3.2's "the picks are
     * dropped on a month" is superseded).
     *
     * WHY a pick is keyed to the ground it covers, not only to its offer's
     * id: the land office never relists a month - an offer stands until it is
     * bought (LandMarket.update() lists only empty places) - so the month was
     * never what the picks lost; live() cleared them on the month's turn, and
     * at 50x a month is a fraction of a second. What can take an offer off the
     * shelf is a purchase, the player's or the city's own (AutoBuilder), and
     * that is the pick's end only where it bought the picked ground: a pick
     * holds the rectangle its offer had when it was picked, and one whose id
     * left the shelf is looked for on that ground - fully the city's now,
     * dropped and said so; for sale still under another id, carried onto it;
     * for sale under none, dropped and said so (dropNote()).
     *
     * THE BLOCKS (BL1; docs/queue/BL1-notes.md 1; Jerus, 2026-10-26: "perhaps
     * more freedom on the exact selection?"). The office lists twenty-four
     * rectangles of its own choosing, and a coast's run or the ground between
     * two offers was never for sale. A picked block is ground; live() cuts
     * the picked free blocks into rectangles (rectangles()) and hands them to
     * the office to draft (LandMarket.draft()), measured as an offer of that
     * ground is and bought through the same door as one, and returns their
     * ids after the offer picks' - a draft is the negative id. It cuts them
     * only when the block set or the city's ground has changed, since it runs
     * every frame. A block the city has bought since drops, a block that no
     * longer joins the city (the blocks it joined through were dropped) drops
     * with it, and the city's blocks changing size (its level) drops them all:
     * each said in dropNote(). An offer WHOLLY picked is the offer: when
     * every block a standing offer's free ground meets is picked, and the
     * picking loses nothing beyond it, the offer is picked - bought at its
     * listed price - and its blocks leave the block set; and the ground of a
     * picked offer is never also a block's, so a pick's card never counts one
     * plot twice.
     */
    public static final class Picks {
        private final java.util.concurrent.Executor draftWorker;
        private final java.util.function.Consumer<Runnable> returnToOwner;
        private final Runnable pricesChanged;
        private LandMarket.DraftRequest pendingDraft;

        /** Model/harness picks run synchronously. A screen supplies its worker and FX dispatcher instead (WN5c). */
        public Picks() { this(null, null, null); }

        public Picks(java.util.concurrent.Executor worker, java.util.function.Consumer<Runnable> dispatcher, Runnable changed) {
            draftWorker = worker;
            returnToOwner = dispatcher;
            pricesChanged = changed;
        }

        /** The picked blocks remain outlined, but no purchase uses an unfinished price. Owner thread only. */
        public boolean pricing() { return pendingDraft != null; }

        /** Words over picked ground, shared by the map hover and the headless check (WN5c). */
        public List<String> groundWords(Game g, java.util.function.DoubleFunction<String> money) {
            List<Integer> ids = live(g);
            List<String> words = new ArrayList<>();
            int offers = 0;
            for (int id : ids) if (id > 0) offers++;
            words.add(pickedWords(offers, blocks.size()));
            if (pricing()) {
                words.add(QUOTING);
                return List.copyOf(words);
            }
            Card card = card(g, ids);
            words.add(kindWords(card.km2(), card.dryKm2(), card.freshKm2(), card.seaKm2()));
            words.add("Price " + money.apply(card.usd()));
            return List.copyOf(words);
        }

        /** An offer picked: its id, its rectangle in plots as picked (half-open), and the land office's name for it ("North 3"), which outlives the offer. */
        private record Pick(int id, long x0, long y0, long x1, long y1, String where) {
            static Pick of(LandParcel p) { return new Pick(p.getId(), p.getX0(), p.getY0(), p.getX1(), p.getY1(), p.where()); }
        }

        private final List<Pick> held = new ArrayList<>();
        /** The blocks picked, keys (blockKey()) at blocksLevel, in the order picked; every one is free ground that joins the city. */
        private final java.util.LinkedHashSet<Long> blocks = new java.util.LinkedHashSet<>();
        private int blocksLevel = -1;
        private java.util.Set<Long> blockView = java.util.Set.of();
        /** The drafts the picked blocks were last cut into: their ids, negative; the ground they were cut for is groundSeen and ownedSeen. */
        private List<Integer> draftIds = List.of();
        private boolean blocksStale;
        private LandGrid groundSeen;
        private long ownedSeen = -1;
        private List<Integer> snapshot = List.of();
        private LandManager office;
        private String note;

        /**
         * The picks for this city as it stands, in order: the offers picked
         * and then the drafts of the picked blocks (ids under zero). None once
         * another city was founded or loaded, and each pick whose offer has
         * left the shelf dropped or carried onto the ground's new offers as
         * the class says - the month drops none. Runs every frame: while every
         * id is still listed and the ground has not moved it looks each one
         * up and scans no plot, and the office is asked to draft only when
         * the block set or the city's ground changed.
         */
        public List<Integer> live(Game g) {
            LandManager now = g == null ? null : g.getLandManager();
            if (now == null || now != office) {
                cancelDraft();
                held.clear();
                blocks.clear();
                blocksLevel = -1;
                blockView = java.util.Set.of();
                draftIds = List.of();
                blocksStale = false;
                groundSeen = null;
                ownedSeen = -1;
                snapshot = List.of();
                office = now;
                note = null;
            }
            if (g == null || (held.isEmpty() && blocks.isEmpty() && draftIds.isEmpty())) return snapshot;
            LandMarket market = now.getMarket();
            boolean offersMoved = false;
            for (Pick p : held) {
                if (market.find(p.id()) == null) {
                    offersMoved = true;
                    break;
                }
            }
            List<String> says = new ArrayList<>();
            if (offersMoved) restand(g, market, says);
            boolean changed = offersMoved | refresh(market, g.getCityLand(), offersMoved, says);
            if (changed) snapshot = view();
            if (!says.isEmpty()) note = String.join("; ", says);
            return snapshot;
        }

        /** Some pick's offer has left the shelf: kept ones stay, the rest dropped or carried onto the ground's offers, the order kept; what it did is added to `says`. */
        private void restand(Game g, LandMarket market, List<String> says) {
            CityLand land = g.getCityLand();
            List<LandParcel> listing = market.getListing();
            java.util.Set<Integer> kept = new java.util.HashSet<>();
            for (Pick p : held) if (market.find(p.id()) != null) kept.add(p.id());
            List<Pick> out = new ArrayList<>(held.size());
            java.util.Set<Integer> placed = new java.util.HashSet<>();
            java.util.Set<Integer> carriedTo = new java.util.LinkedHashSet<>();
            List<String> bought = new ArrayList<>(), unoffered = new ArrayList<>(), carriedFrom = new ArrayList<>();
            for (Pick p : held) {
                if (kept.contains(p.id())) {
                    out.add(p);
                    placed.add(p.id());
                    continue;
                }
                if (land == null || land.grid().unowned(p.x0(), p.y0(), p.x1(), p.y1()) == 0) {
                    bought.add(p.where());
                    continue;
                }
                boolean carried = false;
                for (LandParcel o : listing) {
                    long x0 = Math.max(p.x0(), o.getX0()), y0 = Math.max(p.y0(), o.getY0());
                    long x1 = Math.min(p.x1(), o.getX1()), y1 = Math.min(p.y1(), o.getY1());
                    if (x0 >= x1 || y0 >= y1 || land.grid().unowned(x0, y0, x1, y1) == 0) continue;
                    carried = true;
                    carriedTo.add(o.getId());
                    // an offer already picked stays where it stands: one kept (anywhere in the order) or carried onto already
                    if (kept.contains(o.getId()) || !placed.add(o.getId())) continue;
                    out.add(Pick.of(o));
                }
                if (carried) carriedFrom.add(p.where());
                else unoffered.add(p.where());
            }
            held.clear();
            held.addAll(out);
            if (!bought.isEmpty()) says.add(bought.size() == 1 ? String.format(BOUGHT_NOTE, bought.get(0)) : String.format(BOUGHT_MANY_NOTE, bought.size()));
            if (!unoffered.isEmpty()) says.add(unoffered.size() == 1 ? String.format(UNOFFERED_NOTE, unoffered.get(0)) : String.format(UNOFFERED_MANY_NOTE, unoffered.size()));
            if (!carriedFrom.isEmpty()) {
                String from = carriedFrom.size() == 1 ? carriedFrom.get(0) : carriedFrom.size() + " picks";
                String to = carriedTo.size() == 1 ? whereOf(listing, carriedTo.iterator().next()) : carriedTo.size() + " offers";
                says.add(String.format(CARRIED_NOTE, from, to));
            }
        }

        private static String whereOf(List<LandParcel> listing, int id) {
            for (LandParcel o : listing) if (o.getId() == id) return o.where();
            return "an offer";
        }

        private List<Integer> view() {
            List<Integer> ids = new ArrayList<>(held.size() + draftIds.size());
            for (Pick p : held) ids.add(p.id());
            ids.addAll(draftIds);
            return List.copyOf(ids);
        }

        /**
         * The blocks and their drafts brought up to the city as it stands, called by live() every frame and doing
         * nothing while neither the ground, the block set nor the offers have moved: the city's blocks changing size
         * drops every block; ground the city bought, ground that no longer joins it and an offer wholly picked are
         * settle()'s; and when the block set or the ground changed, or a draft has left the office (a month's
         * update dropped one wholly owned, a new land office), the picked blocks are cut into drafts again. Said to
         * `says`; true when the blocks or their drafts changed.
         */
        private boolean refresh(LandMarket market, CityLand land, boolean offersMoved, List<String> says) {
            if (land == null || (blocks.isEmpty() && draftIds.isEmpty())) return false;
            LandGrid grid = land.grid();
            int level = market.getLevel();
            boolean groundMoved = grid != groundSeen || grid.ownedPlots() != ownedSeen;
            boolean draftsGone = false;
            for (int id : draftIds) if (market.find(id) == null) { draftsGone = true; break; }
            if (!blocks.isEmpty() && level != blocksLevel) {
                says.add(plural(blocks.size(), BLOCK_RESIZED_NOTE, BLOCKS_RESIZED_NOTE));
                blocks.clear();
                blocksStale = true;
            } else if (!blocks.isEmpty() && (groundMoved || offersMoved)) {
                int[] lost = settle(land, market, level);
                if (lost[0] > 0) says.add(plural(lost[0], BLOCK_BOUGHT_NOTE, BLOCKS_BOUGHT_NOTE));
                if (lost[1] > 0) says.add(plural(lost[1], BLOCK_UNJOINED_NOTE, BLOCKS_UNJOINED_NOTE));
            }
            if (!blocksStale && !groundMoved && !draftsGone) return false;
            cut(market, land, level);
            return true;
        }

        /** The picked blocks cut into rectangles and drafted into the office (LandMarket.draft(): the ids kept for a rectangle that stands), the ground this was cut for kept. */
        private void cut(LandMarket market, CityLand land, int level) {
            cancelDraft();
            List<long[]> rects = blocks.isEmpty() ? List.of() : rectangles(blocks, level);
            List<LandParcel> drafted;
            if (draftWorker == null || rects.isEmpty()) drafted = market.draft(rects);
            else {
                LandMarket.DraftRequest request = market.requestDrafts(rects);
                pendingDraft = request;
                draftWorker.execute(() -> {
                    RuntimeException failure = null;
                    try { request.run(); }
                    catch (RuntimeException e) { failure = e; }
                    RuntimeException failed = failure;
                    returnToOwner.accept(() -> {
                        if (pendingDraft != request) return;
                        pendingDraft = null;
                        if (failed != null) {
                            System.out.println("The picked ground could not be priced: " + failed);
                            blocks.clear();
                            blocksStale = true;
                            note = "The picked ground could not be priced. Pick it again.";
                        } else if (!market.acceptDrafts(request)) blocksStale = true;
                        draftIds = market.getDrafts().stream().map(LandParcel::getId).toList();
                        snapshot = view();
                        pricesChanged.run();
                    });
                });
                drafted = List.of();
            }
            List<Integer> ids = new ArrayList<>(drafted.size());
            for (LandParcel d : drafted) ids.add(d.getId());
            draftIds = List.copyOf(ids);
            groundSeen = land.grid();
            ownedSeen = groundSeen.ownedPlots();
            blocksStale = false;
            blockView = blocks.isEmpty() ? java.util.Set.of() : java.util.Collections.unmodifiableSet(new java.util.LinkedHashSet<>(blocks));
        }

        private void cancelDraft() {
            if (pendingDraft != null) pendingDraft.cancel();
            pendingDraft = null;
        }

        /**
         * The block set made true of the city as it stands, in this order: blocks the city now owns whole dropped
         * (bought); every standing offer whose free ground the blocks wholly cover, and cover with nothing
         * beyond it, picked as the offer and its blocks taken out; the blocks that meet a picked offer's free
         * ground taken out, which the offer has; and the blocks that no longer join the city - not touching its
         * ground or a picked offer's, and not through other blocks that do - dropped (unjoined). Returns {bought, unjoined}.
         */
        private int[] settle(CityLand land, LandMarket market, int level) {
            int before = blocks.size();
            Joins bare = new Joins(land, level, List.of());
            int bought = 0;
            for (java.util.Iterator<Long> it = blocks.iterator(); it.hasNext(); ) {
                long k = it.next();
                if (!bare.free(blockX(k), blockY(k))) {
                    it.remove();
                    bought++;
                }
            }
            wholeOffers(land, market, level);
            Joins j = new Joins(land, level, offerParcels(market));
            blocks.removeIf(k -> j.claimed(blockX(k), blockY(k)));
            int unjoined = 0;
            java.util.LinkedHashSet<Long> joined = joined(j, blocks);
            if (joined.size() != blocks.size()) {
                unjoined = blocks.size() - joined.size();
                blocks.clear();
                blocks.addAll(joined);
            }
            if (blocks.size() != before) blocksStale = true;
            return new int[] { bought, unjoined };
        }

        /** Each standing offer whose whole free ground the picked blocks cover, and cover with nothing beyond it (a block's own free ground wholly inside the offer's rectangle), picked as the offer: its blocks leave the block set. */
        private void wholeOffers(CityLand land, LandMarket market, int level) {
            if (blocks.isEmpty()) return;
            LandGrid grid = land.grid();
            long b = 1L << level;
            java.util.Set<Integer> heldIds = new java.util.HashSet<>();
            for (Pick p : held) heldIds.add(p.id());
            for (LandParcel o : market.getListing()) {
                if (heldIds.contains(o.getId())) continue;
                java.util.LinkedHashSet<Long> met = new java.util.LinkedHashSet<>();
                boolean whole = true;
                for (double[] c : freeCells(land, o)) {
                    long bx0 = Math.floorDiv((long) c[0], b), bx1 = Math.floorDiv((long) c[2] - 1, b);
                    long by0 = Math.floorDiv((long) c[1], b), by1 = Math.floorDiv((long) c[3] - 1, b);
                    for (long by = by0; whole && by <= by1; by++) {
                        for (long bx = bx0; bx <= bx1; bx++) {
                            long k = blockKey(bx, by);
                            if (!blocks.contains(k)) { whole = false; break; }
                            met.add(k);
                        }
                    }
                    if (!whole) break;
                }
                if (!whole || met.isEmpty()) continue;
                for (long k : met) {
                    long[] r = blockRect(level, k);
                    long x0 = Math.max(r[0], o.getX0()), y0 = Math.max(r[1], o.getY0()), x1 = Math.min(r[2], o.getX1()), y1 = Math.min(r[3], o.getY1());
                    long inside = x0 < x1 && y0 < y1 ? grid.unowned(x0, y0, x1, y1) : 0;
                    if (grid.unowned(r[0], r[1], r[2], r[3]) != inside) { whole = false; break; }
                }
                if (!whole) continue;
                blocks.removeAll(met);
                held.add(Pick.of(o));
                heldIds.add(o.getId());
            }
        }

        /** The offers picked, as the office lists them now (those not listed are left out: live() has dealt with them). */
        private List<LandParcel> offerParcels(LandMarket market) {
            List<LandParcel> out = new ArrayList<>(held.size());
            for (Pick p : held) {
                LandParcel o = market.find(p.id());
                if (o != null) out.add(o);
            }
            return out;
        }

        /** After a change by hand: the block set settled against the city, the picked blocks drafted again, the picks as live() returns them brought up. */
        private void commit() {
            if (office == null || office.getCityLand() == null) {
                snapshot = view();
                return;
            }
            LandMarket market = office.getMarket();
            CityLand land = office.getCityLand();
            int level = market.getLevel();
            if (!blocks.isEmpty()) {
                int[] lost = settle(land, market, level);
                List<String> says = new ArrayList<>();
                if (lost[0] > 0) says.add(plural(lost[0], BLOCK_BOUGHT_NOTE, BLOCKS_BOUGHT_NOTE));
                if (lost[1] > 0) says.add(plural(lost[1], BLOCK_UNJOINED_NOTE, BLOCKS_UNJOINED_NOTE));
                if (!says.isEmpty()) note = String.join("; ", says);
            }
            if (!blocks.isEmpty() || !draftIds.isEmpty() || pendingDraft != null) cut(market, land, level);
            blockView = blocks.isEmpty() ? java.util.Set.of() : java.util.Collections.unmodifiableSet(new java.util.LinkedHashSet<>(blocks));
            snapshot = view();
        }

        private static String plural(int n, String one, String many) {
            return n == 1 ? one : String.format(many, n);
        }

        /**
         * The words of the last live() that dropped or carried a pick, one short
         * line, or null when none has since the picks were last changed by hand
         * (only, toggle, add, drop and clear clear it): the screen shows it in
         * place of the drop that used to be silent. Since BL1 it also says the
         * blocks live() or a hand dropped without being asked to: the ones the
         * city bought, the ones that no longer join it, the ones its change of
         * block size took.
         */
        public String dropNote() { return note; }

        /** A plain click: this offer alone (the blocks picked dropped with the rest). */
        public void only(Game g, int id) {
            live(g);
            held.clear();
            blocks.clear();
            note = null;
            addListed(g, id);
            commit();
        }

        /** Shift and a click: the offer added at the end, or dropped when it is picked already; true when added (an offer not listed is not added). Blocks that meet an offer added are the offer's, and blocks that joined through an offer dropped may drop with it (dropNote()). */
        public boolean toggle(Game g, int id) {
            live(g);
            note = null;
            boolean added = false;
            if (!held.removeIf(p -> p.id() == id)) added = addListed(g, id);
            commit();
            return added;
        }

        /** A box or Ctrl+A: these added at the end in their order, those picked already kept where they stand. */
        public void add(Game g, List<Integer> more) {
            live(g);
            note = null;
            for (int id : more) addListed(g, id);
            commit();
        }

        /** The offer, if it is listed and not picked already, taken with the rectangle it has now. */
        private boolean addListed(Game g, int id) {
            if (g == null || g.getLandManager() == null) return false;
            for (Pick p : held) if (p.id() == id) return false;
            LandParcel o = g.getLandManager().getMarket().find(id);
            if (o == null || id < 0) return false;
            held.add(Pick.of(o));
            return true;
        }

        /** A chip's ×: this one dropped - an offer by its id, or a draft (a negative id) by the blocks it was cut from; blocks that joined through it may drop with it (dropNote()). */
        public void drop(int id) {
            note = null;
            if (id < 0) {
                LandParcel d = office == null ? null : office.getMarket().find(id);
                if (d != null) {
                    int level = office.getMarket().getLevel();
                    blocks.removeIf(k -> {
                        long[] r = blockRect(level, k);
                        return r[0] >= d.getX0() && r[2] <= d.getX1() && r[1] >= d.getY0() && r[3] <= d.getY1();
                    });
                }
            } else {
                held.removeIf(p -> p.id() == id);
            }
            commit();
        }

        /** Esc, a click off the offers, the map collapsed: none - the blocks and their drafts too. */
        public void clear() {
            cancelDraft();
            held.clear();
            blocks.clear();
            blocksLevel = -1;
            blockView = java.util.Set.of();
            blocksStale = false;
            groundSeen = null;
            ownedSeen = -1;
            if (office != null) office.getMarket().draft(List.of());
            draftIds = List.of();
            snapshot = List.of();
            note = null;
        }

        /* ----- the blocks (BL1) ----- */

        /** The blocks picked, as keys (blockKey()) at blocksLevel(), in the order picked: what the screen draws the outline of. Only what is free ground that joins the city. */
        public java.util.Set<Long> blocks() { return blockView; }

        /** The block level the picked blocks are keyed at (the city's level when they were picked); -1 while none is. */
        public int blocksLevel() { return blocksLevel; }

        /** The ids of the drafts the picked blocks are cut into, negative, in the order they are returned by live() after the offers. */
        public List<Integer> draftIds() { return draftIds; }

        /** Whether the block `key` may be picked now (pickable(), against the blocks and offers picked): the hover's word for it. */
        public boolean pickable(Game g, long key) {
            live(g);
            if (g == null || office == null || office.getCityLand() == null) return false;
            LandMarket market = office.getMarket();
            return LandMap.pickable(office.getCityLand(), market.getLevel(), key, blocks, offerParcels(market));
        }

        /**
         * A click on a block with Shift: the block added when it may be picked (pickable()) and dropped when it is
         * picked already - and the blocks that joined the city through it dropped with it, said in dropNote(). True
         * when the block is picked now.
         */
        public boolean toggleBlock(Game g, long key) {
            live(g);
            note = null;
            if (g == null || office == null || office.getCityLand() == null) return false;
            LandMarket market = office.getMarket();
            int level = market.getLevel();
            if (blocks.remove(key)) {
                    commit();
                return false;
            }
            if (!LandMap.pickable(office.getCityLand(), level, key, blocks, offerParcels(market))) return false;
            if (blocks.isEmpty()) blocksLevel = level;
            blocks.add(key);
            commit();
            return true;
        }

        /** A plain click on a block: this block alone, the offers and blocks picked dropped; true when it may be picked (nothing is picked when it may not). */
        public boolean onlyBlock(Game g, long key) {
            live(g);
            held.clear();
            blocks.clear();
            note = null;
            boolean ok = false;
            if (g != null && office != null && office.getCityLand() != null) {
                int level = office.getMarket().getLevel();
                if (LandMap.pickable(office.getCityLand(), level, key, blocks, List.of())) {
                    blocksLevel = level;
                    blocks.add(key);
                    ok = true;
                }
            }
            commit();
            return ok;
        }

        /**
         * A box on the plane, in plots [x0, x1) x [y0, y1) (any corners): the blocks it meets that are free ground not
         * claimed by an offer picked and not picked already, kept only where they join the city - through ground it
         * owns, the blocks and offers picked, or the box's own blocks: a flood from the city's ground into the box,
         * nearest first, taking at most BOX_BLOCKS_MOST. Returns how many blocks it took (an offer wholly picked by them
         * is the offer after, and its blocks are counted all the same).
         */
        public int addBox(Game g, long x0, long y0, long x1, long y1) {
            live(g);
            note = null;
            if (g == null || office == null || office.getCityLand() == null) return 0;
            LandMarket market = office.getMarket();
            CityLand land = office.getCityLand();
            int level = market.getLevel();
            List<Long> took = flood(land, level, offerParcels(market), Math.min(x0, x1), Math.min(y0, y1), Math.max(x0, x1), Math.max(y0, y1));
            if (!took.isEmpty()) {
                if (blocks.isEmpty()) blocksLevel = level;
                blocks.addAll(took);
            }
            commit();
            return took.size();
        }

        /**
         * The blocks addBox() would take for this box, in the order it takes them (nearest the city first), and nothing
         * picked: the screen's preview while a box is drawn, so the snap to the block grid is seen before the release.
         * live() is run first, so it is the picks as they stand.
         */
        public List<Long> boxBlocks(Game g, long x0, long y0, long x1, long y1) {
            live(g);
            if (g == null || office == null || office.getCityLand() == null) return List.of();
            LandMarket market = office.getMarket();
            return flood(office.getCityLand(), market.getLevel(), offerParcels(market), Math.min(x0, x1), Math.min(y0, y1), Math.max(x0, x1), Math.max(y0, y1));
        }

        /**
         * Whether a left press at plot (px, py) draws a box rather than pans (pressBoxes()), against the blocks and
         * offers picked now: on an offer's free ground, on a picked block, on a block that may be picked, or with Shift
         * anywhere. False before any city.
         */
        public boolean pressBoxes(Game g, long px, long py, boolean shift) {
            live(g);
            if (g == null || office == null || office.getCityLand() == null) return shift;
            LandMarket market = office.getMarket();
            return LandMap.pressBoxes(office.getCityLand(), market, px, py, shift, blocks, offerParcels(market));
        }

        /** The flood: the blocks of the box that join the city, nearest first (a block's distance the steps through free blocks from the seeds), at most BOX_BLOCKS_MOST. */
        private List<Long> flood(CityLand land, int level, List<LandParcel> offerPicks, long x0, long y0, long x1, long y1) {
            Joins j = new Joins(land, level, offerPicks);
            long last = (World.SIDE >> level) - 1;
            long bx0 = Math.max(0, Math.floorDiv(x0, 1L << level)), bx1 = Math.min(last, Math.floorDiv(x1 - 1, 1L << level));
            long by0 = Math.max(0, Math.floorDiv(y0, 1L << level)), by1 = Math.min(last, Math.floorDiv(y1 - 1, 1L << level));
            List<Long> took = new ArrayList<>();
            if (x1 <= x0 || y1 <= y0 || bx0 > bx1 || by0 > by1) return took;
            java.util.ArrayDeque<Long> queue = new java.util.ArrayDeque<>();
            java.util.HashSet<Long> seen = new java.util.HashSet<>();
            // the seeds: the city's frontier in the box, beside the blocks picked, beside the offers picked
            LandGrid g = land.grid();
            if (g.ownedPlots() > 0) {
                long b = 1L << level;
                long sx0 = Math.max(bx0, Math.floorDiv(g.minX(), b) - 1), sx1 = Math.min(bx1, Math.floorDiv(g.maxX() - 1, b) + 1);
                long sy0 = Math.max(by0, Math.floorDiv(g.minY(), b) - 1), sy1 = Math.min(by1, Math.floorDiv(g.maxY() - 1, b) + 1);
                for (long by = sy0; by <= sy1; by++) {
                    for (long bx = sx0; bx <= sx1; bx++) {
                        if (GridOffers.onFrontier(g, level, bx, by)) seed(j, queue, seen, bx, by, bx0, by0, bx1, by1);
                    }
                }
            }
            for (long k : blocks) neighbours(j, queue, seen, blockX(k), blockY(k), bx0, by0, bx1, by1);
            for (double[] c : j.free) {
                long b = 1L << level;
                long cx0 = Math.floorDiv((long) c[0], b), cx1 = Math.floorDiv((long) c[2] - 1, b);
                long cy0 = Math.floorDiv((long) c[1], b), cy1 = Math.floorDiv((long) c[3] - 1, b);
                for (long bx = cx0; bx <= cx1; bx++) { seed(j, queue, seen, bx, cy0 - 1, bx0, by0, bx1, by1); seed(j, queue, seen, bx, cy1 + 1, bx0, by0, bx1, by1); }
                for (long by = cy0; by <= cy1; by++) { seed(j, queue, seen, cx0 - 1, by, bx0, by0, bx1, by1); seed(j, queue, seen, cx1 + 1, by, bx0, by0, bx1, by1); }
            }
            while (!queue.isEmpty() && took.size() < BOX_BLOCKS_MOST) {
                long k = queue.poll();
                took.add(k);
                neighbours(j, queue, seen, blockX(k), blockY(k), bx0, by0, bx1, by1);
            }
            return took;
        }

        /** A block of the box that is free, unclaimed and not picked, queued once. */
        private void seed(Joins j, java.util.ArrayDeque<Long> queue, java.util.HashSet<Long> seen, long bx, long by, long bx0, long by0, long bx1, long by1) {
            if (bx < bx0 || bx > bx1 || by < by0 || by > by1 || !j.free(bx, by) || j.claimed(bx, by)) return;
            long k = blockKey(bx, by);
            if (blocks.contains(k) || !seen.add(k)) return;
            queue.add(k);
        }

        /** The four blocks across a block's edges, queued as seed() does. */
        private void neighbours(Joins j, java.util.ArrayDeque<Long> queue, java.util.HashSet<Long> seen, long bx, long by, long bx0, long by0, long bx1, long by1) {
            seed(j, queue, seen, bx, by - 1, bx0, by0, bx1, by1);
            seed(j, queue, seen, bx, by + 1, bx0, by0, bx1, by1);
            seed(j, queue, seen, bx - 1, by, bx0, by0, bx1, by1);
            seed(j, queue, seen, bx + 1, by, bx0, by0, bx1, by1);
        }

        /** The note when the city bought picked blocks (the player's buying or its own); one block. */
        public static final String BLOCK_BOUGHT_NOTE = "1 block dropped: the city bought it";

        /** ...two or more blocks at once; %d how many. */
        public static final String BLOCKS_BOUGHT_NOTE = "%d blocks dropped: the city bought them";

        /** The note when picked blocks no longer join the city - the blocks or offers they joined through were dropped or bought away; one block. */
        public static final String BLOCK_UNJOINED_NOTE = "1 block dropped: no longer joined to the city";

        /** ...two or more blocks at once; %d how many. */
        public static final String BLOCKS_UNJOINED_NOTE = "%d blocks dropped: no longer joined to the city";

        /** The note when the city's blocks changed size (its level rose with its ground) and the picked blocks were the old ones'; one block. */
        public static final String BLOCK_RESIZED_NOTE = "1 block dropped: the city's blocks changed size";

        /** ...two or more blocks at once; %d how many. */
        public static final String BLOCKS_RESIZED_NOTE = "%d blocks dropped: the city's blocks changed size";

        /** The note when the city bought a pick's ground (the player's buying or the city's own); %s the offer's name, "North 3". */
        public static final String BOUGHT_NOTE = "%s dropped: the city bought its ground";

        /** ...two or more picks at once; %d how many. */
        public static final String BOUGHT_MANY_NOTE = "%d picks dropped: the city bought their ground";

        /** The note when a pick's ground is for sale under no offer now; %s the offer's name. */
        public static final String UNOFFERED_NOTE = "%s dropped: no longer offered";

        /** ...two or more picks at once; %d how many. */
        public static final String UNOFFERED_MANY_NOTE = "%d picks dropped: no longer offered";

        /** The note when a pick's offer left the shelf and its ground is offered again, under another id: carried onto it; %s the pick's name or "2 picks", %s the offer's name or "2 offers". */
        public static final String CARRIED_NOTE = "%s carried onto %s, listed again";
    }

    /**
     * The most blocks one box takes (BL1): 2,000, the flood from the city's ground into the box stopping there, the
     * nearest first - a city is some six to twelve blocks across, so this is several cities of ground, and a box over
     * the whole sea cannot ask for ground by the million.
     */
    public static final int BOX_BLOCKS_MOST = 2_000;

    /**
     * Whether block `block` of `level` (blockKey()) may be picked on top of the blocks and offers already picked
     * (BL1): on the world, not wholly the city's, not already picked, not on ground a picked offer's free ground
     * has (an offer pick has it), and joining the city - on its frontier (GridOffers.onFrontier(): partly owned, or
     * an owned plot across one of its edges), or across an edge of a picked block or of a picked offer's free ground.
     */
    public static boolean pickable(CityLand land, int level, long block, java.util.Set<Long> picked, List<LandParcel> offerPicks) {
        if (block < 0 || picked.contains(block)) return false;
        Joins j = new Joins(land, level, offerPicks);
        long bx = blockX(block), by = blockY(block);
        if (!j.free(bx, by) || j.claimed(bx, by)) return false;
        if (j.seed(bx, by)) return true;
        return picked.contains(blockKey(bx, by - 1)) || picked.contains(blockKey(bx, by + 1))
                || picked.contains(blockKey(bx - 1, by)) || picked.contains(blockKey(bx + 1, by));
    }

    /** The blocks of a set that join the city, in the set's order: those touching its ground or a picked offer's free ground, and those joined to them across an edge, block by block. */
    private static java.util.LinkedHashSet<Long> joined(Joins j, java.util.Set<Long> blocks) {
        java.util.HashSet<Long> seen = new java.util.HashSet<>();
        java.util.ArrayDeque<Long> queue = new java.util.ArrayDeque<>();
        for (long k : blocks) if (j.seed(blockX(k), blockY(k)) && seen.add(k)) queue.add(k);
        while (!queue.isEmpty()) {
            long k = queue.poll(), bx = blockX(k), by = blockY(k);
            long[] around = { blockKey(bx, by - 1), blockKey(bx, by + 1), blockKey(bx - 1, by), blockKey(bx + 1, by) };
            for (long n : around) if (blocks.contains(n) && seen.add(n)) queue.add(n);
        }
        java.util.LinkedHashSet<Long> out = new java.util.LinkedHashSet<>();
        for (long k : blocks) if (seen.contains(k)) out.add(k);
        return out;
    }

    /** What the block picks ask of the city's ground at a level: whether a block is free, whether an offer picked has its ground, whether it joins the city. */
    private static final class Joins {
        final LandGrid grid;
        final int level;
        final long b;
        /** The free ground of the offers picked, as rectangles {x0, y0, x1, y1} in plots (freeCells()). */
        final List<double[]> free = new ArrayList<>();

        Joins(CityLand land, int level, List<LandParcel> offerPicks) {
            this.grid = land.grid();
            this.level = level;
            this.b = 1L << level;
            this.earth = land.key().earth();
            for (LandParcel o : offerPicks) free.addAll(freeCells(land, o));
        }

        /** Whether the land is on the real Earth, whose square reaches off the planet at its corners (LandMarket.onThePlanet()). */
        final boolean earth;

        /** Whether the block is on the world, on the planet (PLN2: the quote's rule, LandMarket.onThePlanet()) and not wholly the city's. */
        boolean free(long bx, long by) {
            long n = World.SIDE >> level;
            return bx >= 0 && by >= 0 && bx < n && by < n && grid.cover(level, bx, by) != LandGrid.ALL
                    && (!earth || EarthProj.wholeOnPlanet(bx * b, by * b, bx * b + b, by * b + b));
        }

        /** Whether the block shares a plot with a picked offer's free ground. */
        boolean claimed(long bx, long by) {
            return meets(bx * b, by * b, bx * b + b, by * b + b);
        }

        /** Whether the block joins the city by itself: on its frontier, or beside a picked offer's free ground. */
        boolean seed(long bx, long by) {
            if (GridOffers.onFrontier(grid, level, bx, by)) return true;
            long x0 = bx * b, y0 = by * b;
            return meets(x0, y0 - 1, x0 + b, y0) || meets(x0, y0 + b, x0 + b, y0 + b + 1)
                    || meets(x0 - 1, y0, x0, y0 + b) || meets(x0 + b, y0, x0 + b + 1, y0 + b);
        }

        private boolean meets(long x0, long y0, long x1, long y1) {
            for (double[] c : free) if (c[0] < x1 && x0 < c[2] && c[1] < y1 && y0 < c[3]) return true;
            return false;
        }
    }

    /** A point of the city's plane on a screen, {x, y} in pixels, or null where it is not seen: the plane's MapFrame (onScreen()), the globe's camera (GlobeFrame.screenOfPlot()). */
    public interface ToScreen { double[] at(double x, double y); }

    /** ...the plane's: a MapFrame's. */
    public static ToScreen onScreen(MapFrame f) {
        return (x, y) -> new double[] { f.screenX(x), f.screenY(y) };
    }

    /**
     * An offer's free ground as rectangles {x0, y0, x1, y1} in plots: its
     * rectangle cut on the lines of the city's own ground in it (ownedIn()),
     * the cuts the city owns left out - its whole rectangle when it takes in
     * none. Together exactly the plots pick() names the offer on.
     */
    public static List<double[]> freeCells(CityLand land, LandParcel o) {
        return freeCells(land, o.getX0(), o.getY0(), o.getX1(), o.getY1());
    }

    /** ...for any rectangle of plots [x0, x1) x [y0, y1) (BL1: a picked block's, which the city's own ground may bite into as it bites into an offer's). */
    public static List<double[]> freeCells(CityLand land, long x0, long y0, long x1, long y1) {
        List<double[]> own = ownedIn(land, x0, y0, x1, y1);
        List<double[]> out = new ArrayList<>();
        if (own.isEmpty()) {
            out.add(new double[] { x0, y0, x1, y1 });
            return out;
        }
        java.util.TreeSet<Double> xs = new java.util.TreeSet<>(), ys = new java.util.TreeSet<>();
        xs.add((double) x0);
        xs.add((double) x1);
        ys.add((double) y0);
        ys.add((double) y1);
        for (double[] r : own) {
            xs.add(r[0]);
            xs.add(r[2]);
            ys.add(r[1]);
            ys.add(r[3]);
        }
        Double[] cx = xs.toArray(new Double[0]), cy = ys.toArray(new Double[0]);
        for (int i = 0; i + 1 < cx.length; i++) {
            for (int j = 0; j + 1 < cy.length; j++) {
                double mx = (cx[i] + cx[i + 1]) / 2, my = (cy[j] + cy[j + 1]) / 2;
                boolean owned = false;
                for (double[] r : own) owned |= mx > r[0] && mx < r[2] && my > r[1] && my < r[3];
                if (!owned) out.add(new double[] { cx[i], cy[j], cx[i + 1], cy[j + 1] });
            }
        }
        return out;
    }

    /**
     * Whether a convex polygon - its corners xs, ys in order, either way
     * round - and the box [x0, x1] x [y0, y1] share some area: no axis of the
     * box's or of the polygon's edges parts them (the separating axis
     * theorem). A touch along an edge or at a corner is not a meeting.
     */
    public static boolean meets(double[] xs, double[] ys, double x0, double y0, double x1, double y1) {
        int n = xs.length;
        double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY, minY = minX, maxY = maxX;
        for (int k = 0; k < n; k++) {
            minX = Math.min(minX, xs[k]);
            maxX = Math.max(maxX, xs[k]);
            minY = Math.min(minY, ys[k]);
            maxY = Math.max(maxY, ys[k]);
        }
        if (maxX <= x0 || minX >= x1 || maxY <= y0 || minY >= y1) return false;
        double[] bx = { x0, x1, x1, x0 }, by = { y0, y0, y1, y1 };
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            double nx = ys[j] - ys[i], ny = xs[i] - xs[j];
            if (nx == 0 && ny == 0) continue;
            double pMin = Double.POSITIVE_INFINITY, pMax = Double.NEGATIVE_INFINITY, bMin = pMin, bMax = pMax;
            for (int k = 0; k < n; k++) {
                double v = nx * xs[k] + ny * ys[k];
                pMin = Math.min(pMin, v);
                pMax = Math.max(pMax, v);
            }
            for (int k = 0; k < 4; k++) {
                double v = nx * bx[k] + ny * by[k];
                bMin = Math.min(bMin, v);
                bMax = Math.max(bMax, v);
            }
            if (pMax <= bMin || bMax <= pMin) return false;
        }
        return true;
    }

    /**
     * The offers a box on the screen takes (B1b and B7: "every offer whose
     * free ground it touches"), in the order given: each whose free ground
     * (freeCells()) shares some area with the box between (sx0, sy0) and
     * (sx1, sy1) on the screen - each cell taken through `screen` as the
     * quadrilateral of its corners (on the plane a rectangle; through the
     * globe's camera near enough one over an offer), a cell with a corner
     * not seen not met. The city's own ground inside an offer's rectangle
     * is not the offer's, so a box over it alone takes nothing.
     */
    public static List<Integer> boxPicks(CityLand land, List<LandParcel> offers, ToScreen screen,
                                         double sx0, double sy0, double sx1, double sy1) {
        double x0 = Math.min(sx0, sx1), x1 = Math.max(sx0, sx1), y0 = Math.min(sy0, sy1), y1 = Math.max(sy0, sy1);
        List<Integer> out = new ArrayList<>();
        for (LandParcel o : offers) {
            for (double[] c : freeCells(land, o)) {
                double[] a = screen.at(c[0], c[1]), b = screen.at(c[2], c[1]), d = screen.at(c[2], c[3]), e = screen.at(c[0], c[3]);
                if (a == null || b == null || d == null || e == null) continue;
                if (meets(new double[] { a[0], b[0], d[0], e[0] }, new double[] { a[1], b[1], d[1], e[1] }, x0, y0, x1, y1)) {
                    out.add(o.getId());
                    break;
                }
            }
        }
        return out;
    }

    /**
     * What a left press on the expanded map starts, a box or a pan (MS1, Jerus
     * 2026-10-26: "i should be able to not only click and shift click, but
     * also drag and select"): a box when the press is on an offer's free
     * ground - the plot (px, py) is the offer's by pick(), the city's own
     * ground and the ground no offer holds are not - or with Shift held,
     * which boxes from anywhere (B7); a pan otherwise. A drag that begins on
     * an offer and moves less than the click slop is still a click, which
     * picks it (MapView). The plot is the plane's under the press: through
     * the globe's camera on the globe, where a press the plane does not hold
     * is none (MapView passes shift alone then).
     *
     * Widened by BL1 (Jerus, 2026-10-26: "perhaps more freedom on the exact
     * selection?"): a press also boxes on ground the player may pick - a plot
     * the city does not own in a block that is pickable now (pickable(),
     * against the blocks and the offers already picked), or in a block picked
     * already - so a drag along the city's edge starts a box where the
     * picking is; the city's own plot in a half-owned block still pans, and
     * so does ground two blocks out, which is not joined to anything yet.
     * This overload is the rule with nothing picked.
     */
    public static boolean pressBoxes(CityLand land, LandMarket market, long px, long py, boolean shift) {
        return pressBoxes(land, market, px, py, shift, java.util.Set.of(), List.of());
    }

    /** ...against the blocks and the offers picked now (Picks.pressBoxes()): a picked block boxes as a pickable one does. */
    public static boolean pressBoxes(CityLand land, LandMarket market, long px, long py, boolean shift,
                                     java.util.Set<Long> picked, List<LandParcel> offerPicks) {
        if (shift || pick(land, market, px, py, (byte) 0).owner() == OFFER) return true; // ownership alone: no terrain read
        int level = market.getLevel();
        long block = blockAt(level, px, py);
        if (block < 0 || land.ownsPlot(px, py)) return false;
        return picked.contains(block) || pickable(land, level, block, picked, offerPicks);
    }

    /**
     * The fields an offer holds whole (board 7: the card rings their sites
     * wherever they lie): those of every resource in fields centred on its
     * free ground - a field goes whole with the ground holding its centre
     * plot (fieldOwnerWords()) - but a converted city's field held site by
     * site, which is the city's.
     */
    public static List<Deposit> offerFields(CityLand land, LandParcel o) {
        List<Deposit> out = new ArrayList<>();
        for (Resource r : Resource.values()) {
            for (Deposit f : fieldsIn(land, r, o.getX0(), o.getY0(), o.getX1() - 1, o.getY1() - 1, Integer.MAX_VALUE)) {
                if (f.cell() >= 0 && !land.isPart(f) && !land.ownsPlot(f.x(), f.y())) out.add(f);
            }
        }
        return out;
    }

    /** A field's sites as the map draws them (fieldsAt(), CityMap's site squares): each a square of plots, {x0, y0, x1, y1}. */
    public static List<double[]> siteSquares(Deposit f) {
        double w = Deposit.siteWidth(f.kind());
        List<double[]> out = new ArrayList<>();
        for (int k = 0; k < f.sites(); k++) {
            double[] at = f.siteAt(k);
            double cx = f.x() + at[0], cy = f.y() + at[1];
            long sx0 = Math.round(cx - w / 2), sy0 = Math.round(cy - w / 2);
            long sx1 = Math.max(sx0, Math.round(cx + w / 2) - 1), sy1 = Math.max(sy0, Math.round(cy + w / 2) - 1);
            out.add(new double[] { sx0, sy0, sx1 + 1, sy1 + 1 });
        }
        return out;
    }

    /**
     * The card's figures for some picked offers (spec-earth 3.1, boards 5, 7
     * and 8): those still listed, in the order given, once each, and what the
     * land office's rows and "Buy the best N" read from the model for them,
     * summed - their ground by kind in km2 and the dry ground in square feet
     * (what "room for N houses" divides), each resource's sites and amount,
     * their price listed in US dollars and at today's rate in local money
     * (Game.landPriceUsd(), landPriceLocal()); paid the way the toggle says,
     * what the city holds of that money before and after (converting the
     * treasury's cash, from the vault its dollars), whether that needs a loan
     * and the gap (Game.landNeedsFunding(), landCashGap(), landVaultGapUsd());
     * and then the funding page's two loans for the gap, the bond first -
     * converting Game.BUILD_BOND_YEARS' bond for the cash, its face rounded
     * up to BUILD_BOND_GRANULE, and BUILD_NOTE_MONTHS' note; from the vault
     * the same two in dollars, issued abroad, or none while the window
     * abroad is shut. Books nothing.
     */
    public record Card(List<Integer> ids, double km2, double dryKm2, double freshKm2, double seaKm2, double drySqFt,
                       int[] sites, double[] amounts, double usd, double local, boolean vault, double before, double after,
                       boolean funding, double gap, DebtQuote bond, DebtQuote note) {

        /** The price in the money the toggle pays in: US dollars from the vault, local money converting. */
        public double price() { return vault ? usd : local; }
    }

    /** The card's figures for these picks, as the city stands. */
    public static Card card(Game g, List<Integer> picks) {
        LandMarket market = g.getLandManager().getMarket();
        List<Integer> ids = new ArrayList<>();
        double km2 = 0, dry = 0, fresh = 0, sea = 0, sqFt = 0;
        int[] sites = new int[Resource.values().length];
        double[] amounts = new double[Resource.values().length];
        for (int id : picks) {
            LandParcel p = market.find(id);
            if (p == null || ids.contains(id)) continue;
            ids.add(id);
            km2 += p.getKm2();
            dry += p.getKm2(CityLand.DRY);
            fresh += p.getKm2(CityLand.FRESH);
            sea += p.getKm2(CityLand.SEA);
            sqFt += p.getSizeSqFt();
            for (Resource r : Resource.values()) {
                sites[r.ordinal()] += p.getSites(r);
                amounts[r.ordinal()] += p.getAmount(r);
            }
        }
        boolean vault = g.isLandPaidFromVault();
        double usd = g.landPriceUsd(ids), local = g.landPriceLocal(ids);
        double before = vault ? g.getForeignAccounts().getReservesUsd() : g.getCash();
        boolean funding = !ids.isEmpty() && g.landNeedsFunding(ids);
        double gap = vault ? g.landVaultGapUsd(ids) : g.landCashGap(ids);
        DebtQuote bond = null, note = null;
        if (funding && !vault) {
            bond = g.quoteLongBondForCash(gap, Game.BUILD_BOND_YEARS, g.issueLot("Term"));
            note = g.quoteTBill(gap, Game.BUILD_NOTE_MONTHS, g.issueLot("Note"));
        } else if (funding && g.foreignWindowOpen()) {
            bond = g.quoteForeignForCash("Term", gap, Game.BUILD_BOND_YEARS, BondMarket.issueLot(g, "Term", "USD"));
            note = g.quoteForeignForCash("Note", gap, Game.BUILD_NOTE_MONTHS, BondMarket.issueLot(g, "Note", "USD"));
        }
        return new Card(List.copyOf(ids), km2, dry, fresh, sea, sqFt, sites, amounts, usd, local, vault, before,
                before - (vault ? usd : local), funding, gap, bond, note);
    }
}
