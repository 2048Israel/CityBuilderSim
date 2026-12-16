package ham.citybuildersim;

import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.ui.Money;
import ham.citybuildersim.ui.PolicyBench;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

/**
 * The Policy tab's previews (0.7.36): PolicyPreview and the reads it is made
 * of, held to the month's own books in a played city.
 *
 * WHY. Every dial on the Policy tab shows what it would do before it is
 * applied, and since 0.7.36 every "after" is a model read on the class that
 * owns the arithmetic, asked of a detached copy of the policy the staged set
 * was put through (the project's spec-policy-0735.md, D2). A read that did
 * not reproduce the month's own figure at the city's own dials, a copy that
 * wrote into the city's decision log, or a preview that differed from what
 * the model computes once the same dials are applied would be a confident
 * wrong answer on the screen where the player decides the budget. It is
 * advice, not a model change, so nothing in the default playtest reaches it:
 * this is the only place it is played.
 *
 * What this has to prove:
 *   1. THE COPY is every dial, detached: its own setters clamp as the city's
 *      do, a move on it moves nothing in the city, and it records no decision.
 *   2. AT THE CITY'S OWN POLICY every line is the month's: each sector's
 *      profit tax its booked tax, its sales tax its net, the wage tax by
 *      band summed to getWageTax(), property each sector's charge at the roll
 *      as it stands, the contribution and both premiums off the wage bill,
 *      the pensions, the EI bill on the pool, the pensioner household, the
 *      central bank's compression and ceiling, the floor in today's money -
 *      and THE BUDGET moves by nothing.
 *   3. THE BUDGET is last month's balance plus each line's move: a tax-only
 *      set moves it by the take's move, the pension by the pensions', the
 *      clinic's fee by the fees at one - and since 0.7.103 (Jerus's A7) the
 *      fuel duty by the month's litres at the pump at the duty charged, at
 *      the city's own dial the month's duty.
 *   4. THE OTHER READS: the savers' rate the bank would choose, between where
 *      it is and where it heads; the compression and the ceiling at another
 *      setting; the floor's cash and founding figures one way and back; the
 *      floor lifting only the wages under it (WG1: the posts filled in the jobs
 *      it reaches, none when it stays under every target, the city's own payroll
 *      job by job, the job cover).
 *   5. AFTER A LOAD the take at the city's own policy is the saved month's.
 *   6. APPLIED, THE PREVIEW IS THE MODEL: the same dials set on the city
 *      read as the copy did; the take struck on the copy is the take struck
 *      on the city after, on the same books; a month on, the EI bill the
 *      treasury paid at the top of it and the bank's tax charged there are
 *      the previews struck before it, to the cent, and each payroll line is
 *      the month's own at the new dials (6b: section 2 again, there).
 *   7. A DIAL AT ZERO previews something (the spec's B9): the old screen
 *      scaled today's figure by the ratio of two rates and read nothing from
 *      a contribution, a pension, a premium or a benefit at zero.
 *   8. THE FUND'S WITHDRAWAL (0.7.48, C2): at the dial in force the
 *      preview's due is next month's, struck when it comes; and a year on,
 *      earning nothing, the fund is its value times (1 - the rate) to the
 *      twelfth, which is what twelve of the model's own withdrawals leave. With
 *      cash paid in past what the rule can place (RB1), the same two on the
 *      idle cash's withdrawal, the larger of the dial and a 24th.
 *   9. ZONING'S BEFORE AND AFTER (0.7.107, batch Z1): a zone and a forest
 *      law staged on a copy move nothing in the city, and applied read as
 *      the copy did - what the zone holds, what that ground would fetch, the
 *      price given up, the forest's three kinds and the ground free for
 *      anyone; and a zone's tax relief is the property tax un-zoning it
 *      would raise.
 *  10. THE PORT DUES (FR4; the dial is FR3's): in a city whose berth has
 *      worked, the dues previewed at the city's own dial are the month's,
 *      Freight's and the treasury's, to the bit; at 2 twice that, which is
 *      what a twin that ran the month at 2 paid, to the cent; at 0 none, and
 *      the budget moves by the dues' move alone; a tonne's handling at a dial
 *      is the division's quote at it; and the copy's dial clamps as the
 *      city's does.
 *
 * Every fixture causes its condition. FS17 (docs/studies/flaky-suite.md 5): the sections that read what the played city happened to become cause
 * it after city() returns, and none is left an Observation: the bank's profit is given by hand (Bank.setProfitLastMonth()) and the EI pool is the
 * city's employers laid off past twice its vacancies (layOff()), section 3 reads a twin whose dials are the defaults and whose fuel duty is set by hand
 * (budgetTwin()), section 4's deposits are put in the bank's book and a month's revenue filed with the central bank by hand, and the floor's sections
 * (4 and the minimum-wage page) read laddered()'s twin: LADDER_POSTS posts in every job but one, the skilled as many as their posts, every band at
 * par with its supply, so the rungs, the floors against them, the unskilled market and the workers paid the floor are the ladder's own; section 8
 * puts a share order by hand beside the idle cash, and section 10's berths are handed their share (LandlordPortCheck.handShares()) each month the
 * port is worked until a quote is struck. What a month's flows hold that no setter reaches (the seniors, the clinics' patients, the litres at the pump)
 * stays a fixture assertion.
 */
