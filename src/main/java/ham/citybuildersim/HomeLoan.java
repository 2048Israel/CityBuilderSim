package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * The underwriting of a household mortgage, as pure arithmetic: what a cell's
 * households need in savings and in income to buy one home at one price, and
 * how a market's homes are shared among the households who can afford more
 * than one of them (HO1, brief docs/queue/HO1-real-estate.md items 2-3).
 * It touches no Game, no save and no other class but CellSpread.
 *
 * WHY: the old design priced one home per capacity and let each offer's own
 * cap count its buyers on its own, so two offers could each find "one
 * qualified buyer" in the same wealthy tail and sell two homes to one
 * household. The kernel instead cuts a cell into REGIONS (shares of the cell
 * with the same set of affordable offers) and ALLOCATES every home out of the
 * regions that can afford it, so a household is spent once.
 *
 * THE RECORDED APPROXIMATION. A cell is one mean household: savings are
 * lognormal around the cell's mean and income is u x the cell's mean with u
 * lognormal of mean 1, and the two are treated as INDEPENDENT, so the mass of
 * a region [s_lo,s_hi) x [u_lo,u_hi) is a difference of two closed-form
 * marginal CDFs multiplied. Real savings and income are positively
 * correlated; the independence is the simplification, and regions() is the
 * TEMPORARY DISJOINT partition that later slices may replace.
 */
public final class HomeLoan {
    private HomeLoan() { }

    /** The smallest down payment, as a share of the price: one minimum for every buyer, game policy. */
    public static final double MIN_DOWN = .05;
    /** A down payment under this share must be insured (Bank Act s.418 and CMHC: 20% down is the conventional loan). */
    public static final double INSURED_BELOW = .20;
    /** The down payments a buyer can reach, as shares of the price: the steps of the premium schedule below the insured line. */
    public static final double[] DOWN_TIERS = {.05, .10, .15, .20};

    /** The loan-to-value ceilings of CMHC's premium bands, a published price cited as a fact. */
    public static final double[] PREMIUM_LTV = {.65, .75, .80, .85, .90, .95};
    /** CMHC's premium as a share of the base loan for each band of PREMIUM_LTV, a published price cited as a fact. */
    public static final double[] PREMIUM_RATE = {.006, .017, .024, .028, .031, .040};
    /** CMHC's added premium share for an amortization past SURCHARGE_PAST_MONTHS. */
    public static final double AMORTIZATION_SURCHARGE = .002;
    /** An amortization longer than this many months (25 years) carries the surcharge. */
    public static final int SURCHARGE_PAST_MONTHS = 300;

    /** The amortization of every HO1 loan, 30 years: the term first-time buyers may take since 2024-12-15, and every HO1 buyer is a first buyer. */
    public static final int AMORTIZATION_MONTHS = 360;
    /** The term of a loan, five years fixed, so a sixtieth of the book renews each month. */
    public static final int TERM_MONTHS = 60;

    /** The share of gross income that the stressed payment, tax, heat and half the fee may take (gross debt service), game policy. */
    public static final double GDS = .39;
    /** The share of gross income that all of those and the buyer's other debt payments may take (total debt service), game policy. */
    public static final double TDS = .44;
    /** The points added to the contract rate for the stress test, with no nominal floor: game policy. */
    public static final double STRESS_ADD = .02;
    /** The share of a condominium fee that GDS and TDS count (CMHC counts 50% of condo fees); the cash test counts all of it. */
    public static final double FEE_IN_GDS = .5;
    /** The land transfer tax paid at closing as a share of the price, to the treasury (about 1.5% in Ontario and British Columbia). */
    public static final double CLOSING_TAX = .015;
    /** The spread of pay inside one cell, the sigma of the lognormal multiple u of the cell's mean household (estimated). */
    public static final double INCOME_SIGMA = .35;

    /** The slack, in shares of the price, that lets a share such as 1 - .8 count as the .2 it means. */
    private static final double TOLERANCE = 1e-12;

    /* ===================== the annuity and the premium ===================== */

