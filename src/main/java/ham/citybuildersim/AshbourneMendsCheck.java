package ham.citybuildersim;

import ham.citybuildersim.sectors.BusinessServices;
import ham.citybuildersim.sectors.Retail;

import java.util.List;

/**
 * Four small mends from Ashbourne, and the founding year's hunger (ASH3; Jerus's Ashbourne findings 13, 15, 10 and 6,
 * docs/queue/ASH-findings.md, and HG2, HG1's left-over).
 *
 * WHAT THIS HAS TO PROVE, in the order of the sections; each fixture CAUSES its condition on a city of its own
 * (GameFiles.scratch(), never a save slot of his) and asserts against the model's own constants:
 *
 *   1. THE BUYBACK SHOWS THE BANK'S LOSS (finding 13). With the city's paper fair under what the commercial bank carries
 *      it at, the buyback's quote and the central bank's holdings dial each give the bank's loss on the slices they would
 *      take and its capital ratio after, from public getters, and the trade books exactly that loss.
 *
 *   2. A LICENCE WAIT IS ITS SCHOOL'S DEMAND (finding 15). A sector held for want of licences makes the school that
 *      grants them wanted: the need the advice quotes for it is the wait, where it read nothing before.
 *
 *   3. THE ROLLOVER NETS AGAINST THE OPERATING BALANCE (finding 10). A year whose budget is a deficit only by what the
 *      city built nets a maturity against its operating surplus (Game.operatingSurplusOverLastYear()), which is the
 *      surplus with the year's capital spending (HistorySave's "cityCapital") added back; the old reading would net
 *      nothing; and the reading comes back from a save.
 *
 *   4. RETAIL WEIGHS EVERY FORMAT, WITH ITS HEADROOM TO SPARE, AND A SHORT SHELF PRICES ITS SHORTAGE (finding 6).
 *      In a played town, in every month some format's forecast is short, every format is weighed; the shortage is read
 *      as TARGET_HEADROOM says, an order while the shops still have less than it to spare; and a short shelf under a
 *      floor its rising costs lift rises above that floor where it used to catch up to it alone. BOTH SIDES: a shelf
 *      with nothing short catches up to its floor as before.
 *
 *   5. THE FOUNDING YEAR IS FED (HG2). A default-founded town, which goes hungry for want of a shop, has its shelf
 *      holding stock and its households short of it under CityNeeds.HUNGER_YELLOW within FOUNDED_FED_BOUND months: the
 *      gate reads the shop the town goes without by the share of its job (Sector.jobShareAtTheFill()). BOTH SIDES on
 *      the reading: a job no smaller than the nameplate reads the share of the posts, and a town not short reads it too.
 *
 *   5b. THE ORDER THAT CLOSES THE GAP IS ASKED ON ITS OWN (REV-ASH3). The share of the job lifts only the count that
 *      closes the town's gap, so where one stall fails the gate the closing pair can pass: Sector.staffableCount() finds,
 *      for every order, the largest count the gate passes with each count asked, and Retail.plan() orders the pair. And
 *      the money never cuts the pair to the one store the gate refused (the second look): put to Game.consider() under a
 *      borrowing ban with a till for one stall (the slice that carries its interest) and with the bank lending nothing
 *      more (the door's halving), none is built. BOTH SIDES: a worker fewer, the pair fails and the planner holds; with
 *      workers enough that one stall passes, the ban's slice of one is built; a sector with no closing count is unchanged.
 *
 *   5c. EVERY COUNT BUILT PASSES EVERY GATE, EACH ASKED (REV-ASH3's third look). Neither the staffing gate nor the money
 *      is downward-closed, so no count is inferred from a neighbour's answer: put to Game.consider(), an order of 12 whose
 *      staffing gate passes 1 to 4 and 12 and whose money passes 5 to 10 (EP1's bond window, through Game.setOrderGate())
 *      builds none, where the slice cut to a count the staffing gate passed bought 4 that fail their interest; and with
 *      the bank lending nothing more the door's halving holds the window's 10, not the 5 the till pays for. BOTH SIDES:
 *      with the staffing gate passing to the window's top, the window's top is built.
 *
 *   6. THE MONEY AUDIT is exact to the cent in every month every city here played.
 */
public class AshbourneMendsCheck {

    static int fails = 0;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("  %-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        System.out.printf("  %-110s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= Math.max(tol, Math.abs(expected) * tol);
        report(label, ok, String.format("%,.6f against %,.6f", actual, expected));
    }

    /** The most months played from its founding for a default town's shelf to hold stock: HG2's town took 15-17. */
    static final int FOUNDED_FED_BOUND = 10;
    /** The months section 5 plays at most looking for it. */
    static final int FOUNDED_SCAN = 24;
    /** The months section 4's played town is weighed in. */
    static final int FORMATS_MONTHS = 120;
    /** How fast section 4's shelf's stock grows dearer, a month, and how many months it is short. */
    static final double COST_GROWTH = .02;
    static final int SHORT_MONTHS = 6;
    /** The note section 3's city falls due on, as a share of its operating surplus when issued. */
    static final double NOTE_OF_SURPLUS = .5;

    /** Section 3's search for the fewest roads that cost more than its year's surplus stops here. */
    static final long MANY_ROADS = 1_000;

    static final String CONVENIENCE = "Convenience Store", SMALL_GROCERY = "Small Grocery Store";

    static final HungerCheck.Audit audit = new HungerCheck.Audit();

