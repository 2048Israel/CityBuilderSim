package ham.citybuildersim;

import ham.citybuildersim.sectors.CementConcrete;
import java.io.OutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleFunction;
import java.util.function.Predicate;

/**
 * A market that has offers enough gives every buyer its whole bid, and the buyer imports nothing (MKR1); a draw hands over what it says it took (MKR2).
 *
 * WHY. Markets.clear() took each buyer's share of the local fill as bid * fill / bid, and with the offers covering the bids (fill == bid)
 * that product rounds, and the quotient comes out a step low in about one bid in twelve. The step was bought from the world: RefineryCheck's
 * town imported 9.09e-13 barrels (2^-40) against "imported == 0", an import the city's own makers could have filled. The mend is
 * Markets.share() (the whole bid when fill >= bid, the pro rata share when not) and Markets.handOver() (each seller gives its pro rata piece,
 * the one with most on offer what is still to give, and in a short fill nobody more than it has left). This harness causes the cases: bids and offers chosen so that the old
 * lines come out a step off, in the real clearing. An import is judged to the bit; a buyer's units are judged to the bit where one seller
 * gives them, and as the model sums them (doubles, in the trades' order) where several do; the books to 1e-12, as before.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. THE CITY'S WHOLE BID, ALONE. With the city the only bidder, its bid x chosen so (x * x) / x < x, and a maker holding twice x, the city
 *      buys nothing from the world and the market imports nothing, and the city's trades sum to x; and so for a family of such x.
 *
 *   2. A SECTOR'S WHOLE BID BESIDE THE CITY. The same with a sector the only other bidder, its bid b and the city's c chosen so that, with
 *      B = b + c, (b * B) / B < b: both are given their bids, the sector imports nothing, the city buys nothing from the world.
 *
 *   3. THE LONE SELLER OFFERING TWICE THE BID. The city alone bidding x, the maker holding 2x, with x * (2x) / (2x) < x in doubles (it is
 *      the same quotient as (x * x) / x, a power of two being exact): the one trade is x, to the bit.
 *
 *   4. THE MINE AND THE CITY'S RELEASE, THE BID COVERED. Offers unequal and not round, chosen so the pro rata pieces bid * o / O do not add
 *      up to the bid in doubles: the two sellers' units add up to it and nothing is imported, in both orders of who has more on offer.
 *
 *   5. TWO OFFERS THAT ARE THE BID, EXACTLY (REV-MKR1). 1/2 + 2^-53 and 1/2 - 2^-53 against a bid of 1, and the same about half the sector's
 *      bid in the real clearing: both sold whole, nothing imported. Main delivers both offers, so this one holds what main had. And seeded
 *      clearings of several buyers and sellers whose offers sum to the bids in doubles: nothing is left to import, whatever the pieces round to.
 *
 *   6. THE SHORT FILL STAYS PRO RATA. The maker holding half of B, two buyers: each the same fraction of its bid at home and the rest from the
 *      world; and the mine and the release holding about 0.6 of the sector's bid: each seller in proportion, local plus imported the bid.
 *
 *   7. THE BOOKS OF EVERY CLEARING ABOVE. In each: a covered buyer given its bid at home and nothing from the world; a short one's units at
 *      home and abroad its bid; no seller past its offer; the sellers' units the buyers'; the city handed what the market recorded; the money
 *      each side booked (Sector.bookSale, Sector.bookPurchase: the sales, the purchases from each supplier, the imports) moved by the values
 *      of the trades; and the maker's stock fell by what it sold and shipped.
 *
 *   8. THE DRAW HANDS OVER WHAT IT SAYS IT TOOK (MKR2). Markets.draw() split a draw by local * stock / held a maker and returned local, so a
 *      lone maker gave x * s / s, a step off in about one draw in eleven. From a lone maker, x low and x high by the old piece: the one trade
 *      is x, the shed falls by x and the books by its value. From two makers (copper, the only good two sectors make), their old pieces
 *      missing the draw: the units add up to it. A draw past what they hold: each shed is sold whole, to nothing, and the rest is imported.
 *      And Markets.quote() is the draw to the bit: alone, after a draw ahead of it (a run's invoice), and in seeded draws of every size.
 *
 * The city is a trader of the harness's own (Markets.CityTrader), which bids for the one good (or releases it) and records every trade it
 * is handed. It reads the sector's bid inside cityBid(), which the clearing calls before it reads the sectors' bids and nothing changes
 * them between, and it sets the maker's stock and the release from that bid.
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

    /** The big offer of two sellers' and the small one's first try, in units of the bid, and the step every search for an offer that rounds takes: all off a round number, so no offer is one. */
    static final double BIG = 1.9137, SMALL = 0.3719, SMALL_STEP = 0.0137;
    /** How many tries a search for offers that round gets. */
    static final int MIXES = 200;

    /** The two offers of the short fill with several sellers, in units of the bid: the mine's and the city's release (0.6 of the bid together). */
    static final double SHORT_MINE = 0.2113, SHORT_RELEASE = 0.3887;

    /** The clearings sections 1 to 6 make besides the family's: 1, 2, 3, two in 4, two in 5 and two in 6. */
    static final int FIXTURES = 9;

    /** The seeded clearings of offers sized to the bids (section 5), and their seed. */
    static final int SIZED = 10_000;
    static final long SEED = 20261129L;

    /** What the books may differ by, relative: their sums are doubles. */
    static final double CLOSE = 1e-12;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    static boolean near(double a, double b, double rel) {
        return Math.abs(a - b) <= rel * Math.max(Math.abs(a), Math.abs(b));
    }

    /** The old line's share of a whole fill: what x * fill / bid came to when fill == bid. The condition the harness causes, not the clearing's formula. */
    static double oldShare(double asked, double bid) { return asked * bid / bid; }

    /** The old pieces of two offers o1, o2 (O = o1 + o2) of a take x, x * o / O each, do not add up to x in doubles: the condition a mix causes. */
    static boolean piecesMiss(double x, double o1, double o2) {
        double all = o1 + o2;
        return all > 0 && x * o1 / all + x * o2 / all != x;
    }

    static BigDecimal bd(double d) { return new BigDecimal(d); }

    static boolean is(BigDecimal a, double b) { return a.compareTo(bd(b)) == 0; }

    /** The units of the trades that are wanted, summed exactly. */
    static BigDecimal units(List<Trade> trades, Predicate<Trade> which) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Trade t : trades) if (which.test(t)) sum = sum.add(bd(t.units()));
        return sum;
    }

    /** The units of the trades that are wanted as the model sums them: doubles, in the trades' order. */
    static double summed(List<Trade> trades, Predicate<Trade> which) {
        double sum = 0;
        for (Trade t : trades) if (which.test(t)) sum += t.units();
        return sum;
    }

    /** The values of the trades that are wanted (ledgers are doubles, so these are too). */
    static double values(List<Trade> trades, Predicate<Trade> which) {
        double sum = 0;
        for (Trade t : trades) if (which.test(t)) sum += t.value();
        return sum;
    }

    /* ----------------------------------------------------------------------------------------------------------------------------------
       THE CITY'S TRADER
       ---------------------------------------------------------------------------------------------------------------------------------- */

    /** What the mine holds and the city releases, in units, for a whole bid: {stock, release, found (1 or 0), tries}; here a multiple of it each. */
    static DoubleFunction<double[]> fixed(double stock, double release) {
        return bid -> new double[] { stock * bid, release * bid, 1, 0 };
    }

    /** Two offers whose old pieces of the fill miss it: the one that is NaN is searched from `from` of the bid in steps of SMALL_STEP. */
    static DoubleFunction<double[]> pieces(double stock, double release, double from) {
        return bid -> {
            for (int k = 0; k < MIXES; k++) {
                double small = from + k * SMALL_STEP;
                double a = (Double.isNaN(stock) ? small : stock) * bid, b = (Double.isNaN(release) ? small : release) * bid;
                if (piecesMiss(Math.min(bid, bid * (a + b) / bid), a, b)) return new double[] { a, b, 1, k };
            }
            return new double[] { from * bid, from * bid, 0, MIXES };
        };
    }

    /** Two offers a step above and a step below half the bid, that are the bid exactly. */
    static DoubleFunction<double[]> halves(boolean mineHasMore) {
        return bid -> {
            double half = bid / 2, step = Math.ulp(half);
            return new double[] { mineHasMore ? half + step : half - step, mineHasMore ? half - step : half + step, 1, 0 };
        };
    }

    /** A city that bids for the fixture's good alone, or beside the one sector that bids for it, or only releases it, and notes everything it is handed. */
    static final class Trader implements Markets.CityTrader {
        final Game g;
        final Sector maker;
        /** The city's bid when it is alone (NaN: it is chosen from the sector's bid; 0: it does not bid, and releases). */
        final double alone;
        /** What the maker holds and the city releases, once the whole bid is known (fixed(), pieces(), halves()). */
        final DoubleFunction<double[]> picks;

        int calls, positive, steps, tries;
        boolean found = true;
        /** What the sectors bid (summed as the clearing sums them), the sector's, the city's and the whole. */
        double users, userBid, cityBid, whole;
        /** What was picked: the maker's stock and the city's release, in units. */
        double stockSet, releaseSet;
        double stockBefore = Double.NaN, stockAfter = Double.NaN, soldBefore, soldAfter;
        final List<Trade> bought = new ArrayList<>();
        final List<Trade> sold = new ArrayList<>();

        Trader(Game g, Sector maker, double alone, double stockTimes) { this(g, maker, alone, fixed(stockTimes, 0)); }

        Trader(Game g, Sector maker, double alone, DoubleFunction<double[]> picks) {
            this.g = g;
            this.maker = maker;
            this.alone = alone;
            this.picks = picks;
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
            if (whole > 0) {
                double[] pick = picks.apply(whole);
                found = pick[2] > 0;
                tries = (int) pick[3];
                stockSet = pick[0];
                releaseSet = cityBid > 0 ? 0 : pick[1];
                maker.setStock(GOOD, stockSet);
            }
            stockBefore = maker.getStock(GOOD);
            Sector.Output o = maker.output(GOOD);
            soldBefore = o.soldLocal + o.exported;
            return cityBid;
        }

        @Override public double cityOffer(Good good) { return good == GOOD ? releaseSet : 0; }

        @Override public void cityBought(Trade t) { if (t != null) bought.add(t); }

        @Override public void citySold(Trade t) { if (t != null) sold.add(t); }

        @Override public void cityCleared(Good good) {
            if (good != GOOD) return;
            stockAfter = maker.getStock(GOOD);
            Sector.Output o = maker.output(GOOD);
            soldAfter = o.soldLocal + o.exported;
        }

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

    /** The money the ledgers of the maker and the sector hold, for the good or in all: what a clearing moved is the difference of two of these. */
    record Snap(double soldHome, double localSales, double boughtHome, double boughtAbroad, double fromMine, double fromCity, double imports,
                double consumables) {
        Snap minus(Snap o) {
            return new Snap(soldHome - o.soldHome, localSales - o.localSales, boughtHome - o.boughtHome, boughtAbroad - o.boughtAbroad,
                    fromMine - o.fromMine, fromCity - o.fromCity, imports - o.imports, consumables - o.consumables);
        }
    }

    /**
     * The maker's sales of the good at home and in all, and the sector's purchases of it at home and abroad, from the maker, from the city, its
     * imports in all, and the consumables among them: the works' month of them is bought from the world as a service (Sector.buyConsumables()),
     * which is on the import line and in no market's trades.
     */
    static Snap snap(Town t) {
        Sector.Ledger mine = t.maker.pending();
        Sector.Ledger u = t.user == null ? null : t.user.pending();
        return new Snap(mine.soldOf(GOOD).atHome, mine.localSales,
                u == null ? 0 : u.boughtOf(GOOD).atHome, u == null ? 0 : u.boughtOf(GOOD).abroad,
                u == null ? 0 : u.purchasesBySupplier.getOrDefault(t.maker.key(), 0.0),
                u == null ? 0 : u.purchasesBySupplier.getOrDefault(Trade.CITY, 0.0),
                u == null ? 0 : u.imports,
                u == null ? 0 : u.otherInputs.getOrDefault(Sector.CONSUMABLES, 0.0));
    }

    /** What one clearing left: the market's month, the sector's row, the city's trades, the ledgers' moves, kept before the town is cleared again. */
    static final class Run {
        final String label;
        final Town town;
        final Trader trader;
        double bid, offered, imported, userRowBid, userLocal, userImported;
        /** The coal market's month in record order, and every market's, which is what the ledgers across goods are told. */
        List<Trade> trades = List.of(), all = List.of();
        Snap moved;
        Run(String label, Town town, Trader trader) { this.label = label; this.town = town; this.trader = trader; }

        String user() { return town.user == null ? null : town.user.key(); }
        String mine() { return town.maker.key(); }
        double userBid() { return trader.positive > 0 ? trader.userBid : 0; }
        /** What a buyer received from the sellers here, from the world, and what a seller gave to the buyers here (not to the world), exactly. */
        BigDecimal local(String buyer) { return units(trades, t -> t.buyer().equals(buyer) && !t.isImport()); }
        BigDecimal world(String buyer) { return units(trades, t -> t.buyer().equals(buyer) && t.isImport()); }
        BigDecimal gave(String seller) { return units(trades, t -> t.seller().equals(seller) && !t.isExport()); }
        /** What a buyer received here, and all it received, as the model sums them. */
        double here(String buyer) { return summed(trades, t -> t.buyer().equals(buyer) && !t.isImport()); }
        double received(String buyer) { return summed(trades, t -> t.buyer().equals(buyer)); }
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
     * One month's clearing of the town with this trader as its city, kept for section 7. The sector's rows hold the fills of every clearing
     * until the month is banked (Sector.bank()), which these clearings do not do, so what the sector was given is what the rows gained;
     * and so with the ledgers, whose moves are read as the difference of two snapshots.
     */
    static Run run(String label, Town t, Trader tr) {
        t.ready.run();
        t.g.getMarkets().setCity(tr);
        Sector.Input row0 = t.user == null ? null : t.user.inputRow(GOOD);
        double local0 = row0 == null ? 0 : row0.boughtLocal, imported0 = row0 == null ? 0 : row0.imported;
        Snap before = snap(t);
        clear(t.g);
        Run r = new Run(label, t, tr);
        GoodsMarket m = t.market();
        r.bid = m.getBid();
        r.offered = m.getOffered();
        r.imported = m.getImported();
        r.trades = new ArrayList<>(m.getTrades());
        List<Trade> everything = new ArrayList<>();
        for (Good good : Good.values()) if (good.traded()) everything.addAll(t.g.getMarkets().get(good).getTrades());
        r.all = everything;
        r.moved = snap(t).minus(before);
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
        t.ready = () -> {
            // ...the plant orders only for what its shed has room to hold: each clearing's cement fills a third of the shed, and the fourth month it orders no coal
            for (Good made : kilns.goodsMade()) kilns.setStock(made, 0);
            t.g.getMarkets().get(Good.CEMENT).strike(0, 0, kilns.madeAtRate(Good.CEMENT));
        };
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
       THE BOOKS OF ONE CLEARING
       ---------------------------------------------------------------------------------------------------------------------------------- */

    /**
     * What a clearing's trades say, each fact a sentence and whether it holds: the buyers' units against their bids, the sellers against their
     * offers, the sellers against the buyers, the city against the market, and the money of the ledgers against the trades' values. A
     * sentence that starts "fixture:" is a premise, the others are what the clearing owes.
     */
    static Map<String, Boolean> audit(Run r) {
        Map<String, Boolean> f = new LinkedHashMap<>();
        Trader tr = r.trader;
        f.put("fixture: the clearing asked the city for its bid once", tr.calls == 1);
        if (tr.calls != 1) return f;
        String mine = r.mine(), user = r.user();
        boolean covered = r.offered >= r.bid;
        double[] bids = { r.userBid(), tr.cityBid };
        String[] buyers = { user, Trade.CITY };

        f.put("fixture: nobody trades in this market but the mine, the city, the sector and the world",
                r.trades.stream().allMatch(t -> (t.seller().equals(mine) || t.seller().equals(Trade.CITY) || t.isImport())
                        && (t.buyer().equals(user) || t.buyer().equals(Trade.CITY) || t.isExport())));
        f.put("fixture: the market's offers are what the mine held and what the city released", r.offered == tr.stockBefore + tr.releaseSet);

        boolean receipts = true;
        double local = 0, gave = 0;
        for (int i = 0; i < 2; i++) {
            if (!(bids[i] > 0)) continue;
            receipts &= covered ? r.here(buyers[i]) == bids[i] && r.world(buyers[i]).signum() == 0 : near(r.received(buyers[i]), bids[i], CLOSE);
            local += r.here(buyers[i]);
        }
        f.put(covered ? "a covered buyer is given its whole bid at home and nothing from the world, to the bit"
                      : "a short buyer's units at home and from the world add up to its bid", receipts);
        f.put("no seller gave more than it had on offer", r.gave(mine).doubleValue() <= tr.stockBefore * (1 + CLOSE)
                && r.gave(Trade.CITY).doubleValue() <= tr.releaseSet * (1 + CLOSE));
        for (String seller : new String[] { mine, Trade.CITY }) gave += r.gave(seller).doubleValue();
        f.put("the sellers' units are what the buyers received at home", near(gave, local, CLOSE));
        f.put("the city was handed every trade the market recorded for it, as recorded",
                tr.bought.equals(r.trades.stream().filter(t -> t.buyer().equals(Trade.CITY)).toList())
                && tr.sold.equals(r.trades.stream().filter(t -> t.seller().equals(Trade.CITY)).toList()));

        Snap booked = new Snap(
                values(r.trades, t -> t.seller().equals(mine) && !t.isExport()),
                values(r.all, t -> t.seller().equals(mine) && !t.isExport()),
                values(r.trades, t -> t.buyer().equals(user) && !t.isImport()),
                values(r.trades, t -> t.buyer().equals(user) && t.isImport()),
                values(r.all, t -> t.seller().equals(mine) && t.buyer().equals(user)),
                values(r.all, t -> t.seller().equals(Trade.CITY) && t.buyer().equals(user)),
                values(r.all, t -> t.isImport() && t.buyer().equals(user)), 0);
        f.put("the mine's booked sales move by the values of its trades to the buyers",
                near(r.moved.soldHome(), booked.soldHome(), CLOSE) && near(r.moved.localSales(), booked.localSales(), CLOSE));
        if (user != null) {
            f.put("the sector's booked purchases at home, from each supplier, move by the values of its trades",
                    near(r.moved.boughtHome(), booked.boughtHome(), CLOSE) && near(r.moved.fromMine(), booked.fromMine(), CLOSE)
                    && near(r.moved.fromCity(), booked.fromCity(), CLOSE));
            f.put("the sector's booked imports move by the values of its trades from the world (and its consumables)",
                    near(r.moved.boughtAbroad(), booked.boughtAbroad(), CLOSE) && near(r.moved.imports(), booked.imports() + r.moved.consumables(), CLOSE));
        }
        double fell = tr.stockBefore - tr.stockAfter, soldOut = tr.soldAfter - tr.soldBefore;
        f.put("the mine's stock fell by what it sold here and shipped abroad",
                near(fell, soldOut, CLOSE) && (tr.stockBefore > 0) == (soldOut > 0));
        return f;
    }

    /* ----------------------------------------------------------------------------------------------------------------------------------
       THE SECTIONS
       ---------------------------------------------------------------------------------------------------------------------------------- */

    static void section1(Town t, List<Hit> hits) {
        out.println("\n--- 1. the city's whole bid, alone: its import line ---");
        check("fixture: the search finds " + FAMILY + " bids in [4096, 8192) whose old share is low", hits.size() == FAMILY);
        Hit first = hits.get(0);
        out.printf("the first such bid is %.2f, found in %d steps of %s from %s%n", first.x(), first.steps(), STEP, START);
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
        out.printf("x %.12f; the old share %.12f is %d ulp low; the city's local fills sum %s%n",
                x, old, Math.round((x - old) / Math.ulp(x)), r.local(Trade.CITY));

        check("the city bought nothing from the world", !tr.bought.isEmpty() && tr.world() == 0 && tr.bought.stream().noneMatch(Trade::isImport));
        check("...and the market imported nothing, to the bit", r.imported == 0);
        check("...the city's local fills sum to x exactly, with nothing from the world", is(r.local(Trade.CITY), x) && r.world(Trade.CITY).signum() == 0);

        out.printf("%nthe family: %d bids, each cleared in its own month%n", FAMILY);
        int clean = 0, low = 0, covered = 0, exact = 0, whole = 0;
        for (int i = 0; i < hits.size(); i++) {
            Hit h = hits.get(i);
            Run f = run("section 1, family " + (i + 1), t, new Trader(t.g, t.maker, h.x(), COVERS));
            if (oldShare(h.x(), h.x()) < h.x()) low++;
            if (f.bid == h.x() && f.trader.positive == 0) exact++;
            if (f.offered >= h.x()) covered++;
            if (f.imported == 0 && f.trader.world() == 0) clean++;
            if (is(f.local(Trade.CITY), h.x()) && f.world(Trade.CITY).signum() == 0) whole++;
            out.printf("  %d. x %.2f after %d steps (%d in all): imported %s, the city's world units %s, its local units %s%n",
                    i + 1, h.x(), h.steps(), h.total(), f.imported, f.trader.world(), f.local(Trade.CITY));
        }
        check("fixture: each family bid is the market's whole bid, to the bit, and the old share of each is low",
                exact == FAMILY && low == FAMILY);
        check("fixture: the maker's offers cover each", covered == FAMILY);
        check("every one of the " + FAMILY + " bids was filled at home with nothing imported, to the bit", clean == FAMILY);
        check("...and the city's trades sum to each of the " + FAMILY + " bids exactly", whole == FAMILY);
        out.println("the family has " + hits.size() + " bids, " + clean + " of them filled whole at home");
    }

    static void section2(Town t) {
        out.println("\n--- 2. a sector's whole bid beside the city: its import line and the city's ---");
        check("fixture: the town has a sector that bids for the good, and it buys no stock ahead", t.user != null && !t.user.buysAhead(GOOD));
        if (t.user == null) return;
        Run r = run("section 2", t, new Trader(t.g, t.maker, Double.NaN, COVERS));
        Trader tr = r.trader;
        double b = tr.userBid, c = tr.cityBid, total = b + c;
        String user = t.user.key();
        check("fixture: the sector is the only bidder here but the city", tr.positive == 1 && tr.users == b && b > 0);
        check("fixture: the sector's bid is b, to the bit", r.userRowBid == b);
        check("fixture: the city bids c = k ulps of b, k found within " + MOST_ULPS, c > 0 && tr.steps >= 1 && tr.steps <= MOST_ULPS && c == tr.steps * Math.ulp(b));
        check("fixture: the market's bid is B = b + c, to the bit", r.bid == total);
        check("fixture: the maker's offers cover it", r.offered >= total);
        double old = oldShare(b, total);
        check("fixture: the old share (b * B) / B of the sector's bid is a step low", old < b);
        out.printf("b %.12f; c = %d ulp = %.6e; B %.12f; the old share %.12f, so the old line booked %.6e from the world%n",
                b, tr.steps, c, total, old, b - old);

        check("the sector imported nothing, to the bit", r.userImported == 0 && r.world(user).signum() == 0);
        check("...the market imported nothing, to the bit", r.imported == 0);
        check("...the city bought nothing from the world", !tr.bought.isEmpty() && tr.bought.stream().noneMatch(Trade::isImport));
        check("...the sector's receipts at home are its bid b, exactly", is(r.local(user), b));
        check("...and the city's receipts at home are its bid c, exactly", is(r.local(Trade.CITY), c) && r.world(Trade.CITY).signum() == 0);
    }

    static void section3(Town t, List<Hit> hits) {
        out.println("\n--- 3. the lone seller offering twice the bid: the one trade is the bid ---");
        Hit pick = null;
        int index = 0;
        for (int i = 0; i < hits.size() && pick == null; i++) {
            double x = hits.get(i).x();
            if (oldShare(x, x) < x && oldShare(x, COVERS * x) < x) { pick = hits.get(i); index = i; }
        }
        if (pick == null) { check("fixture: a family bid x has both (x * x) / x and (x * 2x) / 2x a step low", false); return; }
        double x = pick.x();
        check("fixture: x * (2x) / (2x) < x in doubles, as (x * x) / x < x is, for the bid x of " + (index == 0 ? "section 1" : "family " + (index + 1)),
                oldShare(x, COVERS * x) < x && oldShare(x, x) < x);
        out.printf("x %.12f; (x * 2x) / 2x is %d ulp low%s%n", x, Math.round((x - oldShare(x, COVERS * x)) / Math.ulp(x)),
                index == 0 ? ", section 1's first x" : ", not section 1's first x, which fails the premise of the lone seller");
        Run r = run("section 3, the lone seller", t, new Trader(t.g, t.maker, x, COVERS));
        Trader tr = r.trader;
        check("fixture: the city bids x alone, and the mine holds 2x and offers it, its one seller",
                tr.positive == 0 && r.bid == x && tr.stockBefore == COVERS * x && r.offered == COVERS * x);
        check("the mine gave the city x, not a step less, in the one trade it made",
                is(r.gave(r.mine()), x) && r.trades.stream().filter(tt -> tt.seller().equals(r.mine()) && !tt.isExport()).count() == 1);
        check("...and nothing was bought from the world: no import trade, to the bit", r.world(Trade.CITY).signum() == 0 && r.imported == 0);
    }

    static void section4(Town t) {
        out.println("\n--- 4. the mine and the city's release, the bid covered: the pieces add up to it ---");
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        String user = t.user.key();
        for (int variant = 0; variant < 2; variant++) {
            boolean mineSmall = variant == 0;
            Run r = run("section 4, " + (mineSmall ? "the mine has less on offer" : "the city's release has less on offer"), t,
                    new Trader(t.g, t.maker, 0, mineSmall ? pieces(Double.NaN, BIG, SMALL) : pieces(BIG, Double.NaN, SMALL)));
            Trader tr = r.trader;
            double b = tr.userBid;
            out.printf("%n%s: the bid b %.12f, the mine holds %.12f, the city releases %.12f, found in %d tries; the mine gave %s, the release %s%n",
                    r.label, b, tr.stockSet, tr.releaseSet, tr.tries + 1, r.gave(r.mine()), r.gave(Trade.CITY));
            check("fixture: the sector alone bids, the city releases, and their old pieces miss the bid (" + r.label + ")",
                    tr.found && tr.positive == 1 && tr.cityBid == 0 && r.bid == b && piecesMiss(b, tr.stockSet, tr.releaseSet));
            check("fixture: the offers are unequal, together cover the bid, and the one with more is " + (mineSmall ? "the release" : "the mine"),
                    tr.stockSet > 0 && tr.releaseSet > 0 && r.offered >= r.bid && (tr.releaseSet > tr.stockSet) == mineSmall);
            check("both sellers gave, and their units add up to the sector's bid, as its row sums them, to the bit",
                    r.gave(r.mine()).signum() > 0 && r.gave(Trade.CITY).signum() > 0 && r.here(user) == b);
            check("...and nothing was imported, to the bit", r.imported == 0 && r.world(user).signum() == 0);
        }
    }

    /** Seeded clearings of two to four sellers and as many buyers, the offers sized so that they sum to the bids in doubles. */
    static void sized() {
        java.util.Random random = new java.util.Random(SEED);
        int clearings = 0, sliver = 0, over = 0, imported = 0;
        while (clearings < SIZED) {
            int n = 2 + random.nextInt(3), m = 2 + random.nextInt(3);
            double[] bids = new double[m], offers = new double[n], gave = new double[n];
            double bid = 0, offered = 0;
            for (int j = 0; j < m; j++) bid += bids[j] = random.nextDouble();
            for (int i = 0; i < n - 1; i++) offered += offers[i] = bid * random.nextDouble() / n;
            offers[n - 1] = bid - offered;
            if (offered + offers[n - 1] != bid) continue;
            clearings++;
            double[] left = offers.clone(), capped = offers.clone();
            boolean cut = false;
            for (int j = 0; j < m; j++) {
                if (Markets.handOver(bids[j], true, offers, bid, left, (i, units) -> gave[i] += units) != 0) imported++;
                cut |= Markets.handOver(bids[j], false, offers, bid, capped, (i, units) -> { }) > 0;
            }
            if (cut) sliver++;
            for (int i = 0; i < n; i++) if (gave[i] > offers[i] * (1 + CLOSE)) over++;
        }
        check("fixture: in " + sliver + " of " + SIZED + " clearings of offers sized to the bids, sellers held to what they have left leave a sliver", sliver > 0);
        check("...and where the offers cover the bids nothing is left to import in any of them (" + imported + " were)", imported == 0);
        check("...with no seller past its offer but by a rounding (" + over + " were)", over == 0);
    }

    static void section5(Town t) {
        out.println("\n--- 5. two offers that are the bid, exactly: both sold whole, nothing imported ---");
        double tick = Math.scalb(1.0, -53);
        for (boolean more : new boolean[] { true, false }) {
            double[] offers = { more ? 0.5 + tick : 0.5 - tick, more ? 0.5 - tick : 0.5 + tick }, gave = new double[2];
            double unfilled = Markets.handOver(1, true, offers, offers[0] + offers[1], offers.clone(), (i, units) -> gave[i] += units);
            check("a bid of 1 on " + (more ? "1/2 + 2^-53 and 1/2 - 2^-53" : "1/2 - 2^-53 and 1/2 + 2^-53") + ": both given whole, nothing left to import",
                    unfilled == 0 && gave[0] == offers[0] && gave[1] == offers[1]);
        }
        sized();
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        String user = t.user.key();
        for (boolean more : new boolean[] { true, false }) {
            Run r = run("section 5, the " + (more ? "mine" : "release") + " a step above half the bid", t, new Trader(t.g, t.maker, 0, halves(more)));
            Trader tr = r.trader;
            BigDecimal digit = bd(Math.ulp(tr.userBid));
            check("fixture: the two offers are the bid exactly, neither a whole number of its last digit (" + r.label + ")",
                    tr.positive == 1 && r.bid == tr.userBid && bd(tr.stockSet).add(bd(tr.releaseSet)).compareTo(bd(tr.userBid)) == 0
                    && bd(tr.stockSet).remainder(digit).signum() != 0 && bd(tr.releaseSet).remainder(digit).signum() != 0);
            check("both offers were sold whole, to the bit", is(r.gave(r.mine()), tr.stockSet) && is(r.gave(Trade.CITY), tr.releaseSet));
            check("...and nothing was imported, to the bit", r.imported == 0 && r.world(user).signum() == 0);
        }
    }

    static void section6(Town t) {
        out.println("\n--- 6. the short fill stays pro rata: the offers do not cover the bids ---");
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        Run r = run("section 6, two buyers", t, new Trader(t.g, t.maker, Double.NaN, SHORT));
        Trader tr = r.trader;
        double b = tr.userBid, c = tr.cityBid;
        String user = t.user.key();
        check("fixture: the same two bidders, the sector's b and the city's c", tr.positive == 1 && b > 0 && c > 0 && r.userRowBid == b && r.bid == b + c);
        check("fixture: the maker's offers do not cover the bids", r.offered < r.bid && r.offered > 0);
        double fraction = r.offered / r.bid;
        double userLocal = r.local(user).doubleValue(), userWorld = r.world(user).doubleValue();
        double cityLocal = r.local(Trade.CITY).doubleValue(), cityWorld = r.world(Trade.CITY).doubleValue();
        out.printf("offered %.9f of %.9f bid, %.6f of it; the sector got %.9f at home and %.9f abroad; the city %.6e and %.6e%n",
                r.offered, r.bid, fraction, userLocal, userWorld, cityLocal, cityWorld);
        check("the sector's local share of its bid is offered / bid", near(userLocal / b, fraction, CLOSE));
        check("...and so is the city's of its bid", near(cityLocal / c, fraction, CLOSE));
        check("...the sector's row at home is what its trades say", near(r.userLocal, userLocal, CLOSE));
        check("...the sector's units at home and from the world add up to its bid b, as its row sums them, to the bit", r.received(user) == b);
        check("...and the city's to its bid c", r.received(Trade.CITY) == c);
        check("...and the market's imports are the sector's and the city's", near(r.imported, userWorld + cityWorld, CLOSE));

        Run two = run("section 6, two sellers", t, new Trader(t.g, t.maker, 0, pieces(SHORT_MINE, Double.NaN, SHORT_RELEASE)));
        tr = two.trader;
        b = tr.userBid;
        fraction = two.offered / two.bid;
        double got = two.here(user);
        out.printf("b %.12f; offered %.12f (%.6f of it); the sector got %.12f at home and %.12f abroad; the mine gave %s, the release %s%n",
                b, two.offered, fraction, got, two.world(user).doubleValue(), two.gave(two.mine()), two.gave(Trade.CITY));
        check("fixture: the sector alone bids, the city releases, the offers do not cover the bid, and their old pieces miss the fill",
                tr.found && tr.positive == 1 && tr.cityBid == 0 && two.bid == b && tr.stockSet > 0 && tr.releaseSet > 0 && two.offered < b
                && piecesMiss(b * two.offered / b, tr.stockSet, tr.releaseSet));
        check("the sector's units at home are its share of the bid, offered / bid of it, as its row sums them, to the bit", got == b * two.offered / b);
        check("...the world sold it the rest: home and abroad add up to its bid, to the bit", two.received(user) == b && two.world(user).signum() > 0);
        check("...and each seller gave its share of the fill, in proportion to what it offered",
                near(two.gave(two.mine()).doubleValue() / got, tr.stockSet / two.offered, CLOSE)
                && near(two.gave(Trade.CITY).doubleValue() / got, tr.releaseSet / two.offered, CLOSE));
    }

    static void section7() {
        out.println("\n--- 7. the books of every clearing above ---");
        check("fixture: sections 1 to 6 cleared " + (FAMILY + FIXTURES) + " months, each with the maker's stock read before and after", runs.size() == FAMILY + FIXTURES);
        Map<String, int[]> tally = new LinkedHashMap<>();
        List<String> broken = new ArrayList<>();
        for (Run r : runs) {
            for (Map.Entry<String, Boolean> e : audit(r).entrySet()) {
                int[] c = tally.computeIfAbsent(e.getKey(), k -> new int[2]);
                c[0]++;
                if (e.getValue()) c[1]++; else broken.add("  " + r.label + ": " + e.getKey());
            }
        }
        for (Map.Entry<String, int[]> e : tally.entrySet()) {
            int[] c = e.getValue();
            check(e.getKey() + ", in " + c[1] + " of " + c[0] + " clearings", c[0] > 0 && c[1] == c[0]);
        }
        for (String line : broken) out.println(line);
    }

    /* ----------------------------------------------------------------------------------------------------------------------------------
       THE DRAWS (MKR2)
       ---------------------------------------------------------------------------------------------------------------------------------- */

    /** The good two sectors make, and how many seeded draws of it are quoted and taken, what each shed holds at most, and how far past the two a draw may ask. */
    static final Good TWICE = Good.COPPER;
    static final int DRAWS = 2_000;
    static final double SHED = 9_000, PAST = 1.5;

    /** Where the search for a lone maker's draw starts: high in [4096, 8192), where x * s / s is a step off more often than low in it. */
    static final double LONE = 7_000.5;

    /** What one draw did: the quote before it, the draw, its trades in order, what the sheds held before and after, and the sale and the purchase it booked. */
    record Drawn(Markets.Draw quote, Markets.Draw draw, List<Trade> local, List<Trade> world, double[] before, double[] after, double sold, double bought) {
        double gave() { return summed(local, t -> true); }
        BigDecimal exactly() { return units(local, t -> true); }
        /** Each shed fell by what it gave, and never below nothing. */
        boolean shedsMoved(List<Sector> makers) {
            for (int i = 0; i < before.length; i++) {
                double give = 0;
                for (Trade t : local) if (t.seller().equals(makers.get(i).key())) give += t.units();
                if (after[i] != Math.max(0, before[i] - give)) return false;
            }
            return true;
        }
    }

    static List<Sector> makersOf(Game g, Good good) {
        List<Sector> makers = new ArrayList<>();
        for (Sector s : g.getSectors().all()) if (s.isMaker(good)) makers.add(s);
        return makers;
    }

    static double soldHome(List<Sector> makers, Good good) {
        double sold = 0;
        for (Sector s : makers) sold += s.pending().soldOf(good).atHome;
        return sold;
    }

    /** A quote of `units` with `ahead` drawn first, then the two draws, by the railway's sector (it draws its coal this way), off sheds holding `stocks`. */
    static Drawn draw(Game g, Good good, double units, double[] stocks, double ahead) {
        List<Sector> makers = makersOf(g, good);
        double[] before = new double[makers.size()], after = new double[makers.size()];
        for (int i = 0; i < before.length; i++) makers.get(i).setStock(good, stocks[i]);
        Sector buyer = g.getSectors().freight();
        GoodsMarket m = g.getMarkets().get(good);
        Markets.Draw quote = g.getMarkets().quote(good, units, g.getSectors(), ahead);
        if (ahead > 0) g.getMarkets().draw(good, buyer, null, ahead, g.getSectors());
        for (int i = 0; i < before.length; i++) before[i] = makers.get(i).getStock(good);
        int made = m.monthsDraws().size();
        double sold = soldHome(makers, good), bought = buyer.pending().boughtOf(good).atHome;
        Markets.Draw d = g.getMarkets().draw(good, buyer, null, units, g.getSectors());
        List<Trade> local = new ArrayList<>(), world = new ArrayList<>();
        for (Trade t : m.monthsDraws().subList(made, m.monthsDraws().size())) (t.isImport() ? world : local).add(t);
        for (int i = 0; i < after.length; i++) after[i] = makers.get(i).getStock(good);
        return new Drawn(quote, d, local, world, before, after, soldHome(makers, good) - sold, buyer.pending().boughtOf(good).atHome - bought);
    }

    /** A draw whose old piece from a lone maker holding BIG of it is a step low, or a step high. */
    static double stepOff(boolean low) {
        for (int k = 0; k < MIXES; k++) {
            double x = LONE + k * STEP, piece = x * (BIG * x) / (BIG * x);
            if (low ? piece < x : piece > x) return x;
        }
        return Double.NaN;
    }

    static void section8(Town t) {
        out.println("\n--- 8. the draw hands over what it says it took, and the quote is the draw (MKR2) ---");
        List<Sector> one = makersOf(t.g, GOOD), two = makersOf(t.g, TWICE);
        double price = t.market().getLocalPrice(), pair = t.g.getMarkets().get(TWICE).getLocalPrice();
        check("fixture: one sector makes the fixture's good and two make " + TWICE + ", both priced, and the world sells both",
                one.size() == 1 && two.size() == 2 && GOOD.importable() && TWICE.importable() && price > 0 && pair > 0);
        if (one.size() != 1 || two.size() != 2) return;
        for (boolean low : new boolean[] { true, false }) {
            double x = stepOff(low);
            String side = low ? "low" : "high";
            check("fixture: the shed holds s = " + BIG + " x, and x * s / s is a step " + side, !Double.isNaN(x));
            Drawn d = draw(t.g, GOOD, x, new double[] { BIG * x }, 0);
            check("the lone maker gave x in one trade, to the bit, as the draw says, and nothing was imported (a step " + side + ")",
                    d.local().size() == 1 && d.gave() == x && d.draw().local() == x && d.draw().units() == x && d.draw().imported() == 0 && d.world().isEmpty());
            check("...its shed fell by x, and it booked x at the price, as its buyer did",
                    d.shedsMoved(one) && d.after()[0] == BIG * x - x && near(d.sold(), x * price, CLOSE) && near(d.bought(), d.sold(), CLOSE));
            check("...and the quote before it was the draw, to the bit", d.quote().equals(d.draw()));
        }

        for (boolean firstMore : new boolean[] { true, false }) {
            double x = START, big = BIG * x, small = Double.NaN;
            for (int k = 0; k < MIXES && Double.isNaN(small); k++) {
                double o = (SMALL + k * SMALL_STEP) * x;
                if (piecesMiss(x, firstMore ? big : o, firstMore ? o : big)) small = o;
            }
            String who = two.get(firstMore ? 0 : 1).key() + " holds more";
            check("fixture: the two makers' old pieces do not add up to the draw (" + who + ")", !Double.isNaN(small));
            Drawn d = draw(t.g, TWICE, x, firstMore ? new double[] { big, small } : new double[] { small, big }, 0);
            check("both gave, and their units add up to the draw, as the model sums them, to the bit (" + who + ")",
                    d.local().size() == 2 && d.gave() == x && d.draw().local() == x && d.draw().imported() == 0 && d.world().isEmpty());
            check("...pro rata to what each held", d.local().size() == 2
                    && near(d.local().get(0).units() / d.before()[0], d.local().get(1).units() / d.before()[1], CLOSE));
            check("...the sheds fell by it, and the sales and the purchase were its value",
                    d.shedsMoved(two) && near(d.sold(), x * pair, CLOSE) && near(d.bought(), d.sold(), CLOSE));
            check("...and the quote before it was the draw, to the bit", d.quote().equals(d.draw()));
        }

        // Past what they hold: the old piece of a shed's whole stock, h * s / h, is a step low for one of the two.
        double s1 = BIG * START, s2 = Double.NaN;
        for (int k = 0; k < MIXES && Double.isNaN(s2); k++) {
            double o = (SMALL + k * SMALL_STEP) * START, h = s1 + o;
            if (h * s1 / h < s1 || h * o / h < o) s2 = o;
        }
        Drawn d = draw(t.g, TWICE, PAST * (s1 + s2), new double[] { s1, s2 }, 0);
        check("fixture: the draw is past what the two hold, and the old piece of one shed's whole stock is a step low", !Double.isNaN(s2) && d.draw().units() > s1 + s2);
        check("each shed was sold whole, to the bit, and nothing is left in either",
                d.local().size() == 2 && d.local().get(0).units() == s1 && d.local().get(1).units() == s2 && d.after()[0] == 0 && d.after()[1] == 0);
        check("...the draw says what they held, and the world sold the rest", d.draw().local() == s1 + s2
                && d.draw().imported() == d.draw().units() - d.draw().local() && summed(d.world(), w -> true) == d.draw().imported());
        check("...and the quote before it was the draw, to the bit", d.quote().equals(d.draw()));

        // A run's invoice quotes an order on what the orders before it leave (takenAhead): the second draw takes the shed's rest.
        double x = stepOff(true);
        Drawn after = draw(t.g, GOOD, BIG * x, new double[] { BIG * x }, x);
        check("fixture: an order a step low by the old piece drawn first, and one after it for more than it leaves",
                after.before()[0] < BIG * x && after.draw().local() > 0 && after.draw().imported() > 0);
        check("the quote of the second, the first's units ahead of it, was its draw, to the bit", after.quote().equals(after.draw()));
        Drawn afterTwo = draw(t.g, TWICE, START / 2, new double[] { BIG * START, SMALL * START }, SMALL * START);
        check("...and so from two makers", afterTwo.quote().equals(afterTwo.draw()) && afterTwo.local().size() == 2 && afterTwo.world().isEmpty());

        // REV-MKR2's own: the pieces are the draw to half its last digit, and added up as doubles they are a step under it.
        double stepOver = Math.nextUp(1.0), dust = Math.nextDown(0x1p-52);
        Drawn split = draw(t.g, TWICE, stepOver, new double[] { 2, dust }, 0);
        check("fixture: two makers' pieces are half a last digit under the draw, and their sum as the model adds them is a step under it",
                split.local().size() == 2 && bd(stepOver).subtract(split.exactly()).compareTo(bd(Math.ulp(1.0) / 2)) == 0 && split.gave() == 1);
        check("the draw says the sum of its trades, as the model adds them, to the bit, and nothing was imported",
                split.draw().local() == split.gave() && split.draw().units() == stepOver && split.draw().imported() == 0 && split.world().isEmpty());
        check("...the sheds fell by them, and the quote before it was the draw, to the bit", split.shedsMoved(two) && split.quote().equals(split.draw()));

        java.util.Random random = new java.util.Random(SEED);
        int quoted = 0, booked = 0, sheds = 0, covered = 0, gave = 0, whole = 0, miss = 0;
        for (int i = 0; i < DRAWS; i++) {
            double a = SHED * random.nextDouble(), b = SHED * random.nextDouble(), units = PAST * (a + b) * random.nextDouble();
            Drawn seeded = draw(t.g, TWICE, units, new double[] { a, b }, 0);
            double local = Math.min(units, a + b);
            boolean holds = units < a + b;
            if (holds) covered++;
            if (piecesMiss(local, a, b)) miss++;
            if (seeded.quote().equals(seeded.draw())) quoted++;
            if (seeded.shedsMoved(two)) sheds++;
            if (seeded.draw().local() == seeded.gave()) gave++;
            if (seeded.exactly().subtract(bd(local)).abs().compareTo(bd(Math.ulp(local) / 2)) <= 0) whole++;
            if (seeded.draw().imported() == (holds ? 0 : units - (a + b)) && seeded.world().isEmpty() == holds
                    && summed(seeded.world(), w -> true) == seeded.draw().imported()) booked++;
        }
        check("fixture: of " + DRAWS + " seeded draws " + covered + " are covered, " + (DRAWS - covered) + " are past the sheds, and " + miss + " miss by the old pieces",
                covered > 0 && covered < DRAWS && miss > 0);
        check("in every one the draw says the sum of its trades, as the model adds them, to the bit (" + gave + ")", gave == DRAWS);
        check("...and they are the units asked of the makers, exactly, to half their last digit (" + whole + ")", whole == DRAWS);
        check("...the quote before it was the draw, to the bit (" + quoted + ")", quoted == DRAWS);
        check("...each shed fell by what it gave, and none below nothing (" + sheds + ")", sheds == DRAWS);
        check("...and the world sold what was past the sheds, and nothing where they held it (" + booked + ")", booked == DRAWS);
    }

    public static void main(String[] args) {
        out.println("=== MarketClearCheck: a market with offers enough fills every bid whole, and the buyer imports nothing (MKR1) ===\n");
        Town alone = town("alone");
        List<Hit> hits = hits(FAMILY);
        section1(alone, hits);
        Town beside = cementTown("beside");
        section2(beside);
        section3(alone, hits);
        section4(beside);
        section5(beside);
        section6(beside);
        section7();
        section8(town("drawn"));
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
