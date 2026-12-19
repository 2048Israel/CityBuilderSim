package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The model behind the borrow screen (Borrowing): what it offers, what it quotes, what it says the quote does to the city, and the one
 * door that books it.
 *
 * WHY (UX15, 2026-11-30). Two screens ask the same question - the page and the ticket - and the player presses Borrow on what they read,
 * so every figure either shows has to be the model's: the quote Game strikes for the same terms, and the city's debt, its ratio to GDP, its
 * rate and its rating as the books have them the moment after the paper is issued, to the cent. And a quote read before a month turned must
 * not book another sale after it.
 *
 * What this has to prove (one trading town, its households' savings and its bank's room handed so its auctions fill):
 *
 *   1. Every option of the old page is on offer - each kind at home at each of its terms, callable where it may be, each of the eight moneys'
 *      bills and bonds abroad, at the three highest yields - and its quote is Game's own for the same terms, figure for figure; a quote is a
 *      look: struck twice it is the same to the bit, and the city's cash, paper and month are where they were.
 *   2. Every one of them can be issued, and the issue books what the quote said to the cent: the cash, the face, the coupon the books pay a
 *      month, the cost over its life; and the city's debt, its ratio to GDP, its rate and its rating are the effect's.
 *   3. The same for an overdrawn treasury (a sale under and over the overdraft, at home and abroad, held and spent), for a city whose central
 *      bank holds its paper, and for one that owes its central bank advances.
 *   4. A quote does not go stale: pressed after a month has turned it books nothing and today's is handed back, which then books; the same
 *      when another sale moved the city under it; and nothing is asked, or the window is shut, nothing is booked.
 *   5. The presets are the getters' figures in the ask's money, nothing is offered at nothing, and "cover the gap" raises the gap.
 *   6. What is not on offer says why: the home kinds abroad, the call on paper that cannot carry one, the window shut, a money with no rate;
 *      and the ask is fitted to what the market has.
 *   7. Debt to GDP is the debt over a year's output, a young city's scaled to a year, and the rate and the rating at today's debt are today's.
 *   8. The months after close in the money audit, to its tolerance, with everything above on the books.
 *   9. A month with a rollover publishes its closing market. Reading it in either order leaves it as posted, and a sale publishes its proceeds.
 */
public final class BorrowCheck {

    static int fails = 0;
    static int asserted = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** The model's unit is a thousand, so a cent is a hundred-thousandth of it. */
    static final double CENT = 1e-5;

    /** The month's exports (thousands) the window abroad is judged on here: the town sells nothing abroad and the window would shut. */
    static final double EXPORTS = 500_000;

    /** What the households could put into paper and the bank has room for, handed so a sale fills: many times everything sold here. */
    static final double SPARE = 5_000_000;

    /** The highest yield named where one is: far over any fair here. */
    static final double NAMED_YIELD = .60;

    /** How many times a plain ask the large one is: enough to move the town's rating. */
    static final int BIG = 2_000;

    /** How far over the dial the bank's money is made to cost where the floor is read, a fraction a year. */
    static final double DEAR_FUNDS = .05;

