package ham.citybuildersim;

/**
 * A package of a bank's household loans sold as a pass-through: the buyer is paid the loans' interest less the
 * bank's servicing fee and their principal as it is paid and prepaid, and bears their defaults less what is
 * recovered (LP1).
 * WHY: until LP1 a loan stayed on the bank's book from its advance to its last payment, so a bank's lending was
 * bounded by its own capital and no one else's money ever funded a home (spec-credit-housing.md 2.5). A package
 * lets the bank pass a month's loans of one kind to a buyer for a price; the price is packages.py part 1's, a
 * bond's: the cash flows discounted at the buyer's yield, which is why a package of loans that default more sells
 * for less. This class is the pure half, the price and the buyers' appetite; a sold package is a {@link Sold}.
 */
public final class LoanPackage {
    private LoanPackage() {}

    /** What the loans are: mortgages the city insures, mortgages it does not, or card balances. */
    public enum Kind { INSURED, UNINSURED, CARDS }

    /** Who bought the package: the city's own fund, or a buyer abroad. */
    public enum Buyer { FUND, ABROAD }

    /** The bank's servicing fee on a mortgage package, a yearly share of its balance (est.). */
    public static final double SERVICING_MORTGAGE = 0.0025;
    /** The bank's servicing fee on a package of card balances, a yearly share of its balance (est.). */
    public static final double SERVICING_CARDS = 0.02;
    /** The share of an uninsured mortgage's balance recovered when it defaults (est., packages.py part 1). */
    public static final double RECOVERY = 0.75;
    /** The share of a defaulted card balance recovered (est., packages.py part 1b). */
    public static final double CARD_RECOVERY = 0.05;
    /** The yearly share of a mortgage package's balance prepaid, as the price assumes (est., packages.py part 1). */
    public static final double PREPAY_CPR = 0.08;
    /** The yearly share of a card pool's balance paid down, as the price assumes (packages.py 1b: near a fifth of it a month). */
    public static final double CARD_CPR = 0.9;
    /** The months a card pool's balance is amortized over once its revolving period ends (packages.py 1b's card pool). */
    public static final int CARD_AMORTIZATION = 6;
    /** The months a card package lasts before the bank buys it back at par (packages.py 1b's card pool). */
    public static final int CARD_LIFE = 24;
    /** The yield a buyer asks over the benchmark on an insured package (CMB purchase spreads 12-29 bp, Bank of Canada 2026, S23). */
    public static final double SPREAD_INSURED = 0.0020;
    /** The yield a buyer asks over the benchmark on an uninsured mortgage package (est.). */
    public static final double SPREAD_UNINSURED = 0.0100;
    /** The yield a buyer asks over the benchmark on a package of card balances (est.). */
    public static final double SPREAD_CARDS = 0.0150;
    /** The rise in defaults on a loan whose risk the bank passes on whole, per unit of laxity (Keys et al. 2010, S20, the top of 10-25%, est.). */
    public static final double LAX_PD = 0.25;
    /** The rise in a bank's approvals per unit of laxity (est.). */
    public static final double LAX_VOLUME = 0.30;
    /** The months of defaults a buyer prices a package on (packages.py part 2, est.). */
    public static final int LEARN = 24;
    /** The months of defaults a buyer reads as its reference for what is usual (packages.py part 2, est.). */
    public static final int REFERENCE = 120;
    /** The multiple of its reference that recent defaults reach before buyers begin to buy less (packages.py part 2, est.). */
    public static final double PAY_LESS = 1.25;
    /** The multiple of its reference that recent defaults reach before buyers buy none (packages.py part 2, est.). */
    public static final double STAY_AWAY = 1.5;
    /** The least yearly default rate a reference is read as, so a city that has seen none does not divide by zero. */
    public static final double REFERENCE_FLOOR = 0.001;
    /** The share of a month's new loans of a kind the bank offers for sale (est., the study's "sells half" row). */
    public static final double OFFER_SHARE = 0.5;
    /** The share of its value the fund holds in insured packages by its rule (est.). */
    public static final double FUND_SHARE = 0.10;

    /** The bank's yearly servicing fee on a package of this kind. */
    static double servicing(Kind kind) {
        return kind == Kind.CARDS ? SERVICING_CARDS : SERVICING_MORTGAGE;
    }

    /** The share of a defaulted balance the buyer gets back: the city's guarantee makes an insured default a repayment at par. */
    static double recovery(Kind kind) {
        return switch (kind) {
            case INSURED -> 1.0;
            case UNINSURED -> RECOVERY;
            case CARDS -> CARD_RECOVERY;
        };
    }

    /** The yield a buyer asks over the benchmark on a package of this kind. */
    static double spread(Kind kind) {
        return switch (kind) {
            case INSURED -> SPREAD_INSURED;
            case UNINSURED -> SPREAD_UNINSURED;
            case CARDS -> SPREAD_CARDS;
        };
    }

    /** A package's monthly cash to the buyer, and the fall in its balance each month (what was repaid, prepaid and defaulted). */
    public record Flows(double[] cash, double[] principal) {}

    private static void need(boolean ok, String what, double value) {
        if (!ok) throw new IllegalArgumentException(what + " " + value);
    }

    private static void finiteNonNegative(String what, double value) {
        need(Double.isFinite(value) && value >= 0, what + " must be finite and not negative:", value);
    }

    /** The monthly rate that, compounded for twelve months, is a yearly one (packages.py smm). */
    static double smm(double cpr) {
        finiteNonNegative("rate", cpr);
        need(cpr <= 1, "rate must not pass 1:", cpr);
        return 1 - Math.pow(1 - cpr, 1.0 / 12);
    }

