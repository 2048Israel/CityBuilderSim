package ham.citybuildersim;

import ham.citybuildersim.sectors.LuxuryRetail;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

/**
 * What a luxury shop's post sells: its payroll over its margin at BEA's mark (LX1, 2026-11-17).
 *
 * WHY. LS1 (docs/studies/spec-labour-share.md) read Luxury Retail's payroll at 2.2% of its value added where BEA's
 * other retail (4A0) pays 41.7%, and found the gap in the sales per post: a Boutique covered 320 pieces of a $22,000
 * good a month with seven posts, so each post took 47 mean monthly wages of margin a month where BEA's take 2.4. On
 * main after CU2 it read 0.5-1.7% (LX1's notes). No harness read LuxuryRetail before this one, so nothing said what a
 * shop's post sells; LX1 struck the two shops' coverage and posts to BEA's share (LuxuryRetail, WHAT A POST SELLS).
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. THE CATALOGUE STRIKES THE SHARE. Each luxury template's payroll at the wage ladder, over the margin a full
 *      shop earns at the margin the planner builds to (the position a queue TARGET_HEADROOM over the counters
 *      strikes), on what a piece lands at, is LuxuryRetail.LABOUR_SHARE within LABOUR_SHARE_FACTOR.
 *
 *   2. A TOWN'S BOUTIQUES BOOK IT. A town given BOUTIQUES_ASKED Boutiques and a queue at the planner's margin that
 *      fills them, staffed and stocked, sells every month, and a year of its books puts payroll over value added
 *      (LS1's share: the margin less power, water and upkeep) inside the band. Twelve months summed, as LS1's probe
 *      sums them: a share is a ratio of two flows, and one month of one sector is noise.
 *
 *   3. ...AND A BOUTIQUE STILL PAYS. The investor builds against estimatedMonthlyProfit(); with a queue past the
 *      counters standing of a whole Boutique's coverage (so the estimate reads the queue, not its half-coverage
 *      fallback), a shop whose payroll is BEA's share of its margin still has the rest, so one more Boutique is worth
 *      building and no city's queue stands at a door nobody will open.
 *   4. THE SETTLED MARGIN matches Census ARTS 2022 specialty stores, within five percent of 1.92 times landed cost.
 *   5. THE FIRST DECADE of a played city staffs shops, books their workers' wages and retains a profit after tax.
 *
 * Every fixture CAUSES its condition: the town is given its shops, and Luxury Retail's planner is held so the count is
 * the fixture's, not a planner's.
 */
