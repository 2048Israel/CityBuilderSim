package ham.citybuildersim;

import java.util.List;

/**
 * The causes of death of 1900, and how history and the city take them away.
 *
 * WHY. The game's deaths had no causes. A city founded in 1900 lost its
 * adults at AgeBand's 0.225% a year, roughly a third of what Canada lost in
 * 1901, and its babies and children died only by childcare's swing
 * (Healthcare.CHILDCARE_SWING); typhoid, the summer diarrhoea, the childhood
 * outbreaks, TB, mothers at home births, pneumonia and the 1918 influenza were
 * nowhere. So the catalogue of discoveries (R2: chlorination, the toxoid,
 * sulfa, streptomycin, penicillin) had nothing to act on. Seven causes now
 * each carry a death rate by band, and history and the city move them. See
 * docs/queue/R0b-notes.md and docs/studies/research-1900.md, 2.7.
 *
 * NOBODY DIES HERE EITHER. Like Sickness, this class says how likely each band
 * is to die of each cause this month and remembers the dead it is told were
 * booked; PopulationCohorts does the dying, off the same opening balance as the
 * band's own rate, illness and violence (a fourth competing risk).
 *
 * THE CAUSES ADD, EXCEPT WHERE THE SWING ALREADY HOLDS THEM. For teenagers,
 * adults, seniors and elders the rate in AgeBand is today's, so the causes of
 * 1900 are on top of it. For babies and children, whose unserved rate
 * childcare's swing already sets at 1900's level, the causes SPLIT the swing's
 * excess deaths (the rate above today's): each takes its 1900 share, history
 * and the city move its part, and the factor the band keeps (keptFactor) is
 * what the causes do not name. At 1900 conditions a baby's total is unchanged.
 *
 * HISTORY IS THE PATH, THE CITY ONLY RAISES IT (R0b call 3). Each cause follows
 * Canada's observed rate on its dates, each step named by the catalogue row
 * that will later be the city's find; water short, hunger and no general care
 * lift a cause above that path and never below it. Every cause runs to zero by
 * 1980 (est.), so a city past it dies as AgeBand says it does today.
 *
 * TODAY'S CAUSES ARE NAMED SHARES OF THE BASE (MED2, docs/studies/health.md
 * 3.1). WHY: after 1980 every death came from AgeBand's base with no cause
 * named, and the base was today's rate in every year from 1900, so heart
 * disease's 1950s and cancer's 1988 were in the game unnamed and flat, and no
 * row could move them. Heart disease, stroke, cancer, diabetes and kidney
 * failure now each name Canada's 2024 rate in a band as a share of the band's
 * base, and each carries a history factor H (its age-standardized rate in a
 * year over today's), which moves the base by baseFactor(): 1 + the sum of
 * share x (H x ahead() - 1), exactly 1 from 2024 on and for the bands the swing
 * sets. Pneumonia, TB and children's diarrhoea name today's level the same way
 * with H = 1 (R6-G-K call 2): their history is R0b's excess above. The base's
 * dead are named by book(): each share of them, and the rest unnamed, "other
 * causes", summing to the base by band.
 *
 * POLIO IS A CAUSE OF 1900'S KIND, ON CANADA'S OWN YEARS (MED4,
 * docs/studies/health.md 5). WHY: polio's epidemics, 1937's and 1953's, were
 * nowhere in the game, and the polio vaccine (M3) moved nothing. It is an
 * excess above today's level, as the seven are, but its history is a figure a
 * year (polioHistory()), its season July to November, and its deaths move up
 * in age from 1926's pattern to 1953's (polioShift()). M3 is its step.
 */
public class CausesOfDeath {

    /** The seven causes of 1900, today's five (MED2) and polio (MED4), each at the end in its turn (saves are indexed by the order), in the order every array here is indexed. */
    public enum Cause {
        TYPHOID("typhoid"),
        DIARRHOEA("summer diarrhoea"),
        OUTBREAK("childhood outbreaks"),
        TB("tuberculosis"),
        PNEUMONIA("pneumonia"),
        CHILDBIRTH("childbirth"),
        INFLUENZA("the 1918 influenza"),
        HEART("heart disease"),
        STROKE("stroke"),
        CANCER("cancer"),
        DIABETES("diabetes"),
        KIDNEY("kidney failure"),
        POLIO("polio");

        private final String label;

        Cause(String label) { this.label = label; }

        public String label() { return label; }

        /** One of today's causes (MED2): a named share of the base with a history factor, and no 1900 rate of its own. Polio, after them, is of 1900's kind. */
        public boolean isToday() { return ordinal() >= HEART.ordinal() && ordinal() <= KIDNEY.ordinal(); }
    }

    private static final Cause[] CAUSES = Cause.values();
    private static final AgeBand[] BANDS = AgeBand.values();

    /** The causes of 1900's kind, each an excess above today's level: R0b's seven and polio (MED4), in the enum's order. */
    public static final List<Cause> OF_1900 = List.of(Cause.TYPHOID, Cause.DIARRHOEA, Cause.OUTBREAK, Cause.TB,
            Cause.PNEUMONIA, Cause.CHILDBIRTH, Cause.INFLUENZA, Cause.POLIO);

    /** Today's causes (MED2), in the enum's order. */
    public static final List<Cause> TODAYS = List.of(Cause.HEART, Cause.STROKE, Cause.CANCER, Cause.DIABETES, Cause.KIDNEY);

    /* ===================================================================
       1900's NUMBERS - all-ages rates, and who they fall on
       =================================================================== */

    /**
     * Canada's 1901 people by band, in band order (est., from the census's
     * five-year groups); it turns an all-ages rate into a band's.
     */
    public static final double[] PEOPLE_1901 = {.143, .154, .102, .566, .032, .003};

    /**
     * Polio's death rate before Canada's own years begin in 1927, per 100,000
     * people a year, all ages: the low end of the ordinary years' 0.5 to 2.0
     * [PO-8] (est., health.md 5).
     */
    public static final double POLIO_1900 = .5;

    /**
     * The 1900 death rate of each cause, per 100,000 people a year, all ages.
     * Typhoid is Toronto 1910 [TOR-W]; summer diarrhoea the US 1900 [GOR53];
     * the childhood outbreaks the US 1900's 243 per 100,000 children under 15
     * times the under-15s' .338 share of 1901's people; TB Canada 1901
     * [LAC-TB]; pneumonia the US 1900's influenza and pneumonia [VCU].
     * Childbirth and the influenza have their own dials below, so 0 here, and
     * today's five have no 1900 excess (their path is todayHistory()). Polio
     * is POLIO_1900.
     */
    public static final double[] RATE_1900 = {40.8, 155, 82, 180, 202, 0, 0, 0, 0, 0, 0, 0, POLIO_1900};

    /**
     * The share of each cause's deaths that falls on each band, in band order
     * (est.; each 1900 cause's row sums to 1, today's five have none): who died
     * of it in 1900, judged from each disease's age pattern. Polio's is 1926's,
     * the first there is, held back to 1900 (polioShares()).
     */
    public static final double[][] DEATH_SHARE = {
        /* TYPHOID   */ {.03, .12, .12, .68, .05, 0},
        /* DIARRHOEA */ {.85, .02, 0, .05, .06, .02},
        /* OUTBREAK  */ {.65, .32, .03, 0, 0, 0},
        /* TB        */ {.05, .04, .10, .73, .07, .01},
        /* PNEUMONIA */ {.35, .03, .02, .30, .20, .10},
        /* CHILDBIRTH*/ {0, 0, 0, 1, 0, 0},
        /* INFLUENZA */ {.10, .05, .07, .70, .06, .02},
        /* HEART     */ {0, 0, 0, 0, 0, 0},
        /* STROKE    */ {0, 0, 0, 0, 0, 0},
        /* CANCER    */ {0, 0, 0, 0, 0, 0},
        /* DIABETES  */ {0, 0, 0, 0, 0, 0},
        /* KIDNEY    */ {0, 0, 0, 0, 0, 0},
        /* POLIO     */ polioShares(1926)
    };

    /**
     * Mothers dying in childbirth per 1,000 live births in 1900: Canada 1921's
     * 4.7, the first figure there is, held back to 1900 [SC-B51].
     */
    public static final double MOTHERS_1900 = 4.7;

    /** The 1918 influenza killed .6% of the people: about 50,000 Canadians [FLU-W]. */
    public static final double INFLUENZA_DEATHS = .006;

    /** A quarter of the people were ill in the 1918 influenza (est.). */
    public static final double INFLUENZA_SICK = .25;

    /** The first month of the influenza: October 1918. */
    public static final int INFLUENZA_FIRST = monthOf(1918, 10);

    /** The last month of the influenza: March 1920, its third wave. */
    public static final int INFLUENZA_LAST = monthOf(1920, 3);

    /* the game month of a calendar month: game month 1 is January 1900 */
    private static int monthOf(int year, int monthOfYear) {
        return (year - CityCalendar.EPOCH_YEAR) * 12 + monthOfYear;
    }

    /* The three waves: October-December 1918 (.35, .35, .10 of the dead and the sick),
       January-April 1919 (.03 each), January-March 1920 (.08 between them). */
    private static final int[] FLU_MONTHS = {
        monthOf(1918, 10), monthOf(1918, 11), monthOf(1918, 12),
        monthOf(1919, 1), monthOf(1919, 2), monthOf(1919, 3), monthOf(1919, 4),
        monthOf(1920, 1), monthOf(1920, 2), monthOf(1920, 3)
    };
    private static final double[] FLU_SHARES = {
        .35, .35, .10, .03, .03, .03, .03, .08 / 3, .08 / 3, .08 / 3
    };

    /* ===================================================================
       SEASONS - each averages exactly 1 over a year
       =================================================================== */

    /** Summer diarrhoea in July, August and September is two and a half times a mean month's. */
    public static final double DIARRHOEA_SUMMER = 2.5;

    /** ...and in the other nine months, what makes the year average 1. */
    public static final double DIARRHOEA_REST = (12 - 3 * DIARRHOEA_SUMMER) / 9;

    /** Pneumonia in December, January, February and March is one and six-tenths a mean month's. */
    public static final double PNEUMONIA_WINTER = 1.6;

    /** ...and in the other eight months, what makes the year average 1. */
    public static final double PNEUMONIA_REST = (12 - 4 * PNEUMONIA_WINTER) / 8;

    /**
     * Polio's share of a year's deaths that falls from July to November [PO-8]: 93.8% of the cases, 1942-51, in
     * the US divisions on Canada's border, East North Central and New England, each 93.8% [PO-32, Table 9]; no
     * Canadian count by month was found (MED4), and the dead are taken to follow the cases.
     */
    public static final double POLIO_SEASON_SHARE = .938;

    /** Polio in July, August, September, October and November is this many times a mean month's... */
    public static final double POLIO_SUMMER = 12 * POLIO_SEASON_SHARE / 5;

    /** ...and in the other seven months, what makes the year average 1. */
    public static final double POLIO_REST = (12 - 5 * POLIO_SUMMER) / 7;

    /* ===================================================================
       OUTBREAKS - Health's, the same ones
       =================================================================== */

    /**
     * The long-run mean of Health's unmitigated outbreakSeverity, so that the
     * childhood outbreaks' rate, which is 1900's on average, rises and falls
     * with the outbreaks the city actually has. An outbreak lasts as many months
     * as its peak, decayed by OUTBREAK_DECAY, stays at or above OUTBREAK_FLOOR;
     * the next one is rolled the month this one ends and then every month at
     * OUTBREAK_CHANCE. So the mean is the sum of the decay series over the
     * outbreak, averaged over the peaks Health draws, divided by the expected
     * cycle: the outbreak's months plus the quiet months before the next roll
     * comes up. CausesOfDeathCheck runs Health alone and measures it.
     */
    public static final double OUTBREAK_MEAN_SEVERITY = meanOutbreakSeverity();