    /**
     * The buyer's monthly cash flows on a pool: interest net of servicing, scheduled principal, prepayment, and
     * what defaults recover; the same loop as packages.py cash_flows, in the same order. At the term's end what is
     * left renews off the pool and is paid to the buyer at par, in the last month's cash and principal.
     */
    static Flows cashFlows(double coupon, double servicing, int months, double cpr, double cdr, double recovery,
                           double balance, int amortization) {
        finiteNonNegative("coupon", coupon); finiteNonNegative("servicing", servicing);
        finiteNonNegative("recovery", recovery); finiteNonNegative("balance", balance);
        need(months >= 0, "months must not be negative:", months);
        need(amortization >= 0, "amortization must not be negative:", amortization);
        double r = coupon / 12;
        double s = smm(cpr), d = smm(cdr);
        double[] cash = new double[months], principal = new double[months];
        int t = 0;
        while (balance > 1e-6 && t < months) {
            int left = amortization - t;
            double sched;
            if (left <= 0) sched = balance;
            else if (r == 0) sched = balance / left;     // the limit of the line below as the rate goes to 0
            else sched = balance * r / (1 - Math.pow(1 + r, -left)) - balance * r;
            double defaulted = balance * d;
            double live = balance - defaulted;
            double interest = live * (coupon - servicing) / 12;
            double schedP = Math.min(live, sched * live / balance);
            double prepaid = (live - schedP) * s;
            cash[t] = interest + schedP + prepaid + defaulted * recovery;
            principal[t] = schedP + prepaid + defaulted;
            balance = live - schedP - prepaid;
            t++;
        }
        if (balance > 1e-6 && t > 0) { cash[t - 1] += balance; principal[t - 1] += balance; }   // the term's end: the balance renews off the pool
        if (t < months) {
            cash = java.util.Arrays.copyOf(cash, t); principal = java.util.Arrays.copyOf(principal, t);
        }
        return new Flows(cash, principal);
    }

    /** What a buyer asking this yearly yield pays for these monthly cash flows (packages.py price): each discounted by the month's yield. */
    static double price(double[] cash, double yearly) {
        finiteNonNegative("yield", yearly);
        double v = 1 / (1 + yearly / 12), sum = 0;
        for (int t = 0; t < cash.length; t++) {
            need(Double.isFinite(cash[t]) && cash[t] >= 0, "cash must be finite and not negative:", cash[t]);
            sum += cash[t] * Math.pow(v, t + 1);
        }
        return sum;
    }

    /** The months to a package's average dollar of principal (packages.py wal, in months); 0 where none is repaid. */
    static double averageLifeMonths(double[] principal) {
        double total = 0, weighted = 0;
        for (int t = 0; t < principal.length; t++) {
            need(Double.isFinite(principal[t]) && principal[t] >= 0, "principal must be finite and not negative:", principal[t]);
            total += principal[t]; weighted += (t + 1) * principal[t];
        }
        return total > 0 ? weighted / total : 0;
    }

    /**
     * The share of its usual offer the buyers will take: all of it while recent defaults are no more than
     * PAY_LESS over the reference, none from STAY_AWAY over it, and a straight line between (packages.py part 2).
     */
    static double appetite(double expect, double reference) {
        finiteNonNegative("expected defaults", expect); finiteNonNegative("reference", reference);
        return Math.max(0, Math.min(1, 1 - (expect / Math.max(reference, REFERENCE_FLOOR) - PAY_LESS) / (STAY_AWAY - PAY_LESS)));
    }

    /** The record of one sold package: who bought it, on what terms, and what has passed between since. */
    public static final class Sold {
        /** This package's number among the city's sold packages. */
        public int id;
        public Kind kind;
        public Buyer buyer;
        /** The HomeContracts id of the loans it was made of; -1 for cards. */
        public int contract = -1;
        /** The month it was lent and sold. */
        public int month;
        /** Its share of the contract's dollars first lent; for cards 0. */
        public double share;
        /** What the buyer paid, per 100 of balance. */
        public double price;
        /** The coupon when it was sold. */
        public double rate;
        /** The laxity it was lent at. */
        public double lax;
        /** The months until the bank buys it back at par. */
        public int termLeft;
        /** Its share times the city's dollars first lent on its contract, last month. */
        public double lent;
        /** What a dollar first lent owed, last month. */
        public double owes;
        /** Its performing balance now: lent x owes; for cards its share of the card book. */
        public double balance;
        /** Its claim on the home market's pool of loans for sale. */
        public double inMarket;
        /** The interest the buyer has been paid, over the package's life. */
        public double interest;
        /** The principal the buyer has been paid, over the package's life. */
        public double principal;
        /** The losses the buyer has borne, over the package's life. */
        public double losses;
        /** The servicing the bank has kept, over the package's life. */
        public double servicing;
        /** What the buyer paid for it, in dollars. */
        public double paid;

        /** A copy of this record, for a caller that changes the copy. */
        public Sold copy() {
            Sold c = new Sold();
            c.id = id; c.kind = kind; c.buyer = buyer; c.contract = contract; c.month = month; c.share = share;
            c.price = price; c.rate = rate; c.lax = lax; c.termLeft = termLeft;
            c.lent = lent; c.owes = owes; c.balance = balance; c.inMarket = inMarket;
            c.interest = interest; c.principal = principal; c.losses = losses; c.servicing = servicing; c.paid = paid;
            return c;
        }
    }
}
