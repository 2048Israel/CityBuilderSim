package ham.citybuildersim;

import java.util.ArrayList;
import java.util.BitSet;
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
        /** A separate bound for the world summaries and other reads the worker already makes for the counts. */
        private static final long CAPTURE_BYTES = 4L << 20;
        /** A separate bound for the sea tiles used in drawing the purchase's field pools. */
        private static final long FIELD_SEA_BYTES = 4L << 20;
        /** The most degree tiles considered for a single purchase area. */
        private static final int KEEP_TILES = 96;
        private static final List<String> TILED = List.of("sea", "lake", "landcover", "shallow", "depth",
                EarthData.SLOPE, EarthData.LANDMASS, "rivers", "lakes.small");
        private static final List<String> WHOLE = List.of("geology", "provinces", "landmasses", "slope.est");

        private record Warm(World.Key world, Ground area, BitSet cells, Map<Long, byte[]> terrain,
                            Map<Long, byte[]> sea, EarthData.PurchaseBlobs data) { }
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

        private static Map<Long, byte[]> terrain(EarthTerrain earth, Ground area, Map<Long, byte[]> old) {
            EarthData data = earth.data();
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
            return bytes;
        }

        private <T> T warm(World world, Ground area, BitSet cells, Supplier<T> counts) {
            EarthTerrain earth = world.earthTerrain();
            String identity = earth.data().identity();
            Warm before = ready;
            if (capture == null || !capture.identity.equals(identity)) {
                capture = new EarthData.PurchaseCapture(identity, CAPTURE_BYTES);
            }
            EarthData.PurchaseBlobs prior = before != null && before.data.identity().equals(identity) ? before.data : null;
            boolean sameWorld = prior != null && before.world.equals(world.key());
            boolean sameTerrain = sameWorld && before.area.covers(area);
            boolean sameFields = sameWorld && before.cells.equals(cells);
            int n = capture.bytes.size();
            EarthData.capturePurchaseBlobs(capture, () -> { world.build(); return null; });
            Map<Long, byte[]> terrain = sameTerrain ? before.terrain
                    : terrain(earth, area, prior == null ? Map.of() : prior.bytes());
            Map<Long, byte[]> sea = sameFields ? before.sea : fields(world, cells, prior, terrain);
            T answer = EarthData.capturePurchaseBlobs(capture, counts);
            if (!sameTerrain || !sameFields || capture.bytes.size() != n) {
                publish(world, sameTerrain ? before.area : area, cells, terrain, sea);
            }
            return answer;
        }

        private static Map<Long, byte[]> fields(World world, BitSet cells, EarthData.PurchaseBlobs prior,
                                                 Map<Long, byte[]> terrain) {
            String identity = world.earthTerrain().data().identity();
            Map<Long, byte[]> bytes = new HashMap<>(terrain);
            if (prior != null) prior.bytes().forEach(bytes::putIfAbsent);
            EarthData.PurchaseCapture sea = new EarthData.PurchaseCapture(identity, FIELD_SEA_BYTES, true);
            EarthData.capturePurchaseBlobs(new EarthData.PurchaseBlobs(identity, bytes), sea, () -> {
                world.warmPurchasePools(cells);
                return null;
            });
            return sea.bytes;
        }

        private void publish(World world, Ground area, BitSet cells, Map<Long, byte[]> terrain, Map<Long, byte[]> sea) {
            Map<Long, byte[]> bytes = new HashMap<>(terrain);
            sea.forEach(bytes::putIfAbsent);
            capture.bytes.forEach(bytes::putIfAbsent);
            EarthData.PurchaseBlobs blobs = new EarthData.PurchaseBlobs(capture.identity, bytes);
            ready = new Warm(world.key(), area, cells, terrain, sea, blobs);
        }

        private static int pin(EarthData data, String layer, int index, Map<Long, byte[]> old, Map<Long, byte[]> bytes, long left) {
            if (!data.has(layer) || left <= 0) return 0;
            EarthData.Layer l = data.layer(layer);
            long key = EarthData.blobKey(l, index);
            byte[] held = old.get(key);
            if (held == null) held = data.rawForPurchase(l, index);
            if (held == null || held.length > left) return 0;
            bytes.put(key, held);
            return held.length;
        }
    }

    /** Prepares the city's recount and offer refill before the worker publishes the rows or card. */
    public <T> T preparePurchase(CityLand land, List<Purchase.Ground> offers, Purchase purchase, Supplier<T> counts) {
        LandGrid grid = land.grid();
        Purchase.Ground area = new Purchase.Ground(grid.minX(), grid.minY(), grid.maxX(), grid.maxY());
        BitSet cells = new BitSet(World.CELLS * World.CELLS);
        for (LandGrid.Fill f : land.centreRects()) addCells(cells, new Purchase.Ground(f.x0(), f.y0(), f.x1(), f.y1()));
        for (CityLand.Purchase p : land.purchases()) addCells(cells, new Purchase.Ground(p.offer()));
        for (CityLand.PartField f : land.partFields()) if (f.cell() >= 0) cells.set(f.cell());
        for (Purchase.Ground offer : offers) {
            area = area.union(offer);
            addCells(cells, offer);
        }
        long pad = Math.max(World.CELL, 2L << land.level());
        return purchase.warm(world(), new Purchase.Ground(area.x0 - pad, area.y0 - pad, area.x1 + pad, area.y1 + pad), cells, counts);
    }

    private static void addCells(BitSet cells, Purchase.Ground box) {
        for (int cell : CityLand.cellsUnder(box.x0, box.y0, box.x1 - 1, box.y1 - 1)) cells.set(cell);
    }

    /** A plot's ground, its place, the sites beneath it and its landmass, all from one completed read. */
    public record Point(byte ground, String groundWords, List<String> earthWords, List<LandMap.FieldAt> fields, int landmass) {
        /** The card composed against the city and listing that are on show now; reads no file or world. */
        public List<String> words(CityLand land, LandMarket market, Landmasses lms, long x, long y, int most) { return words(land, market, lms, x, y, most, null); }

        /** ...with an offer's US$ in today's units (CUR1, LandMap.ownerWords()). */
        public List<String> words(CityLand land, LandMarket market, Landmasses lms, long x, long y, int most, MoneyReform reform) {
            LandMap.Pick p = LandMap.pick(land, market, x, y, ground);
            List<String> lines = new ArrayList<>();
            lines.add(groundWords);
            lines.add(LandMap.ownerWords(land, p, reform));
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
