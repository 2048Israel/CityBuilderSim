package ham.citybuildersim;

/**
 * The ground a bridge is surveyed over, read from the World and the city's land: the Earth's terrain, relief and landmass a
 * tile at a time, the city's ownership from the land's grid, and the linked set from the books by landmass.
 *
 * WHY THIS EXISTS. BridgeSurvey is a function of a small interface so that the harness can hand it a grid of its own
 * making; this is the interface's one reader of the real thing (ET6, spec-earth2-terrain 6.3: the model reads World and
 * CityLand, never the map). It reads nothing it does not need: a tile's relief and landmass only where the city owns dry
 * ground in it, and the landmass of a plot the data names none for is home's, as Landmasses counts it.
 *
 * WHY THE SEEDS ARE KEPT (AP13, Jerus 2026-12-06: slot 6 "very slow"). Each survey asked mayHold() - World.idsNear() - of
 * every tile the city owns, to find the few hundred that can hold the far landmass: at 119,808 owned tiles, past
 * EarthTerrain.IDS_KEPT's 100,000, the memory was cleared inside every pass and each survey drew every tile's window again,
 * about 1 s a survey, twelve to forty-two surveys a month. Now one pass finds the seed tiles of every landmass (Seeds),
 * kept by the game under the key its kept surveys have (Game.bridgeGround()), so a ground the key stamps pays it once.
 */
final class BridgeGround implements BridgeSurvey.Ground {

    private final World world;
    private final CityLand land;
    private final Landmasses landmasses;
    private final Seeds seeds;
    private final int[] ids = new int[World.TILE * World.TILE];
    private final int[] held = new int[World.TILE * World.TILE];

    /** How many seed passes have been made in this process (AP13): a harness reads that a ground the key stamps is passed over once. */
    static int seedPasses;

    /**
     * The seed tiles of every landmass a survey can seed from, found in one pass over ownedTiles() on the first ask and kept:
     * for each landmass off home the owned tiles whose window of cells (World.idsNear()) names it, in order - what mayHold()
     * says of each, so seedTiles() is BridgeSurvey.Ground.seedTilesOf() tile for tile. Empty until asked; kept by the game for
     * one ground (one key) and dropped when the key moves.
     */
    static final class Seeds {
        /**
         * Whether the pass was made. (PLN2 review) The owned tiles themselves are not kept: home's seeds, every owned tile, are
         * asked of the grid's tree when a survey of home's ground asks them (every landmass linked, Game.bridgeLandmass()'s
         * last choice), a survey that reads every one of those tiles' plots after. WHY: the pass kept a key an owned tile.
         */
        private boolean passed;
        private final java.util.HashMap<Integer, long[]> near = new java.util.HashMap<>();

        /** (PLN2 review) The tile keys kept, every list together: a harness's. */
        int tilesKept() {
            int n = 0;
            for (long[] l : near.values()) n += l.length;
            return n;
        }
    }

    /** (PLN2 review) The tile keys this ground's kept seeds hold (0 for a ground that keeps none): a harness's. */
    int seedTilesKept() { return seeds == null ? 0 : seeds.tilesKept(); }

    BridgeGround(World world, CityLand land, Landmasses landmasses) {
        this(world, land, landmasses, null);
    }

    /** A ground whose seed tiles are found once into `seeds` and read from there after (null: asked of every owned tile each time, as the interface does). */
    BridgeGround(World world, CityLand land, Landmasses landmasses, Seeds seeds) {
        this.world = world;
        this.land = land;
        this.landmasses = landmasses;
        this.seeds = seeds;
    }

    @Override public int home() { return landmasses.home(); }

    @Override public int[] linkedIds() { return landmasses.linkedIds(); }

    /**
     * Every tile the city owns some of, once each, ascending by key. (PLN2 review) Found down the grid's tree, each tile once,
     * into one array of keys sorted in place: WHY, a sorted set of boxed keys took some 90 bytes an owned tile, 150 MB for a
     * continent's 1.6 million tiles, for each pass.
     */
    @Override public long[] ownedTiles() {
        LandGrid grid = land.grid();
        long[] out = new long[64];
        int[] n = { 0 };
        long[][] into = { out };
        if (grid.ownedPlots() > 0) owned(grid, LandGrid.TOP, 0, 0, into, n);
        out = java.util.Arrays.copyOf(into[0], n[0]);
        java.util.Arrays.sort(out);
        return out;
    }

