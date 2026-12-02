package ham.citybuildersim;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Set;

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
