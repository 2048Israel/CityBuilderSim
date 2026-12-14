package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

/**
 * The two US dollars (batch WN4, D29; spec-nations 10 item 29, spec-exchange-rates 3.9): the in-game US$ inflating on the US's path, and the real US$ of
 * 2015 the city's real GDP and a rate are shown in, for comparison only.
 *
 * WHY. The dollar's prices were a seeded walk around a mean the founding screen's five chips set, pulled back to a flat trend: a US that inflated by one
 * rule and a dollar that inflated by another. Where the city has the nations' moneys the world's price level is now the US's own, month by month, and
 * the three comparison figures are made of it; a harness holds the level to the nations' path computed another way, the walk to the walk it always was,
 * and each figure to the arithmetic it is defined by - a fixture that causes the condition, not the model's own number read back.
 *
 * What this has to prove:
 *   1. THE DOLLAR IS THE US'S (the full file): on Random and on Historical, 37 months of a city, the world's price level equals the US's price level
 *      over its first January's level (the calendar's), computed from Nations' Januaries, to 1e-12 every month; the headline rate is this year's pace; the ring's realised
 *      inflation is the level over the level a year ago; on Historical the Januaries equal the file's US CPI over 2000's; a pinned world holds; a
 *      saved and loaded city follows the path again.
 *   2. NO FILE, THE WALK (the literals): a city on the literals has the walk, its level the bare WorldEconomy's over the same months, to the bit.
 *   3. D$ PER 2015 US$ is the rate times the level over the bridge (RealDollar.BRIDGE, EP1: the 2015 CPI over the founding year's, a founding US$ being
 *      that many 2015 ones), and the rate over the bridge at founding.
 *   4. REAL GDP IN 2015 US$ is the GDP over the index over the founding's rate, times the bridge.
 *   5. THE REAL EFFECTIVE RATE: 100 at founding; the city's prices up 10% and nothing else moving reads 110; a partner's money 10% dearer against the
 *      US$ with half the weight reads 100 x 1.1^-.5; the US alone with no trade; the weights are shares. And (WN5b, which names the partners on the Trade
 *      screen): a town with no trade weighs no partner to name; with a finished year's trade the partners it weighs are named in nation order with
 *      their shares (Game.realEffectivePartners()), the rate is made of exactly those partners to the bit, and a money that never changed is weighed at
 *      its rate in the first January, else the file's first-year figure (how many nations take the fallback is counted, not assumed).
 *   6. THE SHOCK (WorldEconomy.shockLevel(), the ensemble's import shock): on the path it is a factor the next month keeps, saved, and permanent; on the
 *      walk it is the level times the size, which the pull then takes back, and what the old save-and-restore door did.
 *   7. A CHANGE OF MONEY (WN6; pending row WN5-R): a nation that changed money since the first January (found in the file, in the Random town and in a
 *      Historical one carried past a euro) is chained - RealDollar.moneyChain is [rate then / rate now] x [the US's prices then / now] x [its prices now /
 *      then] for the year it changed - so that its real rate is held across the year; the town's real effective rate with trade on it alone is the chained
 *      reading and not the old one; a nation that never changed reads as it did, to the bit. A partner is weighed in the money it is on in the
 *      month (EP1b-A's review, delta 3): Ecuador in the sucre with 1999's chain in March 2000, in the US$ with 2000's from September.
 *   8. THE HAND-OVER (MW1, WN4-W): a world saved on the US's path and loaded without the file walks on with its trend starting at the level it is handed,
 *      not at 1 - so it is not pulled back toward 1 (the pre-MW1 walk is built from the same array and falls short of it); a world that never had a path,
 *      and an older save's array, are as they were; a real city saved on the path and loaded on the literals does the same.
 */
public class RealDollarCheck {

