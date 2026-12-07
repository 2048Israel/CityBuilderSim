package ham.citybuildersim;

import ham.citybuildersim.CausesOfDeath.Cause;

import java.io.PrintStream;
import java.util.Arrays;

/**
 * Proves kidney failure's pool (MED5, KidneyPool): its incidence by band is USRDS's, M4's ramp serves it at general care's coverage
 * from history's month or the city's find, and the new patients it does not serve are kidney failure's dead in the fourth risk.
 *
 * WHY. Before MED5 dialysis (M4) moved nothing: kidney failure was a named share of today's base, held at its 1900 history, and the
 * catalogue's row was typed "moves nothing". health.md 10.4 builds the pool: people enter it at USRDS's incidence by age, dialysis
 * keeps them alive at its own death rate, and a city without dialysis, or without the general care to give it, loses its incidence each
 * year. A pool whose incidence was mistyped, whose ramp ran from the wrong month, or whose unserved never reached the causes of death
 * would move the dying silently, so each is held to its source and to the model's own readings.
 *
 * What this has to prove:
 *
 *   1. the incidence and the dialysis deaths are USRDS's: each band lies within its groups' rates, the bands written out where one group
 *      or two make them, and the bands at the US's 2023 people give A.2's all-ages 378.3 a million
 *   2. the adults' history: the knots are the three adult series' ratios to 2023, held before 1980 and 1 from 2023, the other bands
 *      today's in every month; a city before dialysis dies of kidney failure within the US's record before dialysis, 1950 to 1955, its
 *      elders within the US's 85 and over of 1950-52, and its seniors within the US's 70-85 in each of 1950-52
 *   3. M4's ramp: nought to research.json M4's month, 1 from DIALYSIS_FROM + DIALYSIS_YEARS, the least squares through nought of the
 *      measured served shares and within .1 of each, a default city's on history's, and a find ahead moves it earlier by its months
 *   4. a city with no M4 loses its whole incidence: nobody served, nobody pooled, the year's unserved the bands' people times
 *      incidence, and a city that found M4 ahead loses fewer
 *   5. a fully served city keeps its pool at the dialysis death rate: nobody unserved, the pool's dead the pool times
 *      ON_DIALYSIS_DEATHS' monthly chance, the steady pool a fixed point, and at the US's people it lies between USRDS's 2023 dialysis
 *      and all kidney failure a million
 *   6. the unserved at low coverage: the unserved share is one less the coverage, a fall in coverage keeps the pool, and a month with no
 *      general care, or before M4, takes it
 *   7. the pool ages and leaves with the cohorts at the month's end: what ages leaves one band for the next and nothing is lost, and the leavers' share,
 *      the discharged families' too, leaves each band
 *   8. the causes of death book the unserved as kidney failure: rates() places the row (and the call without it does not), book()
 *      gives kidney failure's excess the unserved, a served city has none, and ratePer100k1900() counts the pool's incidence and
 *      the named rate less its dialysed
 *   9. the save: the state round-trips to the bit, a null or a wrong length is refused and changes nothing, and an empty pool (a save
 *      from before MED5) fills
 *  10. today's named kidney dead hold the dialysed's: each band's dialysed share is its treated incidence at Canada's over its coded rate, at most
 *      the whole; before M4 the base loses it (undialysed()), less as the ramp serves and none from its end; a city that found M4 ahead
 *      names its dialysed earlier; and the elders, whose kidney dead are mostly never dialysed, die no more in 2000 than in 1981
 *  11. today's rest holds the dialysed's dying coded to it: the rest's share of Canada's treated dying not coded to kidney failure leaves
 *      the base before M4 (restUndialysed()), less as the ramp serves and none from its end, nought for the elders and the swung bands;
 *      and the book takes it from other causes, never from a named cause
 *
 * The 1901 city is CausesOfDeathCheck's: Canada's 1901 pyramid at 100,000 people.
 */
public class DialysisCheck {

    static int fails = 0;

    static final PrintStream out = System.out;

    static void check(String label, boolean ok) {
        check(label, ok, null);
    }

    /** The same, with what was found printed under a failure. */
    static void check(String label, boolean ok, String found) {
        if (!ok) fails++;
        out.println(label + " ... " + (ok ? "OK" : "FAIL"));
        if (!ok && found != null) out.println("       found: " + found);
    }

    static void near(String label, double actual, double expected, double tolerance) {
        check(label, Math.abs(actual - expected) <= tolerance,
                String.format("%.12g against %.12g (tolerance %g)", actual, expected, tolerance));
    }

    /** Within a relative tolerance of the expected value. */
    static void nearRel(String label, double actual, double expected, double rel) {
        near(label, actual, expected, rel * Math.abs(expected));
    }

    /* ----- the check's own readings ----- */

    static final AgeBand[] BANDS = AgeBand.values();
    static final int KIDNEY = Cause.KIDNEY.ordinal();

    static int month(int year, int monthOfYear) {
        return PolicyDates.monthOf(year, monthOfYear);
    }

    /** A game month's decimal year, January 1900 being 1900.0. */
    static double decimalYear(int month) {
        return CityCalendar.yearOf(month) + (CityCalendar.monthOfYear(month) - 1) / 12.0;
    }

    /** The first game month whose decimal year is at or after a decimal year. */
    static int monthAtOrAfter(double decimalYear) {
        return 1 + (int) Math.ceil((decimalYear - CityCalendar.EPOCH_YEAR) * 12 - 1e-9);
    }

    /** The 1901 city's people by band, 100,000 in all. */
    static double[] city1901() {
        return CausesOfDeathCheck.people();
    }

    /** The US's 2023 people by band, as KidneyPool splits its groups. */
    static double[] usPeople() {
        double[] p = new double[BANDS.length];
        for (AgeBand b : BANDS) p[b.ordinal()] = KidneyPool.usPeople(b);
        return p;
    }

    /** A band's monthly chance of dying on dialysis. */
    static double q(int b) {
        return AgeBand.monthlyFromAnnual(KidneyPool.ON_DIALYSIS_DEATHS[b]);
    }

    /** A band's month of new patients: its people times its incidence, over twelve. */
    static double entered(double[] people, int b, int month) {
        return people[b] * KidneyPool.incidence(BANDS[b], month) / 12;
    }

    /** A pool holding these people by band, its flows nought. */
    static KidneyPool holding(double[] pool) {
        KidneyPool k = new KidneyPool();
        double[] state = new double[KidneyPool.STATE_LENGTH];
        System.arraycopy(pool, 0, state, 0, pool.length);
        if (!k.restore(state)) throw new IllegalStateException("the fixture's pool was refused");
        return k;
    }

    static double[] pool(KidneyPool k) {
        double[] p = new double[BANDS.length];
        for (AgeBand b : BANDS) p[b.ordinal()] = k.getPool(b);
        return p;
    }

    static double sum(double[] v) {
        double s = 0;
        for (double x : v) s += x;
        return s;
    }

    /** A research that found M4 this many months before the world, as a 1900-way city knows it. */
    static MedicalRows m4Ahead(int monthsAhead) {
        return MedicalRows.of(MedicineCheck.foundAhead(KidneyPool.ROW, monthsAhead), true);
    }

