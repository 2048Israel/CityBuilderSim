package ham.citybuildersim;

import ham.citybuildersim.ui.KeptBench;
import ham.citybuildersim.ui.Money;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Labeled;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Tooltip;
import javafx.scene.text.Text;

/**
 * The words of every page, read off the nodes, in a city whose money is written after the figure (FM1). Not part of the game.
 *
 * WHY THIS EXISTS. Jerus, 2026-11-02: the "$" was a literal in a hundred places, so a money with another sign ("2.6M kr") was
 * right on the screens that asked the money for its sign and wrong on every one that typed the character. MoneySignCheck holds
 * the writer; this holds the screens. It draws every page ui/KeptBench can draw - the rail's tabs and their pages, People, City
 * History, the header, the rail and the three panels - for a city founded with the Krona (KRO, "kr", after the figure), reads every
 * word off every node (a label's text and its graphic's, a text, a field's text and prompt, a tooltip, a tab, a choice) and says
 * which of them still hold a "$" that is not the mark of a foreign money. What a canvas draws is not a node and is not read.
 *
 * What it proves, a section each; every one a fixture that causes the condition:
 *
 *   1. The fixture: the same pages of a "$" city show "$", and the Krona's show " kr" - a page that draws nothing would pass
 *      section 2 without having been looked at.
 *   2. On the Krona's city no string holds a "$" except inside a foreign mark (US$, C$, A$: ForeignAccounts.MONEY_MARK, and
 *      Currency.FOREIGN_SYMBOL). Each string is printed once, with the page it was first read on, as one FAIL line.
 *   3. HS3's household page names both adult stages and their own ledgers, two former tiers and an owner family; caused estates,
 *      actual profitable fills and dividends show the public model's figures, kept equal to built new and through a real redraw.
 *
 *   5. One way on every page (UX8): the city's sign is the one its figures carry, never the qualified one ("D$"); the minus is
 *      before the sign; no figure is longer than its unit needs ("$14,155,161.0k") nor in a unit past T, and what is written
 *      with every dollar from $10,000 to $1M is the price of one thing (pricesOfOne()) and no total; and the dollar's sign,
 *      "US$", is on the pages where two moneys meet (MEETS) and on no other.
 *
 *   6. Build's automatic order, the land office receipt and retained demolition proceeds read in the new unit after reform.
 *   7. A refused fitting on Investors keeps its treasury balance and fitting price in the new unit after reform.
 *   8. The money dials step in the new unit after each currency reform.
 *   9. The household books and Trade keep their small local-money details visible through a currency reform.
 *
 * The city is the playtest's village founded by hand with the money (LongPlaytest.founding() and its first builds) and played
 * MONTHS months, no more: the pages need figures, not a history.
 */
public class MoneyWordsCheck {

    private static int fails, checks;

    static void check(String label, boolean ok) { check(label, ok, null); }

    static void check(String label, boolean ok, String detail) {
        checks++;
        System.out.println((ok ? "  ok   " : "  FAIL ") + label + (detail == null || detail.isEmpty() ? "" : " - " + detail));
        if (!ok) fails++;
    }

    /** The months the two cities are played to before their pages are drawn: enough for a bank, a ledger and a trade, and for the pages to hold figures. */
    static final int MONTHS = 24;

    /** The fewest distinct strings holding a city's own sign that its pages must show for the fixture to count as drawn: a page that drew nothing would pass section 2 unread. */
    static final int AT_LEAST = 500;

    /** The most offending strings section 2 prints, each as a FAIL line; the rest are only counted. */
    static final int PRINTED = 60;

    /** How much of an offending string is printed round the "$": a window, so a long paragraph still says where. */
    static final int AROUND = 70;

    private static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    static <T> T fx(Callable<T> c) throws Exception {
        FutureTask<T> t = new FutureTask<>(c);
        Platform.runLater(t);
        return t.get(10, TimeUnit.MINUTES);
    }

    /** The Krona: the money of section 2's city, written "2.6M kr". */
    static Currency krona() { return Currency.typed("Krona", "KRO", "kr", true); }

    /** The playtest's village founded with `money` (the founding's own when null), its first builds and months played, the game's narration off. */
    static Game city(String label, Currency money) {
        PrintStream realOut = System.out, savedReport = LongPlaytest.out;
        LongPlaytest.out = QUIET;
        System.setOut(QUIET);
        try {
            LongPlaytest.resetTheFloat();
            Founding f = LongPlaytest.founding();
            Game g = new Game(GameFiles.scratch(label), money == null ? f : f.withCurrency(money));
            g.run();
            LongPlaytest.childcareWhenNeeded(g);
            g.getCityMap();
            LongPlaytest.seedMarket(g, 0);
            LongPlaytest.villageBuild(g, "House", 40);
            LongPlaytest.villageBuild(g, "Convenience Store", 3);
            LongPlaytest.villageBuild(g, "Mixed Farm", 2);
            LongPlaytest.run(g, 6);
            LongPlaytest.ensureSchools(g);
            LongPlaytest.probePlay(g, MONTHS);
            return g;
        } finally {
            LongPlaytest.out = savedReport;
            System.setOut(realOut);
        }
    }

    /* ------------------------------------------------------------ reading the words */

    /** Every word on a node and under it: a label's text and graphic, a text, a field's text and prompt, a tooltip, a tab, a choice. */
    static void words(Node n, Set<String> out, Map<Node, Boolean> seen) {
        if (n == null || seen.put(n, Boolean.TRUE) != null) return;
        if (KeptBench.tooltipOf(n) instanceof Tooltip tip) add(out, tip.getText());
        if (n instanceof Labeled l) {
            add(out, l.getText());
            words(l.getGraphic(), out, seen);
        }
        if (n instanceof Text t) add(out, t.getText());
        if (n instanceof TextInputControl c) {
            add(out, c.getText());
            add(out, c.getPromptText());
        }
        if (n instanceof Control c && c.getTooltip() != null) add(out, c.getTooltip().getText());
        if (n instanceof ComboBox<?> c) {
            add(out, c.getPromptText());
            for (Object o : c.getItems()) if (o != null) add(out, o.toString());
        }
        if (n instanceof ChoiceBox<?> c) for (Object o : c.getItems()) if (o != null) add(out, o.toString());
        if (n instanceof MenuButton m) for (MenuItem item : m.getItems()) add(out, item.getText());
        if (n instanceof TabPane tabs) {
            for (Tab tab : tabs.getTabs()) {
                add(out, tab.getText());
                words(tab.getContent(), out, seen);
            }
        }
        if (n instanceof ScrollPane s) words(s.getContent(), out, seen);
        if (n instanceof TitledPane p) words(p.getContent(), out, seen);
        if (n instanceof Parent p) for (Node k : new ArrayList<>(p.getChildrenUnmodifiable())) words(k, out, seen);
    }

    private static void add(Set<String> out, String s) {
        if (s != null && !s.isBlank()) out.add(s);
    }

    /** A page: the name the lines call it, and how it is drawn - the nodes it left on the bench. */
    record Named(String name, Callable<List<Node>> draw) { }

    /** One of KeptBench's pages, on the page it opens on and drawn from nothing kept: what `after` sets, then the nodes. */
    static Named page(KeptBench bench, String name, KeptBench.Page p, Runnable after) {
        return new Named(name, () -> {
            bench.home(p);
            if (after != null) after.run();
            bench.drawKept(p);
            return bench.pageTop();
        });
    }

