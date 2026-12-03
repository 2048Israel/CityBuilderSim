package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Supplier;

/**
 * The model behind the page a short order opens (GapFunding): how the gap past the cash is paid, and for how long.
 *
 * WHY (UX16, 2026-12-03). Jerus, 2026-11-27, on the page "buy on credit" opens: "should also be updated and show a few more options",
 * and "a quick (change duration) dropdown". The page offered a 20-year bond and a 6-month bill; it offers now the overdraft, a bill of 3, 6
 * or 12 months, a bond of 5, 10, 20 or 30 years and only what the cash covers. Money moves by each, so each must book what it quoted, and
 * the card a one-click order meets must be today's to the cent.
 *
 * What this has to prove (BorrowCheck's trading town, its bidders handed what fills a sale):
 *
 *   1. The default is today's: the cards open at today's terms, and their quotes and what they book are the page's of before to the bit -
 *      on twin towns, one paying the old page's way and one GapFunding's, the cash, the paper and the debt the same after the order and
 *      after the month that follows.
 *   2. Every term quotes the model's own: each bill and bond is Game's quote for the same gap, term, lot and cap, and the borrow screen's
 *      (Borrowing.quote()) for the same bill's cash or bond's face; a quote is a look; its month's cost is the paper's own; the rate moves
 *      as the term does.
 *   3. Each choice issues exactly what it quoted: the cash raised, the face owed, the coupon a month and the debt, to the cent, and the order
 *      then placed - at every term.
 *   4. The overdraft: an order within its room is placed, the cash under by what the quote said it adds, the city's debt up by that to the
 *      cent and its month's interest the advances' own; past the room, or with the ceiling reached, nothing is placed and nothing moves;
 *      the room is the central bank's rule (discretionaryRoom()) on an overdrawn treasury too; and once the order is placed nothing else
 *      goes under, even when the order throws.
 *   5. Only what the cash covers: a run cut to the most the cash buys - whole orders, then the first cut - placed whole with nothing
 *      borrowed, and one more of the cut order past the cash; the land office's plots the same.
 *   6. "More…": the borrow screen's ask is the least whose sale raises the gap, the screen's own "cover the gap".
 *   7. The months after close in the money audit, to its tolerance, with everything above on the books.
 */
public final class GapFundingCheck {

    static int fails = 0;
    static int asserted = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** The model's unit is a thousand, so a cent is a hundred-thousandth of it. */
    static final double CENT = BorrowCheck.CENT;

    /** How many of the order the fixture asks for: several, so the cash can cover some and not all. */
    static final long ORDER = 6;