    /**
     * The level monthly payment that repays a balance over the months at the
     * annual rate. A rate at or below zero spreads the balance evenly; a term
     * of one month or less repays the whole balance and one month's interest;
     * nothing owed costs nothing.
     */
    public static double payment(double balance, double annualRate, double months) {
        if (!(balance > 0)) return 0;
        if (months <= 1) return balance * (1 + Math.max(0, annualRate) / 12);
        if (annualRate <= 0) return balance / months;
        double r = annualRate / 12;
        return balance * r / -Math.expm1(-months * Math.log1p(r));
    }

    /**
     * The months a level payment takes to repay a balance at the annual rate: payment()'s inverse, no less than one and no more than
     * AMORTIZATION_MONTHS (a payment that would take longer, or never, is struck again over it when it renews).
     */
    public static double months(double balance, double annualRate, double payment) {
        if (!(balance > 0)) return 1;
        if (!(payment > 0)) return AMORTIZATION_MONTHS;
        double r = Math.max(0, annualRate) / 12, n;
        if (r <= 0) n = balance / payment;
        else {
            double x = balance * r / payment;
            n = x < 1 ? -Math.log1p(-x) / Math.log1p(r) : AMORTIZATION_MONTHS;
        }
        return Math.max(1, Math.min(AMORTIZATION_MONTHS, n));
    }

    /** The five-year term a loan closed in a month belongs to (HO1, REV-HO1 1): loans of one vintage have within a term of each other left to run. */
    public static int vintage(int month) { return Math.floorDiv(month, TERM_MONTHS); }

    /** The vintage of a home with nothing left to pay on it: every loan's, once it is repaid. */
    public static final int PAID = Integer.MIN_VALUE;

    /** The most vintages a kind of loan is kept in: an amortization's six and two terms of arrears; what is left of an older one is the oldest's. */
    public static final int VINTAGES = 8;

    /** Whether a down payment (a share of the price) is under the line below which the loan must be insured. */
    public static boolean insured(double down) {
        return down < INSURED_BELOW - TOLERANCE;
    }

    /**
     * The insurance premium as a share of the base loan: 0 when the down
     * payment needs no insurance, else the premium of the first band whose
     * loan-to-value ceiling holds the loan, and the surcharge for an
     * amortization past SURCHARGE_PAST_MONTHS. A down payment under MIN_DOWN
     * is refused.
     */
    public static double premiumRate(double down, int amortizationMonths) {
        if (down < MIN_DOWN - TOLERANCE) {
            throw new IllegalArgumentException("a down payment of " + down + " is under the minimum " + MIN_DOWN);
        }
        if (!insured(down)) return 0;
        double ltv = 1 - down;
        int band = PREMIUM_LTV.length - 1;
        for (int i = 0; i < PREMIUM_LTV.length; i++) {
            if (ltv <= PREMIUM_LTV[i] + TOLERANCE) {
                band = i;
                break;
            }
        }
        return PREMIUM_RATE[band] + (amortizationMonths > SURCHARGE_PAST_MONTHS ? AMORTIZATION_SURCHARGE : 0);
    }

    /* ===================== the inputs ===================== */

    /**
     * One home's monthly costs: property tax, the common fee (0 for a house),
     * the private owner cost, the heat counted in GDS (a house's; 0 for an
     * apartment, whose heat is inside its fee and must not be counted twice)
     * and the optional parking a buyer would add (the cash test only).
     */
    public record Carry(double tax, double fee, double ownerCost, double heat, double parking) { }

    /**
     * A cell's MEAN household, per month: gross income, take-home, essential
     * spending with the non-housing fixed bills, the other debt payments (card
     * minimum, student loan) that TDS counts, then the savings mean and the two
     * sigmas. Inside the cell a household's income is u x the mean (u lognormal,
     * mean 1, incomeSigma) and its savings lognormal (savingsMean,
     * savingsSigma); its take-home scales with u too, its essentials and other
     * debt do not.
     */
    public record Buyer(double gross, double takeHome, double essentials, double otherDebt,
                        double savingsMean, double savingsSigma, double incomeSigma) { }