    private static double meanOutbreakSeverity() {
        int steps = 20_000;
        double severityMonths = 0, months = 0;
        for (int i = 0; i < steps; i++) {
            double peak = Health.OUTBREAK_MIN_PEAK
                    + (i + .5) / steps * (Health.OUTBREAK_MAX_PEAK - Health.OUTBREAK_MIN_PEAK);
            double severity = peak;
            for (int k = 0; k < 1200 && severity >= Health.OUTBREAK_FLOOR; k++) {
                severityMonths += severity;
                months++;
                severity *= Health.OUTBREAK_DECAY;
            }
        }
        double quiet = (1 - Health.OUTBREAK_CHANCE) / Health.OUTBREAK_CHANCE;
        return (severityMonths / steps) / (months / steps + quiet);
    }

    /* ===================================================================
       THE CITY'S CONDITIONS - est., each multiplies a cause above history's path
       =================================================================== */

    /** TB is 1 + 2 x the hungry share higher: hunger is what lets it take hold (est.). */
    public static final double TB_HUNGER = 2.0;

    /** Summer diarrhoea is 1 + 1 x the hungry share higher (est.). */
    public static final double DIARRHOEA_HUNGER = 1.0;

    /**
     * TB, pneumonia and childbirth are 1 + .5 x the share with no general care
     * higher (est.), for teenagers and over: babies' and children's care is
     * childcare's, "one care type per band" (Healthcare).
     */
    public static final double UNCARED = .5;

    /** All the multipliers on one cause together never come to more than this (est.). */
    public static final double CONDITION_CAP = 3.0;

    /**
     * The splitting bands' causes never name more than this share of the swing's
     * excess (est.): the children's shares sum to about 1.05 at the game's own
     * rates, and a cause cannot take more than the swing holds.
     */
    public static final double MAX_SPLIT = .9;

    /* ===================================================================
       HISTORY - Canada's observed rates, as a factor of the 1900 rate
       =================================================================== */

    /* Each cause's knots: {decimal year, factor of the 1900 rate}. Linear between,
       1 before the first, the last one's after it. Indexed like Cause. */
    private static final double[][][] KNOTS = {
        /* TYPHOID */ {
            {1900, 1},
            {1910, 1},              // Toronto 1910: 40.8, the level 1900 starts from [TOR-W]
            {1915, 1 / 40.8},       // chlorination, catalogue row PE9: Toronto 40.8 to 1.0
            {1950, .5 / 40.8},      // about 0 by 1946-50 [SC-B35]; 0.5 (est.)
            {1980, 0}
        },
        /* DIARRHOEA */ {
            {1900, 1},
            {1923, 72 / 155.0},     // Canada 1921-25: 72 [SC-B35]
            {1948, 14 / 155.0},     // Canada 1946-50: 14 [SC-B35]
            {1980, 0}
        },
        /* OUTBREAK */ {
            {1900, 1},
            {1923, .44},            // Canada 1921-25's 47 with typhoid, less typhoid's (est.)
            {1948, .055},           // 5 of 1946-50 [SC-B35]; diphtheria toxoid, catalogue row PM3, from 1925
            {1980, 0}
        },
        /* TB */ {
            {1900, 1},
            {1948, 37 / 180.0},     // Canada 1946-50: 37 [SC-B35]
            {1952, 37 / 180.0 * .26}, // streptomycin, catalogue row PM6, Canada 1948: deaths in six months 27% to 7%
            {1980, 0}
        },
        /* PNEUMONIA */ {
            {1900, 1},
            {1923, 141 / 202.0},    // Canada 1921-25: 141 [SC-B35]
            {1937, .62},            // est.
            {1940, .465},           // sulfa, catalogue row PM4, 1937: -17% to -32%, -25% taken
            {1948, 55 / 202.0},     // Canada 1946-50: 55 [SC-B35]
            {1980, 0}
        },
        /* CHILDBIRTH */ {
            {1900, 1},
            {1921, 1},              // Canada 1921: 4.7 [SC-B51]
            {1930, 5.8 / 4.7},      // Canada 1930: 5.8, the rise
            {1937, 5.8 / 4.7},
            {1940, 5.8 * .7 / 4.7}, // sulfa, catalogue row PM4: -24% to -36%, -30% taken
            {1944, 2.8 / 4.7},      // penicillin, catalogue row PM5: 2.8
            {1950, 1.1 / 4.7},      // Canada 1950: 1.1 [SC-B51]
            {1980, 0}
        },
        /* INFLUENZA */ {},         // 1 always: its months carry it
        /* HEART     */ {{1900, 0}},  // today's five have no 1900 excess: their path is todayHistory()
        /* STROKE    */ {{1900, 0}},
        /* CANCER    */ {{1900, 0}},
        /* DIABETES  */ {{1900, 0}},
        /* KIDNEY    */ {{1900, 0}},
        /* POLIO     */ {}          // a figure a year, Canada's own: polioHistory()
    };

    /**
     * A cause's factor of its 1900 rate in a game month: the knots joined in a
     * straight line over the decimal year, 1 before the first, and 0 from 1980
     * on. Never negative. The influenza is 1 always: influenzaShare() carries it.
     * Today's five are 0 always: they have no 1900 rate (todayHistory() is theirs).
     * Polio's is a figure a year, Canada's own (polioHistory(), MED4).
     */
    public static double history(Cause cause, int month) {
        if (cause == null) return 0;
        if (cause == Cause.POLIO) return polioHistory(month);
        double[][] knots = KNOTS[cause.ordinal()];
        if (knots.length == 0) return 1;
        double year = CityCalendar.yearOf(month) + (CityCalendar.monthOfYear(month) - 1) / 12.0;
        if (year <= knots[0][0]) return Math.max(0, knots[0][1]);
        for (int i = 1; i < knots.length; i++) {
            if (year < knots[i][0]) {
                double span = knots[i][0] - knots[i - 1][0];
                double t = (year - knots[i - 1][0]) / span;
                return Math.max(0, knots[i - 1][1] + t * (knots[i][1] - knots[i - 1][1]));
            }
        }
        return Math.max(0, knots[knots.length - 1][1]);
    }

    /** The influenza's share of its dead and its sick that fell in this game month: 0 outside its ten. */
    public static double influenzaShare(int month) {
        for (int i = 0; i < FLU_MONTHS.length; i++) if (FLU_MONTHS[i] == month) return FLU_SHARES[i];
        return 0;
    }

    /** The share of the people sick of the influenza this month: slice 2 puts it on Health's rate. */
    public static double influenzaSick(int month) {
        return INFLUENZA_SICK * influenzaShare(month);
    }

    /** A cause's season in a game month: its mean is 1 over a year, and it is 1 for every cause without one. */
    public static double season(Cause cause, int month) {
        int m = CityCalendar.monthOfYear(month);
        if (cause == Cause.DIARRHOEA) return m >= 7 && m <= 9 ? DIARRHOEA_SUMMER : DIARRHOEA_REST;
        if (cause == Cause.PNEUMONIA) return m == 12 || m <= 3 ? PNEUMONIA_WINTER : PNEUMONIA_REST;
        if (cause == Cause.POLIO) return m >= 7 && m <= 11 ? POLIO_SUMMER : POLIO_REST;
        return 1;
    }

    /* ===================================================================
       POLIO (MED4) - Canada's own years, and the deaths' move up in age
       =================================================================== */

    /** The first of Canada's own years of polio; before it the rate is POLIO_1900. */
    public static final int POLIO_FIRST_YEAR = 1927;

    /*
     * Canada's polio, a year to a slot from 1927 to 1965 (health.md 5): PHAC's notified cases [PO-1], their rate per
     * 100,000 people [PO-1], and the deaths where the DBS Year Books give them [PO-3 to PO-7], -1 where none was
     * found. From 1966 there are none: three cases in 1966, none dead of acute polio 2000-2024 [PO-1, PO-19].
     */
    private static final int[] POLIO_CASES = {
        /* 1927 */ 609, 787, 770, 1027, 1342, 956, 255, 520, 363, 978,
        /* 1937 */ 3905, 577, 359, 192, 1881, 687, 327, 722, 384, 2527,
        /* 1947 */ 2291, 1168, 2458, 911, 2568, 2334, 5384, 1526, 584, 404,
        /* 1957 */ 185, 249, 1887, 909, 188, 88, 122, 19, 3
    };
    private static final double[] POLIO_CASE_RATE = {
        /* 1927 */ 6.39, 8.09, 7.69, 10.07, 12.95, 9.11, 2.40, 4.85, 3.35, 8.94,
        /* 1937 */ 35.41, 5.18, 3.19, 1.69, 16.37, 5.90, 2.78, 6.05, 3.19, 20.60,
        /* 1947 */ 18.29, 9.13, 18.31, 6.66, 18.36, 16.17, 36.33, 10.00, 3.73, 2.52,
        /* 1957 */ 1.12, 1.46, 10.79, 5.09, 1.03, 0.47, 0.64, 0.10, 0.02
    };
    private static final int[] POLIO_DEATHS = {
        /* 1927 */ -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
        /* 1937 */ -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
        /* 1947 */ -1, -1, -1, 41, 162, 311, 481, -1, -1, -1,
        /* 1957 */ 26, 26, 182, 83, -1, -1, 16, 5, -1
    };

    /**
     * The last year PHAC's file counts every notified case: it agrees with Rutty's all-case series to 1946, and from
     * 1949, when paralytic and non-paralytic cases were reported apart, it carries the paralytic only (the sheet's
     * reading, PO-1 and PO-2; REV-MED4).
     */
    public static final int POLIO_ALL_CASES_TO = 1948;

    /**
     * About one notified case in eighteen died: 481 of 1953's 8,736 cases in all, the Year Book's own pair [PO-3];
     * a year to POLIO_ALL_CASES_TO with no deaths found takes PHAC's all-case rate times this (est., REV-MED4).
     */
    public static final double POLIO_DEATHS_PER_NOTIFIED = 481.0 / 8_736;

    /**
     * About one paralytic case in ten died: 481 of 1953's 4,963 paralytic cases, the Year Book's own pair [PO-3];
     * a later year with no deaths found (1949, 1954-56, 1961-62) takes PHAC's paralytic rate times this (est., health.md 5).
     */
    public static final double POLIO_DEATHS_PER_PARALYTIC = 481.0 / 4_963;

    /**
     * Canada's polio deaths per 100,000 people in a calendar year: POLIO_1900 before 1927; from 1927 to 1965 the
     * Year Books' deaths over the people PHAC's rate is of (its cases over its rate), or, where no deaths were found,
     * PHAC's rate times the deaths per case of what it counts: POLIO_DEATHS_PER_NOTIFIED to POLIO_ALL_CASES_TO,
     * POLIO_DEATHS_PER_PARALYTIC after; none from 1966.
     */
    public static double polioPer100k(int year) {
        if (year < POLIO_FIRST_YEAR) return POLIO_1900;
        int i = year - POLIO_FIRST_YEAR;
        if (i >= POLIO_CASES.length) return 0;
        double rate = POLIO_CASE_RATE[i];
        if (POLIO_DEATHS[i] >= 0) return POLIO_DEATHS[i] * rate / POLIO_CASES[i];
        return rate * (year <= POLIO_ALL_CASES_TO ? POLIO_DEATHS_PER_NOTIFIED : POLIO_DEATHS_PER_PARALYTIC);
    }

    /** The last of Canada's own years of polio: none die of it after. */
    public static int polioLastYear() { return POLIO_FIRST_YEAR + POLIO_CASES.length - 1; }

    /** Polio's factor of POLIO_1900 in a game month: its calendar year's figure, the same in every month of the year (the season shapes the months). */
    public static double polioHistory(int month) {
        return polioPer100k(CityCalendar.yearOf(month)) / POLIO_1900;
    }

    /** In 1926, 70% of polio's dead were children under fifteen [PO-3]... */
    public static final double POLIO_UNDER_15_1926 = .70;

