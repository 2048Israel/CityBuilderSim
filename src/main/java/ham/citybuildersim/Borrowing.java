package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;

/**
 * What the city may borrow, what it is quoted, what the quote does to the city, and the one door that books it: the model behind the
 * borrow screen's page and its ticket.
 *
 * WHY (UX15, 2026-11-30; Jerus: "a new much better borrow screen, that shows the info, but is also very intuitive and easy to borrow
 * fast, yet all availbe options iwth icons and stuff"). The old Borrow page held the ask in seven fields of a screen and struck its quote
 * there, and what the issue would do to the city's debt, its rate and its rating was nowhere. Two screens now ask the same question - the
 * page (Finances, Borrow) and the ticket over the map - so the ask is one value (Ask), and everything either draws of it is read here: the
 * kinds and the moneys on offer with why one is not, the terms with today's fair figure, the amounts worth asking for, the quote - Game's
 * own, struck on the city as it stands - and the city the moment after it is booked (effect()), which BorrowCheck holds to the books to
 * the cent.
 *
 * WHAT IS QUOTED IS WHAT IS BOOKED. Every booking door of Game strikes its quote again on the city as it is, so a price read before a
 * month turned and pressed after it would book another one. issue() is handed the quote the player saw: it strikes the sale again, books
 * it when it is that quote, or books today's where a month turned under the press and today's is no worse for the city than the one shown,
 * within PRESS_TOLERANCE; past that it books nothing and hands back today's.
 *
 * Nothing here is saved and nothing here moves a month: the figures are read, and the handlers are the ones every other borrower uses.
 */
public final class Borrowing {

    private Borrowing() { }

    /** The kinds of paper by their keys, in the order the screens draw them: bills, bonds, amortizing, floating, linked. */
    public static final List<String> KINDS = List.of("Note", "Term", "Serial", "Float", "Linked");

    /** The term a bond falls back to where the kind asked is not sold abroad: ten years. */
    public static final int FALLBACK_TERM = LongTermBond.MATURITIES[2];

    /** How many times the ask is raised to cover the gap (raising()): the proceeds close on it by the price and the fee, so a few are plenty. */
    static final int RAISING_STEPS = 6;

    /** What issue() says when the quote pressed is no longer the quote. */
    public static final String STALE = "The quote moved: nothing was borrowed. This is today's.";

    /**
     * How far the rate may have moved against the city between the quote shown and the press for today's to be booked all the same: a
     * quarter of a point. Jerus plays at speed, where a month turns under the screen: on the playtest's city the quote a month later is within
     * a hundredth of a point of the last in about four months of ten, and within this in about nine (UX15, 440 months, ten kinds of ask).
     */
    public static final double PRESS_TOLERANCE = 0.0025;

    /** ...and what it says of a sale that does not cover its own fixed cost. */
    public static final String NOTHING_RAISED = "Nothing is raised after the fixed cost: nothing was borrowed.";

    /** The terms a kind is sold at: months for a bill, years for the rest. */
    public static int[] terms(String kind) {
        return switch (kind) {
            case "Note" -> ShortTermTBill.TERMS;
            case "Term" -> LongTermBond.MATURITIES;
            case "Serial" -> MediumTermBond.YEARS;
            case "Float" -> FloatingRateNote.MATURITIES;
            case "Linked" -> InflationLinkedBond.MATURITIES;
            default -> throw new IllegalArgumentException("No such instrument: " + kind);
        };
    }

    /** A term of a kind in months. */
    public static int months(String kind, int term) {
        return "Note".equals(kind) ? term : term * 12;
    }

    /** The term nearest this one that the kind is sold at; the shorter of two as near. */
    public static int nearestTerm(String kind, int term) {
        int best = terms(kind)[0];
        for (int t : terms(kind)) if (Math.abs(t - term) < Math.abs(best - term)) best = t;
        return best;
    }

    /** True for the kinds no lender abroad buys: there is no dollar amortizing bond (CD2), floater or linker (CD5). */
    public static boolean homeOnly(String kind) {
        return "Serial".equals(kind) || "Float".equals(kind) || "Linked".equals(kind);
    }