    public static void main(String[] args) {
        HungerCheck.out = System.out;   // HungerCheck's fixtures print through its streams
        HungerCheck.quiet = new java.io.PrintStream(java.io.OutputStream.nullOutputStream());
        buyback();
        licenceWait();
        rollover();
        formats();
        shelf();
        founding();
        closingCount();

        System.out.println("\n--- 6. the money audit is exact to the cent ---");
        report("every month every city here played closed its audit to the cent",
                audit.months > 0 && audit.broken == 0 && audit.missing == 0,
                String.format("%d months, %d broken, %d missing, worst %.3f of the tolerance%s", audit.months, audit.broken,
                        audit.missing, audit.worst, audit.first == null ? "" : "; first " + audit.first));

        System.out.println(fails == 0 ? "\nAshbourneMendsCheck: all passed" : "\nAshbourneMendsCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static BuildingsTemplate template(Game g, String name) { return TreasuryCheck.template(g, name); }

    /** One month of the clock, its audit taken. */
    static void play(Game g) { HungerCheck.play(g, audit, null); }

    /* ======================= 1. the buyback shows the bank's loss ======================= */

    /** How far the policy rate is moved a step looking for the bank's slice to be worth less, or more, than its book carries it at; and the most steps. */
    static final double RATE_STEP = .02;
    static final int MOST_RATE_STEPS = 60;
    /** A cent, in the thousands the model counts in. */
    static final double CENT = 1e-5;
    /** The share of the term paper section 1 sets the central bank's dial to when it buys, and the pace (a share of it a month) it sells back at. */
    static final double DIAL_UP = .3;
    static final double SELL_PACE = .02;

    static void buyback() {
        System.out.println("\n--- 1. the buyback and the holdings dial show the commercial bank's loss and its capital after ---");
        BuybackCheck.out = System.out;
        BuybackCheck.quiet = new java.io.PrintStream(java.io.OutputStream.nullOutputStream());
        Game g = BuybackCheck.playedCity("ash3-buyback");
        Bank bank = g.getBank();
        // Three lines the bank holds a real part of, one for each trade below: a line is sold, then the month turns and it settles.
        Debt lossLine = BuybackCheck.sellToAllHolders(g, 10, false);
        play(g);
        Debt gainLine = BuybackCheck.sellToAllHolders(g, 5, false);
        play(g);
        Debt dialLine = BuybackCheck.sellToAllHolders(g, 20, false);
        play(g);
        boolean held = lossLine != null && gainLine != null && dialLine != null
                && lossLine.bankPrincipal() > 0 && gainLine.bankPrincipal() > 0 && dialLine.bankPrincipal() > 0;
        check("fixture: three lines sold and settled, the bank holding a part of each", held);
        if (!held) return;

        // The bank's own reading of what it carries a face at, from the Debt: no discount unearned on a unit of it is a par one.
        weighBuyback("the paper worth less than the bank carries it", g, lossLine, true);
        weighBuyback("the paper worth more than the bank carries it", g, gainLine, false);

        System.out.println("\n  the holdings dial, a move at the next press read before it and then booked:");
        CentralBank cb = g.getCentralBank();
        refreshBank(g);
        cb.setTargetShare(0);
        Game.HoldingsPlan none = g.holdingsPlan();
        check("no move: the dial at nothing and nothing held, the plan is empty and the getters say nothing of the bank",
                cb.getPaperHeld() == 0 && none.isEmpty() && !none.movesTheBank() && g.bankGainOnHoldingsMove() == 0
                        && g.bankRatioAfterHoldingsMove() == bank.bindingRatio());
        cb.setTargetShare(DIAL_UP);
        weighDial("it buys, at the rates as they stand", g, +1);
        // The rates up until what it pays the bank is under what the bank carries the paper at: the loss the dial gives it.
        DebtManager ledger = g.getDebtManager();
        int steps = 0;
        Game.HoldingsPlan plan = g.holdingsPlan();
        while (!(plan.movesTheBank() && plan.centralBankBuys() && g.bankGainOnHoldingsMove(plan) < 0) && steps++ < MOST_RATE_STEPS) {
            ledger.setPolicyRate(Math.min(DebtManager.MAX_POLICY_RATE, ledger.getPolicyRate() + RATE_STEP));
            g.strikeTheCurve();
            plan = g.holdingsPlan();
        }
        check("fixture: the policy rate put up until the dial buys paper from the bank at a loss to it",
                plan.movesTheBank() && plan.centralBankBuys() && g.bankGainOnHoldingsMove(plan) < 0);
        weighDial("it buys the bank's paper worth less than the bank carries it", g, +1);
        // ...and it sells back, at the pace the player sets: the bank takes paper from it.
        cb.holdingsRules().set(HoldingsRules.Dial.PACE, SELL_PACE);
        cb.setTargetShare(0);
        weighDial("it sells back at a pace, the bank taking the paper", g, -1);
        if (BuybackCheck.fails > 0) {
            fails += BuybackCheck.fails;
            BuybackCheck.fails = 0;
        }
    }

    /** The quote for everything on offer of the piece, at any price. */
    static Buyback.Result quote(Game g, Debt d) { return g.quoteBuyback(d, g.buybackOfferable(d), Double.NaN); }

    /** What the bank is paid for its face of this quote less what its book carries that face at: the discount not yet earned on it comes off the face. */
    static double bankByHand(Debt d, Buyback.Result q) {
        return q.bankPaid() - (q.bankFace() - d.unaccretedOn(Debt.Holder.BANK, q.bankFace()));
    }

    /**
     * A buyback of one line struck at the rates that make the bank's slice worth less (or more) than its book carries it at, and paid. The quote's gain
     * is the price less what the Debt's own figures carry the face at; paying it moves the bank's equity and its booked gain by exactly that, and the
     * book, weighed again as the press weighs it, lands on the ratio the quote gave.
     */
    static void weighBuyback(String label, Game g, Debt d, boolean loss) {
        DebtManager ledger = g.getDebtManager();
        Bank bank = g.getBank();
        int steps = 0;
        Buyback.Result q = quote(g, d);
        while (!(q.bankFace() > 0 && (loss ? bankByHand(d, q) < 0 : bankByHand(d, q) > 0)) && steps++ < MOST_RATE_STEPS) {
            double rate = ledger.getPolicyRate() + (loss ? RATE_STEP : -RATE_STEP);
            ledger.setPolicyRate(Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, rate)));
            g.strikeTheCurve();
            q = quote(g, d);
        }
        refreshBank(g);   // the book as the press has weighed it, so the figures below are the press's to the bit
        q = quote(g, d);
        double ratio0 = bank.bindingRatio();
        double gainQ = g.bankBuybackGain(d, q), ratioQ = g.bankRatioAfterBuyback(d, q);
        double byHand = bankByHand(d, q);
        System.out.printf("   %s: policy rate %.2f%%, the bank gives up %,.1fk of face for %,.1fk (carried at %,.1fk), %s of %,.1fk; its capital %.2f%% -> %.2f%%%n",
                label, ledger.getPolicyRate() * 100, q.bankFace(), q.bankPaid(), q.bankFace() - d.unaccretedOn(Debt.Holder.BANK, q.bankFace()),
                gainQ < 0 ? "a loss" : "a gain", Math.abs(gainQ), ratio0 * 100, ratioQ * 100);
        check("fixture: " + label + " - the bank sells a part of it", q.bankFace() > 0 && q.bankPaid() > 0);
        report(label + ": the quoted gain is " + (loss ? "negative" : "positive"), loss ? gainQ < 0 : gainQ > 0, String.format("%,.6fk", gainQ));
        close(label + ": ...and it is the price less the face less the discount unearned on it, from the Debt's own figures", gainQ, byHand, 1e-12);
        double equity0 = bank.equity(), booked0 = bank.getBuybackGains();
        Buyback.Result deal = g.buyBack(d, g.buybackOfferable(d), Double.NaN);
        check(label + ": the buyback is paid as it was quoted", deal.takenFace() > 0 && deal.bankFace() == q.bankFace() && deal.bankPaid() == q.bankPaid());
        close(label + ": the bank's equity moves by exactly the quote, to the cent", bank.equity() - equity0, gainQ, CENT);
        close(label + ": ...and its booked gain on buybacks by the same", bank.getBuybackGains() - booked0, gainQ, CENT);
        double immediate = bank.bindingRatio();
        refreshBank(g);
        System.out.printf("   %s: its ratio %.4f%% as the sale leaves it, %.4f%% once the book is weighed again (quoted %.4f%%)%n",
                label, immediate * 100, bank.bindingRatio() * 100, ratioQ * 100);
        close(label + ": its capital ratio, the book weighed again as the press does, lands on the ratio quoted", bank.bindingRatio(), ratioQ, 1e-9);
        check(label + ": the quote said something: the ratio after is not the ratio before", ratioQ != ratio0);
    }

    /**
     * The dial's move at the next press, read before it and then booked (Game.openMarketOperation(), which the press runs and which is run here by itself on the
     * city as it stands, so nothing else of the month moves the bank between the reading and the booking): the face the plan names changes hands, the bank's equity
     * and its booked paper gains move by the quoted gain, its unearned discount by the plan's, and the ratio lands where the plan said it would.
     */
    static void weighDial(String label, Game g, int direction) {
        Bank bank = g.getBank();
        CentralBank cb = g.getCentralBank();
        refreshBank(g);
        Game.HoldingsPlan plan = g.holdingsPlan();
        boolean moves = plan.movesTheBank() && (direction > 0) == plan.centralBankBuys();
        check("fixture: " + label + " - the plan moves some of the bank's paper the way the dial says", moves);
        if (!moves) return;
        double gainQ = g.bankGainOnHoldingsMove(plan), ratioQ = g.bankRatioAfterHoldingsMove(plan), ratio0 = bank.bindingRatio();
        System.out.printf("   %s: policy rate %.2f%%, %s %,.1fk of face at %,.1fk, %s of %,.1fk; the bank's capital %.2f%% -> %.2f%%%n",
                label, g.getDebtManager().getPolicyRate() * 100, direction > 0 ? "the bank gives up" : "the bank takes", plan.face(), plan.price(),
                gainQ < 0 ? "a loss" : "a gain", Math.abs(gainQ), ratio0 * 100, ratioQ * 100);
        check(label + ": the getters that read the plan themselves read the same one",
                Double.doubleToLongBits(g.bankGainOnHoldingsMove()) == Double.doubleToLongBits(gainQ)
                        && Double.doubleToLongBits(g.bankRatioAfterHoldingsMove()) == Double.doubleToLongBits(ratioQ));
        double equity0 = bank.equity(), gains0 = bank.getPaperGains(), unearned0 = bank.getUnearnedDiscount(), held0 = cb.getPaperHeld();
        openMarketOperation(g);
        close(label + ": the bank's equity moves by exactly the quoted gain, to the cent", bank.equity() - equity0, gainQ, CENT);
        close(label + ": ...and its paper gains for the month by the same", bank.getPaperGains() - gains0, gainQ, CENT);
        double moved = cb.getPaperHeld() - held0;
        // What the bank cannot give, the central bank takes of the households', the businesses' and the world's: so buying moves its holding by at least the bank's face.
        report(label + ": ...the central bank's holding by the face the plan names" + (direction > 0 ? " (or more: the others' paper)" : ""),
                direction > 0 ? moved >= plan.face() - 1e-9 * Math.max(1, plan.face()) : Math.abs(moved + plan.face()) <= 1e-9 * Math.max(1, plan.face()),
                String.format("%,.6fk against %,.6fk", moved, direction * plan.face()));
        close(label + ": ...and the bank's unearned discount by the plan's", bank.getUnearnedDiscount() - unearned0, -direction * plan.unearned(), 1e-9);
        refreshBank(g);
        close(label + ": its capital ratio, the book weighed again as the press does, lands on the ratio quoted", bank.bindingRatio(), ratioQ, 1e-9);
    }

