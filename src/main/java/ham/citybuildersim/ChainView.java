package ham.citybuildersim;

import ham.citybuildersim.sectors.ExtractionSector;
import ham.citybuildersim.sectors.ProcessingSector;
import ham.citybuildersim.sectors.Haulage;
import ham.citybuildersim.sectors.PortDivision;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * The Sectors chain as a pure model (UX21): every sector in its place in the chain from the ground to the shops, what it
 * bought and what it sold in the city and abroad, and the goods the town buys abroad that a sector here would make - read
 * from each sector's SectorFlow, changing nothing, keeping nothing and working out no figure the model already has.
 *
 * WHY. The economy page says what the businesses make in the city and the list says how each runs, but neither says where
 * the money leaves the town: how much of what the businesses buy is bought abroad, which goods those are, and whether a
 * sector here makes them and what stops it, was nowhere in one place (study ux19 b, mockups 6 and 18). What is a stage,
 * what is a break and which sector is its maker are decisions about the model's figures, so they live here where a
 * harness (ChainViewCheck) holds them and the screen only draws them. UX26 adds the whole picture from the month's
 * trade record and named work, with the structures of the individual Views. It imports nothing of the ui package.
 */
public final class ChainView {

    private ChainView() { }

    /** The Build categories whose sectors the chain draws as shops and services, by the names BuildCard.categoryOf() answers (Freight's is BuildAdvice.RAIL). */
    public static final Set<String> SERVICE_CATEGORIES = Set.of(BuildAdvice.SHOPS, BuildAdvice.LUXURY, BuildAdvice.RESTAURANTS,
            BuildAdvice.OFFICES, BuildAdvice.HOMES, BuildAdvice.RAIL);

    /** The chain's four stages, in the order it runs, each with the words a screen heads its line in. */
    public enum Stage {
        GROUND("from the ground"), WORKS("works"), MAKERS("makers"), SHOPS("shops and services"),
        ABROAD("abroad, as bought"), BUYERS("the final buyers");

        private final String label;

        Stage(String label) { this.label = label; }

        public String label() { return label; }

        /** The picture's column; the four business stages retain their original ordinals. */
        public int column() { return this == ABROAD ? 0 : this == BUYERS ? 5 : ordinal() + 1; }
    }

    /** By stage's four business stages; the picture's two ends are not businesses. */
    public static List<Stage> businessStages() { return List.of(Stage.GROUND, Stage.WORKS, Stage.MAKERS, Stage.SHOPS); }

    /**
     * The stage a sector stands in, the one rule: what lifts its good from the ground (an ExtractionSector, or a sector
     * whose Build category is Farms) is GROUND, then a ProcessingSector is WORKS, then a sector whose Build category is
     * one of SERVICE_CATEGORIES is SHOPS, and every other is MAKERS - in that order of test. The oil wells and the
     * refinery (0.7.62) came before the two bases (0.7.126) and extend Sector itself: the wells lift their crude from the
     * ground and the refinery works it, so each stands where its base would put it (UX21's call).
     */
    public static Stage stage(Game game, Sector s) {
        String category = BuildCard.categoryOf(game, s);
        if (s instanceof ExtractionSector || s instanceof ham.citybuildersim.sectors.Oil || BuildAdvice.FARMS.equals(category)) return Stage.GROUND;
        if (s instanceof ProcessingSector || s instanceof ham.citybuildersim.sectors.Refining) return Stage.WORKS;
        if (category != null && SERVICE_CATEGORIES.contains(category)) return Stage.SHOPS;
        return Stage.MAKERS;
    }

    /** Money in the city and money abroad, in thousands like every sum of the model's. */
    public record Side(double city, double abroad) {
        public double total() { return city + abroad; }
        /** What share of the whole went abroad; NaN with a total of 0. */
        public double abroadShare() { return total() == 0 ? Double.NaN : abroad / total(); }
        Side plus(Side o) { return new Side(city + o.city, abroad + o.abroad); }
    }

    /**
     * One sector's place in the chain.
     *
     * @param sector   the sector
     * @param stage    its stage
     * @param bought   everything that went in, goods and services alike: the sums of its flow's In rows' moneyHome and moneyAbroad
     * @param sold     everything that came out, goods and work alike: the sums of its flow's Out rows'
     * @param standing whether any building of its own stands (SectorFlow.Plant.standing() above 0)
     */
    public record Link(Sector sector, Stage stage, Side bought, Side sold, boolean standing) { }