    /** How the auction bids for a kind. */
    public static Auction.Kind auctionKind(String kind) {
        return switch (kind) {
            case "Note" -> Auction.Kind.BILL;
            case "Serial" -> Auction.Kind.AMORTIZING;
            case "Float" -> Auction.Kind.FLOATING;
            case "Linked" -> Auction.Kind.LINKED;
            default -> Auction.Kind.BOND;
        };
    }

    /**
     * What the player asks for: the kind by its key, the money it is owed in (null: the city's own, at home), its term in the kind's unit,
     * the amount in the model's thousands of that money, the highest yield taken at home, whether a bond may be called, and whether money
     * borrowed abroad is kept as reserves.
     */
    public record Ask(String kind, String money, int term, double amount, Auction.Cap cap, boolean callable, boolean hold) {

        public boolean abroad() { return money != null; }

        public int months() { return Borrowing.months(kind, term); }

        /** True when the bond asked is sold callable: asked for, at home, and of a term that may be (CD4). */
        public boolean called() { return callable && Borrowing.callable(this).offered(); }

        public Ask with(double newAmount) { return new Ask(kind, money, term, newAmount, cap, callable, hold); }
    }

    /** One choice of the screen: its key, whether the market has it for this ask, and why not (null when it has). */
    public record Choice(String key, boolean offered, String why) { }

    /** One money abroad: its code, whether a lender has a rate for it, the rate it is lent at for this ask (NaN without one) and why not. */
    public record MoneyChoice(String code, boolean offered, double rate, String why) { }

    /**
     * One term on offer: the term, its months (those its open line has left where the sale would reopen one), what prices the paper at it
     * today - a yield, a floater's margin over the policy rate, a linker's real coupon - the inflation a linker prices in (NaN otherwise),
     * and the line it would reopen (null: none).
     */
    public record TermChoice(int term, int months, double fair, double inflation, Debt reopens) { }

    /** One amount worth asking for: its key, its name, the figure in the ask's money (0: none), and why there is none. */
    public record Preset(String key, String name, double amount, String none) {
        public boolean offered() { return amount > 0; }
    }

    /** The city before a quote and the moment after it is booked: the debt, the year's output it is set against, the two ratios, the rate, the rating and the treasury's cash. */
    public record Effect(double debtBefore, double debtAfter, double gdp, double ratioBefore, double ratioAfter,
                         double rateBefore, double rateAfter, String ratingBefore, String ratingAfter,
                         double cashBefore, double cashAfter) {
        /** True when there is output to set the debt against. */
        public boolean measured() { return gdp > 0; }
    }

    /** What pressing Borrow did: whether the paper was issued, whether the quote had moved, the quote it was issued at - or today's, where it was not - and what the booking said. */
    public record Booked(boolean issued, boolean stale, DebtQuote quote, String words) { }

    /* ============================ the ask, as the market can take it ============================ */

    /**
     * The ask as the market can take it: a kind no lender abroad buys becomes a ten-year bond there, a money the world has no rate for the
     * US$, and the term one the kind is sold at. What the screens quote and book is always this.
     */
    public static Ask fitted(Game game, Ask ask) {
        String kind = ask.kind();
        int term = ask.term();
        String money = ask.money();
        if (money != null) {
            if (!game.getDebtManager().offers(money)) money = Currency.FOREIGN_CODE;
            if (homeOnly(kind)) {
                kind = "Term";
                term = FALLBACK_TERM;
            }
        }
        term = nearestTerm(kind, term);
        double amount = Double.isFinite(ask.amount()) ? Math.max(0, ask.amount()) : 0;
        return new Ask(kind, money, term, amount, ask.cap() == null ? Auction.Cap.DEFAULT : ask.cap(), ask.callable(), ask.hold());
    }

    /** The round lot the ask is issued in, in its own money (BondMarket.issueLot()). */
    public static double lot(Game game, Ask ask) {
        return BondMarket.issueLot(game, ask.kind(), ask.money());
    }

    /** The least the market will arrange in the ask's money, never under a lot. */
    public static double minimum(Game game, Ask ask) {
        return Math.max(ask.abroad() ? game.minimumIssueSizeIn(ask.money()) : game.minimumIssueSize(), lot(game, ask));
    }

