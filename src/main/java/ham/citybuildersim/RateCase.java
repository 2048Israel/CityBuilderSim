package ham.citybuildersim;

/**
 * The homes' power tariff (PW8): what a household pays a kWh its home is delivered, set once a year by a rate case on the test year
 * past, each month's kWh delivered at the tariff's rule (UtilitiesHandler.getTariffPricePerKwh(): the cost of service, the plants'
 * running, their payroll and the used and useful share of their capital and repairs over the kWh delivered, and the wires; never a
 * short half-block's VOLL).
 *
 * WHY: PW8 first billed the homes at the struck commerce price, the month's energy clearing price and both wires. A month the grid runs
 * short clears its short half-blocks at VOLL, and main's grid runs short from 1964 (the wires carry the founding 10 MW against an
 * 11.4-11.8 MW draw, the book serving .87 to .91 of the load asked), so a household paid 15-33% of its spending on power, against
 * the CEX's 2.3% (BLS, 2023: electricity $1,754 of $77,280), and a senior was priced out of care (CausesOfDeathCheck, 1981). A home
 * pays a regulated tariff that a month's wholesale scarcity never reaches. The rule was then the offer of the dearest plant that ran
 * (call (C), 2026-12-08), since the cost of service as kept carried no plant's capital and priced 75% of the playtest's kWh at
 * nothing; with a Small Steam Station at the margin that offer was 1.66-1.82x the kept cost, and the young city paid the modern share
 * of its spending from 1970. A commission sets the rate on the revenue requirement, the running costs, the depreciation and a return
 * on the rate base (Bonbright; FPC v. Hope, 1944), so the rule became that, with the plants' capital at replacement cost (the
 * orchestrator's call, 2026-12-09). The utility's income still rises by exactly what the homes are billed: only the price a kWh is
 * the rate case's.
 *
 * The utility's month goes into the test year at the strike; once it holds a test year, the case sets the tariff to the year's
 * kWh-weighted price and a new test year begins. Before the first case the tariff is the months kept so far (an interim rate), so a
 * founded city's first year pays too. A test year that delivered nothing leaves the tariff where it was.
 */
public final class RateCase {

    /**
     * Months in a test year, and so the least time between two cases: a commission sets the residential rate on a twelve-month test
     * year and holds it until the next case (a historical test year is the twelve months ending before the case is filed: Rhode Island
     * PUC rules, 810-RICR-00-00-5; the Texas PUC's filings the same).
     */
    public static final int TEST_YEAR_MONTHS = 12;

    /** The tariff the last case set, city money a kWh delivered; NaN until the first case. */
    private double tariff = Double.NaN;
    /** The test year so far: its kWh delivered at the tariff's rule, city money, the kWh themselves, and how many months it holds. */
    private double cost, kwh;
    private int months;

    /**
     * Records one month of the test year: its kWh delivered at the tariff's rule, and the kWh. At the test year's twelfth month the case
     * is heard: the tariff becomes the year's cost over its kWh (unchanged if it delivered none) and the next test year begins. A figure
     * that is not a number, or below nothing, is recorded as nothing.
     */
    public void record(double monthCost, double deliveredKwh) {
        cost += Double.isFinite(monthCost) && monthCost > 0 ? monthCost : 0;
        kwh += Double.isFinite(deliveredKwh) && deliveredKwh > 0 ? deliveredKwh : 0;
        if (++months < TEST_YEAR_MONTHS) return;
        if (kwh > 0) tariff = cost / kwh;
        cost = 0;
        kwh = 0;
        months = 0;
    }

    /** City money a kWh delivered: the last case's tariff, or before any, the months kept so far at their price (nothing if none delivered). */
    public double tariff() {
        if (!Double.isNaN(tariff)) return tariff;
        return kwh > 0 ? cost / kwh : 0;
    }

    /** True once a case has set the tariff. */
    public boolean heard() { return !Double.isNaN(tariff); }

    /** Months recorded into the test year under way. */
    public int monthsKept() { return months; }

    /** What kWh delivered cost a home at the tariff. */
    public double bill(double kwhDelivered) { return kwhDelivered * tariff(); }

    /** What a save carries: the tariff and the test year so far (a save from before the tariff carries none and starts an interim year). */
    public static final class State {
        Double tariff;
        double cost, kwh;
        int months;
        public State copy() {
            State c = new State();
            c.tariff = tariff; c.cost = cost; c.kwh = kwh; c.months = months;
            return c;
        }
    }

    public State forSave() {
        State s = new State();
        s.tariff = heard() ? tariff : null;
        s.cost = cost; s.kwh = kwh; s.months = months;
        return s;
    }

    /** Puts a save's case back; null starts an interim test year with nothing kept. */
    public void restore(State saved) {
        tariff = saved == null || saved.tariff == null || !Double.isFinite(saved.tariff) ? Double.NaN : saved.tariff;
        cost = saved == null ? 0 : Math.max(0, saved.cost);
        kwh = saved == null ? 0 : Math.max(0, saved.kwh);
        months = saved == null ? 0 : Math.max(0, Math.min(TEST_YEAR_MONTHS - 1, saved.months));
    }

    /** A currency reform: the tariff and the test year's cost are money, its kWh are not. */
    public void redenominate(double scale) {
        if (!Double.isNaN(tariff)) tariff *= scale;
        cost *= scale;
    }
}
