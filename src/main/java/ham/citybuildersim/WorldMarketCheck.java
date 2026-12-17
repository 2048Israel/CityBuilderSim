package ham.citybuildersim;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.MathContext;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * The world market (batch WN3; the project's spec-nations.md 4): the nations'
 * January solve held to the equations it solves, the calibration held to the
 * game's literals, and the city's band held to what makes it a band - the
 * floor under the ceiling, a small city a price-taker and a big one not, the
 * month's step near a re-solve with the city's tonnes in.
 *
 * WHY. The world was a price list, and the market that replaces it can be
 * wrong in ways no city would show: a solve that stops before the makers clear
 * (every price off by a percent and nobody the wiser), a calibration that
 * leaves Halifax a different band from the literals the whole economy was
 * balanced on (D12), a floor above a ceiling (a city that makes money buying
 * and selling the same tonne to itself), a band that does not move with the
 * city's own tonnes, a restored save that gives another band. Each is held to
 * a figure the model does not compute for itself: the residuals are
 * recomputed here from the file's pairs, the fill is solved a second way, the
 * literals are Good's.
 *
 * THE DATA. On the fixture (WorldData.FIXTURE, twelve nations) always; on the
 * full world-1.bin where it is named (-Dcbs.world=<path>, WorldData.locate()),
 * for every section, and a line says when it is not.
 *
 * What this has to prove:
 *   1. THE CHAINED SOLVE (CU2; WorldChain, spec-world-prices 3): the January
 *      solves the goods inputs first, cold at the founding (the calendar's first
 *      year, and again at the file's first, 2000) and warm after, on both paths,
 *      and holds three claims, each to a figure recomputed from the file's pairs
 *      and the freight table: a root's reference band stands on its price path
 *      (the anchor); a made good is what its inputs cost the nation landed, less
 *      the copper charge, plus its own part, which clears and meets the
 *      manufactures index's level to SOLVE_TOL; every maker clears (a root's sales
 *      over supply, a made good's supply over its sales). The sweeps are counted.
 *   2. THE CALIBRATION: the reference city (Halifax, 2025, Historical) sees
 *      Good's literals on every calibrated side to 1e-9, except concentrate and
 *      anode, which carry the played year's charge and not 2024's the literals
 *      stand on (call star 6 (a)), and are held to the charge's difference; no
 *      two-sided good goes without; a good that does not calibrate keeps the
 *      freight scale the plain pass gave it, its class's median.
 *   3. THE FLOOR IS NEVER ABOVE THE CEILING: every good, 2000-2040, both
 *      paths, at three sites, the city's exports and imports each 0, 0.1%,
 *      1%, 10% and 50% of the world's use; and the floor falls with the
 *      city's exports as the ceiling rises with its imports.
 *   4. A CITY MOVES ITS PRICE AS BIG AS IT IS: every original world-fraction
 *      stress remains. The 0.01% ordinary city moves every good under 1%, with
 *      one named full-file PIG_IRON condition: if its independent native move
 *      exceeds 1%, the forecast must agree within 1% of gross price. At 10%
 *      of world use every good still moves by at least 5%.
 *   5. THE MONTH'S STEP IS NEAR A RE-SOLVE (a made good's makers each supply
 *      what they sell at its chained price, so its re-solve starts from a scale
 *      a maker): the fill's netback (the band's floor)
 *      within 3% of the price it is sold at of the nations' solve again with the
 *      city's tonnes delivered. Every original 0.1% world stress binds for
 *      every good. At 1% the median and lumber, crude, iron and grains each
 *      bind; the bounded forecast also requires all goods within 3%. 5% and 10% are
 *      printed, the step's reach beyond a giant city's 1%, and so is lumber at
 *      all four volumes (the study's 4.4 table).
 *   6. SEEDS: two seeds differ, one seed repeats to the bit, Historical's 2025
 *      is the same on any seed.
 *   7. THE SAVE: prices and scales restored give the bands and allocations of
 *      the market they came from, to the bit, and a wrong size is refused.
 *   8. THE STAND-IN: a generated world's site is a coastal nation drawn by its
 *      output, the same each time.
 *   9. THE PIECES: the fill against a plain water-filling, the allocation
 *      against its volumes, a berth never dearer, a nation's buyer price never
 *      above its own mill price. The no-trade band and the nations' buyer
 *      prices agree bit for bit with an exhaustive scan, with and without a berth.
 *  10. THE WOOD CASE (full file; printed, not asserted): a Halifax city's
 *      lumber buyers and where the others join.
 *  11. THE TIMINGS: the Base, the founding solve, a January, a month's bands.
 *  12. THE CHAIN HOLDS (full file; printed on the fixture): at the reference
 *      site and at a generated world's stand-in, every fifth January 1900-2200
 *      on the Historical path and on Random seeds 1, 5, 9 and 48213, halving
 *      inputs with conversion and freight fixed lowers each uncharged recipe's
 *      maker prices by no more than half. Rod's positive conversion causes its
 *      ratio to its inputs to rise; rod and wire's city band ends cannot rise.
 *      Rod's physical catalogue bill plus literal conversion and its actual
 *      route binds every price level and rejects the original2.41/2.68 defect.
 *      Every works' original literal-centered median and its independent
 *      physical-budget median bind at WORKS_MEDIAN; wire's median stays within
 *      WIRE_ON_ROD_MEDIAN of its literal ratio.
 *  13. THE RECIPE TABLE IS buildings.json's: each WorldChain.RECIPE row's shares
 *      are the works' uses over its sales (all it makes) at the literals'
 *      mid-band prices, to RECIPE_TOL; wire's 0.70 rod (Jerus's call) is
 *      printed, not asserted.
 *  14. THE GUARD KEEPS THE SOLVE TO THE NUMBERS: a good's solve started with a
 *      maker's price that is not a number is put back by the guard and ends
 *      clear; on the full file a drawn world whose crude left the numbers on
 *      main is played January by January and stops no good at SOLVE_MAX_PASSES
 *      (the chained solve starts a root on the year's level and anchors it, and
 *      no longer draws the guard there: printed).
 *  15. THE COPPER CHARGE: Nations' swing has its large peaks on the record's
 *      years, stays in its band, is a pure function and moves with the seed,
 *      and has no yearly record; in a solved January concentrate carries it,
 *      anode REFINING_PART of it, and no other good any.
 *  16. THE MANUFACTURES HELD TO THEIR CHAIN (MA2; full file): the city meets
 *      fabricated steel, machinery and the four vehicles at its site, its
 *      berth as it stands, on their inputs' bands there by their shares plus
 *      their own part on the level, every January to 2100 on the default and
 *      Historical paths and on a drawn world, at the reference, the
 *      playtest's stand-in and with a berth (the cause: main's fabricated
 *      steel stood there at up to 2.41 of its chain), and from the month a
 *      berth stands; the nations' January and every other good's band are
 *      as before MA2 to the bit.
 *  17. JANUARY PREPARATION: part or all of the national chain is calculated
 *      in earlier months and used in January, with the same result as a fresh
 *      solve. A changed site or berth still prices the live year until then.
 *      Absent data, another year, a replaced warm start and the cache are
 *      each caused, as is a refused restore that leaves preparation intact.
 *      A complete city view also publishes its own curves to the bit, and
 *      changing its inputs or missing a fill month leaves the national work usable.
 *
 * Every fixture causes its condition: the city's volumes are shares of the
 * good's own world use, a seed is drawn so that two worlds differ, a save is
 * restored into a market that has solved nothing.
 */
public class WorldMarketCheck {

    static int fails = 0;
    /** Where the harness prints: the console. */
    static final PrintStream out = System.out;

    /** What the band timing adds up, so that the optimiser cannot drop the calls it is timing. */
    static double sink;

    /** The seed the single-world sections use. */
    static final long BASE_SEED = 11;

    /** The city's yearly exports and imports in sections 3 and 4, as shares of the good's world use. */
    static final double[] SHARES = {0, .001, .01, .1, .5};

    /** The volumes of section 5, shares of the world's use. */
    static final double[] STEPS = {.001, .01, .05, .10};

    /** The month's step is within this share of the price (the served buyers' landed price, tonne-weighted) of the re-solve's figure: a freight-heavy good's netback is a small remainder of its price, so a share of the netback is not what the row means. */
    static final double STEP_TOL = .03;

    /** An ordinary city (0.01% of the world's use) moves its netback by less than this share of the price it sells at, a big one (10%) by at least BIG_MOVE of it. */
    static final double SMALL_MOVE = .01, BIG_MOVE = .05;

    /** The shares of a good's world use section 4 reads: an ordinary city's, a large mill town's (printed only: the host's market is small), and a big city's. */
    static final double ORDINARY_SHARE = .0001, LARGE_SHARE = .001, BIG_SHARE = .1;

    /** The goods whose step is asserted within STEP_TOL at 1% of world use, beside the median: the study's and the brief's four. */
    static final Good[] ONE_PERCENT = {Good.LUMBER, Good.CRUDE, Good.IRON, Good.GRAINS};

    /** Two figures that should be one are the same within this share. */
    static final double SAME = 1e-9;

    /** Seeds drawn for the stand-in. */
    static final int STAND_IN_SEEDS = 2_000;

    /** A frequency is judged within this many standard deviations of a binomial. */
    static final double SIGMAS = 4.5;

    /** Two figures that are one piece of arithmetic done twice (a price that is the sum of its parts, a ratio of two charges) agree within this share. */
    static final double ARITHMETIC = 1e-12;

    /** A root's reference band stands on its path's target within this, in logs: ten times the anchor's own stop (WorldMarket.ANCHOR_TOL), the worst measured on these years being 9.4e-11 (a band off its path by percents in main). */
    static final double ANCHOR_CHECK_TOL = 10 * WorldMarket.ANCHOR_TOL;

    /** The played 2025 band of concentrate or anode moves off its literal by the charge's whole difference, within this share of it: the worst measured is 6.0e-14 of it. */
    static final double CHARGE_ROOM = 1e-12;

    /** A rod quote's departure from the physical bill is within this share of its literal conversion; actual input and output freight are read separately. */
    static final double ROD_ON_CATHODE = .10;

    /** The median over every January read of wire's floor over its literal export price, over rod's, stands within this of 1: the measured median is 1.038, main's world stands 0.12 to 0.18 off (0.82 and 0.88, 3.2); the worst January is 0.98 off (Random seed 9, 1900) since wire's 30% own part follows the manufactures index and rod the copper path, so it is the median that holds the study's claim. */
    static final double WIRE_ON_ROD_MEDIAN = .05;

    /** The original works' median feed/sales over its literal stays within this of1; the independent physical budget uses the same tolerance. */
    static final double WORKS_MEDIAN = .10;