    /** The ask's amount carried into another money (null: the city's own) at the month's cross rates and rounded to a lot there: nothing carries to nothing. */
    public static double carried(Game game, Ask from, String money) {
        if (!(from.amount() > 0)) return 0;
        double per = perUnit(game, from.money()), to = perUnit(game, money);
        if (!(per > 0) || !(to > 0)) return 0;
        Ask there = fitted(game, new Ask(from.kind(), money, from.term(), 0, from.cap(), from.callable(), from.hold()));
        double lot = lot(game, there);
        return Math.max(lot, Math.round(from.amount() * per / to / lot) * lot);
    }

    /** The city's money one unit of this money costs today: 1 for its own, NaN without a rate. */
    public static double perUnit(Game game, String money) {
        if (money == null) return 1;
        double rate = game.getDebtManager().rateOf(money);
        return rate > 0 && Double.isFinite(rate) ? rate : Double.NaN;
    }

    /* ============================ what is on offer ============================ */

    /** The five kinds, each on offer or why not: at home all of them, abroad the bills and the bonds. */
    public static List<Choice> kinds(Ask ask) {
        List<Choice> out = new ArrayList<>();
        for (String kind : KINDS) {
            boolean no = ask.abroad() && homeOnly(kind);
            out.add(new Choice(kind, !no, no ? "Sold at home only: no lender abroad buys it." : null));
        }
        return out;
    }

    /** Whether this ask may be sold callable (CD4): a bond at home of ten years or more. */
    public static Choice callable(Ask ask) {
        if (ask.abroad()) return new Choice("callable", false, "A bond sold abroad is never callable.");
        if (!"Term".equals(ask.kind())) return new Choice("callable", false, "Only a bond can be callable.");
        if (!CallTree.canBeCallable(ask.term())) return new Choice("callable", false, "Only a bond of ten years or more can be callable.");
        return new Choice("callable", true, null);
    }

    /** Whether the window abroad is open, or why not (DebtManager.foreignWindowReason()). */
    public static Choice abroad(Game game) {
        boolean open = game.getDebtManager().foreignWindowOpen();
        return new Choice("abroad", open, open ? null : game.getDebtManager().foreignWindowReason());
    }

    /**
     * The moneys the ask may be owed in abroad, each with the rate the world lends it at the term asked: this ask's own, carried to that
     * money and priced with it on the books, or that money's curve where nothing is asked. The US$ alone in a city with no world.
     */
    public static List<MoneyChoice> moneys(Game game, Ask ask) {
        DebtManager ledger = game.getDebtManager();
        boolean world = game.getWorldMoneys() != null;
        List<MoneyChoice> out = new ArrayList<>();
        for (String code : WorldMoneys.EIGHT) {
            int k = ForeignAccounts.moneyIndex(code);
            if (!world && k != 0) continue;
            boolean offered = ledger.offers(code);
            out.add(new MoneyChoice(code, offered, offered ? worldRate(game, code.equals(ask.money()) ? ask
                    : fitted(game, new Ask(ask.kind(), code, ask.term(), carried(game, ask, code), ask.cap(), false, ask.hold()))) : Double.NaN, offered ? null
                    : "The world has no rate for " + ForeignAccounts.MONEY_NAME[Math.max(0, k)] + " this month."));
        }
        return out;
    }

    /** What the world lends an ask abroad at: its quote's rate, with it on the books; that money's curve at the term where there is no quote. */
    private static double worldRate(Game game, Ask there) {
        DebtQuote quote = quote(game, there);
        return sells(quote) ? quote.marketRate() : game.getDebtManager().foreignCurveRate(there.money(), there.months());
    }

    /** True where the term's figure is a margin over the policy rate, not a yield. */
    public static boolean margin(Ask ask) { return "Float".equals(ask.kind()); }

    /** True where the term's figure is a real coupon, not a yield. */
    public static boolean real(Ask ask) { return "Linked".equals(ask.kind()); }