    /**
     * A good the town buys abroad that a sector here makes: where the chain breaks.
     *
     * @param good     the good
     * @param name     what it is called
     * @param abroad   what every sector's In rows of it paid abroad this month
     * @param total    what they paid for it, at home and abroad
     * @param maker    the sector here that makes it: of those whose own templates put it out, the first in Sectors.KEYS order
     * @param gate     the first gate the maker's best building meets (SectorsView.bestOfMonth(): the weighing the list's folds hold); null where it meets none, or there is no building
     * @param gateWord ...that gate's head in the investors' words (SectorsView.reasonOf())
     * @param word     the maker's investors' word this month (BuildCard.sectorInvestors().word())
     */
    public record Break(Good good, String name, double abroad, double total, Sector maker, BuildCard.GateKind gate,
                        String gateWord, String word) {
        /**
         * What share of what the businesses paid for the good went abroad, 0 to 1; NaN with a total of 0. The screen says it
         * as a whole percent ("95% abroad"), and says "all abroad" where {@link #allAbroad()}.
         */
        public double abroadShare() { return total == 0 ? Double.NaN : abroad / total; }

        /** Whether the share rounds to 100% as a whole percent, the one case the screen says "all abroad" in: abroadShare() at ALL_ABROAD or over. */
        public boolean allAbroad() { return abroadShare() >= ALL_ABROAD; }
    }

    /** The share of a good bought abroad from which the chain says "all abroad" and not "100% abroad": the least that rounds to 100% as a whole percent. */
    public static final double ALL_ABROAD = .995;

    /**
     * The chain.
     *
     * @param links  one for each sector, in Build's market order (SectorsView.marketOrder())
     * @param bought the links' bought, summed
     * @param sold   the links' sold, summed
     * @param breaks the goods bought abroad that a sector here makes, the most paid abroad first
     */
    public record Chain(List<Link> links, Side bought, Side sold, List<Break> breaks,
                        int month, List<Node> nodes, List<Edge> edges, Figures figures, boolean recorded, List<Recipe> recipes, double moneyUnit) {
        public Chain(List<Link> links, Side bought, Side sold, List<Break> breaks) {
            this(links, bought, sold, breaks, 1);
        }
        public Chain(List<Link> links, Side bought, Side sold, List<Break> breaks, double moneyUnit) {
            this(links, bought, sold, breaks, 0, List.of(), List.of(), null, false, List.of(), moneyUnit);
        }
        public Chain(int month, List<Node> nodes, List<Edge> edges, Figures figures, boolean recorded, List<Recipe> recipes) {
            this(month, nodes, edges, figures, recorded, recipes, 1);
        }
        public Chain(int month, List<Node> nodes, List<Edge> edges, Figures figures, boolean recorded, List<Recipe> recipes, double moneyUnit) {
            this(List.of(), new Side(0, 0), new Side(0, 0), List.of(), month, List.copyOf(nodes), List.copyOf(edges), figures, recorded, List.copyOf(recipes), moneyUnit);
        }
        public Chain(int month, List<Node> nodes, List<Edge> edges, Figures figures, boolean recorded) {
            this(month, nodes, edges, figures, recorded, List.of());
        }
    }

    /** The chain as the sectors' flows stand now. */
    public static Chain of(Game game) {
        List<Link> links = new ArrayList<>();
        Side bought = new Side(0, 0), sold = new Side(0, 0);
        Map<Good, Side> paid = new LinkedHashMap<>();   // per good, over every sector: its city and abroad money in (a service has no good, so none)
        for (Sector s : SectorsView.marketOrder(game)) {
            SectorFlow.Flow f = SectorFlow.of(game, s);
            double inHome = 0, inAbroad = 0, outHome = 0, outAbroad = 0;
            for (SectorFlow.In i : f.inputs()) {
                inHome += i.moneyHome();
                inAbroad += i.moneyAbroad();
                if (!i.service()) paid.merge(i.good(), new Side(i.moneyHome(), i.moneyAbroad()), Side::plus);
            }
            for (SectorFlow.Out o : f.outputs()) {
                outHome += o.moneyHome();
                outAbroad += o.moneyAbroad();
            }
            Link link = new Link(s, stage(game, s), new Side(inHome, inAbroad), new Side(outHome, outAbroad), f.plant().standing() > 0);
            links.add(link);
            bought = bought.plus(link.bought());
            sold = sold.plus(link.sold());
        }
        return new Chain(links, bought, sold, breaks(game, paid), game.getDenomination().getUnit());
    }

