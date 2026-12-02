package ham.citybuildersim;

/**
 * The city's paper sold at auction: the bidders, each by its own rule in the
 * game, and the one yield that clears them.
 *
 * WHY: until CD2 the households took a share at the quoted rate and the bank
 * took the rest by construction, whatever its room; nobody could say what an
 * issue cost to sell. Here the city names what it offers and the highest yield
 * it will take, every bidder bids by the rule it already follows elsewhere in
 * the game, and the sale clears at ONE yield (D5) - the lowest at which the
 * bids cover the issue. The difference between that yield and fair is the cost
 * of selling, and it is a figure the screen can show before the button.
 *
 * This class is the game's version of the study's auction function in
 * docs/studies/city-debt/debt-model.py (spec-city-debt.md, section 4): pure,
 * no Game, handed a snapshot of the bidders and the ask. The caller works out
 * what the snapshot holds (the bank's room over Bank.RISK_CITY, the curve's
 * fair yield with the issue on the books); nothing else in the game computes a
 * clearing yield, and the screen's chart of the bids reads bidsAt() on a grid
 * of yields so it draws the arithmetic that clears, not a copy of it.
 */
public final class Auction {

    private Auction() { }

    /* =====================================================================
       THE DIALS (spec-city-debt.md, section 9)
       ===================================================================== */

    /** The default highest yield the city takes over fair at its own auction: one point (D27, Jerus's to move). */
    public static final double MAX_TAIL = .01;

    /** A new bond line's coupon is the clearing yield rounded DOWN to this, an eighth of a point, so the paper sells near par (D2). */
    public static final double COUPON_STEP = .00125;

    /** A bond line takes reopenings while it has this share of its term left, nine tenths (D14). */
    public static final double BENCHMARK_LIFE = .9;

    /** The terms a bill is sold at, in months (D3). Bond terms live on LongTermBond.MATURITIES. */
    public static final int[] BILL_MONTHS = {1, 3, 6, 12};

    /** The terms an amortizing bond is sold at, in years (D3). */
    public static final int[] AMORTIZING_YEARS = {5, 10, 15, 20, 25, 30};

    /** How close the bisection finds the stop, in yield: a hundredth of a basis point is 1e-6, this is a tenth of that. */
    public static final double STOP_TOLERANCE = 1e-7;

    /** The bisection halves a gap of under a unit of yield to STOP_TOLERANCE in a few dozen steps; this is the belt over the braces. */
    private static final int MAX_STEPS = 200;

    /**
     * The most of the households' savings past their cushion that one issue of the city's paper takes at its auction: a
     * quarter (ASH4-A; Jerus, 2026-11-29, "Yes cap for now", so a later batch may restate it), in money. D32's fifth of
     * the issue per point of spread bids under it (householdsAt()). A business's bond at issue has no such cap
     * (BondMarket's households(); whether it should is ASH4-B's).
     */
    public static final double MAX_SPARE_IN_ONE_ISSUE = .25;

    /**
     * The width of the yields over which the households' dearest price is bounded for paper whose coupon moves with the
     * stop itself, an amortizing bond and a floater: a sixty-fourth of a point, an eighth of COUPON_STEP. Each band's
     * bound is its top's coupon priced at its bottom, so it overstates the price by about this times the paper's
     * annuity, a tenth of a percent on a 20-year amortizing bond (REV-ASH4-A; IssueCapCheck 6 prints it on ASH4's town).
     */
    public static final double DEAREST_BAND = COUPON_STEP / 8;

    /* =====================================================================
       WHAT IS SOLD, WHO BIDS, WHAT COMES OUT
       ===================================================================== */

    /**
     * The kind of paper: a discount bill, a bullet bond with a monthly coupon, or an amortizing bond - and,
     * at the end since CD5, the floating-rate note (a margin over the policy rate) and the inflation-linked
     * bond (a real coupon on an indexed principal), whose ask carries the coupon that prices them at 100
     * (Ask.fairCoupon()) and their payments per 100 of face (Ask.schedule()).
     */
    public enum Kind { BILL, BOND, AMORTIZING, FLOATING, LINKED }

    /** How a cap on the yield is read: as a tail over fair, as a yield, or not at all. */
    public enum Mode { TAIL, YIELD, FILL }

