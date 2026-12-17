package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.BankScreen.card;
import static ham.citybuildersim.ui.BankScreen.cardHead;
import static ham.citybuildersim.ui.BankScreen.cardLine;
import static ham.citybuildersim.ui.BankScreen.doorCard;
import static ham.citybuildersim.ui.BankScreen.figure;
import static ham.citybuildersim.ui.BankScreen.line;
import static ham.citybuildersim.ui.BankScreen.m;
import static ham.citybuildersim.ui.BankScreen.muted;
import static ham.citybuildersim.ui.BankScreen.mv;
import static ham.citybuildersim.ui.BankScreen.words;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The central bank's pages in the Bank tab: six figures at the top of each - its money, its equity, its month, the rate, inflation
 * and trust - and under them the Overview (UX22, mockup 12: inflation against the target on one scale with the policy rate, which is
 * what the page Inflation &amp; trust was - prices against the target, how far people trust it, the real rate - then four figures, its
 * sheet and month, what it sets as six cells and four doors, Money docked beside it); the dials ({@link CentralDials}); its books (its income, its balance sheet, and its money: what it
 * made and destroyed, M0 in its parts against M2, the vault, the gold); its Holdings (the city's paper by when each piece matures,
 * at face and at market, what it bought and sold, and what the holdings take off the curve); and its History. BankScreen owns it: it
 * is drawn inside BankScreen's frame and kept pool, in the panel (BankPanel) and wide, reached through the second place of the Bank's switch
 * (BankScreen.placeSwitch(), UX22; the choice of the two banks until then).
 *
 * <p>WHY. Jerus, 2026-11-26: "when you click bank you have two options, the commercial bank, and the central bank ... give
 * both the banks proper statements, aka ability to not only view summary but also the statements same way the other
 * sectors, but make sure to really include alot of stuff into the central bank area". The central bank was a card on
 * Finances > Money and another on Government, each a figure or two read once; it had no page of its own, no last month, no
 * year ago and no statement that added up. The statements here are CentralBankStatements' tables drawn through
 * StatementView as the sectors' and the commercial bank's are (BankScreen.statementBlock(), its books' Statement since UX22), beside ratios whose parts
 * are the bank's own getters; the screen sums and works out nothing a statement already holds. The other pages
 * read the same getters as cards (the holdings' ladder is CentralBankStatements.ladder()), and work out no more than a
 * share of one getter over another.
 *
 * <p>UX12 made the nine pages six. UX1's audit 4: nine tabs held about two pages (Holdings 28 rows of $0, an income statement of
 * "-"), the dials were on three pages drawn three ways, and an equity of minus 214% of its assets was a grey ratio. A page with
 * nothing on it is one line now and a chip only once it has something, the dials are one page, and what is in danger is coloured by
 * the model's own lines ({@link Danger}).
 */
final class CentralBankScreen {

    /** The window this screen draws into: its game, its redraw. */
    private final UserInterface ui;

    /** The Bank tab this screen is a side of: the way back to the choice, the frame, and the formatters. */
    private final BankScreen bank;

    /** Its dials, every one of them. */
    final CentralDials dials;

    CentralBankScreen(UserInterface ui, BankScreen bank) {
        this.ui = ui;
        this.bank = bank;
        this.dials = new CentralDials(ui, bank);
    }

    /* =====================================================================
       THE FRAME (CBK1, 2026-11-26; its six pages and its figures UX12)

       The head ("Bank › The central bank", the first word a way back to the
       commercial bank's Overview, the second a way back to its Overview from a page) with the
       door to its dials; the pages as chips, Overview first; its six figures.
       ===================================================================== */

    /** The pages, one by one; INCOME, SHEET and MONEY are the old pages of its books, which are parts of BOOKS now (UX22) and still names a door opens. */
    static final String OVERVIEW = "Overview", DIALS = "The dials", BOOKS = "Its books",
            INCOME = "Income", SHEET = "Balance sheet", MONEY = "Money", HOLDINGS = "Holdings", HISTORY = "History";

    /**
     * Inflation & trust, which is no page since UX22 but the card of the Overview that says it (mockup 12): the name a door still gives, and the
     * key of the card it lands on. A door by that name opens the Overview (pageNamed()); the figures that were its doors name the card.
     */
    static final String INFLATION = "Inflation & trust", INFLATION_CARD = "#inflation";

    /** The key the Overview docks its Money card under beside the panel. */
    static final String OVERVIEW_DOCK = "central-overview";

    /** Every page, in the strip's order: the Overview first. */
    static final String[] PAGES = {OVERVIEW, DIALS, BOOKS, HOLDINGS, HISTORY};

    /*
     * Its books (UX22, mockup 17) is one page, Picture | Statement, each of its three parts - what it earned, what it holds and owes, the money
     * it made and destroyed - a place a jump chip, and an old name of the three pages, lands on.
     */

    /** The scroll targets of Its books' three parts, in the page's order. */
    static final String PROFIT_PART = "#books-profit", SHEET_PART = "#books-sheet", MONEY_PART = "#books-money";
    static final String[] PARTS = {PROFIT_PART, SHEET_PART, MONEY_PART};

    /** The jump chips' words over the Picture and over the Statement (mockup 17: "Profit or loss", "Financial position", "Money"), and each one's icon. */
    static final String[] PICTURE_JUMPS = {"Profit", "The sheet", MONEY};
    static final String[] STATEMENT_JUMPS = {"Profit or loss", "Financial position", MONEY};
    static final String[] JUMP_ICONS = {Icons.COIN, Icons.FINANCES, Icons.BANKNOTE};

    /** The keys of the three statements' "lines at nothing", in the screen's open set: closed until the player opens them, kept through a redraw. */
    static final String NIL_INCOME = "cbooks:nil:income", NIL_SHEET = "cbooks:nil:sheet", NIL_MONEY = "cbooks:nil:money";

    /** Each page's (i), in PAGES' order. */
    static final String[] PAGE_INFO = {
        "The central bank at a glance: inflation against its target on one scale with the policy rate, how far people trust it and the "
                + "real rate; what it holds and owes and its month; and what it sets. Its money is beside it. The pages behind it take each "
                + "figure apart.",
        "Every dial it sets, one control each: the policy rate with its rule and the market's path, the target, how the currency is set "
                + "and a reform of it. The policy rate and the currency are proposed and then applied, and the rest apply at once. What each "
                + "does is drawn under it before it is set.",
        "Its books on one page, as a picture or as statements. Its profit or loss for the month - the interest and gains it earned, the interest it "
                + "paid on reserves, and what the month's strike did with the profit - against last month; what it owns and owes - M0, every dollar it has "
                + "made and not taken back - and its equity, as the month closed against a year ago; and every dollar it made and every dollar it took "
                + "back in the month, from M0 as the month opened to M0 as it closed, with M0 in its parts against M2, what the public holds, the vault and "
                + "the gold when it has any, and what it has made and destroyed since founding.",
        "The city's paper it holds, by when each piece matures, at face and at market; what it bought and sold, and what its "
                + "holdings take off the long rates.",
        "Its money, its reserves, what it advanced the treasury and remitted to it, the policy rate, what people expected and "
                + "how far they trusted it, over the city's life.",
    };

    /** Which page is open, one of PAGES; the rail's bank icon resets it to the Overview. */
    String page = OVERVIEW;

    /** What the player has opened on a statement - a line's note - by key, so a redraw on the clock leaves it open (BankScreen.openLines'). */
    final Set<String> openLines = new HashSet<>();

    /** The part of Its books last landed on (UX22): the jump chip that is lit, kept through a redraw. */
    String booksPart = PROFIT_PART;

    /** A page's (i) by its name. */
    static String pageInfo(String page) {
        for (int i = 0; i < PAGES.length; i++) if (PAGES[i].equals(page)) return PAGE_INFO[i];
        return PAGE_INFO[0];
    }

    /** Whether a page is its books: the one page that has the switch Picture | Statement. */
    static boolean isBook(String page) { return BOOKS.equals(page); }

    /** The page a chip or a door's name opens: itself, Its books for the three pages it was (Income, Balance sheet, Money), the Overview for a name there is none of. */
    static String pageNamed(String name) {
        if (partOf(name) != null) return BOOKS;
        for (String p : PAGES) if (p.equals(name)) return p;
        return OVERVIEW;
    }

    /** The part of Its books an old page's name lands on, or null for a name that is not one of the three. */
    static String partOf(String name) {
        return INCOME.equals(name) ? PROFIT_PART : SHEET.equals(name) ? SHEET_PART : MONEY.equals(name) ? MONEY_PART : null;
    }

    /** Its books at one of its parts, as a door or a jump chip lands there: the chip lit, the part scrolled to (the first at the page's top). */
    void openBooks(String part) {
        booksPart = part;
        bank.openCentral(BOOKS, PROFIT_PART.equals(part) ? null : part);
    }

    /** Whether it holds, or has ever traded, the city's paper: Holdings is a chip only then. */
    boolean hasHoldings() {
        CentralBank cb = ui.game.getCentralBank();
        return something(cb.getPaperHeld()) || something(cb.getBoughtPaperLifetime()) || something(cb.getSoldPaperLifetime())
                || something(cb.getBoughtAtIssueLifetime());
    }

    /** Whether its history is long enough for a chart: History is a chip only then. */
    boolean hasHistory() { return ui.game.getHistorySave().months() >= 2; }

    /** The chips this month: those of the pages with something on them, and the open page's, so a door to one with nothing lands on a page that is lit. */
    List<String> chips() {
        List<String> out = new ArrayList<>(List.of(OVERVIEW, DIALS, BOOKS));
        if (hasHoldings() || HOLDINGS.equals(page)) out.add(HOLDINGS);
        if (hasHistory() || HISTORY.equals(page)) out.add(HISTORY);
        return out;
    }

    /** A chip's icon. */
    static String iconOf(String chip) {
        return switch (chip) {
            case DIALS     -> Icons.POLICY;
            case BOOKS     -> Icons.FINANCES;
            case HOLDINGS  -> Icons.SAFE;
            case HISTORY   -> Icons.REPORTS;
            default        -> Icons.OVERVIEW;
        };
    }

    /** The head: "Bank › The central bank", at its right the door to its dials. */
    HBox head() {
        return pageHeadTo("Bank", Palette.MONEY, bank::openOverview, BankScreen.CENTRAL,
                OVERVIEW.equals(page) ? null : () -> bank.openCentral(OVERVIEW), pageInfo(page), dialsDoor());
    }

    /** The door to its dials, at the policy rate: the rate is the dials' (UX22), so on the dials themselves it is the way back up to the rate's card. */
    Label dialsDoor() {
        return door("The policy rate", Palette.ACCENT, () -> bank.openCentral(DIALS, CentralDials.RATE));
    }

    /** The door to the card that says inflation against the target and how far people trust the bank, on the Overview (Inflation & trust was a page of its own). */
    void openInflation() { bank.openCentral(OVERVIEW, INFLATION_CARD); }

    /** The chips, the one of the page open lit; without their icons in the panel, where they are one row. */
    Node strip() {
        List<String> names = chips();
        if (ui.narrowNow()) return chipStrip(names.toArray(new String[0]), null, page, Palette.SIZE_LABEL, bank::openCentral);
        String[] icons = new String[names.size()];
        for (int i = 0; i < icons.length; i++) icons[i] = iconOf(names.get(i));
        // Wide, the switch Picture | Statement is at the strip's right end as the commercial bank's is (BankScreen); in the panel it is the tabs under the chips (bookTabs()).
        return StatementView.stripWithSwitch(chipStrip(names.toArray(new String[0]), icons, page, Palette.SIZE_LABEL, bank::openCentral),
                StatementView.PICTURE, isBook(page) ? ui.sectorScreen.statementView : null, bank::pickView);
    }

    /** In the panel, the switch of Its books as tabs under the chips (as the commercial bank's are); null wide and on any other page. */
    Node bookTabs() {
        if (!isBook(page) || !ui.narrowNow()) return null;
        return Kept.scope("books", () -> PanelPieces.tabs(new String[] {StatementView.PICTURE, StatementView.STATEMENT},
                ui.sectorScreen.statementView ? StatementView.STATEMENT : StatementView.PICTURE,
                name -> bank.pickView(StatementView.STATEMENT.equals(name))));
    }

    /** Its six figures, each a door to the page that takes it apart, at the top of every page: the ones in danger in the danger's colour. */
    List<PanelPieces.Figure> figures() {
        CentralBank cb = ui.game.getCentralBank();
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        Expectations e = ui.game.getExpectations();
        double assets = cb.totalAssets(), profit = cb.getStruckProfit(), target = market.getInflationTarget();
        boolean known = px.hasRate();
        String month = something(cb.getLossCarried()) ? "carries a loss of " + m(cb.getLossCarried())
                : something(cb.getToRemit()) ? m(cb.getToRemit()) + " to the treasury" : "nothing to remit";
        String holds = market.isTied() ? "tied to " + PolicyScreen.tieOwner(ui.game.getForeignAccounts()) : market.isAutopilot() ? "the rule holds it" : "you hold it";
        return List.of(
                PanelPieces.Figure.of("M0", m(cb.m0()), Danger.NONE, mv(cb.getM0Moved()) + " this month")
                        .to("Every dollar it has made and not taken back.", () -> openBooks(MONEY_PART)),
                PanelPieces.Figure.of("Equity", m(cb.equity()), Danger.equity(cb), assets > 0 ? share1(cb.equity() / assets) + " of what it holds" : "it holds nothing")
                        .to("What it holds, less the money it has made and not taken back.", () -> openBooks(SHEET_PART)),
                PanelPieces.Figure.of("Its month", m(profit), Danger.centralProfit(profit), month)
                        .to("What it earned less what it paid this month; a profit goes to the treasury once a loss carried is made good.", () -> openBooks(PROFIT_PART)),
                PanelPieces.Figure.of("Policy rate", pct2(market.getPolicyRate()), Danger.NONE, holds)
                        .to("The rate it sets.", () -> bank.openCentral(DIALS, CentralDials.RATE)),
                PanelPieces.Figure.of("Inflation", known ? ratePct(px.inflation()) : "—", Danger.inflation(px, target), "aims at " + DebtManager.targetWords(target))
                        .to("Over the last twelve months, against the target.", this::openInflation),
                PanelPieces.Figure.of("Trust", trust(e.getCredibility()), Danger.trust(e), "expect " + ratePct(ui.game.getExpectedInflation()))
                        .to("How far people trust it to hold its target, and the inflation they expect.", this::openInflation));
    }

    /** Figures with their labels in capitals, as every strip of the panel's has them. */
    static List<PanelPieces.Figure> capitals(List<PanelPieces.Figure> figures) {
        List<PanelPieces.Figure> out = new ArrayList<>();
        for (PanelPieces.Figure f : figures) out.add(new PanelPieces.Figure(f.label().toUpperCase(), f.value(), f.tone(), f.note(), f.change(), f.tip(), f.go()));
        return out;
    }

    /** ...as the wide page's strip of cells, in one row. */
    HBox figuresWide() {
        List<PanelPieces.Figure> six = figures();
        VBox[] cells = new VBox[six.size()];
        for (int i = 0; i < cells.length; i++) {
            PanelPieces.Figure f = six.get(i);
            cells[i] = Kept.scope(f.label(), () -> limitCell(f.label().toUpperCase(), f.value(), f.note(), f.tone(), f.tip(), f.go()));
        }
        return vitalsBar(cells);
    }

    /** The page open, drawn into the scroller's page. */
    void page(VBox p) {
        boolean narrow = ui.narrowNow();
        switch (page) {
            case DIALS     -> dials.page(p, narrow);
            case BOOKS     -> booksPage(p, narrow);
            case HOLDINGS  -> holdingsPage(p, narrow);
            case HISTORY   -> historyPage(p, narrow);
            default        -> overviewPage(p, narrow);
        }
    }

    /* ----- the pieces of its pages ----- */

    /** A page or a card with nothing on it: one line, and the door to what would put something there (null: none). */
    private static VBox folded(String says, String doorWords, Runnable go) {
        VBox c = Kept.column(Palette.GAP, PanelPieces.nothing(says));
        if (go != null) c.getChildren().add(Kept.scope("door", () -> door(doorWords, Palette.ACCENT, go)));
        return c;
    }

    /** A line of money on a card, only while there is something on it, in a scope of its own so it shifts none after it. */
    private static void money(List<Node> rows, String label, double thousands, String tone) {
        if (something(thousands)) rows.add(Kept.scope(label, () -> cardLine(label, m(thousands), tone)));
    }

    /** A card of the lines there are, or of one saying there are none. */
    private static Node[] rows(Node head, List<Node> rows, String none) {
        List<Node> all = new ArrayList<>();
        all.add(head);
        if (rows.isEmpty()) all.add(Kept.scope("none", () -> muted(none)));
        else all.addAll(rows);
        return all.toArray(new Node[0]);
    }

    /* =====================================================================
       THE OVERVIEW (CBK1, 2026-11-26; UX12; mockup 12 of study UX19C since UX22)

       Is the central bank holding prices to its target, what does it hold and
       owe, and what does it set? The verdict is inflation against the target on
       one scale with the policy rate: Inflation & trust, a page of its own until
       UX22, is that card now, its two gauges - inflation on the scale, trust on
       its band - and every figure it had under them. Under it four figures, its
       sheet and its month in three lines, what it sets as six cells (each a door
       to its dial, among them what it lends the city against its ceiling, which
       was Government's), and four doors for its other pages. Money, once Finances'
       page, is docked beside the panel (PageDock), a card of the wide page's own
       column at its foot. Every figure a getter of the model; the colours are Danger's.
       ===================================================================== */

    /** The Overview as mockup 12 draws it (UX22): the verdict, four figures, its sheet and month, what it sets, four doors, and Money docked. */
    private void overviewPage(VBox p, boolean narrow) {
        CentralBank cb = ui.game.getCentralBank();
        // Kept: each section is a scope of its own, so what one makes shifts none of the next one's nodes.
        VBox verdict = Kept.scope("verdict", this::verdictCard);
        bank.target(INFLATION_CARD, verdict);
        p.getChildren().add(verdict);
        p.getChildren().add(Kept.scope("four", this::fourFigures));
        p.getChildren().add(Kept.scope("sheet", () -> sheetCard(cb)));
        p.getChildren().add(Kept.scope("sets", () -> setsBlock(cb)));
        p.getChildren().add(Kept.scope("doors", () -> doorsBehind(cb)));
        if (narrow) {
            if (ui.frame != null) ui.frame.dock.show(OVERVIEW_DOCK, List.of(() -> moneyDock(cb, true)));
        } else {
            p.getChildren().add(Kept.scope("money", () -> moneyDock(cb, false)));
        }
    }

    /** What the verdict says, worked out without drawing it (pure: the probe reads it): its headline, its tone (Danger.inflation), its tag and its sentence. */
    record Verdict(String head, String tone, String tag, String says) { }

    /** Inflation against the target and what the rule makes of it: "Prices rise 9.79% a year, against a 2% target", the gap in points, and the rule, the dial and what people expect. */
    Verdict verdict() {
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        double target = market.getInflationTarget(), rate = market.getPolicyRate(), expected = ui.game.getExpectedInflation();
        boolean known = px.hasRate();
        double rule = dials.wanted(market, known);
        String head = known ? "Prices " + (px.inflation() < 0 ? "fall " : "rise ") + ratePct(Math.abs(px.inflation())) + " a year, against a "
                + DebtManager.targetWords(target) + " target"
                : "A year of prices is not struck yet, against a " + DebtManager.targetWords(target) + " target";
        String tag = known ? BankScreen.pts(CentralBankStatements.inflationGap(px.inflation(), market)) : "no year yet";
        String says;
        if (market.isTied()) says = "The dial is tied to another's rate, " + pct2(rate) + "; people expect " + ratePct(expected) + ".";
        else if (Double.isNaN(rule)) says = "The rule reads a year of prices first. The dial is at " + pct2(rate) + "; people expect " + ratePct(expected) + ".";
        else {
            double gap = rate - rule;
            says = "The rule wants " + ratePct(rule) + " and the dial is at " + pct2(rate)
                    + (Math.abs(gap) < CentralDials.RATE_STEP / 2 ? "" : ", " + points(Math.abs(gap)).replace("+", "") + (gap < 0 ? " under" : " over"))
                    + "; people expect " + ratePct(expected) + ".";
        }
        return new Verdict(head, Danger.inflation(px, target), tag, says);
    }

    /**
     * THE VERDICT (INFLATION & TRUST): prices against the target, over one scale with the policy rate; how far people trust the bank on its band;
     * and every figure of the two as lines. A door here lands on it (INFLATION_CARD).
     */
    private VBox verdictCard() {
        Verdict v = verdict();
        boolean none = Danger.NONE.equals(v.tone());
        Label title = Kept.label(v.head());
        title.setWrapText(true);
        title.setMinWidth(0);
        title.setStyle(Palette.strong(Palette.SIZE_HEADING, none ? Palette.TEXT_HEAD : v.tone()));
        HBox.setHgrow(title, Priority.ALWAYS);
        HBox top = Kept.row(Palette.GAP, title, Kept.scope("tag", () -> chip(v.tag(), none ? Palette.TEXT_LABEL : v.tone())));
        top.setAlignment(Pos.CENTER_LEFT);
        VBox c = Kept.column(8, top, words(v.says(), Palette.SIZE_BODY, Palette.TEXT_LABEL), Kept.scope("scale", this::priceScale),
                Kept.scope("trust", this::trustGauge), Kept.scope("figures", this::inflationLines));
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle(BankScreen.actionStyle(none ? Palette.MONEY : v.tone()));
        return c;
    }

    /**
     * Prices and the policy rate on one scale: the year's inflation and the dial as two bars, the target, what people expect, the year smoothed,
     * what the rule wants and the rate it sets on target as rules across them (ScaleRows stands each name where it does not cover another's).
     */
    private Node priceScale() {
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        Expectations e = ui.game.getExpectations();
        double target = market.getInflationTarget(), rate = market.getPolicyRate(), infl = px.inflation();
        boolean known = px.hasRate();
        double rule = dials.wanted(market, known);
        String tone = Danger.inflation(px, target), ink = Danger.NONE.equals(tone) ? Palette.TEXT_LABEL : tone;
        String smooth = Danger.smoothed(e, px, target);
        List<CentralDials.Mark> rules = new ArrayList<>();
        rules.add(new CentralDials.Mark(target, "target " + DebtManager.targetWords(target), Palette.TEXT_MUTED, true, "The inflation target the rule aims at"));
        rules.add(new CentralDials.Mark(e.getExpectedInflation(), "expected " + ratePct(e.getExpectedInflation()), Palette.TEXT_LABEL, true,
                "What people expect inflation to be: a blend of the target, weighted by how far they trust the bank, and inflation lately"));
        if (known) {
            rules.add(new CentralDials.Mark(e.getSmoothedInflation(), "over a year " + ratePct(e.getSmoothedInflation()), Danger.NONE.equals(smooth) ? Palette.TEXT_LABEL : smooth, true,
                    "Inflation smoothed over a year: what trust in the bank is judged on"));
            rules.add(new CentralDials.Mark(infl, "inflation " + ratePct(infl), ink, false, "Inflation over the last twelve months"));
        }
        if (!Double.isNaN(rule)) rules.add(new CentralDials.Mark(rule, "rule wants " + ratePct(rule), Palette.TEXT_LABEL, true, "What the rule in force wants of the policy rate"));
        rules.add(new CentralDials.Mark(market.neutralRate(), "rule on target " + pct2(market.neutralRate()), Palette.TEXT_MUTED, true,
                "The rate the rule sets once inflation is on its target"));
        double top = Math.max(Math.max(target, rate), Math.max(e.getExpectedInflation(), market.neutralRate()));
        if (known) top = Math.max(top, Math.max(infl, e.getSmoothedInflation()));
        if (!Double.isNaN(rule)) top = Math.max(top, rule);
        Pieces.ScaleRow prices = Pieces.ScaleRow.of("prices", known ? ratePct(infl) : "—",
                known && infl > 0 ? List.of(Pieces.Run.of(0, infl, ink).tip("Inflation over the last twelve months: " + ratePct(infl))) : List.of());
        if (!(known && infl > 0)) prices = prices.empty(!known ? "a year of prices first" : infl < 0 ? "falling " + ratePct(-infl) + " a year" : "no change");
        Pieces.ScaleRow dial = Pieces.ScaleRow.of("the rate", pct2(rate), List.of(Pieces.Run.of(0, rate, Palette.MONEY).tip("The policy rate " + pct2(rate))));
        return CentralDials.scaled(List.of(prices, dial), Math.max(.03, top * 1.25), rules, 70, 80);
    }

    /** TRUST: how far people trust the bank on a band between the least and the most it can be, and PolicyScreen's words for its month. */
    private Node trustGauge() {
        PolicyScreen.AnchorWords w = ui.policyScreen.anchorWords();
        Expectations e = ui.game.getExpectations();
        String tone = Danger.trust(e);
        List<Tick> ticks = List.of(
                new Tick(Expectations.KMIN, Palette.TEXT_MUTED, 2, trust(Expectations.KMIN) + " the least", null),
                new Tick(Expectations.KMAX, Palette.TEXT_MUTED, 2, trust(Expectations.KMAX) + " the most", null));
        Node gauge = segmentBar(List.of(new Segment(w.trust(), Danger.NONE.equals(tone) ? Palette.MONEY : tone, false, null, null,
                "How far people trust the bank: " + trust(w.trust()), null)), 1, ticks, 0, 10);
        return Kept.column(6, cardLine("How far people trust it", trust(ui.game.getCredibility()), tone, PolicyScreen.ANCHOR_INFO), gauge,
                words(FinancesScreen.upFirst(w.move()) + ".", Palette.SIZE_LABEL + 1, w.moveTone()));
    }

    /** Every figure Inflation & trust had, as lines under the gauges: this year's inflation, the target, the gap, the one the rule read, what people expect, the year smoothed, the anchor's words and the real rate. */
    private Node inflationLines() {
        DebtManager ledger = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        Expectations e = ui.game.getExpectations();
        PolicyScreen.AnchorWords w = ui.policyScreen.anchorWords();
        boolean known = px.hasRate();
        double struck = ledger.getStruckInflation();
        String tone = Danger.inflation(px, ledger.getInflationTarget());
        return Kept.column(6,
                cardLine("This year's, over the last twelve months", known ? ratePct(px.inflation()) : "—", tone),
                cardLine("The target it aims for", DebtManager.targetWords(ledger.getInflationTarget()), null),
                cardLine("Off the target, in points", known ? points(CentralBankStatements.inflationGap(px.inflation(), ledger)) : "—", tone),
                cardLine("Struck for the policy rule, at the month's top", Double.isNaN(struck) ? "—" : ratePct(struck), null),
                cardLine("What people expect, a year", ratePct(ui.game.getExpectedInflation()), null),
                cardLine("Inflation smoothed over a year", ratePct(e.getSmoothedInflation()), Danger.smoothed(e, px, ledger.getInflationTarget())),
                line(FinancesScreen.upFirst(w.lean()) + "."),
                muted(w.judged()),
                cardLine("The policy rate, the dial", ratePerYear(ledger.getPolicyRate()), null, PolicyScreen.REAL_DIAL_INFO),
                cardLine("...less what people expect", ratePct(ui.game.getExpectedInflation()), Palette.TEXT_MUTED),
                cardLine("The real rate", points(ui.game.realPolicyRate()), null),
                cardLine("The real rate against the world's", points(ui.game.realRateDifferential()), null, PolicyScreen.REAL_INFO));
    }

    /** Four figures: prices, trust, the dial and the real rate it makes. */
    private Node fourFigures() {
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        Expectations e = ui.game.getExpectations();
        PolicyScreen.AnchorWords w = ui.policyScreen.anchorWords();
        double diff = ui.game.realRateDifferential();
        String holds = market.isTied() ? "tied" : market.isAutopilot() ? "the rule sets it" : "you set it";
        return PanelPieces.figures(capitals(List.of(
                PanelPieces.Figure.of("Inflation", px.hasRate() ? ratePct(px.inflation()) : "—", Danger.inflation(px, market.getInflationTarget()), "the last twelve months")
                        .to("Over the last twelve months, against the target.", null),
                PanelPieces.Figure.of("Trust", trust(e.getCredibility()), Danger.trust(e), w.move())
                        .to(PolicyScreen.ANCHOR_INFO, null),
                PanelPieces.Figure.of("The dial", pct2(market.getPolicyRate()), Danger.NONE, holds)
                        .to("The policy rate, the one number under every other rate.", () -> bank.openCentral(DIALS, CentralDials.RATE)),
                PanelPieces.Figure.of("The real rate", points(ui.game.realPolicyRate()), Danger.NONE,
                        points(Math.abs(diff)).replace("+", "") + (diff >= 0 ? " over" : " under") + " the world's")
                        .to(PolicyScreen.REAL_DIAL_INFO, null))));
    }

    /** One of a card's lines that is a door: its icon, its words over a line of what is in it, and its figure at the right. */
    private Node doorLine(String icon, String title, String sub, String value, String tone, Runnable go) {
        Label t = Kept.label(title);
        t.setWrapText(true);
        t.setMinWidth(0);
        t.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        VBox said = Kept.column(2, t, words(sub, Palette.SIZE_CAPTION + 1, Palette.TEXT_LABEL));
        said.setMinWidth(0);
        HBox.setHgrow(said, Priority.ALWAYS);
        Label v = figure(value, Palette.SIZE_BODY + 1, tone);
        v.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(Palette.GAP, iconSquare(icon, Palette.MONEY, 24, 13), said, v);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-cursor: hand;");
        Kept.give(row.onMouseClickedProperty(), ev -> go.run());
        return row;
    }

    /** A line's parts: "label amount" for each that has something on it. */
    private static void part(List<String> out, String label, double thousands) {
        if (something(thousands)) out.add(label + " " + m(thousands));
    }

    /** ITS SHEET, AND ITS MONTH: what it holds, what it owes (M0) and its month, each a door to the page that takes it apart; its equity at the head, in Danger.equity's tone. */
    private VBox sheetCard(CentralBank cb) {
        double assets = cb.totalAssets(), profit = cb.getStruckProfit();
        double used = CentralBankStatements.ceilingUsed(cb);
        List<String> holds = new ArrayList<>(), owes = new ArrayList<>(), month = new ArrayList<>();
        part(holds, "advances to the commercial bank", cb.getAdvancesToBank());
        if (something(cb.getAdvancesToTreasury())) {
            holds.add("advances to the treasury " + m(cb.getAdvancesToTreasury()) + (Double.isNaN(used) ? "" : ", " + share1(used) + " of its ceiling"));
        }
        part(holds, "the city's paper", cb.getPaperHeld());
        part(holds, "the vault", cb.getVault());
        part(owes, "reserves: the commercial bank's account here", cb.getReserves());
        part(owes, "currency in circulation", cb.getCurrency());
        SectorStatements.Table t = incomeTable(cb);
        part(month, "earned", t.now(CentralBankStatements.I_INCOME));
        part(month, "paid on reserves", t.now(CentralBankStatements.I_EXPENSE));
        part(month, "owed to the treasury at the next press", cb.getToRemit());
        part(month, "a loss added to carry", cb.getLossAdded());
        part(month, "a loss still carried, made good first", cb.getLossCarried());
        String eq = Danger.equity(cb);
        Label equity = words("equity " + m(cb.equity()) + (assets > 0 ? ", " + share1(cb.equity() / assets) + " of what it holds" : ", it holds nothing"),
                Palette.SIZE_LABEL, Danger.NONE.equals(eq) ? Palette.TEXT_LABEL : eq);
        return card(cardHead(Icons.SAFE, Palette.MONEY, "ITS SHEET, AND ITS MONTH",
                        "What it holds, what it owes and what the month made of its profit or loss: a profit goes to the treasury once a loss carried is made good. "
                                + "M0 is every dollar the central bank has made and not taken back; a central bank is not closed by owing more than it holds - it makes "
                                + "the money it owes - but what is missing is money it can never take back.", equity),
                Kept.scope("holds", () -> doorLine(Icons.BANK, "It holds", holds.isEmpty() ? "nothing yet" : String.join(" · ", holds), m(assets), null,
                        () -> openBooks(SHEET_PART))),
                Kept.scope("owes", () -> doorLine(Icons.BANKNOTE, "It owes: M0", owes.isEmpty() ? "nothing yet" : String.join(" · ", owes), m(cb.m0()), null,
                        () -> openBooks(MONEY_PART))),
                Kept.scope("month", () -> doorLine(Icons.COIN, "Its month", month.isEmpty() ? "nothing earned or paid" : String.join(" · ", month), mv(profit),
                        Danger.centralProfit(profit), () -> openBooks(PROFIT_PART))));
    }

    /** WHAT IT SETS: six cells, each the dial's setting and a word, opening The dials at that dial; what it lends the city sits against its ceiling (Danger.advances). */
    private Node setsBlock(CentralBank cb) {
        DebtManager market = ui.game.getDebtManager();
        String hand = market.isTied() ? "tied" : market.isAutopilot() ? "by the rule" : "by hand";
        List<PanelPieces.Figure> six = List.of(
                PanelPieces.Figure.of("The policy rate", pct2(market.getPolicyRate()), Danger.NONE, hand)
                        .to("The policy rate, at its dial.", () -> bank.openCentral(DIALS, CentralDials.RATE)),
                PanelPieces.Figure.of("The target", DebtManager.targetWords(market.getInflationTarget()), Danger.NONE, "a year")
                        .to("The inflation target, at its dial.", () -> bank.openCentral(DIALS, CentralDials.TARGET)),
                PanelPieces.Figure.of("How strictly", market.getStrictness().words, Danger.NONE, "of five")
                        .to("How strictly the target is held, at its dial.", () -> bank.openCentral(DIALS, CentralDials.STRICT)),
                PanelPieces.Figure.of("The term paper", CentralDials.exactShare(cb.getTargetShare()), Danger.NONE, "its share")
                        .to("The share of the term paper it aims at, at its dial.", () -> bank.openCentral(DIALS, CentralDials.HOLDINGS)),
                PanelPieces.Figure.of("Lends the city", m(cb.getAdvancesToTreasury()) + " of " + m(cb.ceiling()), Danger.advances(cb),
                        CentralDials.exactMonths(cb.getAdvancesCeilingMonths()) + " of revenue")
                        .to("What the treasury owes it against the ceiling it advances to, at its dial.", () -> bank.openCentral(DIALS, CentralDials.ADVANCES)),
                PanelPieces.Figure.of("The currency", ui.game.getForeignAccounts().getRegime().words, Danger.NONE, "of five ways")
                        .to("How the currency is set, at its dial.", () -> bank.openCentral(DIALS, CentralDials.CURRENCY)));
        return Kept.column(Palette.GAP, sectionHead("WHAT IT SETS", muted("a click opens The dials at that dial")),
                Kept.scope("first", () -> PanelPieces.figures(capitals(six.subList(0, 3)))),
                Kept.scope("second", () -> PanelPieces.figures(capitals(six.subList(3, 6)))));
    }

    /**
     * THE DOORS for its other pages: its dials, its books, its holdings and its history, each with its headline. Holdings is a door only once it holds
     * or has traded the city's paper, as its chip is (a page with nothing on it is not offered).
     */
    private Node doorsBehind(CentralBank cb) {
        boolean narrow = ui.narrowNow();
        List<String[]> doors = new ArrayList<>();
        doors.add(new String[] {DIALS, Icons.POLICY, pct2(ui.game.getDebtManager().getPolicyRate()), "the rule, the target, the currency"});
        doors.add(new String[] {BOOKS, Icons.FINANCES, m(cb.totalAssets()), "its income, its sheet, money"});
        if (hasHoldings()) doors.add(new String[] {HOLDINGS, Icons.SAFE, m(cb.getPaperHeld()), "the city's paper it holds"});
        doors.add(new String[] {HISTORY, Icons.REPORTS, CityCalendar.formatShort(ui.game.getMonth()), "the rate, prices, trust"});
        int across = narrow ? 2 : doors.size();
        GridPane grid = equalColumns(across, TILE_GAP);
        for (int i = 0; i < doors.size(); i++) {
            String[] d = doors.get(i);
            VBox c = Kept.scope(d[0], () -> doorTile(d[1], d[0], d[2], d[3], () -> bank.openCentral(d[0])));
            GridPane.setFillHeight(c, true);
            c.setMaxHeight(Double.MAX_VALUE);
            grid.add(c, i % across, i / across);
        }
        return grid;
    }

    /** One door: its icon and its headline, its name, and a line of what is behind it. */
    private VBox doorTile(String icon, String name, String headline, String sub, Runnable go) {
        Label fig = figure(headline, Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD);
        fig.setWrapText(true);
        fig.setMinWidth(0);
        Label nm = Kept.label(name);
        nm.setWrapText(true);
        nm.setMinWidth(0);
        nm.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        VBox c = doorCard(go, Kept.row(Palette.GAP, iconSquare(icon, Palette.MONEY, 24, 13), fig), nm, words(sub, Palette.SIZE_CAPTION + 1, Palette.TEXT_LABEL));
        c.setSpacing(4);
        return c;
    }

    /**
     * MONEY, docked (mockup 12, moved from Finances): what the public holds and what the central bank has made, the month's, as figures; what the
     * public holds as a bar of its parts; and the month's M0 made and destroyed, with what it has printed and remitted since founding. Docked
     * beside the panel, a card of the wide page's own column; the Money page itself stays, behind the door at its head.
     */
    private VBox moneyDock(CentralBank cb, boolean docked) {
        Game g = ui.game;
        SectorStatements.Table t = moneyTable(cb);
        Node figures = Kept.scope("figures", () -> PanelPieces.figures(capitals(List.of(
                PanelPieces.Figure.of("The public holds", m(g.getM2()), Danger.NONE, "M2"),
                PanelPieces.Figure.of("It has made", m(cb.m0()), Danger.NONE, "M0"),
                PanelPieces.Figure.of("This month", mv(cb.getM0Moved()), Danger.NONE, "M0 moved")))));
        VBox held = Kept.column(6, sectionHead("WHAT THE PUBLIC HOLDS", muted(m(g.getM2()))));
        held.getChildren().addAll(publicRows(cb));
        VBox made = Kept.column(4, sectionHead("M0 THIS MONTH", muted("made and destroyed")),
                Kept.scope("made", () -> cardLine("Made", mv(t.now(CentralBankStatements.M_MADE)), null)),
                Kept.scope("destroyed", () -> cardLine("Destroyed", mv(t.now(CentralBankStatements.M_DESTROYED)), null)),
                muted("Since founding: printed for the treasury " + m(cb.getPrintedLifetime()) + ", remitted to it " + m(cb.getRemittedLifetime()) + "."));
        return PanelPieces.dockCard(Icons.BANKNOTE, Palette.MONEY, "MONEY",
                Kept.scope("door", () -> door("Its money, in full", Palette.ACCENT, () -> openBooks(MONEY_PART))), docked, figures, held, made);
    }

    /* =====================================================================
       ITS BOOKS (CBK1, 2026-11-26; one page, Picture | Statement, UX22:
       mockup 17 of study UX19C)

       Income, Balance sheet and Money were three pages; they are the three
       parts of one page now, each a place a jump chip, and the old name of the
       page, lands on. The switch (a field of the sector screens', one choice
       with theirs) names the view. The Statement is the three
       CentralBankStatements tables as the commercial bank's are drawn
       (BankScreen.statementBlock(), UX22): the card of the statement with its
       toolbar, every line, subtotal and total of today's, each statement
       against the comparison its model carries - the income against last
       month, the sheet against a year ago, the money made and destroyed
       against last month - and the change, in Wide the share; lines at nothing
       are left off as StatementView.nil() leaves them and shown dimmed behind
       the statement's "lines at nothing". Its ratios are beside it. The Picture
       is what each of the three pages drew over its statement: the ratios of
       each, and the money's cards. Each bottom line is the bank's own figure;
       CentralBankStatementCheck holds the sums. A statement with nothing on it,
       this month or last, is one line (UX12), in either view.
       ===================================================================== */
    /** Whether a statement's row has something on it, in either column. */
    private static boolean either(SectorStatements.Table t, String row) {
        SectorStatements.Row r = t.row(row);
        return r != null && (something(r.now()) || something(r.then()));
    }

    /** Whether its income statement has a line of income or expense this month or last: with none it is a line of words. */
    static boolean earnsOrPays(SectorStatements.Table t) {
        return either(t, CentralBankStatements.I_INCOME) || either(t, CentralBankStatements.I_EXPENSE) || either(t, CentralBankStatements.I_PROFIT);
    }

    /**
     * Its books, in the view the switch names (UX22, mockup 17): the jump chips, then the three parts, each the Picture's or the Statement's. The part
     * is a Kept scope keyed by the view it draws, so the one view never hands its node to the other's, and the jump chips and the old names of the three
     * pages land on the part's node.
     */
    private void booksPage(VBox p, boolean narrow) {
        CentralBank cb = ui.game.getCentralBank();
        DebtManager ledger = ui.game.getDebtManager();
        boolean statement = ui.sectorScreen.statementView;
        p.getChildren().add(Kept.scope("jump", this::jumpRow));
        VBox profit = Kept.scope(statement ? "statement:profit" : "picture:profit", () -> statement ? profitStatement(cb) : profitPicture(cb));
        VBox sheet = Kept.scope(statement ? "statement:sheet" : "picture:sheet", () -> statement ? sheetStatement(cb, ledger) : sheetPicture(cb, ledger));
        VBox money = Kept.scope(statement ? "statement:money" : "picture:money", () -> statement ? moneyStatement(cb) : moneyPicture(cb, ledger, narrow));
        bank.target(PROFIT_PART, profit);
        bank.target(SHEET_PART, sheet);
        bank.target(MONEY_PART, money);
        p.getChildren().addAll(profit, sheet, money);
    }

    /** The chips that jump to each part - Profit, The sheet, Money (Profit or loss and Financial position over the Statement) - the one last landed on lit. */
    private VBox jumpRow() {
        String[] words = ui.sectorScreen.statementView ? STATEMENT_JUMPS : PICTURE_JUMPS;
        int lit = java.util.Arrays.asList(PARTS).indexOf(booksPart);
        return Kept.column(Palette.GAP_TIGHT, chipStrip(words, JUMP_ICONS, words[Math.max(0, lit)], Palette.SIZE_LABEL,
                name -> openBooks(PARTS[java.util.Arrays.asList(words).indexOf(name)])));
    }

    /** The income statement as its page passes it: what it earned and paid, the vault's interest beside it. */
    private SectorStatements.Table incomeTable(CentralBank cb) {
        return CentralBankStatements.income(cb, ui.game.getForeignAccounts().getVaultInterest(), ui.game.getDenomination().getUnit());
    }

    /** The balance sheet as its page passes it: the paper at the market's price, and the mark between that and face. */
    private SectorStatements.Table sheetTable(CentralBank cb, DebtManager ledger) {
        return CentralBankStatements.sheet(cb, ledger.centralBankMarketValue(), ledger.centralBankMarkGain(), ui.game.getDenomination().getUnit());
    }

    private SectorStatements.Table moneyTable(CentralBank cb) {
        return CentralBankStatements.money(cb, ui.game.getDenomination().getUnit());
    }

    /** Whether it holds something or owes something, this month or a year ago: with neither its sheet is a line of words. */
    private static boolean holdsOrOwes(SectorStatements.Table t) {
        return either(t, CentralBankStatements.S_ASSETS) || either(t, CentralBankStatements.S_LIABILITIES);
    }

    /** Whether it made or destroyed any money, this month or last: with none its money is a line of words. */
    private static boolean madeOrDestroyed(SectorStatements.Table t) {
        return either(t, CentralBankStatements.M_MADE) || either(t, CentralBankStatements.M_DESTROYED) || either(t, CentralBankStatements.M_REST);
    }

    /** What the income statement is when nothing was earned or paid: one line, and the few figures there still are (a loss carried, the vault's interest, what it remitted). */
    private VBox nothingEarned(CentralBank cb, SectorStatements.Table t) {
        boolean ever = something(cb.getLossCarried()) || something(cb.getRemittedLifetime()) || something(cb.getRemittanceDue());
        List<Node> rows = new ArrayList<>();
        money(rows, "A loss still carried, made good from profit first", cb.getLossCarried(), Palette.WARN);
        money(rows, "The vault's interest, which stays in the vault", t.now(CentralBankStatements.I_VAULT_INTEREST), null);
        money(rows, "Remitted to the treasury since founding", cb.getRemittedLifetime(), null);
        VBox c = folded(ever ? "Nothing earned or paid, this month or last." : "Nothing earned or paid yet.", null, null);
        if (!rows.isEmpty()) c.getChildren().add(Kept.scope("rows", () -> card(rows.toArray(new Node[0]))));
        return c;
    }

    /* ----- the Picture: what each of the three pages drew over its statement ----- */

    /** Its profit, the Picture's first part: its ratios; one line with nothing earned or paid. */
    private VBox profitPicture(CentralBank cb) {
        SectorStatements.Table t = incomeTable(cb);
        VBox part = Kept.column(Palette.GAP, cardHead(Icons.COIN, Palette.MONEY, "ITS PROFIT",
                "What it earned and paid this month, read as ratios; the statement of it is under Statement.", null));
        if (!earnsOrPays(t)) part.getChildren().add(Kept.scope("nothing", () -> nothingEarned(cb, t)));
        else part.getChildren().add(Kept.scope("ratios", () -> incomeRatios(cb, t)));
        return part;
    }

    /** Its sheet, the Picture's second part: its ratios; one line while it holds and owes nothing. */
    private VBox sheetPicture(CentralBank cb, DebtManager ledger) {
        VBox part = Kept.column(Palette.GAP, cardHead(Icons.FINANCES, Palette.MONEY, "ITS SHEET",
                "What it holds and owes as the month closed, read as ratios; the statement of it is under Statement.", null));
        if (!holdsOrOwes(sheetTable(cb, ledger))) part.getChildren().add(Kept.scope("nothing", () -> folded("It holds nothing and owes nothing.", null, null)));
        else part.getChildren().add(Kept.scope("ratios", () -> sheetRatios(cb, ledger)));
        return part;
    }

    /** Its money, the Picture's third part: its ratios, then the cards - M0 in its parts, M2 against M0, what the public holds, M2 and M0 as a chart, the vault's and the gold's once they have something, and since founding. */
    private VBox moneyPicture(CentralBank cb, DebtManager ledger, boolean narrow) {
        VBox part = Kept.column(Palette.GAP, cardHead(Icons.BANKNOTE, Palette.MONEY, "MONEY MADE AND DESTROYED",
                "What it made and took back this month, read as ratios, and where M0 stands; the statement of it is under Statement.", null));
        if (!madeOrDestroyed(moneyTable(cb))) {
            part.getChildren().add(Kept.scope("nothing", () -> folded("No money made or destroyed, this month or last.", null, null)));
        } else {
            part.getChildren().add(Kept.scope("ratios", () -> moneyRatios(cb)));
        }
        List<VBox> cards = new ArrayList<>();
        cards.add(Kept.scope("parts", () -> partsCard(cb)));
        cards.add(Kept.scope("m2", () -> againstM2Card(cb)));
        cards.add(Kept.scope("public", () -> publicCard(cb)));
        // Finances' Money page had M2 and M0 as a chart (UX22: it is drawn here, as History's is); a city too young to have a history draws none.
        if (hasHistory()) {
            HistorySave h = ui.game.getHistorySave();
            chart(cards, "m2 chart", "M2 AND M0", h, new String[] {"m2", "m0"}, new String[] {"M2", "M0"}, new String[] {Palette.ACCENT, Palette.PEOPLE}, "money", narrow);
        }
        if (something(cb.getVault()) || something(cb.getDollarsBoughtLifetime()) || something(cb.vaultSpent())) {
            cards.add(Kept.parkedScope("vault", () -> vaultCard(cb, ledger)));
        }
        if (something(cb.getGoldMintedLifetime()) || something(cb.getGoldRedeemedLifetime()) || something(cb.getGoldRedeemDue())) {
            cards.add(Kept.parkedScope("gold", () -> goldCard(cb)));
        }
        cards.add(Kept.scope("founding", () -> madeSinceFoundingCard(cb)));
        part.getChildren().add(Kept.scope("cards", () -> PanelPieces.cards(narrow, 2, cards)));
        return part;
    }

    /* ----- the Statement: the three CentralBankStatements tables, each against the comparison its model carries ----- */

    /** The income statement, against last month, its ratios beside it; one line with nothing earned or paid. */
    private VBox profitStatement(CentralBank cb) {
        SectorStatements.Table t = incomeTable(cb);
        VBox part = Kept.column(Palette.GAP);
        if (!earnsOrPays(t)) {
            part.getChildren().add(Kept.scope("nothing", () -> nothingEarned(cb, t)));
        } else {
            part.getChildren().add(Kept.scope("block", () -> statementBlock(t, "cb:income", NIL_INCOME, BankScreen.LAST_MONTH, "of income", CentralBankStatements.I_INCOME,
                    "For the month of " + CityCalendar.format(ui.game.getMonth()), CentralBankScreen::incomeSaid, incomeRatios(cb, t),
                    cb.knowsLastMonth() ? null : "Last month is kept from the second month the central bank has filed, so it reads — until then.")));
        }
        return part;
    }

    /** The balance sheet, against a year ago, its ratios beside it; one line while it holds and owes nothing. */
    private VBox sheetStatement(CentralBank cb, DebtManager ledger) {
        SectorStatements.Table t = sheetTable(cb, ledger);
        VBox part = Kept.column(Palette.GAP);
        if (!holdsOrOwes(t)) {
            part.getChildren().add(Kept.scope("nothing", () -> folded("It holds nothing and owes nothing.", null, null)));
        } else {
            part.getChildren().add(Kept.scope("block", () -> statementBlock(t, "cb:sheet", NIL_SHEET, BankScreen.A_YEAR_AGO, "of assets", CentralBankStatements.S_ASSETS,
                    "As " + CityCalendar.format(ui.game.getMonth()) + " closed", CentralBankScreen::sheetSaid, sheetRatios(cb, ledger),
                    cb.knowsYearAgo() ? null : "A year ago is kept from the first month played in this build, so it reads — until the city has lived a year of them.")));
        }
        return part;
    }

    /** The money made and destroyed, against last month as money(cb) has it, its ratios beside it; one line with none made or destroyed. */
    private VBox moneyStatement(CentralBank cb) {
        SectorStatements.Table t = moneyTable(cb);
        VBox part = Kept.column(Palette.GAP);
        if (!madeOrDestroyed(t)) {
            part.getChildren().add(Kept.scope("nothing", () -> folded("No money made or destroyed, this month or last.", null, null)));
        } else {
            part.getChildren().add(Kept.scope("block", () -> statementBlock(t, "cb:money", NIL_MONEY, BankScreen.LAST_MONTH, "of money made", CentralBankStatements.M_MADE,
                    "For the month of " + CityCalendar.format(ui.game.getMonth()), CentralBankScreen::moneySaid, moneyRatios(cb),
                    cb.knowsLastMonth() ? null : "Last month is kept from the second month the central bank has filed, so it reads — until then.")));
        }
        return part;
    }

    /**
     * A statement as the commercial bank's Statement draws its own (BankScreen.statementBlock()): the title block, the toolbar (the change and the
     * share, Wide) and the table in a card, under it "lines at nothing" - how many the statement leaves off, and the way to show them dimmed in their
     * places - and the ratios beside it. It always draws the one comparison its model carries, headed as the model has it.
     */
    private VBox statementBlock(SectorStatements.Table t, String key, String nilKey, String thenWord, String shareWord, String baseRow,
                                String period, java.util.function.Function<String, String> info, Node ratios, String caption) {
        SectorScreen sectors = ui.sectorScreen;
        Formats.Unit unit = SectorStatements.unit(t);
        boolean narrow = StatementView.narrow();
        StatementView.Columns c = sectors.columns(shareWord);
        boolean showNil = openLines.contains(nilKey);
        VBox table = StatementView.table(t, key, "this month", thenWord, c, t.now(baseRow), t.row(baseRow).then(), openLines, null, info, ui::redraw, showNil);
        VBox card = StatementView.card(StatementView.titleBlock("The central bank", t.title(), period, unit),
                narrow ? null : StatementView.toolbar(c, () -> { sectors.showChange = !sectors.showChange; ui.redraw(); },
                        () -> { sectors.showShare = !sectors.showShare; ui.redraw(); }, null, null), table);
        int nil = StatementView.nilCount(t, c);
        if (nil > 0) card.getChildren().add(Kept.scope("nil", () -> nilButton(nilKey, nil, showNil)));
        VBox block = Kept.column(Palette.GAP, StatementView.beside(card, ratios));
        if (caption != null) block.getChildren().add(Kept.scope("caption", () -> SectorScreen.caption(caption, Palette.TEXT_MUTED)));
        return block;
    }

    /** A statement's "lines at nothing": how many it leaves off, and the press that shows them dimmed in their places (and puts them away again). */
    private Button nilButton(String key, int count, boolean open) {
        Button b = Kept.of(Button.class, Button::new);
        b.setText("lines at nothing " + count + (open ? "  ▾" : "  ▸"));
        b.setStyle(Palette.words(Palette.SIZE_LABEL, open ? Palette.TEXT_HEAD : Palette.TEXT_LABEL) + " -fx-background-color: transparent;"
                + " -fx-padding: 2 0 2 0; -fx-cursor: hand;");
        Kept.give(b.onActionProperty(), e -> {
            if (!openLines.remove(key)) openLines.add(key);
            bank.showBankMenu();
        });
        return b;
    }

    /** A part over its whole as a share, "—" with no whole. */
    private static String of(double part, double whole) {
        return whole > 0 ? share1(part / whole) : "—";
    }

    /**
     * The income statement's ratios: its return on what it holds, each source's share of what it earned, what its
     * reserves cost, how much of the profit goes to the treasury, and the loss it still carries.
     */
    private VBox incomeRatios(CentralBank cb, SectorStatements.Table t) {
        double earned = t.now(CentralBankStatements.I_INCOME);
        double assets = cb.totalAssets();
        double profit = cb.getStruckProfit();
        List<Node> rows = new ArrayList<>();
        ratio(rows, profit, "Return on its assets", assets > 0 ? ratePerYear(profit * 12 / assets) : "—",
                profit < 0 ? Palette.BAD : Palette.TEXT_LABEL,
                "This month's profit over everything it holds, a year at this month's.");
        ratio(rows, cb.thisMonth(CentralBank.Line.WINDOW_INTEREST), "The window, of what it earned", of(cb.thisMonth(CentralBank.Line.WINDOW_INTEREST), earned),
                Palette.TEXT_LABEL, "The interest the commercial bank paid on what it borrowed here, over what it earned.");
        ratio(rows, cb.thisMonth(CentralBank.Line.ADVANCES_INTEREST), "Its advances, of what it earned", of(cb.thisMonth(CentralBank.Line.ADVANCES_INTEREST), earned),
                Palette.TEXT_LABEL, "The interest the treasury paid on what the central bank advanced it, over what it earned.");
        ratio(rows, cb.thisMonth(CentralBank.Line.PAPER_COUPONS), "Coupons, of what it earned", of(cb.thisMonth(CentralBank.Line.PAPER_COUPONS), earned),
                Palette.TEXT_LABEL, "The coupons on the city's paper it holds, over what it earned.");
        ratio(rows, cb.thisMonth(CentralBank.Line.PAPER_GAINS), "Gains on its paper, of what it earned", of(cb.thisMonth(CentralBank.Line.PAPER_GAINS), earned),
                Palette.TEXT_LABEL, "A gain or loss on paper sold or called, against what it carried it at, over what it earned.");
        ratio(rows, cb.thisMonth(CentralBank.Line.PAPER_ACCRETED), "Its premium amortised, of what it earned",
                of(cb.thisMonth(CentralBank.Line.PAPER_ACCRETED), earned), Palette.TEXT_LABEL,
                "This month's step on the premium it paid over face, below nothing (a discount it bought at accretes above), over what it earned.");
        ratio(rows, cb.thisMonth(CentralBank.Line.RESERVES_INTEREST), "Reserves' interest, of what it earned", of(cb.thisMonth(CentralBank.Line.RESERVES_INTEREST), earned),
                Palette.TEXT_LABEL, "What it paid the commercial bank on the reserves it keeps here, over what it earned.");
        ratio(rows, cb.getToRemit(), "Owed the treasury, of its profit", profit > 0 ? share1(cb.getToRemit() / profit) : "—",
                Palette.TEXT_LABEL, "What the strike left to remit, over the month's profit: the rest made good a loss carried.");
        ratio(rows, cb.getLossCarried(), "A loss still carried", m(cb.getLossCarried()),
                cb.getLossCarried() > 0 ? Palette.WARN : Palette.TEXT_LABEL,
                "Made good from future profit before anything more is remitted.");
        return ratios(rows);
    }

    /** The balance sheet's ratios: its equity and its paper over its assets, its draw on the treasury's ceiling, the parts of M0, its vault, and the market's mark on its paper. */
    private VBox sheetRatios(CentralBank cb, DebtManager ledger) {
        double assets = cb.totalAssets();
        double ceiling = CentralBankStatements.ceilingUsed(cb);
        double mark = ledger.centralBankMarkGain();
        List<Node> rows = new ArrayList<>();
        ratio(rows, cb.equity(), "Equity, of its assets", of(cb.equity(), assets), cb.equity() < 0 ? Palette.BAD : Palette.TEXT_LABEL,
                "What it owns past what it owes, over everything it owns.");
        ratio(rows, cb.getPaperCarried(), "Its paper, of its assets", of(cb.getPaperCarried(), assets), Palette.TEXT_LABEL,
                "The city's paper it holds, as it carries it (at amortised cost), over everything it owns.");
        ratio(rows, cb.getVault(), "The vault, of its assets", of(cb.getVault(), assets), Palette.TEXT_LABEL, null);
        ratio(rows, cb.getAdvancesToTreasury(), "Its advances, of the ceiling", Double.isNaN(ceiling) ? "—" : share1(ceiling), Palette.TEXT_LABEL,
                "What it has advanced the treasury over the most the treasury may owe it.");
        ratio(rows, cb.m0(), "M0, of its assets", of(cb.m0(), assets), Palette.TEXT_LABEL, null);
        ratio(rows, cb.getReserves(), "Reserves, of M0", of(cb.getReserves(), cb.m0()), Palette.TEXT_LABEL,
                "The commercial bank's account here, over every dollar made and not taken back.");
        ratio(rows, cb.getCurrency(), "Currency, of M0", of(cb.getCurrency(), cb.m0()), Palette.TEXT_LABEL, null);
        ratio(rows, mark, "Its paper, at market against its cost", mv(mark), mark < 0 ? Palette.WARN : Palette.TEXT_LABEL,
                "What the market would pay for the paper it holds, less what it carries it at (its amortised cost): unbooked, so it is not in the equity.");
        return ratios(rows);
    }

    /** The money statement's ratios: what was made and what was destroyed against the M0 the month opened with, and what M0 moved by. */
    private VBox moneyRatios(CentralBank cb) {
        List<Node> rows = new ArrayList<>();
        ratio(rows, cb.getIssued(), "Made, of the M0 it opened with", of(cb.getIssued(), cb.getM0AtStart()), Palette.TEXT_LABEL,
                "Every flow that made money this month, over M0 as the month opened.");
        ratio(rows, cb.getRetired(), "Destroyed, of the M0 it opened with", of(cb.getRetired(), cb.getM0AtStart()), Palette.TEXT_LABEL,
                "Every flow that took money back this month, over M0 as the month opened.");
        ratio(rows, cb.getM0Moved(), "M0 moved by", mv(cb.getM0Moved()), Palette.TEXT_LABEL,
                "What was made less what was destroyed.");
        return ratios(rows);
    }

    /** One of a book's ratios; in the panel one of nothing is left out (UX12), as its statement's lines of nothing are. */
    private void ratio(List<Node> rows, double amount, String name, String value, String tone, String info) {
        if (ui.narrowNow() && !something(amount)) return;
        rows.add(Kept.scope(name, () -> SectorScreen.ratioRow(name, value, tone, info)));
    }

    /** A book's ratios in their column: the panel's whole width, or beside the statement. */
    private VBox ratios(List<Node> rows) {
        return ui.narrowNow() ? SectorScreen.ratioColumn(PanelPieces.WIDE, PanelPieces.WIDE, "READ AS RATIOS", rows.toArray(new Node[0]))
                : SectorScreen.ratioColumn("READ AS RATIOS", rows.toArray(new Node[0]));
    }

    /** An (i) for a row of the income statement, by its id; null for a row that needs none. */
    private static String incomeSaid(String id) {
        return switch (id) {
            case CentralBankStatements.I_WINDOW -> "What the commercial bank paid on what it borrowed here overnight. "
                    + "Money paid to the central bank is money taken out of M0.";
            case CentralBankStatements.I_ADVANCES -> "What the treasury paid on what the central bank advanced it.";
            case CentralBankStatements.I_COUPONS -> "The coupons on the city's paper it holds.";
            case CentralBankStatements.I_GAINS -> "A gain or loss on the paper it holds against its face, as the month "
                    + "struck it; a loss is below nothing.";
            case CentralBankStatements.I_RESERVES -> "What it pays the commercial bank on the reserves it keeps here. "
                    + "It pays in new money, so it adds to M0.";
            case CentralBankStatements.I_TO_REMIT -> "A central bank keeps no profit: what is left once a loss carried is "
                    + "made good is owed to the treasury and paid at the next press.";
            case CentralBankStatements.I_KEPT -> "Nothing in every month: the profit goes to the treasury or makes good "
                    + "a loss, and a loss is carried, never kept.";
            case CentralBankStatements.I_VAULT_INTEREST -> "Interest on the foreign reserves in the vault stays in the "
                    + "vault; it is not in the profit that is remitted.";
            default -> null;
        };
    }

    /** An (i) for a row of the balance sheet, by its id; null for a row that needs none. */
    private static String sheetSaid(String id) {
        return switch (id) {
            case CentralBankStatements.S_TREASURY -> "What it has printed for the treasury and not been repaid.";
            case CentralBankStatements.S_PAPER -> "The city's paper it holds, at face.";
            case CentralBankStatements.S_VAULT -> "The foreign reserves it holds, at the month's rate.";
            case CentralBankStatements.S_RESERVES -> "The commercial bank's account here: money it owes the commercial bank.";
            case CentralBankStatements.S_CURRENCY -> "The currency in circulation: money it owes whoever holds it.";
            case CentralBankStatements.S_LIABILITIES -> "M0: every dollar it has made and not taken back.";
            case CentralBankStatements.S_AT_MARKET -> "What the market would pay today for the paper it holds.";
            default -> null;
        };
    }

    /** An (i) for a row of the money statement, by its id; null for a row that needs none. */
    private static String moneySaid(String id) {
        return switch (id) {
            case CentralBankStatements.M_MOVED -> "What was made less what was destroyed.";
            case CentralBankStatements.M_REST -> "Only a reform in the month - a new unit of money - leaves anything "
                    + "between M0 as it opened and as it closed.";
            default -> null;
        };
    }

    /** Months left in words: "7.5 months", "4.2 years"; "—" with none. */
    private static String monthsLeft(double months) {
        if (!(months > 0)) return "—";
        return months >= 24 ? String.format("%.1f years", months / 12) : String.format("%.1f months", months);
    }

    /* =====================================================================
       HOLDINGS (CBK1, 2026-11-26)

       What paper does the central bank hold, when does each piece fall due,
       and what would the market pay for it today? Four figures; a ladder of
       the paper by the months it has left, at face and at market, with the
       gain or loss between; its book at market and the months left on average;
       what it bought and sold this month, and since founding; and what its
       holdings take off the long rates. Every figure a getter on CentralBank
       or DebtManager, the ladder CentralBankStatements.ladder(). A bank that
       has never held any is one line and the door to the dial (UX12): it was
       28 rows of $0.
       ===================================================================== */

    /** The terms whose premium and compression the Holdings page lists, in months: a year, five, ten and thirty. */
    private static final int[] CURVE_TERMS = {12, 60, 120, 360};

    /** The Holdings page: its figures, the ladder, then the cards there is something on. */
    private void holdingsPage(VBox p, boolean narrow) {
        CentralBank cb = ui.game.getCentralBank();
        DebtManager ledger = ui.game.getDebtManager();
        if (!hasHoldings()) {
            p.getChildren().add(Kept.scope("nothing", () -> folded("It holds none of the city's paper, and has never bought any.",
                    "Its share of the term paper", () -> bank.openCentral(DIALS, CentralDials.HOLDINGS))));
            return;
        }
        boolean holds = something(cb.getPaperHeld());
        p.getChildren().add(Kept.scope("figures", () -> PanelPieces.figures(holdingsFigures(cb, ledger))));
        if (holds) p.getChildren().add(Kept.scope("ladder", () -> ladderCard(ledger)));
        List<VBox> cards = new ArrayList<>();
        if (holds) cards.add(Kept.scope("book", () -> bookCard(cb, ledger)));
        cards.add(Kept.scope("month", () -> boughtThisMonthCard(cb)));
        cards.add(Kept.scope("founding", () -> boughtSinceFoundingCard(cb)));
        if (holds) cards.add(Kept.scope("curve", () -> curveCard(ledger)));
        p.getChildren().add(Kept.scope("cards", () -> PanelPieces.cards(narrow, 2, cards)));
    }

    /** What it holds at face and of the city's paper, and where its dial aims: the Holdings page's four. */
    private List<PanelPieces.Figure> holdingsFigures(CentralBank cb, DebtManager ledger) {
        return capitals(List.of(
                PanelPieces.Figure.of("It holds", m(cb.getPaperHeld()), Danger.NONE, "at face"),
                PanelPieces.Figure.of("Of the term paper", share1(ledger.centralBankShareOfTerm()), Danger.NONE, null),
                PanelPieces.Figure.of("Of all of it", share1(ledger.centralBankShareOfPaper()), Danger.NONE, null),
                PanelPieces.Figure.of("It aims at", CentralDials.exactShare(cb.getTargetShare()), Danger.NONE, "of the term paper")
                        .to("Its share of the term paper, on its dials.", () -> bank.openCentral(DIALS, CentralDials.HOLDINGS))));
    }

    /** ITS PAPER, BY WHEN IT MATURES: the ladder as a table. */
    private VBox ladderCard(DebtManager ledger) {
        List<CentralBankStatements.Rung> rungs = CentralBankStatements.ladder(ledger);
        Formats.Unit unit = Formats.Unit.ofRows(rungs.stream().flatMapToDouble(r -> java.util.stream.DoubleStream.of(r.face(), r.market(), r.gain())).toArray());
        return card(cardHead(Icons.SAFE, Palette.MONEY, "ITS PAPER, BY WHEN IT MATURES",
                "Every piece of the city's paper it holds, grouped by the months it has left. At face is what the treasury owes it; "
                        + "at market is what the market would pay for its share today, on the curve as it stands, so a piece "
                        + "that pays less than today's rates is worth less than face. The gain or loss is what the market would "
                        + "pay less what the central bank carries it at, below nothing in red: it carries its paper at amortised "
                        + "cost, its face and the premium it paid over face earned off over the paper's life. Nothing here is booked.",
                BankScreen.quiet(unit.rounded())), Kept.scope("table", () -> ladderTable(rungs, unit)));
    }

    /** The ladder: a row to a rung, the last "Every piece", in the table pieces the commercial bank's lending tables use. */
    private static GridPane ladderTable(List<CentralBankStatements.Rung> rungs, Formats.Unit unit) {
        GridPane t = grid(new double[] {150, 100, 100, 110}, rightAfterFirst(4));
        gridHead(t, "it matures in", "at face", "at market", "gain on its cost");
        int row = 1;
        for (CentralBankStatements.Rung r : rungs) {
            String tone = row == rungs.size() ? Palette.TEXT_HEAD : Palette.TEXT_BODY;
            t.add(gridCell(r.label(), tone, Palette.SIZE_CAPTION, false), 0, row);
            t.add(gridCell(something(r.face()) ? Formats.cell(r.face(), unit) : "—", something(r.face()) ? tone : Palette.TEXT_SPENT,
                    Palette.SIZE_CAPTION, true), 1, row);
            t.add(gridCell(something(r.market()) ? Formats.cell(r.market(), unit) : "—", something(r.market()) ? tone : Palette.TEXT_SPENT,
                    Palette.SIZE_CAPTION, true), 2, row);
            t.add(gridCell(something(r.gain()) ? StatementView.change(r.gain(), unit) : "—",
                    !something(r.gain()) ? Palette.TEXT_SPENT : r.gain() < 0 ? Palette.BAD : tone, Palette.SIZE_CAPTION, true), 3, row);
            row++;
        }
        return t;
    }

    /** ITS BOOK AT MARKET: its paper at face and at market, the mark between, the months left on average. */
    private VBox bookCard(CentralBank cb, DebtManager ledger) {
        double mark = ledger.centralBankMarkGain();
        return card(cardHead(Icons.COIN, Palette.MONEY, "ITS BOOK AT MARKET",
                        "What the market would pay today for every piece it holds, against what the treasury owes it. The months "
                                + "left are the average of its pieces', weighted by their face.", null),
                cardLine("As it carries it, at amortised cost", m(cb.getPaperCarried()), null),
                cardLine("At market, what the market would pay", m(ledger.centralBankMarketValue()), null),
                cardLine("The mark: market less what it carries", mv(mark), something(mark) && mark < 0 ? Palette.BAD : null),
                cardLine("Months left, on average", monthsLeft(ledger.centralBankMonthsLeft()), null),
                muted("It carries the paper at amortised cost: its face, and the premium it paid over face earned off over the "
                        + "paper's life. The mark is not booked, so it is not in the equity on the balance sheet."));
    }

    /** BOUGHT AND SOLD THIS MONTH: what it paid for paper and from whom, what it sold, what the paper paid it, and the gains: the lines there is something on. */
    private VBox boughtThisMonthCard(CentralBank cb) {
        List<Node> rows = new ArrayList<>();
        money(rows, "Bought: what it paid", cb.getBoughtPaper(), null);
        money(rows, "...the commercial bank", cb.getBoughtFromBank(), Palette.TEXT_MUTED);
        money(rows, "...the families", cb.getBoughtFromHouseholds(), Palette.TEXT_MUTED);
        money(rows, "...abroad", cb.getBoughtFromWorld(), Palette.TEXT_MUTED);
        money(rows, "...the treasury, at issue", cb.getBoughtAtIssue(), Palette.TEXT_MUTED);
        money(rows, "...for a par of", cb.getParAtIssue(), Palette.TEXT_MUTED);
        money(rows, "Sold: what it was paid", cb.getSoldPaper(), null);
        money(rows, "Coupons paid it", cb.getPaperCoupons(), null);
        money(rows, "Principal repaid", cb.getPaperRedeemed(), null);
        if (something(cb.getPaperGains())) {
            rows.add(Kept.scope("gains", () -> cardLine("Gains on the paper", mv(cb.getPaperGains()), cb.getPaperGains() < 0 ? Palette.BAD : null)));
        }
        return card(rows(cardHead(Icons.BANKNOTE, Palette.MONEY, "BOUGHT AND SOLD THIS MONTH",
                "What it paid, in money it made, for the city's paper this month, and whom it paid: the commercial bank, "
                        + "the families, the world, and the treasury at issue, when it rolls its own maturing paper at par. "
                        + "What it sold, destroying the money it was paid; the coupons and the principal its paper paid it; "
                        + "and a gain or loss on paper it sold or the treasury called, against what it carried it at.", null), rows, "Nothing this month."));
    }

    /** SINCE FOUNDING: what it paid for paper and was paid for it, and of the buying from the families and the treasury at issue. */
    private VBox boughtSinceFoundingCard(CentralBank cb) {
        List<Node> rows = new ArrayList<>();
        money(rows, "Bought: what it paid", cb.getBoughtPaperLifetime(), null);
        money(rows, "...the families", cb.getBoughtFromHouseholdsLifetime(), Palette.TEXT_MUTED);
        money(rows, "...the treasury, at issue", cb.getBoughtAtIssueLifetime(), Palette.TEXT_MUTED);
        money(rows, "...for a par of", cb.getParAtIssueLifetime(), Palette.TEXT_MUTED);
        money(rows, "Sold: what it was paid", cb.getSoldPaperLifetime(), null);
        rows.add(Kept.scope("now", () -> cardLine("It holds now, at face", m(cb.getPaperHeld()), null)));
        return card(rows(cardHead(Icons.REPORTS, Palette.MONEY, "BOUGHT AND SOLD SINCE FOUNDING",
                "The same lines as this month's, added up since the central bank was founded.", null), rows, "Nothing."));
    }

    /** WHAT IT TAKES OFF THE CURVE: for a year, five, ten and thirty, the term premium and what its holdings take off it. */
    private VBox curveCard(DebtManager ledger) {
        GridPane t = grid(new double[] {80, 110, 150}, rightAfterFirst(3));
        gridHead(t, "a loan of", "the premium", "its holdings take off");
        int row = 1;
        for (int months : CURVE_TERMS) {
            t.add(gridCell(months / 12 + (months == 12 ? " year" : " years"), Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, row);
            t.add(gridCell(points(DebtManager.termPremium(months)), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), 1, row);
            t.add(gridCell(points(-ledger.compression(months)), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), 2, row);
            row++;
        }
        return card(cardHead(Icons.FLAME, Palette.MONEY, "WHAT IT TAKES OFF THE CURVE",
                String.format("The premium a lender adds for tying money up that long, and what the central bank's holdings take "
                                + "off it: the premium, times its share of the city's term paper (%s) over the %.0f%% that takes "
                                + "all of it off. A year or less has no premium to take off.",
                        share1(ledger.centralBankShareOfTerm()), CentralBank.FULL_COMPRESSION_SHARE * 100), null),
                t);
    }

    /* =====================================================================
       MONEY'S CARDS (CBK1, 2026-11-26; the statement of it since UX12; Its books' Picture since UX22)

       How much money has the central bank made, in what parts, and how much
       of it does the public hold? M0 as reserves and currency against M2 and its multiple; the
       vault and the gold, each only once it has something; and what it has
       made, destroyed, printed for the treasury and remitted since founding: the cards of the Money part's Picture.
       UX22 moved Finances' Money page here: what the public holds as a bar of M2's parts, and M2 and M0 as a chart.
       Every figure a getter; the multiple is CentralBankStatements.m2OverM0().
       ===================================================================== */

    /** M2 over M0 as "3.4 times", to two places under one ("0.02 times"); "—" with no M0. */
    private static String timesWords(double times) {
        return Double.isNaN(times) ? "—" : String.format(times < 1 ? "%.2f times" : "%.1f times", times);
    }

    /** M0 in its two parts. */
    private static Node m0Bar(CentralBank cb) {
        return segmentBar(List.of(
                FinancesScreen.seg(cb.getReserves(), Palette.MONEY_DARK, "reserves " + m(cb.getReserves())),
                FinancesScreen.seg(cb.getCurrency(), Palette.MONEY, "currency " + m(cb.getCurrency()))), 0, null, 0, 14);
    }

    /** M0 IN ITS PARTS: reserves and currency as a bar and as lines, each of M0. */
    private VBox partsCard(CentralBank cb) {
        return card(cardHead(Icons.BANKNOTE, Palette.MONEY, "M0 IN ITS PARTS",
                        "M0 is every dollar the central bank has made and not taken back. Nobody here holds cash outside the bank, "
                                + "so it is the reserves the commercial bank keeps at the central bank, and the currency in circulation.",
                        null),
                cardLine("M0", m(cb.m0()), null),
                m0Bar(cb),
                FinancesScreen.keyRow(keySwatch(Palette.MONEY_DARK, "reserves"), keySwatch(Palette.MONEY, "currency")),
                part("Reserves: the commercial bank's account here", cb.getReserves(), cb),
                part("Currency in circulation", cb.getCurrency(), cb));
    }

    /** One of M0's parts and its share; nothing in the panel for a part of nothing. */
    private Node part(String name, double held, CentralBank cb) {
        if (ui.narrowNow() && !something(held)) return null;
        return Kept.scope(name, () -> Kept.column(6, cardLine(name, m(held), null), cardLine("...of M0", of(held, cb.m0()), Palette.TEXT_MUTED)));
    }

    /** M2 AGAINST M0: what the public holds, what the central bank made, and how many times as much. */
    private VBox againstM2Card(CentralBank cb) {
        double times = CentralBankStatements.m2OverM0(ui.game.getM2(), cb);
        return card(cardHead(Icons.FINANCES, Palette.MONEY, "M2 AGAINST M0", FinancesScreen.M2_INFO, null),
                cardLine("M2: what the public holds", m(ui.game.getM2()), null),
                cardLine("M0: what the central bank has made", m(cb.m0()), null),
                cardLine("M2 for each dollar of M0", timesWords(times), null),
                cardLine("M0 moved by, this month", mv(cb.getM0Moved()), null));
    }

    /* ----- what the public holds (UX22, from Finances' Money) ----- */

    /** WHAT THE PUBLIC HOLDS - M2: M2 as a bar of its four parts and a line each, the households', the businesses' and the world's deposits and the currency (the card Finances' Money page had). */
    private VBox publicCard(CentralBank cb) {
        List<Node> rows = new ArrayList<>();
        rows.add(cardHead(Icons.FINANCES, Palette.MONEY, "WHAT THE PUBLIC HOLDS - M2", FinancesScreen.M2_INFO, null));
        rows.addAll(publicRows(cb));
        return card(rows.toArray(new Node[0]));
    }

    /** The card's lines without its head - M2, its bar, its key and a line a part - which the Overview's docked Money card draws under a head of its own. */
    private List<Node> publicRows(CentralBank cb) {
        Game g = ui.game;
        double[] held = {g.getHouseholdDeposits(), g.getSectorDeposits(), g.getBank().getForeignDeposits(), cb.getCurrency()};
        String[] names = {"Households' deposits", "Businesses' deposits", "Money from abroad on deposit", "Currency"};
        String[] keys = {"households", "businesses", "from abroad", "currency"};
        String[] colours = {Palette.PEOPLE, Palette.BUSINESS, Palette.ORE, Palette.MONEY_LIGHT};
        List<Node> rows = new ArrayList<>();
        rows.add(cardLine("M2: what the public holds", m(g.getM2()), null));
        rows.add(segmentBar(List.of(FinancesScreen.seg(held[0], colours[0], "the households' deposits " + m(held[0])),
                FinancesScreen.seg(held[1], colours[1], "the businesses' deposits " + m(held[1])),
                FinancesScreen.seg(held[2], colours[2], "money from abroad on deposit " + m(held[2])),
                FinancesScreen.seg(held[3], colours[3], "currency " + m(held[3]))), 0, null, 0, 14));
        rows.add(Kept.scope("keys", () -> {
            Node[] swatches = new Node[keys.length];
            for (int i = 0; i < keys.length; i++) {
                final int at = i;
                swatches[at] = Kept.scope("key:" + keys[at], () -> keySwatch(colours[at], keys[at] + " " + m(held[at])));
            }
            return FinancesScreen.keyRow(swatches);
        }));
        for (int i = 0; i < names.length; i++) {
            final int at = i;
            rows.add(Kept.scope(names[at], () -> cardLine(names[at], m(held[at]), null)));
        }
        return rows;
    }

    /** THE VAULT: the foreign reserves at today's rate, how much of it is money this bank made, and what defending the currency has spent. */
    private VBox vaultCard(CentralBank cb, DebtManager ledger) {
        return card(cardHead(Icons.SAFE, Palette.MONEY, "THE VAULT",
                        "The foreign reserves the central bank holds, valued at the month's exchange rate. Part of it was bought with "
                                + "money the bank made; selling it to defend the currency spends capital and takes equity down with "
                                + "the vault, and leaves M0 where it was.", null),
                cardLine("The vault, at today's rate", m(cb.getVault()), null),
                cardLine("...of it in money this bank made", m(cb.vaultInNewMoney()), Palette.TEXT_MUTED),
                cardLine("The exchange rate", ui.financesScreen.perUsd(ui.game.getMoneyReform().shownLocalPerUsd(ledger.getExchangeRate())), null),
                cardLine("Spent defending the currency, this month", m(cb.getDefendedThisMonth()), null),
                cardLine("...since founding", m(cb.vaultSpent()), Palette.TEXT_MUTED,
                        "The local price of every dollar the defence has sold: the reason equity is lower than the assets it was "
                                + "bought with, since the vault is read at today's rate and what was sold has left it."),
                cardLine("Dollars bought, this month: what it paid", m(cb.getDollarsBought()), null),
                cardLine("...since founding", m(cb.getDollarsBoughtLifetime()), Palette.TEXT_MUTED));
    }

    /** GOLD: what the mint paid out, what the gold it paid retired, and what is still to retire. */
    private VBox goldCard(CentralBank cb) {
        return card(cardHead(Icons.COIN, Palette.MONEY, "GOLD",
                        "Under gold the mint pays a domestic miner in money the central bank makes: that is minted. When the currency "
                                + "is defended the gold it paid out retires money again, M0 down by it: that is redeemed. What the last "
                                + "reprice's gold fetched is still to retire, at the top of the next month.", null),
                cardLine("Minted, this month", m(cb.getGoldMinted()), null),
                cardLine("...since founding", m(cb.getGoldMintedLifetime()), Palette.TEXT_MUTED),
                cardLine("Redeemed, this month", m(cb.getGoldRedeemed()), null),
                cardLine("...since founding", m(cb.getGoldRedeemedLifetime()), Palette.TEXT_MUTED),
                cardLine("Still to be redeemed", m(cb.getGoldRedeemDue()), null));
    }

    /** SINCE FOUNDING: the money it made and destroyed, what it printed for the treasury, what it remitted, and M0 now. */
    private VBox madeSinceFoundingCard(CentralBank cb) {
        return card(cardHead(Icons.REPORTS, Palette.MONEY, "SINCE FOUNDING",
                        "Every dollar the central bank has made and every dollar it has taken back since it was founded, the money it "
                                + "printed for the treasury, and the profit it remitted to it.", null),
                cardLine("Made", m(cb.getIssuedLifetime()), null),
                cardLine("Destroyed", m(cb.getRetiredLifetime()), null),
                cardLine("Printed for the treasury", m(cb.getPrintedLifetime()), null),
                cardLine("Remitted to the treasury", m(cb.getRemittedLifetime()), null),
                cardLine("M0 now", m(cb.m0()), null));
    }

    /* =====================================================================
       HISTORY (CBK1, 2026-11-26)

       How have its figures moved over the city's life? The series City
       History already keeps for the central bank - M2 and M0, the reserves,
       what it advanced the treasury and remitted to it, the policy rate,
       what people expected and how far they trusted it - as small charts,
       two across and one down the panel, in the width there is. No series is
       new, and a series that has never left nothing is no chart (UX12).
       ===================================================================== */

    /** How wide and how tall a chart of its History is on the wide page; down the panel it is the card's width. */
    private static final double CHART_WIDE = 560, CHART_TALL = 140;

    /** The History page: the charts - or a line saying the history is too young. */
    private void historyPage(VBox p, boolean narrow) {
        HistorySave h = ui.game.getHistorySave();
        if (!hasHistory()) {
            p.getChildren().add(Kept.scope("nothing", () -> folded("A chart needs two months of history; these draw from the second.", null, null)));
            return;
        }
        List<VBox> charts = new ArrayList<>();
        chart(charts, "m2", "M2 AND M0", h, new String[] {"m2", "m0"}, new String[] {"M2", "M0"}, new String[] {Palette.ACCENT, Palette.PEOPLE}, "money", narrow);
        chart(charts, "reserves", "RESERVES", h, new String[] {"reserves"}, new String[] {"Reserves at the central bank"}, new String[] {Palette.MONEY_DARK}, "money", narrow);
        chart(charts, "advanced", "ADVANCED TO THE TREASURY", h, new String[] {"advancesToTreasury"}, new String[] {"Advanced to the treasury"}, new String[] {Palette.MONEY}, "money", narrow);
        chart(charts, "remitted", "THE REMITTANCE", h, new String[] {"remittance"}, new String[] {"Remitted to the treasury"}, new String[] {Palette.PEOPLE}, "money", narrow);
        chart(charts, "rate", "THE POLICY RATE", h, new String[] {"policyRate"}, new String[] {"Policy rate"}, new String[] {Palette.ACCENT}, "percent", narrow);
        chart(charts, "expected", "EXPECTED INFLATION", h, new String[] {"expectedInflation"}, new String[] {"Expected inflation"}, new String[] {Palette.WARN}, "percent", narrow);
        chart(charts, "trust", "TRUST", h, new String[] {"credibility"}, new String[] {"Trust in the bank"}, new String[] {Palette.MONEY}, "percent", narrow);
        p.getChildren().add(Kept.scope("charts", () -> PanelPieces.cards(narrow, 2, charts)));
    }

    /** One chart, the last ten years or the whole history while it is younger, in the width there is; none of a series of money that has never left nothing. */
    private void chart(List<VBox> out, String key, String title, HistorySave h, String[] keys, String[] names, String[] colours, String unit, boolean narrow) {
        List<TimeChart.Line> lines = new ArrayList<>();
        boolean any = !"money".equals(unit);
        for (int i = 0; i < keys.length; i++) {
            double[] s = h.aligned(keys[i]);
            for (double v : s) any |= Double.isFinite(v) && something(v);
            lines.add(new TimeChart.Line(keys[i], names[i], colours[i], 0, s, v -> HistoryScreen.plotScale(unit, v), v -> ui.historyScreen.fmtUnit(unit, v), ""));
        }
        if (!any) return;
        out.add(Kept.scope(key, () -> {
            TimeChart chart = TimeChart.kept("centralbank:" + key, ui.historyScreen, null, null, false);
            chart.titled(title);
            chart.setData(h.getMonth(), lines, HistoryScreen.axisFor(unit), null, false, false, null, List.of(), List.of(), List.of(), "no months recorded yet");
            chart.setSize(narrow ? PanelPieces.CARD_WIDE : CHART_WIDE, CHART_TALL);
            javafx.scene.layout.FlowPane swatches = Kept.flow(14, 4);
            for (int i = 0; i < names.length; i++) {
                final int at = i;
                swatches.getChildren().add(Kept.scope("key:" + names[at], () -> keySwatch(colours[at], names[at])));
            }
            return card(sectionHead(title, null), chart, swatches);
        }));
    }
}