    public static void main(String[] args) {
        sectionOne();
        sectionTwo();
        sectionThree();
        sectionFour();
        sectionFive();
        sectionSix();
        sectionSeven();
        sectionEight();
        sectionNine();
        sectionTen();
        sectionEleven();
        out.println();
        out.println(fails == 0 ? "DialysisCheck: all passed" : "DialysisCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ==================== 1. the incidence and the dialysis deaths are USRDS's ==================== */

    static void sectionOne() {
        out.println("\n--- 1. the incidence and the dialysis deaths are USRDS's ---");
        int groups = KidneyPool.GROUP_FROM.length;
        check("the four USRDS tables have a figure for each of the " + groups + " age groups",
                KidneyPool.PEOPLE_2023.length == groups && KidneyPool.NEW_PER_MILLION_2023.length == groups
                        && KidneyPool.ON_DIALYSIS_2023.length == groups && KidneyPool.DEATHS_PER_1000_2023.length == groups);
        boolean rising = KidneyPool.GROUP_FROM[0] == 0;
        for (int g = 1; g < groups; g++) rising &= KidneyPool.GROUP_FROM[g] > KidneyPool.GROUP_FROM[g - 1];
        check("the groups start at age 0 and rise, the last (85 and over) running to the oldest band's end", rising
                && KidneyPool.GROUP_FROM[groups - 1] == 85 && KidneyPool.width(groups - 1) == AgeBand.ELDER.getToAge() - 85);

        for (AgeBand b : BANDS) {
            double lowNew = Double.MAX_VALUE, highNew = 0, lowDead = Double.MAX_VALUE, highDead = 0;
            for (int age = b.getFromAge(); age < b.getToAge(); age++) {
                int g = KidneyPool.group(age);
                lowNew = Math.min(lowNew, KidneyPool.NEW_PER_MILLION_2023[g]);
                highNew = Math.max(highNew, KidneyPool.NEW_PER_MILLION_2023[g]);
                lowDead = Math.min(lowDead, KidneyPool.DEATHS_PER_1000_2023[g]);
                highDead = Math.max(highDead, KidneyPool.DEATHS_PER_1000_2023[g]);
            }
            double inc = KidneyPool.INCIDENCE[b.ordinal()] * 1e6, dead = KidneyPool.ON_DIALYSIS_DEATHS[b.ordinal()] * 1e3;
            check(String.format("%s's incidence, %.3f a million a year, lies within its groups' A.2 rates (%.1f to %.1f)",
                    b, inc, lowNew, highNew), inc >= lowNew - 1e-9 && inc <= highNew + 1e-9);
            check(String.format("%s's deaths on dialysis, %.2f per 1,000 a year, lie within its groups' H.4 rates (%.1f to %.1f)",
                    b, dead, lowDead, highDead), dead >= lowDead - 1e-9 && dead <= highDead + 1e-9);
        }

        /* the bands one group or two make, written out: babies 0-4 whole and a fifth of 5-9; elders all 85 and over */
        double[] p = KidneyPool.PEOPLE_2023, n = KidneyPool.NEW_PER_MILLION_2023, d = KidneyPool.ON_DIALYSIS_2023, h = KidneyPool.DEATHS_PER_1000_2023;
        near("the babies' incidence is 0-4's and a fifth of 5-9's people at their A.2 rates", KidneyPool.INCIDENCE[AgeBand.BABY.ordinal()],
                (p[0] * n[0] + p[1] / 5 * n[1]) / (p[0] + p[1] / 5) * 1e-6, 1e-15);
        near("the babies' deaths on dialysis are 0-4's and a fifth of 5-9's patients at their H.4 rates", KidneyPool.ON_DIALYSIS_DEATHS[AgeBand.BABY.ordinal()],
                (d[0] * h[0] + d[1] / 5 * h[1]) / (d[0] + d[1] / 5) * 1e-3, 1e-15);
        near("the elders' incidence is A.2's 85 and over, 953.0 a million", KidneyPool.INCIDENCE[AgeBand.ELDER.ordinal()], 953.0e-6, 1e-15);
        near("the elders' deaths on dialysis are H.4's 85 and over, 386.0 per 1,000", KidneyPool.ON_DIALYSIS_DEATHS[AgeBand.ELDER.ordinal()], 386.0e-3, 1e-15);

        /* the all-ages figure: A.2 prints 378.3 a million for 2023, its own total and not a sum of the groups we typed */
        double[] us = usPeople();
        double people = 0, enter = 0;
        for (AgeBand b : BANDS) {
            people += us[b.ordinal()];
            enter += us[b.ordinal()] * KidneyPool.INCIDENCE[b.ordinal()];
        }
        near("the US's 2023 people split into the bands are M.1's people, every group counted once", people, sum(KidneyPool.PEOPLE_2023), 1e-6 * people);
        near("the bands' incidence at the US's 2023 people is A.2's all-ages 378.3 new patients a million", enter / people * 1e6, 378.3, .05);

        /* the bands as the source gives them, to the printed figure: a mistyped group moves one of these */
        double[] incidence = {11.002, 8.195, 16.075, 352.150, 1232.744, 953.0};
        double[] deaths = {77.49, 43.34, 26.62, 127.15, 260.91, 386.0};
        for (AgeBand b : BANDS) {
            near(b + "'s incidence is " + incidence[b.ordinal()] + " a million a year", KidneyPool.INCIDENCE[b.ordinal()] * 1e6, incidence[b.ordinal()], 5e-4);
            near(b + "'s deaths on dialysis are " + deaths[b.ordinal()] + " per 1,000 a year", KidneyPool.ON_DIALYSIS_DEATHS[b.ordinal()] * 1e3, deaths[b.ordinal()], 5e-3);
        }
    }

    /* ==================== 2. the adults' history ==================== */

    static void sectionTwo() {
        out.println("\n--- 2. the adults' history ---");
        double[][] knots = KidneyPool.ADULT_INCIDENCE_H;
        int years = KidneyPool.ADULT_SERIES_YEARS.length;
        check("the knots are the series' years and 2023", knots.length == years + 1 && knots[years][0] == 2023 && knots[years][1] == 1);
        for (int i = 0; i < years; i++) {
            double young = KidneyPool.YOUNG_ADULT_SERIES[i] / KidneyPool.ADULT_2023[0];
            double middle = KidneyPool.MIDDLE_ADULT_SERIES[i] / KidneyPool.ADULT_2023[1];
            double older = KidneyPool.OLDER_ADULT_SERIES[i] / KidneyPool.ADULT_2023[2];
            double lo = Math.min(young, Math.min(middle, older)), hi = Math.max(young, Math.max(middle, older));
            check(String.format("%d's knot, %.4f, is a mean of the three series' ratios to 2023 (%.4f, %.4f, %.4f)",
                    KidneyPool.ADULT_SERIES_YEARS[i], knots[i][1], young, middle, older),
                    knots[i][0] == KidneyPool.ADULT_SERIES_YEARS[i] && knots[i][1] >= lo && knots[i][1] <= hi);
        }
        double[] pinned = {.3021, .7138, 1.0151, 1.0495};
        for (int i = 0; i < years; i++) {
            near(KidneyPool.ADULT_SERIES_YEARS[i] + "'s knot is " + pinned[i], knots[i][1], pinned[i], 5e-5);
        }
        double adult = KidneyPool.INCIDENCE[AgeBand.ADULT.ordinal()];
        boolean held = true;
        for (int m = 1; m <= month(1980, 1); m += 7) held &= KidneyPool.incidence(AgeBand.ADULT, m) == adult * knots[0][1];
        check("the adults' incidence before 1980 is held at 1980's knot", held);
        boolean today = true;
        for (int m = month(2023, 1); m <= month(2100, 12); m += 5) today &= KidneyPool.incidence(AgeBand.ADULT, m) == adult;
        check("the adults' incidence from January 2023 is today's", today);
        near("January 1985's is halfway between 1980's knot and 1990's", KidneyPool.incidence(AgeBand.ADULT, month(1985, 1)),
                adult * (knots[0][1] + knots[1][1]) / 2, 1e-15);
        boolean others = true;
        for (AgeBand b : BANDS) {
            if (b == AgeBand.ADULT) continue;
            for (int m = 1; m <= month(2100, 12); m += 11) others &= KidneyPool.incidence(b, m) == KidneyPool.INCIDENCE[b.ordinal()];
        }
        check("every other band's incidence is today's in every month (their 1980 figures were rationing; 1950-60's nephritis brackets today's)", others);

        /* check reality: the US's crude deaths of nephritis and nephrosis a year, before dialysis (NCHS, DK-43): 1950 18.7, 1955 11.1, 1960 7.6 */
        double before = CausesOfDeath.ratePer100k1900(Cause.KIDNEY);
        double pool = 0;
        double[] people = city1901();
        for (AgeBand b : BANDS) pool += people[b.ordinal()] * KidneyPool.incidence(b, month(1950, 1));
        out.printf("       a 1901 city's kidney deaths a year before dialysis: %.2f per 100,000 (the pool's %.2f); the US's record 18.7 (1950), 11.1 (1955), 7.6 (1960)%n",
                before, pool);
        check("a 1901 city's kidney deaths before dialysis lie within the US's record before dialysis, 11.1 per 100,000 (1955) to 18.7 (1950)", before >= 11.1 && before <= 18.7,
                String.valueOf(before));

        /* check reality by age: a band's kidney failure in a year before dialysis, today's coded rate at its history less its dialysed,
           and its whole incidence unserved, against the US's 1950s by age (a crude rate weighs a city's ages, a band's does not) */
        int fifties = month(1955, 1);
        double[] band = new double[BANDS.length];
        for (AgeBand b : BANDS) {
            band[b.ordinal()] = CausesOfDeath.RATE_2024[KIDNEY][b.ordinal()]
                    * (CausesOfDeath.todayHistory(Cause.KIDNEY, b, fifties) - CausesOfDeath.undialysed(Cause.KIDNEY, b, fifties, null))
                    + KidneyPool.incidence(b, fifties) * 100_000;
        }
        double elders = mean(US_85_1950S);
        out.printf("       before dialysis, a 100,000 a year: adults %.1f, seniors %.1f, elders %.1f; the US's 1950s means (HIST290F): 65-74 %.1f, 75-84 %.1f, 85+ %.1f%n",
                band[AgeBand.ADULT.ordinal()], band[AgeBand.SENIOR.ordinal()], band[AgeBand.ELDER.ordinal()], mean(US_65_74_1950S), mean(US_75_84_1950S), elders);
        /* the record fell through the 1950s mostly as doctors changed how they recorded the cause (health.md 3.5), which the model's flat line
           before dialysis does not do: it is held to the decade's first years */
        double eldersLow = Double.MAX_VALUE, eldersHigh = 0, eldersNow = band[AgeBand.ELDER.ordinal()], seniors = band[AgeBand.SENIOR.ordinal()];
        boolean every = true;
        for (int y = 0; y < EARLY_YEARS; y++) {
            eldersLow = Math.min(eldersLow, US_85_1950S[y]);
            eldersHigh = Math.max(eldersHigh, US_85_1950S[y]);
            every &= seniors >= US_65_74_1950S[y] && seniors <= US_75_84_1950S[y];
        }
        check("the elders' kidney failure before dialysis lies within the US's 85 and over of 1950-52, before any dialysis (NCHS HIST290F, DK-43)",
                eldersNow >= eldersLow && eldersNow <= eldersHigh, String.format("%.1f against %.1f to %.1f", eldersNow, eldersLow, eldersHigh));
        /* the seniors are 70-85: in each year the US's rate at their ages lies between its 65-74 rate and its 75-84 */
        check("the seniors' kidney failure before dialysis lies within the US's at 70-85 in each of 1950-52, between that year's 65-74 and 75-84 rates, before any dialysis"
                + " (NCHS HIST290F, DK-43)", every, String.format("%.1f", seniors));
    }

    /** The first years of the 1950s, 1950-52, to which the model's flat line before dialysis is held: the record's later fall was mostly recording. */
    static final int EARLY_YEARS = 3;

    static double mean(double[] v) {
        double s = 0;
        for (double x : v) s += x / v.length;
        return s;
    }

    /** The US's deaths of nephritis and nephrosis (ICD-6 590-594) a 100,000 people of 85 and over, 1950 to 1959 (NCHS HIST290F) [DK-43]. */
    static final double[] US_85_1950S = {442.2, 383.4, 309.0, 279.9, 235.9, 217.2, 215.1, 198.7, 186.2, 151.9};

    /** ...at 65-74 and 75-84, 1950 to 1959, which bracket the seniors' 70-85 year by year [DK-43]. */
    static final double[] US_65_74_1950S = {77.0, 65.5, 57.9, 51.4, 45.3, 41.1, 38.8, 36.6, 33.2, 27.2},
            US_75_84_1950S = {189.3, 164.4, 145.7, 124.2, 111.7, 99.5, 91.7, 82.0, 76.8, 64.6};

    /* ==================== 3. M4's ramp ==================== */

    static void sectionThree() {
        out.println("\n--- 3. M4's ramp ---");
        int world = ResearchCatalog.get().worldMonth(KidneyPool.ROW);
        near("DIALYSIS_FROM is research.json M4's month, Seattle's March 1960", KidneyPool.DIALYSIS_FROM, decimalYear(world), 1e-12);
        check("research.json M4's month is March 1960", world == month(1960, 3), String.valueOf(world));
        boolean nought = true;
        for (int m = 1; m <= world; m++) nought &= KidneyPool.ramp(m, null) == 0;
        check("the ramp is nought in every month to M4's", nought);
        check("...and above nought the month after", KidneyPool.ramp(world + 1, null) > 0);
        int full = monthAtOrAfter(KidneyPool.DIALYSIS_FROM + KidneyPool.DIALYSIS_YEARS);
        check(String.format("the ramp is 1 from %d-%02d, DIALYSIS_FROM + DIALYSIS_YEARS (%.3f), and below it the month before",
                        CityCalendar.yearOf(full), CityCalendar.monthOfYear(full), KidneyPool.DIALYSIS_FROM + KidneyPool.DIALYSIS_YEARS),
                KidneyPool.ramp(full, null) == 1 && KidneyPool.ramp(full - 1, null) < 1);
        boolean ones = true;
        for (int m = full; m <= month(2100, 12); m += 13) ones &= KidneyPool.ramp(m, null) == 1;
        check("...and 1 to 2100", ones);
        near("the ramp in January 1980 is the straight line's", KidneyPool.ramp(month(1980, 1), null),
                (1980 - KidneyPool.DIALYSIS_FROM) / KidneyPool.DIALYSIS_YEARS, 1e-12);

        /* the fit: least squares through nought of each year's served share, measured at the year's middle */
        double residual = 0;
        for (int i = 0; i < KidneyPool.SERVED_YEARS.length; i++) {
            double x = KidneyPool.SERVED_YEARS[i] + .5 - KidneyPool.DIALYSIS_FROM;
            double measured = KidneyPool.servedShareMeasured(KidneyPool.SERVED_YEARS[i], KidneyPool.SERVED_ADJUSTED[i]);
            residual += x * (x / KidneyPool.DIALYSIS_YEARS - measured);
            double line = KidneyPool.ramp(monthAtOrAfter(KidneyPool.SERVED_YEARS[i] + .5), null);
            out.printf("       %d: the US's treated incidence served %.4f of today's kidney failure; the ramp %.4f%n",
                    KidneyPool.SERVED_YEARS[i], measured, line);
            check(KidneyPool.SERVED_YEARS[i] + "'s ramp is within .1 of the share measured", Math.abs(line - measured) <= .1);
        }
        near("DIALYSIS_YEARS is the least squares through nought: the residuals weighted by the years are nought", residual, 0, 1e-9);
        near("DIALYSIS_YEARS is 38.615", KidneyPool.DIALYSIS_YEARS, 38.615, 5e-4);
        near("1980's measured share is .4419", KidneyPool.servedShareMeasured(1980, 87.1), .4419, 5e-5);
        near("1990's measured share is .8423", KidneyPool.servedShareMeasured(1990, 237.5), .8423, 5e-5);

        /* a default city, and a 1900 city that found nothing, are on history's; a find ahead moves the ramp earlier by its months */
        boolean history = true;
        MedicalRows nothing = MedicineCheck.nothingFound();
        for (int m = 1; m <= month(2010, 12); m++) {
            history &= KidneyPool.ramp(m, MedicalRows.TODAY) == KidneyPool.ramp(m, null)
                    && KidneyPool.ramp(m, nothing) == KidneyPool.ramp(m, null);
        }
        check("a default city's ramp, and a 1900 city's that found nothing, are history's in every month to 2010", history);
        MedicalRows ahead = m4Ahead(120);
        check("a 1900 city that found M4 ten years ahead knows it so", ahead.monthsAhead(KidneyPool.ROW) == 120, String.valueOf(ahead.monthsAhead(KidneyPool.ROW)));
        boolean moved = true;
        for (int m = 1; m + 120 <= month(2010, 12); m++) moved &= Math.abs(KidneyPool.ramp(m, ahead) - KidneyPool.ramp(m + 120, null)) <= 1e-12;
        check("...and its ramp in every month is history's ten years on", moved);
        check("...so it serves in 1955, when history's serves nobody", KidneyPool.ramp(month(1955, 1), ahead) > 0 && KidneyPool.ramp(month(1955, 1), null) == 0);

        /* the share served: coverage held to [0, 1] times the ramp */
        int m = month(1985, 6);
        double r = KidneyPool.ramp(m, null);
        near("the share served is general care's coverage times the ramp", KidneyPool.servedShare(m, .7, null), .7 * r, 1e-15);
        near("...a coverage above 1 serves at the ramp", KidneyPool.servedShare(m, 1.4, null), r, 1e-15);
        check("...and a coverage below nought, or not a number, serves nobody",
                KidneyPool.servedShare(m, -.2, null) == 0 && KidneyPool.servedShare(m, Double.NaN, null) == 0);
    }

    /* ==================== 4. a city with no M4 loses its whole incidence ==================== */

    static void sectionFour() {
        out.println("\n--- 4. a city with no M4 loses its whole incidence ---");
        double[] people = city1901();
        KidneyPool k = new KidneyPool();
        double unserved = 0, expected = 0;
        boolean none = true, whole = true, chance = true;
        for (int mo = 1; mo <= 12; mo++) {
            int m = month(1950, mo);
            double[] row = k.month(m, people, 1, null);
            none &= k.getLastServed() == 0 && k.getPool() == 0;
            for (AgeBand b : BANDS) {
                int i = b.ordinal();
                whole &= k.getLastUnserved(b) == k.getLastEntered(b) && k.getLastEntered(b) == entered(people, i, m);
                chance &= row[i] == k.getLastUnserved(b) / people[i];
            }
            unserved += k.getLastUnserved();
            for (AgeBand b : BANDS) expected += people[b.ordinal()] * KidneyPool.incidence(b, m) / 12;
        }
        check("a city in 1950, with general care for everybody, serves nobody and pools nobody", none);
        check("...each month's unserved are its new patients, the people times the incidence over twelve", whole);
        check("...and the row it hands the causes of death is each band's unserved over its people", chance);
        near("the year's unserved are the bands' people times their incidence", unserved, expected, 1e-9 * expected);
        out.printf("       the 1901 city's unserved in 1950: %.2f per 100,000 a year%n", unserved);
        near("...10.70 per 100,000 a year", unserved, 10.70, .005);

        /* a city that found M4 in 1940 serves some in 1955; history's serves nobody */
        KidneyPool found = new KidneyPool(), history = new KidneyPool();
        MedicalRows ahead = m4Ahead(ResearchCatalog.get().worldMonth(KidneyPool.ROW) - month(1940, 1));
        double foundDead = 0, historyDead = 0;
        for (int m = month(1940, 1); m <= month(1955, 12); m++) {
            found.month(m, people, 1, ahead);
            history.month(m, people, 1, null);
            if (m >= month(1955, 1)) {
                foundDead += found.getLastUnserved();
                historyDead += history.getLastUnserved();
            }
        }
        out.printf("       1955's unserved: %.2f in a city that found M4 in 1940, %.2f on history's path%n", foundDead, historyDead);
        check("a city that found M4 in 1940 has fewer kidney-failure dead in 1955 than history's", foundDead < historyDead && foundDead > 0);
        check("...and holds a pool, history's none", found.getPool() > 0 && history.getPool() == 0);
    }

    /* ==================== 5. a fully served city keeps its pool at the dialysis death rate ==================== */

    static void sectionFive() {
        out.println("\n--- 5. a fully served city keeps its pool at the dialysis death rate ---");
        double[] people = usPeople();
        int m = month(2030, 1);
        double[] start = new double[BANDS.length];
        for (int b = 0; b < start.length; b++) start[b] = 1000 * (b + 1);
        KidneyPool k = holding(start);
        k.month(m, people, 1, null);
        check("a city in 2030 with general care for everybody serves all of its new patients", k.getLastServed() == 1);
        check("...so nobody is unserved", k.getLastUnserved() == 0);
        boolean dead = true, kept = true;
        for (int b = 0; b < BANDS.length; b++) {
            dead &= Math.abs(k.getLastServedDead(BANDS[b]) - start[b] * q(b)) <= 1e-12 * start[b];
            kept &= Math.abs(k.getPool(BANDS[b]) - (start[b] * (1 - q(b)) + entered(people, b, m))) <= 1e-12 * start[b];
        }
        check("...the pool's dead in each band are the pool times its monthly chance of dying on dialysis", dead);
        check("...and the pool is what it held, less its dead, with the month's new patients", kept);

        /* the steady pool: a month's new patients over the monthly chance of dying, a fixed point */
        double[] steady = new double[BANDS.length];
        for (int b = 0; b < steady.length; b++) steady[b] = entered(people, b, m) / q(b);
        KidneyPool s = holding(steady);
        for (int i = 0; i < 12; i++) s.month(m + i, people, 1, null);
        boolean fixed = true;
        for (int b = 0; b < steady.length; b++) fixed &= Math.abs(s.getPool(BANDS[b]) - steady[b]) <= 1e-9 * steady[b];
        check("the steady pool, each band's new patients over its monthly chance of dying, holds a year to the nine places", fixed);
        near("...its dead each month are its new patients", s.getLastServedDead(), s.getLastEntered(), 1e-9 * s.getLastEntered());
        double perMillion = sum(steady) / sum(people) * 1e6;
        out.printf("       the steady pool at the US's 2023 people: %.0f a million; USRDS 2023: 1,666 on dialysis, 2,413.5 with kidney failure (B.2)%n", perMillion);
        check("...and at the US's people it lies between USRDS's 2023 dialysis, 1,666 a million, and all kidney failure, 2,413.5",
                perMillion >= 1666 && perMillion <= 2413.5, String.valueOf(perMillion));
    }

    /* ==================== 6. the unserved at low coverage ==================== */

    static void sectionSix() {
        out.println("\n--- 6. the unserved at low coverage ---");
        double[] people = usPeople();
        int m = month(2030, 1);
        double[] start = {10, 20, 30, 4000, 3000, 500};

        KidneyPool low = holding(start);
        low.month(m, people, .4, null);
        boolean share = true, kept = true;
        for (int b = 0; b < BANDS.length; b++) {
            double e = entered(people, b, m);
            share &= Math.abs(low.getLastUnserved(BANDS[b]) - .6 * e) <= 1e-12 * e;
            kept &= Math.abs(low.getPool(BANDS[b]) - (start[b] * (1 - q(b)) + .4 * e)) <= 1e-12 * start[b];
        }
        check("a city whose general care covers 40% serves 40%", Math.abs(low.getLastServed() - .4) <= 1e-15);
        check("...its unserved are 60% of each band's new patients", share);
        check("...and its pool keeps its places, less its dead, with 40% of the new", kept);

        KidneyPool fall = holding(start);
        fall.month(m, people, 1, null);
        double[] before = pool(fall);
        fall.month(m + 1, people, .5, null);
        boolean places = true;
        for (int b = 0; b < BANDS.length; b++) {
            double e = entered(people, b, m + 1);
            places &= Math.abs(fall.getPool(BANDS[b]) - (before[b] * (1 - q(b)) + .5 * e)) <= 1e-12 * before[b]
                    && Math.abs(fall.getLastUnserved(BANDS[b]) - .5 * e) <= 1e-12 * e;
        }
        check("a coverage that falls from 1 to .5 keeps the served in their places: only half the new are lost", places);

        KidneyPool none = holding(start);
        none.month(m, people, 0, null);
        boolean taken = true;
        for (int b = 0; b < BANDS.length; b++) {
            double e = entered(people, b, m);
            double kept0 = start[b] * (1 - q(b));
            taken &= none.getPool(BANDS[b]) == 0 && Math.abs(none.getLastUnserved(BANDS[b]) - (e + kept0)) <= 1e-12 * (e + kept0);
        }
        check("a month with no general care serves nobody: the new and the pool (less its dialysis dead) are its unserved", taken && none.getLastServed() == 0);

        KidneyPool early = holding(start);
        early.month(month(1955, 1), people, 1, null);
        check("a pool before M4 (a fixture: history's has none) is taken whole, at full coverage", early.getPool() == 0
                && Math.abs(early.getLastUnserved() - (early.getLastEntered() + sum(start) - early.getLastServedDead())) <= 1e-9 * sum(start));

        double[] someEmpty = people.clone();
        someEmpty[AgeBand.ELDER.ordinal()] = 0;
        double[] row = new KidneyPool().month(m, someEmpty, .3, null);
        check("a band with nobody in it has no chance of dying unserved", row[AgeBand.ELDER.ordinal()] == 0);
        check("...and every band's chance is in [0, 1]", Arrays.stream(row).allMatch(v -> v >= 0 && v <= 1));
        check("a null, or a wrong length, of people plays nothing and gives noughts",
                sum(new KidneyPool().month(m, null, 1, null)) == 0 && sum(new KidneyPool().month(m, new double[3], 1, null)) == 0);
    }

    /* ==================== 7. the pool ages and leaves with the cohorts ==================== */

    static void sectionSeven() {
        out.println("\n--- 7. the pool ages and leaves with the cohorts ---");
        double[] start = {10, 20, 30, 4000, 3000, 500};

        /* a settled city aged a month, nobody leaving */
        PopulationCohorts aged = new PopulationCohorts();
        aged.migrate(100_000);
        aged.advanceMonth();
        check("the fixture's cohorts aged a month, and nobody left", aged.promotedShare(AgeBand.SENIOR) > 0 && aged.promotedShare(AgeBand.ADULT) > 0
                && aged.getLeftShare() == 0);
        KidneyPool k = holding(start);
        k.follow(aged, null);
        near("ageing loses nobody: the pool holds what it held", k.getPool(), sum(start), 1e-12 * sum(start));
        int e = AgeBand.ELDER.ordinal(), s = AgeBand.SENIOR.ordinal(), a = AgeBand.ADULT.ordinal();
        near("the elders' pool takes the seniors' who aged, at the cohorts' promoted share", k.getPool(AgeBand.ELDER),
                start[e] + start[s] * aged.promotedShare(AgeBand.SENIOR), 1e-12 * start[e]);
        near("...and the seniors' gives them up and takes the adults' who retired", k.getPool(AgeBand.SENIOR),
                start[s] * (1 - aged.promotedShare(AgeBand.SENIOR)) + start[a] * aged.promotedShare(AgeBand.ADULT), 1e-12 * start[s]);

        /* a new city (nobody aged yet): a thousand adults leave on their own account, then a tenth of the city, as the month runs */
        PopulationCohorts left = new PopulationCohorts();
        left.migrate(100_000);
        double adultsBefore = left.get(AgeBand.ADULT);
        double gone = left.leave(AgeBand.ADULT, 1000);
        double total = left.total();
        left.migrate(-total / 10);
        check("the second fixture's cohorts: a thousand adults left, then a tenth of the city, nobody aged",
                Math.abs(left.getLeftShare() - .1) <= 1e-12 && gone == 1000 && left.getLeft(AgeBand.ADULT) == 1000
                        && left.promotedShare(AgeBand.ADULT) == 0, left.getLeftShare() + ", " + gone);
        KidneyPool l = holding(start);
        l.follow(left, null);
        boolean tenth = true;
        for (int b = 0; b < BANDS.length; b++) {
            double stayed = (b == a ? 1 - 1000 / adultsBefore : 1) * .9;
            tenth &= Math.abs(l.getPool(BANDS[b]) - start[b] * stayed) <= 1e-9 * start[b];
        }
        check("each band's pool keeps the nine tenths who stayed, the adults' less the thousand's share of the adults first", tenth);

        /* the discharged families' people leave by band, beside the cohorts' own */
        PopulationCohorts settled = new PopulationCohorts();
        settled.migrate(100_000);
        double[] discharged = new double[BANDS.length];
        discharged[a] = 500;
        KidneyPool d = holding(start);
        d.follow(settled, discharged);
        double adults = settled.get(AgeBand.ADULT);
        boolean others = true;
        for (int b = 0; b < BANDS.length; b++) if (b != a) others &= d.getPool(BANDS[b]) == start[b];
        near("the adults' pool loses the discharged adults' share of the adults before them", d.getPool(AgeBand.ADULT),
                start[a] * adults / (adults + 500), 1e-9 * start[a]);
        check("...and no other band's", others);

        KidneyPool still = holding(start);
        still.follow(null, discharged);
        check("no cohorts move nothing", Arrays.equals(pool(still), start));
    }

    /* ==================== 8. the causes of death book the unserved as kidney failure ==================== */

    static void sectionEight() {
        out.println("\n--- 8. the causes of death book the unserved as kidney failure ---");
        double[] people = city1901();
        int m = month(1950, 6);
        KidneyPool k = new KidneyPool();
        double[] unserved = k.month(m, people, 1, null);
        CausesOfDeath with = new CausesOfDeath(), without = new CausesOfDeath();
        double[] factor = CausesOfDeathCheck.topOfSwing();
        double[][] rates = with.rates(m, people, factor, 1, 0, 1, CausesOfDeath.OUTBREAK_MEAN_SEVERITY, CausesOfDeathCheck.births(), null, unserved);
        double[][] plain = without.rates(m, people, factor, 1, 0, 1, CausesOfDeath.OUTBREAK_MEAN_SEVERITY, CausesOfDeathCheck.births(), null);
        check("rates() with the pool's row gives kidney failure that row, band for band", Arrays.equals(rates[KIDNEY], unserved));
        check("...the call without it gives kidney failure nothing", sum(plain[KIDNEY]) == 0);
        boolean same = true;
        for (Cause c : Cause.values()) if (c != Cause.KIDNEY) same &= Arrays.equals(rates[c.ordinal()], plain[c.ordinal()]);
        check("...and every other cause the same, cell for cell", same);

        /* the cohorts' cause dead, uncapped: each band's people times its rates together */
        double[] dead = new double[BANDS.length];
        for (int b = 0; b < BANDS.length; b++) {
            double total = 0;
            for (Cause c : Cause.values()) total += rates[c.ordinal()][b];
            dead[b] = people[b] * total;
        }
        with.book(m, rates, dead);
        near("book() gives kidney failure's excess the pool's unserved", with.getLastExcessDeaths(Cause.KIDNEY), k.getLastUnserved(), 1e-9 * k.getLastUnserved());
        check("...which is more than nothing: a city without M4 has more kidney-failure dead", with.getLastExcessDeaths(Cause.KIDNEY) > 0);

        KidneyPool served = new KidneyPool();
        int later = month(2030, 6);
        double[] none = served.month(later, people, 1, null);
        double[][] today = new CausesOfDeath().rates(later, people, factor, 1, 0, 1, CausesOfDeath.OUTBREAK_MEAN_SEVERITY, CausesOfDeathCheck.births(), null, none);
        check("a city whose dialysis serves everybody hands the causes of death no kidney row", sum(today[KIDNEY]) == 0);

        CausesOfDeath held = new CausesOfDeath();
        held.holdOff();
        double[][] off = held.rates(m, people, factor, 1, 0, 1, CausesOfDeath.OUTBREAK_MEAN_SEVERITY, CausesOfDeathCheck.births(), null, unserved);
        check("causes held off place no kidney row either", sum(off[KIDNEY]) == 0);
        double[] wrong = new CausesOfDeath().rates(m, people, factor, 1, 0, 1, CausesOfDeath.OUTBREAK_MEAN_SEVERITY, CausesOfDeathCheck.births(), null, new double[2])[KIDNEY];
        check("...nor does a row of the wrong length", sum(wrong) == 0);

        double pool = 0;
        for (AgeBand b : BANDS) pool += KidneyPool.incidence(b, 1) * 100_000 * CausesOfDeath.PEOPLE_1901[b.ordinal()];
        double named = 0;
        for (AgeBand b : BANDS) {
            double coded = CausesOfDeath.RATE_2024[KIDNEY][b.ordinal()];
            double dialysed = Math.min(coded, CausesOfDeath.CANADA_OVER_US_INCIDENCE * KidneyPool.INCIDENCE[b.ordinal()] * 100_000);
            named += (coded * CausesOfDeath.todayHistory(Cause.KIDNEY, b, 1) - dialysed) * CausesOfDeath.PEOPLE_1901[b.ordinal()];
        }
        near("ratePer100k1900() of kidney failure is today's coded rate at 1900's history less its dialysed (the rate up to the band's treated"
                + " incidence at Canada's: nobody yet dialysed), with the pool's whole incidence on top", CausesOfDeath.ratePer100k1900(Cause.KIDNEY), named + pool, 1e-12);
        check("...the pool's part more than nothing", pool > 0);
    }

    /* ==================== 9. the save ==================== */

    static void sectionNine() {
        out.println("\n--- 9. the save ---");
        double[] people = usPeople();
        PopulationCohorts c = new PopulationCohorts();
        c.migrate(100_000);
        c.advanceMonth();
        KidneyPool k = new KidneyPool();
        for (int m = month(1990, 1); m < month(1992, 1); m++) {
            k.month(m, people, .8, null);
            k.follow(c, null);
        }
        double[] state = k.getState();
        check("the state has KidneyPool.STATE_LENGTH figures", state.length == KidneyPool.STATE_LENGTH);
        check("...the fixture's every figure is more than nothing (a pool, its flows, the share served)",
                Arrays.stream(state).allMatch(v -> v > 0), Arrays.toString(state));
        KidneyPool back = new KidneyPool();
        check("a pool restores its state", back.restore(state));
        check("...to the bit", Arrays.equals(back.getState(), state));
        double[] next = k.month(month(1992, 1), people, .8, null), nextBack = back.month(month(1992, 1), people, .8, null);
        k.follow(c, null);
        back.follow(c, null);
        check("...and plays the next month the same", Arrays.equals(next, nextBack) && Arrays.equals(k.getState(), back.getState()));

        double[] kept = back.getState();
        check("a null (a save from before MED5) is refused", !back.restore(null));
        check("...and a wrong length", !back.restore(new double[KidneyPool.STATE_LENGTH - 1]));
        check("...and neither changes the pool", Arrays.equals(back.getState(), kept));
        back.reset();
        check("reset() empties it", sum(back.getState()) == 0);

        /* a save from before MED5 loads with an empty pool, which fills */
        KidneyPool empty = new KidneyPool();
        double steady = 0;
        for (int b = 0; b < BANDS.length; b++) steady += entered(people, b, month(2030, 1)) / q(b);
        for (int m = month(2030, 1); m < month(2040, 1); m++) empty.month(m, people, 1, null);
        out.printf("       an empty pool after ten years served: %.0f of the steady %.0f%n", empty.getPool(), steady);
        check("an empty pool, a save from before MED5, fills: past half its steady size in ten years", empty.getPool() > steady / 2 && empty.getPool() < steady);
    }

    /* ==================== 10. today's named kidney dead hold the dialysed's ==================== */

    static void sectionTen() {
        out.println("\n--- 10. today's named kidney dead hold the dialysed's, whom nobody dialyses before M4 ---");
        int elder = AgeBand.ELDER.ordinal();
        double elders = CausesOfDeath.dialysedShare(AgeBand.ELDER);
        near("the elders' dialysed share is their treated incidence at Canada's over their coded rate, USRDS's 95.3 a 100,000 at 200 over 399"
                + " of Canada's 213.8 (DK-47)", elders, CausesOfDeath.CANADA_OVER_US_INCIDENCE * KidneyPool.INCIDENCE[elder] * 100_000 / CausesOfDeath.RATE_2024[KIDNEY][elder], 1e-15);
        check("...under a quarter: most of the elders' kidney dead are never dialysed, and died of it before M4 as after", elders > 0 && elders < .25, String.valueOf(elders));
        boolean whole = true, none = true;
        for (AgeBand b : new AgeBand[] {AgeBand.ADULT, AgeBand.SENIOR}) {
            whole &= CausesOfDeath.RATE_2024[KIDNEY][b.ordinal()] < CausesOfDeath.CANADA_OVER_US_INCIDENCE * KidneyPool.INCIDENCE[b.ordinal()] * 100_000
                    && CausesOfDeath.dialysedShare(b) == 1.0;
        }
        check("the adults' and seniors' are the whole: each is coded below its treated incidence at Canada's (2.0 and 36.7 a 100,000 against 17.6 and 61.8)", whole);
        for (AgeBand b : BANDS) if (CausesOfDeath.RATE_2024[KIDNEY][b.ordinal()] == 0) none &= CausesOfDeath.dialysedShare(b) == 0.0;
        check("...and a band that names no kidney rate today has none", none);

        boolean form = true, swung = true, others = true;
        String first = null;
        for (int m = 1; m <= month(2100, 12); m++) {
            for (AgeBand b : BANDS) {
                double u = CausesOfDeath.undialysed(Cause.KIDNEY, b, m, null), d = CausesOfDeath.dialysedShare(b);
                if (CausesOfDeath.isSwung(b)) swung &= u == 0.0;
                if (u != (d > 0 ? d * (1 - KidneyPool.ramp(m, null)) : 0)) {
                    form = false;
                    if (first == null) first = b + " in month " + m + ": " + u;
                }
                for (Cause c : Cause.values()) if (c != Cause.KIDNEY) others &= CausesOfDeath.undialysed(c, b, m, null) == 0.0;
            }
        }
        check("undialysed() of kidney failure is the band's dialysed share times one less M4's ramp, every band and month 1900-2100, with ==", form, first);
        check("...so nought for the babies and children, who name no kidney rate today: their level stays the swing's (health.md 3.1)", swung);
        check("...and nought for every other cause, band and month", others);
        int world = ResearchCatalog.get().worldMonth(KidneyPool.ROW);
        check("...so the elders lose their whole dialysed share in M4's month, nobody yet dialysed",
                CausesOfDeath.undialysed(Cause.KIDNEY, AgeBand.ELDER, world, null) == elders);
        int done = monthAtOrAfter(KidneyPool.DIALYSIS_FROM + KidneyPool.DIALYSIS_YEARS);
        check("...and nothing from the ramp's end, today's named share whole", CausesOfDeath.undialysed(Cause.KIDNEY, AgeBand.ELDER, done, null) == 0.0);

        /* the base in 1950, before M4: kidney failure's term is its share times (H - the dialysed share - 1) */
        int m = month(1950, 1);
        int bands = 0;
        double[][] named = CausesOfDeath.namedShares(m, null, null);
        for (AgeBand b : BANDS) {
            double share = CausesOfDeath.todayShare(Cause.KIDNEY, b);
            if (CausesOfDeath.isSwung(b) || !(share > 0)) continue;
            bands++;
            double want = 1 - restDialysed(b, m, null);
            for (Cause c : Cause.values()) {
                double s = CausesOfDeath.todayShare(c, b);
                if (!(s > 0)) continue;
                double h = CausesOfDeath.todayHistory(c, b, m) * CausesOfDeath.aheadNamed(c, b, m, null);
                if (c == Cause.KIDNEY) h -= CausesOfDeath.dialysedShare(b);
                want += s * (h - 1);
            }
            near(b + "'s base in 1950 is 1 + its named causes' share x (H - 1), kidney failure's H less its dialysed share, less the rest's dialysed (11)",
                    CausesOfDeath.todayLevel(b, m, null), want, 1e-12);
            near("...and its named kidney share of the base is the share x (H less the dialysed share) over the base's factor", named[KIDNEY][b.ordinal()],
                    share * (CausesOfDeath.todayHistory(Cause.KIDNEY, b, m) - CausesOfDeath.dialysedShare(b)) / CausesOfDeath.baseFactor(b, m, null), 1e-15);
        }
        check("fixture: kidney failure names a share of today's base in three bands the swing does not set or more", bands >= 3, String.valueOf(bands));
        check("in 1950 the elders still name kidney dead, their never-dialysed", named[KIDNEY][elder] > 0);

        /* today's base whole: 2030 names today's share */
        int later = month(2030, 1);
        double share = CausesOfDeath.todayShare(Cause.KIDNEY, AgeBand.ELDER);
        near("in 2030 the elders' named kidney share is today's, the dialysed dying in today's base (health.md 6)",
                CausesOfDeath.namedShares(later, null, null)[KIDNEY][elder], share / CausesOfDeath.baseFactor(AgeBand.ELDER, later, null), 1e-15);

        /* a find ahead: a city that found M4 in 1940 names its dialysed by 1955, history's ramp at nought then */
        MedicalRows rows = m4Ahead(20 * 12);
        int fifties = month(1955, 1);
        double ahead = KidneyPool.ramp(fifties, rows);
        check("fixture: the 1940 find's ramp is above nought in 1955, and history's nought", ahead > 0 && KidneyPool.ramp(fifties, null) == 0.0, String.valueOf(ahead));
        double found = CausesOfDeath.namedShares(fifties, null, rows)[KIDNEY][elder];
        near("...and the elders' named kidney share in 1955 is the share x (H less the dialysed share not yet served) over the base's factor", found,
                share * (CausesOfDeath.todayHistory(Cause.KIDNEY, AgeBand.ELDER, fifties) - elders * (1 - ahead)) / CausesOfDeath.baseFactor(AgeBand.ELDER, fifties, rows), 1e-15);
        check("...which is more than history's: the city's dialysed die in its base", found > CausesOfDeath.namedShares(fifties, null, null)[KIDNEY][elder]);

        /* check reality: Canada's 85+ died less in 2000 than in 1981; the elders' base and their unserved, at full coverage */
        double q = AgeBand.ELDER.getAnnualMortality();
        int y1981 = month(1981, 7), y2000 = month(2000, 7);
        double then = CausesOfDeath.baseFactor(AgeBand.ELDER, y1981, null) + KidneyPool.incidence(AgeBand.ELDER, y1981) * (1 - KidneyPool.servedShare(y1981, 1, null)) / q;
        double now = CausesOfDeath.baseFactor(AgeBand.ELDER, y2000, null) + KidneyPool.incidence(AgeBand.ELDER, y2000) * (1 - KidneyPool.servedShare(y2000, 1, null)) / q;
        out.printf("       the elders' base and unserved over today's base: 1981 %.6f, 2000 %.6f%n", then, now);
        check("the elders' base and their unserved kidney failure are no higher in 2000 than in 1981, as Canada's 85+ died less", now <= then,
                String.format("1981 %.6f, 2000 %.6f", then, now));
    }

    /* ==================== 11. today's rest holds the dialysed's dying coded to it ==================== */

    /**
     * The check's own reading of what a band's base loses for the rest's dialysed, over today's annual rate: the rest's share of Canada's
     * treated dying not coded to kidney failure (the US's incidence at Canada's ratio, less the coded rate up to that), times
     * one less M4's ramp; nought for the bands the swing sets.
     */
    static double restDialysed(AgeBand b, int m, MedicalRows rows) {
        if (CausesOfDeath.isSwung(b)) return 0;
        double coded = CausesOfDeath.RATE_2024[KIDNEY][b.ordinal()] / 100_000, inc = KidneyPool.INCIDENCE[b.ordinal()];
        double treated = CausesOfDeath.CANADA_OVER_US_INCIDENCE * inc, dying = treated - Math.min(coded, treated);
        return dying > 0 ? CausesOfDeath.DIALYSED_REST_SHARE * dying / b.getAnnualMortality() * (1 - KidneyPool.ramp(m, rows)) : 0;
    }

    static void sectionEleven() {
        out.println("\n--- 11. today's rest holds the dialysed's dying coded to it, whom nobody dialyses before M4 ---");
        near("DIALYSED_REST_SHARE is the US's 2015-19 certificates naming end-stage, diabetic or hypertensive kidney disease: 242,567 of the"
                + " 648,540 not coded to kidney failure coded to the rest (CDC WONDER, DK-46)", CausesOfDeath.DIALYSED_REST_SHARE, 242_567.0 / 648_540, 1e-15);
        double cohort = 97.0 / 250;
        check("...within a standard error of a treated cohort's certificates, 97 of 250 (Maryland 1980-86, DK-45)",
                Math.abs(CausesOfDeath.DIALYSED_REST_SHARE - cohort) <= Math.sqrt(cohort * (1 - cohort) / 250), String.valueOf(CausesOfDeath.DIALYSED_REST_SHARE));
        near("CANADA_OVER_US_INCIDENCE is USRDS's 2023 treated incidence, Canada's 200 a million over the US's 399 (DK-47)",
                CausesOfDeath.CANADA_OVER_US_INCIDENCE, 200.0 / 399, 1e-15);

        boolean form = true, swung = true;
        String first = null;
        for (int m = 1; m <= month(2100, 12); m++) {
            for (AgeBand b : BANDS) {
                double r = CausesOfDeath.restUndialysed(b, m, null), want = restDialysed(b, m, null);
                if (CausesOfDeath.isSwung(b)) swung &= r == 0.0;
                if (!(Math.abs(r - want) <= 1e-12 * Math.abs(want))) {
                    form = false;
                    if (first == null) first = b + " in month " + m + ": " + r + " against " + want;
                }
            }
        }
        check("restUndialysed() is the rest's share of Canada's treated dying not coded to kidney failure, over the band's base, times one less"
                + " M4's ramp, every band and month 1900-2100", form, first);
        check("fixture: the babies are treated for kidney failure today and name no kidney rate", KidneyPool.INCIDENCE[AgeBand.BABY.ordinal()] > 0
                && CausesOfDeath.RATE_2024[KIDNEY][AgeBand.BABY.ordinal()] == 0);
        check("...yet the babies and children lose nothing: their level is the record's whole, the swing's (health.md 3.1)", swung);

        /* before M4: who loses what, a 100,000 a year */
        int m = month(1950, 1);
        int adult = AgeBand.ADULT.ordinal(), senior = AgeBand.SENIOR.ordinal(), elder = AgeBand.ELDER.ordinal();
        double[] loss = new double[BANDS.length];
        for (AgeBand b : BANDS) loss[b.ordinal()] = CausesOfDeath.restUndialysed(b, m, null) * b.getAnnualMortality() * 100_000;
        double city = 0;
        for (AgeBand b : BANDS) city += loss[b.ordinal()] * CausesOfDeath.PEOPLE_1901[b.ordinal()];
        out.printf("       the rest's dialysed a 100,000 a year before M4: teens %.2f, adults %.2f, seniors %.2f, elders %.2f; the 1901 city %.2f%n",
                loss[AgeBand.TEEN.ordinal()], loss[adult], loss[senior], loss[elder], city);
        check("before M4 the adults and seniors lose some: Canada's treated dying runs above their coded kidney rate", loss[adult] > 0 && loss[senior] > 0);
        double usAdults = CausesOfDeath.DIALYSED_REST_SHARE * (KidneyPool.INCIDENCE[adult] * 100_000 - CausesOfDeath.RATE_2024[KIDNEY][adult]);
        check("...Canada's, below the same share of the US's treated dying: today's base is Canada's (health.md 6)", loss[adult] < usAdults,
                String.format("%.2f against %.2f", loss[adult], usAdults));
        check("...and the elders none: their coded kidney rate holds all Canada's treated dying", loss[elder] == 0.0
                && CausesOfDeath.CANADA_OVER_US_INCIDENCE * KidneyPool.INCIDENCE[elder] * 100_000 < CausesOfDeath.RATE_2024[KIDNEY][elder]);
        int world = ResearchCatalog.get().worldMonth(KidneyPool.ROW);
        int done = monthAtOrAfter(KidneyPool.DIALYSIS_FROM + KidneyPool.DIALYSIS_YEARS);
        check("the adults lose the whole in M4's month, nobody yet dialysed, and nothing from the ramp's end",
                CausesOfDeath.restUndialysed(AgeBand.ADULT, world, null) == CausesOfDeath.restUndialysed(AgeBand.ADULT, m, null)
                        && CausesOfDeath.restUndialysed(AgeBand.ADULT, done, null) == 0.0);

        /* the book takes it from other causes: the rest falls, each named cause's dead stay their share at their history */
        double[][] named = CausesOfDeath.namedShares(m, null, null);
        double[] rest = CausesOfDeath.restShares(m, null, null);
        for (AgeBand b : new AgeBand[] {AgeBand.ADULT, AgeBand.SENIOR}) {
            int bi = b.ordinal();
            double t = CausesOfDeath.baseFactor(b, m, null), sum = 0, whole = rest[bi];
            boolean kept = true;
            for (Cause c : Cause.values()) {
                double s = CausesOfDeath.todayShare(c, b);
                sum += s;
                whole += named[c.ordinal()][bi];
                if (!(s > 0)) continue;
                double h = CausesOfDeath.todayHistory(c, b, m) * CausesOfDeath.aheadNamed(c, b, m, null) - CausesOfDeath.undialysed(c, b, m, null);
                kept &= Math.abs(named[c.ordinal()][bi] * t - s * h) <= 1e-12;
            }
            near(b + "'s other causes in 1950, over today's base, are today's rest less the rest's dialysed: the book takes them from other causes",
                    rest[bi] * t, 1 - sum - restDialysed(b, m, null), 1e-12);
            check("...each named cause's dead its share at its history, none taken from a named cause", kept);
            near("...and the named and the rest the whole of the struck base", whole, 1, 1e-12);
        }

        /* a find ahead: a city that found M4 in 1940 serves part of its own dialysed by 1955, and its base keeps their dying */
        MedicalRows rows = m4Ahead(20 * 12);
        int fifties = month(1955, 1);
        double ahead = KidneyPool.ramp(fifties, rows);
        check("fixture: the 1940 find's ramp is above nought in 1955, and history's nought", ahead > 0 && KidneyPool.ramp(fifties, null) == 0.0, String.valueOf(ahead));
        near("...and the adults lose only the part the find's ramp does not yet serve", CausesOfDeath.restUndialysed(AgeBand.ADULT, fifties, rows),
                CausesOfDeath.restUndialysed(AgeBand.ADULT, fifties, null) * (1 - ahead), 1e-15);
    }
}
