package ham.citybuildersim;

/**
 * The people living with kidney failure, band by band: who enters it each
 * month, whom dialysis serves, and who dies of it unserved (MED5,
 * docs/studies/health.md 6, call 2 (a)).
 *
 * WHY. Kidney failure was one of today's causes (MED2), a named share of the
 * base at Canada's 2024 rate with a history factor, and dialysis (M4) moved
 * nothing: a city in 1900 and a city with no hospital lost no more of their
 * people to it than a city today. But untreated kidney failure kills in days
 * to weeks [DK-38], and dialysis turned that death into years as a patient.
 * The pool holds those patients. Each month the city's people enter it at the
 * US's incidence by age [DK-40]; the share dialysis serves joins it, and the
 * rest die in the month, booked as kidney failure: the cohorts' fourth
 * competing risk, beside the causes of 1900. The served die at the dialysis
 * death rate, and those deaths are in today's base already, so they are not
 * added again. Before March 1960 nobody is served, so a 1900 city loses its
 * whole incidence each year: the deaths dialysis later removed.
 *
 * WHO SERVES IT (call 2 (a)): general care. Canada's dialysis is the
 * hospitals', 27 regional renal programmes running 94 locations [DK-28], and
 * the General Hospital's figures are today's, dialysis in them; so the pool
 * is served at general care's coverage once M4 is known, on history's ramp
 * from its row's month (servedShare()), and nothing new is built or billed.
 *
 * THE SERVED KEEP THEIR PLACES. The month's new patients are served at the
 * month's share, and the rest die; a patient on dialysis keeps a place while
 * general care serves anybody at all, since a renal programme does not drop
 * its patients when the city outgrows its hospitals, the way the share falls
 * between two openings. Only a month with no general care, or before M4, takes
 * the pool with it.
 *
 * NOBODY DIES HERE. Like CausesOfDeath, this class says how likely each band
 * is to die unserved this month; PopulationCohorts does the dying, off the
 * same opening balance as the other risks, and CausesOfDeath books it under
 * KIDNEY. The pool ages with the cohorts and leaves the city with them, at
 * the month's end once theirs is whole (follow()), so a save keeps it moved.
 */
public final class KidneyPool {

    private static final AgeBand[] BANDS = AgeBand.values();

    /* ===================================================================
       THE INCIDENCE - USRDS's, by age [DK-40]
       =================================================================== */

    /*
     * The US's 2023, from USRDS's Annual Data Report 2025, its reference
     * tables (public domain, US government work [DK-36]), in its own age
     * groups [DK-40]. Each band's figure is worked from them below: every
     * single year of the band's ages at its group's rate, weighted by its
     * group's people (or patients) a year of age, so a group the band cuts is
     * split evenly by year (est.). The game's bands then take the US's own mix
     * of ages within each, which their cohorts do not keep.
     */

    /** The groups' first ages, the next group's first age its end; the last runs to 120, AgeBand's end. */
    static final int[] GROUP_FROM = {0, 5, 10, 14, 18, 22, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 85};

    /** The US's people in each group on 1 July 2023 (table M.1) [DK-40]. */
    static final double[] PEOPLE_2023 = {
            18_511_160, 20_152_757, 16_526_291, 17_641_653, 17_408_648, 13_144_624, 22_018_360, 23_524_156,
            22_506_644, 21_884_049, 19_817_010, 20_676_771, 20_606_257, 21_248_154, 19_150_728, 15_534_556,
            11_387_417, 6_980_680, 6_194_980};

    /** The US's new kidney-failure patients per million people of each group in 2023, unadjusted (table A.2) [DK-40]: those starting dialysis or taking a kidney. */
    static final double[] NEW_PER_MILLION_2023 = {
            12.2, 5.5, 11.7, 17.1, 26.5, 45.3, 80.1, 129.9, 174.0, 252.9, 370.3, 491.9, 609.6, 726.8, 905.0,
            1105.0, 1297.0, 1412.2, 953.0};

    /** The US's patients on dialysis in each group on 31 December 2023 (table D.6) [DK-40]: the weights of the death rates. */
    static final double[] ON_DIALYSIS_2023 = {
            463, 266, 280, 557, 1_097, 1_859, 6_222, 12_106, 18_063, 25_505, 34_616, 48_797, 60_130, 71_884,
            76_368, 71_278, 59_884, 39_926, 28_568};