    /**
     * The terms on offer, each with what prices the paper at it today, for the amount asked: at home the fair yield (a floater's margin, a
     * linker's real coupon), the term asked the sale's own where there is one - except a callable bond's, whose own fair carries the
     * option; abroad the rate the world lends that amount at for that term, the money's curve where nothing is asked.
     */
    public static List<TermChoice> terms(Game game, Ask ask, DebtQuote quote) {
        DebtManager ledger = game.getDebtManager();
        Auction.Result sale = quote == null ? null : quote.auction();
        Auction.Kind kind = auctionKind(ask.kind());
        double face = Math.max(0, ask.amount());
        List<TermChoice> out = new ArrayList<>();
        for (int t : terms(ask.kind())) {
            if (ask.abroad()) {
                out.add(new TermChoice(t, months(ask.kind(), t), t == ask.term() && sells(quote) ? quote.marketRate()
                        : worldRate(game, new Ask(ask.kind(), ask.money(), t, ask.amount(), ask.cap(), false, ask.hold())), Double.NaN, null));
                continue;
            }
            boolean option = ask.callable() && "Term".equals(ask.kind()) && CallTree.canBeCallable(t);
            Debt line = "Term".equals(ask.kind()) ? ledger.benchmarkLine(t, option) : null;
            int m = line != null ? line.getRemainingMonths() : months(ask.kind(), t);
            boolean own = t == ask.term() && sale != null && !sale.isEmpty();
            double worth = own ? sale.ask().face() : face;
            switch (kind) {
                case FLOATING -> out.add(new TermChoice(t, m, own ? sale.ask().fairCoupon() : ledger.fairMargin(m, worth), Double.NaN, null));
                case LINKED -> out.add(new TermChoice(t, m, own ? sale.ask().fairCoupon() : ledger.fairRealCoupon(m, worth),
                        ledger.breakevenInflation(m, worth), null));
                default -> out.add(new TermChoice(t, m, own && !option ? sale.ask().fair() : ledger.fairYield(kind, m, face), Double.NaN, line));
            }
        }
        return out;
    }

    /* ============================ the amounts worth asking for ============================ */

    /**
     * The amounts worth asking for, in the ask's money, every one a getter's figure: what the treasury is overdrawn by, a year of the
     * deficit, a month's spending, what falls due within a year (abroad, what does abroad), a year of tax, and the least the market
     * arranges. One that is nothing today stays, at nothing, with why.
     */
    public static List<Preset> presets(Game game, Ask ask) {
        DebtManager ledger = game.getDebtManager();
        double per = perUnit(game, ask.money());
        boolean ok = per > 0;
        List<Preset> out = new ArrayList<>();
        out.add(preset("gap", "cover the gap", ok ? game.cashShortfall() / per : 0, "the treasury is not overdrawn"));
        out.add(preset("deficit", "a year of the deficit", ok ? game.deficitOverLastYear() / per : 0, "the last year paid its way"));
        out.add(preset("month", "a month's spending", ok ? game.monthOfSpending() / per : 0, "no month of spending yet"));
        out.add(ask.abroad()
                ? preset("due", "falls due abroad in a year", ledger.dueAbroadWithinUsd(12) / ledger.usdPer(ask.money()), "nothing falls due abroad")
                : preset("due", "falls due in a year", ledger.dueWithin(12), "nothing falls due"));
        out.add(preset("tax", "a year of tax", ok ? ledger.annualCapacityRevenue() / per : 0, "no tax taken yet"));
        out.add(preset("minimum", "the minimum", minimum(game, ask), null));
        return out;
    }

    private static Preset preset(String key, String name, double amount, String none) {
        boolean some = amount > 0 && Double.isFinite(amount);
        return new Preset(key, name, some ? amount : 0, some ? null : none);
    }

    /**
     * The ask a preset sets: its figure - except "cover the gap", whose ask is raised by what the price and the fee take, so that what the
     * treasury receives covers it. Where no such sale does (the bids run out) it is the figure itself, and the quote says what is raised.
     */
    public static double asking(Game game, Ask ask, Preset preset) {
        return "gap".equals(preset.key()) ? raising(game, ask, preset.amount()) : preset.amount();
    }

    /** The least ask, in lots, whose quote raises this much cash in the ask's money; the cash itself where none does. */
    static double raising(Game game, Ask ask, double cash) {
        if (!(cash > 0)) return 0;
        double lot = lot(game, ask), want = cash;
        for (int i = 0; i < RAISING_STEPS; i++) {
            DebtQuote q = quote(game, ask.with(want));
            if (!sells(q)) return cash;
            double shortBy = cash - q.cashReceived();
            if (shortBy <= 0) return want;
            if (q.isShort()) return cash;
            double price = q.cashReceived() / q.faceValue();
            want = Math.ceil((Math.max(want, q.faceValue()) + shortBy / (price > 0 ? price : 1)) / lot) * lot;
        }
        return cash;
    }

