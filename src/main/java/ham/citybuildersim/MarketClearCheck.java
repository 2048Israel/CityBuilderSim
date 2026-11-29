package ham.citybuildersim;

import ham.citybuildersim.sectors.CementConcrete;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * A market that has offers enough gives every buyer its whole bid, and not one step less (MKR1).
 *
 * WHY. Markets.clear() took each buyer's share of the local fill as bid * fill / bid, and with the offers covering the bids (fill == bid)
 * that product rounds, and the quotient comes out a step low in a few bids in a hundred. The step was bought from the world: RefineryCheck's
 * town imported 9.09e-13 barrels (2^-40) against "imported == 0", an import the city's own makers could have filled. The mend is
 * Markets.share(): the whole bid when fill >= bid, the pro rata share when not. This harness causes the case the mend is for: a bid chosen so
 * that the old share is a step low, a maker holding more than the bids, and the real clearing; it asserts no unit came from the world.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. THE CITY'S WHOLE BID, ALONE. With the city the only bidder, its bid x chosen so (x * x) / x < x, and a maker holding twice x, the city
 *      buys nothing from the world and the market imports nothing, to the bit; and so for a family of such x, each in its own clearing.
 *
 *   2. A SECTOR'S WHOLE BID BESIDE THE CITY. The same with a sector the only other bidder, its bid b and the city's c chosen so that, with
 *      B = b + c, (b * B) / B < b: the sector imports nothing, the market imports nothing, the city buys nothing from the world.
 *
 *   3. THE PARTIAL FILL STAYS PRO RATA. With the maker holding half of B, both buyers get the same fraction of their bids at home, the rest
 *      from the world, and every unit bid is received: the mend must not turn a short fill into a whole one.
 *
 *   4. THE GOODS ARE CONSERVED in those clearings: the maker's stock fell by what it sold and shipped, and no buyer was given more than it asked.
 *
 * The city is a trader of the harness's own (Markets.CityTrader), which bids for the one good and records every trade it is handed. It
 * reads the sector's bid inside cityBid(), which the clearing calls before it reads the sectors' bids and nothing changes them between.
 */