public class PolicyPreviewCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-100s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** Money is in thousands, so this is a cent. */
    static final double CENT = 1e-5;

    static boolean near(double a, double b) { return Math.abs(a - b) <= CENT; }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    /**
     * A played city with every line of the Policy tab in it: homes, shops,
     * a diner and builders; a mine, a foundry and a fabrication shop; power,
     * water and roads; a commercial bank (its profit tax), clinics (their
     * fees) and schools; put up finished out of a Wealthy treasury and played
     * five years - long enough for pensioners, claimants and students.
     *
     * 580 HOMES SINCE 0.7.55, where it was 500. The ground is priced by how
     * crowded the city is now (LandMarket, THE CROWDING PREMIUM): 4,300 people
     * on its 18.9 square kilometres pay the base, where the size premium had
     * charged about 17 times it, and its businesses hired the pool empty -
     * none on EI in month 62, the month section 6 reads. With 580 homes the
     * pool holds claimants in the months sections 6 and 7 read (222 and 115).
     *
     * 700 HOMES SINCE FR2, where it was 580. Haulage carries the city leg of
     * every bulk tonne at one quote, and a works no longer keeps its own vans
     * for its bulk (I4's weighing), so the fixture's businesses grow
     * differently: by month 61 the city stands a Construction Materials Plant
     * (250 posts; none stood before) and offers 2,474 posts where it offered
     * 2,125, and the 209 claimants of month 61 were hired - none on EI in the
     * months sections 6 and 7 read (4,106 people, 0 claimants). 700 homes put
     * the pool back (204 claimants at month 61, 254 in section 7), the same
     * remedy as 0.7.55's, for the same reason: the condition is a pool that
     * the city's businesses have not hired empty.
     *
     * THE D$ HELD SINCE AN1, where the float moved it. With the goods struck
     * at a D$ that follows the D$ slowly the city's rate ends the five years
     * at 0.87 D$ a US$ (1.34 on main, where the prices chased it up), imports are
     * cheaper, and the city hires its pool empty again: 4,990 people, 0 on EI
     * and 46 openings at month 61 (4,634, 208 on EI and 1 opening on main).
     * This fixture measures the Policy tab's previews, not the currency, so
     * the rate is held where the founding leaves it: 4,622 people and 197 on
     * EI at month 61.
     *
     * 800 HOMES SINCE PT1-M4, where it was 700. The works department that
     * built 400 points for nobody is retired and the city founds with a
     * Builders' Yard that builds 160, so the fixture's businesses grow
     * differently again and hire the pool empty (4,906 people, 0 on EI at
     * month 61: sections 6 and 7 had no claimants to price the benefit on).
     * 800 homes put the pool back, the same remedy as 0.7.55's and FR2's:
     * 5,075 people and 117 on EI at month 61.
     */
    static Game city(Path root) {
        GameFiles files = new GameFiles(root.resolve("city"), root.resolve("city-no-legacy"));
        Game g = new Game(files);
        // XR4: the world's price of money is held too, at the constant: under the US's rate (5.5% at the founding) the town's bank
        // makes no profit by month 61 and its pool has no claimant, so sections 6 and 7 had nothing to preview. The world quieted
        // for the D$, as BondCheck's and MapCheck's played cities are; the previews are the fixture's subject, not the world.
        g.quietTheWorldForTheD();
        quietly(() -> {
            g.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): the previews are of dials that exist, and until OP1 on history's dates the taxes,
            // the pension, EI and the rest were shut until 1916-1966. Since OP1 every lever is open from the founding, and the defaults are put
            // back before a month has run.
            g.getEconomyManager().getTaxPolicy().reset();
            // AN1 (2026-10-22): the D$ is held (see above); the reload twin of section 5 runs no month, so no side of it floats.
            g.getForeignAccounts().pinRate(g.getForeignAccounts().getRate());
            // LD1 (2026-10-31): Freight builds no Rail Depot here. WN3 held Cement & Concrete too (its Lime Kiln, 45 months on site,
            // defaulted in months 48-56 and the bank made a loss through month 63, so sections 6 and 7 had no profit tax to preview),
            // and GW1 Heavy Industry (its Blast Furnace, ordered at month 60, put the bank's month-61 profit at a loss). DQ1
            // released those two (2026-11-16): on 0.9.128 the bank makes a profit to be taxed on with both free. Freight stays:
            // released with them, the bank's profit and the minimum wage's two fixtures were not reached.
            g.getBusinessInvestment().holdSector(Sectors.FREIGHT);
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getGovernmentInvestor().spend(-2_000_000 * PriceLevel.FACTOR);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 200_000_000L);
            for (String[] w : ORDERS) {
                BuildingsTemplate t = LongPlaytest.template(g, w[0]);
                if (t != null) g.buildStack(t, Integer.parseInt(w[1]), true);
            }
            g.simulateMonths(60);
        });
        return g;
    }

    /** The fixture's orders (the houses 800 since PT1-M4: see city()). */
    static final String[][] ORDERS = {
            { "House", "800" }, { "Convenience Store", "12" }, { "Diner", "2" }, { "Construction Depot", "6" },
            { "Coal Power Plant", "2" }, { "Water Treatment Plant", "2" }, { "Industrial Bakery", "3" },
            { LongPlaytest.byId(HeavyIndustry.ARC_FURNACE), "2" }, { "Fabrication Shop", "2" }, { "Commercial Bank", "1" },
            { "Elementary School", "3" }, { "Walk-in Clinic", "3" }, { "Paved Road", "20" } };

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        Path root = TempDirs.create("policypreviewcheck");

        Game g = city(root);
        printCity(g);
        theCopy(g);
        atTheCitysOwn(g, "2");
        theBudget(root, g);
        theOtherReads(root, g);
        theMinimumWagePage(root, g);
        afterALoad(root, g);
        anEiPool(g);
        appliedIsTheModel(g);
        aDialAtZero(g);
        theWithdrawal(g);
        zoning(g);
        portDues();
        lendingRules(g);

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /**
     * An EI pool that stays, caused. WN3: on the world's band the fixture's city is job-rich, and the 125 on EI it opens month 61 with
     * (the month's separations) are hired again the month after, so by the sections that play a month (1, then 6 and 7 here) nobody is
     * on EI and the bill the dials are previewed on is nothing. Sections 6 and 7 are about the EI bill, so as OutsideCheck does it,
     * half of the largest employer's buildings close and a month passes: those out of work are on EI, and they stay (the posts are gone).
     */
    static void anEiPool(Game g) {
        /*
         * ...AND AGAIN WHILE THE CITY STILL HAS A POST FOR EVERYONE (IC1, 2026-11-01). An idle builder's laid-off crews are spare for
         * the staffing gate since IC1, so the planners order the buildings the gate used to refuse and the city this fixture plays has
         * 473 posts with no worker in them at month 62 (3,260 posts, 2,787 filled), not a lull's 366 out of work: the first closing (six depots, 300 posts) takes
         * workers who are hired into the vacancies the same month, and nobody is on EI after it. The next largest employer is closed the
         * same way, a month passing each time, until some are on EI (the second closing, a Fabrication Shop, leaves 240 on EI and the
         * pool grows with the third): it is the posts being gone that keeps them out. On main's rule the first closing does it
         * (766 out of work), so it is the only one.
         */
        /*
         * FS17: ...AND SIZED BY THE CITY'S OWN COUNTS. Half of one employer was closed a round, and the city's vacancies decided whether that put anyone on EI at
         * all (the fixture asserted it after the rounds, six at most). layOff() retires employers until the posts gone are more than twice the vacancies the
         * city has (its posts less the posts filled), so more workers are out of work than the vacancies left can hire, and plays the month; the rounds repeat
         * it only if a pool is still not there, and the fixture is asserted where the pool is read.
         */
        for (int round = 0; round < EI_POOL_ROUNDS; round++) {
            if (!layOff(g)) return;
            if (g.getUnemployment().onEi() > 0) return;
        }
    }

    /** The city's largest employer by its posts, or null when it has none. */
    static BuildingsTemplate largestEmployer(Game g) {
        BuildingsTemplate biggest = null;
        long biggestJobs = 0;
        for (BuildingsTemplate b : g.getBuildingManager().getTemplates()) {
            if (b.getSector() == null || b.getTotalJobs() <= 0) continue;
            long jobs = b.getTotalJobs() * g.getBuildingManager().getQuantity(b.getId());
            if (jobs > biggestJobs) { biggestJobs = jobs; biggest = b; }
        }
        return biggest;
    }

    /**
     * FS17: retires half of the largest employer, and of the next largest after it, until the posts retired are more than twice the city's vacancies (the posts
     * it has, PopulationManager.getJobs(), less the posts filled, getJobsFilled()), and plays a month: the workers laid off then outnumber the vacancies the
     * rest of the city has to hire them into. False when no employer is left to retire.
     */
    static boolean layOff(Game g) {
        PopulationManager pm = g.getPopulationManager();
        long posts = 0;
        for (long j : pm.getJobs()) posts += j;
        final long toRetire = 2 * Math.max(0, posts - pm.getJobsFilled()) + 1;
        final long[] retired = { 0 };
        quietly(() -> {
            while (retired[0] < toRetire) {
                BuildingsTemplate closing = largestEmployer(g);
                if (closing == null) break;
                long n = Math.max(1, g.getBuildingManager().getQuantity(closing.getId()) / 2);
                g.getBuildingManager().retire(closing, n);
                retired[0] += closing.getTotalJobs() * n;
            }
            if (retired[0] > 0) g.simulateMonths(1);
        });
        return retired[0] > 0;
    }

    /** The most employers anEiPool() closes before it gives up on a pool (IC1): the city with a post for everyone is closed into one in two or three. */
    static final int EI_POOL_ROUNDS = 6;

    /** The city as the previews read it, for the record. */
    static void printCity(Game g) {
        EconomyManager em = g.getEconomyManager();
        out.printf("%n      the city: month %d, %,d people; tax a month %s, balance %s; %,.0f seniors, %,.0f on EI; bank profit tax next month %s%n",
                g.getMonth(), g.getPopulationManager().getPopulation(),
                Formats.INSTANCE.amount(CityNeeds.taxRaised(g)),
                Formats.INSTANCE.amount(em.getNationalAccounts().getBalance()),
                em.getSeniors(), g.getUnemployment().onEi(),
                Formats.INSTANCE.amount(g.bankTaxUnder(em.getTaxPolicy())));
    }

    /* ============================ 1. THE COPY ============================ */

    static void theCopy(Game g) {
        out.println("\n--- 1. the copy is every dial, detached: it clamps as the city's does and records nothing ---");
        TaxPolicy live = g.getEconomyManager().getTaxPolicy();
        // Part the three income bases and set an offset of each kind, so the copy has something to carry.
        quietly(() -> {
            live.setSalesTaxRate(live.getSalesTaxRate() + .0125);
            live.setProfitOffset(Sectors.RETAIL, .02);
            live.setSalesOffset(Sectors.CONSTRUCTION, -.01);
            live.setPropertyOffset(Sectors.REAL_ESTATE, .002);
            live.setWageOffset(WageBand.values()[0], .01);
        });
        assertTrue("fixture: the three income bases have parted and an offset of every kind is set",
                live.incomeRatesSplit() && live.getProfitOffset(Sectors.RETAIL) != 0
                && live.getSalesOffset(Sectors.CONSTRUCTION) != 0 && live.getPropertyOffset(Sectors.REAL_ESTATE) != 0
                && live.getWageOffset(WageBand.values()[0]) != 0);

        TaxPolicy copy = live.copy();
        assertTrue("the copy's every dial is the city's: the policy array, slot for slot",
                Arrays.equals(copy.getPolicyState(), live.getPolicyState()));
        boolean offsets = true;
        for (Sector s : g.getSectors().all()) {
            offsets &= copy.getProfitOffset(s) == live.getProfitOffset(s) && copy.getSalesOffset(s) == live.getSalesOffset(s)
                    && copy.getPropertyOffset(s) == live.getPropertyOffset(s);
        }
        assertTrue("...every sector's three offsets", offsets);
        assertTrue("...and the wage a pension is struck on", copy.pensionPerSenior() == live.pensionPerSenior()
                && copy.pensionPerSeniorAt(.5) == live.pensionPerSeniorAt(.5));

        int decided = g.getDecisions().size();
        double[] before = live.getPolicyState();
        copy.setProfitTaxRate(5);
        copy.setPropertyTaxRate(-1);
        copy.setPensionReplacement(.9);
        copy.setProfitOffset(Sectors.RETAIL, -.9);
        copy.setTuitionScale(2);
        assertTrue("a profit rate past the stop is held at MAX_INCOME_TAX on the copy, as the city's setter holds it",
                copy.getProfitTaxRate() == TaxPolicy.MAX_INCOME_TAX);
        assertTrue("...a property rate under nothing at nothing, an offset at MAX_OFFSET",
                copy.getPropertyTaxRate() == 0 && copy.getProfitOffset(Sectors.RETAIL) == -TaxPolicy.MAX_OFFSET);
        assertTrue("moving the copy's dials moved none of the city's", Arrays.equals(before, live.getPolicyState())
                && live.getProfitOffset(Sectors.RETAIL) == .02);
        assertTrue("...and wrote nothing in the city's decision log (" + decided + " entries)",
                g.getDecisions().size() == decided);
        assertTrue("a pension at another rate is that rate of the same wage base, held to MAX_REPLACEMENT",
                near(live.pensionPerSeniorAt(.30), .30 * live.pensionPerSenior() / Math.max(1e-12, live.getPensionReplacement()))
                && live.pensionPerSeniorAt(2) == live.pensionPerSeniorAt(TaxPolicy.MAX_REPLACEMENT));

        // The parted city, played a month, so the books are struck at the dials section 2 reads them under.
        quietly(() -> g.simulateMonths(1));
    }

    /* ============================ 2. AT THE CITY'S OWN POLICY ============================ */

    static void atTheCitysOwn(Game g, String section) {
        out.println("\n--- " + section + ". at the city's own policy every line is the month's, and the budget moves by nothing ---");
        EconomyManager em = g.getEconomyManager();
        TaxPolicy live = em.getTaxPolicy();
        PolicyPreview.TaxTake take = PolicyPreview.taxTake(g, live);

        int paying = 0, selling = 0, refund = 0;
        boolean profit = true, sales = true, property = true;
        double moved = 0;
        int movedSectors = 0;
        for (Sector s : g.getSectors().all()) {
            SectorBooks.SectorMonth m = g.getSectorBooks().get(s);
            profit &= near(take.profit(s.key()), m.tax()) && near(take.profit(s.key()), s.getProfitTax());
            sales &= near(take.sales(s.key()), em.getSalesTaxLedger().getNet(s.key()));
            property &= near(take.property(s.key()), em.getPropertyTaxFor(s));
            double gap = Math.abs(take.property(s.key()) - em.getPropertyTaxCharged(s.key()));
            if (gap > CENT) { moved += gap; movedSectors++; }
            if (m.tax() > 0) paying++;
            if (em.getSalesTaxLedger().getTaxableSales(s.key()) > 0) selling++;
            if (em.getSalesTaxLedger().isInRefund(s.key())) refund++;
        }
        assertTrue("fixture: sectors paid profit tax (" + paying + ") and sold taxable goods (" + selling + "; " + refund
                + " in refund)", paying > 2 && selling > 2);
        assertTrue("each sector's profit tax is its booked tax - the SectorBooks month and its statement's", profit);
        assertTrue("...its sales tax its net remittance (a refund negative)", sales);
        assertTrue("...its property tax the month's own charge on its roll as it stands (getPropertyTaxFor()); "
                + movedSectors + " sector(s) moved " + Formats.INSTANCE.amount(moved) + " since the charge", property);
        double bands = 0;
        boolean banded = true;
        for (WageBand b : WageBand.values()) {
            bands += take.wage(b);
            banded &= near(take.wage(b), em.payrollIn(b) * live.effectiveWageRate(b));
        }
        assertTrue("each band's wage tax is its staffed payroll at its rate", banded);
        assertTrue("...and the bands sum to the month's wage tax", Math.abs(bands - em.getWageTax()) <= 1e-6 * Math.max(1, em.getWageTax()));
        assertTrue("the take's profit and sales lines sum to the sectors' and the bank's",
                near(take.profitTotal(), sum(take.profit()) + take.bank()) && near(take.salesTotal(), em.getSalesTax()));

        assertTrue("fixture: the wage bill carries a contribution and an EI premium",
                em.getWageBill() > 0 && em.getContributions() > 0 && em.getEiPremiums() > 0);
        assertTrue("the contribution at the city's rate off the wage bill is the month's", near(em.contributionsAt(live.getContributionRate()), em.getContributions()));
        assertTrue("...the EI premium", near(em.premiumAt(live.getEiPremiumRate()), em.getEiPremiums()));
        assertTrue("...and the health premium", near(em.premiumAt(live.getHealthPremiumRate()), em.getHealthPremiums()));
        assertTrue("fixture: the city pays pensions (" + String.format("%,.0f", em.getSeniors()) + " seniors)", em.getPensionsPaid() > 0);
        assertTrue("the pensions at the city's pension are the month's", near(em.pensionsPaidUnder(live), em.getPensionsPaid()));
        Unemployment u = g.getUnemployment();
        assertTrue("the EI bill at the city's benefit rate is the pool's (getBenefitsPaid())",
                near(u.benefitsAt(live.getEiBenefitRate()), u.getBenefitsPaid()));
        HouseholdBalance hb = g.getHouseholdBalance();
        assertTrue("fixture: a pensioner household has something to spend",
                hb.getDisposable(HouseholdAccounts.RETIRED) > 0);
        assertTrue("a pensioner household at the city's pension has what its ledger says (M11 at no move)",
                hb.disposableWithRowMoved(HouseholdAccounts.RETIRED, 0) == hb.getDisposable(HouseholdAccounts.RETIRED)
                && near(PolicyPreview.pensionerHasUnder(g, live), hb.getDisposable(HouseholdAccounts.RETIRED)));
        DebtManager dm = g.getDebtManager();
        CentralBank cb = g.getCentralBank();
        assertTrue("the compression at the share the central bank holds is the curve's own, at every term",
                dm.compressionAt(dm.centralBankShareOfTerm(), 360) == dm.compression(360)
                && dm.compressionAt(dm.centralBankShareOfTerm(), 60) == dm.compression(60));
        assertTrue("the ceiling at the dial's months is the ceiling", cb.ceilingAt(cb.getAdvancesCeilingMonths()) == cb.ceiling());
        LabourMarket lm = g.getLabourMarket();
        assertTrue("the floor at today's setting, in today's money, is cashMinimumWage()",
                lm.cashAt(lm.getMinimumWage()) == lm.cashMinimumWage());
        double share = g.getEducation().getTuitionSubsidy();
        assertTrue("the budget under a copy of the city's own policy moves by nothing",
                PolicyPreview.change(g, live, live.copy(), share, share) == 0);
        assertTrue("...and THE BUDGET's before is last month's balance",
                PolicyPreview.budget(g, live.copy(), share).before() == em.getNationalAccounts().getBalance());
    }

    static double sum(java.util.Map<String, Double> m) {
        double t = 0;
        for (double v : m.values()) t += v;
        return t;
    }

    /* ============================ 7. A DIAL AT ZERO ============================ */

    static void aDialAtZero(Game g) {
        out.println("\n--- 7. a dial at zero previews something: the contribution, the pension, the premium, the benefit (B9) ---");
        EconomyManager em = g.getEconomyManager();
        TaxPolicy live = em.getTaxPolicy();
        double contribution = live.getContributionRate(), pension = live.getPensionReplacement(),
                premium = live.getEiPremiumRate(), benefit = live.getEiBenefitRate();
        /*
         * ...WITH A POOL TO PAY NOTHING TO (HS2, 2026-11-20). Section 6's closings leave a pool, but on HS2's city (its adults
         * young, so more of them work and fewer retire: 6,643 people at month 61 against main's 5,718) the first closing puts 45
         * on EI, not main's 766, and the vacancies hire them back within the month: 0 on EI after this section's month, where
         * main kept 53. So the month at zero is played again after the next largest employer is closed, as section 6 closes them,
         * until the pool outlasts it; on main the first month does it, as before.
         */
        // FS17: the next employers are laid off by layOff() (sized by the city's own vacancies) where this closed half of the largest one.
        for (int round = 0; ; round++) {
            quietly(() -> {
                live.setContributionRate(0);
                live.setPensionReplacement(0);
                live.setEiPremiumRate(0);
                live.setEiBenefitRate(0);
                g.simulateMonths(1);
            });
            if (g.getUnemployment().onEi() > 0 || round >= EI_POOL_ROUNDS || !layOff(g)) break;
        }
        Unemployment u = g.getUnemployment();
        assertTrue("fixture: the four dials at zero, and the month collected and paid nothing on them ("
                + String.format("%,.0f", u.onEi()) + " claimants)",
                em.getContributions() == 0 && em.getEiPremiums() == 0 && em.getPensionsPaid() == 0
                && u.getBenefitsPaid() == 0 && u.onEi() > 0 && em.getSeniors() > 0);
        TaxPolicy back = live.copy();
        back.setContributionRate(contribution);
        back.setPensionReplacement(pension);
        back.setEiPremiumRate(premium);
        back.setEiBenefitRate(benefit);
        assertTrue("the contribution put back previews the wage bill at its rate",
                em.contributionsAt(back.getContributionRate()) > 0
                && near(em.contributionsAt(back.getContributionRate()), SocialSecurity.contributionsOn(em.getWageBill(), contribution)));
        assertTrue("...the pension put back, today's seniors at it",
                em.pensionsPaidUnder(back) > 0 && near(em.pensionsPaidUnder(back), em.getSeniors() * back.pensionPerSenior()));
        assertTrue("...the EI premium put back", em.premiumAt(back.getEiPremiumRate()) > 0);
        assertTrue("...and the benefit put back, the pool at it", u.benefitsAt(back.getEiBenefitRate()) > 0);
        assertTrue("...and a pensioner household would have more than it has", PolicyPreview.pensionerHasUnder(g, back)
                > g.getHouseholdBalance().getDisposable(HouseholdAccounts.RETIRED));
        quietly(() -> {
            live.setContributionRate(contribution);
            live.setPensionReplacement(pension);
            live.setEiPremiumRate(premium);
            live.setEiBenefitRate(benefit);
        });
    }

    /* ============================ 6. APPLIED, THE PREVIEW IS THE MODEL ============================ */

    /** FS17: the profit the bank is given to be taxed on in section 6 (D$ thousands, founding money): the month just closed's, as Bank.chargeTax() reads it at the top of the next. */
    static final double BANK_PROFIT = 10_000;

    static void appliedIsTheModel(Game g) {
        out.println("\n--- 6. applied, the preview is the model: the same dials, the same take, and a month on the bills it struck ---");
        EconomyManager em = g.getEconomyManager();
        TaxPolicy live = em.getTaxPolicy();
        TaxPolicy copy = live.copy();
        copy.setWageTaxRate(live.getWageTaxRate() + .01);
        copy.setPropertyTaxRate(live.getPropertyTaxRate() + .001);
        copy.setProfitTaxRate(live.getProfitTaxRate() + .01);
        copy.setProfitOffset(Sectors.RETAIL, live.getProfitOffset(Sectors.RETAIL) + .0025);
        copy.setContributionRate(live.getContributionRate() + .01);
        copy.setPensionReplacement(live.getPensionReplacement() + .05);
        copy.setEiPremiumRate(live.getEiPremiumRate() + .005);
        copy.setHealthPremiumRate(live.getHealthPremiumRate() + .01);
        copy.setEiBenefitRate(live.getEiBenefitRate() + .05);

        // FS17: the bank's profit and the EI pool were read as the months before left them (an Observation each, the month's laws behind them skipped when
        // there was none). The profit the bank is taxed on at the top of the month is the month just closed's, and it is given by hand (Bank.setProfitLastMonth(),
        // what the load path puts back); the pool is anEiPool()'s, sized by the city's own vacancies, and asserted here.
        g.getBank().setProfitLastMonth(BANK_PROFIT);
        PolicyPreview.TaxTake preview = PolicyPreview.taxTake(g, copy);
        double eiBill = g.getUnemployment().benefitsAt(copy.getEiBenefitRate());
        double bankTax = g.bankTaxUnder(copy);
        assertTrue("fixture: the bank made a profit to be taxed on", bankTax > 0);
        assertTrue("fixture: the EI pool has claimants", eiBill > 0);

        int decided = g.getDecisions().size();
        quietly(() -> {
            live.setWageTaxRate(copy.getWageTaxRate());
            live.setPropertyTaxRate(copy.getPropertyTaxRate());
            live.setProfitTaxRate(copy.getProfitTaxRate());
            live.setProfitOffset(Sectors.RETAIL, copy.getProfitOffset(Sectors.RETAIL));
            live.setContributionRate(copy.getContributionRate());
            live.setPensionReplacement(copy.getPensionReplacement());
            live.setEiPremiumRate(copy.getEiPremiumRate());
            live.setHealthPremiumRate(copy.getHealthPremiumRate());
            live.setEiBenefitRate(copy.getEiBenefitRate());
        });
        assertTrue("the same dials set on the city read as the copy did, slot for slot",
                Arrays.equals(live.getPolicyState(), copy.getPolicyState())
                && live.getProfitOffset(Sectors.RETAIL) == copy.getProfitOffset(Sectors.RETAIL));
        assertTrue("...and the city's setters wrote the decisions the copy's did not (" + (g.getDecisions().size() - decided) + ")",
                g.getDecisions().size() > decided);
        PolicyPreview.TaxTake after = PolicyPreview.taxTake(g, live);
        assertTrue("the take struck on the copy is the take struck on the city after, on the same books, to the cent",
                near(preview.total(), after.total()) && near(preview.wageTotal(), after.wageTotal())
                && near(preview.propertyTotal(), after.propertyTotal()) && near(preview.profitTotal(), after.profitTotal()));

        quietly(() -> g.simulateMonths(1));
        assertTrue("a month on, the EI bill the treasury paid at the top of it is the one benefitsAt() previewed (B11)",
                near(em.getEiBenefits(), eiBill));
        assertTrue("...and the bank's profit tax charged there is the one bankTaxUnder() previewed, at retail's new rate (B5)",
                near(em.getBankTax(), bankTax));
        assertTrue("...and each payroll line is struck on the month's own bill at the new dials: the contribution",
                near(em.contributionsAt(live.getContributionRate()), em.getContributions()));
        assertTrue("...the two premiums", near(em.premiumAt(live.getEiPremiumRate()), em.getEiPremiums())
                && near(em.premiumAt(live.getHealthPremiumRate()), em.getHealthPremiums()));
        assertTrue("...and the pensions", near(em.pensionsPaidUnder(live), em.getPensionsPaid()));
        atTheCitysOwn(g, "6b");
    }

    /* ============================ 3. THE BUDGET ============================ */

    /** FS17: the fuel duty the budget twin's city charges, a dial set by hand (a tenth of the 21.5 cents the section stages over it), so the month's duty is a line with something in it. */
    static final double BUDGET_FUEL_DUTY = .0000215 * PriceLevel.FACTOR;

    /** Each scenario owns a private namespace: 0 bootstraps it, and 10 is its tested public checkpoint. */
    static final int TWIN_SLOT = 10;

    static GameFiles twinFiles(Path root, String scenario) {
        return new GameFiles(root.resolve("preview-" + scenario), root.resolve("preview-" + scenario + "-no-legacy"));
    }

    /** Seed only: the scenario's tested save and reload below still use the public Game operations. */
    static Game seedTwin(Path root, Game city, String scenario) {
        GameFiles files = twinFiles(root, scenario);
        GameFiles.Result[] seeded = {null};
        quietly(() -> {
            city.awaitSaves();
            SaveWriter.Job snapshot = city.prepareSaveForChecks(0, "policypreviewcheck-" + scenario + "-seed");
            seeded[0] = new SaveWriter.Job(files, 0, snapshot.data(), snapshot.history(), snapshot.map()).write();
        });
        assertTrue("fixture: " + scenario + " has a whole private native seed", seeded[0] != null && seeded[0].whole());
        Game source = new Game(files);
        quietly(() -> source.loadGameSave(0));
        assertTrue("fixture: " + scenario + " seed loads through the game", source.getLoadFailure() == null);
        return source;
    }

    static void saveTwin(Game source, String scenario) {
        GameFiles.Result[] saved = {null};
        quietly(() -> { source.awaitSaves(); saved[0] = source.saveGame(TWIN_SLOT, "policypreviewcheck-" + scenario); });
        assertTrue("fixture: " + scenario + " saves through the game as a whole native bundle", saved[0] != null && saved[0].whole());
    }

    /**
     * FS17: a twin of the played city whose every policy line has its base set by hand and is struck by a month at it: the dials put back to the
     * model's defaults (TaxPolicy.reset(), as city() does) and the fuel duty, which the default leaves at nothing, set to BUDGET_FUEL_DUTY. The
     * section read the played city's own bases (the sections before it had moved them: 1 parts the three income bases) and a duty at nothing.
     */
    static Game budgetTwin(Path root, Game city) {
        Game source = seedTwin(root, city, "budget");
        saveTwin(source, "budget");
        Game twin = new Game(source.getGameFiles());
        quietly(() -> twin.loadGameSave(TWIN_SLOT));
        assertTrue("fixture: budget checkpoint loads through the game", twin.getLoadFailure() == null);
        quietly(() -> {
            TaxPolicy policy = twin.getEconomyManager().getTaxPolicy();
            policy.reset();
            policy.setFuelDuty(BUDGET_FUEL_DUTY);
            twin.simulateMonths(1);
        });
        return twin;
    }

    static void theBudget(Path root, Game city) {
        out.println("\n--- 3. the budget is last month's balance plus each line's move ---");
        // FS17: this read the played city's own books at whatever dials the sections before it left (and a fuel duty at nothing); it reads a twin now,
        // its dials put to the defaults and the duty set by hand, a month played at them so every line is struck at its base. What the month's flows
        // hold (the seniors, the clinics' patients, the litres at the pump) stays the played month's: nothing in the model sets those by hand.
        Game g = budgetTwin(root, city);
        TaxPolicy base = g.getEconomyManager().getTaxPolicy();
        assertTrue("fixture: every policy line's base is set by hand: the defaults put back, and a fuel duty charged",
                base.getFuelDuty() == BUDGET_FUEL_DUTY && !base.incomeRatesSplit() && base.getPropertyTaxRate() == TaxPolicy.DEFAULT_PROPERTY_TAX
                && base.getIncomeTaxRate() == TaxPolicy.DEFAULT_INCOME_TAX
                && base.getEiPremiumRate() == Unemployment.DEFAULT_PREMIUM_RATE && base.getEiBenefitRate() == Unemployment.DEFAULT_BENEFIT_RATE);
        EconomyManager em = g.getEconomyManager();
        TaxPolicy live = em.getTaxPolicy();
        double share = g.getEducation().getTuitionSubsidy();

        TaxPolicy taxes = live.copy();
        taxes.setIncomeTaxRate(live.getIncomeTaxRate() + .01);
        taxes.setPropertyTaxRate(live.getPropertyTaxRate() + .001);
        double takeMove = PolicyPreview.taxTake(g, taxes).total() - PolicyPreview.taxTake(g, live).total();
        assertTrue("fixture: every tax a point up moves the take (" + Formats.INSTANCE.amount(takeMove) + ")", takeMove > 0);
        assertTrue("a tax-only set moves the budget by the take's move, exactly",
                PolicyPreview.change(g, live, taxes, share, share) == takeMove);
        PolicyPreview.Budget b = PolicyPreview.budget(g, taxes, share);
        assertTrue("...and THE BUDGET after is the balance plus it", b.after() == em.getNationalAccounts().getBalance() + takeMove);

        TaxPolicy pension = live.copy();
        pension.setPensionReplacement(live.getPensionReplacement() + .05);
        double paid = em.pensionsPaidUnder(pension) - em.getPensionsPaid();
        assertTrue("a pension five points up moves it down by the pensions' move (" + Formats.INSTANCE.amount(paid) + ")",
                paid > 0 && near(PolicyPreview.change(g, live, pension, share, share), -paid));

        TaxPolicy fee = live.copy();
        fee.setHealthFeeScale(live.getHealthFeeScale() + 1);
        assertTrue("fixture: the clinics bill treatment (" + Formats.INSTANCE.amount(g.getHealthcare().treatmentFeesAtOne())
                + " a month at the founding fee)", g.getHealthcare().treatmentFeesAtOne() > 0);
        assertTrue("the clinic's fee a founding fee up moves it by the fees at one, at full service on both sides (B13)",
                near(PolicyPreview.change(g, live, fee, share, share), g.getHealthcare().treatmentFeesAtOne()));

        TaxPolicy premium = live.copy();
        premium.setEiPremiumRate(live.getEiPremiumRate() + .005);
        assertTrue("an EI premium half a point up moves it by half a point of the wage bill",
                near(PolicyPreview.change(g, live, premium, share, share), em.getWageBill() * .005));
        assertTrue("the city's share of tuition moved alone moves it by the tuition the city would waive",
                near(PolicyPreview.change(g, live, live.copy(), share, Math.min(1, share + .1)),
                        -(PolicyPreview.tuitionWaived(g, live, Math.min(1, share + .1)) - PolicyPreview.tuitionWaived(g, live, share))));
        // (The food vouchers' line, 0.7.45's B19, is GroceryCheck's: this
        // Wealthy city has nobody a voucher would go to, so it cannot cause it.)

        // THE FUEL DUTY (0.7.103, batch P4; Jerus's A7): the month's litres at the pump at the duty as charged.
        double litres = PolicyPreview.fuelLitres(g);
        assertTrue("fixture: the drivers bought petrol at the pump last month (" + Formats.INSTANCE.count(litres) + " L)", litres > 0);
        TaxPolicy duty = live.copy();
        duty.setFuelDuty(.000215 * PriceLevel.FACTOR);
        assertTrue("at the city's own dial the duty previewed is the month's, to the bit (the duty set by hand)",
                PolicyPreview.fuelDutyAt(g, live) == em.getFuelDuty());
        double moved = PolicyPreview.change(g, live, duty, share, share), byHand = litres * duty.chargedFuelDuty() - PolicyPreview.fuelDutyAt(g, live);
        System.out.printf("   moved %.6f, by hand %.6f; at the duty %.9f against %.9f%n", moved, byHand, PolicyPreview.fuelDutyAt(g, duty),
                litres * .000215 * PriceLevel.FACTOR * live.getExpectedLevel());
        assertTrue("a duty of 21.5 cents a litre moves the budget by the litres at it as charged, the expected price level in it",
                near(moved, byHand) && PolicyPreview.fuelDutyAt(g, duty) == litres * duty.chargedFuelDuty()
                        && duty.chargedFuelDuty() == .000215 * PriceLevel.FACTOR * live.getExpectedLevel());
        assertTrue("...and a litre at the pump by exactly the duty",
                near(PolicyPreview.pumpPriceAt(g, duty) - PolicyPreview.pumpPriceAt(g, live),
                        duty.chargedFuelDuty() - live.chargedFuelDuty()));
    }

    /* ============================ 4. THE OTHER READS ============================ */

    /** FS17: the deposits the bank is given by hand where a section needs depositors, each book's share (D$ thousands, founding money). */
    static final double HAND_DEPOSITS = 1_000;

    static void theOtherReads(Path root, Game g) {
        out.println("\n--- 4. the savers' rate, the compression, the ceiling, the floor ---");
        Bank bank = g.getBank();
        DebtManager dm = g.getDebtManager();
        double policy = dm.getPolicyRate();
        double low = bank.depositRateAt(0), here = bank.depositRateAt(policy), high = bank.depositRateAt(policy + .05);
        // FS17: the bank and its depositors were read as the played city left them (an Observation). The Commercial Bank the fixture orders is a branch
        // (a fixture assertion) and the deposits are put in its book by hand, the played book put back after the law that reads them.
        double householdWas = bank.getHouseholdDeposits(), sectorWas = bank.getSectorDeposits();
        bank.restoreDeposits(HAND_DEPOSITS, HAND_DEPOSITS);
        assertTrue("fixture: the city has a bank with depositors", bank.getBranches() > 0 && bank.getDeposits() > 0);
        assertTrue("the savers' rate the bank would choose rises with the dial", low <= here && here <= high && low < high);
        bank.restoreDeposits(householdWas, sectorWas);
        double target = Math.min(policy + .05 + CentralBank.WINDOW_PENALTY, bank.depositShare() * (policy + .05));
        assertTrue("...a step of the way from what it pays toward what its funding asks, never past it",
                high >= Math.min(bank.depositRate(), target) - 1e-12 && high <= Math.max(bank.depositRate(), target) + 1e-12);
        double expected = g.getExpectations().getExpectedInflation();
        assertTrue("at the dial in force the preview's real rate subtracts what savers expect, as the month does",
                PolicyPreview.realDepositRateAt(g, policy) == here - expected
                && Math.abs((PolicyPreview.realDepositRateAt(g, policy) - g.realDepositRate()) - (here - bank.depositRate())) <= 1e-12);

        CentralBank cb = g.getCentralBank();
        // FS17: a month's treasury revenue is filed by hand (CentralBank.noteRevenue(), what the month's books do), the treasury's own where it has one.
        cb.noteRevenue(Math.max(1, g.getEconomyManager().getNationalAccounts().getTotalRevenue()));
        assertTrue("fixture: the central bank has a trailing revenue to cap the advances on", cb.trailingRevenue() > 0);
        assertTrue("the ceiling at twelve months is twelve months of it",
                near(cb.ceilingAt(12), 12 * cb.trailingRevenue()));
        assertTrue("...held to MAX_ADVANCES_CEILING, and nothing under none",
                cb.ceilingAt(1e6) == cb.ceilingAt(CentralBank.MAX_ADVANCES_CEILING) && cb.ceilingAt(-3) == 0);
        assertTrue("the compression holding nothing is nothing; at FULL_COMPRESSION_SHARE and past it, the whole premium at QE_COMPRESSION",
                dm.compressionAt(0, 360) == 0
                && dm.compressionAt(CentralBank.FULL_COMPRESSION_SHARE, 360) == DebtManager.termPremium(360) * CentralBank.QE_COMPRESSION
                && dm.compressionAt(1, 360) == dm.compressionAt(CentralBank.FULL_COMPRESSION_SHARE, 360));

        LabourMarket lm = g.getLabourMarket();
        double floor = lm.getMinimumWage();
        assertTrue("the floor in founding money comes back from its cash figure", Math.abs(lm.floorForCash(lm.cashAt(floor * 1.3)) - floor * 1.3) <= 1e-12);
        theFloorsMove(root, g);
    }

    /** FS17: the posts every job has on the hand-made ladder (the city's workforce is thousands, so every post is filled), and the one job the ladder gives none. */
    static final long LADDER_POSTS = 100;
    static final JobType LADDER_NO_POSTS = JobType.UNIV_POLICY;

    /**
     * FS17: a twin of the played city (saved to a slot of the scratch folder and loaded) whose wage ladder is made by hand, so the sections that read
     * the floor against the ladder cause what they read: every job has LADDER_POSTS posts but LADDER_NO_POSTS, none (PopulationManager.updateJobs()), the
     * skilled workers are as many as the skilled posts (inferBandShareFromJobs(): the rest of the workforce is unskilled), every band's posts stand at par
     * with its supply (LabourMarket.advanceMonth(): each multiple is 1, so each job's target is its base on the ladder) and the wages are put on those
     * bases, the floor is the default share of the going rate with no tie and no nudge, and the population manager takes the wages in. What the played
     * city's labour market had become (its bands' tightness, which jobs it had posts in) is no longer read.
     */
    static Game laddered(Path root, Game city, String scenario) {
        Game source = seedTwin(root, city, scenario);
        saveTwin(source, scenario);
        Game twin = new Game(source.getGameFiles());
        quietly(() -> twin.loadGameSave(TWIN_SLOT));
        assertTrue("fixture: " + scenario + " checkpoint loads through the game", twin.getLoadFailure() == null);
        PopulationManager pm = twin.getPopulationManager();
        LabourMarket lm = twin.getLabourMarket();
        long[] posts = new long[JobType.values().length];
        Arrays.fill(posts, LADDER_POSTS);
        posts[LADDER_NO_POSTS.ordinal()] = 0;
        quietly(() -> {
            pm.updateJobs(posts);
            pm.inferBandShareFromJobs();
            lm.setMinimumWage(lm.getGoingRate() * LabourMarket.DEFAULT_FLOOR_SHARE);
            lm.setMinimumWageAdjustment(0);
            lm.setFloorTie(LabourMarket.FloorTie.PRICES, LabourMarket.DEFAULT_TIE_SHARE);
        });
        ladderMonth(twin);
        lm.resetToBase();
        pm.takeWagesFrom(lm);
        pm.UpdateTotalWagePerType();
        return twin;
    }

    /** FS17: the labour market's own month on the ladder's figures, every band's posts at par with its supply: the wages walk to their bases and none stays under the floor in force. */
    static void ladderMonth(Game twin) {
        double[] byBand = twin.getPopulationManager().postsByBand();
        twin.getLabourMarket().advanceMonth(byBand, byBand);
        twin.getPopulationManager().takeWagesFrom(twin.getLabourMarket());
        twin.getPopulationManager().UpdateTotalWagePerType();
    }

    /**
     * THE FLOOR LIFTS ONLY THE WAGES UNDER IT (WG1; it moved every wage by its own ratio until then): a job's target at a floor is its own, or the floor in
     * today's money where that is more (LabourMarket.targetWageAt() has the floor only in its max(), and targetWageAt(job, 0) is the ladder's own). So a
     * floor raised past the lowest rungs and under college's moves the posts filled in those rungs alone, one under every target moves nobody and the
     * wage bill not at all, the city's own payroll moves job by job through the three sums the month makes, and the floor takes home what a full-time job
     * at it takes home.
     *
     * FS17: this read the played city's labour market (an Observation each for the rungs, their workers, the floors against the targets and the staff's
     * pay, skipping the laws behind them when the city's bands had moved); it reads laddered()'s twin now, the ladder made by hand, and the laws are hard.
     */
    static void theFloorsMove(Path root, Game city) {
        Game g = laddered(root, city, "floors");
        LabourMarket lm = g.getLabourMarket();
        PopulationManager pm = g.getPopulationManager();
        double floor = lm.getMinimumWage();
        JobType[] jobTypes = JobType.values();
        long[] posts = pm.getJobs();
        double[] fill = pm.getJobFillRate();
        double[] own = new double[jobTypes.length], inForce = new double[jobTypes.length];
        double dearest = 0, cheapestCollege = Double.MAX_VALUE;
        for (JobType job : jobTypes) {
            int i = job.ordinal();
            own[i] = lm.targetWageAt(job, 0);
            inForce[i] = lm.targetWageAt(job, floor);
            dearest = Math.max(dearest, own[i]);
            if (WageBand.of(job) == WageBand.COLLEGE || WageBand.of(job) == WageBand.UNIVERSITY) cheapestCollege = Math.min(cheapestCollege, own[i]);
        }
        boolean targets = true;
        for (JobType job : jobTypes) {
            int i = job.ordinal();
            double staged = lm.cashAt(floor * 1.1);
            targets &= Math.abs(lm.targetWageAt(job, floor * 1.1) - Math.max(own[i], staged)) <= 1e-9
                    && lm.targetWageAt(job, floor * 1.1) >= staged - 1e-12 && inForce[i] >= lm.cashMinimumWage() - 1e-12;
        }
        assertTrue("every job's target is its own or the floor in today's money, whichever is more - the floor is in the max and nowhere else - and none is under the floor", targets);

        // (a) a floor raised past the unskilled and diploma wages and under college's
        double lowRungs = Math.max(own[JobType.NO_DIPLOMA.ordinal()], own[JobType.DIPLOMA.ordinal()]);
        double stagedA = lm.floorForCash((lowRungs + cheapestCollege) / 2);
        out.println("   the ladder's own wages: unskilled " + own[JobType.NO_DIPLOMA.ordinal()] + ", diploma " + own[JobType.DIPLOMA.ordinal()] + ", the cheapest college and up "
                + cheapestCollege + "; the floor in force " + lm.cashMinimumWage() + ", staged " + lm.cashAt(stagedA));
        assertTrue("fixture: the lowest rungs sit under college and up on the ladder, and the staged floor is past the floor in force",
                lowRungs < cheapestCollege && lm.cashAt(stagedA) > lm.cashMinimumWage());
        PolicyPreview.FloorMove move = PolicyPreview.floorMoveAt(g, stagedA);
        double expectedWorkers = 0, payNow = 0, payThen = 0, billNow = 0, billThen = 0;
        boolean collegeStill = true;
        for (JobType job : jobTypes) {
            int i = job.ordinal();
            double filled = posts[i] * fill[i], then = Math.max(own[i], lm.cashAt(stagedA));
            billNow += filled * inForce[i];
            billThen += filled * then;
            if (own[i] < lm.cashAt(stagedA)) {
                expectedWorkers += filled;
                payNow += filled * inForce[i];
                payThen += filled * then;
            } else {
                collegeStill &= lm.targetWageAt(job, stagedA) == inForce[i];
            }
        }
        assertTrue("the staged floor leaves the higher targets unchanged", collegeStill);
        assertTrue("fixture: there are people in the lowest rungs", expectedWorkers > 0);
        assertTrue("the floor moves the posts filled in the jobs whose wage is under it (" + move.workers() + " of them), and no one in college and up",
                Math.abs(move.workers() - expectedWorkers) <= 1e-9 * expectedWorkers);
        assertTrue("...their pay a month at the floor in force and at the staged one are the hand sums, and it rises",
                Math.abs(move.payNow() - payNow) <= 1e-9 * payNow && Math.abs(move.payThen() - payThen) <= 1e-9 * payThen && move.payThen() > move.payNow());
        assertTrue("...and the city's whole wage bill moves by the same money, no one else's pay moving: billThen - billNow = payThen - payNow",
                Math.abs(move.billNow() - billNow) <= 1e-9 * billNow && Math.abs(move.billThen() - billThen) <= 1e-9 * billThen
                && Math.abs((move.billThen() - move.billNow()) - (move.payThen() - move.payNow())) <= 1e-9 * move.billNow()
                && Math.abs(PolicyPreview.wageBillMoveAt(g, stagedA) - billThen / billNow) <= 1e-12);
        PolicyPreview.FloorMove everyone = PolicyPreview.floorMoveAt(g, lm.floorForCash(1.2 * dearest));
        assertTrue("a floor past the dearest job moves every post filled, as PopulationManager.getJobsFilled() counts them",
                Math.abs(everyone.workers() - pm.getJobsFilled()) <= .5 && Math.abs(everyone.payThen() - everyone.billThen()) <= 1e-9 * everyone.billThen());

        // (b) a floor moved under every target: the floor in force binds no job, so none is moved by a floor that stays under them all
        double cheapest = Double.MAX_VALUE;
        for (JobType job : jobTypes) if (posts[job.ordinal()] > 0) cheapest = Math.min(cheapest, own[job.ordinal()]);
        double stagedB = floor * .9;
        assertTrue("fixture: the floor in force and the one staged under it are both under every target of a job with posts (the cheapest is " + cheapest + ", the floor " + lm.cashMinimumWage() + ")",
                lm.cashMinimumWage() < cheapest && lm.cashAt(stagedB) < lm.cashMinimumWage());
        PolicyPreview.FloorMove none = PolicyPreview.floorMoveAt(g, stagedB);
        assertTrue("a floor moved under every target moves no one, and the wage bill not at all",
                none.workers() == 0 && none.payNow() == none.payThen() && none.billNow() == none.billThen() && PolicyPreview.wageBillMoveAt(g, stagedB) == 1);

        // (c) the city's own payroll, job by job
        assertTrue("the city's own payroll at the floor in force is the payroll the city pays", PolicyPreview.cityPayrollAt(g, floor) == PolicyPreview.cityPayroll(g));
        assertTrue("...and a floor that reaches none of the staff's jobs moves it by nothing", PolicyPreview.cityPayrollAt(g, stagedB) == PolicyPreview.cityPayroll(g));
        double raised = lm.floorForCash(1.2 * dearest);
        double[] now = new double[jobTypes.length], then = new double[jobTypes.length];
        for (JobType job : jobTypes) {
            now[job.ordinal()] = lm.targetWageAt(job, floor);
            then[job.ordinal()] = lm.targetWageAt(job, raised);
        }
        BuildingManager bm = g.getBuildingManager();
        double staffMove = 0, teachers = bm.getCategoryPayroll(BuildingType.EDUCATION, then, fill) - bm.getCategoryPayroll(BuildingType.EDUCATION, now, fill),
                nurses = bm.getCategoryPayroll(BuildingType.HEALTHCARE, then, fill) - bm.getCategoryPayroll(BuildingType.HEALTHCARE, now, fill);
        double[] researchFill = g.getResearchFill() != null ? g.getResearchFill() : fill;
        for (ResearchCatalog.Field f : ResearchCatalog.Field.values()) {
            int held = g.getResearch().posts(f);
            if (held > 0) staffMove += Research.payroll(f, held, then, researchFill) - Research.payroll(f, held, now, researchFill);
        }
        staffMove += teachers + nurses;
        assertTrue("fixture: a floor past the dearest job lifts the teachers' and the nurses' pay (by " + teachers + " and " + nurses + ")",
                teachers > 0 && nurses > 0);
        assertTrue("...and the city's own payroll rises by those staff's posts filled times their move, the hand sum through getCategoryPayroll at the two target arrays",
                Math.abs(PolicyPreview.cityPayrollAt(g, raised) - (PolicyPreview.cityPayroll(g) + staffMove)) <= 1e-9 * (PolicyPreview.cityPayroll(g) + staffMove)
                && PolicyPreview.cityPayrollAt(g, raised) > PolicyPreview.cityPayroll(g));

        // (d) what the floor takes home against what living alone costs
        HouseholdAccounts hh = g.getHouseholds();
        double alone = hh.rentPerHousehold() + hh.shoppingPerHead() + hh.feesPerHead();
        double takeHome = lm.cashMinimumWage() * (1 - g.getEconomyManager().getTaxPolicy().payslipShare(WageBand.NONE));
        assertTrue("fixture: living alone costs something in this city (" + alone + ") and the payslip takes a share of the floor",
                alone > 0 && takeHome < lm.cashMinimumWage() && takeHome > 0);
        assertTrue("the floor's job cover is what a full-time job at it takes home over what living alone costs (" + PolicyPreview.floorJobCover(g) + ")",
                hh.costOfLivingAlone() == alone && Math.abs(PolicyPreview.floorJobCover(g) - takeHome / alone) <= 1e-12);
    }

    /* ============================ 11. THE MINIMUM-WAGE PAGE (WS1) ============================ */

    /** Equal to a part in a billion, or to a billionth outright: the shares and sums of a played city. */
    static boolean same(double a, double b) {
        return Math.abs(a - b) <= 1e-9 * Math.max(1, Math.max(Math.abs(a), Math.abs(b)));
    }

    /** The posts filled in the jobs that pass `which`, as PopulationManager.getJobsFilled() counts them (posts x fill rate, unrounded): the hand sum. */
    static double filledWhere(Game g, java.util.function.Predicate<JobType> which) {
        long[] posts = g.getPopulationManager().getJobs();
        double[] fill = g.getPopulationManager().getJobFillRate();
        double sum = 0;
        for (JobType job : JobType.values()) {
            if (job.ordinal() < posts.length && which.test(job)) sum += posts[job.ordinal()] * fill[job.ordinal()];
        }
        return sum;
    }

    /**
     * THE MINIMUM-WAGE PAGE'S FIGURES (WS1): FloorView is what the page draws and the screen recomputes nothing, so every figure is held to a hand
     * sum of the model's own getters in the played city, and each state the page's words name is caused: the default floor paying nobody, a floor
     * staged 20% over the going rate (lifting workers, leaving every job over it alone) and the same floor applied for a month in a twin loaded from
     * a save, a job with no posts, the joined market (the unskilled taken out of the supply, so their posts are filled by diploma holders), a city
     * where nobody is employed, and the world's nations.
     */
    static void theMinimumWagePage(Path root, Game city) {
        // FS17: this read the played city's labour market, its jobs with and without posts and the unskilled band's market (an Observation each, the laws
        // behind them skipped when the city had moved); it reads laddered()'s twin, the ladder made by hand: LADDER_POSTS posts in every job but one, the
        // unskilled in their own market, the floor staged 20% over the going rate lifting the jobs under it and leaving those over it, and the floor applied
        // paid by the labour market's own month (ladderMonth()) to the workers in the jobs under it. Each premise is a fixture assertion.
        Game g = laddered(root, city, "wages");
        out.println("\n--- the minimum-wage page (WS1) ---");
        LabourMarket lm = g.getLabourMarket();
        PopulationManager pm = g.getPopulationManager();
        HouseholdAccounts hh = g.getHouseholds();
        JobType[] jobTypes = JobType.values();
        WageBand lowest = WageBand.values()[0];
        java.util.function.DoubleFunction<String> money = x -> String.format("<%.4f>", x);   // the screen's money writer, stood in for: the model writes no "$" of its own

        // ---- the default floor, nothing staged ----
        assertTrue("fixture: the floor in force is the default share of the going rate, and no tie or nudge has moved it",
                same(lm.getMinimumWage() / lm.getGoingRate(), LabourMarket.DEFAULT_FLOOR_SHARE) && lm.getFloorTie() == LabourMarket.FloorTie.PRICES
                && lm.getMinimumWageAdjustment() == 0);
        FloorView v = FloorView.of(g, lm.getMinimumWage());
        assertTrue("against the going rate: the going rate, the floor, the staged floor and the unskilled wage are the market's own, in today's money",
                v.goingRate() == lm.cashGoingRate() && v.floor() == lm.cashMinimumWage() && v.staged() == lm.cashAt(lm.getMinimumWage())
                && v.unskilledWage() == lm.getWage(JobType.NO_DIPLOMA) && v.stagedFloor() == lm.getMinimumWage());
        assertTrue("...and each over the going rate (the default floor is " + LabourMarket.DEFAULT_FLOOR_SHARE + " of it)",
                same(v.floorOverGoing(), v.floor() / v.goingRate()) && same(v.floorOverGoing(), LabourMarket.DEFAULT_FLOOR_SHARE)
                && same(v.stagedOverGoing(), v.staged() / v.goingRate()) && same(v.unskilledOverGoing(), v.unskilledWage() / v.goingRate()));
        assertTrue("the zones' edges are the market's: under MIN_MULTIPLE the floor never binds, over 1.0 it always does, and the gauge reaches 1.5",
                FloorView.NEVER_UNDER == LabourMarket.MIN_MULTIPLE && FloorView.ALWAYS_OVER == 1.0 && FloorView.GAUGE_TOP == 1.5
                && FloorView.zoneOf(LabourMarket.MIN_MULTIPLE - .01) == FloorView.Zone.NEVER && FloorView.zoneOf(LabourMarket.MIN_MULTIPLE + .01) == FloorView.Zone.GLUT
                && FloorView.zoneOf(1.0) == FloorView.Zone.GLUT && FloorView.zoneOf(1.01) == FloorView.Zone.ALWAYS && FloorView.zoneOf(Double.NaN) == null);
        assertTrue("the default floor is in the glut zone, and so is the floor staged at it", v.floorZone() == FloorView.Zone.GLUT && v.stagedZone() == FloorView.Zone.GLUT);

        // The zones are true of the market: the unskilled wage in a glut of hands and at par, against the market alone (the law shut), for a floor in each zone.
        double[] glutPosts = new double[WageBand.values().length], glutHands = new double[glutPosts.length], atPar = new double[glutPosts.length];
        Arrays.fill(glutPosts, 1);
        Arrays.fill(glutHands, 1000);
        Arrays.fill(atPar, 1000);
        boolean neverBinds = true, alwaysBinds = true, glutBinds = false, glutNotAtPar = false;
        for (boolean inGlut : new boolean[] { true, false }) {
            double[] marketPosts = inGlut ? glutPosts : atPar, marketHands = inGlut ? glutHands : atPar;
            LabourMarket alone = new LabourMarket(), under = new LabourMarket(), between = new LabourMarket(), over = new LabourMarket();
            alone.setFloorBinding(false);
            under.setMinimumWage(under.getGoingRate() * (FloorView.NEVER_UNDER - .01));
            between.setMinimumWage(between.getGoingRate() * (FloorView.NEVER_UNDER + FloorView.ALWAYS_OVER) / 2);
            over.setMinimumWage(over.getGoingRate() * (FloorView.ALWAYS_OVER + .01));
            for (int m = 0; m < 200; m++) {
                for (LabourMarket each : new LabourMarket[] { alone, under, between, over }) each.advanceMonth(marketPosts, marketHands);
            }
            double marketAlone = alone.getWage(JobType.NO_DIPLOMA);
            neverBinds &= under.getWage(JobType.NO_DIPLOMA) == marketAlone;
            alwaysBinds &= over.getWage(JobType.NO_DIPLOMA) > marketAlone;
            if (inGlut) glutBinds = between.getWage(JobType.NO_DIPLOMA) > marketAlone;
            else glutNotAtPar = between.getWage(JobType.NO_DIPLOMA) == marketAlone;
        }
        assertTrue("a floor under NEVER_UNDER changes no wage, in a glut of hands or at par; one over ALWAYS_OVER lifts the unskilled wage in both",
                neverBinds && alwaysBinds);
        assertTrue("...and one between them lifts the unskilled wage in a glut of hands and not at par: the glut zone", glutBinds && glutNotAtPar);

        double averageWage = pm.getAverageWage();
        double filledAll = filledWhere(g, job -> true);
        assertTrue("against the average wage: it is the Rankings' wage bill over the posts filled, the floor's and the staged floor's share of it",
                v.averageWage() == averageWage && averageWage > 0 && same(v.floorOverAverage(), lm.cashMinimumWage() / averageWage)
                && same(v.stagedOverAverage(), lm.cashAt(lm.getMinimumWage()) / averageWage));
        assertTrue("...and the low bands' share is the posts filled in the two lowest wage bands over the posts filled",
                same(v.lowBandsShare(), filledWhere(g, job -> WageBand.of(job).ordinal() < 2) / filledAll) && v.lowBandsShare() > 0 && v.lowBandsShare() < 1);

        // ---- the nations ----
        java.util.List<WorldMeasures.Place> withRatio = new java.util.ArrayList<>();
        for (WorldMeasures.Place nation : WorldMeasures.load().nations()) if (Double.isFinite(nation.value("kaitz"))) withRatio.add(nation);
        withRatio.sort(java.util.Comparator.comparingDouble((WorldMeasures.Place p) -> p.value("kaitz")).thenComparing(WorldMeasures.Place::id));
        int n = withRatio.size();
        assertTrue("the nations with a minimum-wage-to-average-wage figure are the world file's 33, lowest first: the hand count and the view's list agree",
                n == 33 && v.nations().size() == n);
        boolean sorted = true;
        for (int i = 0; i < n; i++) {
            FloorView.Nation shown = v.nations().get(i);
            sorted &= shown.id().equals(withRatio.get(i).id()) && shown.name().equals(withRatio.get(i).name()) && shown.kaitz() == withRatio.get(i).value("kaitz")
                    && (i == 0 || shown.kaitz() >= v.nations().get(i - 1).kaitz());
        }
        assertTrue("...each with its id, name and ratio from the file", sorted);
        assertTrue("the lowest is the United States and the highest Costa Rica, and Canada is named too",
                v.lowestNation().id().equals("USA") && v.highestNation().id().equals("CRI") && v.canada() != null && v.canada().id().equals(FloorView.CANADA)
                && v.canada().kaitz() == WorldMeasures.load().place(FloorView.CANADA).value("kaitz"));
        int lowAt = (int) Math.ceil(FloorView.BAND_LOW_PERCENTILE * n), highAt = (int) Math.ceil(FloorView.BAND_HIGH_PERCENTILE * n);   // nearest rank, 1-based
        int inside = 0;
        for (WorldMeasures.Place p : withRatio) {
            if (p.value("kaitz") >= withRatio.get(lowAt - 1).value("kaitz") && p.value("kaitz") <= withRatio.get(highAt - 1).value("kaitz")) inside++;
        }
        out.println("   the middle band of nations: " + v.bandLow().name() + " " + v.bandLow().kaitz() + " to " + v.bandHigh().name() + " " + v.bandHigh().kaitz() + ", " + inside + " of " + n);
        assertTrue("the middle band runs from the nation at the 10th percentile to the one at the 90th (nearest rank " + lowAt + " and " + highAt + " of " + n + "), and counts the nations inside it",
                FloorView.BAND_LOW_PERCENTILE == .10 && FloorView.BAND_HIGH_PERCENTILE == .90 && v.bandLow().id().equals(withRatio.get(lowAt - 1).id())
                && v.bandHigh().id().equals(withRatio.get(highAt - 1).id()) && v.nationsInBand() == inside && inside == highAt - lowAt + 1);

        // ---- what a full-time floor job pays for ----
        double takeHome = lm.cashMinimumWage() * (1 - g.getEconomyManager().getTaxPolicy().payslipShare(lowest));
        assertTrue("a full-time floor job: the take-home is the floor less the lowest band's payslip share, and rent, food and fees are the households' own",
                v.payslipShare() == g.getEconomyManager().getTaxPolicy().payslipShare(lowest) && same(v.takeHome(), takeHome)
                && v.rent() == hh.rentPerHousehold() && v.food() == hh.shoppingPerHead() && v.fees() == hh.feesPerHead());
        assertTrue("...their sum is what living alone costs, what is left is the take-home less it, and the cover is the floor job cover",
                same(v.costSum(), hh.costOfLivingAlone()) && same(v.costSum(), v.rent() + v.food() + v.fees()) && same(v.left(), takeHome - hh.costOfLivingAlone())
                && v.cover() == PolicyPreview.floorJobCover(g) && same(v.cover(), takeHome / hh.costOfLivingAlone()) && v.costSum() > 0);

        // ---- who is near it ----
        double[] paid = pm.workersPaidTheFloor(lm), near = pm.workersNearTheFloor(lm);
        boolean byBand = true;
        double paidSum = 0, nearSum = 0;
        for (WageBand band : WageBand.values()) {
            byBand &= v.paid(band) == paid[band.ordinal()] && v.near(band) == near[band.ordinal()];
            paidSum += paid[band.ordinal()];
            nearSum += near[band.ordinal()];
        }
        assertTrue("who is near it: the workers paid the floor and near it are the population's own, by band, and their totals are the sums",
                byBand && same(v.paidTotal(), paidSum) && same(v.nearTotal(), nearSum));
        assertTrue("...the posts filled are posts x fill rate summed over the jobs (within a person of getJobsFilled()), and paid + near + everyone else is all of them",
                same(v.postsFilled(), filledAll) && Math.abs(v.postsFilled() - pm.getJobsFilled()) <= .5
                && same(v.everyoneElse(), filledAll - paidSum - nearSum) && same(v.paidTotal() + v.nearTotal() + v.everyoneElse(), v.postsFilled()));
        assertTrue("the default floor pays nobody, so the words name the unskilled wage and write the money with the screen's writer, not their own",
                Math.round(v.paidTotal()) == 0 && v.holdsWords(money).equals("Nobody is " + FloorView.PAID_LIMIT + ". The unskilled wage is " + money.apply(lm.getWage(JobType.NO_DIPLOMA)) + " a month.")
                && !v.holdsWords(money).contains("$"));
        assertTrue("...and the limits the page names its two counts by are the market's own, in plain words (REV-WGB1: it said \"paid it\" of a worker paid under the floor): "
                        + FloorView.PAID_LIMIT + "; " + FloorView.NEAR_LIMIT,
                FloorView.PAID_LIMIT.equals("paid up to " + Math.round(LabourMarket.PINNED_TOLERANCE * 100) + "% above the set minimum")
                        && FloorView.NEAR_LIMIT.equals("paid more than " + Math.round(LabourMarket.PINNED_TOLERANCE * 100) + "% and up to "
                                + Math.round(LabourMarket.NEAR_FLOOR * 100) + "% above the set minimum"));

        // ---- the tie ----
        assertTrue("the tie is the market's own, and entering the average wage now would hold the floor's share of it, held to the tie's range",
                v.tie() == lm.getFloorTie() && v.tieShare() == lm.getTieShare()
                && same(v.enteringShare(), Math.max(LabourMarket.MIN_TIE_SHARE, Math.min(LabourMarket.MAX_TIE_SHARE, lm.cashMinimumWage() / averageWage))));

        // ---- the preview with nothing staged, then the floor moved under every target ----
        PolicyPreview.FloorMove stay = PolicyPreview.floorMoveAt(g, lm.getMinimumWage());
        assertTrue("with nothing staged the floor moves no one: no job is marked, nobody lifted, no pay to average, the payroll unmoved",
                v.lifted() == 0 && stay.workers() == 0 && Double.isNaN(v.liftedPayNow()) && Double.isNaN(v.liftedPayThen()) && v.liftedShare() == 0
                && v.payrollMove() == 0 && v.jobs().stream().noneMatch(FloorView.JobRow::moved));
        FloorView lower = FloorView.of(g, lm.getMinimumWage() * .9);
        assertTrue("a floor staged under the one in force moves no one either, and its share is its own",
                lower.lifted() == 0 && lower.payrollMove() == 0 && lower.stagedOverGoing() < lower.floorOverGoing() && same(lower.stagedOverGoing(), lower.staged() / lower.goingRate()));

        // ---- the jobs, the floor staged 20% over the going rate ----
        double stagedUp = lm.floorForCash(1.2 * lm.cashGoingRate());
        FloorView up = FloorView.of(g, stagedUp);
        assertTrue("fixture: a floor staged at 1.2 of the going rate reads 1.2 of it, in the always zone, with the floor in force still in the glut zone",
                same(up.stagedOverGoing(), 1.2) && up.stagedZone() == FloorView.Zone.ALWAYS && up.floorZone() == FloorView.Zone.GLUT && up.staged() > up.floor());
        PolicyPreview.FloorMove move = PolicyPreview.floorMoveAt(g, stagedUp);
        long[] posts = pm.getJobs();
        double[] fill = pm.getJobFillRate();
        boolean rowsAreTheModels = up.jobs().size() == jobTypes.length, movedIsDiffer = true, aboveUnchanged = true, underLifted = true;
        double movedWorkers = 0;
        int above = 0, lifted = 0, noPosts = 0;
        for (JobType job : jobTypes) {
            int i = job.ordinal();
            FloorView.JobRow row = up.job(job);
            double now = lm.targetWageAt(job, lm.getMinimumWage()), then = lm.targetWageAt(job, stagedUp);
            rowsAreTheModels &= row.job() == job && row.posts() == posts[i] && same(row.filled(), posts[i] * fill[i]) && row.wage() == lm.getWage(job)
                    && row.targetNow() == now && row.targetStaged() == then && row.noPosts() == (posts[i] == 0);
            movedIsDiffer &= row.moved() == (now != then);
            if (row.moved()) movedWorkers += row.filled();
            if (now >= up.staged()) { aboveUnchanged &= !row.moved() && then == now; above++; }
            else { underLifted &= row.moved() && then == up.staged(); lifted++; }
            if (row.noPosts()) noPosts++;
            out.printf("   %-20s posts %,6d filled %,9.1f  wage %.5f  target %.5f -> %.5f %s%s%n", job, posts[i], row.filled(), row.wage(), now, then,
                    row.moved() ? "moved" : "", row.noPosts() ? "  (" + FloorView.NO_POSTS_WORDS + ")" : "");
        }
        assertTrue("per job: the posts, the posts filled, the wage and both targets are the model's own, in JobType order", rowsAreTheModels);
        assertTrue("fixture: the floor staged 20% over the going rate lifts some jobs and leaves some over it (" + lifted + " lifted, " + above + " over it)",
                lifted > 0 && above > 0);
        assertTrue("a job is marked moved exactly when its two targets differ", movedIsDiffer);
        assertTrue("every job under the staged floor is lifted to it, and every job over it is unchanged", underLifted && aboveUnchanged);
        assertTrue("the preview is floorMoveAt()'s: the workers lifted are the posts filled in the moved jobs, and their share, their average pay at the two targets and the payroll's move follow",
                up.lifted() == move.workers() && same(up.lifted(), movedWorkers) && up.lifted() > 0
                && same(up.liftedShare(), move.workers() / filledAll) && same(up.liftedPayNow(), move.payNow() / move.workers())
                && same(up.liftedPayThen(), move.payThen() / move.workers()) && up.liftedPayThen() > up.liftedPayNow()
                && same(up.payrollMove(), move.billThen() - move.billNow()) && up.payrollMove() > 0);
        assertTrue("...the payroll the page reads before and after is floorMoveAt()'s two bills, and the move is their difference",
                up.payrollNow() == move.billNow() && up.payrollThen() == move.billThen() && same(up.payrollMove(), up.payrollThen() - up.payrollNow()));

        // ---- a job with no posts ----
        assertTrue("fixture: the ladder has a job with no posts", noPosts > 0);
        assertTrue("fixture: the ladder has a job with posts", noPosts < jobTypes.length);
        assertTrue("the empty-job wording is the model's fixed phrase", FloorView.NO_POSTS_WORDS.equals("no posts here"));
        boolean noPostsRows = true;
        for (FloorView.JobRow row : up.jobs()) noPostsRows &= !row.noPosts() || (row.posts() == 0 && row.filled() == 0);
        assertTrue("a job with no posts reads noPosts with nothing filled, and its words are \"" + FloorView.NO_POSTS_WORDS + "\"",
                noPostsRows && FloorView.NO_POSTS_WORDS.equals("no posts here"));

        // ---- the joined market ----
        // GW1: the gate counts a year's draw (Sector.GATE_DRAW_MONTHS), so the played city's works stand sooner and its unskilled posts outrun its unskilled workers: diploma holders fill them and the lowest band is joined; the not-joined state is caused by handing the city unskilled workers (2% of the workforce a step), put back after.
        long workforceWas = pm.getWorkforceForSave(), handed = 0;
        try {
            for (int step = 0; step < 45 && pm.fillByBand().joinedAbove(lowest); step++) {
                handed += Math.max(1, Math.round(workforceWas * .02));
                pm.restoreWorkforce(workforceWas + handed);
            }
            FloorView own = FloorView.of(g, lm.getMinimumWage());
            assertTrue("the own-market preview follows the model's grouping", own.joined() == pm.fillByBand().joinedAbove(lowest));
            assertTrue("fixture: with " + handed + " unskilled workers handed to the ladder's city (GW1: its tighter market fills the unskilled posts with diploma holders at month "
                            + g.getMonth() + "), its lowest band is its own market",
                    !pm.fillByBand().joinedAbove(lowest));
            assertTrue("the joined market: the ladder's lowest band is its own market, so there are no joined words and no shared wage",
                    !own.joined() && !pm.fillByBand().joinedAbove(lowest) && own.joinedWords(money) == null && Double.isNaN(own.joinedWage()));
        } finally {
            pm.restoreWorkforce(workforceWas);
        }
        double[] ownWorkers = pm.workforceByBand();
        double imprisonedWas = pm.getImprisoned();
        // The unskilled are away, so their posts have no one of their own to fill them; then, in steps, as many of the rest as it takes for the spare the bands
        // above carry down to fall short of those posts too (the fill joins the lowest band to the one above only while it is still hiring and out-pays it).
        double workforce = 0;
        for (double w : ownWorkers) workforce += w;
        // The band sent away is the one before the owner families come off every band in proportion (BO1-S: the line is on in a city): the
        // prisoners come off the bottom first, so the band after the owners would leave the owners' share of it working.
        double ownersWas = pm.getOwners();
        pm.setOwners(0);
        double away = pm.workforceByBand()[lowest.ordinal()];
        pm.setOwners(ownersWas);
        pm.setImprisoned(imprisonedWas + away);
        for (int step = 0; step < 45 && !pm.fillByBand().joinedAbove(lowest) && away + workforce * .02 < workforce * .95; step++) {
            away += workforce * .02;
            pm.setImprisoned(imprisonedWas + away);
        }
        final double awayNow = away;
        try {
            FloorView joined = FloorView.of(g, lm.getMinimumWage());
            assertTrue("the joined-market preview follows the model's grouping", joined.joined() == pm.fillByBand().joinedAbove(lowest));
            assertTrue("the fixture removed the unskilled supply", pm.workforceByBand()[lowest.ordinal()] == 0);
            assertTrue("fixture: with the unskilled out of the supply and the spare above too few for their posts (" + Math.round(awayNow) + " of "
                            + Math.round(workforce) + " away), the lowest band is filled as one market with the diploma band above it",
                    pm.fillByBand().joinedAbove(lowest));
            assertTrue("...so the words name the diploma holders in the unskilled posts and the one wage both pay, which is the unskilled wage",
                    joined.joinedWage() == lm.getWage(JobType.NO_DIPLOMA) && joined.joinedWords(money).equals(
                            "One market: " + WageBand.values()[lowest.ordinal() + 1].label().toLowerCase(Locale.ROOT) + " holders fill the unskilled posts, so both pay "
                                    + money.apply(lm.getWage(JobType.NO_DIPLOMA)) + "."));
        } finally {
            pm.setImprisoned(imprisonedWas);
        }

        // ---- the same floor applied: the floor set on the ladder's twin, its labour market's month run on the ladder's figures ----
        Game twin = g;
        LabourMarket twinLm = twin.getLabourMarket();
        twinLm.setMinimumWage(stagedUp);
        ladderMonth(twin);
        FloorView applied = FloorView.of(twin, twinLm.getMinimumWage());
        double heldByHand = filledWhere(twin, twinLm::isPaidTheFloor);
        assertTrue("the applied floor is the staged floor", same(twinLm.getMinimumWage(), stagedUp));
        assertTrue("fixture: applied, the floor is paid to workers in the twin once a month has run (" + Math.round(heldByHand) + " of them), and the twin's real floor is still the one staged",
                Math.round(heldByHand) >= 1);
        assertTrue("applied, the words count exactly whom paidTotal() counts (" + Formats.INSTANCE.count(Math.round(heldByHand)) + "): those " + FloorView.PAID_LIMIT
                        + ", or less (REV-WGB1: it said they are paid the floor itself)",
                same(applied.paidTotal(), heldByHand) && applied.paidUpTo() == twinLm.cashMinimumWage() * (1 + LabourMarket.PINNED_TOLERANCE)
                        && applied.holdsWords(money).equals(Formats.INSTANCE.count(Math.round(heldByHand)) + " " + (Math.round(heldByHand) == 1 ? "worker is " : "workers are ")
                        + FloorView.PAID_LIMIT + " (" + money.apply(applied.paidUpTo()) + " a month or less)."));
        PolicyBench.FloorFigures twinFigures = PolicyBench.floorFigures(twin, twinLm.getMinimumWage());
        assertTrue("...and tied to prices, the setting is the floor the month strikes, so no figure names a date: " + twinFigures.floor() + ", " + twinFigures.dialHead(),
                twinFigures.floor().equals(Money.moneyFull(applied.floor())) && twinFigures.dialHead().equals(Money.moneyFull(applied.floor()) + " a month")
                        && java.util.stream.Stream.of(twinFigures.floor(), twinFigures.floorCaption(), twinFigures.going(), twinFigures.goingCaption(), twinFigures.averageHead(),
                                twinFigures.dialHead(), twinFigures.knob()).noneMatch(w -> w.contains(" set") || w.contains("from next month")));
        assertTrue("...and staging that floor again moves no one: it is the floor in force, so no job is marked",
                applied.lifted() == 0 && applied.jobs().stream().noneMatch(FloorView.JobRow::moved) && applied.floorZone() == FloorView.Zone.ALWAYS);

        // Who is near it: the floor set just under the cheapest college or university job that has posts, a month on, so that job is paid a little over it.
        JobType cheapestSkilled = null;
        for (JobType job : jobTypes) {
            if (WageBand.of(job).ordinal() < 2 || twin.getPopulationManager().getJobs()[job.ordinal()] == 0) continue;
            if (cheapestSkilled == null || twinLm.getWage(job) < twinLm.getWage(cheapestSkilled)) cheapestSkilled = job;
        }
        twinLm.setMinimumWage(twinLm.floorForCash(twinLm.getWage(cheapestSkilled) / (1 + LabourMarket.NEAR_FLOOR / 2)));
        ladderMonth(twin);
        FloorView nearBy = FloorView.of(twin, twinLm.getMinimumWage());
        double nearByHand = filledWhere(twin, twinLm::isNearTheFloor), paidByHand = filledWhere(twin, twinLm::isPaidTheFloor);
        assertTrue("fixture: with the floor just under the cheapest skilled job's wage, some are paid it and some are a little over it (" + Math.round(paidByHand) + " and "
                    + Math.round(nearByHand) + ")",
                paidByHand > 0 && nearByHand > 0);
        assertTrue("...and paid + near + everyone else is still all of the posts filled",
                same(nearBy.nearTotal(), nearByHand) && same(nearBy.paidTotal(), paidByHand)
                && same(nearBy.paidTotal() + nearBy.nearTotal() + nearBy.everyoneElse(), nearBy.postsFilled()) && nearBy.everyoneElse() >= 0);
        boolean bandsAdd = true;
        for (WageBand band : WageBand.values()) bandsAdd &= same(nearBy.atOrNear(band), nearBy.paid(band) + nearBy.near(band));
        assertTrue("...the page's shares are each count over the posts filled, and a band's line is its paid and near together",
                bandsAdd && same(nearBy.paidShare(), nearBy.paidTotal() / nearBy.postsFilled()) && same(nearBy.nearShare(), nearBy.nearTotal() / nearBy.postsFilled())
                && same(nearBy.everyoneElseShare(), nearBy.everyoneElse() / nearBy.postsFilled()));

        // The floor over the average wage: the entering share is held to the tie's range, the words say why the city reads high, and a low floor reads nothing.
        double twinAverage = twin.getPopulationManager().getAverageWage();
        twinLm.setMinimumWage(twinLm.floorForCash(2 * twinAverage));
        FloorView high = FloorView.of(twin, twinLm.getMinimumWage());
        assertTrue("fixture: a floor at twice the average wage reads over it, and entering the average wage would hold its share at the top of the tie's range",
                high.floorOverAverage() > 1 && high.enteringShare() == LabourMarket.MAX_TIE_SHARE);
        assertTrue("a floor over the middle band's top reads high, and the words give the low bands' share of the posts and send the reader to the gauge against unskilled work",
                high.floorOverAverage() > high.bandHigh().kaitz() && high.readsHighWords() != null
                && high.readsHighWords().equals("The ratio is above the shaded range. Unskilled and diploma jobs account for " + Formats.INSTANCE.pct(high.lowBandsShare())
                        + " of filled jobs."));
        twinLm.setMinimumWage(twinLm.getMinSettable());
        FloorView bottom = FloorView.of(twin, twinLm.getMinimumWage());
        assertTrue("fixture: the dial's bottom is under the tie's lowest share of the average wage, which is what entering the average wage would then hold",
                bottom.floorOverAverage() < LabourMarket.MIN_TIE_SHARE && bottom.enteringShare() == LabourMarket.MIN_TIE_SHARE);
        assertTrue("a floor under the middle band's top reads nothing extra",
                bottom.floorOverAverage() <= bottom.bandHigh().kaitz() && bottom.readsHighWords() == null);

        theFloorsHold(root, city, twin);

        // ---- a city where nobody is employed ----
        Game empty = new Game(GameFiles.scratch("floorview"));
        quietly(empty::newGame);
        FloorView nobody = FloorView.of(empty, empty.getLabourMarket().getMinimumWage());
        assertTrue("fixture: a new city has nobody employed", empty.getPopulationManager().getJobsFilled() == 0 && empty.getPopulationManager().getAverageWage() == 0);
        assertTrue("with nobody employed the shares of the average wage and of the posts are NaN, the entering share is the default, and nobody is lifted or averaged",
                Double.isNaN(nobody.floorOverAverage()) && Double.isNaN(nobody.stagedOverAverage()) && Double.isNaN(nobody.lowBandsShare()) && Double.isNaN(nobody.liftedShare())
                && Double.isNaN(nobody.liftedPayNow()) && nobody.enteringShare() == LabourMarket.DEFAULT_TIE_SHARE && nobody.postsFilled() == 0
                && nobody.readsHighWords() == null);
    }

    /**
     * THE FLOOR'S HOLD NEXT MONTH (WGB1, Jerus's screenshot 2026-12-14: nobody out of work, unskilled work paid $20 and heading past $22, a floor staged at
     * $21, and the page said "Workers lifted 0" while the next month paid those workers $21). LabourMarket.advanceMonth() walks a wage to the market's
     * own target and then holds it at the floor, so a floor staged over what a job is paid raises it the next month even where its target is over the
     * floor and FloorMove, which compares targets, sees nothing. CAUSED on the ladder's twin: the unskilled band given half the hands its posts ask (nobody
     * out of work), the market's month run once from the ladder's bases, a floor staged between the unskilled wage and the lowest of its target and every
     * other job's wage and target.
     *
     * REV-WGB1: this held the preview to advanceMonth() called by hand, which has no tie to the average wage, and it built its fixture so no wage under the
     * floor walked past it and none over it fell under it: the preview counted the jobs whose wage next month differed at the two floors, and promised a
     * floor staged at the average wage under the tie, which the month strikes at 70% of it. The month on the same figures is now the month's own top
     * (Game.strikeTheFloor()) before the market's month, every job held to it exactly; theMonthHolds() adds the played city, on fixed figures and played.
     */
    static void theFloorsHold(Path root, Game city, Game twin) {
        out.println("\n--- the floor's hold next month (WGB1) ---");
        LabourMarket lm = twin.getLabourMarket();
        PopulationManager pm = twin.getPopulationManager();
        JobType unskilled = JobType.NO_DIPLOMA;
        WageBand lowest = WageBand.of(unskilled);
        lm.setMinimumWage(lm.getGoingRate() * LabourMarket.DEFAULT_FLOOR_SHARE);
        lm.resetToBase();
        double[] posts = pm.postsByBand(), hands = posts.clone();
        hands[lowest.ordinal()] = posts[lowest.ordinal()] / 2;
        lm.advanceMonth(posts, hands);
        pm.takeWagesFrom(lm);
        pm.UpdateTotalWagePerType();
        long[] jobPosts = pm.getJobs();
        double[] fill = pm.getJobFillRate();
        double inForce = lm.getMinimumWage(), wage = lm.getWage(unskilled), target = lm.targetWageAt(unskilled, inForce);
        double others = Double.POSITIVE_INFINITY;
        for (JobType job : JobType.values()) {
            if (job == unskilled || jobPosts[job.ordinal()] == 0) continue;
            others = Math.min(others, Math.min(lm.getWage(job), lm.targetWageAt(job, inForce)));
        }
        double stagedCash = (wage + Math.min(target, others)) / 2, staged = lm.floorForCash(stagedCash);
        double filled = jobPosts[unskilled.ordinal()] * fill[unskilled.ordinal()];
        out.printf("   unskilled: tightness %.3f, wage %.5f, target %.5f, the floor %.5f, staged %.5f, the lowest other wage or target %.5f, %.1f filled%n",
                lm.getTightness(lowest), wage, target, lm.cashMinimumWage(), lm.cashAt(staged), others, filled);
        assertTrue("fixture: the unskilled band has half the hands its posts ask, nobody out of work, so its wage walks up from its base to a target over it",
                same(lm.getTightness(lowest), 2) && target > wage && wage > lm.cashMinimumWage() && filled > 0);
        assertTrue("fixture: the floor staged is over the unskilled wage and under its target and every other job's wage and target",
                lm.cashAt(staged) > wage && lm.cashAt(staged) < target && lm.cashAt(staged) < others);
        // Next month's figures (REV-WGB1): the month moves the cost of living before the wages walk, so the floor's cash and the target are next month's.
        double livingNext = twin.costOfLivingNext(), stagedNext = lm.cashAt(staged, livingNext), targetNext = lm.marketTarget(unskilled, livingNext);
        double alone = lm.wageStep(wage, targetNext, Double.NEGATIVE_INFINITY);
        out.printf("   the cost of living %.6f, next month %.6f: the staged floor %.5f next month, the unskilled target %.5f%n", lm.getCostOfLiving(), livingNext, stagedNext, targetNext);
        assertTrue("fixture: the market alone walks the unskilled wage up next month, but not to the staged floor, so it is the floor that raises them",
                alone > wage && alone < stagedNext);
        PolicyPreview.FloorMove move = PolicyPreview.floorMoveAt(twin, staged);
        assertTrue("fixture: where wages head is the same at both floors, so the year's preview (FloorMove) lifts nobody and the payroll in a year is unmoved",
                move.workers() == 0 && move.billThen() == move.billNow());

        FloorView v = FloorView.of(twin, staged);
        java.util.function.DoubleFunction<String> money = x -> String.format("<%.4f>", x);
        assertTrue("next month: the unskilled workers are paid under the staged floor today, all of them (" + Math.round(filled) + "), where the year's preview counted none",
                same(v.liftedNext(), filled) && v.lifted() == 0 && same(v.liftedNextShare(), filled / v.postsFilled()) && v.passingNext() == 0 && v.fallingNext() == 0);
        assertTrue("...their pay today is the unskilled wage and next month the staged floor as the month indexes it",
                same(v.liftedPayToday(), wage) && same(v.liftedPayNext(), stagedNext));
        assertTrue("...every one of them was heading there anyway, to the unskilled target next month at either floor, and the words say so with the screen's money writer",
                same(v.liftedAnyway(), v.liftedNext()) && same(v.anywayTarget(), targetNext)
                && ("Workers getting a raise sooner · " + Formats.INSTANCE.count(Math.round(filled)) + " · Average target pay under either setting " + money.apply(targetNext)).equals(v.anywayWords(money)));
        assertTrue("...and the payroll next month moves by their raise alone, from where the market would pay them to the floor",
                same(v.payrollNextThen() - v.payrollNextNow(), filled * (stagedNext - alone)) && v.payrollNextThen() > v.payrollNextNow());

        // The month on the same figures, kept exact beside the played month (REV-WGB1): from the same wages, at the floor in force and then with the staged
        // floor set, the month's own top (Game.strikeTheFloor(): the cost of living moved, the tie struck) and the market's month on the posts and hands the
        // fixture priced it on, so the multiples are the ones the preview read. Every job, posts or none.
        JobType[] every = JobType.values();
        double[] wagesWere = lm.getWages().clone(), predNow = new double[every.length], predThen = new double[every.length];
        for (JobType job : every) {
            predNow[job.ordinal()] = PolicyPreview.wageNextAt(twin, job, inForce);
            predThen[job.ordinal()] = PolicyPreview.wageNextAt(twin, job, staged);
        }
        double livingWas = lm.getCostOfLiving();
        twin.strikeTheFloor();
        double livingGot = lm.getCostOfLiving(), floorForce = lm.cashMinimumWage();
        lm.advanceMonth(posts, hands);
        double[] atForce = lm.getWages().clone();
        System.arraycopy(wagesWere, 0, lm.getWages(), 0, wagesWere.length);
        lm.setCostOfLiving(livingWas);
        lm.setMinimumWage(staged);
        twin.strikeTheFloor();
        double floorStaged = lm.cashMinimumWage();
        lm.advanceMonth(posts, hands);
        double[] atStaged = lm.getWages().clone();
        lm.setCostOfLiving(livingWas);
        lm.setMinimumWage(inForce);
        System.arraycopy(wagesWere, 0, lm.getWages(), 0, wagesWere.length);
        double billForce = 0, billStaged = 0;
        boolean othersSame = true, nextIsTheMonths = true;
        for (JobType job : every) {
            int i = job.ordinal();
            double f = i < jobPosts.length ? jobPosts[i] * fill[i] : 0;
            billForce += f * atForce[i];
            billStaged += f * atStaged[i];
            if (job != unskilled) othersSame &= atStaged[i] == atForce[i];
            nextIsTheMonths &= same(predNow[i], atForce[i]) && same(predThen[i], atStaged[i]);
        }
        assertTrue("the month's top moves the cost of living where Game.costOfLivingNext() said, exactly", livingGot == livingNext);
        assertTrue("fixture: at the floor in force the month walks the unskilled wage up, but not to the staged floor, so it is the floor that raises them",
                atForce[unskilled.ordinal()] > wage && atForce[unskilled.ordinal()] < floorStaged);
        assertTrue("the floor next month is the month's own at each floor (PolicyPreview.floorNextAt())", same(v.floorNextNow(), floorForce) && same(v.floorNextThen(), floorStaged));
        assertTrue("the month at the staged floor pays the unskilled the floor, as the preview said, and every other job what it pays at the floor in force",
                same(atStaged[unskilled.ordinal()], v.liftedPayNext()) && othersSame);
        assertTrue("every job's wage next month, posts or none, is the month's own at each floor (PolicyPreview.wageNextAt())", nextIsTheMonths);
        assertTrue("the payroll next month is the month's own bill at each floor (" + money.apply(billStaged - billForce) + " between them)",
                same(v.payrollNextNow(), billForce) && same(v.payrollNextThen(), billStaged));

        // From the other sides: a floor under the unskilled wage holds no one, and one over its target lifts them for good, so they were heading nowhere near it.
        FloorView under = FloorView.of(twin, lm.floorForCash((lm.cashMinimumWage() + wage) / 2));
        assertTrue("a floor staged under the unskilled wage has nobody under it today, and no words", under.liftedNext() == 0 && Double.isNaN(under.liftedPayToday())
                && under.payrollNextThen() == under.payrollNextNow() && under.anywayWords(money) == null);
        FloorView still = FloorView.of(twin, inForce);
        assertTrue("the floor in force staged raises no one next month", still.liftedNext() == 0 && still.payrollNextThen() == still.payrollNextNow() && still.anywayWords(money) == null);
        FloorView over = FloorView.of(twin, lm.floorForCash(target * 1.05));
        assertTrue("a floor staged over the unskilled target raises them next month AND in a year, so they are not among those heading there anyway",
                over.job(unskilled).moved() && over.liftedNext() >= filled - 1e-9 && over.lifted() >= filled - 1e-9 && over.liftedAnyway() <= over.liftedNext() - filled + 1e-9);
        lm.resetToBase();
        pm.takeWagesFrom(lm);
        pm.UpdateTotalWagePerType();

        theMonthHolds(root, city);
    }

    /** REV-WGB1: the slot of the scratch folder the floor's real months are played from, a copy of the played city loaded fresh for each. */
    static final int HOLD_SLOT = TWIN_SLOT;

    /**
     * REV-WGB1: how far the preview of next month may sit from the month PLAYED, and only there: the month refreshes the posts, the supply and the licences
     * before the wages walk (SimulationEngine.updatePopulation(), Game.repriceLabour()), from the construction, the hiring and the moves of a month the
     * preview has not had, so each band's and licence's multiple, and each target, moves by what the city does next month. Nothing else may part: the cost
     * of living, the floor and each wage's base are next month's exactly, and on fixed figures every wage and the payroll are. Relative to each wage, and
     * to the payroll's move (not the whole bill).
     */
    static final double HOLD_TOLERANCE = .01;

    /** A fresh copy of the played city, from HOLD_SLOT. */
    static Game holdCopy(Path root) {
        Game t = new Game(twinFiles(root, "hold"));
        quietly(() -> t.loadGameSave(HOLD_SLOT));
        assertTrue("fixture: held checkpoint loads through the game", t.getLoadFailure() == null);
        return t;
    }

    /**
     * REV-WGB1: a fresh copy priced on today's posts (Game.repriceLabour(), the wages told): the multiples the preview reads are then those of the posts,
     * supply and licences as they stand, the figures the month on fixed figures prices on again, so it and the preview share every one.
     */
    static Game pricedCopy(Path root) {
        Game t = holdCopy(root);
        quietly(() -> {
            t.repriceLabour();
            t.getPopulationManager().UpdateTotalWagePerType();
        });
        return t;
    }

    /** Some jobs' wages set by hand in a copy (the rest as played), the population manager told. */
    static void setWages(Game t, JobType[] which, double[] to) {
        LabourMarket lm = t.getLabourMarket();
        for (int k = 0; k < which.length; k++) lm.getWages()[which[k].ordinal()] = to[k];
        t.getPopulationManager().takeWagesFrom(lm);
        t.getPopulationManager().UpdateTotalWagePerType();
    }

    /** Relative distance, over the larger. */
    static double apart(double a, double b) {
        return Math.abs(a - b) / Math.max(Math.abs(a), Math.abs(b));
    }

    /** The posts filled in each job of a city today, by ordinal (posts x fill, as getJobsFilled() counts them); 0 for a job with no posts. */
    static double[] filledIn(Game g) {
        long[] posts = g.getPopulationManager().getJobs();
        double[] fill = g.getPopulationManager().getJobFillRate();
        double[] out = new double[JobType.values().length];
        for (int i = 0; i < out.length && i < posts.length; i++) out[i] = posts[i] * fill[i];
        return out;
    }

    /** The bill at those posts filled and a labour market's wages. */
    static double billOf(double[] filled, LabourMarket lm) {
        double bill = 0;
        for (JobType j : JobType.values()) bill += filled[j.ordinal()] * lm.getWage(j);
        return bill;
    }

    /** Whether two lists of the card's rows (PolicyBench.floorRows()) read the same, row by row. */
    static boolean sameRows(java.util.List<String[]> a, java.util.List<String[]> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!Arrays.equals(a.get(i), b.get(i))) return false;
        return true;
    }

    /** The row of the card's rows with that label, or null. */
    static String[] rowOf(java.util.List<String[]> rows, String label) {
        for (String[] r : rows) if (r[0].equals(label)) return r;
        return null;
    }

    /**
     * REV-WGB1: THE PREVIEW AGAINST THE MONTH, on fresh copies of the played city priced on today's posts (pricedCopy()), four wages set by hand around a
     * staged floor whose next month's figure F' is half-way between the targets: the job with the highest target paid under F', near enough that its wage
     * passes F' on its own; the lowest paid over F', near enough that its wage falls under it; the next lowest paid under F', which the floor raises; the
     * third lowest paid between F, the dial's reading today, and F', the figure the month indexes it to (Jerus's $21 floor indexed to $21.02 and the
     * worker paid $21.01). ON FIXED FIGURES, two copies run the month's labour by hand: the floor set, the month's top (Game.strikeTheFloor()) and the
     * market's month on the same posts (Game.repriceLabour()), at F and at the floor in force: every figure the preview gives is the month's exactly.
     * PLAYED, two copies play the month (Game.simulateMonths(1)): the cost of living and the floor exactly, each wage exactly the step from today's wage
     * toward the month's own target at the previewed floor, so the preview parts from it only by the refreshed multiples (HOLD_TOLERANCE). Then the same
     * on a copy tied to the average wage with the dial at the average, where the tie holds the share at 70%; and the dial at one and a half averages,
     * which the tie holds at the same floor, read the same on every figure and every row of the card.
     */
    static void theMonthHolds(Path root, Game city) {
        out.println("\n--- the floor's next month: on fixed figures, and the month played (REV-WGB1) ---");
        Game source = seedTwin(root, city, "hold");
        saveTwin(source, "hold");
        JobType[] jobs = JobType.values();
        Game control = pricedCopy(root), staging = pricedCopy(root), fixedControl = pricedCopy(root), fixedStaging = pricedCopy(root);
        LabourMarket lm = staging.getLabourMarket();
        double[] filled = filledIn(staging);
        double living = lm.getCostOfLiving(), livingNext = staging.costOfLivingNext();
        java.util.List<JobType> filledJobs = new java.util.ArrayList<>();
        for (JobType j : jobs) if (filled[j.ordinal()] >= 1) filledJobs.add(j);
        filledJobs.sort(java.util.Comparator.comparingDouble(j -> lm.marketTarget(j, livingNext)));
        assertTrue("fixture: the played city has four jobs or more with posts filled (" + filledJobs.size() + ")", filledJobs.size() >= 4);
        JobType falls = filledJobs.get(0), raised = filledJobs.get(1), gap = filledJobs.get(2), passes = filledJobs.get(filledJobs.size() - 1);
        double tFall = lm.marketTarget(falls, livingNext), tRaise = lm.marketTarget(raised, livingNext), tPass = lm.marketTarget(passes, livingNext), a = LabourMarket.ADJUST_RATE;
        double f = Math.min((tRaise + tPass) / 2, .9 * lm.cashAt(lm.floorSetAt(Double.MAX_VALUE)));
        double staged = lm.floorForCash(f), next = PolicyPreview.floorNextAt(staging, staged);
        JobType[] four = {passes, falls, raised, gap};
        double[] set = {next - .5 * a * (tPass - next) / (1 - a), next + .5 * a * (next - tFall) / (1 - a), (next + tRaise) / 2, (f + next) / 2};
        for (Game t : new Game[] {control, staging, fixedControl, fixedStaging}) setWages(t, four, set);
        out.printf("   the cost of living %.6f, next month %.6f; F %.5f today, F' %.5f next month (the floor %.5f); passes %s target %.5f set %.5f; falls %s target %.5f set %.5f;"
                        + " raised %s target %.5f set %.5f; between F and F' %s set %.5f%n",
                living, livingNext, f, next, lm.cashMinimumWage(), passes, tPass, set[0], falls, tFall, set[1], raised, tRaise, set[2], gap, set[3]);
        assertTrue("fixture: a staged floor between the targets next month, over the floor in force: the lowest two targets under it, the highest over it, the floor tied to prices",
                tFall < next && tRaise < next && tPass > next && f > lm.cashMinimumWage() && lm.getFloorTie() == LabourMarket.FloorTie.PRICES && lm.isFloorBinding());
        assertTrue("fixture: the month raises the cost of living (" + String.format("%.6f to %.6f", living, livingNext) + "), so the floor tied to prices is F' over F, the dial's reading, next month",
                livingNext > living && next > f && PolicyPreview.floorMoves(f, next));

        // The preview, read before the floor is set, as the page reads it: on a played copy and on a fixed one.
        FloorView v = FloorView.of(staging, staged), fv = FloorView.of(fixedStaging, staged);
        PolicyPreview.FloorHold hold = PolicyPreview.floorHoldAt(staging, staged), fhold = PolicyPreview.floorHoldAt(fixedStaging, staged);
        double inForce = lm.getMinimumWage();
        double[] today = new double[jobs.length], predThen = new double[jobs.length], predNow = new double[jobs.length], predBase = new double[jobs.length];
        double[] predTarget = new double[jobs.length];
        double[] fPredThen = new double[jobs.length], fPredNow = new double[jobs.length];
        for (JobType j : jobs) {
            int i = j.ordinal();
            today[i] = lm.getWage(j);
            predThen[i] = PolicyPreview.wageNextAt(staging, j, staged);
            predNow[i] = PolicyPreview.wageNextAt(staging, j, inForce);
            predBase[i] = lm.baseWage(j, livingNext);
            predTarget[i] = lm.marketTarget(j, livingNext);
            fPredThen[i] = PolicyPreview.wageNextAt(fixedStaging, j, staged);
            fPredNow[i] = PolicyPreview.wageNextAt(fixedStaging, j, inForce);
        }
        java.util.List<String[]> rows = PolicyBench.floorRows(staging, staged);

        // ---- on fixed figures: the floor set, the month's top, the market's month on the same posts ----
        fixedStaging.setMinimumWage(staged);
        quietly(() -> {
            fixedStaging.strikeTheFloor();
            fixedStaging.repriceLabour();
            fixedControl.strikeTheFloor();
            fixedControl.repriceLabour();
        });
        LabourMarket fs = fixedStaging.getLabourMarket(), fc = fixedControl.getLabourMarket();
        double fFloor = fs.cashMinimumWage(), fFloorNow = fc.cashMinimumWage();
        boolean fWages = true;
        String fWrong = "";
        double fGroup = 0, fPassing = 0, fFalling = 0;
        for (JobType j : jobs) {
            int i = j.ordinal();
            if (!same(fPredThen[i], fs.getWage(j)) || !same(fPredNow[i], fc.getWage(j))) { fWages = false; fWrong = j.toString(); }
            if (filled[i] <= 0) continue;
            if (today[i] < fFloor) {
                fGroup += filled[i];
                if (!same(fs.getWage(j), fFloor)) fPassing += filled[i];
            } else if (same(fs.getWage(j), fFloor) && fc.getWage(j) < fFloor) {
                fFalling += filled[i];
            }
        }
        assertTrue("on fixed figures: the month's top moves the cost of living where Game.costOfLivingNext() put it, exactly, at both floors",
                fs.getCostOfLiving() == livingNext && fc.getCostOfLiving() == livingNext);
        assertTrue("...the floor next month is the preview's at F and at the floor in force, F indexed to prices (REV-WGB1: the preview read today's cost of living)",
                same(fv.floorNextThen(), fFloor) && same(fv.floorNextNow(), fFloorNow) && same(fFloor, next) && !same(fFloor, f));
        assertTrue("...every job's wage next month, posts or none, is the preview's at each floor (PolicyPreview.wageNextAt())" + (fWages ? "" : ": not " + fWrong), fWages);
        assertTrue("...the payroll next month is the month's own bill at each floor (FloorHold.billThen(), billNow())",
                same(fhold.billThen(), billOf(filled, fs)) && same(fhold.billNow(), billOf(filled, fc)));
        assertTrue("...today's group is everyone paid under F' today, those passing it on their own among them, and those falling to it are apart",
                same(fhold.workers(), fGroup) && same(fhold.passing(), fPassing) && same(fhold.falling(), fFalling) && fFalling >= filled[falls.ordinal()] - 1e-9);
        assertTrue("...the job paid between F and F' is in it (REV-WGB1: everyone paid $21.01 under a $21 floor indexed to $21.02 was left out)",
                today[gap.ordinal()] < fFloor && today[gap.ordinal()] > f && fGroup >= filled[gap.ordinal()] - 1e-9);

        // ---- each count with its own share on the card (REV-WGB1: the falling row read "0 · 30% → 30 · 30%") ----
        String[] under = rowOf(rows, "Below proposed minimum today"), fall = rowOf(rows, "Falling pay limited by the minimum");
        assertTrue("the card's rows: the workers paid under the new floor today read 0, then their count with its own share",
                under != null && "0".equals(under[1]) && (Money.people(hold.workers()) + " · " + Formats.INSTANCE.pct(hold.workers() / v.postsFilled())).equals(under[2]));
        assertTrue("...and those kept at the floor as their wages fall read 0, then their count with its own share, not the group's",
                fall != null && "0".equals(fall[1]) && (Money.people(hold.falling()) + " · " + Formats.INSTANCE.pct(hold.falling() / v.postsFilled())).equals(fall[2]));

        // ---- the month played ----
        staging.setMinimumWage(staged);
        quietly(() -> {
            control.simulateMonths(1);
            staging.simulateMonths(1);
        });
        LabourMarket got = staging.getLabourMarket(), gotControl = control.getLabourMarket();
        double floorThen = got.cashMinimumWage(), floorNow = gotControl.cashMinimumWage();
        assertTrue("played: the cost of living next month is where Game.costOfLivingNext() put it, exactly, at both floors",
                got.getCostOfLiving() == livingNext && gotControl.getCostOfLiving() == livingNext);
        assertTrue("...and the floor next month the preview's, at F and at the floor in force", same(v.floorNextThen(), floorThen) && same(v.floorNextNow(), floorNow));
        double worst = 0, worstNow = 0, drift = 0, billThen = 0, billNow = 0;
        String worstAt = "", stepWrong = "";
        boolean steps = true;
        int bandsWrong = 0;
        String bandsSaid = "";
        double group = 0, passing = 0, falling = 0;
        for (JobType j : jobs) {
            int i = j.ordinal();
            double then = got.getWage(j), now = gotControl.getWage(j);
            // The month's wage is the step from today's wage toward the month's own target, at the floor the preview gave, its base the preview's.
            if (!same(then, got.wageStep(today[i], got.marketTarget(j), v.floorNextThen())) || !same(now, gotControl.wageStep(today[i], gotControl.marketTarget(j), v.floorNextNow()))
                    || !same(got.baseWage(j), predBase[i])) { steps = false; stepWrong = j.toString(); }
            drift = Math.max(drift, apart(got.marketTarget(j), predTarget[i]));
            if (apart(predThen[i], then) > worst) { worst = apart(predThen[i], then); worstAt = j.toString(); }
            worstNow = Math.max(worstNow, apart(predNow[i], now));
            billThen += filled[i] * then;
            billNow += filled[i] * now;
            if (filled[i] <= 0) continue;
            boolean atFloor = same(then, floorThen), below = today[i] < floorThen;
            String paid = below ? (atFloor ? "raised" : "passes") : (atFloor && now < then ? "falls" : "above");
            boolean saidUnder = today[i] < v.floorNextThen(), saidAtFloor = same(predThen[i], v.floorNextThen());
            String said = saidUnder ? (saidAtFloor ? "raised" : "passes") : (saidAtFloor && predNow[i] < predThen[i] ? "falls" : "above");
            if (!paid.equals(said)) { bandsWrong++; bandsSaid = j + " paid " + paid + ", said " + said; }
            if (below) group += filled[i];
            if ("passes".equals(paid)) passing += filled[i];
            if ("falls".equals(paid)) falling += filled[i];
        }
        out.printf("   played: the month's targets at most %.4f%% from the preview's (the refreshed multiples); the furthest wage next month at F %.4f%% from the month's (%s),"
                + " at the floor in force %.4f%%%n", 100 * drift, 100 * worst, worst > 0 ? worstAt : "every job exact", 100 * worstNow);
        assertTrue("...every job's wage, posts or none, is the step from today's wage toward the month's own target at the previewed floor, its base the preview's:"
                + " the preview parts from the month only by the multiples the month refreshes" + (steps ? "" : " (not " + stepWrong + ")"), steps);
        assertTrue("...so every job's wage next month at F and at the floor in force is the preview's within HOLD_TOLERANCE, posts or none",
                worst <= HOLD_TOLERANCE && worstNow <= HOLD_TOLERANCE);
        assertTrue("...every job is in the band the month put it in: under F' today and raised to it, under it and passing it, over it and falling to it, or above (" + bandsWrong + " not)",
                bandsWrong == 0 && bandsSaid.isEmpty());
        assertTrue("...the job with the highest target, paid under F' today, passed it on its own as the preview said",
                got.getWage(passes) > floorThen && today[passes.ordinal()] < floorThen && predThen[passes.ordinal()] > v.floorNextThen());
        assertTrue("...and is in today's group and in the line (REV-WGB1: it left both)",
                same(hold.workers(), group) && same(hold.passing(), passing) && hold.passing() >= filled[passes.ordinal()] - 1e-9
                        && v.anywayWords(Money::moneyFull) != null && v.anywayWords(Money::moneyFull).contains("Workers reaching the new minimum next month under either setting · " + Formats.INSTANCE.count(Math.round(passing))
                                + " · Average pay next month " + Money.moneyFull(hold.passingPay() / hold.passing())));
        String caveat = PolicyBench.floorCaveat();
        assertTrue("...and the card's caveat says a wage under the floor is paid at least the floor, one rising past it on its own paid what the market pays"
                        + " at either floor, counted apart (REV-WGB1, delta 3: it said every wage under it is paid the floor and gets the raise sooner)",
                caveat.contains("Next month, each job pays at least the minimum wage in effect then.")
                        && caveat.contains("workers whose market wages reach the new minimum next month get the same pay under either setting")
                        && caveat.contains("counts those below it today separately") && !caveat.contains("is paid the floor from next month"));
        assertTrue("...the job with the lowest target, paid over F' today, was paid F' next month where the floor in force paid it less; not in today's group (REV-WGB1: it was counted as raised)",
                same(got.getWage(falls), floorThen) && today[falls.ordinal()] > floorThen && gotControl.getWage(falls) < floorThen
                        && same(hold.falling(), falling) && hold.falling() >= filled[falls.ordinal()] - 1e-9);
        assertTrue("...the next lowest and the one paid between F and F', under F' today, were raised to F' or passed it, in today's group",
                same(got.getWage(raised), floorThen) && today[raised.ordinal()] < floorThen && today[gap.ordinal()] < floorThen && got.getWage(gap) >= floorThen - 1e-12 * floorThen);
        double moved = billThen - billNow, said = hold.billThen() - hold.billNow();
        out.printf("   played: the payroll's move next month at today's posts filled: the preview %.4f, the two months %.4f (%.3f%% of the move)%n", said, moved, 100 * Math.abs(said - moved) / Math.abs(moved));
        assertTrue("...the payroll next month at F and at the floor in force is the month's at today's posts filled within HOLD_TOLERANCE, and its move within HOLD_TOLERANCE of the move",
                apart(hold.billThen(), billThen) <= HOLD_TOLERANCE && apart(hold.billNow(), billNow) <= HOLD_TOLERANCE && Math.abs(said - moved) <= HOLD_TOLERANCE * Math.abs(moved));

        // The tie: copies tied to the average wage, the floor set at the average. The played city's floor is over 70% of its average, so first the floor
        // in force is put at 40% of it and the smallest job whose target is under one and a half averages paid half the average: under the floor the tie
        // strikes, where the floor raises it to 70% of the average, not to the average the dial is set to.
        Game tied = pricedCopy(root), fixedTied = pricedCopy(root);
        LabourMarket tm = tied.getLabourMarket();
        double tLivingNext = tied.costOfLivingNext();
        double average0 = tied.getPopulationManager().getAverageWage();
        JobType cheap = null;
        for (JobType j : filledJobs) {
            if (tm.marketTarget(j, tLivingNext) < 1.5 * average0 && (cheap == null || filled[j.ordinal()] < filled[cheap.ordinal()])) cheap = j;
        }
        for (Game t : new Game[] {tied, fixedTied}) {
            t.setMinimumWage(t.getLabourMarket().floorForCash(.4 * average0));
            setWages(t, new JobType[] {cheap}, new double[] {.5 * average0});
            t.setFloorTie(LabourMarket.FloorTie.AVERAGE_WAGE, LabourMarket.DEFAULT_TIE_SHARE);
        }
        double average = tied.getPopulationManager().getAverageWage(), atAverage = tm.floorForCash(average), atMore = tm.floorForCash(1.5 * average);
        out.printf("   tied: %s (%.1f filled, target %.5f) paid %.5f, the floor in force %.5f%n", cheap, filled[cheap.ordinal()], tm.marketTarget(cheap, tLivingNext), tm.getWage(cheap), tm.cashMinimumWage());
        assertTrue("fixture: that job is paid over the floor in force today and under 70% of the average, and the market alone keeps it under that next month",
                tm.getWage(cheap) > tm.cashMinimumWage() && tm.getWage(cheap) < LabourMarket.MAX_TIE_SHARE * average
                        && tm.wageStep(tm.getWage(cheap), tm.marketTarget(cheap, tLivingNext), Double.NEGATIVE_INFINITY) < LabourMarket.MAX_TIE_SHARE * average);
        FloorView tv = FloorView.of(tied, atAverage), tvMore = FloorView.of(tied, atMore), ftv = FloorView.of(fixedTied, atAverage);
        double[] tPred = new double[jobs.length], tToday = new double[jobs.length], ftPred = new double[jobs.length];
        for (JobType j : jobs) {
            tPred[j.ordinal()] = PolicyPreview.wageNextAt(tied, j, atAverage);
            tToday[j.ordinal()] = tm.getWage(j);
            ftPred[j.ordinal()] = PolicyPreview.wageNextAt(fixedTied, j, atAverage);
        }
        out.printf("   tied: the average %.5f, the dial set to it, the share it holds %.3f, the preview's floor next month %.5f%n", average, tm.tieShareSetAt(atAverage), tv.floorNextThen());
        assertTrue("fixture: tied to the average wage, the floor set at the average wage, or at one and a half times it, holds the share at MAX_TIE_SHARE",
                same(tm.tieShareSetAt(atAverage), LabourMarket.MAX_TIE_SHARE) && same(tm.tieShareSetAt(atMore), LabourMarket.MAX_TIE_SHARE) && same(tv.staged(), average));

        // ---- two dials the tie holds at the same floor read the same (REV-WGB1: the page showed 100% and 150%, and a year apart) ----
        assertTrue("the dial at the average and at one and a half averages hold the same floor, and read the same: the share (" + Formats.INSTANCE.pct(tv.stagedOverAverage())
                        + ", not 100% or 150%), the floor, the floor next month, today's group, the payroll next month and in about a year, the city's own payroll",
                same(tv.stagedOverAverage(), LabourMarket.MAX_TIE_SHARE) && tv.stagedOverAverage() == tvMore.stagedOverAverage() && tv.held() == tvMore.held()
                        && tv.stagedOverGoing() == tvMore.stagedOverGoing() && tv.floorNextThen() == tvMore.floorNextThen() && tv.liftedNext() == tvMore.liftedNext()
                        && tv.payrollNextThen() == tvMore.payrollNextThen() && tv.payrollThen() == tvMore.payrollThen() && tv.lifted() == tvMore.lifted()
                        && PolicyPreview.cityPayrollAt(tied, atAverage) == PolicyPreview.cityPayrollAt(tied, atMore));
        java.util.List<String[]> rowsAt = PolicyBench.floorRows(tied, atAverage), rowsMore = PolicyBench.floorRows(tied, atMore);
        assertTrue("...and every row of the card reads the same at both (" + rowsAt.size() + " rows), the floor's at " + Money.moneyFull(tv.held()),
                sameRows(rowsAt, rowsMore) && rowOf(rowsAt, "Minimum wage at current prices") != null && rowOf(rowsAt, "Minimum wage at current prices")[2].equals(Money.moneyFull(tv.held())));

        // ---- the knob and its zone (REV-WGB1, delta 3): the floor the month will strike, never the dial's raw setting ----
        PolicyBench.KnobView knobAt = PolicyBench.wageKnob(tied, atAverage), knobMore = PolicyBench.wageKnob(tied, atMore);
        double binds = FloorView.NEVER_UNDER * tv.goingRate(), always = FloorView.ALWAYS_OVER * tv.goingRate();
        // REV-WGB1: the zone's names by FloorView's one boundary (zoneOf(): equality in the glut), not a boundary of the check's own.
        String lowZone = "Below " + Formats.INSTANCE.pct(FloorView.NEVER_UNDER);
        java.util.function.DoubleFunction<String> zoneAt = x -> switch (tv.zoneAt(x)) {
            case NEVER -> lowZone;
            case GLUT -> "Can bind in a labour surplus";
            case ALWAYS -> "Can bind even in a shortage";
        };
        assertTrue("a minimum of 85% binds during a shortage while pay rises from 75% towards 110% of base pay",
                same(tm.wageStep(.75, 1.10, 0), .792) && same(tm.wageStep(.75, 1.10, .85), .85));
        assertTrue("the wage line uses FloorView's target zones, including the exact upper boundary in the middle zone (REV-WGB1)",
                FloorView.zoneOf(FloorView.ALWAYS_OVER) == FloorView.Zone.GLUT && "Can bind in a labour surplus".equals(PolicyBench.wageZone(tied, always))
                        && "Can bind even in a shortage".equals(PolicyBench.wageZone(tied, Math.nextUp(always)))
                        && lowZone.equals(PolicyBench.wageZone(tied, Math.nextDown(binds))) && "Can bind in a labour surplus".equals(PolicyBench.wageZone(tied, Math.nextUp(binds))));
        out.printf("   tied: the knob at %.5f (%s) at both dials; the raw settings %.5f (%s) and %.5f (%s); the going rate %.5f%n", knobAt.at(), knobAt.zone(),
                tv.staged(), zoneAt.apply(tv.staged()), tvMore.staged(), zoneAt.apply(tvMore.staged()), tv.goingRate());
        assertTrue("fixture: the two raw settings stand in other zones than the floor the month strikes, so a knob at the setting would be in the wrong zone",
                !zoneAt.apply(tv.staged()).equals(zoneAt.apply(tv.held())) && !zoneAt.apply(tvMore.staged()).equals(zoneAt.apply(tv.held())));
        assertTrue("the wage line's knob at both dials stands at the floor the month strikes (" + Money.moneyFull(tv.held()) + "), not at the dial's setting,"
                        + " with the same words and in the zone that floor is in (" + zoneAt.apply(tv.held()) + ")",
                knobAt.at() == tv.held() && knobMore.at() == tv.held() && knobAt.at() != tv.staged() && knobMore.at() != tvMore.staged()
                        && knobAt.words().equals(knobMore.words()) && knobAt.words().equals("Minimum wage " + Money.moneyFull(tv.held()) + " from next month")
                        && knobAt.zone().equals(zoneAt.apply(tv.held())) && knobMore.zone().equals(knobAt.zone()));

        // ---- the tie on fixed figures ----
        fixedTied.setMinimumWage(atAverage);
        quietly(() -> {
            fixedTied.strikeTheFloor();
            fixedTied.repriceLabour();
        });
        LabourMarket ftm = fixedTied.getLabourMarket();
        boolean ftWages = true;
        double ftGroup = 0;
        for (JobType j : jobs) {
            int i = j.ordinal();
            ftWages &= same(ftPred[i], ftm.getWage(j));
            if (filled[i] > 0 && tToday[i] < ftm.cashMinimumWage()) ftGroup += filled[i];
        }
        assertTrue("tied, on fixed figures: the month's top struck the floor at " + Formats.INSTANCE.pct(LabourMarket.MAX_TIE_SHARE) + " of the average before the wages walked,"
                        + " where the preview put it, not at the average (REV-WGB1); every job's wage the preview's; today's group those paid under it (that job)",
                same(ftv.floorNextThen(), ftm.cashMinimumWage()) && ftv.floorNextThen() < .8 * ftv.staged() && ftWages
                        && same(ftv.liftedNext(), ftGroup) && same(ftGroup, filled[cheap.ordinal()]));

        // ---- the tie played ----
        tied.setMinimumWage(atAverage);

        // The dial at the average applied, one and a half averages staged before the month (REV-WGB1, delta 3): both strike 70% of the average, so the
        // card says unchanged, not "Workers paid under the new floor today: 0" while that job is still paid under it; the knob reads the same staged or not.
        // Applied at the average, nothing staged, before the month (REV-WGB1, delta 4): the floor as set and the floor the month strikes print apart, so
        // each figure names its date, "set" or "from next month", and the count's words say whom it counts: those paid up to 2% over the setting, or less.
        FloorView setNow = FloorView.of(tied, tm.getMinimumWage());
        PolicyBench.FloorFigures dated = PolicyBench.floorFigures(tied, tm.getMinimumWage());
        String setWords = Money.moneyFull(setNow.floor()), nextWords = Money.moneyFull(setNow.heldNow());
        String nextZone = switch (setNow.heldNowZone()) {
            case NEVER -> lowZone;
            case GLUT -> "Can bind in a labour surplus";
            case ALWAYS -> "Can bind even in a shortage";
        };
        out.printf("   tied, applied: %s | %s | %s | %s | %s | %s | %s; %s; that job counted %s%n", dated.floor(), dated.floorCaption(), dated.going(), dated.goingCaption(),
                dated.averageHead(), dated.dialHead(), dated.knob(), setNow.holdsWords(Money::moneyFull), tm.isPaidTheFloor(cheap));
        assertTrue("applied at the average and nothing staged, each floor figure names its date: THE FLOOR " + setWords + " set, " + nextWords + " from next month; the share of the"
                        + " going rate set, next month's with its zone; the average's head; the dial card's head; the knob",
                !setWords.equals(nextWords) && dated.floor().equals(setWords + " set") && dated.floorCaption().equals("a month · " + nextWords + " from next month")
                        && dated.going().equals(Formats.INSTANCE.pct(setNow.floorOverGoing()) + " set")
                        && dated.goingCaption().equals(Formats.INSTANCE.pct(setNow.heldNowOverGoing()) + " from next month · " + nextZone)
                        && dated.averageHead().equals("MINIMUM / AVERAGE WAGE · " + Formats.INSTANCE.pct(setNow.floorOverAverage()) + " set · "
                                + Formats.INSTANCE.pct(setNow.heldNowOverAverage()) + " from next month")
                        && dated.dialHead().equals(setWords + " a month set · " + nextWords + " from next month") && dated.knob().equals("Minimum wage " + nextWords + " from next month"));
        assertTrue("fixture: that job, paid half the average, is counted as paid the floor though it is paid neither the setting nor next month's floor",
                tm.isPaidTheFloor(cheap) && tm.getWage(cheap) < setNow.heldNow() && setNow.paidTotal() >= filled[cheap.ordinal()] - 1e-9);
        assertTrue("...and the words under the knob and the count's caption count exactly whom paidTotal() counts, those " + FloorView.PAID_LIMIT + ", "
                        + Money.moneyFull(setNow.paidUpTo()) + " a month or less, never 'paid the floor itself' or 'paid it'",
                setNow.paidUpTo() == tm.cashMinimumWage() * (1 + LabourMarket.PINNED_TOLERANCE) && setNow.holdsWords(Money::moneyFull).equals(
                        Math.round(setNow.paidTotal()) < 1 ? "Nobody is " + FloorView.PAID_LIMIT + ". The unskilled wage is " + Money.moneyFull(setNow.unskilledWage()) + " a month."
                                : Formats.INSTANCE.count(Math.round(setNow.paidTotal())) + (Math.round(setNow.paidTotal()) == 1 ? " worker is " : " workers are ")
                                        + FloorView.PAID_LIMIT + " (" + Money.moneyFull(setNow.paidUpTo()) + " a month or less).")
                        && dated.paidCaption().contains(Money.moneyFull(setNow.paidUpTo()) + " a month or less") == (Math.round(setNow.paidTotal()) >= 1));

        // REV-WGB1, delta 5: whether a figure names its date is decided on all the page prints of the two floors, money, shares and zone, never on
        // rounded dollars alone ($28.38 set and $28.10 struck both print $28, but 101% and 100% of a $28.10 going rate, two zones apart).
        double going = setNow.goingRate(), bindsAt = FloorView.NEVER_UNDER * going, hair = 1e-9;   // a billionth either side: the boundary in cash is the share's, not a product rounded either way
        assertTrue("a floor a hair over the going rate and one a hair under it print the same money and share, and still name their dates: two zones;"
                        + " so do two a hair either side of where the floor starts to bind",
                Money.moneyFull(going * (1 + hair)).equals(Money.moneyFull(going)) && Formats.INSTANCE.pct(setNow.overGoing(going * (1 + hair))).equals(Formats.INSTANCE.pct(1.0))
                        && setNow.zoneAt(going * (1 + hair)) != setNow.zoneAt(going * (1 - hair)) && PolicyBench.datesDiffer(tied, going * (1 + hair), going * (1 - hair))
                        && setNow.zoneAt(bindsAt * (1 - hair)) != setNow.zoneAt(bindsAt * (1 + hair)) && PolicyBench.datesDiffer(tied, bindsAt * (1 - hair), bindsAt * (1 + hair)));
        double[] shareOnly = null, sameAll = null;
        for (int k = 0; k < 35_000 && (shareOnly == null || sameAll == null); k++) {
            double lo = (.3 + k * 1e-5) * going, c = lo + 1e-5 * going;
            boolean sameMoney = Money.moneyFull(lo).equals(Money.moneyFull(c)), sameZone = setNow.zoneAt(lo) == setNow.zoneAt(c);
            boolean sameShares = Formats.INSTANCE.pct(setNow.overGoing(lo)).equals(Formats.INSTANCE.pct(setNow.overGoing(c)))
                    && Formats.INSTANCE.pct(setNow.overAverage(lo)).equals(Formats.INSTANCE.pct(setNow.overAverage(c)));
            if (sameMoney && sameZone && !sameShares && shareOnly == null) shareOnly = new double[] {lo, c};
            boolean clear = true;   // nowhere near a rounding edge, in dollars or in either share
            for (double x : new double[] {lo, c})
                for (double r : new double[] {x * 1000, 100 * setNow.overGoing(x), 100 * setNow.overAverage(x)}) clear &= Math.abs(r - Math.floor(r) - .5) > .1;
            if (sameMoney && sameZone && sameShares && clear && sameAll == null) sameAll = new double[] {lo, c};
        }
        double[] so = shareOnly, sa = sameAll;
        out.printf("   the date rule: %s%n", so == null ? "no share-only pair" : Money.moneyFull(so[0]) + " " + Formats.INSTANCE.pct(setNow.overGoing(so[0])) + " / "
                + Formats.INSTANCE.pct(setNow.overAverage(so[0])) + " against " + Money.moneyFull(so[1]) + " " + Formats.INSTANCE.pct(setNow.overGoing(so[1])) + " / "
                + Formats.INSTANCE.pct(setNow.overAverage(so[1])));
        assertTrue("two floors that print the same money in the same zone but a different share name their dates, and two that print the same everywhere do not",
                so != null && sa != null && PolicyBench.datesDiffer(tied, so[1], so[0]) && !PolicyBench.datesDiffer(tied, sa[1], sa[0])
                        && !PolicyBench.datesDiffer(tied, so[0], so[0]));

        FloorView kept = FloorView.of(tied, atMore);
        java.util.List<String[]> keptRows = PolicyBench.floorRows(tied, atMore);
        String[] keptUnder = rowOf(keptRows, "Pay below the minimum");
        PolicyBench.KnobView keptKnob = PolicyBench.wageKnob(tied, atMore), inForceKnob = PolicyBench.wageKnob(tied, tm.getMinimumWage());
        assertTrue("fixture: applied at the average, the floor in force reads the average today, and that job is paid under the floor the month strikes",
                same(tm.cashMinimumWage(), average) && tm.getWage(cheap) < kept.floorNextNow());
        assertTrue("applied at the average and staged at one and a half averages, both settings strike the same floor next month (" + Money.moneyFull(kept.floorNextThen())
                        + "), and the card says those paid under it are unchanged, with no count, no pay row and no falling row",
                kept.nextUnchanged() && kept.floorNextThen() == kept.floorNextNow() && keptUnder != null && "unchanged".equals(keptUnder[2])
                        && rowOf(keptRows, "Below proposed minimum today") == null && rowOf(keptRows, "Workers paid less next month") == null
                        && rowOf(keptRows, "Their average pay next month") == null && rowOf(keptRows, "Falling pay limited by the minimum") == null);
        assertTrue("...and the knob stands at that floor staged and unstaged (" + Money.moneyFull(kept.held()) + "), not at the average the floor in force reads today",
                keptKnob.at() == kept.held() && inForceKnob.at() == kept.heldNow() && keptKnob.at() == inForceKnob.at() && keptKnob.zone().equals(inForceKnob.zone())
                        && inForceKnob.at() < .8 * tm.cashMinimumWage());
        quietly(() -> tied.simulateMonths(1));
        double struck = tm.cashMinimumWage();
        assertTrue("tied, played: the month struck the floor where the preview put it, at " + Formats.INSTANCE.pct(LabourMarket.MAX_TIE_SHARE) + " of the average (REV-WGB1)",
                same(tv.floorNextThen(), struck) && same(tv.floorNextThen(), LabourMarket.MAX_TIE_SHARE * average) && tv.floorNextThen() < .8 * tv.staged());
        assertTrue("...and the line under the floor says so",
                ("Maximum target " + Formats.INSTANCE.pct(LabourMarket.MAX_TIE_SHARE) + " of average pay · Minimum wage " + Money.moneyFull(tv.floorNextThen())
                        + " from next month").equals(tv.tieWords(Money::moneyFull)));
        double tWorst = 0, tGroup = 0, tPaid = 0;
        boolean tSteps = true;
        for (JobType j : jobs) {
            int i = j.ordinal();
            double then = tm.getWage(j);
            tSteps &= same(then, tm.wageStep(tToday[i], tm.marketTarget(j), tv.floorNextThen()));
            tWorst = Math.max(tWorst, apart(tPred[i], then));
            if (filled[i] > 0 && tToday[i] < struck) {
                tGroup += filled[i];
                tPaid += filled[i] * then;
            }
        }
        out.printf("   tied, played: the furthest wage next month %.4f%% from the month's%n", 100 * tWorst);
        assertTrue("...every job's wage the step toward the month's own target at the previewed floor, so within HOLD_TOLERANCE of the preview, posts or none;"
                        + " today's group is those paid under the struck floor (that job), paid it",
                tSteps && tWorst <= HOLD_TOLERANCE && tGroup > 0 && same(tv.liftedNext(), tGroup) && same(tGroup, filled[cheap.ordinal()])
                        && same(tv.liftedPayNext() * tv.liftedNext(), tPaid) && same(tv.liftedPayNext(), tv.floorNextThen()));
    }

    /* ============================ 8. THE FUND'S WITHDRAWAL (0.7.48) ============================ */

    static void theWithdrawal(Game g) {
        out.println("\n--- 8. the fund's withdrawal: next month's due, and a year on earning nothing ---");
        // RB1: a pay-in the rule can place - past the room its caps leave (the share bids' and the bond bids'), cash is idle and is
        // withdrawn at IDLE_TRANSFER_SHARE, which the idle case below is about: 100,000 when the fund's cash with it fits the room,
        // else half the room that is left.
        double left = Math.max(0, g.getExchange().fundShareRoom() + g.getBondMarket().fundBondRoom(g.getMonth())
                - Math.max(0, g.getFund().getCash()));
        double payIn = 100_000 <= left ? 100_000 : left / 2;
        g.setCashForTest(g.getCash() + payIn);
        quietly(() -> g.fundPayIn(payIn));
        quietly(() -> g.setFundWithdrawal(3 * TreasuryFund.WITHDRAWAL_STEP));
        TreasuryFund fund = g.getFund();
        assertTrue("fixture: a fund of cash alone, three steps a month, its year-end dial at nothing, none of its cash idle",
                payIn > 0 && g.fundIdleCash() == 0
                && fund.getCash() > 0 && g.fundSharesValue() == 0 && g.fundBondsValue() == 0 && g.fundPreferredValue() == 0
                && g.fundWarrantsValue() == 0 && fund.getWithdrawalSteps() == 3 && fund.getDial() == 0);
        PolicyPreview.Withdrawal w = PolicyPreview.fundWithdrawalAt(g, g.getFundWithdrawal());
        boolean asTheModel = w.due() == g.fundTransferDue();
        quietly(g::toggleNextMonth);
        assertTrue("at the withdrawal in force the preview's due is next month's", asTheModel
                && fund.getTransferDue() == w.due() && fund.getTransferPaid() == w.fromCash() && w.toSell() == 0 && w.unpaid() == 0);
        boolean yearOn = true;
        for (int steps : new int[] { 0, TreasuryFund.DEFAULT_WITHDRAWAL_STEPS, 3, TreasuryFund.MAX_WITHDRAWAL_STEPS }) {
            double rate = steps * TreasuryFund.WITHDRAWAL_STEP, value = g.fundValue();
            PolicyPreview.Withdrawal at = PolicyPreview.fundWithdrawalAt(g, rate);
            TreasuryFund bare = new TreasuryFund();
            bare.receive(value);
            bare.setWithdrawal(rate);
            for (int m = 0; m < TreasuryFund.YEAR_MONTHS; m++) bare.payTransfer(bare.getCash(), 2000);
            yearOn &= at.yearOn() == value * Math.pow(1 - rate, TreasuryFund.YEAR_MONTHS)
                    && Math.abs(at.yearOn() - bare.getCash()) <= 1e-12 * value;
        }
        assertTrue("a year on, earning nothing, is the value x (1 - rate)^12 - what twelve of its withdrawals leave", yearOn);

        // ---- RB1: cash paid in past the rooms is idle, and is withdrawn at the larger of the dial and IDLE_TRANSFER_SHARE ----
        double roomsNow = g.getExchange().fundShareRoom() + g.getBondMarket().fundBondRoom(g.getMonth());
        assertTrue("fixture: the rule's rooms are a finite number", Double.isFinite(roomsNow) && roomsNow >= 0);
        double more = 4 * roomsNow + payIn;
        g.setCashForTest(g.getCash() + more);
        quietly(() -> g.fundPayIn(more));
        // FS17: the fund's value beside its idle cash was read as the rooms left it (an Observation: with no room and no reserve every pound of cash is
        // idle). A share order is put by hand, half the first pay-in, and waits for the step: the cash it reserves is the fund's own and is not idle
        // (TreasuryFund.handReserve()), the rest of the pay-in, past the rooms, is. The order is cancelled when the section is done.
        final double hand = payIn / 2;
        quietly(() -> g.fundBuyShares(0, hand));
        assertTrue("fixture: a share order by hand waits and reserves some of the fund's cash", fund.handReserve() > 0);
        double idle = g.fundIdleCash(), whole = g.fundValue();
        assertTrue("paying in past the rooms creates idle cash", idle > 0);
        assertTrue("fixture: the fund has active value beside its idle cash", idle < whole);
        PolicyPreview.Withdrawal inForce = PolicyPreview.fundWithdrawalAt(g, g.getFundWithdrawal());
        assertTrue("with idle cash the preview's due is the city's, and the model's on the idle cash it holds",
                inForce.due() == g.fundTransferDue()
                && g.fundTransferDue() == TreasuryFund.dueAt(fund.getWithdrawalSteps(), whole, idle)
                && g.fundTransferDue() > TreasuryFund.dueAt(fund.getWithdrawalSteps(), whole, 0)
                && g.fundTransferFromIdleDue() == TreasuryFund.idlePartAt(fund.getWithdrawalSteps(), whole, idle));
        boolean idleYear = true, idleDue = true;
        for (int steps : new int[] { 0, TreasuryFund.DEFAULT_WITHDRAWAL_STEPS, 3, TreasuryFund.MAX_WITHDRAWAL_STEPS }) {
            double rate = steps * TreasuryFund.WITHDRAWAL_STEP, wi = steps * TreasuryFund.WITHDRAWAL_STEP;
            double i = Math.min(idle, whole), r = steps > 0 ? Math.max(wi, TreasuryFund.IDLE_TRANSFER_SHARE) : 0;
            PolicyPreview.Withdrawal at = PolicyPreview.fundWithdrawalAt(g, rate);
            TreasuryFund bare = new TreasuryFund();
            bare.receive(whole);
            bare.setWithdrawal(rate);
            double iLeft = i;
            for (int m = 0; m < TreasuryFund.YEAR_MONTHS; m++) {
                bare.payTransfer(bare.getCash(), iLeft, 2000);
                iLeft *= 1 - r;
            }
            idleDue &= at.due() == TreasuryFund.dueAt(steps, whole, idle);
            idleYear &= at.yearOn() == (whole - i) * Math.pow(1 - wi, TreasuryFund.YEAR_MONTHS) + i * Math.pow(1 - r, TreasuryFund.YEAR_MONTHS)
                    && Math.abs(at.yearOn() - bare.getCash()) <= 1e-12 * whole;
        }
        assertTrue("with idle cash, at each step of the dial the preview's due is the model's on it", idleDue);
        assertTrue("...and a year on is the invested part x (1 - rate)^12 and the idle x (1 - the larger of rate and the 24th)^12, what twelve withdrawals leave", idleYear);
        quietly(() -> g.fundCancelOrder(0));
    }

    /* ============================ 5. AFTER A LOAD ============================ */

    static void afterALoad(Path root, Game g) {
        out.println("\n--- 5. after a load the take at the city's own policy is the saved month's ---");
        PolicyPreview.TaxTake was = PolicyPreview.taxTake(g, g.getEconomyManager().getTaxPolicy());
        double contributions = g.getEconomyManager().contributionsAt(g.getEconomyManager().getTaxPolicy().getContributionRate());
        double pool = g.getUnemployment().benefitsAt(g.getEconomyManager().getTaxPolicy().getEiBenefitRate());
        quietly(() -> g.saveGame(10, "policypreviewcheck"));
        Game twin = new Game(new GameFiles(root.resolve("city"), root.resolve("city-no-legacy")));
        quietly(() -> twin.loadGameSave(10));
        EconomyManager em = twin.getEconomyManager();
        TaxPolicy live = em.getTaxPolicy();
        PolicyPreview.TaxTake take = PolicyPreview.taxTake(twin, live);
        assertTrue("loaded, the take is the one struck before the save: profit, sales, wage and property",
                near(take.profitTotal() - take.bank(), was.profitTotal() - was.bank()) && near(take.salesTotal(), was.salesTotal())
                && near(take.wageTotal(), was.wageTotal()) && near(take.propertyTotal(), was.propertyTotal()));
        assertTrue("...the bank's next bill", near(take.bank(), was.bank()));
        assertTrue("...the contribution off the wage bill", near(em.contributionsAt(live.getContributionRate()), contributions));
        assertTrue("...and the EI bill on the pool", near(twin.getUnemployment().benefitsAt(live.getEiBenefitRate()), pool));
    }
    /* ============================ 9. ZONING'S BEFORE AND AFTER (0.7.107) ============================ */

    static void zoning(Game g) {
        out.println("\n--- 9. zoning's before and after: staged on a copy, applied, the preview is the model ---");
        LandManager land = g.getLandManager();
        // Ground with forest in it, so the law has something to keep: the city's ground drawn to 80 km2.
        quietly(() -> land.setOwnedSqFt(LandManager.sqFt(80)));
        Zoning live = g.getZoning();
        assertTrue("fixture: the city's ground holds forest, and it has no zone and no law",
                land.getForestSqFt() > 0 && live.isEmpty());
        PolicyPreview.ZoneAt none = PolicyPreview.zoneAt(g, live, Sectors.RESTAURANTS);
        assertTrue("at the city's own zoning a sector's zone is nothing, and the tax moves by nothing",
                none.heldSqFt() == 0 && none.taxRelief() == 0 && PolicyPreview.zoningTaxChange(g, live.copy()) == 0);
        Zoning staged = live.copy();
        staged.set(Sectors.RESTAURANTS, Zoning.Size.KM2, 1, .25);
        staged.setForestLaw(.2, .5);
        PolicyPreview.ZoneAt then = PolicyPreview.zoneAt(g, staged, Sectors.RESTAURANTS);
        PolicyPreview.ForestAt forestThen = PolicyPreview.forestAt(g, staged);
        PolicyPreview.ForestAt forestNow = PolicyPreview.forestAt(g, live);
        assertTrue("the copy is detached: the city holds no zone and keeps no forest, and its decisions are untouched",
                g.getZoning().isEmpty() && land.heldByZones() == 0 && forestNow.protectedSqFt() == 0
                && forestNow.freeForAnyone() == land.getAvailableSqFt());
        int decided = g.getDecisions().entries().size();
        g.setZone(Sectors.RESTAURANTS, Zoning.Size.KM2, 1, .25);
        g.setForestLaw(.2, .5);
        double going = land.getPricePerSqFt(), held = land.heldBy(Sectors.RESTAURANTS);
        assertTrue("applied, the zone holds what the preview said, at the size it said",
                then.heldSqFt() == held && then.sizeSqFt() == land.zoneSizeOf(Sectors.RESTAURANTS) && held > 0
                && g.getDecisions().entries().size() == decided + 2);
        assertTrue("...what that ground would fetch at the going price, and the price given up selling it at the zone's",
                near(then.heldAtGoingPrice(), held * going)
                && near(then.priceGivenUp(), land.priceFor(held) - land.priceFor(held, Sectors.RESTAURANTS)));
        assertTrue("...the forest's three kinds, the wood kept and the wood that may be cut, and the ground free for anyone",
                forestThen.protectedSqFt() == land.getProtectedForestSqFt() && forestThen.workingSqFt() == land.getWorkingForestSqFt()
                && forestThen.openSqFt() == land.getOpenForestSqFt() && forestThen.freeForAnyone() == land.getAvailableSqFt()
                && forestThen.protectedWood() == land.getProtectedWood() && forestThen.cuttableWood() == land.cuttableForest()
                && Math.abs(forestThen.standsForEver() - .2) <= 1e-12);

        // A zone with ground built in it: its relief is the tax un-zoning would raise.
        Sector restaurants = g.getSectors().byKey(Sectors.RESTAURANTS);
        restaurants.addCash(1_000_000);
        g.buildFor(g.getSectorInvestor(Sectors.RESTAURANTS), LongPlaytest.template(g, "Diner"), 3);
        PolicyPreview.ZoneAt built = PolicyPreview.zoneAt(g, g.getZoning(), Sectors.RESTAURANTS);
        Zoning off = g.getZoning().copy();
        off.remove(Sectors.RESTAURANTS);
        double withZone = g.getEconomyManager().getPropertyTaxFor(restaurants);
        double moved = PolicyPreview.zoningTaxChange(g, off);
        g.removeZone(Sectors.RESTAURANTS);
        double without = g.getEconomyManager().getPropertyTaxFor(restaurants);
        out.printf("      the zone's relief a month %s; the preview's move %s, the move applied %s%n",
                Formats.INSTANCE.amount(built.taxRelief()), Formats.INSTANCE.amount(moved), Formats.INSTANCE.amount(without - withZone));
        assertTrue("fixture: three diners stand in the zone, so the zone gives relief", built.usedSqFt() > 0 && built.taxRelief() > 0);
        assertTrue("un-zoning previews the property tax rising by the relief, and applied it does",
                near(moved, built.taxRelief()) && near(without - withZone, built.taxRelief()));
    }

    /* ============================ 10. THE PORT DUES (FR4) ============================ */

    /** FS17: the share of the chain's dry bulk the berths are handed (LandlordPortCheck.handShares()), and the most months the berth is worked for a crew to be hired and a quote struck. */
    static final double PORT_SEA_SHARE = .5;
    static final int PORT_MONTHS = 6;

    /**
     * A city with a Bulk Terminal handed to it, the berths' share in force by hand (LandlordPortCheck.seaHanded()), and months played until its berth has
     * a crew and a bulk quote is struck, the share handed again before each month so the month bills the tonnes. FS17: the played port's tonnes and quote
     * were found in force after three months (an Observation each); they are caused, and the quote is a bounded play that fails the fixture past PORT_MONTHS.
     */
    static Game portCity(String label) {
        Game g = LandlordPortCheck.seaHanded(GameFiles.scratch(label), PORT_SEA_SHARE);
        ham.citybuildersim.sectors.PortDivision division = g.getSectors().freight().portDivision();
        for (int month = 0; month < PORT_MONTHS && !division.isQuoteKnown(Ports.Cargo.DRY_BULK); month++) {
            LandlordPortCheck.handShares(g, PORT_SEA_SHARE);
            quietly(g::toggleNextMonth);
        }
        return g;
    }

    static void portDues() {
        out.println("\n--- 10. the port dues: last month's tonnes at each kind's due, times the dial (FR4) ---");
        // FS17: the played port's tonnes, its quote and its twin were found (an Observation each); the berths are handed their share in force each month
        // the port is worked (portCity()) and again for the month the twins bill, the dial the one thing that differs between them.
        Game one = portCity("policypreview-ports-1"), two = portCity("policypreview-ports-2");
        LandlordPortCheck.handShares(one, PORT_SEA_SHARE);
        LandlordPortCheck.handShares(two, PORT_SEA_SHARE);
        quietly(() -> {
            two.getEconomyManager().getTaxPolicy().setPortDues(2);
            one.toggleNextMonth();
            two.toggleNextMonth();
        });
        EconomyManager em = one.getEconomyManager();
        TaxPolicy live = em.getTaxPolicy();
        ham.citybuildersim.sectors.PortDivision pd = one.getSectors().freight().portDivision();
        ham.citybuildersim.sectors.PortDivision pd2 = two.getSectors().freight().portDivision();
        double share = one.getEducation().getTuitionSubsidy(), dues = pd.getDuesPaid();
        Ports.Cargo bulk = Ports.Cargo.DRY_BULK;
        double[] berths = Ports.berths(one.getBuildingManager());

        boolean berthsMatch = true;
        for (Ports.Cargo kind : Ports.Cargo.values()) berthsMatch &= PolicyPreview.hasBerth(one, kind) == (berths[kind.ordinal()] > 0);
        out.printf("      the city: %,.0f t across the berths last month, D$%,.4fk of dues at the dial %.2f; the twin at %.2f paid %,.4fk%n",
                PolicyPreview.portTonnes(one), dues, live.getPortDues(), two.getEconomyManager().getTaxPolicy().getPortDues(), pd2.getDuesPaid());
        assertTrue("the berth stands at the default dial and each preview berth follows the model",
                live.getPortDues() == TaxPolicy.DEFAULT_PORT_DUES && berths[bulk.ordinal()] > 0 && berthsMatch);
        assertTrue("the port twin applied the dial 2", two.getEconomyManager().getTaxPolicy().getPortDues() == 2);
        assertTrue("fixture: the port carried tonnes", PolicyPreview.portTonnes(one) > 0);
        assertTrue("carried tonnes pay dues at the positive dial", dues > 0 && em.getPortDues() > 0);
        assertTrue("fixture: the port struck a bulk quote", pd.isQuoteKnown(bulk));
        boolean alike = pd2.isQuoteKnown(bulk) && Math.abs(pd2.getCrewQuote(bulk) - pd.getCrewQuote(bulk)) <= 1e-9;
        for (Ports.Cargo kind : Ports.Cargo.values()) {
            alike &= pd2.getTonnes(kind) == pd.getTonnes(kind)
                    && Math.abs(pd2.getDuesRate(kind) - pd.getDuesRate(kind)) <= 1e-12 * Math.max(1e-9, pd.getDuesRate(kind));
        }
        assertTrue("fixture: the port twins have the same trade and crew quote", alike);

        assertTrue("at the city's own dial the dues previewed are the month's, to the bit: Freight's, the treasury's and the accounts'",
                PolicyPreview.portDuesAt(one, live) == dues && dues == em.getPortDues()
                        && dues == em.getNationalAccounts().getPortDues());
        TaxPolicy double2 = live.copy(), none = live.copy();
        double2.setPortDues(2);
        none.setPortDues(0);
        assertTrue("at the dial 2 the dues previewed are twice the month's, and the twin that ran the month at 2 paid them, to the cent",
                PolicyPreview.portDuesAt(one, double2) == 2 * dues);
        assertTrue("the twin at 2 paid the previewed dues",
                near(PolicyPreview.portDuesAt(one, double2), pd2.getDuesPaid())
                        && near(PolicyPreview.portDuesAt(one, double2), two.getEconomyManager().getPortDues()));
        assertTrue("at the dial 0 they are none, and the budget falls by the month's dues",
                PolicyPreview.portDuesAt(one, none) == 0 && near(PolicyPreview.change(one, live, none, share, share), -dues));
        assertTrue("at 2 the budget rises by them, the dues' move alone, and a set that moves no dial moves it by nothing",
                near(PolicyPreview.change(one, live, double2, share, share), dues)
                        && PolicyPreview.change(one, live, live.copy(), share, share) == 0);

        double rate = pd.getDuesRate(bulk);
        assertTrue("a tonne's handling at the city's dial is the division's quote, to the bit; at 2 it is dearer by the kind's default due",
                PolicyPreview.handlingQuoteAt(one, bulk, live) == pd.getQuote(bulk) && rate > 0
                        && Math.abs(PolicyPreview.handlingQuoteAt(one, bulk, double2) - PolicyPreview.handlingQuoteAt(one, bulk, live) - rate) <= 1e-9
                        && Math.abs(PolicyPreview.handlingQuoteAt(one, bulk, none) - pd.getCrewQuote(bulk)) <= 1e-9);
        assertTrue("the twin billed at 2 quotes the preview's handling",
                Math.abs(PolicyPreview.handlingQuoteAt(one, bulk, double2) - pd2.getQuote(bulk)) <= 1e-9);
        TaxPolicy wild = live.copy();
        wild.setPortDues(99);
        boolean top = wild.getPortDues() == TaxPolicy.MAX_PORT_DUES;
        wild.setPortDues(-1);
        assertTrue("the copy's dial clamps as the city's: past the top is the top, below none is none, and the city's own dial stays where it was",
                top && wild.getPortDues() == 0 && live.getPortDues() == TaxPolicy.DEFAULT_PORT_DUES);
    }

    /** The preview of the city's own rules with one of them moved on a copy: the city's rules are never the ones moved. */
    static PolicyPreview.Credit credited(Game g, CreditRules.Dial dial, double value) {
        CreditRules copy = g.getBank().credit().copy();
        copy.set(dial, value);
        return PolicyPreview.creditAt(g, copy);
    }

    /** A home that costs nothing to keep, so that the kernel's GDS and TDS multiples are the stressed payment alone over the rule's share of gross. */
    private static final HomeLoan.Carry NOTHING_TO_KEEP = new HomeLoan.Carry(0, 0, 0, 0, 0);

    /**
     * HO4: what the Policy tab's Bank rules page shows for the card and a first home is the model's own arithmetic at the rules in force, and each
     * rule moves it as the model's does. Every rule is moved on a copy (CreditRules.copy()), so the city's own are checked to be untouched.
     * The loan the preview calls loanToIncome is the kernel's edge (HomeLoan.tier()): a home priced at it is just passed by the binding test.
     */
    static void lendingRules(Game g) {
        out.println("\n--- 11. the lending rules (HO4): the preview's card and first home are the model's, and each rule moves them ---");
        CreditRules.Dial capDial = CreditRules.Dial.CARD_RATE_CAP, minimumDial = CreditRules.Dial.CARD_MINIMUM, stressDial = CreditRules.Dial.STRESS_ADD,
                gdsDial = CreditRules.Dial.GDS, tdsDial = CreditRules.Dial.TDS, downDial = CreditRules.Dial.MIN_DOWN, amortizationDial = CreditRules.Dial.AMORTIZATION;
        Bank bank = g.getBank();
        CreditRules city = bank.credit();
        double policy = g.getDebtManager().getPolicyRate();
        double[] rulesBefore = city.toSave();
        int loggedBefore = g.getDecisions().size();
        double uncapped = bank.householdRate(policy) + Bank.CARD_SPREAD;
        assertTrue("fixture: the city is on the rules the card and the home loan were built on, and its card's price is under both caps",
                Arrays.equals(rulesBefore, new CreditRules().toSave()) && uncapped < Bank.CARD_RATE_CAP && uncapped > capDial.min);

        /* ---- a. at the rules in force the preview is the model ---- */
        PolicyPreview.Credit at = PolicyPreview.creditAt(g, city);
        assertTrue("at the rules in force the card's rate is the bank's, and the share its minimum asks is the arrears line's divisor at the default minimum",
                at.cardRate() == bank.cardRate(policy) && at.cardRate() == uncapped
                        && at.minimumShare() == Bank.minimumShare(at.cardRate(), Bank.CARD_MINIMUM));
        assertTrue("...the first home is bought with the smallest down payment, insured, at CMHC's premium over the default amortization, and the closing tax on top",
                at.down() == HomeLoan.MIN_DOWN && at.insured() && HomeLoan.insured(HomeLoan.MIN_DOWN)
                        && at.premium() == HomeLoan.premiumRate(HomeLoan.MIN_DOWN, HomeLoan.AMORTIZATION_MONTHS)
                        && at.cashAtClosing() == HomeLoan.MIN_DOWN + HomeLoan.CLOSING_TAX);
        assertTrue("...at the bank's insured posted rate, tested at the stress add-on over it, with the TDS room the two shares leave",
                at.mortgageRate() == bank.homeMortgageRate(policy, true)
                        && Math.abs(at.stressRate() - at.mortgageRate() - HomeLoan.STRESS_ADD) <= 1e-12
                        && at.tdsRoom() == HomeLoan.TDS - HomeLoan.GDS && at.tdsRoom() > 0 && at.loanToIncome() > 0);

        /* ---- b. each rule moves it, on a copy ---- */
        PolicyPreview.Credit capped = credited(g, capDial, capDial.min), roomy = credited(g, capDial, capDial.max);
        assertTrue("a cap under the card's price is the card's rate, and the share its minimum asks follows that rate; the home is unmoved",
                capped.cardRate() == capDial.min && capped.minimumShare() == Bank.minimumShare(capDial.min, Bank.CARD_MINIMUM)
                        && capped.loanToIncome() == at.loanToIncome() && capped.mortgageRate() == at.mortgageRate());
        assertTrue("a cap at the dial's top leaves the card's price as it is: the cap never raises a rate",
                roomy.cardRate() == uncapped && roomy.cardRate() == at.cardRate() && roomy.minimumShare() == at.minimumShare());
        PolicyPreview.Credit steep = credited(g, minimumDial, minimumDial.max), slack = credited(g, minimumDial, minimumDial.min);
        assertTrue("the minimum at the dial's top asks the larger of it and the month's interest plus CARD_MIN_PRINCIPAL, which is the top itself under the cap; the rate is unmoved",
                steep.minimumShare() == Math.max(minimumDial.max, at.cardRate() / 12 + Bank.CARD_MIN_PRINCIPAL)
                        && steep.minimumShare() == minimumDial.max && steep.minimumShare() > at.minimumShare() && steep.cardRate() == at.cardRate());
        assertTrue("...and at the dial's floor it asks the interest plus CARD_MIN_PRINCIPAL, the other branch, under what the default minimum asks",
                slack.minimumShare() == Math.max(minimumDial.min, at.cardRate() / 12 + Bank.CARD_MIN_PRINCIPAL)
                        && slack.minimumShare() == at.cardRate() / 12 + Bank.CARD_MIN_PRINCIPAL && slack.minimumShare() <= at.minimumShare());

        double step = stressDial.step;
        PolicyPreview.Credit harder = credited(g, stressDial, stressDial.initial + step), none = credited(g, stressDial, stressDial.min);
        assertTrue("the stress add-on up one step moves the stress rate up by exactly that step and the loan the tests pass strictly down; the contract rate is unmoved",
                Math.abs(harder.stressRate() - (at.stressRate() + step)) <= 1e-12 && harder.mortgageRate() == at.mortgageRate()
                        && harder.loanToIncome() < at.loanToIncome());
        assertTrue("...with no add-on the stress rate is the contract rate and the loan the tests pass is strictly larger",
                stressDial.min == 0 && none.stressRate() == none.mortgageRate() && none.loanToIncome() > at.loanToIncome());

        PolicyPreview.Credit looserGds = credited(g, gdsDial, gdsDial.initial + 2 * gdsDial.step);
        double gdsRatio = (gdsDial.initial + 2 * gdsDial.step) / gdsDial.initial;
        assertTrue("fixture: the GDS moved up is still under the TDS, so the GDS is the binding test in both",
                gdsDial.initial + 2 * gdsDial.step < tdsDial.initial);
        assertTrue("GDS up (TDS above it) moves the loan the tests pass up in the ratio of the two shares, the stressed payment being the same",
                looserGds.loanToIncome() > at.loanToIncome()
                        && Math.abs(looserGds.loanToIncome() / at.loanToIncome() - gdsRatio) <= 1e-12 * gdsRatio
                        && looserGds.stressRate() == at.stressRate() && looserGds.tdsRoom() == Math.max(0, HomeLoan.TDS - (gdsDial.initial + 2 * gdsDial.step)));
        PolicyPreview.Credit gdsOverTds = credited(g, gdsDial, gdsDial.max);
        assertTrue("fixture: the GDS dial reaches over the TDS, where the TDS binds instead",
                gdsDial.max > tdsDial.initial);
        assertTrue("GDS over the TDS no longer moves the loan: the TDS binds, at its ratio to the default GDS, and no TDS room is left",
                Math.abs(gdsOverTds.loanToIncome() / at.loanToIncome() - HomeLoan.TDS / HomeLoan.GDS) <= 1e-12 * HomeLoan.TDS / HomeLoan.GDS
                        && gdsOverTds.tdsRoom() == 0);
        PolicyPreview.Credit tdsUnder = credited(g, tdsDial, tdsDial.min);
        assertTrue("fixture: the TDS dial reaches under the default GDS",
                tdsDial.min < gdsDial.initial);
        assertTrue("TDS set under the GDS: the loan now follows the TDS, at its ratio to the default GDS, strictly under the loan with the TDS above, and no TDS room is left",
                tdsUnder.loanToIncome() < at.loanToIncome()
                        && Math.abs(tdsUnder.loanToIncome() / at.loanToIncome() - tdsDial.min / HomeLoan.GDS) <= 1e-12 * tdsDial.min / HomeLoan.GDS
                        && tdsUnder.tdsRoom() == 0);

        assertTrue("fixture: the minimum down payment dial's top is the line under which a loan is insured, and the amortization dial holds SURCHARGE_PAST_MONTHS",
                downDial.max == HomeLoan.INSURED_BELOW && HomeLoan.SURCHARGE_PAST_MONTHS >= amortizationDial.min
                        && HomeLoan.SURCHARGE_PAST_MONTHS <= amortizationDial.max && HomeLoan.AMORTIZATION_MONTHS > HomeLoan.SURCHARGE_PAST_MONTHS);
        PolicyPreview.Credit twenty = credited(g, downDial, downDial.max);
        assertTrue("a minimum down payment of 20% is bought at 20% down, uninsured, with no premium, at the bank's uninsured rate (which is not the insured one), the closing tax on top",
                twenty.down() == downDial.max && !twenty.insured() && twenty.premium() == 0
                        && twenty.mortgageRate() == bank.homeMortgageRate(policy, false) && bank.homeMortgageRate(policy, false) != bank.homeMortgageRate(policy, true)
                        && twenty.cashAtClosing() == downDial.max + HomeLoan.CLOSING_TAX);
        PolicyPreview.Credit tenth = credited(g, downDial, HomeLoan.DOWN_TIERS[1]);
        assertTrue("a minimum between the two is bought at the first step over it, still insured, at that step's lower premium",
                tenth.down() == HomeLoan.DOWN_TIERS[1] && tenth.insured()
                        && tenth.premium() == HomeLoan.premiumRate(HomeLoan.DOWN_TIERS[1], HomeLoan.AMORTIZATION_MONTHS)
                        && tenth.premium() < at.premium() && tenth.mortgageRate() == at.mortgageRate());
        PolicyPreview.Credit shorter = credited(g, amortizationDial, HomeLoan.SURCHARGE_PAST_MONTHS);
        assertTrue("an amortization of SURCHARGE_PAST_MONTHS has no surcharge on the premium: the model's, and the default's less AMORTIZATION_SURCHARGE",
                shorter.premium() == HomeLoan.premiumRate(HomeLoan.MIN_DOWN, HomeLoan.SURCHARGE_PAST_MONTHS)
                        && Math.abs(shorter.premium() - (at.premium() - HomeLoan.AMORTIZATION_SURCHARGE)) <= 1e-12);
        assertTrue("...and the loan the tests pass is strictly smaller over the shorter amortization",
                shorter.loanToIncome() < at.loanToIncome());
        assertTrue("the preview moved no rule of the city's, and wrote nothing to the decision log: it still reads what it read",
                Arrays.equals(city.toSave(), rulesBefore) && g.getDecisions().size() == loggedBefore
                        && PolicyPreview.creditAt(g, city).equals(at));

        /* ---- c. the loan the preview calls loanToIncome is the kernel's edge, from both sides ---- */
        double gross = 7.3, savings = 5;
        for (CreditRules r : new CreditRules[]{city, city.copy()}) {
            if (r != city) r.set(tdsDial, tdsDial.min);
            String binding = r == city ? "GDS" : "TDS";
            PolicyPreview.Credit shown = PolicyPreview.creditAt(g, r);
            double down = HomeLoan.DOWN_TIERS[r.firstTier()];
            HomeLoan.Tier unit = HomeLoan.tier(new HomeLoan.Buyer(1, 1, 0, 0, savings, HomeLoan.INCOME_SIGMA, HomeLoan.INCOME_SIGMA),
                    new HomeLoan.Offer(1, NOTHING_TO_KEEP), shown.mortgageRate(), down, r);
            HomeLoan.Buyer buyer = new HomeLoan.Buyer(gross, gross, 0, 0, savings, HomeLoan.INCOME_SIGMA, HomeLoan.INCOME_SIGMA);
            double price = shown.loanToIncome() * 12 * gross / unit.loan();
            HomeLoan.Tier on = HomeLoan.tier(buyer, new HomeLoan.Offer(price, NOTHING_TO_KEEP), shown.mortgageRate(), down, r);
            HomeLoan.Tier over = HomeLoan.tier(buyer, new HomeLoan.Offer(price * (1 + 1e-6), NOTHING_TO_KEEP), shown.mortgageRate(), down, r);
            HomeLoan.Tier under = HomeLoan.tier(buyer, new HomeLoan.Offer(price * (1 - 1e-6), NOTHING_TO_KEEP), shown.mortgageRate(), down, r);
            double need = Math.max(on.gdsIncome(), on.tdsIncome());
            assertTrue("with the " + binding + " binding, a home whose loan is the preview's loan to income of a gross a year is just passed by the buyer on that gross (need " + need + ")",
                    Math.abs(need - 1) <= 1e-9 && Math.abs(on.loan() - shown.loanToIncome() * 12 * gross) <= 1e-9 * on.loan()
                            && (r == city ? on.gdsIncome() > on.tdsIncome() : on.tdsIncome() > on.gdsIncome()));
            assertTrue("...a home a millionth dearer is not passed, and a millionth cheaper is passed with room to spare",
                    Math.max(over.gdsIncome(), over.tdsIncome()) > 1 && Math.max(under.gdsIncome(), under.tdsIncome()) < 1);
        }
    }
}
