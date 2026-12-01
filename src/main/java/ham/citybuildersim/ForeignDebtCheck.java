package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

/**
 * Borrowing in somebody else's money.
 *
 * ORIGINAL SIN, which is the name the literature gives the thing this file is
 * here to prove works: a city that cannot borrow abroad in its own currency owes
 * dollars and earns local money, so a devaluation makes the debt dearer without
 * anybody having borrowed another cent. Domestic debt does the opposite -
 * inflation and devaluation quietly shrink it.
 *
 * WHAT IS ACTUALLY BEING ASKED
 *
 *   1. Does the instrument speak two currencies HONESTLY? The contract is in
 *      dollars and does not move; the city's books are in local money and must.
 *      Both, at once, with neither leaking into the other.
 *
 *   2. Do the books still balance? Foreign paper is the first city borrowing
 *      that genuinely crosses the city's edge, so MoneyAudit has three new lines
 *      and one deliberate absence - the revaluation, which is not a cash flow
 *      and must not appear as one.
 *
 *   3. Is the circular-capital hole actually closed? The whole point of foreign
 *      paper is that it does not reach the bank's book. If it does, the city is
 *      still borrowing from the institution it is recapitalising and none of
 *      this was worth building.
 *
 *   4. Does the window shut when it should, does a default cost what it is
 *      supposed to cost, and does any of it survive a reload?
 *
 *   5. Is the world's paper on the world's curve (0.7.2)? A dollar bond is
 *      worth what the world would pay for it - the foreign rate plus the
 *      term premium for the months it has left - not what the city's own
 *      dial says; the dial moving leaves it where it is, the world's view of
 *      the city moving does not; and a dollar issue is priced on the same
 *      curve it is then valued on.
 *
 *   6. Does the ladder the Finances tab draws (0.7.32) carry every payment
 *      the paper asks, each in the calendar year it is paid in, the dollar
 *      part as what the dollar paper asks, and the heaviest year never the
 *      "later" that sums many? And do the tab's other reads - the next
 *      twelve months, the coupon, each kind's principal, the rate a piece
 *      is valued at, a quote's schedule - agree with the paper, the
 *      rollover's parts add to what falls due, and the borrowing flags
 *      carry nothing else?
 *
 *   7. Does the long playtest's build, under -Dplaytest.quotedBorrowing
 *      (CC1-S, section 10; off by default, CC1-S-B), take the cheaper money
 *      by the quote for the sale itself? Not by the two rates before it: a sale of two years' tax is quoted dear abroad and goes home
 *      though the world's rate before it is the lower, and a small one goes
 *      abroad once the city's own paper is dearer; quoting books nothing.
 *
 * THE FIXTURES (FS13, 2026-11-20): a played city (tradingCity(), 60 months) is the state the sections read, and what the world prices
 * it on is SET on it, not read off what its depots earned or borrowed up to: section 2 holds the dial over the world's rate, section 8
 * hands the city its exports (earnsAbroad()) sized to its bond, and section 10 hands it exports sized to the big sale and holds the
 * dial over the world's quote for the small one.
 */
