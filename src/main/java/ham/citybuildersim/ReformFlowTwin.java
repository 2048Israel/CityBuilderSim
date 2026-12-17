package ham.citybuildersim;

import java.util.List;

import static ham.citybuildersim.DenominationCheck.assertTrue;
import static ham.citybuildersim.DenominationCheck.force;
import static ham.citybuildersim.DenominationCheck.quietly;
import static ham.citybuildersim.DenominationCheck.relative;

/** The needs and the money diagrams use the same amounts after repeated reforms. */
final class ReformFlowTwin {

    private ReformFlowTwin() { }

    private static final double CENT = Sankey.Unit.MONEY.tolerance;
    private static final double BAND = 1e-9;

    static void check() {
        DenominationCheck.out.println("\n--- needs and money diagrams after currency reform ---");
        Game plain = city("denom-flows-plain");
        Game reformed = city("denom-flows-reformed");
        for (double unit : new double[] { 1e3, 1e9, Denomination.MAX_UNIT }) {
            while (reformed.getDenomination().getUnit() < unit) {
                boolean done = force(reformed, 1_000);
                assertTrue("flow city reforms by 1,000", done);
                if (!done) return;
            }
            String label = "flow unit " + unit + " ";
            assertTrue(label + "reached", reformed.getDenomination().getUnit() == unit);
            needs(label, plain, reformed, unit);
            sector(label, plain, reformed, unit);
            statements(label, unit);
            sankeys(label, plain.getDenomination(), reformed.getDenomination());
        }
    }

    private static Game city(String name) {
        Game game = new Game(GameFiles.scratch(name));
        quietly(game::newGame);
        game.setCashForTest(2);
        EconomyManager economy = game.getEconomyManager();
        economy.getTaxPolicy().setPensionReplacement(.5);
        economy.setSeniors(.15 / economy.getTaxPolicy().pensionPerSenior());
        economy.getNationalAccounts().updateGovernment(.25, 0, 0, 0, 0, 0, 0, .4, 0, 0,
                0, economy.getPensionsPaid());

        // A month of buying materials and selling construction, with the books present and the quantities unread after loading.
        Sector works = game.getSectors().construction();
        works.statement().bought.put(Good.MATERIALS, split(4 * CENT, 2.5 * CENT));
        works.statement().sold.put(Good.BUILDING_WORK, split(7 * CENT, 3 * CENT));
        return game;
    }

    private static Sector.Split split(double home, double abroad) {
        Sector.Split split = new Sector.Split();
        split.atHome = home;
        split.abroad = abroad;
        return split;
    }

    private static void needs(String label, Game plain, Game reformed, double unit) {
        List<CityNeeds.Need> before = CityNeeds.measure(plain, CityNeeds.PLAIN);
        List<CityNeeds.Need> after = CityNeeds.measure(reformed, CityNeeds.PLAIN);
        CityNeeds.Need treasury = need(before, CityNeeds.Kind.TREASURY);
        CityNeeds.Need reformTreasury = need(after, CityNeeds.Kind.TREASURY);
        assertTrue(label + "treasury is above the floor in both cities",
                treasury.level() == 0 && reformTreasury.level() == 0 && CityNeeds.taxRaised(plain) < treasury.value());
        money(label + "treasury amount", treasury.value(), reformTreasury.value(), unit);

        warning(label + "budget", need(before, CityNeeds.Kind.BUDGET), need(after, CityNeeds.Kind.BUDGET), 2, unit);
        warning(label + "pension", need(before, CityNeeds.Kind.PENSIONS), need(after, CityNeeds.Kind.PENSIONS), 1, unit);
    }

    private static CityNeeds.Need need(List<CityNeeds.Need> needs, CityNeeds.Kind kind) {
        return needs.stream().filter(n -> n.kind() == kind).findFirst().orElseThrow();
    }

    private static void warning(String label, CityNeeds.Need plain, CityNeeds.Need reformed, int level, double unit) {
        assertTrue(label + " has the same warning", plain.level() == level && reformed.level() == level);
        relative(label + " pressure", reformed.value(), plain.value(), BAND);
        assertTrue(label + " amount is nonzero", Math.abs(plain.a()) > 0 && Math.abs(reformed.a()) > 0);
        money(label + " amount", plain.a(), reformed.a(), unit);
    }

