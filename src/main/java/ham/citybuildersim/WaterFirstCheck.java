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
 *      care's split to the bit.
 *   2. THE SHORT TOWN, CAUSED: served under half the water it asks, a Water
 *      Treatment Plant of the city's on site among its universities,
 *      schools and roads, and the landlords' Houses beside them.
 *   3. BEFORE AND WITH THE RULE, the same month in twin towns: without it
 *      (main's plan, the hook Game sets taken away) the works' share is its
 *      crew-rule share, to the bit; with it, what it owes or the city's
 *      pool; the landlords' site the same to the bit in both; the order,
 *      the plan's line and the one wait say so.
 *   4. THE WAIT ENDS: with the rule the works opens within the months its
 *      points take at the city's share of the month, the town then served
 *      all it asks and the rule off; the twin waits half as long again at
 *      the least, short all the while; the city's other sites are behind
 *      the twin's by no more than the works' points.
 *   5. THE PLAYER'S ORDER IS HIS: an order, the works anywhere in it, is
 *      followed to the bit and no works goes first; so is one an arrow sets;
 *      back at the crews' rule the works go first again. A site being
 *      cancelled does not go first, and one kept does.
 *   6. ONLY WHAT THE SHORTAGE NEEDS: of several works on site, the
 *      buildings that would cover what is short and no more; none when one
 *      more would add nothing.
 *   7. ONE PRIORITY WITH THE OTHER TWO: the death care first and the works
 *      after it while the dead wait; the builders' own depots off the top
 *      of the month and the works first of the city's share of the rest.
 *   8. WHERE WATER IS NOT SHORT nothing moves: no works first, the order the
 *      stacks', the plan the rule's to the bit and no plan applied.
 *   9. A SAVED TOWN loads to the same works first and the same plan.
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

    static final String PLANT = WaterStaffCheck.PLANT, UNIVERSITY = "University", SCHOOL = "Middle School", ROAD = "Paved Road", HOUSE = "House";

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
        BuildingManager.WaterNow hook = hookOf(g);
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

    /* ============================ 4. THE WAIT ENDS ============================ */

    static void waitEnds(Game without, Game with) {
        out.println("\n--- 4. the wait ends: the works opens, the town is served all it asks, the rule is off ---");
        BuildingManager a = without.getBuildingManager(), b = with.getBuildingManager();
        String plant = key(with, PLANT), houses = key(with, HOUSE);
        BuildingManager.Plan first = b.plan(crews(with));
        double owed = first.owedOf(plant);
        int opened = 0, twinOpened = 0, acted = 0, shortMonths = 0, twinShort = 0;
        for (String[] o : OTHERS) OTHER_KEYS.add(key(with, o[0]));
        double given = 0, otherWith = 0, otherWithout = 0, least = 1;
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
        assertTrue("without it the works opens half as long again after, or later", twinOpened == 0 || twinOpened * 2 >= opened * 3);
        assertTrue("...short all the while", twinShort == (twinOpened == 0 ? MONTHS : twinOpened));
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
        BuildingManager.WaterNow hook = hookOf(g);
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

    /** The reading Game hands its building manager, made here of the same figures: the harness has no way to take it back off one. */
    static BuildingManager.WaterNow hookOf(Game g) {
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        return new BuildingManager.WaterNow() {
            @Override public double shortUnits() { return Math.max(0, u.getWaterConsumption() - u.getWaterProduction()); }
            @Override public double served() { return u.getWaterServed(); }
            @Override public double adds(BuildingsTemplate t) { return BuildAdvice.unit(g, WaterStaffCheck.WATER, t); }
        };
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
        double[] units = { 1.5 * adds }, more = { adds };
        bm.setWater(fixed(units, more));
        close("short by one and a half of what one adds, two go first", bm.waterFirst().getOrDefault(plant, 0.0), 2 * one, 1e-12);
        units[0] = 10 * adds;
        close("short by ten of it, the three on site", bm.waterFirst().getOrDefault(plant, 0.0), 3 * one, 1e-12);
        more[0] = 0;
        assertTrue("a works that would add nothing does not go first (nobody to staff it, no fresh water left it)", bm.waterFirst().isEmpty());
        assertTrue("...so the plan is the rule's to the bit", same(bm.plan(crews(g)).share, bm.siteShares(crews(g))));
        // ...and Game's own reading of it: the land's fresh water spent, a plant adds none.
        Game h = town(root, "spent", 1);
        assertTrue("fixture: the works goes first while there is fresh water for it", h.getBuildingManager().waterFirst().containsKey(plant));
        h.getServicesManager().getUtilitiesHandler().setFreshCap(0);
        assertTrue("with the land's fresh water spent one more plant adds nothing", !(BuildAdvice.unit(h, WaterStaffCheck.WATER, template(h, PLANT)) > 0));
        assertTrue("...and does not go first, short as the town is", h.getBuildingManager().waterShortNow() > 0 && h.getBuildingManager().waterFirst().isEmpty());
    }

    static BuildingManager.WaterNow fixed(double[] units, double[] adds) {
        return new BuildingManager.WaterNow() {
            @Override public double shortUnits() { return units[0]; }
            @Override public double served() { return .4; }
            @Override public double adds(BuildingsTemplate t) { return adds[0]; }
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
        bm.setWater(hookOf(g));
        month(g);
        assertTrue("the month's advance applied no plan", bm.getLastPlan() == null);
    }

    /* ============================ 9. A SAVED TOWN ============================ */

    static void saved(Path root) {
        out.println("\n--- 9. a saved town loads to the same works first ---");
        Game g = town(root, "saved", 1);
        month(g);
        BuildingManager bm = g.getBuildingManager();
        Game[] back = new Game[1];
        boolean[] ok = new boolean[1];
        quietly(() -> {
            ok[0] = g.saveGame(3, "short of water").ok;
            back[0] = new Game(new GameFiles(root.resolve("saved"), root.resolve("saved-no-legacy")));
            back[0].run();
            back[0].loadGameSave(3);
        });
        BuildingManager lm = back[0].getBuildingManager();
        assertTrue("fixture: saved, and the works goes first", ok[0] && !bm.waterFirst().isEmpty());
        close("what is short loads as it was", lm.waterShortNow(), bm.waterShortNow(), 1e-9);
        assertTrue("...the same works first, the same points of them", lm.waterFirst().keySet().equals(bm.waterFirst().keySet()));
        for (String k : bm.waterFirst().keySet()) close("...of " + bm.nameOfSite(k), lm.waterFirst().getOrDefault(k, 0.0), bm.waterFirst().get(k), 1e-9);
        BuildingManager.Plan a = bm.plan(crews(g)), b = lm.plan(crews(g));
        assertTrue("...and the same month's plan", a.keys.equals(b.keys) && near(a.share, b.share));
    }

    static boolean near(double[] a, double[] b) {
        for (int i = 0; i < Math.min(a.length, b.length); i++) if (Math.abs(a[i] - b[i]) > 1e-9 * Math.max(1, Math.abs(a[i]))) return false;
        return a.length == b.length;
    }

    /* ============================ 10. CONSERVED ============================ */

    static void conserved() {
        out.println("\n--- 10. money is conserved ---");
        out.printf("  %d months audited; the worst residual %.3g, the worst drift after the audit %.3g%n", monthsAudited, worstResidual, worstDrift);
        assertTrue("every month played here was audited", monthsAudited > 0);
        assertTrue("the money audit's worst month is within 0.01% of what moved", worstResidual < 1e-4);
        assertTrue("...and nothing moved a pool after it", Math.abs(worstDrift) < 1e-6);
    }
}
