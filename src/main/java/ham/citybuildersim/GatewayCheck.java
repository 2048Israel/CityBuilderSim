package ham.citybuildersim;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * A city's gateway is the way the world is.
 * FS6 gives the coast its full counts before saving and checks the final coast
 * state directly; dated growth and live-versus-loaded identities remain hard.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. A STRIP OF LAND RUNNING ONE KNOWN WAY gives the gateway on that
 *      bearing, at the city's radius, with every returned bearing a multiple
 *      of the dial's step.
 *
 *   2. AN ISLAND FOUNDING has no gateway: land only within a small disc round
 *      the site is short of the reach.
 *
 *   3. TWO EQUAL ARMS, east and south, tie; the gateway is one of the two,
 *      chosen by the founding site's hash (two sites in the same cell that pick
 *      differently are shown when the offsets find them, else the site's own
 *      pick is asserted one of the two).
 *
 *   4. A HALF-PLANE OF LAND WEST ties every westward bearing, and the gateway
 *      is the middle of that wide arc (180), not the first westward bearing.
 *
 *   5. THE THRESHOLD is exact: a strip one cell short of the reach has no
 *      gateway, and a strip that just reaches has one.
 *
 *   6. THE DEFAULT WORLD is deterministic. If a gateway is found its point
 *      lies on the edge and on land; if none is found, the best land run is
 *      really short of the reach.
 *
 *   7. TWELVE REAL GENERATED WORLDS fire the mechanic at least once, so the
 *      rule is not only a fixture's.
 *
 *   8. A FULL TIE IS NOT DUE EAST FOR EVERYONE: an all-land ground, 24
 *      founding sites, gives every bearing a multiple of the step and at
 *      least 6 distinct bearings among them.
 *
 *   9. THE EARTH'S RULE: one larger place due north wins the north bearing;
 *      a nearer place whose way is sea is passed over for a farther clear
 *      one; an empty or null list falls back to the land rule.
 *
 *  10. THE SPINE IS LAID TOWARD THE GATEWAY: with gateway 90 (south) the
 *      first plots run down the hub's column, then the opposite arm; trimming
 *      takes the opposite arm first. With gateway 0 (east) the same on the
 *      row.
 *
 *  11. NO GATEWAY LAYS AS BEFORE: the row's two arms alternate first.
 *
 *  12. THE SIDECAR KEEPS IT: the current format writes and reads the gateway
 *      back, and the next layRuns keeps it and the same runs; a FORMAT 7
 *      sidecar is refused because it lacks the required dated history.
 *
 *  13. WHAT FINDING ONE COSTS: one real generated world, timed and printed.
 *
 *  14. THE WORLD LINE: a square city with a gateway and both nets laid has a
 *      world line for each net whose gate arm is laid; each line's point is
 *      the first plot the city does not own along the gate arm's heading, and
 *      its bearing is the gateway. With NO_GATEWAY there are none.
 *
 *  15. THE CACHE: two calls with nothing changed return equal lists; after a
 *      month's runs move changes(), the lines are recomputed equal to a fresh
 *      map's, not the same list.
 *
 *  16. THE LINE TO THE WORLD LEAVES ON LAND, ON A GENERATED COAST (FX2): a
 *      railway whose gate arm waits at the sea, with the city's own sea
 *      beyond it (FR0's walk crosses it), has its line start where an arm's
 *      track ends at the city's edge on dry ground and run out over dry
 *      ground, and every train's route lies on dry ground or on track. And
 *      over its months: the same city laid month by month from nothing to
 *      those counts over MapCheck.MONTHS months, each month's map holds no
 *      line's point and no train position on water (MapCheck.worldWaysOk()),
 *      and some months have a line and trains, so the run exercised it.
 *
 *  17. HALIFAX ON THE EARTH, when earth-2.bin is named: the same, on
 *      Jerus's founding site, where FR0's line lay across the harbour.
 *      Since ET6 the railway bridges the harbour's shallow water itself (a
 *      short crossing, TilePainter.RAIL_BRIDGE), so here its gate arm no
 *      longer waits at the sea but runs on to the city's edge: the fixture
 *      holds that, and section 16's generated coast keeps the arm that waits.
 *
 *  18. THE LABEL STAYS IN VIEW (LandMap.worldLabelAt): a line leaving
 *      through the right, top, bottom or top right corner of the view has its
 *      label whole inside the view, on the line; a part too short to hold it
 *      anywhere still has it in view; a part of no length has none.
 *
 *  19. A HIGHWAY THAT REACHES NO STREET IS NOT DRAWN (FX2): one Elevated
 *      Highway is laid and not drawn, the least count that reaches an
 *      arterial's ramp is found from both sides, and from there every
 *      highway plot the map draws lies in a piece with a ramp on a cell line.
 *
 *  20. TWO LINES LEAVING TOGETHER GET LABELS APART, OR ONE (FX5, Jerus
 *      2026-10-20: the highway's and the railway's "to the world" read
 *      "tetohe wodld"): two parts three pixels apart on one bearing are drawn
 *      by worldLabelAt() alone with their boxes overlapping (the fixture
 *      causes it); LandMap.worldLabels() keeps the first's place exactly and
 *      slides the second back along its own part until the boxes are clear
 *      by WORLD_LABEL_PAD; where the parts are too short for that, the second
 *      has none and the first names both (WORLD_BOTH_WORDS), inside the view;
 *      two lines on opposite sides of the view keep worldLabelAt()'s places
 *      to the pixel, none shared; a part of no length, or none at all, has no
 *      label and does not disturb the others.
 *
 *  21. THE COAST ACROSS A SAVE (CC1-M): section 16's coast city, saved at
 *      COAST_SAVED_AT, when its railway's main line has run on past an arm
 *      that waits at the sea, reads back the same map (same(), every arm's
 *      stoppedBy, written again byte for byte); and read back and reconciled
 *      beside the live map with the same counts and months - the month after
 *      with the counts held, on to MapCheck.MONTHS as they rose, and
 *      COAST_HELD months past it - the two maps and the sidecars they write
 *      are the same every month. A sidecar of FORMAT 12, which has neither
 *      stoppedBy nor the required dated history, is refused.
 *  22. THE TRAINS WHERE THE LINE TO THE WORLD IS HARD TO FIND (batch TN1,
 *      Jerus 2026-11-20: "trains no longer show up"): section 16's coast with
 *      no works has yards and no railway line, and its trains' routes start at
 *      the portal (the main arm's end), fade in over PORTAL_FADE, keep to the
 *      railway's ground and carry the month's trains; Haugesund on the Earth,
 *      when earth-2.bin is named, whose arm meets water within WORLD_PLOTS
 *      toward the gateway and straight on, has a line on its heading turned a
 *      corner, over dry land. Both had no train before TN1.
 *  23. A LINK'S SEARCH KEEPS EVERY TILE IT READS, AND READS THE SAME GROUND
 *      (AP2): a city that owns more tiles than the usual keep
 *      (CityMap.RUN_TILES_KEPT) draws every one again on each pass round them;
 *      between searching(true) and searching(false) (CityRuns.Ground) a second
 *      pass draws none, every plot reads as it did, and when the search ends
 *      the keep goes back to its usual size and the ground still reads the
 *      same; linkWay() opens and closes the search itself and finds the way a
 *      ground that keeps no more finds.
 *  24. A LINK'S SEARCH THAT FOUND NO WAY IS NOT RUN AGAIN UNTIL SOMETHING IT
 *      READ MOVES (SPD1-L, AP3): on a ground bought in rectangles, a purchase
 *      far from the box the search read leaves openLink() false with no search
 *      run, though the ground's version and `most` moved; a purchase that
 *      touches the box and opens a way, the other net covering a plot of the
 *      box, the highways' own cover there, the hub, a line, the ground's stamp
 *      with no fill and the sources each make it search again and answer as
 *      the bare search does; `most` holds the answer only while it does not
 *      pass the line the search reached. On the city's own ground a purchase
 *      leaves a box it did not fill unchanged and changes one it did, and a
 *      mark of another city's ground is no mark of it.
 *
 * WHY THIS EXISTS: batch FR0 finds the land's mirror of SeaRoutes' offing,
 * so the highway and railway know which way the world is. A fixture CAUSES
 * each condition rather than waiting for a map to. Batch FX2 sections 16 to
 * 19: Jerus's Halifax had the line to the world start on the harbour's open
 * water and every train run out over it, its label ran off the view, and the
 * first Elevated Highway stood alone in a block. Batch CC1-M section 21: a city read back
 * from its save laid its railway's main line again shorter, for good, on a coast, because
 * what had stopped each arm at the sea was not saved; the map after a load is the map
 * before it.
 */
public class GatewayCheck {

    static int fails = 0;

    /** The coast fixture's railway: each track type's count times this, 10 - enough track that the railway's gate arm reaches the coast and waits at the sea (section 16). */
    static final int COAST_TRACK_TIMES = 10;

    /** Section 21 installs coastCounts in its first month, causing the sea stop and the arm beyond it before saving. */
    static final int COAST_SAVED_AT = 1;

    /** The final months section 21 holds the counts after its dated growth. */
    static final int COAST_HELD = 10;

    /** Jerus's founding site, Halifax (section 17), in degrees. */
    static final double HALIFAX_LAT = 44.656780322078724, HALIFAX_LON = -63.613890005401984;

    /** The most Elevated Highways section 19 tries when it looks for the count that reaches a street. */
    static final int MOST_HIGHWAYS = 20;

    /** The tolerance of a position in plots or pixels, well below anything either measures. */
    static final double EPS = 1e-9;

    /** Where quietly() sends what the code under it prints, as section 23 lays its city: nowhere. */
    static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    /** Highways and railway lines the section 23 city is laid with, as the large fixtures here (gatewayCity(types, 100, 10)). */
    static final long HIGHWAYS = 100, TRACKS = 10;

    /** How many tiles of the section 23 city are read plot by plot, both ways: a handful, spread over the city. */
    static final int HANDFUL = 4;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-78s %s%n", label, ok ? "ok" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        System.out.printf("%-78s %s  %s%n", label, ok ? "ok" : "FAIL", detail);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(QUIET);
        try { r.run(); } finally { System.setOut(real); }
    }

    /** A square of owned dry ground the runs may lay on, -1 outside: a harness fixture for the spine. */
    static class BoxGround implements CityRuns.Ground {
        final long x0, y0, x1, y1;

        BoxGround(long x0, long y0, long x1, long y1) {
            this.x0 = x0; this.y0 = y0; this.x1 = x1; this.y1 = y1;
        }

        @Override public int at(long x, long y, int dir) {
            return x >= x0 && x <= x1 && y >= y0 && y <= y1 ? World.GRASS : -1;
        }

        @Override public long version() {
            return 1;
        }

        @Override public long[] box() {
            return new long[] { x0, y0, x1, y1 };
        }
    }

    /** The game's building templates, as the map draws them. */
    static BuildingVisual.Type[] gatewayTypes() {
        return BuildingVisual.table(new BuildingCatalog().load());
    }

    /**
     * The four sea terminals' ground in square feet, ids 94-97, as it was before SL1 (2026-10-28, main at 0.8.66): a Tanker Terminal, a Bulk
     * Terminal, a Container Terminal and a General Cargo Terminal. Section 21 (the coast across a save) is the one fixture whose geometry
     * does not survive SL1's terminals even with their boxes capped (BuildingVisual.BERTH_PLOTS_MOST, a Tanker Terminal's 44 plots now 244):
     * what it is about is the railway's main line running on past a gate arm that waits at the sea, round the shore's two terminals of each
     * kind. This retains the coast on which the old FORMAT 12 reload took the line back shorter; with capped boxes and the terminals' real
     * ground it was 297 plots either way, so that finding was absent. Today's current-format check keeps this geometry and every arm's stop
     * across the load; the obsolete FORMAT 12 itself is refused.
     */
    static final double[] GROUND_BEFORE_SL1 = { 430_556, 2_368_060, 2_152_782, 107_639 };

    /** ...with the four terminals on GROUND_BEFORE_SL1's ground: section 21's. */
    static BuildingVisual.Type[] gatewayTypesBeforeSL1() {
        List<BuildingsTemplate> catalogue = new BuildingCatalog().load();
        for (BuildingsTemplate t : catalogue) if (t.getId() >= 94 && t.getId() <= 97) t.setLandSqFt(GROUND_BEFORE_SL1[t.getId() - 94]);
        return BuildingVisual.table(catalogue);
    }

    /** The highway type's id. */
    static int highwayType(BuildingVisual.Type[] types) {
        for (int t = 0; t < types.length; t++) if (types[t] != null && types[t].road() == BuildingVisual.HIGHWAY) return t;
        return -1;
    }

    /** The first railway line type's id. */
    static int trackType(BuildingVisual.Type[] types) {
        for (int t = 0; t < types.length; t++) if (types[t] != null && types[t].track()) return t;
        return -1;
    }

    /** A square city on the default world's dry place with `highway` highways and `track` railway lines, its gateway found. */
    static CityMap gatewayCity(BuildingVisual.Type[] types, long highway, long track) {
        World world = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] place = MapCheck.dryPlace(world);
        long[] counts = new long[types.length];
        int h = highwayType(types), t = trackType(types);
        if (h >= 0) counts[h] = highway;
        if (t >= 0) counts[t] = track;
        return CityMap.square(Founding.DEFAULT_WORLD_SEED, place[0], place[1], types, 2, CityMap.DISTRICT * CityMap.DISTRICT,
                counts);
    }

    /** The longest run of land cells out from a cell, over every bearing - the harness's own look at the same ground. */
    static int bestRun(Gateways.Ground ground, long ci, long cj) {
        int best = 0;
        for (int deg = 0; deg < 360; deg += Gateways.BEARING_STEP) {
            double r = Math.toRadians(deg), c = Math.cos(r), s = Math.sin(r);
            int run = 0;
            for (int k = 1; k <= Gateways.RAY_CELLS; k++) {
                long i = Math.round(ci + c * k), j = Math.round(cj + s * k);
                if (!ground.land(i, j)) break;
                run = k;
            }
            if (run > best) best = run;
        }
        return best;
    }

    /** Lays a fresh spine toward `gateway` on a square box and proves the arm order: the toward arm first, the opposite arm only when it waits, and the opposite arm taken back first. */
    static void spineCase(int gateway, String toward, String opposite, boolean vertical, long siteX, long siteY, long cell) {
        long boxX0 = siteX - 20 * cell, boxX1 = siteX + 20 * cell;
        long boxY0 = siteY - 20 * cell, boxY1 = siteY + 20 * cell;
        CityRuns runs = new CityRuns();
        runs.setGateway(gateway);
        BoxGround ground = new BoxGround(boxX0, boxY0, boxX1, boxY1);
        List<long[]> noMines = new ArrayList<>();
        runs.layTo(1, 0, 0, 0, 0, ground, siteX, siteY, siteX, siteY, noMines);
        CityRuns.Net hw = runs.highways;
        long[] hub = hw.hub();
        long edge = vertical ? boxY1 - hub[1] : boxX1 - hub[0];
        runs.layTo(8, 0, 0, 0, 0, ground, siteX, siteY, siteX, siteY, noMines);
        boolean firstOk = true;
        int covered = 0;
        for (long y = boxY0; y <= boxY1; y++) {
            for (long x = boxX0; x <= boxX1; x++) {
                if (!CityRuns.covered(hw, x, y)) continue;
                covered++;
                if (vertical ? (x != hub[0] || y < hub[1]) : (y != hub[1] || x < hub[0])) firstOk = false;
            }
        }
        check("with gateway " + gateway + " the first plots all lie on the hub's " + (vertical ? "column" : "row") + " " + toward + " of it", firstOk && covered > 0);
        check("...and only the " + toward + " arm has grown",
                hw.arms.get(0).steps > 0 && hw.arms.get(1).steps == 0 && hw.arms.get(2).steps == 0 && hw.arms.get(3).steps == 0);
        runs.layTo(edge + 20, 0, 0, 0, 0, ground, siteX, siteY, siteX, siteY, noMines);
        int towardArm = hw.arms.get(0).steps;
        int oppositeArm = hw.arms.get(1).steps;
        boolean colOk = true;
        int towardSteps = 0, oppositeSteps = 0;
        for (long y = boxY0; y <= boxY1; y++) {
            for (long x = boxX0; x <= boxX1; x++) {
                if (!CityRuns.covered(hw, x, y)) continue;
                if (vertical ? x != hub[0] : y != hub[1]) colOk = false;
                else if (vertical ? y > hub[1] : x > hub[0]) towardSteps++;
                else if (vertical ? y < hub[1] : x < hub[0]) oppositeSteps++;
            }
        }
        check("...laid past the edge, the " + toward + " arm stops at the edge and the rest go to the opposite arm", colOk && towardSteps == towardArm && oppositeSteps == oppositeArm && towardArm > 0 && oppositeArm > 0);
        boolean outside = CityRuns.covered(hw, vertical ? hub[0] : boxX1 + 1, vertical ? boxY1 + 1 : hub[1])
                || CityRuns.covered(hw, vertical ? hub[0] : boxX0 - 1, vertical ? boxY0 - 1 : hub[1]);
        check("...and no highway plot lies outside the box", !outside);
        runs.layTo(1 + towardArm, 0, 0, 0, 0, ground, siteX, siteY, siteX, siteY, noMines);
        boolean trimOk = true;
        int keptToward = 0;
        for (long y = boxY0; y <= boxY1; y++) {
            for (long x = boxX0; x <= boxX1; x++) {
                if (!CityRuns.covered(hw, x, y)) continue;
                if (vertical ? x != hub[0] : y != hub[1]) trimOk = false;
                else if (vertical ? y < hub[1] : x < hub[0]) trimOk = false;
                else if (vertical ? y > hub[1] : x > hub[0]) keptToward++;
            }
        }
        check("...and taking back fewer plots takes from the " + opposite + " arm first, leaving the " + toward + " arm untouched", trimOk && keptToward == towardArm && hw.arms.get(1).steps == 0);
    }

    public static void main(String[] args) {
        int cell = SeaRoutes.CELL;
        long sc = 100;                                  // the site's cell, a synthetic world's middle
        long siteX = sc * cell + cell / 2, siteY = sc * cell + cell / 2;
        double radius = 2 * cell;                       // the city's edge, two cells out
        int reach = Gateways.reachCells(radius);

        /* ============ 1. a strip of land east ============ */
        System.out.println("--- a strip of land east ---");
        long strip = reach + 3L;
        Gateways.Ground east = (ci, cj) -> cj == sc && ci >= sc && ci <= sc + strip;
        Gateways.Gateway g = Gateways.of(east, siteX, siteY, radius);
        check("a strip east gives a gateway", g != null);
        check("...whose bearing is east (0)", g != null && g.bearing() == 0);
        check("...and whose bearing is a multiple of the step",
                g != null && g.bearing() % Gateways.BEARING_STEP == 0);
        double r = Math.toRadians(g == null ? 0 : g.bearing());
        check("...and whose point lies on the city's edge on that bearing",
                g != null && g.x() == Math.round(siteX + Math.cos(r) * radius)
                        && g.y() == Math.round(siteY + Math.sin(r) * radius));
        check("...and is the city's radius out",
                g != null && Math.abs(Math.hypot(g.x() - siteX, g.y() - siteY) - radius) <= 1.0);

        /* ============ 2. an island founding ============ */
        System.out.println("\n--- an island founding ---");
        long islandCells = Math.max(1, reach / 4);
        Gateways.Ground island = (ci, cj) -> {
            long di = ci - sc, dj = cj - sc;
            return di * di + dj * dj <= islandCells * islandCells;
        };
        check("land only within a small disc round the site has no gateway",
                Gateways.of(island, siteX, siteY, radius) == null);

        /* ============ 3. a tie ============ */
        System.out.println("\n--- a tie ---");
        long arm = reach + 2;
        Gateways.Ground tie = (ci, cj) ->
                (cj == sc && ci >= sc && ci <= sc + arm)        // east
                || (ci == sc && cj >= sc && cj <= sc + arm);    // south
        Gateways.Gateway tied = Gateways.of(tie, siteX, siteY, radius);
        check("equal arms east and south tie, and the gateway is one of the two lone tied bearings",
                tied != null && (tied.bearing() == 0 || tied.bearing() == 90));
        check("...and the tied bearing is a multiple of the step",
                tied != null && tied.bearing() % Gateways.BEARING_STEP == 0);
        double tr = Math.toRadians(tied == null ? 0 : tied.bearing());
        check("...and its point lies on the city's edge on that bearing",
                tied != null && tied.x() == Math.round(siteX + Math.cos(tr) * radius)
                        && tied.y() == Math.round(siteY + Math.sin(tr) * radius));
        int eastSite = -1, southSite = -1;
        for (int off = 0; off < cell; off++) {
            Gateways.Gateway pick = Gateways.of(tie, sc * cell + off, siteY, radius);
            if (pick == null) continue;
            if (pick.bearing() == 0 && eastSite < 0) eastSite = off;
            if (pick.bearing() == 90 && southSite < 0) southSite = off;
        }
        if (eastSite >= 0 && southSite >= 0) {
            check("two founding sites in the same cell pick different tied bearings (the hash, not the smaller bearing)", true);
            check("...one picks east", Gateways.of(tie, sc * cell + eastSite, siteY, radius).bearing() == 0);
            check("...and the other picks south", Gateways.of(tie, sc * cell + southSite, siteY, radius).bearing() == 90);
        } else {
            check("no two offsets in the cell pick differently; the site's own pick is one of the two", tied != null && (tied.bearing() == 0 || tied.bearing() == 90));
        }

        /* ============ 4. a half-plane of land west ============ */
        System.out.println("\n--- a half-plane of land west ---");
        Gateways.Ground west = (ci, cj) -> ci <= sc;
        Gateways.Gateway w = Gateways.of(west, siteX, siteY, radius);
        check("every westward bearing runs to the cap, and the gateway is the middle of that arc (180)",
                w != null && w.bearing() == 180);

        /* ============ 5. the threshold ============ */
        System.out.println("\n--- the threshold ---");
        long shortStrip = Math.max(0, reach - 1);
        Gateways.Ground shortOf = (ci, cj) -> cj == sc && ci >= sc && ci <= sc + shortStrip;
        check("a strip one cell short of the reach has no gateway",
                Gateways.of(shortOf, siteX, siteY, radius) == null);
        Gateways.Ground justReaches = (ci, cj) -> cj == sc && ci >= sc && ci <= sc + reach;
        Gateways.Gateway exact = Gateways.of(justReaches, siteX, siteY, radius);
        check("a strip that just reaches has one", exact != null);
        check("...on the east bearing", exact != null && exact.bearing() == 0);

        /* ============ 6. the default world ============ */
        System.out.println("\n--- the default world ---");
        World def = World.of(Founding.DEFAULT_WORLD_SEED);
        long fx = def.foundingX(), fy = def.foundingY();
        Gateways.Gateway da = Gateways.of(def, fx, fy, radius);
        Gateways.Gateway db = Gateways.of(def, fx, fy, radius);
        check("the default world's gateway is deterministic", java.util.Objects.equals(da, db));
        if (da != null) {
            double dr = Math.toRadians(da.bearing());
            check("...its point lies on the city's edge on that bearing",
                    da.x() == Math.round(fx + Math.cos(dr) * radius)
                            && da.y() == Math.round(fy + Math.sin(dr) * radius));
            Gateways.Ground ground = Gateways.ground(def);
            check("...and the cell at its point is land",
                    ground.land(Math.floorDiv(da.x(), cell), Math.floorDiv(da.y(), cell)));
            System.out.printf("  the default world has a gateway: bearing %d, run %d%n",
                    da.bearing(), da.run());
        } else {
            long sci = Math.floorDiv(fx, cell), scj = Math.floorDiv(fy, cell);
            Gateways.Ground ground = Gateways.ground(def);
            int bestDefault = bestRun(ground, sci, scj);
            check("...with none, its best land run is short of the reach", bestDefault < reach);
            System.out.printf("  the default world has no gateway: best land run %d, reach %d%n",
                    bestDefault, reach);
        }

        /* ============ 7. twelve real generated worlds ============ */
        System.out.println("\n--- twelve real generated worlds ---");
        long[] seeds = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 77 };
        int found = 0;
        for (long seed : seeds) {
            World world = World.of(seed);
            if (Gateways.of(world, world.foundingX(), world.foundingY(), radius) != null) found++;
        }
        System.out.printf("  gateway found on %d of %d worlds%n", found, seeds.length);
        check("at least one of the twelve worlds has a gateway", found > 0);

        /* ============ 8. a full tie is not due east for everyone ============ */
        System.out.println("\n--- a full tie is not due east for everyone ---");
        Gateways.Ground allLand = (ci, cj) -> true;
        Set<Integer> bearings = new TreeSet<>();
        int fullFound = 0;
        for (int k = 0; k < 24; k++) {
            long x = (sc + k) * cell + cell / 2, y = (sc - k) * cell + cell / 2;
            Gateways.Gateway full = Gateways.of(allLand, x, y, radius);
            if (full == null) continue;
            fullFound++;
            bearings.add(full.bearing());
        }
        check("an all-land ground finds a gateway at each of 24 founding sites", fullFound == 24);
        check("...and every full tie's bearing is a multiple of the step", bearings.stream().allMatch(b -> b % Gateways.BEARING_STEP == 0));
        check("...with at least 6 distinct bearings among them", bearings.size() >= 6);
        System.out.printf("  %d distinct bearings over 24 all-land sites%n", bearings.size());

        /* ============ 9. the Earth's rule ============ */
        System.out.println("\n--- the Earth's rule ---");
        List<long[]> oneNorth = List.of(new long[] { siteX, siteY - 5L * cell });
        Gateways.Gateway north = Gateways.of(allLand, siteX, siteY, radius, oneNorth);
        check("one larger place due north wins the north bearing (270)", north != null && north.bearing() == 270);
        Gateways.Ground seaNorth = (ci, cj) -> !(cj == sc - 2 && ci == sc);
        List<long[]> nearNorthThenEast = List.of(
                new long[] { siteX, siteY - 3L * cell },
                new long[] { siteX + 6L * cell, siteY });
        Gateways.Gateway passed = Gateways.of(seaNorth, siteX, siteY, radius, nearNorthThenEast);
        check("a nearer place whose way is sea is passed over for the farther clear one (east)",
                passed != null && passed.bearing() == 0);
        Gateways.Gateway landRule = Gateways.of(allLand, siteX, siteY, radius);
        Gateways.Gateway empty = Gateways.of(allLand, siteX, siteY, radius, List.of());
        check("an empty Earth list falls back to the land rule's own answer", empty != null && empty.equals(landRule));
        Gateways.Gateway nullList = Gateways.of(allLand, siteX, siteY, radius, null);
        check("...and a null list does too", nullList != null && nullList.equals(landRule));

        /* ============ 10. the spine is laid toward the gateway ============ */
        System.out.println("\n--- the spine is laid toward the gateway ---");
        spineCase(90, "south", "north", true, siteX, siteY, cell);
        spineCase(0, "east", "west", false, siteX, siteY, cell);

        /* ============ 11. no gateway lays as before ============ */
        System.out.println("\n--- no gateway lays as before ---");
        CityRuns old = new CityRuns();
        old.setGateway(CityRuns.NO_GATEWAY);
        long boxX0 = siteX - 20L * cell, boxX1 = siteX + 20L * cell;
        long boxY0 = siteY - 20L * cell, boxY1 = siteY + 20L * cell;
        BoxGround oldGround = new BoxGround(boxX0, boxY0, boxX1, boxY1);
        old.layTo(1, 0, 0, 0, 0, oldGround, siteX, siteY, siteX, siteY, new ArrayList<>());
        old.layTo(6, 0, 0, 0, 0, oldGround, siteX, siteY, siteX, siteY, new ArrayList<>());
        CityRuns.Net oldHw = old.highways;
        int eastSteps = 0, westSteps = 0;
        for (CityRuns.Arm a : oldHw.arms) {
            if (a.home == 0) eastSteps += a.steps;
            if (a.home == 4) westSteps += a.steps;
        }
        check("with no gateway the row's two arms both grow first", eastSteps > 0 && westSteps > 0);
        check("...and no column arm has grown yet", oldHw.arms.get(2).steps == 0 && oldHw.arms.get(3).steps == 0);

        /* ============ 12. the sidecar keeps it ============ */
        System.out.println("\n--- the sidecar keeps it ---");
        BuildingVisual.Type[] types = BuildingVisual.table(new BuildingCatalog().load());
        World world = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] place = MapCheck.dryPlace(world);
        long sx = place[0], sy = place[1];
        long[] counts = new long[types.length];
        int highway = -1;
        for (int t = 0; t < types.length; t++) if (types[t] != null && types[t].road() == BuildingVisual.HIGHWAY) highway = t;
        check("the catalog has a highway type", highway >= 0);
        if (highway >= 0) counts[highway] = 100;
        CityMap m = CityMap.square(Founding.DEFAULT_WORLD_SEED, sx, sy, types, 2, CityMap.DISTRICT * CityMap.DISTRICT, counts);
        System.out.printf("  the square city's gateway: %d%n", m.gateway());
        check("a square city's runs have found a gateway (or found none)", m.gateway() != CityRuns.GATEWAY_UNKNOWN);
        byte[] saved = m.writeSidecar(1);
        CityMap read = CityMap.readSidecar(saved, m.land(), res -> m.land().amountsInOrder(res), m.types(), 1, CityMap.stampIn(saved));
        check("the current sidecar writes the gateway and reads it back the same", read != null && read.gateway() == m.gateway());
        byte[] seven = m.writeSidecar(1, 7, true);
        CityMap read7 = CityMap.readSidecar(seven, m.land(), res -> m.land().amountsInOrder(res), m.types(), 1, CityMap.stampIn(seven));
        check("a FORMAT 7 sidecar is refused: it lacks the required dated history", read7 == null);
        if (read != null) read.layRuns(counts);
        check("...and the current sidecar's next layRuns keeps the same gateway and runs", read != null && read.gateway() == m.gateway()
                && read.runs().same(m.runs()));

        /* ============ 13. what finding one costs ============ */
        System.out.println("\n--- what finding one costs ---");
        World timedWorld = World.of(0);
        long t0 = System.nanoTime();
        Gateways.Gateway timed = Gateways.of(timedWorld, timedWorld.foundingX(), timedWorld.foundingY(), radius);
        double ms = (System.nanoTime() - t0) / 1e6;
        System.out.printf("  one real generated world's gateway found in %.3f ms (bearing %s)%n",
                ms, timed == null ? "none" : timed.bearing());

        /* ============ 14. the world line ============ */
        System.out.println("\n--- the world line ---");
        BuildingVisual.Type[] wtypes = gatewayTypes();
        int wh = highwayType(wtypes), wt = trackType(wtypes);
        check("the catalog has a highway and a track type", wh >= 0 && wt >= 0);
        CityMap wm = gatewayCity(wtypes, 100, 10);
        System.out.printf("  the world-line city's gateway: %d%n", wm.gateway());
        check("the fixture has a gateway", wm.gateway() >= 0);
        List<CityMap.WorldLine> lines = wm.worldLines();
        CityRuns.Net whw = wm.runs().highways(), wrail = wm.runs().rail();
        int hwArm = CityRuns.gateArm(whw, wm.gateway()), railArm = CityRuns.gateArm(wrail, wm.gateway());
        int hwLines = 0, railLines = 0;
        for (CityMap.WorldLine line : lines) {
            if (line.net() == CityRuns.HIGHWAYS) hwLines++;
            else if (line.net() == CityRuns.RAILWAY) railLines++;
            check("a world line's net is a highway or the railway",
                    line.net() == CityRuns.HIGHWAYS || line.net() == CityRuns.RAILWAY);
            check("...its bearing is the gateway", line.bearing() == wm.gateway());
            long px = (long) Math.floor(line.x()), py = (long) Math.floor(line.y());
            check("...its point is ground the city does not own", wm.runGround().at(px, py, -1) == -1);
            CityRuns.Net net = line.net() == CityRuns.HIGHWAYS ? whw : wrail;
            int a = CityRuns.gateArm(net, wm.gateway());
            CityRuns.Arm gateArm = net.arms.get(a);
            int h = gateArm.steps == 0 ? gateArm.home : gateArm.head;
            check("...and the plot one step back along the gate arm's heading is owned",
                    wm.runGround().at(px - CityRuns.DX[h], py - CityRuns.DY[h], -1) != -1);
        }
        check("worldLines() has one line for the highway, whose gate arm is laid", (hwArm >= 0) == (hwLines == 1));
        check("...and one for the railway, whose gate arm is laid", (railArm >= 0) == (railLines == 1));
        CityMap none = gatewayCity(wtypes, 100, 0);
        none.runs().setGateway(CityRuns.NO_GATEWAY);
        check("with NO_GATEWAY set there are no world lines", none.worldLines().isEmpty());

        /* ============ 15. the cache ============ */
        System.out.println("\n--- the cache ---");
        BuildingVisual.Type[] ctypes = gatewayTypes();
        int ch = highwayType(ctypes), ct = trackType(ctypes);
        CityMap small = gatewayCity(ctypes, 1, 1);
        List<CityMap.WorldLine> first = small.worldLines();
        List<CityMap.WorldLine> second = small.worldLines();
        check("two calls with nothing changed return equal lists", first.equals(second));
        long changesBefore = small.changes();
        long[] grown = small.totals().clone();
        grown[ch] = 100;
        grown[ct] = 10;
        boolean moved = small.layRuns(grown);
        check("a month's runs move changes()", moved && small.changes() > changesBefore);
        CityMap fresh = gatewayCity(ctypes, 100, 10);
        check("after the runs move, the world lines are recomputed equal to a fresh map's",
                small.worldLines().equals(fresh.worldLines()));

        coastSection();
        coastMonths();
        halifaxSection();
        labelSection();
        undrawnSection();
        togetherSection();
        coastAcrossASave();
        trainsWithoutALine();
        theLinksTiles();
        keptLinkSearch();

        System.out.println();
        System.out.println(fails == 0 ? "The gateways are found." : fails + " FAILED");
        System.exit(fails);
    }

    /* ============ AP2: a link's search keeps every tile it reads ============ */

    /** One owned plot of every owned tile of the ground's box, in the order the tiles lie (rows from the north-west). */
    static long[][] onePlotATile(CityRuns.Ground g) {
        long[] box = g.box();
        List<long[]> plots = new ArrayList<>();
        for (long ty = Math.floorDiv(box[1], World.TILE); ty <= Math.floorDiv(box[3], World.TILE); ty++) {
            for (long tx = Math.floorDiv(box[0], World.TILE); tx <= Math.floorDiv(box[2], World.TILE); tx++) {
                long[] one = null;
                for (int iy = 0; iy < World.TILE && one == null; iy++) {
                    for (int ix = 0; ix < World.TILE && one == null; ix++) {
                        long x = tx * World.TILE + ix, y = ty * World.TILE + iy;
                        if (g.at(x, y, -1) >= 0) one = new long[] { x, y };
                    }
                }
                if (one != null) plots.add(one);
            }
        }
        return plots.toArray(new long[0][]);
    }

    /** What the ground reads at each plot, in order. */
    static int[] pass(CityRuns.Ground g, long[][] plots) {
        int[] v = new int[plots.length];
        for (int i = 0; i < plots.length; i++) v[i] = g.at(plots[i][0], plots[i][1], -1);
        return v;
    }

    /** What the ground reads at every plot of tile (tx, ty), row by row. */
    static int[] wholeTile(CityRuns.Ground g, long tx, long ty) {
        int[] v = new int[World.TILE * World.TILE];
        for (int iy = 0; iy < World.TILE; iy++) {
            for (int ix = 0; ix < World.TILE; ix++) v[iy * World.TILE + ix] = g.at(tx * World.TILE + ix, ty * World.TILE + iy, -1);
        }
        return v;
    }

    static void theLinksTiles() {
        System.out.println("--- a link's search keeps every tile it reads, and reads the same ground (AP2) ---");
        World world = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] place = MapCheck.dryPlace(world);
        BuildingVisual.Type[] types = gatewayTypes();
        long[] counts = new long[types.length];
        int highway = highwayType(types), track = trackType(types);
        if (highway >= 0) counts[highway] = HIGHWAYS;
        if (track >= 0) counts[track] = TRACKS;
        // The smallest square of districts whose tiles are more than the usual keep.
        int tilesADistrict = CityMap.TILES_A_SIDE * CityMap.TILES_A_SIDE;
        int side = (int) Math.ceil(Math.sqrt((CityMap.RUN_TILES_KEPT + 1.0) / tilesADistrict));
        CityMap[] made = new CityMap[1];
        quietly(() -> made[0] = CityMap.square(Founding.DEFAULT_WORLD_SEED, place[0], place[1], types, side, CityMap.DISTRICT * CityMap.DISTRICT, counts));
        CityMap map = made[0];
        CityRuns.Ground ground = map.runGround();

        long[][] plots = onePlotATile(ground);
        int tiles = plots.length;
        report("fixture: the city owns more tiles than the usual keep, and fewer than the search's",
                tiles > CityMap.RUN_TILES_KEPT && tiles <= CityMap.RUN_SEARCH_TILES_KEPT,
                tiles + " tiles owned on a " + side + " x " + side + " districts square (keep " + CityMap.RUN_TILES_KEPT
                        + ", search " + CityMap.RUN_SEARCH_TILES_KEPT + ")");
        report("fixture: the keep in a search is above the usual keep, as the model's two constants stand",
                CityMap.RUN_SEARCH_TILES_KEPT > CityMap.RUN_TILES_KEPT, CityMap.RUN_TILES_KEPT + " then " + CityMap.RUN_SEARCH_TILES_KEPT);

        // A plot the city does not own reads -1 and draws no tile.
        long[] box = ground.box();
        long drawnBefore = map.runTilesDrawn();
        check("a plot the city does not own reads -1 and draws no tile",
                ground.at(box[0] - 1, box[1], -1) == -1 && ground.at(box[2] + 1, box[3], -1) == -1 && map.runTilesDrawn() == drawnBefore);

        /* (a) the usual keep: a pass round more tiles than it holds draws every tile again. */
        int[] a1 = pass(ground, plots);
        long d0 = map.runTilesDrawn();
        int[] a2 = pass(ground, plots);
        long drawnAgain = map.runTilesDrawn() - d0;
        report("with the usual keep a second pass round every tile draws them again (the keep thrashes on this many)",
                drawnAgain > CityMap.RUN_TILES_KEPT, drawnAgain + " tiles drawn on the second pass of " + tiles);
        check("...and reads what the first pass read", Arrays.equals(a1, a2));
        check("...every plot read is ground (not -1) on a city that owns it all", allOwned(a1));
        check("...and the keep held no more than the usual size", map.runTilesHeld() <= CityMap.RUN_TILES_KEPT);

        /* (b) a search: every tile kept. */
        ground.searching(true);
        long drawnFirst = map.runTilesDrawn();
        int[] b1 = pass(ground, plots);
        drawnFirst = map.runTilesDrawn() - drawnFirst;
        long d1 = map.runTilesDrawn();
        int[] b2 = pass(ground, plots);
        long drawnSecond = map.runTilesDrawn() - d1;
        int held = map.runTilesHeld();
        report("in a search the second pass draws no tile", drawnSecond == 0,
                drawnFirst + " tiles drawn on its first pass, " + drawnSecond + " on its second");
        check("...every value equals the usual keep's", Arrays.equals(a1, b1) && Arrays.equals(a1, b2));
        report("...and the keep holds more than the usual size, all the tiles read", held > CityMap.RUN_TILES_KEPT && held == tiles,
                held + " tiles held of " + tiles);
        int ownedIn = map.runOwnedHeld()[0];
        report("...and so does the keep of what the city owns, every tile read", ownedIn > CityMap.RUN_TILES_KEPT && ownedIn == tiles,
                ownedIn + " tiles' ownership held of " + tiles);

        // Every plot of a handful of tiles, in the search and after it, against the world's own terrain.
        int[][] inSearch = new int[HANDFUL][];
        long[][] handful = new long[HANDFUL][];
        for (int i = 0; i < HANDFUL; i++) {
            long[] p = plots[(int) ((long) i * (tiles - 1) / (HANDFUL - 1))];
            handful[i] = new long[] { Math.floorDiv(p[0], World.TILE), Math.floorDiv(p[1], World.TILE) };
            inSearch[i] = wholeTile(ground, handful[i][0], handful[i][1]);
        }

        /* (c) the search ends: the keep goes back to its usual size and the ground reads the same. */
        ground.searching(false);
        report("when the search ends the keep goes back to the usual size", map.runTilesHeld() <= CityMap.RUN_TILES_KEPT,
                map.runTilesHeld() + " tiles held after, of " + held + " in the search");
        int[] ownedAfter = map.runOwnedHeld();
        report("...and so do both keeps of what the city owns, the masked and the raw",
                ownedAfter[0] <= CityMap.RUN_TILES_KEPT && ownedAfter[1] <= CityMap.RUN_TILES_KEPT,
                ownedAfter[0] + " tiles' ownership held after, of " + ownedIn + " in the search; " + ownedAfter[1]
                        + " raw (kept only while the city holds a picture of its landmasses)");
        int[] c1 = pass(ground, plots);
        check("...and a pass reads the same values again", Arrays.equals(a1, c1));

        boolean whole = true, world1 = true;
        byte[] terrain = new byte[World.TILE * World.TILE];
        for (int i = 0; i < HANDFUL; i++) {
            int[] after = wholeTile(ground, handful[i][0], handful[i][1]);
            world.tileTerrain(handful[i][0], handful[i][1], terrain);
            whole &= Arrays.equals(inSearch[i], after);
            for (int k = 0; k < terrain.length; k++) world1 &= after[k] == terrain[k] && inSearch[i][k] == terrain[k];
        }
        check("every plot of " + HANDFUL + " tiles reads the same in a search as out of one", whole);
        check("...and is the world's own terrain for it (World.tileTerrain())", world1);

        /* (d) linkWay() itself opens the search on the ground it is given and closes it, and finds the way a ground that keeps no more finds. */
        int[] calls = new int[2];
        CityRuns.Ground counted = new CityRuns.Ground() {
            @Override public int at(long x, long y, int dir) { return ground.at(x, y, dir); }
            @Override public long version() { return ground.version(); }
            @Override public long[] box() { return ground.box(); }
            @Override public void searching(boolean on) { calls[on ? 0 : 1]++; ground.searching(on); }
        };
        CityRuns.Ground plain = new CityRuns.Ground() {
            @Override public int at(long x, long y, int dir) { return ground.at(x, y, dir); }
            @Override public long version() { return ground.version(); }
            @Override public long[] box() { return ground.box(); }
        };
        CityRuns.Net hw = map.runs().highways();
        long drawnSearch = map.runTilesDrawn();
        CityRuns.LinkWay kept = CityRuns.linkWay(hw, map.runs().rail(), counted, 0, CityRuns.plotsOf(hw, 0), -1, 0, CityRuns.hubOf(hw, 0), LINK_DISTRICTS);
        drawnSearch = map.runTilesDrawn() - drawnSearch;
        report("linkWay() opens a search on its ground and closes it, once each", calls[0] == 1 && calls[1] == 1,
                calls[0] + " opened, " + calls[1] + " closed; " + drawnSearch + " tiles drawn");
        check("...and the ground keeps its usual size after it", map.runTilesHeld() <= CityMap.RUN_TILES_KEPT);
        CityRuns.LinkWay bare = CityRuns.linkWay(hw, map.runs().rail(), plain, 0, CityRuns.plotsOf(hw, 0), -1, 0, CityRuns.hubOf(hw, 0), LINK_DISTRICTS);
        report("...and the way it finds is the way found on a ground that keeps no more (searching() not passed on)", sameWay(kept, bare),
                kept == null ? "no way, both" : "from (" + kept.sx() + ", " + kept.sy() + ") to " + (kept.kind() == 0 ? "row " : "column ") + kept.v()
                        + ", " + kept.legs().length + " legs");
    }

    /** How many districts out from the hub section 23's link looks for a line (linkWay()'s `most`): one, the nearest ring of candidates. */
    static final long LINK_DISTRICTS = 1;

    /** Two planned ways are one way: the same start, line and legs (null, no way, is one only with null). */
    static boolean sameWay(CityRuns.LinkWay a, CityRuns.LinkWay b) {
        if (a == null || b == null) return a == b;
        return a.sx() == b.sx() && a.sy() == b.sy() && a.kind() == b.kind() && a.v() == b.v() && Arrays.deepEquals(a.legs(), b.legs());
    }

    static boolean allOwned(int[] v) {
        for (int x : v) if (x < 0) return false;
        return true;
    }

    /* ============ SPD1-L (AP3): a link's search that found no way is kept with what it read ============ */

    /** The founding site of section 24's fixtures: a highway crossing, so the highways' hub lies on it. */
    static final long KEPT_SITE = 128L * CityRuns.CELL + CityRuns.HIGHWAY_AT;

    /** How far round the hub a one-piece stuck link's ground reaches, in plots: inside CityRuns.APART, so no candidate line lies within it. */
    static final long KEPT_REACH = CityRuns.CELL;

    /**
     * A ground owned in rectangles bought one after another (as the city's LandGrid has its fills), -1 outside them. `stamp` stands for what
     * moves the real ground with no fill: a shore, a landmass, the centre. `boxOverride` makes box() lag behind what is owned, as a case needs.
     */
    static final class FillGround implements CityRuns.Ground {
        record Mark(FillGround of, int fills, long stamp) { }

        final List<long[]> rects = new ArrayList<>();
        long stamp;
        long[] boxOverride;

        FillGround fill(long x0, long y0, long x1, long y1) {
            rects.add(new long[] { x0, y0, x1, y1 });
            return this;
        }

        @Override public int at(long x, long y, int dir) {
            for (long[] r : rects) if (x >= r[0] && x <= r[2] && y >= r[1] && y <= r[3]) return World.GRASS;
            return -1;
        }

        @Override public long version() {
            return rects.size() + stamp;
        }

        @Override public long[] box() {
            if (boxOverride != null) return boxOverride.clone();
            long[] b = { Long.MAX_VALUE, Long.MAX_VALUE, Long.MIN_VALUE, Long.MIN_VALUE };
            for (long[] r : rects) {
                b[0] = Math.min(b[0], r[0]);
                b[1] = Math.min(b[1], r[1]);
                b[2] = Math.max(b[2], r[2]);
                b[3] = Math.max(b[3], r[3]);
            }
            return b;
        }

        @Override public Object mark() {
            return new Mark(this, rects.size(), stamp);
        }

        @Override public boolean unchangedWithin(Object mark, long x0, long y0, long x1, long y1) {
            if (!(mark instanceof Mark m) || m.of() != this || m.stamp() != stamp) return false;
            for (int i = m.fills(); i < rects.size(); i++) {
                long[] r = rects.get(i);
                if (r[0] <= x1 && r[2] >= x0 && r[1] <= y1 && r[3] >= y0) return false;
            }
            return true;
        }
    }

    /** The highways' two pieces: x below `splitX` is piece 0, the rest piece 1, whose weight (1000 against 1) draws almost every plot dealt. */
    static final class TwoPieces implements CityRuns.Pieces {
        final long splitX;
        final long[][] hubs;

        TwoPieces(long splitX, long[] hub0, long[] hub1) {
            this.splitX = splitX;
            this.hubs = new long[][] { hub0, hub1 };
        }

        @Override public int count() { return 2; }
        @Override public int pieceOf(long x, long y) { return x < splitX ? 0 : 1; }
        @Override public long weight(int p) { return p == 0 ? 1 : 1000; }
        @Override public long[] hub(int p) { return hubs[p]; }
    }

    /**
     * One fixture of section 24: highways laid from the founding site on a big ground (as spineCase lays them), and a small ground of its own,
     * a square round the site, that the link of `piece` is searched on: no line is within it, so the search finds no way.
     */
    static final class Stuck {
        final CityRuns runs = new CityRuns();
        final BoxGround big = new BoxGround(KEPT_SITE - 20L * CityRuns.CELL, KEPT_SITE - 20L * CityRuns.CELL,
                KEPT_SITE + 20L * CityRuns.CELL, KEPT_SITE + 20L * CityRuns.CELL);
        final CityRuns.Pieces pieces;
        final FillGround g = new FillGround();
        final int piece;

        Stuck(boolean two, int piece) {
            this.piece = piece;
            pieces = two ? new TwoPieces(KEPT_SITE + CityRuns.CELL, new long[] { KEPT_SITE, KEPT_SITE },
                    new long[] { KEPT_SITE + 2L * CityRuns.CELL, KEPT_SITE + CityRuns.CELL }) : CityRuns.ONE_PIECE;
            runs.setGateway(CityRuns.NO_GATEWAY);
            lay(two ? 2 : 1, 0);
            // The two-piece cases also need to fit the second hub after moving it one cell east.
            long reach = two ? 3L * CityRuns.CELL : KEPT_REACH;
            g.fill(KEPT_SITE - reach, KEPT_SITE - reach, KEPT_SITE + reach, KEPT_SITE + reach);
        }

        /** The runs laid to `highway` and `track` plots on the big ground. */
        void lay(long highway, long track) {
            runs.layTo(highway, track, new ArrayList<>(), 0, big, KEPT_SITE, KEPT_SITE, KEPT_SITE, KEPT_SITE, new ArrayList<>(), new ArrayList<>(), pieces);
        }

        CityRuns.Net hw() { return runs.highways; }
        CityRuns.Net rail() { return runs.rail; }
        long[] hub() { return CityRuns.hubOf(runs.highways, piece); }

        /** The piece's kept search, or null. */
        CityRuns.KeptSearch kept() {
            CityRuns.KeptSearch[] all = runs.highways.keptSearch;
            return piece < all.length ? all[piece] : null;
        }
    }

    /** What one openLink() did: whether it opened a way, how many searches it ran, how many it held, and whether its answer is the bare search's (null for no way; else the way it laid). */
    record Opened(boolean opened, long searched, long held, boolean agrees) { }

    /** linkWay()'s `most` as openLink() works it out: the districts from the hub to the farthest edge of the ground's box, and one more. */
    static long mostOf(CityRuns.Ground g, long[] hub) {
        long[] b = g.box();
        long reach = Math.max(Math.max(Math.abs(b[0] - hub[0]), Math.abs(b[2] - hub[0])), Math.max(Math.abs(b[1] - hub[1]), Math.abs(b[3] - hub[1])));
        return reach / CityRuns.APART + 1;
    }

    /** Whether the last corridor, interchange and arm of the net are the way w laid by openLink(). */
    static boolean laidWay(CityRuns.Net hw, CityRuns.LinkWay w) {
        if (w == null || hw.corridors.isEmpty() || hw.interchanges.isEmpty() || hw.arms.isEmpty()) return false;
        long[] c = hw.corridors.get(hw.corridors.size() - 1);
        CityRuns.Interchange at = hw.interchanges.get(hw.interchanges.size() - 1);
        CityRuns.Arm link = hw.arms.get(hw.arms.size() - 1);
        return CityRuns.corridorRole(c) == CityRuns.LINK && c[0] == w.kind() && c[1] == w.v() && at.x() == w.sx() && at.y() == w.sy()
                && Arrays.deepEquals(link.plan, w.legs());
    }

    /** openLink() for the fixture's piece, with the bare search (linkWay(), the same `most`) run first for what it should answer. */
    static Opened open(Stuck k) {
        CityRuns.Net hw = k.hw();
        long[] hub = k.hub();
        CityRuns.LinkWay bare = CityRuns.linkWay(hw, k.rail(), k.g, k.piece, CityRuns.plotsOf(hw, k.piece), -1, 0, hub, mostOf(k.g, hub));
        long s0 = CityRuns.LINK_SEARCHES.get(), h0 = CityRuns.KEPT_HELD.get();
        boolean opened = CityRuns.openLink(hw, k.rail(), k.g, k.piece);
        return new Opened(opened, CityRuns.LINK_SEARCHES.get() - s0, CityRuns.KEPT_HELD.get() - h0, opened ? laidWay(hw, bare) : bare == null);
    }

    /** A fresh fixture, labelled `what`: its first search finds no way and is kept, and a second with nothing moved is held. */
    static Stuck stuckFixture(String what, boolean two, int piece) {
        Stuck k = new Stuck(two, piece);
        Opened first = open(k);
        Opened again = open(k);
        report("(" + what + ") fixture: the piece's first search finds no way, runs once and is kept",
                !first.opened() && first.searched() == 1 && k.kept() != null && CityRuns.plotsOf(k.hw(), piece)[0].length >= 1,
                CityRuns.plotsOf(k.hw(), piece)[0].length + " plots of piece " + piece + ", " + (two ? "two pieces" : "one piece"));
        check("(" + what + ") fixture: ...and a second with nothing moved is held and runs no search", !again.opened() && again.searched() == 0 && again.held() == 1);
        return k;
    }

    /** Whether net n's own state in the kept box differs from what the kept search read: its cover there. */
    static boolean coverMoved(CityRuns.Net n, CityRuns.KeptSearch ks, boolean own) {
        long[] now = CityRuns.coverWithin(n, ks.x0, ks.y0, ks.x1, ks.y1);
        return !Arrays.equals(now, own ? ks.own : ks.near);
    }

    static void keptLinkSearch() {
        System.out.println("--- a link's search that found no way is not run again until something it read moves (SPD1-L, AP3) ---");
        boolean verify = CityRuns.verifyKept;
        CityRuns.verifyKept = false;
        try {
            keptLogic();
            keptRealGround();
        } finally {
            CityRuns.verifyKept = verify;
        }
    }

    /** Part A: the logic, on a ground that is rectangles bought one after another. */
    static void keptLogic() {
        long apart = CityRuns.APART;
        /* 1. the stuck link */
        Stuck k = new Stuck(false, 0);
        long[] hub = k.hub();
        report("fixture: the highways hold their hub plot alone, on the founding site's crossing, and the ground reaches less than a district from it",
                k.hw().plots == 1 && hub[0] == KEPT_SITE && hub[1] == KEPT_SITE && KEPT_REACH < apart,
                k.hw().plots + " plot, hub (" + hub[0] + ", " + hub[1] + "), the ground " + KEPT_REACH + " plots round it, a district " + apart);
        long searches0 = CityRuns.LINK_SEARCHES.get();
        Opened first = open(k);
        CityRuns.KeptSearch ks = k.kept();
        check("a piece whose ground holds no line within reach: openLink() opens no link", !first.opened());
        report("...and runs its search once", first.searched() == 1 && CityRuns.LINK_SEARCHES.get() - searches0 == 2,
                first.searched() + " by openLink(), " + (CityRuns.LINK_SEARCHES.get() - searches0) + " counting the bare one beside it");
        check("...and keeps it with the box it popped grown by one plot",
                ks != null && ks.x0 == hub[0] - KEPT_REACH - 1 && ks.x1 == hub[0] + KEPT_REACH + 1 && ks.y0 == hub[1] - KEPT_REACH - 1 && ks.y1 == hub[1] + KEPT_REACH + 1);

        /* 2. a purchase far from the box: its answer held, though the version and `most` moved */
        long version0 = k.g.version(), most0 = ks.most;
        k.g.fill(hub[0] + 2 * apart - 5, hub[1] - 5, hub[0] + 2 * apart + 5, hub[1] + 5);
        long mostNow = mostOf(k.g, hub);
        report("fixture: a purchase two districts out, nowhere near the search's box, moves the ground's version and grows `most`",
                k.g.version() != version0 && mostNow > most0 && k.g.rects.get(1)[0] > ks.x1 + 1,
                "version " + version0 + " to " + k.g.version() + ", most " + most0 + " to " + mostNow);
        Opened far = open(k);
        check("a purchase far from the box: openLink() still finds no way", !far.opened());
        report("...and runs no search: the kept failure holds", far.searched() == 0 && far.held() == 1, far.searched() + " run, " + far.held() + " held");
        check("...and the bare search, with the grown `most`, finds no way either: the held answer is right", far.agrees());

        /* 3. a purchase that touches the box and opens a way to a line */
        k.g.fill(hub[0] + KEPT_REACH + 1, hub[1] + 4, hub[0] + apart + 3, hub[1] + 6);
        check("fixture: a strip bought from the box's edge to past the column one district east meets the kept box", k.g.rects.get(2)[0] <= ks.x1 && k.g.rects.get(2)[2] > ks.x1);
        int corridors = k.hw().corridors.size();
        Opened touched = open(k);
        report("a purchase that touches the box and opens a way to a line: openLink() searches again", touched.searched() == 1 && touched.held() == 0,
                touched.searched() + " run, " + touched.held() + " held");
        check("...and returns true, a link opened to the column one district east of the hub",
                touched.opened() && k.hw().corridors.size() == corridors + 1 && k.hw().corridors.get(corridors)[0] == 1 && k.hw().corridors.get(corridors)[1] == hub[0] + apart);
        check("...and the way it laid is the way the bare search finds", touched.agrees());

        /* 4. each other input, on a fresh stuck fixture */
        // (a) the other net covers a plot inside the box
        Stuck a = stuckFixture("a: the railway", false, 0);
        long[][] aFrom = CityRuns.plotsOf(a.hw(), 0);
        CityRuns.KeptSearch aKept = a.kept();
        a.lay(1, 3);
        int railIn = 0;
        for (long y = aKept.y0; y <= aKept.y1; y++) for (long x = aKept.x0; x <= aKept.x1; x++) if (CityRuns.covered(a.rail(), x, y)) railIn++;
        report("(a) fixture: the railway now covers plots inside the kept box, and the highways' plots did not move",
                railIn > 0 && Arrays.deepEquals(aFrom, CityRuns.plotsOf(a.hw(), 0)) && a.g.version() == 1 && coverMoved(a.rail(), aKept, false),
                railIn + " railway plots in the box");
        Opened ao = open(a);
        check("(a) the other net covering a plot inside the box: openLink() searches again", ao.searched() == 1 && ao.held() == 0);
        check("(a) ...and its answer is the bare search's", ao.agrees());

        // (b) the highways' own cover changes in the box, with no plot of this piece's moved: another piece's arms grow
        Stuck b = stuckFixture("b: the highways' own cover", true, 0);
        long[][] bFrom = CityRuns.plotsOf(b.hw(), 0);
        CityRuns.KeptSearch bKept = b.kept();
        long otherBefore = CityRuns.plotsOf(b.hw(), 1)[0].length;
        b.lay(12, 0);
        report("(b) fixture: piece 1's arms grew inside the kept box, and piece 0's plots, the ground and the other net did not move",
                CityRuns.plotsOf(b.hw(), 1)[0].length > otherBefore && Arrays.deepEquals(bFrom, CityRuns.plotsOf(b.hw(), 0)) && coverMoved(b.hw(), bKept, true)
                        && !coverMoved(b.rail(), bKept, false) && b.g.version() == 1,
                "piece 1 holds " + CityRuns.plotsOf(b.hw(), 1)[0].length + " plots, " + otherBefore + " before");
        Opened bo = open(b);
        check("(b) the highways' own cover changing in the box: openLink() searches again", bo.searched() == 1 && bo.held() == 0);
        check("(b) ...and its answer is the bare search's", bo.agrees());

        // Lengthen an existing stretch of piece 1 without adding a bucket entry.
        bKept = b.kept();
        long[] otherHub = CityRuns.hubOf(b.hw(), 1);
        int armIndex = CityRuns.coverer(b.hw(), otherHub[0] + 1, otherHub[1], -1);
        CityRuns.Arm arm = b.hw().arms.get(armIndex);
        int stretch = arm.segs - 1, steps = arm.segSteps[stretch];
        long nextX = arm.x + 1, nextY = arm.y;
        long district = CityRuns.districtKey(nextX, nextY);
        long[] bucket = b.hw().buckets.get(district).clone();
        int entries = b.hw().bucketN.get(district);
        boolean coveredBefore = CityRuns.covered(b.hw(), nextX, nextY);
        int stepped = CityRuns.step(b.hw(), b.rail(), armIndex, arm, b.big, Long.MAX_VALUE, new int[1]);
        report("(b) fixture: an existing stretch gained a covered plot inside the kept box with the same bucket entries",
                stepped == CityRuns.STEPPED && arm.segs == stretch + 1 && arm.segSteps[stretch] == steps + 1
                        && !coveredBefore && CityRuns.covered(b.hw(), nextX, nextY)
                        && nextX >= bKept.x0 && nextX <= bKept.x1 && nextY >= bKept.y0 && nextY <= bKept.y1
                        && entries == b.hw().bucketN.get(district) && Arrays.equals(bucket, b.hw().buckets.get(district)),
                steps + " to " + arm.segSteps[stretch] + " steps, " + entries + " bucket entries before growth");
        check("(b) fixture: the kept search, piece 0's sources, hub and lines, the ground, the other net and `most` stayed the same",
                b.kept() == bKept && Arrays.deepEquals(bFrom, CityRuns.plotsOf(b.hw(), 0)) && b.hub()[0] == bKept.hubX && b.hub()[1] == bKept.hubY
                        && Arrays.equals(CityRuns.linesOf(b.hw(), 0), bKept.lines) && b.g.unchangedWithin(bKept.ground, bKept.x0, bKept.y0, bKept.x1, bKept.y1)
                        && !coverMoved(b.rail(), bKept, false) && mostOf(b.g, b.hub()) == bKept.most);
        Opened grown = open(b);
        check("(b) an existing stretch growing in the same bucket: openLink() searches again", grown.searched() == 1 && grown.held() == 0);
        check("(b) ...and its answer after stretch growth is the bare search's", grown.agrees());

        // (c) the hub moves: the model moves a hub only by reset(), which empties the kept search with it, so the piece's hub field is set
        Stuck c = stuckFixture("c: the hub", true, 1);
        CityRuns.KeptSearch cKept = c.kept();
        long[][] cFrom = CityRuns.plotsOf(c.hw(), 1);
        long[] cLines = CityRuns.linesOf(c.hw(), 1);
        c.hw().pieceHubs.get(1)[0] += CityRuns.CELL;
        report("(c) fixture: piece 1's hub moved one cell east; its plots, lines, cover, `most` and the ground did not",
                Arrays.deepEquals(cFrom, CityRuns.plotsOf(c.hw(), 1)) && Arrays.equals(cLines, CityRuns.linesOf(c.hw(), 1)) && !coverMoved(c.hw(), cKept, true)
                        && !coverMoved(c.rail(), cKept, false) && mostOf(c.g, c.hub()) == cKept.most && c.hub()[0] != cKept.hubX,
                "hub x " + cKept.hubX + " to " + c.hub()[0]);
        Opened co = open(c);
        check("(c) the hub moving: openLink() searches again", co.searched() == 1 && co.held() == 0);
        check("(c) ...and its answer is the bare search's", co.agrees());

        cKept = c.kept();
        c.hw().pieceHubs.get(1)[1] -= CityRuns.CELL;
        check("(c) fixture: piece 1's hub moved one cell north; its x, plots, lines, cover, `most` and the ground stayed the same",
                c.hub()[0] == cKept.hubX && c.hub()[1] == cKept.hubY - CityRuns.CELL
                        && Arrays.deepEquals(cFrom, CityRuns.plotsOf(c.hw(), 1)) && Arrays.equals(cLines, CityRuns.linesOf(c.hw(), 1))
                        && !coverMoved(c.hw(), cKept, true) && !coverMoved(c.rail(), cKept, false) && mostOf(c.g, c.hub()) == cKept.most
                        && c.g.unchangedWithin(cKept.ground, cKept.x0, cKept.y0, cKept.x1, cKept.y1));
        Opened north = open(c);
        check("(c) the hub moving north: openLink() searches again", north.searched() == 1 && north.held() == 0);
        check("(c) ...and its answer after moving north is the bare search's", north.agrees());

        // (d) a corridor is added to the piece (a line it has: a harness's entry of two numbers is piece 0's, a crossing)
        Stuck d = stuckFixture("d: a line", false, 0);
        CityRuns.KeptSearch dKept = d.kept();
        long[][] dFrom = CityRuns.plotsOf(d.hw(), 0);
        d.hw().corridors.add(new long[] { 0, KEPT_SITE + 2 * apart });
        report("(d) fixture: the piece has one more line, and its plots, cover, hub and ground did not move",
                !Arrays.equals(CityRuns.linesOf(d.hw(), 0), dKept.lines) && Arrays.deepEquals(dFrom, CityRuns.plotsOf(d.hw(), 0)) && !coverMoved(d.hw(), dKept, true)
                        && d.g.version() == 1, CityRuns.linesOf(d.hw(), 0).length / 2 + " lines, " + dKept.lines.length / 2 + " before");
        Opened dOpen = open(d);
        check("(d) a corridor added to the piece: openLink() searches again", dOpen.searched() == 1 && dOpen.held() == 0);
        check("(d) ...and its answer is the bare search's", dOpen.agrees());

        // (e) the ground's stamp moves with no fill: a shore, a landmass or the centre changing
        Stuck e = stuckFixture("e: the stamp", false, 0);
        int fillsBefore = e.g.rects.size();
        e.g.stamp++;
        report("(e) fixture: the ground's stamp moved and no rectangle was added", e.g.rects.size() == fillsBefore && e.g.version() == fillsBefore + 1,
                "version " + e.g.version());
        Opened eo = open(e);
        check("(e) the ground's stamp moving with no fill: openLink() searches again", eo.searched() == 1 && eo.held() == 0);
        check("(e) ...and its answer is the bare search's", eo.agrees());

        // (f) the sources change: the highways grow
        Stuck f = stuckFixture("f: the sources", false, 0);
        long[][] fFrom = CityRuns.plotsOf(f.hw(), 0);
        CityRuns.KeptSearch fKept = f.kept();
        long[] fHub = f.hub();
        long[][] movedX = { { fFrom[0][0] + 1 }, fFrom[1] };
        long[][] movedY = { fFrom[0], { fFrom[1][0] + 1 } };
        check("(f) fixture: one source on dry ground, with the original inputs held",
                fFrom[0].length == 1 && fKept.holds(f.hw(), f.rail(), f.g, 0, fFrom, fHub, fKept.most)
                        && CityRuns.dry(f.g.at(movedX[0][0], movedX[1][0], -1)) && CityRuns.dry(f.g.at(movedY[0][0], movedY[1][0], -1)));
        check("(f) changing just the source's x while the covers stay the same invalidates the kept search",
                !fKept.holds(f.hw(), f.rail(), f.g, 0, movedX, fHub, fKept.most));
        check("(f) changing just the source's y while the covers stay the same invalidates the kept search",
                !fKept.holds(f.hw(), f.rail(), f.g, 0, movedY, fHub, fKept.most));
        f.lay(4, 0);
        report("(f) fixture: the piece's plots grew, and the ground and the other net did not move",
                CityRuns.plotsOf(f.hw(), 0)[0].length > fFrom[0].length && !Arrays.equals(CityRuns.plotsOf(f.hw(), 0)[0], fKept.xs) && f.g.version() == 1
                        && !coverMoved(f.rail(), fKept, false),
                CityRuns.plotsOf(f.hw(), 0)[0].length + " plots, " + fFrom[0].length + " before");
        Opened fo = open(f);
        check("(f) the sources changing: openLink() searches again", fo.searched() == 1 && fo.held() == 0);
        check("(f) ...and its answer is the bare search's", fo.agrees());

        /* 5. `most`: a search that reached a line past it holds only while `most` does not pass that line */
        Stuck m = new Stuck(false, 0);
        long[] mh = m.hub();
        m.hw().corridors.add(new long[] { 1, mh[0] + apart });
        m.g.fill(mh[0] + KEPT_REACH + 1, mh[1] + 4, mh[0] + 2 * apart + 3, mh[1] + 6);
        m.g.boxOverride = new long[] { mh[0] - KEPT_REACH, mh[1] - KEPT_REACH, mh[0] + KEPT_REACH, mh[1] + KEPT_REACH };
        Opened m1 = open(m);
        CityRuns.KeptSearch mKept = m.kept();
        report("(most) fixture: the column one district east is a line already, the box lags behind the strip bought out to the column two districts east, so the search reaches that column and may not use it",
                !m1.opened() && mKept != null && mKept.most == 1 && mKept.reach == 2, mKept == null ? "nothing kept" : "most " + mKept.most + ", reach " + mKept.reach);
        Opened m2 = open(m);
        check("(most) with `most` as it was, the failure is held and no search runs", !m2.opened() && m2.searched() == 0 && m2.held() == 1);
        m.g.boxOverride = new long[] { mh[0] - KEPT_REACH, mh[1] - KEPT_REACH, mh[0] + 2 * apart + 3, mh[1] + KEPT_REACH };
        report("(most) fixture: the box grows to the strip's end, and `most` now passes the line two districts out", mostOf(m.g, mh) >= mKept.reach, "most " + mKept.most + " to " + mostOf(m.g, mh));
        corridors = m.hw().corridors.size();
        Opened m3 = open(m);
        check("(most) `most` passing the line the search reached: openLink() searches again", m3.searched() == 1 && m3.held() == 0);
        check("(most) ...and opens the link to the column two districts east, the way the bare search finds",
                m3.opened() && m3.agrees() && m.hw().corridors.size() == corridors + 1 && m.hw().corridors.get(corridors)[1] == mh[0] + 2 * apart);
    }

    /** Part B: the city's own ground (CityMap.RunGround): its mark is the land grid's fills, the centre, the shore and the linked landmasses. */
    static void keptRealGround() {
        World world = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] place = MapCheck.dryPlace(world);
        BuildingVisual.Type[] types = gatewayTypes();
        long[] counts = new long[types.length];
        CityMap[] made = new CityMap[2];
        quietly(() -> {
            made[0] = CityMap.square(Founding.DEFAULT_WORLD_SEED, place[0], place[1], types, 1, CityMap.DISTRICT * CityMap.DISTRICT, counts);
            made[1] = CityMap.square(Founding.DEFAULT_WORLD_SEED, place[0], place[1], types, 1, CityMap.DISTRICT * CityMap.DISTRICT, counts);
        });
        CityMap map = made[0];
        CityRuns.Ground ground = map.runGround();
        long[] box = ground.box();
        long[] west = { box[0], box[1], box[0] + 8, box[1] + 8 };
        long px = box[2] + 1, py = box[1];
        long[] east = { px + 4, py + 4, px + 12, py + 12 };
        Object mark = ground.mark();
        long version0 = ground.version();
        check("on the city's own ground a mark of it is one: nothing has moved, so any box is unchanged",
                mark != null && ground.unchangedWithin(mark, west[0], west[1], west[2], west[3]) && ground.unchangedWithin(mark, east[0], east[1], east[2], east[3]));
        quietly(() -> map.land().extend(new LandParcel(-5, 1, 0, map.land().level(), px, py, px + CityMap.DISTRICT, py + CityMap.DISTRICT, null, null, null, 0, 0), 1, 0));
        report("a land purchase moves the ground's version", ground.version() != version0, "version " + version0 + " to " + ground.version());
        check("...and leaves a box it did not fill unchanged, the city's own north-west corner", ground.unchangedWithin(mark, west[0], west[1], west[2], west[3]));
        check("...and changes a box inside what it filled", !ground.unchangedWithin(mark, east[0], east[1], east[2], east[3]));
        Object after = ground.mark();
        check("a mark taken after the purchase finds both boxes unchanged", ground.unchangedWithin(after, west[0], west[1], west[2], west[3])
                && ground.unchangedWithin(after, east[0], east[1], east[2], east[3]));
        CityRuns.Ground elsewhere = made[1].runGround();
        check("a mark of another city's ground (another land grid) is not one of this: unchanged is false, though no purchase touched the box",
                !ground.unchangedWithin(elsewhere.mark(), west[0], west[1], west[2], west[3]) && elsewhere.unchangedWithin(elsewhere.mark(), west[0], west[1], west[2], west[3]));
        check("...and neither is no mark, nor a thing that is not a mark", !ground.unchangedWithin(null, west[0], west[1], west[2], west[3]) && !ground.unchangedWithin("a mark", west[0], west[1], west[2], west[3]));

        long wx = west[0] + 4, wy = west[1] + 4;
        int beforeWork = ground.at(wx, wy, -1);
        long beforeShore = ground.version();
        map.shore().add(new CityShore.Work(wx, wy, 1, 1, 0, 0, 0));
        check("fixture: a shore work blocks its plot and moves the ground's version",
                beforeWork >= 0 && ground.at(wx, wy, -1) == -1 && ground.version() != beforeShore);
        check("a shore work invalidates a mark even where no land was filled",
                !ground.unchangedWithin(after, west[0], west[1], west[2], west[3]));

        int home = world.landmassAt(place[0], place[1]);
        map.landmassPicture(new Landmasses.Picture(home, new int[0], new long[0], 1));
        Object beforeLink = ground.mark();
        long beforeLinks = ground.version();
        map.landmassPicture(new Landmasses.Picture(home, new int[] { home + 1 }, new long[0], 2));
        check("fixture: the new linked set moves the ground's version on the unmeasured map",
                !map.measured() && ground.version() != beforeLinks);
        check("a changed linked set invalidates a mark even where no land was filled",
                !ground.unchangedWithin(beforeLink, west[0], west[1], west[2], west[3]));

        CityMap other = made[1];
        CityLand land = other.land();
        Object beforeRedraw = elsewhere.mark();
        long beforeCentre = land.centreStamp(), beforeVersion = elsewhere.version();
        double area = (double) CityRuns.CELL * CityRuns.CELL * World.KM2_PER_PLOT;
        land.redraw(LandDrawing.draw(world, land.siteX(), land.siteY(), area, 0, 0, 0, false));
        check("fixture: restating the centre moves its stamp and the ground's version",
                land.centreStamp() != beforeCentre && elsewhere.version() != beforeVersion);
        check("restating the centre invalidates the mark taken before it",
                !elsewhere.unchangedWithin(beforeRedraw, west[0], west[1], west[2], west[3]));

        // Redrawing also replaces the grid. Carry only the old centre stamp into a mark of the new grid.
        try {
            Object current = elsewhere.mark();
            var constructor = current.getClass().getDeclaredConstructor(LandGrid.class, int.class, long.class, long.class, long.class);
            constructor.setAccessible(true);
            Object staleCentre = constructor.newInstance(land.grid(), land.grid().fills(), beforeCentre, other.shore().version(), 0L);
            check("the old centre stamp alone invalidates a mark of the current grid",
                    elsewhere.unchangedWithin(current, west[0], west[1], west[2], west[3])
                            && !elsewhere.unchangedWithin(staleCentre, west[0], west[1], west[2], west[3]));
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError("could not make the ground mark with the old centre stamp", ex);
        }
    }

    /* ============ FX2: the line to the world on land, the label in view, the undrawn highway ============ */

    /** An arm as one line of text: its index, heading in degrees and end, or "none". */
    static String armText(CityRuns.Net n, int a) {
        if (a < 0 || a >= n.arms.size()) return "none";
        CityRuns.Arm arm = n.arms.get(a);
        return String.format("%d (heading %d, end (%d, %d), %d steps)", a, arm.head * 45, arm.x, arm.y, arm.steps);
    }

    /**
     * FR0's walk, written out: from net n's arm a's end (the hub while the arm has no steps) along its heading, up to
     * CityMap.DISTRICT plots, to the first plot the city does not own. Returns {the owned plots that are not dry ground
     * it crossed, 1 when it found that plot and 0 when it did not}.
     */
    static int[] fr0Walk(CityMap m, CityRuns.Net n, int a) {
        CityRuns.Arm arm = n.arms.get(a);
        long x = arm.steps == 0 ? n.hubX : arm.x, y = arm.steps == 0 ? n.hubY : arm.y;
        int h = arm.steps == 0 ? arm.home : arm.head;
        int water = 0;
        for (int s = 1; s <= CityMap.DISTRICT; s++) {
            int g = m.runGround().at(x + (long) CityRuns.DX[h] * s, y + (long) CityRuns.DY[h] * s, -1);
            if (g == -1) return new int[] { water, 1 };
            if (!World.dry(g)) water++;
        }
        return new int[] { water, 0 };
    }

    /** The least distance in plots from (x, y) to the route's polyline (FX5: a rounded route passes by its turns' points). */
    static double nearestOnRoute(TrainSchedule.Route r, double x, double y) {
        double best = Double.MAX_VALUE;
        double[] xs = r.xs(), ys = r.ys();
        for (int i = 0; i + 1 < xs.length; i++) {
            double dx = xs[i + 1] - xs[i], dy = ys[i + 1] - ys[i], l2 = dx * dx + dy * dy;
            double t = l2 > 0 ? Math.max(0, Math.min(1, ((x - xs[i]) * dx + (y - ys[i]) * dy) / l2)) : 0;
            best = Math.min(best, Math.hypot(xs[i] + t * dx - x, ys[i] + t * dy - y));
        }
        return best;
    }

    /** How many of a route's points, read every WORLD_STEP along each leg, lie on neither dry ground nor a plot the railway carries (track, track over a highway, a yard); the points read are in samples[0]. */
    static int offTrack(World w, CityRuns runs, TrainSchedule.Route r, int[] samples) {
        int bad = 0;
        for (int i = 1; i < r.xs().length; i++) {
            double x0 = r.xs()[i - 1], y0 = r.ys()[i - 1], dx = r.xs()[i] - x0, dy = r.ys()[i] - y0, len = Math.hypot(dx, dy);
            int n = (int) Math.ceil(len / CityMap.WORLD_STEP);
            for (int k = 0; k <= n; k++) {
                double t = len == 0 ? 0 : Math.min(len, k * CityMap.WORLD_STEP) / len;
                long px = (long) Math.floor(x0 + dx * t), py = (long) Math.floor(y0 + dy * t);
                samples[0]++;
                byte at = runs.at(px, py);
                boolean carried = at == CityRuns.F_RAIL || at == CityRuns.F_RAIL_OVER || at == CityRuns.F_YARD;
                if (!World.dry(w.terrainAt(px, py)) && !carried) bad++;
            }
        }
        return bad;
    }

    /**
     * The checks every FX2 fixture runs: each of the map's world lines starts on a dry plot the city does not own, at the
     * end of an arm's track within WORLD_GAP plots of it over the city's own dry ground, and runs out over dry ground
     * for TrainSchedule.WORLD_PLOTS to CityMap.WORLD_REACH plots and no farther than the land runs; the railway's main
     * arm is its line's arm; and each train route's first point is WORLD_PLOTS out along the line's way, its second the
     * line's point, its third the main arm's end plot's middle, with no point of any leg on water off the track.
     */
    static void worldLinesOnLand(String what, CityMap m) {
        World w = World.of(m.worldKey());
        CityRuns runs = m.runs();
        CityRuns.Ground ground = m.runGround();
        List<CityMap.WorldLine> lines = m.worldLines();
        int gateway = m.gateway();
        int railGate = CityRuns.gateArm(runs.rail(), gateway), main = runs.mainArm();
        List<TrainSchedule.Route> routes = m.trainRoutes();
        System.out.printf("  %s: gateway %d; rail gate arm %s; rail main arm %s; %d line(s); %d route(s)%n",
                what, gateway, armText(runs.rail(), railGate), armText(runs.rail(), main), lines.size(), routes.size());
        for (CityMap.WorldLine l : lines) {
            System.out.printf("      line: net %s, way %d, reach %.2f plots, from arm %d at plot (%.1f, %.1f)%n",
                    l.net() == CityRuns.HIGHWAYS ? "highways" : "railway", l.way(), l.reach(), l.arm(), l.x(), l.y());
        }
        check(what + ": fixture: the city has world lines", !lines.isEmpty());
        boolean oneEach = true, unowned = true, dryPoint = true, armOk = true, gapOk = true, between = true,
                reachOk = true, onLand = true, tight = true;
        int[] perNet = new int[2];
        for (CityMap.WorldLine l : lines) {
            perNet[l.net() == CityRuns.HIGHWAYS ? 0 : 1]++;
            long px = (long) Math.floor(l.x()), py = (long) Math.floor(l.y());
            unowned &= ground.at(px, py, -1) == -1;
            dryPoint &= World.dry(w.terrainAt(px, py));
            CityRuns.Net net = l.net() == CityRuns.HIGHWAYS ? runs.highways() : runs.rail();
            boolean haveArm = l.arm() >= 0 && l.arm() < net.arms.size() && net.arms.get(l.arm()).steps > 0;
            armOk &= haveArm;
            if (haveArm) {
                CityRuns.Arm a = net.arms.get(l.arm());
                int gap = -1;
                for (int s = 1; s <= CityMap.WORLD_GAP && gap < 0; s++) {
                    if (a.x + (long) CityRuns.DX[a.head] * s == px && a.y + (long) CityRuns.DY[a.head] * s == py) gap = s;
                }
                gapOk &= gap >= 1;
                for (int s = 1; s < gap; s++) {
                    int g = ground.at(a.x + (long) CityRuns.DX[a.head] * s, a.y + (long) CityRuns.DY[a.head] * s, -1);
                    between &= g != -1 && World.dry(g);
                }
            }
            reachOk &= l.reach() >= TrainSchedule.WORLD_PLOTS && l.reach() <= CityMap.WORLD_REACH;
            double c = Math.cos(Math.toRadians(l.way())), s = Math.sin(Math.toRadians(l.way()));
            // The points read are those before the first that is not dry ground (dryRun's): the last, at WORLD_REACH, is read too.
            boolean full = l.reach() >= CityMap.WORLD_REACH;
            for (int i = 0; (full ? i * CityMap.WORLD_STEP <= l.reach() : i * CityMap.WORLD_STEP < l.reach()); i++) {
                double t = i * CityMap.WORLD_STEP;
                onLand &= World.dry(w.terrainAt((long) Math.floor(l.x() + c * t), (long) Math.floor(l.y() + s * t)));
            }
            if (!full) {
                double t = l.reach();
                tight &= !World.dry(w.terrainAt((long) Math.floor(l.x() + c * t), (long) Math.floor(l.y() + s * t)));
            }
            if (l.net() == CityRuns.RAILWAY) check(what + ": the railway's main arm is its line's arm", main == l.arm());
        }
        oneEach = perNet[0] <= 1 && perNet[1] <= 1;
        check(what + ": at most one world line a net", oneEach);
        check(what + ": every line's point lies on a plot the city does not own", unowned);
        check("...and on dry ground", dryPoint);
        check("...at the end of a laid arm's track", armOk);
        check("...within WORLD_GAP plots of it along its heading", gapOk);
        check("...every plot between the arm's end and the point owned and dry", between);
        check("...its reach from TrainSchedule.WORLD_PLOTS to CityMap.WORLD_REACH", reachOk);
        check("...every point along its way, every WORLD_STEP, on dry ground", onLand);
        check("...and it runs as far as the land does: the next point is not dry, or the reach is the most", tight);

        CityMap.WorldLine rail = null;
        for (CityMap.WorldLine l : lines) if (l.net() == CityRuns.RAILWAY) rail = l;
        if (rail == null) {
            check(what + ": with no railway line there are no trains' routes", routes.isEmpty());
            return;
        }
        check(what + ": the railway has trains' routes", !routes.isEmpty());
        CityRuns.Arm mainArm = runs.rail().arms.get(rail.arm());
        double fx = rail.x() + Math.cos(Math.toRadians(rail.way())) * TrainSchedule.WORLD_PLOTS;
        double fy = rail.y() + Math.sin(Math.toRadians(rail.way())) * TrainSchedule.WORLD_PLOTS;
        boolean first = true, second = true, third = true;
        int bad = 0;
        int[] samples = new int[1];
        for (TrainSchedule.Route r : routes) {
            if (r.xs().length < 3) { first = false; continue; }
            first &= Math.abs(r.xs()[0] - fx) < EPS && Math.abs(r.ys()[0] - fy) < EPS;
            // FX5: the routes are rounded at their turns (TrackCurves.RADIUS), the line's join and the arm's end among them, so the
            // route passes by those points within the radius rather than through them as points of its own.
            second &= nearestOnRoute(r, rail.x(), rail.y()) <= TrackCurves.RADIUS;
            third &= nearestOnRoute(r, mainArm.x + 0.5, mainArm.y + 0.5) <= TrackCurves.RADIUS;
            bad += offTrack(w, runs, r, samples);
        }
        System.out.printf("      %d route(s), %,d points read, %d on water off the track%n", routes.size(), samples[0], bad);
        check("...every route's first point is WORLD_PLOTS out along the line's way", first);
        check("...it passes the line's point, within the curve's radius (FX5: its turns are rounded)", second);
        check("...and the main arm's end plot's middle, within the radius: the train meets the line where the track ends", third);
        check("...no point of any leg on water off the track", bad == 0 && samples[0] > 0);
    }

    /** The coast fixture's counts: the shore's town with every track type's count times COAST_TRACK_TIMES and YARDS_ADDED more of each Rail Terminal. */
    static long[] coastCounts(BuildingVisual.Type[] types) {
        long[] c = MapCheck.shoreCounts(types);
        for (BuildingVisual.Type t : types) {
            if (t == null) continue;
            if (t.track()) c[t.id()] *= COAST_TRACK_TIMES;
            if (t.terminal()) c[t.id()] += MapCheck.YARDS_ADDED;
        }
        return c;
    }

    /** Section 16: the default world's founding site one district north, three districts a side, drawn canonically on its coast. */
    static void coastSection() {
        System.out.println("\n--- the line to the world leaves on land, on a generated coast ---");
        BuildingVisual.Type[] types = gatewayTypes();
        World w = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] counts = coastCounts(types);
        CityMap m = MapCheck.coastBeforeMF1(Founding.DEFAULT_WORLD_SEED, w.foundingX(), w.foundingY() - CityMap.DISTRICT, types, MapCheck.SHORE_SIDE, counts);
        CityRuns runs = m.runs();
        int gate = CityRuns.gateArm(runs.rail(), m.gateway());
        check("fixture: the coast city has a gateway and a railway whose gate arm is laid",
                m.gateway() >= 0 && gate >= 0 && runs.rail().arms.get(gate).steps > 0);
        if (gate >= 0) {
            int[] walk = fr0Walk(m, runs.rail(), gate);
            System.out.printf("  FR0's walk from the gate arm's end: %d plot(s) of the city's own water crossed, %s an unowned plot%n",
                    walk[0], walk[1] == 1 ? "then" : "no");
            check("fixture: the railway's gate arm waits at the sea, FR0's walk crossing the city's own water", walk[0] >= 1);
        }
        worldLinesOnLand("the coast", m);
        // MF1 (2026-10-28): what this coast's world line stands on. It is the shore's, not the railway's: the one arm of the spine that is not at
        // the water (arm 3, still growing) walks 7 owned dry plots and then owned water, "no edge"; a Bulk Berth laid on that walk reads as a plot
        // the city does not own (the runs' ground reads a work's box, verge and quay as nothing: RunGround), dry, and so is the edge. The coast
        // with no works has no line, and neither has the coast laid by the harbour rule, which keeps the works off every spine arm's walk
        // (CityMap.worldWalks()); so this fixture stays on the shore as laid before MF1 (MapCheck.coastBeforeMF1()).
        long[] bare = coastCounts(types);
        for (BuildingVisual.Type t : types) if (t != null && t.shore()) bare[t.id()] = 0;
        CityMap noWorks = MapCheck.coastBeforeMF1(Founding.DEFAULT_WORLD_SEED, w.foundingX(), w.foundingY() - CityMap.DISTRICT, types, MapCheck.SHORE_SIDE, bare);
        CityMap harbours = MapCheck.coastal(Founding.DEFAULT_WORLD_SEED, w.foundingX(), w.foundingY() - CityMap.DISTRICT, types, MapCheck.SHORE_SIDE, coastCounts(types));
        boolean onAWork = !m.worldLines().isEmpty();
        for (CityMap.WorldLine l : m.worldLines()) onAWork &= m.shore().blocks((long) Math.floor(l.x()), (long) Math.floor(l.y()));
        System.out.printf("  the coast's line: %d; the same coast with no works: %d; laid by the harbour rule (%d works): %d%n", m.worldLines().size(),
                noWorks.worldLines().size(), harbours.shore().works().size(), harbours.worldLines().size());
        check("the coast's world line stands on a work of the shore (the plot the walk calls the city's edge is one a work blocks), and the same coast with no works has none",
                onAWork && noWorks.worldLines().isEmpty() && noWorks.shore().works().isEmpty());
        check("...the coast laid by the harbour rule has works and no line (none stands on an arm's walk, so none is made the city's edge), as the coast with no works",
                !harbours.shore().works().isEmpty() && harbours.worldLines().isEmpty());
        CityMap.WorldLine rail = null;
        for (CityMap.WorldLine l : m.worldLines()) if (l.net() == CityRuns.RAILWAY) rail = l;
        check("the coast: the railway has a line, so the checks above are not vacuous", rail != null);
        check("...and its main arm is not the gate arm", rail != null && runs.mainArm() != gate);
    }

    /**
     * Section 16's coast over its months (FX2's "over a real run's months": the
     * played city of MapCheck 1 lays no highway and no track in its 120): the
     * same city from nothing, its counts rising evenly to coastCounts() over
     * MapCheck.MONTHS months and reconciled each month as the game's map is,
     * every month checked by MapCheck.worldWaysOk().
     */
    static void coastMonths() {
        System.out.println("\n--- the coast's months: the line on land as the city grows ---");
        BuildingVisual.Type[] types = gatewayTypes();
        World w = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] last = coastCounts(types), now = new long[last.length];
        CityMap m = MapCheck.coastBeforeMF1(Founding.DEFAULT_WORLD_SEED, w.foundingX(), w.foundingY() - CityMap.DISTRICT, types, MapCheck.SHORE_SIDE, now);
        int bad = 0, lineMonths = 0, routeMonths = 0, offGate = 0, firstLine = -1, firstRoutes = -1;
        for (int month = 1; month <= MapCheck.MONTHS; month++) {
            for (int t = 0; t < last.length; t++) now[t] = last[t] * month / MapCheck.MONTHS;
            m.reconcile(now);
            int[] seen = new int[2];
            if (!MapCheck.worldWaysOk(m, seen)) bad++;
            lineMonths += seen[0];
            routeMonths += seen[1];
            if (seen[0] == 1 && firstLine < 0) firstLine = month;
            if (seen[1] == 1 && firstRoutes < 0) firstRoutes = month;
            if (seen[1] == 1 && m.runs().mainArm() != CityRuns.gateArm(m.runs().rail(), m.gateway())) offGate++;
        }
        System.out.printf("  over %d months: a world line in %d (from month %d), trains' routes in %d (from month %d), %d of them from an arm"
                + " not the gate arm; %d month(s) with a line or a train on water%n", MapCheck.MONTHS, lineMonths, firstLine, routeMonths,
                firstRoutes, offGate, bad);
        int[] finalSeen = new int[2];
        MapCheck.worldWaysOk(m, finalSeen);
        check("the coast's months: some months have a world line and trains' routes, so the run exercised the rule", finalSeen[0] > 0 && finalSeen[1] > 0);
        check("...and no month has a line's point or a train position on water off the track", bad == 0);
    }

    /** Section 17: a square city at Jerus's founding site on the Earth, when earth-2.bin is named. */
    static void halifaxSection() {
        System.out.println("\n--- Halifax on the Earth, when earth-2.bin is named ---");
        Path file = EarthData.locate();
        String named = System.getProperty(EarthData.PROPERTY);
        if (named != null && !named.isBlank() && !Files.isRegularFile(file)) {
            check("the file -D" + EarthData.PROPERTY + " names is there: " + named, false);
            return;
        }
        if (file == null) {
            System.out.println("  earth-2.bin not named (-D" + EarthData.PROPERTY + "=<path>) nor at " + EarthData.DATA_FILE + ": this section did not run");
            return;
        }
        try (EarthData data = EarthData.open(file)) {
            BuildingVisual.Type[] types = gatewayTypes();
            World w = World.of(World.Key.earth(EarthTerrainCheck.SEED, HALIFAX_LAT, HALIFAX_LON, EarthTerrain.use(data)));
            // Jerus's city x 1 (MapCheck.Squares' first copy: JERUS_COUNTS times TIMES[0]) with no iron mines, and the yards and freight line his city has.
            long[] counts = new long[types.length];
            for (int t = 0; t < MapCheck.JERUS_COUNTS.length && t < counts.length; t++) counts[t] = Math.round(MapCheck.JERUS_COUNTS[t] * MapCheck.TIMES[0]);
            counts[ham.citybuildersim.sectors.Mining.IRON_MINE] = 0;
            for (BuildingVisual.Type t : types) {
                if (t == null) continue;
                if (t.terminal()) counts[t.id()] += MapCheck.YARDS_ADDED;
                else if (t.track() && t.plots() > 100) counts[t.id()] += MapCheck.FREIGHT_ADDED;
            }
            CityMap m = CityMap.square(w.key(), w.foundingX(), w.foundingY(), types, MapCheck.x1Side(types),
                    (int) Math.round(MapCheck.JERUS_FILL * CityMap.DISTRICT * CityMap.DISTRICT), counts);
            CityRuns runs = m.runs();
            int gate = CityRuns.gateArm(runs.rail(), m.gateway());
            check("fixture: Halifax has a gateway and a railway whose gate arm is laid",
                    m.gateway() >= 0 && gate >= 0 && runs.rail().arms.get(gate).steps > 0);
            if (gate >= 0) {
                int[] walk = fr0Walk(m, runs.rail(), gate);
                System.out.printf("  FR0's walk from the gate arm's end: %d plot(s) of the city's own water crossed, %s an unowned plot%n",
                        walk[0], walk[1] == 1 ? "then" : "no");
                check("fixture (ET6): Halifax's railway gate arm no longer waits at the harbour - it bridges the shallow water to the city's edge, so FR0's walk crosses none of the city's own water (section 16's coast keeps the arm that waits)", walk[0] == 0 && walk[1] == 1);
            }
            worldLinesOnLand("Halifax", m);
            CityMap.WorldLine rail = null;
            for (CityMap.WorldLine l : m.worldLines()) if (l.net() == CityRuns.RAILWAY) rail = l;
            check("Halifax: the railway has a line, so the checks above are not vacuous", rail != null);
        } catch (IOException e) {
            check("the Earth's file opens: " + e, false);
        }
    }

    /* ----- the label (section 18) ----- */

    /** The view and the label it is tried with: 1,000 x 600 pixels, a label 110 wide and 13 high above its baseline. */
    static final double VIEW_W = 1000, VIEW_H = 600, LABEL_W = 110, LABEL_H = 13;

    /** Whether a label whose baseline starts at (x, y) lies inside a w x h view by LandMap.WORLD_LABEL_PAD on every side - the harness's own reading of the rule. */
    static boolean inView(double x, double y, double w, double h) {
        double pad = LandMap.WORLD_LABEL_PAD;
        return x >= pad - EPS && x + LABEL_W <= w - pad + EPS && y - LABEL_H >= pad - EPS && y <= h - pad + EPS;
    }

    /** How far (x, y) lies from the segment (x0, y0) to (x1, y1), in pixels. */
    static double offPart(double x, double y, double x0, double y0, double x1, double y1) {
        double dx = x1 - x0, dy = y1 - y0, len2 = dx * dx + dy * dy;
        double t = len2 == 0 ? 0 : Math.max(0, Math.min(1, ((x - x0) * dx + (y - y0) * dy) / len2));
        return Math.hypot(x - (x0 + dx * t), y - (y0 + dy * t));
    }

    /** One line leaving the view: FR0's spot clips, and worldLabelAt() puts the label whole inside the view, its baseline's left end on the part, at the first place along it, from FR0's spot back, that fits. */
    static void labelLeaving(String what, double x0, double y0, double x1, double y1) {
        double len = Math.hypot(x1 - x0, y1 - y0), ux = (x1 - x0) / len, uy = (y1 - y0) / len;
        double frx = x1 - ux * LandMap.WORLD_LABEL_BACK, fry = y1 - uy * LandMap.WORLD_LABEL_BACK;
        check(what + ": fixture: FR0's spot (" + Math.round(frx) + ", " + Math.round(fry) + ") runs the label past the view", !inView(frx, fry, VIEW_W, VIEW_H));
        double[] at = LandMap.worldLabelAt(x0, y0, x1, y1, LABEL_W, LABEL_H, VIEW_W, VIEW_H);
        check("...the label is placed", at != null);
        if (at == null) return;
        System.out.printf("      the label's baseline starts at (%.1f, %.1f)%n", at[0], at[1]);
        check("...its box lies inside the view by WORLD_LABEL_PAD on every side", inView(at[0], at[1], VIEW_W, VIEW_H));
        check("...its baseline's left end on the line's part", offPart(at[0], at[1], x0, y0, x1, y1) < 1e-6);
        double back = Math.hypot(x1 - at[0], y1 - at[1]);
        double nearer = back - 1;
        check("...at the first place from FR0's spot that fits: a pixel nearer the far end does not",
                nearer < LandMap.WORLD_LABEL_BACK - EPS || !inView(x1 - ux * nearer, y1 - uy * nearer, VIEW_W, VIEW_H));
    }

    /** Section 18: LandMap.worldLabelAt() on pure fixtures. */
    static void labelSection() {
        System.out.println("\n--- the label stays in view ---");
        labelLeaving("a line leaving the right edge", 200, 400, VIEW_W, 300);
        labelLeaving("a line leaving the top edge", 100, 60, 700, 0);
        labelLeaving("a line leaving the bottom edge", 100, 570, 700, VIEW_H);
        labelLeaving("a line leaving the top right corner", 400, VIEW_H, VIEW_W, 0);

        double[] fits = LandMap.worldLabelAt(0, 300, 600, 300, LABEL_W, LABEL_H, VIEW_W, VIEW_H);
        check("a line ending well inside the view keeps FR0's spot, WORLD_LABEL_BACK from its far end",
                fits != null && Math.abs(fits[0] - (600 - LandMap.WORLD_LABEL_BACK)) < EPS && Math.abs(fits[1] - 300) < EPS);

        // A part too short to hold the label anywhere on it: read every quarter pixel, none fits.
        double[][] shorts = { { 996, 300, VIEW_W, 300 }, { 500, 3, 500, 0 } };
        for (double[] p : shorts) {
            double len = Math.hypot(p[2] - p[0], p[3] - p[1]);
            boolean anywhere = false;
            for (double t = 0; t <= len + EPS; t += 0.25) anywhere |= inView(p[0] + (p[2] - p[0]) * t / len, p[1] + (p[3] - p[1]) * t / len, VIEW_W, VIEW_H);
            check("a part of " + Math.round(len) + " px at (" + Math.round(p[2]) + ", " + Math.round(p[3]) + "): fixture: the label fits nowhere on it", !anywhere);
            double[] at = LandMap.worldLabelAt(p[0], p[1], p[2], p[3], LABEL_W, LABEL_H, VIEW_W, VIEW_H);
            check("...the label still lies inside the view", at != null && inView(at[0], at[1], VIEW_W, VIEW_H));
        }
        check("a part of no length has no label", LandMap.worldLabelAt(500, 300, 500, 300, LABEL_W, LABEL_H, VIEW_W, VIEW_H) == null);
        check("a view smaller than the label and its pads has none either",
                LandMap.worldLabelAt(0, 50, 90, 50, LABEL_W, LABEL_H, LABEL_W, VIEW_H) == null);
    }

    /* ----- two lines leaving together (section 20) ----- */

    /** The shared label's width in the harness: WORLD_BOTH_WORDS in the font that makes WORLD_WORDS LABEL_W wide (monospaced: by the characters). */
    static final double LABEL_BOTH_W = LABEL_W * LandMap.WORLD_BOTH_WORDS.length() / (double) LandMap.WORLD_WORDS.length();

    /** Whether two label boxes (baselines' left ends a and b, widths wa and wb, LABEL_H high above their baselines) are clear of each other by `gap` pixels, across or down - the harness's own reading of the rule. */
    static boolean clearOf(double[] a, double wa, double[] b, double wb, double gap) {
        return a[0] + wa + gap <= b[0] + EPS || b[0] + wb + gap <= a[0] + EPS
                || a[1] + gap <= b[1] - LABEL_H + EPS || b[1] + gap <= a[1] - LABEL_H + EPS;
    }

    /** Section 20: two world lines leaving together. */
    static void togetherSection() {
        System.out.println("\n--- two lines leaving together get labels apart, or one ---");
        // His city's: the highway's and the railway's lines leave on one bearing, a few pixels apart, both through the right edge.
        double[] hw = { 200, 400, VIEW_W, 300 }, rl = { 200, 403, VIEW_W, 303 };
        double[] a = LandMap.worldLabelAt(hw[0], hw[1], hw[2], hw[3], LABEL_W, LABEL_H, VIEW_W, VIEW_H);
        double[] b = LandMap.worldLabelAt(rl[0], rl[1], rl[2], rl[3], LABEL_W, LABEL_H, VIEW_W, VIEW_H);
        check("fixture: two parts three pixels apart on one bearing are both placed by worldLabelAt() alone", a != null && b != null);
        check("...and, drawn so (as MapView did), their boxes overlap: the words print over each other", a != null && b != null && !clearOf(a, LABEL_W, b, LABEL_W, 0));

        // Parts too short for either label to slide clear: the fixture's old placement still overlaps.
        double[] sh = { 900, 300, VIEW_W, 300 }, sr = { 900, 303, VIEW_W, 303 };
        double[] sa = LandMap.worldLabelAt(sh[0], sh[1], sh[2], sh[3], LABEL_W, LABEL_H, VIEW_W, VIEW_H);
        double[] sb = LandMap.worldLabelAt(sr[0], sr[1], sr[2], sr[3], LABEL_W, LABEL_H, VIEW_W, VIEW_H);
        check("fixture: two parts of 100 px, three apart, fit no label anywhere on them, and worldLabelAt() puts both on one spot",
                sa != null && sb != null && !clearOf(sa, LABEL_W, sb, LABEL_W, 0));

        // The fix: the second slides back along its own part until the boxes are clear.
        LandMap.WorldLabel[] two = LandMap.worldLabels(new double[][] { hw, rl }, LABEL_W, LABEL_BOTH_W, LABEL_H, VIEW_W, VIEW_H);
        check("worldLabels() gives each of two parts leaving together a label", two.length == 2 && two[0] != null && two[1] != null);
        if (two[0] != null && two[1] != null) {
            double[] p0 = { two[0].x(), two[0].y() }, p1 = { two[1].x(), two[1].y() };
            System.out.printf("      the labels' baselines start at (%.1f, %.1f) and (%.1f, %.1f)%n", p0[0], p0[1], p1[0], p1[1]);
            check("...the first keeps worldLabelAt()'s place to the pixel", Math.abs(p0[0] - a[0]) < EPS && Math.abs(p0[1] - a[1]) < EPS);
            check("...the boxes are clear of each other by WORLD_LABEL_PAD", clearOf(p0, LABEL_W, p1, LABEL_W, LandMap.WORLD_LABEL_PAD));
            check("...each lies inside the view by WORLD_LABEL_PAD, on its own part", inView(p0[0], p0[1], VIEW_W, VIEW_H) && inView(p1[0], p1[1], VIEW_W, VIEW_H)
                    && offPart(p0[0], p0[1], hw[0], hw[1], hw[2], hw[3]) < 1e-6 && offPart(p1[0], p1[1], rl[0], rl[1], rl[2], rl[3]) < 1e-6);
            check("...and each names its own line: neither is shared", !two[0].both() && !two[1].both()
                    && LandMap.WORLD_WORDS.equals(two[0].words()) && LandMap.WORLD_WORDS.equals(two[1].words()));
        }
        LandMap.WorldLabel[] five = LandMap.worldLabels(new double[][] { hw, rl }, LABEL_W, LABEL_H, VIEW_W, VIEW_H);
        check("...the five-argument form reads the shared words' width off the characters and places the same",
                five[0] != null && five[1] != null && two[0] != null && two[1] != null && five[1].x() == two[1].x() && five[1].y() == two[1].y());

        // Parts with no room to slide: one label names both.
        LandMap.WorldLabel[] cramped = LandMap.worldLabels(new double[][] { sh, sr }, LABEL_W, LABEL_BOTH_W, LABEL_H, VIEW_W, VIEW_H);
        check("two parts with no clear place anywhere have one label between them: the first names both, the second has none",
                cramped[0] != null && cramped[0].both() && cramped[1] == null && LandMap.WORLD_BOTH_WORDS.equals(cramped[0].words()));
        if (cramped[0] != null) {
            double[] at = { cramped[0].x(), cramped[0].y() };
            boolean inside = at[0] >= LandMap.WORLD_LABEL_PAD - EPS && at[0] + LABEL_BOTH_W <= VIEW_W - LandMap.WORLD_LABEL_PAD + EPS
                    && at[1] - LABEL_H >= LandMap.WORLD_LABEL_PAD - EPS && at[1] <= VIEW_H - LandMap.WORLD_LABEL_PAD + EPS;
            check("...and, the shared words being wider, it lies whole inside the view", inside);
        }

        // Two lines on opposite sides of the view: untouched.
        double[] east = { 200, 300, VIEW_W, 250 }, west = { 800, 350, 0, 400 };
        LandMap.WorldLabel[] apart = LandMap.worldLabels(new double[][] { east, west }, LABEL_W, LABEL_BOTH_W, LABEL_H, VIEW_W, VIEW_H);
        double[] ea = LandMap.worldLabelAt(east[0], east[1], east[2], east[3], LABEL_W, LABEL_H, VIEW_W, VIEW_H);
        double[] wa = LandMap.worldLabelAt(west[0], west[1], west[2], west[3], LABEL_W, LABEL_H, VIEW_W, VIEW_H);
        check("lines on opposite sides of the view keep worldLabelAt()'s places to the pixel",
                apart[0] != null && apart[1] != null && ea != null && wa != null
                        && apart[0].x() == ea[0] && apart[0].y() == ea[1] && apart[1].x() == wa[0] && apart[1].y() == wa[1]);
        check("...and neither is shared", apart[0] != null && apart[1] != null && !apart[0].both() && !apart[1].both());

        // A part of no length, or no part: no label, and the others undisturbed.
        double[] none = { 500, 300, 500, 300 };
        LandMap.WorldLabel[] mixed = LandMap.worldLabels(new double[][] { none, null, east }, LABEL_W, LABEL_BOTH_W, LABEL_H, VIEW_W, VIEW_H);
        check("a part of no length has no label, nor has a line with no part", mixed[0] == null && mixed[1] == null);
        check("...and the line after them keeps worldLabelAt()'s place", mixed[2] != null && ea != null && mixed[2].x() == ea[0] && mixed[2].y() == ea[1] && !mixed[2].both());
        check("a call with no parts returns no labels", LandMap.worldLabels(new double[0][], LABEL_W, LABEL_BOTH_W, LABEL_H, VIEW_W, VIEW_H).length == 0);
    }

    /* ----- the highway that reaches no street (section 19) ----- */

    /** A whole-box fill of a map's runs: the plots from (x0, y0), w x h, their codes and marks. */
    static final class BoxFill {
        final long x0, y0;
        final int w, h;
        final byte[] fixed, marks;

        BoxFill(CityMap m) {
            long[] b = m.runGround().box();
            x0 = b[0];
            y0 = b[1];
            w = (int) (b[2] - b[0] + 1);
            h = (int) (b[3] - b[1] + 1);
            fixed = new byte[w * h];
            marks = new byte[w * h];
            m.runs().fill(x0, y0, w, h, fixed, marks, false);
        }

        /** Whether plot index g carries a highway (a railway over one included). */
        boolean hw(int g) {
            return fixed[g] == CityRuns.F_HIGHWAY || fixed[g] == CityRuns.F_RAIL_OVER;
        }

        /** Highway plots drawn. */
        long drawn() {
            long n = 0;
            for (int g = 0; g < w * h; g++) if (hw(g)) n++;
            return n;
        }

        /** Whether plot g shows a ramp on a cell line: M_RAMP, and its coordinate along the highway (x on a row, y on a column) a multiple of CityRuns.CELL. */
        boolean rampOnCellLine(int g) {
            if ((marks[g] & CityRuns.M_RAMP) == 0) return false;
            int x = g % w, y = g / w;
            boolean row = (x > 0 && hw(g - 1)) || (x < w - 1 && hw(g + 1));
            boolean col = (y > 0 && hw(g - w)) || (y < h - 1 && hw(g + w));
            return (row && Math.floorMod(x0 + x, (long) CityRuns.CELL) == 0) || (col && Math.floorMod(y0 + y, (long) CityRuns.CELL) == 0);
        }

        /** {pieces of highway (8 neighbours), highway plots in a piece with no ramp on a cell line}. */
        long[] pieces() {
            boolean[] seen = new boolean[w * h];
            int[] queue = new int[w * h];
            long pieces = 0, orphaned = 0;
            for (int s = 0; s < w * h; s++) {
                if (!hw(s) || seen[s]) continue;
                pieces++;
                int head = 0, tail = 0;
                queue[tail++] = s;
                seen[s] = true;
                boolean ramp = false;
                while (head < tail) {
                    int g = queue[head++], x = g % w, y = g / w;
                    ramp |= rampOnCellLine(g);
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dx = -1; dx <= 1; dx++) {
                            int nx = x + dx, ny = y + dy;
                            if ((dx == 0 && dy == 0) || nx < 0 || ny < 0 || nx >= w || ny >= h) continue;
                            int k = ny * w + nx;
                            if (hw(k) && !seen[k]) { seen[k] = true; queue[tail++] = k; }
                        }
                    }
                }
                if (!ramp) orphaned += tail;
            }
            return new long[] { pieces, orphaned };
        }
    }

    /** The highway plots the model has (its Elevated Highways' plots), as MapCheck counts them. */
    static long modelHighwayPlots(CityMap m) {
        return MapCheck.roadPlotsOf(m.totals(), m.types(), BuildingVisual.HIGHWAY);
    }

    /** Whether a map has a world line for the highways. */
    static boolean hasHighwayLine(CityMap m) {
        for (CityMap.WorldLine l : m.worldLines()) if (l.net() == CityRuns.HIGHWAYS) return true;
        return false;
    }

    /** A reaching city's highways as the map draws them: every plot in a piece with a ramp on a cell line, and the drawn plots and the undrawn ones the model's. */
    static void drawnWhole(String what, CityMap m) {
        CityRuns runs = m.runs();
        check(what + ": fixture: the highways reach a street", runs.highwaysReach());
        BoxFill f = new BoxFill(m);
        long drawn = f.drawn();
        long[] pieces = f.pieces();
        System.out.printf("      %s: %,d highway plots drawn in %d piece(s) of the model's %,d; %,d undrawn%n",
                what, drawn, pieces[0], modelHighwayPlots(m), runs.highwayUndrawn());
        check("...the highways are drawn: there is a piece", drawn > 0 && pieces[0] >= 1);
        check("...every highway plot drawn lies in a piece holding a ramp on a cell line", pieces[1] == 0);
        check("...the drawn plots and highwayUndrawn() are the model's highway plots", drawn + runs.highwayUndrawn() == modelHighwayPlots(m));
        check("...none is undrawn but what the runs could not lay", runs.highwayUndrawn() == runs.highwayShort());
    }

    /** Section 19: gatewayCity() with highways and no track. */
    static void undrawnSection() {
        System.out.println("\n--- a highway that reaches no street is not drawn ---");
        BuildingVisual.Type[] types = gatewayTypes();
        CityMap one = gatewayCity(types, 1, 0);
        CityRuns runs = one.runs();
        check("fixture: with one Elevated Highway the runs laid it", runs.highways().plots() > 0);
        check("...it reaches no arterial's ramp: highwaysReach() is false", !runs.highwaysReach());
        BoxFill f = new BoxFill(one);
        check("...a fill over the city's whole box holds no highway plot", f.drawn() == 0);
        check("...highwayUndrawn() is the model's highway plots", runs.highwayUndrawn() == modelHighwayPlots(one) && modelHighwayPlots(one) > 0);
        check("...highwayShort() stays what the runs could not lay: none here", runs.highwayShort() == 0);
        check("...fixture: the city has a gateway, so the line's absence is the rule's", one.gateway() >= 0);
        check("...and the world lines hold no highway line", !hasHighwayLine(one));

        int n = 1;
        CityMap at = one;
        while (!at.runs().highwaysReach() && n < MOST_HIGHWAYS) at = gatewayCity(types, ++n, 0);
        check("some count of at most " + MOST_HIGHWAYS + " Elevated Highways reaches a street", at.runs().highwaysReach());
        CityMap before = gatewayCity(types, n - 1, 0);
        System.out.printf("  the least count that reaches an arterial's ramp: %d Elevated Highways, %,d plots laid (%,d plots at %d)%n",
                n, at.runs().highways().plots(), before.runs().highways().plots(), n - 1);
        check("...one fewer does not (" + (n - 1) + ")", n >= 2 && !before.runs().highwaysReach());
        check("...and has no highway plot in a whole-box fill", new BoxFill(before).drawn() == 0 && !hasHighwayLine(before));
        drawnWhole("at " + n, at);
        CityMap big = gatewayCity(types, 100, 10);
        drawnWhole("at 100 Elevated Highways and 10 Freight Lines", big);
    }

    /** A map read back from a sidecar, on the live map's ground, as section 12 reads one. */
    static CityMap readBack(CityMap m, byte[] sidecar, int month) {
        CityMap read = CityMap.readSidecar(sidecar, m.land(), res -> m.land().amountsInOrder(res), m.types(), month, CityMap.stampIn(sidecar));
        if (read != null) read.harbourReachLike(m);   // MF1: laid by the rule the live map's shore was
        return read;
    }

    /** Whether every arm of both nets in two runs was last stopped by the same thing (CityRuns.Arm.stoppedBy). */
    static boolean sameStops(CityRuns a, CityRuns b) {
        CityRuns.Net[] p = { a.highways(), a.rail() }, q = { b.highways(), b.rail() };
        for (int k = 0; k < 2; k++) {
            if (p[k].arms.size() != q[k].arms.size()) return false;
            for (int i = 0; i < p[k].arms.size(); i++) if (p[k].arms.get(i).stoppedBy != q[k].arms.get(i).stoppedBy) return false;
        }
        return true;
    }

    /* ----- the trains where the line to the world is hard to find (section 22, TN1) ----- */

    /** Section 22's Earth place: Haugesund, as the Earth's data names it, laid HAUGESUND_SIDE districts a side - its railway's arm runs south to the city's edge, and the land beyond is water within TrainSchedule.WORLD_PLOTS toward the gateway and straight on. */
    static final double HAUGESUND_LAT = 59.4119, HAUGESUND_LON = 5.2775;
    static final int HAUGESUND_SIDE = 4;

    /** Tonnes a month for section 22's schedule, by Ports.Cargo: dry bulk landed and general cargo shipped, about Jerus's city's at month 1,204. */
    static final double TN1_DRY_IN = 360_000, TN1_GENERAL_OUT = 120_000;

    /**
     * Section 22 (TN1, 2026-11-21; Jerus: "trains no longer show up, they used too... sometimes only briefly for a few years and then disappear
     * forever"). (a) Section 16's coast with no works has yards and no railway line to the world (every spine arm waits at the city's own water):
     * the trains' routes start at the portal, the main arm's end, fade in over CityMap.PORTAL_FADE, reach the yards over the railway's ground,
     * and the month's schedule draws trains on them - before TN1 a city with no line had no route and no train. (b) Haugesund on the Earth, when
     * earth-2.bin is named: the railway's arm at the city's edge has water within WORLD_PLOTS toward the gateway and straight on, and its line
     * leaves on its heading turned a corner (CityRuns.RAIL_CORNER), over dry land - before TN1, none.
     */
    static void trainsWithoutALine() {
        System.out.println("\n--- the trains run where the railway's line to the world is hard to find (TN1) ---");
        BuildingVisual.Type[] types = gatewayTypes();
        World w = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] bare = coastCounts(types);
        for (BuildingVisual.Type t : types) if (t != null && t.shore()) bare[t.id()] = 0;
        CityMap m = MapCheck.coastBeforeMF1(Founding.DEFAULT_WORLD_SEED, w.foundingX(), w.foundingY() - CityMap.DISTRICT, types, MapCheck.SHORE_SIDE, bare);
        CityRuns runs = m.runs();
        boolean railLine = false;
        for (CityMap.WorldLine l : m.worldLines()) railLine |= l.net() == CityRuns.RAILWAY;
        check("fixture: the coast with no works (section 16's) has a gateway, yards and no railway line to the world",
                m.gateway() >= 0 && !runs.yards().isEmpty() && !railLine);
        long[] portal = m.portal();
        CityRuns.Arm main = runs.mainArm() >= 0 ? runs.rail().arms.get(runs.mainArm()) : null;
        List<TrainSchedule.Route> routes = m.trainRoutes();
        System.out.printf("  the coast with no line: main arm %s, portal %s, %d route(s) to %d yard(s)%n", armText(runs.rail(), runs.mainArm()),
                Arrays.toString(portal), routes.size(), runs.yards().size());
        check("the portal is the main arm's end, where the main line stops", portal != null && main != null && main.steps > 0 && portal[0] == main.x && portal[1] == main.y);
        check("the trains have routes though the railway has no line to the world (red before TN1: none without the line)", !routes.isEmpty());
        boolean fromPortal = true, fade = true;
        Set<Integer> reached = new TreeSet<>();
        for (TrainSchedule.Route r : routes) {
            fromPortal &= portal != null && r.xs()[0] == portal[0] + 0.5 && r.ys()[0] == portal[1] + 0.5;
            fade &= r.fadeTo() == Math.min(CityMap.PORTAL_FADE, r.length());
            if (r.yard() >= 0) reached.add(r.yard());
        }
        check("...every one starts at the portal, in the middle of its plot", fromPortal);
        check("...and fades in over PORTAL_FADE (" + CityMap.PORTAL_FADE + " plots) of its track", fade);
        check("...and they reach the railway's yards: " + reached.size() + " of " + runs.yards().size(), !reached.isEmpty());
        int[] seen = new int[2];
        check("...over the railway's ground: every quarter plot of every route dry or the railway's (MapCheck.worldWaysOk())", MapCheck.worldWaysOk(m, seen) && seen[1] == 1);
        double[] in = new double[Ports.Cargo.values().length], out = new double[in.length];
        in[Ports.Cargo.DRY_BULK.ordinal()] = TN1_DRY_IN;
        out[Ports.Cargo.GENERAL.ordinal()] = TN1_GENERAL_OUT;
        TrainSchedule sched = TrainSchedule.of(1, in, out, routes);
        int drawn = sched.calls().size(), unfit = sched.unfit();
        System.out.printf("  the month's schedule: %d train(s) drawn, %d of them unfit (no route's siding holds them, or none is free)%n", drawn, unfit);
        check("the month's schedule runs trains on them, " + (drawn - unfit) + " of " + drawn + " (red before TN1: no route, every train unfit)", drawn > unfit);

        // (b) Haugesund on the Earth.
        Path file = EarthData.locate();
        if (file == null || !Files.isRegularFile(file)) {
            System.out.println("  earth-2.bin not named (-D" + EarthData.PROPERTY + "=<path>) nor at " + EarthData.DATA_FILE + ": Haugesund did not run");
            return;
        }
        try (EarthData data = EarthData.open(file)) {
            World hw = World.of(World.Key.earth(EarthTerrainCheck.SEED, HAUGESUND_LAT, HAUGESUND_LON, EarthTerrain.use(data)));
            long[] counts = new long[types.length];
            for (int t = 0; t < MapCheck.JERUS_COUNTS.length && t < counts.length; t++) counts[t] = Math.round(MapCheck.JERUS_COUNTS[t] * MapCheck.TIMES[0]);
            counts[ham.citybuildersim.sectors.Mining.IRON_MINE] = 0;
            for (BuildingVisual.Type t : types) {
                if (t == null) continue;
                if (t.terminal()) counts[t.id()] += MapCheck.YARDS_ADDED;
                else if (t.track() && t.plots() > 100) counts[t.id()] += MapCheck.FREIGHT_ADDED;
            }
            CityMap h = CityMap.square(hw.key(), hw.foundingX(), hw.foundingY(), types, HAUGESUND_SIDE,
                    (int) Math.round(MapCheck.JERUS_FILL * CityMap.DISTRICT * CityMap.DISTRICT), counts);
            CityMap.WorldLine rail = null;
            for (CityMap.WorldLine l : h.worldLines()) if (l.net() == CityRuns.RAILWAY) rail = l;
            CityRuns.Arm arm = rail == null ? null : h.runs().rail().arms.get(rail.arm());
            int heading = arm == null ? -1 : arm.head * 45;
            int off = rail == null ? -1 : Math.floorMod(rail.way() - heading, 360);
            if (off > 180) off = 360 - off;
            System.out.printf("  Haugesund: gateway %d, railway line %s%n", h.gateway(),
                    rail == null ? "none" : "way " + rail.way() + " from arm " + rail.arm() + " heading " + heading + ", reach " + Math.round(rail.reach()));
            check("Haugesund: the railway has a line to the world (red before TN1: water within WORLD_PLOTS toward the gateway and straight on, so none)", rail != null);
            check("...leaving on its arm's heading turned a corner, at most RAIL_CORNER 45-degree steps (neither the bearing nor the heading)",
                    rail != null && rail.way() != rail.bearing() && off > 0 && off <= 45 * CityRuns.RAIL_CORNER);
            if (rail != null) worldLinesOnLand("Haugesund", h);
        } catch (IOException e) {
            check("the Earth's file opens: " + e, false);
        }
    }

    /**
     * Section 21 (CC1-M): section 16's coast city built month by month to COAST_SAVED_AT, its sidecar written and read back, and the live map
     * and the one read back reconciled together on to MapCheck.MONTHS and COAST_HELD months past it. Before CC1-M the sidecar did not keep
     * what had stopped each arm (CityRuns.Arm.stoppedBy), so the first month after a load took the railway's main line back past its first sea
     * turn and laid it again shorter. The fixture retains that coast geometry, checks every current-format arm's stop, and refuses FORMAT 12.
     */
    static void coastAcrossASave() {
        System.out.println("\n--- the coast across a save: the map after a load is the map before it ---");
        BuildingVisual.Type[] types = gatewayTypesBeforeSL1();
        World w = World.of(Founding.DEFAULT_WORLD_SEED);
        long[] last = coastCounts(types), now = new long[last.length];
        CityMap m = MapCheck.coastBeforeMF1(Founding.DEFAULT_WORLD_SEED, w.foundingX(), w.foundingY() - CityMap.DISTRICT, types, MapCheck.SHORE_SIDE, now);
        System.arraycopy(last, 0, now, 0, last.length);
        m.reconcile(now, COAST_SAVED_AT);
        CityRuns.Net rail = m.runs().rail();
        int gate = CityRuns.gateArm(rail, m.gateway());
        boolean waits = gate >= 0 && rail.arms.get(gate).stoppedBy == CityRuns.SEA;
        int onPast = 0;
        if (gate >= 0) {
            List<Integer> order = CityRuns.spineOrder(rail, gate);
            for (int k = 1; k < order.size(); k++) if (rail.arms.get(order.get(k)).steps > 0) onPast++;
        }
        System.out.printf("  at month %d: the railway has %,d plots, its gate arm %s the sea, %d arm(s) after it in the spine's order laid%n",
                COAST_SAVED_AT, rail.plots(), waits ? "waits at" : "does not wait at", onPast);
        check("fixture: at the month saved the railway's gate arm waits at the sea", waits);
        check("...and the main line runs on past it: an arm after the gate arm in the spine's order is laid", onPast > 0);

        // The current format carries the stops and dated histories; the old FORMAT 12 is refused before any next-month replay.
        byte[] saved = m.writeSidecar(COAST_SAVED_AT), saved12 = m.writeSidecar(COAST_SAVED_AT, 12, true);
        CityMap read = readBack(m, saved, COAST_SAVED_AT), old = readBack(m, saved12, COAST_SAVED_AT);
        check("the sidecar written then reads back", read != null);
        check("...a FORMAT 12 sidecar is refused: its stops and required dated history are absent", old == null);
        if (read == null) return;
        check("...the map read back is the live map: same()", read.same(m));
        check("...every arm of both nets holds what last stopped it, as the live arm does", sameStops(m.runs(), read.runs()));
        check("...written again at once, it is the same file as the live map's, byte for byte",
                Arrays.equals(read.writeSidecar(COAST_SAVED_AT), m.writeSidecar(COAST_SAVED_AT)));

        // First hold the counts, then grow the same fixture through MONTHS and hold it again.
        int expected = MapCheck.MONTHS - COAST_SAVED_AT + COAST_HELD;
        int compared = 0, differ = 0, firstDiffer = -1;
        for (int month = COAST_SAVED_AT + 1; month <= MapCheck.MONTHS + COAST_HELD; month++) {
            if (month > COAST_SAVED_AT + 1 && month <= MapCheck.MONTHS)
                for (int t = 0; t < last.length; t++) now[t] = last[t] + last[t] * (month - COAST_SAVED_AT - 1) / MapCheck.MONTHS;
            m.reconcile(now, month);
            read.reconcile(now, month);
            compared++;
            if (!m.same(read) || !Arrays.equals(m.writeSidecar(month), read.writeSidecar(month))) {
                differ++;
                if (firstDiffer < 0) firstDiffer = month;
            }
        }
        System.out.printf("  %d months compared after the load (months %d to %d), %d differ%s; the railway at the end: %,d plots on the live map, %,d on the map read back%n",
                compared, COAST_SAVED_AT + 1, MapCheck.MONTHS + COAST_HELD, differ, firstDiffer < 0 ? "" : " (the first, month " + firstDiffer + ")",
                m.runs().rail().plots(), read.runs().rail().plots());
        check("every month after the load is compared: " + expected, compared == expected && compared > 0);
        check("...and in none the map read back, or the sidecar it writes, differs from the live map's", differ == 0);
    }
}
