package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
    static final double TOLERANCE = 1e-12;

    /** The rules a caller that names none is underwritten by: every CreditRules dial at its default, the constants above (HO4). Never moved. */
    private static final CreditRules DEFAULT_RULES = new CreditRules();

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
     * the private owner cost, the heat counted in GDS (a home's power: since
     * PW8 an apartment's too, whose fee no longer holds its power; a fee that
     * held it would count it there and give 0 here, never twice) and the
     * optional parking a buyer would add (the cash test only).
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

    /** The terms on which a cell's mean household buys an offer with one down share at the contract rate, under the default rules. */
    public static Tier tier(Buyer b, Offer o, double rate, double down) {
        return tier(b, o, rate, down, DEFAULT_RULES);
    }

    /** ...under the city's rules (HO4): its amortization, stress test, GDS and TDS. The down share is the caller's (tiers() keeps to the minimum). */
    public static Tier tier(Buyer b, Offer o, double rate, double down, CreditRules r) {
        Carry c = o.carry();
        double price = o.price();
        int months = r.amortizationMonths();
        double base = price * (1 - down);
        double premium = premiumRate(down, months) * base;
        double loan = base + premium;
        double contract = payment(loan, rate, months);
        double stress = payment(loan, rate + r.stressAdd(), months);
        double gds = gds(b, c, stress, r.gds()), tds = tds(b, c, stress, r.tds()), cash = cash(b, c, contract);
        double income = Math.max(gds, Math.max(tds, cash));
        return new Tier(down, (down + CLOSING_TAX) * price, loan, premium, insured(down),
                contract, stress, gds, tds, cash, income);
    }

    /** The multiple of the cell's mean gross income at which the stressed payment and the counted carry are just the GDS share. */
    private static double gds(Buyer b, Carry c, double stress, double share) {
        return b.gross() > 0 ? (stress + c.tax() + c.heat() + FEE_IN_GDS * c.fee()) / (share * b.gross()) : Double.POSITIVE_INFINITY;
    }

    /** ...and, with the buyer's other debt payments, just the TDS share. */
    private static double tds(Buyer b, Carry c, double stress, double share) {
        return b.gross() > 0 ? (stress + c.tax() + c.heat() + FEE_IN_GDS * c.fee() + b.otherDebt()) / (share * b.gross()) : Double.POSITIVE_INFINITY;
    }

    /** The multiple of the cell's mean take-home at which everything that must be paid in a month is just paid. */
    private static double cash(Buyer b, Carry c, double contract) {
        return b.takeHome() > 0 ? (b.essentials() + contract + c.tax() + c.fee() + c.ownerCost() + c.parking()) / b.takeHome() : Double.POSITIVE_INFINITY;
    }

    /** One tier per DOWN_TIERS step, in that order, under the default rules. */
    public static Tier[] tiers(Buyer b, Offer o, double rate) {
        return tiers(b, o, rate, DEFAULT_RULES);
    }

    /** ...under the city's rules: a step under its minimum down payment is bought as its first allowed step (CreditRules.firstTier()), as Terms strikes it. */
    public static Tier[] tiers(Buyer b, Offer o, double rate, CreditRules r) {
        Tier[] t = new Tier[DOWN_TIERS.length];
        int first = r.firstTier();
        for (int i = 0; i < t.length; i++) t[i] = tier(b, o, rate, DOWN_TIERS[Math.max(i, first)], r);
        return t;
    }

    /**
     * What one price asks at one rate at each down payment step, the part of a tier no buyer changes: struck once a month for every cell that looks at it (AP11).
     * Under the city's rules (HO4): a step under the minimum down payment asks what the first allowed step asks (CreditRules.firstTier()), so a
     * household that reaches it reaches that step, and the walk (Walk.over(), the highest step of equal cuts) buys it there; GDS and TDS are the rules'.
     */
    static final class Terms {
        private static final double[] PREMIUM = premiums(AMORTIZATION_MONTHS);
        final double[] savings = new double[DOWN_TIERS.length], contract = new double[DOWN_TIERS.length], stress = new double[DOWN_TIERS.length];
        /** The GDS and TDS shares the Needs of these terms are judged by, on an insured loan... */
        final double gds, tds;
        /** ...and at each step (an uninsured loan's are widened when the bank sells such loans on: LP1). */
        final double[] gdsAt = new double[DOWN_TIERS.length], tdsAt = new double[DOWN_TIERS.length];

        Terms(double price, double rate) {
            this(price, rate, DEFAULT_RULES);
        }

        Terms(double price, double rate, CreditRules r) {
            this(price, rate, r, 1);
        }

        /**
         * ...with the GDS and TDS shares of a loan with no insurer (a down payment past the insured line) multiplied by `widen`: 1 + LAX_VOLUME
         * for every unit of the share of such loans the bank has sold on, for it takes less care of what it does not keep (LP1).
         */
        Terms(double price, double rate, CreditRules r, double widen) {
            int months = r.amortizationMonths(), first = r.firstTier();
            double[] premium = months == AMORTIZATION_MONTHS ? PREMIUM : premiums(months);
            double add = r.stressAdd();
            for (int j = 0; j < DOWN_TIERS.length; j++) {
                int t = Math.max(j, first);
                double base = price * (1 - DOWN_TIERS[t]), loan = base + premium[t] * base;
                savings[j] = (DOWN_TIERS[t] + CLOSING_TAX) * price;
                contract[j] = payment(loan, rate, months);
                stress[j] = payment(loan, rate + add, months);
                boolean covered = insured(DOWN_TIERS[t]);
                gdsAt[j] = covered ? r.gds() : r.gds() * widen;
                tdsAt[j] = covered ? r.tds() : r.tds() * widen;
            }
            gds = r.gds();
            tds = r.tds();
        }

        /** The premium share of each DOWN_TIERS step over an amortization. */
        static double[] premiums(int months) {
            double[] p = new double[DOWN_TIERS.length];
            for (int j = 0; j < p.length; j++) p[j] = premiumRate(DOWN_TIERS[j], months);
            return p;
        }
    }

    /**
     * What one cell needs to buy one offer at each down payment step: the savings, and the multiple of its mean income; with the
     * shares of the cell either side of each, worked out once, when first asked for.
     */
    static final class Needs {
        final double[] savings, income = new double[DOWN_TIERS.length];
        private final Buyer b;
        private double[] shares;                                              // savings above, savings below, income above, income below: each tier's

        Needs(Buyer b, Carry c, Terms t) {
            this.b = b;
            savings = t.savings;
            for (int j = 0; j < income.length; j++)
                income[j] = incomeAt(b, c, t, j);
        }

        private static double incomeAt(Buyer b, Carry c, Terms t, int j) {
            return Math.max(gds(b, c, t.stress[j], t.gdsAt[j]), Math.max(tds(b, c, t.stress[j], t.tdsAt[j]), cash(b, c, t.contract[j])));
        }

        private double share(int which, int j) {
            if (shares == null) {
                shares = new double[4 * DOWN_TIERS.length];
                Arrays.fill(shares, Double.NaN);
            }
            int at = which * income.length + j;
            double s = shares[at];
            if (s == s) return s;
            return shares[at] = switch (which) {
                case 0 -> CellSpread.above(savings[j], b.savingsMean(), b.savingsSigma());
                case 1 -> CellSpread.below(savings[j], b.savingsMean(), b.savingsSigma());
                case 2 -> CellSpread.above(income[j], 1, b.incomeSigma());
                default -> CellSpread.below(income[j], 1, b.incomeSigma());
            };
        }
    }

    /** The share of a cell's households under which an offer is not worth weighing: those above the 99.9th percentile of savings or of income (game policy, a rounding of who can ever afford it). */
    public static final double TAIL = .001;

    /** The standard normal's 99.9th percentile: a lognormal's is exp(Z_TAIL sigma - sigma^2 / 2) times its mean. */
    private static final double Z_TAIL = 3.090232306167813;

    /**
     * Whether any household of the cell can buy the offer at any down tier: at some tier both the savings it needs and the
     * income it needs (as a multiple of the cell's mean) are under the 99.9th percentile (TAIL, CellSpread's closed forms), so
     * the households that could buy it at all are under a thousandth of the cell. An offer that fails is left out of a search.
     */
    public static boolean reachable(Buyer b, Offer o, double rate) {
        return reachable(b, o, rate, DEFAULT_RULES);
    }

    /** ...under the city's rules. */
    public static boolean reachable(Buyer b, Offer o, double rate, CreditRules r) {
        return new Reach(b).canBuy(o.carry(), new Terms(o.price(), rate, r));
    }

    /** A cell's reach: its 99.9th percentiles of savings and of income, struck once, so an offer is judged from them alone (a closed form is read only within a billionth of them). */
    static final class Reach {
        private final Buyer b;
        private final double savings, income;

        Reach(Buyer b) {
            this.b = b;
            savings = b.savingsMean() * Math.exp(Z_TAIL * b.savingsSigma() - b.savingsSigma() * b.savingsSigma() / 2);
            income = Math.exp(Z_TAIL * b.incomeSigma() - b.incomeSigma() * b.incomeSigma() / 2);
        }

        /** A price can pass the savings test only if its smallest down payment reaches the cutoff. */
        boolean canSave(Terms t) {
            double least = t.savings[0];
            return b.savingsMean() > 0 && least < Double.POSITIVE_INFINITY && least <= savings * (1 + 1e-9);
        }

        /** Read only tiers within the savings cutoff before opening the full set of income cuts for a buyer. */
        boolean canBuy(Carry carry, Terms terms) {
            if (!(b.savingsMean() > 0)) return false;
            for (int j = 0; j < terms.savings.length; j++) {
                if (under(terms.savings[j], savings, b.savingsMean(), b.savingsSigma())
                        && under(Needs.incomeAt(b, carry, terms, j), income, 1, b.incomeSigma())) return true;
            }
            return false;
        }

        private static boolean under(double x, double cut, double mean, double sigma) {
            if (!(x < Double.POSITIVE_INFINITY)) return false;
            return x < cut * (1 - 1e-9) || x <= cut * (1 + 1e-9) && CellSpread.above(x, mean, sigma) >= TAIL;
        }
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
        return regions(b, offers, rate, DEFAULT_RULES);
    }

    /** ...under the city's rules (HO4). */
    public static List<Region> regions(Buyer b, List<Offer> offers, double rate, CreditRules r) {
        return regions(b, offers, rate, r, 1);
    }

    /** ...with an uninsured loan's GDS and TDS widened by `widen` (Terms). */
    public static List<Region> regions(Buyer b, List<Offer> offers, double rate, CreditRules r, double widen) {
        Needs[] needs = new Needs[offers.size()];
        for (int k = 0; k < needs.length; k++) needs[k] = new Needs(b, offers.get(k).carry(), new Terms(offers.get(k).price(), rate, r, widen));
        Partition p = new Partition(b, needs);
        List<Region> out = new ArrayList<>();
        for (int i = 0; i < p.size(); i++) {
            int[] tier = new int[needs.length];
            for (int k = 0; k < tier.length; k++) tier[k] = p.tier(i, k);
            out.add(new Region(p.mass(i), tier));
        }
        return out;
    }

    /** Numbers of a few longs each, told apart: each number's place among those met, in the order they were met. */
    static final class Places {
        private final int wide;
        private long[] keys;
        private int count;
        private int[] slots = new int[64];                                    // open addressing: a number's place and one

        Places(int wide) { this.wide = wide; keys = new long[16 * wide]; }

        int size() { return count; }
        long part(int place, int i) { return keys[place * wide + i]; }

        /** The place of a number, its first when it is met (then it is the last of size()). */
        int of(long[] key) {
            int mask = slots.length - 1, h = slot(key, 0, mask);
            if (wide == 1) { for (; slots[h] != 0; h = h + 1 & mask) if (keys[slots[h] - 1] == key[0]) return slots[h] - 1; }
            for (; slots[h] != 0; h = h + 1 & mask) if (Arrays.equals(keys, (slots[h] - 1) * wide, slots[h] * wide, key, 0, wide)) return slots[h] - 1;
            if ((count + 1) * wide > keys.length) keys = Arrays.copyOf(keys, keys.length * 2);
            System.arraycopy(key, 0, keys, count * wide, wide);
            slots[h] = ++count;
            if (count * 2 > slots.length) {
                slots = new int[slots.length * 2];
                mask = slots.length - 1;
                for (int i = 0; i < count; i++) {
                    for (h = slot(keys, i * wide, mask); slots[h] != 0; ) h = h + 1 & mask;
                    slots[h] = i + 1;
                }
            }
            return count - 1;
        }

        private int slot(long[] from, int at, int mask) {
            long h = 0;
            for (int i = 0; i < wide; i++) h = (h ^ from[at + i]) * 0x9E3779B97F4A7C15L;
            return (int) (h >>> 32) & mask;
        }
    }

    /**
     * The regions of a cell, a band of savings at a time, and in a band the offers in the order of the income they need, so a region is
     * the one before it with an offer more: it is told by the offer it adds (AP11: it was an array of every offer, for every cut of every
     * income in every band, in a map of arrays).
     */
    private static abstract class Walk {
        /** A new band of savings: its regions start from no offer at all. */
        abstract void band();
        /** The region has an offer more, bought at a DOWN_TIERS index. */
        abstract void reach(int offer, int tier);
        /** The region as it now stands is a share m of the cell's households. */
        abstract void region(double m);

        final void over(Buyer b, Needs[] needs) {
            int n = needs.length, steps = DOWN_TIERS.length, cuts = 0;
            if (n == 0 || !(b.savingsMean() > 0)) return;
            // the savings' cuts: what every offer needs at every tier, in order, with whose it is
            double[] at = new double[n * steps];
            int[] whose = new int[n * steps];
            for (int k = 0; k < n; k++) for (int j = 0; j < steps; j++) {
                double x = needs[k].savings[j];
                int i = cuts++;
                for (; i > 0 && at[i - 1] > x; i--) { at[i] = at[i - 1]; whose[i] = whose[i - 1]; }
                at[i] = x;
                whose[i] = k * steps + j;
            }
            int[] band = new int[n], byIncome = new int[n];                   // an offer's tier in the band and one; the offers the band reaches, in the order of the income they need
            double[] income = new double[n];
            int held = 0;
            double savingsBoundary = 0;
            boolean haveSavingsBoundary = false, savingsAbove = false;
            for (int i = 0, next; i < cuts; i = next) {
                for (next = i; next < cuts && at[next] == at[i]; next++) {
                    int k = whose[next] / steps, j = whose[next] % steps;
                    if (band[k] == 0) byIncome[held++] = k;
                    if (j + 1 > band[k]) { band[k] = j + 1; income[k] = needs[k].income[j]; }
                }
                Needs lower = needs[whose[i] / steps];
                int lowerTier = whose[i] % steps;
                boolean lastBand = next >= cuts || at[next] == Double.POSITIVE_INFINITY;
                boolean aboveSavings = lastBand || at[i] >= b.savingsMean();
                double lowerSavings = haveSavingsBoundary && savingsAbove == aboveSavings ? savingsBoundary : lower.share(aboveSavings ? 0 : 1, lowerTier);
                double share = lowerSavings;
                haveSavingsBoundary = !lastBand;
                if (!lastBand) {
                    Needs upper = needs[whose[next] / steps];
                    int upperTier = whose[next] % steps;
                    savingsBoundary = upper.share(aboveSavings ? 0 : 1, upperTier);
                    savingsAbove = aboveSavings;
                    share = Math.max(0, aboveSavings ? lowerSavings - savingsBoundary : savingsBoundary - lowerSavings);
                }
                if (!(share > 0)) continue;
                for (int x = 1; x < held; x++) {
                    int k = byIncome[x], y = x;
                    for (; y > 0 && income[byIncome[y - 1]] > income[k]; y--) byIncome[y] = byIncome[y - 1];
                    byIncome[y] = k;
                }
                band();
                double boundary = 0;
                boolean haveBoundary = false, boundaryAbove = false;
                for (int x = 0, then; x < held && income[byIncome[x]] < Double.POSITIVE_INFINITY; x = then) {
                    int lo = byIncome[x];
                    double u = Math.max(0, income[lo]);
                    for (then = x; then < held && Math.max(0, income[byIncome[then]]) == u; then++) reach(byIncome[then], band[byIncome[then]] - 1);
                    boolean last = then == held || !(income[byIncome[then]] < Double.POSITIVE_INFINITY);
                    boolean above = last || u >= 1;
                    // The old interval's upper cut is the new one's lower cut. The tail changes at the mean and at the last interval.
                    double lowerTail = above ? 1 : 0;
                    if (u > 0) lowerTail = haveBoundary && above == boundaryAbove ? boundary : needs[lo].share(above ? 2 : 3, band[lo] - 1);
                    double slice = lowerTail;
                    if (!last) {
                        int hi = byIncome[then];
                        boundary = needs[hi].share(above ? 2 : 3, band[hi] - 1);
                        boundaryAbove = above;
                        haveBoundary = true;
                        slice = Math.max(0, above ? lowerTail - boundary : boundary - lowerTail);
                    }
                    double m = share * slice;
                    if (m > 0) region(m);
                }
            }
        }
    }

    /** The regions told apart by every offer's tier: three bits an offer (the tier and one; 0 when it cannot), so a region met again in another band is one number. */
    private static final class Partition extends Walk {
        private static final int A_LONG = Long.SIZE / 3;

        private final Places places;
        private final long[] now;
        private double[] mass = new double[16];

        Partition(Buyer b, Needs[] needs) {
            places = new Places(Math.max(1, (needs.length + A_LONG - 1) / A_LONG));
            now = new long[places.wide];
            over(b, needs);
        }

        /** The regions, in the order they were met. */
        int size() { return places.size(); }
        double mass(int region) { return mass[region]; }
        /** The DOWN_TIERS index a region buys the offer at, or -1. */
        int tier(int region, int offer) { return (int) (places.part(region, offer / A_LONG) >>> 3 * (offer % A_LONG) & 7) - 1; }

        @Override void band() { Arrays.fill(now, 0); }
        @Override void reach(int offer, int tier) { now[offer / A_LONG] |= (long) (tier + 1) << 3 * (offer % A_LONG); }
        @Override void region(double m) {
            int r = places.of(now);
            if (r >= mass.length) mass = Arrays.copyOf(mass, mass.length * 2);
            mass[r] += m;
        }
    }

    /**
     * The regions told apart by the offers alone, whatever is put down on each: the sets of offers some of the cell can afford, the share of
     * its households that can afford just those, and of those the part that puts down each tier of each (AP11: what a cell asks for).
     */
    static final class Reached extends Walk {
        private static final int STEPS = DOWN_TIERS.length;

        private final int offers;
        private final Places sets;
        private final long[] now;
        private final int[] at;                                               // where the region's offers are in a set's tiers
        private int held;
        private double[] mass, tiers;

        Reached(Buyer b, Needs[] needs) {
            offers = needs.length;
            sets = new Places(Math.max(1, (offers + Long.SIZE - 1) / Long.SIZE));
            now = new long[sets.wide];
            at = new int[offers];
            mass = new double[8];
            tiers = new double[8 * offers * STEPS];
            over(b, needs);
        }

        /** The sets, in the order they were met. */
        int size() { return sets.size(); }
        double mass(int set) { return mass[set]; }
        boolean holds(int set, int offer) { return (sets.part(set, offer / Long.SIZE) >>> offer % Long.SIZE & 1) != 0; }
        /** The share of the cell's households that can afford just this set and put down a tier of the offer. */
        double down(int set, int offer, int tier) { return tiers[(set * offers + offer) * STEPS + tier]; }

        @Override void band() { Arrays.fill(now, 0); held = 0; }
        @Override void reach(int offer, int tier) {
            now[offer / Long.SIZE] |= 1L << offer % Long.SIZE;
            at[held++] = offer * STEPS + tier;
        }
        @Override void region(double m) {
            int r = sets.of(now);
            if (r >= mass.length) { mass = Arrays.copyOf(mass, mass.length * 2); tiers = Arrays.copyOf(tiers, tiers.length * 2); }
            mass[r] += m;
            for (int x = 0, from = r * offers * STEPS; x < held; x++) tiers[from + at[x]] += m;
        }
    }

    /* ===================== sharing the homes ===================== */

    /**
     * A group of buyers: how many, and the listing indices they would take, in order of preference. A choice may be for some of them
     * alone (a home for sale to its own tenants): `own` is then the share of the buyers it is for, 0 for a choice anyone may take, and
     * null when all are anyone's. The buyers of each such choice are others (a household rents one home).
     */
    public record Request(double quantity, int[] choices, double[] own) {
        public Request(double quantity, int[] choices) { this(quantity, choices, null); }
    }

    /** What share() gave: what each request took of each of its choices, and who was left wanting. */
    static final class Shared {
        /** Per request, aligned with its choices. */
        final double[][] got;
        /** The askers: every request first, then those who asked on their own for a choice that is theirs alone (its place among the request's choices; -1 for a request), and what each has not got. */
        int askers;
        int[] of, own;
        double[] need;
        Shared(double[][] got) { this.got = got; }
    }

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
     *
     * A choice for some of the buyers alone: those of them not yet filled ask for it on their own when the request comes to it, and go on
     * from there by themselves (their own home, and what anyone may take); the rest of the request goes past it in the same round. That is
     * what one request a tenancy comes to, with one for the buyers no listing sets apart (AP11: a cell of twenty-five tenancies asked
     * twenty-five times for the same homes).
     */
    static Shared share(List<Request> requests, double[] supply) {
        int r = requests.size(), m = supply.length;
        double[] left = new double[m];
        for (int l = 0; l < m; l++) left[l] = supply[l] > 0 ? supply[l] : 0;
        Shared s = new Shared(new double[r][]);
        int[] of = new int[r], own = new int[r], at = new int[r], active = new int[r];   // at: an asker's first choice that may still have supply: a listing gone is gone for good
        double[] need = new double[r], rest = new double[r];                             // rest: the share of a request's buyers who have not asked on their own
        int n = 0, askers = r;
        for (int i = 0; i < r; i++) {
            Request q = requests.get(i);
            s.got[i] = new double[q.choices().length];
            of[i] = i; own[i] = -1; rest[i] = 1;
            need[i] = q.quantity() > 0 ? q.quantity() : 0;
            if (need[i] > 0) active[n++] = i;
        }
        double[] ask = new double[m], share = new double[m];
        for (int round = 0; round <= m + 1 && n > 0; round++) {
            Arrays.fill(ask, 0);
            int kept = 0;
            for (int x = 0; x < n; x++) {                                                // n grows as tenants ask on their own: they are asked in the same round
                int a = active[x];
                Request q = requests.get(of[a]);
                int[] choices = q.choices();
                double[] theirs = q.own();
                int j = at[a];
                for (; j < choices.length && need[a] > 0; j++) {
                    int l = choices[j];
                    if (l < 0 || l >= m || !(left[l] > 0)) continue;
                    if (theirs == null || !(theirs[j] > 0) || own[a] == j) break;
                    if (own[a] >= 0) continue;                                           // another tenancy's
                    if (askers == of.length) {
                        int more = Math.max(16, askers * 2);
                        of = Arrays.copyOf(of, more); own = Arrays.copyOf(own, more); at = Arrays.copyOf(at, more);
                        need = Arrays.copyOf(need, more); rest = Arrays.copyOf(rest, more);
                    }
                    if (n == active.length) active = Arrays.copyOf(active, Math.max(16, n * 2));
                    of[askers] = of[a]; own[askers] = at[askers] = j;
                    need[askers] = rest[a] > theirs[j] ? need[a] * (theirs[j] / rest[a]) : need[a];
                    need[a] = Math.max(0, need[a] - need[askers]);
                    rest[a] = Math.max(0, rest[a] - theirs[j]);
                    active[n++] = askers++;
                }
                at[a] = j;
                if (j >= choices.length || !(need[a] > 0)) continue;
                ask[choices[j]] += need[a];
                active[kept++] = a;
            }
            n = kept;
            for (int l = 0; l < m; l++) share[l] = ask[l] > 0 ? (ask[l] <= left[l] ? 1 : left[l] / ask[l]) : 0;
            for (int x = 0; x < n; x++) {
                int a = active[x], l = requests.get(of[a]).choices()[at[a]];
                double take = Math.min(share[l] == 1 ? need[a] : need[a] * share[l], left[l]);
                s.got[of[a]][at[a]] += take;
                need[a] = share[l] == 1 ? 0 : need[a] - take;
                left[l] -= take;
            }
            for (int l = 0; l < m; l++) if (ask[l] > 0 && share[l] < 1) left[l] = 0;
        }
        s.askers = askers; s.of = of; s.own = own; s.need = need;
        return s;
    }

    /** share()'s rows: per request, what it took of each of its choices. */
    public static double[][] allocate(List<Request> requests, double[] supply) { return share(requests, supply).got; }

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