    /** A home for sale: its price and its monthly carry. */
    public record Offer(double price, Carry carry) { }

    /**
     * One offer bought with one down share. savings is what must be held (the
     * down payment and the closing tax); the loan is the base loan and the
     * financed premium; the three income fields are the multiple u of the
     * cell's mean income at which the GDS, TDS and cash tests are each just
     * met, and income is the largest of the three (+infinity when the cell has
     * no gross or no take-home).
     */
    public record Tier(double down, double savings, double loan, double premium, boolean insured,
                       double contractPayment, double stressPayment,
                       double gdsIncome, double tdsIncome, double cashIncome, double income) { }

    /** The terms on which a cell's mean household buys an offer with one down share at the contract rate. */
    public static Tier tier(Buyer b, Offer o, double rate, double down) {
        Carry c = o.carry();
        double price = o.price();
        double base = price * (1 - down);
        double premium = premiumRate(down, AMORTIZATION_MONTHS) * base;
        double loan = base + premium;
        double contract = payment(loan, rate, AMORTIZATION_MONTHS);
        double stress = payment(loan, rate + STRESS_ADD, AMORTIZATION_MONTHS);
        double counted = stress + c.tax() + c.heat() + FEE_IN_GDS * c.fee();
        double gds = b.gross() > 0 ? counted / (GDS * b.gross()) : Double.POSITIVE_INFINITY;
        double tds = b.gross() > 0 ? (counted + b.otherDebt()) / (TDS * b.gross()) : Double.POSITIVE_INFINITY;
        double cashNeed = b.essentials() + contract + c.tax() + c.fee() + c.ownerCost() + c.parking();
        double cash = b.takeHome() > 0 ? cashNeed / b.takeHome() : Double.POSITIVE_INFINITY;
        double income = Math.max(gds, Math.max(tds, cash));
        return new Tier(down, (down + CLOSING_TAX) * price, loan, premium, insured(down),
                contract, stress, gds, tds, cash, income);
    }

    /** One tier per DOWN_TIERS step, in that order. */
    public static Tier[] tiers(Buyer b, Offer o, double rate) {
        Tier[] t = new Tier[DOWN_TIERS.length];
        for (int i = 0; i < t.length; i++) t[i] = tier(b, o, rate, DOWN_TIERS[i]);
        return t;
    }

    /** The share of a cell's households under which an offer is not worth weighing: those above the 99.9th percentile of savings or of income (game policy, a rounding of who can ever afford it). */
    public static final double TAIL = .001;

    /**
     * Whether any household of the cell can buy the offer at any down tier: at some tier both the savings it needs and the
     * income it needs (as a multiple of the cell's mean) are under the 99.9th percentile (TAIL, CellSpread's closed forms), so
     * the households that could buy it at all are under a thousandth of the cell. An offer that fails is left out of a search.
     */
    public static boolean reachable(Buyer b, Offer o, double rate) {
        if (!(b.savingsMean() > 0)) return false;
        for (Tier t : tiers(b, o, rate)) {
            if (t.income() < Double.POSITIVE_INFINITY
                    && CellSpread.above(t.savings(), b.savingsMean(), b.savingsSigma()) >= TAIL
                    && CellSpread.above(t.income(), 1, b.incomeSigma()) >= TAIL) return true;
        }
        return false;
    }

    /* ===================== the regions of a cell ===================== */

    /**
     * A share of the cell's households that can afford the same set of offers
     * at the same down tiers: mass is the share (0..1), tier holds per offer
     * the DOWN_TIERS index it buys at or -1 when it cannot.
     */
    public static final class Region {
        public final double mass;
        public final int[] tier;

        public Region(double mass, int[] tier) {
            this.mass = mass;
            this.tier = tier;
        }

        /** Bit i set where offer i is affordable (offers past the 64th have no bit). */
        public long mask() {
            long m = 0;
            for (int i = 0; i < tier.length && i < Long.SIZE; i++) {
                if (tier[i] >= 0) m |= 1L << i;
            }
            return m;
        }

