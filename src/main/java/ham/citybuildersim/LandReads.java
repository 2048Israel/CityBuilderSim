package ham.citybuildersim;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * The Earth's answers for a pointer, an offer card and the island hatch, read away from the screen (MWT2).
 *
 * WHY THIS EXISTS. MWT1 moved the drawing's reads aside; input still read cold terrain, fields and place names on the screen's
 * thread. One reader belongs to a map's world and runs on its worker alone. Its World and EarthTerrain are private: their first
 * build holds no monitor the month's world wants. CityLand arguments are copies made before the job is handed over. Only a
 * complete answer is handed back; scene nodes and the live city's mutable records are never read here.
 */
public final class LandReads {
    private final World.Key key;
    private World world;

    public LandReads(World.Key key) { this.key = key; }

    private World world() {
        if (world == null) world = key.earth() ? new World(key) : World.of(key);
        return world;
    }

    /** The worker's last purchase footprint. The bytes it publishes can outlive a particular map reader. */
    public static final class Purchase {
        /** At most this much inflated Earth data stays pinned for a purchase. */
        private static final long KEEP_BYTES = 16L << 20;
        /** A separate bound for the world summaries and field reads the worker already makes for the counts. */
        private static final long CAPTURE_BYTES = 4L << 20;
        /** The most degree tiles considered for a single purchase area. */
        private static final int KEEP_TILES = 96;
        private static final List<String> TILED = List.of("sea", "lake", "landcover", "shallow", "depth",
                EarthData.SLOPE, EarthData.LANDMASS, "rivers", "lakes.small");
        private static final List<String> WHOLE = List.of("geology", "provinces", "landmasses", "slope.est");

        private record Warm(World.Key world, Ground area, EarthData.PurchaseBlobs data) { }
        private volatile Warm ready;
        private EarthData.PurchaseCapture capture;

        /** Half-open bounds copied from the city or an offer on the screen's thread. */
        public record Ground(long x0, long y0, long x1, long y1) {
            public Ground(LandParcel p) { this(p.getX0(), p.getY0(), p.getX1(), p.getY1()); }

            Ground union(Ground b) {
                return new Ground(Math.min(x0, b.x0), Math.min(y0, b.y0), Math.max(x1, b.x1), Math.max(y1, b.y1));
            }

            boolean covers(Ground b) { return x0 <= b.x0 && y0 <= b.y0 && x1 >= b.x1 && y1 >= b.y1; }
        }

        /** Applies the last ready bytes during the synchronous purchase, even if a newer read is still running. */
        public int buy(World.Key world, IntSupplier action) {
            Warm warm = ready;
            return EarthData.withPurchaseBlobs(warm != null && warm.data.identity().equals(world.data()) ? warm.data : null, action);
        }

        private void warm(World.Key world, EarthTerrain earth, Ground area) {
            EarthData data = earth.data();
            String id = data.identity();
            Warm before = ready;
            Map<Long, byte[]> old = Map.of();
            if (before != null && before.data.identity().equals(id)) {
                if (before.world.equals(world) && before.area.covers(area)) return;
                old = before.data.bytes();
            }
            Set<Integer> tiles = new LinkedHashSet<>();
            EarthProj proj = earth.projection();
            // Use the hydro recount's projection and pad, sampling in boxes a world cell wide.
            // The extra plot margin covers bank and replacement-offer reads beyond the holdings.
            for (long y = area.y0; y < area.y1 && tiles.size() < KEEP_TILES; y += World.CELL) {
                for (long x = area.x0; x < area.x1 && tiles.size() < KEEP_TILES; x += World.CELL) {
                    HydroSites.tilesOfBox(proj, x, y, Math.min(World.CELL, area.x1 - x),
                            Math.min(World.CELL, area.y1 - y), tiles);
                }
            }
            Set<Integer> nearby = new LinkedHashSet<>(tiles);
            for (int tile : tiles) {
                if (nearby.size() >= KEEP_TILES) break;
                int lat = EarthData.tileLat0(tile), lon = EarthData.tileLon0(tile);
                for (int y = Math.max(-90, lat - 1); y <= Math.min(89, lat + 1); y++) {
                    for (int x = lon - 1; x <= lon + 1; x++) nearby.add(EarthData.tile(y, Math.floorMod(x + 180, 360) - 180));
                }
            }
            Map<Long, byte[]> bytes = new HashMap<>();
            long kept = 0;
            for (String layer : WHOLE) kept += pin(data, layer, 0, old, bytes, KEEP_BYTES - kept);
            int read = 0;
            for (int tile : nearby) {
                if (read++ >= KEEP_TILES || kept >= KEEP_BYTES) break;
                for (String layer : TILED) kept += pin(data, layer, tile, old, bytes, KEEP_BYTES - kept);
            }
            if (capture != null && capture.identity.equals(id)) capture.bytes.forEach(bytes::putIfAbsent);
            ready = new Warm(world, area, new EarthData.PurchaseBlobs(id, bytes));
        }