    static int fails = 0;
    static final PrintStream out = System.out;
    static final PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());

    /** The path seed the cities are founded on. */
    static final long SEED = 20_261_031L;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-130s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** A figure the arithmetic gives, judged to a tolerance. */
    static void close(String label, double got, double want, double tol) {
        assertTrue(String.format("%s: %.12f against %.12f", label, got, want), Math.abs(got - want) <= tol);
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

    static void quietly(Runnable work) {
        PrintStream was = System.out;
        System.setOut(quiet);
        try { work.run(); } finally { System.setOut(was); }
    }

    static void play(Game city) { quietly(() -> city.simulateMonths(1)); }

    /** A trading town on a founding, as WorldMoneysCheck builds it, on a scratch folder; the world's file as named. */
    static Game town(String label, Founding founding) {
        Game city = new Game(GameFiles.scratch(label), founding);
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

    static boolean same(double a, double b) { return Double.doubleToLongBits(a) == Double.doubleToLongBits(b); }

    public static void main(String[] args) {
        long start = System.nanoTime();
        theDollarIsTheUs();
        noFileTheWalk();
        dollarsPer2015Usd();
        realGdp();
        realEffectiveRate();
        theShock();
        changeOfMoney();
        walkOnFromThePath();
        out.printf("%nRealDollarCheck took %.1f s%n", (System.nanoTime() - start) / 1e9);
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ----------------------------------------------------------------- 1 */

    /** The US's price level in month t over its first January's level, computed here from Nations' Januaries, log-linear between them. */
    static double usLevel(Nations nations, int usa, int t) {
        int year = Nations.FIRST_YEAR + t / 12;
        double f = (t % 12) / 12.0;
        double l0 = Math.log(nations.year(usa, Nations.FIRST_YEAR).priceLevel());
        double a = Math.log(nations.year(usa, year).priceLevel()), b = Math.log(nations.year(usa, year + 1).priceLevel());
        return Math.exp(a + f * (b - a) - l0);
    }

    /** The US's inflation in the year of month t: January over January, less one. */
    static double usPace(Nations nations, int usa, int t) {
        int year = Nations.FIRST_YEAR + t / 12;
        return nations.year(usa, year + 1).priceLevel() / nations.year(usa, year).priceLevel() - 1;
    }

    static void theDollarIsTheUs() {
        out.println("--- 1. the in-game US$ is the US's: its prices follow the nations' path ---");
        Path file = WorldData.locate();
        if (file == null) {
            out.println("  world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>) nor at " + WorldData.DATA_FILE + ": this section did not run");
            return;
        }
        for (Nations.Path path : Nations.Path.values()) {
            Game g = town("realdollar-" + path, Founding.defaults().withPath(path, SEED));
            assertTrue(path + ": a city founded at the default mean, before its first month, is on the walk's level 1 and has no path yet",
                    g.getWorldEconomy().getPriceLevel() == 1 && !g.getWorldEconomy().isOnUsPath()
                            && g.getWorldEconomy().getMeanInflation() == WorldEconomy.DEFAULT_MEAN_INFLATION);
            Tally level = new Tally(), pace = new Tally(), ring = new Tally(), januaries = new Tally(), onPath = new Tally();
            Nations nations = null;
            int usa = 0;
            Game back = null;
            Tally loaded = new Tally();
            double last = 1;
            for (int m = 1; m <= 37; m++) {
                play(g);
                WorldEconomy w = g.getWorldEconomy();
                WorldMoneys moneys = g.getWorldMoneys();
                onPath.see(moneys != null && w.isOnUsPath(), () -> "month " + g.getMonth());
                if (moneys == null) continue;
                if (nations == null) {
                    nations = g.getNations();
                    usa = moneys.usNation();
                }
                int t = moneys.month();
                final int mt = t;
                double want = usLevel(nations, usa, t);
                level.see(Math.abs(w.getPriceLevel() - want) <= 1e-12, () -> String.format("month %d: %.15f against %.15f", mt, w.getPriceLevel(), want));
                double wantPace = usPace(nations, usa, t);
                pace.see(Math.abs(w.getInflation() - wantPace) <= 1e-12, () -> String.format("month %d: %.15f against %.15f", mt, w.getInflation(), wantPace));
                if (m >= 13) {
                    double year = want / usLevel(nations, usa, t - 12) - 1;
                    ring.see(Math.abs(w.realisedInflation() - year) <= 1e-12, () -> String.format("month %d: %.15f against %.15f", mt, w.realisedInflation(), year));
                }
                if (path == Nations.Path.HISTORICAL && t % 12 == 0 && t > 0) {
                    double cpi = nations.year(usa, Nations.FIRST_YEAR + t / 12).priceLevel() / nations.year(usa, Nations.FIRST_YEAR).priceLevel();
                    januaries.see(Math.abs(w.getPriceLevel() - cpi) <= 1e-12, () -> String.format("January of month %d: %.15f against the file's %.15f", mt, w.getPriceLevel(), cpi));
                }
                last = w.getPriceLevel();
                if (m == 13) {
                    assertTrue(path + ": saved after 13 months, to its scratch folder", g.saveGame(2, "the dollar").ok);
                    back = new Game(g.getGameFiles());
                    Game loading = back;
                    quietly(() -> loading.loadGameSave(2));
                } else if (m > 13 && back != null) {
                    play(back);
                    WorldEconomy bw = back.getWorldEconomy();
                    loaded.see(back.getWorldMoneys() != null && bw.isOnUsPath() && same(bw.getPriceLevel(), w.getPriceLevel())
                            && same(bw.getInflation(), w.getInflation()), () -> "month " + g.getMonth());
                }
            }
            tally(path + ": the world's price level is the US's over its first January's level, from Nations' Januaries, every month (1e-12)", level);
            tally(path + ": ...it is on the path in every month, with the moneys built before the level was struck", onPath);
            tally(path + ": ...the headline rate is this year's pace, P_US(y+1) over P_US(y), less one", pace);
            tally(path + ": ...the realised inflation is the level over the level a year ago", ring);
            if (path == Nations.Path.HISTORICAL) tally("Historical: the Januaries are the file's US CPI over 2000's", januaries);
            tally(path + ": the city loaded after 13 months follows the path again, level and rate to the bit, 24 months on", loaded);
            out.printf("   %s: after 37 months the US$'s prices stand at %.4f of founding's (%.2f%% a year)%n", path, last, 100 * (Math.pow(last, 12.0 / 37) - 1));
            assertTrue(path + ": ...and no shock has touched it (the factor is 1)", g.getWorldEconomy().getLevelFactor() == 1);
        }
        Game pinned = new Game(GameFiles.scratch("realdollar-pinned"), Founding.defaults());
        quietly(() -> {
            pinned.run();
            pinned.getWorldEconomy().pin();
            pinned.simulateMonths(14);
        });
        assertTrue("a pinned world holds still on the path: 14 months, level 1 to the bit, the path handed all the same",
                pinned.getWorldEconomy().getPriceLevel() == 1 && pinned.getWorldEconomy().isOnUsPath());
    }

    /* ----------------------------------------------------------------- 2 */

    static void noFileTheWalk() {
        out.println("--- 2. no world file, the walk: a city on the literals walks as WorldEconomy always did ---");
        Game g = new Game(GameFiles.scratch("realdollar-literals"), Founding.defaults());
        g.playOnLiterals();
        quietly(g::run);
        WorldEconomy bare = new WorldEconomy();
        Tally level = new Tally(), rate = new Tally();
        for (int m = 1; m <= 36; m++) {
            play(g);
            bare.advanceMonth(g.getMonth());
            WorldEconomy w = g.getWorldEconomy();
            final int month = g.getMonth();
            level.see(same(w.getPriceLevel(), bare.getPriceLevel()), () -> String.format("month %d: %.15f against the bare world's %.15f", month, w.getPriceLevel(), bare.getPriceLevel()));
            rate.see(same(w.getInflation(), bare.getInflation()) && same(w.realisedInflation(), bare.realisedInflation()), () -> "month " + month);
        }
        tally("the city's level is the bare WorldEconomy's at the default mean over the same months, to the bit", level);
        tally("...and so are its headline and its realised inflation", rate);
        assertTrue("...with no world's moneys and no path: the dollar is the walk", g.getWorldMoneys() == null && !g.getWorldEconomy().isOnUsPath());
        assertTrue("...and the walk's mean is the default's, which nothing offers a choice of now",
                g.getWorldEconomy().getMeanInflation() == WorldEconomy.DEFAULT_MEAN_INFLATION && g.getFounding().getMeanInflation() == WorldEconomy.DEFAULT_MEAN_INFLATION);
    }

    /* ----------------------------------------------------------------- 3 */

    static void dollarsPer2015Usd() {
        out.println("--- 3. D$ per 2015 US$ is the rate times the US$'s prices since founding, over the bridge ---");
        close("a fixture: at 1.25 D$ a US$ and prices 1.6 times founding's, a real 2015 US$ costs 2 D$ of founding's dollars: 2 over the bridge", RealDollar.dollarsPer2015Usd(1.25, 1.6), 2.0 / RealDollar.BRIDGE, 1e-12);
        close("...at founding (level 1) it is the rate over the bridge", RealDollar.dollarsPer2015Usd(ForeignAccounts.OPENING_RATE, 1), ForeignAccounts.OPENING_RATE / RealDollar.BRIDGE, 0);
        assertTrue("...and NaN for a rate or a level that is not a positive number",
                Double.isNaN(RealDollar.dollarsPer2015Usd(0, 1)) && Double.isNaN(RealDollar.dollarsPer2015Usd(1, -1)) && Double.isNaN(RealDollar.dollarsPer2015Usd(Double.NaN, 1)));
        Game g = new Game(GameFiles.scratch("realdollar-dollars"), Founding.defaults());
        quietly(g::run);
        assertTrue("a city founds at ForeignAccounts.OPENING_RATE (" + ForeignAccounts.OPENING_RATE + "), the founding's rate the figures count from",
                g.getForeignAccounts().getRate() == ForeignAccounts.OPENING_RATE);
        assertTrue("...so at founding the D$ per 2015 US$ is that rate over the bridge", g.dollarsPer2015Usd() == ForeignAccounts.OPENING_RATE / RealDollar.BRIDGE);
        quietly(() -> g.simulateMonths(24));
        close("after 24 months it is the foreign accounts' rate times the world's level, over the bridge", g.dollarsPer2015Usd(),
                g.getForeignAccounts().getRate() * g.getWorldEconomy().getPriceLevel() / RealDollar.BRIDGE, 1e-12);
        assertTrue("...a number the city's prices moved (the level is no longer 1)", g.getWorldEconomy().getPriceLevel() != 1);
    }

    /* ----------------------------------------------------------------- 4 */

    static void realGdp() {
        out.println("--- 4. real GDP in 2015 US$ is the GDP over the price index over the founding's rate, times the bridge ---");
        close("a fixture: D$120M a month at an index of 1.2 and a founding rate of 1 is 100M founding US$, 100M times the bridge in real 2015 US$", RealDollar.realGdp2015Usd(120e6, 1.2, 1), 100e6 * RealDollar.BRIDGE, 1e-6 * RealDollar.BRIDGE);
        close("...at a founding rate of 2 D$ a US$, 50M times the bridge", RealDollar.realGdp2015Usd(120e6, 1.2, 2), 50e6 * RealDollar.BRIDGE, 1e-6 * RealDollar.BRIDGE);
        close("...at an index of 1 and OPENING_RATE it is the GDP times the bridge", RealDollar.realGdp2015Usd(7e6, 1, ForeignAccounts.OPENING_RATE), 7e6 / ForeignAccounts.OPENING_RATE * RealDollar.BRIDGE, 1e-9 * RealDollar.BRIDGE);
        assertTrue("...and NaN for an index or a rate that is not positive",
                Double.isNaN(RealDollar.realGdp2015Usd(1, 0, 1)) && Double.isNaN(RealDollar.realGdp2015Usd(1, 1, 0)) && Double.isNaN(RealDollar.realGdp2015Usd(Double.NaN, 1, 1)));
        Game g = town("realdollar-gdp", Founding.defaults());
        quietly(() -> g.simulateMonths(24));
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double want = na.getGdp() / g.getPriceIndex().getIndex() / ForeignAccounts.OPENING_RATE * RealDollar.BRIDGE;
        assertTrue(String.format("a town that has earned for 24 months: GDP D$%,.0f over the index %.4f is the getter's %,.0f", na.getGdp(), g.getPriceIndex().getIndex(), g.realGdp2015Usd()),
                na.getGdp() > 0 && g.getDenomination().getUnit() == 1 && Math.abs(g.realGdp2015Usd() - want) <= 1e-9 * Math.abs(want));
    }

    /* ----------------------------------------------------------------- 5 */

    static void realEffectiveRate() {
        out.println("--- 5. the real effective rate: 100 at founding, the BIS's way ---");
        double r0 = ForeignAccounts.OPENING_RATE;
        close("a fixture: at founding (the rate, the prices and the partners' moneys where they were) it reads 100",
                RealDollar.realEffectiveRate(r0, r0, 1, List.of(new RealDollar.Partner(.6, 1, 1, 1), new RealDollar.Partner(.4, 150, 150, 1))), 100, 1e-12);
        close("the city's prices rise 10% and nothing else moves: 110", RealDollar.realEffectiveRate(r0, r0, 1.1, RealDollar.usAlone(1)), 110, 1e-9);
        close("...against partners alike, whatever their weights", RealDollar.realEffectiveRate(r0, r0, 1.1,
                List.of(new RealDollar.Partner(.3, 1, 1, 1), new RealDollar.Partner(.7, 8, 8, 1))), 110, 1e-9);
        close("the D$ falls 10% against the US$ (the rate up by 1/.9) and nothing else moves: 90", RealDollar.realEffectiveRate(r0 / .9, r0, 1, RealDollar.usAlone(1)), 90, 1e-9);
        close("a partner's money rises 10% against the US$ (its units a US$ down by 1.1) with half the weight, the US$ the other half: 100 x 1.1^-.5, the other way",
                RealDollar.realEffectiveRate(r0, r0, 1,
                        List.of(new RealDollar.Partner(.5, 1, 1, 1), new RealDollar.Partner(.5, 100 / 1.1, 100, 1))), 100 * Math.pow(1.1, -.5), 1e-9);
        close("a partner's prices rise 10% (the city's not) with a third of the weight: 100 x 1.1^-(1/3)",
                RealDollar.realEffectiveRate(r0, r0, 1, List.of(new RealDollar.Partner(1, 1, 1, 1), new RealDollar.Partner(.5, 4, 4, 1.1))), 100 * Math.pow(1.1, -1.0 / 3), 1e-9);
        close("the weights are shares of their sum: 6 and 2 are .75 and .25", RealDollar.realEffectiveRate(r0, r0, 1,
                List.of(new RealDollar.Partner(6, 1, 1, 1), new RealDollar.Partner(2, 10, 10, 2))), 100 * Math.pow(2, -.25), 1e-9);
        close("the US alone with no trade, its prices up 25% and the city's 10% up: 100 x 1.1 / 1.25", RealDollar.realEffectiveRate(r0, r0, 1.1, RealDollar.usAlone(1.25)), 100 * 1.1 / 1.25, 1e-9);
        close("no usable partner (a weight of nothing, a money with no rate) is the US alone at prices of 1: the D$'s own prices only",
                RealDollar.realEffectiveRate(r0, r0, 1.1, List.of(new RealDollar.Partner(0, 1, 1, 1), new RealDollar.Partner(1, Double.NaN, 100, 1))), 110, 1e-9);
        close("a partner with no rate is left out of the average, the rest taking its weight: 110 from the one that is there",
                RealDollar.realEffectiveRate(r0, r0, 1.1, List.of(new RealDollar.Partner(1, 1, 1, 1), new RealDollar.Partner(5, Double.NaN, 100, 1))), 110, 1e-9);
        assertTrue("NaN for a rate, a founding rate or an index that is not positive",
                Double.isNaN(RealDollar.realEffectiveRate(0, r0, 1, RealDollar.usAlone(1))) && Double.isNaN(RealDollar.realEffectiveRate(r0, -1, 1, RealDollar.usAlone(1)))
                        && Double.isNaN(RealDollar.realEffectiveRate(r0, r0, 0, RealDollar.usAlone(1))));
        Game g = new Game(GameFiles.scratch("realdollar-effective"), Founding.defaults());
        quietly(g::run);
        close("a city before its first month: the real effective rate is 100", g.realEffectiveRate(), 100, 1e-9);
        assertTrue("...with no world's moneys built yet it weighs no partner to name: an empty list (the screen says the US$ alone)", g.getWorldMoneys() == null && g.realEffectivePartners().isEmpty());
        Path file = WorldData.locate();
        if (file == null) {
            out.println("  world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>) nor at " + WorldData.DATA_FILE + ": the city's months did not run");
            return;
        }
        Game town = town("realdollar-effective-town", Founding.defaults().withPath(Nations.Path.RANDOM, SEED));
        effectiveTown = town;
        quietly(() -> town.simulateMonths(30));
        WorldMoneys moneys = town.getWorldMoneys();
        Nations nations = town.getNations();
        int usa = moneys.usNation(), germany = nations.index("DEU"), japan = nations.index("JPN");
        double level = town.getWorldEconomy().getPriceLevel(), rate = town.getForeignAccounts().getRate(), index = town.getPriceIndex().getIndex();
        double aloneWas = RealDollar.realEffectiveRate(rate, ForeignAccounts.OPENING_RATE, index, RealDollar.usAlone(level));
        close("a town that has traded with nobody: the D$ against the US$ alone, the US$'s prices the world's level", town.realEffectiveRate(), aloneWas, 1e-9);
        // (Its months have in fact traded with the US alone, which is why the figure is the US$ alone's: the US as the one partner is the US$ alone to the bit.)
        List<RealDollar.Weighed> usOnly = town.realEffectivePartners();
        assertTrue("...the partners it weighs then are the United States at a share of 1, which the screen names; the rate of the US as the one partner is the US$ alone's",
                usOnly.size() == 1 && usOnly.get(0).nation() == usa && usOnly.get(0).share() == 1);
        // A town with no trade at all, caused: a month played (the moneys are built then, and the town trades with the US from its first month), then its trade wiped.
        Game idle = town("realdollar-effective-idle", Founding.defaults().withPath(Nations.Path.RANDOM, SEED));
        play(idle);
        boolean tradedFirst = idle.realEffectivePartners().size() == 1;
        quietly(() -> {
            idle.partnerTradeForTest().restore(new PartnerTrade(nations.count()).toState());
            idle.partnerTradeForTest().restoreHistory(List.of());
        });
        assertTrue("premise: a town with the nations' moneys that played one month had traded with the US alone, and its trade is now wiped (no month's, no year's)",
                tradedFirst && idle.getWorldMoneys() != null);
        assertTrue("a town with the nations' moneys and no trade weighs no partner to name: an empty list (the screen says the US$ alone), and the rate is the US$ alone's",
                idle.realEffectivePartners().isEmpty() && same(idle.realEffectiveRate(), RealDollar.realEffectiveRate(idle.getForeignAccounts().getRate(),
                        idle.getDenomination().money(ForeignAccounts.OPENING_RATE), idle.getPriceIndex().getIndex(), RealDollar.usAlone(idle.getWorldEconomy().getPriceLevel()))));
        // The finished year's trade, given: Germany 4,000 and Japan 2,000 of thousands of D$ (exports plus imports), the US 2,000 - the condition caused, not read.
        Good good = Good.values()[0];
        quietly(() -> town.partnerTradeForTest().restoreHistory(List.of(new PartnerTrade.Table(2001, List.of(
                new PartnerTrade.Cell(good, germany, 10, 5, 3_000, 1_000), new PartnerTrade.Cell(good, japan, 0, 5, 0, 2_000),
                new PartnerTrade.Cell(good, usa, 4, 4, 1_000, 1_000))))));
        int t = moneys.month();
        double[] weight = new double[nations.count() + 1];
        weight[germany] = 4_000;
        weight[japan] = 2_000;
        weight[usa] = 2_000;
        List<RealDollar.Partner> partners = new java.util.ArrayList<>();
        for (int nation : new int[] { germany, japan, usa }) {
            String code = nations.year(nation, Nations.FIRST_YEAR + t / 12).money();
            partners.add(new RealDollar.Partner(weight[nation], moneys.rate(code), moneys.rateAtStart(code), nation == usa ? level : usLevel(nations, nation, t)));
        }
        double want = RealDollar.realEffectiveRate(rate, ForeignAccounts.OPENING_RATE, index, partners);
        double reer = town.realEffectiveRate();
        out.printf("   a town after 30 months: the D$ at %.4f, the index %.4f, the US$'s prices %.4f; with Germany, Japan and the US as partners (.5, .25, .25) the real effective rate is %.3f, the US$ alone's %.3f%n",
                rate, index, level, reer, aloneWas);
        close("...given a finished year's trade with Germany, Japan and the US, the getter weighs each partner's money (the one its nation uses now, against its rate in the first January) and prices", reer, want, 1e-9 * want);
        assertTrue("...which is not the US$ alone's figure: the partners' moneys and prices move it", Math.abs(reer - aloneWas) > 1e-6 && reer > 0 && Double.isFinite(reer));

        // WN5b: the partners the rate weighs are named (the Trade screen's line), and the rate is made of exactly them.
        List<RealDollar.Weighed> weighed = town.realEffectivePartners();
        int[] byNation = { germany, japan, usa };
        Arrays.sort(byNation);
        boolean named = weighed.size() == byNation.length;
        double sum = 0, worst = 0;
        for (int i = 0; named && i < byNation.length; i++) {
            named &= weighed.get(i).nation() == byNation[i];
            double share = weight[byNation[i]] / 8_000;
            worst = Math.max(worst, Math.abs(weighed.get(i).share() - share));
            sum += weighed.get(i).share();
        }
        StringBuilder who = new StringBuilder();
        for (RealDollar.Weighed w : weighed) who.append(who.length() > 0 ? ", " : "").append(nations.name(w.nation())).append(String.format(" %.4f", w.share()));
        assertTrue("the partners it weighs are named: exactly Germany, Japan and the US in nation order with shares .5, .25 and .25 adding to 1 (" + who + ")",
                named && worst <= 1e-12 && Math.abs(sum - 1) <= 1e-12);
        List<RealDollar.Partner> made = new java.util.ArrayList<>();
        for (RealDollar.Weighed w : weighed) made.add(w.partner());
        assertTrue("the rate is its partners' own: the real effective rate is RealDollar.realEffectiveRate over the named partners' Partners, to the bit",
                !made.isEmpty() && town.realEffectiveRate()
                        == RealDollar.realEffectiveRate(rate, town.getDenomination().money(ForeignAccounts.OPENING_RATE), index, made));
        // A money that never changed is weighed as before WN6: its rate in the first January where the moneys carry it, else the file's own first-year figure.
        int yearNow = Nations.FIRST_YEAR + t / 12, fallback = 0;
        Tally founded = new Tally();
        for (int n = 1; n <= nations.count(); n++) {
            Nations.Year first = nations.year(n, Nations.FIRST_YEAR);
            if (!java.util.Objects.equals(nations.year(n, yearNow).money(), first.money())) continue;
            double start = moneys.rateAtStart(first.money()), got = RealDollar.moneyAtFounding(nations, moneys, n);
            if (Double.isNaN(start)) fallback++;
            final int nation = n;
            founded.see(same(got, Double.isNaN(start) ? first.rateToUsd() : start), () -> nations.name(nation) + " (" + first.money() + "): " + got + " against " + start + " / " + first.rateToUsd());
        }
        tally("a money that never changed reads as before WN6: its rate in the first January, else the file's first-year figure (" + fallback + " of " + nations.count()
                + " nations took the fallback)", founded);
    }

    /* ----------------------------------------------------------------- 6 */

    /** A synthetic US: 0.2% a month, 2.4% a year, so a shock is read against a path that moves. */
    static final WorldEconomy.UsPath GROWING = new WorldEconomy.UsPath() {
        @Override public double level(int t) { return Math.pow(1.002, t); }
        @Override public double pace(int t) { return Math.pow(1.002, 12) - 1; }
    };

    static void theShock() {
        out.println("--- 6. the import shock: permanent on the path, pulled back on the walk ---");
        WorldEconomy plain = new WorldEconomy(), shocked = new WorldEconomy();
        plain.followUsPath(GROWING);
        shocked.followUsPath(GROWING);
        for (int m = 2; m <= 30; m++) {
            plain.advanceMonth(m);
            shocked.advanceMonth(m);
        }
        close("fixture: before the shock, the two paths read alike", shocked.getPriceLevel(), plain.getPriceLevel(), 0);
        shocked.shockLevel(1.3);
        close("shockLevel(1.3): the level is 1.3 times the path's at once", shocked.getPriceLevel(), 1.3 * plain.getPriceLevel(), 1e-12);
        close("...the factor is 1.3", shocked.getLevelFactor(), 1.3, 0);
        assertTrue("...and the realised inflation reads the jump for a year (the ring is kept)", shocked.realisedInflation() - plain.realisedInflation() > .25);
        Tally kept = new Tally();
        for (int m = 31; m <= 90; m++) {
            plain.advanceMonth(m);
            shocked.advanceMonth(m);
            final int month = m;
            kept.see(Math.abs(shocked.getPriceLevel() - 1.3 * plain.getPriceLevel()) <= 1e-12, () -> "month " + month);
        }
        tally("on the path the next 60 months keep the shock: the level is 1.3 times the path's every month, nothing pulls it back", kept);
        close("...a year on, the realised inflation is the path's again", shocked.realisedInflation(), plain.realisedInflation(), 1e-12);
        double[] saved = shocked.toSaveArray();
        assertTrue("the factor is saved in the slot after the mean", saved[4 + WorldEconomy.LEVEL_RING] == 1.3 && saved[3 + WorldEconomy.LEVEL_RING] == shocked.getMeanInflation());
        WorldEconomy back = new WorldEconomy();
        back.followUsPath(GROWING);
        back.restore(saved);
        shocked.advanceMonth(91);
        back.advanceMonth(91);
        assertTrue("...and a world restored from it, handed the path, steps on to the bit", same(back.getPriceLevel(), shocked.getPriceLevel()) && back.getLevelFactor() == 1.3);
        WorldEconomy older = new WorldEconomy();
        older.followUsPath(GROWING);
        older.restore(Arrays.copyOf(saved, 4 + WorldEconomy.LEVEL_RING));
        plain.advanceMonth(91);
        older.advanceMonth(91);
        assertTrue("an array without the slot (an older save's) reads a factor of 1", older.getLevelFactor() == 1 && same(older.getPriceLevel(), plain.getPriceLevel()));
        WorldEconomy still = new WorldEconomy();
        still.followUsPath(GROWING);
        still.advanceMonth(2);
        still.pin();
        still.shockLevel(2);
        still.advanceMonth(3);
        close("a pinned world holds the shock it is given and does not follow the path", still.getPriceLevel(), 2 * GROWING.level(1), 1e-12);

        WorldEconomy a = new WorldEconomy(), b = new WorldEconomy(), door = new WorldEconomy();
        for (int m = 1; m <= 30; m++) {
            a.advanceMonth(m);
            b.advanceMonth(m);
            door.advanceMonth(m);
        }
        b.shockLevel(1.3);
        double[] s = door.toSaveArray();
        s[0] *= 1.3;
        door.restore(s);
        close("on the walk shockLevel(1.3) is the level times 1.3", b.getPriceLevel(), 1.3 * a.getPriceLevel(), 1e-12);
        assertTrue("...with no path and a factor of 1", !b.isOnUsPath() && b.getLevelFactor() == 1);
        Tally same = new Tally();
        double early = 0;
        for (int m = 31; m <= 400; m++) {
            a.advanceMonth(m);
            b.advanceMonth(m);
            door.advanceMonth(m);
            final int month = m;
            same.see(same(b.getPriceLevel(), door.getPriceLevel()) && same(b.realisedInflation(), door.realisedInflation()), () -> "month " + month);
            if (m == 31) early = b.getPriceLevel() / a.getPriceLevel();
        }
        tally("...exactly what the save-and-restore door did, level and realised inflation to the bit, 370 months on", same);
        double late = b.getPriceLevel() / a.getPriceLevel();
        assertTrue(String.format("...and the trend pull takes it back: shocked over unshocked %.4f a month on, %.4f thirty years on", early, late), early > 1.29 && late < early - .05 && late > 1);
    }

    /* ----------------------------------------------------------------- 7 */

    /** The Random town section 5 played thirty months on, kept for section 7 (null until section 5 has a file to play on). */
    static Game effectiveTown;

    /**
     * The first nation, in the file's order, whose money changed since the first January (its Year.money differs from the year before's), and the first year it
     * did, preferring one whose rate really moved (by more than 1%: Ecuador's sucre was 1 a US$ in the file as the dollar was, and proves nothing); the first
     * change of any sort where none moved; {0, 0} where no nation ever changed.
     */
    static int[] firstChange(Nations nations) {
        int any = 0, anyYear = 0;
        for (int n = 1; n <= nations.count(); n++) {
            for (int y = Nations.FIRST_YEAR + 1; y <= Nations.FIRST_YEAR + 250; y++) {
                if (nations.year(n, y).money().equals(nations.year(n, y - 1).money())) continue;
                double was = nations.year(n, y - 1).rateToUsd(), now = nations.year(n, y).rateToUsd();
                if (Math.abs(was / now - 1) > .01) return new int[] { n, y };
                if (any == 0) {
                    any = n;
                    anyYear = y;
                }
                break;
            }
        }
        return new int[] { any, anyYear };
    }

    /** The chain as the brief defines it, written out: the product over each year of a change in (FIRST_YEAR, year] of [rate(Y-1)/rate(Y)] x [P_US(Y-1)/P_US(Y)] x [P_n(Y)/P_n(Y-1)]. */
    static double chainBy(Nations nations, int usa, int n, int year) {
        double chain = 1;
        for (int y = Nations.FIRST_YEAR + 1; y <= year; y++) {
            if (nations.year(n, y).money().equals(nations.year(n, y - 1).money())) continue;
            chain *= nations.year(n, y - 1).rateToUsd() / nations.year(n, y).rateToUsd()
                    * (nations.year(usa, y - 1).priceLevel() / nations.year(usa, y).priceLevel()) * (nations.year(n, y).priceLevel() / nations.year(n, y - 1).priceLevel());
        }
        return chain;
    }

    /** Hands the town a finished year's trade with one nation alone, so that the real effective rate weighs it and no other (the door section 5 uses). */
    static void tradeOnlyWith(Game town, int nation) {
        Good good = Good.values()[0];
        quietly(() -> town.partnerTradeForTest().restoreHistory(List.of(new PartnerTrade.Table(2001, List.of(new PartnerTrade.Cell(good, nation, 10, 5, 3_000, 1_000))))));
    }

    static void changeOfMoney() {
        out.println("--- 7. a change of money: the partner's real rate holds across the year it changed ---");
        Path file = WorldData.locate();
        if (file == null || effectiveTown == null) {
            out.println("  world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>) nor at " + WorldData.DATA_FILE + ": this section did not run");
            return;
        }
        oneChange("the Random town", effectiveTown);
        Game historical = town("realdollar-change-historical", Founding.defaults().withPath(Nations.Path.HISTORICAL, SEED));
        quietly(() -> historical.simulateMonths(1));
        oneChange("a Historical town", historical);
        monthsMoney();
    }

    /**
     * A partner is weighed in the money it is on in the month, chained by year as moneyChain is (EP1b-A's review, delta 3): a Historical town trading with
     * Ecuador alone reads the sucre's rate in March 2000 with the year before's chain (the change of money is in September), and the US$'s with 2000's chain
     * from September. December's money (the US$ with 2000's chain) gave March the same figure, the chain across the change being the 25,000 sucres the
     * dollar was fixed at: the code was wrong, not the rate. The sucre with 2000's chain, a month's money not matched to its year, would be 25,000 times off.
     */
    static void monthsMoney() {
        Game town = town("realdollar-month-money", Founding.defaults().withPath(Nations.Path.HISTORICAL, SEED));
        quietly(() -> town.simulateMonths(1));
        Nations nations = town.getNations();
        WorldMoneys moneys = town.getWorldMoneys();
        int ecu = nations == null ? -1 : nations.index("ECU"), march = (2000 - Nations.FIRST_YEAR) * 12 + 2, september = march + 6;
        boolean premise = moneys != null && ecu > 0 && "ECS".equals(nations.year(ecu, 1999).money()) && "USD".equals(nations.year(ecu, 2000).money()) && moneys.month() < march;
        assertTrue("a Historical town: fixture: Ecuador changed its money in 2000, the sucre to the US$, and the town's moneys stand before March 2000", premise);
        if (!premise) return;
        int usa = moneys.usNation();
        tradeOnlyWith(town, ecu);
        int[] at = { march, september }, chainYear = { 1999, 2000 };
        String[] want = { "ECS", "USD" }, when = { "March 2000", "September 2000" };
        for (int i = 0; i < at.length; i++) {
            int target = at[i];
            for (int t = moneys.month() + 1; t <= target; t++) {
                int month = t;
                quietly(() -> moneys.step(month, null));
            }
            List<RealDollar.Weighed> weighed = town.realEffectivePartners();
            double got = weighed.size() == 1 && weighed.get(0).nation() == ecu ? weighed.get(0).partner().moneyPerUsdNow() : Double.NaN;
            double wanted = moneys.rate(want[i]) * RealDollar.moneyChain(nations, usa, ecu, chainYear[i]);
            double december = moneys.rate("USD") * RealDollar.moneyChain(nations, usa, ecu, 2000), unmatched = moneys.rate(want[i]) * RealDollar.moneyChain(nations, usa, ecu, 2000);
            assertTrue("a Historical town trading with Ecuador alone weighs it in " + when[i] + " in " + want[i] + " (" + moneys.moneyOfNation(ecu) + ") at "
                    + String.format("%.6g", got) + " a US$, its rate times " + chainYear[i] + "'s chain (" + String.format("%.6g", wanted) + ")"
                    + (i == 0 ? ", which is December's US$ times 2000's (" + String.format("%.6g", december) + "): the chain across the change is the 25,000 sucres"
                    + " the dollar was fixed at in January 2000, so the rate runs on; the sucre with 2000's chain would read " + String.format("%.6g", unmatched) : ""),
                    same(got, wanted) && (i == 1 || Math.abs(got / december - 1) <= 1e-9 && Math.abs(unmatched / got - 1) > .01));
        }
    }

    static void oneChange(String label, Game town) {
        Nations nations = town.getNations();
        WorldMoneys moneys = town.getWorldMoneys();
        int usa = moneys.usNation();
        int[] first = firstChange(nations);
        int n = first[0], changed = first[1];
        assertTrue(label + ": the file has a nation that changed its money (" + (n == 0 ? "none" : nations.name(n) + " in " + changed + ": "
                + nations.year(n, changed - 1).money() + " to " + nations.year(n, changed).money()) + ")", n != 0);
        if (n == 0) return;
        Nations.Year was = nations.year(n, changed - 1), now = nations.year(n, changed);
        // THE CHAIN is the definition's, written out; 1 before the change and a nation that never changed
        double c = was.rateToUsd() / now.rateToUsd() * (nations.year(usa, changed - 1).priceLevel() / nations.year(usa, changed).priceLevel())
                * (now.priceLevel() / was.priceLevel());
        close(label + ": the chain across the year of the change is [rate then / rate now] x [the US's prices then / now] x [its prices now / then] (" + String.format("%.6g", c) + ")",
                RealDollar.moneyChain(nations, usa, n, changed), c, 1e-12 * Math.abs(c));
        assertTrue(label + ": ...and 1, exactly, the year before the change", same(RealDollar.moneyChain(nations, usa, n, changed - 1), 1.0)
                && same(RealDollar.moneyChain(nations, usa, n, Nations.FIRST_YEAR), 1.0));
        boolean later = nations.year(n, changed + 1).money().equals(now.money());
        if (later) assertTrue(label + ": ...and the same in the next year, which changed nothing", same(RealDollar.moneyChain(nations, usa, n, changed + 1), RealDollar.moneyChain(nations, usa, n, changed)));
        // THE REAL RATE HOLDS: the new money's rate times the chain, with the prices of the two nations, is the old money's rate carried through the year
        double carried = now.rateToUsd() * RealDollar.moneyChain(nations, usa, n, changed) * nations.year(usa, changed).priceLevel() / now.priceLevel();
        double before = was.rateToUsd() * nations.year(usa, changed - 1).priceLevel() / was.priceLevel();
        double raw = now.rateToUsd() * nations.year(usa, changed).priceLevel() / now.priceLevel();
        close(label + ": the partner's real rate (its money a US$ x the US's prices over its own) is held across the change: " + String.format("%.6g", before) + " before, "
                + String.format("%.6g", carried) + " after", carried, before, 1e-12 * before);
        assertTrue(label + ": ...where read without the chain it would jump to " + String.format("%.6g", raw) + " (" + String.format("%.3g", raw / before) + " times)",
                Math.abs(raw / before - 1) > .01);
        chainAndGetter(label, town, n, nations, moneys, usa, true);
        // A NATION THAT NEVER CHANGED reads as it did, to the bit
        int stable = nations.index("DEU");
        boolean never = true;
        for (int y = Nations.FIRST_YEAR + 1; y <= Nations.FIRST_YEAR + 250; y++) never &= nations.year(stable, y).money().equals(nations.year(stable, Nations.FIRST_YEAR).money());
        assertTrue(label + ": fixture: Germany never changed its money (" + nations.year(stable, Nations.FIRST_YEAR).money() + " throughout)", never);
        chainAndGetter(label, town, stable, nations, moneys, usa, false);
    }

    /**
     * Weights the town's trade on one nation alone, brings the moneys on to the year after a change if they are not there, and holds the getter: a nation that changed
     * reads as the definition says (against the way it was read, which differs), one that never did as it was read, to the bit.
     */
    static void chainAndGetter(String label, Game town, int n, Nations nations, WorldMoneys moneys, int usa, boolean changed) {
        if (changed) {
            int firstChange = Nations.FIRST_YEAR + 1;
            for (int y = Nations.FIRST_YEAR + 1; y <= Nations.FIRST_YEAR + 250; y++) {
                if (!nations.year(n, y).money().equals(nations.year(n, y - 1).money())) {
                    firstChange = y;
                    break;
                }
            }
            int target = (firstChange + 1 - Nations.FIRST_YEAR) * 12;
            for (int t = moneys.month() + 1; t <= target; t++) {
                int month = t;
                quietly(() -> moneys.step(month, null));
            }
        }
        tradeOnlyWith(town, n);
        int t = moneys.month(), yearNow = Nations.FIRST_YEAR + t / 12;
        double rate = town.getForeignAccounts().getRate(), index = town.getPriceIndex().getIndex(), level = town.getWorldEconomy().getPriceLevel();
        String codeNow = nations.year(n, yearNow).money(), codeThen = nations.year(n, Nations.FIRST_YEAR).money();
        double prices = n == usa ? level : moneys.priceLevel(n, t);
        double chain = chainBy(nations, usa, n, yearNow);
        double then = moneys.rateAtStart(codeThen);
        if (Double.isNaN(then)) then = nations.year(n, Nations.FIRST_YEAR).rateToUsd();
        double want = RealDollar.realEffectiveRate(rate, ForeignAccounts.OPENING_RATE, index, List.of(new RealDollar.Partner(4_000, moneys.rate(codeNow) * chain, then, prices)));
        double read = RealDollar.realEffectiveRate(rate, ForeignAccounts.OPENING_RATE, index,
                List.of(new RealDollar.Partner(4_000, moneys.rate(codeNow), moneys.rateAtStart(codeNow), prices)));
        double got = town.realEffectiveRate();
        String who = nations.name(n) + " (" + codeThen + (codeThen.equals(codeNow) ? "" : " to " + codeNow) + ", " + yearNow + ")";
        if (changed) {
            assertTrue(label + ": " + who + ": the chain is " + String.format("%.6g", chain) + " and not 1", Math.abs(chain - 1) > 1e-6);
            close(label + ": the town's real effective rate with trade on " + nations.name(n) + " alone is the chained reading", got, want, 1e-9 * want);
            assertTrue(label + ": ...which is not the reading without the chain (" + String.format("%.4f", read) + "): the change of money was misread by " + String.format("%.2f", got - read) + " points",
                    Math.abs(got - read) > 1e-6 * read && Double.isFinite(got) && got > 0);
        } else {
            assertTrue(label + ": " + who + " never changed, so its chain is exactly 1", same(chain, 1.0) && same(RealDollar.moneyChain(nations, usa, n, yearNow), 1.0));
            assertTrue(label + ": ...and the town's real effective rate with trade on it alone is the old reading to the bit (" + String.format("%.6f", got) + ")", same(got, read) && same(got, want));
        }
    }

    /* ----------------------------------------------------------------- 8 */

    /** The months from..to, one advanceMonth each (on the path or the walk, as the world stands). */
    static void advance(WorldEconomy w, int from, int to) {
        for (int m = from; m <= to; m++) w.advanceMonth(m);
    }

    static void walkOnFromThePath() {
        out.println("--- 8. a city saved on the US's path and loaded without the file walks on from its level (MW1) ---");
        final int ring = WorldEconomy.LEVEL_RING;
        final int lastOnPath = 601, walked = 120;
        WorldEconomy following = new WorldEconomy();
        following.followUsPath(GROWING);
        advance(following, 2, lastOnPath);
        double handed = following.getPriceLevel();
        double[] saved = following.toSaveArray();
        assertTrue(String.format("fixture: 600 months on the path leave the level at %.4f, well above the trend line's %.4f, and the array says the last month was on it", handed, following.trendLevel()),
                handed > 2 * following.trendLevel() && saved[7 + ring] == 1 && saved[5 + ring] == 1 && saved[6 + ring] == 0);

        // (a) The walk takes the level it is handed as its trend.
        WorldEconomy walker = new WorldEconomy();
        walker.restore(saved);
        assertTrue("restored with no path, the world is not on it", !walker.isOnUsPath());
        walker.advanceMonth(lastOnPath + 1);
        assertTrue("(a) the first walked month starts the trend where the walk is handed the level: trendLevel() is the level it was saved at, to the bit", same(walker.trendLevel(), handed));
        advance(walker, lastOnPath + 2, lastOnPath + walked);
        double[] unit = saved.clone();
        unit[0] = 1;
        WorldEconomy twin = new WorldEconomy();
        twin.restore(unit);
        advance(twin, lastOnPath + 1, lastOnPath + walked);
        close("(a) ...and 120 months on its level is the level it was handed times the walk's own from level 1 (the step is linear in the level and the trend's base), relative", walker.getPriceLevel() / (handed * twin.getPriceLevel()), 1, 1e-9);

        // (b) The walk before MW1: the same array with the flag off, so the trend's base stays 1.
        double[] before = saved.clone();
        before[7 + ring] = 0;
        WorldEconomy drifted = new WorldEconomy();
        drifted.restore(before);
        advance(drifted, lastOnPath + 1, lastOnPath + walked);
        double shortBy = walker.getPriceLevel() - drifted.getPriceLevel();
        double half = .5 * (handed - 1) * (1 - Math.pow(1 - WorldEconomy.TREND_PULL, walked));
        out.printf("   handed %.4f; %d months on, the walk from it stands at %.4f, the same walk from level 1 at %.4f, the pre-MW1 walk (pulled to 1) at %.4f%n", handed, walked,
                walker.getPriceLevel(), twin.getPriceLevel(), drifted.getPriceLevel());
        assertTrue(String.format("(b) the pre-MW1 walk (the same array, the hand-over flag off) falls short of it by %.4f, at least half of the pull's work on the gap, %.4f", shortBy, half), shortBy >= half);

        // (c) A world that never had a path is the walk it was.
        WorldEconomy bare = new WorldEconomy();
        advance(bare, 1, 300);
        double[] kept = bare.toSaveArray();
        assertTrue("(c) a world that never had a path saves its trend as it began: base 1, start 0, the flag off", kept[5 + ring] == 1 && kept[6 + ring] == 0 && kept[7 + ring] == 0);
        WorldEconomy again = new WorldEconomy();
        again.restore(kept);
        Tally steps = new Tally();
        for (int m = 301; m <= 360; m++) {
            bare.advanceMonth(m);
            again.advanceMonth(m);
            final int month = m;
            double line = Math.pow(1 + WorldEconomy.TREND_INFLATION, (kept[2] + m - 300) / 12.0);
            steps.see(same(bare.getPriceLevel(), again.getPriceLevel()) && same(bare.getInflation(), again.getInflation())
                    && same(bare.trendLevel(), line) && same(again.trendLevel(), line), () -> "month " + month);
        }
        tally("(c) saved after 300 months and restored, the walk goes on to the bit for 60: level, inflation and the trend line, which is the flat one", steps);
        out.printf("   a world with no path: after 360 months its level is %.4f and its trend line %.4f%n", bare.getPriceLevel(), bare.trendLevel());

        // (d) An older save's array.
        WorldEconomy older = new WorldEconomy();
        older.restore(Arrays.copyOf(saved, 5 + ring));
        older.advanceMonth(lastOnPath + 1);
        double olderLine = Math.pow(1 + WorldEconomy.TREND_INFLATION, (saved[2] + 1) / 12.0);
        assertTrue(String.format("(d) an array cut to 5+RING (an older save's) restores the trend's base 1 from month 0 and no hand-over: a month on, trendLevel() is the line's %.4f, not the level %.4f", older.trendLevel(), handed),
                same(older.trendLevel(), olderLine) && !same(older.trendLevel(), handed));

        // (e) A real city.
        Path file = WorldData.locate();
        if (file == null) {
            out.println("  world-1.bin not named (-D" + WorldData.PROPERTY + "=<path>) nor at " + WorldData.DATA_FILE + ": part (e) did not run");
            return;
        }
        Game g = town("realdollar-handover", Founding.defaults());
        play(g);
        play(g);
        double atSave = g.getWorldEconomy().getPriceLevel();
        assertTrue(String.format("(e) fixture: a city on the world file, two months played, is on the path with its level at %.6f, not the trend's 1", atSave),
                g.getWorldEconomy().isOnUsPath() && atSave != 1 && atSave > 0);
        assertTrue("(e) ...saved to its own scratch folder", g.saveGame(2, "the hand-over").ok);
        Game back = new Game(g.getGameFiles());
        back.playOnLiterals();
        quietly(() -> back.loadGameSave(2));
        WorldEconomy bw = back.getWorldEconomy();
        assertTrue("(e) ...loaded on the literals, it holds the level it was saved at and is not on the path", same(bw.getPriceLevel(), atSave) && !bw.isOnUsPath());
        play(back);
        play(back);
        out.printf("   the city saved at level %.6f; two walked months on the literals, its level is %.6f and its trend line %.6f%n", atSave, bw.getPriceLevel(), bw.trendLevel());
        assertTrue("(e) ...two months on the walk it is still off the path and its trend line is the level it was loaded at, to the bit (not 1)", !bw.isOnUsPath() && same(bw.trendLevel(), atSave));
    }
}