        @Override public boolean equals(Object o) {
            return o instanceof Region r && Arrays.equals(tier, r.tier);
        }

        @Override public int hashCode() {
            return Arrays.hashCode(tier);
        }

        @Override public String toString() {
            return "Region{" + mass + " " + Arrays.toString(tier) + "}";
        }
    }

    /**
     * The TEMPORARY DISJOINT partition of the cell's households by what they
     * can afford. Savings are cut at every offer's savings thresholds; in a
     * band whose lower edge is s each offer is bought at the largest down tier
     * whose savings need is at most s (none: -1). The band is then cut on
     * income u at the income thresholds of those tiers, and offer k is
     * affordable in a region [s_lo,s_hi) x [u_lo,u_hi) when its band tier is
     * reached and its income threshold is at most u_lo. The mass of a region
     * is the product of two closed-form marginal differences (savings and
     * income taken as independent: the recorded approximation). Regions with
     * the same tier vector merge, regions where nothing is affordable are
     * dropped, and a cell with no savings has none. The masses sum to the
     * share of the cell that can afford at least one offer, to rounding.
     */
    public static List<Region> regions(Buyer b, List<Offer> offers, double rate) {
        List<Region> out = new ArrayList<>();
        int n = offers.size();
        if (n == 0 || !(b.savingsMean() > 0)) return out;
        Tier[][] t = new Tier[n][];
        TreeSet<Double> savingsCuts = new TreeSet<>();
        for (int k = 0; k < n; k++) {
            t[k] = tiers(b, offers.get(k), rate);
            for (Tier x : t[k]) savingsCuts.add(x.savings());
        }
        double[] s = toArray(savingsCuts);
        Map<Region, Double> merged = new LinkedHashMap<>();
        for (int i = 0; i < s.length; i++) {
            double sLo = s[i];
            double sHi = i + 1 < s.length ? s[i + 1] : Double.POSITIVE_INFINITY;
            double sMass = slice(sLo, sHi, b.savingsMean(), b.savingsSigma());
            if (!(sMass > 0)) continue;
            int[] band = new int[n];
            TreeSet<Double> incomeCuts = new TreeSet<>();
            incomeCuts.add(0.0);
            for (int k = 0; k < n; k++) {
                band[k] = -1;
                for (int j = 0; j < t[k].length; j++) {
                    if (t[k][j].savings() <= sLo) band[k] = j;
                }
                if (band[k] >= 0 && t[k][band[k]].income() < Double.POSITIVE_INFINITY) {
                    incomeCuts.add(t[k][band[k]].income());
                }
            }
            double[] u = toArray(incomeCuts);
            for (int m = 0; m < u.length; m++) {
                double uLo = u[m];
                double uHi = m + 1 < u.length ? u[m + 1] : Double.POSITIVE_INFINITY;
                int[] vec = new int[n];
                boolean any = false;
                for (int k = 0; k < n; k++) {
                    boolean can = band[k] >= 0 && t[k][band[k]].income() <= uLo;
                    vec[k] = can ? band[k] : -1;
                    any |= can;
                }
                if (!any) continue;
                double mass = sMass * slice(uLo, uHi, 1, b.incomeSigma());
                if (!(mass > 0)) continue;
                merged.merge(new Region(mass, vec), mass, Double::sum);
            }
        }
        for (Map.Entry<Region, Double> e : merged.entrySet()) {
            out.add(new Region(e.getValue(), e.getKey().tier));
        }
        return out;
    }

    private static double[] toArray(TreeSet<Double> set) {
        double[] a = new double[set.size()];
        int i = 0;
        for (double d : set) a[i++] = d;
        return a;
    }