    /* ============================ the quote and what it does ============================ */

    /** The quote for this ask on the city as it stands: Game's own for the same terms (a bill's ask is its cash, every other's its face); null with nothing asked. */
    public static DebtQuote quote(Game game, Ask ask) {
        if (!(ask.amount() > 0)) return null;
        double lot = lot(game, ask);
        if (ask.abroad()) return game.quoteForeign(ask.kind(), ask.money(), ask.amount(), ask.term(), lot);
        if (ask.called()) return game.quoteLongBond(ask.amount(), ask.term(), lot, ask.cap(), true);
        return game.quoteDebt(ask.kind(), ask.amount(), ask.term(), lot, ask.cap());
    }

    /** True when a quote sells something. */
    public static boolean sells(DebtQuote quote) {
        return quote != null && quote.hasSale();
    }

    /** True when a quote brings the treasury money: a sale that does not cover its own fixed cost raises nothing, and is not offered. */
    public static boolean raises(DebtQuote quote) {
        return quote != null && !quote.isEmpty();
    }

    /**
     * The city now and the moment after this quote is booked. The debt after is the debt with the face on it - abroad at the books' rate -
     * and the overdraft the cash raised clears off it; what the central bank advanced is still owed until the next month repays it. Held as
     * reserves or spent, the cash passes through the treasury and clears the overdraft first, so the debt is the same either way; the cash
     * is not. The rate is the one the books are priced at on that debt, the floor the central bank's share of the paper then makes; the
     * ratio and the rating are the city's own getters' at that debt and that rate.
     */
    public static Effect effect(Game game, Ask ask, DebtQuote quote) {
        DebtManager ledger = game.getDebtManager();
        EconomyManager economy = game.getEconomyManager();
        double before = game.getCityDebt(), cash = game.getCash();
        double gdp = economy.getNationalAccounts().getAnnualisedGdp();
        double ceiling = ledger.ceilingRate(), rate = ledger.rateOwing(before, 0);
        String rating = Game.ratingOf(rate, ledger.floorRate(), ceiling);
        if (!sells(quote)) {
            return new Effect(before, before, gdp, game.debtToGdp(before), game.debtToGdp(before), rate, rate, rating, rating, cash, cash);
        }
        double face = quote.faceValue() * (ask.abroad() ? ledger.rateOf(ask.money()) : 1);
        double received = quote.cashReceived() * (ask.abroad() ? game.localPer(ask.money()) : 1);
        double after = before + face - game.cashShortfall() + Math.max(0, -(cash + received));
        double cashAfter = cash + received;
        if (ask.abroad() && ask.hold()) cashAfter -= Math.max(0, Math.min(received, cashAfter));
        double soldAtHome = ask.abroad() ? 0 : face;
        // Booking publishes the city's current GDP and tax take after selling at the quoted terms: its GDP a month over the last twelve, as Game.priceTheDebtMarket() publishes it (GDV2).
        double rateAfter = ledger.rateOwing(after, soldAtHome, economy.getMonthGdpOverYear(), economy.getTaxIncomeNow());
        return new Effect(before, after, gdp, game.debtToGdp(before), game.debtToGdp(after), rate, rateAfter, rating,
                Game.ratingOf(rateAfter, ledger.floorOwing(soldAtHome), ceiling), cash, cashAfter);
    }

    /** True when two quotes are the same sale: every figure the player was shown and every one that is booked, to the last bit. */
    public static boolean same(DebtQuote a, DebtQuote b) {
        if (a == null || b == null) return a == b;
        return a.instrument().equals(b.instrument()) && a.duration() == b.duration() && a.callable() == b.callable()
                && a.firstCallMonth() == b.firstCallMonth()
                && Double.compare(a.faceValue(), b.faceValue()) == 0 && Double.compare(a.cashReceived(), b.cashReceived()) == 0
                && Double.compare(a.marketRate(), b.marketRate()) == 0 && Double.compare(a.coupon(), b.coupon()) == 0
                && Double.compare(a.monthlyInterest(), b.monthlyInterest()) == 0 && Double.compare(a.totalCost(), b.totalCost()) == 0;
    }

