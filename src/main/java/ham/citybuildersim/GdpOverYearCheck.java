package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Verifies that the model reads a city's GDP over twelve months, in today's money, and not one month times twelve (GDV2).
 *
 * WHY (GDV1, docs/studies/GDV1.md): the debt market's price, the bond buyers, the foreign accounts and the screens read the one
 * month, getMonthGdp(), times twelve, and a grown city's GDP swings 19% a month on its builders' bursts - so a burst that put 40% on
 * a month made the city look 40% richer to the debt market that month, and its rate fell on it. Jerus, 2026-12-18: "i agree 12 month
 * figure". Every model reader now takes EconomyManager.getMonthGdpOverYear(), NationalAccounts.getAnnualisedGdp() over twelve (a
 * city younger than a year scaled up from the months it has), and GDP per person is that year over the people on average across it.
 *
 * What this has to prove:
 *   1. THE MONTH OVER THE YEAR (NationalAccounts alone): a month of 140 after twelve of 100 moves the year by a twelfth of the burst
 *      and getGdp() by all of it; three months of 100 read 100 a month, not 25; getAnnualGrowth() is NaN under 24 months and reads
 *      the year against the year before it.
 *   2. THE READERS ON THE YEAR (a played city): the debt market, the bond buyers' reading and the foreign accounts each hold the
 *      month over the year, which is not the month; and a burst put on the last month moves the debt market's GDP by a twelfth of it
 *      and the debt's spread by far less than the one month moved it.
 *   3. A CURRENCY REFORM MID-YEAR: the twelve months are all in today's money after it, none in the old; and a city founded at a
 *      rate (CUR2) reads a year of output that rate times a city founded at one, as a city read the month does.
 *   4. PER PERSON OVER THE YEAR'S PEOPLE: the average of the graph's population over the months the year covers, the figure the
 *      screens show over it, and the graph's own series over the same mean.
 */
public class GdpOverYearCheck {

    static int fails = 0;
    static int section = 0;
    static final int[] ASSERTED = new int[5];

    static PrintStream quiet;

    /** How many months the played city plays before the readers are read: more than a year, so the year is whole. */
    static final int PLAYED_MONTHS = 14;

    /** How many more months the played city may play for its month and its year to part by more than DIFFER, if the first do not. */
    static final int PLAY_ON_LIMIT = 6;

    /** How far apart, as a fraction of the year, the month and the month over the year must sit for a reader's choice between them to show. */
    static final double DIFFER = 1e-6;

    /** How much a month's GDP is put up in the burst: the 40% GDV1 measured on one month. */
    static final double BURST = 0.40;

    /** The currency reform the played city makes mid-year: the largest the game offers, Denomination.FACTORS' last. */
    static final double REFORM = Denomination.FACTORS[Denomination.FACTORS.length - 1];

    /** How far the year's GDP may move in the one month played after the reform, as a fraction of what it was: far from a thousandfold. */
    static final double MONTH_AFTER_REFORM = 0.25;

    /** The rate per US dollar the twin is founded at (CUR2, NewGameCheck.foundingRates()'s), against the founding default. */
    static final double FOUNDING_RATE = 60;

    /** How many months the two founded cities each play before their years are compared. */
    static final int TWIN_MONTHS = 4;

    /** The relative tolerance of two figures the model computes the one way twice. */
    static final double SAME = 1e-12;

    /** The months in the year the accounts and the graph read: YearBook's. */
    static final int YEAR = YearBook.MONTHS_A_YEAR;

    /** The relative tolerance of a figure the check recomputes from the graph's stored series. */
    static final double RECOMPUTED = 1e-9;

    static void section(int n, String what) {
        section = n;
        System.out.println("\n--- " + n + ". " + what + " ---");
    }