    /** ...in 1953, 30% [PO-3]... */
    public static final double POLIO_UNDER_15_1953 = .30;

    /** ...and in 1953, 60.9% were over twenty [PO-3]... */
    public static final double POLIO_OVER_20_1953 = .609;

    /** ...and in 1926 the fifteen-and-over split as in 1953 (est.: no figure for 1926 was found). */
    public static final double POLIO_OVER_20_1926 = (1 - POLIO_UNDER_15_1926) * POLIO_OVER_20_1953 / (1 - POLIO_UNDER_15_1953);

    /** Texas's 1952 polio deaths: 26% under five [PO-33]... */
    public static final double POLIO_UNDER_5 = 26;

    /** ...18% at five to nine... */
    public static final double POLIO_5_TO_9 = 18;

    /** ...and 9% at ten to fourteen: the one split of the under-fifteens' deaths by age found, taken for both years (est.). */
    public static final double POLIO_10_TO_14 = 9;

    /** The over-twenties' deaths are counted to seventy (est.): none was found by age past twenty, and polio took the young and the young adults [PO-2, PO-8]. */
    public static final int POLIO_OLDEST = 70;

    /** The years of the two patterns: 1926's held back to 1900, 1953's held after it, linear between (est., health.md 5). */
    public static final int POLIO_AGES_FROM = 1926, POLIO_AGES_TO = 1953;

    /**
     * The share of polio's dead in each band in a calendar year, in band order, summing to 1: the under-fifteens,
     * the fifteen to nineteens and the over-twenties of the year's pattern, the under-fifteens split as Texas's 1952
     * dead, each age group spread evenly over its years and cut at the bands' birthdays (est.). Reads only
     * constants, so DEATH_SHARE can take 1926's at its own initialisation.
     */
    public static double[] polioShares(int year) {
        double t = Math.max(0, Math.min(1, (year - POLIO_AGES_FROM) / (double) (POLIO_AGES_TO - POLIO_AGES_FROM)));
        double under15 = POLIO_UNDER_15_1926 + t * (POLIO_UNDER_15_1953 - POLIO_UNDER_15_1926);
        double over20 = POLIO_OVER_20_1926 + t * (POLIO_OVER_20_1953 - POLIO_OVER_20_1926);
        double young = POLIO_UNDER_5 + POLIO_5_TO_9 + POLIO_10_TO_14;
        double[][] groups = {           // {from, to (not included), share of the dead}
            {0, 5, under15 * POLIO_UNDER_5 / young},
            {5, 10, under15 * POLIO_5_TO_9 / young},
            {10, 15, under15 * POLIO_10_TO_14 / young},
            {15, 20, 1 - under15 - over20},
            {20, POLIO_OLDEST, over20}
        };
        AgeBand[] bands = AgeBand.values();
        double[] out = new double[bands.length];
        for (AgeBand b : bands) {
            for (double[] g : groups) {
                double overlap = Math.min(g[1], b.getToAge()) - Math.max(g[0], b.getFromAge());
                if (overlap > 0) out[b.ordinal()] += g[2] * overlap / (g[1] - g[0]);
            }
        }
        return out;
    }

    /**
     * Polio's move up in age in a band and game month: the band's share of the year's dead over 1926's, which
     * DEATH_SHARE holds and rate1900() reads; 1 before 1927 and in a band 1926's pattern gives none.
     */
    public static double polioShift(AgeBand band, int month) {
        if (band == null) return 1;
        double then = DEATH_SHARE[Cause.POLIO.ordinal()][band.ordinal()];
        return then > 0 ? polioShares(CityCalendar.yearOf(month))[band.ordinal()] / then : 1;
    }

    /* ===================================================================
       THE MEDICAL ROWS' STEPS (R2f) - history's, brought forward by a find
       =================================================================== */

    /*
     * R0b call 3: "R2 turns the named steps into the city's finds". Each step
     * below is one catalogue row's part of a cause, with the factor it leaves
     * and when history took it (a straight ramp, as the knots are). History's
     * path already holds every step on its date, so a city that finds nothing
     * here, and every city founded the default way, dies on that path to the
     * bit. A city that found a row N months before the world takes its step N
     * months early: the cause is history's times (1 - (1 - factor) x the city's
     * ramp) over (1 - (1 - factor) x history's), which is 1 again once
     * history's ramp is done. Only the rows the knots name, and the two whose
     * figures the studies give, have a step; see docs/queue/R2f-notes.md for
     * the rows with nothing behind them.
     */

    /** Pasteurised milk (PM1) leaves TB at this factor: about 15% of TB cases came from dairy, c.1900 [MOH-MILK]. */
    public static final double MILK_TB = .85;

    /** The milk's step starts in history at Toronto's by-law, June 1914 [TOR-MILK]... */
    public static final double MILK_FROM = 1914 + 5 / 12.0;

    /** ...and takes this many years, a city's milk being pasteurised within a year of its by-law (est.). */
    public static final double MILK_YEARS = 1;

    /**
     * The diphtheria toxoid (PM3) leaves the childhood outbreaks at this factor:
     * diphtheria killed 40.3 per 100,000 in the US in 1900 [MMWR99], of the
     * outbreaks' RATE_1900, and three doses cut its cases at least 90%
     * (Toronto) [CON-R].
     */
    public static final double TOXOID_OUTBREAK = 1 - .9 * 40.3 / RATE_1900[Cause.OUTBREAK.ordinal()];

    /** The toxoid's step starts in history with Connaught's trials, September 1925 [CON-D]... */
    public static final double TOXOID_FROM = 1925 + 8 / 12.0;

    /** ...and ends with Hamilton's 5 cases and no deaths in 1931 [CON-D]. */
    public static final double TOXOID_YEARS = 1931 - TOXOID_FROM;

    /** Sulfa (PM4) leaves pneumonia at this factor: deaths -17% to -32%, US 1937-43, -25% taken [JLS]; the PNEUMONIA knots' 1937 to 1940. */
    public static final double SULFA_PNEUMONIA = .75;

    /** Sulfa leaves mothers' deaths at this factor: -24% to -36%, -30% taken [JLS]; the CHILDBIRTH knots' 1937 to 1940. */
    public static final double SULFA_CHILDBIRTH = .7;

    /** Sulfa's step starts in history in 1937, when Canada had it [SULF]... */
    public static final double SULFA_FROM = 1937;

    /** ...and takes the knots' three years. */
    public static final double SULFA_YEARS = 3;

    /** Penicillin (PM5) leaves mothers' deaths at this factor: 2.8 per 1,000 births in 1944 against sulfa's 1940 level [SC-B51]; the CHILDBIRTH knots' 1940 to 1944. */
    public static final double PENICILLIN_CHILDBIRTH = 2.8 / (5.8 * .7);

    /** Penicillin's step starts in history in 1940, the knot before 1944's... */
    public static final double PENICILLIN_FROM = 1940;

    /** ...and takes the knots' four years. */
    public static final double PENICILLIN_YEARS = 4;

    /** Streptomycin (PM6) leaves TB at this factor: deaths within six months 27% to 7% (MRC trial, 1946-48), .26 taken [STREP]; the TB knots' 1948 to 1952. */
    public static final double STREPTOMYCIN_TB = .26;

    /** Streptomycin's step starts in history in 1948, when Canada had it [R4]... */
    public static final double STREPTOMYCIN_FROM = 1948;

    /** ...and takes the knots' four years. */
    public static final double STREPTOMYCIN_YEARS = 4;

    /*
     * MED3 (docs/studies/health.md 4 and 10.2): the rows on today's causes, by
     * the same rule. History's knots hold each step on its date, so a city that
     * finds nothing dies on history's path, and one that found a row N months
     * ahead takes its step N months early. Two things differ from R2f's steps.
     * A step here acts on its cause's NAMED SHARE OF TODAY'S BASE (todayLevel(),
     * namedShares()), not on an excess of 1900, which has run to nothing by
     * 1980. And it acts ONLY IN THE BANDS WHOSE HISTORY HOLDS IT (MedicineCheck
     * section 8 holds each band's H to falling at least by the step over its
     * ramp): a step where history is flat would take a city that found the row
     * ahead below the level history later reaches, and back up when history
     * caught up. So the heart rows leave the elders alone (their heart disease
     * holds no history here, ELDER_EXCESS being 0 (MED2), and Ontario's
     * decomposition was of ages 25-84 [HD-24]); the cancer rows leave babies
     * and children alone (the swing is their history); PM2 takes the teens and
     * the adults, the old having not improved [DK-9]; and M11 takes the babies,
     * whose pneumonia history now holds it (PNEUMONIA_BABY_H). The rows with
     * nothing by 2024, M14, M15, M16, M18, M21 and M22 (health.md 4, call 5),
     * are dated entries with no step.
     */

    /** The share of heart deaths that were ischaemic heart disease in 2000, c: .77 (HD-1, 2011 standard; health.md 4). */
    public static final double ISCHAEMIC_SHARE_2000 = .77;

    /** The share of heart deaths that were heart attacks in 2004, a: .36 in 2000 falling to .21 in 2023 (HD-1), about .33 in 2004 (health.md 4). */
    public static final double ATTACK_SHARE_2004 = .33;

    /** Ontario's coronary deaths at 25-84 fell 35%, 191 to 125 per 100,000, from 1994 to 2005; the treatments and risk factors below are shares of that fall [HD-24]. */
    public static final double ONTARIO_CORONARY_FALL = .35;

    /**
     * Insulin (PM2) leaves the teens' diabetes at this factor: the US
     * registration states' rate at 15-24, the ages the teens' H reads, fell
     * from 5.0 in 1922 to 2.9 in 1925, -42% [DK-9]. Not the study's table's .54
     * (5-14's and 25-34's -46%): the step is what the teens' history holds.
     */
    public static final double INSULIN_TEEN = 2.9 / 5.0;

    /** ...and the adults' at this factor (est.): the under-35s, about .15 of the band's diabetes deaths in 1921, fell 46% [DK-9]; the old did not improve (health.md 4). */
    public static final double INSULIN_ADULT = 1 - .15 * .46;

    /** Insulin's step starts in history in January 1922, Leonard Thompson's first injection [DK-15]... */
    public static final double INSULIN_FROM = 1922;

    /** ...and takes the three years over which the registration states' rates fell, 1922 to 1925 [DK-9]. */
    public static final double INSULIN_YEARS = 3;

    /** Angioplasty (M7) leaves heart disease at this factor (est.): the first treatment of a heart attack was 8% of Ontario's fall [HD-24], on the ischaemic share. */
    public static final double ANGIOPLASTY_HEART = 1 - .08 * ONTARIO_CORONARY_FALL * ISCHAEMIC_SHARE_2000;

    /** Angioplasty's step starts in history in 1978, the year after Gruentzig's first, September 1977 [HD-41]... */
    public static final double ANGIOPLASTY_FROM = 1978;

    /** ...and takes until 2000 (health.md 4). */
    public static final double ANGIOPLASTY_YEARS = 22;

    /** Statins (M10) leave heart disease at this factor (est.): cholesterol was 23% of Ontario's fall [HD-24], all of it given to statins though part was diet, on the ischaemic share. */
    public static final double STATIN_HEART = 1 - .23 * ONTARIO_CORONARY_FALL * ISCHAEMIC_SHARE_2000;

    /** The statins' step starts in history in 1988, the year after the first (Sep 1987)... */
    public static final double STATIN_FROM = 1988;

    /** ...and takes until 2005 (health.md 4). */
    public static final double STATIN_YEARS = 17;

    /** The workplace smoking ban (L6) leaves heart disease at this factor (est.): heart-attack admissions at a rate ratio of 0.83 a year after a law, pooled [HD-36], taken for deaths, on the heart-attack share. */
    public static final double SMOKING_BAN_HEART = 1 - (1 - .83) * ATTACK_SHARE_2004;

