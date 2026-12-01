package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * One issue of the city's paper takes at most a quarter of the households' savings past their cushion (ASH4-A; Jerus,
 * 2026-11-29, "Yes cap for now"; docs/queue/ASH4-A.md, docs/queue/ASH4-notes.md).
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. A LARGE ISSUE TAKES AT MOST A QUARTER OF EACH CELL'S SPARE. Ashbourne's owner families, who held most of the deposits,
 *      put 94% of their balance into one 30-year issue in a month on 0.9.223. Through the production sale and the production
 *      settlement the households' fill is exactly Auction.MAX_SPARE_IN_ONE_ISSUE of their spare, every cell pays at most that
 *      share of its own, the owners' share of their balance is far under what it was, no cell pays out of its cushion, and the
 *      month's money audit closes.
 *
 *   2. THE REST FALLS TO THE BIDDERS AFTER THE HOUSEHOLDS, AND THE SALE CLEARS OR FALLS SHORT AS BEFORE. What the households no
 *      longer take, the firms, the world and the bank take pro rata at the stop (the stop is no lower than on the households' rule
 *      before the cap). On the town the production sale of four times the spare is short on both rules (the bank's room is a fraction
 *      of it): it sells what was bid at the ceiling, the households' part the capped one; a sale that clears, on the same bidders with
 *      the room the issue needs, is read at the auction; and the central bank's auction share (CBK2) is struck on the face the market
 *      bought, by Game's own arithmetic, with the audit closed.
 *
 *   3. A SMALL ISSUE UNDER THE CAP READS AS ON MAIN, TO THE BIT. An issue whose face is under the cap at every yield is the same
 *      sale, to the last digit, with the cap and without it.
 *
 *   4. NOTHING HOLDS THE BID. The bidders are read from the cells and the ledger each time: after a sale, after a second sale
 *      before the settle, and after the settle, the reading is the bare one, bit for bit; a reading held from before the
 *      settle is not the one after it; and the bidders carry the share, so the screen's kept chart, which redraws when its
 *      bidders record changes, sees it.
 *
 *   5. THE CAP FIRES IN A PLAYED CITY. The playtest's city (LongPlaytest.probeTodayCity()) borrows nothing at home by itself in
 *      twenty years, so the harness borrows for it in turn, small and large; its own rollover then sells the paper again as it falls
 *      due. Every sale booked has the households' fill within the cap, no lower a stop and no more sold than on main's rule; the
 *      sales (and quotes) the cap bound are counted and printed; and what the households pay at each, in money, is within the
 *      share to the cent.
 *
 *   6. THE CAP IS READ IN MONEY (REV-ASH4-A). The settle charges a unit of face at the price, and a reopening sells at the
 *      market's price, over par where the line's coupon is over the yield (TreasuryDirect, "Reopenings"). On the town a line
 *      opened at a tail over fair and reopened at fair sells over par: the households' fill is the share of their spare over
 *      the price, what they are allotted and what each cell pays is at most the share of its spare to the cent, where the cap
 *      read in face would have taken more. A new line, whose coupon the sale sets, can sell a little over par on the town's
 *      curve; the households read a unit of face at the dearest the sale could strike at their bid's yield or above (Auction
 *      .dearestPerFaceAt()), a bid that never falls with the yield, so on the town's bidders a new line of every
 *      kind, at every stop from fair to fair plus MAX_TAIL, costs the households at most their share, and every one that clears
 *      over fair stops at the lowest yield the bids cover (REV-ASH4-A's short look: no second sale, no stop overstated). Main's
 *      rule, the reference here and in sections 1 to 5, is the cap read in face at a share of 1 (Auction.runInFace()); the rule
 *      in money at a share of 1 is not main on paper sold over par, and is checked as that.
 *
 *   7. A BUSINESS'S BOND AT ISSUE READS AS ON MAIN (the orchestrator, 2026-11-29). The cap is the city's auction's alone. On the town
 *      the households' bid for a business's bond (BondMarket) is the rule of 0.9.226 to the bit at every yield, at many of them more
 *      than the share a city's issue takes of their spare, and at issue they pay more than that share; the month's audit closes.
 *
 * Every fixture CAUSES its condition; every figure is read off the model's own getters and constants.
 */
public class IssueCapCheck {

    static int fails = 0;
    static PrintStream out = System.out;
    static PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());

    /** The rounding every sale here is asked at, as the harnesses ask the treasury's bond: a hundred of today's money. */
    static final double GRANULE = 100 * PriceLevel.FACTOR;

    /** How far past a share a cell's payment may be, relative: the settle's own arithmetic, which keeps the last digits. */
    static final double EXACT = 1e-12;

    /** The share of the face the market bought that the central bank bids at the auction in section 2 (CBK2's dial, set as CentralBankPaceCheck sets it). */
    static final double CB_SHARE = .25;

    /** What the played city borrows at home, in times the households' spare, one in turn each BORROW_EVERY months: under the cap's reach, at it, and past what the bids cover. The playtest's city borrows none by itself. */
    static final double[] BORROWS_IN_SPARES = {.25, 1, 4, 16};

    /** The months between the played city's borrowings. */
    static final int BORROW_EVERY = 12;

    /** The month section 5 plays the playtest's city to, which keeps the section to a few minutes. */
    static final int PLAYED_TO = 240;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-88s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol * Math.max(1, Math.abs(expected));
        if (!ok) fails++;
        out.printf("%-88s %s  %,.9f against %,.9f%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    /** ...to an absolute figure (a cent of the money audit), not a share of it. */
    static void within(String label, double actual, double expected, double by) {
        boolean ok = Math.abs(actual - expected) <= by;
        if (!ok) fails++;
        out.printf("%-88s %s  %,.9f against %,.9f%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    /* ============== what a sale was run on, and what the ledger holds of it ============== */

    /**
     * The production sale of a 30-year bond: the bidders the auction ran on and what it came to, and the households' allotment the sale booked.
     * MATCHED: Game.auctionProbeForTest sees every auction the sale runs; the sale is the last one that is a bond of the face the ask rounds up
     * to (quoteLongBond() asks ceil(ask / rounding) * rounding), and the households' allotment the ledger gained is checked equal to its fill.
     */
    record Sold(Auction.Bidders bidders, Auction.Result result, double allotFace, double allotCash) { }

    static Sold sell(Game g, double ask) {
        return sell(g, ask, Auction.Cap.DEFAULT);
    }

    /**
     * The ask the town's own bids cannot cover: four times the households' spare, doubled until a new 30-year issue of it, on the bidders the
     * game would show the auction, is short at the default ceiling on the capped rule and on main's. Until MKR2 the sale was four times the
     * spare whatever the bank could take: at m61 of this town the bank stood at its 8% minimum (equity 567k on a weighted book of 6,899k) and
     * had 920k of room for city paper; on OX2's arrivals its equity is 900k on 5,634k, 28,085k of room, over four times the spare.
     */
    static double shortAsk(Game g, double spare) {
        for (double ask = 4 * spare, doublings = 0; doublings < 20; ask *= 2, doublings++) {
            double face = Math.ceil(ask / GRANULE) * GRANULE;
            YieldCurve curve = g.getDebtManager().quoteCurve(face);
            Auction.Ask a = new Auction.Ask(Auction.Kind.BOND, 360, face, DebtManager.fairYieldOn(curve, Auction.Kind.BOND, 360), Double.NaN, 0,
                    curve::pvAtSpread);
            Auction.Bidders b = g.auctionBidders(360, face);
            if (Auction.run(a, b, Auction.Cap.DEFAULT).shortSale()
                    && Auction.runInFace(a, b.withSpareInOneIssue(1), Auction.Cap.DEFAULT).shortSale()) return ask;
        }
        throw new IllegalStateException("no ask of this town's is short at the default ceiling");
    }

    /** ...at this cap on the yield (section 6 sells at fair: Cap.at(0), which is never under fair). */
    static Sold sell(Game g, double ask, Auction.Cap cap) {
        double face = Math.ceil(ask / GRANULE) * GRANULE;
        List<Auction.Bidders> bs = new ArrayList<>();
        List<Auction.Result> rs = new ArrayList<>();
        double faceBefore = pendingFace(g), cashBefore = pendingCash(g);
        g.auctionProbeForTest = (b, r) -> { bs.add(b); rs.add(r); };
        try {
            quietly(() -> g.handleLongBondLogic(ask, 30, GRANULE, cap));
        } finally {
            g.auctionProbeForTest = null;
        }
        int at = -1;
        for (int i = 0; i < rs.size(); i++) {
            Auction.Ask a = rs.get(i).ask();
            if (a.kind() == Auction.Kind.BOND && Double.compare(a.face(), face) == 0) at = i;
        }
        if (at < 0) throw new IllegalStateException("no auction was run for a bond of face " + face + " (" + rs.size() + " calls)");
        return new Sold(bs.get(at), rs.get(at), pendingFace(g) - faceBefore, pendingCash(g) - cashBefore);
    }

    /** The households' allotted face, on every piece of the city's paper still to settle (what Game.auctionBidders() nets off their spare, in cash). */
    static double pendingFace(Game g) {
        double face = 0;
        for (Debt d : g.getDebtManager().getDebt()) if (!d.isForeign() && d.getSettleDue() > 0) face += d.allotHouseholdsFace();
        return face;
    }

    static double pendingCash(Game g) {
        double cash = 0;
        for (Debt d : g.getDebtManager().getDebt()) if (!d.isForeign() && d.getSettleDue() > 0) cash += d.allotHouseholdsCash();
        return cash;
    }

    static boolean anyPending(Game g) {
        for (Debt d : g.getDebtManager().getDebt()) if (!d.isForeign() && d.getSettleDue() > 0 && d.allotHouseholdsCash() > 0) return true;
        return false;
    }

    /** The households' spare as Game.auctionBidders() reads it, rebuilt from the cells and the ledger in the same order of summation. */
    static double bareSpare(Game g) {
        double pending = 0;
        for (Debt d : g.getDebtManager().getDebt()) {
            if (d.isForeign() || !(d.getSettleDue() > 0)) continue;
            pending += d.allotHouseholdsCash();
        }
        return Math.max(0, g.getHouseholdBalance().spareForPaper() - pending);
    }

    static boolean sameBits(double a, double b) {
        return Double.compare(a, b) == 0;
    }

    static String pct(double x) {
        return String.format("%.1f%%", 100 * x);
    }

    static double savingsInAll(HouseholdBalance hb) {
        double total = 0;
        for (Household c : hb.cellsForMarket()) total += c.savings * c.households;
        return total;
    }

    /** The households first and in full, the other three pro rata to their bids at the stop (Auction.run()): each fill is its bid times one share. */
    static void othersAreFilledPro(Auction.Result r, Auction.Bidders b) {
        Auction.Fill bids = Auction.bidsAt(r.stop(), b, r.ask());
        double others = bids.firms() + bids.world() + bids.bank();
        double pro = (r.sold() - r.fills().households()) / others;
        out.printf("   at the stop %.4f%% the others bid firms %,.0fk, world %,.0fk, bank %,.0fk and are filled %s of it each%n",
                100 * r.stop(), bids.firms(), bids.world(), bids.bank(), pct(pro));
        assertTrue("fixture: the others bid something at the stop", others > 0);
        close("the firms take their bid at the stop times one pro-rata share", r.fills().firms(), bids.firms() * pro, 1e-9);
        close("the world takes its bid at the stop times the same share", r.fills().world(), bids.world() * pro, 1e-9);
        close("the bank takes its bid at the stop times the same share", r.fills().bank(), bids.bank() * pro, 1e-9);
    }

    static void closes(Game g, String what) {
        MoneyAudit.Result audit = g.getLastMoneyAudit();
        out.printf("   %s: moved %,.0fk, residual %,.6fk%n", what, audit.moved(), audit.residual);
        assertTrue("the month's money audit closes to the cent: " + what, Math.abs(audit.residual) <= MoneyAudit.CENT);
    }

    public static void main(String[] args) throws Exception {
        out = System.out;
        quiet = new PrintStream(OutputStream.nullOutputStream());

        /* Section numbers on the command line run only those (a builder's shortcut: the gate runs all seven). */
        Set<Integer> only = new HashSet<>();
        for (String a : args) only.add(Integer.parseInt(a.trim()));
        for (int n = 1; n <= 7; n++) {
            if (!only.isEmpty() && !only.contains(n)) continue;
            long t0 = System.nanoTime();
            switch (n) {
                case 1 -> section1();
                case 2 -> section2();
                case 3 -> section3();
                case 4 -> section4();
                case 5 -> section5();
                case 6 -> section6();
                default -> section7();
            }
            out.printf("   (section %d took %.1f s)%n", n, (System.nanoTime() - t0) / 1e9);
        }

        out.println();
        if (fails == 0) {
            out.println("One issue of the city's takes at most a quarter of the households' spare, in money; a small one, and a business's bond, read as before.");
        } else {
            out.println(fails + " check(s) failed.");
            System.exit(1);
        }
    }

    /* ============== 1. one large issue takes at most a quarter of each cell's spare ============== */
    static void section1() throws Exception {
        out.println("--- 1. one large issue takes at most a quarter of each cell's spare ---");
        Game g = AshbourneCheck.town("issuecapcheck-1");
        HouseholdBalance hb = g.getHouseholdBalance();
        OwnerHousehold owners = hb.owners();
        Household[] cells = hb.cellsForMarket();
        double[] before = new double[cells.length], cushions = new double[cells.length], spares = new double[cells.length];
        for (int i = 0; i < cells.length; i++) {
            before[i] = cells[i].savings;
            cushions[i] = HouseholdBalance.cushion(cells[i]);
            spares[i] = hb.bondSpare(cells[i]);
        }
        double spareAll = hb.spareForPaper();
        double ownersBefore = owners.savings, ownersSpare = hb.bondSpare(owners);
        out.printf("   m%d: the households' spare for paper %,.0fk; the owners' %,.0fk of it (%s), of their deposits %,.0fk%n",
                g.getMonth(), spareAll, ownersSpare, pct(ownersSpare / spareAll), ownersBefore * owners.households);
        assertTrue("fixture: nothing is allotted to the households and waiting to settle", !anyPending(g));
        assertTrue("fixture: the owners may buy paper, and have something spare", ownersSpare > 0 && spareAll > 0);

        Sold s = sell(g, 4 * spareAll);
        Auction.Bidders b = s.bidders();
        Auction.Result r = s.result();
        out.printf("   the ask $%,.0fk (face %,.0fk, four times the spare), sold %,.0fk at %.4f%% (fair %.4f%%); the households' fill %,.0fk%n",
                4 * spareAll, r.ask().face(), r.sold(), 100 * r.stop(), 100 * r.ask().fair(), r.fills().households());
        assertTrue("fixture: the sale's bidders carry the cells' spare, none of it pending", sameBits(b.householdSpare(), spareAll));
        close("fixture: the ledger gained the households' allotment, the probe result's fill", s.allotFace(), r.fills().households(), 1e-9);
        double dear = perFace(r);
        out.printf("   a unit of face may cost them %.6f at the stop, the dearest the sale could strike there or above (it struck %.6f)%n",
                dear, r.pricePer100() / 100);
        assertTrue("the households' fill is the share of their spare over the dearest a unit of face may cost at the stop, exactly",
                r.fills().households() == b.householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE / dear);
        assertTrue("...which is at least what a unit of face sold for", dear >= r.pricePer100() / 100);

        Auction.Result r0 = Auction.runInFace(r.ask(), b.withSpareInOneIssue(1), r.cap());
        double per = s.allotCash() / s.allotFace();
        double per0 = r0.proceeds() / r0.sold();
        double ownersShare0 = r0.fills().households() * per0 * ownersSpare / spareAll / (ownersBefore * owners.households);
        out.printf("   main's rule on the same sale: the households would fill %,.0fk, %s of their spare, the owners %s of their balance (stop %.4f%%)%n",
                r0.fills().households(), pct(r0.fills().households() / spareAll), pct(ownersShare0), 100 * r0.stop());
        assertTrue("main's rule on the same sale fills the households with more", r0.fills().households() > r.fills().households());

        double paid = AshbourneCheck.settle(g);
        double owed = 0, ownersPaid = 0, worst = 0;
        boolean withinShare = true, cushionsKept = true;
        for (int i = 0; i < cells.length; i++) {
            Household c = cells[i];
            double pay = (before[i] - c.savings) * c.households;
            owed += pay;
            if (c == owners) ownersPaid = pay;
            withinShare &= pay <= Auction.MAX_SPARE_IN_ONE_ISSUE * spares[i] * (1 + EXACT);
            if (spares[i] > 0) worst = Math.max(worst, pay / spares[i]);
            double floor = Math.min(before[i], cushions[i]) - 1e-9 * Math.max(1, before[i]);
            cushionsKept &= c.savings >= floor;
        }
        out.printf("   the households paid %,.0fk of the %,.0fk allotted (cash per face %.4f); the most any cell paid of its spare %s (the share %s)%n",
                paid, s.allotCash(), per, pct(worst), pct(Auction.MAX_SPARE_IN_ONE_ISSUE));
        assertTrue("every cell paid at most the share of its own spare", withinShare);
        close("the owners' payment over their spare is the share, at the cash a unit of face was allotted for over the dearest it might have cost",
                ownersPaid / ownersSpare, Auction.MAX_SPARE_IN_ONE_ISSUE * per / dear, 1e-9);
        out.printf("   the owners paid %s of their balance (94%% on 0.9.223, docs/queue/ASH4-notes.md); main's rule would have taken %s%n",
                pct(ownersPaid / (ownersBefore * owners.households)), pct(ownersShare0));
        assertTrue("the owners' share of their balance is under what main's rule took",
                ownersPaid / (ownersBefore * owners.households) < ownersShare0);
        assertTrue("no cell paid out of its cushion: each ends at least at the lesser of what it held and its cushion", cushionsKept);
        within("what the cells paid, in all, is what the settlement took, to the cent", owed, paid, MoneyAudit.CENT);

        quietly(() -> g.simulateMonths(1));
        closes(g, "the month after");
    }

    /* ============== 2. the rest falls to the bidders after the households ============== */
    static void section2() throws Exception {
        out.println("--- 2. the rest falls to the bidders after the households, and the sale clears or falls short as before ---");
        Game g = AshbourneCheck.town("issuecapcheck-2");
        HouseholdBalance hb = g.getHouseholdBalance();
        CentralBank cb = g.getCentralBank();
        HoldingsRules rules = cb.holdingsRules();
        rules.set(HoldingsRules.Dial.DIRECT_PURCHASES, HoldingsRules.LAW_ON);
        rules.set(HoldingsRules.Dial.AUCTION_SHARE, CB_SHARE);
        cb.setTargetShare(1.0);
        assertTrue("fixture: the central bank's auction share is open: the law on, the share the dial's",
                rules.directPurchasesAllowed() && rules.auctionShare() == CB_SHARE);
        assertTrue("fixture: nothing is allotted to the households and waiting to settle", !anyPending(g));

        double spareAll = hb.spareForPaper();
        Sold s = sell(g, shortAsk(g, spareAll));
        Auction.Bidders b = s.bidders();
        Auction.Result r = s.result();
        Auction.Result r0 = Auction.runInFace(r.ask(), b.withSpareInOneIssue(1), r.cap());
        close("fixture: the ledger gained the households' allotment, the probe result's fill", s.allotFace(), r.fills().households(), 1e-9);
        out.printf("   face %,.0fk, fair %.4f%%: with the cap the stop %.4f%%, the households %,.0fk; on main's rule the stop %.4f%%, the households %,.0fk%n",
                r.ask().face(), 100 * r.ask().fair(), 100 * r.stop(), r.fills().households(), 100 * r0.stop(), r0.fills().households());
        assertTrue("fixture: the cap bound the households' fill: main's rule fills them with more", r0.fills().households() > r.fills().households());
        assertTrue("the stop with the cap is no lower than on main's rule", r.stop() >= r0.stop());

        /* THE ASK IS SHORT, ON BOTH RULES (shortAsk()): more than every bid together at the default ceiling. The sale sells what was bid at
           the ceiling; the cap takes from what the households bid, and nothing falls to the others, who bid what they bid and are filled in full. */
        Auction.Fill top = Auction.bidsAt(r.ceiling(), b, r.ask(), r.cap());
        out.printf("   at the ceiling %.4f%% the bids are households %,.0fk, firms %,.0fk, world %,.0fk, bank %,.0fk: %,.0fk against the face %,.0fk; sold %,.0fk, on main's rule %,.0fk%n",
                100 * r.ceiling(), top.households(), top.firms(), top.world(), top.bank(), top.total(), r.ask().face(), r.sold(), r0.sold());
        assertTrue("the sale falls short, as before the cap: the bids do not reach the issue at the ceiling, on either rule",
                r.shortSale() && r0.shortSale() && r.stop() == r.ceiling() && r0.stop() == r0.ceiling());
        close("it sells what was bid at the ceiling", r.sold(), Math.min(r.ask().face(), top.total()), 1e-12);
        assertTrue("...the households' part of it is the capped one, the share over the dearest a unit of face may cost", r.fills().households() == b.householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE / perFace(r));
        othersAreFilledPro(r, b);
        double othersR = r.fills().firms() + r.fills().world() + r.fills().bank();
        double othersR0 = r0.fills().firms() + r0.fills().world() + r0.fills().bank();
        close("the others take the same on main's rule: the cap sells less, it gives them nothing", othersR, othersR0, 1e-9);
        close("main's rule sells more, by exactly the households' difference", r0.sold() - r.sold(), r0.fills().households() - r.fills().households(), 1e-9);

        /* THE SALE THE BIDS CANNOT COVER, at the auction: the bank has no room, and the city takes no yield over fair. A face large enough
           that main's rule falls short too, so the two sell what was bid and the difference is the households'. */
        Auction.Cap atFair = Auction.Cap.at(r.ask().fair());
        Auction.Bidders noBank = new Auction.Bidders(b.depositRate(), b.worldRate(), b.countryPremium(), b.householdSpare(), b.firmsIdle(),
                b.firmsHeld(), b.worldStock(), b.worldPanicking(), b.monthlyGdp(), 0, b.bankExtra(), b.spareInOneIssue());
        double canBid = b.householdSpare() + Auction.firmsAt(r.ask().fair(), noBank) + Auction.worldAt(r.ask().fair(), noBank);
        Auction.Ask a = r.ask();
        Auction.Ask big = new Auction.Ask(a.kind(), a.months(), Math.max(a.face(), 2 * canBid), a.fair(), a.lineCoupon(), a.fee(), a.pricer(),
                a.fairCoupon(), a.schedule());
        Auction.Result rs = Auction.run(big, noBank, atFair);
        Auction.Result rs0 = Auction.runInFace(big, noBank.withSpareInOneIssue(1), atFair);
        Auction.Fill topS = Auction.bidsAt(rs.ceiling(), noBank, big, atFair);
        Auction.Fill topS0 = mainBidsAt(rs0.ceiling(), noBank.withSpareInOneIssue(1), big);
        out.printf("   short at fair, no bank room: face %,.0fk, bids at the ceiling %,.0fk (households %,.0fk, firms %,.0fk, world %,.0fk); sold %,.0fk; on main's rule %,.0fk%n",
                big.face(), topS.total(), topS.households(), topS.firms(), topS.world(), rs.sold(), rs0.sold());
        assertTrue("the sale is short: the bids do not reach the issue at the ceiling", rs.shortSale() && rs0.shortSale());
        assertTrue("...the ceiling is fair, the cap's", rs.ceiling() == big.fair() && rs.stop() == rs.ceiling());
        close("it sells what was bid at the ceiling", rs.sold(), Math.min(big.face(), topS.total()), 1e-12);
        assertTrue("...the households' part of it is the capped one, the share over the dearest a unit of face may cost",
                rs.fills().households() == noBank.householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE / perFace(rs));
        assertTrue("main's rule sells more", rs0.sold() > rs.sold());
        close("...by exactly the households' difference", rs0.sold() - rs.sold(), topS0.households() - topS.households(), 1e-9);

        /* THE SALE THAT CLEARS, at the auction: the bank given the room the issue needs, joining a quarter of the way up the default tail
           (the funding it asks over fair, Bidders.bankExtra()). Under that yield the households, firms and world do not cover it, on either rule
           (the households' appetite, a fifth of the issue a point, cannot reach the whole issue under five points); at it the bank bids the issue. */
        double joins = a.fair() + (r.ceiling() - a.fair()) / 4;
        Auction.Bidders roomy = new Auction.Bidders(b.depositRate(), b.worldRate(), b.countryPremium(), b.householdSpare(), b.firmsIdle(),
                b.firmsHeld(), b.worldStock(), b.worldPanicking(), b.monthlyGdp(), a.face(), joins - a.fair(), b.spareInOneIssue());
        Auction.Result rc = Auction.run(a, roomy, r.cap());
        Auction.Result rc0 = Auction.runInFace(a, roomy.withSpareInOneIssue(1), r.cap());
        out.printf("   the bank joins at %.4f%% with room %,.0fk: the sale clears at %.4f%% (main's rule %.4f%%); the households %,.0fk (main's %,.0fk)%n",
                100 * joins, a.face(), 100 * rc.stop(), 100 * rc0.stop(), rc.fills().households(), rc0.fills().households());
        assertTrue("fixture: below the bank's yield the others' bids do not cover the issue, on either rule",
                Auction.bidsAt(joins - 1e-6, roomy, a, r.cap()).total() < a.face() && mainBidsAt(joins - 1e-6, roomy.withSpareInOneIssue(1), a).total() < a.face());
        assertTrue("both sales clear: not short, the whole face sold, over fair",
                !rc.shortSale() && !rc0.shortSale() && rc.sold() == a.face() && rc0.sold() == a.face() && rc.stop() > a.fair());
        assertTrue("the stop with the cap is no lower than on main's rule", rc.stop() >= rc0.stop());
        assertTrue("the households' part of it is the capped one, the share over the dearest a unit of face may cost", rc.fills().households() == roomy.householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE / perFace(rc));
        othersAreFilledPro(rc, roomy);
        double othersC = rc.fills().firms() + rc.fills().world() + rc.fills().bank();
        double othersC0 = rc0.fills().firms() + rc0.fills().world() + rc0.fills().bank();
        close("the others take, at the cap, exactly what the households gave up", othersC - othersC0,
                rc0.fills().households() - rc.fills().households(), 1e-6);

        /* THE CENTRAL BANK'S AUCTION SHARE (CBK2, Game.rollCentralBankAtIssue()): in the month's window, before the households settle, on the
           face the market bought and has yet to pay for, at the auction's price on each unit of it. Played through the month, which does both. */
        List<Debt> waiting = new ArrayList<>();
        double faces = 0;
        for (Debt d : g.getDebtManager().getDebt()) {
            if (!DebtManager.isTermPaper(d) || !(d.getSettleDue() > 0)) continue;
            double face = d.unsettledFace();
            if (!(face > 0)) continue;
            waiting.add(d);
            faces += face;
        }
        assertTrue("fixture: the market's sale is one piece waiting to settle", waiting.size() == 1);
        Debt piece = waiting.get(0);
        double face = piece.unsettledFace(), due = piece.getSettleDue(), heldInIt = piece.centralBankPrincipal();
        double take = CB_SHARE * faces;
        double bid = waiting.size() == 1 ? take : take * face / faces;
        double[] probe = new double[6];
        g.settleProbeForTest = after -> {
            if (!after) {
                probe[0] = cb.thisMonth(CentralBank.Line.PAR_AT_AUCTION);
                probe[1] = cb.thisMonth(CentralBank.Line.BOUGHT_AT_AUCTION);
                probe[2] = piece.centralBankPrincipal();
                probe[3] = savingsInAll(hb);
                probe[4] = hb.spareForPaper();
            } else {
                probe[5] = savingsInAll(hb);
            }
        };
        try {
            quietly(() -> g.simulateMonths(1));
        } finally {
            g.settleProbeForTest = null;
        }
        double saleSpare = s.bidders().householdSpare();
        out.printf("   the central bank's auction share %s of the face the market bought %,.0fk: it bid %,.0fk for %,.0fk; the households paid %,.0fk,"
                        + " %s of the spare the sale read (%,.0fk) and %s of the spare at the settle a month on (%,.0fk)%n",
                pct(CB_SHARE), faces, probe[0], probe[1], probe[3] - probe[5], pct((probe[3] - probe[5]) / saleSpare), saleSpare,
                pct((probe[3] - probe[5]) / probe[4]), probe[4]);
        close("the central bank took its share of the face the market bought", probe[0], take, 1e-9);
        close("...at the auction's price on each unit of face: what the market owed the treasury for the piece, over its face",
                probe[1], bid * due / face, 1e-9);
        close("...and the piece carries it, over what it held of it", probe[2] - heldInIt, bid, 1e-9);
        /* The cap is on the bid, at the sale; the settle a month on collects the allotment out of the spare as it is then, and a spare that
           moved in the month moves the share of it the allotment is (the notes' call 5). */
        close("the households paid what they were allotted", probe[3] - probe[5], s.allotCash(), 1e-9);
        assertTrue("...which is at most the share of the spare the sale read", probe[3] - probe[5] <= Auction.MAX_SPARE_IN_ONE_ISSUE * saleSpare * (1 + EXACT));
        closes(g, "the month the central bank bid and the households settled");
        quietly(() -> g.simulateMonths(1));
        closes(g, "the month after");
    }

    /* ============== 3. a small issue under the cap reads as on main, to the bit ============== */
    static void section3() throws Exception {
        out.println("--- 3. a small issue under the cap reads as on main, to the bit ---");
        Game g = AshbourneCheck.town("issuecapcheck-3");
        HouseholdBalance hb = g.getHouseholdBalance();
        assertTrue("fixture: nothing is allotted to the households and waiting to settle", !anyPending(g));
        double spareAll = hb.spareForPaper();
        Sold s = sell(g, spareAll * Auction.MAX_SPARE_IN_ONE_ISSUE / 4);
        Auction.Bidders b = s.bidders();
        Auction.Result r = s.result();
        out.printf("   face %,.0fk against the cap %,.0fk of the spare %,.0fk: stop %.6f%%, the households %,.0fk, firms %,.0fk, world %,.0fk, bank %,.0fk%n",
                r.ask().face(), b.householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE, spareAll, 100 * r.stop(), r.fills().households(),
                r.fills().firms(), r.fills().world(), r.fills().bank());
        assertTrue("fixture: the face is under the cap, at every yield", r.ask().face() < b.householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE);
        close("fixture: the ledger gained the households' allotment, the probe result's fill", s.allotFace(), r.fills().households(), 1e-9);
        assertTrue("...and sold, whole: not short", !r.shortSale() && r.sold() == r.ask().face());
        assertTrue("the sale is the same as on main's rule (the households' cap read in face, at a share of 1), to the bit (every double of the result)",
                r.equals(Auction.runInFace(r.ask(), b.withSpareInOneIssue(1), r.cap())));
        assertTrue("...and so is the rule in money at a share of 1, which does not bind on it either",
                r.equals(Auction.run(r.ask(), b.withSpareInOneIssue(1), r.cap())));
        assertTrue("...and the same run again on the bidders as they are", r.equals(Auction.run(r.ask(), b, r.cap())));
        assertTrue("the households' fill is under the cap", r.fills().households() < b.householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE);

        double paid = AshbourneCheck.settle(g);
        out.printf("   the households were allotted %,.0fk and paid %,.0fk%n", s.allotCash(), paid);
        within("they paid all they were allotted, to the cent", paid, s.allotCash(), MoneyAudit.CENT);
        quietly(() -> g.simulateMonths(1));
        closes(g, "the month after");
    }

    /* ============== 4. nothing holds the bid ============== */
    static void section4() throws Exception {
        out.println("--- 4. nothing holds the bid: every reading after the cap writes is the bare one ---");
        Game g = AshbourneCheck.town("issuecapcheck-4");
        HouseholdBalance hb = g.getHouseholdBalance();
        assertTrue("fixture: nothing is allotted to the households and waiting to settle", !anyPending(g));
        Sold s1 = sell(g, 4 * hb.spareForPaper());
        Auction.Bidders sold1 = s1.bidders();
        out.printf("   the first sale read the households' spare %,.0fk and filled them %,.0fk%n", sold1.householdSpare(), s1.result().fills().households());

        /* (a) after the sale */
        Auction.Bidders read1 = g.auctionBidders(360), read2 = g.auctionBidders(360);
        double bare = bareSpare(g);
        out.printf("   (a) after the sale the spare reads %,.0fk, the bare reading %,.0fk, what the sale read %,.0fk%n",
                read1.householdSpare(), bare, sold1.householdSpare());
        assertTrue("(a) read twice after the sale, the bidders are equal", read1.equals(read2));
        assertTrue("(a) ...and their spare is the cells' less what the ledger holds pending, bit for bit", sameBits(read1.householdSpare(), bare));
        assertTrue("(a) ...which is under what the sale read: the sale's allotment is netted off", bare < sold1.householdSpare());

        /* (d) a second large sale, before the settle */
        Sold s2 = sell(g, 4 * bare);
        Auction.Bidders sold2 = s2.bidders();
        out.printf("   (d) the second sale read the spare %,.0fk and filled the households %,.0fk (%s of it)%n",
                sold2.householdSpare(), s2.result().fills().households(), pct(s2.result().fills().households() / sold2.householdSpare()));
        close("fixture: the ledger gained the second allotment, the probe result's fill", s2.allotFace(), s2.result().fills().households(), 1e-9);
        assertTrue("(d) the second sale bids against the spare the first left, bit for bit", sameBits(sold2.householdSpare(), bare));
        assertTrue("(d) ...and fills the households with the share of it over the dearest a unit of face may cost, exactly",
                s2.result().fills().households() == sold2.householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE / perFace(s2.result()));

        /* (b) after the settle, which pays for both */
        Household[] cells = hb.cellsForMarket();
        double[] savedBefore = new double[cells.length];
        for (int i = 0; i < cells.length; i++) savedBefore[i] = cells[i].savings;
        double paid = AshbourneCheck.settle(g);
        double offTheSpare = 0;
        for (int i = 0; i < cells.length; i++) offTheSpare += (savedBefore[i] - cells[i].savings) * cells[i].households * hb.debtFreeShare(cells[i]);
        Auction.Bidders after = g.auctionBidders(360);
        double bareAfter = bareSpare(g);
        out.printf("   (b) the settle took %,.0fk; the spare reads %,.0fk, the bare reading %,.0fk%n", paid, after.householdSpare(), bareAfter);
        assertTrue("(b) after the settle the spare is the cells' less what is pending, bit for bit", sameBits(after.householdSpare(), bareAfter));
        assertTrue("(b) ...and read twice, the bidders are equal", after.equals(g.auctionBidders(360)));

        /* (c) a reading held from before the settle */
        out.printf("   (c) the reading held from the first sale: spare %,.0fk; after the settle %,.0fk, %,.0fk less; the settle took %,.0fk%n",
                sold1.householdSpare(), after.householdSpare(), sold1.householdSpare() - after.householdSpare(), paid);
        assertTrue("(c) the bidders read before the settle are not the reading after it", !sold1.equals(after));
        /* A cell's spare is its savings past the cushion times its debt-free share (HouseholdBalance.spareFor()) and its payment comes off its
           savings, so the spare falls by the payment times the share: under what the households paid where a cell has households in debt. */
        within("(c) ...their spare is lower by what the settle took, each cell's payment times its debt-free share, to the cent",
                sold1.householdSpare() - after.householdSpare(), offTheSpare, MoneyAudit.CENT);
        assertTrue("(c) ...and lower by something, and not by more than the households paid",
                sold1.householdSpare() - after.householdSpare() > 0 && sold1.householdSpare() - after.householdSpare() <= paid + MoneyAudit.CENT);

        /* (e) the bidders carry the share */
        assertTrue("(e) the bidders carry the share: they are not the bidders at a share of 1", !after.equals(after.withSpareInOneIssue(1)));
        assertTrue("(e) ...and are the bidders at the dial", after.equals(after.withSpareInOneIssue(Auction.MAX_SPARE_IN_ONE_ISSUE)));
        assertTrue("(e) ...the share the reading carries is the dial", after.spareInOneIssue() == Auction.MAX_SPARE_IN_ONE_ISSUE);

        quietly(() -> g.simulateMonths(1));
        closes(g, "the month after");
    }

    /* ============== 5. the cap fires in a played city ============== */

    /** An auction the played city ran, in its month, on its bidders. */
    record Call(int month, Auction.Bidders bidders, Auction.Result result) { }

    static void section5() throws Exception {
        out.println("--- 5. the cap fires in a played city ---");
        Game g = LongPlaytest.probeTodayCity(GameFiles.scratch("issuecapcheck-5"), null);
        AuctionTally tally = g.getDebtManager().getAuctionTally();
        int salesBefore = tally.auctionSales(), from = g.getMonth();
        List<Call> calls = new ArrayList<>();
        List<Call> booked = new ArrayList<>();
        List<Auction.Result> bookings = new ArrayList<>();
        List<Integer> bookedIn = new ArrayList<>();
        g.auctionProbeForTest = (b, r) -> calls.add(new Call(g.getMonth(), b, r));
        tally.probeForTest = r -> { bookings.add(r); bookedIn.add(g.getMonth()); };
        long t0 = System.nanoTime();
        int byHand = 0;
        try {
            for (int borrowed = 0; g.getMonth() < PLAYED_TO; borrowed++) {
                double spare = g.getHouseholdBalance().spareForPaper();
                double times = BORROWS_IN_SPARES[borrowed % BORROWS_IN_SPARES.length];
                int before = tally.auctionSales();
                quietly(() -> g.handleMediumBondLogic(times * spare, 5, GRANULE));
                byHand += tally.auctionSales() - before;
                LongPlaytest.probePlay(g, Math.min(PLAYED_TO, g.getMonth() + BORROW_EVERY));
            }
        } finally {
            g.auctionProbeForTest = null;
            tally.probeForTest = null;
        }
        out.printf("   played from month %d to %d in %.0f s: %d auctions run, %d booked (the tally's sales %d to %d): %d at the treasury's hand, %d by the city itself%n",
                from, g.getMonth(), (System.nanoTime() - t0) / 1e9, calls.size(), bookings.size(), salesBefore, tally.auctionSales(), byHand,
                bookings.size() - byHand);
        assertTrue("fixture: the city booked at least one sale", !bookings.isEmpty());
        assertTrue("the tally counted each booked sale: its sales rose by the sales the probe saw", tally.auctionSales() - salesBefore == bookings.size());
        int domestic = 0, abroad = 0;
        for (Debt d : g.getDebtManager().getDebt()) { if (d.isForeign()) abroad++; else domestic++; }
        out.printf("   the city holds %d pieces of its own paper and %d abroad%n", domestic, abroad);
        AuctionTally.Last shown = tally.lastAuction();
        if (!bookings.isEmpty()) {
            Auction.Result last = bookings.get(bookings.size() - 1);
            assertTrue("...and its last sale is the last the probe saw",
                    shown != null && shown.kind() == last.ask().kind() && shown.months() == last.ask().months()
                            && shown.stop() == last.stop() && shown.sold() == last.sold() && shown.asked() == last.ask().face());
        }

        int matched = 0;
        for (int i = 0; i < bookings.size(); i++) {
            for (Call c : calls) if (c.result() == bookings.get(i)) { booked.add(c); matched++; break; }
        }
        assertTrue("each booked sale is one of the auctions the city ran, on the bidders it ran on", matched == bookings.size());

        boolean within = true, notBelowMain = true, paidWithin = true;
        int overPar = 0;
        double dearest = 0;
        int boundSales = 0, boundQuotes = 0, quotes = 0, raised = 0, soldLess = 0, short1 = 0;
        double worst = 0, soldCapped = 0, soldMain = 0, leastOfShare = 1;
        int heldToShare = 0;
        StringBuilder boundIn = new StringBuilder();
        for (Call c : booked) {
            Auction.Result r = c.result();
            double cap = c.bidders().householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE;
            within &= r.fills().households() <= cap * (1 + EXACT);
            /* In money: the face filled at the price a unit, which the settle charges (REV-ASH4-A). */
            paidWithin &= r.fills().households() * r.pricePer100() / 100 <= cap + MoneyAudit.CENT;
            if (r.pricePer100() > 100) overPar++;
            dearest = Math.max(dearest, r.pricePer100());
            if (cap > 0) worst = Math.max(worst, r.fills().households() / cap);
            if (cap > 0 && r.fills().households() == cap / perFace(r)) {   // held to the share at the dearest a unit may cost
                heldToShare++;
                leastOfShare = Math.min(leastOfShare, r.fills().households() * r.pricePer100() / 100 / cap);
            }
            Auction.Result main = Auction.runInFace(r.ask(), c.bidders().withSpareInOneIssue(1), r.cap());
            notBelowMain &= r.stop() >= main.stop() && r.sold() <= main.sold();
            if (r.stop() > main.stop()) raised++;
            if (r.sold() < main.sold()) soldLess++;
            if (r.shortSale()) short1++;
            soldCapped += r.sold();
            soldMain += main.sold();
            if (bound(c)) {
                boundSales++;
                boundIn.append(boundIn.length() > 0 ? " " : "").append(c.month());
            }
        }
        Set<Call> bookedCalls = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        bookedCalls.addAll(booked);
        for (Call c : calls) {
            if (bookedCalls.contains(c)) continue;
            quotes++;
            if (bound(c)) boundQuotes++;
        }
        StringBuilder months = new StringBuilder();
        for (int m : bookedIn) months.append(months.length() > 0 ? " " : "").append(m);
        out.printf("   %d sales booked, in months %s%n", booked.size(), months);
        out.printf("   the cap bound %d of the %d sales and %d of the %d quotes; the largest households' fill %s of the cap%n",
                boundSales, booked.size(), boundQuotes, quotes, pct(worst));
        out.printf("   the sales the cap bound were in months %s%n", boundIn.length() > 0 ? boundIn : "none");
        out.printf("   %d of the sales sold over par, the dearest at %.4f a unit of face%n", overPar, dearest / 100);
        out.printf("   %d sales held the households to the share at the dearest a unit may cost; the least of the share they paid in money at one %s%n",
                heldToShare, pct(leastOfShare));
        out.printf("   against main's rule on the same bidders: %d sales cleared at a higher stop, %d sold less (%d short), %,.0fk sold against %,.0fk%n",
                raised, soldLess, short1, soldCapped, soldMain);
        assertTrue("every booked sale has the households' fill within the share of the spare it was run on", within);
        assertTrue("...and none has a lower stop, or sold more, than on main's rule", notBelowMain);
        assertTrue("...and what the households were allotted in money, the fill at the price, is within the share to the cent", paidWithin);
    }

    /** What a unit of face may cost the households at this sale's stop, as their bid read it: the dearest the sale could strike there or above, up to its ceiling. */
    static double perFace(Auction.Result r) {
        return Auction.dearestPerFaceAt(r.stop(), r.ask(), r.ceiling());
    }

    /** These bidders with the bank's room and the funding it asks over fair set as given, the rest as they are. */
    static Auction.Bidders withBank(Auction.Bidders b, double room, double extra) {
        return new Auction.Bidders(b.depositRate(), b.worldRate(), b.countryPremium(), b.householdSpare(), b.firmsIdle(), b.firmsHeld(),
                b.worldStock(), b.worldPanicking(), b.monthlyGdp(), room, extra, b.spareInOneIssue());
    }

    /** The four bids at y on main's households' rule, read in face (min(want, spare x share, face), no money conversion): main's own at a share of 1. */
    static Auction.Fill mainBidsAt(double y, Auction.Bidders b, Auction.Ask a) {
        return new Auction.Fill(Auction.householdsAt(y, b, a.face()), Auction.firmsAt(y, b), Auction.worldAt(y, b), Auction.bankAt(y, b, a.fair()));
    }

    /** Whether the cap held the households' bid back at the stop of this auction: what they would have bid at it on main's rule is more. */
    static boolean bound(Call c) {
        Auction.Result r = c.result();
        return Auction.householdsAt(r.stop(), c.bidders().withSpareInOneIssue(1), r.ask().face()) > r.fills().households();
    }

    /* ============== what each cell paid, against the share of its own spare ============== */

    /** The cells as they stood before a payment: savings, cushion and spare for paper, each cell's for every household of it. */
    record Cells(Household[] cells, double[] savings, double[] cushions, double[] spares) {

        static Cells of(HouseholdBalance hb) {
            Household[] cells = hb.cellsForMarket();
            double[] savings = new double[cells.length], cushions = new double[cells.length], spares = new double[cells.length];
            for (int i = 0; i < cells.length; i++) {
                savings[i] = cells[i].savings;
                cushions[i] = HouseholdBalance.cushion(cells[i]);
                spares[i] = hb.bondSpare(cells[i]);
            }
            return new Cells(cells, savings, cushions, spares);
        }

        /** What they paid since, in all; and the assertions that each cell paid at most the share of its spare to the cent, and none out of its cushion. */
        double paidSince(String what) {
            return paidSince(what, Auction.MAX_SPARE_IN_ONE_ISSUE);
        }

        /** ...and at this share of its spare at most: 1 for a business's bond, which the cap does not reach. */
        double paidSince(String what, double share) {
            double owed = 0, worst = 0;
            boolean withinShare = true, cushionsKept = true;
            for (int i = 0; i < cells.length; i++) {
                Household c = cells[i];
                double pay = (savings[i] - c.savings) * c.households;
                owed += pay;
                withinShare &= pay <= share * spares[i] + MoneyAudit.CENT;
                if (spares[i] > 0) worst = Math.max(worst, pay / spares[i]);
                cushionsKept &= c.savings >= Math.min(savings[i], cushions[i]) - 1e-9 * Math.max(1, savings[i]);
            }
            out.printf("   %s: the cells paid %,.0fk; the most any cell paid of its spare %s (the share %s)%n",
                    what, owed, pct(worst), pct(share));
            assertTrue(what + ": every cell paid at most the share of its own spare, to the cent", withinShare);
            assertTrue(what + ": no cell paid out of its cushion", cushionsKept);
            return owed;
        }
    }

    /* ============== 6. a reopening over par: the cap is read in money ============== */
    static void section6() throws Exception {
        out.println("--- 6. a reopening sold over par: the cap is read in money, and no cell pays more than the share ---");
        Game g = AshbourneCheck.town("issuecapcheck-6");
        HouseholdBalance hb = g.getHouseholdBalance();
        assertTrue("fixture: nothing is allotted to the households and waiting to settle", !anyPending(g));
        assertTrue("fixture: the town has no 30-year line to reopen", g.getDebtManager().benchmarkLine(30) == null);

        /* The line: a large issue, short at the default ceiling, so its coupon is fair and the tail, rounded down to the step. */
        Sold first = sell(g, shortAsk(g, hb.spareForPaper()));
        Auction.Result r1 = first.result();
        out.printf("   the line: a new 30-year issue sold %,.0fk at %.4f%% (fair %.4f%%), its coupon %.4f%%, at %.4f a unit of face%n",
                r1.sold(), 100 * r1.stop(), 100 * r1.ask().fair(), 100 * r1.coupon(), r1.pricePer100() / 100);
        assertTrue("fixture: it opened a line, at a coupon over its fair", r1.ask().isNewLine() && r1.sold() > 0 && r1.coupon() > r1.ask().fair());
        AshbourneCheck.settle(g);
        assertTrue("fixture: its households' allotment is settled", !anyPending(g));

        /* The reopening, at fair: the line's coupon is over the stop, so it sells over par. */
        Cells before = Cells.of(hb);
        double spareAll = hb.spareForPaper();
        Sold s = sell(g, 4 * spareAll, Auction.Cap.at(0));
        Auction.Bidders b = s.bidders();
        Auction.Result r = s.result();
        double perFace = r.pricePer100() / 100;
        double inOneIssue = b.householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE;
        out.printf("   the reopening: face %,.0fk at %.4f%% (fair %.4f%%), the line's coupon %.4f%%, at %.4f a unit; the households' fill %,.0fk of face%n",
                r.ask().face(), 100 * r.stop(), 100 * r.ask().fair(), 100 * r.coupon(), perFace, r.fills().households());
        // To the 1e-12 Game.issueLongBond matches a line at: LongTermBond keeps the coupon a month at a time, so 5.375% reads back an ulp off.
        assertTrue("fixture: the sale reopens the line, at its coupon", !r.ask().isNewLine() && Math.abs(r.coupon() - r1.coupon()) < 1e-12);
        assertTrue("fixture: at fair, under the line's coupon, it sells over par", r.stop() < r.coupon() && perFace > 1);
        assertTrue("fixture: the sale's bidders carry the cells' spare, none of it pending", sameBits(b.householdSpare(), spareAll));
        assertTrue("a unit of face may cost them the paper's price at the stop: its payments are fixed, so the price falls as the yield rises",
                perFace(r) == perFace);
        double inFace = Auction.householdsAt(r.stop(), b, r.ask().face());
        assertTrue("fixture: the cap binds: read in face it would let the households bid more", inFace > r.fills().households());
        close("the households' fill is the share of their spare over the price of a unit of face", r.fills().households(), inOneIssue / perFace, EXACT);
        close("fixture: the ledger gained the households' allotment, the probe result's fill", s.allotFace(), r.fills().households(), 1e-9);
        /* The ledger allots the money a unit of face raised, the proceeds over the face sold: the price less the fee's part. */
        within("the money they were allotted is their fill at what a unit of face raised, to the cent",
                s.allotCash(), r.fills().households() * r.proceeds() / r.sold(), MoneyAudit.CENT);
        assertTrue("...which is at most the share of their spare, to the cent", s.allotCash() <= inOneIssue + MoneyAudit.CENT);
        out.printf("   read in face the cap would have allotted %,.0fk of face, %,.0fk in money: %s of their spare, not %s%n",
                inFace, inFace * perFace, pct(inFace * perFace / spareAll), pct(Auction.MAX_SPARE_IN_ONE_ISSUE));
        assertTrue("...where the cap read in face would have taken more than the share, in money", inFace * perFace > inOneIssue + MoneyAudit.CENT);

        /* Main's rule, the true reference (REV-ASH4-A's short look): the households' cap read in face at a share of 1, min(want, spare,
           face), with no money conversion. The rule in money at a share of 1 is NOT main on paper sold over par: it fills them with what
           the whole spare buys at the price, less face than main's. */
        Auction.Bidders whole = b.withSpareInOneIssue(1);
        Auction.Result main = Auction.runInFace(r.ask(), whole, r.cap());
        Auction.Result one = Auction.run(r.ask(), whole, r.cap());
        out.printf("   main's rule (in face, the whole spare) fills the households %,.0fk of face, %,.0fk in money, %s of their spare;"
                        + " the rule in money at a share of 1, not main here, %,.0fk of face, %s%n",
                main.fills().households(), main.fills().households() * main.pricePer100() / 100,
                pct(main.fills().households() * main.pricePer100() / 100 / spareAll), one.fills().households(),
                pct(one.fills().households() * one.pricePer100() / 100 / spareAll));
        assertTrue("main's rule fills the households its bid in face at its stop, exactly: min(want, spare, face), within what it sold",
                main.fills().households() == Math.min(Auction.householdsAt(main.stop(), whole, r.ask().face()), main.sold()));
        assertTrue("...which here is their whole spare in face, so in money it takes more than all of it", main.fills().households() == whole.householdSpare()
                && main.fills().households() * main.pricePer100() / 100 > spareAll);
        assertTrue("the rule in money at a share of 1 is not main on this paper: it fills them with the whole spare over the price, less face",
                one.fills().households() == whole.householdSpare() / perFace(one) && one.fills().households() < main.fills().households());

        double paid = AshbourneCheck.settle(g);
        double owed = before.paidSince("the reopening's settle");
        within("the households paid, in all, what they were allotted, to the cent", paid, s.allotCash(), MoneyAudit.CENT);
        within("...which is what the cells paid, to the cent", owed, paid, MoneyAudit.CENT);

        /* A new line of every kind, on the town's curve, at every stop from fair to fair + MAX_TAIL: with nobody bidding it is priced at the
           stop asked, and some sells over par; on the town's own bidders the households' fill costs them at most their share at the price. */
        DebtManager dm = g.getDebtManager();
        YieldCurve curve = dm.quoteCurve(r.ask().face());
        double[] dial = dm.expectedPolicyPath(), growth = dm.expectedInflationGrowth();
        List<Auction.Ask> asks = new ArrayList<>();
        for (int years : LongTermBond.MATURITIES)
            asks.add(new Auction.Ask(Auction.Kind.BOND, years * 12, r.ask().face(),
                    DebtManager.fairYieldOn(curve, Auction.Kind.BOND, years * 12), Double.NaN, 0, curve::pvAtSpread));
        for (int years : new int[]{3, 5, 10, 20})
            asks.add(new Auction.Ask(Auction.Kind.AMORTIZING, years * 12, r.ask().face(),
                    DebtManager.fairYieldOn(curve, Auction.Kind.AMORTIZING, years * 12), Double.NaN, 0, curve::pvAtSpread));
        for (int years : FloatingRateNote.MATURITIES) {
            int months = years * 12;
            asks.add(new Auction.Ask(Auction.Kind.FLOATING, months, r.ask().face(), DebtManager.fairYieldOn(curve, Auction.Kind.FLOATING, months),
                    Double.NaN, 0, curve::pvAtSpread, DebtManager.fairMargin(curve, dial, months),
                    margin -> FloatingRateNote.flowsFor(100, margin, dial, months)));
        }
        for (int years : InflationLinkedBond.MATURITIES) {
            int months = years * 12;
            asks.add(new Auction.Ask(Auction.Kind.LINKED, months, r.ask().face(), DebtManager.fairYieldOn(curve, Auction.Kind.LINKED, months),
                    Double.NaN, 0, curve::pvAtSpread, DebtManager.fairRealCoupon(curve, growth, months),
                    real -> InflationLinkedBond.flowsFor(100, real, 1.0, growth, months)));
        }
        double dearest = 0;
        String dearestAt = "";
        int steps = 80, overPar = 0, boundOverPar = 0, cleared = 0, held = 0;
        boolean inMoney = true, lowest = true, monotone = true, aboveThePrice = true;
        double worstInMoney = 0, leastStepped = 1, leastMoving = 1;
        Auction.Bidders town = g.auctionBidders(360);
        double townShare = town.householdSpare() * Auction.MAX_SPARE_IN_ONE_ISSUE;
        /* Each line at a second face too, four times the share, sold to the town's bidders with the bank's room set so the bids fill the
           issue exactly halfway up the tail (the bank bidding from fair): there the households' want passes the share, and a sale whose
           cap reaches that far clears, at a stop the bisection finds on the households', firms' and world's bids below it. */
        int lines = asks.size();
        for (int i = 0; i < lines; i++) {
            Auction.Ask a = asks.get(i);
            asks.add(new Auction.Ask(a.kind(), a.months(), 4 * townShare, a.fair(), a.lineCoupon(), a.fee(), a.pricer(), a.fairCoupon(), a.schedule()));
        }
        java.util.Map<Auction.Ask, Auction.Bidders> sold = new java.util.IdentityHashMap<>();
        for (int i = 0; i < asks.size(); i++) {
            Auction.Ask a = asks.get(i);
            if (i < lines) { sold.put(a, town); continue; }
            Auction.Bidders noBank = withBank(town, 0, 0);
            double half = a.fair() + Auction.MAX_TAIL / 2;
            double room = Math.max(0, a.face() - Auction.bidsAt(half, noBank, a, Auction.Cap.at(a.fair() + Auction.MAX_TAIL)).total());
            sold.put(a, withBank(town, room, 0));
        }
        for (Auction.Ask a : asks) {
            Auction.Bidders bidders = sold.get(a);
            boolean stepped = a.kind() == Auction.Kind.BOND || a.kind() == Auction.Kind.LINKED;
            for (int k = 0; k <= steps; k++) {
                Auction.Cap at = Auction.Cap.at(a.fair() + Auction.MAX_TAIL * k / steps);
                // Nobody bids, so the sale is short at its ceiling and prices the paper there: the stop is the yield asked.
                Auction.Result q = Auction.run(a, Auction.Bidders.none(), at);
                if (q.pricePer100() > dearest) {
                    dearest = q.pricePer100();
                    dearestAt = String.format("%s %d months at %.4f%% (fair %.4f%%)", a.kind(), a.months(), 100 * q.stop(), 100 * a.fair());
                }
                Auction.Result t = Auction.run(a, bidders, at);
                double cost = t.fills().households() * t.pricePer100() / 100;
                inMoney &= cost <= townShare * (1 + EXACT);
                worstInMoney = Math.max(worstInMoney, cost / townShare);
                if (t.fills().households() == townShare / perFace(t)) {   // held to the share at the dearest a unit may cost
                    held++;
                    if (stepped) leastStepped = Math.min(leastStepped, cost / townShare);
                    else leastMoving = Math.min(leastMoving, cost / townShare);
                }
                if (!t.shortSale() && t.stop() > a.fair()) {   // a sale that clears over fair: its stop is the lowest yield the bids cover
                    cleared++;
                    lowest &= Auction.bidsAt(t.stop() - 2 * Auction.STOP_TOLERANCE, bidders, a, at).total() < a.face();
                }
                if (t.pricePer100() > 100) {
                    overPar++;
                    if (Auction.householdsAt(t.stop(), bidders, a.face()) * t.pricePer100() / 100 > townShare * (1 + EXACT)) boundOverPar++;
                }
            }
            /* The bid as the default cap's sale reads it, on a fine grid from fair to its ceiling: never falling with the yield, and a unit
               of face never read under what the sale would strike it at there. */
            double ceiling = a.fair() + Auction.MAX_TAIL, last = -1, lastDear = Double.POSITIVE_INFINITY;
            for (int k = 0; k <= 4 * steps; k++) {
                double y = a.fair() + Auction.MAX_TAIL * k / (4 * steps);
                double h = Auction.householdsAt(y, bidders, a, Auction.Cap.DEFAULT), dear = Auction.dearestPerFaceAt(y, a, ceiling);
                monotone &= h >= last && dear <= lastDear;
                aboveThePrice &= dear >= Auction.run(a, Auction.Bidders.none(), Auction.Cap.at(y)).pricePer100() / 100;
                last = h;
                lastDear = dear;
            }
        }
        out.printf("   %d new lines (14 kinds and terms at two faces), each at %d stops from fair to fair + MAX_TAIL: the dearest with nobody bidding %.6f a unit, %s%n",
                asks.size(), steps + 1, dearest / 100, dearestAt);
        out.printf("   on the town's bidders %d of the sales sold over par, %d of them where the bid read in face would cost more than the share;"
                + " the most the households' fill cost %s of the share%n", overPar, boundOverPar, pct(worstInMoney));
        out.printf("   %d sales held the households to the share at the dearest a unit may cost: they paid at least %s of it on a new bond line"
                + " or linker (the coupon's step), %s on an amortizing bond or floater (DEAREST_BAND); %d sales cleared over fair%n",
                held, pct(leastStepped), pct(leastMoving), cleared);
        assertTrue("fixture: a new line can sell over par on the town's curve (so its price is read at the stop)", dearest > 100);
        assertTrue("fixture: on the town's bidders, some such sale has the households' bid read in face cost more than the share", boundOverPar > 0);
        assertTrue("on every one of them the households' fill costs at most their share of the spare at the price it sold at", inMoney);
        assertTrue("fixture: some of the sales cleared over fair, with a stop to find", cleared > 0);
        assertTrue("...and each one's stop is the lowest yield the bids cover, to the bisection's tolerance: no stop overstated", lowest);
        assertTrue("the households' bid never falls as the yield rises, and the dearest a unit may cost never rises, on every new line", monotone);
        assertTrue("...and the dearest a unit may cost is never under what the sale would strike a unit at, at any yield", aboveThePrice);

        quietly(() -> g.simulateMonths(1));
        closes(g, "the month after");
    }

    /* ============== 7. a business's bond at issue reads as on main ============== */
    static void section7() throws Exception {
        out.println("--- 7. a business's bond at issue has no such cap: the households bid for it by the rule before this one, to the bit ---");
        Game g = AshbourneCheck.town("issuecapcheck-7");
        HouseholdBalance hb = g.getHouseholdBalance();
        BondMarket bm = g.getBondMarket();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        String issuer = null;
        for (String k : Sectors.KEYS) {
            if (credit.isBorrowingBlocked(k) || !(credit.getAssets(k) > 0)) continue;
            if (issuer == null || credit.getAssets(k) > credit.getAssets(issuer)) issuer = k;
        }
        assertTrue("fixture: a business may borrow", issuer != null);
        double spareAll = hb.spareForPaper();
        double amount = 4 * spareAll;
        int m = g.getMonth();
        BusinessDebtManager.Plan p = bm.plan(issuer, amount, credit.projectRate(issuer, amount), amount, amount, amount, m);
        assertTrue("fixture: the book takes a bond of it", p != null && p.hasBond());
        BondMarket.Demand dm = bm.new Demand(issuer, p.bondFace(), p.offered(), p.dealDebt(), p.extraAssets());
        double y = p.coupon(), inOneIssue = dm.householdSpare * Auction.MAX_SPARE_IN_ONE_ISSUE;
        assertTrue("fixture: the bidders read the households' spare for paper", sameBits(dm.householdSpare, spareAll));
        /* The rule of BondMarket before this batch, on the demand's own figures, over yields from under its floor to past where no bid grows. */
        double floor = dm.el + dm.deposit;
        int wrong = 0, past = 0;
        for (int i = 0; i <= 320; i++) {
            double at = floor - .01 + i * .0005;
            double rule = businessRule(dm, at);
            if (!sameBits(dm.households(at), rule)) wrong++;
            if (rule > inOneIssue) past++;
        }
        out.printf("   %s's bond: face %,.0fk of %,.0fk offered at %.4f%%; the households' spare %,.0fk, a quarter of it %,.0fk; of 321 yields the rule bids past the quarter at %d%n",
                issuer, p.bondFace(), dm.offered, 100 * y, spareAll, inOneIssue, past);
        assertTrue("fixture: at some of the yields the rule bids more than the share a city's issue takes of the spare", past > 0);
        assertTrue("the households' bid is the rule's at every yield, to the bit", wrong == 0);
        assertTrue("fixture: at the coupon too they bid more than that share", businessRule(dm, y) > inOneIssue);
        double bid = dm.households(y), scale = Math.min(1, p.bondFace() / dm.total(y));

        Cells before = Cells.of(hb);
        double proceeds = bm.issue(p, m);
        // What is left is the issuer's, which the caller hands it (BondMarket.issue(); Game's investor does as much).
        g.getEconomyManager().setSectorCash(issuer, g.getEconomyManager().getSectorCash(issuer) + proceeds);
        double owed = before.paidSince("the bond's issue", 1);
        out.printf("   sold, the households pay %,.0fk, %s of their spare, each bid filled %s%n", owed, pct(owed / spareAll), pct(scale));
        within("the households paid their bid at the coupon times the fill, to the cent", owed, bid * scale, MoneyAudit.CENT);
        assertTrue("...more than a city's issue takes of the same spare, so no cap of it reached the sale", owed > inOneIssue + MoneyAudit.CENT);

        quietly(() -> g.simulateMonths(1));
        closes(g, "the month after");
    }

    /** What the households bid for a business's bond at this yield on main 0.9.226 (BondMarket.Demand.households()): the paper's share of the issue offered, out of all their spare. */
    static double businessRule(BondMarket.Demand dm, double y) {
        double share = Math.min(HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE,
                HouseholdBalance.HOUSEHOLD_PAPER_APPETITE * Math.max(0, y - dm.el - dm.deposit));
        return Math.min(dm.householdSpare, share * dm.offered);
    }
}
