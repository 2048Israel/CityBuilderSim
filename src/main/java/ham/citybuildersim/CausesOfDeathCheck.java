package ham.citybuildersim;

import ham.citybuildersim.CausesOfDeath.Cause;

import java.util.Arrays;
import java.util.Map;

/**
 * Proves the causes of death of 1900 (R0b, slice 1): the model on its own,
 * before the month hands its rates to the cohorts. Every claim below sets its
 * own cause and is asserted against the model's constants and methods.
 *
 *   1. the constants hold together (shares, seasons, the influenza's months, history's ends)
 *   2. a 1900 city dies of each cause at its 1900 rate
 *   3. the split leaves a 1900 baby's death rate where it was
 *   4. seasons and outbreaks (and Health's own mean severity, measured)
 *   5. history on its dates
 *   6. the city's conditions raise a cause, never lower it
 *   7. the 1918 influenza
 *   8. booking the dead, the TB sick and the save
 *   9. a real city's month books the causes (slice 2: the cohorts' fourth competing risk)
 *  10. the 1918 influenza in a real city: its dead, its sick on Health's rate, its notice
 *      (a) reloads played on, to the bit: the bulk-stocked city at months 3, 12 and 60, and January to March 1919
 *          on both that city and the playtest's founding (SR1)
 *      (b) the fixtures' hold kept across a load: a held twin loaded from September 1918 stays held to March 1920
 *      (c) September 1918 twins with only Health's influenza held off: no delayed ring deaths beyond their economic drift (R0h)
 *  11. today's causes (MED2): each share against Canada's 2024 rate
 *  12. their history: H on its knots, 1 from 2024 on, the base's factor exactly 1 there and for babies and children
 *  13. the base conserves: the named and the rest sum to the base by band, every month 1900-2100, and in a real run
 *  14. naming is not dying: the bands and years the study calls a naming keep their deaths; the save holds the book
 *  15. every band's 1921, 1951 and 1981 deaths in the default city against Statistics Canada's life tables
 *  16. polio (MED4): 1953 per 100,000 in the default city against the source, the July-November season,
 *      its dead moving up in age from 1926 to 1953, and a city that found M3 in 1940 has no 1953
 *
 * The 1900 city of sections 2, 4, 5 and 6 is Canada's 1901 pyramid at 100,000
 * people with no childcare (the swing at its top), general care for everybody,
 * piped water, nobody hungry, and the mean outbreak running. Sections 9 and 10
 * play one real city, founded in 1900, a month at a time.
 */
public class CausesOfDeathCheck {

    static int fails = 0;

