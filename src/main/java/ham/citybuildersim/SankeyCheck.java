package ham.citybuildersim;

import ham.citybuildersim.ui.BooksBench;
import ham.citybuildersim.ui.SankeyPane;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The one Sankey drawer (UX24, docs/queue/UX24.md): Sankey's arithmetic and layout, Trade's river and every sector's
 * Operations on it, held to the model's own figures, and ui.SankeyPane kept across the clock's redraw and its camera.
 *
 * WHY (UX24, 2026-12-02). The game had three ribbon drawings of its own, and nothing held a band to the figure it drew:
 * the river floored every band at two px and nobody summed them, and the Operations card had no ribbons at all. The redesign
 * draws a dozen flows more on one drawer (Jerus: "diagrams like sankeydiagrams"), so the drawer is held here, once.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. THE ARITHMETIC, on fixtures: a node's ins and outs foot; a zero draws nothing; a negative (and a figure that is not
 *      one, an end that is no node, a band that runs back) is refused and listed; a CLOSING band closes a node that would not
 *      foot without it, on either side, and nothing within the unit's tolerance; MIN_PX leaves the sums alone.
 *
 *   2. THE LAYOUT IS TO SCALE (as RefineryViewCheck's section 5): every ribbon leaves one node's right edge and reaches
 *      another's left, inside each; each node's ribbons stack to its height at the scale, to a px; a band under MIN_PX is
 *      drawn at MIN_PX and counted by hairline(); the labels of a column stand apart and inside the height.
 *
 *   3. EVERY WIDTH SUMS TO THE FIGURES IT SPLITS, within a cent, on the playtest's young town month by month, on its city
 *      of millions, and on a month with a deficit and one with a surplus, each caused by the policy rate under the world's and
 *      over it (KFS1): the river's sold abroad is getExports(), bought abroad tradeImports(), its
 *      closing band |balance()|, and THE MONTH foots; every sector's Operations has its inputs sum to inputsMoney(), its
 *      outputs to revenueMoney(), each band its row's moneyHome or moneyAbroad, and the plant foots; refused() and foot()
 *      are empty for every Sankey drawn, at the panel's width and Wide's. And (UX20) Household money's flows, on the same two cities: each
 *      shape x tier cell's HouseholdFlow.of ends in statementFor()'s left over (a short month as its closing band in), its fees node
 *      is the statement's fees and its seven parts feePartsFor()'s fields, and each tier row's HouseholdFlow.ofTier ends in the
 *      row's rows' left over with its fees the row's parts, every one of them footed, to scale and in Palette tones. And (UX20) the
 *      government's month, GovernmentFlow.of(the accounts), on the same two cities and on a month the city runs a deficit: refused() and foot()
 *      empty, every band the BudgetLines figure of its line (a line below nothing on the other side of what was taken in), the result the
 *      accounts' getBalance() within a cent (a surplus closes as SURPLUS, a deficit as DEFICIT) and every line's door a page of Government's
 *      tab and a line of BudgetLines.
 *
 *   4. THE PANE IS KEPT: across the clock's redraw the same SankeyPane is handed back, it paints nothing on a month its
 *      Sankey did not move, the page equals one built new, and the river's and the Operations page's scroll does not move.
 *
 *   5. THE CAMERA: a redraw at a zoom and a pan equals a page built new at the same camera, and the camera does not move;
 *      every width still foots at fit, 200% and 400%; the hairline count never rises as the zoom rises and hairline() is the
 *      layout's own at each zoom; fit on open fits, and a double-click on a node puts that node in view.
 */
public class SankeyCheck {

    static int fails = 0;
    static PrintStream out = System.out;
    static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    /** Money is in thousands, so this is a cent. */
    static final double CENT = Sankey.Unit.MONEY.tolerance;

    /** A px, for the layout's sums. */
    static final double PX = 1;

    static void check(String label, boolean ok) {
        check(label, ok, "");
    }

    static void check(String label, boolean ok, Object detail) {
        if (!ok) fails++;
        String d = detail == null ? "" : detail.toString();
        out.printf("%-110s %s%s%n", label, ok ? "OK" : "FAIL", ok || d.isEmpty() ? "" : "  (" + (d.length() > 400 ? d.substring(0, 400) + "..." : d) + ")");
    }

    static boolean runs(int section) {
        String only = System.getProperty("sankey.only", "");
        return only.isEmpty() || List.of(only.split(",")).contains(String.valueOf(section));
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        try {
            if (runs(1)) arithmetic();
            if (runs(2)) toScale();
            if (runs(3)) cities();
            if (runs(4) || runs(5)) {
                // The pane needs the toolkit (TimingCheck reads this file for the call: SankeyCheck is in AllChecks.DISPLAY).
                String down = KeptCheck.startJavaFx();
                if (down != null) out.println("sections 4 and 5 skipped: the JavaFX toolkit cannot start here (" + down + "); the pane needs it to be laid out");
                else SankeyPaneSections.run();
            }
            if (runs(6)) bankSheet();
            if (runs(7)) tradeByPartner();
            if (runs(8)) books();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "SankeyCheck: all OK" : "SankeyCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* =====================================================================
       1. THE ARITHMETIC
       ===================================================================== */

    static Sankey.Node node(String key, int column) {
        return new Sankey.Node(key, key, column, "MONEY", Sankey.Icon.NONE, null, false);
    }

    static Sankey.Node closingNode(String key, int column) {
        return new Sankey.Node(key, key, column, "TEXT_SPENT", Sankey.Icon.NONE, null, true);
    }

    static void arithmetic() {
        out.println("--- 1. the arithmetic, on fixtures ---");
        Sankey s = Sankey.builder(Sankey.Unit.MONEY).node(node("a", 0)).node(node("b", 0)).node(node("m", 1)).node(node("c", 2))
                .node(node("d", 2)).flow("a", "m", 10).flow("b", "m", 5).flow("m", "c", 12).flow("m", "d", 3).build();
        check("a node's ins and outs foot: 10 + 5 in, 12 + 3 out, and foot() is empty", s.foot().isEmpty() && s.in("m") == 15 && s.out("m") == 15,
                s.foot());
        check("...its figure is the larger of the two", s.value("m") == 15 && s.value("a") == 10);

        Sankey off = Sankey.builder(Sankey.Unit.MONEY).node(node("a", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("a", "m", 10).flow("m", "c", 10.02).build();
        check("two cents apart, a node does not foot, and foot() lists it", off.foot().size() == 1 && off.foot().get(0).node().equals("m"),
                off.foot());
        Sankey near = Sankey.builder(Sankey.Unit.MONEY).node(node("a", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("a", "m", 10).flow("m", "c", 10 + CENT / 2).build();
        check("half a cent apart, it foots (the unit's tolerance, a cent)", near.foot().isEmpty(), near.foot());
        Sankey units = Sankey.builder(Sankey.Unit.UNITS).node(node("a", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("a", "m", 100).flow("m", "c", 100.6).build();
        Sankey unitsOff = Sankey.builder(Sankey.Unit.UNITS).node(node("a", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("a", "m", 100).flow("m", "c", 101.5).build();
        check("in units the tolerance is a unit: 0.6 apart foots, 1.5 apart does not",
                units.foot().isEmpty() && unitsOff.foot().size() == 1, units.foot() + " / " + unitsOff.foot());

        Sankey zero = Sankey.builder(Sankey.Unit.MONEY).node(node("a", 0)).node(node("b", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("a", "m", 10).flow("b", "m", 0).flow("m", "c", 10).build();
        check("a zero draws nothing: no band, its node not drawn, nothing refused", zero.links().size() == 2 && !zero.drawn("b")
                && zero.refused().isEmpty() && zero.layout(500, 200).box("b") == null, zero.links());

        Sankey neg = Sankey.builder(Sankey.Unit.MONEY).node(node("a", 0)).node(node("b", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("a", "m", 10).flow("b", "m", -3).flow("m", "c", 10).build();
        check("a negative is never drawn: no band of it", neg.links().stream().noneMatch(l -> l.amount() < 0) && neg.links().size() == 2);
        check("...and refused() lists it, with its figure and why", neg.refused().size() == 1 && neg.refused().get(0).link().amount() == -3
                && neg.refused().get(0).why().equals("negative"), neg.refused());
        Sankey odd = Sankey.builder(Sankey.Unit.MONEY).node(node("a", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("a", "m", Double.NaN).flow("a", "nowhere", 4).flow("c", "m", 2).flow("a", "m", Double.POSITIVE_INFINITY).build();
        check("a figure that is not one, an end that is no node and a band that runs back are refused, each listed",
                odd.links().isEmpty() && odd.refused().size() == 4
                        && odd.refused().stream().map(Sankey.Refused::why).toList().containsAll(List.of("not a figure", "no node nowhere", "runs back")),
                odd.refused());

        // A CLOSING band, on each side.
        Sankey.Builder outsMore = Sankey.builder(Sankey.Unit.MONEY).node(node("a", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("a", "m", 10).flow("m", "c", 15);
        Sankey without = outsMore.build();
        double gap = outsMore.close("m", closingNode("before", 0), closingNode("after", 2));
        Sankey closed = outsMore.build();
        check("a node whose outs pass its ins does not foot without its closing band", without.foot().size() == 1, without.foot());
        check("...close() puts the difference in on the left as a CLOSING band, and it foots", closed.foot().isEmpty() && gap == 5
                && closed.sum(Sankey.Kind.CLOSING) == 5 && closed.in("m") == 15 && closed.node("before") != null
                && closed.node("before").closing() && closed.node("after") == null, closed.links());
        Sankey.Builder insMore = Sankey.builder(Sankey.Unit.MONEY).node(node("a", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("a", "m", 15).flow("m", "c", 11);
        double gap2 = insMore.close("m", closingNode("before", 0), closingNode("after", 2));
        Sankey closed2 = insMore.build();
        check("...and where its ins pass its outs, out on the right", closed2.foot().isEmpty() && gap2 == -4 && closed2.out("m") == 15
                && closed2.node("after") != null && closed2.node("before") == null, closed2.links());
        Sankey.Builder even = Sankey.builder(Sankey.Unit.MONEY).node(node("a", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("a", "m", 10).flow("m", "c", 10 + CENT / 3);
        even.close("m", closingNode("before", 0), closingNode("after", 2));
        check("...and within a cent it adds nothing", even.build().sum(Sankey.Kind.CLOSING) == 0 && even.build().nodes().size() == 3);

        // MIN_PX leaves the sums alone.
        Sankey thin = Sankey.builder(Sankey.Unit.MONEY).node(node("big", 0)).node(node("tiny", 0)).node(node("m", 1)).node(node("c", 2))
                .flow("big", "m", 1_000_000).flow("tiny", "m", 1).flow("m", "c", 1_000_001).build();
        Sankey.Layout L = thin.layout(500, 200);
        Sankey.Ribbon tinyBand = L.ribbons().stream().filter(r -> r.link().from().equals("tiny")).findFirst().orElseThrow();
        check("a band under MIN_PX is drawn at MIN_PX (" + Sankey.MIN_PX + " px), a hairline", Math.abs(tinyBand.thickness() - Sankey.MIN_PX) < 1e-9
                && tinyBand.hairline(), tinyBand);
        check("...and the sums are untouched: the band still carries 1, the node's ins 1,000,001, it foots",
                tinyBand.link().amount() == 1 && thin.in("m") == 1_000_001 && thin.foot().isEmpty());
        check("...hairline() counts it and its figure", L.hairline().count() == 1 && L.hairline().sum() == 1, L.hairline());
    }

    /* =====================================================================
       2. THE LAYOUT IS TO SCALE
       ===================================================================== */

    /** What is wrong with a layout of this Sankey: section 2's laws. Empty when it is to scale. */
    static List<String> layoutFaults(Sankey s, Sankey.Layout L) {
        List<String> f = new ArrayList<>();
        double eps = 1e-6;
        for (Sankey.Ribbon r : L.ribbons()) {
            Sankey.Box a = L.box(r.link().from()), b = L.box(r.link().to());
            if (a == null || b == null) {
                f.add("a ribbon with no box: " + r.link());
                continue;
            }
            if (Math.abs(r.x1() - a.right()) > eps || Math.abs(r.x2() - b.x()) > eps) f.add("ends off the edges: " + r.link());
            if (r.a0() < a.y() - eps || r.a1() > a.y() + a.h() + eps) f.add("leaves outside its node: " + r.link());
            if (r.b0() < b.y() - eps || r.b1() > b.y() + b.h() + eps) f.add("reaches outside its node: " + r.link());
            if (Math.abs((r.b1() - r.b0()) - r.thickness()) > eps) f.add("two ends unlike: " + r.link());
            boolean hair = r.link().amount() * L.scale() < Sankey.MIN_PX;
            double want = hair ? Sankey.MIN_PX : r.link().amount() * L.scale();
            if (hair != r.hairline() || Math.abs(r.thickness() - want) > eps) f.add("not to scale: " + r.link() + " " + r.thickness() + " for " + want);
        }
        for (Sankey.Box b : L.boxes()) {
            double in = 0, out = 0, inAt = b.y(), outAt = b.y();
            boolean hairs = false;
            for (Sankey.Ribbon r : L.ribbons()) {
                if (r.link().to().equals(b.key())) {
                    if (Math.abs(r.b0() - inAt) > eps) f.add("in not stacked in link order at " + b.key());
                    inAt = r.b1();
                    in += r.thickness();
                    hairs |= r.hairline();
                }
                if (r.link().from().equals(b.key())) {
                    if (Math.abs(r.a0() - outAt) > eps) f.add("out not stacked in link order at " + b.key());
                    outAt = r.a1();
                    out += r.thickness();
                    hairs |= r.hairline();
                }
            }
            if (Math.abs(Math.max(in, out) - b.h()) > PX) f.add("ribbons do not stack to its height: " + b.key() + " " + in + "/" + out + " in " + b.h());
            if (!hairs && Math.abs(b.h() - s.value(b.key()) * L.scale()) > PX) f.add("not as tall as its figure at the scale: " + b.key());
            if (b.x() < -eps || b.right() > L.width() + eps) f.add("outside the width: " + b.key());
            if (b.y() < -eps || b.y() + b.h() > L.height() + PX) f.add("outside the height: " + b.key() + " " + b.y() + "+" + b.h());
        }
        for (int c = 0; c < s.columns(); c++) {
            double last = Double.NEGATIVE_INFINITY;
            for (Sankey.Node n : s.column(c)) {
                Sankey.Tag t = L.tag(n.key());
                if (t == null) continue;
                if (t.y() < -eps || t.y() + s.style().labelTall() > L.height() + eps) f.add("a label outside the height: " + n.key());
                if (t.y() < last + s.style().labelTall() - eps && L.height() >= s.tallFor(0) - eps) f.add("labels on each other: " + n.key());
                last = t.y();
            }
        }
        return f;
    }

    static void toScale() {
        out.println("--- 2. the layout is to scale ---");
        Sankey s = Sankey.builder(Sankey.Unit.MONEY).node(node("a", 0)).node(node("b", 0)).node(node("tiny", 0)).node(node("m", 1))
                .node(node("c", 2)).node(node("d", 2)).node(node("e", 2))
                .flow("a", "m", 600).flow("b", "m", 300).flow("tiny", "m", .5).abroad("a", "c", 100)
                .flow("m", "c", 500).flow("m", "d", 399).flow("m", "e", 1.5).build();
        for (double[] size : new double[][] { { SankeyPane.PANEL, 260 }, { SankeyPane.WIDE, 260 }, { 900, 600 } }) {
            Sankey.Layout L = s.layout(size[0], size[1]);
            List<String> f = layoutFaults(s, L);
            check(String.format("at %.0f x %.0f: every ribbon leaves a node's right edge and reaches another's left, inside each, stacked to its height",
                    size[0], size[1]), f.isEmpty(), f);
        }
        Sankey.Layout L = s.layout(SankeyPane.PANEL, 260);
        Sankey.Box m = L.box("m"), a = L.box("a"), c = L.box("c");
        check("...a node is as tall as the larger of its ins and outs at the scale (THE MONTH, 900.5 in, 900.5 out)",
                Math.abs(m.h() - Math.max(m.in(), m.out()) * L.scale()) <= PX + 2 * Sankey.MIN_PX, m);
        check("...a band skipping a column runs from its node's right edge over the middle to the far node's left (a to c)",
                L.ribbons().stream().anyMatch(r -> r.link().from().equals("a") && r.link().to().equals("c")
                        && Math.abs(r.x1() - a.right()) < 1e-9 && Math.abs(r.x2() - c.x()) < 1e-9));
        check("...two bands under MIN_PX are the layout's hairlines, two, and their figures", L.hairline().count() == 2
                && Math.abs(L.hairline().sum() - 2) < 1e-9, L.hairline());
        Sankey.Tag first = L.tag("a"), mid = L.tag("m"), last = L.tag("c");
        check("...labels outside the first and last columns, and over the middle one with a halo",
                first.side() == Sankey.Side.LEFT && first.x() < a.x() && last.side() == Sankey.Side.RIGHT && last.x() > c.right()
                        && mid.side() == Sankey.Side.CENTER && mid.halo(), first + " " + mid + " " + last);
        // A column of many: labels pushed apart, all inside.
        Sankey.Builder many = Sankey.builder(Sankey.Unit.MONEY).node(node("m", 1));
        for (int i = 0; i < 9; i++) {
            many.node(node("in" + i, 0)).flow("in" + i, "m", i == 0 ? 1_000_000 : i);
            many.node(node("out" + i, 2)).flow("m", "out" + i, i == 0 ? 1_000_000 : i);
        }
        Sankey crowd = many.build();
        double tall = crowd.tallFor(120);
        List<String> cf = layoutFaults(crowd, crowd.layout(SankeyPane.PANEL, tall));
        check("nine bands a side, eight of them hairlines, at tallFor()'s height (" + tall + " px): to scale, labels apart and inside", cf.isEmpty(), cf);
    }

    /* =====================================================================
       3. EVERY WIDTH SUMS TO THE FIGURES IT SPLITS
       ===================================================================== */

    /** The playtest's young town, as LongPlaytest.probeTodayCity founds it, is played this many months more, each month's Sankeys held. */
    static final int MONTHS = 24;

    static Game city;

    static void cities() throws Exception {
        out.println("--- 3. every width sums to the figures it splits, on both cities and on months with a deficit and a surplus ---");
        GameFiles files = GameFiles.scratch("sankeycheck");
        PrintStream real = System.out;
        System.setOut(QUIET);
        Game g;
        try {
            g = LongPlaytest.probeTodayCity(files, null);
        } finally {
            System.setOut(real);
        }
        city = g;
        Tally young = new Tally();
        int deficits = 0, surpluses = 0, surplusesOver = 0, deficitsUnder = 0;
        int start = g.getMonth();
        /*
         * KFS1: each sign caused, through the policy rate a player sets. The town's own months were all deficits on HCT1's
         * city (6 and 0), the surplus left to chance. The first half the city pays over the world by CapitalFlows.MAX_SPREAD:
         * hot money arrives (LongPlaytest's "a city paying over the world"), a surplus. The second the rate falls to its
         * floor, under the world's: that money leaves, and savers send theirs abroad, a deficit. The rate goes back after.
         */
        DebtManager dm = g.getDebtManager();
        CapitalFlows flows = g.getCapitalFlows();
        double rateBefore = dm.getPolicyRate(), arrivedBefore = flows.getLifetimeArrived(), departedBefore = Double.NaN;
        dm.setPolicyRate(Math.min(DebtManager.MAX_POLICY_RATE, dm.worldRate() + dm.countryPremium() + CapitalFlows.MAX_SPREAD));
        boolean under = false;
        while (g.getMonth() < start + MONTHS) {
            if (!under && g.getMonth() >= start + MONTHS / 2) {
                under = true;
                departedBefore = flows.getLifetimeDeparted();
                dm.setPolicyRate(DebtManager.MIN_POLICY_RATE);
            }
            System.setOut(QUIET);
            try {
                LongPlaytest.probePlay(g, g.getMonth() + 1);
            } finally {
                System.setOut(real);
            }
            double balance = g.getForeignAccounts().balance();
            if (balance < -CENT) deficits++;
            if (balance > CENT) surpluses++;
            if (balance > CENT && !under) surplusesOver++;
            if (balance < -CENT && under) deficitsUnder++;
            river(g, young);
            operations(g, young);
            households(g, young);
            government(g, young);
        }
        double arrived = flows.getLifetimeArrived() - arrivedBefore, departed = flows.getLifetimeDeparted() - departedBefore;
        dm.setPolicyRate(rateBefore);
        out.printf("the playtest's young town, months %d to %d: %d months with a deficit, %d with a surplus, %d Sankeys%n",
                start + 1, g.getMonth(), deficits, surpluses, young.sankeys);
        young.report("the young town, every month");

        check("the young town ran months with a deficit and months with a surplus, each its side's closing band (" + deficits + " and "
                + surpluses + ")", deficits > 0 && surpluses > 0);
        check(String.format("...the surplus caused: paying over the world drew hot money in ($%,.0fk) and a month closed in surplus (%d)",
                arrived * 1000, surplusesOver), arrived > 0 && surplusesOver > 0);
        check(String.format("...the deficit caused: the rate at its floor, that money left ($%,.0fk) and a month closed in deficit (%d)",
                departed * 1000, deficitsUnder), departed > 0 && deficitsUnder > 0);

        // The city of millions (MoneyPagesCheck's): every stack MoneyPagesCheck.TIMES as many, and a month.
        System.setOut(QUIET);
        try {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
            LongPlaytest.probePlay(g, g.getMonth() + 1);
        } finally {
            System.setOut(real);
        }
        Tally big = new Tally();
        river(g, big);
        operations(g, big);
        households(g, big);
        government(g, big);
        out.printf("the city of millions at month %d: %,d people, %d Sankeys%n", g.getMonth(), (long) g.getCohorts().total(), big.sankeys);
        big.report("the city of millions");

        // A month the government runs a deficit (UX20), made as BooksPanelCheck's section 3 makes it: the city stops taxing and two months go by.
        // Last, so no other law above reads a city that has stopped taxing; the deficit closes as DEFICIT and the gains stand with the lines.
        Tally broke = new Tally();
        System.setOut(QUIET);
        try {
            TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
            tax.setProfitTaxRate(0);
            tax.setSalesTaxRate(0);
            tax.setWageTaxRate(0);
            tax.setIncomeTaxRate(0);
            tax.setPropertyTaxRate(0);
            for (int i = 0; i < 2; i++) g.toggleNextMonth();
        } finally {
            System.setOut(real);
        }
        double balance = g.getEconomyManager().getNationalAccounts().getBalance();
        check("fixture: the city that stopped taxing runs a deficit the flow can close (" + balance + ")", balance < -CENT, balance);
        government(g, broke);
        check("a month with a deficit: the government's flow is laid out to scale at the panel's width and Wide's, every tone a Palette colour",
                broke.layout.isEmpty() && broke.tones.isEmpty(), broke.layout + " " + broke.tones);
        broke.reportGovernment("a month with a deficit");
    }

    /**
     * The government's month on this month (UX20, docs/queue/UX20.md "The guard"): GovernmentFlow.of(accounts), held to BudgetLines' figures
     * and to NationalAccounts.getBalance(). The laws common() keeps are kept for it. A band is the figure of its line: a revenue line above
     * nothing runs in, below nothing it is paid back out of what was taken in; a spending line above nothing runs out, below nothing it
     * comes in; a gain no cash paid joins the surplus (or, when the month did not keep money, the lines) on the side its sign sends it.
     */
    static void government(Game g, Tally t) {
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        Sankey s = GovernmentFlow.of(na);
        String m = "month " + g.getMonth() + " government";
        common(s, m, t);
        t.govMonths++;
        if (!s.refused().isEmpty()) t.note(t.govFoot, m + ": refused " + s.refused());
        if (!s.foot().isEmpty()) t.note(t.govFoot, m + ": foot " + s.foot());
        for (BudgetLines.Line l : BudgetLines.revenue(na)) {
            t.govBands++;
            double in = s.out(GovernmentFlow.IN + l.name()), back = s.in(GovernmentFlow.OUT + l.name());
            if (Math.abs(in - Math.max(0, l.amount())) > CENT || Math.abs(back - Math.max(0, -l.amount())) > CENT)
                t.note(t.govBands2, m + ": " + l.name() + " " + l.amount() + " is " + in + " in, " + back + " back");
        }
        for (BudgetLines.Line l : BudgetLines.spending(na)) {
            t.govBands++;
            double out = s.in(GovernmentFlow.OUT + l.name()), back = s.out(GovernmentFlow.IN + l.name());
            if (Math.abs(out - Math.max(0, l.amount())) > CENT || Math.abs(back - Math.max(0, -l.amount())) > CENT)
                t.note(t.govBands2, m + ": " + l.name() + " " + l.amount() + " is " + out + " out, " + back + " back");
        }
        for (BudgetLines.Line l : BudgetLines.gains(na)) {
            t.govBands++;
            double in = s.out(GovernmentFlow.GAIN + l.name()), out = s.in(GovernmentFlow.GAIN + l.name());
            if (Math.abs(in - Math.max(0, l.amount())) > CENT || Math.abs(out - Math.max(0, -l.amount())) > CENT)
                t.note(t.govBands2, m + ": " + l.name() + " " + l.amount() + " is " + in + " in, " + out + " out");
        }
        double balance = na.getBalance(), result = GovernmentFlow.result(s);
        if (Math.abs(result - balance) > CENT) t.note(t.govResult, m + ": the flow comes to " + result + ", the balance is " + balance);
        boolean surplus = s.node(GovernmentFlow.SURPLUS) != null, deficit = s.node(GovernmentFlow.DEFICIT) != null;
        if (balance > CENT) {
            t.govSurplus++;
            if (!surplus || deficit) t.note(t.govClosing, m + ": balance " + balance + " but the closing band is " + (deficit ? "DEFICIT" : "missing"));
        } else if (balance < -CENT) {
            t.govDeficit++;
            if (!deficit || surplus) t.note(t.govClosing, m + ": balance " + balance + " but the closing band is " + (surplus ? "SURPLUS" : "missing"));
        } else if (surplus && deficit) {
            t.note(t.govClosing, m + ": balance " + balance + " closes on both sides");
        }
        for (Sankey.Node n : s.nodes()) {
            String key = n.key(), door = n.door();
            boolean revenueLine = key.startsWith(GovernmentFlow.IN) || key.startsWith(GovernmentFlow.OUT);
            if (!revenueLine) {
                if (door != null) t.note(t.govDoors, m + ": " + key + " has a door " + door);
                continue;
            }
            if (door == null) { t.note(t.govDoors, m + ": " + key + " has no door"); continue; }
            String page = GovernmentFlow.pageOf(door), line = GovernmentFlow.lineOf(door);
            boolean ok = BooksBench.govPages().contains(page) && line != null
                    && (GovernmentFlow.REVENUE_DOOR.equals(page) ? BudgetLines.REVENUE : BudgetLines.SPENDING).contains(line)
                    && line.equals(key.substring(key.indexOf(':') + 1));
            if (!ok) t.note(t.govDoors, m + ": " + key + " opens " + door);
        }
    }

    /** What section 3 found on one city, law by law. */
    static final class Tally {
        int months, sankeys, sectors, cells, tiers, shorts, lefts, govMonths, govBands, govSurplus, govDeficit;
        final List<String> govFoot = new ArrayList<>(), govBands2 = new ArrayList<>(), govResult = new ArrayList<>(), govClosing = new ArrayList<>(), govDoors = new ArrayList<>();
        final List<String> householdLeft = new ArrayList<>(), householdFees = new ArrayList<>(), tierLeft = new ArrayList<>(), tierFees = new ArrayList<>();
        final List<String> refused = new ArrayList<>(), foot = new ArrayList<>(), river = new ArrayList<>(), inputs = new ArrayList<>(),
                outputs = new ArrayList<>(), rows = new ArrayList<>(), closing = new ArrayList<>(), layout = new ArrayList<>(), tones = new ArrayList<>();

        /** The laws a Sankey that is not the river keeps (UX22's sheet and trade by partner): the river's own are not theirs. */
        void reportLaws(String where) {
            check(where + ": refused() is empty for every Sankey drawn (" + sankeys + ")", refused.isEmpty(), refused);
            check(where + ": foot() is empty for every Sankey drawn: every node foots within a cent", foot.isEmpty(), foot);
            check(where + ": every Sankey laid out to scale at the panel's width and Wide's", layout.isEmpty(), layout);
            check(where + ": every tone is a Palette colour", tones.isEmpty(), tones);
        }

        void report(String where) {
            check(where + ": refused() is empty for every Sankey drawn (" + sankeys + ")", refused.isEmpty(), refused);
            check(where + ": foot() is empty for every Sankey drawn: THE MONTH and every plant foot within a cent", foot.isEmpty(), foot);
            check(where + ": the river's sold abroad is getExports(), bought abroad tradeImports(), its closing band |balance()|, "
                    + "income and capital their getters", river.isEmpty(), river);
            check(where + ": every sector's inputs sum to inputsMoney() (" + sectors + " sector-months)", inputs.isEmpty(), inputs);
            check(where + ": ...its outputs to revenueMoney()", outputs.isEmpty(), outputs);
            check(where + ": ...each band to its row's moneyHome or moneyAbroad", rows.isEmpty(), rows);
            check(where + ": ...and its closing band is revenueMoney() less inputsMoney(), on the side its sign sends it", closing.isEmpty(), closing);
            check(where + ": every Sankey laid out to scale at the panel's width and Wide's", layout.isEmpty(), layout);
            check(where + ": every tone is a Palette colour", tones.isEmpty(), tones);
            check(where + ": Household money's flows were drawn for the cells and the tier rows the city has (" + cells + " cells, " + tiers
                    + " tier rows; " + lefts + " ended the month with a left over, " + shorts + " short)", cells > 0 && tiers > 0 && lefts > 0);
            check(where + ": every household's flow ends in the statement's left over (HouseholdAccounts.statementFor().left()), a short month as its closing band in",
                    householdLeft.isEmpty(), householdLeft);
            check(where + ": ...its fees node is the statement's fees(), its seven parts (HouseholdFlow.FEE_PARTS) feePartsFor()'s fields and come to it",
                    householdFees.isEmpty(), householdFees);
            check(where + ": every tier's flow ends in the row's disposable and food vouchers less its spending, and the fuel, fares, home fuel and bays "
                    + "getRowSpending() leaves out, and so does getRowLeftOver()", tierLeft.isEmpty(), tierLeft);
            check(where + ": ...its fees node is the row's seven parts together, each part the row's getter(s)", tierFees.isEmpty(), tierFees);
            reportGovernment(where);
        }

        /** The government's month's laws on what section 3 found (UX20): footed, every band a BudgetLines figure, the balance, the closing band, the doors. */
        void reportGovernment(String where) {
            check(where + ": the government's flow has refused() and foot() empty in every month drawn (" + govMonths + ")", govMonths > 0 && govFoot.isEmpty(), govFoot);
            check(where + ": ...every band is its BudgetLines line's figure, a line below nothing on the other side (" + govBands + " lines)", govBands > 0 && govBands2.isEmpty(), govBands2);
            check(where + ": ...and it comes to NationalAccounts.getBalance() within a cent (GovernmentFlow.result)", govResult.isEmpty(), govResult);
            check(where + ": ...closing as SURPLUS in a month the balance is above nothing and as DEFICIT below it (" + govSurplus + " surpluses, " + govDeficit + " deficits)",
                    govSurplus + govDeficit > 0 && govClosing.isEmpty(), govClosing);
            check(where + ": ...every line's door is a page of Government's tab (GOV_PAGES) and the line's own name in BudgetLines, and no other node has one", govDoors.isEmpty(), govDoors);
        }

        void note(List<String> list, String what) {
            if (list.size() < 6) list.add(what);
        }
    }

    /** The river's laws on this month. */
    static void river(Game g, Tally t) {
        t.months++;
        ForeignAccounts fx = g.getForeignAccounts();
        Sankey s = TradeRiver.of(fx, g.getTradeByGood());
        String m = "month " + g.getMonth();
        common(s, m + " river", t);
        double sold = s.out(TradeRiver.SOLD), bought = s.in(TradeRiver.BOUGHT);
        if (Math.abs(sold - fx.getExports()) > CENT) t.note(t.river, m + ": sold " + sold + " vs exports " + fx.getExports());
        if (Math.abs(bought - fx.tradeImports()) > CENT) t.note(t.river, m + ": bought " + bought + " vs imports " + fx.tradeImports());
        double income = s.out(TradeRiver.INCOME_IN) - s.in(TradeRiver.INCOME_OUT);
        if (Math.abs(income + fx.getForeignInterest()) > CENT) t.note(t.river, m + ": income " + income + " vs " + -fx.getForeignInterest());
        if (Math.abs(s.out(TradeRiver.CAPITAL_IN) - fx.getFinancialIn()) > CENT) t.note(t.river, m + ": capital in");
        if (Math.abs(s.in(TradeRiver.CAPITAL_OUT) - fx.getFinancialOut()) > CENT) t.note(t.river, m + ": capital out");
        double close = s.sum(Sankey.Kind.CLOSING);
        double balance = fx.balance();
        if (Math.abs(close - Math.abs(balance)) > CENT) t.note(t.river, m + ": closing " + close + " vs |balance| " + Math.abs(balance));
        if (balance < -CENT && s.out(TradeRiver.DEFICIT) <= 0) t.note(t.river, m + ": a deficit not on the in side");
        if (balance > CENT && s.in(TradeRiver.SURPLUS) <= 0) t.note(t.river, m + ": a surplus not on the out side");
    }

    /**
     * Household money's flows on this month (UX20, docs/queue/UX20.md "The guard"): HouseholdFlow.of for every shape x tier cell with
     * households, HouseholdFlow.ofTier for every tier row with households, each held to the model's own figures. The laws common() keeps
     * (refused() and foot() empty, to scale at both widths, every tone a Palette colour) are kept for each.
     *
     * <p>A tier's left over is NOT getRowSaving(): that is getRowDisposable() plus the food vouchers less getRowSpending(), and
     * getRowSpending() is the rent, the basket, healthcare, tuition, interest and the account fees: it leaves out the fuel to work, the
     * fares, the homes' fuel and the bays, which the flow's fees node (and statementFor()'s fees) carries. So the flow foots to
     * getRowSaving() less those four rows, which is HouseholdAccounts.getRowLeftOver() (UX20), the matrix's "every household" row; this
     * says so rather than loosening the cent, and holds the getter to the same arithmetic.
     */
    static void households(Game g, Tally t) {
        HouseholdAccounts hh = g.getHouseholds();
        FamilyModel families = g.getFamilies();
        for (FamilyStructure shape : FamilyStructure.values()) {
            for (PayTier tier : PayTier.values()) {
                HouseholdAccounts.Statement s = hh.statementFor(families, shape, tier);
                if (s.households() < .5) continue;
                t.cells++;
                String m = "month " + g.getMonth() + " " + shape.name() + " at " + tier.name();
                Sankey f = HouseholdFlow.of(hh, families, shape, tier);
                common(f, m + " household", t);
                double left = HouseholdFlow.left(f);
                if (f.node(HouseholdFlow.SHORT) != null) t.shorts++;
                if (f.node(HouseholdFlow.LEFT) != null) t.lefts++;
                if (Math.abs(left - s.left()) > CENT) t.note(t.householdLeft, m + ": flow " + left + " vs left() " + s.left());
                if ((s.left() < -CENT) != (f.node(HouseholdFlow.SHORT) != null && f.node(HouseholdFlow.LEFT) == null))
                    t.note(t.householdLeft, m + ": left() " + s.left() + " but the closing band is " + (f.node(HouseholdFlow.SHORT) != null ? "short" : "left over"));
                HouseholdAccounts.FeeParts p = hh.feePartsFor(shape, tier);
                double[] parts = { p.fuel(), p.fares(), p.careAndSchool(), p.bankFees(), p.interest(), p.homeFuel(), p.parking() };
                double drawn = 0;
                for (int i = 0; i < parts.length; i++) {
                    String key = HouseholdFlow.FEE_PARTS.get(i);
                    drawn += f.in(key);
                    if (Math.abs(f.in(key) - parts[i]) > CENT) t.note(t.householdFees, m + ": part " + key + " " + f.in(key) + " vs " + parts[i]);
                }
                if (Math.abs(f.in(HouseholdFlow.FEES) - s.fees()) > CENT) t.note(t.householdFees, m + ": fees node in " + f.in(HouseholdFlow.FEES) + " vs fees() " + s.fees());
                if (Math.abs(f.out(HouseholdFlow.FEES) - s.fees()) > CENT) t.note(t.householdFees, m + ": fees node out " + f.out(HouseholdFlow.FEES) + " vs fees() " + s.fees());
                if (Math.abs(drawn - s.fees()) > CENT) t.note(t.householdFees, m + ": parts " + drawn + " vs fees() " + s.fees());
            }
        }
        for (int row = 0; row < PayTier.values().length; row++) {
            if (hh.getRowHouseholds(row) < .5) continue;
            t.tiers++;
            String m = "month " + g.getMonth() + " tier " + hh.getRowLabel(row);
            Sankey f = HouseholdFlow.ofTier(hh, row);
            common(f, m + " tier", t);
            double want = hh.getRowDisposable(row) + hh.getRowFoodAssistance(row) - hh.getRowSpending(row)
                    - hh.getRowFuel(row) - hh.getRowFares(row) - hh.getRowHomeFuel(row) - hh.getRowParking(row);
            if (Math.abs(HouseholdFlow.left(f) - want) > CENT) t.note(t.tierLeft, m + ": flow " + HouseholdFlow.left(f) + " vs rows " + want);
            if (Math.abs(hh.getRowLeftOver(row) - want) > CENT) t.note(t.tierLeft, m + ": getRowLeftOver() " + hh.getRowLeftOver(row) + " vs rows " + want);
            double[] parts = { hh.getRowFuel(row), hh.getRowFares(row), hh.getRowHealthcare(row) + hh.getRowTuition(row), hh.getRowAccountFees(row),
                    hh.getRowInterest(row), hh.getRowHomeFuel(row), hh.getRowParking(row) };
            double drawn = 0;
            for (int i = 0; i < parts.length; i++) {
                String key = HouseholdFlow.FEE_PARTS.get(i);
                drawn += f.in(key);
                if (Math.abs(f.in(key) - parts[i]) > CENT) t.note(t.tierFees, m + ": part " + key + " " + f.in(key) + " vs " + parts[i]);
            }
            if (Math.abs(f.in(HouseholdFlow.FEES) - drawn) > CENT || Math.abs(f.out(HouseholdFlow.FEES) - drawn) > CENT)
                t.note(t.tierFees, m + ": fees node " + f.in(HouseholdFlow.FEES) + " in, " + f.out(HouseholdFlow.FEES) + " out vs parts " + drawn);
        }
    }

    /** Every sector's Operations on this month. */
    static void operations(Game g, Tally t) {
        for (Sector sec : g.getSectors().all()) {
            SectorFlow.Flow f = SectorFlow.of(g, sec);
            Sankey s = SectorFlow.sankey(f);
            t.sectors++;
            String m = "month " + g.getMonth() + " " + sec.key();
            common(s, m, t);
            double in = 0, outs = 0;
            for (Sankey.Link l : s.links()) {
                if (l.from().startsWith("in:")) in += l.amount();
                if (l.to().startsWith("in-back:")) in -= l.amount();
                if (l.to().startsWith("out:")) outs += l.amount();
                if (l.from().startsWith("out-back:")) outs -= l.amount();
            }
            if (Math.abs(in - f.inputsMoney()) > CENT) t.note(t.inputs, m + ": " + in + " vs " + f.inputsMoney());
            if (Math.abs(outs - f.revenueMoney()) > CENT) t.note(t.outputs, m + ": " + outs + " vs " + f.revenueMoney());
            for (SectorFlow.In i : f.inputs()) {
                String id = i.service() ? i.name() : i.good().name();
                band(s, "in:" + id, "in-back:" + id, Sankey.Kind.FLOW, i.moneyHome(), m + " " + id + " home", t);
                band(s, "in:" + id, "in-back:" + id, Sankey.Kind.ABROAD, i.moneyAbroad(), m + " " + id + " abroad", t);
            }
            for (SectorFlow.Out o : f.outputs()) {
                String id = o.work() ? o.name() : o.good().name();
                band(s, "out:" + id, "out-back:" + id, Sankey.Kind.FLOW, o.moneyHome(), m + " " + id + " home", t);
                band(s, "out:" + id, "out-back:" + id, Sankey.Kind.ABROAD, o.moneyAbroad(), m + " " + id + " abroad", t);
            }
            double margin = f.revenueMoney() - f.inputsMoney();
            double left = s.out("margin"), right = s.in("shortfall");
            boolean ok = margin > CENT ? Math.abs(left - margin) <= CENT && right == 0
                    : margin < -CENT ? Math.abs(right + margin) <= CENT && left == 0 : left == 0 && right == 0;
            if (!ok) t.note(t.closing, m + ": margin " + margin + ", in " + left + ", out " + right);
        }
    }

    /* =====================================================================
       6 AND 7 (UX22): THE BANK'S SHEET AND TRADE BY PARTNER
       ===================================================================== */

    /** The months sections 6 and 7 hold their laws on: the playtest's young town, as section 3 founds it, played this many months (each a sheet and a year to date). */
    static final int MONTHS_67 = 18;

    /** The city sections 6 and 7 read, month by month: section 3's young town founded again, so either runs alone (-Dsankey.only=6). */
    static List<Game> months67() throws Exception {
        PrintStream real = System.out;
        System.setOut(QUIET);
        Game g;
        try {
            g = LongPlaytest.probeTodayCity(GameFiles.scratch("sankeycheck-67"), null);
        } finally {
            System.setOut(real);
        }
        played67 = g;
        return List.of(g);
    }

    static Game played67;

    /** Whether section 6 played the city its months: section 7 then plays a few more, not all of them again. */
    static boolean sheetRan;

    /** Plays the sections' city a month, quietly. */
    static void play67(Game g) {
        PrintStream real = System.out;
        System.setOut(QUIET);
        try {
            LongPlaytest.probePlay(g, g.getMonth() + 1);
        } finally {
            System.setOut(real);
        }
    }

    static void bankSheet() throws Exception {
        out.println("--- 6. the bank's sheet (UX22, mockup 18): each band its row's figure by id, the bank its TOTAL ASSETS, the loans their gross, every node footed ---");
        Game g = played67 != null ? played67 : months67().get(0);
        Tally t = new Tally();
        List<String> rows = new ArrayList<>(), bank = new ArrayList<>(), loans = new ArrayList<>();
        int months = 0, flipped = 0, withYearAgo = 0;
        for (int m = 0; m < MONTHS_67; m++) {
            play67(g);
            SectorStatements.Table sheet = SectorStatements.bankSheet(g.getBank());
            for (boolean then : new boolean[] { false, true }) {
                if (then && !sheet.thenKnown()) continue;
                if (then) withYearAgo++;
                Sankey s = then ? BankSheetFlow.yearAgo(sheet) : BankSheetFlow.of(sheet);
                String what = "month " + g.getMonth() + (then ? " a year ago" : "");
                common(s, what + " sheet", t);
                months++;
                double below = sheetBands(s, sheet, then, what, rows);
                if (below > 0) flipped++;
                double assets = fig(sheet.row(SectorStatements.BS_ASSETS), then);
                if (Math.abs(s.in(BankSheetFlow.BANK) - (assets + below)) > CENT)
                    note(bank, what + ": the bank " + s.in(BankSheetFlow.BANK) + " vs TOTAL ASSETS " + assets + " + below nothing " + below);
                double gross = fig(sheet.row(SectorStatements.BS_GROSS), then), negLoans = 0;
                for (Sankey.Link l : s.links()) if (l.to().equals(BankSheetFlow.LOANS) && !l.from().equals(BankSheetFlow.BANK)
                        && !l.from().equals(BankSheetFlow.ALLOWANCE)) negLoans += l.amount();
                if (Math.abs(s.value(BankSheetFlow.LOANS) - (gross + negLoans)) > CENT)
                    note(loans, what + ": the loans " + s.value(BankSheetFlow.LOANS) + " vs gross " + gross);
            }
        }
        sheetRan = true;
        out.printf("the young town, %d sheets (%d of them a year ago), %d with a line below nothing%n", months, withYearAgo, flipped);
        check("fixture: the months drew sheets this month and a year ago", months > MONTHS_67 && withYearAgo > 0);
        t.reportLaws("the bank's sheet");
        check("every band is its row's figure, by the row's id: each line, the allowance's closing band, TOTAL EQUITY", rows.isEmpty(), rows);
        check("the bank's node is TOTAL ASSETS (and what a line below nothing drew on the other side)", bank.isEmpty(), bank);
        check("the loans' node is their gross", loans.isEmpty(), loans);
    }

    /** A row's figure, this month's or a year ago's. */
    static double fig(SectorStatements.Row r, boolean then) {
        return r == null ? Double.NaN : then ? r.then() : r.now();
    }

    static void note(List<String> list, String what) {
        if (list.size() < 6) list.add(what);
    }

    /**
     * Section 6's band law, restated from the statement: every line of the sheet's assets, loans and liabilities that is not nothing is one band
     * touching the node named by its id, carrying |its figure|; the allowance a closing band into the loans; TOTAL EQUITY one band into the bank
     * (or out of it, a hole). Returns what lines below nothing added to the bank's in-side: the assets below nothing and the liabilities' and
     * equity's that go out, which are drawn on the other side (TOTAL ASSETS + this is the bank's node).
     */
    static double sheetBands(Sankey s, SectorStatements.Table sheet, boolean then, String what, List<String> faults) {
        String section = "";
        boolean inLoans = false;
        double below = 0;
        for (SectorStatements.Row r : sheet.rows()) {
            String id = r.id();
            if (id.equals(SectorStatements.BS_ASSETS_HEAD)) section = "assets";
            if (id.equals(SectorStatements.BS_LOANS_HEAD)) inLoans = true;
            if (id.equals(SectorStatements.BS_GROSS)) inLoans = false;
            if (id.equals(SectorStatements.BS_LIABILITIES_HEAD)) section = "liabilities";
            if (id.equals(SectorStatements.BS_EQUITY_HEAD)) section = "equity";
            if (id.equals(SectorStatements.BS_MEMO_HEAD)) section = "memo";
            double v = fig(r, then);
            boolean equity = id.equals(SectorStatements.BS_EQUITY);
            if (!equity && (r.kind() != SectorStatements.Kind.LINE || section.equals("equity") || section.equals("memo") || section.isEmpty())) continue;
            if (!Double.isFinite(v) || v == 0) {
                for (Sankey.Link l : s.links()) if (l.from().equals(id) || l.to().equals(id)) note(faults, what + ": " + id + " at nothing has a band");
                continue;
            }
            double drawn = 0;
            String key = equity && v < 0 ? BankSheetFlow.EQUITY_HOLE : id;
            for (Sankey.Link l : s.links()) if (l.from().equals(key) || l.to().equals(key)) drawn += l.amount();
            boolean allowance = id.equals(BankSheetFlow.ALLOWANCE);
            if (allowance && s.sum(Sankey.Kind.CLOSING) < Math.abs(v) - CENT) note(faults, what + ": the allowance is not a closing band");
            if (Math.abs(drawn - Math.abs(v)) > CENT) note(faults, what + ": " + id + " drawn " + drawn + " vs its row " + v);
            if (v < 0 && !allowance && !inLoans) below += Math.abs(v);
        }
        return below;
    }

    static void tradeByPartner() throws Exception {
        out.println("--- 7. trade by partner (UX22, mockup 19): every ribbon a cell, each nation its year's value, the city footed by its closing band ---");
        Game g = played67 != null ? played67 : months67().get(0);
        Tally t = new Tally();
        List<String> cells = new ArrayList<>(), nations = new ArrayList<>(), city = new ArrayList<>(), month = new ArrayList<>();
        int years = 0, monthsDrawn = 0, namedRest = 0;
        for (int m = 0; m < (sheetRan ? 3 : MONTHS_67); m++) {
            play67(g);
            PartnerTrade.Snapshot snap = g.getPartnerTrade();
            if (snap == null) continue;
            for (boolean isMonth : new boolean[] { false, true }) {
                List<PartnerTrade.Cell> cs = isMonth ? snap.monthCells() : snap.yearCells();
                if (cs.isEmpty()) continue;
                Sankey s = isMonth ? TradeFlow.byPartnerMonth(snap) : TradeFlow.byPartner(snap);
                String what = "month " + g.getMonth() + (isMonth ? " the month" : " the year");
                common(s, what + " by partner", t);
                if (isMonth) monthsDrawn++; else years++;
                List<Good> namedIn = TradeFlow.named(cs, false), namedOut = TradeFlow.named(cs, true);
                if (s.node(TradeFlow.REST_IN) != null || s.node(TradeFlow.REST_OUT) != null) namedRest++;
                double[][] rest = new double[2][snap.nations() + 1];
                double sold = 0, bought = 0;
                for (PartnerTrade.Cell c : cs) {
                    sold += Math.max(0, c.valueOut());
                    bought += Math.max(0, c.valueIn());
                    if (c.valueIn() > 0) {
                        if (namedIn.contains(c.good())) ribbon(s, TradeFlow.from(c.nation()), TradeFlow.in(c.good()), c.valueIn(), what, cells);
                        else rest[0][c.nation()] += c.valueIn();
                    }
                    if (c.valueOut() > 0) {
                        if (namedOut.contains(c.good())) ribbon(s, TradeFlow.out(c.good()), TradeFlow.to(c.nation()), c.valueOut(), what, cells);
                        else rest[1][c.nation()] += c.valueOut();
                    }
                }
                for (int n = 1; n <= snap.nations(); n++) {
                    if (rest[0][n] > 0) ribbon(s, TradeFlow.from(n), TradeFlow.REST_IN, rest[0][n], what + " (the rest)", cells);
                    if (rest[1][n] > 0) ribbon(s, TradeFlow.REST_OUT, TradeFlow.to(n), rest[1][n], what + " (the rest)", cells);
                    double imp = isMonth ? snap.importValue()[n - 1] : snap.yearImportValue()[n - 1];
                    double exp = isMonth ? snap.exportValue()[n - 1] : snap.yearExportValue()[n - 1];
                    if (Math.abs(s.out(TradeFlow.from(n)) - imp) > CENT) note(nations, what + ": nation " + n + " bought from " + s.out(TradeFlow.from(n)) + " vs " + imp);
                    if (Math.abs(s.in(TradeFlow.to(n)) - exp) > CENT) note(nations, what + ": nation " + n + " sold to " + s.in(TradeFlow.to(n)) + " vs " + exp);
                }
                double closing = s.sum(Sankey.Kind.CLOSING);
                if (Math.abs(closing - Math.abs(sold - bought)) > CENT || Math.abs(s.in(TradeFlow.CITY) - s.out(TradeFlow.CITY)) > CENT
                        || Math.abs(s.in(TradeFlow.CITY) - Math.max(sold, bought)) > CENT)
                    note(isMonth ? month : city, what + ": the city in " + s.in(TradeFlow.CITY) + ", out " + s.out(TradeFlow.CITY) + ", closing " + closing
                            + " vs sold " + sold + " and bought " + bought);
            }
        }
        out.printf("%d years to date and %d months drawn by partner; %d with goods beyond the named%n", years, monthsDrawn, namedRest);
        check("fixture: the town traded with partners: years to date and months were drawn, some with goods beyond the named", years > 0 && monthsDrawn > 0 && namedRest > 0);
        t.reportLaws("trade by partner");
        check("every ribbon is a cell of PartnerTrade's (a named good's alone, the rest's summed by nation)", cells.isEmpty(), cells);
        check("each nation's node is its yearImportValue or yearExportValue (the month's: its month's value)", nations.isEmpty(), nations);
        check("the city foots with its closing band, sold past bought or bought past sold", city.isEmpty(), city);
        check("...and so does the month's, off PartnerTrade.monthCells()", month.isEmpty(), month);
    }

    /** One ribbon's law: the band between these two nodes carries this much. */
    static void ribbon(Sankey s, String from, String to, double amount, String what, List<String> faults) {
        double drawn = 0;
        for (Sankey.Link l : s.links()) if (l.from().equals(from) && l.to().equals(to)) drawn += l.amount();
        if (Math.abs(drawn - amount) > CENT) note(faults, what + ": " + from + " -> " + to + " drawn " + drawn + " vs " + amount);
    }

    /** One row's band: the links of this kind between the plant and the row's node (or its "back" node) carry |money|. */
    static void band(Sankey s, String key, String back, Sankey.Kind kind, double money, String what, Tally t) {
        double drawn = 0;
        for (Sankey.Link l : s.links()) {
            if (l.kind() != kind) continue;
            boolean mine = l.from().equals(key) || l.to().equals(key) || l.from().equals(back) || l.to().equals(back);
            boolean plant = l.from().equals(SectorFlow.PLANT) || l.to().equals(SectorFlow.PLANT);
            if (mine && plant) drawn += l.amount();
        }
        if (Math.abs(drawn - Math.abs(money)) > CENT) t.note(t.rows, what + ": " + drawn + " vs " + money);
    }

    /** The laws every Sankey drawn keeps: nothing refused, every node footed, to scale at both sizes, every tone a Palette colour. */
    static void common(Sankey s, String what, Tally t) {
        t.sankeys++;
        if (!s.refused().isEmpty()) t.note(t.refused, what + ": " + s.refused());
        if (!s.foot().isEmpty()) t.note(t.foot, what + ": " + s.foot());
        for (double w : new double[] { SankeyPane.PANEL, SankeyPane.WIDE }) {
            Sankey sized = s.withStyle(s.style().sizedAs(w == SankeyPane.WIDE ? Sankey.Style.WIDE : Sankey.Style.PANEL));
            Sankey.Layout L = sized.layout(w, sized.tallFor(SankeyPane.TALL));
            List<String> f = layoutFaults(sized, L);
            if (!f.isEmpty()) t.note(t.layout, what + " at " + w + ": " + f.get(0));
        }
        for (Sankey.Node n : s.nodes()) if (!SankeyPane.isTone(n.tone())) t.note(t.tones, what + ": " + n.key() + " " + n.tone());
    }

    /* =====================================================================
       6. THE BOOKS' MONEY (UX21)

       SectorStatements.sankey(): a business's month as four columns, every
       figure a row of its statements or of its flow (the differences, its
       profit, its loss, what it kept and what it drew from its cash, the
       Sankey's CLOSING bands). Held on every sector with a plant standing,
       each month the young town plays and the city of millions: nothing
       refused, every node footed, the revenue the statement's revenue line
       (with the refunded sales tax, the coupon on its dollars abroad and a
       cost paid back, which are bands into it and named), each cost its
       row, the profit the PROFIT line (the trading result: the lines outside
       it are sankeyFoot(), which is outsideTotal()), its owners the cash
       flow's two lines, and the layout to scale. A loss and a month that
       paid its owners past the profit must each occur: both sides of each
       closing.
       ===================================================================== */

    /** What section 6 found on one city, law by law. */
    static final class BooksTally {
        final Tally base = new Tally();
        /** Which sectors were seen, and which cost rows came out as money paid back (a positive row), by id. */
        final java.util.Set<String> sectors = new java.util.TreeSet<>();
        final java.util.Map<String, Integer> backRows = new java.util.TreeMap<>();
        int withPlant, seen, profits, losses, kept, drawn, overWithProfit, owners, refunds, finance, paidBack, outside, plain;
        final List<String> revenue = new ArrayList<>(), costs = new ArrayList<>(), split = new ArrayList<>(), profit = new ArrayList<>(),
                paid = new ArrayList<>(), closing = new ArrayList<>(), foot = new ArrayList<>(), flow = new ArrayList<>();

        void add(BooksTally o) {
            withPlant += o.withPlant; seen += o.seen; profits += o.profits; losses += o.losses; kept += o.kept; drawn += o.drawn; overWithProfit += o.overWithProfit;
            owners += o.owners; refunds += o.refunds; finance += o.finance; paidBack += o.paidBack; outside += o.outside; plain += o.plain;
        }

        void report(String where) {
            check(where + ": refused() is empty for every books' Sankey (" + seen + " sector-months)", base.refused.isEmpty(), base.refused);
            check(where + ": foot() is empty: every node's ins and outs foot within a cent", base.foot.isEmpty(), base.foot);
            check(where + ": every node's box is as tall as its bands' thicknesses, to a px, at the panel's width and Wide's", base.layout.isEmpty(), base.layout);
            check(where + ": every tone is a Palette colour", base.tones.isEmpty(), base.tones);
            check(where + ": every sector with a plant standing had its month's books, and so a Sankey (" + withPlant + " of them, " + seen + " drawn)", withPlant == seen);
            check(where + ": the Out rows foot to the statement's revenue line, the In rows to its cost of sales line", flow.isEmpty(), flow);
            check(where + ": the revenue node is the revenue line (and the refunded sales tax, the coupon abroad and a cost paid back, bands into it)",
                    revenue.isEmpty(), revenue);
            check(where + ": each cost node is its row of the income statement", costs.isEmpty(), costs);
            check(where + ": the cost of sales is split by the flow's In rows: abroad and the town's sellers sum to the row", split.isEmpty(), split);
            check(where + ": the profit node is the PROFIT line (a loss is the loss node's band, its figure); outside it lies sankeyFoot(), outsideTotal()",
                    profit.isEmpty() && foot.isEmpty(), profit.isEmpty() ? foot : profit);
            check(where + ": its owners are the cash flow's DIVIDENDS and BOUGHT_BACK", paid.isEmpty(), paid);
            check(where + ": what it kept is the profit less what it paid its owners, and where it paid more, drawn from its cash is the rest", closing.isEmpty(), closing);
        }
    }

    /** The books' Sankey of every sector with a plant on this month, held to the statements. */
    static void booksOf(Game g, BooksTally t) {
        SectorBooks books = g.getSectorBooks();
        for (Sector sec : g.getSectors().all()) {
            SectorBooks.SectorMonth now = books.get(sec), then = books.previous(sec);
            if (sec.buildingsStanding() > 0) t.withPlant++;
            if (now.isEmpty() || sec.buildingsStanding() <= 0) continue;
            SectorFlow.Flow flow = SectorFlow.of(g, sec);
            SectorStatements.Format fmt = sec.statementFormat();
            SectorBooks.Debt debt = books.debt(sec.key());
            Sankey s = SectorStatements.sankey(fmt, now, then, debt, flow);
            SectorStatements.Table inc = SectorStatements.income(fmt, now, then, debt), cash = SectorStatements.cashFlow(now, then);
            String m = "month " + g.getMonth() + " " + sec.key();
            t.seen++;
            t.sectors.add(sec.key());
            common(s, m, t.base);

            // The flow's rows are the statement's lines.
            double revenueRow = inc.now(SectorStatements.REVENUE), inputsRow = -inc.now(SectorStatements.INPUTS);
            if (Math.abs(flow.revenueMoney() - revenueRow) > CENT) t.base.note(t.flow, m + ": Out rows " + flow.revenueMoney() + " vs revenue " + revenueRow);
            if (Math.abs(flow.inputsMoney() - inputsRow) > CENT) t.base.note(t.flow, m + ": In rows " + flow.inputsMoney() + " vs cost of sales " + inputsRow);

            // The revenue: the revenue line, and the rows of the statement that are money in (a refunded sales tax, the coupon abroad, a cost paid back) and a sale paid back, which is out.
            double negSales = 0, extras = 0;
            for (SectorFlow.Out o : flow.outputs()) {
                double back = -Math.min(0, o.moneyHome()) - Math.min(0, o.moneyAbroad());
                negSales += back;
                if (back > 0) t.backRows.merge("sale " + sec.key() + " / " + o.name(), 1, Integer::sum);
            }
            for (String id : SectorStatements.BOOKS_COST_ROWS) {
                double v = inc.now(id);
                if (v > 0) {
                    extras += v;
                    t.backRows.merge(id, 1, Integer::sum);
                }
            }
            double finance = inc.now(SectorStatements.FOREIGN_INCOME);
            if (finance > 0) extras += finance;
            double into = 0;
            for (Sankey.Link l : s.links()) if (l.to().equals(SectorStatements.BOOKS_REVENUE) && l.kind() != Sankey.Kind.CLOSING) into += l.amount();
            double want = revenueRow + negSales + extras;
            if (Math.abs(into - want) > CENT) t.base.note(t.revenue, m + ": into the revenue " + into + " vs revenue line " + revenueRow + " + extras " + extras + " + paid back " + negSales);
            if (inc.now(SectorStatements.SALES_TAX) > 0) t.refunds++;
            if (finance > 0) t.finance++;
            if (negSales > CENT || extras - Math.max(0, inc.now(SectorStatements.SALES_TAX)) - Math.max(0, finance) > CENT) t.paidBack++;
            if (extras == 0 && negSales == 0) t.plain++;

            // Each cost its row.
            for (String id : SectorStatements.BOOKS_COST_ROWS) {
                SectorStatements.Row r = inc.row(id);
                double cost = r != null && r.shown() && r.now() < 0 ? -r.now() : 0;
                double drawn = s.in(SectorStatements.BOOKS_COST + id);
                if (Math.abs(drawn - cost) > CENT) t.base.note(t.costs, m + " " + id + ": node " + drawn + " vs row " + cost);
            }
            double sellers = s.in(SectorStatements.WHO_ABROAD) + s.in(SectorStatements.WHO_SELLERS);
            if (Math.abs(sellers - Math.max(0, inputsRow)) > CENT) t.base.note(t.split, m + ": abroad and sellers " + sellers + " vs cost of sales " + inputsRow);
            double abroadIn = 0, homeIn = 0;
            for (SectorFlow.In i : flow.inputs()) {
                abroadIn += i.moneyAbroad();
                homeIn += i.moneyHome();
            }
            if (Math.abs(s.in(SectorStatements.WHO_ABROAD) - Math.max(0, abroadIn)) > CENT || Math.abs(s.in(SectorStatements.WHO_SELLERS) - Math.max(0, homeIn)) > CENT) {
                t.base.note(t.split, m + ": abroad " + s.in(SectorStatements.WHO_ABROAD) + " vs " + abroadIn + ", sellers " + s.in(SectorStatements.WHO_SELLERS) + " vs " + homeIn);
            }

            // The profit, the trading result; the loss in its stead; what lies outside it.
            double result = inc.now(SectorStatements.PROFIT);
            double made = Math.max(0, result), lost = Math.max(0, -result);
            if (Math.abs(s.in(SectorStatements.BOOKS_PROFIT) - made) > CENT) t.base.note(t.profit, m + ": profit node " + s.in(SectorStatements.BOOKS_PROFIT) + " vs PROFIT " + result);
            if (Math.abs(s.out(SectorStatements.BOOKS_LOSS) - lost) > CENT) t.base.note(t.profit, m + ": loss node " + s.out(SectorStatements.BOOKS_LOSS) + " vs PROFIT " + result);
            double outside = SectorStatements.sankeyFoot(inc);
            if (Math.abs(outside - SectorStatements.outsideTotal(now)) > CENT) t.base.note(t.foot, m + ": sankeyFoot " + outside + " vs outsideTotal " + SectorStatements.outsideTotal(now));
            if (Math.abs(outside) > CENT) t.outside++;

            // Its owners, and what is left of the profit or taken from the cash.
            double paid = -(cash.now(SectorStatements.DIVIDENDS) + cash.now(SectorStatements.BOUGHT_BACK));
            if (Math.abs(s.in(SectorStatements.BOOKS_OWNERS) - Math.max(0, paid)) > CENT) t.base.note(t.paid, m + ": owners " + s.in(SectorStatements.BOOKS_OWNERS) + " vs " + paid);
            double keptWant = Math.max(0, made - Math.max(0, paid)), drawnWant = Math.max(0, Math.max(0, paid) - made);
            if (Math.abs(s.in(SectorStatements.BOOKS_KEPT) - keptWant) > CENT) t.base.note(t.closing, m + ": kept " + s.in(SectorStatements.BOOKS_KEPT) + " vs " + keptWant);
            if (Math.abs(s.out(SectorStatements.BOOKS_DRAWN) - drawnWant) > CENT) t.base.note(t.closing, m + ": drawn " + s.out(SectorStatements.BOOKS_DRAWN) + " vs " + drawnWant);
            if (made > CENT) t.profits++;
            if (lost > CENT) t.losses++;
            if (keptWant > CENT) t.kept++;
            if (drawnWant > CENT) t.drawn++;
            if (drawnWant > CENT && made > CENT) t.overWithProfit++;
            if (paid > CENT) t.owners++;
        }
    }

    static void booksCounts(String where, BooksTally t) {
        out.printf("%s: %d sector-months with a plant, %d of them with books and a Sankey, %d with a profit and %d with a loss, %d that kept something and %d that drew from their cash (%d of them with a profit made), %d paying owners;"
                        + " %d with a sales tax refunded, %d with a coupon abroad, %d with a cost paid back, %d with lines outside the trading result, %d plain (revenue line only into the revenue)%n",
                where, t.withPlant, t.seen, t.profits, t.losses, t.kept, t.drawn, t.overWithProfit, t.owners, t.refunds, t.finance, t.paidBack, t.outside, t.plain);
        out.println("    sectors seen: " + t.sectors + "; statement rows that came out as money in (a refund or a cost paid back), by months: " + t.backRows);
    }

    static void books() throws Exception {
        out.println("--- 8. the books' money (UX21): every sector with a plant, on both cities ---");
        GameFiles files = GameFiles.scratch("sankeybooks");
        PrintStream real = System.out;
        System.setOut(QUIET);
        Game g;
        try {
            g = LongPlaytest.probeTodayCity(files, null);
        } finally {
            System.setOut(real);
        }
        BooksTally young = new BooksTally();
        int start = g.getMonth();
        while (g.getMonth() < start + MONTHS) {
            System.setOut(QUIET);
            try {
                LongPlaytest.probePlay(g, g.getMonth() + 1);
            } finally {
                System.setOut(real);
            }
            booksOf(g, young);
        }
        booksCounts("the young town, months " + (start + 1) + " to " + g.getMonth(), young);
        young.report("the young town, every month");

        // The city of millions, as section 3 makes it.
        System.setOut(QUIET);
        try {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
            LongPlaytest.probePlay(g, g.getMonth() + 1);
        } finally {
            System.setOut(real);
        }
        BooksTally big = new BooksTally();
        booksOf(g, big);
        booksCounts("the city of millions at month " + g.getMonth(), big);
        big.report("the city of millions");

        BooksTally all = new BooksTally();
        all.add(young);
        all.add(big);
        check("over the run, both sides of the profit's closing occur: a month with a profit (" + all.profits + ") and a loss (" + all.losses + ")",
                all.profits > 0 && all.losses > 0);
        check("...and of what it kept: a month that kept some of its profit (" + all.kept + ") and one that paid its owners past it, drawn from its cash (" + all.drawn + ")",
                all.kept > 0 && all.drawn > 0);
    }
}