    /**
     * The highest yield the city will take (D20, D27): a tail over fair
     * (fair is known only when the sale runs, so the tail is stored and
     * resolved then), a named yield, or no highest yield at all (Fill it,
     * Jerus, 2026-10-12: "increased yield if you allow for it to get fully
     * filled"). {@code value} is the tail for TAIL, the yield for YIELD and
     * NaN for FILL; the screen reads {@code mode} to say which it is.
     */
    public record Cap(Mode mode, double value) {

        /** The default: fair plus MAX_TAIL. */
        public static final Cap DEFAULT = tail(MAX_TAIL);

        /** No highest yield: the stop rises until the bids cover the issue, or no rule bids more. */
        public static final Cap FILL = new Cap(Mode.FILL, Double.NaN);

        /** Fair plus this much, whatever fair is when the sale runs. */
        public static Cap tail(double overFair) {
            return new Cap(Mode.TAIL, Math.max(0, overFair));
        }

        /** This yield, and never under fair. */
        public static Cap at(double yield) {
            return new Cap(Mode.YIELD, yield);
        }

        /** True for Fill it. */
        public boolean fill() {
            return mode == Mode.FILL;
        }
    }

    /**
     * The bidders as they stand when the sale runs. Every figure is the
     * caller's, read from the model; this class holds none of the city.
     *
     * @param depositRate    what the bank pays savers, a year
     * @param worldRate      the world's own price of money
     * @param countryPremium what the world charges this city for its risk
     * @param householdSpare households' savings past their cushion, money
     * @param firmsIdle      the businesses' money with nothing owed against it: tills plus what is abroad (OutwardInvestment's wealth)
     * @param firmsHeld      the city's paper the businesses already hold, face
     * @param worldStock     hot money in the city now, money
     * @param worldPanicking true while the world is in a run: it bids nothing
     * @param monthlyGdp     a month of the city's output
     * @param bankRoomFace   the face the bank may still hold: its room over Bank.RISK_CITY, the caller's
     * @param bankExtra      the yield over fair the bank needs for its funding past the floor the curve carries; nothing usually
     * @param spareInOneIssue the share of householdSpare this one issue may take: MAX_SPARE_IN_ONE_ISSUE, which the
     *                        constructor without it gives; 1 is the households' rule before ASH4-A, which a harness reads
     *                        beside it (IssueCapCheck)
     */
    public record Bidders(double depositRate, double worldRate, double countryPremium,
                          double householdSpare, double firmsIdle, double firmsHeld,
                          double worldStock, boolean worldPanicking, double monthlyGdp,
                          double bankRoomFace, double bankExtra, double spareInOneIssue) {

        /** The bidders as the game reads them: one issue takes at most MAX_SPARE_IN_ONE_ISSUE of the households' spare. */
        public Bidders(double depositRate, double worldRate, double countryPremium,
                       double householdSpare, double firmsIdle, double firmsHeld,
                       double worldStock, boolean worldPanicking, double monthlyGdp,
                       double bankRoomFace, double bankExtra) {
            this(depositRate, worldRate, countryPremium, householdSpare, firmsIdle, firmsHeld, worldStock,
                    worldPanicking, monthlyGdp, bankRoomFace, bankExtra, MAX_SPARE_IN_ONE_ISSUE);
        }

        /** The same bidders, the households' spare in one issue at this share (1: their rule before ASH4-A). */
        public Bidders withSpareInOneIssue(double share) {
            return new Bidders(depositRate, worldRate, countryPremium, householdSpare, firmsIdle, firmsHeld, worldStock,
                    worldPanicking, monthlyGdp, bankRoomFace, bankExtra, share);
        }

        /** An empty city: nobody has anything to bid with. */
        public static Bidders none() {
            return new Bidders(0, 0, 0, 0, 0, 0, 0, false, 0, 0, 0);
        }
    }

    /**
     * What a schedule is worth at the sale, per 100 of face, given the tail the
     * sale cleared at - the stop over fair, in yield. The game hands one that
     * prices on the city's curve (YieldCurve.pvAtSpread()), so a sale with no
     * tail is worth exactly what the buyback will value it at and the tail is
     * a spread over the curve; without one the sale prices at the one flat
     * yield of the stop.
     *
     * WHY (CD2, slice 3's finding): priced at one flat yield, the schedule of a
     * bond whose coupon was rounded down to an eighth was worth more at the
     * sale than DebtManager.marketValue() values it on an upward curve, and a
     * round trip netted the city money on a big enough issue - the fee is
     * fixed and the gain is not. Priced on the curve, the round trip loses
     * the fee and the tail, as it should.
     */
    public interface Pricer {
        double per100(double[] flowsPer100, double tail);

