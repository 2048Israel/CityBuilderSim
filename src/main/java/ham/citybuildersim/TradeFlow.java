package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What the city trades across its edge, by good and by partner, as a Sankey (UX22, docs/queue/UX22.md 14; mockup 19):
 * from the nations it bought from, through the goods it bought, the city and the goods it sold, to the nations it sold
 * to - every ribbon a cell of PartnerTrade's year, so the drawer (ui.SankeyPane) adds nothing.
 *
 * <p>WHY. What we trade showed the goods as bars and the partners as a list a tab away, so "who sold us the steel we
 * sell on" took two pages and arithmetic. A cell is (good, nation, value out, value in): read left to right it is the
 * whole year's trade in one picture.
 *
 * <p>THE SHAPE. Column 0, the nations bought from, each at its yearImportValue; column 1, the six largest goods bought
 * by the year's value, named, and the rest one node; column 2, the city; column 3, the four largest goods sold, and
 * the rest one node; column 4, the nations sold to, each at its yearExportValue. A ribbon from a nation to a named good
 * (or from a named good to a nation) is that one cell; a ribbon to or from the rest is the nation's cells of the goods
 * it holds, summed. The city foots with one closing band: sold past bought in from column 1, or bought past sold out to
 * column 3. Services have no good, so no partner, and are not here (PartnerTrade.noPartnerImports(), the snapshot's).
 *
 * <p>THE MONTH. byPartnerMonth() draws the same shape off PartnerTrade.monthCells(), the month's cells kept since UX22.
 * The partners' month is held to its own sums, not to ForeignAccounts': the two do not foot yet (the brief's figures:
 * $106.8B sold by nation against $103.6B of exports at month 2,406), and the screen draws the two apart.
 *
 * <p>Pure: reads the snapshot handed in and changes nothing.
 */
public final class TradeFlow {

    private TradeFlow() { }

    /** How many goods bought are named; the rest are one node. */
    public static final int NAMED_BOUGHT = 6;

    /** How many goods sold are named; the rest are one node. */
    public static final int NAMED_SOLD = 4;

    /** The city's node. */
    public static final String CITY = "city";

    /** The rest of the goods bought, and of the goods sold, one node a side. */
    public static final String REST_IN = "in:rest", REST_OUT = "out:rest";

    /** The closing bands' nodes: sold past what it bought (in, column 1), bought past what it sold (out, column 3). */
    public static final String SOLD_PAST = "soldPast", BOUGHT_PAST = "boughtPast";

    /** The door a tap on a nation opens: the partners' page. */
    public static final String PARTNERS_DOOR = "partners";

    /** The heads over its five columns. */
    public static final List<String> HEADS = List.of("BOUGHT FROM", "WHAT WE BOUGHT", "THE CITY", "WHAT WE SOLD", "SOLD TO");

    /** A nation's node on the bought side, keyed by its number. */
    public static String from(int nation) { return "from:" + nation; }

    /** ...and on the sold side. */
    public static String to(int nation)   { return "to:" + nation; }

    /** A good's node bought (its key after the ':' the Good's name, for its icon). */
    public static String in(Good g)       { return "in:" + g.name(); }

    /** ...and sold. */
    public static String out(Good g)      { return "out:" + g.name(); }

    /** This year's trade by partner, off the snapshot's year cells. */
    public static Sankey byPartner(PartnerTrade.Snapshot s) { return byPartner(s, 1); }

    public static Sankey byPartner(PartnerTrade.Snapshot s, double moneyUnit) {
        return s == null ? Sankey.money(moneyUnit).build() : build(s, s.yearCells(), "this year", moneyUnit);
    }

    /** ...and the month's, off its month cells (PartnerTrade.monthCells()). */
    public static Sankey byPartnerMonth(PartnerTrade.Snapshot s) { return byPartnerMonth(s, 1); }

    public static Sankey byPartnerMonth(PartnerTrade.Snapshot s, double moneyUnit) {
        return s == null ? Sankey.money(moneyUnit).build() : build(s, s.monthCells(), "this month", moneyUnit);
    }

    /** The goods named on one side, the largest first by the cells' value: the first `named` with any trade. */
    public static List<Good> named(List<PartnerTrade.Cell> cells, boolean sold) {
        Map<Good, Double> by = totals(cells, sold);
        List<Good> goods = new ArrayList<>(by.keySet());
        goods.sort(Comparator.comparingDouble((Good g) -> -by.get(g)).thenComparing(Enum::ordinal));
        int n = sold ? NAMED_SOLD : NAMED_BOUGHT;
        // ...the rest is one node only when it holds two goods or more: one good alone is named.
        if (goods.size() == n + 1) n++;
        return List.copyOf(goods.subList(0, Math.min(n, goods.size())));
    }

    private static Map<Good, Double> totals(List<PartnerTrade.Cell> cells, boolean sold) {
        Map<Good, Double> by = new EnumMap<>(Good.class);
        if (cells == null) return by;
        for (PartnerTrade.Cell c : cells) {
            double v = sold ? c.valueOut() : c.valueIn();
            if (v > 0) by.merge(c.good(), v, Double::sum);
        }
        return by;
    }

    private static Sankey build(PartnerTrade.Snapshot s, List<PartnerTrade.Cell> cells, String when, double moneyUnit) {
        Sankey.Builder b = Sankey.money(moneyUnit).style(Sankey.Style.WIDE.withHeads(HEADS));
        if (cells == null || cells.isEmpty()) return b.build();
        List<Good> boughtNamed = named(cells, false), soldNamed = named(cells, true);
        Set<Good> inNamed = new LinkedHashSet<>(boughtNamed), outNamed = new LinkedHashSet<>(soldNamed);
        int restIn = totals(cells, false).size() - boughtNamed.size(), restOut = totals(cells, true).size() - soldNamed.size();

        b.node(CITY, "The city", 2, "TEXT_LABEL", Sankey.Icon.CITY, null, false, "what it bought and sold abroad " + when);
        for (Good g : boughtNamed) b.node(in(g), g.label(), 1, "BUSINESS_DARK", Sankey.Icon.GOOD, null, false, null);
        for (Good g : soldNamed) b.node(out(g), g.label(), 3, "BUSINESS", Sankey.Icon.GOOD, null, false, null);
        if (restIn > 0) b.node(REST_IN, restIn + " more goods", 1, "BUSINESS_LIGHT", Sankey.Icon.NONE, null, false, null);
        if (restOut > 0) b.node(REST_OUT, restOut + " more goods", 3, "BUSINESS_LIGHT", Sankey.Icon.NONE, null, false, null);

        // Each nation's ribbons, cell by cell; the rest's summed by nation.
        int nations = s.nations();
        double[][] restBy = new double[2][nations + 1];
        for (PartnerTrade.Cell c : cells) {
            int n = c.nation();
            if (n < 1 || n > nations) continue;
            if (c.valueIn() > 0) {
                nation(b, s, n, false);
                if (inNamed.contains(c.good())) b.flow(from(n), in(c.good()), c.valueIn());
                else restBy[0][n] += c.valueIn();
            }
            if (c.valueOut() > 0) {
                nation(b, s, n, true);
                if (outNamed.contains(c.good())) b.flow(out(c.good()), to(n), c.valueOut());
                else restBy[1][n] += c.valueOut();
            }
        }
        for (int n = 1; n <= nations; n++) {
            if (restBy[0][n] > 0) b.flow(from(n), REST_IN, restBy[0][n]);
            if (restBy[1][n] > 0) b.flow(REST_OUT, to(n), restBy[1][n]);
        }
        // The goods into the city and out of it: what their ribbons brought and took.
        for (Good g : boughtNamed) b.flow(in(g), CITY, b.in(in(g)));
        if (restIn > 0) b.flow(REST_IN, CITY, b.in(REST_IN));
        for (Good g : soldNamed) b.flow(CITY, out(g), b.out(out(g)));
        if (restOut > 0) b.flow(CITY, REST_OUT, b.out(REST_OUT));
        // ...and the city foots with one closing band.
        b.close(CITY,
                new Sankey.Node(SOLD_PAST, "Sold past what it bought", 1, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "earned abroad " + when),
                new Sankey.Node(BOUGHT_PAST, "Bought past what it sold", 3, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "paid abroad " + when));
        return b.build();
    }

    /** A nation's node, once, on its side. */
    private static void nation(Sankey.Builder b, PartnerTrade.Snapshot s, int n, boolean sold) {
        String name = s.nameOf(n);
        b.node(sold ? to(n) : from(n), name == null ? "Nation " + n : name, sold ? 4 : 0, sold ? "MONEY" : "MONEY_DARK",
                Sankey.Icon.GLOBE, PARTNERS_DOOR, false, null);
    }
}
