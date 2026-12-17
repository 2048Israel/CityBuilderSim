package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.sectors.Haulage;
import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.sectors.LuxuryRetail;
import ham.citybuildersim.sectors.Restaurants;
import ham.citybuildersim.sectors.Retail;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Pieces.*;
import static ham.citybuildersim.ui.Levers.*;

/**
 * The sector economy: every business in the city as a card, and each one's
 * five pages - what goes in and what comes out, the income statement with
 * last month beside it, the balance sheet and its owners, cash and credit,
 * and what its investors decided and why.
 *
 * Split out of UserInterface on 2026-09-18 (the shell still reads which
 * sector and page are open, openSector and sectorPage, for the rail and the
 * scroll memory; other screens open a sector's books through
 * openSectorBooks()). REDRAWN IN BUILD'S STYLE in 0.7.30 (the project's
 * spec-sectors-0730.md): the list was fifteen 560 px rows of a figure and a
 * blurb, and each page a statement column of label-and-figure lines under
 * grey paragraphs. The pictures lead now - fifteen cards under four figures,
 * each with a running-at bar and its investors' word; a business as inputs →
 * the plant (its rate as a ring, the six throttles as a cascade) → outputs; a
 * waterfall over the income statement; the balance sheet as two bars and an
 * owners card; the month's cash as a bridge; and the investors' decision as
 * one line with each building's first gate. The statements stay, whole, and
 * still open into their parts; every paragraph is behind an (i).
 */
final class SectorScreen {

    /** The window this screen draws into: its game, its root, its clearMenu(). */
    final UserInterface ui;

    SectorScreen(UserInterface ui) { this.ui = ui; }

    /** The nodes this screen made at its last draw, handed back to it at the next (KP4; study UP4, docs/studies/spec-screens-in-place.md). */
    final Kept.Pool pool = new Kept.Pool();

    /** Every node is made new at the next draw: another city opened (UserInterface.anotherCity()). The business open is the new city's of the same trade: the last city's was drawn on (NGR1). */
    void forget() {
        pool.forget();
        if (openSector != null) openSector = ui.game.getSectors().byKey(openSector.key());
    }

    /** Another city opened (UserInterface.leaveTheLastCity()): no Fit was refused in it, no month of it has been drawn, and the Operations Sankey at fit (UX24). */
    void leaveCity() {
        // (UX20) ...and the tab lands on its list again, not on The economy.
        economy = false;
        fitRefusedKey = null;
        fitRefused = null;
        fitRefusedUnit = 0;
        fitRefusedMonth = -1;
        replacementFit = null;
        topPage = TOP_PAGES[1];
        listOrder = SectorsView.Order.FAMILY;
        chainView = CHAIN_VIEWS[0];
        chainState.reset();
        booksAt = null;
        booksScroll = null;
        booksLanded = null;
        booksNodes.clear();
        booksCamera.fit();
        drawnAt.clear();
        pictureCamera.fit();
        underRow = null;        // (UXM1) no row of the last city's is under the pointer
        underLit = null;
        underWords = List.of();
    }

    /* =====================================================================
       THE SECTOR ECONOMY.

       Every business in the city, each with a real set of books - six when
       this was written, every sector in Sectors.KEYS now.

       WHAT IT WAS: six rows and a click into a wall of Courier. Two of the six
       were wrong - the utilities are a service and are on the Services tab now,
       and "Retail & consumer services" was two separate companies added
       together. BusinessDebtManager has always treated the shops and the
       landlords as different borrowers with different rates, different leverage
       and different books; only the screen pretended otherwise.

       WHAT THE STATEMENTS ARE. Every sector reports the same statement in the
       same order, and it is a real one: revenue down to net income through
       operating income, interest and property tax, with LAST MONTH beside it.
       The comparative column is the difference between a statement that is
       correct and a statement that is readable - a $2.1M profit says nothing;
       $2.1M against $3.4M says the sector halved.

       That comes out of SectorBooks rather than out of the handlers, because a
       handler holds this month and nothing else, and because five handlers in
       five shapes is not something six screens should each have to know.

       THE LIST AS CARDS (0.7.30). Three columns in Build's market order, each
       card the business's net income and its last two years, its workers, how
       much of its plant runs and what cuts it most, and its investors' word
       for the month in a kind - building, selling, land, staff, a licence,
       ore, supply, credit, money, enough - with the kind's icon and colour
       (BuildCard.wordKind()). Over them the city's four: what they kept,
       how many lost, who works there, and the range they run at with the
       city's throttles named, a door to the Build category that relieves the
       thinnest of them.
       ===================================================================== */

    /** The tab as the panel draws it (UX10). */
    private final SectorPanel panel = new SectorPanel(this);

    /** Which sector's books are open, or null for the list. */
    Sector openSector = null;
    /** The page a business opens on, and falls back to for a page it does not know: its month (UX21). */
    static final String SECTOR_HOME   = "The month";
    String sectorPage = SECTOR_HOME;

    /** The three pages, in the strip's order: The month, The books (its Picture and its Statement) and Investors. */
    static final String[] SECTOR_PAGES = {"The month", "The books", "Investors"};

    /** Whether the row is on The economy (no business open; UX20); false is the list or the chain, as `topPage` says, which the tab lands on as before. */
    boolean economy = false;

    /** The page The economy is drawn by (UX20). */
    private final EconomyPage economyPage = new EconomyPage(this);

    /** The books' page and the investors', by the names the strip and the doors use. */
    static final String BOOKS = SECTOR_PAGES[1], INVESTORS = SECTOR_PAGES[2];

    /** Each page's icon on its chip: the plant, the ledger, the investors. */
    static final String[] PAGE_ICONS = {Icons.INDUSTRY, Icons.FINANCES, Icons.SECTOR};

    /** Today's page name for The month, which stays a door and is never drawn (UX21). */
    static final String OLD_MONTH = "Operations";

    /** The books' three statements, in the order The books draws them; the old page names "Income", "Balance sheet" and "Cash & debt" are doors to their part. */
    static final String[] STATEMENTS = {"Income", "Balance sheet", "Cash & debt"};

    /** Which statement of The books a door landed at, or null when none did: kept while the game runs, never saved (leaveCity() puts it back). */
    String booksAt = null;

    /**
     * The one place a page name becomes a page (UX21): a name of the three pages is itself; "Operations" is The month; "Income", "Balance sheet" and
     * "Cash & debt" are The books, with `booksAt` naming the statement they landed at; any other name falls back to the home page.
     */
    void land(String name) {
        if (OLD_MONTH.equals(name)) {
            sectorPage = SECTOR_HOME;
            return;
        }
        for (String statement : STATEMENTS) {
            if (!statement.equals(name)) continue;
            sectorPage = BOOKS;
            booksAt = statement;
            booksScroll = statement;
            return;
        }
        sectorPage = SECTOR_HOME;
        for (String p : SECTOR_PAGES) if (p.equals(name)) sectorPage = p;
    }

    /** Which "details" folds are open - kept while the game runs, not saved (0.7.30). */
    final java.util.Set<String> detailsOpen = new java.util.HashSet<>();

    /** Which statement lines are open, by sector and then by label (0.7.30: a waterfall's bar opens its line). */
    private final java.util.Map<String, java.util.Set<String>> linesOpen = new java.util.HashMap<>();

    /** The month each view was last drawn at: its figures count up and its ring sweeps once a month, not on every redraw. */
    private final java.util.Map<String, Integer> drawnAt = new java.util.HashMap<>();

    /** How much of the stage a business's fixed frame takes above its page's scroller - the head with who it is, the four figures, the pages, and their gaps (the investors' line is Investors' alone since UX21) - until the frame is laid out and its own height is read (0.7.30; frameOver()). */
    static final double FRAME_CHROME = 250;

    /** ...and the list's: its head, its three tabs and its four figures (0.7.30; UX21). */
    static final double LIST_CHROME = 232;

    /** ...and the chain's: its head, its three tabs and its four figures (UX21). */
    static final double CHAIN_CHROME = 232;

    /** What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - so the page is what is left under the frame as laid out (0.7.30). */
    static final double STAGE_REST = 36;

    /** How long a figure takes to count from last month's to this month's (0.7.30). */
    static final double COUNT_MILLIS = 400;

    /** ...and the plant's ring to sweep up from nothing (0.7.30). */
    static final double SWEEP_MILLIS = 700;

    /** Open one business's books from somewhere else in the game. */
    void openSectorBooks(Sector sector, String page) {
        openSector = sector;
        economy = false;
        land(page);
        ui.innerScrollAt.remove("showSectorMenu:body");
        showSectorMenu();
    }

    /** One business's income statement in the Statement view, in one draw (UX23: the map card's "Its statement"): its books at Income with the Statement view on. */
    void openSectorStatement(Sector sector) {
        openSector = sector;
        economy = false;
        land(STATEMENTS[0]);
        statementView = true;
        ui.innerScrollAt.remove("showSectorMenu:body");
        showSectorMenu();
    }

    /** One of the open business's pages, at its top; one of today's five names lands where land() says. */
    void open(String page) {
        land(page);
        ui.innerScrollAt.remove("showSectorMenu:body");
        showSectorMenu();
    }

    /** Back to the list, at its top. */
    void backToList() {
        openSector = null;
        economy = false;
        ui.innerScrollAt.remove("showSectorMenu:body");
        showSectorMenu();
    }

    /** The row's first chip: what the city makes and who buys it, at its top (UX20: it was Government's Output page). */
    void openEconomy() {
        openSector = null;
        economy = true;
        ui.innerScrollAt.remove("showSectorMenu:body");
        showSectorMenu();
    }

    /** A chip of the row pressed: The economy (UX20), or the list or the chain at its top (UX21). */
    void openTop(String chip) {
        if (TOP_PAGES[0].equals(chip)) {
            openEconomy();
            return;
        }
        topPage = chip;
        boolean picture = TOP_PAGES[2].equals(chip) && "Picture".equals(chainView);
        if (picture) chainState.camera.fit();
        backToList();
        if (picture && ui.frame != null) ui.frame.widen(true);
    }

    /** Which of the three tabs is on show: The economy where it is open, else the list or the chain (`topPage`). */
    String topOpen() {
        return economy ? TOP_PAGES[0] : topPage;
    }

    /**
     * The row of three tabs, the open one picked with its icon in the accent: at the head of The economy, the list and the chain, wide and
     * in the panel. Step chips, as the list's sorts are: a click on one is a player's click (BooksBench.press() finds its handler).
     */
    HBox topStrip() {
        HBox row = Kept.row(6);
        String open = topOpen();
        for (int i = 0; i < TOP_PAGES.length; i++) {
            String name = TOP_PAGES[i], svg = TOP_ICONS[i];
            boolean on = name.equals(open);
            row.getChildren().add(Kept.scope(name, () -> stepChip(name, () -> openTop(name), false, on,
                    icon(svg, on ? Palette.ACCENT : Palette.TEXT_LABEL, 13), Palette.SIZE_LABEL)));
        }
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The tab lands here: what every business in the city earned. */
    void showSectorMenu() {
        // Kept (KP4): the list, or the open business's page, is drawn over last time's nodes on a redraw.
        ui.keepMenu("showSectorMenu", () -> showSectorMenu(), pool, this::drawPage);
        landBooksScroll();
    }

    /**
     * The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the
     * pool, and what KeptBench runs kept and built new for KeptCheck - the list, or the business and
     * page `openSector` and `sectorPage` name (in the view `statementView` names).
     */
    void drawPage() {
        if (openSector != null) {
            drawSectorScreen();
            return;
        }
        // UX20: The economy is a scope of its own in each form, so neither it nor the list hands the other a node.
        if (economy) {
            if (ui.narrowNow()) Kept.scope("panel/economy", () -> economyPage.panel());
            else Kept.scope("economy", () -> economyPage.wide());
            return;
        }
        // Kept (KP4): the list is a scope of its own, so nothing of it is handed to a business's page; in the panel (UX10) another.
        if (chainOpen()) {
            if (ui.narrowNow()) Kept.scope("panel/chain", () -> panel.chain());
            else Kept.scope("chain", () -> chainScreen());
        } else if (ui.narrowNow()) Kept.scope("panel/list", () -> panel.list());
        else Kept.scope("list", () -> listScreen());
    }

    /** Whether this draw of a view is the first since its month changed - the count-ups and the sweep run then and on no other redraw (and, with UserInterface.countsUp(), only at a clock speed a figure can count at). */
    private boolean freshMonth(String view) {
        Integer was = drawnAt.put(view, ui.game.getMonth());
        return was == null || was != ui.game.getMonth();
    }

    /** The fixed frame over a scrolling page, at the page's width: the shape every redrawn tab has (Infrastructure's, 0.7.29). */
    void frameOver(VBox frame, VBox page, double chrome) {
        frame.setMaxWidth(PAGE_WIDE);
        frame.setFillWidth(true);
        frame.setPadding(Pieces.FRAME_ROOM);
        body = ui.scrolled(page, chrome);
        final javafx.scene.control.ScrollPane scroller = body;
        // Kept (KP4): both bindings are made once per scroller, since a kept page is handed back each draw with the
        // scroller and frame it is already bound to; a draw never unbinds and binds again.
        if (scroller.getProperties().get(BOUND_TO_FRAME) != frame) {
            // ...AND AS TALL AS WHAT IS LEFT UNDER THE FRAME, whatever the frame's
            // height: the investors' line takes a second line for Retail's bank
            // branches, or for a long word, and a constant would leave the whole
            // menu a scrollbar of its own. `chrome` holds until the frame is laid out.
            scroller.prefHeightProperty().unbind();
            scroller.prefHeightProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> Math.max(260, ui.menuScroller.getHeight()
                            - (frame.getHeight() > 0 ? frame.getHeight() + STAGE_REST : chrome)),
                    ui.menuScroller.heightProperty(), frame.heightProperty()));
            scroller.getProperties().put(BOUND_TO_FRAME, frame);
        }
        if (page.getProperties().get(BOUND_TO_SCROLLER) != scroller) {
            page.prefWidthProperty().unbind();
            page.prefWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> Math.min(PAGE_WIDE, Math.max(320, scroller.getViewportBounds().getWidth())),
                    scroller.viewportBoundsProperty()));
            page.getProperties().put(BOUND_TO_SCROLLER, scroller);
        }
        ui.setPage(frame, scroller);
    }

    /** The key in a kept scroller's properties for the frame its height is bound to, and in a kept page's for the scroller its width is bound to (frameOver()). */
    private static final String BOUND_TO_FRAME = "sector.frame", BOUND_TO_SCROLLER = "sector.scroller";

    /** The page's scroller. */
    javafx.scene.control.ScrollPane body;

    /* ---------------------------------------------------------------------
       THE LIST (0.7.30)
       --------------------------------------------------------------------- */

    /** What the list's (i) holds. */
    static final String LIST_INFO = "What the city's businesses kept this month, after tax - a row each for the businesses with something "
            + "standing or on site: what it runs at (or the homes let), its workers, what it kept and its move on last month. The gate that "
            + "holds most of the plants, and the one word the investors share, are said once on top and on no row; a row says its own gate "
            + "only where it is another. The businesses with nothing standing are folded by why, each an icon that opens its books.\n\n"
            + "A row opens the business's books. By family the rows stand under Build's families; by what they kept, the biggest first, "
            + "each with a bar of its share of all that was kept; by what they run at, the lowest first.";

    /** The empty books' sentence (the old list's alert). */
    static final String NOTHING_YET_LIST = "The sector books are written when a month closes. This city has not "
            + "closed one since it was loaded - press the arrow once and every statement behind these rows fills in.";

    /** ...and a business's (the old page's alert). */
    static final String NOTHING_YET_SECTOR = "This city has not closed a month since it was loaded, so there is no "
            + "statement to draw. Press the arrow once.";

    /** Sectors' three tabs, the chips at the head of every form: The economy (UX20's page, Government's Output moved here), the list, the chain. */
    static final String[] TOP_PAGES = {"The economy", "The list", "The chain"};

    /** Each tab's icon on its chip: the report's line, the sectors' mark, a link. */
    static final String[] TOP_ICONS = {Icons.REPORTS, Icons.SECTOR, Icons.LINKED};

    /** The words on the list's three sorts' chips, in SectorsView.Order's order, and what the list says under them of the one on. */
    static final String[] ORDER_WORDS = {"By family", "By what it kept", "By what it runs at"};
    static final String[] ORDER_SAYS = {"Build's families, the sectors in its market order",
            "the biggest first; the bar under a name is its share of all that was kept",
            "the lowest first; the bar under a name is what it runs at"};

    /** The width and height of the bar under a row's name (px). */
    static final double ROW_BAR_WIDE = 120, ROW_BAR_HIGH = 4;

    /** The icon of each gate in SectorFlow.THROTTLES' order, on the line that says it. */
    static final String[] GATE_ICONS = {Icons.STAFF, Icons.UTILITIES, Icons.DROP, Icons.ROADS, Icons.HEALTH, Icons.LORRY};

    /** Which of the three tabs is open - kept while the game runs, never saved; the list lands first. */
    String topPage = TOP_PAGES[1];

    /** The order the list is sorted in - kept while the game runs, never saved; by family first. */
    SectorsView.Order listOrder = SectorsView.Order.FAMILY;

    /** A way out of a line the list says once: the words on its button and where it goes. */
    private record Door(String words, Runnable go) { }

    /** Whether the chain is the tab on show (The economy is `economy`'s, and the list is the rest). */
    boolean chainOpen() {
        return !economy && TOP_PAGES[2].equals(topPage);
    }

    void listScreen() {
        SectorBooks books = ui.game.getSectorBooks();
        List<Sector> order = marketOrder();
        // ...and a month that lands while the clock runs too fast to follow (UserInterface.COUNT_UP_TOP)
        // sets its figures at once: the count-up would never finish before the next month's (KP4).
        boolean animate = freshMonth("list") && ui.countsUp();

        VBox page = widePage();
        page.getChildren().add(Kept.scope("body", this::listBody));
        HBox head = Kept.scope("head", () -> pageHead("Sector economy", Palette.BUSINESS, null, null, LIST_INFO));
        VBox frame = Kept.column(Palette.GAP, head, Kept.scope("strip", this::topStrip),
                Kept.scope("vitals", () -> listVitals(books, order, animate)));
        frameOver(frame, page, LIST_CHROME);
    }

    /** The chain tab, wide: its head, its tabs and its four figures over its page. */
    void chainScreen() {
        SectorBooks books = ui.game.getSectorBooks();
        List<Sector> order = marketOrder();
        boolean animate = freshMonth("chain") && ui.countsUp();

        VBox page = widePage();
        page.getChildren().add(Kept.scope("body", this::chainBody));
        HBox head = Kept.scope("head", () -> pageHead("Picture".equals(chainView) ? "The chain's picture" : "The chain", Palette.BUSINESS));
        VBox frame = Kept.column(Palette.GAP, head, Kept.scope("strip", this::topStrip),
                Kept.scope("vitals", () -> chainVitals(books, order, animate)));
        frameOver(frame, page, CHAIN_CHROME);
    }

    /** The chain's three sale-record figures, in both views. */
    HBox chainVitals(SectorBooks books, List<Sector> order, boolean animate) {
        ChainView.Chain chain = ChainView.picture(ui.game);
        ChainView.Figures f = chain.figures();
        return vitalsBar(
                kpi("IMPORTED", chain.recorded() ? m(f.imported()) : "—", f.importedNote(), Palette.TEXT_HEAD, f.measure(), null, null),
                kpi("EXPORTED", chain.recorded() ? m(f.exported()) : "—", f.exportedNote(), Palette.TEXT_HEAD, f.measure(), null, null),
                kpi("THE BALANCE", chain.recorded() ? m(f.balance()) : "—", "sold abroad less bought", Palette.TEXT_HEAD, f.measure(), null, null));
    }

    /** BOUGHT ABROAD's and SOLD ABROAD's figure: the share that goes abroad as a whole percent, a dash before anything is bought or sold. */
    static String abroadWords(ChainView.Side side) {
        double share = side.abroadShare();
        return Double.isFinite(share) ? BuildScreen.pct(share) : "\u2013";
    }

    /** What is under BOUGHT ABROAD: the sum abroad of the sum bought. */
    static String boughtNote(ChainView.Chain chain) {
        return m(chain.bought().abroad()) + " of the " + m(chain.bought().total()) + "\nthey buy a month";
    }

    /** ...and under SOLD ABROAD. */
    static String soldNote(ChainView.Chain chain) {
        return m(chain.sold().abroad()) + " of " + m(chain.sold().total()) + "\nthey sell a month";
    }

    /** BOUGHT ABROAD's (i). */
    static final String BOUGHT_INFO = "Everything the city's businesses bought this month, goods and services alike, and how much of it was bought "
            + "abroad: the rest was bought from another business in the city. Under it the sum abroad of the whole sum.";

    /** SOLD ABROAD's (i). */
    static final String SOLD_INFO = "Everything the city's businesses sold this month, goods and work alike, and how much of it was sold abroad: "
            + "the rest was bought in the city, by its households, its businesses and its government. Under it the sum abroad of the whole sum.";

    /** What the chain's head says of itself, behind its (i). */
    static final String CHAIN_INFO = "Every sector in its place in the chain, from the ground to the shops: to the left what it bought in a month, "
            + "to the right what it sold, each bar split teal for what stayed in the city and grey for what was bought or sold abroad, and every "
            + "bar on the one scale (the largest sum on the page). A press on a row opens the sector's books. The sectors with nothing standing "
            + "are icons on their stage's line, with how many and why.\n\nUnder it, each good the town buys abroad that a sector here would "
            + "make, and that sector's own reason for not making it.";

    /** The combined Picture opens first (UX26); UX21's By stage stays beside it. */
    static final String[] CHAIN_VIEWS = {"Picture", "By stage"};
    final ChainPane.State chainState = new ChainPane.State();

    /** Which of CHAIN_VIEWS is open - kept while the game runs, never saved (leaveCity() puts it back on the first). */
    String chainView = CHAIN_VIEWS[0];

    /** The width and height of the bar of a chain row (px), the width of the middle where the sector stands, and the two tones of a bar. */
    static final double CHAIN_BAR_WIDE = 84, CHAIN_BAR_HIGH = 6, CHAIN_MID_WIDE = 168;
    static final String CITY_TONE = Palette.PEOPLE, ABROAD_TONE = Palette.TEXT_LABEL;

    /** The Icons mark of each stage of the chain, in ChainView.Stage's order. */
    static final String[] STAGE_ICONS = {Icons.FARMS, Icons.INDUSTRY, Icons.GEAR, Icons.SHOPS};

    /**
     * The chain's page in either form (the panel's column or the wide page's width): the gate that holds most of the plants and the
     * word the investors share, said once on top as the list says them; the views' chips where there are two or more; the open view
     * (By stage: each sector in its stage, what it bought to the left and what it sold to the right); and where the chain breaks. Every
     * figure is ChainView's and SectorsView's. With no month recorded it says so, and draws no row.
     */
    VBox chainBody() {
        ChainView.Chain chain = ChainView.of(ui.game);
        List<SectorsView.Row> rows = SectorsView.rows(ui.game);
        SectorsView.Gate gate = SectorsView.heldMost(rows);
        SectorsView.Cause cause = SectorsView.sharedCause(ui.game, rows);

        VBox body = Kept.column(Palette.GAP);
        body.getChildren().add(Kept.scope("views", this::chainViews));
        if ("Picture".equals(chainView)) {
            ChainView.Chain picture = ChainView.picture(ui.game);
            var pictureGame = ui.game;
            boolean panel = ui.narrowNow();
            ChainPane pane = Kept.scope("picture", () -> ChainPane.of(picture, PAGE_WIDE - 60, 430,
                    chainState, key -> openSectorBooks(pictureGame.getSectors().byKey(key), SECTOR_HOME),
                    key -> Icons.ofSector(pictureGame.getSectors().byKey(key))));
            pane.navigationContext(List.of(pictureGame, panel), () -> ui.game == pictureGame && chainOnShow()
                    && "Picture".equals(chainView) && ui.narrowNow() == panel);
            body.getChildren().add(pane);
            body.getChildren().add(Kept.scope("breaks", () -> breaksOf(chain)));
            return body;
        }
        boolean empty = ui.game.getSectorBooks().isEmpty();
        if (empty) body.getChildren().add(Kept.scope("empty", this::nothingYet));
        body.getChildren().addAll(alarms(gate, cause));
        if (empty) return body;
        body.getChildren().add(Kept.scope("view/" + chainView, () -> byStage(chain, rows)));
        body.getChildren().add(Kept.scope("breaks", () -> breaksOf(chain)));
        return body;
    }

    /** The chain's views as chips, the open one picked. */
    private HBox chainViews() {
        HBox chips = Kept.row(6);
        for (String name : CHAIN_VIEWS) {
            chips.getChildren().add(Kept.scope("view:" + name, () -> stepChip(name, () -> {
                chainView = name;
                if ("Picture".equals(name)) {
                    chainState.camera.fit();
                    if (ui.frame != null) ui.frame.widen(true);
                }
                ui.innerScrollAt.remove("showSectorMenu:body");
                showSectorMenu();
            }, false, name.equals(chainView), null, Palette.SIZE_LABEL)));
        }
        chips.setAlignment(Pos.CENTER_LEFT);
        return chips;
    }

    /** The page's frame: a raised card under its own padding. */
    private static void raise(VBox box) {
        box.setStyle("-fx-padding: 10 14 10 14; -fx-background-color: " + Palette.RAISED
                + "; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
    }

    /**
     * By stage: each stage of the chain, from the ground to the shops, a line for it (its icons for the sectors with nothing standing,
     * how many and why) and a row for each sector with something standing - what it bought to its left, its name and what it kept and
     * ran at in the middle, what it sold to its right, each bar split city and abroad and every bar on the one scale.
     */
    private VBox byStage(ChainView.Chain chain, List<SectorsView.Row> rows) {
        Map<Sector, SectorsView.Row> rowOf = new java.util.HashMap<>();
        for (SectorsView.Row r : rows) rowOf.put(r.sector(), r);
        double scale = 0;
        for (ChainView.Link l : chain.links()) if (l.standing()) scale = Math.max(scale, Math.max(l.bought().total(), l.sold().total()));
        final double most = scale;

        HBox legend = Kept.row(10, Kept.scope("a month", () -> caption("a month", Palette.TEXT_MUTED)),
                Kept.scope("city", () -> keyPart(CITY_TONE, "in the city", "")), Kept.scope("abroad", () -> keyPart(ABROAD_TONE, "abroad", "")));
        legend.setAlignment(Pos.CENTER_LEFT);
        VBox box = Kept.column(0, Kept.scope("head", () -> head("THE CHAIN, FROM THE GROUND TO THE SHOPS", CHAIN_INFO, legend)),
                Kept.scope("sides", () -> chainCells(Kept.scope("bought", () -> sideHead("\u2190 WHAT IT BOUGHT")),
                        Kept.region(), Kept.scope("sold", () -> sideHead("WHAT IT SOLD \u2192")))));
        for (ChainView.Stage st : ChainView.businessStages()) {
            box.getChildren().add(Kept.scope("stage/" + st, () -> stageOf(chain, st, rowOf, most)));
        }
        raise(box);
        return box;
    }

    /** What a side of the chain's rows is headed in: a caption that stays the width of its words, so it stands beside the middle. */
    private static Label sideHead(String words) {
        Label l = caption(words, Palette.TEXT_MUTED);
        l.setMaxWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** One stage: its line, then a row for each of its sectors with something standing. */
    private VBox stageOf(ChainView.Chain chain, ChainView.Stage st, Map<Sector, SectorsView.Row> rowOf, double scale) {
        VBox box = Kept.column(0, Kept.scope("line", () -> stageLine(chain, st)));
        for (ChainView.Link l : ChainView.inStage(chain, st)) {
            if (l.standing()) box.getChildren().add(Kept.scope(l.sector().key(), () -> chainRow(l, rowOf.get(l.sector()), scale)));
        }
        return box;
    }

    /** A stage's line: its icon and name, and to the right an icon for each of its sectors with nothing standing, how many and the first two reasons. */
    private HBox stageLine(ChainView.Chain chain, ChainView.Stage st) {
        Label name = Kept.label(st.label().toUpperCase(java.util.Locale.ROOT));
        name.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox line = Kept.row(8, Kept.scope("icon", () -> icon(STAGE_ICONS[st.ordinal()], Palette.TEXT_LABEL, 13)), name);
        List<Sector> bare = ChainView.bare(chain, st);
        if (!bare.isEmpty()) {
            List<String> reasons = ChainView.bareReasons(ui.game, chain, st);
            Label why = Kept.scope("why", () -> {
                Label l = Kept.label(bare.size() + ": " + String.join(", ", reasons.subList(0, Math.min(2, reasons.size()))));
                l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                l.setMinWidth(Region.USE_PREF_SIZE);
                l.setId("chain.why." + st);
                return l;
            });
            HBox icons = Kept.scope("bare", () -> {
                List<Node> kids = new ArrayList<>();
                for (Sector x : bare) kids.add(Kept.scope(x.key(), () -> sectorIcon(x, 20, 11, Palette.TEXT_LABEL, "chain.bare." + x.key())));
                HBox row = Kept.row(3);
                Kept.set(row.getChildren(), kids);
                row.setAlignment(Pos.CENTER_LEFT);
                return row;
            });
            line.getChildren().addAll(spring(), icons, why);
        }
        line.setAlignment(Pos.CENTER_LEFT);
        line.setStyle("-fx-padding: 10 4 4 4;");
        line.setId("chain.stage." + st);
        return line;
    }

    /** A row of the chain's three cells: what was bought, the sector in the middle, what was sold - the two outer cells share what the middle leaves. */
    private HBox chainCells(Node bought, Node mid, Node sold) {
        HBox left = Kept.row(8, bought), right = Kept.row(8, sold);
        left.setAlignment(Pos.CENTER_RIGHT);
        right.setAlignment(Pos.CENTER_LEFT);
        for (HBox side : new HBox[] {left, right}) {
            side.setMinWidth(0);
            side.setPrefWidth(0);
            HBox.setHgrow(side, Priority.ALWAYS);
        }
        if (mid instanceof Region r) {
            r.setMinWidth(CHAIN_MID_WIDE);
            r.setPrefWidth(CHAIN_MID_WIDE);
            r.setMaxWidth(CHAIN_MID_WIDE);
        }
        HBox row = Kept.row(10, left, mid, right);
        row.setAlignment(Pos.CENTER);
        return row;
    }

    /** What one side of a link was: its sum and, where it was anything, its bar split city and abroad on the page's scale. */
    private HBox sideOf(ChainView.Side side, double scale, String key, boolean bought) {
        boolean any = side.total() > 0;
        Label sum = Kept.label(m(side.total()));
        sum.setMinWidth(Region.USE_PREF_SIZE);
        sum.setStyle(Palette.figure(Palette.SIZE_BODY, any ? Palette.TEXT_BODY : Palette.TEXT_SPENT));
        sum.setId((bought ? "chain.bought." : "chain.sold.") + key);
        List<Node> kids = new ArrayList<>();
        kids.add(sum);
        if (any && scale > 0) kids.add(Kept.scope("bar", () -> {
            List<Segment> parts = List.of(Segment.of(side.city(), CITY_TONE), Segment.of(side.abroad(), ABROAD_TONE));
            return segmentBar(parts, scale, null, CHAIN_BAR_WIDE, CHAIN_BAR_HIGH);
        }));
        if (!bought) java.util.Collections.reverse(kids);
        HBox cell = Kept.row(8);
        Kept.set(cell.getChildren(), kids);
        cell.setAlignment(bought ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        cell.setId("chain.side." + (bought ? "bought." : "sold.") + key);
        return cell;
    }

    /**
     * One sector with something standing: what it bought (its sum, then its bar), its icon, name and what it kept and ran at, what it sold
     * (its bar, then its sum). The whole row opens the sector's books; Freight's opens Infrastructure's Freight page.
     */
    private HBox chainRow(ChainView.Link l, SectorsView.Row r, double scale) {
        Sector x = l.sector();
        boolean loses = r.kept() <= -Money.foldAt(.0005);
        Label name = Kept.label(x.label());
        name.setMinWidth(0);
        name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        Kept.tip(name, x.blurb() == null || x.blurb().isBlank() ? x.label() : x.blurb(), 300);
        Label kept = Kept.label("kept " + m(r.kept()) + (r.standing() > 0 ? " \u00b7 " + BuildScreen.pct(runsFill(r)) : ""));
        kept.setMinWidth(0);
        kept.setStyle(Palette.words(Palette.SIZE_CAPTION, loses ? Palette.BAD : Palette.TEXT_MUTED));
        kept.setId("chain.kept." + x.key());
        VBox names = Kept.column(1, name, kept);
        names.setMinWidth(0);
        HBox.setHgrow(names, Priority.ALWAYS);
        HBox mid = Kept.row(8, iconSquare(Icons.ofSector(x), loses ? Palette.BAD : Palette.BUSINESS, 24, 14), names);
        mid.setAlignment(Pos.CENTER_LEFT);

        HBox row = chainCells(Kept.scope("bought", () -> sideOf(l.bought(), scale, x.key(), true)), mid,
                Kept.scope("sold", () -> sideOf(l.sold(), scale, x.key(), false)));
        row.setId("chain.row." + x.key());
        opens(row, opener(x), "-fx-padding: 5 4 5 4; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;");
        return row;
    }

    /** Where a press on a sector goes: its books, or Infrastructure's Freight page for Freight. */
    private Runnable opener(Sector x) {
        return x == ui.game.getSectors().freight() ? () -> ui.infrastructureScreen.open("Freight") : () -> openSectorBooks(x, SECTOR_HOME);
    }

    /**
     * Where the chain breaks: each good the town buys abroad that a sector here makes, the most paid abroad first - the maker's icon, the
     * good with what is paid abroad and its share, the gate the maker's best building meets first in its own words and the investors', and the
     * maker's name, a door to its page.
     */
    private VBox breaksOf(ChainView.Chain chain) {
        Label what = Kept.label("bought abroad, and the sector here that would make it");
        what.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        VBox box = Kept.column(0, Kept.scope("head", () -> head("WHERE THE CHAIN BREAKS", null, what)));
        if (chain.breaks().isEmpty()) {
            box.getChildren().add(Kept.scope("none", () -> caption("The town buys abroad nothing a sector here makes.", Palette.TEXT_MUTED, " -fx-padding: 6 2 2 2;")));
        }
        for (ChainView.Break b : chain.breaks()) box.getChildren().add(Kept.scope(b.good().name(), () -> breakRow(b)));
        raise(box);
        return box;
    }

    private HBox breakRow(ChainView.Break b) {
        Sector x = b.maker();
        String share = b.allAbroad() ? "all abroad" : BuildScreen.pct(b.abroadShare()) + " abroad";
        Label good = Kept.label(b.name() + " \u00b7 " + m(b.abroad()) + " a month, " + share);
        good.setWrapText(true);
        good.setMinWidth(0);
        good.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        good.setId("chain.good." + b.good().name());
        String word = b.word() == null ? "" : b.word().startsWith("Holding: ") ? b.word().substring("Holding: ".length()) : b.word();
        Label why = Kept.label(b.gateWord() + (word.isBlank() ? "" : " \u00b7 " + word));
        why.setWrapText(true);
        why.setMinWidth(0);
        why.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        why.setId("chain.gate." + b.good().name());
        VBox says = Kept.column(2, good, why);
        says.setMinWidth(0);
        HBox.setHgrow(says, Priority.ALWAYS);
        Label maker = Kept.label(x.label() + " \u203a");
        maker.setMinWidth(Region.USE_PREF_SIZE);
        maker.setStyle(Palette.words(Palette.SIZE_BODY, Palette.ACCENT));
        maker.setId("chain.maker." + b.good().name());
        HBox row = Kept.row(10, iconSquare(Icons.ofSector(x), Palette.BUSINESS, 28, 15), says, maker);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setId("chain.break." + b.good().name());
        opens(row, opener(x), "-fx-padding: 7 4 7 4; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;");
        return row;
    }

    /**
     * The list's page in either form (the panel's column or the wide page's width): the gate that holds most of the plants and the
     * word the investors share, each said once on top; the sort; a row each for the sectors with something standing or on site; and
     * the sectors with nothing standing, folded by why. Every figure is SectorsView's.
     */
    VBox listBody() {
        List<SectorsView.Row> rows = SectorsView.rows(ui.game);
        SectorsView.Gate gate = SectorsView.heldMost(rows);
        SectorsView.Cause cause = SectorsView.sharedCause(ui.game, rows);
        List<SectorsView.Fold> folds = SectorsView.folds(ui.game, rows);
        List<SectorsView.Row> shown = new ArrayList<>();
        for (SectorsView.Row r : SectorsView.sorted(rows, listOrder)) if (r.standing() > 0 || r.onSite() > 0) shown.add(r);

        VBox body = Kept.column(Palette.GAP);
        if (ui.game.getSectorBooks().isEmpty()) body.getChildren().add(Kept.scope("empty", this::nothingYet));
        body.getChildren().addAll(alarms(gate, cause));
        body.getChildren().add(Kept.scope("sort", this::sortLine));
        body.getChildren().add(Kept.scope("rows", () -> rowsOf(shown, gate)));
        if (!folds.isEmpty()) body.getChildren().add(Kept.scope("folds", () -> foldsOf(folds)));
        return body;
    }

    /** The empty books' line, the list's and the chain's: nothing recorded yet. */
    private HBox nothingYet() {
        return alertLine(Icons.ALERT, Palette.WARN, "Nothing recorded yet", NOTHING_YET_LIST, null);
    }

    /** The two lines the list and the chain say on top, each only where there is one: the gate that holds most of the plants, and the word the investors share. */
    private List<Node> alarms(SectorsView.Gate gate, SectorsView.Cause cause) {
        List<Node> out = new ArrayList<>();
        if (gate != null) out.add(Kept.scope("gate", () -> gateAlarm(gate)));
        if (cause != null) out.add(Kept.scope("cause", () -> causeAlarm(cause)));
        return out;
    }

    /** The gate that holds most of the plants, said once: "roads 43% · under 6 sectors", and the way to relieve it. */
    private HBox gateAlarm(SectorsView.Gate gate) {
        Door door = gateDoor(gate.throttle());
        Node right = door == null ? null : Kept.scope("door", () -> stepChip(door.words() + " ›", door.go(), false));
        HBox line = alertLine(GATE_ICONS[gate.throttle()], Palette.BAD,
                gate.name() + " " + BuildScreen.pct(gate.ratio()) + " · under " + gate.sectors().size() + " sectors",
                "The gate that holds the most plants this month: of the six a plant is run at (its posts filled, the power, the water, "
                + "the road, the health and its freight), the lowest of each business's. It is said here once and on no row; a row "
                + "says its own gate only where it is another.", right);
        line.setId("sectors.gate");
        return line;
    }

    /** The word most of the investors share, said once: "the bank is short of capital · 4 sectors", with the sectors as icons that open their books. */
    private HBox causeAlarm(SectorsView.Cause cause) {
        Door door = causeDoor(cause.kind());
        HBox right = Kept.row(8, Kept.scope("icons", () -> {
            List<Node> kids = new ArrayList<>();
            for (Sector x : cause.sectors()) kids.add(Kept.scope(x.key(), () -> sectorIcon(x, 22, 12, Palette.WARN, "sectors.cause." + x.key())));
            HBox icons = Kept.row(4);
            Kept.set(icons.getChildren(), kids);
            return icons;
        }));
        if (door != null) right.getChildren().add(Kept.scope("door", () -> stepChip(door.words() + " ›", door.go(), false)));
        right.setAlignment(Pos.CENTER_LEFT);
        HBox line = alertLine(Icons.SECTOR, Palette.WARN, cause.word() + " · " + cause.sectors().size() + " sectors",
                "What the investors of these sectors said this month, the same for all of them: said here once and on no row.", right);
        line.setId("sectors.cause");
        return line;
    }

    /** The screen that relieves a gate (SectorFlow.THROTTLES' order): People for the staff, the Build category the strip's door names for power, water and health, Infrastructure for the roads and the freight. */
    private Door gateDoor(int throttle) {
        switch (throttle) {
            case 0:  return new Door("People", () -> ui.pressRail("population"));
            case 1:
            case 2:  return new Door("Utilities", () -> ui.buildScreen.openCategory(BuildAdvice.UTILITIES));
            case 3:  return new Door("Roads", () -> ui.infrastructureScreen.open("Roads"));
            case 4:  return new Door("Healthcare", () -> ui.buildScreen.openCategory(BuildAdvice.HEALTHCARE));
            case 5:  return new Door("Freight", () -> ui.infrastructureScreen.open("Freight"));
            default: return null;
        }
    }

    /** The screen that answers a shared word: the bank for credit and money, the land office for land, People for staff; none for the rest. */
    private Door causeDoor(BuildCard.WordKind kind) {
        switch (kind) {
            case CREDIT:
            case MONEY: return new Door("Bank", () -> ui.pressRail("bank"));
            case LAND:  return new Door("Land office", () -> ui.pressRail("land"));
            case STAFF: return new Door("People", () -> ui.pressRail("population"));
            default:    return null;
        }
    }

    /** A sector's icon in a square that opens its books, its name on hover. */
    private Node sectorIcon(Sector x, double box, double size, String tone, String id) {
        Region icon = iconSquare(Icons.ofSector(x), tone, box, size);
        icon.setId(id);
        Kept.give(icon.cursorProperty(), javafx.scene.Cursor.HAND);
        Kept.tip(icon, x.label(), 300);
        Kept.give(icon.onMouseClickedProperty(), e -> openSectorBooks(x, SECTOR_HOME));
        return icon;
    }

    /** The three sorts as chips, and under them what the one on says. */
    private VBox sortLine() {
        HBox chips = Kept.row(6);
        for (SectorsView.Order o : SectorsView.Order.values()) {
            chips.getChildren().add(Kept.scope("order/" + o, () -> stepChip(ORDER_WORDS[o.ordinal()], () -> {
                listOrder = o;
                ui.innerScrollAt.remove("showSectorMenu:body");
                showSectorMenu();
            }, false, o == listOrder, null, Palette.SIZE_LABEL)));
        }
        chips.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(4, chips, Kept.scope("says", () -> caption(ORDER_SAYS[listOrder.ordinal()], Palette.TEXT_MUTED)));
    }

    /** The rows, under Build's families as small heads when sorted by family. */
    private VBox rowsOf(List<SectorsView.Row> shown, SectorsView.Gate said) {
        VBox box = Kept.column(0);
        String last = null;
        java.util.Map<String, Integer> seen = new java.util.HashMap<>();
        for (SectorsView.Row r : shown) {
            if (listOrder == SectorsView.Order.FAMILY) {
                String family = r.family() == null ? "Other" : r.family();
                if (!family.equals(last)) {
                    int n = seen.merge(family, 1, Integer::sum);
                    box.getChildren().add(Kept.scope("family/" + family + "/" + n, () -> familyHead(family)));
                    last = family;
                }
            }
            box.getChildren().add(Kept.scope(r.sector().key(), () -> listRow(r, said)));
        }
        return box;
    }

    private Label familyHead(String family) {
        Label l = Kept.label(family);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL) + " -fx-padding: 10 2 4 2;");
        l.setId("sectors.family." + family);
        return l;
    }

    /**
     * One sector with something standing or on site: its icon, its name and what it runs at (or the homes let) - its gate
     * only where it is not the one said on top - its workers, what it kept and its move on last month; the word only where
     * it is news. The whole row opens the sector's books; Freight's opens Infrastructure's Freight page.
     */
    private VBox listRow(SectorsView.Row r, SectorsView.Gate said) {
        Sector x = r.sector();
        boolean loses = r.kept() <= -Money.foldAt(.0005);
        Label name = Kept.label(x.label());
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        Kept.tip(name, x.blurb() == null || x.blurb().isBlank() ? x.label() : x.blurb(), 300);

        List<Node> says = new ArrayList<>();
        says.add(Kept.scope("runs", () -> rowWords(runsWords(r), r.standing() > 0 ? Palette.TEXT_BODY : Palette.TEXT_SPENT, "sectors.runs." + x.key())));
        if (r.standing() > 0 && r.gate() >= 0 && (said == null || r.gate() != said.throttle())) {
            says.add(Kept.scope("gate", () -> rowWords("· " + SectorFlow.THROTTLES[r.gate()] + " " + BuildScreen.pct(r.gateRatio()), Palette.WARN, "sectors.gate." + x.key())));
        }
        if (r.standing() > 0 && r.onSite() > 0) says.add(Kept.scope("site", () -> rowWords("· " + r.onSite() + " on site", Palette.TEXT_MUTED, null)));
        if (r.news() != null) {
            says.add(Kept.scope("news", () -> rowWords(r.news(), SectorsView.LOSING.equals(r.news()) ? Palette.BAD : Palette.WARN, "sectors.news." + x.key())));
        }
        javafx.scene.layout.FlowPane line = Kept.flow(6, 0);
        Kept.set(line.getChildren(), says);
        VBox names = Kept.column(3, name, line);
        names.setMinWidth(0);
        HBox.setHgrow(names, Priority.ALWAYS);
        double fill = listOrder == SectorsView.Order.KEPT ? r.share() : r.standing() > 0 ? runsFill(r) : Double.NaN;
        if (Double.isFinite(fill)) names.getChildren().add(Kept.scope("bar", () -> bar(fill, Palette.BUSINESS, ROW_BAR_WIDE, ROW_BAR_HIGH)));

        Label workers = Kept.label(String.format("%,.0f", r.workers()));
        workers.setStyle(Palette.figure(Palette.SIZE_BODY, Palette.TEXT_BODY));
        workers.setId("sectors.workers." + x.key());
        VBox workCell = Kept.column(0, workers, Kept.scope("workers", () -> caption("workers", Palette.TEXT_MUTED)));
        workCell.setAlignment(Pos.TOP_RIGHT);
        workCell.setMinWidth(58);

        Label kept = Kept.label(m(r.kept()));
        kept.setMinWidth(Region.USE_PREF_SIZE);
        kept.setStyle(Palette.figure(Palette.SIZE_SECTION, loses ? Palette.BAD : Palette.TEXT_HEAD));
        kept.setId("sectors.kept." + x.key());
        Label move = Kept.label(r.moved());
        move.setMinWidth(Region.USE_PREF_SIZE);
        move.setStyle(Palette.words(Palette.SIZE_CAPTION, moveColour(r.moveTone())));
        move.setId("sectors.move." + x.key());
        VBox keptCell = Kept.column(0, kept, move);
        keptCell.setAlignment(Pos.TOP_RIGHT);
        keptCell.setMinWidth(84);

        HBox top = Kept.row(10, iconSquare(Icons.ofSector(x), loses ? Palette.BAD : Palette.BUSINESS, 28, 15), names, workCell, keptCell);
        top.setAlignment(Pos.TOP_LEFT);
        VBox row = Kept.column(0, top);
        row.setId("sectors.row." + x.key());
        // (UXM1) Under the pointer it lights the sector's plants on the map beside the panel, red where it is losing (mockup 1).
        String losing = SectorsView.LOSING.equals(r.news()) ? "losing " + m(Math.abs(r.kept())) + " a month" : null;
        opensLighting(row, opener(x), "-fx-padding: 8 10 8 8; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;", () -> {
            MapBuildings.Lit works = MapBuildings.works(ui.game, x);
            return works == null || losing == null ? works : works.toned(Palette.BAD);
        }, losing == null ? List.of() : List.of(losing));
        return row;
    }

    /* ----- UXM1: the row under the pointer lights its buildings on the map -----

       The list's row lights its sector's plants on the map beside the panel, red for a losing sector (mockup 1), and The
       month's building row its kind alone (mockup 4's ITS BUILDINGS, "lit on the map"): what MapCards lights for the page
       (pageSet()) while the pointer is on the row, read again from the model's getters at each draw. Only in the panel, where
       the map is beside the page: wide, the map is under it. Nothing is drawn per pointer move: the map is lit again when the
       pointer comes onto a row or leaves it (MapCards.relight()), and a set of the same kinds keeps what MapLit read. */

    /** The row under the pointer that lights the map, what it lights, and the lines the legend says under a set in a tone; none. */
    private Region underRow;
    private java.util.function.Supplier<MapBuildings.Lit> underLit;
    private List<String> underWords = List.of();

    /**
     * What the row under the pointer lights on the map (MapCards.pageSet()), or null: none is, the row has left the window
     * or the pointer, or the page is wide.
     */
    MapBuildings.Lit underPointer() {
        Region row = underRow;
        if (row == null || underLit == null) return null;
        if (!row.isHover() || row.getScene() == null || !ui.narrowNow()) return null;
        return underLit.get();
    }

    /** Whether The chain is the page on show (MapLenses' call-outs stand at the town's edge beside it): Sectors' tab, no sector open, The chain at its top. */
    boolean chainOnShow() {
        return "sector".equals(ui.replayTabOf(ui.currentScreen)) && openSector == null && TOP_PAGES[2].equals(topOpen());
    }

    /** The legend's lines under a set the row under the pointer lights in a tone (MapCards.toneLines()): "losing $12.2k a month". */
    List<String> underWords() { return underPointer() == null ? List.of() : underWords; }

    /** The row now under the pointer and what it lights, or (lights null) the pointer gone from it: the map beside the panel lit again. */
    private void lightUnder(Region row, java.util.function.Supplier<MapBuildings.Lit> lights, List<String> words) {
        // A row's leaving that comes after its neighbour's entering leaves the neighbour lit.
        if (lights == null && underRow != row) return;
        underRow = lights == null ? null : row;
        underLit = lights;
        underWords = words == null ? List.of() : words;
        if (ui.frame != null) ui.frame.cards.relight();
    }

    /** A row that opens something, lit under the pointer as opens() lights it, and lighting what it is about on the map while the pointer is on it. */
    private void opensLighting(Region row, Runnable go, String rest, java.util.function.Supplier<MapBuildings.Lit> lights, List<String> words) {
        String hand = rest + " -fx-cursor: hand;", over = hand + " -fx-background-color: " + Palette.RAISED + ";";
        row.setStyle(row.isHover() ? over : hand);
        Kept.give(row.onMouseEnteredProperty(), e -> { row.setStyle(over); lightUnder(row, lights, words); });
        Kept.give(row.onMouseExitedProperty(), e -> { row.setStyle(hand); lightUnder(row, null, null); });
        Kept.give(row.onMouseClickedProperty(), e -> go.run());
    }

    /** A row that opens something, lit under the pointer (chosen from isHover() where it is set: KP2). */
    private void opens(Region row, Runnable go, String rest) {
        String hand = rest + " -fx-cursor: hand;", over = hand + " -fx-background-color: " + Palette.RAISED + ";";
        row.setStyle(row.isHover() ? over : hand);
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(over));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(hand));
        Kept.give(row.onMouseClickedProperty(), e -> go.run());
    }

    private static Label rowWords(String text, String tone, String id) {
        Label l = Kept.label(text);
        l.setStyle(Palette.words(Palette.SIZE_BODY, tone));
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setId(id);
        return l;
    }

    /** What a row's plant runs at in words: the grocers' "handed over 93% of what was asked", a landlord's homes let, a plant's rate, or what is on site with nothing standing. */
    static String runsWords(SectorsView.Row r) {
        if (r.standing() <= 0) return r.onSite() + " on site";
        if (r.sector() instanceof Retail shops) {
            // A save from before 0.7.43 carries the old sale's want, not the baskets asked for: nothing to say until a month runs.
            return shops.isSaleCounted() ? "handed over " + BuildScreen.pct(shops.getHouseholdShare()) + " of what was asked"
                    : "the sale is not counted yet";
        }
        return Double.isFinite(r.let()) ? BuildScreen.pct(r.let()) + " of its homes let" : "running at " + BuildScreen.pct(r.runsAt());
    }

    /** The share of the bar under a row's name when it is not the share of all that was kept: what it runs at, the homes let, the groceries handed over. */
    static double runsFill(SectorsView.Row r) {
        if (r.sector() instanceof Retail shops && shops.isSaleCounted()) return shops.getHouseholdShare();
        return Double.isFinite(r.let()) ? r.let() : r.runsAt();
    }

    /** The sectors with nothing standing and nothing on site, a line a reason: the reason, how many, and the sectors as icons that open their books. */
    private VBox foldsOf(List<SectorsView.Fold> folds) {
        Label head = Kept.label("NOTHING STANDING, BY WHY");
        head.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL) + " -fx-padding: 10 2 4 2;");
        head.setId("sectors.folds");
        VBox box = Kept.column(0, head);
        for (SectorsView.Fold f : folds) box.getChildren().add(Kept.scope("fold/" + f.reason(), () -> foldLine(f)));
        return box;
    }

    private HBox foldLine(SectorsView.Fold f) {
        Label reason = Kept.label(f.reason());
        reason.setMinWidth(110);
        reason.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_BODY));
        Label count = Kept.label(String.valueOf(f.sectors().size()));
        count.setMinWidth(Region.USE_PREF_SIZE);
        count.setStyle(Palette.figure(Palette.SIZE_BODY, Palette.TEXT_MUTED));
        List<Node> kids = new ArrayList<>();
        for (Sector x : f.sectors()) kids.add(Kept.scope(x.key(), () -> sectorIcon(x, 24, 13, Palette.TEXT_LABEL, "sectors.bare." + x.key())));
        javafx.scene.layout.FlowPane icons = Kept.flow(4, 4);
        Kept.set(icons.getChildren(), kids);
        HBox.setHgrow(icons, Priority.ALWAYS);
        HBox line = Kept.row(10, reason, count, icons);
        line.setAlignment(Pos.TOP_LEFT);
        line.setStyle("-fx-padding: 6 10 6 8; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;");
        line.setId("sectors.fold." + f.reason());
        return line;
    }

    /** The sectors in Build's market order: by the group their own buildings are under (BuildCard.groupRank()), then as Sectors lists them. */
    List<Sector> marketOrder() {
        return SectorsView.marketOrder(ui.game);
    }

    /**
     * The list's four figures: what they all kept, with its move on last
     * month; how many lost, the two that lost most named; who works there,
     * against the posts; and the range they run at, over every business with
     * a plant and posts, with the city's throttles that cut it named - a door
     * to the Build category that relieves the thinnest (D13).
     */
    HBox listVitals(SectorBooks books, List<Sector> order, boolean animate) {
        SectorsView.Figures l = SectorsView.figures(books, order, ui.game.getDenomination());
        VBox keptCell = keptCell(l, animate), losingCell = losingCell(l, order.size());

        VBox workCell = kpi("WORKERS", people(l.workers()), String.format("of %,d posts", l.posts()), Palette.TEXT_HEAD,
                null, null, null);

        // RUNNING AT: the range over every business with a plant and posts, and the city's throttles.
        final String category = l.door();
        VBox runCell = kpi("RUNNING AT", l.range(), l.throttles(), Palette.TEXT_HEAD, RUNNING_INFO,
                category == null ? null : "Build › " + category + ": the thinnest throttle",
                category == null ? null : () -> ui.buildScreen.openCategory(category));
        return vitalsBar(keptCell, losingCell, workCell, runCell);
    }

    /** KEPT, counted up from last month's on a new month: the list's first figure and the chain's. */
    private VBox keptCell(SectorsView.Figures l, boolean animate) {
        VBox keptCell = kpi("KEPT", m(l.kept()) + "/mo", l.moved(), l.kept() < 0 ? Palette.BAD : Palette.TEXT_HEAD,
                moveColour(l.moveTone()), l.keptInfo(), null, null);
        if (animate && l.compared()) countUp(figureOf(keptCell), l.before(), l.kept(), v -> m(v) + "/mo");
        else stopCounting(figureOf(keptCell));
        return keptCell;
    }

    /** LOSING: the two that lose most, and the rest behind the (i): the list's second figure and the chain's. */
    private VBox losingCell(SectorsView.Figures l, int of) {
        return kpi("LOSING", l.losing().size() + " of " + of, l.losers(),
                l.losing().isEmpty() ? Palette.TEXT_HEAD : Palette.BAD, l.losingInfo(), null, null);
    }

    /** RUNNING AT's (i). */
    static final String RUNNING_INFO = "How much of what its plants could make each business made this month: its "
            + "posts filled, times the power, the water, the road and the health the city hands it, times its own "
            + "vans. The six multiply - two thin ones cut more than either alone. The figure is the range over every "
            + "business with a plant and posts; under it, those of the five after the posts that are under 100% "
            + "somewhere, and their range.\n\n"
            + "A click goes to the Build category that relieves the thinnest of power, the road and health.";

    /** "Industry · food mills": the Build category and the group a sector's own buildings are under, once when they are one. */
    String groupWords(Sector sector) {
        String cat = BuildCard.categoryOf(ui.game, sector), group = BuildCard.groupOf(ui.game, sector);
        if (cat == null) return sector.label();
        if (group == null || group.equalsIgnoreCase(cat)) return cat;
        return cat + " · " + group.toLowerCase();
    }

    /** A line of caption that wraps, in a colour. */
    static Label caption(String text, String tone) {
        return caption(text, tone, "");
    }

    /** ...with more style (KP2b: a table's note, with its room), given where the caption is made and not added to its style after. */
    static Label caption(String text, String tone, String more) {
        // Kept (KP4): a scope of its own, so a label that wraps is handed only to another caption (the page's other labels do not set it back).
        return Kept.scope("caption", () -> {
            Label l = Kept.label(text);
            l.setWrapText(true);
            l.setStyle(Palette.words(Palette.SIZE_CAPTION, tone) + more);
            return l;
        });
    }

    /* ---------------------------------------------------------------------
       THE INVESTORS' WORD, IN A KIND (0.7.30)

       The sector's word for the month (Game.getLastInvestment()) - on every
       card, under every page's strip, and as the Investors page's card -
       with its kind's icon and colour (BuildCard.wordKind()) and the kind in
       a word before it. Investors on site outrank the word, as on a build
       card; "Holding: " goes, the rest is the word as filed. The colours are
       the kinds', not verdicts, except that selling and credit are red and a
       wait on ground, staff, a licence, ore, supply or money is amber.
       --------------------------------------------------------------------- */

    static String kindIcon(BuildCard.WordKind k) {
        switch (k) {
            case BUILDING: return Icons.CRANE;
            case SELLING:  return Icons.ALERT;
            case LAND:     return Icons.LAND;
            case STAFF:    return Icons.STAFF;
            case LICENCE:  return Icons.EDUCATION;
            case ORE:      return Icons.PICK;
            case SUPPLY:   return Icons.INDUSTRY;
            case CREDIT:   return Icons.BANK;
            case MONEY:    return Icons.COIN;
            case ENOUGH:   return Icons.TICK;
            default:       return Icons.SECTOR;
        }
    }

    /** The kind's colour: its edge and its icon. */
    static String kindColour(BuildCard.WordKind k) {
        switch (k) {
            case BUILDING: return Palette.BUILDING;
            case SELLING: case CREDIT: return Palette.BAD;
            case LAND: case STAFF: case LICENCE: case ORE: case SUPPLY: case MONEY: return Palette.WARN;
            default: return Palette.TEXT_SPENT;
        }
    }

    /** ...and its word, before the sector's. */
    static String kindWord(BuildCard.WordKind k) {
        return SectorsView.kindWord(k);
    }

    /** The words after the kind: what is on site of theirs, the build card's "nothing recorded" before a month has run, or the word with "Holding: " gone. */
    String sectorWords(BuildCard.SectorInvestors si) {
        String[] said = ui.buildScreen.investorsWords(si.line());
        if (si.theirs()) return "investors" + said[0];
        if (si.word().isEmpty()) return said[0].replaceFirst("^: ", "");
        return si.word().startsWith("Holding: ") ? si.word().substring("Holding: ".length()) : si.word();
    }

    /** A word's short form for a card: a "Built", "Sold" or "Scrapped" word up to its " - " (the frame's line and the tooltip have the rest). */
    static String shortWord(String words) {
        if (!(words.startsWith("Built ") || words.startsWith("Sold ") || words.startsWith("Scrapped "))) return words;
        int cut = words.indexOf(" - ");
        return cut > 0 ? words.substring(0, cut) : words;
    }

    /** "+2 Industrial Bakery": what a "Built" word built, for the month's flash; null for any other word. */
    static String builtTag(String word) {
        if (word == null || !word.startsWith("Built ")) return null;
        String rest = word.substring("Built ".length());
        int cut = rest.length();
        for (String stop : new String[] { " - ", " (", " on an insured mortgage" }) {
            int at = rest.indexOf(stop);
            if (at > 0 && at < cut) cut = at;
        }
        return "+" + rest.substring(0, cut);
    }

    /** A kind's word in a colour that reads as text: the grey kinds' edge is too faint for words. */
    static String textColour(BuildCard.WordKind k) {
        String c = kindColour(k);
        return c.equals(Palette.TEXT_SPENT) ? Palette.TEXT_LABEL : c;
    }

    /**
     * The investors' line (0.7.30): under every page's strip, 36 high on the
     * raised ground with a 3 px edge in the kind's colour - its icon in a
     * tinted square, the kind in a word and the sector's word whole ("Investors ›"
     * at the right until UX10: the page is reached by its tab). On a new month whose word is "Built", it
     * flashes once in the building pink with what was built. Retail's bank
     * branches, asked separately, are a second line.
     */
    VBox investorsLine(BuildCard.SectorInvestors si, boolean animate, double iconBox) {
        return investorsLine(si, animate, iconBox, "6 12 6 10");
    }

    /** ...with the room round it (the decision card's is more: KP2b, given where the line is made, not replaced in its style after). */
    VBox investorsLine(BuildCard.SectorInvestors si, boolean animate, double iconBox, String room) {
        return investorsLine(si, animate, iconBox, room, null);
    }

    /** ...with a door at the right of its first row (the decision card's Construction ›), or none: null. */
    VBox investorsLine(BuildCard.SectorInvestors si, boolean animate, double iconBox, String room, Node door) {
        BuildCard.WordKind k = si.kind();
        // Kept (KP4): the first row, the built tag and the bank's line are each a scope, so a word that comes and goes shifts no node.
        HBox first = Kept.scope("first", () -> kindRow(k, sectorWords(si), iconBox));
        String tag = builtTag(si.word());
        if (tag != null) first.getChildren().add(2, Kept.scope("built", () -> tag(tag, Palette.BUILDING)));
        if (door != null) first.getChildren().add(door);
        VBox lines = Kept.column(4, first);
        if (si.owner() == ui.game.getSectors().retail()) {
            String bank = ui.game.getLastInvestment("Bank");
            if (bank != null && !bank.isEmpty()) {
                lines.getChildren().add(Kept.scope("bank", () -> {
                    BuildCard.WordKind bk = BuildCard.wordKind(bank);
                    HBox second = kindRow(bk, "its bank branches: "
                            + (bank.startsWith("Holding: ") ? bank.substring("Holding: ".length()) : bank), iconBox * .8);
                    second.getChildren().add(infoButton("The bank's counters are retail's money and not retail's shop "
                            + "decision, so the two are asked separately and filed separately.", false));
                    return second;
                }));
            }
        }
        lines.setId("sectors.investors");
        lines.setMinHeight(iconBox + 14);
        lines.setMaxWidth(Double.MAX_VALUE);
        lines.setAlignment(Pos.CENTER_LEFT);
        lines.setStyle("-fx-padding: " + room + "; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 6;"
                + " -fx-border-color: transparent transparent transparent " + kindColour(k) + ";"
                + " -fx-border-width: 0 0 0 3; -fx-border-radius: 6;");
        Tooltip tip = Kept.tip(lines, si.word().isEmpty() ? sectorWords(si) : si.word(), 300);
        tip.setWrapText(true);
        tip.setMaxWidth(460);
        if (animate && tag != null) flash(lines);
        else noFlash(lines);
        return lines;
    }

    /** One kind's row: its icon square, its word and the words after it, wrapping. */
    static HBox kindRow(BuildCard.WordKind k, String words, double box) {
        javafx.scene.text.TextFlow line = Kept.of(javafx.scene.text.TextFlow.class, javafx.scene.text.TextFlow::new);
        Kept.set(line.getChildren(), List.of(
                BuildScreen.textRun(kindWord(k), Palette.Fonts.sansSemiBold(), Palette.SIZE_BODY, textColour(k)),
                BuildScreen.textRun("   " + words, null, Palette.SIZE_BODY, Palette.TEXT_BODY)));
        line.setMinWidth(0);
        HBox.setHgrow(line, Priority.SOMETIMES);
        HBox row = Kept.row(10, iconSquare(kindIcon(k), kindColour(k), box, Math.round(box * .58)), line);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A region's one flash in the building pink: a "Built" month landing (0.7.30). */
    static void flash(Region r) {
        javafx.scene.effect.DropShadow glow = new javafx.scene.effect.DropShadow(18, javafx.scene.paint.Color.web(Palette.BUILDING));
        glow.setSpread(.25);
        r.setEffect(glow);
        javafx.animation.Timeline fade = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(Duration.ZERO, new javafx.animation.KeyValue(glow.radiusProperty(), 18)),
                new javafx.animation.KeyFrame(Duration.millis(1100),
                        new javafx.animation.KeyValue(glow.radiusProperty(), 0, javafx.animation.Interpolator.EASE_OUT)));
        fade.setOnFinished(e -> r.setEffect(null));
        // Kept (KP4): through Kept.play on a kept region, which stops the fade the region was last given.
        if (Kept.drawing()) Kept.play(r, fade);
        else fade.play();
    }

    /** ...and where none is due: the region's effect is set to nothing and a fade still running on it from the last draw stopped (set on both sides, KP4). */
    static void noFlash(Region r) {
        javafx.animation.Animation running = Kept.animationOf(r);
        if (running != null) running.stop();
        r.setEffect(null);
    }

    /* =====================================================================
       ONE BUSINESS, THREE PAGES

       THE FRAME STAYS PUT (0.7.30, Infrastructure's shape; UX21): "Sectors ›"
       and the business's name with its icon and its family, under it the
       swatch in Build's colour for the group its buildings are under and what
       the business is, its four figures - KEPT, MARGIN, CASH in the days of
       its costs it lasts and OWES with what borrowing would cost it, each a
       door to the page that explains it - and the three pages as chips with
       their icons: The month, The books and Investors. Only the page under
       them scrolls. The investors' status line is Investors' alone. Today's
       five page names stay doors, never drawn: land() sends "Operations" to
       The month and "Income", "Balance sheet" and "Cash & debt" to The books
       at that statement (booksAt); "Investors" from a build card, NEEDS YOU,
       the Land office and the inbox stays itself.
       ===================================================================== */

    void drawSectorScreen() {

        Sector sector = openSector;
        boolean known = false;
        for (String p : SECTOR_PAGES) known |= p.equals(sectorPage);
        // ...a page named by one of today's five (a bench that set sectorPage itself, say) lands where land() says; any other name is the home page.
        if (!known) land(sectorPage);
        SectorBooks books = ui.game.getSectorBooks();
        SectorBooks.SectorMonth now = books.get(sector);
        SectorBooks.SectorMonth then = books.previous(sector);
        // freshMonth() first, since it records the month; and a month that lands while the clock runs too fast to follow
        // (UserInterface.COUNT_UP_TOP) sets its figures at once (KP4).
        boolean animate = freshMonth(sector.key() + "|" + sectorPage) && ui.countsUp();
        BuildCard.SectorInvestors si = BuildCard.sectorInvestors(ui.game, sector);

        // Kept (KP4): the whole page - its frame, its scroller and its page - is a scope keyed by the business, the page and the
        // view, so another business, another page or the Summary/Statement switch shares no node with the last, and opens at
        // its top; a month's redraw of the same page keeps every node and the scroll. Freight's Operations page is keyed by the
        // division it is open on too (KP4, slice C): a division picked is "drawn again from the top", as openFreightDivision() says.
        boolean narrow = ui.narrowNow();
        Kept.scope((narrow ? "panel/" : "") + sector.key() + "/" + sectorPage + "/" + (statementView ? "statement" : "summary")
                + (sector instanceof ham.citybuildersim.sectors.Freight && SECTOR_HOME.equals(sectorPage) ? "/" + freightDivision : ""), () -> {
            // ...the page itself in a scope of its own, so what its sections make (as many boxes as they like, however
            // many are kept yet) shifts none of the frame's nodes below it.
            VBox page = Kept.scope("page", () -> {
                VBox[] drawn = new VBox[1];
                StatementView.in(narrow ? StatementView.PANEL_TABLE : StatementView.TABLE, () -> drawn[0] = pageOf(sector, now, then, si, animate, narrow));
                return drawn[0];
            });

            if (narrow) {
                panel.business(sector, now, then, si, page, animate);
                return;
            }
            // The pages, and at the strip's right end the switch (0.7.74, board SectorFrame).
            // The books' switch reads Picture | Statement (UX22's words), Investors' Summary | Statement (viewFirst()).
            HBox strip = Kept.scope("strip", () -> StatementView.stripWithSwitch(
                    chipStrip(SECTOR_PAGES, PAGE_ICONS, sectorPage, Palette.SIZE_LABEL, this::open), viewFirst(),
                    SECTOR_HOME.equals(sectorPage) ? null : statementView, this::pickView));

            VBox frame = Kept.column(Palette.GAP, Kept.scope("head", () -> sectorHead(sector)),
                    Kept.scope("vitals", () -> sectorVitals(sector, now, then, animate)));
            // The investors' status line is Investors' alone; Investors' summary says its own word at its head: the banner is drawn once (UX10).
            if (INVESTORS.equals(sectorPage) && !saysItself(now)) frame.getChildren().add(Kept.scope("investors", () -> investorsLine(si, animate, 22)));
            frame.getChildren().add(strip);
            frameOver(frame, page, FRAME_CHROME);
        });
    }

    /** Whether the page on show has its investors' word in itself, the decision card at its head: Investors' summary, of a business with a month recorded (its statement draws no card, and a page with nothing recorded draws one line). */
    boolean saysItself(SectorBooks.SectorMonth now) { return INVESTORS.equals(sectorPage) && !statementView && !now.isEmpty(); }

    /** Whether the investors' status line is drawn on this page at all (UX21): on Investors alone, by the page itself or by the frame over it. */
    boolean showsInvestorsLine() { return INVESTORS.equals(sectorPage); }

    /** The open business's page, on the column it is drawn in. */
    private VBox pageOf(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, BuildCard.SectorInvestors si, boolean animate,
                        boolean narrow) {
        VBox p = narrow ? Kept.column(PanelPieces.GAP) : widePage();
        if (now.isEmpty()) {
            p.getChildren().add(Kept.scope("empty", () ->
                    alertLine(Icons.ALERT, Palette.WARN, "Nothing recorded yet", NOTHING_YET_SECTOR, null)));
        } else {
            // Summary or Statement (0.7.74, D1): The month has no statement.
            switch (sectorPage) {
                case "The books" -> booksPage(p, sector, now, then, animate);
                case "Investors" -> {
                    if (statementView) investorStatementView(p, sector, now, then, si);
                    else investorPage(p, sector, now, si, animate);
                }
                default -> monthPage(p, sector, animate);
            }
        }
        return p;
    }

    /* =====================================================================
       THE BOOKS (UX21, S5b): TWO VIEWS, THE SWITCH AT ITS TOP

       The Picture (mockups 16 and 8): the month's money as a Sankey, each
       band a door to the Statement view at its row; under it what it owns
       against whose it is, and the month's cash as a bridge, each card's
       head a link to its statement. The Statement (mockup 7): the four
       statements on one page in their order - profit or loss, financial
       position, cash flows, changes in equity - a chip to each, then the
       notes (its ratios, its debt and what it borrows on). Cash flows and
       changes in equity open folded to their bottom lines and open in
       place. In the panel the cards are one under another; wide they are in
       a flow, two to a row where the page holds two (a statement's card is
       StatementView.TABLE wide, so at the page's 1480 they stand one to a
       row). Every figure is the model's: SectorStatements and SectorBooks.
       ===================================================================== */

    /** The Statement view's chips, in the page's order, and the part of the page each lands the scroll on: the old page names for the first three (what a door lands at), then the equity statement and the notes. */
    static final String[] STATEMENT_CHIPS = {"Profit or loss", "Financial position", "Cash flows", "Changes in equity", "Notes"};

    /** The two parts of the Statement view that are no old page's: the equity statement and the notes. */
    static final String CHANGES = "Changes in equity", NOTES = "Notes";

    /** What each chip lands on, by STATEMENT_CHIPS' order. */
    static final String[] CHIP_TARGETS = {STATEMENTS[0], STATEMENTS[1], STATEMENTS[2], CHANGES, NOTES};

    /** The money card's (i). */
    static final String MONEY_INFO = "The month's money, left to right: what it sold, by good, abroad and in the town; its revenue; "
            + "the statement's costs and its profit; and who got each dollar. A band is as wide as its figure; hatched, it came from "
            + "or went abroad. A click on a band opens its line in the Statement view.";

    /** The sheet card's (i). */
    static final String OWNS_INFO = "One scale for both bars: what it owns above, its lenders' claim and its owners' below. The two "
            + "are equal - equity is whatever is left when the lenders are paid off - unless it owes more than it owns.";

    /** The cash card's (i). */
    static final String BRIDGE_INFO = "The cash it started the month with and ended it with, at the ends; between them the statement "
            + "of cash flows' three sections - what its trading brought in, what it invested, what its lenders and owners put in or "
            + "took out - each a step, in blue or sand; hover one for its biggest items. The Statement view has every line.";

    /** Where The books' scroll lands on its next draw (a door, a link or a band of the Sankey asked for it): a part of the page by its old name or CHANGES or NOTES, or null. Kept while the game runs, never saved. */
    private String booksScroll = null;

    /** The parts of The books on show, by what a door lands at: refilled at each draw, so the scroll finds the node now drawn. */
    final java.util.Map<String, Node> booksNodes = new java.util.HashMap<>();

    /** What the scroll last landed on (the bench reads it), or null. */
    String booksLanded = null;

    /** Where the books' Sankey is looked at from: the view's, never the model's - kept while the game runs, the clock's redraw never moves it. */
    final SankeyPane.Camera booksCamera = new SankeyPane.Camera();

    /** THE BOOKS: the Picture or the Statement, as `statementView` says, under a scope of its own. */
    void booksPage(VBox p, Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate) {
        booksNodes.clear();
        p.getChildren().add(statementView ? Kept.scope("books:statement", () -> statementPage(sector, now, then))
                : Kept.scope("books:picture", () -> picturePage(sector, now, then, animate)));
    }

    private <N extends Node> N booksNode(String target, N n) {
        booksNodes.put(target, n);
        return n;
    }

    /** The Picture: the money as a Sankey, what it owns against whose it is, and where its cash went. */
    private VBox picturePage(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate) {
        VBox page = Kept.column(StatementView.narrow() ? PanelPieces.GAP : Palette.GAP_LOOSE);
        page.setFillWidth(true);
        page.setId("sector.books.picture");
        page.getChildren().add(booksNode(STATEMENTS[0], Kept.scope("money", () -> moneyCard(sector, now, then))));
        page.getChildren().add(booksNode(STATEMENTS[1], Kept.scope("owns", () -> ownsCard(sector, now, then))));
        page.getChildren().add(booksNode(STATEMENTS[2], Kept.scope("cash", () -> cashBridgeCard(sector, now, then, animate))));
        return page;
    }

    /** A card's head link: its words and a mark, opening what it names. */
    private static Label bookLink(String words, Runnable go) {
        Label l = Kept.scope("link", () -> {
            Label x = Kept.label(words + " ›");
            x.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-cursor: hand;");
            x.setMinWidth(Region.USE_PREF_SIZE);
            return x;
        });
        Kept.give(l.onMouseClickedProperty(), e -> go.run());
        return l;
    }

    /** THE MONTH'S MONEY: SectorStatements.sankey on the one drawer at the page's width, and under it what the statement's profit leaves outside the picture. */
    private VBox moneyCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        SectorBooks books = ui.game.getSectorBooks();
        SectorStatements.Table inc = incomeTable(sector, now, then);
        Sankey s = SectorStatements.sankey(sector.statementFormat(), now, then, books.debt(sector.key()), SectorFlow.of(ui.game, sector), ui.game.getDenomination().getUnit());
        double profit = SectorStatements.of(inc.now(SectorStatements.PROFIT), now.revenue());
        String kept = CityCalendar.format(now.month()) + (Double.isFinite(profit) && now.revenue() > 0
                ? String.format(" · it %s %.1f¢ of each dollar it took", profit >= 0 ? "kept" : "lost", Math.abs(profit) * 100) : "");
        VBox c = card(head("WHERE THE MONEY WENT", MONEY_INFO, bookLink(STATEMENT_CHIPS[0], () -> showBooksAt(STATEMENTS[0]))),
                caption(kept, Palette.TEXT_MUTED));
        c.setId("sector.books.money");
        if (s.empty()) {
            c.getChildren().add(Kept.scope("nothing", () -> caption("Nothing came in or went out this month.", Palette.TEXT_MUTED)));
        } else {
            c.getChildren().add(Kept.scope("sankey", () -> SankeyPane.of(s, StatementView.narrow() ? SankeyPane.PANEL : SankeyPane.WIDE,
                    FLOW_TALL, this::openBookDoor, booksCamera.on(sector.key()))));
        }
        double foot = SectorStatements.sankeyFoot(inc);
        if (Math.abs(foot) >= Money.foldAt(SectorStatements.NOTICE)) {
            c.getChildren().add(Kept.scope("foot", () -> caption("Outside its trading result and not drawn: " + (foot > 0 ? "+" : "−")
                    + m(Math.abs(foot)) + " (the statement's \"Outside the trading result\").", Palette.TEXT_MUTED)));
        }
        return c;
    }

    /** WHAT IT OWNS, AND WHOSE IT IS: the sheet as two bars on one scale, and three figures - return on equity, debt to equity and what it could borrow at. */
    private VBox ownsCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        String[] ownsColours = { Palette.BUSINESS_LIGHT, Palette.BUSINESS, Palette.BUSINESS_DARK,
                Palette.RAMP_REST, Palette.ORE, Palette.TEXT_SPENT, Palette.MONEY_LIGHT, Palette.MONEY_DARK };
        String[] ownsNames = { "cash", "stock", "land", "buildings", "held abroad", "other businesses' bonds",
                "owed by the shops", "borrowing costs to expense" };
        // Every part of totalAssets() (UX10: the last was left out, and the bar was shorter than its total).
        double[] owns = { Math.max(0, now.cash()), now.inventory(), now.land(), now.buildings(),
                now.foreignAssets(), now.bondAssets(), now.tradeReceivables(), now.borrowingCostsToExpense() };
        double equity = now.equity();
        double scale = Math.max(Math.max(0, now.totalAssets()), now.totalLiabilities() + Math.max(0, equity));
        List<Segment> ownParts = new ArrayList<>();
        List<HBox> ownKey = new ArrayList<>();
        for (int i = 0; i < owns.length; i++) {
            if (!(owns[i] > 0)) continue;
            ownParts.add(new Segment(owns[i], ownsColours[i], false, null, null, ownsNames[i] + "  " + m(owns[i]), null));
            final int at = i;
            ownKey.add(Kept.scope("own:" + ownsNames[i], () -> keyPart(ownsColours[at], ownsNames[at], m(owns[at]))));
        }
        List<Segment> owedParts = new ArrayList<>();
        List<HBox> owedKey = new ArrayList<>();
        if (now.bondsPayable() > 0) {
            owedParts.add(new Segment(now.bondsPayable(), Palette.MONEY, false, null, null, "loans and bonds  " + m(now.bondsPayable()), null));
            owedKey.add(Kept.scope("owed:loans", () -> keyPart(Palette.MONEY, "loans and bonds", m(now.bondsPayable()))));
        }
        if (now.tradePayables() > 0) {
            owedParts.add(new Segment(now.tradePayables(), Palette.MONEY_LIGHT, false, null, null, "owed to its suppliers  " + m(now.tradePayables()), null));
            owedKey.add(Kept.scope("owed:suppliers", () -> keyPart(Palette.MONEY_LIGHT, "owed to its suppliers", m(now.tradePayables()))));
        }
        if (equity > 0) {
            owedParts.add(new Segment(equity, Palette.BUSINESS, false, null, null, "owners' equity  " + m(equity), null));
        }
        owedKey.add(Kept.scope("owed:equity", () -> keyPart(equity < 0 ? Palette.BAD : Palette.BUSINESS, "owners' equity", m(equity))));
        VBox c = card(head("WHAT IT OWNS, AND WHOSE IT IS", OWNS_INFO, bookLink(STATEMENT_CHIPS[1], () -> showBooksAt(STATEMENTS[1]))),
                caption(asAt(now), Palette.TEXT_MUTED),
                sheetRow("OWNS", ownParts, scale, m(now.totalAssets()), ownKey),
                sheetRow("OWES + EQUITY", owedParts, scale, m(now.totalLiabilities() + equity), owedKey));
        c.setId("sector.books.owns");
        if (equity < 0) {
            c.getChildren().add(Kept.scope("insolvent", () -> alertLine(Icons.ALERT, Palette.BAD, "It is worth less than it owes", String.format(
                    "Everything this business owns comes to %s and it owes %s. It is insolvent on paper and still "
                    + "trading, which the model allows: the credit side stops lending long before the accountants "
                    + "would stop the trading.", m(now.totalAssets()), m(now.totalLiabilities())), null)));
        }
        BusinessDebtManager credit = ui.game.getEconomyManager().getBusinessDebtManager();
        boolean blocked = credit.isBorrowingBlocked(sector.key());
        double roe = SectorStatements.returnOnEquity(now, then), debtToEquity = SectorStatements.debtToEquity(now);
        c.getChildren().add(Kept.scope("figures", () -> {
            javafx.scene.layout.FlowPane strip = Kept.flow(28, 8);
            VBox borrow = miniFigure("COULD BORROW AT", blocked ? "not now" : String.format("%.2f%%", unsigned0(credit.getRate(sector.key()) * 100, 2)),
                    blocked ? credit.getBlockedMonths(sector.key()) + " months left" : "a year, at its own rate",
                    blocked ? Palette.BAD : Palette.TEXT_HEAD, "What new borrowing would cost it a year (its own rate: the prime, its risk, its record). "
                    + "Its credit lines are in the Statement view's notes.");
            borrow.setStyle("-fx-cursor: hand;");
            Kept.give(borrow.onMouseClickedProperty(), e -> showBooksAt(NOTES));
            strip.getChildren().addAll(
                    miniFigure("RETURN ON EQUITY", Double.isFinite(roe) ? pctWords(roe) : "—", "a year",
                            Double.isFinite(roe) && roe < 0 ? Palette.BAD : Palette.TEXT_HEAD,
                            "Twelve months at this month's profit, over its owners' equity averaged across the two months."),
                    miniFigure("DEBT TO EQUITY", Double.isFinite(debtToEquity) ? String.format("%.2f", debtToEquity) : "—", "loans and bonds over equity",
                            equity <= 0 ? Palette.BAD : Palette.TEXT_HEAD, "Its loans and bonds over its owners' equity."),
                    borrow);
            return strip;
        }));
        return c;
    }

    /** CASH: WHERE IT WENT: the month's cash as a bridge in the cash flows' three sections, and free cash flow, what its owners took of it, and its cash in days. */
    private VBox cashBridgeCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate) {
        SectorStatements.Table cash = SectorStatements.cashFlow(now, then, ui.game.getDenomination().getUnit());
        List<Step> steps = cashSteps(cash);
        Node bridge = Kept.scope(steps.isEmpty() ? "nothing" : "steps", () -> {
            if (steps.isEmpty()) return caption("Nothing moved its cash this month.", Palette.TEXT_MUTED);
            Waterfall fall = waterfall(steps, SectorScreen::m, 0, 170);
            // ...and a draw that does not animate (the clock past UserInterface.COUNT_UP_TOP, or a redraw in the same month) stops the
            // growth still running from the last draw and stands the bars at this month's figures: the law the income waterfall kept.
            if (animate) fall.animate(500);
            else fall.stand();
            HBox.setHgrow(fall, Priority.ALWAYS);
            HBox row = Kept.row(16, endFigure("AT THE START", m(now.openingCash()), Palette.TEXT_HEAD), fall,
                    endFigure("AT THE END", m(now.cash()), now.cash() < 0 ? Palette.BAD : Palette.TEXT_HEAD));
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
        double free = cash.now(SectorStatements.FREE_CASH);
        double owners = SectorStatements.paidToOwners(now), share = SectorStatements.ownersShareOfFree(now);
        double days = SectorStatements.daysOfCash(now);
        VBox c = card(head("CASH: WHERE IT WENT", BRIDGE_INFO, bookLink(STATEMENT_CHIPS[2], () -> showBooksAt(STATEMENTS[2]))),
                caption(CityCalendar.format(now.month()), Palette.TEXT_MUTED), bridge,
                Kept.scope("figures", () -> {
                    javafx.scene.layout.FlowPane strip = Kept.flow(28, 8);
                    strip.getChildren().addAll(
                            miniFigure("FREE CASH FLOW", m(free), "from trading, less its premises", free < 0 ? Palette.BAD : Palette.TEXT_HEAD,
                                    "What its trading brought in, less what it spent on its own premises and scrapped plant: the cash "
                                    + "it could pay its owners or its lenders without borrowing."),
                            miniFigure("PAID TO ITS OWNERS", m(owners), Double.isFinite(share)
                                    ? String.format("%.0f%% of its free cash flow", share * 100) : "dividends and buybacks",
                                    Palette.TEXT_HEAD, null),
                            miniFigure("CASH ON HAND", Double.isFinite(days) ? String.format("%,.0f days", days) : "—",
                                    "of what trading costs it", now.cash() < 0 ? Palette.BAD : Palette.TEXT_HEAD,
                                    "Its cash over a day of the month's costs - what it bought, its wages, power, water, repairs, "
                                    + "the ground, its interest and its taxes."));
                    return strip;
                }));
        c.setId("sector.books.cash");
        return c;
    }

    /** A door of the Sankey (SectorStatements.DOOR_INCOME or DOOR_CASH and a row's id): the Statement view at that statement, the row's line open where it folds. */
    void openBookDoor(String door) {
        Sector sector = openSector;
        if (door == null || sector == null) return;
        boolean cash = door.startsWith(SectorStatements.DOOR_CASH);
        if (!cash && !door.startsWith(SectorStatements.DOOR_INCOME)) return;
        String id = door.substring((cash ? SectorStatements.DOOR_CASH : SectorStatements.DOOR_INCOME).length());
        SectorBooks books = ui.game.getSectorBooks();
        SectorBooks.SectorMonth now = books.get(sector), then = books.previous(sector);
        if (cash) {
            detailsOpen.add(foldKey(sector, CASH));
        } else {
            SectorStatements.Row r = incomeTable(sector, now, then).row(id);
            if (r != null && r.note() > 0) linesOpen(sector).add(StatementView.noteKey(INCOME, r.note()));
        }
        showBooksAt(cash ? STATEMENTS[2] : STATEMENTS[0]);
    }

    /** The Statement view on, its scroll to land on a part of it (a name of CHIP_TARGETS), at the page's top first. */
    void showBooksAt(String target) {
        statementView = true;
        booksScroll = target;
        ui.innerScrollAt.remove("showSectorMenu:body");
        showSectorMenu();
    }

    /** After a draw: the scroll lands on the part a door or a link asked for, once the page is laid out; a part not on show leaves it at the top. */
    private void landBooksScroll() {
        if (booksScroll == null) return;
        String target = booksScroll;
        booksScroll = null;
        javafx.application.Platform.runLater(() -> {
            Node n = booksNodes.get(target);
            if (n == null || body == null) return;
            body.applyCss();
            body.layout();
            booksLanded = target;
            scrollTo(n);
        });
    }

    /** Scroll the page to a node on it (InfrastructureScreen's). */
    void scrollTo(Node target) {
        Pieces.scrollTo(body, target, 12);
    }

    /** A chip of the Statement view picked: the scroll goes to its statement, with no redraw. */
    private void chipPicked(String chip) {
        for (int i = 0; i < STATEMENT_CHIPS.length; i++) if (STATEMENT_CHIPS[i].equals(chip)) {
            booksLanded = CHIP_TARGETS[i];
            scrollTo(booksNodes.get(CHIP_TARGETS[i]));
        }
    }

    /** The Statement view: a chip to each statement, the four in their order, then the notes. */
    private VBox statementPage(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        boolean narrow = StatementView.narrow();
        VBox page = Kept.column(narrow ? PanelPieces.GAP : Palette.GAP_LOOSE);
        page.setFillWidth(true);
        page.setId("sector.books.statement");
        page.getChildren().add(Kept.scope("chips", () -> {
            javafx.scene.layout.FlowPane chips = chipStrip(STATEMENT_CHIPS, "", Palette.SIZE_LABEL, this::chipPicked);
            chips.setId("sector.books.chips");
            return chips;
        }));
        Node profit = booksNode(STATEMENTS[0], Kept.scope("profit", () -> profitCard(sector, now, then)));
        Node position = booksNode(STATEMENTS[1], Kept.scope("position", () -> positionCard(sector, now, then)));
        Node cash = booksNode(STATEMENTS[2], Kept.scope("cash flows", () -> cashFlowsCard(sector, now, then)));
        SectorStatements.Table eq = SectorStatements.equity(now, then, ui.game.getDenomination().getUnit());
        Node equity = booksNode(CHANGES, eq == null
                ? Kept.scope("equity waits", () -> caption("How its equity moved needs last month's sheet: a month on, it is here.", Palette.TEXT_MUTED))
                : Kept.scope("equity", () -> equityCard(sector, now, eq)));
        if (narrow) {
            page.getChildren().addAll(profit, position, cash, equity);
        } else {
            page.getChildren().add(Kept.scope("four", () -> {
                javafx.scene.layout.FlowPane four = Kept.flow(24, 16);
                four.setAlignment(Pos.TOP_LEFT);
                four.setRowValignment(javafx.geometry.VPos.TOP);
                four.getChildren().addAll(profit, position, cash, equity);
                return four;
            }));
        }
        page.getChildren().add(booksNode(NOTES, Kept.scope("notes", () -> notesPart(sector, now, then))));
        return page;
    }

    /** The statement of profit or loss, with its notes opening in place. */
    private VBox profitCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        SectorStatements.Table t = incomeTable(sector, now, then);
        java.util.Set<String> open = linesOpen(sector);
        Formats.Unit unit = SectorStatements.unit(t);
        java.util.function.IntFunction<Node> notes = incomeNotes(sector, t, unit);
        StatementView.Columns c = columns("of revenue");
        VBox table = StatementView.table(t, INCOME, "this month", "last month", c, now.revenue(), then.revenue(), open,
                notes, id -> incomeInfo(id, now), ui::redraw);
        VBox card = StatementView.card(StatementView.titleBlock(sector.label(), t.title() + " · "
                        + sector.statementFormat().word.toLowerCase(), period(now), unit),
                toolbar(t, INCOME, c, open, notes), table);
        card.setId("sector.books.profit");
        return card;
    }

    /** The statement of financial position: the classified sheet, its balance ticked from the model's own check. */
    private VBox positionCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        SectorStatements.Table t = sheetTable(sector, now, then);
        java.util.Set<String> open = linesOpen(sector);
        Formats.Unit unit = SectorStatements.unit(t);
        java.util.function.IntFunction<Node> notes = sheetNotes(sector, t, unit, now);
        StatementView.Columns c = columns("of assets");
        VBox table = StatementView.table(t, SHEET, "this month", "last month", c, now.totalAssets(), then.totalAssets(),
                open, notes, id -> sheetInfo(id, now), ui::redraw);
        VBox card = StatementView.card(StatementView.titleBlock(sector.label(), t.title(), asAt(now), unit),
                toolbar(t, SHEET, c, open, notes), table);
        card.setId("sector.books.position");
        return card;
    }

    /** What each note of the sheet opens on, by its number (null for a number it has none). */
    private java.util.function.IntFunction<Node> sheetNotes(Sector sector, SectorStatements.Table t, Formats.Unit unit, SectorBooks.SectorMonth now) {
        return n -> switch (n) {
            case SectorStatements.STOCK_NOTE -> StatementView.noteSentence(STOCK_WORDS);
            case SectorStatements.BUILDINGS_NOTE -> StatementView.noteSentence(String.format("Its %,d buildings standing, "
                    + "at what they cost to put up: cash, and materials at the price of the day - so a move in the "
                    + "materials price moves the whole estate, which the equity statement counts as a revaluation. "
                    + "Nothing here depreciates.", sector.buildingsStanding()));
            case SectorStatements.ABROAD_NOTE -> StatementView.noteSentence(ABROAD_WORDS);
            case SectorStatements.LAND_NOTE -> StatementView.noteRows(landNoteRows(t.note(n)), unit, LAND_WORDS);
            case SectorStatements.CAPITAL_NOTE -> StatementView.noteRows(
                    SectorStatements.capitalNote(ui.game.getEquity(), sector.key()), unit,
                    now.paidInDerived() ? DERIVED_INFO : CAPITAL_INFO + " As it stands now.");
            default -> null;
        };
    }

    /** The key of a statement's fold in `detailsOpen`: kept while the game runs, never saved. */
    private static String foldKey(Sector sector, String statement) { return sector.key() + ":" + statement + ":fold"; }

    /** A statement's fold: a line that says what it opens, "▸" while it is folded, "▾" while open. */
    private Label foldToggle(String key, boolean opened) {
        Label l = Kept.scope("fold", () -> {
            Label x = Kept.label(opened ? "▾ Its bottom lines only" : "▸ Every line");
            x.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-cursor: hand;");
            x.setMinWidth(Region.USE_PREF_SIZE);
            return x;
        });
        Kept.give(l.onMouseClickedProperty(), e -> {
            if (!detailsOpen.remove(key)) detailsOpen.add(key);
            ui.redraw();
        });
        return l;
    }

    /** A statement folded to its bottom lines: its subtotals and totals, a residual that shows (NOT ACCOUNTED FOR), and the lines named. */
    private static SectorStatements.Table bottomLines(SectorStatements.Table t, String... also) {
        List<String> keep = List.of(also);
        List<SectorStatements.Row> rows = new ArrayList<>();
        for (SectorStatements.Row r : t.rows()) {
            if (r.kind() == SectorStatements.Kind.SUBTOTAL || r.kind() == SectorStatements.Kind.TOTAL || r.showFrom() > 0
                    || keep.contains(r.id())) rows.add(r);
        }
        return new SectorStatements.Table(t.title(), rows, t.thenKnown(), t.notes());
    }

    /** The statement of cash flows: folded to its bottom lines, open in place. */
    private VBox cashFlowsCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        SectorStatements.Table full = SectorStatements.cashFlow(now, then, ui.game.getDenomination().getUnit());
        java.util.Set<String> open = linesOpen(sector);
        String fold = foldKey(sector, CASH);
        boolean opened = detailsOpen.contains(fold);
        SectorStatements.Table t = opened ? full : bottomLines(full, SectorStatements.CASH_START);
        StatementView.Columns c = columns(null);
        VBox table = StatementView.table(t, CASH, "this month", "last month", c, 0, 0, open, null, id -> cashInfo(id, now), ui::redraw);
        VBox card = StatementView.card(StatementView.titleBlock(sector.label(), full.title(), period(now), SectorStatements.unit(t)),
                toolbar(t, CASH, c, open, null), table);
        card.getChildren().add(1, foldToggle(fold, opened));
        card.setId("sector.books.cashflows");
        return card;
    }

    /** The statement of changes in equity: folded to where it began and where it ended, open in place. */
    private VBox equityCard(Sector sector, SectorBooks.SectorMonth now, SectorStatements.Table eq) {
        java.util.Set<String> open = linesOpen(sector);
        String fold = foldKey(sector, EQUITY);
        boolean opened = detailsOpen.contains(fold);
        SectorStatements.Table t = opened ? eq : bottomLines(eq, SectorStatements.EQ_START);
        VBox moved = StatementView.columnsTable(t, EQUITY, EQUITY_HEADS, open,
                n -> n == SectorStatements.OUTSIDE_NOTE ? StatementView.noteSentence(OUTSIDE_INFO) : null,
                id -> equityInfo(id, now), ui::redraw);
        VBox card = StatementView.card(StatementView.titleBlock(sector.label(), eq.title()
                + (now.paidInDerived() ? " · share capital derived" : ""), period(now), SectorStatements.unit(t)), null, moved);
        card.getChildren().add(1, foldToggle(fold, opened));
        card.setId("sector.books.equity");
        return card;
    }

    /** THE NOTES: its ratios, its debt by kind and by when it falls due, and what it borrows on - what the old pages held under their statements. */
    private VBox notesPart(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        BusinessDebtManager credit = ui.game.getEconomyManager().getBusinessDebtManager();
        String key = sector.key();
        SectorStatements.Table inc = incomeTable(sector, now, then), cash = SectorStatements.cashFlow(now, then, ui.game.getDenomination().getUnit()), sheet = sheetTable(sector, now, then);
        VBox part = Kept.column(StatementView.narrow() ? PanelPieces.GAP : Palette.GAP_LOOSE);
        part.setFillWidth(true);
        part.setId("sector.books.notes");
        part.getChildren().add(Kept.scope("notes head", () -> sectionHead("NOTES", null, hint("its ratios, its debt, what it borrows on"))));
        part.getChildren().add(Kept.scope("ratios", () -> StatementView.beside(incomeRatios(sector, inc, now), balanceRatios(sector, sheet, now, then))));
        part.getChildren().add(Kept.scope("schedule", () -> scheduleCard(sector)));
        part.getChildren().add(Kept.scope("debt", () -> debtCard(sector)));
        if (credit.isBorrowingBlocked(key)) {
            part.getChildren().add(Kept.scope("blocked", () -> alertLine(Icons.BANK, Palette.BAD,
                    "It cannot borrow for another " + credit.getBlockedMonths(key) + " months", String.format(
                    "This sector went under - it had nothing left, and its loans were written off whole - and no "
                    + "lender will write it a loan for another %d months. It can still build whatever its own cash "
                    + "covers, and nothing else — which is why a sector that goes under tends to stay small long "
                    + "after the month that broke it.", credit.getBlockedMonths(key)), null)));
        }
        part.getChildren().add(Kept.scope("carry", () -> {
            VBox pictures = Kept.scope("pictures", () -> creditPictures(sector, now));
            pictures.getChildren().addAll(Kept.scope("due", () -> whenDue(sector)));
            return StatementView.beside(carryCard(sector, inc, cash, now), pictures);
        }));
        part.getChildren().add(Kept.scope("borrows head", () -> sectionHead("WHAT IT BORROWS ON", null, hint("every line of its credit"))));
        part.getChildren().add(Kept.scope("credit lines", () -> factGrid(creditLines(sector, now), 2, SectorScreen::toneColour)));
        return part;
    }

    /** The Build words the business's family is told in: its category ("Industry"), or null with no buildings of its own (BuildCard.categoryOf). */
    String familyOf(Sector sector) {
        String cat = BuildCard.categoryOf(ui.game, sector);
        return cat == null || cat.equalsIgnoreCase(sector.label()) ? null : cat;
    }

    /** The name the swatch line gives the business's group "as on Build": its group ("Food"), else its category, else nothing. */
    String groupOn(Sector sector) {
        String group = BuildCard.groupOf(ui.game, sector);
        return group != null ? group : BuildCard.categoryOf(ui.game, sector);
    }

    /** The business's icon, name and family on one line, after "Sectors ›" and its separator when `crumb` (the wide frame's; the panel has its own way back). */
    private HBox titleOf(Sector sector, boolean crumb) {
        HBox titled = Kept.row(10);
        if (crumb) {
            Region swatch = Kept.region();
            swatch.setMinSize(10, 10);
            Pieces.prefSize(swatch, 10, 10);
            swatch.setMaxSize(10, 10);
            swatch.setStyle("-fx-background-color: " + Palette.BUSINESS + "; -fx-background-radius: 3;");
            Label back = Kept.label("Sectors", swatch);
            back.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_MUTED) + " -fx-padding: 8 0 2 0; -fx-cursor: hand;");
            back.setMinWidth(Region.USE_PREF_SIZE);
            back.setGraphicTextGap(10);
            Kept.give(back.onMouseClickedProperty(), e -> backToList());
            Kept.tip(back, "All the sectors", 1000);
            Label sep = Kept.label("›");
            sep.setStyle(Palette.words(Palette.SIZE_TITLE, Palette.TEXT_MUTED) + " -fx-padding: 8 0 2 0;");
            titled.getChildren().addAll(back, sep);
        }
        Label name = Kept.label(sector.label());
        name.setStyle(Palette.strong(crumb ? Palette.SIZE_TITLE : Palette.SIZE_HEADING, Palette.TEXT_HEAD) + (crumb ? " -fx-padding: 8 0 2 0;" : ""));
        name.setMinWidth(Region.USE_PREF_SIZE);
        name.setId("sector.name");
        javafx.scene.Node square = iconSquare(Icons.ofSector(sector), Palette.BUSINESS, crumb ? 30 : 28, crumb ? 16 : 15);
        if (crumb) hMargin(square, new javafx.geometry.Insets(6, 0, 0, 0));
        titled.getChildren().addAll(square, name);
        // The family, the Build category's words, after the name in a softer voice; a business whose category is its own name says none.
        String family = familyOf(sector);
        if (family != null) titled.getChildren().add(Kept.scope("family", () -> {
            Label f = Kept.label("· " + family);
            f.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED) + (crumb ? " -fx-padding: 10 0 2 0;" : ""));
            f.setMinWidth(Region.USE_PREF_SIZE);
            f.setId("sector.family");
            return f;
        }));
        titled.setAlignment(Pos.CENTER_LEFT);
        return titled;
    }

    /**
     * Who it is, under the name (UX19 mockup 4): a swatch in Build's colour and the group its buildings are under, "Food, as on Build", and
     * what the business is, the blurb today's (i) held. Beside the map (`narrow`) the blurb stays behind an (i), the panel being short of height.
     */
    private HBox whoLine(Sector sector, boolean narrow) {
        Region swatch = Kept.region();
        swatch.setMinSize(10, 10);
        Pieces.prefSize(swatch, 10, 10);
        swatch.setMaxSize(10, 10);
        swatch.setStyle("-fx-background-color: " + BuildScreen.INVESTOR_DOT + "; -fx-background-radius: 2;");
        String group = groupOn(sector);
        String blurb = sector.blurb() == null || sector.blurb().isBlank() ? sector.label() : sector.blurb();
        String build = group == null ? "Its buildings are not on Build" : group + ", as on Build";
        Label who = Kept.label(narrow ? build : build + " · " + blurb, swatch);
        who.setGraphicTextGap(6);
        who.setWrapText(true);
        who.setMinWidth(0);
        who.setMaxWidth(Double.MAX_VALUE);
        who.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
        who.setId("sector.who");
        HBox line = Kept.row(Palette.GAP_TIGHT, who);
        HBox.setHgrow(who, Priority.ALWAYS);
        if (narrow) line.getChildren().add(Kept.scope("blurb", () -> infoButton(blurb + "\n\nIts buildings are on Build, under " + groupWords(sector) + ".", false)));
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    /** The head: "Sectors ›" - the way back - the business's icon, name and family, a door to its buildings on Build, and under them who it is (UX21). */
    VBox sectorHead(Sector sector) {
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = Kept.row(Palette.GAP_LOOSE, titleOf(sector, true), gap);
        String cat = BuildCard.categoryOf(ui.game, sector);
        if (cat != null) top.getChildren().add(Kept.scope("build door", () ->
                doorPill("Build · " + cat, Icons.BUILD, Palette.BUILDING, () -> ui.buildScreen.openCategory(cat))));
        top.setAlignment(Pos.CENTER_LEFT);
        top.setMaxWidth(Double.MAX_VALUE);
        VBox head = Kept.column(2, top, Kept.scope("who", () -> whoLine(sector, false)));
        head.setStyle("-fx-padding: 0 0 4 0;");
        return head;
    }

    /** The head beside the map (UX21): the same who it is, without the way back the panel's own title carries. */
    VBox panelHead(Sector sector) {
        VBox head = Kept.column(4, titleOf(sector, false), Kept.scope("who", () -> whoLine(sector, true)));
        return head;
    }

    /** CASH's note: the days of its costs the cash lasts (SectorStatements.daysOfCash), or the overdraft; "in its own account" where it spends nothing to measure by. */
    static String cashNote(SectorBooks.SectorMonth now) {
        if (now.cash() < 0) return "overdrawn — it is borrowing";
        double days = SectorStatements.daysOfCash(now);
        return Double.isFinite(days) ? String.format("%,.0f days of its costs", days) : "in its own account";
    }

    /** OWES' figure: what it owes in loans and bonds, or "nothing". */
    static String owesFigure(SectorBooks.SectorMonth now) { return now.bondsPayable() > 0 ? m(now.bondsPayable()) : "nothing"; }

    /** OWES' note: the ban, or what new borrowing would cost it a year (BusinessDebtManager.getRate), said as the Cash & debt page says the rate. */
    static String owesWords(boolean blocked, int blockedMonths, double rate) {
        if (blocked) return "cannot borrow — " + blockedMonths + " months left";
        return String.format("it may borrow at %.2f%%", unsigned0(rate * 100, 2));
    }

    /** KEPT's note: "after tax" until there is a last month, then what it moved on it. */
    static String keptNote(SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        double move = now.netIncome() - then.netIncome();
        return then.isEmpty() ? "after tax"
                : Math.abs(move) < Money.foldAt(.0005) ? "no change on last month"
                : String.format("%s%s on last month", move >= 0 ? "+" : "−", m(Math.abs(move)));
    }

    /** MARGIN's note. */
    static final String MARGIN_NOTE = "of what it takes";

    /**
     * The four figures (UX21): KEPT with its move, MARGIN, CASH in the days of its costs it lasts, OWES with what borrowing would cost it. Each is
     * a door to the page that explains it. RUNNING AT is The month's plant now.
     */
    HBox sectorVitals(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate) {

        double move = now.netIncome() - then.netIncome();
        BusinessDebtManager credit = ui.game.getEconomyManager().getBusinessDebtManager();
        boolean blocked = credit.isBorrowingBlocked(sector.key());

        VBox kept = kpi("KEPT", m(now.netIncome()), keptNote(now, then),
                now.netIncome() < 0 ? Palette.BAD : Palette.TEXT_HEAD,
                then.isEmpty() || Math.abs(move) < Money.foldAt(.0005) ? Palette.TEXT_MUTED : move > 0 ? Palette.GOOD : Palette.BAD, null,
                "Income: what it kept, and where the rest went", () -> open("Income"));
        if (animate && !then.isEmpty()) countUp(figureOf(kept), then.netIncome(), now.netIncome(), SectorScreen::m);
        else stopCounting(figureOf(kept));

        VBox margin = kpi("MARGIN", marginWords(now.margin()), MARGIN_NOTE,
                now.margin() < 0 ? Palette.BAD : now.margin() < .05 ? Palette.WARN : Palette.GOOD, null,
                "Income: the statement and its ratios", () -> open("Income"));
        VBox cash = kpi("CASH", m(now.cash()), cashNote(now),
                now.cash() < 0 ? Palette.BAD : Palette.TEXT_HEAD, null,
                "Cash & debt: where the cash went", () -> open("Cash & debt"));
        VBox owes = kpi("OWES", owesFigure(now), owesWords(blocked, credit.getBlockedMonths(sector.key()), credit.getRate(sector.key())),
                blocked ? Palette.BAD : now.leverage() > .6 ? Palette.WARN : Palette.TEXT_HEAD, null,
                "Cash & debt: what it borrows on", () -> open("Cash & debt"));
        HBox bar = vitalsBar(kept, margin, cash, owes);
        bar.setId("sector.figures");
        return bar;
    }

    /** ...its verdict: what went unhanded, on GOING SHORT's own lines (the UI spec's D10) - one hunger rule, not a second. */
    static String handedTone(Retail shops) {
        if (!shops.isSaleCounted() || SectorFlow.plant(shops).none()) return Palette.TEXT_HEAD;
        return PeopleScreen.goingShortTone(1 - shops.getHouseholdShare());
    }

    /* ----------------------------- the screen's own pieces ----------------------------- */

    /** Money in the model's thousands, as the statements write it: "$13.6M". */
    static String m(double thousands) { return tightMoney(toDollars(thousands)); }

    /** A margin to a tenth of a per cent, with no sign on one that rounds to nothing (B11). */
    static String marginWords(double share) { return Formats.INSTANCE.percentage(unsigned0(share * 100, 1) / 100, "%.1f%%"); }

    /** A limit cell with an (i) after its label when `info` is not null. */
    static VBox kpi(String label, String value, String note, String tone, String info, String where, Runnable go) {
        return kpi(label, value, note, tone, Palette.TEXT_MUTED, info, where, go);
    }

    /** ...with the note in a colour of its own (a move on last month, up or down), given where the cell is made (KP2b: it was set after). */
    static VBox kpi(String label, String value, String note, String tone, String noteTone, String info, String where, Runnable go) {
        VBox cell = limitCell(label, value, note, tone, noteTone, where, go);
        if (info != null && !cell.getChildren().isEmpty() && cell.getChildren().get(0) instanceof Label what) {
            cell.getChildren().remove(0);
            // Kept (KP4): the label's row is a scope of its own, since a cell has one only while it has an (i) to show.
            HBox titled = Kept.scope("titled", () -> {
                HBox t = Kept.row(Palette.GAP_TIGHT, what, infoButton(info, false));
                t.setAlignment(Pos.CENTER_LEFT);
                return t;
            });
            cell.getChildren().add(0, titled);
        }
        return cell;
    }

    /** A limit cell's figure, for its count-up. */
    static Label figureOf(VBox cell) { return (Label) cell.getChildren().get(1); }


    /** A figure counted from last month's to this month's over COUNT_MILLIS, ending on this month's exactly (0.7.30). */
    static void countUp(Label label, double from, double to, java.util.function.DoubleFunction<String> words) {
        if (!Double.isFinite(from) || !Double.isFinite(to) || words.apply(from).equals(words.apply(to))) {
            // Kept (KP4): a count still running on this label from the last month is stopped, or it would write that month's figure over this one's.
            stopCounting(label);
            return;
        }
        javafx.beans.property.DoubleProperty value = new javafx.beans.property.SimpleDoubleProperty(from);
        value.addListener((o, was, is) -> label.setText(words.apply(is.doubleValue())));
        label.setText(words.apply(from));
        javafx.animation.Timeline count = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(Duration.millis(COUNT_MILLIS),
                        new javafx.animation.KeyValue(value, to, javafx.animation.Interpolator.EASE_OUT)));
        count.setOnFinished(e -> label.setText(words.apply(to)));
        // On a kept page (City History's, KP1) the label is handed back each month, and the last count on it is stopped first.
        if (Kept.drawing()) Kept.play(label, count);
        else count.play();
    }

    /**
     * A figure on a kept label that does not count at this draw has no count-up left running from the last (City
     * History's stopCounting, KP1): the clock too fast to follow (UserInterface.countsUp()), or a redraw in the same
     * month. A label no draw ever played an animation on has none, so a figure outside a kept page is as it was.
     */
    static void stopCounting(javafx.scene.Node figure) {
        javafx.animation.Animation running = Kept.animationOf(figure);
        if (running != null) running.stop();
    }

    /**
     * A ring (Pieces.ring()) whose arc sweeps up from nothing over SWEEP_MILLIS - there is no last month's rate to sweep from (0.7.30).
     * A ring that does not sweep at a draw has its arc's last sweep stopped by Pieces.ring() itself, which sets its length each draw (KP4).
     */
    static Region sweep(Region ring) {
        if (!(ring instanceof javafx.scene.layout.StackPane stack) || stack.getChildren().isEmpty()
                || !(stack.getChildren().get(0) instanceof javafx.scene.layout.Pane drawn)) return ring;
        for (Node n : drawn.getChildren()) {
            if (!(n instanceof javafx.scene.shape.Arc arc)) continue;
            double to = arc.getLength();
            arc.setLength(0);
            javafx.animation.Timeline sweeping = new javafx.animation.Timeline(
                    new javafx.animation.KeyFrame(Duration.millis(SWEEP_MILLIS),
                            new javafx.animation.KeyValue(arc.lengthProperty(), to, javafx.animation.Interpolator.EASE_OUT)));
            // Kept (KP4): through Kept.play on a kept arc, which stops the sweep the arc was last given.
            if (Kept.drawing()) Kept.play(arc, sweeping);
            else sweeping.play();
        }
        return ring;
    }

    /** A spacer that takes the room left in a row - a scope of its own (KP4), so one drawn only sometimes shifts no other region's node (a swatch would inherit its grow). */
    static Region spring() {
        return Kept.scope("spring", () -> {
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            return gap;
        });
    }

    /** One line that something is wrong or waiting: its icon in a colour, a few words, and the whole of it behind an (i). */
    static HBox alertLine(String svg, String colour, String text, String info, Node right) {
        return Kept.scope("alertLine", () -> {
            Label words = Kept.label(text);
            words.setWrapText(true);
            words.setStyle(Palette.strong(Palette.SIZE_BODY, colour));
            HBox row = Kept.row(8, icon(svg, colour, 14), words);
            if (info != null) row.getChildren().add(Kept.scope("info", () -> infoButton(info, true)));
            if (right != null) row.getChildren().addAll(spring(), right);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setMaxWidth(Double.MAX_VALUE);
            row.setStyle("-fx-padding: 8 12 8 12; -fx-background-color: " + tint(colour, .10) + "; -fx-background-radius: 6;");
            return row;
        });
    }

    /** A card on the raised ground: a picture's frame. */
    static VBox card(Node... children) {
        // Kept (KP4): the column in a scope of its own, so a card's style is handed to no other column (the children are made before it).
        VBox c = Kept.scope("card", () -> Kept.column(Palette.GAP_LOOSE));
        for (Node n : children) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle("-fx-padding: 14 16 14 16; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return c;
    }

    /** A picture's caption in capitals, with an (i) after it when `info` is not null, and something at its right. */
    static HBox head(String text, String info, Node right) {
        return Kept.scope("head", () -> {
            Label l = Kept.label(text);
            l.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
            l.setMinWidth(Region.USE_PREF_SIZE);
            HBox row = Kept.row(Palette.GAP, l);
            if (info != null) row.getChildren().add(Kept.scope("info", () -> infoButton(info, true)));
            if (right != null) row.getChildren().addAll(spring(), right);
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /** A figure, never cut, at a size, in a colour. */
    static Label figure(String text, double size, String tone) {
        // Kept (KP4): a scope of its own, so a figure's never-cut width is handed to no other label.
        return Kept.scope("figure", () -> {
            Label l = Kept.label(text);
            l.setMinWidth(Region.USE_PREF_SIZE);
            l.setStyle(BuildScreen.figureAt(size, tone));
            return l;
        });
    }

    /** An (i) after a statement line's label: the paragraph that sat under it (0.7.30). */
    static Node withInfo(Node line, String info) {
        HBox row = null;
        if (line instanceof HBox h) row = h;
        else if (line instanceof VBox v) {
            for (Node n : v.getChildren()) if (n instanceof HBox h) { row = h; break; }
        }
        if (row != null && info != null) row.getChildren().add(1, Kept.scope("info", () -> infoButton(info, true)));
        return line;
    }

    /** The statement lines open on one business's pages. */
    java.util.Set<String> linesOpen(Sector sector) {
        return linesOpen.computeIfAbsent(sector.key(), k -> new java.util.HashSet<>());
    }

    /** A ratio as a chip in a row: its name, the chip, and its (i). */
    static HBox ratioRow(String name, String value, String colour, String info) {
        return Kept.scope("ratioRow", () -> {
            Label what = Kept.label(name);
            what.setWrapText(true);
            what.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            // Kept (KP2b): the chip made at its size, not made at the chip's and given another after.
            Label chip = chip(value, colour, Palette.SIZE_BODY);
            HBox row = Kept.row(Palette.GAP, what, gap, chip);
            if (info != null) row.getChildren().add(Kept.scope("info", () -> infoButton(info, true)));
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /** A ratio column, 300 wide, beside a statement. */
    static VBox ratioColumn(String title, Node... rows) {
        return ratioColumn(300, 340, title, rows);
    }

    /** ...at a width of its own (KP2b: the borrowing and financing columns', given where the column is made, not set again after it). */
    static VBox ratioColumn(double pref, double max, String title, Node... rows) {
        return Kept.scope("ratioColumn", () -> {
            VBox c = Kept.column(8, head(title, null, null));
            boolean narrow = StatementView.narrow();
            List<Node> pair = new ArrayList<>();
            List<String> none = new ArrayList<>();
            StringBuilder why = new StringBuilder();
            for (Node n : rows) {
                if (n == null) continue;
                Object mark = n.getProperties().get(RATIO);
                if (mark instanceof String[] missing) {
                    none.add(missing[0].toLowerCase());
                    if (missing[1] != null) why.append(why.length() == 0 ? "" : "\n\n").append(missing[0]).append(": ").append(missing[1]);
                } else if (narrow && mark != null) {
                    pair.add(n);
                } else {
                    c.getChildren().add(n);
                }
            }
            // In the panel (UX10) the ratios two abreast, in the column's whole width.
            if (!pair.isEmpty()) c.getChildren().add(Kept.scope("pairs", () -> {
                GridPane two = equalColumns(2, Palette.GAP_SECTION);
                two.setVgap(6);
                for (int i = 0; i < pair.size(); i++) two.add(pair.get(i), i % 2, i / 2);
                return two;
            }));
            if (!none.isEmpty()) c.getChildren().add(Kept.scope("none", () -> {
                HBox line = Kept.row(Palette.GAP, caption("none this month: " + String.join(", ", none), Palette.TEXT_MUTED));
                if (why.length() > 0) line.getChildren().add(Kept.scope("why", () -> infoButton(why.toString(), true)));
                line.setAlignment(Pos.CENTER_LEFT);
                return line;
            }));
            c.setMinWidth(narrow ? PanelPieces.WIDE : 260);
            c.setPrefWidth(narrow ? PanelPieces.WIDE : pref);
            c.setMaxWidth(narrow ? PanelPieces.WIDE : max);
            c.setStyle("-fx-padding: 12 14 12 14; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 8;");
            return c;
        });
    }

    /** One part of a bar's key: its swatch, its name and its figure. */
    static HBox keyPart(String colour, String name, String figure) {
        return Kept.scope("keyPart", () -> {
            Region sw = Kept.region();
            sw.setMinSize(10, 10);
            Pieces.prefSize(sw, 10, 10);
            sw.setMaxSize(10, 10);
            sw.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 2;");
            Label n = Kept.label(name);
            n.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
            Label f = Kept.label(figure);
            f.setStyle(Palette.figure(Palette.SIZE_CAPTION, Palette.TEXT_HEAD));
            f.setMinWidth(Region.USE_PREF_SIZE);
            HBox k = Kept.row(5, sw, n, f);
            k.setAlignment(Pos.CENTER_LEFT);
            return k;
        });
    }

    /** What is handed it, side by side and wrapping. */
    static javafx.scene.layout.FlowPane flowOf(double gap, Node... what) {
        javafx.scene.layout.FlowPane f = Kept.flow(gap, 2);
        f.getChildren().addAll(what);
        return f;
    }

    /** A bar's key, wrapping. */
    static javafx.scene.layout.FlowPane key(List<HBox> parts) {
        javafx.scene.layout.FlowPane f = Kept.scope("key", () -> Kept.flow(14, 4));
        f.getChildren().addAll(parts);
        return f;
    }

    /* =====================================================================
       A STATEMENT LINE THAT OPENS

       Jerus, 2026-09-16: "can you make it so in the UI when you click on
       revenue or cogs, it expands and shows the individual items".

       Same mechanics as the city's budget lines on the Government pages
       (budgetLine, until 0.7.31's ranked bars), which took
       the same request a week earlier for the same reason: one figure that is
       really ten is a figure a player can read and cannot act on. Revenue is
       five goods at five prices, half of them possibly shipped abroad at a
       floor; the cost of sales is three or four inputs, some grown here and
       some landed. Which one is carrying the sector, and how much of it is the
       world, are both decisions - a farm to build, a tax to move - and neither
       is answerable from a total.

       THE DETAIL IS THIS MONTH ONLY, and the closed row keeps both columns.
       SectorBooks keeps two months of SectorMonth and a SectorMonth carries no
       per-good money - it is a twenty-eight-component positional record with
       three construction sites, and widening it to carry a map would be a lot
       of surface for a comparative column nobody asked for. The breakdown
       answers "what is this made of", which is a question about now.
       ===================================================================== */

    /**
     * One line inside an opened statement line.
     *
     * Right-aligned into the SAME column the figure it explains sits in, so a
     * breakdown reads down the page against its own total rather than floating
     * in the middle of the row. The comparative column is left empty: the
     * detail is this month's (see above), and a dash there would read as a
     * figure the screen could not find rather than one it does not keep.
     */
    HBox bookDetailRow(String label, String value, boolean indented, String tone) {
        // Kept (KP4): a row is a scope of one shape, so the rows that come and go hand each other their nodes safely.
        return Kept.scope("bookDetailRow", () -> bookDetailRowOf(label, value, indented, tone));
    }

    private HBox bookDetailRowOf(String label, String value, boolean indented, String tone) {
        Label what = Kept.label(label);
        what.setStyle(Palette.words(Palette.SIZE_CAPTION,
                indented ? Palette.TEXT_MUTED : Palette.TEXT_BODY));

        Region pad = Kept.region();
        pad.setMinWidth(indented ? 14 : 0);
        pad.setPrefWidth(indented ? 14 : 0);

        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        Label a = Kept.label(value);
        a.setPrefWidth(BOOK_NOW);
        a.setMinWidth(BOOK_NOW);
        a.setAlignment(Pos.CENTER_RIGHT);
        a.setStyle(Palette.figure(Palette.SIZE_CAPTION,
                tone == null ? (indented ? Palette.TEXT_MUTED : Palette.TEXT_BODY) : tone));

        Region tail = Kept.region();
        tail.setMinWidth(BOOK_THEN);
        tail.setPrefWidth(BOOK_THEN);

        HBox row = Kept.row(Palette.GAP, pad, what, gap, a, tail);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(STATEMENT);
        row.setPrefWidth(STATEMENT);
        row.setStyle("-fx-padding: 1 0 1 0;");
        return row;
    }

    HBox bookDetailRow(String label, double amount, boolean indented) {
        return bookDetailRow(label, tightMoney(toDollars(amount)), indented, null);
    }

    /** A sentence at the bottom of an opened line, when the split has something to say. */
    Label bookDetailNote(String text) {
        // Kept (KP4): a scope of its own, so a note that wraps is handed only to another note.
        return Kept.scope("bookDetailNote", () -> {
            Label l = Kept.label(text);
            l.setWrapText(true);
            l.setMaxWidth(STATEMENT - 40);
            l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED)
                    + " -fx-padding: 3 0 2 0;");
            return l;
        });
    }

    /* bookTotal(), the line a section adds up to, moved to Statement on
       2026-09-23 (0.7.9) when the bank's income statement wanted it too. */

    /* -------------------------- THE INCOME STATEMENT -------------------------- */

    /* ------------------- what the two big lines open into ------------------- */

    /**
     * Revenue, by good, each split into what the city took and what was
     * shipped.
     *
     * WHY THE SPLIT IS ON EVERY GOOD AND NOT ONE LINE AT THE BOTTOM. A sector
     * can be selling one good entirely at home at the import ceiling and
     * dumping another abroad at the floor in the same month - Food Processing
     * does exactly that with drinks and cooking fats - and a single "exported
     * $22k" line under the total cannot say which. The two prices are
     * different, so the two lines have to be.
     */
    VBox revenueDetail(Sector sector) {
        // Kept (KP4): a scope of its own, and each good's lines a scope keyed by the good, so a good that comes and goes
        // takes its own nodes with it.
        return Kept.scope("revenueDetail", () -> revenueDetailOf(sector));
    }

    private VBox revenueDetailOf(Sector sector) {
        VBox box = Kept.column(0);
        if (sector == null) return box;
        Sector.Statement st = sector.statement();

        java.util.List<java.util.Map.Entry<Good, Sector.Split>> lines =
                new java.util.ArrayList<>(st.sold.entrySet());
        lines.removeIf(e -> Math.abs(e.getValue().total()) < Money.foldAt(.0000005));
        lines.sort((x, y) -> Double.compare(y.getValue().total(), x.getValue().total()));

        double abroad = 0;
        for (java.util.Map.Entry<Good, Sector.Split> e : lines) {
            Sector.Split s = e.getValue();
            abroad += s.abroad;
            Kept.scope(e.getKey().label(), () -> {
                box.getChildren().add(bookDetailRow(e.getKey().label(), s.total(), false));
                if (s.atHome != 0 && s.abroad != 0) {
                    box.getChildren().add(bookDetailRow("in the city", s.atHome, true));
                    box.getChildren().add(bookDetailRow("shipped abroad", s.abroad, true));
                } else if (s.abroad != 0) {
                    box.getChildren().add(bookDetailRow("all of it shipped abroad", s.abroad, true));
                }
            });
        }
        /*
         * WORK IS NOT A GOOD, and the one sector that sells any is the one this
         * breakdown would otherwise show as empty: the builders recognise
         * building work and bill repairs, and neither clears on a goods
         * market. Named parts rather than one label - see
         * Sector.otherRevenueParts() and what happened without it.
         */
        int named = box.getChildren().size();
        for (java.util.Map.Entry<String, Double> part : sector.otherRevenueParts().entrySet()) {
            if (Math.abs(part.getValue()) < Money.foldAt(.0000005)) continue;
            Kept.scope("part:" + part.getKey(), () -> {
                box.getChildren().add(bookDetailRow(part.getKey(), part.getValue(), false));
            });
            named++;
        }
        // ...and the work it sold abroad (FC2): an export with no good behind it, named as it was sold (Sector.servicesSoldParts()).
        for (java.util.Map.Entry<String, Double> part : sector.servicesSoldParts().entrySet()) {
            if (Math.abs(part.getValue()) < Money.foldAt(.0000005)) continue;
            Kept.scope("sold:" + part.getKey(), () -> {
                box.getChildren().add(bookDetailRow(part.getKey(), part.getValue(), false));
                box.getChildren().add(bookDetailRow("all of it sold abroad", part.getValue(), true));
            });
            named++;
        }
        // ...and Freight's revenue is its shippers' bills, by division (FR4): INCOME · THE SHIPPERS BY DIVISION.
        Node shippers = sector instanceof ham.citybuildersim.sectors.Freight ? shippersByDivision() : null;
        if (shippers != null) box.getChildren().add(shippers);

        /*
         * AND A DISCLOSURE THAT DISCLOSES NOTHING DOES NOT GET DRAWN.
         *
         * Retail sells groceries, the landlords sell housing, a materials
         * plant sells building material: one row, no split, and the caret
         * would promise a breakdown and then repeat the figure above it. The
         * player pays a click to find that out.
         *
         * COUNTED RATHER THAN GUESSED AT, since Jerus asked on 2026-09-16
         * whether this line shows its revenues. The first version tested
         * `lines.size() == 1` on the GOODS - which is zero for the builders,
         * who sell no goods at all - so Construction fell straight through it
         * and drew a caret onto a single row reading $140,781,361, the number
         * already on the line above. A rule about how many rows there are has
         * to count the rows.
         */
        if (named <= 1 && abroad == 0 && shippers == null) {
            box.getChildren().clear();
            return box;
        }

        if (abroad > 0 && st.revenue > 0) {
            box.getChildren().add(bookDetailNote(String.format(
                    "%.0f%% of this month went abroad, where the price is the world's floor "
                    + "rather than the city's.", abroad / st.revenue * 100)));
        }
        return box;
    }

    /* ----- INCOME · THE SHIPPERS BY DIVISION (FR4, 2026-10-20) -----
       Batch FR4 (docs/studies/spec-freight-and-infrastructure.md 6, "Sectors >
       Freight", board 2: "Shippers billed"). Freight's revenue is not goods
       sold: it is the bills of its three divisions - Haulage's trucks, the
       railway and the quay - to the sectors whose tonnes they moved, and the
       generic revenue note had only the three totals as named lines. Opened,
       its Revenue now also lists the SHIPPERS BILLED, largest bill first, a
       column a division (Haulage, Rail freight, Port handling - the names the
       bills carry on the shipper's own input rows) and a total. Each name and
       each figure is a door: it opens that sector's Income page with its cost
       of sales (note 3) opened, where the same line is. Nothing is worked
       out: the rows and the footer's totals are FreightView's
       (View.shippers(), the pages' own bills), and a division that billed a
       shipper nothing prints a dash that opens nothing. Shown only on the
       Freight sector's income, and only once a haul has billed someone. */

    /** The width of one figure column of the shippers table. */
    static final double SHIPPER_COLUMN = 80;

    /** The shippers table's column heads: the lines the bills are raised under, then the sum. */
    static final String[] SHIPPER_HEADS = { ham.citybuildersim.sectors.Haulage.BILLED_AS, FreightView.RAIL_BILLED_AS,
            ham.citybuildersim.sectors.PortDivision.BILLED_AS, "Total" };

    /** The shippers billed this month, a column a division, or null when no haul has billed anyone yet. */
    Node shippersByDivision() {
        FreightView.View v = FreightView.of(ui.game);
        if (v.shippers().isEmpty()) return null;
        // Kept (KP4): a scope of its own, each shipper's row a scope keyed by the sector it bills, so a shipper that comes and goes takes its own nodes.
        return Kept.scope("shippers", () -> {
            VBox box = Kept.column(0);
            Label title = Kept.label("Shippers billed, by division");
            title.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_BODY));
            title.setPadding(new javafx.geometry.Insets(4, 0, 2, 0));
            box.getChildren().add(title);

            box.getChildren().add(Kept.scope("heads", () -> {
                Label shipper = Kept.label("Shipper");
                shipper.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                Node[] heads = new Node[SHIPPER_HEADS.length];
                for (int i = 0; i < heads.length; i++) {
                    Label h = Kept.label(SHIPPER_HEADS[i]);
                    h.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                    heads[i] = h;
                }
                return shipperRow(shipper, heads, "-fx-padding: 1 0 2 0; -fx-border-color: " + Palette.HAIRLINE
                        + "; -fx-border-width: 0 0 1 0;");
            }));

            for (FreightView.Shipper s : v.shippers()) {
                box.getChildren().add(Kept.scope("shipper:" + s.sector(), () -> {
                    Sector sector = ui.game.getSectors().byKey(s.sector());
                    Label name = Kept.label((sector != null ? sector.label() : s.sector()) + (sector != null ? " ›" : ""));
                    name.setMinWidth(0);
                    Node[] cells = {
                            shipperFigure(s.haulage(), sector, Palette.TEXT_BODY, SHIPPER_HEADS[0]),
                            shipperFigure(s.rail(), sector, Palette.TEXT_BODY, SHIPPER_HEADS[1]),
                            shipperFigure(s.handling(), sector, Palette.TEXT_BODY, SHIPPER_HEADS[2]),
                            shipperFigure(s.total(), sector, Palette.TEXT_HEAD, "all that Freight billed it")};
                    name.setStyle(Palette.words(Palette.SIZE_CAPTION, sector != null ? Palette.ACCENT : Palette.TEXT_BODY)
                            + (sector != null ? " -fx-cursor: hand;" : ""));
                    // Set, not added: a kept name is handed back with no handler or tooltip (Kept), and given this draw's.
                    if (sector != null) {
                        Kept.give(name.onMouseClickedProperty(), e -> openInputLine(sector));
                        Kept.tip(name, "Open " + sector.label() + "'s cost of sales: the lines Freight billed it.", 1000);
                    }
                    return shipperRow(name, cells, "-fx-padding: 1 0 1 0;");
                }));
            }

            // The footer is the pages' own totals (FreightView's), which the rows above add up to.
            box.getChildren().add(Kept.scope("footer", () -> {
                Label all = Kept.label("Billed in all");
                all.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_HEAD));
                return shipperRow(all, new Node[]{
                        shipperTotal(v.haulage().bill()), shipperTotal(v.rail().billed()),
                        shipperTotal(v.ports().handlingBilled()), shipperTotal(v.billed())},
                        "-fx-padding: 2 0 1 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;");
            }));
            box.getChildren().add(bookDetailNote("Largest bill first. Each name and figure opens that business's own Income "
                    + "page with its cost of sales open, where the same bill is a line. A dash is a division that "
                    + "billed it nothing."));
            return box;
        });
    }

    /** One row of the shippers table: its first column, then the figure columns at their width. */
    HBox shipperRow(Node first, Node[] cells, String style) {
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP, first, gap);
        for (Node cell : cells) {
            if (cell instanceof Label l) {
                l.setPrefWidth(SHIPPER_COLUMN);
                l.setMinWidth(SHIPPER_COLUMN);
                l.setMaxWidth(SHIPPER_COLUMN);
                l.setAlignment(Pos.CENTER_RIGHT);
            }
            row.getChildren().add(cell);
        }
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(STATEMENT);
        row.setPrefWidth(STATEMENT);
        row.setStyle(style);
        return row;
    }

    /** A footer figure of the shippers table. */
    Label shipperTotal(double amount) {
        Label l = Kept.label(tightMoney(toDollars(amount)));
        l.setStyle(Palette.figure(Palette.SIZE_CAPTION, Palette.TEXT_HEAD));
        return l;
    }

    /** A shipper's figure for a division: a door to its input line, or a dash that opens nothing where the division billed it nothing. */
    Label shipperFigure(double amount, Sector sector, String tone, String word) {
        boolean billed = amount > 0;
        Label l = Kept.label(billed ? tightMoney(toDollars(amount)) : "—");
        l.setStyle(Palette.figure(Palette.SIZE_CAPTION, billed ? tone : Palette.TEXT_MUTED)
                + (billed && sector != null ? " -fx-cursor: hand;" : ""));
        // Kept (KP4): the underline a hover gives is chosen from isHover() where it is set, and set on both sides.
        l.setUnderline(billed && sector != null && l.isHover());
        if (billed && sector != null) {
            Kept.give(l.onMouseClickedProperty(), e -> openInputLine(sector));
            Kept.give(l.onMouseEnteredProperty(), e -> l.setUnderline(true));
            Kept.give(l.onMouseExitedProperty(), e -> l.setUnderline(false));
            Kept.tip(l, sector.label() + ": " + word + ". Click for the line on its Income page.", 1000);
        }
        return l;
    }

    /** A shipper's input line: its Income page, the Statement view, the cost of sales opened. */
    void openInputLine(Sector shipper) {
        openSector = shipper;
        land("Income");
        openNote(shipper, INCOME, 3);
    }

    /**
     * The cost of sales, by good, each split into what the city grew or made
     * and what was landed.
     *
     * AND THE SPLIT IS THE POINT HERE, more than on the revenue side. An input
     * bought from a supplier in this city carries a sales-tax credit at that
     * supplier's rate; one bought abroad carries none, because no foreign
     * seller remitted anything (SalesTaxLedger.chargeImport). So the same
     * kilogram at the same price costs an import-fed sector more, and this is
     * the only screen that says which kilograms those were.
     */
    VBox inputsDetail(Sector sector) {
        // Kept (KP4): a scope of its own, each good's lines a scope keyed by the good.
        return Kept.scope("inputsDetail", () -> inputsDetailOf(sector));
    }

    private VBox inputsDetailOf(Sector sector) {
        VBox box = Kept.column(0);
        if (sector == null) return box;
        Sector.Statement st = sector.statement();

        java.util.List<java.util.Map.Entry<Good, Sector.Split>> lines =
                new java.util.ArrayList<>(st.bought.entrySet());
        lines.removeIf(e -> Math.abs(e.getValue().total()) < Money.foldAt(.0000005));
        lines.sort((x, y) -> Double.compare(y.getValue().total(), x.getValue().total()));

        /*
         * THE COST SIDE NEVER SUPPRESSES, and that is not the same rule as the
         * revenue side's because it is not the same question.
         *
         * An opened cost line always says WHERE the input came from, and that
         * is news even when there is one input and it all came from one place:
         * "Crops, all of it from the city" is the difference between a mill
         * with farms behind it and a mill on a ship, and the closed line
         * cannot say which. The draft that suppressed it left the Industry
         * sector's whole input story behind a line that looked like it had
         * nothing under it.
         */
        double landed = 0;
        for (java.util.Map.Entry<Good, Sector.Split> e : lines) {
            Sector.Split s = e.getValue();
            landed += s.abroad;
            Kept.scope(e.getKey().label(), () -> {
                box.getChildren().add(bookDetailRow(e.getKey().label(), -s.total(), false));
                if (s.atHome != 0 && s.abroad != 0) {
                    box.getChildren().add(bookDetailRow("from the city", -s.atHome, true));
                    box.getChildren().add(bookDetailRow("imported", -s.abroad, true));
                } else if (s.abroad != 0) {
                    box.getChildren().add(bookDetailRow("all of it imported", -s.abroad, true));
                } else {
                    box.getChildren().add(bookDetailRow("all of it from the city", -s.atHome, true));
                }
            });
        }
        /*
         * AND WHAT IS IN THIS LINE THAT IS NOT A GOOD, by name.
         *
         * The haulage the railway billed, and the railway's own fuel. A service
         * has no units and no market, so it can never appear in the per-good
         * rows above - and the first draft of the railway left the opened cost
         * line adding up to less than the closed one, which is exactly the
         * disclosure this screen refuses to draw. Named where it was charged
         * rather than worked out here by subtraction; see
         * Sector.billForService() and Sector.otherInputParts().
         */
        double services = 0;
        for (java.util.Map.Entry<String, Double> e : sector.otherInputParts().entrySet()) {
            if (Math.abs(e.getValue()) < Money.foldAt(.0000005)) continue;
            Kept.scope("part:" + e.getKey(), () -> {
                box.getChildren().add(bookDetailRow(e.getKey(), -e.getValue(), false));
            });
            services += e.getValue();
        }
        if (services != 0 && sector != ui.game.getSectors().freight()) {
            box.getChildren().add(bookDetailNote("Freight. The railway carries what it can "
                    + "of this business's trade and bills for it here; the rest is inside "
                    + "the import and export prices, paid to whoever moved it."));
        }

        if (box.getChildren().isEmpty()) return box;

        if (st.inputs > 0) {
            double share = landed / st.inputs;
            box.getChildren().add(bookDetailNote(share > .5
                    ? String.format("%.0f%% of this bill was landed rather than bought here, and "
                    + "an import carries no sales-tax credit - so the tax below falls on nearly "
                    + "the whole ticket rather than on what this business added.", share * 100)
                    : String.format("%.0f%% of this bill was landed. The rest was bought from "
                    + "businesses in this city, whose own sales tax this one gets credit for.",
                    share * 100)));
        }
        return box;
    }

    /** Wages by pay tier - which kind of worker this business is actually paying. */
    VBox wagesDetail(Sector sector) {
        // Kept (KP4): a scope of its own.
        return Kept.scope("wagesDetail", () -> wagesDetailOf(sector));
    }

    private VBox wagesDetailOf(Sector sector) {
        VBox box = Kept.column(0);
        if (sector == null) return box;
        double[] pay = sector.getStaffedPayrollPerType();
        // The posts the payroll is struck on: the builders' laid-off posts
        // are not in it (0.7.17, sectors.Construction, THE CREWS THE WORK NEEDS).
        long[] posts = sector.postsOfferedPerTier();
        if (pay == null) return box;

        java.util.List<Integer> order = new java.util.ArrayList<>();
        for (int i = 0; i < pay.length && i < JobType.values().length; i++) {
            if (Math.abs(pay[i]) >= Money.foldAt(.0000005)) order.add(i);
        }
        order.sort((x, y) -> Double.compare(pay[y], pay[x]));
        for (int i : order) {
            JobType job = JobType.values()[i];
            long n = posts != null && i < posts.length ? posts[i] : 0;
            // Kept (KP4): a tier's line is a scope keyed by the tier, so a tier that comes and goes takes its own nodes.
            final double wage = pay[i];
            Kept.scope("tier:" + job, () -> {
                box.getChildren().add(bookDetailRow(
                        n > 0 ? String.format("%s  (%d %s)", ui.buildScreen.jobLabel(job), n, n == 1 ? "post" : "posts")
                              : ui.buildScreen.jobLabel(job), -wage, false));
            });
        }
        /*
         * AND WHAT THE UNFILLED POSTS WOULD COST, when there are any. The
         * payroll on the statement is the STAFFED payroll - each job type's
         * wage for the posts of that type filled, since 0.7.17 - and a player
         * looking at a cheap wage line on a half-staffed sector is reading a
         * saving that is really a shortage. See Sector.getPayroll(). The full
         * bill is the model's own figure (getPayrollAtFullStaffing()), not the
         * staffed one scaled up by the average fill, which it no longer is.
         */
        if (!box.getChildren().isEmpty() && sector.getAverageFill() < .999) {
            double full = sector.getPayrollAtFullStaffing();
            box.getChildren().add(bookDetailNote(String.format(
                    "These posts are %.0f%% filled. Fully staffed the wage bill would be %s, "
                    + "and the business would be making what its buildings can make.",
                    sector.getAverageFill() * 100, tightMoney(toDollars(full)))));
        }
        long standing = 0;
        for (long p : sector.postsPerTier()) standing += p;
        long offered = sector.getPostsOffered();
        if (!box.getChildren().isEmpty() && offered < standing) {
            box.getChildren().add(bookDetailNote(String.format(
                    "%,d of its %,d posts are laid off this month: its work does not need them. "
                    + "Nobody is paid for them; the workers are unemployed, free to take other "
                    + "work, and hired back when the work returns.",
                    standing - offered, standing)));
        }
        return box;
    }

    /**
     * The sales tax, as the ledger actually strikes it: charged on what was
     * sold here, credited for what suppliers already remitted, and the
     * difference remitted.
     *
     * A NET FIGURE ON A STATEMENT HIDES A VAT. Sales tax remitted can be a
     * small number because the sector sells little or because its credits are
     * large, and those are opposite situations. Exports are zero-rated and keep
     * their credits, so a heavy exporter can even be in refund - the ledger
     * does not floor it, and neither does this.
     */
    VBox salesTaxDetail(Sector sector) {
        // Kept (KP4): a scope of its own.
        return Kept.scope("salesTaxDetail", () -> salesTaxDetailOf(sector));
    }

    private VBox salesTaxDetailOf(Sector sector) {
        VBox box = Kept.column(0);
        if (sector == null || ui.game == null) return box;
        SalesTaxLedger ledger = ui.game.getEconomyManager().getSalesTaxLedger();
        String key = sector.key();
        double payable = ledger.getPayable(key), credit = ledger.getCredit(key);
        if (Math.abs(payable) < Money.foldAt(.0000005) && Math.abs(credit) < Money.foldAt(.0000005)) return box;

        double rate = ui.game.getEconomyManager().getTaxPolicy().effectiveSalesRate(sector);
        double taxable = ledger.getTaxableSales(key), zeroRated = ledger.getZeroRated(key);
        double importTax = ledger.getImportTax(key);

        /*
         * EVERY ROW HERE IS CONDITIONAL, because three of the four are zero
         * for somebody. A pure exporter charges nothing and is all credit; a
         * sector buying only at home is charged nothing at the border; one
         * buying only abroad has no supplier credit at all. A panel of "$0"
         * rows reads as a screen that could not find the figures.
         */
        if (Math.abs(payable - importTax) >= Money.foldAt(.0000005)) {
            box.getChildren().add(Kept.scope("charged", () -> bookDetailRow(
                    String.format("Charged on %s sold here, at %.1f%%",
                            tightMoney(toDollars(taxable)), rate * 100),
                    -(payable - importTax), false)));
        }
        if (Math.abs(importTax) >= Money.foldAt(.0000005)) {
            box.getChildren().add(Kept.scope("border", () -> bookDetailRow("Charged at the border on imports", -importTax, false)));
        }
        if (Math.abs(credit) >= Money.foldAt(.0000005)) {
            box.getChildren().add(Kept.scope("credit", () -> bookDetailRow("Credit for tax its suppliers remitted", credit, false)));
        }
        if (zeroRated > 0) {
            box.getChildren().add(Kept.scope("zero-rated", () -> bookDetailRow(
                    String.format("Zero-rated: %s shipped abroad",
                            tightMoney(toDollars(zeroRated))), "—", false, null)));
        }
        box.getChildren().add(bookDetailNote(payable - credit < 0
                ? "The city owes this business tax this month rather than the other way round. "
                + "That is a refund and it is correct: exports are charged nothing and keep the "
                + "credits behind them."
                : "The tax is on what this business ADDED - what it charged, less what its "
                + "suppliers already remitted. An import carries no such credit, because nobody "
                + "abroad remits anything to this city."));
        return box;
    }

    /* =====================================================================
       INCOME (0.7.30; 0.7.74): A WATERFALL, IN SHORT, AND THE STATEMENT

       The question: where does a dollar of revenue go? The Summary: revenue,
       less the sales tax it remitted and what it bought, to its gross profit;
       less its wages, its running costs and its property tax, to its
       operating profit - the statement's own subtotals (D14); its interest
       to profit before tax, and its business tax to what it kept, each a bar,
       a refund stepping up. A click on a bar opens its note in the Statement
       view. Under it IN SHORT and the ratios, and OF EVERY DOLLAR IT TOOK in
       cents. The Statement (STATEMENT VIEWS, below): the statement of profit
       or loss, every note opening in place. Paying a tax is not a verdict
       (B10): the taxes and the interest are plain figures, and revenue is not
       green.
       ===================================================================== */

    /** The operating line's (i): what it is, and the model's own operating income, which is before the ground and the sales tax (D4, D5). */
    static final String OPERATING_INFO = "What the business made from trading, after its sales tax and the ground it "
            + "stands on, before the money it borrowed.";

    /** The sales tax refund's (i). */
    static final String REFUND_INFO = "The sales tax line is a REFUND this month: the credit on what this sector "
            + "bought came to more than the tax on what it sold. That is what zero-rating an export means, and the "
            + "city pays it.";

    /** A ratio's row, a scope keyed by its name (KP4): a ratio that comes and goes with the month's figures shifts no other row's nodes. */
    private static HBox ratio(String name, String value, String colour, String info) {
        return Kept.scope("ratio:" + name, () -> {
            HBox row = ratioRow(name, value, colour, info);
            // A ratio there is none of this month is no pill (UX10): ratioColumn() names it on one line with its reason.
            row.getProperties().put(RATIO, "—".equals(value) ? new String[] {name, info} : "");
            return row;
        });
    }

    /** A ratio row's mark, for ratioColumn(): its name and its (i) when there is none of it this month, else "". */
    private static final String RATIO = "cbs.ratio";

    /** A share as a ratio chip writes it: a tenth of a per cent, a dash where it means nothing. */
    static String pctWords(double share) {
        return Formats.INSTANCE.percentage(unsigned0(share * 100, 1) / 100, "%.1f%%");
    }

    /** Times over, a dash where it means nothing. */
    static String timesWords(double x) {
        return Double.isFinite(x) ? String.format("%.1fx", unsigned0(x, 1)) : "—";
    }

    /**
     * The Income page's ratios, both views: gross, operating and net margin,
     * interest cover on the statement's operating profit (D10, F6), the
     * effective tax rate, the wages' take and earnings a share - and its
     * format's own: a merchant's stock turns, a landlord's rent against its
     * mortgage payments, a builder's months of work booked, a carrier's
     * revenue a worker.
     */
    VBox incomeRatios(Sector sector, SectorStatements.Table t, SectorBooks.SectorMonth now) {
        SectorStatements.Format f = sector.statementFormat();
        double rev = now.revenue();
        List<Node> rows = new ArrayList<>();
        if (f.gross != null) {
            double g = SectorStatements.of(t.now(SectorStatements.GROSS), rev);
            rows.add(ratio("Gross margin", pctWords(g), g < 0 ? Palette.BAD : Palette.TEXT_LABEL,
                    "What it kept of every dollar after the sales tax and what it bought."));
        }
        double op = SectorStatements.of(t.now(SectorStatements.OPERATING), rev);
        rows.add(ratio("Operating margin", pctWords(op), op < 0 ? Palette.BAD : Palette.TEXT_LABEL,
                "What it kept of every dollar from trading, before the money it borrowed and its business tax."));
        rows.add(ratio("Net margin", marginWords(now.margin()),
                now.margin() < 0 ? Palette.BAD : now.margin() < .05 ? Palette.WARN : Palette.GOOD,
                "What it kept of every dollar it took, after tax. Under 5% is thin."));
        double cover = SectorStatements.interestCover(t);
        if (Double.isFinite(cover)) {
            rows.add(ratio("Interest cover", timesWords(cover),
                    cover < 1.5 ? Palette.BAD : cover < 3 ? Palette.WARN : Palette.GOOD,
                    "How many times over its operating profit - after its sales tax and the ground, D10 - covers its "
                    + "finance costs. Under one and it is borrowing to pay its lenders."));
        }
        double tax = SectorStatements.effectiveTax(t);
        if (Double.isFinite(tax)) rows.add(ratio("Tax rate it paid", pctWords(tax), Palette.TEXT_LABEL,
                "Its business tax over its profit before tax. A loss pays none, and earns no refund."));
        if (rev > 0) rows.add(ratio("Wages take", pctWords(now.payroll() / rev), Palette.TEXT_LABEL, null));
        SectorBooks.Shares share = ui.game.getSectorBooks().shares(sector.key());
        if (share != null && share.shares() > 0) {
            double eps = now.netIncome() / share.shares();
            rows.add(ratio("Earnings a share", unitPrice(eps) + " a month",
                    eps < 0 ? Palette.BAD : Palette.TEXT_LABEL, "What it kept this month over its shares."));
        }
        // ...and its format's own (spec 4.6).
        switch (f) {
            case MERCHANTS -> {
                double turns = now.inventory() > 0 ? now.inputs() * 12 / now.inventory() : Double.NaN;
                if (Double.isFinite(turns)) rows.add(ratio("Stock turns a year", timesWords(turns), Palette.TEXT_LABEL,
                        String.format("A year of what it buys at this month's rate over the stock on its shelves: %.0f days"
                                + " of stock.", 360 / turns)));
            }
            case LANDLORDS -> {
                double payment = ui.game.getEconomyManager().getBusinessDebtManager().getMortgagePayment(sector.key());
                if (payment > 0) rows.add(ratio("Rent covers its mortgages", timesWords(t.now(SectorStatements.OPERATING) / payment),
                        t.now(SectorStatements.OPERATING) < payment ? Palette.BAD : Palette.TEXT_LABEL,
                        "Its net operating income over its mortgages' monthly payments today, principal and interest: "
                        + "the lender's debt service cover."));
            }
            case BUILDERS -> {
                if (sector instanceof ham.citybuildersim.sectors.Construction builders && rev > 0) {
                    rows.add(ratio("Months of work booked", String.format("%.1f", builders.getUnearnedRevenue() / rev),
                            Palette.TEXT_LABEL, "What its order book holds and has not yet earned, over this month's "
                            + "revenue: the work ahead of it, in months at this pace."));
                }
            }
            case CARRIERS -> {
                if (sector.getWorkers() > 0 && rev > 0) rows.add(ratio("Revenue a worker",
                        tightMoney(toDollars(rev / sector.getWorkers())) + " a month", Palette.TEXT_LABEL,
                        "This month's revenue over the workers it has today."));
            }
            default -> { }
        }
        return ratioColumn("READ AS RATIOS", rows.toArray(new Node[0]));
    }

    /** A line's door into the Statement view at its statement with one note open (a detail's link to the note it came from). */
    void openNote(Sector sector, String table, int note) {
        linesOpen(sector).add(StatementView.noteKey(table, note));
        showBooksAt(INCOME.equals(table) ? STATEMENTS[0] : SHEET.equals(table) ? STATEMENTS[1] : STATEMENTS[2]);
    }

    /* =====================================================================
       THE BALANCE SHEET'S RATIOS (0.7.30; UX21)

       The sheet as two bars is the books' Picture's (ownsCard), the classified
       sheet and the statement of changes in equity the Statement view's;
       what is left here is the sheet's ratios, in the Statement view's notes,
       and the owners' card, which Investors and the Bank's Owners page draw.
       ===================================================================== */

    /**
     * The Balance sheet's ratios, both views: current and quick (what falls
     * due within a year needs R2, so they read a dash the month after a
     * load), debt to equity and to assets, the owners' share, return on
     * equity a year on its average, and book a share - and a merchant's days
     * of stock, a landlord's loan to value.
     */
    VBox balanceRatios(Sector sector, SectorStatements.Table t, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        double assets = now.totalAssets(), equity = now.equity();
        List<Node> rows = new ArrayList<>();
        double current = SectorStatements.currentRatio(t), quick = SectorStatements.quickRatio(t);
        String soon = "What falls due within a year is counted at the next month's books after a load.";
        rows.add(ratio("Current ratio", Double.isFinite(current) ? String.format("%.2f", current) : "—",
                Double.isFinite(current) && current < 1 ? Palette.WARN : Palette.TEXT_LABEL,
                "Its current assets - cash, stock, what its buyers owe it - over what falls due within a year. "
                + (Double.isFinite(current) ? "Under one, a year's bills outrun what it could turn to cash." : soon)));
        rows.add(ratio("Quick ratio", Double.isFinite(quick) ? String.format("%.2f", quick) : "—", Palette.TEXT_LABEL,
                "The same without its stock: what it could pay at once."));
        double debtToEquity = SectorStatements.debtToEquity(now);
        rows.add(ratio("Debt to equity", Double.isFinite(debtToEquity) ? String.format("%.2f", debtToEquity) : "—",
                equity <= 0 ? Palette.BAD : Palette.TEXT_LABEL, "Its loans and bonds over its owners' equity."));
        double debtToAssets = assets > 0 ? now.bondsPayable() / assets : 0;
        rows.add(ratio("Debt to assets", String.format("%.0f%%", debtToAssets * 100),
                debtToAssets > .7 ? Palette.BAD : debtToAssets > .5 ? Palette.WARN : Palette.GOOD, null));
        rows.add(ratio("Owners' share", assets > 0 ? pctWords(equity / assets) : "—", Palette.TEXT_LABEL,
                "Its owners' equity over everything it owns."));
        double roe = SectorStatements.returnOnEquity(now, then);
        rows.add(ratio("Return on equity", Double.isFinite(roe) ? pctWords(roe) + " a year" : "—",
                Double.isFinite(roe) && roe < 0 ? Palette.BAD : Palette.TEXT_LABEL,
                "Twelve months at this month's profit, over its owners' equity averaged across the two months."));
        SectorBooks.Shares share = ui.game.getSectorBooks().shares(sector.key());
        if (share != null && share.shares() > 0) {
            rows.add(ratio("Book a share", unitPrice(equity / share.shares()),
                    equity < 0 ? Palette.BAD : Palette.TEXT_LABEL, "Its owners' equity over its shares."));
        }
        SectorStatements.Format f = sector.statementFormat();
        if (f == SectorStatements.Format.MERCHANTS && now.inputs() > 0 && now.inventory() > 0) {
            rows.add(ratio("Days of stock", String.format("%.0f", now.inventory() / (now.inputs() / 30)), Palette.TEXT_LABEL,
                    "The stock on its shelves, in days of what it bought this month."));
        }
        if (f == SectorStatements.Format.LANDLORDS && now.land() + now.buildings() > 0) {
            rows.add(ratio("Loan to value", pctWords(now.bondsPayable() / (now.land() + now.buildings())), Palette.TEXT_LABEL,
                    "What it owes over its land and buildings: the mortgage lender's measure."));
        }
        return ratioColumn("READ AS RATIOS", rows.toArray(new Node[0]));
    }

    /** One bar of the sheet: its name, the bar on the sheet's scale, its total, and its key under it. */
    static VBox sheetRow(String name, List<Segment> parts, double scale, String total, List<HBox> keyParts) {
        // Kept (KP4): a bar of the sheet is a scope keyed by its name.
        return Kept.scope("sheetRow:" + name, () -> {
            Label n = Kept.label(name);
            n.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            SegmentBar bar = segmentBar(parts, scale > 0 ? scale : 1, List.of(), 0, 18);
            Label t = figure(total, Palette.SIZE_BODY + 2, Palette.TEXT_HEAD);
            if (StatementView.narrow()) {
                // In the panel (UX21) the name and its total on a line, the bar under them across the card's width.
                n.setMinWidth(Region.USE_PREF_SIZE);
                t.setAlignment(Pos.CENTER_RIGHT);
                HBox top = Kept.row(Palette.GAP_LOOSE, n, spring(), t);
                top.setAlignment(Pos.CENTER_LEFT);
                bar.setMaxWidth(Double.MAX_VALUE);
                return Kept.column(4, top, bar, key(keyParts));
            }
            n.setMinWidth(110);
            n.setPrefWidth(110);
            HBox.setHgrow(bar, Priority.ALWAYS);
            t.setMinWidth(90);
            t.setAlignment(Pos.CENTER_RIGHT);
            HBox row = Kept.row(Palette.GAP_LOOSE, n, bar, t);
            row.setAlignment(Pos.CENTER_LEFT);
            javafx.scene.layout.FlowPane k = key(keyParts);
            vMargin(k, StatementView.narrow() ? javafx.geometry.Insets.EMPTY : new javafx.geometry.Insets(0, 0, 0, 122));
            return Kept.column(4, row, k);
        });
    }

    /**
     * Who owns a company, what a share is worth, and what it pays - as a card
     * (0.7.30, D11), on a sector's Investors page since 0.7.75 (D7; its
     * Balance sheet until then, which keeps a door to it - `wide`: the
     * figures beside the share price's chart) and on the Bank's Owners page
     * (narrow, in its statement column, through ownersBlock()).
     *
     * Since 2026-09-10 (evening) every sector and the bank is a company with
     * shareholders - the city's households first, the world for what they
     * did not buy. See Equity. Shown as shares of the company rather than
     * counts of shares, because a company that has sold shares at book when
     * its book was small has millions of them and the count says nothing.
     *
     * THE MARKET, on the order book since 0.7.12 round 2 (the bank's desk
     * quoted it from 2026-09-11 until then). The price is the quote since
     * EM2 - the middle of the book - with the bid, the ask and the last
     * trade beside it, and fair value - the register's reckoning; the world's
     * short when there is one; the yield at
     * the price and what the company is worth at it; the month's volume; and
     * what rests on the book, best first, behind "details". Bids and asks are
     * no longer green and amber: a bid is not good news (B10).
     */
    VBox ownersCard(int company, double bookEquity, double netIncome, boolean wide) {
        Equity register = ui.game.getEquity();
        if (company < 0 || register.getShares(company) <= 0) return null;
        Exchange market = ui.game.getExchange();
        double abroad = register.foreignShare(company);
        double onDesk = company == Equity.BANK ? 0 : register.deskShare(company);
        double home = Math.max(0, 1 - abroad - register.deskShare(company));

        // Who holds it.
        List<Segment> held = new ArrayList<>();
        List<HBox> heldKey = new ArrayList<>();
        held.add(new Segment(home, Palette.PEOPLE, false, null, null, "the city's households  " + BuildScreen.pct(home), null));
        heldKey.add(Kept.scope("held:home", () -> keyPart(Palette.PEOPLE, "the city's households", BuildScreen.pct(home))));
        held.add(new Segment(abroad, Palette.ORE, false, null, null, "held abroad  " + BuildScreen.pct(abroad), null));
        heldKey.add(Kept.scope("held:abroad", () -> keyPart(Palette.ORE, "held abroad", BuildScreen.pct(abroad))));
        if (onDesk > 0) {
            held.add(new Segment(onDesk, Palette.MONEY, false, null, null, "on the bank's trading desk  " + BuildScreen.pct(onDesk), null));
            heldKey.add(Kept.scope("held:desk", () -> keyPart(Palette.MONEY, "on the bank's trading desk", BuildScreen.pct(onDesk))));
        }
        SegmentBar heldBar = segmentBar(held, 1, List.of(), wide ? 0 : STATEMENT - 32, 14);

        // The market, in a strip of small figures.
        OrderBook shareBook = market.bookOf(company);
        javafx.scene.layout.FlowPane strip = marketStrip(company, bookEquity, register.getDividendThisMonth(company));

        VBox left = Kept.column(Palette.GAP_LOOSE, heldBar, key(heldKey), strip);
        // Kept (KP4): a note that comes and goes is a scope of its own, so it shifts no other note's node.
        if (!market.isOpen()) {
            left.getChildren().add(Kept.scope("desk closed", () -> caption("The bank's desk is not posting: it has no capital to trade with. "
                    + "Everybody else still can, and a seller with no buyer waits.", Palette.TEXT_MUTED)));
        }
        double split = market.getSplit(company);
        if (split > 1) {
            left.getChildren().add(Kept.scope("split", () -> caption(String.format("Split %,.0f for one this month: every holder's count by %,.0f, "
                    + "the price by the inverse.", split, split), Palette.TEXT_MUTED)));
        } else if (split > 0) {
            left.getChildren().add(Kept.scope("consolidated", () -> caption(String.format("Consolidated one for %,.0f this month: every holder's count by "
                    + "the inverse, the price by %,.0f.", 1 / split, 1 / split), Palette.TEXT_MUTED)));
        }
        left.getChildren().add(Kept.scope("book", () -> details("book:" + company, "the order book, bids and asks, best first", detailsOpen,
                ui::redraw, () -> orderBook(shareBook))));

        Node chart = Kept.scope("chart", () -> sharePriceChart(company));
        Node body;
        boolean beside = wide && chart != null && !StatementView.narrow();
        // ...set on both sides (KP4): the column's room and grow are for the one beside the chart only.
        left.setMinWidth(beside ? 0 : Region.USE_COMPUTED_SIZE);
        HBox.setHgrow(left, beside ? Priority.ALWAYS : null);
        if (beside) {
            body = Kept.scope("both", () -> {
                HBox both = Kept.row(24, left, chart);
                both.setAlignment(Pos.TOP_LEFT);
                return both;
            });
        } else {
            if (chart != null) left.getChildren().add(chart);
            body = left;
        }
        VBox c = card(head("ITS OWNERS", ownersPolicy(company), null), body);
        c.setMaxWidth(wide ? Double.MAX_VALUE : STATEMENT);
        c.setPrefWidth(wide ? Region.USE_COMPUTED_SIZE : STATEMENT);
        return c;
    }

    /**
     * The market in a strip of small figures (the owners card's, and the Investors page's share card behind its "Order book"): the quote, the
     * bid and the ask, the last trade, fair value, the return, the yield, the market cap, the short where there is one, the month's volume
     * and dividend, the book and what was bought back. The caller supplies the dividend from its books.
     */
    javafx.scene.layout.FlowPane marketStrip(int company, double bookEquity, double paid) {
        Equity register = ui.game.getEquity();
        Exchange market = ui.game.getExchange();
        double price = market.price(company), fairValue = market.fair(company);
        boolean dear = price > fairValue * (1 + Exchange.BUYBACK_TOLERANCE);
        boolean cheap = price < fairValue * (1 - Exchange.BUYBACK_TOLERANCE);
        OrderBook shareBook = market.bookOf(company);
        javafx.scene.layout.FlowPane strip = Kept.flow(18, 8);
        // The price is the quote (EM2): the middle of the book, or the last trade held inside a side that stands. The bid, the ask and
        // the last trade are beside it, so a price far from the book can be seen to be one.
        strip.getChildren().add(miniFigure("QUOTE", unitPrice(price), market.quoteWords(company),
                dear ? Palette.WARN : cheap ? Palette.GOOD : Palette.TEXT_HEAD,
                "The share's price: the middle of the best bid and the best ask while both rest; with one side empty, the last trade, "
                        + "never over the ask that stands nor under the bid; with neither, the last trade; fair value before the first trade."
                        + (dear ? " Above fair value by more than the companies' buy-back tolerance: buyers paid more than the "
                        + "register reckons it is worth." : cheap ? " Below fair value by more than the tolerance: sellers "
                        + "took less to get out." : "")));
        double bestBid = market.bestBid(company), bestAsk = market.bestAsk(company);
        strip.getChildren().add(miniFigure("BID / ASK", (Double.isNaN(bestBid) ? "none" : unitPrice(bestBid)) + " / "
                + (Double.isNaN(bestAsk) ? "none" : unitPrice(bestAsk)), "on the book now", Palette.TEXT_HEAD, null));
        strip.getChildren().add(miniFigure("LAST", market.hasTraded(company) ? unitPrice(shareBook.lastPrice()) : "none",
                market.hasTraded(company) ? "traded " + CityCalendar.format(shareBook.lastTradeMonth()) : "it has not traded yet",
                Palette.TEXT_HEAD, null));
        // ...and what it is (EM1): its money past a cushion at face, and its business on what it earns.
        boolean onRecord = register.valuedOnRecord(company);
        double spareShare = market.fairSpare(company);
        strip.getChildren().add(miniFigure("FAIR VALUE", unitPrice(fairValue), onRecord
                        ? unitPrice(spareShare) + " money + " + unitPrice(fairValue - spareShare) + " business"
                        : "on its prospects, in its first year",
                Palette.TEXT_HEAD, onRecord
                        ? String.format("Its till, dollars abroad and bonds at face, less %.0f months of its costs and its committed lab stake "
                                + "(%s held back). What remains, never below zero, plus its net income over the last year capitalised at %.0f%%: "
                                + "the world's rate plus the premium the world asks of a share here. Every holder trades on this.", Exchange.BUYBACK_CUSHION_MONTHS,
                                m(ui.game.getCompanyReserved(company)),
                                Equity.requiredReturn(DebtManager.WORLD_BASE_RATE) * 100)
                        : "Under a year on the record it is held on its prospects: its book, or its dividend capitalised, whichever is more."));
        strip.getChildren().add(miniFigure("RETURN", String.format("%.1f%%", unsigned0(market.expectedReturn(company, price) * 100, 1)),
                "a year at the price", Palette.TEXT_HEAD, "What it earns, and what its money earns, over a year, as a share of the "
                        + "price: what its holders weigh against the bank's deposit rate, the city's paper, the dollars abroad and the other shares."));
        strip.getChildren().add(miniFigure("YIELD", String.format("%.1f%%", unsigned0(market.yieldAt(register, company, price) * 100, 1)),
                "on the dividend it paid over the year", Palette.TEXT_HEAD, null));
        strip.getChildren().add(miniFigure("MARKET CAP", m(market.marketCap(register, company)), "at the quote",
                Palette.TEXT_HEAD, null));
        // The world's short, when there is one (EM2): how much of the company it is short of, who lends the shares, and the fee they are paid.
        double shortShares = market.shortShares(company);
        if (shortShares > 0) {
            double byCells = market.lentByCells(company) / shortShares, byFund = market.lentByFund(company) / shortShares;
            strip.getChildren().add(miniFigure("SHORT", String.format("%.1f%%", market.shortInterest(company) * 100),
                    "of the shares outstanding, lent by " + (byFund > 0 ? String.format("the households %.0f%% and the fund %.0f%%",
                            byCells * 100, byFund * 100) : "the households"), Palette.TEXT_HEAD,
                    String.format("The world has sold %,.0f shares it does not hold and owes them back; the households' cells and the city's fund "
                            + "lend them, and are paid a fee of %.2f%% a year on their value (more when the share is hard to borrow), "
                            + "and the dividend on them.", shortShares, market.lendingRateOf(company) * 100)));
        }
        strip.getChildren().add(miniFigure("TRADED", market.getVolume(company) > 0
                ? String.format("%,.0f", market.getVolume(company)) : "none", "shares this month", Palette.TEXT_HEAD, null));
        strip.getChildren().add(miniFigure("DIVIDEND", tightMoney(toDollars(paid)), "this month", Palette.TEXT_HEAD, null));
        strip.getChildren().add(miniFigure("BOOK", unitPrice(register.bookPerShare(company, bookEquity)),
                "a share is worth on the books", Palette.TEXT_HEAD, null));
        double retired = register.getBoughtBackThisMonth(company);
        if (retired > 0 && register.getShares(company) + retired > 0) {
            strip.getChildren().add(miniFigure("BOUGHT BACK", String.format("%.2f%%",
                    retired / (register.getShares(company) + retired) * 100), "of the company, retired this month",
                    Palette.TEXT_HEAD, null));
        }
        return strip;
    }

    /** The owners card's (i): its regime and payout policy, and what it has raised and paid since founding. */
    String ownersPolicy(int company) {
        Equity register = ui.game.getEquity();
        String regime = switch (register.getRegime(company)) {
            case NEW -> "new: every plan is part shares, no record yet";
            case GOOD -> "a good year: it raises ahead of its plans";
            case NORMAL -> "a normal year: it borrows for its plans";
            case BAD -> "a bad year: it does not go to the market";
        };
        // The bank's payout is its own capital rule since 0.7.8 (Bank, WHAT IT
        // DOES WITH ITS PROFIT), not the register's share of a profitable month.
        Bank lender = ui.game.getBank();
        // ...against everything it has lent too, since round 2 of 0.7.11
        // (Bank.leverageTarget()); and a sector's payout is after the
        // principal its month repaid (Equity.dividendDue()).
        String policy = company == Equity.BANK
                ? String.format("It holds capital to its own target, %.1f%% of its weighted book or %.1f%%"
                        + " of everything it has lent, whichever asks more, and is %s",
                        lender.capitalTarget() * 100, lender.leverageTarget() * 100, lender.payoutDecision())
                : String.format("It wants %.0f%% of its balance sheet as equity and pays out %.0f%% of what a"
                        + " month's profit leaves after the principal it repaid",
                        register.getTargetEquityShare(company) * 100, Equity.PAYOUT * 100);
        return String.format("%s. %s. Raised %s from the households and %s abroad since founding;"
                + " paid them %s and %s.",
                regime.substring(0, 1).toUpperCase() + regime.substring(1), policy,
                tightMoney(toDollars(register.getLifetimeRaisedHome(company))),
                tightMoney(toDollars(register.getLifetimeRaisedAbroad(company))),
                tightMoney(toDollars(register.getLifetimeDividendsHome(company))),
                tightMoney(toDollars(register.getLifetimeDividendsAbroad(company))));
    }

    /** One small figure in a strip: its name over it, a line under it, and an (i) when `info` is not null. */
    static VBox miniFigure(String name, String value, String under, String tone, String info) {
        // Kept (KP4): a figure of a strip is a scope keyed by its name, so one that comes and goes (SHORT, BOUGHT BACK) shifts no other.
        return Kept.scope("miniFigure:" + name, () -> {
            Label n = Kept.label(name);
            n.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
            Node top = n;
            if (info != null) {
                top = Kept.scope("titled", () -> {
                    HBox t = Kept.row(Palette.GAP_TIGHT, n, infoButton(info, false));
                    t.setAlignment(Pos.CENTER_LEFT);
                    return t;
                });
            }
            VBox cell = Kept.column(1, top, figure(value, Palette.SIZE_BODY + 3, tone));
            if (under != null) cell.getChildren().add(caption(under, Palette.TEXT_MUTED));
            cell.setMaxWidth(170);
            return cell;
        });
    }

    /** The order book's two sides, five levels each, as the old block's tables - in plain figures (B10). */
    VBox orderBook(OrderBook shareBook) {
        VBox box = Kept.column(6);
        for (OrderBook.Side side : OrderBook.Side.values()) {
            boolean bids = side == OrderBook.Side.BUY;
            List<OrderBook.Level> levels = shareBook.levels(side);
            // Kept (KP4): a side is a scope keyed by which it is, the words of an empty one and the table of one that stands each their own.
            if (levels.isEmpty()) {
                box.getChildren().add(Kept.scope(side + " empty", () -> statementLine(bids ? "Bids" : "Asks",
                        bids ? "nobody is bidding" : "nobody is selling", Palette.TEXT_MUTED)));
                continue;
            }
            box.getChildren().add(Kept.scope(side + " levels", () -> {
                javafx.scene.layout.GridPane t = grid(new double[] {130, 110, 70}, rightAfterFirst(3));
                gridHead(t, bids ? "bid, best first" : "ask, best first", "shares", "orders");
                int line = 1;
                for (OrderBook.Level level : levels) {
                    if (line > 5) break;
                    t.add(gridCell(unitPrice(level.price()), Palette.TEXT_BODY,
                            Palette.SIZE_CAPTION, false), 0, line);
                    t.add(gridCell(String.format("%,.0f", level.quantity()), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 1, line);
                    t.add(gridCell(String.valueOf(level.orders()), Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 2, line);
                    line++;
                }
                return t;
            }));
        }
        return box;
    }

    /**
     * Who owns a company, for the Bank's Owners page: the owners card, in its
     * statement column (0.7.30, D11; the block of statement lines this drew
     * until then is the card's now).
     */
    void ownersBlock(VBox column, int company, double bookEquity, double netIncome) {
        VBox c = ownersCard(company, bookEquity, netIncome, false);
        if (c == null) return;
        column.getChildren().add(statementHead("Its owners"));
        column.getChildren().add(c);
    }

    /**
     * One company's share price over the city's life: the quote (the last
     * trade until EM2, the desk's quote until 0.7.12 round 2) against what the register says a
     * share is worth, both per founding share - the trend chart, with its
     * note behind an (i) (0.7.30). Null with nothing recorded.
     */
    Node sharePriceChart(int company) {
        HistorySave h = ui.game.getHistorySave();
        String name = Equity.COMPANIES[company];
        double[] price = h.aligned(HistorySave.priceKey(name));
        double[] worth = h.aligned(HistorySave.valueKey(name));
        boolean any = false;
        for (double v : price) if (!Double.isNaN(v)) { any = true; break; }
        if (!any) return null;
        double factor = ui.game.getExchange().getSplitFactor(company);
        String note = "Per founding share: a split moves every holder's count and the price "
                + "together, so the line does not"
                + (Math.abs(factor - 1) > 1e-9
                        ? String.format(" — one founding share is %s shares today.",
                                factor >= 1 ? String.format("%,.0f", factor) : String.format("%.4f", factor))
                        : ".")
                + " Where the quote sits above what the register reckons, buyers bid more "
                + "than it is worth; below, sellers would take less to get out.";
        // The business area's violet (0.7.23; it was the money blue), the
        // register's reckoning in the grey a reference line is drawn in.
        VBox chart = trendChart(h.getMonth(),
                new String[] {"The quote", "What the register reckons"},
                new double[][] {price, worth},
                new String[] {Palette.BUSINESS, Palette.RAMP_REST});
        VBox box = Kept.column(4, head("WHAT A SHARE HAS BEEN WORTH", note, null), chart);
        box.setMinWidth(StatementView.narrow() ? 0 : STATEMENT - 40);
        box.setMaxWidth(StatementView.narrow() ? PanelPieces.CARD_WIDE : STATEMENT);
        return box;
    }

    /* =====================================================================
       CASH AND CREDIT (0.7.30; UX21): THE BRIDGE ITS PICTURE DRAWS, AND WHAT
       ITS BORROWING COSTS

       The cash bridge's steps and tooltips (cashSteps, the cash card of the
       books' Picture), then whether it can carry what it owes, its rate in
       parts, its leverage on a scale to the default point, what it owes by
       kind and when it falls due, and every credit line in a grid: the
       Statement view's notes.
       ===================================================================== */

    /** The bridge's steps: the cash flow statement's three sections, each with its three biggest items as its tooltip, and NOT ACCOUNTED FOR when there is any. */
    static List<Step> cashSteps(SectorStatements.Table cash) {
        String[][] sections = {
                { "From trading", SectorStatements.OPERATING_HEAD, SectorStatements.FROM_OPERATING },
                { "Investing", SectorStatements.INVESTING_HEAD, SectorStatements.FROM_INVESTING },
                { "Financing", SectorStatements.FINANCING_HEAD, SectorStatements.FROM_FINANCING } };
        List<Step> steps = new ArrayList<>();
        for (String[] s : sections) {
            double v = cash.now(s[2]);
            if (Math.abs(v) < Money.foldAt(.0005)) continue;
            steps.add(Step.of(s[0], v, v >= 0 ? Palette.REVENUE_RAMP[2] : Palette.SPENDING_RAMP[2])
                    .tip(biggest(cash, s[1], s[2])));
        }
        SectorStatements.Row gap = cash.row(SectorStatements.UNEXPLAINED);
        if (gap != null && Math.abs(gap.now()) >= Money.foldAt(SectorStatements.NOTICE)) {
            steps.add(Step.of("Not accounted for", gap.now(), Palette.WARN));
        }
        return steps;
    }

    /** A section's three biggest lines this month, in words: "Profit for the month +$1.2M\nIts suppliers' credit, net −$310k". */
    static String biggest(SectorStatements.Table t, String head, String total) {
        List<SectorStatements.Row> lines = new ArrayList<>();
        boolean in = false;
        for (SectorStatements.Row r : t.rows()) {
            if (r.id().equals(head)) { in = true; continue; }
            if (r.id().equals(total)) break;
            if (in && r.kind() == SectorStatements.Kind.LINE && Math.abs(r.now()) >= Money.foldAt(.0005)) lines.add(r);
        }
        lines.sort((a, b) -> Double.compare(Math.abs(b.now()), Math.abs(a.now())));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(3, lines.size()); i++) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(lines.get(i).label()).append("  ").append(lines.get(i).now() >= 0 ? "+" : "−")
                    .append(m(Math.abs(lines.get(i).now())));
        }
        return sb.toString();
    }

    /**
     * CAN IT CARRY WHAT IT OWES (the Cash & debt summary): interest cover on
     * the statement's operating profit (D10), its debt over a year of what
     * its trading brings in, and whether it can borrow at all.
     */
    VBox carryCard(Sector sector, SectorStatements.Table inc, SectorStatements.Table cash, SectorBooks.SectorMonth now) {
        BusinessDebtManager credit = ui.game.getEconomyManager().getBusinessDebtManager();
        double cover = SectorStatements.interestCover(inc);
        double years = SectorStatements.debtYears(cash, now);
        boolean blocked = credit.isBorrowingBlocked(sector.key());
        return ratioColumn("CAN IT CARRY WHAT IT OWES",
                ratio("Interest cover", timesWords(cover), !Double.isFinite(cover) ? Palette.TEXT_LABEL
                                : cover < 1.5 ? Palette.BAD : cover < 3 ? Palette.WARN : Palette.GOOD,
                        "How many times over its operating profit covers its finance costs; a dash when it pays none."),
                ratio("Its debt, in years of trading cash", Double.isFinite(years) ? String.format("%.1f", years)
                                : now.bondsPayable() > 0 ? "never" : "—",
                        !Double.isFinite(years) && now.bondsPayable() > 0 ? Palette.WARN : Palette.TEXT_LABEL,
                        "What it owes over twelve months of what its trading brought in this month: how long it would take "
                        + "to repay at this pace, borrowing nothing more. \"Never\" when its trading brought nothing in."),
                ratio("Can it borrow", blocked ? "no — " + credit.getBlockedMonths(sector.key()) + " months" : "yes",
                        blocked ? Palette.BAD : Palette.GOOD,
                        blocked ? "It went under, and no lender will write it a loan until the ban runs out."
                                : "No ban: at its own rate, within the bank's limits."));
    }

    /** WHEN IT FALLS DUE (R2), under what it owes by kind: within a year, in one to five, after five - the city debt's ladder colours; or not counted yet. */
    List<Node> whenDue(Sector sector) {
        SectorBooks.Debt d = ui.game.getSectorBooks().debt(sector.key());
        List<Node> out = new ArrayList<>();
        String info = "What its loans, bonds and mortgages ask at the settles ahead, by when: a loan whole in its last "
                + "month, a mortgage's principal as its payments run it down, a bond at its maturity. A mortgage term "
                + "that ends is counted renewed, as its lender renews it while it lends.";
        if (d == null || d.owed() == null) {
            out.add(head("WHEN IT FALLS DUE", info, null));
            out.add(caption("Not counted yet: a month has to run after a load.", Palette.TEXT_MUTED));
            return out;
        }
        double owed = d.owedTotal(), year = d.withinYearTotal(), five = d.withinFiveTotal();
        if (!(owed > 0)) return out;
        double[] parts = { year, five - year, owed - five };
        String[] names = { "within a year", "in one to five", "after five years" };
        List<Segment> bar = new ArrayList<>();
        List<HBox> keyParts = new ArrayList<>();
        for (int i = 0; i < parts.length; i++) {
            if (!(parts[i] > 0)) continue;
            bar.add(new Segment(parts[i], Palette.LADDER[i], false, null, null, names[i] + "  " + m(parts[i]), null));
            final int at = i;
            keyParts.add(Kept.scope("due:" + names[i], () -> keyPart(Palette.LADDER[at], names[at], m(parts[at]))));
        }
        out.add(head("WHEN IT FALLS DUE", info, figure(m(year), Palette.SIZE_BODY + 3, Palette.TEXT_HEAD)));
        out.add(segmentBar(bar, 0, List.of(), 0, 10));
        out.add(key(keyParts));
        return out;
    }

    /** A figure at a bridge's end: its name over it. */
    static VBox endFigure(String name, String value, String tone) {
        // Kept (KP4): a scope of its own, keyed by its name (the bridge has two).
        return Kept.scope("endFigure:" + name, () -> {
            Label n = Kept.label(name);
            n.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
            VBox v = Kept.column(2, n, figure(value, Palette.SIZE_LEAD, tone));
            v.setAlignment(Pos.CENTER);
            v.setMinWidth(Region.USE_PREF_SIZE);
            return v;
        });
    }

    /** The spread paragraph, behind the rate bar's (i) (the old page's note under "It pays"). */
    String spreadInfo(String key) {
        BusinessDebtManager credit = ui.game.getEconomyManager().getBusinessDebtManager();
        // Its parts as the rate was struck, as the bar draws them (0.7.38); today's for a sector not priced yet.
        BusinessDebtManager.QuoteParts q = credit.quoteParts(key);
        double risk = q != null ? q.risk() : credit.getRiskSpread(key);
        double record = q != null ? q.record() : credit.getRecordSurcharge(key), spread = credit.getSpread(key);
        double conc = q != null ? q.concentration() : credit.getConcentrationCharge(key);
        return String.format(
                "The bank's prime is %.2f%%, so this sector is paying %.2f points "
                + (spread < 0 ? "under" : "over") + ": its own expected loss, %.2f points - %s of its firms default a year "
                + "at its leverage over its last quarter, %.2f, and the bank loses %.0f%% of what they owe, less the %.1f%% "
                + "prime already carries%s%s. A new loan is priced at the leverage it would leave it "
                + "at, the building it buys counted, not at this one.",
                credit.getPrimeRate() * 100,
                unsigned0(Math.abs(spread) * 100, 2),
                risk * 100,
                BankScreen.defaultShare(credit.getQuarterDefaultRate(key)),
                credit.getQuarterLeverage(key),
                BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT * 100, Bank.BASE_LOSS_RATE * 100,
                record > 0 ? String.format(" - and %.2f points for its record", record * 100) : "",
                conc > 0 ? String.format(" - and %.2f points for the concentration of the "
                        + "bank's book in it", conc * 100)
                : conc < 0 ? String.format(" - less %.2f points because the bank's book is "
                        + "light in it", -conc * 100) : "");
    }

    /**
     * Beside the reconciliation: its rate in parts - prime, its own risk, its
     * record, the book's concentration (BusinessDebtManager's pricing); its
     * leverage on a scale to the default point, with the bank's watch line
     * and owing what it owns marked; and what it owes by kind.
     */
    VBox creditPictures(Sector sector, SectorBooks.SectorMonth now) {
        BusinessDebtManager credit = ui.game.getEconomyManager().getBusinessDebtManager();
        String key = sector.key();

        // The rate.
        // What NEW borrowing costs it today, and the parts it was struck from (0.7.38:
        // BusinessDebtManager.quoteParts(), as the Bank's ladder draws them) - today's reads
        // only for a sector not priced yet: the books' month rate is OWES's.
        BusinessDebtManager.QuoteParts q = credit.quoteParts(key);
        double prime = q != null ? q.prime() : credit.getPrimeRate();
        double risk = q != null ? q.risk() : credit.getRiskSpread(key);
        double record = q != null ? q.record() : credit.getRecordSurcharge(key);
        double conc = q != null ? q.concentration() : credit.getConcentrationCharge(key);
        double rate = credit.getRate(key);
        List<Segment> parts = new ArrayList<>();
        parts.add(new Segment(prime, Palette.MONEY, false, null, null, String.format("the bank's prime  %.2f%%", prime * 100), null));
        if (risk > 0) parts.add(new Segment(risk, Palette.MONEY_LIGHT, false, null, null, String.format("its own risk  %.2f points", risk * 100), null));
        if (record > 0) parts.add(new Segment(record, Palette.RAMP_REST, false, null, null, String.format("its record  %.2f points", record * 100), null));
        if (conc > 0) parts.add(new Segment(conc, Palette.TEXT_SPENT, false, null, null, String.format("the book's concentration  %.2f points", conc * 100), null));
        double sum = prime + Math.max(0, risk) + Math.max(0, record) + Math.max(0, conc);
        // A concentration charge can be a discount (a sector the book is light in): then the
        // rate does not end where the bar does, and a white mark says where. (Until 0.7.38 its
        // own risk here was the curve as the statements read now, which a month after the rate
        // was struck parted from it - the Bank tab's B4.)
        List<Tick> at = Math.abs(rate - sum) > 1e-9 ? List.of(new Tick(rate, Palette.TEXT_HEAD, 2, null,
                conc < 0 ? String.format("it pays %.2f%%, after the book's concentration takes %.2f points off", rate * 100, -conc * 100)
                        : String.format("new borrowing costs it %.2f%% today", rate * 100))) : List.of();
        SegmentBar rateBar = segmentBar(parts, Math.max(sum, rate), at, 0, 10);
        Label rateFigure = figure(String.format("%.2f%% a year", unsigned0(rate * 100, 2)), Palette.SIZE_BODY + 3,
                rate > prime * 2 ? Palette.BAD : rate > prime * 1.4 ? Palette.WARN : Palette.GOOD);
        String rateWords = String.format("prime %.2f%% + its risk %.2f", prime * 100, unsigned0(risk * 100, 2))
                + (record > 0 ? String.format(" + its record %.2f", record * 100) : "")
                + (conc > 0 ? String.format(" + concentration %.2f", conc * 100)
                   : conc < 0 ? String.format(" − concentration %.2f", -conc * 100) : "") + " points";

        // The leverage, to the default point.
        double lev = credit.getLeverage(key);
        String levTone = lev >= BusinessDebtManager.INSOLVENCY_TRIGGER ? Palette.BAD
                : lev > Bank.SECTOR_WATCH_LEVERAGE ? Palette.WARN : Palette.GOOD;
        SegmentBar levBar = segmentBar(List.of(Segment.of(Math.min(Math.max(0, lev), BusinessDebtManager.INSOLVENCY_TRIGGER), levTone)),
                BusinessDebtManager.INSOLVENCY_TRIGGER, List.of(
                        new Tick(Bank.SECTOR_WATCH_LEVERAGE, Palette.TEXT_LABEL, 2, null, WATCHED),
                        new Tick(1.0, Palette.TEXT_LABEL, 2, null, OWES_ALL)),
                0, 8);
        // The two marks named on a line under the bar (UX10): their words stood over the marks, and the one ran over the other.
        javafx.scene.layout.FlowPane levMarks = Kept.scope("marks", () -> flowOf(14,
                caption(String.format("▏ past %.2f the bank watches it", Bank.SECTOR_WATCH_LEVERAGE), Palette.TEXT_MUTED),
                caption("▏ at 1.00 it owes all it owns", Palette.TEXT_MUTED)));

        // What it owes, by kind.
        double loans = credit.getTermLoanPrincipal(key), bonds = credit.getBondPrincipal(key);
        double mortgages = credit.getMortgagePrincipal(key), interim = credit.getInterimPrincipal(key);
        List<Segment> mix = new ArrayList<>();
        List<HBox> mixKey = new ArrayList<>();
        // ...and its suppliers (0.7.44's trade credit, here since 0.7.45), in the balance sheet's colour for them.
        String[] mixNames = { "bank loans", "bonds", "mortgages", "interim financing", "suppliers" };
        String[] mixColours = { Palette.LADDER[0], Palette.LADDER[1], Palette.LADDER[2], Palette.RAMP_REST, Palette.MONEY_LIGHT };
        double[] mixFigures = { loans, bonds, mortgages, interim, now.tradePayables() };
        for (int i = 0; i < mixFigures.length; i++) {
            if (!(mixFigures[i] > 0)) continue;
            mix.add(new Segment(mixFigures[i], mixColours[i], false, null, null, mixNames[i] + "  " + m(mixFigures[i]), null));
            final int kind = i;
            mixKey.add(Kept.scope("owes:" + mixNames[i], () -> keyPart(mixColours[kind], mixNames[kind], m(mixFigures[kind]))));
        }
        BusinessDebtManager.Plan plan = credit.getShortfallPlan(key);
        String mixInfo = "It takes the cheaper of the two: the bank's rate with its fee over the loan's term, or the "
                + "coupon the bond book would sell at with its issuing costs over the bond's ten years - and never more, "
                + "together, than the bank would lend. When its firms default, its bank loans get back more of what they "
                + "are owed than its bonds do; interim financing, lent after a default for the bills it could not pay, "
                + "ranks ahead of both."
                + (plan != null ? "\n\nIts last month's borrowing to cover its cash"
                        + Game.financingWords(plan).replaceFirst(" - ", ": ") + "." : "")
                + (now.tradePayables() > 0 ? "\n\nIts suppliers wait a month for the stock they let it have: what it owes"
                        + " them is beside its borrowing, at no interest, and paid out of the sale that stock goes to." : "");

        VBox c = ratioColumn(320, 360, "WHAT ITS BORROWING COSTS",
                head("NEW BORROWING COSTS", spreadInfo(key), rateFigure), rateBar, caption(rateWords, Palette.TEXT_MUTED),
                head("LEVERAGE", "What it owes over what it owns, to the default point at "
                        + String.format("%.2f", BusinessDebtManager.INSOLVENCY_TRIGGER) + " - past it the bank lends it "
                        + "nothing until it is under. The bar is its leverage now; its rate is priced off its last "
                        + "quarter's.", figure(String.format("%.2f", unsigned0(lev, 2)), Palette.SIZE_BODY + 3, levTone)),
                levBar, levMarks,
                head("WHAT IT OWES, BY KIND", mixInfo, figure(m(now.tradePayables() > 0 ? now.totalLiabilities()
                        : credit.getPrincipal(key)), Palette.SIZE_BODY + 3, Palette.TEXT_HEAD)),
                Kept.scope("mix", () -> mix.isEmpty() ? caption("it owes nothing", Palette.TEXT_MUTED) : segmentBar(mix, 0, List.of(), 0, 10)),
                mix.isEmpty() ? null : Kept.scope("mix key", () -> key(mixKey)));
        return c;
    }

    /** What the gauge's two marks are. */
    private static final String WATCHED = "Past this the bank watches the sector's loans.", OWES_ALL = "Leverage 1: it owes what it owns.";

    /** Every credit line the page had, as lines for the fact grid - its paragraphs as the notes under them (the grid's (i)s). */
    List<Sector.Line> creditLines(Sector sector, SectorBooks.SectorMonth now) {
        BusinessDebtManager credit = ui.game.getEconomyManager().getBusinessDebtManager();
        String key = sector.key();
        List<Sector.Line> l = new ArrayList<>();
        Sector.Line.Tone none = Sector.Line.Tone.NONE;
        l.add(Sector.Line.head("Its rate and what it owes"));
        double rate = credit.getRate(key);
        l.add(Sector.Line.of("New borrowing costs it", String.format("%.2f%% a year", unsigned0(rate * 100, 2)),
                rate > credit.getPrimeRate() * 2 ? Sector.Line.Tone.BAD
                        : rate > credit.getPrimeRate() * 1.4 ? Sector.Line.Tone.WARN : Sector.Line.Tone.GOOD));
        if (Math.abs(rate - now.rate()) >= .00005) {
            l.add(Sector.Line.of("...the month's books struck it at", String.format("%.2f%% a year", unsigned0(now.rate() * 100, 2))));
        }
        l.add(Sector.Line.note(spreadInfo(key)));
        l.add(Sector.Line.of("Leverage", String.format("%.2f", unsigned0(now.leverage(), 2)),
                now.leverage() > .7 ? Sector.Line.Tone.BAD : now.leverage() > .5 ? Sector.Line.Tone.WARN : Sector.Line.Tone.GOOD));
        l.add(Sector.Line.of("Principal outstanding", tightMoney(toDollars(credit.getPrincipal(key)))));
        l.add(Sector.Line.of("Loans running", String.valueOf(credit.getLoanCount(key))));
        /*
         * INTERIM FINANCING (0.7.12, round 5): what the bank lent it after a
         * default for the bills the month left unpaid, ranked ahead of all
         * its other debt.
         */
        double interim = credit.getInterimPrincipal(key);
        if (interim > 0) {
            int n = credit.getInterimCount(key);
            l.add(Sector.Line.of("...of it, interim financing",
                    tightMoney(toDollars(interim)) + String.format("   %d loan%s, ranked first", n, n == 1 ? "" : "s"),
                    Sector.Line.Tone.WARN));
        }
        l.add(Sector.Line.of("Interest this month", tightMoney(toDollars(credit.getMonthlyInterest(key))), none));
        // A sector is many firms (0.7.8): the share of them that default a
        // year at its leverage, the curve the bank writes the month's slice
        // off and sets its allowance aside by.
        if (credit.getPrincipal(key) > 0) {
            l.add(Sector.Line.of("Its firms that default a year", BankScreen.defaultShare(credit.getDefaultRate(key)),
                    credit.getLeverage(key) >= BusinessDebtManager.INSOLVENCY_TRIGGER ? Sector.Line.Tone.BAD
                            : credit.getLeverage(key) > Bank.SECTOR_WATCH_LEVERAGE ? Sector.Line.Tone.WARN : none));
        }
        /*
         * ITS BANK LOANS AND ITS BONDS (0.7.12), each at what it costs. The
         * screens say "bank loans" for what Jerus calls notes, because the
         * city's own short paper is already called a note (CorporateBond).
         */
        BondMarket market = ui.game.getBondMarket();
        double bonds = credit.getBondPrincipal(key), loans = credit.getLoanPrincipal(key);
        if (bonds > 0 || market.getLifeIssues() > 0) {
            l.add(Sector.Line.head("Its bank loans and its bonds"));
            l.add(Sector.Line.of("Bank loans", tightMoney(toDollars(loans))
                    + (loans > 0 ? String.format("   at %.2f%% on average", credit.getLoanInterest(key) * 12 / loans * 100) : "")));
            l.add(Sector.Line.of("Bonds", tightMoney(toDollars(bonds))
                    + (bonds > 0 ? String.format("   at %.2f%% on average", market.averageCoupon(key) * 100) : "")));
            if (loans + bonds > 0) {
                l.add(Sector.Line.of("...its debt in bonds", String.format("%.0f%%", bonds / (loans + bonds) * 100)));
            }
        }
        if (market.faceHeldBy(key) > 0) {
            l.add(Sector.Line.of("Other businesses' bonds it holds", tightMoney(toDollars(market.faceHeldBy(key)))));
        }
        /*
         * ITS INSURED MORTGAGES (0.7.11), beside its other debt: the
         * landlords buy their buildings on them. Shown for any sector that
         * owes one, and always for the landlords, who say what a new one
         * would cost.
         */
        int mortgages = credit.getMortgageCount(key);
        if (mortgages > 0 || sector == ui.game.getSectors().realEstate()) {
            l.add(Sector.Line.head("Its insured mortgages"));
            if (mortgages == 0) {
                l.add(Sector.Line.of("None yet", String.format("%.2f%% a year", credit.getInsuredMortgageRate() * 100)));
                l.add(Sector.Line.note(String.format("Its next building would be financed at %.2f%% a year, fixed for %d years.",
                        credit.getInsuredMortgageRate() * 100, Mortgage.MORTGAGE_TERM_MONTHS / 12)));
            } else {
                l.add(Sector.Line.of(String.format("Owed on %d mortgage%s", mortgages, mortgages == 1 ? "" : "s"),
                        tightMoney(toDollars(credit.getMortgagePrincipal(key)))));
                l.add(Sector.Line.note(String.format(
                        "Insured by the city. The rate is fixed for %d years and renews at the day's; the "
                        + "payment pays it off over %d. Only the interest is a cost on its statement - the "
                        + "principal is money it owes going back.", Mortgage.MORTGAGE_TERM_MONTHS / 12,
                        Mortgage.MORTGAGE_AMORTIZATION_MONTHS / 12)));
                l.add(Sector.Line.of("...its other debt",
                        tightMoney(toDollars(credit.getPrincipal(key) - credit.getMortgagePrincipal(key)))));
                l.add(Sector.Line.of("At", String.format("%.2f%% a year, on average", credit.getMortgageRate(key) * 100)));
                l.add(Sector.Line.of("The monthly payment", tightMoney(toDollars(credit.getMortgagePayment(key)))));
                l.add(Sector.Line.of("Principal repaid this month",
                        tightMoney(toDollars(credit.getMortgageRepaidThisMonth(key)))));
                int next = credit.getNextRenewalMonth(key);
                l.add(Sector.Line.of("Next renewal", next < 0 ? "none"
                        : CityCalendar.format(next) + " (" + CityCalendar.until(ui.game.getMonth(), next) + ")"));
            }
        }
        // Its firms default a few at a time, so there is a figure wherever it
        // owes much; a total under a dollar is the curve's far tail.
        if (credit.getWrittenOffTotal(key) >= Money.foldAt(.001) || credit.getRestructureCount(key) > 0) {
            l.add(Sector.Line.head("What its lenders have lost"));
            l.add(Sector.Line.of("Written off this month", tightMoney(toDollars(now.writtenOff())),
                    credit.defaultsAreNews(key) ? Sector.Line.Tone.BAD : none));
            l.add(Sector.Line.note(String.format(
                    "Its firms default a few at a time as its leverage rises; the bank loses "
                    + "%.0f%% of what they owed it and their bondholders %.0f%%, and they keep their "
                    + "plant. Going under whole is having nothing left, or no lender willing to carry it past a "
                    + "default - most of what it owed is written off and it is shut out for a while.",
                    BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT * 100, BusinessDebtManager.BOND_LOSS_GIVEN_DEFAULT * 100)));
            l.add(Sector.Line.of("Written off in all", tightMoney(toDollars(credit.getWrittenOffTotal(key)))));
            // ...of which the city's insurance paid the bank the insured part (0.7.11).
            if (credit.getInsuredWrittenOffTotal(key) > 0) {
                l.add(Sector.Line.of("...of it off insured mortgages, which the city paid",
                        tightMoney(toDollars(credit.getInsuredWrittenOffTotal(key)))));
            }
            // ...of which its bondholders lost (0.7.12): each class at its own
            // recovery since round 2 (BusinessDebtManager, RECOVERIES BY INSTRUMENT).
            if (credit.getBondWrittenOffTotal(key) > 0) {
                l.add(Sector.Line.of("...and its bondholders lost, in all",
                        tightMoney(toDollars(credit.getBondWrittenOffTotal(key)))));
            }
            l.add(Sector.Line.of("Times it went under whole", String.valueOf(credit.getRestructureCount(key))));
        }
        return l;
    }

    /* =====================================================================
       STATEMENT VIEWS (0.7.74): A SUMMARY AND A STATEMENT

       Jerus, 2026-10-07: "both a summarized and a detailed actual statement
       ... only focusing on the income statement, balance sheet, cash and
       debt, and investor". One switch at the right of the page strip,
       Summary | Statement, on every page but Operations (D1: one choice for
       every business, and for the Bank tab's Profit and Balance sheet, kept
       while the game runs and never saved). The Statement view draws
       SectorStatements' tables through StatementView - each in its
       business's format (Sector.statementFormat()), every note opening in
       place, the ratios beside - and on Investors the investor report. The
       project's spec-sector-statements.md is the design; this is its batch 1.
       ===================================================================== */

    /** Whether the pages draw the formal statement rather than the summary (D1): kept while the game runs, never saved; the Bank tab's two statements read it too. */
    boolean statementView = false;

    /** The switch's first word on the page open: Picture on The books (UX21: its other view is the Sankey and the sheet, UX22's word for the bank's Its books), Summary on Investors. */
    String viewFirst() {
        return BOOKS.equals(sectorPage) ? StatementView.PICTURE : StatementView.SUMMARY;
    }

    /** The Statement view's change and common-size columns, each on or off from its toolbar, on every statement at once. */
    boolean showChange = true, showShare = true;

    /** Each statement's key in a business's open set: an open note on one is "income:note:5" in linesOpen(). */
    static final String INCOME = "income", SHEET = "sheet", EQUITY = "equity", CASH = "cash";

    /** Note 6, and the equity statement's outside line: what the outside lines are (F1). */
    static final String OUTSIDE_INFO = "Money that reached its books outside its trading: the city's subsidy and the "
            + "arrears it paid, the bank's interest on its till, the coupons on the bonds it holds, "
            + "an overdraft forgiven, loans and bonds its lenders wrote off, and a theft. Each moved its "
            + "equity and reached no statement until this one, so none of it is taxed or in what its dividend is struck "
            + "on. (The interest its money abroad earns is not here since HD1: it is a line above the profit, kept abroad.) What its borrowing cost it up front - the bank's fee, a mortgage's insurance premium, a bond's issuing "
            + "costs - was here until 0.7.102; it is a cost above the profit now, a month's share over each debt's life, "
            + "and deducted from its tax, and is here only for a month from an older save.";

    /** Share capital's line and note, when a save from before 0.7.75 was loaded (R3). */
    static final String DERIVED_INFO = "Derived when the city was loaded: its save was made before share capital was "
            + "kept, so this is what its shareholders have subscribed since its founding, at home and abroad, less what "
            + "its buybacks have paid since the load. Its founders' book and its buybacks before the load are not known; "
            + "they sit in what it kept.";

    /** Share capital's line and note (R3). */
    static final String CAPITAL_INFO = "What its owners put in: the book its founders' shares were issued against, and "
            + "every share it has sold since, at home and abroad - less all it paid to buy its own shares back, as the "
            + "bank keeps its paid-in.";

    /** Note 7: the stock. */
    static final String STOCK_WORDS = "Stock is held at what it would fetch today, so a price collapse shrinks this "
            + "business's balance sheet without anything being sold, and a rise lifts it.";

    /** Note 11 (ET3, spec-earth2-terrain 5.3): its land by the ground it stands on. */
    static final String LAND_WORDS = "Its land at today's prices, by the ground it stands on: a share of the city's flat "
            + "and foothill for its buildings and of its steep ground for its works.";

    /**
     * Note 11's rows for the screen: SectorStatements.landNote()'s, each labelled with its square kilometres and its
     * price a square metre (LandClassView.landNoteLabel()); the value is the statement's own column.
     */
    List<SectorStatements.Row> landNoteRows(List<SectorStatements.Row> rows) {
        String mark = ui.game.getCurrency().symbol();
        List<SectorStatements.Row> out = new ArrayList<>();
        for (SectorStatements.Row r : rows) {
            out.add(new SectorStatements.Row(r.id(), LandClassView.landNoteLabel(r, mark), r.kind(), r.now(), r.then(), r.note(),
                    r.showFrom(), r.parts()));
        }
        return out;
    }

    /** Note 9: what it holds abroad. */
    static final String ABROAD_WORDS = "What it has sent abroad for the world's rate, in the city's money at the rate it "
            + "was last valued at, with the interest it earned there rolled in. It comes home before the business "
            + "borrows a cent.";

    /** What falls due within a year (R2), behind its line's and its card's (i). */
    static final String DUE_WORDS = "What its loans, bonds and mortgages ask at the twelve settles ahead: a loan whole in "
            + "its last month, a mortgage's principal as its payments run it down, a bond at its maturity. A mortgage "
            + "term that ends is counted renewed, as its lender renews it while it lends.";

    /** The month after a load, R2's line. */
    static final String NOT_SPLIT_WORDS = "When it falls due is counted at the next month's books: a load keeps the debt, "
            + "not its split.";

    /** The switch picked: this page in the other view, at its top. */
    void pickView(boolean statement) {
        statementView = statement;
        ui.innerScrollAt.remove("showSectorMenu:body");
        showSectorMenu();
    }

    /** One business's income statement this month, its finance note from R1. */
    SectorStatements.Table incomeTable(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        return SectorStatements.income(sector.statementFormat(), now, then, ui.game.getSectorBooks().debt(sector.key()));
    }

    /** ...and its sheet, its debt by when it falls due from R2. */
    SectorStatements.Table sheetTable(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        SectorBooks books = ui.game.getSectorBooks();
        return SectorStatements.sheet(now, then, books.debt(sector.key()), books.debtBefore(sector.key()));
    }

    /** A statement's columns as the toolbar left them; `shareWord` null for one with no common size. */
    StatementView.Columns columns(String shareWord) {
        // In the panel (UX10) this month's and last month's alone: the change and the share are the wide statement's.
        boolean narrow = StatementView.narrow();
        return new StatementView.Columns(true, showChange && !narrow, showShare && !narrow, shareWord);
    }

    /** A statement's toolbar: its two columns, and its notes opened and closed together (none without notes). */
    HBox toolbar(SectorStatements.Table t, String table, StatementView.Columns c, java.util.Set<String> open,
                 java.util.function.IntFunction<Node> notes) {
        boolean narrow = StatementView.narrow();
        return StatementView.toolbar(c, narrow ? null : () -> { showChange = !showChange; ui.redraw(); },
                narrow || c.shareWord() == null ? null : () -> { showShare = !showShare; ui.redraw(); },
                notes == null ? null : () -> { StatementView.openAll(t, table, open, notes); ui.redraw(); },
                notes == null ? null : () -> { StatementView.closeAll(table, open); ui.redraw(); });
    }

    /** "For the month of January 2200". */
    static String period(SectorBooks.SectorMonth now) { return "For the month of " + CityCalendar.format(now.month()); }

    /** "As January 2200 closed". */
    static String asAt(SectorBooks.SectorMonth now) { return "As " + CityCalendar.format(now.month()) + " closed"; }

    /* ------------------------------ Income ------------------------------ */

    /** What each note of a business's income statement opens on, by its number (null for a number it has none). */
    java.util.function.IntFunction<Node> incomeNotes(Sector sector, SectorStatements.Table t, Formats.Unit unit) {
        return n -> switch (n) {
            case 1 -> revenueDetail(sector);
            case 2 -> salesTaxDetail(sector);
            case 3 -> inputsDetail(sector);
            case 4 -> wagesDetail(sector);
            case SectorStatements.FINANCE_NOTE -> t.note(n).isEmpty()
                    ? StatementView.noteSentence("By instrument it is counted at the next month's books: a load keeps the "
                            + "line, not its parts.")
                    : StatementView.noteRows(t.note(n), unit, "Each kind's interest as the month's bill was struck: the "
                            + "bank's loans and its interim financing at their rates, the bonds at their coupons, the "
                            + "mortgages at theirs.");
            case SectorStatements.OUTSIDE_NOTE -> StatementView.noteSentence(OUTSIDE_INFO);
            default -> null;
        };
    }

    /** An income statement row's (i), by id. */
    static String incomeInfo(String id, SectorBooks.SectorMonth now) {
        return switch (id) {
            case SectorStatements.OPERATING -> OPERATING_INFO + " The model's own operating income, before the property "
                    + "tax and the sales tax, is " + m(now.operatingIncome()) + ".";
            case SectorStatements.SALES_TAX -> now.salesTaxPaid() < 0 ? REFUND_INFO : "The sales tax it charged on what "
                    + "it sold here, less the credit for what its suppliers had already remitted: under its revenue, "
                    + "because revenue is booked net of it.";
            case SectorStatements.PROPERTY_TAX -> "The tax on the ground it stands on and its buildings: a cost of "
                    + "operating, above its operating profit.";
            case SectorStatements.PRE_TAX -> "The model's own profit before tax, to the cent.";
            case SectorStatements.PROFIT -> "What it kept from trading: the business tax, the dividend and the rule that "
                    + "sells buildings after six losing months are all struck on this.";
            case SectorStatements.RESULT -> "Its profit and what reached it outside its trading: what its equity grew by "
                    + "before its owners and the revaluation.";
            default -> null;
        };
    }

    /* --------------------------- Balance sheet --------------------------- */

    /** The equity statement's columns (R3). */
    static final String[] EQUITY_HEADS = { "share capital", "kept, revalued", "total" };

    /** The equity statement's remainder's (i). */
    static final String REVALUED_INFO = "Whatever else moved its equity, worked out as what is left: a building bought "
            + "for more or less than the sheet carries it at, a bond bought off its face, stock bought at one price and "
            + "on the sheet at another.";

    /** An equity statement row's (i), by id: R6's four parts, the founders' shares and the rest. */
    static String equityInfo(String id, SectorBooks.SectorMonth now) {
        return switch (id) {
            case SectorStatements.EQ_START, SectorStatements.EQ_END -> now.paidInDerived() ? DERIVED_INFO : null;
            case SectorStatements.EQ_FOUNDED -> "Its first shares, issued to the city's households against the book it "
                    + "already had: what it had kept becomes share capital, and no cash moves.";
            case SectorStatements.EQ_BOUGHT -> "All of what it paid for its own shares, off its share capital - as the "
                    + "bank takes a buyback off its paid-in.";
            case SectorStatements.EQ_STOCK -> "The stock it began the month with, at this month's prices less last "
                    + "month's: stock is held at what it would fetch today.";
            case SectorStatements.EQ_LAND -> "The ground it held at last month's sheet, at this month's price a square "
                    + "foot less last month's.";
            case SectorStatements.EQ_BUILDINGS -> "The construction materials in the buildings it had at last month's "
                    + "sheet, at this month's price a unit less last month's: its buildings are carried at what they "
                    + "would cost today, so the materials price moves the whole estate.";
            case SectorStatements.EQ_ABROAD -> "What it holds abroad, less what it sent there and the interest it earned "
                    + "and kept there (a line of its profit): the rate it is valued at in the city's money.";
            case SectorStatements.EQ_REVALUED -> REVALUED_INFO;
            case SectorStatements.EQ_CAPITAL_REST -> "Its share capital moved by something none of the lines above "
                    + "names. SectorStatementCheck holds this at nothing, so a figure here is news.";
            default -> null;
        };
    }

    /** A sheet row's (i), by id. */
    static String sheetInfo(String id, SectorBooks.SectorMonth now) {
        return switch (id) {
            case SectorStatements.CASH -> now.cash() < 0 ? "A negative balance is not an error. A maturing loan takes "
                    + "cash under before the replacement is written, which is what a business with no spare cash "
                    + "actually does." : null;
            case SectorStatements.RECEIVABLES -> "What the shops owe it for stock it let them have on credit this month; "
                    + "they pay it at the next month's books, out of the sale it stocks.";
            case SectorStatements.SUPPLIERS -> "The month's stock its suppliers let it have on credit. It is paid at the "
                    + "next month's books, out of the takings of the sale that stock goes to.";
            case SectorStatements.DEBT_SOON -> DUE_WORDS;
            case SectorStatements.DEBT_WHOLE -> NOT_SPLIT_WORDS;
            case SectorStatements.SHARE_CAPITAL -> now.paidInDerived() ? DERIVED_INFO : CAPITAL_INFO;
            case SectorStatements.RETAINED -> "The rest of its equity: every month's result it kept after paying its "
                    + "shareholders, and what the model revalued - its stock, land and buildings at today's prices, what "
                    + "it holds abroad at today's rate.";
            default -> null;
        };
    }

    /* ---------------------------- Cash & debt ---------------------------- */

    /** The debt schedule's columns (R7): the kind (DEBT_KIND), five figures (DEBT_FIGURE), the rate and when the last of it falls due. */
    static final double SCHEDULE_RATE = 70, SCHEDULE_RUNS = 80;

    /** The schedule's (i). */
    static final String SCHEDULE_INFO = "What it owed of each kind at last month's sheet, what it borrowed, repaid and had "
            + "written off since, and what it owes at this month's; the rate it pays, weighted by what it owes, and the "
            + "month the last of it falls due. Counted from sheet to sheet, and the sheet reads what it owes as the month "
            + "closes - the loans for the buildings it ordered that month among it - so its borrowing is the calendar "
            + "month's, as the cash flow's is.";

    /**
     * ITS DEBT THIS MONTH, BY KIND (the Cash & debt statement; R7): the
     * roll-forward from last month's sheet to this month's - at the start,
     * borrowed, repaid, written off, at the end - with each kind's rate and
     * when the last of it falls due, its suppliers on a memo row, and what it
     * borrowed after the sheet was read - nothing since 0.7.102, when the
     * sheet is read at the month's close (A16), so its caption never shows
     * on a city played since; kept for the rule it states. Not counted until
     * two months have run after a load: one for each sheet.
     */
    VBox scheduleCard(Sector sector) {
        SectorBooks books = ui.game.getSectorBooks();
        SectorBooks.Debt now = books.debt(sector.key()), before = books.debtBefore(sector.key());
        SectorStatements.Schedule s = SectorStatements.schedule(now, before);
        VBox c = Kept.column(4, head("ITS DEBT THIS MONTH, BY KIND", SCHEDULE_INFO, null));
        if (s == null) {
            c.getChildren().add(Kept.scope("not counted", () -> caption(
                    "Not counted yet: after a load, two months have to run - one for each sheet.", Palette.TEXT_MUTED)));
        } else {
            SectorBooks.SectorMonth m = books.get(sector), p = books.previous(sector);
            Formats.Unit unit = scheduleUnit(s, m, p);
            String head = Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL);
            String[] heads = { unit.roundedHeader(), "at the start", "borrowed", "repaid", "written off", "at the end", "rate", "runs to" };
            c.getChildren().add(scheduleRow(StatementView.narrow() ? java.util.Arrays.copyOf(heads, 6) : heads, head, head));
            double[] total = new double[5];
            int n = SectorBooks.Debt.KINDS.length;
            for (int k = 0; k < n; k++) {
                double[] v = { s.start()[k], s.borrowed()[k], -s.repaid()[k], -s.writtenOff()[k], s.end()[k] };
                boolean any = false;
                for (int i = 0; i < v.length; i++) {
                    total[i] += v[i];
                    any |= Math.abs(v[i]) >= Money.foldAt(SectorStatements.NOTICE);
                }
                if (!any) continue;
                c.getChildren().add(scheduleRow(SectorBooks.Debt.KINDS[k], v, s.rate()[k], s.runsTo()[k], unit, false));
            }
            if (m.tradePayables() != 0 || p.tradePayables() != 0) {
                c.getChildren().add(scheduleRow("Its suppliers", new double[] { p.tradePayables(), Double.NaN, Double.NaN,
                        Double.NaN, m.tradePayables() }, Double.NaN, 0, unit, false));
            }
            c.getChildren().add(scheduleRow("Loans and bonds", total, Double.NaN, 0, unit, true));
            double rest = 0;
            for (double x : s.rest()) rest += Math.abs(x);
            // Kept (KP4): the two notes at the foot come and go, each a scope of its own.
            if (rest >= Money.foldAt(SectorStatements.NOTICE)) {
                c.getChildren().add(Kept.scope("rest", () -> caption("NOT ACCOUNTED FOR: " + m(SectorStatements.Schedule.total(s.rest()))
                        + " moved what it owes and no line names it. SectorStatementCheck holds this at nothing, so this "
                        + "is news.", Palette.BAD)));
            }
            double after = SectorStatements.Schedule.total(s.after());
            if (after >= Money.foldAt(SectorStatements.NOTICE)) {
                c.getChildren().add(Kept.scope("after", () -> caption("It borrowed " + m(after) + " more this month after its sheet was read, for the "
                        + "buildings it ordered: next month's here, as on the sheet.", Palette.TEXT_MUTED)));
            }
        }
        c.setMaxWidth(DEBT_KIND + 5 * DEBT_FIGURE + SCHEDULE_RATE + SCHEDULE_RUNS + 7 * Palette.GAP + 32);
        c.setStyle("-fx-padding: 14 16 14 16; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return c;
    }

    /** The one unit the schedule takes (UX8): what the largest of its rows needs, its total's among them. What it owes is not its month's cash, so the cash statement's unit is not it. */
    static Formats.Unit scheduleUnit(SectorStatements.Schedule s, SectorBooks.SectorMonth now, SectorBooks.SectorMonth before) {
        double most = Math.max(Math.abs(now.tradePayables()), Math.abs(before.tradePayables()));
        for (double[] column : new double[][] {s.start(), s.borrowed(), s.repaid(), s.writtenOff(), s.end()}) {
            double sum = 0;
            for (double v : column) {
                sum += v;
                most = Math.max(most, Math.abs(v));
            }
            most = Math.max(most, Math.abs(sum));
        }
        return Formats.Unit.ofRows(most);
    }

    /** One kind's row of the schedule: its five figures, its rate and when the last of it falls due. */
    private static Node scheduleRow(String kind, double[] v, double rate, double runsTo, Formats.Unit unit, boolean total) {
        String[] words = new String[8];
        words[0] = kind;
        for (int i = 0; i < 5; i++) words[i + 1] = Double.isNaN(v[i]) ? "" : StatementView.figure(v[i], unit);
        words[6] = Double.isFinite(rate) && rate > 0 ? String.format("%.2f%%", rate * 100) : "";
        words[7] = runsTo > 0 ? CityCalendar.formatShort((int) runsTo) : "";
        if (StatementView.narrow()) {
            // In the panel (UX10) the rate and the last of it on a line under the kind, its five figures over it.
            HBox five = scheduleRow(java.util.Arrays.copyOf(words, 6), Palette.words(Palette.SIZE_BODY, total ? Palette.TEXT_HEAD : Palette.TEXT_LABEL),
                    total ? Palette.figure(Palette.SIZE_BODY, Palette.TEXT_HEAD) : Palette.figureRegular(Palette.SIZE_BODY, Palette.TEXT_BODY));
            if (words[6].isEmpty() && words[7].isEmpty()) return five;
            return Kept.scope("scheduleTwo:" + kind, () -> Kept.column(0, five, caption("at " + (words[6].isEmpty() ? "no rate" : words[6])
                    + (words[7].isEmpty() ? "" : ", the last of it due " + words[7]), Palette.TEXT_MUTED)));
        }
        return scheduleRow(words, Palette.words(Palette.SIZE_BODY, total ? Palette.TEXT_HEAD : Palette.TEXT_LABEL),
                total ? Palette.figure(Palette.SIZE_BODY, Palette.TEXT_HEAD) : Palette.figureRegular(Palette.SIZE_BODY, Palette.TEXT_BODY));
    }

    private static HBox scheduleRow(String[] words, String labelStyle, String figureStyle) {
        // Kept (KP4): a row is a scope keyed by its first word (the kind, or the units on the heading), so a kind that comes and goes takes its own nodes.
        return Kept.scope("scheduleRow:" + words[0], () -> {
            HBox row = Kept.row(Palette.GAP);
            double kind = debtKind(), each = debtFigure();
            double[] widths = { kind, each, each, each, each, each, SCHEDULE_RATE, SCHEDULE_RUNS };
            for (int i = 0; i < words.length; i++) {
                Label f = Kept.label(words[i]);
                f.setMinWidth(widths[i]);
                f.setPrefWidth(widths[i]);
                f.setAlignment(i == 0 ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
                f.setStyle(i == 0 ? labelStyle : figureStyle);
                row.getChildren().add(f);
            }
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /** A cash flow row's (i), by id. */
    static String cashInfo(String id, SectorBooks.SectorMonth now) {
        return switch (id) {
            case SectorStatements.PAID_EARLIER -> "Stock it built or sold with this month and paid for when it bought it: "
                    + "a cost in its profit, and no cash this month.";
            case SectorStatements.CASH_KEPT_ABROAD -> "The interest its dollars abroad earned is a line of its profit and "
                    + "stays abroad, in the dollars it holds there: the profit counts it, the till never receives it.";
            case SectorStatements.TRADE_CREDIT -> "The statement charged the whole stock bill and booked the whole sale; "
                    + "the cash moved by less, because a supplier waits a month for what it let a buyer have on credit.";
            case SectorStatements.CASH_DEPOSIT_INTEREST, SectorStatements.CASH_COUPONS -> "Interest received, among its "
                    + "operating flows as IAS 7 allows: it reached its till at the bottom of the month, after its "
                    + "statement was struck.";
            case SectorStatements.UNEXPLAINED -> "The lines above are every way this model moves a sector's cash. A "
                    + "residual means something else touched it - worth knowing about rather than worth hiding. "
                    + "SectorBooksCheck audits this identity on every sector every month, so a line appearing here is news.";
            case SectorStatements.CASH_END -> now.cash() < 0 ? "A negative balance is not an error. A maturing loan takes "
                    + "cash under before the replacement is written." : null;
            case SectorStatements.FREE_CASH -> "What its trading brought in, less what it spent on its own premises and "
                    + "scrapped plant: what it could pay its owners or its lenders without borrowing.";
            default -> null;
        };
    }

    /** The debt card's columns: the kind, then owed, within a year, in one to five, after five, and the month's interest. */
    static final double DEBT_KIND = 130, DEBT_FIGURE = 100;

    /** ...and in the panel (UX10): the kind and five figures in its card's inside. */
    private static final double PANEL_KIND = 116, PANEL_FIGURE = 66;

    private static double debtKind() { return StatementView.narrow() ? PANEL_KIND : DEBT_KIND; }

    private static double debtFigure() { return StatementView.narrow() ? PANEL_FIGURE : DEBT_FIGURE; }

    /**
     * ITS DEBT, BY KIND AND BY WHEN IT FALLS DUE (the Cash & debt
     * statement): each kind it owes on (R2) with when it falls due and the
     * month's interest on it (R1), its suppliers on a line at no interest,
     * and the city debt's ladder under it. The month after a load: not
     * counted yet.
     */
    VBox debtCard(Sector sector) {
        SectorBooks.Debt d = ui.game.getSectorBooks().debt(sector.key());
        SectorBooks.SectorMonth now = ui.game.getSectorBooks().get(sector);
        VBox c = Kept.column(4, head("ITS DEBT, BY KIND AND BY WHEN IT FALLS DUE", DUE_WORDS, null));
        if (d == null || d.owed() == null) {
            c.getChildren().add(Kept.scope("not counted", () -> caption("Not counted yet: a month has to run after a load. It owes "
                    + m(now.bondsPayable()) + " in all.", Palette.TEXT_MUTED)));
        } else {
            double most = Math.abs(now.tradePayables()), sum = now.tradePayables();
            for (double owed : d.owed()) {
                most = Math.max(most, Math.abs(owed));
                sum += owed;
            }
            Formats.Unit unit = Formats.Unit.ofRows(most, sum);   // its largest row, All it owes (UX8): every other figure is a part of one of them
            String head = Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL);
            c.getChildren().add(debtRow(new String[] { unit.roundedHeader(), "owed", "within a year",
                    "in one to five", "after five", "interest" }, head, head));
            double[] total = new double[5];
            for (int k = 0; k < SectorBooks.Debt.KINDS.length; k++) {
                double[] v = { d.owed()[k], d.withinYear()[k], d.withinFive()[k] - d.withinYear()[k],
                        d.owed()[k] - d.withinFive()[k], d.interest() == null ? Double.NaN : d.interest()[k] };
                if (v[0] == 0 && !(v[4] > 0)) continue;
                for (int i = 0; i < 5; i++) total[i] += v[i];
                c.getChildren().add(debtRow(SectorBooks.Debt.KINDS[k], v, unit, false));
            }
            if (now.tradePayables() != 0) {
                c.getChildren().add(debtRow("Its suppliers", new double[] { now.tradePayables(), now.tradePayables(), 0, 0, 0 },
                        unit, false));
                total[0] += now.tradePayables();
                total[1] += now.tradePayables();
            }
            c.getChildren().add(debtRow("All it owes", total, unit, true));
            c.getChildren().addAll(Kept.scope("due", () -> whenDue(sector)));
        }
        c.setMaxWidth(StatementView.TABLE + 32);
        c.setStyle("-fx-padding: 14 16 14 16; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return c;
    }

    private static HBox debtRow(String kind, double[] v, Formats.Unit unit, boolean total) {
        String[] words = new String[6];
        words[0] = kind;
        for (int i = 0; i < 5; i++) words[i + 1] = StatementView.figure(v[i], unit);
        return debtRow(words, Palette.words(Palette.SIZE_BODY, total ? Palette.TEXT_HEAD : Palette.TEXT_LABEL),
                total ? Palette.figure(Palette.SIZE_BODY, Palette.TEXT_HEAD) : Palette.figureRegular(Palette.SIZE_BODY, Palette.TEXT_BODY));
    }

    private static HBox debtRow(String[] words, String labelStyle, String figureStyle) {
        // Kept (KP4): a row is a scope keyed by its first word (the kind, or the units on the heading), so a kind that comes and goes takes its own nodes.
        return Kept.scope("debtRow:" + words[0], () -> {
            HBox row = Kept.row(Palette.GAP);
            Label k = Kept.label(words[0]);
            k.setMinWidth(debtKind());
            k.setPrefWidth(debtKind());
            k.setStyle(labelStyle);
            row.getChildren().add(k);
            for (int i = 1; i < words.length; i++) {
                Label f = Kept.label(words[i]);
                f.setMinWidth(debtFigure());
                f.setPrefWidth(debtFigure());
                f.setAlignment(Pos.CENTER_RIGHT);
                f.setStyle(figureStyle);
                row.getChildren().add(f);
            }
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /* ------------------------------ Investors ------------------------------ */

    /**
     * The investor report (spec 4.4): a share this month against last, who
     * holds it and what it has raised and paid, how it is financed against
     * the equity share it aims for, and since 0.7.75 every building at every
     * gate (R4, D8) - where the summary's list stops at the first.
     */
    void investorStatementView(VBox page, Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then,
                               BuildCard.SectorInvestors si) {
        // Kept (KP4): each section of the page is a scope of its own, so what one makes shifts none of the next one's nodes.
        page.getChildren().add(Kept.scope("report", () -> shareReport(sector, now, then)));
        int company = Equity.indexOf(sector.key());
        // ...one under the other in the panel (UX10): a flow keeps its widest child's width, so a column there.
        page.getChildren().add(StatementView.narrow()
                ? Kept.scope("held", () -> {
                    VBox under = Kept.column(Palette.GAP_LOOSE);
                    VBox who = Kept.scope("who", () -> whoHoldsIt(company)), how = Kept.scope("financed", () -> howFinanced(company, now));
                    if (who != null) under.getChildren().add(who);
                    if (how != null) under.getChildren().add(how);
                    return under;
                })
                : Kept.scope("holds", () -> StatementView.beside(
                        Kept.scope("who", () -> whoHoldsIt(company)), Kept.scope("financed", () -> howFinanced(company, now)))));
        page.getChildren().add(Kept.scope("gates head", () -> sectionHead("EVERY BUILDING AT EVERY GATE", EVERY_GATE_INFO, hint("a row opens it on Build"))));
        page.getChildren().add(Kept.scope("gates", () -> everyGate(sector)));
    }

    /** EVERY BUILDING AT EVERY GATE's (i): since 0.7.122 the last gate the interest on its whole cost, consider()'s brake (batch C1). */
    static final String EVERY_GATE_INFO = "Each building it can put up at every gate investors ask - ore, a licence, "
            + "staff, land, whether it pays, and whether it earns "
            + String.format("%.2f×", BusinessInvestment.PROFIT_OVER_INTEREST) + " the interest on its whole cost, "
            + "whoever pays - ticked, crossed, or a dash where it is not one this building has (a landlord's home is "
            + "asked the mortgage lender's test instead, in a column of its own: whether the lender would write its mortgage); "
            + "what one would make its owner a month on the investors' estimate, what it would cost to build with its "
            + "ground, the months that would take to pay back, and how it would pay: what its register would ask its "
            + "owners for, what its till and its money abroad would put in, and what it would borrow. Under each, what "
            + "that means. The summary stops at the first gate, which can hide a second.";

    /** The grid's columns: the building, a gate's mark, a figure, the payback, how it would pay. */
    static final double GATE_NAME = 200, GATE_MARK = 44, GATE_FIGURE = 96, GATE_PAYBACK = 84, GATE_PAYS = 210;

    /** The gates' heads, in BuildCard.GateKind's order: the sixth, since 0.7.122, the interest on its whole cost, and the seventh (I13-L) the mortgage lender's test - a column only where a building of the sector is a landlord's home. */
    static final String[] GATE_HEADS = SectorsView.GATE_HEADS;

    /** Every building it owns at every gate (R4): one row each, and what it means under it. */
    VBox everyGate(Sector sector) {
        List<BuildCard.Appraisal> all = BuildCard.appraiseAll(ui.game, sector);
        // Kept (KP4): the words of a sector with no building and the grid of one with buildings are each a scope of their own, since the grid's box carries a style the words' does not.
        if (all.isEmpty()) return Kept.scope("none", () -> Kept.column(0, caption("No building of its own on the Build menu.", Palette.TEXT_MUTED)));
        return StatementView.narrow() ? Kept.scope("rows", () -> everyGateRows(all)) : Kept.scope("grid", () -> everyGateOf(all));
    }

    /** Every gate in the panel (UX10): a building a block - its gates by name with their marks, what one earns, costs and takes to pay back, how it would pay, and what it means. The wide grid's every figure. */
    private VBox everyGateRows(List<BuildCard.Appraisal> all) {
        VBox box = Kept.column(0);
        for (int n = 0; n < all.size(); n++) {
            final BuildCard.Appraisal a = all.get(n);
            final BuildingsTemplate t = a.template();
            final boolean first = n == 0;
            box.getChildren().add(Kept.scope("building:" + t.getName(), () -> {
                BuildAdvice.Category cat = BuildAdvice.categoryOf(t.getCategory());
                Label name = Kept.label(t.getName());
                name.setWrapText(true);
                name.setMinWidth(0);
                name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
                HBox top = Kept.row(8, icon(cat == null ? Icons.SECTOR : Icons.ofCategory(cat.name()), Palette.BUSINESS, 16), name);
                top.setAlignment(Pos.CENTER_LEFT);
                // ...a gate it has not is not named here: the grid's dash keeps its column, and a row has none to keep.
                javafx.scene.layout.FlowPane gates = Kept.flow(14, 4);
                for (BuildCard.GateMark g : a.gates()) {
                    if (g.mark() == BuildCard.Mark.NONE) continue;
                    gates.getChildren().add(Kept.scope("gate:" + g.kind(), () -> {
                        HBox one = Kept.row(5, gateMark(g), caption(GATE_HEADS[g.kind().ordinal()], Palette.TEXT_LABEL));
                        one.setAlignment(Pos.CENTER_LEFT);
                        return one;
                    }));
                }
                GridPane figures = equalColumns(3, Palette.GAP);
                figures.add(gateFigure("a month", m(a.estimate()), a.estimate() <= 0 ? Palette.BAD : Palette.TEXT_HEAD), 0, 0);
                figures.add(gateFigure("to build", m(a.cost()), Palette.TEXT_HEAD), 1, 0);
                figures.add(gateFigure("pays back", paybackWords(a.payback()), Double.isFinite(a.payback()) ? Palette.TEXT_HEAD : Palette.TEXT_SPENT), 2, 0);
                Label pays = caption("It would pay: " + paysWords(a), Palette.TEXT_BODY);
                pays.setWrapText(true);
                Label so = caption(soWords(a), a.failures().isEmpty() ? Palette.TEXT_MUTED : Palette.TEXT_LABEL);
                so.setWrapText(true);
                VBox row = Kept.column(4, top, gates, figures, pays, so);
                row.setStyle("-fx-padding: 8 0 8 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: " + (first ? 0 : 1) + " 0 0 0; -fx-cursor: hand;");
                Kept.give(row.onMouseClickedProperty(), e -> {
                    if (cat != null) ui.buildScreen.openCategory(cat.name());
                });
                return row;
            }));
        }
        box.setStyle("-fx-padding: 4 14 4 14; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;");
        return box;
    }

    /** One of a building's figures in the panel, named over it. */
    private static VBox gateFigure(String what, String figure, String tone) {
        return Kept.scope("gateFigure:" + what, () -> Kept.column(0, caption(what, Palette.TEXT_LABEL), figure(figure, Palette.SIZE_BODY, tone)));
    }

    private VBox everyGateOf(List<BuildCard.Appraisal> all) {
        // ...the lender's column only for a sector that has a landlord's home (Real Estate): no other page gains a column (I13-L).
        boolean lender = false;
        for (BuildCard.Appraisal a : all) lender |= a.at(BuildCard.GateKind.LENDER) != BuildCard.Mark.NONE;
        int marks = lender ? GATE_HEADS.length : GATE_HEADS.length - 1;
        final boolean withLender = lender;
        GridPane grid = Kept.grid();
        grid.setHgap(12);
        grid.setVgap(0);
        List<Double> wide = new ArrayList<>();
        wide.add(GATE_NAME);
        for (int i = 0; i < marks; i++) wide.add(GATE_MARK);
        wide.addAll(List.of(GATE_FIGURE, GATE_FIGURE, GATE_PAYBACK, GATE_PAYS));
        double[] widths = wide.stream().mapToDouble(Double::doubleValue).toArray();
        for (double w : widths) {
            javafx.scene.layout.ColumnConstraints cc = new javafx.scene.layout.ColumnConstraints();
            cc.setPrefWidth(w);
            cc.setMinWidth(w);
            Kept.columns(grid).add(cc);
        }
        List<String> heading = new ArrayList<>();
        heading.add("building");
        for (int i = 0; i < marks; i++) heading.add(GATE_HEADS[i]);
        heading.addAll(List.of("a month", "to build", "pays back", "how it would pay"));
        String[] heads = heading.toArray(new String[0]);
        // Kept (KP4): the headings are a scope of their own, and each building's rows a scope keyed by its name.
        Kept.scope("heads", () -> {
            for (int i = 0; i < heads.length; i++) {
                Label h = Kept.label(heads[i]);
                h.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
                grid.add(h, i, 0);
                GridPane.setHalignment(h, i == 0 || i == heads.length - 1 ? javafx.geometry.HPos.LEFT
                        : i <= marks ? javafx.geometry.HPos.CENTER : javafx.geometry.HPos.RIGHT);
            }
        });
        int row = 1;
        for (BuildCard.Appraisal a : all) {
            final BuildingsTemplate template = a.template();
            final int at = row;
            Kept.scope("building:" + template.getName(), () -> {
                BuildAdvice.Category cat = BuildAdvice.categoryOf(template.getCategory());
                Label name = Kept.label(template.getName());
                name.setWrapText(true);
                name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
                // ...the icon and the name in a scope of their own, so the icon's holder is no cell's (a stack like theirs, with other settings).
                HBox who = Kept.scope("who", () -> {
                    HBox w = Kept.row(8, icon(cat == null ? Icons.SECTOR : Icons.ofCategory(cat.name()), Palette.BUSINESS, 16), name);
                    w.setAlignment(Pos.CENTER_LEFT);
                    return w;
                });
                List<Node> cells = new ArrayList<>();
                cells.add(who);
                for (BuildCard.GateMark g : a.gates()) if (withLender || g.kind() != BuildCard.GateKind.LENDER) cells.add(gateMark(g));
                cells.add(figure(m(a.estimate()), Palette.SIZE_BODY, a.estimate() <= 0 ? Palette.BAD : Palette.TEXT_HEAD));
                cells.add(figure(m(a.cost()), Palette.SIZE_BODY, Palette.TEXT_HEAD));
                cells.add(figure(paybackWords(a.payback()), Palette.SIZE_BODY, Double.isFinite(a.payback()) ? Palette.TEXT_HEAD
                        : Palette.TEXT_SPENT));
                cells.add(caption(paysWords(a), Palette.TEXT_BODY));
                for (int i = 0; i < cells.size(); i++) {
                    javafx.scene.layout.StackPane cell = Kept.stack(cells.get(i));
                    javafx.scene.layout.StackPane.setAlignment(cells.get(i), i == 0 || i == cells.size() - 1 ? Pos.CENTER_LEFT
                            : i <= marks ? Pos.CENTER : Pos.CENTER_RIGHT);
                    cell.setMinHeight(34);
                    cell.setStyle("-fx-padding: 4 0 0 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;"
                            + " -fx-cursor: hand;");
                    Kept.give(cell.onMouseClickedProperty(), e -> {
                        BuildAdvice.Category c = BuildAdvice.categoryOf(template.getCategory());
                        if (c != null) ui.buildScreen.openCategory(c.name());
                    });
                    grid.add(cell, i, at);
                }
                Label so = caption(soWords(a), a.failures().isEmpty() ? Palette.TEXT_MUTED : Palette.TEXT_LABEL, " -fx-padding: 0 0 6 24;");
                grid.add(so, 0, at + 1, widths.length, 1);
            });
            row += 2;
        }
        VBox box = Kept.column(0, grid);
        box.setStyle("-fx-padding: 8 14 8 14; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;");
        return box;
    }

    /** One gate's mark: a tick, a cross with why behind a tooltip, or a dash where it is not one this building has. */
    Node gateMark(BuildCard.GateMark g) {
        // Kept (KP4): a mark is a scope keyed by its gate; what it says (a dash, a tick, a cross) takes the nodes that kind uses, in the same order every time, so a gate that passes now and failed last month keeps the icon it had.
        return Kept.scope("mark:" + g.kind(), () -> {
            if (g.mark() == BuildCard.Mark.NONE) return caption("–", Palette.TEXT_SPENT);
            if (g.mark() == BuildCard.Mark.PASS) return icon(Icons.TICK, Palette.GOOD, 13);
            Node cross = icon(Icons.CLOSE, Palette.WARN, 13);
            javafx.scene.layout.StackPane box = Kept.stack(cross);
            Kept.tip(box, ui.buildScreen.gateWords(g.failure()), 1000);
            return box;
        });
    }

    /** The months its estimate would take to earn what one costs, in months under two years and years past them; "never" when it would not pay. */
    static String paybackWords(double months) {
        if (!Double.isFinite(months) || months < 0) return "never";
        if (months < 24) return String.format("%.0f months", Math.max(1, months));
        double years = months / 12;
        return years >= 100 ? "a century+" : String.format(years < 10 ? "%.1f years" : "%.0f years", years);
    }

    /** How one would be paid for, as shares of its cost: "40% shares · 12% its own · 48% borrowed", the parts that are not nothing. */
    static String paysWords(BuildCard.Appraisal a) {
        if (!(a.cost() > 0)) return "—";
        List<String> parts = new ArrayList<>();
        double[] v = { a.owners(), a.own(), a.borrowed() };
        String[] w = { "shares", "its own", "borrowed" };
        for (int i = 0; i < v.length; i++) {
            double share = v[i] / a.cost();
            if (share >= .005) parts.add(String.format("%.0f%% %s", share * 100, w[i]));
        }
        return parts.isEmpty() ? "—" : String.join(" · ", parts);
    }

    /** A failed gate in two or three words, for the "so" line's second refusal: an INTEREST gate's a borrowing ban where that is why (0.7.122). */
    static String gateShort(BuildCard.GateMark g) {
        return switch (g.kind()) {
            case DEPOSIT -> "no deposit";
            case LICENCE -> "too few licensed";
            case STAFFING -> "too few to staff it";
            case LAND -> "no ground";
            case INTEREST -> g.failure() != null && g.failure().why() != null ? "a borrowing ban"
                    : "it would not carry its interest";
            case LENDER -> g.failure() != null && g.failure().lender() != null && g.failure().lender().shortOfDown()
                    ? "short of the lender's down payment" : "the lender would not write it";
            default -> "it would not pay";
        };
    }

    /**
     * What a building's gates mean (R4's "so"): it passes every one; ground is
     * all that stops it, which the player can buy; it would not pay, or not
     * carry its interest on its whole cost (0.7.122), which no gate opening
     * would change; or its first refusal, and the others behind it - ground
     * the player bought would not build one that would also lose money
     * (F11), or not carry its interest. A loss fails the interest too, which
     * the cross shows and the words leave unsaid.
     */
    String soWords(BuildCard.Appraisal a) {
        boolean loses = a.at(BuildCard.GateKind.LOSS) == BuildCard.Mark.FAIL;
        List<BuildCard.GateMark> fails = new ArrayList<>();
        for (BuildCard.GateMark g : a.failures()) {
            if (!(loses && (g.kind() == BuildCard.GateKind.INTEREST || g.kind() == BuildCard.GateKind.LENDER))) fails.add(g);
        }
        if (fails.isEmpty()) return "So: it passes every gate. It builds this when its demand asks for more.";
        BuildCard.GateMark first = fails.get(0);
        String words = ui.buildScreen.gateWords(first.failure());
        if (fails.size() == 1) {
            return switch (first.kind()) {
                case LAND -> "So: ground is all that stops it - " + words + ". The Land office sells it.";
                case LOSS -> first.failure().why() != null
                        ? "So: " + words + ", so it would not build however the other gates stood."
                        : "So: it " + words + " at today's prices, so it would not build however the other gates stood.";
                case INTEREST -> first.failure().why() != null
                        ? "So: " + words + "."
                        : "So: it " + words + " - at today's rates it would not build however the other gates stood.";
                case LENDER -> "So: " + words + " - the lender's word, however the other gates stood.";
                default -> "So: " + words + ".";
            };
        }
        List<String> rest = new ArrayList<>();
        for (int i = 1; i < fails.size(); i++) rest.add(gateShort(fails.get(i)));
        boolean landToo = a.at(BuildCard.GateKind.LAND) == BuildCard.Mark.FAIL;
        boolean short_ = a.at(BuildCard.GateKind.INTEREST) == BuildCard.Mark.FAIL || a.at(BuildCard.GateKind.LENDER) == BuildCard.Mark.FAIL;
        return "So: " + words + "; past that, " + String.join(", ", rest)
                + (landToo && (loses || short_) ? " - ground alone would not build it" : "") + ".";
    }

    /**
     * The report's rows: its label, its kind - "n" a count, "$" money a share, "%" a share, "x" times, "M" money - and the figure of the model's
     * record (SectorBooks.shareFigures()) it says, in the order the report draws them.
     */
    record ShareRow(String label, String kind, java.util.function.ToDoubleFunction<SectorBooks.ShareFigures> of) { }

    static final ShareRow[] SHARE_ROWS = {
            new ShareRow("Shares", "n", SectorBooks.ShareFigures::shares),
            new ShareRow("Earnings a share, the month", "$", SectorBooks.ShareFigures::earnings),
            new ShareRow("Dividend a share, the month", "$", SectorBooks.ShareFigures::dividend),
            new ShareRow("Payout, of the month's profit", "%", SectorBooks.ShareFigures::payout),
            new ShareRow("Book a share", "$", SectorBooks.ShareFigures::book),
            new ShareRow("Last trade, or fair value", "$", SectorBooks.ShareFigures::price),
            new ShareRow("Fair value, the register's", "$", SectorBooks.ShareFigures::fair),
            new ShareRow("Price to earnings, a year", "x", SectorBooks.ShareFigures::priceToEarnings),
            new ShareRow("Price to book", "x", SectorBooks.ShareFigures::priceToBook),
            new ShareRow("Yield, on a year's dividend", "%", SectorBooks.ShareFigures::yield),
            new ShareRow("Market value", "M", SectorBooks.ShareFigures::marketValue) };

    /** A SHARE: the report's first block, this month against last; saved since FW6, so counted after a load too (a save from before it reads "not counted" until a month has run). */
    VBox shareReport(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then) {
        SectorBooks books = ui.game.getSectorBooks();
        SectorBooks.ShareFigures a = SectorBooks.shareFigures(books.shares(sector.key()), now), b = SectorBooks.shareFigures(books.sharesBefore(sector.key()), then);
        VBox c = Kept.column(4, StatementView.titleBlock(sector.label(), "Investor report", period(now)));
        if (a == null) {
            c.getChildren().add(Kept.scope("not counted", () -> caption(Equity.indexOf(sector.key()) < 0 ? "It is not listed." : "Not counted yet: a month "
                    + "has to run after a load.", Palette.TEXT_MUTED)));
        } else {
            String head = Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL);
            c.getChildren().add(shareRow("A SHARE", "this month", "last month", Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL), head));
            for (int i = 0; i < SHARE_ROWS.length; i++) {
                c.getChildren().add(shareRow(SHARE_ROWS[i].label(), shareWords(SHARE_ROWS[i].of().applyAsDouble(a), SHARE_ROWS[i].kind()),
                        b == null ? "—" : shareWords(SHARE_ROWS[i].of().applyAsDouble(b), SHARE_ROWS[i].kind()),
                        Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL), Palette.figureRegular(Palette.SIZE_BODY, Palette.TEXT_BODY)));
            }
            double roe = SectorStatements.returnOnEquity(now, then);
            c.getChildren().add(shareRow("Return on equity, a year", Double.isFinite(roe) ? pctWords(roe) : "—", "",
                    Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL), Palette.figureRegular(Palette.SIZE_BODY, Palette.TEXT_BODY)));
        }
        c.setMaxWidth(StatementView.TABLE + 32);
        c.setStyle("-fx-padding: 14 16 14 16; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return c;
    }

    /** One of the report's figures in words, by its kind. */
    static String shareWords(double v, String kind) {
        if (!Double.isFinite(v)) return "—";
        return switch (kind) {
            case "n" -> String.format("%,.0f", v);
            case "$" -> unitPrice(v);
            case "%" -> pctWords(v);
            case "x" -> timesWords(v);
            default -> m(v);
        };
    }

    /** The report's columns. */
    static final double SHARE_LABEL = 220, SHARE_FIGURE = 120;

    private static HBox shareRow(String label, String now, String then, String labelStyle, String figureStyle) {
        // Kept (KP4): a row is a scope keyed by its label.
        return Kept.scope("shareRow:" + label, () -> {
            Label l = Kept.label(label);
            l.setMinWidth(SHARE_LABEL);
            l.setPrefWidth(SHARE_LABEL);
            l.setStyle(labelStyle);
            Label a = Kept.label(now), b = Kept.label(then);
            for (Label f : new Label[] { a, b }) {
                f.setMinWidth(SHARE_FIGURE);
                f.setPrefWidth(SHARE_FIGURE);
                f.setAlignment(Pos.CENTER_RIGHT);
                f.setStyle(figureStyle);
            }
            HBox row = Kept.row(Palette.GAP, l, a, b);
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /** WHO HOLDS IT: the households, the world and the bank's desk, and what it has raised from them and paid them since founding. */
    VBox whoHoldsIt(int company) {
        Equity register = ui.game.getEquity();
        if (company < 0 || !(register.getShares(company) > 0)) return null;
        double abroad = register.foreignShare(company), desk = register.deskShare(company);
        double home = Math.max(0, 1 - abroad - desk);
        List<Segment> held = new ArrayList<>();
        List<HBox> heldKey = new ArrayList<>();
        held.add(new Segment(home, Palette.PEOPLE, false, null, null, "the city's households  " + BuildScreen.pct(home), null));
        heldKey.add(Kept.scope("held:home", () -> keyPart(Palette.PEOPLE, "the city's households", BuildScreen.pct(home))));
        held.add(new Segment(abroad, Palette.ORE, false, null, null, "held abroad  " + BuildScreen.pct(abroad), null));
        heldKey.add(Kept.scope("held:abroad", () -> keyPart(Palette.ORE, "held abroad", BuildScreen.pct(abroad))));
        if (desk > 0) {
            held.add(new Segment(desk, Palette.MONEY, false, null, null, "on the bank's desk  " + BuildScreen.pct(desk), null));
            heldKey.add(Kept.scope("held:desk", () -> keyPart(Palette.MONEY, "on the bank's desk", BuildScreen.pct(desk))));
        }
        javafx.scene.layout.FlowPane since = Kept.flow(18, 8);
        since.getChildren().addAll(
                miniFigure("RAISED AT HOME", m(register.getLifetimeRaisedHome(company)), "since founding", Palette.TEXT_HEAD, null),
                miniFigure("RAISED ABROAD", m(register.getLifetimeRaisedAbroad(company)), "since founding", Palette.TEXT_HEAD, null),
                miniFigure("PAID AT HOME", m(register.getLifetimeDividendsHome(company)), "since founding", Palette.TEXT_HEAD, null),
                miniFigure("PAID ABROAD", m(register.getLifetimeDividendsAbroad(company)), "since founding", Palette.TEXT_HEAD, null));
        VBox c = card(head("WHO HOLDS IT", ownersPolicy(company), null), segmentBar(held, 1, List.of(), 0, 14), key(heldKey), since);
        c.setMaxWidth(StatementView.narrow() ? PanelPieces.WIDE : StatementView.TABLE / 2 + 80);
        return c;
    }

    /** HOW IT IS FINANCED: what it owes and its owners' equity, each a share of what it owns, against the equity share it aims for. */
    VBox howFinanced(int company, SectorBooks.SectorMonth now) {
        double assets = now.totalAssets();
        if (!(assets > 0)) return null;
        double owed = Math.max(0, now.totalLiabilities()) / assets, owners = Math.max(0, now.equity()) / assets;
        double target = company < 0 ? Double.NaN : ui.game.getEquity().getTargetEquityShare(company);
        List<Segment> parts = List.of(
                new Segment(owners, Palette.BUSINESS, false, null, null, "its owners  " + BuildScreen.pct(owners), null),
                new Segment(owed, Palette.MONEY, false, null, null, "its lenders and suppliers  " + BuildScreen.pct(owed), null));
        List<Tick> ticks = Double.isFinite(target) ? List.of(new Tick(target, Palette.TEXT_HEAD, 2, "aims for "
                + BuildScreen.pct(target), "The equity share its register aims for, which moves with how profitable it is.")) : List.of();
        VBox c = ratioColumn(320, 360, "HOW IT IS FINANCED", segmentBar(parts, Math.max(1, owners + owed), ticks, 0, 12),
                key(List.of(keyPart(Palette.BUSINESS, "its owners", BuildScreen.pct(owners)),
                        keyPart(Palette.MONEY, "its lenders and suppliers", BuildScreen.pct(owed)))));
        return c;
    }

    /**
     * FOR ITS SHAREHOLDERS (UX21): four figures of a share as the month closed, in the strip's look - earnings a share and the dividend a share
     * (the month's, the dividend's total under it), the price over a year's earnings at this month's, and the price over the book (the book a
     * share under it). Every one is SectorBooks.shareFigures()'s; null where the books have no share to count (a company not listed, or a
     * month not run since a load).
     */
    javafx.scene.layout.GridPane forShareholders(Sector sector, SectorBooks.SectorMonth now) {
        SectorBooks.Shares s = ui.game.getSectorBooks().shares(sector.key());
        SectorBooks.ShareFigures f = SectorBooks.shareFigures(s, now);
        if (f == null || Equity.indexOf(sector.key()) < 0) return null;
        javafx.scene.layout.GridPane strip = PanelPieces.figures(List.of(
                PanelPieces.Figure.of("EARNINGS A SHARE", shareWords(f.earnings(), "$"), f.earnings() < 0 ? Palette.BAD : Palette.TEXT_HEAD, "the month"),
                PanelPieces.Figure.of("DIVIDEND A SHARE", shareWords(f.dividend(), "$"), Palette.TEXT_HEAD, "the month; " + m(s.dividend()) + " in all"),
                PanelPieces.Figure.of("PRICE, EARNINGS", shareWords(f.priceToEarnings(), "x"), Palette.TEXT_HEAD, "a year at this month's"),
                PanelPieces.Figure.of("PRICE, BOOK", shareWords(f.priceToBook(), "x"), Palette.TEXT_HEAD, "book " + shareWords(f.book(), "$") + " a share")));
        strip.setId("sector.shares.figures");
        return strip;
    }

    /** The marks of ITS SHARE's ladder, in the order they are drawn: the bid, the ask, the quote, the last trade and fair value - each with its price, NaN where the book has none. */
    List<ShareLadder.Mark> ladderMarks(int company) {
        Exchange market = ui.game.getExchange();
        double bid = market.bestBid(company), ask = market.bestAsk(company);
        boolean traded = market.hasTraded(company);
        double price = market.price(company), fairValue = market.fair(company);
        boolean dear = price > fairValue * (1 + Exchange.BUYBACK_TOLERANCE), cheap = price < fairValue * (1 - Exchange.BUYBACK_TOLERANCE);
        return List.of(
                new ShareLadder.Mark("bid", bid > 0 ? bid : Double.NaN, Palette.MONEY),
                new ShareLadder.Mark("ask", ask > 0 ? ask : Double.NaN, Palette.MONEY),
                new ShareLadder.Mark("quote", price, dear ? Palette.WARN : cheap ? Palette.GOOD : Palette.TEXT_HEAD),
                new ShareLadder.Mark("last", traded ? market.bookOf(company).lastPrice() : Double.NaN, Palette.BUILDING),
                new ShareLadder.Mark("fair value", fairValue, Palette.ACCENT));
    }

    /** What the share's return, yield and buy-back say under the ladder: "returns 5.0% a year at the price · yields 2.0% · bought back 0.01%"; the last is left out in a month nothing was bought back. */
    static String returnsWords(double expectedReturn, double yield, double boughtBack) {
        return String.format("returns %.1f%% a year at the price · yields %.1f%%", unsigned0(expectedReturn * 100, 1), unsigned0(yield * 100, 1))
                + (boughtBack > 0 ? String.format(" · bought back %.2f%%", boughtBack * 100) : "");
    }

    /**
     * ITS SHARE (UX21): the share as a ladder - the bid and the ask as a band on one line, the quote, the last trade and fair value as marks,
     * each with its price - under it what it returns, yields and had bought back, who holds it as one bar with its key, and behind "Order book"
     * the strip of every figure the owners card says, the order book's rows and the share's history. Everything is the register's and the
     * exchange's (the owners card's own reads: ownersCard() stays for the Bank's Owners page). Null with no shares.
     */
    VBox shareCard(Sector sector, SectorBooks.SectorMonth now) {
        int company = Equity.indexOf(sector.key());
        Equity register = ui.game.getEquity();
        if (company < 0 || register.getShares(company) <= 0) return null;
        Exchange market = ui.game.getExchange();
        double price = market.price(company);
        String key = "share:" + company;
        boolean opened = detailsOpen.contains(key);

        // The head: the owners' policy behind its (i), and the fold's switch at the right.
        Label toggle = Kept.label("Order book " + (opened ? "▾" : "▸"));
        toggle.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-cursor: hand;");
        toggle.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(toggle.onMouseClickedProperty(), e -> {
            if (!detailsOpen.remove(key)) detailsOpen.add(key);
            ui.redraw();
        });
        VBox card = card(head("ITS SHARE", ownersPolicy(company), toggle));
        double volume = market.getVolume(company);
        card.getChildren().add(Kept.scope("worth", () -> caption(m(market.marketCap(register, company)) + " at the quote · "
                + (volume > 0 ? String.format("%,.0f shares traded this month", volume) : "none traded this month") + " · " + market.quoteWords(company),
                Palette.TEXT_LABEL)));

        // The ladder.
        ShareLadder ladder = Kept.of(ShareLadder.class, ShareLadder::new);
        ladder.set(ladderMarks(company));
        ladder.setId("sector.ladder");
        card.getChildren().add(ladder);
        double bid = market.bestBid(company), ask = market.bestAsk(company);
        // ...a mark the book has not is said in words, since the ladder does not draw it.
        List<String> gone = new ArrayList<>();
        if (!(bid > 0)) gone.add("no bid");
        if (!(ask > 0)) gone.add("no ask");
        if (!market.hasTraded(company)) gone.add("it has not traded yet");
        if (!gone.isEmpty()) card.getChildren().add(Kept.scope("missing", () -> caption(String.join(" · ", gone), Palette.TEXT_MUTED)));
        Label returns = caption(returnsWords(market.expectedReturn(company, price), market.yieldAt(register, company, price),
                register.boughtBackShare(company)), Palette.TEXT_BODY);
        returns.setId("sector.share.returns");
        card.getChildren().add(returns);

        // Who holds it.
        double abroad = register.foreignShare(company);
        double onDesk = company == Equity.BANK ? 0 : register.deskShare(company);
        double home = Math.max(0, 1 - abroad - register.deskShare(company));
        card.getChildren().add(Kept.scope("holders head", () -> caption("who holds it", Palette.TEXT_LABEL)));
        List<Segment> held = List.of(
                new Segment(home, Palette.PEOPLE, false, null, null, "the city's households  " + BuildScreen.pct(home), null),
                new Segment(abroad, Palette.ORE, false, null, null, "held abroad  " + BuildScreen.pct(abroad), null),
                new Segment(onDesk, Palette.MONEY, false, null, null, "on the bank's trading desk  " + BuildScreen.pct(onDesk), null));
        card.getChildren().add(segmentBar(held, 1, List.of(), 0, 14));
        javafx.scene.layout.FlowPane heldKey = key(List.of(
                Kept.scope("held:home", () -> keyPart(Palette.PEOPLE, "the city's households", BuildScreen.pct(home))),
                Kept.scope("held:abroad", () -> keyPart(Palette.ORE, "abroad", BuildScreen.pct(abroad))),
                Kept.scope("held:desk", () -> keyPart(Palette.MONEY, "the bank's desk", BuildScreen.pct(onDesk)))));
        heldKey.setId("sector.share.held");
        card.getChildren().add(heldKey);
        // Kept (KP4): a note that comes and goes is a scope of its own, so it shifts no other note's node.
        if (!market.isOpen()) {
            card.getChildren().add(Kept.scope("desk closed", () -> caption("The bank's desk is not posting: it has no capital to trade with. "
                    + "Everybody else still can, and a seller with no buyer waits.", Palette.TEXT_MUTED)));
        }
        double split = market.getSplit(company);
        if (split > 1) {
            card.getChildren().add(Kept.scope("split", () -> caption(String.format("Split %,.0f for one this month: every holder's count by %,.0f, "
                    + "the price by the inverse.", split, split), Palette.TEXT_MUTED)));
        } else if (split > 0) {
            card.getChildren().add(Kept.scope("consolidated", () -> caption(String.format("Consolidated one for %,.0f this month: every holder's count by "
                    + "the inverse, the price by %,.0f.", 1 / split, 1 / split), Palette.TEXT_MUTED)));
        }

        // The fold: every figure of the owners card, the order book and the share's history, in place.
        if (opened) {
            card.getChildren().add(Kept.scope("fold", () -> {
                VBox inside = Kept.column(Palette.GAP_LOOSE, marketStrip(company, now.equity(), now.dividendsPaid()), orderBook(market.bookOf(company)));
                Node chart = Kept.scope("chart", () -> sharePriceChart(company));
                if (chart != null) inside.getChildren().add(chart);
                return inside;
            }));
        }
        return card;
    }

    /**
     * A share's price ladder (UX21), a picture of the game's own: one line, the bid and the ask as a band on it, and a mark on it for each of
     * the bid, the ask, the quote, the last trade and fair value, each labelled with its price in the mark's colour. A label stands over (the
     * bid and the ask) or under its mark, in one of three lanes, and moves along its lane or to another when its neighbour's is in the way, so no
     * two labels lie over one another. Its children are its own, made once with new (Kept).
     */
    static final class ShareLadder extends javafx.scene.layout.Pane {
        /** One mark: its name, its price (NaN: not on the book, not drawn) and its colour. */
        record Mark(String name, double at, String colour) {
            /** The words of its label: "bid $17,704". */
            String words() { return name + " " + unitPrice(at); }
        }

        private static final double LANE = 15, ZONE = 18, BAND = 10, GAP = 8, HEIGHT = 3 * LANE + ZONE;
        /** The lanes a mark's label may stand in, best first: 0 over the line, 1 and 2 under it. */
        private static final int[][] LANES = { { 0, 1, 2 }, { 0, 1, 2 }, { 1, 2, 0 }, { 1, 2, 0 }, { 1, 2, 0 } };
        private List<Mark> marks = List.of();
        private double lo, hi = 1;
        private final Region track = new Region(), band = new Region();
        private final List<Region> ticks = new ArrayList<>();
        private final List<Label> labels = new ArrayList<>();

        ShareLadder() {
            getChildren().addAll(track, band);
            for (int i = 0; i < LANES.length; i++) {
                Region tick = new Region();
                Label label = Kept.newLabel();   // an absent mark's empty skin text holds no old bounds
                label.setMinWidth(Region.USE_PREF_SIZE);
                ticks.add(tick);
                labels.add(label);
                getChildren().addAll(tick, label);
            }
            track.setStyle("-fx-background-color: " + Palette.CONTROL + ";");
            setMinHeight(HEIGHT);
            setPrefHeight(HEIGHT);
            setMaxHeight(HEIGHT);
            setMaxWidth(Double.MAX_VALUE);
        }

        /** The marks as they stand now, the five of them in the order the ladder draws them; the scale is their least and greatest with a margin. */
        void set(List<Mark> now) {
            marks = now;
            double least = Double.POSITIVE_INFINITY, most = Double.NEGATIVE_INFINITY;
            for (Mark m : now) if (Double.isFinite(m.at())) { least = Math.min(least, m.at()); most = Math.max(most, m.at()); }
            double spread = most - least;
            lo = spread > 0 ? least - spread * .06 : Double.isFinite(least) ? least * .98 - (least == 0 ? 1 : 0) : 0;
            hi = spread > 0 ? most + spread * .06 : Double.isFinite(most) ? most * 1.02 + (most == 0 ? 1 : 0) : 1;
            for (int i = 0; i < now.size(); i++) {
                Mark m = now.get(i);
                boolean on = Double.isFinite(m.at());
                ticks.get(i).setStyle("-fx-background-color: " + m.colour() + ";");
                ticks.get(i).setVisible(on);
                labels.get(i).setText(on ? m.words() : "");
                labels.get(i).setStyle(Palette.figure(Palette.SIZE_CAPTION, m.colour()));
                labels.get(i).setVisible(on);
            }
            boolean both = Double.isFinite(now.get(0).at()) && Double.isFinite(now.get(1).at());
            band.setStyle("-fx-background-color: " + Palette.MONEY + "55; -fx-border-color: " + Palette.MONEY + "; -fx-border-width: 1;"
                    + " -fx-background-radius: 3; -fx-border-radius: 3;");
            band.setVisible(both);
            requestLayout();
        }

        /** The marks as the ladder holds them: what the check reads against the register's and the exchange's own. */
        List<Mark> marks() { return marks; }

        @Override protected double computePrefWidth(double height) { return 240; }
        @Override protected double computeMinHeight(double width) { return HEIGHT; }
        @Override protected double computePrefHeight(double width) { return HEIGHT; }

        private double x(double at, double w) { return hi > lo ? w * (at - lo) / (hi - lo) : w / 2; }

        @Override protected void layoutChildren() {
            double w = getWidth(), bandTop = LANE + (ZONE - BAND) / 2;
            track.resizeRelocate(0, bandTop + BAND / 2 - 1, w, 2);
            // HF1: a hidden band, tick or label holds no bounds, as one never drawn: the ladder redrawn the month a mark
            // went off the book is the ladder built new (KeptCheck's signature reads a hidden node's bounds too).
            if (band.isVisible()) {
                double from = x(marks.get(0).at(), w), to = x(marks.get(1).at(), w);
                band.resizeRelocate(Math.min(from, to), bandTop, Math.max(3, Math.abs(to - from)), BAND);
            } else band.resizeRelocate(0, 0, 0, 0);
            double[] laneY = { 0, LANE + ZONE, 2 * LANE + ZONE };
            List<List<double[]>> placed = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
            for (int i = 0; i < marks.size(); i++) {
                if (!Double.isFinite(marks.get(i).at())) {
                    ticks.get(i).resizeRelocate(0, 0, 0, 0);
                    labels.get(i).resizeRelocate(0, 0, 0, 0);
                    continue;
                }
                double at = x(marks.get(i).at(), w);
                ticks.get(i).resizeRelocate(Math.max(0, Math.min(w - 2, at - 1)), LANE, 2, ZONE);
                Label label = labels.get(i);
                double lw = label.prefWidth(-1), lh = label.prefHeight(-1);
                double want = Math.max(0, Math.min(w - lw, at - lw / 2));
                int lane = LANES[i][LANES[i].length - 1];
                double left = want;
                search:
                for (int l : LANES[i]) {
                    List<double[]> row = placed.get(l);
                    List<Double> candidates = new ArrayList<>(List.of(want));
                    for (double[] p : row) { candidates.add(p[1] + GAP); candidates.add(p[0] - GAP - lw); }
                    double best = Double.NaN;
                    for (double c : candidates) {
                        if (c < 0 || c + lw > w || Math.abs(c - want) > lw) continue;
                        boolean clear = true;
                        for (double[] p : row) clear &= !(c < p[1] + GAP - 1e-6 && c + lw > p[0] - GAP + 1e-6);
                        if (clear && (Double.isNaN(best) || Math.abs(c - want) < Math.abs(best - want))) best = c;
                    }
                    if (!Double.isNaN(best)) { lane = l; left = best; break search; }
                }
                placed.get(lane).add(new double[] { left, left + lw });
                label.resizeRelocate(left, laneY[lane] + (LANE - lh) / 2, lw, lh);
            }
        }
    }


    /* =====================================================================
       THE INVESTORS (0.7.30): WHY ISN'T IT BUILDING, AND WHAT WOULD LET IT?

       WHAT THE BUSINESS IS THINKING, which is the one thing about these sectors
       a player cannot see anywhere and can very much act on. Every month each
       business decides whether to expand, and the decision it reached was
       already recorded - it was just never shown outside a one-line banner on
       the land screen.

       Its decision as one card in its kind's icon and colour (it read every
       word that was not "Holding" or "Declined" in green, so "Sold 3 ..." and
       "Could not build ..." read as good news - B7); each of its buildings with
       the first gate that building fails for investors now, as its build card
       says it; what stops it in three tiles; the rules it builds by as chips;
       and the four things the player controls as doors.
       ===================================================================== */

    /** WHAT YOU CONTROL's (i): the old page's last paragraph. */
    static final String CONTROL_INFO = "None of this is yours to set. These are private companies deciding for "
            + "themselves — what you control is the ground they can buy, the tax they pay, the wages they compete "
            + "against and the rate they borrow at.";

    /** The waiting-on-ground alert's (i). */
    static final String WAITING_INFO = "This business wants to build and there is nowhere to put it. It is the one "
            + "refusal on this page you can personally clear — buy a plot at the Land office and it will build next month.";

    void investorPage(VBox page, Sector sector, SectorBooks.SectorMonth now, BuildCard.SectorInvestors si, boolean animate) {

        BusinessInvestment plans = ui.game.getBusinessInvestment();
        BusinessDebtManager credit = ui.game.getEconomyManager().getBusinessDebtManager();
        String key = sector.key();

        // Kept (KP4): each section of the page is a scope of its own, so what one makes shifts none of the next one's nodes.
        /* ------------------------- what it decided ------------------------- */
        page.getChildren().add(Kept.scope("decision", () -> decisionCard(si, animate)));
        if (si.landBlocked()) {
            page.getChildren().add(Kept.scope("waiting", () -> alertLine(Icons.LAND, Palette.WARN, "It is waiting on ground", WAITING_INFO,
                    doorPill("Land office", Icons.LAND, Palette.BUILDING, () -> ui.landScreen.showLandMenu()))));
        }
        /* --------------------------- its buildings --------------------------- */
        page.getChildren().add(Kept.scope("buildings head", () -> sectionHead("ITS BUILDINGS, AND THE FIRST GATE EACH MEETS", "Each building it can "
                        + "put up, with the first gate investors would stop it at now - ore, a licence, staff, land, whether it pays, then whether it "
                        + "carries the interest on its whole cost - the same answer its "
                        + "build card gives. Value added is what one makes less what it uses at today's prices; the "
                        + "investors' estimate is what one would make its owner a month, after wages, at the sector's "
                        + "operating rate.",
                hint("a row opens it on Build"))));
        page.getChildren().add(Kept.scope("buildings", () -> buildingsList(BuildCard.sectorBuildings(ui.game, sector))));

        /* ------------- for its shareholders, and its share (UX21; its owners' card's reads, the Bank's Owners page's still) ------------- */
        javafx.scene.layout.GridPane figures = Kept.scope("holders", () -> forShareholders(sector, now));
        if (figures != null) page.getChildren().add(figures);
        VBox share = Kept.scope("share", () -> shareCard(sector, now));
        if (share != null) page.getChildren().add(share);

        /* ------------------------- its equipment (R5) ------------------------- */
        // The section appears when the model has a known piece to show for a stack.
        List<ResearchView.PieceRow> equipment = ResearchView.equipment(ui.game, key);
        if (!equipment.isEmpty()) {
            page.getChildren().add(Kept.scope("equipment head", () -> sectionHead("ITS EQUIPMENT", EQUIPMENT_INFO, null)));
            page.getChildren().add(Kept.scope("equipment", () -> equipmentCards(equipment)));
        }

        /* ------------------------- and what stops it ------------------------- */
        int lossMonths = plans.getLossMonths(key);
        int limit = BusinessInvestment.RETIREMENT_LOSS_MONTHS;
        boolean nothingToSell = sector.buildingsStanding() <= 0;
        page.getChildren().add(Kept.scope("stops head", () -> sectionHead("WHAT STOPS IT", null, null)));
        page.getChildren().add(Kept.scope("tiles", () -> {
            boolean narrow = StatementView.narrow();
            GridPane tiles = equalColumns(narrow ? 2 : 3, Palette.GAP_LOOSE);
            tiles.add(tile("CASH IT CAN SPEND", figure(m(now.cash()), Palette.SIZE_LEAD, now.cash() < 0 ? Palette.BAD : Palette.TEXT_HEAD),
                    now.cash() < 0 ? "overdrawn" : "its own, before it borrows", null, null), 0, 0);
            boolean blocked = credit.isBorrowingBlocked(key);
            tiles.add(tile("CAN IT BORROW THE REST", figure(blocked ? "no" : "yes", Palette.SIZE_LEAD, blocked ? Palette.BAD : Palette.GOOD),
                    blocked ? "ban, " + credit.getBlockedMonths(key) + " months left" : "no ban: at its own rate, within the bank's limits",
                    blocked ? Palette.BAD : null, null), 1, 0);
            String losingWords = lossMonths == 0 ? "none"
                    : lossMonths >= limit ? (nothingToSell ? "nothing left to sell" : "selling buildings back")
                    : lossMonths + " of " + limit;
            HBox pipRow = Kept.row(10, pips(Math.min(lossMonths, limit), limit,
                    lossMonths >= limit ? Palette.BAD : Palette.WARN, 12),
                    figure(lossMonths == 0 ? "none" : lossMonths + (lossMonths == 1 ? " month" : " months"), Palette.SIZE_BODY + 3,
                            lossMonths >= limit ? Palette.BAD : lossMonths > 0 ? Palette.WARN : Palette.TEXT_HEAD));
            pipRow.setAlignment(Pos.CENTER_LEFT);
            tiles.add(tile("MONTHS LOSING MONEY", pipRow, losingWords, lossMonths >= limit ? Palette.BAD : null,
                    losingInfo(lossMonths, nothingToSell)), narrow ? 0 : 2, narrow ? 1 : 0);
            return tiles;
        }));
        if (lossMonths >= limit) {
            page.getChildren().add(Kept.scope("scrapping", () -> alertLine(Icons.ALERT, nothingToSell ? Palette.WARN : Palette.BAD,
                    nothingToSell ? String.format("%d straight months of losses, and nothing standing to sell: it loses only its interest", lossMonths)
                            : "It is scrapping buildings", losingInfo(lossMonths, nothingToSell), null)));
        }

        /* --------------------------- the rules --------------------------- */
        page.getChildren().add(Kept.scope("rules head", () -> sectionHead("THE RULES IT BUILDS BY", null, null)));
        page.getChildren().add(Kept.scope("rules", () -> {
            javafx.scene.layout.FlowPane rules = Kept.flow(10, 8);
            // ...each rule a scope keyed by its place in the list: the list's shape is the sector's, and the words of a rule move with the month.
            List<String[]> chips = rules(sector, now);
            for (int i = 0; i < chips.size(); i++) {
                final String[] r = chips.get(i);
                rules.getChildren().add(Kept.scope("rule:" + i, () -> rule(r[0], r[1])));
            }
            return rules;
        }));

        /* ------------------------- what you control ------------------------- */
        page.getChildren().add(Kept.scope("control head", () -> sectionHead("WHAT YOU CONTROL", CONTROL_INFO, null)));
        page.getChildren().add(Kept.scope("doors", () -> {
            javafx.scene.layout.FlowPane doors = Kept.flow(18, 8);
            doors.getChildren().addAll(
                    controlDoor(Icons.LAND, "the ground it can buy: Land office", () -> ui.landScreen.showLandMenu()),
                    controlDoor(Icons.POLICY, "the tax it pays: Policy › Taxes", () -> openPolicy("Taxes", "Everything")),
                    controlDoor(Icons.STAFF, "the wages it competes against: Policy › Wages", () -> openPolicy("Wages", "The floor")),
                    controlDoor(Icons.BANK, "the rate it borrows at: Bank › The dials", () -> ui.bankScreen.openCentral(CentralBankScreen.DIALS, CentralDials.RATE)));
            return doors;
        }));
    }

    /** The rules it builds by, as {chip, its old note or null}: the landlords' mortgage tests or everybody else's interest test, the horizon and trend, the population, the headroom, the order rule, and the builders' exception. */
    List<String[]> rules(Sector sector, SectorBooks.SectorMonth now) {
        BusinessInvestment plans = ui.game.getBusinessInvestment();
        BusinessDebtManager credit = ui.game.getEconomyManager().getBusinessDebtManager();
        List<String[]> out = new ArrayList<>();
        boolean landlords = sector == ui.game.getSectors().realEstate();
        if (landlords) {
            /*
             * THE LANDLORDS ARE ASKED THE MORTGAGE LENDER'S QUESTIONS (0.7.11):
             * a down payment from their own funds, and the building's net rent
             * against the mortgage's payment.
             */
            String mortgage = String.format(
                    "An insured mortgage at %.2f%% for the rest, paid off over %d years: the rent it "
                    + "would let for, less its repairs and its property tax, against the payment on the "
                    + "loan with the insurance premium added - read at %.2f%%, the rate less the inflation "
                    + "people expect, never under %.0f%% of it. What its till and its owners cannot put "
                    + "down, it does not build; an order the lender will not carry is trimmed down until "
                    + "it does, and dropped if even one would not.",
                    credit.getInsuredMortgageRate() * 100, Mortgage.MORTGAGE_AMORTIZATION_MONTHS / 12,
                    plans.realTestRate(credit.getInsuredMortgageRate()) * 100,
                    BusinessInvestment.REAL_HURDLE_FLOOR * 100);
            out.add(new String[] {String.format("puts %.0f%% down of its own", (1 - ui.game.getBank().mortgageLoanToCost()) * 100), mortgage});
            out.add(new String[] {String.format("rent covers the mortgage %.2f×", Mortgage.MORTGAGE_DEBT_COVERAGE), mortgage});
        } else {
            out.add(new String[] {String.format("earns %.2f× its interest", BusinessInvestment.PROFIT_OVER_INTEREST),
                    String.format("At %.2f%%: this sector's own rate of %.2f%% less the inflation people expect, never "
                            + "under %.0f%% of it, on its whole cost, whether its cash or a loan pays. A plan that fails "
                            + "this is trimmed down until it passes, and dropped if even one unit cannot carry it.",
                            plans.realTestRate(now.rate()) * 100, now.rate() * 100,
                            BusinessInvestment.REAL_HURDLE_FLOOR * 100)});
        }
        out.add(new String[] {String.format("plans %.0f-%.0f mo ahead off a %d-mo trend",
                BusinessInvestment.PLANNING_HORIZON, BusinessInvestment.HORIZON_MOST, BusinessInvestment.TREND_WINDOW),
                String.format("An order is sized for the demand %.0f months past its opening, or as long past it as its "
                        + "buildings take to build, up to %.0f.", BusinessInvestment.PLANNING_HORIZON,
                        BusinessInvestment.HORIZON_MOST)});
        /*
         * PEOPLE A MONTH, not a percentage. getPopulationGrowth() is the average
         * monthly CHANGE in headcount over the window - the first draft of this
         * line multiplied it by a hundred and printed "-25,063.64% a month",
         * which is the kind of figure that makes a player distrust every other
         * number on the screen.
         */
        double trend = plans.getPopulationGrowth();
        out.add(new String[] {(trend >= 0 ? "+" : "-") + people(Math.abs(trend)) + " people a month",
                "Population is moving this much a month on that window, which is the demand every one of these "
                + "plans is drawn against."});
        out.add(new String[] {String.format("builds to %.0f%% spare", BusinessInvestment.TARGET_HEADROOM * 100), null});
        /*
         * EVERY BUSINESS MAY BUILD AHEAD (BA1, 2026-11-02). Until BA1 the
         * landlords held at most twelve months of the builders' work on site
         * and everybody else one order at a time; neither cap is left
         * (BusinessInvestment, EVERY BUSINESS MAY BUILD AHEAD). The line says
         * how many orders the sector holds and how far ahead the longest of
         * them opens, both the model's (ordersOnSite(), monthsAheadOf()).
         */
        int orders = plans.ordersOnSite(sector.key());
        double ahead = plans.monthsAheadOf(sector.key(), ui.game.getBuildingOutputAtEveryPost());
        out.add(new String[] {orders == 0 ? "no orders on site"
                        : String.format("%d order%s on site · %s", orders, orders == 1 ? "" : "s",
                                Double.isNaN(ahead) ? "none waiting"
                                        : ahead >= Double.MAX_VALUE ? "stalled"
                                        : String.format("the last ≈ %.1f mo out", ahead)),
                "No business is held to one order, or to months of the builders' work. Every order pays the price of "
                        + "a point, which rises with the work queued - each building of an order priced on the queue "
                        + "the ones before it leave - and has to earn the interest on its cost over the months until "
                        + "the builders reach it. While contracts are dear, a business asks the premium of an order once "
                        + "more before placing it, since it could wait for them to be cheap. A flood of orders makes the "
                        + "next one dearer and later, until the orders stop."});
        if (sector == ui.game.getSectors().construction()) {
            out.add(new String[] {String.format("expands past %.0f months of backlog",
                            BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING),
                    String.format("The builders are the exception: they expand off their order book rather than off "
                            + "population, and only once it is more than %.0f months deep.",
                            BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING)});
        }
        return out;
    }

    /** The LOSING tile's (i): where it stands against the rule, in the rule's own number (B9's "six" was a literal). */
    static String losingInfo(int lossMonths, boolean nothingToSell) {
        int limit = BusinessInvestment.RETIREMENT_LOSS_MONTHS;
        if (lossMonths >= limit) {
            return nothingToSell
                    ? String.format("%d straight months of losses, so this business has stopped expanding and would be "
                    + "selling - but nothing of it is standing, so there is nothing to sell. It loses only the interest "
                    + "on what it owes, and a single profitable month resets the count.", limit)
                    : String.format("%d straight months of losses, so this business has stopped expanding and started "
                    + "selling. It sheds capacity it is not using — anything over %.0f%% slack — and never more than "
                    + "%.0f%% of what it owns in one month, so the retreat takes a while and is visible while it happens.",
                    limit, BusinessInvestment.RETIREMENT_SLACK * 100, BusinessInvestment.MAX_RETIREMENT_FRACTION * 100);
        }
        if (lossMonths > 0) {
            return String.format("At %d it stops expanding and starts selling buildings back. It is at %d. A single "
                    + "profitable month resets the count.", limit, lossMonths);
        }
        return String.format("A business that loses money for %d straight months stops expanding and starts selling its "
                + "buildings back to the city. This one is not close.", limit);
    }

    /**
     * Its decision as a card, 56 high: the kind's icon in a square, the kind
     * in a word, and the word whole; Retail's bank branches a second line;
     * a "Built" month flashing once with what it built.
     */
    VBox decisionCard(BuildCard.SectorInvestors si, boolean animate) {
        // Construction › (UX21): the way to the queue the word counts, Build's construction page (ConstructionScreen), at the right of its first row.
        Node door = Kept.scope("construction", () -> {
            HBox pill = doorPill("Construction", Icons.BUILD, Palette.BUILDING, () -> ui.constructionScreen.show());
            pill.setId("sector.construction");
            return pill;
        });
        VBox card = investorsLine(si, animate, 30, "10 14 10 12", door);
        card.setMinHeight(56);
        if (si.word().isEmpty()) {
            // Kept (KP4): a note that comes and goes is a scope of its own.
            card.getChildren().add(Kept.scope("no word", () -> caption("The latest investment decision appears here after a month runs and is saved with the city.",
                    Palette.TEXT_MUTED)));
        }
        return card;
    }

    /**
     * Each building it can put up (UX21, the panel's page and the wide page's alike): a row each - its icon, its name and how many stand and are
     * on site, "adds $X a month; its investors reckon $Y", at the right a tick "every gate" or the first gate it stops at with its figure, and
     * under that the Fit pill where a piece is known and a building is left to fit. A row opens its category on Build.
     */
    VBox buildingsList(List<BuildCard.Investors> weighed) {
        BuildingManager bm = ui.game.getBuildingManager();
        // The buildings the investors list that the Build menu has a template for, in their order.
        List<BuildCard.Investors> shown = new ArrayList<>();
        List<BuildingsTemplate> templates = new ArrayList<>();
        for (BuildCard.Investors inv : weighed) {
            BuildingsTemplate t = null;
            for (BuildingsTemplate x : bm.getTemplates()) if (x.getName().equals(inv.building())) { t = x; break; }
            if (t == null) continue;
            shown.add(inv);
            templates.add(t);
        }
        // Kept (KP4): the words of a sector with nothing on the Build menu and the rows of one with buildings are each a scope of their own,
        // since the rows' box carries a style the words' does not.
        if (shown.isEmpty()) return Kept.scope("none", () -> Kept.column(0, caption("No building of its own on the Build menu.", Palette.TEXT_MUTED)));
        return Kept.scope("rows", () -> buildingRows(shown, templates));
    }

    /** What a building adds and what its investors reckon, as a row's second line: "adds $3.76B a month; its investors reckon $1.07B a month"; with one of them not measured, the other alone. */
    String addsWords(BuildingsTemplate t, BuildCard.Investors inv) {
        double added = valueAddedOf(t);
        String adds = Double.isFinite(added) ? "adds " + m(added) + " a month" : null;
        String reckon = Double.isFinite(inv.estimate()) ? "its investors reckon " + m(inv.estimate()) + " a month" : null;
        return adds == null ? reckon == null ? "—" : reckon : reckon == null ? adds : adds + "; " + reckon;
    }

    /** The first gate a building fails, or that it passes every one: each a scope of its own, drawn at the right of its row. */
    private Node gateOf(BuildCard.Investors inv) {
        return Kept.scope(inv.own() == null ? "passes" : "fails", () -> {
            if (inv.own() == null) {
                HBox ok = Kept.row(6, icon(Icons.TICK, Palette.GOOD, 13), caption("every gate", Palette.GOOD));
                ok.setAlignment(Pos.TOP_RIGHT);
                ok.setId("sector.invest.gate");
                return ok;
            }
            Label why = caption(ui.buildScreen.gateWords(inv.own()), Palette.WARN);
            why.setMinWidth(0);
            HBox no = Kept.row(6, icon(gateIcon(inv.own().kind()), Palette.WARN, 13), why);
            no.setAlignment(Pos.TOP_RIGHT);
            no.setId("sector.invest.gate");
            return no;
        });
    }

    /** The buildings, a row each (UX21): the same in the panel's column and at the wide page's width; a click opens the building's category on Build. */
    private VBox buildingRows(List<BuildCard.Investors> shown, List<BuildingsTemplate> templates) {
        BuildingManager bm = ui.game.getBuildingManager();
        boolean narrow = StatementView.narrow();
        VBox box = Kept.column(0);
        for (int n = 0; n < shown.size(); n++) {
            final BuildCard.Investors inv = shown.get(n);
            final BuildingsTemplate t = templates.get(n);
            final boolean first = n == 0;
            box.getChildren().add(Kept.scope("building:" + t.getName(), () -> {
                BuildAdvice.Category cat = BuildAdvice.categoryOf(t.getCategory());
                Label name = Kept.label(t.getName());
                name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
                name.setMinWidth(Region.USE_PREF_SIZE);
                Label count = Kept.label(buildingCount(bm.getQuantity(t.getId()), inv.onSite()));
                count.setStyle(Palette.words(Palette.SIZE_CAPTION, inv.onSite() > 0 ? Palette.BUILDING : Palette.TEXT_LABEL));
                count.setMinWidth(Region.USE_PREF_SIZE);
                // ...the name and its count wrap as two pieces, the line under them as words.
                javafx.scene.layout.FlowPane who = Kept.flow(8, 0);
                who.getChildren().addAll(name, count);
                Label adds = caption(addsWords(t, inv), Palette.TEXT_LABEL);
                adds.setMinWidth(0);
                VBox left = Kept.column(2, who, adds);
                left.setMinWidth(0);
                HBox.setHgrow(left, Priority.ALWAYS);
                // The gate at the right, as wide as a third of the page lets it be.
                Node gate = Kept.scope("gate", () -> {
                    VBox g = Kept.column(4, gateOf(inv));
                    g.setAlignment(Pos.TOP_RIGHT);
                    g.setMaxWidth(narrow ? 170 : 320);
                    return g;
                });
                HBox top = Kept.row(10, iconSquare(cat == null ? Icons.SECTOR : Icons.ofCategory(cat.name()), Palette.BUSINESS, 24, 14), left, gate);
                top.setAlignment(Pos.TOP_LEFT);
                VBox row = Kept.column(4, top);
                // ...and under them, at the right, the player's Fit where a piece is known and a building is left to fit (R1b): its own scope (fitPill()).
                Node fit = fitPill(t);
                if (fit != null) {
                    row.getChildren().add(Kept.scope("fit", () -> {
                        HBox r = Kept.row(0, spring(), fit);
                        r.setAlignment(Pos.CENTER_RIGHT);
                        return r;
                    }));
                }
                row.setId("sector.invest.row");
                row.setStyle("-fx-padding: 8 0 8 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: " + (first ? 0 : 1) + " 0 0 0; -fx-cursor: hand;");
                Kept.give(row.onMouseClickedProperty(), e -> {
                    if (cat != null) ui.buildScreen.openCategory(cat.name());
                });
                return row;
            }));
        }
        box.setStyle("-fx-padding: 4 14 4 14; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;");
        return box;
    }

    /** The last fitting refusal or replacement notice, keyed by building, piece and month. */
    private String fitRefusedKey;
    private MoneyText fitRefused;
    private double fitRefusedUnit;
    private int fitRefusedMonth = -1;
    private Game.CityRefit replacementFit;

    /**
     * Show the fitting offer for the first known piece with a building left to fit. The model
     * checks that offer before charging the city. A changed offer appears with its terms for
     * confirmation. A refusal stays on the building's row for the rest of the month.
     *
     * Kept (KP4): a scope keyed by the piece, its words this draw's, its click set at every draw on this draw's template (doorPill() sets, never adds),
     * and the refusal a field read by the draw, so a kept pill is the pill a page built new would draw.
     */
    private Node fitPill(BuildingsTemplate t) {
        int month = ui.game.getMonth();
        double unit = ui.game.getDenomination().getUnit();
        boolean outdatedOffer = replacementFit != null && replacementFit.epoch() != ui.game.moneyEpoch();
        MoneyText words = !outdatedOffer && fitRefusedMonth == month && fitRefusedKey != null && fitRefusedKey.startsWith(t.getId() + ":")
                ? (fitRefusedUnit == unit ? fitRefused : fitRefused.scaled(fitRefusedUnit / unit)) : null;
        String notice = words == null ? null : words.render(ui.game.getCurrency());
        BuildingsStacks stack = ui.game.getBuildingManager().getStack(t);
        if (stack == null || !stack.hasUnfitted()) return notice == null ? null : caption(notice, Palette.WARN);
        // Known as the city knows it (R5, R2's star 8): history's month, or the month the city found the piece first (Equipment.knownAt(), as ResearchView reads it).
        for (Equipment piece : t.getEquipment()) {
            if (!piece.knownAt(month, ui.game.getResearch()) || stack.getUnfitted(piece.getId()) - ui.game.getFittings().onSite(t.getId(), piece.getId()) <= 0) continue;
            String key = t.getId() + ":" + piece.getId();
            boolean confirming = notice != null && key.equals(fitRefusedKey) && replacementFit != null;
            Game.CityRefit offer = confirming ? replacementFit : ui.game.quoteCityRefit(t, piece.getId());
            double cost = offer.cost();
            return Kept.scope("fit:" + piece.getId(), () -> {
                String label = (confirming ? "Confirm " : "Fit ") + piece.getName()
                        + (Double.isFinite(cost) ? " - " + unitPrice(cost) : "");
                HBox pill = doorPill(label, Icons.BUILD, Palette.BUILDING, () -> {
                    Game.CityRefitResult result = ui.game.placeCityRefit(Kept.press(), offer);
                    MoneyText why = result.refusal();
                    replacementFit = why == null ? result.replacement() : null;
                    if (replacementFit != null) why = MoneyText.text("The fitting offer changed. Confirm the new offer.");
                    fitRefusedKey = why == null ? null : key;
                    fitRefused = why;
                    fitRefusedUnit = ui.game.getDenomination().getUnit();
                    fitRefusedMonth = ui.game.getMonth();
                    showSectorMenu();
                });
                String terms = fittingTerms(offer);
                if (!terms.isEmpty()) Kept.tip(pill, terms, 400);
                VBox box = Kept.column(2, pill);
                if (notice != null) box.getChildren().add(Kept.scope("refused",
                        () -> caption(confirming ? notice + "\n" + terms : notice, Palette.WARN)));
                return box;
            });
        }
        return notice == null ? null : caption(notice, Palette.WARN);
    }

    private String fittingTerms(Game.CityRefit offer) {
        if (offer.plan() == null) return "";
        List<String> terms = new ArrayList<>();
        offer.purchases().forEach((good, draw) -> terms.add(BuildScreen.purchaseWords(good, draw)));
        terms.add("Monthly gain " + m(offer.gain()));
        for (JobType job : JobType.values()) {
            long posts = offer.jobs().get(job.ordinal());
            if (posts != 0) terms.add(ui.buildScreen.jobChangeWords(job, posts));
        }
        return String.join(" · ", terms);
    }

    /* =====================================================================
       ITS EQUIPMENT (R5, slice B2; research-design 2.2 and 5.5, mockup 4)

       Equipment is an investment, so it lives on the sector's Investors page, after its
       buildings: a card for each piece the sector's stacks can carry and the city knows -
       what it is, where it came from and, for each kind of building, how many carry it and
       the private fitting verdict on the next one (EquipmentFit.verdict()).
       ResearchView.equipment() supplies the figures and verdict for each card.

       Three of the mockup's four verdicts are drawn: fitted, next (it pays), and not worth
       it yet. The fourth, "won't fit (too few years left)", has no model behind it - the
       verdict weighs the piece's life, not the building's remaining one - so it is left out,
       as the mockup's ranks and "it would pay at wages 30% higher" are.

       Older cities founded with equipment already fitted have no rows in ResearchView.equipment().
       ===================================================================== */

    /** ITS EQUIPMENT's (i): research-design 2.2's rule, in two sentences. */
    static final String EQUIPMENT_INFO = "A piece is fitted only when it pays over its own life: what it saves a month, counted over the "
            + "years it lasts at the sector's real rate of interest, has to cover what it costs at today's prices, and a month's saving has "
            + "to carry the interest on its whole cost, as a new building's does. The business fits one at a time, the one that earns most "
            + "on its cost first, and weighs it against the buildings it would put up instead.";

    /** How a piece's card says its verdict: the word, the line under it (null for none) and the colour of both. */
    private record VerdictWords(String word, String line, String tone) { }

    /**
     * A verdict in words: FITTED "all fitted"; PAYS "next: it pays" with what it earns back over its life against what it costs ("earns back
     * $52k of $68k over 10 years"); NOT_YET "not worth it yet" with the same line, in the warning colour; and where the gain or the cost cannot be
     * had (the tractor's: R2's notes) "its gain cannot be had yet". NOT_KNOWN is no row (ResearchView lists only what the city knows).
     */
    private static VerdictWords verdictWords(EquipmentFit.Verdict v) {
        boolean priced = Double.isFinite(v.earnsBack()) && Double.isFinite(v.cost());
        String line = priced ? "earns back " + m(v.earnsBack()) + " of " + m(v.cost()) + " over " + BuildScreen.yearsWords(v.lifeMonths() / 12.0)
                : "its gain cannot be had yet";
        switch (v.kind()) {
            case FITTED:  return new VerdictWords("all fitted", null, Palette.GOOD);
            case PAYS:    return new VerdictWords("next: it pays", line, Palette.ACCENT);
            case NOT_YET: return new VerdictWords("not worth it yet", line, Palette.WARN);
            default:      return new VerdictWords("not known yet", null, Palette.TEXT_MUTED);
        }
    }

    /**
     * Where a piece came from: "found here, May 1973 · 1.5 years before the world" for one the city's researchers found first, "from abroad,
     * June 1974" for one the world had on history's date (a discovery, or a year later than the founding), and "known since the founding" for the
     * rest. The years are the discovery's own (ResearchView.Discovery.yearsAhead()), one decimal and always "years", as the discovery's flag on City
     * History says them.
     */
    static String originWords(ResearchView.PieceRow row) {
        ResearchView.Discovery from = row.from();
        if (from != null) {
            return from.source() == ResearchView.Source.HERE
                    ? String.format(java.util.Locale.ROOT, "found here, %s · %.1f years before the world", CityCalendar.format(from.month()), from.yearsAhead())
                    : "from abroad, " + CityCalendar.format(from.month());
        }
        Equipment piece = row.piece();
        if (piece.isYear() && piece.knownFrom() > ResearchView.FIRST_MONTH) return "from abroad, " + CityCalendar.format(piece.knownFrom());
        return "known since the founding";
    }

    /** A card for each piece the rows hold, in the order the pieces first appear (a piece is the same on every kind of building that carries it). */
    VBox equipmentCards(List<ResearchView.PieceRow> rows) {
        Map<String, List<ResearchView.PieceRow>> byPiece = new LinkedHashMap<>();
        for (ResearchView.PieceRow r : rows) byPiece.computeIfAbsent(r.piece().getId() + "|" + r.piece().getSince(), k -> new ArrayList<>()).add(r);
        // Kept (R5): each piece a scope keyed by its id, so a piece that comes (a find, the world's date) takes nobody's nodes.
        VBox column = Kept.column(8);
        for (Map.Entry<String, List<ResearchView.PieceRow>> piece : byPiece.entrySet()) {
            column.getChildren().add(Kept.scope("piece:" + piece.getKey(), () -> equipmentCard(piece.getValue())));
        }
        return column;
    }

    /** One piece's card: its name, where it came from, what it does (a find's own words) and a row for each kind of building that carries it. */
    private VBox equipmentCard(List<ResearchView.PieceRow> rows) {
        ResearchView.PieceRow first = rows.get(0);
        ResearchView.Discovery from = first.from();
        Label name = Kept.label(first.piece().getName());
        name.setStyle(Palette.strong(Palette.SIZE_BODY + 1, Palette.TEXT_HEAD));
        name.setMinWidth(Region.USE_PREF_SIZE);
        Label origin = Kept.scope("origin", () -> chip(originWords(first),
                from != null && from.source() == ResearchView.Source.HERE ? Palette.DISCOVERY : Palette.TEXT_LABEL));
        HBox head = Kept.row(10, name, origin);
        head.setAlignment(Pos.CENTER_LEFT);
        VBox card = Kept.column(6, head);
        if (from != null && !from.entry().effect().isBlank()) {
            card.getChildren().add(Kept.scope("effect", () -> caption(from.entry().effect(), Palette.TEXT_MUTED)));
        }
        card.getChildren().add(Kept.scope("rows", () -> equipmentRows(rows)));
        card.setStyle("-fx-padding: 10 14 10 14; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;");
        return card;
    }

    /** A piece's rows, one for each kind of building: its name, how many carry the piece (and how many are being fitted), and the verdict. */
    private GridPane equipmentRows(List<ResearchView.PieceRow> rows) {
        GridPane grid = Kept.grid();
        grid.setHgap(14);
        grid.setVgap(0);
        grid.setMaxWidth(Double.MAX_VALUE);
        double[] widths = { 230, 150, -1 };
        for (double w : widths) {
            javafx.scene.layout.ColumnConstraints c = new javafx.scene.layout.ColumnConstraints();
            if (w > 0) { c.setPrefWidth(w); c.setMinWidth(w * .7); }
            else { c.setHgrow(Priority.ALWAYS); c.setMinWidth(160); }
            Kept.columns(grid).add(c);
        }
        for (int n = 0; n < rows.size(); n++) {
            final ResearchView.PieceRow r = rows.get(n);
            final int at = n;
            // ...each kind of building a scope keyed by its template, so one that comes and goes takes its own nodes.
            Kept.scope("kind:" + r.template().getId(), () -> {
                Label who = Kept.label(r.template().getName());
                who.setWrapText(true);
                who.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
                VBox have = Kept.scope("have", () -> {
                    VBox h = Kept.column(0, caption(String.format("%,d of %,d fitted", r.fitted(), r.buildings()), Palette.TEXT_BODY));
                    if (r.onSite() > 0) h.getChildren().add(Kept.scope("on site", () -> caption(String.format("%,d on site", r.onSite()), Palette.BUILDING)));
                    return h;
                });
                VerdictWords say = verdictWords(r.verdict());
                VBox verdict = Kept.scope("verdict", () -> {
                    Label word = Kept.label(say.word());
                    word.setStyle(Palette.strong(Palette.SIZE_BODY, say.tone()));
                    word.setMinWidth(Region.USE_PREF_SIZE);
                    VBox v = Kept.column(0, word);
                    if (say.line() != null) v.getChildren().add(Kept.scope("line", () -> caption(say.line(), say.tone())));
                    return v;
                });
                Node[] cells = { who, have, verdict };
                for (int i = 0; i < cells.length; i++) {
                    javafx.scene.layout.StackPane cell = Kept.stack(cells[i]);
                    javafx.scene.layout.StackPane.setAlignment(cells[i], Pos.CENTER_LEFT);
                    cell.setMinHeight(34);
                    cell.setStyle("-fx-padding: 4 0 4 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;");
                    grid.add(cell, i, at);
                }
            });
        }
        return grid;
    }

    /** A gate's icon: the deposit's pick, the licence's cap, the staffing test's person, the land, the money - and the bank for the interest on its whole cost (0.7.122). */
    static String gateIcon(BuildCard.GateKind k) {
        switch (k) {
            case DEPOSIT:  return Icons.PICK;
            case LICENCE:  return Icons.EDUCATION;
            case STAFFING: return Icons.STAFF;
            case LAND:     return Icons.LAND;
            case INTEREST: return Icons.BANK;
            case LENDER:   return Icons.BANK;
            default:       return Icons.COIN;
        }
    }

    /** One of WHAT STOPS IT's tiles: its name, its figure, a line, a colour for its edge when it is the stop, and an (i). */
    static VBox tile(String name, Node figure, String line, String edge, String info) {
        // Kept (KP4): a scope of its own, keyed by its name (the three tiles are three different shapes of figure).
        return Kept.scope("tile:" + name, () -> {
            Node top = head(name, info, null);
            VBox t = Kept.column(4, top, figure, caption(line, Palette.TEXT_MUTED));
            t.setMaxWidth(Double.MAX_VALUE);
            t.setMinHeight(80);
            t.setStyle("-fx-padding: 10 14 10 14; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;"
                    + " -fx-border-radius: 8; -fx-border-color: " + (edge == null ? Palette.EDGE : edge) + ";");
            return t;
        });
    }

    /** A rule as a chip, with its old note behind an (i). */
    static HBox rule(String text, String info) {
        // Kept (KP4): the row in a scope of its own, and its (i), which a rule has only sometimes, in another.
        return Kept.scope("rule", () -> {
            Label c = chip(text, Palette.TEXT_LABEL, Palette.SIZE_LABEL);
            HBox r = Kept.row(Palette.GAP_TIGHT, c);
            if (info != null) r.getChildren().add(Kept.scope("info", () -> infoButton(info, true)));
            r.setAlignment(Pos.CENTER_LEFT);
            return r;
        });
    }

    /** A door to a control the player holds: its icon, and where it goes. */
    static HBox controlDoor(String svg, String words, Runnable go) {
        // Kept (KP4): a scope of its own, keyed by its words.
        return Kept.scope("controlDoor:" + words, () -> {
            HBox d = Kept.row(6, icon(svg, Palette.ACCENT, 14), door(words, Palette.ACCENT, go));
            d.setAlignment(Pos.CENTER_LEFT);
            return d;
        });
    }

    /** Policy, on one of its pages, at its top. */
    void openPolicy(String area, String page) {
        ui.policyScreen.policyArea = area;
        ui.policyScreen.policyPage = page;
        ui.policyScreen.dropProposal();
        ui.innerScrollAt.remove("showPolicyMenu:body");
        ui.policyScreen.showPolicyMenu();
    }

    /* =====================================================================
       OPERATIONS (0.7.30): INPUTS → THE PLANT → OUTPUTS

       The question: what goes in, what does the plant make of it, and what
       holds it back? SectorFlow's figures as a flow - each good bought with
       the city's part and the world's, the services by name; the plant as a
       ring of the rate it runs at and the six throttles that multiply to it,
       the thinnest in amber; each good made against what it could make, sold
       here, shipped, into stock or idled - and under it the sector's own
       lines as a grid (Sector.ownLines()), with the whole old page behind
       "details". The page said output was cut by the thinnest of five; it is
       all six multiplied (B3), and a business with nothing standing has no
       rate at all (B4).

       THE SECTOR WRITES ITS OWN PAGE, since the sector template (2026-09-11):
       Sector.operations(Game) returns the lines, as data, and the console
       printer reads them. Since 0.7.30 the screen draws the factory's block
       (plantLines()) as the flow, from SectorFlow's figures - SectorFlowCheck
       holds them to the same reads - its own lines (ownLines()) as the grid,
       and the whole list in the fold, where the screen and the console read
       the same lines and cannot disagree.
       ===================================================================== */

    /** The flow's money and units: which month each is (SectorFlow's two months). */
    static final String FLOW_INFO = "Each row's money is the month the books closed on - the Income page's - and its "
            + "units the month the plants just ran, the figures the operations page has always shown. In a city that "
            + "is not changing fast the two agree; a row's money is not its units times today's price. Right after a "
            + "city is loaded the units are not counted until a month runs: they are not saved.";

    /**
     * THE MONTH (UX21; was Operations, which stays a door to it): the picture first - every sector's (UX25: the refinery's, a materials
     * industry's, or SectorView's for the rest) - then the month's rows and its ring (the flow card's, which no longer draws a Sankey
     * since the picture carries every figure it drew), what holds the plant, its buildings, and the rest of what the page has always drawn.
     */
    void monthPage(VBox page, Sector sector, boolean animate) {
        // Kept (KP4): every panel is a scope of its own, so one that comes or goes (the refinery's picture, a fold, a division's
        // cards) shifts no node of another; the page itself is a scope keyed by the business, so no other business's panel is
        // ever handed to this one.
        // Every other sector's month as a picture, first (UX25): THE MONTH · THE PLANTS, THE SHOPS, THE KITCHENS...
        // The landlords' homes first (REU1): THE MONTH · THE HOMES, every form's homes by who holds them, the parking, the cells and the
        // table - the Industry-style picture Jerus asked Real Estate to have (★4); their money picture follows it.
        if (sector instanceof ham.citybuildersim.sectors.RealEstate) page.getChildren().add(Kept.scope("homes", () -> housingCard(HousingView.of(ui.game))));
        if (SectorView.covers(sector)) page.getChildren().add(Kept.scope("picture", () -> sectorCard(SectorView.of(ui.game, sector))));
        // The refinery as a picture first (0.7.95): OPERATIONS · THE REFINERY.
        if (sector instanceof ham.citybuildersim.sectors.Refining) {
            page.getChildren().add(Kept.scope("refinery", () -> refineryCard(RefineryView.of(ui.game))));
        }
        // ...and the oil industry on the wells' page (0.7.96): OPERATIONS · THE OIL INDUSTRY.
        if (sector instanceof ham.citybuildersim.sectors.Oil) {
            page.getChildren().addAll(Kept.scope("oil", () -> oilPanels(OilView.of(ui.game))));
        }
        // ...and the nine materials industries' pictures (0.7.143): OPERATIONS · THE MATERIALS INDUSTRIES.
        if (IndustryView.covers(sector)) {
            page.getChildren().add(Kept.scope("industry", () -> industryCard(IndustryView.of(ui.game, sector))));
        }
        // ...and Freight's divisions on its page (FR4): OPERATIONS · FREIGHT. A scope a division: the one picked shares no node with the last.
        if (sector instanceof ham.citybuildersim.sectors.Freight) {
            page.getChildren().addAll(Kept.scope("freight:" + freightDivision, () -> freightPanels(FreightView.of(ui.game))));
        }
        SectorFlow.Flow flow = SectorFlow.of(ui.game, sector);
        page.getChildren().add(Kept.scope("flow", () -> flowCard(sector, flow, animate)));
        // ...WHAT HOLDS THE PLANT: the six throttles as tiles, the binding one lit (UX21); a business with nothing standing, and the landlords (whose
        // ring is their homes let, with no throttles), draw none.
        SectorFlow.Plant plant = flow.plant();
        if (!plant.none() && !Double.isFinite(plant.let())) page.getChildren().add(Kept.scope("holds", () -> holdsCard(plant)));
        // ...and ITS BUILDINGS: a row for each of the templates it owns.
        List<BuildingsTemplate> mine = buildingsOf(sector);
        if (!mine.isEmpty()) page.getChildren().add(Kept.scope("buildings", () -> buildingsCard(sector, mine)));
        // ...and how its tonnes move, under the flow card (FR4): OPERATIONS · HOW ITS TONNES MOVE.
        page.getChildren().addAll(Kept.scope("tonnes", () -> tonnesPanels(sector)));
        // The new price model, read (0.7.45): the grocers' shelf, the kitchens' and the counters' margin.
        if (sector instanceof Retail shops) page.getChildren().add(Kept.scope("shelf", () -> shelfCard(shops)));
        if (sector instanceof Restaurants kitchens) page.getChildren().add(Kept.scope("margin", () -> marginCard(chargesWords(kitchens))));
        if (sector instanceof LuxuryRetail counters) page.getChildren().add(Kept.scope("margin", () -> marginCard(chargesWords(counters))));
        List<Sector.Line> own = sector.ownLines(ui.game);
        if (!own.isEmpty()) {
            page.getChildren().add(Kept.scope("own head", () -> sectionHead("ITS OWN FIGURES", "The lines this business writes about itself, as "
                    + "figures; each note is the (i) of the line above it.", null)));
            page.getChildren().add(Kept.scope("own figures", () -> factGrid(own, 2, SectorScreen::toneColour)));
        }
        // The fold is a scope of its own and what it opens another (made only while it is open): a fold closed lets its nodes go.
        page.getChildren().add(Kept.scope("every line", () -> details(sector.key() + ":every",
                "every line, as the page listed them before 0.7.30", detailsOpen, ui::redraw,
                () -> Kept.scope("inside", () -> everyLine(sector)))));
    }

    /* ----- THE MONTH · WHAT HOLDS THE PLANT, AND ITS BUILDINGS (UX21) -----
       The six throttles the plant is run at (SectorFlow.THROTTLES, the plant's ratios()) as six tiles: the gate's icon, the share it lets
       through, its word and a small bar; the one that cuts most (lowest(), where it is under SectorsView.GATE_SAID) lit amber, with a line
       under the tiles saying what it costs the plant and the door that relieves it - the same door the list's alarm opens (gateDoor()). The
       staffing figure, the posts filled of the posts, is at the head's right. Under it one row for each building template the sector owns
       (Sectors.ownerOf()): how many stand and are on site, and its value added a month where the model has one (BuildCard.valueAdded(),
       the makers' and the offices'); a row opens its card on Build. Nothing is worked out here. */

    /** The (i) of WHAT HOLDS THE PLANT. */
    static final String HOLDS_INFO = "The six things a plant is run at: its posts filled, the power, the water, the road, health and its freight. "
            + "They multiply: the plant makes what they leave of what it could. The one that lets least through is lit, and its door is the "
            + "way to relieve it. Hover a tile for the rate the plant has run at after it.";

    /** What the gate that binds says, by THROTTLES' index: "Roads bind: ..." - its first word and its verb, and what its ratio is the share of. */
    private static final String[][] BINDS = {
            {"Staffing binds", "its posts are %s filled"},
            {"Power binds", "the grid gives it %s of the power it needs"},
            {"Water binds", "the mains give it %s of the water it needs"},
            {"Roads bind", "the roads let %s of its trips through"},
            {"Health binds", "its people's health lets %s of the work through"},
            {"Freight binds", "the freight lets %s of its goods through"}};

    /** The line under the tiles: which gate binds and what it does to the plant, or that none does. */
    static String holdsWords(SectorFlow.Plant p) {
        int low = p.lowest();
        if (low < 0 || !(p.ratios()[low] < SectorsView.GATE_SAID)) return "Nothing holds the plant back: it runs at " + BuildScreen.pct(p.rate()) + " of what it could make.";
        return BINDS[low][0] + ": the plant makes " + BuildScreen.pct(p.rate()) + " of what it could, and "
                + String.format(BINDS[low][1], BuildScreen.pct(p.ratios()[low])) + ".";
    }

    /** WHAT HOLDS THE PLANT: six tiles, the binding one lit, the line that says it and its door; the staffing figure at the head's right. */
    VBox holdsCard(SectorFlow.Plant p) {
        int low = p.lowest();
        boolean binds = low >= 0 && p.ratios()[low] < SectorsView.GATE_SAID;
        boolean narrow = StatementView.narrow();
        Node posts = p.posts() > 0 ? Kept.scope("posts", () -> caption(String.format("posts %,.0f of %,d filled", p.workers(), p.posts()), Palette.TEXT_MUTED)) : null;
        GridPane tiles = equalColumns(narrow ? 3 : SectorFlow.THROTTLES.length, 8);
        tiles.setVgap(8);
        int across = narrow ? 3 : SectorFlow.THROTTLES.length;
        for (int i = 0; i < SectorFlow.THROTTLES.length; i++) {
            final int at = i;
            tiles.add(Kept.scope("gate:" + SectorFlow.THROTTLES[i], () -> gateTile(p, at, binds && at == low, narrow)), i % across, i / across);
        }
        VBox card = card(head("WHAT HOLDS THE PLANT", HOLDS_INFO, posts), tiles);
        // The line and its door, side by side: the words wrap, the door keeps its size.
        Door door = binds ? gateDoor(low) : null;
        Label words = Kept.scope("words", () -> {
            Label l = caption(holdsWords(p), binds ? Palette.TEXT_BODY : Palette.TEXT_MUTED);
            l.setWrapText(true);
            l.setMinWidth(0);
            l.setMaxWidth(Double.MAX_VALUE);
            l.setId("sector.holds");
            return l;
        });
        HBox line = Kept.row(Palette.GAP, words);
        HBox.setHgrow(words, Priority.ALWAYS);
        if (door != null) line.getChildren().add(Kept.scope("door", () -> stepChip(door.words() + " ›", door.go(), false)));
        line.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(line);
        return card;
    }

    /** One gate as a tile: its icon, the share it lets through, its word and a small bar; lit amber when it is the one that binds. */
    private VBox gateTile(SectorFlow.Plant p, int at, boolean lit, boolean narrow) {
        double r = p.ratios()[at];
        String tone = lit ? Palette.WARN : Palette.TEXT_HEAD;
        Label pct = figure(BuildScreen.pct(r), Palette.SIZE_BODY + 2, tone);
        Label word = caption(SectorFlow.THROTTLES[at], lit ? Palette.WARN : Palette.TEXT_LABEL);
        VBox tile = Kept.column(3, centred(icon(GATE_ICONS[at], lit ? Palette.WARN : Palette.TEXT_LABEL, 16)), centred(pct), centred(word),
                centred(bar(r, lit ? Palette.WARN : Palette.BUSINESS, narrow ? 56 : 80, 5)));
        tile.setAlignment(Pos.CENTER);
        tile.setMinWidth(0);
        tile.setId("sector.hold." + SectorFlow.THROTTLES[at] + (lit ? ".binds" : ""));
        tile.setStyle("-fx-padding: 8 4 8 4; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + (lit ? Palette.WARN : Palette.EDGE)
                + "; -fx-background-color: " + (lit ? tint(Palette.WARN, .12) : Palette.PANEL) + ";");
        Kept.tip(tile, SectorFlow.THROTTLES[at] + " lets " + BuildScreen.pct(r) + " through; the plant runs at " + BuildScreen.pct(p.cascade()[at])
                + " after it.", 300);
        return tile;
    }

    /** The building templates the sector owns, in the catalogue's order (Sectors.ownerOf(), not the city's own). */
    List<BuildingsTemplate> buildingsOf(Sector sector) {
        List<BuildingsTemplate> out = new ArrayList<>();
        for (BuildingsTemplate t : ui.game.getBuildingManager().getTemplates()) if (ui.game.getSectors().ownerOf(t) == sector) out.add(t);
        return out;
    }

    /** A building's value added a month where the model has one (a maker's or an office's: BuildCard.valueAdded()), else NaN. */
    double valueAddedOf(BuildingsTemplate t) {
        BuildCard.Kind kind = BuildCard.kindOf(t);
        return kind == BuildCard.Kind.MAKER || kind == BuildCard.Kind.OFFICE ? BuildCard.valueAdded(ui.game, t) : Double.NaN;
    }

    /** ITS BUILDINGS: a row each - its name, how many stand and are on site, its value added a month where there is one - and a row opens its card on Build. */
    VBox buildingsCard(Sector sector, List<BuildingsTemplate> mine) {
        VBox rows = Kept.column(2);
        for (BuildingsTemplate t : mine) rows.getChildren().add(Kept.scope("building:" + t.getName(), () -> buildingRow(sector, t)));
        return card(head("ITS BUILDINGS", "One row for each building the business owns: how many stand and how many are on site, and what one adds "
                + "to the city's output a month at today's prices where it makes something. A row opens its card on Build. In the panel "
                + "they are lit on the map beside it, and the row under the pointer lights its own kind alone.",
                StatementView.narrow() ? null : hint("a row opens its card on Build")), rows);
    }

    /** One building: its icon and name, how many stand (and on site), and its value added a month. */
    private HBox buildingRow(Sector sector, BuildingsTemplate t) {
        BuildingManager bm = ui.game.getBuildingManager();
        long standing = bm.getQuantity(t.getId());
        BuildingsStacks stack = bm.getStack(t);
        long onSite = stack == null ? 0 : stack.getUnderConstruction();
        double va = valueAddedOf(t);
        Label name = Kept.label(t.getName());
        name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
        name.setMinWidth(Region.USE_PREF_SIZE);
        Label count = Kept.label(buildingCount(standing, onSite));
        count.setStyle(Palette.words(Palette.SIZE_CAPTION, onSite > 0 ? Palette.BUILDING : standing > 0 ? Palette.TEXT_LABEL : Palette.TEXT_MUTED));
        count.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(Palette.GAP, iconSquare(Icons.ofSector(sector), Palette.BUSINESS, 22, 12), name, count, spring());
        if (Double.isFinite(va)) {
            row.getChildren().add(Kept.scope("added", () -> {
                Label added = figure("value added " + m(va) + "/mo", Palette.SIZE_CAPTION + 1, va > 0 ? Palette.TEXT_HEAD : Palette.TEXT_MUTED);
                added.setId("sector.building.added");
                return added;
            }));
        }
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setId("sector.building");
        row.setStyle("-fx-padding: 5 4 5 4; -fx-cursor: hand;");
        BuildAdvice.Category cat = BuildAdvice.categoryOf(t.getCategory());
        Kept.give(row.onMouseClickedProperty(), e -> {
            if (cat != null) ui.buildScreen.openOnBuilding(cat.name(), t.getName());
        });
        // (UXM1) Under the pointer its kind alone is lit on the map beside the panel, where the page lights all its works.
        Kept.give(row.onMouseEnteredProperty(), e -> lightUnder(row, () -> MapBuildings.kind(ui.game, t), null));
        Kept.give(row.onMouseExitedProperty(), e -> lightUnder(row, null, null));
        Kept.tip(row, t.getName() + " on Build", 500);
        return row;
    }

    /** How many of a building stand and are on site, as a row says it: "3 standing", "none", "2 standing · 1 on site". */
    static String buildingCount(long standing, long onSite) {
        String has = standing > 0 ? String.format("%,d standing", standing) : onSite > 0 ? "" : "none";
        return onSite > 0 ? (has.isEmpty() ? "" : has + " · ") + String.format("%,d on site", onSite) : has;
    }

    /* ----- OPERATIONS · HOW ITS TONNES MOVE (FR4, 2026-10-20) -----
       Batch FR4 (docs/studies/spec-freight-and-infrastructure.md 6, "A works'
       page: How its tonnes move", board 3 of docs/studies/freight/). Freight's
       own page draws the CITY's freight in legs; this is the same freight from
       the other side, on EVERY sector's Operations page under the flow card: the
       tonnes THAT business moved this month, good by good, and what the move
       cost it. One card, for a business with freight (tonnes or a bill; not
       Offices, not Freight itself, which bills and is not billed):

       - a line a good and way - bought abroad, sold abroad, bought in the city
         - with its two legs side by side in the order the tonnes travel (landed:
         long haul then city leg; shipped: city leg then long haul; bought in
         the city: the city leg alone), each leg a LegBar of its modes to the
         line's own tonnes, so the split reads as a share: the railway, the
         ships and the world's lorries on the long haul, Haulage's trucks and
         the sidings on the city leg. A bar is a door to its division on
         Freight's page. A good that moves in the sector's own vans has no city
         leg in the model and says so rather than drawing one;
       - the key, the modes it used and their tonnes, the paid-abroad hatching;
       - THE MONTH'S FREIGHT BILL by division: a bar of the three lines the
         statement carries (Haulage, Rail freight, Port handling), and under it
         a row each with what it was for;
       - and what a siding saves: said as "already" where the sector has one
         carrying its tonnes door to door, otherwise as the COUNTERFACTUAL it is
         ("a siding would carry 75% of 150,000 t: about $0.4M a month less
         haulage"), the share a siding takes off a railed tonne's city leg of
         the tonnes the trucks carried, at Haulage's quote in force.

       ON IRON & STEEL (HeavyIndustry) a second card follows: its Pelletising
       Plant's city legs AT NAMEPLATE, before and after a siding (spec 3.6) -
       every tonne of its bulk goods all by truck, then with a siding taking its
       share: the trucks, the drivers and a month of haulage in each.

       NOTHING HERE IS WORKED OUT: the tonnes by good, way and mode are Haulage's
       tally (Haulage.Move), the aggregates, the bills, the rate and the siding's
       figures are FreightView.Tonnes, the plant's FreightView.Plant (tonnesOf()
       and plantOf(), held by FreightViewCheck). The screen sums only what it
       draws as one: a line's siding tonnes and its port yard's go in one SIDING
       bar, as FreightView's own legs count them. */

    /** What the strip's (i) says. */
    static final String TONNES_INFO = "How this business's freight went in the month billed, good by good. Tonnes it "
            + "bought abroad come in on the long haul (the railway, the ships or the world's lorries) and then take a "
            + "city leg to its door; tonnes it sold abroad take the city leg first; tonnes bought from a works in the "
            + "city have a city leg alone. The city leg is Haulage's trucks, or the railway's sidings door to door "
            + "(the port yard's part of the quay's tonnes is drawn with them). A hatched bar is paid abroad, inside "
            + "the price of the good; a bar with a division behind it opens that division on Freight's page. A good "
            + "carried in the business's own vans has no city leg here: a van's load is the size of a fleet, not a "
            + "month's flow. The bill is the three lines on its Income page.";

    /** The siding line's (i) is its own sentence; the plant card's. */
    static final String PELLET_INFO = "The Pelletising Plant's city legs at nameplate - every tonne of the bulk goods it uses "
            + "and makes, the ore in and the pellets out, plus its coal, as the card lists them - not a month's flow. On the "
            + "left they all go by truck; on the right a siding takes its share off the trucks' city leg (the share a "
            + "siding relieves a railed tonne of). Haulage is billed at its quote in force. The trucks are Haulage's: "
            + "the plant owns none and needs no vans.";

    /** The width of a line's name column. */
    static final double MOVE_NAME = 150;

    /** The strip's cards for a business: none for one with no freight. */
    List<Node> tonnesPanels(Sector sector) {
        List<Node> out = new ArrayList<>();
        if (ui.game == null || sector == null) return out;
        FreightView.Tonnes t = FreightView.tonnesOf(ui.game, sector);
        // Kept (KP4): a scope a card, so one that comes or goes shifts no node of the other.
        if (t.moved() || t.bill() > 0) out.add(Kept.scope("tonnes", () -> tonnesCard(t)));
        if (sector instanceof HeavyIndustry) {
            BuildingsTemplate works = ui.game.getBuildingManager().getTemplate(HeavyIndustry.PELLETISING_PLANT);
            FreightView.Plant plant = works == null ? null : FreightView.plantOf(ui.game, works);
            if (plant != null && plant.tonnes() > 0) out.add(Kept.scope("pellets", () -> pelletCard(plant)));
        }
        return out;
    }

    /** A division on Freight's page, from another business's: its books open on the division chosen. */
    void openFreightAt(FreightView.Division division) {
        openSector = ui.game.getSectors().freight();
        sectorPage = SECTOR_HOME;
        openFreightDivision(division);
    }

    /** A door to a division on Freight's page, in the accent: "Haulage ›". */
    Label worksDoor(String words, FreightView.Division division) {
        // Kept (KP4): a scope of its own, so a door is handed back only to a door.
        return Kept.scope("worksDoor", () -> {
            Label l = Kept.label(words);
            l.setStyle(Palette.words(Palette.SIZE_LABEL + 1, Palette.ACCENT) + " -fx-cursor: hand;");
            l.setMinWidth(Region.USE_PREF_SIZE);
            Kept.give(l.onMouseClickedProperty(), e -> openFreightAt(division));
            return l;
        });
    }

    /** HOW ITS TONNES MOVE: a line a good and way, the key, the month's bill by division, and what a siding saves. */
    VBox tonnesCard(FreightView.Tonnes t) {
        VBox lines = Kept.column(Palette.GAP_LOOSE);
        // Kept (KP4): a scope a line, by its good and way, so one that comes or goes shifts no other line's nodes.
        for (Haulage.Move move : t.lines()) lines.getChildren().add(Kept.scope(move.good() + "/" + move.way(), () -> moveRow(move)));
        VBox card = card(head("HOW ITS TONNES MOVE", TONNES_INFO, StatementView.narrow() ? null : hint("each good, its legs and their modes · the month billed")),
                lines);
        if (t.lines().isEmpty()) {
            card.getChildren().add(Kept.scope("none", () -> caption("No tonnes are on record for it this month: its freight shows after the first haul "
                    + "that bills it.", Palette.TEXT_MUTED)));
        } else {
            card.getChildren().add(Kept.scope("key", () -> tonnesKey(t)));
        }
        Node bill = Kept.scope("bill", () -> freightBill(t));
        if (bill != null) card.getChildren().add(bill);
        Node siding = Kept.scope("siding", () -> sidingLine(t));
        if (siding != null) card.getChildren().add(siding);
        return card;
    }

    /** One good's way: its name and tonnes, then its legs in the order the tonnes travel. */
    Region moveRow(Haulage.Move move) {
        return StatementView.narrow() ? Kept.scope("under", () -> moveRows(move)) : moveRowWide(move);
    }

    /** ...and in the panel (UX10): its name and tonnes on a line, its legs under it, each half the width; a good in vans says so on a line of its own. */
    private VBox moveRows(Haulage.Move move) {
        boolean landed = move.way() == Haulage.Way.LANDED;
        Label good = Kept.label(move.good().label());
        good.setWrapText(true);
        good.setMinWidth(0);
        good.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        Label much = figure(RefineryView.tonnes(move.tonnes()) + " " + move.way().direction() + " · " + move.way().label(), Palette.SIZE_CAPTION, Palette.TEXT_LABEL);
        much.setMinWidth(Region.USE_PREF_SIZE);
        HBox top = Kept.row(Palette.GAP_TIGHT, good, spring(), much);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox row = Kept.column(3, top);
        boolean carried = move.truck() + move.siding() + move.yard() > 0;
        Node longHaul = move.way().crossed() ? longHaulCell(move, landed) : null;
        Node city = carried ? cityCell(move, landed) : null;
        if (longHaul != null && city != null) {
            row.getChildren().add(Kept.scope("legs", () -> {
                GridPane legs = equalColumns(2, Palette.GAP);
                legs.add(landed ? longHaul : city, 0, 0);
                legs.add(landed ? city : longHaul, 1, 0);
                return legs;
            }));
        } else if (longHaul != null) row.getChildren().add(longHaul);
        else if (city != null) row.getChildren().add(city);
        if (!carried) row.getChildren().add(Kept.scope("vans", () -> caption(VANS_WORDS, Palette.TEXT_MUTED)));
        return row;
    }

    /** What a good with no city leg in the model says, in the panel. */
    static final String VANS_WORDS = "city leg: in the business's own vans, not a month's flow, so not counted";

    private Node longHaulCell(Haulage.Move move, boolean landed) {
        return Kept.scope("long haul", () -> legCell(landed ? "LONG HAUL, IN" : "LONG HAUL, OUT", List.of(
                tonnesRow(FreightView.Leg.LONG_HAUL, FreightView.Mode.RAIL, move.rail()),
                tonnesRow(FreightView.Leg.LONG_HAUL, FreightView.Mode.SEA, move.sea()),
                tonnesRow(FreightView.Leg.LONG_HAUL, FreightView.Mode.WORLD_LORRY, move.lorry())), move.tonnes()));
    }

    private Node cityCell(Haulage.Move move, boolean landed) {
        return Kept.scope("city leg", () -> legCell(move.way().crossed() ? (landed ? "CITY LEG, TO THE DOOR" : "CITY LEG, FROM THE DOOR")
                : "CITY LEG, FROM THE WORKS", List.of(
                tonnesRow(FreightView.Leg.CITY_LEG, FreightView.Mode.TRUCK, move.truck()),
                tonnesRow(FreightView.Leg.CITY_LEG, FreightView.Mode.SIDING, move.siding() + move.yard())), move.tonnes()));
    }

    private HBox moveRowWide(Haulage.Move move) {
        Label good = Kept.label(move.good().label());
        good.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        VBox name = Kept.column(2, good,
                figure(RefineryView.tonnes(move.tonnes()) + " " + move.way().direction(), Palette.SIZE_CAPTION, Palette.TEXT_HEAD),
                figure(move.way().label(), Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        name.setMinWidth(MOVE_NAME);
        name.setPrefWidth(MOVE_NAME);
        name.setMaxWidth(MOVE_NAME);
        boolean landed = move.way() == Haulage.Way.LANDED;
        // Kept (KP4): each leg is a scope of its own, since a good's legs are not the same two nodes whatever its way.
        Node longHaul = move.way().crossed() ? longHaulCell(move, landed) : null;
        Node city;
        if (move.truck() + move.siding() + move.yard() > 0) {
            city = cityCell(move, landed);
        } else {
            // A good in vans has no city leg in the model: said, not drawn.
            city = Kept.scope("vans", () -> {
                Label cap = Kept.label("CITY LEG");
                cap.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                VBox vans = Kept.column(3, cap, caption("in the business's own vans: not a month's flow, so not counted",
                        Palette.TEXT_MUTED));
                HBox.setHgrow(vans, Priority.ALWAYS);
                vans.setMinWidth(0);
                return vans;
            });
        }
        HBox row = Kept.row(Palette.GAP_LOOSE, name);
        row.setAlignment(Pos.CENTER_LEFT);
        Label then = Kept.label("›");
        then.setStyle(Palette.words(Palette.SIZE_LEAD, Palette.TEXT_MUTED));
        if (longHaul != null && landed) row.getChildren().addAll(longHaul, then, city);
        else if (longHaul != null) row.getChildren().addAll(city, then, longHaul);
        else row.getChildren().add(city);
        return row;
    }

    /** A leg's bar under its caption, to a line's own tonnes, each mode a door to its division on Freight's page. */
    VBox legCell(String caption, List<FreightView.Row> rows, double scale) {
        Label cap = Kept.label(caption);
        cap.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        LegBar bar = legBar(rows, scale, this::openFreightAt);
        VBox cell = Kept.column(3, cap, bar);
        cell.setMinWidth(0);
        HBox.setHgrow(cell, Priority.ALWAYS);
        return cell;
    }

    /** One bar of a leg: a mode's tonnes, paid abroad where the mode is, and the division it opens. */
    static FreightView.Row tonnesRow(FreightView.Leg leg, FreightView.Mode mode, double tonnes) {
        return new FreightView.Row(leg, mode, tonnes, mode.abroad(), mode.door());
    }

    /** The key under the lines: a swatch a mode it used, with its tonnes in the month, and the hatching. */
    javafx.scene.layout.FlowPane tonnesKey(FreightView.Tonnes t) {
        javafx.scene.layout.FlowPane key = Kept.flow(16, 6);
        FreightView.Mode[] modes = { FreightView.Mode.RAIL, FreightView.Mode.SEA, FreightView.Mode.WORLD_LORRY,
                FreightView.Mode.TRUCK, FreightView.Mode.SIDING };
        double[] tonnes = { t.rail(), t.sea(), t.lorry(), t.truck(), t.siding() + t.yard() };
        boolean abroad = false;
        for (int i = 0; i < modes.length; i++) {
            if (!(tonnes[i] > 0)) continue;
            final FreightView.Mode mode = modes[i];
            final double amount = tonnes[i];
            // Kept (KP4): a scope a mode, so one that comes or goes shifts no other item's nodes.
            key.getChildren().add(Kept.scope("mode:" + mode, () -> modeKey(mode, amount)));
            abroad |= mode.abroad();
        }
        if (abroad) {
            key.getChildren().add(Kept.scope("hatched", () -> figure("hatched: paid abroad, inside the price", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        }
        return key;
    }

    /** One item of a key: a mode's swatch (hatched where paid abroad), its name and its tonnes. */
    HBox modeKey(FreightView.Mode mode, double tonnes) {
        javafx.scene.layout.StackPane swatch = modeSwatch(mode, mode.abroad());
        Label name = Kept.label(mode.label());
        name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        HBox item = Kept.row(6, swatch, name, figure(tShort(tonnes), Palette.SIZE_LABEL, Palette.TEXT_HEAD));
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    /** THE MONTH'S FREIGHT BILL, by division: a bar of the three statement lines, a row each, and the sum; null with no bill. */
    Node freightBill(FreightView.Tonnes t) {
        Label cap = Kept.label("THE MONTH'S FREIGHT BILL");
        cap.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        Label sub = hint("paid to Freight, by division");
        HBox top = Kept.row(Palette.GAP, cap, sub);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox box = Kept.column(6, top);
        if (!(t.bill() > 0)) {
            box.getChildren().add(Kept.scope("nothing", () -> caption("Freight billed it nothing this month.", Palette.TEXT_MUTED)));
            return box;
        }
        box.getChildren().add(Kept.scope("split", () -> segmentBar(List.of(
                Segment.of(t.haulageBill(), divisionColour(FreightView.Division.HAULAGE)),
                Segment.of(t.railBill(), divisionColour(FreightView.Division.RAIL)),
                Segment.of(t.handlingBill(), divisionColour(FreightView.Division.PORTS))), t.bill(), List.of(), 0, 10)));
        box.getChildren().add(billRow(FreightView.Division.HAULAGE, t.haulageBill(), t.haulageBill() > 0 && t.truck() > 0
                ? RefineryView.tonnes(t.truck()) + " by truck on the city leg, billed at " + unitPrice(t.haulageRate()) + " a tonne"
                : "the city leg"));
        box.getChildren().add(billRow(FreightView.Division.RAIL, t.railBill(), RefineryView.tonnes(t.rail()) + " by rail on the long haul"
                + (t.siding() > 0 ? ", " + RefineryView.tonnes(t.siding()) + " door to door" : "")));
        box.getChildren().add(billRow(FreightView.Division.PORTS, t.handlingBill(), RefineryView.tonnes(t.sea())
                + " by ship, handled at the quay"));
        box.getChildren().add(Kept.scope("sum", () -> {
            Label all = Kept.label("All");
            all.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
            HBox sum = Kept.row(Palette.GAP, all, spring(), figure(m(t.bill()), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
            sum.setAlignment(Pos.CENTER_LEFT);
            sum.setStyle("-fx-padding: 4 0 0 0;");
            return sum;
        }));
        return box;
    }

    /** A division's row of the bill: its dot and door, what it was for, and the money; a dash where it billed nothing. */
    HBox billRow(FreightView.Division division, double bill, String why) {
        // Kept (KP4): a scope a division, and another for a division that billed nothing: its line says nothing, and a wrapped label
        // that had words and is emptied keeps the wrapping width of the words it had (KeptCheck 49's Wood Products at month 1,400:
        // its bounds 145 wide and 20 high, where an empty label made new has none), so a row that goes empty is made new.
        return Kept.scope("bill:" + division + (bill > 0 ? "" : ":nothing"), () -> {
            javafx.scene.shape.Circle dot = Kept.of(javafx.scene.shape.Circle.class, javafx.scene.shape.Circle::new);
            dot.setRadius(3.5);
            dot.setFill(javafx.scene.paint.Color.web(divisionColour(division)));
            Label door = worksDoor(division.label() + " ›", division);
            door.setMinWidth(70);
            Label what = caption(bill > 0 ? why : "", Palette.TEXT_MUTED);
            what.setMinWidth(0);
            what.setWrapText(true);
            HBox.setHgrow(what, Priority.ALWAYS);
            Label money = figure(bill > 0 ? m(bill) : "—", Palette.SIZE_LABEL + 1, bill > 0 ? Palette.TEXT_HEAD : Palette.TEXT_MUTED);
            money.setMinWidth(70);
            money.setAlignment(Pos.CENTER_RIGHT);
            HBox row = Kept.row(Palette.GAP, dot, door, what, money);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-padding: 2 0 2 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;");
            return row;
        });
    }

    /** What a siding saves: what the one it has already carries, or - said to be a "would" - what one would; null where the trucks carry nothing. */
    Node sidingLine(FreightView.Tonnes t) {
        String words;
        if (t.hasSiding()) {
            words = "Its siding carries " + RefineryView.tonnes(t.siding()) + " door to door: about " + m(t.sidingSaves())
                    + " a month less haulage, at Haulage's quote of " + unitPrice(t.quote()) + " a tonne.";
        } else if (t.sidingWouldSave() > 0) {
            words = "A siding would carry " + BuildScreen.pct(t.relief()) + " of " + RefineryView.tonnes(t.truck()) + ": about "
                    + m(t.sidingWouldSave()) + " a month less haulage, at Haulage's quote of " + unitPrice(t.quote())
                    + " a tonne. An estimate, not a bill.";
        } else {
            return null;
        }
        javafx.scene.shape.Rectangle swatch = Kept.of(javafx.scene.shape.Rectangle.class, javafx.scene.shape.Rectangle::new);
        swatch.setWidth(4);
        swatch.setHeight(28);
        swatch.setFill(javafx.scene.paint.Color.web(modeColour(FreightView.Mode.SIDING)));
        Label l = Kept.label(words);
        l.setWrapText(true);
        l.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        HBox.setHgrow(l, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP_LOOSE, swatch, l);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 6 0 0 0;");
        return row;
    }

    /* ----- ...and Iron & Steel's Pelletising Plant, before and after a siding ----- */

    /** THE PELLETISING PLANT'S CITY LEGS, at nameplate: all by truck, and with a siding, side by side. */
    VBox pelletCard(FreightView.Plant plant) {
        List<String> goods = new ArrayList<>();
        for (FreightView.PlantLine line : plant.lines()) {
            goods.add(line.good().label() + " " + RefineryView.tonnes(line.tonnes()) + (line.made() ? " out" : " in"));
        }
        GridPane pair = equalColumns(2, Palette.GAP_LOOSE);
        pair.add(Kept.scope("today", () -> planHalf("TODAY · ALL BY TRUCK", plant.byTruck(), plant.tonnes())), 0, 0);
        pair.add(Kept.scope("with a siding", () -> planHalf("WITH A SIDING · " + BuildScreen.pct(plant.relief()) + " OFF THE TRUCKS",
                plant.withSiding(), plant.tonnes())), 1, 0);
        VBox card = card(head(plant.building().toUpperCase() + "'S CITY LEGS", PELLET_INFO,
                StatementView.narrow() ? null : hint("at nameplate · before and after a siding")),
                caption(String.join(" · ", goods), Palette.TEXT_MUTED), pair);
        card.getChildren().add(caption("A siding saves about " + m(plant.saves()) + " a month of haulage here, at Haulage's quote of "
                + unitPrice(plant.quote()) + " a tonne.", Palette.TEXT_HEAD));
        return card;
    }

    /** One way of moving the plant's tonnes: its tag, the trucks it takes, the tonnes by mode and what a month of haulage costs. */
    VBox planHalf(String tag, FreightView.Plan plan, double tonnes) {
        Label tagLabel = Kept.label(tag);
        tagLabel.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        Label hero = figure(n0(plan.trucks()) + (Math.round(plan.trucks()) == 1 ? " truck" : " trucks"), Palette.SIZE_LEAD, Palette.TEXT_HEAD);
        SegmentBar bar = segmentBar(List.of(
                Segment.of(plan.truckTonnes(), modeColour(FreightView.Mode.TRUCK)),
                Segment.of(plan.sidingTonnes(), modeColour(FreightView.Mode.SIDING))), tonnes, List.of(), 0, 10);
        List<Sector.Line> lines = new ArrayList<>();
        lines.add(Sector.Line.of("By truck", RefineryView.tonnes(plan.truckTonnes())));
        lines.add(Sector.Line.of("By siding", RefineryView.tonnes(plan.sidingTonnes())));
        lines.add(Sector.Line.of("Drivers", n0(plan.drivers())));
        lines.add(Sector.Line.of("A month of haulage", m(plan.haulage())));
        VBox half = Kept.column(Palette.GAP, tagLabel, hero, bar, factGrid(lines, 1, SectorScreen::toneColour));
        half.setMinWidth(0);
        return half;
    }

    /* ------------------- OPERATIONS · THE REFINERY (0.7.95) -------------------
       Batch O11 (docs/studies/spec-oil.md 2.12; the research's mockup 1,
       Jerus's idea): Refining's page opens on the refinery as a picture - the
       crude in on the left, the column filled with its cuts, the conversion
       units, the tank filled by product, and who took each on the right, every
       ribbon to one scale - and a strip of the products under it: made,
       imported, exported, in or out of the tanks, and the price here. The
       generic flow card follows it, with the money.

       NOTHING HERE IS WORKED OUT: every figure, every position, every word and
       its colour is RefineryView's (the model's, pure, held by
       RefineryViewCheck), and this paints it - a ribbon a Path of two curves, a
       box a Rectangle, an outline an SVGPath, the words Plex at the picture's
       sizes, the icons Icons' outlines - and puts what each unit, band and
       taker says under the pointer. Laid out again at its own width when the
       page's changes; the scale is the height's, so it does not move. */

    /** The card's heading, its line, and what its (i) says. */
    static final String REFINERY_HEAD = "THE REFINERY THIS MONTH";
    /** ...the line beside the heading... */
    static final String REFINERY_SUB = "where the crude went · ribbons to scale";
    /** ...and the (i)'s words: the picture read from left to right. */
    static final String REFINERY_INFO = "The month's crude comes in on the left, from the wells, the reserve or the world. "
            + "The column cuts it by boiling point - gas at the top, residue at the bottom. Each cut goes through a "
            + "conversion unit, or straight to the product it is worth as it is. The tank in the middle is filled by "
            + "product, as the month made them; under it, what was taken out of the refiners' tanks and what was "
            + "imported, hatched. On the right is who took each product: the cars' petrol at the pump, the vans' and "
            + "the railway's diesel, the factories' lubricants, the roads' bitumen, the tanks, the world. Every ribbon "
            + "is to the same scale. Point at a unit for its spread and what one more would need.";

    /** Refining's picture and strip, or a line saying why there is nothing to draw. */
    VBox refineryCard(RefineryView.View v) {
        Label head = Kept.label(REFINERY_HEAD);
        head.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        head.setMinWidth(Region.USE_PREF_SIZE);
        Label sub = Kept.label(REFINERY_SUB);
        sub.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        sub.setMinWidth(Region.USE_PREF_SIZE);
        // ...in the panel its strip of products, and the picture in Wide (UX10): ribbons laid across 1,300 px say nothing in 500.
        if (StatementView.narrow()) {
            return Kept.scope("panel", () -> {
                HBox top = Kept.row(Palette.GAP, head, infoButton(REFINERY_INFO, true));
                top.setAlignment(Pos.CENTER_LEFT);
                if (!v.drawn()) return card(top, Kept.scope("empty", () -> caption(RefineryView.emptyWords(v), Palette.TEXT_MUTED)));
                return card(top, Kept.scope("strip", () -> refineryStrip(v)),
                        Kept.scope("wide", () -> PanelPieces.openWide(ui, "The refinery as a picture", REFINERY_SUB)));
            });
        }
        HBox row = Kept.row(Palette.GAP, head, infoButton(REFINERY_INFO, true), sub, spring());
        row.setAlignment(Pos.CENTER_LEFT);
        // Kept (KP4): what the card holds when there is nothing to draw is a scope of its own, and so is each part of what it holds when there is.
        if (!v.drawn()) return card(row, Kept.scope("empty", () -> caption(RefineryView.emptyWords(v), Palette.TEXT_MUTED)));
        // The picture is made once and told the month's view; it repaints only where the view or its width moved.
        RefineryPicture picture = Kept.scope("picture", () -> {
            RefineryPicture p = Kept.of(RefineryPicture.class, RefineryPicture::new);
            p.set(v, ui.game.getSectors());
            return p;
        });
        row.getChildren().add(Kept.scope("scale", () -> monoCaption(RefineryView.scaleWords(v.picture(PAGE_WIDE, RefineryView.HEIGHT).scale()))));
        return card(row, picture, Kept.scope("strip", () -> refineryStrip(v)));
    }

    /**
     * The picture: RefineryView.picture() at the pane's width, painted. Kept (KP4): made once through Kept.of, told
     * the month's view by set(), and painted again only where the picture it would draw differs from the one on show; its
     * shapes are the last paint's, handed back by a pool of its own (a draw of another pool inside a page's draw is Kept's).
     */
    static final class RefineryPicture extends javafx.scene.layout.Pane {
        private Sectors sectors;
        private RefineryView.View view;
        RefineryView.Picture painted;
        private double drawnAt = -1;
        /** Whether the view moved since the last paint. */
        private boolean moved;
        private final Kept.Pool shapes = new Kept.Pool();

        RefineryPicture() {
            setMinSize(RefineryView.LEAST_WIDTH, RefineryView.HEIGHT);
            Pieces.prefSize(this, PAGE_WIDE, RefineryView.HEIGHT);
            setMaxSize(Double.MAX_VALUE, RefineryView.HEIGHT);
            widthProperty().addListener((o, was, now) -> draw(now.doubleValue()));
        }

        /** The month's view: painted again only where it moved (records compare by value) or the width does. */
        void set(RefineryView.View view, Sectors sectors) {
            this.sectors = sectors;
            if (view.equals(this.view)) return;
            this.view = view;
            moved = true;
            draw(getWidth());
        }

        private void draw(double width) {
            if (!(width > 0) || view == null) return;
            if (!moved && Math.abs(width - drawnAt) < .5) return;
            moved = false;
            drawnAt = width;
            RefineryView.Picture next = view.picture(width, RefineryView.HEIGHT);
            if (next.equals(painted)) return;
            painted = next;
            List<Node> now = new ArrayList<>();
            Kept.draw(shapes, () -> now.addAll(paint(next, sectors)));
            Kept.set(getChildren(), now);
        }
    }

    /** A picture's shapes as nodes, in its painting order: the ribbons, the boxes over them, the outlines, lines, icons and words. */
    static List<Node> paint(RefineryView.Picture p, Sectors sectors) {
        List<Node> out = shapes(p.ribbons(), p.boxes(), p.outlines(), p.lines());
        Kept.scope("marks", () -> {
            for (RefineryView.Mark m : p.marks()) {
                Region icon = icon(iconOf(m, sectors), m.colour(), m.size());
                icon.relocate(m.x(), m.y());
                out.add(icon);
            }
        });
        Kept.scope("words", () -> {
            for (RefineryView.Words w : p.words()) out.addAll(text(w));
        });
        return out;
    }

    /**
     * A picture's ribbons, the boxes over them, its outlines and lines, as nodes in that order (the refinery's and, since 0.7.143, the
     * materials industries'). Kept (KP4): each kind of shape is a scope of its own, since a ribbon, a box, an outline and a line set
     * different things on the nodes they are (a node handed back from one kind to another would keep the first's), and a shape is
     * set whole every time - a list on it (the dashes, the path's elements) is set, never added to.
     */
    static List<Node> shapes(List<RefineryView.Ribbon> ribbons, List<RefineryView.Box> boxes, List<RefineryView.Outline> outlines,
                             List<RefineryView.Line> lines) {
        return shapes(ribbons, boxes, outlines, lines, null, null);
    }

    /**
     * ...and, for the sectors' picture (UX25), each ribbon with the words it says under the pointer (the tip at its own index of
     * `tips`; none where the list is null or runs short) and each box that opens a sector on a click (`opens` names the sector's key
     * for a box, or null; a null function opens none). Both null is the four-argument shapes() exactly.
     */
    static List<Node> shapes(List<RefineryView.Ribbon> ribbons, List<RefineryView.Box> boxes, List<RefineryView.Outline> outlines,
                             List<RefineryView.Line> lines, List<String> tips, java.util.function.Function<RefineryView.Box, Runnable> opens) {
        List<Node> out = new ArrayList<>();
        Kept.scope("ribbons", () -> {
            for (int i = 0; i < ribbons.size(); i++) out.add(ribbon(ribbons.get(i), tips != null && i < tips.size() ? tips.get(i) : null));
        });
        Kept.scope("boxes", () -> {
            for (RefineryView.Box b : boxes) out.add(box(b, opens == null ? null : opens.apply(b)));
        });
        Kept.scope("outlines", () -> {
            for (RefineryView.Outline o : outlines) out.add(outline(o));
        });
        Kept.scope("lines", () -> {
            for (RefineryView.Line l : lines) out.add(line(l));
        });
        return out;
    }

    /** A ribbon: the one painter's (UX24, SankeyPane.ribbon), filled in its colours (hatched where imported), out of the pointer's way. */
    private static Node ribbon(RefineryView.Ribbon r) {
        return ribbon(r, null);
    }

    /** ...or, where it has a tip (UX25: a sector's picture), under the pointer with the words it says, as a box's are. */
    private static Node ribbon(RefineryView.Ribbon r, String tip) {
        javafx.scene.shape.Path path = SankeyPane.ribbon(r.x1(), r.a0(), r.a1(), r.x2(), r.b0(), r.b1(), r.from(), r.to(), r.opacity(),
                r.hatched(), false);
        Kept.give(path.mouseTransparentProperty(), tip == null);
        if (tip != null) {
            Tooltip t = Kept.tip(path, tip, 250);
            t.setWrapText(true);
            t.setMaxWidth(420);
        }
        return path;
    }

    /** A box: a rectangle, with the words it says under the pointer where it has any, and out of the pointer's way where it has none. */
    private static Node box(RefineryView.Box b) {
        return box(b, null);
    }

    /** ...or, where `go` is given (UX25: a sector's party), a hand over it that runs `go` on a click that was not a drag. */
    private static Node box(RefineryView.Box b, Runnable go) {
        javafx.scene.shape.Rectangle rect = Kept.of(javafx.scene.shape.Rectangle.class, javafx.scene.shape.Rectangle::new);
        rect.setX(b.x());
        rect.setY(b.y());
        rect.setWidth(b.w());
        rect.setHeight(b.h());
        rect.setArcWidth(2 * b.round());
        rect.setArcHeight(2 * b.round());
        rect.setFill(b.fill() == null ? javafx.scene.paint.Color.TRANSPARENT
                : b.hatched() ? hatch(b.fill(), b.opacity()) : javafx.scene.paint.Color.web(b.fill(), b.opacity()));
        // ...set on both sides (KP4): the stroke, its width and its dashes of a box that has none are a new rectangle's own.
        boolean stroked = b.stroke() != null;
        rect.setStroke(stroked ? javafx.scene.paint.Color.web(b.stroke()) : null);
        rect.setStrokeWidth(stroked && !b.dashed() ? 1.2 : 1);
        if (stroked && b.dashed()) rect.getStrokeDashArray().setAll(3.0, 2.0);
        else rect.getStrokeDashArray().clear();
        if (b.tip() != null) {
            Tooltip t = Kept.tip(rect, b.tip(), 250);
            t.setWrapText(true);
            t.setMaxWidth(420);
        }
        Kept.give(rect.mouseTransparentProperty(), b.tip() == null && go == null);
        if (go != null) {
            Kept.give(rect.cursorProperty(), javafx.scene.Cursor.HAND);
            Kept.give(rect.onMouseClickedProperty(), e -> {
                if (e.isStillSincePress()) go.run();
            });
        }
        return rect;
    }

    /** An outline: an SVG path, filled and stroked as it says. */
    private static Node outline(RefineryView.Outline o) {
        javafx.scene.shape.SVGPath s = Kept.of(javafx.scene.shape.SVGPath.class, javafx.scene.shape.SVGPath::new);
        s.setContent(o.path());
        s.setFill(o.fill() == null ? null : javafx.scene.paint.Color.web(o.fill(), o.opacity()));
        s.setStroke(o.stroke() == null ? null : javafx.scene.paint.Color.web(o.stroke()));
        Kept.give(s.mouseTransparentProperty(), true);
        return s;
    }

    /** A line, in its colour. */
    private static Node line(RefineryView.Line l) {
        javafx.scene.shape.Line line = Kept.of(javafx.scene.shape.Line.class, javafx.scene.shape.Line::new);
        line.setStartX(l.x1());
        line.setStartY(l.y1());
        line.setEndX(l.x2());
        line.setEndY(l.y2());
        line.setStroke(javafx.scene.paint.Color.web(l.colour()));
        Kept.give(line.mouseTransparentProperty(), true);
        return line;
    }

    /** A word and the run after it on its line, from its baseline, aligned on its x; over a halo of the ground if it asks. */
    static List<Node> text(RefineryView.Words w) {
        List<javafx.scene.text.Text> runs = new ArrayList<>();
        double width = 0;
        for (RefineryView.Words r = w; r != null; r = r.then()) {
            javafx.scene.text.Text t = run(r);
            runs.add(t);
            width += t.getLayoutBounds().getWidth();
        }
        double x = w.align() == RefineryView.Align.MIDDLE ? w.x() - width / 2
                : w.align() == RefineryView.Align.END ? w.x() - width : w.x();
        List<Node> out = new ArrayList<>();
        for (javafx.scene.text.Text t : runs) {
            t.setX(x);
            t.setY(w.y());
            Kept.give(t.mouseTransparentProperty(), true);
            if (w.halo()) out.add(halo(t, x, w.y()));
            out.add(t);
            x += t.getLayoutBounds().getWidth();
        }
        return out;
    }

    /** One run of words: its text, in its face and colour (a scope of its own: the halo's stroke is on a halo alone). */
    private static javafx.scene.text.Text run(RefineryView.Words r) {
        return Kept.scope("run", () -> {
            javafx.scene.text.Text t = Kept.text();
            t.setText(r.text());
            t.setFont(font(r.face(), r.size()));
            t.setFill(javafx.scene.paint.Color.web(r.colour()));
            return t;
        });
    }

    /** A run's halo: the same words in the ground's colour, stroked round, under it. */
    private static javafx.scene.text.Text halo(javafx.scene.text.Text t, double x, double y) {
        return Kept.scope("halo", () -> {
            javafx.scene.text.Text halo = Kept.text();
            halo.setText(t.getText());
            halo.setFont(t.getFont());
            halo.setX(x);
            halo.setY(y);
            halo.setFill(javafx.scene.paint.Color.web(RefineryView.GROUND));
            halo.setStroke(javafx.scene.paint.Color.web(RefineryView.GROUND));
            halo.setStrokeWidth(3.5);
            halo.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
            Kept.give(halo.mouseTransparentProperty(), true);
            return halo;
        });
    }

    /** A picture's face at a size: Plex Sans at its three weights, Plex Mono at two. */
    static javafx.scene.text.Font font(RefineryView.Face f, double size) {
        return switch (f) {
            case SANS -> Palette.Fonts.sansFont(size);
            case SANS_MEDIUM -> Palette.Fonts.sansMediumFont(size);
            case SANS_STRONG -> Palette.Fonts.sansStrongFont(size);
            case MONO -> Palette.Fonts.monoFont(size);
            case MONO_STRONG -> Palette.Fonts.monoStrongFont(size);
        };
    }

    /** What an icon of the picture's is drawn as. */
    static String iconOf(RefineryView.Mark m, Sectors sectors) {
        return switch (m.icon()) {
            case WELL -> Icons.WELL;
            case PLATFORM -> Icons.PLATFORM;
            case RESERVE -> Icons.DROP;
            case TANKER -> Icons.TANKER;
            case TANK -> Icons.TANK;
            case CAR -> Icons.VEHICLES;
            case LORRY -> Icons.LORRY;
            case TRAIN -> Icons.RAIL;
            case FACTORY -> Icons.INDUSTRY;
            case ROAD -> Icons.ROADS;
            case SECTOR -> Icons.ofSector(sectors == null ? null : sectors.byKey(m.sector()));
            case GLOBE -> Icons.TRADE;
            case IDLE -> Icons.ALERT;
            case UNIT -> Icons.VESSEL;
            case FLAME -> Icons.FLAME;
        };
    }

    /** The import's hatching in a colour (mockup 1's: a stripe at .85 every eight pixels on a ground at .14), at an opacity; one pattern a colour and opacity. */
    static javafx.scene.paint.ImagePattern hatch(String colour, double opacity) {
        return HATCHES.computeIfAbsent(colour + "@" + opacity, k -> {
            int n = 8;
            javafx.scene.paint.Color on = javafx.scene.paint.Color.web(colour, .85 * opacity),
                    off = javafx.scene.paint.Color.web(colour, .14 * opacity);
            return new javafx.scene.paint.ImagePattern(stillImage(n, (x, y) -> (x + y) % n < 3 ? on : off), 0, 0, n, n, false);
        });
    }

    /**
     * A square image of these colours that never changes, read from a PNG made here. WHY not a WritableImage (FAR1): a shape filled with a pattern over an
     * image that can change listens to that image for as long as the image lives, and HATCHES' live as long as the game, so every hatched bar and stripe ever
     * drawn was held, and through its parents the whole page it stood on - each Operations page built new, 34 of 34 (KeptTimingCheck).
     */
    static javafx.scene.image.Image stillImage(int n, java.util.function.BiFunction<Integer, Integer, javafx.scene.paint.Color> colour) {
        java.nio.ByteBuffer rows = java.nio.ByteBuffer.allocate(n * (1 + 4 * n));
        for (int y = 0; y < n; y++) {
            rows.put((byte) 0); // the row as it is, no filter
            for (int x = 0; x < n; x++) {
                javafx.scene.paint.Color c = colour.apply(x, y);
                for (double part : new double[] { c.getRed(), c.getGreen(), c.getBlue(), c.getOpacity() }) rows.put((byte) Math.round(part * 255));
            }
        }
        java.util.zip.Deflater deflater = new java.util.zip.Deflater();
        deflater.setInput(rows.array());
        deflater.finish();
        byte[] packed = new byte[rows.capacity() + 64];
        int length = deflater.deflate(packed);
        deflater.end();
        java.nio.ByteBuffer png = java.nio.ByteBuffer.allocate(8 + 3 * 12 + 13 + length);
        png.putLong(0x89504e470d0a1a0aL);
        chunk(png, "IHDR", java.nio.ByteBuffer.allocate(13).putInt(n).putInt(n).put(new byte[] { 8, 6, 0, 0, 0 }).array(), 13); // eight bits a part, red green blue alpha
        chunk(png, "IDAT", packed, length);
        chunk(png, "IEND", new byte[0], 0);
        return new javafx.scene.image.Image(new java.io.ByteArrayInputStream(png.array()));
    }

    /** One chunk of a PNG: its length, its name, its bytes and their CRC. */
    private static void chunk(java.nio.ByteBuffer png, String name, byte[] bytes, int length) {
        int from = png.putInt(length).position();
        png.put(name.getBytes(java.nio.charset.StandardCharsets.US_ASCII)).put(bytes, 0, length);
        java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(png.array(), from, 4 + length);
        png.putInt((int) crc.getValue());
    }

    /** The hatchings made so far, by colour and opacity (hatch()'s cache). */
    private static final java.util.Map<String, javafx.scene.paint.ImagePattern> HATCHES = new java.util.HashMap<>();

    /** THIS MONTH, BY PRODUCT: its heading, and a cell a product in equal columns. */
    static VBox refineryStrip(RefineryView.View v) {
        Label head = Kept.label(RefineryView.STRIP_HEAD);
        head.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        head.setMinWidth(Region.USE_PREF_SIZE);
        Label words = Kept.label(RefineryView.STRIP_WORDS);
        words.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Node top = stripTop(head, words);
        GridPane grid = Kept.grid();
        grid.setHgap(6);
        grid.setVgap(6);
        List<RefineryView.Cell> cells = RefineryView.strip(v);
        int across = stripAcross(grid, cells.size());
        for (int i = 0; i < cells.size(); i++) {
            RefineryView.Cell cell = cells.get(i);
            // Kept (KP4): a scope a product, by its name, so one that comes or goes shifts no other cell's nodes.
            grid.add(Kept.scope("cell:" + cell.name(), () -> stripCell(cell)), i % across, i / across);
        }
        return Kept.column(6, top, grid);
    }

    /** A strip's columns: a cell each across the page, or two in the panel (UX10). */
    private static int stripAcross(GridPane grid, int cells) {
        int across = StatementView.narrow() ? 2 : Math.max(1, cells);
        for (int i = 0; i < across; i++) {
            javafx.scene.layout.ColumnConstraints c = new javafx.scene.layout.ColumnConstraints();
            c.setPercentWidth(100.0 / across);
            Kept.columns(grid).add(c);
        }
        return across;
    }

    /** A strip's heading and its words: beside it, or under it and wrapping in the panel. */
    private static Node stripTop(Label head, Label words) {
        words.setWrapText(StatementView.narrow());
        words.setMinWidth(StatementView.narrow() ? 0 : Region.USE_COMPUTED_SIZE);
        if (StatementView.narrow()) return Kept.scope("under", () -> Kept.column(2, head, words));
        HBox top = Kept.row(Palette.GAP_LOOSE, head, words);
        top.setAlignment(Pos.BASELINE_LEFT);
        return top;
    }

    /** One product's cell: its swatch and name, its bar, and its five lines. */
    static VBox stripCell(RefineryView.Cell c) {
        String colour = RefineryView.colour(c.good());
        Label name = Kept.label(c.name());
        name.setStyle(Palette.Fonts.sansMedium() + " -fx-font-size: 11.5px; -fx-text-fill: " + Palette.TEXT + ";");
        HBox nameRow = Kept.row(6, oilSwatch(colour), name);
        nameRow.setAlignment(Pos.CENTER_LEFT);

        // The bar: taken here, imported (hatched), exported (pale), each its share.
        GridPane bar = Kept.grid();
        bar.setMinHeight(7);
        bar.setPrefHeight(7);
        bar.setMaxHeight(7);
        bar.setStyle("-fx-background-color: #0e1620; -fx-background-radius: 2;");
        double[] share = c.share();
        javafx.scene.paint.Paint[] fills = { javafx.scene.paint.Color.web(colour), hatch(colour, 1),
                javafx.scene.paint.Color.web(colour, .35) };
        for (int i = 0; i < 3; i++) {
            javafx.scene.layout.ColumnConstraints cc = new javafx.scene.layout.ColumnConstraints();
            cc.setPercentWidth(100 * share[i]);
            Kept.columns(bar).add(cc);
            Region seg = Kept.region();
            seg.setMinHeight(7);
            seg.setMaxWidth(Double.MAX_VALUE);
            seg.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(fills[i], null, null)));
            bar.add(seg, i, 0);
        }

        VBox cell = Kept.column(4, nameRow, bar);
        String[] figures = { c.made(), c.imported(), c.exported(), c.tanks(), c.price() };
        VBox lines = Kept.column(0);
        for (int i = 0; i < figures.length; i++) {
            final int at = i;
            // Kept (KP4): a scope a line, by its words.
            lines.getChildren().add(Kept.scope("line:" + RefineryView.CELL_LINES[i], () -> {
                Label l = Kept.label(RefineryView.CELL_LINES[at]);
                l.setStyle("-fx-font-size: 10.5px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
                l.setMinWidth(Region.USE_PREF_SIZE);
                Label f = Kept.label(figures[at]);
                f.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10.5px; -fx-text-fill: "
                        + (at == 1 && c.hot() ? Palette.WARN : Palette.TEXT_LABEL) + ";");
                f.setMinWidth(Region.USE_PREF_SIZE);
                return Kept.row(4, l, spring(), f);
            }));
        }
        cell.getChildren().add(lines);
        cell.setStyle("-fx-padding: 6 8 7 8; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 4;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 4;");
        cell.setMinWidth(0);
        Kept.tip(cell, c.name() + ": made here " + c.made() + ", imported " + c.imported() + ", exported "
                + c.exported() + ", into (+) or out of (−) the refiners' tanks " + c.tanks() + ", " + c.price() + " here.", 1000);
        return cell;
    }

    /* --------------- OPERATIONS · THE MATERIALS INDUSTRIES (0.7.143) ---------------
       Batch I12 (docs/studies/spec-materials.md 2.13; the study's mockups 1 to
       5): the nine materials industries' pages - Iron Mining to Wood Products -
       open on their month as a picture, the refinery's pictogram made general:
       a mine's fields as vessels filled to what is left, or a works' feeds by
       where they came from, the imports hatched; the works in ranks, each kind
       with its run and the gate one more would fail; the tank of what left the
       works under the industry's roof; who took it, on the right, every ribbon
       to one scale - and a strip of cells under it: the fields or the forest,
       the products, the old metal, the power. The generic flow card follows
       it, with the money.

       NOTHING HERE IS WORKED OUT: every figure, every position, every word and
       its colour is IndustryPicture's (the model's, pure, held by
       IndustryViewCheck), and this paints it with the refinery's painter -
       shapes(), text(), hatch() - and its own icons. */

    /** What the materials card's (i) says: the picture read from left to right. */
    static final String INDUSTRY_INFO = "On the left is what the month worked: a mine's fields, each a vessel filled to "
            + "what is left of it with the bar of what it dug beside it, or the forest; a works' feeds by where they came "
            + "from - another industry here, the city's old metal, the world (hatched). In the middle are its works, each "
            + "kind with its run and, in a word, the gate one more would fail; one on site is dashed. Point at one for "
            + "what the last one earns and what one more would, in the investors' own words. The tank under the "
            + "industry's roof is filled by what left the works, product by product, and under it what was taken out of "
            + "the warehouse. On the right is who took each product. Every ribbon is to the same scale, in tonnes - the "
            + "forest's in cubic metres; a works' box is as tall as the larger of what went in and what came out, and "
            + "the rest is what its process takes away.";

    /** A materials industry's picture and strip, or a line saying why there is nothing to draw. */
    VBox industryCard(IndustryView.View v) {
        Label head = Kept.label(IndustryPicture.headWords(v));
        head.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        head.setMinWidth(Region.USE_PREF_SIZE);
        Label sub = Kept.label(IndustryPicture.subWords(v));
        sub.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        sub.setMinWidth(0);
        IndustryPicture.Picture wide = IndustryPicture.picture(ui.game, v, PAGE_WIDE, IndustryPicture.HEIGHT);
        // ...in the panel its cells, and the picture in Wide (UX10).
        if (StatementView.narrow()) {
            return Kept.scope("panel", () -> {
                HBox top = Kept.row(Palette.GAP, head, infoButton(INDUSTRY_INFO, true));
                top.setAlignment(Pos.CENTER_LEFT);
                if (!v.drawn() || wide.empty()) return card(top, Kept.scope("empty", () -> caption(IndustryPicture.emptyWords(v), Palette.TEXT_MUTED)));
                return card(top, Kept.scope("strip", () -> industryStrip(v)),
                        Kept.scope("wide", () -> PanelPieces.openWide(ui, "The industry as a picture", IndustryPicture.subWords(v))));
            });
        }
        HBox row = Kept.row(Palette.GAP, head, infoButton(INDUSTRY_INFO, true), sub, spring());
        row.setAlignment(Pos.CENTER_LEFT);
        // Kept (KP4): what the card holds when there is nothing to draw is a scope of its own, and so is each part of what it holds when there is.
        if (!v.drawn() || wide.empty()) {
            return card(row, Kept.scope("empty", () -> caption(IndustryPicture.emptyWords(v), Palette.TEXT_MUTED)));
        }
        row.getChildren().add(Kept.scope("scale", () -> monoCaption(IndustryPicture.scaleWords(wide))));
        // The picture is made once and told the month's view; it repaints only where the view or its width moved.
        IndustryPane pane = Kept.scope("picture", () -> {
            IndustryPane p = Kept.of(IndustryPane.class, IndustryPane::new);
            p.set(ui.game, v);
            return p;
        });
        return card(row, pane, Kept.scope("strip", () -> industryStrip(v)));
    }

    /** A picture's scale in words, in mono at the picture's size (the refinery's and the materials industries'). */
    static Label monoCaption(String words) {
        Label scale = Kept.label(words);
        scale.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
        scale.setMinWidth(Region.USE_PREF_SIZE);
        return scale;
    }

    /**
     * The picture: IndustryPicture.picture() at the pane's width, painted. Kept (KP4): made once through Kept.of, told
     * the month's view by set(), and painted again only where the picture it would draw differs from the one on show; its
     * shapes are the last paint's, handed back by a pool of its own (a draw of another pool inside a page's draw is Kept's).
     */
    static final class IndustryPane extends javafx.scene.layout.Pane {
        private Game game;
        private IndustryView.View view;
        IndustryPicture.Picture painted;
        private double drawnAt = -1;
        /** Whether the view moved since the last paint. */
        private boolean moved;
        private final Kept.Pool shapes = new Kept.Pool();

        IndustryPane() {
            setMinSize(IndustryPicture.LEAST_WIDTH, IndustryPicture.HEIGHT);
            Pieces.prefSize(this, PAGE_WIDE, IndustryPicture.HEIGHT);
            setMaxSize(Double.MAX_VALUE, IndustryPicture.HEIGHT);
            widthProperty().addListener((o, was, now) -> draw(now.doubleValue()));
        }

        /** The month's view: painted again only where it moved (records compare by value) or the width does. */
        void set(Game game, IndustryView.View view) {
            this.game = game;
            if (view.equals(this.view)) return;
            this.view = view;
            moved = true;
            draw(getWidth());
        }

        private void draw(double width) {
            if (!(width > 0) || view == null) return;
            if (!moved && Math.abs(width - drawnAt) < .5) return;
            moved = false;
            drawnAt = width;
            IndustryPicture.Picture next = IndustryPicture.picture(game, view, width, IndustryPicture.HEIGHT);
            if (next.equals(painted)) return;
            painted = next;
            List<Node> now = new ArrayList<>();
            Kept.draw(shapes, () -> now.addAll(paintIndustry(next, game == null ? null : game.getSectors())));
            Kept.set(getChildren(), now);
        }
    }

    /** A materials picture's shapes as nodes, in its painting order: the ribbons, the boxes over them, the outlines, lines, icons and words. */
    static List<Node> paintIndustry(IndustryPicture.Picture p, Sectors sectors) {
        List<Node> out = shapes(p.ribbons(), p.boxes(), p.outlines(), p.lines());
        Kept.scope("marks", () -> {
            for (IndustryPicture.Mark m : p.marks()) {
                Region icon = icon(iconOf(m, sectors), m.colour(), m.size());
                icon.relocate(m.x(), m.y());
                out.add(icon);
            }
        });
        Kept.scope("words", () -> {
            for (RefineryView.Words w : p.words()) out.addAll(text(w));
        });
        return out;
    }

    /** What an icon of a materials picture's is drawn as: a field by its resource, the works by their roof. */
    static String iconOf(IndustryPicture.Mark m, Sectors sectors) {
        return switch (m.icon()) {
            case FIELD -> "IRON".equals(m.key()) || "COPPER".equals(m.key()) ? Icons.ORE : Icons.PICK;
            case FOREST -> Icons.TREES;
            case SECTOR -> Icons.ofSector(sectors == null || m.key() == null ? null : sectors.byKey(m.key()));
            case HOUSEHOLDS -> Icons.HOMES;
            case CITY -> Icons.GOVERNMENT;
            case GLOBE -> Icons.TRADE;
            case SHIP -> Icons.TANKER;
            case OLD_METAL -> Icons.CAN;
            case WAREHOUSE -> Icons.TANK;
            case LOST -> Icons.ALERT;
            case WORKS -> switch (m.key() == null ? "" : m.key()) {
                case "CAMP" -> Icons.TREES;
                case "FURNACE" -> Icons.FLAME;
                case "KILN" -> Icons.INDUSTRY;
                case "MILL" -> Icons.MILL;
                default -> Icons.PICK;
            };
            case LORRY -> Icons.LORRY;
            case POWER -> Icons.UTILITIES;
        };
    }

    /** THIS MONTH, CELL BY CELL: its heading, and a cell a field, the forest, a product, the old metal or the power, in equal columns. */
    static VBox industryStrip(IndustryView.View v) {
        return cellStrip(IndustryPicture.STRIP_HEAD, IndustryPicture.STRIP_WORDS, IndustryPicture.strip(v));
    }

    /**
     * A strip of IndustryPicture.Cells under a heading and its words, in equal columns (UX25: the one painter of the materials
     * industries' strip and of every other sector's; the nodes it makes for an industry are the same as before).
     */
    static VBox cellStrip(String headWords, String stripWords, List<IndustryPicture.Cell> cells) {
        Label head = Kept.label(headWords);
        head.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        head.setMinWidth(Region.USE_PREF_SIZE);
        Label words = Kept.label(stripWords);
        words.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Node top = stripTop(head, words);
        GridPane grid = Kept.grid();
        grid.setHgap(6);
        grid.setVgap(6);
        int across = stripAcross(grid, cells.size());
        for (int i = 0; i < cells.size(); i++) {
            IndustryPicture.Cell cell = cells.get(i);
            // Kept (KP4): a scope a cell, by its name, so one that comes or goes shifts no other cell's nodes.
            grid.add(Kept.scope("cell:" + cell.name(), () -> industryCell(cell)), i % across, i / across);
        }
        return Kept.column(6, top, grid);
    }

    /** One cell: its swatch and name, its bar in its segments, and its lines. */
    static VBox industryCell(IndustryPicture.Cell c) {
        Label name = Kept.label(c.name());
        name.setStyle(Palette.Fonts.sansMedium() + " -fx-font-size: 11.5px; -fx-text-fill: " + Palette.TEXT + ";");
        HBox nameRow = Kept.row(6, oilSwatch(c.colour()), name);
        nameRow.setAlignment(Pos.CENTER_LEFT);

        GridPane bar = Kept.grid();
        bar.setMinHeight(7);
        bar.setPrefHeight(7);
        bar.setMaxHeight(7);
        bar.setStyle("-fx-background-color: #0e1620; -fx-background-radius: 2;");
        for (int i = 0; i < c.bar().size(); i++) {
            IndustryPicture.Segment s = c.bar().get(i);
            javafx.scene.layout.ColumnConstraints cc = new javafx.scene.layout.ColumnConstraints();
            cc.setPercentWidth(100 * Math.max(0, s.share()));
            Kept.columns(bar).add(cc);
            Region seg = Kept.region();
            seg.setMinHeight(7);
            seg.setMaxWidth(Double.MAX_VALUE);
            javafx.scene.paint.Paint fill = s.hatched() ? hatch(s.colour(), s.opacity())
                    : javafx.scene.paint.Color.web(s.colour(), s.opacity());
            seg.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(fill, null, null)));
            bar.add(seg, i, 0);
        }

        VBox lines = Kept.column(0);
        StringBuilder tip = new StringBuilder(c.name()).append(':');
        for (IndustryPicture.Row r : c.rows()) {
            // Kept (KP4): a scope a line, by its words.
            lines.getChildren().add(Kept.scope("line:" + r.label(), () -> {
                Label l = Kept.label(r.label());
                l.setStyle("-fx-font-size: 10.5px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
                l.setMinWidth(Region.USE_PREF_SIZE);
                Label f = Kept.label(r.figure());
                f.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10.5px; -fx-text-fill: "
                        + (r.hot() ? Palette.WARN : Palette.TEXT_LABEL) + ";");
                f.setMinWidth(Region.USE_PREF_SIZE);
                return Kept.row(4, l, spring(), f);
            }));
            tip.append(' ').append(r.label()).append(' ').append(r.figure()).append(',');
        }
        VBox cell = Kept.column(4, nameRow, bar, lines);
        cell.setStyle("-fx-padding: 6 8 7 8; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 4;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 4;");
        cell.setMinWidth(0);
        tip.setLength(tip.length() - 1);
        Kept.tip(cell, tip.append('.').toString(), 1000);
        return cell;
    }

    /* --------------- THE MONTH · THE HOMES (REU1) ---------------
       The landlords' page, first, over its money picture: the city's homes as
       HousingPicture lays out HousingView's figures - a row for each form
       standing or on site, one pictogram and one bar of its homes to the
       city's one scale, split by who holds them and whether anyone lives
       there, the listed hatched inside their part, what is on site dashed
       after it; the shared parking's S = I + L + V and the private bays;
       the legend with every part's count; then the strip's cells, the
       listings and the table of every class. Aggregate, never a tile a home
       (★4, docs/studies/spec-real-estate.md section 8).

       NOTHING HERE IS WORKED OUT: every figure, position and word is the
       model's (HousingView, HousingPicture, pure, held by HousingViewCheck);
       this paints it through Kept with the materials' painter. */

    static final String HOMES_INFO = "Each form of home standing in the city, or on site, is one row: its building's "
            + "pictogram, its name and how many buildings, and one bar of its homes, every bar to the same scale. The bar is "
            + "split by who holds the homes and whether anyone lives there: their owners, households who own them empty, "
            + "estates and leavers who must sell, and Real Estate's homes let and empty. What of each part is listed for "
            + "sale is hatched inside it - a listing is a home already counted, never a door more - and what is on site is "
            + "dashed after the bar. Under it the shared parking bays, S = I + L + V: those included with their homes (I), "
            + "let separately (L) and free (V), with the cars that found no bay after them, and the private bays. Point at a "
            + "part for its count, or at a form's name for what one building takes. The legend gives every part's count "
            + "over the city; the cells and the table below are the month's figures as the model keeps them.";

    /** The city's homes: the picture, the cells, the listings and the table (wide), or the cells and a door to Wide (the panel). */
    VBox housingCard(HousingView.View v) {
        Label head = Kept.label(HousingPicture.headWords(v));
        head.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        head.setMinWidth(Region.USE_PREF_SIZE);
        Label sub = Kept.label(HousingPicture.subWords(v));
        sub.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        sub.setMinWidth(0);
        if (StatementView.narrow()) {
            return Kept.scope("panel", () -> {
                HBox top = Kept.row(Palette.GAP, head, infoButton(HOMES_INFO, true));
                top.setAlignment(Pos.CENTER_LEFT);
                if (!v.drawn()) return card(top, Kept.scope("empty", () -> caption(HousingPicture.emptyWords(v), Palette.TEXT_MUTED)));
                return card(top, Kept.scope("sub", () -> caption(HousingPicture.subWords(v), Palette.TEXT_MUTED)),
                        Kept.scope("strip", () -> housingStrip(HousingPicture.strip(v))),
                        Kept.scope("wide", () -> PanelPieces.openWide(ui, "The homes as a picture", HousingPicture.subWords(v))));
            });
        }
        HBox row = Kept.row(Palette.GAP, head, infoButton(HOMES_INFO, true), sub, spring());
        row.setAlignment(Pos.CENTER_LEFT);
        // Kept (KP4): the empty card and each part of a full one are scopes of their own.
        if (!v.drawn()) return card(row, Kept.scope("empty", () -> caption(HousingPicture.emptyWords(v), Palette.TEXT_MUTED)));
        HousingPane pane = Kept.scope("picture", () -> {
            HousingPane p = Kept.of(HousingPane.class, HousingPane::new);
            p.set(ui.game, v);
            return p;
        });
        row.getChildren().add(Kept.scope("scale", () -> monoCaption(HousingPicture.scaleWords(HousingPicture.picture(v, PAGE_WIDE)))));
        return card(row, pane, Kept.scope("strip", () -> housingStrip(HousingPicture.strip(v))),
                Kept.scope("listings", () -> housingListings(HousingPicture.listingLines(v))),
                Kept.scope("table", () -> housingTable(HousingPicture.table(v))));
    }

    /** The homes' strip as cellStrip draws a strip, but at most HousingPicture.STRIP_ACROSS cells a row on the wide page (two in the
     *  panel, as every strip): its own grid beside cellStrip, which is left as it is for the industries' strips. */
    static VBox housingStrip(List<IndustryPicture.Cell> cells) {
        Label head = Kept.label(HousingPicture.STRIP_HEAD);
        head.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        head.setMinWidth(Region.USE_PREF_SIZE);
        Label words = Kept.label(HousingPicture.STRIP_WORDS);
        words.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Node top = stripTop(head, words);
        GridPane grid = Kept.grid();
        grid.setHgap(6);
        grid.setVgap(6);
        int across = StatementView.narrow() ? 2 : Math.max(1, Math.min(cells.size(), HousingPicture.STRIP_ACROSS));
        for (int i = 0; i < across; i++) {
            javafx.scene.layout.ColumnConstraints c = new javafx.scene.layout.ColumnConstraints();
            c.setPercentWidth(100.0 / across);
            Kept.columns(grid).add(c);
        }
        for (int i = 0; i < cells.size(); i++) {
            IndustryPicture.Cell cell = cells.get(i);
            // Kept (KP4): a scope a cell, by its name, as cellStrip's.
            grid.add(Kept.scope("cell:" + cell.name(), () -> industryCell(cell)), i % across, i / across);
        }
        return Kept.column(6, top, grid);
    }

    /** The homes listed for sale, a line a row of the model's, under a heading; a line saying none when there are none. */
    static VBox housingListings(List<String> lines) {
        Label head = Kept.label("LISTED FOR SALE");
        head.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        head.setMinWidth(Region.USE_PREF_SIZE);
        VBox out = Kept.column(2, head);
        if (lines.isEmpty()) {
            out.getChildren().add(Kept.scope("none", () -> caption("No home is listed for sale.", Palette.TEXT_MUTED)));
            return out;
        }
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            // Kept: a scope a line by its place; its words are set on the same label each month.
            out.getChildren().add(Kept.scope("listing:" + i, () -> monoCaption(line)));
        }
        return out;
    }

    /** Every class of home: a form's line (its sums) and its classes' under it, in columns, the figures in mono at the right. */
    static VBox housingTable(List<HousingPicture.TableLine> lines) {
        Label head = Kept.label("EVERY CLASS OF HOME");
        head.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        head.setMinWidth(Region.USE_PREF_SIZE);
        GridPane grid = Kept.grid();
        grid.setHgap(12);
        grid.setVgap(2);
        List<String> heads = HousingPicture.TABLE_HEADS;
        Kept.scope("heads", () -> {
            for (int c = 0; c < heads.size(); c++) grid.add(tableCell(heads.get(c), c, true, false), c, 0);
        });
        for (int r = 0; r < lines.size(); r++) {
            HousingPicture.TableLine line = lines.get(r);
            int at = r + 1;
            // Kept (KP4): a scope a line, by the form or class it is, so a form that comes or goes shifts no other line's labels.
            Kept.scope(line.key(), () -> {
                for (int c = 0; c < line.cells().size(); c++) grid.add(tableCell(line.cells().get(c), c, false, line.form()), c, at);
            });
        }
        return Kept.column(4, head, grid);
    }

    /** A cell of the table: its words, the first column in sans at the left, the rest in mono at the right; every value set on both sides. */
    static Label tableCell(String words, int column, boolean head, boolean form) {
        Label l = Kept.label(words);
        String face = head ? Palette.strong(Palette.SIZE_LABEL - 1, Palette.TEXT_MUTED)
                : column == 0 ? (form ? Palette.Fonts.sansMedium() + " -fx-font-size: 11px; -fx-text-fill: " + Palette.TEXT + ";"
                        : "-fx-font-size: 10.5px; -fx-text-fill: " + Palette.TEXT_LABEL + ";")
                : "-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10.5px; -fx-text-fill: " + (form ? Palette.TEXT : Palette.TEXT_LABEL) + ";";
        l.setStyle(face);
        // Every use sets its own width and alignment (KMW1: a kept label keeps another use's min width where a draw leaves it unset).
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setAlignment(column == 0 ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        GridPane.setHalignment(l, column == 0 ? javafx.geometry.HPos.LEFT : javafx.geometry.HPos.RIGHT);
        return l;
    }

    /** A homes picture's shapes as nodes, in its painting order: the boxes, the pictograms, the words. */
    static List<Node> paintHousing(IndustryPicture.Picture p, Game game) {
        List<Node> out = shapes(p.ribbons(), p.boxes(), p.outlines(), p.lines());
        Kept.scope("marks", () -> {
            for (IndustryPicture.Mark m : p.marks()) {
                Region icon = icon(housingIcon(m, game), m.colour(), m.size());
                icon.relocate(m.x(), m.y());
                out.add(icon);
            }
        });
        Kept.scope("words", () -> {
            for (RefineryView.Words w : p.words()) out.addAll(text(w));
        });
        return out;
    }

    /** A pictogram of the homes picture: a form's by its building's look (BuildingLook, the Build tab's), the parking's a car. */
    static String housingIcon(IndustryPicture.Mark m, Game game) {
        if (HousingPicture.PARKING.equals(m.key())) return Icons.VEHICLES;
        if (game != null && m.key() != null && m.key().startsWith("form:")) {
            BuildingsTemplate t = game.getBuildingManager().getTemplate(Integer.parseInt(m.key().substring("form:".length())));
            if (t != null) return BuildingLook.icon(t);
        }
        return Icons.HOMES;
    }

    /**
     * The homes picture: HousingPicture.picture() at the pane's width, painted, as tall as the picture is (a row a form). Kept (KP4):
     * made once through Kept.of, told the month's view by set(), and painted again only where the picture it would draw differs from
     * the one on show; its shapes are the last paint's, handed back by a pool of its own.
     */
    static final class HousingPane extends javafx.scene.layout.Pane {
        private Game game;
        private HousingView.View view;
        IndustryPicture.Picture painted;
        private double drawnAt = -1;
        private boolean moved;
        private final Kept.Pool shapes = new Kept.Pool();

        HousingPane() {
            setMinSize(HousingPicture.LEAST_WIDTH, 0);
            Pieces.prefSize(this, PAGE_WIDE, HousingPicture.ROW);
            setMaxWidth(Double.MAX_VALUE);
            widthProperty().addListener((o, was, now) -> draw(now.doubleValue()));
        }

        /** The month's view: painted again only where it moved (records compare by value) or the width does. */
        void set(Game game, HousingView.View view) {
            this.game = game;
            if (view.equals(this.view)) return;
            this.view = view;
            moved = true;
            // Its height is the picture's, whatever the width: struck at the page's width until the pane has one of its own.
            draw(getWidth() > 0 ? getWidth() : PAGE_WIDE);
        }

        /** The scale in words, of the picture on show. */
        String scaleWords() {
            return painted == null ? "" : HousingPicture.scaleWords(painted);
        }

        private void draw(double width) {
            if (!(width > 0) || view == null) return;
            if (!moved && Math.abs(width - drawnAt) < .5) return;
            moved = false;
            drawnAt = width;
            IndustryPicture.Picture next = HousingPicture.picture(view, width);
            if (next.equals(painted)) return;
            painted = next;
            setMinHeight(next.height());
            setPrefHeight(next.height());
            setMaxHeight(next.height());
            List<Node> now = new ArrayList<>();
            Kept.draw(shapes, () -> now.addAll(paintHousing(next, game)));
            Kept.set(getChildren(), now);
        }
    }

    /* --------------- THE MONTH · EVERY OTHER SECTOR'S PICTURE (UX25) ---------------
       The month of every sector the refinery's and the materials industries'
       pictures do not take (SectorView.covers) - the plants, the farms, the
       kitchens, the shops, the offices, the sites, the depots, the wells - as
       the same kind of picture, first on its page: the feeds by seller, its
       works filled to their run, the tank under its roof, the takers, every
       ribbon to one scale, and a strip of cells under it. In Wide it zooms and
       pans with UX24's camera (the wheel at the pointer, a drag, - / + / Fit),
       and a ribbon or a box says its figures under the pointer.

       NOTHING HERE IS WORKED OUT: every figure, position, word and tip is
       SectorView's and SectorPicture's (the model's, pure, held by
       SectorPictureCheck); this paints it with the materials' painter -
       shapes(), text(), hatch() - and its own icons, and lays out nothing. */

    /** What the sector card's (i) says: the picture read from left to right. */
    static final String SECTOR_INFO = "On the left is what the month bought, by who sold it: another sector here, the households "
            + "or the city, its own store, and the world (hatched, from the left edge). In the middle are its works, each kind "
            + "filled to the share it ran at, amber where a gate holds it and, under it, the gate one more would fail first; one "
            + "on site is dashed. Point at one for its recipe and its gate. The tank under the roof is what it holds at the "
            + "month's end, good by good. On the right is who took each product, and what went abroad (hatched, to the right "
            + "edge). Every ribbon is to one scale, written beside the heading and true to what is on show, in tonnes for the "
            + "goods and in dollars for the shops and the services (a meal and a kilo of fish share no unit); the outlined bands "
            + "close the books - what a recipe gains or loses, a sale out of last month's store or a good made into it, the "
            + "value added - and a band too thin to see is drawn at the least a ribbon is. Point at a ribbon for what went "
            + "from whom to whom; press a seller or a taker that is a sector to open it. The wheel zooms at the pointer, a "
            + "drag moves the picture, and Fit starts again.";

    /** The words beside the strip's heading under a sector's picture. */
    static final String SECTOR_STRIP_WORDS = "a works' bar its run, then what holds it · a feed's or a sale's bar the city's share "
            + "(solid), the world's (hatched) and the store's (pale) · the tank's what it holds";

    /**
     * Where a sector's picture is looked at from (UX24's camera, no camera of its own): the view's, never the model's - kept while the
     * game runs, never saved, so the clock's redraw keeps the zoom and the place; another sector goes back to fit.
     */
    final SankeyPane.Camera pictureCamera = new SankeyPane.Camera();

    /**
     * A sector's month as a picture and its strip, or a line saying why there is nothing to draw. In Wide the picture (zoomable), the
     * foot's lines under it (the books' gap, the hairline bands, each its own muted caption) and the strip; in the panel the strip
     * and a door to Wide.
     */
    VBox sectorCard(SectorView.View v) {
        Label head = Kept.label(SectorPicture.headWords(v));
        head.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        head.setMinWidth(Region.USE_PREF_SIZE);
        Label sub = Kept.label(SectorPicture.subWords(v));
        sub.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        sub.setMinWidth(0);
        IndustryPicture.Picture wide = SectorPicture.picture(ui.game, v, PAGE_WIDE, IndustryPicture.HEIGHT);
        // ...in the panel its cells, and the picture in Wide.
        if (StatementView.narrow()) {
            return Kept.scope("panel", () -> {
                HBox top = Kept.row(Palette.GAP, head, infoButton(SECTOR_INFO, true));
                top.setAlignment(Pos.CENTER_LEFT);
                if (!v.drawn() || wide.empty()) return card(top, Kept.scope("empty", () -> caption(SectorPicture.emptyWords(v), Palette.TEXT_MUTED)));
                return card(top, Kept.scope("strip", () -> sectorStrip(v)),
                        Kept.scope("wide", () -> PanelPieces.openWide(ui, "The sector as a picture", SectorPicture.subWords(v))));
            });
        }
        HBox row = Kept.row(Palette.GAP, head, infoButton(SECTOR_INFO, true), sub, spring());
        row.setAlignment(Pos.CENTER_LEFT);
        // Kept (KP4): what the card holds when there is nothing to draw is a scope of its own, and so is each part of what it holds when there is.
        if (!v.drawn() || wide.empty()) {
            return card(row, Kept.scope("empty", () -> caption(SectorPicture.emptyWords(v), Palette.TEXT_MUTED)));
        }
        // The picture is made once and told the month's view and the camera; it repaints only where the picture it would draw differs.
        SankeyPane.Camera camera = pictureCamera.on(v.sector().key());
        SectorPane pane = Kept.scope("picture", () -> {
            SectorPane p = Kept.of(SectorPane.class, SectorPane::new);
            p.set(ui.game, v, camera, this::openSectorKey);
            return p;
        });
        // ...its scale is the one on show (the zoomed picture's), told to the label again whenever the pane paints.
        Label scale = Kept.scope("scale", () -> monoCaption(pane.scaleWords(wide)));
        pane.scaleOn(scale);
        row.getChildren().add(scale);
        List<Node> parts = new ArrayList<>(List.of(row, pane));
        List<String> foot = SectorPicture.footWords(v, wide);
        for (int i = 0; i < foot.size(); i++) {
            String line = foot.get(i);
            parts.add(Kept.scope("foot:" + i, () -> caption(line, Palette.TEXT_MUTED)));
        }
        parts.add(Kept.scope("strip", () -> sectorStrip(v)));
        return card(parts.toArray(new Node[0]));
    }

    /** THIS MONTH, CELL BY CELL, for a sector: SectorPicture.strip's cells on the materials' own painter. */
    static VBox sectorStrip(SectorView.View v) {
        return cellStrip(IndustryPicture.STRIP_HEAD, SECTOR_STRIP_WORDS, SectorPicture.strip(v));
    }

    /** A press on a seller or a taker of the picture that is a sector (its key): that sector's page, as the list's row opens it. */
    void openSectorKey(String key) {
        Sector x = ui.game.getSectors().byKey(key);
        if (x != null) opener(x).run();
    }

    /**
     * A sector's picture's shapes as nodes (UX25), in painting order: paintIndustry's, with a tip on each ribbon (`tips` at its index)
     * and a hand on the box and the icon of a seller or a taker that is a sector, which opens it through `open` (the sector's key).
     */
    static List<Node> paintSector(IndustryPicture.Picture p, List<String> tips, Sectors sectors, java.util.function.Consumer<String> open) {
        // A party's box is the node's own, at its place: its key says whose it is.
        Map<RefineryView.Box, String> whose = new java.util.HashMap<>();
        for (RefineryView.Place at : p.places()) {
            String key = at.key();
            String who = key.startsWith("source:") ? key.substring("source:".length())
                    : key.startsWith("taker:") ? key.substring("taker:".length()) : null;
            if (who == null || sectors == null || sectors.byKey(who) == null) continue;
            for (RefineryView.Box b : p.boxes()) if (b.x() == at.x() && b.y() == at.y() && b.w() == at.w()) whose.put(b, who);
        }
        List<Node> out = shapes(p.ribbons(), p.boxes(), p.outlines(), p.lines(), tips, b -> {
            String who = whose.get(b);
            return who == null ? null : () -> open.accept(who);
        });
        Kept.scope("marks", () -> {
            for (IndustryPicture.Mark m : p.marks()) {
                Region icon = icon(iconOf(m, sectors), m.colour(), m.size());
                icon.relocate(m.x(), m.y());
                boolean opens = m.icon() == IndustryPicture.Icon.SECTOR && sectors != null && sectors.byKey(m.key()) != null;
                if (opens) {
                    Kept.give(icon.mouseTransparentProperty(), false);
                    Kept.give(icon.cursorProperty(), javafx.scene.Cursor.HAND);
                    Kept.give(icon.onMouseClickedProperty(), e -> {
                        if (e.isStillSincePress()) open.accept(m.key());
                    });
                }
                out.add(icon);
            }
        });
        Kept.scope("words", () -> {
            for (RefineryView.Words w : p.words()) out.addAll(text(w));
        });
        return out;
    }

    /**
     * A sector's picture: SectorPicture.picture() at the pane's width and the camera's zoom, painted, clipped to its view and moved
     * under it by the camera. Kept (KP4): made once through Kept.of, told the month's view and the camera by set(), and painted again
     * only where the picture it would draw differs from the one on show - a view that is equal, or a pan, paints nothing again (a
     * pan moves the drawn group, as SankeyPane.place() does). In Wide the wheel zooms at the pointer, a drag pans, and - / + / Fit with
     * the zoom as a percentage sit under the view at its right, SankeyPane's own controls and dials. Text keeps its size: the picture is
     * laid out at (width, height) times the zoom, not scaled.
     */
    static final class SectorPane extends javafx.scene.layout.Pane {
        private Game game;
        private SectorView.View view;
        private SankeyPane.Camera camera;
        private java.util.function.Consumer<String> open;
        private Label scaleOut;
        /** The whole picture at fit: the view's height and the foot's lines come from it. */
        private IndustryPicture.Picture atFit;
        IndustryPicture.Picture painted;
        private double drawnAt = -1, drawnZoom = -1;
        /** The view's height: the picture's own at fit, never under IndustryPicture.HEIGHT. */
        private double tall = IndustryPicture.HEIGHT;
        /** Whether the view moved since the last paint. */
        private boolean moved;
        private double pressX, pressY, pressCameraX, pressCameraY;
        private final Kept.Pool shapes = new Kept.Pool();
        private final javafx.scene.layout.Pane canvas = new javafx.scene.layout.Pane(), window = new javafx.scene.layout.Pane(canvas);
        private final javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        private final Label zoomOut = SankeyPane.control("−"), zoomIn = SankeyPane.control("+"), fit = SankeyPane.control("Fit"),
                zoomShown = new Label("100%");
        private final HBox foot = new HBox(6);

        SectorPane() {
            size(IndustryPicture.HEIGHT);
            canvas.setManaged(false);
            window.setManaged(false);
            window.setClip(clip);
            foot.setManaged(false);
            zoomShown.setStyle(Palette.figure(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
            zoomShown.setMinWidth(40);
            zoomShown.setAlignment(Pos.CENTER);
            foot.setAlignment(Pos.CENTER_RIGHT);
            foot.getChildren().addAll(zoomOut, zoomShown, zoomIn, fit);
            getChildren().addAll(window, foot);
            widthProperty().addListener((o, was, now) -> draw(now.doubleValue()));
            // The camera's hands: made once in the pane's life, on its own nodes (never a node a pool hands back).
            zoomOut.setOnMouseClicked(e -> zoomAt(getWidth() / 2, tall / 2, 1 / SankeyPane.ZOOM_STEP));
            zoomIn.setOnMouseClicked(e -> zoomAt(getWidth() / 2, tall / 2, SankeyPane.ZOOM_STEP));
            fit.setOnMouseClicked(e -> {
                if (camera == null) return;
                camera.fit();
                draw(getWidth());
            });
            // The wheel zooms at the pointer; at fit a turn out is the page's scroll, not the picture's.
            window.setOnScroll(e -> {
                if (camera == null || e.getDeltaY() == 0) return;
                double f = e.getDeltaY() > 0 ? SankeyPane.ZOOM_STEP : 1 / SankeyPane.ZOOM_STEP;
                if (f < 1 && camera.zoom() <= 1) return;
                zoomAt(e.getX(), e.getY(), f);
                e.consume();
            });
            // A drag pans.
            window.setOnMousePressed(e -> {
                if (camera == null) return;
                pressX = e.getX();
                pressY = e.getY();
                pressCameraX = camera.x();
                pressCameraY = camera.y();
            });
            window.setOnMouseDragged(e -> {
                if (camera == null || camera.zoom() <= 1) return;
                camera.set(camera.zoom(), pressCameraX - (e.getX() - pressX), pressCameraY - (e.getY() - pressY));
                place();
            });
        }

        /** The pane's size for a view this tall: the view and the camera's row under it. */
        private void size(double view) {
            tall = view;
            double whole = view + SankeyPane.FOOT_TALL;
            setMinSize(IndustryPicture.LEAST_WIDTH, whole);
            Pieces.prefSize(this, PAGE_WIDE, whole);
            setMaxSize(Double.MAX_VALUE, whole);
        }

        @Override
        protected void layoutChildren() {
            double w = getWidth();
            window.resizeRelocate(0, 0, w, tall);
            clip.setWidth(w);
            clip.setHeight(tall);
            foot.resizeRelocate(0, tall, w, SankeyPane.FOOT_TALL);
        }

        /** The month's view and the camera: painted again only where the view (records compare by value), the width or the camera's zoom moved. */
        void set(Game game, SectorView.View view, SankeyPane.Camera camera, java.util.function.Consumer<String> open) {
            this.game = game;
            this.camera = camera;
            this.open = open;
            if (!view.equals(this.view)) {
                this.view = view;
                moved = true;
            }
            draw(getWidth());
        }

        /** The label that says the scale on show: told it again whenever the pane paints. */
        void scaleOn(Label out) {
            scaleOut = out;
        }

        /** The scale on show in words: the painted picture's, or `fallback`'s before the pane has painted. */
        String scaleWords(IndustryPicture.Picture fallback) {
            return SectorPicture.scaleWords(painted != null ? painted : fallback);
        }

        /** Zooms by a factor, the point under (px, py) of the view held where it is. */
        private void zoomAt(double px, double py, double factor) {
            if (camera == null) return;
            double z = camera.zoom(), next = Math.max(1, Math.min(SankeyPane.MOST_ZOOM, z * factor)), w = getWidth();
            if (next == z || !(w > 0)) return;
            double fx = (camera.x() + px) / (w * z), fy = (camera.y() + py) / (tall * z);
            camera.set(next, fx * w * next - px, fy * tall * next - py);
            draw(w);
        }

        private void draw(double width) {
            if (!(width > 0) || view == null || camera == null) return;
            double z = camera.zoom();
            boolean stale = moved || Math.abs(width - drawnAt) >= .5;
            if (!stale && z == drawnZoom) {
                place();
                return;
            }
            if (stale) {
                moved = false;
                drawnAt = width;
                atFit = SectorPicture.picture(game, view, width, IndustryPicture.HEIGHT);
                double height = Math.max(IndustryPicture.HEIGHT, atFit.height());
                if (height != tall) size(height);
            }
            drawnZoom = z;
            IndustryPicture.Picture next = z == 1 ? atFit : SectorPicture.picture(game, view, width * z, tall * z);
            if (next.equals(painted)) {
                place();
                return;
            }
            painted = next;
            List<String> tips = SectorPicture.ribbonTips(game, view, next);
            List<Node> now = new ArrayList<>();
            Kept.draw(shapes, () -> now.addAll(paintSector(next, tips, game == null ? null : game.getSectors(), k -> {
                if (open != null) open.accept(k);
            })));
            Kept.set(canvas.getChildren(), now);
            place();
        }

        /** The picture moved under the view, held inside it: no shape painted again. */
        private void place() {
            double z = camera.zoom(), w = getWidth();
            camera.set(z, Math.max(0, Math.min(camera.x(), w * z - w)), Math.max(0, Math.min(camera.y(), tall * z - tall)));
            canvas.setTranslateX(-camera.x());
            canvas.setTranslateY(-camera.y());
            zoomShown.setText(Math.round(z * 100) + "%");
            zoomOut.setDisable(z <= 1);
            zoomIn.setDisable(z >= SankeyPane.MOST_ZOOM);
            if (scaleOut != null && painted != null) scaleOut.setText(SectorPicture.scaleWords(painted));
        }

        /** What the pane holds now, for the bench (KeptBench.partsOf): the picture's shapes, then the camera's row. */
        java.util.List<javafx.scene.Node> parts() {
            java.util.List<javafx.scene.Node> out = new java.util.ArrayList<>(canvas.getChildren());
            out.addAll(foot.getChildren());
            return out;
        }

        /** The view's size, px: the window the camera looks through. */
        double viewWidth() { return getWidth(); }
        double viewHeight() { return tall; }

        /** The wheel's turn at a point, for the bench: zoomed by `factor` about (px, py). */
        void wheel(double px, double py, double factor) { zoomAt(px, py, factor); }
    }

    /* ----------------- OPERATIONS· THE OIL INDUSTRY (0.7.96) -----------------
       Batch O12 (docs/studies/spec-oil.md 2.13; the research's mockup 2,
       Jerus's oil industry screen): Oil's page opens on the whole chain - four
       figures (what the wells lifted, the crude left in the two pools, the
       crude bought abroad, the products across the edge); THE WELLS by type,
       land and offshore, and LOCAL CRUDE, a bar a year of what they would lift
       if nothing new were built; THE REFINERY's units, each with its spread at
       the city's own prices and the gate that stops one more; PRODUCTS, each
       one's price and month and who took it; and THE STRATEGIC RESERVE with
       its two levers, Fill and Release. The generic flow card follows.

       NOTHING HERE IS WORKED OUT: every figure, word and colour, the boxes'
       and the tables' widths and the chart's shapes are OilView's (the
       model's, pure, held by OilViewCheck); the chart is painted by paint(),
       the refinery picture's painter; the levers are Levers' dial cards,
       applied through Game.fillReserve() and releaseReserve(). */

    /** What the oil industry's (i)s say. */
    static final String OIL_WELLS_INFO = "The city's wells by kind. A land well lifts the ground pool - the oil under the city's dry"
            + " ground - and loses a tenth of its lift a year; a platform's wells lift the offshore pool, hold their lift for three"
            + " years and then lose 8.5% a year. Each wears out under ten barrels a day. The chart is what the wells standing"
            + " would lift over the next ten years if nothing new were built: this month solid, each year ahead pale, each pool"
            + " lifted no further than it has oil.";
    /** ...THE REFINERY's, its units' table... */
    static final String OIL_UNITS_INFO = "Every kind of refinery unit. Its spread is what it makes of a litre of its feed, less"
            + " what that litre would fetch as it is, at the city's own prices - the import price for a product the city is short"
            + " of, the export price for one it has spare. The refiners order the building that earns most on its cost and passes"
            + " every gate - feed, ground, staff, money; the state says what stops one more. Point at a row for the whole of it.";
    /** ...PRODUCTS', crude's and the nine products' table... */
    static final String OIL_PRODUCTS_INFO = "Every product of the refinery, and crude: its price here and the world's, the"
            + " world's over crude's (the research's ladder), and this month's - made here, used here, imported, exported - with"
            + " who took it, the same takers as Refining's picture.";
    /** ...and THE STRATEGIC RESERVE's, which the Fill and Release cards' (i)s say too. */
    static final String OIL_RESERVE_INFO = "The city's own crude, in its Strategic Reserves' tanks. Fill orders crude for the next"
            + " clearing - the wells' first, beside the refiners, then the world's - cut to the room left and to what the treasury"
            + " can pay at crude's import price, paid at the next strike. Release offers that many tonnes a month to the"
            + " refiners; what they do not take stays in the tanks. A fill stops a release; a release cancels a fill."
            + " Both are lines of the budget: \"Crude for the reserve\" in spending, \"Crude sold from the reserve\" in revenue.";
    /** The Fill card's caveat under its effects... */
    static final String RESERVE_CAVEAT = "bought at the next clearing at what crude then costs; what the room cannot take lapses";
    /** ...and what its (i) says: an order for the next clearing, paid at the next strike. */
    static final String RESERVE_CAVEAT_INFO = "A fill is an order for the next clearing: the wells' crude pro rata with the"
            + " refiners, the world's for the rest, each at its price then - this reads it at today's import price. What the"
            + " room left cannot hold lapses with the month. The treasury pays at the next strike.";
    /** The Release card's caveat; its (i) is OIL_RESERVE_INFO. */
    static final String RELEASE_CAVEAT = "offered to the refiners; what they do not take stays in the tanks";

    /** The lever's ladder width on its dial card. */
    static final double RESERVE_LADDER = 380;

    /** Oil's panels, in the page's order. */
    List<Node> oilPanels(OilView.View v) {
        List<Node> out = new ArrayList<>();
        // Kept (KP4): a scope a panel, so one that grows or goes shifts no node of another.
        out.add(Kept.scope("figures", () -> oilFigures(v)));
        boolean narrow = StatementView.narrow();
        VBox wells = Kept.scope("wells", () -> oilWells(v)), units = Kept.scope("units", () -> oilUnits(v));
        wells.setMinWidth(narrow ? 0 : OilView.WELLS_W);
        wells.setPrefWidth(narrow ? Region.USE_COMPUTED_SIZE : OilView.WELLS_W);
        wells.setMaxWidth(narrow ? Double.MAX_VALUE : OilView.WELLS_W);
        units.setMinWidth(0);
        units.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(units, narrow ? null : Priority.ALWAYS);
        // ...the wells over the refinery in the panel (UX10).
        if (narrow) out.addAll(List.of(wells, units));
        else {
            HBox two = Kept.row(OilView.BOX_GAP, wells, units);
            two.setAlignment(Pos.TOP_LEFT);
            out.add(two);
        }
        out.add(Kept.scope("products", () -> oilProducts(v)));
        out.add(Kept.scope("reserve", () -> oilReserve(v)));
        return out;
    }

    /*
     * THE OIL TABLE'S PIECES (oilBox ... oilPill) are also drawn by the land office's landmass table (LandScreen, ET5),
     * so each makes its nodes in a scope of its own (Kept, KP4): whichever page's scope it is called from, a cell is handed
     * back only to a cell, a rule to a rule, a figure to a figure.
     */

    /** A box of the page (mockup 2's .box): the panel's ground, an edge, its rows. */
    static VBox oilBox(Node... rows) {
        return Kept.scope("oilBox", () -> {
            VBox b = Kept.column(8);
            for (Node n : rows) if (n != null) b.getChildren().add(n);
            b.setStyle(String.format("-fx-padding: %s %s %s %s; -fx-background-color: %s; -fx-background-radius: 4;"
                            + " -fx-border-color: %s; -fx-border-radius: 4;", OilView.BOX_PAD_Y, OilView.BOX_PAD_X, OilView.BOX_PAD_Y,
                    OilView.BOX_PAD_X, Palette.PANEL, Palette.EDGE));
            return b;
        });
    }

    /** A box's heading: its title, its line, an (i), and something at its right. */
    static HBox oilHead(String title, String line, String info, Node right) {
        return Kept.scope("oilHead", () -> {
            Label t = Kept.label(title);
            t.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
            t.setMinWidth(Region.USE_PREF_SIZE);
            HBox row = Kept.row(Palette.GAP, t);
            if (info != null) row.getChildren().add(Kept.scope("info", () -> infoButton(info, true)));
            if (line != null) {
                row.getChildren().add(Kept.scope("line", () -> {
                    Label l = Kept.label(line);
                    l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                    l.setMinWidth(0);
                    return l;
                }));
            }
            if (right != null) row.getChildren().addAll(spring(), right);
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /** Words at a size in a colour, wrapping. */
    static Label oilWords(String text, double size, String colour) {
        return Kept.scope("oilWords", () -> {
            Label l = Kept.label(text);
            l.setWrapText(true);
            l.setMinWidth(0);
            l.setStyle(oilWordsStyle(size, colour));
            return l;
        });
    }

    /** The style oilWords() gives its label, whole: a caller that adds to it sets the sum, never reads the label's own. */
    static String oilWordsStyle(double size, String colour) {
        return "-fx-font-size: " + size + "px; -fx-text-fill: " + colour + ";";
    }

    /** A figure at a size in a colour, the regular weight, never cut. */
    static Label oilFigure(String text, double size, String colour) {
        return Kept.scope("oilFigure", () -> {
            Label l = Kept.label(text);
            l.setMinWidth(Region.USE_PREF_SIZE);
            l.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: " + size + "px; -fx-text-fill: " + colour + ";");
            return l;
        });
    }

    /** A tooltip on a node. */
    static void oilTip(Node n, String tip) {
        if (tip == null || tip.isEmpty()) return;
        // Kept (KP4): through Kept.tip, which a kept node's last draw's tooltip is not left on when this draw has none.
        Tooltip t = Kept.tip(n, tip, 250);
        t.setWrapText(true);
        t.setMaxWidth(420);
    }

    /** A swatch: a product's or a series' colour in a small square. */
    static Region oilSwatch(String colour) {
        return Kept.scope("oilSwatch", () -> {
            Region s = Kept.region();
            s.setMinSize(10, 10);
            s.setMaxSize(10, 10);
            s.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 2;");
            return s;
        });
    }

    /** The four figures across the page (mockup 2's .figs). */
    static GridPane oilFigures(OilView.View v) {
        GridPane grid = Kept.grid();
        grid.setHgap(OilView.TILE_GAP);
        grid.setVgap(OilView.TILE_GAP);
        List<OilView.Figure> figures = OilView.figures(v);
        boolean narrow = StatementView.narrow();
        int across = narrow ? 2 : figures.size();
        for (int i = 0; i < across; i++) {
            javafx.scene.layout.ColumnConstraints c = new javafx.scene.layout.ColumnConstraints();
            c.setPercentWidth(100.0 / across);
            Kept.columns(grid).add(c);
        }
        for (int i = 0; i < figures.size(); i++) {
            OilView.Figure f = figures.get(i);
            // Kept (KP4): a scope a tile, by its label.
            grid.add(Kept.scope("tile:" + f.label(), () -> {
                Label label = Kept.label(f.label());
                label.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                Label value = Kept.label(f.value());
                value.setStyle(Palette.figure((int) OilView.FIGURE_SIZE, f.colour()));
                value.setMinWidth(Region.USE_PREF_SIZE);
                Label line = Kept.label(f.line());
                line.setStyle("-fx-font-size: " + OilView.TILE_WORDS + "px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
                line.setMinWidth(0);
                line.setWrapText(narrow);
                VBox tile = Kept.column(2, label, value, line);
                tile.setMaxWidth(Double.MAX_VALUE);
                tile.setStyle(String.format("-fx-padding: 8 %s 8 %s; -fx-background-color: %s; -fx-background-radius: 4;"
                        + " -fx-border-color: %s; -fx-border-radius: 4;", OilView.TILE_PAD_X, OilView.TILE_PAD_X, Palette.RAISED, Palette.EDGE));
                oilTip(tile, f.tip());
                return tile;
            }), i % across, i / across);
        }
        return grid;
    }

    /** THE WELLS: the two cards by kind, the chart with its legend, the investors' words. */
    VBox oilWells(OilView.View v) {
        VBox land = Kept.scope("land", () -> {
            VBox c = oilCard(Icons.WELL, "Land wells", String.format("%,d", v.landWells()));
            for (OilView.Fact f : OilView.landFacts(v)) c.getChildren().add(oilFact(f));
            return c;
        });
        VBox sea = Kept.scope("sea", () -> {
            VBox c = oilCard(Icons.PLATFORM, "Offshore platforms", String.format("%,d", v.platforms().size()));
            if (v.platforms().isEmpty()) {
                c.getChildren().add(oilWords(OilView.noPlatformWords(v), OilView.CARD_WORDS, Palette.TEXT_MUTED));
            } else {
                for (OilView.PlatformLine p : OilView.platformLines(v)) c.getChildren().add(oilPlatform(p));
            }
            for (OilView.Fact f : OilView.seaFacts(v)) c.getChildren().add(oilFact(f));
            return c;
        });
        // ...side by side, as tall as the taller (mockup 2's .wt grid).
        land.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        sea.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        boolean narrow = StatementView.narrow();
        GridPane cards = Kept.grid();
        cards.setHgap(OilView.CARD_GAP);
        cards.setVgap(OilView.CARD_GAP);
        for (int i = 0; i < (narrow ? 1 : 2); i++) {
            javafx.scene.layout.ColumnConstraints c = new javafx.scene.layout.ColumnConstraints();
            c.setPercentWidth(narrow ? 100 : 50);
            Kept.columns(cards).add(c);
        }
        cards.add(land, 0, 0);
        cards.add(sea, narrow ? 0 : 1, narrow ? 1 : 0);

        HBox beside = narrow ? null : Kept.row(10);
        if (beside != null) beside.setAlignment(Pos.CENTER_RIGHT);
        javafx.scene.layout.FlowPane under = narrow ? Kept.flow(12, 4) : null;
        javafx.scene.layout.Pane legend = narrow ? under : beside;
        for (OilView.Series s : v.series()) {
            // Kept (KP4): a scope a series, by its name.
            legend.getChildren().add(Kept.scope("series:" + s.name(), () -> {
                Label name = Kept.label(s.name());
                name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                name.setMinWidth(Region.USE_PREF_SIZE);
                HBox item = Kept.row(4, oilSwatch(s.colour()), name);
                item.setAlignment(Pos.CENTER_LEFT);
                return item;
            }));
        }
        javafx.scene.layout.Pane chart = Kept.plain();
        double wide = narrow ? PanelPieces.WIDE - 2 * OilView.BOX_PAD_X - 2 * OilView.BOX_EDGE : OilView.CHART_W;
        chart.setMinSize(wide, OilView.CHART_HEIGHT);
        Pieces.prefSize(chart, wide, OilView.CHART_HEIGHT);
        chart.setMaxSize(wide, OilView.CHART_HEIGHT);
        // Kept (KP4): the chart's shapes are the last draw's, in a scope of their own (paint() makes each kind in a scope of its own).
        chart.getChildren().setAll(Kept.scope("chart", () -> paint(v.chart(wide, OilView.CHART_HEIGHT), ui.game.getSectors())));

        VBox box = oilBox(oilHead("THE WELLS", "by type", OIL_WELLS_INFO, null), cards,
                oilHead("LOCAL CRUDE · B/D", null, null, beside), under, chart);
        for (String w : OilView.drillingWords(v)) box.getChildren().add(oilWords(w, Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        return box;
    }

    /** A wells card (mockup 2's .wc): its icon, its name, its count at the right. */
    static VBox oilCard(String svg, String name, String count) {
        Label n = Kept.label(name);
        n.setStyle(Palette.strong((int) OilView.CARD_HEAD, Palette.TEXT));
        n.setMinWidth(0);
        HBox head = Kept.row(7, icon(svg, Palette.ORE, 17), n, spring(), oilFigure(count, 12, Palette.TEXT_LABEL));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox card = Kept.column(1, head);
        card.setStyle(String.format("-fx-padding: 8 %s 8 %s; -fx-background-color: %s; -fx-background-radius: 4;"
                + " -fx-border-color: %s; -fx-border-radius: 4;", OilView.CARD_PAD_X, OilView.CARD_PAD_X, Palette.RAISED, Palette.EDGE));
        return card;
    }

    /** A line of a wells card (mockup 2's .kv): its words, its figure at the right. */
    static HBox oilFact(OilView.Fact f) {
        // Kept (KP4): a scope a line, by its words.
        return Kept.scope("fact:" + f.label(), () -> {
            Label l = Kept.label(f.label());
            l.setStyle("-fx-font-size: " + OilView.CARD_WORDS + "px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
            l.setMinWidth(0);
            HBox row = Kept.row(8, l, spring(), oilFigure(f.value(), OilView.CARD_WORDS, f.colour()));
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /** A platform's lines (mockup 2's .plat): its colour, its name and its figure, and under them its words. */
    static VBox oilPlatform(OilView.PlatformLine p) {
        // Kept (KP4): a scope a platform, by its name.
        return Kept.scope("platform:" + p.name(), () -> {
            Label name = Kept.label(p.name());
            name.setStyle("-fx-font-size: " + OilView.CARD_WORDS + "px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
            name.setMinWidth(0);
            HBox top = Kept.row(OilView.DOT_GAP, oilSwatch(p.colour()), name, spring(),
                    oilFigure(p.figure(), OilView.CARD_WORDS, Palette.TEXT));
            top.setAlignment(Pos.CENTER_LEFT);
            Label words = oilWords(p.words(), OilView.CARD_WORDS - 1, Palette.TEXT_MUTED);
            // ...set whole (KP4): the label's own style from this draw, not last month's with the padding on it already.
            words.setStyle(oilWordsStyle(OilView.CARD_WORDS - 1, Palette.TEXT_MUTED) + " -fx-padding: 0 0 0 "
                    + (OilView.DOT + OilView.DOT_GAP) + ";");
            VBox lines = Kept.column(0, top, words);
            lines.setStyle("-fx-padding: 3 0 3 0; -fx-border-color: #1d2b3c transparent transparent transparent;");
            oilTip(lines, p.tip());
            return lines;
        });
    }

    /** A table's grid and its heads: a column a width (0: it takes the rest), each column's cells to the right where `right` says. */
    static GridPane oilTable(double[] widths, String[] heads, boolean[] right) {
        // Kept (KP4): the grid hands back its column constraints (Kept.grid()), and they are added here every draw.
        return Kept.scope("oilTable", () -> {
            GridPane g = Kept.grid();
            g.setVgap(3);
            for (int i = 0; i < widths.length; i++) {
                javafx.scene.layout.ColumnConstraints c = new javafx.scene.layout.ColumnConstraints();
                if (widths[i] > 0) {
                    c.setMinWidth(widths[i]);
                    c.setPrefWidth(widths[i]);
                    c.setMaxWidth(widths[i]);
                } else {
                    c.setMinWidth(0);
                    c.setHgrow(Priority.ALWAYS);
                }
                c.setHalignment(right[i] ? javafx.geometry.HPos.RIGHT : javafx.geometry.HPos.LEFT);
                Kept.columns(g).add(c);
                Label h = Kept.label(heads[i].toUpperCase());
                h.setStyle(Palette.words((int) OilView.HEAD_WORDS, Palette.TEXT_MUTED));
                h.setMinWidth(0);
                g.add(oilCell(h, right[i]), i, 0);
            }
            return g;
        });
    }

    /** A cell: its node in the cell's padding, to the left or the right; a left cell's words wrap in the column's width. */
    static HBox oilCell(Node n, boolean right) {
        return Kept.scope("oilCell", () -> {
            HBox c = Kept.row(0, n);
            // ...set on both sides (KP4): a cell handed back from a left one to a right one loses the node's grow.
            HBox.setHgrow(n, right ? null : Priority.ALWAYS);
            c.setAlignment(right ? Pos.TOP_RIGHT : Pos.TOP_LEFT);
            c.setMinWidth(0);
            c.setStyle(String.format("-fx-padding: 3 %s 3 %s;", OilView.CELL_PAD_X, OilView.CELL_PAD_X));
            return c;
        });
    }

    /** A rule under a table's row. */
    static Region oilRule() {
        return Kept.scope("oilRule", () -> {
            Region r = Kept.region();
            r.setMinHeight(1);
            r.setMaxHeight(1);
            r.setMaxWidth(Double.MAX_VALUE);
            r.setStyle("-fx-background-color: #18263a;");
            return r;
        });
    }

    /** A pill (mockup 2's .pill): its words in its colour, an edge of it. */
    static Label oilPill(String text, String colour) {
        return Kept.scope("oilPill", () -> {
            Label l = Kept.label(text);
            l.setMinWidth(Region.USE_PREF_SIZE);
            l.setStyle(String.format("-fx-font-size: %spx; -fx-text-fill: %s; -fx-padding: 1 %s 1 %s; -fx-border-color: %s;"
                    + " -fx-border-radius: 3; -fx-background-radius: 3;", OilView.PILL_WORDS, colour, OilView.PILL_PAD_X,
                    OilView.PILL_PAD_X, tint(colour, .45)));
            return l;
        });
    }

    /** THE REFINERY: its units as a table, and the refiners' word. */
    VBox oilUnits(OilView.View v) {
        if (StatementView.narrow()) return Kept.scope("panel", () -> oilUnitRows(v));
        boolean[] right = { false, true, true, true, false };
        GridPane t = oilTable(OilView.UNIT_WIDTHS, OilView.UNIT_HEADS, right);
        int row = 1;
        for (OilView.UnitLine u : OilView.unitLines(v)) {
            final int at = row;
            // Kept (KP4): a scope a unit, by its name, so one that comes or goes shifts no other row's nodes.
            Kept.scope("unit:" + u.name(), () -> unitRow(t, u, at));
            row += 2;
        }
        VBox box = oilBox(oilHead("THE REFINERY", "its units · spread: what a unit makes less its feed, a litre of feed, at the"
                + " city's own prices", OIL_UNITS_INFO, null), t);
        String w = OilView.orderingWords(v);
        if (w != null) box.getChildren().add(oilWords(w, Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        return box;
    }

    /** ...in the panel (UX10): a unit a few lines - its name, count and state, what it turns into what, its three figures named, and its words. */
    private VBox oilUnitRows(OilView.View v) {
        VBox rows = Kept.column(0);
        boolean first = true;
        for (OilView.UnitLine u : OilView.unitLines(v)) {
            final boolean top = first;
            first = false;
            rows.getChildren().add(Kept.scope("unit:" + u.name(), () -> {
                Label name = Kept.label(u.name());
                name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT));
                name.setMinWidth(0);
                HBox head = Kept.row(6, name, oilFigure(u.count(), OilView.CELL, Palette.TEXT_MUTED), spring(), oilPill(u.state(), u.stateColour()));
                head.setAlignment(Pos.CENTER_LEFT);
                javafx.scene.layout.FlowPane figures = Kept.flow(16, 2);
                figures.getChildren().addAll(
                        unitFigure(OilView.UNIT_HEADS[1], u.barrels(), Palette.TEXT_LABEL),
                        unitFigure(OilView.UNIT_HEADS[2], u.running(), "on site".equals(u.running()) ? Palette.ACCENT : "idle".equals(u.running()) ? Palette.WARN : Palette.TEXT_LABEL),
                        unitFigure(OilView.UNIT_HEADS[3], u.spread(), u.spreadColour()));
                VBox row = Kept.column(2, head, oilWords(u.what(), OilView.CELL, Palette.TEXT_MUTED), figures);
                if (u.words() != null && !u.words().isEmpty()) row.getChildren().add(Kept.scope("words", () -> oilWords(u.words(), OilView.CELL, Palette.TEXT_MUTED)));
                row.setStyle("-fx-padding: 6 0 6 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: " + (top ? 0 : 1) + " 0 0 0;");
                oilTip(row, u.tip());
                return row;
            }));
        }
        VBox box = oilBox(oilHead("THE REFINERY", "its units", OIL_UNITS_INFO, null), rows);
        box.getChildren().add(Kept.scope("spread", () -> oilWords("spread: what a unit makes less its feed, a litre of feed, at the city's own prices", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        String w = OilView.orderingWords(v);
        if (w != null) box.getChildren().add(Kept.scope("ordering", () -> oilWords(w, Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        return box;
    }

    private static HBox unitFigure(String what, String figure, String tone) {
        return Kept.scope("unitFigure:" + what, () -> {
            HBox h = Kept.row(5, caption(what, Palette.TEXT_MUTED), oilFigure(figure, OilView.CELL, tone));
            h.setAlignment(Pos.CENTER_LEFT);
            return h;
        });
    }

    /** One unit's two grid rows, a rule and its cells, from grid row `row` of the table. */
    private static void unitRow(GridPane t, OilView.UnitLine u, int row) {
        t.add(oilRule(), 0, row, OilView.UNIT_WIDTHS.length, 1);
        Label name = Kept.label(u.name());
        name.setStyle(Palette.Fonts.sansMedium() + " -fx-font-size: " + OilView.CELL + "px; -fx-text-fill: " + Palette.TEXT + ";");
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox top = Kept.row(6, name, oilFigure(u.count(), OilView.CELL, Palette.TEXT_MUTED));
        top.setAlignment(Pos.BASELINE_LEFT);
        VBox first = Kept.column(1, top, oilWords(u.what(), OilView.HEAD_WORDS, Palette.TEXT_MUTED));
        first.setMinWidth(0);
        HBox c0 = oilCell(first, false);
        oilTip(c0, u.tip());
        t.add(c0, 0, row + 1);
        t.add(oilCell(oilFigure(u.barrels(), OilView.CELL, Palette.TEXT_LABEL), true), 1, row + 1);
        t.add(oilCell(oilFigure(u.running(), OilView.CELL, "on site".equals(u.running()) ? Palette.ACCENT
                : "idle".equals(u.running()) ? Palette.WARN : Palette.TEXT_LABEL), true), 2, row + 1);
        t.add(oilCell(oilFigure(u.spread(), OilView.CELL, u.spreadColour()), true), 3, row + 1);
        HBox state = Kept.row(OilView.PILL_GAP, oilPill(u.state(), u.stateColour()),
                oilWords(u.words(), OilView.CELL_NOTE, Palette.TEXT_MUTED));
        state.setAlignment(Pos.CENTER_LEFT);
        HBox c4 = oilCell(state, false);
        oilTip(c4, u.tip());
        t.add(c4, 4, row + 1);
    }

    /** PRODUCTS: crude and the nine, a row each. */
    VBox oilProducts(OilView.View v) {
        if (StatementView.narrow()) return Kept.scope("panel", () -> oilProductRows(v));
        boolean[] right = { false, true, true, true, true, true, true, true, false };
        GridPane t = oilTable(OilView.PRODUCT_WIDTHS, OilView.PRODUCT_HEADS, right);
        int row = 1;
        for (OilView.ProductLine p : OilView.productLines(v)) {
            final int at = row;
            // Kept (KP4): a scope a product, by its name.
            Kept.scope("product:" + p.name(), () -> productRow(t, p, at));
            row += 2;
        }
        return oilBox(oilHead("PRODUCTS", OilView.PRODUCTS_WORDS, OIL_PRODUCTS_INFO, oilWords(OilView.PRODUCTS_RIGHT,
                Palette.SIZE_LABEL, Palette.TEXT_MUTED)), t);
    }

    /** The products' columns in the panel: the product takes the rest. */
    static final double[] PANEL_PRODUCTS = { 0, 66, 64, 64, 64, 64 };

    /** ...and their heads. */
    static final String[] PANEL_PRODUCT_HEADS = { "Product", "price", "made", "used", "imports", "exports" };

    /** The products in the panel (UX10): what each costs here and the month's litres; the world's price, its ladder and where each went are the wide table's. */
    private VBox oilProductRows(OilView.View v) {
        GridPane t = oilTable(PANEL_PRODUCTS, PANEL_PRODUCT_HEADS, new boolean[] { false, true, true, true, true, true });
        int row = 1;
        for (OilView.ProductLine p : OilView.productLines(v)) {
            final int at = row;
            Kept.scope("product:" + p.name(), () -> {
                t.add(oilRule(), 0, at, PANEL_PRODUCTS.length, 1);
                Label name = Kept.label(p.name());
                name.setStyle("-fx-font-size: " + OilView.CELL + "px; -fx-text-fill: " + Palette.TEXT + ";");
                name.setWrapText(true);
                name.setMinWidth(0);
                HBox first = Kept.row(7, oilSwatch(p.colour()), name);
                first.setAlignment(Pos.CENTER_LEFT);
                HBox c0 = oilCell(first, false);
                oilTip(c0, p.tip());
                t.add(c0, 0, at + 1);
                String[] figs = { p.price(), p.made(), p.used(), p.imported(), p.exported() };
                for (int i = 0; i < figs.length; i++) {
                    t.add(oilCell(oilFigure(figs[i], OilView.CELL, i == 3 && p.hot() ? Palette.WARN : Palette.TEXT_LABEL), true), i + 1, at + 1);
                }
            });
            row += 2;
        }
        return oilBox(oilHead("PRODUCTS", null, OIL_PRODUCTS_INFO, null), oilWords(OilView.PRODUCTS_WORDS, Palette.SIZE_LABEL, Palette.TEXT_MUTED), t,
                Kept.scope("wide", () -> PanelPieces.openWide(ui, "The world's prices, and where each went", null)));
    }

    /** One product's two grid rows, a rule and its cells, from grid row `row` of the table. */
    private static void productRow(GridPane t, OilView.ProductLine p, int row) {
        t.add(oilRule(), 0, row, OilView.PRODUCT_WIDTHS.length, 1);
        Label name = Kept.label(p.name());
        name.setStyle("-fx-font-size: " + OilView.CELL + "px; -fx-text-fill: " + Palette.TEXT + ";");
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox first = Kept.row(7, oilSwatch(p.colour()), name);
        if (p.note() != null) first.getChildren().add(oilWords("(" + p.note() + ")", OilView.CELL_NOTE, Palette.TEXT_MUTED));
        first.setAlignment(Pos.CENTER_LEFT);
        HBox c0 = oilCell(first, false);
        oilTip(c0, p.tip());
        t.add(c0, 0, row + 1);
        String[] figs = { p.price(), p.world(), p.ladder(), p.made(), p.used(), p.imported(), p.exported() };
        for (int i = 0; i < figs.length; i++) {
            t.add(oilCell(oilFigure(figs[i], OilView.CELL, i == 5 && p.hot() ? Palette.WARN : Palette.TEXT_LABEL), true), i + 1, row + 1);
        }
        t.add(oilCell(oilWords(p.where(), OilView.CELL_NOTE, Palette.TEXT_MUTED), false), 8, row + 1);
    }

    /** THE STRATEGIC RESERVE: its lines, and its two levers on dial cards; or the words that none stands. */
    VBox oilReserve(OilView.View v) {
        OilView.Reserve r = v.reserve();
        HBox head = oilHead("THE STRATEGIC RESERVE", "the city's own crude, in its own tanks", OIL_RESERVE_INFO, null);
        if (!r.shown()) return oilBox(head, oilWords(OilView.NO_RESERVE, Palette.SIZE_LABEL + 1, Palette.TEXT_MUTED));
        GridPane facts = Kept.grid();
        facts.setHgap(24);
        facts.setVgap(2);
        int across = StatementView.narrow() ? 1 : 2;
        for (int i = 0; i < across; i++) {
            javafx.scene.layout.ColumnConstraints c = new javafx.scene.layout.ColumnConstraints();
            c.setPercentWidth(100.0 / across);
            Kept.columns(facts).add(c);
        }
        List<OilView.Fact> lines = OilView.reserveFacts(v);
        for (int i = 0; i < lines.size(); i++) facts.add(oilFact(lines.get(i)), i % across, i / across);
        Game g = ui.game;

        // The two dials keep the player's hand (KP2: Kept.held in Ladder.build(), the listener added once and reading the
        // ladder of the latest build): a month that lands mid-drag sets neither the range nor the thumb. A dial that has
        // no range this month (the reserve full, or empty) has no ladder, and its card is a scope of its own for that, since a
        // card with a dial and one without are not the same nodes (Levers.dialCard's ladder makes a column and a row of its own).
        double fillMost = Math.max(r.fillMost(), r.fill());
        Ladder fill = fillMost > 0 ? ui.policyScreen.ownLadder("reserveFill", r.fill(), Ladder.dimensionless(0, fillMost, OilView.step(fillMost)),
                RefineryView::tonnes) : null;
        double fillWant = ui.policyScreen.staged("reserveFill", r.fill());
        VBox fillCard = Kept.scope(fill != null ? "fill: a dial" : "fill: no dial", () -> Levers.dialCard(new Levers.DialCard(
                Icons.TANK, Palette.ORE, "FILL", OIL_RESERVE_INFO, OilView.fillReading(r), OilView.fillStatus(r), null, fill, fillWant,
                effects(g, x -> OilView.fillEffects(r, x)), RESERVE_CAVEAT, RESERVE_CAVEAT_INFO,
                ui.policyScreen.applyFoot("reserveFill", "Order " + RefineryView.tonnes(fillWant) + " of crude",
                        () -> g.fillReserve(fillWant))),
                RESERVE_LADDER, false));

        double releaseMost = r.releaseMost();
        Ladder release = releaseMost > 0 ? ui.policyScreen.ownLadder("reserveRelease", r.release(),
                Ladder.dimensionless(0, releaseMost, OilView.step(releaseMost)), t -> RefineryView.tonnes(t) + " a month") : null;
        double releaseWant = ui.policyScreen.staged("reserveRelease", r.release());
        VBox releaseCard = Kept.scope(release != null ? "release: a dial" : "release: no dial", () -> Levers.dialCard(new Levers.DialCard(
                Icons.DROP, Palette.ORE, "RELEASE", OIL_RESERVE_INFO, OilView.releaseReading(r), OilView.releaseStatus(r), null,
                release, releaseWant, effects(g, x -> OilView.releaseEffects(r, x)), RELEASE_CAVEAT, OIL_RESERVE_INFO,
                ui.policyScreen.applyFoot("reserveRelease", releaseWant > 0 ? "Release " + RefineryView.tonnes(releaseWant)
                        + " a month" : "Stop the release", () -> g.releaseReserve(releaseWant))),
                RESERVE_LADDER, false));
        return oilBox(head, facts, fillCard, releaseCard);
    }

    /** A lever's effects (OilView.Effect) as the dial card's rows: tonnes in the model's words, money in the city's mark. */
    static java.util.function.DoubleFunction<List<Pieces.Effect>> effects(Game g,
            java.util.function.DoubleFunction<List<OilView.Effect>> of) {
        return x -> {
            List<Pieces.Effect> out = new ArrayList<>();
            for (OilView.Effect e : of.apply(x)) {
                java.util.function.DoubleFunction<String> fmt = e.unit() == OilView.Unit.MONEY ? t -> FundScreen.d(g, t)
                        : RefineryView::tonnes;
                out.add(Pieces.Effect.of(e.label(), e.before(), e.after(), fmt));
            }
            return out;
        };
    }

    /* ------------------- OPERATIONS · FREIGHT (FR4, 2026-10-19) -------------------
       Batch FR4 (docs/studies/spec-freight-and-infrastructure.md 6, "Sectors >
       Freight", board 2 of docs/studies/freight/): since FR2, FR3, FR6 and FR7
       Freight is three businesses in one set of books - Haulage's trucks, the
       railway and the quay - and its page showed them as one list of lines under
       the railway's. It opens now on a DIVISION STRIP, All · Haulage · Rail ·
       Ports, and the chosen division's cards above the generic flow card:

       - ALL is the city's freight this month in legs: one bar for the long haul
         (the world's lorries, the railway, the ships) and one for the city leg
         (Haulage's trucks, the railway's sidings), to one scale, the paid-abroad
         bars hatched, each bar a door to its division; under it a card a
         division with its three or four figures.
       - HAULAGE is the trucks against the trucks the plant standing asks for,
         the depots and their places, the quote against the rule's target, the
         shippers it billed and its figures.
       - RAIL is the wagon sets against what the track needs, the track, what it
         carried and what the sidings carried door to door, the quote as a share
         of the lorry rate against its floor, and the shippers billed.
       - PORTS is the berths by kind, the tonnes against their room with a fill
         bar, what a tonne costs to handle, the dues paid to the city, and the
         shippers billed for handling.

       NOTHING HERE IS WORKED OUT: every figure, flag and door is FreightView's
       (the model's, pure, held by FreightViewCheck); this draws it - the legs
       as LegBar, the fleets and quotes as Pieces' segment bars, the figures as
       the statement's fact grid. WHICH DIVISION is a field kept while the game
       runs and not saved, like detailsOpen: a chip or a bar sets it and the
       page is drawn again from the top, and the clock's redraws keep it and the
       page's scroll, as for every sector. What FreightView leaves out is left
       out here: the vans' tonnes (the distribution leg, said in a line) and
       Haulage's rule floor (shown as a dash). */

    /** What the division strip's (i) says. */
    static final String FREIGHT_STRIP_INFO = "Freight is three businesses in one set of books: Haulage's trucks, the "
            + "railway and the quay. All is the month's tonnes in legs, with a card a division. Each division is its "
            + "fleet against what it needs, its quote with the rule's floor and target where the model keeps them, "
            + "and the shippers it billed this month.";

    /** The legs card's (i). */
    static final String FREIGHT_LEGS_INFO = "Every tonne that crossed the city's boundary went the long haul by the "
            + "world's lorries, the railway or a ship; the tonnes inside the city went the city leg by Haulage's trucks "
            + "or the railway's sidings (the home tonnes railed door to door and the port yard's). Both bars are to "
            + "one scale. A hatched bar is paid abroad - the world's lorries and the ships. A bar with a division "
            + "behind it opens that division. The distribution leg - the sectors' own vans - is not a month's flow in "
            + "the model (a van's load is the size of a fleet), so it is not drawn.";

    /** The shippers card's (i). */
    static final String FREIGHT_SHIPPERS_INFO = "The shippers billed by this division this month, largest bill first: each sector's is the "
            + "line it carries on its own input page, and the power plants' is taken from the electricity income. A sector's name opens its operations.";

    /** The division the Freight sector's Operations page is open on - kept while the game runs, not saved (FR4); InfrastructureScreen's doors may set it before opening the page. */
    FreightView.Division freightDivision = FreightView.Division.ALL;

    /** The colour a mode's bar is drawn in: the world's lorries slate, the railway steel, the ships blue, Haulage's trucks sand, the sidings a step darker than the railway. */
    static String modeColour(FreightView.Mode mode) {
        return switch (mode) {
            case WORLD_LORRY -> Palette.TEXT_SPENT;
            case RAIL -> Palette.TEXT_2;
            case SEA -> Palette.ACCENT_FILL;
            case TRUCK -> Palette.ORE;
            case SIDING -> Palette.TEXT_3;
        };
    }

    /** The dot a division's chip wears: the mode it is mostly about, and steel for All. */
    static String divisionColour(FreightView.Division division) {
        return switch (division) {
            case ALL -> Palette.TEXT_2;
            case HAULAGE -> modeColour(FreightView.Mode.TRUCK);
            case RAIL -> modeColour(FreightView.Mode.RAIL);
            case PORTS -> modeColour(FreightView.Mode.SEA);
        };
    }

    /** A whole number with its thousands grouped. */
    static String n0(double v) { return String.format("%,.0f", v); }

    /** Tonnes in the short form: "412k t". */
    static String tShort(double t) { return shortNumber(t) + " t"; }

    /** Freight's cards, in the page's order: the division strip, then the chosen division. */
    List<Node> freightPanels(FreightView.View v) {
        List<Node> out = new ArrayList<>();
        out.add(Kept.scope("strip", this::freightStrip));
        switch (freightDivision) {
            case HAULAGE -> out.addAll(haulagePanels(v));
            case RAIL -> out.addAll(railPanels(v));
            case PORTS -> out.addAll(portsPanels(v));
            default -> out.addAll(freightAll(v));
        }
        return out;
    }

    /** One of the divisions, from the top of the page. */
    void openFreightDivision(FreightView.Division division) {
        freightDivision = division;
        ui.innerScrollAt.remove("showSectorMenu:body");
        showSectorMenu();
    }

    /** DIVISION, and its four chips: All, Haulage, Rail, Ports, each with the dot of its mode. */
    HBox freightStrip() {
        FreightView.Division[] all = FreightView.Division.values();
        String[] names = new String[all.length];
        javafx.scene.Node[] dots = new javafx.scene.Node[all.length];
        for (int i = 0; i < all.length; i++) {
            names[i] = all[i].label();
            // Kept (KP4): the dot a chip wears is handed over where the chip is made (Pieces.chipStrip's graphics form).
            javafx.scene.shape.Circle dot = Kept.of(javafx.scene.shape.Circle.class, javafx.scene.shape.Circle::new);
            dot.setRadius(3.5);
            dot.setFill(javafx.scene.paint.Color.web(divisionColour(all[i])));
            dots[i] = dot;
        }
        javafx.scene.layout.FlowPane chips = chipStrip(names, dots, 6, freightDivision.label(), Palette.SIZE_LABEL + 1, pick -> {
            for (FreightView.Division d : all) if (d.label().equals(pick)) openFreightDivision(d);
        });
        chips.setAlignment(Pos.CENTER_LEFT);
        Label cap = Kept.label("DIVISION");
        cap.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        cap.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(Palette.GAP, cap, infoButton(FREIGHT_STRIP_INFO, false), chips);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A door to a division in the accent: "Haulage ›". */
    Label freightDoor(String words, FreightView.Division division) {
        // Kept (KP4): a scope of its own, so a door is handed back only to a door.
        return Kept.scope("freightDoor", () -> {
            Label l = Kept.label(words);
            l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-cursor: hand;");
            l.setMinWidth(Region.USE_PREF_SIZE);
            Kept.give(l.onMouseClickedProperty(), e -> openFreightDivision(division));
            return l;
        });
    }

    /* ----------------------------------- ALL ----------------------------------- */

    /** The legs card, then a card a division. */
    List<Node> freightAll(FreightView.View v) {
        FreightView.HaulagePage h = v.haulage();
        FreightView.RailPage r = v.rail();
        FreightView.PortsPage p = v.ports();
        List<Sector.Line> haul = new ArrayList<>();
        haul.add(Sector.Line.of("Trucks", n0(h.trucks()) + " of " + n0(h.needed()) + " needed",
                h.shortBy() > 0 ? Sector.Line.Tone.WARN : Sector.Line.Tone.NONE));
        haul.add(Sector.Line.of("Depots", h.depots() + " · " + n0(h.depotRoom()) + " places"));
        haul.add(Sector.Line.of("Quote", quoteWords(h.quote())));
        List<Sector.Line> rail = new ArrayList<>();
        rail.add(Sector.Line.of("Wagon sets", n0(r.sets()) + " of " + n0(r.setsNeeded()),
                r.sets() < r.setsNeeded() ? Sector.Line.Tone.WARN : Sector.Line.Tone.NONE));
        rail.add(Sector.Line.of("Track", tShort(r.track()) + " a month"));
        rail.add(Sector.Line.of("Carried", tShort(r.carried()) + " + " + tShort(legTonnes(v.legs(), FreightView.Mode.SIDING)) + " siding"));
        rail.add(Sector.Line.of("Quote", quoteWords(r.quote())));
        List<Sector.Line> port = new ArrayList<>();
        for (FreightView.Berth b : p.kinds()) {
            port.add(Sector.Line.of(b.kind().label(), b.berths() == 0 ? "none standing"
                    : b.berths() + " · " + BuildScreen.pct(b.use())));
        }
        port.add(Sector.Line.of("Dues to the city", m(p.duesPaid()) + " a month"));
        boolean narrow = StatementView.narrow();
        GridPane trio = equalColumns(narrow ? 1 : 3, Palette.GAP_LOOSE);
        // Kept (KP4): the legs card and a card a division are a scope each, the divisions keyed by their own.
        trio.add(Kept.scope(FreightView.Division.HAULAGE, () -> divisionCard("HAULAGE", FreightView.Division.HAULAGE, haul)), 0, 0);
        trio.add(Kept.scope(FreightView.Division.RAIL, () -> divisionCard("RAIL", FreightView.Division.RAIL, rail)), narrow ? 0 : 1, narrow ? 1 : 0);
        trio.add(Kept.scope(FreightView.Division.PORTS, () -> divisionCard("PORTS", FreightView.Division.PORTS, port)), narrow ? 0 : 2, narrow ? 2 : 0);
        return List.of(Kept.scope("legs", () -> freightLegs(v.legs())), trio);
    }

    /** A division's summary: its name, a door into it, and its few figures. */
    VBox divisionCard(String title, FreightView.Division division, List<Sector.Line> lines) {
        return card(head(title, null, freightDoor(division.label() + " ›", division)),
                factGrid(lines, 1, SectorScreen::toneColour));
    }

    /** The tonnes the legs chart keeps for a mode. */
    static double legTonnes(FreightView.Legs legs, FreightView.Mode mode) {
        for (FreightView.Row r : legs.rows()) if (r.mode() == mode) return r.tonnes();
        return 0;
    }

    /** A quote as the division states it: a price a tonne, or a share of what a lorry charges; "estimated" until a month has struck it. */
    static String quoteWords(FreightView.Quote q) {
        String say = say(q, q.quote());
        return q.known() ? say : say + " (estimated)";
    }

    /** One figure of a quote in its unit. */
    static String say(FreightView.Quote q, double value) {
        return q.unit() == FreightView.Unit.SHARE_OF_LORRY ? BuildScreen.pct(value) + " of the lorry rate"
                : unitPrice(value) + " a tonne";
    }

    /** THE CITY'S FREIGHT THIS MONTH, IN LEGS: a bar a leg, its modes in segments, and the key. */
    VBox freightLegs(FreightView.Legs legs) {
        double scale = Math.max(legs.longHaul(), legs.cityLeg());
        VBox rows = Kept.column(Palette.GAP_LOOSE,
                legRow(FreightView.Leg.LONG_HAUL, legs.longHaul(), legs.of(FreightView.Leg.LONG_HAUL), scale),
                legRow(FreightView.Leg.CITY_LEG, legs.cityLeg(), legs.of(FreightView.Leg.CITY_LEG), scale));
        // The distribution leg: named, and why it has no bar.
        rows.getChildren().add(Kept.scope("distribution", () -> {
            Label dist = Kept.label("Distribution");
            dist.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
            VBox distName = Kept.column(2, dist, figure("the sectors' own vans", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            distName.setMinWidth(LEG_NAME);
            distName.setPrefWidth(LEG_NAME);
            distName.setMaxWidth(LEG_NAME);
            Label why = caption("not counted: a van's load is the size of a fleet, not a month's flow", Palette.TEXT_MUTED);
            HBox.setHgrow(why, Priority.ALWAYS);
            HBox distRow = Kept.row(Palette.GAP_LOOSE, distName, why);
            distRow.setAlignment(Pos.CENTER_LEFT);
            return distRow;
        }));
        // The key: a swatch a mode, with its tonnes.
        javafx.scene.layout.FlowPane key = Kept.flow(16, 6);
        for (FreightView.Row r : legs.rows()) {
            key.getChildren().add(Kept.scope("mode:" + r.mode(), () -> {
                Label name = Kept.label(r.mode().label());
                name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                HBox item = Kept.row(6, modeSwatch(r.mode(), r.abroad()), name,
                        figure(tShort(r.tonnes()), Palette.SIZE_LABEL, Palette.TEXT_HEAD));
                item.setAlignment(Pos.CENTER_LEFT);
                return item;
            }));
        }
        key.getChildren().add(Kept.scope("hatched", () -> figure("hatched: paid abroad", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        VBox card = card(head("THE CITY'S FREIGHT THIS MONTH, IN LEGS", FREIGHT_LEGS_INFO,
                StatementView.narrow() ? null : hint("tonnes a month, by leg and mode")), rows, key);
        if (!(scale > 0)) {
            card.getChildren().add(Kept.scope("none yet", () ->
                    caption("No freight has been hauled yet: the bars fill after the first month.", Palette.TEXT_MUTED)));
        }
        return card;
    }

    /** A mode's swatch: its colour in a small block, hatched over where the tonnes are paid abroad. */
    static javafx.scene.layout.StackPane modeSwatch(FreightView.Mode mode, boolean abroad) {
        javafx.scene.layout.StackPane swatch = Kept.stack(swatchBlock(javafx.scene.paint.Color.web(modeColour(mode))));
        // Kept (KP4): the hatching over it is a scope of its own, since a swatch has it only where the mode is paid abroad.
        if (abroad) swatch.getChildren().add(Kept.scope("hatched", () -> swatchBlock(hatch(Palette.STAGE, .6))));
        return swatch;
    }

    /** One 14 by 10 block of a swatch, in a paint. */
    private static javafx.scene.shape.Rectangle swatchBlock(javafx.scene.paint.Paint paint) {
        javafx.scene.shape.Rectangle r = Kept.of(javafx.scene.shape.Rectangle.class, javafx.scene.shape.Rectangle::new);
        r.setWidth(14);
        r.setHeight(10);
        r.setFill(paint);
        return r;
    }

    /** The width of a leg's name column. */
    static final double LEG_NAME = 120;

    /** A leg: its name and tonnes, and its bar. */
    HBox legRow(FreightView.Leg leg, double total, List<FreightView.Row> rows, double scale) {
        // Kept (KP4): a scope keyed by the leg, so its bar is the one it had last month.
        return Kept.scope(leg, () -> {
            Label name = Kept.label(leg.label());
            name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
            VBox left = Kept.column(2, name, figure(RefineryView.tonnes(total), Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            left.setMinWidth(LEG_NAME);
            left.setPrefWidth(LEG_NAME);
            left.setMaxWidth(LEG_NAME);
            LegBar bar = legBar(rows, scale, this::openFreightDivision);
            HBox.setHgrow(bar, Priority.ALWAYS);
            HBox row = Kept.row(Palette.GAP_LOOSE, left, bar);
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /** A leg's bar, kept: the one the last draw made, told its rows and its scale (Kept: a picture is told its figures by set()). */
    static LegBar legBar(List<FreightView.Row> rows, double scale, java.util.function.Consumer<FreightView.Division> door) {
        LegBar bar = Kept.of(LegBar.class, LegBar::new);
        bar.set(rows, scale, door);
        return bar;
    }

    /**
     * A leg's bar: its modes' tonnes end to end to the scale given, each in its
     * mode's colour, hatched where the tonnes are paid abroad, named when the
     * name fits and always in a tooltip, and a door to its division where it
     * has one (the world's lorries have none).
     *
     * <p>Kept (KP4): made once through Kept.of and told each month's rows by set(), which keeps its blocks,
     * stripes and labels while their count holds and builds them afresh when it changes; its parts are its
     * own, made with new, as a picture's are.
     */
    static final class LegBar extends javafx.scene.layout.Pane {
        /** The bar's height, in pixels: 26. */
        static final double BAND = 26;
        private List<FreightView.Row> rows = List.of();
        private double scale;
        private java.util.function.Consumer<FreightView.Division> door = d -> { };
        private final Region track = new Region();
        private final List<javafx.scene.shape.Rectangle> blocks = new ArrayList<>(), stripes = new ArrayList<>();
        private final List<Label> labels = new ArrayList<>();
        /** What the layout read at the last set(): see layoutKey(). */
        private String laidOut;

        LegBar() {
            track.setStyle("-fx-background-color: " + Palette.CONTROL + ";");
            getChildren().add(track);
            setMinHeight(BAND);
            setPrefHeight(BAND);
            setMaxHeight(BAND);
            setMinWidth(0);
            setPrefWidth(200);
            setMaxWidth(Double.MAX_VALUE);
        }

        /** The month's rows, scale and door: the parts are kept while the rows are as many as they were. */
        void set(List<FreightView.Row> rows, double scale, java.util.function.Consumer<FreightView.Division> door) {
            this.rows = rows;
            this.scale = scale;
            this.door = door;
            boolean built = rows.size() != blocks.size();
            if (built) build();
            for (int i = 0; i < rows.size(); i++) {
                FreightView.Row r = rows.get(i);
                javafx.scene.shape.Rectangle block = blocks.get(i), stripe = stripes.get(i);
                block.setFill(javafx.scene.paint.Color.web(modeColour(r.mode())));
                // The tooltip and the door are told each time: the mode and its division are the month's.
                Kept.tip(block, r.mode().label() + " · " + RefineryView.tonnes(r.tonnes())
                        + (r.abroad() ? " · paid abroad" : "")
                        + (r.door() == FreightView.Division.ALL ? "" : "\n" + r.door().label() + " ›"), 200);
                boolean opens = r.door() != FreightView.Division.ALL;
                Kept.give(block.cursorProperty(), opens ? javafx.scene.Cursor.HAND : null);
                final FreightView.Division opened = r.door();
                Kept.give(block.onMouseClickedProperty(), opens ? e -> this.door.accept(opened) : null);
                Label label = labels.get(i);
                label.setText(r.mode().label() + " " + shortNumber(r.tonnes()));
            }
            String key = layoutKey();
            if (built || !key.equals(laidOut)) {
                laidOut = key;
                requestLayout();
            }
        }

        /** The parts made afresh, a block, its stripe and its label a row, over the track. */
        private void build() {
            blocks.clear();
            stripes.clear();
            labels.clear();
            List<Node> all = new ArrayList<>();
            all.add(track);
            for (int i = 0; i < rows.size(); i++) {
                javafx.scene.shape.Rectangle block = new javafx.scene.shape.Rectangle();
                blocks.add(block);
                all.add(block);
                javafx.scene.shape.Rectangle stripe = new javafx.scene.shape.Rectangle();
                Kept.give(stripe.mouseTransparentProperty(), true);
                Kept.give(stripe.visibleProperty(), rows.get(i).abroad());
                stripe.setFill(hatch(Palette.STAGE, .6));
                stripes.add(stripe);
                all.add(stripe);
                Label label = new Label();
                Kept.give(label.mouseTransparentProperty(), true);
                label.setStyle(Palette.figure(Palette.SIZE_CAPTION, Palette.TEXT_HEAD) + " -fx-background-color: "
                        + tint(Palette.STAGE, .55) + "; -fx-background-radius: 2; -fx-padding: 1 4 1 4;");
                labels.add(label);
                all.add(label);
            }
            getChildren().setAll(all);
        }

        /** Every figure and word the layout reads, in one string: laid out again only when it differs. */
        private String layoutKey() {
            StringBuilder s = new StringBuilder().append(scale).append(';');
            for (FreightView.Row r : rows) s.append(r.tonnes()).append(',').append(r.abroad()).append(',').append(r.mode().label()).append(';');
            return s.toString();
        }

        @Override protected void layoutChildren() {
            double w = getWidth(), x = 0;
            track.resizeRelocate(0, 0, w, BAND);
            int n = rows.size();
            for (int i = 0; i < n; i++) {
                double wide = scale > 0 ? w * Math.max(0, rows.get(i).tonnes()) / scale : 0;
                double shown = wide > 0 ? Math.max(1, Math.min(w - x, wide - (i < n - 1 ? 1 : 0))) : 0;
                javafx.scene.shape.Rectangle block = blocks.get(i), stripe = stripes.get(i);
                Kept.give(block.visibleProperty(), shown > 0);
                Kept.give(stripe.visibleProperty(), shown > 0 && rows.get(i).abroad());
                for (javafx.scene.shape.Rectangle s : List.of(block, stripe)) {
                    s.setX(x);
                    s.setY(0);
                    s.setWidth(shown);
                    s.setHeight(BAND);
                }
                Label label = labels.get(i);
                label.applyCss();
                double lw = label.prefWidth(-1), lh = label.prefHeight(-1);
                Kept.give(label.visibleProperty(), shown > lw + 8);
                label.resizeRelocate(x + 4, Math.max(0, (BAND - lh) / 2), lw, lh);
                x += wide;
            }
        }
    }

    /* ---------------------------------- HAULAGE ---------------------------------- */

    /** Haulage: its fleet, its price, its shippers. */
    List<Node> haulagePanels(FreightView.View v) {
        FreightView.HaulagePage h = v.haulage();
        List<Sector.Line> lines = new ArrayList<>();
        lines.add(Sector.Line.head("The fleet"));
        lines.add(Sector.Line.of("Trucks", n0(h.trucks())));
        lines.add(Sector.Line.of("Needed by the plant standing", n0(h.needed())));
        lines.add(Sector.Line.of("Bought toward", n0(h.asked())));
        if (h.shortBy() > 0) lines.add(Sector.Line.of("Short by", n0(h.shortBy()), Sector.Line.Tone.WARN));
        lines.add(Sector.Line.of("Worn out this month", n0(h.worn())));
        lines.add(Sector.Line.of("Truck depots", String.valueOf(h.depots())));
        lines.add(Sector.Line.of("Depot places", n0(h.depotRoom())));
        lines.add(Sector.Line.of("Spare places", n0(h.spareRoom())));
        if (h.onStreet() > 0) lines.add(Sector.Line.of("Parked on the street", n0(h.onStreet()), Sector.Line.Tone.WARN));
        lines.add(Sector.Line.head("The month"));
        lines.add(Sector.Line.of("City-leg tonnes", RefineryView.tonnes(h.legTonnes())));
        lines.add(Sector.Line.of("Carried by the trucks", RefineryView.tonnes(h.carried())));
        lines.add(Sector.Line.of("Loads", n0(h.loads()) + " of " + n0(ham.citybuildersim.sectors.Haulage.TONNES_A_LOAD) + " t"));
        lines.add(Sector.Line.of("Share of the need the trucks can carry", BuildScreen.pct(h.share())));
        lines.add(Sector.Line.of("Share the fleet could not reach", BuildScreen.pct(h.tightness()),
                h.tightness() > 0 ? Sector.Line.Tone.WARN : Sector.Line.Tone.NONE));
        lines.add(Sector.Line.of("Diesel burned", m(h.diesel())));
        lines.add(Sector.Line.of("What the month had to bring in", m(h.allowed())));
        lines.add(Sector.Line.of("Billed to the shippers", m(h.bill())));
        String fleetWords = n0(h.trucks()) + " of " + n0(h.needed()) + " needed";
        String fleetNote = h.shortBy() > 0 ? n0(h.shortBy()) + " short" : "enough for the plant standing";
        // Kept (KP4): the three cards are a scope each.
        return List.of(
                Kept.scope("fleet", () -> fleetCard("TRUCKS AGAINST WHAT THE CITY SHIPS", FREIGHT_TRUCKS_INFO, "the city leg",
                        h.trucks(), h.needed(), h.asked(), modeColour(FreightView.Mode.TRUCK), fleetWords, fleetNote,
                        h.shortBy() > 0 ? Palette.WARN : Palette.GOOD, lines)),
                Kept.scope("quote", () -> quoteCard("ITS PRICE", FREIGHT_HAULAGE_QUOTE_INFO, "a tonne, on the city leg", h.quote(),
                        "running cost", "cost + return")),
                Kept.scope("shippers", () -> shippersCard(v, FreightView.Shipper::haulage, h.bill())));
    }

    /** Haulage's fleet card's (i). */
    static final String FREIGHT_TRUCKS_INFO = "The trucks Haulage owns against the trucks the plant standing asks for to "
            + "carry the city leg. Trucks past the depots' places park on the street. The bar stands the fleet against "
            + "what the plant needs, marked.";

    /** Haulage's price card's (i). */
    static final String FREIGHT_HAULAGE_QUOTE_INFO = "What a tonne's city leg costs the shipper. The rule: Haulage's running "
            + "cost plus a return on its trucks, depots and ground, more when the fleet is short of what is asked; the "
            + "quote moves part of the way to the target each month. The model keeps the target, not the floor (the "
            + "running cost alone), which reads as a dash.";

    /** A fleet card: its words, a bar against what is needed, and the fact grid under. */
    VBox fleetCard(String title, String info, String sub, double have, double need, double asked, String colour,
                   String words, String note, String noteColour, List<Sector.Line> lines) {
        double top = Math.max(have, Math.max(need, asked));
        List<Tick> ticks = need > 0 ? List.of(new Tick(need, Palette.TEXT_HEAD, 2, "needed " + n0(need), null)) : List.of();
        SegmentBar bar = segmentBar(List.of(Segment.of(have, colour)), top > 0 ? top * 1.1 : 1, ticks, 0, 10);
        HBox say = Kept.row(Palette.GAP_LOOSE, figure(words, Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                figure(note, Palette.SIZE_BODY, noteColour));
        say.setAlignment(Pos.BASELINE_LEFT);
        if (StatementView.narrow()) {
            return card(head(title, info, null), Kept.scope("said", () -> caption(sub, Palette.TEXT_MUTED)), say, bar, factGrid(lines, 1, SectorScreen::toneColour));
        }
        return card(head(title, info, hint(sub)), say, bar, factGrid(lines, 2, SectorScreen::toneColour));
    }

    /**
     * A division's price: its bar against the rule's floor and target where the
     * model keeps them, and the three figures under it - FLOOR, TARGET, QUOTE -
     * a dash for the one it does not keep, "estimated" until a month has struck
     * the quote.
     */
    VBox quoteCard(String title, String info, String sub, FreightView.Quote q, String floorIs, String targetIs) {
        double floor = q.floor().orElse(0), target = q.target().orElse(0);
        double top = Math.max(q.quote(), Math.max(floor, target));
        List<Tick> ticks = new ArrayList<>();
        if (q.floor().isPresent() && floor > 0) ticks.add(new Tick(floor, Palette.TEXT_2, 2, "floor", null));
        if (q.target().isPresent() && target > 0) ticks.add(new Tick(target, Palette.TEXT_HEAD, 2, "target", null));
        SegmentBar bar = segmentBar(List.of(Segment.of(q.quote(), Palette.ACCENT)), top > 0 ? top * 1.25 : 1, ticks, 0, 8);
        VBox[] three = { quoteTile("FLOOR", floorIs, q.floor().isPresent() ? say(q, floor) : "—"),
                quoteTile("TARGET", targetIs, q.target().isPresent() ? say(q, target) : "—"),
                quoteTile("QUOTE", q.known() ? "in force" : "estimated: no month has struck it", say(q, q.quote())) };
        // ...one under the other in the panel (UX10): "99% of the lorry rate" three times over is 700 px.
        if (StatementView.narrow()) return card(head(title, info, hint(sub)), bar, Kept.scope("under", () -> Kept.column(6, three)));
        return card(head(title, info, hint(sub)), bar, Kept.row(Palette.GAP_SECTION, three));
    }

    /** One of a quote's three figures: its name, the figure, what it is. */
    static VBox quoteTile(String name, String is, String figure) {
        // Kept (KP4): a scope a tile, by its name.
        return Kept.scope("tile:" + name, () -> {
            Label cap = Kept.label(name);
            cap.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            return Kept.column(2, cap, figure(figure, Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                    figure(is, Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        });
    }

    /** SHIPPERS BILLED: the shippers this division billed, largest first, with the total: the sectors, each a door to its operations, and the power plants' fuel (PFR1), which has no page. */
    VBox shippersCard(FreightView.View v, java.util.function.ToDoubleFunction<FreightView.Shipper> part, double total) {
        List<FreightView.Shipper> rows = new ArrayList<>();
        double sum = 0, top = 0;
        for (FreightView.Shipper s : v.shippers()) {
            double b = part.applyAsDouble(s);
            if (!(b > 0)) continue;
            rows.add(s);
            sum += b;
            top = Math.max(top, b);
        }
        rows.sort((a, b) -> Double.compare(part.applyAsDouble(b), part.applyAsDouble(a)));
        VBox list = Kept.column(3);
        final double widest = top, all = sum;
        // Kept (KP4): a scope a shipper, by its sector, so one that comes or goes shifts no other row's nodes.
        for (FreightView.Shipper s : rows) list.getChildren().add(Kept.scope("shipper:" + s.sector(), () -> shipperRow(s, part, widest)));
        if (rows.isEmpty()) {
            list.getChildren().add(Kept.scope("nothing", () -> caption("nothing billed to a shipper this month", Palette.TEXT_MUTED)));
        } else {
            list.getChildren().add(Kept.scope("sum", () -> {
                Label what = Kept.label("These " + rows.size());
                what.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
                HBox foot = Kept.row(Palette.GAP, what, spring(), figure(m(all), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
                foot.setAlignment(Pos.CENTER_LEFT);
                foot.setStyle("-fx-padding: 4 0 0 0;");
                return foot;
            }));
        }
        return card(head("SHIPPERS BILLED", FREIGHT_SHIPPERS_INFO, hint("this month · " + m(total) + " in all")), list);
    }

    /** One shipper's row: its name (a door to its operations where it is a sector), its bar and its bill. */
    private HBox shipperRow(FreightView.Shipper s, java.util.function.ToDoubleFunction<FreightView.Shipper> part, double widest) {
        Sector sector = ui.game.getSectors().byKey(s.sector());
        Label name = Kept.label(sector != null ? sector.label() + " ›" : s.sector());   // ...the door's mark only on a row with a page to open (the power plants have none, PFR1)
        name.setStyle(Palette.words(Palette.SIZE_LABEL + 1, sector != null ? Palette.ACCENT : Palette.TEXT_LABEL)
                + (sector != null ? " -fx-cursor: hand;" : ""));
        name.setMinWidth(0);
        if (sector != null) Kept.give(name.onMouseClickedProperty(), e -> openSectorBooks(sector, SECTOR_HOME));
        double bill = part.applyAsDouble(s);
        Label money = figure(m(bill), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD);
        money.setMinWidth(70);
        money.setAlignment(Pos.CENTER_RIGHT);
        HBox row = Kept.row(Palette.GAP, name, spring(), bar(bill / widest, Palette.BUSINESS, 120, 6), money);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 2 0 2 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;");
        return row;
    }

    /* ------------------------------------ RAIL ------------------------------------ */

    /** Rail: its wagon sets, its quote, its shippers. */
    List<Node> railPanels(FreightView.View v) {
        FreightView.RailPage r = v.rail();
        List<Sector.Line> lines = new ArrayList<>();
        lines.add(Sector.Line.head("The track"));
        lines.add(Sector.Line.of("Track laid", tShort(r.track()) + " a month"));
        lines.add(Sector.Line.of("Stations sort", tShort(r.stations()) + " a month"));
        lines.add(Sector.Line.of("Sidings standing", tShort(r.sidings()) + " a month"));
        lines.add(Sector.Line.of("Could carry", tShort(r.capacity())));
        lines.add(Sector.Line.of("Posts filled", BuildScreen.pct(r.staffed()),
                r.staffed() < .9 ? Sector.Line.Tone.WARN : Sector.Line.Tone.NONE));
        lines.add(Sector.Line.of("A lorry charges", unitPrice(r.lorryRate()) + " a tonne"));
        lines.add(Sector.Line.head("The month"));
        lines.add(Sector.Line.of("The city traded", RefineryView.tonnes(r.traded())));
        lines.add(Sector.Line.of("Offered to the railway", RefineryView.tonnes(r.offered())));
        lines.add(Sector.Line.of("Went by sea", RefineryView.tonnes(r.bySea())));
        lines.add(Sector.Line.of("Carried", RefineryView.tonnes(r.carried())));
        lines.add(Sector.Line.of("Offer it could not carry", BuildScreen.pct(r.tightness()),
                r.tightness() > 0 ? Sector.Line.Tone.WARN : Sector.Line.Tone.NONE));
        lines.add(Sector.Line.of("City tonnes offered the sidings", RefineryView.tonnes(r.homeOffered())));
        lines.add(Sector.Line.of("Sidings carried door to door", RefineryView.tonnes(r.homeRailed())
                + " · " + BuildScreen.pct(r.homeShare())));
        lines.add(Sector.Line.of("Port yard carried", r.portYard() ? RefineryView.tonnes(r.quayRailed())
                + " · " + BuildScreen.pct(r.quayShare()) : "no yard standing"));
        lines.add(Sector.Line.of("Diesel burned", m(r.fuel())));
        if (r.moneyKnown()) {
            lines.add(Sector.Line.of("Running cost", m(r.runningCost())));
            lines.add(Sector.Line.of("What the month had to bring in", m(r.allowedRevenue())));
        }
        lines.add(Sector.Line.of("Billed to the shippers", m(r.billed())));
        lines.add(Sector.Line.of("...of it on home and quay tonnes", m(r.homeBill())));
        String words = n0(r.sets()) + " of " + n0(r.setsNeeded());
        boolean short_ = r.sets() < r.setsNeeded();
        return List.of(
                Kept.scope("fleet", () -> fleetCard("WAGON SETS AGAINST WHAT THE TRACK NEEDS", FREIGHT_RAIL_INFO, "today's railway, with its sidings",
                        r.sets(), r.setsNeeded(), r.setsNeeded(), modeColour(FreightView.Mode.RAIL), words,
                        short_ ? "short of what the track needs" : "enough for the track",
                        short_ ? Palette.WARN : Palette.GOOD, lines)),
                Kept.scope("quote", () -> quoteCard("ITS PRICE", FREIGHT_RAIL_QUOTE_INFO, "a share of the lorry rate", r.quote(),
                        "the least it charges", "not kept")),
                Kept.scope("shippers", () -> shippersCard(v, FreightView.Shipper::rail, r.billed())));
    }

    /** The railway's fleet card's (i). */
    static final String FREIGHT_RAIL_INFO = "The wagon sets the railway owns against the sets its track standing needs. "
            + "The track, the stations and the sidings set what it could carry; the posts filled set how much of that "
            + "it does. Of the tonnes the city traded, the berths that go first take theirs, the railway is offered the "
            + "rest, and what it cannot carry goes by lorry. The sidings carry the city's own bulk door to door, and "
            + "the port yard the quay's.";

    /** The railway's price card's (i). */
    static final String FREIGHT_RAIL_QUOTE_INFO = "What the railway charges a tonne, as a share of what a lorry charges the "
            + "same tonne. The rule sets it from what the month has to bring in (the running cost and the return on the "
            + "track) over what it carries, never under its floor.";

    /* ----------------------------------- PORTS ----------------------------------- */

    /** Ports: the berths by kind, and the shippers billed for handling. */
    List<Node> portsPanels(FreightView.View v) {
        FreightView.PortsPage p = v.ports();
        List<Sector.Line> lines = new ArrayList<>();
        lines.add(Sector.Line.head("The quay"));
        lines.add(Sector.Line.of("Berths standing", String.valueOf(p.berths())));
        lines.add(Sector.Line.of("Could handle", tShort(p.capacity()) + " a month"));
        lines.add(Sector.Line.of("Handled", RefineryView.tonnes(p.tonnes())));
        lines.add(Sector.Line.of("Ship calls", n0(p.calls())));
        lines.add(Sector.Line.head("The money"));
        lines.add(Sector.Line.of("Handling billed to the shippers", m(p.handlingBilled())));
        lines.add(Sector.Line.of("Dues paid to the city", m(p.duesPaid())));
        lines.add(Sector.Line.of("The dues dial", String.format("%.2f× the default", p.dial())));
        // Kept (KP4): the two cards are a scope each, and a berth kind's row one more, by its kind.
        VBox berths = Kept.scope("berths", () -> {
            VBox rows = Kept.column(Palette.GAP_LOOSE);
            for (FreightView.Berth b : p.kinds()) rows.getChildren().add(Kept.scope(berthScope(b), () -> berthRow(b)));
            return card(head("BERTHS BY KIND", FREIGHT_PORTS_INFO, hint("the city's quays, worked by Freight")), rows,
                    factGrid(lines, 2, SectorScreen::toneColour));
        });
        return List.of(berths, Kept.scope("shippers", () -> shippersCard(v, FreightView.Shipper::handling, p.handlingBilled())));
    }

    /** The berths card's (i). */
    static final String FREIGHT_PORTS_INFO = "The terminals standing by kind, the tonnes each kind handled this month "
            + "against what its berths can handle (a bar, amber over nine tenths), the handling a tonne costs the "
            + "shipper and the due a tonne pays the city, which the Policy dial scales. Dues are the floor of the "
            + "handling; the target is what the rule would charge.";

    /**
     * The scope a berth kind's row is made in (KP2b): its kind, and another for a kind with no berth standing - its quote's second line says
     * nothing, and a wrapped label that had words and is emptied keeps the wrapping width of the words it had (billRow's mend, KP4), so a row
     * that goes to none is made new, and one that stands again is made new from it.
     */
    static Object berthScope(FreightView.Berth b) {
        return b.berths() > 0 ? b.kind() : b.kind() + ":none";
    }

    /** One kind of berth: its name, the berths, the fill bar with its tonnes, and the handling quote. */
    HBox berthRow(FreightView.Berth b) {
        Label name = Kept.label(b.kind().label());
        name.setStyle(Palette.words(Palette.SIZE_LABEL + 1, b.berths() > 0 ? Palette.TEXT_HEAD : Palette.TEXT_MUTED));
        name.setMinWidth(120);
        name.setPrefWidth(120);
        Label count = figure(String.valueOf(b.berths()), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD);
        count.setMinWidth(28);
        count.setAlignment(Pos.CENTER_RIGHT);
        VBox fill = Kept.column(2);
        // Kept (KP4): what a berth shows only while it stands is a scope of its own.
        if (b.berths() > 0) {
            fill.getChildren().addAll(
                    Kept.scope("use", () -> segmentBar(List.of(Segment.of(Math.min(1, b.use()), b.use() >= .9 ? Palette.WARN : modeColour(FreightView.Mode.SEA))),
                            1, List.of(), 0, 8)),
                    caption(tShort(b.tonnes()) + " of " + tShort(b.capacity()) + " · " + BuildScreen.pct(b.use()), Palette.TEXT_MUTED));
        } else {
            fill.getChildren().add(caption("no berth standing", Palette.TEXT_MUTED));
        }
        HBox.setHgrow(fill, Priority.ALWAYS);
        FreightView.Quote q = b.quote();
        VBox quote = Kept.column(2, figure(b.berths() > 0 && q.known() ? unitPrice(q.quote()) + " a tonne" : "—",
                Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD),
                caption(b.berths() > 0 ? "due " + unitPrice(b.dueRate()) + (q.target().isPresent() ? " · target " + unitPrice(q.target().getAsDouble()) : "")
                        : "", Palette.TEXT_MUTED));
        quote.setMinWidth(170);
        quote.setPrefWidth(170);
        quote.setAlignment(Pos.CENTER_RIGHT);
        HBox row = Kept.row(Palette.GAP, name, count, fill, quote);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* ---------------------------- THE SHELF (0.7.45) ----------------------------
       The UI spec's 2.5: what a basket costs - the shelf against its floor, its
       cap and the price that would clear the sale, which is a price only above
       the floor (D9) - and the baskets: needed, asked for at the price, what
       the shops could hand over and what they sold, and what limited the sale,
       named from the sale (D15) with a door to its fix. Every figure is
       Retail's own read; the words are pure, for the probe. */

    /** THE SHELF's words and figures, worked out without drawing them. */
    record ShelfWords(boolean counted, double shelf, double floor, double cap, double clearing, boolean clearingDrawn,
                      String clearsTag, String shelfLine, String floorLine, String clearingLine, String clearingTone,
                      double needed, double asked, long pricedOut, double handOver, double supply, double sold,
                      String limit, String limitDoor, String creditLine) { }

    /** A share of the way in words: "a sixth", "a quarter", "half". */
    static String wayWords(double speed) {
        if (Math.abs(speed - 1.0 / 6) < 1e-9) return "a sixth";
        if (Math.abs(speed - .25) < 1e-9) return "a quarter";
        if (Math.abs(speed - 1.0 / 3) < 1e-9) return "a third";
        if (Math.abs(speed - .5) < 1e-9) return "half";
        return String.format("%.0f%%", speed * 100);
    }

    ShelfWords shelfWords(Retail r) {
        boolean counted = r.isSaleCounted();
        double shelf = r.getStoreSellPrice(), floor = r.getFloorPrice(), cap = r.getCapPrice(), clearing = r.getClearingPrice();
        boolean slack = r.isSlack(), past = r.clearsPastTheCap();
        boolean empty = !(r.getDemandAtPrice() > 0) && !(r.getSupplyBaskets() > 0);
        boolean drawn = counted && !empty && !slack && clearing <= 2 * cap;
        String tag = counted && !empty && !slack && clearing > 2 * cap ? "clears at " + unitPrice(clearing) + " ›" : null;
        String shelfLine = "the shelf " + unitPrice(shelf) + " · " + Formats.times(r.shelfOverFloor()) + " its floor"
                + " · moves " + wayWords(Retail.CLEAR_SPEED) + " of the way a month";
        double opening = r.getOpeningSellPrice();
        // The level this month's constants are struck at (B2, 0.7.47): Retail's
        // expected level is the one the next month strikes at, a month ahead.
        double struck = ui.game.getExpectations().getStruckLevel();
        String floorLine = Math.abs(floor - opening) <= 1e-12 * Math.max(ui.game.getDenomination().money(1e-12), opening)
                ? String.format("the floor is the opening price struck at %s this month", Formats.factor(struck))
                : String.format("the floor is its stock's cost × %.1f - over the opening price, %s struck at %s",
                        Retail.RETAIL_MARKUP, unitPrice(opening), Formats.factor(struck));
        String clearingLine, clearingTone = Palette.TEXT_LABEL;
        if (!counted) {
            clearingLine = "the price that clears it: not counted yet - a month has to run after a load";
        } else if (empty) {
            // A city with nobody asking and nothing to hand over: the bisection's top is no price either.
            clearingLine = "nothing to clear: nobody asked for a basket and the shops had none to hand over";
        } else if (slack) {
            clearingLine = "clears on its floor: the shops could hand over more than is asked for";
        } else if (past) {
            clearingLine = "a price cannot fix this: even at the cap "
                    + people(ui.game.getHouseholdBalance().groceriesWanted(cap)) + " are asked for against "
                    + people(r.getSupplyBaskets());
            clearingTone = handedTone(r);
        } else {
            clearingLine = "clears at " + unitPrice(clearing) + ": the shelf moves toward it, at most to the cap";
        }
        SectorFlow.Plant plant = SectorFlow.plant(r);
        String limit, door = null;
        if (!counted) {
            limit = "not counted yet: a month has to run after a load";
        } else if (r.getProductsSold() >= Math.floor(r.getDemandAtPrice())) {
            limit = "every basket asked for at the price was handed over";
        } else if (r.isShelfBound()) {
            limit = "the shelf ran out: it bought what its cash and credit reached";
            door = "Cash & debt";
        } else if (!plant.none() && plant.rate() < .995) {
            int low = plant.lowest();
            limit = "the shops run at " + BuildScreen.pct(plant.rate()) + " of the " + people(r.getStoreCoverage())
                    + " they can serve: " + SectorFlow.THROTTLES[low] + " " + BuildScreen.pct(plant.ratios()[low]);
            door = throttleCategory(plant);
        } else {
            limit = "the shops can serve no more";
            door = BuildCard.categoryOf(ui.game, r);
        }
        SupplierCredit credit = r.supplierCredit();
        String creditLine = credit.boughtTotal() > 0 || credit.owedTotal() > 0
                ? "bought " + m(credit.boughtTotal()) + " of its stock on its suppliers' credit, to be paid from this month's"
                  + " takings · may owe up to " + m(credit.getLimit()) + " (a month of the stock it expects to sell, at cost)"
                : null;
        return new ShelfWords(counted, shelf, floor, cap, clearing, drawn, tag, shelfLine, floorLine, clearingLine,
                clearingTone, r.getBasketsNeeded(), r.getDemandAtPrice(), r.getUnaffordableDemand(), r.getHandOver(),
                r.getSupplyBaskets(), r.getProductsSold(), limit, door, creditLine);
    }

    /** The Build category that relieves the thinnest of a plant's power, road and health (D13's rule, one plant), or null. */
    static String throttleCategory(SectorFlow.Plant plant) {
        String go = null;
        double least = Double.POSITIVE_INFINITY;
        String[][] doors = { { "1", "Utilities" }, { "3", BuildAdvice.ROADS }, { "4", "Healthcare" } };
        for (String[] d : doors) {
            double r = plant.ratios()[Integer.parseInt(d[0])];
            if (Double.isFinite(r) && r < least && r < .995) { least = r; go = d[1]; }
        }
        return go;
    }

    /** THE SHELF's (i). */
    static final String SHELF_INFO = "A basket is one person's groceries for a month. The shelf moves a sixth of the way "
            + "a month toward the price that would clear the sale - where what the households ask for meets what the "
            + "shops can hand over - never under its floor and never past its cap, half again over the floor. Under "
            + "the floor the price that clears is no price at all: the shops have more than is asked for. Past the cap "
            + "no price the shelf will charge clears it, and only more baskets will.";

    /** THE SHELF: what a basket costs, beside the baskets and what limited them. */
    VBox shelfCard(Retail r) {
        ShelfWords w = shelfWords(r);
        double scale = Math.max(w.shelf(), w.cap()) * 1.1;
        if (w.clearingDrawn()) scale = Math.max(scale, w.clearing() * 1.1);
        List<Rule> rules = new ArrayList<>();
        rules.add(new Rule(w.floor(), Palette.TEXT_MUTED, true, "floor " + unitPrice(w.floor()), "The floor: " + w.floorLine(), null));
        rules.add(new Rule(w.cap(), Palette.TEXT_MUTED, true, "cap " + unitPrice(w.cap()), "The most the shelf goes to", null));
        if (w.clearingDrawn()) {
            rules.add(new Rule(w.clearing(), Palette.TEXT_LABEL, true, "clears " + unitPrice(w.clearing()),
                    "The price that would clear the last sale", null));
        }
        ScaleRow cost = ScaleRow.of("a basket", unitPrice(w.shelf()), List.of(Run.of(0, w.shelf(), Palette.BUSINESS)
                .tip("The shelf price " + unitPrice(w.shelf()))));
        if (w.clearsTag() != null) cost = cost.tag(w.clearsTag(), Palette.TEXT_LABEL);
        final double costScale = scale;
        final ScaleRow costRow = cost;
        // Kept (KP4): the two halves are a scope each, and what the right one shows only sometimes a scope of its own.
        VBox left = Kept.scope("left", () -> Kept.column(Palette.GAP, head("WHAT A BASKET COSTS", SHELF_INFO, null),
                scaleRows(List.of(costRow), costScale, rules, 80, 90, 12),
                caption(w.shelfLine(), Palette.TEXT_LABEL), caption(w.floorLine(), Palette.TEXT_MUTED),
                caption(w.clearingLine(), w.clearingTone())));

        double most = Math.max(Math.max(w.needed(), w.asked()), Math.max(w.supply(), w.sold()));
        List<ScaleRow> rows = List.of(
                ScaleRow.of("needed, one a head", people(w.needed()), List.of(Run.of(0, w.needed(), Palette.PEOPLE_LIGHT))),
                ScaleRow.of("asked for at the price", people(w.asked()), List.of(Run.of(0, w.asked(), Palette.PEOPLE)))
                        .tag(w.pricedOut() > 0 ? "priced out " + people(w.pricedOut()) : null, Palette.TEXT_MUTED),
                ScaleRow.of("the shops could hand over", people(w.supply()), List.of(Run.of(0, w.supply(), Palette.BUSINESS_LIGHT))),
                ScaleRow.of("sold", people(w.sold()), List.of(Run.of(0, w.sold(), Palette.BUSINESS))));
        VBox right = Kept.scope("right", () -> {
            VBox box = Kept.column(Palette.GAP, head("THE BASKETS", "The month's sale, in baskets: what the households "
                            + "needed, a basket a head; what they asked for at the shelf price; what the shops could hand over "
                            + "- their reach at the operating rate, or the shelf if it ran out first; and what they sold.", null),
                    scaleRows(rows, Math.max(1, most), List.of(), StatementView.narrow() ? 170 : 150, 80, 10),
                    caption(w.limit(), Palette.TEXT_LABEL));
            if (w.limitDoor() != null) {
                String where = w.limitDoor();
                box.getChildren().add(Kept.scope("door:" + where, () -> "Cash & debt".equals(where)
                        ? doorPill("Its cash & debt", Icons.COIN, Palette.BUSINESS, () -> open("Cash & debt"))
                        : doorPill("Build · " + where, Icons.BUILD, Palette.BUILDING, () -> ui.buildScreen.openCategory(where))));
            }
            if (w.creditLine() != null) box.getChildren().add(Kept.scope("credit", () -> caption(w.creditLine(), Palette.TEXT_LABEL)));
            return box;
        });
        left.setMinWidth(0);
        right.setMinWidth(0);
        boolean narrow = StatementView.narrow();
        left.setPrefWidth(narrow ? Region.USE_COMPUTED_SIZE : 560);
        right.setPrefWidth(narrow ? Region.USE_COMPUTED_SIZE : 560);
        HBox.setHgrow(left, narrow ? null : Priority.ALWAYS);
        HBox.setHgrow(right, narrow ? null : Priority.ALWAYS);
        // ...one under the other in the panel (UX10).
        if (narrow) return card(head("THE SHELF", null, null), Kept.scope("under", () -> Kept.column(Palette.GAP_LOOSE, left, right)));
        HBox both = Kept.row(24, left, right);
        return card(head("THE SHELF", null, null), both);
    }

    /* ------------------------- WHAT IT CHARGES (0.7.45) -------------------------
       The UI spec's 2.6: a kitchen's or a counter's margin, sticky since
       0.7.43 - what it charges against what it aims at, between its floor and
       its ceiling. No verdict colours. */

    /** WHAT IT CHARGES' words and figures, worked out without drawing them. */
    record ChargesWords(double floor, double ceiling, double charged, double target, String line, String served, String info) { }

    /**
     * "Served nothing" when a month counted a reach or a want and served none
     * of it; a reload counts none of the three until its month runs (they are
     * the month's flows, not saved), and that is not a month that served nothing.
     */
    static String served(double served, double reach, double wanted) {
        return served <= 0 && (reach > 0 || wanted > 0) ? "served nothing this month: the index holds its last price" : null;
    }

    static ChargesWords chargesWords(Restaurants k) {
        return new ChargesWords(Restaurants.MARGIN_FLOOR, Restaurants.MARGIN_CEILING, k.getMargin(), k.getTargetMargin(),
                String.format("charges %s the food in a plate · aiming at %s · moves %s of the way a month",
                        Formats.times(k.getMargin()), Formats.times(k.getTargetMargin()), wayWords(Restaurants.MARGIN_SPEED)),
                served(k.getServed(), k.getSeats(), k.getWanted()),
                "What a meal costs over the food in it. The kitchens aim higher the fuller their seats, between "
                + String.format("%.0f× and %.0f×", Restaurants.MARGIN_FLOOR, Restaurants.MARGIN_CEILING)
                + ", and the menu moves a sixth of the way there a month: a price that sticks, as a menu's does.");
    }

    static ChargesWords chargesWords(LuxuryRetail l) {
        return new ChargesWords(LuxuryRetail.MARGIN_FLOOR, LuxuryRetail.MARGIN_CEILING, l.getMargin(), l.getTargetMargin(),
                String.format("charges %s what a piece lands at · aiming at %s · moves %s of the way a month",
                        Formats.times(l.getMargin()), Formats.times(l.getTargetMargin()), wayWords(LuxuryRetail.MARGIN_SPEED)),
                served(l.getServed(), l.getCoverage(), l.getWanted()),
                "What a piece costs over what it lands at. The counters aim higher the more is wanted against what they "
                + String.format("can serve, between %.2f× and %.1f×", LuxuryRetail.MARGIN_FLOOR, LuxuryRetail.MARGIN_CEILING)
                + ", and the price moves a sixth of the way there a month.");
    }

    /** WHAT IT CHARGES: the margin as a run from its floor to its ceiling, the target a dashed rule. */
    VBox marginCard(ChargesWords w) {
        double span = Math.max(1e-9, w.ceiling() - w.floor());
        List<Rule> rules = List.of(
                new Rule(0, Palette.TEXT_MUTED, false, Formats.times(w.floor()), "The least it charges", null),
                new Rule(Math.max(0, Math.min(span, w.target() - w.floor())), Palette.TEXT_LABEL, true,
                        "aims at " + Formats.times(w.target()), "What it aims at", null),
                new Rule(span, Palette.TEXT_MUTED, false, String.format("%.0f×", w.ceiling()), "The most it charges", null));
        ScaleRow row = ScaleRow.of("charged", Formats.times(w.charged()),
                List.of(Run.of(0, Math.max(0, Math.min(span, w.charged() - w.floor())), Palette.BUSINESS)));
        VBox c = card(head("WHAT IT CHARGES", w.info(), null), scaleRows(List.of(row), span, rules, 80, 70, 12),
                caption(w.line(), Palette.TEXT_LABEL));
        // Kept (KP4): drawn only when a month served nothing, so a scope of its own.
        if (w.served() != null) c.getChildren().add(Kept.scope("served", () -> caption(w.served(), Palette.TEXT_MUTED)));
        return c;
    }

    /** The old page, whole: Sector.operations() drawn as statement lines. */
    VBox everyLine(Sector sector) {
        // ...as figures that fit in the panel (UX10): a statement's line is one line, and these are a sentence long.
        if (StatementView.narrow()) return Kept.scope("panel", () -> Kept.column(0, factGrid(sector.operations(ui.game), 1, SectorScreen::toneColour)));
        VBox column = Kept.column(0);
        column.setMaxWidth(STATEMENT);
        for (Sector.Line line : sector.operations(ui.game)) {
            switch (line.kind()) {
                case HEAD -> column.getChildren().add(statementHead(line.label()));
                case NOTE -> column.getChildren().add(line.value().isEmpty()
                        ? statementNote(line.label())
                        : noteInLayers(line.label(), line.value()));
                default -> column.getChildren().add(statementLine(line.label(), line.value(),
                        toneColour(line.tone())));
            }
        }
        return column;
    }

    /** The least a Sankey stands on the books' Picture, px; taller where its rows' labels need it. */
    static final double FLOW_TALL = 200;

    /**
     * The flow: the rows as the card has always printed them - what goes in, the plant with its ring and its six throttles, what comes
     * out - so no figure is lost. Since UX25 it draws no Sankey of its own: the picture over it (sectorCard, industryCard, refineryCard)
     * carries every figure the money Sankey drew, in the sector's own page.
     */
    VBox flowCard(Sector sector, SectorFlow.Flow flow, boolean animate) {
        // Kept (KP4): the three columns are a scope each, so one that grows a row shifts nothing in the others.
        VBox ins = Kept.scope("in", () -> inputsColumn(sector, flow));
        VBox plant = Kept.scope("plant", () -> plantCard(sector, flow, animate));
        VBox outs = Kept.scope("out", () -> outputsColumn(flow));
        boolean narrow = StatementView.narrow();
        ins.setPrefWidth(narrow ? Region.USE_COMPUTED_SIZE : 380);
        ins.setMinWidth(narrow ? 0 : 240);
        HBox.setHgrow(ins, narrow ? null : Priority.ALWAYS);
        outs.setPrefWidth(narrow ? Region.USE_COMPUTED_SIZE : 470);
        outs.setMinWidth(narrow ? 0 : 320);
        HBox.setHgrow(outs, narrow ? null : Priority.ALWAYS);
        Node uncounted = flow.counted() ? null : Kept.scope("uncounted",
                () -> caption("units not counted yet: a month has to run after a load", Palette.TEXT_MUTED));
        // ...in the panel one under the other (UX10), what goes in over the plant over what comes out: beside each other they are 900 px wide.
        Node rows = narrow ? Kept.scope("down", () -> Kept.column(Palette.GAP_LOOSE, ins, plant, outs))
                : Kept.scope("across", () -> {
                    HBox row = Kept.row(Palette.GAP_LOOSE, ins, plant, outs);
                    row.setAlignment(Pos.TOP_LEFT);
                    return row;
                });
        VBox c = card(head(narrow ? "WHAT GOES IN, WHAT COMES OUT" : "WHAT GOES IN, WHAT THE PLANT MAKES OF IT, WHAT COMES OUT", FLOW_INFO,
                narrow ? null : uncounted));
        if (narrow && uncounted != null) c.getChildren().add(uncounted);
        c.getChildren().add(rows);
        return c;
    }

    /** The goods a column folds into one row past this many (the shops' and the kitchens' thirteen foods). */
    static final int FOLD_PAST = 6;

    /** WHAT GOES IN: each good bought - the city's part and the world's - and each service, by name. */
    VBox inputsColumn(Sector sector, SectorFlow.Flow flow) {
        VBox col = Kept.column(6, head("IN", null, figure(m(flow.inputsMoney()), Palette.SIZE_BODY + 2, Palette.TEXT_HEAD)));
        List<SectorFlow.In> goods = new ArrayList<>(), others = new ArrayList<>();
        for (SectorFlow.In i : flow.inputs()) {
            if (i.service() || i.good() == Good.VANS || i.good() == Good.TRUCKS) others.add(i); else goods.add(i);
        }
        goods.sort((a, b) -> Double.compare(b.money(), a.money()));
        if (goods.isEmpty() && others.isEmpty()) {
            col.getChildren().add(Kept.scope("buys nothing", () -> caption("buys nothing it makes anything from", Palette.TEXT_MUTED)));
            return col;
        }
        if (goods.size() > FOLD_PAST) {
            double home = 0, money = 0;
            for (SectorFlow.In i : goods) { home += i.moneyHome(); money += i.money(); }
            final double homeShare = home, total = money;
            String key = sector.key() + ":foods";
            boolean opened = detailsOpen.contains(key);
            boolean foods = sector == ui.game.getSectors().retail() || sector == ui.game.getSectors().restaurants();
            String name = goods.size() + (foods ? " foods" : " goods");
            // Kept (KP4): the fold's head is a scope of its own, and what it opens is another, made only while it is open - a
            // fold closed lets its nodes go, and one opened is made new; the toggle says which on both sides.
            col.getChildren().add(Kept.scope("fold", () -> {
                SegmentBar split = segmentBar(List.of(Segment.of(homeShare, Palette.BUSINESS), Segment.of(total - homeShare, Palette.RAMP_REST)),
                        0, List.of(), 220, 8);
                Label toggle = Kept.label((opened ? "▾ " : "▸ ") + name);
                toggle.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD) + " -fx-cursor: hand;");
                Kept.give(toggle.onMouseClickedProperty(), e -> {
                    if (!detailsOpen.remove(key)) detailsOpen.add(key);
                    ui.redraw();
                });
                return Kept.column(3, rowHead(toggle, null, m(total)), split,
                        caption((total > 0 ? BuildScreen.pct(homeShare / total) : "—") + " of the money to the city's suppliers",
                                Palette.TEXT_MUTED));
            }));
            if (opened) {
                col.getChildren().add(Kept.scope("opened", () -> {
                    VBox inside = Kept.column(6);
                    inside.setStyle("-fx-padding: 0 0 0 12;");
                    for (SectorFlow.In i : goods) inside.getChildren().add(Kept.scope("in:" + i.name(), () -> inputRow(i, flow.counted())));
                    return inside;
                }));
            }
        } else {
            // A scope a good, by its name, so one that comes or goes shifts no other row's nodes.
            for (SectorFlow.In i : goods) col.getChildren().add(Kept.scope("in:" + i.name(), () -> inputRow(i, flow.counted())));
        }
        for (SectorFlow.In i : others) col.getChildren().add(Kept.scope("in:" + i.name(), () -> inputRow(i, flow.counted())));
        return col;
    }

    /** A row's head: its name (and its (i)), and its money at the right. */
    static HBox rowHead(Node name, String info, String money) {
        return Kept.scope("rowHead", () -> {
            HBox h = Kept.row(Palette.GAP_TIGHT, name);
            if (info != null) h.getChildren().add(Kept.scope("info", () -> infoButton(info, false)));
            h.getChildren().addAll(spring(), figure(money, Palette.SIZE_BODY, Palette.TEXT_HEAD));
            h.setAlignment(Pos.CENTER_LEFT);
            return h;
        });
    }

    /** One good bought: its name, the city's part and the world's on a bar, the units and the share, the money; or a service, by name. */
    VBox inputRow(SectorFlow.In i, boolean counted) {
        Formats f = Formats.INSTANCE;
        Label name = Kept.label(i.name());
        name.setWrapText(true);
        name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
        if (i.service()) {
            return Kept.column(2, rowHead(name, null, m(i.money())), caption("a service: no units", Palette.TEXT_MUTED));
        }
        String info = null;
        if (Double.isFinite(i.priceHere())) {
            info = Double.isFinite(i.priceLanded())
                    ? String.format("Here %s a %s; landed %s. Both work; one keeps the margin here.",
                            f.amount(i.priceHere()), i.good().unit(), f.amount(i.priceLanded()))
                    : String.format("Here %s a %s; it cannot be landed.", f.amount(i.priceHere()), i.good().unit());
        }
        VBox row = Kept.column(3, rowHead(name, info, m(i.money())));
        if (!counted) {
            row.getChildren().add(caption(inputWords(i), Palette.TEXT_SPENT));
            return row;
        }
        if (i.units() > 0) {
            row.getChildren().add(Kept.scope("bar", () -> segmentBar(List.of(
                    new Segment(i.fromCity(), Palette.BUSINESS, false, null, null, "from the city  " + f.units(i.fromCity(), i.good()), null),
                    new Segment(i.imported(), Palette.RAMP_REST, false, null, null, "landed  " + f.units(i.imported(), i.good()), null)),
                    0, List.of(), 220, 8)));
        }
        row.getChildren().add(caption(inputWords(i), Palette.TEXT_MUTED));
        return row;
    }

    /** A good bought, in words: "82,647 t · 7% from the city · on hand 3,478 vans". */
    static String inputWords(SectorFlow.In i) {
        Formats f = Formats.INSTANCE;
        if (i.service()) return "a service: no units";
        if (!Double.isFinite(i.fromCity())) {
            return "units not counted yet" + (Double.isFinite(i.onHand()) ? " · on hand " + f.units(i.onHand(), i.good()) : "");
        }
        String words = i.units() > 0
                ? units(i.units(), i.good()) + " · " + BuildScreen.pct(i.cityShare()) + " from the city"
                : i.wanted() > 0 ? units(i.wanted(), i.good()) + " wanted, none bought"
                // Bought, and no units on its production row: the builders' material, bought as the
                // sites draw it and never counted there (B12, for Jerus).
                : i.money() != 0 ? "bought as it was drawn: no units on its row this month"
                : "none bought";
        if (Double.isFinite(i.onHand())) words += " · on hand " + units(i.onHand(), i.good());
        return words;
    }

    /** A count of a good in its unit, "under 1 van" for a fraction that would read "0 vans". */
    static String units(double n, Good g) {
        if (n > 0 && n < .5) return "under 1 " + g.unit();
        return Formats.INSTANCE.units(n, g);
    }

    /**
     * THE PLANT: how many stand and are on site; a ring of the rate it runs
     * at, sweeping up on a new month. The six throttles it multiplies, and its
     * posts filled, are WHAT HOLDS THE PLANT's since UX21. The landlords' ring
     * is their homes let; with nothing standing the ring is empty and says so.
     */
    VBox plantCard(Sector sector, SectorFlow.Flow flow, boolean animate) {
        SectorFlow.Plant p = flow.plant();
        Label count = Kept.label(p.none() ? "nothing standing"
                : String.format("%,d %s standing", p.standing(), Double.isFinite(p.let()) ? "buildings" : p.standing() == 1 ? "plant" : "plants"));
        count.setWrapText(true);
        count.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        VBox counts = Kept.column(1, count);
        // Kept (KP4): what is drawn only sometimes - the sites, the built tag, each branch of the ring - is a scope of its own.
        if (p.onSite() > 0) {
            counts.getChildren().add(Kept.scope("on site", () -> caption(String.format("%,d on site", p.onSite()), Palette.BUILDING)));
        }
        String tag = builtTag(ui.game.getLastInvestment(sector.key()));
        HBox head = Kept.row(8, iconSquare(Icons.ofSector(sector), Palette.BUSINESS, 26, 14), counts);
        if (tag != null) head.getChildren().addAll(spring(), Kept.scope("built", () -> tag(tag, Palette.BUILDING)));
        head.setAlignment(Pos.CENTER_LEFT);

        VBox card = Kept.column(10, head);
        if (p.none()) {
            card.getChildren().addAll(Kept.scope("none", () -> {
                List<Node> out = new ArrayList<>();
                out.add(centred(ring(0, Palette.TEXT_SPENT, 96, 10, "—", 20)));
                out.add(centred(caption("no plant standing", Palette.TEXT_MUTED)));
                return out;
            }));
        } else if (Double.isFinite(p.let())) {
            card.getChildren().addAll(Kept.scope("let", () -> {
                List<Node> out = new ArrayList<>();
                Region r = ring(p.let(), Palette.BUSINESS, 96, 10, BuildScreen.pct(p.let()), 20);
                out.add(centred(animate ? sweep(r) : r));
                out.add(centred(caption("of the homes it owns are let", Palette.TEXT_LABEL)));
                if (sector instanceof ham.citybuildersim.sectors.RealEstate homes) {
                    out.add(centred(caption(String.format("%,.0f of %,d homes let", homes.getOccupiedHomes(), homes.getHomes()),
                            Palette.TEXT_MUTED)));
                }
                return out;
            }));
        } else {
            card.getChildren().addAll(Kept.scope("rate", () -> {
                List<Node> out = new ArrayList<>();
                Region r = ring(p.rate(), Palette.BUSINESS, 96, 10, BuildScreen.pct(p.rate()), 20);
                Node turned = animate ? sweep(r) : r;
                // The six throttles and the posts are WHAT HOLDS THE PLANT's now (UX21): the ring stays.
                out.add(centred(turned));
                out.add(centred(caption("of what its plants could make", Palette.TEXT_LABEL)));
                return out;
            }));
        }
        boolean narrow = StatementView.narrow();
        card.setMinWidth(narrow ? 0 : 260);
        card.setPrefWidth(narrow ? PanelPieces.CARD_WIDE : 300);
        card.setMaxWidth(narrow ? PanelPieces.CARD_WIDE : 300);
        card.setStyle("-fx-padding: 12; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 8;"
                + " -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return card;
    }

    /** A node centred in a row of its own. */
    static HBox centred(Node n) {
        // Kept (KP4): a scope of its own, so a row made only to centre a node is handed to another such row.
        return Kept.scope("centred", () -> {
            HBox h = Kept.row(0, n);
            h.setAlignment(Pos.CENTER);
            return h;
        });
    }

    /** WHAT COMES OUT: each good made against what it could make - sold here, shipped, into stock, idled - its price and cost; and work billed. */
    VBox outputsColumn(SectorFlow.Flow flow) {
        Formats f = Formats.INSTANCE;
        VBox col = Kept.column(8, head("OUT", null, figure(m(flow.revenueMoney()), Palette.SIZE_BODY + 2, Palette.TEXT_HEAD)));
        if (Double.isFinite(flow.points())) {
            col.getChildren().add(Kept.scope("points", () -> caption(String.format("%s building points a month · busy %s",
                    f.count(flow.points()), BuildScreen.pct(flow.busy())), Palette.TEXT_LABEL)));
        }
        String rail = railWords(flow.note(), flow.counted());
        if (rail != null) col.getChildren().add(Kept.scope("rail", () -> caption(rail, Palette.TEXT_LABEL)));
        if (flow.outputs().isEmpty()) {
            col.getChildren().add(Kept.scope("nothing", () -> caption("made and sold nothing this month", Palette.TEXT_MUTED)));
            return col;
        }
        // Kept (KP4): a scope a good made, by its name, so one that comes or goes shifts no other row's nodes.
        for (SectorFlow.Out o : flow.outputs()) col.getChildren().add(Kept.scope("out:" + o.name(), () -> outputRow(o, flow)));
        return col;
    }

    /** One good made: its name, price and money, its bar of where it went, and its words. */
    private VBox outputRow(SectorFlow.Out o, SectorFlow.Flow flow) {
        Formats f = Formats.INSTANCE;
        Label name = Kept.label(o.name());
        name.setWrapText(true);
        name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
        HBox top = rowHead(name, null, m(o.money()));
        if (Double.isFinite(o.price())) {
            Label price = Kept.scope("price", () -> {
                Label chip = chip(f.amount(o.price()) + (Double.isFinite(o.cost()) ? " · costs " + f.amount(o.cost()) : ""),
                        o.underwater() ? Palette.BAD : Palette.TEXT_LABEL);
                Kept.tip(chip, o.underwater() ? "It costs more to make one than the city pays for it."
                        : "The city's price of one today, and what one costs to make.", 1000);
                return chip;
            });
            top.getChildren().add(2, price);
        }
        VBox row = Kept.column(3, top);
        if (o.work()) {
            row.getChildren().add(caption(outputWords(o, flow.note()), Palette.TEXT_MUTED));
            return row;
        }
        if (!Double.isFinite(o.made())) {
            row.getChildren().add(caption(outputWords(o, flow.note()), Palette.TEXT_SPENT));
            return row;
        }
        boolean seller = !o.good().traded();
        double scale = Math.max(Double.isFinite(o.capacity()) ? o.capacity() : 0,
                Math.max(o.made() + o.idled(), o.soldHome() + o.exported() + o.intoStock()));
        if (scale > 0) {
            List<Segment> parts = new ArrayList<>();
            parts.add(new Segment(o.soldHome(), Palette.BUSINESS, false, null, null, "sold here  " + f.units(o.soldHome(), o.good()), null));
            parts.add(new Segment(o.exported(), Palette.BUSINESS_LIGHT, false, null, null, "shipped  " + f.units(o.exported(), o.good()), null));
            if (!seller) {
                parts.add(new Segment(o.intoStock(), Palette.BUSINESS_DARK, false, null, null, "into stock  " + f.units(o.intoStock(), o.good()), null));
                parts.add(new Segment(o.idled(), Palette.RAMP_REST, true, null, null, "idled  " + f.units(o.idled(), o.good()), null));
            }
            row.getChildren().add(Kept.scope("bar", () -> segmentBar(parts, scale, List.of(), 300, 10)));
        }
        row.getChildren().add(caption(outputWords(o, flow.note()), Palette.TEXT_MUTED));
        return row;
    }

    /** A good made, in words: "made 78,615 t of 203,400 · 32,018 here · 46,598 shipped"; a seller-priced one against the Build note's capacity. */
    static String outputWords(SectorFlow.Out o, BuildCard.Note note) {
        Formats f = Formats.INSTANCE;
        if (o.work()) return SectorFlow.POWER_SOLD.equals(o.name()) ? SectorFlow.POWER_SOLD_WORDS : "billed: work, not a good";
        boolean seller = !o.good().traded();
        if (!Double.isFinite(o.made())) {
            if (o.good() == Good.HOUSING) return "rent on the homes let, a month";
            return "units not counted yet" + (Double.isFinite(o.capacity()) && o.capacity() > 0
                    ? (seller ? " ·" + coverWords(note) + " " + f.count(o.capacity()) : " · could make " + f.units(o.capacity(), o.good())) : "");
        }
        StringBuilder w = new StringBuilder();
        if (o.good() == Good.HOUSING) {
            // Housing is billed per head of capacity, not per home: its units are not doors.
            w.append("rent on the homes let, a month");
        } else if (seller) {
            w.append(o.good() == Good.GROCERIES ? f.count(o.soldHome()) + " baskets" : f.units(o.soldHome(), o.good())).append(" sold");
            if (Double.isFinite(o.capacity()) && o.capacity() > 0) w.append(" ·").append(coverWords(note)).append(' ').append(f.count(o.capacity()));
        } else {
            w.append("made ").append(f.units(o.made(), o.good()));
            if (o.capacity() > 0) w.append(" of ").append(f.count(o.capacity()));
            w.append(" · ").append(f.count(o.soldHome())).append(" here");
            if (o.exported() > 0) w.append(" · ").append(f.count(o.exported())).append(" shipped");
            if (o.fromStock() > 0) w.append(" · ").append(f.count(o.fromStock())).append(" out of stock");
            if (o.idled() > 0) w.append(" · ").append(f.count(o.idled())).append(" idled");
        }
        if (o.withheld() > 0) w.append(" · held back ").append(f.count(o.withheld()));
        if (o.spoiled() > 0) w.append(" · spoiled ").append(f.count(o.spoiled()));
        if (Double.isFinite(o.stock())) w.append(" · in the warehouse ").append(f.count(o.stock()));
        return w.toString();
    }

    /** What a seller-priced good's capacity is, in the Build note's words. */
    static String coverWords(BuildCard.Note note) {
        if (note == null) return "";
        switch (note.kind()) {
            case SHOPS:  return " the shops can serve";
            case LUXURY: return " the counters can serve";
            case MEALS:  return " the kitchens can seat";
            default:     return "";
        }
    }

    /** The railway's work against its track, off Build's note (RAIL {the city's trade in tonnes, the network's capacity}); null for anyone else. Before a month has run since a load the tonnes are "not counted yet" (SectorFlow's counted, the page's rule for a month not run; the month's trade itself crosses a save since 0.7.46, A1). */
    static String railWords(BuildCard.Note note, boolean counted) {
        if (note == null || note.kind() != BuildCard.NoteKind.RAIL) return null;
        Formats f = Formats.INSTANCE;
        return (counted ? f.count(note.a()) + " t a month cross the boundary" : "the tonnes that cross: not counted yet")
                + " · track for " + f.count(note.b()) + " t a month";
    }

    /**
     * A sector's note in two layers (0.7.21; Sector.Line.note(shown, whole)):
     * the short line where statementNote() would put the paragraph, and the
     * paragraph behind its (i).
     */
    static HBox noteInLayers(String shown, String whole) {
        HBox row = infoLine(shown, whole, true, Palette.SIZE_CAPTION, Palette.TEXT_MUTED, STATEMENT - 16);
        row.setStyle("-fx-padding: 0 0 6 14;");
        return row;
    }

    /** The colour of the list's KEPT move: SectorsView's tone, the name of the Palette area it is coloured from. */
    static String moveColour(String tone) {
        if (SectorsView.TONE_GOOD.equals(tone)) return Palette.GOOD;
        if (SectorsView.TONE_BAD.equals(tone)) return Palette.BAD;
        return Palette.TEXT_MUTED;
    }

    /** The palette colour a sector's line asked for, or none. */
    static String toneColour(Sector.Line.Tone tone) {
        if (tone == null) return null;
        return switch (tone) {
            case GOOD  -> Palette.GOOD;
            case WARN  -> Palette.WARN;
            case BAD   -> Palette.BAD;
            case MUTED -> Palette.TEXT_SPENT;
            case HEAD  -> Palette.TEXT_HEAD;
            default    -> null;
        };
    }
}