    /**
     * The ban's step starts in history in October 2004, Manitoba's law and the row's own month (research.json L6; the provinces' laws ran 2003
     * to 2006) [HD-40], never before the row: a city that finds it early then takes the ramp from nought at its find (REV-MED3: from January
     * 2004 it took 37.5% of the step at once)...
     */
    public static final double SMOKING_BAN_FROM = 2004 + 9 / 12.0;

    /** ...and takes two years. */
    public static final double SMOKING_BAN_YEARS = 2;

    /** Imatinib (M13) leaves cancer at this factor: chronic myeloid leukaemia was 203 of 2000's 62,672 cancer deaths [CA-1] and about halved, 123 in 2024 (est., against an ageing population) [CA-20]. */
    public static final double IMATINIB_CANCER = 1 - 203.0 / 62_672 * .5;

    /** Imatinib's step starts in history in May 2001, its approval and the row's own month (research.json M13) [CA-23], so a find ahead takes it from nought... */
    public static final double IMATINIB_FROM = 2001 + 4 / 12.0;

    /** ...and takes five years (health.md 4). */
    public static final double IMATINIB_YEARS = 5;

    /** Checkpoint immunotherapy (M17) leaves cancer at this factor (est.): melanoma, 1.53% of cancer deaths, death hazard 0.68 [CA-22]; the other sites' trials were not gathered. */
    public static final double CHECKPOINT_CANCER = 1 - .0153 * (1 - .68);

    /** Its step starts in history in March 2011, ipilimumab's approval and the row's own month (research.json M17) [CA-23], so a find ahead takes it from nought... */
    public static final double CHECKPOINT_FROM = 2011 + 2 / 12.0;

    /** ...and takes five years (health.md 4). */
    public static final double CHECKPOINT_YEARS = 5;

    /** The infants' pneumococcal vaccine (M11) leaves the babies' pneumonia at this factor: admissions under 2 -39% (22-52), US 2004 against 1997-99 [G-M9; health.md 4 has it as G-M8], taken for deaths. */
    public static final double PCV7_PNEUMONIA = 1 - .39;

    /** Its step starts in history in 2002, Canada's first programmes (Alberta, northern Quebec; NACI's statement of January 2002) [PO-25]... */
    public static final double PCV7_FROM = 2002;

    /** ...and takes until 2006, the last large provinces' programmes (Ontario's 2005) being in (est.). */
    public static final double PCV7_YEARS = 4;

    /** Every band. */
    private static final java.util.Set<AgeBand> ALL_BANDS = java.util.Collections.unmodifiableSet(java.util.EnumSet.allOf(AgeBand.class));

    /** The bands that are not swung, where today's causes hold a history: teenagers, adults, seniors, elders. */
    private static final java.util.Set<AgeBand> UNSWUNG = java.util.Collections.unmodifiableSet(
            java.util.EnumSet.of(AgeBand.TEEN, AgeBand.ADULT, AgeBand.SENIOR, AgeBand.ELDER));

    /** Ontario's ages, 25-84, the heart rows' bands: adults and seniors. */
    private static final java.util.Set<AgeBand> HEART_BANDS = java.util.Collections.unmodifiableSet(
            java.util.EnumSet.of(AgeBand.ADULT, AgeBand.SENIOR));

    private static java.util.Set<AgeBand> only(AgeBand band) {
        return java.util.Collections.unmodifiableSet(java.util.EnumSet.of(band));
    }

    /**
     * One row's step on one cause: the row's code, the cause, the factor it
     * leaves, history's ramp (its start, a decimal year, and its length in
     * years), the bands it acts in, and whether it acts on the cause's named
     * share of today's base (MED3) or on its excess of 1900 (R2f).
     */
    public record Step(String code, Cause cause, double factor, double from, double years,
                       java.util.Set<AgeBand> bands, boolean named) {
        /** R2f's: every band, on the excess of 1900. */
        public Step(String code, Cause cause, double factor, double from, double years) {
            this(code, cause, factor, from, years, ALL_BANDS, false);
        }

        /** Whether the step acts in a band. */
        public boolean in(AgeBand band) {
            return band != null && bands.contains(band);
        }
    }

    /**
     * The polio vaccine (M3) leaves polio at this factor: US paralytic cases fell 99.7% in ten years (M3's row
     * [M-M1a]; health.md 5). Polio's deaths only (health.md call 6 (a)): no survivor enters the long-sick pool.
     */
    public static final double SALK_POLIO = 1 - .997;

    /**
     * Its step starts in history in April 1955, when Connaught's Salk vaccine went into Canadian arms (grades 1-3)
     * and the row's own month (research.json M3) [PO-2, PO-3], so a find ahead takes it from nought...
     */
    public static final double SALK_FROM = 1955 + 3 / 12.0;

    /** ...and takes the ten years of the 99.7% (health.md 5). */
    public static final double SALK_YEARS = 10;

    /** Every step, in the catalogue's order: R2f's and MED4's on the excess of 1900, then MED3's on today's base. */
    public static final List<Step> STEPS = List.of(
            new Step("PM1", Cause.TB, MILK_TB, MILK_FROM, MILK_YEARS),
            new Step("PM3", Cause.OUTBREAK, TOXOID_OUTBREAK, TOXOID_FROM, TOXOID_YEARS),
            new Step("PM4", Cause.PNEUMONIA, SULFA_PNEUMONIA, SULFA_FROM, SULFA_YEARS),
            new Step("PM4", Cause.CHILDBIRTH, SULFA_CHILDBIRTH, SULFA_FROM, SULFA_YEARS),
            new Step("PM5", Cause.CHILDBIRTH, PENICILLIN_CHILDBIRTH, PENICILLIN_FROM, PENICILLIN_YEARS),
            new Step("PM6", Cause.TB, STREPTOMYCIN_TB, STREPTOMYCIN_FROM, STREPTOMYCIN_YEARS),
            new Step("M3", Cause.POLIO, SALK_POLIO, SALK_FROM, SALK_YEARS),
            new Step("PM2", Cause.DIABETES, INSULIN_TEEN, INSULIN_FROM, INSULIN_YEARS, only(AgeBand.TEEN), true),
            new Step("PM2", Cause.DIABETES, INSULIN_ADULT, INSULIN_FROM, INSULIN_YEARS, only(AgeBand.ADULT), true),
            new Step("M7", Cause.HEART, ANGIOPLASTY_HEART, ANGIOPLASTY_FROM, ANGIOPLASTY_YEARS, HEART_BANDS, true),
            new Step("M10", Cause.HEART, STATIN_HEART, STATIN_FROM, STATIN_YEARS, HEART_BANDS, true),
            new Step("M11", Cause.PNEUMONIA, PCV7_PNEUMONIA, PCV7_FROM, PCV7_YEARS, only(AgeBand.BABY), true),
            new Step("M13", Cause.CANCER, IMATINIB_CANCER, IMATINIB_FROM, IMATINIB_YEARS, UNSWUNG, true),
            new Step("M17", Cause.CANCER, CHECKPOINT_CANCER, CHECKPOINT_FROM, CHECKPOINT_YEARS, UNSWUNG, true),
            new Step("L6", Cause.HEART, SMOKING_BAN_HEART, SMOKING_BAN_FROM, SMOKING_BAN_YEARS, HEART_BANDS, true));

    /**
     * What a city's finds ahead of the world make of a cause's excess of 1900
     * in a band and game month (R2f): the product over the cause's steps on the
     * excess in the band of (1 - (1 - factor) x q) over (1 - (1 - factor) x p),
     * p history's ramp and q the city's, which is history's moved earlier by
     * the months the city found the row ahead. 1 exactly where the city found
     * none of them ahead (every city founded the default way,
     * MedicalRows.TODAY, and a null).
     */
    public static double ahead(Cause cause, AgeBand band, int month, MedicalRows rows) {
        return ahead(cause, band, month, rows, false);
    }

    /** The same for the cause's named share of today's base (MED3): the steps that act on it. */
    public static double aheadNamed(Cause cause, AgeBand band, int month, MedicalRows rows) {
        return ahead(cause, band, month, rows, true);
    }

    private static double ahead(Cause cause, AgeBand band, int month, MedicalRows rows, boolean named) {
        if (cause == null || band == null || rows == null || rows.isToday()) return 1;
        double year = CityCalendar.yearOf(month) + (CityCalendar.monthOfYear(month) - 1) / 12.0;
        double f = 1;
        for (Step s : STEPS) {
            if (s.cause() != cause || s.named() != named || !s.in(band)) continue;
            int monthsAhead = rows.monthsAhead(s.code());
            if (monthsAhead <= 0) continue;
            double p = clamp01((year - s.from()) / s.years());
            double q = clamp01((year - s.from() + monthsAhead / 12.0) / s.years());
            f *= (1 - (1 - s.factor()) * q) / (1 - (1 - s.factor()) * p);
        }
        return f;
    }

    /* ===================================================================
       RATES AND SPLITS - what a cause was in 1900, band by band
       =================================================================== */

    /**
     * A cause's annual chance of killing a person of a band at 1900's rate:
     * the all-ages rate times the band's share of the dead, over the band's
     * share of the people.
     */
    public static double rate1900(Cause cause, AgeBand band) {
        if (cause == null || band == null) return 0;
        int c = cause.ordinal(), b = band.ordinal();
        return RATE_1900[c] * DEATH_SHARE[c][b] / PEOPLE_1901[b] / 100_000;
    }

    /** True for the bands childcare's swing sets (babies and children): the causes split their excess. */
    public static boolean isSwung(AgeBand band) {
        return band != null && CareType.CHILDCARE.servedBy(band);
    }

    /* the causes that split the swing's excess: childbirth and the influenza never do */
    private static boolean splits(Cause cause) {
        return cause != Cause.CHILDBIRTH && cause != Cause.INFLUENZA;
    }

    private static final double[][] SPLIT = new double[CAUSES.length][BANDS.length];

    static {
        for (AgeBand b : BANDS) {
            if (!isSwung(b)) continue;
            double excess = b.getAnnualMortality() * (Healthcare.CHILDCARE_SWING - 1);
            if (excess <= 0) continue;
            double raw = 0;
            for (Cause c : CAUSES) if (splits(c)) raw += rate1900(c, b) / excess;
            double scale = raw > MAX_SPLIT ? MAX_SPLIT / raw : 1;
            for (Cause c : CAUSES) {
                if (splits(c)) SPLIT[c.ordinal()][b.ordinal()] = rate1900(c, b) / excess * scale;
            }
        }
    }

    /**
     * The share of a swung band's swing excess (its mortality above today's)
     * that this cause takes at 1900: the cause's 1900 rate over the excess at
     * the top of the swing, the band's shares scaled down together so they sum
     * to no more than MAX_SPLIT. 0 for every other band, and for childbirth
     * and the influenza.
     */
    public static double share(Cause cause, AgeBand band) {
        if (cause == null || band == null) return 0;
        return SPLIT[cause.ordinal()][band.ordinal()];
    }

    /** The share of a swung band's excess the causes name together; 0 for any other band. */
    public static double split(AgeBand band) {
        double s = 0;
        for (Cause c : CAUSES) s += share(c, band);
        return s;
    }

    /**
     * The mortality factor the band keeps once the causes have taken their
     * part of the swing: f less the causes' share of the excess above 1. For a
     * band the swing does not set it is f.
     */
    public static double keptFactor(AgeBand band, double f) {
        if (!isSwung(band)) return f;
        return f - split(band) * Math.max(0, f - 1);
    }

    /**
     * The same, with today's level of a swung band moved by its history and
     * steps (todayLevel(), MED3: the babies' pneumonia): kept + (T - 1) where
     * the band keeps today's level and more, kept x T where it keeps less, so
     * only today's level moves and the swing's excess is the swing's. Exactly
     * keptFactor(band, f) where T is 1, and for every band the swing does not
     * set (whose T is baseFactor(), struck before the causes' rates).
     */
    public static double keptFactor(AgeBand band, double f, int month, MedicalRows rows) {
        double kept = keptFactor(band, f);
        if (!isSwung(band)) return kept;
        double t = todayLevel(band, month, rows);
        if (t == 1) return kept;
        return kept >= 1 ? kept + (t - 1) : kept * t;
    }

