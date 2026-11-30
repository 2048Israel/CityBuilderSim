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
 * in view the tiles that hold any are tinted instead, since outlines that many cover the map they are drawn on; and at the far
 * nodes, where a building is under a pixel, the districts that hold any.
 */
final class MapLit {

    /** The least a lit building's outline is, in pixels across: smaller is grown about its middle. */
    static final double LEAST_PX = 5;

    /** The most buildings outlined one by one in a view: past it the tiles that hold any are tinted. */
    static final int MOST_BOXES = 4_000;

    /** How far past a district's square its sites' boxes are looked for, in plots: a site is under 8 wide and listed with its middle's district. */
    private static final long SITE_PAD = 8;

    /** A lit building's fill and edge, and a tinted tile's and district's fill. */
    private static final double FILL_ALPHA = 0.30, EDGE_ALPHA = 1.0, TILE_ALPHA = 0.22, DISTRICT_ALPHA = 0.34;

    private MapBuildings.Lit lit;
    private boolean[] types = new boolean[0], citys = new boolean[0];
    private int jacket = -1, well = -1;

    private CityMap map;
    private long at = -1;
    /** The districts that hold any, read at the far nodes alone, and the map's changes they were read at. */
    private List<CityMap.District> districts = List.of();
    private long districtsAt = -1;
    private final Map<CityMap.District, Read> read = new HashMap<>();

    /** A district's lit buildings, and the map's changes they were read at. */
    private record Read(long at, List<CityMap.Standing> standing) { }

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
        at = districtsAt = -1;
        districts = List.of();
        read.clear();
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
        at = shown.changes();
        if (f.level() == MapFrame.FAR) drawDistricts(gc, f);
        else drawBuildings(gc, f);
    }

    /** At the far nodes: the districts that count any, tinted in the owner's colour most of theirs has. */
    private void drawDistricts(GraphicsContext gc, MapFrame f) {
        if (districtsAt != at) {
            districts = map.districtsWith(types);
            districtsAt = at;
        }
        for (CityMap.District d : districts) {
            long n = CityMap.countOf(d, types);
            if (n == 0) continue;
            long[] from = map.originOf(d);
            double[] box = f.onScreen(from[0], from[1], from[0] + World.DISTRICT, from[1] + World.DISTRICT);
            if (box == null) continue;
            boolean mostCitys = 2 * CityMap.countOf(d, citys) >= n;
            gc.setFill(Color.web(mostCitys ? Palette.BUILDING : Palette.BUSINESS, DISTRICT_ALPHA));
            gc.fillRect(box[0], box[1], box[2] - box[0], box[3] - box[1]);
            districtsTinted++;
        }
    }

    /** Nearer: each lit building outlined, or past MOST_BOXES of them the tiles they stand on tinted. */
    private void drawBuildings(GraphicsContext gc, MapFrame f) {
        double x0 = f.plotX(0), y0 = f.plotY(0), x1 = f.plotX(f.width()), y1 = f.plotY(f.height());
        List<CityMap.Standing> seen = new ArrayList<>();
        List<CityMap.District> inView = new ArrayList<>();
        // Every district in view is read, whatever it counts: a plan's buildings may be another's, carried or packed.
        for (long dy = district(y0 - SITE_PAD); dy <= district(y1 + SITE_PAD); dy++) for (long dx = district(x0 - SITE_PAD); dx <= district(x1 + SITE_PAD); dx++) {
            CityMap.District d = map.districtOfTile(dx * CityMap.TILES_A_SIDE, dy * CityMap.TILES_A_SIDE);
            if (d == null) continue;
            inView.add(d);
            Read r = read.get(d);
            if (r == null || r.at() != at) {
                List<CityMap.Standing> got = new ArrayList<>();
                if (map.standingIn(d, types, got)) {
                    r = new Read(at, got);
                    read.put(d, r);
                }
            }
            if (r != null) within(r.standing(), x0, y0, x1, y1, seen);
        }
        read.keySet().retainAll(inView);
        List<CityMap.Standing> apart = new ArrayList<>();
        map.standingApart(types, apart);
        atSea(apart);
        within(apart, x0, y0, x1, y1, seen);

        if (seen.size() > MOST_BOXES) {
            tintTiles(gc, f, seen);
            return;
        }
        for (CityMap.Standing s : seen) outline(gc, f, s, colour(s), FILL_ALPHA, 1.5);
        outlined = seen;
    }

    /** The district a plot's line is in. */
    private static long district(double plot) { return Math.floorDiv((long) Math.floor(plot), (long) World.DISTRICT); }

    /** The platforms' jackets and their wells, which stand on the water and in no district. */
    private void atSea(List<CityMap.Standing> out) {
        if (jacket < 0 && well < 0) return;
        for (CityMap.Jacket j : map.atSea().jackets()) {
            if (jacket >= 0) out.add(new CityMap.Standing(jacket, (long) Math.floor(j.x()), (long) Math.floor(j.y()), 1, 1));
            if (well >= 0) for (long plot : j.wellPlots()) out.add(new CityMap.Standing(well, plot >> 32, (int) plot, 1, 1));
        }
    }

    private static void within(List<CityMap.Standing> from, double x0, double y0, double x1, double y1, List<CityMap.Standing> out) {
        for (CityMap.Standing s : from) if (s.x() < x1 && s.y() < y1 && s.x() + s.w() > x0 && s.y() + s.h() > y0) out.add(s);
    }

    private void tintTiles(GraphicsContext gc, MapFrame f, List<CityMap.Standing> seen) {
        Set<Long> pink = new HashSet<>(), violet = new HashSet<>();
        for (CityMap.Standing s : seen) {
            long key = (Math.floorDiv(s.x(), World.TILE) << 32) | (Math.floorDiv(s.y(), World.TILE) & 0xffffffffL);
            (citys[s.type()] ? pink : violet).add(key);
        }
        pink.removeAll(violet);
        tint(gc, f, violet, Palette.BUSINESS);
        tint(gc, f, pink, Palette.BUILDING);
        tilesTinted = pink.size() + violet.size();
    }

    private static void tint(GraphicsContext gc, MapFrame f, Set<Long> tiles, String colour) {
        gc.setFill(Color.web(colour, TILE_ALPHA));
        for (long t : tiles) {
            long x = (t >> 32) * World.TILE, y = (int) t * (long) World.TILE;
            double[] box = f.onScreen(x, y, x + World.TILE, y + World.TILE);
            if (box != null) gc.fillRect(box[0], box[1], box[2] - box[0], box[3] - box[1]);
        }
    }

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