    static void check(String label, boolean ok) {
        asserted++;
        if (!ok) fails++;
        out.printf("  %-118s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void cent(String label, double actual, double expected) {
        asserted++;
        boolean ok = Math.abs(actual - expected) <= Math.max(CENT, 1e-12 * Math.abs(expected));
        if (!ok) fails++;
        out.printf("  %-118s %s%n", label, ok ? "OK" : String.format("FAIL  %,.9f, expected %,.9f", actual, expected));
    }

    static void bit(String label, double actual, double expected) {
        asserted++;
        boolean ok = Double.compare(actual, expected) == 0;
        if (!ok) fails++;
        out.printf("  %-118s %s%n", label, ok ? "OK" : String.format("FAIL  %.17g, expected %.17g", actual, expected));
    }

    static <T> T quietly(Supplier<T> work) {
        PrintStream shown = System.out;
        System.setOut(quiet);
        try { return work.get(); } finally { System.setOut(shown); }
    }

    static Game town(String label) {
        return quietly(() -> BorrowCheck.town(label));
    }

    static void month(Game g) {
        BorrowCheck.press(g);
    }

    /** The order the fixtures place: Houses, a city's own build, several of them. */
    static BuildingsTemplate house(Game g) {
        return TreasuryCheck.template(g, "House");
    }

    static LinkedHashMap<BuildingsTemplate, Long> run(BuildingsTemplate t, long n) {
        LinkedHashMap<BuildingsTemplate, Long> run = new LinkedHashMap<>();
        run.put(t, n);
        return run;
    }

    /** Every order of the run placed in turn, as the page's goAhead() places it; true when all were. */
    static boolean place(Game g, java.util.Map<BuildingsTemplate, Long> run) {
        return quietly(() -> {
            for (java.util.Map.Entry<BuildingsTemplate, Long> e : run.entrySet()) {
                if (g.buildStack(e.getKey(), e.getValue(), false) != Game.BuildResult.SUCCESS) return false;
            }
            return true;
        });
    }

    /** The cash set to this share of the run's invoice, between months, as BorrowCheck overdraws its town: the order is short by the rest. */
    static double shortOf(Game g, java.util.Map<BuildingsTemplate, Long> run, double share) {
        double invoice = g.buildRunInvoice(run);
        g.setCashForTest(invoice * share);
        g.priceTheDebtMarket();
        g.getDebtManager().updateInterest();
        return g.buildFundingGap(run);
    }

    static boolean closes(Game g) {
        return BorrowCheck.closes(g);
    }

    record Books(double cash, double principal, double coupon, double debt, int month) {
        static Books of(Game g) {
            DebtManager d = g.getDebtManager();
            return new Books(g.getCash(), d.getAllPrincipal(), d.getMonthlyCoupon(), g.getCityDebt(), g.getMonth());
        }
        boolean same(Books o) {
            return Double.compare(cash, o.cash) == 0 && Double.compare(principal, o.principal) == 0
                    && Double.compare(coupon, o.coupon) == 0 && Double.compare(debt, o.debt) == 0 && month == o.month;
        }
    }

    public static void main(String[] args) {
        out = System.out;
        quiet = new PrintStream(OutputStream.nullOutputStream());
        // The town is BorrowCheck's, built through DebtMoneysCheck's quiet months.
        BorrowCheck.out = out;
        BorrowCheck.quiet = quiet;
        DebtMoneysCheck.out = out;
        DebtMoneysCheck.quiet = quiet;
        out.println("=== GapFundingCheck: how the gap past the cash is paid, and for how long (UX16) ===");
        theDefault();
        everyTerm();
        eachIssues();
        overdraft();
        cashCovers();
        more();
        out.printf("%nGapFundingCheck: %d assertions, %d failed%n", asserted, fails);
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ----- 1. the default is today's ----- */

    static void theDefault() {
        out.println("--- 1. the default is today's: today's terms, today's quotes, and on twin towns today's books ---");
        check("the bill's card opens at today's term (Game.BUILD_NOTE_MONTHS), the bond's at today's (Game.BUILD_BOND_YEARS)",
                GapFunding.defaultTerm(GapFunding.Way.BILL) == Game.BUILD_NOTE_MONTHS
                && GapFunding.defaultTerm(GapFunding.Way.BOND) == Game.BUILD_BOND_YEARS);
        check("both default terms are among the dropdown's", GapFunding.offered(GapFunding.Way.BILL, Game.BUILD_NOTE_MONTHS)
                && GapFunding.offered(GapFunding.Way.BOND, Game.BUILD_BOND_YEARS));
        check("Jerus's terms are the dropdown's: 3, 6 and 12 months; 5, 10 and 30 years",
                GapFunding.offered(GapFunding.Way.BILL, 3) && GapFunding.offered(GapFunding.Way.BILL, 6) && GapFunding.offered(GapFunding.Way.BILL, 12)
                && GapFunding.offered(GapFunding.Way.BOND, 5) && GapFunding.offered(GapFunding.Way.BOND, 10) && GapFunding.offered(GapFunding.Way.BOND, 30));

        for (GapFunding.Way way : List.of(GapFunding.Way.BOND, GapFunding.Way.BILL)) {
            Game was = town("gap-was-" + way), now = town("gap-now-" + way);
            BuildingsTemplate h = house(was), h2 = house(now);
            double gapWas = shortOf(was, run(h, ORDER), .5), gapNow = shortOf(now, run(h2, ORDER), .5);
            check("fixture (" + way + "): the twin towns are the same city, short by the same gap", Books.of(was).same(Books.of(now))
                    && Double.compare(gapWas, gapNow) == 0 && gapWas > 0);
            Auction.Cap cap = Auction.Cap.DEFAULT;
            int term = GapFunding.defaultTerm(way);
            // The page of before, as BuildScreen.runOffers() and LandScreen.offers() quoted and booked it.
            DebtQuote before = way == GapFunding.Way.BOND ? was.quoteLongBondForCash(gapWas, Game.BUILD_BOND_YEARS, was.issueLot("Term"), cap)
                    : was.quoteTBill(gapWas, Game.BUILD_NOTE_MONTHS, was.issueLot("Note"), cap);
            GapFunding.Quote q = GapFunding.paper(now, way, gapNow, term, cap);
            check("the default " + GapFunding.name(way, term) + "'s quote is the old page's, to the bit", Borrowing.same(q.paper(), before));
            quietly(() -> way == GapFunding.Way.BOND ? was.handleLongBondForCash(gapWas, Game.BUILD_BOND_YEARS, was.issueLot("Term"), cap)
                    : was.handleTBillLogic(gapWas, Game.BUILD_NOTE_MONTHS, was.issueLot("Note"), cap));
            quietly(() -> GapFunding.issue(now, q, cap));
            check("booked, the twins' cash, paper, coupon and debt are the same to the bit", Books.of(was).same(Books.of(now)));
            check("the order then placed on both", place(was, run(h, ORDER)) && place(now, run(h2, ORDER)));
            check("placed, the twins' books are the same to the bit", Books.of(was).same(Books.of(now)));
            month(was);
            month(now);
            check("the month after, the twins' books are the same to the bit, the same month", Books.of(was).same(Books.of(now)));
            check("and both months close in the money audit", closes(was) && closes(now));
        }
    }

    /* ----- 2. every term quotes the model's own ----- */

    static void everyTerm() {
        out.println("--- 2. every term quotes the model's own: Game's for the same terms, the borrow screen's, a look ---");
        Game g = town("gap-terms");
        double gap = shortOf(g, run(house(g), ORDER), .5);
        Auction.Cap cap = Auction.Cap.DEFAULT;
        Books books = Books.of(g);
        java.util.Set<Double> rates = new java.util.HashSet<>(), months = new java.util.HashSet<>();
        for (GapFunding.Way way : List.of(GapFunding.Way.BILL, GapFunding.Way.BOND)) {
            for (int term : GapFunding.terms(way)) {
                String name = GapFunding.name(way, term);
                GapFunding.Quote q = GapFunding.paper(g, way, gap, term, cap);
                DebtQuote games = way == GapFunding.Way.BILL ? g.quoteTBill(gap, term, g.issueLot("Note"), cap)
                        : g.quoteLongBondForCash(gap, term, g.issueLot("Term"), cap);
                check(name + ": Game's own quote for the same gap, term, lot and cap, to the bit", Borrowing.same(q.paper(), games));
                Borrowing.Ask ask = new Borrowing.Ask(way == GapFunding.Way.BILL ? "Note" : "Term", null, term,
                        way == GapFunding.Way.BILL ? gap : q.paper().faceValue(), cap, false, false);
                DebtQuote screen = Borrowing.quote(g, ask);
                check(name + ": the borrow screen's quote for the same " + (way == GapFunding.Way.BILL ? "cash" : "face") + " - its rate, face, cash and coupon",
                        screen != null && Double.compare(screen.marketRate(), q.paper().marketRate()) == 0
                        && Double.compare(screen.faceValue(), q.paper().faceValue()) == 0
                        && Double.compare(screen.cashReceived(), q.paper().cashReceived()) == 0
                        && Double.compare(screen.monthlyInterest(), q.paper().monthlyInterest()) == 0);
                bit(name + ": the rate is the paper's yield", q.rate(), q.paper().marketRate());
                bit(name + ": a month's cost is " + (way == GapFunding.Way.BILL ? "its cost over its months" : "its coupon bill"), q.monthly(),
                        way == GapFunding.Way.BILL ? q.paper().totalCost() / term : q.paper().monthlyInterest());
                check(name + ": it raises the gap", q.covers() && q.paper().cashReceived() >= gap);
                check(name + ": struck twice, the same to the bit", Borrowing.same(GapFunding.paper(g, way, gap, term, cap).paper(), q.paper()));
                rates.add(q.rate());
                months.add(q.monthly());
            }
        }
        check("quoting every term moved nothing: the cash, the paper, the debt, the month", Books.of(g).same(books));
        check("the rate and the month's cost move as the term does (" + rates.size() + " rates, " + months.size() + " costs over 7 terms)",
                rates.size() > 1 && months.size() > 1);
        GapFunding.Quote o = GapFunding.overdraft(g, g.buildRunInvoice(run(house(g), ORDER)));
        bit("the overdraft's rate is the advances' at the policy rate", o.rate(), CentralBank.advanceRate(g.getDebtManager().getPolicyRate()));
        bit("its month's cost is the advances' interest on what it adds", o.monthly(),
                CentralBank.interestOn(o.gap(), g.getDebtManager().getPolicyRate()));
        check("quoting the overdraft moved nothing either", Books.of(g).same(books));
    }

    /* ----- 3. each choice issues exactly what it quoted ----- */

    static void eachIssues() {
        out.println("--- 3. each choice issues exactly what it quoted, at every term, and the order is placed ---");
        for (GapFunding.Way way : List.of(GapFunding.Way.BILL, GapFunding.Way.BOND)) {
            for (int term : GapFunding.terms(way)) {
                String name = GapFunding.name(way, term);
                Game g = town("gap-issue-" + way + "-" + term);
                BuildingsTemplate h = house(g);
                double gap = shortOf(g, run(h, ORDER), .5);
                Auction.Cap cap = Auction.Cap.DEFAULT;
                GapFunding.Quote q = GapFunding.paper(g, way, gap, term, cap);
                Books before = Books.of(g);
                quietly(() -> GapFunding.issue(g, q, cap));
                Books after = Books.of(g);
                cent(name + ": the cash raised is the quote's", after.cash() - before.cash(), q.paper().cashReceived());
                cent(name + ": the face owed is the quote's", after.principal() - before.principal(), q.paper().faceValue());
                cent(name + ": the coupon a month is the quote's", after.coupon() - before.coupon(), q.paper().monthlyInterest());
                cent(name + ": the debt is up by the face", after.debt() - before.debt(), q.paper().faceValue());
                double invoice = g.buildRunInvoice(run(h, ORDER));
                check(name + ": the order is then placed", place(g, run(h, ORDER)));
                cent(name + ": and the cash is what was raised less the order", g.getCash(), after.cash() - invoice);
                month(g);
                check(name + ": the month after closes in the money audit", closes(g));
            }
        }
    }

    /* ----- 4. the overdraft ----- */

    static void overdraft() {
        out.println("--- 4. the overdraft: within its room placed, past it nothing, its room the central bank's rule ---");
        Game g = town("gap-overdraft");
        BuildingsTemplate h = house(g);
        LinkedHashMap<BuildingsTemplate, Long> order = run(h, ORDER);
        double invoice = g.buildRunInvoice(order);
        CentralBank cb = g.getCentralBank();
        shortOf(g, order, .5);
        // The ceiling set so the room holds the gap twice over: months of the trailing revenue.
        double revenue = cb.ceilingAt(1);
        cb.setAdvancesCeilingMonths(Math.min(CentralBank.MAX_ADVANCES_CEILING, (cb.getAdvancesToTreasury() + invoice) / Math.max(1e-9, revenue)));
        GapFunding.Quote q = GapFunding.overdraft(g, invoice);
        check("fixture: the order is short, and the overdraft's room holds what it adds", g.buildFundingGap(order) > 0 && q.covers() && q.gap() > 0);
        cent("it adds the invoice past the cash", q.gap(), invoice - g.getCash());
        cent("its room is the central bank's: discretionaryRoom() past the cash", q.room(), g.discretionaryRoom() - Math.max(0, g.getCash()));
        check("outside it, the order is refused as ever: buildStack() says NEEDS_FUNDING", quietly(() -> g.buildStack(h, ORDER, false)) == Game.BuildResult.NEEDS_FUNDING);
        Books dear = Books.of(g);
        check("an order dearer than the invoice it is let under for is refused: the cash goes no further under than its card says it adds",
                !g.onTheOverdraft(invoice - q.gap() / 2, () -> place(g, order)) && Books.of(g).same(dear));
        Books before = Books.of(g);
        boolean placed = g.onTheOverdraft(invoice, () -> place(g, order));
        check("on the overdraft, the order is placed", placed);
        Books after = Books.of(g);
        cent("the cash is under by what the quote said it adds", after.cash(), -q.gap());
        cent("the city's debt is up by that, to the cent", after.debt() - before.debt(), q.gap());
        check("no paper was issued for it", Double.compare(after.principal(), before.principal()) == 0);
        check("once placed, nothing else goes under: another short order is refused",
                quietly(() -> g.buildStack(h, 1, false)) == Game.BuildResult.NEEDS_FUNDING);
        try {
            g.onTheOverdraft(invoice, () -> { throw new IllegalStateException("an order that throws"); });
        } catch (IllegalStateException expected) { }
        check("...and after an order that throws, nothing goes under either", quietly(() -> g.buildStack(h, 1, false)) == Game.BuildResult.NEEDS_FUNDING);
        double advanced = cb.getAdvancesToTreasury();
        month(g);
        check("the month's settle advances the overdraft: the central bank's advances are up", cb.getAdvancesToTreasury() > advanced);
        bit("the advances' month is charged as the quote priced it, interestOn() of what is owed",
                cb.advancesInterestDue(g.getDebtManager().getPolicyRate()), CentralBank.interestOn(cb.getAdvancesToTreasury(), g.getDebtManager().getPolicyRate()));
        check("the month after closes in the money audit", closes(g));

        Game over = town("gap-overdraft-past");
        BuildingsTemplate h2 = house(over);
        LinkedHashMap<BuildingsTemplate, Long> order2 = run(h2, ORDER);
        double invoice2 = over.buildRunInvoice(order2);
        shortOf(over, order2, .5);
        CentralBank cb2 = over.getCentralBank();
        // The room set to half of what the order adds: some room, not enough.
        double rev2 = cb2.ceilingAt(1);
        cb2.setAdvancesCeilingMonths((cb2.getAdvancesToTreasury() + over.overdraftDrawn(invoice2) / 2) / Math.max(1e-9, rev2));
        GapFunding.Quote short2 = GapFunding.overdraft(over, invoice2);
        check("fixture: the overdraft has room, but less than the order adds", short2.room() > 0 && short2.room() < short2.gap());
        check("past the room, the quote does not cover", !short2.covers());
        Books b2 = Books.of(over);
        check("past the room, nothing is placed", !over.onTheOverdraft(invoice2, () -> place(over, order2)));
        check("...and nothing moved", Books.of(over).same(b2));
        cb2.setAdvancesCeilingMonths(0);
        check("the ceiling at nothing: no room, and the order refused", over.overdraftRoom() == 0 && !GapFunding.overdraft(over, invoice2).covers()
                && !over.onTheOverdraft(invoice2, () -> place(over, order2)) && Books.of(over).same(b2));

        Game under = town("gap-overdraft-overdrawn");
        CentralBank cb3 = under.getCentralBank();
        under.setCashForTest(-cb3.headroom() / 4);
        cent("overdrawn, the room is what the headroom has left after the overdraft: discretionaryRoom()", under.overdraftRoom(), under.discretionaryRoom());
        cent("...and the room is the headroom less the overdraft", under.overdraftRoom(), cb3.headroom() - under.cashShortfall());
        cent("what an order adds overdrawn is its whole invoice", GapFunding.overdraft(under, 1000).gap(), 1000);

        // Advances outstanding: the treasury overdrawn at a month's settle, which the central bank advances; then cash again.
        Game owing = town("gap-overdraft-owing");
        CentralBank cb4 = owing.getCentralBank();
        owing.setCashForTest(-cb4.headroom() / 4);
        month(owing);
        owing.setCashForTest(Math.max(1, owing.getCash()));
        check("fixture: the central bank has advances outstanding, under its ceiling, and the treasury holds cash",
                cb4.getAdvancesToTreasury() > 0 && cb4.headroom() > 0 && !cb4.ceilingBound() && owing.getCash() > 0);
        cent("with advances outstanding, the room is the ceiling less them: the headroom", owing.overdraftRoom(), cb4.ceiling() - cb4.getAdvancesToTreasury());
        cent("...discretionaryRoom() past the cash", owing.overdraftRoom(), owing.discretionaryRoom() - owing.getCash());

        // Arrears owed while the central bank has room: the treasury broke past the ceiling, a bill left unpaid (CentralBankCheck's
        // fixture, section 9), then the ceiling raised, so there is headroom and the ceiling no longer binds, and cash again short.
        Game late = town("gap-overdraft-arrears");
        CentralBank cb5 = late.getCentralBank();
        late.setCashForTest(-(1.5 * cb5.ceiling()));
        month(late);
        late.setCashForTest(0);
        late.treasuryPays(TreasuryLine.CONSTRUCTION_SUBSIDY, 250 * PriceLevel.FACTOR);
        cb5.setAdvancesCeilingMonths(CentralBank.MAX_ADVANCES_CEILING);
        BuildingsTemplate h5 = house(late);
        LinkedHashMap<BuildingsTemplate, Long> order5 = run(h5, ORDER);
        double invoice5 = late.buildRunInvoice(order5);
        shortOf(late, order5, .5);
        check("fixture: arrears are owed, the central bank has headroom under a ceiling that no longer binds, and the order is short",
                late.hasArrears() && cb5.headroom() > late.overdraftDrawn(invoice5) && !cb5.ceilingBound() && late.buildFundingGap(order5) > 0);
        check("with arrears owed, the overdraft has no room, whatever the headroom", late.overdraftRoom() == 0);
        check("...its quote does not cover", !GapFunding.overdraft(late, invoice5).covers());
        Books b5 = Books.of(late);
        check("...and the order on it is refused, nothing moved", !late.onTheOverdraft(invoice5, () -> place(late, order5)) && Books.of(late).same(b5));
    }

    /* ----- 5. only what the cash covers ----- */

    static void cashCovers() {
        out.println("--- 5. only what the cash covers: the most the cash buys, placed whole, nothing borrowed ---");
        Game g = town("gap-cash");
        BuildingsTemplate h = house(g);
        LinkedHashMap<BuildingsTemplate, Long> order = run(h, ORDER);
        shortOf(g, order, .5);
        LinkedHashMap<BuildingsTemplate, Long> covered = g.buildRunCovered(order);
        long n = covered.getOrDefault(h, 0L);
        double cash = g.getCash();
        check("fixture: the cash covers some of the order and not all (" + n + " of " + ORDER + ")", n > 0 && n < ORDER);
        check("what it covers is within the cash", g.buildRunInvoice(covered) <= cash);
        check("one more is past it", g.buildRunInvoice(run(h, n + 1)) > cash);
        Books before = Books.of(g);
        double coveredInvoice = g.buildRunInvoice(covered);
        check("placed whole", place(g, covered));
        cent("the cash is what it was less what was covered", g.getCash(), cash - coveredInvoice);
        check("nothing borrowed: the paper and the overdraft as they were", Double.compare(g.getDebtManager().getAllPrincipal(), before.principal()) == 0
                && g.getCash() >= 0 && Double.compare(g.getCityDebt(), before.debt()) == 0);
        month(g);
        check("the month after closes in the money audit", closes(g));

        Game two = town("gap-cash-two");
        BuildingsTemplate a = house(two), b = TreasuryCheck.template(two, "Studio Apartments");
        LinkedHashMap<BuildingsTemplate, Long> both = new LinkedHashMap<>();
        both.put(a, 2L);
        both.put(b, ORDER);
        double first = two.buildRunInvoice(run(a, 2));
        two.setCashForTest(first + (two.buildRunInvoice(both) - first) / 2);
        LinkedHashMap<BuildingsTemplate, Long> cut = two.buildRunCovered(both);
        check("two orders: the first whole, the second cut", cut.getOrDefault(a, 0L) == 2 && cut.getOrDefault(b, 0L) > 0 && cut.get(b) < ORDER);
        LinkedHashMap<BuildingsTemplate, Long> oneMore = new LinkedHashMap<>(cut);
        oneMore.put(b, cut.get(b) + 1);
        check("...within the cash, and one more of the second past it", two.buildRunInvoice(cut) <= two.getCash() && two.buildRunInvoice(oneMore) > two.getCash());
        two.setCashForTest(-1);
        check("an overdrawn treasury covers nothing", two.buildRunCovered(both).isEmpty());

        Game land = town("gap-land");
        List<Integer> plots = land.nextLandParcels(5);
        check("fixture: plots are on offer", plots.size() >= 3);
        double firstTwo = land.landPriceLocal(plots.subList(0, 2));
        land.setCashForTest(firstTwo + land.landPriceLocal(plots.subList(2, 3)) / 2);
        List<Integer> some = land.landCovered(plots);
        check("the land office: the cash covers the first two plots, and the third is past it", some.equals(plots.subList(0, 2)));
        double before2 = land.getDebtManager().getAllPrincipal(), debt2 = land.getCityDebt();
        check("bought whole", quietly(() -> land.buyLandParcels(some)) == some.size());
        check("nothing borrowed", land.getCash() >= 0 && land.getDebtManager().getAllPrincipal() == before2 && land.getCityDebt() == debt2);

        Game onLand = town("gap-land-overdraft");
        List<Integer> five = onLand.nextLandParcels(5);
        double price = onLand.landPriceLocal(five);
        onLand.setCashForTest(price / 2);
        GapFunding.Quote lq = GapFunding.overdraft(onLand, price);
        check("fixture: the plots are short, and the overdraft's room holds them", onLand.landCashGap(five) > 0 && lq.covers());
        double debt = onLand.getCityDebt();
        check("on the overdraft, every plot is bought", onLand.onTheOverdraft(price, () -> quietly(() -> onLand.buyLandParcels(five))) == five.size());
        cent("the cash is under by what the quote said it adds", onLand.getCash(), -lq.gap());
        cent("the city's debt is up by that", onLand.getCityDebt() - debt, lq.gap());
        month(onLand);
        check("the month after closes in the money audit", closes(onLand));
    }

    /* ----- 6. more… ----- */

    static void more() {
        out.println("--- 6. \"more...\": the borrow screen's ask is the least that raises the gap ---");
        Game g = town("gap-more");
        double gap = shortOf(g, run(house(g), ORDER), .5);
        Borrowing.Ask ask = GapFunding.moreAsk(g, gap, Game.BUILD_BOND_YEARS, Auction.Cap.DEFAULT);
        check("a bond at home, at the term asked", "Term".equals(ask.kind()) && ask.money() == null && ask.term() == Game.BUILD_BOND_YEARS);
        DebtQuote q = Borrowing.quote(g, ask);
        check("its sale raises the gap", q != null && q.cashReceived() >= gap);
        DebtQuote less = Borrowing.quote(g, ask.with(ask.amount() - Borrowing.lot(g, ask)));
        check("a lot less does not", less == null || less.cashReceived() < gap);
    }
}
