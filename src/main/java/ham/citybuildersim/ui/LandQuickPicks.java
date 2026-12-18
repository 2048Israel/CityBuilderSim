package ham.citybuildersim.ui;

import ham.citybuildersim.CityLand;
import ham.citybuildersim.LandGrid;
import ham.citybuildersim.LandManager;
import ham.citybuildersim.LandMap;
import ham.citybuildersim.LandMarket;
import ham.citybuildersim.LandParcel;
import ham.citybuildersim.Landmasses;
import ham.citybuildersim.World;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The Land office's "Pick it for me" suggestions (LND1-B): up to three compact, 4-connected patches
 * of the cheapest linked dry land joined to the city, scaled to the city's buildable dry land.
 *
 * <p>Pure Java with no JavaFX dependency so {@code LandCheck} can exercise it directly and Earth
 * worlds can compute it off the FX thread on {@code MapView.QUICK_PICKS} using a frozen
 * {@link LandMarket.Quoter} and immutable {@link OfferSnap} records (never sharing live
 * {@link LandParcel} instances with worker threads).
 *
 * <p>Rules (REV-LND1-B #6, #7, #8, #12):
 * <ul>
 *   <li>Every individual block in every quick pick — both standalone blocks and every block inside a
 *       standing offer — must be predominantly dry ({@code >= 50%} dry plots), have usable buildable
 *       ground (flat or foothill), and lie wholly on linked landmasses ({@link Landmasses#linkedIds()}).
 *   <li>Wholly underwater squares, predominantly wet squares, ice-only squares, and unlinked island
 *       squares are never suggested. If no linked dry land borders the city, returns empty (never
 *       falls back to unlinked islands).
 *   <li>Scans the entire frontier with tile-cached terrain/landmass reads (no stride cap that could
 *       skip the only dry site), ranks candidate patches by their actual {@link #select} cost
 *       after frozen-offer substitution and live FX repricing, and requires strictly distinct sizes
 *       across the three slots where available.
 * </ul>
 */
public final class LandQuickPicks {

    /** Target dry area added, as a share of the city's linked buildable dry land: Small, Medium, Large. */
    static final double[] TARGET_SHARES = { 0.04, 0.10, 0.25 };

    /** Minimum blocks for each tier so small towns still get three distinct steps. */
    static final int[] MIN_BLOCKS = { 1, 3, 8 };

    /** Maximum blocks for each tier so very large cities stay snappy and readable on the map. */
    static final int[] MAX_BLOCKS = { 6, 14, 28 };

    /** Minimum dry plot fraction required for any individual block in an automatic quick pick. */
    static final double MIN_DRY_SHARE = 0.50;

    /** Maximum spaced single-block seeds tried in addition to all standing offers and component seeds. */
    private static final int MAX_SPACED_SEEDS = 24;

    /** Minimum Manhattan distance (in blocks) between spaced starting seeds. */
    private static final int SEED_SPACING = 2;

    /**
     * Immutable FX-thread snapshot of one standing offer from {@link LandMarket#getListing()} (REV-LND1-B #12).
     * Never shares live {@link LandParcel} objects (whose unlinked fields are mutated on FX by
     * {@code Landmasses.offerSplit}) with worker threads.
     */
    public record OfferSnap(
            int id,
            long x0,
            long y0,
            long x1,
            long y1,
            double km2,
            double dryKm2,
            double freshKm2,
            double seaKm2,
            double linkedBuildableKm2,
            double unlinkedDryKm2,
            double usd
    ) {
        public static OfferSnap of(LandParcel p) {
            return new OfferSnap(
                    p.getId(), p.getX0(), p.getY0(), p.getX1(), p.getY1(),
                    p.getKm2(), p.getDryKm2(), p.getKm2(CityLand.FRESH), p.getKm2(CityLand.SEA),
                    LandMarket.buildableKm2(p), p.getUnlinkedDryKm2(), p.getPriceUsd());
        }

        public static List<OfferSnap> snapshot(List<LandParcel> listing) {
            if (listing == null || listing.isEmpty()) return List.of();
            List<OfferSnap> out = new ArrayList<>(listing.size());
            for (LandParcel p : listing) if (p != null) out.add(of(p));
            return Collections.unmodifiableList(out);
        }
    }

    /**
     * One ready-to-lay quick pick. {@code blocks} are kept in connected growth order from the city
     * frontier outward; prices are in thousands of US dollars (same unit as {@link LandParcel#getPriceUsd()}).
     */
    public record Pick(
            List<Long> blocks,
            int level,
            double km2,
            double dryKm2,
            double freshKm2,
            double seaKm2,
            double buildableSqFt,
            double usd,
            List<long[]> rects
    ) {
        /** Dry area added, in square feet. */
        public double drySqFt() { return LandManager.sqFt(dryKm2); }

        /** Usable buildable dry area added, in square kilometres (falls back to dryKm2 when buildable is unmeasured). */
        public double usableKm2() { return buildableSqFt > 1e-3 ? LandManager.km2(buildableSqFt) : dryKm2; }

        /** Local-currency price at the given exchange rate (local per USD). */
        public double localPrice(double rate) { return usd * rate; }

        /** Number of map blocks in this pick. */
        public int blockCount() { return blocks.size(); }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Pick p)) return false;
            if (level != p.level || Double.compare(km2, p.km2) != 0 || Double.compare(dryKm2, p.dryKm2) != 0
                    || Double.compare(freshKm2, p.freshKm2) != 0 || Double.compare(seaKm2, p.seaKm2) != 0
                    || Double.compare(buildableSqFt, p.buildableSqFt) != 0 || Double.compare(usd, p.usd) != 0
                    || !blocks.equals(p.blocks) || rects.size() != p.rects.size()) return false;
            for (int i = 0; i < rects.size(); i++) {
                if (!Arrays.equals(rects.get(i), p.rects.get(i))) return false;
            }
            return true;
        }

        @Override
        public int hashCode() {
            int h = Objects.hash(blocks, level, km2, dryKm2, freshKm2, seaKm2, buildableSqFt, usd);
            for (long[] r : rects) h = 31 * h + Arrays.hashCode(r);
            return h;
        }
    }

    /**
     * Worker-measured quick-pick candidate pool (REV-LND1-B r2 #1): holds immutable terrain/area geometry,
     * frozen standing-offer totals, and {@link LandMarket.MeasuredQuote} draft geometry so the FX thread
     * can reprice every candidate and re-rank against frozen standing offers on any month or price move
     * with zero Earth file I/O.
     */
    public static final class Plan {
        static final Plan EMPTY = new Plan(new double[TARGET_SHARES.length], List.of(List.of(), List.of(), List.of()));

        private final double[] targetDryKm2;
        private final List<List<Candidate>> tierCandidates;

        private Plan(double[] targetDryKm2, List<List<Candidate>> tierCandidates) {
            this.targetDryKm2 = targetDryKm2;
            this.tierCandidates = tierCandidates;
        }
    }

    /** One measured candidate patch (frozen standing-offer portion + MeasuredQuote draft rectangles for live FX repricing). */
    private record Candidate(
            Set<Long> blockSet,
            List<Long> blocks,
            int level,
            double km2,
            double dryKm2,
            double freshKm2,
            double seaKm2,
            double buildableSqFt,
            double usableKm2,
            double frozenOfferUsd,
            double workerDraftUsd,
            List<LandMarket.MeasuredQuote> draftQuotes,
            List<long[]> rects,
            long firstBlock
    ) { }

    /** Exact plot-level terrain and landmass eligibility for one block. */
    private record BlockStats(long totalUnowned, long dryPlots, long linkedDryPlots, long unlinkedDryPlots, long linkedBuildablePlots) {
        boolean eligible() {
            return totalUnowned > 0
                    && dryPlots > 0
                    && linkedDryPlots > 0
                    && unlinkedDryPlots == 0
                    && dryPlots >= totalUnowned * MIN_DRY_SHARE - 1e-9
                    && linkedBuildablePlots > 0;
        }
    }

    private record BlockInfo(
            long key,
            long bx,
            long by,
            double km2,
            double dryKm2,
            double buildableKm2,
            double usd,
            double unitCost
    ) { }

    /** An eligible standing dry offer represented as its exact whole-block group at its frozen listed price. */
    private record OfferGroup(
            List<Long> blocks,
            Set<Long> blockSet,
            double cx,
            double cy,
            double dryKm2,
            double buildableKm2,
            double usd,
            boolean touchesFrontier,
            double unitCost,
            long sortKey
    ) { }

    /** A candidate starting seed on the city frontier: either a single eligible dry block or an eligible dry standing offer. */
    private record Seed(
            List<Long> blocks,
            double cx,
            double cy,
            double dryKm2,
            double buildableKm2,
            double usd,
            double unitCost,
            long sortKey
    ) { }

    /** Per-compute tile cache so terrain, relief and landmass tiles are read from World at most once. */
    private static final class TileScan {
        private static final int T = World.TILE;
        private static final int N = T * T;

        private final World world;
        private final boolean hasLandmasses;
        private final boolean hasRelief;
        private final int home;
        private final Set<Integer> linked;
        private final Map<Long, TileData> tiles = new HashMap<>();
        private final Map<Long, BlockStats> blockCache = new HashMap<>();
        private final boolean[] ownedScratch = new boolean[N];

        private record TileData(byte[] terrain, byte[] relief, int[] landmass) { }

        TileScan(World world, int home, Set<Integer> linked) {
            this.world = world;
            this.hasLandmasses = world != null && world.hasLandmasses();
            this.hasRelief = world != null && world.isEarth();
            this.home = home;
            this.linked = linked == null ? Set.of() : linked;
        }

        private TileData tile(long tx, long ty) {
            long k = (tx << 32) ^ (ty & 0xffffffffL);
            TileData d = tiles.get(k);
            if (d != null) return d;
            byte[] ter = new byte[N];
            world.tileTerrain(tx, ty, ter);
            byte[] rel = null;
            if (hasRelief) {
                rel = new byte[N];
                world.tileRelief(tx, ty, rel);
            }
            int[] lm = null;
            if (hasLandmasses) {
                lm = new int[N];
                world.tileLandmass(tx, ty, lm);
            }
            d = new TileData(ter, rel, lm);
            tiles.put(k, d);
            return d;
        }

        BlockStats inspectBlock(CityLand land, int level, long key) {
            BlockStats cached = blockCache.get(key);
            if (cached != null) return cached;
            if (world == null || (hasLandmasses && linked.isEmpty())) {
                BlockStats empty = new BlockStats(0, 0, 0, 0, 0);
                blockCache.put(key, empty);
                return empty;
            }
            long[] r = LandMap.blockRect(level, key);
            long x0 = Math.max(0, r[0]), y0 = Math.max(0, r[1]);
            long x1 = Math.min(World.SIDE, r[2]), y1 = Math.min(World.SIDE, r[3]);
            LandGrid grid = land.grid();
            long totalUnowned = 0, dry = 0, linkedDry = 0, unlinkedDry = 0, linkedBuild = 0;
            long ty0 = Math.floorDiv(y0, T), ty1 = Math.floorDiv(y1 - 1, T);
            long tx0 = Math.floorDiv(x0, T), tx1 = Math.floorDiv(x1 - 1, T);
            for (long ty = ty0; ty <= ty1; ty++) {
                int j0 = (int) (Math.max(y0, ty * T) - ty * T);
                int j1 = (int) (Math.min(y1, (ty + 1) * T) - ty * T);
                for (long tx = tx0; tx <= tx1; tx++) {
                    int cov = grid.cover(5, tx, ty);
                    if (cov == LandGrid.ALL) continue;
                    TileData td = tile(tx, ty);
                    if (cov == LandGrid.SOME) grid.tileFlags(tx, ty, ownedScratch);
                    int i0 = (int) (Math.max(x0, tx * T) - tx * T);
                    int i1 = (int) (Math.min(x1, (tx + 1) * T) - tx * T);
                    for (int j = j0; j < j1; j++) {
                        int row = j * T;
                        for (int i = i0; i < i1; i++) {
                            int at = row + i;
                            if (cov == LandGrid.SOME && ownedScratch[at]) continue;
                            totalUnowned++;
                            if (!World.dry(td.terrain[at])) continue;
                            dry++;
                            boolean isLinked = true;
                            if (hasLandmasses) {
                                int id = td.landmass[at] == 0 ? home : td.landmass[at];
                                isLinked = linked.contains(id);
                            }
                            if (isLinked) {
                                linkedDry++;
                                if (!hasRelief || td.relief[at] == World.FLAT || td.relief[at] == World.FOOTHILL) {
                                    linkedBuild++;
                                }
                            } else {
                                unlinkedDry++;
                            }
                        }
                    }
                }
            }
            BlockStats stats = new BlockStats(totalUnowned, dry, linkedDry, unlinkedDry, linkedBuild);
            blockCache.put(key, stats);
            return stats;
        }
    }

    private LandQuickPicks() { }

    /** Captures the linked landmass IDs of a {@link LandManager} as an immutable set on the caller's thread. */
    public static Set<Integer> linkedIdsOf(LandManager manager) {
        if (manager == null || manager.getLandmasses() == null) return Set.of();
        int[] ids = manager.getLandmasses().linkedIds();
        if (ids == null || ids.length == 0) return Set.of();
        Set<Integer> out = new HashSet<>(ids.length * 2);
        for (int id : ids) out.add(id);
        return Collections.unmodifiableSet(out);
    }

    /**
     * Convenience entry point on a live {@link LandManager} (used on generated worlds and by headless checks).
     * Never call on the FX thread for an Earth world; use {@link #search} on a worker thread plus
     * {@link #select(Plan, LandMarket)} on the FX thread instead.
     */
    public static List<Pick> compute(LandManager manager) {
        if (manager == null || manager.getCityLand() == null || manager.getMarket() == null) return List.of();
        Plan plan = search(manager);
        return select(plan, manager.getMarket());
    }

    /** Builds a reusable {@link Plan} from a live {@link LandManager} (generated worlds / headless checks). */
    public static Plan search(LandManager manager) {
        if (manager == null || manager.getCityLand() == null || manager.getMarket() == null) return Plan.EMPTY;
        CityLand land = manager.getCityLand();
        LandMarket market = manager.getMarket();
        LandMarket.Quoter quoter = market.quoter();
        if (quoter == null) return Plan.EMPTY;
        Landmasses lms = manager.getLandmasses();
        int home = lms == null ? 0 : lms.home();
        Set<Integer> linked = linkedIdsOf(manager);
        List<OfferSnap> offers = OfferSnap.snapshot(market.getListing());
        return search(land, quoter, market.getLevel(), manager.getLinkedBuildableDrySqFt(), home, linked, offers);
    }

    /**
     * Computes up to three compact, 4-connected, cheapest linked dry-land quick picks from a frozen
     * {@link CityLand}, {@link LandMarket.Quoter}, linked landmass set, and immutable {@link OfferSnap} list.
     * Safe on any worker thread.
     */
    public static List<Pick> compute(CityLand land, LandMarket.Quoter quoter, int level,
                                     double linkedBuildableSqFt, int homeLandmass,
                                     Set<Integer> linkedLandmasses, List<OfferSnap> listing) {
        return select(search(land, quoter, level, linkedBuildableSqFt, homeLandmass, linkedLandmasses, listing), null);
    }

    /**
     * Worker-thread candidate search (REV-LND1-B r2 #1, #2): scans the full frontier, builds candidate
     * patches and distinct-size extensions for all three tiers, and measures every unique draft rectangle
     * into {@link LandMarket.MeasuredQuote} so {@link #select(Plan, LandMarket)} can reprice and re-rank
     * live on the FX thread with zero Earth I/O.
     */
    public static Plan search(CityLand land, LandMarket.Quoter quoter, int level,
                              double linkedBuildableSqFt, int homeLandmass,
                              Set<Integer> linkedLandmasses, List<OfferSnap> listing) {
        if (land == null || quoter == null || level < 0 || land.grid().ownedPlots() <= 0) return Plan.EMPTY;
        List<Long> frontier = frontierBlocks(land, level);
        if (frontier.isEmpty()) return Plan.EMPTY;
        Set<Long> frontierSet = new HashSet<>(frontier);

        World world = land.key() == null ? null : World.of(land.key());
        TileScan scan = new TileScan(world, homeLandmass, linkedLandmasses);
        if (scan.hasLandmasses && (linkedLandmasses == null || linkedLandmasses.isEmpty())) return Plan.EMPTY;

        List<OfferSnap> standing = listing == null ? List.of() : listing;
        List<OfferGroup> dryOffers = buildDryOffers(land, level, standing, frontierSet, scan);

        // Scan EVERY frontier block with fast tile-cached terrain/landmass inspection (no stride cap!).
        Map<Long, BlockInfo> blockCache = new HashMap<>();
        List<BlockInfo> dryFrontier = new ArrayList<>();
        for (long key : frontier) {
            BlockInfo info = quoteEligibleBlock(land, quoter, level, key, scan, blockCache);
            if (info != null) dryFrontier.add(info);
        }
        if (dryFrontier.isEmpty() && dryOffers.isEmpty()) return Plan.EMPTY;

        // Build broad seed set: every eligible frontier standing offer + cheapest block in every
        // connected frontier dry component + top spaced & unspaced cheap dry frontier blocks.
        List<Seed> seeds = buildSeeds(dryOffers, dryFrontier);
        if (seeds.isEmpty()) return Plan.EMPTY;

        double ownedBuildableKm2 = Math.max(0.0, LandManager.km2(linkedBuildableSqFt));
        double[] targets = new double[TARGET_SHARES.length];
        List<List<Candidate>> byTier = new ArrayList<>(TARGET_SHARES.length);
        Map<Set<Long>, Candidate> measuredCache = new HashMap<>();

        for (int tier = 0; tier < TARGET_SHARES.length; tier++) {
            double targetDryKm2 = ownedBuildableKm2 * TARGET_SHARES[tier];
            targets[tier] = targetDryKm2;
            int minBlocks = MIN_BLOCKS[tier];
            int maxBlocks = MAX_BLOCKS[tier];

            Map<Set<Long>, List<Long>> uniqueCandidates = new HashMap<>();
            // 1. Direct standing offers that touch the frontier and fit this tier's cap.
            for (OfferGroup og : dryOffers) {
                if (!og.touchesFrontier() || og.blocks().size() > maxBlocks + 2) continue;
                uniqueCandidates.putIfAbsent(og.blockSet(), og.blocks());
            }
            // 2. Grow from every seed (recording exact grown patch + any step hitting minBlocks).
            for (Seed seed : seeds) {
                if (seed.blocks().size() > maxBlocks + 2) continue;
                List<List<Long>> grownList = growPatch(land, quoter, level, seed, targetDryKm2, minBlocks, maxBlocks,
                        dryOffers, scan, blockCache);
                for (List<Long> cand : grownList) {
                    if (cand.isEmpty()) continue;
                    Set<Long> asSet = new HashSet<>(cand);
                    uniqueCandidates.putIfAbsent(asSet, cand);
                }
            }
            // 3. Also grow strictly larger (+1 block) extensions from every eligible frontier standing offer
            //    so if two identical-area standing offers tie at the top, a strictly larger connected runner-up
            //    is always pre-measured in the Plan (REV-LND1-B r2 #2).
            if (tier > 0) {
                for (OfferGroup og : dryOffers) {
                    if (!og.touchesFrontier() || og.blocks().size() >= maxBlocks) continue;
                    Seed base = new Seed(og.blocks(), og.cx(), og.cy(), og.dryKm2(), og.buildableKm2(),
                            og.usd(), og.unitCost(), og.sortKey());
                    int wantMin = Math.max(minBlocks, og.blocks().size() + 1);
                    double wantDry = Math.max(targetDryKm2, og.dryKm2() * 1.15);
                    List<List<Long>> extended = growPatch(land, quoter, level, base, wantDry, wantMin, maxBlocks,
                            dryOffers, scan, blockCache);
                    for (List<Long> cand : extended) {
                        if (cand.isEmpty()) continue;
                        Set<Long> asSet = new HashSet<>(cand);
                        uniqueCandidates.putIfAbsent(asSet, cand);
                    }
                }
            }

            List<Candidate> tierList = new ArrayList<>(uniqueCandidates.size());
            for (Map.Entry<Set<Long>, List<Long>> entry : uniqueCandidates.entrySet()) {
                Set<Long> keySet = entry.getKey();
                Candidate cand = measuredCache.computeIfAbsent(keySet,
                        k -> measureCandidate(land, new LinkedHashSet<>(entry.getValue()), level, quoter, standing));
                if (cand != null && cand.dryKm2() > 1e-9 && cand.usableKm2() > 1e-9) {
                    tierList.add(cand);
                }
            }
            byTier.add(Collections.unmodifiableList(tierList));
        }
        return new Plan(targets, Collections.unmodifiableList(byTier));
    }

    /**
     * FX-thread selection and live repricing (REV-LND1-B r2 #1, #2): reprices every candidate's draft
     * rectangles at {@code market}'s exact current month, ground price, US price level, and seller factors
     * via {@link LandMarket#priceQuote(LandMarket.MeasuredQuote)} (zero Earth file I/O), re-ranks against
     * frozen standing offers, and picks up to three strictly distinct sizes where available.
     */
    public static List<Pick> select(Plan plan, LandMarket market) {
        if (plan == null || plan.tierCandidates.isEmpty()) return List.of();
        Map<Candidate, Pick> repriced = new HashMap<>();
        List<Pick> out = new ArrayList<>(TARGET_SHARES.length);
        Set<Set<Long>> seenSets = new HashSet<>();

        for (int tier = 0; tier < plan.tierCandidates.size(); tier++) {
            List<Candidate> cands = plan.tierCandidates.get(tier);
            if (cands.isEmpty()) continue;
            double targetDryKm2 = plan.targetDryKm2[tier];
            int minBlocks = MIN_BLOCKS[tier];

            List<ScoredPick> scored = new ArrayList<>(cands.size());
            for (Candidate c : cands) {
                Pick priced = repriced.computeIfAbsent(c, k -> repriceCandidate(k, market));
                if (priced == null || priced.dryKm2() <= 1e-9 || priced.usableKm2() <= 1e-9) continue;
                boolean met = priced.blockCount() >= minBlocks && priced.dryKm2() >= targetDryKm2;
                double actualRate = priced.usd() / priced.usableKm2();
                double score = met ? actualRate : (1e9 / Math.max(1e-6, priced.dryKm2())) + actualRate;
                scored.add(new ScoredPick(c.blockSet(), priced, met, score, c.firstBlock()));
            }

            // Rank by met (true first), then LIVE actual paid price per usable dry km2, then deterministic tie-break.
            scored.sort((a, b) -> {
                if (a.met() != b.met()) return a.met() ? -1 : 1;
                double tol = Double.isFinite(a.score()) && Double.isFinite(b.score())
                        ? 1e-9 * Math.max(Math.abs(a.score()), Math.abs(b.score())) : 0;
                if (Math.abs(a.score() - b.score()) > tol) return Double.compare(a.score(), b.score());
                int cmpCount = Integer.compare(a.pick().blockCount(), b.pick().blockCount());
                if (cmpCount != 0) return cmpCount;
                return Long.compare(a.firstBlock(), b.firstBlock());
            });

            // Require strictly distinct sizes (block count, dry area, and rendered area label) where available (REV-LND1-B r2 #2).
            for (ScoredPick cand : scored) {
                if (!seenSets.contains(cand.blockSet()) && distinctSize(cand.pick(), out)) {
                    seenSets.add(cand.blockSet());
                    out.add(cand.pick());
                    break;
                }
            }
        }

        // Keep strictly increasing by dry area so the three buttons always read left-to-right small -> large.
        out.sort(Comparator.comparingDouble(Pick::dryKm2).thenComparingInt(Pick::blockCount));
        return Collections.unmodifiableList(out);
    }

    /** True when {@code cand} has a strictly distinct size (block count, dry area, and displayed label) from every pick already chosen. */
    private static boolean distinctSize(Pick cand, List<Pick> chosen) {
        String candLabel = LandManager.areaWords(cand.drySqFt());
        for (Pick p : chosen) {
            if (p.blockCount() == cand.blockCount()) return false;
            double scale = Math.max(p.dryKm2(), cand.dryKm2());
            if (Math.abs(p.dryKm2() - cand.dryKm2()) <= 1e-6 * scale) return false;
            if (candLabel.equals(LandManager.areaWords(p.drySqFt()))) return false;
        }
        return true;
    }

    private static Pick repriceCandidate(Candidate c, LandMarket market) {
        double draftUsd = 0;
        if (!c.draftQuotes().isEmpty()) {
            if (market == null) {
                draftUsd = c.workerDraftUsd();
            } else {
                for (LandMarket.MeasuredQuote mq : c.draftQuotes()) {
                    LandParcel priced = market.priceQuote(mq);
                    if (priced == null) return null;
                    draftUsd += priced.getPriceUsd();
                }
            }
        }
        return new Pick(c.blocks(), c.level(), c.km2(), c.dryKm2(), c.freshKm2(), c.seaKm2(),
                c.buildableSqFt(), c.frozenOfferUsd() + draftUsd, c.rects());
    }

    private record ScoredPick(Set<Long> blockSet, Pick pick, boolean met, double score, long firstBlock) { }

    /**
     * Converts eligible dry standing offers into atomic block groups at their frozen listed prices,
     * verifying BOTH the exact {@link LandMap.Picks} whole-offer rule AND that EVERY single block
     * inside the offer is eligible linked predominantly-dry buildable ground (REV-LND1-B #6, #7).
     */
    private static List<OfferGroup> buildDryOffers(CityLand land, int level, List<OfferSnap> standing,
                                                   Set<Long> frontierSet, TileScan scan) {
        if (standing.isEmpty()) return List.of();
        LandGrid grid = land.grid();
        List<OfferGroup> out = new ArrayList<>();
        for (OfferSnap o : standing) {
            if (o.dryKm2() <= 1e-9 || o.km2() <= 1e-9 || o.linkedBuildableKm2() <= 1e-9 || o.unlinkedDryKm2() > 1e-9) {
                continue;
            }
            Set<Long> met = parcelBlocks(land, o.x0(), o.y0(), o.x1(), o.y1(), level);
            if (met.isEmpty() || !isSingleConnected(met)) continue;
            boolean whole = true;
            boolean touchesFrontier = false;
            double sx = 0, sy = 0;
            long minKey = Long.MAX_VALUE;
            for (long k : met) {
                // Every single block in the offer must individually be eligible (no wholly underwater or wet blocks!).
                if (!scan.inspectBlock(land, level, k).eligible()) {
                    whole = false;
                    break;
                }
                long[] r = LandMap.blockRect(level, k);
                long x0 = Math.max(r[0], o.x0()), y0 = Math.max(r[1], o.y0());
                long x1 = Math.min(r[2], o.x1()), y1 = Math.min(r[3], o.y1());
                long inside = x0 < x1 && y0 < y1 ? grid.unowned(x0, y0, x1, y1) : 0;
                if (grid.unowned(r[0], r[1], r[2], r[3]) != inside) {
                    whole = false;
                    break;
                }
                if (frontierSet.contains(k)) touchesFrontier = true;
                sx += LandMap.blockX(k);
                sy += LandMap.blockY(k);
                if (k < minKey) minKey = k;
            }
            if (!whole) continue;
            double unitCost = o.usd() / Math.max(1e-12, o.linkedBuildableKm2());
            List<Long> ordered = orderFromFrontier(met, frontierSet);
            out.add(new OfferGroup(ordered, Set.copyOf(met), sx / met.size(), sy / met.size(),
                    o.dryKm2(), o.linkedBuildableKm2(), o.usd(), touchesFrontier, unitCost, minKey));
        }
        return out;
    }

    /** True when {@code blocks} form a single 4-connected component (empty or singleton is trivially connected). */
    public static boolean isSingleConnected(Set<Long> blocks) {
        if (blocks == null || blocks.size() <= 1) return true;
        Set<Long> seen = new HashSet<>(blocks.size() * 2);
        ArrayDeque<Long> q = new ArrayDeque<>();
        long first = blocks.iterator().next();
        seen.add(first);
        q.add(first);
        while (!q.isEmpty()) {
            long k = q.poll();
            long bx = LandMap.blockX(k), by = LandMap.blockY(k);
            for (long n : new long[] {
                    LandMap.blockKey(bx, by - 1), LandMap.blockKey(bx + 1, by),
                    LandMap.blockKey(bx, by + 1), LandMap.blockKey(bx - 1, by) }) {
                if (blocks.contains(n) && seen.add(n)) q.add(n);
            }
        }
        return seen.size() == blocks.size();
    }

    /** Orders a block group in 4-connected BFS order starting from frontier blocks when available. */
    private static List<Long> orderFromFrontier(Set<Long> met, Set<Long> frontierSet) {
        List<Long> sorted = new ArrayList<>(met);
        Collections.sort(sorted);
        List<Long> out = new ArrayList<>(met.size());
        Set<Long> seen = new HashSet<>();
        ArrayDeque<Long> q = new ArrayDeque<>();
        for (long k : sorted) {
            if (frontierSet.contains(k) && seen.add(k)) q.add(k);
        }
        if (q.isEmpty() && !sorted.isEmpty() && seen.add(sorted.get(0))) q.add(sorted.get(0));
        while (!q.isEmpty()) {
            long k = q.poll();
            out.add(k);
            long bx = LandMap.blockX(k), by = LandMap.blockY(k);
            long[] around = { LandMap.blockKey(bx, by - 1), LandMap.blockKey(bx + 1, by),
                    LandMap.blockKey(bx, by + 1), LandMap.blockKey(bx - 1, by) };
            for (long n : around) if (met.contains(n) && seen.add(n)) q.add(n);
        }
        for (long k : sorted) if (seen.add(k)) out.add(k);
        return Collections.unmodifiableList(out);
    }

    /**
     * Collects all free blocks on the city's frontier at {@code level}, in deterministic order.
     */
    static List<Long> frontierBlocks(CityLand land, int level) {
        LandGrid grid = land.grid();
        long b = 1L << level;
        long maxIdx = (World.SIDE >> level) - 1;
        long bx0 = Math.max(0, Math.floorDiv(grid.minX(), b) - 1);
        long bx1 = Math.min(maxIdx, Math.floorDiv(grid.maxX() - 1, b) + 1);
        long by0 = Math.max(0, Math.floorDiv(grid.minY(), b) - 1);
        long by1 = Math.min(maxIdx, Math.floorDiv(grid.maxY() - 1, b) + 1);

        List<Long> out = new ArrayList<>();
        long area = (bx1 - bx0 + 1) * (by1 - by0 + 1);
        if (area <= 4096) {
            for (long by = by0; by <= by1; by++) {
                for (long bx = bx0; bx <= bx1; bx++) {
                    if (grid.cover(level, bx, by) == LandGrid.ALL) continue;
                    long key = LandMap.blockKey(bx, by);
                    if (LandMap.pickable(land, level, key, Set.of(), List.of())) out.add(key);
                }
            }
            return out;
        }

        // Large perimeter fallback: collect blocks touching any owned leaf boundary.
        Set<Long> candidates = new HashSet<>();
        grid.leaves((leafLevel, x, y, holding) -> {
            long size = 1L << leafLevel;
            long lx0 = Math.max(0, Math.floorDiv(x, b));
            long lx1 = Math.min(maxIdx, Math.floorDiv(x + size - 1, b));
            long ly0 = Math.max(0, Math.floorDiv(y, b));
            long ly1 = Math.min(maxIdx, Math.floorDiv(y + size - 1, b));
            for (long bx = lx0; bx <= lx1; bx++) {
                addIfFree(grid, level, maxIdx, bx, ly0, candidates);
                addIfFree(grid, level, maxIdx, bx, ly1, candidates);
                addIfFree(grid, level, maxIdx, bx, ly0 - 1, candidates);
                addIfFree(grid, level, maxIdx, bx, ly1 + 1, candidates);
            }
            for (long by = ly0; by <= ly1; by++) {
                addIfFree(grid, level, maxIdx, lx0, by, candidates);
                addIfFree(grid, level, maxIdx, lx1, by, candidates);
                addIfFree(grid, level, maxIdx, lx0 - 1, by, candidates);
                addIfFree(grid, level, maxIdx, lx1 + 1, by, candidates);
            }
        });
        List<Long> sorted = new ArrayList<>(candidates);
        Collections.sort(sorted);
        for (long key : sorted) {
            if (LandMap.pickable(land, level, key, Set.of(), List.of())) out.add(key);
        }
        return out;
    }

    /** Returns the block keys at {@code level} covering the free ground of {@code parcel}. */
    public static Set<Long> parcelBlocks(CityLand land, LandParcel parcel, int level) {
        if (land == null || parcel == null || level < 0) return Set.of();
        return parcelBlocks(land, parcel.getX0(), parcel.getY0(), parcel.getX1(), parcel.getY1(), level);
    }

    private static Set<Long> parcelBlocks(CityLand land, long x0, long y0, long x1, long y1, int level) {
        if (land == null || level < 0) return Set.of();
        long b = 1L << level;
        LinkedHashSet<Long> out = new LinkedHashSet<>();
        for (double[] c : LandMap.freeCells(land, x0, y0, x1, y1)) {
            long bx0 = Math.floorDiv((long) c[0], b), bx1 = Math.floorDiv((long) c[2] - 1, b);
            long by0 = Math.floorDiv((long) c[1], b), by1 = Math.floorDiv((long) c[3] - 1, b);
            for (long by = by0; by <= by1; by++) {
                for (long bx = bx0; bx <= bx1; bx++) {
                    out.add(LandMap.blockKey(bx, by));
                }
            }
        }
        return out;
    }

    private static void addIfFree(LandGrid grid, int level, long maxIdx, long bx, long by, Set<Long> out) {
        if (bx < 0 || by < 0 || bx > maxIdx || by > maxIdx) return;
        if (grid.cover(level, bx, by) != LandGrid.ALL) out.add(LandMap.blockKey(bx, by));
    }

    /**
     * Selects broad starting seeds: every eligible frontier standing offer, the cheapest block from
     * every 4-connected dry frontier component, plus top spaced and absolute-cheapest blocks.
     */
    private static List<Seed> buildSeeds(List<OfferGroup> dryOffers, List<BlockInfo> dryFrontier) {
        List<Seed> seeds = new ArrayList<>();
        Set<Set<Long>> used = new HashSet<>();

        // 1. Every eligible frontier standing offer (up to 24).
        List<OfferGroup> sortedOffers = new ArrayList<>();
        for (OfferGroup og : dryOffers) if (og.touchesFrontier()) sortedOffers.add(og);
        sortedOffers.sort(Comparator.comparingDouble(OfferGroup::unitCost).thenComparingLong(OfferGroup::sortKey));
        for (OfferGroup og : sortedOffers) {
            if (used.add(og.blockSet())) {
                seeds.add(new Seed(og.blocks(), og.cx(), og.cy(), og.dryKm2(), og.buildableKm2(),
                        og.usd(), og.unitCost(), og.sortKey()));
            }
        }

        // 2. Cheapest dry block from each 4-connected component of eligible frontier blocks.
        Map<Long, BlockInfo> byKey = new HashMap<>(dryFrontier.size() * 2);
        for (BlockInfo b : dryFrontier) byKey.put(b.key(), b);
        Set<Long> visited = new HashSet<>();
        List<BlockInfo> sortedBlocks = new ArrayList<>(dryFrontier);
        sortedBlocks.sort(Comparator.comparingDouble(BlockInfo::unitCost).thenComparingLong(BlockInfo::key));

        for (BlockInfo b : sortedBlocks) {
            if (!visited.add(b.key())) continue;
            // Flood component so we take this component's cheapest block (which is `b` since sorted!).
            ArrayDeque<Long> q = new ArrayDeque<>();
            q.add(b.key());
            while (!q.isEmpty()) {
                long cur = q.poll();
                long cx = LandMap.blockX(cur), cy = LandMap.blockY(cur);
                for (long n : new long[] {
                        LandMap.blockKey(cx, cy - 1), LandMap.blockKey(cx + 1, cy),
                        LandMap.blockKey(cx, cy + 1), LandMap.blockKey(cx - 1, cy) }) {
                    if (byKey.containsKey(n) && visited.add(n)) q.add(n);
                }
            }
            Set<Long> singleton = Set.of(b.key());
            if (used.add(singleton)) {
                seeds.add(new Seed(List.of(b.key()), b.bx(), b.by(), b.dryKm2(), b.buildableKm2(),
                        b.usd(), b.unitCost(), b.key()));
            }
        }

        // 3. Top spaced cheap single-block seeds across the whole frontier (plus top 6 absolute cheapest).
        int added = 0;
        for (int i = 0; i < sortedBlocks.size() && added < MAX_SPACED_SEEDS; i++) {
            BlockInfo b = sortedBlocks.get(i);
            Set<Long> singleton = Set.of(b.key());
            if (used.contains(singleton)) continue;
            boolean accept = i < 6;
            if (!accept) {
                accept = true;
                for (Seed s : seeds) {
                    if (s.blocks().size() == 1 && Math.abs(b.bx() - s.cx()) + Math.abs(b.by() - s.cy()) < SEED_SPACING) {
                        accept = false;
                        break;
                    }
                }
            }
            if (accept && used.add(singleton)) {
                seeds.add(new Seed(List.of(b.key()), b.bx(), b.by(), b.dryKm2(), b.buildableKm2(),
                        b.usd(), b.unitCost(), b.key()));
                added++;
            }
        }

        seeds.sort(Comparator.comparingDouble(Seed::unitCost).thenComparingLong(Seed::sortKey));
        return seeds;
    }

    /**
     * Grows a compact 4-connected patch of eligible linked dry blocks starting from {@code seed}.
     * Returns the final grown patch (plus an alternate snapshot when crossing {@code minBlocks}
     * before a large standing offer jump so runner-ups remain available).
     */
    private static List<List<Long>> growPatch(CityLand land, LandMarket.Quoter quoter, int level, Seed seed,
                                              double targetDryKm2, int minBlocks, int maxBlocks,
                                              List<OfferGroup> dryOffers, TileScan scan, Map<Long, BlockInfo> cache) {
        long maxIdx = (World.SIDE >> level) - 1;
        LandGrid grid = land.grid();

        LinkedHashSet<Long> patch = new LinkedHashSet<>(seed.blocks());
        double drySum = seed.dryKm2();
        double sumX = 0, sumY = 0;
        for (long k : seed.blocks()) {
            sumX += LandMap.blockX(k);
            sumY += LandMap.blockY(k);
        }

        Set<Long> candidates = new LinkedHashSet<>();
        for (long k : seed.blocks()) {
            addEligibleNeighbours(land, quoter, level, maxIdx, grid, LandMap.blockX(k), LandMap.blockY(k), patch,
                    scan, cache, candidates);
        }

        List<List<Long>> variants = new ArrayList<>(2);
        while (patch.size() < maxBlocks && (patch.size() < minBlocks || drySum < targetDryKm2)) {
            double cx = sumX / patch.size();
            double cy = sumY / patch.size();

            BlockInfo bestBlock = null;
            OfferGroup bestOffer = null;
            double bestScore = Double.POSITIVE_INFINITY;
            long bestTie = Long.MAX_VALUE;

            // Consider adjacent eligible dry standing offers (atomic groups at their frozen listed price).
            for (OfferGroup og : dryOffers) {
                if (patch.size() + og.blocks().size() > maxBlocks + 2) continue;
                int edges = sharedEdgesGroup(og.blocks(), patch);
                if (edges <= 0) continue;
                boolean overlaps = false;
                for (long k : og.blocks()) if (patch.contains(k)) { overlaps = true; break; }
                if (overlaps) continue;
                double dist = Math.hypot(og.cx() - cx, og.cy() - cy);
                double compact = Math.max(0.72, 1.0 + 0.10 * dist - 0.06 * Math.max(0, edges - 1));
                double score = og.unitCost() * compact;
                double tol = Double.isFinite(bestScore) ? 1e-9 * Math.abs(bestScore) : 0;
                if (score < bestScore - tol || (Math.abs(score - bestScore) <= tol && og.sortKey() < bestTie)) {
                    bestOffer = og;
                    bestBlock = null;
                    bestScore = score;
                    bestTie = og.sortKey();
                }
            }

            // Consider single adjacent eligible dry blocks at today's quoted price.
            for (long key : candidates) {
                BlockInfo info = cache.get(key);
                if (info == null) continue;
                int shared = sharedEdges(info.bx(), info.by(), patch);
                double dist = Math.hypot(info.bx() - cx, info.by() - cy);
                double compact = Math.max(0.72, 1.0 + 0.10 * dist - 0.08 * Math.max(0, shared - 1));
                double score = info.unitCost() * compact;
                double tol = Double.isFinite(bestScore) ? 1e-9 * Math.abs(bestScore) : 0;
                if (score < bestScore - tol || (Math.abs(score - bestScore) <= tol && info.key() < bestTie)) {
                    bestBlock = info;
                    bestOffer = null;
                    bestScore = score;
                    bestTie = info.key();
                }
            }

            if (bestOffer != null) {
                for (long k : bestOffer.blocks()) {
                    patch.add(k);
                    candidates.remove(k);
                    sumX += LandMap.blockX(k);
                    sumY += LandMap.blockY(k);
                }
                drySum += bestOffer.dryKm2();
                for (long k : bestOffer.blocks()) {
                    addEligibleNeighbours(land, quoter, level, maxIdx, grid, LandMap.blockX(k), LandMap.blockY(k), patch,
                            scan, cache, candidates);
                }
            } else if (bestBlock != null) {
                patch.add(bestBlock.key());
                candidates.remove(bestBlock.key());
                drySum += bestBlock.dryKm2();
                sumX += bestBlock.bx();
                sumY += bestBlock.by();
                addEligibleNeighbours(land, quoter, level, maxIdx, grid, bestBlock.bx(), bestBlock.by(), patch,
                        scan, cache, candidates);
            } else {
                break;
            }
            if (patch.size() >= minBlocks && drySum >= targetDryKm2) break;
            if (patch.size() == minBlocks && variants.isEmpty()) variants.add(new ArrayList<>(patch));
        }

        variants.add(new ArrayList<>(patch));
        return variants;
    }

    private static int sharedEdgesGroup(List<Long> group, Set<Long> patch) {
        int total = 0;
        for (long k : group) total += sharedEdges(LandMap.blockX(k), LandMap.blockY(k), patch);
        return total;
    }

    private static void addEligibleNeighbours(CityLand land, LandMarket.Quoter quoter, int level, long maxIdx,
                                              LandGrid grid, long bx, long by, Set<Long> patch,
                                              TileScan scan, Map<Long, BlockInfo> cache, Set<Long> candidates) {
        long[][] dirs = { { 0, -1 }, { 1, 0 }, { 0, 1 }, { -1, 0 } };
        for (long[] d : dirs) {
            long nx = bx + d[0], ny = by + d[1];
            if (nx < 0 || ny < 0 || nx > maxIdx || ny > maxIdx) continue;
            if (grid.cover(level, nx, ny) == LandGrid.ALL) continue;
            long nKey = LandMap.blockKey(nx, ny);
            if (patch.contains(nKey) || candidates.contains(nKey)) continue;
            BlockInfo info = quoteEligibleBlock(land, quoter, level, nKey, scan, cache);
            if (info == null) continue;
            candidates.add(nKey);
        }
    }

    private static int sharedEdges(long bx, long by, Set<Long> patch) {
        int n = 0;
        if (patch.contains(LandMap.blockKey(bx, by - 1))) n++;
        if (patch.contains(LandMap.blockKey(bx, by + 1))) n++;
        if (patch.contains(LandMap.blockKey(bx - 1, by))) n++;
        if (patch.contains(LandMap.blockKey(bx + 1, by))) n++;
        return n;
    }

    /**
     * Checks plot-level eligibility first (tile-cached terrain & linked landmass scan), then quotes
     * eligible blocks once via {@code quoter}. Returns null for underwater, predominantly wet,
     * ice-only, unbuildable, or unlinked blocks.
     */
    private static BlockInfo quoteEligibleBlock(CityLand land, LandMarket.Quoter quoter, int level, long key,
                                                TileScan scan, Map<Long, BlockInfo> cache) {
        if (cache.containsKey(key)) return cache.get(key);
        BlockStats stats = scan.inspectBlock(land, level, key);
        if (!stats.eligible()) {
            cache.put(key, null);
            return null;
        }
        long[] r = LandMap.blockRect(level, key);
        LandParcel p = quoter.quote(r[0], r[1], r[2], r[3]);
        if (p == null || p.getDryKm2() <= 1e-9 || p.getKm2() <= 1e-9) {
            cache.put(key, null);
            return null;
        }
        double buildableKm2 = LandMarket.buildableKm2(p);
        if (buildableKm2 <= 1e-9 || p.getDryKm2() < p.getKm2() * MIN_DRY_SHARE - 1e-9) {
            cache.put(key, null);
            return null;
        }
        double usd = p.getPriceUsd();
        double unitCost = usd / Math.max(1e-12, buildableKm2);
        BlockInfo info = new BlockInfo(key, LandMap.blockX(key), LandMap.blockY(key),
                p.getKm2(), p.getDryKm2(), buildableKm2, usd, unitCost);
        cache.put(key, info);
        return info;
    }

    /**
     * Measures {@code blockSet} on the worker, mirroring {@link LandMap.Picks}'s exact whole-offer rule:
     * any standing offer wholly covered by {@code blockSet} keeps its frozen listed price, and each
     * remaining draft rectangle is measured via {@link LandMarket.Quoter#measure(long[])} so FX can reprice
     * it live without reading Earth files (REV-LND1-B r2 #1).
     */
    private static Candidate measureCandidate(CityLand land, LinkedHashSet<Long> blockSet, int level,
                                              LandMarket.Quoter quoter, List<OfferSnap> listing) {
        LandGrid grid = land.grid();
        LinkedHashSet<Long> remaining = new LinkedHashSet<>(blockSet);
        double km2 = 0, dryKm2 = 0, freshKm2 = 0, seaKm2 = 0, buildableKm2 = 0, frozenUsd = 0, draftUsd = 0;

        for (OfferSnap o : listing) {
            if (remaining.isEmpty()) break;
            Set<Long> met = parcelBlocks(land, o.x0(), o.y0(), o.x1(), o.y1(), level);
            if (met.isEmpty() || !remaining.containsAll(met)) continue;
            boolean whole = true;
            for (long k : met) {
                long[] r = LandMap.blockRect(level, k);
                long x0 = Math.max(r[0], o.x0()), y0 = Math.max(r[1], o.y0());
                long x1 = Math.min(r[2], o.x1()), y1 = Math.min(r[3], o.y1());
                long inside = x0 < x1 && y0 < y1 ? grid.unowned(x0, y0, x1, y1) : 0;
                if (grid.unowned(r[0], r[1], r[2], r[3]) != inside) { whole = false; break; }
            }
            if (!whole) continue;
            remaining.removeAll(met);
            km2 += o.km2();
            dryKm2 += o.dryKm2();
            freshKm2 += o.freshKm2();
            seaKm2 += o.seaKm2();
            buildableKm2 += o.linkedBuildableKm2();
            frozenUsd += o.usd();
        }

        List<LandMarket.MeasuredQuote> draftQuotes = new ArrayList<>();
        if (!remaining.isEmpty()) {
            List<long[]> draftRects = LandMap.rectangles(remaining, level);
            for (long[] r : draftRects) {
                LandMarket.MeasuredQuote mq = quoter.measure(r);
                LandParcel p = quoter.quote(r[0], r[1], r[2], r[3]);
                if (mq == null || p == null) return null;
                draftQuotes.add(mq);
                km2 += p.getKm2();
                dryKm2 += p.getDryKm2();
                freshKm2 += p.getKm2(CityLand.FRESH);
                seaKm2 += p.getKm2(CityLand.SEA);
                buildableKm2 += LandMarket.buildableKm2(p);
                draftUsd += p.getPriceUsd();
            }
        }

        if (km2 <= 1e-9 || dryKm2 <= 1e-9) return null;
        List<Long> blockList = List.copyOf(blockSet);
        List<long[]> rects = LandMap.rectangles(blockSet, level);
        double buildableSqFt = LandManager.sqFt(buildableKm2);
        double usableKm2 = buildableSqFt > 1e-3 ? LandManager.km2(buildableSqFt) : dryKm2;
        return new Candidate(Set.copyOf(blockSet), blockList, level, km2, dryKm2, freshKm2, seaKm2,
                buildableSqFt, usableKm2, frozenUsd, draftUsd, Collections.unmodifiableList(draftQuotes),
                rects, blockList.get(0));
    }
}