    /** The press's refresh of the bank's book (Game.refreshBank(), private): the weights, the unearned discount and the book re-read off the paper and the loans. */
    static void refreshBank(Game g) {
        try {
            java.lang.reflect.Method m = Game.class.getDeclaredMethod("refreshBank");
            m.setAccessible(true);
            m.invoke(g);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Game.refreshBank() could not be called", e);
        }
    }

    /** The holdings step of the press (Game.openMarketOperation(), private), run on its own. */
    static void openMarketOperation(Game g) {
        try {
            java.lang.reflect.Method m = Game.class.getDeclaredMethod("openMarketOperation");
            m.setAccessible(true);
            m.invoke(g);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Game.openMarketOperation() could not be called", e);
        }
    }

    /* ======================= 2. a licence wait is its school's demand ======================= */

    /** The degree-holders section 2's town has to enrol in a school above them: many more than the wait, so it is the posts that bind and not the students. */
    static final double GRADUATES = 1000;
    /** What an engineer's licence pays over a diploma, as a multiple: the return that makes the Institute of Technology's students willing (BuildAdviceCheck's controlled return). */
    static final double LICENCE_PREMIUM = 3;
    /** The licences written into the town whose office stands, to move its vacancy under a held answer. */
    static final double LICENCES_WRITTEN = 20;
    static final String OFFICE = "Engineering Services Office";

    /** The town's degree-holders, the engineers' wage and the fees paid, put back (a month rewrites the workforce and may reprice the wage). */
    static void graduates(Game g, JobType licence) {
        g.getPopulationManager().restoreWorkforce((long) (2 * GRADUATES));
        g.getPopulationManager().getSkilledHeads()[WageBand.UNIVERSITY.ordinal()] = GRADUATES;
        g.getLabourMarket().getWages()[licence.ordinal()] = LICENCE_PREMIUM * g.getLabourMarket().getWage(JobType.DIPLOMA);
        g.getEducation().setTuitionSubsidy(1);
    }

    static boolean sameBits(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    static void licenceWait() {
        System.out.println("\n--- 2. a sector waiting on licences makes the school that grants them wanted ---");
        EducationType school = EducationType.ENGINEERING;
        JobType licence = school.licenses();
        Game g = TreasuryCheck.founded("ash3-licence");
        play(g);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 50_000_000L);
        BusinessServices bs = g.getSectors().businessServices();
        PopulationManager pm = g.getPopulationManager();
        BuildingsTemplate office = template(g, OFFICE);
        graduates(g, licence);
        double bar = Game.LICENCE_COVER_TO_OPEN * office.getLicensedPosts();

        check("fixture: the town holds no engineer, and the office the sector would open is refused for want of them",
                pm.getLicensed(licence) == 0 && !g.hasLicencesFor(office, 1)
                        && g.buildStack(office, 1, true) == Game.BuildResult.NO_LICENCE);
        check("fixture: no post asks for an engineer, standing or on site, so the school was wanted for nothing before ASH3",
                g.getJobs()[licence.ordinal()] == 0 && g.getBuildingManager().getStacksUnderConstruction().isEmpty());
        double wait = bs.licencesShort(g, licence);
        close("the sector's wait is the office's bar: half its licensed posts, the engineers it would need", wait, bar, 1e-9);
        double come = CityNeeds.wouldCome(g, school);
        report("fixture: more would enrol in the school than the wait, so the posts bind and not the students", come >= bar,
                String.format("%,.1f would come, the wait %,.1f", come, wait));
        double need = BuildAdvice.schoolNeed(g, school, BuildAdvice.NOW);
        close("the school's need the advice quotes IS the licence wait (it read 0 on main: no post stood, so no vacancy)", need, wait, 1e-9);
        close("...and it is what the school would see hired (CityNeeds.hires)", CityNeeds.hires(g, school, 1), wait, 1e-9);
        List<CityNeeds.Need> rows = CityNeeds.measure(g, CityNeeds.PLAIN);
        // Whether that is a ROW is the row's own rule: a class's worth, and FIRST_SCHOOL_SHARE of the smallest school for a first. One office's
        // wait (half its seventy-eight posts) is under a first Institute's thirty percent of 520 seats, so it quotes the need and lists no row.
        double first = CityNeeds.FIRST_SCHOOL_SHARE * CityNeeds.smallestSchool(g, school);
        report("NEEDS YOU reads that need by its own rule: a row exactly when listsSchool() says so", (BuildAdviceCheck.schoolRow(rows, school) != null)
                == CityNeeds.listsSchool(g, school, need, 0), String.format("the need %,.0f, a first school's %,.0f", need, first));

        // BOTH SIDES: the licences held lift the wait, and the school with it, to the licence.
        double[] grant = new double[JobType.values().length];
        grant[licence.ordinal()] = bar - 1;
        pm.addLicences(grant);
        close("one engineer short of the bar, the wait is that one engineer", bs.licencesShort(g, licence), 1, 1e-9);
        close("...and so is the school's need", BuildAdvice.schoolNeed(g, school, BuildAdvice.NOW), 1, 1e-9);
        grant[licence.ordinal()] = 1;
        pm.addLicences(grant);
        close("the bar held, the sector waits on nothing", bs.licencesShort(g, licence), 0, 1e-9);
        close("...and the school's need from this source is 0, as it read before", BuildAdvice.schoolNeed(g, school, BuildAdvice.NOW), 0, 1e-9);
        check("...and the office opens", g.hasLicencesFor(office, 1));

        // The office standing, played a month, its posts counted; the town's graduates put back after the month.
        g.getBuildingManager().addStack(office, 1, true);
        play(g);
        graduates(g, licence);
        double standing = g.getJobs()[licence.ordinal()];
        check("fixture: the office stands with its engineers' posts, more than the licences held for them",
                standing >= office.getJobs(licence) && standing > pm.getLicensed(licence));
        double qualified = pm.getLicensed(licence), vacant = Math.max(0, standing - qualified);
        double leaving = Math.min(qualified, standing) * school.months() * AgeBand.ADULT.monthlyOutflowRate();
        double second = bs.licencesShort(g, licence);
        double hires = CityNeeds.hires(g, school, 1);
        close("a second office waits on the bar again, its first's licences spoken for", second, bar, 1e-9);
        close("the school hires the larger of the standing vacancy and the wait, plus those leaving", hires, Math.max(vacant, second) + leaving, 1e-9);
        report("...not their sum: the practices on site are in both, and a vacancy already counted is not counted twice",
                hires < vacant + second + leaving, String.format("%,.2f against %,.2f", hires, vacant + second + leaving));

        // HELD FIGURES (AP5, AP6): a scope holds the vacancies the wait reads (spareLicences), stamped with the licences among the
        // numbers they were read from; a licence written under it must be read afresh.
        try (WorksValue.Scope held = WorksValue.hold(g)) {
            double warmNeed = BuildAdvice.schoolNeed(g, school, BuildAdvice.NOW), warmWait = bs.licencesShort(g, licence);
            long warmVacancy = pm.getJobVacancy()[licence.ordinal()];
            check("the held answer is warm: the vacancies were read once, and again at the same figures they are the same",
                    held.vacanciesRead > 0 && sameBits(warmNeed, BuildAdvice.schoolNeed(g, school, BuildAdvice.NOW)));
            long reads = held.vacanciesRead;
            double[] more = new double[JobType.values().length];
            more[licence.ordinal()] = LICENCES_WRITTEN;
            pm.addLicences(more);
            double heldNeed = BuildAdvice.schoolNeed(g, school, BuildAdvice.NOW), heldWait = bs.licencesShort(g, licence);
            double bareNeed = WorksValue.bareWhile(() -> BuildAdvice.schoolNeed(g, school, BuildAdvice.NOW));
            double bareWait = WorksValue.bareWhile(() -> bs.licencesShort(g, licence));
            long vacancy = pm.getJobVacancy()[licence.ordinal()];
            report("fixture: the licences written fill posts of the standing office, so a vacancy held from before is stale", vacancy < warmVacancy,
                    String.format("%d vacant before, %d after", warmVacancy, vacancy));
            report("after the licences are written, the held school's need is the bare reading, to the bit", sameBits(heldNeed, bareNeed),
                    String.format("%,.6f against %,.6f", heldNeed, bareNeed));
            report("...and the held wait is the bare wait, to the bit (the written engineers are at work, not spare)", sameBits(heldWait, bareWait),
                    String.format("%,.6f against %,.6f, %,.6f before the write", heldWait, bareWait, warmWait));
            check("...the held vacancies were read afresh: the licences are in the stamp they were read at", held.vacanciesRead > reads);
        }
    }