    private static void owned(LandGrid grid, int level, long bx, long by, long[][] into, int[] n) {
        if (grid.cover(level, bx, by) == LandGrid.NONE) return;
        if (level == 5) {
            if (n[0] == into[0].length) into[0] = java.util.Arrays.copyOf(into[0], n[0] * 2);
            into[0][n[0]++] = BridgeSurvey.key(bx, by);
            return;
        }
        for (int q = 0; q < 4; q++) owned(grid, level - 1, 2 * bx + (q & 1), 2 * by + (q >> 1), into, n);
    }

    /** A tile can hold dry ground of a landmass off home only where the landmass layer has a cell of it within the reach of the tile (World.idsNear(): a window of cells, no plot read); home's ground can lie anywhere. */
    @Override public boolean mayHold(long tx, long ty, int landmass) {
        int home = landmasses.home();
        if (landmass == home || landmass == 0 || home == 0) return true;
        if (world.nearOnlyByRegion(tx, ty, home)) return false;   // (PLN2) the region shows the window holds home's alone
        return java.util.Arrays.binarySearch(world.idsNear(tx, ty), landmass) >= 0;
    }

    /** The owned tiles that may hold the landmass (mayHold()), in order: from the kept Seeds, found in one pass on the first ask. */
    @Override public long[] seedTiles(int landmass) {
        if (seeds == null) return BridgeSurvey.Ground.seedTilesOf(this, landmass);
        if (!seeds.passed) pass(seeds);
        int home = landmasses.home();
        if (landmass == home || landmass == 0 || home == 0) return ownedTiles();
        long[] tiles = seeds.near.get(landmass);
        return tiles == null ? new long[0] : tiles;
    }

    /** The one pass: every owned tile's window of cells read once (idsNear() is each id once, ascending), the tile filed under each landmass it names but home, whose ground can lie anywhere: its seeds are every owned tile. */
    private void pass(Seeds into) {
        seedPasses++;
        long[] owned = ownedTiles();
        int home = landmasses.home();
        java.util.HashMap<Integer, long[]> lists = new java.util.HashMap<>();
        java.util.HashMap<Integer, Integer> counts = new java.util.HashMap<>();
        for (long tk : owned) {
            if (world.nearOnlyByRegion(tk >> 32, (int) tk, home)) continue;   // (PLN2) files the tile under no landmass
            for (int id : world.idsNear(tk >> 32, (int) tk)) {
                if (id == home) continue;
                int n = counts.getOrDefault(id, 0);
                long[] list = lists.get(id);
                if (list == null || n == list.length) lists.put(id, list = list == null ? new long[16] : java.util.Arrays.copyOf(list, n * 2));
                list[n] = tk;
                counts.put(id, n + 1);
            }
        }
        for (java.util.Map.Entry<Integer, long[]> e : lists.entrySet()) into.near.put(e.getKey(), java.util.Arrays.copyOf(e.getValue(), counts.get(e.getKey())));
        into.passed = true;
    }

    @Override public void tile(long tx, long ty, BridgeSurvey.Tile out) {
        out.clear();
        world.tileTerrain(tx, ty, out.cover);
        LandGrid grid = land.grid();
        if (grid.cover(5, tx, ty) == LandGrid.NONE) return;
        grid.tileHoldings(tx, ty, held);
        boolean anyDry = false;
        for (int i = 0; i < held.length; i++) {
            out.owned[i] = held[i] >= 0;
            anyDry |= out.owned[i] && World.dry(out.cover[i]);
        }
        if (!anyDry) return;
        world.tileRelief(tx, ty, out.relief);
        world.tileLandmass(tx, ty, ids);
        int home = landmasses.home();
        for (int i = 0; i < ids.length; i++) out.landmass[i] = ids[i] == 0 ? home : ids[i];
    }

    @Override public double depthM(long x, long y) { return world.depthAt(x, y); }
}
