package ham.citybuildersim;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Every goods market in the city, and the month they clear in.
 *
 * ONE OBJECT PER GOOD, and one pass a month over all of them. The pass is
 * the whole of what used to be EconomyManager.procedureUpdate(),
 * priceFoodMarket(), priceIronMarket(), mineIron(), produceFood(),
 * updateFinalIndustrialHandler() and CommercialHandler.buyInventory(),
 * written once for any good:
 *
 *   1. the flow goods are made - a mine lifts what the ground allows
 *   2. the seller-priced goods are sold - the shops to the households, the
 *      landlords' doors - so a shelf that emptied is restocked below
 *   2b. each buyer is told what it can pay for (0.7.12 round 6; Sector, BUY
 *      ONLY WHAT IT CAN PAY FOR), so an order for stock it cannot pay for
 *      is not placed; a maker's inputs are bought whole
 *   3. each traded good, in turn: priced off what the makers will bring and
 *      what the buyers intend; offered by the makers at that price; bid for
 *      by the users; allocated pro rata both ways; the buyers' shortfall
 *      imported if the world sells it; the makers' unsold flow exported if
 *      the world buys it
 *   4. the stockable goods are made into the warehouses, for next month
 *   5. each sector finishes its month
 *
 * THE CITY TRADES IN ONE MARKET (0.7.85, batch O8; docs/studies/spec-oil.md
 * 2.8): its strategic reserve (StrategicReserve, a CityTrader) bids for crude
 * to fill it and offers crude to release it, in crude's clearing beside the
 * sectors - its fill pro rata with theirs from the wells and the world for
 * the rest, its release pro rata with the wells' offers - and since 0.7.103
 * (Jerus's A8) what the buyers do not take of it stays in its tanks, where
 * until then it shipped as their unsold crude does. A city with no order
 * standing trades nothing, and every figure of the clearing is what it was.
 *
 * PRO RATA BOTH WAYS. With one mill and ten shops, or three mines and one
 * mill, somebody has to decide who gets what. Every buyer gets the same
 * share of its bid and every seller sells the same share of its offer, and
 * each pair is recorded as its own trade so the input-tax credit can be
 * struck at the supplier's rate - see SalesTaxLedger (two or more, now and
 * then, where a remainder's last digits need another give). When the offers cover the
 * bids, every buyer is handed its whole bid, exactly; a short fill sums to the
 * share with the import to the bid; and no seller gives past what it has, to
 * the bit (MKR1; share(), handOver(), less()).
 *
 * DRAWS. Building material is not bid for monthly; an order takes it the
 * moment it is placed, out of the city's yard first and then from whoever
 * makes it, and imports the rest. draw() is that, against the same market
 * at the same price, and the units drawn count as demand for next month's
 * strike so a city that builds hard makes materials dear.
 *
 * NOTHING HERE MOVES MONEY. Trades land in the sectors' ledgers and are
 * banked at the strike; see Sector.
 */
public final class Markets {

    private final Map<Good, GoodsMarket> markets = new EnumMap<>(Good.class);

    /**
     * The city as a trader in a market (0.7.85): what it bids for and offers
     * in the month's clearing of a good, and what it bought and sold there -
     * its strategic reserve's crude (StrategicReserve). Read once a clearing;
     * the trades it makes are booked to it as they are recorded, and its
     * money moves at the next strike (Game.settleReserve()), beside the
     * sectors it traded with.
     */
    public interface CityTrader {
        /** Units of a good the city bids for in this month's clearing. */
        double cityBid(Good g);
        /** ...and offers in it. A city never bids and offers the same good in one month. */
        double cityOffer(Good g);
        /** A fill it bought: from a seller here, or the world's. */
        void cityBought(Trade t);
        /** A sale it made: to a buyer here, or shipped abroad. */
        void citySold(Trade t);
        /** The good's clearing is done: whatever of its bid the month did not fill lapses. */
        void cityCleared(Good g);
    }

    /** The city's trader, or null - a harness's bare market (0.7.85). */
    private CityTrader city;

    /** The city's trader (Game.buildWorld()): its strategic reserve. */
    public void setCity(CityTrader trader) { this.city = trader; }

    public Markets() {
        for (Good g : Good.values()) markets.put(g, new GoodsMarket(g));
    }

    public GoodsMarket get(Good g) { return markets.get(g); }

    public Iterable<GoodsMarket> all() { return markets.values(); }

    /** City money per dollar, times the world's price level - since AN1 at the D$ the goods are struck at (EconomyManager.strikeExchangeRate()). Before anything is priced. */
    public void setExchangeRate(double rate) {
        for (GoodsMarket m : markets.values()) m.setExchangeRate(rate);
    }

    /**
     * Gives every good the world market models its band for the month (Game, THE WORLD MARKET; WN3): from LAST month's exports and imports of it, in
     * units, as the city's record of the month has them (PartnerTrade.monthExportUnits(): every fill and draw of the month - the markets' own tally
     * leaves out the draws made before the clearing, and the fleets' fuel and the builders' materials are all draws) - the floor and ceiling the market
     * makes of them, thousands of world dollars a game unit. A side the market has no number for (a good it does not model, a side the good lacks, a
     * year not solved) is handed back as the literal, so no market keeps a price it was once given. With no world market, call clearWorldPrices() and
     * the band is the good's literals exactly.
     */
    public void setWorldBand(WorldMarket world, java.util.function.ToDoubleFunction<Good> exportedLastMonth,
                             java.util.function.ToDoubleFunction<Good> importedLastMonth) {
        for (GoodsMarket m : markets.values()) {
            Good g = m.good();
            if (!world.trades(g)) {
                m.setWorldPrices(Double.NaN, Double.NaN);
                continue;
            }
            double exported = exportedLastMonth.applyAsDouble(g), imported = importedLastMonth.applyAsDouble(g);
            double[] band = world.band(g, exported, imported);
            // {floor, ceiling}: the export price is the floor and the import price the ceiling.
            m.setWorldPrices(band[1], band[0]);
            // ...and the slope it was struck on, so a works can ask what next month's band would be were it to export more (FL1).
            m.setWorldBandCurve(units -> world.band(g, units, imported), exported);
        }
    }

    /** Every market back on the good's literal prices: a city with no world market, or whose market was refused. */
    public void clearWorldPrices() {
        clearWorldPricesExcept(null);
    }

    /** Clears the world-market bands while retaining an independent quote, such as GoldPrice on load. */
    void clearWorldPricesExcept(Good kept) {
        for (GoodsMarket m : markets.values()) if (m.good() != kept) m.setWorldPrices(Double.NaN, Double.NaN);
    }

    /**
     * The one rate every market here was told, read off one of them.
     *
     * READ AND NOT KEPT, deliberately: a second copy of a number is a number
     * that can disagree with the first, and this codebase has been bitten four
     * times by a duplicated calculation. The caller that wants it has no good
     * in mind - the railway pricing a tonne of anything - so it should not have
     * to pick one arbitrarily to ask.
     */
    public double getExchangeRate() {
        for (GoodsMarket m : markets.values()) return m.getExchangeRate();
        return 1;
    }

    /* ===================================================================
       THE MONTH
       =================================================================== */

    /**
     * The seller-priced goods' months begin (FB3, FW6-C): every market whose good is not traded forgets last month's trades and
     * tally, as clear() does for each traded good when its clearing starts. Nothing did, so their trades list and their
     * localFilled, offered, bid, imported and exported grew for the city's whole life (housing held 1,161 trades at month 606). Called
     * in Game.nextMonth() before startOfMonthUpdate(), because the earliest seller-priced fill of a press is the luxury counter's,
     * inside it; the retail and real-estate sales come after, in simulateMonth()'s markets pass. The draws are not wiped, as startMonth() keeps them.
     */
    public void startSellerPricedMonth() {
        for (GoodsMarket m : markets.values()) {
            if (!m.good().traded()) m.startMonth();
        }
    }

    public void clearMonth(Sectors sectors, Game game) {

        // BF1: a demolished shed's lost stock cannot be sold by this clearing.
        for (Sector s : sectors.all()) s.writeOffUnhousedStock();

        /*
         * 0. THE FLEETS, before anything is made with them.
         *
         * A month of wear on every sector's lorries, and - once, on the first
         * pass a save from before vans ever runs - the fleet its standing plant
         * implies. First, because the ratio it sets is a multiplier on
         * everything the four steps below do, and because a sector that is
         * handed its opening fleet here is running at its own rate in the same
         * month rather than at zero for one of them. See Sector.runFleet().
         * ...and the month's diesel for them (0.7.83, batch O6), drawn off the
         * refiners' tanks and the world as the railway draws its own.
         */
        for (Sector s : sectors.all()) s.runFleet(sectors);
        // ...and the works' consumables, bought abroad at the rate the month's inputs are (0.7.112; Sector.buyConsumables()).
        for (Sector s : sectors.all()) s.buyConsumables();
        // ...and what each works will make, so what it orders is for that and no more (WN3; Sector, THE ORDER): before anything is made or bought.
        for (Sector s : sectors.all()) s.planOrders();
        LicenceFees.Production licences = game != null && game.foundedUnfitted() ? new LicenceFees.Production(game) : null;

        // 1. the flow goods are made
        for (Sector s : sectors.all()) {
            if (licences != null) licences.before(s, false);
            for (Good g : s.goodsMade()) {
                if (!g.stockable() && g.traded()) s.produceFlow(g);
            }
            if (licences != null) licences.made(s, false);
        }

        // 2. the seller-priced goods
        for (Sector s : sectors.all()) s.sellOwnPriced(this, game);

        /*
         * 2b. WHAT EACH BUYER CAN PAY FOR (0.7.12 round 6), after the shops
         * have sold, so the month's takings are in it, and before anybody
         * orders. See Sector, BUY ONLY WHAT IT CAN PAY FOR. With no city to
         * ask - a harness's bare market - nobody is limited.
         */
        for (Sector s : sectors.all()) {
            double budget = game == null ? Double.POSITIVE_INFINITY : game.purchaseBudget(s);
            // A maker's inputs come out of it first: they are bought whole. And
            // the orders its suppliers' credit covers apart (0.7.44; SupplierCredit).
            s.openPurchases(budget - orderValue(s, false), orderValue(s, true), coveredOrderValue(s));
        }

        // 3. the traded goods, in turn
        for (Good g : Good.values()) {
            if (!g.traded()) continue;
            clear(g, sectors);
        }
        for (Sector s : sectors.all()) s.closePurchases();

        // 4. into the warehouses, for next month
        for (Sector s : sectors.all()) {
            if (licences != null) licences.before(s, true);
            for (Good g : s.goodsMade()) {
                if (g.stockable() && g.traded()) s.produceStock(g, markets.get(g));
            }
            if (licences != null) licences.made(s, true);
        }

        // The producers already captured their bills. Only book those frozen
        // numbers here, before the next mix/run is chosen.
        if (licences != null) licences.finish();

        // 5. the month's loose ends
        for (Sector s : sectors.all()) s.endOfMonth(game);
        // ...and the pass is over: every share reads 1 again (WN3).
        for (Sector s : sectors.all()) s.endOrders();
    }

    /** What a sector's orders this month would come to, each at what a unit costs to bring in (GoodsMarket.landedPrice()): its orders for stock, or its inputs. */
    private double orderValue(Sector s, boolean stock) {
        double total = 0;
        for (Good g : Good.values()) {
            if (!g.traded() || !s.isUser(g) || s.buysAhead(g) != stock) continue;
            GoodsMarket m = markets.get(g);
            if (m == null) continue;
            double units = Math.max(0, s.bid(g));
            double unit = m.landedPrice();
            if (units > 0 && unit > 0 && Double.isFinite(unit)) total += units * unit;
        }
        return total;
    }

    /** ...and what its orders for the stock its suppliers' credit covers would come to (0.7.44; SupplierCredit): nothing without one. */
    private double coveredOrderValue(Sector s) {
        SupplierCredit credit = s.supplierCredit();
        if (credit == null) return 0;
        double total = 0;
        for (Good g : Good.values()) {
            if (!g.traded() || !s.isUser(g) || !s.hasPantry(g) || !credit.covers(g)) continue;
            GoodsMarket m = markets.get(g);
            if (m == null) continue;
            double units = Math.max(0, s.bid(g));
            double unit = m.landedPrice();
            if (units > 0 && unit > 0 && Double.isFinite(unit)) total += units * unit;
        }
        return total;
    }

    /** Prices one good, then everybody trades it. */
    private void clear(Good g, Sectors sectors) {

        GoodsMarket m = markets.get(g);
        m.startMonth();

        List<Sector> makers = new ArrayList<>();
        List<Sector> users = new ArrayList<>();
        for (Sector s : sectors.all()) {
            if (s.isMaker(g)) makers.add(s);
            if (s.isUser(g))  users.add(s);
        }

        // what will come, what is held, what is wanted
        double flow = 0, held = 0, wanted = 0;
        for (Sector s : makers) {
            flow += g.stockable() ? s.getPlannedOutput(g) : s.output(g).produced;
            held += s.getStock(g);
        }
        // ...and the city's, when it trades this good this month (0.7.85): its
        // release comes to market as a flow does, and its fill is wanted. A
        // city that bids offers nothing (CityTrader).
        double cityBid = city == null ? 0 : Math.max(0, city.cityBid(g));
        double cityOffer = city == null || cityBid > 0 ? 0 : Math.max(0, city.cityOffer(g));
        if (cityOffer > 0) flow += cityOffer;
        double[] bids = new double[users.size()];
        double[] asked = new double[users.size()];
        for (int j = 0; j < users.size(); j++) {
            asked[j] = Math.max(0, users.get(j).bid(g));
            // ...the share of an order for stock the buyer can pay for (0.7.12
            // round 6): an order it cannot pay for is not placed, so it is not
            // demand. A maker's input is bought whole - see Sector.
            bids[j] = users.get(j).buysAhead(g) ? asked[j] * users.get(j).purchaseShare(g) : asked[j];
            wanted += bids[j];
        }
        if (cityBid > 0) wanted += cityBid;
        // ...and what was drawn on demand since the last strike counts as wanted too
        double drawn = m.takeDrawn();
        wanted += drawn;
        m.noteBid(drawn);

        m.strike(flow, held, wanted);
        double price = m.getLocalPrice();

        double[] offers = new double[makers.size()];
        double offered = 0;
        for (int i = 0; i < makers.size(); i++) {
            offers[i] = Math.max(0, makers.get(i).offer(g, price));
            offered += offers[i];
            m.noteOffered(offers[i]);
        }
        if (cityOffer > 0) {
            offered += cityOffer;
            m.noteOffered(cityOffer);
        }
        /*
         * ...AND NEVER PAST WHAT IS LEFT OF IT, at what a unit will cost this
         * buyer now the price is struck: the local price on the share the
         * makers can fill, the import price on the rest. Cutting an order only
         * raises the share filled at home, never above the import price, so
         * what it is charged cannot pass what it had left. A good the world
         * does not sell is only ever filled at home, at the price.
         */
        double asking = 0;
        for (double b : bids) asking += b;
        if (cityBid > 0) asking += cityBid;
        // ...and with every order cut to nothing, the share the makers could
        // have filled: all of it at home if anybody here offers, none if not.
        double filled = asking > 0 ? Math.min(1, offered / asking) : offered > 0 ? 1 : 0;
        double unit = g.importable() ? filled * price + (1 - filled) * m.importPrice() : price;
        double unitValue = g.importable() ? unit : filled * price;
        for (int j = 0; j < users.size(); j++) {
            Sector u = users.get(j);
            if (u.buysAhead(g) && unit > 0 && bids[j] * unit > u.purchasesLeft()) bids[j] = u.purchasesLeft() / unit;
            u.noteForgone(g, asked[j] - bids[j], (asked[j] - bids[j]) * unitValue);
        }

        double bid = 0;
        for (int j = 0; j < users.size(); j++) {
            users.get(j).input(g).bid = bids[j];
            users.get(j).input(g).needed = users.get(j).getInputAtCapacity(g) * users.get(j).getOperatingRate();
            m.noteBid(bids[j]);
            bid += bids[j];
        }
        if (cityBid > 0) {
            m.noteBid(cityBid);
            bid += cityBid;
        }

        /*
         * THE RECEIPTS ARE THE BOOKINGS (MKR1, 2026-11-29; REV-MKR1 2). Each
         * buyer's take is its share() of the fill, handed over seller by seller
         * (handOver(): the makers in turn, the city's release last), each give
         * its own trade. What each seller has left of its offer is kept exactly,
         * as doubles that sum to it (less(): no seller gives past its offer, and
         * its gives sum to what it gave, to the bit), and what each buyer still
         * needs is kept exactly too, so the world sells what the sellers did not
         * give, exactly: nothing when they cover it. A maker that offers its whole
         * shed offers the shed's rest with it (Sector.shed()), so a shed sold out
         * is empty.
         */
        int sellers = makers.size() + 1;
        double[][] onOffer = new double[sellers][];
        for (int i = 0; i < makers.size(); i++) {
            Sector s = makers.get(i);
            onOffer[i] = g.stockable() && offers[i] > 0 && offers[i] == s.getStock(g) ? s.shed(g) : new double[] { offers[i] };
        }
        onOffer[makers.size()] = new double[] { cityOffer };
        // ...the buyers in turn, the city last; and what each was handed, booked
        int buyers = users.size() + 1, cityAt = users.size();
        double[] asks = new double[buyers];
        System.arraycopy(bids, 0, asks, 0, users.size());
        asks[cityAt] = cityBid;
        Give[] to = new Give[buyers];
        for (int j = 0; j < users.size(); j++) {
            Sector u = users.get(j);
            to[j] = (i, units) -> {
                if (i < makers.size()) {
                    trade(m, makers.get(i), u, units, price);
                    return;
                }
                // ...and from the city's release, its share of the offers (0.7.85).
                Trade t = m.record(Trade.CITY, u.key(), units, price);
                u.bookPurchase(t);
                u.receiveInput(g, units);
                city.citySold(t);
            };
        }
        // ...and the city's fill, from the makers here (0.7.85); a city that bids releases nothing (CityTrader).
        to[cityAt] = (i, units) -> {
            if (i >= makers.size()) return;
            Trade t = m.record(makers.get(i).key(), Trade.CITY, units, price);
            makers.get(i).bookSale(t);
            makers.get(i).takeFromStock(g, units);
            city.cityBought(t);
        };
        double[][] stillShort = allocate(onOffer, offered, asks, bid, to);

        // the shortfall, from the world: what each buyer still needs, exactly - its
        // double, and the rest below its last digit in a trade of its own where there is one
        if (g.importable()) {
            double importPrice = m.importPrice();
            for (int j = 0; j < users.size(); j++) {
                for (double shortfall : stillShort[j]) {
                    if (!(shortfall > 0)) continue;
                    Trade t = m.record(Trade.WORLD, users.get(j).key(), shortfall, importPrice);
                    users.get(j).bookPurchase(t);
                    users.get(j).receiveInput(g, shortfall);
                }
            }
            // ...and the city's (0.7.85).
            for (double shortfall : stillShort[cityAt]) {
                if (shortfall > 0) city.cityBought(m.record(Trade.WORLD, Trade.CITY, shortfall, importPrice));
            }
        }

        // the makers' unsold flow, to the world or to nobody
        for (Sector s : makers) s.shipUnsoldFlow(g, m);
        // BF1: the world also buys what remains in a maker's shed.
        for (Sector s : makers) s.shipUnsoldStock(g, m);
        // ...and the city's release past what the buyers took STAYS IN ITS TANKS (0.7.103, batch P4; Jerus's
        // A8, 2026-10-10): it shipped at the export price as the wells' unsold crude does from 0.7.85 (star O8-4).
        // A reserve is the city's to hold for a shock, so only what the buyers here take leaves it.
        if (city != null && (cityBid > 0 || cityOffer > 0)) city.cityCleared(g);
        // ...and each buyer told its good has cleared (0.7.85; Sector.afterClearing()).
        for (Sector u : users) u.afterClearing(g);

        m.closeMonth();
    }

    /**
     * A buyer's share of the month's local fill: its whole bid, exactly, when
     * the offers cover the bids (fill >= bid), its pro rata share otherwise.
     * The sums are doubles, which round either way: allocate() closes what they
     * get wrong, so the share is who gets what, never how much is got in all.
     * WHY (MKR1, 2026-11-29): it was bid x fill / bid, and with fill == bid
     * x * x / x rounds a step either way in about one bid in twelve; a step
     * low was bought from the world as an import (RefineryCheck's town, m18:
     * 9.09e-13 barrels, 2^-40, against "imported == 0"), a step high taken
     * from the makers past the bid.
     */
    private static double share(double asked, double fill, double bid) {
        if (asked <= 0 || bid <= 0) return 0;
        return fill >= bid ? asked : Math.min(asked, asked * fill / bid);
    }

    /**
     * One clearing's hand-over, whole (THE RECEIPTS ARE THE BOOKINGS): what
     * each seller offers (`onOffer`: the makers, then the city's release; each
     * as doubles that sum to it, largest first, less()), handed to the buyers
     * (`asks`: the sectors, then the city) in turn, each give through the
     * buyer's own `to`, and what each buyer still needs after, exactly, in the
     * same form: the world sells that. `offered` and `bid` are the doubles' sums
     * the market struck on. Bids the offers cover, on their exact sums, leave
     * nothing needed; offers the bids pass are sold whole.
     */
    static double[][] allocate(double[][] onOffer, double offered, double[] asks, double bid, Give[] to) {
        double[][] left = onOffer.clone(), needs = new double[asks.length][];
        for (int j = 0; j < asks.length; j++) needs[j] = new double[] { Math.max(0, asks[j]) };
        double fill = Math.min(offered, bid);
        if (!(fill > 0)) return needs;
        for (int j = 0; j < asks.length; j++) {
            if (asks[j] > 0) handOver(needs, j, share(asks[j], fill, bid), onOffer, offered, left, to[j]);
        }
        // AND EVERY OFFER THAT SOMEBODY STILL NEEDS IS SOLD (MKR1): the shares, and the doubles' sums they are struck
        // on, round either way, so what they left of the offers goes to whoever is still short, in turn, before the
        // world sells anybody anything. After it no buyer is short or no offer has anything left.
        for (int j = 0; j < asks.length; j++) {
            if (needs[j][0] > 0) handOver(needs, j, needs[j][0], onOffer, offered, left, to[j]);
        }
        return needs;
    }

    /** One give of a hand-over: seller `seller` (onOffer's index) hands the buyer `units`, booked as its own trade. */
    interface Give { void units(int seller, double units); }

    /** How many times a hand-over goes round the sellers for what is still to give before it stops: a covered need closes in one or two (handOver()). */
    static final int HAND_OVER_ROUNDS = 64;

    /**
     * One buyer's take, handed over by the sellers (THE RECEIPTS ARE THE
     * BOOKINGS). `needs[j]` is what the buyer still needs, exactly (less()),
     * and every give lowers it, so what is left of it after is what the world
     * sells, exactly. The sellers are `onOffer`'s order (the makers, then the
     * city's release); what each has left is `left`, exactly. Every seller but
     * the one with most on offer gives its pro rata share of the take, that one
     * the rest, and then, round the sellers again, whoever has some left gives
     * what is still to give, until nobody can give more; each give is at most
     * what the buyer still wants and the largest double of the need and of the
     * offer (giveOf()). So the gives and the shortfall sum to the bid to the
     * bit, and no seller gives past its offer. Each give empties the largest
     * double of the need or of an offer (the lesser of the two), and what is
     * then left of that one is its rest; so it ends with the need closed or the
     * offers sold.
     * WHY (MKR1, REV-MKR1 1 and 2): each seller gave take x offer / offered,
     * which rounds (a lone seller offering twice the bid gave x * 2x / 2x, a
     * step short, and nobody booked the step); then the gives were rounded
     * down to the bid's last digit, which left a step of offers that covered
     * the bid to the bit for the world to sell, and what was left of an offer
     * was a rounded double, which let the next buyer take a step that was not
     * there.
     */
    private static void handOver(double[][] needs, int j, double take, double[][] onOffer, double offered, double[][] left, Give give) {
        // ...of which the world sells, by the share, `keep`: none when the take is the whole need.
        double keep = take >= needs[j][0] ? 0 : needs[j][0] - take;
        int n = onOffer.length, most = -1;
        for (int i = 0; i < n; i++) if (onOffer[i][0] > 0 && (most < 0 || onOffer[i][0] > onOffer[most][0])) most = i;
        if (most < 0 || !(take > 0) || !(offered > 0)) return;
        for (int i = 0; i < n; i++) {
            if (i == most || onOffer[i][0] <= 0) continue;
            giveOf(i, Math.min(take * onOffer[i][0] / offered, needs[j][0] - keep), needs, j, left, give);
        }
        giveOf(most, needs[j][0] - keep, needs, j, left, give);
        for (int round = 0; round < HAND_OVER_ROUNDS && needs[j][0] > keep; round++) {
            double[] was = needs[j];
            for (int i = 0; i < n && needs[j][0] > keep; i++) giveOf(i, needs[j][0] - keep, needs, j, left, give);
            if (needs[j] == was) break;                // nobody gave anything: less() always returns a new one
        }
    }

    /**
     * Seller i gives buyer j what it can of `want`, in one trade: at most
     * `want`, the largest double of the buyer's need and the largest of what
     * the seller has left, so never past either; both lowered by it, exactly
     * (less(); MKR1).
     */
    private static void giveOf(int i, double want, double[][] needs, int j, double[][] left, Give give) {
        double units = Math.min(Math.min(want, needs[j][0]), left[i][0]);
        if (!(units > 0)) return;
        left[i] = less(left[i], units);
        needs[j] = less(needs[j], units);
        give.units(i, units);
    }

    /**
     * An exact amount less some units, exactly. The amount is doubles that sum
     * to it, largest first, each the largest double at or below what the ones
     * before it leave (so one double, { 0 } for none, unless a subtraction left
     * digits a double cannot hold); `units` is at most the first, and what comes
     * back is in the same form.
     * WHY (MKR1, REV-MKR1 2): a double cannot hold every remainder - 1 less
     * 1/4 + 2^-54 is no double - so a shed or an offer that a sale lowered by
     * a rounded subtraction held a step more or less than it had, and the next
     * buyer could take the step that was not there. The rest is kept beside
     * it, so no seller gives past what it has and what left it is what it
     * sold, to the bit, and the first double alone is never more than is there.
     * Two doubles hold nearly every remainder (TwoSum, Fast2Sum, and the test
     * that they lost nothing); the rare one that needs a third - a give so much
     * smaller than what is held that its digits reach past both - is struck in
     * decimals (lessExactly()). Sector.takeFromStock() keeps a shed so too.
     */
    static double[] less(double[] held, double units) {
        if (held.length > 2) return lessExactly(held, units);
        double rest = held.length > 1 ? held[1] : 0;
        double a = held[0] - units;                    // units <= held[0], so a >= 0 (and Fast2Sum holds)
        double t = (held[0] - a) - units;              // held[0] - units == a + t, exactly
        double s = t + rest;
        if (twoSumError(t, rest, s) != 0) return lessExactly(held, units);
        double h = a + s, l = twoSumError(a, s, h);    // a + s == h + l, exactly
        if (l < 0) {                                   // h is a step above: the double at or below, and its rest
            double below = Math.nextDown(h), step = h - below, r = step + l;
            if (twoSumError(step, l, r) != 0) return lessExactly(held, units);
            h = below;
            l = r;
        }
        return l > 0 ? h > 0 ? new double[] { h, l } : new double[] { l } : new double[] { h };
    }

    /** less() where two doubles do not hold what is left: the decimals of it, and the largest double at or below what is left of them, over and over. */
    private static double[] lessExactly(double[] held, double units) {
        BigDecimal left = new BigDecimal(units).negate();
        for (double part : held) left = left.add(new BigDecimal(part));
        List<Double> parts = new ArrayList<>();
        while (left.signum() > 0) {
            double part = left.doubleValue();
            if (new BigDecimal(part).compareTo(left) > 0) part = Math.nextDown(part);
            parts.add(part);
            left = left.subtract(new BigDecimal(part));
        }
        if (parts.isEmpty()) return new double[] { 0 };
        double[] out = new double[parts.size()];
        for (int i = 0; i < out.length; i++) out[i] = parts.get(i);
        return out;
    }

    /** What x + y rounded off, exactly: x + y == s + the error, s being fl(x + y) (Knuth's TwoSum). */
    private static double twoSumError(double x, double y, double s) {
        double bp = s - x, ap = s - bp;
        return (x - ap) + (y - bp);
    }

    /** One local fill between two sectors, booked both sides. */
    private void trade(GoodsMarket m, Sector seller, Sector buyer, double units, double price) {
        Trade t = m.record(seller.key(), buyer.key(), units, price);
        seller.bookSale(t);
        seller.takeFromStock(m.good(), units);
        buyer.bookPurchase(t);
        buyer.receiveInput(m.good(), units);
    }

    /* ===================================================================
       DRAWS - taken on demand, at the price of the month
       =================================================================== */

    /** What a draw came to. */
    public record Draw(double units, double local, double imported, double localCost, double importCost) {
        public double cost() { return localCost + importCost; }
    }

    /**
     * What a draw WOULD come to, at today's prices, without taking anything -
     * the quote the build screen shows and the affordability check uses.
     * The same split draw() makes, so a quote is what is charged.
     */
    public Draw quote(Good g, double units, Sectors sectors) {
        return quote(g, units, sectors, 0);
    }

    /**
     * ...with `takenAhead` units of the makers' stock drawn first by orders
     * placed before this one (0.7.83: the refiners' bitumen a run's earlier
     * roads take as they are placed - Game.buildRunInvoice()). Nothing ahead
     * is the quote above, to the bit.
     */
    public Draw quote(Good g, double units, Sectors sectors, double takenAhead) {
        if (!(units > 0)) return new Draw(0, 0, 0, 0, 0);
        GoodsMarket m = markets.get(g);
        double held = 0;
        for (Sector s : sectors.all()) if (s.isMaker(g)) held += s.getStock(g);
        if (takenAhead > 0) held = Math.max(0, held - takenAhead);
        double local = Math.min(units, held);
        double shortfall = units - local;
        double imported = g.importable() ? shortfall : 0;
        return new Draw(units, local, imported, local * m.getLocalPrice(),
                imported * (g.importable() ? m.importPrice() : 0));
    }

    /**
     * Takes units of a good now, from whoever makes and holds it, and
     * imports the rest.
     *
     * @param buyer   the sector taking it, or null for the city
     * @param buyerKey what to book the trade against when the buyer is not a sector
     */
    public Draw draw(Good g, Sector buyer, String buyerKey, double units, Sectors sectors) {

        if (!(units > 0)) return new Draw(0, 0, 0, 0, 0);
        GoodsMarket m = markets.get(g);
        double price = m.getLocalPrice();
        String who = buyer != null ? buyer.key() : buyerKey;

        double held = 0;
        List<Sector> makers = new ArrayList<>();
        for (Sector s : sectors.all()) {
            if (!s.isMaker(g) || s.getStock(g) <= 0) continue;
            makers.add(s);
            held += s.getStock(g);
        }

        double local = Math.min(units, held);
        double localCost = 0;
        if (local > 0) {
            for (Sector s : makers) {
                double share = local * s.getStock(g) / held;
                if (share <= 0) continue;
                Trade t = m.record(s.key(), who, share, price);
                m.logDraw(t);   // kept past the clearing (FW5, 2026-10-25)
                s.bookSale(t);
                s.takeFromStock(g, share);
                if (buyer != null) buyer.bookPurchase(t);
                localCost += t.value();
            }
        }

        double imported = 0, importCost = 0;
        double shortfall = units - local;
        if (shortfall > 0 && g.importable()) {
            Trade t = m.record(Trade.WORLD, who, shortfall, m.importPrice());
            m.logDraw(t);
            if (buyer != null) buyer.bookPurchase(t);
            imported = shortfall;
            importCost = t.value();
        }

        m.noteDrawn(units);
        return new Draw(units, local, imported, localCost, importCost);
    }

    /**
     * The month is over: every market forgets the draws it kept (FW5,
     * 2026-10-25). Called in Game.nextMonth() after its last draw and before
     * its saves (FB3): the month's draws were shown with its fills, and a
     * draw from here on - a hand order between the presses, the
     * auto-builder at the top of the next month - is the next month's, the
     * only draws a save carries.
     */
    public void closeMonth() {
        drawsClosed = 0;
        for (GoodsMarket m : markets.values()) {
            drawsClosed += m.monthsDraws().size();
            m.closeDraws();
        }
    }

    /** How many draws the last closeMonth() forgot, every market's together (FB3): what a save taken before it would have carried. Not saved; ReloadCheck reads it. */
    private int drawsClosed;

    /** ...read. */
    public int drawsClosedLastMonth() { return drawsClosed; }

    /**
     * Puts the draws made before the strike back on their sellers' rows
     * (FW5, 2026-10-25). Called right after the strike banks the month and
     * clears the rows, so every draw logged at that moment was made before
     * it: the railway's diesel and its trucks', bitumen ordered between the
     * presses or by the auto-builder, which the strike's clearing of the
     * rows would otherwise lose. Units only; the money is on the statements
     * the strike has already struck.
     *
     * SELLER SIDE ONLY, and on purpose: the railway bills a month's trade at
     * the top of the next from the BUYERS' rows (Sector.unitsBoughtLocal(),
     * unitsImported(), Haulage.legTonnes()), and the month's trade a save
     * carries is read off them too, so a buyer's row refilled here would be
     * billed as freight nobody moved. A seller's soldLocal is read by no
     * model code for a stockable good, only by the screens.
     */
    public void rowDrawsBeforeStrike(Sectors sectors) {
        for (GoodsMarket m : markets.values()) {
            for (Trade t : m.monthsDraws()) {
                if (t.isImport()) continue;
                Sector s = sectors.byKey(t.seller());
                if (s != null) s.output(t.good()).soldLocal += t.units();
            }
        }
    }

    /* ===================================================================
       READERS
       =================================================================== */

    /** Units the world sold the city this month, of one good, from the markets' own record. */
    public double importedUnits(Good g) { return markets.get(g).getImported(); }
    public double exportedUnits(Good g) { return markets.get(g).getExported(); }

    /* ===================================================================
       SAVE, RESET, THE REFORM
       =================================================================== */

    /**
     * One market as a save carries it: the price it traded at, the strike behind it and, since FW6 (2026-10-25), the
     * month's tally (units imported, exported, filled at home, offered, bid) and the units drawn since the last clearing.
     * An older save lacks the tally's keys and reads none, as it did. Since FB3 (FW6-C) the draws themselves cross too
     * (the list below), so a hand order made between the presses keeps its seller's row after a load.
     */
    public static final class State {
        public String good;
        public double price, flow, stock, demand;
        public double[] taken;
        public double imported, exported, localFilled, offered, bid, drawn;
        /**
         * The month's draws since it last closed (FB3, FW6-C): who sold, who bought, how many units, at what price; the good is this
         * State's. Null when there are none, so a save without draws writes no key, and an older save reads none, as it did.
         */
        public List<DrawRow> draws;
        /** One of the month's draws, as a save carries it (FB3, FW6-C): a Trade without its good. */
        public static final class DrawRow {
            public String seller, buyer;
            public double units, price;
        }
        /**
         * The world's band the month was struck at (WN3): its import and export prices, thousands of world dollars a unit. Boxed: null is the
         * good's literal, so a city with no world market writes neither key, and a save without them reads the literals.
         */
        public Double worldImport, worldExport;
        /** Gold's spot D$ quote, separate from ordinary goods' lagged, inflation-adjusted rate (GD4). */
        public Double goldExchangeRate;
    }

    public List<State> toState() {
        List<State> out = new ArrayList<>();
        for (GoodsMarket m : markets.values()) {
            State s = new State();
            s.good = m.good().name();
            if (m.good() == Good.GOLD) s.goldExchangeRate = m.getExchangeRate();
            s.price = m.getLocalPrice();
            s.flow = m.getSupplyFlow();
            s.stock = m.getSupplyStock();
            s.demand = m.getDemand();
            s.taken = m.getTakenHistory();
            s.imported = m.getImported();
            s.exported = m.getExported();
            s.localFilled = m.getLocalFilled();
            s.offered = m.getOffered();
            s.bid = m.getBid();
            s.drawn = m.getDrawn();
            // The draws since the month last closed (FB3, FW6-C): none writes no key.
            if (!m.monthsDraws().isEmpty()) {
                s.draws = new ArrayList<>();
                for (Trade t : m.monthsDraws()) {
                    State.DrawRow d = new State.DrawRow();
                    d.seller = t.seller();
                    d.buyer = t.buyer();
                    d.units = t.units();
                    d.price = t.price();
                    s.draws.add(d);
                }
            }
            // ...and the band it was struck at (WN3): the tally above is what the next band is made of, and the draws between presses read this one.
            s.worldImport = Double.isNaN(m.getWorldImportSet()) ? null : m.getWorldImportSet();
            s.worldExport = Double.isNaN(m.getWorldExportSet()) ? null : m.getWorldExportSet();
            out.add(s);
        }
        return out;
    }

    public void restore(List<State> saved) {
        if (saved == null) return;
        for (State s : saved) {
            if (s == null) continue;
            Good g = Good.byName(s.good);
            if (g == null) continue;
            GoodsMarket m = markets.get(g);
            m.setLocalPrice(s.price);
            m.restoreStrike(s.flow, s.stock, s.demand);
            m.restoreTally(s.imported, s.exported, s.localFilled, s.offered, s.bid, s.drawn);
            m.restoreDraws(s.draws);
            m.restoreTakenHistory(s.taken);
            // The band (WN3): put back as it was struck, never recomputed, so a city loaded between two presses draws at the prices the one saved would.
            m.setWorldPrices(s.worldImport == null ? Double.NaN : s.worldImport, s.worldExport == null ? Double.NaN : s.worldExport);
            if (g == Good.GOLD && s.goldExchangeRate != null && Double.isFinite(s.goldExchangeRate) && s.goldExchangeRate > 0) {
                m.setExchangeRate(s.goldExchangeRate);
            }
        }
    }

    public void reset() {
        for (GoodsMarket m : markets.values()) m.reset();
    }

    public void redenominate(double scale) {
        for (GoodsMarket m : markets.values()) m.redenominate(scale);
    }
}
