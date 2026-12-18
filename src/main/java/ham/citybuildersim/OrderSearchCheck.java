package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.LongToDoubleFunction;

/**
 * The order searches against the countdowns they replaced (0.7.54; the order's size is a formula since BA1).
 * FS6 keeps the every-order played audit; explicit store orders, native sliceFor,
 * the mortgage grid and a founded window city cause refusals, carries and deep trims.
 *
 * WHY. Three loops sized an order one building at a time: the investment
 * desk's trim (Game.consider()), the landlords' mortgage (Mortgage.decide())
 * and the order's size (BusinessInvestment.orderSize()). An order grows with
 * the city, so the month did too: 4.1 s on average at 1.1 billion people and
 * 14.8 s at worst (the project's spec-scale.md, section 4). Each is a search
 * now. The size and the mortgage halve, because their tests are proved to
 * hold on a run from one (BusinessInvestment, THE WAIT GROWS WITH THE ORDER;
 * Mortgage, THE LANDLORD'S ORDER IS A RUN FROM ONE). The trim can pass in
 * separate windows. It searches from the largest, bounding a range only
 * where even its highest earnings cannot pay its lowest interest (Game, THE LARGEST SLICE).
 * Since BA1 the size is not a search at all: orderSize() is the gap and the
 * plots, with no wait to read (section 6), and the other two tests are asked
 * on the cost grown over the order's wait (THE INTEREST ON THE WAIT), a
 * carry that rises with the order, so they are still runs from one.
 *
 * THE COUNTDOWNS ARE KEPT HERE, as they stood in 0.7.53 (decidedByCount(),
 * investedByCount(); sizedByCount() is the count of BA1's formula), and asked
 * the same question at the same moment through
 * BusinessInvestment.OrderWatch: every order the game decides, before
 * anything is built. The trim's question is the game's: on its whole cost
 * since 0.7.113 (investedByCount()), grown over the wait since BA1, by the
 * carry the game reads (BusinessInvestment.carryOf()); the lender's, on the
 * shortfall grown by it (decidedByCount()).
 *
 * What this has to prove:
 *   1. over a long run of the playtest's city, and a stretch of it at a dear
 *      policy rate, every order is the countdown's: the same trim, and for a
 *      refusal the same rate at the whole order, the same
 *      "at prime" and the same facts for one building; and no order asks the
 *      bond desk more than Game.deskCallsMost() times;
 *   2. the same in that city a thousand times over, copied at COPY_MONTH:
 *      its orders run past a hundred thousand, and decisions below the
 *      counted slices are found by the search - and in a twin of it asked the
 *      rule to 0.7.112 (0.7.113: on its whole cost an order is all but never
 *      trimmed), trims deeper than the counted slices;
 *   3. the trim's search on its own: the logarithmic search gives the countdown's
 *      answer on every tested prefix, through the int limit, while the exact
 *      search also matches it when passing counts have gaps;
 *   4. Mortgage.decide() against its count on a grid of tills, incomes,
 *      rates and costs, the yard running out part-way included, and (BA1)
 *      under three carries: none, and two that rise with the order;
 *   5. a window a bond opens (OS1, EP1's gate): an order whose till pays for
 *      a few slices that fail at the sector's own rate, whose first slices
 *      past the till pass on a bond's cheaper one and whose later ones are
 *      past the bank's room and fail, is trimmed to the window's last slice,
 *      the countdown's, in a founded city with its room set to cause it
 *      and on tests of its own;
 *   6. BusinessInvestment.orderSize() (BA1): the gap and the plots - the
 *      fewest buildings whose capacity covers the shortfall, at least one and
 *      never more plots than the city can sell - against the count up from
 *      one, on a grid of shortfalls, capacities and templates, and the int
 *      limit saturating where a wrap would have made a negative order.
 */