        /**
         * The least of the rates it discounts the first `months` months at with no tail (AP10): a tail is added to every one
         * of them. NaN for a pricer that cannot say (a tree's, a fixture's), whose dearest price is then always read.
         */
        default double leastRate(int months) { return Double.NaN; }
    }

    /**
     * A schedule per 100 of face as a function of the coupon the sale sets (CD5): what a floating-rate note
     * or an inflation-linked bond pays on the paths the market expects, which depends on the margin or the
     * real coupon and is not a bullet. The game hands one built on the curve's paths (Game.runAuction()).
     */
    public interface Schedule {
        double[] per100(double coupon);
    }

    /**
     * What is for sale.
     *
     * @param kind       bill, bond, amortizing, floating-rate note or inflation-linked bond
     * @param months     the term in months (an amortizing bond's is its years times twelve)
     * @param face       the face on offer
     * @param fair       the curve's fair yield for this paper with the issue on the books, the caller's
     * @param lineCoupon NaN for a new line; the line's own coupon for a reopening
     * @param fee        the fixed cost of a sale, money
     * @param pricer     how the schedule is priced at the sale; null prices it at the stop, one flat yield (a pure fixture's)
     * @param fairCoupon the coupon that prices the paper at 100 on the curve with no tail (CD5): a floater's margin,
     *                   a linker's real coupon; NaN for the older kinds
     * @param schedule   the paper's payments per 100 of face as a function of its coupon (CD5): a floater's and a
     *                   linker's; null for the older kinds, which are a bullet or the amortizing shape
     */
    public record Ask(Kind kind, int months, double face, double fair, double lineCoupon, double fee, Pricer pricer,
                      double fairCoupon, Schedule schedule) {

        /** An ask of the older kinds, priced as the caller says: no fair coupon, no schedule of its own (a bullet or the amortizing shape). */
        public Ask(Kind kind, int months, double face, double fair, double lineCoupon, double fee, Pricer pricer) {
            this(kind, months, face, fair, lineCoupon, fee, pricer, Double.NaN, null);
        }

        /** An ask priced at one flat yield, the stop: the fixture's. */
        public Ask(Kind kind, int months, double face, double fair, double lineCoupon, double fee) {
            this(kind, months, face, fair, lineCoupon, fee, null);
        }

        /**
         * Two asks are the same ask when they offer the same paper at the same
         * fair yield and fee. The pricer and the schedule are HOW it is priced
         * and paid, a fresh function each time the game builds an ask, so they
         * are left out: a DebtQuote quoted twice on the same city is equal to
         * itself (MapCheck 14 holds the land office's card to that). The fair
         * coupon is a figure and is in it.
         */
        @Override
        public boolean equals(Object o) {
            return o instanceof Ask x && kind == x.kind && months == x.months
                    && Double.compare(face, x.face) == 0 && Double.compare(fair, x.fair) == 0
                    && Double.compare(lineCoupon, x.lineCoupon) == 0 && Double.compare(fee, x.fee) == 0
                    && Double.compare(fairCoupon, x.fairCoupon) == 0;
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(kind, months, face, fair, lineCoupon, fee, fairCoupon);
        }

        /** True when this opens a line rather than reopens one. */
        public boolean isNewLine() {
            return Double.isNaN(lineCoupon);
        }

        /** The term in whole years, an amortizing bond's slices. */
        public int years() {
            return months / 12;
        }
    }

    /** What each bidder takes: face in every field. */
    public record Fill(double households, double firms, double world, double bank) {

        /** The four together. */
        public double total() {
            return households + firms + world + bank;
        }
    }