    /** A recipe row's share of an input is within this (absolute) of the works' uses and makes at the literals' mid-band prices: a few points, as the dial is rounded to the hundredth. */
    static final double RECIPE_TOL = .03;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-130s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-130s %s  %s%n", label, Timing.verdict(ok, label), detail);
    }

    /** Figures compared one by one, reported as one line: every one has to agree, and at least one has to have been read. */
    static final class Tally {
        int n, bad;
        String first;

        void see(boolean ok, Supplier<String> what) {
            n++;
            if (!ok) {
                bad++;
                if (first == null) first = what.get();
            }
        }
    }

    static void tally(String label, Tally t) {
        boolean ok = t.n > 0 && t.bad == 0;
        if (!ok) fails++;
        out.printf("%-130s %s  (%d of %d agree)%s%n", label, ok ? "OK" : "FAIL", t.n - t.bad, t.n,
                t.bad > 0 ? "; the first that does not: " + t.first : t.n == 0 ? "; none read" : "");
    }

    static boolean near(double a, double b, double rel) { return Math.abs(a - b) <= rel * Math.abs(b); }

    static boolean same(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    static boolean same(double[] a, double[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (!same(a[i], b[i])) return false;
        return true;
    }

    /** The world file and what is built on it: the fixture or the full file. */
    static final class Scope {
        final String name;
        final WorldData data;
        final WorldMarket.Base base;
        final double baseMillis;

        Scope(String name, WorldData data, WorldMarket.Base base, double baseMillis) {
            this.name = name;
            this.data = data;
            this.base = base;
            this.baseMillis = baseMillis;
        }

        WorldMarket market(Nations.Path path, long seed) { return new WorldMarket(base, new Nations(data, path, seed)); }
    }

    public static void main(String[] args) throws Exception {
        long start = System.nanoTime();
        byte[] bytes = WorldDataCheck.resource(WorldData.FIXTURE);
        if (bytes == null) {
            assertTrue("no fixture: " + WorldData.FIXTURE + " is not beside the classes", false);
            System.out.println("\n" + fails + " FAILED");
            System.exit(1);
        }
        // the full file's Base is built first, while the JVM is cold: BASE_MS is the game's wait, not a warm process's
        Path fullPath = WorldData.locate();
        String named = System.getProperty(WorldData.PROPERTY);
        boolean fullThere = fullPath != null && Files.isRegularFile(fullPath);
        WorldMarket.Base fullBase = null;
        double fullMillis = 0;
        if (fullThere) {
            long t1 = System.nanoTime();
            fullBase = WorldMarket.Base.load(fullPath);
            fullMillis = (System.nanoTime() - t1) / 1e6;
        }
        WorldData fixture = WorldData.of(bytes);
        long t0 = System.nanoTime();
        Scope fx = new Scope("fixture", fixture, WorldMarket.Base.of(fixture), (System.nanoTime() - t0) / 1e6);
        sections(fx);
        theRecipeTable();
        theSellerValues(bytes);

        out.println("--- the full file, when it is named ---");
        if (named != null && !named.isBlank() && !fullThere) {
            assertTrue("the file -D" + WorldData.PROPERTY + " names is there (" + named + ")", false);
        } else if (!fullThere) {
            out.println("world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>) nor at " + WorldData.DATA_FILE + ": its sections did not run");
        } else {
            out.println("reading " + fullPath.toAbsolutePath());
            try (WorldData full = WorldData.open(fullPath)) {
                Scope all = new Scope("full", full, fullBase, fullMillis);
                sections(all);
                theWoodCase(all);
            }
        }
        out.printf("%nWorldMarketCheck took %.1f s%n", (System.nanoTime() - start) / 1e9);
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /**
     * EP1: the base year growth() and level() read. The trade table is the file's base year (2019); a Random path begins from the file's first year's world
     * in the calendar's first year, so the year that table stands for is the base year less the stand-in's years (1919), as far into the path as it was
     * before the calendar moved; Historical's stand-in holds the file's first year's world and reads the base year itself. Caused on both paths: the
     * year read, and the growth and the price target the market solves against at the founding, a year on and a file year, each recomputed from Nations.
     */
    static void theBaseYear(Scope sc) {
        out.println("--- the base year the market reads: Random's is the table's less the stand-in's years, Historical's the table's (" + sc.name + ") ---");
        int standIn = sc.data.standInYears();
        assertTrue("fixture: the data has a stand-in century to move the base year by (" + standIn + " years)", standIn > 0);
        Tally year = new Tally(), growth = new Tally(), level = new Tally(), apart = new Tally();
        for (Nations.Path path : Nations.Path.values()) {
            Nations nations = new Nations(sc.data, path, BASE_SEED);
            WorldMarket m = new WorldMarket(sc.base, nations);
            int want = path == Nations.Path.HISTORICAL ? sc.base.baseYear : sc.base.baseYear - standIn;
            year.see(m.baseYearRead() == want, () -> path + " reads " + m.baseYearRead() + ", wanted " + want);
            int[] idx = WorldMarket.priceIndices(nations, sc.base.traded);
            for (int solved : new int[] {Nations.FIRST_YEAR, Nations.FIRST_YEAR + 7, WorldData.FILE_FIRST_YEAR + 5}) {
                m.solveYear(solved);
                double[] g = WorldMarket.growth(nations, solved, want, sc.base.n);
                growth.see(Arrays.equals(m.gHat(), g), () -> path + " " + solved + ": the growth solved against is not output over the output of " + want);
                for (int gi = 0; gi < idx.length; gi++) {
                    int good = gi;
                    level.see(m.levelTarget(gi) == WorldMarket.level(nations, idx[gi], solved, want), () -> path + " " + solved + ": good " + good + "'s price target is not over the price of " + want);
                }
                if (path != Nations.Path.HISTORICAL && solved == Nations.FIRST_YEAR)
                    apart.see(!Arrays.equals(g, WorldMarket.growth(nations, solved, sc.base.baseYear, sc.base.n)), () -> "the founding's growth is the same whichever base year is read");
            }
        }
        tally("the market reads the table's base year on Historical and the base year less the data's standInYears() on Random", year);
        tally("...the growth it solves against is each nation's output in the year over its output in that year", growth);
        tally("...and each good's price target is its real price in the year over its price in that year", level);
        tally("...and on Random the founding's growth is not the table's year's (the cause is there to read)", apart);
    }

    static void sections(Scope sc) {
        theSolve(sc);
        theBaseYear(sc);
        theCalibration(sc);
        theFloorUnderCeiling(sc);
        theBigCity(sc);
        if (sc.name.equals("full")) { ordinaryExceptionEvidence(sc); cappedBuyerAndReference(sc); }
        theStep(sc);
        if (sc.name.equals("fixture")) { limestoneTransition(sc); responseMemoConcurrency(sc); copperNativePair(sc); }
        physicalReference(sc);
        theSeeds(sc);
        theSave(sc);
        theStandIn(sc);
        thePieces(sc);
        theTimings(sc);
        theChainHolds(sc);
        theGuard(sc);
        theCopperCharge(sc);
        theManufacturesHeld(sc);
        thePreparation(sc);
    }

    /** Three exporters with at least two positive BACI pairs: the last one's partial weight must not price its full exports. */
    static int[] sellerExporters(WorldData.Flows f, int n) {
        int[] counts = new int[n], picked = new int[3];
        for (int p = 0; p < f.pairs(); p++) if (f.seller[p] != f.buyer[p] && f.flow[p] > 0) counts[f.seller[p] - 1]++;
        int at = 0;
        for (int i = 0; i < n && at < picked.length; i++) if (counts[i] >= 2) picked[at++] = i;
        if (at != picked.length) throw new IllegalStateException("seller-values fixture needs three exporters with two pairs");
        return picked;
    }

    /** A private in-memory copy: uniform export unit values except two deliberately different crude makers and one incomplete maker. */
    static WorldData sellerValuesFixture(byte[] bytes, boolean enabled) throws Exception {
        WorldData data = WorldData.of(bytes);
        boolean flag = false;
        for (String[] row : data.metaRows()) if (row[0].equals("dial") && row[1].equals("SELLER_UNIT_VALUES")) {
            if (enabled) row[2] = "1";
            else row[1] = "SELLER_UNIT_VALUES_DISABLED";
            flag = true;
        }
        if (enabled && !flag) {
            // This copy needs no citations check; borrow one source row to exercise the real metadata accessor, with no file writes.
            for (String[] row : data.metaRows()) if (row[0].equals("source")) {
                row[0] = "dial"; row[1] = "SELLER_UNIT_VALUES"; row[2] = "1"; flag = true; break;
            }
            if (!flag) throw new IllegalStateException("seller-values fixture needs a metadata source row");
        }
        for (int g = 1; g <= data.goodCount(); g++) {
            WorldData.Flows f = data.trade(g);
            double value = data.good(g).unitValue();
            double[] storedValues = data.good(g).sellerUnitValues();
            Arrays.fill(storedValues, value);
            int[] picked = data.good(g).key().equals(Good.CRUDE.name()) ? sellerExporters(f, data.nationCount()) : null;
            if (picked != null) { storedValues[picked[0]] = value * .8; storedValues[picked[1]] = value * 1.2; }
            boolean missing = false;
            for (int p = 0; p < f.pairs(); p++) {
                if (f.seller[p] == f.buyer[p]) {
                    f.tonnes[p] = 1e30; // Domestic source tonnes must not contaminate BACI export prices.
                    continue;
                }
                int seller = f.seller[p] - 1;
                double sellerValue = picked == null ? value : seller == picked[0] ? value * .8 : seller == picked[1] ? value * 1.2 : value;
                f.tonnes[p] = f.flow[p] * 1000 / sellerValue;
                if (picked != null && seller == picked[2] && !missing) { f.tonnes[p] = Double.NaN; missing = true; }
            }
        }
        return data;
    }

    /** Physical receipts recomputed independently from the file's monetary pairs at each seller's current mill price. */
    static double[] receivedTonnes(WorldData data, WorldMarket.Traded t, double[] phat, double[] growth) {
        WorldData.Flows f = data.trade(t.number);
        double[] phi = new double[t.n], received = new double[t.n];
        for (int p = 0; p < f.pairs(); p++) {
            int s = f.seller[p] - 1, b = f.buyer[p] - 1;
            phi[b] += f.flow[p] / t.use[b] * Math.pow(phat[s], -t.eps);
        }
        double kap = (t.eps + 1 - WorldMarket.DEMAND_ELASTICITY) / t.eps;
        for (int p = 0; p < f.pairs(); p++) {
            int s = f.seller[p] - 1, b = f.buyer[p] - 1;
            double spending = growth[b] * Math.pow(phi[b], -kap);
            received[b] += f.flow[p] * Math.pow(phat[s], -t.eps) * spending * 1000 / (t.v[s] * phat[s]);
        }
        return received;
    }

    /** WD1 / WN3-D: source tonnes cause two maker prices, an incomplete export basket falls back, and the resulting calibrated market obeys its laws. */
    static void theSellerValues(byte[] bytes) throws Exception {
        out.println("--- seller base prices from complete BACI export weights (WD1 / WN3-D) ---");
        try (WorldData data = sellerValuesFixture(bytes, true); WorldData old = sellerValuesFixture(bytes, false)) {
            int number = 0;
            for (int g = 1; g <= data.goodCount(); g++) if (data.good(g).key().equals(Good.CRUDE.name())) number = g;
            WorldData.Flows f = data.trade(number);
            int n = data.nationCount();
            int[] picked = sellerExporters(f, n);
            double global = data.good(number).unitValue();
            WorldMarket.Traded t = WorldMarket.Traded.of(data, number, n), legacy = WorldMarket.Traded.of(old, number, n);
            assertTrue("the fixture causes two different complete seller unit values", near(t.v[picked[0]], global * .8, ARITHMETIC)
                    && near(t.v[picked[1]], global * 1.2, ARITHMETIC) && t.v[picked[0]] != t.v[picked[1]]);
            boolean completeMeans = true;
            for (int i = 0; i < 2; i++) {
                double value = 0, tonnes = 0;
                for (int p = 0; p < f.pairs(); p++) if (f.seller[p] == picked[i] + 1 && f.seller[p] != f.buyer[p]) {
                    value += f.flow[p]; tonnes += f.tonnes[p];
                }
                completeMeans &= near(t.v[picked[i]], value * 1000 / tonnes, ARITHMETIC);
            }
            assertTrue("the two stored fixture prices are actual complete BACI export value/weight means", completeMeans);
            assertTrue("one missing export weight falls back to the global good value, ignoring domestic source tonnes", same(t.v[picked[2]], global));
            for (int p = 0; p < f.pairs(); p++) if (f.seller[p] == picked[0] + 1 && f.seller[p] != f.buyer[p]) {
                f.tonnes[p] *= 2;
                break;
            }
            assertTrue("a changed retained export basket does not reprice the full-world seller vector", same(t.v,
                    WorldMarket.Traded.of(data, number, n).v));
            boolean historical = true;
            for (int i = 0; i < n; i++) historical &= same(legacy.v[i], global) && same(legacy.s0[i], legacy.make[i] * 1000 / global)
                    && same(legacy.d0[i], legacy.use[i] * 1000 / global);
            assertTrue("a file without SELLER_UNIT_VALUES keeps every historical base price and quantity to the bit", historical);
            double[] supplied = new double[n], bought = new double[n];
            for (int p = 0; p < f.pairs(); p++) {
                int s = f.seller[p] - 1, b = f.buyer[p] - 1;
                double tonnes = f.flow[p] * 1000 / t.v[s];
                supplied[s] += tonnes;
                bought[b] += tonnes;
            }
            boolean physical = true;
            double supply = 0, demand = 0;
            for (int i = 0; i < n; i++) {
                physical &= near(t.s0[i], supplied[i], ARITHMETIC) && near(t.d0[i], bought[i], ARITHMETIC);
                supply += t.s0[i]; demand += t.d0[i];
            }
            assertTrue("base supply and buyers' tonnes reproduce all monetary pairs at their sellers' prices and conserve world tonnes", physical && near(supply, demand, ARITHMETIC));
            double[] ph = new double[n], growth = new double[n], lambda = {1};
            Arrays.fill(ph, 1); Arrays.fill(growth, 1);
            WorldMarket.solve(t, growth, null, true, 1, WorldMarket.SOLVE_TOL, ph, lambda, 0, new WorldMarket.Work(n));
            boolean baseFlows = same(lambda[0], 1);
            for (int i : t.makers) baseFlows &= same(ph[i], 1);
            assertTrue("distinct seller prices leave the exact-hat base solution at one, reproducing every base monetary flow", baseFlows);
            WorldMarket.Base base = WorldMarket.Base.of(data);
            WorldMarket market = new WorldMarket(base, new Nations(data, Nations.Path.HISTORICAL, BASE_SEED));
            market.solveYear(WorldMarket.REFERENCE_YEAR);
            int gi = market.indexOf(Good.CRUDE);
            assertTrue("the seller-price fixture builds a priced reference market", base.fit(Good.CRUDE) != WorldMarket.Fit.NONE);
            assertTrue("its calibrated root still clears every maker and its reference band is anchored", residual(data, market, Good.CRUDE)[0] <= WorldMarket.SOLVE_TOL
                    && Math.abs(Math.log(anchorRead(market, gi))) <= ANCHOR_CHECK_TOL);
            Tally received = new Tally(), conserved = new Tally();
            for (int year : new int[] {WorldData.FILE_FIRST_YEAR, WorldMarket.REFERENCE_YEAR, WorldMarket.REFERENCE_YEAR + 15}) {
                market.solveYear(year);
                for (Good g : base.goods()) {
                    int index = market.indexOf(g);
                    WorldMarket.Traded good = base.traded[index];
                    double[] want = receivedTonnes(data, good, market.phat(index), market.gHat());
                    double boughtTotal = 0, madeTotal = 0;
                    for (int i = 0; i < n; i++) {
                        int nation = i;
                        received.see(near(market.demand(index, i + 1), want[i], ARITHMETIC),
                                () -> g + " " + year + " " + data.nation(nation + 1).iso3() + ": demand differs from monetary-pair tonnes");
                        boughtTotal += market.demand(index, i + 1);
                        madeTotal += market.supply(index)[i];
                    }
                    double suppliedTotal = madeTotal, receivedTotal = boughtTotal;
                    conserved.see(near(suppliedTotal, receivedTotal, WorldMarket.SOLVE_TOL),
                            () -> g + " " + year + ": supply " + suppliedTotal + ", receipts " + receivedTotal);
                }
            }
            tally("every buyer's physical demand is its monetary bilateral purchases divided by current seller prices, at three years", received);
            tally("world physical receipts equal makers' supply to SOLVE_TOL, every good at three years", conserved);
            market.solveYear(WorldMarket.REFERENCE_YEAR);
            boundedForecast(new Scope("seller fixture",data,base,0),market);
            t = base.traded[gi];
            double[] carvedPrices = market.phat(gi), carvedScale = {market.lambda(gi)}, carve = new double[n];
            int buyer = t.users[0];
            double delivered = market.demand(gi, buyer + 1) * SHARES[3];
            carve[buyer] = delivered / t.d0[buyer];
            WorldMarket.solve(t, market.gHat(), carve, false, 1, WorldMarket.RESOLVE_TOL, carvedPrices, carvedScale, 0, new WorldMarket.Work(n));
            double[] uncarvedReceipts = receivedTonnes(data, t, carvedPrices, market.gHat());
            double carvedSupply = 0, carvedDemand = -delivered;
            for (int i = 0; i < n; i++) {
                carvedSupply += t.s0[i] * market.gHat()[i] * carvedScale[0] * Math.pow(carvedPrices[i], WorldMarket.SUPPLY_ELASTICITY);
                carvedDemand += uncarvedReceipts[i];
            }
            assertTrue("the city's re-solve removes its delivered physical tonnes and still conserves world tonnes to RESOLVE_TOL",
                    uncarvedReceipts[buyer] > delivered && near(carvedSupply, carvedDemand, WorldMarket.RESOLVE_TOL));
            WorldMarket restored = new WorldMarket(base, new Nations(data, Nations.Path.HISTORICAL, BASE_SEED));
            boolean saved = restored.restore(market.solvedYear(), market.savedPrices(), market.savedScales());
            for (Good g : base.goods()) saved &= same(market.band(g, 0, 0), restored.band(g, 0, 0));
            assertTrue("seller-price save restoration reproduces every solved band to the bit", saved);
        }
    }

    /* =====================================================================
       1. THE CHAINED SOLVE
       ===================================================================== */

    /** The largest of a figure over many readings, and where it was read. */
    static final class Worst {
        double v;
        String at = "";

        void see(double x, Supplier<String> where) {
            if (x > v || Double.isNaN(x)) {
                v = x;
                at = where.get();
            }
        }

        @Override public String toString() { return String.format(Locale.ROOT, "%.3g (%s)", v, at); }
    }

    /** What a good's makers made at the base year's prices (thousand US$), summed from the file's pairs. */
    static double[] madeIn(WorldData data, WorldMarket.Traded t, int n) {
        WorldData.Flows f = data.trade(t.number);
        double[] make = new double[n];
        for (int k = 0; k < f.pairs(); k++) make[f.seller[k] - 1] += f.flow[k];
        return make;
    }

    /**
     * Each maker's sales of a good (thousand US$ of the base year) at the prices p it asks (a good's phat, over the base year's), recomputed from the
     * file's pairs alone: p^-eps times the pair's flow times the buyer's spending over its price index, as the solve has it; gh is the nations' growth.
     */
    static double[] sales(WorldData data, WorldMarket.Traded t, double[] p, double[] gh) {
        WorldData.Flows f = data.trade(t.number);
        int n = p.length;
        double eps = t.eps;
        double[] use = new double[n], phi = new double[n], sales = new double[n];
        for (int k = 0; k < f.pairs(); k++) use[f.buyer[k] - 1] += f.flow[k];
        for (int k = 0; k < f.pairs(); k++) {
            int s = f.seller[k] - 1, b = f.buyer[k] - 1;
            phi[b] += f.flow[k] / use[b] * Math.pow(p[s], -eps);
        }
        for (int k = 0; k < f.pairs(); k++) {
            int s = f.seller[k] - 1, b = f.buyer[k] - 1;
            double spending = gh[b] * Math.pow(phi[b], -(1 - WorldMarket.DEMAND_ELASTICITY) / eps);
            sales[s] += Math.pow(p[s], -eps) * f.flow[k] * spending / phi[b];
        }
        return sales;
    }

    /** One good's solved state recomputed from the file's pairs alone: {the worst of sales over supply less 1 over the makers, the mean mill price over its path's level less 1 in magnitude}. */
    static double[] residual(WorldData data, WorldMarket m, Good g) {
        int gi = m.indexOf(g);
        WorldMarket.Traded t = m.base().traded[gi];
        int n = m.nationCount();
        double[] p = m.phat(gi), gh = m.gHat();
        double lambda = m.lambda(gi);
        double[] make = madeIn(data, t, n), sales = sales(data, t, p, gh);
        double worst = 0, total = 0, index = 0;
        for (int i = 0; i < n; i++) {
            if (!(make[i] > 0)) continue;
            double supply = make[i] * gh[i] * lambda * Math.pow(p[i], 1 + WorldMarket.SUPPLY_ELASTICITY);
            worst = Math.max(worst, Math.abs(sales[i] / supply - 1));
            total += make[i];
            index += make[i] * p[i];
        }
        return new double[] { worst, Math.abs(index / total / m.levelTarget(gi) - 1) };
    }

    /**
     * The cheapest actual landed quote, independently reconstructed from makers and routes. Seller-valued files read calibrated money over the
     * literal mid-band price; legacy files read the index over that nation's base-year landed cost. 1 where no maker reaches the nation.
     */
    static double[] landed(WorldMarket m, int pg) {
        WorldMarket.Base base = m.base();
        WorldMarket.Traded t = base.traded[pg];
        int n = base.nationCount();
        double[] ph = m.phat(pg), cost = new double[n];
        double phi = t.phi > 0 ? t.phi : WorldMarket.PHI_FALLBACK;
        for (int i = 0; i < n; i++) {
            double now = Double.POSITIVE_INFINITY, then = Double.POSITIVE_INFINITY;
            for (int k : t.makers) {
                double f = phi * base.freight[k * n + i];
                now = Math.min(now, t.v[k] * ph[k] + f);
                then = Math.min(then, t.v[k] + f);
            }
            cost[i] = now < Double.POSITIVE_INFINITY && then > 0 ? base.costChain ? t.sigma * now / literalMiddle(t.good) : now / then : 1;
        }
        return cost;
    }

    /**
     * What a made good's inputs cost in each of its makers' nations, less the copper charge where the good carries one (never below WorldMarket.CHARGE_LEAVES
     * of the inputs' cost): the sum over its inputs of the recipe's share times what the input costs the nation (landed above); landed is the year's
     * cache of that, by good.
     */
    static double[] inputsOf(WorldMarket m, int gi, double[][] landed) {
        WorldMarket.Base base = m.base();
        WorldMarket.Traded t = base.traded[gi];
        WorldChain chain = base.chain;
        double[] cost = new double[base.nationCount()];
        for (int k = 0; k < chain.parent[gi].length; k++) {
            int pg = chain.parent[gi][k];
            if (landed[pg] == null) landed[pg] = landed(m, pg);
            for (int i : t.makers) cost[i] += chain.share[gi][k] * landed[pg][i];
        }
        double chi = m.charge(t.good);
        if (base.costChain) chi /= base.refCopper;
        if (chi > 0) for (int i : t.makers) cost[i] = Math.max(WorldMarket.CHARGE_LEAVES * cost[i], cost[i] - chi);
        if (base.costChain) for (int i : t.makers) cost[i] = (cost[i] * literalMiddle(t.good) * (chain.own[gi] == 0 ? base.conversion[gi] : 1) + base.quoteBasis[gi]) / (t.sigma * t.v[i]);
        return cost;
    }

    static double literalMiddle(Good g) {
        return g.importable() && g.exportable() ? .5 * (g.worldImportPrice() + g.worldExportPrice()) : g.importable() ? g.worldImportPrice() : g.worldExportPrice();
    }

    static double ownShare(WorldMarket.Base base, int gi, int maker) {
        WorldMarket.Traded t = base.traded[gi];
        return base.chain.own[gi] * (base.costChain ? literalMiddle(t.good) * base.conversion[gi] / (base.refMuv * t.sigma * t.v[maker]) : 1);
    }

    /** A price perturbation of bilateral physical receipts independently identifies the tonne share used by the city's displacement slope. */
    static void physicalReceiptShares(WorldMarket m, boolean full) {
        Tally shares = new Tally(); int differs = 0;
        WorldMarket.Base b = m.base();
        try {
            var read = WorldMarket.class.getDeclaredMethod("pairShare", int.class, WorldMarket.Traded.class, int.class, int.class);
            read.setAccessible(true);
            for (Good g : new Good[]{Good.COPPER, Good.PIG_IRON}) {
                int gi = m.indexOf(g); if (gi < 0) continue;
                WorldMarket.Traded t = b.traded[gi]; double[] ph = m.phat(gi), a = new double[b.n];
                for (int i : t.makers) a[i] = Math.pow(ph[i], -t.eps);
                for (int buyer : full ? new int[]{b.referenceHost() - 1} : t.users) {
                    double phi = t.ownPi[buyer] * a[buyer];
                    for (int q = t.bStart[buyer]; q < t.bStart[buyer + 1]; q++) phi += t.bPi[q] * a[t.bMaker[q]];
                    for (int i : t.makers) {
                        double[] plus = ph.clone(), minus = ph.clone(), ap = a.clone(), am = a.clone();
                        double h = 1e-4; plus[i] *= Math.exp(h); minus[i] *= Math.exp(-h);
                        ap[i] = Math.pow(plus[i], -t.eps); am[i] = Math.pow(minus[i], -t.eps);
                        double derivative = -(Math.log(t.received(buyer, ap, plus, 0)) - Math.log(t.received(buyer, am, minus, 0))) / (2 * h * (1 + t.eps));
                        double share = (double) read.invoke(m, gi, t, i, buyer), pi = i == buyer ? t.ownPi[buyer] : 0;
                        for (int q = t.bStart[buyer]; q < t.bStart[buyer + 1]; q++) if (t.bMaker[q] == i) pi = t.bPi[q];
                        double money = pi * a[i] / phi;
                        if (Math.abs(share - money) > WorldMarket.SOLVE_TOL) differs++;
                        int maker = i;
                        shares.see(Math.abs(share - derivative) <= WorldMarket.SOLVE_TOL, () -> g + " " + b.iso[maker] + ": tonne share " + share + ", independent receipt derivative " + derivative);
                    }
                }
            }
        } catch (ReflectiveOperationException e) { assertTrue("physical receipt share is readable: " + e, false); }
        if (full) assertTrue("physical receipt shares differ from monetary CES shares on the actual basket (" + differs + " caused)", differs > 0);
        else out.println("fixture receipt identities read all buyers; " + differs + " money/tonne differences observed (full basket supplies the nonzero cause)");
        tally("supplier displacement uses physical tonne shares, independently identified by finite differences of bilateral receipts", shares);
    }

    /**
     * The anchor's read of a root, recomputed from its makers' solved prices: the reference city's band over the band the calibration left it, a calibrated
     * good by the geometric middle of its two sides, a one-sided good by its calibrated side; NaN where the side is not above 0 (a price below its freight:
     * the anchor leaves such a year as the solve had it).
     */
    static double anchorRead(WorldMarket m, int gi) {
        WorldMarket.Base base = m.base();
        WorldMarket.Traded t = base.traded[gi];
        double[] ph = m.phat(gi), p = new double[ph.length];
        for (int i = 0; i < p.length; i++) p[i] = t.v[i] * ph[i];
        double[] fl = base.referenceBand(t, p, t.phi);
        if (t.fit == WorldMarket.Fit.CALIBRATED) {
            double f = t.sigma * fl[0] / t.refFloor, c = t.sigma * fl[1] / t.refCeiling;
            return f > 0 && c > 0 && Double.isFinite(f) && Double.isFinite(c) ? Math.sqrt(f * c) : Double.NaN;
        }
        double s = t.good.importable() ? t.sigma * fl[1] / t.refCeiling : t.sigma * fl[0] / t.refFloor;
        return s > 0 && Double.isFinite(s) ? s : Double.NaN;
    }

    static void theSolve(Scope sc) {
        out.println("--- the chained January solve: a root's band meets its path, a made good is its inputs plus its own part, every maker clears (" + sc.name + ") ---");
        WorldChain chain = sc.base.chain;
        int n = sc.base.nationCount();
        Tally anchored = new Tally(), assembled = new Tally(), clearing = new Tally(), years = new Tally();
        Worst anchorMiss = new Worst(), ownClear = new Worst(), ownLevel = new Worst(), priceMiss = new Worst(), supplyMiss = new Worst();
        List<String> left = new ArrayList<>();
        List<Integer> cold = new ArrayList<>(), warm = new ArrayList<>();
        double tol = WorldMarket.SOLVE_TOL * (1 + 1e-9);
        // Two foundings per path: the calendar's first year (EP1: the stand-in century's, where a city begins) and the file's own first, 2000 (real years).
        for (Nations.Path path : Nations.Path.values()) {
            for (int start : new int[] {Nations.FIRST_YEAR, WorldData.FILE_FIRST_YEAR}) {
                WorldMarket m = sc.market(path, BASE_SEED);
                for (int y = start; y <= start + 10; y++) {
                    m.solveYear(y);
                    int yy = y, first = start;
                    years.see(m.solvedYear() == y, () -> "solved " + m.solvedYear() + " for " + yy);
                    double[][] landed = new double[sc.base.traded.length][];
                    double[] gh = m.gHat();
                    for (Good g : sc.base.goods()) {
                        (y == start ? cold : warm).add(m.passes(g));
                        if (y != start && y != start + 5 && y != start + 10) continue;
                        int gi = m.indexOf(g);
                        WorldMarket.Traded t = sc.base.traded[gi];
                        Supplier<String> where = () -> g + " " + path + " " + yy + " (from " + first + ")";
                        if (!chain.made(gi)) {
                            double[] r = residual(sc.data, m, g);
                            clearing.see(r[0] <= tol, () -> where.get() + ": sales over supply off by " + r[0]);
                            if (!(t.sigma > 0) || !(t.phi > 0)) continue;
                            double read = anchorRead(m, gi), target = m.anchorTarget(gi);
                            if (Double.isNaN(read)) {
                                left.add(where.get());
                                continue;
                            }
                            double miss = Math.abs(Math.log(read / target));
                            anchorMiss.see(miss, where);
                            anchored.see(miss <= ANCHOR_CHECK_TOL, () -> where.get() + ": the reference band stands " + read + " of the band the calibration left, the path says " + target);
                            continue;
                        }
                        double[] ph = m.phat(gi), in = inputsOf(m, gi, landed);
                        double own = chain.own[gi];
                        if (own > 0) {
                            // q: its own part, what is left of the price once its inputs are paid; it clears at its own level on the manufactures index
                            double[] q = new double[n];
                            Arrays.fill(q, 1);
                            for (int i : t.makers) q[i] = (ph[i] - in[i]) / ownShare(sc.base, gi, i);
                            double[] make = madeIn(sc.data, t, n), sl = sales(sc.data, t, q, gh);
                            double lam = m.lambda(gi), worst = 0, total = 0, index = 0;
                            for (int i : t.makers) {
                                double supply = make[i] * gh[i] * lam * Math.pow(q[i], 1 + WorldMarket.SUPPLY_ELASTICITY);
                                worst = Math.max(worst, Math.abs(sl[i] / supply - 1));
                                total += make[i];
                                index += make[i] * q[i];
                            }
                            double level = Math.abs(index / total / m.ownLevelTarget(gi) - 1), clears = worst;
                            ownClear.see(clears, where);
                            ownLevel.see(level, where);
                            assembled.see(clears <= tol && level <= tol, () -> where.get() + ": its own part's sales are off its supply by " + clears + ", its mean off the level by " + level);
                        } else {
                            double off = 0;
                            for (int i : t.makers) off = Math.max(off, Math.abs(ph[i] / Math.max(in[i], WorldMarket.PRICE_FLOOR) - 1));
                            double miss = off;
                            priceMiss.see(miss, where);
                            assembled.see(miss <= ARITHMETIC, () -> where.get() + ": a good with no part of its own is off its inputs' cost by " + miss);
                        }
                        double[] sup = m.supply(gi), sl = sales(sc.data, t, ph, gh);
                        double worst = 0;
                        for (int i : t.makers) worst = Math.max(worst, Math.abs(sl[i] * 1000 / (t.v[i] * ph[i]) / sup[i] - 1));
                        double clears = worst;
                        supplyMiss.see(clears, where);
                        clearing.see(clears <= tol, () -> where.get() + ": its makers' supply is off their sales at its price by " + clears);
                    }
                }
            }
        }
        tally("the solved year is the year asked for", years);
        tally("a root's reference band stands on its path: over the band the calibration left it, within ANCHOR_CHECK_TOL (" + ANCHOR_CHECK_TOL + ") in logs of the path's level over the literals', the founding, five and ten years on, both starts, both paths", anchored);
        out.println("the worst anchor miss, in logs: " + anchorMiss);
        assertTrue("no year the anchor left (the reference band not above 0 at the solve's prices) on these years: " + left.size() + (left.isEmpty() ? "" : ", the first " + left.get(0)), left.isEmpty());
        tally("a made good is its inputs' landed cost (less the copper charge) plus its own part: the part clears and meets the manufactures index's level to SOLVE_TOL, a good with none is its inputs' cost to 1e-12", assembled);
        out.println("worst own part: sales over supply " + ownClear + "; mean over the level " + ownLevel + "; a good with no part, off its inputs' cost " + priceMiss);
        tally("every maker clears within SOLVE_TOL: a root's sales over supply, a made good's supply over its sales at its price, recomputed from the file's pairs", clearing);
        out.println("worst made good, supply over its sales at its price: " + supplyMiss);
        Collections.sort(cold);
        Collections.sort(warm);
        out.printf("sweeps a good: founding (cold, " + Nations.FIRST_YEAR + " and " + WorldData.FILE_FIRST_YEAR + ") median %d, worst %d; a January after (warm) median %d, worst %d%n",
                cold.get(cold.size() / 2), cold.get(cold.size() - 1), warm.get(warm.size() / 2), warm.get(warm.size() - 1));
        assertTrue("no good stopped at SOLVE_MAX_PASSES (" + WorldMarket.SOLVE_MAX_PASSES + "): the worst took " + Math.max(cold.get(cold.size() - 1), warm.get(warm.size() - 1)),
                Math.max(cold.get(cold.size() - 1), warm.get(warm.size() - 1)) < WorldMarket.SOLVE_MAX_PASSES);
    }

    /* =====================================================================
       2. THE CALIBRATION
       ===================================================================== */

    static void theCalibration(Scope sc) {
        out.println("--- the reference city sees the game's literals (" + sc.name + ") ---");
        WorldMarket.Base base = sc.base;
        WorldMarket m = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        m.solveYear(WorldMarket.REFERENCE_YEAR);
        Tally literals = new Tally(), scales = new Tally(), medians = new Tally();
        List<String> unfit = new ArrayList<>(), onePlace = new ArrayList<>(), none = new ArrayList<>();
        Map<String, List<Double>> byClass = new HashMap<>();
        // the class's median is the plain pass's (CU2: a made good reads its input's freight scale, so the class median is only known after the plain pass)
        for (Good g : base.goods()) {
            int gi = m.indexOf(g);
            if (base.plainFit[gi] == WorldMarket.Fit.CALIBRATED) byClass.computeIfAbsent(base.traded[gi].goodClass, c -> new ArrayList<>()).add(base.plainPhi[gi]);
        }
        for (Good g : base.goods()) {
            WorldMarket.Traded t = base.traded[m.indexOf(g)];
            WorldMarket.Fit fit = base.fit(g);
            double[] b = m.band(g, 0, 0);
            boolean both = g.importable() && g.exportable();
            // concentrate and anode carry the played year's charge, not 2024's the literals stand on (call star 6 (a)): judged apart, below
            boolean charged = (g == Good.COPPER_CONC || g == Good.ANODE) && fit == WorldMarket.Fit.CALIBRATED;
            if (both && fit != WorldMarket.Fit.CALIBRATED) unfit.add(g + " (" + fit + ")");
            if (fit == WorldMarket.Fit.NONE) {
                none.add(g.toString());
                continue;
            }
            if (fit == WorldMarket.Fit.ONE_SIDED) onePlace.add(g.toString());
            scales.see(base.sigma(g) > 0 && Double.isFinite(base.sigma(g)) && base.phi(g) > 0 && Double.isFinite(base.phi(g)), () -> g + ": sigma " + base.sigma(g) + ", phi " + base.phi(g));
            if (charged) {
                literals.see(near(base.referenceFloor(g), g.worldExportPrice(), SAME) && near(base.referenceCeiling(g), g.worldImportPrice(), SAME), () -> g + "'s reference figures (the calibration reads CHARGE_LITERAL): " + base.referenceFloor(g) + " and " + base.referenceCeiling(g));
                continue;
            }
            if (g.importable()) literals.see(near(b[1], g.worldImportPrice(), SAME), () -> g + " (" + fit + ") ceiling " + b[1] + " against the literal " + g.worldImportPrice());
            else literals.see(Double.isNaN(b[1]), () -> g + " has no import side, and its ceiling is " + b[1]);
            if (fit == WorldMarket.Fit.CALIBRATED) {
                literals.see(near(b[0], g.worldExportPrice(), SAME), () -> g + " (" + fit + ") floor " + b[0] + " against the literal " + g.worldExportPrice());
                literals.see(near(base.referenceFloor(g), g.worldExportPrice(), SAME) && near(base.referenceCeiling(g), g.worldImportPrice(), SAME), () -> g + "'s reference figures");
            } else if (g.exportable()) {
                if (!both) literals.see(near(b[0], g.worldExportPrice(), SAME), () -> g + " (" + fit + ") floor " + b[0] + " against the literal " + g.worldExportPrice());
            } else {
                literals.see(Double.isNaN(b[0]), () -> g + " has no export side, and its floor is " + b[0]);
            }
            if (fit != WorldMarket.Fit.CALIBRATED) {
                // it keeps the freight scale the plain pass gave it, and the plain pass gave it its class's median of the goods that calibrated there
                int gi = m.indexOf(g);
                double old = base.plainPhi[gi] * (base.costChain && base.chain.made(gi) ? base.plainSigma[gi] / base.sigma(g) : 1);
                medians.see(near(base.phi(g), old, ARITHMETIC), () -> g + "'s freight scale " + base.phi(g) + " against the plain pass's, in the same currency, " + old);
                if (byClass.containsKey(t.goodClass)) {
                    List<Double> v = new ArrayList<>(byClass.get(t.goodClass));
                    Collections.sort(v);
                    int k = v.size();
                    double median = k % 2 == 1 ? v.get(k / 2) : .5 * (v.get(k / 2 - 1) + v.get(k / 2));
                    medians.see(near(base.plainPhi[gi], median, ARITHMETIC), () -> g + "'s plain freight scale " + base.plainPhi[gi] + " against its class's median " + median + " of the goods the plain pass calibrated");
                }
            }
        }
        tally("the reference city (Halifax, no berth, 2025, Historical) sees the literal on every side the city has, to 1e-9: calibrated goods both, one-sided goods theirs (concentrate and anode: their reference figures)", literals);
        tally("every good the market scales has a price scale and a freight scale above 0", scales);
        tally("a good that does not calibrate keeps the freight scale the plain pass gave it, and that is its class's median of the plain pass's calibrated goods where the class has one", medians);
        out.println("calibrated " + base.fits[WorldMarket.Fit.CALIBRATED.ordinal()] + ", one-sided " + onePlace + ", on the class median " + unfit + ", without a side " + none);
        assertTrue("no two-sided good goes uncalibrated: " + (unfit.isEmpty() ? "none" : unfit), unfit.isEmpty());
        assertTrue("the reference city stands in Canada (" + m.iso3(m.host()) + ")", m.iso3(m.host()).equals("CAN") && m.host() == base.referenceHost());
        if (base.costChain) physicalReceiptShares(m, sc.name.equals("full"));

        // concentrate and anode: the calibration read the charge the literals stand on (CHARGE_LITERAL), the played 2025 carries the year's own, so each side of
        // the played band stands off the literal by the charge's whole difference (times the good's price scale and unit value) and no more, cheaper where the
        // year's charge is the higher
        Tally moved = new Tally(), chargeMutations = new Tally();
        for (Good g : new Good[] {Good.COPPER_CONC, Good.ANODE}) {
            int gi = m.indexOf(g);
            if (gi < 0 || base.fit(g) != WorldMarket.Fit.CALIBRATED) {
                out.println(g + " is not a calibrated good on this file: its played band is not read");
                continue;
            }
            WorldMarket.Traded t = base.traded[gi];
            double part = g == Good.COPPER_CONC ? 1 : WorldMarket.REFINING_PART;
            double literalCharge = part * WorldMarket.CHARGE_LITERAL * base.refCopper, yearCharge = m.charge(g), diff = yearCharge - literalCharge;
            double[] b = m.band(g, 0, 0), lit = {g.worldExportPrice(), g.worldImportPrice()};
            double[] played = m.phat(gi), literalPrices = played.clone(), doubled = new double[base.n];
            base.price(gi, literalPrices, m.savedPrices(), new double[base.traded.length][], new Nations(sc.data, Nations.Path.HISTORICAL, Nations.DEFAULT_SEED), WorldMarket.REFERENCE_YEAR, true);
            // Mutation only: double the model's charge response. The allowance below comes independently from the literal charge difference.
            for (int i : t.makers) doubled[i] = t.v[i] * (2 * played[i] - literalPrices[i]);
            double[] badBand = base.referenceBand(t, doubled, t.phi);
            String[] side = {"floor", "ceiling"};
            double[] share = new double[2];
            for (int s = 0; s < 2; s++) {
                int ss = s;
                int maker = (s == 0 ? m.curve(g).levelAt(0).supplier() : m.curve(g).costLevelAt(0).supplier()) - 1;
                // Only the maker setting this endpoint supplies its charge room. A distant, expensive exporter cannot enlarge it.
                double chargeUnit = base.costChain ? literalMiddle(g) * base.conversion[gi] / (base.refCopper * t.sigma * t.v[maker]) : 1;
                double room = base.sigma(g) * t.v[maker] * chargeUnit * Math.abs(diff);
                share[s] = Math.abs(b[s] - lit[s]) / room;
                boolean way = diff > 0 ? b[s] < lit[s] : diff < 0 ? b[s] > lit[s] : near(b[s], lit[s], SAME);
                moved.see(way && Math.abs(b[s] - lit[s]) <= room * (1 + CHARGE_ROOM), () -> g + "'s " + side[ss] + " " + b[ss] + " against the literal " + lit[ss]
                        + ", the charge " + yearCharge + " against the literal's " + literalCharge + ", room " + room);
                chargeMutations.see(diff != 0 && Math.abs(t.sigma * badBand[s] - lit[s]) > room * (1 + CHARGE_ROOM),
                        () -> g + "'s " + side[ss] + " accepted a doubled charge delta within its independent room " + room);
            }
            out.printf(Locale.ROOT, "%s in %d, played over its literal: floor %.4f, ceiling %.4f; the year's charge %.4f against the literal's %.4f of the copper's base-year price; each side's move off its literal is the charge's whole difference to %.2e and %.2e of it%n",
                    g, WorldMarket.REFERENCE_YEAR, b[0] / lit[0], b[1] / lit[1], yearCharge, literalCharge, Math.abs(share[0] - 1), Math.abs(share[1] - 1));
        }
        tally("concentrate and anode in " + WorldMarket.REFERENCE_YEAR + " stand off their literals the way the year's charge says (cheaper where it is above the literal's) and by no more than its difference", moved);
        assertTrue("doubled-charge mutations exercise every charged band endpoint", chargeMutations.n == moved.n && chargeMutations.n > 0);
        tally("the independent charge room rejects a caused doubled charge-delta mutation at every endpoint", chargeMutations);

        // elsewhere the world is not the literal: Rotterdam, with a berth
        WorldMarket there = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        there.setSite(51.9, 4.5, true);
        there.solveYear(WorldMarket.REFERENCE_YEAR);
        int differ = 0, read = 0;
        for (Good g : base.goods()) {
            if (!g.exportable() || !(base.sigma(g) > 0)) continue;
            read++;
            if (!near(there.band(g, 0, 0)[0], g.worldExportPrice(), .01)) differ++;
        }
        assertTrue("a city at Rotterdam with a berth does not see the literals: its floor differs from the literal by more than 1% for " + differ + " of " + read + " goods", differ > 0);
        if(sc.base.costChain)positiveFits(sc);
    }

    /* =====================================================================
       3. THE FLOOR IS NEVER ABOVE THE CEILING
       ===================================================================== */

    /** The units a month a city trades to move a good's year by tonnes. */
    static void positiveFits(Scope sc) {
        Map<String, BuildingsTemplate> catalogue = buildingsByName();
        assertTrue("the catalogue is available for the complete positive-fit intersection", catalogue != null);
        if (catalogue == null) return;
        java.util.Set<Good> expected = java.util.EnumSet.noneOf(Good.class);
        for (BuildingsTemplate b : catalogue.values()) for (Good g : Good.values())
            if (b.makes(g) > 0 && sc.base.indexOf[g.ordinal()] >= 0) expected.add(g);
        Tally fits = new Tally();
        for (Good g : sc.base.goods()) if (expected.contains(g)) {
            int gi = sc.base.indexOf[g.ordinal()]; WorldMarket.Traded t = sc.base.traded[gi];
            fits.see(sc.base.conversion[gi] > 0 && t.phi > 0 && t.sigma > 0
                    && Double.isFinite(sc.base.conversion[gi] + t.phi + t.sigma) && t.fit != WorldMarket.Fit.NONE,
                    () -> g + " conversion/freight/price " + sc.base.conversion[gi] + "/" + t.phi + "/" + t.sigma + ", " + t.fit);
        }
        assertTrue("positive-fit coverage reads every catalogue output present in the world (" + expected.size() + ")", fits.n == expected.size() && fits.n > 0);
        tally("every catalogue/world made-good fit has positive finite conversion, freight and price", fits);
        for (double literal : new double[]{.1 * Good.COPPER_ROD.worldExportPrice(), 0, -Good.COPPER_ROD.worldExportPrice()}) {
            boolean rejected = false;
            String failure = "no exception";
            try { WorldMarket.Base.withExportLiteral(sc.data, Good.COPPER_ROD, literal); }
            catch (IllegalStateException e) { failure = e.getMessage(); rejected = failure.contains("COPPER_ROD") && failure.contains("positive conversion/freight"); }
            assertTrue("real calibration rejects COPPER_ROD's one export-literal mutation to " + literal + ": " + failure, rejected);
        }
    }

    /** Game units a month for tonnes a year of a good. */
    static double units(WorldMarket m, int gi, double tonnes) { return tonnes * m.base().traded[gi].unitsPerTonne / 12; }

    /** Checks one solved market at its site over the grid of the city's volumes. */
    static void order(WorldMarket m, Tally order, Tally falls, Tally game, String where, int[] combos) {
        for (Good g : m.base().goods()) {
            int gi = m.indexOf(g);
            double use = m.worldUse(gi);
            double lastFloor = Double.POSITIVE_INFINITY, lastCeiling = Double.NEGATIVE_INFINITY;
            for (double sx : SHARES) {
                double[] sold = m.model(gi, sx * use, 0), bought = m.model(gi, 0, sx * use);
                if (!Double.isNaN(sold[0])) {
                    falls.see(sold[0] <= lastFloor * (1 + 1e-12) || lastFloor == Double.POSITIVE_INFINITY, () -> where + " " + g + ": the floor rose to " + sold[0] + " with exports " + sx + " of the world's use");
                    lastFloor = sold[0];
                }
                if (!Double.isNaN(bought[1])) {
                    falls.see(bought[1] >= lastCeiling * (1 - 1e-12), () -> where + " " + g + ": the ceiling fell to " + bought[1] + " with imports " + sx + " of the world's use");
                    lastCeiling = bought[1];
                }
                for (double sm : SHARES) {
                    double[] b = m.model(gi, sx * use, sm * use);
                    combos[0]++;
                    if (Double.isNaN(b[0]) || Double.isNaN(b[1])) continue;
                    order.see(b[0] <= b[1], () -> where + " " + g + ": floor " + b[0] + " above ceiling " + b[1] + " at exports " + sx + " and imports " + sm + " of the world's use");
                    if (g.importable() && g.exportable() && m.base().sigma(g) > 0) {
                        double[] band = m.band(g, units(m, gi, sx * use), units(m, gi, sm * use));
                        game.see(band[0] <= band[1], () -> where + " " + g + ": the band " + band[0] + " to " + band[1]);
                    }
                }
            }
        }
    }

    static void theFloorUnderCeiling(Scope sc) {
        out.println("--- the floor is never above the ceiling (" + sc.name + ") ---");
        Tally order = new Tally(), falls = new Tally(), game = new Tally();
        int[] combos = new int[1];
        for (Nations.Path path : Nations.Path.values()) {
            WorldMarket m = sc.market(path, BASE_SEED);
            for (int y = 2000; y <= 2040; y++) {
                m.solveYear(y);
                order(m, order, falls, game, path + " " + y + " at Halifax", combos);
            }
        }
        // a city with a berth, and a generated world's stand-in, in three years each
        for (Nations.Path path : Nations.Path.values()) {
            WorldMarket rot = sc.market(path, BASE_SEED + 1), stand = sc.market(path, BASE_SEED + 2);
            rot.setSite(51.9, 4.5, true);
            stand.setStandIn(BASE_SEED, true);
            for (int y = 2000; y <= 2040; y++) {
                rot.solveYear(y);
                stand.solveYear(y);
                if (y % 20 != 0) continue;
                order(rot, order, falls, game, path + " " + y + " at Rotterdam", combos);
                order(stand, order, falls, game, path + " " + y + " at the stand-in " + stand.iso3(stand.host()), combos);
            }
        }
        out.println(combos[0] + " (good, exports, imports) combinations read");
        tally("the floor is never above the ceiling: every good, 2000-2040, both paths, exports and imports each 0, 0.1%, 1%, 10% and 50% of the world's use, three sites", order);
        tally("the same in the game's money, for every good with both sides", game);
        tally("the floor falls as the city's exports grow and the ceiling rises as its imports do", falls);
        // past every seller's capacity: the city buying three times the world's use of a good, which no seller can make
        WorldMarket past = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        past.solveYear(WorldMarket.REFERENCE_YEAR);
        int bounded = 0, goods = 0;
        String worst = "none";
        for (Good g : sc.base.goods()) {
            int gi = past.indexOf(g);
            if (gi < 0) continue;
            double[] b = past.model(gi, 0, 3 * past.worldUse(gi));
            if (Double.isNaN(b[1])) continue;
            goods++;
            if (Double.isFinite(b[1]) && b[1] >= (Double.isNaN(b[0]) ? 0 : b[0])) bounded++; else worst = g.name();
        }
        report("past every seller's capacity the ceiling stays finite and over the floor (WorldMarket.SCARCITY_MULTIPLE), every good with sellers",
                goods > 0 && bounded == goods, bounded + " of " + goods + " goods; first unbounded: " + worst);
    }

    /* =====================================================================
       4. A BIG CITY MOVES ITS PRICE, A SMALL ONE BARELY
       ===================================================================== */

    static void theBigCity(Scope sc) {
        out.println("--- a city moves its price as big as it is: an ordinary one barely, a tenth of the world's use a lot (" + sc.name + ") ---");
        WorldMarket m = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        m.solveYear(WorldMarket.REFERENCE_YEAR);
        Tally small = new Tally(), big = new Tally();
        List<String> largeOver = new ArrayList<>(), bigMisses = new ArrayList<>();
        double worstSmall = 0, worstSmallNet = 0, worstLarge = 0, worstLargeNet = 0, leastBig = Double.POSITIVE_INFINITY, leastBigNet = Double.POSITIVE_INFINITY;
        String worstSmallGood = "-";
        int goods = 0,normalCount=0,namedCount=0;
        for (Good g : sc.base.goods()) {
            if (!g.exportable() || !(sc.base.sigma(g) > 0)) continue;
            int gi = m.indexOf(g);
            double use = m.worldUse(gi), f0 = m.model(gi, 0, 0)[0];
            double xs = ORDINARY_SHARE * use, xl = LARGE_SHARE * use, xb = BIG_SHARE * use;
            double fs = m.model(gi, xs, 0)[0], fl = m.model(gi, xl, 0)[0], fb = m.model(gi, xb, 0)[0];
            double moveSmall = (f0 - fs) / m.servedPrice(gi, xs), moveLarge = (f0 - fl) / m.servedPrice(gi, xl), moveBig = (f0 - fb) / m.servedPrice(gi, xb);
            goods++;
            if (moveSmall > worstSmall) {
                worstSmall = moveSmall;
                worstSmallGood = g.toString();
            }
            worstSmallNet = Math.max(worstSmallNet, 1 - fs / f0);
            worstLarge = Math.max(worstLarge, moveLarge);
            worstLargeNet = Math.max(worstLargeNet, 1 - fl / f0);
            leastBig = Math.min(leastBig, moveBig);
            leastBigNet = Math.min(leastBigNet, 1 - fb / f0);
            WorldMarket.Resolved actual=sc.base.costChain&&sc.name.equals("full")&&g==Good.PIG_IRON?m.resolve(gi,xs):null;
            double actualMove=actual==null?0:(f0-Math.max(0,actual.realised()))/actual.price();
            boolean normal=moveSmall<SMALL_MOVE;
            double error=actual==null?Double.NaN:Math.abs(fs-Math.max(0,actual.realised()))/actual.price();
            WorldMarket.SaleEvidence evidence=actual==null?null:m.saleEvidence(gi,xs);
            boolean named=ordinaryException(sc,g,evidence,actualMove);
            boolean accepted=named?error<=SMALL_MOVE:normal;
            if(named) {
                namedCount++;
                int next=evidence.next();
                out.printf(Locale.ROOT,"named full 2025 PIG_IRON ordinary exception: actual move %.12f%%, forecast error %.12f%%, zero %.17g, native %.17g, gross %.17g, next %s q %.17g / tight D %.17g%n",
                        100*actualMove,100*error,f0,actual.realised(),actual.price(),m.iso3(next+1),evidence.tonnes()[next],evidence.demand()[next]);
            } else if(normal)normalCount++;
            small.see(accepted, () -> g + ": " + pct(moveSmall) + " of the price; independent actual "+pct(actualMove)+", forecast error "+pct(error));
            big.see(moveBig >= BIG_MOVE, () -> g + ": " + pct(moveBig) + " of the price");
            if (!(moveLarge < SMALL_MOVE)) largeOver.add(g + " " + pct(moveLarge));
            if (!(moveBig >= BIG_MOVE)) bigMisses.add(g + " " + pct(moveBig));
        }
        assertTrue("every original ordinary good is covered with no unnamed miss",small.n==goods&&normalCount+namedCount==goods);
        assertTrue("only the named full-file PIG_IRON ordinary case can use the conditional native evidence",namedCount<=1&&(namedCount==0||sc.name.equals("full")));
        tally("ordinary original <1% bar: "+normalCount+" normal goods; "+namedCount+" explicitly named native PIG_IRON cases",small);
        tally("a city selling 10% of a good's world use moves its netback by at least " + pct(BIG_MOVE) + " of that price, every exportable good (least " + pct(leastBig) + ")", big);
        out.println("  as shares of the netback itself: the 0.01% city moves it by at most " + pct(worstSmallNet) + ", the 10% city by at least " + pct(leastBigNet));
        out.println("  printed, not asserted: a city selling 0.1% of a good's world use (a large mill town) moves its netback by at most " + pct(worstLarge) + " of the price (" + pct(worstLargeNet)
                + " of the netback); " + largeOver.size() + " of " + goods + " goods by " + pct(SMALL_MOVE) + " or more, because the host's market is small and the re-solve agrees: " + largeOver);
        if (!bigMisses.isEmpty()) out.println("  big city, moved under " + pct(BIG_MOVE) + " of the price (" + bigMisses.size() + " of " + goods + "): " + bigMisses);
    }

    static String pct(double share) { return String.format(Locale.ROOT, "%.2f%%", 100 * share); }

    /** One policy for both the ordinary-city assertion and its forecast mutation. */
    static boolean ordinaryException(Scope sc,Good g,WorldMarket.SaleEvidence evidence,double actualMove) {
        if(!sc.name.equals("full")||g!=Good.PIG_IRON||evidence==null||!(actualMove>SMALL_MOVE))return false;
        double total=WorldMarket.StaticFill.sum(evidence.tonnes());
        for(int j:evidence.traded().users)if(sc.data.nation(j+1).iso3().equals("CAN"))
            return evidence.tonnes()[j]>.5*total&&evidence.tonnes()[j]/evidence.demand()[j]>SMALL_MOVE;
        return false;
    }

    static WorldMarket.SaleEvidence withDeliveries(WorldMarket.SaleEvidence e,double[] q) {
        return new WorldMarket.SaleEvidence(e.traded(),e.growth(),e.supplyGrowth(),e.lambda(),q,e.phat(),e.maker(),
                e.januaryMaker(),e.numericalZero(),e.buyer(),e.supplier(),e.demand(),e.next(),e.residual(),e.tail());
    }

    /** Real Canadian concentration and local exposure must license the named exception. */
    static void ordinaryExceptionEvidence(Scope sc) {
        WorldMarket m=sc.market(Nations.Path.HISTORICAL,Nations.DEFAULT_SEED);m.solveYear(WorldMarket.REFERENCE_YEAR);
        int gi=m.indexOf(Good.PIG_IRON),can=sc.base.referenceHost()-1;
        double x=ORDINARY_SHARE*m.worldUse(gi),zero=m.model(gi,0,0)[0];
        WorldMarket.SaleEvidence e=m.saleEvidence(gi,x);WorldMarket.Resolved r=m.resolve(gi,x);
        double actualMove=(zero-Math.max(0,r.realised()))/r.price();
        double total=WorldMarket.StaticFill.sum(e.tonnes()),canShare=e.tonnes()[can]/total,local=e.tonnes()[can]/e.demand()[can];
        out.printf(Locale.ROOT,"ordinary evidence CAN %.17g / total %.17g (%.12f%%), local %.17g (%.12f%%), native move %.12f%%%n",
                e.tonnes()[can],total,100*canShare,e.demand()[can],100*local,100*actualMove);
        assertTrue("named ordinary evidence is actual majority Canadian sales with >1% local exposure",
                m.iso3(can+1).equals("CAN")&&canShare>.5&&local>SMALL_MOVE);
        // Isolate evidence eligibility, without requiring any native or forecast miss to persist.
        double qualifyingMove=Math.nextUp(SMALL_MOVE);
        assertTrue("actual concentrated, locally large Canadian evidence permits the named policy",
                ordinaryException(sc,Good.PIG_IRON,e,qualifyingMove));
        double[] spread=e.tonnes().clone();int other=can==0?1:0;spread[other]=2*total;
        assertTrue("same invoked ordinary policy rejects removed Canadian concentration",
                !ordinaryException(sc,Good.PIG_IRON,withDeliveries(e,spread),qualifyingMove));
        double[] small=e.tonnes().clone();Arrays.fill(small,0);small[can]=.5*SMALL_MOVE*e.demand()[can];
        assertTrue("same invoked ordinary policy rejects a locally small Canadian sale",
                !ordinaryException(sc,Good.PIG_IRON,withDeliveries(e,small),qualifyingMove));
        assertTrue("native movement remains required for the named exception",!ordinaryException(sc,Good.PIG_IRON,e,SMALL_MOVE));
    }

    /** Independent all-maker quotes from the native reference state, retaining January anchoring. */
    static double[] referenceQuotes(Scope sc,WorldMarket m,Good g,WorldMarket.SaleEvidence e,double[] phat) {
        WorldMarket.Traded t=e.traded();WorldMarket.Legs legs=m.legsForCheck();double phi=sc.base.phi(g);
        double[] quotes=new double[t.n];Arrays.fill(quotes,Double.POSITIVE_INFINITY);
        for(int j:t.users)for(int i:t.makers) {
            double maker=Math.max(0,e.januaryMaker()[i]+(t.v[i]*phat[i]-e.numericalZero()[i]));
            quotes[j]=Math.min(quotes[j],maker+phi*legs.fp()[i*t.n+j]);
        }
        return quotes;
    }

    /** The same exact annual and public-monthly current-capacity law checks actual and mutated reference states. */
    static boolean exactCurrentCapacity(WorldMarket.Traded t,double q,double demand) {
        double available=(1-WorldMarket.RESOLVE_FLOOR)*demand;
        return q>=0&&q<=available&&q*t.unitsPerTonne/12<=available*t.unitsPerTonne/12;
    }

    record ReferenceNext(double maximum,double selected,boolean eligible) {
        boolean matches(double marginal) {
            return eligible&&near(selected,maximum,ARITHMETIC)&&near(marginal,maximum,ARITHMETIC);
        }
    }

    /** Fresh quotes compete only on the actual booking's exact monthly NEXT domain; tied buyers are interchangeable. */
    static ReferenceNext referenceNext(WorldMarket.Curve curve,WorldMarket.SaleEvidence booked,double[] quotes,double phi,double[] freight,int selected) {
        double maximum=Double.NEGATIVE_INFINITY,chosen=Double.NaN;boolean eligible=false;
        for(WorldMarket.Curve.Sink sink:curve.sinks()) {
            int j=sink.buyer()-1;double available=(1-WorldMarket.RESOLVE_FLOOR)*booked.demand()[j];
            if(booked.tonnes()[j]*booked.traded().unitsPerTonne/12<available*booked.traded().unitsPerTonne/12) {
                double bid=quotes[j]-phi*freight[j];if(bid>maximum)maximum=bid;
                if(j==selected){eligible=true;chosen=bid;}
            }
        }
        return new ReferenceNext(maximum,chosen,eligible);
    }

    /** The former single-buyer/multi-buyer switch must keep one current native-bid policy. */
    static void copperNativePair(Scope sc) {
        WorldMarket m=sc.market(Nations.Path.RANDOM,BASE_SEED);
        for(int year=2000;year<=2006;year++)m.solveYear(year);
        Good g=Good.COPPER;int gi=m.indexOf(g);WorldMarket.Legs legs=m.legsForCheck();double phi=sc.base.phi(g),previous=Double.POSITIVE_INFINITY;
        assertTrue("native copper pair is Random 11 Halifax 2006 without a berth",BASE_SEED==11&&m.solvedYear()==2006&&!legs.berth());
        for(double share:new double[]{.001,.01}) {
            double x=share*m.worldUse(gi);WorldMarket.SaleEvidence e=m.saleEvidence(gi,x);WorldMarket.Traded t=e.traded();
            WorldMarket.Resolved r=m.resolve(gi,x);double[] raw=rawPhysical(sc,e);boolean kkt=e.next()>=0,caps=true;
            for(WorldMarket.Curve.Sink sink:m.curve(g).sinks()) {
                int j=sink.buyer()-1;double q=e.tonnes()[j],cap=(1-WorldMarket.RESOLVE_FLOOR)*e.demand()[j];
                caps&=q>=0&&q<=cap&&q*t.unitsPerTonne/12<=cap*t.unitsPerTonne/12;
                if(e.next()>=0){boolean above=WorldMarket.sameNativeBid(e.buyer()[j],phi*legs.fc()[j],e.buyer()[e.next()],phi*legs.fc()[e.next()]);
                    boolean below=WorldMarket.sameNativeBid(e.buyer()[e.next()],phi*legs.fc()[e.next()],e.buyer()[j],phi*legs.fc()[j]);
                    kkt&=q==0?below:!WorldMarket.hasRoom(q,cap,t.unitsPerTonne)?above:above&&below;}
            }
            double floor=m.model(gi,x,0)[0];
            assertTrue("copper switch pair preserves full mass, exact current caps and native bid KKT @"+share,
                    Math.abs(WorldMarket.StaticFill.accurateSum(e.tonnes())/x-1)<=WorldMarket.SALE_MASS_TOL&&caps&&kkt);
            assertTrue("copper switch pair passes independent raw physical balance @"+share,
                    raw[0]<=WorldMarket.RESOLVE_TOL&&raw[1]<=ARITHMETIC&&raw[2]<=WorldMarket.RESOLVE_TOL);
            assertTrue("copper switch pair retains the original delivered-average accuracy bar @"+share,
                    Math.abs(floor-Math.max(0,r.realised()))<=STEP_TOL*r.price());
            assertTrue("copper switch pair has no upward floor jump @"+share,floor<=previous);previous=floor;
            assertTrue("copper reference independently selects the same native quantities @"+share,same(e.tonnes(),r.tonnes()));
        }
    }

    /** Actual production cap-bound buyer, plus an independently reconstructed delivered-average oracle. */
    static void cappedBuyerAndReference(Scope sc) {
        WorldMarket m=sc.market(Nations.Path.RANDOM,BASE_SEED);
        for(int year=Nations.FIRST_YEAR;year<=2013;year++)m.solveYear(year);
        Good g=Good.THERMAL_COAL;int gi=m.indexOf(g),can=sc.base.referenceHost()-1;
        WorldMarket.Legs legs=m.legsForCheck();double phi=sc.base.phi(g);
        assertTrue("cap fixture is Random 11 Halifax without a berth",m.iso3(can+1).equals("CAN")&&!legs.berth());
        for(double share:new double[]{.001,.01}) {
            double x=share*m.worldUse(gi);WorldMarket.SaleEvidence e=m.saleEvidence(gi,x);WorldMarket.Traded t=e.traded();
            double best=Double.NEGATIVE_INFINITY,any=Double.NEGATIVE_INFINITY;int buyer=-1,top=-1;
            for(WorldMarket.Curve.Sink sink:m.curve(g).sinks()) {
                int j=sink.buyer()-1;double net=e.buyer()[j]-phi*legs.fc()[j];
                if(net>any){any=net;top=j;}
                double cap=(1-WorldMarket.RESOLVE_FLOOR)*e.demand()[j];
                if(e.tonnes()[j]*t.unitsPerTonne/12<cap*t.unitsPerTonne/12&&net>best){best=net;buyer=j;}
            }
            double cap=(1-WorldMarket.RESOLVE_FLOOR)*e.demand()[can];
            out.printf(Locale.ROOT,"cap %.4gQ CAN q %.17g available %.17g D %.17g top %s %.17g feasible %s %.17g actual %s model %.17g%n",
                    share,e.tonnes()[can],cap,e.demand()[can],m.iso3(top+1),any,m.iso3(buyer+1),best,m.iso3(e.next()+1),m.model(gi,x,0)[0]);
            assertTrue("actual thermal request exactly caps Canada and has a lower finite feasible buyer @"+share,
                    same(e.tonnes()[can],cap)&&top==can&&buyer>=0&&buyer!=can&&Double.isFinite(best)&&best<any);
            assertTrue("production NEXT and monthly floor exclude the actually capped best bidder @"+share,
                    referenceNext(m.curve(g),e,e.buyer(),phi,legs.fc(),e.next()).matches(best)
                    &&near(m.model(gi,x,0)[0],Math.max(0,best),ARITHMETIC));
            for(double q:new double[]{Math.nextDown(cap),cap,Math.nextUp(cap)})
                assertTrue("actual NEXT eligibility uses the exact public monthly comparison @"+share+" / "+q,
                        WorldMarket.hasRoom(q,cap,t.unitsPerTonne)==(q*t.unitsPerTonne/12<cap*t.unitsPerTonne/12));
            WorldMarket.Resolved r=m.resolve(gi,x);double[] quotes=referenceQuotes(sc,m,g,e,r.phat());
            ReferenceNext next=referenceNext(m.curve(g),e,quotes,phi,legs.fc(),r.nextBuyer());
            assertTrue("independent reference exposes its eligible booked-domain maximum separately @"+share,next.matches(r.marginal()));
            double canadianBid=quotes[can]-phi*legs.fc()[can];
            assertTrue("fresh reference keeps the capped Canadian bid above every eligible buyer @"+share,
                    canadianBid>next.maximum()&&!near(canadianBid,next.maximum(),ARITHMETIC));
            assertTrue("the invoked reference NEXT law rejects reopening the actually capped Canadian buyer @"+share,
                    !referenceNext(m.curve(g),e,quotes,phi,legs.fc(),can).matches(canadianBid));
            double[] referenceQ=r.tonnes(),referenceDemand=r.demand();boolean referenceCaps=true;
            for(int j:t.users)referenceCaps&=exactCurrentCapacity(t,referenceQ[j],referenceDemand[j]);
            assertTrue("independent reference retains the actual booked deliveries @"+share,same(e.tonnes(),referenceQ));
            assertTrue("independent reference passes the invoked exact current-capacity law @"+share,referenceCaps);
            double[] doubled=r.phat();for(int i:t.makers)doubled[i]*=2;
            double[] doubledDemand=receivedTonnes(sc.data,t,doubled,e.growth());
            // This deliberately nonphysical price state tests the capacity certificate, not the solver's repair path.
            assertTrue("the invoked current-capacity law rejects booked Canadian tonnes at doubled reference hats @"+share,
                    Double.isFinite(doubledDemand[can])&&doubledDemand[can]>0
                    &&!exactCurrentCapacity(t,e.tonnes()[can],doubledDemand[can]));
            double num=0,den=0,gross=0;int destinations=0;
            for(int j:t.users)if(e.tonnes()[j]>0){num+=e.tonnes()[j]*(quotes[j]-phi*legs.fc()[j]);
                gross+=e.tonnes()[j]*m.saleEvidence(gi,0).buyer()[j];den+=e.tonnes()[j];destinations++;}
            double expected=num/den,expectedGross=gross/den;
            out.printf(Locale.ROOT,"oracle %.4gQ destinations %d average %.17g realised %.17g January gross %.17g reported %.17g step %.17g error %.12f%%%n",
                    share,destinations,expected,r.realised(),expectedGross,r.price(),r.step(),100*Math.abs(r.step()-Math.max(0,expected))/expectedGross);
            assertTrue("native oracle fixture delivers to multiple destinations @"+share,destinations>1);
            assertTrue("Resolved.realised retains independently weighted delivered netback @"+share,near(r.realised(),expected,ARITHMETIC));
            assertTrue("original January delivered gross-price denominator is retained @"+share,near(r.price(),expectedGross,ARITHMETIC));
        }
    }

    record CarveTerms(double[] a, double[] phi, double[] h, double[] before, double[] removed, double[] received) { }

    /** Reconstruct the carved demand terms directly from the file's bilateral money and each seller's tonnes. */
    static CarveTerms carveTerms(WorldData data, WorldMarket.Traded t, double[] ph, double[] growth, double[] tonnes) {
        int n = t.n; double[] a = new double[n], phi = new double[n], h = new double[n], before = new double[n], removed = new double[n], received = new double[n];
        for (int i : t.makers) a[i] = Math.pow(ph[i], -t.eps);
        WorldData.Flows flows = data.trade(t.number);
        for (int q = 0; q < flows.pairs(); q++) {
            int i = flows.seller[q] - 1, j = flows.buyer[q] - 1;
            if (i < 0 || i >= n || j < 0 || j >= n || !(flows.flow[q] > 0)) continue;
            phi[j] += flows.flow[q] / t.use[j] * a[i];
            received[j] += flows.flow[q] * a[i] * 1000 / (t.v[i] * ph[i]);
        }
        for (int j : t.users) {
            before[j] = growth[j] * Math.pow(phi[j], -(t.eps + 1 - WorldMarket.DEMAND_ELASTICITY) / t.eps);
            removed[j] = tonnes[j] / received[j];
            h[j] = Math.max(before[j] - removed[j], WorldMarket.RESOLVE_FLOOR * before[j]);
        }
        return new CarveTerms(a, phi, h, before, removed, received);
    }

    static double carvedResidual(WorldData data, WorldMarket.Traded t, int maker, double[] ph, double[] growth, double[] tonnes) {
        CarveTerms terms = carveTerms(data, t, ph, growth, tonnes);
        WorldData.Flows flows = data.trade(t.number); double sales = 0;
        for (int q = 0; q < flows.pairs(); q++) if (flows.seller[q] == maker + 1)
            sales += flows.flow[q] * terms.h[flows.buyer[q] - 1];
        return Math.log(sales) - (t.eps + 1 + WorldMarket.SUPPLY_ELASTICITY) * Math.log(ph[maker]);
    }

    /** Centre differences of actual clearing residuals test an interior carve, depletion, and the active spending floor. */
    static void physicalCarveDerivatives(Scope sc, WorldMarket m) {
        Tally derivative = new Tally(), omission = new Tally();
        int maker = sc.data.numberOf("CAN") - 1;
        for (Good g : new Good[]{Good.PIG_IRON, Good.MET_COKE}) {
            int gi = m.indexOf(g); if (gi < 0 || maker < 0) continue;
            WorldMarket.Traded t = sc.base.traded[gi]; double[] ph = m.phat(gi), growth = m.gHat(), tonnes = new double[t.n];
            CarveTerms base = carveTerms(sc.data, t, ph, growth, tonnes);
            for (double exposure : new double[]{.25, .99, 1.5}) {
                tonnes[maker] = exposure * base.before[maker] * base.received[maker];
                CarveTerms terms = carveTerms(sc.data, t, ph, growth, tonnes);
                double actual = WorldMarket.physicalDiagonal(t, maker, ph, terms.a, terms.phi, terms.h, terms.before, terms.removed, terms.received);
                double delta = 1e-7; double[] plus = ph.clone(), minus = ph.clone();
                plus[maker] *= Math.exp(delta); minus[maker] *= Math.exp(-delta);
                double finite = (carvedResidual(sc.data, t, maker, plus, growth, tonnes) - carvedResidual(sc.data, t, maker, minus, growth, tonnes)) / (2 * delta);
                derivative.see(Math.abs(actual - finite) <= 1e-5 * Math.max(1, Math.abs(finite)),
                        () -> g + " at " + exposure + ": analytic " + actual + ", independent centred difference " + finite);
                if (exposure < 1) {
                    double mutant = WorldMarket.physicalDiagonal(t, maker, ph, terms.a, terms.phi, terms.h, terms.before, new double[t.n], terms.received);
                    omission.see(Math.abs(mutant - finite) > 1e-3 * Math.max(1, Math.abs(finite)),
                            () -> g + " at " + exposure + ": omitted removal derivative " + mutant + " passed " + finite);
                }
            }
        }
        assertTrue("physical-carve derivative coverage includes both goods and all three exposure/floor cases", derivative.n == 6 && omission.n == 4);
        tally("physical-carve log-price derivatives match independent residual differences, including the active floor", derivative);
        tally("omitting the physical removal derivative fails the independent interior/depletion differences", omission);
    }


    /* =====================================================================
       5. THE MONTH'S STEP IS NEAR A RE-SOLVE
       ===================================================================== */

    /** The goods the study and the brief name, always printed. */
    static final Good[] NAMED = {Good.LUMBER, Good.IRON, Good.CRUDE, Good.GRAINS, Good.MACHINERY, Good.CARS};

    static void theStep(Scope sc) {
        out.println("--- the month's step against a re-solve with the city's tonnes in, in shares of the price (" + sc.name + ") ---");
        WorldMarket m = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        m.solveYear(WorldMarket.REFERENCE_YEAR);
        if(sc.base.costChain&&sc.name.equals("full"))nativeRouting(sc,m);
        if(sc.base.costChain)physicalCarveDerivatives(sc,m);
        for (double share : STEPS) {

            Tally within = new Tally();
            List<double[]> offs = new ArrayList<>();
            List<String> misses = new ArrayList<>();
            Map<Good, double[]> named = new java.util.LinkedHashMap<>();
            int goods = 0, overflow = 0;
            for (Good g : sc.base.goods()) {
                if (!g.exportable() || !(sc.base.sigma(g) > 0)) continue;
                int gi = m.indexOf(g);
                double x = share * m.worldUse(gi);
                WorldMarket.Resolved r;
                try { r=m.resolve(gi,x); }
                catch(IllegalStateException failure) {
                    if(share<=WorldMarket.SALE_REACH)throw failure;
                    out.println("  native diagnostic unavailable: "+g+" at original "+pct(share)+" request "+x+"t: "+failure.getMessage());
                    continue;
                }
                // the step is the band's floor, which is never below 0: what the re-solve says the city nets is compared as the same floor
                double realised = Math.max(0, r.realised());
                double off = (r.step() - realised) / r.price(), offNet = realised > 0 ? r.step() / realised - 1 : r.step() > 0 ? 1 : 0;
                goods++;
                if (x > m.capacities(gi)[0]) overflow++;
                boolean ok = Math.abs(off) <= STEP_TOL;
                within.see(ok, () -> g + ": step " + r.step() + ", re-solved " + r.realised() + ", price " + r.price());
                offs.add(new double[] { Math.abs(off), Math.abs(offNet) });
                if (!ok) misses.add(String.format(Locale.ROOT, "%s %.2f against %.2f of %.0f (%+.1f%% of the price, %+.1f%% of the netback)", g, r.step(), r.realised(), r.price(), 100 * off, 100 * offNet));
                named.put(g, new double[] { r.step(), r.realised(), r.price(), off, offNet, r.served(), r.passes(), m.sellers(gi, x)[0][3] });
            }
            offs.sort((x, y) -> Double.compare(x[0], y[0]));
            List<double[]> byNet = new ArrayList<>(offs);
            byNet.sort((x, y) -> Double.compare(x[1], y[1]));
            String volume = String.format(Locale.ROOT, "%.1f%%", 100 * share);
            double median = offs.get(offs.size() / 2)[0], worst = offs.get(offs.size() - 1)[0];
            String summary = "median off " + pct(median) + ", worst " + pct(worst) + " of the price; as shares of the netback: median " + pct(byNet.get(byNet.size() / 2)[1]) + ", worst "
                    + pct(byNet.get(byNet.size() - 1)[1]) + "; the sale is more than all the sinks can take for " + overflow + " of " + goods + " goods";
            if (share == STEPS[0]) {
                tally("a city selling " + volume + " of a good's world use: the step is within " + pct(STEP_TOL) + " of the price of the re-solve, every exportable good (" + summary + ")", within);
            } else if (share == STEPS[1]) {
                assertTrue("a city selling " + volume + " of a good's world use: the median step is within " + pct(STEP_TOL) + " of the price of the re-solve (" + (goods - within.bad) + " of " + goods + " goods are; " + summary + ")", median <= STEP_TOL);
                for (Good g : ONE_PERCENT) {
                    double[] r = named.get(g);
                    if (r == null) continue;
                    String line = String.format(Locale.ROOT, "%s at %s: step %.3f, re-solved %.3f, off %+.2f%% of the price (%+.2f%% of the netback)", g, volume, r[0], r[1], 100 * r[3], 100 * r[4]);
                    assertTrue(line + ", within " + pct(STEP_TOL), Math.abs(r[3])<=STEP_TOL);
                }
            } else {
                out.println("  the step's reach beyond a giant city's 1% (printed, not asserted): a city selling " + volume + " of a good's world use: " + (goods - within.bad) + " of " + goods
                        + " goods have the step within " + pct(STEP_TOL) + " of the price; " + summary);
            }
            if (share != STEPS[0] && !misses.isEmpty() && share == STEPS[1]) out.println("  not within " + pct(STEP_TOL) + " at " + volume + " (" + misses.size() + " of " + goods + "): " + misses.subList(0, Math.min(misses.size(), 8)) + (misses.size() > 8 ? " ..." : ""));
            if (share == STEPS[0] && !misses.isEmpty()) out.println("  misses at " + volume + ": " + misses);
            for (Good g : NAMED) {
                double[] r = named.get(g);
                if (r == null || g == Good.LUMBER) continue;
                out.printf(Locale.ROOT, "  %-9s %5.1f%% of world use: step %10.3f, re-solved %10.3f, off %+6.2f%% of the price %+7.2f%% of the netback, %d sinks, %d sweeps%n", g, 100 * share, r[0], r[1], 100 * r[3], 100 * r[4], (int) r[5], (int) r[6]);
            }
        }
        lumber(sc, m);
        if(sc.base.costChain)boundedForecast(sc,m);
    }

    /** The original pig-iron request exposes routing against a stale January surrogate. */
    static void nativeRouting(Scope sc,WorldMarket m) {
        double roundoff=WorldMarket.bidRoundoff(4,1,4,1),outside=4+Math.nextUp(roundoff);
        assertTrue("native bill arithmetic certificate accepts an exact tie and one rounding ULP",
                WorldMarket.sameNativeBid(4,1,4,1)&&WorldMarket.sameNativeBid(4,1,Math.nextUp(4d),1));
        assertTrue("native bill arithmetic certificate rejects a gap beyond nextUp of its bound",
                outside-4>Math.nextUp(WorldMarket.bidRoundoff(4,1,outside,1))
                &&!WorldMarket.sameNativeBid(4,1,outside,1));
        assertTrue("native bill arithmetic certificate rejects a genuinely inferior bid and nonfinite bills",
                !WorldMarket.sameNativeBid(4,1,5,1)
                &&!WorldMarket.sameNativeBid(4,1,Double.POSITIVE_INFINITY,1)
                &&!WorldMarket.sameNativeBid(4,1,Double.NaN,1));
        Good g=Good.PIG_IRON;int gi=m.indexOf(g);double x=.001*m.worldUse(gi);
        WorldMarket.SaleEvidence e=m.saleEvidence(gi,x);WorldMarket.Traded t=e.traded();
        double[] quotes=referenceQuotes(sc,m,g,e,e.phat()),fc=m.legsForCheck().fc();
        Tally routing=new Tally();double gap=0;int served=0;
        for(int j:t.users)if(e.tonnes()[j]>0) {
            served++;double bid=quotes[j]-sc.base.phi(g)*fc[j];
            for(WorldMarket.Curve.Sink sink:m.curve(g).sinks()) {
                int better=sink.buyer()-1;double cap=(1-WorldMarket.RESOLVE_FLOOR)*e.demand()[better];
                double moved=e.tonnes()[better]+e.tonnes()[j];
                if(better==j||moved>cap||moved*t.unitsPerTonne/12>cap*t.unitsPerTonne/12)continue;
                double best=quotes[better]-sc.base.phi(g)*fc[better];gap=Math.max(gap,best-bid);
                routing.see(WorldMarket.sameNativeBid(quotes[j],sc.base.phi(g)*fc[j],quotes[better],sc.base.phi(g)*fc[better]),
                        ()->"positive exports to "+m.iso3(j+1)+" at "+bid+" while "+m.iso3(better+1)+" offers "+best+" and has room for those tonnes");
            }
        }
        assertTrue("native routing fixture delivers the original full .001Q request",served>0&&near(WorldMarket.StaticFill.sum(e.tonnes()),x,ARITHMETIC));
        tally("actual native pig-iron routing never serves an inferior bid when a better eligible buyer has room (worst gap "+gap+")",routing);
    }


    /** Sales and supply reconstructed from the source file, without the native Work residual or its compressed arrays. */
    static double[] rawPhysical(Scope sc,WorldMarket.SaleEvidence e) {
        return rawPhysical(sc,e.traded(),e.phat(),e.growth(),e.supplyGrowth(),e.lambda(),e.tonnes());
    }
    static double[] rawPhysical(Scope sc,WorldMarket.Traded t,double[] ph,double[] growth,double[] supplyGrowth,double lambda,double[] q) {
        WorldData.Flows f=sc.data.trade(t.number);
        CarveTerms h=carveTerms(sc.data,t,ph,growth,q);
        double[] sales=new double[t.n],foreign=new double[t.n];double buyers=0;
        for(int k=0;k<f.pairs();k++) {
            int i=f.seller[k]-1,j=f.buyer[k]-1;
            double tonnes=f.flow[k]*Math.pow(ph[i],-t.eps)*1000/(t.v[i]*ph[i])*h.h()[j];
            sales[i]+=tonnes;foreign[j]+=tonnes;buyers+=tonnes;
        }
        double worst=0,sold=0;
        for(int i:t.makers) {
            double supply=t.make[i]*(supplyGrowth==null?growth[i]:supplyGrowth[i])*lambda*1000/t.v[i]*Math.pow(ph[i],WorldMarket.SUPPLY_ELASTICITY);
            worst=Math.max(worst,Math.abs(sales[i]/supply-1));sold+=sales[i];
        }
        double[] actual=receivedTonnes(sc.data,t,ph,growth);double country=0;
        for(int j:t.users)country=Math.max(country,Math.abs((foreign[j]+q[j])/actual[j]-1));
        return new double[]{worst,Math.abs(sold-buyers)/Math.max(1,sold),country};
    }

    /** The clipped spending floor once let a maker-converged reference oversell 22 countries. */
    static void physicalReference(Scope sc) {
        if(!sc.name.equals("full")||!sc.base.costChain)return;
        WorldMarket m=sc.market(Nations.Path.RANDOM,9);
        for(int year=2000;year<=2200;year++)m.solveYear(year);
        int gi=m.indexOf(Good.THERMAL_COAL);double x=WorldMarket.SALE_REACH*m.worldUse(gi);
        WorldMarket.SaleEvidence e=m.saleEvidence(gi,x);
        try {
            WorldMarket.Resolved r=m.resolve(gi,x);double[] ph=r.phat();
            double[] referenceQ=r.tonnes(),actual=r.demand();
            double[] raw=rawPhysical(sc,e.traded(),ph,e.growth(),e.supplyGrowth(),e.lambda(),referenceQ);
            boolean caps=true;
            for(int j:e.traded().users){double available=(1-WorldMarket.RESOLVE_FLOOR)*actual[j];caps&=referenceQ[j]>=0&&referenceQ[j]<=available
                    &&referenceQ[j]*e.traded().unitsPerTonne/12<=available*e.traded().unitsPerTonne/12;}
            assertTrue("Random 9 annual 2200 thermal reference satisfies independent source maker/country/current-demand laws",
                    raw[0]<=WorldMarket.RESOLVE_TOL&&raw[1]<=ARITHMETIC&&raw[2]<=WorldMarket.RESOLVE_TOL&&caps);
            double saved=ph[0];ph[0]=Double.NaN;
            assertTrue("reference native prices are defensive snapshots",r.phat()[0]==saved);
        } catch(IllegalStateException unavailable) {
            assertTrue("Random 9 annual 2200 thermal reference rejects only a specifically unavailable physical state",
                    unavailable.getMessage()!=null&&unavailable.getMessage().startsWith("physical reference unavailable:"));
        }
    }

    static void compensatedMass(Scope sc) {
        double[] quantities = new double[sc.data.nationCount()];
        quantities[0] = 1;
        Arrays.fill(quantities, 1, quantities.length, Math.ulp(quantities[0]) / 4);
        BigDecimal exact = BigDecimal.ZERO;
        for (double quantity : quantities) exact = exact.add(new BigDecimal(quantity));
        assertTrue("full-request mass measurement retains the small positive country quantities",
                same(WorldMarket.StaticFill.accurateSum(quantities), exact.doubleValue()));
    }

    /** An absolute-price, exact-input solve independently checks the two-word affine origin. */
    static void preciseSaleArithmetic() {
        WorldMarket.StaticFill events=new WorldMarket.StaticFill(new double[]{10,8},new double[]{1,1},new double[]{1,2},2);
        for(double x:new double[]{0,.5,1,1.5,3}) {
            WorldMarket.StaticFill.Precise p=events.precise(x);double[] coarse=events.at(x);
            assertTrue("precise fill retains complete mass/caps at the no-interior and adjacent linear events @"+x,
                    Arrays.equals(p.quantities(),coarse)&&p.level()==events.level(x));
        }
        double top=80.62984396119265,net=44.1005938525285,mu=164494782536.5312;
        double x=2579686965.94922,oldQ=211109620.67995822,cap=211109642.75222826;
        WorldMarket.StaticFill french=new WorldMarket.StaticFill(new double[]{top,net},new double[]{1e12,mu},new double[]{x-oldQ,cap},2);
        WorldMarket.StaticFill.Precise p=french.precise(x);
        MathContext exact=new MathContext(100);
        BigDecimal level=new BigDecimal(x-oldQ).add(new BigDecimal(mu).multiply(new BigDecimal(net)))
                .subtract(new BigDecimal(x)).divide(new BigDecimal(mu),exact);
        double expected=new BigDecimal(mu).multiply(new BigDecimal(net).subtract(level)).doubleValue();
        assertTrue("captured France affine orders match an independent 100-digit absolute-price solve",
                Math.abs(p.orders()[1]-expected)<=8*Math.ulp(expected)&&p.quantities()[1]==p.orders()[1]);
        assertTrue("captured France precise fill keeps the complete request and exact physical caps",
                Math.abs(WorldMarket.StaticFill.sum(p.quantities())/x-1)<=WorldMarket.SALE_MASS_TOL
                &&p.quantities()[0]==x-oldQ&&p.quantities()[1]<=cap&&Math.abs(p.quantities()[1]-oldQ)<=8*Math.ulp(x));
        double B=3.8622435596924483,R=54659901.84184369;
        double hq=Math.max(B-p.quantities()[1]/R,WorldMarket.RESOLVE_FLOOR*B);
        double hp=Math.max(B-p.orders()[1]/R,WorldMarket.RESOLVE_FLOOR*B);
        assertTrue("captured France actual and potential orders replay the native spending floor",Math.abs(hq-hp)/hq<=WorldMarket.RESOLVE_TOL);
        double rounded=mu*Math.max(0,(top-p.level())-(top-net));
        double mutant=Math.max(B-rounded/R,WorldMarket.RESOLVE_FLOOR*B);
        assertTrue("discarding the affine low word fails the original native spending replay law",Math.abs(hq-mutant)/hq>WorldMarket.RESOLVE_TOL);
    }

    static void staticSaleEvents() {
        WorldMarket.StaticFill flat=new WorldMarket.StaticFill(new double[]{100,100,90},new double[]{Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,1},new double[]{2,3,10},3);
        double below=Math.nextDown(5d),above=Math.nextUp(5d);
        double[] lo=flat.at(below),at=flat.at(5),hi=flat.at(above);
        assertTrue("true-flat fill conserves the event and both adjacent representable requests",WorldMarket.StaticFill.sum(lo)==below&&WorldMarket.StaticFill.sum(at)==5&&WorldMarket.StaticFill.sum(hi)==above);
        assertTrue("true-flat ties split proportionally and exact caps bind at their event",near(lo[0]/lo[1],2d/3,ARITHMETIC)&&lo[0]<2&&lo[1]<3&&at[0]==2&&at[1]==3&&hi[0]==2&&hi[1]==3&&hi[2]>0);
        assertTrue("flat exact-cap level selects the next unserved sink, retaining the left limit below the cap",flat.level(below)==100&&flat.level(5)==90&&flat.level(above)==90);
        WorldMarket.Curve publicCurve=WorldMarket.saleCurveForCheck(new double[]{100,90},new double[]{Double.POSITIVE_INFINITY,1},new double[]{1.1,2.3},7);
        double publicCap=publicCurve.sinks().get(0).capUnits();double[] publicLo=publicCurve.buyersAt(Math.nextDown(publicCap)),publicAt=publicCurve.buyersAt(publicCap),publicHi=publicCurve.buyersAt(Math.nextUp(publicCap));
        assertTrue("actual public Curve uses the native canonical monthly cap conversion",publicCap==1.1*7/12);
        assertTrue("public Curve nextDown/exact/nextUp cap requests conserve and select the next unserved buyer",publicLo[0]<publicCap&&publicAt[0]==publicCap&&publicHi[0]==publicCap&&publicAt[1]==0&&publicHi[1]>0
                &&WorldMarket.StaticFill.sum(publicLo)==Math.nextDown(publicCap)&&WorldMarket.StaticFill.sum(publicAt)==publicCap&&WorldMarket.StaticFill.sum(publicHi)==Math.nextUp(publicCap));
        WorldMarket.StaticFill gap=new WorldMarket.StaticFill(new double[]{10,5},new double[]{1,1},new double[]{2,10},2);
        assertTrue("linear capacity gap selects the right-hand next buyer at the exact cap",gap.level(Math.nextDown(2d))==8&&gap.level(2)==5&&gap.level(Math.nextUp(2d))==5&&Math.max(0,gap.level(2)-2)==3);
        WorldMarket.StaticFill linear=new WorldMarket.StaticFill(new double[]{100,99},new double[]{1,2},new double[]{2,10},2);
        double capEvent=4;double[] l=linear.at(Math.nextDown(capEvent)),a=linear.at(capEvent),r=linear.at(Math.nextUp(capEvent));
        assertTrue("linear cap is exact at the event and remains capped on its right",l[0]<2&&a[0]==2&&r[0]==2&&r[1]>a[1]);
        assertTrue("static exhaustion retains the final event and has no level past real capacity",linear.level(linear.capacity())==94&&linear.level(Math.nextUp(linear.capacity()))==Double.NEGATIVE_INFINITY);
        preciseSaleArithmetic();
    }

    /** The actual production core, its package-private mutation factories and independent raw physical balance. */
    static void boundedForecast(Scope sc,WorldMarket m) {
        Tally decomposition=new Tally(),anchors=new Tally(),physical=new Tally(),reference=new Tally(),average=new Tally(),tail=new Tally(),quantity=new Tally(),next=new Tally(),imports=new Tally();
        Tally referencePhysical=new Tally(),referenceCaps=new Tally(),referenceNext=new Tally();
        int removed=0,straight=0,scaled=0,fixedRejected=0;double maxPhysical=0,maxMass=0;
        WorldMarket.Legs legs=m.legsForCheck();
        for(Good g:sc.base.goods())if(g.exportable()&&sc.base.sigma(g)>0) {
            int gi=m.indexOf(g);double use=m.worldUse(gi),reach=WorldMarket.SALE_REACH*use;
            WorldMarket.Curve curve=m.curve(g);WorldMarket.SaleEvidence zero=m.saleEvidence(gi,0);
            anchors.see(same(zero.maker(),zero.januaryMaker())&&same(curve.floorAt(0,0),m.band(g,0,0)[0]),()->g+": zero lost the January maker or floor anchor");
            double cap=0;for(WorldMarket.Curve.Sink sink:curve.sinks())cap+=sink.capUnits();
            quantity.see(near(cap,curve.saleCapacityUnits(),ARITHMETIC)&&near(WorldMarket.StaticFill.sum(zero.demand()),use,ARITHMETIC),()->g+": demand and physical cap domains differ");
            for(double share:new double[]{.0001,.001,WorldMarket.SALE_REACH}) {
                double x=share*use;WorldMarket.SaleEvidence e=m.saleEvidence(gi,x);double[] raw=rawPhysical(sc,e);
                maxPhysical=Math.max(maxPhysical,raw[0]);maxMass=Math.max(maxMass,raw[1]);
                physical.see(raw[0]<=WorldMarket.RESOLVE_TOL&&raw[1]<=ARITHMETIC&&raw[2]<=WorldMarket.RESOLVE_TOL,()->g+"@"+share+": independent source physical balance "+raw[0]+"; mass "+raw[1]+"; country "+raw[2]);
                double requested=x,delivered=WorldMarket.StaticFill.sum(e.tonnes());
                quantity.see(Math.abs(delivered-requested)<=ARITHMETIC*requested,()->g+"@"+share+": delivered "+delivered+" of full request "+requested);
                for(int j:e.traded().users) {
                    int nation=j;double available=(1-WorldMarket.RESOLVE_FLOOR)*e.demand()[j];
                    quantity.see(e.tonnes()[j]>=0&&e.tonnes()[j]<=available
                            &&e.tonnes()[j]*e.traded().unitsPerTonne/12<=available*e.traded().unitsPerTonne/12,
                            ()->g+"@"+share+": current physical capacity exceeded at "+m.iso3(nation+1));
                }
                double best=Double.NEGATIVE_INFINITY;int buyer=-1;
                for(WorldMarket.Curve.Sink sink:curve.sinks()) {
                    int j=sink.buyer()-1;double cheapest=Double.POSITIVE_INFINITY;
                    for(int i:e.traded().makers)cheapest=Math.min(cheapest,e.maker()[i]+sc.base.phi(g)*legs.fp()[i*e.traded().n+j]);
                    double net=cheapest-sc.base.phi(g)*legs.fc()[j];
                    double available=(1-WorldMarket.RESOLVE_FLOOR)*e.demand()[j];
                    if(e.tonnes()[j]*e.traded().unitsPerTonne/12<available*e.traded().unitsPerTonne/12&&net>best){best=net;buyer=j;}
                }
                double expected=best;int actualBuyer=e.next(),expectedBuyer=buyer;
                double chosen=actualBuyer<0?Double.NaN:e.buyer()[actualBuyer]-sc.base.phi(g)*legs.fc()[actualBuyer];
                next.see(actualBuyer>=0&&Math.abs(chosen-best)<=ARITHMETIC*Math.max(1,Math.abs(best))
                        &&Math.abs(m.model(gi,x,0)[0]-Math.max(0,best))<=ARITHMETIC*Math.max(1,Math.abs(best))
                        &&e.tonnes()[actualBuyer]*e.traded().unitsPerTonne/12<(1-WorldMarket.RESOLVE_FLOOR)*e.demand()[actualBuyer]*e.traded().unitsPerTonne/12,
                        ()->g+"@"+share+": NEXT "+actualBuyer+" vs "+expectedBuyer+" / "+expected+"; model "+m.model(gi,x,0)[0]
                                +"; actual bid "+chosen);
                WorldMarket.Resolved fresh=m.resolve(gi,x);
                double[] referenceQ=fresh.tonnes(),referenceDemand=fresh.demand(),referencePh=fresh.phat();
                double[] referenceRaw=rawPhysical(sc,e.traded(),referencePh,e.growth(),e.supplyGrowth(),e.lambda(),referenceQ);
                double[] sourceDemand=receivedTonnes(sc.data,e.traded(),referencePh,e.growth());
                referencePhysical.see(referenceRaw[0]<=WorldMarket.RESOLVE_TOL&&referenceRaw[1]<=ARITHMETIC&&referenceRaw[2]<=WorldMarket.RESOLVE_TOL,
                        ()->g+"@"+share+": independent reference source physical balance "+Arrays.toString(referenceRaw));
                referenceCaps.see(Math.abs(WorldMarket.StaticFill.accurateSum(referenceQ)/x-1)<=WorldMarket.SALE_MASS_TOL,
                        ()->g+"@"+share+": independent reference full mass");
                for(int j:e.traded().users){
                    int nation=j;
                    referencePhysical.see(near(referenceDemand[j],sourceDemand[j],ARITHMETIC),
                            ()->g+"@"+share+": independent reference demand differs from raw-file receipts at "+m.iso3(nation+1));
                    referenceCaps.see(exactCurrentCapacity(e.traded(),referenceQ[j],referenceDemand[j]),
                            ()->g+"@"+share+": independent reference exact available capacity at "+m.iso3(nation+1));
                }
                double[] quotes=referenceQuotes(sc,m,g,e,referencePh);
                ReferenceNext referenceChoice=referenceNext(curve,e,quotes,sc.base.phi(g),legs.fc(),fresh.nextBuyer());
                referenceNext.see(referenceChoice.matches(fresh.marginal()),
                        ()->g+"@"+share+": independent reference NEXT "+fresh.nextBuyer()+" bid "+referenceChoice.selected()+" vs maximum "+referenceChoice.maximum());
                reference.see(Math.abs(fresh.step()-Math.max(0,fresh.marginal()))/fresh.price()<=STEP_TOL,()->g+"@"+share+": fresh native marginal mismatch");
                if(share==WorldMarket.SALE_REACH&&fixedQuantityReferenceFails(sc,m,gi,e))fixedRejected++;
                if(share==.001) {
                    average.see(Math.abs(fresh.step()-Math.max(0,fresh.realised()))/fresh.price()<=STEP_TOL,
                            ()->g+"@"+share+": original weighted-average mismatch "+fresh.step()+" vs "+fresh.realised()+" / "+fresh.price());
                    // Mutate the actual forecast only; the independent fixed-booking reference remains unchanged.
                    if(Math.abs(m.forecastForCheck(gi,1).applyAsDouble(x)-Math.max(0,fresh.realised()))/fresh.price()>STEP_TOL)removed++;
                    if(Math.abs(m.forecastForCheck(gi,2).applyAsDouble(x)-Math.max(0,fresh.realised()))/fresh.price()>STEP_TOL)straight++;
                }
                if(share==.0001) {
                    double mutated=m.forecastForCheck(gi,3).applyAsDouble(x),base=m.model(gi,0,0)[0];
                    double move=(base-mutated)/fresh.price(),actualMove=(base-Math.max(0,fresh.realised()))/fresh.price();
                    boolean accepted=ordinaryException(sc,g,e,actualMove)
                            ?Math.abs(mutated-Math.max(0,fresh.realised()))/fresh.price()<=SMALL_MOVE:move<SMALL_MOVE;
                    if(!accepted)scaled++;
                }
            }
            double anchor=m.rawSaleForCheck(gi,reach),right=Math.nextUp(reach),point=.1*use;
            double l0=m.saleLevelForCheck(gi,reach),lr=m.saleLevelForCheck(gi,right),lp=m.saleLevelForCheck(gi,point);
            double expected=anchor+(lp-l0)-(point-reach)/curve.worldSlope();
            double raw=m.rawSaleForCheck(gi,point),rightRaw=m.rawSaleForCheck(gi,right);
            tail.see(raw==expected&&rightRaw==anchor+(lr-l0)-(right-reach)/curve.worldSlope()
                    &&Math.abs(rightRaw-anchor)<=ARITHMETIC*Math.max(1,Math.abs(anchor))&&raw<anchor+(lp-l0),()->g+": reach continuity or original world-response tail changed");
            for(double share:new double[]{.1,.5}) {
                double x=share*use,u=units(m,gi,x);double[] q=curve.buyersAt(u);double actual=WorldMarket.StaticFill.sum(q);
                quantity.see(Math.abs(actual-u)<=ARITHMETIC*u&&m.saleEvidence(gi,x).tail(),()->g+"@"+share+": full actual tail quantity lost "+actual+"/"+u);
            }
            double x=.001*use,imp=.002*use;
            for(double share:new double[]{0,.001,.01,.1}) {
                double rawX=share*use,ux=units(m,gi,rawX),um=units(m,gi,imp);
                double rawFloor=m.rawSaleForCheck(gi,12*ux/curve.unitsPerTonne())+12*um/curve.unitsPerTonne()/curve.worldSlope();
                if(rawFloor>0&&Double.isFinite(rawFloor))decomposition.see(Math.abs(curve.netAt(ux)-curve.worldAnswerAt(ux,um)-curve.floorAt(ux,um))<=ARITHMETIC*Math.max(1,Math.abs(curve.floorAt(ux,um))),()->g+"@"+share+": public market adjustment does not reconstruct the actual unclipped band");
            }
            double mixedRight=m.model(gi,right,imp)[0],mixedReach=m.model(gi,reach,imp)[0];
            imports.see(Math.abs(mixedRight-mixedReach)<=ARITHMETIC*Math.max(1,Math.abs(mixedReach)),()->g+": mixed-import reach is discontinuous");
            imports.see(m.model(gi,x,imp)[0]==Math.max(0,m.rawSaleForCheck(gi,x)+imp/curve.worldSlope()),()->g+": original import offset changed");
        }
        tally("zero sale preserves original January maker anchors and the live/Curve body",anchors);
        tally("every native-prefix quote satisfies the independent raw-file physical <=1e-7 guard (max "+maxPhysical+", mass "+maxMass+")",physical);
        tally("fresh native marginal quotes agree under the three-share accuracy bar",reference);
        tally("every independent reference retains the raw-file physical laws",referencePhysical);
        tally("independent reference full mass and exact available capacities hold without cap tolerances",referenceCaps);
        tally("independent reference NEXT uses the booked quantities, exact booked caps and fresh all-maker minima",referenceNext);
        tally("original .001Q weighted-average realised references retain the all-goods accuracy bar",average);
        tally("all-maker minima and all exactly-uncapped buyers determine native NEXT, including unserved users",next);
        tally("the one-percent reach is continuous and its tail keeps the original binding world increment",tail);
        tally("the original full tail requests and the physical cap domain are retained",quantity);
        tally("public January level less market adjustment reconstructs the actual unclipped band",decomposition);
        tally("original imports add only m/W to the export floor",imports);
        out.println("production forecast mutations rejected: no native response "+removed+", old straight step "+straight+", factor12 response "+scaled);
        if(sc.name.equals("full"))assertTrue("original accuracy and ordinary bars reject all three actual production-core mutations against the independent reference",removed>0&&straight>0&&scaled>0);
        out.println("diagnostic: former cold fixed-quantity reference exceeds exact current capacity for "+fixedRejected+" goods");
        staticSaleEvents();
        compensatedMass(sc);
        responseSnapshots(sc,m);
    }

    /** A cold maker-converged fixed delivery is insufficient when its own native capacity moves. */
    static boolean fixedQuantityReferenceFails(Scope sc,WorldMarket m,int gi,WorldMarket.SaleEvidence e){
        WorldMarket.Traded t=e.traded();double[] ph=m.phat(gi),q=e.tonnes(),carve=new double[t.n];
        for(int j:t.users)carve[j]=q[j]/t.d0[j];
        WorldMarket.Work work=new WorldMarket.Work(t.n);
        int passes=WorldMarket.solve(t,e.growth(),e.supplyGrowth(),carve,false,1,WorldMarket.RESOLVE_TOL,ph,new double[]{e.lambda()},0,work);
        if(passes>=WorldMarket.SOLVE_MAX_PASSES||work.worst>WorldMarket.RESOLVE_TOL)return false;
        // Match the canonical receipt arithmetic, rather than let raw-file summation ULPs cause this mutation failure.
        double[] power=new double[t.n];for(int i:t.makers)power[i]=StrictMath.pow(ph[i],-t.eps);
        for(int j:t.users){
            double ces=t.ownPi[j]*power[j];for(int z=t.bStart[j];z<t.bStart[j+1];z++)ces+=t.bPi[z]*power[t.bMaker[z]];
            double before=e.growth()[j]*StrictMath.pow(ces,-(t.eps+1-WorldMarket.DEMAND_ELASTICITY)/t.eps);
            double available=(1-WorldMarket.RESOLVE_FLOOR)*(t.received(j,power,ph,0)*before);
            if(q[j]>available||q[j]*t.unitsPerTonne/12>available*t.unitsPerTonne/12){
                out.printf(Locale.ROOT,"fixed-q mutation rejected: %s %s q %.17g > available %.17g, native residual %.17g%n",t.good,m.iso3(j+1),q[j],available,work.worst);
                return true;
            }
        }
        return false;
    }

    static void responseSnapshots(Scope sc, WorldMarket m) {
        Tally order = new Tally(), frozen = new Tally(), tiny = new Tally();
        for (Good g : sc.base.goods()) if (g.exportable() && sc.base.sigma(g) > 0) {
            WorldMarket.Curve c = m.curve(g); double x = 1e-24 * c.worldUseUnitsMonth(), total = 0;
            for (double q : c.buyersAt(x)) total += q;
            double f = c.floorAt(x, 0), zero = c.floorAt(0, 0), sum = total;
            tiny.see(Double.isFinite(f) && Math.abs(f-zero) <= 1e-10 * Math.max(Double.MIN_NORMAL,Math.abs(zero))
                    && Math.abs(total-x) <= 1e-12*x, () -> g + ": near-zero floor " + f + "/" + zero + " allocated " + sum + "/" + x);
        }
        tally("every exportable good has a finite January price limit and conserves a 1e-24-world sale", tiny);
        for (Good g : new Good[]{Good.PIG_IRON, Good.MET_COKE}) {
            WorldMarket other = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
            assertTrue("comparison snapshot restores the same original January inputs",other.restore(WorldMarket.REFERENCE_YEAR,m.savedPrices(),m.savedScales()));
            int gi = m.indexOf(g); if (gi < 0) continue;
            WorldMarket.Curve a = m.curve(g), b = other.curve(g);
            double x = units(m, gi, .001 * m.worldUse(gi)), hi = 2 * x;
            double lowFirst = a.floorAt(x, 0), highSecond = a.floorAt(hi, 0);
            double highFirst = b.floorAt(hi, 0), lowSecond = b.floorAt(x, 0);
            double[] destinations = a.buyersAt(x);
            double[] before = b.buyersAt(x);
            for(int probe=0;probe<WorldMarket.SALE_RESPONSES_KEPT+2;probe++)a.floorAt(x*(1+probe*.001),0);
            order.see(m.responseCount(gi)<=WorldMarket.SALE_RESPONSES_KEPT&&same(lowFirst,a.floorAt(x,0)),()->g+": bounded memo eviction changed an exact response");
            order.see(same(lowFirst, lowSecond) && same(highFirst, highSecond) && same(destinations, b.buyersAt(x)),
                    () -> g + ": reversed cache query order changed the quote or physical destinations");
            other.setSite(51.9, 4.5, true); other.solveYear(WorldMarket.REFERENCE_YEAR + 1); other.band(g, x, 0);
            frozen.see(same(lowSecond, b.floorAt(x, 0)) && same(before, b.buyersAt(x)),
                    () -> g + ": a subsequent year/site changed a detached snapshot");
        }
        tally("coupled response quotes and allocations are independent of cache query order", order);
        tally("published coupled response snapshots survive a later site and year", frozen);
    }

    /** The traced 2000 limestone reversal must remain covered below the original all-good grid. */
    static void limestoneTransition(Scope sc) {
        WorldMarket m = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        m.solveYear(2000);
        int gi = m.indexOf(Good.LIMESTONE);
        limestoneTransition(m, x -> m.model(gi, x, 0)[0]);
    }

    /** One invoked set of laws for the actual forecast and a restored straight/native switch mutation. */
    static void limestoneTransition(WorldMarket m, java.util.function.DoubleUnaryOperator floor) {
        int gi = m.indexOf(Good.LIMESTONE);
        double use = m.worldUse(gi), boundary = ORDINARY_SHARE * use;
        double[] requests = {0, Math.nextDown(boundary), boundary, Math.nextUp(boundary), LARGE_SHARE * use};
        double[] quotes = new double[requests.length];
        Tally finite = new Tally(), ordered = new Tally(), continuous = new Tally(), bands = new Tally();
        for (int k = 0; k < requests.length; k++) {
            double x = requests[k], quote = quotes[k] = floor.applyAsDouble(x);
            finite.see(Double.isFinite(quote) && quote >= 0, () -> "LIMESTONE at " + x + "t: " + quote);
            bands.see(quote <= m.model(gi, x, 0)[1], () -> "LIMESTONE at " + x + "t: floor " + quote + " exceeds its ceiling");
            if (k > 0) {
                double before = quotes[k - 1];
                ordered.see(quote <= before * (1 + ARITHMETIC),
                        () -> "LIMESTONE at " + x + "t: floor rose from " + before + " to " + quote);
                if (k == 2 || k == 3) continuous.see(Math.abs(quote - before) <= ARITHMETIC * Math.max(1, Math.abs(before)),
                        () -> "LIMESTONE at " + x + "t: adjacent-boundary jump from " + before + " to " + quote);
            }
        }
        out.printf(Locale.ROOT, "fixture 2000 LIMESTONE 0/down/.0001Q/up/.001Q floors %s%n", Arrays.toString(quotes));
        tally("fixture 2000 LIMESTONE has finite floors at the traced pair and adjacent .0001Q boundary", finite);
        tally("fixture 2000 LIMESTONE floor stays below its ceiling at every transition request", bands);
        tally("fixture 2000 LIMESTONE floor never rises through .0001Q or on the traced .0001Q to .001Q pair", ordered);
        assertTrue("fixture 2000 LIMESTONE original .0001Q to .001Q pair retains the non-increasing floor law",
                quotes[4] <= quotes[2] * (1 + ARITHMETIC));
        tally("fixture 2000 LIMESTONE nextDown/exact/nextUp .0001Q quotes are continuous within the original arithmetic room", continuous);
    }

    /** A chart's actual native miss must not hold the memo lock needed by the month's cached volume. */
    static void responseMemoConcurrency(Scope sc) {
        WorldMarket m = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        m.solveYear(2000);
        Good g = Good.CRUDE; int gi = m.indexOf(g);
        WorldMarket.Curve c = m.curve(g);
        double cached = .0001 * c.worldUseUnitsMonth(), missed = 2 * cached, unrelated = 3 * cached;
        double cachedFloor = c.floorAt(cached, 0); double[] cachedBuyers = c.buyersAt(cached);
        CountDownLatch entered = new CountDownLatch(1), release = new CountDownLatch(1);
        class Probe extends Thread {
            final double volume; final boolean month;
            final CountDownLatch done = new CountDownLatch(1);
            double floor; double[] buyers; Throwable failure;
            Probe(String name, double volume, boolean month) { super(name); this.volume = volume; this.month = month; }
            @Override public void run() {
                try { floor = month ? m.band(g, volume, 0)[0] : c.floorAt(volume, 0); buyers = c.buyersAt(volume); }
                catch (Throwable t) { failure = t; }
                finally { done.countDown(); }
            }
        }
        Probe miss = new Probe("world-market-chart-miss", missed, false), hit = new Probe("world-market-month-hit", cached, true);
        Probe other = new Probe("world-market-distinct-miss", unrelated, false), race = new Probe("world-market-same-miss", missed, false);
        Probe[] probes = {miss, hit, other, race};
        m.responseMissForCheck(gi, x -> {
            if (Thread.currentThread() != miss) return;
            entered.countDown();
            try { if (!release.await(20, TimeUnit.SECONDS)) throw new AssertionError("chart miss was not released"); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new AssertionError(e); }
        });
        boolean gated = false, hitBefore = false, otherBefore = false, raceBefore = false, interrupted = false;
        try {
            miss.start(); gated = entered.await(5, TimeUnit.SECONDS);
            if (gated) {
                hit.start(); other.start(); race.start();
                hitBefore = hit.done.await(5, TimeUnit.SECONDS);
                otherBefore = other.done.await(5, TimeUnit.SECONDS);
                raceBefore = race.done.await(5, TimeUnit.SECONDS);
            }
        } catch (InterruptedException e) { interrupted = true; }
        finally {
            release.countDown();
            for (Probe p : probes) if (p.getState() != Thread.State.NEW) {
                try { p.join(20_000); } catch (InterruptedException e) { interrupted = true; }
                if (p.isAlive()) {
                    p.interrupt();
                    try { p.join(20_000); } catch (InterruptedException e) { interrupted = true; }
                }
            }
            m.responseMissForCheck(gi, null);
        }
        assertTrue("an actual chart miss reaches the latch before its native forecast", gated);
        assertTrue("the month's cached volume completes while that chart miss remains gated", hitBefore);
        assertTrue("an unrelated volume's actual miss completes while the chart miss remains gated", otherBefore);
        assertTrue("a competing same-volume miss completes before the first miss is released", raceBefore);
        Tally workers = new Tally();
        for (Probe p : probes) workers.see(p.done.getCount() == 0 && !p.isAlive() && p.failure == null,
                () -> p.getName() + ": alive=" + p.isAlive() + ", failure=" + p.failure);
        tally("all owned memo workers terminate without a forecast failure", workers);
        if (workers.bad == 0) {
            assertTrue("the cache hit retains the exact quote and physical destinations", same(cachedFloor, hit.floor) && same(cachedBuyers, hit.buyers));
            assertTrue("racing same-volume native forecasts return identical quotes and allocations", same(miss.floor, race.floor) && same(miss.buyers, race.buyers));
            WorldMarket reversed = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
            assertTrue("memo comparison restores the same solved inputs", reversed.restore(2000, m.savedPrices(), m.savedScales()));
            WorldMarket.Curve b = reversed.curve(g);
            for (int i = probes.length - 1; i >= 0; i--) {
                Probe p = probes[i];
                assertTrue("memo query order preserves " + p.getName(), same(p.floor, b.floorAt(p.volume, 0)) && same(p.buyers, b.buyersAt(p.volume)));
            }
            for (int i = 0; i <= WorldMarket.SALE_RESPONSES_KEPT; i++) c.floorAt((WorldMarket.SALE_REACH + .001 * (i + 1)) * c.worldUseUnitsMonth(), 0);
            assertTrue("actual response memo retains exactly its bounded capacity", m.responseCount(gi) == WorldMarket.SALE_RESPONSES_KEPT);
            assertTrue("eviction preserves the exact native quote and physical allocation", same(cachedFloor, c.floorAt(cached, 0)) && same(cachedBuyers, c.buyersAt(cached)));
        }
        if (interrupted) { Thread.currentThread().interrupt(); throw new IllegalStateException("memo check interrupted"); }
    }

    /** Lumber at the four volumes, as the study's 4.4 table has it: the buyers, what the city nets this month, with the world's answer, re-solved, off. */
    static void lumber(Scope sc, WorldMarket m) {
        int gi = m.indexOf(Good.LUMBER);
        if (gi < 0) return;
        double use = m.worldUse(gi);
        out.println("  lumber, the study's 4.4 table (the city at " + m.iso3(m.host()) + ", world use " + String.format(Locale.ROOT, "%,.0f", use) + " t): share of world use, the buyers, nets this month, with the world's answer, re-solved, off");
        for (double share : STEPS) {
            double x = share * use;

            WorldMarket.Resolved r;
            try { r=m.resolve(gi,x); }
            catch(IllegalStateException failure) {
                if(share<=WorldMarket.SALE_REACH)throw failure;
                out.println("    LUMBER native diagnostic unavailable at original "+pct(share)+" request "+x+"t: "+failure.getMessage());
                continue;
            }
            double[][] rows = m.sellers(gi, x);
            StringBuilder buyers = new StringBuilder();
            for (int k = 0; k < Math.min(3, rows.length); k++) buyers.append(String.format(Locale.ROOT, "%s %.0f%% ", m.iso3((int) rows[k][0]), x > 0 ? 100 * rows[k][1] / x : 0));
            double realised = Math.max(0, r.realised());
            out.printf(Locale.ROOT, "    LUMBER %5.1f%%: %s(%d buyers) nets %8.2f this month, %8.2f with the world's answer, %8.2f re-solved, off %+6.2f%% of the price (%+6.2f%% of the netback)%n", 100 * share, buyers,
                    rows.length, rows[0][3], r.step(), r.realised(), 100 * (r.step() - realised) / r.price(), realised > 0 ? 100 * (r.step() / realised - 1) : 0.0);
        }
    }

    /* =====================================================================
       6. SEEDS
       ===================================================================== */

    /** Every good's {floor, ceiling} at the site, for exports and imports of 1% and 2% of the world's use, in the game's money. */
    static double[] bands(WorldMarket m) {
        List<Double> list = new ArrayList<>();
        for (Good g : m.base().goods()) {
            int gi = m.indexOf(g);
            double use = m.worldUse(gi);
            for (double b : m.band(g, 0, 0)) list.add(b);
            for (double b : m.band(g, units(m, gi, .01 * use), units(m, gi, .02 * use))) list.add(b);
        }
        double[] a = new double[list.size()];
        for (int i = 0; i < a.length; i++) a[i] = list.get(i);
        return a;
    }

    static void theSeeds(Scope sc) {
        out.println("--- one seed repeats to the bit, two seeds differ, Historical's 2025 is seed-free (" + sc.name + ") ---");
        WorldMarket one = sc.market(Nations.Path.RANDOM, 1), two = sc.market(Nations.Path.RANDOM, 2);
        one.solveYear(2000);
        two.solveYear(2000);
        for (int y = 2001; y <= 2010; y++) {
            one.solveYear(y);
            two.solveYear(y);
        }
        boolean differs = false;
        for (Good g : sc.base.goods()) differs |= !same(one.band(g, 0, 0), two.band(g, 0, 0));
        assertTrue("Random on seeds 1 and 2: some good's band in 2010 differs", differs);

        WorldMarket.forgetSolves();
        WorldMarket a = sc.market(Nations.Path.RANDOM, 3);
        List<double[]> first = new ArrayList<>();
        for (int y = 2000; y <= 2030; y++) {
            a.solveYear(y);
            first.add(bands(a));
        }
        WorldMarket.forgetSolves();
        WorldMarket b = sc.market(Nations.Path.RANDOM, 3);
        WorldMarket c = sc.market(Nations.Path.RANDOM, 3);
        Tally fresh = new Tally(), cached = new Tally();
        for (int y = 2000; y <= 2030; y++) {
            b.solveYear(y);
            int yy = y;
            fresh.see(same(first.get(y - 2000), bands(b)), () -> "the bands of " + yy);
        }
        for (int y = 2000; y <= 2030; y++) {
            c.solveYear(y);
            int yy = y;
            cached.see(same(first.get(y - 2000), bands(c)), () -> "the bands of " + yy + " from the cache");
        }
        tally("two markets on one seed, each solving 2000-2030 afresh, have bit-identical bands every year (the solve repeats itself)", fresh);
        tally("a third, answered from the solved years the first two left, has them too", cached);

        WorldMarket.forgetSolves();
        WorldMarket h1 = sc.market(Nations.Path.HISTORICAL, 1), h2 = sc.market(Nations.Path.HISTORICAL, 2);
        h1.solveYear(WorldMarket.REFERENCE_YEAR);
        WorldMarket.forgetSolves();
        h2.solveYear(WorldMarket.REFERENCE_YEAR);
        assertTrue("Historical on seeds 1 and 2, each solving 2025 afresh: the same bands to the bit", same(bands(h1), bands(h2)));
    }

    /* =====================================================================
       7. THE SAVE ROUND TRIP
       ===================================================================== */

    static void theSave(Scope sc) {
        out.println("--- a restored market gives the bands and allocations it was saved with (" + sc.name + ") ---");
        WorldMarket a = sc.market(Nations.Path.RANDOM, 5);
        a.setSite(51.9, 4.5, true);
        for (int y = 2000; y <= 2012; y++) a.solveYear(y);
        double[] prices = a.savedPrices(), scales = a.savedScales();
        WorldMarket b = sc.market(Nations.Path.RANDOM, 5);
        b.setSite(51.9, 4.5, true);
        assertTrue("a market that has solved nothing saves nothing", b.savedPrices().length == 0 && b.savedScales().length == 0 && b.solvedYear() == -1);
        boolean refusedShort = !b.restore(2012, Arrays.copyOf(prices, prices.length - 1), scales);
        boolean refusedScales = !b.restore(2012, prices, Arrays.copyOf(scales, scales.length + 1));
        double[] bad = prices.clone();
        bad[0] = Double.NaN;
        boolean refusedNaN = !b.restore(2012, bad, scales);
        assertTrue("a wrong length of prices or scales, or a price that is no number, is refused and nothing changes", refusedShort && refusedScales && refusedNaN && b.solvedYear() == -1);
        assertTrue("the right prices and scales are taken", b.restore(2012, prices, scales) && b.solvedYear() == 2012);
        Tally bands = new Tally(), alloc = new Tally();
        for (Good g : sc.base.goods()) {
            int gi = a.indexOf(g);
            double use = a.worldUse(gi);
            for (double sx : SHARES) for (double sm : SHARES) {
                double x = units(a, gi, sx * use), mm = units(a, gi, sm * use);
                bands.see(same(a.band(g, x, mm), b.band(g, x, mm)), () -> g + " at " + sx + " and " + sm);
                WorldMarket.Allocation p = a.allocate(g, x, mm), q = b.allocate(g, x, mm);
                alloc.see(same(p.exportUnitsTo(), q.exportUnitsTo()) && same(p.importUnitsFrom(), q.importUnitsFrom()), () -> g + " at " + sx + " and " + sm);
            }
            for (int nation = 1; nation <= a.nationCount(); nation++) {
                int nn = nation;
                bands.see(same(a.millPrice(g, nation), b.millPrice(g, nation)) && same(a.buyerPrice(g, nation), b.buyerPrice(g, nation)), () -> g + " prices in nation " + nn);
            }
        }
        tally("the restored market's bands and prices are the saved market's to the bit: every good, every volume, every nation", bands);
        tally("and its allocations, who took the exports and who sold the imports", alloc);
        WorldMarket.forgetSolves();
        a.solveYear(2013);
        WorldMarket.forgetSolves();
        b.solveYear(2013);
        assertTrue("the next January from the restored market is the saved market's, to the bit (it was restored to the state it would have started from)", same(bands(a), bands(b)));
    }

    /* =====================================================================
       8. THE STAND-IN
       ===================================================================== */

    static void theStandIn(Scope sc) {
        out.println("--- a generated world's stand-in is a coastal nation drawn by output (" + sc.name + ") ---");
        WorldMarket.Base base = sc.base;
        int n = base.nationCount();
        int[] drawn = new int[n + 1];
        Tally coastal = new Tally(), repeat = new Tally();
        for (long seed = 1; seed <= STAND_IN_SEEDS; seed++) {
            int s = base.standIn(seed);
            long ss = seed;
            coastal.see(s >= 1 && s <= n && !base.landlocked[s - 1], () -> "seed " + ss + " stands in nation " + s);
            repeat.see(s == base.standIn(seed), () -> "seed " + ss);
            drawn[s]++;
        }
        tally("the same seed gives the same nation, and it is never landlocked, over " + STAND_IN_SEEDS + " seeds", merged(coastal, repeat));
        double total = 0;
        for (int i = 0; i < n; i++) if (!base.landlocked[i]) total += base.baseOutput[i];
        Tally weight = new Tally();
        double drawnOutput = 0, uniformOutput = 0;
        int coastalNations = 0;
        for (int i = 0; i < n; i++) {
            if (base.landlocked[i]) continue;
            coastalNations++;
            uniformOutput += base.baseOutput[i];
            drawnOutput += drawn[i + 1] * base.baseOutput[i];
            double p = base.baseOutput[i] / total, expected = STAND_IN_SEEDS * p, sd = Math.sqrt(STAND_IN_SEEDS * p * (1 - p));
            int ii = i;
            if (expected >= 5) weight.see(Math.abs(drawn[i + 1] - expected) <= SIGMAS * sd + 1, () -> base.iso[ii] + " drawn " + drawn[ii + 1] + " times, expected " + expected);
        }
        tally("each coastal nation is drawn as often as its share of the coastal nations' base-year output says (within " + SIGMAS + " standard deviations)", weight);
        double ratio = drawnOutput / STAND_IN_SEEDS / (uniformOutput / coastalNations);
        assertTrue(String.format(Locale.ROOT, "the draw lands where the output is: the drawn nations' mean output is %.1f times the coastal nations' mean", ratio), ratio > 1.5);
        WorldMarket m = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        m.setStandIn(7, true);
        assertTrue("setStandIn puts the city in the nation the seed draws (" + m.iso3(m.host()) + "), with a berth", m.host() == base.standIn(7) && m.berth() && m.standIn(7) == m.host());
    }

    /** Two tallies as one. */
    static Tally merged(Tally a, Tally b) {
        Tally t = new Tally();
        t.n = a.n + b.n;
        t.bad = a.bad + b.bad;
        t.first = a.first != null ? a.first : b.first;
        return t;
    }

    /* =====================================================================
       9. THE PIECES
       ===================================================================== */

    /**
     * The level at which sinks take x tonnes together, each taking min(cap, slope (net - level)+), found by bisection on the total and so with none of the
     * market's sorted events; -infinity past the caps. The purchase side is the same on the landed costs negated.
     */
    static double bruteLevel(double[] net, double[] slope, double[] cap, double x) {
        double capSum = 0, hi = Double.NEGATIVE_INFINITY, lo = Double.POSITIVE_INFINITY;
        for (int k = 0; k < net.length; k++) {
            capSum += cap[k];
            hi = Math.max(hi, net[k]);
            lo = Math.min(lo, net[k] - cap[k] / slope[k]);
        }
        if (x > capSum * (1 + 1e-12)) return Double.NEGATIVE_INFINITY;
        for (int it = 0; it < 300; it++) {
            double mid = .5 * (lo + hi), total = 0;
            for (int k = 0; k < net.length; k++) total += Math.min(cap[k], Math.max(0, slope[k] * (net[k] - mid)));
            if (total >= x) lo = mid; else hi = mid;
        }
        return .5 * (lo + hi);
    }

    /** Two levels are the same: equal infinities, or within a share of the scale of the netbacks they are among. */
    static boolean sameLevel(double a, double b, double scale) {
        return a == b || Math.abs(a - b) <= 1e-9 * scale;
    }

    static void thePieces(Scope sc) {
        out.println("--- the pieces: the fill, the allocation, the berth, the prices (" + sc.name + ") ---");
        WorldMarket m = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        m.solveYear(WorldMarket.REFERENCE_YEAR);
        Tally sell = new Tally(), buy = new Tally(), caps = new Tally(), toTally = new Tally(), fromTally = new Tally(), prices = new Tally();
        int beyond = 0, combos = 0;
        for (Good g : sc.base.goods()) {
            int gi = m.indexOf(g);
            double use = m.worldUse(gi);
            double[][] side = m.sellSide(gi), makers = m.buySide(gi);
            double[] net = new double[side.length], slope = new double[side.length], cap = new double[side.length];
            double scale = 1;
            for (int k = 0; k < side.length; k++) {
                net[k] = side[k][2];
                slope[k] = side[k][1];
                cap[k] = side[k][4];
                scale = Math.max(scale, Math.abs(net[k]));
            }
            double[] negLanded = new double[makers.length], muBuy = new double[makers.length], capBuy = new double[makers.length];
            for (int k = 0; k < makers.length; k++) {
                negLanded[k] = -makers[k][2];
                muBuy[k] = makers[k][1];
                capBuy[k] = makers[k][3];
                scale = Math.max(scale, Math.abs(makers[k][2]));
            }
            double sold = scaleOf(cap), made = scaleOf(capBuy);
            double sc2 = scale;
            for (double share : SHARES) {
                double x = share * use;
                double actualCapacity=m.saleCapacityForCheck(gi,x);
                combos++;
                if (side.length > 0 && x > 0) {
                    double lam = m.sellers(gi, x)[0][3], brute = bruteLevel(net, slope, cap, x);
                    sell.see(sameLevel(lam, brute, sc2), () -> g + " at " + share + ": fill " + lam + ", water-filling " + brute);
                    double taken = 0;
                    for (double[] row : m.sellers(gi, x)) {
                        taken += row[1];
                        caps.see(row[1] <= m.saleDemand(gi, (int) row[0],x) * (1 + 1e-12), () -> g + " at " + share + ": a buyer takes " + row[1] + " of the " + m.saleDemand(gi, (int) row[0],x) + " it uses");
                    }
                    double got = taken, expect = Math.min(x, actualCapacity);
                    if (x > actualCapacity) beyond++;
                    sell.see(near(got, expect, 1e-9), () -> g + " at " + share + ": the buyers take " + got + " of " + x + " (they can take " + actualCapacity + ")");
                    double floor = m.model(gi, x, 0)[0];
                    sell.see(x <= actualCapacity || floor == 0, () -> g + " at " + share + ": past every cap the floor is " + floor);
                }
                if (makers.length > 0 && x > 0) {
                    double[] mb = m.model(gi, 0, x);
                    double fromFill = mb[1] - x / m.extremes(gi)[2], brute = -bruteLevel(negLanded, muBuy, capBuy, x);
                    buy.see(sameLevel(fromFill, brute, sc2), () -> g + " at " + share + ": fill " + fromFill + ", water-filling " + brute);
                    buy.see(x <= made || mb[1] == Double.POSITIVE_INFINITY, () -> g + " at " + share + ": past every seller's output the ceiling is " + mb[1]);
                }
                double ux = units(m, gi, x);
                WorldMarket.Allocation al = m.allocate(g, ux, ux);
                double toSum = 0, fromSum = 0;
                for (double q : al.exportUnitsTo()) toSum += q;
                for (double q : al.importUnitsFrom()) fromSum += q;
                double sumTo = toSum, sumFrom = fromSum;
                boolean selling = x > 0 && g.exportable() && side.length > 0, buying = x > 0 && g.importable() && makers.length > 0;
                toTally.see(selling ? near(sumTo, ux, 1e-9) : sumTo == 0, () -> g + " at " + share + ": exports allocated " + sumTo + " of " + ux);
                fromTally.see(buying ? near(sumFrom, ux, 1e-9) : sumFrom == 0, () -> g + " at " + share + ": imports allocated " + sumFrom + " of " + ux);
                if (selling && x <= actualCapacity * (1 - 1e-9)) {
                    for (int nation = 1; nation <= m.nationCount(); nation++) {
                        int nn = nation;
                        caps.see(al.exportUnitsTo()[nation - 1] <= units(m, gi, m.saleDemand(gi, nation,x)) * (1 + 1e-9), () -> g + " at " + share + ": " + m.iso3(nn) + " is allotted " + al.exportUnitsTo()[nn - 1]);
                    }
                }
                if (buying && x <= made * (1 - 1e-9)) {
                    for (double[] row : makers) {
                        int nn = (int) row[0];
                        caps.see(al.importUnitsFrom()[nn - 1] <= units(m, gi, row[3]) * (1 + 1e-9), () -> g + " at " + share + ": " + m.iso3(nn) + " sells " + al.importUnitsFrom()[nn - 1]);
                    }
                }
            }
            for (int nation = 1; nation <= m.nationCount(); nation++) {
                double mill = m.millPrice(g, nation), buyer = m.buyerPrice(g, nation);
                int nn = nation;
                if (!Double.isNaN(mill) && !Double.isNaN(buyer)) prices.see(buyer <= mill * (1 + 1e-12), () -> g + " in " + m.iso3(nn) + ": buyers pay " + buyer + " and its mills ask " + mill);
            }
        }
        out.println(beyond + " of " + combos + " (good, volume) sales are more than all the sinks can take");
        tally("the sale fill equals a bisection on the capped total of the same sinks, and the sinks take what the city sells, or what they can", sell);
        tally("the purchase fill equals a bisection on the capped total of the same makers, and is +infinity past what the world makes", buy);
        tally("no sink takes more than its best buyer uses, no maker sells more than it makes, in the fills and in the allocations", caps);
        tally("the exports' allocation adds up to the exports, and is nothing where the city sells nothing", toTally);
        tally("the imports' allocation adds up to the imports, and is nothing where the city buys nothing", fromTally);
        tally("what the cheapest landed seller asks a nation's buyers is never more than its own mills ask", prices);

        // a berth never makes anything dearer; setBerth is setSite with the flag; the default site is the reference
        WorldMarket dry = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED), wet = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED), toggled = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        dry.setSite(WorldMarket.REFERENCE_LAT, WorldMarket.REFERENCE_LON, false);
        wet.setSite(WorldMarket.REFERENCE_LAT, WorldMarket.REFERENCE_LON, true);
        toggled.setBerth(true);
        toggled.setSite(WorldMarket.REFERENCE_LAT, WorldMarket.REFERENCE_LON, false);
        toggled.setBerth(true);
        for (WorldMarket x : new WorldMarket[] {m, dry, wet, toggled}) x.solveYear(WorldMarket.REFERENCE_YEAR);
        Tally berth = new Tally(), setters = new Tally(), start = new Tally();
        for (Good g : sc.base.goods()) {
            for (int nation = 1; nation <= m.nationCount(); nation++) {
                double d = dry.buyerPrice(g, nation), w = wet.buyerPrice(g, nation);
                int nn = nation;
                if (!Double.isNaN(d) && !Double.isNaN(w)) berth.see(w <= d * (1 + 1e-12), () -> g + " in " + m.iso3(nn) + ": " + w + " with a berth, " + d + " without");
                setters.see(same(wet.buyerPrice(g, nation), toggled.buyerPrice(g, nation)), () -> g + " in " + m.iso3(nn));
                start.see(same(m.buyerPrice(g, nation), dry.buyerPrice(g, nation)), () -> g + " in " + m.iso3(nn));
            }
            setters.see(same(wet.band(g, 0, 0), toggled.band(g, 0, 0)), () -> g + "'s band");
        }
        // a site on the sea is hosted by the nation whose node is nearest, by great circle
        WorldMarket sea = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        sea.setSite(0, -30, true);
        int nearest = 1;
        for (int i = 1; i <= sea.nationCount(); i++) if (greatCircle(0, -30, sea.nodeLat(i), sea.nodeLon(i)) < greatCircle(0, -30, sea.nodeLat(nearest), sea.nodeLon(nearest))) nearest = i;
        assertTrue("a city in mid-Atlantic (0, -30) is hosted by the nation whose node is nearest, " + sea.iso3(nearest) + ", and that is " + sea.iso3(sea.host()), sea.host() == nearest);
        tally("a berth never makes a nation's buyer price dearer than the same city's without one", berth);
        tally("setBerth gives the legs setSite with the berth gives, to the bit", setters);
        tally("a market that is not told where the city stands stands at the reference site", start);
        theExactPrices(sc, m, wet);
    }

    /** Exhaustive no-trade band and nations' buyer prices on the two Halifax markets already solved above. */
    static void theExactPrices(Scope sc, WorldMarket dry, WorldMarket wet) {
        WorldMarket.Base base = sc.base;
        Tally bands = new Tally(), buyers = new Tally();
        int firstBoundMisses = 0, laterFloors = 0;
        boolean movedHold = false;
        for (WorldMarket m : new WorldMarket[] {dry, wet}) {
            WorldMarket.Legs legs = m == dry ? base.reference
                    : base.legs(WorldMarket.REFERENCE_LAT, WorldMarket.REFERENCE_LON, true, m.host());
            int n = m.nationCount();
            for (int gi = 0; gi < base.traded.length; gi++) {
                WorldMarket.Traded t = base.traded[gi];
                double rho = Double.isNaN(t.phi) ? WorldMarket.PHI_FALLBACK : t.phi;
                double[] p = m.phat(gi), cheapest = new double[n];
                for (int k : t.makers) p[k] = t.v[k] * p[k];
                Arrays.fill(cheapest, Double.POSITIVE_INFINITY);
                double floor = Double.NEGATIVE_INFINITY, ceiling = Double.POSITIVE_INFINITY;
                int ceilingMaker = -1;
                for (int k : t.makers) {
                    for (int j : t.users) {
                        double landed = p[k] + rho * legs.fp()[k * n + j];
                        if (landed < cheapest[j]) cheapest[j] = landed;
                    }
                    double landed = p[k] + rho * legs.fc()[k];
                    if (landed < ceiling) {
                        ceiling = landed;
                        ceilingMaker = k;
                    }
                }
                for (int j : t.users) {
                    if (cheapest[j] == Double.POSITIVE_INFINITY) continue;
                    double freight = rho * legs.fc()[j], net = cheapest[j] - freight;
                    if (ceilingMaker >= 0 && Double.isFinite(floor) && net <= floor
                            && p[ceilingMaker] + rho * legs.fp()[ceilingMaker * n + j] - freight > floor) firstBoundMisses++;
                    if (net > floor) {
                        if (Double.isFinite(floor)) laterFloors++;
                        floor = net;
                    }
                }
                String where = t.good + (legs.berth() ? " with a berth" : " without a berth");
                double[] actual = base.bandAt(t, p, rho, legs);
                double expectedFloor = floor, expectedCeiling = ceiling;
                bands.see(same(actual[0], floor) && same(actual[1], ceiling), () -> where + ": " + Arrays.toString(actual)
                        + ", exhaustive [" + expectedFloor + ", " + expectedCeiling + "]");
                double move = m.heldMove(gi);
                for (int j = 0; j < n; j++) {
                    double expected = cheapest[j] == Double.POSITIVE_INFINITY ? Double.NaN : t.sigma * cheapest[j];
                    int nation = j + 1;
                    double actualPrice = m.buyerPrice(t.good, nation);
                    buyers.see(same(actualPrice, expected), () -> where + " in " + m.iso3(nation) + ": " + actualPrice + ", exhaustive " + expected);
                    movedHold |= Double.isFinite(expected) && Double.isFinite(move) && move != 0;
                }
            }
        }
        tally("the no-trade floor and ceiling match the exhaustive maker-to-buyer scan, bit for bit", bands);
        tally("every nation's buyer price matches the exhaustive scan at the nations' prices, bit for bit", buyers);
        assertTrue("the cheapest maker at the city can miss a buyer another maker rules out (" + firstBoundMisses + ")", firstBoundMisses > 0);
        assertTrue("a later buyer can raise a floor already set by an earlier buyer (" + laterFloors + ")", laterFloors > 0);
        if (sc.name.equals("full")) assertTrue("the exhaustive buyer prices cover a good whose city price moved under the hold", movedHold);
    }

    /** The great circle distance between two points, km, by the haversine. */
    static double greatCircle(double lat1, double lon1, double lat2, double lon2) {
        double p1 = Math.toRadians(lat1), p2 = Math.toRadians(lat2), dp = p2 - p1, dl = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dp / 2), 2) + Math.cos(p1) * Math.cos(p2) * Math.pow(Math.sin(dl / 2), 2);
        return 2 * 6371 * Math.asin(Math.sqrt(a));
    }

    /** The sum of an array. */
    static double scaleOf(double[] a) {
        double sum = 0;
        for (double v : a) sum += v;
        return sum;
    }

    /* =====================================================================
       10. THE WOOD CASE
       ===================================================================== */

    static void theWoodCase(Scope sc) {
        out.println("--- the wood case: a Halifax city's lumber (" + sc.name + ", printed, not asserted) ---");
        WorldMarket m = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        m.solveYear(WorldMarket.REFERENCE_YEAR);
        int gi = m.indexOf(Good.LUMBER);
        double use = m.worldUse(gi);
        double[][] side = m.sellSide(gi);
        out.printf(Locale.ROOT, "the city stands in %s; the world uses %,.0f t of lumber a year; freight scale %.2f%n", m.iso3(m.host()), use, sc.base.phi(Good.LUMBER));
        out.println("the first five sinks before the city sells, each a supplier that sets its buyers' price, at its best buyer (the study says the US first, then Canada at 4.8%, Portugal at 5.6%):");
        for (int k = 0; k < Math.min(5, side.length); k++) {
            int buyer = (int) side[k][0], supplier = (int) side[k][3];
            out.printf(Locale.ROOT, "  %d. %s's mills, sold at %-26s nets %9.2f US$ a tonne, buyer uses %5.2f%% of the world's, joins the fill at %6.3f%% of world use%n", k + 1, m.iso3(supplier),
                    m.name(buyer) + " (" + m.iso3(buyer) + ")", side[k][2], 100 * demandShare(m, gi, buyer), 100 * m.joinsAt(gi, buyer) / use);
        }
        for (String iso : new String[] {"USA", "CAN", "PRT", "MEX"}) {
            int nation = sc.base.iso.length;
            for (int i = 0; i < sc.base.iso.length; i++) if (sc.base.iso[i].equals(iso)) nation = i + 1;
            if (nation > sc.base.iso.length) continue;
            double joins = m.joinsAt(gi, nation);
            out.printf(Locale.ROOT, "  %s %s%n", iso, Double.isNaN(joins) ? "is no supplier's best buyer: its tonnes go through the best buyer of the supplier that sets its price"
                    : String.format(Locale.ROOT, "is a best buyer and joins the fill at %.3f%% of world use", 100 * joins / use));
        }
        for (double share : new double[] {.01, .05, .10}) {
            StringBuilder sb = new StringBuilder();
            double[][] rows = m.sellers(gi, share * use);
            for (int k = 0; k < Math.min(6, rows.length); k++) sb.append(String.format(Locale.ROOT, "%s %.0f%% ", m.iso3((int) rows[k][0]), 100 * rows[k][1] / (share * use)));
            out.printf(Locale.ROOT, "  selling %.0f%% of world use goes to: %s(%d sinks)%n", 100 * share, sb, rows.length);
        }
    }

    static double demandShare(WorldMarket m, int gi, int nation) {
        double total = m.worldUse(gi);
        return m.demand(gi, nation) / total;
    }

    /* =====================================================================
       11. THE TIMINGS
       ===================================================================== */

    static void theTimings(Scope sc) {
        if (Timing.skip("WorldMarketCheck.theTimings")) return;
        out.println("--- the timings (" + sc.name + ") ---");
        report("the Base on the " + sc.name + " file, read and calibrated, takes under BASE_MS", Timing.within(sc.baseMillis, WorldMarket.BASE_MS),
                String.format(Locale.ROOT, "%.0f ms against %.0f ms", sc.baseMillis, WorldMarket.BASE_MS));
        double[] cold = new double[5], warm = new double[12];
        long[] passes = new long[2];
        for (int k = 0; k < cold.length; k++) {
            WorldMarket.forgetSolves();
            WorldMarket m = sc.market(Nations.Path.RANDOM, 101 + k);
            long t0 = System.nanoTime();
            m.solveYear(Nations.FIRST_YEAR);
            cold[k] = (System.nanoTime() - t0) / 1e6;
            for (Good g : sc.base.goods()) passes[0] += m.passes(g);
        }
        WorldMarket.forgetSolves();
        WorldMarket m = sc.market(Nations.Path.RANDOM, 211);
        m.solveYear(Nations.FIRST_YEAR);
        for (int k = 0; k < warm.length; k++) {
            long t0 = System.nanoTime();
            m.solveYear(Nations.FIRST_YEAR + 1 + k);
            warm[k] = (System.nanoTime() - t0) / 1e6;
            for (Good g : sc.base.goods()) passes[1] += m.passes(g);
        }
        double[] c = cold.clone(), w = warm.clone();
        Arrays.sort(c);
        Arrays.sort(w);
        report("the founding solve (" + Nations.FIRST_YEAR + ", the calendar's first year, every good, from nothing) takes under SOLVE_COLD_MS, the median of " + cold.length, Timing.within(c[c.length / 2], WorldMarket.SOLVE_COLD_MS),
                String.format(Locale.ROOT, "median %.1f ms, slowest %.1f ms; %.1f sweeps a good", c[c.length / 2], c[c.length - 1], passes[0] / (double) cold.length / sc.base.goods().size()));
        report("a January (every good, from last year's answer) takes under SOLVE_WARM_MS, the median of " + warm.length, Timing.within(w[w.length / 2], WorldMarket.SOLVE_WARM_MS),
                String.format(Locale.ROOT, "median %.1f ms, slowest %.1f ms; %.1f sweeps a good", w[w.length / 2], w[w.length - 1], passes[1] / (double) warm.length / sc.base.goods().size()));
        int rounds = 31, each = 20;
        double[] us = new double[rounds];
        List<Good> goods = sc.base.goods();
        double[] ex = new double[goods.size()], im = new double[goods.size()];
        for (int k = 0; k < goods.size(); k++) {
            int gi = m.indexOf(goods.get(k));
            ex[k] = units(m, gi, .01 * m.worldUse(gi));
            im[k] = units(m, gi, .005 * m.worldUse(gi));
        }
        for (int r = -3; r < rounds; r++) {
            long t0 = System.nanoTime();
            for (int i = 0; i < each; i++) for (int k = 0; k < ex.length; k++) sink += m.band(goods.get(k), ex[k], im[k])[0];
            if (r >= 0) us[r] = (System.nanoTime() - t0) / 1e3 / each;
        }
        Arrays.sort(us);
        report("a month's bands for every good take under BAND_MONTH_US, the median of " + rounds + " rounds of " + each, Timing.within(us[rounds / 2], WorldMarket.BAND_MONTH_US, "us"),
                String.format(Locale.ROOT, "median %.0f us for %d goods, slowest round %.0f us", us[rounds / 2], goods.size(), us[rounds - 1]));
    }

    /* =====================================================================
       12. THE CHAIN HOLDS
       ===================================================================== */

    /** The ground seed the stand-in site of section 12 is drawn from (setStandIn: the site a generated world's city is founded at); the single-world sections use 7 as well. */
    static final long CHAIN_GROUND = 7;

    /** The Random seeds section 12 plays beside the Historical path: 9 is the guard's world (its crude left the numbers in 2165 on main), 48213 the game's default. */
    static final long[] CHAIN_SEEDS = {1, 5, 9, Nations.DEFAULT_SEED};

    /** The last January section 12 reads, and the years between the Januaries it reads (from the calendar's first). */
    static final int CHAIN_LAST = 2200, CHAIN_EVERY = 5;

    /** The works section 12 holds beside the recipe's own: the cathode's and the arc furnace's, which no row of the table names. */
    static final String[] EXTRA_WORKS = {"Electrolytic Refinery", "Electric Arc Furnace"};

    /** One works as section 12 reads it: its template, the goods it uses and makes, its feed over its sales at the literals, and what the Januaries read. */
    static final class Works {
        final String name;
        final BuildingsTemplate template;
        final List<Good> used = new ArrayList<>(), made = new ArrayList<>();
        /** The feed (each use at the literal import price) over the sales (each make at the literal export price); NaN where a good has no such literal, and why. */
        double literal = Double.NaN;
        String why = "";
        double low = Double.POSITIVE_INFINITY, high = Double.NEGATIVE_INFINITY;
        String lowAt = "", highAt = "";
        int read, unpriced;
        final List<Double> ratios = new ArrayList<>();
        final List<Double> budgets = new ArrayList<>();
        String budgetFirst = "";

        Works(String name, BuildingsTemplate template) {
            this.name = name;
            this.template = template;
            double feed = 0, sales = 0;
            for (Good g : Good.values()) {
                if (template.uses(g) > 0) used.add(g);
                if (template.makes(g) > 0) made.add(g);
            }
            if (made.isEmpty()) why = "buildings.json lists no makes for it (its slate may live in code)";
            if (used.isEmpty()) why = "buildings.json lists no uses for it";
            for (Good g : used) {
                if (g.importable()) feed += template.uses(g) * g.worldImportPrice();
                else why = g + " has no import literal";
            }
            for (Good g : made) {
                if (g.exportable()) sales += template.makes(g) * g.worldExportPrice();
                else why = g + " has no export literal";
            }
            if (why.isEmpty()) literal = feed / sales;
        }

        /** The feed over the sales in the game's money from the market's bands (a use at the ceiling, a make at the floor), NaN where a good is not priced there. */
        double margin(WorldMarket m) {
            double feed = 0, sales = 0;
            for (Good g : used) {
                double c = m.band(g, 0, 0)[1];
                if (!(c > 0) || !Double.isFinite(c)) return Double.NaN;
                feed += template.uses(g) * c;
            }
            for (Good g : made) {
                double f = m.band(g, 0, 0)[0];
                if (!(f > 0) || !Double.isFinite(f)) return Double.NaN;
                sales += template.makes(g) * f;
            }
            return feed / sales;
        }
    }

    /** A good's played floor over its literal export price, NaN where the market has no positive floor for it. */
    static double floorOver(WorldMarket m, Good g) {
        double f = m.band(g, 0, 0)[0];
        return f > 0 && Double.isFinite(f) ? f / g.worldExportPrice() : Double.NaN;
    }

    /** The templates of buildings.json by name, through the game's own loader; null where it cannot be read. */
    static Map<String, BuildingsTemplate> buildingsByName() {
        List<BuildingsTemplate> templates = new BuildingCatalog().load();
        if (templates == null) return null;
        Map<String, BuildingsTemplate> byName = new HashMap<>();
        for (BuildingsTemplate b : templates) byName.put(b.getName(), b);
        return byName;
    }

    /** Independent bills use catalogue quantities and literal conversion, never Base's fitted conversion or its input-index formula.
     * Aurubis Annual Report 2022/23 p.128: exchange metal + cathode premium + product conversion surcharge.
     * A joint works allocates its one feed bill by each output's literal value share; it is not charged in full to every output.
     */
    static double physicalBill(WorldMarket m, Works w, Good output, int maker, double[][] landed, double[][] ownQuotes) {
        WorldMarket.Base b = m.base();
        double sales = 0, literalFeed = 0, feed = 0;
        for (Good g : w.made) sales += w.template.makes(g) * literalMiddle(g);
        for (Good g : w.used) {
            int pg = m.indexOf(g);
            if (pg < 0) return Double.NaN;
            if (landed[pg] == null) landed[pg] = landed(m, pg);
            double price = b.costChain ? landed[pg][maker] * literalMiddle(g) : m.buyerPrice(g, maker + 1);
            feed += w.template.uses(g) * price;
            literalFeed += w.template.uses(g) * literalMiddle(g);
        }
        int gi = m.indexOf(output);
        double own = m.muv() < 0 ? 1 : m.levelTarget(m.muv()) / b.refMuv;
        if (b.chain.own[gi] > 0 && b.chain.made(gi)) {
            if (ownQuotes[gi] == null) {
                ownQuotes[gi] = new double[b.n]; Arrays.fill(ownQuotes[gi], 1);
                WorldMarket.solve(b.traded[gi], m.gHat(), null, true, m.ownLevelTarget(gi), WorldMarket.SOLVE_TOL,
                        ownQuotes[gi], new double[]{1}, 0, new WorldMarket.Work(b.n));
            }
            own = ownQuotes[gi][maker] / b.refMuv;
        }
        return (feed + (sales - literalFeed) * own) * literalMiddle(output) / sales;
    }

    /** Read the actual zero-volume world quote's source and route, including for a counterfactual maker-price vector. */
    static double[] sourceQuote(WorldMarket m, Good g, WorldMarket.Legs legs, double[] prices) {
        WorldMarket.Base b = m.base(); WorldMarket.Traded t = b.traded[m.indexOf(g)];
        double best = Double.NEGATIVE_INFINITY; int source = -1, buyer = -1;
        for (int j : t.users) {
            double low = Double.POSITIVE_INFINITY; int mk = -1;
            for (int i : t.makers) if (prices[i] + t.phi * legs.fp()[i * b.n + j] < low) { low = prices[i] + t.phi * legs.fp()[i * b.n + j]; mk = i; }
            double net = low - t.phi * legs.fc()[j];
            if (net > best) { best = net; source = mk; buyer = j; }
        }
        double route = t.sigma * t.phi * (legs.fp()[source * b.n + buyer] - legs.fc()[buyer]);
        return new double[]{t.sigma * b.bandAt(t, prices, t.phi, legs)[0], source, route};
    }

    /** A figure's worst in each fifty years, as a line. */
    static String windowed(double[] worst) {
        StringBuilder s = new StringBuilder("[");
        for (int k = 0; k < worst.length; k++) s.append(k > 0 ? ", " : "").append(String.format(Locale.ROOT, "%.3f", worst[k]));
        return s.append("]").toString();
    }

    /**
     * Aurubis Annual Report 2022/23 p.128 prices copper products as metal plus cathode premium and a conversion surcharge. With that premium fixed,
     * cheaper metal need not preserve a product/metal ratio. Intervene on the actual inputs through Base.price, freezing the actual own part recovered
     * by theSolve's independent input read; assert ordering and a caused positive premium, without calculating Base.price's expected result again.
     */
    static void additivePassThrough(Scope sc, WorldMarket m, Nations nations, WorldMarket.Legs legs, String where,
            Tally bounds, Tally response, Tally city, Tally premium) {
        WorldMarket.Base base = sc.base;
        int n = base.n;
        double[] lowInputs = m.savedPrices();
        for (int i = 0; i < lowInputs.length; i++) lowInputs[i] *= .5;
        double[][] landed = new double[base.traded.length][], cache = new double[base.traded.length][];
        boolean rodPremium = false;
        for (int gi : base.chain.order) {
            WorldMarket.Traded t = base.traded[gi];
            if (!base.chain.made(gi) || m.charge(t.good) > 0) continue;
            double[] high = m.phat(gi), in = inputsOf(m, gi, landed), low = new double[n];
            double own = base.chain.own[gi];
            boolean conversionPositive = own > 0;
            Arrays.fill(low, 1);
            for (int i : t.makers) if (own > 0) {
                low[i] = (high[i] - in[i]) / ownShare(base, gi, i);
                conversionPositive &= low[i] > 0 && Double.isFinite(low[i]);
            }
            base.price(gi, low, lowInputs, cache, nations, m.solvedYear(), false);
            boolean responded = false;
            for (int i : t.makers) {
                double fixed = base.costChain ? base.quoteBasis[gi] / (t.sigma * t.v[i]) : 0;
                double hi = high[i] - fixed, lo = low[i] - fixed, tol = ARITHMETIC * Math.max(1, Math.abs(hi));
                boolean ok = Double.isFinite(lo) && lo >= .5 * hi - tol && lo <= hi + tol;
                int maker = i;
                bounds.see(ok, () -> where + ": " + t.good + " " + base.iso[maker] + ", halved inputs: " + lo + " from " + hi);
                if (hi - lo > tol) responded = true;
                if (t.good == Good.COPPER_ROD && conversionPositive && lo > .5 * hi + tol) rodPremium = true;
            }
            response.see(responded, () -> where + ": " + t.good + " ignored its halved input prices");
            if (t.good != Good.COPPER_ROD && t.good != Good.WIRE_CABLE) continue;
            double[] hp = new double[n], lp = new double[n];
            for (int i : t.makers) { hp[i] = t.v[i] * high[i]; lp[i] = t.v[i] * low[i]; }
            double[] bh = base.bandAt(t, hp, t.phi, legs), bl = base.bandAt(t, lp, t.phi, legs);
            for (int side = 0; side < 2; side++) {
                int end = side;
                double tol = ARITHMETIC * Math.max(1, Math.abs(bh[side]));
                city.see(Double.isFinite(bl[side]) && bl[side] <= bh[side] + tol,
                        () -> where + ": " + t.good + " band end " + end + " rose after its inputs fell");
            }
        }
        premium.see(rodPremium, () -> where + ": positive rod conversion did not raise its ratio to its halved inputs");
    }

    static void theChainHolds(Scope sc) {
        if (!sc.name.equals("full")) {
            out.println("--- additive chain pass-through and the observed rod, wire and works ratios: the full file's section, not run on the " + sc.name + " ---");
            return;
        }
        out.println("--- additive chain pass-through and the observed rod, wire and works ratios (" + sc.name + ") ---");
        long t0 = System.nanoTime();
        Map<String, BuildingsTemplate> byName = buildingsByName();
        if (byName == null) {
            assertTrue("buildings.json is read", false);
            return;
        }
        List<String> names = new ArrayList<>();
        for (WorldChain.Row row : WorldChain.RECIPE) if (row.works() != null && !names.contains(row.works())) names.add(row.works());
        for (String extra : EXTRA_WORKS) if (!names.contains(extra)) names.add(extra);
        List<Works> works = new ArrayList<>();
        for (String name : names) {
            BuildingsTemplate b = byName.get(name);
            if (b == null) assertTrue("the works " + name + " is in buildings.json", false);
            else works.add(new Works(name, b));
        }
        Tally rod = new Tally(), medians = new Tally();
        Tally rodLevels = new Tally(), mutations = new Tally(), budgetMedians = new Tally();
        Tally passThrough = new Tally(), inputResponse = new Tally(), bandOrder = new Tally(), premiumCause = new Tally();
        List<Double> wireRatios = new ArrayList<>(), rodRatios = new ArrayList<>();
        Worst rodWorst = new Worst(), wireWorst = new Worst();
        double[] rodWindow = new double[(CHAIN_LAST - Nations.FIRST_YEAR) / 50 + 1], wireWindow = new double[rodWindow.length];
        int rodUnread = 0, wireUnread = 0;
        double[] referenceBasis = new double[sc.base.traded.length];
        if (sc.base.costChain) {
            WorldMarket reference = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
            reference.solveYear(WorldMarket.REFERENCE_YEAR);
            double[][] landed = new double[sc.base.traded.length][], own = new double[sc.base.traded.length][];
            for (Works w : works) if (!Double.isNaN(w.literal)) for (Good g : w.made) if (!g.importable() && g.exportable()) {
                int gi = reference.indexOf(g); WorldMarket.Traded t = sc.base.traded[gi];
                double[] prices = reference.phat(gi);
                for (int i : t.makers) prices[i] *= t.v[i];
                double[] quote = sourceQuote(reference, g, sc.base.reference, prices);
                // Export-only priced output: identify its reference factory quote from the export literal and actual reference route.
                referenceBasis[gi] = g.worldExportPrice() - quote[2] - physicalBill(reference, w, g, (int) quote[1], landed, own);
            }
        }
        String[] sites = {"reference site", "stand-in site"};
        for (int p = 0; p <= CHAIN_SEEDS.length; p++) {
            Nations.Path path = p == 0 ? Nations.Path.HISTORICAL : Nations.Path.RANDOM;
            long seed = p == 0 ? Nations.DEFAULT_SEED : CHAIN_SEEDS[p - 1];
            for (int site = 0; site < 2; site++) {
                WorldMarket m = sc.market(path, seed);
                if (site == 1) m.setStandIn(CHAIN_GROUND, false);
                Nations fixed = new Nations(sc.data, path, seed);
                int host = sc.base.standIn(CHAIN_GROUND);
                WorldMarket.Legs legs = site == 0 ? sc.base.reference : sc.base.legs(sc.base.lat[host - 1], sc.base.lon[host - 1], false, host);
                for (int y = Nations.FIRST_YEAR; y <= CHAIN_LAST; y += CHAIN_EVERY) {
                    m.solveYear(y);
                    String where = path + (path == Nations.Path.RANDOM ? " seed " + seed : "") + ", the " + sites[site] + ", " + y;
                    additivePassThrough(sc, m, fixed, legs, where, passThrough, inputResponse, bandOrder, premiumCause);
                    double[][] billLanded = new double[sc.base.traded.length][], ownQuotes = new double[sc.base.traded.length][];
                    if (sc.base.costChain) {
                        Works mill = works.stream().filter(w -> w.name.equals("Rod Mill")).findFirst().orElseThrow();
                        int gi = m.indexOf(Good.COPPER_ROD); WorldMarket.Traded t = sc.base.traded[gi];
                        double[] prices = m.phat(gi);
                        for (int i : t.makers) prices[i] *= t.v[i];
                        double[] quote = sourceQuote(m, Good.COPPER_ROD, legs, prices);
                        int maker = (int) quote[1];
                        double bill = physicalBill(m, mill, Good.COPPER_ROD, maker, billLanded, ownQuotes), literalFeed = 0, literalSales = 0;
                        for (Good g : mill.used) literalFeed += mill.template.uses(g) * literalMiddle(g);
                        for (Good g : mill.made) literalSales += mill.template.makes(g) * literalMiddle(g);
                        double conversion = (literalSales - literalFeed) / mill.template.makes(Good.COPPER_ROD) * ownQuotes[gi][maker] / sc.base.refMuv;
                        double expected = bill + quote[2], room = ROD_ON_CATHODE * conversion;
                        double ratio = floorOver(m, Good.COPPER_ROD) / floorOver(m, Good.COPPER);
                        if (Math.abs(ratio - 1) > ROD_ON_CATHODE) {
                            int pg = m.indexOf(Good.COPPER), inputMaker = -1; double low = Double.POSITIVE_INFINITY, inputFreight = 0;
                            WorldMarket.Traded copper = sc.base.traded[pg]; double[] ph = m.phat(pg);
                            for (int i : copper.makers) {
                                double freight = copper.sigma * copper.phi * sc.base.freight[i * sc.base.n + maker];
                                double landed = copper.sigma * copper.v[i] * ph[i] + freight;
                                if (landed < low) { low = landed; inputMaker = i; inputFreight = freight; }
                            }
                            double dollars = 1000 / PriceLevel.FACTOR;
                            out.printf(Locale.ROOT, "rod literal-ratio exception %s: ratio %.9f; cathode floor %.6f, rod floor %.6f; maker %s, input %s landed %.6f (freight %.6f), literal conversion %.6f, output netback route %.6f, physical-budget residual %.6f (all modern US$/t)%n",
                                    where, ratio, m.band(Good.COPPER, 0, 0)[0] * dollars, quote[0] * dollars, sc.base.iso[maker], sc.base.iso[inputMaker], low * dollars, inputFreight * dollars, conversion * dollars, quote[2] * dollars, (quote[0] - expected) * dollars);
                        }
                        rodLevels.see(conversion > 0 && Math.abs(quote[0] - expected) <= room,
                                () -> where + ": rod " + quote[0] + ", physical bill " + bill + ", route " + quote[2] + ", literal conversion " + conversion + ", maker " + sc.base.iso[maker]);
                        // The original unlinked-price defect (spec-world-prices 3.2), on these same inputs, conversion, year and site.
                        if (y == 2100 || y == 2200) {
                            double defect = y == 2100 ? 2.41 : 2.68;
                            double wanted = defect * floorOver(m, Good.COPPER) * Good.COPPER_ROD.worldExportPrice();
                            double[] bad = prices.clone();
                            for (int i : t.makers) bad[i] += (wanted - quote[0]) / t.sigma;
                            double changed = t.sigma * sc.base.bandAt(t, bad, t.phi, legs)[0];
                            mutations.see(Math.abs(changed - expected) > room, () -> where + ": the guard accepted the original " + defect + " rod/cathode price defect");
                        }
                    }
                    double cathode = floorOver(m, Good.COPPER), rodOver = floorOver(m, Good.COPPER_ROD), wireOver = floorOver(m, Good.WIRE_CABLE);
                    double onCathode = rodOver / cathode, onRod = wireOver / rodOver;
                    if (Double.isNaN(onCathode)) rodUnread++;
                    else {
                        rod.see(Math.abs(onCathode - 1) <= ROD_ON_CATHODE, () -> where + ": rod's floor over its literal is " + onCathode + " of cathode's");
                        rodRatios.add(onCathode);
                        rodWorst.see(Math.abs(onCathode - 1), () -> String.format(Locale.ROOT, "%.4f, %s", onCathode, where));
                        rodWindow[(y - Nations.FIRST_YEAR) / 50] = Math.max(rodWindow[(y - Nations.FIRST_YEAR) / 50], Math.abs(onCathode - 1));
                    }
                    if (Double.isNaN(onRod)) wireUnread++;
                    else {
                        wireRatios.add(onRod);
                        wireWorst.see(Math.abs(onRod - 1), () -> String.format(Locale.ROOT, "%.4f, %s", onRod, where));
                        wireWindow[(y - Nations.FIRST_YEAR) / 50] = Math.max(wireWindow[(y - Nations.FIRST_YEAR) / 50], Math.abs(onRod - 1));
                    }
                    for (Works w : works) {
                        if (Double.isNaN(w.literal)) continue;
                        double margin = w.margin(m);
                        if (Double.isNaN(margin)) {
                            w.unpriced++;
                            continue;
                        }
                        double r = margin / w.literal;
                        w.read++;
                        w.ratios.add(r);
                        if (sc.base.costChain) {
                            double actual = 0, budget = 0;
                            for (Good g : w.made) {
                                int gi = m.indexOf(g); WorldMarket.Traded t = sc.base.traded[gi];
                                double[] prices = m.phat(gi);
                                for (int i : t.makers) prices[i] *= t.v[i];
                                double[] quote = sourceQuote(m, g, legs, prices);
                                double bill = physicalBill(m, w, g, (int) quote[1], billLanded, ownQuotes);
                                actual += w.template.makes(g) * quote[0];
                                budget += w.template.makes(g) * (bill + referenceBasis[gi] + quote[2]);
                            }
                            double relative = budget / actual;
                            w.budgets.add(relative);
                            if (Math.abs(relative - 1) > WORKS_MEDIAN && w.budgetFirst.isEmpty()) w.budgetFirst = where + ": independent budget/sales " + relative;
                        }
                        if (r < w.low) {
                            w.low = r;
                            w.lowAt = where;
                        }
                        if (r > w.high) {
                            w.high = r;
                            w.highAt = where;
                        }
                    }
                }
            }
        }
        tally("halving inputs with conversion and freight fixed lowers each uncharged recipe's maker price by no more than half, every January and both sites", passThrough);
        assertTrue("uncharged recipes' input response is exercised: " + inputResponse.n + " recipe/year/site cases", inputResponse.n > 0);
        tally("every uncharged recipe responds to its halved inputs: at least one maker's price strictly falls, every January and both sites", inputResponse);
        tally("rod and wire zero-volume city band ends never rise after their inputs fall, every January and both sites", bandOrder);
        tally("positive rod conversion raises its product/input ratio when inputs halve, every January and both sites", premiumCause);
        if (sc.base.costChain) {
            tally("rod's world floor pays its catalogue feed plus literal conversion and its actual source's netback route; residual within ROD_ON_CATHODE of conversion", rodLevels);
            int observations = (CHAIN_SEEDS.length + 1) * 2 * ((CHAIN_LAST - Nations.FIRST_YEAR) / CHAIN_EVERY + 1);
            assertTrue("rod level and original-defect mutations are caused in every case", rodLevels.n == observations && mutations.n == (CHAIN_SEEDS.length + 1) * 2 * 2);
            tally("the rod level guard rejects the original unlinked 2.41 and 2.68 price defects with the same inputs, conversion and route", mutations);
        } else tally("legacy rod stands on cathode within ROD_ON_CATHODE", rod);
        out.printf("observed rod/cathode literal ratio: %d of %d within the former ROD_ON_CATHODE (%s) comparison; first outside: %s%n", rod.n - rod.bad, rod.n, ROD_ON_CATHODE, rod.bad > 0 ? rod.first : "none");
        Collections.sort(wireRatios);
        Collections.sort(rodRatios);
        double wireMedian = wireRatios.get(wireRatios.size() / 2);
        assertTrue(String.format(Locale.ROOT, "wire stands on rod: the median over all the Januaries read of wire's floor over its literal export price over rod's is %.4f, within WIRE_ON_ROD_MEDIAN (%s) of 1", wireMedian, WIRE_ON_ROD_MEDIAN), Math.abs(wireMedian - 1) <= WIRE_ON_ROD_MEDIAN);
        out.printf(Locale.ROOT, "spread over the Januaries read, 5th percentile, median, 95th percentile: rod over cathode %.3f %.3f %.3f; wire over rod %.3f %.3f %.3f%n", rodRatios.get(rodRatios.size() / 20), rodRatios.get(rodRatios.size() / 2), rodRatios.get(rodRatios.size() * 19 / 20),
                wireRatios.get(wireRatios.size() / 20), wireMedian, wireRatios.get(wireRatios.size() * 19 / 20));
        out.println("the worst: rod over cathode " + rodWorst + "; wire over rod " + wireWorst + "; Januaries with no floor for them: " + rodUnread + " and " + wireUnread);
        out.println("the worst by 50 years from " + Nations.FIRST_YEAR + ": rod over cathode " + windowed(rodWindow) + "; wire over rod " + windowed(wireWindow));
        out.printf("%-26s %8s  %s%n", "works", "literal", "worst low, worst high (feed over sales, then over its literal; the path, seed, site and year); Januaries read, not priced");
        for (Works w : works) {
            if (Double.isNaN(w.literal)) {
                out.printf("%-26s not priced at the literals, not asserted: %s%n", w.name, w.why);
            } else if (w.read == 0) {
                out.printf(Locale.ROOT, "%-26s %8.3f  not priced by the market in any January read (%d), not asserted%n", w.name, w.literal, w.unpriced);
            } else {
                out.printf(Locale.ROOT, "%-26s %8.3f  low %.3f (%.3f) %s; high %.3f (%.3f) %s; %d, %d%n", w.name, w.literal, w.low * w.literal, w.low, w.lowAt,
                        w.high * w.literal, w.high, w.highAt, w.read, w.unpriced);
                List<Double> sorted = new ArrayList<>(w.ratios);
                Collections.sort(sorted);
                double median = sorted.get(sorted.size() / 2);
                out.printf(Locale.ROOT, "%-26s          over its literal: 5th percentile %.3f, median %.3f, 95th percentile %.3f%n", "", sorted.get(sorted.size() / 20), median, sorted.get(sorted.size() * 19 / 20));
                medians.see(Math.abs(median - 1) <= WORKS_MEDIAN, () -> w.name + ": the median of its feed over its sales is " + median + " of what it is at the literals");
                if (sc.base.costChain) {
                    Collections.sort(w.budgets);
                    double budgetMedian = w.budgets.get(w.budgets.size() / 2);
                    out.printf(Locale.ROOT, "%-26s          independent physical budget/sales median %.6f; first outside: %s%n", "", budgetMedian, w.budgetFirst.isEmpty() ? "none" : w.budgetFirst);
                    budgetMedians.see(Math.abs(budgetMedian - 1) <= WORKS_MEDIAN, () -> w.name + ": independent physical budget/sales median " + budgetMedian + "; " + w.budgetFirst);
                }
            }
        }
        out.printf("works' median feed/sales over the literals: %d of %d within the original binding WORKS_MEDIAN (%s) comparison; first outside: %s%n", medians.n - medians.bad, medians.n, WORKS_MEDIAN, medians.bad > 0 ? medians.first : "none");
        if (sc.base.costChain) {
            int observations = (CHAIN_SEEDS.length + 1) * 2 * ((CHAIN_LAST - Nations.FIRST_YEAR) / CHAIN_EVERY + 1);
            long priced = works.stream().filter(w -> !Double.isNaN(w.literal)).count();
            assertTrue("independent budgets read every priced works at every original year/site (" + priced + " works, " + observations + " observations each)",
                    budgetMedians.n == priced && works.stream().filter(w -> !Double.isNaN(w.literal)).allMatch(w -> w.read == observations && w.budgets.size() == observations));
        }
        tally("every priced works' original literal-centered median feed/sales stays within unchanged WORKS_MEDIAN", medians);
        if (sc.base.costChain) tally("every priced works' median world sales meets its independent catalogue quantity/conversion and actual-route budget within WORKS_MEDIAN", budgetMedians);
        out.printf(Locale.ROOT, "section 12 took %.1f s%n", (System.nanoTime() - t0) / 1e9);
    }

    /* =====================================================================
       13. THE RECIPE TABLE IS buildings.json's
       ===================================================================== */

    /** A good's mid-band literal price, (import + export) / 2 for a two-sided good, its one literal otherwise, NaN for a good with neither. */
    static double mid(Good g) {
        if (g.importable() && g.exportable()) return (g.worldImportPrice() + g.worldExportPrice()) / 2;
        if (g.importable()) return g.worldImportPrice();
        if (g.exportable()) return g.worldExportPrice();
        return Double.NaN;
    }

    static void theRecipeTable() {
        out.println("--- the recipe table is buildings.json's: each row's shares are its works' uses over its sales at the literals' mid-band prices ---");
        Map<String, BuildingsTemplate> byName = buildingsByName();
        if (byName == null) {
            assertTrue("buildings.json is read", false);
            return;
        }
        Tally shares = new Tally();
        List<String> notRecomputed = new ArrayList<>(), leftOut = new ArrayList<>(), seen = new ArrayList<>(), off = new ArrayList<>();
        int priceFile = 0, rows = 0;
        double worst = 0;
        String worstAt = "";
        for (WorldChain.Row row : WorldChain.RECIPE) {
            rows++;
            if (row.works() == null) {
                priceFile++;
                continue;
            }
            BuildingsTemplate w = byName.get(row.works());
            if (w == null) {
                shares.see(false, () -> row.made() + ": its works " + row.works() + " is not in buildings.json");
                continue;
            }
            double makes = w.makes(row.made()), out1 = mid(row.made()), sold = 0;
            // the works' sales are all it makes at the literals' mid-band prices: a works with two goods (meat works, bakery, crude unit) spreads its feed over both, so each carries the same share
            for (Good g : Good.values()) if (w.makes(g) > 0 && mid(g) > 0) sold += w.makes(g) * mid(g);
            if (!(makes > 0) || !(out1 > 0)) {
                List<Good> lists = new ArrayList<>();
                for (Good g : Good.values()) if (w.makes(g) > 0) lists.add(g);
                notRecomputed.add(row.made() + " (" + row.works() + (!(makes > 0) ? " does not list it in makes: " + (lists.isEmpty() ? "no makes at all, its slate lives in code" : "it lists " + lists) : " has no literal price for it") + ")");
                continue;
            }
            for (int k = 0; k < row.inputs().length; k++) {
                Good in = row.inputs()[k];
                double price = mid(in), share = w.uses(in) * price / sold, alone = w.uses(in) * price / (makes * out1), dial = row.shares()[k];
                if (!(price > 0)) {
                    notRecomputed.add(row.made() + " on " + in + " (" + in + " has no literal price)");
                    continue;
                }
                if (row.made() == Good.WIRE_CABLE) {
                    out.printf(Locale.ROOT, "%s on %s is Jerus's call (star 3), not the works' recipe: the works' figure %.3f, the dial %.2f; not asserted%n", row.made(), in, share, dial);
                    continue;
                }
                double miss = Math.abs(share - dial);
                if (miss > worst) {
                    worst = miss;
                    worstAt = row.made() + " on " + in + ": " + String.format(Locale.ROOT, "%.3f against the dial %.2f", share, dial);
                }
                shares.see(miss <= RECIPE_TOL, () -> row.made() + " on " + in + ": the works " + row.works() + " gives " + share + ", the dial is " + dial);
                if (miss > RECIPE_TOL) off.add(String.format(Locale.ROOT, "%s on %s: the works %s gives %.4f (%.4f of the row's good alone), the dial is %.2f (off by %.4f)", row.made(), in, row.works(), share, alone, dial, miss));
            }
            for (Good g : Good.values()) {
                if (!(w.uses(g) > 0)) continue;
                boolean named = false;
                for (Good in : row.inputs()) named |= in == g;
                String key = row.works() + "|" + g;
                if (named || seen.contains(key)) continue;
                seen.add(key);
                double price = mid(g);
                leftOut.add(String.format(Locale.ROOT, "%s uses %s, which no row names: %s of %s's price", row.works(), g, price > 0 ? String.format(Locale.ROOT, "%.3f", w.uses(g) * price / sold) : "no literal price", row.made()));
            }
        }
        tally("every row's shares are its works' uses over its sales (all it makes) at the literals' mid-band prices, within RECIPE_TOL (" + RECIPE_TOL + ", absolute), wire's rod apart", shares);
        out.println("the widest row off its works: " + worstAt + " (" + String.format(Locale.ROOT, "%.3f", worst) + "); every row off the dial by more than RECIPE_TOL:" + (off.isEmpty() ? " none" : ""));
        for (String s : off) out.println("    " + s);
        out.println(rows + " rows; " + priceFile + " are the price file's own (no works between them); not recomputed:" + (notRecomputed.isEmpty() ? " none" : ""));
        for (String s : notRecomputed) out.println("    " + s);
        out.println("inputs the works use that the row leaves out, with the share of the row's price they would be:" + (leftOut.isEmpty() ? " none" : ""));
        for (String s : leftOut) out.println("    " + s);
    }

    /* =====================================================================
       14. THE GUARD KEEPS THE SOLVE TO THE NUMBERS
       ===================================================================== */

    /** The drawn world whose crude left the numbers in 2165 on main (spec-world-prices 3.7), and the last January section 14 plays it to. */
    static final long GUARD_SEED = 9;
    static final int GUARD_LAST = 2170;

    static void theGuard(Scope sc) {
        out.println("--- the guard keeps the solve to the numbers (" + sc.name + ") ---");
        // a good's solve started with one maker's price not a number: the guard puts back the plain step, and the solve ends clear
        Good crude = sc.base.goods().contains(Good.CRUDE) ? Good.CRUDE : sc.base.goods().get(0);
        WorldMarket.Traded t = sc.base.traded[sc.base.indexOf[crude.ordinal()]];
        int n = sc.base.nationCount();
        WorldMarket first = sc.market(Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        first.solveYear(Nations.FIRST_YEAR);
        double[] gh = first.gHat(), phat = new double[n], lam = {1};
        Arrays.fill(phat, 1);
        phat[t.makers[0]] = Double.NaN;
        long before = WorldMarket.guards();
        int sweeps = WorldMarket.solve(t, gh, null, true, 1, WorldMarket.SOLVE_TOL, phat, lam, 0, new WorldMarket.Work(n));
        long put = WorldMarket.guards() - before;
        double[] make = madeIn(sc.data, t, n), sales = sales(sc.data, t, phat, gh);
        double worst = 0, total = 0, index = 0;
        for (int i : t.makers) {
            worst = Math.max(worst, Math.abs(sales[i] / (make[i] * gh[i] * lam[0] * Math.pow(phat[i], 1 + WorldMarket.SUPPLY_ELASTICITY)) - 1));
            total += make[i];
            index += make[i] * phat[i];
        }
        double level = Math.abs(index / total - 1), clears = worst;
        assertTrue(crude + "'s solve started with a maker's price that is not a number: the guard put back the plain step " + put + " times (at least 1)", put >= 1);
        assertTrue("...and the solve ended in " + sweeps + " sweeps, under SOLVE_MAX_PASSES (" + WorldMarket.SOLVE_MAX_PASSES + ")", sweeps < WorldMarket.SOLVE_MAX_PASSES);
        assertTrue("...and its answer clears (sales over supply off by " + String.format(Locale.ROOT, "%.2e", clears) + ") and meets its level (off by " + String.format(Locale.ROOT, "%.2e", level) + ") to SOLVE_TOL, recomputed from the pairs",
                clears <= WorldMarket.SOLVE_TOL * (1 + 1e-9) && level <= WorldMarket.SOLVE_TOL * (1 + 1e-9));
        if (!sc.name.equals("full")) {
            out.println("the drawn world whose crude left the numbers on main is played on the full file only, not on the " + sc.name);
            return;
        }
        WorldMarket.forgetSolves();
        before = WorldMarket.guards();
        long t0 = System.nanoTime();
        WorldMarket m = sc.market(Nations.Path.RANDOM, GUARD_SEED);
        int most = 0;
        String mostAt = "";
        for (int y = Nations.FIRST_YEAR; y <= GUARD_LAST; y++) {
            m.solveYear(y);
            for (Good g : sc.base.goods()) {
                int took = m.passes(g);
                if (took > most) {
                    most = took;
                    mostAt = g + " " + y;
                }
            }
        }
        long fired = WorldMarket.guards() - before;
        int took = most;
        out.printf(Locale.ROOT, "Random seed %d, every January %d-%d (%.1f s): the guard fired %d times%n", GUARD_SEED, Nations.FIRST_YEAR, GUARD_LAST, (System.nanoTime() - t0) / 1e9, fired);
        assertTrue("no good's solve reached SOLVE_MAX_PASSES (" + WorldMarket.SOLVE_MAX_PASSES + ") in any January " + Nations.FIRST_YEAR + "-" + GUARD_LAST + " of Random seed " + GUARD_SEED + ": the worst took " + took + " sweeps (" + mostAt + ")",
                took < WorldMarket.SOLVE_MAX_PASSES);
        // A reading, not an assertion (REV-CU2-1): guards() counts the process's every January, whoever solved it.
        if (fired > 0) out.println("the guard fired " + fired + " times during that run (the process's count): the world whose crude left the numbers on main still reaches it");
        else out.println("guards 0 on the chained solve: it starts a root on the year's level and anchors it, so this world no longer leaves the numbers; the started-from-NaN solve above causes the condition");
    }

    /* =====================================================================
       15. THE COPPER CHARGE
       ===================================================================== */

    /** The years the charge's swing is read over: the calendar's first to well past the paths' end. */
    static final int CHARGE_FROM = 1900, CHARGE_TO = 2230;

    /** The years round the record's peaks the local maxima are listed over (printed beside them, not asserted). */
    static final int PEAKS_FROM = 1990, PEAKS_TO = 2030;

    static void theCopperCharge(Scope sc) {
        out.println("--- the copper charge: the swing's peaks, band, purity and seed; concentrate carries it, anode its refining part, nothing else (" + sc.name + ") ---");
        Nations hist = new Nations(sc.data, Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
        Nations[] paths = {hist, new Nations(sc.data, Nations.Path.RANDOM, 1), new Nations(sc.data, Nations.Path.RANDOM, 5)};
        Tally peaks = new Tally();
        List<String> heights = new ArrayList<>();
        for (int y = Nations.CHARGE_PEAK_YEAR; y <= 2024; y += (int) Nations.CHARGE_YEARS) {
            int yy = y;
            double here = hist.copperChargeSwing(y), before = hist.copperChargeSwing(y - 1), after = hist.copperChargeSwing(y + 1);
            peaks.see(here > before && here > after && here > Nations.CHARGE_MID && y >= PEAKS_FROM && y <= PEAKS_TO, () -> "the Historical swing at " + yy + " is " + here + ", " + before + " the year before and " + after + " the year after");
            heights.add(String.format(Locale.ROOT, "%d %.4f", y, here));
        }
        tally("the Historical swing has a local maximum above CHARGE_MID on CHARGE_PEAK_YEAR (" + Nations.CHARGE_PEAK_YEAR + ") and every CHARGE_YEARS (" + (int) Nations.CHARGE_YEARS + ") after it through 2024", peaks);
        List<String> maxima = new ArrayList<>();
        for (int y = PEAKS_FROM; y <= PEAKS_TO; y++) {
            if (hist.copperChargeSwing(y) > hist.copperChargeSwing(y - 1) && hist.copperChargeSwing(y) > hist.copperChargeSwing(y + 1)) maxima.add(y + " " + String.format(Locale.ROOT, "%.4f", hist.copperChargeSwing(y)));
        }
        out.println("peaks " + heights + "; every local maximum " + PEAKS_FROM + "-" + PEAKS_TO + ": " + maxima);
        double reach = Nations.CHARGE_HALF * (Nations.CHARGE_MAIN_WEIGHT + Nations.CHARGE_SLOW_WEIGHT);
        Tally band = new Tally(), pure = new Tally(), record = new Tally();
        double lowest = Double.POSITIVE_INFINITY, highest = Double.NEGATIVE_INFINITY;
        for (Nations nations : paths) {
            Nations again = new Nations(sc.data, nations.path(), nations == hist ? Nations.DEFAULT_SEED : nations == paths[1] ? 1 : 5);
            for (int y = CHARGE_FROM; y <= CHARGE_TO; y++) {
                double s = nations.copperChargeSwing(y);
                int yy = y;
                lowest = Math.min(lowest, s);
                highest = Math.max(highest, s);
                band.see(s >= 0 && s >= Nations.CHARGE_MID - reach - ARITHMETIC && s <= Nations.CHARGE_MID + reach + ARITHMETIC, () -> nations.path() + " " + yy + ": the swing is " + s + ", the band is " + Nations.CHARGE_MID + " +- " + reach);
                pure.see(same(s, nations.copperChargeSwing(y)) && same(s, again.copperChargeSwing(y)), () -> nations.path() + " " + yy + ": the swing is not the same twice, nor on a second Nations of the same path and seed");
                record.see(!nations.copperChargeRecorded(y), () -> nations.path() + " " + yy + " has a recorded charge: no yearly record may ship (Pending WP1-C)");
            }
        }
        tally("the swing stays within CHARGE_MID +- CHARGE_HALF x the two weights' sum (" + Nations.CHARGE_MID + " +- " + String.format(Locale.ROOT, "%.4f", reach) + ") and at or above 0, " + CHARGE_FROM + "-" + CHARGE_TO + ", Historical and Random seeds 1 and 5", band);
        out.println("the swing ran from " + String.format(Locale.ROOT, "%.4f to %.4f", lowest, highest));
        tally("the swing is the same twice, and on a second Nations of the path and seed (a pure function)", pure);
        tally("no year has a yearly record (copperChargeRecorded is false on every year of every path read)", record);
        boolean differs = false;
        for (int y = CHARGE_FROM; y <= CHARGE_TO && !differs; y++) differs = !same(paths[1].copperChargeSwing(y), paths[2].copperChargeSwing(y));
        assertTrue("two Random seeds (1 and 5) swing differently", differs);

        // in a solved January: concentrate carries the charge, anode its refining part, no other good any
        WorldMarket.Base base = sc.base;
        if (base.indexOf[Good.COPPER_CONC.ordinal()] < 0 || base.indexOf[Good.ANODE.ordinal()] < 0) {
            out.println("this file does not model concentrate and anode: the solved Januaries are not read");
            return;
        }
        Tally carried = new Tally(), part = new Tally(), none = new Tally();
        Object[][] januaries = {{Nations.Path.HISTORICAL, Nations.DEFAULT_SEED, 2010}, {Nations.Path.HISTORICAL, Nations.DEFAULT_SEED, 2100}, {Nations.Path.RANDOM, 5L, 2100}};
        for (Object[] j : januaries) {
            Nations nations = new Nations(sc.data, (Nations.Path) j[0], (Long) j[1]);
            int year = (Integer) j[2];
            WorldMarket m = new WorldMarket(base, nations);
            m.solveYear(year);
            String where = j[0] + " seed " + j[1] + " " + year;
            double level = m.muv() < 0 ? 1 : m.levelTarget(m.muv());
            double want = nations.copperChargeSwing(year) * level / base.refMuv * base.refCopper;
            double conc = m.charge(Good.COPPER_CONC), anode = m.charge(Good.ANODE);
            carried.see(conc > 0 && near(conc, want, ARITHMETIC), () -> where + ": concentrate's charge is " + conc + ", the swing over the manufactures index over the reference year's, in the copper's base-year price, is " + want);
            part.see(near(anode / conc, WorldMarket.REFINING_PART, ARITHMETIC), () -> where + ": anode's charge over concentrate's is " + anode / conc + ", REFINING_PART is " + WorldMarket.REFINING_PART);
            for (Good g : base.goods()) {
                if (g == Good.COPPER_CONC || g == Good.ANODE) continue;
                none.see(m.charge(g) == 0, () -> where + ": " + g + " carries a charge of " + m.charge(g));
            }
        }
        tally("a solved January's concentrate carries the part-1 charge: the swing times the manufactures index's level over the reference year's, times the copper's, Historical 2010 and 2100 and Random seed 5 at 2100", carried);
        tally("...and anode REFINING_PART of it, to 1e-12", part);
        tally("...and no other good a charge", none);
    }

    /* =====================================================================
       16. THE MANUFACTURES HELD TO THEIR CHAIN (MA2)
       ===================================================================== */

    /** The last January section 16 reads every year of, from the calendar's first (MA2's brief: to 2100). */
    static final int HOLD_LAST = 2100;

    /** The drawn world section 16 reads beside the default and Historical paths, every CHAIN_EVERY years: a Random seed that is not the default. */
    static final long HOLD_DRAWN_SEED = 5;

    /** The January the berth stands from in section 16's city that builds one: hold seed 0's tip (m1524, the study's section 6), the year of its first sea terminal. */
    static final int HOLD_BERTH_YEAR = Nations.FIRST_YEAR + 1524 / 12;

    /** The fabricated steel that city exports a month from its berth on, game units: hold seed 0's in the year to m1800 (75,525, docs/studies/manufacturing-margin/out/hold-s0.md), the scale the study saw it slip at. */
    static final double HOLD_EXPORT = 75_525.0 / 12;

    /** How far off its chain main's fabricated steel stood, at the least, at some January at the stand-in with a berth: the cause is there to read (main's stood at up to 2.19 of its chain on the default path, 2.41 on Historical). */
    static final double HOLD_CAUSE = .10;

    /** A good's band at the city's site with nothing traded, from the band the game reads (band(g, 0, 0)), over its literals' as the anchor reads it; NaN where it cannot be read. */
    static double bandRead(WorldMarket m, int gi) {
        WorldMarket.Traded t = m.base().traded[gi];
        double[] b = m.band(t.good, 0, 0);
        double f = b[0] / t.refFloor, c = b[1] / t.refCeiling;
        double s = t.fit == WorldMarket.Fit.CALIBRATED ? (f > 0 && c > 0 ? Math.sqrt(f * c) : Double.NaN) : t.good.importable() ? c : f;
        return s > 0 && Double.isFinite(s) ? s : Double.NaN;
    }

    /**
     * MA2: the city meets fabricated steel, machinery and the four vehicles at their chain's band (WorldMarket.hold): at its site, its berth as it
     * stands, each one's band with nothing traded is its inputs' bands there by their chain shares plus its own part on the manufactures index's
     * level, every January and from the month a berth stands; the nations' January, their mill and buyer prices, and every other good's band are as
     * before MA2, bit for bit. The fixture that causes it: the playtest's own site (LongPlaytest's founding, a generated world's stand-in) and the same
     * with a berth, where main's fabricated steel, its band its export side alone, stood at up to 1.86 and 2.19 of its chain on the default path and
     * 1.98 and 2.41 on Historical (the study's prototype held it at the reference and "tipped" when each city's first sea terminal stood).
     */
    static void theManufacturesHeld(Scope sc) {
        if (!sc.name.equals("full")) {
            out.println("--- fabricated steel, machinery and the vehicles held to their chain at the city's site: the full file's section, not run on the " + sc.name + " ---");
            return;
        }
        out.println("--- fabricated steel, machinery and the vehicles held to their chain at the city's site, every other good and the nations as before (" + sc.name + ") ---");
        long t0 = System.nanoTime();
        WorldMarket.Base base = sc.base;
        long ground = LongPlaytest.founding().getWorldSeed();
        int fab = base.indexOf[Good.FABRICATED_STEEL.ordinal()];
        List<Integer> held = new ArrayList<>();
        for (Good g : WorldMarket.HELD) if (base.indexOf[g.ordinal()] >= 0 && !Double.isNaN(base.traded[base.indexOf[g.ordinal()]].sigma)) held.add(base.indexOf[g.ordinal()]);
        assertTrue("the full file models and prices all " + WorldMarket.HELD.size() + " held goods (" + held.size() + ")", held.size() == WorldMarket.HELD.size());
        Tally chained = new Tally(), meets = new Tally(), same = new Tally(), nations = new Tally(), moved = new Tally(), late = new Tally();
        Worst worst = new Worst(), causeWorst = new Worst();
        String[] sites = {"the reference site", "the playtest's stand-in", "the stand-in with a berth"};
        int heldDiffers = 0;
        for (int p = 0; p < 3; p++) {
            Nations.Path path = p == 1 ? Nations.Path.HISTORICAL : Nations.Path.RANDOM;
            long seed = p == 2 ? HOLD_DRAWN_SEED : Nations.DEFAULT_SEED;
            int every = p == 2 ? CHAIN_EVERY : 1;
            String world = path + (path == Nations.Path.RANDOM ? " seed " + seed : "");
            WorldMarket[] ms = new WorldMarket[3];
            for (int s = 0; s < 3; s++) {
                ms[s] = sc.market(path, seed);
                if (s > 0) ms[s].setStandIn(ground, s == 2);
            }
            // the market as before MA2 beside the cause's site; and on the default path a city whose berth stands in HOLD_BERTH_YEAR (held from that month)
            WorldMarket twin = sc.market(path, seed), later = p == 0 ? sc.market(path, seed) : null;
            twin.setStandIn(ground, true);
            twin.holdChain(false);
            if (later != null) later.setStandIn(ground, false);
            for (int y = Nations.FIRST_YEAR; y <= HOLD_LAST; y += every) {
                boolean differs = false;
                for (int s = 0; s < 3; s++) {
                    // the reference site every CHAIN_EVERY years: the prototype's, already held there
                    if (s == 0 && (y - Nations.FIRST_YEAR) % CHAIN_EVERY != 0) continue;
                    WorldMarket m = ms[s];
                    m.solveYear(y);
                    String where = world + ", " + sites[s] + ", " + y;
                    for (int gi : held) {
                        double read = m.siteRead(gi), chain = m.chainRead(gi), band = bandRead(m, gi);
                        String what = base.traded[gi].good + " at " + where;
                        double off = Math.abs(read / chain - 1);
                        chained.see(off <= ANCHOR_CHECK_TOL, () -> what + ": its band over its literals' is " + read + ", its chain's " + chain);
                        worst.see(Double.isNaN(off) ? Double.POSITIVE_INFINITY : off, () -> String.format(Locale.ROOT, "%.3g, %s", off, what));
                        meets.see(Math.abs(band / read - 1) <= ARITHMETIC, () -> what + ": the band the city meets reads " + band + ", the hold " + read);
                    }
                    if (s < 2) continue;
                    twin.solveYear(y);
                    for (int gi = 0; gi < base.traded.length; gi++) {
                        Good g = base.traded[gi].good;
                        String what = g + " at " + where;
                        boolean priced = !Double.isNaN(base.traded[gi].sigma);
                        nations.see(same(m.phat(gi), twin.phat(gi)) && same(m.lambda(gi), twin.lambda(gi)) && (!priced || sameNations(m, twin, g)),
                                () -> what + ": the nations' January (prices, scale, mill and buyer prices) is not as before MA2 to the bit");
                        if (held.contains(gi)) differs |= !same(m.band(g, 0, 0), twin.band(g, 0, 0));
                        else if (priced) same.see(same(m.band(g, 0, 0), twin.band(g, 0, 0)), () -> what + ": its band is not as before MA2 to the bit");
                    }
                    if (fab >= 0) {
                        double unheld = Math.abs(twin.siteRead(fab) / twin.chainRead(fab) - 1);
                        int yy = y;
                        causeWorst.see(unheld, () -> String.format(Locale.ROOT, "%.3f, %s %d", unheld, world, yy));
                    }
                }
                if (differs) heldDiffers++;
                if (later == null) continue;
                later.solveYear(y);
                if (y == HOLD_BERTH_YEAR) later.setBerth(true);
                if (y < HOLD_BERTH_YEAR) continue;
                // the city sells its fabricated steel at that scale before the hold is read: the band at the volume, and who takes it
                later.band(Good.FABRICATED_STEEL, HOLD_EXPORT, 0);
                later.allocate(Good.FABRICATED_STEEL, HOLD_EXPORT, 0);
                for (int gi : held) {
                    double read = later.siteRead(gi), chain = later.chainRead(gi);
                    String what = base.traded[gi].good + " at " + y + (y == HOLD_BERTH_YEAR ? ", the month the berth stands" : "");
                    late.see(Math.abs(read / chain - 1) <= ANCHOR_CHECK_TOL, () -> what + ": its band over its literals' is " + read + ", its chain's " + chain);
                }
            }
        }
        moved.see(heldDiffers > 0, () -> "no held good's band differs from the one before MA2");
        tally("every held good's band at the city's site with nothing traded is its chain's (its inputs' there by their shares, plus its own part on the level), within ANCHOR_CHECK_TOL (" + ANCHOR_CHECK_TOL + "): every January " + Nations.FIRST_YEAR + "-" + HOLD_LAST + " on the default and Historical paths, every " + CHAIN_EVERY + "th on Random seed " + HOLD_DRAWN_SEED + "; the playtest's stand-in and with a berth, and the reference site every " + CHAIN_EVERY + "th", chained);
        out.println("the worst: " + worst);
        tally("...and the band the city meets (band(g, 0, 0)) is the one the hold reads, to " + ARITHMETIC, meets);
        tally("...and a city whose berth stands in " + HOLD_BERTH_YEAR + " (hold seed 0's first sea terminal) and which exports fabricated steel at hold seed 0's scale from then (HOLD_EXPORT, " + Math.round(HOLD_EXPORT) + " units a month) is held on its sea legs from that month, and every January after", late);
        tally("the hold is the city's view: the nations' January (every good's prices and scale) and their mill and buyer prices are as before MA2 (holdChain(false)), bit for bit, every year read at the stand-in with a berth", nations);
        tally("...and every good not held has its band there of before MA2, bit for bit", same);
        tally("...and the held goods' band is not that one (" + heldDiffers + " years differ)", moved);
        assertTrue("the cause is there to read: before MA2, fabricated steel at the stand-in with a berth stood off its chain by more than HOLD_CAUSE (" + HOLD_CAUSE + ") at some January: the worst " + causeWorst, causeWorst.v > HOLD_CAUSE);
        out.printf(Locale.ROOT, "section 16 took %.1f s%n", (System.nanoTime() - t0) / 1e9);
    }

    /** Whether two markets give every nation the same mill price and buyer price for a good, to the bit. */
    static boolean sameNations(WorldMarket a, WorldMarket b, Good g) {
        for (int nation = 1; nation <= a.nationCount(); nation++) {
            if (!same(a.millPrice(g, nation), b.millPrice(g, nation)) || !same(a.buyerPrice(g, nation), b.buyerPrice(g, nation))) return false;
        }
        return true;
    }

    /* =====================================================================
       17. JANUARY PREPARATION
       ===================================================================== */

    /** The live national result and the city's bands, all compared to the bit. */
    private static boolean sameMarket(WorldMarket a, WorldMarket b) {
        if (a.solvedYear() != b.solvedYear() || !same(a.savedPrices(), b.savedPrices())
                || !same(a.savedScales(), b.savedScales()) || !same(bands(a), bands(b))) return false;
        for (Good g : a.base().goods()) if (a.passes(g) != b.passes(g)) return false;
        return true;
    }

    static void thePreparation(Scope sc) {
        out.println("--- January preparation stays private and matches a fresh solve (" + sc.name + ") ---");
        Nations path = new Nations(sc.data, Nations.Path.RANDOM, BASE_SEED);
        WorldMarket prepared = new WorldMarket(sc.base, path);
        WorldMarket peer = new WorldMarket(sc.base, path);
        WorldMarket bare = sc.market(Nations.Path.RANDOM, BASE_SEED);
        // A new Nations has worked out the path through the last year of its people series.
        int warm = Nations.PEOPLE_LAST_YEAR;
        int february = PolicyDates.monthOf(warm, 2);
        int march = PolicyDates.monthOf(warm, 3);
        int goods = sc.base.goods().size(), portion = Math.ceilDiv(goods, 8);

        WorldMarket.forgetSolves();
        prepared.solveYear(warm);
        bare.solveYear(warm);
        boolean absent = !path.hasYear(warm + 1);
        prepared.advanceNextYear(february);
        assertTrue("preparation with the target year's path absent leaves that year unread",
                absent && !path.hasYear(warm + 1) && prepared.preparation().goods() == 0 && sameMarket(prepared, bare));
        path.year(1, warm + 1);
        peer.advanceNextYear(february);
        assertTrue("an unsolved market leaves preparation empty even with the path year ready",
                path.hasYear(warm + 1) && peer.solvedYear() == -1 && peer.preparation().goods() == 0);

        peer.solveYear(warm);
        prepared.advanceNextYear(march);
        WorldMarket.Preparation partial = prepared.preparation();
        assertTrue("one ordinary month prepares one portion, hidden from the warm market's year, prices, scales, passes and bands",
                partial.goods() == portion && portion > 0 && portion < goods && !partial.published().getAsBoolean() && sameMarket(prepared, bare));
        prepared.advanceNextYear(march);
        prepared.solveYear(warm);
        boolean refused = !prepared.restore(warm, new double[0], prepared.savedScales());
        assertTrue("a second advance in March, a same-year solve and a refused restore leave that portion and the live market alone",
                refused && prepared.preparation().goods() == portion && sameMarket(prepared, bare));

        double[] oldBands = bands(prepared);
        for (WorldMarket m : new WorldMarket[] {prepared, bare, peer}) m.setSite(51.9, 4.5, false);
        double[] dryBands = bands(prepared);
        boolean moved = !same(oldBands, dryBands) && sameMarket(prepared, bare);
        for (WorldMarket m : new WorldMarket[] {prepared, bare, peer}) m.setBerth(true);
        assertTrue("while preparation is private, moving the site and opening a berth change the bands of the warm year",
                moved && !same(dryBands, bands(prepared)) && sameMarket(prepared, bare) && !partial.published().getAsBoolean());
        peer.advanceNextYear(february);
        assertTrue("a second market can still prepare the same target from the same warm prices before January", peer.preparation().goods() == portion);
        for (int month = 3; month <= 12; month++) peer.advanceNextYear(PolicyDates.monthOf(warm, month));
        WorldMarket.Preparation peerWork = peer.preparation();

        warm++;
        bare.solveYear(warm);
        WorldMarket cached = new WorldMarket(sc.base, path);
        cached.setSite(51.9, 4.5, true);
        boolean cachedWarm = cached.restore(warm - 1, prepared.savedPrices(), prepared.savedScales());
        cached.advanceNextYear(march);
        boolean skipped = cached.preparation().goods() == 0;
        cached.solveYear(warm);
        peer.solveYear(warm);
        assertTrue("January's cached answer skips new preparation and takes precedence over a portion already prepared",
                cachedWarm && skipped && peerWork.cityMonth() == 12 && !peerWork.published().getAsBoolean()
                        && !peerWork.cityPublished().getAsBoolean() && sameMarket(cached, bare) && sameCity(peer, bare));
        WorldMarket.forgetSolves();
        prepared.solveYear(warm);
        assertTrue("January uses the actual partial prices and finishes the chain to the bit at the changed site and berth",
                partial.published().getAsBoolean() && sameMarket(prepared, bare));

        WorldMarket.Curve oldCurve = prepared.curve(Good.LUMBER);
        prepareThrough(prepared, path, warm, 12);
        WorldMarket.Preparation full = prepared.preparation();
        boolean refusedFull = !prepared.restore(warm, prepared.savedPrices(), new double[0]);
        assertTrue("December's completed national prices and city curves stay private even after a refused restore",
                refusedFull && full.goods() == goods && full.cityMonth() == 12 && !full.published().getAsBoolean()
                        && !full.cityPublished().getAsBoolean() && oldCurve != null && oldCurve == prepared.curve(Good.LUMBER)
                        && sameCity(prepared, bare));
        warm++;
        bare.solveYear(warm);
        WorldMarket.forgetSolves();
        prepared.solveYear(warm);
        assertTrue("January publishes the fully prepared prices and curves, and the prices, passes, bands and allocations match a fresh solve",
                full.published().getAsBoolean() && full.cityPublished().getAsBoolean() && sameCity(prepared, bare));

        prepareThrough(prepared, path, warm, 12);
        WorldMarket.Preparation replaced = prepared.preparation();
        double[] prices = prepared.savedPrices(), scales = prepared.savedScales();
        int first = sc.base.chain.order[0];
        prices[first * path.count() + sc.base.traded[first].makers[0]] *= 1.01;
        scales[first] *= 1.01;
        boolean restored = prepared.restore(warm, prices, scales) && bare.restore(warm, prices, scales);
        assertTrue("restoring different warm prices and scales in the same year discards the portion prepared from the old ones",
                replaced.goods() == goods && replaced.cityMonth() == 12 && restored && prepared.preparation().goods() == 0 && sameCity(prepared, bare));
        warm++;
        bare.solveYear(warm);
        WorldMarket.forgetSolves();
        prepared.solveYear(warm);
        assertTrue("the next solve uses the restored start and agrees to the bit with a fresh solve from it",
                !replaced.published().getAsBoolean() && !replaced.cityPublished().getAsBoolean() && sameCity(prepared, bare));

        path.year(1, warm + 2);
        prepared.advanceNextYear(PolicyDates.monthOf(warm + 1, 2));
        boolean wrongMonth = prepared.preparation().goods() == 0;
        prepareThrough(prepared, path, warm, 12);
        WorldMarket.Preparation wrongYear = prepared.preparation();
        bare.solveYear(warm + 2);
        WorldMarket.forgetSolves();
        prepared.solveYear(warm + 2);
        assertTrue("a month outside the live year prepares nothing, and a solve skipping a year discards the actual portion for the intervening year",
                wrongMonth && wrongYear.cityMonth() == 12 && !wrongYear.published().getAsBoolean()
                        && !wrongYear.cityPublished().getAsBoolean() && prepared.preparation().goods() == 0 && sameCity(prepared, bare));
        theStaleCity(prepared, bare, path, warm + 2);
    }

    private static void prepareThrough(WorldMarket m, Nations path, int year, int throughMonth) {
        path.year(1, year + 1);
        for (int month = 2; month <= throughMonth; month++) m.advanceNextYear(PolicyDates.monthOf(year, month));
    }

    private static boolean sameCity(WorldMarket a, WorldMarket b) {
        if (!sameMarket(a, b)) return false;
        for (Good g : a.base().goods()) {
            if (!sameNations(a, b, g)) return false;
            int gi = a.indexOf(g);
            double use = a.worldUse(gi);
            double sold = units(a, gi, .01 * use), bought = units(a, gi, .02 * use);
            WorldMarket.Allocation p = a.allocate(g, sold, bought), q = b.allocate(g, sold, bought);
            if (!same(p.exportUnitsTo(), q.exportUnitsTo()) || !same(p.importUnitsFrom(), q.importUnitsFrom())) return false;
        }
        return true;
    }

    private static void theStaleCity(WorldMarket prepared, WorldMarket bare, Nations path, int warm) {
        String[] inputs = {"the site", "the stand-in", "the berth", "the held chain"};
        Tally stale = new Tally();
        for (int through = 11; through <= 12; through++) {
            for (int input = 0; input < inputs.length; input++) {
                for (WorldMarket m : new WorldMarket[] {prepared, bare}) {
                    m.setSite(51.9, 4.5, false);
                    m.holdChain(true);
                }
                prepareThrough(prepared, path, warm, through);
                WorldMarket.Preparation view = prepared.preparation();
                double[] oldBands = bands(prepared);
                for (WorldMarket m : new WorldMarket[] {prepared, bare}) {
                    switch (input) {
                        case 0 -> m.setSite(WorldMarket.REFERENCE_LAT, WorldMarket.REFERENCE_LON, false);
                        case 1 -> m.setStandIn(7, m.berth());
                        case 2 -> m.setBerth(true);
                        case 3 -> m.holdChain(false);
                    }
                }
                if (through == 11) prepared.advanceNextYear(PolicyDates.monthOf(warm, 12));
                boolean current = view.cityMonth() == through && prepared.preparation().cityMonth() == through
                        && !same(oldBands, bands(prepared)) && sameCity(prepared, bare);
                warm++;
                bare.solveYear(warm);
                WorldMarket.forgetSolves();
                prepared.solveYear(warm);
                String where = inputs[input] + " after month " + through;
                stale.see(current && view.published().getAsBoolean() && !view.cityPublished().getAsBoolean()
                        && sameCity(prepared, bare), () -> where);
            }
        }
        tally("each city input change, between fill tranches or after a completed view, keeps the national work and rebuilds the city", stale);

        prepareThrough(prepared, path, warm, 10);
        prepared.advanceNextYear(PolicyDates.monthOf(warm, 12));
        WorldMarket.Preparation skipped = prepared.preparation();
        bare.solveYear(warm + 1);
        WorldMarket.forgetSolves();
        prepared.solveYear(warm + 1);
        assertTrue("a skipped November leaves the city view unfinished, with its prepared national prices still used in January",
                skipped.cityMonth() == 10 && skipped.published().getAsBoolean() && !skipped.cityPublished().getAsBoolean() && sameCity(prepared, bare));
    }

}
