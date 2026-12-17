package ham.citybuildersim;

import java.util.List;

/**
 * Government's month as a Sankey (UX20, docs/queue/UX20.md 8, study UX19A mockup 14): each tax and income, Revenue's
 * lines, into what was taken in; out to each line of spending, Spending's, and to the month's result, the surplus
 * or the deficit, a closing band. The gains the result carries and no cash paid (BudgetLines.gains()) join the
 * surplus alone, in their own tone, when the month kept money; otherwise they stand with the lines.
 *
 * <p>WHY. The overview drew where the money came from and where it went as two bars (GovernmentScreen.budgetCard(),
 * 0.7.31 to 0.9.262), and the reader added them up; Jerus asked for flows ("diagrams like sankey diagrams", 12-02).
 * Every band is a BudgetLines figure, the closing band is worked out by Sankey.Builder.close() and nowhere else,
 * and the parts come to NationalAccounts.getBalance(), the figure the overview's head prints (SankeyCheck).
 *
 * <p>THE SIGNS. A Sankey draws nothing negative: a revenue line below nothing (a capital loss refunded) is paid out
 * of what was taken in, a spending line below nothing comes in, and a gain below nothing (an exchange loss) is paid
 * out. So every band is a positive figure on the side its sign sends it, and the result still comes to the balance.
 *
 * <p>Tones by kind, never a verdict: money in is the money blue (MONEY and its steps), money out the spending
 * orange (ui.Palette.MONEY_OUT, mockup 9's "money in blue, money out amber"), a gain no cash ORE.
 *
 * <p>Pure: reads the accounts handed in and changes nothing.
 */
public final class GovernmentFlow {
    private GovernmentFlow() { }

    /** What was taken in: every revenue band runs into it, every spending band out of it. */
    public static final String TAKEN = "taken";
    /** The month's result, as the overview's head names it. */
    public static final String SURPLUS = "The month's surplus", DEFICIT = "The month's deficit";
    /** A node's key for a revenue line, a spending line and a gain: the prefix and the line's name. */
    public static final String IN = "in:", OUT = "out:", GAIN = "gain:";
    /** The heads over its three columns. */
    public static final List<String> HEADS = List.of("CAME IN", "", "WENT OUT");
    /** The doors a tap opens: the screen's own words for its two pages. */
    public static final String REVENUE_DOOR = "Revenue", SPENDING_DOOR = "Spending";

    /** A node's door as the screen is told it: the page and the line's name ("Revenue:Business tax"), so a tap opens the line's own row. */
    public static String door(String page, String line) { return page + ":" + line; }

    /** The page a door names. */
    public static String pageOf(String door) {
        int at = door.indexOf(':');
        return at < 0 ? door : door.substring(0, at);
    }

    /** ...and the line on it, or null for a door that names only the page. */
    public static String lineOf(String door) {
        int at = door.indexOf(':');
        return at < 0 ? null : door.substring(at + 1);
    }

    /**
     * The words a long line is drawn under (the panel's labels are 120 px wide, a name and its figure; a name over one line is cut): a
     * line not here is drawn as BudgetLines names it. The tap on a node says the whole name.
     */
    private static final java.util.Map<String, String> SHORT = java.util.Map.ofEntries(
            java.util.Map.entry("Pension contributions", "Contributions"),
            java.util.Map.entry("Student loan interest", "Loan interest"),
            java.util.Map.entry("Central bank remittance", "Central bank"),
            java.util.Map.entry("Mortgage insurance premiums", "Mortgage premiums"),
            java.util.Map.entry("Transfer from the fund", "Fund transfer"),
            java.util.Map.entry("Crude sold from the reserve", "Crude sold"),
            java.util.Map.entry("Unclaimed estates and receipts", "Unclaimed estates"),
            java.util.Map.entry("Police and prisons", "Police, prisons"),
            java.util.Map.entry("Interest on the city's paper", "Interest on paper"),
            java.util.Map.entry("Interest to the central bank", "Bank interest"),
            java.util.Map.entry("Mortgage insurance claims", "Mortgage claims"),
            java.util.Map.entry("Arrears paid down", "Arrears paid"),
            java.util.Map.entry("Crude for the reserve", "Crude for reserve"),
            java.util.Map.entry("Inflation uplift on linked bonds", "Inflation uplift"),
            java.util.Map.entry(BudgetLines.RETIRED_GAIN, "Buyback gain"),
            java.util.Map.entry(BudgetLines.EXCHANGE_GAIN, "Exchange gain"),
            java.util.Map.entry(BudgetLines.CUSTODY_GAIN, "Own paper gain"));

    /** What a line is drawn as. */
    private static String shown(String name) { return SHORT.getOrDefault(name, name); }

