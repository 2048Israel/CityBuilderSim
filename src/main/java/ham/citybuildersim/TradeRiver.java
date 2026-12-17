package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;

/**
 * Trade's river as a Sankey (UX24, docs/queue/UX24.md 3): the month across the city's edge in three
 * stages, what came in, THE MONTH, what went out, every band a figure ForeignAccounts keeps.
 *
 * <p>WHY. The river's bands were worked out in the screen (TradeScreen.river(), 0.6.x to 0.9.258) and
 * drawn by a painter of its own (bopRiver), and nothing held them to the figures they split. They are
 * the same bands here, built pure and drawn by the one drawer (ui.SankeyPane), and SankeyCheck holds
 * them: sold abroad is getExports(), bought abroad tradeImports(), the closing band |balance()|, and
 * THE MONTH foots.
 *
 * <p>THREE STAGES, not two (bopRiver's reason, kept): a two-column Sankey needs a mapping from each
 * source to each use, and there is none here - exports do not pay for imports in particular, they pay
 * for whatever the city bought. So every source merges into THE MONTH and the month splits into every
 * use. In: sold abroad, the income from abroad when the city received more than it paid (B2), capital
 * in, and the month's deficit as the closing band. Out: bought abroad, the income paid when it paid
 * more, capital out, and the month's surplus as the closing band. The treasury's purchases and sales
 * are the financing item below the line (the spec's D17): chips under the picture, not bands. Tones by
 * kind, never a verdict (B7); the goods named live from the month's books (B8).
 *
 * <p>Pure: reads the accounts handed in and changes nothing.
 */
public final class TradeRiver {

    private TradeRiver() { }

    /** THE MONTH's key: every band runs into it or out of it. */
    public static final String MONTH = "month";

    /** The door a tap on a band of goods opens: the goods' page (the screen's What we trade). */
    public static final String GOODS_DOOR = "goods";

    /** The bands' names, as the river has always called them. */
    public static final String SOLD = "Sold abroad", INCOME_IN = "Income from abroad, net", CAPITAL_IN = "Capital in",
            DEFICIT = "The month's deficit", BOUGHT = "Bought abroad", INCOME_OUT = "Paid abroad, net",
            CAPITAL_OUT = "Capital out", SURPLUS = "The month's surplus";

    /** The heads over its three columns. */
    public static final List<String> HEADS = List.of("CAME IN", "", "WENT OUT");

    /** The river's bands, built from the month's accounts and its goods (for the notes that name them). */
    public static Sankey of(ForeignAccounts fx, Sectors.TradeByGood goods) { return of(fx, goods, 1); }

    public static Sankey of(ForeignAccounts fx, Sectors.TradeByGood goods, double moneyUnit) {
        Sankey.Builder b = Sankey.money(moneyUnit).style(Sankey.Style.PANEL.withHeads(HEADS));
        b.node(MONTH, "The month", 1, "TEXT_LABEL", Sankey.Icon.CITY, null, false, "Every dollar that crossed the city's edge this month");

        b.node(SOLD, SOLD, 0, "BUSINESS", Sankey.Icon.GLOBE, GOODS_DOOR, false, mostly(goods, true));
        b.flow(SOLD, MONTH, fx.getExports());
        // The income from abroad, net: in when the city received more than it paid, out when it paid more (B2).
        double income = -fx.getForeignInterest();
        if (income > 0) {
            b.node(INCOME_IN, INCOME_IN, 0, "MONEY", Sankey.Icon.COIN, null, false, "interest and dividends");
            b.flow(INCOME_IN, MONTH, income);
        }
        b.node(CAPITAL_IN, CAPITAL_IN, 0, "MONEY_LIGHT", Sankey.Icon.BANK, null, false, "borrowed abroad, and money parked here");
        b.flow(CAPITAL_IN, MONTH, fx.getFinancialIn());

        b.node(BOUGHT, BOUGHT, 2, "BUSINESS_DARK", Sankey.Icon.GLOBE, GOODS_DOOR, false, mostly(goods, false));
        b.flow(MONTH, BOUGHT, fx.tradeImports());
        if (income < 0) {
            b.node(INCOME_OUT, INCOME_OUT, 2, "MONEY_DARK", Sankey.Icon.COIN, null, false, "interest and dividends");
            b.flow(MONTH, INCOME_OUT, -income);
        }
        b.node(CAPITAL_OUT, CAPITAL_OUT, 2, "MONEY_LIGHT", Sankey.Icon.BANK, null, false, "repaid abroad, and money going home");
        b.flow(MONTH, CAPITAL_OUT, fx.getFinancialOut());

        // The band that balances them is the month's surplus or deficit - ForeignAccounts.balance(), to the cent (SankeyCheck 3).
        b.close(MONTH,
                new Sankey.Node(DEFICIT, DEFICIT, 0, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "settled abroad"),
                new Sankey.Node(SURPLUS, SURPLUS, 2, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "held by those who earned it"));
        return b.build();
    }

    /** The bands of one side as drawn: the in side's (column 0) or the out side's (column 2), by name, in order. */
    public static List<String> side(Sankey s, boolean in) {
        List<String> out = new ArrayList<>();
        for (Sankey.Node n : s.column(in ? 0 : 2)) if (s.drawn(n.key())) out.add(n.label());
        return out;
    }

    /** The two goods that moved most one way, with their money ("steel $1.2M, coal $340K"), or "" with none (B8: the words were static and untrue). */
    public static String topGoods(Sectors.TradeByGood t, boolean sold) {
        List<Sectors.GoodTrade> goods = new ArrayList<>(t.goods().values());
        goods.sort((a, b) -> Double.compare(sold ? b.sold() : b.bought(), sold ? a.sold() : a.bought()));
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < goods.size() && i < 2; i++) {
            double v = sold ? goods.get(i).sold() : goods.get(i).bought();
            if (!(v > 0)) break;
            s.append(s.length() == 0 ? "" : ", ").append(goods.get(i).good().label().toLowerCase())
                    .append(' ').append(Formats.INSTANCE.sum(v));
        }
        return s.toString();
    }

    /** A band's note: "mostly" its two goods, or null with none. */
    private static String mostly(Sectors.TradeByGood t, boolean sold) {
        if (t == null) return null;
        String top = topGoods(t, sold);
        return top.isEmpty() ? null : "mostly " + top;
    }
}