    /** What a swung band kept before today's level moved it: the inverse of keptFactor(band, f, month, rows), at today's level t. */
    private static double keptBefore(double struck, double t) {
        return struck >= t ? struck - (t - 1) : struck / t;
    }

    /**
     * What the city's conditions make of a cause: hunger for TB and summer
     * diarrhoea, and no general care for TB, pneumonia and childbirth in the
     * bands whose care is general care (not the swung ones); the product never
     * more than CONDITION_CAP and never less than 1. Water is not here: it
     * takes a share of the cause back to 1900's rate, in the history.
     */
    public static double conditions(Cause cause, AgeBand band, double hungry, double generalCoverage) {
        double h = clamp01(hungry), g = clamp01(generalCoverage);
        double m = 1;
        if (cause == Cause.TB) m *= 1 + TB_HUNGER * h;
        if (cause == Cause.DIARRHOEA) m *= 1 + DIARRHOEA_HUNGER * h;
        boolean care = cause == Cause.TB || cause == Cause.PNEUMONIA || cause == Cause.CHILDBIRTH;
        if (care && !isSwung(band)) m *= 1 + UNCARED * (1 - g);
        return Math.min(CONDITION_CAP, m);
    }

    /** Each band's chance of death, the sum over causes of a [cause][band] array. */
    public static double[] bandTotals(double[][] rates) {
        double[] out = new double[BANDS.length];
        if (rates == null) return out;
        for (double[] row : rates) {
            if (row == null) continue;
            for (int b = 0; b < out.length && b < row.length; b++) out[b] += row[b];
        }
        return out;
    }

    /* ===================================================================
       TODAY'S CAUSES (MED2) - named shares of the base, with history's factor
       =================================================================== */

    /**
     * Canada's 2024 death rate of each cause in each band, per 100,000 a year,
     * [cause][band] in band order (docs/studies/health.md 3.1 and 3.7; Statistics
     * Canada 13-10-0394-01, 13-10-0392-01 and 13-10-0933-01). Adults are read as
     * 20-69, the tables' nearest band. Est. where the study marks it: stroke,
     * diabetes and kidney failure below 85 (2024's deaths over the band's
     * people); the young bands' pneumonia and the seniors' 70-74 part of it;
     * the teens' diabetes (4 deaths at 15-19); TB by band (103 deaths, split by
     * the tables' ages); children's diarrhoea the 2020-24 mean (2.4 a year
     * under five; 1 in 2024 is a count, not a rate). The 1900 causes with no
     * level today (typhoid, the outbreaks, childbirth, the influenza) are 0.
     */
    public static final double[][] RATE_2024 = {
        /* TYPHOID   */ {0, 0, 0, 0, 0, 0},
        /* DIARRHOEA */ {.123, .012, 0, 0, 0, 0},
        /* OUTBREAK  */ {0, 0, 0, 0, 0, 0},
        /* TB        */ {0, 0, 0, .141, .839, 2.9},
        /* PNEUMONIA */ {.683, .157, .28, 4.3, 53.5, 436.8},
        /* CHILDBIRTH*/ {0, 0, 0, 0, 0, 0},
        /* INFLUENZA */ {0, 0, 0, 0, 0, 0},
        /* HEART     */ {0, 0, 0, 42.8, 471.8, 2729.6},
        /* STROKE    */ {0, 0, 0, 8.1, 118.7, 665.7},
        /* CANCER    */ {2.2, 2.1, 2.4, 98.4, 892, 2026},
        /* DIABETES  */ {0, 0, .185, 7.2, 62.4, 228.8},
        /* KIDNEY    */ {0, 0, 0, 2.0, 36.7, 213.8},
        /* POLIO     */ {0, 0, 0, 0, 0, 0}     // none dead of acute polio 2000-2024 [PO-19]
    };

    /**
     * Heart disease's history factor, all ages: its age-standardized rate in a
     * year over 2024's 114.5 (health.md 3.2): Canada's own series from 2000
     * [HD-1], Canada's circulatory ratio 1950-2000 chained onto it [HD-5], the
     * US shape before 1950 chained onto 1950 [HD-19] (est.).
     */
    static final double[][] HEART_H = {
        {1900, 2.48}, {1910, 3.23}, {1920, 3.51}, {1930, 4.38}, {1940, 5.23}, {1950, 5.51},
        {1960, 5.32}, {1970, 4.48}, {1980, 3.55}, {1990, 2.48}, {2000, 222.7 / 114.5},
        {2005, 179.9 / 114.5}, {2010, 143.0 / 114.5}, {2015, 130.5 / 114.5}, {2019, 121.9 / 114.5},
        {2023, 118.4 / 114.5}, {2024, 1}
    };

    /** Stroke's, all ages: Canada's 2000/2023 ratio, 2.25, times the US shape before 2000 [HD-1, HD-19] (est.). */
    static final double[][] STROKE_H = {
        {1900, 9.02}, {1910, 8.81}, {1920, 8.81}, {1930, 7.53}, {1940, 6.55}, {1950, 6.68},
        {1960, 6.57}, {1970, 5.46}, {1980, 3.56}, {1990, 2.42}, {2000, 2.25}, {2010, 1.38}, {2024, 1}
    };

    /**
     * Cancer's, all ages, over 2024's 172.5 (health.md 3.3): Canada's own series
     * from 2000 [CA-1], Canada's by-sex series 1950-2000 [CA-5], the US shape
     * before [CA-12] (est.). Below 1 before 1912: fewer people reached the
     * cancer ages, fewer smoked, and part was diagnosis that did not yet exist.
     */
    static final double[][] CANCER_H = {
        {1900, .789}, {1910, .984}, {1920, 1.093}, {1930, 1.200}, {1940, 1.291}, {1950, 1.333},
        {1960, 1.386}, {1970, 1.432}, {1980, 1.467}, {1988, 1.548}, {1990, 1.513}, {2000, 243.2 / 172.5},
        {2005, 230.3 / 172.5}, {2010, 213.2 / 172.5}, {2015, 199.2 / 172.5}, {2020, 184.4 / 172.5},
        {2023, 176.2 / 172.5}, {2024, 1}
    };

    /* Diabetes's, by band (health.md 3.4): the US registration states' rate at the band's ages over Canada's 2024
       rate there before 1940 [DK-9 over DK-2], Canada's age-standardized series from 2000 [DK-1], linear between (est.:
       ICD-6 recoded diabetes in 1949). The teens take the 15-24 rates, with insulin's 1922-25 fall in them.
       MED3: 1922 and 1925 are DK-9's own rows, so that history holds insulin's step (PM2) over its ramp: the
       teens' 15-24 at 5.0 and 2.9; the adults' 45-54 and 55-64 over Canada's 2024 (6.0 and 15.4), the two
       averaged, as the 1900, 1921 and 1939 knots are to their rounding (est.). */
    static final double[][] DIABETES_TEEN_H = {
        {1900, 4.2 / .185}, {1921, 4.8 / .185}, {1922, 5.0 / .185}, {1925, 2.9 / .185}, {1939, 2.3 / .185},
        {2000, 32.0 / 16.5}, {2002, 35.4 / 16.5}, {2010, 24.8 / 16.5}, {2020, 20.6 / 16.5}, {2024, 1}
    };
    static final double[][] DIABETES_ADULT_H = {
        {1900, 2.7}, {1921, 4.2}, {1922, (26.2 / 6.0 + 73.7 / 15.4) / 2}, {1925, (23.1 / 6.0 + 69.8 / 15.4) / 2}, {1939, 4.9},
        {2000, 32.0 / 16.5}, {2002, 35.4 / 16.5}, {2010, 24.8 / 16.5}, {2020, 20.6 / 16.5}, {2024, 1}
    };
    static final double[][] DIABETES_SENIOR_H = {
        {1900, 1.1}, {1921, 2.0}, {1939, 3.5},
        {2000, 32.0 / 16.5}, {2002, 35.4 / 16.5}, {2010, 24.8 / 16.5}, {2020, 20.6 / 16.5}, {2024, 1}
    };
    static final double[][] DIABETES_ELDER_H = {
        {1900, .21}, {1921, .59}, {1939, .90},
        {2000, 32.0 / 16.5}, {2002, 35.4 / 16.5}, {2010, 24.8 / 16.5}, {2020, 20.6 / 16.5}, {2024, 1}
    };

    /** Kidney failure's: Canada's own series from 2000 over 2024's 9.9, held at 2000's before it [DK-1] (est.: the old nephritis bin is in heart disease's and stroke's H already). */
    static final double[][] KIDNEY_H = {
        {2000, 15.5 / 9.9}, {2010, 14.0 / 9.9}, {2011, 11.6 / 9.9}, {2024, 1}
    };

    /**
     * The babies' pneumonia's, named at today's level (MED3): today's over the
     * infants' vaccine's factor before Canada's programmes, falling to today's
     * by their end, so that history holds M11's step (health.md 4). WHY: the
     * babies' pneumonia had no history past 1980 (H = 1, the swing their only
     * history), so a city that found the vaccine early would have dropped below
     * today's level and come back up when history's programmes caught it up.
     */
    static final double[][] PNEUMONIA_BABY_H = {
        {PCV7_FROM, 1 / PCV7_PNEUMONIA}, {PCV7_FROM + PCV7_YEARS, 1}
    };

    /*
     * The elders' heart disease and stroke rose and fell less than all ages
     * did, so the elders take only a fraction k of the all-ages factor's excess
     * over today, 1 + (H - 1) x k.
     * FITTED TO THE LIFE TABLES (MED2; the fit and each error in the notes):
     * the default city played from 1900 (CausesOfDeathCheck, section 15), its
     * elders' deaths a year per person-year, AgeBand's rate as struck (the
     * aged-out at 120 left out), against l85 / T85 of Statistics Canada's
     * abridged tables, both sexes (Nagnur, 89-506, 1986). The knots sit at
     * mid-year, the tables' centre. Each fit reads the base factor the table
     * leaves once the run's own care, sick and 1900 causes are counted: 0.66
     * in 1921, 0.97 in 1951, and 0.77 to 0.97 in 1981 over the three probes
     * with the earlier knots at their fit (1.25 only with every knot at
     * Canada's 2000 ratio, whose elders died faster before 1981 and so strained
     * its care less). Every one is below the 1.02, 1.07 and 1.09 the other four
     * causes' history gives with k at 0, so each fit is 0, the floor: below it,
     * H under 1 would have the elders of the 1950s dying less of heart disease
     * than today's.
     * No knot at 2000: Canada's own by-band ratio there, (1.70 - 1) / (1.945
     * - 1) = 0.741 (HD-3), would lift the elders' heart disease from today's
     * level in 1981 to 1.70 in 2000 and their base from 1.10 to 1.28, while
     * Canada's 85+ died less over those years. Their heart disease fell while
     * what the rest names (dementia among it) rose; the rest has no history
     * here, so k holds at the fit, 0, to 2024 (MED2 review, P2).
     * The elders stand above the tables by the city's elder care (ELDER_SWING:
     * the default city's senior care is thin) and 1900's pneumonia, which no
     * fraction here can close; queued (LTC1).
     */

    /** ...in 1981 none, the fit (the floor), held to 2024... */
    public static final double ELDER_EXCESS_1981 = 0;

    /** ...in 1951 none, the fit (the floor)... */
    public static final double ELDER_EXCESS_1951 = 0;

    /** ...and in 1921 none, the fit (the floor), held back to 1900. */
    public static final double ELDER_EXCESS_1921 = 0;

    private static final double[][] ELDER_EXCESS = {
        {1921.5, ELDER_EXCESS_1921}, {1951.5, ELDER_EXCESS_1951}, {1981.5, ELDER_EXCESS_1981}
    };