    static void check(String label, boolean ok) {
        ASSERTED[section]++;
        if (!ok) fails++;
        System.out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** A figure the model computes against the one the check expects, within a relative tolerance. */
    static void close(String label, double actual, double expected, double tolerance) {
        double scale = Math.max(Math.abs(actual), Math.abs(expected));
        boolean ok = !Double.isNaN(actual) && !Double.isNaN(expected)
                && Math.abs(actual - expected) <= tolerance * scale;
        ASSERTED[section]++;
        if (!ok) fails++;
        System.out.printf("%-110s %s  %.9g against %.9g%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    /** A figure the model computes against the one the check expects, within an absolute tolerance (for a rate that may be zero). */
    static void within(String label, double actual, double expected, double tolerance) {
        boolean ok = !Double.isNaN(actual) && Math.abs(actual - expected) <= tolerance;
        ASSERTED[section]++;
        if (!ok) fails++;
        System.out.printf("%-110s %s  %.9g against %.9g%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    static <T> T quietly(Supplier<T> r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { return r.get(); } finally { System.setOut(real); }
    }

    /** A founded city, run and ready, in a folder of its own. */
    static Game founded(String label, Founding founding) {
        GameFiles files = GameFiles.scratch(label);
        return quietly(() -> { Game g = new Game(files, founding); g.run(); return g; });
    }

    static void play(Game g, int months) {
        for (int i = 0; i < months; i++) quietly(() -> g.simulateMonths(1));
    }

    static NationalAccounts accountsOf(Game g) { return g.getEconomyManager().getNationalAccounts(); }

    /* ======================= 1. the month over the year ======================= */

    /** A month of the accounts with `retail` sold and nothing else, as GdpCheck feeds them. */
    static void month(NationalAccounts na, double retail) {
        na.update(retail, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    /** What EconomyManager.getMonthGdpOverYear() is: the year the screens show over twelve. Section 2 holds the two equal on a played city. */
    static double overTheYear(NationalAccounts na) { return na.getAnnualisedGdp() / YEAR; }

    static void theMonthOverTheYear() {
        section(1, "the month over the year, in the accounts alone");
        NationalAccounts burst = new NationalAccounts();
        for (int m = 0; m < YEAR; m++) month(burst, 100);
        close("the fixture: a month of 100 reads 100", burst.getGdp(), 100, SAME);
        close("twelve months of 100 read 100 a month over the year", overTheYear(burst), 100, SAME);
        double yearBefore = overTheYear(burst), monthBefore = burst.getGdp();
        month(burst, 140);
        close("a month of 140 after them: the month over the year is (11 x 100 + 140) / 12", overTheYear(burst), ((YEAR - 1) * 100 + 140) / (double) YEAR, SAME);
        close("...it moved by a twelfth of the burst", overTheYear(burst) - yearBefore, (140 - 100) / (double) YEAR, SAME);
        close("...and the month's own GDP moved by all of it", burst.getGdp() - monthBefore, 140 - 100, SAME);

        NationalAccounts young = new NationalAccounts();
        for (int m = 0; m < 3; m++) month(young, 100);
        close("three months of 100 read 100 a month, scaled up to a year", overTheYear(young), 100, SAME);
        check("...and not a quarter of it, which is what their sum over twelve reads", Math.abs(young.getAnnualGdp() / YEAR - 100) > 1);

        NationalAccounts growth = new NationalAccounts();
        boolean nanUnderTwoYears = true;
        for (int m = 1; m < 2 * YEAR; m++) {
            month(growth, 100);
            nanUnderTwoYears &= Double.isNaN(growth.getAnnualGrowth());
        }
        check("the year's growth is NaN at every count of months from one to 23", nanUnderTwoYears && growth.getMonthsRecorded() == 2 * YEAR - 1);
        month(growth, 100);
        within("...and with 24 months of 100 reads nothing grown", growth.getAnnualGrowth(), 0, SAME);

        NationalAccounts grown = new NationalAccounts();
        for (int m = 0; m < YEAR; m++) month(grown, 100);
        for (int m = 0; m < YEAR; m++) month(grown, 110);
        within("twelve months of 100 then twelve of 110 grew 0.10 on the year before", grown.getAnnualGrowth(), 0.10, SAME);

        NationalAccounts spike = new NationalAccounts();
        for (int m = 0; m < 2 * YEAR - 1; m++) month(spike, 100);
        month(spike, 140);
        close("twelve of 100 and then eleven and a month of 140: the year grew by the burst's twelve-hundredth", spike.getAnnualGrowth(), 40 / (100.0 * YEAR), SAME);
        close("...where this month against the same month a year ago read the whole of it", spike.getYearOnYearGrowth(), 0.40, SAME);
        System.out.println("  section 1: " + ASSERTED[1] + " assertions");
    }

    /* ======================= 2. the readers on the year ======================= */

    /** The played city: founded and played PLAYED_MONTHS, every month a whole one, for sections 2 to 4 to read in turn. */
    static Game played() {
        Game g = founded("gdpoveryear-played", Founding.defaults());
        play(g, PLAYED_MONTHS);
        return g;
    }

    static void theReadersOnTheYear(Game g) {
        section(2, "the readers on the year, on a played city");
        EconomyManager economy = g.getEconomyManager();
        NationalAccounts na = accountsOf(g);
        DebtManager debt = g.getDebtManager();
        check("the fixture: " + PLAYED_MONTHS + " months played, a whole year of output recorded", na.getMonthsRecorded() >= YEAR);
        for (int more = 0; more < PLAY_ON_LIMIT
                && Math.abs(economy.getMonthGdp() - economy.getMonthGdpOverYear()) <= DIFFER * economy.getMonthGdpOverYear(); more++) {
            play(g, 1);
        }
        double year = economy.getMonthGdpOverYear();
        double one = economy.getMonthGdp();
        System.out.printf("  the month %,.2f, the month over the year %,.2f (%+.1f%%), %d months recorded%n",
                one, year, 100 * (one / year - 1), na.getMonthsRecorded());
        check("the fixture: the month and the month over the year differ, so a reader's choice between them shows",
                Math.abs(one - year) > DIFFER * year);
        close("the month over the year is the accounts' year over twelve", year, na.getAnnualisedGdp() / YEAR, SAME);
        close("the debt market's GDP (annualCapacityGdp / 12) is the month over the year", debt.annualCapacityGdp() / YEAR, year, SAME);
        close("the bond buyers' reading, monthlyGdp(), is the month over the year", g.bondReadings().monthlyGdp(), year, SAME);
        close("the foreign accounts' trailing GDP is the month over the year", g.getForeignAccounts().getGdpTrailing(), year, SAME);
        check("...and none of the three is the one month", Math.abs(debt.annualCapacityGdp() / YEAR - one) > DIFFER * year
                && Math.abs(g.bondReadings().monthlyGdp() - one) > DIFFER * year
                && Math.abs(g.getForeignAccounts().getGdpTrailing() - one) > DIFFER * year);

        theBurst(g);
        System.out.println("  section 2: " + ASSERTED[2] + " assertions");
    }

    /** A burst put on the last month, read by the debt market on the year and, set by hand, on the month. */
    static void theBurst(Game g) {
        NationalAccounts na = accountsOf(g);
        DebtManager debt = g.getDebtManager();
        List<Double> original = new ArrayList<>(na.getHistory());
        double last = original.get(original.size() - 1);
        List<Double> burst = new ArrayList<>(original);
        burst.set(burst.size() - 1, last * (1 + BURST));
        double cash = g.getCash();
        // The city owes, so a spread is priced: overdrawn by a year of its output, which the market counts in what it owes.
        quietly(() -> g.setCashForTest(-na.getAnnualisedGdp()));
        quietly(g::priceTheDebtMarket);
        check("the fixture: the city owes, and the market prices a spread on its GDP", debt.getPricedDebt() > 0 && debt.gdpSpread() > 0);
        double gdpBefore = debt.annualCapacityGdp() / YEAR, spreadBefore = debt.gdpSpread();

        na.seedHistory(burst);
        quietly(g::priceTheDebtMarket);
        double gdpAfter = debt.annualCapacityGdp() / YEAR, spreadAfter = debt.gdpSpread();
        double moved = gdpAfter - gdpBefore, oneMonthMoved = BURST * last;
        close("a 40% burst on the last month moves the debt market's GDP by that month's 0.4 over twelve", gdpAfter, gdpBefore + BURST * last / YEAR, RECOMPUTED);
        check("...by a twelfth of what one month would have moved it", Math.abs(moved * YEAR - oneMonthMoved) <= RECOMPUTED * oneMonthMoved);
        check("...well under the 40% the one month moved, and the year's moved less than a half of it",
                moved / gdpBefore < BURST && moved < oneMonthMoved / 2);

        // The old law, set by hand: the debt market given the burst month itself, and the month before it.
        debt.setGDP(last);
        double spreadMonthBefore = debt.gdpSpread();
        debt.setGDP(last * (1 + BURST));
        double spreadMonthAfter = debt.gdpSpread();
        double movedYear = 1 - spreadAfter / spreadBefore, movedMonth = 1 - spreadMonthAfter / spreadMonthBefore;
        System.out.printf("  the spread over the year fell %.2f%% (%.6f to %.6f), over the one month %.2f%% (%.6f to %.6f)%n",
                100 * movedYear, spreadBefore, spreadAfter, 100 * movedMonth, spreadMonthBefore, spreadMonthAfter);
        check("the burst cuts the debt's spread, as more output should", movedYear > 0 && movedMonth > 0);
        check("...the spread on the year moved less than the spread on the one month, which the old law moved by the whole 40%", movedYear < movedMonth);

        na.seedHistory(original);
        quietly(() -> g.setCashForTest(cash));
        quietly(g::priceTheDebtMarket);
        close("the history put back, the debt market's GDP is what it was", debt.annualCapacityGdp() / YEAR, gdpBefore, SAME);
        check("...and the city owes what it did before the fixture overdrew it", debt.getOverdraft() == Math.max(0, -cash));
    }

    /* ======================= 3. a currency reform mid-year ======================= */

    static void aReformMidYear(Game g) {
        section(3, "a currency reform mid-year, and a city founded at a rate");
        EconomyManager economy = g.getEconomyManager();
        NationalAccounts na = accountsOf(g);
        DebtManager debt = g.getDebtManager();
        double year = na.getAnnualisedGdp(), overTheYear = economy.getMonthGdpOverYear();
        boolean reformed = quietly(() -> g.reformCurrencyForTest(REFORM));
        check("the fixture: the played city reforms its money by " + (long) REFORM, reformed);
        close("after it a year of output is the year before over the factor", na.getAnnualisedGdp(), year / REFORM, SAME);
        close("...and the month over the year is the same over the factor, all twelve months in today's money", economy.getMonthGdpOverYear(), overTheYear / REFORM, SAME);
        close("...and the debt market's GDP is it", debt.annualCapacityGdp() / YEAR, economy.getMonthGdpOverYear(), SAME);
        close("...and the bond buyers' reading is it too", g.bondReadings().monthlyGdp(), economy.getMonthGdpOverYear(), SAME);
        close("...and the foreign accounts' trailing GDP, which the reform rebases", g.getForeignAccounts().getGdpTrailing(), economy.getMonthGdpOverYear(), SAME);
        play(g, 1);
        double next = na.getAnnualisedGdp();
        System.out.printf("  the year's GDP %,.4f after the reform and one month, %,.4f before the month (%+.1f%%)%n",
                next, year / REFORM, 100 * (next / (year / REFORM) - 1));
        check("a month played on: the year's GDP is within " + (int) (100 * MONTH_AFTER_REFORM) + "% of what the reform left, no thousandfold jump",
                Math.abs(next / (year / REFORM) - 1) < MONTH_AFTER_REFORM);
        close("...and the debt market's GDP after the month is the new month over the year", debt.annualCapacityGdp() / YEAR, economy.getMonthGdpOverYear(), SAME);

        // CUR2: founded at a rate, the same months, the same city in another money.
        Game plain = founded("gdpoveryear-plain", Founding.defaults());
        Game rated = founded("gdpoveryear-rated", Founding.defaults().withRate(FOUNDING_RATE));
        play(plain, TWIN_MONTHS);
        play(rated, TWIN_MONTHS);
        double plainYear = accountsOf(plain).getAnnualisedGdp(), ratedYear = accountsOf(rated).getAnnualisedGdp();
        double ratio = ratedYear / plainYear, want = FOUNDING_RATE / ForeignAccounts.OPENING_RATE;
        System.out.printf("  founded at %.0f, a year's GDP %,.2f after %d months, against %,.2f at the founding rate: %.4f, wanted %.4f (band %.2f)%n",
                FOUNDING_RATE, ratedYear, TWIN_MONTHS, plainYear, ratio, want, NewGameCheck.AFTER_REFORM_BAND);
        check("the fixture: the twins played the same " + TWIN_MONTHS + " months and the years are recorded",
                accountsOf(plain).getMonthsRecorded() == accountsOf(rated).getMonthsRecorded() && plainYear > 0 && ratedYear > 0);
        check("a city founded at " + (long) FOUNDING_RATE + " reads a year of GDP " + (long) FOUNDING_RATE + " / OPENING_RATE of the plain one's, within NewGameCheck's band",
                Math.abs(ratio / want - 1) < NewGameCheck.AFTER_REFORM_BAND);
        close("...and its debt market reads the month over its year, in its money", rated.getDebtManager().annualCapacityGdp() / YEAR,
                rated.getEconomyManager().getMonthGdpOverYear(), SAME);
        System.out.println("  section 3: " + ASSERTED[3] + " assertions");
    }

    /* ======================= 4. per person over the year's people ======================= */

    static void perPersonOverTheYear(Game g) {
        section(4, "GDP per person over the year's people, on the played city");
        NationalAccounts na = accountsOf(g);
        HistorySave h = g.getHistorySave();
        double[] people = h.aligned("population");
        boolean whole = people.length >= YEAR;
        for (int i = Math.max(0, people.length - YEAR); i < people.length; i++) whole &= !Double.isNaN(people[i]);
        check("the fixture: the graph has the last twelve months' people recorded", whole);
        int months = Math.min(YEAR, na.getMonthsRecorded());
        double sum = 0;
        for (int i = people.length - months; i < people.length; i++) sum += people[i];
        double mean = sum / months;
        System.out.printf("  %d months averaged: %,.2f people, %,d today%n", months, mean, g.getPopulationManager().getPopulation());
        close("the average population over the year is the mean of the last " + months + " months of the graph's population", g.averagePopulationOverYear(), mean, RECOMPUTED);
        close("GDP per person is a year of output over that average", g.getGdpPerPerson(), na.getAnnualisedGdp() / mean, RECOMPUTED);

        double[] perPerson = YearBook.gdpPerPersonYear(h), year = YearBook.gdpYear(h);
        double lastYear = year[year.length - 1];
        double yearsPeople = 0;
        for (int i = people.length - YEAR; i < people.length; i++) yearsPeople += people[i];
        close("the graph's last GDP per person is its last year of GDP over the mean of the same twelve months",
                perPerson[perPerson.length - 1], lastYear / (yearsPeople / YEAR), RECOMPUTED);
        boolean none = true;
        for (int i = 0; i < YEAR - 1; i++) none &= Double.isNaN(perPerson[i]);
        check("...and the graph reads nothing for the first eleven entries, before a year is recorded", none && !Double.isNaN(perPerson[YEAR - 1]));

        double today = g.getPopulationManager().getPopulation();
        if (today > mean) {
            check("the city grew over the year, so per person is above the year's GDP over today's people, which read it low",
                    g.getGdpPerPerson() > na.getAnnualisedGdp() / today);
        } else {
            System.out.printf("  the city did not grow over the year (%,.2f on average, %,.0f today): nothing to assert of the old law's low reading%n", mean, today);
        }
        System.out.println("  section 4: " + ASSERTED[4] + " assertions");
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.CANADA);
        quiet = new PrintStream(OutputStream.nullOutputStream());
        long started = System.nanoTime();

        theMonthOverTheYear();
        Game g = played();
        theReadersOnTheYear(g);
        aReformMidYear(g);
        perPersonOverTheYear(g);

        System.out.printf("%n%d assertions (%d, %d, %d, %d by section), %.1f s%n", ASSERTED[1] + ASSERTED[2] + ASSERTED[3] + ASSERTED[4],
                ASSERTED[1], ASSERTED[2], ASSERTED[3], ASSERTED[4], (System.nanoTime() - started) / 1e9);
        System.out.println(fails == 0 ? "All checks passed." : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