    /* ============================ the one door ============================ */

    /** What PRESS_TOLERANCE of rate is worth of a price: on a par bond of this rate and these years, as a share of it. */
    static double toleranceInPrice(double rate, double years) {
        return PRESS_TOLERANCE * (Math.abs(rate) < 1e-9 ? years : (1 - Math.pow(1 + rate, -years)) / rate);
    }

    /**
     * Whether a press on the quote shown may book today's: the same paper, and no figure the player read worse for the city than it was shown
     * by more than PRESS_TOLERANCE of rate - the rate, what reaches the treasury, the face owed and each month's cost. Better is always taken.
     */
    public static boolean within(Ask ask, DebtQuote now, DebtQuote shown) {
        if (!raises(now) || !raises(shown)) return false;
        double price = toleranceInPrice(shown.marketRate(), ask.months() / 12.0);
        return now.instrument().equals(shown.instrument()) && now.duration() == shown.duration() && now.callable() == shown.callable()
                && now.marketRate() <= shown.marketRate() + PRESS_TOLERANCE
                && now.cashReceived() >= shown.cashReceived() * (1 - price)
                && now.faceValue() <= shown.faceValue() * (1 + price)
                && now.monthlyInterest() <= shown.monthlyInterest() + PRESS_TOLERANCE * shown.faceValue() / 12;
    }

    /** issue() for an ask whose amount the screen drafted (REV-CUR1 delta 4): nothing, and the inbox's one line, when it is of another money,
     *  or when it is not the ask's own amount, a draft cleared or moved since the quote was drawn (delta 5). */
    @Game.Gated
    public static Booked issue(Game game, MoneyDraft sum, Ask ask, DebtQuote shown) {
        if (!game.gate(sum)) return new Booked(false, false, null, REFORMED);
        if (sum == null || sum.amount() != ask.amount()) {
            game.moneyRefused();
            return new Booked(false, false, null, REFORMED);
        }
        return issue(game, ask, shown);
    }

    /** What a refused draft says on the page; the inbox says it too. */
    public static final String REFORMED = Inbox.REFORMED_TITLE + ".";

    /**
     * Books the ask as the player was shown it: the sale is quoted again on the published market, and where it differs to the last bit
     * - a month turned under it, or the city moved - today's is booked if it is within() the one shown, as a desk fills a limit, and otherwise
     * nothing is and today's is handed back. Booked, the market is handed the city's books again, so the rate, the rating and the debt the
     * screens read next are the ones the quote booked named.
     */
    public static Booked issue(Game game, Ask ask, DebtQuote shown) {
        if (ask.abroad() && !game.getDebtManager().foreignWindowOpen()) {
            return new Booked(false, false, null, "No lender abroad will take this paper: " + game.getDebtManager().foreignWindowReason() + ".");
        }
        DebtQuote now = quote(game, ask);
        boolean moved = !same(now, shown);
        if (moved && !within(ask, now, shown)) return new Booked(false, true, now, STALE);
        if (!sells(now)) return new Booked(false, false, now, "Nothing issued.");
        if (!raises(now)) return new Booked(false, false, now, NOTHING_RAISED);
        double lot = lot(game, ask);
        String words = ask.abroad()
                ? game.handleForeignLogic(ask.kind(), ask.money(), ask.amount(), ask.term(), lot, ask.hold())
                : switch (ask.kind()) {
                    case "Note" -> game.handleTBillLogic(ask.amount(), ask.term(), lot, ask.cap());
                    case "Serial" -> game.handleMediumBondLogic(ask.amount(), ask.term(), lot, ask.cap());
                    case "Term" -> game.handleLongBondLogic(ask.amount(), ask.term(), lot, ask.cap(), ask.called());
                    case "Float" -> game.handleFloatingNoteLogic(ask.amount(), ask.term(), lot, ask.cap());
                    case "Linked" -> game.handleLinkedBondLogic(ask.amount(), ask.term(), lot, ask.cap());
                    default -> throw new IllegalArgumentException("No such instrument: " + ask.kind());
                };
        return new Booked(words != null && words.endsWith(now.summary()), moved, now, words);
    }
}
