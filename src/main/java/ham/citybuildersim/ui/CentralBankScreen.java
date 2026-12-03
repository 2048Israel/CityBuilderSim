package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.geometry.Pos;
import javafx.scene.Node;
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
 * and trust - and under them the Overview; the dials ({@link CentralDials}); Inflation &amp; trust (prices against the target, how
 * far people trust it, the real rate and what the rule would set); its books (its income, its balance sheet, and its money: what it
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

    /** The pages, one by one: the three of its books are INCOME, SHEET and MONEY. */
    static final String OVERVIEW = "Overview", DIALS = "The dials", INFLATION = "Inflation & trust",
            INCOME = "Income", SHEET = "Balance sheet", MONEY = "Money", HOLDINGS = "Holdings", HISTORY = "History";

    /** Every page, in the strip's order: the Overview first. */
    static final String[] PAGES = {OVERVIEW, DIALS, INFLATION, INCOME, SHEET, MONEY, HOLDINGS, HISTORY};

    /** The books' chip, and the three pages behind it, which are its tabs. */
    static final String BOOKS = "Its books";
    static final String[] BOOK_PAGES = {INCOME, SHEET, MONEY};

    /** Each page's (i), in PAGES' order. */
    static final String[] PAGE_INFO = {
        "The central bank at a glance: what it holds and owes, its month and what it sets. The pages behind it take each "
                + "figure apart.",
        "Every dial it sets, one control each: the policy rate and how the currency is set are proposed and then applied, and "
                + "the rest apply at once. What each does is drawn under it before it is set.",
        "Prices against the target the city holds inflation to, how far people trust the central bank, the real rate, and what "
                + "the rule would set the policy rate to.",
        "Its profit or loss for the month, line by line - the interest and gains it earned, the interest it paid on "
                + "reserves, and what the month's strike did with the profit - this month against last.",
        "What it owns, what it owes - M0, every dollar it has made and not taken back - and its equity, as the month "
                + "closed against a year ago.",
        "Every dollar it made and every dollar it took back in the month, from M0 as the month opened to M0 as it closed; M0 in "
                + "its parts against M2, what the public holds; the vault and the gold when it has any; and what it has made and "
                + "destroyed since founding.",
        "The city's paper it holds, by when each piece matures, at face and at market; what it bought and sold, and what its "
                + "holdings take off the long rates.",
        "Its money, its reserves, what it advanced the treasury and remitted to it, the policy rate, what people expected and "
                + "how far they trusted it, over the city's life.",
    };

    /** Which page is open, one of PAGES; the rail's bank icon resets it to the Overview. */
    String page = OVERVIEW;

    /** What the player has opened on a statement - a line's note - by key, so a redraw on the clock leaves it open (BankScreen.openLines'). */
    final Set<String> openLines = new HashSet<>();

    /** A page's (i) by its name. */
    static String pageInfo(String page) {
        for (int i = 0; i < PAGES.length; i++) if (PAGES[i].equals(page)) return PAGE_INFO[i];
        return PAGE_INFO[0];
    }

    /** Whether a page is one of its books. */
    static boolean isBook(String page) {
        for (String b : BOOK_PAGES) if (b.equals(page)) return true;
        return false;
    }

    /** The page a chip or a door's name opens: itself, the first of the books for their chip, the Overview for a name there is none of. */
    static String pageNamed(String name) {
        if (BOOKS.equals(name)) return INCOME;
        for (String p : PAGES) if (p.equals(name)) return p;
        return OVERVIEW;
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
        List<String> out = new ArrayList<>(List.of(OVERVIEW, DIALS, INFLATION, BOOKS));
        if (hasHoldings() || HOLDINGS.equals(page)) out.add(HOLDINGS);
        if (hasHistory() || HISTORY.equals(page)) out.add(HISTORY);
        return out;
    }

    /** A chip's icon. */
    static String iconOf(String chip) {
        return switch (chip) {
            case DIALS     -> Icons.POLICY;
            case INFLATION -> Icons.FLAME;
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

    /** The door to its dials, at the policy rate; on the dials themselves, the one to Policy's pages of the rate. */
    Label dialsDoor() {
        boolean on = BankScreen.CENTRAL.equals(bank.side) && DIALS.equals(page);
        return door(on ? "The rate, on Policy" : "The policy rate", Palette.ACCENT,
                on ? () -> bank.openPolicy("Money", "The policy rate") : () -> bank.openCentral(DIALS, CentralDials.RATE));
    }

    /** The chips, the one of the page open lit; without their icons in the panel, where they are one row. */
    Node strip() {
        List<String> names = chips();
        if (ui.narrowNow()) return chipStrip(names.toArray(new String[0]), null, isBook(page) ? BOOKS : page, Palette.SIZE_LABEL, bank::openCentral);
        String[] icons = new String[names.size()];
        for (int i = 0; i < icons.length; i++) icons[i] = iconOf(names.get(i));
        return chipStrip(names.toArray(new String[0]), icons, isBook(page) ? BOOKS : page, Palette.SIZE_LABEL, bank::openCentral);
    }

    /** The books' three pages as tabs; null on any other page. */
    Node bookTabs() { return isBook(page) ? Kept.scope("books", () -> PanelPieces.tabs(BOOK_PAGES, page, bank::openCentral)) : null; }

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
                        .to("Every dollar it has made and not taken back.", () -> bank.openCentral(MONEY)),
                PanelPieces.Figure.of("Equity", m(cb.equity()), Danger.equity(cb), assets > 0 ? share1(cb.equity() / assets) + " of what it holds" : "it holds nothing")
                        .to("What it holds, less the money it has made and not taken back.", () -> bank.openCentral(SHEET)),
                PanelPieces.Figure.of("Its month", m(profit), Danger.centralProfit(profit), month)
                        .to("What it earned less what it paid this month; a profit goes to the treasury once a loss carried is made good.", () -> bank.openCentral(INCOME)),
                PanelPieces.Figure.of("Policy rate", pct2(market.getPolicyRate()), Danger.NONE, holds)
                        .to("The rate it sets.", () -> bank.openCentral(DIALS, CentralDials.RATE)),
                PanelPieces.Figure.of("Inflation", known ? ratePct(px.inflation()) : "—", Danger.inflation(px, target), "aims at " + DebtManager.targetWords(target))
                        .to("Over the last twelve months, against the target.", () -> bank.openCentral(INFLATION)),
                PanelPieces.Figure.of("Trust", trust(e.getCredibility()), Danger.trust(e), "expect " + ratePct(ui.game.getExpectedInflation()))
                        .to("How far people trust it to hold its target, and the inflation they expect.", () -> bank.openCentral(INFLATION)));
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
            case INFLATION -> inflationPage(p, narrow);
            case INCOME    -> incomePage(p);
            case SHEET     -> sheetPage(p);
            case MONEY     -> moneyPage(p, narrow);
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
       THE OVERVIEW (CBK1, 2026-11-26; UX12)

       What does it hold and owe, how was its month, and what does it set?
       Four cards of the model's own figures, a line of nothing left out, each
       card a door to the page it is the head of.
       ===================================================================== */

    /** The Overview: four cards of figures. */
    private void overviewPage(VBox p, boolean narrow) {
        CentralBank cb = ui.game.getCentralBank();
        // Kept: each section is a scope of its own, so what one makes shifts none of the next one's nodes.
        List<VBox> cards = List.of(
                Kept.scope("holds", () -> holdsCard(cb)),
                Kept.scope("owes", () -> owesCard(cb)),
                Kept.scope("month", () -> monthCard(cb)),
                Kept.scope("sets", () -> setsCard(cb)));
        p.getChildren().add(Kept.scope("cards", () -> PanelPieces.cards(narrow, 2, cards)));
    }

    /** WHAT IT HOLDS: its advances against the treasury's ceiling, its paper and its vault; a click opens the balance sheet. */
    private VBox holdsCard(CentralBank cb) {
        List<Node> rows = new ArrayList<>();
        money(rows, "Advances to the commercial bank", cb.getAdvancesToBank(), null);
        double used = CentralBankStatements.ceilingUsed(cb);
        money(rows, "Advances to the treasury" + (Double.isNaN(used) || !something(cb.getAdvancesToTreasury()) ? "" : ", " + share1(used) + " of its ceiling"),
                cb.getAdvancesToTreasury(), Danger.advances(cb));
        money(rows, "The city's paper", cb.getPaperHeld(), null);
        money(rows, "The vault: the foreign reserves", cb.getVault(), null);
        return doorCard(() -> bank.openCentral(SHEET), rows(cardHead(Icons.SAFE, Palette.MONEY, "WHAT IT HOLDS",
                "What it has lent the commercial bank at the window and the treasury past its own means, the city's "
                        + "paper it has bought, and the foreign reserves in its vault.", figure(m(cb.totalAssets()), Palette.SIZE_HEADING, Palette.TEXT_HEAD)),
                rows, "Nothing yet."));
    }

    /** WHAT IT OWES: M0 in its two parts as a bar, and its equity, red below nothing; a click opens its money. */
    private VBox owesCard(CentralBank cb) {
        List<Node> rows = new ArrayList<>();
        if (something(cb.m0())) rows.add(Kept.scope("bar", () -> m0Bar(cb)));
        money(rows, "Reserves: the commercial bank's account here", cb.getReserves(), null);
        money(rows, "Currency in circulation", cb.getCurrency(), null);
        rows.add(Kept.scope("equity", () -> cardLine("Its equity: what it holds, less what it owes", m(cb.equity()), Danger.equity(cb))));
        return doorCard(() -> bank.openCentral(MONEY), rows(cardHead(Icons.BANKNOTE, Palette.MONEY, "WHAT IT OWES",
                "M0 is every dollar the central bank has made and not taken back: the reserves the commercial bank keeps with it, "
                        + "and the currency in circulation. A central bank is not closed by owing more than it holds - it makes the "
                        + "money it owes - but what is missing is money it can never take back.",
                figure(m(cb.m0()), Palette.SIZE_HEADING, Palette.TEXT_HEAD)), rows, "Nothing yet."));
    }

    /** M0 in its two parts. */
    private static Node m0Bar(CentralBank cb) {
        return segmentBar(List.of(
                FinancesScreen.seg(cb.getReserves(), Palette.MONEY_DARK, "reserves " + m(cb.getReserves())),
                FinancesScreen.seg(cb.getCurrency(), Palette.MONEY, "currency " + m(cb.getCurrency()))), 0, null, 0, 14);
    }

    /** ITS MONTH: what it earned and paid, its profit and what the strike did with it, and the loss it carries; a click opens the income statement. */
    private VBox monthCard(CentralBank cb) {
        SectorStatements.Table t = CentralBankStatements.income(cb, ui.game.getForeignAccounts().getVaultInterest());
        double profit = cb.getStruckProfit();
        List<Node> rows = new ArrayList<>();
        money(rows, "Earned", t.now(CentralBankStatements.I_INCOME), null);
        money(rows, "Paid on reserves", t.now(CentralBankStatements.I_EXPENSE), null);
        money(rows, "Owed to the treasury at the next press", cb.getToRemit(), null);
        money(rows, "A loss added to carry", cb.getLossAdded(), Palette.BAD);
        money(rows, "A loss still carried, made good first", cb.getLossCarried(), Palette.WARN);
        return doorCard(() -> bank.openCentral(INCOME), rows(cardHead(Icons.COIN, Palette.MONEY, "ITS MONTH",
                "What the month's strike made of its profit or loss: a profit goes to the treasury once a loss "
                        + "carried is made good; a loss is carried to be made good from profit.",
                figure(m(profit), Palette.SIZE_HEADING, Danger.centralProfit(profit))), rows, "Nothing earned or paid."));
    }

    /** WHAT IT SETS: each of its dials as it stands, a door to the dial itself. */
    private VBox setsCard(CentralBank cb) {
        DebtManager market = ui.game.getDebtManager();
        return card(cardHead(Icons.POLICY, Palette.MONEY, "WHAT IT SETS", null, null),
                setLine("The policy rate", pct2(market.getPolicyRate()) + (market.isTied() ? ", tied" : market.isAutopilot() ? ", by the rule" : ""), CentralDials.RATE),
                setLine("The inflation target", DebtManager.targetWords(market.getInflationTarget()), CentralDials.TARGET),
                setLine("How strictly it is held", market.getStrictness().words, CentralDials.STRICT),
                setLine("Its share of the term paper", CentralDials.exactShare(cb.getTargetShare()), CentralDials.HOLDINGS),
                setLine("How far it advances the treasury", CentralDials.exactMonths(cb.getAdvancesCeilingMonths()), CentralDials.ADVANCES),
                setLine("How the currency is set", ui.game.getForeignAccounts().getRegime().words, CentralDials.CURRENCY));
    }

    /** A dial and where it stands, its name the door to it. */
    private HBox setLine(String name, String now, String dial) {
        Label what = door(name, Palette.ACCENT, () -> bank.openCentral(DIALS, dial));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP, what, gap, figure(now, Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* =====================================================================
       ITS STATEMENTS (CBK1, 2026-11-26)

       The income statement, the balance sheet and the money made and
       destroyed, each a CentralBankStatements table drawn as the commercial
       bank's are (BankScreen.statementBlock(), UX22): the card of the
       statement with its toolbar, the ratios beside it, and a caption where
       a column is not yet known. Each bottom line is the bank's own figure;
       CentralBankStatementCheck holds the sums. A statement with nothing on
       it, this month or last, is one line (UX12).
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

    /** The income statement, formal, this month against last, its ratios beside it; one line with nothing earned or paid. */
    private void incomePage(VBox p) {
        CentralBank cb = ui.game.getCentralBank();
        SectorStatements.Table t = CentralBankStatements.income(cb, ui.game.getForeignAccounts().getVaultInterest());
        if (!earnsOrPays(t)) {
            boolean ever = something(cb.getLossCarried()) || something(cb.getRemittedLifetime()) || something(cb.getRemittanceDue());
            List<Node> rows = new ArrayList<>();
            money(rows, "A loss still carried, made good from profit first", cb.getLossCarried(), Palette.WARN);
            money(rows, "The vault's interest, which stays in the vault", t.now(CentralBankStatements.I_VAULT_INTEREST), null);
            money(rows, "Remitted to the treasury since founding", cb.getRemittedLifetime(), null);
            p.getChildren().add(Kept.scope("nothing", () -> {
                VBox c = folded(ever ? "Nothing earned or paid, this month or last." : "Nothing earned or paid yet.", null, null);
                if (!rows.isEmpty()) c.getChildren().add(Kept.scope("rows", () -> card(rows.toArray(new Node[0]))));
                return c;
            }));
            return;
        }
        p.getChildren().add(statement(t, "cb:income", "this month", "last month", "of income",
                t.now(CentralBankStatements.I_INCOME), t.row(CentralBankStatements.I_INCOME).then(),
                "For the month of " + CityCalendar.format(ui.game.getMonth()), CentralBankScreen::incomeSaid,
                incomeRatios(cb, t)));
        if (!cb.knowsLastMonth()) {
            p.getChildren().add(Kept.scope("last month caption", () -> SectorScreen.caption("Last month is kept from the "
                    + "second month the central bank has filed, so it reads — until then.", Palette.TEXT_MUTED)));
        }
    }

    /** The balance sheet, formal, this month against a year ago, its ratios beside it; one line while it holds and owes nothing. */
    private void sheetPage(VBox p) {
        CentralBank cb = ui.game.getCentralBank();
        DebtManager ledger = ui.game.getDebtManager();
        SectorStatements.Table t = CentralBankStatements.sheet(cb, ledger.centralBankMarketValue(), ledger.centralBankMarkGain());
        if (!either(t, CentralBankStatements.S_ASSETS) && !either(t, CentralBankStatements.S_LIABILITIES)) {
            p.getChildren().add(Kept.scope("nothing", () -> folded("It holds nothing and owes nothing.", null, null)));
            return;
        }
        p.getChildren().add(statement(t, "cb:sheet", "this month", "a year ago", "of assets",
                t.now(CentralBankStatements.S_ASSETS), t.row(CentralBankStatements.S_ASSETS).then(),
                "As " + CityCalendar.format(ui.game.getMonth()) + " closed", CentralBankScreen::sheetSaid,
                sheetRatios(cb, ledger)));
        if (!cb.knowsYearAgo()) {
            p.getChildren().add(Kept.scope("year caption", () -> SectorScreen.caption("A year ago is kept from the first month "
                    + "played in this build, so it reads — until the city has lived a year of them.", Palette.TEXT_MUTED)));
        }
    }

    /** A statement as BankScreen draws its own: the title block, the toolbar and the table in a card, the ratios beside it. */
    private Node statement(SectorStatements.Table t, String key, String nowWord, String thenWord, String shareWord,
                           double base, double baseThen, String period, java.util.function.Function<String, String> info,
                           Node ratios) {
        SectorScreen sectors = ui.sectorScreen;
        Formats.Unit unit = SectorStatements.unit(t);
        // In the panel (UX12, as the sectors' are) this column and the last alone: the change and the share are the wide statement's.
        boolean narrow = StatementView.narrow();
        StatementView.Columns c = narrow ? new StatementView.Columns(true, false, false, shareWord) : sectors.columns(shareWord);
        VBox table = StatementView.table(t, key, nowWord, thenWord, c, base, baseThen, openLines, null, info, ui::redraw);
        VBox card = StatementView.card(StatementView.titleBlock("The central bank", t.title(), period, unit),
                narrow ? null : StatementView.toolbar(c, () -> { sectors.showChange = !sectors.showChange; ui.redraw(); },
                        () -> { sectors.showShare = !sectors.showShare; ui.redraw(); }, null, null), table);
        return StatementView.beside(card, ratios);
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
                Palette.TEXT_LABEL, "A gain or loss on the paper against its face, over what it earned.");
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
        ratio(rows, cb.getPaperHeld(), "Its paper, of its assets", of(cb.getPaperHeld(), assets), Palette.TEXT_LABEL,
                "The city's paper it holds, at face, over everything it owns.");
        ratio(rows, cb.getVault(), "The vault, of its assets", of(cb.getVault(), assets), Palette.TEXT_LABEL, null);
        ratio(rows, cb.getAdvancesToTreasury(), "Its advances, of the ceiling", Double.isNaN(ceiling) ? "—" : share1(ceiling), Palette.TEXT_LABEL,
                "What it has advanced the treasury over the most the treasury may owe it.");
        ratio(rows, cb.m0(), "M0, of its assets", of(cb.m0(), assets), Palette.TEXT_LABEL, null);
        ratio(rows, cb.getReserves(), "Reserves, of M0", of(cb.getReserves(), cb.m0()), Palette.TEXT_LABEL,
                "The commercial bank's account here, over every dollar made and not taken back.");
        ratio(rows, cb.getCurrency(), "Currency, of M0", of(cb.getCurrency(), cb.m0()), Palette.TEXT_LABEL, null);
        ratio(rows, mark, "Its paper, at market against face", mv(mark), mark < 0 ? Palette.WARN : Palette.TEXT_LABEL,
                "What the market would pay for the paper it holds, less its face: unbooked, so it is not in the equity.");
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
                        + "that pays less than today's rates is worth less than face. The gain or loss is the one less the "
                        + "other, below nothing in red. Nothing here is booked: the central bank carries its paper at face.",
                BankScreen.quiet(unit.rounded())), Kept.scope("table", () -> ladderTable(rungs, unit)));
    }

    /** The ladder: a row to a rung, the last "Every piece", in the table pieces the commercial bank's lending tables use. */
    private static GridPane ladderTable(List<CentralBankStatements.Rung> rungs, Formats.Unit unit) {
        GridPane t = grid(new double[] {150, 100, 100, 110}, rightAfterFirst(4));
        gridHead(t, "it matures in", "at face", "at market", "gain or loss");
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
                cardLine("At face, as it carries it", m(cb.getPaperHeld()), null),
                cardLine("At market, what the market would pay", m(ledger.centralBankMarketValue()), null),
                cardLine("The mark: market less face", mv(mark), something(mark) && mark < 0 ? Palette.BAD : null),
                cardLine("Months left, on average", monthsLeft(ledger.centralBankMonthsLeft()), null),
                muted("It carries the paper at face. The mark is not booked, so it is not in the equity on the balance sheet."));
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
                        + "and a gain or loss against face.", null), rows, "Nothing this month."));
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
       INFLATION & TRUST (CBK1, 2026-11-26; its colours UX12)

       Is the central bank holding prices to its target, and does the city
       believe it will? Inflation against the target and the inflation the
       policy rule read, coloured once it is as far off as the model judges
       off; how far people trust it and what they expect; the real rate; and
       what the rule would set the policy rate to against the dial, in
       figures. PolicyScreen's own words where they fit (anchorWords(), the
       (i)s), so Policy and this page say one thing.
       ===================================================================== */

    /** The Inflation & trust page: four cards. */
    private void inflationPage(VBox p, boolean narrow) {
        DebtManager ledger = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        List<VBox> cards = List.of(
                Kept.scope("inflation", () -> inflationCard(ledger, px)),
                Kept.scope("credibility", this::credibilityCard),
                Kept.scope("rule", this::ruleSaysCard),
                Kept.scope("real", () -> realRateCard(ledger)));
        p.getChildren().add(Kept.scope("cards", () -> PanelPieces.cards(narrow, 2, cards)));
    }

    /** INFLATION: this year's, the one the rule read, the target, the gap in points, and what people expect. */
    private VBox inflationCard(DebtManager ledger, PriceIndex px) {
        boolean known = px.hasRate();
        double struck = ledger.getStruckInflation();
        String tone = Danger.inflation(px, ledger.getInflationTarget());
        return card(cardHead(Icons.FLAME, Palette.MONEY, "INFLATION",
                        "Inflation over the last twelve months, which needs a year of prices before it reads, against the target "
                                + "the central bank holds it to. The policy rule reads the inflation struck at the top of the month and "
                                + "holds it for the month. What people expect is a blend of the target, weighted by how far they trust "
                                + "the bank, and inflation lately.", null),
                cardLine("This year's, over the last twelve months", known ? ratePct(px.inflation()) : "—", tone),
                cardLine("The target it aims for", DebtManager.targetWords(ledger.getInflationTarget()), null),
                cardLine("Off the target, in points", known ? points(CentralBankStatements.inflationGap(px.inflation(), ledger)) : "—", tone),
                cardLine("Struck for the policy rule, at the month's top", Double.isNaN(struck) ? "—" : ratePct(struck), null),
                cardLine("What people expect", ratePct(ui.game.getExpectedInflation()), null));
    }

    /** CREDIBILITY: how far people trust it, a gauge between the least and the most it can be, and PolicyScreen's words for its month. */
    private VBox credibilityCard() {
        PolicyScreen.AnchorWords w = ui.policyScreen.anchorWords();
        Expectations e = ui.game.getExpectations();
        String tone = Danger.trust(e);
        List<Tick> ticks = List.of(
                new Tick(Expectations.KMIN, Palette.TEXT_MUTED, 2, trust(Expectations.KMIN) + " the least", null),
                new Tick(Expectations.KMAX, Palette.TEXT_MUTED, 2, trust(Expectations.KMAX) + " the most", null));
        Node gauge = segmentBar(List.of(new Segment(w.trust(), Danger.NONE.equals(tone) ? Palette.MONEY : tone, false, null, null,
                "How far people trust the bank: " + trust(w.trust()), null)), 1, ticks, 0, 10);
        return card(cardHead(Icons.POLICY, Palette.MONEY, "TRUST", PolicyScreen.ANCHOR_INFO, null),
                cardLine("How far people trust it", trust(ui.game.getCredibility()), tone),
                gauge,
                cardLine("What people expect, a year", ratePct(ui.game.getExpectedInflation()), null),
                cardLine("Inflation smoothed over a year", ratePct(e.getSmoothedInflation()),
                        Danger.smoothed(e, ui.game.getPriceIndex(), ui.game.getDebtManager().getInflationTarget())),
                words(FinancesScreen.upFirst(w.move()) + ".", Palette.SIZE_LABEL + 1, w.moveTone()),
                line(FinancesScreen.upFirst(w.lean()) + "."),
                muted(w.judged()));
    }

    /** THE REAL RATE: the dial less what people expect, and the real rate against the world's. */
    private VBox realRateCard(DebtManager ledger) {
        return card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE REAL RATE", PolicyScreen.REAL_DIAL_INFO, null),
                cardLine("The policy rate, the dial", ratePerYear(ledger.getPolicyRate()), null),
                cardLine("...less what people expect", ratePct(ui.game.getExpectedInflation()), Palette.TEXT_MUTED),
                cardLine("The real rate", points(ui.game.realPolicyRate()), null),
                cardLine("The real rate against the world's", points(ui.game.realRateDifferential()), null, PolicyScreen.REAL_INFO));
    }

    /** THE RULE: what it wants, where the dial stops, who holds what and the inflation it answers, as figures, with the door to the dials. */
    private VBox ruleSaysCard() {
        return card(cardHead(Icons.POLICY, Palette.MONEY, "THE RULE",
                        "The rule the central bank follows sets the policy rate from core inflation (less food, energy and the city's fees) against the target: above it a higher "
                                + "rate, below it a lower one, as strictly as its dial says. It advises; the dial moves only when "
                                + "the rule holds it.", Kept.scope("door", () -> door("The dials", Palette.ACCENT, () -> bank.openCentral(DIALS, CentralDials.RATE)))),
                Kept.scope("figures", () -> PanelPieces.figures(dials.rateFigures())));
    }

    /* =====================================================================
       MONEY (CBK1, 2026-11-26; with the statement of it since UX12)

       How much money has the central bank made, in what parts, and how much
       of it does the public hold? The month's making and destroying as a
       statement; M0 as reserves and currency against M2 and its multiple; the
       vault and the gold, each only once it has something; and what it has
       made, destroyed, printed for the treasury and remitted since founding.
       UX22 moved Finances' Money page here: what the public holds as a bar of M2's parts, and M2 and M0 as a chart.
       Every figure a getter; the multiple is CentralBankStatements.m2OverM0().
       ===================================================================== */

    /** The Money page: the statement of what it made and destroyed (a line with nothing on it), then the cards, the vault's and the gold's only once they have something. */
    private void moneyPage(VBox p, boolean narrow) {
        CentralBank cb = ui.game.getCentralBank();
        DebtManager ledger = ui.game.getDebtManager();
        SectorStatements.Table t = CentralBankStatements.money(cb);
        if (!either(t, CentralBankStatements.M_MADE) && !either(t, CentralBankStatements.M_DESTROYED) && !either(t, CentralBankStatements.M_REST)) {
            p.getChildren().add(Kept.scope("nothing", () -> folded("No money made or destroyed, this month or last.", null, null)));
        } else {
            p.getChildren().add(Kept.scope("statement", () -> statement(t, "cb:money", "this month", "last month", "of money made",
                    t.now(CentralBankStatements.M_MADE), t.row(CentralBankStatements.M_MADE).then(),
                    "For the month of " + CityCalendar.format(ui.game.getMonth()), CentralBankScreen::moneySaid, moneyRatios(cb))));
            if (!cb.knowsLastMonth()) {
                p.getChildren().add(Kept.scope("last month caption", () -> SectorScreen.caption("Last month is kept from the "
                        + "second month the central bank has filed, so it reads — until then.", Palette.TEXT_MUTED)));
            }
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
        p.getChildren().add(Kept.scope("cards", () -> PanelPieces.cards(narrow, 2, cards)));
    }

    /** M2 over M0 as "3.4 times", to two places under one ("0.02 times"); "—" with no M0. */
    private static String timesWords(double times) {
        return Double.isNaN(times) ? "—" : String.format(times < 1 ? "%.2f times" : "%.1f times", times);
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
        Game g = ui.game;
        double[] held = {g.getHouseholdDeposits(), g.getSectorDeposits(), g.getBank().getForeignDeposits(), cb.getCurrency()};
        String[] names = {"Households' deposits", "Businesses' deposits", "Money from abroad on deposit", "Currency"};
        String[] keys = {"households", "businesses", "from abroad", "currency"};
        String[] colours = {Palette.PEOPLE, Palette.BUSINESS, Palette.ORE, Palette.MONEY_LIGHT};
        List<Node> rows = new ArrayList<>();
        rows.add(cardHead(Icons.FINANCES, Palette.MONEY, "WHAT THE PUBLIC HOLDS - M2", FinancesScreen.M2_INFO, null));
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
        return card(rows.toArray(new Node[0]));
    }

    /** THE VAULT: the foreign reserves at today's rate, how much of it is money this bank made, and what defending the currency has spent. */
    private VBox vaultCard(CentralBank cb, DebtManager ledger) {
        return card(cardHead(Icons.SAFE, Palette.MONEY, "THE VAULT",
                        "The foreign reserves the central bank holds, valued at the month's exchange rate. Part of it was bought with "
                                + "money the bank made; selling it to defend the currency spends capital and takes equity down with "
                                + "the vault, and leaves M0 where it was.", null),
                cardLine("The vault, at today's rate", m(cb.getVault()), null),
                cardLine("...of it in money this bank made", m(cb.vaultInNewMoney()), Palette.TEXT_MUTED),
                cardLine("The exchange rate", ui.financesScreen.perUsd(ledger.getExchangeRate()), null),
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