    /** A game month as a decimal year, January 1900 being 1900.0. */
    private static double decimalYear(int month) {
        return CityCalendar.yearOf(month) + (CityCalendar.monthOfYear(month) - 1) / 12.0;
    }

    /* knots {year, value} joined in a straight line, the first's value before it and the last's after it; never negative */
    private static double along(double[][] knots, double year) {
        if (year <= knots[0][0]) return Math.max(0, knots[0][1]);
        for (int i = 1; i < knots.length; i++) {
            if (year < knots[i][0]) {
                double t = (year - knots[i - 1][0]) / (knots[i][0] - knots[i - 1][0]);
                return Math.max(0, knots[i - 1][1] + t * (knots[i][1] - knots[i - 1][1]));
            }
        }
        return Math.max(0, knots[knots.length - 1][1]);
    }

    /** A cause's rate today in a band as a share of the band's base, AgeBand's annual rate: RATE_2024 over it; 0 where it names none. */
    public static double todayShare(Cause cause, AgeBand band) {
        if (cause == null || band == null) return 0;
        return RATE_2024[cause.ordinal()][band.ordinal()] / 100_000 / band.getAnnualMortality();
    }

    /** Whether a cause names a share of today's base in any band: today's five, and pneumonia, TB and children's diarrhoea (MED2). */
    public static boolean namedToday(Cause cause) {
        if (cause == null) return false;
        for (AgeBand b : BANDS) if (RATE_2024[cause.ordinal()][b.ordinal()] > 0) return true;
        return false;
    }

    /**
     * A cause's history factor in a band and game month, H: its rate then over
     * today's, 1 from 2024 on. 1 for pneumonia, TB and children's diarrhoea, whose
     * history is R0b's excess (R6-G-K call 2), and for the bands the swing sets,
     * whose history is the swing's excess (health.md 3.1); but the babies'
     * pneumonia, whose infants' vaccine came after 1980, has its own
     * (PNEUMONIA_BABY_H, MED3).
     */
    public static double todayHistory(Cause cause, AgeBand band, int month) {
        if (cause == Cause.PNEUMONIA && band == AgeBand.BABY) return along(PNEUMONIA_BABY_H, decimalYear(month));
        if (cause == null || band == null || !cause.isToday() || isSwung(band)) return 1;
        double year = decimalYear(month);
        return switch (cause) {
            case HEART, STROKE -> {
                double h = along(cause == Cause.HEART ? HEART_H : STROKE_H, year);
                yield band == AgeBand.ELDER ? 1 + (h - 1) * along(ELDER_EXCESS, year) : h;
            }
            case CANCER -> along(CANCER_H, year);
            case DIABETES -> along(switch (band) {
                case TEEN -> DIABETES_TEEN_H;
                case ADULT -> DIABETES_ADULT_H;
                case SENIOR -> DIABETES_SENIOR_H;
                default -> DIABETES_ELDER_H;
            }, year);
            case KIDNEY -> along(KIDNEY_H, year);
            default -> 1;
        };
    }

    /**
     * The factor a band's base takes this month for today's causes' history,
     * health.md 3.1: 1 + the sum over today's five of share x (H x ahead() - 1),
     * less the rest's dialysed whom M4 does not yet serve (restUndialysed()).
     * Exactly 1 where every H x ahead() is 1: the bands the swing sets (theirs
     * is on what they keep, keptFactor(band, f, month, rows)), and every band
     * from 2024 on, so a city past it dies as it did before MED2, to the bit.
     */
    public static double baseFactor(AgeBand band, int month, MedicalRows rows) {
        if (band == null || isSwung(band)) return 1;
        return todayLevel(band, month, rows);
    }

    /**
     * The factor today's level of a band's base takes this month: 1 -
     * restUndialysed() + the sum over the causes it names of share x
     * (H x aheadNamed() - undialysed() - 1). For a band the
     * swing does not set it is baseFactor(); for a swung band it is the babies'
     * pneumonia's history and M11's step alone (MED3), and 1 for the children.
     * Exactly 1 from 2024 on, and in every month where no named cause has a
     * history or a step found ahead.
     */
    public static double todayLevel(AgeBand band, int month, MedicalRows rows) {
        if (band == null) return 1;
        double t = 1 - restUndialysed(band, month, rows);
        for (Cause c : CAUSES) {
            double s = todayShare(c, band);
            if (!(s > 0)) continue;
            double h = namedHistory(c, band, month, rows);
            if (h != 1) t += s * (h - 1);
        }
        return t;
    }

    /**
     * The share of each band's base dead this month that each cause names,
     * [cause][band]. A band the swing does not set: share x H x ahead() over
     * baseFactor() (the base is struck at it). A swung band: share x the part
     * of its factor at today's level, min(1, 1/f), as the swing's excess above
     * today is 1900's, which R0b's causes split and the rest of which stays
     * unnamed. The 1900 causes with no level today name nothing. A swung band
     * whose today's level moves (todayLevel() T not 1: the babies' pneumonia,
     * MED3): share x H x aheadNamed() x min(1, kept) over the struck factor,
     * kept being what the band kept before T moved it (keptBefore()).
     *
     * @param factor the factor the cohorts struck each band's base at (after baseFactor() and keptFactor())
     */
    public static double[][] namedShares(int month, double[] factor, MedicalRows rows) {
        double[][] out = new double[CAUSES.length][BANDS.length];
        for (AgeBand b : BANDS) {
            int bi = b.ordinal();
            if (isSwung(b)) {
                double f = factor != null && bi < factor.length && Double.isFinite(factor[bi]) ? factor[bi] : 1;
                double t = todayLevel(b, month, rows);
                if (t == 1) {
                    double today = f > 1 ? 1 / f : 1;
                    for (Cause c : CAUSES) out[c.ordinal()][bi] = todayShare(c, b) * today;
                } else {
                    double today = Math.min(1, keptBefore(f, t)) / f;
                    for (Cause c : CAUSES) {
                        double s = todayShare(c, b);
                        if (!(s > 0)) continue;
                        out[c.ordinal()][bi] = s * namedHistory(c, b, month, rows) * today;
                    }
                }
            } else {
                double t = baseFactor(b, month, rows);
                for (Cause c : CAUSES) {
                    double s = todayShare(c, b);
                    if (!(s > 0)) continue;
                    out[c.ordinal()][bi] = s * namedHistory(c, b, month, rows) / t;
                }
            }
        }
        return out;
    }

    /** A named cause's H times its named steps found ahead, less kidney failure's dialysed not yet dialysed (undialysed()), in a band and month: what todayLevel() sums. */
    private static double namedHistory(Cause c, AgeBand b, int month, MedicalRows rows) {
        double h = todayHistory(c, b, month);
        double found = aheadNamed(c, b, month, rows);
        if (found != 1) h *= found;
        double u = undialysed(c, b, month, rows);
        if (u != 0) h -= u;
        return h;
    }

    /**
     * The part of a band's named kidney dead today, as a share of today's coded
     * rate, that are the dialysed's: the band's treated incidence today, as
     * Canada's (KidneyPool.INCIDENCE, the US's, at CANADA_OVER_US_INCIDENCE:
     * the coded rate is Canada's; in today's steady pool each treated patient
     * dies once) over its coded rate, at most the whole, and nought where the
     * band names none. Adults and seniors are coded below it (2.0 and 36.7 a
     * 100,000 against 17.6 and 61.8), so all of theirs; the elders' 213.8 is
     * mostly people never dialysed, who died of it before M4 as after (USRDS
     * counts the treated alone, DK-40), so 47.8 of it. WHY CANADA'S (REV-MED5):
     * at the US's 95.3 the elders lost about 47 a 100,000 of never-dialysed
     * from their base before M4, the very people this share keeps.
     */
    public static double dialysedShare(AgeBand b) {
        if (b == null) return 0;
        double coded = RATE_2024[Cause.KIDNEY.ordinal()][b.ordinal()] / 100_000;
        return coded > 0 ? Math.min(1, CANADA_OVER_US_INCIDENCE * KidneyPool.INCIDENCE[b.ordinal()] / coded) : 0;
    }

    /**
     * What a band's named history of a cause loses in a month because dialysis
     * has not yet come: for kidney failure, dialysedShare() times one less M4's
     * ramp (KidneyPool.ramp(), the city's rows), the dialysed whom nobody yet
     * dialyses; nought for every other cause. The babies and children name no
     * kidney rate today, so theirs is nought too and their level stays the
     * swing's (health.md 3.1). WHY (MED5): the dialysed's dying is "already in today's base"
     * (health.md 6), and before M4 the pool books every new patient's death as
     * unserved, so a base that kept today's named share whole at 2000's history
     * counted them twice: 35 a 100,000 in the played city's 1950s against the
     * US's 18.7 in 1950 (NCHS, DK-43; CausesOfDeathCheck 15). Taking out the
     * whole named share instead took the elders' never-dialysed too, and their
     * base then rose from 1981 to 2000, as Canada's 85+ did not.
     */
    public static double undialysed(Cause c, AgeBand b, int month, MedicalRows rows) {
        if (c != Cause.KIDNEY || b == null) return 0;
        double share = dialysedShare(b);
        return share > 0 ? share * (1 - KidneyPool.ramp(month, rows)) : 0;
    }

    /**
     * The share of today's dialysed dying not coded to kidney failure that the
     * certificate codes to causes the base keeps at today's level in every
     * year: hypertensive kidney disease (I12), septicaemia, pneumonia and the
     * rest no history names. US deaths of 2015-19 with end-stage, diabetic or
     * hypertensive kidney disease on the certificate (N18.5, E10.2-E14.2,
     * I12.0, I13.1-2), by underlying cause: 242,567 of the 648,540 not coded
     * to kidney failure (NCHS, CDC WONDER, DK-46). A treated cohort's
     * certificates gave 97 of 250 (Maryland 1980-86, DK-45).
     */
    static final double DIALYSED_REST_SHARE = 242_567.0 / 648_540;

    /** Canada's treated incidence of kidney failure over the US's, all ages, 2023: 200 a million against 399 (USRDS 2025 ADR, chapter 11, DK-47). Today's base is Canada's, the pool's incidence the US's (health.md 6). */
    static final double CANADA_OVER_US_INCIDENCE = 200.0 / 399;

    /**
     * What a band's base loses in a month, as a share of today's annual rate,
     * because dialysis has not yet come for the dialysed whose dying today's
     * base keeps under the rest: DIALYSED_REST_SHARE of the band's treated
     * dying today not coded to kidney failure (Canada's incidence, the pool's
     * by CANADA_OVER_US_INCIDENCE, less the coded part undialysed() takes),
     * times one less M4's ramp. Nought where the coded part holds them all
     * (the elders), for the bands the swing sets (their level is the record's
     * whole, health.md 3.1), and from the ramp's end. WHY (MED5, REV-MED5 P1):
     * heart disease, stroke, cancer and diabetes stand at their record before
     * 1960, which held no dialysed, but the rest stands at today's level in
     * every year, and before M4 the pool books the same patients unserved, so
     * those coded to the rest were counted twice. Taking them from each named
     * cause instead would take them from records that never held them.
     */
    public static double restUndialysed(AgeBand b, int month, MedicalRows rows) {
        if (b == null || isSwung(b)) return 0;
        double coded = RATE_2024[Cause.KIDNEY.ordinal()][b.ordinal()] / 100_000;
        double treated = CANADA_OVER_US_INCIDENCE * KidneyPool.INCIDENCE[b.ordinal()];
        double dying = treated - Math.min(coded, treated);
        if (!(dying > 0)) return 0;
        double ramp = KidneyPool.ramp(month, rows);
        return ramp < 1 ? DIALYSED_REST_SHARE * dying / b.getAnnualMortality() * (1 - ramp) : 0;
    }

