package ham.citybuildersim.ui;

import ham.citybuildersim.CityLand;
import ham.citybuildersim.LandGrid;
import ham.citybuildersim.LandManager;
import ham.citybuildersim.LandMap;
import ham.citybuildersim.LandMarket;
import ham.citybuildersim.LandParcel;
import ham.citybuildersim.Landmasses;
import ham.citybuildersim.World;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Land office's "Pick it for me" suggestions (LND1-B): up to three compact, connected patches
 * of the cheapest dry land joined to the city, scaled to the city's owned dry land.
 *
 * Pure Java with no JavaFX dependency so {@code LandCheck} can exercise it directly and Earth
 * worlds can compute it off the FX thread on {@code MapView.QUOTES} using a frozen
 * {@link LandMarket.Quoter}. Recognizes dry standing offers in {@link LandMarket} (whose frozen
 * listed prices may be much cheaper than today's draft price) so {@code LandMap.Picks.wholeOffers()}
 * gives the player those standing-offer prices automatically. Water-only blocks and offers are
 * never suggested (water is bought only when the player picks it on the map).
 */
public final class LandQuickPicks {

    /** Target dry area added, as a share of the city's linked dry land: Small, Medium, Large. */
    static final double[] TARGET_SHARES = { 0.04, 0.10, 0.25 };

    /** Minimum blocks for each tier so small towns still get three distinct steps. */
    static final int[] MIN_BLOCKS = { 1, 3, 8 };

    /** Maximum blocks for each tier so very large cities stay snappy and readable on the map. */
    static final int[] MAX_BLOCKS = { 6, 14, 28 };

    /** Maximum distinct frontier seeds tried per tier (spread around the city edge). */
    private static final int MAX_SEEDS = 6;

    /** Minimum Manhattan distance (in blocks) between distinct starting seeds. */
    private static final int SEED_SPACING = 2;

    /** Cap on frontier blocks quoted on huge sprawling perimeters so Earth quotes stay fast. */
    private static final int MAX_FRONTIER_QUOTES = 120;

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
                if (!java.util.Arrays.equals(rects.get(i), p.rects.get(i))) return false;
            }
            return true;
        }

        @Override
        public int hashCode() {
            int h = java.util.Objects.hash(blocks, level, km2, dryKm2, freshKm2, seaKm2, buildableSqFt, usd);
            for (long[] r : rects) h = 31 * h + java.util.Arrays.hashCode(r);
            return h;
        }
    }

    private record BlockInfo(
            long key,
            long bx,
            long by,
            double km2,
            double dryKm2,
            double freshKm2,
            double seaKm2,
            double buildableKm2,
            double usd,
            boolean unlinked,
            double unitCost
    ) {
        double effectiveDry() { return buildableKm2 > 1e-9 ? buildableKm2 : 0.1 * dryKm2; }
    }

    /** A standing dry offer represented as its exact whole-block group at its frozen listed price. */
    private record OfferGroup(
            List<Long> blocks,
            Set<Long> blockSet,
            double cx,
            double cy,
            double dryKm2,
            double effectiveDry,
            double usd,
            boolean unlinked,
            boolean touchesFrontier,
            double unitCost,
            long sortKey
    ) { }

    /** A candidate starting seed on the city frontier: either a single dry block or a whole dry standing offer. */
    private record Seed(
            List<Long> blocks,
            double cx,
            double cy,
            double dryKm2,
            double effectiveDry,
            double usd,
            double unitCost,
            long sortKey
    ) { }

    private LandQuickPicks() { }

    /**
     * Convenience entry point on a live {@link LandManager} (used on generated worlds and by headless checks).
     * Never call on the FX thread for an Earth world; use {@link #compute(CityLand, LandMarket.Quoter, int, double, Set, List)}
     * on a worker thread instead.
     */
    public static List<Pick> compute(LandManager manager) {
        if (manager == null || manager.getCityLand() == null || manager.getMarket() == null) return List.of();
        CityLand land = manager.getCityLand();
        LandMarket market = manager.getMarket();
        LandMarket.Quoter quoter = market.quoter();
        if (quoter == null) return List.of();
        Landmasses lms = manager.getLandmasses();
        Set<Integer> unlinked = lms != null && lms.anyUnlinked() ? Set.copyOf(lms.unlinkedIds()) : Set.of();
        return compute(land, quoter, market.getLevel(), manager.getLinkedOwnedSqFt(), unlinked, market.getListing());
    }

    /**
     * Computes up to three compact, connected, cheapest dry-land quick picks from a frozen
     * {@link CityLand}, {@link LandMarket.Quoter}, and standing-offer snapshot. Safe on any worker thread.
     */
    public static List<Pick> compute(CityLand land, LandMarket.Quoter quoter, int level,
                                     double linkedOwnedSqFt, Set<Integer> unlinkedLandmasses,
                                     List<LandParcel> listing) {
        if (land == null || quoter == null || level < 0 || land.grid().ownedPlots() <= 0) return List.of();
        List<Long> frontier = frontierBlocks(land, level);
        if (frontier.isEmpty()) return List.of();
        Set<Long> frontierSet = new HashSet<>(frontier);

        World earthWorld = null;
        if (unlinkedLandmasses != null && !unlinkedLandmasses.isEmpty()
                && land.key() != null && land.key().kind() == World.Kind.EARTH) {
            earthWorld = World.of(land.key());
        }

        List<LandParcel> standing = listing == null ? List.of() : listing;
        List<OfferGroup> dryOffers = buildDryOffers(land, level, standing, frontierSet, earthWorld, unlinkedLandmasses);

        List<Long> sampleFrontier = subsampleFrontier(frontier);
        Map<Long, BlockInfo> cache = new HashMap<>();
        List<BlockInfo> dryFrontier = new ArrayList<>();
        for (long key : sampleFrontier) {
            BlockInfo info = quoteBlock(land, quoter, level, key, earthWorld, unlinkedLandmasses, cache);
            if (info != null) dryFrontier.add(info);
        }
        if (dryFrontier.isEmpty() && dryOffers.isEmpty()) return List.of();

        // Prefer linked dry ground when any exists; fall back to unlinked islands only if no linked dry land exists.
        boolean anyLinked = false;
        for (BlockInfo b : dryFrontier) if (!b.unlinked()) { anyLinked = true; break; }
        if (!anyLinked) {
            for (OfferGroup og : dryOffers) if (!og.unlinked() && og.touchesFrontier()) { anyLinked = true; break; }
        }
        final boolean requireLinked = anyLinked;
        if (requireLinked) {
            dryFrontier.removeIf(BlockInfo::unlinked);
            dryOffers.removeIf(OfferGroup::unlinked);
        }

        List<Seed> allSeeds = new ArrayList<>();
        for (OfferGroup og : dryOffers) {
            if (!og.touchesFrontier()) continue;
            allSeeds.add(new Seed(og.blocks(), og.cx(), og.cy(), og.dryKm2(), og.effectiveDry(),
                    og.usd(), og.unitCost(), og.sortKey()));
        }
        for (BlockInfo b : dryFrontier) {
            allSeeds.add(new Seed(List.of(b.key()), b.bx(), b.by(), b.dryKm2(), b.effectiveDry(),
                    b.usd(), b.unitCost(), b.key()));
        }
        if (allSeeds.isEmpty()) return List.of();

        allSeeds.sort(Comparator.comparingDouble(Seed::unitCost).thenComparingLong(Seed::sortKey));
        List<Seed> seeds = pickSeeds(allSeeds);

        double ownedDryKm2 = Math.max(0.0, LandManager.km2(linkedOwnedSqFt));
        List<Pick> out = new ArrayList<>(TARGET_SHARES.length);
        Set<Set<Long>> seenSets = new HashSet<>();

        for (int tier = 0; tier < TARGET_SHARES.length; tier++) {
            double targetDryKm2 = ownedDryKm2 * TARGET_SHARES[tier];
            int minBlocks = MIN_BLOCKS[tier];
            int maxBlocks = MAX_BLOCKS[tier];

            List<Long> bestBlocks = null;
            double bestScore = Double.POSITIVE_INFINITY;
            boolean bestMet = false;

            for (Seed seed : seeds) {
                if (seed.blocks().size() > maxBlocks + 2) continue;
                GrownPatch grown = growPatch(land, quoter, level, seed, targetDryKm2, minBlocks, maxBlocks,
                        requireLinked, earthWorld, unlinkedLandmasses, dryOffers, cache);
                if (grown.blocks().isEmpty() || grown.dryKm2() <= 1e-9 || grown.effectiveDry() <= 1e-9) continue;

                boolean met = grown.blocks().size() >= minBlocks && grown.dryKm2() >= targetDryKm2;
                double rate = grown.usd() / grown.effectiveDry();
                double score = met ? rate : (1e9 / Math.max(1e-6, grown.dryKm2())) + rate;
                double tol = Double.isFinite(bestScore) ? 1e-9 * Math.abs(bestScore) : 0;
                if (bestBlocks == null
                        || (met && !bestMet)
                        || (met == bestMet && score < bestScore - tol)
                        || (met == bestMet && Math.abs(score - bestScore) <= tol
                                && grown.blocks().get(0) < bestBlocks.get(0))) {
                    bestBlocks = grown.blocks();
                    bestScore = score;
                    bestMet = met;
                }
            }

            if (bestBlocks == null) continue;
            LinkedHashSet<Long> blockSet = new LinkedHashSet<>(bestBlocks);
            if (!seenSets.add(new HashSet<>(blockSet))) continue;

            Pick priced = pricePatch(land, blockSet, level, quoter, standing);
            if (priced != null && priced.dryKm2() > 1e-9) out.add(priced);
        }

        // Keep strictly increasing by dry area so the three buttons always read left-to-right small -> large.
        out.sort(Comparator.comparingDouble(Pick::dryKm2).thenComparingInt(Pick::blockCount));
        return Collections.unmodifiableList(out);
    }

    private record GrownPatch(List<Long> blocks, double dryKm2, double effectiveDry, double usd) { }

    /**
     * Converts dry standing offers into atomic block groups at their frozen listed prices, matching
     * {@link LandMap.Picks}'s whole-offer rule so picking these blocks receives the standing price.
     */
    private static List<OfferGroup> buildDryOffers(CityLand land, int level, List<LandParcel> standing,
                                                   Set<Long> frontierSet, World earthWorld,
                                                   Set<Integer> unlinkedLandmasses) {
        if (standing.isEmpty()) return List.of();
        LandGrid grid = land.grid();
        List<OfferGroup> out = new ArrayList<>();
        for (LandParcel o : standing) {
            if (o.getDryKm2() <= 1e-9 || o.getKm2() <= 1e-9) continue;
            Set<Long> met = parcelBlocks(land, o, level);
            if (met.isEmpty()) continue;
            // Verify every block's unowned plots lie wholly inside this offer (exact wholeOffers() rule).
            boolean whole = true;
            boolean touchesFrontier = false;
            double sx = 0, sy = 0;
            long minKey = Long.MAX_VALUE;
            for (long k : met) {
                long[] r = LandMap.blockRect(level, k);
                long x0 = Math.max(r[0], o.getX0()), y0 = Math.max(r[1], o.getY0());
                long x1 = Math.min(r[2], o.getX1()), y1 = Math.min(r[3], o.getY1());
                long inside = x0 < x1 && y0 < y1 ? grid.unowned(x0, y0, x1, y1) : 0;
                if (grid.unowned(r[0], r[1], r[2], r[3]) != inside) { whole = false; break; }
                if (frontierSet.contains(k)) touchesFrontier = true;
                sx += LandMap.blockX(k);
                sy += LandMap.blockY(k);
                if (k < minKey) minKey = k;
            }
            if (!whole) continue;
            boolean unlinked = o.getUnlinkedDryKm2() > 0 && o.getUnlinkedDryKm2() >= o.getDryKm2() * 0.99;
            if (!unlinked && earthWorld != null && unlinkedLandmasses != null && !unlinkedLandmasses.isEmpty()) {
                long[] r = { o.getX0(), o.getY0(), o.getX1(), o.getY1() };
                unlinked = isBlockUnlinked(earthWorld, land, r, unlinkedLandmasses);
            }
            double dryKm2 = o.getDryKm2();
            double buildableKm2 = o.getReliefKm2(CityLand.RELIEF_FLAT) + o.getReliefKm2(CityLand.RELIEF_FOOTHILL);
            double dryShare = dryKm2 / o.getKm2();
            double waterPenalty = dryShare >= 0.50 ? 1.0 : (dryShare >= 0.25 ? 1.35 : 2.5);
            double effDry = buildableKm2 > 1e-9 ? buildableKm2 : 0.1 * dryKm2;
            double unitCost = (o.getPriceUsd() / Math.max(1e-9, effDry)) * waterPenalty;
            List<Long> ordered = orderFromFrontier(met, frontierSet);
            out.add(new OfferGroup(ordered, Set.copyOf(met), sx / met.size(), sy / met.size(),
                    dryKm2, effDry, o.getPriceUsd(), unlinked, touchesFrontier, unitCost, minKey));
        }
        return out;
    }

    /** Orders a block group in 4-connected BFS order starting from frontier blocks when available. */
    private static List<Long> orderFromFrontier(Set<Long> met, Set<Long> frontierSet) {
        List<Long> sorted = new ArrayList<>(met);
        Collections.sort(sorted);
        List<Long> out = new ArrayList<>(met.size());
        Set<Long> seen = new HashSet<>();
        java.util.ArrayDeque<Long> q = new java.util.ArrayDeque<>();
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
     * Uses a direct bounding-box scan for ordinary cities and a leaf-perimeter walk for huge ones.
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
        long b = 1L << level;
        LinkedHashSet<Long> out = new LinkedHashSet<>();
        for (double[] c : LandMap.freeCells(land, parcel)) {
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

    private static List<Long> subsampleFrontier(List<Long> frontier) {
        if (frontier.size() <= MAX_FRONTIER_QUOTES) return frontier;
        List<Long> out = new ArrayList<>(MAX_FRONTIER_QUOTES);
        double step = (double) frontier.size() / MAX_FRONTIER_QUOTES;
        for (int i = 0; i < MAX_FRONTIER_QUOTES; i++) {
            out.add(frontier.get((int) Math.floor(i * step)));
        }
        return out;
    }

    private static List<Seed> pickSeeds(List<Seed> sortedSeeds) {
        List<Seed> seeds = new ArrayList<>(MAX_SEEDS);
        for (Seed cand : sortedSeeds) {
            boolean farEnough = true;
            for (Seed s : seeds) {
                double dist = Math.abs(cand.cx() - s.cx()) + Math.abs(cand.cy() - s.cy());
                if (dist < SEED_SPACING) { farEnough = false; break; }
            }
            if (farEnough) {
                seeds.add(cand);
                if (seeds.size() >= MAX_SEEDS) break;
            }
        }
        if (seeds.isEmpty() && !sortedSeeds.isEmpty()) seeds.add(sortedSeeds.get(0));
        return seeds;
    }

    /**
     * Grows a compact 4-connected patch of dry blocks starting from {@code seed}.
     * At each step chooses the adjacent free dry block or adjacent dry standing offer minimizing
     * {@code unitCost * compactness}.
     */
    private static GrownPatch growPatch(CityLand land, LandMarket.Quoter quoter, int level, Seed seed,
                                        double targetDryKm2, int minBlocks, int maxBlocks,
                                        boolean requireLinked, World earthWorld, Set<Integer> unlinkedLandmasses,
                                        List<OfferGroup> dryOffers, Map<Long, BlockInfo> cache) {
        long maxIdx = (World.SIDE >> level) - 1;
        LandGrid grid = land.grid();

        LinkedHashSet<Long> patch = new LinkedHashSet<>(seed.blocks());
        double drySum = seed.dryKm2();
        double effSum = seed.effectiveDry();
        double usdSum = seed.usd();
        double sumX = 0, sumY = 0;
        for (long k : seed.blocks()) {
            sumX += LandMap.blockX(k);
            sumY += LandMap.blockY(k);
        }

        Set<Long> candidates = new LinkedHashSet<>();
        for (long k : seed.blocks()) {
            addDryNeighbours(land, quoter, level, maxIdx, grid, LandMap.blockX(k), LandMap.blockY(k), patch,
                    requireLinked, earthWorld, unlinkedLandmasses, cache, candidates);
        }

        while (patch.size() < maxBlocks && (patch.size() < minBlocks || drySum < targetDryKm2)) {
            double cx = sumX / patch.size();
            double cy = sumY / patch.size();

            BlockInfo bestBlock = null;
            OfferGroup bestOffer = null;
            double bestScore = Double.POSITIVE_INFINITY;
            long bestTie = Long.MAX_VALUE;

            // Consider adjacent dry standing offers (atomic groups at their frozen listed price).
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

            // Consider single adjacent dry blocks at today's quoted price.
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
                effSum += bestOffer.effectiveDry();
                usdSum += bestOffer.usd();
                for (long k : bestOffer.blocks()) {
                    addDryNeighbours(land, quoter, level, maxIdx, grid, LandMap.blockX(k), LandMap.blockY(k), patch,
                            requireLinked, earthWorld, unlinkedLandmasses, cache, candidates);
                }
            } else if (bestBlock != null) {
                patch.add(bestBlock.key());
                candidates.remove(bestBlock.key());
                drySum += bestBlock.dryKm2();
                effSum += bestBlock.effectiveDry();
                usdSum += bestBlock.usd();
                sumX += bestBlock.bx();
                sumY += bestBlock.by();
                addDryNeighbours(land, quoter, level, maxIdx, grid, bestBlock.bx(), bestBlock.by(), patch,
                        requireLinked, earthWorld, unlinkedLandmasses, cache, candidates);
            } else {
                break;
            }
        }

        return new GrownPatch(new ArrayList<>(patch), drySum, effSum, usdSum);
    }

    private static int sharedEdgesGroup(List<Long> group, Set<Long> patch) {
        int total = 0;
        for (long k : group) total += sharedEdges(LandMap.blockX(k), LandMap.blockY(k), patch);
        return total;
    }

    private static void addDryNeighbours(CityLand land, LandMarket.Quoter quoter, int level, long maxIdx,
                                         LandGrid grid, long bx, long by, Set<Long> patch,
                                         boolean requireLinked, World earthWorld, Set<Integer> unlinkedLandmasses,
                                         Map<Long, BlockInfo> cache, Set<Long> candidates) {
        long[][] dirs = { { 0, -1 }, { 1, 0 }, { 0, 1 }, { -1, 0 } };
        for (long[] d : dirs) {
            long nx = bx + d[0], ny = by + d[1];
            if (nx < 0 || ny < 0 || nx > maxIdx || ny > maxIdx) continue;
            if (grid.cover(level, nx, ny) == LandGrid.ALL) continue;
            long nKey = LandMap.blockKey(nx, ny);
            if (patch.contains(nKey) || candidates.contains(nKey)) continue;
            BlockInfo info = quoteBlock(land, quoter, level, nKey, earthWorld, unlinkedLandmasses, cache);
            if (info == null) continue;
            if (requireLinked && info.unlinked()) continue;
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

    /** Quotes one free block once and caches it; returns null for water/ice-only or empty blocks. */
    private static BlockInfo quoteBlock(CityLand land, LandMarket.Quoter quoter, int level, long key,
                                        World earthWorld, Set<Integer> unlinkedLandmasses,
                                        Map<Long, BlockInfo> cache) {
        if (cache.containsKey(key)) return cache.get(key);
        long[] r = LandMap.blockRect(level, key);
        LandParcel p = quoter.quote(r[0], r[1], r[2], r[3]);
        if (p == null || p.getDryKm2() <= 1e-9 || p.getKm2() <= 1e-9) {
            cache.put(key, null);
            return null;
        }
        double km2 = p.getKm2();
        double dryKm2 = p.getDryKm2();
        double freshKm2 = p.getKm2(CityLand.FRESH);
        double seaKm2 = p.getKm2(CityLand.SEA);
        double buildableKm2 = p.getReliefKm2(CityLand.RELIEF_FLAT) + p.getReliefKm2(CityLand.RELIEF_FOOTHILL);
        double usd = p.getPriceUsd();

        boolean unlinked = false;
        if (earthWorld != null && unlinkedLandmasses != null && !unlinkedLandmasses.isEmpty()) {
            unlinked = isBlockUnlinked(earthWorld, land, r, unlinkedLandmasses);
        }

        double dryShare = dryKm2 / km2;
        double waterPenalty = dryShare >= 0.50 ? 1.0 : (dryShare >= 0.25 ? 1.35 : 2.5);
        double effDry = buildableKm2 > 1e-9 ? buildableKm2 : 0.1 * dryKm2;
        double unitCost = (usd / Math.max(1e-9, effDry)) * waterPenalty;
        BlockInfo info = new BlockInfo(key, LandMap.blockX(key), LandMap.blockY(key),
                km2, dryKm2, freshKm2, seaKm2, buildableKm2, usd, unlinked, unitCost);
        cache.put(key, info);
        return info;
    }

    /** Samples up to 5 points inside the block's free ground to detect whether it lies on an unlinked island. */
    private static boolean isBlockUnlinked(World world, CityLand land, long[] r, Set<Integer> unlinked) {
        long x0 = r[0], y0 = r[1], x1 = r[2], y1 = r[3];
        long mx = (x0 + x1) / 2, my = (y0 + y1) / 2;
        long qx = (x0 + mx) / 2, qy = (y0 + my) / 2;
        long tx = (mx + x1) / 2, ty = (my + y1) / 2;
        long[][] pts = { { mx, my }, { qx, qy }, { tx, qy }, { qx, ty }, { tx, ty } };
        boolean sawLinked = false, sawUnlinked = false;
        for (long[] pt : pts) {
            if (land.ownsPlot(pt[0], pt[1])) continue;
            int lm = Landmasses.fieldLandmass(world, pt[0], pt[1]);
            if (lm <= 0) continue;
            if (unlinked.contains(lm)) sawUnlinked = true;
            else sawLinked = true;
        }
        return sawUnlinked && !sawLinked;
    }

    /**
     * Quotes {@code blockSet} mirroring {@link LandMap.Picks}'s own pricing: any standing offer
     * wholly covered by {@code blockSet} takes its listed price, and the remaining blocks are
     * merged with {@link LandMap#rectangles} and quoted via {@code quoter}.
     */
    private static Pick pricePatch(CityLand land, LinkedHashSet<Long> blockSet, int level,
                                   LandMarket.Quoter quoter, List<LandParcel> listing) {
        LandGrid grid = land.grid();
        LinkedHashSet<Long> remaining = new LinkedHashSet<>(blockSet);
        double km2 = 0, dryKm2 = 0, freshKm2 = 0, seaKm2 = 0, buildableKm2 = 0, usd = 0;

        for (LandParcel o : listing) {
            if (remaining.isEmpty()) break;
            Set<Long> met = parcelBlocks(land, o, level);
            if (met.isEmpty() || !remaining.containsAll(met)) continue;
            boolean whole = true;
            for (long k : met) {
                long[] r = LandMap.blockRect(level, k);
                long x0 = Math.max(r[0], o.getX0()), y0 = Math.max(r[1], o.getY0());
                long x1 = Math.min(r[2], o.getX1()), y1 = Math.min(r[3], o.getY1());
                long inside = x0 < x1 && y0 < y1 ? grid.unowned(x0, y0, x1, y1) : 0;
                if (grid.unowned(r[0], r[1], r[2], r[3]) != inside) { whole = false; break; }
            }
            if (!whole) continue;
            remaining.removeAll(met);
            km2 += o.getKm2();
            dryKm2 += o.getDryKm2();
            freshKm2 += o.getKm2(CityLand.FRESH);
            seaKm2 += o.getKm2(CityLand.SEA);
            buildableKm2 += o.getReliefKm2(CityLand.RELIEF_FLAT) + o.getReliefKm2(CityLand.RELIEF_FOOTHILL);
            usd += o.getPriceUsd();
        }

        List<long[]> rects = remaining.isEmpty() ? List.of() : LandMap.rectangles(remaining, level);
        for (long[] r : rects) {
            LandParcel p = quoter.quote(r[0], r[1], r[2], r[3]);
            if (p == null) continue;
            km2 += p.getKm2();
            dryKm2 += p.getDryKm2();
            freshKm2 += p.getKm2(CityLand.FRESH);
            seaKm2 += p.getKm2(CityLand.SEA);
            buildableKm2 += p.getReliefKm2(CityLand.RELIEF_FLAT) + p.getReliefKm2(CityLand.RELIEF_FOOTHILL);
            usd += p.getPriceUsd();
        }
        if (dryKm2 <= 1e-9) return null;
        return new Pick(List.copyOf(blockSet), level, km2, dryKm2, freshKm2, seaKm2,
                LandManager.sqFt(buildableKm2), usd, LandMap.rectangles(blockSet, level));
    }
}