    /** Deaths per 1,000 patient-years on dialysis in each group in 2023, unadjusted (table H.4) [DK-40]. */
    static final double[] DEATHS_PER_1000_2023 = {
            79.9, 56.5, 30.0, 26.2, 38.5, 41.7, 47.6, 62.1, 63.2, 77.5, 89.6, 107.9, 126.6, 151.0, 186.3,
            226.5, 265.0, 316.2, 386.0};

    /** The chance a person of each band enters kidney failure in a year, today, in band order: USRDS's 2023 by age (above). */
    public static final double[] INCIDENCE = byBand(NEW_PER_MILLION_2023, PEOPLE_2023, 1e-6);

    /** The chance a patient on dialysis of each band dies in a year, in band order: USRDS's 2023 by age, weighted by its patients (above). */
    public static final double[] ON_DIALYSIS_DEATHS = byBand(DEATHS_PER_1000_2023, ON_DIALYSIS_2023, 1e-3);

    /*
     * THE ADULTS' INCIDENCE HAS A HISTORY. Check reality: today's US rate held
     * back to 1900 had a default city's adults entering kidney failure at three
     * times what Britain measured before dialysis was offered widely (the four
     * surveys of 1971-75, 38 to 52 new patients a year per million people
     * under 60-65 [DK-44]), and dying of it at several times the US's recorded
     * nephritis [DK-43]. The adults' rate rose with diabetes: the US's by age
     * ran at under a third of today's in 1980, when its programme already took
     * the working ages [DK-41, DK-42]. The seniors' and elders' did not rise
     * that way (their 1980 rate was its rationing, and their deaths of
     * nephritis in 1950-60 bracket today's rate [DK-43]), so they hold today's.
     */

    /** The years of the US's adults' series: 1980, 1990 and 2000 from the 2013 ADR's table A.2 [DK-42], 2016 from the 2018 ADR's [DK-41]. */
    static final int[] ADULT_SERIES_YEARS = {1980, 1990, 2000, 2016};

    /** The US's new patients per million aged 20-44 in each (22-44 in 2016), unadjusted [DK-41, DK-42]... */
    static final double[] YOUNG_ADULT_SERIES = {55.6, 103.3, 123.1, 136.0};

    /** ...aged 45-64... */
    static final double[] MIDDLE_ADULT_SERIES = {156.2, 370.6, 514.8, 551.9};

    /** ...and aged 65-74, which holds the band's 65-69 [DK-41, DK-42]. */
    static final double[] OLDER_ADULT_SERIES = {232.8, 736.7, 1270.0, 1159.6};

    /** The same three groups in 2023, unadjusted (2025 ADR table A.2: 18-44, 45-64 and 65-74) [DK-40]. */
    static final double[] ADULT_2023 = {127.2, 552.7, 994.6};

    /**
     * The adults' incidence over today's, {year, factor}: each series year's
     * three groups over 2023's, weighted by the adults' new patients of 2023 in
     * 18-44, 45-64 and 65-69. 1980's holds before it (Britain's surveys of the
     * years before agree, DK-44; est.), 1 from 2023.
     */
    static final double[][] ADULT_INCIDENCE_H = adultHistory();

    /** The share of kidney failure the US's dialysis took in a year: 1980 and 1990, the two years the line runs through below... */
    static final int[] SERVED_YEARS = {1980, 1990};

    /** ...its new patients per million in each, adjusted to its 2011 people by age, sex and race (2018 ADR table 1.1) [DK-41]... */
    static final double[] SERVED_ADJUSTED = {87.1, 237.5};

    /** ...and in 2016, the series' last year, taken as all served. */
    static final double SERVED_ADJUSTED_2016 = 348.2;

    /** The year M4's ramp starts: March 1960, Clyde Shields in Seattle, the row's own month (research.json M4) [DK-27], so a find ahead takes it from nought. */
    public static final double DIALYSIS_FROM = 1960 + 2 / 12.0;

    /**
     * The years it takes to serve everybody: the straight line from
     * DIALYSIS_FROM through the share served in mid-1980 and mid-1990, least
     * squares through nought. Each share is the US's adjusted new patients over
     * 2016's, over what the pool's rates give the same people in that year
     * over 2016 (servedShareMeasured()): about .45 in 1980 and .85 in 1990, so
     * about 38 years, everybody by 1998. The US took all of today's by 2000
     * (370.0 adjusted, above 2016's) [DK-41].
     */
    public static final double DIALYSIS_YEARS = rampYears();

    /** A band's chance of entering kidney failure in a year in a game month: INCIDENCE times the adults' history. */
    public static double incidence(AgeBand band, int month) {
        double rate = INCIDENCE[band.ordinal()];
        return band == AgeBand.ADULT ? rate * along(ADULT_INCIDENCE_H, decimalYear(month)) : rate;
    }

