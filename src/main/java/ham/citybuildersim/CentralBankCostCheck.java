package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The central bank's paper at amortised cost (CBAC1): what it pays over face for the city's paper is its cost, carried and amortised
 * into its profit by the interest method over the paper's life, and not a loss the month it buys; a discount the same, accreted.
 *
 * WHY: until CBAC1 the central bank carried its paper at face, and booked what it paid over face as a loss on paper the month it
 * bought (CentralBank.buyPaper(): paperGains -= price - face). On main, HoldersCheck's reopening town with the rates four points down
 * and the dial at 30% bought $47.560865k of face for $48.918353k at m64, and that month's profit took the whole premium, -$1.357488k,
 * of a struck loss of -$3.400547k, carried against its equity (docs/queue/CBAC1-notes.md). A real central bank carries its bonds at
 * amortised cost: the Federal Reserve's "unamortized premiums" and "unamortized discounts" on securities held outright, amortised on
 * an effective-interest basis over the life (IFRS 9's effective interest rate; ASC 310-20-35-18), so the premium is a yield
 * adjustment, not a loss. BPM1 made the commercial bank's paper so; this is its brief's call 4, the central bank's.
 *
 * WHAT THIS HAS TO PROVE
 *
 *  1. The purchase: the central bank buys the city's paper over its face from the bank, and the month books nothing for it: no gain
 *     or loss on paper, its own discount on the lines and on its book both fall by the premium, it carries what it paid, and the
 *     month's profit is the sum of its lines with the month's step on the premium in it (on main: the premium whole, as a loss).
 *  2. The interest method: each month's step on its own discount is what it carries the line at times the yield that prices its slice
 *     of the line at that, less its coupon, struck apart from the model; the yield is level in every month it does not trade; the
 *     step is not straight-line's; and the profit books the lines' steps.
 *  3. Maturity: a two-year line bought at a premium and held to its end: the steps over its life sum to what it paid over face, it
 *     carries the line at its face to the cent in the month it is paid, and that month books no gain or loss.
 *  4. A sale, its dial taken down: the gain is the price less what it carried the face at, the lines' own discount on that face,
 *     not the price less face.
 *  5. A discount and a call: bought under face, the discount accretes into its profit; called at 100, what it had not yet earned of
 *     it is earned whole, its gain against what it carried.
 *  6. Every purchase path books nothing: the bank's (CentralBank.buyPaper()), the households', the world's, at issue and at auction,
 *     each on a bank of its own, and on the lines (Debt.sell(), reopenForCentralBank(), addOnForCentralBank()); then the paths a
 *     played city reaches with its dial past what the bank holds, each month with no sale and no call booking no gain.
 *  7. Money: every month this harness plays closes the money audit, and the remittance follows the profit struck: what it struck is
 *     what it remits, recovers or carries as a loss, and what it owed going into a month it paid.
 *  8. Through a save: its own discount crosses to the bit, its book's and every line's, and the reloaded month is the live one's;
 *     an old save (no slot for it, no key on the lines) loads carrying its paper at face, its saved figure, and buys at its cost
 *     from then on.
 *  9. The held pair: its own discount as its book carries it (CentralBank.getPaperDiscount()) against the lines' sum
 *     (DebtManager.centralBankUnearnedDiscount()), after each writer and in every month played.
 * 10. Its statements (CentralBankStatements): the income lines add to the profit struck and the sheet balances, each NOT ACCOUNTED
 *     FOR under a cent, with a premium carried on the sheet's premium line and the mark struck against what it carries.
 *
 * Every section causes its condition on a fixture of its own, in GameFiles.scratch (never a player's slots). `CentralBankCostCheck 4`
 * runs the fixture section 4 is in (sections 1, 4, 6, 8, 9 and 10 share the premium town; 2 and 3 the two-year line).
 */
public class CentralBankCostCheck {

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

    /** A fixture's assertion that says whether it held, so a section stops on a fixture that failed (counted) instead of reading past it. */
    static boolean fixture(String label, boolean ok) {
        assertTrue(label, ok);
        return ok;
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) {
            fails++;
            out.printf("%-72s FAIL  %,.9f != %,.9f%n", label, actual, expected);
        } else {
            out.printf("%-72s OK%n", label);
        }
    }

    static void closeRel(String label, double actual, double expected, double rel) {
        close(label, actual, expected, rel * Math.max(1e-9, Math.max(Math.abs(actual), Math.abs(expected))));
    }

    static void quietly(Runnable r) {
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(out); }
    }

    static boolean wanted(String[] args, int... sections) {
        if (args.length == 0) return true;
        for (String a : args) for (int s : sections) if (a.equals(Integer.toString(s))) return true;
        return false;
    }

    static final Debt.Holder CB = Debt.Holder.CENTRAL_BANK;

    /** The share of the city's term paper the central bank's dial is set to, to buy: the share CallCheck's section 5 and the probe used. */
    static final double DIAL = .3;

    /** How level the interest method's yield must stay in a month the central bank does not trade the line: BondPremiumCheck's. */
    static final double YIELD_LEVEL = BondPremiumCheck.YIELD_LEVEL;

    /* ----- the months played, held ----- */

    /** The months this harness played, and how many broke the audit, the held pair or the remittance (sections 7 and 9). */
    static int monthsPlayed, auditBroken, pairBroken, remitBroken;
    static double worstPair;

    static void play(Game g) {
        double dueIn = g.getCentralBank().getRemittanceDue();
        quietly(g::toggleNextMonth);
        held(g, dueIn);
    }

    static void held(Game g, double dueIn) {
        monthsPlayed++;
        MoneyAudit.Result r = g.getLastMoneyAudit();
        if (!(Math.abs(r.residual) <= MoneyAudit.tolerance(r.moved()))) {
            auditBroken++;
            out.printf("   m%d: the audit's residual %.6f%n", g.getMonth(), r.residual);
        }
        double gap = pairGap(g);
        worstPair = Math.max(worstPair, Math.abs(gap));
        if (!(Math.abs(gap) <= pairTolerance(g))) {
            pairBroken++;
            out.printf("   m%d: its own discount $%,.9fk on its book, $%,.9fk on the lines%n", g.getMonth(),
                    g.getCentralBank().getPaperDiscount(), g.getDebtManager().centralBankUnearnedDiscount());
        }
        CentralBank cb = g.getCentralBank();
        double struck = cb.getStruckProfit();
        double split = cb.getToRemit() + cb.getLossRecovered() - cb.getLossAdded() - struck;
        double paid = cb.getRemitted() - Math.max(0, dueIn);
        if (!(Math.abs(split) <= 1e-9 * Math.max(1, Math.abs(struck))) || !(Math.abs(paid) <= 1e-9 * Math.max(1, dueIn))) {
            remitBroken++;
            out.printf("   m%d: struck $%,.9fk, the split leaves $%,.9fk; owed going in $%,.9fk, remitted $%,.9fk%n", g.getMonth(), struck,
                    split, dueIn, cb.getRemitted());
        }
    }

    /** Its own discount as its book carries it, less the lines' sum. */
    static double pairGap(Game g) {
        return g.getCentralBank().getPaperDiscount() - g.getDebtManager().centralBankUnearnedDiscount();
    }

    /** The rounding of a sum over every line: BK1's tolerance, on its book. */
    static double pairTolerance(Game g) {
        DebtManager dm = g.getDebtManager();
        return 1e-9 * Math.max(1, Math.abs(dm.centralBankUnearnedDiscount()) + dm.centralBankPrincipal());
    }

    static void pair(String when, Game g) {
        out.printf("   %s: its book's own discount $%,.9fk, the lines' $%,.9fk%n", when, g.getCentralBank().getPaperDiscount(),
                g.getDebtManager().centralBankUnearnedDiscount());
        close(when + ": the two agree", pairGap(g), 0, pairTolerance(g));
        close("...and its face the lines' face", g.getCentralBank().getPaperHeld(), g.getDebtManager().centralBankPrincipal(),
                1e-6 * Math.max(1, g.getDebtManager().centralBankPrincipal()));
    }

    /** The central bank's position on one line: its face, its own discount, what it carries the line at, and the yield that carries it. */
    record Position(double face, double own, double carrying, double yield, double share) {
        static Position of(Debt line) {
            double face = line.centralBankPrincipal(), own = line.discountOf(CB), carrying = face - own;
            double outstanding = line.getOustandingPrincipal();
            double share = outstanding > 0 ? face / outstanding : 0;
            double yield = carrying > 0 && share > 0 ? Debt.effectiveRateOf(BondPremiumCheck.slice(line.scheduleOwed(), share), carrying) : 0;
            return new Position(face, own, carrying, yield, share);
        }

        /** The interest method's month, struck apart from Debt.holderStep() (the treasury's own solver): what it carries at its yield, less its coupon. */
        double step(Debt line) { return carrying * yield / 12 - line.couponOwed() * share; }
    }

    /** Every line the central bank holds, its own discount on it: read at the month's probe, before the step, and after the month. */
    static Map<Debt, Double> owns(DebtManager dm) {
        Map<Debt, Double> m = new HashMap<>();
        for (Debt d : dm.getDebt()) if (!d.isForeign() && (d.centralBankPrincipal() > 0 || d.discountOf(CB) != 0)) m.put(d, d.discountOf(CB));
        return m;
    }

    /** The month's step on every line, read off them: the own at the probe less the own after the month (a line gone has nothing left). */
    static double stepsTaken(Map<Debt, Double> atProbe) {
        double sum = 0;
        for (Map.Entry<Debt, Double> e : atProbe.entrySet()) sum += e.getValue() - e.getKey().discountOf(CB);
        return sum;
    }

    public static void main(String[] args) throws Exception {
        out = System.out;
        quiet = new PrintStream(OutputStream.nullOutputStream());
        // HoldersCheck's fixtures are borrowed: its streams, and the builders' rule its towns were written against (its main()).
        HoldersCheck.out = out;
        HoldersCheck.quiet = quiet;
        boolean buildersShort = BuildingManager.buildersShortOn;
        BuildingManager.buildersShortOn = false;
        try {
            if (wanted(args, 6)) thePathsAlone();
            if (wanted(args, 1, 4, 6, 8, 9, 10)) thePremiumTown();
            if (wanted(args, 2, 3)) toMaturity();
            if (wanted(args, 5)) theDiscountAndTheCall();
            everyMonth();
        } finally {
            BuildingManager.buildersShortOn = buildersShort;
        }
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
       6. EVERY PURCHASE PATH, ON A BANK OF ITS OWN AND ON THE LINES
       ===================================================================== */

    /** One of the central bank's purchases: what it pays for this much face. */
    interface Purchase { double buy(CentralBank cb, double price, double face); }

    static void thePathsAlone() {
        out.println("--- 6. every purchase path books nothing: each on a bank of its own, and on the lines ---");
        String[] names = { "from the bank or the businesses (buyPaper())", "from the households (buyPaperFromHouseholds())",
                "from the world (buyPaperFromWorld())", "at issue (buyAtIssue())", "at auction (buyAtAuction())" };
        Purchase[] paths = { CentralBank::buyPaper, CentralBank::buyPaperFromHouseholds, CentralBank::buyPaperFromWorld,
                CentralBank::buyAtIssue, CentralBank::buyAtAuction };
        double face = 100, price = 105;
        for (int i = 0; i < paths.length; i++) {
            CentralBank cb = new CentralBank();
            double equity = cb.equity(), m0 = cb.m0();
            double paid = paths[i].buy(cb, price, face);
            boolean ok = paid == price && cb.getPaperGains() == 0 && cb.monthProfit() == 0 && cb.getPaperHeld() == face
                    && cb.getPaperDiscount() == face - price && cb.getPaperCarried() == price
                    && cb.m0() - m0 == price && cb.equity() == equity;
            report("bought " + names[i] + " at 105 for 100: no gain, its cost carried", ok,
                    String.format("gains %.3f, own %.3f, carried %.3f, money made %.3f, equity moved %.3f", cb.getPaperGains(),
                            cb.getPaperDiscount(), cb.getPaperCarried(), cb.m0() - m0, cb.equity() - equity));
        }
        // The flows that do book: the step, a sale and a buyback, each against what it carries.
        CentralBank cb = new CentralBank();
        cb.buyPaper(105, 100);
        cb.takeAccretion(-.4);
        close("a month's step of -0.4 on that premium is the month's profit", cb.monthProfit(), -.4, 1e-12);
        close("...and leaves 4.6 of it carried: 104.6 for its 100", cb.getPaperCarried(), 104.6, 1e-12);
        cb.sellPaper(52.3, 50);
        close("half sold at 52.3, against the 52.3 it carried that half at, books nothing", cb.getPaperGains(), 0, 1e-12);
        close("...and half the premium left with it", cb.getPaperDiscount(), -2.3, 1e-12);
        cb.paperBoughtBack(50, 50, -2.3);
        cb.settleRedemptions();
        close("the rest called at 100, carried at 102.3: the 2.3 not yet amortised is a loss, booked at the call", cb.getPaperGains(), -2.3, 1e-12);
        close("...its book empty, no premium left on it", cb.getPaperDiscount() + cb.getPaperHeld(), 0, 1e-12);

        // ...and on the lines: the central bank's own discount on a line, signed, at its cost.
        LongTermBond line = new LongTermBond(1000, 24, 0, .05);
        line.markIssued(1000, .05);
        line.settled();
        line.reopenForCentralBank(100, 105, .03);
        close("its own par rolled into a line at 105 for 100: its own discount on the line -5", line.discountOf(CB), -5, 1e-12);
        line.sell(Debt.Holder.BANK, CB, 100, 104);
        close("...and 100 more bought of the bank for 104: -9, what it paid over face, the bank's own leaving with the face", line.discountOf(CB), -9, 1e-12);
        LongTermBond sold = new LongTermBond(1000, 24, 0, .05);
        sold.markIssued(1050, .03);
        sold.addOnForCentralBank(100, 0);
        close("its add-on to a sale at 105 per 100: -5, at the sale's own price", sold.discountOf(CB), -5, 1e-12);
    }

    /* =====================================================================
       1, 4, 6, 8, 9, 10. THE PREMIUM TOWN
       ===================================================================== */

    static void thePremiumTown() throws Exception {
        HoldersCheck.Reopening fix = HoldersCheck.reopeningFixture("cbcost-premium", false, HoldersCheck.PREMIUM_RISE);
        Game city = fix.city();
        if (!thePurchase(city)) return;
        pair("after the purchase and its month's step", city);
        theStatements(city);
        throughASave(city);
        theSale(city);
        thePlayedPaths(city);
    }

    static boolean thePurchase(Game city) {
        out.println("\n--- 1. the purchase: the central bank buys the city's paper over its face, and the month books nothing for it ---");
        DebtManager ledger = city.getDebtManager();
        CentralBank cb = city.getCentralBank();
        ledger.setPolicyRate(ledger.getPolicyRate() - HoldersCheck.PREMIUM_RISE);
        city.strikeTheCurve();
        play(city);
        double heldIn = cb.getPaperHeld(), ownIn = ledger.centralBankUnearnedDiscount(), bookIn = cb.getPaperDiscount(), carriedIn = cb.getPaperCarried();
        double[] probe = new double[6];
        AtomicReference<Map<Debt, Double>> atStep = new AtomicReference<>(Map.of());
        double[] expected = { 0 };
        city.settleProbeForTest = after -> {
            if (!after) {
                probe[0] = cb.getPaperHeld();
                probe[1] = cb.getBoughtPaper();
                probe[2] = cb.getPaperGains();
                probe[3] = ledger.centralBankUnearnedDiscount();
                probe[4] = cb.getPaperDiscount();
                probe[5] = cb.getPaperCarried();
                return;
            }
            atStep.set(owns(ledger));
            for (Debt d : atStep.get().keySet()) if (d.centralBankPrincipal() > 0 && d.discountOf(CB) != 0) expected[0] += Position.of(d).step(d);
        };
        cb.setTargetShare(DIAL);
        play(city);
        city.settleProbeForTest = null;
        double face = probe[0] - heldIn, paid = probe[1], premium = paid - face;
        out.printf("   m%d: it held $%,.6fk going in; bought $%,.6fk of face for $%,.6fk, a premium of $%,.6fk%n", city.getMonth(), heldIn,
                face, paid, premium);
        out.printf("   its gains on paper $%,.9fk; coupons $%,.6fk; the step $%,.9fk; reserves' interest $%,.6fk; profit struck $%,.6fk%n",
                cb.getPaperGains(), cb.getPaperCoupons(), cb.getPaperAccreted(), cb.getInterestOnReserves(), cb.getStruckProfit());
        if (!fixture("fixture: the central bank bought the city's paper by its dial, over its face", face > 0 && premium > 1e-6)) return false;
        close("the purchase booked nothing: no gain or loss on paper at the probe (on main, the premium as a loss)", probe[2], 0, 0);
        closeRel("...its own discount on the lines fell by the premium: what it paid over face, carried", probe[3] - ownIn, face - paid, 1e-9);
        closeRel("...its book's the same", probe[4] - bookIn, face - paid, 1e-9);
        closeRel("...so it carries what it bought at what it paid", probe[5] - carriedIn, paid, 1e-9);
        close("the month's step is the interest method's on every line it holds, struck apart", cb.getPaperAccreted(), expected[0],
                1e-9 * Math.max(1, cb.getPaperCarried()));
        close("...the steps taken off the lines are what its profit booked", cb.getPaperAccreted(), stepsTaken(atStep.get()),
                1e-9 * Math.max(1, cb.getPaperCarried()));
        assertTrue("...a premium amortising: the step takes from its profit, and a small part of the premium", cb.getPaperAccreted() < 0
                && -cb.getPaperAccreted() < premium / 12);
        double lines = cb.getWindowInterest() + cb.getAdvancesInterest() + cb.getPaperCoupons() + cb.getPaperAccreted() + cb.getPaperGains()
                - cb.getInterestOnReserves();
        close("its profit struck is the sum of its lines, the step in it", cb.getStruckProfit(), lines, 1e-9 * Math.max(1, Math.abs(lines)));
        out.printf("   (on main the same month would have struck $%,.6fk: the premium whole in it)%n",
                cb.getStruckProfit() - cb.getPaperAccreted() - premium);
        return true;
    }

    /* ----- 10. its statements ----- */

    static void theStatements(Game city) {
        out.println("\n--- 10. its statements: the income lines add to the profit, the sheet balances, a premium on its line ---");
        CentralBank cb = city.getCentralBank();
        DebtManager ledger = city.getDebtManager();
        SectorStatements.Table inc = CentralBankStatements.income(cb, city.getForeignAccounts().getVaultInterest());
        SectorStatements.Table sh = CentralBankStatements.sheet(cb, ledger.centralBankMarketValue(), ledger.centralBankMarkGain());
        double cent = CentralBankStatements.CENT;
        close("the income lines add to the profit struck", inc.now(CentralBankStatements.I_PROFIT), cb.getStruckProfit(), cent);
        close("...with nothing NOT ACCOUNTED FOR", inc.now(CentralBankStatements.I_PROFIT_REST), 0, cent);
        close("...the step on its line", inc.now(CentralBankStatements.I_ACCRETED), cb.getPaperAccreted(), 0);
        close("the sheet's assets are what it carries: its paper at amortised cost", sh.now(CentralBankStatements.S_ASSETS), cb.totalAssets(), cent);
        close("...the premium on its own line, not yet amortised", sh.now(CentralBankStatements.S_PREMIUM), -cb.getPaperDiscount(), 0);
        assertTrue("fixture: ...a premium carried", sh.now(CentralBankStatements.S_PREMIUM) > 0);
        close("it balances: assets are liabilities and equity", sh.now(CentralBankStatements.S_ASSETS), sh.now(CentralBankStatements.S_CLAIMS), cent);
        close("...with nothing NOT ACCOUNTED FOR on either side", Math.abs(sh.now(CentralBankStatements.S_ASSETS_REST))
                + Math.abs(sh.now(CentralBankStatements.S_LIABILITIES_REST)), 0, cent);
        close("the mark is the market less what it carries", ledger.centralBankMarkGain(), ledger.centralBankMarketValue() - cb.getPaperCarried(),
                pairTolerance(city) + 1e-9 * Math.max(1, cb.getPaperCarried()));
    }

    /* ----- 8. through a save, and an old save ----- */

    static Game reload(Game city, int slot) {
        Game[] back = new Game[1];
        quietly(() -> {
            back[0] = ShortSellingCheck.lineOff(new Game(city.getGameFiles()));
            back[0].quietTheWorldForTheD();   // the harness's flag, not the save's (HoldersCheck section 6)
            back[0].holdCausesOfDeathOff();
            back[0].loadGameSave(slot);
            back[0].getForeignAccounts().pinRate(city.getForeignAccounts().getRate());
            for (String key : Sectors.KEYS) back[0].getBusinessInvestment().holdSector(key);   // the holds are the harness's too
        });
        return back[0];
    }

    static double[] lineOwns(Game g) {
        List<Debt> d = g.getDebtManager().getDebt();
        double[] o = new double[d.size()];
        for (int i = 0; i < o.length; i++) o[i] = d.get(i).discountOf(CB);
        return o;
    }

    /** Where the central bank's line count stands in its saved array: thirteen slots, the year of revenue and fourteen more (CentralBank.toSaveArray()). */
    static final int LINES_AT = 13 + CentralBank.REVENUE_MONTHS + 14;

    /** The line CBAC1 added to CentralBank.Line, the enum's last (PAPER_ACCRETED), and the sheet, the last of CentralBank.Sheet (PAPER_PREMIUM). */
    static final int CBAC1_LINES = 1, CBAC1_SHEETS = 1;

    /**
     * A save as main 0.9.256 wrote it, before CBAC1, made from one of this build's (CentralBankPaceCheck borrows it): the central
     * bank's array without its last slot (its book's own discount), its line blocks a line short (PAPER_ACCRETED) and its year of
     * sheets a sheet short in every month (PAPER_PREMIUM), each block led by the old count; and every line of paper with main's key
     * for the central bank's discount, floored as main's was. Returns how many lines carried the key.
     */
    static int beforeCbac1(com.google.gson.JsonObject json) {
        if (CentralBank.Line.values()[CentralBank.Line.values().length - 1] != CentralBank.Line.PAPER_ACCRETED
                || CentralBank.Sheet.values()[CentralBank.Sheet.values().length - 1] != CentralBank.Sheet.PAPER_PREMIUM) {
            throw new IllegalStateException("CBAC1's line and sheet are no longer the enums' last: beforeCbac1() cuts the wrong slots");
        }
        com.google.gson.JsonArray bank = json.getAsJsonArray("centralBank");
        int lines = CentralBank.Line.values().length, sheets = CentralBank.Sheet.values().length;
        bank.remove(bank.size() - 1);
        int thisMonth = LINES_AT + 1, lastMonth = thisMonth + lines, sheetsAt = LINES_AT + 2 * lines + 2;
        for (int r = CentralBank.SHEET_MONTHS - 1; r >= 0; r--) bank.remove(sheetsAt + 1 + r * sheets + sheets - 1);
        bank.set(sheetsAt, new com.google.gson.JsonPrimitive(sheets - CBAC1_SHEETS));
        bank.remove(lastMonth + lines - 1);
        bank.remove(thisMonth + lines - 1);
        bank.set(LINES_AT, new com.google.gson.JsonPrimitive(lines - CBAC1_LINES));
        int keyed = 0;
        for (com.google.gson.JsonElement e : json.getAsJsonArray("debts")) {
            com.google.gson.JsonObject d = e.getAsJsonObject();
            com.google.gson.JsonElement own = d.remove("centralBankCostDiscount");
            if (own != null) {
                keyed++;
                d.add("centralBankDiscount", new com.google.gson.JsonPrimitive(Math.max(0, own.getAsDouble())));   // main's key, floored as main's was
            }
        }
        return keyed;
    }

    static void throughASave(Game city) throws Exception {
        out.println("\n--- 8. through a save: its own discount crosses to the bit; an old save carries its paper at face, and buys at cost from then on ---");
        CentralBank cb = city.getCentralBank();
        if (!fixture("fixture: it carries a premium", cb.getPaperDiscount() < 0)) return;
        quietly(() -> city.saveGame(3, "a premium carried"));
        int savedMonth = city.getMonth();
        Game twin = reload(city, 3);
        if (!fixture("fixture: the save loads", twin.getLoadFailure() == null && twin.getMonth() == city.getMonth())) return;
        assertTrue("its book's own discount is the saved one to the bit", twin.getCentralBank().getPaperDiscount() == cb.getPaperDiscount());
        assertTrue("...and every line's", java.util.Arrays.equals(lineOwns(twin), lineOwns(city)));
        play(city);
        play(twin);
        String apart = HoldersCheck.firstDifference(HoldersCheck.cityFigures(city), HoldersCheck.cityFigures(twin));
        report("the month after, the reloaded city's figures are the live one's, bit for bit", apart.isEmpty(), apart);
        assertTrue("...its step, its own discount and its profit the live one's", twin.getCentralBank().getPaperAccreted() == cb.getPaperAccreted()
                && twin.getCentralBank().getPaperDiscount() == cb.getPaperDiscount()
                && twin.getCentralBank().getStruckProfit() == cb.getStruckProfit());

        // An old save: written before CBAC1, with no slot for the book's own discount and main's key on the lines.
        GameFiles files = city.getGameFiles();
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(3))).getAsJsonObject();
        com.google.gson.JsonArray bank = json.getAsJsonArray("centralBank");
        if (!fixture("fixture: the save carries the central bank's array", bank != null && bank.size() > 0)) return;
        int whole = bank.size();
        int keyed = beforeCbac1(json);
        if (!fixture("fixture: ...cut to main's width: a line short in each month's block, a sheet short in each of the year's, its last slot gone",
                bank.size() == whole - 2 - CentralBank.SHEET_MONTHS - 1
                        && bank.get(LINES_AT).getAsInt() == CentralBank.Line.values().length - CBAC1_LINES)) return;
        if (!fixture("fixture: ...and its lines main's key (" + keyed + " of them)", keyed > 0)) return;
        Files.writeString(files.saveFile(4), json.toString());
        Game old = reload(city, 4);
        if (!fixture("fixture: the old save loads, at the month it was saved", old.getLoadFailure() == null && old.getMonth() == savedMonth)) return;
        CentralBank ocb = old.getCentralBank();
        double savedFace = old.getDebtManager().centralBankPrincipal();
        out.printf("   the old save's central bank holds $%,.6fk of face, carried at $%,.6fk%n", ocb.getPaperHeld(), ocb.getPaperCarried());
        assertTrue("it carries its paper at face, its saved figure: no own discount on its book", ocb.getPaperDiscount() == 0
                && ocb.getPaperCarried() == ocb.getPaperHeld() && ocb.getPaperHeld() > 0);
        assertTrue("...nor on any line", old.getDebtManager().centralBankUnearnedDiscount() == 0);
        close("...its face the lines'", ocb.getPaperHeld(), savedFace, 1e-6 * Math.max(1, savedFace));
        Map<Debt, Double> faceIn = new HashMap<>();
        for (Debt d : old.getDebtManager().getDebt()) if (!d.isForeign() && d.centralBankPrincipal() > 0) faceIn.put(d, d.centralBankPrincipal());
        // Its book held still a month, runoff only and nothing to aim at, so the lines it carries at face are not traded.
        ocb.holdingsRules().set(HoldingsRules.Dial.QT_MODE, HoldingsRules.QT_RUNOFF);
        ocb.setTargetShare(0);
        play(old);
        ocb.holdingsRules().set(HoldingsRules.Dial.QT_MODE, HoldingsRules.QT_SELL);
        int atFace = 0;
        boolean stepped = false;
        for (Map.Entry<Debt, Double> e : faceIn.entrySet()) {
            if (e.getKey().centralBankPrincipal() != e.getValue() || !old.getDebtManager().getDebt().contains(e.getKey())) continue;
            atFace++;
            stepped |= e.getKey().discountOf(CB) != 0;
        }
        assertTrue("its next month steps nothing on the lines it carries at face and did not trade (" + atFace + " of them)", atFace > 0 && !stepped);
        double heldIn = ocb.getPaperHeld(), bookIn = ocb.getPaperDiscount();
        double[] probe = new double[3];
        old.settleProbeForTest = after -> {
            if (after) return;
            probe[0] = ocb.getPaperHeld();
            probe[1] = ocb.getBoughtPaper();
            probe[2] = ocb.getPaperGains();
        };
        ocb.setTargetShare(Math.min(CentralBank.MAX_QE_SHARE, DIAL * 2));
        play(old);
        old.settleProbeForTest = null;
        double face = probe[0] - heldIn;
        out.printf("   ...its dial raised, it bought $%,.6fk of face for $%,.6fk%n", face, probe[1]);
        if (fixture("fixture: ...and bought more over its face, its dial raised", face > 0 && probe[1] > face)) {
            close("from then on it buys at its cost: nothing booked for the purchase", probe[2], 0, 0);
            close("...its own discount the premium, less its first step", ocb.getPaperDiscount() - bookIn, face - probe[1] - ocb.getPaperAccreted(),
                    1e-9 * Math.max(1, probe[1]));
        }
        pair("in the old save, once it has bought at its cost", old);
    }

    /* ----- 4. a sale ----- */

    static void theSale(Game city) {
        out.println("\n--- 4. a sale, its dial taken down: the gain is the price less what it carried the face at ---");
        CentralBank cb = city.getCentralBank();
        DebtManager ledger = city.getDebtManager();
        for (int i = 0; i < 3; i++) play(city);
        double heldIn = cb.getPaperHeld(), ownIn = ledger.centralBankUnearnedDiscount();
        double[] probe = new double[4];
        city.settleProbeForTest = after -> {
            if (after) return;
            probe[0] = cb.getPaperHeld();
            probe[1] = cb.getSoldPaper();
            probe[2] = cb.getPaperGains();
            probe[3] = ledger.centralBankUnearnedDiscount();
        };
        cb.setTargetShare(0);
        play(city);
        city.settleProbeForTest = null;
        double face = heldIn - probe[0], price = probe[1], ownSold = ownIn - probe[3];
        out.printf("   m%d: it sold $%,.6fk of face for $%,.6fk, carried at $%,.6fk (its own discount on it $%,.6fk); gains $%,.9fk%n",
                city.getMonth(), face, price, face - ownSold, ownSold, probe[2]);
        if (!fixture("fixture: it sold the bank part of its book, and over face", face > 0 && price > face && cb.getBoughtPaper() == 0)) return;
        assertTrue("fixture: ...carrying a premium on what it sold", ownSold < 0);
        closeRel("the gain is the price less what it carried the face at (the lines' own discount on it)", probe[2], price - (face - ownSold), 1e-9);
        out.printf("   (against face it would have booked $%,.9fk: the $%,.9fk of premium it still carried on that face, counted again)%n",
                price - face, -ownSold);
        close("...and its own discount on what it kept is the lines'", pairGap(city), 0, pairTolerance(city));
    }

    /* ----- 6 (continued). the paths a played city reaches ----- */

    /** How many months section 6's played city plays with its dial past what the bank holds. */
    static final int PATH_MONTHS = 24;

    static void thePlayedPaths(Game city) {
        out.println("\n--- 6 (continued). the paths a played city reaches, its dial past what the bank holds: no month without a sale books a gain ---");
        CentralBank cb = city.getCentralBank();
        cb.setTargetShare(CentralBank.MAX_QE_SHARE);
        int[] fired = new int[5];
        int quietMonths = 0, gained = 0;
        for (int m = 0; m < PATH_MONTHS; m++) {
            play(city);
            double[] paths = { cb.getBoughtFromBank(), cb.getBoughtFromHouseholds(), cb.getBoughtFromWorld(), cb.getBoughtAtIssue(),
                    cb.getBoughtAtAuction() };
            for (int i = 0; i < paths.length; i++) if (paths[i] > 1e-9) fired[i]++;
            if (cb.getSoldPaper() == 0 && cb.getBoughtBack() == 0) {
                quietMonths++;
                if (cb.getPaperGains() != 0) gained++;
            }
        }
        out.printf("   %d months: bought from the bank or the businesses in %d, the households %d, the world %d, at issue %d, at auction %d;"
                + " %d months with no sale or call%n", PATH_MONTHS, fired[0], fired[1], fired[2], fired[3], fired[4], quietMonths);
        if (!fixture("fixture: it bought from the bank and from the households, past what the bank held", fired[0] > 0 && fired[1] > 0)) return;
        assertTrue("no month with no sale and no call booked a gain or loss on paper: no purchase did", quietMonths > 0 && gained == 0);
        pair("after its dial past the bank", city);
    }

    /* =====================================================================
       2, 3. THE INTEREST METHOD, TO MATURITY
       ===================================================================== */

    static void toMaturity() throws Exception {
        out.println("\n--- 2. the interest method: each month's step struck apart, the yield level, not straight-line ---");
        HoldersCheck.Reopening fix = HoldersCheck.reopeningFixture("cbcost-maturity", false, HoldersCheck.PREMIUM_RISE, .15, 0, 2, false);
        Game city = fix.city();
        Debt line = fix.line();
        if (!fixture("fixture: the city sold a two-year line", line != null)) return;
        DebtManager ledger = city.getDebtManager();
        CentralBank cb = city.getCentralBank();
        ledger.setPolicyRate(ledger.getPolicyRate() - HoldersCheck.PREMIUM_RISE);
        city.strikeTheCurve();
        play(city);
        double ownBefore = line.discountOf(CB), faceBefore = line.centralBankPrincipal();
        double[] atPurchase = { Double.NaN };
        city.settleProbeForTest = after -> { if (!after) atPurchase[0] = line.discountOf(CB); };
        cb.setTargetShare(DIAL);
        play(city);
        city.settleProbeForTest = null;
        // Held to its end: runoff only and nothing to aim at, so it neither buys nor sells it again.
        cb.holdingsRules().set(HoldingsRules.Dial.QT_MODE, HoldingsRules.QT_RUNOFF);
        cb.setTargetShare(0);
        Position bought = Position.of(line);
        double ownAtStart = bought.own();
        out.printf("   m%d: it holds $%,.6fk of the line, its own discount $%,.6fk: carried at $%,.6fk, yielding %.6f%% (the coupon %.4f%%)%n",
                city.getMonth(), bought.face(), bought.own(), bought.carrying(), bought.yield() * 100, BondPremiumCheck.coupon(line) * 100);
        if (!fixture("fixture: it bought part of the line over its face, holding none of it going in", bought.face() > 0 && bought.own() < 0
                && faceBefore == 0 && ownBefore == 0 && atPurchase[0] < 0)) return;
        List<Position> seen = new ArrayList<>();
        List<Double> expected = new ArrayList<>(), taken = new ArrayList<>(), accreted = new ArrayList<>(), linesTaken = new ArrayList<>();
        List<Double> couponsSeen = new ArrayList<>();
        List<Integer> remaining = new ArrayList<>();
        AtomicReference<Map<Debt, Double>> atStep = new AtomicReference<>(Map.of());
        city.settleProbeForTest = after -> {
            if (!after || !ledger.getDebt().contains(line)) return;
            Position p = Position.of(line);
            seen.add(p);
            expected.add(p.step(line));
            remaining.add(line.getRemainingMonths());
            couponsSeen.add(line.couponOwed() * p.share());
            atStep.set(owns(ledger));
        };
        double gainsAtMaturity = Double.NaN, faceAtMaturity = Double.NaN;
        int months = 0;
        while (ledger.getDebt().contains(line) && months < 30) {
            int before = seen.size();
            double faceIn = line.centralBankPrincipal();
            play(city);
            months++;
            if (seen.size() == before) continue;
            Position p = seen.get(seen.size() - 1);
            taken.add(p.own() - line.discountOf(CB));
            accreted.add(cb.getPaperAccreted());
            linesTaken.add(stepsTaken(atStep.get()));
            if (!ledger.getDebt().contains(line)) {
                gainsAtMaturity = cb.getPaperGains();
                faceAtMaturity = faceIn;
            }
        }
        city.settleProbeForTest = null;
        out.printf("   %d months watched to the line's end, %d left at the last; its own discount going into the last $%,.9fk%n", seen.size(),
                remaining.isEmpty() ? -1 : remaining.get(remaining.size() - 1), seen.isEmpty() ? 0 : seen.get(seen.size() - 1).own());
        if (!fixture("fixture: the line matured and left the books within 30 months, watched to its last month",
                !ledger.getDebt().contains(line) && !remaining.isEmpty() && remaining.get(remaining.size() - 1) == 1)) return;
        boolean agree = true, level = true, faceHeld = true, booked = true;
        double worstStep = 0, worstLevel = 0;
        for (int i = 0; i < seen.size(); i++) {
            Position p = seen.get(i);
            faceHeld &= p.face() == bought.face();
            if (remaining.get(i) > 1) {
                double gap = Math.abs(taken.get(i) - expected.get(i));
                worstStep = Math.max(worstStep, gap);
                agree &= gap <= 1e-9 * Math.max(1, p.carrying());
            }
            booked &= Math.abs(accreted.get(i) - linesTaken.get(i)) <= 1e-9 * Math.max(1, cb.getPaperHeld() + p.carrying());
            if (i > 0 && remaining.get(i) > 1) {
                double drift = Math.abs(p.yield() - seen.get(i - 1).yield());
                worstLevel = Math.max(worstLevel, drift);
                level &= drift <= YIELD_LEVEL;
            }
        }
        out.printf("   the yield %.6f%% bought, %.6f%% a month before the end; the most a step strayed from the method struck apart %.3g, the yield %.3g%n",
                seen.get(0).yield() * 100, seen.get(Math.max(0, seen.size() - 2)).yield() * 100, worstStep, worstLevel);
        assertTrue("fixture: it held the same face every month, trading none of it", faceHeld);
        assertTrue("each month's step is the interest method's, struck apart: what it carries at its yield less its coupon", agree);
        assertTrue("...the yield level month to month, as it was bought: one rate over the life", level);
        double straight = seen.get(0).own() / remaining.get(0);
        report("...its first step not straight-line's (the premium over the months left)", Math.abs(taken.get(0) - straight) > 1e-9,
                String.format("%.9f against %.9f", taken.get(0), straight));
        assertTrue("...under the coupon and over nothing: it earns what it paid for", seen.get(0).yield() > 0
                && seen.get(0).yield() < BondPremiumCheck.coupon(line));
        assertTrue("...and every month its profit booked the steps taken off its lines", booked);

        out.println("\n--- 3. maturity: carried to its face to the cent, the steps summing to the premium, the month it is paid booking nothing ---");
        // The purchase month's own step, then every month's after it: the premium's life, from what it paid to its face.
        double sum = atPurchase[0] - ownAtStart, coupons = 0;
        for (double t : taken) sum += t;
        for (double c : couponsSeen) coupons += c;
        double premium = -atPurchase[0];
        out.printf("   over its life: it paid $%,.6fk over face; coupons on its share $%,.6fk after the purchase month; the steps $%,.6fk;"
                + " the line's profit to it $%,.6fk%n", premium, coupons, sum, coupons + sum);
        closeRel("the steps over the line's life, from the purchase, sum to what it paid over face: the premium, all of it", sum, -premium, 1e-9);
        close("...so the month it was paid it carried the line at its face, to the cent", line.discountOf(CB), 0, CentralBankStatements.CENT);
        close("...and that month booked no gain or loss on paper", gainsAtMaturity, 0, 1e-9 * Math.max(1, faceAtMaturity));
        assertTrue("...so its profit from the line is its coupons less the premium: under the coupons, over nothing", coupons + sum > 0
                && coupons + sum < coupons);
        pair("after the line matured", city);
    }

    /* =====================================================================
       5. A DISCOUNT, AND A CALL
       ===================================================================== */

    static void theDiscountAndTheCall() throws Exception {
        out.println("\n--- 5. a discount accretes into its profit; called at 100, what it had not earned of it is earned whole ---");
        HoldersCheck.Reopening fix = HoldersCheck.reopeningFixture("cbcost-call", false, 0, .15, 0, 10, true);
        Game city = fix.city();
        if (!fixture("fixture: the city sold a callable ten-year line", fix.line() instanceof LongTermBond b && b.isCallable())) return;
        LongTermBond line = (LongTermBond) fix.line();
        DebtManager ledger = city.getDebtManager();
        CentralBank cb = city.getCentralBank();
        ledger.setPolicyRate(ledger.getPolicyRate() + HoldersCheck.PREMIUM_RISE);
        city.strikeTheCurve();
        play(city);
        double[] step = { Double.NaN };
        AtomicReference<Map<Debt, Double>> atStep = new AtomicReference<>(Map.of());
        city.settleProbeForTest = after -> {
            if (!after) return;
            atStep.set(owns(ledger));
            step[0] = line.centralBankPrincipal() > 0 ? Position.of(line).step(line) : Double.NaN;
        };
        cb.setTargetShare(DIAL);
        play(city);
        city.settleProbeForTest = null;
        Position p = Position.of(line);
        out.printf("   m%d: it holds $%,.6fk of the line, its own discount $%,.6fk; the month's step on it $%,.9fk, on its book $%,.9fk%n",
                city.getMonth(), p.face(), p.own(), step[0], cb.getPaperAccreted());
        if (!fixture("fixture: it bought part of the line under its face", p.face() > 0 && p.own() > 0)) return;
        assertTrue("the discount accretes: the month's step on it adds to its profit", step[0] > 0);
        close("...the interest method's, struck apart", atStep.get().getOrDefault(line, Double.NaN) - line.discountOf(CB), step[0],
                1e-9 * Math.max(1, p.carrying()));
        assertTrue("...and its book's step is above nothing", cb.getPaperAccreted() > 0);

        city.setCashForTest(Founding.WEALTHY_CASH);
        line.moveFirstCallForTest(city.getMonth());
        if (!fixture("fixture: the line can be called now, and the treasury can pay for it", city.canCall(line)
                && line.getOustandingPrincipal() < city.getCash())) return;
        double own = line.discountOf(CB), face = line.centralBankPrincipal(), bookIn = cb.getPaperDiscount();
        double paid = city.callLine(line);
        if (!fixture("fixture: the city called it", paid > 0 && !ledger.getDebt().contains(line))) return;
        close("its own discount on the line left its book with the face", cb.getPaperDiscount(), bookIn - own, 1e-9 * Math.max(1, face));
        pair("after the call", city);
        play(city);
        out.printf("   m%d: paid $%,.6fk for the $%,.6fk it carried at $%,.6fk; gains on paper $%,.9fk%n", city.getMonth(), face, face,
                face - own, cb.getPaperGains());
        assertTrue("fixture: it sold nothing that month", cb.getSoldPaper() == 0);
        closeRel("its gain is the discount it had not yet earned: paid 100 for what it carried under it", cb.getPaperGains(), own, 1e-9);
    }

    /* =====================================================================
       7, 9. EVERY MONTH
       ===================================================================== */

    static void everyMonth() {
        out.println("\n--- 7, 9. every month this harness played: the audit closed, the remittance followed, the held pair held ---");
        out.printf("   %d months played; the held pair strayed by $%.3gk at the most%n", monthsPlayed, worstPair);
        assertTrue("fixture: it played months", monthsPlayed > 0);
        assertTrue("every month closed the money audit", auditBroken == 0);
        assertTrue("...what it struck it remitted, recovered or carried as a loss, and what it owed going in it paid", remitBroken == 0);
        assertTrue("...and its book's own discount was the lines'", pairBroken == 0);
    }
}