    /**
     * The sale: the one stop, what it cost, what was sold and who took it.
     *
     * @param ask         what was offered
     * @param cap         the highest yield the city allowed
     * @param ceiling     that cap as a yield: never under fair
     * @param stop        the clearing yield, at which everyone is filled (D5)
     * @param tail        the stop over fair
     * @param cover       what was bid up to the ceiling, each bidder at most the issue, over the issue
     * @param sold        the face sold: the whole issue, or what was bid at the ceiling when that fell short
     * @param shortSale   true when the bids did not reach the issue at the ceiling
     * @param coupon      the coupon the paper carries: 0 for a bill; a floating-rate note's margin over the policy rate (it may be nothing or below); a linked bond's real coupon
     * @param pricePer100 the paper's value per 100 of face at the stop: one flat yield, or on the curve with the tail as a spread when the ask carries a pricer
     * @param proceeds    price over 100 times the face sold, less the fee; nothing when nothing sold
     * @param fills       who took the face sold
     */
    public record Result(Ask ask, Cap cap, double ceiling, double stop, double tail, double cover,
                         double sold, boolean shortSale, double coupon, double pricePer100,
                         double proceeds, Fill fills) {

        /** True when nothing was offered. */
        public boolean isEmpty() {
            return ask.face() <= 0;
        }

        /** The face the city asked for and did not get. */
        public double shortBy() {
            return ask.face() - sold;
        }

        /** A bill's discount rate, (100 - price) / 100 over the year: NaN for paper that is not a bill. */
        public double discountRate() {
            if (ask.kind() != Kind.BILL || ask.months() <= 0) return Double.NaN;
            return (100 - pricePer100) / 100 * 12 / ask.months();
        }
    }

    /* =====================================================================
       THE BIDDERS' RULES, each the rule the game already follows

       They are public so the screen's chart and the harness read the same
       arithmetic. Each is a bid at a yield y; every one is non-decreasing in
       y, which is what lets run() find the stop by bisection.
       ===================================================================== */

    /**
     * The households (D32, Jerus, 2026-10-20): HouseholdBalance's rule at the
     * auction's own yield - HOUSEHOLD_PAPER_APPETITE of the issue for each
     * unit of yield over the deposit rate - out of savings past the cushion
     * and never more than the issue. No half-of-the-issue cap: D32 removed it.
     * Since ASH4-A one issue takes at most MAX_SPARE_IN_ONE_ISSUE of that
     * spare (Bidders.spareInOneIssue()). WHY: ASH4's mended cushion left the
     * owner families, who hold most of the deposits, putting 94% of their
     * balance into one large 30-year issue in a month (docs/queue/ASH4-A.md).
     * This is the rule for paper that sells at par or under, where a unit of
     * face costs at most a unit of money; householdsAt(y, b, ask) reads the
     * cap in money for paper that sells over par.
     */
    public static double householdsAt(double y, Bidders b, double face) {
        return householdsAt(y, b, face, 1);
    }

    /**
     * The households' bid for this paper at y: the rule above with the cap
     * read in money, not face (REV-ASH4-A). The settle charges a unit of face
     * at the price, so a reopening sold at 1.20 a unit would have taken 30%
     * of the spare under a cap of a quarter in face; here the cap in face is
     * the spare's share over what a unit of face may cost them at y
     * (dearestPerFaceAt()), read over the default cap's yields. The bid a
     * sale clears on is householdsAt(y, b, a, cap), over its own.
     */
    public static double householdsAt(double y, Bidders b, Ask a) {
        return householdsAt(y, b, a, Cap.DEFAULT);
    }

    /** ...for a sale under this cap: the dearest a unit of face may cost read up to its ceiling (and to y, past it). */
    public static double householdsAt(double y, Bidders b, Ask a, Cap cap) {
        return householdsAt(y, b, a, Dearest.of(a, Math.max(y, ceilingOf(cap, a, b))));
    }

    /** ...a unit of face costing what this reading of the dearest price says at y. */
    private static double householdsAt(double y, Bidders b, Ask a, Dearest dearest) {
        // Paper is priced only where the cap can bind on it: a bid of nothing stays nothing at any price.
        boolean priced = b.householdSpare() * b.spareInOneIssue() > 0 && y > Math.max(0, b.depositRate());
        return householdsAt(y, b, a.face(), priced ? dearest.at(y) : 1);
    }

    /** D32's bid out of the spare's share in one issue, that share in face at this much money a unit of face. */
    private static double householdsAt(double y, Bidders b, double face, double cashPerFace) {
        double want = HouseholdBalance.HOUSEHOLD_PAPER_APPETITE
                * Math.max(0, y - Math.max(0, b.depositRate())) * face;
        return Math.max(0, Math.min(Math.min(want, b.householdSpare() * b.spareInOneIssue() / cashPerFace), face));
    }

