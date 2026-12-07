package ham.citybuildersim;

import ham.citybuildersim.ui.ChainPaneCheck;
import ham.citybuildersim.ui.FollowBench;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.*;

/**
 * The whole chain's picture held to the sale record and every sector's own View (UX26).
 * WHY. A plausible diagram can omit a trade, inflate a hairline or carry books' money as a sale record.
 * The towns are played, including the full 2,400-month city; an explicitly built chain causes the positive path's trades.
 */
public final class ChainPictureCheck {
    static int fails;
    static final List<ChainView.Chain> loadedPictures = new ArrayList<>();
    static final PrintStream out = System.out, quiet = new PrintStream(OutputStream.nullOutputStream());
    public static void check(String label, boolean ok, Object detail) {
        out.println(label + " " + (ok ? "OK" : "FAIL") + (detail == null ? "" : " (" + detail + ")"));
        if (!ok) fails++;
    }
    static boolean cent(double a, double b) { return Math.abs(a - b) <= Sankey.Unit.MONEY.tolerance; }
    static void silently(Runnable action) { PrintStream before = System.out; System.setOut(quiet); try { action.run(); } finally { System.setOut(before); } }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        try {
            Game young;
            System.setOut(quiet);
            try { resetProbe(); young = LongPlaytest.probeTodayCity(GameFiles.scratch("chain-picture-young"), null); LongPlaytest.probePlay(young, young.getMonth() + 3); }
            finally { System.setOut(out); }
            refineryFixture(young);
            if (Boolean.getBoolean("chain.picture.structureOnly")) {
                out.println(fails == 0 ? "ChainPictureCheck: all OK" : "ChainPictureCheck: " + fails + " FAILED");
                System.exit(fails == 0 ? 0 : 1);
            }
            run("young town", young);
            Game big;
            System.setOut(quiet);
            try { resetProbe(); big = LongPlaytest.probeCity(GameFiles.scratch("chain-picture-big"), null); LongPlaytest.probePlay(big, 2400); big.toggleNextMonth(); }
            finally { System.setOut(out); }
            run("big city", big);
            Game steel = steelCity();
            run("active steel and cars", steel);
            String fx = FollowBench.startJavaFx();
            check("6–7. JavaFX starts", fx == null, fx);
            if (fx == null) { ChainPaneCheck.run(young); ChainPaneCheck.run(big); ChainPaneCheck.run(steel); ChainPaneCheck.stocksWithoutWorks(big); for (ChainView.Chain c : loadedPictures) ChainPaneCheck.afterLoad(c); }
            returns();
        } catch (Throwable error) { error.printStackTrace(out); fails++; }
        out.println(fails == 0 ? "ChainPictureCheck: all OK" : "ChainPictureCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** Each city must start the fixture player's advisor cadence at the same place as its standalone PagePictures run. */
    static void resetProbe() throws ReflectiveOperationException {
        java.lang.reflect.Field stop = LongPlaytest.class.getDeclaredField("probeStop");
        stop.setAccessible(true);
        stop.setInt(null, 0);
    }

    /** CarCheck's staffed town, then an explicit shop and works: imported steel feeds fabrication, its spare and the cars ship. */
    static Game steelCity() {
        Game g = new Game(GameFiles.scratch("chain-picture-steel"));
        silently(() -> {
            Founding defaults = Founding.defaults();
            g.newGame(Founding.custom(defaults.getCityName(), Founding.WEALTHY_CASH, defaults.getReserveUsd(), defaults.getMeanInflation()));
            g.getLandManager().setOwnedSqFt(400_000_000L);
            g.getBusinessInvestment().holdSector(Sectors.MANUFACTURING);
            g.getBusinessInvestment().holdSector(Sectors.AUTOMOTIVE);
            BuildingManager b = g.getBuildingManager();
            String[] town = {"House", "Convenience Store", "Small Grocery Store", "Paved Road", "Coal Power Plant", "Water Treatment Plant", "Construction Depot"};
            long[] counts = {900, 20, 6, 60, 1, 1, 4};
            for (int i = 0; i < town.length; i++)
                check("positive chain fixture builds " + town[i], g.buildStack(b.getTemplateByName(town[i]), counts[i], true) == Game.BuildResult.SUCCESS, null);
            for (int i = 0; i < 24; i++) g.toggleNextMonth();
            for (String name : List.of("Fabrication Shop", "Vehicle Works"))
                check("positive chain fixture stands " + name, g.buildStack(b.getTemplateByName(name), 1, true) == Game.BuildResult.SUCCESS, null);
            for (int i = 0; i < 4; i++) g.toggleNextMonth();
        });
        Sector.Output cars = g.getSectors().automotive().outputRow(Good.CARS);
        check("positive chain fixture's works actually make cars", cars != null && cars.produced + cars.exportBound > 0, null);
        return g;
    }

    /** The unchanged long fixture lost its last Vehicle Works at m1869 through the 24-loss lender-bleed rule. */
    static void absentAutomotive(Game g, ChainView.Chain c) {
        Sector auto = g.getSectors().automotive();
        boolean noWorks = g.getBuildingManager().getTemplates().stream().filter(t -> Sectors.AUTOMOTIVE.equals(t.getSector()))
                .allMatch(t -> g.getBuildingManager().getQuantity(t.getId()) == 0);
        boolean noTrades = true;
        for (GoodsMarket market : g.getMarkets().all()) for (Trade t : market.getTrades())
            noTrades &= !Sectors.AUTOMOTIVE.equals(t.seller()) && !Sectors.AUTOMOTIVE.equals(t.buyer());
        check("5. the played m2406 city's retired Automotive has no works, stock or trade edges",
                g.getMonth() == 2406 && noWorks && g.getBuildingManager().getUnderConstructionBySector(Sectors.AUTOMOTIVE) == 0
                && auto.getCapacity(Good.CARS) == 0 && auto.getStock(Good.CARS) == 0 && noTrades
                && c.edges().stream().noneMatch(e -> Sectors.AUTOMOTIVE.equals(e.from()) || Sectors.AUTOMOTIVE.equals(e.to())), null);
    }

    record Pair(String from, String to, Good good) { }
    static String party(String raw, boolean seller) {
        if (Trade.WORLD.equals(raw)) return seller ? ChainView.BOUGHT : ChainView.SOLD;
        if (Trade.CITY.equals(raw)) return seller ? "city-supply" : Trade.CITY;
        if (Trade.HOUSEHOLDS.equals(raw)) return raw;
        if (Arrays.asList(Sectors.KEYS).contains(raw)) return raw;
        return seller ? ChainView.SOURCE : ChainView.UNKNOWN;
    }

    static void run(String name, Game game) {
        out.println("--- " + name + ", month " + game.getMonth() + " ---");
        long start = System.nanoTime();
        ChainView.Chain c = ChainView.picture(game);
        out.printf(Locale.ROOT, "picture model: %.3f ms; %d edges%n", (System.nanoTime() - start) / 1e6, c.edges().size());
        Map<Pair, double[]> expected = new LinkedHashMap<>();
        double imported = 0, exported = 0;
        int fills = 0;
        for (GoodsMarket market : game.getMarkets().all()) for (Trade trade : market.getTrades()) {
            double[] sum = expected.computeIfAbsent(new Pair(party(trade.seller(), true), party(trade.buyer(), false), trade.good()), key -> new double[2]);
            sum[0] += trade.units(); sum[1] += trade.value(); fills++;
            if (trade.isImport()) imported += trade.value();
            if (trade.isExport()) exported += trade.value();
        }
        Map<Pair, List<ChainView.Edge>> actual = new LinkedHashMap<>();
        for (ChainView.Edge edge : c.edges()) if (edge.kind() == ChainView.Kind.HOME || edge.kind() == ChainView.Kind.IMPORT || edge.kind() == ChainView.Kind.EXPORT)
            actual.computeIfAbsent(new Pair(edge.from(), edge.to(), edge.good()), key -> new ArrayList<>()).add(edge);
        boolean exact = expected.keySet().equals(actual.keySet());
        for (Map.Entry<Pair, double[]> e : expected.entrySet()) {
            List<ChainView.Edge> found = actual.getOrDefault(e.getKey(), List.of());
            exact &= found.size() == 1 && Math.abs(found.get(0).units() - e.getValue()[0]) <= 1 && cent(found.get(0).value(), e.getValue()[1]);
        }
        check("1. every fill belongs to exactly one edge, with its own units and price", exact && fills > 0, fills + " fills / " + expected.size() + " edges");
        named(game, c);
        Sankey sankey = ChainView.sankey(c);
        check("2. every sector closes and no link is refused", sankey.foot().isEmpty() && sankey.refused().isEmpty(), sankey.foot() + " " + sankey.refused());
        check("2. one link for every positive edge", sankey.links().size() == c.edges().stream().filter(e -> e.value() > 0).count(), sankey.links().size());
        double bought = c.edges().stream().filter(e -> ChainView.sectorNode(e.to()) && e.kind() != ChainView.Kind.ADDED).mapToDouble(ChainView.Edge::value).sum();
        check("3. imported, exported, balance and businesses' purchases foot to the record", cent(imported, c.figures().imported()) && cent(exported, c.figures().exported())
                && cent(exported - imported, c.figures().balance()) && cent(bought, c.figures().bought()), imported + " / " + exported);
        check("3. abroad bars are the goods sale record's sums", cent(imported, sankey.out(ChainView.BOUGHT)) && cent(exported, sankey.in(ChainView.SOLD)), sankey.in(ChainView.SOLD));
        String measure = c.figures().measure();
        check("3. the two measures are named with their public getters", measure.contains("the sale record's measure") && measure.contains("Not the balance of payments")
                && measure.contains(Formats.INSTANCE.sum(game.getForeignAccounts().getExports())) && measure.contains(Formats.INSTANCE.sum(game.getForeignAccounts().tradeImports())), measure.replace('\n', ' '));
        Set<String> keys = new HashSet<>(); boolean stages = true, structures = true;
        for (ChainView.Node node : c.nodes()) if (ChainView.sectorNode(node.key())) {
            keys.add(node.door()); Sector sector = game.getSectors().byKey(node.door());
            stages &= node.stage() == ChainView.stage(game, sector);
            SectorView.Structure structure = SectorView.structure(game, sector);
            structures &= node.tank().equals(structure.tank()) && node.works().size() == structure.works().stream().filter(SectorView.Works::built).count();
            int at = 0;
            for (SectorView.Works w : structure.works()) if (w.built()) {
                ChainView.Block block = node.works().get(at++);
                structures &= block.standing() == w.standing() && Double.compare(block.run(), w.run()) == 0 && block.binds() == (w.binds() != null);
            }
        }
        check("4. every sector stands exactly once on By stage's stage", stages && keys.size() == Sectors.KEYS.length, keys.size());
        check("4. every works' count, run, gate and tank is its own View's", structures, null);
        check("4. abroad stands before the ground; exports among final buyers", sankey.node(ChainView.BOUGHT).column() == 0 && sankey.node(ChainView.SOLD).column() == 5, null);
        for (ChainView.Node node : c.nodes()) {
            List<ChainView.Edge> own = c.edges().stream().filter(e -> e.from().equals(node.key()) || e.to().equals(node.key())).toList();
            check("5. through " + node.label() + " lights exactly its edges", own.equals(ChainView.through(c, node.key())), own.size());
        }
        check("5. Only abroad lights exactly import and export edges", ChainView.abroad(c).equals(c.edges().stream().filter(e -> e.kind() == ChainView.Kind.IMPORT || e.kind() == ChainView.Kind.EXPORT).toList()), null);
        if (name.equals("big city")) absentAutomotive(game, c);
        if (name.equals("active steel and cars")) {
            List<ChainView.Edge> path = ChainView.path(c, Good.STEEL);
            for (Pair pair : List.of(new Pair(ChainView.BOUGHT, Sectors.MANUFACTURING, Good.STEEL),
                    new Pair(Sectors.MANUFACTURING, Sectors.AUTOMOTIVE, Good.FABRICATED_STEEL),
                    new Pair(Sectors.MANUFACTURING, ChainView.SOLD, Good.FABRICATED_STEEL),
                    new Pair(Sectors.AUTOMOTIVE, Trade.HOUSEHOLDS, Good.CARS),
                    new Pair(Sectors.AUTOMOTIVE, ChainView.SOLD, Good.CARS))) {
                boolean present = c.edges().stream().anyMatch(e -> e.from().equals(pair.from()) && e.to().equals(pair.to()) && e.good() == pair.good());
                boolean lit = path.stream().anyMatch(e -> e.from().equals(pair.from()) && e.to().equals(pair.to()) && e.good() == pair.good());
                check("5. steel's path lights this real fixture edge: " + pair, present && lit, null);
            }
        }
        widths(c, sankey);
        refinery(game);
        silently(() -> game.saveGame(10));
        Game loaded = new Game(game.getGameFiles()); silently(() -> loaded.loadGameSave(10));
        ChainView.Chain empty = ChainView.picture(loaded);
        loadedPictures.add(empty);
        check("8. a real scratch reload keeps structure but no record or ribbons", !loaded.hasMonthRun() && !empty.recorded() && empty.edges().isEmpty() && ChainView.sankey(empty).links().isEmpty()
                && empty.nodes().stream().filter(n -> ChainView.sectorNode(n.key())).count() == Sectors.KEYS.length, loaded.getLoadFailure());
        silently(loaded::toggleNextMonth);
        check("8. one month after reload draws the record", ChainView.picture(loaded).recorded(), null);
    }

    static void named(Game g, ChainView.Chain c) {
        boolean exact = true; int named = 0;
        for (Sector s : g.getSectors().all()) for (SectorFlow.Out row : SectorFlow.of(g, s).outputs()) if (row.work()) {
            double value = c.edges().stream().filter(e -> e.good() == null && (e.from().equals(s.key()) || e.to().equals(s.key()))
                    && (e.name().equals(row.name()) || e.name().equals(row.name() + " (refund)")))
                    .mapToDouble(e -> e.from().equals(s.key()) ? e.value() : -e.value()).sum();
            exact &= cent(row.money(), value); named++;
        }
        check("1. every named output is its SectorFlow row's money", exact, named + " rows");
        boolean inputs = true; int bills = 0;
        for (Sector s : g.getSectors().all()) for (SectorFlow.In row : SectorFlow.of(g, s).inputs()) if (row.service()) {
            String name = row.name().equals(ham.citybuildersim.sectors.PortDivision.BILLED_AS) ? ham.citybuildersim.sectors.PortDivision.REVENUE_NAME
                    : row.name().equals(ham.citybuildersim.sectors.Haulage.BILLED_AS) || row.name().equals(FreightView.RAIL_BILLED_AS) ? row.name() + " billed"
                    : row.name() + " — no seller recorded";
            double value = c.edges().stream().filter(e -> e.good() == null && (e.name().equals(name) || e.name().equals(name + " (refund)")))
                    .mapToDouble(e -> e.to().equals(s.key()) ? e.value() : e.from().equals(s.key()) ? -e.value() : 0).sum();
            inputs &= cent(value, row.money()); bills++;
        }
        check("1. every named input is its buyer's bill, including unrecorded sellers", inputs, bills + " bills");
    }

    static void widths(ChainView.Chain c, Sankey s) {
        int last = Integer.MAX_VALUE;
        for (double zoom : new double[] {1, 2, 4}) {
            Sankey.Layout layout = s.layout(1300 * zoom, 650 * zoom);
            boolean widths = layout.ribbons().size() == s.links().size();
            for (Sankey.Ribbon ribbon : layout.ribbons()) {
                double trueWidth = ribbon.link().amount() * layout.scale();
                widths &= Math.abs(ribbon.thickness() - Math.max(Sankey.MIN_PX, trueWidth)) < 1e-6;
                if (!ribbon.hairline()) widths &= cent(ribbon.thickness() / layout.scale(), ribbon.link().amount());
            }
            check("2,6. dollar widths, MIN_PX and falling hairline count at " + zoom, widths && layout.hairline().count() <= last, layout.hairline());
            check("6. foot uses this zoom's layout", ChainView.foot(layout, c).contains(layout.hairline().count() + " of the") && ChainView.foot(layout, c).contains(Formats.INSTANCE.sum(layout.hairline().sum())), null);
            last = layout.hairline().count();
        }
    }

    static void refinery(Game g) {
        RefineryView.View v = RefineryView.of(g); boolean exact = true; int conversion = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplatesBySector(Sectors.REFINING)) {
            if (ham.citybuildersim.sectors.Refining.isCrudeUnit(t)) exact &= Double.compare(RefineryView.runOf(v, t), v.rate()) == 0;
            else if (ham.citybuildersim.sectors.Refining.isConversionUnit(t)) for (RefineryView.Unit u : v.units()) if (u.kind() == t.refineryUnit()) {
                conversion++; exact &= Double.compare(RefineryView.runOf(v, t), v.rate() * u.share()) == 0;
            }
        }
        check("4. refinery template run fractions are the View's rate and feed share", exact, conversion + " conversion templates");
    }