public class LuxuryRetailCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-96s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-96s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    static BuildingsTemplate template(Game g, String name) {
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        return null;
    }

    /** The band's floor: BEA's share over LABOUR_SHARE_FACTOR. */
    static double low() { return LuxuryRetail.LABOUR_SHARE / LuxuryRetail.LABOUR_SHARE_FACTOR; }

    /** ...and its top: BEA's share times LABOUR_SHARE_FACTOR. */
    static double high() { return LuxuryRetail.LABOUR_SHARE * LuxuryRetail.LABOUR_SHARE_FACTOR; }

    static boolean inBand(double share) { return share >= low() && share <= high(); }

    /** The fixture town's houses: enough that its workers outnumber its posts, so its wages are the ladder's and not a short town's. */
    static final int TOWN_HOUSES = 200;

    /** The Boutiques the fixture town stands, and the queue its households are given the fortune to ask for: the count is the fixture's, not the town's own demand. */
    static final int BOUTIQUES_ASKED = 2;

    /**
     * The margin the planner builds to: it orders counters while the queue at its price stands more than
     * TARGET_HEADROOM over them (LuxuryRetail.plan()), and a queue of (1 + headroom) counters strikes the position
     * (1 + headroom) / (2 + headroom) on the margin's own rule (strikeMargin()).
     */
    static double plannersMargin() {
        double h = BusinessInvestment.TARGET_HEADROOM;
        return LuxuryRetail.MARGIN_FLOOR
                + (LuxuryRetail.MARGIN_CEILING - LuxuryRetail.MARGIN_FLOOR) * (1 + h) / (2 + h);
    }

    /** A template's payroll at the wage ladder, every post filled. */
    static double ladderPayroll(BuildingsTemplate t) {
        double payroll = 0;
        for (JobType job : JobType.values()) payroll += t.getJobs(job) * PayTier.of(job).getMonthlyWage();
        return payroll;
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });

        Path dir = TempDirs.create("luxuryretailcheck");
        GameFiles files = new GameFiles(dir.resolve("data"), dir.resolve("no-legacy"));
        Game game = new Game(files);
        quietly(game::run);

        LuxuryRetail shops = game.getSectors().luxuryRetail();
        BuildingsTemplate boutique = template(game, "Boutique");
        BuildingsTemplate store = template(game, "Department Store");
        double mStar = plannersMargin();
        out.printf("   BEA's band: %.1f%% to %.1f%% (LABOUR_SHARE %.3f, factor %.1f); the planner's margin %.4fx%n",
                low() * 100, high() * 100, LuxuryRetail.LABOUR_SHARE, LuxuryRetail.LABOUR_SHARE_FACTOR, mStar);

        /* ============== 1. the catalogue strikes the share ============== */
        out.println("--- 1. the catalogue strikes the share: a full shop's payroll over its margin at the planner's margin ---");
        assertTrue("the catalogue has both luxury shops, under Luxury Retail",
                boutique != null && store != null
                        && Sectors.LUXURY_RETAIL.equals(boutique.getSector()) && Sectors.LUXURY_RETAIL.equals(store.getSector()));
        double landed = LuxuryRetail.landedCost(game.getMarkets().get(Good.LUXURIES));
        assertTrue("fixture: a piece lands at a price (" + String.format("$%.4fk", landed) + ")", landed > 0);
        for (BuildingsTemplate t : new BuildingsTemplate[]{ boutique, store }) {
            double payroll = ladderPayroll(t);
            double margin = t.getCoverage() * landed * (mStar - 1);
            double share = payroll / margin;
            long posts = 0;
            for (JobType job : JobType.values()) posts += t.getJobs(job);
            report(t.getName() + ": its payroll at the ladder over a full month's margin is in BEA's band",
                    inBand(share),
                    String.format("%.1f%%: %d posts, $%,.3fk of wages, on %,d pieces at $%,.4fk of margin each",
                            share * 100, posts, payroll, t.getCoverage(), landed * (mStar - 1)));
            out.printf("   %s: a post's month of margin is %.2f of its own wage (BEA's other retail: 2.4 at 41.7%%)%n",
                    t.getName(), (margin / posts) / (payroll / posts));
        }

        /* ============== 2. a town's Boutiques book it ============== */
        out.println("\n--- 2. a town's Boutiques book it: a year of payroll over value added inside BEA's band ---");
        double[] queueAt = new double[1];
        long[] built = new long[1];
        quietly(() -> {
            /*
             * THE FIXTURE BUYS ITS OWN TOWN, as RestaurantsCheck's does: the question is what a shop's post sells,
             * not whether a sixty-house town could afford the shops. Luxury Retail's planner is held, so the shops
             * standing are the fixture's.
             */
            game.getBusinessInvestment().holdSector(Sectors.LUXURY_RETAIL);
            game.getGovernmentInvestor().spend(-4_000_000 * PriceLevel.FACTOR);
            game.getLandManager().setOwnedSqFt(game.getLandManager().getOwnedSqFt() + 20_000_000L);
            LongPlaytest.build(game, "House", TOWN_HOUSES);
            LongPlaytest.build(game, "Convenience Store", 4);
            LongPlaytest.build(game, "Mixed Farm", 3);
            LongPlaytest.build(game, "Coal Power Plant", 1);
            LongPlaytest.build(game, "Water Treatment Plant", 1);
            LongPlaytest.build(game, "Paved Road", 6);
            game.simulateMonths(24);
            /*
             * ...AND A FORTUNE TO SPEND. A town this young has no savings past its cushion, so nobody asks a counter
             * for anything (measured: no buyer at the planner's margin after two years). The households are handed
             * what the wealth term turns into BOUTIQUES_ASKED Boutiques' queue at that margin, by equal weight,
             * and a month to plan on it.
             */
            double price = shops.getLanded() * mStar;
            double asked = BOUTIQUES_ASKED * boutique.getCoverage() * (1 + BusinessInvestment.TARGET_HEADROOM);
            double[] weight = new double[game.getHouseholdBalance().cellCount()];
            java.util.Arrays.fill(weight, 1);
            game.getHouseholdBalance().creditByWeight(asked * price / HouseholdBalance.WEALTH_SPENT_A_MONTH, weight);
            game.simulateMonths(1);
            /*
             * THE SHOPS THE FORTUNE ASKS FOR, BOUTIQUES_ASKED of them, standing at once - the question is what they
             * sell, not how long one waits on site. The queue at the planner's margin is read to show it fills them.
             */
            price = shops.getLanded() * mStar;
            queueAt[0] = game.getHouseholdBalance().luxuriesWanted(price);
            built[0] = BOUTIQUES_ASKED;
            game.buildStack(boutique, built[0], true);
            // ...and two years for the margin charged to come to its target (a sixth of the way a month, in logs).
            game.simulateMonths(24);
        });
        report("fixture: the town's households would buy at the planner's margin what BOUTIQUES_ASKED Boutiques cover",
                queueAt[0] >= BOUTIQUES_ASKED * boutique.getCoverage(),
                String.format("%,.0f pieces a month, against %,d", queueAt[0], BOUTIQUES_ASKED * boutique.getCoverage()));
        long standing = game.getBuildingManager().countByName("Boutique");
        report("fixture: the BOUTIQUES_ASKED Boutiques stand", standing == BOUTIQUES_ASKED,
                String.format("%d standing, %d built, %,d pieces of counters", standing, built[0], shops.coverage()));

        double revenue = 0, inputs = 0, payroll = 0, utilities = 0, served = 0, posts = 0, workers = 0, wanted = 0,
                margin = 0;
        int months = 12, monthsSold = 0;
        for (int m = 0; m < months; m++) {
            quietly(() -> game.simulateMonths(1));
            SectorBooks.SectorMonth books = game.getSectorBooks().get(shops);
            if (shops.getServed() > 0 && shops.getWorkers() > 0 && books.revenue() > books.inputs()) monthsSold++;
            revenue += books.revenue();
            inputs += books.inputs();
            payroll += books.payroll();
            utilities += books.electricity() + books.water() + books.maintenance();
            served += shops.getServed();
            wanted += shops.getWanted();
            posts += shops.getPostsOffered();
            workers += shops.getWorkers();
            margin += shops.getMargin();
        }
        report("fixture: the shops sold every month of the year, staffed",
                monthsSold == months,
                String.format("%d of %d months; %,.0f pieces served of %,.0f wanted, %.1f of %.1f posts filled a month, at %.3fx",
                        monthsSold, months, served / months, wanted / months, workers / months, posts / months, margin / months));
        double valueAdded = revenue - inputs - utilities;
        double share = payroll / valueAdded;
        report("a year of the town's Boutiques: payroll over value added (LS1's share) is in BEA's band",
                valueAdded > 0 && inBand(share),
                String.format("%.1f%%: $%,.3fk of payroll on $%,.3fk of margin less $%,.3fk of power, water and upkeep",
                        share * 100, payroll, revenue - inputs, utilities));
        double ladder = ladderPayroll(boutique) * standing;
        out.printf("   the town: %,d people, %.1f%% out of work; the shops paid %.2f of the ladder a filled post%n",
                game.getPopulationManager().getPopulation(), game.getPopulationManager().getUnemploymentRate() * 100,
                (payroll / workers) / (ladder / (posts / months)));
        double perPost = served / Math.max(1e-9, workers);
        out.printf("   a post sold %.2f pieces a month; before LX1 a Boutique's nameplate was 45.7%n", perPost);

        /* ============== 3. a Boutique still pays ============== */
        out.println("\n--- 3. ...and a Boutique still pays: what the investor reads is a profit ---");
        /*
         * A QUEUE PAST THE COUNTERS, so the estimate reads it: estimatedMonthlyProfit() serves what the queue leaves
         * past the counters standing and on site, up to a Boutique's coverage, and only with none past them falls
         * back to half the coverage. The households are given BOUTIQUES_ASKED + 1 Boutiques' worth more, and a month.
         */
        quietly(() -> {
            double price = shops.getLanded() * mStar;
            double more = (BOUTIQUES_ASKED + 1) * boutique.getCoverage() * (1 + BusinessInvestment.TARGET_HEADROOM);
            double[] weight = new double[game.getHouseholdBalance().cellCount()];
            java.util.Arrays.fill(weight, 1);
            game.getHouseholdBalance().creditByWeight(more * price / HouseholdBalance.WEALTH_SPENT_A_MONTH, weight);
            game.simulateMonths(1);
        });
        double past = shops.getWanted() - shops.coverage() - shops.coverageOnSite();
        report("fixture: the queue past the counters standing is a whole Boutique's coverage, so the estimate reads it",
                past >= boutique.getCoverage(),
                String.format("%,.1f pieces wanted past %,d of counters standing and %,d on site, against %,d",
                        shops.getWanted(), shops.coverage(), shops.coverageOnSite(), boutique.getCoverage()));
        double profit = game.getBusinessInvestment().order(shops, boutique, 1).profit();
        double running = game.getBusinessInvestment().order(boutique, 1).runningCosts();
        report("the investor's estimate of one more Boutique's month is a profit, after its payroll, power and water",
                profit > 0, String.format("$%,.4fk a month, after $%,.4fk of running costs", profit, running));

        out.println("\n--- 4. the settled margin is the specialty stores' (LQ2) ---");
        // Census ARTS 2022, specialty stores: 48% gross margin, or 1.92 times landed cost.
        report("the planner's settled price is within five percent of Census's 1.92 times landed cost",
                Math.abs(mStar / 1.92 - 1) < .05, String.format("%.6fx against 1.92x", mStar));

        earlyCity();

        out.println();
        out.println(fails == 0 ? "LuxuryRetailCheck: all passed" : "LuxuryRetailCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** A playtest-founded city's first ten years: real demand, shops, wages and profits. */
    static void earlyCity() {
        out.println("\n--- 5. the first ten years pay the luxury shops' workers and leave a profit (LQ2) ---");
        double[] totals = new double[4]; // payroll, net income, sales, maximum wage gap
        int[] months = new int[6]; // opening staffed, paid, audited, audit failures, startups, missing wage snapshots
        int[] lastMonth = {-1};
        record WageBill(Game city, int month, double workers, double amount) { }
        WageBill[] opening = {null};
        var observer = LongPlaytest.monthObserved;
        var passive = LongPlaytest.passiveObserver;
        try {
            // Statements bank the opening bill, before the simulation refreshes labour.
            LongPlaytest.passiveObserver = (g, before) -> {
                if (!before) return;
                long[] own = g.getSectors().luxuryRetail().postsOfferedPerTier();
                double[] wage = g.getPopulationManager().getWagesPerType();
                double[] fill = g.getPopulationManager().getJobFillRate();
                double workers = 0, bill = 0;
                for (int i = 0; i < own.length && i < wage.length; i++) {
                    workers += own[i] * fill[i];
                    bill += own[i] * wage[i] * fill[i];
                }
                opening[0] = new WageBill(g, g.getMonth(), workers, bill);
            };
            LongPlaytest.monthObserved = g -> {
                int month = g.getMonth();
                if (month > 120 || month <= lastMonth[0]) return;
                lastMonth[0] = month;
                months[2]++;
                MoneyAudit.Result audit = g.getLastMoneyAudit();
                if (audit == null || (Math.abs(audit.residual) > MoneyAudit.CENT && audit.relative() > 1e-7)) months[3]++;
                LuxuryRetail luxury = g.getSectors().luxuryRetail();
                WageBill due = opening[0];
                if (due == null || due.city() != g || due.month() + 1 != month) { months[5]++; return; }
                SectorBooks.SectorMonth b = g.getSectorBooks().get(luxury);
                if (due.workers() > 0) months[0]++;
                if (b.payroll() > 0) months[1]++;
                if (due.workers() == 0 && luxury.getWorkers() > 0) months[4]++;
                totals[0] += b.payroll();
                totals[1] += b.netIncome();
                totals[2] += luxury.getServed();
                totals[3] = Math.max(totals[3], Math.abs(b.payroll() - due.amount()));
            };
            quietly(() -> {
                Game city = LongPlaytest.probeCity(GameFiles.scratch("luxury-first-decade"), null);
                LongPlaytest.probePlay(city, 120);
            });
        } finally {
            LongPlaytest.monthObserved = observer;
            LongPlaytest.passiveObserver = passive;
        }
        report("fixture: the early city staffs luxury shops and sells pieces", months[0] > 0 && totals[2] > 0,
                String.format("%d staffed months, %.2f pieces", months[0], totals[2]));
        report("the early city's monthly money audits close", months[2] > 0 && months[3] == 0,
                String.format("%d audited months, %d failures", months[2], months[3]));
        report("fixture: startup is observed with no opening staff and newly filled posts at close", months[4] > 0,
                String.format("%d startup months", months[4]));
        report("every month books its opening filled-post wage bill, including zero-bill startup", months[1] == months[0]
                        && months[5] == 0 && totals[0] > 0 && totals[3] < 1e-9 * Math.max(1, totals[0]),
                String.format("%d of %d staffed months paid; payroll %.6f, largest wage gap %.9f, missing snapshots %d",
                        months[1], months[0], totals[0], totals[3], months[5]));
        report("the first decade's luxury shops retain a profit after wages and tax", totals[1] > 0,
                String.format("net income %.6f", totals[1]));
    }
}