    /**
     * What a unit of face may cost the households at yield y, as their bid
     * reads it (REV-ASH4-A): the dearest price per 100, over 100 and never
     * under 1, that the sale could strike at y or at any stop above it up to
     * the ceiling. A household that limits what it spends names its face from
     * the dearest price it could pay, as a non-competitive bidder at a
     * Treasury auction names a face amount and pays the stop's price
     * (TreasuryDirect). It never rises with y, so the bid never falls with it,
     * as the stop's bisection needs; and at the stop it is at least the price
     * struck there, so what the households pay is at most their share.
     *
     * Paper whose payments are fixed before the sale - a reopening keeps its
     * line's coupon (a reopened issue sells at the market's price, often over
     * par: TreasuryDirect, "Reopenings"), a bill pays none - costs its price
     * at y itself, which falls as y rises. Paper whose coupon the sale sets
     * from the stop is read off the Dearest table: on a curve a new line can
     * sell a little over par at its stop (a new 50-year line at 1.008 a unit
     * at fair plus MAX_TAIL on ASH4's town, IssueCapCheck 6).
     */
    public static double dearestPerFaceAt(double y, Ask a, double ceiling) {
        return Dearest.of(a, Math.max(y, ceiling)).at(y);
    }

    /**
     * THE DEAREST A UNIT OF FACE MAY COST (REV-ASH4-A). For paper whose
     * payments are fixed, its price at the yield itself. For paper whose
     * coupon the sale sets, the yields from fair to the ceiling are cut into
     * bands, each band's dearest price bounded from above, and a yield reads
     * the dearest of its own band and every band above it. A new bond line's
     * and a linker's bands are the coupon's own steps: within one the coupon
     * is fixed and the price falls with the yield, so the band's dearest is
     * its coupon priced at its bottom, exactly. An amortizing bond's and a
     * floater's coupon moves with the stop, so each DEAREST_BAND-wide band is
     * bounded by its top's coupon priced at its bottom (the price rises with
     * the coupon and falls with the yield). WHY a table and not a second sale:
     * a new line's price does not fall with the yield across its coupon's
     * steps, so read at the bid's own yield the bid would not be monotone;
     * REV-ASH4-A's short look found the re-sale at the stop's price it first
     * took (32 passes at most) overstated the stop within one coupon step and
     * invented a short sale past its last pass.
     */
    static final class Dearest {

        /** The least rate a price bound is drawn from, a year (dearestBound()): under it, or under nothing, the price is read. */
        private static final double LEAST_BOUND = 1e-4;

        /** Sales whose dearest price was never read, the cap in money over the whole issue at any of them: HeldQuotesCheck's count, never a time. */
        static final java.util.concurrent.atomic.LongAdder UNREAD = new java.util.concurrent.atomic.LongAdder();

        /** Paper read in face, a unit of it costing 1 at any yield: main's rule (runInFace()). */
        static final Dearest IN_FACE = new Dearest(null, null, null);

        private final Ask ask;
        /** Each band's lowest yield, ascending; null for paper whose payments are fixed. */
        private final double[] from;
        /** The dearest per face over that band and every band above it, never under 1. */
        private final double[] most;

        private Dearest(Ask ask, double[] from, double[] most) {
            this.ask = ask;
            this.from = from;
            this.most = most;
        }

        static Dearest of(Ask a, double ceiling) {
            boolean fixed = a.kind() == Kind.BILL || (a.kind() == Kind.BOND && !a.isNewLine());
            if (fixed) return new Dearest(a, null, null);
            double lo = a.fair();
            double hi = Math.max(lo, ceiling);
            boolean stepped = a.kind() == Kind.BOND || a.kind() == Kind.LINKED;
            java.util.List<Double> bottoms = new java.util.ArrayList<>();
            bottoms.add(lo);
            if (stepped) {
                // couponFor() floors (x + 1e-12) / COUPON_STEP, x the stop or the linker's real coupon at it: the
                // coupon steps where x reaches a multiple less the hair.
                double offset = (a.kind() == Kind.LINKED ? a.fair() - a.fairCoupon() : 0) - 1e-12;
                for (long k = (long) Math.floor((lo - offset) / COUPON_STEP) + 1; offset + k * COUPON_STEP <= hi; k++) {
                    double b = offset + k * COUPON_STEP;
                    if (b > lo) bottoms.add(b);
                }
            } else {
                for (int k = 1; lo + k * DEAREST_BAND < hi; k++) bottoms.add(lo + k * DEAREST_BAND);
            }
            int n = bottoms.size();
            double[] from = new double[n];
            double[] most = new double[n];
            for (int j = n - 1; j >= 0; j--) {
                double bottom = bottoms.get(j);
                double top = j + 1 < n ? bottoms.get(j + 1) : hi;
                double coupon = couponFor(a, stepped ? (bottom + top) / 2 : top);
                from[j] = bottom;
                most[j] = Math.max(j + 1 < n ? most[j + 1] : 1, priceAt(a, flowsAt(a, coupon), bottom) / 100);
            }
            return new Dearest(a, from, most);
        }

