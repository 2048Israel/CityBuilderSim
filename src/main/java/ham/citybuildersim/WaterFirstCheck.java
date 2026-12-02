package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The water works first while water is short (SW2, 2026-11-30): the rule
 * that serves the city's own water works, as far as they would cover what is
 * short, first out of its share of the crews, held on a town caught in the
 * wait it ends.
 *
 * WHY. A first water works is two months of such a city's builders and the
 * crews' rule gives it its crew's share of them, so a town with a few other
 * sites waited on it for a year and more with its people served a quarter of
 * the water they asked (SW1: 20 to 24 months in 0.9.199's seed 15 and
 * 0.9.205's and 0.9.229's seed 6). Nothing put the works ahead of the
 * city's own roads and schools. The figures, and a share of the city's
 * month measured against the whole of it, are at BuildingManager's banner
 * and in docs/queue/SW2-notes.md.
 *
 * What this has to prove:
 *   1. THE RULE'S ARITHMETIC: of the city's share as the crews' rule gave
 *      it, the works take the points they are served first, after the death
 *      care; what they owe past those, and the city's other sites, share the
 *      rest by the crews' rule; every other owner's slot to the bit, the
 *      city's total the rule's; with no works served first, the death
 *      care's split to the bit. And how many of each works cover what is
 *      short: the fresh ones, of whatever kinds, share the fresh water left.
 *   2. THE SHORT TOWN, CAUSED: served under half the water it asks, a Water
 *      Treatment Plant of the city's on site among its universities,
 *      schools and roads, and the landlords' Houses beside them.
 *   3. BEFORE AND WITH THE RULE, the same month in twin towns: without it
 *      (main's plan, the hook Game sets taken away) the works' share is its
 *      crew-rule share, to the bit; with it, what it owes or the city's
 *      pool; the landlords' site the same to the bit in both; the order,
 *      the plan's line and the one wait say so.
 *      An order's quote is the wait it then has, and so is every wait
 *      after it, in the stacks' order it is then placed in: a fresh works
 *      and a desalination plant, the one quoted standing before the other
 *      or new after it, with a depot first or without, and the death care
 *      the same; a works whose ground needs preparing; one added to a site
 *      being cancelled; and a power plant, no sooner than its build time
 *      allows, beside the works, in the player's order, behind the dead and
 *      behind a depot.
 *   4. THE WAIT ENDS: with the rule the works opens within the months its
 *      points take at the city's share of the month, the town then served
 *      all it asks and the rule off; the twin opens too, half as long again
 *      after at the least and within the months its points take at the
 *      first month's crew-rule share, short all the while; the city's other
 *      sites are behind the twin's by no more than the works' points.
 *   5. THE PLAYER'S ORDER IS HIS: an order, the works anywhere in it, is
 *      followed to the bit and no works goes first; so is one an arrow sets;
 *      back at the crews' rule the works go first again. A site being
 *      cancelled does not go first, and one kept does.
 *   6. ONLY WHAT THE SHORTAGE NEEDS: of several works on site, the
 *      buildings that would cover what is short and no more; none when one
 *      more would add nothing; and the fresh works no more between them than
 *      the fresh water left, the desalination plant the rest.
 *   7. ONE PRIORITY WITH THE OTHER TWO: the death care first and the works
 *      after it while the dead wait; the builders' own depots off the top
 *      of the month and the works first of the city's share of the rest.
 *   8. WHERE WATER IS NOT SHORT nothing moves: no works first, the order the
 *      stacks', the plan the rule's to the bit and no plan applied.
 *   9. A SAVED TOWN loads to the same water and the same works first, to the
 *      bit, with a lake bought between its month and its save; only its next
 *      month settles the lake. A save from before SW2 starts at what its
 *      rebuilt services say.
 *  10. MONEY IS CONSERVED: the money audit every month played here.
 *
 * Every fixture causes its condition. How often the rule acts in a real run
 * is LongPlaytest's line "water works first".
 */
public class WaterFirstCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-84s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= Math.max(tol, Math.abs(expected) * tol);
        if (!ok) fails++;
        out.printf("%-84s %s  %,.9f against %,.9f%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static void bits(String label, double actual, double expected) {
        boolean ok = Double.doubleToLongBits(actual) == Double.doubleToLongBits(expected);
        if (!ok) fails++;
        out.printf("%-84s %s  %s against %s%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    static BuildingsTemplate template(Game g, String name) {
        BuildingsTemplate t = g.getBuildingManager().getTemplateByName(name);
        if (t == null) throw new IllegalStateException("no template named " + name);
        return t;
    }

    static String key(Game g, String name) { return ConstructionControl.keyOf(template(g, name)); }

    /** Every one of b's slots as a has it, to the bit (a plan has an empty slot for each demolition past the rule's). */
    static boolean same(double[] a, double[] b) {
        if (a.length < b.length) return false;
        for (int i = 0; i < b.length; i++) if (Double.doubleToLongBits(a[i]) != Double.doubleToLongBits(b[i])) return false;
        return true;
    }

    static final String PLANT = WaterStaffCheck.PLANT, UNIVERSITY = "University", SCHOOL = "Middle School", ROAD = "Paved Road", HOUSE = "House", DESAL = WaterStaffCheck.DESALINATION;

    /** The city's other sites beside the works: between them most of its crews by the rule, as in SW1's seeds. */
    static final String[][] OTHERS = { { UNIVERSITY, "2" }, { SCHOOL, "12" }, { ROAD, "6" } };

    /** The landlords' Houses on site beside them, a private site whose crews are not the city's to move. */
    static final int HOUSES = 600;

    /** The most months the twins are played for. */
    static final int MONTHS = 120;

    /** The worst month of the audit any month here saw, and the worst drift after it. */
    static double worstResidual = 0, worstDrift = 0;
    static int monthsAudited = 0;

    /** One month, audited. */
    static void month(Game g) {
        quietly(() -> g.simulateMonths(1));
        MoneyAudit.Result r = g.getLastMoneyAudit();
        if (r != null && r.relative() > worstResidual) worstResidual = r.relative();
        if (Math.abs(g.getPostAuditDrift()) > Math.abs(worstDrift)) worstDrift = g.getPostAuditDrift();
        monthsAudited++;
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        Path root = TempDirs.create("waterfirstcheck");

        arithmetic();
        Game without = town(root, "without", 1), with = town(root, "with", 1);
        // The twin without the rule, which is main's month: the hook Game sets, taken away.
        without.getBuildingManager().setWater(null);
        shortTown(without, with);
        beforeAndWith(without, with);
        theQuote(root);
        oneOrder(root);
        cancelled(root);
        prepared(root);
        theFloor(root);
        cappedClock(root);
        clockReaders(root);
        waitEnds(without, with);
        playersOrder(root);
        onlyTheShortage(root);
        onePriority(root);
        notShort(with);
        saved(root);
        conserved();

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ============================ 1. THE RULE'S ARITHMETIC ============================ */

    /** A site's crew by the rule (BuildingManager.weightOf()): its buildings times one's points to CREW_SCALE_EXPONENT. */
    static double crew(double points, int buildings) {
        return buildings * Math.pow(points, BuildingManager.CREW_SCALE_EXPONENT);
    }

    static void arithmetic() {
        out.println("--- 1. the rule's arithmetic: the works first out of the city's share, the rest by the rule ---");
        // Six slots as a plan has them: two works on one site of which one is served first, a cemetery, a university, two schools, the empty slot, the landlords' houses.
        List<String> keys = List.of("B10", "B27", "B35", "B32", "", "B0");
        double[] weight = { crew(44_000, 2), crew(900, 1), crew(26_000, 1), crew(2_100, 2), 0, crew(10, 400) };
        double[] owed = { 88_000, 900, 26_000, 4_200, 0, 4_000 };
        List<String> city = List.of("B10", "B27", "B35", "B32");
        Map<String, Double> first = Map.of("B10", 44_000.0);
        for (double output : new double[] { 2_000, 20_000, 80_000 }) {
            for (List<String> dead : List.of(List.<String>of(), List.of("B27"))) {
                double[] rule = BuildingManager.waterFill(output, weight, owed);
                double[] share = rule.clone();
                BuildingManager.applyCityFirst(share, owed, weight, keys, dead, first, city);
                double pool = rule[0] + rule[1] + rule[2] + rule[3];
                String at = String.format(" (%,.0f points%s)", output, dead.isEmpty() ? "" : ", the dead wait");
                double left = pool;
                if (!dead.isEmpty()) {
                    close("the death care first: what it owes, or the pool" + at, share[1], Math.min(owed[1], pool), 1e-12);
                    left -= share[1];
                }
                double took = Math.min(44_000, left);
                assertTrue("the works take the points they are served first, or all that is left" + at, share[0] >= took * (1 - 1e-12));
                double[] before = rule.clone();
                BuildingManager.applyDeathCareFirst(before, owed, weight, keys, dead, city);
                assertTrue("...more than without it" + at, share[0] > before[0]);
                close("the city's sites together keep the share the rule gave them" + at, share[0] + share[1] + share[2] + share[3], pool, 1e-12);
                double[] w = { weight[0], weight[2], weight[3], dead.isEmpty() ? weight[1] : 0 };
                double[] o = { owed[0] - took, owed[2], owed[3], dead.isEmpty() ? owed[1] : 0 };
                double[] rest = BuildingManager.waterFill(Math.max(0, left - took), w, o);
                close("what the works owe past those points shares the rest by the rule" + at, share[0], took + rest[0], 1e-9);
                close("...the university beside it" + at, share[2], rest[1], 1e-9);
                close("...and the schools" + at, share[3], rest[2], 1e-9);
                bits("the landlords' site keeps the rule's share, to the bit" + at, share[5], rule[5]);
                double[] none = rule.clone();
                BuildingManager.applyCityFirst(none, owed, weight, keys, dead, Map.of(), city);
                assertTrue("with no works served first the death care's split, to the bit" + at, same(none, before));
            }
        }
        // Two kinds of fresh works and a desalination plant, in that order, then the sea first: { short, fresh water left, how many of each }.
        long[] on = { 2, 2, 3 }, onSeaFirst = { 1, 2 };
        double[] each = { 60_000, 20_000, 60_000 }, eachSeaFirst = { 60_000, 60_000 };
        boolean[] sea = { false, false, true }, seaFirst = { true, false };
        long[][] due = {
            { 20_000, 10_000, 1, 0, 1 }, { 20_000, 30_000, 1, 0, 0 }, { 100_000, 70_000, 2, 0, 1 }, { 150_000, 130_000, 2, 1, 1 },
            { 150_000, 145_000, 2, 2, 1 }, { 400_000, 1_000_000, 2, 2, 3 }, { 100_000, 0, 0, 0, 2 }, { 1, 1_000_000, 1, 0, 0 }, { 0, 1_000_000, 0, 0, 0 } };
        for (long[] d : due) {
            long[] n = BuildingManager.worksToCover(d[0], d[1], on, each, sea);
            assertTrue(String.format("short %,d with %,d of fresh water left: %d and %d of the two fresh kinds, %d on the sea", d[0], d[1], d[2], d[3], d[4]),
                    n[0] == d[2] && n[1] == d[3] && n[2] == d[4]);
        }
        assertTrue("the sea's first in the order takes none of the fresh water: 100,000 short, 30,000 left, one of each",
                java.util.Arrays.equals(BuildingManager.worksToCover(100_000, 30_000, onSeaFirst, eachSeaFirst, seaFirst), new long[] { 1, 1 }));
        assertTrue("a kind that would treat none is passed over, and takes none of it",
                java.util.Arrays.equals(BuildingManager.worksToCover(100_000, 30_000, new long[] { 4, 1 }, new double[] { 0, 60_000 }, new boolean[2]), new long[] { 0, 1 }));
    }

    /* ============================ 2. THE SHORT TOWN, CAUSED ============================ */

    /**
     * WaterStaffCheck's town, on its founding wells with two Pulp Mills'
     * draw, its builder off so nothing is ordered but by this fixture's
     * hand: `plants` Water Treatment Plants of the city's on site beside
     * OTHERS, and the landlords' HOUSES.
     */
    static Game town(Path root, String name, int plants) {
        Game g = WaterStaffCheck.town(root, name);
        g.getAutoBuilder().setOn(false, null);
        order(g, () -> {
            for (String[] o : OTHERS) g.buildStack(template(g, o[0]), Integer.parseInt(o[1]), false);
            if (plants > 0) g.buildStack(template(g, PLANT), plants, false);
            g.getEconomyManager().setSectorCash(Sectors.REAL_ESTATE, g.getEconomyManager().getSectorCash(Sectors.REAL_ESTATE) + 1e6);
            g.buildFor(g.getSectorInvestor(Sectors.REAL_ESTATE), template(g, HOUSE), HOUSES);
        });
        return g;
    }

    /** Orders past what the town's treasury buys, on money of the fixture's. */
    static void order(Game g, Runnable orders) {
        quietly(() -> {
            g.setCashForTest(WaterStaffCheck.MILLS_CASH);
            orders.run();
            g.setCashForTest(Founding.WEALTHY_CASH);
        });
    }

    /** The sites' month with the builders' every post filled: the fixture's orders are a month old at most, and the posts they offer are struck at the month. */
    static double crews(Game g) { return g.getBuildingOutputAtEveryPost(); }

    static double served(Game g) { return g.getServicesManager().getUtilitiesHandler().getWaterServed(); }

    /** The city's points a month by the rule: its sites' shares together, which its first sites are served out of. */
    static double pool(BuildingManager bm, BuildingManager.Plan p) {
        double pool = 0;
        for (String k : bm.citySiteKeys()) pool += p.ruleOf(k);
        return pool;
    }

    static void shortTown(Game without, Game with) {
        out.println("\n--- 2. the short town, caused: under half its water served, a works on site among the city's others ---");
        BuildingManager bm = with.getBuildingManager();
        UtilitiesHandler u = with.getServicesManager().getUtilitiesHandler();
        BuildingManager.Plan p = bm.plan(crews(with));
        out.printf("  %,d people; %,.0f units made of %,.0f asked, %.1f%% served; the sites' month %,.0f points, the city's part %,.0f%n",
                with.getPopulationManager().getPopulation(), (double) u.getWaterProduction(), (double) u.getWaterConsumption(), served(with) * 100,
                crews(with), pool(bm, p));
        assertTrue("fixture: under half the water asked is served", served(with) < .5);
        assertTrue("fixture: a Water Treatment Plant on site, the city's own", bm.underConstructionByName(PLANT) == 1 && bm.isCitySite(key(with, PLANT)));
        for (String[] o : OTHERS) assertTrue("fixture: beside it the city's own " + o[0], bm.underConstructionByName(o[0]) > 0 && bm.isCitySite(key(with, o[0])));
        assertTrue("fixture: and the landlords' Houses on site, not the city's", bm.siteKeysOnSite().contains(key(with, HOUSE)) && !bm.isCitySite(key(with, HOUSE)));
        assertTrue("fixture: one plant would cover what is short", BuildAdvice.unit(with, WaterStaffCheck.WATER, template(with, PLANT)) >= bm.waterShortNow());
        assertTrue("fixture: the twins stand alike", with.getMonth() == without.getMonth()
                && Double.doubleToLongBits(served(with)) == Double.doubleToLongBits(served(without)) && crews(with) == crews(without));
    }

    /* ============================ 3. BEFORE AND WITH ============================ */

    static void beforeAndWith(Game without, Game with) {
        out.println("\n--- 3. before the rule and with it, the same month: only the city's sites move ---");
        BuildingManager a = without.getBuildingManager(), b = with.getBuildingManager();
        String plant = key(with, PLANT), houses = key(with, HOUSE), uni = key(with, UNIVERSITY);
        double output = crews(with);
        BuildingManager.Plan pa = a.plan(output), pb = b.plan(output);
        double[] rule = b.siteShares(output);
        double pool = pool(b, pb);
        out.printf("  the month's %,.0f points: the city's pool %,.1f; the works owes %,.0f, the rule gives it %,.1f (%.0f%% of the pool)%n",
                output, pool, pb.owedOf(plant), pb.ruleOf(plant), 100 * pb.ruleOf(plant) / pool);
        assertTrue("without the rule no works is served first", a.waterFirst().isEmpty() && pa.waterFirst.isEmpty() && pa.line() == null);
        assertTrue("...every share is its crew-rule share", same(pa.share, rule));
        assertTrue("...the city's order the stacks'", a.cityOrder().equals(a.citySiteKeys()));
        assertTrue("with it, the works is served first, and all it owes", b.waterFirst().keySet().equals(java.util.Set.of(plant))
                && b.waterFirst().get(plant) == pb.owedOf(plant) && pb.waterFirst.equals(b.waterFirst()));
        close("...and takes what it owes, or the city's pool if less", pb.shareOf(plant), Math.min(pb.owedOf(plant), pool), 1e-12);
        assertTrue("...more than twice the rule's share", pb.shareOf(plant) > 2 * pb.ruleOf(plant));
        double cityAfter = 0;
        for (String k : b.citySiteKeys()) cityAfter += pb.shareOf(k);
        close("the city's sites together keep the rule's share", cityAfter, pool, 1e-12);
        bits("the landlords' site's share is the rule's", pb.shareOf(houses), pb.ruleOf(houses));
        bits("...and the same as in the town without it", pb.shareOf(houses), pa.shareOf(houses));
        assertTrue("the city's order has the works at its top", b.cityOrder().get(0).equals(plant) && !a.citySiteKeys().get(0).equals(plant));
        assertTrue("...which the page's arrows may move, so it is not one of the order's first", b.cityOrderFirst() == 0);
        assertTrue("the plan's line says so, for the page", pb.line() != null && pb.line().startsWith(BuildingManager.WATER_FIRST));
        out.println("  " + pb.line());

        // ONE WAIT: the works at the city's pace, every other city site behind it and then by the rule, the landlords' the rule's.
        double at = with.getBuildingOutputAtEveryPost(), total = 0, cityWeight = 0;
        for (String k : b.siteKeysOnSite()) {
            BuildingsStacks s = b.stackOfKey(k);
            double w = BuildingManager.weightOf(s.getBuilding(), s.getUnderConstruction());
            total += w;
            if (b.isCitySite(k)) cityWeight += w;
        }
        double pace = at * cityWeight / total, works = pb.owedOf(plant);
        BuildingsStacks u = b.stackOfKey(uni);
        close("the one wait: the works' months are what it owes over the city's pace", with.siteMonths(plant), works / pace, 1e-9);
        close("...the universities', the works' at that pace and then their own by the rule", with.siteMonths(uni),
                works / pace + pb.owedOf(uni) * total / (at * BuildingManager.weightOf(u.getBuilding(), u.getUnderConstruction())), 1e-9);
        bits("...the landlords' the rule's in both towns", with.siteMonths(houses), without.siteMonths(houses));
        out.printf("  the works' wait: %,.1f months with the rule, %,.1f without%n", with.siteMonths(plant), without.siteMonths(plant));
        assertTrue("...under half of what it is without it", with.siteMonths(plant) * 2 < without.siteMonths(plant));
        out.printf("  a University's quote: %,.1f months with the rule, %,.1f without%n",
                with.quoteCityMonths(template(with, UNIVERSITY), 1), without.quoteCityMonths(template(without, UNIVERSITY), 1));
        assertTrue("another University's quote waits behind it", with.quoteCityMonths(template(with, UNIVERSITY), 1) > without.quoteCityMonths(template(without, UNIVERSITY), 1));
    }

    /** ...and a first works' quote before it is ordered, which the auto-builder sizes the order by, is the wait it then has. */
    static void theQuote(Path root) {
        Game g = town(root, "quote", 0);
        BuildingManager bm = g.getBuildingManager();
        assertTrue("fixture: short of water with no works on site", bm.waterShortNow() > 0 && !bm.siteKeysOnSite().contains(key(g, PLANT)) && bm.waterFirst().isEmpty());
        java.util.function.Supplier<WaterSettled> hook = g::getWaterSettled;
        double quote = g.quoteCityMonths(template(g, PLANT), 1);
        double behind = bm.siteUnitMonthsAfter(template(g, UNIVERSITY), 1, crews(g), template(g, PLANT), 1, template(g, PLANT).getConstructionPoints());
        bm.setWater(null);
        double without = g.quoteCityMonths(template(g, PLANT), 1);
        bm.setWater(hook);
        order(g, () -> g.buildStack(template(g, PLANT), 1, false));
        out.printf("  a first works' quote: %,.1f months with the rule, %,.1f without; its wait once ordered %,.1f%n", quote, without, g.siteMonths(key(g, PLANT)));
        assertTrue("a first works' quote is under half of what it is without the rule", quote * 2 < without);
        close("...and the wait it then has", g.siteMonths(key(g, PLANT)), quote, 1e-9);
        close("...as the first University's, were a works ordered, is the one it then has", bm.siteUnitMonths(template(g, UNIVERSITY), 1, crews(g)), behind, 1e-9);
    }

    /**
     * The order a quote is timed in is the one the order is then placed in (REV-SW2, P1-2): `quoted`, of which one stands and
     * none is on site, or (`stands` false) none of either, beside `other` on site. `depot` as well: the builders' own goes first.
     */
    static void placed(Path root, String name, String quoted, boolean stands, String other, boolean depot) {
        Game g = town(root, name, 0);
        order(g, () -> {
            if (stands) g.buildStack(template(g, quoted), 1, true);
            g.buildStack(template(g, other), 1, false);
            if (depot) {
                g.buildStack(template(g, "Penitentiary"), 6, false);
                g.getEconomyManager().setSectorCash(Sectors.CONSTRUCTION, g.getEconomyManager().getSectorCash(Sectors.CONSTRUCTION) + 1e6);
                g.buildFor(g.getSectorInvestor(Sectors.CONSTRUCTION), template(g, "Construction Depot"), 1);
            }
        });
        BuildingManager bm = g.getBuildingManager();
        String q = key(g, quoted), o = key(g, other);
        if (depot) bm.setBuildersCouldStaff((t, n) -> true);
        boolean water = BuildingManager.treatsWater(template(g, quoted));
        // Short of a third of what one of either kind treats, with fresh water for it; or the dead waiting on death care of two kinds.
        double[] units = { 20_000 }, fresh = { 100_000 }, each = { 60_000 };
        bm.setWater(water ? fixed(g, units, fresh, each) : null);
        if (!water) bm.setUnburied(() -> 100);
        String at = " (" + quoted + (stands ? " standing before " : " new after ") + other + (depot ? ", a depot first)" : ")");
        assertTrue("fixture: the one on site alone is served first" + at, !bm.citySiteKeys().contains(q) && (depot ? bm.firstGroup().size() == 1 : bm.firstGroup().isEmpty())
                && (water ? bm.waterFirst().keySet() : new java.util.HashSet<>(bm.deathCareFirst())).equals(java.util.Set.of(o)));
        double points = template(g, quoted).getConstructionPoints(), output = crews(g);
        double quote = g.quoteCityMonths(template(g, quoted), 1);
        double behind = bm.siteUnitMonthsAfter(template(g, other), 1, output, template(g, quoted), 1, points);
        double university = bm.siteUnitMonthsAfter(template(g, UNIVERSITY), 1, output, template(g, quoted), 1, points);
        order(g, () -> g.buildStack(template(g, quoted), 1, false));
        List<String> first = water ? new ArrayList<>(bm.waterFirst().keySet()) : bm.deathCareFirst();
        assertTrue("placed, the one whose stack stands first is first" + at, water ? first.equals(List.of(stands ? q : o)) : first.equals(stands ? List.of(q, o) : List.of(o, q)));
        close("...its wait is the quote" + at, g.siteMonths(q), quote, 1e-9);
        close("...the other's the one it was said to have" + at, bm.siteUnitMonths(template(g, other), 1, output), behind, 1e-9);
        close("...and the University's" + at, bm.siteUnitMonths(template(g, UNIVERSITY), 1, output), university, 1e-9);
    }

    static void oneOrder(Path root) {
        String cem = DeathCareFirstCheck.CEMETERY, crem = "Crematorium";
        placed(root, "order-fresh", PLANT, true, DESAL, false);
        placed(root, "order-fresh-new", PLANT, false, DESAL, false);
        placed(root, "order-sea", DESAL, true, PLANT, false);
        placed(root, "order-fresh-depot", PLANT, true, DESAL, true);
        placed(root, "order-sea-new-depot", DESAL, false, PLANT, true);
        placed(root, "order-dead", cem, true, crem, false);
    }

    /** A works added to a site he is cancelling: not served first, quoted or placed (REV-SW2-C, P3-4); nor one that would add nothing, beside a power plant at its build time's pace. */
    static void cancelled(Path root) {
        Game g = town(root, "cancelled", 1);
        BuildingManager bm = g.getBuildingManager();
        String plant = key(g, PLANT);
        BuildingsTemplate works = template(g, PLANT), uni = template(g, UNIVERSITY);
        g.cancelSite(plant, true);
        double output = crews(g), quote = bm.cityOrderWait(works, 1, output);
        double behind = bm.siteUnitMonthsAfter(uni, 1, output, works, 1, works.getConstructionPoints());
        order(g, () -> g.buildStack(works, 1, false));
        assertTrue("a works added to a site being cancelled: the site is still being cancelled, and none goes first",
                bm.getControl().isCancelling(plant) && bm.stackOfKey(plant).getUnderConstruction() == 2 && bm.waterShortNow() > 0 && bm.waterFirst().isEmpty());
        close("...its wait is the quote", bm.siteMonths(plant, output), quote, 1e-9);
        close("...the University's the one it was said to have", bm.siteUnitMonths(uni, 1, output), behind, 1e-9);

        Game h = town(root, "nothing", 0);
        BuildingManager hm = h.getBuildingManager();
        order(h, () -> h.buildStack(template(h, FARM), 1, false));
        hm.setWater(fixed(h, new double[] { 20_000 }, new double[] { 0 }, new double[] { 60_000 }));
        double large = output, cap = template(h, FARM).getConstructionPoints() / (double) template(h, FARM).buildMonths();
        for (int k = 0; k < 40 && hm.plan(large).shareOf(key(h, FARM)) < cap * (1 - 1e-9); k++) large *= 2;
        large *= 2;
        assertTrue("fixture: a month in which a Wind Farm on site is worked at its build time's pace", Math.abs(hm.plan(large).shareOf(key(h, FARM)) - cap) <= 1e-9 * cap);
        double none = hm.cityOrderWait(template(h, PLANT), 1, large);
        order(h, () -> h.buildStack(template(h, PLANT), 1, false));
        assertTrue("a fresh works ordered with no fresh water left does not go first", hm.waterShortNow() > 0 && hm.waterFirst().isEmpty());
        close("...and its wait is the quote, a Wind Farm beside it at its build time's pace", hm.siteMonths(key(h, PLANT), large), none, 1e-9);
    }

    /** A works whose ground needs preparing (ET2): its preparation is served first with it, quoted as placed (REV-SW2-C, P3-2). */
    static void prepared(Path root) {
        for (int standing = 0; standing <= 1; standing++) {
            Game g = town(root, "prepared" + standing, standing);
            BuildingManager bm = g.getBuildingManager();
            BuildingsTemplate works = template(g, PLANT), uni = template(g, UNIVERSITY);
            String at = standing == 0 ? " (the first)" : " (beside one on site that covers the shortage)", plant = key(g, PLANT);
            bm.setWater(fixed(g, new double[] { 20_000 }, new double[] { 100_000 }, new double[] { 60_000 }));
            double output = crews(g), prep = .2 * works.getConstructionPoints(), points = works.getConstructionPoints() + prep;
            double quote = bm.cityOrderWait(works, 1, prep, output), behind = bm.siteUnitMonthsAfter(uni, 1, output, works, 1, points);
            double first = standing == 0 ? 0 : bm.siteUnitMonthsAfter(works, 1, output, works, 1, points);
            order(g, () -> {
                g.buildStack(works, 1, false);
                bm.addPreparation(works, prep);
            });
            close("fixture: a works on unprepared ground, its preparation served first with it" + at, bm.waterFirst().getOrDefault(plant, 0.0), points, 1e-12);
            close("...its wait is the quote" + at, bm.siteMonths(plant, output), quote, 1e-9);
            close("...the University's the one it was said to have" + at, bm.siteUnitMonths(uni, 1, output), behind, 1e-9);
            if (standing > 0) close("...and the first works' on site" + at, bm.siteUnitMonths(works, 1, output), first, 1e-9);
        }
        // Three ordered, of which one covers the shortage: without a piece of equipment (R1e), and a shell of three restarted.
        for (boolean shell : new boolean[] { false, true }) {
            Game g = town(root, shell ? "shell" : "left-off", 0);
            BuildingManager bm = g.getBuildingManager();
            BuildingsTemplate works = template(g, PLANT), uni = template(g, UNIVERSITY);
            order(g, () -> g.buildStack(works, 1, true));
            bm.setWater(fixed(g, new double[] { 20_000 }, new double[] { 100_000 }, new double[] { 60_000 }));
            Fitout fit = Fitout.without(works, List.of(works.getEquipment().get(0).getId()));
            double output = crews(g), points = works.getConstructionPoints(), done = .3 * points, owed = shell ? 3 * points - done : 3 * fit.points();
            String at = shell ? " (a shell of three restarted)" : " (three without a piece of equipment)", plant = key(g, PLANT);
            double quote = shell ? bm.restartWait(works, 3, owed, output) : bm.cityOrderWait(works, 3, -3 * fit.pointsLeftOff(), output);
            double behind = shell ? 0 : bm.siteUnitMonthsAfter(uni, 1, output, works, 3, owed);
            if (shell) bm.getStack(works).resumeShell(3, done, 0);
            else bm.addStack(works, 3, false, fit);
            bm.bookContract(works, "City", 0, 1e6, 0, 0);
            assertTrue("fixture: less owed than the buildings' own points" + at, owed < 3 * points && Math.abs(bm.plan(output).owedOf(plant) - owed) <= 1e-9 * owed);
            close("the first of them goes first, at its own points" + at, bm.waterFirst().getOrDefault(plant, 0.0), shell ? points - done : fit.points(), 1e-12);
            close("...the site's wait is the quote" + at, bm.siteMonths(plant, output), quote, 1e-9);
            if (!shell) close("...the University's the one it was said to have" + at, bm.siteUnitMonths(uni, 1, output), behind, 1e-9);
        }
    }

    /** A power plant with a build time no crew beats (PW2), known from the founding: 36 months. */
    static final String FARM = "Wind Farm";

    /** A power plant's quote keeps its build time's floor (PW2) whoever times it: the works served first, the player's order, the dead, or a depot (REV-SW2-C, P1). */
    static void theFloor(Path root) {
        out.println("\n--- 3b. the site clock keeps the build-time floor after an order (SW4) ---");
        String[] hands = { "beside the works", "in the player's order", "behind the dead", "behind a depot", "by the crews' rule" };
        for (int hand = 0; hand < hands.length; hand++) {
            String at = " (" + hands[hand] + ")", cem = DeathCareFirstCheck.CEMETERY;
            Game g = town(root, "floor" + hand, hand == 0 || hand == 1 ? 1 : 0);
            BuildingManager bm = g.getBuildingManager();
            String plant = key(g, PLANT), q = key(g, FARM);
            BuildingsTemplate farm = template(g, FARM), uni = template(g, UNIVERSITY);
            if (hand == 4) bm.setWater(null);
            if (hand == 1) g.moveSite(plant, 1);
            if (hand == 2) {
                order(g, () -> g.buildStack(template(g, cem), 1, false));
                bm.setWater(null);
                bm.setUnburied(() -> 100);
            }
            if (hand == 3) {
                order(g, () -> {
                    g.buildStack(template(g, "Penitentiary"), 6, false);
                    g.getEconomyManager().setSectorCash(Sectors.CONSTRUCTION, g.getEconomyManager().getSectorCash(Sectors.CONSTRUCTION) + 1e6);
                    g.buildFor(g.getSectorInvestor(Sectors.CONSTRUCTION), template(g, "Construction Depot"), 1);
                });
                bm.setBuildersCouldStaff((t, n) -> true);
                bm.setWater(null);
            }
            assertTrue("fixture: the city's sites timed by it" + at, hand == 0 ? bm.waterFirst().keySet().equals(java.util.Set.of(plant))
                    : hand == 1 ? bm.getControl().isPrioritySet() : hand == 2 ? bm.deathCareFirst().equals(List.of(key(g, cem)))
                    : hand == 3 ? bm.firstGroup().size() == 1 : bm.waterFirst().isEmpty() && bm.firstGroup().isEmpty() && !bm.getControl().isPrioritySet());
            // A month of the crews large enough that they would stand one in under a third of its build time.
            int floor = farm.buildMonths();
            double output = crews(g), alone = Double.MAX_VALUE;
            for (int k = 0; k < 40 && alone >= floor / 3.0; k++) {
                output *= 2;
                farm.setBuildMonths(0);
                alone = bm.cityOrderWait(farm, 1, output);
                farm.setBuildMonths(floor);
            }
            assertTrue("fixture: the crews would stand one in under a third of its build time" + at, floor > 0 && alone > 0 && alone < floor / 3.0);
            double points = farm.getConstructionPoints(), quote = bm.cityOrderWait(farm, 1, output);
            order(g, () -> g.buildStack(farm, 1, false));
            double wait = bm.siteMonths(q, output);
            out.printf("  a Wind Farm%s: the crews' %.1f months, quoted %.1f, its wait once ordered %.1f%n", at, alone, quote, wait);
            assertTrue("fixture: it is on site" + at, bm.stackOfKey(q) != null && bm.stackOfKey(q).getUnderConstruction() == 1);
            assertTrue("a power plant is quoted no sooner than its build time" + at, quote >= floor);
            close("...and the wait it then has is the quote" + at, wait, quote, 1e-12);
            close("...its one building's that of the whole site" + at, bm.siteUnitMonths(farm, 1, output), wait, 1e-12);
            double second = bm.siteUnitMonthsAfter(farm, 1, output, farm, 1, points);
            double beside = bm.siteUnitMonthsAfter(farm, 1, output, uni, 1, uni.getConstructionPoints());
            assertTrue("with another University ordered, no sooner than its build time" + at, beside >= floor);
            order(g, () -> g.buildStack(farm, 1, false));
            assertTrue("...a second one ordered, the first opens no sooner than half of it: the site's pace is both's" + at, second >= floor / 2.0);
            close("...which is what it then waits" + at, bm.siteUnitMonths(farm, 1, output), second, 1e-9);
            close("...the second the whole of it" + at, bm.siteUnitMonths(farm, 2, output), bm.siteMonths(q, output), 1e-12);
        }
    }

    /** A capped plant leaves crews to the works: every quote reads the same cap as the rule (SW4). */
    static void cappedClock(Path root) {
        reviewCappedQueues();
        out.println("\n--- 3c. a capped site's crews are counted in the works' wait (SW4) ---");
        for (boolean player : new boolean[] { false, true }) {
            Game g = town(root, "cappedclock" + player, 1);
            BuildingManager bm = g.getBuildingManager();
            BuildingsTemplate farm = template(g, FARM), plant = template(g, PLANT), uni = template(g, UNIVERSITY);
            order(g, () -> g.buildStack(farm, 1, false));
            String water = key(g, PLANT), wind = key(g, FARM), at = player ? " (player's order)" : " (water first)";
            if (player) bm.getControl().setOrder(List.of(water, wind));
            double weights = 0;
            for (BuildingsStacks s : bm.getStacksUnderConstruction())
                weights += BuildingManager.weightOf(s.getBuilding(), s.getUnderConstruction());
            double output = 1.1 * BuildingManager.siteCap(bm.getStack(farm), 0) * weights / BuildingManager.weightOf(farm, 1);
            BuildingManager.Plan plan = bm.plan(output);
            assertTrue("fixture: a Wind Farm is held to its build time" + at,
                    plan.ruleOf(wind) <= BuildingManager.siteCap(bm.getStack(farm), 0)
                    && output * BuildingManager.weightOf(farm, 1) / (BuildingManager.weightOf(farm, 1) + BuildingManager.weightOf(plant, 1)) > plan.ruleOf(wind));
            // Water is first in either order and no other owner has this fixture's city share.
            close("the works' clock counts the capped site's released crews" + at,
                    bm.siteMonths(water, output), bm.getStack(plant).pointsOnSite() / plan.shareOf(water), 1e-10);
            double quote = bm.siteUnitMonthsAfter(plant, 1, output, uni, 1, uni.getConstructionPoints());
            order(g, () -> g.buildStack(uni, 1, false));
            close("its quote after another order is its clock once placed" + at,
                    quote, bm.siteUnitMonths(plant, 1, output), 1e-10);
        }
    }

    /** The auto-builder's before/after slip and WorksValue's prospective schedule read the same floor (SW4). */
    static void clockReaders(Path root) {
        out.println("\n--- 3d. the slip and the works' schedule read the same opening (SW4) ---");
        Game g = town(root, "clockreaders", 0);
        BuildingManager bm = g.getBuildingManager();
        bm.setWater(null);
        BuildingsTemplate farm = template(g, FARM), uni = template(g, UNIVERSITY), depot = template(g, "Construction Depot");
        order(g, () -> g.buildStack(farm, 1, false));
        String key = key(g, FARM);
        for (int k = 0; k < 12 && bm.siteMonths(key, g.getBuildingOutputAtEveryPost()) > farm.buildMonths(); k++)
            bm.addStack(depot, 1L << (k + 8), true);
        double output = g.getBuildingOutputAtEveryPost(), before = bm.siteUnitMonths(farm, 1, output);
        double after = bm.siteUnitMonthsAfter(farm, 1, output, uni, 1, uni.getConstructionPoints());
        assertTrue("fixture: the game's quoted output holds the Wind Farm to its build time", output > 0 && before == farm.buildMonths());
        java.util.Map<BuildingsTemplate, Long> site = java.util.Map.of(farm, 1L);
        long early = WorksValue.openByAfter(g, site, before - 1, uni, 1, uni.getConstructionPoints()).getOrDefault(farm, 0L);
        long due = WorksValue.openByAfter(g, site, before, uni, 1, uni.getConstructionPoints()).getOrDefault(farm, 0L);
        out.printf("  pendingDelay's clock: before %.3f, after %.3f, slip %.3f; WorksValue opens %d before the floor, %d at it%n",
                before, after, after - before, early, due);
        close("another order cannot make a floor-bound plant open sooner (the slip)", after, before, 1e-12);
        assertTrue("WorksValue's prospective schedule opens none before the floor and one at it", early == 0 && due == 1);
        order(g, () -> g.buildStack(farm, 2, false));
        site = java.util.Map.of(farm, 3L);
        double first = bm.siteUnitMonths(farm, 1, output), second = bm.siteUnitMonths(farm, 2, output), third = bm.siteUnitMonths(farm, 3, output);
        assertTrue("fixture: three capped units have a nonlinear completion schedule", third > first + 2 * (second - first) + 1e-9);
        long beforeThird = WorksValue.openBy(g, site, third - 1).getOrDefault(farm, 0L);
        long atThird = WorksValue.openBy(g, site, third).getOrDefault(farm, 0L);
        assertTrue("WorksValue's ordinary schedule reads the third unit's own clock", beforeThird == 2 && atThird == 3);
        double thirdAfter = bm.siteUnitMonthsAfter(farm, 3, output, uni, 1, uni.getConstructionPoints());
        long beforeAfter = WorksValue.openByAfter(g, site, thirdAfter - 1, uni, 1, uni.getConstructionPoints()).getOrDefault(farm, 0L);
        long atAfter = WorksValue.openByAfter(g, site, thirdAfter, uni, 1, uni.getConstructionPoints()).getOrDefault(farm, 0L);
        assertTrue("...and the prospective schedule does too", beforeAfter == 2 && atAfter == 3);
        out.printf("  three-unit clock %.3f / %.3f / %.3f; ordinary %d then %d, prospective %d then %d%n",
                first, second, third, beforeThird, atThird, beforeAfter, atAfter);
    }

    /* ============================ 4. THE WAIT ENDS ============================ */

    static void waitEnds(Game without, Game with) {
        out.println("\n--- 4. the wait ends: the works opens, the town is served all it asks, the rule is off ---");
        BuildingManager a = without.getBuildingManager(), b = with.getBuildingManager();
        String plant = key(with, PLANT), houses = key(with, HOUSE);
        BuildingManager.Plan first = b.plan(crews(with));
        double owed = first.owedOf(plant);
        int opened = 0, twinOpened = 0, acted = 0, shortMonths = 0, twinShort = 0;
        for (String[] o : OTHERS) OTHER_KEYS.add(key(with, o[0]));
        double given = 0, twinGiven = 0, otherWith = 0, otherWithout = 0, least = 1;
        boolean onEachMonth = true;
        for (int m = 1; m <= MONTHS && twinOpened == 0; m++) {
            if (opened == 0) onEachMonth &= !b.waterFirst().isEmpty();
            if (served(without) < 1) twinShort++;
            if (served(with) < 1) { shortMonths++; least = Math.min(least, served(with)); }
            month(without);
            month(with);
            if (opened == 0 && b.getLastPlan() != null && !b.getLastPlan().waterFirst.isEmpty()) acted++;
            if (m == 1) {
                bits("the first month built the landlords' Houses as the town without it did",
                        b.stackOfKey(houses).getLastApplied(), a.stackOfKey(houses).getLastApplied());
                given = b.stackOfKey(plant).getLastApplied();
                twinGiven = a.stackOfKey(plant).getLastApplied();
                BuildingManager.Plan applied = b.getLastPlan();
                double all = 0;
                if (applied != null) for (String k : applied.keys) if (k.equals(plant) || OTHER_KEYS.contains(k)) all += applied.ruleOf(k);
                assertTrue("...the works took the city's whole month of the crews", given > 0 && Math.abs(given - all) <= 1e-9 * all);
                close("...and in the town without it the crews' rule's share of it", a.stackOfKey(plant).getLastApplied(),
                        applied == null ? Double.NaN : applied.ruleOf(plant), 1e-9);
            }
            if (opened == 0 && b.countByName(PLANT) > 0) {
                opened = m;
                for (String[] o : OTHERS) {
                    otherWith += built(with, o[0], Integer.parseInt(o[1]));
                    otherWithout += built(without, o[0], Integer.parseInt(o[1]));
                }
            }
            if (a.countByName(PLANT) > 0) twinOpened = m;
        }
        out.printf("  with the rule the works opened in month %d (%d of them its), short %d months, %.1f%% served at the least; without it in month %s, short %d months%n",
                opened, acted, shortMonths, least * 100, twinOpened == 0 ? "none of " + MONTHS : "" + twinOpened, twinShort);
        out.printf("  that month the city's other sites had %,.0f points with it and %,.0f without; the works owed %,.0f%n", otherWith, otherWithout, owed);
        int bound = (int) Math.ceil(owed / given) + 1;
        assertTrue("with the rule the works opens", opened > 0);
        assertTrue("...within the months its points take at the first month's pace, and one more (" + bound + ")", opened > 0 && opened <= bound);
        assertTrue("...the rule on each of them", onEachMonth && acted == opened);
        // The twin's works has its crew's share of the month, which grows as the sites beside it finish: no longer than at the first month's.
        int twinBound = twinGiven > 0 ? (int) Math.ceil(owed / twinGiven) + 1 : 0;
        assertTrue("without it the works opens too, half as long again after, or later", twinOpened > 0 && twinOpened * 2 >= opened * 3);
        assertTrue("...within the months its points take at the first month's crew-rule share, and one more (" + twinBound + ", under the " + MONTHS + " played)",
                twinOpened > 0 && twinOpened <= twinBound && twinBound < MONTHS);
        assertTrue("...short all the while", twinOpened > 0 && twinShort == twinOpened);
        assertTrue("with it the town is short no month after the one it opened in", shortMonths == opened);
        assertTrue("the city's other sites are behind the twin's by no more than the works' points", otherWith < otherWithout && otherWithout - otherWith <= owed);
        assertTrue("with water served no works goes first", served(with) >= 1 && b.waterFirst().isEmpty());
        month(with);
        assertTrue("...and the month's advance applied no plan", b.getLastPlan() == null);
    }

    static final List<String> OTHER_KEYS = new ArrayList<>();

    /** The points built of `n` of these ordered: those finished, and what is in the one being built. */
    static double built(Game g, String name, int n) {
        BuildingsStacks s = g.getBuildingManager().stackOfKey(key(g, name));
        return (n - s.getUnderConstruction()) * (double) template(g, name).getConstructionPoints() + s.getConstructionProgress();
    }

    /* ============================ 5. THE PLAYER'S ORDER ============================ */

    static void playersOrder(Path root) {
        out.println("\n--- 5. the player's order is his: no works goes first while he has set one ---");
        Game g = town(root, "ordered", 1);
        BuildingManager bm = g.getBuildingManager();
        String plant = key(g, PLANT);
        assertTrue("fixture: water is short and the works goes first before he sets an order", bm.waterFirst().containsKey(plant));
        List<String> mine = new ArrayList<>(bm.citySiteKeys());
        mine.remove(plant);
        java.util.Collections.reverse(mine);
        mine.add(plant);
        bm.getControl().setOrder(mine);
        assertTrue("an order with the works at its bottom: no works goes first", bm.waterFirst().isEmpty());
        assertTrue("...and the city's order is his, exactly", bm.cityOrder().equals(mine));
        // The town's month, and one that gives the rest of the order something.
        for (double output : new double[] { crews(g), 4.0 * template(g, UNIVERSITY).getConstructionPoints() }) {
            BuildingManager.Plan p = bm.plan(output);
            double left = pool(bm, p);
            boolean his = true;
            for (String k : mine) {
                double give = Math.max(0, Math.min(p.owedOf(k), left));
                his &= Math.abs(p.shareOf(k) - give) <= 1e-9 * Math.max(1, give);
                left -= give;
            }
            assertTrue(String.format("...the crews top down in it (%,.0f points), the works last", output), his);
            assertTrue("...and the page says nothing of the works", p.line() == null);
        }
        java.util.function.Supplier<WaterSettled> hook = g::getWaterSettled;
        double waits = g.siteMonths(plant);
        bm.setWater(null);
        bits("the works' wait in his order is the one without the rule, to the bit", waits, g.siteMonths(plant));
        bm.setWater(hook);
        g.resetSiteOrder();
        assertTrue("back at the crews' rule the works goes first again", bm.waterFirst().containsKey(plant));

        List<String> shown = bm.cityOrder();
        assertTrue("an arrow moves the works from the top the rule gave it", shown.get(0).equals(plant) && g.moveSite(plant, 1));
        List<String> moved = new ArrayList<>(shown);
        moved.remove(0);
        moved.add(1, plant);
        assertTrue("...the order is then the player's, the works second in it", bm.getControl().isPrioritySet() && bm.cityOrder().equals(moved));
        assertTrue("...and no works goes first", bm.waterFirst().isEmpty() && bm.plan(crews(g)).waterFirst.isEmpty());
        g.resetSiteOrder();
        assertTrue("back at the crews' rule the order is the one shown before", bm.cityOrder().equals(shown));
        g.cancelSite(plant, true);
        assertTrue("a works he is cancelling does not go first", bm.waterFirst().isEmpty());
        assertTrue("...so the plan is the rule's to the bit", same(bm.plan(crews(g)).share, bm.siteShares(crews(g))));
        g.cancelSite(plant, false);
        assertTrue("...and one he keeps does", bm.waterFirst().containsKey(plant));
    }

    /* ============================ 6. ONLY WHAT THE SHORTAGE NEEDS ============================ */

    static void onlyTheShortage(Path root) {
        out.println("\n--- 6. only what the shortage needs: the buildings that would cover it, and none that would add nothing ---");
        Game g = town(root, "three", 3);
        BuildingManager bm = g.getBuildingManager();
        String plant = key(g, PLANT);
        double one = template(g, PLANT).getConstructionPoints();
        double adds = BuildAdvice.unit(g, WaterStaffCheck.WATER, template(g, PLANT));
        out.printf("  short %,.0f units a month; one plant would add %,.0f; three on site owe %,.0f points%n", bm.waterShortNow(), adds, bm.plan(crews(g)).owedOf(plant));
        assertTrue("fixture: one of the three covers what is short", bm.underConstructionByName(PLANT) == 3 && adds >= bm.waterShortNow());
        close("the first is served first, and no more", bm.waterFirst().getOrDefault(plant, 0.0), one, 1e-12);
        double output = 4 * one;
        BuildingManager.Plan p = bm.plan(output);
        double pool = pool(bm, p);
        assertTrue("fixture: a month of the crews' that would build more than one", pool > one);
        double restOfPool = pool - one, wp = crew(one, 3), rest = 0;
        List<Double> w = new ArrayList<>(), o = new ArrayList<>();
        for (String k : bm.citySiteKeys()) {
            BuildingsStacks s = bm.stackOfKey(k);
            w.add(BuildingManager.weightOf(s.getBuilding(), s.getUnderConstruction()));
            o.add(p.owedOf(k) - (k.equals(plant) ? one : 0));
            if (k.equals(plant)) rest = w.size() - 1;
        }
        double[] fill = BuildingManager.waterFill(restOfPool, w.stream().mapToDouble(x -> x).toArray(), o.stream().mapToDouble(x -> x).toArray());
        close("...of which the other two take their crews' share of the rest", p.shareOf(plant), one + fill[(int) rest], 1e-9);
        // Short by one and a half of what one adds: two of the three.
        double[] units = { 1.5 * adds }, fresh = { 100 * adds }, more = { adds };
        bm.setWater(fixed(g, units, fresh, more));
        close("short by one and a half of what one adds, two go first", bm.waterFirst().getOrDefault(plant, 0.0), 2 * one, 1e-12);
        units[0] = 10 * adds;
        close("short by ten of it, the three on site", bm.waterFirst().getOrDefault(plant, 0.0), 3 * one, 1e-12);
        fresh[0] = 1.5 * adds;
        close("...with fresh water for one and a half of them, two", bm.waterFirst().getOrDefault(plant, 0.0), 2 * one, 1e-12);
        fresh[0] = 0;
        assertTrue("...and with none, none", bm.waterFirst().isEmpty());
        fresh[0] = 100 * adds;
        more[0] = 0;
        assertTrue("a works that would add nothing does not go first (nobody to staff it, no fresh water left it)", bm.waterFirst().isEmpty());
        assertTrue("...so the plan is the rule's to the bit", same(bm.plan(crews(g)).share, bm.siteShares(crews(g))));
        // ...and Game's own reading of it: the land's fresh water spent, a plant adds none.
        Game h = town(root, "spent", 1);
        assertTrue("fixture: the works goes first while there is fresh water for it", h.getBuildingManager().waterFirst().containsKey(plant));
        h.getServicesManager().getUtilitiesHandler().setFreshCap(0);
        assertTrue("the land's fresh water spent between two months moves nothing", h.getBuildingManager().waterFirst().containsKey(plant));
        h.settleWater();
        assertTrue("with the land's fresh water spent one more plant adds nothing", !(BuildAdvice.unit(h, WaterStaffCheck.WATER, template(h, PLANT)) > 0));
        assertTrue("...and, the month settled, does not go first, short as the town is", h.getBuildingManager().waterShortNow() > 0 && h.getBuildingManager().waterFirst().isEmpty());
        oneLimit(root);
    }

    /** The fresh works on site share one limit: what one takes of it the next does not add (REV-SW2, P1-3). */
    static void oneLimit(Path root) {
        Game g = town(root, "limit", 2);
        order(g, () -> g.buildStack(template(g, DESAL), 1, false));
        BuildingManager bm = g.getBuildingManager();
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        String plant = key(g, PLANT), desal = key(g, DESAL);
        double one = template(g, PLANT).getConstructionPoints(), sea = template(g, DESAL).getConstructionPoints(), units = bm.waterShortNow();
        u.setFreshCap(u.getFreshNameplate() * u.getAverageUtilityFill() + units / 2);
        g.settleWater();
        WaterSettled now = g.getWaterSettled();
        out.printf("  short %,.0f units, %,.0f of fresh water left; one fresh plant would treat %,.0f, one on the sea %,.0f%n",
                now.shortUnits, now.freshLeft, now.treats(template(g, PLANT)), now.treats(template(g, DESAL)));
        assertTrue("fixture: two fresh plants on site and a desalination plant after them; the fresh water left is half of what is short, under what one treats",
                bm.underConstructionByName(PLANT) == 2 && bm.underConstructionByName(DESAL) == 1 && bm.citySiteKeys().indexOf(plant) < bm.citySiteKeys().indexOf(desal)
                        && Math.abs(now.freshLeft - units / 2) <= 1e-9 * units && now.treats(template(g, PLANT)) > now.freshLeft && now.treats(template(g, DESAL)) >= units / 2);
        Map<String, Double> due = Map.of(plant, one, desal, sea);
        assertTrue("one fresh plant goes first, which treats all the fresh water left, and the desalination plant for the rest", bm.waterFirst().equals(due));
        double output = one;
        while (pool(bm, bm.plan(output)) < 1.1 * (one + sea)) output += one / 8;
        BuildingManager.Plan p = bm.plan(output);
        double pool = pool(bm, p);
        out.printf("  the month's %,.0f points, the city's pool %,.0f: the fresh plants %,.0f, the desalination plant %,.0f%n", output, pool, p.shareOf(plant), p.shareOf(desal));
        assertTrue("fixture: a month that builds one of each, and not the desalination plant as well were both fresh plants first", pool > one + sea && pool < 2 * one + sea);
        List<Double> w = new ArrayList<>(), o = new ArrayList<>();
        int at = 0;
        for (String k : bm.citySiteKeys()) {
            BuildingsStacks s = bm.stackOfKey(k);
            w.add(BuildingManager.weightOf(s.getBuilding(), s.getUnderConstruction()));
            o.add(p.owedOf(k) - due.getOrDefault(k, 0.0));
            if (k.equals(plant)) at = w.size() - 1;
        }
        double[] fill = BuildingManager.waterFill(pool - one - sea, w.stream().mapToDouble(x -> x).toArray(), o.stream().mapToDouble(x -> x).toArray());
        close("the month gives the desalination plant all it owes", p.shareOf(desal), p.owedOf(desal), 1e-12);
        close("...and the fresh plants one's points first, the second's by the crews' rule of the rest", p.shareOf(plant), one + fill[at], 1e-9);
        // The finding's own figures.
        double[] twenty = { 20_000 }, ten = { 10_000 }, each = { 60_000 };
        bm.setWater(fixed(g, twenty, ten, each));
        assertTrue("20,000 units short with 10,000 of fresh water left: one of the two fresh plants, and the desalination plant", bm.waterFirst().equals(due));
        ten[0] = 30_000;
        assertTrue("...with 30,000 left the one fresh plant covers it alone", bm.waterFirst().equals(Map.of(plant, one)));
        bm.setWater(g::getWaterSettled);
    }

    /** A month that settled `units[0]` short with `fresh[0]` of fresh water left, where one more works of any kind would treat `each[0]`. */
    static java.util.function.Supplier<WaterSettled> fixed(Game g, double[] units, double[] fresh, double[] each) {
        Map<Integer, Double> treats = new java.util.LinkedHashMap<>();
        return () -> {
            for (String name : new String[] { PLANT, DESAL }) treats.put(template(g, name).getId(), each[0]);
            return new WaterSettled(units[0], .4, fresh[0], treats);
        };
    }

    /* ============================ 7. ONE PRIORITY ============================ */

    static void onePriority(Path root) {
        out.println("\n--- 7. one priority with the other two: the dead, the builders' depots, then the works ---");
        Game g = town(root, "dead", 1);
        BuildingManager bm = g.getBuildingManager();
        String plant = key(g, PLANT), cem = key(g, DeathCareFirstCheck.CEMETERY);
        order(g, () -> g.buildStack(template(g, DeathCareFirstCheck.CEMETERY), 1, false));
        bm.setUnburied(() -> 100);
        BuildingManager.Plan p = bm.plan(crews(g));
        double pool = pool(bm, p);
        assertTrue("fixture: the dead wait, a cemetery on site beside the works, and the month covers it", bm.deathCareFirst().equals(List.of(cem)) && pool > p.owedOf(cem));
        close("the death care takes what it owes", p.shareOf(cem), p.owedOf(cem), 1e-12);
        close("...and the works all that is left of the city's pool", p.shareOf(plant), pool - p.owedOf(cem), 1e-9);
        assertTrue("the city's order says so: the cemetery, then the works", bm.cityOrder().subList(0, 2).equals(List.of(cem, plant)) && bm.cityOrderFirst() == 1);
        assertTrue("...and the page's line says both", p.line() != null && p.line().startsWith(BuildingManager.DEATH_CARE_FIRST) && p.line().contains(BuildingManager.WATER_FIRST));
        out.println("  " + p.line());

        Game h = town(root, "depot", 1);
        BuildingManager hm = h.getBuildingManager();
        String depot = key(h, "Construction Depot"), houses = key(h, HOUSE);
        order(h, () -> {
            h.buildStack(template(h, "Penitentiary"), 6, false);
            h.getEconomyManager().setSectorCash(Sectors.CONSTRUCTION, h.getEconomyManager().getSectorCash(Sectors.CONSTRUCTION) + 1e6);
            h.buildFor(h.getSectorInvestor(Sectors.CONSTRUCTION), template(h, "Construction Depot"), 1);
        });
        // The fixture's town has no jobless to staff a depot; the depot's rule is BuildersFirstCheck's, and what follows it is asked here.
        hm.setBuildersCouldStaff((t, n) -> true);
        BuildingManager.Plan q = hm.plan(crews(h));
        out.printf("  first off the top: %s; the month's %,.0f points, the depot owes %,.0f%n", hm.firstGroup(), q.output, q.owedOf(depot));
        assertTrue("fixture: the builders' own depot goes first off the top of the month", hm.firstGroup().equals(List.of(depot)));
        double depotTakes = Math.min(q.owedOf(depot), q.output), city = 0;
        close("the depot takes what it owes", q.shareOf(depot), depotTakes, 1e-9);
        double[] weight = new double[q.keys.size()], owed = new double[q.keys.size()];
        for (int i = 0; i < weight.length; i++) {
            BuildingsStacks s = q.keys.get(i).isEmpty() ? null : hm.stackOfKey(q.keys.get(i));
            if (s == null || s.getUnderConstruction() <= 0 || q.keys.get(i).equals(depot)) continue;
            weight[i] = BuildingManager.weightOf(s.getBuilding(), s.getUnderConstruction());
            owed[i] = q.owed[i];
        }
        double[] rest = BuildingManager.waterFill(q.output - depotTakes, weight, owed);
        for (String k : hm.citySiteKeys()) city += rest[q.keys.indexOf(k)];
        close("...and the works all of the city's share of the rest", q.shareOf(plant), Math.min(q.owedOf(plant), city), 1e-9);
        close("...the landlords' Houses their share of it", q.shareOf(houses), rest[q.keys.indexOf(houses)], 1e-12);
        assertTrue("the page's line says both", q.line() != null && q.line().startsWith(BuildingManager.BUILDERS_FIRST) && q.line().contains(BuildingManager.WATER_FIRST));
        out.println("  " + q.line());
    }

    /* ============================ 8. WHERE WATER IS NOT SHORT ============================ */

    static void notShort(Game g) {
        out.println("\n--- 8. where water is not short nothing moves ---");
        BuildingManager bm = g.getBuildingManager();
        String plant = key(g, PLANT), uni = key(g, UNIVERSITY);
        order(g, () -> {
            g.buildStack(template(g, PLANT), 1, false);
            g.buildStack(template(g, UNIVERSITY), 1, false);
        });
        assertTrue("fixture: the town is served all it asks", served(g) >= 1 && bm.waterShortNow() == 0);
        assertTrue("fixture: a works of the city's on site among its other sites", bm.isCitySite(plant) && bm.citySiteKeys().size() >= 2);
        assertTrue("no works goes first", bm.waterFirst().isEmpty());
        assertTrue("the city's order is the stacks', the works where its stack stands", bm.cityOrder().equals(bm.citySiteKeys()) && bm.cityOrderFirst() == 0);
        BuildingManager.Plan p = bm.plan(crews(g));
        assertTrue("the plan is the rule's, every slot to the bit", same(p.share, bm.siteShares(crews(g))));
        assertTrue("...and has no line", p.line() == null);
        double works = g.siteMonths(plant), university = g.siteMonths(uni), quote = g.quoteCityMonths(template(g, PLANT), 1);
        bm.setWater(null);
        bits("the works' wait is the one without the rule, to the bit", works, g.siteMonths(plant));
        bits("...the university's", university, g.siteMonths(uni));
        bits("...and another works' quote", quote, g.quoteCityMonths(template(g, PLANT), 1));
        bm.setWater(g::getWaterSettled);
        month(g);
        assertTrue("the month's advance applied no plan", bm.getLastPlan() == null);
    }

    /* ============================ 9. A SAVED TOWN ============================ */

    /** Every figure of the city's settled water, to the bit. */
    static void sameWater(String label, Game a, Game b) {
        assertTrue(label, java.util.Arrays.equals(a.getWaterSettled().toState(), b.getWaterSettled().toState()));
    }

    static void sameWorks(String label, BuildingManager a, BuildingManager b) {
        assertTrue(label, a.waterFirst().equals(b.waterFirst()) && new ArrayList<>(a.waterFirst().keySet()).equals(new ArrayList<>(b.waterFirst().keySet())));
    }

    static Game loaded(Path root, String name, int slot) {
        Game[] back = new Game[1];
        quietly(() -> {
            back[0] = new Game(new GameFiles(root.resolve(name), root.resolve(name + "-no-legacy")));
            back[0].run();
            back[0].loadGameSave(slot);
        });
        return back[0];
    }

    /** The months' shortage read off the utilities' totals as they stand: what the rule read before REV-SW2. */
    static double shortLive(Game g) {
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        return Math.max(0, u.getWaterConsumption() - u.getWaterProduction());
    }

    /**
     * A town held to its fresh water, caused: MILLS_MORE more mills and PLANTS_STANDING fresh plants stood, and its ground taken
     * back to a fiftieth of what it had spare, whose lakes yield less than the plants would treat and the mills ask; one more
     * plant on site, which adds nothing there.
     */
    static Game cappedTown(Path root, String name) {
        Game g = town(root, name, 1);
        LandManager land = g.getLandManager();
        order(g, () -> {
            g.buildStack(template(g, "Pulp Mill"), MILLS_MORE, true);
            g.buildStack(template(g, PLANT), PLANTS_STANDING, true);
            land.setOwnedSqFt(land.getAllocatedSqFt() + GROUND_KEPT * (land.getOwnedSqFt() - land.getAllocatedSqFt()));
            WaterStaffCheck.strike(g);
        });
        return g;
    }

    /** The mills past the town's two, the plants and the share of the spare ground which leave the town held to its fresh water and short. */
    static final int MILLS_MORE = 8, PLANTS_STANDING = 3;
    static final double GROUND_KEPT = .02;

    static void saved(Path root) throws Exception {
        out.println("\n--- 9. a saved town loads to the same water and the same works first, a lake bought between ---");
        Game n = town(root, "saved-short", 1);
        month(n);
        BuildingManager nm = n.getBuildingManager();
        boolean[] ok = new boolean[1];
        quietly(() -> ok[0] = n.saveGame(3, "short of water").ok);
        Game f = loaded(root, "saved-short", 3);
        assertTrue("fixture: the short town a month on, saved, its works first", ok[0] && nm.waterFirst().keySet().equals(java.util.Set.of(key(n, PLANT))));
        sameWater("its settled water loads to the bit", n, f);
        sameWorks("...the same works first, the same points of them, to the bit", nm, f.getBuildingManager());
        samePlan("...and the same month's plan, every slot to the bit", nm, f.getBuildingManager(), crews(n));

        Game g = cappedTown(root, "saved");
        BuildingManager bm = g.getBuildingManager();
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        month(g);
        WaterSettled settled = g.getWaterSettled();
        double output = crews(g);
        double[] plan = bm.plan(output).share;
        out.printf("  short %,.0f units, %.1f%% served, %,.0f of fresh water left under %,.0f%n", settled.shortUnits, 100 * settled.served, settled.freshLeft, u.getFreshCap());
        assertTrue("fixture: the month settled the town short, its fresh plants held to its fresh water",
                settled.shortUnits > 0 && u.isFreshCapped() && settled.freshLeft == 0 && bits(settled.shortUnits, shortLive(g)));
        assertTrue("fixture: another on site, which adds nothing, so none goes first", bm.isCitySite(key(g, PLANT)) && settled.treats(template(g, PLANT)) > 0 && bm.waterFirst().isEmpty());

        double cap = g.getFreshCap(), would = u.getFreshNameplate() * u.getAverageUtilityFill();
        order(g, () -> {
            for (int i = 0; i < 20 && g.getFreshCap() < 1.1 * would; i++) {
                LandParcel lake = g.getLandManager().getMarket().bestFresh();
                if (lake == null || !g.buyLandParcel(lake.getId())) break;
            }
        });
        assertTrue(String.format("fixture: lakes bought lift its fresh water from %,.0f to %,.0f units a month, past the %,.0f its plants would treat", cap, g.getFreshCap(), would),
                g.getFreshCap() > would);
        assertTrue("the purchase moves nothing of it", g.getWaterSettled() == settled && bm.waterFirst().isEmpty() && same(bm.plan(output).share, plan));
        quietly(() -> ok[0] = g.saveGame(3, "short of water").ok);
        assertTrue("fixture: saved", ok[0]);

        Game h = loaded(root, "saved", 3);
        BuildingManager lm = h.getBuildingManager();
        UtilitiesHandler lu = h.getServicesManager().getUtilitiesHandler();
        out.printf("  loaded: its services read %,.0f units short and %,.0f of fresh water left, its last month %,.0f and %,.0f%n", shortLive(h), lu.getFreshHeadroom(),
                h.getWaterSettled().shortUnits, h.getWaterSettled().freshLeft);
        assertTrue("fixture: the load struck the services again on the land bought: less short, and fresh water for the plant on site",
                shortLive(h) > 0 && shortLive(h) < settled.shortUnits && BuildAdvice.unit(h, WaterStaffCheck.WATER, template(h, PLANT)) > 0);
        sameWater("the water the month settled loads to the bit", g, h);
        sameWorks("...so none goes first there either", bm, lm);
        samePlan("...and the same month's plan, every slot to the bit", bm, lm, output);
        ServicesManager again = h.getServicesManager();
        again.updateServiceWages(h.getPopulationManager().getWagesPerType());
        again.updateJobFillRate(h.getPopulationManager().getJobFillRate());
        again.updateServices();
        double quote = h.quoteCityMonths(template(h, PLANT), 1);
        sameWater(String.format("the services struck again by hand, and a plant quoted (%,.1f months), move none of it", quote), g, h);
        quietly(() -> ok[0] = h.saveGame(4, "short of water").ok);
        sameWater("...nor does a save and load of the loaded town", g, loaded(root, "saved", 4));

        // Its next month settles the lakes, and the month after reads that.
        month(g);
        month(h);
        assertTrue("the next month was worked with no works first in both, and settled the lakes: less short, and a works first", bm.getLastPlan() == null && lm.getLastPlan() == null
                && g.getWaterSettled().shortUnits < settled.shortUnits && h.getWaterSettled().shortUnits < settled.shortUnits
                && bm.waterFirst().containsKey(key(g, PLANT)) && lm.waterFirst().containsKey(key(g, PLANT)));
        assertTrue("...struck once its services settled, in both", bits(g.getWaterSettled().shortUnits, shortLive(g)) && bits(h.getWaterSettled().shortUnits, shortLive(h)));

        // A save from before SW2 carries no settled water: what its services say, once the load has rebuilt them.
        Path file = new GameFiles(root.resolve("saved"), root.resolve("saved-no-legacy")).saveFile(3);
        com.google.gson.JsonObject old = com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(file)).getAsJsonObject();
        assertTrue("fixture: the save carried its settled water", old.remove("waterSettled") != null);
        java.nio.file.Files.writeString(file, old.toString());
        Game before = loaded(root, "saved", 3);
        com.google.gson.JsonArray cut = new com.google.gson.JsonArray();
        cut.add(settled.shortUnits);
        cut.add(settled.served);
        old.add("waterSettled", cut);
        java.nio.file.Files.writeString(file, old.toString());
        Game damaged = loaded(root, "saved", 3);
        bits("so does a damaged one that has not the whole of it", damaged.getWaterSettled().shortUnits, before.getWaterSettled().shortUnits);
        assertTrue("a save from before it starts at what its services say", before.getMonth() == h.getMonth() - 1 && before.getWaterSettled().shortUnits > 0
                && bits(before.getWaterSettled().shortUnits, shortLive(before)) && bits(before.getWaterSettled().freshLeft, before.getServicesManager().getUtilitiesHandler().getFreshHeadroom()));
    }

    /** The plan of one month's output and every city site's wait at it: the plan to the bit, the waits to the rounding of what they sum. */
    static void samePlan(String label, BuildingManager a, BuildingManager b, double output) {
        BuildingManager.Plan p = a.plan(output), q = b.plan(output);
        boolean waits = true;
        for (String k : a.citySiteKeys()) {
            BuildingsTemplate t = a.stackOfKey(k).getBuilding(), u = b.stackOfKey(k) == null ? null : b.stackOfKey(k).getBuilding();
            double x = a.siteUnitMonths(t, 1, output), y = u == null ? Double.NaN : b.siteUnitMonths(u, 1, output);
            if (!(Math.abs(x - y) <= 1e-9 * Math.abs(x))) { waits = false; out.printf("  %s waits %s against %s%n", k, x, y); }
        }
        assertTrue(label, p.keys.equals(q.keys) && same(p.share, q.share) && p.share.length == q.share.length);
        assertTrue(label + ", and the city's waits", waits);
    }

    static boolean bits(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    /* ============================ 10. CONSERVED ============================ */

    static void conserved() {
        out.println("\n--- 10. money is conserved ---");
        out.printf("  %d months audited; the worst residual %.3g, the worst drift after the audit %.3g%n", monthsAudited, worstResidual, worstDrift);
        assertTrue("every month played here was audited", monthsAudited > 0);
        assertTrue("the money audit's worst month is within 0.01% of what moved", worstResidual < 1e-4);
        assertTrue("...and nothing moved a pool after it", Math.abs(worstDrift) < 1e-6);
    }

    /** REV-SW3: a capped site ahead, a rule restart beside it, and a materially binding prospective rule cap. */
    static void reviewCappedQueues() {
        out.println("--- REV-SW3 capped queue regressions 1,4,9 ---");
        {
            BuildingManager bm = new BuildingManager(); bm.initializeTemplates();
            BuildingsTemplate wind = bm.getTemplateByName(FARM), water = bm.getTemplateByName(PLANT), house = bm.getTemplateByName("Large Copper Mine");
            bm.addStack(wind, 1, false); bm.addStack(water, 1, false); bm.addStack(house, 1, false);
            bm.bookContract(wind, "City", 0, 1, 0, 0); bm.bookContract(water, "City", 0, 1, 0, 0);
            String w = ConstructionControl.keyOf(wind), p = ConstructionControl.keyOf(water), h = ConstructionControl.keyOf(house);
            bm.getControl().setOrder(List.of(w, p));
            double weight = BuildingManager.weightOf(wind, 1) + BuildingManager.weightOf(water, 1) + BuildingManager.weightOf(house, 1);
            double waterRate = water.getConstructionPoints() / (wind.buildMonths() / 2.0);
            int output = (int) Math.ceil(BuildingManager.siteCap(bm.getStack(wind), 0)
                    + waterRate * (BuildingManager.weightOf(water, 1) + BuildingManager.weightOf(house, 1)) / BuildingManager.weightOf(water, 1));
            BuildingManager.Plan plan = bm.plan(output);
            double quote = bm.siteUnitMonths(water, 1, output), privateShare = plan.ruleOf(h);
            assertTrue("fixture: Wind is AHEAD of Water in the player's queue, capped, beside a private site",
                    bm.getControl().effectiveOrder(bm.citySiteKeys()).equals(List.of(w, p)) && bm.getStack(house).getUnderConstruction() == 1
                    && privateShare > 0 && plan.shareOf(w) <= BuildingManager.siteCap(bm.getStack(wind), 0)
                    && output * BuildingManager.weightOf(wind, 1) / weight > BuildingManager.siteCap(bm.getStack(wind), 0));
            assertTrue("fixture: the private site's work and the Wind stay on site until the quoted Water opening",
                    house.getConstructionPoints() / privateShare > Math.ceil(quote) && Math.ceil(quote) < wind.buildMonths());
            int actual = ConstructionControlCheck.reviewOpen(bm, water, output);
            out.printf("REV-SW3 1: [Wind,Water] output %d private %.12f windCap %.12f water quote %.12f actual %d%n", output, privateShare, BuildingManager.siteCap(bm.getStack(wind), 0), quote, actual);
            assertTrue("REV-SW3 1: Water behind a capped Wind opens in its quoted integer month", actual == (int) Math.ceil(quote - 1e-9));
        }
        {
            BuildingManager bm = new BuildingManager(); bm.initializeTemplates();
            BuildingsTemplate wind = bm.getTemplateByName(FARM), school = bm.getTemplateByName(SCHOOL);
            bm.addStack(wind, 1, false);
            int output = (int) Math.ceil(8 * BuildingManager.siteCap(bm.getStack(wind), 0));
            double quote = bm.restartWait(school, 1, school.getConstructionPoints(), output);
            bm.addStack(school, 1, false);
            double placed = bm.siteUnitMonths(school, 1, output);
            int actual = ConstructionControlCheck.reviewOpen(bm, school, output);
            out.printf("REV-SW3 4: rule restart output %d quote %.12f resumed %.12f actual %d%n", output, quote, placed, actual);
            close("REV-SW3 4: a rule restart counts the capped other's released crews", quote, placed, 1e-10);
        }
        {
            BuildingManager bm = new BuildingManager(); bm.initializeTemplates();
            BuildingsTemplate wind = bm.getTemplateByName(FARM), school = bm.getTemplateByName(SCHOOL), depot = bm.getTemplateByName("Construction Depot");
            bm.addStack(wind, 1, false); bm.addStack(depot, 1, false);
            bm.setBuildersCouldStaff((t, n) -> true);
            int output = (int) Math.ceil(8 * BuildingManager.siteCap(bm.getStack(wind), 0));
            double quote = bm.cityOrderWait(school, 1, output);
            bm.addStack(school, 1, false);
            assertTrue("fixture: the builders' own depot is first, with Wind capped beside the School",
                    bm.firstGroup().contains(ConstructionControl.keyOf(depot)) && !bm.getControl().isPrioritySet());
            int actual = ConstructionControlCheck.reviewOpen(bm, school, output);
            out.printf("REV-SW3 4 firstWait: output %d School quote %.12f actual %d depot points %d%n", output, quote, actual, depot.getConstructionPoints());
            assertTrue("REV-SW3 4: behind the builders' first group the quote counts the capped other's crews", actual == (int) Math.ceil(quote - 1e-9));
        }
        {
            BuildingManager bm = new BuildingManager(); bm.initializeTemplates();
            BuildingsTemplate wind = bm.getTemplateByName(FARM), water = bm.getTemplateByName(PLANT), school = bm.getTemplateByName(SCHOOL);
            bm.addStack(wind, 10, false); bm.addStack(water, 1, false);
            int output = (int) Math.ceil(8 * BuildingManager.siteCap(bm.getStack(wind), 0));
            double quote = bm.siteUnitMonthsAfter(water, 1, output, school, 1, school.getConstructionPoints());
            double prefix = bm.cityOrderUnitMonths(school, 1, 1, output, school.getConstructionPoints(), school.getConstructionPoints());
            bm.addStack(school, 1, false);
            double weight = BuildingManager.weightOf(wind, 10) + BuildingManager.weightOf(water, 1) + BuildingManager.weightOf(school, 1);
            double uncapped = water.getConstructionPoints() * weight / (output * BuildingManager.weightOf(water, 1));
            double placed = bm.siteUnitMonths(water, 1, output);
            out.printf("REV-SW3 9: rule prospective %.12f placed %.12f uncapped %.12f wind cap %.12f raw share %.12f%n", quote, placed, uncapped, BuildingManager.siteCap(bm.getStack(wind), 0), output * BuildingManager.weightOf(wind, 10) / weight);
            assertTrue("fixture: the rule's other-site cap materially changes the prospective wait", placed < .9 * uncapped
                    && output * BuildingManager.weightOf(wind, 10) / weight > 3 * BuildingManager.siteCap(bm.getStack(wind), 0)
                    && bm.waterFirst().isEmpty() && !bm.getControl().isPrioritySet());
            close("REV-SW3 9: prospective rule wait counts the capped other's released crews", quote, placed, 1e-10);
            double placedPrefix = bm.siteUnitMonths(school, 1, output);
            out.printf("REV-SW3 9 prefix: prospective School %.12f placed %.12f uncapped %.12f%n", prefix, placedPrefix,
                    school.getConstructionPoints() * weight / (output * BuildingManager.weightOf(school, 1)));
            close("REV-SW3 9: the new prospective prefix counts the ordinary capped site's released crews", prefix, placedPrefix, 1e-10);
        }
    }

}