    /** Every page KeptBench can draw, for the city it is built on. */
    static List<Named> pages(Game g, KeptBench bench) {
        List<Named> out = new ArrayList<>();
        out.add(new Named("People", () -> { bench.drawKept(); return bench.pageTop(); }));
        out.add(new Named("City History", () -> { bench.drawHistoryKept(); return bench.pageTop(); }));
        out.add(new Named("the header and the rail", () -> { bench.drawChromeKept(); return bench.chromeTops(); }));
        out.add(new Named("the city and construction panels", () -> { bench.drawPanelsKept(); return bench.panelTops(); }));
        for (String p : new String[]{"Roads", "Transit", "Freight", "Ports"}) {
            out.add(page(bench, "Infrastructure, " + p, bench.infrastructure(), () -> bench.infraOpen(p, "All")));
        }
        for (String[] ap : KeptBench.servicesPages()) {
            out.add(page(bench, "Services, " + ap[0] + ", " + ap[1], bench.services(), () -> bench.servicesOpen(ap[0], ap[1])));
        }
        out.add(page(bench, "the land office", bench.land(), null));
        for (String p : KeptBench.buildPages()) out.add(page(bench, "Build, " + p, bench.build("Build, " + p, p, Map.of()), null));
        for (String tab : new String[]{"Sites", "Timeline", "Demolish"}) out.add(page(bench, "Construction, " + tab, bench.construction(tab), null));
        out.add(page(bench, "the Bank Overview", bench.bank(), null));
        for (String p : KeptBench.bankPages()) {
            out.add(page(bench, "the Bank, " + p, bench.bank("the Bank, " + p, "pages", p, false), null));
            if (p.equals("Its books")) {
                out.add(page(bench, "the Bank, " + p + " as a statement", bench.bank("the Bank, " + p + " as a statement", "pages", p, true), null));
            }
        }
        out.add(page(bench, "the Finances hub", bench.finances(), null));
        for (String area : KeptBench.financeAreas()) {
            for (String p : KeptBench.financePages(area)) {
                out.add(page(bench, "Finances, " + area + ", " + p, bench.finances("Finances, " + area + ", " + p, area, p), null));
            }
        }
        out.add(page(bench, "the Sectors list", bench.sectors(), null));
        List<String> keys = new ArrayList<>();
        keys.add(Sectors.RETAIL);
        for (Sector s : g.getSectors().all()) if (keys.size() < 3 && !keys.contains(s.key())) keys.add(s.key());
        for (String key : keys) {
            for (String p : KeptBench.sectorPages()) {
                out.add(page(bench, "Sectors, " + key + ", " + p, bench.sectors("Sectors, " + key + ", " + p, key, p, false), null));
                // UX21: the old Income, Balance sheet and Cash & debt tables are The books' Statement now, behind its switch, as the Bank's are.
                if (p.equals("The books")) {
                    out.add(page(bench, "Sectors, " + key + ", " + p + " as a statement", bench.sectors("Sectors, " + key + ", " + p + " as a statement", key, p, true), null));
                }
            }
        }
        for (String p : KeptBench.tradePages()) out.add(page(bench, "Trade, " + p, bench.trade("Trade, " + p, p), null));
        for (String p : KeptBench.governmentPages()) out.add(page(bench, "Government, " + p, bench.government("Government, " + p, p), null));
        out.add(page(bench, "the Policy hub", bench.policy(), null));
        for (String[] ap : KeptBench.policyPages()) {
            out.add(page(bench, "Policy, " + ap[0] + ", " + ap[1], bench.policy("Policy, " + ap[0] + ", " + ap[1], ap[0], ap[1]), null));
        }
        return out;
    }

    /** What a city's pages say, page by page: each page once, the strings in the order they were read; a page that cannot be drawn is told on its own line. */
    static Map<String, Set<String>> read(Game g, String label) throws Exception {
        Map<String, Set<String>> said = new LinkedHashMap<>();
        fx(() -> { Currency.use(g.getCurrency()); return null; });
        KeptBench bench = fx(() -> new KeptBench(g));
        for (Named p : fx(() -> pages(g, bench))) {
            try {
                Set<String> words = fx(() -> {
                    Currency.use(g.getCurrency());
                    Set<String> out = new LinkedHashSet<>();
                    Map<Node, Boolean> seen = new IdentityHashMap<>();
                    for (Node n : p.draw().call()) words(n, out, seen);
                    return out;
                });
                said.put(p.name(), words);
            } catch (Exception e) {
                Throwable why = e.getCause() != null ? e.getCause() : e;
                check(label + ": " + p.name() + " can be drawn", false, why.toString());
            }
        }
        return said;
    }

    /** The distinct strings of every page. */
    static Set<String> distinct(Map<String, Set<String>> said) {
        Set<String> all = new LinkedHashSet<>();
        for (Set<String> s : said.values()) all.addAll(s);
        return all;
    }

    /** The foreign moneys' marks that hold a "$": the one a vault's figures are written with, and ForeignAccounts' others. */
    static List<String> foreignMarks() {
        List<String> marks = new ArrayList<>();
        marks.add(Currency.FOREIGN_SYMBOL);
        for (String m : ForeignAccounts.MONEY_MARK) if (m.contains("$") && !marks.contains(m.trim())) marks.add(m.trim());
        return marks;
    }

    /** Where in the string a "$" is that is not inside a foreign mark, or -1. */
    static int stray(String s, List<String> marks) {
        for (int at = s.indexOf('$'); at >= 0; at = s.indexOf('$', at + 1)) {
            boolean marked = false;
            for (String m : marks) {
                int k = m.indexOf('$');
                if (at - k >= 0 && s.startsWith(m, at - k)) marked = true;
            }
            if (!marked) return at;
        }
        return -1;
    }

    /** A string for a line: where the stray sign is, a window of it, its newlines shown. */
    static String showing(String s, int at) {
        int from = Math.max(0, at - AROUND), to = Math.min(s.length(), at + AROUND);
        return (from > 0 ? "..." : "") + s.substring(from, to).replace("\n", "\\n") + (to < s.length() ? "..." : "");
    }

    public static void main(String[] args) {
        System.out.println("=== MoneyWordsCheck: every word of every page, in a city whose money is written \"2.6M kr\" (FM1) ===");
        long started = System.currentTimeMillis();
        int exit = 1;
        try {
            sourceRules();
            String down = KeptCheck.startJavaFx();
            if (down != null) {
                System.out.println("skipped: the JavaFX toolkit cannot start here (" + down + "); the pages need it to be drawn");
                exit = Math.min(fails, 100);
            } else {
                run();
                System.out.printf("%n%d assertions, %d failed, %.1f s%n", checks, fails, (System.currentTimeMillis() - started) / 1000.0);
                exit = Math.min(fails, 100);
            }
        } catch (Exception | Error e) {
            e.printStackTrace();
        } finally {
            Currency.use(Currency.DANZIK);
        }
        System.exit(exit);
    }

    private static void sourceRules() throws java.io.IOException {
        var findings = MoneyRules.production();
        for (var rule : MoneyRules.Rule.values()) {
            var failures = findings.stream().filter(finding -> finding.rule() == rule).toList();
            check("money source rule " + rule, failures.isEmpty(), failures.isEmpty() ? null : failures.toString());
        }

        sourceMutation(MoneyRules.Rule.FORMAT, true, "String draw(double cash) { return Money.write(Long.toString((long) cash)); }");
        sourceMutation(MoneyRules.Rule.FORMAT, true, "String draw(double cost) { return Currency.writing().write(String.format(\"%.0f\", cost)); }");
        sourceMutation(MoneyRules.Rule.FORMAT, true, "String draw(double invoice) { return String.format(\"%,.0f\", toDollars(invoice)); }");
        sourceMutation(MoneyRules.Rule.FORMAT, true, "String draw(double cash) { return \"$\" + cash; }");
        var preRounded = MoneyRules.mutation("String draw(double invoice) { return Money.money(Math.round(invoice)); }", true);
        check("formatting and rounding rules both reject an invoice rounded before display",
                preRounded.stream().anyMatch(f -> f.rule() == MoneyRules.Rule.FORMAT)
                && preRounded.stream().anyMatch(f -> f.rule() == MoneyRules.Rule.STEP_OR_FLOOR), preRounded.toString());
        sourceMutation(MoneyRules.Rule.STEP_OR_FLOOR, true, "Object grid() { return Ladder.of(0, 100, 10); }");
        sourceMutation(MoneyRules.Rule.STEP_OR_FLOOR, true, "Object grid(double cash) { return new javafx.scene.control.Slider(0, 1000, cash); }");
        sourceMutation(MoneyRules.Rule.STEP_OR_FLOOR, true, "Object grid(double cash) { return Ladder.dimensionless(0, cash, 1); }");
        sourceMutation(MoneyRules.Rule.STEP_OR_FLOOR, true, "Object steps(double cash) { return MagnitudeSteps.money(cash, 1000); }");
        sourceMutation(MoneyRules.Rule.STEP_OR_FLOOR, true, "Object steps(double cash) { return MagnitudeSteps.count(cash); }");
        sourceMutation(MoneyRules.Rule.STEP_OR_FLOOR, true, "double buybackPreset(double face) { return Math.round(face * 1000) / 1000.0; }");
        sourceMutation(MoneyRules.Rule.STEP_OR_FLOOR, false, "static final double MINIMUM_ISSUE_FLOOR = 50; double issue() { return MINIMUM_ISSUE_FLOOR; }");
        sourceMutation(MoneyRules.Rule.TOLERANCE, false, "boolean affordable(double cash, double invoice) { return cash + 1e-9 >= invoice; }");
        sourceMutation(MoneyRules.Rule.TOLERANCE, false, "static final double EPS = 1e-9; boolean covers(double paid, double face) { return face - paid < EPS; }");
        sourceMutation(MoneyRules.Rule.TOLERANCE, false, "boolean whole(double taken, double principal) { return taken >= principal - 1e-9 * Math.max(1, principal); }");
        sourceMutation(MoneyRules.Rule.TOLERANCE, false, """
                static final double SHORTFALL_DUST = 1e-9;
                boolean funds(double shortfall, double invoice) { return shortfall > SHORTFALL_DUST * Math.max(1, invoice); }
                """);
        sourceMutation(MoneyRules.Rule.STEP_OR_FLOOR, false,
                "double domesticProceeds(double proceeds) { return cents(proceeds); }");
        sourceMutation(MoneyRules.Rule.TOLERANCE, false,
                "double budget(Game game) { return Math.max(1, CityNeeds.taxRaised(game)); }");
        sourceMutation(MoneyRules.Rule.TOLERANCE, true,
                "boolean nothing(double dollars) { return Math.abs(dollars) < .5; }");
        sourceMutation(MoneyRules.Rule.TOLERANCE, false, """
                static class Cutoff { static final double PENNY = .01 / 2; }
                boolean worthKeeping(Home home) {
                    double x = home.getCapitalGains();
                    return x >= Cutoff.PENNY;
                }
                """);
        sourceMutation(MoneyRules.Rule.TOLERANCE, false,
                "double pay(double rent) { double extra = .25; return rent + extra; }");
        sourceMutation(MoneyRules.Rule.STEP_OR_FLOOR, false, """
                double settle(Shop shop) {
                    final double ticks = 100;
                    double x = shop.sales();
                    return Math.round(x * ticks) / ticks;
                }
                """);
        sourceMutation(MoneyRules.Rule.TOLERANCE, true,
                "double low(Home home) { return Math.clamp(home.housingCost(), 0, 5); }");
        sourceMutation(MoneyRules.Rule.TOLERANCE, false,
                "boolean paid(double pay) { final double dust; dust = .2; return pay > dust; }");
        sourceMutation(MoneyRules.Rule.TOLERANCE, false,
                "boolean due(Bank bank) { return bank.thisMonth(Bank.Line.PAPER_GAINS) > .05; }");
        sourceMutation(MoneyRules.Rule.TOLERANCE, true,
                "boolean paid(double amount) { return Math.abs(amount) < .005; }");
        check("the source rules allow money formatting, foreign figures, ratios, and typed steps",
                MoneyRules.mutation("""
                        String local(double cash) { return MoneyText.write(MoneyText.input(cash)); }
                        String fx(double rate) { return Money.write(fxRate(rate)); }
                        String foreign(double usd) { return String.format("US$%.2f", usd); }
                        String ratio(double rate) { return String.format("%.2f%%", rate); }
                        Object count(long parcels) { return MagnitudeSteps.count(parcels); }
                        Object steps(double cash, Denomination unit) { return MagnitudeSteps.money(cash, 1000, unit); }
                        """, true).isEmpty());
        var allowed = MoneyRules.mutation("""
                static final double MINIMUM_ISSUE_FLOOR = 50;
                double floor(Denomination unit) { return unit.money(MINIMUM_ISSUE_FLOOR); }
                boolean paid(double cash, double face) { return cash >= face * (1 - 1e-9); }
                boolean funds(double shortfall, double invoice, Denomination unit) {
                    return shortfall > 1e-9 * Math.max(unit.money(1), invoice);
                }
                boolean fraction(double cash, double revenue) { return cash / revenue < .5; }
                boolean foreign(double worldPrice) { return worldPrice < .5; }
                boolean shares(double salesShare) { return salesShare < .5; }
                boolean count(int deposits) { return deposits < 2; }
                double round(double proceeds, Denomination denomination) {
                    double step = denomination.money(.5);
                    return Math.round(proceeds / step) * step;
                }
                double rebased(double proceeds, Denomination denomination) {
                    return denomination.money(cents(proceeds * denomination.getUnit()));
                }
                boolean tonnes(Band b, double want) { return Math.abs(b.amount() - want) <= 1e-9 * Math.max(1, want); }
                """, false);
        check("the source rules allow scaled floors and relative cash tolerances", allowed.isEmpty(), allowed.toString());
    }

