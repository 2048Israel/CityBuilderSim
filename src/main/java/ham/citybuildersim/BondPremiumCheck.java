package ham.citybuildersim;

import ham.citybuildersim.ui.Pieces;
import ham.citybuildersim.ui.UserInterface;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * The bank's purchased bond premiums carried (BPM1): what the bank pays over face for the city's paper is its cost, carried and
 * amortised over the paper's life by the interest method, and not a loss to its equity the month it buys.
 *
 * WHY: until BPM1 the bank's book carried the city's paper at its face at most. Its own discount on a line was floored at nothing
 * (Debt.settled()), so a reopening it bought at a premium past its own discount was re-struck as a loss to retained earnings the
 * month of the settle (Game.restrikeBankDiscount()), and the desk booked a premium it paid the households, the businesses or the
 * world as a loss on paper the day it bought (Bank.takePaperOntoTheBook()). Under ASH2's smoothed rate rule that floor doubled the
 * default city's bank failures, all of them on a falling rate (docs/queue/ASH2-notes.md: AUTO2 seed 4's desk carried -80.6M), where
 * a real bank books no loss for buying a bond at its market price: a premium is a yield adjustment amortised over the life by the
 * interest method, to the first call on a callable bond (the OCC's Bank Accounting Advisory Series, 1A questions 16 and 17;
 * docs/queue/BPM1-notes.md section 2).
 *
 * WHAT THIS HAS TO PROVE
 *
 *  1. The auction's path: a line reopened at a premium past the bank's own discount on it and settled. The bank's cash, face, the
 *     line's coupon, the sale's yield and the bank's carrying amount either side of the settle: it carries what it took at what it
 *     paid, its own discount below nothing by the premium past it.
 *  2. No purchase-premium capital loss: that settle re-strikes nothing, and the month is bit for bit the twin's that books no
 *     re-strike (the switch main's floor booked its loss through).
 *  3. The later effective yield, lot by lot (a living town's leavers sell the desk a lot of the line every month): what the bank held
 *     a month before yields last month's rate at last month's carrying and step, the whole carries that plus the lot at its cost, the
 *     yield is under the coupon, and each month's step is the interest method's.
 *  4. Maturity: a two-year line bought at a premium wears it off to nothing at its maturity, and the month it is paid books no loss.
 *  5. The call: a callable line's premium (made at the desk: a callable never reopens over its face, the call caps its price) is
 *     carried to its first call (faster than to its maturity), gone when the call opens, so a call at 100 books no loss; callable now,
 *     the whole of it is the month's expense through income, not a re-strike; a steep premium two months from the call, its yield
 *     under the treasury's floor, still priced by the interest method's yield, and the month before the call the remainder whole
 *     (REV-BPM1's second finding).
 *  6. Disposal: a buyback and a sale to the central bank book their gain or loss against what the bank carries, the premium in it, on
 *     their own lines (the buyback's, the gains on paper): the losses that are real, named apart from any re-strike; with a premium
 *     on one line and a discount on another, the discount line's own leaves whole, not the book's net (REV-BPM1's first finding).
 *  7. The desk's path: the households, the businesses and the world selling their paper to the bank over its face, and the central
 *     bank selling its own back: each at its cost, nothing booked the day it buys, the premium carried.
 *  8. The equity bridge and the money audit to the cent, over the premium's settle and every month this harness plays.
 *  9. Through a save: the signed discount crosses the save to the bit, and the reloaded city's month is the live one's.
 * 10. The held pair: the bank's unearned discount as it carries it against the book's sum of its own on every line, after each of the
 *     writers BPM1 adds or changes, with nothing re-struck between them (BD1's re-strike would hide a writer that forgot the bank).
 * 11. The played finding: the ensemble's ZERO_HOT seed 1 (seed 4 was CBK3's solvency replay, m176's re-strike of -1,730.02), played past m176 on
 *     the ensemble's own founding, every month's audit, equity bridge and re-strike held; its m176 and m200 printed as the ensemble's
 *     columns, so the replay is matched to the runner's CSV and the box's.
 * 12. The Bank tab's balance sheet (REV-BPM1's P2): a net premium where the sheet has it, on the discount line against what the bank
 *     owes, read on the tab's own BankScreen.sheetSegments(): the owns bar's net is the sheet's assets, the owes bar drawn whole with
 *     the premium the tick at its net, the sheet's liabilities and equity; the words say the sheet's totals, and a year ago the same.
 *
 * Every section causes its condition on a fixture of its own, in GameFiles.scratch (never a player's slots); `BondPremiumCheck 7`
 * runs section 7 alone.
 */
public class BondPremiumCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-72s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-72s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    /** A fixture's assertion that says whether it held, so a section stops where what follows would read nonsense (counted). */
    static boolean fixture(String label, boolean ok) {
        assertTrue(label, ok);
        return ok;
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) fails++;
        out.printf("%-72s %s  %,.9f against %,.9f%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    /** A purchase that books its price and its cost over this many lines: nothing, to an ulp of the money a line and two for the differences it is struck by. */
    static void bookedNothing(String label, double booked, double money, int lines) {
        double band = (lines + 2) * Math.ulp(money);
        out.printf("   booked $%.3gk, the band %.3gk (%d lines, an ulp of $%,.3fk each)%n", booked, band, lines, money);
        close(label, booked, 0, band);
    }

    /** The city's term paper, in pieces: the lines a desk's purchase can run over. */
    static int termPaper(Game city) {
        int n = 0;
        for (Debt d : city.getDebtManager().getDebt()) if (DebtManager.isTermPaper(d)) n++;
        return n;
    }

    /** Two of the model's figures agree to this much of the larger of them (or of one, for figures near nothing). */
    static void closeRel(String label, double actual, double expected, double rel) {
        close(label, actual, expected, rel * Math.max(1, Math.max(Math.abs(actual), Math.abs(expected))));
    }

    static void quietly(Runnable r) {
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(out); }
    }

    static boolean wanted(String[] args, int section) {
        if (args.length == 0) return true;
        for (String a : args) if (a.equals(Integer.toString(section))) return true;
        return false;
    }

    static final Debt.Holder BANK = Debt.Holder.BANK;

    /** The months this harness played, and how many of them broke the audit, the bank's equity bridge or re-struck anything (section 8). */
    static int monthsPlayed, auditBroken, bridgeBroken, restruckMonths;

    /**
     * A month played and held to the three things a carried premium must not break: the money audit within its tolerance (a cent at
     * the least, MoneyAudit.tolerance()), the bank's equity movement with nothing unexplained, and nothing re-struck of the bank's
     * discount (since BPM1 the re-strikes book only what would be a numerical slip; a premium is never one).
     */
    static MoneyAudit.Result play(Game g) {
        quietly(g::toggleNextMonth);
        return held(g);
    }

    static MoneyAudit.Result held(Game g) {
        monthsPlayed++;
        MoneyAudit.Result r = g.getLastMoneyAudit();
        Bank bank = g.getBank();
        if (!(Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved()))) {
            auditBroken++;
            out.printf("   m%d: the audit's residual %.6f%n", g.getMonth(), r.residual);
        }
        if (bank.isMonthKnown() && !(Math.abs(bank.equityMovement().residual()) <= HoldersCheck.movementTolerance(bank))) {
            bridgeBroken++;
            out.printf("   m%d: the bank's equity movement leaves %.6f unexplained%n", g.getMonth(), bank.equityMovement().residual());
        }
        // A re-strike is counted past the rounding of the bank's book: the auction's guard (Game.restrikeBankDiscount(), BK1's) is
        // relative to the sale's move, and the book is a sum over every piece, so in a big book a few months leave their last bits
        // (section 11's first run, 2026-11-29: seven months of 200, none past $5e-10k, against a premium carried of $921.5k).
        double restruck = bank.getDiscountRestruck();
        if (restruck != 0) {
            restruckRounding = Math.max(restruckRounding, Math.abs(restruck));
            if (Math.abs(restruck) > restrikeRounding(g)) {
                restruckMonths++;
                out.printf("   m%d: the bank re-struck %.9f of its discount%n", g.getMonth(), restruck);
            }
        }
        return r;
    }

    /** How much of a re-strike is the rounding of the bank's book of the city's paper, a sum over every piece. */
    static double restrikeRounding(Game g) {
        return 1e-9 * Math.max(1, g.getDebtManager().bankBook());
    }

    /** The largest re-strike any month booked, rounding included: reported, so the rounding the count leaves out is seen. */
    static double restruckRounding;

    /**
     * What the desks paid this month so far, every holder's: the lots they took move the bank's book and its unearned discount alike by
     * the face, so what the bank carries by what it paid (section 7). A window read across the central bank's move takes them out.
     */
    static double deskPaid(Game g) {
        Bank b = g.getBank();
        return b.getPaperBoughtFromHouseholds() + b.getPaperBoughtFromFirms() + g.getPaperBoughtFromWorld();
    }

    /** The bank's position on one line: its face paid for, its own discount, what it carries the line at, and the yield that carries it. */
    record Position(double face, double own, double carrying, double yield, double share) {
        static Position of(Debt line) {
            double face = line.bankPrincipalPaid(), own = line.discountOf(BANK), carrying = face - own;
            double share = line.getOustandingPrincipal() > 0 ? face / line.getOustandingPrincipal() : 0;
            return new Position(face, own, carrying, carrying > 0 ? Debt.effectiveRateOf(slice(line.scheduleOwed(), share), carrying) : 0, share);
        }
    }

    static double[] slice(double[] flows, double share) {
        double[] s = flows.clone();
        for (int i = 0; i < s.length; i++) s[i] *= share;
        return s;
    }

    /** The interest method's month on the bank's position, struck independently of Debt.bankStep(): what it carries at its yield, less its coupon. */
    static double interestStep(Debt line, Position p) {
        return p.carrying() * p.yield() / 12 - line.couponOwed() * p.share();
    }

    /** The coupon a line was sold at, a year. */
    static double coupon(Debt line) {
        return line instanceof LongTermBond b ? b.couponRate() : line instanceof MediumTermBond m ? m.couponRate() : 0;
    }

    /** The bank's unearned discount as it carries it, against the book's figure (DebtManager.bankUnearnedDiscount()): BK1's tolerance. */
    static double heldGap(Game g) {
        return g.getBank().getUnearnedDiscount() - g.getDebtManager().bankUnearnedDiscount();
    }

    static double heldTolerance(Game g) {
        return 1e-9 * Math.max(1, Math.abs(g.getDebtManager().bankUnearnedDiscount()) + g.getDebtManager().bankBook());
    }

    /** A line reopened at a premium and settled, the bank taking part of it: the fixture of sections 1 to 6, 8, 9 and 10, and its edges. */
    record Settled(Game city, Debt line, HoldersCheck.Premium sale, HoldersCheck.Edge in, HoldersCheck.Edge out, Position before, Position after,
                   double bankFace, double bankPaid) {
        double premium() { return bankPaid - bankFace; }
    }

    /**
     * HoldersCheck's reopening fixture (13a's town: a line sold with the rates PREMIUM_RISE up, a thousandth of the households' purse
     * so the bank's own discount on it is small), the line reopened with the rates taken back down, and the month of its settle played
     * with the settle's two edges watched. Null if the city sold no line; the section's fixture assertions read the rest.
     */
    static Settled premiumSettled(String label, boolean restrikeOff, int years, boolean callable) throws Exception {
        HoldersCheck.Reopening fix = HoldersCheck.reopeningFixture(label, restrikeOff, HoldersCheck.PREMIUM_RISE, .001, 0, years, callable);
        Game city = fix.city();
        Debt line = fix.line();
        if (line == null) return null;
        Position before = Position.of(line);
        HoldersCheck.Premium p = HoldersCheck.reopenAtAPremium(city, line, years, callable);
        HoldersCheck.Edge[] edges = HoldersCheck.watchSettle(city, line);
        play(city);
        city.settleProbeForTest = null;
        if (edges[0] == null || edges[1] == null) return null;
        double bankFace = edges[1].faceOf(BANK) - edges[0].faceOf(BANK), bankPaid = edges[0].bankPaid(edges[1]);
        return new Settled(city, line, p, edges[0], edges[1], before, Position.of(line), bankFace, bankPaid);
    }

    /** The fixture assertions every premium settle stands on: the same line reopened over its face, the bank taking part of it past its own discount. */
    static boolean premiumFixture(String what, Settled s) {
        if (s != null) out.printf("   (%s: sold $%,.6fk of face for $%,.6fk; the bank took $%,.6fk for $%,.6fk, its own going in $%,.6fk)%n", what,
                s.sale().face(), s.sale().proceeds(), s.bankFace(), s.bankPaid(), s.in().discountOf(BANK));
        if (!fixture("fixture: " + what + ": the city sold the line and reopened it, both quoted", s != null && s.sale().quoted() && s.sale().sameLine())) return false;
        if (!fixture("fixture: ...the reopening raised more than its face: sold at a premium", s.sale().proceeds() > s.sale().face() + 1e-6)) return false;
        return fixture("fixture: ...and the bank took part of it, paying over face by more than its own discount on the line going in",
                s.bankFace() > 0 && s.premium() > Math.max(0, s.in().discountOf(BANK)));
    }

    public static void main(String[] args) throws Exception {
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        // HoldersCheck's fixtures are borrowed: its streams, and the builders' rule its towns were written against (its main()).
        HoldersCheck.out = out;
        HoldersCheck.quiet = quiet;
        boolean buildersShort = BuildingManager.buildersShortOn;
        BuildingManager.buildersShortOn = false;

        if (wanted(args, 1)) theAuction();
        if (wanted(args, 2)) noCapitalLoss();
        if (wanted(args, 3)) theLaterYield();
        if (wanted(args, 4)) toMaturity();
        if (wanted(args, 5)) toTheCall();
        if (wanted(args, 6)) {
            theDisposal();
            theMixedBook();
        }
        if (wanted(args, 7)) theDesk();
        if (wanted(args, 8)) theBridge();
        if (wanted(args, 9)) throughASave();
        if (wanted(args, 10)) theHeldPair();
        if (wanted(args, 12)) theSheetOnTheTab();
        // The ensemble's city is played as the ensemble plays it: the builders' rule as it stands.
        BuildingManager.buildersShortOn = buildersShort;
        if (wanted(args, 11)) thePlayedFinding();
        if (wanted(args, 8)) everyMonth();

        // HoldersCheck's own fixture assertions are counted there.
        fails += HoldersCheck.fails;
        out.println();
        if (fails == 0) {
            out.println("All checks passed.");
        } else {
            out.println(fails + " FAILED");
            System.exit(1);
        }
    }

    /* =====================================================================
       1. THE AUCTION'S PATH
       ===================================================================== */

    static void theAuction() throws Exception {
        out.println("--- 1. the auction's path: a line reopened at a premium past the bank's own discount on it and settled; the bank"
                + " carries what it took at what it paid ---");
        Settled s = premiumSettled("bondpremium-auction", false, 20, false);
        if (!premiumFixture("a twenty-year line", s)) return;
        Game city = s.city();
        Debt line = s.line();
        HoldersCheck.Edge in = s.in(), done = s.out();
        Debt.Sale sale = line.getSales().get(line.getSales().size() - 1);
        double carryingIn = in.faceOf(BANK) - in.discountOf(BANK), carryingOut = done.faceOf(BANK) - done.discountOf(BANK);
        out.printf("   the sale: $%,.4fk of face for $%,.4fk, at a yield of %.4f%% on the line's coupon of %.4f%%%n",
                sale.getFace(), sale.getProceeds(), sale.getYield() * 100, coupon(line) * 100);
        out.printf("   the bank going into the settle: face $%,.6fk, its own discount $%,.6fk, carried at $%,.6fk%n",
                in.faceOf(BANK), in.discountOf(BANK), carryingIn);
        out.printf("   ...it took $%,.6fk of face for $%,.6fk of cash: a premium of $%,.6fk, past its own discount by $%,.6fk%n",
                s.bankFace(), s.bankPaid(), s.premium(), s.premium() - in.discountOf(BANK));
        out.printf("   the bank after the settle: face $%,.6fk, its own discount $%,.6fk, carried at $%,.6fk, at a yield of %.4f%%%n",
                done.faceOf(BANK), done.discountOf(BANK), carryingOut, s.after().yield() * 100);

        closeRel("its cash paid what the settle reports for the bank's part of the sale", city.getCityPaperSettled(), s.bankPaid(), 1e-9);
        closeRel("what it carries the line at rose by exactly what it paid: the paper at its cost", carryingOut - carryingIn, s.bankPaid(), 1e-9);
        closeRel("...so its own discount on the line fell by the premium, below nothing: the premium past its own discount carried",
                done.discountOf(BANK), in.discountOf(BANK) - s.premium(), 1e-9);
        assertTrue("...it carries the line over its face", done.discountOf(BANK) < 0 && carryingOut > done.faceOf(BANK));
        assertTrue("the reopening was sold at the line's coupon, at a yield under it: the premium is the coupon over the market's yield",
                sale.getYield() < coupon(line));
        assertTrue("the bank's yield on what it carries is under the coupon, and over nothing: it earns the market's yield, not the coupon",
                s.after().yield() > 0 && s.after().yield() < coupon(line));
        close("nothing of its discount was re-struck at the settle", city.getBank().getDiscountRestruck(), 0, 0);
    }

    /* =====================================================================
       2. NO PURCHASE-PREMIUM CAPITAL LOSS
       ===================================================================== */

    static void noCapitalLoss() throws Exception {
        out.println("\n--- 2. no purchase-premium capital loss: the settle re-strikes nothing, and its month is the twin's that books no"
                + " re-strike, to the bit ---");
        Settled s = premiumSettled("bondpremium-loss", false, 20, false);
        Settled twin = premiumSettled("bondpremium-loss-twin", true, 20, false);
        if (!premiumFixture("the city", s) || !premiumFixture("its twin, the re-strike switched off", twin)) return;
        Bank bank = s.city().getBank(), twinBank = twin.city().getBank();
        out.printf("   the bank paid $%,.6fk over face, past its own discount by $%,.6fk%n", s.premium(), s.premium() - s.in().discountOf(BANK));
        close("the settle's month re-struck nothing of the bank's discount", bank.getDiscountRestruck(), 0, 0);
        close("...and the bank's equity movement names no re-strike", bank.equityMovement().discountRestruck(), 0, 0);
        String apart = HoldersCheck.firstDifference(HoldersCheck.cityFigures(s.city()), HoldersCheck.cityFigures(twin.city()));
        report("the month's net income, tax, dividends, gains on paper, treasury cash and bank equity are the twin's, bit for bit",
                apart.isEmpty(), apart);
        assertTrue("...its retained earnings the twin's too: neither lost the premium", bank.retainedEarnings() == twinBank.retainedEarnings());
        close("the bank's equity movement closes with no premium loss in it", bank.equityMovement().residual(), 0,
                HoldersCheck.movementTolerance(bank));
        close("...and its equity's parts add up", bank.equitySplitResidual(), 0, HoldersCheck.splitTolerance(bank));
        close("the premium stands in what it carries: its unearned discount is the book's, the premium in it", heldGap(s.city()), 0,
                heldTolerance(s.city()));
    }

    /* =====================================================================
       3. THE LATER EFFECTIVE YIELD
       ===================================================================== */

    /** Months watched after the settle in section 3. */
    static final int YIELD_MONTHS = 12;

    /** How far, as a rate, a re-solved yield may stand from the one it should equal: the solver's own reach (Debt.effectiveRateOf()). */
    static final double YIELD_LEVEL = 1e-10;

    static void theLaterYield() throws Exception {
        out.println("\n--- 3. the later effective yield: the interest method lot by lot, under the coupon, each month's step struck apart ---");
        Settled s = premiumSettled("bondpremium-yield", false, 20, false);
        if (!premiumFixture("a twenty-year line", s)) return;
        Game city = s.city();
        Debt line = s.line();
        HouseholdBalance hb = city.getHouseholdBalance();
        // A living town's leavers sell their paper to the desk every month (HouseholdBalance's departures), so the bank adds a small lot
        // of the line each month at the households' one ratio of that month (desksBuysHouseholdPaper(), at its cost): no month leaves its
        // face still. The interest method is lot by lot (ASC 310-20-35-18: each purchase's premium over its own life at its own yield), so
        // the law read here is the lot's: what the bank held a month before, carried at last month's carrying and step, re-solved on
        // today's schedule, yields last month's rate; and the whole carries at that plus the lot at its cost.
        List<Position> seen = new ArrayList<>();
        List<Double> steps = new ArrayList<>(), expected = new ArrayList<>(), heldYield = new ArrayList<>(), lotYield = new ArrayList<>();
        List<Double> carriedGap = new ArrayList<>(), legsGap = new ArrayList<>(), twoPriced = new ArrayList<>();
        // EVERY PRICED LEG, AT ITS EXACT COST (REV-HO1 7). The holders' ratios are struck as a month opens, before the settle sells, and the
        // businesses' sales (OutwardInvestment) and the spread's (HouseholdBalance.sellPaperForSpread()) come after the bank's month is struck:
        // so between two readings the desk can have bought at two ratios, and the lot is its legs, each at the ratio standing when it sold.
        // Both desks are watched, and a leg is kept from its seller's own price, not from what the desk booked. A third sells at a third price,
        // each line's own market value: the world's, as its money leaves (worldPaperLeavesWithTheMoney()), with no desk to watch. Its paper goes
        // home before the watch, on that desk, so no month's lot has a leg of it (EDU2's town, whose hot money was leaving as the watch began).
        java.lang.reflect.Method home = Game.class.getDeclaredMethod("desksBuysWorldPaper", double.class);
        home.setAccessible(true);
        double abroad = line.worldPrincipal();
        home.invoke(city, city.getDebtManager().worldPrincipal());
        if (!fixture("fixture: the world holds none of the line as the watch begins: what it held (" + abroad + "; some towns, none) is home", line.worldPrincipal() == 0)) return;
        double[] legs = new double[2], month = { Double.NaN }, worstPaid = { 0 };   // legs: {the line's face bought, what it cost}
        List<double[]> bought = new ArrayList<>();          // {the line's face, the ratio it sold at}
        HouseholdBalance.PaperDesk desk = hb.paperDesk();
        OutwardInvestment firms = city.getOutwardInvestment();
        OutwardInvestment.PaperDesk firmDesk = firms.paperDesk();
        java.util.function.DoubleBinaryOperator leg = (had, price) -> {
            double took = line.bankPrincipalPaid() - had;
            legs[0] += took; legs[1] += took * price;
            bought.add(new double[] { took, price });
            return took;
        };
        firms.setPaperDesk((face, cash) -> {
            double had = line.bankPrincipalPaid(), price = firms.getPaperRatio();
            worstPaid[0] = Math.max(worstPaid[0], Math.abs(cash / (face * price) - 1));
            firmDesk.buy(face, cash);
            leg.applyAsDouble(had, price);
        });
        hb.setPaperDesk((face, cash, heldBefore) -> {
            double had = line.bankPrincipalPaid(), price = hb.getPaperRatio();
            worstPaid[0] = Math.max(worstPaid[0], Math.abs(cash / (face * price) - 1));
            desk.buy(face, cash, heldBefore);
            leg.applyAsDouble(had, price);
        });
        city.settleProbeForTest = after -> {
            if (!after) { month[0] = hb.getPaperRatio(); return; }
            // Read where the month's accretion is about to be struck (before processAllDebts()): the bank's position and its step.
            Position p = Position.of(line);
            if (!seen.isEmpty()) {
                Position was = seen.get(seen.size() - 1);
                double lot = p.face() - was.face(), outstanding = line.getOustandingPrincipal();
                double heldCarrying = was.carrying() + steps.get(steps.size() - 1);
                carriedGap.add(p.carrying() - (heldCarrying + legs[1]));
                legsGap.add(lot - legs[0]);
                double early = 0;
                for (double[] one : bought) if (one[1] != month[0]) early += one[0];
                // ...what the month's ratio alone would miss, where a leg was sold at another.
                twoPriced.add(early > 0 && early < lot ? Math.abs(p.carrying() - (heldCarrying + lot * month[0])) : Double.NaN);
                heldYield.add(Debt.effectiveRateOf(slice(line.scheduleOwed(), was.face() / outstanding), heldCarrying));
                lotYield.add(lot > 0 ? Debt.effectiveRateOf(slice(line.scheduleOwed(), lot / outstanding), legs[1]) : Double.NaN);
            }
            legs[0] = 0; legs[1] = 0; bought.clear();
            seen.add(p);
            steps.add(line.bankStep());
            expected.add(interestStep(line, p));
        };
        double spread = 0;
        for (int m = 0; m < YIELD_MONTHS; m++) {
            HoldersCheck.setSpare(hb);
            play(city);
            // ...and once the spread's sale, when the month is struck and before the next month's ratio is: the early leg.
            if (m == YIELD_MONTHS / 2) spread = hb.sellPaperForSpread(0, city.getBank().depositRate());
        }
        city.settleProbeForTest = null;
        hb.setPaperDesk(desk);
        firms.setPaperDesk(firmDesk);
        if (!fixture("fixture: every month was watched", seen.size() == YIELD_MONTHS)) return;
        long early = twoPriced.stream().filter(x -> !x.isNaN()).count();
        double missed = twoPriced.stream().filter(x -> !x.isNaN()).mapToDouble(x -> x).max().orElse(0);
        out.printf("   the spread's sale raised $%,.6fk; months with legs at two ratios %d, the month's ratio alone astray by %.3g at the most%n", spread, early, missed);
        if (!fixture("fixture: the early sale happens: a month's lot has a leg sold at the last month's ratio and a leg at its own", spread > 0 && early >= 1)) return;
        boolean carried = true, level = true, between = true, under = true, stepsAgree = true, premiumWears = true, whole = true;
        double worstLevel = 0, worstCarried = 0;
        for (int i = 0; i < seen.size(); i++) {
            Position p = seen.get(i);
            under &= p.yield() < coupon(line) && p.yield() > 0;
            stepsAgree &= Math.abs(steps.get(i) - expected.get(i)) <= 1e-9 * Math.max(1, p.carrying());
            premiumWears &= steps.get(i) < 0;
            if (i == 0) continue;
            double was = seen.get(i - 1).yield(), held = heldYield.get(i - 1), lot = lotYield.get(i - 1);
            worstLevel = Math.max(worstLevel, Math.abs(held - was));
            worstCarried = Math.max(worstCarried, Math.abs(carriedGap.get(i - 1)));
            level &= Math.abs(held - was) <= YIELD_LEVEL;
            carried &= Math.abs(carriedGap.get(i - 1)) <= 1e-9 * Math.max(1, p.carrying());
            whole &= Math.abs(legsGap.get(i - 1)) <= 1e-9 * Math.max(1, p.face());
            if (!Double.isNaN(lot)) between &= p.yield() >= Math.min(was, lot) - YIELD_LEVEL && p.yield() <= Math.max(was, lot) + YIELD_LEVEL;
        }
        out.printf("   %d months watched; the bank's yield on the line %.6f%% after the settle, %.6f%% at the last; the coupon %.4f%%;"
                        + " the most a month's held yield strayed from the last %.3g, the carrying from its lots %.3g%n",
                seen.size(), s.after().yield() * 100, seen.get(seen.size() - 1).yield() * 100, coupon(line) * 100, worstLevel, worstCarried);
        assertTrue("every month, what the bank held a month before yields last month's rate at last month's carrying and step: the"
                + " interest method's one rate, re-solved from the line's state", level);
        assertTrue("...and the whole carries at that plus the lot the desk added at its cost, each leg of it at the ratio it was sold at", carried);
        assertTrue("...the legs are the whole of the lot, and every one was paid its face at the ratio standing when it sold", whole && worstPaid[0] <= 1e-12);
        report("...and the month's ratio alone would not carry the early sale's month", missed > 1e-9 * Math.max(1, seen.get(0).carrying()),
                String.format("%.3g astray", missed));
        assertTrue("...so its yield moves only toward the lot's: between last month's and the lot's own", between);
        assertTrue("...under the coupon and over nothing every month: it earns what it paid for", under);
        assertTrue("each month's step is the interest method's, struck apart: what it carries at its yield less its coupon", stepsAgree);
        assertTrue("...a premium wearing off every month: each step takes from the coupon's income, none adds to it", premiumWears);
        double straight = seen.get(0).own() / line.getRemainingMonths();
        report("...and its first month's step is not straight-line's (the premium over the months left)",
                Math.abs(steps.get(0) - straight) > 1e-9, String.format("%.9f against %.9f", steps.get(0), straight));
    }

    /* =====================================================================
       4. MATURITY
       ===================================================================== */

    static void toMaturity() throws Exception {
        out.println("\n--- 4. maturity: a two-year line bought at a premium wears it off to nothing, and the month it is paid books no loss ---");
        Settled s = premiumSettled("bondpremium-maturity", false, 2, false);
        if (!premiumFixture("a two-year line", s)) return;
        Game city = s.city();
        Debt line = s.line();
        Bank bank = city.getBank();
        if (!fixture("fixture: ...the bank carries it over its face after the settle", s.after().own() < 0)) return;
        double[] last = { Double.NaN, Double.NaN };
        int[] remaining = { -1 };
        List<Double> owns = new ArrayList<>(), stepsSeen = new ArrayList<>();
        city.settleProbeForTest = after -> {
            if (!after || !city.getDebtManager().getDebt().contains(line)) return;
            owns.add(line.discountOf(BANK));
            stepsSeen.add(line.bankStep());
            remaining[0] = line.getRemainingMonths();
            last[0] = line.discountOf(BANK);
            last[1] = line.bankStep();
        };
        int months = 0;
        double gainsAtMaturity = Double.NaN, restruckAtMaturity = Double.NaN, repaidAtMaturity = Double.NaN, faceBefore = 0;
        while (city.getDebtManager().getDebt().contains(line) && months < 30) {
            faceBefore = line.bankPrincipal();
            play(city);
            months++;
            if (!city.getDebtManager().getDebt().contains(line)) {
                gainsAtMaturity = bank.thisMonth(Bank.Line.PAPER_GAINS);
                restruckAtMaturity = bank.getDiscountRestruck();
                repaidAtMaturity = city.getBankPrincipalRepaidThisMonth();
            }
        }
        city.settleProbeForTest = null;
        out.printf("   the line matured %d months after the settle; the bank's own discount on it $%,.6fk after the settle, $%,.6fk going into"
                + " its last month (%d left), its face then $%,.6fk%n", months, s.after().own(), last[0], remaining[0], faceBefore);
        if (!fixture("fixture: the line matured and left the books within 30 months, watched to its last month",
                !city.getDebtManager().getDebt().contains(line) && remaining[0] == 1)) return;
        // The leavers' lots, bought at the month's ratio, move the bank's face every month (section 3), so what is read is each month's
        // step: while the bank carried a premium, the step took from it.
        boolean wears = true;
        for (int i = 0; i < owns.size(); i++) if (owns.get(i) < 0) wears &= stepsSeen.get(i) < 0;
        assertTrue("every month the bank carried a premium on the line, the month's step took from it: worn off by the interest method", wears);
        close("at its last month the step takes all the bank's own discount that is left: carried to its face at maturity", last[1], last[0], 0);
        close("the month it was paid booked no gain or loss on paper: paid its face for what it carried at its face", gainsAtMaturity, 0,
                1e-9 * Math.max(1, faceBefore));
        close("...and re-struck nothing", restruckAtMaturity, 0, 0);
        assertTrue("...the bank paid at least its face on the line that month", repaidAtMaturity >= faceBefore * (1 - 1e-12));
    }

    /* =====================================================================
       5. THE CALL
       ===================================================================== */

    /** How many months ahead section 5 moves a callable line's first call (LongTermBond.moveFirstCallForTest()). */
    static final int CALL_IN = 6;

    /**
     * The households' book a fixture stands over its face before they sell a tenth of it to the desk (section 5), as section 7's
     * businesses' (theFirmsDesk()): the desk pays the one ratio for every line it takes, a callable's among them.
     */
    static final double CALL_DESK_RATIO = 1.07;

    /** The share of the households' purse section 5's callable sale asks for, and how many times the whole sale their appetite is set to take. */
    static final double CALL_SALE_SHARE = .1, CALL_HOUSEHOLDS_TAKE = 1.5;

    /**
     * Section 5's fixture. A callable line never reopens over its face here: as rates fall the city's call is worth more, and the
     * line's price is held near the call's (section 5's first finding, 2026-11-29: a callable ten-year reopened after the four-point
     * fall at 97.8 a hundred, a twenty-year at 94.0; the real price compression of a callable). The bank comes to carry a premium on
     * one through the desk, which pays one ratio for every line the households sell it: so a callable ten-year sold almost whole to
     * the households (the deposit rate set where their appetite would take all of it, the purse by hand; the bank, the residual buyer,
     * took 4.4% of it on the first run), settled, the rate taken back down, and a tenth of their book sold to the desk at
     * CALL_DESK_RATIO, whose premium on the line outweighs the bank's own discount from the sale. Null if the line was not sold.
     */
    static LongTermBond callablePremium(Game[] cityOut, String label) throws Exception {
        return callablePremium(cityOut, label, CALL_DESK_RATIO);
    }

    /** ...the desk paying this ratio for the households' book. */
    static LongTermBond callablePremium(Game[] cityOut, String label, double deskRatio) throws Exception {
        HoldersCheck.Reopening fix = HoldersCheck.reopeningFixture(label, false, HoldersCheck.PREMIUM_RISE);
        Game city = fix.city();
        cityOut[0] = city;
        DebtManager ledger = city.getDebtManager();
        HouseholdBalance hb = city.getHouseholdBalance();
        Bank bank = city.getBank();
        HoldersCheck.setSpare(hb);
        double ask = Math.max(100 * PriceLevel.FACTOR, hb.spareForPaper() * CALL_SALE_SHARE);
        DebtQuote quote = city.quoteLongBond(ask, 10, 100 * PriceLevel.FACTOR, Auction.Cap.DEFAULT, true);
        bank.setDepositRate(Math.max(0, quote.auction().ask().fair() - CALL_HOUSEHOLDS_TAKE / HouseholdBalance.HOUSEHOLD_PAPER_APPETITE));
        quietly(() -> city.handleLongBondLogic(ask, 10, 100 * PriceLevel.FACTOR, Auction.Cap.DEFAULT, true));
        Debt sold = ledger.benchmarkLine(10, true);
        play(city);
        if (!(sold instanceof LongTermBond line) || !line.isCallable() || !ledger.getDebt().contains(line)) return null;
        out.printf("   (%s: a callable ten-year of $%,.6fk face, the households $%,.6fk of it, the bank $%,.6fk)%n", label,
                line.getOustandingPrincipal(), line.householdPrincipal(), line.bankPrincipal());
        ledger.setPolicyRate(ledger.getPolicyRate() - HoldersCheck.PREMIUM_RISE);
        city.strikeTheCurve();
        play(city);
        hb.setPaperRatio(deskRatio);
        hb.sellPaperForSpread(0, bank.depositRate());     // the spread made to vanish, as section 7 and HoldersCheck section 4
        return line;
    }

    static void toTheCall() throws Exception {
        out.println("\n--- 5. the call: a callable line's premium carried to its first call, gone when the call opens, so a call at 100"
                + " books no loss; callable now, the whole of it the month's expense ---");
        Game[] made = new Game[1];
        LongTermBond line = callablePremium(made, "bondpremium-call");
        Game city = made[0];
        if (!fixture("fixture: a callable ten-year sold mostly to the households, and a tenth of their book sold to the desk", line != null
                && line.bankPrincipal() > 0)) return;
        Bank bank = city.getBank();
        Position p = Position.of(line);
        out.printf("   the bank holds $%,.6fk of its face, carried at $%,.6fk%n", p.face(), p.carrying());
        if (!fixture("fixture: ...its first call months away, and the bank carries it over its face",
                line.monthsToFirstCall() > CALL_IN && p.own() < 0)) return;

        // To the call, not to the maturity: the yield on the bank's slice to its first call, called at 100 there.
        int callIn = line.monthsToFirstCall();
        double[] toCall = slice(line.scheduleOwed(), p.share());
        double[] cut = java.util.Arrays.copyOf(toCall, callIn);
        cut[callIn - 1] += p.face();
        double toCallYield = Debt.effectiveRateOf(cut, p.carrying());
        double toCallStep = p.carrying() * toCallYield / 12 - line.couponOwed() * p.share();
        double toMaturityStep = interestStep(line, p);
        out.printf("   %d months to its first call: the yield to the call %.6f%%, to maturity %.6f%%; a month's step $%,.9fk against"
                + " $%,.9fk%n", callIn, toCallYield * 100, p.yield() * 100, toCallStep, toMaturityStep);
        closeRel("the bank's step is the interest method's to the first call, called at 100 there (the call exception)", line.bankStep(), toCallStep, 1e-9);
        assertTrue("...which wears the premium off faster than to maturity would", toCallStep < toMaturityStep);

        // The call brought near, and played to.
        line.moveFirstCallForTest(city.getMonth() + CALL_IN);
        for (int m = 0; m < CALL_IN + 1 && line.monthsToFirstCall() > 0; m++) play(city);
        out.printf("   the first call moved %d months ahead and played to: %d months to it now; the bank's own discount on the line $%,.9fk%n",
                CALL_IN, line.monthsToFirstCall(), line.discountOf(BANK));
        if (!fixture("fixture: the call is open", line.monthsToFirstCall() == 0 && city.canCall(line))) return;
        // The leavers' lots bought since at the month's ratio may carry a discount of their own, accreted to maturity: what must be
        // gone is the premium.
        assertTrue("when the call opens no premium is left on the line: carried to the call", line.discountOf(BANK)
                >= -1e-9 * Math.max(1, line.bankPrincipal()));
        city.setCashForTest(Math.max(city.getCash(), 2 * line.getOustandingPrincipal()));
        double gains = bank.getPaperGains(), cash = bank.getCash(), face = line.bankPrincipal();
        double paid = city.callLine(line);
        if (!fixture("fixture: the city called the line at 100", paid > 0 && !city.getDebtManager().getDebt().contains(line))) return;
        closeRel("the bank was paid its face", bank.getCash() - cash, face, 1e-9);
        assertTrue("...and booked no loss on the call: it carried the line at no more than its face",
                bank.getPaperGains() - gains >= -1e-9 * Math.max(1, face));
        play(city);

        // Callable now: the whole premium the month's expense, through income.
        LongTermBond line2 = callablePremium(made, "bondpremium-callnow");
        Game city2 = made[0];
        if (!fixture("fixture: a second such line, the bank carrying it over its face", line2 != null && line2.discountOf(BANK) < 0)) return;
        line2.moveFirstCallForTest(city2.getMonth());
        close("callable now, the step takes the whole premium the bank carries on it", line2.bankStep(), line2.discountOf(BANK), 0);
        double[] taken = { Double.NaN, Double.NaN };
        city2.settleProbeForTest = after -> { if (after) { taken[0] = line2.discountOf(BANK); taken[1] = line2.bankStep(); } };
        play(city2);
        city2.settleProbeForTest = null;
        if (!fixture("fixture: the line was not called in the month, and its accretion was watched",
                city2.getDebtManager().getDebt().contains(line2) && !Double.isNaN(taken[0]))) return;
        out.printf("   at the month's accretion the bank carried $%,.9fk of premium on it%n", -taken[0]);
        if (taken[0] < 0) close("...the month's accretion took what the bank carried on it whole", taken[1], taken[0], 0);
        assertTrue("...no premium left on the line after it", line2.discountOf(BANK) >= -1e-9 * Math.max(1, line2.bankPrincipal()));
        close("...through the month's income, not a re-strike to retained earnings", city2.getBank().getDiscountRestruck(), 0, 0);

        nearTheCall(made);
    }

    /**
     * The desk's ratio section 5's steep fixture pays the households: a premium the bank carries two months from the first call at
     * a yield under the treasury's floor (EFFECTIVE_RATE_FLOOR, -50% a year: about 110 a hundred on the line's coupon), which a
     * callable's price compression would not reach in play; the review's case, caused.
     */
    static final double CALL_DESK_RATIO_STEEP = 1.25;

    /** How many months ahead the steep fixture moves the first call. */
    static final int CALL_IN_STEEP = 2;

    /** The review's own case (REV-BPM1, 2026-11-29): a hundred of face on a 4% coupon carried at 107, called at 100 next month. */
    static final double REVIEW_FACE = 100, REVIEW_COUPON = .04, REVIEW_CARRIED = 107;

    /** These monthly flows' present value at this annual rate, compounded monthly, the first a month out: Debt's convention, struck here. */
    static double presentValue(double[] flows, double rate) {
        double pv = 0;
        for (int i = 0; i < flows.length; i++) pv += flows[i] / Math.pow(1 + rate / 12, i + 1);
        return pv;
    }

    /**
     * REV-BPM1's second finding: the yield solver's bounds were the treasury's, [-50%, 500%] a year, and a premium a month or two from
     * the first call can need a yield under the floor; the floor's step left part of the premium at the call, to be lost there. The
     * solver now widens its bounds until they hold the root, and the month before the call takes the remainder whole.
     */
    static void nearTheCall(Game[] made) throws Exception {
        out.println("   -- near the call: the review's case, and a steep premium two months from the call");
        double coupon = REVIEW_FACE * REVIEW_COUPON / 12;
        double[] next = { REVIEW_FACE + coupon };
        double y = Debt.holderYield(next, REVIEW_CARRIED);
        out.printf("   %.0f of face at %.0f%%, carried at %.0f, called next month: the yield %.6f%% a year; the floor's step would have"
                + " left %.4f%n", REVIEW_FACE, REVIEW_COUPON * 100, REVIEW_CARRIED, y * 100,
                (REVIEW_CARRIED - REVIEW_FACE) + (REVIEW_CARRIED * Debt.EFFECTIVE_RATE_FLOOR / 12 - coupon));
        assertTrue("fixture: the review's case needs a yield under the treasury's floor", 12 * (next[0] / REVIEW_CARRIED - 1) < Debt.EFFECTIVE_RATE_FLOOR);
        closeRel("the bank's yield solver finds it, under its floor: the bounds widen until they hold the root", y,
                12 * (next[0] / REVIEW_CARRIED - 1), 1e-12);
        closeRel("...so the month's step takes the premium whole, to the call price at the call", REVIEW_CARRIED * y / 12 - coupon,
                REVIEW_FACE - REVIEW_CARRIED, 1e-9);
        double[] deep = { coupon, REVIEW_FACE + coupon };
        double cheap = REVIEW_FACE * .4, yDeep = Debt.holderYield(deep, cheap);
        assertTrue("fixture: a deep discount two months out needs a yield over the treasury's ceiling", presentValue(deep, Debt.EFFECTIVE_RATE_CEILING) > cheap);
        closeRel("...and the solver finds that too, over its ceiling (" + String.format("%.3f%%", yDeep * 100) + ")", presentValue(deep, yDeep), cheap, 1e-12);

        LongTermBond line = callablePremium(made, "bondpremium-callsteep", CALL_DESK_RATIO_STEEP);
        Game city = made[0];
        if (!fixture("fixture: a callable ten-year, the households' book sold to the desk at " + CALL_DESK_RATIO_STEEP + ", the bank carrying"
                + " it over its face", line != null && line.discountOf(BANK) < 0)) return;
        Bank bank = city.getBank();
        line.moveFirstCallForTest(city.getMonth() + CALL_IN_STEEP);
        // Each month's accretion read as it runs (the probe after the settle, before DebtManager.processAllDebts()): its months to the
        // call, the bank's own, its step, what it carries, and the present value of the slice to the call at the yield the step implies.
        List<double[]> seen = new ArrayList<>();
        city.settleProbeForTest = after -> {
            if (!after || !city.getDebtManager().getDebt().contains(line)) return;
            Position p = Position.of(line);
            int callIn = line.monthsToFirstCall();
            double step = line.bankStep(), implied = p.carrying() > 0 ? (step + line.couponOwed() * p.share()) * 12 / p.carrying() : 0;
            double pv = Double.NaN;
            if (callIn > 0 && p.carrying() > 0) {
                double[] cut = java.util.Arrays.copyOf(slice(line.scheduleOwed(), p.share()), callIn);
                cut[callIn - 1] += p.face();
                pv = presentValue(cut, implied);
            }
            seen.add(new double[] { callIn, p.own(), step, p.carrying(), implied, pv });
        };
        for (int m = 0; m < CALL_IN_STEEP + 1 && line.monthsToFirstCall() > 0; m++) play(city);
        city.settleProbeForTest = null;
        double[] two = null, one = null;
        for (double[] r : seen) {
            out.printf("   at an accretion %d months from the call: own $%,.9fk, step $%,.9fk, carried $%,.9fk, the step's yield %.4f%%%n",
                    (int) r[0], r[1], r[2], r[3], r[4] * 100);
            if (r[0] == CALL_IN_STEEP && two == null) two = r;
            if (r[0] == 1 && one == null) one = r;
        }
        if (fixture("fixture: an accretion two months from the call, the bank carrying a premium at a yield under the treasury's floor",
                two != null && two[1] < 0 && two[4] < Debt.EFFECTIVE_RATE_FLOOR)) {
            closeRel("...its step's yield prices the slice to the call at what the bank carries: the interest method's, under the floor",
                    two[5], two[3], 1e-9);
        }
        if (fixture("fixture: an accretion a month from the call, a premium carried", one != null && one[1] < 0)) {
            close("...the month before the call takes the remainder whole", one[2], one[1], 0);
        }
        if (!fixture("fixture: the call is open", line.monthsToFirstCall() == 0 && city.canCall(line))) return;
        assertTrue("when the call opens no premium is left on the line", line.discountOf(BANK) >= -1e-9 * Math.max(1, line.bankPrincipal()));
        city.setCashForTest(Math.max(city.getCash(), 2 * line.getOustandingPrincipal()));
        double gains = bank.getPaperGains(), face = line.bankPrincipal();
        double paid = city.callLine(line);
        if (!fixture("fixture: the city called the line at 100", paid > 0 && !city.getDebtManager().getDebt().contains(line))) return;
        assertTrue("...and the bank booked no loss on the call", bank.getPaperGains() - gains >= -1e-9 * Math.max(1, face));
        play(city);
    }

    /* =====================================================================
       6. DISPOSAL
       ===================================================================== */

    /** The ten-year section 6's mixed book sells with the rates up, beside the twenty-year carried over its face. */
    static final int MIXED_YEARS = 10;

    /** How many times the premium on the twenty-year the bank's discount on the ten-year is made: over it, so the book's net is over nothing. */
    static final double MIXED_DISCOUNT_OVER = 2;

    /**
     * REV-BPM1's first finding: with a premium on one line and a discount on another, the book's unearned discount is their net, and
     * the disposal of the discount line took off no more than that net (Bank.unearnedLeaving(), capped at the book's own as main's
     * was): the gain short by the difference, which the next refresh's re-derivation then added to equity unexplained. Caused here:
     * the twenty-year settled at a premium, a ten-year sold with the rates up and the bank holding it at a discount over that premium,
     * and the ten-year bought back.
     */
    static void theMixedBook() throws Exception {
        out.println("   -- a buyback with both signs on the book: the discount line's own leaves whole, not the book's net");
        Settled s = premiumSettled("bondpremium-mixed", false, 20, false);
        if (!premiumFixture("a twenty-year line", s)) return;
        Game city = s.city();
        Bank bank = city.getBank();
        DebtManager ledger = city.getDebtManager();
        HouseholdBalance hb = city.getHouseholdBalance();
        double premium = -s.line().discountOf(BANK);
        ledger.setPolicyRate(ledger.getPolicyRate() + HoldersCheck.PREMIUM_RISE);
        city.strikeTheCurve();
        HoldersCheck.setSpare(hb);
        // Grown a quarter at a time until the model's quote leaves the bank, the residual buyer, its discount over the premium.
        double ask = Math.max(100 * PriceLevel.FACTOR, hb.spareForPaper() * .01);
        for (int tries = 0; tries < 40; tries++) {
            HoldersCheck.splitTheSale(city, ask, MIXED_YEARS);
            DebtQuote q = city.quoteLongBond(ask, MIXED_YEARS, 100 * PriceLevel.FACTOR);
            if (q.auction().fills().bank() * (q.faceValue() - q.cashReceived()) / q.faceValue() >= MIXED_DISCOUNT_OVER * premium) break;
            ask *= 1.25;
        }
        List<Debt> had = new ArrayList<>(ledger.getDebt());
        final double sale = ask;
        quietly(() -> city.handleLongBondLogic(sale, MIXED_YEARS, 100 * PriceLevel.FACTOR));
        Debt line = HoldersCheck.newPiece(ledger, had);
        play(city);
        if (!fixture("fixture: a ten-year sold with the rates up and settled, the bank holding part of it at a discount", line != null
                && ledger.getDebt().contains(line) && line.bankPrincipal() > 0 && line.discountOf(BANK) > 0)) return;
        double own = line.discountOf(BANK), net = ledger.bankUnearnedDiscount(), carried = bank.getUnearnedDiscount();
        out.printf("   the ten-year: $%,.6fk of face, its own discount $%,.6fk; the twenty-year's $%,.6fk; the book's net $%,.6fk%n",
                line.bankPrincipal(), own, s.line().discountOf(BANK), net);
        if (!fixture("fixture: ...the twenty-year still over its face, so the book's net is over nothing and under the ten-year's own (a"
                + " cap at the book's would take the net)", s.line().discountOf(BANK) < 0 && net >= 0 && net < own)) return;
        double principal = line.getOustandingPrincipal(), bankFace = line.bankPrincipal();
        city.setCashForTest(Math.max(city.getCash(), 2 * principal));
        Buyback.Result deal = city.quoteBuyback(line, principal, Double.NaN);
        double struck = city.bankBuybackGain(line, deal);
        double equity = bank.equity(), gains = bank.getBuybackGains(), restruck = bank.getDiscountRestruck();
        city.repurchaseDebt(line);
        if (!fixture("fixture: the buyback retired the ten-year, the bank paid for its part", !ledger.getDebt().contains(line) && deal.bankPaid() > 0)) return;
        double expected = deal.bankPaid() - (bankFace - own);
        out.printf("   the bank was paid $%,.6fk for face it carried at $%,.6fk; a cap at the book's net would have taken $%,.6fk off%n",
                deal.bankPaid(), bankFace - own, Math.min(own, net));
        closeRel("the buyback booked the price less what the bank carried the ten-year at, its own discount whole", bank.getBuybackGains() - gains,
                expected, 1e-9);
        closeRel("...as its card struck it before the buyback (Game.bankBuybackGain())", struck, expected, 1e-9);
        closeRel("...its equity moved by that", bank.equity() - equity, expected, 1e-9);
        closeRel("...its unearned discount fell by the ten-year's own, whole", carried - bank.getUnearnedDiscount(), own, 1e-9);
        close("...apart from any re-strike: none", bank.getDiscountRestruck() - restruck, 0, 0);
        pair("after the buyback, the twenty-year's premium left", city);
        play(city);
        pair("a month on, the refresh re-deriving the book's figure", city);
    }

    static void theDisposal() throws Exception {
        out.println("\n--- 6. disposal: a buyback and a sale to the central bank book their result against what the bank carries,"
                + " the premium in it, as gains on paper ---");
        out.println("   -- a buyback of the line");
        Settled s = premiumSettled("bondpremium-buyback", false, 20, false);
        if (!premiumFixture("a twenty-year line", s)) return;
        Game city = s.city();
        Debt line = s.line();
        Bank bank = city.getBank();
        double principal = line.getOustandingPrincipal(), bankFace = line.bankPrincipal(), own = line.discountOf(BANK);
        city.setCashForTest(Math.max(city.getCash(), 2 * principal));
        Buyback.Result deal = city.quoteBuyback(line, principal, Double.NaN);
        double equity = bank.equity(), gains = bank.getBuybackGains(), restruck = bank.getDiscountRestruck();
        city.repurchaseDebt(line);
        out.printf("   the bank held $%,.6fk of face carried at $%,.6fk, and was paid $%,.6fk for it%n", bankFace, bankFace - own, deal.bankPaid());
        if (!fixture("fixture: the buyback retired the line, the bank paid for its part", !city.getDebtManager().getDebt().contains(line) && deal.bankPaid() > 0)) return;
        closeRel("its equity moved by the price against what it carried the line at: its own discount, the premium, in it",
                bank.equity() - equity, deal.bankPaid() - (bankFace - own), 1e-9);
        closeRel("...named as the buyback's gain or loss (Bank.sellPaperBack()), apart from the desks'", bank.getBuybackGains() - gains,
                deal.bankPaid() - (bankFace - own), 1e-9);
        close("...apart from any re-strike: none", bank.getDiscountRestruck() - restruck, 0, 0);
        play(city);

        out.println("   -- a sale to the central bank, by its dial");
        Settled q = premiumSettled("bondpremium-qe", false, 20, false);
        if (!premiumFixture("a twenty-year line", q)) return;
        Game qe = q.city();
        Bank qbank = qe.getBank();
        DebtManager ledger = qe.getDebtManager();
        double bookIn = ledger.bankBook(), unearnedIn = ledger.bankUnearnedDiscount();
        double[] atProbe = new double[5], desk = { 0 };
        qe.settleProbeForTest = after -> {
            if (after) return;
            atProbe[0] = ledger.bankBook();
            atProbe[1] = ledger.bankUnearnedDiscount();
            atProbe[2] = qbank.getPaperGains();
            atProbe[3] = qbank.getPaperSoldToCentralBank();
            atProbe[4] = qbank.getDiscountRestruck();
            desk[0] = deskPaid(qe);
        };
        qe.getCentralBank().setTargetShare(.3);
        play(qe);
        qe.settleProbeForTest = null;
        // What the bank carried what it sold at: its book less its unearned discount fell by that, and rose by what the desks paid.
        double sold = bookIn - atProbe[0], left = unearnedIn - atProbe[1], carried = (sold - left) + desk[0];
        out.printf("   the bank's book fell $%,.6fk, for $%,.6fk from the central bank; the desks paid $%,.6fk in the month%n", sold, atProbe[3],
                desk[0]);
        if (!fixture("fixture: the central bank bought part of the bank's paper at the top of the month", sold > 0 && atProbe[3] > 0)) return;
        closeRel("the bank booked the sale's result against what it carried the face at, the premium in it (the desks' lots at their"
                + " cost taken out)", atProbe[2], atProbe[3] - carried, 1e-9);
        close("...and re-struck nothing", atProbe[4], 0, 0);
    }

    /* =====================================================================
       7. THE DESK'S PATH
       ===================================================================== */

    static void theDesk() throws Exception {
        out.println("\n--- 7. the desk's path: the households, the businesses, the world and the central bank selling the bank paper over"
                + " its face: each at its cost, nothing booked the day it buys ---");
        theHouseholdsDesk();
        theFirmsDesk();
        theWorldsDesk();
        theCentralBanksSale();
    }

    /** A city whose paper stands over its face: 13a's town, its line sold with the rates up, the rates then taken down and a month played. */
    static Game overFace(String label) throws Exception {
        HoldersCheck.Reopening fix = HoldersCheck.reopeningFixture(label, false, HoldersCheck.PREMIUM_RISE);
        Game city = fix.city();
        if (fix.line() == null) return null;
        DebtManager ledger = city.getDebtManager();
        ledger.setPolicyRate(ledger.getPolicyRate() - HoldersCheck.PREMIUM_RISE);
        city.strikeTheCurve();
        play(city);
        return city;
    }

    static void theHouseholdsDesk() throws Exception {
        out.println("   -- the households (HouseholdBalance.sellPaperForSpread(), the path that carried AUTO2 seed 4's -80.6M on ASH2's rule)");
        Game city = overFace("bondpremium-desk-households");
        if (!fixture("fixture: the town sold its line", city != null)) return;
        HouseholdBalance hb = city.getHouseholdBalance();
        Bank bank = city.getBank();
        if (!fixture("fixture: the households hold paper, and it stands over its face on the curve", hb.totalPaper() > 0 && hb.getPaperRatio() > 1)) return;
        double held = hb.totalPaper(), gains = bank.getPaperGains(), unearned = bank.getUnearnedDiscount(), restruck = bank.getDiscountRestruck();
        double cash = bank.getCash();
        double raised = hb.sellPaperForSpread(0, bank.depositRate());     // the spread made to vanish, as HoldersCheck section 4
        double sold = held - hb.totalPaper();
        out.printf("   they sold $%,.6fk of face for $%,.6fk%n", sold, raised);
        if (!fixture("fixture: they sold the desk some, over its face", sold > 0 && raised > sold)) return;
        closeRel("the bank paid them what they raised", cash - bank.getCash(), raised, 1e-9);
        // The desk hands the bank the lines' discounts, face less paid line by line (Debt.sell()), and books (face less discount) less
        // price: nothing, but for the rounding of a sum over the lines, an ulp of the money each and two for the differences.
        bookedNothing("...and booked nothing the day it bought (until BPM1 a loss of the premium)", bank.getPaperGains() - gains,
                Math.max(raised, sold), termPaper(city));
        closeRel("...its unearned discount fell by the premium it paid: carried, to be amortised", bank.getUnearnedDiscount() - unearned,
                sold - raised, 1e-9);
        close("...the book's figure moved with it, so nothing was re-struck", bank.getDiscountRestruck() - restruck, 0, 0);
        close("...the carried figure the book's", heldGap(city), 0, heldTolerance(city));
        play(city);
    }

    /** HoldersCheck's loose desk (its theFirmDeskSplit()): two pieces held by every holder, the businesses' bought back over face by the real desk. */
    static void theFirmsDesk() {
        out.println("   -- the businesses (OutwardInvestment.recall(), on two loose pieces)");
        Game city = ShortSellingCheck.lineOff(new Game(GameFiles.scratch("bondpremium-desk-firms")));
        DebtManager ledger = city.getDebtManager();
        OutwardInvestment outward = city.getOutwardInvestment();
        Bank bank = city.getBank();
        LongTermBond a = new LongTermBond(40, 120, 1, .05), b = new LongTermBond(50, 120, 1, .05);
        for (LongTermBond p : new LongTermBond[] { a, b }) {
            p.moveToHouseholds(2);
            p.moveToCentralBank(3);
            p.moveToWorld(4);
            p.moveToFirms(5);
        }
        ledger.setDebt(new ArrayList<>(List.of(a, b)));
        String sector = Sectors.KEYS[0];
        city.getEconomyManager().setSectorCash(sector, 0);
        outward.takeAllotment(sector, 0, ledger.firmPrincipal(), city.getEconomyManager());
        outward.setPaperBook(1.07, .05);                       // their paper at 107 per 100 of face
        double ownA = a.discountOf(BANK), ownB = b.discountOf(BANK), firmFace = ledger.firmPrincipal();
        double gains = bank.getPaperGains(), unearned = bank.getUnearnedDiscount(), cash = bank.getCash(), restruck = bank.getDiscountRestruck();
        double take = firmFace / 2;
        double paid = outward.recall(sector, take * outward.getPaperRatio(), city.getEconomyManager());
        double moved = firmFace - ledger.firmPrincipal();
        out.printf("   the businesses sold $%,.6fk of face for $%,.6fk%n", moved, paid);
        if (!fixture("fixture: the desk bought their paper over its face", moved > 0 && paid > moved)) return;
        closeRel("the bank paid what their tills received", cash - bank.getCash(), paid, 1e-12);
        close("...and booked nothing the day it bought", bank.getPaperGains() - gains, 0, 0);
        closeRel("...its own discount on the two pieces fell by the premium it paid, at one price a face", (a.discountOf(BANK) - ownA)
                + (b.discountOf(BANK) - ownB), moved - paid, 1e-12);
        closeRel("...its unearned discount the same: carried", bank.getUnearnedDiscount() - unearned, moved - paid, 1e-12);
        close("...nothing re-struck", bank.getDiscountRestruck() - restruck, 0, 0);
        close("...the carried figure the book's", heldGap(city), 0, heldTolerance(city));
    }

    static void theWorldsDesk() throws Exception {
        out.println("   -- the world (Game.worldPaperLeavesWithTheMoney(): the paper goes home with the money, sold the desk at market value)");
        HoldersCheck.Reopening fix = HoldersCheck.reopeningFixture("bondpremium-desk-world", false, HoldersCheck.PREMIUM_RISE);
        Game city = fix.city();
        DebtManager ledger = city.getDebtManager();
        CapitalFlows hot = city.getCapitalFlows();
        Bank bank = city.getBank();
        // The world caused to hold a line sold with the rates up (CallCheck's appetite: a tenth of the hot money it had), then the rates down.
        CallCheck.worldWantsPaper(city);
        city.setCashForTest(Founding.WEALTHY_CASH);
        final double ask = Math.max(100 * PriceLevel.FACTOR, city.getHouseholdBalance().spareForPaper() * .2);
        quietly(() -> city.handleLongBondLogic(ask, 10, 100 * PriceLevel.FACTOR));
        play(city);
        if (!fixture("fixture: the world took part of a line sold with the rates up", ledger.worldPrincipal() > 0)) return;
        ledger.setPolicyRate(ledger.getPolicyRate() - HoldersCheck.PREMIUM_RISE);
        city.strikeTheCurve();
        play(city);
        // A departure caused as HoldersCheck section 11 causes it: the stock well past what the spread would keep.
        double[] arr = hot.toSaveArray();
        arr[0] = 4 * Math.max(hot.getStock(), hot.getTarget()) + 1;
        hot.restore(arr);
        // ...and booked on the bank's side as CallCheck.worldWantsPaper() books its stock: the deposits the stock is, and the money they
        // brought in its reserves, so the bank's equity is what it was and the month's bridge reads the departure, not the hand.
        double added = hot.getStock() - bank.getForeignDeposits();
        bank.setForeignDeposits(hot.getStock());
        bank.setCash(bank.getCash() + added);
        double paperIn = hot.getPaper();
        play(city);
        double gone = paperIn - city.getPrincipalToWorld() - hot.getPaper();   // HoldersCheck section 11's reading of it
        double paid = city.getPaperBoughtFromWorld();
        out.printf("   $%,.6fk of the world's paper went home with its money, sold the desk for $%,.6fk%n", gone, paid);
        if (!fixture("fixture: the world's paper left with the money, sold the desk over its face", gone > 0 && paid > gone && !hot.isStopped())) return;
        close("the month's gains on paper: nothing booked for what the desk bought over face", bank.thisMonth(Bank.Line.PAPER_GAINS), 0,
                1e-9 * Math.max(1, paid));
        close("...nothing re-struck", bank.getDiscountRestruck(), 0, 0);
        close("...the carried figure the book's", heldGap(city), 0, heldTolerance(city));
    }

    static void theCentralBanksSale() throws Exception {
        out.println("   -- the central bank selling its own back, its dial taken down (Game.openMarketOperation())");
        HoldersCheck.Reopening fix = HoldersCheck.reopeningFixture("bondpremium-desk-cb", false, HoldersCheck.PREMIUM_RISE);
        Game city = fix.city();
        DebtManager ledger = city.getDebtManager();
        CentralBank cb = city.getCentralBank();
        Bank bank = city.getBank();
        cb.setTargetShare(.3);
        play(city);
        if (!fixture("fixture: the central bank bought part of the line by its dial", fix.line() != null && ledger.centralBankPrincipal() > 0)) return;
        ledger.setPolicyRate(ledger.getPolicyRate() - HoldersCheck.PREMIUM_RISE);
        city.strikeTheCurve();
        play(city);
        double bookIn = ledger.bankBook(), unearnedIn = ledger.bankUnearnedDiscount();
        double[] atProbe = new double[5], desk = { 0 };
        city.settleProbeForTest = after -> {
            if (after) return;
            atProbe[0] = ledger.bankBook();
            atProbe[1] = ledger.bankUnearnedDiscount();
            atProbe[2] = bank.getPaperGains();
            atProbe[3] = bank.getPaperBoughtFromCentralBank();
            atProbe[4] = bank.getDiscountRestruck();
            desk[0] = deskPaid(city);
        };
        cb.setTargetShare(0);
        play(city);
        city.settleProbeForTest = null;
        double bought = atProbe[0] - bookIn;
        out.printf("   the bank's book rose $%,.6fk, for $%,.6fk to the central bank; the desks paid $%,.6fk in the month%n", bought, atProbe[3],
                desk[0]);
        if (!fixture("fixture: the central bank sold the bank paper over its face at the top of the month", bought > 0 && atProbe[3] > bought)) return;
        close("the bank booked nothing for what it bought", atProbe[2], 0, 1e-9 * Math.max(1, atProbe[3]));
        closeRel("...its unearned discount fell by the premium it paid: carried (the desks' lots at their cost taken out)",
                atProbe[1] - unearnedIn, bought - atProbe[3] - desk[0], 1e-9);
        close("...nothing re-struck", atProbe[4], 0, 0);
    }

    /* =====================================================================
       8. THE EQUITY BRIDGE AND THE MONEY AUDIT, TO THE CENT
       ===================================================================== */

    static void theBridge() throws Exception {
        out.println("\n--- 8. the equity bridge and the money audit to the cent, over the premium's settle and the month after ---");
        HoldersCheck.Reopening fix = HoldersCheck.reopeningFixture("bondpremium-bridge", false, HoldersCheck.PREMIUM_RISE, .001);
        Game city = fix.city();
        Debt line = fix.line();
        if (!fixture("fixture: the town sold its line", line != null)) return;
        Bank bank = city.getBank();
        HoldersCheck.Premium p = HoldersCheck.reopenAtAPremium(city, line);
        if (!fixture("fixture: ...and reopened it at a premium", p.sameLine() && p.proceeds() > p.face())) return;
        for (String month : new String[] { "the settle's month", "the month after" }) {
            double equity = bank.equity();
            MoneyAudit.Result r = play(city);
            Bank.EquityMovement m = bank.equityMovement();
            out.printf("   %s: the bank's equity $%,.6fk to $%,.6fk; the audit moved $%,.2fk, its residual %.9f%n", month, equity, bank.equity(),
                    r.moved(), r.residual);
            close(month + ": the movement opens where the equity stood and closes where it stands", m.closing() - m.opening(), bank.equity() - equity,
                    MoneyAudit.CENT);
            close(month + ": ...every dollar of it named, to the cent, a re-strike none of them", m.residual(), 0, MoneyAudit.CENT);
            close(month + ": ...its equity's parts adding up to the cent", bank.equitySplitResidual(), 0, MoneyAudit.CENT);
            close(month + ": the money audit closes to the cent", r.residual, 0, MoneyAudit.CENT);
        }
    }

    /** ...and every month every section played (section 8's second half, after section 11). */
    static void everyMonth() {
        out.println("\n--- 8 (continued). every month this harness played closed the audit and the bank's equity bridge, and re-struck nothing ---");
        out.printf("   %d months played: %d broke the audit, %d the bridge, %d re-struck past the book's rounding (the most any month re-struck %.3g)%n",
                monthsPlayed, auditBroken, bridgeBroken, restruckMonths, restruckRounding);
        assertTrue("fixture: the harness played months", monthsPlayed > 0);
        assertTrue("every month the money audit closed within its tolerance (a cent at the least)", auditBroken == 0);
        assertTrue("every month the bank's equity movement left nothing unexplained", bridgeBroken == 0);
        assertTrue("no month re-struck anything of the bank's discount: no premium was ever a capital loss", restruckMonths == 0);
    }

    /* =====================================================================
       9. THROUGH A SAVE
       ===================================================================== */

    static void throughASave() throws Exception {
        out.println("\n--- 9. through a save: the signed discount crosses it to the bit, and the reloaded month is the live one's ---");
        Settled s = premiumSettled("bondpremium-save", false, 20, false);
        if (!premiumFixture("a twenty-year line", s)) return;
        Game city = s.city();
        Debt line = s.line();
        if (!fixture("fixture: the bank carries the line over its face", line.discountOf(BANK) < 0)) return;
        final Game[] back = new Game[1];
        quietly(() -> {
            city.saveGame(3, "a premium carried");
            back[0] = ShortSellingCheck.lineOff(new Game(city.getGameFiles()));
            back[0].quietTheWorldForTheD();   // the harness's flag, not the save's (HoldersCheck section 6)
            back[0].holdCausesOfDeathOff();
            back[0].loadGameSave(3);
            back[0].getForeignAccounts().pinRate(city.getForeignAccounts().getRate());
            for (String key : Sectors.KEYS) back[0].getBusinessInvestment().holdSector(key);   // the holds are the harness's too
        });
        Game twin = back[0];
        Debt again = null;
        for (Debt d : twin.getDebtManager().getDebt()) {
            if (!d.isForeign() && d.getDuration() == line.getDuration() && d.getMonthStarted() == line.getMonthStarted()
                    && d.getFaceValue() == line.getFaceValue()) again = d;
        }
        if (!fixture("fixture: the reloaded city has the line", again != null)) return;
        assertTrue("the bank's own discount on the line, below nothing, is the saved one to the bit",
                again.discountOf(BANK) == line.discountOf(BANK));
        // The bank carries no slot in the save: what it carries is struck from the book's lines at a load, and the live one is moved by each sale
        // and step beside them, so the two are a rounding of a sum apart (the held pair's, section 10).
        double book = city.getDebtManager().bankUnearnedDiscount(), carried = twin.getBank().getUnearnedDiscount();
        assertTrue("...and the book's, to the bit: the bank's unearned discount struck from it", carried == book && book == twin.getDebtManager().bankUnearnedDiscount());
        close("...which is what the live bank carries, to the rounding of its sum", carried, city.getBank().getUnearnedDiscount(), heldTolerance(city));
        assertTrue("...so its next month's step is the live one's to the bit", again.bankStep() == line.bankStep());
        play(city);
        play(twin);
        String apart = HoldersCheck.firstDifference(HoldersCheck.cityFigures(city), HoldersCheck.cityFigures(twin));
        report("the month after, the reloaded city's figures are the live one's, bit for bit", apart.isEmpty(), apart);
        assertTrue("...the line's discount still the live one's", again.discountOf(BANK) == line.discountOf(BANK));
    }

    /* =====================================================================
       10. THE HELD PAIR
       ===================================================================== */

    static void theHeldPair() throws Exception {
        out.println("\n--- 10. the held pair: the bank's unearned discount as it carries it against the book's, after each writer BPM1 adds"
                + " or changes, nothing re-struck between ---");
        Settled s = premiumSettled("bondpremium-held", false, 20, false);
        if (!premiumFixture("a twenty-year line", s)) return;
        Game city = s.city();
        Bank bank = city.getBank();
        HouseholdBalance hb = city.getHouseholdBalance();
        CentralBank cb = city.getCentralBank();
        pair("after the premium's settle (Debt.settled(), signed)", city);
        play(city);
        pair("after a month's accretion of the premium (Debt.bankStep())", city);
        if (fixture("fixture: the households hold paper over its face", hb.totalPaper() > 0 && hb.getPaperRatio() > 1)) {
            double held = hb.totalPaper();
            hb.sellPaperForSpread(0, bank.depositRate());
            assertTrue("fixture: ...and sold the desk some", hb.totalPaper() < held);
            pair("after the households' desk at a premium (Debt.sell())", city);
        }
        cb.setTargetShare(.3);
        play(city);
        pair("after the central bank bought from the bank (Debt.pass(), the premium leaving at its share)", city);
        cb.setTargetShare(0);
        play(city);
        pair("after the central bank sold back at its price (Debt.sell())", city);
    }

    static void pair(String when, Game g) {
        out.printf("   %s: carried $%,.9fk, the book's $%,.9fk%n", when, g.getBank().getUnearnedDiscount(), g.getDebtManager().bankUnearnedDiscount());
        close(when + ": the two agree", heldGap(g), 0, heldTolerance(g));
        close("...and nothing was re-struck to make them", g.getBank().getDiscountRestruck(), 0, 0);
    }

    /* =====================================================================
       12. THE BANK TAB'S BALANCE SHEET
       ===================================================================== */

    /** How many months section 12 plays past the premium's settle, so the sheet a year ago carries the premium too. */
    static final int SHEET_YEAR = 13;

    /**
     * The Bank tab's two bars as its own BankScreen.sheetSegments() works them out for a city, undrawn: a window bound to the city and
     * never shown (UserInterface(Game), as BuildMenuCheck binds one), the screen's members read by reflection, being its package's.
     * The bars' lengths, their ticks, their words, and the screen's own money words (BankScreen.m()) to read the words against.
     */
    record SheetBars(double owns, double owes, List<Pieces.Tick> ownsTicks, List<Pieces.Tick> owesTicks, String ownsWords,
                     String owesWords, java.util.function.DoubleFunction<String> money) {
        @SuppressWarnings("unchecked")
        static SheetBars of(Game g) throws Exception {
            UserInterface ui = new UserInterface(g);
            java.lang.reflect.Field f = UserInterface.class.getDeclaredField("bankScreen");
            f.setAccessible(true);
            Object screen = f.get(ui);
            java.lang.reflect.Method segments = screen.getClass().getDeclaredMethod("sheetSegments");
            segments.setAccessible(true);
            Object bars = segments.invoke(screen);
            java.lang.reflect.Method m = screen.getClass().getDeclaredMethod("m", double.class);
            m.setAccessible(true);
            double owns = 0, owes = 0;
            for (Pieces.Segment seg : (List<Pieces.Segment>) part(bars, "owns")) owns += seg.amount();
            for (Pieces.Segment seg : (List<Pieces.Segment>) part(bars, "owes")) owes += seg.amount();
            return new SheetBars(owns, owes, (List<Pieces.Tick>) part(bars, "ownsTicks"), (List<Pieces.Tick>) part(bars, "owesTicks"),
                    (String) part(bars, "ownsWords"), (String) part(bars, "owesWords"), x -> {
                        try { return (String) m.invoke(null, x); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
                    });
        }

        static Object part(Object record, String name) throws Exception {
            java.lang.reflect.Method a = record.getClass().getDeclaredMethod(name);
            a.setAccessible(true);
            return a.invoke(record);
        }

        /** The first tick whose name starts so (null: the year ago's, which has none), or null. */
        static Pieces.Tick named(List<Pieces.Tick> ticks, String start) {
            for (Pieces.Tick t : ticks) if (start == null ? t.name() == null : t.name() != null && t.name().startsWith(start)) return t;
            return null;
        }
    }

    /**
     * REV-BPM1's P2 (its second look, 2026-11-29): the premium drawn on the owns bar alone left both bars the premium past the totals
     * their words and the key say. The sheet nets a premium from what the bank owes (the discount line, signed), and the tab says so
     * on every part of it: the owes bar drawn whole, the premium the tick at its net, as the owns bar draws its allowance.
     */
    static void theSheetOnTheTab() throws Exception {
        out.println("\n--- 12. the Bank tab's balance sheet: a net premium where the sheet has it, against what the bank owes, the same on the"
                + " bars, the words, the totals and the ticks ---");
        Settled s = premiumSettled("bondpremium-sheet", false, 20, false);
        if (!premiumFixture("a twenty-year line", s)) return;
        Game city = s.city();
        for (int m = 0; m < SHEET_YEAR; m++) play(city);
        Bank bank = city.getBank();
        double premium = -bank.sheet(Bank.Sheet.UNEARNED_DISCOUNT), premiumThen = -bank.yearAgo(Bank.Sheet.UNEARNED_DISCOUNT);
        double assets = bank.sheet(Bank.Sheet.ASSETS), allowance = bank.sheet(Bank.Sheet.ALLOWANCE);
        double liabilities = bank.sheet(Bank.Sheet.LIABILITIES), equity = bank.sheet(Bank.Sheet.EQUITY), net = bank.liabilitiesAndEquity();
        out.printf("   the sheet: assets $%,.6fk (set aside $%,.6fk), liabilities $%,.6fk, equity $%,.6fk; the premium $%,.6fk, a year ago $%,.6fk%n",
                assets, -allowance, liabilities, equity, premium, premiumThen);
        if (!fixture("fixture: the bank carries a net premium on the city's paper, and carried one a year ago, its equity over nothing",
                premium > 0 && bank.knowsYearAgo() && premiumThen > 0 && equity > 0)) return;
        SheetBars b = SheetBars.of(city);
        double tol = 1e-9 * Math.max(1, assets);
        out.printf("   the bars: owns $%,.6fk, owes $%,.6fk; \"%s\" / \"%s\"%n", b.owns(), b.owes(), b.ownsWords(), b.owesWords());
        close("the owns bar, drawn whole, less what it has set aside, ends at the sheet's assets: the premium is not on it", b.owns() + allowance,
                assets, tol);
        Pieces.Tick setAside = SheetBars.named(b.ownsTicks(), "Less allowance");
        if (allowance < 0 && fixture("fixture: ...its net tick is drawn", setAside != null)) {
            close("...its net tick at the sheet's assets", setAside.at(), assets, tol);
        }
        close("the owes bar, drawn whole, less the premium, ends at the sheet's liabilities and equity", b.owes() - premium, net, tol);
        Pieces.Tick less = SheetBars.named(b.owesTicks(), "Less premium");
        if (fixture("fixture: ...the premium is the tick at its net, named", less != null)) {
            close("...that tick at the sheet's liabilities and equity (the key's and the statement's total)", less.at(), net, tol);
            close("...which is the owns bar's net: the two bars meet at one figure", less.at(), assets, tol);
            assertTrue("...named with the premium the sheet carries", less.name().equals("Less premium " + b.money().apply(premium)));
        }
        assertTrue("the owns words say the sheet's assets (the key's and the statement's Total assets)",
                b.ownsWords().startsWith("Assets " + b.money().apply(assets) + " "));
        assertTrue("the owes words say the sheet's liabilities, net of the premium (the key's and the statement's Total liabilities)",
                b.owesWords().startsWith("Liabilities " + b.money().apply(liabilities) + " "));
        Pieces.Tick ownsThen = SheetBars.named(b.ownsTicks(), null), owesThen = SheetBars.named(b.owesTicks(), null);
        if (fixture("fixture: a year ago is a tick on each bar", ownsThen != null && owesThen != null)) {
            close("a year ago the owns tick is the sheet's assets then", ownsThen.at(), bank.yearAgo(Bank.Sheet.ASSETS), tol);
            close("...the owes tick its liabilities and equity then, the premium then netted the same way", owesThen.at(),
                    bank.yearAgoLiabilitiesAndEquity(), tol);
            close("...and the two meet", ownsThen.at(), owesThen.at(), tol);
        }
    }

    /* =====================================================================
       11. THE PLAYED FINDING: THE ENSEMBLE'S ZERO_HOT SEED 1
       ===================================================================== */

    /**
     * The seed played, and the month CBK3's replay crossed (docs/queue/BPM1.md: seed 4, m176, a re-strike of -1,730.02 on equity of 1,684.62).
     * GDV2 (2026-12-18): on the batch's path (the crews' price abroad, the debt priced on a year of output) seed 4's town struck its term lines at 1.42% and 1.55% and its bank's
     * discount fell to 0.179 by m163 with nothing sold to m224, so it never carried a premium; seed 1's carries one in 119 months.
     */
    static final int REPLAY_SEED = 1, REPLAY_CROSSING = 176;
    /** Played to here: past the crossing by two years. */
    static final int REPLAY_END = REPLAY_CROSSING + 24;
    /** The ensemble's ZERO_HOT (the runner in tools/ensemble/): the autopilot at TARGET, held at 0% from HOT_START for HOT_ZERO_MONTHS. */
    static final double TARGET = .02;
    static final int HOT_START = 42, HOT_ZERO_MONTHS = 240;

    static boolean stuck;
    static int premiumMonths;
    static double mostCarried;

    static void thePlayedFinding() throws Exception {
        out.println("\n--- 11. the played finding: the ensemble's ZERO_HOT seed " + REPLAY_SEED + " played past m" + REPLAY_CROSSING
                + ", every month held ---");
        System.setProperty("playtest.seed", Integer.toString(REPLAY_SEED));
        GameFiles files = GameFiles.scratch("bondpremium-zero-hot");
        PrintStream was = LongPlaytest.out;
        LongPlaytest.out = quiet;
        final Game[] made = new Game[1];
        int before = monthsPlayed, auditBefore = auditBroken, bridgeBefore = bridgeBroken, restruckBefore = restruckMonths;
        try {
            quietly(() -> {
                made[0] = new Game(files, LongPlaytest.played(null));
                made[0].run();
                foundAndPlay(made[0]);
            });
        } finally {
            LongPlaytest.out = was;
        }
        Game g = made[0];
        Bank bank = g.getBank();
        out.printf("   played to m%d%s: %d months held; %d of them the bank carried a premium on a line, at most $%,.3fk%n", g.getMonth(),
                stuck ? " (stuck)" : "", monthsPlayed - before, premiumMonths, mostCarried);
        out.printf("   at m%d: the bank's equity $%,.9fk, its net income $%,.9fk, its gains on paper $%,.9fk, its unearned discount $%,.9fk%n",
                g.getMonth(), bank.equity(), bank.thisMonth(Bank.Line.NET), bank.thisMonth(Bank.Line.PAPER_GAINS), bank.getUnearnedDiscount());
        if (!fixture("fixture: the city was played past m" + REPLAY_CROSSING + " and not stuck", g.getMonth() >= REPLAY_END && !stuck)) return;
        assertTrue("fixture: ...and in some month its bank carried a premium on a line: the condition the finding was", premiumMonths > 0);
        assertTrue("every month of it the money audit closed", auditBroken == auditBefore);
        assertTrue("...the bank's equity bridge left nothing unexplained", bridgeBroken == bridgeBefore);
        assertTrue("...and nothing of the bank's discount was re-struck: no premium it paid was a loss to its capital", restruckMonths == restruckBefore);
    }

    /** Ensemble.applyPolicy()'s ZERO_HOT: the Policy screen's own setters, for the month about to run. */
    static void zeroHot(Game g) {
        int m = g.getMonth();
        DebtManager dm = g.getDebtManager();
        if (m >= HOT_START && m < HOT_START + HOT_ZERO_MONTHS) {
            if (dm.isAutopilot() || dm.getPolicyRate() != 0) dm.takeTheDial(0);
        } else {
            if (dm.getInflationTarget() != TARGET) dm.setInflationTarget(TARGET);
            if (!dm.isAutopilot()) dm.setAutopilot(true);
        }
    }

    static void run(Game g, int months) {
        for (int i = 0; i < months && !stuck && g.getMonth() < REPLAY_END; i++) {
            int was = g.getMonth();
            zeroHot(g);
            LongPlaytest.runPlayer(g, 1);
            if (g.getMonth() == was) stuck = true;
            held(g);
            // The ensemble's own columns, as its CSV prints them (%.9g), so the replay is matched to the run: the runner's ZERO_HOT-<seed>.csv
            // on these classes, and the box's in the batch's ensemble.
            if (g.getMonth() == REPLAY_CROSSING || g.getMonth() == REPLAY_END)
                out.println(String.format(java.util.Locale.ROOT, "   m%d as the ensemble's columns: pop %.9g fx %.9g m2 %.9g bank_capital_ratio %.9g"
                                + " bank_failures %.9g", g.getMonth(), (double) g.getPopulationManager().getPopulation(), g.getForeignAccounts().getRate(),
                        g.getM2(), g.getBank().capitalRatio(), (double) g.getBank().getFailures()));
            double carried = 0;
            for (Debt d : g.getDebtManager().getDebt()) if (!d.isForeign() && d.discountOf(BANK) < 0) carried -= d.discountOf(BANK);
            if (carried > 0) premiumMonths++;
            mostCarried = Math.max(mostCarried, carried);
        }
    }

    /** Ensemble.foundAndPlay(), line for line, with run() above in place of the driver's: keep it in step with the driver when that changes. */
    static void foundAndPlay(Game g) {
        int seed = REPLAY_SEED;
        g.getDebtManager().setInflationTarget(TARGET);
        g.getDebtManager().setAutopilot(true);
        g.setRolloverMode(LongPlaytest.ROLLOVER);
        g.setRescueMode(LongPlaytest.RESCUE_AUTO ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON);
        g.setFundDial(LongPlaytest.FUND_DIAL);
        LongPlaytest.seedMarket(g, seed);
        if (LongPlaytest.FOUNDING == Founding.Preset.INSANE) LongPlaytest.borrowForTheVillage(g);
        LongPlaytest.startAutomaticWorks(g);
        LongPlaytest.villageBuild(g, "House", 40 + seed % 4);
        LongPlaytest.villageBuild(g, "Convenience Store", 3);
        LongPlaytest.villageBuild(g, "Mixed Farm", 2);
        run(g, 3 + (seed / 4) % 3);
        LongPlaytest.villageBuild(g, "House", 20 + (seed / 12) % 3);
        run(g, 4);
        LongPlaytest.villageBuild(g, "Convenience Store", 2);
        LongPlaytest.villageBuild(g, "Construction Depot", 1);
        run(g, 5);
        LongPlaytest.advise(g);
        run(g, 6);
        LongPlaytest.ensureSchools(g);

        int stop = 0;
        while (g.getMonth() < REPLAY_END && !stuck) {
            stop++;
            int skip = switch (stop % 6) {
                case 0 -> 100;
                case 1 -> 12;
                case 2 -> 24;
                case 3 -> 60;
                case 4 -> 6;
                default -> 120;
            };
            skip = Math.min(skip, LongPlaytest.longestSkip());
            LongPlaytest.skipWatchingGround(g, Math.max(0, Math.min(skip, REPLAY_END - g.getMonth())), () -> run(g, 1));
            if (g.getMonth() >= REPLAY_END || stuck) break;
            LongPlaytest.ensureSchools(g);
            for (int move = 0; move < LongPlaytest.movesPerLook(); move++) {
                if (LongPlaytest.advise(g) == null) break;
                run(g, 1);
            }
            run(g, 2);
            if (stop % 19 == 0) {
                DebtManager m = g.getDebtManager();
                if (m.foreignWindowOpen() && m.foreignRate() < m.getRate()) {
                    double ask = Math.max(5_000, g.getEconomyManager().getMonthGdp() * .5 / Math.max(.01, LongPlaytest.fxRate(g)));
                    if (LongPlaytest.BORROW_AT_HOME) {
                        g.handleLongBondLogic(ask * Math.max(.01, LongPlaytest.fxRate(g)), 20, 100);
                    } else {
                        g.handleForeignLogic("Term", ask, 20, 100, false);
                    }
                }
            }
            if (stop % 13 == 0) {
                LandParcel spare = g.getLandManager().getMarket().bestValue();
                if (spare != null && spare.localPrice(g.getForeignAccounts().getRate()) < g.getCash() * .1) {
                    g.buyLandParcel(spare.getId());
                }
            }
            if (stop % 19 == 0) {
                BuildingsTemplate house = LongPlaytest.template(g, "House");
                if (house != null && g.getBuildingManager().getQuantity(house.getId()) > 60) {
                    g.homesDestroyed(house, 10);   // as LongPlaytest's (HO1)
                }
            }
        }
    }
}
