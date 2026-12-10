package ham.citybuildersim;

/**
 * The city's saved rules for lending to households (HO4): the card's rate cap
 * and its minimum payment, and the home loan's stress test, GDS and TDS,
 * minimum down payment and amortization. Each starts at the constant the
 * mechanic was built on (Bank.CARD_RATE_CAP, Bank.CARD_MINIMUM,
 * HomeLoan.STRESS_ADD, HomeLoan.GDS, HomeLoan.TDS, HomeLoan.MIN_DOWN,
 * HomeLoan.AMORTIZATION_MONTHS), so a city that never moves one plays as it
 * did before they were levers, to the bit.
 *
 * WHY (HO4, spec-credit-housing section 7): HC1 and HO1 built the card and the
 * home loan on Canada's rules as constants, and the player could change none
 * of them. BankRules' shape (CBK3): a dial appended, never reordered, saved by
 * its place; a save from before a dial reads the dial's default. The bank
 * applies them (Bank.credit()), the households' month reads the card's two
 * (HouseholdBalance stamps them on each cell before it settles, as it does
 * the student loan's rate), and the home market reads the five of the loan
 * (HomeLoan.Terms, HomeMarket's closings and contracts). A loan already made
 * keeps the amortization it was made over (HomeContracts).
 */
public final class CreditRules {

    /** Saved order: append new rules, never reorder existing ones. Rates and shares are fractions; the amortization is in months. */
    public enum Dial {
        CARD_RATE_CAP("Card rate cap", Bank.CARD_RATE_CAP, .06, .60, .005,
                "The most a card may charge a year, however much its holder owes. Canada's criminal rate since January 2025 is 35%; it was 60% before."),
        CARD_MINIMUM("Card minimum payment", Bank.CARD_MINIMUM, .01, .05, .005,
                "The least a card holder pays each month as a share of the balance, or the month's interest and 1% if that is more. Issuers' usual 3%; Quebec asks 5%."),
        STRESS_ADD("Mortgage stress test", HomeLoan.STRESS_ADD, 0, .05, .0025,
                "Points over the contract rate at which a home buyer must still pass GDS and TDS. Canada tested insured buyers at the posted five-year rate from October 2016, and uninsured ones at the greater of it and the contract rate plus 2 points from January 2018 (a 5.25% floor since June 2021); the city's test is the contract rate plus these points, with no floor."),
        GDS("Housing costs / gross income (GDS)", HomeLoan.GDS, .25, .50, .01,
                "The most of a buyer's gross income the stressed payment, property tax, heat and half a condominium fee may take."),
        TDS("All debt / gross income (TDS)", HomeLoan.TDS, .30, .60, .01,
                "The same with the buyer's other debt payments added: the card's minimum and the student loan."),
        MIN_DOWN("Minimum down payment", HomeLoan.MIN_DOWN, HomeLoan.MIN_DOWN, HomeLoan.INSURED_BELOW, .05,
                "The least a buyer puts down, as a share of the price. Under 20% the city insures the loan and the premium is added to it."),
        AMORTIZATION("Mortgage amortization", HomeLoan.AMORTIZATION_MONTHS, 180, 480, 12,
                "The years a new home loan is repaid over: Canada allowed 40 from 2006 to 2008, 25 insured from 2012, 30 for a first buyer since December 2024. Loans already made keep theirs."),
        RETENTION("Retention on loans sold", 0.05, 0, 1, 0.05,
                "The share of each loan it sells that the bank must keep: the US rule is 5% (Regulation RR); insured loans need none, the city bearing their losses.");

        public final String label, explanation;
        public final double initial, min, max, step;
        Dial(String label, double initial, double min, double max, double step, String explanation) {
            this.label = label; this.initial = initial; this.min = min;
            this.max = max; this.step = step; this.explanation = explanation;
        }
    }

    private final double[] values = new double[Dial.values().length];
    private transient DecisionLog decisions;