        private <T> T fields(Supplier<T> counts) {
            Warm before = ready;
            if (capture == null || !capture.identity.equals(before.data.identity())) {
                capture = new EarthData.PurchaseCapture(before.data.identity(), CAPTURE_BYTES);
            }
            int n = capture.bytes.size();
            T answer = EarthData.capturePurchaseBlobs(capture, counts);
            if (capture.bytes.size() != n) {
                Map<Long, byte[]> bytes = new HashMap<>(before.data.bytes());
                capture.bytes.forEach(bytes::putIfAbsent);
                ready = new Warm(before.world, before.area, new EarthData.PurchaseBlobs(before.data.identity(), bytes));
            }
            return answer;
        }

        private static int pin(EarthData data, String layer, int index, Map<Long, byte[]> old, Map<Long, byte[]> bytes, long left) {
            if (!data.has(layer) || left <= 0) return 0;
            long key = EarthData.blobKey(data.layer(layer), index);
            byte[] held = old.get(key);
            if (held == null) held = data.raw(layer, index);
            if (held == null || held.length > left) return 0;
            bytes.put(key, held);
            return held.length;
        }
    }

    /** Prepares the city's recount and offer refill before the worker publishes the rows or card. */
    public <T> T preparePurchase(CityLand land, List<Purchase.Ground> offers, Purchase purchase, Supplier<T> counts) {
        LandGrid grid = land.grid();
        Purchase.Ground area = new Purchase.Ground(grid.minX(), grid.minY(), grid.maxX(), grid.maxY());
        for (Purchase.Ground offer : offers) area = area.union(offer);
        long pad = Math.max(World.CELL, 2L << land.level());
        purchase.warm(key, world().earthTerrain(), new Purchase.Ground(area.x0 - pad, area.y0 - pad, area.x1 + pad, area.y1 + pad));
        return purchase.fields(counts);
    }

    /** A plot's ground, its place, the sites beneath it and its landmass, all from one completed read. */
    public record Point(byte ground, String groundWords, List<String> earthWords, List<LandMap.FieldAt> fields, int landmass) {
        /** The card composed against the city and listing that are on show now; reads no file or world. */
        public List<String> words(CityLand land, LandMarket market, Landmasses lms, long x, long y, int most) {
            LandMap.Pick p = LandMap.pick(land, market, x, y, ground);
            List<String> lines = new ArrayList<>();
            lines.add(groundWords);
            lines.add(LandMap.ownerWords(land, p));
            String island = islandWords(lms, p);
            if (island != null) lines.add(island);
            lines.addAll(earthWords);
            for (int i = 0; i < fields.size() && i < most; i++) lines.add(LandMap.fieldWords(fields.get(i), land, market));
            return lines;
        }

        /** The island line against the current linked set, without reading a landmass grid. */
        public String islandWords(Landmasses lms, LandMap.Pick p) {
            return lms == null || !lms.anyUnlinked() || landmass == 0 || lms.linked(landmass) || !World.dry(ground)
                    || (p.owner() != LandMap.BOUGHT && p.owner() != LandMap.OFFER) ? null : LandmassView.hoverWords(lms, landmass);
        }
    }

    private List<Deposit> fields(CityLand land, int cell, Resource r) {
        return land.fieldsIn(CityLand.worldFields(world(), cell, r, land.oldWorldHoldings() > 0), r);
    }

