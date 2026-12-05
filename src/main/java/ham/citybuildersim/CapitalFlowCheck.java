package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

/**
 * Hot money: does it come for the right reason, and does it leave for one?
 *
 * WHAT IS ACTUALLY BEING ASKED
 *
 *   1. Does the SPREAD pull it - the excess return net of what the risk costs -
 *      rather than the headline rate? A city paying 9% while the world charges
 *      it 7% for its own risk is not offering anything, and money that came for
 *      that is money that came for a number rather than a reason.
 *
 *   2. Is fragility distinct from crisis? Thin reserves must make a shock into
 *      a run without themselves being one - the first version got this backwards
 *      and produced 110 sudden stops in 333 years, each of them a city fleeing
 *      itself before any money had arrived.
 *
 *   3. Do reserves actually defend? That is the entire answer to "what can the
 *      player do", so if a war chest does not change the outcome, phases 2 and
 *      3 bought nothing.
 *
 *   4. Does it reach the bank, and does the bank's capacity go with it? Money
 *      that arrives and changes nothing is a number on a screen.
 *
 *   5. Is the coupon the businesses earn on their dollars abroad profit, kept
 *      abroad (HD1, 2026-10-29; HD2, 2026-10-30)? A line of the statement
 *      below the operating line, taxed, in the dividend, with the cash kept
 *      where it was earned: the dollars held grow by it, the till pays the tax
 *      and the dividend and receives none of it - while the rate moving the
 *      dollars is a revaluation, no income.
 *
 *   6. Does a month that is not a figure move nothing (NRD1, 2026-12-05)? A
 *      month whose city rate or GDP is not a number holds the stock where it
 *      was, a figure, and the next month moves as if it had not been; a city
 *      whose treasury's cash was not a number for a month plays the next with
 *      its bank's deposits, equity and household rate figures. PrizeCheck's
 *      nightly section 19 found it: the stock kept the NaN for good, and from
 *      LE1 the bank's own wholesale spread carried it into a housing budget,
 *      which threw. Section 10.
 *
 * FIXTURES (FS9). Sections 1-6 run on bare CapitalFlows (and a bare Bank in 6) with the spread, the premium and the reserves handed to the rule. Section 7
 * is a built city played AUDITED_MONTHS with an audit each (the identity: the money balances every month): its carry is caused by
 * the dial (setPolicyRate(.06) over the floor DebtManager.floorRate(), asserted over the world's rate and the country premium
 * before a month runs) and what arrives is read against the rule - ARRIVAL_SPEED of the gap to the target each month, a position
 * over MIN_STOCK and never past the target - not against a spread or a stock the played city happened to reach. Section 8 sets its
 * tills, the borrower's loan and the bank's rate by hand. Section 9 is a twin of two cities, the rate pinned (ForeignAccounts.pinRate())
 * at one rate and pinned again a set rateMove higher between the two struck months, and the builders' profit set by booking a sale
 * to them in each struck month (Sector.sellOldMetal() with Sector.billForService() on the copper refiners, as CopperRefining books
 * one), so the twin is in profit and the rate moves by cause. WHY: the played city moved under them - the twin was a few hundred
 * dollars short of a profit and the dollars' rate moved or did not as its market drew - and the laws beneath were skipped, not run.
 */
public class CapitalFlowCheck {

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

