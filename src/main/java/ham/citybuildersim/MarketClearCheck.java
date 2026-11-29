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
 * A market that has offers enough gives every buyer its whole bid, and not one step less (MKR1); and every receipt is the bookings.
 *
 * WHY. Markets.clear() took each buyer's share of the local fill as bid * fill / bid, and with the offers covering the bids (fill == bid)
 * that product rounds, and the quotient comes out a step low in a few bids in a hundred. The step was bought from the world: RefineryCheck's
 * town imported 9.09e-13 barrels (2^-40) against "imported == 0", an import the city's own makers could have filled. The mend is
 * Markets.share() (the whole bid when fill >= bid, the pro rata share when not) and Markets.handOver() (each buyer's take given seller by
 * seller on the grid of its bid's last digit, the seller with most on offer the rest, none past its offer), and the import line books the
 * bid less what was given. So the trades ARE the receipts: a covered buyer's units sum to its bid exactly and it imports nothing; a short
 * fill's local and imported units sum to the bid exactly. This harness causes the cases the mend is for: bids chosen so that the old pieces
 * are a step low, sellers holding more than the bids, and the real clearing; and it sums the month's trades with BigDecimal, never with a
 * tolerance of an ulp, which is how a step went by unseen once.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. THE CITY'S WHOLE BID, ALONE. With the city the only bidder, its bid x chosen so (x * x) / x < x, and a maker holding twice x, the city
 *      buys nothing from the world and the market imports nothing, and the city's trades sum to x exactly; and so for a family of such x.
 *
 *   2. A SECTOR'S WHOLE BID BESIDE THE CITY. The same with a sector the only other bidder, its bid b and the city's c chosen so that, with
 *      B = b + c, (b * B) / B < b: both are given their bids exactly, the sector imports nothing, the city buys nothing from the world.
 *
 *   3. THE PARTIAL FILL STAYS PRO RATA. With the maker holding half of B, both buyers get the same fraction of their bids at home, the rest
 *      from the world, and local plus imported is the bid, exactly: the mend must not turn a short fill into a whole one.
 *
 *   4. THE LONE SELLER OFFERING TWICE THE BID. The city alone bidding x, the maker holding 2x, with x * (2x) / (2x) < x in doubles (it is
 *      the same quotient as (x * x) / x, a power of two being exact): the one trade is x, to the bit, and the books agree.
 *
 *   5. SEVERAL SELLERS, THE BID COVERED. The sector's bid, the maker's stock and the city's release unequal and not round, chosen so the
 *      pro rata pieces bid * o / O do not add up to the bid in doubles: the trades of the two sellers sum to the bid, exactly, in both orders
 *      of who has more on offer. The scan for a good with two maker sectors and a user apart from them is printed.
 *
 *   6. THE CITY'S RELEASE ALONE. The maker holding none, the city releasing R >= the bid chosen so (b * R) / R < b: the sector's receipts
 *      are its bid, exactly, all from the release, which gave no more than R, and citySold was handed exactly those units.
 *
 *   7. A SHORT FILL WITH SEVERAL SELLERS. Offers summing to about 0.6 of the bid: local plus imported is the bid, exactly, the local share
 *      is offered / bid, no seller gave past its offer.
 *
 *   8. THE BOOKS OF EVERY CLEARING ABOVE. In each: every buyer's receipts exact (covered: its bid at home and nothing abroad; short: local
 *      plus imported is the bid); no seller past its offer; the market's local trades are the buyers' receipts at home; in a covered
 *      clearing the sellers' units given are the sum of the bids; the city was handed what the market recorded; the money each side booked
 *      (Sector.bookSale, Sector.bookPurchase: the sales, the purchases from each supplier, the imports) moved by the values of the trades;
 *      and the maker's stock fell by what it sold and shipped.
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

    /** The city's release where it is alone, in units of the bid, before the search for one whose old piece is low steps it up. */
    static final double RELEASE = 1.5;

    /** The two offers of the short fill with several sellers, in units of the bid: the mine's and the city's release (0.6 of the bid together). */
    static final double SHORT_MINE = 0.2113, SHORT_RELEASE = 0.3887;

    /** The clearings sections 1 to 7 make besides the family's: 1, 2, 3, 4, two in 5, 6 and 7. */
    static final int FIXTURES = 8;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    static boolean near(double a, double b, double rel) {
        return Math.abs(a - b) <= rel * Math.max(Math.abs(a), Math.abs(b));
    }

    /** The old line's share of a whole fill: what x * fill / bid came to when fill == bid. The condition the harness causes, not the clearing's formula. */
    static double oldShare(double asked, double bid) { return asked * bid / bid; }

    /** The old pieces of two offers o1, o2 (O = o1 + o2) of a whole bid x, x * o / O each, do not add up to x in doubles: the condition a mix causes. */
    static boolean piecesMiss(double x, double o1, double o2) {
        double all = o1 + o2;
        if (!(all > 0)) return false;
        return bd(x * o1 / all).add(bd(x * o2 / all)).compareTo(bd(x)) != 0;
    }

    static BigDecimal bd(double d) { return new BigDecimal(d); }

    static boolean is(BigDecimal a, double b) { return a.compareTo(bd(b)) == 0; }

    /** The units of the trades that are wanted, summed exactly. */
    static BigDecimal units(List<Trade> trades, Predicate<Trade> which) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Trade t : trades) if (which.test(t)) sum = sum.add(bd(t.units()));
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

    /** What the mine holds and the city releases as multiples of the whole bid, for a whole bid: {stock times, release times, found (1 or 0), tries}. */
    static DoubleFunction<double[]> fixed(double stock, double release) {
        return bid -> new double[] { stock, release, 1, 0 };
    }

    /** Two offers whose old pieces miss the bid: the one that is NaN is the small one, searched from SMALL in steps of SMALL_STEP. */
    static DoubleFunction<double[]> pieces(double stock, double release) {
        return bid -> {
            for (int k = 0; k < MIXES; k++) {
                double small = SMALL + k * SMALL_STEP;
                double a = Double.isNaN(stock) ? small : stock, b = Double.isNaN(release) ? small : release;
                if (piecesMiss(bid, a * bid, b * bid)) return new double[] { a, b, 1, k };
            }
            return new double[] { Double.isNaN(stock) ? SMALL : stock, Double.isNaN(release) ? SMALL : release, 0, MIXES };
        };
    }

    /** The city's release alone, from RELEASE of the bid, stepped up until its old piece (b * R) / R is a step low. */
    static DoubleFunction<double[]> lowRelease() {
        return bid -> {
            for (int k = 0; k < MIXES; k++) {
                double times = RELEASE + k * SMALL_STEP;
                if (oldShare(bid, times * bid) < bid) return new double[] { 0, times, 1, k };
            }
            return new double[] { 0, RELEASE, 0, MIXES };
        };
    }

    /** A city that bids for the fixture's good alone, or beside the one sector that bids for it, or only releases it, and notes everything it is handed. */
    static final class Trader implements Markets.CityTrader {
        final Game g;
        final Sector maker;
        /** The city's bid when it is alone (NaN: it is chosen from the sector's bid; 0: it does not bid, and releases). */
        final double alone;
        /** What the maker holds and the city releases, once the whole bid is known (fixed(), pieces(), lowRelease()). */
        final DoubleFunction<double[]> picks;

        int calls, positive, steps, tries;
        boolean found = true;
        /** What the sectors bid (summed as the clearing sums them), the sector's, the city's and the whole. */
        double users, userBid, cityBid, whole;
        /** What was picked: the multiples of the whole bid, and the maker's stock and the city's release set from them. */
        double stockTimes, releaseTimes, stockSet, releaseSet;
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
                stockTimes = pick[0];
                releaseTimes = pick[1];
                found = pick[2] > 0;
                tries = (int) pick[3];
                stockSet = stockTimes * whole;
                releaseSet = cityBid > 0 ? 0 : releaseTimes * whole;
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
     * One month's clearing of the town with this trader as its city, kept for section 8. The sector's rows hold the fills of every clearing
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
     * What a clearing's trades say, each fact a sentence and whether it holds: the receipts exactly (BigDecimal, compareTo), the sellers
     * against their offers, the market against the buyers, the sellers against the bids, the city against the market, and the money of the
     * ledgers against the trades' values. A sentence that starts "fixture:" is a premise, the others are what the clearing owes.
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
        BigDecimal local = BigDecimal.ZERO, bidSum = BigDecimal.ZERO;
        for (int i = 0; i < 2; i++) {
            if (!(bids[i] > 0)) continue;
            BigDecimal got = r.local(buyers[i]), abroad = r.world(buyers[i]);
            receipts &= covered ? is(got, bids[i]) && abroad.signum() == 0 : got.add(abroad).compareTo(bd(bids[i])) == 0;
            local = local.add(got);
            bidSum = bidSum.add(bd(bids[i]));
        }
        f.put(covered ? "a covered buyer is given its whole bid at home and nothing from the world, to the bit"
                      : "a short buyer's receipts at home and from the world add up to its bid, to the bit", receipts);
        f.put("no seller gave more than it had on offer, to the bit",
                r.gave(mine).compareTo(bd(tr.stockBefore)) <= 0 && r.gave(Trade.CITY).compareTo(bd(tr.releaseSet)) <= 0);
        f.put("the market's local trades add up to what the buyers received at home, to the bit",
                units(r.trades, t -> !t.isImport() && !t.isExport()).compareTo(local) == 0);
        if (covered) f.put("in a covered clearing the sellers' units given are the sum of the bids, to the bit",
                r.gave(mine).add(r.gave(Trade.CITY)).compareTo(bidSum) == 0);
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
        f.put("the mine's booked sales move by the values of its trades to the buyers, to 1e-12",
                near(r.moved.soldHome(), booked.soldHome(), 1e-12) && near(r.moved.localSales(), booked.localSales(), 1e-12));
        if (user != null) {
            f.put("the sector's booked purchases at home, from each supplier, move by the values of its trades, to 1e-12",
                    near(r.moved.boughtHome(), booked.boughtHome(), 1e-12) && near(r.moved.fromMine(), booked.fromMine(), 1e-12)
                    && near(r.moved.fromCity(), booked.fromCity(), 1e-12));
            f.put("the sector's booked imports move by the values of its trades from the world (and its consumables), to 1e-12",
                    near(r.moved.boughtAbroad(), booked.boughtAbroad(), 1e-12) && near(r.moved.imports(), booked.imports() + r.moved.consumables(), 1e-12));
        }
        double fell = tr.stockBefore - tr.stockAfter, soldOut = tr.soldAfter - tr.soldBefore;
        f.put("the mine's stock fell by what it sold here and shipped abroad, to 1e-12",
                near(fell, soldOut, 1e-12) && (tr.stockBefore > 0) == (soldOut > 0));
        return f;
    }

    /** One clearing's books, a line each. */
    static void show(Run r) {
        for (Map.Entry<String, Boolean> e : audit(r).entrySet()) check(e.getKey(), e.getValue());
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

    static void section3(Town t) {
        out.println("\n--- 3. the partial fill stays pro rata: the offers do not cover the bids ---");
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        Run r = run("section 3", t, new Trader(t.g, t.maker, Double.NaN, SHORT));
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
        check("the sector's local share of its bid is offered / bid", near(userLocal / b, fraction, 1e-12));
        check("...and so is the city's of its bid", near(cityLocal / c, fraction, 1e-12));
        check("...the sector's row at home is what its trades say", near(r.userLocal, userLocal, 1e-12));
        check("...the sector's receipts at home and from the world add up to its bid b, exactly", r.local(user).add(r.world(user)).compareTo(bd(b)) == 0);
        check("...and the city's add up to its bid c, exactly", r.local(Trade.CITY).add(r.world(Trade.CITY)).compareTo(bd(c)) == 0);
        check("...the market's imports are the sector's and the city's, exactly",
                units(r.trades, Trade::isImport).compareTo(r.world(user).add(r.world(Trade.CITY))) == 0);
        check("...and the market's own count of imports is the same sum", near(r.imported, userWorld + cityWorld, 1e-12));
    }

    static void section4(Town t, List<Hit> hits) {
        out.println("\n--- 4. the lone seller offering twice the bid: the one trade is the bid ---");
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
        Run r = run("section 4, the lone seller", t, new Trader(t.g, t.maker, x, COVERS));
        Trader tr = r.trader;
        check("fixture: the city bids x alone, and the mine holds 2x and offers it, its one seller",
                tr.positive == 0 && r.bid == x && tr.stockBefore == COVERS * x && r.offered == COVERS * x);
        show(r);
        check("the mine gave the city x, not a step less, in the one trade it made",
                is(r.gave(r.mine()), x) && r.trades.stream().filter(tt -> tt.seller().equals(r.mine()) && !tt.isExport()).count() == 1);
        check("...and nothing was bought from the world: no import trade, to the bit", r.world(Trade.CITY).signum() == 0 && r.imported == 0);
    }

    /** The goods that two maker sectors or more make (of the traded, stockable, importable), and the sectors that use each without a pantry. */
    record Several(Good good, List<String> makers, List<String> users, List<String> apart) { }

    static List<Several> several(Game g) {
        List<Several> found = new ArrayList<>();
        for (Good good : Good.values()) {
            if (!(good.traded() && good.stockable() && good.importable())) continue;
            List<String> makers = new ArrayList<>(), users = new ArrayList<>(), apart = new ArrayList<>();
            for (Sector s : g.getSectors().all()) {
                if (s.isMaker(good)) makers.add(s.key());
                if (s.isUser(good) && !s.buysAhead(good)) {
                    users.add(s.key());
                    if (!s.isMaker(good)) apart.add(s.key());
                }
            }
            if (makers.size() >= 2) found.add(new Several(good, makers, users, apart));
        }
        return found;
    }

    static void section5(Town fresh, Town t) {
        out.println("\n--- 5. several sellers, the bid covered: the pieces add up to it ---");
        List<Several> scan = several(fresh.g);
        for (Several s : scan) out.printf("scan: %s has %d maker sectors %s; users without a pantry %s, of them apart from the makers %s%n",
                s.good(), s.makers().size(), s.makers(), s.users(), s.apart());
        boolean usable = scan.stream().anyMatch(s -> !s.apart().isEmpty());
        out.println(usable ? "scan: a good with two maker sectors and a user apart from them exists (not built here: the coal fixture is used)"
                : "scan: no good has two maker sectors and a non-pantry user apart from them, so the sellers are the coal mine and the city's release");
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        String user = t.user.key();
        for (int variant = 0; variant < 2; variant++) {
            boolean mineSmall = variant == 0;
            Run r = run("section 5, " + (mineSmall ? "the mine has less on offer" : "the city's release has less on offer"), t,
                    new Trader(t.g, t.maker, 0, mineSmall ? pieces(Double.NaN, BIG) : pieces(BIG, Double.NaN)));
            Trader tr = r.trader;
            double b = tr.userBid;
            out.printf("%n%s: the bid b %.12f, the mine holds %.12f (%.4f of it), the city releases %.12f (%.4f of it)%n",
                    r.label, b, tr.stockSet, tr.stockTimes, tr.releaseSet, tr.releaseTimes);
            check(String.format("fixture: the offers are %.4f and %.4f of the bid (the small one found in %d tries), and their old pieces miss the bid",
                    tr.stockTimes, tr.releaseTimes, tr.tries + 1), tr.found && piecesMiss(b, tr.stockSet, tr.releaseSet));
            check("fixture: the sector alone bids, the city does not, and it releases", tr.positive == 1 && b > 0 && tr.cityBid == 0 && tr.releaseSet > 0 && r.bid == b);
            check("fixture: the mine holds stock, the offers are unequal and together cover the bid",
                    tr.stockSet > 0 && tr.stockSet != tr.releaseSet && r.offered >= r.bid);
            check("fixture: the one with more on offer is " + (mineSmall ? "the city's release" : "the mine"),
                    mineSmall ? tr.releaseSet > tr.stockSet : tr.stockSet > tr.releaseSet);
            show(r);
            check("both sellers gave to the sector, and the sector got b from the two exactly",
                    r.gave(r.mine()).signum() > 0 && r.gave(Trade.CITY).signum() > 0 && r.gave(r.mine()).add(r.gave(Trade.CITY)).compareTo(bd(b)) == 0
                    && is(r.local(user), b));
        }
    }

    static void section6(Town t) {
        out.println("\n--- 6. the city's release alone: the sector is filled from its tanks ---");
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        String user = t.user.key();
        Run r = run("section 6, the release alone", t, new Trader(t.g, t.maker, 0, lowRelease()));
        Trader tr = r.trader;
        double b = tr.userBid, release = tr.releaseSet;
        check("fixture: the mine holds none, the city does not bid, and releases R >= the sector's bid b",
                tr.stockBefore == 0 && tr.cityBid == 0 && tr.positive == 1 && b > 0 && release >= b && r.bid == b);
        check(String.format("fixture: R is %.4f of b (found in %d tries), and the old piece (b * R) / R is a step low", tr.releaseTimes, tr.tries + 1),
                tr.found && oldShare(b, release) < b);
        check("fixture: the release is the only offer, and it covers the bid", r.offered == release && r.offered >= r.bid);
        show(r);
        check("the sector's receipts are its bid b exactly, all from the city's release, none from the mine or the world",
                is(r.local(user), b) && is(r.gave(Trade.CITY), b) && r.gave(r.mine()).signum() == 0 && r.world(user).signum() == 0);
        check("...the release gave no more than R, to the bit", r.gave(Trade.CITY).compareTo(bd(release)) <= 0);
        check("...and citySold was handed units that are exactly the sector's receipts", units(tr.sold, tt -> true).compareTo(r.local(user)) == 0);
    }

    static void section7(Town t) {
        out.println("\n--- 7. a short fill with several sellers: local plus imported is the bid ---");
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        String user = t.user.key();
        Run r = run("section 7, a short fill", t, new Trader(t.g, t.maker, 0, fixed(SHORT_MINE, SHORT_RELEASE)));
        Trader tr = r.trader;
        double b = tr.userBid, fraction = r.offered / r.bid;
        check("fixture: the sector alone bids, the city releases, and the offers are about 0.6 of the bid",
                tr.positive == 1 && b > 0 && tr.cityBid == 0 && r.bid == b && tr.stockSet > 0 && tr.releaseSet > 0 && near(fraction, SHORT_MINE + SHORT_RELEASE, 1e-9));
        check("fixture: the offers do not cover the bid", r.offered < r.bid && r.offered > 0);
        double got = r.local(user).doubleValue();
        out.printf("b %.12f; offered %.12f (%.6f of it); the sector got %.12f at home and %.12f abroad; the mine gave %s, the release %s%n",
                b, r.offered, fraction, got, r.world(user).doubleValue(), r.gave(r.mine()), r.gave(Trade.CITY));
        show(r);
        check("the sector's local share of its bid is offered / bid", near(got / b, fraction, 1e-12));
        check("...it was given the rest from the world: imported is the bid less what the sellers gave, to the bit",
                r.world(user).compareTo(bd(b).subtract(r.gave(r.mine()).add(r.gave(Trade.CITY)))) == 0 && r.world(user).signum() > 0);
        check("...and each seller gave its share of the fill, in proportion to what it offered",
                near(r.gave(r.mine()).doubleValue() / got, tr.stockSet / r.offered, 1e-12)
                && near(r.gave(Trade.CITY).doubleValue() / got, tr.releaseSet / r.offered, 1e-12));
    }

    static void section8() {
        out.println("\n--- 8. the books of every clearing above ---");
        check("fixture: sections 1 to 7 cleared " + (FAMILY + FIXTURES) + " months, each with the maker's stock read before and after", runs.size() == FAMILY + FIXTURES);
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

    public static void main(String[] args) {
        out.println("=== MarketClearCheck: a market with offers enough fills every bid whole, and the trades are the receipts (MKR1) ===\n");
        Town alone = town("alone");
        List<Hit> hits = hits(FAMILY);
        section1(alone, hits);
        Town beside = cementTown("beside");
        section2(beside);
        section3(beside);
        section4(alone, hits);
        section5(alone, beside);
        section6(beside);
        section7(beside);
        section8();
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