        /**
         * Read only where the cap can bind (AP10, 2026-12-01): IN_FACE when this much money buys the whole issue at any
         * price the table could hold. WHY: the table of a new line has a band for each eighth up to the ceiling, 170 under
         * Fill it, each a pricing of 360 months: 2 ms an auction, and the auto-builder of Jerus's Ersia asked 450 a month,
         * 775 ms of a month that took 250 in a month that reopened a line; in all but a few of them the households' cap was
         * over twice the face and the table decided nothing.
         *
         * The bound: a bullet's month i is discounted at (1 + (rate + tail) / 12)^-i and no rate is under leastRate(), so
         * at a tail it costs at most coupon over (least + tail), or 1 (a closed sum of the annuity and the principal). A
         * new line's coupon at a band's bottom is at most that yield, fair plus the tail, and a reopening's its own, so the
         * dearest of them all is at no tail. Where money over the bound covers the face, money over any lower price does
         * (a division rounds monotonely), and the bid is min(want, face) whatever the table says.
         */
        static Dearest of(Ask a, double ceiling, double money) {
            if (money / dearestBound(a) >= a.face()) {
                UNREAD.increment();
                return IN_FACE;
            }
            return of(a, ceiling);
        }

        /** What a unit of face may cost at most, at any yield from fair up (of()'s bound); infinite where nothing bounds it. */
        static double dearestBound(Ask a) {
            if (a.pricer() == null || a.schedule() != null || (a.kind() != Kind.BILL && a.kind() != Kind.BOND)) return Double.POSITIVE_INFINITY;
            double least = a.pricer().leastRate(a.months());
            if (!(least > LEAST_BOUND)) return Double.POSITIVE_INFINITY;
            double coupon = a.kind() == Kind.BILL ? 0 : a.isNewLine() ? a.fair() + 1e-11 : a.lineCoupon();
            return Math.max(1, coupon / least) * (1 + 1e-9);
        }

        /** What a unit of face may cost at y. */
        double at(double y) {
            if (ask == null) return 1;
            if (from == null) return Math.max(1, priceAt(ask, flowsAt(ask, couponFor(ask, y)), y) / 100);
            int j = java.util.Arrays.binarySearch(from, y);
            if (j < 0) j = Math.max(0, -j - 2);
            return most[j];
        }
    }

    /**
     * The businesses with idle cash (D33): OutwardInvestment's rule with the
     * city's paper beside the deposit and the world - a share of their idle
     * wealth, APPETITE per unit of what the paper pays over the better of the
     * two, never past MAX_SHARE, less what they already hold, moved at
     * OUT_SPEED as their money abroad is.
     */
    public static double firmsAt(double y, Bidders b) {
        double spread = Math.max(0, y - Math.max(b.depositRate(), b.worldRate()));
        double target = Math.max(0, b.firmsIdle())
                * Math.min(OutwardInvestment.MAX_SHARE, OutwardInvestment.APPETITE * spread);
        return Math.max(0, target - b.firmsHeld()) * OutwardInvestment.OUT_SPEED;
    }

    /**
     * The world as hot money (D7): CapitalFlows' rule with the auction's yield
     * as the city's rate - the stock it would hold at this excess return,
     * less what is here, at ARRIVAL_SPEED. Nothing while it is panicking.
     * The target is CapitalFlows.stockAt()'s arithmetic, mirrored rather than
     * called because stockAt() is an instance method of a model that holds a
     * stock; AuctionCheck compares the two on the same inputs.
     */
    public static double worldAt(double y, Bidders b) {
        if (b.worldPanicking()) return 0;
        double wouldSpread = Math.max(0, Math.min(CapitalFlows.MAX_SPREAD,
                Math.max(b.depositRate(), y) - b.worldRate() - b.countryPremium()));
        double target = wouldSpread * CapitalFlows.APPETITE * Math.max(0, b.monthlyGdp()) * 12;
        return Math.max(0, target - b.worldStock()) * CapitalFlows.ARRIVAL_SPEED;
    }

