package ham.citybuildersim;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        // The quote projects a standardized pool per 100 of face.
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
        /** The city's dollars first lent on its contract, as the last step left them: what the next step's reads are measured against. */
        public double cityLent;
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
            c.price = price; c.rate = rate; c.lax = lax; c.cityLent = cityLent; c.termLeft = termLeft;
            c.lent = lent; c.owes = owes; c.balance = balance; c.inMarket = inMarket;
            c.interest = interest; c.principal = principal; c.losses = losses; c.servicing = servicing; c.paid = paid;
            return c;
        }
    }

    /** The laxity a contract's loans were made at: the share of the kind's loans that had been sold when they were lent. */
    public static final class Lax {
        /** The uninsured contract's id and the month it was made in (an id is used again once every contract is repaid, so the month says which). */
        public int id, month;
        public double lambda;

        public Lax() {}
        Lax(int id, int month, double lambda) { this.id = id; this.month = month; this.lambda = lambda; }
    }

    /**
     * The bank's book of sold packages and what its buyers remember (LP1): the live packages, the months of new loans and of sales that
     * make a kind's laxity, the yearly default rates the buyers price on, what the home market held for sale as the last step left it, the
     * laxity of each uninsured contract, and the month's tallies. Plain public fields, for the save slice to read; month() is its step.
     * Arrays by kind are by Kind.ordinal(); those by "home kind" are the home market's (uninsured 0, insured 1).
     */
    public static final class Book {
        /** The months of new loans and of sales that a kind's laxity is read over. */
        public static final int YEAR = 12;
        /**
         * What is left of a package that is paid at par and dropped: under a cent of it (the audit's cent: the books are in thousands), of balance and of
         * claim on the market's pool, in founding money: settleUp divides it by the currency's unit, so a reform drops the same packages (DenominationCheck).
         */
        static final double CENT = MoneyAudit.CENT;
        /** The least a balance is read as, in founding money, so an empty book does not divide by zero. */
        static final double TINY = 1e-9;

        /** The packages the bank has sold and still has a claim on, oldest first. */
        public List<Sold> live = new ArrayList<>();
        /** The number the next package takes. */
        public int nextId;
        /** The month's new loans of each kind and what was sold of them, a ring of YEAR months at ringAt: the slot there holds the oldest month till the month's sale opens it (LP1). */
        public double[][] lentRing = new double[3][YEAR], soldRing = new double[3][YEAR];
        public int ringAt;
        /** The yearly default rate seen each month, a ring of REFERENCE months of each kind at cdrAt, and how many of them have been seen. */
        public double[][] cdrRing = new double[3][REFERENCE];
        public int[] cdrCount = new int[3];
        public int cdrAt;
        /** The loans the home market held for sale of each home kind (uninsured 0, insured 1), as the last step left them. */
        public double[] marketBefore = new double[2];
        /**
         * What a home destroyed between months settled for the pool (LP1), by home kind (uninsured 0, insured 1) and then: the contracts' loans it took in (the part the
         * owners paid off), the interest it collected past the arrears', and the loans it wrote off. HomeMarket.destroyed() adds to it; the next month's pool() reads it
         * with that month's own tallies and clears it, since the market's tallies are cleared at the top of that month.
         */
        public double[][] pending = new double[2][3];
        /** The laxity of every live uninsured contract made since this feature: pruned as the contract is repaid. */
        public List<Lax> laxity = new ArrayList<>();
        /** The balance-weighted laxity of the live uninsured contracts, as the last step struck it (by Kind.ordinal(); only UNINSURED is read). */
        public double[] bookLax = new double[3];
        /** The card book the last step left (what the households owed the bank on their cards): this month's interest, repayments and charge-offs are shared out over it. */
        public double cardBefore;
        /** The laxity of the card book: its balance-weighted laxity, as the last step struck it. */
        public double cardLax;

        /** The month's new loans of each kind, what was offered of them, its proceeds and its gain over their balance (cleared by startMonth()). */
        public double[] monthLent = new double[3], monthOffered = new double[3], monthProceeds = new double[3], monthGains = new double[3];
        /** ...what was sold of them to each buyer, and the last price a buyer paid, per 100 (kind, then buyer). */
        public double[][] monthSoldTo = new double[3][2], monthPrice = new double[3][2];
        /** ...and what each buyer was paid or paid by the packages: the gross interest, the servicing the bank kept of it, the principal, the losses borne, and what it bought for. */
        public double[] monthInterest = new double[2], monthServicing = new double[2], monthPrincipal = new double[2],
                monthLosses = new double[2], monthBought = new double[2];

        /** Forgets everything: a new city's. */
        public void reset() {
            live = new ArrayList<>(); nextId = 0;
            lentRing = new double[3][YEAR]; soldRing = new double[3][YEAR]; ringAt = 0;
            cdrRing = new double[3][REFERENCE]; cdrCount = new int[3]; cdrAt = 0;
            marketBefore = new double[2]; pending = new double[2][3]; laxity = new ArrayList<>(); bookLax = new double[3];
            cardBefore = 0; cardLax = 0;
            startMonth();
        }

        /** Scales every sum of money it keeps by a redenomination's factor, as the bank's own are (Bank.redenominate). */
        public void redenominate(double scale) {
            for (Sold p : live) {
                p.lent *= scale; p.cityLent *= scale; p.balance *= scale; p.inMarket *= scale; p.paid *= scale;
                p.interest *= scale; p.principal *= scale; p.losses *= scale; p.servicing *= scale;
            }
            for (double[] r : lentRing) for (int i = 0; i < r.length; i++) r[i] *= scale;
            for (double[] r : soldRing) for (int i = 0; i < r.length; i++) r[i] *= scale;
            for (int i = 0; i < marketBefore.length; i++) marketBefore[i] *= scale;
            for (double[] r : pending) for (int i = 0; i < r.length; i++) r[i] *= scale;
            cardBefore *= scale;
            for (double[] m : new double[][] {monthLent, monthOffered, monthProceeds, monthGains, monthInterest, monthServicing, monthPrincipal, monthLosses, monthBought})
                for (int i = 0; i < m.length; i++) m[i] *= scale;
            for (double[] m : monthSoldTo) for (int i = 0; i < m.length; i++) m[i] *= scale;
        }

        /** Clears the month's tallies, at the top of the month. */
        public void startMonth() {
            monthLent = new double[3]; monthOffered = new double[3]; monthProceeds = new double[3]; monthGains = new double[3];
            monthSoldTo = new double[3][2]; monthPrice = new double[3][2];
            monthInterest = new double[2]; monthServicing = new double[2]; monthPrincipal = new double[2];
            monthLosses = new double[2]; monthBought = new double[2];
        }

        /**
         * A deep copy of all of it, for the save (LP1; spec-credit-housing.md 2.9): the live packages, the rings and where they stand, the counts, the
         * market's pool as the last step left it and what a home destroyed since settled for it, the laxities, the card book before and its laxity, the next id, and the month's tallies, which a
         * screen reads a month on and which a flow cannot be rebuilt from. A caller that changes the copy changes nothing here.
         */
        public Book forSave() {
            Book c = new Book();
            for (Sold p : live) c.live.add(p.copy());
            c.nextId = nextId;
            c.lentRing = copy2(lentRing); c.soldRing = copy2(soldRing); c.ringAt = ringAt;
            c.cdrRing = copy2(cdrRing); c.cdrCount = cdrCount.clone(); c.cdrAt = cdrAt;
            c.marketBefore = marketBefore.clone(); c.pending = copy2(pending);
            for (Lax l : laxity) c.laxity.add(new Lax(l.id, l.month, l.lambda));
            c.bookLax = bookLax.clone(); c.cardBefore = cardBefore; c.cardLax = cardLax;
            c.monthLent = monthLent.clone(); c.monthOffered = monthOffered.clone(); c.monthProceeds = monthProceeds.clone(); c.monthGains = monthGains.clone();
            c.monthSoldTo = copy2(monthSoldTo); c.monthPrice = copy2(monthPrice);
            c.monthInterest = monthInterest.clone(); c.monthServicing = monthServicing.clone(); c.monthPrincipal = monthPrincipal.clone();
            c.monthLosses = monthLosses.clone(); c.monthBought = monthBought.clone();
            return c;
        }

        /**
         * Puts a saved book back, replacing this one: null (a save from before LP1) is reset(), an empty book. Checked whole first, and nothing
         * changes if any of it is refused: a figure that is not a number or is negative (a month's gain on a sale is the one that may be below
         * zero), a package with no kind or buyer, an id used twice or not below the next one, a ring's position off its ring. An array shorter or
         * longer than today's is read as far as it fits and the rest is zero, so a save made when a ring was another length still loads.
         */
        public void restore(Book saved) {
            if (saved == null) { reset(); return; }
            List<Sold> on = new ArrayList<>();
            java.util.Set<Integer> ids = new java.util.HashSet<>();
            for (Sold p : saved.live == null ? List.<Sold>of() : saved.live) {
                if (p == null) throw new IllegalArgumentException("A sold package is missing");
                if (p.kind == null || p.buyer == null) throw new IllegalArgumentException("Sold package " + p.id + " has no " + (p.kind == null ? "kind" : "buyer"));
                if (p.id < 0 || p.id >= saved.nextId || !ids.add(p.id)) throw new IllegalArgumentException("Sold package " + p.id + " is out of its order (next " + saved.nextId + ")");
                if (p.contract < -1 || p.month < 0) throw new IllegalArgumentException("Sold package " + p.id + " has contract " + p.contract + " and month " + p.month);   // termLeft runs below zero while the market still owes a claim
                double[] figures = {p.share, p.price, p.rate, p.lax, p.cityLent, p.lent, p.owes, p.balance, p.inMarket, p.interest, p.principal, p.losses, p.servicing, p.paid};
                for (double v : figures) if (!Double.isFinite(v) || v < 0) throw new IllegalArgumentException("Sold package " + p.id + " has " + v);
                on.add(p.copy());
            }
            if (saved.nextId < 0) throw new IllegalArgumentException("The next package number is " + saved.nextId);
            if (saved.ringAt < 0 || saved.ringAt >= YEAR) throw new IllegalArgumentException("The month ring stands at " + saved.ringAt);
            if (saved.cdrAt < 0 || saved.cdrAt >= REFERENCE) throw new IllegalArgumentException("The default-rate ring stands at " + saved.cdrAt);
            double[][] lent = fit2("lent ring", saved.lentRing, 3, YEAR, false), sold = fit2("sold ring", saved.soldRing, 3, YEAR, false);
            double[][] cdr = fit2("default-rate ring", saved.cdrRing, 3, REFERENCE, false);
            int[] seen = new int[3];
            for (int k = 0; k < 3; k++) {
                seen[k] = saved.cdrCount != null && k < saved.cdrCount.length ? saved.cdrCount[k] : 0;
                if (seen[k] < 0 || seen[k] > REFERENCE) throw new IllegalArgumentException("The default rate has been seen " + seen[k] + " months");
            }
            double[] before = fit("market before", saved.marketBefore, 2, false), bookLaxes = fit("book laxity", saved.bookLax, 3, false);
            double[][] destroyed = fit2("homes destroyed", saved.pending, 2, 3, false);          // LP1: a save from before it reads none
            if (!Double.isFinite(saved.cardBefore) || saved.cardBefore < 0 || !Double.isFinite(saved.cardLax) || saved.cardLax < 0)
                throw new IllegalArgumentException("The card book is " + saved.cardBefore + " at laxity " + saved.cardLax);
            List<Lax> lax = new ArrayList<>();
            for (Lax l : saved.laxity == null ? List.<Lax>of() : saved.laxity) {
                if (l == null) throw new IllegalArgumentException("A contract's laxity is missing");
                if (l.id < 0 || l.month < 0 || !Double.isFinite(l.lambda) || l.lambda < 0) throw new IllegalArgumentException("Contract " + l.id + " has laxity " + l.lambda + " from month " + l.month);
                lax.add(new Lax(l.id, l.month, l.lambda));
            }
            double[] mLent = fit("month's new loans", saved.monthLent, 3, false), mOffered = fit("month's offer", saved.monthOffered, 3, false);
            double[] mProceeds = fit("month's proceeds", saved.monthProceeds, 3, false), mGains = fit("month's gains", saved.monthGains, 3, true);
            double[][] mSoldTo = fit2("month's sales", saved.monthSoldTo, 3, 2, false), mPrice = fit2("month's prices", saved.monthPrice, 3, 2, false);
            double[] mInterest = fit("month's interest", saved.monthInterest, 2, false), mServicing = fit("month's servicing", saved.monthServicing, 2, false);
            double[] mPrincipal = fit("month's principal", saved.monthPrincipal, 2, false), mLosses = fit("month's losses", saved.monthLosses, 2, false);
            double[] mBought = fit("month's purchases", saved.monthBought, 2, false);
            live = on; nextId = saved.nextId;
            lentRing = lent; soldRing = sold; ringAt = saved.ringAt;
            cdrRing = cdr; cdrCount = seen; cdrAt = saved.cdrAt;
            marketBefore = before; pending = destroyed; laxity = lax; bookLax = bookLaxes;
            cardBefore = saved.cardBefore; cardLax = saved.cardLax;
            monthLent = mLent; monthOffered = mOffered; monthProceeds = mProceeds; monthGains = mGains;
            monthSoldTo = mSoldTo; monthPrice = mPrice;
            monthInterest = mInterest; monthServicing = mServicing; monthPrincipal = mPrincipal; monthLosses = mLosses; monthBought = mBought;
        }

        private static double[][] copy2(double[][] a) {
            double[][] c = new double[a.length][];
            for (int i = 0; i < a.length; i++) c[i] = a[i].clone();
            return c;
        }

        /** A new array of n figures: what a saved one holds as far as it fits (none: zeros), each of it a number, and not below zero unless it may be. */
        private static double[] fit(String what, double[] saved, int n, boolean mayBeNegative) {
            double[] out = new double[n];
            if (saved == null) return out;
            for (int i = 0; i < n && i < saved.length; i++) {
                if (!Double.isFinite(saved[i]) || !mayBeNegative && saved[i] < 0) throw new IllegalArgumentException("The " + what + " has " + saved[i]);
                out[i] = saved[i];
            }
            return out;
        }

        private static double[][] fit2(String what, double[][] saved, int rows, int cols, boolean mayBeNegative) {
            double[][] out = new double[rows][];
            for (int i = 0; i < rows; i++) out[i] = fit(what, saved != null && i < saved.length ? saved[i] : null, cols, mayBeNegative);
            return out;
        }

        /* ----- what it reads ----- */

        /** What the buyers have bought of a kind and the bank no longer holds: the live packages' balances and their claims on the market's pool. */
        public double soldBalance(Kind kind) {
            double s = 0;
            for (Sold p : live) if (p.kind == kind) s += p.balance + p.inMarket;
            return s;
        }

        /** What the buyers are still owed in all: the live packages' balances and their claims on the market's pool, of every kind. */
        public double soldBalanceAll() {
            double s = 0;
            for (Sold p : live) s += p.balance + p.inMarket;
            return s;
        }

        /**
         * LP1: the share of each live contract's loans of a home kind that the live packages own, indexed from contracts.first(insured) like HouseholdBalance.lentByContract():
         * each package's lent over the city's dollars first lent on its contract (as the last step left them), summed by contract and capped at 1; none for cards.
         */
        public double[] soldShares(Kind kind, HomeContracts contracts) {
            boolean insured = kind == Kind.INSURED;
            double[] out = new double[kind == Kind.CARDS ? 0 : contracts.of(insured).size()];
            int first = contracts.first(insured);
            for (Sold p : live) {
                if (p.kind != kind || !(p.cityLent > 0) || gone(contracts, p)) continue;
                int at = p.contract - first;
                if (at >= 0 && at < out.length) out[at] += p.lent / p.cityLent;
            }
            for (int i = 0; i < out.length; i++) out[i] = Math.min(1, out[i]);
            return out;
        }

        /** What a buyer holds, at par: its packages' balances and their claims on the market's pool. */
        public double heldBy(Buyer buyer) {
            double s = 0;
            for (Sold p : live) if (p.buyer == buyer) s += p.balance + p.inMarket;
            return s;
        }

        /** LP4: what a buyer holds of one kind, at par: those packages' balances and their claims on the market's pool. */
        public double heldBy(Buyer buyer, Kind kind) {
            double s = 0;
            for (Sold p : live) if (p.buyer == buyer && p.kind == kind) s += p.balance + p.inMarket;
            return s;
        }

        /**
         * LP4: the room the fund's rule has for insured packages, given the fund's value: FUND_SHARE of it less what the fund holds of every kind
         * (what its hand bought counts against it), never under nothing. The rule reads it at each contract's sale, and the Fund page reads it too.
         */
        public double fundRoom(double fundValue) {
            return Math.max(0, FUND_SHARE * fundValue - heldBy(Buyer.FUND));
        }

        /** The packages the bank still has a claim on, copies, oldest first. */
        public List<Sold> packages() {
            List<Sold> out = new ArrayList<>();
            for (Sold p : live) out.add(p.copy());
            return out;
        }

        /** The share of a kind's new loans that were sold over the last YEAR completed months (0 where none were made): the laxity the next loans are made at. */
        public double lambda(Kind kind) {
            double lent = 0, sold = 0;
            for (int m = 0; m < YEAR; m++) { lent += lentRing[kind.ordinal()][m]; sold += soldRing[kind.ordinal()][m]; }
            return lent > 0 ? sold / lent : 0;
        }

        /** The balance-weighted laxity of the uninsured loans on the books (city dollars first lent times what each owes) and of the card book, as the last step struck them; 0 for insured loans. */
        public double bookLaxity(Kind kind) {
            return kind == Kind.UNINSURED ? bookLax[kind.ordinal()] : kind == Kind.CARDS ? cardLax : 0;
        }

        /** The yearly default rate the buyers expect of a kind: the mean of the last LEARN months seen (fewer while fewer are seen), 0 where none. */
        public double expect(Kind kind) { return mean(kind, Math.min(LEARN, cdrCount[kind.ordinal()])); }

        /** The yearly default rate the buyers read as usual: the mean of every month in the ring, up to REFERENCE of them, 0 where none. */
        public double reference(Kind kind) { return mean(kind, cdrCount[kind.ordinal()]); }

        /** The share of its usual offer the buyers take of a kind: all of an insured one, and of any while LEARN months or fewer have been seen; else by what they expect against their reference. */
        public double appetite(Kind kind) {
            if (kind == Kind.INSURED || cdrCount[kind.ordinal()] <= LEARN) return 1;
            return LoanPackage.appetite(expect(kind), reference(kind));
        }

        /** The month's new loans of a kind: what the households were lent, net of what left them since. */
        public double lentMonth(Kind kind) { return monthLent[kind.ordinal()]; }
        /** What the bank offered for sale of the month's new loans of a kind: its share, less what it keeps, times the buyers' appetite. */
        public double offered(Kind kind) { return monthOffered[kind.ordinal()]; }
        /** What the month's sales of a kind brought in. */
        public double proceeds(Kind kind) { return monthProceeds[kind.ordinal()]; }
        /** What the month's sales of every kind brought in. */
        public double proceedsAll() { return monthProceeds[0] + monthProceeds[1] + monthProceeds[2]; }
        /** What the month's sales of a kind brought in over (or under) the balance they took off the bank's book. */
        public double gains(Kind kind) { return monthGains[kind.ordinal()]; }
        /** The balance sold of a kind to a buyer this month. */
        public double soldTo(Kind kind, Buyer buyer) { return monthSoldTo[kind.ordinal()][buyer.ordinal()]; }
        /** The last price per 100 a buyer paid for a kind this month (0 where it bought none). */
        public double lastPrice(Kind kind, Buyer buyer) { return monthPrice[kind.ordinal()][buyer.ordinal()]; }
        /** The loans' gross interest the bank passed to a buyer this month, before its servicing fee. */
        public double interestPaid(Buyer buyer) { return monthInterest[buyer.ordinal()]; }
        /** The servicing fee the bank kept of a buyer's interest this month. */
        public double servicingKept(Buyer buyer) { return monthServicing[buyer.ordinal()]; }
        /** The principal the bank passed to a buyer this month: scheduled, prepaid, the pool's, and what it bought back at par. */
        public double principalPaid(Buyer buyer) { return monthPrincipal[buyer.ordinal()]; }
        /** The losses a buyer bore this month. */
        public double lossesBorne(Buyer buyer) { return monthLosses[buyer.ordinal()]; }
        /** What a buyer paid for the month's packages. */
        public double boughtBy(Buyer buyer) { return monthBought[buyer.ordinal()]; }

        private double mean(Kind kind, int months) {
            if (months <= 0) return 0;
            double s = 0;
            for (int i = 1; i <= months; i++) s += cdrRing[kind.ordinal()][Math.floorMod(cdrAt - i, REFERENCE)];
            return s / months;
        }

        /** Notes a kind's yearly default rate for the month just ended. */
        private void observe(Kind kind, double rate) {
            int k = kind.ordinal();
            cdrRing[k][cdrAt] = Math.max(0, Math.min(1, rate));
            cdrCount[k] = Math.min(REFERENCE, cdrCount[k] + 1);
        }

        /* ----- the month ----- */

        /** The month's step, after the home market's (Game.startOfMonthUpdate): the pass-through, the pool's, the defaults seen, the new loans sold. */
        public void month(Game g) {
            HouseholdBalance hb = g.getHouseholdBalance();
            HomeContracts contracts = hb.homeContracts();
            HomeMarket market = g.getSectors().realEstate().homeMarket();
            double[][] cityLent = {hb.lentByContract(false), hb.lentByContract(true)};     // the home kinds' (uninsured 0, insured 1)
            double[][] paid = new double[2][4];                                            // by buyer: gross interest, servicing, principal, losses
            passThrough(contracts, cityLent, paid);                                        // a
            cardPassThrough(hb, paid);                                                     // a, the card packages'
            pool(market, paid);                                                            // b
            settleUp(g, paid);                                                             // c
            double tiny = g.getDenomination().money(TINY);
            observe(Kind.UNINSURED, 12 * market.defaults(false) / Math.max(hb.homeMortgageBalance(false) + market.defaults(false), tiny));      // d
            observe(Kind.INSURED, 12 * market.defaults(true) / Math.max(hb.homeMortgageBalance(true) + market.defaults(true), tiny));
            observe(Kind.CARDS, 12 * hb.getWrittenOff() / Math.max(cardBefore, tiny));    // the cards': the year's charge-off rate at this month's
            cdrAt = (cdrAt + 1) % REFERENCE;
            sell(g, contracts, cityLent);                                                  // e
            ringAt = (ringAt + 1) % YEAR;                                                  // LP1: the slot stands full till sell() opens it: every reader sees the YEAR completed months
        }

        /** LP1: opens the month's slot of a kind in the rings, once its lambda is read and before the month's first loan or sale is added to it. */
        private void openSlot(int k) { lentRing[k][ringAt] = 0; soldRing[k][ringAt] = 0; }

        /** What a buyer is owed of a package: tallied on the package and in the buyer's totals (interest, servicing, principal, losses). */
        private void owed(Sold p, double interest, double servicing, double principal, double losses, double[][] paid) {
            p.interest += interest; p.servicing += servicing; p.principal += principal; p.losses += losses;
            double[] t = paid[p.buyer.ordinal()];
            t[0] += interest; t[1] += servicing; t[2] += principal; t[3] += losses;
        }

        /** Whether a mortgage package's contract is repaid (or its id is another month's, used again once every contract is repaid). */
        private static boolean gone(HomeContracts contracts, Sold p) {
            HomeContracts.Contract c = contracts.get(p.kind == Kind.INSURED, p.contract);
            return c == null || c.month != p.month;
        }

        /** Step a: each package's month, read off its contract and the city's dollars still lent on it. */
        private void passThrough(HomeContracts contracts, double[][] cityLent, double[][] paid) {
            for (Sold p : live) {
                if (p.kind == Kind.CARDS) continue;                                       // cardPassThrough()'s
                boolean insured = p.kind == Kind.INSURED;
                HomeContracts.Contract c = contracts.get(insured, p.contract);
                double open = p.lent * p.owes;
                double interest = open * p.rate / 12, servicing = open * LoanPackage.servicing(p.kind) / 12, principal;
                if (c == null || c.month != p.month) {                                    // the contract is gone
                    double freed = contracts.freedOwes(insured, p.contract, p.month);
                    if (Double.isNaN(freed)) {                                            // repaid: its last payment paid it whole
                        principal = open;
                    } else {                                                              // LP1: freed while it owed (its last borrowers died or left): its loans are the market's pool's, as the kept = 0 branch's
                        principal = Math.max(0, p.lent * (p.owes - freed));               // ...the schedule's cut, as advance() made it
                        p.inMarket += p.lent * freed;                                     // ...and the rest a claim on the pool, borne as any other claim is
                    }
                    p.lent = p.balance = 0; p.owes = 0; p.cityLent = 0;
                } else {
                    int at = c.id - contracts.first(insured);
                    double now = at >= 0 && at < cityLent[insured ? 1 : 0].length ? cityLent[insured ? 1 : 0][at] : 0;
                    double kept = p.cityLent > 0 ? Math.min(1, now / p.cityLent) : 0;
                    principal = Math.max(0, p.lent * (p.owes - c.owes));
                    p.inMarket += p.lent * (1 - kept) * c.owes;                          // loans that left the contract are the market's pool's now
                    p.lent *= kept; p.owes = c.owes; p.cityLent = now; p.rate = c.rate;
                    p.balance = p.lent * p.owes;
                    p.termLeft--;
                    if (p.termLeft <= 0) { principal += p.balance; p.lent = p.balance = 0; }   // the term's end: the bank buys the performing loans back at par
                }
                owed(p, interest, servicing, principal, 0, paid);
            }
        }

        /**
         * Step a for the card packages: a package is a share of the card book (its balance over the book the last step left), paid that share of the
         * interest the households were charged and of what they repaid, and bearing that share of what was charged off. A card's interest is paid in
         * cash beside the balance, never added to it, and a repayment is principal only (Household.settle()): so the book is what it was, plus the
         * new credit and its fee, less what was repaid and what was written off; a package, holding none of the new credit, falls by the last two.
         * At the end of its term the bank buys the rest back at par.
         */
        private void cardPassThrough(HouseholdBalance hb, double[][] paid) {
            double charged = hb.totalInterest(), repaid = hb.totalRepaid(), written = hb.getWrittenOff();
            for (Sold p : live) {
                if (p.kind != Kind.CARDS) continue;
                double f = cardBefore > 0 ? Math.min(1, p.balance / cardBefore) : 0;
                double interest = f * charged, servicing = p.balance * SERVICING_CARDS / 12;
                double losses = Math.min(p.balance, f * written);
                double principal = Math.min(p.balance - losses, f * repaid);
                p.balance = Math.max(0, p.balance - principal - losses);
                p.termLeft--;
                if (p.termLeft <= 0) { principal += p.balance; p.balance = 0; }          // the term's end: the bank buys the rest back at par
                owed(p, interest, servicing, principal, losses, paid);
            }
        }

        /**
         * Adds what a home destroyed settled for the pool of a kind (HomeMarket.destroyed(), between months): the contracts' loans its owners paid off, the interest
         * past the arrears' and the loans it wrote off. The next pool() reads them with its month's own, for the market's tallies are cleared before it (LP1).
         */
        void destroyed(boolean insured, double intake, double interest, double writtenOff) {
            double[] to = pending[insured ? 1 : 0];
            to[0] += intake; to[1] += interest; to[2] += writtenOff;
        }

        /**
         * Step b: the home market's pool of loans for sale, by home kind: what it settled this month, shared among the claims on it. The pool is the contracts'
         * part of the loans for sale (LP1): the intake without the late principal (the bank advanced it to the holders on the schedule and is repaid it first),
         * what is left of it (contractLoans(), not cohortLoans()), and the interest collected past what the arrears owed. What a home destroyed since the last
         * step settled (pending: its owners' payments of the contracts' loans, the interest and the losses of the pool's own rows it burnt) is read as the month's
         * own intake, interest and losses, and is cleared whether or not there are claims on the pool.
         */
        private void pool(HomeMarket market, double[][] paid) {
            for (int ck = 0; ck < 2; ck++) {
                boolean insured = ck == 1;
                Kind kind = insured ? Kind.INSURED : Kind.UNINSURED;
                double[] destroyed = pending[ck];
                double before = marketBefore[ck] + market.intake(insured) + destroyed[0], now = market.contractLoans(insured), claims = 0;
                double interest = market.interestCollected(insured) + destroyed[1], written = market.writtenOff(insured) + destroyed[2];
                java.util.Arrays.fill(destroyed, 0);
                for (Sold p : live) if (p.kind == kind) claims += p.inMarket;
                if (before > 0 && claims > 0) {
                    double f = Math.min(1, claims / before);                              // their share of the pool
                    double settled = Math.max(0, before - now);
                    // An insured package's holders bear nothing (the NHA MBS guarantee): a shortfall the insurer pays comes back as principal, and one it
                    // does not (a home destroyed, a loan with no title) is the bank's, as issuer. An uninsured package's holders bear their share.
                    double lost = insured ? 0 : Math.min(settled, written);
                    for (Sold p : live) {
                        if (p.kind != kind || !(p.inMarket > 0)) continue;
                        double share = p.inMarket / claims * f;
                        p.inMarket = Math.max(0, p.inMarket - share * settled);
                        owed(p, share * interest, 0, share * (settled - lost), share * lost, paid);
                    }
                }
                marketBefore[ck] = now;
            }
        }

        /**
         * Step c: a package with under a cent on a loan and in the pool, past its term or on a repaid contract, is paid what is left at par and
         * dropped; then the pass-through is booked, by the bank and by each buyer.
         */
        private void settleUp(Game g, double[][] paid) {
            double cent = CENT / g.getDenomination().getUnit();
            HomeContracts contracts = g.getHouseholdBalance().homeContracts();
            for (java.util.Iterator<Sold> it = live.iterator(); it.hasNext(); ) {
                Sold p = it.next();
                if (p.kind == Kind.CARDS) {                                               // a card package ends with its balance or its term
                    if (p.balance < cent || p.termLeft <= 0) { owed(p, 0, 0, p.balance, 0, paid); it.remove(); }
                    continue;
                }
                if (p.balance >= cent || p.inMarket >= cent) continue;
                if (p.termLeft <= 0 || gone(contracts, p)) {
                    owed(p, 0, 0, p.balance + p.inMarket, 0, paid);
                    it.remove();
                }
            }
            double[] all = new double[4];
            for (int b = 0; b < 2; b++) {
                for (int i = 0; i < 4; i++) all[i] += paid[b][i];
                monthInterest[b] += paid[b][0]; monthServicing[b] += paid[b][1]; monthPrincipal[b] += paid[b][2]; monthLosses[b] += paid[b][3];
            }
            g.getBank().passToHolders(all[0], all[1], all[2], all[3]);
            double[] fund = paid[Buyer.FUND.ordinal()], abroad = paid[Buyer.ABROAD.ordinal()];
            g.getFund().receivePackages(fund[0] - fund[1], fund[2], fund[3]);
            g.getForeignAccounts().receivePackages(abroad[0] - abroad[1], abroad[2], abroad[3]);
        }

        /** Step e: the month's new loans of each mortgage kind, offered for sale at the buyers' prices; the laxity they were made at is noted. */
        private void sell(Game g, HomeContracts contracts, double[][] cityLent) {
            Bank bank = g.getBank();
            TreasuryFund fund = g.getFund();
            DebtManager debt = g.getDebtManager();
            YieldCurve city = debt.curve(), world = debt.worldCurveAt(debt.worldRate());
            boolean binds = Double.isFinite(bank.lendingGrowthLimit());                   // the capital rule: it sells below par to lend on
            for (Kind kind : new Kind[] {Kind.INSURED, Kind.UNINSURED}) {
                boolean insured = kind == Kind.INSURED;
                int k = kind.ordinal();
                double lax = lambda(kind), retain = insured ? 0 : bank.credit().retention();
                openSlot(k);
                double expect = insured ? 0 : expect(kind), appetite = appetite(kind);
                double[] lentOn = cityLent[insured ? 1 : 0];
                for (HomeContracts.Contract c : contracts.of(insured)) {
                    if (c.month != g.getMonth() || c.left != c.amortization) continue;
                    int at = c.id - contracts.first(insured);
                    double lent = at >= 0 && at < lentOn.length ? lentOn[at] : 0;
                    if (!(lent > 0)) continue;
                    double loans = lent * c.owes;
                    lentRing[k][ringAt] += loans; monthLent[k] += loans;
                    if (!insured) noteLax(c, lax);
                    double offer = OFFER_SHARE * (1 - retain) * appetite * loans;
                    monthOffered[k] += offer;
                    if (!(offer > 0)) continue;
                    Flows flows = cashFlows(c.rate, servicing(kind), c.term, PREPAY_CPR, expect, recovery(kind), 100, c.left);
                    if (flows.cash().length == 0) continue;
                    int wal = (int) Math.round(averageLifeMonths(flows.principal()));
                    double priceFund = bid(flows.cash(), city.zero(wal) + spread(kind)), priceAbroad = bid(flows.cash(), world.zero(wal) + spread(kind));
                    double left = offer;
                    if (priceFund > 0 && left > 0 && (priceFund >= 100 || binds)) {       // the fund's hand: the player's order, where the bank sells at all
                        double cost = left * priceFund / 100;
                        double spend = fund.takePackageOrder(kind, cost);
                        // R3b-R: a fully paid offer keeps its face with that buyer, without a cash-to-face round trip.
                        left -= place(g, kind, Buyer.FUND, c, lent, spend > 0 && spend >= cost ? left : Math.min(left, spend * 100 / priceFund), priceFund, lax);
                    }
                    if (insured && priceFund > 0 && left > 0 && (priceFund >= 100 || binds)) {   // ...then its rule, within its share of its value and its cash
                        double room = fundRoom(g.fundValue());
                        double piece = Math.min(left, Math.min(room, fund.cashForTheRule() * 100 / priceFund));
                        left -= place(g, kind, Buyer.FUND, c, lent, piece, priceFund, lax);
                    }
                    if (priceAbroad > 0 && left > 0 && (priceAbroad >= 100 || binds))        // ...and abroad takes the rest
                        place(g, kind, Buyer.ABROAD, c, lent, left, priceAbroad, lax);
                }
            }
            sellCards(g, g.getHouseholdBalance(), city, world, binds);
            fund.dropPackageOrder();                                                       // an order is for the month it was made in
            pruneLax(contracts);
            bookLax[Kind.UNINSURED.ordinal()] = weighLax(contracts, cityLent[0]);
        }

        /**
         * The month's new card credit, offered for sale: the same share, retention and buyers' appetite as the uninsured mortgages', at the price of
         * the book's own yield (its interest over the book the last step left, or the card's posted rate before there is one), to the fund by its hand
         * only (its rule buys insured packages alone) and abroad for the rest, at par or better or where the capital rule binds. Then the laxity of the
         * book is struck: what was left of the old book at the laxity it had, and the new credit at the laxity it was made at.
         */
        private void sellCards(Game g, HouseholdBalance hb, YieldCurve city, YieldCurve world, boolean binds) {
            Bank bank = g.getBank();
            TreasuryFund fund = g.getFund();
            int k = Kind.CARDS.ordinal();
            double lax = lambda(Kind.CARDS), added = hb.totalBorrowed(), book = hb.bookOwed();
            openSlot(k);
            lentRing[k][ringAt] += added; monthLent[k] += added;
            double offer = OFFER_SHARE * (1 - bank.credit().retention()) * appetite(Kind.CARDS) * added;
            monthOffered[k] += offer;
            if (offer > 0) {
                double rate = cardBefore > 0 ? 12 * hb.totalInterest() / cardBefore : bank.cardRate(g.getDebtManager().getPolicyRate());
                Flows flows = cashFlows(rate, SERVICING_CARDS, CARD_LIFE, CARD_CPR, expect(Kind.CARDS), CARD_RECOVERY, 100, CARD_AMORTIZATION);
                if (flows.cash().length > 0) {
                    int wal = (int) Math.round(averageLifeMonths(flows.principal()));
                    double priceFund = bid(flows.cash(), city.zero(wal) + SPREAD_CARDS), priceAbroad = bid(flows.cash(), world.zero(wal) + SPREAD_CARDS);
                    double left = offer;
                    if (priceFund > 0 && (priceFund >= 100 || binds)) {                   // the fund's hand only: the player's order
                        double cost = left * priceFund / 100;
                        double spend = fund.takePackageOrder(Kind.CARDS, cost);
                        left -= placeCards(g, Buyer.FUND, spend > 0 && spend >= cost ? left : Math.min(left, spend * 100 / priceFund), priceFund, rate, lax);
                    }
                    if (priceAbroad > 0 && left > 0 && (priceAbroad >= 100 || binds))     // ...and abroad takes the rest
                        placeCards(g, Buyer.ABROAD, left, priceAbroad, rate, lax);
                }
            }
            double kept = Math.max(0, cardBefore - hb.totalRepaid() - hb.getWrittenOff());   // what is left of the old book
            cardLax = Math.max(0, Math.min(1, (cardLax * kept + lax * added) / Math.max(book, g.getDenomination().money(TINY))));
            cardBefore = book;
        }

        /**
         * What a buyer pays per 100 at its yield: the price, a negative curve read as no negative yield; nothing (no bid) where its curve is not
         * a figure, as the city's is in a month whose treasury's cash was not one (CapitalFlowCheck), so the month sells to the other buyer or not at all.
         */
        private static double bid(double[] cash, double yearly) {
            return Double.isFinite(yearly) ? price(cash, Math.max(0, yearly)) : 0;
        }

        /** Sells a piece of a contract's loans (a balance) to a buyer at a price per 100, books it, and returns the balance sold. */
        private double place(Game g, Kind kind, Buyer buyer, HomeContracts.Contract c, double cityLent, double piece, double price, double lax) {
            if (!(piece > 0) || !(c.owes > 0)) return 0;
            Sold s = new Sold();
            s.id = nextId++; s.kind = kind; s.buyer = buyer; s.contract = c.id; s.month = c.month;
            s.lent = piece / c.owes; s.cityLent = cityLent; s.share = s.lent / cityLent;
            s.owes = c.owes; s.balance = piece; s.rate = c.rate; s.termLeft = c.term; s.lax = lax;
            s.price = price; s.paid = piece * price / 100;
            return enter(g, s);
        }

        /** Sells a piece of the card book (a balance) to a buyer at a price per 100: a package of no contract, no share and no loans of its own, which lasts CARD_LIFE months. */
        private double placeCards(Game g, Buyer buyer, double piece, double price, double rate, double lax) {
            if (!(piece > 0)) return 0;
            Sold s = new Sold();
            s.id = nextId++; s.kind = Kind.CARDS; s.buyer = buyer; s.contract = -1; s.month = g.getMonth();
            s.balance = piece; s.rate = rate; s.termLeft = CARD_LIFE; s.lax = lax;
            s.price = price; s.paid = piece * price / 100;
            return enter(g, s);
        }

        /** Books a package just made up: it is live, the bank's book and the buyer's holdings take it, and the month's tallies note the sale; returns the balance sold. */
        private double enter(Game g, Sold s) {
            live.add(s);
            g.getBank().sellPackage(s.kind, s.balance, s.paid);
            if (s.buyer == Buyer.FUND) g.getFund().buyPackages(s.paid); else g.getForeignAccounts().buyPackages(s.paid);
            int k = s.kind.ordinal(), b = s.buyer.ordinal();
            soldRing[k][ringAt] += s.balance; monthSoldTo[k][b] += s.balance;
            monthProceeds[k] += s.paid; monthGains[k] += s.paid - s.balance; monthBought[b] += s.paid; monthPrice[k][b] = s.price;
            return s.balance;
        }

        /** Notes the laxity an uninsured contract was made at, once. */
        private void noteLax(HomeContracts.Contract c, double lambda) {
            for (Lax l : laxity) if (l.id == c.id && l.month == c.month) return;
            laxity.add(new Lax(c.id, c.month, lambda));
        }

        /** Drops the laxity of the contracts that are repaid. */
        private void pruneLax(HomeContracts contracts) {
            laxity.removeIf(l -> {
                HomeContracts.Contract c = contracts.get(false, l.id);
                return c == null || c.month != l.month;
            });
        }

        /**
         * What each live uninsured contract's loans default at, as a multiple of the base rate, from contracts.first(false): 1 + LAX_PD times the laxity it was
         * made at, 0 where none was noted (LP1: each contract's is taken when it was lent, not the book's balance-weighted figure, which a new prudent loan would lower).
         */
        double[] laxTilt(HomeContracts contracts) {
            Map<Integer, Lax> byId = new HashMap<>();
            for (Lax l : laxity) byId.put(l.id, l);
            List<HomeContracts.Contract> live = contracts.of(false);
            double[] tilt = new double[live.size()];
            for (int i = 0; i < tilt.length; i++) {
                HomeContracts.Contract c = live.get(i);
                Lax l = byId.get(c.id);
                tilt[i] = 1 + LAX_PD * (l != null && l.month == c.month ? l.lambda : 0);
            }
            return tilt;
        }

        /** The laxity of the live uninsured contracts weighted by what is owed on each (city dollars first lent times what a dollar owes); a contract made before it was noted counts at none. */
        double weighLax(HomeContracts contracts, double[] lentOn) {
            Map<Integer, Lax> byId = new HashMap<>();
            for (Lax l : laxity) byId.put(l.id, l);
            double weight = 0, sum = 0;
            for (HomeContracts.Contract c : contracts.of(false)) {
                int at = c.id - contracts.first(false);
                double w = at >= 0 && at < lentOn.length ? lentOn[at] * c.owes : 0;
                Lax l = byId.get(c.id);
                weight += w;
                if (l != null && l.month == c.month) sum += w * l.lambda;
            }
            return weight > 0 ? sum / weight : 0;
        }
    }
}