    /** The lognormal share in [lo, hi), from whichever tail keeps its digits (CellSpread's closed forms). */
    private static double slice(double lo, double hi, double mean, double sigma) {
        if (hi == Double.POSITIVE_INFINITY) return CellSpread.above(lo, mean, sigma);
        if (lo >= mean) return Math.max(0, CellSpread.above(lo, mean, sigma) - CellSpread.above(hi, mean, sigma));
        return Math.max(0, CellSpread.below(hi, mean, sigma) - CellSpread.below(lo, mean, sigma));
    }

    /* ===================== sharing the homes ===================== */

    /** A group of buyers: how many, and the listing indices they would take, in order of preference. */
    public record Request(double quantity, int[] choices) { }

    /**
     * Shares the supply of each listing among the requests, in rounds. Each
     * request with quantity unfilled asks its first choice that still has
     * supply. A listing asked for no more than it has fills every asker;
     * otherwise each asker gets what is left in proportion to its ask (pro
     * rata, so the order of the requests decides nothing) and the listing is
     * gone. A request whose choice ran out moves on to its next choice the
     * next round. The rounds stop when no request can progress: each round
     * exhausts a listing or fills every ask, so there are at most
     * supply.length + 1. Returns, per request, an array ALIGNED WITH ITS OWN
     * CHOICES (entry j is the quantity taken from listing choices[j]), so the
     * memory is the choices asked for and not requests x listings; never more
     * than a listing's supply or a request's quantity.
     */
    public static double[][] allocate(List<Request> requests, double[] supply) {
        int r = requests.size();
        int m = supply.length;
        double[][] got = new double[r][];
        int[][] choices = new int[r][];
        double[] left = new double[m];
        for (int l = 0; l < m; l++) left[l] = supply[l] > 0 ? supply[l] : 0;
        double[] need = new double[r];
        for (int i = 0; i < r; i++) {
            Request q = requests.get(i);
            choices[i] = q.choices();
            got[i] = new double[choices[i].length];
            need[i] = q.quantity() > 0 ? q.quantity() : 0;
        }
        int[] pick = new int[r];
        int[] at = new int[r];   // a request's first choice that may still have supply: a listing gone is gone for good
        double[] ask = new double[m];
        double[] share = new double[m];
        for (int round = 0; round <= m + 1; round++) {
            Arrays.fill(ask, 0);
            boolean any = false;
            for (int i = 0; i < r; i++) {
                pick[i] = -1;
                if (!(need[i] > 0)) continue;
                int[] ch = choices[i];
                int j = at[i];
                while (j < ch.length && !(ch[j] >= 0 && ch[j] < m && left[ch[j]] > 0)) j++;
                at[i] = j;
                if (j < ch.length) {
                    pick[i] = j;
                    ask[ch[j]] += need[i];
                    any = true;
                }
            }
            if (!any) break;
            for (int l = 0; l < m; l++) share[l] = ask[l] > 0 ? (ask[l] <= left[l] ? 1 : left[l] / ask[l]) : 0;
            for (int i = 0; i < r; i++) {
                int j = pick[i];
                if (j < 0) continue;
                int l = choices[i][j];
                double take = Math.min(share[l] == 1 ? need[i] : need[i] * share[l], left[l]);
                got[i][j] += take;
                need[i] = share[l] == 1 ? 0 : need[i] - take;
                left[l] -= take;
            }
            for (int l = 0; l < m; l++) {
                if (ask[l] > 0 && share[l] < 1) left[l] = 0;
            }
        }
        return got;
    }

    /**
     * allocate() as one row per request and one column per listing (a listing a request names twice is summed): the whole
     * matrix of a few requests over a few listings. Its memory is requests x listings, so a market reads allocate()'s rows.
     */
    public static double[][] allocateDense(List<Request> requests, double[] supply) {
        double[][] sparse = allocate(requests, supply);
        double[][] dense = new double[sparse.length][supply.length];
        for (int i = 0; i < sparse.length; i++) {
            int[] ch = requests.get(i).choices();
            for (int j = 0; j < ch.length; j++) if (ch[j] >= 0 && ch[j] < supply.length) dense[i][ch[j]] += sparse[i][j];
        }
        return dense;
    }
}