    /** Every rule at its default: the constant its mechanic was built on. */
    public CreditRules() { reset(); }

    /** The same rules, for a preview to move one of: the copy writes nothing to the decision log. */
    public CreditRules copy() {
        CreditRules c = new CreditRules();
        System.arraycopy(values, 0, c.values, 0, values.length);
        return c;
    }

    public void recordTo(DecisionLog log) { decisions = log; }
    public double get(Dial dial) { return values[dial.ordinal()]; }
    public void set(Dial dial, double value) {
        double before = get(dial);
        values[dial.ordinal()] = bounded(dial, value);
        if (decisions != null && before != get(dial))
            decisions.record(DecisionLog.BANK, dial.label + " to " + reading(dial, get(dial)));
    }

    /** A rule's value in words: the amortization in years, the stress test in points, the rest as percentages. */
    public static String reading(Dial dial, double value) {
        return switch (dial) {
            case AMORTIZATION -> String.format(java.util.Locale.ROOT, "%.0f years", value / 12);
            case STRESS_ADD -> String.format(java.util.Locale.ROOT, "+%.2f points", value * 100);
            case GDS, TDS, MIN_DOWN -> String.format(java.util.Locale.ROOT, "%.0f%%", value * 100);
            default -> String.format(java.util.Locale.ROOT, "%.1f%%", value * 100);
        };
    }

    private static double bounded(Dial dial, double value) {
        return Double.isFinite(value) ? Math.max(dial.min, Math.min(dial.max, value)) : dial.initial;
    }
    public void reset() { for (Dial dial : Dial.values()) values[dial.ordinal()] = dial.initial; }
    public double[] toSave() { return values.clone(); }
    /** The saved rules; a save from before a rule (or before HO4: null) reads its default. */
    public void restore(double[] saved) {
        reset();
        if (saved != null) for (Dial dial : Dial.values())
            if (dial.ordinal() < saved.length) values[dial.ordinal()] = bounded(dial, saved[dial.ordinal()]);
    }

    /* ----- the rules by name, as their mechanics read them ----- */

    /** The card's rate cap, a year (Bank.CARD_RATE_CAP by default). */
    public double cardRateCap() { return get(Dial.CARD_RATE_CAP); }
    /** The card's minimum payment as a share of the balance (Bank.CARD_MINIMUM by default). */
    public double cardMinimum() { return get(Dial.CARD_MINIMUM); }
    /** The points the stress test adds to the contract rate (HomeLoan.STRESS_ADD by default). */
    public double stressAdd() { return get(Dial.STRESS_ADD); }
    /** The GDS share of gross income (HomeLoan.GDS by default). */
    public double gds() { return get(Dial.GDS); }
    /** The TDS share of gross income (HomeLoan.TDS by default). */
    public double tds() { return get(Dial.TDS); }
    /** The minimum down payment as a share of the price (HomeLoan.MIN_DOWN by default). */
    public double minDown() { return get(Dial.MIN_DOWN); }
    /** The months a new home loan is amortized over (HomeLoan.AMORTIZATION_MONTHS by default). */
    public int amortizationMonths() { return (int) Math.round(get(Dial.AMORTIZATION)); }
    /** The share of each loan sold that the bank must keep (0.05 by default, the US Regulation RR). */
    public double retention() { return get(Dial.RETENTION); }

    /**
     * The first HomeLoan.DOWN_TIERS step a buyer may put down: the first at or
     * over the minimum (within HomeLoan.TOLERANCE). The steps under it are
     * bought as this one (HomeLoan.Terms), so nobody reaches them.
     */
    public int firstTier() {
        double[] tiers = HomeLoan.DOWN_TIERS;
        for (int j = 0; j < tiers.length; j++)
            if (tiers[j] >= minDown() - HomeLoan.TOLERANCE) return j;
        return tiers.length - 1;
    }
}