    /** What a node says under the pointer: the whole name where it is drawn short, then what else there is to say. */
    private static String said(String name, String more) {
        if (shown(name).equals(name)) return more;
        return more == null ? name : name + " · " + more;
    }

    /** The tones the lines take in turn, in and out. */
    private static final String[] IN_TONES = {"MONEY", "MONEY_LIGHT", "MONEY_DARK"};
    private static final String[] OUT_TONES = {"MONEY_OUT", "MONEY_OUT_LIGHT", "MONEY_OUT_DARK"};

    /** The month's flow from the accounts. */
    public static Sankey of(NationalAccounts na) { return of(na, 1); }

    public static Sankey of(NationalAccounts na, double moneyUnit) {
        Sankey.Builder b = Sankey.money(moneyUnit).style(Sankey.Style.PANEL.withHeads(HEADS));
        b.node(TAKEN, "Taken in", 1, "TEXT_LABEL", Sankey.Icon.GOVERNMENT, null, false, "Everything the city took in this month");
        int in = 0, out = 0;
        for (BudgetLines.Line l : BudgetLines.revenue(na)) {
            if (l.amount() > 0) {
                b.node(IN + l.name(), shown(l.name()), 0, IN_TONES[in++ % IN_TONES.length], Sankey.Icon.COIN, door(REVENUE_DOOR, l.name()), false,
                        said(l.name(), l.tax() ? "a tax" : "not a tax"));
                b.flow(IN + l.name(), TAKEN, l.amount());
            } else if (l.amount() < 0) {
                b.node(OUT + l.name(), shown(l.name()) + ", refunded", 2, OUT_TONES[out++ % OUT_TONES.length], Sankey.Icon.COIN, door(REVENUE_DOOR, l.name()), false, said(l.name(), null));
                b.flow(TAKEN, OUT + l.name(), -l.amount());
            }
        }
        for (BudgetLines.Line l : BudgetLines.spending(na)) {
            if (l.amount() > 0) {
                b.node(OUT + l.name(), shown(l.name()), 2, OUT_TONES[out++ % OUT_TONES.length], Sankey.Icon.COIN, door(SPENDING_DOOR, l.name()), false, said(l.name(), null));
                b.flow(TAKEN, OUT + l.name(), l.amount());
            } else if (l.amount() < 0) {
                b.node(IN + l.name(), shown(l.name()) + ", returned", 0, IN_TONES[in++ % IN_TONES.length], Sankey.Icon.COIN, door(SPENDING_DOOR, l.name()), false, said(l.name(), null));
                b.flow(IN + l.name(), TAKEN, -l.amount());
            }
        }
        // The gains no cash paid: alone into the surplus when the month kept money and none is a loss (mockup 14);
        // otherwise each with the lines, so the closing band below is the balance either way.
        List<BudgetLines.Line> gains = BudgetLines.gains(na);
        boolean alone = na.getTotalRevenue() - na.getTotalExpenses() >= 0;
        for (BudgetLines.Line g : gains) alone &= g.amount() >= 0;
        Sankey.Node surplus = new Sankey.Node(SURPLUS, "Surplus", 2, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "what the month kept");
        Sankey.Node deficit = new Sankey.Node(DEFICIT, "Deficit", 0, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "borrowed, or paid from the treasury");
        if (alone) {
            b.close(TAKEN, deficit, surplus);
            for (BudgetLines.Line g : gains) {
                if (!(g.amount() > 0)) continue;
                b.node(surplus);
                b.node(GAIN + g.name(), shown(g.name()), 1, "ORE", Sankey.Icon.COIN, null, false, said(g.name(), "no cash: booked, paid by nobody"));
                b.flow(GAIN + g.name(), SURPLUS, g.amount());
            }
        } else {
            for (BudgetLines.Line g : gains) {
                if (g.amount() > 0) {
                    b.node(GAIN + g.name(), shown(g.name()), 0, "ORE", Sankey.Icon.COIN, null, false, said(g.name(), "no cash: booked, paid by nobody"));
                    b.flow(GAIN + g.name(), TAKEN, g.amount());
                } else if (g.amount() < 0) {
                    b.node(GAIN + g.name(), shown(g.name()), 2, "ORE", Sankey.Icon.COIN, null, false, said(g.name(), "no cash: booked, paid by nobody"));
                    b.flow(TAKEN, GAIN + g.name(), -g.amount());
                }
            }
            b.close(TAKEN, deficit, surplus);
        }
        return b.build();
    }

    /** The month's result as the flow draws it: the surplus node's figure, or the deficit's below nothing; NationalAccounts.getBalance() within a cent. */
    public static double result(Sankey s) {
        if (s.node(SURPLUS) != null) return s.value(SURPLUS);
        if (s.node(DEFICIT) != null) return -s.value(DEFICIT);
        return 0;
    }
}