    /** A pointer's plot. The ground and all field cells finish before the answer exists. */
    public Point point(CityLand land, long x, long y) {
        World world = world();
        byte ground = world.terrainAt(x, y);
        String words = LandMap.reliefDrawn(world.key())
                ? LandMap.groundWords(ground, world.reliefAt(x, y), World.salt(ground) ? world.depthAt(x, y) : -1)
                : LandMap.groundWords(ground);
        List<String> place = List.of();
        if (world.isEarth()) {
            EarthTerrain e = world.earthTerrain();
            double[] ll = new double[2];
            place = e.projection().latLonOfPlot(x + 0.5, y + 0.5, ll)
                    ? LandMap.earthWords(e, ll[0], ll[1]) : List.of(LandMap.OFF_PLANET_WORDS);
        }
        List<LandMap.FieldAt> under = LandMap.fieldsAt(land, x, y, (cell, r) -> fields(land, cell, r));
        int island = world.hasLandmasses() ? world.landmassAt(x, y) : 0;
        return new Point(ground, words, List.copyOf(place), List.copyOf(under), island);
    }

    /** The globe's card beyond the city's plane, by fixed coordinates rather than the mutable view. */
    public List<String> globe(double lat, double lon, byte drawn) {
        World world = world();
        List<String> lines = new ArrayList<>();
        lines.add(world.isEarth() ? LandMap.pointGroundWords(world.earthTerrain(), drawn, lat, lon) : LandMap.groundWords(drawn));
        lines.add(LandMap.NOT_THE_CITYS);
        if (world.isEarth()) lines.addAll(LandMap.earthWords(world.earthTerrain(), lat, lon));
        return List.copyOf(lines);
    }

    /** An offer card's site rings and counts by type, from the same copied holdings and offers. */
    public record Offers(List<double[]> rings, java.util.Map<Resource, long[]> types) { }

    public Offers offers(CityLand land, List<LandParcel> parcels) {
        World world = world();
        List<double[]> rings = new ArrayList<>();
        EnumMap<Resource, long[]> types = new EnumMap<>(Resource.class);
        for (Resource r : Resource.values()) types.put(r, new long[r.typesOf().size()]);
        for (LandParcel p : parcels) {
            for (Resource r : Resource.values()) {
                long[] sum = types.get(r);
                land.fieldsOnByType(world, p.getX0(), p.getY0(), p.getX1(), p.getY1(), r, sum, new double[sum.length]);
                for (Deposit f : LandMap.fieldsIn(land, r, p.getX0(), p.getY0(), p.getX1() - 1, p.getY1() - 1,
                        Integer.MAX_VALUE, cell -> fields(land, cell, r))) {
                    if (f.cell() < 0 || land.isPart(f) || land.ownsPlot(f.x(), f.y())) continue;
                    for (double[] q : LandMap.siteSquares(f)) rings.add(new double[] { q[0], q[1], q[2], q[3], 0xff000000 | f.kind().colour() });
                }
            }
        }
        return new Offers(List.copyOf(rings), java.util.Collections.unmodifiableMap(types));
    }

    /** Each offer's sites by type, one map per offer in the order given: the land office's rows (MWT2), CityLand.sitesOnByType()'s count on this world. */
    public List<java.util.Map<Resource, long[]>> types(CityLand land, List<LandParcel> parcels) {
        World world = world();
        List<java.util.Map<Resource, long[]>> out = new ArrayList<>();
        for (LandParcel p : parcels) {
            EnumMap<Resource, long[]> one = new EnumMap<>(Resource.class);
            for (Resource r : Resource.values()) {
                long[] sites = new long[r.typesOf().size()];
                if (sites.length > 0) land.fieldsOnByType(world, p.getX0(), p.getY0(), p.getX1(), p.getY1(), r, sites, new double[sites.length]);
                one.put(r, sites);
            }
            out.add(java.util.Collections.unmodifiableMap(one));
        }
        return List.copyOf(out);
    }

    /** The hatch's geometry. The linked ids were copied on the screen's thread with the land. */
    public LandMap.Islands islands(CityLand land, Set<Integer> unlinked) { return LandMap.unlinkedOn(world(), land, unlinked); }
}