    static void check(String label, boolean ok) {
        asserted++;
        if (!ok) fails++;
        out.printf("  %-118s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** Equal to the cent, the figures printed where they are not. */
    static void cent(String label, double actual, double expected) {
        asserted++;
        boolean ok = Math.abs(actual - expected) <= Math.max(CENT, 1e-12 * Math.abs(expected));
        if (!ok) fails++;
        out.printf("  %-118s %s%n", label, ok ? "OK" : String.format("FAIL  %,.9f, expected %,.9f", actual, expected));
    }

    /** Equal to the last bit. */
    static void bit(String label, double actual, double expected) {
        asserted++;
        boolean ok = Double.compare(actual, expected) == 0;
        if (!ok) fails++;
        out.printf("  %-118s %s%n", label, ok ? "OK" : String.format("FAIL  %.17g, expected %.17g", actual, expected));
    }

    static void quietly(Runnable work) {
        PrintStream shown = System.out;
        System.setOut(quiet);
        try { work.run(); } finally { System.setOut(shown); }
    }

    /** The window abroad open, as a city that exports has it. */
    static void open(Game g) {
        g.getDebtManager().setTrade(EXPORTS, 6);
    }

    /** The bidders handed what fills a sale, between months: the households' spare and the bank's room. */
    static void rich(Game g) {
        FloatLinkCheck.liftSpare(g.getHouseholdBalance(), SPARE);
        FloatLinkCheck.handBankRoom(g, SPARE);
    }

    static void press(Game g) {
        open(g);
        quietly(g::toggleNextMonth);
        open(g);
    }

    static boolean closes(Game g) {
        MoneyAudit.Result audit = g.getLastMoneyAudit();
        return Math.abs(audit.residual) < MoneyAudit.tolerance(audit.moved());
    }

    /** A trading town three months old with the world's moneys on, the rollover off so nothing but the player borrows. */
    static Game town(String label) {
        Game g = DebtMoneysCheck.town(label, false);
        g.setRolloverMode(Rollover.Mode.MANUAL);
        open(g);
        rich(g);
        return g;
    }

    /** An ask at home: the smallest issue, many times over, so a sale of any kind raises money past its fee. */
    static Borrowing.Ask home(Game g, String kind, int term, Auction.Cap cap, boolean callable) {
        Borrowing.Ask none = new Borrowing.Ask(kind, null, term, 0, cap, callable, false);
        return none.with(4 * Borrowing.minimum(g, none));
    }

    static Borrowing.Ask abroad(Game g, String kind, String money, int term, boolean hold) {
        Borrowing.Ask none = new Borrowing.Ask(kind, money, term, 0, Auction.Cap.DEFAULT, false, hold);
        return none.with(4 * Borrowing.minimum(g, none));
    }

    /** Game's own quote for these terms, asked for through its own doors. */
    static DebtQuote games(Game g, Borrowing.Ask a) {
        double lot = BondMarket.issueLot(g, a.kind(), a.money());
        if (a.money() != null) return g.quoteForeign(a.kind(), a.money(), a.amount(), a.term(), lot);
        return switch (a.kind()) {
            case "Note" -> g.quoteTBill(a.amount(), a.term(), lot, a.cap());
            case "Serial" -> g.quoteMediumBond(a.amount(), a.term(), lot, a.cap());
            case "Term" -> g.quoteLongBond(a.amount(), a.term(), lot, a.cap(), a.callable());
            case "Float" -> g.quoteFloatingNote(a.amount(), a.term(), lot, a.cap());
            default -> g.quoteLinkedBond(a.amount(), a.term(), lot, a.cap());
        };
    }

    /** Every option the old page offered, at one cap: five kinds at home at each term, the bonds that may be called called too. */
    static List<Borrowing.Ask> atHome(Game g, Auction.Cap cap) {
        List<Borrowing.Ask> all = new ArrayList<>();
        for (String kind : Borrowing.KINDS) {
            for (int t : Borrowing.terms(kind)) {
                all.add(home(g, kind, t, cap, false));
                if ("Term".equals(kind) && CallTree.canBeCallable(t)) all.add(home(g, kind, t, cap, true));
            }
        }
        return all;
    }

    /** ...and abroad: the bills and the bonds in each of the eight moneys, at each term. */
    static List<Borrowing.Ask> overseas(Game g, boolean hold) {
        List<Borrowing.Ask> all = new ArrayList<>();
        for (String code : WorldMoneys.EIGHT) {
            for (String kind : List.of("Note", "Term")) for (int t : Borrowing.terms(kind)) all.add(abroad(g, kind, code, t, hold));
        }
        return all;
    }

    static String name(Borrowing.Ask a) {
        return a.kind() + " " + a.term() + (a.callable() ? " callable" : "") + (a.money() == null ? " at home" : " in " + a.money())
                + (a.hold() ? ", held" : "");
    }

    /** What an issue did, read off the books either side of it. */
    record Moved(double cash, double face, double coupon, double debt) { }

    /** One sale through the one door, every figure the screens show held to the books after it. Returns what went wrong, null for nothing. */
    static String sale(Game g, Borrowing.Ask a) {
        DebtManager ledger = g.getDebtManager();
        DebtQuote q = Borrowing.quote(g, a);
        if (!Borrowing.sells(q)) return "it sells nothing (" + (q == null ? "no quote" : q.summary()) + ")";
        Borrowing.Effect e = Borrowing.effect(g, a, q);
        double cash = g.getCash(), principal = ledger.getAllPrincipal(), coupon = ledger.getMonthlyCoupon();
        Set<Debt> had = new HashSet<>(ledger.getDebt());
        int pieces = had.size();
        double per = a.abroad() ? ledger.rateOf(a.money()) : 1, perCash = a.abroad() ? g.localPer(a.money()) : 1;
        if (Math.abs(e.cashBefore() - cash) > CENT) return "the effect's cash before is not the cash";
        Borrowing.Booked b = booked(g, a, q);
        if (!b.issued()) return "it was not issued: " + b.words();
        StringBuilder wrong = new StringBuilder();
        Consumer<String> bad = s -> wrong.append(wrong.isEmpty() ? "" : "; ").append(s);
        is(bad, "principal", ledger.getAllPrincipal() - principal, q.faceValue() * per);
        is(bad, "cash", g.getCash(), e.cashAfter());
        if (!a.hold()) is(bad, "cash raised", g.getCash() - cash, q.cashReceived() * perCash);
        is(bad, "coupon a month", ledger.getMonthlyCoupon() - coupon, q.monthlyInterest() * per);
        double owed = 0;
        for (double flow : q.schedule(1)) owed += flow;
        is(bad, "cost over its life", q.totalCost(), owed - q.cashReceived());
        is(bad, "debt", g.getCityDebt(), e.debtAfter());
        is(bad, "debt as the market prices it", ledger.getPricedDebt(), e.debtAfter());
        if (Math.abs(g.getDebtToGdp() - e.ratioAfter()) > 1e-12 * Math.max(1, e.ratioAfter())) bad.accept("ratio " + g.getDebtToGdp() + " against " + e.ratioAfter());
        if (Math.abs(g.getInterestRate() - e.rateAfter()) > 1e-12) bad.accept("rate " + g.getInterestRate() + " against " + e.rateAfter());
        if (!g.getCreditRating().equals(e.ratingAfter())) bad.accept("rating " + g.getCreditRating() + " against " + e.ratingAfter());
        if (!Borrowing.same(b.quote(), q)) bad.accept("the quote booked is not the quote shown");
        if (a.abroad()) {
            boolean one = false;
            for (Debt d : ledger.getDebt()) if (!had.contains(d)) one = a.money().equals(d.getMoney()) && d.isForeign();
            if (!one || ledger.getDebt().size() != pieces + 1) bad.accept("no piece in " + a.money() + " is on the books");
        }
        return wrong.isEmpty() ? null : wrong.toString();
    }

    static void is(Consumer<String> bad, String what, double actual, double expected) {
        if (Math.abs(actual - expected) > Math.max(CENT, 1e-11 * Math.abs(expected))) bad.accept(String.format("%s %,.6f, expected %,.6f", what, actual, expected));
    }

    static Borrowing.Booked booked(Game g, Borrowing.Ask a, DebtQuote q) {
        Borrowing.Booked[] b = new Borrowing.Booked[1];
        quietly(() -> b[0] = Borrowing.issue(g, a, q));
        return b[0];
    }

    /** What a point of rate is worth of a par bond's price at this rate over these years: the annuity, year by year. */
    static double par(double rate, double years) {
        double sum = 0;
        int whole = (int) Math.floor(years);
        for (int y = 1; y <= whole; y++) sum += Math.pow(1 + rate, -y);
        // The part of a year over, as the closed form has it.
        double part = years - whole;
        return part < 1e-9 ? sum : (1 - Math.pow(1 + rate, -years)) / rate;
    }

    /** Today's quote against the one shown, worked out here: the same paper and no figure worse for the city by more than the tolerance of rate. */
    static boolean stands(Borrowing.Ask a, DebtQuote now, DebtQuote shown) {
        double tol = Borrowing.PRESS_TOLERANCE, price = tol * par(shown.marketRate(), a.months() / 12.0);
        return Borrowing.raises(now) && now.instrument().equals(shown.instrument()) && now.duration() == shown.duration() && now.callable() == shown.callable()
                && now.marketRate() - shown.marketRate() <= tol && 1 - now.cashReceived() / shown.cashReceived() <= price
                && now.faceValue() / shown.faceValue() - 1 <= price && now.monthlyInterest() - shown.monthlyInterest() <= tol * shown.faceValue() / 12;
    }

    /** Today's quote as it would have been shown with its rate, its cash and face scaled, and its month moved. */
    static DebtQuote shown(DebtQuote q, double rate, double cash, double face, double month) {
        return new DebtQuote(q.instrument(), q.duration(), q.requested(), rate, q.rateBefore(), q.faceValue() * face, q.cashReceived() * cash, q.monthlyInterest() + month, q.totalCost(),
                q.auction(), q.coupon(), q.callable(), q.firstCallMonth());
    }

    /** A press on a quote shown, made from today's: today's is booked, or nothing moves. */
    static void pressed(Game g, Borrowing.Ask a, String label, boolean books, java.util.function.UnaryOperator<DebtQuote> shown) {
        rich(g);
        DebtQuote now = Borrowing.quote(g, a);
        double cash = g.getCash(), debt = g.getCityDebt();
        Borrowing.Booked b = booked(g, a, shown.apply(now));
        boolean none = !b.issued() && b.stale() && g.getCash() == cash && g.getCityDebt() == debt && Borrowing.STALE.equals(b.words());
        check(label, books ? b.issued() && b.stale() && Borrowing.same(b.quote(), now) : none);
    }

    /** Every one of these sold, the ones that went wrong named. */
    static void allSell(String label, Game g, List<Borrowing.Ask> asks) {
        int wrong = 0;
        for (Borrowing.Ask a : asks) {
            rich(g);
            String said = sale(g, a);
            if (said != null && wrong++ < 5) out.println("    " + name(a) + ": " + said);
        }
        check(label + " (" + asks.size() + " sales)", !asks.isEmpty() && wrong == 0);
    }

    public static void main(String[] args) {
        out = System.out;
        quiet = new PrintStream(OutputStream.nullOutputStream());
        DebtMoneysCheck.quiet = quiet;

        Game g = town("borrow-town");
        DebtManager ledger = g.getDebtManager();

        /* ============ 1. every option's quote ============ */
        out.println("--- every option is on offer, and its quote is Game's own for the same terms ---");
        check("fixture: the world's moneys are on and the window abroad is open", g.getWorldMoneys() != null && Borrowing.abroad(g).offered());
        List<Borrowing.Ask> all = new ArrayList<>();
        Auction.Cap named = new Auction.Cap(Auction.Mode.YIELD, NAMED_YIELD), fill = new Auction.Cap(Auction.Mode.FILL, Double.NaN);
        for (Auction.Cap cap : List.of(Auction.Cap.DEFAULT, named, fill)) all.addAll(atHome(g, cap));
        int homeAsks = all.size();
        all.addAll(overseas(g, false));
        check("the old page's options: 20 terms of five kinds at home and 4 of them callable, at three caps; 8 moneys' 10 terms abroad",
                homeAsks == 3 * 24 && all.size() - homeAsks == 8 * 10);
        double cash = g.getCash(), owed = ledger.getAllPrincipal();
        int month = g.getMonth(), papers = ledger.getDebt().size();
        int sells = 0, same = 0, twice = 0, offered = 0;
        for (Borrowing.Ask a : all) {
            DebtQuote mine = Borrowing.quote(g, a), theirs = games(g, a);
            if (Borrowing.sells(mine)) sells++;
            if (Borrowing.same(mine, theirs) && Double.compare(mine.rateBefore(), theirs.rateBefore()) == 0
                    && Double.compare(mine.requested(), theirs.requested()) == 0
                    && java.util.Arrays.equals(mine.schedule(1), theirs.schedule(1))) same++;
            if (Borrowing.same(mine, Borrowing.quote(g, a))) twice++;
            if (Borrowing.fitted(g, a).equals(a)
                    && Borrowing.kinds(a).stream().anyMatch(c -> c.key().equals(a.kind()) && c.offered())
                    && Borrowing.terms(g, a, mine).stream().anyMatch(t -> t.term() == a.term())
                    && (!a.callable() || Borrowing.callable(a).offered())
                    && (a.money() == null || Borrowing.moneys(g, a).stream().anyMatch(m -> m.code().equals(a.money()) && m.offered()))) offered++;
        }
        check("each is on offer as it is asked: its kind, its term, its call, its money", offered == all.size());
        check("each quote sells something", sells == all.size());
        check("each quote is Game's for the same terms, figure for figure, its schedule too", same == all.size());
        check("each quote struck twice is the same to the bit", twice == all.size());
        check("quoting them all moved nothing: the cash, the paper, the month", g.getCash() == cash && ledger.getAllPrincipal() == owed
                && ledger.getDebt().size() == papers && g.getMonth() == month);

        boolean fairs = true, margins = true, reals = true, worlds = true;
        for (Borrowing.Ask a : all) {
            if (a.cap() != Auction.Cap.DEFAULT) continue;
            DebtQuote q = Borrowing.quote(g, a);
            for (Borrowing.TermChoice t : Borrowing.terms(g, a, q)) {
                boolean own = t.term() == a.term() && q.auction() != null;
                if (a.abroad()) worlds &= t.fair() == g.quoteForeign(a.kind(), a.money(), a.amount(), t.term(), Borrowing.lot(g, a)).marketRate();
                else if (Borrowing.margin(a)) margins &= t.fair() == (own ? q.auction().ask().fairCoupon() : ledger.fairMargin(t.months(), a.amount()));
                else if (Borrowing.real(a)) reals &= t.fair() == (own ? q.auction().ask().fairCoupon() : ledger.fairRealCoupon(t.months(), a.amount()))
                        && t.inflation() == ledger.breakevenInflation(t.months(), own ? q.auction().ask().face() : a.amount());
                else fairs &= t.fair() == (own && !a.called() ? q.auction().ask().fair()
                        : ledger.fairYield(Borrowing.auctionKind(a.kind()), t.months(), a.amount()));
            }
        }
        check("each term's figure is the ledger's fair yield for the amount, the chosen one the sale's own", fairs);
        check("...a floater's the margin, a linker's the real coupon and the inflation it prices, abroad the quote for that term", margins && reals && worlds);
        boolean lent = true, curves = true;
        for (Borrowing.Ask a : all) {
            if (a.cap() != Auction.Cap.DEFAULT) continue;
            for (Borrowing.MoneyChoice m : Borrowing.moneys(g, a)) {
                Borrowing.Ask there = Borrowing.fitted(g, new Borrowing.Ask(a.kind(), m.code(), a.term(), 0, a.cap(), false, false));
                double amount = m.code().equals(a.money()) ? a.amount() : Borrowing.carried(g, a, m.code());
                lent &= m.rate() == g.quoteForeign(there.kind(), m.code(), amount, there.term(), Borrowing.lot(g, there)).marketRate();
            }
            for (Borrowing.MoneyChoice m : Borrowing.moneys(g, a.with(0))) {
                curves &= m.rate() == ledger.foreignCurveRate(m.code(), Borrowing.fitted(g, new Borrowing.Ask(a.kind(), m.code(), a.term(), 0, a.cap(), false, false)).months());
            }
        }
        check("each money's figure is what the world lends this ask at in it, carried over, and with nothing asked its curve", lent && curves);
        Borrowing.Ask none0 = all.get(all.size() - 1).with(0);
        boolean plain = none0.abroad();
        for (Borrowing.TermChoice t : Borrowing.terms(g, none0, null)) plain &= t.fair() == ledger.foreignCurveRate(none0.money(), t.months());
        check("...and so are the terms abroad", plain);

        /* ============ 2. every option issued ============ */
        out.println("--- every option can be issued, and books what its quote said ---");
        allSell("at home, every kind and term, callable and not: the cash, the face, the coupon, the cost, the debt, the ratio, the rate, the rating",
                g, atHome(g, Auction.Cap.DEFAULT));
        allSell("...again, the bonds reopening the lines just sold, with no highest yield", g, atHome(g, fill));
        allSell("abroad, every money's bills and bonds, the money spent", g, overseas(g, false));
        allSell("abroad, every money's bills and bonds, held as reserves", g, overseas(g, true));
        rich(g);
        Borrowing.Ask big = home(g, "Term", 10, fill, false);
        big = big.with(big.amount() * BIG);
        DebtQuote bigQuote = Borrowing.quote(g, big);
        Borrowing.Effect bigEffect = Borrowing.effect(g, big, bigQuote);
        check("fixture: a sale " + BIG + " times as large moves the rating (" + bigEffect.ratingBefore() + " to " + bigEffect.ratingAfter() + ") and the rate",
                !bigEffect.ratingBefore().equals(bigEffect.ratingAfter()) && bigEffect.rateAfter() > bigEffect.rateBefore() && bigEffect.ratioAfter() > bigEffect.ratioBefore());
        String bigSaid = sale(g, big);
        check("...and its books are the effect's" + (bigSaid == null ? "" : " - " + bigSaid), bigSaid == null);
        press(g);
        check("the month after closes in the money audit", closes(g));

        /* ============ 3. the treasury overdrawn, the central bank on the books ============ */
        out.println("--- an overdrawn treasury, a central bank that holds paper, advances ---");
        Game poor = town("borrow-poor");
        double least = Borrowing.minimum(poor, new Borrowing.Ask("Term", null, 10, 0, Auction.Cap.DEFAULT, false, false));
        poor.setCashForTest(-100 * least);
        poor.priceTheDebtMarket();
        poor.getDebtManager().updateInterest();
        check("fixture: the treasury is overdrawn, and the debt counts it", poor.cashShortfall() > 0
                && Math.abs(poor.getCityDebt() - poor.getDebtManager().getAllPrincipal() - poor.cashShortfall() - poor.getCentralBank().getAdvancesToTreasury()) < CENT);
        for (Borrowing.Ask a : List.of(home(poor, "Term", 10, Auction.Cap.DEFAULT, false), home(poor, "Note", 3, fill, false),
                home(poor, "Linked", 30, fill, false), abroad(poor, "Term", "EUR", 10, false), abroad(poor, "Note", "JPY", 12, true))) {
            rich(poor);
            String said = sale(poor, a);
            check("a sale under the overdraft leaves what its cash does not clear: " + name(a) + (said == null ? "" : " - " + said),
                    said == null && poor.cashShortfall() > 0);
        }
        for (Borrowing.Ask a : List.of(home(poor, "Serial", 10, fill, false), abroad(poor, "Term", "USD", 5, true))) {
            poor.setCashForTest(-least);
            poor.priceTheDebtMarket();
            poor.getDebtManager().updateInterest();
            rich(poor);
            double debt = poor.getCityDebt();
            DebtQuote q = Borrowing.quote(poor, a);
            String said = sale(poor, a);
            check("a sale over the overdraft clears it: " + name(a) + (said == null ? "" : " - " + said), said == null && poor.cashShortfall() == 0
                    && Math.abs(poor.getCityDebt() - debt - q.faceValue() * (a.abroad() ? poor.getDebtManager().rateOf(a.money()) : 1) + least) < CENT);
        }
        double wealthy = Founding.WEALTHY_CASH;
        poor.setCashForTest(wealthy);
        poor.getCentralBank().advanceToTreasury(3 * least);
        poor.priceTheDebtMarket();
        poor.getDebtManager().updateInterest();
        for (Borrowing.Ask a : List.of(home(poor, "Term", 30, fill, true), home(poor, "Float", 5, fill, false), abroad(poor, "Note", "GBP", 6, false))) {
            rich(poor);
            String said = sale(poor, a);
            check("owing the central bank, the advances are still owed the moment after: " + name(a) + (said == null ? "" : " - " + said),
                    said == null && poor.getCentralBank().getAdvancesToTreasury() > 0);
        }

        Game held = town("borrow-held");
        for (String kind : Borrowing.KINDS) {
            rich(held);
            booked(held, home(held, kind, Borrowing.terms(kind)[1], fill, false), Borrowing.quote(held, home(held, kind, Borrowing.terms(kind)[1], fill, false)));
        }
        held.getCentralBank().setTargetShare(.5);
        for (int i = 0; i < 4; i++) press(held);
        open(held);
        double share = held.getDebtManager().centralBankShareOfPaper();
        check(String.format("fixture: the central bank holds some of the city's paper (%.0f%%)", share * 100), share > .01);
        // The bank's money dear, so the floor is its cost and not the dial, and the central bank's share of the paper is what takes it down.
        held.getDebtManager().setCostOfFunds(held.getDebtManager().getPolicyRate() + DEAR_FUNDS);
        held.getDebtManager().updateInterest();
        check("fixture: the floor is over the dial, so the central bank's share is in it", held.getDebtManager().floorRate() > held.getDebtManager().getPolicyRate()
                && held.getDebtManager().floorOwing(100_000) > held.getDebtManager().floorRate());
        for (Borrowing.Ask a : List.of(home(held, "Term", 20, fill, false), home(held, "Note", 12, fill, false), home(held, "Serial", 30, fill, false),
                abroad(held, "Term", "CHF", 10, false))) {
            rich(held);
            double before = held.getDebtManager().centralBankShareOfPaper();
            String said = sale(held, a);
            check("its share of the paper falls by what is sold at home, and the rate and the rating read it: " + name(a) + (said == null ? "" : " - " + said),
                    said == null && (a.abroad() ? held.getDebtManager().centralBankShareOfPaper() == before : held.getDebtManager().centralBankShareOfPaper() < before));
        }
        press(held);
        check("the month after closes in the money audit", closes(held));

        /* ============ 4. the quote under a month that turns ============ */
        out.println("--- a quote does not go stale ---");
        Game t = town("borrow-stale");
        for (Borrowing.Ask first : List.of(home(t, "Term", 10, Auction.Cap.DEFAULT, false), home(t, "Note", 6, fill, false),
                home(t, "Linked", 10, fill, false), abroad(t, "Term", "EUR", 10, false), abroad(t, "Note", "USD", 12, true))) {
            rich(t);
            DebtQuote old = Borrowing.quote(t, first);
            press(t);
            rich(t);
            DebtQuote fresh = Borrowing.quote(t, first);
            check("fixture: the month moved the quote: " + name(first), Borrowing.sells(old) && !Borrowing.same(old, fresh));
            // A press a month turned under: today's if no figure is worse by more than the tolerance, as this file works it out.
            double before = t.getCash(), debt = t.getCityDebt();
            int pieces = t.getDebtManager().getDebt().size();
            boolean stands = stands(first, fresh, old);
            Borrowing.Booked b = booked(t, first, old);
            if (stands) {
                check("...pressed after it, today's is no worse within the tolerance and is what is booked, to the cent", b.issued() && b.stale() && Borrowing.same(b.quote(), fresh)
                        && (first.abroad() || Math.abs(t.getCash() - before - fresh.cashReceived()) < CENT));
            } else {
                check("...pressed after it, the old quote books nothing: the cash, the debt and the pieces are where they were",
                        !b.issued() && b.stale() && t.getCash() == before && t.getCityDebt() == debt && t.getDebtManager().getDebt().size() == pieces);
                check("...and today's is handed back, which is a fresh one", Borrowing.same(b.quote(), fresh) && Borrowing.STALE.equals(b.words()));
                String said = sale(t, first);
                check("...and pressing that books it" + (said == null ? "" : " - " + said), said == null);
            }
            // Each figure the player read, at the tolerance's two sides: what was shown set that far from today's.
            double tol = Borrowing.PRESS_TOLERANCE, years = first.months() / 12.0;
            for (double side : new double[] {.98, 1.02}) {
                boolean books = side < 1;
                String how = books ? ", shown just inside the tolerance, is booked: " : ", shown just past it, is not: ";
                pressed(t, first, "the rate" + how + name(first), books, q -> shown(q, q.marketRate() - side * tol, 1, 1, 0));
                pressed(t, first, "the cash" + how + name(first), books, q -> shown(q, q.marketRate(), 1 / (1 - side * tol * par(q.marketRate(), years)), 1, 0));
                pressed(t, first, "the face" + how + name(first), books, q -> shown(q, q.marketRate(), 1, 1 / (1 + side * tol * par(q.marketRate(), years)), 0));
                pressed(t, first, "the month's cost" + how + name(first), books, q -> shown(q, q.marketRate(), 1, 1, -side * tol * q.faceValue() / 12));
            }
            pressed(t, first, "a quote better in every figure is booked: " + name(first), true, q -> shown(q, q.marketRate() + 10 * tol, .5, 2, q.faceValue()));
            pressed(t, first, "another paper's quote is not: " + name(first), false, q -> new DebtQuote("Term".equals(q.instrument()) ? "Serial" : "Term", q.duration(), q.requested(),
                    q.marketRate(), q.rateBefore(), q.faceValue(), q.cashReceived(), q.monthlyInterest(), q.totalCost(), q.auction(), q.coupon(), q.callable(), q.firstCallMonth()));
            pressed(t, first, "nor another term's: " + name(first), false, q -> new DebtQuote(q.instrument(), q.duration() + 1, q.requested(),
                    q.marketRate(), q.rateBefore(), q.faceValue(), q.cashReceived(), q.monthlyInterest(), q.totalCost(), q.auction(), q.coupon(), q.callable(), q.firstCallMonth()));
            pressed(t, first, "nor one that could be called where this cannot: " + name(first), false, q -> new DebtQuote(q.instrument(), q.duration(), q.requested(),
                    q.marketRate(), q.rateBefore(), q.faceValue(), q.cashReceived(), q.monthlyInterest(), q.totalCost(), q.auction(), q.coupon(), !q.callable(), q.firstCallMonth()));
        }
        rich(t);
        Borrowing.Ask one = home(t, "Term", 20, fill, false), other = home(t, "Serial", 10, fill, false);
        DebtQuote seen = Borrowing.quote(t, one);
        check("fixture: another sale is made under the quote", booked(t, other, Borrowing.quote(t, other)).issued());
        Borrowing.Booked moved = booked(t, one, seen);
        check("a sale that moved the city's price under the quote is the same: past the tolerance it stops it, within it today's is booked", moved.stale() && moved.issued() == stands(one, moved.quote(), seen));
        check("nothing asked, no quote and nothing booked", Borrowing.quote(t, one.with(0)) == null && !booked(t, one.with(0), null).issued());
        Borrowing.Ask away = abroad(t, "Term", "USD", 10, false);
        DebtQuote awayQuote = Borrowing.quote(t, away);
        t.getDebtManager().setTrade(0, 0);
        Borrowing.Booked shut = booked(t, away, awayQuote);
        check("the window shut under it, nothing is booked and the reason is said", !Borrowing.abroad(t).offered() && !shut.issued()
                && shut.words().contains(t.getDebtManager().foreignWindowReason()));
        open(t);

        /* ============ 5. the presets ============ */
        out.println("--- the presets are the getters' figures ---");
        Game p = town("borrow-presets");
        Borrowing.Ask none = new Borrowing.Ask("Term", null, 10, 0, Auction.Cap.DEFAULT, false, false);
        booked(p, home(p, "Note", 6, fill, false), Borrowing.quote(p, home(p, "Note", 6, fill, false)));
        presets(p, none);
        bit("the gap is nothing while the treasury is in hand, and says so", preset(p, none, "gap").amount(), 0);
        check("...a preset at nothing is not offered and says why", !preset(p, none, "gap").offered() && preset(p, none, "gap").none() != null);
        Borrowing.Ask euros = new Borrowing.Ask("Term", "EUR", 10, 0, Auction.Cap.DEFAULT, false, false);
        presets(p, euros);
        check("abroad, what falls due is what falls due abroad: nothing yet", !preset(p, euros, "due").offered());
        Borrowing.Ask euro = abroad(p, "Note", "EUR", 6, false);
        booked(p, euro, Borrowing.quote(p, euro));
        presets(p, euros);
        check("...and a euro bill due within the year is its face in euros", Math.abs(preset(p, euros, "due").amount() - ledgerFace(p, "EUR")) < 1e-6);
        double gap = 30 * Borrowing.minimum(p, none);
        p.setCashForTest(-gap);
        p.priceTheDebtMarket();
        presets(p, none);
        bit("overdrawn, the gap is the overdraft", preset(p, none, "gap").amount(), gap);
        for (String kind : Borrowing.KINDS) {
            p.setCashForTest(-gap);
            p.priceTheDebtMarket();
            rich(p);
            Borrowing.Ask base = new Borrowing.Ask(kind, null, Borrowing.terms(kind)[0], 0, fill, false, false);
            double ask = Borrowing.asking(p, base, preset(p, base, "gap"));
            DebtQuote q = Borrowing.quote(p, base.with(ask));
            double lot = Borrowing.lot(p, base);
            check(String.format("cover the gap covers it, within a few lots: %s raises %,.2f of %,.2f", kind, q.cashReceived(), gap),
                    q.cashReceived() >= gap - CENT && q.cashReceived() < gap + gap * .02 + 3 * lot);
        }
        Borrowing.Ask euroGap = new Borrowing.Ask("Term", "EUR", 10, 0, Auction.Cap.DEFAULT, false, false);
        double inEuros = Borrowing.asking(p, euroGap, preset(p, euroGap, "gap"));
        check("...in euros too, at the month's rate", Borrowing.quote(p, euroGap.with(inEuros)).cashReceived() * p.localPer("EUR") >= gap - CENT);
        for (Borrowing.Preset x : Borrowing.presets(p, none)) if (!x.key().equals("gap")) bit("the ask of \"" + x.name() + "\" is its figure", Borrowing.asking(p, none, x), x.amount());

        /* ============ 6. what is not on offer ============ */
        out.println("--- what is not on offer says why ---");
        boolean why = true;
        for (Borrowing.Choice c : Borrowing.kinds(euros)) why &= c.offered() ? !Borrowing.homeOnly(c.key()) && c.why() == null : Borrowing.homeOnly(c.key()) && c.why() != null;
        check("abroad the amortizing bond, the floater and the linker are there, not on offer, with why", why && Borrowing.kinds(euros).size() == Borrowing.KINDS.size());
        check("...and the model sells none: the ask becomes a ten-year bond in that money",
                Borrowing.fitted(p, new Borrowing.Ask("Float", "EUR", 5, 100, null, false, false)).equals(
                        new Borrowing.Ask("Term", "EUR", Borrowing.FALLBACK_TERM, 100, Auction.Cap.DEFAULT, false, false)));
        check("a call is offered on a bond at home of ten years or more, and not on a bill, a short bond or paper abroad, with why",
                Borrowing.callable(none).offered() && why(Borrowing.callable(new Borrowing.Ask("Note", null, 6, 0, null, true, false)))
                        && why(Borrowing.callable(new Borrowing.Ask("Term", null, 5, 0, null, true, false)))
                        && why(Borrowing.callable(new Borrowing.Ask("Term", "EUR", 10, 0, null, true, false))));
        check("...and an ask that cannot carry one is quoted without it", !Borrowing.quote(p, home(p, "Term", 5, fill, true)).callable()
                && Borrowing.quote(p, home(p, "Term", 10, fill, true)).callable());
        check("a term the kind is not sold at becomes the nearest that it is", Borrowing.fitted(p, new Borrowing.Ask("Note", null, 10, 0, null, false, false)).term() == 12
                && Borrowing.fitted(p, new Borrowing.Ask("Term", null, 12, 0, null, false, false)).term() == 10);
        p.getDebtManager().setTrade(0, 0);
        check("the window shut says the market's own reason", !Borrowing.abroad(p).offered() && Borrowing.abroad(p).why().equals(p.getDebtManager().foreignWindowReason()));
        open(p);
        // At home a sale that does not cover its own fixed cost is no sale (Game.isTinySale()); abroad nothing catches it but Borrowing. The
        // fee moves with the level of prices expected, so a city that expects them a thousand times higher pays more than a lot of bills brings.
        double[] expects = p.getExpectations().toSaveArray(), dear = expects.clone();
        dear[3] *= 1_000;
        p.getExpectations().restore(dear);
        Borrowing.Ask crumb = new Borrowing.Ask("Note", "USD", 12, 0, Auction.Cap.DEFAULT, false, false);
        crumb = crumb.with(Borrowing.lot(p, crumb));
        DebtQuote costs = Borrowing.quote(p, crumb);
        check("fixture: a lot of a bill abroad costs more to arrange than it fetches", Borrowing.sells(costs) && costs.cashReceived() < 0);
        double till = p.getCash();
        int paper = p.getDebtManager().getDebt().size();
        Borrowing.Booked refused = Borrowing.issue(p, crumb, costs);
        check("a sale that does not cover its own fixed cost is not issued: nothing is booked, and it says why", !Borrowing.raises(costs)
                && !refused.issued() && !refused.stale() && Borrowing.NOTHING_RAISED.equals(refused.words())
                && p.getCash() == till && p.getDebtManager().getDebt().size() == paper);
        Borrowing.Ask atHome = new Borrowing.Ask("Note", null, 12, 0, Auction.Cap.DEFAULT, false, false);
        check("...and at home the same lot quotes nothing at all", !Borrowing.sells(Borrowing.quote(p, atHome.with(Borrowing.lot(p, atHome)))));
        p.getExpectations().restore(expects);
        double carried = Borrowing.carried(p, none.with(50_000), "JPY");
        Borrowing.Ask yen = new Borrowing.Ask("Term", "JPY", 10, 0, Auction.Cap.DEFAULT, false, false);
        check("an ask carried to another money is worth what it was, to a lot of it, and carried back too",
                Math.abs(carried * Borrowing.perUnit(p, "JPY") - 50_000) <= Borrowing.lot(p, yen) * Borrowing.perUnit(p, "JPY")
                        && Math.abs(Borrowing.carried(p, yen.with(carried), null) - 50_000) <= Borrowing.lot(p, yen) * Borrowing.perUnit(p, "JPY") + Borrowing.lot(p, none)
                        && Borrowing.carried(p, none, "JPY") == 0);
        Game quietCity = DebtMoneysCheck.town("borrow-literals", true);
        open(quietCity);
        check("a city with no world has the US$ alone", Borrowing.moneys(quietCity, euros).size() == 1 && Borrowing.moneys(quietCity, euros).get(0).code().equals("USD"));
        check("...and an ask in another money becomes one in US$", "USD".equals(Borrowing.fitted(quietCity, euros).money()));

        /* ============ 7. debt to GDP ============ */
        out.println("--- debt to GDP, the rate and the rating at today's debt ---");
        NationalAccounts na = p.getEconomyManager().getNationalAccounts();
        p.priceTheDebtMarket();
        p.getDebtManager().updateInterest();
        check("fixture: the town is under a year old, its recorded output scaled to a year", na.getMonthsRecorded() > 0 && na.getMonthsRecorded() < 12);
        bit("a year of its output is the recorded months' to a year", na.getAnnualisedGdp(), na.getAnnualGdp() / na.getMonthsRecorded() * 12);
        bit("the debt is everything it owes, as the market prices it", p.getCityDebt(), p.getDebtManager().getPricedDebt());
        bit("debt to GDP is the one over the other", p.getDebtToGdp(), p.getCityDebt() / na.getAnnualisedGdp());
        bit("...and the effect of no quote is the city as it is", Borrowing.effect(p, none, null).ratioAfter(), p.getDebtToGdp());
        bit("the rate at today's debt is today's", p.getDebtManager().rateOwing(p.getDebtManager().getPricedDebt(), 0), p.getInterestRate());
        check("...and the rating", Borrowing.effect(p, none, null).ratingBefore().equals(p.getCreditRating()));
        bit("the floor with nothing sold is the floor", p.getDebtManager().floorOwing(0), p.getDebtManager().floorRate());
        NationalAccounts year = new NationalAccounts();
        for (int m = 0; m < 14; m++) year.update(100 + m, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        bit("a city of a year or more reads its last twelve months", year.getAnnualisedGdp(), year.getAnnualGdp());
        bit("a city with none recorded has none", new NationalAccounts().getAnnualisedGdp(), 0);

        /* ============ 8. the months after ============ */
        out.println("--- the months after close in the money audit ---");
        boolean closed = true;
        for (Game city : List.of(g, held, t)) for (int i = 0; i < 3; i++) {
            press(city);
            closed &= closes(city);
        }
        check("three months of each city above", closed);

        closingMarket(poor, fill);

        out.printf("%n(%d assertions)%n", asserted);
        out.println(fails == 0 ? "\nWhat the borrow screen quotes is the model's, what it says the quote does is what the books say after, and what is quoted is what is booked."
                : "\n" + fails + " FAILED");
        if (fails > 0) System.exit(1);
    }

    static boolean why(Borrowing.Choice c) {
        return !c.offered() && c.why() != null && !c.why().isBlank();
    }

    /** The five closing figures in marketToSave() order, read live without repricing. */
    static double[] liveMarket(Game g) {
        EconomyManager economy = g.getEconomyManager();
        // GDV2: the debt market reads the month of GDP over the last twelve, not the one month (Jerus, 2026-12-18).
        return new double[] { economy.getMonthGdpOverYear(), economy.getTaxIncomeNow(), g.cashShortfall(),
                g.getCentralBank().getAdvancesToTreasury(), g.getDebtManager().rateOwing(g.getCityDebt(), 0) };
    }

    static void closingMarket(Game g, Auction.Cap fill) {
        out.println("--- the closing market after a rollover and between presses ---");
        DebtManager ledger = g.getDebtManager();
        press(g);
        rich(g);
        Borrowing.Ask small = home(g, "Note", ShortTermTBill.TERMS[0], fill, false);
        Borrowing.Ask ask = small.with(Math.max(small.amount(), g.getEconomyManager().getMonthGdp()));
        // Leave a gap after both sales, and a maturity later in the month big enough to reopen it.
        g.setCashForTest(-3 * ask.amount());
        check("fixture: the shortest domestic bill was sold", booked(g, ask, games(g, ask)).issued());
        Debt falling = ledger.getDebt().stream()
                .filter(d -> d instanceof ShortTermTBill && !d.isForeign() && d.principalDueNextMonth() > 0)
                .findFirst().orElseThrow();
        Set<Debt> before = new HashSet<>(ledger.getDebt());
        g.setRolloverMode(Rollover.Mode.TWELVE_MONTH_BILL);
        g.setRolloverCap(fill);
        check("fixture: a domestic bill falls due next press while the treasury is overdrawn", g.cashShortfall() > 0);
        int month = g.getMonth();
        double cash = g.getCash();
        PriceIndex prices = g.getPriceIndex();
        double inflation = prices.hasRate() ? prices.ruleInflation() : ledger.getInflationTarget();
        double expected = g.getExpectations().getExpectedInflation();
        press(g);
        double[] posted = ledger.marketToSave();
        double[] live = liveMarket(g);
        check("the maturing bill left the books and a domestic rollover issue raised cash",
                !ledger.getDebt().contains(falling) && g.getRollover().getLastRaised() > 0
                && ledger.getDebt().stream().anyMatch(d -> d instanceof ShortTermTBill && !d.isForeign() && !before.contains(d)));
        check(String.format("fixture: the month ended with cash moved from %,.2f to %,.2f and advances of %,.2f", cash, g.getCash(), live[3]),
                g.getMonth() == month + 1 && g.getCash() != cash && live[2] > 0 && live[3] > 0);
        bit("closing market uses the month of GDP over the year", posted[0], live[0]);
        bit("closing market uses the month's tax", posted[1], live[1]);
        bit("closing market uses the closing overdraft", posted[2], live[2]);
        bit("closing market uses the closing advances", posted[3], live[3]);
        bit("the short rate is already priced on what the city owes at close", posted[4], live[4]);
        check("closing market keeps both opening expectations",
                posted.length == 7 && Double.compare(posted[5], inflation) == 0 && Double.compare(posted[6], expected) == 0);

        // Book another short bill to leave a live rollover for the reads before the next press.
        rich(g);
        cash = g.getCash();
        Borrowing.Ask follow = ask.with(g.cashShortfall() / 2);
        check("a new sale raises cash between presses", booked(g, follow, games(g, follow)).issued() && g.getCash() > cash);
        double[] afterSale = ledger.marketToSave();
        check("the sale publishes the lower overdraft and the rate on the new debt before any read",
                afterSale[2] < live[2] && Arrays.equals(Arrays.copyOf(afterSale, live.length), liveMarket(g)));

        Debt lineDebt = ledger.getDebt().get(0);
        Rollover.Plan plan = g.rolloverPlan();
        DebtQuote quote = games(g, ask);
        Borrowing.Effect effect = Borrowing.effect(g, ask, quote);
        BookDesk desk = g.bookDesk();
        BookDesk.Line line = g.bookLine(lineDebt);
        double lifeRate = BuildAdvice.lifeRate(g);
        check("fixture: the next rollover plans a domestic bill",
                plan.issues().stream().anyMatch(i -> !i.foreign() && "Note".equals(i.type())));
        check("fixture: the borrowing quote raises cash", Borrowing.raises(quote));
        bit("the cost over a building's life is unchanged when read first", BuildAdvice.lifeRate(g), lifeRate);
        check("the book line and desk agree when read in reverse order",
                line.equals(g.bookLine(lineDebt)) && desk.lines().equals(g.bookDesk().lines()));
        check("the effect of borrowing agrees when read before its quote", effect.equals(Borrowing.effect(g, ask, quote)));
        DebtQuote again = games(g, ask);
        check("the borrowing quote agrees when read before the plan", Borrowing.same(quote, again)
                && Double.compare(quote.rateBefore(), again.rateBefore()) == 0 && Arrays.equals(quote.schedule(1), again.schedule(1)));
        check("the rollover plan and its issues agree when read last", plan.equals(g.rolloverPlan()));
        check("repeated and reordered reads leave every market field as posted", Arrays.equals(afterSale, ledger.marketToSave()));

        // A fresh closing price alone would miss a reader that writes today's inputs back.
        double[] sentinel = afterSale.clone();
        for (int i = 0; i < 4; i++) sentinel[i] += ask.amount();
        sentinel[4] = Math.nextDown(afterSale[4]);
        try {
            leavesPostedMarket(ledger, sentinel, "rollover plan", g::rolloverPlan);
            leavesPostedMarket(ledger, sentinel, "bill quote", () -> games(g, ask));
            leavesPostedMarket(ledger, sentinel, "borrowing effect", () -> Borrowing.effect(g, ask, quote));
            leavesPostedMarket(ledger, sentinel, "book desk", g::bookDesk);
            leavesPostedMarket(ledger, sentinel, "book line", () -> g.bookLine(lineDebt));
            leavesPostedMarket(ledger, sentinel, "building life rate", () -> BuildAdvice.lifeRate(g));
        } finally {
            ledger.restoreMarket(afterSale);
        }
        check("the exact market price is restored after the probe", Arrays.equals(afterSale, ledger.marketToSave()));

        payrollMarket(g, ask);
    }

    static void payrollMarket(Game g, Borrowing.Ask ask) {
        out.println("--- payroll policy and sales between presses ---");
        EconomyManager economy = g.getEconomyManager();
        DebtManager ledger = g.getDebtManager();
        TaxPolicy policy = economy.getTaxPolicy();
        int month = g.getMonth();
        double[] taxes = {economy.getWageTax(), economy.getContributions(), economy.getEiPremiums(), economy.getHealthPremiums()};
        check("fixture: the city has a staffed payroll", economy.getWageBill() > 0);
        WageBand band = Arrays.stream(WageBand.values()).filter(b -> economy.payrollIn(b) > 0).findFirst().orElseThrow();

        payrollChange(g, "the wage tax", () -> policy.setWageTaxRate(.20));
        payrollChange(g, "the combined income tax", () -> policy.setIncomeTaxRate(.25));
        double wageRate = policy.getWageTaxRate() + 5e-13;
        check("fixture: the next dial change is under the log's tolerance",
                wageRate != policy.getWageTaxRate() && !DecisionLog.moved(policy.getWageTaxRate(), wageRate));
        payrollChange(g, "the small wage tax move", () -> policy.setWageTaxRate(wageRate));
        payrollChange(g, "the wage offset", () -> policy.setWageOffset(band, .05));
        payrollChange(g, "the pension contribution", () -> policy.setContributionRate(TaxPolicy.MAX_CONTRIBUTION));
        payrollChange(g, "the EI premium", () -> policy.setEiPremiumRate(TaxPolicy.MAX_EI_PREMIUM));
        payrollChange(g, "the health premium", () -> policy.setHealthPremiumRate(TaxPolicy.MAX_HEALTH_PREMIUM));
        payrollChange(g, "the policy reset", policy::reset);
        check("changing the payroll policy posts none of the month's tax, contribution or premiums",
                g.getMonth() == month && Arrays.equals(taxes, new double[] {economy.getWageTax(),
                        economy.getContributions(), economy.getEiPremiums(), economy.getHealthPremiums()}));

        rich(g);
        DebtQuote fresh = Borrowing.quote(g, ask);
        Borrowing.Booked sale = booked(g, ask, fresh);
        check("the fresh bill after the dial moves books at the rate quoted",
                sale.issued() && !sale.stale() && Borrowing.same(sale.quote(), fresh));

        rich(g);
        DebtQuote live = Borrowing.quote(g, ask);
        double[] posted = ledger.marketToSave();
        // A more favourable market can be saved before the treasury and book move.
        posted[0] *= 100;
        posted[1] *= 100;
        posted[2] = 0;
        posted[3] = 0;
        ledger.restoreMarket(posted);
        ledger.updateInterest();
        posted = ledger.marketToSave();
        policy.copy().setWageTaxRate(.30);
        check("editing a policy copy leaves the deliberately different market posted", Arrays.equals(posted, ledger.marketToSave()));

        DebtQuote shown = Borrowing.quote(g, ask);
        check("fixture: the published market offers a bill on different terms", Borrowing.raises(shown) && !Borrowing.same(live, shown));
        Borrowing.Effect projected = Borrowing.effect(g, ask, shown);
        double cash = g.getCash();
        double principal = ledger.getAllPrincipal();
        Borrowing.Booked postedSale = booked(g, ask, shown);
        check("a bill quoted on the posted market books at that quote",
                postedSale.issued() && !postedSale.stale() && Borrowing.same(postedSale.quote(), shown));
        check("the posted quote projects the published rate after booking",
                Math.abs(g.getInterestRate() - projected.rateAfter()) <= 1e-12);
        check("the posted quote projects the credit rating after booking",
                g.getCreditRating().equals(projected.ratingAfter()));
        cent("the posted quote's cash reached the treasury", g.getCash() - cash, shown.cashReceived());
        cent("the posted quote's face reached the debt book", ledger.getAllPrincipal() - principal, shown.faceValue());
        double[] remarks = liveMarket(g);
        check("the sale then publishes the market on the new books",
                Arrays.equals(Arrays.copyOf(ledger.marketToSave(), remarks.length), remarks));

        savedPayrollMarket(g, ask);
    }

    /** Reuse the staffed town from the closing-market checks, founded on GameFiles.scratch. */
    static void savedPayrollMarket(Game g, Borrowing.Ask ask) {
        out.println("--- a save made after a payroll dial move before it published the market ---");
        EconomyManager economy = g.getEconomyManager();
        DebtManager ledger = g.getDebtManager();
        double[] prior = ledger.marketToSave();
        bit("fixture: the market priced the tax take before the dial move", prior[1], economy.getTaxIncomeNow());
        economy.getTaxPolicy().setHealthPremiumRate(TaxPolicy.MAX_HEALTH_PREMIUM);
        check("fixture: the premium raises the take on a staffed payroll",
                economy.getWageBill() > 0 && economy.getTaxIncomeNow() > prior[1]);
        ledger.restoreMarket(prior);
        GameFiles.Result saved = g.saveGame(10, "Payroll dial after the market was priced");
        check("the city saves with the previous market installed", saved.ok);
        if (!saved.ok) return;

        Game back = new Game(g.getGameFiles());
        quietly(() -> back.loadGameSave(10));
        boolean loaded = back.getLoadFailure() == null && back.getMonth() == g.getMonth();
        check("the city reloads in the month the dial moved", loaded);
        if (!loaded) return;
        EconomyManager backEconomy = back.getEconomyManager();
        double[] reloaded = back.getDebtManager().marketToSave();
        bit("the changed payroll dial crosses the save",
                backEconomy.getTaxPolicy().getHealthPremiumRate(), TaxPolicy.MAX_HEALTH_PREMIUM);
        check("fixture: today's take after load exceeds the saved market's",
                backEconomy.getTaxIncomeNow() > prior[1]);
        bit("the loaded market prices today's tax take before a quote is read",
                reloaded[1], backEconomy.getTaxIncomeNow());
        check("the loaded market retains the opening inflation figures",
                prior.length == 7 && reloaded.length == 7 && reloaded[5] == prior[5] && reloaded[6] == prior[6]);
        rich(back);
        String wrong = sale(back, ask);
        check("the reloaded city's quote books at its terms and projects the resulting books, rate and rating"
                + (wrong == null ? "" : " - " + wrong), wrong == null);
    }

    static void payrollChange(Game g, String dial, Runnable move) {
        EconomyManager economy = g.getEconomyManager();
        double before = economy.getTaxIncomeNow();
        move.run();
        double now = economy.getTaxIncomeNow();
        check("fixture: " + dial + " changes the live tax take", Double.compare(before, now) != 0);
        bit(dial + " publishes the new tax take before a quote", g.getDebtManager().getMonthlyTaxRevenue(), now);
    }

    static void leavesPostedMarket(DebtManager ledger, double[] sentinel, String label, Runnable read) {
        ledger.restoreMarket(sentinel);
        read.run();
        check("the " + label + " leaves the deliberately different market price posted", Arrays.equals(sentinel, ledger.marketToSave()));
    }

    /** What is owed in a money, in its own units. */
    static double ledgerFace(Game g, String money) {
        return g.getDebtManager().getForeignPrincipalIn(money);
    }

    static Borrowing.Preset preset(Game g, Borrowing.Ask a, String key) {
        for (Borrowing.Preset p : Borrowing.presets(g, a)) if (p.key().equals(key)) return p;
        throw new IllegalStateException("no preset " + key);
    }

    /** Each preset against the getter it is, in the ask's money. */
    static void presets(Game g, Borrowing.Ask a) {
        DebtManager ledger = g.getDebtManager();
        double per = a.money() == null ? 1 : ledger.rateOf(a.money());
        double due = a.money() == null ? ledger.dueWithin(12) : ledger.dueAbroadWithinUsd(12) / ledger.usdPer(a.money());
        String in = a.money() == null ? "" : " in " + a.money();
        bit("the gap is the treasury's shortfall" + in, preset(g, a, "gap").amount(), g.cashShortfall() / per);
        bit("a year of the deficit is the last year's operating deficit" + in, preset(g, a, "deficit").amount(), g.deficitOverLastYear() / per);
        bit("...which is the operating surplus under nothing" + in, g.deficitOverLastYear(), Math.max(0, -g.operatingSurplusOverLastYear()));
        bit("a month's spending is the treasury's" + in, preset(g, a, "month").amount(), g.monthOfSpending() / per);
        bit("what falls due is the ladder's next year" + in, preset(g, a, "due").amount(), due);
        bit("a year of tax is what the market prices the city on" + in, preset(g, a, "tax").amount(), ledger.annualCapacityRevenue() / per);
        bit("the minimum is the least the market arranges, at least a lot" + in, preset(g, a, "minimum").amount(),
                Math.max(a.money() == null ? g.minimumIssueSize() : g.minimumIssueSizeIn(a.money()), BondMarket.issueLot(g, a.kind(), a.money())));
    }
}
