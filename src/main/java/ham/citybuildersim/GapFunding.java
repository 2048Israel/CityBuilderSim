package ham.citybuildersim;

/**
 * How the gap past the cash is paid on the page every "on credit" button opens (UX16): on the overdraft, by a bill or a bond for the gap
 * at the term the card's dropdown names, each quoted with its rate and what it costs a month by the model's own doors, and booked by them.
 *
 * WHY (UX16, 2026-12-03). Jerus, 2026-11-27: the page a short order opens "should also be updated and show a few more options atleast
 * no?", and "a quick (change duration) dropdown or something". Build's funding page and the land office's offered a 20-year bond and a
 * 6-month bill for the gap and nothing else, each page quoting them its own way; the brief took the gap to go on the overdraft, but no
 * player order ever did - the overdraft was the month's bills' alone. Now both pages read one model: the overdraft as far as the central
 * bank advances (Game.overdraftRoom()), a bill of 3, 6 or 12 months and a bond of 5, 10, 20 or 30 years, each figure Game's own for the
 * same terms (the borrow screen's, Borrowing.quote(), for a bill's cash or a bond's face), and today's two cards at today's terms.
 */
public final class GapFunding {

    private GapFunding() { }

    /** The bill's terms the funding page's dropdown offers, in months: Jerus's 3, 6 or 12 (UX16), Game.BUILD_NOTE_MONTHS among them. */
    public static final int[] BILL_MONTHS = {3, 6, 12};

    /** The bond's terms the dropdown offers, in years: Jerus's 5, 10 or 30 (UX16), and Game.BUILD_BOND_YEARS, the term the page has always offered. */
    public static final int[] BOND_YEARS = {5, 10, 20, 30};

    /** The ways the page pays the gap that borrow: the overdraft and the two kinds of paper. */
    public enum Way { OVERDRAFT, BILL, BOND }

    /**
     * One way to pay the gap, quoted. `gap` is what it is asked to raise: the gap past the cash for paper, what the order adds to the
     * overdraft for the overdraft. `rate` is a year's: the overdraft's the advances' rate, paper's its market yield. `monthly` is what it
     * costs a month: the overdraft's interest on what it adds, a bond's coupon bill, a bill's discount and cost spread over its months.
     * `room` is the overdraft's room left (zero for paper); `paper` the quote a bill or bond books, null for the overdraft.
     */
    public record Quote(Way way, int term, double gap, double rate, double monthly, double room, DebtQuote paper, int epoch) {

        /** The gap as the sum it was quoted in: the money's epoch when the quote was struck (REV-CUR1 delta 4). */
        public MoneyDraft sum() { return new MoneyDraft(gap, epoch); }

        /** This quote as a press lets it go: the older of its epoch and the press's (REV-CUR1 delta 5), so a press taken before a reform raises nothing. */
        public Quote pressedIn(int press) { return press >= epoch ? this : new Quote(way, term, gap, rate, monthly, room, paper, press); }

        /** The overdraft pays the gap when its room holds it; paper when it raises the gap. */
        public boolean covers() {
            if (way == Way.OVERDRAFT) return gap <= room;
            return paper != null && !paper.isEmpty() && paper.cashReceived() >= gap;
        }
    }

    /** The terms a way's card offers, in months (REV-WGB1: the shorter of them are the only terms its credit line may name as cheaper): none for the overdraft. */
    public static int[] termsInMonths(Way way) {
        return switch (way) {
            case BILL -> BILL_MONTHS.clone();
            case BOND -> java.util.Arrays.stream(BOND_YEARS).map(y -> y * 12).toArray();
            case OVERDRAFT -> new int[0];
        };
    }

    /** The term a card opens at, today's (UX16: a one-click order behaves as it always has): the bill's BUILD_NOTE_MONTHS, the bond's BUILD_BOND_YEARS. */
    public static int defaultTerm(Way way) {
        return switch (way) {
            case BILL -> Game.BUILD_NOTE_MONTHS;
            case BOND -> Game.BUILD_BOND_YEARS;
            case OVERDRAFT -> 0;
        };
    }

    /** The terms the dropdown offers for this kind of paper, in its own units; none for the overdraft. */
    public static int[] terms(Way way) {
        return way == Way.BILL ? BILL_MONTHS.clone() : way == Way.BOND ? BOND_YEARS.clone() : new int[0];
    }