    /** The bank (spec 4.2), competitive: its whole room at fair plus what its funding needs past the curve, and nothing under that - a step, not a slope. */
    public static double bankAt(double y, Bidders b, double fair) {
        return y >= fair + b.bankExtra() ? Math.max(0, b.bankRoomFace()) : 0;
    }

    /** The four bids at one yield, for the paper on offer: what the screen's chart draws, the households read over the default cap's yields. */
    public static Fill bidsAt(double y, Bidders b, Ask a) {
        return bidsAt(y, b, a, Cap.DEFAULT);
    }

    /** ...for a sale under this cap: the bids run() clears on. */
    public static Fill bidsAt(double y, Bidders b, Ask a, Cap cap) {
        return bidsAt(y, b, a, Dearest.of(a, Math.max(y, ceilingOf(cap, a, b))));
    }

    /** ...the households reading a unit of face at what this reading of the dearest price says. */
    private static Fill bidsAt(double y, Bidders b, Ask a, Dearest dearest) {
        return new Fill(householdsAt(y, b, a, dearest), firmsAt(y, b), worldAt(y, b), bankAt(y, b, a.fair()));
    }

    /* =====================================================================
       THE AUCTION
       ===================================================================== */

    /**
     * The highest yield the cap allows, as a yield. A tail is read against
     * fair; a named yield under fair is fair (nobody bids under it); Fill it
     * stops where no rule adds anything - the world's, at its rate plus its
     * premium plus MAX_SPREAD - but is never under fair either.
     */
    public static double ceilingOf(Cap cap, Ask a, Bidders b) {
        double fair = a.fair();
        double ceiling;
        switch (cap.mode()) {
            case TAIL: ceiling = fair + cap.value(); break;
            case YIELD: ceiling = cap.value(); break;
            default: ceiling = b.worldRate() + b.countryPremium() + CapitalFlows.MAX_SPREAD; break;
        }
        return Math.max(fair, ceiling);
    }

    /**
     * Sell the ask to the bidders. The stop is the lowest yield at which the
     * four bids cover the issue, never under fair and never over the ceiling;
     * if nothing covers it at the ceiling the sale is short, at the ceiling,
     * and sells what was bid. Everyone is filled at the stop (D5): the
     * households first and in full (D13), the other three pro rata to their
     * bids at it.
     *
     * The households' bid reads a unit of face at the dearest the sale could
     * strike at its yield or above (Dearest, REV-ASH4-A), read once for the
     * sale up to its ceiling: a pure function of the yield, never falling
     * with it, so the one bisection finds the stop and what the households
     * pay at it is at most their share of the spare.
     */
    public static Result run(Ask a, Bidders b, Cap cap) {
        if (a.face() <= 0) {
            return new Result(a, cap, a.fair(), a.fair(), 0, 0, 0, false, 0, 0, 0, new Fill(0, 0, 0, 0));
        }
        double ceiling = ceilingOf(cap, a, b);
        double money = b.householdSpare() * b.spareInOneIssue();
        return sale(a, b, cap, ceiling, money > 0 ? Dearest.of(a, ceiling, money) : Dearest.IN_FACE);
    }

    /**
     * The sale on main's households' rule, their cap read in face -
     * min(want, spare x share, face), with no money conversion. A harness's
     * reference: at a share of 1 it is main's sale to the bit, for any paper.
     */
    static Result runInFace(Ask a, Bidders b, Cap cap) {
        if (a.face() <= 0) return run(a, b, cap);
        return sale(a, b, cap, ceilingOf(cap, a, b), Dearest.IN_FACE);
    }

