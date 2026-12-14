package ham.citybuildersim;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.function.Supplier;

/**
 * The central banks of the eight moneys the vault holds and the price of money the city reads (batch XR4, interest abroad; spec-exchange-rates 3.8,
 * Jerus's calls 9 and 11): PolicyRates' monthly rate of each bank - the real table January 1900 to December 2025 on Historical (EP1b-A; before a
 * bank's own first line its gap anchor's rate or its first line held), the rule after it and from the second month on Random - held to the table
 * where the table is the truth, to the rule's own constants where it rules, and to the city where the
 * US's rate stands for the world's price of money (DebtManager.worldRate()).
 *
 * WHY. The world's price of money was a constant 2% against a world whose inflation is a path, so the world's real rate swung with the path and the
 * city's real gap with it. A table can be mistranscribed, a rule can step off its grid or through zero, a rate can be handed to the city late or
 * not at all, a save can lose the state that the next month's step reads: each is checked here against the constants the class publishes, never a
 * formula copied from it.
 *
 * THE DATA. Section 1 needs no world file. The rest need the full world-1.bin (-Dcbs.world=<path>, WorldData.locate()), for its 196 nations and their
 * price levels; a line says when it is not named, and those sections did not run.
 *
 * What this has to prove:
 *   1. THE TABLE FROM 1900 (EP1b-A): each of the eight has a rate in every one of the 1,512 months, January 1900 to December 2025; spot values agree
 *      with the banks' own history, 1900 to 2025; each bank's own first line is the month its records begin (the Fed's predecessor rates from the
 *      first month, the Bank of Canada's from March 1935, the pound's, the yen's and the franc's from 1946, the mark's from July 1948, the cash rate
 *      from April 1976, the yuan's from October 1949); before it a gap bank's rate is its anchor's in every month (CAD and CNY the US$'s, AUD the pound's) and
 *      every other bank's is its first line held, and each gap bank hands over in one step, its own first line less its anchor's the month before;
 *      historical() is NaN outside the table and for a code that is not one of the eight; a table that is not whole is refused naming its line.
 *   2. HISTORICAL REPLAYS THE TABLE, THEN THE RULE: a PolicyRates over a Historical WorldMoneys equals the table in every month from February 1900 to
 *      December 2025, rate and shadow, and reads nothing and is not ruling there (on main the rule ran 1900-1999 on the US CPI the stand-in gave every
 *      nation, the eight rates followed the Fed's, and January 2000 snapped each bank to the table: every move is now the table's own); it runs the
 *      rule from January 2026; in every ruled month (the 888 to December 2099) the target is targetFor() of the inflation read, the shadow closes its
 *      gap by the half-life, every change of every money is a whole multiple of STEP, no rate falls below LOWER_BOUND, no rate is further than STEP
 *      from its shadow, and no rate moves past it.
 *   3. RANDOM RUNS THE RULE FROM THE SECOND MONTH: month 0 is the table's first month, 1900's; ruling from month 1; two builds on one seed give identical
 *      rates; the US's mean real rate is within a point of its neutral real rate; the target is the one targetFor() gives for the inflation read, the
 *      real target rises TAYLOR_WEIGHT for each point of inflation over the bank's target, never goes under LOWER_BOUND, and the shadow closes its gap
 *      to the target by the half-life.
 *   4. THE CITY READS THE US'S RATE: a city with the world file has worldRate() equal to the US's policy rate every month; the real rate gap reads
 *      it, and the tied rate, the currency rate, the foreign rate and the peg spread's bounds with it; the equity's required return stays on the constant.
 *   5. NO WORLD, THE CONSTANT: a bare DebtManager, a city on the literals and a city quieted for the D$ all read WORLD_BASE_RATE.
 *   6. THE SAVE: toSaveArray/restore continues bit for bit on both paths, a save that is not this one's is refused and changes nothing, nothing in the
 *      save is a number that is none, and a city saved and loaded has the same eight rates, the same price of money and the same history.
 *   7. THE VAULT EARNS EACH MONEY'S RATE TO THE CENT (no world file needed): a ForeignAccounts with balances in three moneys earns balance x rate / 12
 *      in each one's own units on a positive, a zero and a negative rate, and keeps it; the month's US$ is their sum at the month's cross rates and
 *      the cross move is the same before and after; a negative rate never takes a balance below zero; a money with no rate this month, or a bank
 *      whose rate is no number, earns nothing; a month it is not called reads 0 (the lifetime kept); the month's, the lifetime, the driver and the
 *      yield ride the array at slots 142-146 and an older array reads nothing earned.
 *   8. A RISK-OFF UNWINDS THE HOT MONEY AND THE CARRY BY THEIR STOCKS (no world file needed): settled to a stock, a month of a risk-off at size 1
 *      sends home RISK_OFF_HOT_UNWIND of the stock the ordinary month left, inside the month's departures; twice the stock unwinds twice as much,
 *      half the level half; a level past 1 / the dial takes the whole stock and no more; level 0 (or no number, or below zero) is the untouched twin
 *      to the bit; the carry the same with RISK_OFF_CARRY_UNWIND, inside the month's repaid and the change returned; the months are counted once
 *      though both books are in one; the save, reset and a reform carry the lot.
 *   9. IN A CITY: the vault's interest each month is the sum over the eight of the balance before x that bank's rate / 12 at the month's cross
 *      rates, to the cent; a forced risk-off in a city that holds hot money sends some home the month it starts, the audit sees it cross the edge
 *      and closes, the log says so; a city quieted for the D$ earns nothing and unwinds nothing though its own moneys are in a risk-off; a save
 *      carries the lot and the loaded city does not earn the saved month twice. The 24 months are played; the hot money the risk-off unwinds is
 *      set on the city at the month it is forced (HOT_STOCK_SHARE of the target its dial draws, the bank funded as Game funds it) and the world
 *      calmed through its own save array, so the unwinding reads the fixture and not what the path left.
 *
 * Every fixture causes its condition: a Historical moneys for the table's replay, a Random one for the rule from month 1, a town for the city's
 * reading, and a table with one line wrong for each refusal.
 */
public class InterestAbroadCheck {

    static int fails = 0;
    /** Where the harness prints: the console. */
    static final PrintStream out = System.out;
    static final PrintStream quiet = new PrintStream(java.io.OutputStream.nullOutputStream());

    /** The seed the single-world sections use, and the others the mean real rate is counted over. */
    static final long SEED = 9_101;
    static final long[] SEEDS = {9_101, 9_102, 9_103, 9_104, 9_105};

    /** The months a Random run covers: a hundred years from the calendar's first January (the last month stepped is 1,199). */
    static final int LONG = 1_200;

    /** The month after the last a Historical run steps: December 2099 is the last, the nations' path (the rule rules the 888 months after the table's end). */
    static final int HISTORICAL_END = at(2099, 12) + 1;

    /** The months the rule rules on Historical after the table: January 2026 to December 2099. */
    static final int RULED = 888;

    /** Two rates or two logs that should be one differ by less than this. */
    static final double EXACT = 1e-12;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-130s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** Two figures that should be one, to a tolerance. */
    static void close(String label, double got, double wanted, double tol) {
        boolean ok = Math.abs(got - wanted) <= tol;
        assertTrue(String.format("%s: %.8f against %.8f", label, got, wanted), ok);
    }

    /** Figures compared one by one, reported as one line: every one has to agree, and at least one has to have been read. */
    static final class Tally {
        int n, bad;
        String first;

        void see(boolean ok, Supplier<String> what) {
            n++;
            if (!ok) {
                bad++;
                if (first == null) first = what.get();
            }
        }
    }

    static void tally(String label, Tally t) {
        boolean ok = t.n > 0 && t.bad == 0;
        if (!ok) fails++;
        out.printf("%-130s %s  (%d of %d agree)%s%n", label, ok ? "OK" : "FAIL", t.n - t.bad, t.n,
                t.bad > 0 ? "; the first that does not: " + t.first : t.n == 0 ? "; none read" : "");
    }