    /** The share of today's kidney failure the US's dialysis served in a calendar year of SERVED_YEARS' (or 2016): measured as DIALYSIS_YEARS' sentence says. */
    static double servedShareMeasured(int year, double adjusted) {
        double treated = adjusted / SERVED_ADJUSTED_2016;
        double rates = incidenceAtUs(year + .5) / incidenceAtUs(2016.5);
        return treated / rates;
    }

    /* the pool's incidence over today's at the US's 2023 people, in a decimal year: each band's new patients of 2023 times its history */
    static double incidenceAtUs(double year) {
        double now = 0, then = 0;
        for (AgeBand b : BANDS) {
            double n = usPeople(b) * INCIDENCE[b.ordinal()];
            now += n;
            then += n * (b == AgeBand.ADULT ? along(ADULT_INCIDENCE_H, year) : 1);
        }
        return then / now;
    }

    /* the US's people of a band in 2023, each group's split evenly by year of age */
    static double usPeople(AgeBand band) {
        double n = 0;
        for (int age = band.getFromAge(); age < band.getToAge(); age++) {
            int g = group(age);
            n += PEOPLE_2023[g] / width(g);
        }
        return n;
    }

    private static double[] byBand(double[] rate, double[] weight, double unit) {
        double[] out = new double[BANDS.length];
        for (AgeBand b : BANDS) {
            double sum = 0, of = 0;
            for (int age = b.getFromAge(); age < b.getToAge(); age++) {
                int g = group(age);
                double w = weight[g] / width(g);
                sum += w * rate[g];
                of += w;
            }
            out[b.ordinal()] = of > 0 ? sum / of * unit : 0;
        }
        return out;
    }

    /* the group a single year of age is in */
    static int group(int age) {
        int g = 0;
        while (g + 1 < GROUP_FROM.length && GROUP_FROM[g + 1] <= age) g++;
        return g;
    }

    /* a group's years: to the next group's first age, the last to AgeBand's end */
    static int width(int g) {
        int to = g + 1 < GROUP_FROM.length ? GROUP_FROM[g + 1] : AgeBand.ELDER.getToAge();
        return to - GROUP_FROM[g];
    }

    private static double[][] adultHistory() {
        /* the adults' new patients of 2023 in 18-44, 45-64 and 65-69: the three groups' weights */
        double[] weight = new double[3];
        for (int g = 0; g < GROUP_FROM.length; g++) {
            int from = GROUP_FROM[g];
            if (from < 18 || from >= 70) continue;
            weight[from < 45 ? 0 : from < 65 ? 1 : 2] += PEOPLE_2023[g] * NEW_PER_MILLION_2023[g];
        }
        double all = weight[0] + weight[1] + weight[2];
        double[][] knots = new double[ADULT_SERIES_YEARS.length + 1][];
        for (int i = 0; i < ADULT_SERIES_YEARS.length; i++) {
            double f = (weight[0] * YOUNG_ADULT_SERIES[i] / ADULT_2023[0]
                    + weight[1] * MIDDLE_ADULT_SERIES[i] / ADULT_2023[1]
                    + weight[2] * OLDER_ADULT_SERIES[i] / ADULT_2023[2]) / all;
            knots[i] = new double[] {ADULT_SERIES_YEARS[i], f};
        }
        knots[ADULT_SERIES_YEARS.length] = new double[] {2023, 1};
        return knots;
    }

    private static double rampYears() {
        double xx = 0, xs = 0;
        for (int i = 0; i < SERVED_YEARS.length; i++) {
            double x = SERVED_YEARS[i] + .5 - DIALYSIS_FROM;
            xx += x * x;
            xs += x * servedShareMeasured(SERVED_YEARS[i], SERVED_ADJUSTED[i]);
        }
        return xx / xs;
    }

    /* knots {year, value} joined in a straight line, the first's value before it and the last's after it */
    private static double along(double[][] knots, double year) {
        if (year <= knots[0][0]) return knots[0][1];
        for (int i = 1; i < knots.length; i++) {
            if (year < knots[i][0]) {
                double t = (year - knots[i - 1][0]) / (knots[i][0] - knots[i - 1][0]);
                return knots[i - 1][1] + t * (knots[i][1] - knots[i - 1][1]);
            }
        }
        return knots[knots.length - 1][1];
    }

    /* a game month as a decimal year, January 1900 being 1900.0 */
    private static double decimalYear(int month) {
        return CityCalendar.yearOf(month) + (CityCalendar.monthOfYear(month) - 1) / 12.0;
    }