    /** The sale, the households reading a unit of face at what this reading of the dearest price says. */
    private static Result sale(Ask a, Bidders b, Cap cap, double ceiling, Dearest dearest) {
        double face = a.face();
        double fair = a.fair();

        double stop;
        double sold;
        boolean shortSale = false;
        if (covered(fair, b, a, dearest)) {
            stop = fair;
            sold = face;
        } else if (!covered(ceiling, b, a, dearest)) {
            stop = ceiling;
            shortSale = true;
            sold = Math.min(face, bidsAt(ceiling, b, a, dearest).total());
        } else {
            double lo = fair;
            double hi = ceiling;
            for (int i = 0; i < MAX_STEPS && hi - lo > STOP_TOLERANCE; i++) {
                double mid = (lo + hi) / 2;
                if (covered(mid, b, a, dearest)) hi = mid; else lo = mid;
            }
            stop = hi;
            sold = face;
        }

        Fill bids = bidsAt(stop, b, a, dearest);
        double households = Math.min(bids.households(), sold);
        double others = bids.firms() + bids.world() + bids.bank();
        double share = others > 0 ? (sold - households) / others : 0;
        Fill fills = new Fill(households, bids.firms() * share, bids.world() * share, bids.bank() * share);

        Fill top = bidsAt(ceiling, b, a, dearest);
        double cover = (Math.min(top.households(), face) + Math.min(top.firms(), face)
                + Math.min(top.world(), face) + Math.min(top.bank(), face)) / face;

        double coupon = couponFor(a, stop);
        double price = priceAt(a, flowsAt(a, coupon), stop);
        double proceeds = sold > 0 ? price / 100 * sold - a.fee() : 0;

        return new Result(a, cap, ceiling, stop, stop - fair, cover, sold, shortSale,
                coupon, price, proceeds, fills);
    }

    /** The paper's payments per 100 of face at this coupon: its own schedule, or the amortizing shape, or a bullet. */
    private static double[] flowsAt(Ask a, double coupon) {
        return a.schedule() != null ? a.schedule().per100(coupon)
                : a.kind() == Kind.AMORTIZING
                ? amortizingPer100(coupon, a.years()) : bulletPer100(coupon, a.months());
    }

    /** Those payments' value per 100 at yield y: on the ask's pricer with y over fair as the spread, or at y flat. */
    private static double priceAt(Ask a, double[] flows, double y) {
        return a.pricer() != null ? a.pricer().per100(flows, y - a.fair()) : Debt.presentValue(flows, y);
    }

    /** Do the bids at this yield cover the issue, the households reading a unit of face at what the dearest price says? */
    private static boolean covered(double y, Bidders b, Ask a, Dearest dearest) {
        return bidsAt(y, b, a, dearest).total() >= a.face();
    }

    /**
     * The coupon the paper carries. A new bond line: the stop rounded down to
     * COUPON_STEP (D2), with a hair added before the floor so a stop that IS a
     * multiple of the step does not lose a step to floating error. A
     * reopening keeps its line's coupon. An amortizing bond: the stop itself,
     * the one coupon that prices its whole schedule at 100. A bill: none. A
     * floating-rate note (CD5): the fair margin and the tail. A linked bond:
     * the fair real coupon and the tail, rounded down like a bond's.
     */
    private static double couponFor(Ask a, double stop) {
        switch (a.kind()) {
            case BILL: return 0;
            case AMORTIZING: return stop;
            // CD5: a floater's margin is the fair margin and the tail, not rounded (the treasury's high
            // discount margin); a linker's real coupon is rounded down to an eighth as a bond's is (D2; TIPS
            // are set so) and never under nothing.
            case FLOATING: return a.fairCoupon() + (stop - a.fair());
            case LINKED:
                return Math.max(0, Math.floor((a.fairCoupon() + (stop - a.fair()) + 1e-12) / COUPON_STEP) * COUPON_STEP);
            default:
                return a.isNewLine()
                        ? Math.floor((stop + 1e-12) / COUPON_STEP) * COUPON_STEP
                        : a.lineCoupon();
        }
    }

    /* =====================================================================
       THE SCHEDULES, per 100 of face

       Public so the harness prices a sale by summing them itself. Month i of
       the array is paid i months after the sale; the sale prices them at one
       flat yield, monthly compounding (Debt.presentValue's convention).
       ===================================================================== */

    /** A bill or a bullet bond: the coupon a month (a bill's is nothing) and 100 at the end. */
    public static double[] bulletPer100(double coupon, int months) {
        double[] flows = new double[Math.max(0, months)];
        for (int m = 0; m < flows.length; m++) flows[m] = 100 * coupon / 12;
        if (flows.length > 0) flows[flows.length - 1] += 100;
        return flows;
    }

    /** An amortizing bond (MediumTermBond's shape): the principal in equal yearly slices, the coupon monthly on what is left. */
    public static double[] amortizingPer100(double coupon, int years) {
        double[] flows = new double[Math.max(0, years) * 12];
        double left = 100;
        double slice = years > 0 ? 100.0 / years : 0;
        for (int m = 0; m < flows.length; m++) {
            flows[m] = left * coupon / 12;
            if ((m + 1) % 12 == 0) {
                flows[m] += slice;
                left -= slice;
            }
        }
        return flows;
    }
}