    static boolean same(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    /** Two figures that should be one to the bit. */
    static void exact(String label, double got, double wanted) {
        assertTrue(String.format("%s: %.17g against %.17g", label, got, wanted), same(got, wanted));
    }

    /** The month index of a calendar month: months since January of the calendar's first year (Nations.FIRST_YEAR). */
    static int at(int year, int month) { return (year - Nations.FIRST_YEAR) * 12 + month - 1; }

    public static void main(String[] args) throws Exception {
        long start = System.nanoTime();
        theTable();
        out.println("--- the full file, when it is named ---");
        Path fullPath = WorldData.locate();
        String named = System.getProperty(WorldData.PROPERTY);
        if (fullPath == null) {
            if (named != null && !named.isBlank()) assertTrue("the file -D" + WorldData.PROPERTY + " names is there (" + named + ")", false);
            else out.println("world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>) nor at " + WorldData.DATA_FILE + ": sections 2 to 6 and 9 did not run");
        } else {
            out.println("reading " + fullPath.toAbsolutePath());
            try (WorldData data = WorldData.open(fullPath)) {
                World world = new World(data);
                theReplay(world);
                theRandomRule(world);
            }
            theCity();
            theConstant();
            try (WorldData data = WorldData.open(fullPath)) {
                theSaveOfTheRates(new World(data));
            }
            theSaveOfTheCity();
        }
        // Sections 7 and 8 need no world file: a ForeignAccounts and a CapitalFlows, told what a city would hand them.
        theVaultEarns();
        theUnwind();
        if (fullPath != null) inACity();
        out.printf("%nInterestAbroadCheck took %.1f s%n", (System.nanoTime() - start) / 1e9);
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* =====================================================================
       THE RUNS - helpers the sections share
       ===================================================================== */

    /** The world file and what is built on it: the nations' commodity shares of exports the moneys are given. */
    static final class World {
        final WorldData data;
        final double[] shares;

        World(WorldData data) {
            this.data = data;
            WorldMarket.Base base = WorldMarket.Base.of(data);
            shares = new double[data.nationCount()];
            for (int i = 1; i <= shares.length; i++) shares[i - 1] = base.commodityShare(i);
        }

        WorldMoneys moneys(Nations.Path path, long seed) { return new WorldMoneys(data, new Nations(data, path, seed), shares); }
    }

    /** Steps a moneys and its rates together, each to the month last (both stand at the same month). */
    static void run(WorldMoneys w, PolicyRates r, int last) {
        for (int t = r.month() + 1; t <= last; t++) {
            w.step(t, null);
            r.step(t);
        }
    }

    /** The rates of the eight as they stand, in WorldMoneys.EIGHT's order. */
    static double[] ratesOf(PolicyRates r) {
        double[] out = new double[WorldMoneys.EIGHT.size()];
        for (int k = 0; k < out.length; k++) out[k] = r.rate(k);
        return out;
    }

    static void quietly(Runnable work) {
        PrintStream was = System.out;
        System.setOut(quiet);
        try { work.run(); } finally { System.setOut(was); }
    }

    /** One month of a city, the narration sent nowhere. */
    static void play(Game city) { quietly(() -> city.simulateMonths(1)); }

    /** A trading town on the default founding, as WorldMoneysCheck builds it, on a scratch folder; quieted for the D$ or on the literals where asked (before its first month). */
    static Game town(String label, boolean quietForTheD, boolean onLiterals) {
        Game city = new Game(GameFiles.scratch(label), Founding.defaults());
        if (quietForTheD) city.quietTheWorldForTheD();
        if (onLiterals) city.playOnLiterals();
        quietly(() -> {
            city.run();
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.getLandManager().setOwnedSqFt(30_000_000);
            city.buildStack(ForeignCheck.template(city, "House"), 500, false);
            city.buildStack(ForeignCheck.template(city, "Convenience Store"), 8, false);
            city.buildStack(ForeignCheck.template(city, "Small Grocery Store"), 3, false);
            city.buildStack(ForeignCheck.template(city, "Construction Depot"), 4, false);
            city.buildStack(ForeignCheck.template(city, "Coal Power Plant"), 1, false);
            city.buildStack(ForeignCheck.template(city, "Water Treatment Plant"), 1, false);
            city.buildStack(ForeignCheck.template(city, "Industrial Bakery"), 2, false);
        });
        return city;
    }

    /* =====================================================================
       1. THE TABLE
       ===================================================================== */

    /** The spot values of the table, from the file's own history: bank, year, month, rate. */
    static final Object[][] SPOTS = {
        {"USD", 1900, 1, .0571}, {"USD", 1914, 10, .0547}, {"USD", 1914, 11, .055}, {"USD", 1920, 6, .05875}, {"USD", 1943, 6, .01}, {"USD", 1981, 6, .191},
        {"CAD", 1935, 3, .025}, {"CAD", 1944, 2, .015}, {"CAD", 1981, 8, .2107}, {"GBP", 1946, 1, .02}, {"GBP", 1979, 11, .17}, {"JPY", 1946, 1, .0329},
        {"JPY", 1973, 12, .09}, {"JPY", 1999, 3, 0.0}, {"EUR", 1948, 7, .05}, {"EUR", 1992, 7, .097}, {"CHF", 1946, 1, .015}, {"CHF", 1991, 8, .07},
        {"CNY", 1996, 1, .1206}, {"USD", 2000, 1, .055}, {"USD", 2000, 12, .065}, {"USD", 2001, 1, .055}, {"USD", 2009, 6, .00125}, {"USD", 2023, 8, .05375}, {"USD", 2025, 12, .03625},
        {"EUR", 2017, 3, -.004}, {"JPY", 2017, 6, -.001}, {"GBP", 2009, 3, .005}, {"CHF", 2015, 2, -.0075}, {"AUD", 2008, 12, .0425},
        {"CAD", 2009, 4, .0025}, {"CNY", 2015, 10, .0435}
    };

    static void theTable() {
        out.println("--- 1. the table from 1900: eight banks, " + PolicyRates.MONTHS + " months, each bank's own from its records' first month and its gap's before ---");
        Tally every = new Tally();
        for (String code : WorldMoneys.EIGHT) {
            for (int t = 0; t < PolicyRates.MONTHS; t++) {
                final int month = t;
                double r = PolicyRates.historical(code, t);
                // the end of China's inflation: the People's Bank lent at 90 per mille a month in October 1949 and 180 at the start of 1950, then cut it
                // to 18 by October 1950 (the PBOC record below, to the month)
                boolean inflation = code.equals("CNY") && t >= at(1949, 10) && t < at(1950, 10);
                every.see(Double.isFinite(r) && r > -.02 && (r < .22 || inflation && r <= 2.16), () -> code + " in month " + month + " is " + r);
            }
        }
        tally("each of the eight has a rate in every one of the " + PolicyRates.MONTHS + " months, a fraction a year between -2% and 22% (the highest the People's Bank's 21.60% of"
                + " October 1950, then the Bank of Canada's 21.07% of August 1981), save the yuan's twelve months from October 1949 to September 1950, the end of China's inflation: 108%, 216% from January 1950, then the cuts to 24.48% in September", every);
        Tally spots = new Tally();
        for (Object[] spot : SPOTS) {
            String code = (String) spot[0];
            int year = (Integer) spot[1], month = (Integer) spot[2];
            double wanted = (Double) spot[3], got = PolicyRates.historical(code, at(year, month));
            spots.see(Math.abs(got - wanted) <= EXACT, () -> code + " " + year + "-" + month + " is " + got + ", the file's is " + wanted);
        }
        tally("the spot values agree with the banks' own history, 1900 to 2025 (New York's 5.71% of 1900, the Bank of Canada's opening 2.5%, the pound's 2% of 1946, Volcker's 19.1%, the Fed's two changes in January 2001 leave the second...)", spots);
        assertTrue("historical() is NaN before the first month, after December 2025 and for a code that is not one of the eight",
                Double.isNaN(PolicyRates.historical("USD", -1)) && Double.isNaN(PolicyRates.historical("USD", PolicyRates.MONTHS))
                        && Double.isNaN(PolicyRates.historical("XYZ", 0)) && Double.isNaN(PolicyRates.historical("usd", 0)));
        assertTrue("the table covers the calendar's first January to December 2025: " + PolicyRates.MONTHS + " months, the world file's reader's (WorldMoneys.HISTORICAL_RULE_START)",
                PolicyRates.MONTHS == WorldMoneys.HISTORICAL_RULE_START && PolicyRates.MONTHS == at(2025, 12) + 1);
        assertTrue("...and it begins with the calendar: its first month is January " + Nations.FIRST_YEAR + ", month 0 (it began in January 2000, month 1,200, until EP1b-A)",
                PolicyRates.TABLE_FIRST_MONTH == 0 && PolicyRates.TABLE_FIRST_YEAR == Nations.FIRST_YEAR);
        Tally firsts = new Tally();
        for (Object[] first : FIRST_OWN) {
            String code = (String) first[0];
            int wanted = at((Integer) first[1], (Integer) first[2]), got = PolicyRates.firstOwnMonth(code);
            firsts.see(got == wanted, () -> code + "'s first own line is month " + got + ", its records begin in month " + wanted);
        }
        tally("each bank's own first line is the month its records begin: USD January 1900, CAD March 1935, JPY, GBP and CHF January 1946, EUR July 1948, AUD April 1976, CNY October 1949 (the Shandong annals, a regional proxy: the provincial bank's table for October and November 1949, 90 per mille a month on state enterprises' demand loans; nothing found before it)", firsts);
        assertTrue("...and firstOwnMonth() is -1 for a code that is not one of the eight", PolicyRates.firstOwnMonth("XYZ") == -1);
        Tally gapped = new Tally(), held = new Tally();
        for (int k = 0; k < WorldMoneys.EIGHT.size(); k++) {
            String code = WorldMoneys.EIGHT.get(k), anchor = PolicyRates.GAP_ANCHOR[k];
            int first = PolicyRates.firstOwnMonth(code);
            double own = PolicyRates.historical(code, first);
            for (int t = 0; t < first; t++) {
                final int month = t;
                double r = PolicyRates.historical(code, t);
                if (anchor != null) {
                    double a = PolicyRates.historical(anchor, t);
                    gapped.see(same(r, a), () -> code + " in month " + month + " is " + r + ", its anchor " + anchor + "'s is " + a);
                } else {
                    held.see(same(r, own), () -> code + " in month " + month + " is " + r + ", its first line's " + own);
                }
            }
        }
        tally("before its own first line a gap bank's rate is its anchor's, month by month (CAD and CNY the US$'s, AUD the pound's: the 1900 study's call 8)", gapped);
        tally("...and every other bank's is its first line held back to January " + Nations.FIRST_YEAR + " (the gap rule: the pound's, the yen's, the franc's and the mark's first records are 1946-1948)", held);
        StringBuilder steps = new StringBuilder();
        Tally handover = new Tally();
        for (Object[] h : HANDOVER) {
            String code = (String) h[0];
            int k = WorldMoneys.EIGHT.indexOf(code), first = PolicyRates.firstOwnMonth(code);
            String anchor = PolicyRates.GAP_ANCHOR[k];
            double step = PolicyRates.historical(code, first) - PolicyRates.historical(code, first - 1), wanted = (Double) h[1];
            steps.append(String.format("%s %+.2f points, ", code, 100 * step));
            handover.see(anchor != null && same(PolicyRates.historical(code, first - 1), PolicyRates.historical(anchor, first - 1)) && Math.abs(step - wanted) <= 1e-9,
                    () -> code + " hands over from " + anchor + " by " + step + ", the file's step is " + wanted);
        }
        out.println("  the handover steps, each gap bank's own first line less its anchor's rate the month before: " + steps);
        tally("each gap bank hands over in one step, its own first line less its anchor's rate the month before (CAD +1.00, the Bank of Canada's 2.5% over the New York Reserve Bank's 1.5%; AUD -1.69, the cash rate's 7.31% under Bank Rate's 9%; CNY +106.50, the People's Bank's 108% of October 1949, Shandong's, over the New York Reserve Bank's 1.5%)", handover);
        // every month from the record's first change (October 1949) to the BIS's first change of its own (October 1997): October 1971's cut, 1982 and
        // July 1995 to April 1996 among them
        Tally pboc = new Tally();
        int firstChange = at((Integer) PBOC_RECORD[0][0], (Integer) PBOC_RECORD[0][1]), lastChange = at((Integer) PBOC_RECORD[PBOC_RECORD.length - 1][0],
                (Integer) PBOC_RECORD[PBOC_RECORD.length - 1][1]);
        for (int t = firstChange; t <= lastChange; t++) {
            Object[] inForce = null;
            for (Object[] r : PBOC_RECORD) if (at((Integer) r[0], (Integer) r[1]) <= t) inForce = r;
            double got = PolicyRates.historical("CNY", t), wanted = (Double) inForce[2];
            int month = t;
            Object[] from = inForce;
            pboc.see(same(got, wanted), () -> "CNY in month " + month + " is " + got + ", the People's Bank's record " + wanted + " in force since " + from[0] + "-" + from[1] + " (" + from[3] + ")");
        }
        tally("CNY's rate is the People's Bank's record in every month from October 1949 to October 1997 (its statutory lending rate to state industry, from 1985"
                + " the one-year working-capital rate: 108% from October 1949, 216% from January 1950, cut to 50.40% in April and 36% in May 1950, 33.12% to 24.48%"
                + " June to September (est.), 21.60% from October 1950, ..., 5.58% from January 1954, 5.76% from January 1956, 7.20% from January 1958, 5.04% from October 1971, 7.20% from 1982, 7.92% from"
                + " April 1985, 9% from September 1988, 11.34% from February 1989, ..., 12.06% from 1 July 1995 through April 1996, 10.98% from 1 May 1996), so neither"
                + " 1982, nor the Bank's table's first line (1 January 1990), nor the BIS's first month (January 1996) follows the Fed (EP1b-A's review, finding 1, deltas 2 to 4)", pboc);
        assertTrue("the dials a caller reads are the banks' own: a target and a neutral real rate for each of the eight, NaN for a code that is none",
                Double.isFinite(PolicyRates.inflationTargetOf("AUD")) && PolicyRates.inflationTargetOf("AUD") == .025 && PolicyRates.neutralRealOf("JPY") == -.005
                        && Double.isNaN(PolicyRates.inflationTargetOf("XYZ")) && Double.isNaN(PolicyRates.neutralRealOf("XYZ")));

        // A table is read by a parser the harness can hand any text, and each defect is refused naming its line.
        String base = validTable();
        double[][] parsed = parsed(base + "USD\t2000-03\t2.00\n");
        assertTrue("fixture: a table of eight first lines and one change reads (a rate holds until the next change)",
                parsed != null && same(parsed[0][at(2000, 2)], .01) && same(parsed[0][at(2000, 3)], .02) && same(parsed[0][PolicyRates.MONTHS - 1], .02)
                        && same(parsed[1][PolicyRates.MONTHS - 1], .01));
        assertTrue("...and a bank holds its first line's rate back to the calendar's first month (month 0 and the December before January 2000)",
                parsed != null && same(parsed[0][0], .01) && same(parsed[0][at(2000, 1) - 1], .01) && same(parsed[1][0], .01));
        refused("a money that is not one of the eight", base + "XYZ\t2000-03\t2.00\n", "line 10");
        refused("a change not after the money's last", base + "USD\t2000-03\t2.00\nUSD\t2000-02\t1.00\n", "line 11");
        refused("a change in the same month as the money's last", base + "USD\t2000-03\t2.00\nUSD\t2000-03\t3.00\n", "line 11");
        refused("a month after December 2025", base + "USD\t2026-01\t2.00\n", "line 10");
        refused("a month before January " + Nations.FIRST_YEAR, base + "USD\t" + (Nations.FIRST_YEAR - 1) + "-12\t2.00\n", "line 10");
        refused("a rate that is no number", base + "USD\t2000-03\tabc\n", "line 10");
        refused("a line of two fields", base + "USD\t2000-03\n", "line 10");
        refused("a month that is not yyyy-mm", base + "USD\t2000-3\t2.00\n", "line 10");
        refused("a money with no line at all", base.replace("CHF\t2000-01\t1.00\n", ""), "CHF");

        // A gap bank takes its anchor's months, whatever they are, and a holder holds: the US$ with two changes before 2000, the pound from 1946.
        String gaps = base.replace("USD\t2000-01\t1.00\n", "USD\t1900-01\t5.00\nUSD\t1950-01\t3.00\nUSD\t2000-01\t1.00\n")
                .replace("GBP\t2000-01\t1.00\n", "GBP\t1946-01\t2.00\nGBP\t2000-01\t1.00\n");
        PolicyRates.Table g = table(gaps);
        int cad = WorldMoneys.EIGHT.indexOf("CAD"), aud = WorldMoneys.EIGHT.indexOf("AUD"), chf = WorldMoneys.EIGHT.indexOf("CHF"), gbp = WorldMoneys.EIGHT.indexOf("GBP");
        assertTrue("fixture: a gap bank whose first line is January 2000 takes its anchor's every month before it (CAD the US$'s 5% then 3%, AUD the pound's 2% held from 1946)",
                g != null && same(g.rate()[cad][0], .05) && same(g.rate()[cad][at(1950, 1) - 1], .05) && same(g.rate()[cad][at(1950, 1)], .03) && same(g.rate()[cad][at(2000, 1) - 1], .03)
                        && same(g.rate()[aud][0], .02) && same(g.rate()[aud][at(2000, 1) - 1], .02) && same(g.rate()[cad][at(2000, 1)], .01));
        assertTrue("...a holder's first line is held back to month 0 (CHF's 1% of 2000, the pound's 2% of 1946), and each bank's first own month is its first line's",
                g != null && same(g.rate()[chf][0], .01) && same(g.rate()[gbp][0], .02) && g.firstOwn()[cad] == at(2000, 1) && g.firstOwn()[gbp] == at(1946, 1) && g.firstOwn()[0] == 0);
    }

    /** Each bank's own first line in the table, the month its records begin (policy-rates.tsv's header names each): bank, year, month. */
    static final Object[][] FIRST_OWN = {
        {"USD", 1900, 1}, {"EUR", 1948, 7}, {"JPY", 1946, 1}, {"GBP", 1946, 1}, {"CNY", 1949, 10}, {"CAD", 1935, 3}, {"AUD", 1976, 4}, {"CHF", 1946, 1}
    };

    /** Each gap bank's handover, its own first line less its anchor's rate the month before, a fraction a year (the table's figures). */
    static final Object[][] HANDOVER = {{"CAD", .025 - .015}, {"AUD", .0731 - .09}, {"CNY", 1.08 - .015}};

    /**
     * Each change of the People's Bank of China's statutory lending rate to state industry (from 1985 its one-year working-capital rate) from the first the
     * record gives to the BIS's own first change: year, month, the rate after it (a fraction a year), the source. To 1981 the annals' monthly per mille
     * times 1.2: to 1958 the national rates as the Shandong and Fujian Provincial Gazetteers' Finance annals record them, each a proxy, a range at its
     * middle and the months between the sources' figures estimates (est.; EP1b-A's review, delta 4), with the Bank's notice in the People's Daily of
     * 4 October 1955; to 1981 the Fujian annals' tables 4-18 to 4-21; then the State Council's notices in the Guangdong
     * Provincial Government Gazette, the Bank's in the Hubei one, the Bank's table (Fujian Statistical Yearbook 2011, table 10-8), the BIS's CBPOL
     * (policy-rates.tsv's header).
     */
    static final Object[][] PBOC_RECORD = {
        {1949, 10, 1.08, "proxy, the Shandong annals: October-November 1949, state enterprises' demand loans 90 per mille"},
        {1950, 1, 2.16, "proxy, the Fujian annals: 180 per mille at the start of 1950, state industry and commerce"},
        {1950, 4, .504, "est., Fujian table 4-18: April 1950's three cuts, commerce's 42-72 per mille at its low end"},
        {1950, 5, .36, "proxy, the Shandong annals: the head office's 30 per mille ceiling reached by the end of May 1950"},
        {1950, 6, .3312, "est.: May's 30 to October's 18 per mille, 2.4 a month"}, {1950, 7, .3024, "est.: 25.2 per mille"},
        {1950, 8, .2736, "est.: 22.8 per mille"}, {1950, 9, .2448, "est.: 20.4 per mille"},
        {1950, 10, .216, "proxy, Fujian table 4-18: October 1950, 18 per mille"}, {1951, 4, .18, "proxy, est., table 4-18: April 1951, 13.5-16.5 per mille"},
        {1952, 4, .171, "proxy, est., table 4-18: April 1952, 13.5-15 per mille"}, {1952, 6, .09, "proxy, est., table 4-18: June 1952, 6-9 per mille"},
        {1953, 10, .0954, "proxy, est., table 4-19: October 1953, 6-9.9 per mille"},
        {1954, 1, .0558, "proxy, the Shandong annals: 1 January 1954, 4.65 per mille with no quota distinction"},
        {1956, 1, .0576, "the Bank's notice, People's Daily, 4 October 1955: 4.8 per mille from January 1956"},
        {1958, 1, .0720, "table 4-19: January 1958, 6 per mille"}, {1971, 10, .0504, "table 4-20: October 1971, 6 cut to 4.2 per mille"},
        {1982, 1, .0720, "Guofa [1981] 176: the first quarter of 1982"}, {1985, 4, .0792, "Guofa [1985] 39: 1 April 1985"},
        {1988, 9, .0900, "the Bank's notice: 1 September 1988"}, {1989, 2, .1134, "the Bank's notice: 1 February 1989"},
        {1990, 4, .1008, "the Bank's table: 15 April 1990"}, {1990, 8, .0936, "the Bank's table: 21 August 1990"}, {1991, 4, .0864, "the Bank's table: 21 April 1991"},
        {1993, 5, .0936, "the Bank's table: 15 May 1993"}, {1993, 7, .1098, "the Bank's table: 11 July 1993"}, {1995, 7, .1206, "the Bank's table: 1 July 1995"},
        {1996, 5, .1098, "the Bank's table and the BIS: 1 May 1996"}, {1996, 8, .1008, "the Bank's table and the BIS: 23 August 1996"}, {1997, 10, .0864, "the BIS: October 1997"}
    };

    /** A valid table's text: a comment and January 2000 for each of the eight at 1%, so the first line of a defect added is line 10. */
    static String validTable() {
        StringBuilder s = new StringBuilder("# a comment\n");
        for (String code : WorldMoneys.EIGHT) s.append(code).append("\t2000-01\t1.00\n");
        return s.toString();
    }

    static double[][] parsed(String text) {
        PolicyRates.Table t = table(text);
        return t == null ? null : t.rate();
    }

    static PolicyRates.Table table(String text) {
        try {
            return PolicyRates.parse(new java.io.StringReader(text));
        } catch (java.io.IOException | IllegalStateException e) {
            return null;
        }
    }

    /** A table with one defect is refused: IllegalStateException, and the message says where. */
    static void refused(String defect, String text, String where) {
        String message = null;
        try {
            PolicyRates.parse(new java.io.StringReader(text));
        } catch (IllegalStateException e) {
            message = e.getMessage();
        } catch (java.io.IOException e) {
            message = "IOException " + e;
        }
        assertTrue("a table with " + defect + " is refused, naming " + where + (message == null ? ": it was read" : " (" + message.replace("/policy-rates.tsv ", "") + ")"),
                message != null && message.contains(where));
    }

    /* =====================================================================
       2. HISTORICAL REPLAYS, THEN THE RULE
       ===================================================================== */

    static void theReplay(World world) {
        out.println("--- 2. Historical: the table from February 1900 to December 2025, the rule from January 2026 ---");
        final int end = PolicyRates.MONTHS + RULED;   // December 2099 is the last month stepped
        assertTrue("the rule rules the months from January 2026 to December 2099: " + RULED + " of them", end == HISTORICAL_END);
        WorldMoneys w = world.moneys(Nations.Path.HISTORICAL, SEED);
        PolicyRates r = new PolicyRates(w);
        assertTrue("the rule rules from the moneys' month (" + w.ruleStart() + "), the table's end; the table begins with the calendar, month " + PolicyRates.TABLE_FIRST_MONTH,
                r.ruleStart() == w.ruleStart() && r.ruleStart() == PolicyRates.MONTHS && PolicyRates.TABLE_FIRST_MONTH == 0);
        boolean opening = true;
        for (String code : WorldMoneys.EIGHT) opening &= same(r.rate(code), PolicyRates.historical(code, 0)) && same(r.shadow(code), PolicyRates.historical(code, 0));
        assertTrue("month 0, the opening, stands at the table's first month for each bank and is not ruling", r.month() == 0 && !r.ruling() && opening);

        Tally replay = new Tally(), unread = new Tally(), tableMoves = new Tally(), ruled = new Tally(), reads = new Tally(), viaTheClass = new Tally(), halfLife = new Tally();
        Tally multiple = new Tally(), floor = new Tally(), near = new Tally(), notPast = new Tally();
        int[] movesTable = new int[WorldMoneys.EIGHT.size()], movesAfter = new int[WorldMoneys.EIGHT.size()];
        double[] was = ratesOf(r), shadowBefore = new double[WorldMoneys.EIGHT.size()];
        double fed1920 = Double.NaN;
        double[] jan2000Move = new double[WorldMoneys.EIGHT.size()];
        for (int t = 1; t < end; t++) {
            for (int k = 0; k < shadowBefore.length; k++) shadowBefore[k] = r.shadow(WorldMoneys.EIGHT.get(k));
            w.step(t, null);
            r.step(t);
            final int month = t;
            boolean table = t < PolicyRates.MONTHS;
            if (t == PolicyRates.MONTHS) {
                assertTrue("January 2026 is the rule's first month: ruling, and every bank has read an inflation and has a target",
                        r.ruling() && WorldMoneys.EIGHT.stream().allMatch(c -> Double.isFinite(r.target(c)) && Double.isFinite(r.inflation(c))));
            }
            if (t == at(1920, 1)) fed1920 = r.usRate();
            for (int k = 0; k < movesAfter.length; k++) {
                String code = WorldMoneys.EIGHT.get(k);
                double now = r.rate(k), shadow = r.shadow(code), change = now - was[k];
                if (t == at(2000, 1)) jan2000Move[k] = change;
                if (table) {
                    replay.see(same(now, PolicyRates.historical(code, t)) && same(shadow, PolicyRates.historical(code, t)),
                            () -> code + " in month " + month + " is " + r.rate(code) + ", the table's " + PolicyRates.historical(code, month));
                    unread.see(Double.isNaN(r.target(code)) && Double.isNaN(r.inflation(code)) && !r.ruling(), () -> code + " has a target, or is ruling, in the table's month " + month);
                    double tableChange = PolicyRates.historical(code, t) - PolicyRates.historical(code, t - 1);
                    tableMoves.see(same(change, tableChange), () -> code + " moved " + change + " in month " + month + ", the table " + tableChange);
                    if (Math.abs(change) > EXACT) movesTable[k]++;
                } else {
                    double steps = change / PolicyRates.STEP, pi = r.inflation(code), target = r.target(code);
                    final int bank = k;
                    ruled.see(r.ruling(), () -> code + " is not ruling in month " + month);
                    reads.see(Double.isFinite(pi) && Double.isFinite(target), () -> code + " has read no inflation in month " + month);
                    viaTheClass.see(same(target, PolicyRates.targetFor(bank, pi)), () -> code + " in month " + month + " has target " + target + ", targetFor gives " + PolicyRates.targetFor(bank, pi));
                    double gap = target - shadowBefore[k];
                    if (Math.abs(gap) > 1e-6) {
                        double closed = (shadow - shadowBefore[k]) / gap;
                        halfLife.see(Math.abs(Math.pow(1 - closed, PolicyRates.RULE_HALF_LIFE) - .5) <= 1e-9, () -> code + " closed " + closed + " of its gap in month " + month);
                    }
                    multiple.see(Math.abs(steps - Math.rint(steps)) * PolicyRates.STEP <= EXACT, () -> code + " moved " + change + " in month " + month);
                    floor.see(now >= PolicyRates.LOWER_BOUND - EXACT, () -> code + " stands at " + now + " in month " + month);
                    near.see(Math.abs(now - shadow) <= PolicyRates.STEP + EXACT, () -> code + " is " + now + " with its shadow at " + shadow + " in month " + month);
                    notPast.see(change > 0 ? now <= shadow + EXACT : change < 0 ? now >= shadow - EXACT : true,
                            () -> code + " moved " + change + " to " + now + " past its shadow " + shadow + " in month " + month);
                    if (Math.abs(change) > EXACT) movesAfter[k]++;
                }
                was[k] = now;
            }
        }
        tally("in every month from February 1900 to December 2025 (1 to " + (PolicyRates.MONTHS - 1) + ") every bank's rate, and its shadow with it, is the table's, exactly (on main the rule ruled 1900-1999 on the stand-in's US CPI)", replay);
        tally("...and the rule has read nothing then: no target and no inflation, not ruling", unread);
        tally("...so every month's move is the table's own move, December 1999 to January 2000 included: no bank snaps from a rule's rate to the table's", tableMoves);
        boolean noSnap = true;
        StringBuilder moves2000 = new StringBuilder();
        for (int k = 0; k < jan2000Move.length; k++) {
            String code = WorldMoneys.EIGHT.get(k);
            double own = PolicyRates.historical(code, at(2000, 1)) - PolicyRates.historical(code, at(1999, 12));
            noSnap &= same(jan2000Move[k], own);
            moves2000.append(String.format("%s %+.2f, ", code, 100 * jan2000Move[k]));
        }
        out.println("  January 2000's moves, points: " + moves2000);
        assertTrue("January 2000, where the table began until EP1b-A, moves each bank by the table's own change of that month and no more (on main each bank snapped from the rule's December 1999 rate)", noSnap);
        double fedTable1920 = PolicyRates.historical("USD", at(1920, 1));
        close("the Fed's rate in January 1920 is the New York Reserve Bank's of the table (the middle of 1920's 4.75% and 7%), not the stand-in rule's 23%", fed1920, fedTable1920, EXACT);
        tally("from January 2026 to December 2099 (" + PolicyRates.MONTHS + " to " + (end - 1) + ") the rule rules: ruling() says so", ruled);
        tally("...and every bank has read an inflation and has a target", reads);
        tally("...the target is what targetFor() gives for the inflation the bank read (its anchor nation's)", viaTheClass);
        tally("...the shadow closes the same share of its gap to the target every month, the half-life's: 0.5 after RULE_HALF_LIFE (" + PolicyRates.RULE_HALF_LIFE + ") months", halfLife);
        tally("...every change of every bank is a whole multiple of STEP (" + PolicyRates.STEP + ")", multiple);
        tally("...no rate is under LOWER_BOUND (" + PolicyRates.LOWER_BOUND + ")", floor);
        tally("...no rate is further than STEP from its shadow", near);
        tally("...and no rate moves past its shadow", notPast);
        StringBuilder moved = new StringBuilder();
        int totalTable = 0, totalAfter = 0;
        for (int k = 0; k < movesAfter.length; k++) {
            moved.append(WorldMoneys.EIGHT.get(k)).append(' ').append(movesTable[k]).append('/').append(movesAfter[k]).append(k + 1 < movesAfter.length ? ", " : "");
            totalTable += movesTable[k];
            totalAfter += movesAfter[k];
        }
        out.println("  months in which a bank moved its rate, in the table 1900-2025 / under the rule 2026-2099: " + moved);
        assertTrue("fixture: the table moved the rates (" + totalTable + " moves over the eight in its " + (PolicyRates.MONTHS - 1) + " months) and the rule did (" + totalAfter + " in the " + RULED + " after), so the replay and the steps above were tested on something",
                totalTable > 0 && totalAfter > 0);
    }

    /* =====================================================================
       3. RANDOM RUNS THE RULE FROM THE SECOND MONTH
       ===================================================================== */

    static void theRandomRule(World world) {
        out.println("--- 3. Random runs the rule from February " + Nations.FIRST_YEAR + ": the target, the Taylor weight, the half-life, one seed one path ---");
        WorldMoneys w = world.moneys(Nations.Path.RANDOM, SEED);
        PolicyRates r = new PolicyRates(w);
        boolean januaryTable = true;
        int open = PolicyRates.RANDOM_OPENING_MONTH;
        boolean notThe1900s = false;
        for (String code : WorldMoneys.EIGHT) {
            januaryTable &= same(r.rate(code), PolicyRates.historical(code, open)) && same(r.shadow(code), PolicyRates.historical(code, open));
            notThe1900s |= !same(PolicyRates.historical(code, open), PolicyRates.historical(code, 0));
        }
        assertTrue("fixture: the table's January " + Nations.FIRST_YEAR + " differs from its January " + WorldData.RANDOM_WORLD_YEAR + " (so the opening read is caused)", notThe1900s);
        assertTrue("month 0 stands at the table's January " + WorldData.RANDOM_WORLD_YEAR + " (the year whose world Random opens in), not yet ruling, and the rule's first month is February (" + r.ruleStart() + ")",
                r.month() == 0 && !r.ruling() && januaryTable && r.ruleStart() == 1 && r.ruleStart() == w.ruleStart());
        w.step(1, null);
        r.step(1);
        assertTrue("month 1 is ruled: every bank has read an inflation and has a target", r.ruling()
                && WorldMoneys.EIGHT.stream().allMatch(c -> Double.isFinite(r.target(c)) && Double.isFinite(r.inflation(c))));
        assertTrue(String.format("the Fed stood at the table's %.2f%% in the first January and a quarter-point rule has it there or one step either side in February (%s)", 100 * PolicyRates.historical("USD", open), r.usRate()),
                Math.abs(r.usRate() - PolicyRates.historical("USD", open)) <= PolicyRates.STEP + EXACT);
        assertTrue("a step out of turn is refused (the month after 1 is 2) and changes nothing", refusedStep(r, 5, ratesOf(r)));

        // One seed, one path: two builds on one seed give identical rates, month by month, for 600 months; another seed differs.
        WorldMoneys w2 = world.moneys(Nations.Path.RANDOM, SEED);
        PolicyRates twin = new PolicyRates(w2);
        w2.step(1, null);
        twin.step(1);
        WorldMoneys w3 = world.moneys(Nations.Path.RANDOM, SEED + 1);
        PolicyRates other = new PolicyRates(w3);
        w3.step(1, null);
        other.step(1);
        Tally identical = new Tally();
        boolean differs = false;
        for (int t = 2; t <= 600; t++) {
            w.step(t, null);
            r.step(t);
            w2.step(t, null);
            twin.step(t);
            w3.step(t, null);
            other.step(t);
            final int month = t;
            identical.see(Arrays.equals(r.toSaveArray(), twin.toSaveArray()), () -> "the twin differs in month " + month);
            differs |= !same(r.inflation("USD"), other.inflation("USD")) || !same(r.inflation("EUR"), other.inflation("EUR"));
        }
        tally("two builds on one seed give identical rates, shadows, targets and inflations for 600 months, bit for bit", identical);
        assertTrue("...and another seed reads another inflation path (the rule reads the nations' path, the seed's)", differs);

        // The US's real rate, counted over the seeds: the rate less the inflation it read.
        StringBuilder printed = new StringBuilder();
        boolean everySeed = true;
        double widest = 0;
        for (long seed : SEEDS) {
            WorldMoneys wm = world.moneys(Nations.Path.RANDOM, seed);
            PolicyRates pr = new PolicyRates(wm);
            double sum = 0;
            int n = 0;
            for (int t = 1; t < LONG; t++) {
                wm.step(t, null);
                pr.step(t);
                sum += pr.usRate() - pr.inflation("USD");
                n++;
            }
            double mean = sum / n;
            printed.append(String.format("%.2f%% ", 100 * mean));
            widest = Math.max(widest, Math.abs(mean - PolicyRates.neutralRealOf("USD")));
            everySeed &= Math.abs(mean - PolicyRates.neutralRealOf("USD")) <= .01;
        }
        out.println("  the US's mean real rate over " + (LONG - 1) + " months, by seed: " + printed + "(neutral " + 100 * PolicyRates.neutralRealOf("USD") + "%)");
        assertTrue(String.format("the US's mean real rate is within a point of its neutral real rate (%.2f%%) on every seed; the widest is %.2f points away",
                100 * PolicyRates.neutralRealOf("USD"), 100 * widest), everySeed);

        // The rule through the class: the target of a month is targetFor() of the inflation read; the weights are the constants'.
        WorldMoneys wr = world.moneys(Nations.Path.RANDOM, SEED);
        PolicyRates pr = new PolicyRates(wr);
        Tally viaTheClass = new Tally(), halfLife = new Tally(), bounded = new Tally();
        double minPi = Double.MAX_VALUE, maxPi = -Double.MAX_VALUE;
        for (int t = 1; t < LONG; t++) {
            double[] shadowBefore = new double[WorldMoneys.EIGHT.size()];
            for (int k = 0; k < shadowBefore.length; k++) shadowBefore[k] = pr.shadow(WorldMoneys.EIGHT.get(k));
            wr.step(t, null);
            pr.step(t);
            for (int k = 0; k < shadowBefore.length; k++) {
                String code = WorldMoneys.EIGHT.get(k);
                final int month = t, bank = k;
                double pi = pr.inflation(code), target = pr.target(code);
                minPi = Math.min(minPi, pi);
                maxPi = Math.max(maxPi, pi);
                viaTheClass.see(same(target, PolicyRates.targetFor(k, pi)), () -> code + " in month " + month + " has target " + target + ", targetFor gives " + PolicyRates.targetFor(bank, pi));
                bounded.see(target >= PolicyRates.LOWER_BOUND, () -> code + " has target " + target + " in month " + month);
                double gap = target - shadowBefore[k];
                if (Math.abs(gap) > 1e-6) {
                    double closed = (pr.shadow(code) - shadowBefore[k]) / gap;
                    halfLife.see(Math.abs(Math.pow(1 - closed, PolicyRates.RULE_HALF_LIFE) - .5) <= 1e-9, () -> code + " closed " + closed + " of its gap in month " + month);
                }
            }
        }
        out.printf("  inflation read on the seed's path, the eight over %d months: from %.1f%% to %.1f%% a year%n", LONG - 1, 100 * minPi, 100 * maxPi);
        tally("every month's target is what targetFor() gives for the inflation the bank read (step() has no other rule)", viaTheClass);
        tally("...never under LOWER_BOUND", bounded);
        tally("...and the shadow closes the same share of its gap to the target every month, and that share is the half-life's: 0.5 after RULE_HALF_LIFE (" + PolicyRates.RULE_HALF_LIFE + ") months", halfLife);

        Tally taylor = new Tally(), neutral = new Tally(), deflation = new Tally();
        for (int k = 0; k < WorldMoneys.EIGHT.size(); k++) {
            String code = WorldMoneys.EIGHT.get(k);
            double target = PolicyRates.inflationTargetOf(code), neutralReal = PolicyRates.neutralRealOf(code);
            double onTarget = PolicyRates.targetFor(k, target), overByAPoint = PolicyRates.targetFor(k, target + .01);
            taylor.see(Math.abs((overByAPoint - (target + .01)) - (onTarget - target) - PolicyRates.TAYLOR_WEIGHT * .01) <= EXACT,
                    () -> code + ": the real target rose " + ((overByAPoint - (target + .01)) - (onTarget - target)) + " for a point over its inflation target");
            neutral.see(Math.abs((onTarget - target) - neutralReal) <= EXACT, () -> code + ": with inflation on its target the real target is " + (onTarget - target));
            deflation.see(PolicyRates.targetFor(k, -.05) == PolicyRates.LOWER_BOUND, () -> code + ": in a deflation the target is " + PolicyRates.targetFor(0, -.05));
        }
        tally("a point of inflation over a bank's target raises its real target by TAYLOR_WEIGHT (" + PolicyRates.TAYLOR_WEIGHT + ") of a point, for each of the eight", taylor);
        tally("...with inflation on its target the real target is its neutral real rate", neutral);
        tally("...and in a deflation of 5% the target is LOWER_BOUND, for each of the eight", deflation);
    }

    /** A step to a month that is not the next is refused, and the rates are as they were. */
    static boolean refusedStep(PolicyRates r, int month, double[] before) {
        double[] saved = r.toSaveArray();
        boolean threw = false;
        try {
            r.step(month);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        return threw && Arrays.equals(saved, r.toSaveArray()) && Arrays.equals(before, ratesOf(r));
    }

    /* =====================================================================
       6. THE SAVE (the rates)
       ===================================================================== */

    static void theSaveOfTheRates(World world) {
        out.println("--- 6. the save: a restored state steps on as the unbroken one does; one that is not this one's is refused ---");
        for (Nations.Path path : Nations.Path.values()) for (int saveAt : path == Nations.Path.HISTORICAL ? new int[] {at(1945, 7), PolicyRates.MONTHS - 12} : new int[] {60}) {
            WorldMoneys wa = world.moneys(path, SEED), wb = world.moneys(path, SEED);
            PolicyRates unbroken = new PolicyRates(wa), restored = new PolicyRates(wb);
            run(wa, unbroken, saveAt);
            double[] saved = unbroken.toSaveArray();
            // The restored one was never stepped: wb stands at month 0, and the rule reads only the nations' price levels, which do not depend on the month it stands in.
            restored.restore(saved);
            assertTrue(path + ": a save at month " + saveAt + " is as many numbers as its header says (3 and four columns of 8), and none of them is a number that is none",
                    saved.length == 3 + 4 * 8 && Arrays.stream(saved).allMatch(Double::isFinite) && saved[0] == PolicyRates.SAVE_FORMAT && saved[1] == 8 && saved[2] == saveAt);
            assertTrue(path + ": restored, it stands in the saved month with the saved state to the bit", restored.month() == saveAt && Arrays.equals(restored.toSaveArray(), saved));
            Tally continues = new Tally();
            for (int t = saveAt + 1; t <= saveAt + 120; t++) {
                wa.step(t, null);
                unbroken.step(t);
                restored.step(t);
                final int month = t;
                continues.see(Arrays.equals(restored.toSaveArray(), unbroken.toSaveArray()), () -> "the restored one differs from the unbroken in month " + month);
            }
            tally(path + ": the restored one steps on for 120 months (" + (path != Nations.Path.HISTORICAL ? "inside the rule" : saveAt < at(2000, 1) ? "inside the table, across the own first lines of 1946 and 1948" : "across the table's end into the rule")
                    + ") as the unbroken one does, bit for bit", continues);
        }
        // A fresh one has not read an inflation yet, and saves that without a NaN; the restore gives the NaN back.
        WorldMoneys fresh = world.moneys(Nations.Path.RANDOM, SEED);
        PolicyRates r = new PolicyRates(fresh);
        double[] atStart = r.toSaveArray();
        assertTrue("a fresh one saves no number that is none (its target and inflation not read yet are not NaN in the save), and its restore gives them back as none",
                Arrays.stream(atStart).allMatch(Double::isFinite) && restoredIsUnread(world, atStart));
        run(fresh, r, 24);
        double[] state = r.toSaveArray();
        PolicyRates probe = new PolicyRates(world.moneys(Nations.Path.RANDOM, SEED));
        // Refused, and nothing changed: another format, another count of banks, a length that is not this one's, a header alone, a month that is none, a number that is none.
        double[][] bad = new double[7][];
        bad[0] = state.clone(); bad[0][0] = PolicyRates.SAVE_FORMAT + 1;
        bad[1] = state.clone(); bad[1][1] = 7;
        bad[2] = Arrays.copyOf(state, state.length - 1);
        bad[3] = Arrays.copyOf(state, state.length + 1);
        bad[4] = Arrays.copyOf(state, 2);
        bad[5] = state.clone(); bad[5][2] = -3;
        bad[6] = state.clone(); bad[6][5] = Double.NaN;
        String[] why = {"another format", "another count of banks", "one number short", "one number long", "a header alone", "a month before the first January", "a number that is none"};
        probe.restore(state);
        double[] held = probe.toSaveArray();
        for (int i = 0; i < bad.length; i++) {
            boolean threw = false;
            try {
                probe.restore(bad[i]);
            } catch (IllegalArgumentException e) {
                threw = true;
            }
            assertTrue("a save of " + why[i] + " is refused with IllegalArgumentException, and the rates are as they were", threw && Arrays.equals(probe.toSaveArray(), held));
        }
    }

    /** The unread state restores as unread: a fresh one's save, restored into another, reads NaN for a target and an inflation again. */
    static boolean restoredIsUnread(World world, double[] atStart) {
        PolicyRates other = new PolicyRates(world.moneys(Nations.Path.RANDOM, SEED));
        other.restore(atStart);
        for (String code : WorldMoneys.EIGHT) if (!Double.isNaN(other.target(code)) || !Double.isNaN(other.inflation(code))) return false;
        return Arrays.equals(other.toSaveArray(), atStart);
    }

    /* =====================================================================
       4. THE CITY READS THE US'S RATE
       ===================================================================== */

    static void theCity() {
        out.println("--- 4. the city reads the US's rate: the world's price of money, month by month ---");
        Game g = town("interest-abroad-city", false, false);
        assertTrue("fixture: a city that has not played a month has no policy rates yet, and its price of money is the constant (" + DebtManager.WORLD_BASE_RATE + ")",
                g.getPolicyRates() == null && g.getDebtManager().worldRate() == DebtManager.WORLD_BASE_RATE);
        int inStep = 0, handed = 0, differential = 0, months = 6;
        double first = Double.NaN;
        for (int m = 1; m <= months; m++) {
            play(g);
            PolicyRates p = g.getPolicyRates();
            DebtManager dm = g.getDebtManager();
            if (p != null && p.month() == WorldMoneys.monthIndex(g.getMonth())) inStep++;
            if (p != null && Double.compare(dm.worldRate(), p.usRate()) == 0) handed++;
            if (m == 1 && p != null) first = p.usRate();
            double city = dm.getPolicyRate() - g.getExpectations().getExpectedInflation();
            double us = dm.worldRate() - g.getWorldEconomy().realisedInflation();
            if (Math.abs(g.realRateDifferential() - (city - us)) <= EXACT) differential++;
        }
        PolicyRates p = g.getPolicyRates();
        DebtManager dm = g.getDebtManager();
        assertTrue("the policy rates stand in the city's month every one of " + months + " months (WorldMoneys.monthIndex(month))", inStep == months);
        assertTrue("the city's price of money is the US's policy rate every month (" + handed + " of " + months + ")", handed == months);
        assertTrue("the first month's is not the constant: the Fed stood at 5.5% (" + first + ") and not at " + DebtManager.WORLD_BASE_RATE,
                first != DebtManager.WORLD_BASE_RATE && first >= .05 && first <= .06);
        assertTrue("realRateDifferential() is the city's real rate (the dial less the expected inflation) less the US's (its policy rate less the world's realised inflation), "
                + differential + " of " + months + " months", differential == months);
        double spread = .01;
        dm.setAim(DebtManager.Aim.INFLATION);
        dm.setPegSpread(spread);
        close("the tied rate (a peg's dial) is the US's rate plus the peg spread, inside the bounds", dm.tiedRate(0), dm.worldRate() + spread, EXACT);
        close("the currency rate with no gap is the US's rate", dm.currencyRate(0), dm.worldRate(), EXACT);
        dm.setPegSpread(-1);
        close("a spread below what keeps the tied rate on the dial is clamped to the dial's floor over the US's rate (MIN_POLICY_RATE - worldRate())",
                dm.getPegSpread(), DebtManager.MIN_POLICY_RATE - dm.worldRate(), EXACT);
        close("...and the tied rate is the dial's floor", dm.tiedRate(0), DebtManager.MIN_POLICY_RATE, EXACT);
        dm.setPegSpread(9);
        close("a spread above is clamped to the dial's ceiling over the US's rate (MAX_POLICY_RATE - worldRate())", dm.getPegSpread(), DebtManager.MAX_POLICY_RATE - dm.worldRate(), EXACT);
        close("...and the tied rate is the dial's ceiling", dm.tiedRate(0), DebtManager.MAX_POLICY_RATE, EXACT);
        close("the foreign rate is the US's rate plus the country premium", dm.foreignRate(), dm.worldRate() + dm.countryPremium(), EXACT);
        close("a quote for no more foreign paper is the foreign rate", dm.quoteForeignRate(0), dm.foreignRate(), EXACT);
        close("what the city's rate stands over the world's is its short rate less the US's", dm.overTheWorld(), dm.getRate() - dm.worldRate(), EXACT);
        assertTrue("the equity's required return stays on the constant (Bank.requiredReturn(): a share's required return is a long-run figure), while the world's price of money is "
                + String.format("%.3f", dm.worldRate()), Math.abs(Bank.requiredReturn() - (DebtManager.WORLD_BASE_RATE + Equity.FOREIGN_PREMIUM) / Equity.PAYOUT) <= 1e-15
                && dm.worldRate() != DebtManager.WORLD_BASE_RATE);
        assertTrue("the history keeps the eight policy rates a point a month (policyUSD ... policyCHF), the last the rates' own to the history's rounding", historyAgrees(g, p));
        assertTrue("...and every one of them has a rule in the year book", YearBook.unruled(g.getHistorySave()).isEmpty());
    }

    static boolean historyAgrees(Game g, PolicyRates p) {
        HistorySave history = g.getHistorySave();
        for (String code : WorldMoneys.EIGHT) {
            double[] series = history.aligned(HistorySave.policyRateKey(code));
            if (series.length != history.months() || Math.abs(series[series.length - 1] - p.rate(code)) > 5e-7) return false;
        }
        return true;
    }

    /* =====================================================================
       5. NO WORLD, THE CONSTANT
       ===================================================================== */

    static void theConstant() {
        out.println("--- 5. no world, the constant: a city without the world file or quieted for the D$ pays the world 2% as it did ---");
        DebtManager bare = new DebtManager();
        assertTrue("a bare DebtManager's price of money is WORLD_BASE_RATE (" + DebtManager.WORLD_BASE_RATE + ")", bare.worldRate() == DebtManager.WORLD_BASE_RATE);
        bare.setWorldRate(.055);
        assertTrue("setWorldRate() hands it the US's rate", bare.worldRate() == .055);
        bare.setWorldRate(Double.NaN);
        assertTrue("...a rate that is no number leaves it at the constant", bare.worldRate() == DebtManager.WORLD_BASE_RATE);
        bare.setWorldRate(.055);
        bare.setWorldRate(Double.POSITIVE_INFINITY);
        assertTrue("...and an infinite one too", bare.worldRate() == DebtManager.WORLD_BASE_RATE);

        Game literals = town("interest-abroad-literals", false, true);
        boolean constant = true;
        for (int m = 1; m <= 3; m++) {
            play(literals);
            constant &= literals.getPolicyRates() == null && literals.getDebtManager().worldRate() == DebtManager.WORLD_BASE_RATE;
        }
        assertTrue("a city on the literals (no world file) has no policy rates and pays the constant, three months on", constant);

        Game quieted = town("interest-abroad-quiet", true, false);
        boolean held = true, built = true;
        for (int m = 1; m <= 3; m++) {
            play(quieted);
            PolicyRates p = quieted.getPolicyRates();
            built &= p != null && p.usRate() != DebtManager.WORLD_BASE_RATE;
            held &= quieted.getDebtManager().worldRate() == DebtManager.WORLD_BASE_RATE;
        }
        assertTrue("fixture: a city quieted for the D$ still builds and steps the policy rates, and the US's rate is not the constant", built);
        assertTrue("...and its money markets feel no world: its price of money is the constant, three months on", held);
    }

    /* =====================================================================
       6. THE SAVE (the city)
       ===================================================================== */

    static void theSaveOfTheCity() {
        out.println("--- 6. the save: a city saved and loaded has the same rates and the same price of money ---");
        Game g = town("interest-abroad-save", false, false);
        for (int m = 1; m <= 8; m++) play(g);
        // A peg spread beyond what the constant would allow, inside what the US's rate does: the load clamps it twice (before the market, then after the rate is handed) and has to keep it.
        DebtManager gdm = g.getDebtManager();
        final double spread = -(gdm.worldRate() - .005);
        gdm.setPegSpread(spread);
        assertTrue("fixture: the spread (" + spread + ") stands as set, though it is under the constant's bound (" + (DebtManager.MIN_POLICY_RATE - DebtManager.WORLD_BASE_RATE) + ")",
                gdm.getPegSpread() == spread && spread < DebtManager.MIN_POLICY_RATE - DebtManager.WORLD_BASE_RATE);
        assertTrue("saved after 8 months, to its scratch folder", g.saveGame(2, "policy").ok);
        Game back = new Game(g.getGameFiles());
        quietly(() -> back.loadGameSave(2));
        PolicyRates a = g.getPolicyRates(), b = back.getPolicyRates();
        assertTrue("the loaded city has the policy rates, in the month it was saved in, and the very same state to the bit",
                back.getLoadFailure() == null && a != null && b != null && b.month() == a.month() && Arrays.equals(a.toSaveArray(), b.toSaveArray()));
        assertTrue("...the same eight rates", b != null && Arrays.equals(ratesOf(a), ratesOf(b)));
        assertTrue("...and the same price of money (" + g.getDebtManager().worldRate() + "), though it is not saved: the load hands it",
                Double.compare(g.getDebtManager().worldRate(), back.getDebtManager().worldRate()) == 0 && back.getDebtManager().worldRate() == b.usRate());
        assertTrue("...and the peg spread the player set under the US's rate, which the constant's bound would have clamped, is as it was", back.getDebtManager().getPegSpread() == spread);
        for (int m = 1; m <= 4; m++) {
            play(g);
            play(back);
        }
        assertTrue("both play four months more and stand in the same state, the rates and the price of money to the bit",
                Arrays.equals(g.getPolicyRates().toSaveArray(), back.getPolicyRates().toSaveArray())
                        && Double.compare(g.getDebtManager().worldRate(), back.getDebtManager().worldRate()) == 0);
        assertTrue("...and the history keeps the eight policy rates the same in both",
                Arrays.equals(g.getHistorySave().aligned(HistorySave.policyRateKey("USD")), back.getHistorySave().aligned(HistorySave.policyRateKey("USD")))
                        && Arrays.equals(g.getHistorySave().aligned(HistorySave.policyRateKey("CHF")), back.getHistorySave().aligned(HistorySave.policyRateKey("CHF"))));
    }

    /* =====================================================================
       7. THE VAULT EARNS (ForeignAccounts, no world file needed)
       ===================================================================== */

    /** The cross rates the section hands: US$ per unit of the US$, euro, yen, pound, yuan, Canadian and Australian dollar and franc. */
    static final double[] CROSS = {1, 1.10, 0.0070, 1.27, 0.14, 0.73, 0.65, 1.12};

    /** A vault holding US$50, 100 euros and 10,000 yen at CROSS (bought at a rate of 2), the month booked: the fixture the earning is asked of. */
    static ForeignAccounts threeMoneys() {
        ForeignAccounts fx = new ForeignAccounts();
        fx.pinRate(2.0);
        fx.revalueVault();
        fx.setMoneyRates(CROSS);
        fx.buyReserves(50 * 2.0, "USD");
        fx.buyReserves(100 * CROSS[1] * 2.0, "EUR");
        fx.buyReserves(10_000 * CROSS[2] * 2.0, "JPY");
        fx.revalueVault();
        return fx;
    }

    /** The eight rates a section hands: the dollar's 4.8%, the euro's nothing, the yen's -0.1%, and the rest at 1%. */
    static double[] mixedRates() {
        double[] r = new double[WorldMoneys.EIGHT.size()];
        Arrays.fill(r, .01);
        r[0] = .048;
        r[1] = 0;
        r[2] = -.001;
        return r;
    }

    static void theVaultEarns() {
        out.println("--- 7. the vault earns each money's rate to the cent: balance x rate / 12 in its own units, kept in the vault ---");
        ForeignAccounts fx = threeMoneys();
        close("fixture: US$50, 100 euros and 10,000 yen are worth US$" + (50 + 110 + 70) + " at the month's cross rates", fx.getReservesUsd(), 50 + 110 + 70, 1e-9);
        assertTrue("fixture: the three balances are in their own units and nothing has been earned yet", Math.abs(fx.getHolding(0) - 50) <= 1e-9 && Math.abs(fx.getHolding(1) - 100) <= 1e-9
                && Math.abs(fx.getHolding(2) - 10_000) <= 1e-6 && fx.getVaultInterestUsd() == 0 && fx.getVaultInterestUsdLifetime() == 0 && fx.getVaultInterestDriver() == -1
                && fx.getVaultYield() == 0);

        // A new month, the euro moved: the cross move is struck first, and the interest changes nothing in it.
        double[] moved = CROSS.clone();
        moved[1] = 1.00;
        fx.setMoneyRates(moved);
        double crossBefore = fx.getLastVaultCrossUsd();
        close("fixture: the euro fell to 1.00, a cross move of -10 under 100 euros", crossBefore, -10, 1e-12);
        double usdBefore = fx.getHolding(0), eurBefore = fx.getHolding(1), jpyBefore = fx.getHolding(2);
        double[] rates = mixedRates();
        fx.earnVaultInterest(rates);
        close("the dollars grow by balance x rate / 12 (4.8%): US$50 earns 0.2", fx.getHolding(0), usdBefore + usdBefore * .048 / 12, 1e-12);
        exact("a zero rate adds nothing: the euros are exactly what they were", fx.getHolding(1), eurBefore);
        close("a negative rate takes from the balance (-0.1% on 10,000 yen is -0.8333 yen)", fx.getHolding(2), jpyBefore + jpyBefore * -.001 / 12, 1e-9);
        double wanted = usdBefore * .048 / 12 * moved[0] + eurBefore * 0 * moved[1] + jpyBefore * -.001 / 12 * moved[2];
        close("the month's US$ is the sum of the three at the month's cross rates", fx.getVaultInterestUsd(), wanted, 1e-12);
        close("...and so is the lifetime, after one month", fx.getVaultInterestUsdLifetime(), wanted, 1e-12);
        double base = usdBefore + eurBefore * moved[1] + jpyBefore * moved[2];
        close("...the vault is worth that much more in US$", fx.getReservesUsd(), base + wanted, 1e-9);
        exact("the cross move is the same before and after the interest", fx.getLastVaultCrossUsd(), crossBefore);
        assertTrue("the money that earned most (by US$, signed) is the dollar, at +0.2", fx.getVaultInterestDriver() == 0 && Math.abs(fx.getVaultInterestDriverUsd() - usdBefore * .048 / 12) <= 1e-12);
        close("the vault's yield is the interest times twelve over the US$ it was earned on (US$" + String.format("%.2f", base) + ")", fx.getVaultYield(), 12 * wanted / base, 1e-12);
        close("the interest at home is the US$ at this month's rate (2)", fx.getVaultInterest(), wanted * fx.getRate(), 1e-12);

        // The booked revaluation reads the grown vault as it would one that bought: the dollars at the rate's move plus the cross move at the last rate.
        fx.pinRate(2.5);
        fx.revalueVault();
        close("revalueVault() books V1 (r1 - r0) + cross x r0, with the interest in V1 as a purchase would be", fx.getLastVaultRevaluation(),
                fx.getReservesUsd() * (2.5 - 2.0) + crossBefore * 2.0, 1e-9);

        // A negative rate never takes a balance below zero.
        ForeignAccounts deep = threeMoneys();
        deep.setMoneyRates(CROSS);
        double[] crash = new double[WorldMoneys.EIGHT.size()];
        crash[2] = -50;
        double yenBefore = deep.getHolding(2);
        deep.earnVaultInterest(crash);
        exact("a rate of -5000% takes the yen to zero and no further", deep.getHolding(2), 0);
        close("...the interest is minus what they were worth (" + String.format("%,.0f", yenBefore) + " yen)", deep.getVaultInterestUsd(), -yenBefore * CROSS[2], 1e-12);
        assertTrue("...and the dollars and euros, on a rate of nothing, are untouched", deep.getHolding(0) == threeMoneys().getHolding(0) && deep.getHolding(1) == threeMoneys().getHolding(1));

        // A money with no rate this month earns nothing, whatever its bank pays; one whose policy rate is no number the same.
        ForeignAccounts blind = threeMoneys();
        double[] noYen = CROSS.clone();
        noYen[2] = Double.NaN;
        blind.setMoneyRates(noYen);
        assertTrue("fixture: the yen has no rate this month, the euro has", !blind.hasRate(2) && blind.hasRate(1));
        double[] pays = new double[WorldMoneys.EIGHT.size()];
        Arrays.fill(pays, .06);
        double yen = blind.getHolding(2), euros = blind.getHolding(1);
        blind.earnVaultInterest(pays);
        exact("the yen, with no rate to value them at, earn nothing at 6%", blind.getHolding(2), yen);
        close("...the euros earn their half a percent a month", blind.getHolding(1), euros * (1 + .06 / 12), 1e-12);
        ForeignAccounts nan = threeMoneys();
        nan.setMoneyRates(CROSS);
        double[] gap = new double[WorldMoneys.EIGHT.size()];
        Arrays.fill(gap, .06);
        gap[1] = Double.NaN;
        double eurs = nan.getHolding(1);
        nan.earnVaultInterest(gap);
        exact("a bank whose rate is no number pays nothing: the euros are as they were", nan.getHolding(1), eurs);
        ForeignAccounts none = threeMoneys();
        none.setMoneyRates(CROSS);
        none.earnVaultInterest(null);
        assertTrue("earnVaultInterest(null) is a month with nothing earned", none.getVaultInterestUsd() == 0 && none.getHolding(0) == threeMoneys().getHolding(0) && none.getVaultInterestDriver() == -1);

        // A month it is not called reads 0, the lifetime kept: the next hand of the rates starts the month from nothing.
        double life = fx.getVaultInterestUsdLifetime();
        fx.setMoneyRates(moved);
        assertTrue("a month the world did not hand it reads 0 (the next month's rates start it from nothing), with no driver and no yield",
                fx.getVaultInterestUsd() == 0 && fx.getVaultInterestDriver() == -1 && fx.getVaultYield() == 0 && fx.getVaultInterestDriverUsd() == 0);
        exact("...and the lifetime is kept", fx.getVaultInterestUsdLifetime(), life);
        fx.earnVaultInterest(rates);
        assertTrue("the month after earns again on the grown balances, and the lifetime is the sum of the two",
                fx.getVaultInterestUsd() > 0 && Math.abs(fx.getVaultInterestUsdLifetime() - (life + fx.getVaultInterestUsd())) <= 1e-12);

        // The save: the month's and the lifetime ride the array at slots 142 to 146; a save without them reads nothing earned.
        double[] saved = fx.toSaveArray();
        assertTrue("slots 142-146 are the month's interest, the lifetime, the driver, its US$ and the base the yield is struck on",
                same(saved[142], fx.getVaultInterestUsd()) && same(saved[143], fx.getVaultInterestUsdLifetime()) && saved[144] == fx.getVaultInterestDriver()
                        && same(saved[145], fx.getVaultInterestDriverUsd()) && saved[146] > 0);
        ForeignAccounts back = new ForeignAccounts();
        back.restore(saved);
        assertTrue("restored, every slot reads back to the bit", Arrays.equals(back.toSaveArray(), saved));
        assertTrue("...the month's interest, the lifetime, the driver and the yield as they were", same(back.getVaultInterestUsd(), fx.getVaultInterestUsd())
                && same(back.getVaultInterestUsdLifetime(), fx.getVaultInterestUsdLifetime()) && back.getVaultInterestDriver() == fx.getVaultInterestDriver()
                && same(back.getVaultInterestDriverUsd(), fx.getVaultInterestDriverUsd()) && same(back.getVaultYield(), fx.getVaultYield()));
        ForeignAccounts older = new ForeignAccounts();
        older.restore(Arrays.copyOf(saved, 142));
        assertTrue("a save from before it (142 slots) reads nothing earned, and the balances it has", older.getVaultInterestUsd() == 0 && older.getVaultInterestUsdLifetime() == 0
                && older.getVaultInterestDriver() == -1 && older.getVaultYield() == 0 && same(older.getHolding(1), fx.getHolding(1)));
        double[] bad = saved.clone();
        bad[142] = Double.NaN;
        bad[144] = 99;
        ForeignAccounts garbled = new ForeignAccounts();
        garbled.restore(bad);
        assertTrue("a slot that is no number reads 0, and a driver that is none of the eight reads -1", garbled.getVaultInterestUsd() == 0 && garbled.getVaultInterestDriver() == -1
                && garbled.getVaultInterestDriverUsd() == 0);
        back.reset();
        assertTrue("reset() clears the month's and the lifetime", back.getVaultInterestUsd() == 0 && back.getVaultInterestUsdLifetime() == 0 && back.getVaultInterestDriver() == -1);

        // A redenomination leaves the US$ figures alone and moves the one at home with the rate.
        ForeignAccounts reform = new ForeignAccounts();
        reform.restore(saved);
        double usdMonth = reform.getVaultInterestUsd(), atHome = reform.getVaultInterest();
        reform.redenominate(.01);
        exact("a redenomination leaves the month's US$ alone", reform.getVaultInterestUsd(), usdMonth);
        exact("...and the lifetime", reform.getVaultInterestUsdLifetime(), fx.getVaultInterestUsdLifetime());
        close("...while the interest at home moves with the rate, a hundredth", reform.getVaultInterest(), atHome * .01, 1e-12);
    }

    /* =====================================================================
       8. A RISK-OFF UNWINDS THE HOT MONEY AND THE CARRY BY THEIR STOCKS (CapitalFlows)
       ===================================================================== */

    /** One month of hot money at a city paying 9% against a 2% world with a point of risk, GDP as given, a risk-off at this level. */
    static void hotMonth(CapitalFlows f, int m, double gdp, double level) {
        f.setRiskOff(level);
        f.setMonth(m);
        f.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01, gdp, 1e9, 0, false, false, m);
    }

    /** Hot money settled to its target (a hundred and twenty months of calm). */
    static CapitalFlows hotSettled(double gdp) {
        CapitalFlows f = new CapitalFlows();
        for (int m = 1; m <= 120; m++) hotMonth(f, m, gdp, 0);
        return f;
    }

    /** A carry book settled to its target (a city paying 0.5% against a 2% world, a billion of headroom). */
    static CapitalFlows carrySettled(double headroom) {
        CapitalFlows f = new CapitalFlows();
        for (int m = 1; m <= 240; m++) {
            f.setRiskOff(0);
            f.carryTakeMonth(.005, DebtManager.WORLD_BASE_RATE, 0, headroom);
        }
        return f;
    }

    /** What a risk-off of this level sends home from a settled hot money at 10,000 GDP. */
    static double riskOffAt(double level) {
        CapitalFlows f = hotSettled(10_000);
        hotMonth(f, 121, 10_000, level);
        return f.getRiskOffDeparted();
    }

    static void theUnwind() {
        out.println("--- 8. a risk-off unwinds the hot money and the carry by their stocks: the dial's share of what is there, scaled by the level ---");
        // THE HOT MONEY.
        CapitalFlows twin = hotSettled(10_000), hit = hotSettled(10_000);
        assertTrue("fixture: the hot money has settled on a real stock, and the twin is the same to the bit", hit.getStock() > 1000 && Arrays.equals(twin.toSaveArray(), hit.toSaveArray()));
        double stockBefore = hit.getStock();
        double tol = 1e-9 * stockBefore;
        hotMonth(twin, 121, 10_000, 0);
        hotMonth(hit, 121, 10_000, 1);
        double share = Math.min(1, CapitalFlows.RISK_OFF_HOT_UNWIND);
        close("a risk-off of size 1 sends home the dial's share (" + CapitalFlows.RISK_OFF_HOT_UNWIND + ") of the stock the ordinary month left", hit.getRiskOffDeparted(), twin.getStock() * share, tol);
        close("...and the stock is what it left, less that", hit.getStock(), twin.getStock() - hit.getRiskOffDeparted(), tol);
        close("...inside the month's departures, on top of the twin's", hit.getDeparted(), twin.getDeparted() + hit.getRiskOffDeparted(), tol);
        close("...and the lifetime's, the arrivals untouched", hit.getLifetimeDeparted(), twin.getLifetimeDeparted() + hit.getRiskOffDeparted(), tol);
        close("...the arrivals are the twin's", hit.getArrived(), twin.getArrived(), tol);
        assertTrue("the twin, at level 0, sent nothing home", twin.getRiskOffDeparted() == 0 && twin.getRiskOffDepartedLifetime() == 0 && twin.getRiskOffMonths() == 0);
        assertTrue("...and the month is counted, once, with the lifetime the month's", hit.getRiskOffMonths() == 1 && hit.getRiskOffDepartedLifetime() == hit.getRiskOffDeparted());

        // Twice the stock unwinds twice as much; half the level, half.
        CapitalFlows big = hotSettled(20_000);
        hotMonth(big, 121, 20_000, 1);
        close("twice the stock (twice the GDP) unwinds twice as much", big.getRiskOffDeparted(), 2 * hit.getRiskOffDeparted(), tol);
        CapitalFlows half = hotSettled(10_000);
        hotMonth(half, 121, 10_000, .5);
        close("half the level (a risk-off that has faded by half) unwinds half as much of the stock", half.getRiskOffDeparted(), hit.getRiskOffDeparted() / 2, tol);
        assertTrue("...and a larger one more: the level 1.5 takes more than the level 1", riskOffAt(1.5) > riskOffAt(1));

        // A level past 1 / the dial caps the share at the whole stock.
        double wholeAt = 1 / CapitalFlows.RISK_OFF_HOT_UNWIND;
        CapitalFlows all = hotSettled(10_000), past = hotSettled(10_000);
        hotMonth(all, 121, 10_000, wholeAt);
        hotMonth(past, 121, 10_000, wholeAt * 3);
        exact("at a level of 1 / the dial the whole stock runs home", all.getStock(), 0);
        assertTrue("...and a level three times that takes no more than the whole of it (the share is capped at 1): the same, and the stock is zero",
                past.getStock() == 0 && Math.abs(past.getRiskOffDeparted() - all.getRiskOffDeparted()) <= tol);

        // Level 0, a level that is no number and a negative one are the untouched twin, to the bit.
        CapitalFlows plain = hotSettled(10_000), junk = hotSettled(10_000);
        for (int m = 121; m <= 126; m++) {
            hotMonth(plain, m, 10_000, 0);
            hotMonth(junk, m, 10_000, m % 3 == 0 ? Double.NaN : m % 3 == 1 ? -1 : Double.NEGATIVE_INFINITY);
        }
        assertTrue("a level of 0, of NaN or below zero changes nothing: every slot of the array is the untouched twin's, to the bit", Arrays.equals(plain.toSaveArray(), junk.toSaveArray()));

        // The count of months, once a month though the carry and the hot money are both in it.
        CapitalFlows counted = hotSettled(10_000);
        double lifetime = 0;
        for (int m = 121; m <= 126; m++) {
            counted.setRiskOff(m <= 123 ? 1 : 0);
            counted.carryTakeMonth(.005, DebtManager.WORLD_BASE_RATE, 0, 1e9);
            counted.setMonth(m);
            counted.takeMonth(.02, .09, DebtManager.WORLD_BASE_RATE, .01, 10_000, 1e9, 0, false, false, m);
            lifetime += counted.getRiskOffDeparted();
        }
        CapitalFlows tail = hotSettled(10_000);
        hotMonth(tail, 121, 10_000, CapitalFlows.RISK_OFF_FELT / 5);
        CapitalFlows calmTwin = hotSettled(10_000);
        hotMonth(calmTwin, 121, 10_000, 0);
        assertTrue("the tail of an old risk-off (a fifth of RISK_OFF_FELT) moves nothing and counts no month: the calm twin, to the bit",
                tail.getRiskOffDeparted() == 0 && tail.getRiskOffMonths() == 0 && Arrays.equals(tail.toSaveArray(), calmTwin.toSaveArray()));
        assertTrue("three months of risk-off, each unwinding hot money and the carry, are three months, not six (" + counted.getRiskOffMonths() + ")", counted.getRiskOffMonths() == 3);
        close("...the lifetime of what ran home is the sum of the months", counted.getRiskOffDepartedLifetime(), lifetime, tol);

        // THE CARRY.
        CapitalFlows cTwin = carrySettled(1e9), cHit = carrySettled(1e9);
        double book = cHit.getCarryStock();
        double ctol = 1e-9 * book;
        assertTrue("fixture: the carry has settled on a book, and the twin is the same to the bit", book > 1000 && Arrays.equals(cTwin.toSaveArray(), cHit.toSaveArray()));
        cTwin.setRiskOff(0);
        double twinChange = cTwin.carryTakeMonth(.005, DebtManager.WORLD_BASE_RATE, 0, 1e9);
        cHit.setRiskOff(1);
        double hitChange = cHit.carryTakeMonth(.005, DebtManager.WORLD_BASE_RATE, 0, 1e9);
        double cShare = Math.min(1, CapitalFlows.RISK_OFF_CARRY_UNWIND);
        close("a risk-off of size 1 repays the dial's share (" + CapitalFlows.RISK_OFF_CARRY_UNWIND + ") of the book the ordinary month left", cHit.getCarryRiskRepaid(), cTwin.getCarryStock() * cShare, ctol);
        close("...the book is what it left, less that", cHit.getCarryStock(), cTwin.getCarryStock() - cHit.getCarryRiskRepaid(), ctol);
        close("...inside the month's repaid, on top of the twin's", cHit.getCarryRepaid(), cTwin.getCarryRepaid() + cHit.getCarryRiskRepaid(), ctol);
        close("...and the change the month returns says so", hitChange, twinChange - cHit.getCarryRiskRepaid(), ctol);
        assertTrue("...the twin repaid none of it on the risk-off's account, and the lifetime is the month's", cTwin.getCarryRiskRepaid() == 0 && cHit.getCarryRiskRepaidLifetime() == cHit.getCarryRiskRepaid()
                && cHit.getRiskOffMonths() == 1);
        CapitalFlows cAll = carrySettled(1e9);
        cAll.setRiskOff(3 / CapitalFlows.RISK_OFF_CARRY_UNWIND);
        cAll.carryTakeMonth(.005, DebtManager.WORLD_BASE_RATE, 0, 1e9);
        exact("a level past 1 / the dial repays the whole book, no more", cAll.getCarryStock(), 0);

        // The save: the month's, the lifetimes and the count ride the array; an older array reads nothing; the level is not saved; a reform scales them.
        double[] saved = hit.toSaveArray();
        CapitalFlows read = new CapitalFlows();
        read.restore(saved);
        assertTrue("saved and restored, the hot money's month, its lifetime and the count read back to the bit", same(read.getRiskOffDeparted(), hit.getRiskOffDeparted())
                && same(read.getRiskOffDepartedLifetime(), hit.getRiskOffDepartedLifetime()) && read.getRiskOffMonths() == hit.getRiskOffMonths() && Arrays.equals(read.toSaveArray(), saved));
        double[] carrySaved = cHit.toSaveArray();
        CapitalFlows carryRead = new CapitalFlows();
        carryRead.restore(carrySaved);
        assertTrue("...and the carry's", same(carryRead.getCarryRiskRepaid(), cHit.getCarryRiskRepaid()) && same(carryRead.getCarryRiskRepaidLifetime(), cHit.getCarryRiskRepaidLifetime()));
        CapitalFlows older = new CapitalFlows();
        older.restore(Arrays.copyOf(saved, 19));
        assertTrue("an array from before it (19 slots) reads nothing unwound, and the stock it has", older.getRiskOffDeparted() == 0 && older.getRiskOffDepartedLifetime() == 0
                && older.getCarryRiskRepaid() == 0 && older.getRiskOffMonths() == 0 && same(older.getStock(), hit.getStock()));
        CapitalFlows cleared = new CapitalFlows();
        cleared.restore(saved);
        cleared.reset();
        assertTrue("reset() clears them", cleared.getRiskOffDeparted() == 0 && cleared.getRiskOffDepartedLifetime() == 0 && cleared.getCarryRiskRepaid() == 0
                && cleared.getCarryRiskRepaidLifetime() == 0 && cleared.getRiskOffMonths() == 0);
        CapitalFlows reform = new CapitalFlows();
        reform.restore(saved);
        reform.redenominate(.01);
        close("a reform scales what ran home (a hundredth) and not the months", reform.getRiskOffDeparted(), hit.getRiskOffDeparted() * .01, 1e-12);
        assertTrue("...the lifetime too, the count left alone", Math.abs(reform.getRiskOffDepartedLifetime() - hit.getRiskOffDepartedLifetime() * .01) <= 1e-12
                && reform.getRiskOffMonths() == hit.getRiskOffMonths());
    }

    /* =====================================================================
       9. IN A CITY: THE VAULT EARNS, MONEY RUNS HOME, THE AUDIT CLOSES
       ===================================================================== */

    /** The dial the hot-money city is put at: well over the US's rate in any year, so the spread is there. */
    static final double HOT_DIAL = .15;

    /** A town with banks to take hot money into, as CapitalFlowCheck's city has them. */
    static Game hotTown(String label, boolean quietForTheD) {
        Game city = town(label, quietForTheD, false);
        quietly(() -> {
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.buildStack(ForeignCheck.template(city, "Commercial Bank"), 3, false);
            city.buildStack(ForeignCheck.template(city, "Paved Road"), 30, false);
        });
        return city;
    }

    /** The share of the hot money's target the city is set to hold before a risk-off: under it, so the month's arrivals go on beside the risk-off (XI1's case for the audit's net law). */
    static final double HOT_STOCK_SHARE = .5;

    /** The slot of the world's risk-off level in WorldMoneys.toSaveArray(): after its four header numbers, the month, whether it is opened and the dollar cycle. */
    static final int RISK_OFF_SLOT = 7;

    /**
     * The city's hot money set by name (CapitalFlows.placeArrivalForTest / setStockForTest, as CurrencyRegimeCheck.placeHotMoney places it) to this stock, and the bank
     * that funds it moved as Game moves it when a month's stock changes: cash in or out, and the deposits told the stock. Returns the stock it now holds.
     */
    static double setHotStock(Game g, double stock) {
        CapitalFlows hot = g.getCapitalFlows();
        double move = stock - hot.getStock();
        if (move > 0) {
            hot.placeArrivalForTest(move);
            g.getBank().receiveHotMoney(move);
        } else if (move < 0) {
            hot.setStockForTest(stock);
            g.getBank().returnHotMoney(-move);
        }
        g.getBank().setForeignDeposits(hot.getStock());
        return hot.getStock();
    }

    /** The world calm: its risk-off level put to nothing through its own save array, as a load puts a state back (what the draws left of an earlier one is gone). */
    static void calmTheWorld(WorldMoneys w) {
        double[] saved = w.toSaveArray();
        assertTrue("fixture: RISK_OFF_SLOT holds the world's risk-off level (" + saved[RISK_OFF_SLOT] + " against " + w.riskOff() + ")", same(saved[RISK_OFF_SLOT], w.riskOff()));
        saved[RISK_OFF_SLOT] = 0;
        w.restore(saved);
    }

    /** One month of a city with what it printed captured. */
    static String playCaptured(Game city) {
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        PrintStream was = System.out;
        System.setOut(new PrintStream(bytes, true, java.nio.charset.StandardCharsets.UTF_8));
        try {
            city.simulateMonths(1);
        } finally {
            System.setOut(was);
        }
        return bytes.toString(java.nio.charset.StandardCharsets.UTF_8);
    }

    static void inACity() {
        out.println("--- 9. in a city: the vault earns each bank's rate every month, a risk-off sends hot money home, and the month's money audit closes ---");
        Game g = hotTown("interest-abroad-earn", false);
        ForeignAccounts fx = g.getForeignAccounts();
        DebtManager dm = g.getDebtManager();
        // The condition: hot money comes for a city paying well over the world, with the dial in the player's hand.
        dm.setAutopilot(false);
        dm.setPolicyRate(HOT_DIAL);
        for (int m = 1; m <= 2; m++) play(g);
        // Synthetic chosen shares put every earning money in the fixture, with no gold.
        fx.setChosenShares(new double[] {.4, .3, .1, .1, .05, .025, .015, .01, 0});
        fx.setReserveMix(ForeignAccounts.Mix.CHOSEN);
        double spend = g.getCash() / 10;
        g.buyForeignCurrency(spend);
        out.printf("   the purchase is %.2f years of the town's output (INTERVENTION_LINEAR %.2f: past it XI1's bound reads it)%n",
                fx.yearsOfOutput(spend), ForeignAccounts.INTERVENTION_LINEAR);
        int held = 0;
        for (int k = 0; k < WorldMoneys.EIGHT.size(); k++) if (fx.getHolding(k) > 0) held++;
        assertTrue("fixture: a purchase by the synthetic chosen mix puts a balance in each of the eight (" + held + ") and none in gold, whose chosen share is zero",
                held == WorldMoneys.EIGHT.size() && fx.getHolding(ForeignAccounts.GOLD) == 0);

        int months = 24, earned = 0, positive = 0;
        double worst = 0, lifetime = fx.getVaultInterestUsdLifetime(), yield = 0;
        Tally each = new Tally();
        for (int m = 1; m <= months; m++) {
            double[] before = new double[WorldMoneys.EIGHT.size()];   // the eight: gold earns nothing and has no policy rate
            for (int k = 0; k < before.length; k++) before[k] = fx.getHolding(k);
            play(g);
            PolicyRates p = g.getPolicyRates();
            double expected = 0, base = 0;
            for (int k = 0; k < before.length; k++) {
                expected += before[k] * p.rate(k) / 12 * fx.getMoneyUsd(k);
                base += before[k] * fx.getMoneyUsd(k);
            }
            final double want = expected;
            final int month = m;
            each.see(Math.abs(fx.getVaultInterestUsd() - want) <= 1e-9 * Math.max(1, Math.abs(want)), () -> "month " + month + ": the vault earned " + fx.getVaultInterestUsd() + ", the eight rates say " + want);
            if (fx.getVaultInterestUsd() != 0) earned++;
            if (fx.getVaultInterestUsd() > 0) positive++;
            lifetime += fx.getVaultInterestUsd();
            yield = base > 0 ? 12 * expected / base : 0;
            worst = Math.max(worst, Math.abs(g.getLastMoneyAudit().relative()));
        }
        tally("the vault's interest each month is the sum over the eight of the balance before x that bank's rate / 12 at the month's cross rates, " + months + " months", each);
        assertTrue("...it earned in every one (" + earned + " of " + months + ", " + positive + " of them a gain) and the lifetime is their sum",
                earned == months && Math.abs(fx.getVaultInterestUsdLifetime() - lifetime) <= 1e-9 * Math.abs(lifetime));
        close("...the yield is the interest times twelve over the US$ it was earned on", fx.getVaultYield(), yield, 1e-9);
        assertTrue("...and the audit closed every month of it (worst residual " + String.format("%.2e", worst) + ")", worst < 1e-9);

        // The hot money the risk-off unwinds is set on the city, a share of the target the dial draws it toward, and the world calmed: the reading is the fixture's.
        CapitalFlows hot = g.getCapitalFlows();
        double playedStock = hot.getStock(), setStock = HOT_STOCK_SHARE * hot.getTarget(), playedLevel = g.getWorldMoneys().riskOff();
        setHotStock(g, setStock);
        calmTheWorld(g.getWorldMoneys());
        double stockNow = hot.getStock();
        out.printf("   after %d months at a %.0f%% dial: the played stock D$%,.0fk, the target D$%,.0fk (a %.2f-point spread), set to %.0f%% of it, D$%,.0fk; the carry D$%,.0fk, the world's risk-off %.2f (the path's %.2f)%n",
                months + 2, HOT_DIAL * 100, playedStock, hot.getTarget(), hot.getSpread() * 100, HOT_STOCK_SHARE * 100, stockNow, hot.getCarryStock(), g.getWorldMoneys().riskOff(), playedLevel);
        assertTrue("fixture: the city holds hot money to unwind (D$" + String.format("%,.0fk", stockNow) + ") and the world is calm",
                stockNow == setStock && stockNow * (1 - CapitalFlows.RISK_OFF_HOT_UNWIND) > CapitalFlows.MIN_STOCK && g.getBank().getForeignDeposits() == stockNow && g.getWorldMoneys().riskOff() == 0);

        // A risk-off of size one starts at the next step.
        g.getWorldMoneys().forceRiskOff(1);
        String log = playCaptured(g);
        double level = g.getWorldMoneys().riskOff(), ranHome = hot.getRiskOffDeparted();
        assertTrue("the world is in a risk-off of at least the size forced (" + String.format("%.2f", level) + ")", level >= 1 - 1e-9 && g.getWorldMoneys().riskOffStarted());
        close("...and of no more, the calm world having none of its own left", level, 1, 1e-9);
        assertTrue("the hot money's risk-off departure the month is over zero (D$" + String.format("%,.1fk", ranHome) + ")", ranHome > 0);
        close("...the share of the stock it took is the dial times the level (capped at the whole): " + CapitalFlows.RISK_OFF_HOT_UNWIND + " x " + String.format("%.2f", level),
                ranHome / (hot.getStock() + ranHome), Math.min(1, CapitalFlows.RISK_OFF_HOT_UNWIND * level), 1e-9);
        assertTrue("...inside the month's departures", hot.getDeparted() >= ranHome - 1e-9);
        assertTrue("...and the stock under its target, the month's arrivals go on beside the risk-off (D$" + String.format("%,.1fk", hot.getArrived()) + " came)", hot.getArrived() > 0);
        MoneyAudit.Result audit = g.getLastMoneyAudit();
        // The audit sees the hot money's NET move: Game books the stock's change (bank.returnHotMoney / receiveHotMoney), so in a
        // month whose arrivals go on beside the risk-off it declares what left less what came. XI1: this read the gross departure,
        // which held only while the linear rule collapsed this town's D$ after the fixture's purchase (financial out D$432,860k
        // against D$4.3k run home); under the bound the hot money still arrives that month (the stock under its target).
        double netOut = hot.getDeparted() - hot.getArrived();
        assertTrue("...the audit saw the month's hot money cross the edge, net of what still came (" + String.format("D$%,.1fk %s; financial out D$%,.1fk, in D$%,.1fk",
                        Math.abs(netOut), netOut >= 0 ? "out" : "in", audit.financialOut, audit.financialIn) + ") and the month closed (residual " + String.format("%.2e", audit.relative()) + ")",
                (netOut >= 0 ? audit.financialOut >= netOut - 1e-6 : audit.financialIn >= -netOut - 1e-6) && Math.abs(audit.relative()) < 1e-9);
        close("...the bank's foreign deposits are the stock that is left", g.getBank().getForeignDeposits(), hot.getStock(), 1e-9);
        assertTrue("...and the log says money ran home", log.contains("Money ran home:") && log.contains("of hot money left"));
        assertTrue("the risk-off is counted, with the lifetime", hot.getRiskOffMonths() >= 1 && hot.getRiskOffDepartedLifetime() >= ranHome);
        // The months after, the risk-off fades by half in three months and takes less; the audit still closes.
        double levelAfter = 0, worstAfter = 0;
        for (int m = 1; m <= 4; m++) {
            play(g);
            worstAfter = Math.max(worstAfter, Math.abs(g.getLastMoneyAudit().relative()));
            if (m == 1) levelAfter = g.getWorldMoneys().riskOff();
        }
        assertTrue("the month after the level has faded (" + String.format("%.2f", levelAfter) + " from " + String.format("%.2f", level) + ")", levelAfter < level);
        assertTrue("...four more months, and every one's audit closed (worst " + String.format("%.2e", worstAfter) + ")", worstAfter < 1e-9);

        // A city quieted for the D$ earns nothing and unwinds nothing, though its own moneys are in a risk-off and it holds hot money.
        Game q = hotTown("interest-abroad-quiet-earn", true);
        DebtManager qdm = q.getDebtManager();
        qdm.setAutopilot(false);
        qdm.setPolicyRate(HOT_DIAL);
        for (int m = 1; m <= months; m++) play(q);
        CapitalFlows qHot = q.getCapitalFlows();
        double qSet = HOT_STOCK_SHARE * qHot.getTarget();
        setHotStock(q, qSet);
        assertTrue("fixture: the quieted city's hot money is set to the same share of its target (D$" + String.format("%,.0fk", qHot.getStock()) + ")",
                qHot.getStock() == qSet && qSet * (1 - CapitalFlows.RISK_OFF_HOT_UNWIND) > CapitalFlows.MIN_STOCK && q.getBank().getForeignDeposits() == qSet);
        q.getWorldMoneys().forceRiskOff(1);
        play(q);
        assertTrue("fixture: the quieted city holds hot money (D$" + String.format("%,.0fk", qHot.getStock()) + ") and its own moneys are in a risk-off (" + String.format("%.2f", q.getWorldMoneys().riskOff()) + ")",
                qHot.getStock() > CapitalFlows.MIN_STOCK && q.getWorldMoneys().riskOff() >= 1 - 1e-9);
        ForeignAccounts qFx = q.getForeignAccounts();
        assertTrue("the quieted city's vault earned nothing, month or lifetime", qFx.getVaultInterestUsd() == 0 && qFx.getVaultInterestUsdLifetime() == 0 && qFx.getVaultYield() == 0);
        assertTrue("...and the risk-off unwound none of its hot money or its carry", qHot.getRiskOffDeparted() == 0 && qHot.getRiskOffDepartedLifetime() == 0 && qHot.getCarryRiskRepaidLifetime() == 0
                && qHot.getRiskOffMonths() == 0);

        // A city on the literals has no policy rates and nothing to earn.
        Game lit = town("interest-abroad-literal-earn", false, true);
        for (int m = 1; m <= 3; m++) play(lit);
        assertTrue("a city on the literals (no world, no policy rates) earns nothing and unwinds nothing",
                lit.getForeignAccounts().getVaultInterestUsd() == 0 && lit.getForeignAccounts().getVaultInterestUsdLifetime() == 0 && lit.getCapitalFlows().getRiskOffMonths() == 0);

        // A save carries the lot: the loaded city continues bit for bit and does not earn the saved month twice.
        double[] savedFx = fx.toSaveArray(), savedHot = hot.toSaveArray();
        assertTrue("saved, to its scratch folder", g.saveGame(2, "earned").ok);
        Game back = new Game(g.getGameFiles());
        quietly(() -> back.loadGameSave(2));
        assertTrue("the loaded city has the vault's balances and what it earned, to the bit, so the saved month is not earned a second time", back.getLoadFailure() == null
                && Arrays.equals(back.getForeignAccounts().toSaveArray(), savedFx));
        assertTrue("...and the hot money's unwinding as it was", Arrays.equals(back.getCapitalFlows().toSaveArray(), savedHot));
        for (int m = 1; m <= 3; m++) {
            play(g);
            play(back);
        }
        assertTrue("both play three months more and stand in the same state, the vault and the hot money to the bit",
                Arrays.equals(g.getForeignAccounts().toSaveArray(), back.getForeignAccounts().toSaveArray()) && Arrays.equals(g.getCapitalFlows().toSaveArray(), back.getCapitalFlows().toSaveArray()));
        out.printf("   the vault earned US$%,.0fk over %d months (a %.2f%% yield now); %d risk-off month(s) sent D$%,.0fk of hot money home%n", g.getForeignAccounts().getVaultInterestUsdLifetime(),
                months + 8, g.getForeignAccounts().getVaultYield() * 100, g.getCapitalFlows().getRiskOffMonths(), g.getCapitalFlows().getRiskOffDepartedLifetime());
    }
}