    /* ===================================================================
       DIALYSIS - M4's ramp, and who the served lose
       =================================================================== */

    /** Dialysis's row in the catalogue (research.json M4: Seattle, March 1960). */
    public static final String ROW = "M4";

    /* ------------------------------ state ------------------------------ */

    /** The people living with kidney failure whom dialysis serves, by band. */
    private final double[] pool = new double[BANDS.length];

    /** The people who entered the pool's ages of kidney failure last month, by band: served and unserved. */
    private final double[] lastEntered = new double[BANDS.length];

    /** Those of them, and of the pool, whom dialysis did not serve last month, by band: the dead of it booked as kidney failure. */
    private final double[] lastUnserved = new double[BANDS.length];

    /** The served who died last month, by band, at the dialysis death rate: deaths of today's base, not added again. */
    private final double[] lastServedDead = new double[BANDS.length];

    /** The share dialysis served last month: general care's coverage times M4's ramp. */
    private double lastServed;

    /* ===================================================================
       THE MONTH
       =================================================================== */

    /** The share dialysis serves in a game month: general care's coverage, held to [0, 1], times M4's ramp. */
    public static double servedShare(int month, double generalCoverage, MedicalRows rows) {
        double coverage = Double.isFinite(generalCoverage) ? Math.max(0, Math.min(1, generalCoverage)) : 0;
        return coverage * ramp(month, rows);
    }

    /**
     * M4's ramp in a game month: history's straight line from DIALYSIS_FROM
     * over DIALYSIS_YEARS, nought before it and 1 after, moved earlier by the
     * months the city found M4 ahead of the world (as a step's, R2f: so a
     * find ahead takes it from nought). A city founded the default way, or a
     * null, is on history's.
     */
    public static double ramp(int month, MedicalRows rows) {
        int ahead = rows == null ? 0 : rows.monthsAhead(ROW);
        double year = CityCalendar.yearOf(month) + (CityCalendar.monthOfYear(month) - 1) / 12.0;
        double r = (year - DIALYSIS_FROM + ahead / 12.0) / DIALYSIS_YEARS;
        return !(r > 0) ? 0 : Math.min(1, r);
    }

    /**
     * Plays the pool's month and gives each band's MONTHLY chance of dying of
     * kidney failure unserved, to hand CausesOfDeath.rates() as kidney
     * failure's row of the fourth risk. In order: the served die at
     * ON_DIALYSIS_DEATHS (today's base's dead, not booked here), a month that
     * serves nobody takes the pool, and the month's new patients, people x
     * incidence() / 12, join it at the share served; the rest of them die,
     * and the pool too in such a month. The pool ages and leaves the city at
     * the month's end, follow().
     *
     * @param people          the people of each band at the month's opening, the cohorts' own
     * @param generalCoverage general care's coverage this month, the price at the door taken off it
     * @param rows            the medical rows the city found ahead (R2f), or null for history's path
     */
    public double[] month(int month, double[] people, double generalCoverage, MedicalRows rows) {
        double[] out = new double[BANDS.length];
        java.util.Arrays.fill(lastEntered, 0);
        java.util.Arrays.fill(lastUnserved, 0);
        java.util.Arrays.fill(lastServedDead, 0);
        if (people == null || people.length != BANDS.length) return out;

        double served = servedShare(month, generalCoverage, rows);
        double fall = served > 0 ? 0 : 1;   // the served keep their places while general care serves anybody
        for (int b = 0; b < BANDS.length; b++) {
            double n = clean(people[b]);
            double dead = pool[b] * AgeBand.monthlyFromAnnual(ON_DIALYSIS_DEATHS[b]);
            pool[b] -= dead;
            lastServedDead[b] = dead;
            double dropped = pool[b] * fall;
            double entered = n * incidence(BANDS[b], month) / 12;
            double unserved = entered * (1 - served) + dropped;
            pool[b] += entered * served - dropped;
            pool[b] = clean(pool[b]);
            lastEntered[b] = entered;
            lastUnserved[b] = unserved;
            out[b] = n > 0 ? Math.min(1, unserved / n) : 0;
        }
        lastServed = served;
        return out;
    }