    /* ======================= 3. the rollover nets against the operating balance ======================= */

    static void rollover() {
        System.out.println("\n--- 3. a year in deficit by what the city built still nets a maturity against its operating surplus ---");
        Game g = TreasuryCheck.founded("ash3-rollover");
        play(g);
        g.getEconomyManager().getTaxPolicy().setIncomeTaxRate(TaxPolicy.MAX_INCOME_TAX);
        for (int i = 0; i < 12 || (g.operatingSurplusOverLastYear() <= 0 && i < 36); i++) play(g);
        double surplus = g.operatingSurplusOverLastYear();
        check("fixture: the town, taxed at the most the model lets it, runs an operating surplus over its year", surplus > 0);
        TreasuryCheck.quietly(() -> g.handleTBillLogic(NOTE_OF_SURPLUS * surplus, 3, Game.BUILD_NOTE_GRANULE));
        Debt note = TreasuryCheck.paper(g, "NOTE", 3, g.getMonth(), false);
        check("fixture: it sells a 3-month note of a part of that surplus", note != null);
        if (note == null) return;
        // The roads: more than the year's whole surplus, so the budget's year is a deficit by them alone.
        BuildingsTemplate road = template(g, "Paved Road");
        double each = g.quoteBuild(road, 1).total, cashBefore = g.getCash();
        // ...the fewest that cost more than twice the surplus, at their own quote (a road's price rises with the order), so a road more or a
        // price the town could not meet is no part of it. Until MKR2 the count was struck from one road's price and a road added on top:
        // three for this town's 455k at 901k each, 3,485k against 3,274k of cash (NEEDS_FUNDING), where two on the town it was written on.
        double twice = 2 * Math.max(surplus, g.surplusOverLastYear());
        long roads = (long) Math.max(1, Math.ceil(twice / each));
        while (g.quoteBuild(road, roads).total <= twice && roads < MANY_ROADS) roads++;
        while (roads > 1 && g.quoteBuild(road, roads - 1).total > twice) roads--;
        g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + road.getLandSqFt() * (double) roads);
        double roadsCost = g.quoteBuild(road, roads).total;
        Game.BuildResult placed = g.buildStack(road, roads, false);
        check(String.format("fixture: it builds roads costing more than its year's surplus (%,d at %,.2fk for %,.2fk of cash, the surplus %,.2fk: %s)",
                roads, roadsCost, cashBefore, surplus, placed), placed == Game.BuildResult.SUCCESS);
        g.setRolloverMode(Rollover.Mode.SAME_STRUCTURE);
        for (int waited = 0; !(note.principalDueNextMonth() > 0) && waited < 3; waited++) play(g);
        check("fixture: the note falls due next month", note.principalDueNextMonth() > 0);

        Rollover.Plan p = g.rolloverPlan();
        double budget = g.surplusOverLastYear(), operating = g.operatingSurplusOverLastYear();
        double[] capital = g.getHistorySave().aligned("cityCapital");
        double capitalYear = 0;
        for (int i = Math.max(0, capital.length - Rollover.NETTING_MONTHS); i < capital.length; i++)
            if (!Double.isNaN(capital[i])) capitalYear += capital[i];
        System.out.printf("   m%d: falls due %,.2fk; the budget's year %,.2fk, its capital spending %,.2fk, the operating year %,.2fk; nets %,.2fk%n",
                g.getMonth(), p.due(), budget, capitalYear, operating, p.netted());
        check("fixture: the budget's year is a deficit", budget < 0);
        check("...by what the city built: its operating year is a surplus", operating > 0);
        close("the operating year is the budget's with the year's capital spending added back", operating, budget + capitalYear, 1e-9);
        close("the rollover reads the operating year", p.surplus(), operating, 1e-12);
        close("it nets the operating surplus not used yet, capped by the cash and what falls due", p.netted(),
                Rollover.netting(operating, p.used(), p.cash(), p.due()), 1e-9);
        check("...which nets part of the note, or all of it", p.netted() > 0);
        check("...where the budget's year would have netted nothing (the reading before ASH3)",
                Rollover.netting(budget, p.used(), p.cash(), p.due()) == 0);
        play(g);
        close("the press nets what the plan said", g.getRollover().getLastNetted(), p.netted(), 1e-9);