    /** True when this term is one the dropdown offers for this kind of paper. */
    public static boolean offered(Way way, int term) {
        int[] terms = way == Way.BILL ? BILL_MONTHS : way == Way.BOND ? BOND_YEARS : new int[0];
        for (int t : terms) if (t == term) return true;
        return false;
    }

    /** The overdraft for an order of this invoice: what it adds past the cash, the room left, the advances' rate and a month's interest on it. */
    public static Quote overdraft(Game g, double invoice) {
        double drawn = g.overdraftDrawn(invoice);
        double policy = g.getDebtManager().getPolicyRate();
        return new Quote(Way.OVERDRAFT, 0, drawn, CentralBank.advanceRate(policy), CentralBank.interestOn(drawn, policy),
                g.overdraftRoom(), null, g.moneyEpoch());
    }

    /** A bill for the gap at this term and cap: Game's own quote (quoteTBill(), the borrow screen's for a bill of this cash), the lot the page has always used. */
    public static Quote bill(Game g, double gap, int months, Auction.Cap cap) {
        DebtQuote q = g.quoteTBill(gap, months, g.issueLot("Note"), cap);
        return new Quote(Way.BILL, months, gap, q.marketRate(), q.isEmpty() || months <= 0 ? 0 : q.totalCost() / months, 0, q, g.moneyEpoch());
    }

    /** A bond for the gap at this term and cap: Game's own quote sized to raise it (quoteLongBondForCash()), the lot the page has always used. */
    public static Quote bond(Game g, double gap, int years, Auction.Cap cap) {
        DebtQuote q = g.quoteLongBondForCash(gap, years, g.issueLot("Term"), cap);
        return new Quote(Way.BOND, years, gap, q.marketRate(), q.monthlyInterest(), 0, q, g.moneyEpoch());
    }

    /** The paper at this term: a bill's months or a bond's years. */
    public static Quote paper(Game g, Way way, double gap, int term, Auction.Cap cap) {
        return way == Way.BILL ? bill(g, gap, term, cap) : bond(g, gap, term, cap);
    }

    /**
     * Issues the paper a quote is of, for its gap, term and cap through Game's own door - the same call that struck the quote, so what is
     * booked is what was quoted - and returns Game's receipt; the overdraft issues nothing here (the order draws it, Game.onTheOverdraft()).
     */
    @Game.Gated
    public static String issue(Game g, Quote q, Auction.Cap cap) {
        if (!g.gate(q.epoch())) return null;   // a quote struck before a reform raises nothing, whatever its gap (REV-CUR1 delta 4; delta 9, P2)
        return switch (q.way()) {
            case BILL -> g.handleTBillLogic(q.gap(), q.term(), g.issueLot("Note"), cap);
            case BOND -> g.handleLongBondForCash(q.gap(), q.term(), g.issueLot("Term"), cap);
            case OVERDRAFT -> null;
        };
    }

    /**
     * The paper and what it pays for, as one (REV-CUR1 delta 4, 1 and 2): the quote's paper issued, then the order or the purchase
     * run - or, when the quote was struck before a reform, neither, with the one line in the inbox. The build card's, the land office's
     * and the map's funding all go through here. True if both ran.
     */
    @Game.Gated
    public static boolean issueThen(Game g, Quote q, Auction.Cap cap, Runnable then) {
        if (!g.gate(q.epoch())) return false;   // its epoch, apart from its sum: a stale quote for nothing runs no purchase (REV-CUR1 delta 9, P2)
        issue(g, q, cap);
        then.run();
        return true;
    }

    /** "6-month bill", "20-year bond", "the overdraft". */
    public static String name(Way way, int term) {
        return switch (way) {
            case BILL -> term + "-month bill";
            case BOND -> term + "-year bond";
            case OVERDRAFT -> "the overdraft";
        };
    }

    /**
     * The borrow screen's ask for the gap (UX16's "more…"): a bond at this term whose sale raises the gap, the ask the screen's own "cover the
     * gap" sets (Borrowing.raising()), at this cap; the gap itself when nothing is short.
     */
    public static Borrowing.Ask moreAsk(Game g, double gap, int years, Auction.Cap cap) {
        Borrowing.Ask none = new Borrowing.Ask("Term", null, Borrowing.nearestTerm("Term", years), 0, cap, false, false);
        return none.with(gap > 0 ? Borrowing.raising(g, none, gap) : 0);
    }
}