    /**
     * Moves the pool with the cohorts once their month is whole: what aged
     * moves up a band at the cohorts' promoted share, the top band first so
     * nobody moves twice; then each band keeps the share of its people who
     * stayed in the city: those who left on their own account (leave()) and
     * with the discharged families went first, the month's net leavers after
     * them, as the month runs. WHY AT THE MONTH'S END: the cohorts' shares are
     * the month's and are not saved, so a pool that read them at the next
     * month's start played a reloaded city's first month without them, and
     * the reload was no longer the unbroken city (SaveFileCheck, REV-HC1 P5).
     * Run here, the pool a save keeps is the one the next month plays.
     *
     * @param cohorts    the cohorts, their month played; null moves nothing
     * @param discharged the people of each band who left with the discharged families this month, or null
     */
    public void follow(PopulationCohorts cohorts, double[] discharged) {
        if (cohorts == null) return;
        for (int b = BANDS.length - 2; b >= 0; b--) {
            double up = pool[b] * Math.max(0, Math.min(1, cohorts.promotedShare(BANDS[b])));
            pool[b] -= up;
            pool[b + 1] += up;
        }
        double net = Math.min(1, clean(cohorts.getLeftShare()));
        for (int b = 0; b < BANDS.length; b++) {
            double left = clean(cohorts.getLeft(BANDS[b]))
                    + (discharged != null && discharged.length == BANDS.length ? clean(discharged[b]) : 0);
            double before = net < 1 ? clean(cohorts.get(BANDS[b])) / (1 - net) : 0;   // the band before the net leavers
            double stayed = (left > 0 ? before / (before + left) : 1) * (1 - net);
            pool[b] = clean(pool[b] * stayed);
        }
    }

    /* ---------------------------- reading it ---------------------------- */

    /** The people in the pool in one band: living with kidney failure, served by dialysis. */
    public double getPool(AgeBand band) { return pool[band.ordinal()]; }

    /** The people in the pool, every band. */
    public double getPool() { return sum(pool); }

    /** The people who entered kidney failure last month in one band, served and unserved. */
    public double getLastEntered(AgeBand band) { return lastEntered[band.ordinal()]; }

    /** The people who entered kidney failure last month, every band. */
    public double getLastEntered() { return sum(lastEntered); }

    /** The people dialysis did not serve last month in one band: the new it could not take, and the pool in a month that served nobody; they die of kidney failure in the month. */
    public double getLastUnserved(AgeBand band) { return lastUnserved[band.ordinal()]; }

    /** The unserved last month, every band. */
    public double getLastUnserved() { return sum(lastUnserved); }

    /** The served who died last month in one band, at ON_DIALYSIS_DEATHS: deaths of today's base, not booked again. */
    public double getLastServedDead(AgeBand band) { return lastServedDead[band.ordinal()]; }

    /** The served who died last month, every band. */
    public double getLastServedDead() { return sum(lastServedDead); }

    /** The share dialysis served last month: general care's coverage times M4's ramp. */
    public double getLastServed() { return lastServed; }

    /* ------------------------------ saving ------------------------------ */

    /** The state's length: the pool, then last month's entered, unserved and served dead by band, then the share served. */
    static final int STATE_LENGTH = 4 * BANDS.length + 1;

    /** The state, in order: the pool by band, last month's entered, unserved and served dead by band, the share served. */
    public double[] getState() {
        double[] out = new double[STATE_LENGTH];
        int i = 0;
        for (double v : pool) out[i++] = v;
        for (double v : lastEntered) out[i++] = v;
        for (double v : lastUnserved) out[i++] = v;
        for (double v : lastServedDead) out[i++] = v;
        out[i] = lastServed;
        return out;
    }

    /** Puts a saved state back; false, and nothing changed, for a null (a save from before MED5) or a wrong length. */
    public boolean restore(double[] saved) {
        if (saved == null || saved.length != STATE_LENGTH) return false;
        int i = 0;
        for (int b = 0; b < BANDS.length; b++) pool[b] = clean(saved[i++]);
        for (int b = 0; b < BANDS.length; b++) lastEntered[b] = clean(saved[i++]);
        for (int b = 0; b < BANDS.length; b++) lastUnserved[b] = clean(saved[i++]);
        for (int b = 0; b < BANDS.length; b++) lastServedDead[b] = clean(saved[i++]);
        lastServed = Math.min(1, clean(saved[i]));
        return true;
    }

    /** An empty pool, as a city founded today or a save from before MED5 begins. */
    public void reset() {
        java.util.Arrays.fill(pool, 0);
        java.util.Arrays.fill(lastEntered, 0);
        java.util.Arrays.fill(lastUnserved, 0);
        java.util.Arrays.fill(lastServedDead, 0);
        lastServed = 0;
    }

    private static double sum(double[] a) {
        double s = 0;
        for (double v : a) s += v;
        return s;
    }

    private static double clean(double v) {
        return Double.isFinite(v) && v > 0 ? v : 0;
    }
}