    /**
     * The share of each band's base dead this month that no cause names, "other
     * causes", in band order: worked from the shares directly, not as 1 less
     * namedShares(), so that book()'s sum of the two to the base is a check.
     */
    public static double[] restShares(int month, double[] factor, MedicalRows rows) {
        double[] out = new double[BANDS.length];
        for (AgeBand b : BANDS) {
            int bi = b.ordinal();
            double sum = 0;
            for (Cause c : CAUSES) sum += todayShare(c, b);
            if (isSwung(b)) {
                double f = factor != null && bi < factor.length && Double.isFinite(factor[bi]) ? factor[bi] : 1;
                double t = todayLevel(b, month, rows);
                if (t == 1) {
                    out[bi] = 1 - sum * (f > 1 ? 1 / f : 1);
                } else {
                    /* today's level is T of the base, (1 - the shares) of it unnamed, the rest of the struck factor the swing's */
                    double kept = keptBefore(f, t);
                    out[bi] = kept >= 1 ? (f - t + (1 - sum)) / f : (1 - sum) / t;
                }
            } else {
                out[bi] = (1 - sum - restUndialysed(b, month, rows)) / baseFactor(b, month, rows);
            }
        }
        return out;
    }

    /**
     * Each band's dead of its base rate last month, the cohorts' dying less
     * those of illness, violence and the causes of 1900 (PopulationCohorts'
     * own getters, which keep each part's share under the monthly cap).
     */
    public static double[] baseDeaths(PopulationCohorts cohorts) {
        double[] out = new double[BANDS.length];
        if (cohorts == null) return out;
        for (AgeBand b : BANDS) {
            double d = cohorts.getDying(b) - cohorts.getIllnessDeaths(b) - cohorts.getKilled(b) - cohorts.getCauseDeaths(b);
            out[b.ordinal()] = Double.isFinite(d) ? Math.max(0, d) : 0;
        }
        return out;
    }

    /**
     * A cause's death rate in 1900, per 100,000 people a year, all ages: RATE_1900
     * for the causes of 1900, and for today's five the model's own, each band's
     * share of today's base times its H in January 1900, over 1901's people;
     * kidney failure's less its dialysed (undialysed(): nobody is dialysed
     * before M4) and with the pool's whole incidence instead (MED5: nobody is
     * served before M4, so every new patient dies of it).
     */
    public static double ratePer100k1900(Cause cause) {
        if (cause == null) return 0;
        if (!cause.isToday()) return RATE_1900[cause.ordinal()];
        double r = 0;
        for (AgeBand b : BANDS) {
            r += RATE_2024[cause.ordinal()][b.ordinal()] * (todayHistory(cause, b, 1) - undialysed(cause, b, 1, null)) * PEOPLE_1901[b.ordinal()];
            if (cause == Cause.KIDNEY) r += KidneyPool.incidence(b, 1) * 100_000 * PEOPLE_1901[b.ordinal()];
        }
        return r;
    }

    /* ------------------------------ state ------------------------------ */

    private static final int MONTHS = 12;

    /** The dead of each cause booked last month. */
    private final double[] lastDeaths = new double[CAUSES.length];

    /** The dead of each cause since the city began. */
    private final double[] totals = new double[CAUSES.length];

    /** The last twelve months' dead of each cause, one slot to a month, at month % 12. */
    private final double[][] ring = new double[CAUSES.length][MONTHS];

    /** The people sick of TB for a year or more: the long sick of TB, from the month's rates. */
    private double lastTbSick;

    /** The dead of each cause of 1900 booked last month above today's level: the cohorts' fourth competing risk (R0b). */
    private final double[] lastExcess = new double[CAUSES.length];

    /** The base's dead each cause named last month, [cause][band] (MED2). */
    private final double[][] lastNamed = new double[CAUSES.length][BANDS.length];

    /** The base's dead no cause named last month, "other causes", by band. */
    private final double[] lastRest = new double[BANDS.length];

    /** The base's dead last month by band, which the named and the rest split. */
    private final double[] lastBase = new double[BANDS.length];

    /**
     * Held off: no cause kills, and the babies' and children's swing stays
     * whole - the deaths of today, as before R0b. Only for a harness fixture
     * whose condition was sized on those deaths and that a 1900 city's do not
     * give (R0b call 7, R0's call 18's class); the game never sets it, and it
     * is not saved, so a fixture that loads a held-off city into a NEW Game
     * holds it off again. On the same Game it outlives a load (R0g: the
     * Game gives the next city's causes the hold again, and its new Health
     * the influenza's; Game.forgetTheCity()). Game.holdCausesOfDeathOff() also
     * holds off the influenza's sick.
     */
    private boolean heldOff;

    public void holdOff() { heldOff = true; }

    public boolean isHeldOff() { return heldOff; }

    /* ---------------------------- the month ---------------------------- */

    /**
     * Each cause's MONTHLY chance of death in each band this month,
     * [cause][band]: a rate to hand PopulationCohorts as a competing risk.
     * Every cell is finite and not below 0. Anything wrong with the arguments
     * (a null, a length that is not the bands') gives zeros.
     *
     * A band the swing does not set gets the cause at its 1900 rate times
     * history, the city's conditions and the season. A swung band gets the
     * cause's share of the swing's excess this month (its factor above 1 times
     * today's rate), the same other terms. Childbirth is last month's births
     * times the mothers' rate, over the adults; the influenza is its month's
     * dead in every band.
     *
     * @param people            the people in each band, in band order
     * @param mortalityFactor   Healthcare.mortalityFactors(): the swing this month
     * @param pipedWater        the share of the people with piped water
     * @param hungry            the share who go short of food (0 where the last sale measured nobody: no death from it)
     * @param generalCoverage   general care's coverage
     * @param outbreakSeverity  Health's outbreakSeverity this month
     * @param lastBirths        the births last month, a count
     */
    public double[][] rates(int month, double[] people, double[] mortalityFactor,
                            double pipedWater, double hungry, double generalCoverage,
                            double outbreakSeverity, double lastBirths) {
        return rates(month, people, mortalityFactor, pipedWater, hungry, generalCoverage,
                outbreakSeverity, lastBirths, null);
    }

    /**
     * The same, with the medical rows the city found ahead of the world (R2f):
     * each cause's history times ahead(), which is 1 exactly, and not applied,
     * where the city found none of its rows ahead. A null is history's path.
     */
    public double[][] rates(int month, double[] people, double[] mortalityFactor,
                            double pipedWater, double hungry, double generalCoverage,
                            double outbreakSeverity, double lastBirths, MedicalRows rows) {
        return rates(month, people, mortalityFactor, pipedWater, hungry, generalCoverage,
                outbreakSeverity, lastBirths, rows, null);
    }

    /**
     * The same, with kidney failure's unserved (MED5): KidneyPool.month()'s
     * monthly chance by band of dying of kidney failure with no dialysis,
     * which is kidney failure's row of the fourth risk. Today's causes have no
     * excess of history (they are named in the base); this one is the pool's.
     * A null has nobody unserved.
     */
    public double[][] rates(int month, double[] people, double[] mortalityFactor,
                            double pipedWater, double hungry, double generalCoverage,
                            double outbreakSeverity, double lastBirths, MedicalRows rows,
                            double[] kidneyUnserved) {
        double[][] out = new double[CAUSES.length][BANDS.length];
        lastTbSick = 0;
        if (heldOff) return out;
        if (kidneyUnserved != null && kidneyUnserved.length == BANDS.length) {
            for (int b = 0; b < BANDS.length; b++) {
                double v = kidneyUnserved[b];
                out[Cause.KIDNEY.ordinal()][b] = Double.isFinite(v) ? Math.max(0, v) : 0;
            }
        }
        if (people == null || people.length != BANDS.length
                || mortalityFactor == null || mortalityFactor.length != BANDS.length) return out;

        double piped = clamp01(pipedWater);
        double severity = Double.isFinite(outbreakSeverity) ? Math.max(0, outbreakSeverity) : 0;
        double births = Double.isFinite(lastBirths) ? Math.max(0, lastBirths) : 0;
        double adults = people[AgeBand.ADULT.ordinal()];

        for (Cause c : CAUSES) {
            if (c.isToday()) continue;   // today's five have no 1900 excess: they are named in the base (namedShares())
            int ci = c.ordinal();
            double path = history(c, month);
            double season = season(c, month);
            double ratio = c == Cause.OUTBREAK ? severity / OUTBREAK_MEAN_SEVERITY : 1;
            for (AgeBand b : BANDS) {
                int bi = b.ordinal();
                /* the band's steps found ahead (R2f's act in every band), then the water's share back to 1900 */
                double history = path;
                if (c == Cause.POLIO) history *= polioShift(b, month);   // MED4: its dead move up in age, 1926 to 1953
                double found = ahead(c, b, month, rows);
                if (found != 1) history *= found;
                if (c == Cause.TYPHOID || c == Cause.DIARRHOEA) history = piped * history + (1 - piped);
                double v;
                if (c == Cause.CHILDBIRTH) {
                    v = b == AgeBand.ADULT && adults > 0 && Double.isFinite(adults)
                            ? births * MOTHERS_1900 / 1000 * history
                                    * conditions(c, b, hungry, generalCoverage) / adults
                            : 0;
                } else if (c == Cause.INFLUENZA) {
                    v = INFLUENZA_DEATHS * influenzaShare(month) * DEATH_SHARE[ci][bi] / PEOPLE_1901[bi];
                } else {
                    double annual;
                    if (isSwung(b)) {
                        double f = Double.isFinite(mortalityFactor[bi]) ? mortalityFactor[bi] : 1;
                        annual = SPLIT[ci][bi] * b.getAnnualMortality() * Math.max(0, f - 1);
                    } else {
                        annual = rate1900(c, b);
                    }
                    v = annual * history * conditions(c, b, hungry, generalCoverage)
                            * season * ratio / 12;
                }
                out[ci][bi] = Double.isFinite(v) ? Math.max(0, v) : 0;
            }
        }

        /* the TB sick: the deaths over the long sick's monthly chance of dying (R0b call 4) */
        for (AgeBand b : BANDS) {
            double chance = Sickness.deathChance(b);
            double n = people[b.ordinal()];
            if (chance > 0 && n > 0 && Double.isFinite(n)) {
                lastTbSick += n * out[Cause.TB.ordinal()][b.ordinal()] / chance;
            }
        }
        return out;
    }

    /**
     * Books the month's dead by cause. Each band's dead from these causes (the
     * cohorts' count, which the monthly cap may have scaled down) are given out
     * by each cause's share of the band's total rate; a band with no rate has
     * nothing to book. The ring slot at month % 12 is overwritten, so twelve
     * months on it holds the latest twelve. The base's dead are not named:
     * the month's own call is the one below.
     */
    public void book(int month, double[][] rates, double[] causeDeathsByBand) {
        book(month, rates, causeDeathsByBand, null, null, null);
    }