    private static void sourceMutation(MoneyRules.Rule rule, boolean ui, String member) throws java.io.IOException {
        var findings = MoneyRules.mutation(member, ui);
        check("source rule " + rule + " rejects " + member,
                !findings.isEmpty() && findings.stream().allMatch(finding -> finding.rule() == rule), findings.toString());
    }

    static void run() throws Exception {
        Currency kr = krona();
        Game dollars = fx(() -> city("moneywordscheck-dollars", null));
        Game krona = fx(() -> city("moneywordscheck-krona", kr));
        System.out.printf("two cities played to month %d and %d: %s and %s%n", dollars.getMonth(), krona.getMonth(),
                dollars.getCurrency().describe(), krona.getCurrency().describe());

        Map<String, Set<String>> dollarPages = read(dollars, "the \"$\" city");
        Map<String, Set<String>> kronaPages = read(krona, "the Krona's city");

        /* ---------------------------------------------------------------- 1 */
        System.out.println("\n--- 1. the fixture: the same pages show the money's sign in each ---");
        Set<String> dollarStrings = distinct(dollarPages), kronaStrings = distinct(kronaPages);
        long dollarHolding = dollarStrings.stream().filter(s -> s.contains("$")).count();
        long kronaHolding = kronaStrings.stream().filter(s -> s.contains(" kr")).count();
        System.out.printf("  %d pages drawn for each; %,d distinct strings in the \"$\" city's, %,d in the Krona's%n",
                dollarPages.size(), dollarStrings.size(), kronaStrings.size());
        System.out.printf("  %,d strings of the \"$\" city's pages hold a \"$\"; %,d of the Krona's hold \" kr\"%n", dollarHolding, kronaHolding);
        check("the Krona's money is the one founded: written after the figure, \"kr\"", kr != null && krona.getCurrency().equals(kr) && kr.signAfter());
        check("both cities drew the same pages", dollarPages.keySet().equals(kronaPages.keySet()), dollarPages.size() + " and " + kronaPages.size());
        check("the \"$\" city's pages show \"$\" (at least " + AT_LEAST + " strings)", dollarHolding >= AT_LEAST, String.valueOf(dollarHolding));
        check("the Krona's pages show \" kr\" (at least " + AT_LEAST + " strings)", kronaHolding >= AT_LEAST, String.valueOf(kronaHolding));

        /* ---------------------------------------------------------------- 2 */
        System.out.println("\n--- 2. on the Krona's pages no string holds a \"$\" outside a foreign mark ---");
        List<String> marks = foreignMarks();
        System.out.println("  foreign marks: " + marks);
        Set<String> printed = new LinkedHashSet<>();
        int offending = 0;
        for (Map.Entry<String, Set<String>> page : kronaPages.entrySet()) {
            for (String s : page.getValue()) {
                int at = stray(s, marks);
                if (at < 0 || !printed.add(s)) continue;
                offending++;
                checks++;
                fails++;
                if (offending <= PRINTED) System.out.println("  FAIL " + page.getKey() + ": \"" + showing(s, at) + "\"");
            }
        }
        if (offending > PRINTED) System.out.println("  ... and " + (offending - PRINTED) + " more not printed");
        if (offending > 0) System.out.println("  " + offending + " strings of the Krona's pages hold a \"$\" that is not a foreign mark's");
        else check("no string of any page holds a \"$\" that is not a foreign mark's", true);
        fx(() -> { householdMoney(); return null; });
        buildersShortTyped();
        oneWay(dollars, dollarPages, krona, kronaPages);
        fx(() -> { autoLandMoney(dollars); return null; });
        fx(() -> {
            Currency was = Currency.writing();
            try {
                fittingMoney();
            } finally {
                Currency.use(was);
            }
            return null;
        });
        ReformDials.run();
        fx(() -> { reformedDetails(krona); return null; });
    }

    /**
     * The pages on which a foreign sign may stand, by how their names start: what the city sells and buys abroad and for how
     * much, the rate, the reserves, what it owes abroad, the ground bought with it (Build's "Buy the best" among them), and the
     * header's output in real US$, to compare with the nations. Everywhere else the only money is the city's.
     */
    static final String[] MEETS = {"Trade, ", "the land office", "Build, ", "Finances, ", "Policy, Money", "the header and the rail"};