    /** A partial run is supplied explicitly: returning a raw rate or litres must fail even on a city with idle units. */
    static void refineryFixture(Game g) {
        int checked = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplatesBySector(Sectors.REFINING)) {
            if (!ham.citybuildersim.sectors.Refining.isConversionUnit(t)) continue;
            RefineryView.Unit unit = new RefineryView.Unit(t.refineryUnit(), 1, 0, 100, 30, .3, 0, 0, null);
            RefineryView.View v = new RefineryView.View(true, true, 1, .625, null, new double[0], List.of(), List.of(unit), List.of(), List.of(), List.of(), 0, 1, null);
            check("4. partial refinery fixture: template run is 18.75%, not litres or the crude rate", RefineryView.runOf(v, t) == .1875, t.getName());
            checked++;
        }
        check("4. partial refinery fixture contains conversion templates", checked > 0, checked);
    }

    static void returns() {
        Sankey.Builder ordinary = Sankey.builder(Sankey.Unit.MONEY).node(new Sankey.Node("a", "a", 1, "BUSINESS", Sankey.Icon.NONE, null, false))
                .node(new Sankey.Node("b", "b", 0, "BUSINESS", Sankey.Icon.NONE, null, false));
        check("2. default builder still refuses a backward link", ordinary.flow("a", "b", 1).build().refused().size() == 1, null);
        check("2. returns are opt-in and retain the full value", ordinary.returns().flow("a", "b", 3).build().links().stream().anyMatch(l -> l.amount() == 3), null);
    }
}
