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
import java.util.function.DoubleUnaryOperator;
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
 * AND (REV-MKR1 2) the clearing keeps every offer left, every need and every shed exactly, as doubles that sum to it (Markets.less(): a double
 * and the rest under its last digit, which a subtraction of doubles cannot hold), sells what the shares leave to whoever is still short
 * (Markets.allocate()), so a short fill sells every offer whole, and has the world sell exactly the rest. A shed's truth is therefore
 * Sector.getStock(g) + Sector.getStockRest(g), and these fixtures cause the cases a rounded figure gets wrong: offers that straddle half
 * the bid with neither a whole digit of it, a shed that sold past its last digit, a rest that no double holds, and a shortfall that is no
 * double. Every exact comparison is on BigDecimals of the doubles.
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
 *      plus imported is the bid; "covered" is on the exact sums of the offers and the bids); no seller past its offer; the market's local
 *      trades are the buyers' receipts at home; in a covered clearing the sellers' units given are the sum of the bids; the city was handed
 *      what the market recorded; the money each side booked (Sector.bookSale, Sector.bookPurchase: the sales, the purchases from each
 *      supplier, the imports) moved by the values of the trades; and the maker's shed (its stock and the rest beside it) fell by what it
 *      sold and shipped, to the bit. Sections 9 to 12 print the same books for their own clearings.
 *
 *   9. OFFERS BELOW AND ABOVE HALF THE BID. A lone buyer, the sector's own bid b, two sellers (the mine, the city's release) offering o1,
 *      the next double above b/2 whose o1 and o2 = b - o1 are neither a whole number of the bid's last digit (flooring each to it loses a
 *      digit), summing to b exactly: both sold their whole offers, the buyer got exactly b, the world sold nothing, in both orders of who
 *      has more.
 *
 *  10. A SHED SOLD PAST ITS LAST DIGIT. The mine holding a power of two S, the sector's bid b and the city's c = fl(S - b), a step above
 *      what is left (the doubles' sum b + c is S, the exact one past it): the mine sold exactly S in all, its stock and rest are nothing,
 *      no buyer was given more than its bid, and the world sold exactly b + c - S.
 *
 *  11. THE SHED'S REST. The city alone bidding w = S/4 + S * 2^-54 of a shed of S, a power of two: one trade of w, nothing imported, the
 *      shed fell by w exactly and holds S - w exactly, of which the stock's double cannot hold the last of it: the rest is more than 0.
 *      And that shed offered whole to a bid of twice S: it sells S - w exactly, its rest with it, the world the rest of the bid exactly,
 *      and the shed is empty.
 *
 *  12. A SHORT FILL SELLS EVERY OFFER WHOLE, EXACTLY. The mine and the release offering about 0.6 of the sector's bid, the shortfall no
 *      double: the sellers sold exactly their offers, the buyer's receipts and imports are its bid, and the imports are the bid less the
 *      offers, to the bit.
 *
 *  13. THE ALLOCATION ALONE (Markets.allocate(), the clearing's own hand-over). The review's numbers (a bid of 1 on 1/2 + 2^-53 and
 *      1/2 - 2^-53; a stock of 1 and bids of 1/4 + 2^-54 and 3/4), then seeded random clearings of up to four sellers and four buyers, a
 *      third all but exactly covered: each buyer's receipts and need are its bid, no seller gives past its offer, a covered clearing buys
 *      nothing from the world, a short one sells every offer whole and the world exactly the rest; Markets.less() on random amounts; and
 *      chains of clearings over the same sheds, where last month's remainder is this month's offer: the same to the bit, each shed's fall
 *      what it sold, and a shed offered whole and sold whole empty.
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

    /** How many doubles above half the bid section 9's search for an offer that is not a whole digit of the bid steps before it gives up. */
    static final int HALF_STEPS = 16;

    /** How many powers of two from 4b up section 10's search for a shed whose remainder rounds up steps before it gives up (a bid that is a whole number, as the plant's is, needs one past 2^54: S - b is exact below it). */
    static final int SHED_STEPS = 64;

    /** Section 11's shed, a power of two so that S * 2^-54 is exact: the city bids a quarter of it and 2^-54 of it more. */
    static final double SHED = 4096;

    /** The binary exponent of the sliver section 11's bid is over a quarter of the shed by: S * 2^WHISKER, a step above S/4 at this shed. */
    static final int WHISKER = -54;

    /** The step of the bid, in units of it, section 12's search for offers that leave a shortfall which is no double takes from SHORT_MINE. */
    static final double SHORT_STEP = 0.0001;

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

    /**
     * What a shed holds past its stock's last digit (Sector.getStockRest), read by reflection: this compiles on older Sectors, which have no
     * rest and read 0 here, so the red proof (this harness against the code before the rest) can run.
     */
    static BigDecimal rest(Sector s, Good g) {
        try {
            BigDecimal rest = BigDecimal.ZERO;
            for (Object part : (List<?>) Sector.class.getMethod("getStockRest", Good.class).invoke(s, g)) rest = rest.add(bd((Double) part));
            return rest;
        } catch (NoSuchMethodException e) {
            return BigDecimal.ZERO;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Whether x is a whole number of steps, exactly. */
    static boolean whole(double x, double step) { return bd(x).remainder(bd(step)).signum() == 0; }

    /** x floored to a whole number of steps, exactly. */
    static BigDecimal floored(double x, double step) { return bd(x).subtract(bd(x).remainder(bd(step))); }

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

    /** What the mine holds and the city releases, in units (Trader.inUnits()), whatever the bid. */
    static DoubleFunction<double[]> held(double stock, double release) {
        return bid -> new double[] { stock, release, 1, 0 };
    }

    /**
     * Section 9's offers, in units, of the sector's bid b: o1 the first double above b/2 such that o1 and o2 = b - o1 (exact, o1 being in
     * [b/2, b]) are neither a whole number of ulp(b), so that flooring each to the bid's last digit loses a digit (their floors sum to less
     * than b), and o1 + o2 == b. The mine holds o1 and the city releases o2, or the other way about.
     */
    static DoubleFunction<double[]> aroundHalf(boolean mineHasMore) {
        return bid -> {
            double step = Math.ulp(bid), o1 = Math.nextUp(bid / 2);
            for (int k = 0; k < HALF_STEPS; k++, o1 = Math.nextUp(o1)) {
                double o2 = bid - o1;
                if (bd(bid).subtract(bd(o1)).compareTo(bd(o2)) == 0 && !whole(o1, step) && !whole(o2, step)
                        && floored(o1, step).add(floored(o2, step)).compareTo(bd(bid)) < 0 && o1 + o2 == bid) {
                    return mineHasMore ? new double[] { o1, o2, 1, k } : new double[] { o2, o1, 1, k };
                }
            }
            return new double[] { bid / 2, bid / 2, 0, HALF_STEPS };
        };
    }

    /**
     * Section 10's shed, in units, for the sector's bid b: the first power of two from 4b up (SHED_STEPS of them) with fl(S - b) above the
     * true S - b (so not a double: the subtraction rounded up), and 0 where there is none.
     */
    static double shedFor(double b) {
        double s = 1;
        while (s < 4 * b) s *= 2;
        for (int k = 0; k < SHED_STEPS; k++, s *= 2) {
            if (bd(s - b).compareTo(bd(s).subtract(bd(b))) > 0) return s;
        }
        return 0;
    }

    /** The city's bid in section 10 for the sector's bid b: c = fl(S - b) of that shed, which is past what is left of it. */
    static double cityBidFor(double b) {
        double s = shedFor(b);
        return s > 0 ? s - b : 0;
    }

    /** Section 12's offers, in units, of the sector's bid: SHORT_MINE and SHORT_RELEASE of it, the mine's stepped by SHORT_STEP until what they leave of the bid is no double. */
    static DoubleFunction<double[]> shortenedBy() {
        return bid -> {
            for (int k = 0; k < MIXES; k++) {
                double a = (SHORT_MINE + k * SHORT_STEP) * bid, r = SHORT_RELEASE * bid;
                BigDecimal left = bd(bid).subtract(bd(a)).subtract(bd(r));
                if (left.signum() > 0 && bd(left.doubleValue()).compareTo(left) != 0) return new double[] { a, r, 1, k };
            }
            return new double[] { SHORT_MINE * bid, SHORT_RELEASE * bid, 0, MIXES };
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
        /** Whether picks() gives units, given what the sectors bid, not multiples of the whole bid (inUnits(); held(), aroundHalf(), shedFor(), shortenedBy()). */
        boolean inUnits;
        /** What the city bids from the sector's bid, where it is not alone (section 10; withCityBid()). */
        DoubleUnaryOperator cityFrom;

        int calls, positive, steps, tries;
        boolean found = true;
        /** What the sectors bid (summed as the clearing sums them), the sector's, the city's and the whole. */
        double users, userBid, cityBid, whole;
        /** What the shed has sold of what it is set to, before the clearing (soldFirst()). */
        double soldFirst;
        /** What was picked: the multiples of the whole bid (units, inUnits), and the maker's stock and the city's release set from them. */
        double stockTimes, releaseTimes, stockSet, releaseSet;
        double stockBefore = Double.NaN, stockAfter = Double.NaN, soldBefore, soldAfter;
        /** What the maker's shed held past its stock's last digit before the clearing and after it (rest()). */
        BigDecimal restBefore = BigDecimal.ZERO, restAfter = BigDecimal.ZERO;
        final List<Trade> bought = new ArrayList<>();
        final List<Trade> sold = new ArrayList<>();

        Trader(Game g, Sector maker, double alone, double stockTimes) { this(g, maker, alone, fixed(stockTimes, 0)); }

        Trader(Game g, Sector maker, double alone, DoubleFunction<double[]> picks) {
            this.g = g;
            this.maker = maker;
            this.alone = alone;
            this.picks = picks;
        }

        /** The picks are units, not multiples of the whole bid; they are given what the sectors bid before the city's (0 where none does). */
        Trader inUnits() { inUnits = true; return this; }

        /** The shed has sold `units` of what it is set to before the clearing reads it. */
        Trader soldFirst(double units) { soldFirst = units; return this; }

        /** The city bids f(the sector's bid), not `alone` or k ulps of it. */
        Trader withCityBid(DoubleUnaryOperator f) { cityFrom = f; return this; }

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
            if (cityFrom != null) {
                cityBid = userBid > 0 ? cityFrom.applyAsDouble(userBid) : 0;
            } else if (Double.isNaN(alone)) {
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
                double[] pick = picks.apply(inUnits ? users : whole);
                stockTimes = pick[0];
                releaseTimes = pick[1];
                found = pick[2] > 0;
                tries = (int) pick[3];
                stockSet = inUnits ? stockTimes : stockTimes * whole;
                releaseSet = cityBid > 0 ? 0 : inUnits ? releaseTimes : releaseTimes * whole;
                maker.setStock(GOOD, stockSet);
                if (soldFirst > 0) maker.takeFromStock(GOOD, soldFirst);
            }
            stockBefore = maker.getStock(GOOD);
            restBefore = rest(maker, GOOD);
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
            restAfter = rest(maker, GOOD);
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
        // ...a clearing where the city neither bid nor released is not told it cleared, and the mine's shed after it is not read
        f.put("fixture: the clearing told the city it had cleared (the city bid, or released), so the shed was read after it", !Double.isNaN(tr.stockAfter));
        if (Double.isNaN(tr.stockAfter)) return f;
        String mine = r.mine(), user = r.user();
        double[] bids = { r.userBid(), tr.cityBid };
        String[] buyers = { user, Trade.CITY };
        // ...covered on the exact sums of what is on offer (the mine's stock, the city's release) and of the bids: the doubles' sums round
        BigDecimal onOffer = bd(tr.stockBefore).add(bd(tr.releaseSet)), asked = BigDecimal.ZERO;
        for (double b : bids) if (b > 0) asked = asked.add(bd(b));
        boolean covered = onOffer.compareTo(asked) >= 0;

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
        // the mine offers all it holds (the fixture above): its stock, and the rest beside it where a sale left one
        f.put("no seller gave more than it had on offer, to the bit",
                r.gave(mine).compareTo(bd(tr.stockBefore).add(tr.restBefore)) <= 0 && r.gave(Trade.CITY).compareTo(bd(tr.releaseSet)) <= 0);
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
        // the shed is its stock and the rest beside it; what left it is what the mine's trades here say it sold, at home and to the world
        BigDecimal fell = bd(tr.stockBefore).add(tr.restBefore).subtract(bd(tr.stockAfter).add(tr.restAfter));
        BigDecimal soldOut = units(r.trades, t -> t.seller().equals(mine));
        f.put("the mine's shed (stock and rest) fell by what it sold here and shipped abroad, to the bit",
                fell.compareTo(soldOut) == 0 && (tr.stockBefore > 0) == (soldOut.signum() > 0));
        f.put("...and the mine's output counters (sold at home, exported) moved by those units, to 1e-12",
                near(tr.soldAfter - tr.soldBefore, soldOut.doubleValue(), 1e-12));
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

    static void section9(Town t) {
        out.println("\n--- 9. offers below and above half the bid: neither a whole digit of it, and the two cover it to the bit ---");
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        String user = t.user.key();
        for (int variant = 0; variant < 2; variant++) {
            boolean mineHasMore = variant == 0;
            Run r = run("section 9, " + (mineHasMore ? "the mine has more on offer" : "the city's release has more on offer"), t,
                    new Trader(t.g, t.maker, 0, aroundHalf(mineHasMore)).inUnits());
            Trader tr = r.trader;
            double b = tr.userBid, step = Math.ulp(b), o1 = Math.max(tr.stockSet, tr.releaseSet), o2 = Math.min(tr.stockSet, tr.releaseSet);
            out.printf("%n%s: the bid b %.12f, an ulp %s; the mine holds %.15f, the city releases %.15f (o1 found in %d steps above b/2)%n",
                    r.label, b, step, tr.stockSet, tr.releaseSet, tr.tries + 1);
            check("fixture: the sector alone bids, the city does not, and it releases; the mine holds stock and the bid is the market's",
                    tr.positive == 1 && b > 0 && tr.cityBid == 0 && tr.releaseSet > 0 && tr.stockSet > 0 && r.bid == b && r.userRowBid == b);
            check("fixture: o1 is above half the bid and o2 = b - o1 below it, the subtraction exact (BigDecimal)",
                    tr.found && o1 > b / 2 && o2 < b / 2 && bd(b).subtract(bd(o1)).compareTo(bd(o2)) == 0);
            check("fixture: o1 is the offer of " + (mineHasMore ? "the mine" : "the city's release") + ", the other o2",
                    (mineHasMore ? tr.stockSet : tr.releaseSet) == o1 && (mineHasMore ? tr.releaseSet : tr.stockSet) == o2);
            check("fixture: neither is a whole number of ulp(b), and flooring each to it loses a digit: the floors sum to less than b",
                    !whole(o1, step) && !whole(o2, step) && floored(o1, step).add(floored(o2, step)).compareTo(bd(b)) < 0);
            out.printf("o1 is %s ulp, o2 %s ulp; floored they sum to %s ulp short of b%n", bd(o1).divide(bd(step)), bd(o2).divide(bd(step)),
                    bd(b).subtract(floored(o1, step).add(floored(o2, step))).divide(bd(step)));
            check("fixture: o1 + o2 == b, exactly: the offers cover the bid to the bit, no more", bd(o1).add(bd(o2)).compareTo(bd(b)) == 0 && o1 + o2 == b);
            show(r);
            out.printf("the mine gave %s and the release %s, of %s and %s; the sector got %s at home and %s from the world%n",
                    r.gave(r.mine()), r.gave(Trade.CITY), bd(tr.stockSet), bd(tr.releaseSet), r.local(user), r.world(user));
            check("both sellers sold their whole offers, exactly", is(r.gave(r.mine()), tr.stockSet) && is(r.gave(Trade.CITY), tr.releaseSet));
            check("...the sector received exactly its bid b, all of it at home", is(r.local(user), b) && r.world(user).signum() == 0);
            check("...nothing was imported: no trade with the world, the market's and the sector's counts are 0",
                    r.trades.stream().noneMatch(Trade::isImport) && r.imported == 0 && r.userImported == 0);
            check("...and no seller sold past its offer", r.gave(r.mine()).compareTo(bd(tr.stockSet)) <= 0 && r.gave(Trade.CITY).compareTo(bd(tr.releaseSet)) <= 0);
        }
    }

    static void section10(Town t) {
        out.println("\n--- 10. a shed sold past its last digit: the doubles say covered, the exact sums say short ---");
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        String user = t.user.key();
        Run r = run("section 10, the shed sold past its last digit", t,
                new Trader(t.g, t.maker, Double.NaN, bid -> new double[] { shedFor(bid), 0, shedFor(bid) > 0 ? 1 : 0, 0 }).inUnits().withCityBid(MarketClearCheck::cityBidFor));
        Trader tr = r.trader;
        double b = tr.userBid, c = tr.cityBid, s = tr.stockSet;
        BigDecimal left = bd(s).subtract(bd(b)), shortBy = bd(b).add(bd(c)).subtract(bd(s));
        out.printf("b %.15f; the mine holds S %.1f (%.1f times b); the city bids c = fl(S - b) %.15f, %s over the S - b that is left; b + c is %s past S%n",
                b, s, s / b, c, bd(c).subtract(left), shortBy);
        check("fixture: the sector and the city bid, the mine holds S and the city releases nothing: S is the market's offers",
                tr.found && tr.positive == 1 && b > 0 && c > 0 && s > 0 && tr.releaseSet == 0 && r.userRowBid == b && r.offered == s && tr.stockBefore == s && tr.restBefore.signum() == 0);
        check("fixture: S is a power of two, at least 4b", s == Math.scalb(1.0, Math.getExponent(s)) && s >= 4 * b);
        check("fixture: c = fl(S - b) is not S - b: it is above it, the subtraction rounded up (BigDecimal)", c == s - b && bd(c).compareTo(left) > 0);
        check("fixture: the rounded sum b + c is at most S, and the exact one is past it: the true shortfall b + c - S is above 0",
                b + c <= s && shortBy.signum() > 0);
        check("fixture: so the doubles say the offers cover the bids (the market's offered >= bid), and the exact sums say they do not",
                r.offered >= r.bid && bd(r.offered).compareTo(bd(b).add(bd(c))) < 0);
        show(r);
        out.printf("the mine sold %s of S %s in all, %s of it to the buyers; the world sold %s, b + c - S is %s%n",
                units(r.trades, tt -> tt.seller().equals(r.mine())), bd(s), r.gave(r.mine()), units(r.trades, Trade::isImport), shortBy);
        check("the trades from the mine total exactly S, at home and abroad (BigDecimal)", units(r.trades, tt -> tt.seller().equals(r.mine())).compareTo(bd(s)) == 0);
        check("...the mine did not sell past S, to its buyers or the world's", r.gave(r.mine()).compareTo(bd(s)) <= 0);
        check("...the mine's stock and its rest are 0 after", tr.stockAfter == 0 && tr.restAfter.signum() == 0);
        check("...the sector received no more than its bid b, and the city no more than its bid c, the world's units counted",
                r.local(user).add(r.world(user)).compareTo(bd(b)) <= 0 && r.local(Trade.CITY).add(r.world(Trade.CITY)).compareTo(bd(c)) <= 0);
        check("...and the world sold exactly b + c - S in all, to the sector and the city together (BigDecimal)",
                units(r.trades, Trade::isImport).compareTo(shortBy) == 0);
    }

    static void section11(Town t) {
        out.println("\n--- 11. the shed's rest: a sale the shed's double cannot take whole ---");
        double s = SHED, w = s / 4 + s * Math.scalb(1.0, WHISKER);
        BigDecimal left = bd(s).subtract(bd(w));
        check("fixture: S is a power of two, and w = S/4 + S * 2^-54 is a double, exactly (BigDecimal)",
                s == Math.scalb(1.0, Math.getExponent(s)) && bd(w).compareTo(bd(s / 4).add(bd(s * Math.scalb(1.0, WHISKER)))) == 0);
        check("fixture: S - w is no double: its subtraction in doubles is not what is left, so the shed's double alone cannot hold it",
                bd(s - w).compareTo(left) != 0);
        Run r = run("section 11, the shed's rest", t, new Trader(t.g, t.maker, w, held(s, 0)).inUnits());
        Trader tr = r.trader;
        BigDecimal before = bd(tr.stockBefore).add(tr.restBefore), after = bd(tr.stockAfter).add(tr.restAfter);
        out.printf("S %.1f, w %.15f; the shed after holds %.15f and a rest of %s, which together are %s; S - w is %s%n",
                s, w, tr.stockAfter, tr.restAfter, after, left);
        check("fixture: the city alone bids w, the mine holds S and offers it, and the shed holds no rest to begin with",
                tr.positive == 0 && r.bid == w && tr.stockBefore == s && tr.restBefore.signum() == 0 && r.offered == s);
        show(r);
        out.printf("the city got %s at home and %s from the world, in %d trades; the shed fell by %s, w is %s%n", r.local(Trade.CITY), r.world(Trade.CITY),
                r.trades.stream().filter(tt -> tt.buyer().equals(Trade.CITY)).count(), before.subtract(after), bd(w));
        check("the city's trades sum to w exactly, in one trade", is(r.local(Trade.CITY), w) && r.trades.stream().filter(tt -> tt.buyer().equals(Trade.CITY)).count() == 1);
        check("...and nothing was imported: no trade with the world, the market's count is 0", r.world(Trade.CITY).signum() == 0 && r.imported == 0 && r.trades.stream().noneMatch(Trade::isImport));
        check("the shed's fall (stock + rest, before less after) is w, exactly", before.subtract(after).compareTo(bd(w)) == 0);
        check("...and the shed holds S - w, exactly: its stock and its rest together", after.compareTo(left) == 0);
        check("...of which the stock's double holds less than that and the rest is the difference, above 0 (what the double cannot hold)",
                tr.restAfter.signum() > 0 && bd(tr.stockAfter).compareTo(left) < 0 && bd(tr.stockAfter).add(tr.restAfter).compareTo(left) == 0);

        // ...and that shed, offered whole to a bid past it, goes whole: its rest with it
        Run all = run("section 11, the shed and its rest sold whole", t, new Trader(t.g, t.maker, 2 * s, held(s, 0)).inUnits().soldFirst(w));
        tr = all.trader;
        show(all);
        BigDecimal whole = units(all.trades, tt -> tt.seller().equals(t.maker.key()));
        out.printf("the shed held %s and a rest of %s; the mine sold %s, the world %s; after, its stock is %s and its rest %s%n",
                bd(tr.stockBefore), tr.restBefore, whole, all.world(Trade.CITY), tr.stockAfter, tr.restAfter);
        check("fixture: the shed holds S - w, its rest above 0, and offers its stock; the city alone bids 2S",
                tr.positive == 0 && all.bid == 2 * s && tr.restBefore.signum() > 0 && bd(tr.stockBefore).add(tr.restBefore).compareTo(left) == 0 && all.offered == tr.stockBefore);
        check("the mine sold S - w exactly, all it held, the rest with it", whole.compareTo(left) == 0);
        check("...the world sold 2S less that, exactly", all.world(Trade.CITY).compareTo(bd(2 * s).subtract(left)) == 0);
        check("...and the shed is empty: its stock is 0 and it has no rest", tr.stockAfter == 0 && tr.restAfter.signum() == 0);
    }

    static void section12(Town t) {
        out.println("\n--- 12. a short fill sells every offer whole, exactly: the world sells exactly the rest ---");
        if (t.user == null) { check("fixture: the town has a sector that bids for the good", false); return; }
        String user = t.user.key();
        Run r = run("section 12, a short fill with a shortfall that is no double", t, new Trader(t.g, t.maker, 0, shortenedBy()).inUnits());
        Trader tr = r.trader;
        double b = tr.userBid, o1 = tr.stockSet, o2 = tr.releaseSet;
        BigDecimal shortfall = bd(b).subtract(bd(o1)).subtract(bd(o2));
        out.printf("b %.15f; the mine holds %.15f, the city releases %.15f (the mine's %.4f of the bid, found in %d steps); the shortfall is %s%n",
                b, o1, o2, o1 / b, tr.tries + 1, shortfall);
        check("fixture: the sector alone bids, the city releases, and the offers are about 0.6 of the bid",
                tr.found && tr.positive == 1 && b > 0 && tr.cityBid == 0 && r.bid == b && o1 > 0 && o2 > 0 && near((o1 + o2) / b, SHORT_MINE + SHORT_RELEASE, 0.05));
        check("fixture: the offers do not cover the bid, and what they leave of it is no double (BigDecimal)",
                shortfall.signum() > 0 && bd(shortfall.doubleValue()).compareTo(shortfall) != 0);
        show(r);
        out.printf("the mine gave %s and the release %s; the sector got %s at home and %s from the world, of a shortfall of %s%n",
                r.gave(r.mine()), r.gave(Trade.CITY), r.local(user), r.world(user), shortfall);
        check("the sellers sold exactly their offers: the mine its o1, the city's release its o2", is(r.gave(r.mine()), o1) && is(r.gave(Trade.CITY), o2));
        check("...and no seller sold past its offer", r.gave(r.mine()).compareTo(bd(o1)) <= 0 && r.gave(Trade.CITY).compareTo(bd(o2)) <= 0);
        check("the sector's receipts at home and from the world add up to its bid b, exactly", r.local(user).add(r.world(user)).compareTo(bd(b)) == 0);
        check("...and what the world sold is exactly b - (o1 + o2) (BigDecimal)", r.world(user).compareTo(shortfall) == 0);
    }

    /* ----- 13: the allocation alone (Markets.allocate(), the clearing's own hand-over) ----- */

    /** Section 13's random clearings, and the subtractions (Markets.less()) beside them. */
    static final int CLEARINGS = 100_000, PAIRS = 200_000;

    /** The seed of section 13's draws. */
    static final long SEED = 20261129L;

    /** What one allocation came to, summed exactly. */
    static final class Allocated {
        /** Each seller's offer as the clearing takes it: doubles that sum to it, largest first (Markets.less()). */
        final double[][] onOffer;
        final double[] asks;
        final BigDecimal[] gave, got;
        /** Each seller's gives, in turn. */
        final List<List<Double>> gives = new ArrayList<>();
        final double[][] needs;
        final boolean covered;
        /** The doubles' own sums say the other thing about covered than the exact ones do. */
        final boolean sumsDisagree;

        Allocated(double[] onOffer, double... asks) { this(one(onOffer), asks); }

        static double[][] one(double[] xs) {
            double[][] out = new double[xs.length][];
            for (int i = 0; i < xs.length; i++) out[i] = new double[] { xs[i] };
            return out;
        }

        Allocated(double[][] onOffer, double... asks) {
            this.onOffer = onOffer;
            this.asks = asks;
            gave = new BigDecimal[onOffer.length];
            got = new BigDecimal[asks.length];
            java.util.Arrays.fill(gave, BigDecimal.ZERO);
            java.util.Arrays.fill(got, BigDecimal.ZERO);
            for (int i = 0; i < onOffer.length; i++) gives.add(new ArrayList<>());
            double offered = 0, bid = 0;
            for (double[] o : onOffer) offered += o[0];
            for (double a : asks) bid += a;
            Markets.Give[] to = new Markets.Give[asks.length];
            for (int j = 0; j < asks.length; j++) {
                int at = j;
                to[j] = (i, units) -> {
                    gave[i] = gave[i].add(bd(units));
                    gives.get(i).add(units);
                    got[at] = got[at].add(bd(units));
                };
            }
            needs = Markets.allocate(onOffer, offered, asks, bid, to);
            covered = offers().compareTo(bids()) >= 0;
            sumsDisagree = covered != (offered >= bid);
        }

        static BigDecimal sum(double[] xs) {
            BigDecimal total = BigDecimal.ZERO;
            for (double x : xs) total = total.add(bd(x));
            return total;
        }

        BigDecimal offers() {
            BigDecimal total = BigDecimal.ZERO;
            for (double[] o : onOffer) total = total.add(sum(o));
            return total;
        }

        BigDecimal bids() { return sum(asks); }

        /** What buyer j still needs: what the world sells it. */
        BigDecimal need(int j) { return sum(needs[j]); }

        BigDecimal imported() {
            BigDecimal total = BigDecimal.ZERO;
            for (int j = 0; j < asks.length; j++) total = total.add(need(j));
            return total;
        }

        BigDecimal given() {
            BigDecimal total = BigDecimal.ZERO;
            for (BigDecimal x : gave) total = total.add(x);
            return total;
        }

        /** Every buyer's receipts and need are its bid, exactly. */
        boolean receipts() {
            for (int j = 0; j < asks.length; j++) if (got[j].add(need(j)).compareTo(bd(asks[j])) != 0) return false;
            return true;
        }

        /** No seller gave past its offer. */
        boolean within() {
            for (int i = 0; i < onOffer.length; i++) if (gave[i].compareTo(sum(onOffer[i])) > 0) return false;
            return true;
        }

        /** Covered: nothing from the world. Short: every offer sold whole, and the world sells the bids less the offers. Exactly, both. */
        boolean closes() {
            return covered ? imported().signum() == 0
                    : given().compareTo(offers()) == 0 && imported().compareTo(bids().subtract(offers())) == 0;
        }
    }

    static void section13() {
        out.println("\n--- 13. the allocation alone: the review's own numbers, and random clearings, to the bit ---");
        double tick = Math.scalb(1.0, -53), half = Math.scalb(1.0, -54);
        Allocated f = new Allocated(new double[] { 0.5 + tick, 0.5 - tick }, 1);
        out.printf("a bid of 1 on offers of 1/2 + 2^-53 and 1/2 - 2^-53: given %s and %s, the world %s%n", f.gave[0], f.gave[1], f.imported());
        check("a bid of 1 on offers of 1/2 + 2^-53 and 1/2 - 2^-53: both offers sold whole, the buyer given 1 exactly, nothing from the world",
                is(f.gave[0], 0.5 + tick) && is(f.gave[1], 0.5 - tick) && is(f.got[0], 1) && f.imported().signum() == 0);
        Allocated o = new Allocated(new double[] { 1 }, 0.25 + half, 0.75);
        out.printf("a stock of 1 and bids of 1/4 + 2^-54 and 3/4: given %s of 1, to the first %s and the second %s, the world %s%n",
                o.gave[0], o.got[0], o.got[1], o.imported());
        check("a stock of 1 and bids of 1/4 + 2^-54 and 3/4: the stock sold 1 exactly, no more, and the world sold the 2^-54 that is short, exactly",
                is(o.gave[0], 1) && o.receipts() && is(o.imported(), half));
        Allocated lone = new Allocated(new double[] { 1 }, 0.25 + half);
        check("a stock of 1 and the first bid alone: given 1/4 + 2^-54 exactly, nothing from the world",
                is(lone.got[0], 0.25 + half) && lone.imported().signum() == 0);

        java.util.Random random = new java.util.Random(SEED);
        int receipts = 0, within = 0, closes = 0, form = 0, coveredRuns = 0, shortRuns = 0, disagree = 0, rests = 0;
        for (int k = 0; k < CLEARINGS; k++) {
            int n = 1 + random.nextInt(4), m = 1 + random.nextInt(4);
            double scale = Math.scalb(1.0, random.nextInt(40) - 10);
            double[] onOffer = new double[n], asks = new double[m];
            for (int i = 0; i < n; i++) onOffer[i] = random.nextInt(4) == 0 ? 0 : scale * random.nextDouble() * (random.nextBoolean() ? 1 : 1e-3);
            for (int j = 0; j < m; j++) asks[j] = scale * random.nextDouble() * (random.nextBoolean() ? 1 : 0.01);
            // ...one in three all but exactly covered, where the last digits decide and the doubles' sums round either way
            if (n >= 2 && random.nextInt(3) == 0) {
                double total = 0;
                for (double a : asks) total += a;
                onOffer[0] = total * 0.4;
                onOffer[1] = total - onOffer[0];
                for (int i = 2; i < n; i++) onOffer[i] = 0;
            }
            Allocated a = new Allocated(onOffer, asks);
            if (!a.receipts()) receipts++;
            if (!a.within()) within++;
            if (!a.closes()) closes++;
            if (a.covered) coveredRuns++; else shortRuns++;
            if (a.sumsDisagree) disagree++;
            for (double[] need : a.needs) {
                if (!formed(need)) form++;
                if (need.length > 1) rests++;
            }
        }
        out.printf("%,d clearings: %,d covered, %,d short, %,d where the doubles' sums say the other thing; %,d needs left as a double and a rest%n",
                CLEARINGS, coveredRuns, shortRuns, disagree, rests);
        check("fixture: some are covered, some short, and in some the doubles' sums say otherwise than the exact ones; some needs left have a rest",
                coveredRuns > 0 && shortRuns > 0 && disagree > 0 && rests > 0);
        check("in every one each buyer's receipts and what the world sells it are its bid, exactly (" + receipts + " not)", receipts == 0);
        check("...no seller gave past its offer (" + within + " did)", within == 0);
        check("...a covered one buys nothing from the world; a short one sells every offer whole, and the world exactly the rest (" + closes + " not)", closes == 0);
        check("...and what is left of a need is a double and a rest under its step (" + form + " not)", form == 0);

        // the subtraction alone
        int wrong = 0, over = 0, unformed = 0;
        for (int k = 0; k < PAIRS; k++) {
            double held = Math.scalb(random.nextDouble(), random.nextInt(30) - 5);
            double[] left = { held };
            BigDecimal truth = bd(held);
            for (int s = 0; s < 4; s++) {
                double units = random.nextInt(4) == 0 ? left[0] : left[0] * random.nextDouble();
                if (!(units > 0)) break;
                left = Markets.less(left, units);
                truth = truth.subtract(bd(units));
                BigDecimal now = Allocated.sum(left);
                if (now.compareTo(truth) != 0) wrong++;
                if (now.compareTo(truth) > 0) over++;
                if (!formed(left)) unformed++;
            }
        }
        check("an amount less some units, up to four times, is what is left, exactly (" + PAIRS + " of them, " + wrong + " wrong)", wrong == 0);
        check("...never more than is left, and in the form the next one takes (" + over + " over, " + unformed + " not)", over == 0 && unformed == 0);

        chains(random);
    }

    /** Whether an amount is in less()'s form: largest first, each a positive double the next one's whole sum is under a step of; or { 0 }. */
    static boolean formed(double[] parts) {
        if (parts.length == 0 || parts[0] < 0 || parts[0] == 0 && parts.length > 1) return false;
        for (int i = 0; i + 1 < parts.length; i++) {
            BigDecimal after = BigDecimal.ZERO;
            for (int k = i + 1; k < parts.length; k++) after = after.add(bd(parts[k]));
            if (!(parts[i + 1] > 0) || after.compareTo(bd(Math.nextUp(parts[i])).subtract(bd(parts[i]))) >= 0) return false;
        }
        return true;
    }

    /** The chains of clearings over the same sheds, and the months of each. */
    static final int CHAINS = 5_000, CHAIN_MONTHS = 24;

    /**
     * Sheds cleared month after month, each keeping what its last clearing left to the last digit (a third of the months it makes nothing,
     * so a remainder is what it offers): now its whole shed, now its stock's double alone, as a maker with a threshold does.
     */
    static void chains(java.util.Random random) {
        long clearings = 0, receipts = 0, within = 0, closes = 0, sheds = 0, form = 0, dust = 0, third = 0, emptied = 0, notEmptied = 0;
        for (int chain = 0; chain < CHAINS; chain++) {
            int n = 1 + random.nextInt(3), m = 1 + random.nextInt(3);
            double scale = Math.scalb(1.0, random.nextInt(30) - 5);
            double[][] shed = new double[n][];
            for (int i = 0; i < n; i++) shed[i] = new double[] { 0 };
            boolean hungry = random.nextBoolean();
            for (int month = 0; month < CHAIN_MONTHS; month++) {
                double[][] offer = new double[n][];
                boolean[] whole = new boolean[n];
                for (int i = 0; i < n; i++) {
                    if (random.nextInt(3) > 0) {           // ...made as a shed is filled, its double alone
                        shed[i] = shed[i].clone();
                        shed[i][0] += scale * random.nextDouble();
                    }
                    whole[i] = random.nextBoolean();
                    offer[i] = whole[i] ? shed[i] : new double[] { shed[i][0] };
                    if (shed[i][0] > 0 && shed[i][0] < 1e-10 * scale) dust++;
                }
                double[] asks = new double[m];
                for (int j = 0; j < m; j++) asks[j] = scale * random.nextDouble() * (hungry ? 2 : 0.5) * (random.nextInt(4) == 0 ? 1e-3 : 1);
                Allocated a = new Allocated(offer, asks);
                clearings++;
                if (!a.receipts()) receipts++;
                if (!a.within()) within++;
                if (!a.closes()) closes++;
                for (double[] need : a.needs) {
                    if (!formed(need)) form++;
                    if (need.length > 2) third++;
                }
                for (int i = 0; i < n; i++) {
                    BigDecimal left = Allocated.sum(shed[i]).subtract(a.gave[i]);
                    for (double units : a.gives.get(i)) shed[i] = Markets.less(shed[i], units);
                    if (Allocated.sum(shed[i]).compareTo(left) != 0) sheds++;
                    if (!formed(shed[i])) form++;
                    if (shed[i].length > 2) third++;
                    if (whole[i] && offer[i][0] > 0 && a.gave[i].compareTo(Allocated.sum(offer[i])) == 0) {
                        emptied++;
                        if (shed[i].length != 1 || shed[i][0] != 0) notEmptied++;
                    }
                }
            }
        }
        out.printf("%,d clearings over the same sheds: %,d offers of a remainder under 1e-10 of the scale, %,d amounts of three doubles or more, %,d sheds sold whole%n",
                clearings, dust, third, emptied);
        check("fixture: some offers are a remainder, some amounts need a third double, and some sheds sold whole", dust > 0 && third > 0 && emptied > 0);
        check("month after month each buyer's receipts and what the world sells it are its bid, exactly (" + receipts + " not)", receipts == 0);
        check("...no seller gave past its offer (" + within + " did)", within == 0);
        check("...a covered clearing buys nothing from the world; a short one sells every offer whole, and the world exactly the rest (" + closes + " not)", closes == 0);
        check("...each shed fell by what it sold, exactly (" + sheds + " not), in the form the next month takes (" + form + " not)", sheds == 0 && form == 0);
        check("...and a shed offered whole and sold whole is empty: 0, with no rest (" + notEmptied + " not)", notEmptied == 0);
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
        section9(beside);
        // ...in a town of its own: its shed is 2^57 or so units, which swamps the ledgers' doubles, and the money checks of a later clearing read their moves as differences of them
        section10(cementTown("shed"));
        section11(alone);
        section12(beside);
        section13();
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