public class MarketClearCheck {
    static int fails;
    static final PrintStream out = System.out;
    static final PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());

    /** The good every fixture clears: the city's coal mine makes it (no works stand, so its shed holds what the harness puts there) and the world sells it. */
    static final Good GOOD = Good.THERMAL_COAL;

    /** Where the search for a bid whose old share is low starts (a number in [4096, 8192), where an ulp is 2^-40) and how far each step goes. */
    static final double START = 4096.5, STEP = 0.37;

    /** How many such bids section 1's family clears, one clearing each. */
    static final int FAMILY = 8;

    /** The maker's stock when it covers the bids (twice the whole bid) and when it does not (half of it). */
    static final double COVERS = 2, SHORT = 0.5;

    /** The most ulps of the sector's bid the city's bid is stepped by, looking for one whose old share is low. */
    static final int MOST_ULPS = 256;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    static boolean near(double a, double b, double rel) {
        return Math.abs(a - b) <= rel * Math.max(Math.abs(a), Math.abs(b));
    }

    /** The old line's share of a whole fill: what x * fill / bid came to when fill == bid. The condition the harness causes, not the clearing's formula. */
    static double oldShare(double asked, double bid) { return asked * bid / bid; }

    /* ----------------------------------------------------------------------------------------------------------------------------------
       THE CITY'S TRADER
       ---------------------------------------------------------------------------------------------------------------------------------- */

    /** A city that bids for the fixture's good alone, or beside the one sector that bids for it, and notes everything it is handed. */
    static final class Trader implements Markets.CityTrader {
        final Game g;
        final Sector maker;
        /** The city's bid when it is alone (NaN: it is chosen from the sector's bid). */
        final double alone;
        /** The maker's stock, in units of the whole bid, set once the whole bid is known. */
        final double stockTimes;

        int calls, positive, steps;
        /** What the sectors bid (summed as the clearing sums them), the sector's, the city's and the whole. */
        double users, userBid, cityBid, whole;
        double stockBefore = Double.NaN, stockAfter = Double.NaN, soldBefore, soldAfter;
        final List<Trade> bought = new ArrayList<>();

        Trader(Game g, Sector maker, double alone, double stockTimes) {
            this.g = g;
            this.maker = maker;
            this.alone = alone;
            this.stockTimes = stockTimes;
        }

        @Override public double cityBid(Good good) {
            if (good != GOOD) return 0;
            calls++;
            users = 0;
            for (Sector s : g.getSectors().all()) {
                if (!s.isUser(GOOD)) continue;
                double b = Math.max(0, s.bid(GOOD));
                if (b > 0) { if (positive == 0) userBid = b; positive++; }
                users += b;
            }
            if (Double.isNaN(alone)) {
                // the smallest k ulps of its bid the city may bid that makes the old share of the sector's whole bid low
                cityBid = 0;
                for (int k = 1; k <= MOST_ULPS && userBid > 0; k++) {
                    double c = k * Math.ulp(userBid), total = userBid + c;
                    if (oldShare(userBid, total) < userBid) { cityBid = c; steps = k; break; }
                }
            } else {
                cityBid = alone;
            }
            whole = users;
            if (cityBid > 0) whole += cityBid;
            if (whole > 0) maker.setStock(GOOD, stockTimes * whole);
            stockBefore = maker.getStock(GOOD);
            Sector.Output o = maker.output(GOOD);
            soldBefore = o.soldLocal + o.exported;
            return cityBid;
        }

        @Override public double cityOffer(Good good) { return 0; }

        @Override public void cityBought(Trade t) { if (t != null) bought.add(t); }

        @Override public void citySold(Trade t) { }

        @Override public void cityCleared(Good good) {
            if (good != GOOD) return;
            stockAfter = maker.getStock(GOOD);
            Sector.Output o = maker.output(GOOD);
            soldAfter = o.soldLocal + o.exported;
        }

        double local() { double u = 0; for (Trade t : bought) if (!t.isImport()) u += t.units(); return u; }

        double world() { double u = 0; for (Trade t : bought) if (t.isImport()) u += t.units(); return u; }
    }

    /* ----------------------------------------------------------------------------------------------------------------------------------
       THE TOWN, AND ONE CLEARING OF IT
       ---------------------------------------------------------------------------------------------------------------------------------- */

    /** A founded city with its one maker of the good, and the sector that bids for it where a section has one. */
    static final class Town {
        final Game g;
        final Sector maker;
        final int makers;
        Sector user;
        /** What is done before each clearing: a sector that orders only for what is asked of it is asked again. */
        Runnable ready = () -> { };
        Town(Game g, Sector maker, int makers) { this.g = g; this.maker = maker; this.makers = makers; }
        GoodsMarket market() { return g.getMarkets().get(GOOD); }
    }

    /** What one clearing left: the market's month, the sector's row, the city's trades, kept before the town is cleared again. */
    static final class Run {
        final String label;
        final Trader trader;
        double bid, offered, imported, userRowBid, userLocal, userImported;
        Run(String label, Trader trader) { this.label = label; this.trader = trader; }
    }

    static final List<Run> runs = new ArrayList<>();

    static Town town(String label) {
        Game g;
        System.setOut(quiet);
        try {
            g = new Game(GameFiles.scratch("marketclear-" + label));
            g.newGame();
            g.playOnLiterals();
        } finally { System.setOut(out); }
        Sector maker = null;
        int makers = 0;
        for (Sector s : g.getSectors().all()) if (s.isMaker(GOOD)) { maker = s; makers++; }
        return new Town(g, maker, makers);
    }

    static void clear(Game g) {
        System.setOut(quiet);
        try { g.getMarkets().clearMonth(g.getSectors(), g); }
        finally { System.setOut(out); }
    }

    /**
     * One month's clearing of the town with this trader as its city, kept for section 4. The sector's rows hold the fills of every clearing
     * until the month is banked (Sector.bank()), which these clearings do not do, so what the sector was given is what the rows gained.
     */
    static Run run(String label, Town t, Trader tr) {
        t.ready.run();
        t.g.getMarkets().setCity(tr);
        Sector.Input row0 = t.user == null ? null : t.user.inputRow(GOOD);
        double local0 = row0 == null ? 0 : row0.boughtLocal, imported0 = row0 == null ? 0 : row0.imported;
        clear(t.g);
        Run r = new Run(label, tr);
        GoodsMarket m = t.market();
        r.bid = m.getBid();
        r.offered = m.getOffered();
        r.imported = m.getImported();
        Sector.Input row = t.user == null ? null : t.user.inputRow(GOOD);
        if (row != null) { r.userRowBid = row.bid; r.userLocal = row.boughtLocal - local0; r.userImported = row.imported - imported0; }
        runs.add(r);
        return r;
    }

    /**
     * A founded city with a Cement Plant, which bids for coal in the real clearing: the mine makes THERMAL_COAL and the kilns burn it by
     * their recipe. Of the sectors that use it as an input the others are the blast furnaces (Heavy Industry, with none built here) and any
     * sector given a steam share (off in a played city); no power station is one. A works orders its inputs for what it will make (Sector,
     * THE ORDER), so before each clearing the cement market is struck with a demand for the plant's whole run (Town.ready), and the plant
     * orders the coal for it.
     */
    static Town cementTown(String label) {
        Town t = town(label);
        System.setOut(quiet);
        try {
            t.g.setCashForTest(Founding.WEALTHY_CASH);
            t.g.getLandManager().setOwnedSqFt(t.g.getLandManager().getOwnedSqFt() + 400_000_000L);
            t.g.buildStack(t.g.getBuildingManager().getTemplate(CementConcrete.CEMENT_PLANT), 1, true);
        } finally { System.setOut(out); }
        t.user = t.g.getSectors().cementConcrete();
        final Sector kilns = t.user;
        t.ready = () -> t.g.getMarkets().get(Good.CEMENT).strike(0, 0, kilns.madeAtRate(Good.CEMENT));
        return t;
    }

    /* ----------------------------------------------------------------------------------------------------------------------------------
       THE BIDS WHOSE OLD SHARE IS LOW
       ---------------------------------------------------------------------------------------------------------------------------------- */

    /** A bid x in [4096, 8192) with (x * x) / x < x, and how many steps of STEP it took to reach it from the one before (or from START). */
    record Hit(double x, int steps, int total) { }

    static List<Hit> hits(int n) {
        List<Hit> found = new ArrayList<>();
        double x = START;
        int since = 0, total = 0;
        while (found.size() < n && x < 8192) {
            if (oldShare(x, x) < x) {
                found.add(new Hit(x, since, total));
                since = 0;
            }
            x += STEP;
            since++;
            total++;
        }
        return found;
    }

    /* ----------------------------------------------------------------------------------------------------------------------------------
       THE SECTIONS
       ---------------------------------------------------------------------------------------------------------------------------------- */

    static void section1() {
        out.println("\n--- 1. the city's whole bid, alone: its import line ---");
        List<Hit> hits = hits(FAMILY);
        check("fixture: the search finds " + FAMILY + " bids in [4096, 8192) whose old share is low", hits.size() == FAMILY);
        Hit first = hits.get(0);
        out.printf("the first such bid is %.2f, found in %d steps of %s from %s%n", first.x(), first.steps(), STEP, START);
        Town t = town("alone");
        check("fixture: the good is stockable and importable, and one sector makes it, with no shed of its own to hold stock",
                GOOD.stockable() && GOOD.importable() && t.makers == 1 && t.maker.getStockCapacity(GOOD) == 0);

        double x = first.x();
        Run r = run("section 1, the first x", t, new Trader(t.g, t.maker, x, COVERS));
        Trader tr = r.trader;
        check("fixture: no sector bids for the good, so the city is the only bidder", tr.calls == 1 && tr.positive == 0 && tr.users == 0);
        check("fixture: the market's bid is the city's x, to the bit", r.bid == x);
        check("fixture: the maker's offers cover it", r.offered >= x);
        double old = oldShare(x, x);
        check("fixture: the old share (x * x) / x is a step low", old < x);
        out.printf("x %.12f; the old share %.12f is %d ulp low; the city's local fills sum %.12f%n",
                x, old, Math.round((x - old) / Math.ulp(x)), tr.local());

        check("the city bought nothing from the world", !tr.bought.isEmpty() && tr.world() == 0 && tr.bought.stream().noneMatch(Trade::isImport));
        check("...and the market imported nothing, to the bit", r.imported == 0);
        check("...the city's local fills sum to x within an ulp a trade", Math.abs(tr.local() - x) <= 4 * Math.ulp(x));

        out.printf("%nthe family: %d bids, each cleared in its own month%n", FAMILY);
        int clean = 0, low = 0, covered = 0, exact = 0;
        for (int i = 0; i < hits.size(); i++) {
            Hit h = hits.get(i);
            Run f = run("section 1, family " + (i + 1), t, new Trader(t.g, t.maker, h.x(), COVERS));
            if (oldShare(h.x(), h.x()) < h.x()) low++;
            if (f.bid == h.x() && f.trader.positive == 0) exact++;
            if (f.offered >= h.x()) covered++;
            if (f.imported == 0 && f.trader.world() == 0) clean++;
            out.printf("  %d. x %.2f after %d steps (%d in all): imported %s, the city's world units %s%n",
                    i + 1, h.x(), h.steps(), h.total(), f.imported, f.trader.world());
        }
        check("fixture: each family bid is the market's whole bid, to the bit, and the old share of each is low",
                exact == FAMILY && low == FAMILY);
        check("fixture: the maker's offers cover each", covered == FAMILY);
        check("every one of the " + FAMILY + " bids was filled at home with nothing imported, to the bit", clean == FAMILY);
        out.println("the family has " + hits.size() + " bids, " + clean + " of them filled whole at home");
    }

    static void section2(Town t) {
        out.println("\n--- 2. a sector's whole bid beside the city: its import line and the city's ---");
        check("fixture: the town has a sector that bids for the good, and it buys no stock ahead", t.user != null && !t.user.buysAhead(GOOD));
        if (t.user == null) return;
        Run r = run("section 2", t, new Trader(t.g, t.maker, Double.NaN, COVERS));
        Trader tr = r.trader;
        double b = tr.userBid, c = tr.cityBid, total = b + c;
        check("fixture: the sector is the only bidder here but the city", tr.positive == 1 && tr.users == b && b > 0);
        check("fixture: the sector's bid is b, to the bit", r.userRowBid == b);
        check("fixture: the city bids c = k ulps of b, k found within " + MOST_ULPS, c > 0 && tr.steps >= 1 && tr.steps <= MOST_ULPS && c == tr.steps * Math.ulp(b));
        check("fixture: the market's bid is B = b + c, to the bit", r.bid == total);
        check("fixture: the maker's offers cover it", r.offered >= total);
        double old = oldShare(b, total);
        check("fixture: the old share (b * B) / B of the sector's bid is a step low", old < b);
        out.printf("b %.12f; c = %d ulp = %.6e; B %.12f; the old share %.12f, so the old line booked %.6e from the world%n",
                b, tr.steps, c, total, old, b - old);

        check("the sector imported nothing, to the bit", r.userImported == 0);
        check("...the market imported nothing, to the bit", r.imported == 0);
        check("...the city bought nothing from the world", !tr.bought.isEmpty() && tr.bought.stream().noneMatch(Trade::isImport));
        check("...the sector's local fills are its bid to within 4 ulps", Math.abs(r.userLocal - b) <= 4 * Math.ulp(b));
    }

    static void section3(Town t) {
        out.println("\n--- 3. the partial fill stays pro rata: the offers do not cover the bids ---");
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        Run r = run("section 3", t, new Trader(t.g, t.maker, Double.NaN, SHORT));
        Trader tr = r.trader;
        double b = tr.userBid, c = tr.cityBid;
        check("fixture: the same two bidders, the sector's b and the city's c", tr.positive == 1 && b > 0 && c > 0 && r.userRowBid == b && r.bid == b + c);
        check("fixture: the maker's offers do not cover the bids", r.offered < r.bid && r.offered > 0);
        double fraction = r.offered / r.bid;
        double cityLocal = tr.local(), cityWorld = tr.world();
        out.printf("offered %.9f of %.9f bid, %.6f of it; the sector got %.9f at home and %.9f abroad; the city %.6e and %.6e%n",
                r.offered, r.bid, fraction, r.userLocal, r.userImported, cityLocal, cityWorld);
        check("the sector's local share of its bid is offered / bid", near(r.userLocal / b, fraction, 1e-12));
        check("...and so is the city's of its bid", near(cityLocal / c, fraction, 1e-12));
        check("...the sector imported the rest of its bid", near(r.userImported, b - r.userLocal, 1e-12));
        check("...the city bought the rest of its bid from the world", near(cityWorld, c - cityLocal, 1e-12));
        check("...the market's imports are the sector's and the city's", near(r.imported, r.userImported + cityWorld, 1e-12));
        check("...and every unit the sector bid is received, at home or abroad", near(r.userLocal + r.userImported, b, 1e-12));
    }

    static void section4() {
        out.println("\n--- 4. the goods are conserved in those clearings ---");
        int conserved = 0, kept = 0;
        for (Run r : runs) {
            Trader tr = r.trader;
            double fell = tr.stockBefore - tr.stockAfter, sold = tr.soldAfter - tr.soldBefore;
            if (tr.calls == 1 && tr.stockBefore > 0 && sold > 0 && near(fell, sold, 1e-12)) conserved++;
            else out.printf("  %s: the stock fell %.12f, the maker's sales and shipments %.12f%n", r.label, fell, sold);
            double userTook = r.userLocal + r.userImported, cityTook = tr.local() + tr.world();
            if (userTook <= tr.userBid + 4 * Math.ulp(tr.userBid) && cityTook <= tr.cityBid + 4 * Math.ulp(tr.cityBid)) kept++;
            else out.printf("  %s: the sector took %.12f of %.12f, the city %.12f of %.12f%n", r.label, userTook, tr.userBid, cityTook, tr.cityBid);
        }
        check("fixture: sections 1 to 3 cleared " + (FAMILY + 3) + " months, each with the maker's stock read before and after", runs.size() == FAMILY + 3);
        check("the maker's stock fell by what it sold here and shipped abroad, in each of them, within 1e-12", conserved == runs.size());
        check("no buyer was given more than it bid, in any of them, to 4 ulps", kept == runs.size());
    }

    public static void main(String[] args) {
        out.println("=== MarketClearCheck: a market with offers enough fills every bid whole (MKR1) ===\n");
        section1();
        Town t = cementTown("beside");
        section2(t);
        section3(t);
        section4();
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