    /** A quiet month with no shock in it. GDP fixed so the target is readable. */
    static void calm(CapitalFlows f, double cityRate, double reserves, int month) {
        f.setMonth(month);
        f.takeMonth(.02, cityRate, DebtManager.WORLD_BASE_RATE, .01,
                10_000, reserves, 0, false, false, month);
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });

        /* ================= 1. it comes for the spread ================= */
        out.println("--- money comes for the excess return, not the headline ---");

        CapitalFlows none = new CapitalFlows();
        for (int m = 1; m <= 60; m++) calm(none, DebtManager.WORLD_BASE_RATE, 0, m);
        close("a city paying the world rate attracts nothing", none.getStock(), 0, 1e-9);

        /*
         * AND A CITY WHOSE RATE IS ALL RISK ATTRACTS NOTHING EITHER, which is
         * the assertion that makes this a carry trade rather than a yield
         * chase. 9% against a 2% world rate looks like seven points of free
         * money; if six of them are the country premium, one is the trade, and
         * if all seven are, there is none.
         */
        CapitalFlows allRisk = new CapitalFlows();
        for (int m = 1; m <= 60; m++) {
            allRisk.setMonth(m);
            allRisk.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .07,
                    10_000, 0, 0, false, false, m);
        }
        close("...nor does one whose whole spread is its own risk premium",
                allRisk.getStock(), 0, 1e-9);

        CapitalFlows wide = new CapitalFlows();
        for (int m = 1; m <= 120; m++) calm(wide, .09, 1e9, m);
        out.printf("   9%% against a 2%% world and 1 point of risk: $%,.0f here,"
                + " target $%,.0f, spread %.2f points%n",
                wide.getStock(), wide.getTarget(), wide.getSpread() * 100);
        assertTrue("a real spread pulls money in", wide.getStock() > 0);
        assertTrue("...and it settles near what the spread justifies",
                Math.abs(wide.getStock() - wide.getTarget()) < wide.getTarget() * .05);
        close("...on the spread NET of the premium", wide.getSpread(), .09 - .02 - .01, 1e-9);

        /* ================= 2. and it leaves when it closes ================= */
        out.println("\n--- and drains away when the reason goes ---");

        double atPeak = wide.getStock();
        for (int m = 121; m <= 240; m++) calm(wide, DebtManager.WORLD_BASE_RATE + .01, 1e9, m);
        out.printf("   the spread closes: $%,.0f -> $%,.0f%n", atPeak, wide.getStock());
        assertTrue("a closing spread takes the money with it", wide.getStock() < atPeak * .1);
        assertTrue("...without anybody panicking", !wide.isStopped());

        /* ================= 3. fragility is not a crisis ================= */
        out.println("\n--- and thin reserves are a fragility, not a crisis ---");

        /*
         * THE BUG THIS SECTION EXISTS FOR. Gating the run on the backing ratio
         * alone fired on the first dollar into any city that had never bought a
         * reserve - which is every young city - so the playtest logged 110
         * sudden stops in 333 years and hot money never accumulated at all. A
         * mechanic that fires constantly is as useless as one that never fires,
         * and it hid behind a number that looked like it was working.
         */
        CapitalFlows bare = new CapitalFlows();
        for (int m = 1; m <= 120; m++) calm(bare, .09, 0, m);
        out.printf("   no reserves at all, no shock: $%,.0f here, %s%n",
                bare.getStock(), bare.isStopped() ? "STOPPED" : "calm");
        assertTrue("a city with no reserves still attracts money", bare.getStock() > 0);
        assertTrue("...and is not in crisis for it", !bare.isStopped());

        /* ...until something happens. */
        double beforeShock = bare.getStock();
        bare.setMonth(121);
        bare.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01,
                10_000, 0, .20, false, false, 121);
        out.printf("   then the currency falls 20%%: $%,.0f -> $%,.0f  (%s)%n",
                beforeShock, bare.getStock(), bare.getStopReason());
        assertTrue("a shock on top of fragility is a run", bare.isStopped());
        assertTrue("...and the money starts leaving at once", bare.getStock() < beforeShock);
        assertTrue("...and is told why in words, both halves",
                bare.getStopReason().contains("currency")
                        && bare.getStopReason().contains("reserves"));

        /* ================= 4. reserves are the defence ================= */
        out.println("\n--- and a war chest is what stops it ---");

        CapitalFlows armed = new CapitalFlows();
        for (int m = 1; m <= 120; m++) calm(armed, .09, 1e9, m);
        double armedBefore = armed.getStock();
        armed.setMonth(121);
        armed.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01,
                10_000, armedBefore, .20, false, false, 121);

        out.printf("   the same 20%% fall, fully backed: $%,.0f -> $%,.0f  (%s)%n",
                armedBefore, armed.getStock(), armed.isStopped() ? "STOPPED" : "held");
        assertTrue("the same shock on a backed position is not a run", !armed.isStopped());
        assertTrue("...and the money stays", armed.getStock() > armedBefore * .9);

        /*
         * AND THE THRESHOLD IS WHERE IT SAYS IT IS, walked rather than asserted
         * at one point, because a rule that only holds at the two ends is not a
         * rule.
         */
        double firstRun = -1;
        for (double backing = 1.0; backing >= 0; backing -= .05) {
            CapitalFlows t = new CapitalFlows();
            for (int m = 1; m <= 120; m++) calm(t, .09, 1e9, m);
            double held = t.getStock();
            t.setMonth(121);
            t.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01,
                    10_000, held * backing, .20, false, false, 121);
            if (t.isStopped() && firstRun < 0) firstRun = backing;
        }
        out.printf("   the run starts once backing falls below %.0f%%"
                + " (the rule says %.0f%%)%n",
                firstRun * 100, CapitalFlows.PANIC_BACKING * 100);
        assertTrue("the defence works exactly where the constant says it does",
                Math.abs(firstRun - CapitalFlows.PANIC_BACKING) <= .05);

        /* A default runs the money whatever the reserves. */
        CapitalFlows welched = new CapitalFlows();
        for (int m = 1; m <= 120; m++) calm(welched, .09, 1e9, m);
        double richBefore = welched.getStock();
        welched.setMonth(121);
        welched.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01,
                10_000, 1e9, 0, false, true, 121);
        assertTrue("a default runs the money however deep the reserves",
                welched.isStopped() && welched.getStock() < richBefore);

        /* ================= 5. painful, never fatal ================= */
        out.println("\n--- and a stop is a bad decade, not an ending ---");

        CapitalFlows cycle = new CapitalFlows();
        for (int m = 1; m <= 120; m++) calm(cycle, .09, 0, m);
        double boom = cycle.getStock();
        cycle.setMonth(121);
        cycle.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01,
                10_000, 0, .20, false, false, 121);

        int monthsToEmpty = 0;
        for (int m = 122; m <= 200 && cycle.getStock() > boom * .05; m++) {
            calm(cycle, .09, 0, m);
            monthsToEmpty++;
        }
        out.printf("   $%,.0f left over %d months%n", boom, monthsToEmpty);
        assertTrue("the money does not vanish in a single month", monthsToEmpty > 2);
        assertTrue("...but it is gone within a couple of years", monthsToEmpty < 24);

        /* ...and it comes back, once the city is worth coming to again. */
        for (int m = 201; m <= 400; m++) calm(cycle, .09, 1e9, m);
        out.printf("   and returns to $%,.0f once the city is worth it again%n",
                cycle.getStock());
        assertTrue("a city that survives a stop can be lent to again",
                cycle.getStock() > boom * .5);
        assertTrue("...and is not still marked as stopped", !cycle.isStopped());

        /* ================= 6. it reaches the bank ================= */
        out.println("\n--- and it is the bank's funding, which is why it matters ---");

        Bank b = new Bank();
        b.refresh(10, 50_000, 10_000, 0, 0, 0);
        double capacityBefore = b.capacity();
        double gatheredBefore = b.depositsGathered();

        b.setForeignDeposits(200_000);
        out.printf("   deposits gathered $%,.0f -> $%,.0f, capacity $%,.0f -> $%,.0f%n",
                gatheredBefore, b.depositsGathered(), capacityBefore, b.capacity());

        assertTrue("hot money is funding the branch network could not gather",
                b.depositsGathered() > gatheredBefore + 199_000);
        assertTrue("...so it lifts what the bank can lend",
                b.capacity() > capacityBefore || b.capitalBound());
        close("...and the bank knows how much of its funding can walk",
                b.hotFundingShare(),
                200_000 / b.depositsGathered(), 1e-9);

        /*
         * AND IT IS OWED, WHICH IS THE HALF THAT IS EASY TO MISS. Cash arriving
         * with no matching liability is equity, and without that line the bank
         * recapitalised itself every time a foreign fund wired it money.
         *
         * The cash and the liability move TOGETHER, as Game moves them - a test
         * that sets one without the other measures a state the game cannot be
         * in, and this one did on the first attempt: it read the equity after
         * booking the liability and before the money arrived, and then asserted
         * the money arriving changed nothing.
         */
        Bank paired = new Bank();
        paired.refresh(10, 50_000, 10_000, 0, 0, 0);
        double equityBefore = paired.equity();

        paired.receiveHotMoney(200_000);
        paired.setForeignDeposits(200_000);
        close("money arriving does not make the bank richer",
                paired.equity(), equityBefore, .005);

        paired.returnHotMoney(200_000);
        paired.setForeignDeposits(0);
        close("...and money leaving does not make it poorer either",
                paired.equity(), equityBefore, .005);

        /*
         * AND THE TWO CONSTANTS AGREE WITH EACH OTHER.
         *
         * The largest position APPETITE and MAX_SPREAD can produce has to be
         * bigger than the threshold at which a position is called material, or
         * fragility is unreachable and every shock passes harmlessly. It was
         * unreachable: three months of output required against 1.08 possible.
         * Nothing failed, because a mechanic that cannot fire looks exactly
         * like one that has nothing to do.
         */
        out.printf("   the most that can ever be here is %.2f months of output;"
                + " material is %.2f%n",
                CapitalFlows.maxStockInMonthsOfOutput(), CapitalFlows.MATERIAL_MONTHS);
        assertTrue("a position CAN get big enough to be fragile",
                CapitalFlows.maxStockInMonthsOfOutput() > CapitalFlows.MATERIAL_MONTHS * 1.5);

        /* ================= 7. in a real city, and across a reload ================= */
        out.println("\n--- and it survives a city, and a reload ---");

        Path root = TempDirs.create("hotmoney");
        Game city = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));

        double worst = 0, floorOverWorld = 0, ruleGap = 0, peakTarget = 0;
        System.setOut(quiet);
        try {
            city.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, a fixture condition; OP1): "hot money actually arrives... in real money" below was found
            // against a city that taxes from month 1, and until OP1 a 1900 city had no income tax to 1916-17 and no sales tax to 1920: its carry
            // drew a smaller stock (a peak of $692 in fifteen years against the 1,000 asked), though the spread and the arrivals were there.
            // Since OP1 every lever is open from the founding, and the defaults are put back before a month has run.
            city.getEconomyManager().getTaxPolicy().reset();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(30_000_000);
            // BA1, 2026-11-04: THE FIXTURE NO LONGER CAUSED ITS CONDITION.
            boolean listBuilt = true;
            listBuilt &= order(city, "House", 400);
            listBuilt &= order(city, "Convenience Store", 6);
            listBuilt &= order(city, "Construction Depot", 30);
            listBuilt &= order(city, "Coal Power Plant", 1);
            listBuilt &= order(city, "Water Treatment Plant", 1);
            listBuilt &= order(city, "Industrial Bakery", 2);
            listBuilt &= order(city, "Paved Road", 30);
            listBuilt &= order(city, "Commercial Bank", 3);
            fixtureListBuilt = listBuilt;
            /*
             * THE FIXTURE HAS TO CAUSE THE CONDITION. Nineteenth sighting, and
             * the cleanest yet. Hot money comes for a carry: the city's rate
             * over the world's. A city that never touches the policy dial
             * prices its own paper from floorRate() = policy - 2%, which with
             * the default 3% policy is 1% against a world paying 2% - so the
             * spread is structurally ZERO, by a full point, before anything
             * else happens. This fixture never set the dial, and its assertion
             * "hot money actually arrives" was decided by whether two months
             * of bank-strain premium happened to spike the city's rate: it
             * passed on one buildings.json and failed on another, on a
             * power-plant capacity number. The threshold is policy > 4%; the
             * city is put well past it, and the spread is asserted as well as
             * the arrival, so the reason it passes is the reason it names.
             */
            DebtManager dial = city.getDebtManager();
            dial.setPolicyRate(.06);
            /*
             * THE CARRY IS CAUSED, AND READ OFF THE RULE (FS9). CapitalFlows.takeMonth() offers a spread of the better of what the bank pays
             * savers and the city's own rate, less the world's rate and the city's country premium, and nothing under nought; the city's own
             * rate is never under DebtManager.floorRate(), which stands on the dial. So the dial put at 6% before a month has run puts the
             * floor over the world's rate and the city's risk, and that is the fixture asserted below - not a half-point of spread that a
             * played city happened to offer.
             */
            floorOverWorld = dial.floorRate() - dial.worldRate() - dial.countryPremium();
            CapitalFlows cf = city.getCapitalFlows();
            for (int m = 0; m < AUDITED_MONTHS; m++) {
                double stockBefore = cf.getStock();
                city.simulateMonths(1);
                // the rule's own month (CapitalFlows.takeMonth()): what arrives is ARRIVAL_SPEED of the gap up to the target, and nothing when the target is under the stock or a stop is on (its target nought)
                double gap = Math.abs(cf.getArrived() - CapitalFlows.ARRIVAL_SPEED * Math.max(0, cf.getTarget() - stockBefore)) / Math.max(1, cf.getTarget());
                if (gap > ruleGap) ruleGap = gap;
                if (cf.getTarget() > peakTarget) peakTarget = cf.getTarget();
                double r = city.getLastMoneyAudit().relative();
                if (Math.abs(r) > Math.abs(worst)) worst = r;
            }
        } finally {
            System.setOut(out);
        }

        CapitalFlows flows = city.getCapitalFlows();
        out.printf("   fifteen years at a 6%% dial: $%,.0f in, $%,.0f out, peak $%,.0f"
                + " on a peak spread of %.2f points, %d stop(s); worst residual %.1e%n",
                flows.getLifetimeArrived(), flows.getLifetimeDeparted(),
                flows.getPeakStock(), flows.getPeakSpread() * 100,
                flows.getStopsSuffered(), worst);

        assertTrue("fixture: every order of the build list was taken, the power plant among them",
                fixtureListBuilt);
        assertTrue("fixture: the dial puts the city's own rate over the world's and its risk, so a carry is offered",
                floorOverWorld > 0);

        /*
         * COUNT HOW OFTEN IT ACTUALLY FIRES - K1 in the design queue, earned by
         * out-migration shipping fully tested and firing zero times in 4,002
         * months. A harness proves the code does what it was told; it never
         * proves the situation it was told about happens. (FS9: the situation
         * is now CAUSED - the dial above - so what arrives is a law, and its
         * size is the rule's: each month's arrival is ARRIVAL_SPEED of the gap
         * up to the target, and a position is real money when it is over
         * MIN_STOCK, the size under which CapitalFlows writes a position off,
         * and no more than the target it closes on.)
         */
        assertTrue("hot money actually arrives in a real city that offers a carry",
                flows.getLifetimeArrived() > 0);
        assertTrue("...every month's by the rule: ARRIVAL_SPEED of the gap up to the target", ruleGap < 1e-9);
        assertTrue("...in real money, not a rounding error",
                flows.getPeakStock() > CapitalFlows.MIN_STOCK);
        assertTrue("...and never more than the target the rule gives it",
                flows.getPeakStock() <= peakTarget * (1 + 1e-9));
        assertTrue("...and the books balance every month it does",
                Math.abs(worst) < 1e-9);

        System.setOut(quiet);
        Game reloaded;
        try {
            city.saveGame(5, "the hot city");
            reloaded = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
            reloaded.run();
            reloaded.loadGameSave(5);
        } finally {
            System.setOut(out);
        }

        CapitalFlows back = reloaded.getCapitalFlows();
        close("the position reloads", back.getStock(), flows.getStock(), .005);
        close("...and the record of what has moved",
                back.getLifetimeArrived(), flows.getLifetimeArrived(), .005);
        close("...and the bank is funded by it on the first tick, not the second",
                reloaded.getBank().getForeignDeposits(), flows.getStock(), .005);

        /*
         * AND THE PANIC CLOCK, which is the half a save would quietly drop.
         * A city loaded mid-stop with the clock reset finds the money flooding
         * straight back into a currency it had just run from.
         */
        CapitalFlows mid = new CapitalFlows();
        for (int m = 1; m <= 120; m++) calm(mid, .09, 0, m);
        mid.setMonth(121);
        mid.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01,
                10_000, 0, .20, false, false, 121);
        assertTrue("the fixture is genuinely mid-stop", mid.isStopped());

        CapitalFlows carried = new CapitalFlows();
        carried.restore(mid.toSaveArray());
        carried.setMonth(121);
        assertTrue("a city loaded mid-stop is still in it", carried.isStopped());
        close("...with the same months left to run",
                carried.stopMonthsLeft(), mid.stopMonthsLeft(), 0);

        /* ======== 8. and the city's own money goes the other way ======== */
        out.println("\n--- and the city's own money goes the other way ---");

        /*
         * THE MIRROR (2026-09-10). Seven sections above are a stranger's money
         * coming for a spread; this is the sectors' own going for one. See
         * OutwardInvestment for why a surplus economy needs it. Every claim is
         * CAUSED: the till is filled by hand, the bank's rate is handed in,
         * the borrower is given its loan directly.
         */
        Path outRoot = TempDirs.create("outward");
        Game rich = new Game(new GameFiles(outRoot.resolve("data"), outRoot.resolve("no-legacy")));
        System.setOut(quiet);
        try { rich.run(); } finally { System.setOut(out); }
        EconomyManager econ = rich.getEconomyManager();
        OutwardInvestment abroad = rich.getOutwardInvestment();
        String con = Sectors.CONSTRUCTION;
        String ind = Sectors.INDUSTRY;

        econ.setSectorCash(con, 1_000_000);          // a billion, idle
        econ.setSectorCash(ind, 500_000);            // half a billion, and a loan
        econ.getBusinessDebtManager().setAssets(ind, 2_000_000);
        econ.getBusinessDebtManager().issueLoan(ind, 100_000, 1);
        assertTrue("fixture: the borrower really owes something",
                econ.getBusinessDebtManager().getPrincipal(ind) > 0);

        // the bank pays nothing, the world pays two percent, for five years
        for (int m = 0; m < 60; m++) abroad.takeMonth(0, DebtManager.WORLD_BASE_RATE, 1.0, econ);

        double wealth = econ.getSectorCash(con) + abroad.localValue(con);
        out.printf("   after five years at a 2-point spread: US$%,.0fk abroad of $%,.0fk, target %.0f%%%n",
                abroad.getUsd(con), wealth, abroad.getTargetShare() * 100);
        assertTrue("idle money goes abroad for the world's rate", abroad.getUsd(con) > 0);
        assertTrue("...most of it, at this spread",
                abroad.localValue(con) / wealth > .5);
        assertTrue("...and not all of it - working capital stays",
                econ.getSectorCash(con) > 0
                        && abroad.localValue(con) / wealth <= OutwardInvestment.MAX_SHARE + 1e-9);
        // HD1, HD2 (2026-10-29, 30): payCoupons() strikes the coupon with the statement and keeps it abroad
        // (section 9), so takeMonth() alone earns nothing: the wealth is what it began with, the dollars held
        // are what was sent, and the till is touched by the move and by nothing else.
        close("takeMonth() alone earns no coupon: the wealth is what it began with", wealth, 1_000_000, .005);
        close("...the dollars held are what was sent, none rolled in",
                abroad.totalUsd(), abroad.getLifetimeOut() - abroad.getLifetimeHome(), .005);
        assertTrue("...and it struck no coupon", abroad.getInterestThisMonth(con) == 0);
        close("...so the till is touched by the move and by nothing else",
                econ.getSectorCash(con) + abroad.getLifetimeOut() - abroad.getLifetimeHome(), 1_000_000, .005);
        close("a sector with a loan keeps its money home", abroad.getUsd(ind), 0, 1e-9);

        // ...and the bank starts paying three percent: it comes home
        double wasAbroad = abroad.getUsd(con);
        for (int m = 0; m < 24; m++) abroad.takeMonth(.03, DebtManager.WORLD_BASE_RATE, 1.0, econ);
        out.printf("   two years after the bank pays 3%%: US$%,.0fk abroad, from US$%,.0fk%n",
                abroad.getUsd(con), wasAbroad);
        assertTrue("it comes home when the bank pays better", abroad.getUsd(con) < wasAbroad * .1);
        close("...to nothing, in the end", abroad.getTargetShare(), 0, 1e-9);

        /*
         * AND THE CURRENCY SEES IT. A surplus the sectors recycle abroad is
         * not a surplus of demand for the currency. Same trade, with and
         * without the outflow, on a ForeignAccounts told nothing else.
         */
        ForeignAccounts unrecycled = new ForeignAccounts();
        ForeignAccounts recycled = new ForeignAccounts();
        for (int m = 0; m < 60; m++) {
            unrecycled.takeMonth(bop(4_000, 2_000, 0), 6_000);
            recycled.takeMonth(bop(4_000, 2_000, 2_000), 6_000);
        }
        // The rate reads the overall balance against a year's GDP since XR1 (the balance's
        // level, ForeignAccounts.balanceTarget(), positive weaker): the premise is the old
        // pressure's, only the instrument is new - the fixture already passes a GDP of 6,000.
        out.printf("   balance level on a $2,000k surplus: %+.3f unrecycled, %+.3f recycled abroad%n",
                unrecycled.balanceTarget(), recycled.balanceTarget());
        assertTrue("fixture: the surplus alone would strengthen the currency",
                unrecycled.balanceTarget() < 0);
        close("a surplus sent abroad pushes the currency nowhere", recycled.balanceTarget(), 0, 1e-9);

        /*
         * AND A LIVE CITY CONSERVES IT. The move is inside the audited window;
         * if it were not, this is the assertion that would say so.
         */
        econ.setSectorCash(con, 1_000_000);
        rich.getBank().setDepositRate(0);
        double worstResidual = 0;
        System.setOut(quiet);
        try {
            for (int m = 0; m < 24; m++) {
                rich.simulateMonths(1);
                worstResidual = Math.max(worstResidual, Math.abs(rich.getLastMoneyAudit().relative()));
            }
        } finally {
            System.setOut(out);
        }
        out.printf("   two years live: US$%,.0fk abroad, worst residual %.2e%n",
                abroad.totalUsd(), worstResidual);
        assertTrue("a live city sends money abroad on its own", abroad.totalUsd() > 0);
        assertTrue("...and every month of it is conserved", worstResidual < 1e-9);

        /* ======== 9. the coupon abroad is profit, kept abroad (HD1, HD2) ======== */
        out.println("\n--- the coupon abroad is profit, kept abroad ---");

        /*
         * JERUS, 2026-10-28: "interest abroad as profit sure"; 2026-10-29, of
         * HD1-C's three ways: "Kept abroad (Recommended)". The coupon on a
         * business's dollars abroad used to roll into the dollars held and
         * reach no statement, so no profit tax and no dividend ever saw it
         * (his San Francisco city held $406.8T abroad, 47x GDP, 57% of it
         * compounded coupon). It is struck with the statements now
         * (OutwardInvestment.payCoupons()) as a line of finance income below
         * the operating line, and the cash stays where it was earned: the
         * dollars held grow by it, and the till pays the profit tax and the
         * dividend struck on it and receives none of it. (Paid home, as HD1
         * had it, it lifted the currency at low policy rates and inverted
         * MonetaryCheck's rate dial.) THE FIXTURE IS A TWIN: two cities that
         * are the same city, one of whose builders holds dollars abroad and
         * the other's none, played through the same months - so the one
         * difference between them is the coupon, and the profit, the tax, the
         * till, the dollars and the dividend each differ by exactly what the
         * rule says.
         *
         * BOTH TILLS ARE TOPPED UP first. A company over its target equity
         * has the exchange post a buyback bid for it (Exchange.postCompanies())
         * and asks for the cash with its cushion over: a till that is short
         * calls dollars home to find it. With the dollars only in one twin
         * that one recalls and buys, and the other cannot - a decision that
         * reads the till, and a recall at last month's rate besides - and the
         * twins part by far more than the coupon. With each till able to pay
         * what the exchange asks, both buy the same shares from the same
         * cash and no dollars are called home. A month is played with the
         * top-up in, in both and before any dollars: a sector's opening cash
         * is last month's close, so cash put in between would be NOT
         * ACCOUNTED FOR in the month measured.
         */
        String earner = Sectors.CONSTRUCTION;
        double topUp = 1_000;
        // The sale booked to the builders in each struck month (FS9): D$100k, set over the loss the plain twin made in a month, so the twin is in profit by what was booked and not by what its city happened to earn.
        double bookedSale = 100;
        // The step the rate is moved by between the two struck months (FS9), as a share of the rate the twins stood at: the revaluation of the dollars held is what was set.
        double rateMove = .04;
        Game plainCity = couponCity("couponplain"), heldCity = couponCity("couponheld");
        Sector plainSector = plainCity.getSectors().byKey(earner), heldSector = heldCity.getSectors().byKey(earner);
        /*
         * ...AND THE RATE PINNED, THEN MOVED BY A SET STEP (IC1, 2026-11-01; FS9), so that the coupon is the twins' one difference. The
         * founding regime leans against a fall (ForeignAccounts, A RESERVE DEFENDS A CURRENCY): the central bank sells dollars against a
         * month's net outflow, and the coupon is income in, so where the city's second year runs a deficit of about its size the
         * defence parts the twins by it (a move of -0.0112 in the rate on the path where an idle builder's crews are spare for the
         * staffing gate, the second month's books struck at two rates). IC1 left the currency to float, and whether the rate then
         * moved between the two struck months was a thing the played city did or did not do. The rate is held now
         * (ForeignAccounts.pinRate(), the model's lever for a fixture that measures something else: a pinned rate is not defended by a
         * sale, so the twins part by nothing but the coupon) at the rate both twins stood at, and between the two struck months both are
         * pinned again, one RATE_MOVE higher: the rate moves under the dollars held by what was set.
         */
        double rate0 = plainCity.getForeignAccounts().getRate();
        plainCity.getForeignAccounts().pinRate(rate0);
        heldCity.getForeignAccounts().pinRate(rate0);
        /*
         * ...AND THE BUILDERS' PROFIT SET (FS9). The plain twin earned a few hundred dollars short of a profit in the month struck on the
         * path it was played down (a loss of 0.3k: a profit tax with nothing to take, and the laws under it asked of a city that was
         * not there). The model has no setter for a sector's income, so the sale is booked as the model books one between two sectors:
         * Sector.sellOldMetal() on the seller and Sector.billForService() on the buyer, as CopperRefining.settle() does it - other revenue
         * for the builders, an input for the copper refiners, a transfer within the sectors that the audit nets. The buyer is topped up with
         * the sale of both months (a till put in between two months is not accounted for in the month measured, as above).
         */
        plainSector.addCash(topUp);
        heldSector.addCash(topUp);
        plainCity.getSectors().byKey(Sectors.COPPER_REFINING).addCash(2 * bookedSale);
        heldCity.getSectors().byKey(Sectors.COPPER_REFINING).addCash(2 * bookedSale);
        /*
         * FC2, 2026-11-23: ...AND THE BUILDERS HOLD NO DOLLARS AND OWE THE BANK, in both twins, so that the plain twin holds none on any
         * path. The twin's builders were not dollar-free on FC2's path: they held US$1.14k abroad from the founding years, and owing
         * nothing, with D$986k in the till and the world 2 points over the bank, they sent D$32.6k more abroad in the first month
         * (OutwardInvestment.takeMonth(): a sector sends its idle cash out when it owes nothing, and a borrower keeps its money home,
         * section 8) and as much again in the month struck, so the twin held US$49.4k at the hand-over, its coupon was 0.0556k and not
         * none, and the capital it sent out parted from its twin's by what it moved (-570.5 against -537.0). On main's path the builders
         * were in debt after a big order; on FC2's the foreign crews' work and the spare work they sold abroad left them owing nothing. The
         * condition is caused and not read. The dollars of the builders are put at nothing in both twins (OutwardInvestment.restore(), the
         * lever this section hands the dollars with), and a claim of LOAN_BY_HAND is written on them in both through the lender's own door
         * (BusinessDebtManager.issueLoan(), as BankCheck's tab city writes one), with the bank's cash it is paid out of and the builders'
         * till it is paid into moving with it, before the first month, where the top-up above is put in and the month is not measured. A
         * sector that owes sends nothing abroad, so the plain twin holds none in either month; the twin that is handed dollars below
         * recalls some at the rule's speed, which the laws below read as the month's move. ...AND THE BUILDERS HOLD NONE OF THE CITY'S BONDS: they
         * held D$96 of them on FC2's path (one bought while they owed nothing), and a borrower sells what it holds at a limit that reads its
         * wealth, the dollars in it, so the twin that was handed dollars sold D$0.050 of them in the month struck and its twin D$0.093, and the
         * till moved by 4.3e-5 more than the tax, the dollars and the buyback name. Their bonds are handed to the world in both twins, so no
         * bond is sold in either.
         */
        double handLoan = LOAN_BY_HAND;
        for (Game twin : new Game[] {plainCity, heldCity}) {
            double[] noDollars = twin.getOutwardInvestment().toSaveArray();
            noDollars[7 + 3 * java.util.Arrays.asList(Sectors.KEYS).indexOf(earner)] = 0;
            twin.getOutwardInvestment().restore(noDollars);
            for (CorporateBond bond : twin.getBondMarket().getBonds()) {
                double face = bond.company(earner);
                if (face <= 0) continue;
                bond.companies.remove(earner);
                bond.world += face;
            }
            twin.getEconomyManager().getBusinessDebtManager().issueLoan(earner, handLoan, twin.getMonth());
            twin.getBank().setCash(twin.getBank().getCash() - handLoan);
            twin.getSectors().byKey(earner).addCash(handLoan);
        }
        quietMonth(plainCity);
        quietMonth(heldCity);
        assertTrue("fixture: the builders still owe the bank in both twins, so neither sends dollars abroad",
                plainCity.getEconomyManager().getBusinessDebtManager().getPrincipal(earner) > 0
                        && heldCity.getEconomyManager().getBusinessDebtManager().getPrincipal(earner) > 0);
        boolean sameCity = plainCity.getMonth() == heldCity.getMonth()
                && Double.compare(plainCity.getForeignAccounts().getRate(), heldCity.getForeignAccounts().getRate()) == 0;
        for (Sector x : plainCity.getSectors().all()) {
            sameCity &= Double.compare(x.getCash(), heldCity.getSectors().byKey(x.key()).getCash()) == 0;
        }
        assertTrue("fixture: the two cities are the same city before the dollars", sameCity);

        OutwardInvestment held = heldCity.getOutwardInvestment();
        double heldUsd = 50_000;
        double[] stock = held.toSaveArray();
        stock[7 + 3 * java.util.Arrays.asList(Sectors.KEYS).indexOf(earner)] = heldUsd;
        held.restore(stock);
        assertTrue("fixture: a sector really holds dollars abroad and its twin holds none",
                held.getUsd(earner) == heldUsd && plainCity.getOutwardInvestment().getUsd(earner) == 0);

        bookSale(plainCity, earner, bookedSale);
        bookSale(heldCity, earner, bookedSale);
        quietMonth(plainCity);
        quietMonth(heldCity);
        double monthRate = held.getLastRate();
        double coupon = held.getInterestThisMonth(earner);
        double taxRate = heldSector.getTaxRate();
        Sector.Statement plainStatement = plainSector.statement(), heldStatement = heldSector.statement();
        SectorBooks.SectorMonth plainMonth = plainCity.getSectorBooks().get(earner);
        SectorBooks.SectorMonth heldMonth = heldCity.getSectorBooks().get(earner);
        out.printf("   %s holds US$%,.0fk abroad at %.4f: coupon %,.3fk, profit before tax %,.3fk against %,.3fk, tax rate %.0f%%%n",
                earner, heldUsd, monthRate, coupon, heldStatement.preTaxIncome, plainStatement.preTaxIncome, taxRate * 100);

        close("the coupon is the dollars held x the world's rate / 12, at the month's rate",
                coupon, heldUsd * heldCity.getDebtManager().worldRate() / 12 * monthRate, 1e-9);
        assertTrue("fixture: the till covered the month's dividend, so no dollars were called home",
                heldMonth.openingCash() >= heldMonth.dividendsPaid());
        // ...to a billionth of the buyback (ASH3): the households' offers read their own deposit interest, which the bank's
        // payout parts by a hundred-thousandth (BANK_PAYS below), and the buyback with them by 6e-9 of D$68.6k; a recall
        // to pay for a larger one would part them by the dollars called home.
        close("fixture: both twins bought back the same shares, so none were called home for it",
                heldMonth.sharesBoughtBack(), plainMonth.sharesBoughtBack(), 1e-9 * Math.max(1, Math.abs(plainMonth.sharesBoughtBack())));
        // ...kept abroad: the dollars held GREW by it, at this month's rate, beside what the month moved.
        close("...and the dollars held grew by it: what was held, the coupon and what the month moved",
                held.getUsd(earner), heldUsd + coupon / monthRate + held.getMovedThisMonth(earner) / monthRate, 1e-9);
        out.printf("   its dollars after the month: US$%,.3fk, of which the coupon US$%,.3fk; its till %,.3fk against its twin's %,.3fk%n",
                held.getUsd(earner), coupon / monthRate, heldMonth.cash(), plainMonth.cash());

        close("the statement carries it as a line of its own", heldStatement.foreignIncome, coupon, 1e-9);
        close("...the twin's carries none", plainStatement.foreignIncome, 0, 0);
        close("...inside the profit: before tax is operating + interest abroad - the costs below it",
                heldStatement.preTaxIncome, heldStatement.operatingIncome + heldStatement.foreignIncome
                        - heldStatement.interest - heldStatement.borrowingCosts - heldStatement.propertyTax
                        - heldStatement.salesTax, 1e-9);
        close("...not in the operating line: the twins' operating income is the same",
                heldStatement.operatingIncome, plainStatement.operatingIncome, 1e-9);
        close("...nor in what it sold: the twins' revenue is the same", heldStatement.revenue, plainStatement.revenue, 1e-9);
        assertTrue("the coupon twins use the same profit-tax rate",
                Double.compare(taxRate, plainSector.getTaxRate()) == 0);
        assertTrue("fixture: the twin is in profit, so the profit tax has something to take",
                plainStatement.preTaxIncome > 0 && plainStatement.profitTax > 0 && taxRate > 0);
        close("profit before tax differs by the coupon",
                heldStatement.preTaxIncome - plainStatement.preTaxIncome, coupon, 1e-9);
        close("...the profit tax by the coupon x the tax rate",
                heldStatement.profitTax - plainStatement.profitTax, coupon * taxRate, 1e-9);
        close("...the profit it kept by the coupon x (1 - the tax rate)",
                heldStatement.netIncome - plainStatement.netIncome, coupon * (1 - taxRate), 1e-9);
        close("...and its books read the same coupon", heldMonth.foreignInterest(), coupon, 1e-9);

        // ...the till pays the tax on it and none of it arrives: what the month moved abroad or home, what the thieves
        // took of the larger till (a share of it), the shares each bought back (the same, by the guard above) and what
        // the bank paid on its balance (BANK_PAYS), aside.
        /*
         * BANK_PAYS (ASH3, 2026-11-29). The bank pays its depositors what its margin covers (Bank.chooseDepositRate(): the
         * month's deposit interest is held to its margin over payroll and upkeep), and the sectors' part is shared by what
         * each till holds when it is paid (Game: AND THE SAVERS ARE PAID), after the profit tax. On main's path the bank's
         * margin paid the sectors nothing in either struck month, and this section said so; on ASH3's path, whose founding
         * years run with fewer hungry months, the margin covers its depositors: D$0.233k to the builders in the first
         * struck month. So the twin that paid the coupon's tax is paid D$0.0013k less of it, and the next month the twin
         * with the dollars brought home is paid more. A bank does pay interest on a balance; that is a line of the cash
         * flows of its own (SectorStatements.CASH_DEPOSIT_INTEREST), and it is named aside here as the others are.
         */
        double paidOnBalance = heldMonth.depositInterest() - plainMonth.depositInterest();
        close("the till moved only by the tax: the coupon x the tax rate less, none of it received",
                (heldMonth.cash() - plainMonth.cash()) + (heldMonth.investedAbroad() - plainMonth.investedAbroad())
                        + (heldMonth.stolen() - plainMonth.stolen())
                        + (heldMonth.sharesBoughtBack() - plainMonth.sharesBoughtBack()) - paidOnBalance,
                -coupon * taxRate, 1e-9);
        assertTrue("...and its cash flow still closes: nothing unaccounted for",
                Math.abs(heldMonth.unexplained()) <= 1e-9 * Math.max(1, heldMonth.unexplainedScale()));
        SectorBooks.SectorMonth noMonth = SectorBooks.SectorMonth.none(earner);
        SectorStatements.Table heldFlow = SectorStatements.cashFlow(heldMonth, noMonth);
        SectorStatements.Table plainFlow = SectorStatements.cashFlow(plainMonth, noMonth);
        close("...with the coupon a line of its own in the cash flows, taken out again: minus the coupon",
                heldFlow.now(SectorStatements.CASH_KEPT_ABROAD), -coupon, 1e-9);
        close("...the twin's has none there", plainFlow.now(SectorStatements.CASH_KEPT_ABROAD), 0, 0);
        assertTrue("...and the line shows for the one and not the other",
                heldFlow.row(SectorStatements.CASH_KEPT_ABROAD).shown() && !plainFlow.row(SectorStatements.CASH_KEPT_ABROAD).shown());

        // ...and the balance of payments reads what a reinvested coupon is: income in, the same out as investment. What the
        // rest of the city sent abroad is named aside (ASH3): the other sectors and the households decide it on balances the
        // bank's interest parts (BANK_PAYS, above), D$0.0016k between the twins on ASH3's path, none on main's.
        MoneyAudit.Result heldAudit = heldCity.getLastMoneyAudit(), plainAudit = plainCity.getLastMoneyAudit();
        double restSent = (heldCity.getOutwardInvestment().getInvestedAbroadThisMonth() - plainCity.getOutwardInvestment().getInvestedAbroadThisMonth())
                + (heldCity.getHouseholdBalance().getSentAbroad() - plainCity.getHouseholdBalance().getSentAbroad());
        close("the balance of payments: the income received differs by the coupon",
                heldAudit.incomeIn - plainAudit.incomeIn, coupon, 1e-9);
        close("...and the capital sent out less brought home by the coupon and what the month moved",
                (heldAudit.financialOut - heldAudit.financialIn) - (plainAudit.financialOut - plainAudit.financialIn) - restSent,
                coupon + held.getMovedThisMonth(earner), 1e-9 * Math.max(1, Math.abs(coupon + held.getMovedThisMonth(earner))));
        assertTrue("...what the rest of the city sent abroad parts the twins by an echo, under a thousandth of the coupon",
                Math.abs(restSent) < 1e-3 * coupon);

        int company = Equity.indexOf(earner);
        close("the dividend it will be struck on is larger by PAYOUT x the coupon x (1 - the tax rate)",
                heldCity.getEquity().dividendDue(company, heldMonth.netIncome())
                        - plainCity.getEquity().dividendDue(company, plainMonth.netIncome()),
                Equity.PAYOUT * coupon * (1 - taxRate), 1e-9);

        // ...and the register values the business on what it earned, its money at face beside it (EM1): the coupon is in the profit
        // since HD2, so it is taken out of the income the register records, and counted with what its money earns.
        close("the register reads the business without the coupon: the twin's net income",
                heldMonth.businessNetIncome(), plainMonth.netIncome(), 1e-9);
        close("...the coupon after its tax is left to what its money earns: the coupon x (1 - the tax rate)",
                heldMonth.foreignInterestAfterTax(), coupon * (1 - taxRate), 1e-9);
        close("...and the register's earnings are the twin's, the same twelve months",
                heldCity.getEquity().getTrailingIncome(company) - plainCity.getEquity().getTrailingIncome(company), 0, 1e-9);

        // ...and the next month pays it, and the rate has moved under the dollars it still holds.
        double usdBefore = held.getUsd(earner), rateBefore = held.getLastRate();
        plainCity.getForeignAccounts().pinRate(rate0 * (1 + rateMove));
        heldCity.getForeignAccounts().pinRate(rate0 * (1 + rateMove));
        bookSale(plainCity, earner, bookedSale);
        bookSale(heldCity, earner, bookedSale);
        quietMonth(plainCity);
        quietMonth(heldCity);
        SectorBooks.SectorMonth plainNext = plainCity.getSectorBooks().get(earner);
        SectorBooks.SectorMonth heldNext = heldCity.getSectorBooks().get(earner);
        double paidMore = heldNext.dividendsPaid() - plainNext.dividendsPaid();
        out.printf("   the next month's dividend: %,.3fk against %,.3fk%n", heldNext.dividendsPaid(), plainNext.dividendsPaid());
        assertTrue("the dividend paid the next month is larger", paidMore > 0);
        close("...by PAYOUT x the coupon x (1 - the tax rate)", paidMore, Equity.PAYOUT * coupon * (1 - taxRate), 1e-6);

        double rateNow = held.getLastRate();
        double couponNext = held.getInterestThisMonth(earner);
        out.printf("   the rate moved from %.6f to %.6f under US$%,.0fk: revalued %,.3fk%n", rateBefore, rateNow, usdBefore,
                SectorStatements.abroadRevalued(heldNext, heldMonth));
        assertTrue("fixture: the rate moved between the two struck months", Math.abs(rateNow - rateBefore) > 1e-6);
        close("...by the step that was set", rateNow - rateBefore, rate0 * rateMove, 1e-9);
        assertTrue("fixture: the till covered that month's dividend too, so no dollars were called home",
                heldNext.openingCash() >= heldNext.dividendsPaid());
        close("what it holds abroad, revalued, is the dollars held x the rate's move",
                SectorStatements.abroadRevalued(heldNext, heldMonth), usdBefore * (rateNow - rateBefore), 1e-6);
        close("...and the month's coupon is struck on the dollars it began with, at the new rate",
                couponNext, usdBefore * heldCity.getDebtManager().worldRate() / 12 * rateNow, 1e-9);
        close("...the revaluation is not in the profit: it differs from its twin's by the coupon alone",
                heldSector.statement().preTaxIncome - plainSector.statement().preTaxIncome, couponNext, 1e-9);

        // ...over both months the till moved only by the tax on both coupons and the extra dividend: the move abroad or
        // home, the thieves' share of the larger till and the shares bought back (the same, by the guard above) named
        // aside, as each is a line of the cash flows, and what the bank paid on its balance in each month (BANK_PAYS, above:
        // on main's path it paid this sector's till nothing in either month; on ASH3's the larger till is paid D$1.03k more
        // of it in the second).
        //
        // EM2 (2026-10-30): the tax on the SECOND coupon is the coupon x the tax rate less what the twin's loss shields of it, named
        // aside as the others are. A profit is taxed and a loss refunds nothing (Sector.statement(): profitTax = max(pre-tax x rate, 0)),
        // so where the plain twin is at a loss the dollars' twin pays tax on the coupon less that loss. The twin's second month was a
        // profit on main (construction billed 162k, pre-tax 65k) and is a loss under the quote (the city's building went another
        // way: it billed 21.5k, pre-tax -5.1k), so 0.766k of the coupon went untaxed: the floor of the tax, no money from nowhere
        // (0.766k is 15% of 5.1k). FS9: the second month's profit is caused as the first's is - the sale is booked again before it - and
        // asserted below, so the shield is nothing here; the law keeps its form for the day a loss is booked.
        assertTrue("fixture: the twin is in profit in the second month too, so no loss of its own shields the coupon from the profit tax",
                plainNext.preTaxIncome() > 0);
        double lossShield = Math.min(couponNext, Math.max(0, -plainNext.preTaxIncome()));
        out.printf("   the second month: the twin's pre-tax %,.3fk, so %,.3fk of the coupon's %,.3fk is shielded from the profit tax%n",
                plainNext.preTaxIncome(), lossShield, couponNext);
        close("the profit tax the second coupon paid is the coupon x the tax rate, less what the twin's loss shields of it",
                heldNext.tax() - plainNext.tax(), taxRate * (couponNext - lossShield), 1e-9);
        close("over both months the till moved only by the tax on both coupons and the extra dividend",
                (heldNext.cash() - plainNext.cash())
                        + (heldMonth.investedAbroad() - plainMonth.investedAbroad())
                        + (heldNext.investedAbroad() - plainNext.investedAbroad())
                        + (heldMonth.stolen() - plainMonth.stolen()) + (heldNext.stolen() - plainNext.stolen())
                        + (heldMonth.sharesBoughtBack() - plainMonth.sharesBoughtBack())
                        + (heldNext.sharesBoughtBack() - plainNext.sharesBoughtBack())
                        - paidOnBalance - (heldNext.depositInterest() - plainNext.depositInterest()),
                -taxRate * (coupon + couponNext - lossShield) - Equity.PAYOUT * coupon * (1 - taxRate), 1e-9);

        // ...and what a save keeps of it.
        Sector.Statement kept = heldSector.toState().statement.toStatement();
        close("the statement's coupon survives a save", kept.foreignIncome, couponNext, 0);
        plainSector.restoreStatement(kept);
        close("...and a load puts it back", plainSector.statement().foreignIncome, couponNext, 0);

        // ...every month of it conserved, with the coupon flowing and the dollars moving.
        double couponResidual = 0;
        System.setOut(quiet);
        try {
            for (int m = 0; m < 12; m++) {
                heldCity.simulateMonths(1);
                couponResidual = Math.max(couponResidual, Math.abs(heldCity.getLastMoneyAudit().relative()));
            }
        } finally {
            System.setOut(out);
        }
        out.printf("   a year on: US$%,.0fk abroad, worst residual %.2e%n", held.getUsd(earner), couponResidual);
        assertTrue("every month of it is conserved: the money audit closes", couponResidual < 1e-9);

        /* ======== 10. a month that is not a figure moves nothing (NRD1) ======== */
        notAFigure();

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /**
     * Section 10 (NRD1): a month that is not a figure moves no hot money. The bare part hands the rule a city rate, then a GDP, that is
     * not a number; the city's part causes it as PrizeCheck's section 19 does, the treasury's cash set to NaN for a month (the month's cash
     * update is blocked, and the city's rate is NaN), then put back. Shown red by mutation: without the hold in takeMonth the stock is NaN
     * for good, the bank's equity with it, and the next month throws in the housing market.
     */
    static void notAFigure() {
        out.println("\n--- a month that is not a figure moves no hot money, and the stock stays a figure ---");
        double carry = DebtManager.WORLD_BASE_RATE + .03;   // three points over the world, one of them the premium: money comes
        CapitalFlows held = new CapitalFlows(), skipped = new CapitalFlows();
        for (int m = 1; m <= 60; m++) { calm(held, carry, 1e9, m); calm(skipped, carry, 1e9, m); }
        double before = held.getStock(), spreadBefore = held.getSpread();
        assertTrue("fixture: sixty months at a carry built a stock", before > 0 && Double.isFinite(before));
        held.setMonth(61);
        held.takeMonth(.02, Double.NaN, DebtManager.WORLD_BASE_RATE, .01, 10_000, 1e9, 0, false, false, 61);
        close("a month whose city rate is not a number leaves the stock", held.getStock(), before, 0);
        assertTrue("...nothing came or went, the spread last month's", held.getArrived() == 0 && held.getDeparted() == 0 && held.getSpread() == spreadBefore);
        held.setMonth(62);
        held.takeMonth(.02, carry, DebtManager.WORLD_BASE_RATE, .01, Double.NaN, 1e9, 0, false, false, 62);
        close("...as does one whose GDP is not a number", held.getStock(), before, 0);
        calm(held, carry, 1e9, 63);
        calm(skipped, carry, 1e9, 63);
        close("the next month moves it as if the two had not been", held.getStock(), skipped.getStock(), 1e-9 * Math.max(1, skipped.getStock()));

        out.println("\n--- a city whose treasury's cash was not a number for a month plays the next with its bank in figures ---");
        Game g = couponCity("hot-money-not-a-figure");
        CapitalFlows hot = g.getCapitalFlows();
        Bank bank = g.getBank();
        double cash = g.getCash();
        assertTrue("fixture: the bank has branches and a weighted book, so its own wholesale spread reads its equity (" + bank.getBranches()
                + " / " + bank.getWeightedBook() + " / " + bank.capitalTarget() + ")", bank.getBranches() > 0 && bank.getWeightedBook() > 0 && bank.capitalTarget() > 0);
        g.setCashForTest(Double.NaN);
        String thrown = null;
        System.setOut(quiet);
        try { g.simulateMonths(1); } catch (RuntimeException e) { thrown = String.valueOf(e); } finally { System.setOut(out); }
        assertTrue("fixture: the month played (" + thrown + ") and its city rate is not a number", thrown == null && Double.isNaN(g.getDebtManager().getRate()));
        assertTrue("its hot money, the bank's foreign deposits and equity are figures", Double.isFinite(hot.getStock())
                && Double.isFinite(bank.getForeignDeposits()) && Double.isFinite(bank.equity()));
        g.setCashForTest(cash);
        System.setOut(quiet);
        try { g.simulateMonths(1); } catch (RuntimeException e) { thrown = String.valueOf(e); } finally { System.setOut(out); }
        assertTrue("with the cash back the next month plays: nothing threw (" + thrown + ")", thrown == null);
        assertTrue("...its city rate, the stock and the bank's equity are figures", Double.isFinite(g.getDebtManager().getRate())
                && Double.isFinite(hot.getStock()) && Double.isFinite(bank.equity()));
        double householdRate = bank.householdRate(g.getDebtManager().getPolicyRate());
        assertTrue("...and so is the household rate, which the bank's own spread (LE1) reads its equity into (" + householdRate + ")",
                Double.isFinite(householdRate));
    }

    /** A plain founding city two years on: its builders have earned, so a sector is in profit and the profit tax has something to take (HD1). */
    static Game couponCity(String label) {
        Game g = new Game(GameFiles.scratch(label));
        // The world this twin is written against: the constant world rate (XR4), as BondCheck's and MapCheck's played cities have it. Under the US's
        // rate on the default path the world stood over the city's dial at month 27 (4.75% against 3%) once the calendar began in 1900 (EP1: the
        // path's draws are keyed by calendar year), the bank lent a carry book to the sectors' abroad, and the book differs between the twins by
        // what their tills do to the bank's cash - so the twins differed by more than the coupon. A fixture causes its condition: the twins' one
        // difference is the coupon, with no carry in either. Its premise unmoved.
        g.quietTheWorldForTheD();
        System.setOut(quiet);
        try {
            g.run();
            // THE PROFIT TAX IN THE FIXTURE (R0, OP1): this twin's premise is a profit tax with something to take, and until OP1 a 1900 city had
            // none until 1916 (its sectors read a tax rate of 0%). Since OP1 every lever is open from the founding, and the defaults are put back
            // before a month has run.
            g.getEconomyManager().getTaxPolicy().reset();
            g.simulateMonths(24);
        } finally { System.setOut(out); }
        return g;
    }

    /** The months the hot city is played with an audit each: ten panic windows (PANIC_MONTHS), so the money arrives, runs home in a stop and comes back over the audit. */
    static final int AUDITED_MONTHS = 10 * CapitalFlows.PANIC_MONTHS;

    /** The claim written by hand on the builders in each coupon twin (FC2, 2026-11-23), D$100k: a tenth of the till the twins are topped up with, so the builders owe the bank and send no dollars abroad. */
    static final double LOAN_BY_HAND = 100;

    /** A sale of old metal booked to a seller as the model books one (CopperRefining.settle()): other revenue for the seller, an input for the copper refiners, a transfer within the sectors. */
    static void bookSale(Game g, String seller, double amount) {
        g.getSectors().byKey(seller).sellOldMetal(amount);
        g.getSectors().byKey(Sectors.COPPER_REFINING).billForService(seller, OldMetal.LINE, amount);
    }

    /** One month of a city, its log kept quiet. */
    static void quietMonth(Game g) {
        System.setOut(quiet);
        try { g.simulateMonths(1); } finally { System.setOut(out); }
    }

    /** A month at the city's edge: goods in and out, and money the sectors sent abroad. */
    static MoneyAudit.Result bop(double exports, double imports, double investedAbroad) {
        double[] f = new double[10];
        f[0] = exports;
        f[1] = imports;
        f[5] = investedAbroad;
        return new MoneyAudit.Result(0, 0, 0, exports, imports + investedAbroad, 0, "", f);
    }

    /** BA1, 2026-11-04: whether section 7's whole build list was taken (see the comment where it is ordered). */
    static boolean fixtureListBuilt;

    /** An order paid out of cash: the treasury is raised to the order's quote if the queue's price outran it; true if the order was taken. */
    static boolean order(Game game, String name, int quantity) {
        BuildingsTemplate t = template(game, name);
        double quote = game.quoteBuildOn(t, quantity, Landmasses.CHOSEN).total;
        if (quote > game.getCash()) game.setCashForTest(quote);
        return game.buildStack(t, quantity, false) == Game.BuildResult.SUCCESS;
    }

    static BuildingsTemplate template(Game game, String name) {
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException("no template named " + name);
    }
}