public class OrderSearchCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** Months the playtest's city plays with every order watched... */
    static final int LONG_MONTHS = 1200;

    /** ...then this many more with the policy rate held at DEAR_RATE, so the mortgage lender trims and refuses. */
    static final int DEAR_MONTHS = 120;
    /** ...and the policy rate those months are held at. */
    static final double DEAR_RATE = .15;

    /**
     * The copy of that city: the month it is copied at, how many times over,
     * and how many months it plays. At month 400 the city is growing and its
     * copy orders: 26 orders judged on their interest in 24 months at
     * 0.7.106, 16 of them trimmed by more than Game.COUNTDOWN_SLICES (28 and
     * 22 when the month was chosen, 23 and 5 at 0.7.103). On the whole cost
     * (0.7.113) 52, 47 decided below the counted slices, none trimmed - each
     * refused or built whole; its twin on the rule to 0.7.112 24, 17 trimmed
     * past them, the deepest by 71,823. At 0.8.37 (PT1-M4, the copy's D$ floating
     * as the city's does: ScaleCheck.scale()): 53 judged, 38 refused; the twin 37
     * judged, 13 trimmed, 23 past the counted slices, the deepest by 100,840.
     * At FW9 (2026-10-25: the copy a faithful thousand times over, with the
     * money state and the founding endowments scaled): the copy 99 judged,
     * 40 refused, 21 past the counted slices; the twin 83 judged and none
     * trimmed at the policy rate its city holds, and at TWIN_RATE 90 judged,
     * 2 trimmed, both past the counted slices, the deepest by 172.
     * At FR8 (2026-10-28: the trucks' share dealt per industry, which moved
     * the playtest's path) the city is 3,096 people at month 400 and its
     * copy refused nothing at the city's own rate (145 judged, none refused:
     * the orders there earn more than their interest), and its twin trimmed
     * nothing at TWIN_RATE: of 128 orders judged, three were of more than
     * the counted slices, and the one whose till was part of its cost (a
     * Construction Materials Plant, 98 slices on 49 slices of till) was built
     * whole at 40%. The month is not moved: the conditions are caused, the
     * copy's months held at COPY_RATE and the twin's largest order put to its
     * search under tills the check sets (tillsAsTheLine()), so that they
     * hold on any path: the copy 167 judged, 115 refused, 40 past the
     * counted slices; the twin 130 judged, 2 trimmed (the plant built to 24
     * and to 49 of its 98), the deepest by 74.
     *
     * ...AT 500 SINCE EM1 (2026-10-29). A share has one value and the playtest's town is another: 3,206 people at month 300
     * and 3,512 at 400 (4,917 at 500, 5,099 at 600), growing slowly where it sized orders by the hundred, and at 300 and 400
     * it sizes no order at all in the copy's 24 months - the copy judges 71 orders on their interest and the largest is one
     * building (the mines, the depots and the like, ordered a building at a time), where the demand-led sectors order
     * nothing; the largest order the twin can be handed is one Truck Depot, which no till is the line of. Scanned (the same
     * copy, COPY_RATE and TWIN_RATE, the conditions read as below): 300 and 400 hold neither; 500, 600, 700 and 800 hold
     * both. At 500 the copy sizes 70 orders (the largest needs 16,963) and judges 160 (the largest 138; 112 refused, 24
     * trimmed past the counted slices); the twin judges 119, trims 4, two past the counted slices, the deepest by 103
     * (a Construction Materials Plant of 137 built to 34 on a quarter of its cost and to 68 on a half).
     */
    static final int COPY_MONTH = 500;

    /** BA1: the plots of the smallest building the city is given the ground for in section 6, which the long run's builders have left it none (orderSizes()). */
    static final int ROOM_GIVEN_PLOTS = 1000;
    /** ...how many times over it is copied... */
    static final long COPY_TIMES = 1000;
    /** ...and the months the copy plays. */
    static final int COPY_MONTHS = 24;

    /**
     * The policy rate the copy's months are held at (FR8, 2026-10-28): the long run's dear stretch's, DEAR_RATE. At the
     * city's own rate a copy refuses an order when its earnings are under the interest on it, and whether a city's orders
     * are depends on its path (at month 400 FR8's copy refused none of 145; FW9's refused 40 of 99); at a dear rate the
     * test binds on the orders that earn little (a filling station, a plant with a thin margin), as section 1's dear
     * stretch refuses 1,160 of 1,358.
     */
    static final double COPY_RATE = DEAR_RATE;

    /**
     * The policy rate the twin's months are held at (FW9, 2026-10-25). The
     * twin's deep trims used to come of its copy being a bad one: the copy
     * left its power, its water and its money at one town's size, needed two
     * billion units and ordered a hundred thousand buildings in one order,
     * far past any till.
     * A faithful copy orders as its city does, and the city's orders - on the
     * rule to 0.7.112 too - are built whole or refused (22 judged, 17 refused,
     * none trimmed): an order's earnings are over or under the interest on
     * what it borrows, and a till that covers the order or not at all is not
     * a line a trim stops at. So the interest test is made to bind: at 35% a
     * year the twin trims one order, by 29 slices, at 40% two, the deepest by
     * 172 (the long run's dear stretch, DEAR_RATE, trims none: 0 of 86).
     */
    static final double TWIN_RATE = .40;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-84s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void same(String label, long actual, long expected) {
        boolean ok = actual == expected;
        if (!ok) fails++;
        out.printf("%-84s %s  %,d against %,d%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        Path root = TempDirs.create("ordersearchcheck");
        try {
            retailBounds();
            run(root);
            search();
            grid();
            window(root);
        } finally {
            ScaleCheck.cleanUp(root);
        }
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** The native search and a countdown over every prefix of a rounded Retail earnings window. */
    static void retailBounds() throws Exception {
        out.println("\n--- a grocery's payroll changes with its order (SCH1) ---");
        Game game = InvestCheck.groceryOrderCity();
        BusinessInvestment plans = game.getBusinessInvestment();
        var retail = game.getSectors().retail();
        BuildingManager buildings = game.getBuildingManager();
        BuildingsTemplate shop = buildings.getTemplateByName("Small Grocery Store");
        EconomyManager economy = game.getEconomyManager();
        BusinessDebtManager credit = economy.getBusinessDebtManager();
        int largest = 48;
        double[] wages = economy.getWageRates();
        Arrays.fill(wages, .50);
        wages[JobType.DIPLOMA.ordinal()] = 12;
        economy.updateWages(wages, new long[wages.length]);
        credit.setPrimeRate(.05);
        plans.setOrderWaitOutput(null);
        buildings.setConstructionMaterials(largest * shop.getConstructionMaterials());
        double cost = doorCost(game, shop, 1);
        double cash = doorCost(game, shop, largest) + cost;
        double coverage = retail.unitsOf(shop);
        double interest = plans.interestHurdle(cost, credit.projectRate(retail.key(), 0));
        double ordinary = wages[JobType.NO_DIPLOMA.ordinal()];
        double hands = Arrays.stream(StackCrew.opening(game, plans.newUnit(shop, 1), 1)).sum() * ordinary;
        retail.setStoreSellPrice(retail.getFoodPrice() + (interest + hands + .52 * (12 - ordinary)) / coverage);

        List<Long> passing = new ArrayList<>();
        boolean agrees = true;
        for (long cap = 1; cap <= largest; cap++) {
            var order = new BusinessInvestment.Decision(retail.key(), shop, cap, "grocery payroll window", true);
            Game.Afford expected = investedByCountNative(game, order, cash, plans.orderEarnings(game, order)::profitAt);
            Game.SliceWork actual = game.sliceFor(order, cash);
            if (expected.quantity() == cap) passing.add(cap);
            agrees &= actual.result().equals(expected);
        }
        assertTrue("the whole native Retail verdict matches the countdown at every cap", agrees);
        out.printf("  passing retail sizes %s%n", passing);
        assertTrue("fixture: the countdown passes exactly 2, 4 and 6", passing.equals(List.of(2L, 4L, 6L)));

        // A negligible shelf margin, a real opening payroll and interest independent of construction wait.
        retail.setStoreSellPrice(Math.max(retail.getFoodPrice(), .01 / coverage));
        long requested = Integer.MAX_VALUE;
        var order = new BusinessInvestment.Decision(retail.key(), shop, requested, "grocery payroll loss", true);
        double earnings = plans.orderEarnings(game, order).profitAt(requested);
        long start = System.nanoTime();
        Game.SliceWork loss = game.sliceFor(order, 0);
        double ms = (System.nanoTime() - start) / 1e6;
        out.printf("  %,d stores, %,d exact tests in %.3f ms, %s%n", requested, loss.candidates(), ms, loss.result());
        assertTrue("rejects an int-limit wage-sensitive order within 512 exact candidate tests",
                earnings < 0 && loss.result().quantity() == 0 && !loss.result().atPrime()
                        && loss.result().deskCalls() == 0 && loss.candidates() <= 512);
        noSiteOutput(game, shop);
        nativeEarningsBounds(game);
        historyIndependentSearch(game, shop);
    }

    private static void noSiteOutput(Game game, BuildingsTemplate shop) {
        BusinessInvestment plans = game.getBusinessInvestment();
        var retail = game.getSectors().retail();
        var credit = game.getEconomyManager().getBusinessDebtManager();
        long cap = 8L * Game.COUNTDOWN_SLICES;
        var order = new BusinessInvestment.Decision(retail.key(), shop, cap, "no builders left for sites", true);
        double cash = 2 * doorCost(game, shop, cap);
        retail.setStoreSellPrice(retail.getFoodPrice() + 100 / retail.unitsOf(shop));
        plans.setExpectedInflation(0);
        credit.setPrimeRate(0);
        double spread = credit.projectRate(retail.key(), 0);
        for (int sign : new int[]{1, 0, -1}) {
            credit.setPrimeRate(sign > 0 ? .05 : sign * .05 - spread);
            double rate = plans.realTestRate(credit.projectRate(retail.key(), 0));
            plans.setOrderWaitOutput(null);
            assertTrue("fixture: the order carries with the wait disabled at rate " + rate,
                    Math.signum(rate) == sign && game.sliceFor(order, cash).result().quantity() == cap);
            plans.setOrderWaitOutput(() -> 0);
            Game.Afford counted = investedByCountNative(game, order, cash, plans.orderEarnings(game, order)::profitAt);
            Game.SliceWork sized = game.sliceFor(order, cash);
            out.printf("  site output 0 at rate %g, %,d exact tests, %,d proved exclusions, %s%n",
                    rate, sized.candidates(), sized.excludedQuantities(), sized.result());
            assertTrue("an order with all builders on repairs matches exact sizing at rate " + rate,
                    counted.equals(sized.result()) && counted.quantity() == (rate > 0 ? 0 : cap)
                            && sized.candidates() == 1 && sized.excludedQuantities() == (rate > 0 ? cap - 1 : 0));
        }
        credit.setPrimeRate(.05);
        plans.setOrderWaitOutput(null);
    }

    private static void nativeEarningsBounds(Game game) {
        BusinessInvestment plans = game.getBusinessInvestment();
        BuildingManager buildings = game.getBuildingManager();
        EconomyManager economy = game.getEconomyManager();
        double[] wages = economy.getWageRates();
        Arrays.fill(wages, 1_000_000);
        economy.updateWages(wages, new long[wages.length]);
        double cash = 1e20;
        for (String name : List.of("Machine Works", "Mixed Farm", "Meat Works", "Construction Depot", "Commercial Bank")) {
            BuildingsTemplate t = buildings.getTemplateByName(name);
            if (t == null) {
                assertTrue("fixture: there is a " + name, false);
                continue;
            }
            buildings.setConstructionMaterials(t.getConstructionMaterials() * 8);
            String sector = "Commercial Bank".equals(name) ? Sectors.RETAIL : t.getSector();
            var order = new BusinessInvestment.Decision(sector, t, 48, "native operating bounds", true);
            var earns = plans.orderEarnings(game, order);
            earns.profitAt(1);
            boolean outward = true, agrees = true;
            for (long hi = 1; hi <= order.quantity; hi++) {
                var slice = order.withQuantity(hi);
                agrees &= game.sliceFor(slice, cash).result().equals(investedByCountNative(game, slice, cash, earns::profitAt));
                for (long lo = 1; lo <= hi; lo++) {
                    double ceiling = earns.upperPerUnit(lo, hi);
                    outward &= Double.isFinite(ceiling) && earns.profitAt(lo) <= Math.nextUp(ceiling * lo)
                            && earns.profitAt(hi) <= Math.nextUp(ceiling * hi);
                }
            }
            assertTrue(name + " earnings bounds cover their native quotes and preserve the full verdict", outward && agrees);
        }

        BuildingsTemplate plant = buildings.getTemplateByName("Machine Works");
        if (plant == null) return;
        var order = new BusinessInvestment.Decision(plant.getSector(), plant, 32_768, "native maker payroll loss", true);
        Game.SliceWork work = game.sliceFor(order, cash);
        out.printf("  %,d %s, %,d exact tests, %,d proved exclusions in %.3f ms, %s%n",
                order.quantity, plant.getName(), work.candidates(), work.excludedQuantities(),
                work.nanos() / 1e6, work.result());
        assertTrue("a large unprofitable maker's entire range is accounted for with few exact probes",
                work.result().quantity() == 0 && !work.result().atPrime() && work.candidates() <= 512
                        && work.candidates() + work.excludedQuantities() == order.quantity);
    }

    private static void historyIndependentSearch(Game game, BuildingsTemplate shop) {
        int width = 256;
        double cash = ScaleCheck.prepareWorstSlice(game, shop, width);
        Game.SliceWork half = ScaleCheck.quoteWorstSlice(game, shop, width / 2, cash);
        Game.SliceWork before = ScaleCheck.quoteWorstSlice(game, shop, width, cash);
        List<DecisionLog.Entry> original = new ArrayList<>(game.getDecisions().entries());
        try {
            game.getDecisions().restore(ScaleCheck.moreOrderHistory(game, 10_000));
            Game.SliceWork after = ScaleCheck.quoteWorstSlice(game, shop, width, cash);
            assertTrue("native fallback counts grow with the candidate range and do not grow with order history",
                    half.candidates() == width / 2 && before.candidates() == width && after.candidates() == width
                            && before.excludedQuantities() == after.excludedQuantities()
                            && before.result().quantity() == 0 && before.result().equals(after.result())
                            && game.getDecisions().size() == original.size() + 10_000);
        } finally {
            game.getDecisions().restore(original);
        }
    }

    static void run(Path root) throws Exception {

        /* ============== 1. a long run, every order watched ============== */
        out.println("\n--- 1. " + LONG_MONTHS + " months of the playtest's city: every order is the countdown's ---");
        GameFiles files = new GameFiles(root.resolve("long"), root.resolve("long-no-legacy"));
        Game g = new Game(files, LongPlaytest.founding());
        Watch w = new Watch(g);
        g.watchOrders(w);
        playtestCity(g, COPY_MONTH, quiet);
        quietly(() -> g.saveGame(10, "ordersearch"));
        double cityRate = g.getForeignAccounts().getRate();
        playtestRhythm(g, LONG_MONTHS, quiet);
        out.printf("      month %d, %,d people%n", g.getMonth(), g.getPopulationManager().getPopulation());
        quietly(() -> {
            PrintStream was = LongPlaytest.out;
            LongPlaytest.out = quiet;
            try {
                for (int i = 0; i < DEAR_MONTHS; i++) {
                    g.getDebtManager().takeTheDial(DEAR_RATE);
                    g.simulateMonths(1);
                }
            } finally {
                LongPlaytest.out = was;
            }
        });
        out.printf("      ...and %d months at a %.0f%% policy rate: month %d, %,d people%n",
                DEAR_MONTHS, DEAR_RATE * 100, g.getMonth(), g.getPopulationManager().getPopulation());
        w.report("the long run");
        assertTrue("fixture: ...and each landlord's order named its building by its costs (no two homes cost alike to the bit)",
                w.mortgageUnnamed == 0);
        orderSizes(g);
        w.verdicts("the long run");
        tillsAsTheLine(g, w);
        assertTrue("fixture: the controlled interest orders refuse, trim past the counted slices and carry their wait",
                w.refused > 0 && w.searched > 0 && w.carried > 0);
        w.verdicts("the long run and controlled orders");

        /* ============== 2. the same city, a thousand times over ============== */
        out.println("\n--- 2. that city at month " + COPY_MONTH + ", " + COPY_TIMES + " times over, " + COPY_MONTHS
                + " months: the search finds the deep trims, and every order is the countdown's ---");
        GameFiles big = new GameFiles(root.resolve("big"), root.resolve("big-no-legacy"));
        ScaleCheck.scale(files.saveFile(10), big.saveFile(10), COPY_TIMES);
        Files.copy(files.historyFile(10), big.historyFile(10));
        // ...and its twin's, before the copy plays (0.7.113; below).
        GameFiles twinFiles = new GameFiles(root.resolve("twin"), root.resolve("twin-no-legacy"));
        Files.createDirectories(twinFiles.saveFile(10).getParent());
        Files.copy(big.saveFile(10), twinFiles.saveFile(10));
        Files.copy(big.historyFile(10), twinFiles.historyFile(10));
        Game copy = new Game(big);
        quietly(() -> copy.loadGameSave(10));
        assertTrue("the copy loads", copy.getLoadFailure() == null && copy.getMonth() == COPY_MONTH);
        assertTrue("the scaled copy keeps the source city's exchange rate at its load", copy.getForeignAccounts().getRate() == cityRate);
        Watch wc = new Watch(copy);
        copy.watchOrders(wc);
        quietly(() -> {
            for (int i = 0; i < COPY_MONTHS; i++) {
                copy.getDebtManager().takeTheDial(COPY_RATE);
                copy.simulateMonths(1);
            }
        });
        out.printf("      month %d, %,d people, at a %.0f%% policy rate%n", copy.getMonth(), copy.getPopulationManager().getPopulation(),
                COPY_RATE * 100);
        wc.report("the copy's natural orders");
        out.printf("      natural copy before controlled cases: %d decisions below the counted slices; largest interest order %,d (COUNTDOWN_SLICES %d)%n",
                wc.searched, wc.largestInvested, Game.COUNTDOWN_SLICES);
        // BF1: a solvent path can accept every natural interest order whole. Cause the deep search
        // on this copy too, with the same cash-funded boundary already exercised on its twin below.
        tillsAsTheLine(copy, wc);
        wc.report("the copy including controlled cash boundaries");
        assertTrue("fixture: the copy judged orders of more than Game.COUNTDOWN_SLICES on their interest, and decided some"
                + " below the counted slices, so the search found them", wc.largestInvested > Game.COUNTDOWN_SLICES && wc.searched > 0);
        wc.verdicts("the copy");
        // PT1-M4 (2026-10-24): the copy's D$ floats as the city's does (ScaleCheck.scale() scaled the float's logs, flags and
        // seeds K times over until now, and the copy's rate hit MAX_RATE in its first month: the sectors holding dollars abroad
        // recalled them into tills of 1e12 to 1e14 and built every order whole, so the twin below trimmed nothing).

        /*
         * ...AND ITS TWIN ON THE RULE TO 0.7.112 (0.7.113). On its whole cost
         * an order is all but never trimmed: at a fixed rate the test is the
         * earnings against a fixed share of the cost, so an order passes
         * whole or fails at one - the long run above trims none, and the copy
         * refuses what it does not build. The search is the same search
         * whatever it is asked, so the deep trims it must find are caused in
         * a twin of the copy asked the rule to 0.7.112 (Game.setOrderGate(),
         * ON_ITS_BORROWING), whose till is the line a trim stops at.
         */
        Game twin = new Game(twinFiles);
        quietly(() -> twin.loadGameSave(10));
        assertTrue("the twin loads, at the copy's month", twin.getLoadFailure() == null && twin.getMonth() == COPY_MONTH);
        assertTrue("the twin keeps the same source exchange rate at its load", twin.getForeignAccounts().getRate() == cityRate);
        twin.setOrderGate(ham.citybuildersim.sectors.SpreadPlanner.ON_ITS_BORROWING);
        Watch wt = new Watch(twin);
        twin.watchOrders(wt);
        quietly(() -> {
            for (int i = 0; i < COPY_MONTHS; i++) {
                twin.getDebtManager().takeTheDial(TWIN_RATE);
                twin.simulateMonths(1);
            }
        });
        out.printf("      the twin on the rule to 0.7.112, at a %.0f%% policy rate: month %d, %,d people%n", TWIN_RATE * 100,
                twin.getMonth(), twin.getPopulationManager().getPopulation());
        tillsAsTheLine(twin, wt);
        wt.report("the twin");
        assertTrue("fixture: the twin trimmed orders of more than Game.COUNTDOWN_SLICES on their interest",
                wt.largestInvested > Game.COUNTDOWN_SLICES && wt.trimmed > 0);
        assertTrue("fixture: ...some by more than the counted slices, so the search found them", wt.searched > 0 && wt.deepest >= Game.COUNTDOWN_SLICES);
        wt.verdicts("the twin");
    }

    /** Cash boundaries cause a refusal and deep trims on the native interest search. */
    static final double[] TWIN_TILLS = { 0, .25, .5 };

    /** Four counted ranges make the quarter-funded order a deep trim. */
    static final int TWIN_LEAST_ORDER = 4 * Game.COUNTDOWN_SLICES;

    /** Explicit Convenience Store orders, no earnings, each audited by the retained countdown. */
    static void tillsAsTheLine(Game twin, Watch w) {
        BuildingsTemplate store = twin.getBuildingManager().getTemplateByName("Convenience Store");
        BusinessInvestment.Decision d = new BusinessInvestment.Decision(store.getSector(), store, TWIN_LEAST_ORDER, "FS6 controlled order", true);
        double whole = twin.getBusinessInvestment().getCostOf(d.template, d.quantity);
        StringBuilder built = new StringBuilder();
        for (double share : TWIN_TILLS) {
            double till = whole * share;
            Game.Afford found = twin.sliceFor(d, till, 0);
            w.invested(d, till, 0, found);
            built.append(built.length() == 0 ? "" : ", ").append(String.format("%,d on %.0f%%", found.quantity(), share * 100));
        }
        out.printf("      controlled order: %,d %s with no earnings, tills %s of its whole cost: %s%n",
                d.quantity, d.template.getName(), java.util.Arrays.toString(TWIN_TILLS), built);
    }

    /**
     * The default playtest's city (LongPlaytest.main's seed 0): its founding
     * by hand, then its rhythm to `months` (playtestRhythm()), all of it told
     * to `quiet`. InvestCheck and ShortSellingCheck grow their city here too
     * (ScaleCheck did until ST3, which gave it a town of its own plan).
     */
    static void playtestCity(Game g, int months, PrintStream quiet) {
        PrintStream was = LongPlaytest.out, real = System.out;
        LongPlaytest.out = quiet;
        System.setOut(quiet);
        try {
            {
                g.run();
                g.getDebtManager().setAutopilot(LongPlaytest.AUTOPILOT);
                g.setRolloverMode(LongPlaytest.ROLLOVER);
                g.setRescueMode(LongPlaytest.RESCUE_AUTO ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON);
                g.setFundDial(LongPlaytest.FUND_DIAL);
                LongPlaytest.villageBuild(g, "House", 40);
                LongPlaytest.villageBuild(g, "Convenience Store", 3);
                LongPlaytest.villageBuild(g, "Mixed Farm", 2);
                LongPlaytest.run(g, 3);
                LongPlaytest.villageBuild(g, "House", 20);
                LongPlaytest.run(g, 4);
                LongPlaytest.villageBuild(g, "Convenience Store", 2);
                LongPlaytest.villageBuild(g, "Construction Depot", 1);
                LongPlaytest.run(g, 5);
                LongPlaytest.advise(g);
                LongPlaytest.run(g, 6);
                LongPlaytest.ensureSchools(g);
            }
        } finally {
            LongPlaytest.out = was;
            System.setOut(real);
        }
        playtestRhythm(g, months, quiet);
    }

    /** ...and the playtest's rhythm to `months`: a skip of its lengths, the schools, the advisor's moves and two months. */
    static void playtestRhythm(Game g, int months, PrintStream quiet) {
        PrintStream was = LongPlaytest.out, real = System.out;
        LongPlaytest.out = quiet;
        System.setOut(quiet);
        try {
            {
                int stop = 0;
                while (g.getMonth() < months) {
                    stop++;
                    int skip = switch (stop % 6) { case 0 -> 100; case 1 -> 12; case 2 -> 24; case 3 -> 60; case 4 -> 6; default -> 120; };
                    LongPlaytest.run(g, Math.min(skip, months - g.getMonth()));
                    if (g.getMonth() >= months) break;
                    LongPlaytest.ensureSchools(g);
                    for (int move = 0; move < LongPlaytest.movesPerLook() && g.getMonth() < months; move++) {
                        if (LongPlaytest.advise(g) == null) break;
                        LongPlaytest.run(g, 1);
                    }
                    LongPlaytest.run(g, Math.min(2, months - g.getMonth()));
                }
            }
        } finally {
            LongPlaytest.out = was;
            System.setOut(real);
        }
    }

    /* ============== 3. the trim's search on its own ============== */

    static void search() {
        out.println("\n--- 3. largest order sizes on ranges and on gaps ---");
        int[] asks = { 0 };
        int boundaries = 0, wrong = 0, over = 0, most = 0;
        String first = null;
        for (int q = 1; q <= 300; q++) {
            for (int b = 0; b <= q; b++) {
                final int line = b;
                asks[0] = 0;
                long found = Game.largestMonotoneSlice(1, q, n -> { asks[0]++; return n <= line; });
                boundaries++;
                most = Math.max(most, asks[0]);
                if (asks[0] > Game.deskCallsMost(q)) over++;
                if (found != b) { wrong++; if (first == null) first = "order " + q + ", line " + b + ": found " + found; }
            }
        }
        int[] big = { Integer.MAX_VALUE, 1_000_000_000, 123_456_789, 65_536, 65_537 };
        for (int q : big) {
            for (long b : new long[] { 0, 1, 2, q / 3, q / 2, q - Game.COUNTDOWN_SLICES - 1, q - Game.COUNTDOWN_SLICES,
                    q - Game.COUNTDOWN_SLICES + 1, q - 1000, q - 1, q }) {
                if (b < 0) continue;
                final long line = b;
                asks[0] = 0;
                long found = Game.largestMonotoneSlice(1, q, n -> { asks[0]++; return n <= line; });
                boundaries++;
                most = Math.max(most, asks[0]);
                if (asks[0] > Game.deskCallsMost(q)) over++;
                if (found != b) { wrong++; if (first == null) first = "order " + q + ", line " + b + ": found " + found; }
            }
        }
        out.printf("      %,d orders, each at every line from none to all for orders to 300, and eleven lines at five"
                + " orders to the int limit; at most %d asks (deskCallsMost of the int limit: %d)%n",
                boundaries, most, Game.deskCallsMost(Integer.MAX_VALUE));
        if (first != null) out.println("      first that differs: " + first);
        same("on a test that holds on a run from one, the search finds the countdown's slice every time", wrong, 0);
        same("...and never asks more than deskCallsMost() times", over, 0);

        // A test that does not hold on a run from one: a run, a gap, and a slice that passes above it.
        java.util.Random rng = new java.util.Random(54);
        int tried = 0, insideCounted = 0, insideWrong = 0, boundaryWrong = 0, differed = 0;
        for (int i = 0; i < 20_000; i++) {
            int q = 1 + rng.nextInt(i % 2 == 0 ? 40 : 5000);
            java.util.BitSet pass = new java.util.BitSet(q + 2);
            pass.set(1, 1 + rng.nextInt(q + 1));
            for (int j = rng.nextInt(4); j > 0; j--) pass.set(1 + rng.nextInt(q));
            int byCount = 0;
            for (int n = q; n >= 1; n--) if (pass.get(n)) { byCount = n; break; }
            long found = Game.largestSlice(1, q, n -> pass.get((int) n));
            tried++;
            if (q - byCount < Game.COUNTDOWN_SLICES) {
                insideCounted++;
                if (found != byCount) insideWrong++;
            } else {
                if (found != byCount) differed++;
                if (found > 0 ? !pass.get((int) found) || (found < q && pass.get((int) found + 1)) : byCount != 0 && found != 0) boundaryWrong++;
            }
        }
        out.printf("      %,d tests that pass, fail and pass again: %,d decided inside the counted slices; of the rest,"
                + " %,d found another slice than the countdown's%n", tried, insideCounted, differed);
        assertTrue("fixture: some were decided inside the counted slices, and some below them",
                insideCounted > 0 && insideCounted < tried);
        same("where the countdown stops inside Game.COUNTDOWN_SLICES, the search stops where it does", insideWrong, 0);
        same("...and below them it finds a slice that passes with the next one up failing", boundaryWrong, 0);
        same("...and below them it still finds the countdown's largest passing count", differed, 0);
    }

    /* ============== 4. Mortgage.decide() on a grid ============== */

    static void grid() {
        out.println("\n--- 4. Mortgage.decide() against its count, on a grid of tills, incomes, rates and costs ---");
        int cases = 0, differ = 0, trimmed = 0, refusedShort = 0, refusedTest = 0, kinked = 0, carryBites = 0;
        long readBySearch = 0, readByCount = 0;
        String first = null;
        double premium = 1 + Mortgage.premiumRate();
        // BA1: the shortfall is grown by the order's carry, which is at least 1 and rises with the order (BusinessInvestment,
        // THE WAIT GROWS WITH THE ORDER): none, a gentle one that starts above nothing, and a steep one that grows with the
        // square root of the order. The search halves because the test stays a run from one under any of them.
        LongToDoubleFunction[] carries = {
                n -> 1,
                n -> Math.pow(1 + .04 / 12, 3 + .7 * n),
                n -> Math.pow(1 + .09 / 12, 12 * Math.sqrt(n)) };
        for (LongToDoubleFunction carryOf : carries)
        for (double a : new double[] { 300, 1234.5 })
        for (double b : new double[] { 0, 50 })
        for (double m : new double[] { 1, 3 })
        for (double y : new double[] { 0, 10, 100 }) {
            LongToDoubleFunction costOf = n -> a * n + b * Math.max(0, m * n - y);
            double c1 = costOf.applyAsDouble(1);
            double[] tills = { -50, 0, 1, Mortgage.ownFundsFor(c1) - .01, Mortgage.ownFundsFor(c1),
                    .3 * c1, .2 * costOf.applyAsDouble(5), costOf.applyAsDouble(20),
                    .17 * costOf.applyAsDouble(100), 1e6 };
            for (double rate : new double[] { 0, .04, .09 }) {
                double one = Mortgage.payment(Mortgage.loanFor(c1) * premium, rate, Mortgage.MORTGAGE_AMORTIZATION_MONTHS);
                for (double noiTimes : new double[] { -1, 0, .5, 1.2, 1.5, 3, 10 })
                for (double cash : tills)
                for (int asked : new int[] { 1, 2, 3, 7, 16, 50, 200 }) {
                    double noi = noiTimes * one;
                    long[] reads = { 0 };
                    LongToDoubleFunction counted = n -> { reads[0]++; return costOf.applyAsDouble(n); };
                    Mortgage.Decision found = Mortgage.decide(asked, counted, cash, noi, rate, carryOf);
                    readBySearch += reads[0];
                    reads[0] = 0;
                    Mortgage.Decision byCount = decidedByCount(asked, counted, cash, noi, rate, carryOf);
                    readByCount += reads[0];
                    cases++;
                    // ...and the carry is what decided it: the same order without one is another answer.
                    if (carryOf.applyAsDouble(1) > 1 && !byCount.equals(decidedByCount(asked, costOf, cash, noi, rate, n -> 1))) carryBites++;
                    if (!found.equals(byCount)) {
                        differ++;
                        if (first == null) first = String.format("asked %d, cash %.2f, noi %.4f, rate %.2f: %s against %s",
                                asked, cash, noi, rate, found, byCount);
                    }
                    if (byCount.quantity() > 0 && byCount.quantity() < asked) trimmed++;
                    if (byCount.quantity() == 0) { if (byCount.shortOfDown()) refusedShort++; else refusedTest++; }
                    if (b > 0 && m * byCount.quantity() > y && byCount.quantity() > 0) kinked++;
                }
            }
        }
        out.printf("      %,d orders: %,d trimmed, %,d held for the down payment, %,d declined by the lender,"
                + " %,d past the yard; %,d costs read against the count's %,d%n",
                cases, trimmed, refusedShort, refusedTest, kinked, readBySearch, readByCount);
        if (first != null) out.println("      first that differs: " + first);
        assertTrue("fixture: the grid trims, holds for the down payment, declines, and runs past the yard",
                trimmed > 0 && refusedShort > 0 && refusedTest > 0 && kinked > 0);
        out.printf("      %,d of them decided otherwise than they would with no carry (BA1)%n", carryBites);
        assertTrue("fixture: the carry decides some order on the grid - the same order with no wait is another answer", carryBites > 0);
        same("every order on the grid is the count's: its size, what trimmed it and the facts for one, under each carry", differ, 0);
        assertTrue("...reading fewer costs than the count", readBySearch < readByCount);
    }

    /* ============== 5. a window a bond opens, caused (OS1) ============== */

    /** The order the window is caused in: Retail's Convenience Stores, more than the counted slices and past the doubling's steps (94, 78, 76, 72, 64, 48, 16, 1) of the window. */
    static final int WINDOW_ORDER = 94;
    /** The slices the till pays for, which fail at the sector's own rate: two and four, so the doubling's last step (slice 1) is not in the window... */
    static final int[] WINDOW_TILLS = { 2, 4 };
    /** ...and how many slices past the till the bank's room reaches, which a bond raises whole and may pass: a window of that many at most. */
    static final int[] WINDOW_ROOMS = { 3, 6, 9 };
    /** The profit of a building the sweep starts at, as a share of a twelfth of its cost (a building that earns its cost a year at 100%)... */
    static final double WINDOW_PROFIT_FROM = .005;
    /** ...ends at... */
    static final double WINDOW_PROFIT_TO = 1;
    /** ...and steps by. */
    static final double WINDOW_PROFIT_STEP = 1.04;

    /**
     * THE WINDOW'S GATE (OS1). A slice the bank's room raises whole may be judged at a bond's cheaper rate (month 1226: 14%
     * against the sector's 17.8%), and the interest test is the same inequality whether the rate falls or the amount it is
     * struck on does: a building's earnings against 1.25 times a month's interest on an amount at a rate. The city's own
     * bidders do not price a bond under the loan in the playtest's city at COPY_MONTH (the coupon is the loan's less its
     * fees: 12.96% against 12.88%), so the window is caused through the seam the check has for another rule
     * (Game.setOrderGate()): the slices the till pays for are tested on their whole cost, as the game does; the slices past
     * it that the room raises whole (up to `room` dollars borrowed) on what they borrow, which is what a rate that much
     * cheaper would make of them; the slices past the room on their whole cost again.
     */
    static ham.citybuildersim.sectors.SpreadPlanner.MoneyGate windowGate(double room) {
        return new ham.citybuildersim.sectors.SpreadPlanner.MoneyGate() {
            @Override public double testedOn(double cost, double cash) {
                double borrowed = Math.max(0, cost - Math.max(0, cash));
                return borrowed > 0 && borrowed <= room ? borrowed : Math.max(0, cost);
            }
            @Override public String words() { return "the interest on what the room raises, on the whole cost otherwise"; }
            @Override public String toString() { return "WINDOW (room " + room + ")"; }
        };
    }

    /**
     * THE WINDOW, CAUSED (OS1, 2026-11-01). EP1's path at the factor met a slice test that fails at the till's slices,
     * passes at a few past it and fails again past the bank's room (month 1226, Retail's 94 Convenience Stores: 1 to 4
     * failing, 5 to 10 passing on a bond, 11 to 94 failing), which the countdown found at 10 and the search, doubling
     * down by 1, 2, 4, 8, 16, 32 and 64 from the 79th, did not. The window is made here instead of waited for: the
     * playtest's city at COPY_MONTH asked the rule of windowGate() with a till of WINDOW_TILLS slices and a room of
     * WINDOW_ROOMS, the profit of a building swept from where nothing carries to where everything does, so that at some
     * profit the till's slices fail and the first past them pass. Every order of the sweep is put to the search
     * (Game.sliceFor(), which books nothing) and to the countdown, and must come out the same; and the same windows are
     * put to Game.largestSlice() on tests of their own.
     */
    static void window(Path root) throws Exception {
        out.println("\n--- 5. a window a bond opens: " + WINDOW_ORDER + " Convenience Stores, a till of a few, a room past it, the profit swept ---");
        GameFiles files = new GameFiles(root.resolve("window"), root.resolve("window-no-legacy"));
        Game g = new Game(files, LongPlaytest.founding());
        quietly(g::run);
        BuildingsTemplate store = null;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (t.getName().equals("Convenience Store")) store = t;
        assertTrue("fixture: the city has Convenience Stores", store != null && store.getSector() != null);
        BusinessInvestment plans = g.getBusinessInvestment();
        String sector = store.getSector();
        double one = plans.getCostOf(store, 1);
        emptyOrders(g, store, one);
        int cases = 0, windows = 0, differ = 0, overDesk = 0; long widest = 0;
        String first = null;
        for (int till : WINDOW_TILLS) {
            for (int room : WINDOW_ROOMS) {
                double cash = plans.getCostOf(store, till);
                // The room raises the slices past the till up to `room` of them whole, and half a slice more.
                g.setOrderGate(windowGate(plans.getCostOf(store, till + room) - cash + one / 2));
                for (double profit = one / 12 * WINDOW_PROFIT_FROM; profit <= one / 12 * WINDOW_PROFIT_TO; profit *= WINDOW_PROFIT_STEP) {
                    BusinessInvestment.Decision d = new BusinessInvestment.Decision(sector, store, WINDOW_ORDER, "", true);
                    Game.Afford found = g.sliceFor(d, cash, profit);
                    Game.Afford byCount = investedByCount(g, d, cash, profit);
                    boolean tillFails = g.sliceFor(new BusinessInvestment.Decision(sector, store, 1, "", true), cash, profit).quantity() == 0;
                    cases++;
                    if (byCount.quantity() > till && tillFails) { windows++; widest = Math.max(widest, byCount.quantity() - till); }
                    if (found.quantity() != byCount.quantity() || found.atPrime() != byCount.atPrime()
                            || Double.compare(found.firstRate(), byCount.firstRate()) != 0) {
                        differ++;
                        if (first == null) first = String.format("till %d, room %d, a building earning %.4f: %s against the count's %s",
                                till, room, profit, found, byCount);
                    }
                    if (found.deskCalls() > Game.deskCallsMost(WINDOW_ORDER)) {
                        if (overDesk == 0) out.printf("      first desk excess: till %d, room %d, profit %.8g, %s%n",
                                till, room, profit, found);
                        overDesk++;
                    }
                }
            }
        }
        g.setOrderGate(null);
        out.printf("      %,d orders of %d Convenience Stores swept (a till of %s slices, a room of %s past it): %,d trimmed by the countdown"
                + " into a slice past the till while the till's slices fail, the widest by %d%n", cases, WINDOW_ORDER,
                java.util.Arrays.toString(WINDOW_TILLS), java.util.Arrays.toString(WINDOW_ROOMS), windows, widest);
        if (first != null) out.println("      first that differs: " + first);
        assertTrue("fixture: the sweep caused windows - the countdown trims into a slice past the till's while the till's slices fail", windows > 0);
        same("every order of the sweep is the countdown's: its slice, its \"at prime\" and its rate at the whole order", differ, 0);
        same("...and none asks the bond desk more than Game.deskCallsMost() times", overDesk, 0);

        // The same on tests of their own: a window of passing slices past the till's, nothing else passes.
        int tests = 0, windowWrong = 0, doublingMisses = 0, over = 0;
        int[] asks = { 0 };
        for (int q : new int[] { 20, 40, WINDOW_ORDER, 200, 1000, 65_537 }) {
            for (int till = 0; till <= Math.min(40, q); till++) {
                for (int width = 1; width <= 40 && till + width <= q - Game.COUNTDOWN_SLICES; width++) {
                    final int lo = till + 1, hi = till + width;
                    asks[0] = 0;
                    long found = Game.largestMonotoneSlice(lo, q, n -> { asks[0]++; return n <= hi; });
                    tests++;
                    if (found != hi) windowWrong++;
                    if (asks[0] > Game.deskCallsMost(q)) over++;
                    if (Game.largestMonotoneSlice(1, q, n -> n >= lo && n <= hi) != hi) doublingMisses++;
                }
            }
        }
        out.printf("      %,d windows on tests of their own, each from one past the till: bisection from one misses %,d of them%n", tests, doublingMisses);
        assertTrue("fixture: bisection from one misses some windows, so its range must begin at the window", doublingMisses > 0);
        same("the search finds the window's last slice, the countdown's, in every one", windowWrong, 0);
        same("...within deskCallsMost() asks", over, 0);

        // ...and a first slice that borrows named where the test is a run from one changes nothing.
        int wrong = 0, runs = 0;
        for (int q = 1; q <= 150; q++) {
            for (int b = 0; b <= q; b++) {
                final int line = b;
                for (int borrows : new int[] { 0, 1, b / 2 + 1, b, b + 1, q + 1 }) {
                    asks[0] = 0;
                    int start = borrows > 0 && borrows <= line ? borrows : 1;
                    long found = Game.largestMonotoneSlice(start, q, n -> { asks[0]++; return n <= line; });
                    runs++;
                    if (found != b || asks[0] > Game.deskCallsMost(q)) wrong++;
                }
            }
        }
        out.printf("      %,d runs from one, each with six first slices that borrow named%n", runs);
        same("on a test that holds on a run from one the first slice that borrows changes nothing, and asks within deskCallsMost()", wrong, 0);
    }

    static void emptyOrders(Game g, BuildingsTemplate store, double income) {
        int[] evaluated = {0};
        g.setOrderGate(new ham.citybuildersim.sectors.SpreadPlanner.MoneyGate() {
            @Override public double testedOn(double cost, double cash) { evaluated[0]++; return 0; }
            @Override public String words() { return "empty order must not reach the money gate"; }
        });
        for (long quantity : new long[] {0, -1, Long.MIN_VALUE}) {
            var empty = new BusinessInvestment.Decision(store.getSector(), store, quantity, "empty order", true);
            Game.Afford found = g.sliceFor(empty, 0, income);
            Game.Afford byCount = investedByCount(g, empty, 0, income);
            assertTrue("a quantity of " + quantity + " never quotes a candidate and agrees with the empty countdown",
                    found.equals(byCount) && evaluated[0] == 0);
        }
        g.setOrderGate(null);
    }

    /* ============== 6. the order's size is the gap and the plots (BA1) ============== */

    /**
     * ORDER SIZE, A FORMULA (BA1). It was a search for the most that would open inside MAX_ORDER_MONTHS (0.7.54 halved it
     * where 0.7.17 counted), reading a wait at every step; with no cap on orders it is the gap and the plots and reads no
     * wait: ceil(shortfall / capacity), floored at one, capped by what the city has land to sell. Asked of the countdown
     * that stands for it (sizedByCount(): up from one until the capacity covers the shortfall), on a grid of shortfalls
     * and capacities that are exact in a double (whole and half numbers), for the city's templates with the most room,
     * with the least and with none; and past the int range, where the cast saturates and the plots decide.
     */
    static void orderSizes(Game g) {
        out.println("\n--- 6. orderSize() is the gap and the plots, the countdown's first cover, and reads no wait (BA1) ---");
        BusinessInvestment plans = g.getBusinessInvestment();
        /*
         * THE ROOM IS GIVEN, NOT WAITED FOR (BA1, 2026-11-05). With no cap on a business's order the playtest's city builds on all of its
         * ground: at month 1320 it owns 131 million square feet and has 67.5 of them free, so every building that has a land need has no plot
         * (145 of the 148 templates; the other three need none and have Integer.MAX_VALUE) and the section had no building with room to
         * tell from one with less. The ground is owned, as a city buys it, to a thousand of the smallest building's plots, and handed to
         * the investors the way Game.refreshLand() does: the smallest then has a thousand plots, the largest has none, and the rest lie between.
         */
        double smallest = Double.MAX_VALUE;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (t.getLandSqFt() > 0) smallest = Math.min(smallest, t.getLandSqFt());
        LandManager ground = g.getLandManager();
        ground.setOwnedSqFt(ground.getOwnedSqFt() + ROOM_GIVEN_PLOTS * smallest);
        plans.setLandAvailable(ground.getAvailableSqFt(), ground.getPricePerSqFt());
        plans.setLandAvailableForWorks(ground.freeForAnyone(true));
        plans.setLandAvailableForRuns(ground.freeForAnyone(LandManager.Use.RUN));
        BuildingsTemplate roomiest = null, tightest = null, landless = null;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            int plots = plans.plotsAvailableFor(t);
            if (plots == 0 && landless == null) landless = t;
            if (plots >= 1 && plots < Integer.MAX_VALUE && (roomiest == null || plots > plans.plotsAvailableFor(roomiest))) roomiest = t;
            if (plots >= 1 && plots < Integer.MAX_VALUE && (tightest == null || plots < plans.plotsAvailableFor(tightest))) tightest = t;
        }
        assertTrue("fixture: the city has room for some building, and not the same room for all of them", roomiest != null && tightest != null
                && plans.plotsAvailableFor(roomiest) > plans.plotsAvailableFor(tightest));
        if (roomiest == null) return;
        out.printf("      plots: %s %,d, %s %,d%s%n", roomiest.getName(), plans.plotsAvailableFor(roomiest), tightest.getName(),
                plans.plotsAvailableFor(tightest), landless == null ? "" : ", none for " + landless.getName());
        BuildingsTemplate[] templates = landless == null ? new BuildingsTemplate[] { roomiest, tightest }
                : new BuildingsTemplate[] { roomiest, tightest, landless };
        double[] capacities = { 1, 2, 3, 7, 12.5, 40, 120 };
        double[] shortfalls = { -50, 0, .5, 1, 2, 3, 7, 12, 12.5, 13, 40, 100, 999, 1000.5, 24_000, 600 * 120, 1e6 };
        int cases = 0, differ = 0, capped = 0, floored = 0, covers = 0;
        String first = null;
        for (BuildingsTemplate t : templates) {
            int plots = plans.plotsAvailableFor(t);
            for (double cap : capacities) {
                for (double gap : shortfalls) {
                    int found = plans.orderSize(gap, cap, t), byCount = sizedByCount(plans, t, gap, cap);
                    cases++;
                    if (found != byCount) {
                        differ++;
                        if (first == null) first = String.format("%s, gap %.1f of %.1f: %d against the count's %d", t.getName(), gap, cap, found, byCount);
                    }
                    if (plots >= 1 && found == plots && Math.ceil(gap / cap) > plots) capped++;
                    if (plots >= 1 && gap <= 0 && found == 1) floored++;
                    // ...and a size under the plots is the fewest that cover the gap: n of them cover it, one fewer does not.
                    if (plots >= 1 && found < plots && gap > 0 && found * cap >= gap && (found == 1 || (found - 1) * cap < gap)) covers++;
                }
            }
        }
        out.printf("      %,d sizes asked: %,d cut to the plots, %,d floored at one for no gap, %,d the fewest that cover the gap%n",
                cases, capped, floored, covers);
        if (first != null) out.println("      first that differs: " + first);
        assertTrue("fixture: the grid reaches the plots, the floor, and sizes in between", capped > 0 && floored > 0 && covers > 0);
        same("every size on the grid is the countdown's first cover of the gap, at least one, at most the plots", differ, 0);
        same("a shortfall that needs 600 of a building is 600 of them (or the plots, where fewer hold them): no wait cuts it",
                plans.orderSize(600, 1, roomiest), Math.min(600, plans.plotsAvailableFor(roomiest)));
        // Past the int range the cast saturates; the plots decide, and nothing wraps to a negative order.
        same("a gap past the int range is the plots, not a wrapped order", plans.orderSize(1e13, 1, roomiest), plans.plotsAvailableFor(roomiest));
        same("...and a building with no capacity to count is one (or none where there is no ground)",
                plans.orderSize(5_000, 0, roomiest), Math.min(1, plans.plotsAvailableFor(roomiest)));
        if (landless != null) same("a building the city has no ground for is none, whatever the gap", plans.orderSize(1e6, 1, landless), 0);
    }

    /* =====================================================================
       THE WATCH: every order the game decides, asked of the countdown too
       ===================================================================== */

    static final class Watch implements BusinessInvestment.OrderWatch {
        final Game g;
        int invested, investedDiffer, trimmed, refused, searched; long deepest, largestInvested;
        int mostDeskCalls, mostCountDeskCalls, overBound;
        int mortgaged, mortgagedDiffer, mortgagedTrimmed, mortgagedRefused; long largestMortgage;
        /** BA1: orders whose whole size carried an interest over its cost's own (the carry over 1), judged on their interest and on a mortgage; the most the carry grew a cost by. */
        int carried, mortgageCarried;
        double mostCarry = 1;
        /** BA1: landlords' orders whose building the hook's costs did not name to one template. */
        int mortgageUnnamed;
        String firstDiffer;

        Watch(Game g) { this.g = g; }

        @Override
        public void invested(BusinessInvestment.Decision d, double cash, double perUnitProfit, Game.Afford found) {
            compare(d, found, investedByCount(g, d, cash, perUnitProfit));
        }

        @Override
        public void invested(BusinessInvestment.Decision d, double cash, LongToDoubleFunction earns, Game.Afford found) {
            compare(d, found, investedByCountNative(g, d, cash, earns));
        }

        private void compare(BusinessInvestment.Decision d, Game.Afford found, Game.Afford byCount) {
            invested++;
            largestInvested = Math.max(largestInvested, d.quantity);
            BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
            double carry = g.getBusinessInvestment().carryOf(d.template, d.quantity,
                    credit.getPrimeRate() + credit.getRecordSurcharge(d.sector));
            if (carry > 1) carried++;
            if (carry > mostCarry && carry < Double.POSITIVE_INFINITY) mostCarry = carry;
            if (byCount.quantity() > 0 && byCount.quantity() < d.quantity) {
                trimmed++;
                deepest = Math.max(deepest, d.quantity - byCount.quantity());
            }
            if (byCount.quantity() == 0) refused++;
            if (d.quantity - byCount.quantity() >= Game.COUNTDOWN_SLICES) searched++;
            mostDeskCalls = Math.max(mostDeskCalls, found.deskCalls());
            mostCountDeskCalls = Math.max(mostCountDeskCalls, byCount.deskCalls());
            if (found.deskCalls() > Game.deskCallsMost(d.quantity)) {
                out.printf("      desk excess: %s %,d, %s; countdown asked %d%n",
                        d.template.getName(), d.quantity, found, byCount.deskCalls());
                overBound++;
            }
            boolean sameAnswer = found.quantity() == byCount.quantity() && found.atPrime() == byCount.atPrime()
                    && Double.compare(found.firstRate(), byCount.firstRate()) == 0;
            if (!sameAnswer) {
                investedDiffer++;
                note(String.format("month %d, %s %,d %s: %s against the count's %s", g.getMonth(), d.sector,
                        d.quantity, d.template.getName(), found, byCount));
            }
        }

        @Override
        public void mortgaged(long asked, LongToDoubleFunction costOf, LongToDoubleFunction noiOf, double cash, double noiPerUnit,
                              double annualRate, Mortgage.Decision found) {
            mortgaged++;
            largestMortgage = Math.max(largestMortgage, asked);
            LongToDoubleFunction carryOf = carryOfTheOrder(asked, costOf);
            if (carryOf == null) {
                // ...no single building by those costs: the order is judged without a carry, and counted, for the fixture to refuse.
                mortgageUnnamed++;
                carryOf = n -> 1;
            } else if (carryOf.applyAsDouble(asked) > 1) {
                mortgageCarried++;
            }
            // ...each count read at its own rent roll, as the lender reads each slice since RES3 (0f710131e): the whole
            // order's figure read every count at its average, and 29 of 168 mortgages to m500 differed (RES3c, 2026-11-25).
            Mortgage.Decision byCount = decidedByCount(asked, costOf, cash, noiOf, annualRate, carryOf);
            if (byCount.quantity() > 0 && byCount.quantity() < asked) mortgagedTrimmed++;
            if (byCount.quantity() == 0) mortgagedRefused++;
            if (!found.equals(byCount)) {
                mortgagedDiffer++;
                note(String.format("month %d, a mortgage on %,d: %s against the count's %s", g.getMonth(), asked, found, byCount));
            }
        }

        /**
         * The carry the game grew the landlord's shortfall by (Game.lenderReads(): BusinessInvestment.carryOf() of the
         * building at the insured rate). The hook is told what n cost, not the building, so the building is the one
         * template whose cost of one, of two and of the order is the hook's, to the bit; null where none is, or where
         * several are that carry differently. The costs are the game's own at this moment, nothing having been built yet.
         */
        LongToDoubleFunction carryOfTheOrder(long asked, LongToDoubleFunction costOf) {
            BusinessInvestment plans = g.getBusinessInvestment();
            double insured = g.getEconomyManager().getBusinessDebtManager().getInsuredMortgageRate();
            double one = costOf.applyAsDouble(1), two = costOf.applyAsDouble(2), all = costOf.applyAsDouble(asked);
            BuildingsTemplate named = null;
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                // A landlord's home is priced at the door since FB15 (HN1-A, Game.doorPriceOf()); the planner's price otherwise.
                boolean planner = Double.compare(plans.getCostOf(t, 1), one) == 0 && Double.compare(plans.getCostOf(t, 2), two) == 0
                        && Double.compare(plans.getCostOf(t, asked), all) == 0;
                if (!planner && (Double.compare(g.doorPriceOf(t, 1), one) != 0 || Double.compare(g.doorPriceOf(t, 2), two) != 0
                        || Double.compare(g.doorPriceOf(t, asked), all) != 0)) continue;
                if (named != null && Double.compare(plans.carryOf(named, asked, insured), plans.carryOf(t, asked, insured)) != 0) return null;
                if (named == null) named = t;
            }
            if (named == null) return null;
            final BuildingsTemplate building = named;
            return n -> plans.carryOf(building, n, insured);
        }

        void note(String s) { if (firstDiffer == null) firstDiffer = s; }

        void report(String what) {
            out.printf("      %s: %,d judged on their interest (the largest %,d; %,d trimmed, the deepest by %,d; %,d refused;"
                    + " %,d trimmed past the counted slices), %,d on a mortgage (the largest %,d; %,d trimmed, %,d refused)%n",
                    what, invested, largestInvested, trimmed, deepest, refused, searched, mortgaged, largestMortgage,
                    mortgagedTrimmed, mortgagedRefused);
            out.printf("      the wait counted (BA1): %,d of the interest orders and %,d of the mortgages had a carry over 1 at their"
                    + " whole size, the most %.4f on a judged order%n", carried, mortgageCarried, mostCarry);
            out.printf("      the bond desk asked at most %,d times an order, where the countdown asked it %,d times%n",
                    mostDeskCalls, mostCountDeskCalls);
            if (firstDiffer != null) out.println("      first that differs: " + firstDiffer);
        }

        void verdicts(String what) {
            same("every trim and refusal in " + what + " is the countdown's, with its rate and its \"at prime\"", investedDiffer, 0);
            same("every mortgage in " + what + " is the count's, with what trimmed it and the facts for one", mortgagedDiffer, 0);
            same("no order in " + what + " asked the bond desk more than Game.deskCallsMost() times", overBound, 0);
        }
    }

    /* =====================================================================
       THE COUNTDOWNS, AS THEY STOOD IN 0.7.53 (and the size's, as BA1's formula counts it)
       ===================================================================== */

    /**
     * BusinessInvestment.orderSize()'s count (BA1): up from one, the first number of buildings whose capacity covers the
     * shortfall, never more than the plots, and one for a building with no capacity to count. The countdown the formula
     * (ceil of the gap over a building's capacity, at least one, at most the plots) is the closed form of.
     */
    static int sizedByCount(BusinessInvestment plans, BuildingsTemplate template, double shortfall, double capacityPerUnit) {
        int plots = plans.plotsAvailableFor(template);
        if (!(capacityPerUnit > 0)) return Math.min(1, plots);
        int n = 1;
        while (n < plots && n * capacityPerUnit < shortfall) n++;
        return Math.min(n, plots);
    }

    /** Mortgage.decide()'s count: down from what was asked, the lender's test on the shortfall grown by the order's carry (BA1; n -> 1 for none). */
    static Mortgage.Decision decidedByCount(long asked, LongToDoubleFunction costOf,
                                            double cash, double noiPerUnit, double annualRate, LongToDoubleFunction carryOf) {
        return decidedByCount(asked, costOf, cash, n -> noiPerUnit, annualRate, carryOf);
    }

    /** ...with each count's own rent roll, noiOf(n) a building's rent less its carry in an order of n. */
    static Mortgage.Decision decidedByCount(long asked, LongToDoubleFunction costOf,
                                            double cash, LongToDoubleFunction noiOf, double annualRate, LongToDoubleFunction carryOf) {
        String trimmedBy = null;
        double ownForOne = Double.NaN, coverageOfOne = Double.NaN;
        boolean shortForOne = false;
        for (long n = asked; n >= 1; n--) {
            double cost = costOf.applyAsDouble(n);
            if (cash >= cost) return new Mortgage.Decision(n, trimmedBy, false, ownForOne, coverageOfOne);
            double own = Mortgage.ownFundsFor(cost);
            if (n == 1) ownForOne = own;
            // ...within the lender's rounding since FR2 (Mortgage.Slice.of(), as BusinessDebtManager.canFundMortgage()).
            if (!(cash > 0) || cash < own * (1 - 1e-9)) {
                if (n == 1) shortForOne = true;
                if (trimmedBy == null) trimmedBy = Mortgage.Decision.DOWN_PAYMENT;
                continue;
            }
            double coverage = Mortgage.coverage(noiOf.applyAsDouble(n) * n, (cost - cash) * carryOf.applyAsDouble(n), annualRate);
            if (n == 1) coverageOfOne = coverage;
            if (coverage >= Mortgage.MORTGAGE_DEBT_COVERAGE) return new Mortgage.Decision(n, trimmedBy, false, ownForOne, coverageOfOne);
            if (trimmedBy == null) trimmedBy = Mortgage.Decision.LENDERS_TEST;
        }
        return new Mortgage.Decision(0, trimmedBy, shortForOne, ownForOne, coverageOfOne);
    }

    /**
     * Game.consider()'s countdown: down from the whole order, the bond desk
     * asked for every slice that borrows - and since 0.7.113 each slice asked
     * the test on what the game's rule tests (Game.orderGate()): its whole
     * cost, at prime too (Jerus's decisions A and A13; Game, ON ITS WHOLE
     * COST), where 0.7.53's asked it of what the slice borrowed. The
     * countdown asks the game's question; only the way down is 0.7.53's.
     */
    static Game.Afford investedByCount(Game g, BusinessInvestment.Decision decision, double cash, double perUnitProfit) {
        return investedByCount(g, decision, cash, n -> perUnitProfit * n,
                n -> g.getBusinessInvestment().getCostOf(decision.template, n));
    }

    static Game.Afford investedByCountNative(Game g, BusinessInvestment.Decision decision, double cash, LongToDoubleFunction earns) {
        return investedByCount(g, decision, cash, earns, n -> doorCost(g, decision.template, n));
    }

    static double doorCost(Game game, BuildingsTemplate t, long n) {
        return game.quoteBuild(t, n).total + game.orderLandCost(t, n);
    }

    private static Game.Afford investedByCount(Game g, BusinessInvestment.Decision decision, double cash,
                                               LongToDoubleFunction earns, LongToDoubleFunction prices) {
        BusinessInvestment plans = g.getBusinessInvestment();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        boolean banned = credit.isBorrowingBlocked(decision.sector);
        long affordable = 0; int deskCalls = 0;
        boolean atPrime = false, unstaffed = false, unstaffedAtPrime = false;
        double firstRate = Double.NaN;
        for (long n = decision.quantity; n >= 1; n--) {
            double cost = prices.applyAsDouble(n);
            double borrowed = Math.max(cost - cash, 0);
            if (banned && borrowed > 0) {
                // ...the refusal's rate under a ban is the till's, no new debt (SCW1, FC2-N: the game's Slices.passes()).
                if (n == decision.quantity) firstRate = credit.projectRate(decision.sector, 0);
                continue;
            }
            if (decision.farmFloor && !plans.order(decision.sector, decision.template, n).passesFarmFloor()) continue;
            double rate = credit.projectRate(decision.sector, borrowed);
            if (n == decision.quantity) firstRate = rate;
            BusinessDebtManager.Plan plan = null;
            if (borrowed > 0) {
                plan = g.getBondMarket().plan(decision.sector, borrowed, rate, credit.projectLoanRoom(decision.sector, borrowed),
                        credit.projectBondRoom(decision.sector, borrowed), borrowed, g.getMonth());
                deskCalls++;
            }
            double tested = plan != null && plan.hasBond() && plan.covers() ? plan.blendedRate() : rate;
            double on = g.orderGate().testedOn(cost, cash);
            // ...grown over the order's wait since BA1 (BusinessInvestment.carryOf(), at the rate it is tested at; a till that pays is not grown).
            double carry = plans.carryOf(decision.template, n, tested);
            double profit = earns.applyAsDouble(n);
            boolean carries = plans.servicesItsOwnDebt(profit, on > 0 ? on * carry : on, tested);
            if (carries && decision.staffs(n)) {
                affordable = n;
                break;
            }
            if (carries) unstaffed = true;
            double prime = credit.getPrimeRate() + credit.getRecordSurcharge(decision.sector);
            double carryAtPrime = plans.carryOf(decision.template, n, prime);
            if (plans.servicesItsOwnDebt(profit, on > 0 ? on * carryAtPrime : on, prime)) {
                if (carries) unstaffedAtPrime = true;
                else atPrime = true;
            }
        }
        return new Game.Afford(affordable, atPrime || (affordable == 0 && unstaffedAtPrime), firstRate, deskCalls, unstaffed);
    }
}