    static void check(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) fails++;
        System.out.printf("%-78s %12.6f  expected %12.6f  %s%n",
                label, actual, expected, ok ? "OK" : "FAIL");
    }

    /** Within a relative tolerance of the expected value. */
    static void checkRel(String label, double actual, double expected, double rel) {
        check(label, actual, expected, rel * Math.abs(expected));
    }

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-78s %s%n", label, ok ? "OK" : "FAIL");
    }

    static final Cause[] CAUSES = Cause.values();
    static final AgeBand[] BANDS = AgeBand.values();
    static final int BABY = AgeBand.BABY.ordinal();
    static final int CHILD = AgeBand.CHILD.ordinal();
    static final int TEEN = AgeBand.TEEN.ordinal();
    static final int ADULT = AgeBand.ADULT.ordinal();

    /** The people in the 1900 city. */
    static final double CITY = 100_000;

    /** The game month of a calendar month. */
    static int month(int year, int monthOfYear) {
        return (year - CityCalendar.EPOCH_YEAR) * 12 + monthOfYear;
    }

    static double sum(double[] v) {
        double s = 0;
        for (double x : v) s += x;
        return s;
    }

    static double[] people() {
        double[] p = new double[BANDS.length];
        for (int b = 0; b < p.length; b++) p[b] = CausesOfDeath.PEOPLE_1901[b] * CITY;
        return p;
    }

    /** Thirty births per 1,000 people a year, a month's worth. */
    static double births() {
        return CITY * 30 / 1000 / 12;
    }

    /** Healthcare's factors with no childcare and everybody covered by general and senior care. */
    static double[] topOfSwing() {
        return Healthcare.mortalityFactors(0, 1, 1);
    }

    /** The factors with the swung bands set to f. */
    static double[] swungAt(double f) {
        double[] factor = topOfSwing();
        for (AgeBand b : BANDS) if (CausesOfDeath.isSwung(b)) factor[b.ordinal()] = f;
        return factor;
    }

    /** The 1900 city's month, with its conditions as given. */
    static double[][] city(CausesOfDeath m, int month, double piped, double hungry,
                           double general, double severity, double[] factor) {
        return m.rates(month, people(), factor, piped, hungry, general, severity, births());
    }

    /** The 1900 city's month at the mean outbreak, in the best of conditions. */
    static double[][] city(CausesOfDeath m, int month) {
        return city(m, month, 1, 0, 1, CausesOfDeath.OUTBREAK_MEAN_SEVERITY, topOfSwing());
    }

    /** Each cause's dead in the month, for the city's people. */
    static double[] dead(double[][] rates) {
        double[] p = people();
        double[] out = new double[CAUSES.length];
        for (int c = 0; c < out.length; c++) {
            for (int b = 0; b < BANDS.length; b++) out[c] += rates[c][b] * p[b];
        }
        return out;
    }

    /** Each cause's dead in a calendar year, per 100,000 people. */
    static double[] year(CausesOfDeath m, int year) {
        double[] out = new double[CAUSES.length];
        for (int k = 1; k <= 12; k++) {
            double[] d = dead(city(m, month(year, k)));
            for (int c = 0; c < out.length; c++) out[c] += d[c] * 100_000 / CITY;
        }
        return out;
    }

    /** One cause's yearly dead per 100,000, averaged over the years from..to inclusive. */
    static double average(CausesOfDeath m, Cause c, int from, int to) {
        double s = 0;
        for (int y = from; y <= to; y++) s += year(m, y)[c.ordinal()];
        return s / (to - from + 1);
    }

    /** A band's member, in the singular. */
    static String one(AgeBand band) {
        return band == AgeBand.BABY ? "baby" : "child";
    }

    /** The mean of a cause's history over a calendar year's twelve months. */
    static double meanHistory(Cause c, int year) {
        double s = 0;
        for (int k = 1; k <= 12; k++) s += CausesOfDeath.history(c, month(year, k));
        return s / 12;
    }

    static void quietly(Runnable work) {
        java.io.PrintStream out = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try { work.run(); } finally { System.setOut(out); }
    }

    /**
     * A city three times the size its founding doctor was meant for, SicknessCheck's
     * fixture: without hospitals its general care is thin, and the dying has
     * people to fall on.
     */
    static void stock(Game g) {
        BuildingManager b = g.getBuildingManager();
        g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 200_000_000L);
        b.addStack(b.getTemplateByName("House"), 2000, true);
        b.addStack(b.getTemplateByName("Convenience Store"), 48, true);
        b.addStack(b.getTemplateByName("Industrial Bakery"), 16, true);
        b.addStack(b.getTemplateByName("Construction Depot"), 10, true);
        b.addStack(b.getTemplateByName("Coal Power Plant"), 1, true);
        b.addStack(b.getTemplateByName("Water Treatment Plant"), 1, true);
    }

    /**
     * The real city of sections 9 and 10: founded in 1900, stocked, and played a month at a time.
     * stock() places its complete bulk stacks without allocating their ground. The old
     * loader replaced that live land ledger with the stacks' footprint, changing land
     * prices and then cash. AW2 already saves the live allocation; SR1 keeps this exact
     * fixture and guards its reloads beside the playtest founding's. Player placements,
     * including the founding bank and yard, allocate their ground before a save.
     */
    static Game founded() {
        Game g = new Game(GameFiles.scratch("causesofdeathcheck"));
        quietly(() -> {
            g.run();
            // The treasury SicknessCheck's fixture is written against (0.7.10): its buildings are placed free but their running costs come out of it.
            g.setCashForTest(Founding.WEALTHY_CASH);
            stock(g);
        });
        return g;
    }

    public static void main(String[] args) {
        CausesOfDeath model = new CausesOfDeath();
        int lastMonth = month(2100, 12);

        /* ============ 1. the constants hold together ============ */
        System.out.println("--- the constants hold together ---");
        check("Canada's 1901 people by band sum to 1", sum(CausesOfDeath.PEOPLE_1901), 1, 1e-12);
        // MED2: these are the causes of 1900's laws; today's five have no 1900 rate, and sections 11-15 are theirs.
        for (Cause c : CausesOfDeath.OF_1900) {
            check("who dies of " + c.label() + " sums to 1", sum(CausesOfDeath.DEATH_SHARE[c.ordinal()]), 1, 1e-12);
        }
        for (Cause c : CAUSES) {
            double s = 0;
            for (int k = 1; k <= 12; k++) s += CausesOfDeath.season(c, month(1900, k));
            check(c.label() + ": the season averages 1 over a year", s / 12, 1, 1e-12);
        }
        assertTrue("fixture: summer diarrhoea and winter pneumonia do have seasons",
                CausesOfDeath.DIARRHOEA_SUMMER > 1 && CausesOfDeath.PNEUMONIA_WINTER > 1
                        && CausesOfDeath.DIARRHOEA_REST < 1 && CausesOfDeath.PNEUMONIA_REST < 1);
        double flu = 0;
        for (int m = 1; m <= lastMonth; m++) flu += CausesOfDeath.influenzaShare(m);
        check("the influenza's months share all of its dead between them", flu, 1, 1e-12);
        boolean januaryOk = true, endsOk = true, nonNegative = true, notAbove = true;
        for (Cause c : CausesOfDeath.OF_1900) {
            januaryOk &= Math.abs(CausesOfDeath.history(c, 1) - 1) < 1e-12;
            double expected1980 = c == Cause.INFLUENZA ? 1 : 0;
            endsOk &= Math.abs(CausesOfDeath.history(c, month(1980, 1)) - expected1980) < 1e-12;
            for (int m = 1; m <= lastMonth; m++) {
                double h = CausesOfDeath.history(c, m);
                nonNegative &= h >= 0;
                // MED4: polio's epidemics rose above its ordinary 1900 level, as Canada's did from 1927 to 1953 (section 16)
                if (c != Cause.CHILDBIRTH && c != Cause.POLIO) notAbove &= h <= 1 + 1e-12;
            }
        }
        assertTrue("history is 1 in January 1900 for every cause of 1900", januaryOk);
        assertTrue("...and 0 in January 1980 for every cause but the influenza, whose months carry it", endsOk);
        assertTrue("...never negative in two hundred years", nonNegative);
        assertTrue("...and never above 1900's value, childbirth and polio aside", notAbove);
        boolean polioRisesInItsYears = true;
        for (int m = 1; m <= lastMonth; m++) {
            int y = CityCalendar.yearOf(m);
            if (y < CausesOfDeath.POLIO_FIRST_YEAR || y > CausesOfDeath.polioLastYear()) {
                polioRisesInItsYears &= CausesOfDeath.history(Cause.POLIO, m) <= 1 + 1e-12;
            }
        }
        assertTrue("...polio above it only in Canada's own years of it, " + CausesOfDeath.POLIO_FIRST_YEAR + " to " + CausesOfDeath.polioLastYear()
                + ", and there in the epidemics", polioRisesInItsYears && CausesOfDeath.history(Cause.POLIO, month(1953, 8)) > 1
                && CausesOfDeath.history(Cause.POLIO, month(1937, 8)) > 1);
        double maxBirth = 0;
        int firstUp = Integer.MAX_VALUE, lastUp = 0;
        for (int m = 1; m <= lastMonth; m++) {
            double h = CausesOfDeath.history(Cause.CHILDBIRTH, m);
            maxBirth = Math.max(maxBirth, h);
            if (h > 1 + 1e-12) { firstUp = Math.min(firstUp, m); lastUp = Math.max(lastUp, m); }
        }
        check("mothers' deaths peak at 1930's 5.8 over 1900's MOTHERS_1900", maxBirth, 5.8 / CausesOfDeath.MOTHERS_1900, 1e-12);
        assertTrue("...and sit above 1900's only between 1921 and 1940",
                firstUp >= month(1921, 1) && lastUp <= month(1940, 1));
        assertTrue("the mean outbreak is a real severity, between Health's floor and its largest peak",
                CausesOfDeath.OUTBREAK_MEAN_SEVERITY > Health.OUTBREAK_FLOOR
                        && CausesOfDeath.OUTBREAK_MEAN_SEVERITY < Health.OUTBREAK_MAX_PEAK);

        /* ============ 2. a 1900 city dies of each cause at its 1900 rate ============ */
        System.out.println("\n--- a 1900 city dies of each cause at 1900's rate ---");
        double[] in1900 = year(model, 1900);
        Cause[] counted = {Cause.TYPHOID, Cause.DIARRHOEA, Cause.OUTBREAK, Cause.TB, Cause.PNEUMONIA};
        for (Cause c : counted) {
            int i = c.ordinal();
            double rate = CausesOfDeath.RATE_1900[i];
            double held = rate * meanHistory(c, 1900);
            System.out.printf("   %-22s %8.2f per 100,000 in 1900; the rate is %.1f, %.1f%% of it%n",
                    c.label(), in1900[i], rate, 100 * in1900[i] / rate);
            checkRel(c.label() + " takes 1900's rate, less history's first year, within 5%",
                    in1900[i], held, .05);
            assertTrue("...and never more than the rate itself", in1900[i] <= rate * (1 + 1e-9));
        }
        double mothers = in1900[Cause.CHILDBIRTH.ordinal()] * (CITY / 100_000) / (births() * 12) * 1000;
        check("mothers die at " + CausesOfDeath.MOTHERS_1900 + " per 1,000 births", mothers,
                CausesOfDeath.MOTHERS_1900, 1e-9 * CausesOfDeath.MOTHERS_1900);
        check("the influenza kills nobody in 1900", in1900[Cause.INFLUENZA.ordinal()], 0, 0);

        /* ============ 3. the split leaves a 1900 baby's rate where it was ============ */
        System.out.println("\n--- the split leaves a 1900 baby's death rate where it was ---");
        double top = Healthcare.CHILDCARE_SWING;
        for (AgeBand b : new AgeBand[]{AgeBand.BABY, AgeBand.CHILD}) {
            double base = b.getAnnualMortality();
            double parts = 0, raw = 0;
            for (Cause c : CAUSES) {
                parts += CausesOfDeath.share(c, b) * base * (top - 1);
                if (c != Cause.CHILDBIRTH && c != Cause.INFLUENZA) raw += CausesOfDeath.rate1900(c, b) / (base * (top - 1));
            }
            check(b.getLabel() + ": the factor kept and the causes' parts make the swing's top again",
                    base * CausesOfDeath.keptFactor(b, top) + parts, base * top, 1e-12);
            System.out.printf("   %s: the causes name %.1f%% of the swing's excess (%.1f%% before the cap)%n",
                    b.getLabel().toLowerCase(), 100 * CausesOfDeath.split(b), 100 * raw);
            if (b == AgeBand.BABY) {
                assertTrue("fixture: babies' shares are under the cap", raw < CausesOfDeath.MAX_SPLIT);
                check("babies' shares are 1900's rates over the excess, uncapped", CausesOfDeath.split(b), raw, 1e-12);
            } else {
                assertTrue("fixture: children's shares come to more than the cap", raw > CausesOfDeath.MAX_SPLIT);
                check("children's shares are scaled to sum to MAX_SPLIT", CausesOfDeath.split(b), CausesOfDeath.MAX_SPLIT, 1e-12);
            }
        }
        check("the children's shares keep their proportions under the cap",
                CausesOfDeath.share(Cause.OUTBREAK, AgeBand.CHILD) / CausesOfDeath.share(Cause.TB, AgeBand.CHILD),
                CausesOfDeath.rate1900(Cause.OUTBREAK, AgeBand.CHILD) / CausesOfDeath.rate1900(Cause.TB, AgeBand.CHILD), 1e-9);
        check("an adult's shares of a swing are nothing", CausesOfDeath.split(AgeBand.ADULT), 0, 0);
        check("childbirth never splits a swing", CausesOfDeath.share(Cause.CHILDBIRTH, AgeBand.BABY)
                + CausesOfDeath.share(Cause.INFLUENZA, AgeBand.BABY), 0, 0);
        check("an adult's factor is untouched by the split", CausesOfDeath.keptFactor(AgeBand.ADULT, 7), 7, 0);

        int july1930 = month(1930, 7), oct1918 = month(1918, 10);
        double[] swing = swungAt(top);
        double[][] withSwing = city(model, july1930, 1, 0, 1, CausesOfDeath.OUTBREAK_MEAN_SEVERITY, swing);
        assertTrue("fixture: at the swing's top a baby dies of causes in July 1930",
                CausesOfDeath.bandTotals(withSwing)[BABY] > 0 && CausesOfDeath.bandTotals(withSwing)[CHILD] > 0);
        for (double f : new double[]{1, .5, 1 / top}) {
            double[] totals = CausesOfDeath.bandTotals(city(model, july1930, 1, 0, 1,
                    CausesOfDeath.OUTBREAK_MEAN_SEVERITY, swungAt(f)));
            assertTrue("at a factor of " + String.format("%.3f", f) + " babies and children die of no cause but the influenza",
                    totals[BABY] == 0 && totals[CHILD] == 0 && totals[ADULT] > 0);
        }
        double[] fluTotals = CausesOfDeath.bandTotals(city(model, oct1918, 1, 0, 1,
                CausesOfDeath.OUTBREAK_MEAN_SEVERITY, swungAt(1)));
        for (AgeBand b : new AgeBand[]{AgeBand.BABY, AgeBand.CHILD}) {
            int i = b.ordinal();
            double flu1918 = CausesOfDeath.INFLUENZA_DEATHS * CausesOfDeath.influenzaShare(oct1918)
                    * CausesOfDeath.DEATH_SHARE[Cause.INFLUENZA.ordinal()][i] / CausesOfDeath.PEOPLE_1901[i];
            checkRel("in October 1918 at a factor of 1 " + b.getLabel().toLowerCase() + " die of the influenza alone",
                    fluTotals[i], flu1918, 1e-9);
        }
        double[] in1980 = CausesOfDeath.bandTotals(city(model, month(1980, 1), 1, 0, 1,
                CausesOfDeath.OUTBREAK_MEAN_SEVERITY, swing));
        for (AgeBand b : new AgeBand[]{AgeBand.BABY, AgeBand.CHILD}) {
            double kept = CausesOfDeath.keptFactor(b, top);
            check("in 1980 " + b.getLabel().toLowerCase() + " die of no named cause", in1980[b.ordinal()], 0, 0);
            check("in 1980 " + b.getLabel().toLowerCase() + " keep the swing less the causes' part",
                    kept, top - CausesOfDeath.split(b) * (top - 1), 1e-12);
            System.out.printf("   in 1980 an unserved %s dies at %.1f times today's rate (the swing alone is %.0f)%n",
                    one(b), kept, top);
        }

        /* ============ 4. seasons and outbreaks ============ */
        System.out.println("\n--- seasons and outbreaks ---");
        double[][] july = city(model, month(1900, 7));
        double[][] february = city(model, month(1900, 2));
        double[][] january = city(model, month(1900, 1));
        int d = Cause.DIARRHOEA.ordinal(), p = Cause.PNEUMONIA.ordinal();
        for (int b : new int[]{BABY, ADULT}) {
            String who = BANDS[b].getLabel().toLowerCase();
            double julySeason = july[d][b] / CausesOfDeath.history(Cause.DIARRHOEA, month(1900, 7));
            double februarySeason = february[d][b] / CausesOfDeath.history(Cause.DIARRHOEA, month(1900, 2));
            check("diarrhoea in " + who + " in July is DIARRHOEA_SUMMER over the rest times February's",
                    julySeason / februarySeason, CausesOfDeath.DIARRHOEA_SUMMER / CausesOfDeath.DIARRHOEA_REST, 1e-9);
            double winter = january[p][b] / CausesOfDeath.history(Cause.PNEUMONIA, month(1900, 1));
            double summer = july[p][b] / CausesOfDeath.history(Cause.PNEUMONIA, month(1900, 7));
            check("pneumonia in " + who + " in January is PNEUMONIA_WINTER over the rest times July's",
                    winter / summer, CausesOfDeath.PNEUMONIA_WINTER / CausesOfDeath.PNEUMONIA_REST, 1e-9);
        }
        check("typhoid has no season", july[Cause.TYPHOID.ordinal()][ADULT] / february[Cause.TYPHOID.ordinal()][ADULT], 1, 1e-12);
        double mean = CausesOfDeath.OUTBREAK_MEAN_SEVERITY;
        int o = Cause.OUTBREAK.ordinal();
        double[][] quiet = city(model, month(1900, 5), 1, 0, 1, 0, topOfSwing());
        double[][] atMean = city(model, month(1900, 5), 1, 0, 1, mean, topOfSwing());
        double[][] doubled = city(model, month(1900, 5), 1, 0, 1, 2 * mean, topOfSwing());
        boolean quietOk = true;
        for (int b = 0; b < BANDS.length; b++) quietOk &= quiet[o][b] == 0;
        assertTrue("fixture: with an outbreak running the babies and children do die of one", atMean[o][BABY] > 0 && atMean[o][CHILD] > 0);
        assertTrue("with no outbreak running nobody dies of one", quietOk);
        for (int b : new int[]{BABY, CHILD, TEEN}) {
            checkRel("outbreak deaths in " + BANDS[b].getLabel().toLowerCase() + " double when the severity does",
                    doubled[o][b], 2 * atMean[o][b], 1e-12);
        }

        Health health = new Health();
        int runMonths = 120_000;
        double severitySum = 0;
        int outbreakMonths = 0;
        for (int m = 1; m <= runMonths; m++) {
            health.advanceMonth(0, 1000, m);
            severitySum += health.getOutbreakSeverity();
            if (health.isOutbreak()) outbreakMonths++;
        }
        double measured = severitySum / runMonths;
        assertTrue("fixture: Health alone had outbreaks in a tenth of its months or fewer, and some",
                outbreakMonths > 0 && outbreakMonths < runMonths / 10);
        checkRel("Health's mean outbreak severity over " + runMonths + " months is OUTBREAK_MEAN_SEVERITY",
                measured, mean, .10);
        System.out.printf("   OUTBREAK_MEAN_SEVERITY %.6f; measured %.6f over %d months (%.1f%% of the months are in an outbreak)%n",
                mean, measured, runMonths, 100.0 * outbreakMonths / runMonths);

        /* ============ 5. history on its dates ============ */
        System.out.println("\n--- history on its dates ---");
        int ty = Cause.TYPHOID.ordinal(), tb = Cause.TB.ordinal(), bi = Cause.CHILDBIRTH.ordinal();
        double[][] jan1900 = city(model, month(1900, 1));
        check("typhoid in 1915 is 1/40.8 of 1900's (chlorination, Toronto 40.8 to 1.0)",
                CausesOfDeath.history(Cause.TYPHOID, month(1915, 1)), 1 / CausesOfDeath.RATE_1900[ty], 1e-12);
        checkRel("...and so is an adult's typhoid rate that January",
                city(model, month(1915, 1))[ty][ADULT] / jan1900[ty][ADULT], 1 / CausesOfDeath.RATE_1900[ty], 1e-9);
        checkRel("TB in 1948 is 37 of 1900's 180", city(model, month(1948, 1))[tb][ADULT] / jan1900[tb][ADULT],
                37 / CausesOfDeath.RATE_1900[tb], 1e-9);
        double[] jan1944 = dead(city(model, month(1944, 1)));
        check("mothers in January 1944 die at 2.8 per 1,000 births (penicillin)",
                jan1944[bi] / births() * 1000, 2.8, 1e-9);
        double[] jan1950 = dead(city(model, month(1950, 1)));
        check("...and in January 1950 at 1.1", jan1950[bi] / births() * 1000, 1.1, 1e-9);
        double[] study = {14, 5, 37, 55};
        Cause[] listed = {Cause.DIARRHOEA, Cause.OUTBREAK, Cause.TB, Cause.PNEUMONIA};
        for (int k = 0; k < listed.length; k++) {
            double got = average(model, listed[k], 1946, 1950);
            System.out.printf("   %-22s %8.2f per 100,000 a year over 1946-50; the study has %.0f%n",
                    listed[k].label(), got, study[k]);
            checkRel(listed[k].label() + " over 1946-50 is the study's, within 25%", got, study[k], .25);
        }
        assertTrue("typhoid over 1946-50 is under 1 per 100,000 (the study: about 0)",
                average(model, Cause.TYPHOID, 1946, 1950) < 1);
        boolean zero = true;
        for (int y : new int[]{1980, 2000}) {
            for (int k = 1; k <= 12; k++) {
                for (double[] row : city(model, month(y, k))) for (double v : row) zero &= v == 0;
            }
        }
        assertTrue("every cause is zero in every month of 1980 and 2000", zero);
        double[] last = year(model, 1979);
        assertTrue("fixture: 1979 still has deaths to take away", last[tb] > 0 && last[Cause.PNEUMONIA.ordinal()] > 0);

        /* ============ 6. the city's conditions raise a cause, never lower it ============ */
        System.out.println("\n--- the city's conditions raise a cause, never lower it ---");
        int jan1930 = month(1930, 1);
        double[][] best = city(model, jan1930);
        double[][] dry = city(model, jan1930, 0, 0, 1, mean, topOfSwing());
        double[][] half = city(model, jan1930, .5, 0, 1, mean, topOfSwing());
        assertTrue("fixture: by 1930 history has taken most of typhoid away",
                CausesOfDeath.history(Cause.TYPHOID, jan1930) < .1);
        checkRel("1930 with no piped water: an adult's typhoid is 1900's again",
                dry[ty][ADULT], jan1900[ty][ADULT], 1e-12);
        checkRel("...a baby's diarrhoea too", dry[d][BABY], jan1900[d][BABY], 1e-12);
        checkRel("1930 with half the city piped: typhoid is half-way between",
                half[ty][ADULT], (best[ty][ADULT] + dry[ty][ADULT]) / 2, 1e-12);
        for (double hungry : new double[]{.5, 1}) {
            double[][] hungrier = city(model, jan1930, 1, hungry, 1, mean, topOfSwing());
            checkRel("hunger " + hungry + " raises an adult's TB by 1 + TB_HUNGER x hungry",
                    hungrier[tb][ADULT] / best[tb][ADULT], 1 + CausesOfDeath.TB_HUNGER * hungry, 1e-12);
            checkRel("...and a baby's TB the same", hungrier[tb][BABY] / best[tb][BABY],
                    1 + CausesOfDeath.TB_HUNGER * hungry, 1e-12);
            checkRel("...and summer diarrhoea by 1 + DIARRHOEA_HUNGER x hungry",
                    hungrier[d][BABY] / best[d][BABY], 1 + CausesOfDeath.DIARRHOEA_HUNGER * hungry, 1e-12);
        }
        double[][] uncared = city(model, jan1930, 1, 0, 0, mean, topOfSwing());
        checkRel("no general care raises an adult's pneumonia by 1 + UNCARED",
                uncared[p][ADULT] / best[p][ADULT], 1 + CausesOfDeath.UNCARED, 1e-12);
        check("...and leaves a baby's pneumonia alone (childcare is theirs)", uncared[p][BABY], best[p][BABY], 0);
        checkRel("...and raises an adult's TB the same", uncared[tb][ADULT] / best[tb][ADULT], 1 + CausesOfDeath.UNCARED, 1e-12);
        checkRel("...and the mothers' deaths", uncared[bi][ADULT] / best[bi][ADULT], 1 + CausesOfDeath.UNCARED, 1e-12);
        assertTrue("fixture: TB's hunger and no care together would be over the cap",
                (1 + CausesOfDeath.TB_HUNGER) * (1 + CausesOfDeath.UNCARED) > CausesOfDeath.CONDITION_CAP);
        double[][] worst = city(model, jan1930, 1, 1, 0, mean, topOfSwing());
        checkRel("every condition at its worst holds an adult's TB at CONDITION_CAP",
                worst[tb][ADULT] / best[tb][ADULT], CausesOfDeath.CONDITION_CAP, 1e-12);
        boolean neverBelow = true, clamped = true;
        double[] grid = {0, .5, 1};
        for (int m = 1; m <= month(1980, 12); m += 7) {
            double[][] base = city(model, m);
            for (double piped : grid) for (double hungry : grid) for (double general : grid) {
                double[][] rates = city(model, m, piped, hungry, general, mean, topOfSwing());
                for (int c = 0; c < CAUSES.length; c++) for (int b = 0; b < BANDS.length; b++) {
                    neverBelow &= rates[c][b] >= base[c][b] * (1 - 1e-12);
                }
            }
        }
        double[][] out = city(model, jan1930, 5, 3, -2, mean, topOfSwing());
        double[][] edge = city(model, jan1930, 1, 1, 0, mean, topOfSwing());
        double[][] wild = city(model, jan1930, -4, 1, 0, mean, topOfSwing());
        double[][] dryWorst = city(model, jan1930, 0, 1, 0, mean, topOfSwing());
        for (int c = 0; c < CAUSES.length; c++) for (int b = 0; b < BANDS.length; b++) {
            clamped &= out[c][b] == edge[c][b] && wild[c][b] == dryWorst[c][b];
        }
        assertTrue("no piped water, hunger or lack of care takes any cause below its history, in any month to 1980", neverBelow);
        assertTrue("shares outside 0 to 1 are held to the ends", clamped);

        /* ============ 7. the 1918 influenza ============ */
        System.out.println("\n--- the 1918 influenza ---");
        int inf = Cause.INFLUENZA.ordinal();
        boolean onlyInItsMonths = true;
        int fluMonths = 0;
        for (int m = 1; m <= month(2000, 12); m++) {
            double[] row = city(model, m)[inf];
            boolean any = false;
            for (double v : row) any |= v > 0;
            if (CausesOfDeath.influenzaShare(m) > 0) { fluMonths++; onlyInItsMonths &= any; }
            else onlyInItsMonths &= !any;
        }
        assertTrue("the influenza kills in the months it has a share of and in no other", onlyInItsMonths);
        check("...and it ran for ten months", fluMonths, 10, 0);
        double fluDead = 0;
        for (int m = CausesOfDeath.INFLUENZA_FIRST; m <= CausesOfDeath.INFLUENZA_LAST; m++) fluDead += dead(city(model, m))[inf];
        checkRel("October 1918 to March 1920 the city loses INFLUENZA_DEATHS of its people",
                fluDead, CausesOfDeath.INFLUENZA_DEATHS * CITY, 1e-9);
        check("October 1918 holds .35 of the dead", CausesOfDeath.influenzaShare(oct1918), .35, 1e-12);
        double peak = 0, sick = 0;
        int peakMonth = 0;
        for (int m = 1; m <= month(2000, 12); m++) {
            double s = CausesOfDeath.influenzaSick(m);
            sick += s;
            if (s > peak) { peak = s; peakMonth = m; }
        }
        check("the sick peak in October 1918, at INFLUENZA_SICK x .35", peak, CausesOfDeath.INFLUENZA_SICK * .35, 1e-12);
        check("...in October 1918", peakMonth, oct1918, 0);
        check("September 1918 has no influenza sick", CausesOfDeath.influenzaSick(month(1918, 9)), 0, 0);
        check("...nor has April 1920", CausesOfDeath.influenzaSick(month(1920, 4)), 0, 0);
        check("over the epidemic a quarter of the people were sick, INFLUENZA_SICK", sick, CausesOfDeath.INFLUENZA_SICK, 1e-12);

        /* ============ 8. booking the dead, the TB sick and the save ============ */
        System.out.println("\n--- booking the dead, the TB sick and the save ---");
        CausesOfDeath books = new CausesOfDeath();
        int july1900 = month(1900, 7);
        double[][] rates = city(books, july1900, 1, .3, .6, mean, topOfSwing());
        double[] bandRates = CausesOfDeath.bandTotals(rates);
        double[] cohortsDead = new double[BANDS.length];
        double[] p1900 = people();
        for (int b = 0; b < BANDS.length; b++) cohortsDead[b] = p1900[b] * bandRates[b] * .8;   // the cap took a fifth
        books.book(july1900, rates, cohortsDead);
        check("the causes' dead add up to the dead the cohorts booked", books.getLastDeaths(), sum(cohortsDead), 1e-9 * sum(cohortsDead));
        double byHand = 0;
        for (int b = 0; b < BANDS.length; b++) byHand += cohortsDead[b] * rates[tb][b] / bandRates[b];
        checkRel("...TB's are each band's dead by TB's share of its rate", books.getLastDeaths(Cause.TB), byHand, 1e-12);
        boolean bandsOk = true;
        for (int b = 0; b < BANDS.length; b++) {
            double s = 0;
            for (int c = 0; c < CAUSES.length; c++) s += bandRates[b] > 0 ? cohortsDead[b] * rates[c][b] / bandRates[b] : 0;
            bandsOk &= Math.abs(s - cohortsDead[b]) <= 1e-9 * Math.max(1, cohortsDead[b]);
        }
        assertTrue("...and every band's dead are given out whole", bandsOk);
        double[][] oneCause = new double[CAUSES.length][BANDS.length];
        oneCause[Cause.TB.ordinal()][ADULT] = .25;
        oneCause[Cause.PNEUMONIA.ordinal()][ADULT] = .75;
        CausesOfDeath two = new CausesOfDeath();
        double[] adultsDead = new double[BANDS.length];
        adultsDead[ADULT] = 40;
        adultsDead[BABY] = 9;     // a band with no rate has nothing to book
        two.book(1, oneCause, adultsDead);
        check("two causes split a band's dead by their rates: TB 25%", two.getLastDeaths(Cause.TB), 10, 1e-12);
        check("...pneumonia 75%", two.getLastDeaths(Cause.PNEUMONIA), 30, 1e-12);
        check("a band with no rate books nothing", two.getLastDeaths(), 40, 1e-12);

        CausesOfDeath ring = new CausesOfDeath();
        double[][] diarrhoea = new double[CAUSES.length][BANDS.length];
        diarrhoea[d][ADULT] = 1;
        double all = 0, lastTwelve = 0;
        for (int m = 1; m <= 13; m++) {
            double[] one = new double[BANDS.length];
            one[ADULT] = 10 * m;
            ring.book(m, diarrhoea, one);
            all += 10 * m;
            if (m >= 2) lastTwelve += 10 * m;
        }
        check("after thirteen months the twelve-month sum has dropped the first", ring.getYearDeaths(Cause.DIARRHOEA), lastTwelve, 1e-9);
        check("...and the total has not", ring.getTotalDeaths(Cause.DIARRHOEA), all, 1e-9);
        check("...and last month's is the thirteenth", ring.getLastDeaths(Cause.DIARRHOEA), 130, 1e-12);
        check("a cause that was never booked has none", ring.getTotalDeaths(Cause.TB), 0, 0);

        /* the TB sick */
        CausesOfDeath sickModel = new CausesOfDeath();
        double[][] tbRates = city(sickModel, july1900, 1, .3, .6, mean, topOfSwing());
        double tbSick = 0, adultsTb = 0;
        for (AgeBand b : BANDS) {
            double part = p1900[b.ordinal()] * tbRates[tb][b.ordinal()] / Sickness.deathChance(b);
            tbSick += part;
            if (b == AgeBand.ADULT) adultsTb = part;
        }
        check("the TB sick are the TB's dead over the long sick's chance, band by band", sickModel.getTbSick(), tbSick, 1e-9 * tbSick);
        check("...the adults' part being their TB deaths over Sickness.deathChance(ADULT)", adultsTb,
                p1900[ADULT] * tbRates[tb][ADULT] / Sickness.deathChance(AgeBand.ADULT), 1e-9);
        assertTrue("fixture: the adults are most of the TB sick", adultsTb > .5 * tbSick && tbSick > 0);
        System.out.printf("   the 1900 city has %.0f people sick of TB for a year or more, %.2f%% of the city%n",
                tbSick, 100 * tbSick / CITY);

        /* bad arguments */
        double[][] none = sickModel.rates(july1900, null, topOfSwing(), 1, 0, 1, mean, 1);
        boolean zeros = none.length == CAUSES.length && sickModel.getTbSick() == 0;
        for (double[] row : none) for (double v : row) zeros &= row.length == BANDS.length && v == 0;
        assertTrue("a null people array gives zeros and no TB sick", zeros);
        zeros = true;
        for (double[] row : sickModel.rates(july1900, people(), new double[3], 1, 0, 1, mean, 1)) for (double v : row) zeros &= v == 0;
        for (double[] row : sickModel.rates(july1900, new double[7], topOfSwing(), 1, 0, 1, mean, 1)) for (double v : row) zeros &= v == 0;
        for (double[] row : sickModel.rates(july1900, people(), null, 1, 0, 1, mean, 1)) for (double v : row) zeros &= v == 0;
        assertTrue("...and so does a length that is not the bands'", zeros);
        double nan = Double.NaN, inf1 = Double.POSITIVE_INFINITY;
        boolean sane = true;
        double[][] fuzz = {
            {nan, nan, nan, nan, -1, 0}, {-3, 7, inf1, 2, 2, 2}, {0.5, 0.5, 0.5, 0.5, 0.5, 0.5}
        };
        for (double[] odd : fuzz) {
            double[] peopleOdd = {odd[0], 1000, odd[1], 5000, odd[2], 0};
            double[] factorOdd = {nan, inf1, -5, 1e9, odd[3], odd[4]};
            for (int m : new int[]{1, oct1918, july1930, month(1950, 6), month(2100, 3), -4, 0}) {
                double[][] r = sickModel.rates(m, peopleOdd, factorOdd, odd[5], nan, -7, inf1, nan);
                double[][] r2 = sickModel.rates(m, people(), swungAt(1e9), nan, 5, nan, -1, -9);
                for (double[][] g : new double[][][]{r, r2}) {
                    for (double[] row : g) for (double v : row) sane &= Double.isFinite(v) && v >= 0;
                }
                sane &= Double.isFinite(sickModel.getTbSick()) && sickModel.getTbSick() >= 0;
            }
        }
        assertTrue("garbage in (NaN, negatives, infinities) still gives finite rates of at least zero", sane);

        /* the save */
        CausesOfDeath played = new CausesOfDeath();
        for (int m = 1; m <= 15; m++) {
            double[][] r = city(played, m, 1, .1, .9, mean, topOfSwing());
            double[] deaths = new double[BANDS.length];
            double[] bt = CausesOfDeath.bandTotals(r);
            for (int b = 0; b < BANDS.length; b++) deaths[b] = p1900[b] * bt[b];
            played.book(m, r, deaths);
        }
        double[] state = played.getState();
        int n = CAUSES.length;
        check("the state is last month's, the totals, the ring and the TB sick; then (MED2) the excess, the named by band, the rest and the base",
                state.length, n + n + n * 12 + 1 + n + n * BANDS.length + BANDS.length + BANDS.length, 0);
        CausesOfDeath back = new CausesOfDeath();
        assertTrue("a state of the right length is taken", back.restore(state));
        boolean gettersOk = Arrays.equals(state, back.getState()) && back.getTbSick() == played.getTbSick()
                && back.getLastDeaths() == played.getLastDeaths();
        for (Cause c : CAUSES) {
            gettersOk &= back.getLastDeaths(c) == played.getLastDeaths(c)
                    && back.getYearDeaths(c) == played.getYearDeaths(c)
                    && back.getTotalDeaths(c) == played.getTotalDeaths(c);
        }
        assertTrue("the restored instance gives back every getter, and the state itself", gettersOk);
        assertTrue("fixture: the played city has dead of each named cause", played.getTotalDeaths(Cause.TB) > 0
                && played.getYearDeaths(Cause.DIARRHOEA) > 0 && played.getTbSick() > 0);
        double[] keep = back.getState();
        assertTrue("a state one too short is refused", !back.restore(Arrays.copyOf(state, state.length - 1)));
        assertTrue("...one too long", !back.restore(Arrays.copyOf(state, state.length + 1)));
        assertTrue("...empty", !back.restore(new double[0]));
        assertTrue("...and null", !back.restore(null));
        assertTrue("a refused state leaves the instance as it was", Arrays.equals(keep, back.getState()));
        back.reset();
        assertTrue("a reset city has booked nothing", back.getTotalDeaths(Cause.TB) == 0 && back.getYearDeaths(Cause.TB) == 0
                && back.getTbSick() == 0 && sum(back.getState()) == 0);

        todaysSharesAreCanadas2024();
        todaysHistory();
        theBaseConserves();
        namingIsNotDying();
        todaysCausesSaved();
        polio(model);

        Game city = founded();
        realCityBooksTheCauses(city);
        theInfluenzaInARealCity(city);

        againstTheLifeTables();

        System.out.println();
        System.out.println(fails == 0 ? "The dead have causes, and history takes them away." : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ===================================================================
       11-15. TODAY'S CAUSES (MED2): named shares of the base, with history's factor
       =================================================================== */

    /** The three life tables' years: Statistics Canada's abridged tables for 1920-22, 1950-52 and 1980-82, both sexes [LT-N]. */
    static final int[] TABLE_YEARS = {1921, 1951, 1981};

    /** The tables' ages, 90 and over the last interval. */
    static final int[] TABLE_AGES = {0, 1, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 85, 90};

    /**
     * Survivors at each age of 100,000 born, lx, [table][age]: D. Nagnur, Longevity and Historical Life Tables
     * 1921-1981 (Abridged): Canada and the Provinces, Statistics Canada 89-506, 1986, Appendix D, Canada [LT-N].
     */
    static final double[][] TABLE_L = {
        {100000, 91774, 89179, 87970, 87087, 85854, 84264, 82586, 80892, 78884, 76633, 73859, 70244, 65211, 58615, 49314, 37103, 23743, 12026, 4051},
        {100000, 96205, 95479, 95099, 94776, 94267, 93607, 92942, 92141, 91076, 89489, 87042, 83408, 78066, 70432, 60418, 47426, 31830, 16720, 5993},
        {100000, 99049, 98840, 98699, 98547, 98116, 97617, 97151, 96671, 95997, 94956, 93257, 90544, 86412, 80375, 71772, 60328, 46044, 30100, 15287}
    };

    /** The years lived from each age on, Tx, [table][age], the same tables [LT-N]. */
    static final double[][] TABLE_T = {
        {5972624, 5878313, 5518588, 5075715, 4638066, 4205567, 3780181, 3363036, 2954274, 2554719, 2165767, 1789254, 1428527, 1089266, 778811, 507820, 290932, 138920, 50621, 12024},
        {6850753, 6753587, 6370870, 5894427, 5419714, 4947038, 4477321, 4010920, 3548130, 3089924, 2638224, 2196469, 1769739, 1365219, 992999, 664757, 393985, 195403, 75042, 20158},
        {7538670, 7439366, 7043773, 6549927, 6056754, 5565025, 5075686, 4588770, 4104172, 3622385, 3144789, 2673907, 2213896, 1770813, 1352914, 971420, 639985, 373117, 182649, 69320}
    };

    /** A table's survivors at an age, log-linear between its ages. */
    static double tableL(int k, double age) {
        int i = tableAge(age);
        double n = TABLE_AGES[i + 1] - TABLE_AGES[i], x = age - TABLE_AGES[i];
        return TABLE_L[k][i] * Math.pow(TABLE_L[k][i + 1] / TABLE_L[k][i], x / n);
    }

    /** A table's years lived from an age on: Tx at the age below, less the survivors' years between, on the same curve. */
    static double tableT(int k, double age) {
        int i = tableAge(age);
        double n = TABLE_AGES[i + 1] - TABLE_AGES[i], x = age - TABLE_AGES[i];
        double r = Math.log(TABLE_L[k][i + 1] / TABLE_L[k][i]) / n;
        double lived = Math.abs(r) < 1e-15 ? TABLE_L[k][i] * x : TABLE_L[k][i] * (Math.exp(r * x) - 1) / r;
        return TABLE_T[k][i] - lived;
    }

    /* the table's interval an age is in, below 90 */
    static int tableAge(double age) {
        int i = 0;
        while (i + 2 < TABLE_AGES.length && age >= TABLE_AGES[i + 1]) i++;
        return i;
    }

    /**
     * A band's death rate in a life table, the deaths over the years lived in its ages, (l(from) - l(to)) / (T(from) -
     * T(to)): the stationary population's, as AgeBand's own rates are struck. Elders, an open band, die at l85 / T85.
     */
    static double lifeTableRate(int k, AgeBand b) {
        double from = b.getFromAge();
        if (b.next() == null) return tableL(k, from) / tableT(k, from);
        double to = b.getToAge();
        return (tableL(k, from) - tableL(k, to)) / (tableT(k, from) - tableT(k, to));
    }

    /** The readings of the medical rows the sections below sweep: none, today's, a 1900 city that found nothing, one that found streptomycin twenty years early, and ones that found the infants' vaccine (M11) and statins (M10) ten years early (MED3). */
    static MedicalRows[] readings() {
        return new MedicalRows[]{null, MedicalRows.TODAY, MedicineCheck.nothingFound(),
                MedicalRows.of(MedicineCheck.foundAhead("PM6", 240), true),
                MedicalRows.of(MedicineCheck.foundAhead("M11", 120), true),
                MedicalRows.of(MedicineCheck.foundAhead("M10", 120), true)};
    }

    /* ----------------- 11. each share against Canada's 2024 rate ----------------- */

    static void todaysSharesAreCanadas2024() {
        System.out.println("\n--- today's causes: each share is Canada's 2024 rate over the band's base (MED2) ---");
        // health.md 3.1's table, per 100,000 a year, heart, stroke, cancer, diabetes and kidney failure, and its sums of shares
        AgeBand[] older = {AgeBand.ADULT, AgeBand.SENIOR, AgeBand.ELDER};
        double[][] study = {{42.8, 8.1, 98.4, 7.2, 2.0}, {471.8, 118.7, 892, 62.4, 36.7}, {2729.6, 665.7, 2026, 228.8, 213.8}};
        double[] sums = {.70, .55, .46};
        for (int i = 0; i < older.length; i++) {
            AgeBand b = older[i];
            double sum = 0;
            for (int k = 0; k < CausesOfDeath.TODAYS.size(); k++) {
                Cause c = CausesOfDeath.TODAYS.get(k);
                checkRel(b.getLabel() + ", " + c.label() + ": the share times the base is Canada's 2024 " + study[i][k] + " per 100,000",
                        CausesOfDeath.todayShare(c, b) * b.getAnnualMortality() * 100_000, study[i][k], 1e-12);
                sum += CausesOfDeath.todayShare(c, b);
            }
            check(b.getLabel() + ": the five name about " + sums[i] + " of the base", sum, sums[i], .006);
        }
        // the young bands: cancer, 2.2% of the babies' base, 28% of the children's and 12% of the teens'
        check("babies' cancer is 2.2% of their base", CausesOfDeath.todayShare(Cause.CANCER, AgeBand.BABY), .022, 1e-12);
        check("children's is 28%", CausesOfDeath.todayShare(Cause.CANCER, AgeBand.CHILD), .28, 1e-12);
        check("teens' is 12%", CausesOfDeath.todayShare(Cause.CANCER, AgeBand.TEEN), .12, 1e-12);
        check("pneumonia names about 3.4% of the elders' base (health.md 3.7)", CausesOfDeath.todayShare(Cause.PNEUMONIA, AgeBand.ELDER), .034, .0005);
        boolean capped = true;
        for (AgeBand b : BANDS) {
            double sum = 0;
            for (Cause c : CAUSES) sum += CausesOfDeath.todayShare(c, b);
            capped &= sum < CausesOfDeath.MAX_SPLIT;
            System.out.printf("   %s: the causes name %.1f%% of today's base%n", b.getLabel().toLowerCase(), 100 * sum);
        }
        assertTrue("no band's named shares come to MAX_SPLIT", capped);
        assertTrue("pneumonia, TB and children's diarrhoea name today's level past 1980 (R6-G-K call 2), and diarrhoea only the young",
                CausesOfDeath.namedToday(Cause.PNEUMONIA) && CausesOfDeath.namedToday(Cause.TB) && CausesOfDeath.namedToday(Cause.DIARRHOEA)
                        && CausesOfDeath.todayShare(Cause.DIARRHOEA, AgeBand.ADULT) == 0 && CausesOfDeath.todayShare(Cause.DIARRHOEA, AgeBand.BABY) > 0);
        assertTrue("...and typhoid, the outbreaks, childbirth and the influenza name nothing today",
                !CausesOfDeath.namedToday(Cause.TYPHOID) && !CausesOfDeath.namedToday(Cause.OUTBREAK)
                        && !CausesOfDeath.namedToday(Cause.CHILDBIRTH) && !CausesOfDeath.namedToday(Cause.INFLUENZA));
        int late = month(2100, 1);
        assertTrue("so pneumonia can kill in 2100, and typhoid cannot", CausesOfDeath.canKill(Cause.PNEUMONIA, late)
                && !CausesOfDeath.canKill(Cause.TYPHOID, late) && CausesOfDeath.canKill(Cause.HEART, late));

        // what the Services notes read (MED2 review, P2): the diseases of 1900 down to today's level, and the TB sick
        int y1950 = month(1950, 1);
        boolean todayNever = true;
        for (Cause c : CausesOfDeath.TODAYS) todayNever &= !CausesOfDeath.killsAboveToday(c, y1950) && !CausesOfDeath.killsAboveToday(c, late);
        assertTrue("TB and pneumonia kill above today's level in 1950 and not in 2100; today's five never do",
                CausesOfDeath.killsAboveToday(Cause.TB, y1950) && CausesOfDeath.killsAboveToday(Cause.PNEUMONIA, y1950)
                        && !CausesOfDeath.killsAboveToday(Cause.TB, late) && !CausesOfDeath.killsAboveToday(Cause.PNEUMONIA, late) && todayNever);
        assertTrue("...the influenza only in its months", CausesOfDeath.killsAboveToday(Cause.INFLUENZA, CausesOfDeath.INFLUENZA_FIRST)
                && !CausesOfDeath.killsAboveToday(Cause.INFLUENZA, CausesOfDeath.INFLUENZA_LAST + 1));
        assertTrue("the causes of 1900 still killing once down are those today's base names: diarrhoea, TB and pneumonia",
                CausesOfDeath.of1900StillKilling().equals(java.util.List.of(Cause.DIARRHOEA, Cause.TB, Cause.PNEUMONIA)));
        CausesOfDeath fresh = new CausesOfDeath();
        assertTrue("the diseases of 1900 are down in 2100 and not in 1950: no longer \"gone\" never",
                fresh.diseasesOf1900Down(late) && !fresh.diseasesOf1900Down(y1950));
        double[][] unpiped = new double[CAUSES.length][BANDS.length];
        double[] typhoidDead = new double[BANDS.length];
        unpiped[Cause.TYPHOID.ordinal()][AgeBand.ADULT.ordinal()] = 1;
        typhoidDead[AgeBand.ADULT.ordinal()] = 1;
        CausesOfDeath dirty = new CausesOfDeath();
        dirty.book(late, unpiped, typhoidDead);
        assertTrue("...but not in 2100 in a month typhoid killed (the water not piped)", !dirty.diseasesOf1900Down(late));
        CausesOfDeath sick = new CausesOfDeath();
        city(sick, y1950);
        double sick1950 = sick.getTbSick();
        city(sick, month(1990, 1));
        assertTrue("TB's sick are its 1900 excess's: some in 1950, none in 1990 though TB still kills, so the note goes with the excess",
                sick1950 >= 1 && sick.getTbSick() == 0 && CausesOfDeath.canKill(Cause.TB, month(1990, 1)));
    }

    /* ----------------- 12. their history ----------------- */

    static void todaysHistory() {
        System.out.println("\n--- today's causes' history: H on its knots, and 1 from 2024 ---");
        check("heart disease's H is 5.51 in January 1950 (health.md 3.2)", CausesOfDeath.todayHistory(Cause.HEART, AgeBand.ADULT, month(1950, 1)), 5.51, 1e-12);
        check("...and 1.945 in 2000, Canada's own", CausesOfDeath.todayHistory(Cause.HEART, AgeBand.SENIOR, month(2000, 1)), 222.7 / 114.5, 1e-12);
        check("the elders' heart disease is today's in 2000: k holds at the 1981 fit to 2024, no rise to HD-3's 1.70 (MED2 review, P2)",
                CausesOfDeath.todayHistory(Cause.HEART, AgeBand.ELDER, month(2000, 1)), 1, 1e-12);
        assertTrue("...so the elders' base factor is no higher in 2000 than in 1981, as Canada's 85+ died less",
                CausesOfDeath.baseFactor(AgeBand.ELDER, month(2000, 7), null) <= CausesOfDeath.baseFactor(AgeBand.ELDER, month(1981, 7), null));
        for (int y : TABLE_YEARS) {
            double fraction = y == 1921 ? CausesOfDeath.ELDER_EXCESS_1921 : y == 1951 ? CausesOfDeath.ELDER_EXCESS_1951 : CausesOfDeath.ELDER_EXCESS_1981;
            for (Cause c : new Cause[]{Cause.HEART, Cause.STROKE}) {
                double all = CausesOfDeath.todayHistory(c, AgeBand.ADULT, month(y, 7));
                check("the elders' " + c.label() + " in July " + y + " takes the fitted fraction of all ages' excess (MED2 notes)",
                        CausesOfDeath.todayHistory(c, AgeBand.ELDER, month(y, 7)), 1 + (all - 1) * fraction, 1e-12);
            }
        }
        check("stroke's is 9.02 in 1900", CausesOfDeath.todayHistory(Cause.STROKE, AgeBand.ADULT, month(1900, 1)), 9.02, 1e-12);
        check("cancer's .789 in 1900", CausesOfDeath.todayHistory(Cause.CANCER, AgeBand.ELDER, month(1900, 1)), .789, 1e-12);
        check("...and 1.548 at the 1988 peak", CausesOfDeath.todayHistory(Cause.CANCER, AgeBand.ADULT, month(1988, 1)), 1.548, 1e-12);
        check("diabetes's 2.15 at the 2002 peak", CausesOfDeath.todayHistory(Cause.DIABETES, AgeBand.SENIOR, month(2002, 1)), 35.4 / 16.5, 1e-12);
        check("...the elders' .21 in 1900, when few lived to die of it", CausesOfDeath.todayHistory(Cause.DIABETES, AgeBand.ELDER, month(1900, 1)), .21, 1e-12);
        check("kidney failure's 1.566 in 2000, and held there before", CausesOfDeath.todayHistory(Cause.KIDNEY, AgeBand.ELDER, month(1950, 1)), 15.5 / 9.9, 1e-12);
        boolean babies = true, nonNegative = true, oneLate = true, noExcess = true;
        for (int m = 1; m <= month(2100, 12); m++) {
            for (Cause c : CausesOfDeath.TODAYS) {
                noExcess &= CausesOfDeath.history(c, m) == 0;
                for (AgeBand b : BANDS) {
                    double h = CausesOfDeath.todayHistory(c, b, m);
                    nonNegative &= h >= 0 && Double.isFinite(h);
                    if (CausesOfDeath.isSwung(b)) babies &= h == 1;
                    if (m >= month(2024, 1)) oneLate &= h == 1;
                }
            }
        }
        assertTrue("H is never negative, 1900 to 2100", nonNegative);
        assertTrue("H is 1 for every cause and band from January 2024 to 2100", oneLate);
        assertTrue("...and today's five are 1 for babies and children in every month: their history is the swing's excess (the babies' pneumonia, below, is not one of the five)", babies);
        assertTrue("today's five have no 1900 excess: history() is 0 for them in every month", noExcess);
        // MED3: the babies' pneumonia is the one swung-band history, the infants' vaccine's (PNEUMONIA_BABY_H); the children's stays 1
        double unvaccinated = 1 / CausesOfDeath.PCV7_PNEUMONIA;
        check("babies' pneumonia's H is 1 / PCV7_PNEUMONIA in January 1950: the infants' vaccine came after 1980 (MED3)",
                CausesOfDeath.todayHistory(Cause.PNEUMONIA, AgeBand.BABY, month(1950, 1)), unvaccinated, 1e-12);
        check("...and in January 2002, PCV7_FROM, where the vaccine starts",
                CausesOfDeath.todayHistory(Cause.PNEUMONIA, AgeBand.BABY, month(2002, 1)), unvaccinated, 1e-12);
        check("...and halfway between in January 2004, half way from 1 / PCV7_PNEUMONIA down to 1",
                CausesOfDeath.todayHistory(Cause.PNEUMONIA, AgeBand.BABY, month(2004, 1)), (unvaccinated + 1) / 2, 1e-12);
        boolean vaccinated = true, childrenOne = true;
        for (int m = 1; m <= month(2100, 12); m++) {
            if (m >= month(2006, 1)) vaccinated &= CausesOfDeath.todayHistory(Cause.PNEUMONIA, AgeBand.BABY, m) == 1.0;
            childrenOne &= CausesOfDeath.todayHistory(Cause.PNEUMONIA, AgeBand.CHILD, m) == 1.0;
        }
        assertTrue("...and exactly 1 from January 2006 (PCV7_FROM + PCV7_YEARS) to 2100: the vaccine is today's", vaccinated);
        assertTrue("children's pneumonia's H is exactly 1 in every month 1900-2100: the vaccine was the babies'", childrenOne);
        check("teens' diabetes H in January 1925 over January 1922 is INSULIN_TEEN: insulin's fall, on DK-9's 1922 and 1925 knots",
                CausesOfDeath.todayHistory(Cause.DIABETES, AgeBand.TEEN, month(1925, 1)) / CausesOfDeath.todayHistory(Cause.DIABETES, AgeBand.TEEN, month(1922, 1)),
                CausesOfDeath.INSULIN_TEEN, 1e-12);
        double[][] rates = city(new CausesOfDeath(), month(1950, 1));
        boolean noRate = true;
        for (Cause c : CausesOfDeath.TODAYS) for (double v : rates[c.ordinal()]) noRate &= v == 0;
        assertTrue("...so rates() gives them no fourth-risk rate: they are named in the base", noRate);
        int[] years = {1900, 1921, 1951, 1981, 2000, 2023};
        System.out.println("   the base's factor for today's causes' history, by band (health.md 3.1; a naming, 1, for babies and children):");
        for (AgeBand b : BANDS) {
            StringBuilder line = new StringBuilder(String.format("     %-8s", b.getLabel().toLowerCase()));
            for (int y : years) line.append(String.format("  %d %.3f", y, CausesOfDeath.baseFactor(b, month(y, 7), null)));
            System.out.println(line);
        }
    }

    /* ----------------- 13. the base conserves ----------------- */

    static void theBaseConserves() {
        System.out.println("\n--- the base conserves: the named and the rest are the base by band, every month ---");
        double[][] factors = {swungAt(1), topOfSwing(), swungAt(.4), swungAt(4)};
        for (double[] f : factors) for (AgeBand b : BANDS) f[b.ordinal()] = CausesOfDeath.keptFactor(b, f[b.ordinal()]);
        double worst = 0;
        boolean nonNegative = true;
        int sweeps = 0;
        for (MedicalRows rows : new MedicalRows[]{null, MedicineCheck.nothingFound()}) {
            for (int m = 1; m <= month(2100, 12); m++) {
                for (double[] f : factors) {
                    double[][] named = CausesOfDeath.namedShares(m, f, rows);
                    double[] rest = CausesOfDeath.restShares(m, f, rows);
                    for (AgeBand b : BANDS) {
                        double sum = rest[b.ordinal()];
                        nonNegative &= rest[b.ordinal()] >= 0;
                        for (Cause c : CAUSES) {
                            sum += named[c.ordinal()][b.ordinal()];
                            nonNegative &= named[c.ordinal()][b.ordinal()] >= 0;
                        }
                        worst = Math.max(worst, Math.abs(sum - 1));
                    }
                    sweeps++;
                }
            }
        }
        check("every month 1900-2100 the named shares and the rest's make 1 in every band (" + sweeps + " months and factors)", worst, 0, 1e-12);
        assertTrue("...and none is negative", nonNegative);

        // MED3: the swung bands' factors struck with today's level moved on what they keep (keptFactor with the month and the rows), every reading
        double worstMoved = 0, worstLaw = 0, worstVaccine = 0;
        boolean movedNonNegative = true;
        int movedSweeps = 0, vaccinated = 0;
        double babiesPneumonia = CausesOfDeath.todayShare(Cause.PNEUMONIA, AgeBand.BABY);
        for (MedicalRows rows : readings()) {
            boolean foundNothing = true;   // no step's row found ahead of the world: none, today's, and a city that found nothing
            if (rows != null) for (var s : CausesOfDeath.STEPS) foundNothing &= rows.monthsAhead(s.code()) == 0;
            for (int m = 1; m <= month(2100, 12); m++) {
                for (double f : new double[]{.4, 1, 4}) {
                    double[] struck = new double[BANDS.length];
                    for (AgeBand b : BANDS) {
                        struck[b.ordinal()] = CausesOfDeath.keptFactor(b, f, m, rows);
                        if (CausesOfDeath.isSwung(b)) {
                            double kept = CausesOfDeath.keptFactor(b, f), t = CausesOfDeath.todayLevel(b, m, rows);
                            worstLaw = Math.max(worstLaw, Math.abs(struck[b.ordinal()] - (kept >= 1 ? kept + (t - 1) : kept * t)));
                        } else {
                            worstLaw = Math.max(worstLaw, Math.abs(struck[b.ordinal()] - f));
                        }
                    }
                    double[][] named = CausesOfDeath.namedShares(m, struck, rows);
                    double[] rest = CausesOfDeath.restShares(m, struck, rows);
                    for (AgeBand b : BANDS) {
                        double sum = rest[b.ordinal()];
                        movedNonNegative &= rest[b.ordinal()] >= 0;
                        for (Cause c : CAUSES) {
                            sum += named[c.ordinal()][b.ordinal()];
                            movedNonNegative &= named[c.ordinal()][b.ordinal()] >= 0;
                        }
                        worstMoved = Math.max(worstMoved, Math.abs(sum - 1));
                    }
                    movedSweeps++;
                    if (foundNothing && m < month(2002, 1)) {
                        double kept = CausesOfDeath.keptFactor(AgeBand.BABY, f);
                        double want = babiesPneumonia * CausesOfDeath.todayHistory(Cause.PNEUMONIA, AgeBand.BABY, m) * Math.min(1, kept) / struck[BABY];
                        worstVaccine = Math.max(worstVaccine, Math.abs(named[Cause.PNEUMONIA.ordinal()][BABY] - want));
                        vaccinated++;
                    }
                }
            }
        }
        assertTrue("fixture: babies name pneumonia of their base today, so the vaccine's history has a share to move", babiesPneumonia > 0);
        check("keptFactor(band, f, month, rows): kept + (T - 1) where a swung band keeps today's level or more, kept x T below, T its todayLevel(); f for the rest",
                worstLaw, 0, 1e-12);
        check("every month 1900-2100, every reading, f at .4, 1 and 4: the named and the rest make 1 in every band, with today's level moved (" + movedSweeps + " sweeps)",
                worstMoved, 0, 1e-12);
        assertTrue("...and none is negative", movedNonNegative);
        check("babies' pneumonia before 2002, a reading that found nothing: today's share x H x min(1, kept) over the struck factor (" + vaccinated + " sweeps)",
                worstVaccine, 0, 1e-12);

        CausesOfDeath book = new CausesOfDeath();
        double[] base = {3, 2, 1, 40, 25, 30};
        double[][] none = new double[CAUSES.length][BANDS.length];
        double gap = 0;
        boolean noExcess = true;
        for (int m : new int[]{month(1900, 1), month(1921, 6), month(1951, 6), month(1981, 6), month(2030, 1)}) {
            book.book(m, none, new double[BANDS.length], base, factors[1], null);
            for (AgeBand b : BANDS) {
                double sum = book.getLastRest(b);
                for (Cause c : CAUSES) sum += book.getLastNamed(c, b);
                gap = Math.max(gap, Math.abs(sum - base[b.ordinal()]));
                gap = Math.max(gap, Math.abs(book.getLastBase(b) - base[b.ordinal()]));
            }
            double named = 0;
            for (Cause c : CAUSES) {
                double byBand = 0;
                for (AgeBand b : BANDS) byBand += book.getLastNamed(c, b);
                gap = Math.max(gap, Math.abs(book.getLastDeaths(c) - byBand));
                named += byBand;
            }
            noExcess &= book.getLastExcessDeaths() == 0 && Math.abs(named + book.getLastRest() - sum(base)) <= 1e-9;
        }
        check("book(): each band's named dead and its rest are its base dead, to the person, and a cause's dead its bands' sum", gap, 0, 1e-9);
        assertTrue("...with no fourth-risk dead, nothing is booked as excess, and the named and the rest are every base death", noExcess);
        CausesOfDeath held = new CausesOfDeath();
        held.holdOff();
        held.book(month(1950, 1), none, new double[BANDS.length], base, factors[1], null);
        assertTrue("held off, the base is named by nobody", held.getLastDeaths() == 0 && held.getLastRest() == 0);
        CausesOfDeath three = new CausesOfDeath();
        three.book(month(1950, 1), none, new double[BANDS.length]);
        assertTrue("...nor by the three-argument book(), which books the causes of 1900 alone", three.getLastDeaths() == 0 && three.getLastBase(AgeBand.ELDER) == 0);
    }

    /** Why a real city's month did not conserve its base, or null: the named and the rest against the base, by band, and the base against the cohorts' dead of age (LongPlaytest's audit asks it every month). */
    static String unconserved(Game g) {
        CausesOfDeath book = g.getCausesOfDeath();
        if (book.isHeldOff()) return null;   // a fixture's city with the causes held off names nothing
        double[] base = CausesOfDeath.baseDeaths(g.getCohorts());
        double all = 0;
        for (AgeBand b : BANDS) {
            double named = book.getLastRest(b);
            for (Cause c : CAUSES) named += book.getLastNamed(c, b);
            double want = base[b.ordinal()];
            all += want;
            if (Math.abs(book.getLastBase(b) - want) > 1e-9 * Math.max(1, want)) return b.getLabel() + ": booked base " + book.getLastBase(b) + " against " + want;
            if (Math.abs(named - want) > 1e-9 * Math.max(1, want)) return b.getLabel() + ": named and rest " + named + " against the base " + want;
        }
        double ofAge = g.getCohorts().getLastDeathsOfAge();
        if (Math.abs(all - ofAge) > 1e-9 * Math.max(1, ofAge)) return "the bands' base " + all + " against the cohorts' dead of age " + ofAge;
        return null;
    }

    /* ----------------- 14. naming is not dying; the save ----------------- */

    static void namingIsNotDying() {
        System.out.println("\n--- naming is not dying: the factor is exactly 1 where the study calls it a naming ---");
        boolean swung = true, late = true;
        for (MedicalRows rows : readings()) {
            for (int m = 1; m <= month(2100, 12); m++) {
                swung &= CausesOfDeath.baseFactor(AgeBand.BABY, m, rows) == 1.0 && CausesOfDeath.baseFactor(AgeBand.CHILD, m, rows) == 1.0;
                if (m >= month(2024, 1)) for (AgeBand b : BANDS) late &= CausesOfDeath.baseFactor(b, m, rows) == 1.0;
            }
        }
        assertTrue("babies' and children's base factor is exactly 1 in every month 1900-2100, every reading: their today's level moves on what they keep (MED3), not on the base", swung);
        assertTrue("every band's is exactly 1 from January 2024 on: a default city from 2025 dies as before MED2, to the bit", late);
        // MED3: today's level of the swung bands, and the factor they keep
        boolean childLevel = true, babyLevel = true, keptBefore2006 = true, childKept = true;
        boolean moves = true, movesFirst = true;
        for (MedicalRows rows : readings()) {
            boolean foundNothing = true;   // no step's row found ahead of the world
            if (rows != null) for (var s : CausesOfDeath.STEPS) foundNothing &= rows.monthsAhead(s.code()) == 0;
            for (int m = 1; m <= month(2100, 12); m++) {
                childLevel &= CausesOfDeath.todayLevel(AgeBand.CHILD, m, rows) == 1.0;
                if (m >= month(2006, 1)) babyLevel &= CausesOfDeath.todayLevel(AgeBand.BABY, m, rows) == 1.0;
                for (AgeBand b : BANDS) {
                    for (double k : new double[]{.4, 1, 4}) {
                        boolean same = CausesOfDeath.keptFactor(b, k, m, rows) == CausesOfDeath.keptFactor(b, k);
                        if (m >= month(2006, 1)) keptBefore2006 &= same;
                        if (b == AgeBand.CHILD) childKept &= same;
                    }
                }
            }
            if (foundNothing) {
                moves &= CausesOfDeath.todayLevel(AgeBand.BABY, month(1950, 1), rows) > 1;
                movesFirst &= CausesOfDeath.todayLevel(AgeBand.BABY, month(2001, 1), rows) > 1;
            }
        }
        assertTrue("children's todayLevel() is exactly 1 in every month 1900-2100, every reading: no history, no step of theirs acts on a named share", childLevel);
        assertTrue("babies' is exactly 1 from January 2006 on, every reading: the vaccine's history is 1 and any row found ahead is done", babyLevel);
        assertTrue("...and above 1 in January 1950, in a reading that found nothing: the babies' pneumonia before the vaccine (PNEUMONIA_BABY_H)", moves);
        assertTrue("...and in January 2001", movesFirst);
        assertTrue("keptFactor(band, f, month, rows) is keptFactor(band, f) to the bit, every band at f of .4, 1 and 4, from January 2006 on, every reading", keptBefore2006);
        assertTrue("...and for the children in every month 1900-2100: a default city from 2025 dies as before MED2, kept factor too", childKept);
        double[] f = swungAt(1);
        double[][] named = CausesOfDeath.namedShares(month(1950, 1), f, null);
        double t = CausesOfDeath.baseFactor(AgeBand.ELDER, month(1950, 1), null);
        check("pneumonia's and TB's levels of today are names, at H = 1: the elders' pneumonia share in 1950 is today's over the base's factor",
                named[Cause.PNEUMONIA.ordinal()][AgeBand.ELDER.ordinal()], CausesOfDeath.todayShare(Cause.PNEUMONIA, AgeBand.ELDER) / t, 1e-15);
        assertTrue("fixture: the elders' base is above today's in 1950, heart disease's decade (new mortality, health.md 3.2)", t > 1);
    }

    static void todaysCausesSaved() {
        System.out.println("\n--- the save holds the named dead ---");
        CausesOfDeath book = new CausesOfDeath();
        double[] base = {3, 2, 1, 40, 25, 30};
        double[][] rates = city(book, month(1921, 3));
        book.book(month(1921, 3), rates, new double[]{1, 1, 1, 1, 1, 1}, base, swungAt(1), null);
        double[] state = book.getState();
        CausesOfDeath back = new CausesOfDeath();
        assertTrue("a state with today's causes is taken", back.restore(state));
        boolean same = Arrays.equals(state, back.getState()) && back.getLastRest() == book.getLastRest()
                && back.getLastExcessDeaths() == book.getLastExcessDeaths();
        for (Cause c : CAUSES) for (AgeBand b : BANDS) same &= back.getLastNamed(c, b) == book.getLastNamed(c, b);
        for (AgeBand b : BANDS) same &= back.getLastRest(b) == book.getLastRest(b) && back.getLastBase(b) == book.getLastBase(b);
        assertTrue("...and gives back the named dead, the rest, the base and the excess, to the bit", same);
        assertTrue("fixture: the book holds named dead of heart disease and an excess of TB", book.getLastNamed(Cause.HEART, AgeBand.ELDER) > 0
                && book.getLastExcessDeaths(Cause.TB) > 0);
        // a save from before MED2: the seven causes of 1900's last month, totals and ring (cause by cause), and the TB sick
        int seven = 7;   // R0b's seven: OF_1900 holds polio too since MED4
        double[] old = new double[seven + seven + seven * 12 + 1];
        int at = 0;
        for (int c = 0; c < seven; c++) old[at++] = book.getLastDeaths(CAUSES[c]);
        for (int c = 0; c < seven; c++) old[at++] = 10 + c;
        for (int c = 0; c < seven; c++) for (int k = 0; k < 12; k++) old[at++] = k == 0 ? book.getLastDeaths(CAUSES[c]) : .5;
        old[at] = 4.25;
        assertTrue("fixture: the old layout is " + CausesOfDeath.BEFORE_MED2 + " numbers", old.length == CausesOfDeath.BEFORE_MED2 && old.length != state.length);
        assertTrue("a save from before MED2 (seven causes, " + old.length + " numbers) is taken", back.restore(old));
        boolean kept = back.getTbSick() == 4.25;
        for (int c = 0; c < seven; c++) {
            Cause cause = CAUSES[c];
            kept &= back.getLastDeaths(cause) == old[c] && back.getTotalDeaths(cause) == 10 + c
                    && back.getLastExcessDeaths(cause) == old[c] && Math.abs(back.getYearDeaths(cause) - (old[c] + 11 * .5)) < 1e-12;
        }
        boolean blank = back.getLastRest() == 0;
        for (Cause c : CausesOfDeath.TODAYS) blank &= back.getTotalDeaths(c) == 0 && back.getYearDeaths(c) == 0 && back.getLastDeaths(c) == 0;
        blank &= back.getTotalDeaths(Cause.POLIO) == 0 && back.getYearDeaths(Cause.POLIO) == 0;
        for (AgeBand b : BANDS) for (Cause c : CAUSES) blank &= back.getLastNamed(c, b) == 0;
        assertTrue("...with its seven causes' dead, totals, year and TB sick as they were, and all its dead the fourth risk's excess", kept);
        assertTrue("...and today's causes and polio nobody dead, the base not yet named", blank);
        back.book(month(1921, 4), rates, new double[]{1, 1, 1, 1, 1, 1}, base, swungAt(1), null);
        assertTrue("...then the next month names the base on the constant shares",
                back.getTotalDeaths(Cause.HEART) == back.getLastDeaths(Cause.HEART) && back.getLastNamed(Cause.HEART, AgeBand.ELDER) > 0
                        && back.getTotalDeaths(Cause.TYPHOID) >= 10);

        // a save from MED2 to MED3 (MED4): getState()'s layout for the twelve causes before polio, cut from this book's own state
        int twelve = CausesOfDeath.CAUSES_BEFORE_MED4, n = CAUSES.length, nb = BANDS.length;
        assertTrue("fixture: the book holds polio dead, so a save that drops them is seen", book.getLastDeaths(Cause.POLIO) > 0
                && book.getTotalDeaths(Cause.POLIO) > 0 && twelve == Cause.POLIO.ordinal() && twelve == n - 1);
        double[] med3 = withoutTheLastCause(state, n, nb);
        assertTrue("fixture: the MED2-to-MED3 layout is " + CausesOfDeath.BEFORE_MED4 + " numbers", med3.length == CausesOfDeath.BEFORE_MED4
                && med3.length != state.length && med3.length != CausesOfDeath.BEFORE_MED2);
        CausesOfDeath fromMed3 = new CausesOfDeath();
        assertTrue("a save from MED2 to MED3 (twelve causes, " + med3.length + " numbers) is taken", fromMed3.restore(med3));
        boolean whole = fromMed3.getTbSick() == book.getTbSick() && fromMed3.getLastRest() == book.getLastRest();
        for (int c = 0; c < twelve; c++) {
            Cause cause = CAUSES[c];
            whole &= fromMed3.getLastDeaths(cause) == book.getLastDeaths(cause) && fromMed3.getTotalDeaths(cause) == book.getTotalDeaths(cause)
                    && fromMed3.getYearDeaths(cause) == book.getYearDeaths(cause) && fromMed3.getLastExcessDeaths(cause) == book.getLastExcessDeaths(cause);
            for (AgeBand b : BANDS) whole &= fromMed3.getLastNamed(cause, b) == book.getLastNamed(cause, b);
        }
        for (AgeBand b : BANDS) whole &= fromMed3.getLastRest(b) == book.getLastRest(b) && fromMed3.getLastBase(b) == book.getLastBase(b);
        assertTrue("...with its twelve causes' dead, totals, year, excess, named dead, rest, base and TB sick to the bit", whole);
        assertTrue("...and polio nobody dead", fromMed3.getLastDeaths(Cause.POLIO) == 0 && fromMed3.getTotalDeaths(Cause.POLIO) == 0
                && fromMed3.getYearDeaths(Cause.POLIO) == 0 && fromMed3.getLastExcessDeaths(Cause.POLIO) == 0);
        fromMed3.book(month(1921, 4), rates, new double[]{1, 1, 1, 1, 1, 1}, base, swungAt(1), null);
        assertTrue("...then the next month books polio's dead", fromMed3.getTotalDeaths(Cause.POLIO) == fromMed3.getLastDeaths(Cause.POLIO)
                && fromMed3.getLastDeaths(Cause.POLIO) > 0);
    }

    /* ===================================================================
       16. POLIO (MED4): Canada's own years, July to November, its move up in age, and M3
       =================================================================== */

    /** The source's 1953, per 100,000: 481 dead [PO-3] over the people PHAC's 5,384 cases at 36.33 per 100,000 are of [PO-1]. */
    static final double POLIO_1953 = 481 * 36.33 / 5_384;

    /** The source's season, Jan to Dec: the share of the cases in each month, 1942-51, East North Central [PO-32, Table 9]. */
    static final double[] POLIO_BY_MONTH = {.6, .4, .3, .3, .4, 1.2, 7.6, 29.1, 30.7, 18.6, 7.8, 3.0};

    /** Each cause's dead in a calendar year, per 100,000 people, in the 1900 city with the rows given. */
    static double[] yearWith(CausesOfDeath m, int year, MedicalRows rows) {
        double[] out = new double[CAUSES.length];
        for (int k = 1; k <= 12; k++) {
            double[] d = dead(MedicineCheck.cityWith(m, month(year, k), rows));
            for (int c = 0; c < out.length; c++) out[c] += d[c] * 100_000 / CITY;
        }
        return out;
    }

    static void polio(CausesOfDeath model) {
        System.out.println("\n--- polio (MED4): Canada's own years, July to November, its move up in age, and M3 takes 1953 away ---");
        Cause po = Cause.POLIO;
        int pi = po.ordinal();
        double top = Healthcare.CHILDCARE_SWING;

        /* a. 1953's deaths per 100,000 in a default city (no row found ahead: ahead() is 1), against the source */
        check("polio's 1953 is the source's: 481 dead [PO-3] over the people of PHAC's 5,384 cases at 36.33 per 100,000 [PO-1]",
                CausesOfDeath.polioPer100k(1953), POLIO_1953, 1e-12);
        double[] in1953 = year(model, 1953);
        double[] p53 = CausesOfDeath.polioShares(1953);
        double expected = 0;
        for (AgeBand b : BANDS) {
            double r = CausesOfDeath.rate1900(po, b);
            // the swing's cap (MAX_SPLIT) scales a swung band's shares down together: what is left of 1900's rate there
            double capped = CausesOfDeath.isSwung(b) && r > 0 ? CausesOfDeath.share(po, b) * b.getAnnualMortality() * (top - 1) / r : 1;
            expected += POLIO_1953 * p53[b.ordinal()] * capped;
        }
        System.out.printf("   1953: %.4f dead of polio per 100,000 in the 1900 city against the source's %.4f (%.2f%% of it; the children's cap takes the rest)%n",
                in1953[pi], POLIO_1953, 100 * in1953[pi] / POLIO_1953);
        checkRel("a default city's 1953 (Canada's 1901 pyramid, no childcare) dies of polio at the source's rate, each band at 1953's share, the children's cap aside",
                in1953[pi], expected, 1e-9);
        assertTrue("...and the cap takes no more than the children's own share of the source",
                in1953[pi] <= POLIO_1953 * (1 + 1e-12) && in1953[pi] >= POLIO_1953 * (1 - p53[CHILD]));
        check("before Canada's own years polio kills at POLIO_1900, the ordinary 0.5 (1926)", CausesOfDeath.polioPer100k(1926), CausesOfDeath.POLIO_1900, 0);
        // REV-MED4: PHAC's file counts every notified case to 1948 and the paralytic from 1949, so a year with no deaths
        // found takes the Year Book's 1953 pair of the same kind [PO-3]: 481 of 8,736 cases in all, or of 4,963 paralytic
        check("in 1937, with no deaths found, PHAC's 35.41 notified cases per 100,000 times the Year Book's 481 dead of 8,736 in all",
                CausesOfDeath.polioPer100k(1937), 35.41 * 481 / 8_736.0, 1e-12);
        check("in 1948, the last year PHAC counts every case, its 9.13 per 100,000 times 481 of 8,736", CausesOfDeath.polioPer100k(1948), 9.13 * 481 / 8_736.0, 1e-12);
        check("in 1949, the first it counts the paralytic only, its 18.31 per 100,000 times 481 of 4,963 paralytic",
                CausesOfDeath.polioPer100k(1949), 18.31 * 481 / 4_963.0, 1e-12);
        check("in 1955, with no deaths found, PHAC's 3.73 paralytic per 100,000 times 481 of 4,963", CausesOfDeath.polioPer100k(1955), 3.73 * 481 / 4_963.0, 1e-12);
        check("in 1959 the Year Book's 182 dead over the people of PHAC's 1,887 cases at 10.79", CausesOfDeath.polioPer100k(1959), 182 * 10.79 / 1_887, 1e-12);
        check("in 1965, the last of its years, PHAC's 0.02 paralytic per 100,000 times 481 of 4,963", CausesOfDeath.polioPer100k(1965), .02 * 481 / 4_963.0, 1e-12);
        System.out.printf("   1937: %.3f dead of polio per 100,000 against 1953's %.3f (Ontario's own 1937: 119 dead [PO-2] of about 3.7 million, about 3.2)%n",
                CausesOfDeath.polioPer100k(1937), CausesOfDeath.polioPer100k(1953));
        assertTrue("Canada's 1937 epidemic kills fewer per 100,000 than its 1953, the worst year: an all-case count takes the all-case pair",
                CausesOfDeath.polioPer100k(1937) < CausesOfDeath.polioPer100k(1953));
        assertTrue("Canada's own years run 1927 to 1965", CausesOfDeath.POLIO_FIRST_YEAR == 1927 && CausesOfDeath.polioLastYear() == 1965);
        boolean noneAfter = CausesOfDeath.polioPer100k(1966) == 0;
        for (int m = month(1966, 1); m <= month(2100, 12); m++) noneAfter &= CausesOfDeath.history(po, m) == 0;
        assertTrue("none die of polio from 1966 to 2100", noneAfter);
        assertTrue("the epidemics come in every city's 1937 and 1953: each above the years either side",
                CausesOfDeath.polioPer100k(1937) > 2 * Math.max(CausesOfDeath.polioPer100k(1936), CausesOfDeath.polioPer100k(1938))
                        && CausesOfDeath.polioPer100k(1953) > Math.max(CausesOfDeath.polioPer100k(1952), CausesOfDeath.polioPer100k(1954)));
        boolean flat = true;
        for (int k = 2; k <= 12; k++) flat &= CausesOfDeath.history(po, month(1953, k)) == CausesOfDeath.history(po, month(1953, 1));
        assertTrue("...a figure a year: every month of 1953 has 1953's history, so its season, not a ramp, shapes the months", flat);

        /* b. the season's months */
        double[] monthly = new double[12];
        double all = 0, summer = 0;
        for (int k = 1; k <= 12; k++) {
            monthly[k - 1] = dead(city(model, month(1953, k)))[pi];
            all += monthly[k - 1];
            if (k >= 7 && k <= 11) summer += monthly[k - 1];
        }
        double sourceSummer = 0;
        for (int k = 7; k <= 11; k++) sourceSummer += POLIO_BY_MONTH[k - 1] / 100;
        check("1953's polio dead from July to November are the source's share in those months, East North Central's 93.8% [PO-32]",
                summer / all, sourceSummer, 1e-9);
        double leastSummer = Double.MAX_VALUE, mostElse = 0;
        for (int k = 1; k <= 12; k++) {
            if (k >= 7 && k <= 11) leastSummer = Math.min(leastSummer, monthly[k - 1]);
            else mostElse = Math.max(mostElse, monthly[k - 1]);
        }
        assertTrue("every month of July to November has more polio dead than any other month", leastSummer > mostElse && mostElse > 0);
        check("each of July to November is POLIO_SUMMER over POLIO_REST times a month outside them (August against February)",
                monthly[7] / monthly[1], CausesOfDeath.POLIO_SUMMER / CausesOfDeath.POLIO_REST, 1e-9);

        /* c. its move up in age: 1926's pattern to 1953's */
        double[] p26 = CausesOfDeath.polioShares(1926);
        check("1926's pattern sums to 1", sum(p26), 1, 1e-12);
        check("1953's pattern sums to 1", sum(p53), 1, 1e-12);
        assertTrue("1926's is DEATH_SHARE's polio row, held back to 1900", Arrays.equals(p26, CausesOfDeath.DEATH_SHARE[pi])
                && Arrays.equals(p26, CausesOfDeath.polioShares(1900)));
        int senior = AgeBand.SENIOR.ordinal(), elder = AgeBand.ELDER.ordinal();
        assertTrue("1926: 70% under fifteen [PO-3]: babies and children (to 13) at most that, with the teens (to 18) at least",
                p26[BABY] + p26[CHILD] <= .70 && p26[BABY] + p26[CHILD] + p26[TEEN] >= .70);
        assertTrue("1953: 30% under fifteen [PO-3]: babies and children at most that, with the teens at least",
                p53[BABY] + p53[CHILD] <= .30 && p53[BABY] + p53[CHILD] + p53[TEEN] >= .30);
        assertTrue("1953: 60.9% over twenty [PO-3]: the adults (from 18) at least that, and at most that and the fifteen to nineteens",
                p53[ADULT] >= .609 && p53[ADULT] <= 1 - .30 + 1e-12);
        assertTrue("no senior or elder dies of polio in either year (est.: none found by age past twenty, POLIO_OLDEST)",
                p26[senior] == 0 && p26[elder] == 0 && p53[senior] == 0 && p53[elder] == 0);
        check("linear between: 1940's adults are 14/27 of the way from 1926's to 1953's", CausesOfDeath.polioShares(1940)[ADULT],
                p26[ADULT] + 14 / 27.0 * (p53[ADULT] - p26[ADULT]), 1e-12);
        assertTrue("...and 1953's held after it (1960)", Arrays.equals(p53, CausesOfDeath.polioShares(1960)));
        double[][] august = city(model, month(1953, 8));
        double h = CausesOfDeath.history(po, month(1953, 8));
        for (int b : new int[]{TEEN, ADULT}) {
            checkRel("August 1953's " + BANDS[b].getLabel().toLowerCase() + " die of polio at 1900's rate times its history, its season and 1953's share over 1926's",
                    august[pi][b], CausesOfDeath.rate1900(po, BANDS[b]) * h * CausesOfDeath.POLIO_SUMMER / 12 * p53[b] / p26[b], 1e-9);
        }
        assertTrue("fixture: the adults' share rose from 1926 to 1953 and the babies' fell", p53[ADULT] > p26[ADULT] && p53[BABY] < p26[BABY]);
        assertTrue("the babies' and children's polio splits the swing's excess; the teens' and the adults' is added", CausesOfDeath.share(po, AgeBand.BABY) > 0
                && CausesOfDeath.share(po, AgeBand.CHILD) > 0 && CausesOfDeath.share(po, AgeBand.TEEN) == 0 && CausesOfDeath.share(po, AgeBand.ADULT) == 0);

        /* d. M3: a city that finds the polio vaccine in 1940 has no 1953 */
        int world = ResearchCatalog.get().worldMonth("M3"), find = month(1940, 1);
        MedicalRows in1940 = MedicalRows.of(MedicineCheck.finds(Map.of("M3", find)), true);
        assertTrue("fixture: the city found M3 in January 1940, " + (world - find) + " months before the world's April 1955",
                in1940.monthsAhead("M3") == world - find && world == month(1955, 4));
        check("M3's ramp starts at its row's month, April 1955, so a find ahead takes it from nought", CausesOfDeath.SALK_FROM,
                MedicineCheck.decimalYear(world), 1e-9);
        assertTrue("fixture: the find is more than the ramp ahead, so the city's ramp is done by 1953",
                world - find > CausesOfDeath.SALK_YEARS * 12 && find + CausesOfDeath.SALK_YEARS * 12 <= month(1953, 1));
        double[] with = yearWith(model, 1953, in1940);
        System.out.printf("   1953 with M3 found in 1940: %.5f dead of polio per 100,000, against the default city's %.4f%n", with[pi], in1953[pi]);
        checkRel("a city that found M3 in 1940 has no 1953: its polio dead are SALK_POLIO of a default city's", with[pi], in1953[pi] * CausesOfDeath.SALK_POLIO, 1e-9);
        assertTrue("...under 0.01 per 100,000, where the default city's are over 3", with[pi] < .01 && in1953[pi] > 3);
        boolean bands = true;
        double[][] foundAugust = MedicineCheck.cityWith(model, month(1953, 8), in1940);
        for (int b = 0; b < BANDS.length; b++) {
            if (august[pi][b] > 0) bands &= Math.abs(foundAugust[pi][b] / august[pi][b] - CausesOfDeath.SALK_POLIO) < 1e-12;
        }
        assertTrue("...in every band that dies of it", bands);
        boolean othersAlike = true;
        for (int c = 0; c < CAUSES.length; c++) if (c != pi) othersAlike &= with[c] == in1953[c];
        assertTrue("...and M3 moves no other cause's 1953", othersAlike);
        MedicalRows in1953Found = MedicalRows.of(MedicineCheck.finds(Map.of("M3", month(1953, 1))), true);
        double late = yearWith(model, 1953, in1953Found)[pi];
        assertTrue("a city that found M3 only in January 1953 still has most of 1953: an early find is what takes it away",
                late > .5 * in1953[pi] && late < in1953[pi]);
        MedicalRows today = MedicalRows.TODAY;
        assertTrue("a city founded today's way has the default city's 1953", yearWith(model, 1953, today)[pi] == in1953[pi]);
        check("the world's own ten years: polio in 1965 is under 1% of 1955's (Canada's own fall, against M3's x0.003)",
                CausesOfDeath.polioPer100k(1965) / CausesOfDeath.polioPer100k(1955), 0, .01);
    }

    /** getState()'s layout for n causes cut to the first n - 1: a save from before the last cause was added at the end. */
    static double[] withoutTheLastCause(double[] state, int n, int nb) {
        int m = n - 1;
        double[] out = new double[m + m + m * 12 + 1 + m + m * nb + nb + nb];
        int from = 0, to = 0;
        for (int block = 0; block < 2; block++, from += n, to += m) System.arraycopy(state, from, out, to, m);   // last month's dead, the totals
        System.arraycopy(state, from, out, to, m * 12);                                                         // the ring, cause by cause
        from += n * 12; to += m * 12;
        out[to++] = state[from++];                                                                              // the TB sick
        System.arraycopy(state, from, out, to, m);                                                              // last month's excess
        from += n; to += m;
        System.arraycopy(state, from, out, to, m * nb);                                                         // the named, cause by cause
        from += n * nb; to += m * nb;
        System.arraycopy(state, from, out, to, nb + nb);                                                        // the rest and the base
        return out;
    }

    /* ----------------- 15. against the life tables ----------------- */

    /**
     * How far each band's deaths may stand from the life table, [table year][band], as a share of the table's: the
     * tolerance MED2 states. Each is the widest error MED2 saw over its four probes of the elders' knots and a control
     * with today's causes' history off (the deaths before MED2), with room for the default city's drift (MED2 notes,
     * every figure). The default city's care sets most of it: its childcare swing and its sick for the young, its
     * senior care for the elders, and in 1981 a city whose care is thin in one run and not in the next (babies +232% to
     * +645%). MED2 moves the adults', seniors' and elders' base by its history factor; the young bands' it names, at 1.
     * On main's 0.9.267 the 1921 adults stand at +68%, past their 60%, by the default city's path and not MED2's
     * base: a known red under LTC1 (MED2's ship file, and its notes, section 2).
     */
    static final double[][] TOLERANCE = {
        //           babies children teens adults seniors elders
        /* 1921 */ {.5,    .5,      1.5,  .6,    .5,     .6},
        /* 1951 */ {1.5,   1.5,     1.5,  .4,    .5,     .25},
        /* 1981 */ {8,     5,       2.5,  .6,    .5,     1}
    };

    /**
     * How far over the 1951 table the elders may die (HF1): 40%, where TOLERANCE holds them within 25% under it, so a
     * fault that lowers their deaths still reads red there. HF1's default city stands at 6,500 people in 1951 against
     * main's 2,400, its senior care covering 8% of its 475 seniors (6% to 9% by month) against main's 24% to 41% of 174.
     * By Jerus's ELDER_SWING (1.8 unserved, 1 at half) that puts an elder's own rate at 1.62 to 1.68 times the
     * half-served base against main's 1.11 to 1.36, and the band at +28% over the table where main's stood at -9%: the
     * default city's care, the cause TOLERANCE's note names. The row prints the year's mean senior care beside it.
     */
    static final double ELDERS_1951_ABOVE = .4;

    static void againstTheLifeTables() {
        System.out.println("\n--- the default city's deaths by band against Statistics Canada's life tables, 1921, 1951, 1981 ---");
        Game g = LongPlaytest.probeCity(GameFiles.scratch("causesofdeathcheck-tables"), null);
        PopulationCohorts cohorts = g.getCohorts();
        CausesOfDeath book = g.getCausesOfDeath();
        int nb = BANDS.length, nt = TABLE_YEARS.length;
        double[][] dead = new double[nt][nb], based = new double[nt][nb], ill = new double[nt][nb], killed = new double[nt][nb],
                caused = new double[nt][nb], years = new double[nt][nb], factor = new double[nt][nb];
        double[] seniorCare = new double[nt];                       // HF1: the year's senior care, summed by month
        int[] careMonths = new int[nt];
        double[][] polioDead = new double[3][12];                   // MED4: the played city's polio, 1952-1954 by month
        double[] polioYears = new double[3];
        /* MED5: kidney failure's pool in the played city by decade from 1950 (the last 1980-81), and the months it broke a rule */
        int decades = 4, dialysis = ResearchCatalog.get().worldMonth(KidneyPool.ROW);
        double[] kidneyYears = new double[decades], kidneyDead = new double[decades], kidneyUnserved = new double[decades],
                kidneyPool = new double[decades], kidneyServed = new double[decades], kidneyCare = new double[decades];
        int[] kidneyMonths = new int[decades];
        String[] kidneyBroke = {null}, poolEarly = {null};
        String[] broke = {null};
        int[] checked = {0}, ran = {0};
        int last = month(1981, 12);
        double[] opening = new double[nb];
        long started = System.nanoTime();
        // the playtest's own months, every one observed: before it runs, the opening cohorts; after, the month's dead
        LongPlaytest.passiveObserver = (city, before) -> {
            if (before) {
                ran[0] = city.getMonth();
                for (AgeBand b : BANDS) opening[b.ordinal()] = city.getCohorts().get(b);
                return;
            }
            String why = unconserved(city);
            if (why != null && broke[0] == null) broke[0] = "month " + ran[0] + ": " + why;
            checked[0]++;
            int played = city.getMonth(), pk = CityCalendar.yearOf(played) - 1952;   // the month that ran: nextMonth() counts it before the engine
            if (pk >= 0 && pk < 3) {
                polioDead[pk][CityCalendar.monthOfYear(played) - 1] += book.getLastDeaths(Cause.POLIO);
                polioYears[pk] += sum(opening) / 12;
            }
            KidneyPool pool = city.getKidneyPool();
            double unserved = pool.getLastUnserved(), booked = book.getLastExcessDeaths(Cause.KIDNEY);
            if (Math.abs(booked - unserved) > 1e-9 * Math.max(1, unserved) && kidneyBroke[0] == null) {
                kidneyBroke[0] = "month " + played + ": booked " + booked + ", unserved " + unserved;
            }
            if (played <= dialysis && pool.getPool() != 0 && poolEarly[0] == null) poolEarly[0] = "month " + played + ": " + pool.getPool();
            int dk = (CityCalendar.yearOf(played) - 1950) / 10;
            if (CityCalendar.yearOf(played) >= 1950 && dk < decades && sum(opening) > 0) {
                kidneyYears[dk] += sum(opening) / 12;
                kidneyDead[dk] += book.getLastDeaths(Cause.KIDNEY);
                kidneyUnserved[dk] += unserved;
                kidneyPool[dk] += pool.getPool() / sum(opening) * 1e6;
                kidneyServed[dk] += pool.getLastServed();
                kidneyCare[dk] += city.getHealthcare().getCoverage(CareType.GENERAL);
                kidneyMonths[dk]++;
            }
            int k = Arrays.binarySearch(TABLE_YEARS, CityCalendar.yearOf(ran[0]));
            if (k < 0) return;
            seniorCare[k] += city.getHealthcare().getCoverage(CareType.SENIOR);
            careMonths[k]++;
            MedicalRows rows = city.medicalRows();
            for (AgeBand b : BANDS) {
                int i = b.ordinal();
                dead[k][i] += cohorts.getDying(b);
                based[k][i] += book.getLastBase(b);
                ill[k][i] += cohorts.getIllnessDeaths(b);
                killed[k][i] += cohorts.getKilled(b);
                caused[k][i] += cohorts.getCauseDeaths(b);
                years[k][i] += opening[i] / 12;
                factor[k][i] += CausesOfDeath.baseFactor(b, ran[0], rows) * opening[i] / 12;
            }
        };
        try {
            LongPlaytest.probePlay(g, last + 1);
        } finally {
            LongPlaytest.passiveObserver = null;
        }
        System.out.printf("   played %d months to %d in %.0f s%n", checked[0], CityCalendar.yearOf(g.getMonth()), (System.nanoTime() - started) / 1e9);
        assertTrue("fixture: the default city played through December 1981", g.getMonth() > last);
        assertTrue("in every month of the run the named and the rest are the base by band, to the person ("
                + checked[0] + " months)" + (broke[0] == null ? "" : ": " + broke[0]), broke[0] == null && checked[0] > 0);
        /* MED4: the played city's polio (its childcare takes the babies' and children's share down, so the shape, not the level) */
        double[] polioRate = new double[3];
        for (int y = 0; y < 3; y++) polioRate[y] = polioYears[y] > 0 ? sum(polioDead[y]) / polioYears[y] * 100_000 : 0;
        double polioSummer = 0;
        for (int m = 6; m <= 10; m++) polioSummer += polioDead[1][m];
        double polioSeason = sum(polioDead[1]) > 0 ? polioSummer / sum(polioDead[1]) : 0;
        System.out.printf("   polio in the played city, per 100,000: 1952 %.3f, 1953 %.3f, 1954 %.3f (the source's 1953 %.3f); 1953's July to November %.1f%%%n",
                polioRate[0], polioRate[1], polioRate[2], POLIO_1953, polioSeason * 100);
        assertTrue("the played city dies of polio in its 1953 epidemic, above its 1952 and its 1954", polioRate[1] > polioRate[0]
                && polioRate[1] > polioRate[2] && polioRate[2] > 0);
        check("...and its 1953 dead come from July to November at the season's share", polioSeason, CausesOfDeath.POLIO_SEASON_SHARE, .02);
        /* MED5: kidney failure in the played city by decade, against the record (check reality) */
        assertTrue("every month the causes' kidney-failure excess is the pool's unserved, to the person"
                + (kidneyBroke[0] == null ? "" : ": " + kidneyBroke[0]), kidneyBroke[0] == null);
        assertTrue("...and the pool holds nobody to M4's month, March 1960" + (poolEarly[0] == null ? "" : ": " + poolEarly[0]), poolEarly[0] == null);
        String[] decade = {"1950s", "1960s", "1970s", "1980-81"};
        System.out.println("   kidney failure in the played city: the pool a million, the share served (general care's coverage),"
                + " the dead of kidney failure per 100,000 a year (the pool's unserved)");
        for (int d = 0; d < decades; d++) {
            double py = kidneyYears[d], n = Math.max(1, kidneyMonths[d]);
            System.out.printf("     %-8s pool %6.0f   served %.2f (%.2f)   dead %5.2f (%5.2f)%n", decade[d], kidneyPool[d] / n,
                    kidneyServed[d] / n, kidneyCare[d] / n, py > 0 ? kidneyDead[d] / py * 1e5 : Double.NaN, py > 0 ? kidneyUnserved[d] / py * 1e5 : Double.NaN);
        }
        System.out.println("     the record: the US's dialysis 210 a million (1980), 354 (1985); Canada's renal replacement 229 (1981);"
                + " the US's nephritis and nephrosis dead 18.7 per 100,000 (1950), 7.6 (1960), 4.4 (1970)");
        assertTrue("by the 1980s the played city's dialysis serves, and its pool holds people", kidneyServed[3] > 0 && kidneyPool[3] > 0);
        for (int k = 0; k < nt; k++) {
            System.out.printf("   %d, per 1,000 a year:  the city (base + illness + violence + 1900's causes) against the table; senior care %.0f%% of seniors%n",
                    TABLE_YEARS[k], careMonths[k] > 0 ? seniorCare[k] / careMonths[k] * 100 : Double.NaN);
            for (AgeBand b : BANDS) {
                int i = b.ordinal();
                double py = years[k][i];
                assertTrue("fixture: " + TABLE_YEARS[k] + "'s city has " + b.getLabel().toLowerCase() + " to die", py > 1);
                if (!(py > 0)) continue;
                double rate = dead[k][i] / py, table = lifeTableRate(k, b), error = rate / table - 1;
                double t = factor[k][i] / py, other = (dead[k][i] - based[k][i]) / py;
                double needed = based[k][i] > 0 ? t * (table - other) / (based[k][i] / py) : 0;
                System.out.printf("     %-8s %8.3f = %7.3f + %6.3f + %6.3f + %6.3f   table %8.3f   %+6.1f%%   base factor %.3f (%.3f puts it on the table)%n",
                        b.getLabel().toLowerCase(), rate * 1000, based[k][i] / py * 1000, ill[k][i] / py * 1000, killed[k][i] / py * 1000,
                        caused[k][i] / py * 1000, table * 1000, error * 100, t, needed);
                double below = TOLERANCE[k][i], above = TABLE_YEARS[k] == 1951 && b == AgeBand.ELDER ? ELDERS_1951_ABOVE : below;
                String band = below == above ? Math.round(below * 100) + "%"
                        : Math.round(below * 100) + "% under and " + Math.round(above * 100) + "% over";
                assertTrue(TABLE_YEARS[k] + ": " + b.getLabel().toLowerCase() + " die within " + band
                        + " of the life table's " + String.format("%.2f", table * 1000) + " per 1,000 (" + String.format("%+.1f%%", error * 100) + ")",
                        error >= -below && error <= above);
            }
        }
    }

    /* ===================================================================
       9. A REAL CITY'S MONTH BOOKS THE CAUSES
       =================================================================== */

    static void realCityBooksTheCauses(Game g) {
        System.out.println("\n--- a real city's month books the causes ---");
        // A city founded today holds nobody until its first month's migration: the first month's dying is struck on an empty pyramid.
        CausesOfDeath book = g.getCausesOfDeath();
        PopulationCohorts cohorts = g.getCohorts();
        int months = 24, played = 0;
        boolean cohortsAgree = true, sumsAdd = true, causeMonths = true;
        double adultDeaths = 0, adultMonths = 0, adultCauses = 0, adultIllness = 0, adultKilled = 0;
        double[] dead = new double[CAUSES.length];
        for (int i = 0; i < months; i++) {
            double adultsOpening = cohorts.get(AgeBand.ADULT);
            int[] ran = new int[1];
            quietly(() -> ran[0] = g.simulateMonths(1));
            played += ran[0];
            double causeDead = cohorts.getLastCauseDeaths();
            // MED2: the book now holds the base's named dead too; the cohorts' fourth risk is its excess part.
            double booked = book.getLastExcessDeaths();
            cohortsAgree &= Math.abs(causeDead - booked) <= 1e-9 * Math.max(1, Math.max(causeDead, booked));
            double parts = cohorts.getLastDeathsOfAge() + g.getSickness().getLastDeaths() + cohorts.getLastKilled()
                    + cohorts.getLastAgedOut() + causeDead;
            sumsAdd &= Math.abs(parts - cohorts.getLastDeaths()) <= 1e-9 * Math.max(1, cohorts.getLastDeaths());
            if (i == 0) assertTrue("fixture: the first month brought people to the city", cohorts.total() > 0);
            else causeMonths &= causeDead > 0;
            for (Cause c : CAUSES) dead[c.ordinal()] += book.getLastDeaths(c);
            adultDeaths += cohorts.getDeaths(AgeBand.ADULT);
            adultCauses += cohorts.getCauseDeaths(AgeBand.ADULT);
            adultIllness += cohorts.getIllnessDeaths(AgeBand.ADULT);
            adultKilled += cohorts.getKilled(AgeBand.ADULT);
            adultMonths += adultsOpening;
        }
        check("the city played all " + months + " months", played, months, 0);
        assertTrue("every month the cohorts' cause dead are the causes' booked excess", cohortsAgree);
        assertTrue("...and the month's dead add up: of age, illness, killed, aged out and the causes", sumsAdd);
        assertTrue("...and, once there were people, somebody died of the causes in every month", causeMonths);
        for (Cause c : new Cause[]{Cause.TB, Cause.PNEUMONIA, Cause.TYPHOID}) {
            assertTrue("over the " + months + " months " + c.label() + " booked its dead", dead[c.ordinal()] > 0);
            assertTrue("...and the book's total for it is the months' sum", Math.abs(book.getTotalDeaths(c) - dead[c.ordinal()])
                    <= 1e-9 * Math.max(1, dead[c.ordinal()]));
        }
        double adultsAYear = adultMonths > 0 ? adultDeaths / adultMonths * 12 : 0;
        assertTrue("adults die at more than AgeBand's " + String.format("%.2f", AgeBand.ADULT.getAnnualMortality() * 1000)
                + " per 1,000 a year", adultsAYear > AgeBand.ADULT.getAnnualMortality());
        System.out.printf("   the adults of this 1900 city died at %.2f per 1,000 a year, against AgeBand's %.2f"
                        + " (the causes' %.2f, illness's %.2f, the killed %.2f)%n",
                adultsAYear * 1000, AgeBand.ADULT.getAnnualMortality() * 1000,
                adultCauses / adultMonths * 12000, adultIllness / adultMonths * 12000, adultKilled / adultMonths * 12000);
        StringBuilder line = new StringBuilder();
        for (Cause c : CAUSES) {
            line.append(line.length() == 0 ? "" : ", ").append(c.label()).append(String.format(" %.1f", dead[c.ordinal()]));
        }
        System.out.println("   the causes' dead over the " + months + " months: " + line);
    }

    /* ===================================================================
       10. THE 1918 INFLUENZA IN A REAL CITY
       =================================================================== */

    static void theInfluenzaInARealCity(Game g) {
        System.out.println("\n--- the 1918 influenza in a real city ---");
        CausesOfDeath book = g.getCausesOfDeath();
        Health health = g.getHealth();
        int first = CausesOfDeath.INFLUENZA_FIRST;
        int december = first + 2;
        long started = System.nanoTime();
        boolean calm = true, healthCalm = true, noticeCalm = true, played = true;
        double[] inFlu = new double[3];
        double sickRate = 0, fluRate = 0, parts = 0;
        Notice october = null, november = null;
        String novemberBody = "";
        while (g.getMonth() < december) {
            int[] ran = new int[1];
            quietly(() -> ran[0] = g.simulateMonths(1));
            played &= ran[0] == 1;
            int m = g.getMonth();
            double flu = book.getLastDeaths(Cause.INFLUENZA);
            /* the city a part (b) loads, held, before the influenza has struck: September 1918 */
            if (m == first - 1) quietly(() -> g.saveGame(2, "before the influenza"));
            if (m < first) {
                calm &= flu == 0;
                healthCalm &= health.getInfluenzaRate() == 0;
                noticeCalm &= g.getInbox().live("influenza") == null;
            } else {
                inFlu[m - first] = flu;
                if (m == first) {
                    fluRate = health.getInfluenzaRate();
                    sickRate = health.getSickRate();
                    parts = health.getBaselineRate() + health.getOutbreakSeverity() + health.getUnburiedRate()
                            + health.getHungerRate() + health.getUnhousedRate() + health.getInjuryRate() + fluRate;
                    october = g.getInbox().live("influenza");
                }
                if (m == first + 1) {
                    november = g.getInbox().live("influenza");
                    novemberBody = november == null ? "" : String.join(" ", november.getBody());
                }
            }
        }
        double seconds = (System.nanoTime() - started) / 1e9;
        check("the city played on to December 1918, game month " + december, g.getMonth(), december, 0);
        assertTrue("every month ran (nothing stopped the skip)", played);
        assertTrue("the influenza booked nobody before October 1918", calm);
        assertTrue("...Health had none of its sick before October 1918", healthCalm);
        assertTrue("...and the inbox had no influenza notice before it", noticeCalm);
        assertTrue("it booked somebody in October 1918", inFlu[0] > 0);
        assertTrue("...in November", inFlu[1] > 0);
        assertTrue("...and in December", inFlu[2] > 0);
        check("Health's influenza sick in October 1918 are the model's for that month", fluRate,
                CausesOfDeath.influenzaSick(first), 1e-15);
        assertTrue("...which is a quarter of the people times its first wave's share, not nothing", fluRate > 0);
        check("...and they are in the sick rate: its parts, capped, make it", sickRate,
                Math.min(Health.MAX_SICK_RATE, parts), 1e-12);
        check("Health's influenza sick in December 1918 are the model's", health.getInfluenzaRate(),
                CausesOfDeath.influenzaSick(december), 1e-15);
        assertTrue("the inbox holds a live influenza notice in October 1918", october != null);
        assertTrue("...and in November 1918, titled for it", november != null && "Influenza is in the city".equals(november.getTitle()));
        assertTrue("...which names the dead and the sick", novemberBody.contains("The 1918 influenza killed")
                && novemberBody.contains("in the last twelve months") && novemberBody.contains("off sick with it"));

        /* ...and a save at that month carries it: the 1900 fixtures of SaveFileCheck hold none of its dead or sick to round-trip */
        Game back = new Game(g.getGameFiles());
        quietly(() -> {
            g.saveGame(1, "influenza");
            back.loadGameSave(1);
        });
        assertTrue("fixture: the influenza has dead on the books in December 1918", book.getLastDeaths(Cause.INFLUENZA) > 0
                && book.getYearDeaths(Cause.INFLUENZA) > book.getLastDeaths(Cause.INFLUENZA));
        boolean kept = true;
        for (Cause c : CAUSES) {
            kept &= back.getCausesOfDeath().getLastDeaths(c) == book.getLastDeaths(c)
                    && back.getCausesOfDeath().getYearDeaths(c) == book.getYearDeaths(c)
                    && back.getCausesOfDeath().getTotalDeaths(c) == book.getTotalDeaths(c);
        }
        assertTrue("a reloaded city keeps every cause's last month, year and total", kept);
        check("...the cohorts' dead of the causes", back.getCohorts().getLastCauseDeaths(), g.getCohorts().getLastCauseDeaths(), 0);
        check("...and Health's influenza sick", back.getHealth().getInfluenzaRate(), health.getInfluenzaRate(), 0);

        System.out.printf("   the influenza killed %.1f, %.1f and %.1f in its first three months; %.1f%% of the workforce off sick in October%n",
                inFlu[0], inFlu[1], inFlu[2], fluRate * 100);
        System.out.println("   the notice of November 1918: " + novemberBody);
        System.out.printf("   playing from 1900 to December 1918 (%d months) took %.1f seconds%n", g.getMonth(), seconds);

        reloadedMidInfluenzaAndPlayedOn();
        theHoldKeptAcrossALoad(g, fluRate);
        theInfluenzaCountedOnce(g);
    }

    /**
     * The first field in which two cities differ, with both values, or null when they are the same to the bit: the fingerprint
     * DeterminismCheck takes, every pool the money audit reads, the cohorts' people in each band and their dead of the causes,
     * each cause's dead last month and the causes' whole state, Health's sick and the influenza's share of them, and Sickness's rings.
     */
    static String firstDifference(Game a, Game b) {
        Map<String, String> fa = DeterminismCheck.fingerprint(a), fb = DeterminismCheck.fingerprint(b);
        if (!fa.equals(fb)) {
            for (Map.Entry<String, String> e : fa.entrySet()) {
                String other = fb.get(e.getKey());
                if (!e.getValue().equals(other)) return "the fingerprint's " + e.getKey() + ": " + e.getValue() + " against " + other;
            }
            return "the fingerprint's keys: " + fa.keySet() + " against " + fb.keySet();
        }
        double[] pa = MoneyAudit.pools(a), pb = MoneyAudit.pools(b);
        StringBuilder pools = new StringBuilder();
        for (int p = 0; p < pa.length; p++) {
            if (Double.compare(pa[p], pb[p]) != 0) {
                pools.append(pools.length() == 0 ? "" : "; ").append(MoneyAudit.POOL_NAMES[p]).append(": ").append(pa[p]).append(" against ").append(pb[p]);
            }
        }
        if (pools.length() > 0) return "the money audit's pools, " + pools;
        for (AgeBand band : BANDS) {
            double x = a.getCohorts().get(band), y = b.getCohorts().get(band);
            if (Double.compare(x, y) != 0) return "the cohorts' " + band + ": " + x + " against " + y;
        }
        double ca = a.getCohorts().getLastCauseDeaths(), cb = b.getCohorts().getLastCauseDeaths();
        if (Double.compare(ca, cb) != 0) return "the cohorts' dead of the causes: " + ca + " against " + cb;
        for (Cause c : CAUSES) {
            double x = a.getCausesOfDeath().getLastDeaths(c), y = b.getCausesOfDeath().getLastDeaths(c);
            if (Double.compare(x, y) != 0) return "last month's dead of " + c.label() + ": " + x + " against " + y;
        }
        double[] da = a.getCausesOfDeath().getState(), db = b.getCausesOfDeath().getState();
        if (!Arrays.equals(da, db)) return "the causes' own state (their twelve months, their totals and the TB sick)";
        double sa = a.getHealth().getSickRate(), sb = b.getHealth().getSickRate();
        if (Double.compare(sa, sb) != 0) return "Health's sick rate: " + sa + " against " + sb;
        double ia = a.getHealth().getInfluenzaRate(), ib = b.getHealth().getInfluenzaRate();
        if (Double.compare(ia, ib) != 0) return "Health's influenza rate: " + ia + " against " + ib;
        if (!Arrays.equals(a.getSickness().getAcuteShares(), b.getSickness().getAcuteShares())) return "Sickness's acute shares";
        double[] ra = a.getSickness().getState(), rb = b.getSickness().getState();
        if (!Arrays.equals(ra, rb)) {
            for (int i = 0; i < Math.min(ra.length, rb.length); i++) {
                if (Double.compare(ra[i], rb[i]) != 0) return "Sickness's state, slot " + i + ": " + ra[i] + " against " + rb[i];
            }
            return "Sickness's state, length: " + ra.length + " against " + rb.length;
        }
        return null;
    }

    /** (a) Keep the original complete bulk stock, and the playtest founding, beside their reloads (SR1). */
    static void reloadedMidInfluenzaAndPlayedOn() {
        stockedReloadsPlayedOn();
        reloadedMidInfluenzaAndPlayedOn(founded(), "the bulk-stocked city");
        Game city = new Game(GameFiles.scratch("causesofdeathcheck-reload"), LongPlaytest.founding());
        quietly(city::run);
        reloadedMidInfluenzaAndPlayedOn(city, "the playtest's city");
    }

    /** R0g's earliest three failing saves, played on without changing founded()'s premise. */
    static void stockedReloadsPlayedOn() {
        System.out.println("\n--- complete bulk stock: early reloads played on (SR1) ---");
        Game city = founded();
        for (int savedMonth : new int[]{3, 12, 60}) {
            boolean played = true;
            while (city.getMonth() < savedMonth) {
                int[] ran = new int[1];
                quietly(() -> ran[0] = city.simulateMonths(1));
                if (ran[0] != 1) { played = false; break; }
            }
            assertTrue("fixture: month " + savedMonth + " still carries complete bulk stacks outside the live land allocation",
                    city.getBuildingManager().getTotalLandFootprint() > city.getLandManager().getAllocatedSqFt());
            Game back = new Game(city.getGameFiles());
            quietly(() -> { city.saveGame(1, "bulk stock"); back.loadGameSave(1); });
            assertTrue("fixture: the bulk-stocked city and its reload reached month " + savedMonth,
                    played && city.getMonth() == savedMonth && back.getMonth() == savedMonth);
            check("month " + savedMonth + " keeps the live land allocation instead of replacing it with the stacks' footprint",
                    back.getLandManager().getAllocatedSqFt(), city.getLandManager().getAllocatedSqFt(), 0);
            String loadedDifference = firstDifference(city, back);
            assertTrue("month " + savedMonth + " keeps the bulk-stocked city to the bit immediately on load",
                    loadedDifference == null);
            if (loadedDifference != null) System.out.println("     first difference: " + loadedDifference);
            int[] ran = new int[2];
            quietly(() -> { ran[0] = city.simulateMonths(1); ran[1] = back.simulateMonths(1); });
            assertTrue("fixture: both bulk-stocked twins played the month after " + savedMonth,
                    ran[0] == 1 && ran[1] == 1 && city.getMonth() == savedMonth + 1 && back.getMonth() == savedMonth + 1);
            String difference = firstDifference(city, back);
            assertTrue("month " + savedMonth + " played on keeps cash and every audit pool, fingerprint, cohorts, causes, sick and rings to the bit",
                    difference == null);
            if (difference != null) System.out.println("     first difference: " + difference);
            System.out.printf("   reload at m%d: next month's cash difference %.17g; all audit pools equal: %s%n",
                    savedMonth, back.getCash() - city.getCash(), Arrays.equals(MoneyAudit.pools(city), MoneyAudit.pools(back)));
        }
    }

    /** Both founding fixtures play to December 1918, reload, then match through March 1919, to the bit. */
    static void reloadedMidInfluenzaAndPlayedOn(Game city, String fixture) {
        System.out.println("\n--- a reload mid-influenza, played on to March 1919: " + fixture + " ---");
        long started = System.nanoTime();
        int december = CausesOfDeath.INFLUENZA_FIRST + 2;
        boolean playedUp = true;
        while (city.getMonth() < december) {
            int[] ran = new int[1];
            quietly(() -> ran[0] = city.simulateMonths(1));
            playedUp &= ran[0] == 1;
        }
        double decemberSick = city.getHealth().getInfluenzaRate();
        double decemberDead = city.getCausesOfDeath().getLastDeaths(Cause.INFLUENZA);
        long people = city.getPopulationManager().getPopulation();
        double upSeconds = (System.nanoTime() - started) / 1e9;
        Game back = new Game(city.getGameFiles());
        quietly(() -> {
            city.saveGame(1, "influenza");
            back.loadGameSave(1);
        });
        assertTrue("fixture: " + fixture + " played a month at a time to December 1918", playedUp && city.getMonth() == december);
        assertTrue("fixture: it had influenza sick in December 1918, on Health's rate", decemberSick > 0);
        assertTrue("fixture: the reload is at the same month, and has the same people", back.getMonth() == december
                && back.getPopulationManager().getPopulation() == people);
        check("the December reload keeps " + fixture + "'s live land allocation",
                back.getLandManager().getAllocatedSqFt(), city.getLandManager().getAllocatedSqFt(), 0);
        System.out.printf("   in December 1918 the city had %d people, %.1f influenza dead that month and %.1f%% of the workforce off sick with it%n",
                people, decemberDead, decemberSick * 100);

        String[] names = {"January", "February", "March"};
        boolean[] influenzaMonth = new boolean[names.length];
        boolean[] booked = new boolean[names.length];
        String[] differ = new String[names.length];
        boolean played = true;
        for (int k = 0; k < names.length; k++) {
            int[] ran = new int[2];
            quietly(() -> { ran[0] = city.simulateMonths(1); ran[1] = back.simulateMonths(1); });
            played &= ran[0] == 1 && ran[1] == 1 && city.getMonth() == back.getMonth();
            int m = back.getMonth();
            influenzaMonth[k] = CausesOfDeath.influenzaSick(m) > 0;
            booked[k] = back.getCausesOfDeath().getLastDeaths(Cause.INFLUENZA) > 0;
            differ[k] = firstDifference(city, back);
        }
        assertTrue("every month ran on both cities, and they are in the same game month", played);
        for (int k = 0; k < names.length; k++) {
            assertTrue("fixture: " + names[k] + " 1919 is an influenza month in the model, and the reloaded city booked its dead",
                    influenzaMonth[k] && booked[k]);
        }
        for (int k = 0; k < names.length; k++) {
            assertTrue(names[k] + " 1919 on the reloaded city is the unbroken city's, to the bit: fingerprint, pools, cohorts, causes, sick, rings",
                    differ[k] == null);
            if (differ[k] != null) System.out.println("     first difference: " + differ[k]);
        }
        System.out.printf("   the city's own 1900 to December 1918 took %.1f seconds, and its three months on both cities %.1f%n",
                upSeconds, (System.nanoTime() - started) / 1e9 - upSeconds);
    }

    /** R0g's September 1918 twins: only Health's influenza sick are held off, with causes on in both. */
    static void theInfluenzaCountedOnce(Game saved) {
        System.out.println("\n--- the influenza sick counted once: September 1918 twins (R0h) ---");
        Game flu = new Game(saved.getGameFiles()), calm = new Game(saved.getGameFiles());
        quietly(() -> { flu.loadGameSave(2); calm.loadGameSave(2); });
        calm.getHealth().holdInfluenzaOff();
        int first = CausesOfDeath.INFLUENZA_FIRST;
        assertTrue("fixture: both twins loaded the same September 1918 city with causes on",
                flu.getMonth() == first - 1 && calm.getMonth() == first - 1
                && !flu.getCausesOfDeath().isHeldOff() && !calm.getCausesOfDeath().isHeldOff()
                && Arrays.equals(flu.getSickness().getState(), calm.getSickness().getState()));
        double[] extra = new double[CausesOfDeath.INFLUENZA_LAST - first + 2];
        double[] drift = new double[extra.length];
        Sickness fluChronic = new Sickness(), calmChronic = new Sickness();
        fluChronic.restore(PopulationCohorts.saveBands(), flu.getSickness().getState());
        calmChronic.restore(PopulationCohorts.saveBands(), calm.getSickness().getState());
        double fluDead = 0, sick = 0;
        boolean ran = true, held = true, visible = true, uncapped = true;
        for (int k = 0; k < extra.length; k++) {
            // Ring deaths read the opening cohorts and last month's ring, before the month's health inputs arrive.
            double fluExpected = ringDeaths(flu.getSickness(), flu.getCohorts());
            double calmExpected = ringDeaths(calm.getSickness(), calm.getCohorts());
            drift[k] = ringDeaths(fluChronic, flu.getCohorts()) - ringDeaths(calmChronic, calm.getCohorts());
            int[] months = new int[2];
            quietly(() -> { months[0] = flu.simulateMonths(1); months[1] = calm.simulateMonths(1); });
            uncapped &= Math.abs(fluExpected - flu.getSickness().getLastDeaths()) < 1e-9
                    && Math.abs(calmExpected - calm.getSickness().getLastDeaths()) < 1e-9;
            advanceChronic(fluChronic, flu);
            advanceChronic(calmChronic, calm);
            ran &= months[0] == 1 && months[1] == 1;
            held &= calm.getHealth().getInfluenzaRate() == 0;
            extra[k] = flu.getSickness().getLastDeaths() - calm.getSickness().getLastDeaths();
            fluDead += flu.getCausesOfDeath().getLastDeaths(Cause.INFLUENZA);
            sick += flu.getHealth().getInfluenzaRate();
            visible &= Math.abs(flu.getSickness().share(AgeBand.ADULT) - flu.getHealth().getSickRate()) < 1e-12;
            System.out.printf("   month %d: ring extra %+.6f; chronic drift %+.6f; influenza dead %.6f%n",
                    flu.getMonth(), extra[k], drift[k], flu.getCausesOfDeath().getLastDeaths(Cause.INFLUENZA));
        }
        assertTrue("fixture: both twins played every month, only one had influenza sick, and its causes booked influenza dead",
                ran && held && sick > 0 && fluDead > 0);
        assertTrue("the epidemic remains in the visible adult sick share every month", visible);
        assertTrue("fixture: opening cohorts times each ring rate book its dead without a competing-risk cap", uncapped);
        for (int k = 3; k <= 6; k++) {
            check("January-April 1919 month " + (k - 2) + ": no extra ring dead beyond the twins' own chronic drift",
                    extra[k] - drift[k], 0, 1e-9);
        }
    }

    /** Ring deaths on opening cohorts; the fixture checks that competing-risk caps do not reduce them. */
    static double ringDeaths(Sickness ring, PopulationCohorts people) {
        double[] rates = ring.deathRates();
        double dead = 0;
        for (AgeBand band : BANDS) dead += rates[band.ordinal()] * people.get(band);
        return dead;
    }

    /** Replay only each twin's observed chronic inputs, retaining its own economic and care drift. */
    static void advanceChronic(Sickness ring, Game city) {
        Healthcare care = city.getHealthcare();
        ring.advanceMonth(city.getHealth().getSickRateWithoutInfluenza(),
                care.getCoverage(CareType.GENERAL), care.getCoverage(CareType.CHILDCARE), care.getCoverage(CareType.SENIOR));
    }

    /**
     * (b) A fixture's order: hold, then load. `held` is a new Game on the September 1918 save, held before the load;
     * the load builds a new Health, and the hold must still be on it, so the influenza never makes anybody sick.
     * `unheldFluRate` is Health's influenza sick of the unheld city in October 1918.
     */
    static void theHoldKeptAcrossALoad(Game g, double unheldFluRate) {
        System.out.println("\n--- the fixtures' hold kept across a load ---");
        long started = System.nanoTime();
        Game held = new Game(g.getGameFiles());
        held.holdCausesOfDeathOff();
        quietly(() -> held.loadGameSave(2));
        int first = CausesOfDeath.INFLUENZA_FIRST;
        assertTrue("fixture: the held twin loaded the city of September 1918", held.getMonth() == first - 1);
        assertTrue("a held twin keeps the influenza's hold in Health after the load", held.getHealth().isInfluenzaHeldOff());
        assertTrue("...and the causes' hold", held.getCausesOfDeath().isHeldOff());
        boolean played = true, noSick = true, noDead = true;
        double modelSick = 0;
        int months = 0;
        while (held.getMonth() < CausesOfDeath.INFLUENZA_LAST) {
            int[] ran = new int[1];
            quietly(() -> ran[0] = held.simulateMonths(1));
            played &= ran[0] == 1;
            months++;
            noSick &= held.getHealth().getInfluenzaRate() == 0;
            noDead &= held.getCausesOfDeath().getLastDeaths(Cause.INFLUENZA) == 0;
            modelSick += CausesOfDeath.influenzaSick(held.getMonth());
        }
        assertTrue("fixture: the held twin played every month from October 1918 to March 1920", played
                && months == CausesOfDeath.INFLUENZA_LAST - first + 1 && held.getMonth() == CausesOfDeath.INFLUENZA_LAST);
        assertTrue("fixture: those months were influenza months in the model, and the unheld city had its sick in October 1918",
                modelSick > 0 && unheldFluRate > 0);
        assertTrue("the held twin has no influenza sick in any month from October 1918 to March 1920", noSick);
        assertTrue("...and its causes booked no influenza dead in any of them", noDead);
        System.out.printf("   %d months of the influenza on the held twin took %.1f seconds%n", months, (System.nanoTime() - started) / 1e9);
    }
}