    /**
     * Books the month's dead by cause, the base's named too (MED2): the causes
     * of 1900's excess as above, and each band's base dead split by
     * namedShares() among the causes that name a share of it, the rest unnamed
     * (restShares()). A cause's dead are its excess and its named share
     * together. Nothing of the base is named while the causes are held off.
     *
     * @param baseDeathsByBand the base's dead by band, baseDeaths() of the cohorts; null names nothing
     * @param factor           the factor the cohorts struck the base at, by band
     * @param rows             the medical rows the city found ahead (R2f), or null
     */
    public void book(int month, double[][] rates, double[] causeDeathsByBand,
                     double[] baseDeathsByBand, double[] factor, MedicalRows rows) {
        double[] excess = new double[CAUSES.length];
        boolean shaped = rates != null && rates.length >= CAUSES.length && causeDeathsByBand != null;
        for (int b = 0; shaped && b < BANDS.length && b < causeDeathsByBand.length; b++) {
            double deaths = causeDeathsByBand[b];
            if (!(deaths > 0) || !Double.isFinite(deaths)) continue;
            double total = 0;
            for (int c = 0; c < CAUSES.length; c++) {
                if (rates[c] != null && b < rates[c].length) total += Math.max(0, rates[c][b]);
            }
            if (!(total > 0) || !Double.isFinite(total)) continue;
            for (int c = 0; c < CAUSES.length; c++) {
                if (rates[c] != null && b < rates[c].length) excess[c] += deaths * Math.max(0, rates[c][b]) / total;
            }
        }
        for (double[] row : lastNamed) java.util.Arrays.fill(row, 0);
        java.util.Arrays.fill(lastRest, 0);
        java.util.Arrays.fill(lastBase, 0);
        if (baseDeathsByBand != null && baseDeathsByBand.length == BANDS.length && !heldOff) {
            double[][] shares = namedShares(month, factor, rows);
            double[] rest = restShares(month, factor, rows);
            for (int b = 0; b < BANDS.length; b++) {
                double base = clean(baseDeathsByBand[b]);
                lastBase[b] = base;
                if (!(base > 0)) continue;
                for (int c = 0; c < CAUSES.length; c++) lastNamed[c][b] = base * shares[c][b];
                lastRest[b] = base * rest[b];
            }
        }
        int slot = Math.floorMod(month, MONTHS);
        for (int c = 0; c < CAUSES.length; c++) {
            double dead = excess[c];
            for (int b = 0; b < BANDS.length; b++) dead += lastNamed[c][b];
            lastExcess[c] = excess[c];
            lastDeaths[c] = dead;
            ring[c][slot] = dead;
            totals[c] += dead;
        }
    }

    /* ---------------------------- reading it ---------------------------- */

    /** The dead of one cause booked last month. */
    public double getLastDeaths(Cause cause) { return cause == null ? 0 : lastDeaths[cause.ordinal()]; }

    /** The dead of every cause booked last month. */
    public double getLastDeaths() {
        double s = 0;
        for (double v : lastDeaths) s += v;
        return s;
    }

    /** The dead of the causes of 1900 booked last month above today's level: the cohorts' cause dead (R0b's fourth competing risk). */
    public double getLastExcessDeaths() {
        double s = 0;
        for (double v : lastExcess) s += v;
        return s;
    }

    /** One cause's dead last month above today's level: its part of the cohorts' fourth competing risk. */
    public double getLastExcessDeaths(Cause cause) { return cause == null ? 0 : lastExcess[cause.ordinal()]; }

    /** The base's dead a cause named last month in one band (MED2). */
    public double getLastNamed(Cause cause, AgeBand band) {
        return cause == null || band == null ? 0 : lastNamed[cause.ordinal()][band.ordinal()];
    }

    /** The base's dead no cause named last month in one band: "other causes". */
    public double getLastRest(AgeBand band) { return band == null ? 0 : lastRest[band.ordinal()]; }

    /** The base's dead no cause named last month, every band. */
    public double getLastRest() {
        double s = 0;
        for (double v : lastRest) s += v;
        return s;
    }

    /** The base's dead last month in one band, which the named and the rest split. */
    public double getLastBase(AgeBand band) { return band == null ? 0 : lastBase[band.ordinal()]; }

    /** The dead of one cause in the last twelve months. */
    public double getYearDeaths(Cause cause) {
        if (cause == null) return 0;
        double s = 0;
        for (double v : ring[cause.ordinal()]) s += v;
        return s;
    }

    /** The dead of one cause since the city began. */
    public double getTotalDeaths(Cause cause) { return cause == null ? 0 : totals[cause.ordinal()]; }

    /* ---------------- what belongs to the era (UX9, 2026-12-01) ---------------- */

    /** The fewest dead in twelve months that say a cause has killed: half a person, the books being in fractions. */
    public static final double KILLED = .5;

    /**
     * Whether a cause can kill in this game month: it names a share of today's base (MED2: today's five, and
     * pneumonia, TB and children's diarrhoea, in every year), or its history's factor is above nought, the
     * influenza only in its months.
     */
    public static boolean canKill(Cause cause, int month) {
        return cause != null && (namedToday(cause) || killsAboveToday(cause, month));
    }

    /**
     * Whether a cause of 1900 can kill above today's level in this game month by its history: its excess, R0b's fourth
     * risk, has a history above nought (the influenza only in its months). Never one of today's five, whose history is
     * the base's. Typhoid and summer diarrhoea also kill above it where the water is not piped: diseasesOf1900Down()
     * reads the month's book for that.
     */
    public static boolean killsAboveToday(Cause cause, int month) {
        if (cause == null || cause.isToday()) return false;
        return cause == Cause.INFLUENZA ? influenzaShare(month) > 0 : history(cause, month) > 0;
    }

    /**
     * Whether the diseases of 1900 are down to today's level in this game month: none can kill above it by its history
     * (which takes each excess to nought by 1980), none did in the last month booked (the unpiped water's typhoid and
     * diarrhoea), and none that today's base does not name has killed in the last twelve months. Pneumonia, TB and
     * children's diarrhoea still kill then, at today's level (MED2). So a quiet year before 1980 never says so.
     */
    public boolean diseasesOf1900Down(int month) {
        for (Cause c : OF_1900) {
            if (killsAboveToday(c, month) || getLastExcessDeaths(c) > 0 || !namedToday(c) && hasKilled(c)) return false;
        }
        return true;
    }

    /** The causes of 1900 that still kill once they are down: those that name a share of today's base, in the enum's order. */
    public static List<Cause> of1900StillKilling() {
        List<Cause> out = new java.util.ArrayList<>();
        for (Cause c : OF_1900) if (namedToday(c)) out.add(c);
        return out;
    }

    /** Whether a cause has killed in the last twelve months. */
    public boolean hasKilled(Cause cause) { return getYearDeaths(cause) >= KILLED; }

    /**
     * The causes that belong to this game month's era, in the enum's order: those that have killed in the last twelve
     * months, and those that can kill now. A cause neither killing nor able to (the 1900s' at 2100, the influenza in
     * 1909) is not one of the city's causes of death.
     */
    public List<Cause> belonging(int month) {
        List<Cause> out = new java.util.ArrayList<>();
        for (Cause c : CAUSES) if (hasKilled(c) || canKill(c, month)) out.add(c);
        return out;
    }

    /** The causes that killed in the last twelve months, the one that killed most first. */
    public List<Cause> killers() {
        List<Cause> out = new java.util.ArrayList<>();
        for (Cause c : CAUSES) if (hasKilled(c)) out.add(c);
        out.sort((a, b) -> Double.compare(getYearDeaths(b), getYearDeaths(a)));
        return out;
    }

    /**
     * The people sick of TB for a year or more, as of the last rates() call: the sick of TB's 1900 excess, so none
     * once TB is down to today's level (killsAboveToday); today's TB, named in the base, has no sick of its own here.
     */
    public double getTbSick() { return lastTbSick; }

    /* ------------------------------ saving ------------------------------ */

    /* the state's length: last month's dead, the totals, the ring, the TB sick; then (MED2) last month's excess, the named by band, the rest and the base */
    private static int stateLength() {
        return stateLength(CAUSES.length);
    }

    /* the same for the first n causes of the enum: a save from before a cause was added at the end */
    private static int stateLength(int n) {
        int b = BANDS.length;
        return n + n + n * MONTHS + 1 + n + n * b + b + b;
    }

    /**
     * The state, in order: last month's dead, the totals, the ring (cause by
     * cause), the TB sick; then (MED2) last month's excess of each cause, the
     * base's named dead (cause by cause, band by band), the rest and the base
     * by band. A save from before MED2 has the seven causes of 1900 alone
     * (BEFORE_MED2 numbers), one from before MED4 the twelve with no polio
     * (BEFORE_MED4), and restore() reads each as it was (see there).
     */
    public double[] getState() {
        double[] out = new double[stateLength()];
        int i = 0;
        for (double v : lastDeaths) out[i++] = v;
        for (double v : totals) out[i++] = v;
        for (double[] slot : ring) for (double v : slot) out[i++] = v;
        out[i++] = lastTbSick;
        for (double v : lastExcess) out[i++] = v;
        for (double[] row : lastNamed) for (double v : row) out[i++] = v;
        for (double v : lastRest) out[i++] = v;
        for (double v : lastBase) out[i++] = v;
        return out;
    }

    /** A state from before MED2: the seven causes of 1900's last month, totals and ring, and the TB sick. */
    static final int BEFORE_MED2 = 7 + 7 + 7 * MONTHS + 1;

    /** The causes a save from MED2 to MED3 holds: the seven and today's five, no polio. */
    static final int CAUSES_BEFORE_MED4 = Cause.KIDNEY.ordinal() + 1;

    /** A state from MED2 to MED3: getState()'s layout for those twelve causes. */
    static final int BEFORE_MED4 = stateLength(CAUSES_BEFORE_MED4);

    /**
     * Puts a saved state back. Refused whole, leaving this as it was, on a null
     * or a length that is none of getState()'s, BEFORE_MED4 and BEFORE_MED2: a
     * half-restored ring would give a twelve-month figure that matches no month.
     *
     * A SAVE FROM BEFORE MED2 (the old-saves rule) keeps its seven causes'
     * dead, totals and ring, the first seven of the enum still, and its TB
     * sick; every one of its dead was the fourth risk's excess, so the excess
     * is its last month's dead. Today's causes read nobody dead until the next
     * month names the base: the shares are constants, derived from the month,
     * never saved.
     *
     * A SAVE FROM BEFORE MED4 keeps its twelve causes' state whole, the first
     * twelve of the enum still; polio, added at the end, reads nobody dead.
     */
    public boolean restore(double[] saved) {
        int n = CAUSES.length;
        if (saved != null && saved.length == BEFORE_MED2) {
            reset();
            int old = 7, i = 0;
            for (int c = 0; c < old; c++) lastDeaths[c] = clean(saved[i++]);
            for (int c = 0; c < old; c++) totals[c] = clean(saved[i++]);
            for (int c = 0; c < old; c++) for (int k = 0; k < MONTHS; k++) ring[c][k] = clean(saved[i++]);
            lastTbSick = clean(saved[i++]);
            for (int c = 0; c < old; c++) lastExcess[c] = lastDeaths[c];
            return true;
        }
        if (saved != null && saved.length == BEFORE_MED4) {
            reset();
            read(saved, CAUSES_BEFORE_MED4);
            return true;
        }
        if (saved == null || saved.length != stateLength()) return false;
        read(saved, n);
        return true;
    }

    /* getState()'s layout for the first n causes of the enum, read into this */
    private void read(double[] saved, int n) {
        int nb = BANDS.length;
        int i = 0;
        for (int c = 0; c < n; c++) lastDeaths[c] = clean(saved[i++]);
        for (int c = 0; c < n; c++) totals[c] = clean(saved[i++]);
        for (int c = 0; c < n; c++) for (int k = 0; k < MONTHS; k++) ring[c][k] = clean(saved[i++]);
        lastTbSick = clean(saved[i++]);
        for (int c = 0; c < n; c++) lastExcess[c] = clean(saved[i++]);
        for (int c = 0; c < n; c++) for (int b = 0; b < nb; b++) lastNamed[c][b] = clean(saved[i++]);
        for (int b = 0; b < nb; b++) lastRest[b] = clean(saved[i++]);
        for (int b = 0; b < nb; b++) lastBase[b] = clean(saved[i++]);
    }

    public void reset() {
        java.util.Arrays.fill(lastDeaths, 0);
        java.util.Arrays.fill(totals, 0);
        for (double[] slot : ring) java.util.Arrays.fill(slot, 0);
        lastTbSick = 0;
        java.util.Arrays.fill(lastExcess, 0);
        for (double[] row : lastNamed) java.util.Arrays.fill(row, 0);
        java.util.Arrays.fill(lastRest, 0);
        java.util.Arrays.fill(lastBase, 0);
    }

    private static double clean(double v) {
        return Double.isFinite(v) ? Math.max(0, v) : 0;
    }

    private static double clamp01(double v) {
        return Double.isNaN(v) ? 0 : (v < 0 ? 0 : (v > 1 ? 1 : v));
    }
}
