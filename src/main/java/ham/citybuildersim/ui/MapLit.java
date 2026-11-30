package ham.citybuildersim.ui;

import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.CityMap;
import ham.citybuildersim.MapBuildings;
import ham.citybuildersim.MapFrame;
import ham.citybuildersim.World;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The buildings lit on the map (UX5): a set a page asked for, outlined over the map's own picture - the city's in Building
 * pink, the market's in Business violet - and the one building whose card is open, in white.
 *
 * <p>WHY APART FROM THE MAP. MapView draws the city's ground and nothing here changes how: this is drawn over it, from what
 * CityMap says stands where (WHAT STANDS WHERE), which is what the painter draws from. Nothing is planned for it: a district
 * whose plan is being drawn again keeps the boxes it was last read with until the new plan is there, so a month in play does
 * not blink the set, and one not read yet is lit when its own tiles are.
 *
 * <p>BY THE SCALE. Where buildings are drawn one by one each is outlined, {@link #LEAST_PX} at least; past {@link #MOST_BOXES}
 * on the tiles in view those that hold any are tinted instead, since outlines that many cover the map they are drawn on; and at
 * the far nodes, where a building is under a pixel, the districts that hold any.
 *
 * <p>BY THE TILE (REV-UX5). A tile in view is counted once a plan of its district, and the count says whether the buildings are
 * outlined or their tiles tinted before one of them is made: a frame's cost is what is in view, never the city.
 */
final class MapLit {

    /** The least a lit building's outline is, in pixels across: smaller is grown about its middle. */
    static final double LEAST_PX = 5;

    /** The most buildings outlined one by one, on the tiles in view: past it the tiles that hold any are tinted. */
    static final int MOST_BOXES = 4_000;

    /** How far past a district's square its sites' boxes are looked for, in plots: a site is under 8 wide and listed with its middle's district. */
    private static final long SITE_PAD = 8;

    /** A lit building's fill and edge, and a tinted tile's and district's fill. */
    private static final double FILL_ALPHA = 0.30, EDGE_ALPHA = 1.0, TILE_ALPHA = 0.22, DISTRICT_ALPHA = 0.34;

    private MapBuildings.Lit lit;
    private boolean[] types = new boolean[0], citys = new boolean[0];
    private int jacket = -1, well = -1;

    private CityMap map;
    /** The districts that hold any, in rows, read at the far nodes alone, and the map's changes they were read at. */
    private List<Row> rows = List.of();
    private long rowsAt = -1;
    private final Map<CityMap.District, Held> read = new HashMap<>();

    /** The platforms and wells lit, by the tile, of the oil at sea as it was last handed to the map. */
    private CityMap.AtSea seaOf;
    private final Map<Long, List<CityMap.Standing>> sea = new HashMap<>();

    /** Districts side by side that hold any, all in one colour: their row, and the first's and the last's column, in districts of the world. */
    private record Row(long dy, long first, long last, boolean citys) { }

    /** A district in view as it was last read: of each tile asked of it how many buildings are lit (-1 for not asked), how many of those are the city's, and the buildings themselves once a frame outlined them. */
    private static final class Held {
        private CityMap.Stand stand;
        private final int[] lit = new int[CityMap.TILES], citys = new int[CityMap.TILES];
        private final List<List<CityMap.Standing>> made = new ArrayList<>(java.util.Collections.nCopies(CityMap.TILES, null));

        void take(CityMap.Stand now) {
            if (now == stand) return;
            stand = now;
            java.util.Arrays.fill(lit, -1);
            java.util.Collections.fill(made, null);
        }
    }

    /** A district's tiles in a view: the district as read, and the tiles' columns and rows in it, first and last. */
    private record Part(Held held, long dx, long dy, int x0, int y0, int x1, int y1) { }

    /** The one building whose card is open. */
    private CityMap.Standing marked;

    /** What the last frame drew (the checks'): the buildings outlined, and the tiles and the districts tinted. */
    private List<CityMap.Standing> outlined = List.of();
    private int tilesTinted, districtsTinted;

    /** Lights a set, or none (null): true when what is lit moved. A set of the same kinds keeps what was read of the map. */
    boolean set(MapBuildings.Lit next) {
        boolean[] was = types;
        lit = next;
        types = next == null ? new boolean[0] : next.types();
        citys = new boolean[types.length];
        jacket = well = -1;
        if (next != null) {
            for (MapBuildings.Kind k : next.kinds()) {
                BuildingsTemplate t = k.template();
                citys[t.getId()] = k.citys();
                if (t.isPlatform()) jacket = t.getId();
                if (t.isPlatformWell()) well = t.getId();
            }
        }
        if (java.util.Arrays.equals(was, types)) return false;
        forget();
        return true;
    }

    MapBuildings.Lit lit() { return lit; }

    /** The building outlined in white, or none: true when it moved. */
    boolean mark(CityMap.Standing s) {
        if (java.util.Objects.equals(marked, s)) return false;
        marked = s;
        return true;
    }

    CityMap.Standing marked() { return marked; }

    List<CityMap.Standing> outlined() { return outlined; }
    int tilesTinted() { return tilesTinted; }
    int districtsTinted() { return districtsTinted; }

    private void forget() {
        map = null;
        rowsAt = -1;
        rows = List.of();
        read.clear();
        seaOf = null;
        sea.clear();
    }

    /** The lit set and the marked building over the plane's picture, in the frame's scale. */
    void draw(GraphicsContext gc, MapFrame f, CityMap shown) {
        outlined = List.of();
        tilesTinted = districtsTinted = 0;
        if (shown == null) return;
        if (types.length > 0) drawSet(gc, f, shown);
        if (marked != null) outline(gc, f, marked, Color.web(Palette.TEXT), 0.12, 2);
    }

    private void drawSet(GraphicsContext gc, MapFrame f, CityMap shown) {
        if (map != shown) {
            forget();
            map = shown;
        }
        if (f.level() == MapFrame.FAR) drawDistricts(gc, f);
        else drawBuildings(gc, f);
    }

    /** At the far nodes: the districts that hold any, tinted in the owner's colour most of theirs has. */
    private void drawDistricts(GraphicsContext gc, MapFrame f) {
        if (rowsAt != map.changes()) {
            rows = rows();
            rowsAt = map.changes();
        }
        double x0 = f.plotX(0), y0 = f.plotY(0), x1 = f.plotX(f.width()), y1 = f.plotY(f.height());
        for (Row r : rows) {
            long y = r.dy() * World.DISTRICT;
            if (y >= y1 || y + World.DISTRICT <= y0) continue;
            // Of the row the districts in view.
            long first = Math.max(r.first(), district(x0)), last = Math.min(r.last(), district(x1));
            if (last * World.DISTRICT >= x1) last--;
            if (first > last) continue;
            double[] box = f.onScreen(first * World.DISTRICT, y, (last + 1) * World.DISTRICT, y + World.DISTRICT);
            if (box == null) continue;
            gc.setFill(Color.web(r.citys() ? Palette.BUILDING : Palette.BUSINESS, DISTRICT_ALPHA));
            gc.fillRect(box[0], box[1], box[2] - box[0], box[3] - box[1]);
            districtsTinted += (int) (last - first + 1);
        }
    }

    /** The districts that hold any in rows: by what each counts, and where it counts none - the later sites of a works counted by the first one's district - by the sites worked. */
    private List<Row> rows() {
        List<CityMap.District> holding = map.districtsWith(types);
        long[] keys = new long[holding.size()];
        for (int i = 0; i < keys.length; i++) {
            CityMap.District d = holding.get(i);
            long n = CityMap.countOf(d, types), c = CityMap.countOf(d, citys);
            if (n == 0) {
                n = CityMap.sitesOf(d, types);
                c = CityMap.sitesOf(d, citys);
            }
            long[] from = map.originOf(d);
            keys[i] = (Math.floorDiv(from[1], (long) World.DISTRICT) << 33) + ((Math.floorDiv(from[0], (long) World.DISTRICT) + (1L << 31)) << 1) + (2 * c >= n ? 1 : 0);
        }
        java.util.Arrays.sort(keys);
        List<Row> out = new ArrayList<>();
        for (int i = 0; i < keys.length; ) {
            int j = i + 1;
            while (j < keys.length && keys[j] == keys[j - 1] + 2) j++;
            long first = ((keys[i] >>> 1) & 0xffffffffL) - (1L << 31);
            out.add(new Row(keys[i] >> 33, first, first + (j - 1 - i), (keys[i] & 1) != 0));
            i = j;
        }
        return out;
    }

    /** Nearer: each lit building outlined, or past MOST_BOXES of them the tiles they stand on tinted. */
    private void drawBuildings(GraphicsContext gc, MapFrame f) {
        double x0 = f.plotX(0), y0 = f.plotY(0), x1 = f.plotX(f.width()), y1 = f.plotY(f.height());
        long tx0 = tile(x0), ty0 = tile(y0), tx1 = tile(x1), ty1 = tile(y1);
        List<Part> parts = new ArrayList<>();
        // What stands in no plan: the yards, the shore's works, the sites' and the sea's, few in any view.
        List<CityMap.Standing> apart = new ArrayList<>();
        Set<CityMap.District> inView = new HashSet<>();
        // Every district in view is read, whatever it counts: a plan's buildings may be another's, carried or packed.
        for (long dy = district(y0 - SITE_PAD); dy <= district(y1 + SITE_PAD); dy++) for (long dx = district(x0 - SITE_PAD); dx <= district(x1 + SITE_PAD); dx++) {
            CityMap.District d = map.districtOfTile(dx * CityMap.TILES_A_SIDE, dy * CityMap.TILES_A_SIDE);
            if (d == null) continue;
            inView.add(d);
            Held h = read.get(d);
            CityMap.Stand now = map.standOf(d, h == null ? null : h.stand);
            if (now != null) {
                if (h == null) read.put(d, h = new Held());
                h.take(now);
            }
            if (h == null) continue;
            map.sitesIn(d, types, apart);
            long left = dx * CityMap.TILES_A_SIDE, top = dy * CityMap.TILES_A_SIDE, n = CityMap.TILES_A_SIDE - 1;
            if (left > tx1 || top > ty1 || left + n < tx0 || top + n < ty0) continue;
            parts.add(new Part(h, left, top, (int) Math.max(0, tx0 - left), (int) Math.max(0, ty0 - top), (int) Math.min(n, tx1 - left), (int) Math.min(n, ty1 - top)));
        }
        read.keySet().retainAll(inView);
        map.standingApart(types, tx0, ty0, tx1, ty1, apart);
        atSea(tx0, ty0, tx1, ty1, apart);
        List<CityMap.Standing> seen = new ArrayList<>();
        within(apart, x0, y0, x1, y1, seen);

        // Counted before one of them is made.
        long n = seen.size();
        for (Part p : parts) for (int y = p.y0(); y <= p.y1(); y++) for (int x = p.x0(); x <= p.x1(); x++) n += litOn(p.held(), y * CityMap.TILES_A_SIDE + x);
        if (n > MOST_BOXES) {
            tintTiles(gc, f, parts, seen);
            return;
        }
        for (Part p : parts) for (int y = p.y0(); y <= p.y1(); y++) for (int x = p.x0(); x <= p.x1(); x++) within(madeOn(p.held(), y * CityMap.TILES_A_SIDE + x), x0, y0, x1, y1, seen);
        for (CityMap.Standing s : seen) outline(gc, f, s, colour(s), FILL_ALPHA, 1.5);
        outlined = seen;
    }

    /** How many of a tile's buildings are lit, counted the first time a plan of its district is asked. */
    private int litOn(Held h, int tile) {
        if (h.lit[tile] < 0) {
            h.lit[tile] = h.stand.count(tile, types);
            h.citys[tile] = h.lit[tile] == 0 ? 0 : h.stand.count(tile, citys);
        }
        return h.lit[tile];
    }

    /** Those buildings, made the first time they are outlined. */
    private List<CityMap.Standing> madeOn(Held h, int tile) {
        if (litOn(h, tile) == 0) return List.of();
        List<CityMap.Standing> got = h.made.get(tile);
        if (got == null) {
            got = new ArrayList<>(h.lit[tile]);
            h.stand.into(tile, types, got);
            h.made.set(tile, got);
        }
        return got;
    }

    /** The tile a plot's line is in. */
    private static long tile(double plot) { return Math.floorDiv((long) Math.floor(plot), (long) World.TILE); }

    /** The district a plot's line is in. */
    private static long district(double plot) { return Math.floorDiv((long) Math.floor(plot), (long) World.DISTRICT); }

    /** The platforms' jackets and their wells, which stand on the water and in no district: those on the tiles in view. */
    private void atSea(long tx0, long ty0, long tx1, long ty1, List<CityMap.Standing> out) {
        if (jacket < 0 && well < 0) return;
        if (seaOf != map.atSea()) {
            seaOf = map.atSea();
            sea.clear();
            for (CityMap.Jacket j : seaOf.jackets()) {
                if (jacket >= 0) seaAdd(new CityMap.Standing(jacket, (long) Math.floor(j.x()), (long) Math.floor(j.y()), 1, 1));
                if (well >= 0) for (long plot : j.wellPlots()) seaAdd(new CityMap.Standing(well, plot >> 32, (int) plot, 1, 1));
            }
        }
        if (sea.isEmpty()) return;
        for (long ty = ty0; ty <= ty1; ty++) for (long tx = tx0; tx <= tx1; tx++) out.addAll(sea.getOrDefault(key(tx, ty), List.of()));
    }

    private void seaAdd(CityMap.Standing s) {
        sea.computeIfAbsent(key(Math.floorDiv(s.x(), World.TILE), Math.floorDiv(s.y(), World.TILE)), k -> new ArrayList<>()).add(s);
    }

    private static void within(List<CityMap.Standing> from, double x0, double y0, double x1, double y1, List<CityMap.Standing> out) {
        for (CityMap.Standing s : from) if (s.x() < x1 && s.y() < y1 && s.x() + s.w() > x0 && s.y() + s.h() > y0) out.add(s);
    }

    /** The tiles in view that hold any, off their counts: a business's where one of theirs is, the city's where all are. */
    private void tintTiles(GraphicsContext gc, MapFrame f, List<Part> parts, List<CityMap.Standing> apart) {
        Map<Long, Boolean> citysOnly = new HashMap<>();
        for (CityMap.Standing s : apart) citysOnly.merge(key(Math.floorDiv(s.x(), World.TILE), Math.floorDiv(s.y(), World.TILE)), citys[s.type()], Boolean::logicalAnd);
        for (Part p : parts) for (int y = p.y0(); y <= p.y1(); y++) for (int x = p.x0(); x <= p.x1(); x++) {
            int at = y * CityMap.TILES_A_SIDE + x;
            if (litOn(p.held(), at) > 0) citysOnly.merge(key(p.dx() + x, p.dy() + y), p.held().citys[at] == p.held().lit[at], Boolean::logicalAnd);
        }
        for (Map.Entry<Long, Boolean> e : citysOnly.entrySet()) {
            long x = (e.getKey() >> 32) * World.TILE, y = e.getKey().intValue() * (long) World.TILE;
            double[] box = f.onScreen(x, y, x + World.TILE, y + World.TILE);
            if (box == null) continue;
            gc.setFill(Color.web(e.getValue() ? Palette.BUILDING : Palette.BUSINESS, TILE_ALPHA));
            gc.fillRect(box[0], box[1], box[2] - box[0], box[3] - box[1]);
            tilesTinted++;
        }
    }

    private static long key(long tx, long ty) { return (tx << 32) | (ty & 0xffffffffL); }

    private Color colour(CityMap.Standing s) { return Color.web(citys[s.type()] ? Palette.BUILDING : Palette.BUSINESS); }

    /** A building's box on the screen, LEAST_PX across at least, or null when none of it is in view. */
    static double[] screenBox(MapFrame f, CityMap.Standing s) {
        double[] b = f.onScreen(s.x(), s.y(), s.x() + s.w(), s.y() + s.h());
        if (b == null) return null;
        for (int a = 0; a < 2; a++) {
            double short_ = LEAST_PX - (b[2 + a] - b[a]);
            if (short_ > 0) {
                b[a] -= short_ / 2;
                b[2 + a] += short_ / 2;
            }
        }
        return b;
    }

    private static void outline(GraphicsContext gc, MapFrame f, CityMap.Standing s, Color colour, double fill, double width) {
        double[] b = screenBox(f, s);
        if (b == null) return;
        gc.setFill(colour.deriveColor(0, 1, 1, fill));
        gc.fillRect(b[0], b[1], b[2] - b[0], b[3] - b[1]);
        gc.setStroke(colour.deriveColor(0, 1, 1, EDGE_ALPHA));
        gc.setLineWidth(width);
        gc.setLineDashes((double[]) null);
        gc.strokeRect(b[0] - width / 2, b[1] - width / 2, b[2] - b[0] + width, b[3] - b[1] + width);
    }
}