    /** The goods paid for abroad that a sector here makes, with their makers' gates and words, the most abroad first (a tie in the order the goods were first paid for, in the market order). */
    private static List<Break> breaks(Game game, Map<Good, Side> paid) {
        Map<Good, Sector> makers = makers(game);
        Map<Sector, BuildCard.Investors> best = new LinkedHashMap<>();
        List<Break> breaks = new ArrayList<>();
        for (Map.Entry<Good, Side> e : paid.entrySet()) {
            if (!(e.getValue().abroad() > 0)) continue;
            Sector maker = makers.get(e.getKey());
            if (maker == null) continue;
            BuildCard.Investors building = best.computeIfAbsent(maker, m -> SectorsView.bestOfMonth(game, m));
            breaks.add(new Break(e.getKey(), e.getKey().label(), e.getValue().abroad(), e.getValue().total(), maker,
                    SectorsView.gateOf(building), SectorsView.reasonOf(building), BuildCard.sectorInvestors(game, maker).word()));
        }
        breaks.sort((a, b) -> Double.compare(b.abroad(), a.abroad()));
        return breaks;
    }

    /**
     * Each good a sector's own market buildings put out (the catalogue's templates, as SectorsView.bestBuilding() reads
     * them), and the sector that makes it. Where two sectors make one good it is the first in Sectors.KEYS order, the
     * order game.getSectors().all() keeps.
     */
    private static Map<Good, Sector> makers(Game game) {
        Map<Good, Sector> makers = new LinkedHashMap<>();
        for (Sector s : game.getSectors().all()) {
            for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
                if (game.getSectors().ownerOf(t) != s || BuildCard.citys(t)) continue;
                for (Map.Entry<Good, Double> e : t.goodsMade().entrySet()) {
                    if (e.getValue() > 0) makers.putIfAbsent(e.getKey(), s);
                }
            }
        }
        return makers;
    }

    /** The chain's links in a stage, in the order they come. */
    public static List<Link> inStage(Chain c, Stage st) {
        List<Link> out = new ArrayList<>();
        for (Link l : c.links()) if (l.stage() == st) out.add(l);
        return out;
    }

    /** The stage's sectors with nothing standing: the screen draws them as icons on the stage's line. */
    public static List<Sector> bare(Chain c, Stage st) {
        List<Sector> out = new ArrayList<>();
        for (Link l : c.links()) if (l.stage() == st && !l.standing()) out.add(l.sector());
        return out;
    }

    /**
     * Why the stage's bare sectors (bare()) stand bare: the reason of each, read as SectorsView.reasonOf(SectorsView.bestOfMonth())
     * says it for the list's folds, the most shared first and each once (reasons shared by as many in the order the sectors come in
     * the market order); a null reason is skipped. The stage's line says its count and the first one or two of these.
     */
    public static List<String> bareReasons(Game game, Chain c, Stage st) {
        List<String> reasons = new ArrayList<>();
        for (Sector s : bare(c, st)) reasons.add(SectorsView.reasonOf(SectorsView.bestOfMonth(game, s)));
        return mostShared(reasons);
    }

    /** Each reason once (a null one skipped), the one said most often first and a tie in the order its first came. */
    static List<String> mostShared(List<String> reasons) {
        Map<String, Integer> count = new LinkedHashMap<>();
        for (String r : reasons) if (r != null) count.merge(r, 1, Integer::sum);
        List<String> out = new ArrayList<>(count.keySet());
        out.sort((a, b) -> Integer.compare(count.get(b), count.get(a)));
        return out;
    }

    /* ================================================================
       THE WHOLE PICTURE (UX26)
       ================================================================ */

    public static final String BOUGHT = "bought-abroad", SOLD = "sold-abroad", BUILDING = "building-work",
            GRID = "grid", UNKNOWN = "buyer-not-recorded", SOURCE = "seller-not-recorded", ADDED = "value-added", KEPT = "bought-past-sales";

    public record Block(String building, long standing, double run, boolean binds) { }
    public record Node(String key, String label, Stage stage, String tone, Sankey.Icon icon, List<Block> works,
                       SectorView.Tank tank, String door, String note) {
        public Node(String key, String label, Stage stage, String tone, Sankey.Icon icon, List<Block> works,
                    SectorView.Tank tank, String door) { this(key, label, stage, tone, icon, works, tank, door, null); }
    }
    public enum Kind { HOME, IMPORT, EXPORT, NAMED, FREIGHT, UNRECORDED, ADDED }
    public record Edge(String from, String to, Good good, String name, double units, double value, Kind kind) {
        /** Each edge's own measure, even when a highlighted recipe changes from tonnes to cars. */
        public String words() {
            return name + "\n" + (good == null ? "" : SectorView.unitsWords(good, units) + " · ") + Formats.INSTANCE.sum(value);
        }
    }
    public record Export(Good good, String name, double value, double share) { }
    public record Figures(double imported, double bought, double exported, Export topExport, double balance, String measure,
                          List<Export> exports) {
        public double importShare() { return bought > 0 ? imported / bought : Double.NaN; }
        public String importedNote() { return Formats.INSTANCE.pct(importShare()) + " of all the businesses bought"; }
        public String exportedNote() { return topExport == null ? "No goods shipped" : Formats.INSTANCE.pct(topExport.share()) + " of it " + topExport.name().toLowerCase(); }
    }
    public record Recipe(Set<Good> inputs, Set<Good> outputs) { }

    private static String sectorKey(String key) { return key; }
    public static boolean sectorNode(String key) { return java.util.Arrays.asList(Sectors.KEYS).contains(key); }

    private static Node end(String key, String label, Stage stage, Sankey.Icon icon) {
        return new Node(key, label, stage, "BUSINESS", icon, List.of(), new SectorView.Tank(List.of()), null, null);
    }

    /** The month's record, never an estimate from the month's ending stock or a reconciliation of its books. */
    public static Chain picture(Game game) {
        List<Node> nodes = new ArrayList<>();
        nodes.add(end(BOUGHT, "Bought abroad", Stage.ABROAD, Sankey.Icon.GLOBE));
        nodes.add(end(SOURCE, "No seller recorded", Stage.ABROAD, Sankey.Icon.NONE));
        nodes.add(end("city-supply", "The city's reserve", Stage.ABROAD, Sankey.Icon.CITY));
        nodes.add(end(ADDED, "What the businesses added", Stage.ABROAD, Sankey.Icon.COIN));
        Map<String, SectorFlow.Flow> flows = new LinkedHashMap<>();
        List<Recipe> recipes = new ArrayList<>();
        for (String key : Sectors.KEYS) {
            Sector sector = game.getSectors().byKey(key);
            SectorView.View view = SectorView.of(game, sector);
            SectorView.Structure structure = view == null ? SectorView.structure(game, sector) : new SectorView.Structure(view.works(), view.tank());
            List<Block> blocks = new ArrayList<>();
            for (SectorView.Works w : structure.works()) if (w.built())
                blocks.add(new Block(w.template() == null ? sector.label() : w.name(), w.standing(), w.run(), w.binds() != null));
            String note = null;
            if (view != null && !view.booksGap().isEmpty()) {
                note = "The books and the sale record differ:";
                for (Good good : view.booksGap().keySet()) {
                    double books = view.product(good).money(), record = books - view.booksGap().get(good);
                    note += "\n" + good.label() + " — its books: " + Formats.INSTANCE.sum(books) + " of sales; the sale record: " + Formats.INSTANCE.sum(record);
                }
            }
            nodes.add(new Node(sectorKey(key), sector.label(), stage(game, sector), "BUSINESS", Sankey.Icon.SECTOR,
                    List.copyOf(blocks), structure.tank(), key, note));
            flows.put(key, SectorFlow.of(game, sector));
            for (BuildingsTemplate template : game.getBuildingManager().getTemplatesBySector(key))
                recipes.add(new Recipe(Set.copyOf(template.goodsUsed().keySet()), Set.copyOf(template.goodsMade().keySet())));
        }
        nodes.add(end(Trade.HOUSEHOLDS, "Households", Stage.BUYERS, Sankey.Icon.HOUSEHOLDS));
        nodes.add(end(Trade.CITY, "The city", Stage.BUYERS, Sankey.Icon.CITY));
        nodes.add(end(BUILDING, "Building work", Stage.BUYERS, Sankey.Icon.WORK));
        nodes.add(end(GRID, "The grid", Stage.BUYERS, Sankey.Icon.PLANT));
        nodes.add(end(SOLD, "Sold abroad", Stage.BUYERS, Sankey.Icon.GLOBE));
        nodes.add(end("work-sold-abroad", "Work sold abroad (books)", Stage.BUYERS, Sankey.Icon.WORK));
        nodes.add(end(UNKNOWN, "Buyer not recorded", Stage.BUYERS, Sankey.Icon.NONE));
        nodes.add(end(KEPT, "Bought past sales", Stage.BUYERS, Sankey.Icon.COIN));
        Map<String, Edge> trades = new LinkedHashMap<>();
        boolean recorded = false;
        for (GoodsMarket market : game.getMarkets().all()) for (Trade t : market.getTrades()) {
            recorded = true;
            String from = party(t.seller(), true), to = party(t.buyer(), false);
            Kind kind = t.isImport() ? Kind.IMPORT : t.isExport() ? Kind.EXPORT : Kind.HOME;
            String id = t.seller() + "\u0000" + t.buyer() + "\u0000" + t.good();
            Edge old = trades.get(id);
            trades.put(id, new Edge(from, to, t.good(), t.good().label(), t.units() + (old == null ? 0 : old.units()),
                    t.value() + (old == null ? 0 : old.value()), kind));
        }
        List<Edge> edges = new ArrayList<>(trades.values());
        if (recorded) {
            for (Map.Entry<String, SectorFlow.Flow> f : flows.entrySet()) named(game, f.getKey(), f.getValue(), flows, edges);
            refundEnds(nodes, edges);
            for (String key : Sectors.KEYS) {
                String node = sectorKey(key);
                double in = 0, out = 0;
                for (Edge e : edges) { if (e.to().equals(node)) in += e.value(); if (e.from().equals(node)) out += e.value(); }
                if (out > in) emit(edges, ADDED, node, null, "What it added", 0, out - in, Kind.ADDED);
                else if (in > out) emit(edges, node, KEPT, null, "Bought past sales", 0, in - out, Kind.ADDED);
            }
        }
        Figures figures = figures(game, edges);
        return new Chain(game.getMonth(), nodes, edges, figures, recorded, recipes, game.getDenomination().getUnit());
    }

    private static String party(String key, boolean seller) {
        if (Trade.WORLD.equals(key)) return seller ? BOUGHT : SOLD;
        if (Trade.CITY.equals(key)) return seller ? "city-supply" : Trade.CITY;
        if (Trade.HOUSEHOLDS.equals(key)) return key;
        for (String sector : Sectors.KEYS) if (sector.equals(key)) return sectorKey(key);
        return seller ? SOURCE : UNKNOWN;
    }

    private static void emit(List<Edge> edges, String from, String to, Good good, String name, double units, double value, Kind kind) {
        if (value > 0) edges.add(new Edge(from, to, good, name, units, value, kind));
        else if (value < 0) edges.add(new Edge(to, from, good, name + " (refund)", -units, -value, kind));
    }

    /** A final buyer's returned work is a source, just as abroad and the city reserve have two roles. */
    private static void refundEnds(List<Node> nodes, List<Edge> edges) {
        Map<String, Node> ends = new LinkedHashMap<>();
        for (Node node : nodes) ends.put(node.key(), node);
        for (int at = 0; at < edges.size(); at++) {
            Edge edge = edges.get(at);
            if (!edge.name().endsWith(" (refund)")) continue;
            String from = edge.from(), to = edge.to();
            if (!sectorNode(from)) {
                String key = "refund-source:" + from;
                if (!ends.containsKey(key)) {
                    Node node = end(key, ends.get(from).label() + " — returned work", Stage.ABROAD, Sankey.Icon.WORK);
                    ends.put(key, node); nodes.add(node);
                }
                from = key;
            }
            if (!sectorNode(to)) {
                String key = "refund-use:" + to;
                if (!ends.containsKey(key)) {
                    Node node = end(key, ends.get(to).label() + " — refund", Stage.BUYERS, Sankey.Icon.WORK);
                    ends.put(key, node); nodes.add(node);
                }
                to = key;
            }
            edges.set(at, new Edge(from, to, edge.good(), edge.name(), edge.units(), edge.value(), edge.kind()));
        }
    }

    /** Named work uses the same pairing as UX25: a named shipper's bill, otherwise the stated final buyer. */
    private static void named(Game game, String key, SectorFlow.Flow flow, Map<String, SectorFlow.Flow> flows, List<Edge> edges) {
        for (SectorFlow.Out row : flow.outputs()) {
            if (!row.work()) {
                // Seller-priced household services have no market fills. A traded good's books/record gap is left alone.
                if (!row.good().traded()) {
                    SectorView.View view = SectorView.of(game, flow.sector());
                    SectorView.Product product = view == null ? null : view.product(row.good());
                    if (product != null) for (IndustryView.Part p : product.takers())
                        emit(edges, sectorKey(key), p.origin() == IndustryView.Origin.WORLD ? SOLD : party(p.party(), false), row.good(),
                                row.name(), p.units(), product.moneyOf(p), Kind.UNRECORDED);
                }
                continue;
            }
            String name = row.name();
            String bill = name.equals(Haulage.BILLED_AS + " billed") ? Haulage.BILLED_AS
                    : name.equals(FreightView.RAIL_BILLED_AS + " billed") ? FreightView.RAIL_BILLED_AS
                    : name.equals(PortDivision.REVENUE_NAME) ? PortDivision.BILLED_AS : null;
            if (Sectors.FREIGHT.equals(key) && bill != null) {
                double paired = 0;
                for (Map.Entry<String, SectorFlow.Flow> buyer : flows.entrySet()) for (SectorFlow.In in : buyer.getValue().inputs())
                    if (in.service() && in.name().equals(bill)) {
                        emit(edges, sectorKey(key), sectorKey(buyer.getKey()), null, name, 0, in.money(), Kind.FREIGHT);
                        paired += in.money();
                    }
                double rest = row.money() - paired;
                // UX25's workProduct uses the same cent when identifying an unnamed buyer; a summation residue is not a buyer.
                if (Math.abs(rest) > game.getDenomination().money(SectorView.CENT)) emit(edges, sectorKey(key), UNKNOWN, null, name, 0, rest, Kind.UNRECORDED);
            } else {
                String to = row.moneyAbroad() != 0 && row.moneyHome() == 0 ? "work-sold-abroad"
                        : name.equals(Sector.HOUSEHOLD_SERVICES) ? Trade.HOUSEHOLDS
                        : name.equals(SectorFlow.POWER_SOLD) ? GRID
                        : Sectors.CONSTRUCTION.equals(key) && (name.equals("Building work recognised") || name.equals("Material escalation") || name.equals("Overtime on rushed sites")) ? BUILDING
                        : name.equals("Repairs billed") || name.toLowerCase().contains("upkeep") ? Trade.CITY : UNKNOWN;
                emit(edges, sectorKey(key), to, null, name, 0, row.money(), to.equals(UNKNOWN) ? Kind.UNRECORDED : Kind.NAMED);
            }
        }
        for (SectorFlow.In row : flow.inputs()) if (row.service() && !row.name().equals(Haulage.BILLED_AS)
                && !row.name().equals(FreightView.RAIL_BILLED_AS) && !row.name().equals(PortDivision.BILLED_AS))
            emit(edges, SOURCE, sectorKey(key), null, row.name() + " — no seller recorded", 0, row.money(), Kind.UNRECORDED);
    }

    private static Figures figures(Game game, List<Edge> edges) {
        double imported = 0, exported = 0, bought = 0;
        Map<Good, Double> goods = new LinkedHashMap<>();
        for (Edge e : edges) {
            if (e.kind() == Kind.IMPORT) imported += e.value();
            if (e.kind() == Kind.EXPORT) { exported += e.value(); goods.merge(e.good(), e.value(), Double::sum); }
            if (sectorNode(e.to()) && e.kind() != Kind.ADDED) bought += e.value();
        }
        final double total = exported;
        List<Export> top = goods.entrySet().stream().sorted(Map.Entry.<Good, Double>comparingByValue().reversed())
                .map(e -> new Export(e.getKey(), e.getKey().label(), e.getValue(), total > 0 ? e.getValue() / total : 0)).toList();
        String measure = "the sale record's measure: every sale to or from abroad this month, units times the price it traded at\nNot the balance of payments\n"
                + "ForeignAccounts exports: " + Formats.INSTANCE.sum(game.getForeignAccounts().getExports())
                + "; trade imports: " + Formats.INSTANCE.sum(game.getForeignAccounts().tradeImports())
                + ". TPF1 is the gap between the two measures.";
        return new Figures(imported, bought, exported, top.isEmpty() ? null : top.get(0), exported - imported, measure, top);
    }

    public static Sankey.Link link(Edge e) {
        Sankey.Kind kind = e.kind() == Kind.IMPORT || e.kind() == Kind.EXPORT ? Sankey.Kind.ABROAD : e.kind() == Kind.ADDED ? Sankey.Kind.CLOSING : Sankey.Kind.FLOW;
        return new Sankey.Link(e.from(), e.to(), e.value(), kind, e.kind() + ":" + e.good() + ":" + e.name(), e.words());
    }

    /** One node per place and one link per edge, including real returns to an earlier stage. */
    public static Sankey sankey(Chain c) {
        Sankey.Builder b = Sankey.money(c.moneyUnit()).returns().showEmpty();
        for (Node n : c.nodes()) {
            String note = n.note();
            if (n.key().equals(SOLD)) note = c.figures().exports().stream().limit(3).map(e -> e.name() + " " + Formats.INSTANCE.pct(e.share())).collect(java.util.stream.Collectors.joining("\n"));
            b.node(n.key(), n.label(), n.stage().column(), n.tone(), n.icon(), n.door(),
                    n.key().equals(ADDED) || n.key().equals(KEPT), note);
        }
        for (Edge e : c.edges()) b.link(link(e));
        return b.build();
    }

    /** Recipes are traversed upstream and downstream separately, so an upstream feed cannot light an unrelated branch. */
    public static List<Edge> path(Chain c, Good good) {
        Set<Good> up = new LinkedHashSet<>(Set.of(good)), down = new LinkedHashSet<>(Set.of(good));
        boolean moved;
        do {
            moved = false;
            for (Recipe r : c.recipes()) {
                if (!java.util.Collections.disjoint(r.outputs(), up)) moved |= up.addAll(r.inputs());
                if (!java.util.Collections.disjoint(r.inputs(), down)) moved |= down.addAll(r.outputs());
            }
        } while (moved);
        up.addAll(down);
        return c.edges().stream().filter(e -> e.good() != null && up.contains(e.good())).toList();
    }

    public static List<Edge> through(Chain c, String key) {
        return c.edges().stream().filter(e -> e.from().equals(key) || e.to().equals(key)).toList();
    }

    public static List<Edge> abroad(Chain c) {
        return c.edges().stream().filter(e -> e.kind() == Kind.IMPORT || e.kind() == Kind.EXPORT).toList();
    }

    /** The drawer's actual zoomed layout owns the hairline count, sum and scale. */
    public static String foot(Sankey.Layout layout, Chain c) {
        Sankey.Hairline hair = layout.hairline();
        double carried = c.edges().stream().mapToDouble(Edge::value).sum();
        return "Ribbons in dollars, one scale: 10 px = " + (layout.scale() > 0 ? Formats.INSTANCE.sum(10 / layout.scale()) : "—")
                + " · " + hair.count() + " of the " + c.edges().size() + " ribbons are under " + Sankey.MIN_PX + " px and drawn at " + Sankey.MIN_PX
                + " px: " + Formats.INSTANCE.sum(hair.sum()) + ", " + String.format(java.util.Locale.ROOT, "%.1f%%", carried > 0 ? 100 * hair.sum() / carried : 0)
                + " of what the picture carries. Zoom in and they open.";
    }
}
