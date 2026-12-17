package ham.citybuildersim;

import ham.citybuildersim.IndustryView.Origin;
import ham.citybuildersim.IndustryView.Part;
import ham.citybuildersim.SectorView.Band.Kind;
import ham.citybuildersim.sectors.Haulage;
import ham.citybuildersim.sectors.PortDivision;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One sector's month as a picture's figures, for every sector the refinery and the ten industries do not take (UX25):
 * what it bought and from whom, each kind of its works with its run and the gate one more would fail, what it made
 * and who took it, what it holds, the power it made and sold, and the bands that close each works and each good so that
 * every picture foots. In goods for the seven that make things (tonnes, as IndustryView draws a works), in money for the
 * seven whose goods are a meal and a haircut and a kilo of fish that share no unit (thousands, as the books keep them).
 *
 * WHY. Until UX25 these fourteen sectors drew SectorScreen.flowCard: columns of rows with chevrons, and then (UX24) a
 * money Sankey, with no works in it, no seller and no buyer, no store and no gate. Jerus, 2 December, of Iron & Steel's
 * Operations: "You know i also meant this right?", then "Yes full every sector and a total as well". This is the
 * steelworks' level of detail for each of them, and the figures of it: SectorPicture lays them out and The month paints
 * that. The total, The chain's Picture, is UX26's and is built on these Views.
 *
 * WHICH MONTH, as IndustryView says it: the production rows and the market's fills are the month just played, and they
 * are not saved. After a load the goods form draws nothing and says a month must run; the money form draws the books'
 * money, which is saved, with no split by seller and says so in one line (View.notice()).
 *
 * THE CLOSING BANDS. Each works takes goods in and makes goods out, and what a recipe gains or loses is a band of its own
 * (RECIPE: the water in a Bottling Plant's 60 t made from 8 t). Each good is closed with its store: a draw from it
 * where the recipe at the run took more than the month bought (a STORE part of the feed), "Into the store" where less,
 * a sale out of last month's store or a good made into it (STORE); the lorries' diesel and the vans bought for the fleet,
 * which no recipe uses (FLEET); and the recipe at the run against what the books made (IDLE, 0 on every city probed, kept
 * so that a gap shows). In the money form the one band is the added value, revenue less inputs (ADDED), split in the
 * income statement's own rows (View.added()). foot() adds it all up again and is empty for every picture drawn.
 *
 * THE BOOKS AND THE RECORD DISAGREE and this does not mend it: booksGap() is the books' sales less the trade record's,
 * by good (Food Processing's sales are $477.0M in the record against $438.8M of revenue; SalesFoot is the bridge).
 *
 * Pure: it reads the city and changes nothing; the rows are read without making any (Sector.inputRow(), outputRow()).
 */
public final class SectorView {

    private SectorView() { }

    /* =====================================================================
       WHO IS DRAWN HOW
       ===================================================================== */

    /** The seven sectors drawn in goods, in Sectors.KEYS' order; every other sector this view covers is drawn in money, so a sector added later is drawn by money until it is named here. */
    public static final List<String> GOODS_MAKERS = List.of(Sectors.INDUSTRY, Sectors.MATERIALS, Sectors.MANUFACTURING,
            Sectors.AGRICULTURE, Sectors.FOOD_PROCESSING, Sectors.AUTOMOTIVE, Sectors.OIL);

    /** The least that counts as a difference in goods: a unit of the good. */
    public static final double UNIT = 1;

    /** ...and in money: a cent, in the thousands the books keep. */
    public static final double CENT = Sankey.Unit.MONEY.tolerance;

    /** A share of a figure below which a remainder is a rounding of the sums and not a part (IndustryViewCheck's near()). */
    private static final double REST = 1e-6;

    /** The gate of the six that binds counts only when its ratio is under one by more than this. */
    private static final double BINDS = 1e-9;

    /** How a sector is drawn. */
    public enum Form {
        /** Every good in tonnes, through Good.tonnesPerUnit(). */
        GOODS,
        /** Every figure in thousands of the city's money, as the books keep them. */
        MONEY
    }

    /** Whether this view draws a sector: every sector the refinery (RefineryView) and the ten industries (IndustryView.covers) do not. */
    public static boolean covers(Sector s) {
        return s != null && !Sectors.REFINING.equals(s.key()) && !IndustryView.covers(s);
    }

    /** How a sector is drawn: in goods for GOODS_MAKERS, in money for the rest. */
    public static Form formOf(Sector s) {
        return s != null && GOODS_MAKERS.contains(s.key()) ? Form.GOODS : Form.MONEY;
    }

    /* =====================================================================
       THE RECORDS
       ===================================================================== */

    /**
     * A good or a service a sector took in, split by where it came from.
     *
     * @param good       the good, or null for a service (haulage, fuel, upkeep supplies) - its one part's units are its money
     * @param name       what it is called
     * @param needed     what its works needed of it at the month's rate (Input.needed); 0 for a service
     * @param parts      where it came from: its own works (CAPTIVE), each seller in the city (HOME, by seller, off the trade
     *                   record), what the books bought at home past the record (HOME with a null party: "no seller recorded"),
     *                   the world (WORLD), and the recipe's draw on its own store (STORE, the goods form)
     * @param money      the statement's money for it, thousands (In.money())
     * @param moneyAbroad ...of it, what was landed (In.moneyAbroad()), so a part's money is the books' and not a price times units
     */
    public record Feed(Good good, String name, double needed, List<Part> parts, double money, double moneyAbroad) {
        /** Everything its parts hold, units: a service's is its money. */
        public double units() {
            double t = 0;
            for (Part p : parts) t += p.units();
            return t;
        }

        /** A part's money: the home parts share the money bought at home by their units, the world's takes what was landed, its own works' and its store's none. */
        public double moneyOf(Part p) {
            return partMoney(parts, p, money, moneyAbroad);
        }
    }

    /**
     * One kind of a sector's works.
     *
     * @param template the building; null for the one block of a sector with flows and no template (Business Services)
     * @param standing finished (BuildingManager.getQuantity())
     * @param onSite   on site (getUnderConstructionById())
     * @param run      the share of nameplate it ran at: the sector's rate, the product of SectorFlow.Plant.ratios()
     * @param uses     the units of each good its buildings standing use, at that run
     * @param makes    ...and make
     * @param oneMore  one more of it, as the build card's investors weigh it: the gate it would fail first, its estimate, its
     *                 word (BuildCard.investors()); null with no template
     * @param binds    the throttle that holds the sector's run under nameplate (SectorFlow.THROTTLES: staffed, power, water,
     *                 roads, well, freight), where the least ratio is under one, else null; every kind runs at the sector's rate,
     *                 so the gate that binds is the sector's and is named on each
     */
    public record Works(BuildingsTemplate template, long standing, long onSite, double run, Map<Good, Double> uses,
                        Map<Good, Double> makes, BuildCard.Investors oneMore, String binds) {
        /** Its kind's name: the building's, or the sector's for the block with no template. */
        public String name() { return template == null ? "" : template.getName(); }
        /** Whether a building of the kind stands or is on site: what the picture draws as a block. */
        public boolean built() { return standing > 0 || onSite > 0; }
    }

    /**
     * A good or a service a sector made or sold, and who took it.
     *
     * @param good       the good, or null for work billed (its one taker's units are its money)
     * @param name       what it is called
     * @param made       made this month (Output.produced + exportBound + captive); a service's is its money
     * @param fromStore  sold or shipped past what was made: out of last month's store, units
     * @param intoStore  made past what was sold or shipped: into the store, units
     * @param takers     who took it: its own works (CAPTIVE), each buyer in the city (HOME, by buyer, off the trade record: a
     *                   sector's key, households or city), what the books sold at home past the record (HOME with a null party:
     *                   "buyer not recorded", or the households for a good with no market the household basket buys), the world (WORLD)
     * @param money      the statement's money for it, thousands (Out.money())
     * @param moneyAbroad ...of it, what was shipped (Out.moneyAbroad())
     */
    public record Product(Good good, String name, double made, double fromStore, double intoStore, List<Part> takers,
                          double money, double moneyAbroad) {
        /** Everything its takers took, units: a service's is its money. */
        public double units() {
            double t = 0;
            for (Part p : takers) t += p.units();
            return t;
        }

        /** A taker's money, as Feed.moneyOf() shares it. */
        public double moneyOf(Part p) {
            return partMoney(takers, p, money, moneyAbroad);
        }
    }

    /**
     * A closing band: what makes a works or a good foot.
     *
     * @param label  its words
     * @param amount how much, tonnes or thousands, never negative
     * @param kind   which
     * @param in     whether it comes into the works or the good (a gain, a draw from the store) and not out of it
     * @param good   the good it closes, or null for a works'
     * @param works  the works it closes, or null for a good's
     */
    public record Band(String label, double amount, Band.Kind kind, boolean in, Good good, Works works) {

        /** What a closing band is. */
        public enum Kind {
            /** What a recipe gains or loses on the way, tonnes: the water in a Bottling Plant's 60 t made from 8 t. */
            RECIPE,
            /** A good out of last month's store ("From the store"), or into it ("Into the store"). */
            STORE,
            /** The money form's value added: revenue less inputs. */
            ADDED,
            /** The vans, trucks and lorries' diesel a goods maker bought for its fleet, which no recipe uses. */
            FLEET,
            /** The recipe at the run against what the books made: 0 on every city probed, kept so a gap shows. */
            IDLE
        }
    }

    /**
     * A good the sector holds at the month's end.
     *
     * @param good  the good
     * @param units in its store now (Out.stock)
     * @param money ...at the city's price of it (Out.price): 0 for a good the seller prices, which has none
     */
    public record Held(Good good, double units, double money) { }

    /** What the sector holds at the month's end, drawn under its roof. */
    public record Tank(List<Held> held) {
        /** Its money, thousands. */
        public double money() {
            double t = 0;
            for (Held h : held) t += h.money();
            return t;
        }
    }

    /**
     * One row of the income statement the added value splits into (SectorStatements.income()).
     *
     * @param id     the row's id (SectorStatements.PAYROLL ...)
     * @param label  its words
     * @param amount thousands: a cost is positive, and the profit as it stands; they sum to View.addedMoney()
     */
    public record Added(String id, String label, double amount) { }

    /**
     * A sector's month.
     *
     * @param sector      the sector
     * @param form        how it is drawn
     * @param unit        "t" in goods, "$" in money
     * @param counted     whether the month's rows and fills are this month's: false after a load until a month runs
     * @param rate        its plant's rate (getOperatingRate()); 0 with nothing standing
     * @param standing    its buildings standing
     * @param onSite      ...and on site
     * @param feeds       what it took in, in the flow's order and then the recipe's goods the month bought none of; empty in goods after a load
     * @param works       its kinds of works: each standing or being built (a draw weighs only what it shows, KT2), or the one block of a sector with no template
     * @param products    what it made or sold, as the feeds are ordered; empty in goods after a load
     * @param closing     the closing bands of every works and good
     * @param power       its works' power, as IndustryView reads it
     * @param tank        what it holds
     * @param added       the money form's added value in the income statement's rows: the sales tax, every line between the inputs
     *                    and the profit, negated, and the profit as it stands; empty in goods or with no month struck
     * @param recordSales the trade record's sales by good, thousands (each fill's units times its price: Trade.value(), thousands
     *                    as SalesFoot reads it), which booksGap() reads
     */
    public record View(Sector sector, Form form, String unit, boolean counted, double rate, long standing, long onSite,
                       List<Feed> feeds, List<Works> works, List<Product> products, List<Band> closing,
                       IndustryView.Power power, Tank tank, List<Added> added, Map<Good, Double> recordSales, double moneyUnit) {

        public double cent() { return CENT / moneyUnit; }

        /** Whether there is a picture: a building standing (or the one block of a sector with no template), and in goods the month counted. */
        public boolean drawn() {
            boolean has = standing > 0;
            for (Works w : works) has |= w.template() == null;
            return has && (counted || form == Form.MONEY);
        }

        /** The one line after a load in the money form: who sold and who bought shows once a month has run; else null. */
        public String notice() {
            return form == Form.MONEY && !counted && drawn()
                    ? "Who sold and who bought shows once a month has run: these are the books' figures." : null;
        }

        /** A good in the picture's measure: tonnes in goods, through Good.tonnesPerUnit() (0 where it has none); 0 in money. */
        public double drawn(Good g, double units) {
            return form != Form.GOODS || g == null || !Double.isFinite(units) ? 0 : units * g.tonnesPerUnit();
        }

        /** A feed's part in the picture's measure: tonnes in goods (0 for a service), the part's money in money. */
        public double feedDrawn(Feed f, Part p) {
            return form == Form.MONEY ? f.moneyOf(p) : drawn(f.good(), p.units());
        }

        /** A taker's part in the picture's measure. */
        public double takerDrawn(Product pr, Part p) {
            return form == Form.MONEY ? pr.moneyOf(p) : drawn(pr.good(), p.units());
        }

        /** A kind's share of the sector's money: each good's money shared among the kinds that make it by their makes at the run, by standing where nothing it makes was sold; the shares sum to 1. */
        public double share(Works w) {
            double[] s = shares(works, products);
            for (int i = 0; i < s.length; i++) if (works.get(i) == w) return s[i];
            return 0;
        }

        /** What goes into a kind: goods, the tonnes of its recipe at the run; money, its share of the inputs. */
        public double worksIn(Works w) {
            if (form == Form.MONEY) return share(w) * inputsMoney();
            double t = 0;
            for (Map.Entry<Good, Double> e : w.uses().entrySet()) t += drawn(e.getKey(), e.getValue());
            return t;
        }

        /** What comes out of a kind: goods, the tonnes its recipe makes at the run; money, its share of the revenue. */
        public double worksOut(Works w) {
            if (form == Form.MONEY) return share(w) * revenueMoney();
            double t = 0;
            for (Map.Entry<Good, Double> e : w.makes().entrySet()) t += drawn(e.getKey(), e.getValue());
            return t;
        }

        /** The closing bands of a kind. */
        public List<Band> bandsOf(Works w) {
            List<Band> out = new ArrayList<>();
            for (Band b : closing) if (b.works() == w) out.add(b);
            return out;
        }

        /** ...and of a good. */
        public List<Band> bandsOf(Good g) {
            List<Band> out = new ArrayList<>();
            for (Band b : closing) if (b.good() == g && g != null) out.add(b);
            return out;
        }

        /** The money in, goods and services: the Flow's inputsMoney(), thousands. */
        public double inputsMoney() {
            double t = 0;
            for (Feed f : feeds) t += f.money();
            return t;
        }

        /** The money out, goods and work: the Flow's revenueMoney(), thousands. */
        public double revenueMoney() {
            double t = 0;
            for (Product p : products) t += p.money();
            return t;
        }

        /** What the sector added: revenue less inputs, thousands. */
        public double addedMoney() {
            return revenueMoney() - inputsMoney();
        }

        /** A feed, or null for a good it neither used nor bought. */
        public Feed feed(Good g) {
            for (Feed f : feeds) if (f.good() == g && g != null) return f;
            return null;
        }

        /** A product, or null for a good it made and sold none of. */
        public Product product(Good g) {
            for (Product p : products) if (p.good() == g && g != null) return p;
            return null;
        }

        /**
         * The books' sales less the trade record's, by good, thousands: where they disagree by more than a cent. Named, not mended.
         * A good with no market has no record and is no gap; after a load there is no record, and so none.
         */
        public Map<Good, Double> booksGap() {
            double cent = cent();
            Map<Good, Double> out = new EnumMap<>(Good.class);
            if (!counted) return out;
            for (Product p : products) {
                if (p.good() == null || !p.good().traded()) continue;
                double gap = p.money() - recordSales.getOrDefault(p.good(), 0.0);
                if (Math.abs(gap) > cent) out.put(p.good(), gap);
            }
            for (Map.Entry<Good, Double> e : recordSales.entrySet()) {
                if (product(e.getKey()) == null && e.getValue() > cent) out.put(e.getKey(), -e.getValue());
            }
            return out;
        }

        /**
         * Every works and every good whose ins and outs differ by more than the tolerance (a cent for money, a unit for units),
         * each in words; empty for every picture drawn. It adds the lists up again and does not read how the bands were made.
         */
        public List<String> foot() {
            double cent = cent();
            List<String> out = new ArrayList<>();
            if (!drawn()) return out;
            if (form == Form.GOODS) {
                for (Works w : works) {
                    if (w.standing() <= 0) continue;
                    double in = worksIn(w), made = worksOut(w);
                    for (Band b : bandsOf(w)) {
                        if (b.kind() != Kind.RECIPE) continue;
                        if (b.in()) in += b.amount(); else made += b.amount();
                    }
                    if (Math.abs(in - made) > UNIT) {
                        out.add(String.format("%s: %,.2f t in and %,.2f t out", w.name(), in, made));
                    }
                }
                Set<Good> goods = new LinkedHashSet<>();
                for (Feed f : feeds) if (f.good() != null) goods.add(f.good());
                for (Product p : products) if (p.good() != null) goods.add(p.good());
                for (Works w : works) {
                    goods.addAll(w.uses().keySet());
                    goods.addAll(w.makes().keySet());
                }
                for (Good g : goods) {
                    double tonnes = g.tonnesPerUnit();
                    if (!(tonnes > 0)) continue;
                    double in = 0, made = 0;
                    Feed f = feed(g);
                    if (f != null) for (Part p : f.parts()) in += p.units();
                    Product pr = product(g);
                    if (pr != null) for (Part p : pr.takers()) made += p.units();
                    for (Works w : works) {
                        in += w.makes().getOrDefault(g, 0.0);
                        made += w.uses().getOrDefault(g, 0.0);
                    }
                    for (Band b : bandsOf(g)) {
                        if (b.in()) in += b.amount() / tonnes; else made += b.amount() / tonnes;
                    }
                    if (Math.abs(in - made) > UNIT) {
                        out.add(String.format("%s: %,.2f in and %,.2f out", g.label(), in, made));
                    }
                }
            } else {
                double fed = 0, took = 0, in = 0, made = 0, split = 0;
                for (Feed f : feeds) for (Part p : f.parts()) fed += f.moneyOf(p);
                for (Product pr : products) for (Part p : pr.takers()) took += pr.moneyOf(p);
                if (Math.abs(fed - inputsMoney()) > cent) out.add(String.format("its feeds: %,.5f in their parts and %,.5f in the books", fed, inputsMoney()));
                if (Math.abs(took - revenueMoney()) > cent) out.add(String.format("its takers: %,.5f in their parts and %,.5f in the books", took, revenueMoney()));
                for (Works w : works) {
                    double wi = worksIn(w), wo = worksOut(w);
                    in += wi;
                    made += wo;
                    for (Band b : bandsOf(w)) {
                        if (b.kind() != Kind.ADDED) continue;
                        if (b.in()) wi += b.amount(); else wo += b.amount();
                    }
                    if (Math.abs(wi - wo) > cent) out.add(String.format("%s: %,.5f in and %,.5f out", w.name(), wi, wo));
                }
                if (!works.isEmpty() && (Math.abs(in - inputsMoney()) > cent || Math.abs(made - revenueMoney()) > cent)) {
                    out.add(String.format("its works: %,.5f in and %,.5f out against %,.5f and %,.5f in the books", in, made,
                            inputsMoney(), revenueMoney()));
                }
                for (Added a : added) split += a.amount();
                if (!added.isEmpty() && Math.abs(split - addedMoney()) > cent) {
                    out.add(String.format("its added value: %,.5f in the statement's rows and %,.5f in the flow", split, addedMoney()));
                }
            }
            return out;
        }
    }

    /* =====================================================================
       THE MONTH
       ===================================================================== */

    /** The month of `sector` in `game` (pure); null for a sector this view does not cover. */
    public static View of(Game game, Sector sector) {
        if (game == null || !covers(sector)) return null;
        Form form = formOf(sector);
        double moneyUnit = game.getDenomination().getUnit();
        double cent = CENT / moneyUnit;
        boolean goods = form == Form.GOODS;
        SectorFlow.Flow flow = SectorFlow.of(game, sector);
        SectorFlow.Plant plant = flow.plant();
        boolean counted = flow.counted();
        double[] cascade = plant.cascade();
        double run = plant.none() ? 0 : cascade[cascade.length - 1];
        double rate = plant.none() ? 0 : sector.getOperatingRate();
        String key = sector.key();
        Markets markets = game.getMarkets();

        /* ----- the works ----- */
        String binds = null;
        int lowest = plant.lowest();
        if (lowest >= 0 && plant.ratios()[lowest] < 1 - BINDS) binds = SectorFlow.THROTTLES[lowest];
        BuildingManager b = game.getBuildingManager();
        long[] building = b.getUnderConstructionById();
        List<BuildingsTemplate> templates = b.getTemplatesBySector(key);
        List<Works> works = new ArrayList<>();
        // The landlords' homes are weighed on one housing forecast a draw (KT3, BuildCard.homes()), built at the first kind weighed.
        HousingMarket.Forecast homes = null;
        boolean forecast = false;
        for (BuildingsTemplate t : templates) {
            long n = b.getQuantity(t.getId());
            long coming = t.getId() < building.length ? building[t.getId()] : 0;
            // ...only a kind that stands or is being built: the picture draws no other, and a draw weighs only what it shows (KT2; REV-UX25).
            if (n <= 0 && coming <= 0) continue;
            if (!forecast) {
                homes = BuildCard.homes(game, sector);
                forecast = true;
            }
            Map<Good, Double> uses = new EnumMap<>(Good.class), makes = new EnumMap<>(Good.class);
            for (Map.Entry<Good, Double> e : t.goodsUsed().entrySet()) uses.put(e.getKey(), e.getValue() * n * run);
            for (Map.Entry<Good, Double> e : t.goodsMade().entrySet()) makes.put(e.getKey(), e.getValue() * n * run);
            works.add(new Works(t, n, coming, run, Collections.unmodifiableMap(uses), Collections.unmodifiableMap(makes),
                    BuildCard.investors(game, t, homes), binds));
        }
        // ...a sector with flows and no template at all (Business Services) is one block.
        if (works.isEmpty() && !goods && templates.isEmpty() && (!flow.inputs().isEmpty() || !flow.outputs().isEmpty())) {
            works.add(new Works(null, plant.standing(), plant.onSite(), run, Map.of(), Map.of(), null, binds));
        }

        /* ----- what the recipes use and make, at the run, by good ----- */
        Map<Good, Double> recipeUse = new EnumMap<>(Good.class), recipeMake = new EnumMap<>(Good.class);
        for (Works w : works) {
            for (Map.Entry<Good, Double> e : w.uses().entrySet()) recipeUse.merge(e.getKey(), e.getValue(), Double::sum);
            for (Map.Entry<Good, Double> e : w.makes().entrySet()) recipeMake.merge(e.getKey(), e.getValue(), Double::sum);
        }

        List<Band> closing = new ArrayList<>();
        List<Feed> feeds = new ArrayList<>();
        List<Product> products = new ArrayList<>();
        boolean rows = counted || !goods;

        /* ----- the feeds ----- */
        if (rows) {
            Set<Good> fed = new LinkedHashSet<>();
            for (SectorFlow.In in : flow.inputs()) {
                if (in.service()) {
                    feeds.add(serviceFeed(in));
                    continue;
                }
                fed.add(in.good());
                feeds.add(goodFeed(sector, markets, in.good(), in, counted, goods, recipeUse.getOrDefault(in.good(), 0.0), closing, cent));
            }
            if (goods) {
                for (Good g : recipeUse.keySet()) {
                    if (fed.contains(g) || !(recipeUse.get(g) > 0)) continue;
                    feeds.add(goodFeed(sector, markets, g, null, counted, true, recipeUse.get(g), closing, cent));
                }
            }
        }

        /* ----- the products ----- */
        Set<Good> basket = null;
        if (rows) {
            Set<Good> made = new LinkedHashSet<>();
            for (SectorFlow.Out o : flow.outputs()) {
                if (o.work()) {
                    products.add(workProduct(game, sector, o, cent));
                    continue;
                }
                made.add(o.good());
                if (basket == null) basket = basketGoods(game);
                products.add(goodProduct(sector, markets, o.good(), o, counted, goods, recipeMake.getOrDefault(o.good(), 0.0),
                        basket, closing, cent));
            }
            if (goods) {
                for (Good g : recipeMake.keySet()) {
                    if (made.contains(g) || !(recipeMake.get(g) > 0)) continue;
                    if (basket == null) basket = basketGoods(game);
                    products.add(goodProduct(sector, markets, g, null, counted, true, recipeMake.get(g), basket, closing, cent));
                }
            }
        }

        /* ----- the works' own bands ----- */
        if (goods && rows) {
            for (Works w : works) {
                if (w.standing() <= 0) continue;
                double in = 0, out = 0;
                for (Map.Entry<Good, Double> e : w.uses().entrySet()) in += e.getKey().tonnesPerUnit() * e.getValue();
                for (Map.Entry<Good, Double> e : w.makes().entrySet()) out += e.getKey().tonnesPerUnit() * e.getValue();
                double d = out - in;
                if (Math.abs(d) > Math.min(REST * Math.max(in, out), .5 * UNIT)) {
                    String label = d > 0 ? w.template() != null && w.template().site() != null ? "From the ground" : "Gained in the recipe"
                            : "Lost in the recipe";
                    closing.add(new Band(label, Math.abs(d), Kind.RECIPE, d > 0, null, w));
                }
            }
        } else if (rows) {
            double[] share = shares(works, products);
            double revenue = 0, inputs = 0;
            for (Product p : products) revenue += p.money();
            for (Feed f : feeds) inputs += f.money();
            if (revenue != 0 || inputs != 0) {
                for (int i = 0; i < works.size(); i++) {
                    double a = share[i] * (revenue - inputs);
                    if (share[i] > 0) closing.add(new Band("Added value", Math.abs(a), Kind.ADDED, a >= 0, null, works.get(i)));
                }
            }
        }

        /* ----- the tank, the power, the added value's rows, the record ----- */
        List<Held> held = new ArrayList<>();
        for (SectorFlow.Out o : flow.outputs()) {
            if (o.work() || !(o.stock() > 0)) continue;
            held.add(new Held(o.good(), o.stock(), Double.isFinite(o.price()) ? o.stock() * o.price() : 0));
        }
        IndustryView.Power power = new IndustryView.Power(sector.getPowerMade(), sector.getPowerDrawn(), sector.getGridDraw(),
                sector.getPowerSurplus(), sector.getPowerSoldValue());
        // The trade record's money is in thousands, as the books keep it: Trade says "money is in thousands, as everywhere", and SalesFoot sums value() (units times price) against the statements' splits with no scale between them.  So a part's price is thousands a unit.
        Map<Good, Double> recordSales = new EnumMap<>(Good.class);
        if (markets != null) {
            for (GoodsMarket m : markets.all()) {
                for (Trade t : m.getTrades()) if (key.equals(t.seller())) recordSales.merge(t.good(), t.value(), Double::sum);
            }
        }
        return new View(sector, form, goods ? "t" : "$", counted, rate, plant.standing(), plant.onSite(),
                Collections.unmodifiableList(feeds), Collections.unmodifiableList(works), Collections.unmodifiableList(products),
                Collections.unmodifiableList(closing), power, new Tank(Collections.unmodifiableList(held)),
                goods ? List.of() : Collections.unmodifiableList(addedRows(game, sector)), Collections.unmodifiableMap(recordSales), moneyUnit);
    }

    /** Every covered sector, in Sectors.KEYS' order (pure). */
    public static List<View> all(Game game) {
        List<View> out = new ArrayList<>();
        if (game == null || game.getSectors() == null) return out;
        for (String key : Sectors.KEYS) {
            View v = of(game, game.getSectors().byKey(key));
            if (v != null) out.add(v);
        }
        return out;
    }

    /* ----- a feed ----- */

    /** A service taken in: one part, whose units are its money; Freight's own bill (Haulage, Rail freight, Port handling) comes from Freight. */
    private static Feed serviceFeed(SectorFlow.In in) {
        String seller = in.name().equals(Haulage.BILLED_AS) || in.name().equals(FreightView.RAIL_BILLED_AS)
                || in.name().equals(PortDivision.BILLED_AS) ? Sectors.FREIGHT : null;
        List<Part> parts = in.money() != 0 ? List.of(new Part(Origin.HOME, seller, in.money())) : List.of();
        return new Feed(null, in.name(), 0, parts, in.money(), in.moneyAbroad());
    }

    /**
     * A good taken in. Its parts: its own works' (CAPTIVE), each seller in the city off the trade record, what the books bought
     * at home past the record (a null party), the world's, and in goods the recipe's draw on the store; where the month bought more
     * than the recipe and the fleet took, the rest is a STORE band "Into the store", and the lorries' diesel and the vans and trucks
     * bought for the fleet are FLEET bands. After a load in the money form its parts are the books' money, with no seller.
     */
    private static Feed goodFeed(Sector sector, Markets markets, Good g, SectorFlow.In in, boolean counted, boolean goods, double recipe,
                                 List<Band> closing, double cent) {
        Sector.Input row = sector.inputRow(g);
        Sector.Output own = sector.captive(g) ? sector.outputRow(g) : null;
        double captive = own == null ? 0 : n(own.captive);
        double home = in == null ? 0 : n(in.fromCity()), landed = in == null ? 0 : n(in.imported());
        double homeMoney = in == null ? 0 : in.moneyHome(), abroad = in == null ? 0 : in.moneyAbroad();
        List<Part> parts = new ArrayList<>();
        // The city's units the parts carry: fromCity, or the record where it holds more (Markets, SELLER SIDE ONLY; REV-UX25).
        double city = home;
        if (captive > 0) parts.add(new Part(Origin.CAPTIVE, null, captive));
        if (counted) {
            List<Part> sellers = IndustryView.parties(markets, g, sector.key(), false);
            double named = 0;
            for (Part p : sellers) named += p.units();
            city = Math.max(home, named);
            parts.addAll(sellers);
            if (home - named > REST * Math.max(1, home)) parts.add(new Part(Origin.HOME, null, home - named));
            else if (sellers.isEmpty() && homeMoney > cent) parts.add(new Part(Origin.HOME, null, 0));
            if (landed > 0 || abroad > cent) parts.add(new Part(Origin.WORLD, null, landed));
        } else {
            if (homeMoney > cent) parts.add(new Part(Origin.HOME, null, homeMoney));
            if (abroad > cent) parts.add(new Part(Origin.WORLD, null, abroad));
        }
        if (goods && counted) {
            double bought = captive + city + landed;
            double fleet = 0;
            if (g == Good.DIESEL) fleet = Math.min(sector.getFleetDieselLitres(), city + landed);
            else if (g == Good.VANS || g == Good.TRUCKS) fleet = city + landed;
            if (fleet > 0) {
                String label = g == Good.DIESEL ? "Lorries' diesel" : "Fleet: " + g.label();
                closing.add(new Band(label, tonnes(g, fleet), Kind.FLEET, false, g, null));
            }
            double took = recipe + fleet, scale = Math.max(took, bought);
            double gap = took - bought;
            if (gap > Math.min(REST * scale, .5 * UNIT)) parts.add(new Part(Origin.STORE, null, gap));
            else if (-gap > Math.min(REST * scale, .5 * UNIT)) closing.add(new Band("Into the store", tonnes(g, -gap), Kind.STORE, false, g, null));
        }
        return new Feed(g, g.label(), row == null ? 0 : n(row.needed), Collections.unmodifiableList(parts),
                in == null ? 0 : in.money(), abroad);
    }

    /* ----- a product ----- */

    /**
     * Work billed, sold abroad or power sold: one row with no good, each its own taker. Upkeep and repairs and building work have none
     * recorded; the households took the emergency services; the grid is the city's; the work sold abroad went to the world; and Freight's
     * bills are each shipper's own input row of the same name, what no shipper holds being no one's.
     */
    private static Product workProduct(Game game, Sector sector, SectorFlow.Out o, double cent) {
        List<Part> takers = new ArrayList<>();
        double money = o.money();
        String name = o.name();
        if (o.moneyAbroad() > 0 && o.moneyHome() == 0) {
            takers.add(new Part(Origin.WORLD, null, money));
        } else if (name.equals(Sector.HOUSEHOLD_SERVICES)) {
            takers.add(new Part(Origin.HOME, Trade.HOUSEHOLDS, money));
        } else if (name.equals(SectorFlow.POWER_SOLD)) {
            takers.add(new Part(Origin.HOME, Trade.CITY, money));
        } else if (sector instanceof ham.citybuildersim.sectors.Freight && billedAs(name) != null) {
            String line = billedAs(name);
            double named = 0;
            for (Sector s : game.getSectors().all()) {
                if (s == sector || s.otherInputParts() == null) continue;
                Double bill = s.otherInputParts().get(line);
                if (bill != null && bill > 0) {
                    takers.add(new Part(Origin.HOME, s.key(), bill));
                    named += bill;
                }
            }
            if (money - named > cent) takers.add(new Part(Origin.HOME, null, money - named));
        } else {
            takers.add(new Part(Origin.HOME, null, money));
        }
        return new Product(null, name, money, 0, 0, Collections.unmodifiableList(takers), money, o.moneyAbroad());
    }

    /** The input line a bill of Freight's is raised under on a shipper's rows (Haulage.BILLED_AS, FreightView.RAIL_BILLED_AS, PortDivision.BILLED_AS), by the name Freight.nameOtherRevenue() gives it; null for any other row. */
    private static String billedAs(String revenueName) {
        if (revenueName.equals(Haulage.BILLED_AS + " billed")) return Haulage.BILLED_AS;
        if (revenueName.equals(FreightView.RAIL_BILLED_AS + " billed")) return FreightView.RAIL_BILLED_AS;
        if (revenueName.equals(PortDivision.REVENUE_NAME)) return PortDivision.BILLED_AS;
        return null;
    }

    /**
     * A good made or sold. Its takers: its own works' (CAPTIVE), each buyer in the city off the trade record, what the books sold at
     * home past the record (a null party; the households' where the good has no market and the household basket buys it - the model's
     * own predicate, Consumption.items() by Good.byName(), the basket CityBasket.perHead() strikes), and the world's. What was taken
     * past what was made came out of last month's store; what was made past it went into it.
     */
    private static Product goodProduct(Sector sector, Markets markets, Good g, SectorFlow.Out o, boolean counted, boolean goods, double recipe,
                                       Set<Good> basket, List<Band> closing, double cent) {
        Sector.Output row = sector.outputRow(g);
        double captive = row == null || !sector.captive(g) ? 0 : n(row.captive);
        double made = row == null ? 0 : n(row.produced) + n(row.exportBound) + captive;
        double sold = o == null ? 0 : n(o.soldHome()), shipped = o == null ? 0 : n(o.exported());
        double homeMoney = o == null ? 0 : o.moneyHome(), abroad = o == null ? 0 : o.moneyAbroad();
        List<Part> takers = new ArrayList<>();
        if (captive > 0) takers.add(new Part(Origin.CAPTIVE, null, captive));
        if (counted) {
            List<Part> buyers = IndustryView.parties(markets, g, sector.key(), true);
            double named = 0;
            for (Part p : buyers) named += p.units();
            takers.addAll(buyers);
            String rest = !g.traded() && basket.contains(g) ? Trade.HOUSEHOLDS : null;
            if (sold - named > REST * Math.max(1, sold)) takers.add(new Part(Origin.HOME, rest, sold - named));
            else if (buyers.isEmpty() && homeMoney > cent) takers.add(new Part(Origin.HOME, rest, 0));
            if (shipped > 0 || abroad > cent) takers.add(new Part(Origin.WORLD, null, shipped));
        } else {
            if (homeMoney > cent) takers.add(new Part(Origin.HOME, null, homeMoney));
            if (abroad > cent) takers.add(new Part(Origin.WORLD, null, abroad));
        }
        double fromStore = 0, intoStore = 0;
        if (counted) {
            double took = 0;
            for (Part p : takers) took += p.units();
            fromStore = Math.max(0, took - made);
            intoStore = Math.max(0, made - took);
            if (goods) {
                double scale = Math.max(took, made), least = Math.min(REST * scale, .5 * UNIT);
                if (intoStore > least) closing.add(new Band("Into the store", tonnes(g, intoStore), Kind.STORE, false, g, null));
                if (fromStore > least) closing.add(new Band("From the store", tonnes(g, fromStore), Kind.STORE, true, g, null));
                double gap = recipe - made;
                if (gap > least) closing.add(new Band("Idle", tonnes(g, gap), Kind.IDLE, false, g, null));
                else if (-gap > least) closing.add(new Band("Made past the recipe", tonnes(g, -gap), Kind.IDLE, true, g, null));
            }
        }
        return new Product(g, g.label(), made, fromStore, intoStore, Collections.unmodifiableList(takers),
                o == null ? 0 : o.money(), abroad);
    }

    /* ----- the shares, the parts' money, the added value ----- */

    /** A part's money: the home parts share what was bought or sold at home by their units (the only one, all of it), the world's part takes what crossed the border, the rest none. */
    private static double partMoney(List<Part> parts, Part p, double money, double abroad) {
        if (p.origin() == Origin.WORLD) return abroad;
        if (p.origin() != Origin.HOME) return 0;
        double home = money - abroad, units = 0;
        int n = 0;
        for (Part q : parts) {
            if (q.origin() != Origin.HOME) continue;
            units += q.units();
            n++;
        }
        return units > 0 ? home * p.units() / units : n == 1 ? home : 0;
    }

    /**
     * Each kind's share of the sector's money: each good's money shared among the kinds that make it by their makes at the run, so a
     * kind gets what it made of what sold; by standing where nothing it makes was sold; they sum to 1 (every kind equal if none
     * stands). It reads no taker's units: after a load those are the books' money (no month has run), and a share by them would
     * weigh a kind by its units and not their value (SectorPictureCheck section 7).
     */
    private static double[] shares(List<Works> works, List<Product> products) {
        double[] s = new double[works.size()];
        if (s.length == 0) return s;
        Map<Good, Double> made = new EnumMap<>(Good.class);
        for (Works w : works) for (Map.Entry<Good, Double> e : w.makes().entrySet()) made.merge(e.getKey(), e.getValue(), Double::sum);
        double total = 0;
        for (int i = 0; i < s.length; i++) {
            for (Map.Entry<Good, Double> e : works.get(i).makes().entrySet()) {
                double all = made.getOrDefault(e.getKey(), 0.0);
                if (!(all > 0)) continue;
                for (Product p : products) if (p.good() == e.getKey()) s[i] += p.money() * e.getValue() / all;
            }
            total += s[i];
        }
        if (!(total > 0)) {
            long standing = 0;
            for (Works w : works) standing += w.standing();
            for (int i = 0; i < s.length; i++) s[i] = standing > 0 ? (double) works.get(i).standing() / standing : 1.0 / s.length;
            return s;
        }
        for (int i = 0; i < s.length; i++) s[i] /= total;
        return s;
    }

    /**
     * The added value's rows, as the income statement has them (SectorStatements.income(), the rows by id): the sales tax, every line
     * strictly between the inputs and the profit, each negated so that a cost is positive, and the profit as it stands. They sum to
     * revenue less inputs (the statement's identity: it holds to a ten-thousandth of a cent on every sector probed); the sales tax
     * stands above the inputs line, which is why it is named and not found by its place. Empty with no month struck.
     */
    private static List<Added> addedRows(Game game, Sector sector) {
        List<Added> out = new ArrayList<>();
        SectorBooks books = game.getSectorBooks();
        if (books == null) return out;
        SectorBooks.SectorMonth now = books.get(sector), then = books.previous(sector);
        if (now == null || now.isEmpty()) return out;
        SectorStatements.Table income = SectorStatements.income(sector.statementFormat(), now, then, books.debt(sector.key()));
        List<SectorStatements.Row> rows = income.rows();
        int inputs = -1, profit = -1;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).id().equals(SectorStatements.INPUTS)) inputs = i;
            if (rows.get(i).id().equals(SectorStatements.PROFIT)) profit = i;
        }
        if (inputs < 0 || profit <= inputs) return out;
        SectorStatements.Row tax = income.row(SectorStatements.SALES_TAX);
        if (tax != null && Double.isFinite(tax.now()) && tax.now() != 0) out.add(new Added(tax.id(), tax.label(), -tax.now()));
        for (int i = inputs + 1; i < profit; i++) {
            SectorStatements.Row r = rows.get(i);
            if (r.kind() == SectorStatements.Kind.LINE && Double.isFinite(r.now()) && r.now() != 0) out.add(new Added(r.id(), r.label(), -r.now()));
        }
        SectorStatements.Row result = rows.get(profit);
        if (Double.isFinite(result.now())) out.add(new Added(result.id(), result.label(), result.now()));
        return out;
    }

    /** The goods the household basket buys: consumption.json's items, each by Good.byName() as CityBasket.perHead() reads them. */
    private static Set<Good> basketGoods(Game game) {
        Set<Good> out = EnumSet.noneOf(Good.class);
        Consumption c = game.getConsumption();
        if (c == null) return out;
        for (Consumption.Item item : c.items()) {
            Good g = Good.byName(item.key());
            if (g != null) out.add(g);
        }
        return out;
    }

    /** A good in tonnes, through Good.tonnesPerUnit() (a band's measure in goods). */
    private static double tonnes(Good g, double units) {
        return units * g.tonnesPerUnit();
    }

    /** A figure, or nothing where it is not counted. */
    private static double n(double v) {
        return Double.isFinite(v) ? v : 0;
    }

    /* =====================================================================
       THE WORDS
       ===================================================================== */

    /** A good's own unit as a short word for a figure's label: "t", "kg", "L", "m³", "oz", and the others' nouns, plural but for one: "cars", "meals", "wagon set". */
    public static String unitOf(Good g, double units) {
        boolean one = Math.round(units) == 1;
        return switch (g.unit()) {
            case "tonne" -> "t";
            case "kg" -> "kg";
            case "litre" -> "L";
            case "cubic metre" -> "m³";
            case "troy ounce" -> "oz";
            default -> one ? g.unit() : g.unit() + "s";
        };
    }

    /** A good's quantity in its own unit, whole, with the unit: "148 cars", "2,406 t". */
    public static String unitsWords(Good g, double units) {
        if (!Double.isFinite(units)) return "—";
        return String.format("%,.0f %s", units, unitOf(g, units));
    }

    /* ================================================================
       THE CHAIN'S STRUCTURE (UX26; additive to UX25's individual views)
       ================================================================ */

    /** The works and ending tank a combined picture reads, also before a month has run. */
    public record Structure(List<Works> works, Tank tank) { }

    /**
     * Every sector's structure, through its own View. RefineryView's runOf supplies a fraction for each
     * template; its grouped conversion units remain unchanged. The ending stock is the sector's public
     * stock getter, valued at its public stock price, just as the individual View's tank is.
     */
    public static Structure structure(Game game, Sector sector) {
        View own = of(game, sector);
        if (own != null) return new Structure(own.works(), own.tank());
        List<Works> works = new ArrayList<>();
        if (IndustryView.covers(sector)) {
            IndustryView.View v = IndustryView.of(game, sector);
            for (IndustryView.Unit u : v.units()) {
                works.add(new Works(u.template(), u.standing(), u.onSite(), u.run(), Map.of(), Map.of(), null,
                        u.gate() == null ? null : u.gate().toString()));
            }
        } else {
            RefineryView.View v = RefineryView.of(game);
            for (BuildingsTemplate t : game.getBuildingManager().getTemplatesBySector(sector.key())) {
                BuildingsStacks stack = game.getBuildingManager().getStack(t);
                long standing = game.getBuildingManager().getQuantity(t.getId());
                long site = stack == null ? 0 : stack.getUnderConstruction();
                String binds = null;
                for (RefineryView.Unit u : v.units()) if (u.kind() == t.refineryUnit() && u.gate() != null && u.gate().failed() != null)
                    binds = u.gate().failed().toString();
                works.add(new Works(t, standing, site, RefineryView.runOf(v, t), Map.of(), Map.of(), null, binds));
            }
        }
        List<Held> held = new ArrayList<>();
        for (Good good : sector.goodsMade()) {
            double units = sector.getStock(good);
            if (units > 0) held.add(new Held(good, units, units * sector.stockPrice(good)));
        }
        return new Structure(List.copyOf(works), new Tank(List.copyOf(held)));
    }
}
