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
 * {@link LandMarket.Quoter}. Water-only blocks are never suggested (water is bought only when the
 * player picks it on the map).
 */
public final class LandQuickPicks {

    /** Target dry area added, as a share of the city's linked dry land: Small, Medium, Large. */
    static final double[] TARGET_SHARES = { 0.04, 0.10, 0.25 };

    /** Minimum blocks for each tier so small towns still get three distinct steps. */
    static final int[] MIN_BLOCKS = { 1, 3, 8 };

    /** Maximum blocks for each tier so very large cities stay snappy and readable on the map. */
    static final int[] MAX_BLOCKS = { 6, 14, 28 };

    /** Maximum distinct frontier seeds tried per tier (spread around the city edge). */
    private static final int MAX_SEEDS = 4;

    /** Minimum Manhattan distance (in blocks) between distinct starting seeds. */
    private static final int SEED_SPACING = 3;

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

        World earthWorld = null;
        if (unlinkedLandmasses != null && !unlinkedLandmasses.isEmpty()
                && land.key() != null && land.key().kind() == World.Kind.EARTH) {
            earthWorld = World.of(land.key());
        }

        List<Long> sampleFrontier = subsampleFrontier(frontier);
        Map<Long, BlockInfo> cache = new HashMap<>();
        List<BlockInfo> dryFrontier = new ArrayList<>();
        for (long key : sampleFrontier) {
            BlockInfo info = quoteBlock(land, quoter, level, key, earthWorld, unlinkedLandmasses, cache);
            if (info != null) dryFrontier.add(info);
        }
        if (dryFrontier.isEmpty()) return List.of();

        // Prefer linked dry frontier blocks when any exist; only fall back to unlinked islands if none do.
        boolean anyLinked = false;
        for (BlockInfo b : dryFrontier) {
            if (!b.unlinked()) { anyLinked = true; break; }
        }
        final boolean requireLinked = anyLinked;
        if (requireLinked) dryFrontier.removeIf(BlockInfo::unlinked);
        if (dryFrontier.isEmpty()) return List.of();

        dryFrontier.sort(Comparator.comparingDouble(BlockInfo::unitCost).thenComparingLong(BlockInfo::key));
        List<BlockInfo> seeds = pickSeeds(dryFrontier);

        double ownedDryKm2 = Math.max(0.0, LandManager.km2(linkedOwnedSqFt));
        List<LandParcel> standing = listing == null ? List.of() : listing;
        List<Pick> out = new ArrayList<>(TARGET_SHARES.length);
        Set<Set<Long>> seenSets = new HashSet<>();

        for (int tier = 0; tier < TARGET_SHARES.length; tier++) {
            double targetDryKm2 = ownedDryKm2 * TARGET_SHARES[tier];
            int minBlocks = MIN_BLOCKS[tier];
            int maxBlocks = MAX_BLOCKS[tier];

            List<Long> bestBlocks = null;
            double bestScore = Double.POSITIVE_INFINITY;
            boolean bestMet = false;

            for (BlockInfo seed : seeds) {
                List<Long> patch = growPatch(land, quoter, level, seed, targetDryKm2, minBlocks, maxBlocks,
                        requireLinked, earthWorld, unlinkedLandmasses, cache);
                if (patch.isEmpty()) continue;
                double patchDry = 0, patchEff = 0, patchUsd = 0;
                for (long k : patch) {
                    BlockInfo bi = cache.get(k);
                    if (bi != null) {
                        patchDry += bi.dryKm2();
                        patchEff += bi.effectiveDry();
                        patchUsd += bi.usd();
                    }
                }
                if (patchDry <= 1e-9 || patchEff <= 1e-9) continue;
                boolean met = patch.size() >= minBlocks && patchDry >= targetDryKm2;
                double rate = patchUsd / patchEff;
                // Prefer any patch that meets the target; among non-meeting patches prefer more dry ground.
                double score = met ? rate : (1e9 / Math.max(1e-6, patchDry)) + rate;
                if (bestBlocks == null
                        || (met && !bestMet)
                        || (met == bestMet && score < bestScore - 1e-9)
                        || (met == bestMet && Math.abs(score - bestScore) <= 1e-9
                                && patch.get(0) < bestBlocks.get(0))) {
                    bestBlocks = patch;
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

    private static List<BlockInfo> pickSeeds(List<BlockInfo> sortedDryFrontier) {
        List<BlockInfo> seeds = new ArrayList<>(MAX_SEEDS);
        for (BlockInfo cand : sortedDryFrontier) {
            boolean farEnough = true;
            for (BlockInfo s : seeds) {
                long dist = Math.abs(cand.bx() - s.bx()) + Math.abs(cand.by() - s.by());
                if (dist < SEED_SPACING) { farEnough = false; break; }
            }
            if (farEnough) {
                seeds.add(cand);
                if (seeds.size() >= MAX_SEEDS) break;
            }
        }
        if (seeds.isEmpty() && !sortedDryFrontier.isEmpty()) seeds.add(sortedDryFrontier.get(0));
        return seeds;
    }

    /**
     * Grows a compact 4-connected patch of dry blocks starting from {@code seed}.
     * At each step chooses the adjacent free dry block minimizing {@code unitCost * compactness}.
     */
    private static List<Long> growPatch(CityLand land, LandMarket.Quoter quoter, int level, BlockInfo seed,
                                        double targetDryKm2, int minBlocks, int maxBlocks,
                                        boolean requireLinked, World earthWorld, Set<Integer> unlinkedLandmasses,
                                        Map<Long, BlockInfo> cache) {
        long maxIdx = (World.SIDE >> level) - 1;
        LandGrid grid = land.grid();

        LinkedHashSet<Long> patch = new LinkedHashSet<>();
        patch.add(seed.key());
        double drySum = seed.dryKm2();
        double sumX = seed.bx();
        double sumY = seed.by();

        Set<Long> candidates = new LinkedHashSet<>();
        addDryNeighbours(land, quoter, level, maxIdx, grid, seed.bx(), seed.by(), patch,
                requireLinked, earthWorld, unlinkedLandmasses, cache, candidates);

        while (patch.size() < maxBlocks && (patch.size() < minBlocks || drySum < targetDryKm2)) {
            if (candidates.isEmpty()) break;
            double cx = sumX / patch.size();
            double cy = sumY / patch.size();

            BlockInfo best = null;
            double bestScore = Double.POSITIVE_INFINITY;
            for (long key : candidates) {
                BlockInfo info = cache.get(key);
                if (info == null) continue;
                int shared = sharedEdges(info.bx(), info.by(), patch);
                double dist = Math.hypot(info.bx() - cx, info.by() - cy);
                double compact = Math.max(0.72, 1.0 + 0.10 * dist - 0.08 * Math.max(0, shared - 1));
                double score = info.unitCost() * compact;
                if (best == null || score < bestScore - 1e-9
                        || (Math.abs(score - bestScore) <= 1e-9 && info.key() < best.key())) {
                    best = info;
                    bestScore = score;
                }
            }
            if (best == null) break;

            patch.add(best.key());
            candidates.remove(best.key());
            drySum += best.dryKm2();
            sumX += best.bx();
            sumY += best.by();

            addDryNeighbours(land, quoter, level, maxIdx, grid, best.bx(), best.by(), patch,
                    requireLinked, earthWorld, unlinkedLandmasses, cache, candidates);
        }

        return new ArrayList<>(patch);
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