    /** 5. One way on every page, in each city. */
    static void oneWay(Game dollars, Map<String, Set<String>> dollarPages, Game krona, Map<String, Set<String>> kronaPages) {
        System.out.println("\n--- 5. one way on every page: the city's one sign, the minus before it, its unit, and a foreign sign only where two moneys meet ---");
        String qualified = dollars.getCurrency().qualifiedSymbol();
        check("fixture: the \"$\" city's money has a qualified sign of its own, \"" + qualified + "\"", !qualified.equals("$"));
        none("the \"$\" city writes its money \"$\" on every page, never \"" + qualified + "\"", dollarPages, java.util.regex.Pattern.compile("(?<![A-Za-z])" + java.util.regex.Pattern.quote(qualified)));
        none("the minus is before the sign, and a true one: no \"$-5\", no \"$−5\", no \"-$5\"", dollarPages,
                java.util.regex.Pattern.compile("\\$ ?[-−][0-9]|(?<![0-9A-Za-z)])-(US)?\\$[0-9]"));
        none("...on the Krona's: no \"-5 kr\" with a hyphen for a minus", kronaPages, java.util.regex.Pattern.compile("(?<![0-9A-Za-z),.])-[0-9][0-9,.]*[kMBT]? kr(?![a-z])"));
        none("no figure is in a unit past T, nor four digits of a unit under it: no \"$2.2Q\", \"$14,155,161.0k\", \"$4000B\"", dollarPages,
                java.util.regex.Pattern.compile("\\$[0-9,.]+Q|\\$[0-9]{1,3}(,[0-9]{3})+(\\.[0-9]+)?[kMB]|\\$[0-9]{4,}(\\.[0-9]+)?[kMBT]"));
        // A price of one is whole to a million (Formats.PRICE_WHOLE_UNTIL); a total, and any figure that is not one of those, scales.
        java.util.regex.Pattern whole = java.util.regex.Pattern.compile("(?<!US)\\$[0-9]{2,3}(,[0-9]{3})+(?![0-9,.]*[kMBT])");
        Set<String> prices = pricesOfOne(dollars), seen = new java.util.TreeSet<>();
        Map<String, Set<String>> rest = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> page : dollarPages.entrySet()) {
            Set<String> left = new LinkedHashSet<>();
            for (String s : page.getValue()) {
                java.util.regex.Matcher m = whole.matcher(s);
                StringBuilder other = new StringBuilder();
                while (m.find()) if (prices.contains(m.group())) { seen.add(m.group()); m.appendReplacement(other, "(a price)"); }
                left.add(m.appendTail(other).toString());
            }
            rest.put(page.getKey(), left);
        }
        check("fixture: prices of one thing from $10,000 to $1M are on the pages, every dollar of each: " + String.join(", ", seen), seen.size() >= 15, seen.size() + " of them");
        none("...nor any other figure in text of ten thousand dollars with every digit: no total of \"$948,454\"", rest, whole);
        rounded("the \"$\" city's", dollarPages);
        rounded("the Krona's", kronaPages);
        java.util.TreeMap<String, String> stray = new java.util.TreeMap<>();
        int meets = 0;
        for (Map.Entry<String, Set<String>> page : dollarPages.entrySet()) {
            boolean may = false;
            for (String m : MEETS) may |= page.getKey().startsWith(m);
            for (String s : page.getValue()) {
                if (!s.contains(Currency.FOREIGN_SYMBOL)) continue;
                if (may) meets++;
                else stray.putIfAbsent(page.getKey(), showing(s, s.indexOf(Currency.FOREIGN_SYMBOL)));
            }
        }
        check("fixture: the pages where two moneys meet show \"" + Currency.FOREIGN_SYMBOL + "\"", meets >= 40, String.valueOf(meets));
        for (Map.Entry<String, String> e : stray.entrySet()) System.out.println("        " + e.getKey() + ": \"" + e.getValue() + "\"");
        check("...and no other page does", stray.isEmpty(), stray.isEmpty() ? null : stray.size() + " pages");
    }

    /**
     * REV-UX8: each entry of a table in one unit is rounded by itself, so its sum's last digit may be off by it, as in any
     * published statement: a page with such a head ("$ millions") says "rounded" beside one.
     */
    static void rounded(String whose, Map<String, Set<String>> pages) {
        java.util.regex.Pattern head = java.util.regex.Pattern.compile("(?i)([$]|\\bkr) (thousands|millions|billions|trillions)\\b|· in ([$]|kr)(?=,|$)"),
                says = java.util.regex.Pattern.compile("(?i)([$]|\\bkr)( thousands| millions| billions| trillions)?, rounded|worth rounded");
        List<String> silent = new ArrayList<>();
        List<String> headed = new ArrayList<>();
        for (Map.Entry<String, Set<String>> page : pages.entrySet()) {
            boolean has = false, said = false;
            for (String s : page.getValue()) { has |= head.matcher(s).find(); said |= says.matcher(s).find(); }
            if (has) headed.add(page.getKey());
            if (has && !said) silent.add(page.getKey());
        }
        check("fixture: " + whose + " pages head their tables with a unit", headed.size() >= 4, headed.size() + " pages: " + String.join("; ", headed));
        check("...and each such page says its figures are rounded", silent.isEmpty(), silent.isEmpty() ? null : String.join("; ", silent));
    }

    /** What one of a thing costs in this city, as a page writes it: a building all in and its sticker, a plot on offer and a km² of its dry ground, a road paved, a unit of each good. */
    static Set<String> pricesOfOne(Game g) {
        Set<String> all = new java.util.HashSet<>();
        java.util.function.DoubleConsumer price = v -> all.add(ham.citybuildersim.ui.Money.unitPrice(v));
        Currency was = Currency.writing();
        Currency.use(g.getCurrency());
        try {
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                BuildCard.Figures f = BuildCard.of(g, t, null);
                if (f == null) continue;
                price.accept(f.price());
                price.accept(f.sticker());
            }
            price.accept(g.quotePave(1).total);
            for (Good good : Good.values()) if (good.traded()) price.accept(g.getMarkets().get(good).getLocalPrice());
            double rate = g.getForeignAccounts().getRate();
            for (LandParcel p : g.landShelf()) {
                price.accept(p.localPrice(rate));
                if (p.getDryKm2() > 0) price.accept(p.getPriceUsd() / p.getDryKm2() * rate);
            }
        } finally {
            Currency.use(was);
        }
        return all;
    }

    /** Whether no string of any page holds the pattern; the first few that do are printed. */
    static void none(String label, Map<String, Set<String>> pages, java.util.regex.Pattern p) {
        Set<String> found = new LinkedHashSet<>();
        for (Map.Entry<String, Set<String>> page : pages.entrySet()) {
            for (String s : page.getValue()) {
                java.util.regex.Matcher m = p.matcher(s);
                if (m.find()) found.add(page.getKey() + ": \"" + showing(s, m.start()) + "\"");
            }
        }
        int n = 0;
        for (String f : found) if (n++ < PRINTED) System.out.println("        " + f);
        check(label, found.isEmpty(), found.isEmpty() ? null : found.size() + " strings");
    }

    /**
     * REV-FC2b: the builders' tooltip (BuildScreen.buildersShortInfo(), the build card's line and the Construction page's
     * gauge) names the city's money as an argument of its format. Until the review it joined the name into the template,
     * so a name the player typed with a "%" in it threw where the card was drawn.
     */
    static void buildersShortTyped() throws Exception {
        System.out.println("\n--- 4. the builders' tooltip (FC2) takes a typed name with a \"%\" in it as a word, never as a format ---");
        Currency percent = Currency.typed("100% Crown", "HPC");
        check("fixture: \"100% Crown\" is a money the player may type, a \"%\" in its name", percent != null && percent.name().contains("%"));
        if (percent == null) return;
        String[] tip = new String[1];
        RuntimeException[] thrown = new RuntimeException[1];
        fx(() -> {
            try { tip[0] = ham.citybuildersim.ui.BuildScreen.buildersShortInfo(percent); } catch (RuntimeException e) { thrown[0] = e; }
            return null;
        });
        check("the tooltip is written whole", thrown[0] == null && tip[0] != null, thrown[0] == null ? null : thrown[0].toString());
        check("...and names the money as typed: \"A stronger 100% Crown lowers the premium.\"",
                tip[0] != null && tip[0].contains("A stronger 100% Crown lowers the premium."));
    }

    /** HS3: initial census/stocks, then native estates, fills and dividends; no displayed result is assigned. */
    static void householdMoney() throws Exception {
        System.out.println("\n--- 3. household money by stage, former tier, owners, estates and investment taxes (HS3) ---");
        PrintStream real = System.out;
        Game g;
        System.setOut(QUIET);
        try {
            g = new Game(GameFiles.scratch("hs3-money"), LongPlaytest.founding());
            g.run();
            // Close an actual year so the saved-survey view has a native observation.
            g.simulateMonths(12 - Math.floorMod(g.getMonth(), 12));
        } finally { System.setOut(real); }
        Currency.use(g.getCurrency());
        HouseholdBalance bal = g.getHouseholdBalance();
        FamilyModel families = g.getFamilies();
        double[] jobs = new double[PayTier.values().length];
        jobs[PayTier.COLLEGE.ordinal()] = 500;
        jobs[PayTier.ELITE.ordinal()] = 500;
        families.rebuild(HouseholdMemoryCheck.staged(0, 0, 0, 1000, 400), jobs);
        for (Household c : bal.cells()) if (c instanceof WorkingHousehold w) {
            c.households = families.get(c.shape(), c.tier(), w.stage());
            c.savings = w.stage() == AdultStage.YOUNG ? 333 : 777;
        }
        Household college = bal.cell(FamilyStructure.ELDER_ALONE, PayTier.COLLEGE);
        Household elite = bal.cell(FamilyStructure.ELDER_ALONE, PayTier.ELITE);
        college.households = 20; college.savings = 1000; college.debt = 200;
        elite.households = 20; elite.savings = 50; elite.debt = 200;
        double[] mix = families.toSaveArray();
        mix[FamilyStructure.ELDER_ALONE.ordinal() * PayTier.values().length] = 32;
        FamilyStructure widestShape = java.util.Arrays.stream(FamilyStructure.values()).filter(s -> !s.isRetired())
                .max(java.util.Comparator.comparingInt(s -> s.getLabel().length())).orElseThrow();
        PayTier widestTier = java.util.Arrays.stream(PayTier.values())
                .max(java.util.Comparator.comparingInt(t -> t.getLabel().length())).orElseThrow();
        mix[widestShape.ordinal() * PayTier.values().length + widestTier.ordinal()] = 1;
        families.restore(PopulationCohorts.saveBands(), FamilyModel.saveShapes(), mix);
        bal.cell(widestShape, widestTier).households = families.get(widestShape, widestTier, AdultStage.ESTABLISHED);
        bal.setOwnerLine(true);
        bal.restoreOwnerLine(Map.of(Equity.COMPANIES[0], 0));
        bal.owners().households = 1;
        bal.owners().savings = 5432;
        bal.setOutsideCensus(Household::households);
        bal.setFlows(0, 0, 0, 0, .2, 0, 0);
        bal.censusOnly(families);
        check("two former tiers survive the estate month", college.households() >= .5 && elite.households() >= .5);
        check("dying alone caused estate cash, repayment and write-off", bal.getFlowHouseholds(HouseholdBalance.DYING_ALONE) > 0
                && bal.getEstatePassed() > 0 && bal.getEstateRepaid() > 0 && bal.getEstateWrittenOff() > 0);

        // Use the same real book/fill path as CapitalGainsCheck, with this city's balance.
        Equity equity = g.getEquity();
        Exchange exchange = g.getExchange();
        Bank bank = g.getBank();
        equity.listIfUnlisted(0, 10_000, bal);
        ExchangeCheck.addPaid(equity, 0, 100, 10);
        ExchangeCheck.Firms firms = new ExchangeCheck.Firms();
        firms.wage = 1;
        System.setOut(QUIET);
        try { ExchangeCheck.step(exchange, equity, bal, bank, firms, ExchangeCheck.bookOf(0, 10_000),
                DebtManager.WORLD_BASE_RATE, 0, 1); }
        finally { System.setOut(real); }
        equity.moveForeign(0, bal.sharesHeld(0));
        for (Household c : bal.cells()) { c.shares[0] = 0; c.basis[0] = 0; }
        Household holder = bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.ELITE);
        check("the census supplied an investor at the elite tier", holder.households() >= .5);
        holder.savings = 20_000;
        TaxPolicy policy = g.getEconomyManager().getTaxPolicy();
        policy.setWageTaxRate(.30);
        String cell = Exchange.CELL + holder.key();
        exchange.bookOf(0).withdrawAll();
        exchange.tradeForCheck(0, Exchange.WORLD, OrderBook.Side.SELL, 2, 100);
        check("the investor actually buys the lot", FundLedgerCheck.filled(exchange.tradeForCheck(0, cell, OrderBook.Side.BUY, 2, 100)) == 100);
        exchange.bookOf(0).withdrawAll();
        exchange.tradeForCheck(0, Exchange.WORLD, OrderBook.Side.BUY, 4, 50);
        check("the investor actually sells at a gain", FundLedgerCheck.filled(exchange.tradeForCheck(0, cell, OrderBook.Side.SELL, 4, 50)) == 50);
        bal.creditDividend(0, 1);
        check("the fills and dividend cause both tax lines", bal.getCapitalGainsTax() > 0 && bal.getDividendTax() > 0);

        KeptBench bench = new KeptBench(g);
        KeptBench.Page page = bench.householdMoney();
        bench.home(page);
        bench.householdStatement(true);
        bench.drawKept(page);
        bench.passes();
        Set<String> words = pageWords(bench);
        for (AdultStage stage : AdultStage.values()) {
            // UX20: a stage heads its band of the matrix, its name in capitals and its ages beside it in one row (was "Young adults · 18-34").
            boolean headed = false;
            for (Node n : bench.nodesOnPage()) if (n instanceof javafx.scene.layout.HBox row) {
                List<String> said = new ArrayList<>();
                for (Node c : row.getChildren()) if (c instanceof Labeled l) said.add(l.getText());
                if (said.contains(stage.getLabel().toUpperCase()) && said.contains(stage.getAges())) headed = true;
            }
            check("the page names " + stage.getLabel() + ", its band headed " + stage.getLabel().toUpperCase() + " beside " + stage.getAges(), headed);
            String key = PayTier.ELITE.ordinal() + ":" + FamilyStructure.SINGLE_ADULT + stage.keySuffix();
            check("the stage has its own clickable cell: " + key, bench.householdCells().contains(key));
            bench.householdCell(key);
            bench.drawKept(page);
            check("opening the stage shows its own ledger", pageWords(bench).contains(FamilyStructure.SINGLE_ADULT.getLabel()
                    + "  ·  " + PayTier.ELITE.getLabel() + "  ·  " + stage.getLabel() + ", " + stage.getAges()));
            check("the stage's statement count is its model census", g.getHouseholds().statementFor(families,
                    FamilyStructure.SINGLE_ADULT, PayTier.ELITE, stage).households() == families.get(FamilyStructure.SINGLE_ADULT, PayTier.ELITE, stage));
            ledgerSavings(bench, page, bal.cell(FamilyStructure.SINGLE_ADULT, PayTier.ELITE, stage),
                    "the stage's open ledger shows its own savings");
        }
        // UX20: a former tier is the column its retired cell sits in, each cell named by its own household's label (RetiredHousehold.label,
        // "..., formerly College") at the head of its tip; the row is the shape's, not one a former tier as before.
        java.util.function.Predicate<Household> namedCell = h -> words.stream().anyMatch(w -> w.startsWith(h.label() + "\n"));
        check("both former tiers are named on the page, each its own retired cell", namedCell.test(college) && namedCell.test(elite)
                && words.contains(g.getHouseholds().getRowLabel(PayTier.COLLEGE.ordinal())) && words.contains(g.getHouseholds().getRowLabel(PayTier.ELITE.ordinal())));
        check("the owner family has its own line", words.contains(bal.owners().label()) && bench.householdCells().contains("OUT:" + bal.owners().key()));
        bench.householdCell(widestTier.ordinal() + ":" + widestShape.name());
        bench.householdColumnWidth(1000);
        bench.drawKept(page);
        bench.passes();
        bench.settle();
        String widestCaption = widestShape.getLabel() + "  ·  " + widestTier.getLabel()
                + "  ·  " + AdultStage.ESTABLISHED.getLabel() + ", " + AdultStage.ESTABLISHED.getAges();
        boolean captionShown = false;
        for (Node n : bench.nodesOnPage()) if (n instanceof Labeled l && widestCaption.equals(l.getText()))
            captionShown = l.lookup(".text") instanceof Text rendered && widestCaption.equals(rendered.getText());
        check("the longest shape, tier and stage caption is shown in full with the books stacked", captionShown);
        bench.householdColumnWidth(0);
        for (Household own : List.of(college, elite, bal.owners())) {
            bench.householdCell("OUT:" + own.key());
            bench.drawKept(page);
            ledgerSavings(bench, page, own, "the open ledger shows the model's savings for " + own.label());
        }
        String[] labels = {"Estate cash passed to heirs", "Estate debt repaid", "Estate debt written off", "Tax on realised gains", "Tax on dividends"};
        double[] amounts = {bal.getEstatePassed(), bal.getEstateRepaid(), bal.getEstateWrittenOff(), bal.getCapitalGainsTax(), bal.getDividendTax()};
        for (int i = 0; i < labels.length; i++) {
            String amount = ham.citybuildersim.ui.Money.tightMoney(amounts[i] * 1000);
            check("the page shows the model's " + labels[i], lineShows(bench, labels[i], amount), amount);
        }
        check("the fixture records a yearly debt survey", !g.getHistorySave().getDebtSurveys().isEmpty());
        // A partial opening card book: different household/adult weights and a real excluded share.
        holder.debt = 14; holder.revolving = .4; holder.lateDebt = 3; holder.lateShare = .1;
        holder.shutOut = .1; holder.minimumDue = .6; holder.disposable = 4;
        for (boolean adult : new boolean[]{false, true}) {
            bench.householdDebt(PayTier.ELITE.getLabel(), "Established", adult, false);
            bench.drawKept(page);
            DebtStatistics.Snapshot survey = DebtStatistics.of(bal, PayTier.ELITE, DebtStatistics.Stage.ESTABLISHED);
            DebtStatistics.Measure card = (adult ? survey.perAdult() : survey.perHousehold()).get(DebtStatistics.Kind.CARD);
            Set<String> debtWords = pageWords(bench);
            check("debt table names the kinds and the holder median, " + (adult ? "adult" : "household"),
                    debtWords.contains("Credit cards") && debtWords.contains("Median")
                    && debtWords.contains(ham.citybuildersim.ui.Money.tightMoney(card.medianAmongHolders() * 1000)));
            check("debt burden uses the selected tier and stage's model", lineShows(bench, "Debt / assets",
                    String.format(java.util.Locale.ROOT, "%.2f%%", 100 * survey.debtToAssets())));
        }
        bench.householdDebt("Untiered", "Outside families", false, false);
        bench.drawKept(page);
        check("the untiered stage filter uses its own population", lineShows(bench, "Debt / annual disposable income",
                String.format(java.util.Locale.ROOT, "%.2f%%", 100 * DebtStatistics.untiered(bal, DebtStatistics.Stage.OTHER).debtToDisposableIncome())));
        bench.householdDebt("All tiers", "All stages", false, true);
        bench.drawKept(page);
        List<DebtStatistics.Survey> debtYears = g.getHistorySave().getDebtSurveys();
        DebtStatistics.Snapshot savedSurvey = debtYears.get(debtYears.size() - 1).groups().get("All");
        check("yearly view reads the saved survey instead of today's changed book", lineShows(bench, "Debt / assets",
                String.format(java.util.Locale.ROOT, "%.2f%%", 100 * savedSurvey.debtToAssets())));
        bench.householdDebt("All tiers", "All stages", false, false);
        bench.drawKept(page);
        bench.passes();
        bench.settle();
        List<String> kept = bench.signature();
        bench.showFresh(page);
        bench.settle();
        if (!kept.equals(bench.signature())) {
            java.nio.file.Files.write(java.nio.file.Path.of("target/HS3-kept.txt"), kept);
            java.nio.file.Files.write(java.nio.file.Path.of("target/HS3-fresh.txt"), bench.signature());
        }
        check("the stage page kept equals the page built new", kept.equals(bench.signature()));
        bench.restoreKeptPage();
        ScrollPane scroll = bench.householdScroller();
        scroll.setVvalue(.43);
        Set<Node> nodes = bench.nodesOnPage();
        // The nodes of each estate and tax line, by its label: a line with nothing in it is named in one line since UX9, not a row of nothing.
        java.util.Map<String, Set<Node>> lineNodes = new java.util.HashMap<>();
        for (Node n : nodes) if (n instanceof Labeled l && java.util.Arrays.asList(labels).contains(l.getText())) {
            Set<Node> row = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
            under(n.getParent(), row);
            lineNodes.computeIfAbsent(l.getText(), k -> java.util.Collections.newSetFromMap(new IdentityHashMap<>())).addAll(row);
        }
        // A second census consumes the next month's zero death input and resets that month's estate disclosures.
        bal.setFlows(0, 0, 0, 0, 0, 0, 0);
        bal.censusOnly(families);
        bench.showHousehold();
        bench.passes();
        check("the real redraw keeps the same scroller and its position", scroll == bench.householdScroller() && scroll.getVvalue() == .43);
        boolean named = false;
        String under = "Under " + Money.unitPrice(g.getDenomination().money(HouseholdBooks.HALF_DOLLAR)) + " · ";
        for (String w : pageWords(bench)) named |= w.startsWith(under) && w.contains("estate cash passed to heirs");
        check("WRD1-C 8 The redraw moves the zero estate transfer from the rows to the line under the cutoff",
                bal.getEstatePassed() == 0 && named && !pageWords(bench).contains(labels[0]));
        amounts = new double[] {bal.getEstatePassed(), bal.getEstateRepaid(), bal.getEstateWrittenOff(), bal.getCapitalGainsTax(), bal.getDividendTax()};
        Set<Node> gone = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        gone.addAll(nodes);
        gone.removeAll(bench.nodesOnPage());
        int inLines = gone.size();
        for (int i = 0; i < labels.length; i++) if (amounts[i] == 0) gone.removeAll(lineNodes.getOrDefault(labels[i], Set.of()));
        check("the redraw retains the month's disclosure nodes, but for the rows of the lines with nothing in them now (" + inLines + " nodes)", gone.isEmpty(), gone.toString());
        bench.release();
    }

    /** The city's statement fold is independent of the two tabs in the selected household's books. */
    static void ledgerSavings(KeptBench bench, KeptBench.Page page, Household own, String label) {
        String amount = ham.citybuildersim.ui.Money.tightMoney(own.savings() * 1000);
        check(label + " on The month", !bench.householdStatementHalf() && lineShows(bench, "Savings", amount), amount);
        bench.householdBooksHalf(KeptBench.statementHalf());
        bench.drawKept(page);
        check(label + " on Every number", bench.householdStatementHalf() && lineShows(bench, "Put by", amount), amount);
        bench.householdBooksHalf(KeptBench.flowHalf());
        bench.drawKept(page);
    }

    static Set<String> pageWords(KeptBench bench) {
        Set<String> out = new LinkedHashSet<>();
        for (Node n : bench.pageTop()) words(n, out, new IdentityHashMap<>());
        return out;
    }

    /** Reuse the played city with a small funded shopping plan and a measured move in the vault's local value. */
    static void reformedDetails(Game g) {
        System.out.println("\n--- 9. Household money and Trade keep small local details through a reform ---");
        Household students = g.getHouseholdBalance().students();
        students.households = Math.max(1, students.households());
        students.want = 3 * HouseholdBooks.HALF_DOLLAR;
        students.planned = students.drawn = 1.5 * HouseholdBooks.HALF_DOLLAR;
        students.unfunded = 0;
        students.abroad = .003;

        // A small gain after carried losses leaves a real tax below the display cutoff in both units.
        HouseholdBalance balance = g.getHouseholdBalance();
        g.getEconomyManager().getTaxPolicy().setWageTaxRate(.30);
        balance.closeTaxMonth();
        balance.beginTaxMonth();
        balance.realizeGain(students, students.lossCarried + HouseholdBooks.HALF_DOLLAR / students.households());

        ForeignAccounts accounts = g.getForeignAccounts();
        double localMove = .006;
        if (accounts.getReservesUsd() <= 0) accounts.buyReserves(1, "USD");
        double heldUsd = accounts.getReservesUsd();
        accounts.revalueVault();
        accounts.pinRate(accounts.getRate() + localMove / heldUsd);
        accounts.revalueVault();
        double[] external = new double[12];
        external[6] = localMove;
        accounts.takeMonth(new MoneyAudit.Result(g.getMonth(), 0, 0, 0, 0, 0, "", external), 0);
        check("the fixture booked a vault revaluation and claims written off above five founding dollars",
                accounts.getLastVaultRevaluation() > .005 && accounts.valuationChange() > .005);

        KeptBench bench = new KeptBench(g);
        try {
            KeptBench.Page books = bench.householdMoney(), trade = bench.trade();
            KeptBench.Page vault = bench.trade("The currency vault", "The vault and the $");
            for (String stage : List.of("before reform", "after 100:1 reform")) {
                bench.home(books);
                bench.householdCell("OUT:" + students.key());
                bench.householdBooksHalf(KeptBench.statementHalf());
                bench.drawKept(books);
                Set<String> household = pageWords(bench);
                double cutoff = g.getDenomination().money(HouseholdBooks.HALF_DOLLAR);
                String under = "Under " + Money.unitPrice(cutoff) + " · ";
                check("WRD1-C 8 " + stage + " names a positive tax under the local cutoff",
                        balance.getCapitalGainsTax() > 0 && balance.getCapitalGainsTax() < cutoff
                                && under.contains(" kr") && !household.contains("Tax on realised gains")
                                && household.stream().anyMatch(w -> w.startsWith(under) && w.contains("tax on realised gains")),
                        under + "tax on realised gains, actual tax " + balance.getCapitalGainsTax());
                check(stage + ": a plan of 75 founding cents still shows its capped row and savings draw",
                        household.contains("Drawn from savings")
                                && household.contains("Planned, capped"));

                bench.home(trade);
                bench.tradeLine("month:ledger", true);
                bench.drawKept(trade);
                Set<String> overview = pageWords(bench);
                check(stage + ": Trade shows claims written off on the chip and the statement",
                        overview.contains("Claims written off")
                                && overview.stream().anyMatch(s -> s.startsWith("claims written off ")));
                String usd = ham.citybuildersim.ui.Money.usd(g.getHouseholdBalance().totalAbroadUsd());
                check(stage + ": the household holdings in the trade statement mark their foreign amount as US dollars",
                        overview.stream().anyMatch(s -> s.endsWith("(" + usd + ")")));

                bench.home(vault);
                bench.drawKept(vault);
                check(stage + ": the vault shows what the currency moved this month",
                        pageWords(bench).contains("the currency moved it this month by"));
                if (g.getDenomination().getUnit() != 1) break;
                PrintStream real = System.out;
                boolean reformed;
                System.setOut(QUIET);
                try {
                    reformed = g.reformCurrencyForTest(100);
                } finally {
                    System.setOut(real);
                }
                check("the city reformed and its vault's dollars held steady", reformed && accounts.getReservesUsd() == heldUsd);
                if (!reformed) break;
            }
        } finally {
            bench.release();
        }
    }

    /** MKT1: reuse the village after its other page checks, forcing a power shortage with no spare ground. */
    static void autoLandMoney(Game g) {
        System.out.println("\n--- 6. the automatic order's land price through a 100:1 currency reform and reload ---");
        LandManager land = g.getLandManager();
        land.setOwnedSqFt(Math.ceil(land.getAllocatedSqFt()));
        AutoBuildCheck.repay(g);
        g.setCashForTest(Founding.WEALTHY_CASH);
        UtilitiesHandler power = g.getServicesManager().getUtilitiesHandler();
        power.setWattsConsumption(10 * power.getBaseProduction());
        AutoBuilder builder = g.getAutoBuilder();
        builder.setOn(true, null);
        Currency.use(g.getCurrency());
        PrintStream real = System.out;
        System.setOut(QUIET);
        try {
            builder.pass(g);
        } finally {
            System.setOut(real);
        }
        AutoBuilder.Entry order = builder.latest(3).stream()
                .filter(e -> e.month() == g.getMonth() && e.landCost() > 0 && e.landSqFt() > 0 && !e.landWhere().isEmpty())
                .findFirst().orElse(null);
        check("fixture: automatic building bought ground for an order visible on Build", order != null);
        if (order == null) return;

        double factor = 100, scale = 1.0 / factor;
        String reformedReceipt = landReceiptAfterReform(g, scale);
        double proceeds = order.landCost();
        g.getDemolitionLog().record("Warehouse", 2, "Retail", g.getMonth(), proceeds);
        DemolitionLog.Entry demolition = g.getDemolitionLog().recent(g.getMonth()).getFirst();
        String before = Formats.INSTANCE.amount(order.landCost());
        String after = Formats.INSTANCE.amount(order.landCost() / factor);
        check("fixture: the two prices are distinct in the displayed units", !before.equals(after), before + " / " + after);
        KeptBench bench = new KeptBench(g);
        KeptBench.Page page = bench.build("Build", BuildAdvice.OVERVIEW, Map.of());
        bench.home(page);
        autoLandWords(bench, page, order, "before reform", before, after);

        int slot = 10;
        Game back = new Game(g.getGameFiles());
        boolean reformed, saved;
        System.setOut(QUIET);
        try {
            reformed = g.reformCurrencyForTest(factor);
            saved = g.saveGame(slot, "automatic building after reform").ok;
            if (saved) back.loadGameSave(slot);
        } finally {
            System.setOut(real);
        }
        check("the city was reformed 100:1", reformed);
        check("the current month's receipt keeps both plots and the US dollars and shows the new local price and rate",
                reformedReceipt != null && reformedReceipt.equals(g.getLastLandReceipt()), g.getLastLandReceipt());
        check("the retained demolition payment is in the new unit and keeps its other details",
                demolitionMatches(g, demolition, proceeds * scale));
        Currency.use(g.getCurrency());
        autoLandWords(bench, page, order, "after reform", after, before);
        bench.release();

        boolean loaded = saved && back.getLoadFailure() == null && back.getMonth() == g.getMonth();
        check("the reformed city saves and reloads from slot 10", loaded, back.getLoadFailure());
        if (!loaded) return;
        check("the land receipt is gone when the city is reloaded", back.getLastLandReceipt().isEmpty());
        check("the retained demolition payment reloads in the new unit", demolitionMatches(back, demolition, proceeds * scale));
        Currency.use(back.getCurrency());
        KeptBench loadedBench = new KeptBench(back);
        KeptBench.Page loadedPage = loadedBench.build("Build", BuildAdvice.OVERVIEW, Map.of());
        loadedBench.home(loadedPage);
        autoLandWords(loadedBench, loadedPage, order, "after reload", after, before);
        loadedBench.release();
    }

    /** Buy two listed plots this month and work out how their receipt should read after the reform. */
    static String landReceiptAfterReform(Game g, double scale) {
        List<LandParcel> plots = g.landShelf().stream().limit(2).toList();
        check("fixture: the land office lists two plots", plots.size() == 2);
        if (plots.size() != 2) return null;
        g.setLandPaidFromVault(false);
        double rate = g.getForeignAccounts().getRate();
        LandParcel last = plots.getLast();
        int bought = g.buyLandParcels(plots.stream().map(LandParcel::getId).toList());
        check("fixture: both plots were bought by converting cash", bought == 2);
        if (bought != 2) return null;

        Formats fmt = Formats.INSTANCE;
        Currency own = g.getCurrency();
        LandParcel first = plots.getFirst();
        double lastWater = last.getKm2(CityLand.FRESH) + last.getKm2(CityLand.SEA);
        double totalWater = first.getKm2(CityLand.FRESH) + first.getKm2(CityLand.SEA) + lastWater;
        String area = expectedReceiptArea(first.getSizeSqFt() + last.getSizeSqFt(), totalWater);
        String lastArea = expectedReceiptArea(last.getSizeSqFt(), lastWater);
        double usd = first.getPriceUsd() + last.getPriceUsd();
        String head = "Bought 2 plots, " + area + " in all, for " + fmt.usd(usd, own)
                + ". The last: Bought " + lastArea + " for "
                + fmt.usdPrice(last.getPriceUsd(), own) + ", converting ";
        String prefix = head + fmt.amount(last.localPrice(rate), own)
                + " of cash at " + own.write(fmt.rate(rate)) + " to the dollar.";
        String receipt = g.getLastLandReceipt();
        boolean matches = receipt.startsWith(prefix);
        check("the purchase receipt gives the original US dollar total, local price and exchange rate", matches, receipt);
        if (!matches) return null;
        String reformed = head + fmt.amount(last.localPrice(rate) * scale, own)
                + " of cash at " + own.write(fmt.rate(rate * scale)) + " to the dollar." + receipt.substring(prefix.length());
        check("fixture: the reform changes the written receipt", !reformed.equals(receipt));
        return reformed;
    }

    private static String expectedReceiptArea(double drySqFt, double waterKm2) {
        String dry = drySqFt > 0 ? LandManager.areaWords(drySqFt) + " of dry ground" : "";
        if (waterKm2 <= 0) return dry;
        String water = LandManager.areaWords(LandManager.sqFt(waterKm2)) + " of water";
        return dry.isEmpty() ? water : dry + " and " + water;
    }

    static boolean demolitionMatches(Game game, DemolitionLog.Entry before, double proceeds) {
        return game.getDemolitionLog().recent(game.getMonth()).stream().anyMatch(e -> e.proceeds == proceeds
                && before.building.equals(e.building) && e.quantity == before.quantity
                && before.sector.equals(e.sector) && e.month == before.month);
    }

    /** Read the visible order and the tooltip installed on that same label. */
    static void autoLandWords(KeptBench bench, KeptBench.Page page, AutoBuilder.Entry order, String when,
                              String price, String otherPrice) {
        bench.drawKept(page);
        Set<Node> card = new LinkedHashSet<>();
        for (Node n : bench.nodesOnPage()) if (FirstHour.AUTO_CONTROL.equals(n.getId())) under(n, card);
        String land = " · Land ";
        Labeled row = card.stream().filter(Labeled.class::isInstance).map(Labeled.class::cast)
                .filter(l -> l.getText() != null && l.getText().contains(" \u00d7 " + order.building() + ", ")
                        && l.getText().contains(land)).findFirst().orElse(null);
        String text = row == null ? "" : row.getText();
        String landPrice = row == null ? "" : text.substring(text.indexOf(land) + land.length()).split(" \\(", 2)[0];
        String tip = row != null && KeptBench.tooltipOf(row) instanceof Tooltip t ? t.getText() : "";
        check(when + ": Build's order row shows " + price + " for land",
                price.equals(landPrice) && !otherPrice.equals(landPrice), text);
        String ground = " of ground bought for it first (" + order.landWhere() + ", ";
        check(when + ": that same order's tooltip shows " + price + " for the ground it bought",
                tip.contains(ground + price + ")") && !tip.contains(ground + otherPrice + ")"), tip);
    }

    /** The Fit pill and the refusal under it on the same sector page, through a reform within its month. */
    static void fittingMoney() {
        System.out.println("\n--- 7. a treasury-short fitting on Investors through currency reform and reload ---");
        for (int factor : new int[] {10, 100, 1000}) fittingMoney(factor);
    }

    static void fittingMoney(int factor) {
        String reform = factor + ":1 ";
        Game g;
        BuildingsTemplate template;
        Game.BuildResult built;
        PrintStream real = System.out;
        System.setOut(QUIET);
        try {
            g = new Game(GameFiles.scratch("moneywordscheck-fit"), Founding.defaults().withCurrency(krona()));
            g.run();
            template = g.getBuildingManager().getTemplateByName("Bakery");
            LandManager land = g.getLandManager();
            land.setOwnedSqFt(land.getOwnedSqFt() + template.getLandSqFt());
            g.setCashForTest(Founding.WEALTHY_CASH);
            built = g.buildStack(template, 1, true);
            // Investors needs a recorded month before it draws the building rows.
            g.simulateMonths(1);
        } finally {
            System.setOut(real);
        }
        BuildingsStacks bakery = g.getBuildingManager().getStack(template);
        boolean standing = built == Game.BuildResult.SUCCESS && bakery != null && bakery.getQuantity() > 0;
        check("fixture: a Bakery stands on the scratch city's ground", standing, built.toString());
        if (!standing) return;
        Equipment drive = template.getEquipment(EquipmentCheck.DRIVE);
        bakery.setUnfitted(drive.getId(), 1);
        double quote = g.quoteFitting(drive);
        double privateInvoice = EquipmentFit.verdict(g, bakery, drive).cost();
        // Keep a positive balance under one thousand so the refusal writes its price precision.
        double cash = Math.min(0.75, quote / 2);
        g.setCashForTest(cash);
        int month = g.getMonth(), jobs = g.getFittings().view().size();
        boolean affordableOnlyWithMoreCash = cash > 0 && cash < quote && Double.isFinite(quote) && Double.isFinite(privateInvoice);
        check("fixture: the known drive has a price and the treasury has some of the cash it needs",
                affordableOnlyWithMoreCash && drive.knownAt(month, g.getResearch()), cash + " / " + quote);
        if (!affordableOnlyWithMoreCash) return;

        Formats fmt = Formats.INSTANCE;
        Currency own = g.getCurrency();
        String unitPrice = fmt.amount(quote, own);
        double netWorkAndSupplies = drive.getWork() * g.getBuildingManager().nonMaterialPricePerPoint();
        for (var input : drive.getBuys().entrySet()) {
            Markets.Draw order = g.getMarkets().quote(input.getKey(), input.getValue(), g.getSectors());
            netWorkAndSupplies += order.cost() - order.localCost() * g.fittingSupplierRate(input.getKey());
        }
        double ledgerInvoice = netWorkAndSupplies / (1 - g.buildersSalesRate());
        check("the city and private fitting quotes carry the same full invoice for work, supplies and tax",
                Double.compare(quote, privateInvoice) == 0 && Math.abs(quote - ledgerInvoice) <= 1e-12,
                quote + " / " + privateInvoice + " / " + ledgerInvoice);
        String pillHead = "Fit " + drive.getName() + " - ";
        String oldPill = pillHead + unitPrice;
        String oldRefusal = "the treasury holds " + fmt.amount(cash, own) + " and the fitting costs " + unitPrice;
        double newCash = cash / factor, newQuote = quote / factor;
        KeptBench bench = new KeptBench(g);
        try {
            Currency.use(own);
            bench.sectorsOpen(template.getSector(), "Investors", false);
            bench.showSectors();
            Labeled fit = fittingPill(bench, pillHead);
            String shownFit = fit == null ? pageWords(bench).stream()
                    .filter(word -> word.startsWith("Fit ") || word.startsWith("Nothing recorded"))
                    .toList().toString() : fit.getText();
            check("before reform the Fit pill shows " + oldPill, fit != null && oldPill.equals(fit.getText()), shownFit);
            if (fit == null) return;
            KeptBench.click(fit.getParent());
            check("pressing Fit refused the order without taking cash or adding a fitting",
                    g.getCash() == cash && g.getFittings().view().size() == jobs);
            fit = fittingPill(bench, pillHead);
            List<String> before = fittingWords(fit);
            check("before reform the pill and its treasury refusal both show the old unit",
                    before.contains(oldPill) && before.contains(oldRefusal), before.toString());

            boolean reformed = g.reformCurrencyForTest(factor);
            check("fixture: the " + reform + "reform keeps the same month and scales the nonzero treasury balance",
                    reformed && g.getMonth() == month && Math.abs(g.getCash() - newCash) <= 1e-12);
            Currency newUnit = g.getCurrency();
            String newPrice = fmt.amount(newQuote, newUnit);
            String newPill = pillHead + newPrice;
            String newRefusal = "the treasury holds " + fmt.amount(newCash, newUnit) + " and the fitting costs " + newPrice;
            check("fixture: the old and new pill and refusal strings differ",
                    !oldPill.equals(newPill) && !oldRefusal.equals(newRefusal));
            String roundedPrice = newUnit.write(Formats.figure(newQuote * 1000));
            check("fixture: the " + reform + "price differs from the whole-dollar figure",
                    !newPrice.equals(roundedPrice), newPrice + " / " + roundedPrice);
            check("the " + reform + "price and receipt total use the same precision",
                    newPrice.equals(fmt.sum(newQuote, newUnit)), newPrice);
            check("fixture: the " + reform + "treasury balance displays above zero",
                    !fmt.amount(newCash, newUnit).equals(fmt.amount(0, newUnit)));

            Currency.use(newUnit);
            bench.sectorsOpen(template.getSector(), "Investors", false);
            bench.showSectors();
            fit = fittingPill(bench, pillHead);
            List<String> after = fittingWords(fit);
            check("after " + reform + "reform the same sector page shows " + newPill, after.contains(newPill), after.toString());
            check("after " + reform + "reform the refusal gives the treasury balance and fitting price in the new unit",
                    after.contains(newRefusal), after.toString());
            Set<String> shown = pageWords(bench);
            check("after reform the sector page has neither old-unit Fit string",
                    !shown.contains(oldPill) && !shown.contains(oldRefusal), after.toString());

            Game back = new Game(g.getGameFiles());
            GameFiles.Result saved;
            System.setOut(QUIET);
            try {
                saved = g.saveGame(10);
                if (saved.ok) back.loadGameSave(10);
            } finally {
                System.setOut(real);
            }
            boolean loaded = saved.ok && back.getLoadFailure() == null && back.getMonth() == month;
            check("the " + reform + "city reloads from scratch slot 10 in the same month", loaded,
                    saved.ok ? back.getLoadFailure() : saved.error);
            if (!loaded) return;

            Currency.use(back.getCurrency());
            KeptBench loadedBench = new KeptBench(back);
            try {
                loadedBench.sectorsOpen(template.getSector(), "Investors", false);
                loadedBench.showSectors();
                Labeled loadedFit = fittingPill(loadedBench, pillHead);
                List<String> words = fittingWords(loadedFit);
                check("after " + reform + "reload the Fit pill shows " + newPill, words.contains(newPill), words.toString());
                check("the refusal is absent on reload", !words.contains(newRefusal), words.toString());
                if (loadedFit == null) return;

                KeptBench.click(loadedFit.getParent());
                loadedFit = fittingPill(loadedBench, pillHead);
                words = fittingWords(loadedFit);
                check("pressing Fit after " + reform + "reload shows " + newRefusal, words.contains(newRefusal), words.toString());
                check("the reloaded refusal leaves cash and fittings intact",
                        Math.abs(back.getCash() - newCash) <= 1e-12 && back.getFittings().view().size() == jobs);
                if (loadedFit == null) return;

                BuildingsTemplate loadedTemplate = back.getBuildingManager().getTemplateByName(template.getName());
                double fullQuote = back.quoteFitting(loadedTemplate.getEquipment(drive.getId()));
                check("the reloaded quote retains its full precision", Math.abs(fullQuote - newQuote) <= 1e-12,
                        fullQuote + " / " + newQuote);
                back.setCashForTest(fullQuote);
                var builders = back.getSectors().construction();
                double fittingReceipts = builders.getFittingThisMonth();
                KeptBench.click(loadedFit.getParent());
                check("the funded " + reform + "press debits the full quote and books one fitting in the same month",
                        Math.abs(back.getCash()) <= 1e-12 && back.getMonth() == month
                        && back.getFittings().view().size() == jobs + 1
                        && back.getFittings().onSite(loadedTemplate.getId(), drive.getId()) == 1,
                        "treasury " + back.getCash() + ", fittings " + back.getFittings().view().size());
                check("the funded " + reform + "press credits the builders with the full order invoice",
                        Math.abs((builders.getFittingThisMonth() - fittingReceipts) - fullQuote) <= 1e-12);
                check("after the funded press the refusal clears and no Fit pill offers a second booking",
                        !pageWords(loadedBench).contains(newRefusal) && fittingPill(loadedBench, pillHead) == null);
            } finally {
                loadedBench.release();
            }
        } finally {
            bench.release();
        }
    }

    static List<String> fittingWords(Labeled fit) {
        return fit == null ? List.of() : KeptBench.wordsUnder(fit.getParent().getParent());
    }

    static Labeled fittingPill(KeptBench bench, String head) {
        for (Node n : bench.nodesOnPage())
            if (n instanceof Labeled l && l.getText() != null && l.getText().startsWith(head)) return l;
        return null;
    }

    /** A node and everything under it. */
    static void under(Node n, Set<Node> out) {
        if (n == null || !out.add(n)) return;
        if (n instanceof javafx.scene.Parent p) for (Node c : p.getChildrenUnmodifiable()) under(c, out);
    }

    static boolean lineShows(KeptBench bench, String label, String amount) {
        for (Node n : bench.nodesOnPage()) if (n instanceof Labeled l && label.equals(l.getText())) {
            Set<String> row = new LinkedHashSet<>();
            words(n.getParent(), row, new IdentityHashMap<>());
            if (row.contains(amount)) return true;
        }
        return false;
    }
}