public class ForeignDebtCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-58s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) {
            fails++;
            out.printf("%-58s FAIL  %,.6f != %,.6f%n", label, actual, expected);
        } else {
            out.printf("%-58s OK%n", label);
        }
    }

    static BuildingsTemplate template(Game game, String name) {
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException("no template named " + name);
    }

    /**
     * THE PLANT THE TRADING CITY EARNS WITH, STANDING (0.7.17): the builders'
     * depots, the power, the water and the two bakeries whose bread is what
     * it sells abroad. They were ordered on site beside four hundred houses
     * and thirty roads, and since the site output is shared among
     * everything on site (BuildingManager, EVERY BUILDING GETS THE CREW IT
     * CAN USE) the bakeries waited behind the coal plant and the houses:
     * measured under round 1's first rule, at month sixty neither had
     * opened, the city had sold nothing abroad, and the dollar paper this
     * file prices was serviced out of a vault nothing refilled - its
     * currency was at 1,710 to the dollar by the reload below; on the rule
     * as shipped the same three assertions fail without it. A city that
     * earns abroad is the premise, so the plant it earns with stands from
     * the start; the houses, the shops and the roads are still built.
     */
    static void tradingPlant(Game g) {
        g.buildStack(template(g, "Construction Depot"), 4, true);
        g.buildStack(template(g, "Coal Power Plant"), 1, true);
        g.buildStack(template(g, "Water Treatment Plant"), 1, true);
        g.buildStack(template(g, "Industrial Bakery"), 2, true);
    }

    /** A small city that has been going long enough to have a credit record. */
    static Game tradingCity(Path dir) throws Exception {
        return tradingCity(dir, 0);
    }

    /**
     * ...with that many more depots standing beside the plant's and the founding yard's (PT1-M4). The works
     * department that built 400 points a month for a city nobody staffed is retired: this city's builders are
     * its depots' 50 posts each (and the yard's 20), filled from the few people it has, so on the plant's four
     * depots alone its four hundred houses stood by month 60 at 155 people, 41 a month earned abroad against
     * US$5.3M of dollar paper: the world's country premium sat at its ceiling (16%), a quarter of the exports
     * could not raise it, and the world's curve could not move a bond's value (section 8). Two more depots
     * (addStack(t, n, true), as foundingDepot() stood its one) are builders enough to raise the houses: 1,461
     * people and 962 a month earned abroad, a premium of 1.0% that a quarter of the exports raises to 4.2%.
     *
     * FS13, 2026-11-20: section 8 and RestructureCheck's dollar pump are handed their exports now (earnsAbroad()) and stand no depots for
     * them; only section 10 stands these two, for its tax.
     */
    static Game tradingCity(Path dir, int depotsStanding) throws Exception {
        return tradingCity(dir, depotsStanding, false);
    }

    /** ...the one builder of both: `levers` puts the defaults back before a month (every lever is open since OP1; tradingCityTaxed()). */
    private static Game tradingCity(Path dir, int depotsStanding, boolean levers) throws Exception {
        Game g = new Game(new GameFiles(dir.resolve("data"), dir.resolve("no-legacy")));
        g.run();
        if (levers) {
            g.getEconomyManager().getTaxPolicy().reset();
        }
        // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
        // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
        // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
        g.setCashForTest(Founding.WEALTHY_CASH);
        g.getLandManager().setOwnedSqFt(30_000_000);
        if (depotsStanding > 0) g.buildStack(template(g, "Construction Depot"), depotsStanding, true);
        g.buildStack(template(g, "House"), 400, false);
        g.buildStack(template(g, "Convenience Store"), 6, false);
        tradingPlant(g);
        g.buildStack(template(g, "Paved Road"), 30, false);
        g.simulateMonths(60);
        return g;
    }

    /**
     * ...THE SAME CITY WITH EVERY LEVER OPEN (R0), for section 10 alone: tradingCity() is BuybackCheck's, CurveCheck's and RestructureCheck's
     * as well and is left as it was. Section 10 sizes its two sales by the city's tax ("a month's tax", "two years' tax") and reads the
     * spread the quotes put on that debt, and a 1900 city has no income tax to 1916-17 and no sales tax to 1920, so its tax is the property
     * tax alone (a month's was D$10k here) and the big sale is quoted cheaper abroad than the share of home (8.09% against 14.60% at home)
     * where the premise needs it at or above. Every lever opened and the defaults put back, before a month has run.
     */
    static Game tradingCityTaxed(Path dir, int depotsStanding) throws Exception {
        return tradingCity(dir, depotsStanding, true);
    }

    /** How far over the world's rate a fixture holds the city's dial to make its own paper the dearer: a point, over the floor the paper stands on. */
    static final double DIAL_OVER_THE_WORLD = .01;

    /** The share of a full solvency stress (DebtManager.FULL_STRESS_EXPORT_YEARS of exports owed) section 8's bond is sized to: an eighth, a few points of premium with room above it for a quarter of the exports to raise. */
    static final double BOND_STRESS_SHARE = 1.0 / 8;

    /** ...and the share section 10's big sale (two years of tax) is sized to: half, so the world prices the big sale dear and the small one a twenty-fourth of it near nothing. */
    static final double BIG_SALE_STRESS_SHARE = 1.0 / 2;

    /**
     * THE EXPORTS A FIXTURE HANDS THE WORLD (FS13, 2026-11-20). The world prices the city's dollar debt against what the city sells
     * abroad (DebtManager.setTrade(), solvency and service stress), and a played city's exports are whatever its depots and bakeries
     * earned by month 60: 41 a month on four depots, 962 on six, and the premium sat at its ceiling or at a point on that. So the
     * exports are set, from the paper they are to price: a month's exports at which `owedLocal` stands at `stressShare` of
     * DebtManager.FULL_STRESS_EXPORT_YEARS of them, the solvency stress the model reads it at (the service stress follows from the
     * paper's own coupons). Set again after any press of a month, which hands them back from the accounts (Game.nextMonth()).
     */
    static void earnsAbroad(DebtManager dm, double owedLocal, double stressShare) {
        dm.setTrade(owedLocal / (12 * stressShare * DebtManager.FULL_STRESS_EXPORT_YEARS), dm.getImportCover());
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });

        /* ============ 1. the instrument speaks two currencies ============ */
        out.println("--- a bond written in dollars ---");

        DebtManager books = new DebtManager();
        books.addLongTermBond(10_000, 120, 0, .05, true);    // USD
        books.addLongTermBond(10_000, 120, 0, .05, false);   // local

        close("at parity the two are worth the same",
                books.getForeignPrincipal(), books.getDomesticPrincipal(), 1e-9);

        books.setExchangeRate(1.40);

        close("the dollars owed do not move", books.getForeignPrincipalUsd(), 10_000, 1e-9);
        close("...but what they cost at home does",
                books.getForeignPrincipal(), 14_000, 1e-6);
        close("...and the local bond has not noticed a thing",
                books.getDomesticPrincipal(), 10_000, 1e-9);

        /*
         * AND THE COUPON WITH IT, which is the half that is easy to get wrong.
         *
         * A devaluation raises the monthly payment by exactly as much as it
         * raises the principal, because the coupon is a fraction of a face that
         * is written in dollars. An instrument that revalued its principal and
         * not its coupon would look dangerous on the debt screen and be
         * painless to service, which is precisely backwards.
         */
        double fxCoupon = 0, localCoupon = 0;
        for (Debt d : books.getDebt()) {
            if (d.isForeign()) fxCoupon += d.getMonthlyInterestExpense();
            else               localCoupon += d.getMonthlyInterestExpense();
        }
        close("the coupon revalues too", fxCoupon / localCoupon, 1.40, 1e-9);

        /* AND THE WHOLE SCHEDULE, because market value is priced off it. */
        double fxFlows = 0, localFlows = 0;
        for (Debt d : books.getDebt()) {
            for (double cf : d.remainingCashFlows()) {
                if (d.isForeign()) fxFlows += cf; else localFlows += cf;
            }
        }
        close("...and every payment still to come", fxFlows / localFlows, 1.40, 1e-9);

        /* A rate of zero would value the city's whole foreign debt at nothing. */
        books.setExchangeRate(0);
        close("a nonsense rate is refused rather than applied",
                books.getForeignPrincipal(), 14_000, 1e-6);

        /* ============ 2. and the world is cheaper, to begin with ============ */
        out.println("\n--- and the world quotes it a better price ---");

        Path root = TempDirs.create("fxdebt");
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));

        System.setOut(quiet);
        try {
            city.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(30_000_000);
            city.buildStack(template(city, "House"), 400, false);
            city.buildStack(template(city, "Convenience Store"), 6, false);
            // The plant it earns with, standing (0.7.17): see tradingPlant().
            tradingPlant(city);
            city.buildStack(template(city, "Paved Road"), 30, false);

            /*
             * THE CITY IS PLAYED, AND THEN ITS PRICE IS CAUSED (FS13, 2026-11-20).
             *
             * The comparison below is between the city's OWN cost of money and
             * the world's, and a city with no debt is priced at the floor - the
             * dial - so it came out at 1.00% against the world's 2.00% and the
             * assertion inverted. That is not the model being wrong; a debt-free
             * treasury really is the best credit in the room. Until FS13 the
             * section borrowed, a note a month up to six times, until the city's
             * own paper cost more than the world's, which was a read of what the
             * city's debt against its GDP and tax happened to price at. It is
             * caused now: the dial goes over the world's rate (below), so the
             * floor the city's paper stands on is over the world's price of money.
             */
            city.simulateMonths(60);
        } finally {
            System.setOut(out);
        }

        // FS13, 2026-11-20: the dial over the world's rate, struck now (the world's rate is handed each month and is read here, after the last one).
        DebtManager market = city.getDebtManager();
        final double dialPlayed = market.getPolicyRate();
        market.setPolicyRate(market.worldRate() + DIAL_OVER_THE_WORLD);
        market.updateInterest();
        assertTrue("fixture: the city's dial stands over the world's rate", market.getPolicyRate() > market.worldRate());
        out.printf("   at home %.2f%%, abroad %.2f%% (premium %.2f%%)%n",
                market.getRate() * 100, market.foreignRate() * 100,
                market.countryPremium() * 100);

        assertTrue("a city with no foreign debt owes no risk premium",
                market.countryPremium() < 1e-9);
        assertTrue("...so the world's money starts cheaper than the city's own",
                market.foreignRate() < market.getRate());
        assertTrue("...and the window is open", market.foreignWindowOpen());
        // ...and the dial put back where the city played it, for the sections below, which read the same city and what its currency does a month (section 7).
        market.setPolicyRate(dialPlayed);
        market.updateInterest();

        /* ============ 3. the books balance with dollars on them ============ */
        out.println("\n--- and the books still balance ---");

        double bankBookBefore = city.getBank().getBook();

        System.setOut(quiet);
        String booked;
        try {
            booked = city.handleForeignLogic("Term", 20_000 * PriceLevel.FACTOR, 20, 100 * PriceLevel.FACTOR, false);
        } finally {
            System.setOut(out);
        }

        assertTrue("the bond was actually issued", booked.startsWith("Issued abroad"));
        assertTrue("...and the city now owes dollars", market.getForeignPrincipalUsd() > 0);

        /*
         * THE CIRCULAR-CAPITAL HOLE, and whether it is shut.
         *
         * The city's own bonds are bought by its own bank: cityDebtRaised goes
         * to bank.lend(), so every dollar the treasury borrows at home enlarges
         * the book of the institution it may shortly have to recapitalise. That
         * is the hole recorded in claude/bank-as-a-bank.md and the reason this
         * whole phase exists.
         *
         * If a foreign bond enlarges the bank's book, nothing has been fixed.
         */
        close("the bank did not buy a cent of it",
                city.getBank().getBook(), bankBookBefore, .005);

        double worst = 0;
        int worstMonth = 0;
        double couponsPaid = 0;
        System.setOut(quiet);
        try {
            for (int m = 0; m < 120; m++) {
                city.simulateMonths(1);
                couponsPaid += city.getForeignInterestPaidThisMonth();
                MoneyAudit.Result r = city.getLastMoneyAudit();
                if (Math.abs(r.relative()) > Math.abs(worst)) {
                    worst = r.relative();
                    worstMonth = m;
                }
            }
        } finally {
            System.setOut(out);
        }

        ForeignAccounts fx = city.getForeignAccounts();
        out.printf("   ten years of servicing it: worst residual %.2e (month %d)%n",
                worst, worstMonth);
        assertTrue("every month of servicing a dollar bond reconciles",
                Math.abs(worst) < 1e-9);
        /*
         * ON THE CITY'S OWN COUPON. This read the balance of payments' net
         * interest line, which is what the city pays abroad LESS what its
         * businesses earn there - and since 2026-09-10 they earn there
         * (OutwardInvestment), more than a $20M bond costs. The claim is
         * that the treasury paid its coupons, so that is what is read.
         */
        assertTrue("...and the fixture really did service it",
                couponsPaid > 0);

        /* ============ 4. original sin ============ */
        out.println("\n--- and a devaluation makes it dearer, with nobody paid ---");

        double usdBefore    = market.getForeignPrincipalUsd();
        double localBefore  = market.getForeignPrincipal();
        double premiumBefore = market.countryPremium();
        double rateBefore   = fx.getRate();

        assertTrue("the fixture has a debt worth revaluing", localBefore > 1);

        // CD9 (CD8-R, 2026-11-08): the move is booked as CD7's line (revalueForeign, a gain positive), not ForeignAccounts' second figure.
        double carriedBefore = market.getCarryingValue();
        double bookedLine = market.revalueForeign(rateBefore * 1.5);
        fx.takeForeignDebt(market.getForeignPrincipalUsd(), rateBefore * 1.5);

        out.printf("   a 50%% devaluation: US$%,.0f owed, $%,.0f -> $%,.0f at home%n",
                usdBefore, localBefore, market.getForeignPrincipal());

        close("not one dollar more is owed", market.getForeignPrincipalUsd(), usdBefore, 1e-9);
        close("...and half again as much at home",
                market.getForeignPrincipal() / localBefore, 1.5, 1e-6);
        close("...which is exactly what the booked exchange line says it is (a loss, what the pieces are carried at at home rose by)",
                -bookedLine, market.getCarryingValue() - carriedBefore, .01);

        /*
         * AND THE LOOP CLOSES.
         *
         * The premium is measured on debt-to-exports in LOCAL money, so the
         * devaluation that raised the burden also raises what the next bond
         * costs, without a cent being borrowed. Devalue, the burden rises,
         * solvency looks worse, the currency falls further. Mexico 1994, Asia
         * 1997, Argentina 2001.
         *
         * MEASURED ON A SYNTHETIC BOOK rather than on the city above, and the
         * reason is the whole of why fixtures get checked for what else they
         * are measuring: that city sells about a dollar a month abroad, so ANY
         * foreign debt pins its premium at the 16-point cap and a devaluation
         * cannot move a number that is already against its ceiling. The
         * assertion passed as written on the first attempt only because the
         * cap held it - and would have gone on passing if the loop had never
         * been wired at all.
         */
        DebtManager loop = new DebtManager();
        loop.setTrade(5_000, 6);                     // $60,000 a year of exports
        loop.addLongTermBond(120_000, 300, 0, .05, true);
        double premiumAtParity = loop.countryPremium();
        loop.setExchangeRate(1.5);
        out.printf("   the premium on a city that still sells things: %.2f%% -> %.2f%%%n",
                premiumAtParity * 100, loop.countryPremium() * 100);
        assertTrue("the fixture is not already against its cap",
                premiumAtParity < DebtManager.MAX_COUNTRY_PREMIUM - 1e-9);
        assertTrue("a weaker currency makes the NEXT bond dearer too",
                loop.countryPremium() > premiumAtParity);
        out.printf("   (and the city above was already capped at %.2f%%)%n",
                premiumBefore * 100);

        /* ...and the revaluation is not a cash flow. */
        System.setOut(quiet);
        try {
            city.simulateMonths(1);
        } finally {
            System.setOut(out);
        }
        assertTrue("...and none of it appeared in the audit as money moving",
                Math.abs(city.getLastMoneyAudit().relative()) < 1e-9);

        /* ============ 4b. and where the dollars actually went ============ */
        out.println("\n--- and the two things a player can do with the proceeds ---");

        /*
         * THE QUESTION NOBODY HAD ASKED THE CODE.
         *
         * Jerus, having borrowed abroad and chosen to park the proceeds: "when
         * player clicks hold... where does it go?" Nothing in this file could
         * answer him, because nothing asserted it - the toggle was built, the
         * books balanced either way, and no test distinguished the two paths at
         * all. A branch with no assertion on it is a branch that works by
         * coincidence.
         *
         * Two cities, identical but for the toggle, measured the instant the
         * bond is signed.
         */
        Path uses = TempDirs.create("fxdebt-uses");
        double spendCash, spendReserves, holdCash, holdReserves, holdNet, holdNetBefore, proceeds;

        System.setOut(quiet);
        try {
            Game spender = tradingCity(uses.resolve("spend"));
            double cashBefore = spender.getCash();
            double resBefore = spender.getForeignAccounts().getReserves();
            DebtQuote q = spender.quoteForeign("Term", 20_000 * PriceLevel.FACTOR, 20, 100 * PriceLevel.FACTOR);
            proceeds = q.cashReceived() * spender.getForeignAccounts().getRate();
            spender.handleForeignLogic("Term", 20_000 * PriceLevel.FACTOR, 20, 100 * PriceLevel.FACTOR, false);
            spendCash = spender.getCash() - cashBefore;
            spendReserves = spender.getForeignAccounts().getReserves() - resBefore;

            Game holder = tradingCity(uses.resolve("hold"));
            cashBefore = holder.getCash();
            resBefore = holder.getForeignAccounts().getReserves();
            holdNetBefore = holder.getForeignAccounts().netForeignPosition();
            holder.handleForeignLogic("Term", 20_000 * PriceLevel.FACTOR, 20, 100 * PriceLevel.FACTOR, true);
            holdCash = holder.getCash() - cashBefore;
            holdReserves = holder.getForeignAccounts().getReserves() - resBefore;
            holdNet = holder.getForeignAccounts().netForeignPosition();
        } finally {
            System.setOut(out);
        }

        out.printf("   proceeds $%,.0f  |  convert: cash %+,.0f reserves %+,.0f%n",
                proceeds, spendCash, spendReserves);
        out.printf("                        |  hold:    cash %+,.0f reserves %+,.0f%n",
                holdCash, holdReserves);

        close("converting puts the whole proceeds in the treasury", spendCash, proceeds, .5);
        close("...and leaves the reserve position alone", spendReserves, 0, .5);

        close("holding puts the whole proceeds in reserves", holdReserves, proceeds, .5);
        close("...and the treasury does not see a cent of it", holdCash, 0, .5);

        /*
         * AND THE DEBT IS ON THE SCREEN THE SAME INSTANT THE MONEY IS.
         *
         * The stock used to be restruck only at the end of the month, so a city
         * that parked $7,742 of proceeds showed a net position of +$7,251 -
         * reserves counted, the $20,000 of paper that bought them not yet. For
         * one whole month the trade screen said borrowing had made the city
         * richer.
         *
         * AGAINST WHERE IT STOOD, NOT AGAINST ZERO, since 2026-09-21: a new
         * city opens with the founders' dollars in the vault (US$1B then,
         * US$25M since 0.7.10), so its position is that much to the good
         * before it borrows a cent, and "below zero" had only ever meant
         * "below where it started" because it started at nothing. The bug this catches still fails it - uncounted paper
         * reads as the position rising by the whole of the proceeds.
         */
        out.printf("   net position the instant the bond is signed: %,.0f, against %,.0f before%n",
                holdNet, holdNetBefore);
        assertTrue("parking borrowed dollars does not read as getting richer",
                holdNet < holdNetBefore);

        /* ============ 5. the window shuts ============ */
        out.println("\n--- and the world stops answering ---");

        DebtManager shut = new DebtManager();
        shut.setTrade(100, 6);                         // $1,200 a year of exports
        assertTrue("a city that owes nothing can always borrow", shut.foreignWindowOpen());

        shut.addLongTermBond(200_000, 600, 0, .05, true);
        out.printf("   owing %,.0f against %,.0f a year of exports: %s%n",
                shut.getForeignPrincipal(), shut.getMonthlyExports() * 12,
                shut.foreignWindowReason());
        assertTrue("...and one drowning in dollars cannot", !shut.foreignWindowOpen());
        assertTrue("...and is told why in words", shut.foreignWindowReason() != null);

        /* Selling more abroad reopens it, which is the only thing that should. */
        shut.setTrade(20_000, 6);
        assertTrue("earning its way out reopens the window", shut.foreignWindowOpen());

        DebtManager noExports = new DebtManager();
        noExports.setTrade(0, 0);
        noExports.addLongTermBond(1_000, 120, 0, .05, true);
        assertTrue("owing dollars and selling nothing shuts it too",
                !noExports.foreignWindowOpen());

        /* ============ 6. and the price of walking away ============ */
        out.println("\n--- and what a default costs ---");

        double owedAtDefault = city.getDebtManager().getForeignPrincipal();
        double positionBefore = fx.netForeignPosition();

        System.setOut(quiet);
        double written;
        try {
            written = city.defaultOnForeignDebt("the harness said so");
        } finally {
            System.setOut(out);
        }

        close("everything owed abroad is written off", written, owedAtDefault, MoneyAudit.CENT);
        close("...so the city owes nothing abroad", city.getDebtManager().getForeignPrincipal(), 0, 1e-9);
        assertTrue("...and the position improves by the whole of it",
                fx.netForeignPosition() > positionBefore);
        close("...recorded as what it is: money nobody was paid",
                fx.getRepudiated(), owedAtDefault, MoneyAudit.CENT);

        assertTrue("the window is shut", !city.getDebtManager().foreignWindowOpen());
        assertTrue("...for five years", city.getDebtManager()
                .foreignWindowReason().contains("defaulted"));
        assertTrue("...and the price carries a scar",
                city.getDebtManager().getDefaultScar() > 0);

        /*
         * THE TRAP IN THE OTHER DIRECTION, and it is the point of the section.
         *
         * A default flatters every ratio on the trade screen the morning after -
         * debt-to-exports collapses to nothing, and the premium built on it
         * would read as perfect. What stops the next bond being sold is not a
         * ratio, and a city reading only its ratios would conclude it had just
         * made itself creditworthy.
         */
        close("debt-to-exports now says the city is spotless",
                city.getDebtManager().solvencyStress(), 0, 1e-9);
        assertTrue("...and it still cannot borrow a dollar",
                !city.getDebtManager().foreignWindowOpen());

        /* And a refusal, rather than a silent no-op. */
        System.setOut(quiet);
        String refused;
        try {
            refused = city.handleForeignLogic("Term", 5_000 * PriceLevel.FACTOR, 20, 100 * PriceLevel.FACTOR, false);
        } finally {
            System.setOut(out);
        }
        assertTrue("...and says so when asked", refused.startsWith("No lender abroad"));

        /* ============ 7. across a reload ============ */
        out.println("\n--- and it all survives a reload ---");

        System.setOut(quiet);
        Game reloaded;
        try {
            /* Something to carry: a live bond, on a currency away from parity. */
            /*
             * A SCAR AND A CLOCK STILL RUNNING, since 2026-09-10.
             *
             * This set the clock to 200 months, which is past the sixty the
             * window closes for - so the scar was carried but shut nothing, and
             * the assertion below passed only because this fixture's city
             * happened to export too little to satisfy the debt-to-exports
             * test. It was standing next to the condition rather than causing
             * it. The industrial rebalance of 2026-09-10 turned the city into a
             * food exporter, the incidental reason went away, and the window
             * came back open on both sides of the reload with the scar intact -
             * which is not a bug in the reload, it is what the code says.
             *
             * Twelve months, so the reason the window is shut is the reason the
             * assertion names, and the thing under test is whether the clock
             * survives the save.
             */
            // THE CLOCK RUN OUT so the bond can be sold at all - section 6 left
            // this city inside its five-year exclusion - and then WOUND BACK so
            // the window under test is shut by the thing the assertion names.
            // A shut window refuses the issue, so it has to be both, in this
            // order, and neither half is decoration.
            city.getDebtManager().restoreForeignStanding(new double[] { .04, 200 });
            // WN3: the bond is sized to the city. The issue is converted at once (the treasury buys the dollars it raised: Game.handleForeignLogic()),
            // and a purchase is felt at INTERVENTION_IMPACT per 1% of a year's GDP, fading by half in INTERVENTION_HALF_LIFE months. On the
            // world's band this trading city earns a good deal less than on the literals (ore, copper and crude at a half to a third of them), and
            // US$8,000k was 45% of a year's GDP: the D$ stood at 2.5 against a parity of 0.9, and the first month after the reload moved it 10% as the
            // purchase faded - the reload's twin, not yet reloaded, books the same -1,948 that month, so it is no phantom, but a month's move over
            // the 5% the assertion below then allowed (the twin's own month since FB15). No more than 5% of a year's GDP is bought, as before
            // wherever the city is large enough for 8,000.
            double bondUsd = Math.min(8_000, .05 * 12 * fx.getGdpTrailing() / fx.getRate());
            city.handleForeignLogic("Term", bondUsd, 10, 100 * PriceLevel.FACTOR, true);   // a dollar bond; there is no dollar serial since CD2
            city.getDebtManager().restoreForeignStanding(new double[] { .04, 12 });
            city.simulateMonths(3);
            city.saveGame(4, "the indebted city");
            reloaded = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
            reloaded.run();
            reloaded.loadGameSave(4);
        } finally {
            System.setOut(out);
        }

        DebtManager back = reloaded.getDebtManager();
        ForeignAccounts backFx = reloaded.getForeignAccounts();

        assertTrue("the fixture has foreign paper worth carrying",
                city.getDebtManager().getForeignPrincipalUsd() > 0);
        close("the dollars owed reload exactly",
                back.getForeignPrincipalUsd(),
                city.getDebtManager().getForeignPrincipalUsd(), .005);

        /*
         * AND AT THE RIGHT RATE, WITHOUT A MONTH HAVING TICKED.
         *
         * This is the load-path parity trap for this class, and it is a quiet
         * one: a restored bond is constructed at 1.00 and only learns the real
         * rate when DebtManager is told. If that only happened on the month
         * tick, a freshly loaded city would show its foreign debt, its
         * debt-to-GDP and its credit rating at parity for a whole month - long
         * enough for a player to make a decision on all three.
         */
        close("...valued at the rate the city actually has, immediately",
                back.getForeignPrincipal(),
                city.getDebtManager().getForeignPrincipal(), .005);
        close("...and the exchange rate reached the instruments",
                back.getExchangeRate(), backFx.getRate(), 1e-12);

        close("the scar reloads", back.getDefaultScar(),
                city.getDebtManager().getDefaultScar(), 1e-9);
        assertTrue("...and it is a scar worth reloading",
                city.getDebtManager().getDefaultScar() > 0);
        System.out.printf("   window: live says [%s]; reloaded says [%s]%n",
                city.getDebtManager().foreignWindowReason(),
                back.foreignWindowReason());
        assertTrue("fixture: the live city's window is shut BY THE DEFAULT CLOCK",
                city.getDebtManager().foreignWindowReason() != null
                        && city.getDebtManager().foreignWindowReason().contains("defaulted"));
        assertTrue("...so the window is still shut on the reloaded city",
                !back.foreignWindowOpen());
        assertTrue("...and shut for the same reason, not a different one",
                back.foreignWindowReason().contains("defaulted"));

        // CD9 (CD8-R, 2026-11-08): what the currency did to the debt is CD7's booked line, summed from the history (ForeignAccounts keeps no figure of its own now).
        assertTrue("fixture: by now the currency has done something to the live city's debt", city.debtExchangeSinceFounding() != 0);
        close("what the currency did to the debt since founding reloads (the history's \"debtExchange\" sum)",
                reloaded.debtExchangeSinceFounding(), city.debtExchangeSinceFounding(), .005);
        close("...and what the city walked away from",
                backFx.getRepudiated(), fx.getRepudiated(), .005);

        /*
         * ...AND NO PHANTOM REVALUATION ON THE FIRST TICK.
         *
         * The rate each piece was last valued at is restored for exactly this
         * (DebtManager.revalueForeign() moves a piece from its own last rate).
         * Without it the reloaded city compares today's rate against 1.00 and
         * books the whole of its currency history as one month's loss - a city
         * that has done nothing at all suddenly reporting the largest
         * revaluation of its life. Read from CD7's booked line (CD9, 2026-11-08).
         */
        System.setOut(quiet);
        try {
            reloaded.simulateMonths(1);
        } finally {
            System.setOut(out);
        }
        double firstMonthLine = reloaded.getEconomyManager().getNationalAccounts().getDebtExchangeGain();
        out.printf("   first month after a reload revalues by %,.2f%n", firstMonthLine);
        // What the reload must book is what its twin books: the city saved and not reloaded, the same month (FB15). 5% of the principal
        // stood in for it, and a month's own move crossed it: WN3's purchase fading, and FB15's city, whose twin books the same 35.58 of 704.90.
        double history = city.debtExchangeSinceFounding();
        System.setOut(quiet);
        try {
            city.simulateMonths(1);
        } finally {
            System.setOut(out);
        }
        double twinLine = city.getEconomyManager().getNationalAccounts().getDebtExchangeGain();
        out.printf("   ...its twin, not reloaded, by %,.2f; the history since founding is %,.2f%n", twinLine, history);
        assertTrue("fixture: the history since founding is more than twice the twin's month, so booking it shows",
                Math.abs(history) > 2 * Math.abs(twinLine));
        close("a reloaded city does not book its whole history as one month: it books its twin's month",
                firstMonthLine, twinLine, .005);

        theWorldsCurve(root.resolve("curve"));
        theLadder(root.resolve("ladder"));
        theCheaperMoney(root.resolve("cheaper"));

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ============ 8. the world's paper on the world's curve (0.7.2) ============ */
    static void theWorldsCurve(Path dir) throws Exception {
        out.println("\n--- and the world's paper is priced on the world's curve ---");

        Game city;
        System.setOut(quiet);
        try {
            city = tradingCity(dir);
        } finally {
            System.setOut(out);
        }
        DebtManager market = city.getDebtManager();
        // FS13, 2026-11-20: the city is handed its exports, sized to the bond it is about to owe (earnsAbroad()), so the premium it is charged is the
        // fixture's and the depots' earnings by month 60 decide nothing. Set before the quote and the issue, which price the city on them.
        final double bondUsd = 5_000 * PriceLevel.FACTOR;
        earnsAbroad(market, bondUsd * market.rateOf("USD"), BOND_STRESS_SHARE);
        assertTrue("fixture: the world will lend", market.foreignWindowOpen());

        DebtQuote quote = city.quoteForeign("Term", bondUsd, 20, 100 * PriceLevel.FACTOR);
        System.setOut(quiet);
        try {
            city.handleForeignLogic("Term", bondUsd, 20, 100 * PriceLevel.FACTOR, true);
        } finally {
            System.setOut(out);
        }
        Debt twenty = null;
        for (Debt d : market.getDebt()) if (d.isForeign()) twenty = d;
        assertTrue("fixture: a dollar twenty-year on the books",
                twenty != null && twenty.getRemainingMonths() == 240);

        double worldCurve = market.foreignRate() + DebtManager.termPremium(twenty.getRemainingMonths());
        out.printf("   the dial %.2f%%, the city's short rate %.2f%%; the world's 20-year %.3f%%"
                        + " (foreign rate %.3f%% + %.2f points)%n",
                market.getPolicyRate() * 100, market.getRate() * 100, worldCurve * 100,
                market.foreignRate() * 100, DebtManager.termPremium(240) * 100);
        close("the world's curve is the foreign rate plus the city's own term premium table",
                market.foreignCurveRate(240) - market.foreignRate(), DebtManager.TERM_PREMIUM_20Y, 1e-15);
        close("...one shape for both currencies, fifty years over ten as on the city's curve",
                market.foreignCurveRate(600) - market.foreignCurveRate(120),
                DebtManager.TERM_PREMIUM_50Y - DebtManager.TERM_PREMIUM_10Y, 1e-15);
        // ...each payment at its own month's rate on it (CD1), by hand.
        double onTheWorldsCurve = 0;
        double[] flows = twenty.remainingCashFlows();
        for (int i = 0; i < flows.length; i++) {
            double z = market.foreignRate() + DebtManager.termPremium(i + 1);
            onTheWorldsCurve += flows[i] * Math.pow(1 + z / 12, -(i + 1));
        }
        close("a dollar twenty-year is valued on the world's curve, each payment at its own month's rate",
                market.marketValue(twenty), onTheWorldsCurve, 1e-9);
        assertTrue("...not at the city's own rate, which is a different figure",
                Math.abs(market.marketValue(twenty) - twenty.getMarketValue(market.getRate())) > 1);
        // Since CD1 a quote's rate is the yield solved from its price on the world's curve, and a
        // piece's yield is solved from its price on the same curve (yieldOf()): the two are one.
        close("...and it was issued at the rate it is valued at: the round trip is neutral by construction",
                quote.marketRate(), market.yieldOf(twenty), 1e-9);

        double value = market.marketValue(twenty);
        double dial = market.getPolicyRate();
        market.setPolicyRate(dial + .30);
        market.updateInterest();
        assertTrue("fixture: the dial moved the city's own rate", market.getRate() > dial + .25);
        close("the dial moving does not move a dollar bond's value", market.marketValue(twenty), value, 0);
        market.setPolicyRate(dial);
        market.updateInterest();

        double premium = market.countryPremium();
        assertTrue("fixture: the exports handed in leave the premium above nothing and well under the world's ceiling",
                premium > 0 && premium < DebtManager.MAX_COUNTRY_PREMIUM / 2);
        double exports = market.getMonthlyExports(), cover = market.getImportCover();
        market.setTrade(exports / 4, cover);
        assertTrue("fixture: a city earning a quarter as much abroad is charged more for it",
                market.countryPremium() > premium);
        assertTrue("...and the world charging the city more moves it: down",
                market.marketValue(twenty) < value - 1e-6);
        market.setTrade(exports, cover);
        close("...and back when the city's standing is", market.marketValue(twenty), value, 1e-9);
        // ...and from the other side: more exports, a lower premium, and the paper is worth more.
        market.setTrade(exports * 4, cover);
        assertTrue("a city earning four times as much abroad is charged less for it", market.countryPremium() < premium);
        assertTrue("...and the world charging the city less moves it: up", market.marketValue(twenty) > value + 1e-6);
        market.setTrade(exports, cover);
        close("...and back again when the city's standing is", market.marketValue(twenty), value, 1e-9);
    }

    /* ============ 9. the ladder, by the calendar year it is paid in (0.7.32) ============ */
    /**
     * WHAT THE FINANCES TAB DRAWS THE DEBT FROM. The tab's hub leads with the
     * ladder - every payment the city's paper still asks, coupons and
     * principal together, a column a calendar year, "later" for the rest -
     * and its Debt service page with the next twelve months of it. Until
     * 0.7.32 the screen binned twelve months at a time from next month and
     * labelled each bin with this month's year, so a payment in January stood
     * under the year before, and it weighed the "later" bin against single
     * years. A played city with a note, a serial, a term loan at home and a
     * dollar term abroad, two months on, holds DebtManager.ladder() and the
     * tab's other reads to the paper itself, and the month before its note
     * falls due, the rollover's parts to what falls due.
     */
    static void theLadder(Path dir) throws Exception {
        out.println("\n--- and the ladder falls due by the calendar year it is paid in ---");

        Game city;
        System.setOut(quiet);
        try {
            city = tradingCity(dir);
            /*
             * RES3: ...AND A BANK THAT STANDS TO BID FOR IT. This city's bank has failed by month 60 (it is in resolution, its equity -D$221), where it stood
             * open when the section was written, and a bank in resolution bids nothing for the
             * city's paper (Game.auctionBidders(): its room is nothing). The households alone took 79.4 of the 6-month note's 80.2 of face:
             * a short sale under the minimum issue, "Nothing issued", and the ladder lost its note. So the treasury resolves the bank first,
             * as it does in play (Game.resolveBank(): the hole and the capital to reopen), and the bank bids for the face the households leave.
             */
            if (city.getBank().isInResolution()) city.resolveBank();
            // HO1 (2026-12-01): ...and the capital to bid on. On HO1's path it stands open under its minimum (the city is asked for its preferred shares), so its room
            // (Game.biddersNow(): its equity over the minimum, less its weighted book) is nothing, and the note alone, which the households cannot take whole, is not
            // issued. The owners abroad put in what carries the ladder's three home pieces past what it stands under.
            Bank bidder = city.getBank();
            double shortOf = (bidder.getWeightedBook() + Bank.RISK_CITY * 12_000 * PriceLevel.FACTOR) * bidder.capitalMinimum() - bidder.equity();
            if (shortOf > 0) bidder.injectCapital(shortOf);
            city.handleTBillLogic(3_000 * PriceLevel.FACTOR, 6, 100 * PriceLevel.FACTOR);
            city.handleMediumBondLogic(4_000 * PriceLevel.FACTOR, 5, 100 * PriceLevel.FACTOR);
            city.handleLongBondLogic(5_000 * PriceLevel.FACTOR, 20, 100 * PriceLevel.FACTOR);
            city.handleForeignLogic("Term", 5_000 * PriceLevel.FACTOR, 10, 100 * PriceLevel.FACTOR, false);
            city.simulateMonths(2);
            /*
             * FC2, 2026-11-23: ...AND THE LONG BOND IS SOLD AGAIN until "later" is the heaviest of the ladder's thirteen. The 20-year
             * bond is the only piece that falls due after the twelfth year, and the 10-year dollar term loan falls due in the eleventh:
             * on this city's path the dollar loan stood at D$176.6k of principal against the bond's D$129.4k (both asked for 5,000 at the
             * founding's prices, but the dollars were revalued by the currency's fall), so the eleventh year carried D$181.2k and "later",
             * the bond's eight years of coupons and its principal, D$159.5k. What the long bond is sold for is the section's to cause:
             * it is sold again, at twice the heaviest year's payments, as the 20-year is reopened by a second sale, until the ladder
             * reads "later" over every year of it (a guard of six sales).
             */
            for (int again = 0; again < 6; again++) {
                DebtManager.Ladder standing = city.getDebtManager().ladder(city.getMonth());
                double heaviestYear = 0;
                for (DebtManager.Rung r : standing.years()) heaviestYear = Math.max(heaviestYear, r.owed());
                if (standing.later() != null && standing.later().owed() > heaviestYear) break;
                city.handleLongBondLogic(2 * heaviestYear, 20, 100 * PriceLevel.FACTOR);
            }
        } finally {
            System.setOut(out);
        }
        DebtManager dm = city.getDebtManager();
        int month = city.getMonth();
        java.util.Set<String> kinds = new java.util.HashSet<>();
        boolean dollars = false;
        for (Debt d : dm.getDebt()) { kinds.add(d.getType()); dollars |= d.isForeign(); }
        assertTrue("fixture: a note, a serial and a term loan on the books", kinds.size() == 3);
        assertTrue("fixture: ...and a piece owed in dollars", dollars);

        // Payment i of a piece is paid in month + 1 + i: its last is the month it matures.
        boolean lastAtMaturity = true;
        double every = 0, abroad = 0, firstYear = 0, coupon = 0, principal = 0;
        double[] ofKind = new double[3];
        for (Debt d : dm.getDebt()) {
            double[] flows = d.remainingCashFlows();
            if (month + flows.length != d.getMaturityMonth()) lastAtMaturity = false;
            for (int i = 0; i < flows.length; i++) {
                every += flows[i];
                if (d.isForeign()) abroad += flows[i];
                if (i < 12) firstYear += flows[i];
            }
            coupon += d.getMonthlyInterestExpense();
            principal += d.getOustandingPrincipal();
            ofKind[DebtManager.ladderKind(d.getType())] += d.getOustandingPrincipal();
        }
        assertTrue("every piece's last payment falls in the month it matures", lastAtMaturity);

        DebtManager.Ladder ladder = dm.ladder(month);
        double drawn = 0, drawnAbroad = 0;
        boolean inTheirYears = true;
        int first = CityCalendar.yearOf(month + 1);
        for (int y = 0; y < ladder.years().size(); y++) {
            DebtManager.Rung r = ladder.years().get(y);
            drawn += r.owed();
            drawnAbroad += r.abroad();
            if (r.fromYear() != first + y || r.toYear() != first + y) inTheirYears = false;
            if (r.fromMonth() >= 0 && (CityCalendar.yearOf(r.fromMonth()) != r.fromYear()
                    || CityCalendar.yearOf(r.toMonth()) != r.fromYear())) inTheirYears = false;
        }
        assertTrue("fixture: something falls after the ladder's twelve years", ladder.later() != null);
        drawn += ladder.later().owed();
        drawnAbroad += ladder.later().abroad();
        assertTrue("twelve calendar years, the first the year next month is in",
                ladder.years().size() == DebtManager.LADDER_YEARS && ladder.years().get(0).fromMonth() == month + 1);
        assertTrue("...each rung's months inside its own year", inTheirYears);
        assertTrue("...and \"later\" starts the year after the twelfth",
                ladder.later().fromYear() == first + DebtManager.LADDER_YEARS
                        && CityCalendar.yearOf(ladder.later().fromMonth()) == ladder.later().fromYear());
        close("the ladder carries every payment still owed, coupons and principal", drawn, every, every * 1e-12);
        close("...and its total says so", ladder.owed(), every, every * 1e-12);
        close("...of it in dollars, exactly what the dollar paper asks", drawnAbroad, abroad, Math.max(1e-9, abroad * 1e-12));

        boolean maturityThere = true;
        for (Debt d : dm.getDebt()) {
            int slot = Math.min(DebtManager.LADDER_YEARS, CityCalendar.yearOf(d.getMaturityMonth()) - first);
            DebtManager.Rung r = slot < DebtManager.LADDER_YEARS ? ladder.years().get(slot) : ladder.later();
            double[] flows = d.remainingCashFlows();
            if (r.byKind()[DebtManager.ladderKind(d.getType())] < flows[flows.length - 1] - 1e-9) maturityThere = false;
        }
        assertTrue("a piece's maturity stands in the year it falls due, not the one before", maturityThere);

        int heaviest = ladder.heaviest();
        double most = 0;
        for (DebtManager.Rung r : ladder.years()) most = Math.max(most, r.owed());
        assertTrue("fixture: \"later\" carries more than any single year", ladder.later().owed() > most);
        assertTrue("the heaviest year is one of the twelve and the largest of them, never \"later\"",
                heaviest >= 0 && heaviest < DebtManager.LADDER_YEARS && ladder.years().get(heaviest).owed() == most);

        close("the next twelve months are the first twelve payments of every piece", dm.dueWithin(12), firstYear,
                firstYear * 1e-12);
        close("the coupon is every piece's monthly interest", dm.getMonthlyCoupon(), coupon, 1e-9);
        close("each kind's principal adds to what is owed",
                dm.getPrincipalOf("NOTE") + dm.getPrincipalOf("SERIAL") + dm.getPrincipalOf("TERM"), principal, 1e-9);
        close("...the notes' among them, getNotePrincipal()'s", dm.getPrincipalOf("NOTE"), dm.getNotePrincipal(), 1e-9);
        boolean valued = true;
        for (Debt d : dm.getDebt()) {
            if (Math.abs(dm.marketValue(d) - d.getMarketValue(dm.valuationRate(d))) > 1e-9) valued = false;
        }
        assertTrue("a piece is valued at the rate the tab quotes its yield at, dollar paper on the world's curve", valued);

        // A proposed issue on the ladder: its own payments, in their own years.
        DebtQuote serial = city.quoteDebt("Serial", 4_000 * PriceLevel.FACTOR, 3, 100 * PriceLevel.FACTOR);
        double[] plan = serial.schedule(1);
        double asked = 0;
        for (double v : plan) asked += v;
        assertTrue("fixture: a three-year serial's schedule, a payment a month", plan.length == 36 && asked > serial.faceValue());
        DebtManager.Ladder with = dm.ladder(month, plan);
        double proposed = 0;
        boolean ownYears = true;
        for (int y = 0; y < with.years().size(); y++) {
            DebtManager.Rung r = with.years().get(y);
            proposed += r.proposed();
            double expect = 0;
            for (int i = 0; i < plan.length; i++) if (CityCalendar.yearOf(month + 1 + i) == r.fromYear()) expect += plan[i];
            if (Math.abs(r.proposed() - expect) > 1e-9) ownYears = false;
            if (Math.abs(r.owed() - ladder.years().get(y).owed()) > 1e-9) ownYears = false;
        }
        close("a proposed issue adds its whole schedule as its own", with.proposed(), asked, 1e-9);
        close("...every payment of it in a year", proposed, asked, 1e-9);
        assertTrue("...each in the year it is paid, and what is owed stays as it was", ownYears);

        // The rollover's NEXT MONTH: netted, the central bank's own, the issues and the cash are what falls due.
        System.setOut(quiet);
        try {
            int guard = 0;
            boolean noteNext = false;
            while (!noteNext && guard++ < 12) {
                for (Debt d : dm.getDebt()) if ("NOTE".equals(d.getType()) && d.getMaturityMonth() == city.getMonth() + 1) noteNext = true;
                if (!noteNext) city.simulateMonths(1);
            }
        } finally {
            System.setOut(out);
        }
        boolean adds = true;
        double due = 0;
        for (Rollover.Mode mode : Rollover.Mode.values()) {
            System.setOut(quiet);
            try {
                city.setRolloverMode(mode);
            } finally {
                System.setOut(out);
            }
            Rollover.Plan p = city.rolloverPlan();
            due = p.due();
            double parts = p.netted() + p.centralBankPar() + p.toRaise() + p.fromCash();
            if (Math.abs(parts - p.due()) > Math.max(1e-6, p.due() * 1e-9)) adds = false;
        }
        assertTrue("fixture: the note falls due next month", due > 0);
        assertTrue("netted, the central bank's own, the issues and the cash are what falls due, in every mode", adds);

        java.util.List<ChartModel.Flag> borrowing = ChartModel.flags(city.getDecisions(), DecisionLog.BORROWING);
        boolean onlyBorrowing = !borrowing.isEmpty();
        for (ChartModel.Flag f : borrowing) for (DecisionLog.Entry e : f.entries()) {
            if (!DecisionLog.BORROWING.equals(e.kind())) onlyBorrowing = false;
        }
        assertTrue("the chart's borrowing flags carry the borrowing decisions and nothing else", onlyBorrowing);
    }

    /* ============ 10. the test player takes the cheaper money by the quote for the sale (CC1-S) ============ */
    /**
     * The long playtest's build borrows abroad only when the quote for the sale is the cheaper.
     *
     * WHY THIS IS HERE. The long playtest's build borrowed abroad when the
     * world's rate stood under 80% of the city's own BEFORE the sale. A sale
     * moves both: the founding bakeries' $28.8M was quoted at 18.45% abroad
     * (the sale priced into a small economy's dollar debt) against 3.03%
     * at home, yet the rates before it read 2.00% and
     * 3.00%, and the village took the dollar bond (~$440k a month for twenty
     * years, a quarter to nearly half of its tax) in seeds 0, 4 and 5 and in
     * the default run.
     * LongPlaytest.borrowsAbroad() asks the quote for the sale itself (the
     * build's default rule since QB1; -Dplaytest.quotedBorrowing=false
     * retains the former path for comparison). This
     * section proves it on a city where the old rule's premise stands - the
     * world's rate under the share of the city's own, the window open, no
     * foreign debt - and the two sizes of sale go the two ways the quotes
     * say: the big one home, the small one (once the city's own paper is
     * dear) abroad. Quoting books nothing.
     */
    static void theCheaperMoney(Path dir) throws Exception {
        out.println("\n--- 10. the test player takes the cheaper money by the quote for the sale (CC1-S) ---");

        /* The big sale is this many months of the city's tax: the founding bakeries' were about two years' of the village's. */
        final int bigMonths = 24;

        Game city;
        System.setOut(quiet);
        try {
            // Two depots stand beside the plant's (PT1-M4): see tradingCity(). Every lever open: see tradingCityTaxed() (R0).
            city = tradingCityTaxed(dir, 2);
        } finally {
            System.setOut(out);
        }
        DebtManager dm = city.getDebtManager();
        double tax = city.getEconomyManager().getTaxIncome();
        double small = tax;
        double big = tax * bigMonths;
        // The world's rate is the US's policy rate on this seed's Random path, and that path's draws are keyed by calendar year, so a
        // calendar that begins in 1900 meets other draws (EP1): at month 61 the US rate stood at 5.5% here, over the city's 3% dial, and the
        // premise below was luck of the draw. A fixture causes its condition: the dial goes over the world's rate by enough for the share
        // (ABROAD_SHARE) to hold.
        // FS13, 2026-11-20: and no month is played after it (the month hands the exports back from the accounts, and the world's rate with
        // them): the city's rate is struck now (updateInterest()), and the exports the world prices the city on are handed in, sized to the
        // big sale - the paper whose premium decides that it goes home - so the small sale, a twenty-fourth of it, is priced small by cause.
        earnsAbroad(dm, big, BIG_SALE_STRESS_SHARE);
        dm.setPolicyRate(dm.worldRate() / LongPlaytest.ABROAD_SHARE + .02);
        dm.updateInterest();

        assertTrue("fixture: the harness runs with -Dplaytest.borrowAtHome unset, so the choice is the quotes' alone",
                !LongPlaytest.BORROW_AT_HOME);
        assertTrue("fixture: a city with no foreign debt and the window open",
                dm.getForeignPrincipal() < 1e-9 && dm.foreignWindowOpen());
        assertTrue("fixture: before any sale the world's rate is under the share of the city's own - the old rule would borrow abroad",
                dm.foreignRate() < LongPlaytest.ABROAD_SHARE * dm.getRate());
        assertTrue("fixture: the city has tax to size a sale by", tax > 0);

        // ...the big sale, quoted: dearer abroad than the share of home, though the rates before it said otherwise.
        double[] before = books(city);
        double bigAbroad = LongPlaytest.abroadQuote(city, big).marketRate();
        double bigHome = dm.quoteRate(big);
        quotes("the dial over the world's", city, small, big);
        assertTrue("fixture: the big sale's quote abroad is at or above the share of its quote at home",
                bigAbroad >= LongPlaytest.ABROAD_SHARE * bigHome);
        assertTrue("a sale of two years' tax is not borrowed abroad, though the world's rate before it is the lower",
                !LongPlaytest.borrowsAbroad(city, big));
        assertTrue("quoting both sales booked nothing: cash, debts and both rates are as they were",
                java.util.Arrays.equals(before, books(city)));

        // ...and the city's own paper made dear (FS13: by the dial, not by borrowing at home until the quotes parted): the dial goes over
        // what the world quotes for the small sale, by the share and a margin, so the small sale is cheaper abroad by cause.
        dm.setPolicyRate(LongPlaytest.abroadQuote(city, small).marketRate() / LongPlaytest.ABROAD_SHARE + DIAL_OVER_THE_WORLD);
        dm.updateInterest();
        quotes("the dial dear", city, small, big);
        assertTrue("fixture: the city still owes nothing abroad and the window is open, with its own paper dear",
                dm.getForeignPrincipal() < 1e-9 && dm.foreignWindowOpen() && dm.getPolicyRate() > dm.worldRate());

        before = books(city);
        double smallAbroad = LongPlaytest.abroadQuote(city, small).marketRate();
        double smallHome = dm.quoteRate(small);
        assertTrue("fixture: the small sale's quote abroad is under the share of its quote at home",
                smallAbroad < LongPlaytest.ABROAD_SHARE * smallHome);
        assertTrue("a month's tax, quoted cheaper abroad than the share of home, is borrowed abroad",
                LongPlaytest.borrowsAbroad(city, small));
        assertTrue("fixture: the big sale is still quoted at or above the share of home, though home is dear",
                LongPlaytest.abroadQuote(city, big).marketRate() >= LongPlaytest.ABROAD_SHARE * dm.quoteRate(big));
        assertTrue("...and still goes home: the dollar quote for two years' tax is dearer than the city's own",
                !LongPlaytest.borrowsAbroad(city, big));
        assertTrue("quoting again booked nothing",
                java.util.Arrays.equals(before, books(city)));
    }

    /** What quoting must leave alone: cash, the debts at home and abroad, and the two rates. */
    private static double[] books(Game g) {
        DebtManager dm = g.getDebtManager();
        return new double[] { g.getCash(), dm.getDomesticPrincipal(), dm.getForeignPrincipal(), dm.getRate(), dm.foreignRate() };
    }

    /** Both sales' quotes, abroad (the 20-year dollar bond, as the build asks it) and at home. */
    private static void quotes(String state, Game g, double small, double big) {
        DebtManager dm = g.getDebtManager();
        out.printf("   %s: small sale %,.0f - abroad %.2f%%, at home %.2f%%; big sale %,.0f - abroad %.2f%%, at home %.2f%% (the world's rate %.2f%%, the city's %.2f%%)%n",
                state, small, LongPlaytest.abroadQuote(g, small).marketRate() * 100, dm.quoteRate(small) * 100,
                big, LongPlaytest.abroadQuote(g, big).marketRate() * 100, dm.quoteRate(big) * 100,
                dm.foreignRate() * 100, dm.getRate() * 100);
    }
}