    private static void sector(String label, Game plain, Game reformed, double unit) {
        SectorView.View before = SectorView.of(plain, plain.getSectors().construction());
        SectorView.View after = SectorView.of(reformed, reformed.getSectors().construction());
        assertTrue(label + "construction has a money picture with uncounted quantities",
                before.form() == SectorView.Form.MONEY && after.form() == SectorView.Form.MONEY
                        && before.drawn() && after.drawn() && !before.counted() && !after.counted());
        SectorView.Feed feed = before.feed(Good.MATERIALS), reformFeed = after.feed(Good.MATERIALS);
        SectorView.Product sale = before.product(Good.BUILDING_WORK), reformSale = after.product(Good.BUILDING_WORK);
        assertTrue(label + "both domestic and imported materials appear", feed.parts().size() == 2 && reformFeed.parts().size() == 2);
        assertTrue(label + "both domestic and exported building work appear", sale.takers().size() == 2 && reformSale.takers().size() == 2);
        money(label + "materials amount", feed.money(), reformFeed.money(), unit);
        money(label + "building work amount", sale.money(), reformSale.money(), unit);

        List<SectorPicture.Flow> flows = SectorPicture.flows(before), reformFlows = SectorPicture.flows(after);
        assertTrue(label + "all positive construction ribbons appear",
                !flows.isEmpty() && flows.size() == reformFlows.size());
        if (!flows.isEmpty() && flows.size() == reformFlows.size()) {
            for (int i = 0; i < flows.size(); i++) {
                SectorPicture.Flow a = flows.get(i), b = reformFlows.get(i);
                assertTrue(label + "ribbon " + i + " has the same endpoints",
                        a.from().equals(b.from()) && a.to().equals(b.to()) && a.good() == b.good());
                money(label + "ribbon " + i + " width in money", a.drawn(), b.drawn(), unit);
            }
        }
        var picture = SectorPicture.picture(plain, before, 1200, 720);
        var reformPicture = SectorPicture.picture(reformed, after, 1200, 720);
        assertTrue(label + "the layout draws the same ribbons",
                !picture.ribbons().isEmpty() && picture.ribbons().size() == reformPicture.ribbons().size());
        relative(label + "the same pixels per founding amount", reformPicture.scale() / unit, picture.scale(), BAND);

        Sankey books = sectorStatement(plain), reformBooks = sectorStatement(reformed);
        assertTrue(label + "the sector statement draws its profit",
                books.node(SectorStatements.BOOKS_PROFIT) != null && reformBooks.node(SectorStatements.BOOKS_PROFIT) != null);
        money(label + "the sector statement's profit", books.value(SectorStatements.BOOKS_PROFIT),
                reformBooks.value(SectorStatements.BOOKS_PROFIT), unit);

        Sankey chain = ChainView.sankey(ChainView.picture(reformed));
        relative(label + "the chain carries one founding cent", chain.tolerance() * unit, CENT, BAND);
    }

    private static Sankey sectorStatement(Game game) {
        Sector works = game.getSectors().construction();
        SectorBooks books = game.getSectorBooks();
        return SectorStatements.sankey(works.statementFormat(), books.get(works), books.previous(works),
                books.debt(works.key()), SectorFlow.of(game, works), game.getDenomination().getUnit());
    }

    private static void statements(String label, double unit) {
        double notice = SectorStatements.NOTICE;
        SectorStatements.Table before = residuals(notice, 1);
        SectorStatements.Table after = residuals(notice, unit);
        for (String id : List.of("cash", "equity")) {
            assertTrue(label + id + " shows its residual above a founding dollar",
                    before.row(id).shown() && after.row(id).shown());
            assertTrue(label + id + " hides its residual below a founding dollar",
                    !before.row(id + "dust").shown() && !after.row(id + "dust").shown());
            money(label + id + " residual amount", before.now(id), after.now(id), unit);
        }
    }

    private static SectorStatements.Table residuals(double notice, double unit) {
        SectorStatements.Builder b = new SectorStatements.Builder(false, unit);
        b.residual("cash", "Cash", 2 * notice / unit, 0);
        b.residual("cashdust", "Cash dust", .5 * notice / unit, 0);
        b.splitResidual("equity", "Equity", 2 * notice / unit, 0);
        b.splitResidual("equitydust", "Equity dust", .5 * notice / unit, 0);
        return b.table("Residuals");
    }

    private static void sankeys(String label, Denomination plain, Denomination reformed) {
        double unit = reformed.getUnit();
        Sankey open = example(reformed, 2).build();
        assertTrue(label + "a two-cent gap survives in foot", open.foot().size() == 1);
        assertTrue(label + "style and node changes retain the two-cent gap",
                open.withStyle(Sankey.Style.WIDE).withNodes(open.nodes()).foot().size() == 1);
        assertTrue(label + "half a cent is accepted", example(reformed, .5).build().foot().isEmpty());

        Sankey a = close(example(plain, 2)), b = close(example(reformed, 2));
        assertTrue(label + "the two-cent gap closes in both cities",
                a.node("deficit") != null && b.node("deficit") != null && a.foot().isEmpty() && b.foot().isEmpty());
        money(label + "the closing band's amount", a.value("deficit"), b.value("deficit"), unit);
        assertTrue(label + "no closing band for half a cent", close(example(reformed, .5)).node("deficit") == null);

        Sankey count = Sankey.builder(Sankey.Unit.UNITS).build();
        assertTrue(label + "count tolerance is still one unit", count.tolerance() == Sankey.Unit.UNITS.tolerance);

        a = government(plain);
        b = government(reformed);
        assertTrue(label + "the government's small deficit is drawn in both cities",
                GovernmentFlow.result(a) < 0 && GovernmentFlow.result(b) < 0 && a.foot().isEmpty() && b.foot().isEmpty());
        money(label + "government deficit amount", GovernmentFlow.result(a), GovernmentFlow.result(b), unit);
    }

    private static Sankey.Builder example(Denomination denomination, double gapInCents) {
        double cent = denomination.money(CENT);
        return Sankey.money(denomination.getUnit()).node(node("in", 0)).node(node("middle", 1)).node(node("out", 2))
                .flow("in", "middle", 10 * cent).flow("middle", "out", (10 + gapInCents) * cent);
    }

    private static Sankey.Node node(String key, int column) {
        return new Sankey.Node(key, key, column, "MONEY", Sankey.Icon.NONE, null, false);
    }

    private static Sankey close(Sankey.Builder b) {
        b.close("middle", node("deficit", 0), node("surplus", 2));
        return b.build();
    }

    private static Sankey government(Denomination denomination) {
        NationalAccounts na = new NationalAccounts();
        double cent = denomination.money(CENT);
        na.updateGovernment(8 * cent, 0, 0, 0, 0, 0, 0, 12 * cent, 0, 0);
        return GovernmentFlow.of(na, denomination.getUnit());
    }

    private static void money(String label, double plain, double reformed, double unit) {
        if (!Double.isFinite(plain) || !Double.isFinite(reformed)) {
            assertTrue(label + " is finite in both cities", false);
            return;
        }
        relative(label, reformed * unit, plain, BAND);
    }
}