        TreasuryCheck.quietly(() -> g.saveGame(10));
        Game back = new Game(g.getGameFiles());
        TreasuryCheck.quietly(() -> back.loadGame(10));
        close("the operating year comes back from a save (the capital months are saved)", back.operatingSurplusOverLastYear(),
                g.operatingSurplusOverLastYear(), 1e-9);
    }

    /* ======================= 4. Retail weighs every format; a short shelf prices its shortage ======================= */

    static int indexOf(List<BuildingsTemplate> formats, String name) {
        for (int i = 0; i < formats.size(); i++) if (formats.get(i).getName().equals(name)) return i;
        return -1;
    }

    static void formats() {
        System.out.println("\n--- 4a. every format is weighed on one shortage, and ordered with the headroom to spare ---");
        double h = BusinessInvestment.TARGET_HEADROOM;
        check("a forecast the shops can hand over with less than the headroom to spare is short",
                Retail.shortOf(100, 100 * (1 + h) * (1 - 1e-9)));
        check("...and so is one they can hand over exactly (the reading before ASH3 waited for the headroom short)",
                Retail.shortOf(100, 100));
        check("...but not one they can hand over with the headroom to spare", !Retail.shortOf(100, 100 * (1 + h)));
        check("...nor no forecast", !Retail.shortOf(0, 0));

        // The town founded as newGame() founds it grows past its first shops by its fourth year, its builders busy: the Small
        // Grocery Store's longer wait reads a forecast the shops fall short of while the Convenience Store's does not
        // (months 50-57 of the founding, by the ASH3 trace). The default founding plateaus under its one shop.
        Game g = TreasuryCheck.founded("ash3-formats");
        Retail r = g.getSectors().retail();
        BusinessInvestment plans = g.getBusinessInvestment();
        int onlyLonger = 0, csCould = 0, missed = 0, unshortOrdered = 0, aheadWhileShort = 0, inTheHeadroom = 0, months = 0;
        for (int m = 0; m < FORMATS_MONTHS; m++) {
            List<BuildingsTemplate> formats = g.getBuildingManager().getTemplatesBySector(r.key());
            int cs = indexOf(formats, CONVENIENCE), sgs = indexOf(formats, SMALL_GROCERY);
            if (cs >= 0 && sgs >= 0 && g.getHouseholdBalance() != null) {
                months++;
                double[] f = r.forecasts(plans, g, formats);
                double supply = r.plannedSupply();
                boolean anyShort = false, shortByTheOldReading = false;
                for (double x : f) {
                    if (Retail.shortOf(x, supply)) anyShort = true;
                    if (x > supply * (1 + h)) shortByTheOldReading = true;
                }
                BusinessInvestment.Decision d = r.plan(plans, g);
                boolean ahead = !d.build && d.heldForStaff == null && !d.landBlocked;
                if (anyShort == ahead) aheadWhileShort++;
                if (d.build && !Retail.shortOf(f[indexOf(formats, d.template.getName())], supply)) unshortOrdered++;
                if (d.build && !shortByTheOldReading) inTheHeadroom++;
                if (Retail.shortOf(f[sgs], supply) && !Retail.shortOf(f[cs], supply)) {
                    onlyLonger++;
                    if (r.staffing(formats.get(cs)).passes()) {
                        csCould++;
                        if (!d.build) missed++;
                    }
                }
            }
            play(g);
        }
        System.out.printf("   %d months: %d with only the longer wait short, %d of them a Convenience Store the city could staff;"
                + " %d orders of a format whose own forecast was covered; %d orders inside the headroom%n",
                months, onlyLonger, csCould, unshortOrdered, inTheHeadroom);
        check("fixture: the town has months when the Small Grocery Store's forecast is short and the Convenience Store's is not",
                onlyLonger > 0);
        check("fixture: ...in some of them the city could staff a Convenience Store", csCould > 0);
        report("in every such month a shop is ordered", missed == 0, missed + " missed");
        check("the Convenience Store is weighed on the town's shortage: it is ordered in a month its own shorter wait reads none"
                + " (before ASH3 a format whose own forecast was covered was never looked at)", unshortOrdered > 0);
        report("the planner reads the shops ahead exactly in the months no format's forecast is short", aheadWhileShort == 0,
                aheadWhileShort + " months against it");
        check("the headroom is kept: shops are ordered in months the shops would hand over within TARGET_HEADROOM of every"
                + " forecast (before ASH3 the planner waited for a forecast past it)", inTheHeadroom > 0);
    }

    static void shelf() {
        System.out.println("\n--- 4b. a short shelf under a rising floor prices its shortage ---");
        for (boolean shortShelf : new boolean[] { true, false }) {
            Game g = TreasuryCheck.founded(shortShelf ? "ash3-shelf-short" : "ash3-shelf-slack");
            Retail r = g.getSectors().retail();
            double c0 = 2 * r.getOpeningSellPrice() / Retail.RETAIL_MARKUP;   // cost-plus binds: the floor is twice the opening
            r.setStoreSellPrice(.99 * c0 * Retail.RETAIL_MARKUP);
            boolean above = true, asBefore = true;
            double first = 0;
            for (int k = 1; k <= SHORT_MONTHS; k++) {
                double cost = c0 * Math.pow(1 + COST_GROWTH, k), floor = cost * Retail.RETAIL_MARKUP;
                double p = r.getStoreSellPrice(), e = r.getExpectedMonthly();
                // Short: the clearing price past the cap; slack: under the floor.
                r.repriceShelf(cost, shortShelf ? 2 * Retail.CLEARING_CAP * floor : floor / 2);
                double now = r.getStoreSellPrice();
                if (k == 1) first = now / r.getFloorPrice();
                if (!(now > r.getFloorPrice())) above = false;
                if (p < floor && Math.abs(now - (p + (floor * (1 + e) - p) * Retail.FLOOR_CATCH_UP)) > 1e-12 * floor) asBefore = false;
            }
            if (shortShelf) {
                report("a short shelf under a floor its costs lift rises above the floor at its first reprice", first > 1,
                        String.format("%.4f of the floor", first));
                check("...and stays above it every month it is short", above);
            } else {
                report("BOTH SIDES: a shelf with nothing short under its floor catches up FLOOR_CATCH_UP of the gap, as before",
                        asBefore, String.format("%.4f of the floor after the first", first));
            }
        }
    }

    /* ======================= 5. the founding year is fed ======================= */

    static void founding() {
        System.out.println("\n--- 5. a default-founded town is fed from a shelf within FOUNDED_FED_BOUND months ---");
        Game g = HungerCheck.found("ash3-founding", Founding.defaults());
        Retail r = g.getSectors().retail();
        BuildingsTemplate cs = template(g, CONVENIENCE);
        int firstPass = -1, ordered = -1, fed = -1;
        boolean hungry = false, jobRead = false;
        String atPass = "";
        for (int m = 1; m <= FOUNDED_SCAN && fed < 0; m++) {
            if (firstPass < 0 && cs != null && r.townGoesShort()) {
                Sector.Staffing s = r.staffing(cs);
                if (s.passes()) {
                    firstPass = m;
                    PopulationManager people = g.getPopulationManager();
                    double gap = r.basketsShort();
                    jobRead = gap < cs.getCoverage() * Sector.MIN_STAFFABLE_TO_ORDER && s.shareNow < Sector.MIN_STAFFABLE_TO_ORDER;
                    atPass = String.format("month %d: %d posts for %d people, %,.0f baskets short against its %d, share %.2f (now %.2f)",
                            m, people.getTotalJobs(), people.getPopulation(), gap, cs.getCoverage(), s.share, s.shareNow);
                }
            }
            play(g);
            if (ordered < 0 && HungerCheck.retailBuildings(g) > 0) ordered = m;
            HouseholdBalance hh = g.getHouseholdBalance();
            if (hh.getHungerShortOfStock() >= CityNeeds.HUNGER_YELLOW) hungry = true;
            if (hungry && r.getProductsSold() > 0 && hh.getHungerShortOfStock() < CityNeeds.HUNGER_YELLOW) fed = m;
        }
        System.out.println("   the gate first passed a Convenience Store at " + atPass + "; ordered after month " + ordered
                + ", fed after month " + fed);
        check("fixture: the founding's town goes hungry for want of a shelf", hungry);
        check("the gate passes the shop the town goes without while its job is less than its nameplate and the spare workers"
                + " alone could not staff it: it reads the share of the job", firstPass > 0 && jobRead);
        report("the town is fed from a shelf within FOUNDED_FED_BOUND months of its founding", fed > 0 && fed <= FOUNDED_FED_BOUND,
                "fed after month " + fed + " of " + FOUNDED_FED_BOUND);

        // BOTH SIDES on the reading itself, on the model's own function.
        if (cs != null) {
            double n = cs.getCoverage(), gap = r.basketsShort();
            System.out.printf("   now: %,.0f baskets short%n", gap);
            close("a town not short reads the share of the posts", r.jobShareAtTheFill(cs, 1, .2), gap > 0 ? r.jobShareAtTheFill(cs, 1, .2) : .2, 0);
        }
        Game fresh = HungerCheck.found("ash3-founding-sides", Founding.defaults());
        for (int m = 0; m < 3 && !fresh.getSectors().retail().townGoesShort(); m++) play(fresh);
        Retail fr = fresh.getSectors().retail();
        BuildingsTemplate fcs = template(fresh, CONVENIENCE);
        double gap = fr.basketsShort();
        check("fixture: a young town short of shops", gap > 0 && fcs != null && gap < fcs.getCoverage());
        if (gap > 0 && fcs != null) {
            double n = fcs.getCoverage();
            close("a share of the posts whose nameplate just closes the gap does all of the job", fr.jobShareAtTheFill(fcs, 1, gap / n), 1, 1e-12);
            close("...half of it, half the job", fr.jobShareAtTheFill(fcs, 1, gap / n / 2), .5, 1e-12);
            close("...and a fill past it no more than all of it", fr.jobShareAtTheFill(fcs, 1, .9), 1, 0);
            long units = (long) Math.ceil(gap / n) + 1;
            close("an order whose nameplate is no more than the gap's... (here a count past it) reads its job as its nameplate",
                    fr.jobShareAtTheFill(fcs, units, .3), Math.min(1, .3 * n * units / Math.min(gap, n * units)), 1e-12);
        }
    }

    /* ======================= 5b. the order that closes the gap is asked on its own (REV-ASH3) ======================= */

    /** Section 5b's stall's nameplate as a share of the town's gap: under it, so two stalls close it. */
    static final double STALL_OF_GAP = .95;
    /** The most diploma workers section 5b adds to its town looking for one stall failing the gate and the closing pair passing. */
    static final int MOST_WORKERS_ADDED = 60;
    /** How far past the closing count section 5b's orders are counted, each against every count asked one by one. */
    static final int ORDERS_PAST_CLOSING = 3;

    /** The most baskets any shop format's forecast wants (Retail.forecasts()): none until the households have shopped. */
    static double mostForecast(Game g, Retail r) {
        double most = 0;
        for (double f : r.forecasts(g.getBusinessInvestment(), g, g.getBuildingManager().getTemplatesBySector(r.key())))
            most = Math.max(most, f);
        return most;
    }

    /** The largest count up to `wanted` the gate passes, every count asked: what staffableCount() must find. */
    static long everyCount(Sector s, BuildingsTemplate t, long wanted) {
        long most = 0;
        for (long n = 1; n <= wanted; n++) if (s.staffing(t, n).passes()) most = n;
        return most;
    }

    /** The planner asked with `stall` the town's one shop format; the town's own formats put back after. */
    static BusinessInvestment.Decision planWithOnly(Game g, Retail r, BuildingsTemplate stall) {
        List<BuildingsTemplate> all = g.getBuildingManager().getTemplates();
        List<BuildingsTemplate> kept = new java.util.ArrayList<>(all);
        all.removeIf(t -> t.getSector().equals(r.key()) && t.getCoverage() > 0);
        all.add(stall);
        try {
            return r.plan(g.getBusinessInvestment(), g);
        } finally {
            all.clear();
            all.addAll(kept);
        }
    }

    /** The stalls' till, in stalls at the door: one paid for and not the pair. */
    static final double TILL_STALLS = 1.5;
    /** The months of the borrowing ban section 5b puts the shops under. */
    static final int BAN_MONTHS = 12;
    /** What section 5b's stall earns on its cost, as a multiple of what a Convenience Store earns on its own: enough to carry its interest. */
    static final double STALL_EARNS = 2;

    /** The template's buildings, standing and on site. */
    static long builtOf(Game g, BuildingsTemplate t) {
        long n = 0;
        for (BuildingsStacks s : g.getBuildingManager().getSectorStacks(t.getSector()))
            if (s.getBuilding() == t) n += s.getQuantity() + s.getUnderConstruction();
        return n;
    }

    /** What reaches the shops' till before the door on an order of n: the register's raise and what they hold abroad (as OrderDoorCheck's). */
    static double brings(Game g, BuildingsTemplate t, long n) {
        return OrderDoorCheck.raise(g, t.getSector(), g.getBusinessInvestment().getCostOf(t, n))
                + g.getEconomyManager().getForeignAssets(t.getSector());
    }

    /**
     * The planner's pair put to Game.consider() as the month puts it, with a till that pays for TILL_STALLS stalls at the
     * door: under a borrowing ban, where the slice that carries its interest is the one its own cash buys, and with the
     * bank's capital rule letting no borrower's debt grow, where the door halves the order it will not lend for. One stall
     * fails the gate, so neither may build it: what is built is counted.
     */
    static void moneyCuts(Game g, Retail r, BuildingsTemplate cs, BuildingsTemplate stall, BusinessInvestment.Decision d,
                          int added, java.util.function.IntConsumer addWorkers) {
        String shop = stall.getSector();
        EconomyManager em = g.getEconomyManager();
        BusinessDebtManager credit = em.getBusinessDebtManager();
        BusinessInvestment bi = g.getBusinessInvestment();
        // The stall priced at its nameplate's share of a store, and the shelf priced so it earns STALL_EARNS times what the
        // store earns on its cost (the staffing gate reads neither): a one-post stall of 11 baskets otherwise loses its wage.
        double share = stall.getCoverage() / (double) cs.getCoverage(), storeEarns = bi.estimatedMonthlyProfit(shop, cs) / bi.getCostOf(cs, 1);
        stall.setCashCost(cs.getCashCost() * share).setConstructionPoints((int) Math.max(1, Math.round(cs.getConstructionPoints() * share)))
                .setConstructionMaterials((int) Math.round(cs.getConstructionMaterials() * share)).setLandSqFt(cs.getLandSqFt() * share);
        double price = r.getStoreSellPrice(), at = bi.estimatedMonthlyProfit(shop, stall);
        r.setStoreSellPrice(price * 2);
        double perPrice = (bi.estimatedMonthlyProfit(shop, stall) - at) / price;   // the profit's slope in the price
        r.setStoreSellPrice(price + (STALL_EARNS * storeEarns * bi.getCostOf(stall, 1) - at) / perPrice);
        System.out.printf("   the stall costs %.4f and earns %.4f a month at a shelf price of %.4f (the store %.4f on %.4f)%n",
                bi.getCostOf(stall, 1), bi.estimatedMonthlyProfit(shop, stall), r.getStoreSellPrice(), bi.estimatedMonthlyProfit(shop, cs), bi.getCostOf(cs, 1));
        check("fixture: the stall is gated the same, one failing and the pair passing", !r.staffing(stall, 1).passes() && r.staffing(stall, d.closes).passes());
        List<BuildingsTemplate> all = g.getBuildingManager().getTemplates();
        all.add(stall);
        try {
            OrderDoorCheck.buyGround(g, stall, d.quantity);
            double one = OrderDoorCheck.door(g, stall, 1), order = OrderDoorCheck.door(g, stall, d.quantity);
            check("fixture: ground for the pair", OrderDoorCheck.ground(g, stall, d.quantity));

            java.util.Map<String, Integer> counts = new java.util.HashMap<>(credit.getRestructureCounts()),
                    blocked = new java.util.HashMap<>(credit.getBlockedMonthsAll()), banned = new java.util.HashMap<>(blocked);
            banned.put(shop, BAN_MONTHS);
            // ...its holdings abroad brought home first (OutwardInvestment.recall()), so the till is what it is set to.
            g.getOutwardInvestment().recall(shop, em.getForeignAssets(shop), em);
            credit.restoreCreditRecord(counts, banned);
            em.setSectorCash(shop, Math.max(0, TILL_STALLS * one - brings(g, stall, d.quantity)));
            long before = builtOf(g, stall);
            OrderDoorCheck.consider(g, d);
            String line = g.getLastInvestment(shop);
            credit.restoreCreditRecord(counts, blocked);
            System.out.printf("   one stall at the door %.4f, the pair %.4f; banned: \"%s\"%n", one, order, line);
            report("under a borrowing ban the slice its till pays for is one stall, the gate's refusal: none is built",
                    builtOf(g, stall) == before && line.startsWith("Declined") && line.contains(d.closes + " that close the town's gap"),
                    (builtOf(g, stall) - before) + " built");

            credit.setCapitalRule(0, false);
            em.setSectorCash(shop, Math.max(0, TILL_STALLS * one - brings(g, stall, d.quantity)));
            before = builtOf(g, stall);
            OrderDoorCheck.consider(g, d);
            line = g.getLastInvestment(shop);
            System.out.printf("   the bank lets no debt grow: \"%s\"%n", line);
            report("with the bank lending nothing more the door's halving holds the pair, not one stall the gate refused: none is built",
                    builtOf(g, stall) == before && line.startsWith("Holding: the lender would not finance"),
                    (builtOf(g, stall) - before) + " built");

            // BOTH SIDES: workers enough that one stall passes on its own, and the slice of one the ban leaves is built.
            int more = added;
            while (more < MOST_WORKERS_ADDED && !r.staffing(stall, 1).passes()) addWorkers.accept(++more);
            BusinessInvestment.Decision passing = planWithOnly(g, r, stall);
            boolean premise = r.staffing(stall, 1).passes() && passing.build && passing.template == stall && passing.staffs(1);
            g.getOutwardInvestment().recall(shop, em.getForeignAssets(shop), em);
            credit.restoreCreditRecord(counts, banned);
            em.setSectorCash(shop, Math.max(0, TILL_STALLS * one - brings(g, stall, passing.quantity)));
            before = builtOf(g, stall);
            OrderDoorCheck.consider(g, passing);
            line = g.getLastInvestment(shop);
            credit.restoreCreditRecord(counts, blocked);
            System.out.printf("   %d diploma workers added, one stall at %.3f; banned: \"%s\"%n", more, r.staffing(stall, 1).share, line);
            report("BOTH SIDES: with workers enough that one stall passes on its own, the ban's slice of one is built",
                    premise && builtOf(g, stall) - before == 1 && line.startsWith("Built 1 "), (builtOf(g, stall) - before) + " built");
        } catch (Exception e) {
            report("the order is put to Game.consider()", false, e.toString());
        } finally {
            all.remove(stall);
        }
    }

    /* ============ 5c. a bond's window under the closing count: every count built passes every gate (REV-ASH3's third look) ============ */

    /** Section 5c's order, its closing count (the review's case: EP1's window under a shop's closing count). */
    static final int WINDOW_CLOSES = 12;
    /** ...the counts under it its staffing gate passes, from one; and the window a bond opens above them, its interest carried from WINDOW_FROM to WINDOW_TO (EP1's month 1226: 1 to 4 failing, 5 to 10 passing). */
    static final int WINDOW_STAFFED = 4, WINDOW_FROM = 5, WINDOW_TO = 10;
    /** How many times its whole cost the window's gate strikes a count outside the window on: nothing a stall earns carries that. */
    static final double WINDOW_DEARER = 1e6;
    /** Where the door fixture's window opens: the first count beyond what the till buys. */
    static final int HALVING_FROM = 6;

    /**
     * EP1's window by count, through the seam the game has for another money rule (Game.setOrderGate();
     * OrderSearchCheck.windowGate() makes it of a till and a bank's room): a count from `from` to `to` is struck on
     * nothing, as a bond's cheaper rate makes of it, every other on WINDOW_DEARER times its whole cost. Each count is known by
     * its cost, read when the gate is asked.
     */
    static ham.citybuildersim.sectors.SpreadPlanner.MoneyGate windowGate(BusinessInvestment bi, BuildingsTemplate t, long from, long to) {
        return new ham.citybuildersim.sectors.SpreadPlanner.MoneyGate() {
            @Override public double testedOn(double cost, double cash) {
                for (long n = from; n <= to; n++) {
                    double at = bi.getCostOf(t, n);
                    if (Math.abs(cost - at) <= 1e-9 * Math.max(1, at)) return 0;
                }
                return Math.max(0, cost) * WINDOW_DEARER;
            }
            @Override public String words() { return "a bond's window, counts " + from + " to " + to; }
        };
    }

    /**
     * The review's case put to Game.consider(): an order of WINDOW_CLOSES stalls whose staffing gate (the planner's,
     * BusinessInvestment.Decision.withStaffingWindow(), here passing 1 to WINDOW_STAFFED and the closing count) and whose money
     * (windowGate()) agree on no count under the order. With a till for the whole order none is built, where cutting the
     * window's 10 to a count the staffing gate passed bought 4 that fail their interest; with the window opening at
     * HALVING_FROM, the bank lending nothing more and a till (the order's own raise) for half the window's top, the door's
     * halving holds the window's 10, where halving it bought the 5 that fail their interest. BOTH
     * SIDES: with the staffing gate passing to the window's top and a till for the order, the window's top is built.
     */
    static void bondWindow(Game g, BuildingsTemplate stall) {
        System.out.println("\n--- 5c. a bond's window under the closing count: every count built passes every gate, each asked (REV-ASH3's third look) ---");
        String shop = stall.getSector();
        EconomyManager em = g.getEconomyManager();
        BusinessInvestment bi = g.getBusinessInvestment();
        java.util.function.LongPredicate staffed = n -> n <= WINDOW_STAFFED || n >= WINDOW_CLOSES;
        BusinessInvestment.Decision order = new BusinessInvestment.Decision(shop, stall, WINDOW_CLOSES, "the window's order", true)
                .withStaffingWindow(WINDOW_STAFFED, WINDOW_CLOSES);
        BusinessInvestment.Decision wide = new BusinessInvestment.Decision(shop, stall, WINDOW_CLOSES, "the window's order", true)
                .withStaffingWindow(WINDOW_TO, WINDOW_CLOSES);
        double[] watched = { Double.NaN, Double.NaN };
        Game.Afford[] found = { null };
        List<BuildingsTemplate> all = g.getBuildingManager().getTemplates();
        all.add(stall);
        g.setOrderGate(windowGate(bi, stall, WINDOW_FROM, WINDOW_TO));
        g.watchOrders(new BusinessInvestment.OrderWatch() {
            @Override public void invested(BusinessInvestment.Decision d, double cash, double perUnitProfit, Game.Afford a) {
                watched[0] = cash;
                watched[1] = perUnitProfit;
                found[0] = a;
            }
        });
        try {
            OrderDoorCheck.buyGround(g, stall, WINDOW_CLOSES);
            check("fixture: ground for the window's order", OrderDoorCheck.ground(g, stall, WINDOW_CLOSES));

            // THE CARRYING SLICE: a till that pays for the whole order, so only the gates can say no.
            g.getOutwardInvestment().recall(shop, em.getForeignAssets(shop), em);
            em.setSectorCash(shop, OrderDoorCheck.door(g, stall, WINDOW_CLOSES));
            long before = builtOf(g, stall);
            OrderDoorCheck.consider(g, order);
            String line = g.getLastInvestment(shop);
            double cash = watched[0], profit = watched[1];
            // The window, each count asked on the till and the profit consider() judged the order on (Game.sliceFor() of an
            // order of that many with no staffing gate, which books nothing).
            boolean window = Double.isFinite(cash), gate = order.closes == WINDOW_CLOSES;
            String counts = "";
            for (long n = 1; n <= WINDOW_CLOSES; n++) {
                boolean carries = window && g.sliceFor(new BusinessInvestment.Decision(shop, stall, n, "", true), cash, profit).quantity() == n;
                if (carries != (n >= WINDOW_FROM && n <= WINDOW_TO)) window = false;
                if (order.staffs(n) != staffed.test(n)) gate = false;
                counts += carries ? (order.staffs(n) ? "B" : "m") : (order.staffs(n) ? "s" : ".");
            }
            report("fixture: the money window - 1 to 4 and 11 to 12 fail their interest and 5 to 10 pass, each count asked", window,
                    "1.." + WINDOW_CLOSES + ": " + counts + " (m money only, s staffing only, B both)");
            check("fixture: the order's staffing gate passes 1 to 4 and its closing count of 12, not 5 to 11", gate);
            System.out.printf("   a till for the whole order: \"%s\"%n", line);
            report("put to Game.consider(), none is built: 5 to 10 carry their interest and fail the staffing gate, 1 to 4 the reverse",
                    builtOf(g, stall) == before && found[0] != null && found[0].quantity() == 0 && found[0].unstaffed()
                            && line.startsWith("Declined") && line.contains(WINDOW_CLOSES + " that close the town's gap"),
                    (builtOf(g, stall) - before) + " built");

            // The door cannot borrow and the largest count the till pays for fails its interest.
            // Keep the register from raising enough to pay for an order inside the window.
            g.setOrderGate(windowGate(bi, stall, HALVING_FROM, WINDOW_TO));
            BusinessDebtManager credit = em.getBusinessDebtManager();
            credit.setCapitalRule(0, false);
            long half = WINDOW_TO / 2;
            int listing = Equity.indexOf(shop);
            for (int m = 0; m < Equity.RECORD_MONTHS; m++) g.getEquity().recordMonth(listing, -1, 0);
            g.getOutwardInvestment().recall(shop, em.getForeignAssets(shop), em);
            double[] doorPrices = new double[WINDOW_CLOSES + 1];
            for (int n = 1; n <= WINDOW_CLOSES; n++) doorPrices[n] = OrderDoorCheck.door(g, stall, n);
            em.setSectorCash(shop, (doorPrices[(int) half] + doorPrices[HALVING_FROM]) / 2);
            before = builtOf(g, stall);
            OrderDoorCheck.consider(g, wide);
            line = g.getLastInvestment(shop);
            double till = watched[0];
            int mostCash = 0, mostCashAndInterest = 0;
            for (int n = 1; n <= WINDOW_CLOSES; n++) {
                if (doorPrices[n] > till) continue;
                mostCash = n;
                if (wide.staffs(n) && g.sliceFor(new BusinessInvestment.Decision(shop, stall, n, "", true), till, watched[1])
                        .quantity() == n) mostCashAndInterest = n;
            }
            System.out.printf("   the bank lends nothing more, a till of %.4f judged (%d at the door %.4f, %d %.4f): \"%s\"%n",
                    till, half, doorPrices[(int) half], HALVING_FROM, doorPrices[HALVING_FROM], line);
            check("fixture: the till buys five stalls and no count the money window and staffing gate pass",
                    mostCash == half && mostCashAndInterest == 0 && credit.projectFundingCeiling(shop) == 0);
            report("the quote finds the window's " + WINDOW_TO + " and the door holds because its till buys no passing size",
                    builtOf(g, stall) == before && found[0] != null && found[0].quantity() == WINDOW_TO
                            && line.startsWith("Holding: the lender would not finance "),
                    (builtOf(g, stall) - before) + " built");

            // BOTH SIDES: the same order with a till for all of it: the window's top is built.
            g.setOrderGate(windowGate(bi, stall, WINDOW_FROM, WINDOW_TO));
            g.getOutwardInvestment().recall(shop, em.getForeignAssets(shop), em);
            em.setSectorCash(shop, OrderDoorCheck.door(g, stall, WINDOW_CLOSES));
            before = builtOf(g, stall);
            OrderDoorCheck.consider(g, wide);
            line = g.getLastInvestment(shop);
            System.out.printf("   a till for the whole order: \"%s\"%n", line);
            report("BOTH SIDES: with the staffing gate passing to the window's top and a till for the order, the window's top is built",
                    builtOf(g, stall) - before == WINDOW_TO && line.startsWith("Built " + WINDOW_TO + " "), (builtOf(g, stall) - before) + " built");
        } catch (Exception e) {
            report("the window's order is put to Game.consider()", false, e.toString());
        } finally {
            g.watchOrders(null);
            g.setOrderGate(null);
            all.remove(stall);
        }
    }

    static void closingCount() {
        System.out.println("\n--- 5b. the order that closes the gap is asked on its own: the pair passes where one store fails (REV-ASH3) ---");
        Game g = HungerCheck.found("ash3-closing", Founding.defaults());
        Retail r = g.getSectors().retail();
        for (int m = 0; m < FOUNDED_SCAN && !(r.townGoesShort() && mostForecast(g, r) > 0); m++) play(g);
        double gap = r.basketsShort();
        BuildingsTemplate cs = template(g, CONVENIENCE);
        int nameplate = (int) Math.floor(STALL_OF_GAP * gap);
        check("fixture: a young town short of shops, its households' forecast read", gap > 0 && mostForecast(g, r) > 0 && cs != null);
        if (!(gap > 0) || cs == null || nameplate <= 0) return;

        // A stall of one diploma post whose nameplate is just under the gap: two of them close it.
        BuildingsTemplate stall = HungerCheck.stall(cs).setCoverage(nameplate);
        for (JobType j : JobType.values()) stall.setJobs(j, 0);
        stall.setJobs(JobType.DIPLOMA, 1);
        long closes = ((Sector) r).unitsAtTheFill(stall);
        report("fixture: the stall's nameplate is under the gap, and two close it", closes == 2,
                String.format("%,.1f baskets short, a %d-basket stall, closing count %d", gap, nameplate, closes));

        // Diploma workers added until one stall is short of the 80% and the pair that closes the gap, by the share of
        // its job, is not.
        PopulationManager people = g.getPopulationManager();
        int band = WageBand.of(JobType.DIPLOMA).ordinal();
        long workforce = people.getWorkforce();
        double heads = people.getSkilledHeads()[band];
        int added = -1;
        Sector.Staffing one = null, pair = null;
        for (int add = 0; add <= MOST_WORKERS_ADDED && added < 0; add++) {
            people.restoreWorkforce(workforce + add);
            people.getSkilledHeads()[band] = heads + add;
            one = r.staffing(stall, 1);
            pair = r.staffing(stall, closes);
            if (!one.passes() && pair.passes()) added = add;
        }
        report("fixture: one stall fails the gate and the pair that closes the gap passes", added >= 0,
                one == null ? "" : String.format("%d diploma workers added: one at %.3f, the pair at %.3f", added, one.share, pair.share));
        if (added < 0) return;

        boolean everyOrder = true;
        String orders = "";
        for (long wanted = 1; wanted <= closes + ORDERS_PAST_CLOSING; wanted++) {
            long found = r.staffableCount(stall, wanted), asked = everyCount(r, stall, wanted);
            if (found != asked) everyOrder = false;
            orders += String.format(" %d:%d/%d", wanted, found, asked);
        }
        report("the search finds the closing pair: for every order the largest count the gate passes, each count asked", everyOrder,
                "wanted:found/asked" + orders);
        report("...an order of the pair is the pair, where halving from one store found none", r.staffableCount(stall, closes) == closes,
                "found " + r.staffableCount(stall, closes));

        BusinessInvestment.Decision d = planWithOnly(g, r, stall);
        report("the planner orders the format it could staff only as the order that closes the gap, at least that many",
                d.build && d.template == stall && d.quantity >= closes, d.quantity + " of " + (d.template == null ? "none" : d.template.getName())
                        + ": " + d.reason);

        // BOTH SIDES: a worker fewer and the pair fails too, and the planner holds the stall; a sector with no closing count
        // reads the same stall by the old halving, and every order of it is what each count asked says.
        if (added > 0) {
            people.restoreWorkforce(workforce + added - 1);
            people.getSkilledHeads()[band] = heads + added - 1;
            BusinessInvestment.Decision held = planWithOnly(g, r, stall);
            report("with a worker fewer the pair fails too, and the planner holds the stall", !r.staffing(stall, closes).passes() && !held.build,
                    String.format("the pair at %.3f; %s", r.staffing(stall, closes).share, held.reason));
            people.restoreWorkforce(workforce + added);
            people.getSkilledHeads()[band] = heads + added;
        }

        // THE MONEY CUTS THE PAIR ONLY TO A COUNT THE GATE PASSED (REV-ASH3's second look).
        check("the planner's order carries its closing count, and no count under it the gate passes",
                d.build && d.closes == closes && !d.staffs(closes - 1) && d.staffs(closes));
        if (d.build) moneyCuts(g, r, cs, stall, d, added, add -> {
            people.restoreWorkforce(workforce + add);
            people.getSkilledHeads()[band] = heads + add;
        });
        if (d.build) bondWindow(g, stall);

        Sector ordinary = g.getSectors().restaurants();
        boolean ordinaryEvery = true;
        for (long wanted = 1; wanted <= closes + ORDERS_PAST_CLOSING; wanted++)
            if (ordinary.staffableCount(stall, wanted) != everyCount(ordinary, stall, wanted)) ordinaryEvery = false;
        check("a sector with no closing count asked of the same stall counts every order as each count asked says", ordinaryEvery);
        people.restoreWorkforce(workforce);
        people.getSkilledHeads()[band] = heads;
    }
}
