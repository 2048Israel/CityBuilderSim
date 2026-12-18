package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.ui.Pieces.Mirror;
import ham.citybuildersim.ui.Pieces.Segment;
import ham.citybuildersim.ui.Pieces.Step;
import ham.citybuildersim.ui.Pieces.Tick;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The Trade & the world tab: how the city stands against the world this
 * month - what it sells and buys abroad, the month's balance of payments,
 * what a US dollar costs and which way it is going, and the vault - on an
 * Overview and four pages behind it, a picture a page.
 *
 * WHY THIS SHAPE (0.7.35). It was a 560 px statement column in a 1,270 px
 * centre: a landing of four rows and three quiet gauges, then nine pages
 * under four areas, each a ledger with a paragraph under every line (the
 * river of the month the one picture). Jerus, on the screens not yet redone:
 * "the others are still full of text and the design could be more intuitive
 * and fun". Redrawn in Build's style (the project's spec-trade-0734.md): one
 * strip of five pages - Overview, The month, What we trade, The currency,
 * The reserves - the five figures across the top of every one, each a door;
 * the Overview leads with what the city trades as mirrored bars a good,
 * bought to the left and sold to the right, beside the rate on its own
 * chart, and the three gauges that decide whether a shock is survivable;
 * The month a waterfall from exports to the month's balance with the river
 * one toggle away; What we trade every good, or every business, with the
 * ten years and the record since founding; The currency the rate, its
 * chart and the forces on it as diverging bars; The reserves whose the
 * vault is, how long it would last, and the exchange. Every paragraph is
 * behind an (i); every statement the pages printed is behind "details".
 *
 * THE GOODS ARE THE BUSINESSES' OWN BOOKS (Game.getTradeByGood()): each
 * sector's statement split by good, home and abroad, which foots to the
 * balance of payments to the bit (ForeignCheck), the railway's fuel and the households' named;
 * not the markets' tally, which does not (the spec's B13). Colours say the
 * kind - exports the business violet, imports its darker step, income and
 * capital the money blues - and the verdict colours stay on the gauges,
 * THE CURRENCY and IN THE VAULT, the alerts and what was walked away from
 * (the spec's D7); one parity rule (ForeignAccounts.PARITY_WATCH and
 * PARITY_FAR) for this tab, the drawer's THE CURRENCY row and the
 * header's rate line (D8).
 *
 * BEFORE A MONTH IS COUNTED (ForeignAccounts.isMonthCounted()) - a city
 * just founded, or loaded from a save before 0.7.46 - the tab says "not
 * counted yet" until a month turns, rather than printing the flows' zeros
 * as the month's figures. Since 0.7.46 the save carries the month's flows
 * (the spec's D4, A2 in the model fixes), so a newer save loads counted.
 *
 * The shell reads which page is open (tradePage) for the rail and the
 * scroll memory, and FinancesScreen's doors set tradeArea, which names a
 * page; the panel is rebuilt on the clock, so the page, the scroll position,
 * the folds, the river's toggle, the goods' toggle and the exchange's ask
 * all survive a redraw.
 */
final class TradeScreen {

    /** The window this screen draws into: its game, its root, its clearMenu(). */
    final UserInterface ui;

    /** The Partners page and the nation's behind it (WN6): its choices - the nation, the span, the good - survive the redraw in its fields. */
    final PartnersPage partners;

    /** The reserves in eight (WN6): the vault's table of the eight moneys and the years behind it. */
    private final VaultTable vault;

    TradeScreen(UserInterface ui) {
        this.ui = ui;
        this.partners = new PartnersPage(ui, this);
        this.vault = new VaultTable(ui, this);
    }

    /** The nodes this screen made at its last draw, handed back to it at the next (KP6; study UP4, docs/studies/spec-screens-in-place.md). */
    final Kept.Pool pool = new Kept.Pool();

    /** Every node is made new at the next draw: another city opened (UserInterface.anotherCity()). */
    void forget() {
        pool.forget();
    }

    /** Another city opened (UserInterface.leaveTheLastCity()): nothing is asked at the exchange, no nation is open - a number names another there - no month drawn, the charts back on their range, and the river at fit (UX24). */
    void leaveCity() {
        tradeBuying = true;
        tradeExchange = MoneyDraft.NONE;
        tradeMoney = null;
        popGood = null;
        drawnMonth = Integer.MIN_VALUE;
        rateWindow.reset();
        partners.leaveCity();
        vault.leaveCity();
        riverCamera.fit();
        partnerCamera.fit();
        // The floor's staged order (UX22) was read off the last city's: the card is shut and its choices are the defaults until the new city's order is staged.
        floorOpen = false;
        floorMonths = 0;
        floorShare = VaultFloor.DEFAULT_SHARE;
    }

    /* =====================================================================
       TRADE & THE WORLD (0.7.35): THE FRAME

       The head ("Trade & the world", or "Trade › The currency" with "Trade"
       a way back to the Overview) and its door to City History; the five
       pages as chips with icons; the five figures across the top of every
       page - SOLD ABROAD, BOUGHT ABROAD, THE MONTH, THE CURRENCY, IN THE
       VAULT - each a door to the page that takes it apart. Only the page
       scrolls under them (BankScreen's frame, 0.7.33). What the player must
       act on or know of first - the money leaving, thin cover, hot money
       barely backed, more owed abroad than held - was a card at the top of
       every page until UX3: each is a mark of the alert row now (AlertRow),
       and the pages keep their quiet gauges.
       ===================================================================== */

    /** The four pages (UX22; six until then): the Overview, What we trade, Partners (since WN6) and The vault and the $, which The currency and The reserves became. */
    static final String OVERVIEW = "Overview", GOODS = "What we trade", PARTNERS = "Partners", VAULT = "The vault and the $";

    /** The three pages that stopped being pages (UX22): The month is the Overview's card, The currency and The reserves the vault's. A door by an old name lands where its figure is now (pageOf, partOf). */
    static final String MONTH = "The month", CURRENCY = "The currency", RESERVES = "The reserves";

    /** The pages as the strip lists them. */
    static final String[] PAGES = {OVERVIEW, GOODS, PARTNERS, VAULT};

    /**
     * A page's name as the strip, the head and the crumbs write it: the vault's names the city's own money (Money.ours(), "The vault
     * and the kr" where the money is the Krona), the rest as they are. WHY (UX22's dry run, MoneyWordsCheck 2): VAULT is the page's
     * key as well, and as words it wrote "$" in every city.
     */
    static String pageWords(String page) { return VAULT.equals(page) ? Alerts.Page.vaultTab() : page; }

    /** ...and back: the page a strip's words name (the words themselves where none does). */
    static String pageOfWords(String words) {
        for (String p : PAGES) if (pageWords(p).equals(words)) return p;
        return words;
    }

    /** The rate carries the city's unit. The heading describes the figure. */
    static final String RATE_HEAD = "EXCHANGE RATE";

    /** ...and each one's icon: the tiles, the lorry, the flag, the vault. */
    static final String[] PAGE_ICONS = {Icons.OVERVIEW, Icons.LORRY, Icons.FLAG, Icons.VAULT};

    /** The page an old name (The month, The currency, The reserves) is on now; any other name is its own page. */
    static String pageOf(String name) {
        if (MONTH.equals(name)) return OVERVIEW;
        if (CURRENCY.equals(name) || RESERVES.equals(name)) return VAULT;
        return name;
    }

    /** The card of that page an old name's figure is on (a door that names only the old page lands on it); null for a name that is no old page's. */
    static String partOf(String name) {
        return MONTH.equals(name) ? MONTH_CARD : CURRENCY.equals(name) ? RATE_CARD : null;
    }

    /** The page the tab opens on, and the one the rail's trade icon resets to. */
    static final String TRADE_HOME = OVERVIEW;

    /** The page open: one of PAGES. */
    String tradePage = TRADE_HOME;

    /**
     * A page asked for by name from outside, read once and then null: the
     * nine pages lived under four areas until 0.7.35, and FinancesScreen's
     * doors still set the area ("The currency", "The reserves") with its
     * first page (TRADE_MONEY_PAGES, TRADE_VAULT_PAGES) - the area is the
     * page now.
     */
    String tradeArea = null;

    /** The currency's two pages until 0.7.35: a door that names the first lands on The currency. */
    static final String[] TRADE_MONEY_PAGES = {"The rate", "What is moving it"};

    /** The reserves' three pages until 0.7.35: a door that names the first lands on The reserves. */
    static final String[] TRADE_VAULT_PAGES = {"What is yours", "Cover", "Exchange"};

    /** What the player has opened - a fold, the goods past the first twelve - by key, so a redraw on the clock leaves it open. */
    final Set<String> openLines = new HashSet<>();

    /** The month page draws the river rather than the steps (the spec's D2: the steps lead, the river one toggle away), kept while the game runs. */
    boolean showRiver = false;

    /** What we trade draws a row a business rather than a row a good (D19), kept while the game runs. */
    boolean byBusiness = false;

    /** The exchange: buying foreign money rather than selling it, and how much is asked, in local money. */
    boolean tradeBuying = true;
    MoneyDraft tradeExchange = MoneyDraft.NONE;

    /** ...and in which money (WN4): a code of the nine (the eight and "XAU"), or null for the reserve mix when buying and the largest holding when selling. Kept as tradeExchange is, so a redraw on the clock leaves it. */
    String tradeMoney = null;

    /** Where the page is to be scrolled to once it is drawn - a card's key - or null for its top. */
    private String scrollTarget;

    /** A good whose popover opens once What we trade is drawn - an Overview row's click - or null. */
    private Good popGood;

    /** The nodes a door on this tab can scroll to, by key, as the page draws them. */
    final Map<String, Node> targets = new HashMap<>();

    /** The page's scroller. */
    javafx.scene.control.ScrollPane body;

    /** The tab in the panel (UX12). */
    final TradePanel panel = new TradePanel(this);

    /** The currency chart's window and the lines its legend has hidden, kept across the month's redraw so a chart dragged back stays where it was put. */
    private final ChartModel rateWindow = new ChartModel();
    private final Set<String> rateHidden = new HashSet<>();

    /** The month the tab last drew: a new month landing is when its figures count up and its bars grow. */
    private int drawnMonth = Integer.MIN_VALUE;

    /** How much of the stage the fixed frame takes above the page's scroller - the head, the chips and the five figures - until the frame is laid out and its own height is read. */
    static final double FRAME_CHROME = 200;

    /** What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - BankScreen's, for the same frame. */
    static final double STAGE_REST = 36;

    /** How long the bars take to grow out of their axis when a month lands. */
    static final double GROW_MILLIS = 500;

    /** The Overview shows this many goods; What we trade this many before "+N more" (the spec's D6). */
    static final int OVERVIEW_GOODS = 8, PAGE_GOODS = 12;

    /** The scroll targets a door can land on. */
    static final String EXCHANGE_CARD = "#exchange", HOLDINGS = "#holdings", FORCES = "#forces", DEBT = "#debt",
            LEAVE = "#leave", COVER = "#cover", GOODS_CARD = "#goods", EIGHT_CARD = "#eight", MONTH_CARD = "#month", RATE_CARD = "#rate",
            STATEMENT_CARD = "#statement";

    /* ------------------------ one way to write each number ------------------------ */

    /** The city's sign, for the tab's prose. */
    String sym() { return Money.sign(); }

    /** Local money: "$2.4M", "−$725k". */
    String d(double thousands) { return money(thousands); }

    /** ...the same since UX8, as Money.moneyFull() is. */
    String dFull(double thousands) { return money(thousands); }

    /** ...signed, as a movement: "+$1.2M", "−$3.5M", "$0". */
    String signedD(double thousands) { return Money.signed(thousands, false); }

    /** A price a unit: "$29.6k", "$1.31". */
    String unitD(double thousands) { return unitPrice(thousands); }

    /** An exchange rate with its unit, the header's way: "$0.7072 per US$" (the spec's B4). */
    String perUsd(double rate) { return MoneyText.localRate(rate) + " per " + Currency.FOREIGN_SYMBOL; }

    /** The moneys' units (CUR1): the model keeps every foreign figure in its money's founding unit and a screen shows and reads them through this. */
    private MoneyReform mr() { return ui.game.getMoneyReform(); }

    /** A history series of founding units, in today's: every point times `factor` (the series itself is kept as it was; NaN stays NaN). */
    private static double[] scaled(double[] series, double factor) {
        if (factor == 1) return series;
        double[] out = new double[series.length];
        for (int i = 0; i < out.length; i++) out[i] = series[i] * factor;
        return out;
    }

    /** One of ours in theirs: "$1 = US$1.41", "$1 = US¢0.27" for a currency worth under a cent of theirs. */
    String oneOfOurs() {
        double usd = mr().shownUsd(ui.game.getForeignAccounts().toUsd(1));
        if (usd >= .01) return tightMoney(1) + " = " + Currency.FOREIGN_SYMBOL + String.format("%,.2f", usd);
        return tightMoney(1) + " = " + Currency.FOREIGN_CENT_SYMBOL + String.format("%.2f", usd * 100);
    }

    /** How far from parity, in words: "26.2% stronger than parity", "at parity", "held fixed" - and "1.2M times parity" for a rate at its guard (farFrom()). */
    static String parityWords(ForeignAccounts fx) {
        if (fx.isPinned()) return "held fixed";
        return farFrom(fx.deviationFromParity(), "parity");
    }

    /** A parity level's colour: plain near, the watch amber, far red (ForeignAccounts.parityLevel()). */
    static String parityTone(int level) {
        return level >= 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.TEXT_HEAD;
    }

    /** A cover level's colour: red thin, amber under comfortable, plain over it (ForeignAccounts.coverLevel()). */
    static String coverTone(int level) {
        return level >= 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.TEXT_HEAD;
    }

    /** A move as a fraction, in words with its direction - a rate up is a weaker currency: "0.229% weaker", "0.142% stronger", "no move". */
    static String moveWords(double move) {
        double shown = Math.abs(move) * 100;
        if (shown < .0005) return "no move";
        return String.format("%.3f%%", shown) + (move > 0 ? " weaker" : " stronger");
    }

    /* ------------------------------ the frame ------------------------------ */

    /**
     * The tab's entry point: the Overview, or the page the player was on.
     * Named for the shell, which calls it from the rail and redraws it on
     * the clock; Finances' and Government's doors call it too (the drawer's
     * THE CURRENCY row calls open(), since 0.7.35).
     */
    void showForeignMenu() {
        // A door that named an old page by its area (Finances': "The currency", "The reserves") lands on the card its figure is on now (UX22).
        if (tradeArea != null && scrollTarget == null) scrollTarget = partOf(tradeArea);
        // Kept (KP6): the page is drawn over last time's nodes when the same screen is redrawn; the rail's own tab arrives afresh.
        ui.keepMenu("showForeignMenu", () -> showForeignMenu(), pool, this::drawPage);

        if (scrollTarget != null || popGood != null) {
            String target = scrollTarget;
            Good good = popGood;
            scrollTarget = null;
            popGood = null;
            javafx.application.Platform.runLater(() -> {
                if (body == null) return;
                body.applyCss();
                body.layout();
                if (target != null) scrollTo(targets.get(target));
                Node row = good == null ? null : targets.get("#good:" + good.name());
                if (row != null) {
                    scrollTo(targets.get(GOODS_CARD));
                    openPopover(row, goodPopover(good));
                }
            });
        }
    }

    /**
     * The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what
     * KeptBench runs kept and built new for KeptCheck - the page `tradePage` names (a nation's, on Partners, when
     * `partners.nation` names one), in the view the river's and the goods' toggles name. What the show method did
     * before the draw (a door's page taken, the page known, the door targets cleared, the month's first draw told) is
     * done here, in the draw, so the bench's draw has it too.
     */
    void drawPage() {
        if (tradeArea != null) {
            tradePage = tradeArea;
            tradeArea = null;
        }
        tradePage = pageOf(tradePage);
        boolean known = false;
        for (String p : PAGES) known |= p.equals(tradePage);
        if (!known) tradePage = TRADE_HOME;
        targets.clear();
        // UX22: a page docks its cards through its own draw (the Overview its partners, the vault the floor); every other page has none.
        if (ui.frame != null) ui.frame.dock.hide();

        // The figures count up and the bars grow on the first draw of a month and no other, and only at a clock speed
        // a figure can follow (UserInterface.countsUp(), KP1's rule): at 50x a month lands every 100 ms.
        boolean fresh = ui.game.getMonth() != drawnMonth && ui.countsUp();
        drawnMonth = ui.game.getMonth();

        // Kept (KP6): the whole page - its frame, its scroller and its page - is a scope keyed by the page (and on Partners the
        // nation, 0 for its table), so another page or another nation shares no node with the last and opens at its top; the
        // river's and the goods' toggles are scopes of their own on their pages, so a toggle keeps the scroll. A month's
        // redraw of the same page keeps every node and the scroll.
        // The panel and the wide page share no node (UX12).
        String key = tradePage + (PARTNERS.equals(tradePage) ? "/" + partners.nation : "");
        if (ui.narrowNow()) {
            Kept.scope("panel/" + key, () -> panel.draw(fresh));
            return;
        }
        Kept.scope(key, () -> {
            // ...the page itself in a scope of its own, so what its sections make shifts none of the frame's nodes.
            VBox page = Kept.scope("page", () -> {
                VBox p = widePage();
                sections(p, fresh);
                return p;
            });
            FlowPane strip = Kept.scope("strip",
                    () -> chipStrip(java.util.Arrays.stream(PAGES).map(TradeScreen::pageWords).toArray(String[]::new), PAGE_ICONS,
                            pageWords(tradePage), Palette.SIZE_LABEL, w -> open(pageOfWords(w))));
            VBox frame = Kept.column(Palette.GAP, Kept.scope("head", this::head), strip);
            frameOver(frame, page);
        });
    }

    /** The page open, in the panel's column or the wide page's. */
    void sections(VBox p, boolean fresh) {
        switch (tradePage) {
            case GOODS    -> goodsPage(p, fresh);
            case PARTNERS -> partners.page(p);
            case VAULT    -> vaultPage(p);
            default       -> overviewPage(p, fresh);
        }
    }

    /** One of the six pages, at its top: a chip picked, or a door. Partners opens on its table, not on the nation last looked at. */
    void open(String page) {
        if (PARTNERS.equals(page)) partners.nation = 0;
        open(page, null);
    }

    /** A nation's page on Partners (the map card's "Its trade with us", the Overview's partners strip, a row of the table), at its top. */
    void openNation(int nation) {
        partners.nation = nation;
        open(PARTNERS, null);
    }

    /** ...scrolled to a card on it (the doors land where the figure is taken apart). */
    void open(String page, String target) {
        tradeArea = null;
        tradePage = pageOf(page);
        scrollTarget = target != null ? target : partOf(page);
        ui.innerScrollAt.remove("showForeignMenu:body");
        if (scrollTarget == null) toTop();
        showForeignMenu();
    }

    /**
     * The page on show scrolled to its top (KP6): a chip or a door picked draws its page from the top, and another page is a
     * scope of its own with a scroller of its own, which opens there; but the page the pick names may be the one already on
     * show, whose kept scroller stays where the player left it unless it is put back.
     */
    private void toTop() {
        if (body != null && body.getVvalue() != 0) body.setVvalue(0);
    }

    /** The Overview, at its top. */
    void openOverview() { open(OVERVIEW); }

    /** The exchange card, buying or selling - an ask the other way cleared: the import cover alert's "Buy reserves". */
    void openExchange(boolean buying) {
        if (buying != tradeBuying) { tradeExchange = MoneyDraft.NONE; tradeMoney = null; }
        tradeBuying = buying;
        open(VAULT, EXCHANGE_CARD);
    }

    /** The fixed frame over a scrolling page, at the page's width, the page as tall as what is left under the frame as laid out (BankScreen's). */
    private void frameOver(VBox frame, VBox page) {
        frame.setMaxWidth(PAGE_WIDE);
        frame.setFillWidth(true);
        frame.setPadding(Pieces.FRAME_ROOM);
        body = ui.scrolled(page, FRAME_CHROME);
        final javafx.scene.control.ScrollPane scroller = body;
        // Kept (KP6): both bindings are made once per scroller, since a kept page is handed back each draw with the
        // scroller and frame it is already bound to; a draw never unbinds and binds again.
        if (scroller.getProperties().get(BOUND_TO_FRAME) != frame) {
            scroller.prefHeightProperty().unbind();
            scroller.prefHeightProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> Math.max(260, ui.menuScroller.getHeight()
                            - (frame.getHeight() > 0 ? frame.getHeight() + STAGE_REST : FRAME_CHROME)),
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
    private static final String BOUND_TO_FRAME = "trade.frame", BOUND_TO_SCROLLER = "trade.scroller";

    /** Scroll the page to a node on it (InfrastructureScreen's). */
    void scrollTo(Node target) {
        Pieces.scrollTo(body, target, 12);
    }

    /** The tab's (i): the landing's lead (the spec's L2), and what the Overview shows. */
    static final String LEAD_INFO = "Trade, reserves and exchange rates";

    /** Each page's (i), in PAGES' order after the Overview: what it holds (the landing's row blurbs until 0.7.35). */
    static final String[] PAGE_INFO = {
        "Imports and exports by product and industry",
        "Trading partners, freight and prices",
        "Reserve cover, exchange rates and foreign debt",
    };

    /** A page's (i) by its name. */
    static String pageInfo(String page) {
        for (int i = 1; i < PAGES.length; i++) if (PAGES[i].equals(page)) return PAGE_INFO[i - 1];
        return LEAD_INFO;
    }

    /**
     * The head: "Trade & the world" with the business violet's swatch, or the
     * breadcrumb "Trade › The currency", "Trade" a way back to the Overview;
     * at its right a door to City History on the page's own lines.
     */
    HBox head() {
        HBox years = doorPill("Over the years", Icons.REPORTS, Palette.ACCENT, this::overTheYears);
        if (OVERVIEW.equals(tradePage)) return pageHead("Trade & the world", Palette.BUSINESS, null, null, LEAD_INFO, years);
        return pageHead("Trade", Palette.BUSINESS, this::openOverview, pageWords(tradePage), pageInfo(tradePage), years);
    }

    /** City History, on the open page's own lines. */
    void overTheYears() {
        switch (tradePage) {
            case VAULT    -> ui.historyScreen.openOn("reservesUsd", "foreignDebtUsd");
            case OVERVIEW -> ui.historyScreen.openOn("currentAccount", "tradeBalance");
            default       -> ui.historyScreen.openOn("exportsAbroad", "importsAbroad");
        }
    }

    /* ------------------------------ the five figures ------------------------------ */

    /** One figure of the strip, worked out without drawing it: its label, its figure, its note, its colour, and where its click goes; `figure` and `brief` are the figure and the note in the panel's width (UX12). */
    record Cell(String label, String value, String note, String tone, String where, String figure, String brief) {
        Cell(String label, String value, String note, String tone, String where) { this(label, value, note, tone, where, value, note); }

        /** ...with the panel's own. */
        Cell narrow(String figure, String brief) { return new Cell(label, value, note, tone, where, figure, brief); }
    }

    /** What a figure of the month says until a month has turned since the city was loaded or founded (ForeignAccounts.isMonthCounted()). */
    static final String NOT_COUNTED = "Pending";

    /** ...and its note. */
    static final String NOT_COUNTED_NOTE = "First month end · Includes pre-0.7.46 saves";

    /**
     * THE FOUR of the Overview (UX22; the five that stood over every page until then; pure: the probe reads them as the page shows
     * them). SOLD and BOUGHT and THE MONTH are plain - "surplus" and "deficit" in words, never a verdict's colour (the spec's D10,
     * B7); THE $ takes the parity level (D8).
     */
    List<Cell> kpiCells() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        boolean counted = fx.isMonthCounted();
        List<Cell> out = new ArrayList<>();
        // ...and to how many nations, where the month's table of partners has them (WN6).
        String to = partners.reachWords(true), from = partners.reachWords(false);
        out.add(counted
                ? new Cell("SOLD ABROAD", d(fx.getExports()), fx.monthlyExports() > 0
                        ? d(fx.monthlyExports()) + " a month on average" + (to == null ? "" : ", " + to) : "nothing yet",
                        Palette.TEXT_HEAD, "What we trade: every good, sold and bought").narrow(d(fx.getExports()), to == null ? "this month" : to)
                : new Cell("SOLD ABROAD", NOT_COUNTED, NOT_COUNTED_NOTE, Palette.TEXT_SPENT,
                        "What we trade: every good, sold and bought").narrow("–", NOT_COUNTED));
        out.add(counted
                ? new Cell("BOUGHT ABROAD", d(fx.tradeImports()), fx.monthlyImports() > 0
                        ? d(fx.monthlyImports()) + " a month on average" + (from == null ? "" : ", " + from) : "nothing yet",
                        Palette.TEXT_HEAD, "What we trade: every good, sold and bought").narrow(d(fx.tradeImports()), from == null ? "this month" : from)
                : new Cell("BOUGHT ABROAD", NOT_COUNTED, NOT_COUNTED_NOTE, Palette.TEXT_SPENT,
                        "What we trade: every good, sold and bought").narrow("–", NOT_COUNTED));
        out.add(counted
                ? new Cell("BALANCE", signedD(fx.balance()), (fx.balance() >= 0 ? "surplus" : "deficit")
                        + " · current " + signedD(fx.currentAccount()) + ", financial " + signedD(fx.financialAccount()),
                        Palette.TEXT_HEAD, "The month: every dollar that crossed the edge").narrow(signedD(fx.balance()), fx.balance() >= 0 ? "surplus" : "deficit")
                : new Cell("BALANCE", NOT_COUNTED, NOT_COUNTED_NOTE, Palette.TEXT_SPENT,
                        "The month: every dollar that crossed the edge").narrow("–", NOT_COUNTED));
        out.add(dollarCell());
        return out;
    }

    /** The rate in the parity rule's colour. The gauge below gives the deviation. */
    private Cell dollarCell() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        return new Cell(RATE_HEAD, perUsd(mr().shownLocalPerUsd(fx.getRate())), fx.getRegime().words,
                fx.isPinned() ? Palette.TEXT_HEAD : parityTone(ForeignAccounts.parityLevel(fx.deviationFromParity())),
                "Exchange rate · " + parityWords(fx)).narrow(Money.write(fxRate(mr().shownLocalPerUsd(fx.getRate()))), "per " + Currency.FOREIGN_SYMBOL);
    }

    /**
     * THE FOUR of the vault page (UX22; pure): what it holds, in the cover's colour (red under THIN_COVER, amber under COMFORTABLE_COVER:
     * B10's green over a red alert gone), what it must pay for, the $, and the money that can leave.
     */
    List<Cell> vaultCells() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        CapitalFlows hot = ui.game.getCapitalFlows();
        boolean buying = fx.monthlyImports() > 0;
        String held = d(fx.getReserves()) + (vault.applies() ? "" : " · all US dollars");
        List<Cell> out = new ArrayList<>();
        out.add(new Cell("THE VAULT", usd(mr().shownUsd(fx.getReservesUsd())), held + (buying ? " · " + coverMonths(fx.importCover()) + " of imports" : ""),
                buying ? coverTone(ForeignAccounts.coverLevel(fx.importCover())) : Palette.TEXT_HEAD,
                "Reserves and import cover").narrow(usd(mr().shownUsd(fx.getReservesUsd())), buying ? coverMonths(fx.importCover()) + " of imports" : held));
        out.add(new Cell("IMPORTS", d(fx.monthlyImports()), "Monthly average", Palette.TEXT_HEAD, "Average monthly imports")
                .narrow(d(fx.monthlyImports()), "a month"));
        out.add(dollarCell());
        out.add(new Cell("CAN LEAVE", d(hot.getStock()), "Bank deposits", Palette.TEXT_HEAD, "Withdrawable foreign deposits")
                .narrow(d(hot.getStock()), "Bank deposits"));
        return out;
    }

    /** Where each of the Overview's four goes. */
    Runnable[] kpiDoors() {
        return new Runnable[] {() -> open(GOODS), () -> open(GOODS), () -> open(OVERVIEW, MONTH_CARD), () -> open(VAULT, RATE_CARD)};
    }

    /** ...and each of the vault's. */
    Runnable[] vaultDoors() {
        return new Runnable[] {() -> open(VAULT, COVER), () -> open(VAULT, COVER), () -> open(VAULT, RATE_CARD), () -> open(VAULT, LEAVE)};
    }

    /**
     * A page's four figures (UX22): in the panel PanelPieces' cells, each a door; wide the limit cells of the old strip, each a door too.
     * THE $ (`dollar`: which of the four) carries the rate's move on last month where there is one; SOLD and BOUGHT count up from
     * last month's when a month lands (the spec's section 5) where `counted` says the page is the Overview's.
     */
    Node figuresFour(List<Cell> four, Runnable[] go, int dollar, boolean counted, boolean fresh) {
        if (ui.narrowNow()) {
            List<PanelPieces.Figure> out = new ArrayList<>();
            for (int i = 0; i < four.size(); i++) {
                Cell c = four.get(i);
                out.add(PanelPieces.Figure.of(c.label(), c.figure(), c.tone(), c.brief()).to(c.value() + "\n" + c.note() + "\n" + c.where(), go[i]));
            }
            return PanelPieces.figures(out);
        }
        VBox[] cells = new VBox[four.size()];
        for (int i = 0; i < cells.length; i++) {
            Cell c = four.get(i);
            cells[i] = limitCell(c.label(), c.value(), c.note(), c.tone(), c.where(), go[i]);
        }
        ForeignAccounts fx = ui.game.getForeignAccounts();
        String moved = rateMove();
        if (moved != null) {
            // Kept (KP6): drawn only sometimes, so a scope of its own: it shifts no label after it.
            cells[dollar].getChildren().add(Kept.scope("moved", () -> {
                Label l = Kept.label(moved);
                l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                return l;
            }));
        }
        if (counted) {
            HistorySave h = ui.game.getHistorySave();
            boolean counts = fresh && fx.isMonthCounted();
            countFrom(cells[0], h, "exportsAbroad", fx.getExports(), counts);
            countFrom(cells[1], h, "importsAbroad", fx.tradeImports(), counts);
        }
        return vitalsBar(cells);
    }

    /**
     * A cell's figure counted up from the month before's, History's second-last point (SectorScreen.countUp()) when `counts`;
     * else (KP6) the count the last draw gave the figure stopped, for a draw that does not count - a clock too fast to follow,
     * a redraw in the same month, a month not counted - or it would write that month's figure over this one's.
     */
    private void countFrom(VBox cell, HistorySave h, String series, double now, boolean counts) {
        if (!(cell.getChildren().size() > 1) || !(cell.getChildren().get(1) instanceof Label figure)) return;
        double[] s = counts ? h.aligned(series) : new double[0];
        if (s.length < 2) {
            SectorScreen.stopCounting(figure);
            return;
        }
        double before = s[s.length - 2];
        if (Double.isFinite(before)) SectorScreen.countUp(figure, before, now, this::d);
        else SectorScreen.stopCounting(figure);
    }

    /** The rate's move on last month, from History's last two points: "▲ 0.100% weaker this month"; null with fewer than two or no move to three places (the spec's section 5). */
    String rateMove() {
        double move = ui.game.getHistorySave().changeOver("fxRate", 1);
        if (!Double.isFinite(move) || Math.abs(move) * 100 < .0005) return null;
        return (move > 0 ? "▲ " : "▼ ") + moveWords(move) + " this month";
    }

    /** One action card: its icon square, its title, one line with the whole behind an (i), and its door (null: none), on the raised ground with a 3 px top edge in `tone` (BankScreen's). */
    static VBox actionCard(String svg, String tone, String title, String line, String whole, Node act) {
        Label t = Kept.label(title);
        t.setWrapText(true);
        t.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        HBox head = Kept.row(Palette.GAP, iconSquare(svg, tone, 28, 15), t);
        head.setAlignment(Pos.CENTER_LEFT);
        VBox c = Kept.column(8, head);
        if (line != null) c.getChildren().add(noteLine(line, whole, 1100));
        if (act != null) c.getChildren().add(act);
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle("-fx-padding: 12 14 12 14; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + tone + " "
                + Palette.EDGE + " " + Palette.EDGE + " " + Palette.EDGE + "; -fx-border-width: 3 1 1 1;");
        return c;
    }

    /* ----------------------------- the screen's own pieces ----------------------------- */

    /** Words that wrap, at a size, in a colour. */
    static Label words(String text, double size, String tone) {
        return wordsIn(text, BuildScreen.wordsAt(size, tone));
    }

    /** Words that wrap, in a style of their own (KP2b: a total's, strong): made so, not made in the plain style and set again. */
    static Label wordsIn(String text, String style) {
        Label l = Kept.label(text);
        l.setWrapText(true);
        l.setMinWidth(0);
        l.setStyle(style);
        return l;
    }

    /** A figure that is never cut, at a size, in a colour. */
    static Label figure(String text, double size, String tone) {
        Label l = Kept.label(text);
        l.setWrapText(false);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(BuildScreen.figureAt(size, tone));
        return l;
    }

    /** A card's head: its icon in a square tinted in its colour, its title in capitals, an (i) when `info` is not null, and at its right `right` (null: nothing) - BankScreen's. */
    static HBox cardHead(String svg, String colour, String title, String info, Node right) {
        Label t = Kept.label(title);
        t.setWrapText(true);
        t.setMinWidth(0);
        t.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        HBox row = Kept.row(Palette.GAP);
        if (svg != null) row.getChildren().add(iconSquare(svg, colour, 28, 15));
        row.getChildren().add(t);
        if (info != null) row.getChildren().add(infoButton(info, true));
        if (right != null) {
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            row.getChildren().addAll(gap, right);
        }
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 12. */
    static VBox card(Node... rows) {
        VBox c = Kept.column(8);
        for (Node n : rows) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle(cardStyle(Palette.EDGE));
        return c;
    }

    /** The card's ground, with its edge in a colour. */
    static String cardStyle(String edge) {
        return "-fx-padding: 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + edge + ";";
    }

    /**
     * A card that opens somewhere: the accent edge under the pointer, and a click goes. A door inside it opens itself. Made as a door, in its
     * look (KP2b): it was made by card() in the plain look and then set again, two writes to the style of a node a kept page hands back, at
     * each draw. The look the pointer calls for is chosen from isHover() where it is set (KP6), and the handlers are set, not added.
     */
    static VBox doorCard(Runnable go, Node... rows) {
        VBox c = Kept.column(8);
        for (Node n : rows) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(Double.MAX_VALUE);
        String rest = cardStyle(Palette.EDGE) + " -fx-cursor: hand;";
        String over = rest.replace(Palette.EDGE + ";", Palette.ACCENT + ";");
        c.setStyle(c.isHover() ? over : rest);
        Kept.give(c.onMouseEnteredProperty(), e -> c.setStyle(over));
        Kept.give(c.onMouseExitedProperty(), e -> c.setStyle(rest));
        Kept.give(c.onMouseClickedProperty(), e -> go.run());
        return c;
    }

    /** A line of a card: words at the left, wrapping, and a figure at the right. */
    static HBox cardLine(String label, String value, String tone) {
        return cardLine(label, value, tone, null);
    }

    /** ...with an (i) after its words. */
    static HBox cardLine(String label, String value, String tone, String info) {
        // Kept (KP6): a scope of its own, so the words that take the row's room (and the (i) some have) are always a card line's; a line
        // whose figure says nothing in a scope of its own again, since a label that had words and has none keeps the height of them.
        return Kept.scope(value.isEmpty() ? "cardLine/-" : "cardLine", () -> {
            Label what = words(label, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
            HBox.setHgrow(what, Priority.ALWAYS);
            what.setMaxWidth(Double.MAX_VALUE);
            Label v = figure(value, Palette.SIZE_LABEL + 1, tone == null ? Palette.TEXT_HEAD : tone);
            HBox row = Kept.row(Palette.GAP, what, v);
            if (info != null) row.getChildren().add(1, infoButton(info, true));
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /** A muted line with its whole behind an (i), wrapping at `wide`. */
    static HBox noteLine(String shown, String whole, double wide) {
        return infoLine(shown, whole, true, Palette.SIZE_LABEL, Palette.TEXT_MUTED, wide);
    }

    /** A plain line of words in a card, wrapping, with its whole behind an (i) when `whole` is not null. */
    static Node line(String text, String whole) {
        if (whole == null) return words(text, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        return infoLine(text, whole, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, 1100);
    }

    /** A line of a card with its whole behind an (i): wrapping at the card's width where the page is the panel's (UX12), else as line() does. */
    private Node said(String text, String whole) {
        if (whole == null || !ui.narrowNow()) return line(text, whole);
        return infoLine(text, whole, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, PanelPieces.CARD_WIDE);
    }

    /** ...muted. */
    static Label muted(String text) { return words(text, Palette.SIZE_LABEL, Palette.TEXT_MUTED); }

    /** A heading's quiet words at its right, never cut (Pieces.hint() at its own width). */
    static Label quiet(String text) {
        Label l = hint(text);
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** A chip, and after it an (i) holding `whole` when that is not null. */
    static HBox chipInfo(String text, String colour, String whole) {
        // Kept (KP6): a scope of its own, so the (i) some have shifts no node of a chip after it.
        return Kept.scope("chipInfo", () -> {
            HBox row = Kept.row(Palette.GAP_TIGHT, chip(text, colour));
            if (whole != null) row.getChildren().add(infoButton(whole, true));
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /** A row of chips, wrapping. */
    static FlowPane chips(Node... cs) {
        FlowPane row = Kept.flow(8, 6);
        for (Node n : cs) if (n != null) row.getChildren().add(n);
        return row;
    }

    /** A statement column, for a fold: the old rows at their old width. */
    static VBox column(Node... rows) {
        VBox c = Kept.column(0);
        for (Node n : rows) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(STATEMENT);
        return c;
    }

    /** A statement's note in a scope of its own (KP6): a note drawn only sometimes, or a table's rows in a number that changes, shifts no label after it. */
    static Label statementNote(String text) {
        return Kept.scope("note", () -> Statement.statementNote(text));
    }

    /** "Open wide" over a table the wide page has under a fold (UX12): the press opens the fold too, so what it named is on show. */
    HBox openWide(String line, String key) {
        return PanelPieces.openWide(ui, line, null, () -> openLines.add(key));
    }

    /** A fold kept on this screen: "details ▸ caption". */
    VBox fold(String key, String caption, java.util.function.Supplier<Node> inside) {
        // Kept (KP6): a fold is a scope keyed by its own key, its insides built only while it is open - they shift no node after it.
        return Kept.scope(key, () -> details(key, caption, openLines, this::showForeignMenu, inside));
    }

    /**
     * A card placed by itself in the page's column: its own height again. row() stretches each of its cards to the tallest, and a
     * kept card that stood in a row (the Overview's month card with the river off) keeps that stretch when the river puts it in a
     * column of its own, where a page built new has none (UX22).
     */
    static <R extends Region> R alone(R card) {
        if (card.getMaxHeight() != Region.USE_COMPUTED_SIZE) card.setMaxHeight(Region.USE_COMPUTED_SIZE);
        return card;
    }

    /** Cards side by side in equal columns, each as tall as the tallest. */
    static GridPane row(Node... cards) {
        GridPane g = equalColumns(cards.length, TILE_GAP);
        for (int i = 0; i < cards.length; i++) {
            if (cards[i] == null) continue;
            if (cards[i] instanceof Region r) {
                GridPane.setFillHeight(r, true);
                r.setMaxHeight(Double.MAX_VALUE);
            }
            g.add(cards[i], i, 0);
        }
        return g;
    }

    /** A key's entry: a swatch and a name. */
    static HBox swatch(String colour, String name) { return keySwatch(colour, name); }

    /** A row of a key: entries with a gap, wrapping. */
    static FlowPane keyRow(Node... entries) {
        FlowPane key = Kept.flow(14, 4);
        for (Node n : entries) if (n != null) key.getChildren().add(n);
        return key;
    }

    /** A stretch of a segment bar with its tooltip. */
    static Segment seg(double amount, String colour, String tip) {
        return new Segment(amount, colour, false, null, null, tip, null);
    }

    /** A sector by its key, or null. */
    Sector sector(String key) { return ui.game.getSectors().byKey(key); }

    /** One business's books, on its Operations page (Sectors › it). */
    void openSector(String key) {
        Sector s = sector(key);
        if (s != null) ui.sectorScreen.openSectorBooks(s, SectorScreen.SECTOR_PAGES[0]);
    }

    /** A door to one business: a pill in the business violet with its icon. */
    HBox sectorDoor(String words, String key) {
        return doorPill(words, Icons.ofSector(sector(key)), Palette.BUSINESS, () -> openSector(key));
    }

    /* =====================================================================
       THE OVERVIEW (0.7.35; the landing's four rows until then; redrawn in UX22, mockup 14 of study UX19C)

       How does the city stand against the world this month? First the
       verdict: the three gauges a shock is judged on - import cover, what
       backs the money that can leave, how far the rate has run from parity -
       in a row, the card red when two are. Then four figures (sold, bought,
       the month, the $); the month across the edge, the current account as
       steps on its own scale and the capital that paid for it as a line, with
       what each holds of the other beside it; what we trade as bars, bought
       left and sold right on one scale; and four doors for the pages behind
       it (six tabs until UX22). The partners are docked beside the panel, a
       flag each and where the next kilo of a good would go; wide they are a
       card of the page's own column.

       WHY. The three gauges were the Overview's last section, under a
       currency card and the goods: the one reading a player needs before a
       shock came last. The month, the currency and the reserves were three
       tabs of their own for figures that are read together.
       ===================================================================== */

    /** The Overview's partners, docked beside the panel (PageDock). */
    static final String OVERVIEW_DOCK = "trade-overview";

    void overviewPage(VBox page, boolean fresh) {
        boolean narrow = ui.narrowNow();
        // Kept (KP6): each section a scope of its own, so what one draws only sometimes shifts no node of another.
        page.getChildren().add(Kept.scope("verdict", () -> verdictCard(false)));
        page.getChildren().add(Kept.scope("figures", () -> figuresFour(kpiCells(), kpiDoors(), 3, true, fresh)));
        VBox month = Kept.scope("month", this::monthHero);
        targets.put(MONTH_CARD, month);
        VBox holdings = Kept.scope("holdings", this::holdingsCard);
        targets.put(HOLDINGS, holdings);
        VBox trade = Kept.scope("trade", () -> tradeCard(OVERVIEW_GOODS, fresh, false));
        boolean dock = partners.dockShows();
        if (narrow) {
            page.getChildren().add(PanelPieces.cards(true, 1, List.of(month, holdings, trade)));
        } else {
            // Wide the partners are a card of this column, where the panel docks them (PageDock: "wide, a page draws the same cards in its own column").
            VBox who = dock ? Kept.scope("partners", () -> partners.dockCard(false)) : null;
            // The river is as wide as the page asks: its card has a row to itself, the rest follow.
            if (showRiver) {
                page.getChildren().add(alone(month));
                page.getChildren().add(row(holdings, trade));
                if (who != null) page.getChildren().add(alone(who));
            } else {
                page.getChildren().add(row(month, holdings));
                page.getChildren().add(who == null ? alone(trade) : row(trade, who));
            }
        }
        page.getChildren().add(Kept.scope("doors", this::doorsRow));
        if (narrow) {
            // The partners docked beside the panel (UX22); the statement is the wide page's, a line and a door here.
            if (ui.frame != null) {
                if (dock) ui.frame.dock.show(OVERVIEW_DOCK, List.of(() -> partners.dockCard(true)));
                else ui.frame.dock.hide();
            }
            page.getChildren().add(Kept.scope("ledger", () -> openWide("Balance of payments", "month:ledger")));
        } else {
            VBox statement = fold("month:ledger", "Balance of payments", () -> ledger());
            targets.put(STATEMENT_CARD, statement);
            page.getChildren().add(statement);
        }
    }

    /** The statement of the month, on the wide page with its fold open (the door "The month"): the panel's press widens the page first. */
    void openStatement() {
        openLines.add("month:ledger");
        if (ui.narrowNow() && ui.frame != null) ui.frame.widen(true);
        open(OVERVIEW, STATEMENT_CARD);
    }

    /** What the verdict says, worked out without drawing it (pure: the probe reads it): its headline, its colour (null: none), its tag, and how many of the three gauges are red. */
    record Verdict(String head, String tone, String tag, int red) { }

    /**
     * THE VERDICT (pure): the three gauges a shock is judged on, each at the colour it already had - red under THIN_COVER, red under
     * PANIC_BACKING, red past PARITY_FAR - and the card red when two are. A gauge that does not apply (nothing bought, nothing parked,
     * a rate held fixed) is not counted. On the vault page (`vault`) the headline is the cover's, where there are imports to cover.
     */
    Verdict verdict(boolean vault) {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        Gauge cover = cover(), backing = backing(), parity = parity();
        int red = 0, amber = 0;
        for (Gauge g : List.of(cover, backing, parity)) {
            if (g.muted()) continue;
            if (Palette.BAD.equals(g.chipTone())) red++;
            else if (Palette.WARN.equals(g.chipTone())) amber++;
        }
        String head;
        if (vault && fx.monthlyImports() > 0) head = "The vault would pay for " + coverMonths(fx.importCover()) + " of imports";
        else if (red >= 2) head = fx.getReserves() > 0 ? "A shock would find the city thinly covered" : "A shock would find nothing behind the city";
        else if (red == 1) head = !cover.muted() && Palette.BAD.equals(cover.chipTone()) ? "Reserves cover " + coverMonths(fx.importCover()) + " of imports"
                : !backing.muted() && Palette.BAD.equals(backing.chipTone()) ? "Low deposit cover"
                : "Exchange rate far from parity";
        else if (amber > 0) head = "Limited protection against shocks";
        else head = "Resilient to shocks";
        String tone = red >= 2 ? Palette.BAD : red == 1 || amber > 0 ? Palette.WARN : null;
        String tag = red > 0 ? red + " of 3 red" : amber > 0 ? amber + " of 3 thin" : "none red";
        return new Verdict(head, tone, tag, red);
    }

    /** THE VERDICT: the headline and its tag over the three gauges in a row, each a door to the card that takes it apart. */
    private VBox verdictCard(boolean vault) {
        Verdict v = verdict(vault);
        Gauge cover = cover(), backing = backing(), parity = parity();
        String ink = v.tone() == null ? Palette.TEXT_HEAD : v.tone();
        Label title = wordsIn(v.head(), Palette.strong(Palette.SIZE_HEADING, ink));
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setMaxWidth(Double.MAX_VALUE);
        HBox top = Kept.row(Palette.GAP, title, Kept.scope("tag", () -> chip(v.tag(), v.tone() == null ? Palette.TEXT_LABEL : v.tone())),
                Kept.scope("info", () -> gaugeInfo(cover, backing, parity)));
        top.setAlignment(Pos.CENTER_LEFT);
        double thin = ForeignAccounts.THIN_COVER / COVER_SCALE, comfortable = ForeignAccounts.COMFORTABLE_COVER / COVER_SCALE;
        double w = ForeignAccounts.PARITY_WATCH / PARITY_SCALE, f = ForeignAccounts.PARITY_FAR / PARITY_SCALE;
        GridPane trio = equalColumns(3, Palette.GAP);
        trio.add(Kept.scope("cover", () -> gaugeColumn("IMPORT COVER", COVER_LIMITS, cover, new double[] {thin, comfortable, 1},
                new String[] {Palette.BAD, Palette.WARN, Palette.GOOD}, COVER_INFO, () -> open(VAULT, COVER))), 0, 0);
        trio.add(Kept.scope("backing", () -> gaugeColumn("FOREIGN DEPOSIT COVER", BACKING_LIMIT, backing, new double[] {CapitalFlows.PANIC_BACKING / 2, .5, 1},
                new String[] {Palette.BAD, Palette.WARN, Palette.GOOD}, BACKING_INFO, () -> open(VAULT, LEAVE))), 1, 0);
        trio.add(Kept.scope("parity", () -> gaugeColumn("FROM PARITY", PARITY_LIMITS, parity, new double[] {w, f, 1},
                new String[] {Palette.TEXT_SPENT, Palette.WARN, Palette.BAD}, PARITY_INFO, () -> open(VAULT, RATE_CARD))), 2, 0);
        VBox c = Kept.column(10, top, trio);
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle(BankScreen.actionStyle(v.tone() == null ? Palette.MONEY : v.tone()));
        return c;
    }

    /** The bands' thresholds and the city's position, on hover and on click. */
    private Node gaugeInfo(Gauge cover, Gauge backing, Gauge parity) {
        String text = String.format("Import cover%s\nThresholds %.0f and %.0f months\n\n"
                        + "Foreign deposit cover%s\nRun risk below %.0f%%\n\nFrom parity%s\nThresholds %.0f%% and %.0f%%",
                cover.status(), ForeignAccounts.THIN_COVER, ForeignAccounts.COMFORTABLE_COVER,
                backing.status(), CapitalFlows.PANIC_BACKING * 100,
                parity.status(), ForeignAccounts.PARITY_WATCH * 100, ForeignAccounts.PARITY_FAR * 100);
        Node info = infoButton(text, true);
        Kept.tip(info, text, 300);
        return info;
    }

    /** Each gauge keeps its reading, warning, thresholds and the city's mark on the band. */
    private VBox gaugeColumn(String name, String limits, Gauge g, double[] edges, String[] tones, String info, Runnable go) {
        String ink = g.muted() ? Palette.TEXT_SPENT : g.chipTone() == null || Palette.TEXT_MUTED.equals(g.chipTone()) ? Palette.TEXT_HEAD : g.chipTone();
        Label k = wordsIn(g.heading(name, limits), Palette.words(Palette.SIZE_CAPTION, g.warning() ? ink : Palette.TEXT_LABEL));
        Label v = wordsIn(g.reading(), BuildScreen.figureAt(Palette.SIZE_HEADING + 2, ink));
        Node bar = bandTrack(g.at(), edges, tones, null, 0, 8, g.muted());
        VBox col = Kept.column(4, k, v, bar);
        col.setMinWidth(0);
        col.setMaxWidth(Double.MAX_VALUE);
        Kept.tip(col, info, 300);
        Kept.give(col.cursorProperty(), javafx.scene.Cursor.HAND);
        Kept.give(col.onMouseClickedProperty(), e -> go.run());
        return col;
    }

    /** The four doors that replace the six tabs: the month's statement, what we trade, the partners, the vault and the $, each with its headline and the exchange rate where relevant. */
    private Node doorsRow() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        int goods = goodRows(ui.game.getTradeByGood()).size();
        PartnersView.Table table = PartnersView.table(ui.game, PartnersView.Span.MONTH);
        int nations = table == null ? 0 : table.rows().size();
        boolean buying = fx.monthlyImports() > 0;
        GridPane grid = equalColumns(4, Palette.GAP);
        grid.add(Kept.scope("month", () -> doorTile(Icons.REPORTS, "The month", fx.isMonthCounted() ? signedD(fx.balance()) : "–", Palette.TEXT_HEAD,
                null, this::openStatement)), 0, 0);
        grid.add(Kept.scope("goods", () -> doorTile(Icons.LORRY, GOODS, goods + (goods == 1 ? " good" : " goods"), Palette.TEXT_HEAD,
                null, () -> open(GOODS))), 1, 0);
        grid.add(Kept.scope("partners", () -> doorTile(Icons.FLAG, PARTNERS, nations + (nations == 1 ? " nation" : " nations"), Palette.TEXT_HEAD,
                null, () -> open(PARTNERS))), 2, 0);
        grid.add(Kept.scope("vault", () -> doorTile(Icons.VAULT, "The vault", usd(mr().shownUsd(fx.getReservesUsd())),
                buying ? coverTone(ForeignAccounts.coverLevel(fx.importCover())) : Palette.TEXT_HEAD, null, () -> open(VAULT))), 3, 0);
        return grid;
    }

    /** One door: its icon and name, its headline and any exchange rate; each wraps, none is cut. */
    private VBox doorTile(String svg, String name, String headline, String tone, String line, Runnable go) {
        Label nm = wordsIn(name, Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        HBox top = Kept.row(6, icon(svg, Palette.MONEY, 14), nm);
        top.setAlignment(Pos.TOP_LEFT);
        Label fig = wordsIn(headline, BuildScreen.figureAt(Palette.SIZE_SECTION, tone));
        VBox c = line == null ? doorCard(go, top, fig)
                : doorCard(go, top, fig, wordsIn(line, Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL)));
        c.setSpacing(3);
        c.setMinWidth(0);
        GridPane.setFillHeight(c, true);
        c.setMaxHeight(Double.MAX_VALUE);
        return c;
    }

    /* ------------------------------ what we trade, as bars ------------------------------ */

    /**
     * One row of the goods or the businesses, worked out without drawing it
     * (pure: the probe reads them): its icon, its name, what it bought and
     * sold abroad, its net, its tooltip, and the good or the sector key it
     * opens (one is null; both null for the households' row by business).
     */
    record GoodRow(String icon, String name, double bought, double sold, double net, String tip,
                   Good good, String sector) { }

    /**
     * Every good that crossed the edge this month, largest side first (the
     * spec's D6: a good with nothing either way is not a row), then what was
     * bought abroad with no good behind it, by the sector that bought it,
     * and since FC2 what was sold abroad with none, by the sector that sold
     * it - the builders' spare points worked abroad (pure). The railway's fuel and the households' were such rows until
     * fuel was a good (0.7.62); they are FUEL's buyers now - the households
     * PETROL's and the railway DIESEL's since 0.7.76, and since 0.7.83 the
     * grocers PETROL's for the drivers and the vans DIESEL's (a save from
     * before keeps the households' month it struck).
     */
    List<GoodRow> goodRows(Sectors.TradeByGood t) {
        List<Sectors.GoodTrade> goods = new ArrayList<>(t.goods().values());
        goods.removeIf(g -> !(g.sold() > 0) && !(g.bought() > 0));
        goods.sort((a, b) -> Double.compare(Math.max(b.sold(), b.bought()), Math.max(a.sold(), a.bought())));
        List<GoodRow> out = new ArrayList<>();
        for (Sectors.GoodTrade g : goods) {
            out.add(new GoodRow(Icons.ofGood(g.good()), g.good().label(), g.bought(), g.sold(), g.net(),
                    goodTip(g), g.good(), null));
        }
        for (Map.Entry<String, Double> e : t.services().entrySet()) {
            if (!(e.getValue() > 0)) continue;
            out.add(new GoodRow(Icons.ofSector(sector(e.getKey())), "Bought abroad by " + who(e.getKey()),
                    e.getValue(), 0, -e.getValue(),
                    "Bought abroad by " + who(e.getKey()) + "\n" + dFull(e.getValue())
                            + "\nAn import with no good behind it.", null, hasPage(e.getKey()) ? e.getKey() : null));
        }
        for (Map.Entry<String, Double> e : t.servicesSold().entrySet()) {
            if (!(e.getValue() > 0)) continue;
            out.add(new GoodRow(Icons.ofSector(sector(e.getKey())), "Exports · " + who(e.getKey()),
                    0, e.getValue(), e.getValue(),
                    "Exports · " + who(e.getKey()) + "\n" + dFull(e.getValue())
                            + "\nAn export with no good behind it.", null, hasPage(e.getKey()) ? e.getKey() : null));
        }
        return out;
    }

    /** A good's tooltip: what crossed each way, and who. */
    String goodTip(Sectors.GoodTrade g) {
        StringBuilder s = new StringBuilder(g.good().label());
        if (g.sold() > 0) s.append("\nsold abroad ").append(dFull(g.sold())).append(" - ").append(whoWords(g.sellers()));
        if (g.bought() > 0) s.append("\nbought abroad ").append(dFull(g.bought())).append(" - ").append(whoWords(g.buyers()));
        s.append("\nClick: who, and what the world pays and charges.");
        return s.toString();
    }

    /** "Automotive D$288.4M, Manufacturing D$37.0M" - by sector, largest first. */
    String whoWords(Map<String, Double> who) {
        List<Map.Entry<String, Double>> rows = new ArrayList<>(who.entrySet());
        rows.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        StringBuilder s = new StringBuilder();
        for (Map.Entry<String, Double> e : rows) {
            if (s.length() > 0) s.append(", ");
            s.append(who(e.getKey())).append(' ').append(d(e.getValue()));
        }
        return s.toString();
    }

    /** A buyer's or seller's name in words: a sector's key, "the households", since 0.7.85 "the city's reserve" (Sectors.CITY: its crude), and since PW1 "the power plants" (Sectors.UTILITY: their coal and upkeep). */
    static String who(String key) {
        return Sectors.HOUSEHOLDS.equals(key) ? "the households" : Sectors.CITY.equals(key) ? "the city's reserve"
                : Sectors.UTILITY.equals(key) ? "the power plants" : key;
    }

    /** ...and whether it has a sector's page to open: not the households, not the city (0.7.85), not the power plants (PW1). */
    static boolean hasPage(String key) {
        return !Sectors.HOUSEHOLDS.equals(key) && !Sectors.CITY.equals(key) && !Sectors.UTILITY.equals(key);
    }

    /**
     * A row a business (pure, the spec's D19): every sector that sold or
     * bought abroad this month, off its statement's exports and imports, and
     * the households' cars when they bought any - and their fuel (0.7.49), on
     * the same row, so the rows add up to what the city bought.
     */
    List<GoodRow> businessRows(Sectors.TradeByGood t) {
        List<GoodRow> out = new ArrayList<>();
        for (Sector s : ui.game.getSectors().all()) {
            Sector.Statement st = s.statement();
            if (!(st.exports > 0) && !(st.imports > 0)) continue;
            out.add(new GoodRow(Icons.ofSector(s), s.key(), st.imports, st.exports, Double.NaN,
                    s.key() + "\nsold abroad " + dFull(st.exports) + "\nbought abroad " + dFull(st.imports)
                            + "\nClick: its books.", null, s.key()));
        }
        double householdFuel = t.householdFuel();
        if (t.householdCars() > 0 || householdFuel > 0) {
            out.add(new GoodRow(Icons.POPULATION, "The households", t.householdCars() + householdFuel, 0, Double.NaN,
                    "Households\nImports " + (t.householdCars() > 0 ? dFull(t.householdCars()) + " of cars" : "")
                            + (t.householdCars() > 0 && householdFuel > 0 ? " and " : "")
                            + (householdFuel > 0 ? dFull(householdFuel) + " of petrol" : ""), null, null));
        }
        out.sort((a, b) -> Double.compare(Math.max(b.sold(), b.bought()), Math.max(a.sold(), a.bought())));
        return out;
    }

    /** The rows as mirrored bars, each a click: a good's popover, a business's books. */
    MirrorRows mirror(List<GoodRow> rows, String leftHead, String rightHead, boolean nets, boolean toPage) {
        List<Mirror> m = new ArrayList<>();
        for (GoodRow r : rows) {
            java.util.function.Consumer<Node> go;
            if (r.good() != null) {
                Good g = r.good();
                go = toPage ? anchor -> { popGood = g; byBusiness = false; open(GOODS); }
                        : anchor -> openPopover(anchor, goodPopover(g));
            } else if (r.sector() != null) {
                String key = r.sector();
                go = anchor -> openSector(key);
            } else {
                go = null;
            }
            m.add(new Mirror(r.icon(), r.name(), r.bought(), r.sold(),
                    r.bought() > 0 ? d(r.bought()) : null, r.sold() > 0 ? d(r.sold()) : null,
                    nets && Double.isFinite(r.net()) ? signedD(r.net()) : null, r.tip(), go));
        }
        // UX12: in the panel the names have 140 px and the net column, where there is one, 70: the bars and their figures keep the rest of the 498.
        boolean narrow = ui.narrowNow();
        return mirrorRows(m, 0, Palette.BUSINESS_DARK, Palette.BUSINESS, leftHead, rightHead,
                narrow ? PANEL_NAMES : toPage ? 168 : 220, nets ? (narrow ? PANEL_NET : 110) : 0);
    }

    /**
     * WHAT WE TRADE, as a card: the goods as mirrored bars, the first `shown`
     * of them, the rest folded into one line; on the Overview a door to What
     * we trade (a row there opens What we trade with its popover).
     */
    VBox tradeCard(int shown, boolean fresh, boolean page) {
        boolean narrow = ui.narrowNow();
        ForeignAccounts fx = ui.game.getForeignAccounts();
        Sectors.TradeByGood t = ui.game.getTradeByGood();
        List<GoodRow> all = goodRows(t);
        String hint = fx.isMonthCounted() ? "Monthly · Imports left, exports right"
                : "Saved month · Imports left, exports right";
        // Made as a door (KP2b) unless it is the page's own and has nothing to show.
        // UX12: in the panel the title is alone on its line with its (i); the side heads over the bars say which side is which.
        Node head = narrow ? cardHead(Icons.LORRY, Palette.BUSINESS, "WHAT WE TRADE", TRADE_INFO, null)
                : cardHead(Icons.LORRY, Palette.BUSINESS, "WHAT WE TRADE", TRADE_INFO, quiet(hint));
        VBox c = page && all.isEmpty() ? card(head) : doorCard(() -> open(GOODS), head);
        if (narrow && !fx.isMonthCounted()) c.getChildren().add(Kept.scope("hint", () -> muted(hint)));
        if (all.isEmpty()) {
            c.getChildren().add(Kept.scope("nothing", () -> emptyTrade(fx.isMonthCounted())));
            return c;
        }
        List<GoodRow> top = all.subList(0, Math.min(shown, all.size()));
        MirrorRows bars = Kept.scope("bars", () -> mirror(top, "BOUGHT ABROAD " + d(t.bought()), "SOLD ABROAD " + d(t.sold()), false, true));
        // The bars grow out of their axis on the month's first draw (fresh: UserInterface.countsUp() held); any other draw stands them at rest.
        if (fresh && fx.isMonthCounted()) bars.grow(GROW_MILLIS);
        else bars.stand();
        c.getChildren().add(bars);
        if (all.size() > shown) {
            double sold = 0, bought = 0;
            for (GoodRow r : all.subList(shown, all.size())) {
                sold += r.sold();
                bought += r.bought();
            }
            int goods = all.size() - shown;
            String more = "+" + goods + " more good" + (goods == 1 ? "" : "s")
                    + " · " + d(sold) + " sold · " + d(bought) + " bought";
            c.getChildren().add(Kept.scope("more", () -> door(more, Palette.ACCENT, () -> open(GOODS))));
        }
        return c;
    }

    /** The names' and the net column's widths in the panel's mirrored bars (UX12). */
    static final double PANEL_NAMES = 140, PANEL_NET = 70;

    /** WHAT WE TRADE's (i). */
    static final String TRADE_INFO = "Imports and exports from company accounts. Includes services.";

    /** Empty goods and services rows say nothing about the financial account. */
    static Label emptyTrade(boolean counted) {
        return words(counted ? "No imports or exports" : "No imports or exports recorded yet", Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
    }

    /** The empty month's whole (the spec's M2). */
    static final String NOTHING_CROSSED = "No trade, borrowing or repayments abroad this month.";

    /**
     * A good's popover (the spec's section 3): who sold it and who bought it,
     * by sector; what the world pays for one and charges to bring one in,
     * the market's own prices (GoodsMarket.exportPrice(), importPrice() -
     * the railway's freight in them, B5); the same in US$ at today's rate;
     * and a door to the business that sold most of it (or bought most).
     */
    Node goodPopover(Good good) {
        Sectors.GoodTrade g = ui.game.getTradeByGood().goods().get(good);
        ForeignAccounts fx = ui.game.getForeignAccounts();
        GoodsMarket market = ui.game.getMarkets().get(good);
        VBox box = Kept.column(6);
        Label title = Kept.label(good.label());
        title.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        box.getChildren().add(title);
        String main = null;
        if (g != null && g.sold() > 0) {
            box.getChildren().add(cardLine("sold abroad", d(g.sold()), null));
            for (Map.Entry<String, Double> e : sorted(g.sellers())) box.getChildren().add(cardLine("   by " + who(e.getKey()), d(e.getValue()), Palette.TEXT_LABEL));
            String firstSeller = sorted(g.sellers()).get(0).getKey();
            if (hasPage(firstSeller)) main = firstSeller;
        }
        if (g != null && g.bought() > 0) {
            box.getChildren().add(cardLine("bought abroad", d(g.bought()), null));
            for (Map.Entry<String, Double> e : sorted(g.buyers())) {
                box.getChildren().add(cardLine("   by " + who(e.getKey()), d(e.getValue()), Palette.TEXT_LABEL));
            }
            if (main == null) {
                String first = sorted(g.buyers()).get(0).getKey();
                if (hasPage(first)) main = first;
            }
        }
        if (market != null) {
            String a = " a" + (good.unit().matches("^[aeiou].*") ? "n " : " ") + good.unit();
            double pays = market.exportPrice(), charges = market.importPrice();
            if (Double.isFinite(pays)) {
                box.getChildren().add(cardLine("Export price", unitD(pays) + a, null));
                box.getChildren().add(cardLine(" · Current rate", marked(Currency.FOREIGN_SYMBOL, unitPrice(mr().shownUsd(fx.toUsd(pays)))), Palette.TEXT_LABEL));
            }
            if (Double.isFinite(charges)) {
                box.getChildren().add(cardLine("Import price", unitD(charges) + a, null));
                box.getChildren().add(cardLine(" · Current rate", marked(Currency.FOREIGN_SYMBOL, unitPrice(mr().shownUsd(fx.toUsd(charges)))), Palette.TEXT_LABEL));
            }
            if (!fx.isMonthCounted()) box.getChildren().add(muted(FREIGHT_AFTER_LOAD));
        }
        // ...and petrol at the pump (0.7.83, batch O6): what the grocers' forecourts charge the drivers on it.
        if (good == Good.PETROL) {
            ham.citybuildersim.sectors.Retail grocers = ui.game.getSectors().retail();
            double pump = grocers.pumpPriceToday(ui.game);
            if (pump > 0) {
                box.getChildren().add(cardLine("at the pump today", unitD(pump) + " a litre", null));
                box.getChildren().add(muted(PUMP_WORDS));
            }
        }
        if (main != null) box.getChildren().add(sectorDoor(main, main));
        box.setPrefWidth(POPOVER_WIDTH);
        return box;
    }

    /** Who, largest first. */
    static List<Map.Entry<String, Double>> sorted(Map<String, Double> who) {
        List<Map.Entry<String, Double>> rows = new ArrayList<>(who.entrySet());
        rows.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return rows;
    }

    /** Petrol's popover, under the pump price (0.7.83): where it comes from - the fuel duty on the sign since 0.7.103. */
    static final String PUMP_WORDS = String.format("Local petrol first, imports next. Pump markup %.0f%% plus sales tax and fuel duty.",
            ham.citybuildersim.sectors.Retail.PUMP_MARGIN * 100);

    /** The prices before a month is counted - a city just founded, or loaded from a save before 0.7.46 (the spec's B14; a newer save carries the month's trade the freight is struck on, A1). */
    static final String FREIGHT_AFTER_LOAD = "Rail freight pending until month end. Prices may change.";

    /**
     * How the D$ is held, in one muted line, when it is not Lean (XR2; pure):
     * "Held at a peg of D$1.300", "In a band of D$1.261-D$1.339", "Floating
     * freely". Null under Lean, so the card is exactly as it was.
     */
    String regimeLine() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        return switch (fx.getRegime()) {
            case LEAN -> null;
            case FLOAT -> "Floating freely";
            case BAND -> "In a band of " + Money.write(fxRate(mr().shownLocalPerUsd(fx.bandStrongEdge()))) + "-" + Money.write(fxRate(mr().shownLocalPerUsd(fx.bandWeakEdge())));
            // The peg kept in another money than the US$ (WN4b): the D$ per US$ it holds this month, and the peg itself in its own money.
            case PEG -> "Pegged at " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getPegRate())))
                    + (fx.getPegAnchor() == 0 ? "" : " per " + Currency.FOREIGN_SYMBOL + " this month, " + Money.write(fxRate(mr().shownLocalPer(fx.getPegAnchorCode(), fx.getPegPerAnchor())))
                            + " per " + PolicyScreen.anchorMark(fx.getPegAnchor()));
            // Gold (GD3) is a band at the gold points: the rate held between them, around the centre the mint price makes against gold's price.
            case GOLD -> "On gold at " + Money.write(fxRate(fx.getMintPrice())) + " an ounce, held at the gold points of " + Money.write(fxRate(mr().shownLocalPerUsd(fx.goldStrongEdge())))
                    + "-" + Money.write(fxRate(mr().shownLocalPerUsd(fx.goldWeakEdge())));
        };
    }

    /** THE CURRENCY's (i): the unit, and parity (the spec's Q1, Q3). */
    static final String RATE_INFO = "Local currency per US dollar. A rise makes imports dearer and raises export receipts.";

    /** The real 2015 US$'s (i) (D29): the game has two US dollars, and this is the one the nations' output is counted in. */
    static final String REAL_USD_INFO = "Cost of a 2015 US dollar at constant purchasing power.";

    /** THE RATE's line for the D$ the goods are struck at (AN2): what the traded goods are priced at, and how it follows the rate (AN1's PASS_THROUGH). */
    static final String STRUCK_INFO = String.format("Goods and materials close 1/%.0f of the exchange rate gap monthly, half in about %.0f months. Reserves, debt and land use the current rate.",
            1 / EconomyManager.PASS_THROUGH, Math.log(.5) / Math.log(1 - EconomyManager.PASS_THROUGH));

    /** The real effective rate's (i) (D29). */
    static final String REAL_EFFECTIVE_INFO = "Real exchange rate weighted by last year's trade. Founding 100. Above 100 means dearer exports, below 100 cheaper.";

    /** How many partners the line under the real effective rate names before it says how many more there are (WN5b). */
    static final int WEIGHS_NAMED = 4;

    /**
     * The line under the real effective rate (WN5b): "Weighs Germany 50% · Japan 25% · United States 25%", the WEIGHS_NAMED largest shares in whole
     * percents, most weight first and a tie by nation number, then " · 12 more" for the partners past them; where the rate weighs no partner, "Weighs
     * the US$ alone: no nation's trade to weigh yet", or "...: this world has no nations' moneys" where it has none (no world file). The figures are
     * the getter's (Game.realEffectivePartners()); this only orders and words them.
     */
    static String weighsWords(List<RealDollar.Weighed> weighed, Nations nations, boolean moneys) {
        if (weighed.isEmpty()) return "Weighs the " + Currency.FOREIGN_SYMBOL + " alone: " + (moneys ? "no nation's trade to weigh yet" : "this world has no nations' moneys");
        List<RealDollar.Weighed> order = new ArrayList<>(weighed);
        order.sort((a, b) -> a.share() != b.share() ? Double.compare(b.share(), a.share()) : Integer.compare(a.nation(), b.nation()));
        StringBuilder words = new StringBuilder("Weighs ");
        for (int i = 0; i < Math.min(WEIGHS_NAMED, order.size()); i++) {
            long percent = Math.round(100 * order.get(i).share());
            words.append(i > 0 ? " · " : "").append(nations.name(order.get(i).nation())).append(' ').append(percent < 1 ? "<1" : String.valueOf(percent)).append('%');
        }
        if (order.size() > WEIGHS_NAMED) words.append(" · ").append(order.size() - WEIGHS_NAMED).append(" more");
        return words.toString();
    }

    /**
     * The rate and parity on a chart: History's fxRate in the money blue and
     * fxParity (recorded since 0.7.35; since XR1 the basket with rent held to a
     * third) in its light step, and on the big one fxFair (recorded since XR1),
     * the fair level, dashed in the same light step. The big one -
     * with its legend, its ranges, the currency's crises on the episode lane
     * and the CURRENCY decisions as flags, the founding month's on its
     * first month (ChartModel.onAxis(), 0.7.38) - on The currency; a small
     * one, without them (handed neither: a small TimeChart draws no
     * episodes, and flags only when handed them), on the Overview.
     */
    TimeChart rateChart(HistorySave h, ChartModel window, boolean main, double width, double height) {
        List<TimeChart.Line> lines = new ArrayList<>(List.of(
                new TimeChart.Line("fxRate", "the rate", Palette.MONEY, 0, scaled(h.aligned("fxRate"), mr().usdUnit()),
                        v -> HistoryScreen.plotScale("rate", v), v -> perUsd(v), ""),
                new TimeChart.Line("fxParity", "parity (rent held to a third)", Palette.MONEY_LIGHT, 0, scaled(h.aligned("fxParity"), mr().usdUnit()),
                        v -> HistoryScreen.plotScale("rate", v), v -> perUsd(v), "")));
        // The fair level, dashed, on the big chart only: the Overview's small one keeps the rate and parity (XR1).
        if (main) {
            lines.add(new TimeChart.Line("fxFair", "the fair level", Palette.MONEY_LIGHT, 0, scaled(h.aligned("fxFair"), mr().usdUnit()),
                    v -> HistoryScreen.plotScale("rate", v), v -> perUsd(v), "").asDashed());
        }
        // Kept (KP6), as City History's and the Bank's are: made once in its scope, told its data and its size at every draw. The big
        // chart is on the tab's own window and legend (rateWindow, rateHidden); the small one on a window of its own, made with it
        // (`window` null), since a small TimeChart does not pan.
        TimeChart chart = TimeChart.kept(main ? "trade:rate" : "trade:rate:small", ui.historyScreen, window, main ? rateHidden : null, main);
        List<YearBook.Episode> crises = new ArrayList<>();
        if (main) for (YearBook.Episode e : ChartModel.episodes(h)) if ("currency".equals(e.kind())) crises.add(e);
        chart.setData(h.getMonth(), lines, HistoryScreen.axisFor("rate"), null, false, false, null, List.of(),
                crises, main && !h.getMonth().isEmpty()
                        ? ChartModel.onAxis(ChartModel.flags(ui.game.getDecisions(), DecisionLog.CURRENCY), h.getMonth().get(0))
                        : List.of(),
                "no months recorded yet");
        chart.setSize(width, height);
        if (main) chart.withoutFullScreen();
        return chart;
    }

    /* ------------------------------ the three gauges ------------------------------ */

    /**
     * One gauge's words, worked out without drawing it (pure: the probe
     * reads them): its reading, its chip and the chip's colour (null: none),
     * where its mark sits (0 to 1), and whether the reading does not apply.
     */
    record Gauge(String reading, String chip, String chipTone, double at, boolean muted) {
        String status() { return chip == null ? "" : " · " + chip; }
        boolean warning() { return !muted && (Palette.BAD.equals(chipTone) || Palette.WARN.equals(chipTone)); }
        String heading(String name, String limits) { return name + (warning() ? status() : "") + "\n" + limits; }
    }

    /** The thresholds on each shock card, in the order of the coloured bands. */
    static final String COVER_LIMITS = String.format("Limits %.0f, %.0f months", ForeignAccounts.THIN_COVER, ForeignAccounts.COMFORTABLE_COVER);
    static final String BACKING_LIMIT = String.format("Run risk <%.0f%%", CapitalFlows.PANIC_BACKING * 100);
    static final String PARITY_LIMITS = String.format("Limits %.0f%%, %.0f%%", ForeignAccounts.PARITY_WATCH * 100, ForeignAccounts.PARITY_FAR * 100);

    /** Import cover on 0 to 12 months: red under THIN_COVER "crisis pricing", amber under COMFORTABLE_COVER "thin", green "comfortable" (pure). */
    Gauge cover() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        if (!(fx.monthlyImports() > 0)) return new Gauge("No imports", null, null, 0, true);
        double months = fx.importCover();
        int level = ForeignAccounts.coverLevel(months);
        return new Gauge(coverMonths(months), level == 2 ? "crisis pricing" : level == 1 ? "thin" : "comfortable",
                level == 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.GOOD,
                Math.min(1, months / COVER_SCALE), false);
    }

    /** The cover gauge's scale: twice the comfortable line, a year of imports. */
    static final double COVER_SCALE = ForeignAccounts.COMFORTABLE_COVER * 2;

    /** What backs the money that can leave, on 0 to 200%: red under PANIC_BACKING "a run likely", amber under 100% "thin", green "covered" (pure). */
    Gauge backing() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        CapitalFlows hot = ui.game.getCapitalFlows();
        if (!(hot.getStock() > 0)) return new Gauge("No deposits", null, null, 0, true);
        double backing = fx.getReserves() / hot.getStock();
        return new Gauge(backing >= 5 ? "over 500%" : String.format("%.0f%%", backing * 100),
                backing < CapitalFlows.PANIC_BACKING ? "a run likely" : backing < 1 ? "thin" : "covered",
                backing < CapitalFlows.PANIC_BACKING ? Palette.BAD : backing < 1 ? Palette.WARN : Palette.GOOD,
                Math.min(1, backing / 2), false);
    }

    /** How far the rate has run from parity, either side, on 0 to 1.5 times PARITY_FAR: "near" plain, "far" amber past PARITY_WATCH, "very far" red past PARITY_FAR (D8; pure). */
    Gauge parity() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        if (fx.isPinned()) return new Gauge("held fixed", "pinned", Palette.TEXT_MUTED, 0, true);
        double dev = fx.deviationFromParity();
        int level = ForeignAccounts.parityLevel(dev);
        return new Gauge(share1(Math.abs(dev)) + (dev > 0 ? " weaker" : dev < 0 ? " stronger" : ""),
                level == 2 ? "very far" : level == 1 ? "far" : "near",
                level == 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.TEXT_MUTED,
                Math.min(1, Math.abs(dev) / PARITY_SCALE), false);
    }

    /** The parity gauge's scale either side: half as far again as PARITY_FAR, so the red band shows. */
    static final double PARITY_SCALE = ForeignAccounts.PARITY_FAR * 1.5;

    /** The gauges' (i)s: what each one measures (the cover sentence, the spec's C1; the others the landing's notes). */
    static final String COVER_INFO = String.format("Months of imports covered by reserves. Maximum protection at %.0f months, crisis pricing below %.0f.",
            ForeignAccounts.COMFORTABLE_COVER, ForeignAccounts.THIN_COVER);
    /** ...the backing gauge's: the vault against the money that can leave, and where a run becomes likely. */
    static final String BACKING_INFO = String.format("Reserves against withdrawable foreign deposits. Run risk below %.0f%%.",
            CapitalFlows.PANIC_BACKING * 100);
    /** ...and the parity gauge's: the one parity rule's two lines, and where else they are read. */
    static final String PARITY_INFO = String.format("Distance from equal purchasing power. Amber above %.0f%%, red above %.0f%%.",
            ForeignAccounts.PARITY_WATCH * 100, ForeignAccounts.PARITY_FAR * 100);

    /* =====================================================================
       THE MONTH (0.7.35; "The picture" and "The two accounts" until then)

       Did more come in than went out, and through which account? A
       waterfall from what the city sold abroad to the month's balance:
       sold, bought, the trade balance, the income from abroad, the current
       account, capital in and out, the month - the two accounts as the
       totals between them, which a river cannot show. The river is one
       toggle away (the spec's D2), because it is the one picture of
       conservation: every dollar that came in went somewhere. Under it,
       what the city holds abroad and what the world holds here - the
       stocks the flows add up to. The statement is under "details".
       ===================================================================== */

    /** The walk worked out without drawing it (pure: the probe reads it): its steps, and the steps at nothing named in a line. */
    record Walk(List<Step> steps, List<String> nothing) { }

    /** Under half a dollar is nothing: a step that small is named, not drawn. */
    static final double NOTHING = .0005;

    /**
     * THE MONTH'S STEPS (pure): sold abroad up, bought abroad down, the
     * trade balance; the income from abroad, net - up in the money blue when
     * the city received more than it paid, down in its darker step when it
     * paid more (the spec's B2 and B3: the river dropped it, the ledger
     * called it paid whichever way it went); the current account; capital
     * in and out in the light step; and the month. Totals are the model's
     * own figures drawn from zero, in the spent grey.
     */
    Walk monthWalk() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        Sectors.TradeByGood t = ui.game.getTradeByGood();
        BondMarket market = ui.game.getBondMarket();
        List<Step> steps = new ArrayList<>();
        List<String> nothing = new ArrayList<>();
        step(steps, nothing, "sold abroad", fx.getExports(), Palette.BUSINESS,
                "Sold abroad\n" + dFull(fx.getExports()) + topGoods(t, true));
        step(steps, nothing, "bought abroad", -fx.tradeImports(), Palette.BUSINESS_DARK,
                "Bought abroad\n" + dFull(fx.tradeImports()) + topGoods(t, false));
        steps.add(Step.total("trade balance", fx.tradeBalance(), Palette.TEXT_SPENT)
                .tip("The trade balance\n" + signedFull(fx.tradeBalance()) + "\nwhat it sold abroad less what it bought"));
        double income = -fx.getForeignInterest();
        step(steps, nothing, incomeName(income), income, income >= 0 ? Palette.MONEY : Palette.MONEY_DARK,
                incomeName(income) + "\n" + signedFull(income) + "\n" + INCOME_INFO);
        steps.add(Step.total("current account", fx.currentAccount(), Palette.TEXT_SPENT)
                .tip("The current account\n" + signedFull(fx.currentAccount()) + "\n" + CURRENT_INFO));
        step(steps, nothing, "capital in", fx.getFinancialIn(), Palette.MONEY_LIGHT,
                "Capital in\n" + dFull(fx.getFinancialIn()) + "\nForeign loans, deposits and bond purchases (" + dFull(market.getWorldPurchases()) + " this month)");
        step(steps, nothing, "capital out", -fx.getFinancialOut(), Palette.MONEY_LIGHT,
                "Capital out\n" + dFull(fx.getFinancialOut()) + "\nRepayments, withdrawals, investment abroad and bond sales (" + dFull(market.getWorldSales()) + " this month)");
        steps.add(Step.total("the month", fx.balance(), Palette.TEXT_SPENT)
                .tip("The month's balance\n" + signedFull(fx.balance()) + "\n" + (fx.balance() >= 0 ? SURPLUS_INFO : DEFICIT_INFO)));
        return new Walk(steps, nothing);
    }

    /** A plain step, or its name in the line of nothing when it is under NOTHING. */
    static void step(List<Step> steps, List<String> nothing, String name, double amount, String colour, String tip) {
        if (!(Math.abs(amount) >= Money.foldAt(NOTHING))) { nothing.add(name); return; }
        steps.add(Step.of(name, amount, colour).tip(tip));
    }

    /** The income line's name follows its sign (B3): received, or paid. */
    static String incomeName(double received) {
        return received >= 0 ? "income from abroad, net" : "interest and dividends abroad";
    }

    /** "+D$1,234,567" or "−D$…", every digit. */
    String signedFull(double thousands) {
        String shown = moneyFull(Math.abs(thousands));
        if (Money.isZero(shown)) return shown;
        return (thousands < 0 ? "−" : "+") + shown;
    }

    /** The two goods that moved most one way, for a tooltip and the river's note (the spec's B8: the words were static and untrue). */
    String topGoods(Sectors.TradeByGood t, boolean sold) {
        // UX24: the goods named by TradeRiver, which the river's notes read too.
        String top = TradeRiver.topGoods(t, sold);
        return top.isEmpty() ? "" : "\nmostly " + top;
    }

    /** The current account's note (the spec's A1). */
    static final String CURRENT_INFO = "Trade balance plus net investment income.";

    /** The financial account's note (A2). */
    static final String FINANCIAL_INFO = "Foreign borrowing and deposits are capital inflows.";

    /** The income line's note (B3). */
    static final String INCOME_INFO = "Interest and dividends received less payments abroad.";

    /** The month's closing words (the spec's D17). */
    static final String SURPLUS_INFO = "Net inflow from abroad";
    /** ...and a deficit month's. */
    static final String DEFICIT_INFO = "Net outflow abroad";

    /**
     * THE MONTH ACROSS THE EDGE: the two accounts as chips at the right, the
     * toggle "steps · river", the picture, the month in one sentence, and the
     * treasury's hand and the claims written off as chips when there were
     * any. Before a month is counted (a founding, or an older save's load), one line says so.
     */
    VBox monthHero() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        boolean narrow = ui.narrowNow();
        FlowPane toggle = Kept.scope("toggle", () -> chipStrip(new String[] {"Steps", "Flow"}, showRiver ? "Flow" : "Steps",
                Palette.SIZE_LABEL, pick -> {
                    showRiver = "Flow".equals(pick);
                    // UX24: the river fits on open.
                    if (showRiver) riverCamera.fit();
                    showForeignMenu();
                }));
        toggle.setAlignment(Pos.CENTER_LEFT);
        // UX12: the title is alone on its line; under it the two chips, then the toggle. UX22: so in the wide page too, where the card is half of a row.
        VBox c = card(cardHead(Icons.COIN, Palette.MONEY, "BALANCE OF PAYMENTS", MONTH_INFO, null));
        if (fx.isMonthCounted()) {
            c.getChildren().add(Kept.scope("accounts", () -> chips(
                    chipInfo("current account " + signedD(fx.currentAccount()), Palette.TEXT_LABEL, CURRENT_INFO),
                    chipInfo("financial account " + signedD(fx.financialAccount()), Palette.TEXT_LABEL, FINANCIAL_INFO))));
            c.getChildren().add(toggle);
        }
        if (!fx.isMonthCounted()) {
            c.getChildren().add(Kept.scope("not counted", () -> said("Pending until month end · Includes pre-0.7.46 saves", NOT_SAVED_INFO)));
            return c;
        }
        // Kept (KP6): the steps and the river are scopes of their own, so the toggle shifts no node of the page.
        if (showRiver) {
            Sankey r = TradeRiver.of(fx, ui.game.getTradeByGood(), ui.game.getDenomination().getUnit());
            if (r.empty()) {
                c.getChildren().add(Kept.scope("nothing crossed", () -> said("No transactions abroad", NOTHING_CROSSED)));
                return c;
            }
            c.getChildren().add(Kept.scope("river", () -> river(r, narrow)));
        } else {
            Walk w = monthWalk();
            c.getChildren().add(Kept.scope("steps", () -> monthSteps(fx)));
            if (!w.nothing().isEmpty()) {
                c.getChildren().add(Kept.scope("nothing", () -> muted("Under " + unitD(Money.foldAt(NOTHING)) + " · " + String.join(" · ", w.nothing()))));
            }
            c.getChildren().add(Kept.scope("capital", () -> capitalLine(fx)));
        }
        if (showRiver) {
            double balance = fx.balance();
            c.getChildren().add(Kept.scope("balance", () -> said("Net flow " + signedD(balance),
                    balance >= 0 ? SURPLUS_INFO : DEFICIT_INFO)));
        }
        List<Node> hand = new ArrayList<>();
        if (fx.getBoughtThisMonth() > 0) {
            hand.add(Kept.scope("bought", () -> chipInfo("the treasury bought " + d(fx.getBoughtThisMonth()) + " of foreign money", Palette.MONEY, HAND_INFO)));
        }
        if (fx.getSoldThisMonth() > 0) {
            hand.add(Kept.scope("sold", () -> chipInfo("the treasury sold " + d(fx.getSoldThisMonth()) + " of foreign money", Palette.MONEY, HAND_INFO)));
        }
        if (Math.abs(fx.valuationChange()) > Money.foldAt(.005)) {
            hand.add(Kept.scope("written off", () -> chipInfo(valuationChip(fx.valuationChange(), d(Math.abs(fx.valuationChange()))), Palette.TEXT_LABEL, valuationInfo(fx.valuationChange(), d(Math.abs(fx.valuationChange()))))));
        }
        if (!hand.isEmpty()) c.getChildren().add(Kept.scope("hand", () -> chips(hand.toArray(new Node[0]))));
        return c;
    }

    /**
     * THE MONTH, as steps (UX22, mockup 14): the current account on one scale from the axis - sold abroad up, bought abroad down, the
     * income from abroad, then the current account itself, a column from the axis in the spent grey - every figure the model's own,
     * as monthWalk() has them. A step under NOTHING is named in the line of nothing under it, not drawn. The figure's column is as
     * wide as its widest figure: a month at the world's scale is written in full and never cut.
     */
    private Node monthSteps(ForeignAccounts fx) {
        double sold = fx.getExports(), bought = fx.tradeImports(), income = -fx.getForeignInterest(), current = fx.currentAccount();
        double afterSold = sold, afterBought = fx.tradeBalance();
        double lo = Math.min(0, Math.min(afterSold, Math.min(afterBought, current))), hi = Math.max(0, Math.max(afterSold, Math.max(afterBought, current)));
        double zero = -lo, span = hi - lo > 0 ? hi - lo : 1;
        List<Pieces.ScaleRow> rows = new ArrayList<>();
        int widest = 0;
        double[][] steps = {{0, afterSold, sold}, {afterSold, afterBought, -bought}, {afterBought, current, income}};
        String[] names = {"sold abroad", "bought abroad", incomeName(income)};
        String[] colours = {Palette.BUSINESS, Palette.BUSINESS_DARK, income >= 0 ? Palette.MONEY : Palette.MONEY_DARK};
        for (int i = 0; i < steps.length; i++) {
            if (!(Math.abs(steps[i][2]) >= Money.foldAt(NOTHING))) continue;
            String shown = signedD(steps[i][2]);
            widest = Math.max(widest, shown.length());
            rows.add(Pieces.ScaleRow.of(names[i], shown, List.of(Pieces.Run.of(zero + Math.min(steps[i][0], steps[i][1]), Math.abs(steps[i][1] - steps[i][0]), colours[i])
                    .tip(names[i] + "\n" + signedFull(steps[i][2])))));
        }
        String total = signedD(current);
        widest = Math.max(widest, total.length());
        rows.add(Pieces.ScaleRow.of("current account", total, List.of(Pieces.Run.of(zero + Math.min(0, current), Math.abs(current), Palette.TEXT_SPENT)
                .tip("The current account\n" + signedFull(current) + "\n" + CURRENT_INFO))).strong());
        double names_ = ui.narrowNow() ? 118 : 190;
        return scaleRows(rows, span, List.of(new Pieces.Rule(zero, Palette.TEXT_MUTED, false, null, null, null)), names_, widest * 8 + 14, 12);
    }

    /** The capital that paid for the current account, in a line: what came in, what went out, and the month's balance at the right. */
    private Node capitalLine(ForeignAccounts fx) {
        Label said = wordsIn("Capital in " + signedD(fx.getFinancialIn()) + " · Out " + signedD(-fx.getFinancialOut()), Palette.words(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        said.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(said, Priority.ALWAYS);
        Label month = figure("Net flow " + signedD(fx.balance()), Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
        HBox row = Kept.row(Palette.GAP, said, month);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 6 0 0 0; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 1 0 0 0;");
        return row;
    }

    /** The hero's (i). */
    static final String MONTH_INFO = "Monthly flows by account. The outlined band shows the balance.";

    /** Why a city reads nothing yet (the spec's B1): founded, or loaded from a save before 0.7.46, which did not carry the month's flows (D4, built as A2). */
    static final String NOT_SAVED_INFO = "Monthly trade, income and financing. Pre-0.7.46 saves resume at month end.";

    /** The treasury's hand (the spec's A6). */
    static final String HAND_INFO = "Currency swaps change reserves without affecting net income.";

    /** The valuation change (M5, A4; D15: a chip, not an alert). */
    static final String VALUATION_INFO = "Foreign creditors wrote off %s this month. No cash income.";

    /**
     * ...and the valuation that goes against the city (LF1c): a short closed for nothing leaves its buyers with a claim on the world gone, the world
     * let off, so a month's valuation can net under nothing. The words said a gain only ("improves what the city owes the world").
     */
    static final String VALUATION_LOSS_INFO = "Foreign claims lost this month %s. No cash payment.";

    /** The chip for the month's valuation change, by its sign: claims written off in the city's favour, or lost against it. */
    static String valuationChip(double change, String shown) {
        return (change >= 0 ? "claims written off " : "claims lost abroad ") + shown;
    }

    /** The sentence behind that chip. */
    static String valuationInfo(double change, String shown) {
        return String.format(change >= 0 ? VALUATION_INFO : VALUATION_LOSS_INFO, shown);
    }

    /** The note under the statement's "Claims written off" line, by the sign of the month's valuation change. */
    static String valuationNote(double change) {
        return change >= 0 ? "Creditors' losses reduce liabilities without adding income."
                : "Losses on foreign claims reduce assets without a payment.";
    }

    /** The chip for what has been written off since founding, by its sign: forgiven or settled in the city's favour, or net against it. */
    static String forgivenChip(double forgiven, String shown) {
        return (forgiven > 0 ? "forgiven or settled " : "written off against the city ") + shown;
    }

    /** The sentence behind that chip. */
    static String forgivenInfo(double forgiven) {
        return forgiven > 0
                ? "Net claims forgiven since founding, including bank failures and defaults."
                : "Net losses on foreign claims since founding, after debt relief.";
    }

    /* ------------------------------ the river ------------------------------ */

    /**
     * Where the river is looked at from (UX24): the view's, never the model's - kept while the game runs, never saved, so the
     * clock's redraw keeps the zoom and the place, and back to fit when the player picks the river.
     */
    final SankeyPane.Camera riverCamera = new SankeyPane.Camera();

    /**
     * THE RIVER (the Trade tab's since 0.6.x; on the one drawer since UX24): TradeRiver's Sankey, in three stages - what came
     * in, THE MONTH, what went out - drawn by ui.SankeyPane at the panel's width or Wide's, a band of goods a door to What we
     * trade. Its bands are worked out in TradeRiver, pure, and held by SankeyCheck; nothing here adds or takes away.
     */
    VBox river(Sankey r, boolean narrow) {
        double w = narrow ? SankeyPane.PANEL : SankeyPane.WIDE;
        SankeyPane pane = SankeyPane.of(r, w, SankeyPane.TALL, door -> {
            if (TradeRiver.GOODS_DOOR.equals(door)) open(GOODS);
        }, riverCamera.on("river"));
        VBox box = Kept.column(4, pane, noteLine("Width by value", RIVER_INFO, w));
        box.setMaxWidth(w);
        return box;
    }

    /** The river's foot (the spec's section 4: one line, the rest in the (i), no colour named). */
    static final String RIVER_INFO = "Outlined balance · Surplus right, deficit left. Drag to pan, double-click to zoom.";

    /** How long a tooltip waits before it shows when the code names no delay: JavaFX's own default, a second (what Tooltip.install gave the river's bars). */
    static final double DEFAULT_TIP_MILLIS = 1000;

    /* ------------------------------ what is held where ------------------------------ */

    /**
     * WHAT THE CITY HOLDS ABROAD · WHAT THE WORLD HOLDS HERE: two bars on one
     * scale - abroad, the businesses' paper, the households' and the vault;
     * here, the city's shares in the world's hands, the businesses' bonds it
     * holds, the money parked in the bank and the city's dollar paper - each
     * part with its local and its dollar figure in the key under them.
     * Stocks, saved, so they read the same just after a load.
     */
    VBox holdingsCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        OutwardInvestment firms = ui.game.getOutwardInvestment();
        HouseholdBalance savers = ui.game.getHouseholdBalance();
        double shares = ui.game.getSharesHeldAbroad();
        double bonds = ui.game.getBondMarket().faceHeldByWorld();
        double parked = ui.game.getCapitalFlows().getStock();
        double owed = fx.getForeignDebt(), wholesale = ui.game.getBank().getForeignWholesale();
        double abroad = ui.game.getHeldAbroad(), here = ui.game.getHeldHereByTheWorld();
        String sand = Palette.CATEGORIES[4];
        List<Segment> top = List.of(
                seg(firms.totalLocalValue(), Palette.BUSINESS, "the businesses' paper abroad\n" + dFull(firms.totalLocalValue())),
                seg(savers.totalAbroadValue(), Palette.PEOPLE, "the households' paper abroad\n" + dFull(savers.totalAbroadValue())),
                seg(fx.getReserves(), Palette.MONEY, "the vault\n" + dFull(fx.getReserves())));
        List<Segment> under = List.of(
                seg(shares, Palette.BUSINESS_LIGHT, "Local shares held abroad\n" + dFull(shares)),
                seg(bonds, Palette.BUSINESS_DARK, "the businesses' bonds the world holds, at face\n" + dFull(bonds)),
                seg(parked, sand, FOREIGN_DEPOSITS + "\n" + dFull(parked)),
                seg(owed, Palette.MONEY_DARK, CITY_DEBT + "\n" + dFull(owed)),
                seg(wholesale, Palette.RAMP_REST, WHOLESALE_DEBT + "\n" + dFull(wholesale)));
        double scale = Math.max(abroad, here);
        VBox c = card(cardHead(Icons.TRADE, Palette.MONEY, "FOREIGN ASSETS AND LIABILITIES",
                HOLDINGS_INFO, null));
        if (!(scale > 0)) {
            c.getChildren().add(Kept.scope("nothing held", () -> line("No foreign assets or liabilities", null)));
            return c;
        }
        boolean narrow = ui.narrowNow();
        // UX12: in the panel the words by the bars have 150 px and the key is a line each, those at nothing left out.
        c.getChildren().add(Kept.scope("bars", () -> balanceBars("Held abroad " + d(abroad), top, null,
                "Foreign liabilities " + d(here), under, null, scale, narrow ? 150 : 200, narrow ? 14 : 18)));
        if (narrow) {
            VBox lines = Kept.column(4);
            keyIf(lines, firms.totalLocalValue(), Palette.BUSINESS, "Business securities", d(firms.totalLocalValue()) + " · " + usd(mr().shownUsd(firms.totalUsd())));
            keyIf(lines, savers.totalAbroadValue(), Palette.PEOPLE, "Household securities", d(savers.totalAbroadValue()) + " · " + usd(mr().shownUsd(savers.totalAbroadUsd())));
            keyIf(lines, fx.getReserves(), Palette.MONEY, "the vault", d(fx.getReserves()) + " · " + usd(mr().shownUsd(fx.getReservesUsd())));
            keyIf(lines, shares, Palette.BUSINESS_LIGHT, "the city's shares", d(shares));
            keyIf(lines, bonds, Palette.BUSINESS_DARK, "Corporate bonds", d(bonds));
            keyIf(lines, wholesale, Palette.RAMP_REST, WHOLESALE_DEBT, d(wholesale));
            keyIf(lines, parked, sand, FOREIGN_DEPOSITS, d(parked));
            keyIf(lines, owed, Palette.MONEY_DARK, CITY_DEBT, d(owed) + " · " + usd(mr().shownUsd(fx.getForeignDebtUsd())));
            c.getChildren().add(lines);
            return c;
        }
        GridPane key = equalColumns(2, TILE_GAP);
        VBox left = Kept.column(4,
                keyLine(Palette.BUSINESS, "Business securities", d(firms.totalLocalValue()) + " · " + usd(mr().shownUsd(firms.totalUsd()))),
                keyLine(Palette.PEOPLE, "Household securities", d(savers.totalAbroadValue()) + " · " + usd(mr().shownUsd(savers.totalAbroadUsd()))),
                keyLine(Palette.MONEY, "the vault", d(fx.getReserves()) + " · " + usd(mr().shownUsd(fx.getReservesUsd()))));
        VBox right = Kept.column(4,
                keyLine(Palette.BUSINESS_LIGHT, "the city's shares", d(shares)),
                keyLine(Palette.BUSINESS_DARK, "Corporate bonds", d(bonds)),
                keyLine(Palette.RAMP_REST, WHOLESALE_DEBT, d(wholesale)),
                keyLine(sand, FOREIGN_DEPOSITS, d(parked)),
                keyLine(Palette.MONEY_DARK, CITY_DEBT, d(owed) + " · " + usd(mr().shownUsd(fx.getForeignDebtUsd()))));
        key.add(left, 0, 0);
        key.add(right, 1, 0);
        c.getChildren().add(key);
        return c;
    }

    /** A key line in the panel (UX12), where there is anything to say: a scope keyed by its name, so a part that comes or goes shifts no other. */
    private static void keyIf(VBox into, double amount, String colour, String name, String figures) {
        if (amount > 0) into.getChildren().add(Kept.scope("key:" + name, () -> keyLine(colour, name, figures)));
    }

    /** A key's row: its swatch, its name, and its figures at the right. */
    static HBox keyLine(String colour, String name, String figures) {
        // Kept (KP6): a scope of its own, so the swatch that takes the row's room is always a key line's.
        return Kept.scope("keyLine", () -> {
            HBox sw = swatch(colour, name);
            HBox.setHgrow(sw, Priority.ALWAYS);
            sw.setMaxWidth(Double.MAX_VALUE);
            HBox row = Kept.row(Palette.GAP, sw, figure(figures, Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /** The holdings' (i) (the spec's A5). */
    static final String HOLDINGS_INFO = "Foreign holdings at current rates. Savings follow the higher return here or abroad.";

    /* ------------------------------ the statement, under details ------------------------------ */

    /**
     * THE BALANCE OF PAYMENTS, as the statement it was (the old "The two
     * accounts" page, verbatim but for these: the income line's label
     * follows its sign, and the current account's note counts that line
     * either way (B3); every line is plain - sold, bought, capital out
     * and what is held abroad were green and amber whatever they said (B7);
     * a negative is written with a true minus; and before a month is
     * counted, a line says so).
     */
    VBox ledger() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        VBox column = column();
        if (!fx.isMonthCounted()) column.getChildren().add(statementNote("Flows pending until month end"));
        column.getChildren().add(statementHead("The current account"));
        column.getChildren().add(statementLine("Sold abroad", signedTight(fx.getExports(), false), Palette.TEXT_HEAD));
        column.getChildren().add(statementLine("Bought abroad", signedTight(fx.tradeImports(), true), Palette.TEXT_HEAD));
        column.getChildren().add(statementTotal("TRADE BALANCE", signedTight(fx.tradeBalance(), false), Palette.TEXT_HEAD));
        column.getChildren().add(statementLine(fx.getForeignInterest() > 0
                        ? "Net interest and dividends paid abroad" : "Net interest and dividends received",
                signedTight(fx.getForeignInterest(), true), Palette.TEXT_HEAD));
        column.getChildren().add(statementTotal("CURRENT ACCOUNT", signedTight(fx.currentAccount(), false), Palette.TEXT_HEAD));
        column.getChildren().add(statementNote(CURRENT_INFO));

        column.getChildren().add(statementHead("The financial account"));
        column.getChildren().add(statementLine("Capital in", signedTight(fx.getFinancialIn(), false), Palette.TEXT_HEAD));
        column.getChildren().add(statementLine("Capital out", signedTight(fx.getFinancialOut(), true), Palette.TEXT_HEAD));
        column.getChildren().add(statementTotal("FINANCIAL ACCOUNT", signedTight(fx.financialAccount(), false), Palette.TEXT_HEAD));
        column.getChildren().add(statementNote(FINANCIAL_INFO));

        // The businesses' bonds and the world (0.7.12): what it paid for them
        // arrives as capital above, what they pay it leaves as income, and what
        // a default took off them is below the line with the claims written off.
        BondMarket market = ui.game.getBondMarket();
        if (market.faceHeldByWorld() > 0 || market.getWorldPurchases() > 0 || market.getWorldSales() > 0
                || market.getCouponsAbroad() > 0) {
            column.getChildren().add(statementHead("The world and the businesses' bonds"));
            column.getChildren().add(statementLine("It bought them, this month",
                    signedTight(market.getWorldPurchases(), false), Palette.TEXT_HEAD));
            column.getChildren().add(statementLine("...and sold them", signedTight(market.getWorldSales(), true), Palette.TEXT_HEAD));
            column.getChildren().add(statementLine("Their coupons, paid abroad",
                    signedTight(market.getCouponsAbroad(), true), Palette.TEXT_HEAD));
            if (market.getPrincipalAbroad() > 0) {
                column.getChildren().add(statementLine("...and their face, repaid abroad",
                        signedTight(market.getPrincipalAbroad(), true), Palette.TEXT_HEAD));
            }
            if (market.getWorldWrittenOff() > 0) {
                column.getChildren().add(statementLine("...and what defaults took off them, which it lost",
                        money(market.getWorldWrittenOff()), Palette.TEXT_MUTED));
            }
            column.getChildren().add(statementLine("What it holds of them",
                    money(market.faceHeldByWorld()) + " of face", Palette.TEXT_HEAD));
            column.getChildren().add(foreignBondOrders());
        }

        column.getChildren().add(statementHead("The two together"));
        column.getChildren().add(statementTotal("THE MONTH'S BALANCE", signedTight(fx.balance(), false), Palette.TEXT_HEAD));
        if (Math.abs(fx.valuationChange()) > Money.foldAt(.005)) {
            column.getChildren().add(statementLine("Claims written off", signedTight(fx.valuationChange(), false),
                    Palette.TEXT_MUTED));
            column.getChildren().add(statementNote(valuationNote(fx.valuationChange())));
        }

        OutwardInvestment sectorsAbroad = ui.game.getOutwardInvestment();
        HouseholdBalance savers = ui.game.getHouseholdBalance();
        double sharesAbroad = ui.game.getSharesHeldAbroad();
        if (sectorsAbroad.totalUsd() > 0 || savers.totalAbroadUsd() > 0 || sharesAbroad > 0) {
            column.getChildren().add(statementHead("Foreign assets and liabilities"));
            column.getChildren().add(statementLine("Businesses' foreign securities",
                    money(sectorsAbroad.totalLocalValue()) + " (" + usd(mr().shownUsd(sectorsAbroad.totalUsd())) + ")", Palette.TEXT_HEAD));
            column.getChildren().add(statementLine("Households' foreign securities",
                    money(savers.totalAbroadValue()) + " (" + usd(mr().shownUsd(savers.totalAbroadUsd())) + ")", Palette.TEXT_HEAD));
            column.getChildren().add(statementLine("Local shares held abroad",
                    "−" + money(sharesAbroad), Palette.TEXT_HEAD));
            column.getChildren().add(statementNote(
                    "Savings move abroad when yields beat local deposits and return when the bank pays more."));
        }

        if (fx.getBoughtThisMonth() > 0 || fx.getSoldThisMonth() > 0) {
            column.getChildren().add(statementHead("...and what the treasury did about it"));
            if (fx.getBoughtThisMonth() > 0) {
                column.getChildren().add(statementLine("Bought foreign money", money(fx.getBoughtThisMonth()), Palette.TEXT_HEAD));
            }
            if (fx.getSoldThisMonth() > 0) {
                column.getChildren().add(statementLine("Sold foreign money", money(fx.getSoldThisMonth()), Palette.TEXT_HEAD));
            }
            column.getChildren().add(statementNote(
                    "Currency swaps affect reserves, outside the balance of payments."));
        }
        return column;
    }

    /** BondMarket.postWorld submits orders for part of the gap to the target, with no guarantee of a trade. */
    static Label foreignBondOrders() {
        return statementNote("Foreign investors bid below target holdings and offer to sell any excess. Their target is zero during a run"
                + " or when yields after expected losses do not exceed the world rate plus the country risk premium.");
    }

    /* =====================================================================
       WHAT WE TRADE (0.7.35; "In and out" and "Since founding" until then)

       What does the city sell abroad, and what does it buy? Every good
       that crossed the edge as mirrored bars - bought to the left, sold to
       the right, the net at the end - or every business (the spec's D19),
       off the businesses' own books, which are saved: a city just loaded
       shows the month it was saved in. A good's click opens who sold and
       who bought it, and what the world pays and charges for one. Under
       them, the last ten years and the record since founding; then the
       band in legs (FR4: the gap between what the world pays and charges,
       split into the world's margin, the long haul and the city leg); then the
       world's prices in one line, and the market's price of every good
       under "details" - read off the markets, the railway's freight in them
       (B5: the old table worked them out and missed it).
       ===================================================================== */

    void goodsPage(VBox page, boolean fresh) {
        // UX22 (mockup 19): the goods by partner lead, the month's river beside them in the wide page and under them in the panel.
        VBox byPartner = Kept.scope("by partner", this::byPartnerCard), across = Kept.scope("month across", this::monthAcrossCard);
        if (ui.narrowNow()) {
            page.getChildren().add(PanelPieces.cards(true, 1, List.of(byPartner, across)));
        } else {
            HBox beside = Kept.row(TILE_GAP, byPartner, across);
            beside.setAlignment(Pos.TOP_LEFT);
            page.getChildren().add(beside);
        }
        // Kept (KP6): each section a scope of its own.
        VBox hero = Kept.scope("hero", () -> goodsHero(fresh));
        targets.put(GOODS_CARD, hero);
        page.getChildren().add(hero);
        VBox ten = Kept.scope("ten years", this::tenYearsCard), since = Kept.scope("since founding", this::sinceFoundingCard);
        // UX12: the two cards are one under the other in the panel.
        page.getChildren().add(ui.narrowNow() ? PanelPieces.cards(true, 1, List.of(ten, since)) : row(ten, since));
        page.getChildren().add(Kept.scope("band", this::bandInLegsCard));
        page.getChildren().add(Kept.scope("prices", this::worldPrices));
    }

    /** The hero: the head with the toggle and its three figures, the bars, and the rest folded. */
    VBox goodsHero(boolean fresh) {
        boolean narrow = ui.narrowNow();
        ForeignAccounts fx = ui.game.getForeignAccounts();
        Sectors.TradeByGood t = ui.game.getTradeByGood();
        FlowPane toggle = Kept.scope("toggle", () -> chipStrip(new String[] {"by good", "by business"},
                byBusiness ? "by business" : "by good", Palette.SIZE_LABEL, pick -> {
                    byBusiness = "by business".equals(pick);
                    showForeignMenu();
                }));
        toggle.setAlignment(narrow ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        String title = fx.isMonthCounted() ? "MONTHLY TRADE" : "TRADE · SAVED MONTH";
        VBox c;
        if (narrow) {
            // UX12: the title is alone on its line, the toggle under it; sold and bought are the tab's figures, so the card says the balance only, and the hint is in the (i).
            c = card(cardHead(Icons.LORRY, Palette.BUSINESS, title, TRADE_INFO + "\n\n" + goodsHint(), null), toggle);
            c.getChildren().add(Kept.scope("balance", () -> muted("trade balance " + signedD(t.balance()))));
        } else {
            c = card(cardHead(Icons.LORRY, Palette.BUSINESS, title, TRADE_INFO, toggle));
            c.getChildren().add(Kept.scope("sold and bought", () -> figure("sold " + d(t.sold()) + " · bought " + d(t.bought())
                    + " · balance " + signedD(t.balance()), Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD)));
        }
        if (!fx.isMonthCounted()) {
            c.getChildren().add(Kept.scope("saved books", () -> noteLine("Saved company accounts · Balance of payments pending until month end.", NOT_SAVED_INFO + " Household imports resume next month (cars, plus petrol in 0.7.49–0.7.82).", narrow ? PanelPieces.CARD_WIDE : 1100)));
        }
        List<GoodRow> rows = byBusiness ? businessRows(t) : goodRows(t);
        if (rows.isEmpty()) {
            c.getChildren().add(Kept.scope("nothing crossed", () -> emptyTrade(fx.isMonthCounted())));
            return c;
        }
        boolean all = openLines.contains("goods:all");
        List<GoodRow> shown = all || rows.size() <= PAGE_GOODS + 1 ? rows : rows.subList(0, PAGE_GOODS);
        // Kept (KP6): the bars of a good and of a business are scopes of their own, so the toggle shifts no node of the page.
        MirrorRows bars = Kept.scope(byBusiness ? "businesses" : "goods", () -> mirror(shown, "BOUGHT ABROAD", "SOLD ABROAD", !byBusiness, false));
        // The bars grow on the month's first draw (fresh: UserInterface.countsUp() held); any other draw stands them at rest.
        if (fresh && fx.isMonthCounted()) bars.grow(GROW_MILLIS);
        else bars.stand();
        for (int i = 0; i < shown.size(); i++) {
            if (shown.get(i).good() != null) targets.put("#good:" + shown.get(i).good().name(), bars.row(i));
        }
        c.getChildren().add(bars);
        if (shown.size() < rows.size()) {
            int more = rows.size() - shown.size();
            c.getChildren().add(Kept.scope("more", () -> door("+" + more + " more", Palette.ACCENT, () -> {
                openLines.add("goods:all");
                showForeignMenu();
            })));
        } else if (all && rows.size() > PAGE_GOODS + 1) {
            c.getChildren().add(Kept.scope("fewer", () -> door("the first " + PAGE_GOODS + " only", Palette.ACCENT, () -> {
                openLines.remove("goods:all");
                showForeignMenu();
            })));
        }
        if (!narrow) c.getChildren().add(Kept.scope("hint", () -> muted(goodsHint())));
        return c;
    }

    private String goodsHint() {
        return byBusiness ? "a row a business: tap one for its books"
                : "By value";
    }

    /* ----- the goods by partner, and the month beside them (UX22, mockup 19) ----- */

    /**
     * The goods-by-partner Sankey draws the month rather than the year while this key is in openLines (the fold keys' own home, so a redraw on the
     * clock and the page's leaving and coming back keep it); the year is the default, as the mockup has it.
     */
    static final String GOODS_MONTH = "goods:month";

    /** The goods-by-partner Sankey's width in the wide page (mockup 19's 742 px), and its least height: five columns of labels need room. */
    static final double PARTNERS_WIDE = 742, PARTNERS_TALL = 470;

    /** What a card spends around the drawing it holds: its padding (12 a side) and its edge, so the river beside the goods takes what is left of the page. */
    static final double CARD_AROUND = 26;

    /** The column heads over the partners' Sankey in the panel, where its five columns stand about 50 px apart and TradeFlow.HEADS run over each other. */
    static final List<String> PANEL_HEADS = List.of("FROM", "BOUGHT", "CITY", "SOLD", "TO");

    /** What a name's label gives up out of the room its column leaves it: the halo's padding and the pane's own margin, so the name is one line and the figure under it is not cut. */
    static final double LABEL_SLACK = 12;

    /** Where the goods-by-partner Sankey is looked at from (the view's, kept while the game runs, never saved): back to fit when the span changes. */
    final SankeyPane.Camera partnerCamera = new SankeyPane.Camera();

    /** THE GOODS ACROSS THE EDGE, BY PARTNER: PartnerTrade's year (or its month) as TradeFlow's Sankey, nations to goods to the city and back out, a nation a door to Partners. */
    VBox byPartnerCard() {
        boolean narrow = ui.narrowNow();
        boolean month = openLines.contains(GOODS_MONTH);
        PartnerTrade.Snapshot snap = ui.game.getPartnerTrade();
        PartnersView.Table sums = snap == null ? null : PartnersView.table(ui.game, month ? PartnersView.Span.MONTH : PartnersView.Span.YEAR);
        FlowPane pick = Kept.scope("span", () -> chipStrip(new String[] {"Month", "This year"}, month ? "Month" : "This year", Palette.SIZE_LABEL, name -> {
            if ("Month".equals(name)) openLines.add(GOODS_MONTH); else openLines.remove(GOODS_MONTH);
            partnerCamera.fit();
            showForeignMenu();
        }));
        pick.setAlignment(narrow ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        pick.setPrefWrapLength(180);
        Label when = quiet((month ? "Latest month" : "this year, " + (sums == null ? "so far" : sums.year() + " so far")) + " · to scale");
        // UX12: in the panel the title has its line and the chip is under it.
        HBox right = narrow ? Kept.row(Palette.GAP, pick, when) : Kept.row(Palette.GAP, when, pick);
        right.setAlignment(narrow ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        VBox c = narrow ? card(cardHead(Icons.GLOBE, Palette.BUSINESS, "GOODS BY PARTNER", BY_PARTNER_INFO, null), right)
                : card(cardHead(Icons.GLOBE, Palette.BUSINESS, "GOODS BY PARTNER", BY_PARTNER_INFO, right));
        double moneyUnit = ui.game.getDenomination().getUnit();
        Sankey flow = sums == null ? null : month ? TradeFlow.byPartnerMonth(snap, moneyUnit) : TradeFlow.byPartner(snap, moneyUnit);
        if (flow == null || flow.empty()) {
            String none = sums == null ? "World market pending"
                    : month ? "No trade with nations last month" : "No trade with nations this year";
            c.getChildren().add(Kept.scope("nothing", () -> said(none, null)));
            return c;
        }
        double width = narrow ? SankeyPane.PANEL : PARTNERS_WIDE;
        Sankey drawn = shortened(flow, width);
        // Kept: the year's drawing and the month's are scopes of their own, so the chip never hands one's node to the other.
        c.getChildren().add(Kept.scope(month ? "month's sankey" : "year's sankey", () -> SankeyPane.of(drawn, width, PARTNERS_TALL, this::partnerDoor,
                partnerCamera.on(month ? "month" : "year"))));
        ForeignAccounts fx = ui.game.getForeignAccounts();
        String foot = byPartnerFoot(sums, month, fx);
        c.getChildren().add(Kept.scope(month ? "month's foot" : "year's foot", () -> muted(foot)));
        c.setMinWidth(narrow ? 0 : width + CARD_AROUND);
        c.setMaxWidth(narrow ? Double.MAX_VALUE : width + CARD_AROUND);
        return c;
    }

    /** The card's (i): what the Sankey shows and where the year's cells come from. */
    static final String BY_PARTNER_INFO = "Goods only. Band width shows value at the transaction price.";

    /**
     * The line under the drawing. The year: how many nations and how much. The month: the partners' month is held to its own sums, not to the
     * balance of payments' - the two do not foot yet (TradeFlow's javadoc, THE MONTH) - so it says both, and where the goods to the edge are.
     */
    private String byPartnerFoot(PartnersView.Table sums, boolean month, ForeignAccounts fx) {
        PartnersView.Totals t = sums.totals();
        String nationsIn = t.nationsBoughtFrom() + (t.nationsBoughtFrom() == 1 ? " nation" : " nations");
        String nationsOut = t.nationsSoldTo() + (t.nationsSoldTo() == 1 ? " nation" : " nations");
        if (!month) {
            return "Bought " + d(t.bought()) + " from " + nationsIn + ", sold " + d(t.sold()) + " to " + nationsOut + " this year · Goods only";
        }
        return "Goods · " + d(t.sold()) + " sold and " + d(t.bought()) + " bought (to " + nationsOut + ", from " + nationsIn
                + ") · Balance of payments " + d(fx.getExports()) + " sold and " + d(fx.tradeImports())
                + " bought including services · Different totals and scales";
    }

    /** A node of the goods-by-partner Sankey tapped: a nation opens Partners. */
    private void partnerDoor(String door) {
        if (TradeFlow.PARTNERS_DOOR.equals(door)) open(PARTNERS);
    }

    /**
     * The partners' Sankey with each name held to the room its label has: SankeyPane's label box is a name over a figure and two lines tall, so a
     * name that wraps cuts the figure under it. A long name is cut with an ellipsis at the room it has, the two closing bands get short names, and
     * the full name goes first in the node's tip (BankScreen.shortened does so for the sheet). In the panel the column heads are one word each. Only labels and heads change, never a key, a band or a figure.
     */
    static Sankey shortened(Sankey flow, double width) {
        Sankey.Style st = flow.style().sizedAs(width >= SankeyPane.WIDE ? Sankey.Style.WIDE : Sankey.Style.PANEL);
        Map<String, String> brief = Map.of(TradeFlow.SOLD_PAST, "Sold past bought", TradeFlow.BOUGHT_PAST, "Bought past sold");
        javafx.scene.text.Font font = Palette.Fonts.sansFont(Palette.SIZE_CAPTION);
        int last = flow.columns() - 1;
        List<Sankey.Node> nodes = new ArrayList<>();
        boolean narrow = width < PARTNERS_WIDE;
        boolean changed = narrow;
        for (Sankey.Node n : flow.nodes()) {
            double room = (n.column() == 0 || n.column() == last ? st.side() : st.labelWidth()) - LABEL_SLACK;
            String name = brief.getOrDefault(n.key(), n.label());
            if (TimeChart.textWidth(name, font) > room) {
                String cut = TimeChart.fit(name, room, font);
                if (!cut.isEmpty()) name = cut;
            }
            if (name.equals(n.label())) {
                nodes.add(n);
                continue;
            }
            changed = true;
            nodes.add(new Sankey.Node(n.key(), name, n.column(), n.tone(), n.icon(), n.door(), n.closing(), n.note() == null ? n.label() : n.label() + ": " + n.note()));
        }
        return changed ? flow.withNodes(nodes).withStyle(narrow ? flow.style().withHeads(PANEL_HEADS) : flow.style()) : flow;
    }

    /** THE MONTH ACROSS THE EDGE beside the goods: UX24's river as the Overview draws it, at the width the page leaves it wide. */
    VBox monthAcrossCard() {
        boolean narrow = ui.narrowNow();
        ForeignAccounts fx = ui.game.getForeignAccounts();
        String as = CityCalendar.format(ui.game.getMonth());
        VBox c = card(cardHead(Icons.COIN, Palette.MONEY, "BALANCE OF PAYMENTS", MONTH_INFO, narrow ? null : quiet(as)));
        if (narrow) c.getChildren().add(Kept.scope("month", () -> muted(as)));
        if (!fx.isMonthCounted()) {
            c.getChildren().add(Kept.scope("not counted", () -> said("Pending until month end · Includes pre-0.7.46 saves", NOT_SAVED_INFO)));
            return c;
        }
        Sankey r = TradeRiver.of(fx, ui.game.getTradeByGood(), ui.game.getDenomination().getUnit());
        if (r.empty()) {
            c.getChildren().add(Kept.scope("nothing crossed", () -> said("No transactions abroad", NOTHING_CROSSED)));
            return c;
        }
        // The page's own river in the panel; wide, the same river at the width the goods leave it.
        double wide = SankeyPane.WIDE - (PARTNERS_WIDE + CARD_AROUND) - TILE_GAP - CARD_AROUND;
        c.getChildren().add(Kept.scope("river", () -> narrow ? river(r, true) : riverBeside(r, wide)));
        String own = "sold " + d(fx.getExports()) + " · bought " + d(fx.tradeImports()) + " · the month " + signedD(fx.balance()) + " · Balance of payments";
        c.getChildren().add(Kept.scope("figures", () -> muted(own)));
        if (!narrow) {
            c.setMinWidth(wide + CARD_AROUND);
            c.setMaxWidth(wide + CARD_AROUND);
        }
        return c;
    }

    /** The river at a width of its own (river() draws the panel's or Wide's): the same Sankey, camera and door. */
    private VBox riverBeside(Sankey r, double w) {
        SankeyPane pane = SankeyPane.of(r, w, SankeyPane.TALL, door -> {
            if (TradeRiver.GOODS_DOOR.equals(door)) open(GOODS);
        }, riverCamera.on("river"));
        VBox box = Kept.column(4, pane, noteLine("Width by value", RIVER_INFO, w));
        box.setMaxWidth(w);
        return box;
    }

    /** THE LAST TEN YEARS: History's exports and imports abroad on one small chart, and the last twelve months in figures. */
    VBox tenYearsCard() {
        HistorySave h = ui.game.getHistorySave();
        VBox c = card(cardHead(Icons.REPORTS, Palette.BUSINESS, "THE LAST TEN YEARS", "Monthly exports and imports over ten years", null));
        if (h.months() < 2) {
            c.getChildren().add(Kept.scope("short", () -> line("Needs two months", null)));
            return c;
        }
        // Kept (KP6): made once in its scope (a small chart does not pan, so its window is its own), told its data and size at every draw.
        TimeChart chart = TimeChart.kept("trade:tenYears", ui.historyScreen, null, null, false);
        chart.setData(h.getMonth(), List.of(
                        new TimeChart.Line("exportsAbroad", "sold abroad", Palette.BUSINESS, 0, h.aligned("exportsAbroad"),
                                v -> HistoryScreen.plotScale("money", v), this::d, ""),
                        new TimeChart.Line("importsAbroad", "bought abroad", Palette.BUSINESS_DARK, 0, h.aligned("importsAbroad"),
                                v -> HistoryScreen.plotScale("money", v), this::d, "")),
                HistoryScreen.axisFor("money"), null, false, false, null, List.of(), List.of(), List.of(),
                "no months recorded yet");
        chart.setSize(ui.narrowNow() ? PanelPieces.CARD_WIDE : 560, 150);
        int n = Math.min(12, h.months());
        c.getChildren().addAll(chart, keyRow(swatch(Palette.BUSINESS, "sold abroad"), swatch(Palette.BUSINESS_DARK, "bought abroad")),
                line((n == 12 ? "the last 12 months: " : "the last " + n + " months: ")
                        + d(h.recentTotal("exportsAbroad", 12, ui.game.getMonth())) + " sold · " + d(h.recentTotal("importsAbroad", 12, ui.game.getMonth())) + " bought", null));
        return c;
    }

    /**
     * SINCE FOUNDING (pure): sold, bought, the income from abroad - its name
     * following its sign (B3: it read "paid abroad" for D$159.4B received) -
     * capital, and the whole record, the model's balanceFromFlows().
     */
    Walk recordWalk() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        List<Step> steps = new ArrayList<>();
        List<String> nothing = new ArrayList<>();
        step(steps, nothing, "sold abroad", fx.getLifetimeExports(), Palette.BUSINESS,
                "Sold abroad since founding\n" + dFull(fx.getLifetimeExports()));
        step(steps, nothing, "bought abroad", -fx.getLifetimeImports(), Palette.BUSINESS_DARK,
                "Bought abroad since founding\n" + dFull(fx.getLifetimeImports()));
        double income = -fx.getLifetimeInterest();
        step(steps, nothing, incomeName(income), income, income >= 0 ? Palette.MONEY : Palette.MONEY_DARK,
                incomeName(income) + " since founding\n" + signedFull(income));
        step(steps, nothing, "capital", fx.getLifetimeFinancial(), Palette.MONEY_LIGHT,
                "Capital, in less out, since founding\n" + signedFull(fx.getLifetimeFinancial()));
        steps.add(Step.total("the whole record", fx.balanceFromFlows(), Palette.TEXT_SPENT)
                .tip("The whole record\n" + signedFull(fx.balanceFromFlows()) + "\n" + RECORD_INFO));
        return new Walk(steps, nothing);
    }

    /** The record's sentence (the spec's H1). */
    static final String RECORD_INFO = "Cumulative trade since founding, separate from cash.";

    VBox sinceFoundingCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        VBox c = card(cardHead(Icons.COIN, Palette.BUSINESS, "SINCE FOUNDING", RECORD_INFO, null));
        Walk w = recordWalk();
        c.getChildren().add(Kept.scope("steps", () -> waterfall(w.steps(), this::signedD, 0, 170)));
        double trade = fx.getLifetimeTradeBalance();
        c.getChildren().add(chips(chip("Trade balance " + signedD(trade), Palette.TEXT_LABEL)));
        c.getChildren().add(said(trade >= 0
                        ? "Lifetime trade surplus"
                        : "Lifetime trade deficit",
                trade >= 0
                        ? "Exports exceed imports since founding."
                        : "Imports exceed exports since founding. Borrowing, reserves or currency changes covered the gap."));
        List<Node> also = new ArrayList<>();
        if (fx.getLifetimeIntervention() != 0) {
            also.add(chipInfo("Net reserve purchases " + signedD(fx.getLifetimeIntervention()), Palette.TEXT_LABEL,
                    "Treasury and central bank purchases less sales and reserve use."));
        }
        if (fx.getForgiven() != 0) {
            also.add(chipInfo(forgivenChip(fx.getForgiven(), d(Math.abs(fx.getForgiven()))), Palette.TEXT_LABEL, forgivenInfo(fx.getForgiven())));
        }
        if (fx.getRepudiated() > 0) {
            also.add(chipInfo(DEFAULTED_DEBT + " " + d(fx.getRepudiated()), Palette.BAD,
                    "Debt ratios can look better for a year after default. Foreign borrowing is barred for five years."));
        }
        if (!also.isEmpty()) c.getChildren().add(Kept.scope("also", () -> chips(also.toArray(new Node[0]))));
        return c;
    }

    /**
     * THE WORLD'S PRICES in one line (the spec's G3) and, under "details",
     * every good the world trades with the city: what it pays for one and
     * what it charges to bring one in - the market's own prices, freight in
     * them (B5) - each in D$ and in US$ at today's rate (D16), and which way
     * it crossed this month. One row a good (B6: it was 45 rows of one
     * direction each).
     */
    VBox worldPrices() {
        WorldEconomy world = ui.game.getWorldEconomy();
        VBox c = card();
        if (world != null) {
            // Where the city has the nations' moneys the dollar's prices are the US's own, on its path (WN4, D29).
            c.getChildren().add(Kept.scope("world", () -> said(String.format("%s %s founding prices · %s %.2f%% yearly",
                    world.isOnUsPath() ? "US prices" : "World prices",
                    Formats.times(world.getPriceLevel()), world.getInflation() >= 0 ? "rising" : "falling",
                    Math.abs(world.getInflation()) * 100), WORLD_INFO)));
        }
        // UX12: the table of every good's prices is the wide page's.
        if (ui.narrowNow()) c.getChildren().add(Kept.scope("prices wide", () -> openWide("World prices", "goods:prices")));
        else c.getChildren().add(fold("goods:prices", "World prices", this::priceGrid));
        return c;
    }

    /** The world prices' note (the spec's G3). */
    static final String WORLD_INFO = "A weaker currency raises import costs and export earnings in local money.";

    /** The grid under "details". */
    Node priceGrid() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        Sectors.TradeByGood t = ui.game.getTradeByGood();
        GridPane grid = grid(new double[] {150, 92, 74, 92, 74, 78}, rightAfterFirst(6));
        gridHead(grid, "", "it pays", "in US$", "it charges", "in US$", "this month");
        int line = 1;
        for (GoodsMarket m : ui.game.getMarkets().all()) {
            Good g = m.good();
            if (!g.exportable() && !g.importable()) continue;
            double pays = m.exportPrice(), charges = m.importPrice();
            Sectors.GoodTrade crossed = t.goods().get(g);
            boolean sold = crossed != null && crossed.sold() > 0, bought = crossed != null && crossed.bought() > 0;
            // Kept (KP6): a row a good, its cells in a scope keyed by the good and by which of its two US$ cells say anything - a cell
            // that had words and has none keeps the Text node's bounds of the words it had, so it is made afresh.
            String usdPays = Double.isFinite(pays) ? marked(Currency.FOREIGN_SYMBOL, unitPrice(mr().shownUsd(fx.toUsd(pays)))) : "";
            String usdCharges = Double.isFinite(charges) ? marked(Currency.FOREIGN_SYMBOL, unitPrice(mr().shownUsd(fx.toUsd(charges)))) : "";
            int row = line;
            Kept.scope("price:" + g.name() + (usdPays.isEmpty() ? "/-" : "/p") + (usdCharges.isEmpty() ? "/-" : "/c"), () -> {
                grid.add(gridCell(g.label() + " · a " + g.unit(),
                        Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, row);
                grid.add(gridCell(Double.isFinite(pays) ? unitD(pays) : "—", Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 1, row);
                grid.add(gridCell(usdPays, Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 2, row);
                grid.add(gridCell(Double.isFinite(charges) ? unitD(charges) : "—", Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 3, row);
                grid.add(gridCell(usdCharges, Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 4, row);
                grid.add(gridCell(sold && bought ? "both ways" : sold ? "sold to it" : bought ? "bought from it" : "·",
                        Palette.TEXT_LABEL, Palette.SIZE_CAPTION, true), 5, row);
            });
            line++;
        }
        VBox box = Kept.column(6, grid);
        box.getChildren().add(statementNote("Export and import prices per unit, including freight."));
        if (!fx.isMonthCounted()) box.getChildren().add(statementNote(FREIGHT_AFTER_LOAD));
        return box;
    }

    /* ----- THE BAND IN LEGS (FR4, 2026-10-20) -----

       The world's prices above carry a band: what the world pays for a good
       and what it charges to bring one in. Since FR2 and FR3 a tonne that
       crosses the edge moves in legs, each paid once and to somebody (the
       freight study's section 2), and the study asks Trade to say so (section
       6, last bullet). So this card splits the band into the world's margin,
       the long haul by mode - the world's lorries and ships, paid abroad, the
       city's railway and the quay's handling, paid at home - and the city
       leg from the gateway to the door, billed at home by Freight's trucks
       and sidings. The first bar is the month's trade in those pieces; under
       "details" each good's own gap a unit, on one scale, the share of what
       the world charges to bring one in. The legs paid abroad are hatched,
       as the Freight page hatches the world's lorries and ships. Every figure
       is TradeBand's (pure, held to the model's getters by TradeBandCheck);
       this only paints them. */

    /** The card's (i): the legs, who each is paid to, and the two readings. */
    static final String BAND_LEGS_INFO = "The spread includes the market margin, long haul and local freight.";

    /** The card's line while no good has a band: the world will not both buy and sell anything the city makes. */
    static final String NO_BAND = "No product has both a buyer and a seller";

    /** ...and while the books have no trade to weigh it by (a city just founded, or a month with nothing across the edge). */
    static final String NO_BAND_TRADE = "No trade weights last month · Individual spreads below";

    /** The colour of a leg's bar: the Freight page's mode colours where it has one, and a grey of its own for the world's margin. */
    static String legColour(TradeBand.Part part) {
        return switch (part) {
            case MARGIN -> Palette.TEXT_3;
            case WORLD_LORRY -> SectorScreen.modeColour(FreightView.Mode.WORLD_LORRY);
            case RAIL -> SectorScreen.modeColour(FreightView.Mode.RAIL);
            case SEA, PORT -> SectorScreen.modeColour(FreightView.Mode.SEA);
            case CITY_LEG -> SectorScreen.modeColour(FreightView.Mode.TRUCK);
        };
    }

    /** THE BAND IN LEGS: the month's trade in the legs as one bar with its key, and under details each good's own gap. */
    VBox bandInLegsCard() {
        TradeBand.Band band = TradeBand.of(ui.game);
        TradeBand.Whole whole = band.whole();
        VBox c = card(cardHead(Icons.LORRY, Palette.ORE, "PRICE SPREAD", BAND_LEGS_INFO, null));
        if (band.rows().isEmpty()) {
            c.getChildren().add(Kept.scope("no band", () -> muted(NO_BAND)));
            return c;
        }
        if (whole.crossed() > 0 && whole.total() > 0) {
            // Kept (KP6): the whole's picture, its key and its words are scopes of their own, since the band has none of them in a month with no trade.
            c.getChildren().add(Kept.scope("total", () -> figure(d(whole.total()) + " · " + BuildScreen.pct1(whole.shareOfTrade()) + " of the "
                    + d(whole.crossed()) + " that crossed", Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD)));
            List<String> tips = new ArrayList<>();
            for (TradeBand.Piece p : whole.pieces()) tips.add(wholeTip(whole, p));
            c.getChildren().add(Kept.scope("bar", () -> bandBar(whole.pieces(), tips, 0, true)));
            c.getChildren().add(Kept.scope("key", () -> bandKey(whole)));
            if (!ui.narrowNow()) {
                c.getChildren().add(Kept.scope("what", () -> muted("Monthly trade at current prices. Hatching marks foreign costs.")));
            }
        } else {
            c.getChildren().add(Kept.scope("no trade", () -> muted(NO_BAND_TRADE)));
        }
        if (!ui.game.getForeignAccounts().isMonthCounted()) c.getChildren().add(Kept.scope("after load", () -> muted(FREIGHT_AFTER_LOAD)));
        if (ui.narrowNow()) c.getChildren().add(Kept.scope("band wide", () -> openWide("Price spread by product", "goods:band")));
        else c.getChildren().add(fold("goods:band", "Price spread by product", () -> bandGoods(band)));
        return c;
    }

    /** A band's bar (KP6): a picture on a kept page is told its pieces by set(); anywhere else this is a new bar, as it was. */
    static BandBar bandBar(List<TradeBand.Piece> pieces, List<String> tips, double scale, boolean named) {
        BandBar bar = Kept.of(BandBar.class, BandBar::new);
        bar.set(pieces, tips, scale, named);
        return bar;
    }

    /** One leg's tooltip on the whole's bar: its name, its money, its share of the gap, and who is paid. */
    String wholeTip(TradeBand.Whole whole, TradeBand.Piece p) {
        return p.part().label() + " · " + d(p.amount()) + " · " + BuildScreen.pct1(whole.shareOfGap(p.part())) + " of the band"
                + "\n" + p.part().leg() + ": " + p.part().paidTo() + (p.part().abroad() ? " · paid abroad" : "");
    }

    /** The bar's key: a swatch a leg - hatched where it is paid abroad - with its name, its money and its share of the band. */
    FlowPane bandKey(TradeBand.Whole whole) {
        FlowPane key = Kept.flow(16, 6);
        for (TradeBand.Piece p : whole.pieces()) {
            // Kept (KP6): an item a scope keyed by its leg, which the legs that come and go leave alone.
            key.getChildren().add(Kept.scope("leg:" + p.part(), () -> {
                Label name = Kept.label(p.part().label());
                name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                HBox item = Kept.row(6, legSwatch(p.part()), name, figure(d(p.amount()), Palette.SIZE_LABEL, Palette.TEXT_HEAD),
                        muted(BuildScreen.pct1(whole.shareOfGap(p.part()))));
                item.setAlignment(Pos.CENTER_LEFT);
                Kept.tip(item, p.part().leg() + ": " + p.part().paidTo(), 200);
                return item;
            }));
        }
        return key;
    }

    /** A leg's key swatch: its colour, hatched over where the money is paid abroad (the Freight page's key). */
    static javafx.scene.layout.StackPane legSwatch(TradeBand.Part part) {
        javafx.scene.layout.StackPane swatch = Kept.stack();
        javafx.scene.shape.Rectangle fill = Kept.of(javafx.scene.shape.Rectangle.class, javafx.scene.shape.Rectangle::new);
        fill.setWidth(14);
        fill.setHeight(10);
        fill.setFill(javafx.scene.paint.Color.web(legColour(part)));
        swatch.getChildren().add(fill);
        if (part.abroad()) {
            javafx.scene.shape.Rectangle hatch = Kept.of(javafx.scene.shape.Rectangle.class, javafx.scene.shape.Rectangle::new);
            hatch.setWidth(14);
            hatch.setHeight(10);
            hatch.setFill(SectorScreen.hatch(Palette.STAGE, .6));
            swatch.getChildren().add(hatch);
        }
        return swatch;
    }

    /** Under details: a row a good - those that crossed first - its gap in legs as a share of what the world charges to bring one in, all on one scale. */
    Node bandGoods(TradeBand.Band band) {
        VBox box = Kept.column(6);
        boolean all = openLines.contains("band:all");
        List<TradeBand.Row> rows = band.rows();
        List<TradeBand.Row> shown = all || rows.size() <= PAGE_GOODS + 1 ? rows : rows.subList(0, PAGE_GOODS);
        double scale = 0;
        for (TradeBand.Row r : shown) scale = Math.max(scale, r.shareToTheDoor());
        final double barScale = scale;
        for (TradeBand.Row r : shown) {
            Good g = r.good();
            // Kept (KP6): a row a good, a scope keyed by the good, which the goods that come and go (the first twelve, or all) leave alone.
            box.getChildren().add(Kept.scope("good:" + g.name(), () -> {
                Label name = words(g.label() + " · a " + g.unit(), Palette.SIZE_CAPTION, Palette.TEXT_BODY);
                name.setMinWidth(170);
                name.setPrefWidth(170);
                name.setMaxWidth(170);
                List<TradeBand.Piece> shares = new ArrayList<>();
                List<String> tips = new ArrayList<>();
                for (TradeBand.Piece p : r.pieces()) {
                    shares.add(new TradeBand.Piece(p.part(), r.share(p.part())));
                    tips.add(g.label() + " · " + p.part().label() + " " + unitD(p.amount()) + " a " + g.unit() + " · "
                            + BuildScreen.pct1(r.share(p.part())) + " of the " + unitD(r.importPrice()) + " it costs to bring one in"
                            + "\n" + p.part().leg() + ": " + p.part().paidTo() + (p.part().abroad() ? " · paid abroad" : ""));
                }
                BandBar bar = bandBar(shares, tips, barScale, false);
                HBox.setHgrow(bar, Priority.ALWAYS);
                Label at = figure(BuildScreen.pct1(r.shareToTheDoor()) + " · " + unitD(r.toTheDoor()), Palette.SIZE_CAPTION,
                        r.crossed() > 0 ? Palette.TEXT_HEAD : Palette.TEXT_MUTED);
                at.setMinWidth(110);
                at.setAlignment(Pos.CENTER_RIGHT);
                HBox line = Kept.row(Palette.GAP, name, bar, at);
                line.setAlignment(Pos.CENTER_LEFT);
                return line;
            }));
        }
        if (shown.size() < rows.size()) {
            box.getChildren().add(Kept.scope("more", () -> door("+" + (rows.size() - shown.size()) + " more", Palette.ACCENT, () -> {
                openLines.add("band:all");
                showForeignMenu();
            })));
        } else if (all && rows.size() > PAGE_GOODS + 1) {
            box.getChildren().add(Kept.scope("fewer", () -> door("the first " + PAGE_GOODS + " only", Palette.ACCENT, () -> {
                openLines.remove("band:all");
                showForeignMenu();
            })));
        }
        box.getChildren().add(statementNote("Per unit, in local money and as a share of the import price."));
        return box;
    }

    /**
     * A band's bar: its pieces laid end to end to a scale (0 or less: their
     * sum), each in its leg's colour and hatched where the money is paid
     * abroad, each with a tooltip and, when asked, its name inside where it
     * fits - the Freight page's LegBar, for money.
     *
     * <p>A picture (KP6): made through Kept (bandBar()), told its pieces by set(). Its parts are its own, made with new (a
     * picture owns its children); set() keeps them while the bar has the pieces' legs it had and makes them afresh when
     * they change, so the common month - the figures moved, the legs the same - makes no node, and asks for a layout only
     * when a figure the layout reads moved.
     */
    static final class BandBar extends javafx.scene.layout.Pane {
        /** The bar's height, in pixels: 26, the Freight page's LegBar's. */
        static final double BAND = 26;
        private List<TradeBand.Piece> pieces = List.of();
        private double scale;
        private boolean named;
        /** What the parts were made for at the last set() (see shapeOf()), and what the layout read (see layoutKey()): null before the first. */
        private String shape, laidOut;
        private final Region track = new Region();
        private final List<javafx.scene.shape.Rectangle> blocks = new ArrayList<>(), stripes = new ArrayList<>();
        private final List<Label> labels = new ArrayList<>();

        /** The track and the bar's own size, made once in its life; the pieces come with set(). */
        BandBar() {
            track.setStyle("-fx-background-color: " + Palette.CONTROL + ";");
            getChildren().add(track);
            setMinHeight(BAND);
            setPrefHeight(BAND);
            setMaxHeight(BAND);
            setMinWidth(0);
            setPrefWidth(200);
            setMaxWidth(Double.MAX_VALUE);
        }

        /** What the bar draws now: the pieces and each one's tooltip, the scale (0 or less: their sum), and whether the legs are named inside. */
        void set(List<TradeBand.Piece> pieces, List<String> tips, double scale, boolean named) {
            this.pieces = pieces;
            this.named = named;
            double sum = 0;
            for (TradeBand.Piece p : pieces) sum += Math.max(0, p.amount());
            this.scale = scale > 0 ? scale : sum;
            String now = shapeOf();
            boolean built = !now.equals(shape);
            if (built) {
                shape = now;
                build();
            }
            for (int i = 0; i < pieces.size(); i++) {
                javafx.scene.shape.Rectangle block = blocks.get(i);
                block.setFill(javafx.scene.paint.Color.web(legColour(pieces.get(i).part())));
                tipFor(block, tips.get(i), 200);
            }
            String key = layoutKey();
            if (built || !key.equals(laidOut)) {
                laidOut = key;
                requestLayout();
            }
        }

        /** What the parts depend on: whether the legs are named inside, and which leg each piece is. */
        private String shapeOf() {
            StringBuilder s = new StringBuilder(named ? "named" : "plain");
            for (TradeBand.Piece p : pieces) s.append('|').append(p.part());
            return s.toString();
        }

        /** Every figure the layout reads, in one string: laid out again only when it differs. */
        private String layoutKey() {
            StringBuilder s = new StringBuilder().append(scale);
            for (TradeBand.Piece p : pieces) s.append('|').append(p.amount());
            return s.toString();
        }

        /** The parts made afresh, a block, a hatched stripe and (when named) a label a piece. */
        private void build() {
            blocks.clear();
            stripes.clear();
            labels.clear();
            List<javafx.scene.Node> all = new ArrayList<>();
            all.add(track);
            for (TradeBand.Piece p : pieces) {
                javafx.scene.shape.Rectangle block = new javafx.scene.shape.Rectangle();
                blocks.add(block);
                all.add(block);
                javafx.scene.shape.Rectangle stripe = new javafx.scene.shape.Rectangle();
                Kept.give(stripe.mouseTransparentProperty(), true);
                Kept.give(stripe.visibleProperty(), p.part().abroad());
                stripe.setFill(SectorScreen.hatch(Palette.STAGE, .6));
                stripes.add(stripe);
                all.add(stripe);
                Label label = new Label(p.part().label());
                Kept.give(label.mouseTransparentProperty(), true);
                Kept.give(label.visibleProperty(), false);
                label.setStyle(Palette.figure(Palette.SIZE_CAPTION, Palette.TEXT_HEAD) + " -fx-background-color: "
                        + tint(Palette.STAGE, .55) + "; -fx-background-radius: 2; -fx-padding: 1 4 1 4;");
                if (named) {
                    labels.add(label);
                    all.add(label);
                } else {
                    labels.add(null);
                }
            }
            getChildren().setAll(all);
        }

        @Override protected void layoutChildren() {
            double w = getWidth(), x = 0;
            track.resizeRelocate(0, 0, w, BAND);
            int n = pieces.size();
            for (int i = 0; i < n; i++) {
                double wide = scale > 0 ? w * Math.max(0, pieces.get(i).amount()) / scale : 0;
                double shown = wide > 0 ? Math.max(1, Math.min(w - x, wide - (i < n - 1 ? 1 : 0))) : 0;
                javafx.scene.shape.Rectangle block = blocks.get(i), stripe = stripes.get(i);
                Kept.give(block.visibleProperty(), shown > 0);
                Kept.give(stripe.visibleProperty(), shown > 0 && pieces.get(i).part().abroad());
                for (javafx.scene.shape.Rectangle s : List.of(block, stripe)) {
                    s.setX(x);
                    s.setY(0);
                    s.setWidth(shown);
                    s.setHeight(BAND);
                }
                Label label = labels.get(i);
                if (label != null) {
                    label.applyCss();
                    double lw = label.prefWidth(-1), lh = label.prefHeight(-1);
                    Kept.give(label.visibleProperty(), shown > lw + 8);
                    label.resizeRelocate(x + 4, Math.max(0, (BAND - lh) / 2), lw, lh);
                }
                x += wide;
            }
        }
    }

    /* =====================================================================
       THE VAULT AND THE $ (UX22, mockup 15 of study UX19C; The currency and The reserves until then)

       What does the city hold against a shock, and what is its money doing? Under the same three gauges as the Overview (here the
       cover's headline): four figures - what the vault holds, what it must pay for, the $, what can leave; HOW LONG IT WOULD LAST on
       the model's 3- and 6-month lines, with the exchange's own steps to each and Buy reserves beside them, and a chip that opens
       a FLOOR UNDER THE VAULT; THE RATE against parity and against the fair level on one two-sided scale with the model's 25% and
       50% lines, and how it is set as a line with a door to the central bank's dials; the ten years of the rate, parity and the fair
       level; WHOSE IT IS and what the vault is in. Under them, as the two pages had them: the money that can leave, what else moved
       the vault, the exchange, the forces on the rate and the steps from parity to it, the dollar debt.

       THE FLOOR is the new choice (docs/queue/UX22.md, "Two model changes"; VaultFloor's javadoc has the rule): a standing order to
       keep N months of imports, spending at most a share of the treasury's cash a month. Docked beside the panel while the page is
       in it, a card of the page's own column wide. Its choices are staged here and kept by a press: nothing is set until then.
       ===================================================================== */

    /** The floor's dock (PageDock): the order's choices beside the panel while the vault page is in it. */
    static final String FLOOR_DOCK = "trade-vault";

    /** The floor card is open (the chip in the cover's card opens it), and the order as it is staged: the months and the share chosen, not yet kept. */
    boolean floorOpen = false;
    int floorMonths = 0;
    double floorShare = VaultFloor.DEFAULT_SHARE;

    void vaultPage(VBox page) {
        boolean narrow = ui.narrowNow();
        ForeignAccounts fx = ui.game.getForeignAccounts();
        HistorySave h = ui.game.getHistorySave();
        // Kept (KP6): each part a scope of its own, keyed by what it draws, so what one makes only sometimes shifts no node of another.
        page.getChildren().add(Kept.scope("verdict", () -> verdictCard(true)));
        page.getChildren().add(Kept.scope("figures", () -> figuresFour(vaultCells(), vaultDoors(), 2, false, false)));
        VBox cover = Kept.scope("cover", this::coverCard);
        targets.put(COVER, cover);
        VBox rate = Kept.scope("rate", this::rateCard);
        targets.put(RATE_CARD, rate);
        Node years = h.months() >= 2 ? Kept.scope("over time", () -> overTime(h, fx)) : null;
        if (narrow) {
            if (ui.frame != null) {
                if (floorOpen) ui.frame.dock.show(FLOOR_DOCK, List.of(() -> floorCard(true)));
                else ui.frame.dock.hide();
            }
            page.getChildren().add(cover);
            page.getChildren().add(rate);
            if (years != null) page.getChildren().add(years);
        } else {
            // Wide the floor is a card of this column, beside the cover, where the panel docks it.
            page.getChildren().add(floorOpen ? row(cover, Kept.scope("floor", () -> floorCard(false))) : cover);
            rate.setMinWidth(360);
            rate.setPrefWidth(400);
            rate.setMaxWidth(400);
            HBox hero = Kept.row(TILE_GAP, rate);
            hero.setAlignment(Pos.TOP_LEFT);
            if (years != null) hero.getChildren().add(years);
            page.getChildren().add(hero);
        }
        VBox whose = Kept.scope("whose", this::whoseCard);
        VBox eight = Kept.scope("eight", vault::eightCard);
        if (eight != null) {
            targets.put(EIGHT_CARD, eight);
            page.getChildren().add(eight);
        }
        VBox leave = Kept.scope("leave", this::leaveCard);
        targets.put(LEAVE, leave);
        if (narrow) page.getChildren().addAll(whose, leave, Kept.scope("moved", this::movedCard));
        else {
            page.getChildren().add(row(whose, leave));
            page.getChildren().add(Kept.scope("moved", this::movedCard));
        }
        VBox exchange = Kept.scope("exchange", this::exchangeCard);
        targets.put(EXCHANGE_CARD, exchange);
        page.getChildren().add(exchange);
        if (narrow) page.getChildren().add(Kept.scope("claims", () -> openWide("Reserve coverage", "reserves:claims")));
        else page.getChildren().add(fold("reserves:claims", "Reserve coverage", this::claimsGrid));
        // What moved the rate and the steps from parity to it, then what the rate is doing to the dollar debt and the vault: the currency page's tail.
        VBox forces = Kept.scope("forces", this::forcesCard);
        targets.put(FORCES, forces);
        page.getChildren().add(forces);
        page.getChildren().add(Kept.scope("fundamentals", this::fundamentalsCard));
        page.getChildren().add(Kept.scope("doing head", () -> sectionHead("EXCHANGE RATE EFFECTS", null, null)));
        VBox debt = Kept.scope("debt", this::dollarDebtCard);
        targets.put(DEBT, debt);
        VBox held = Kept.scope("vault", this::vaultCard);
        page.getChildren().add(narrow ? PanelPieces.cards(true, 1, List.of(debt, held)) : row(debt, held));
        if (narrow) page.getChildren().add(Kept.scope("rule wide", () -> openWide("Exchange rate policy", "currency:rule")));
        else page.getChildren().add(fold("currency:rule", "Exchange rate policy", () -> words(RULE, Palette.SIZE_BODY, Palette.TEXT_LABEL)));
    }

    /**
     * HOW LONG IT WOULD LAST (UX22, mockup 15): the cover on a band with the model's lines at THIN_COVER and COMFORTABLE_COVER months (the
     * floor's own 3 and 6, VaultFloor.MONTHS_CHOICES), what the vault is against a month of imports, the exchange's own steps to each line
     * (D12: ForeignAccounts.toCover) - each opening the exchange at that sum - Buy reserves, and the chip that opens the floor.
     */
    VBox coverCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        VBox c = card(cardHead(Icons.SAFE, Palette.MONEY, "IMPORT COVER", COVER_INFO, null));
        boolean imports = fx.monthlyImports() > 0;
        if (!imports) {
            c.getChildren().add(Kept.scope("nothing bought", () -> line("No imports to cover", null)));
        } else {
            double months = fx.importCover();
            c.getChildren().add(Kept.scope("against", () -> muted(usd(mr().shownUsd(fx.getReservesUsd())) + " against " + d(fx.monthlyImports()) + " a month of imports")));
            c.getChildren().add(Kept.scope("track", () -> bandTrack(Math.min(1, months / COVER_SCALE),
                    new double[] {ForeignAccounts.THIN_COVER / COVER_SCALE, ForeignAccounts.COMFORTABLE_COVER / COVER_SCALE, 1},
                    new String[] {Palette.BAD, Palette.WARN, Palette.GOOD},
                    List.of(new Tick(ForeignAccounts.THIN_COVER / COVER_SCALE, Palette.TEXT_LABEL, 1, String.format("%.0f months", ForeignAccounts.THIN_COVER), null),
                            new Tick(ForeignAccounts.COMFORTABLE_COVER / COVER_SCALE, Palette.TEXT_LABEL, 1, String.format("%.0f months", ForeignAccounts.COMFORTABLE_COVER), null)),
                    0, 12, false)));
        }
        double toThin = fx.toCover(ForeignAccounts.THIN_COVER), toComfortable = fx.toCover(ForeignAccounts.COMFORTABLE_COVER);
        List<Node> row = new ArrayList<>();
        if (imports && toThin > 0) row.add(Kept.scope("to thin", () -> stepDoor(ForeignAccounts.THIN_COVER, toThin)));
        if (imports && toComfortable > 0) row.add(Kept.scope("to comfortable", () -> stepDoor(ForeignAccounts.COMFORTABLE_COVER, toComfortable)));
        row.add(Kept.scope("buy", () -> doorPill("Buy reserves", Icons.EXCHANGE, Palette.MONEY, () -> openExchange(true))));
        row.add(Kept.scope("floor", this::floorChip));
        FlowPane flow = Kept.flow(Palette.GAP, Palette.GAP);
        flow.setAlignment(Pos.CENTER_LEFT);
        Kept.set(flow.getChildren(), row);
        c.getChildren().add(flow);
        c.getChildren().add(Kept.scope("cash", () -> muted("Treasury cash · " + d(ui.game.getCash()))));
        return c;
    }

    /** One of the exchange's steps: "to 3 months +$76.0B", a door that opens the exchange buying that sum. */
    private Node stepDoor(double months, double local) {
        int drawn = ui.game.moneyEpoch();   // the sum is this draw's money (REV-CUR1 delta 4, 3)
        Label step = Kept.label(String.format("to %.0f months  %s", months, signedD(local)));
        step.setStyle(Palette.words(Palette.SIZE_LABEL + 1, Palette.TEXT) + " -fx-padding: 5 10 5 10; -fx-background-radius: 6; -fx-border-radius: 6;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-background-color: " + Palette.CONTROL + "; -fx-cursor: hand;");
        step.setMinWidth(Region.USE_PREF_SIZE);
        Kept.armed(step);
        Kept.give(step.onMouseClickedProperty(), e -> Kept.letGo(step, () -> askAt(local, drawn)));   // the door opens; its sum as its press took it (Kept, THE PRESS)
        return step;
    }

    /** A step's press: the exchange, buying, at that sum (the exchange holds it to the cash there is). `epoch` is the draw that worked it out. */
    private void askAt(double local, int epoch) {
        tradeBuying = true;
        tradeMoney = null;
        tradeExchange = new MoneyDraft(local, Kept.pressedIn(epoch));
        open(VAULT, EXCHANGE_CARD);
    }

    /** The chip that opens the floor: "Keep a floor", and what the order says now - off, or its months. */
    private HBox floorChip() {
        VaultFloor order = ui.game.getVaultFloor();
        Label words = Kept.label("Keep a floor");
        words.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, floorOpen ? Palette.ACCENT : Palette.TEXT_LABEL));
        words.setMinWidth(Region.USE_PREF_SIZE);
        Label state = Kept.label(order.isOn() ? order.getMonths() + " months" : "off");
        state.setStyle(Palette.words(Palette.SIZE_CAPTION, order.isOn() ? Palette.GOOD : Palette.TEXT_MUTED));
        state.setMinWidth(Region.USE_PREF_SIZE);
        HBox chip = Kept.row(6, icon(Icons.LAYERS, floorOpen ? Palette.ACCENT : Palette.TEXT_LABEL, 13), words, state);
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.setMinHeight(DOOR_TALL);
        chip.setMinWidth(Region.USE_PREF_SIZE);
        chip.setMaxWidth(Region.USE_PREF_SIZE);
        chip.setStyle("-fx-padding: 0 12 0 10; -fx-background-radius: 15; -fx-border-radius: 15; -fx-cursor: hand; -fx-border-color: "
                + (floorOpen ? Palette.ACCENT : Palette.EDGE) + ";");
        Kept.give(chip.onMouseClickedProperty(), e -> {
            floorOpen = !floorOpen;
            if (floorOpen) stageTheOrder();
            showForeignMenu();
        });
        return chip;
    }

    /** The order as it stands, staged: what the floor card opens on. */
    private void stageTheOrder() {
        VaultFloor order = ui.game.getVaultFloor();
        floorMonths = order.getMonths();
        floorShare = order.getShare();
    }

    /** What a months choice says: "off", "3 months". */
    static String monthsWords(int months) { return months <= 0 ? "off" : months + " months"; }

    /** A share of the cash a month as it is written: "0.5%", "1%". */
    static String shareWords(double share) {
        double pct = share * 100;
        return pct == Math.rint(pct) ? String.format("%.0f%%", pct) : String.format("%.1f%%", pct);
    }

    /**
     * A FLOOR UNDER THE VAULT (UX22, mockup 15): the standing order's choices - off, 3 or 6 months of imports (VaultFloor.MONTHS_CHOICES),
     * and at most 0.5%, 1% or 2% of the treasury's cash a month (SHARE_CHOICES) - what it would buy this month (Game.vaultFloorWouldBuy():
     * the rule on today's figures, or on the staged choice, VaultFloor.buy()), where it buys into, the order as it stands and what it has
     * bought this month and since the city began. "Keep the floor" sets it (Game.setVaultFloor); "Cancel" shuts the card. Docked beside
     * the panel (`docked`) or a card of the wide page's own column.
     */
    private VBox floorCard(boolean docked) {
        Game g = ui.game;
        ForeignAccounts fx = g.getForeignAccounts();
        VaultFloor order = g.getVaultFloor();
        boolean staged = floorMonths != order.getMonths() || (floorMonths > 0 && floorShare != order.getShare());
        double buys = staged ? VaultFloor.buy(floorMonths, floorShare, fx.monthlyImports(), fx.getReserves(), g.getCash()) : g.vaultFloorWouldBuy();
        String[] months = new String[VaultFloor.MONTHS_CHOICES.length];
        for (int i = 0; i < months.length; i++) months[i] = monthsWords(VaultFloor.MONTHS_CHOICES[i]);
        String[] shares = new String[VaultFloor.SHARE_CHOICES.length];
        String lit = null;
        for (int i = 0; i < shares.length; i++) {
            shares[i] = shareWords(VaultFloor.SHARE_CHOICES[i]) + " · " + d(VaultFloor.SHARE_CHOICES[i] * g.getCash());
            if (VaultFloor.SHARE_CHOICES[i] == VaultFloor.nearestShare(floorShare)) lit = shares[i];
        }
        final String litShare = lit;
        FlowPane keep = Kept.scope("months", () -> chipStrip(months, monthsWords(floorMonths), Palette.SIZE_LABEL, pick -> {
            for (int m : VaultFloor.MONTHS_CHOICES) if (monthsWords(m).equals(pick)) floorMonths = m;
            showForeignMenu();
        }));
        FlowPane most = Kept.scope("shares", () -> chipStrip(shares, litShare, Palette.SIZE_LABEL, pick -> {
            for (int i = 0; i < shares.length; i++) if (shares[i].equals(pick)) floorShare = VaultFloor.SHARE_CHOICES[i];
            showForeignMenu();
        }));
        keep.setAlignment(Pos.CENTER_LEFT);
        most.setAlignment(Pos.CENTER_LEFT);
        HBox buttons = Kept.row(Palette.GAP,
                Kept.scope("keep", () -> actionButton(Icons.LAYERS, Palette.MONEY, ACTION_INLINE,
                        new Press(staged ? Look.GO : Look.HELD, "Keep the floor", null), () -> {
                            g.setVaultFloor(floorMonths, floorShare);
                            stageTheOrder();
                            showForeignMenu();
                        })),
                Kept.scope("cancel", () -> actionButton(Icons.CLOSE, Palette.MONEY, ACTION_INLINE, new Press(Look.CHOOSE, "Cancel", null), () -> {
                    floorOpen = false;
                    stageTheOrder();
                    showForeignMenu();
                })));
        String stands = order.isOn() ? order.getMonths() + " months, at most " + shareWords(order.getShare()) + " of the cash a month" : "off";
        return PanelPieces.dockCard(Icons.LAYERS, Palette.MONEY, "A FLOOR UNDER THE VAULT", Kept.scope("info", () -> infoButton(FLOOR_INFO, true)), docked,
                Kept.scope("keep head", () -> words("KEEP AT LEAST", Palette.SIZE_CAPTION, Palette.TEXT_LABEL)), keep,
                Kept.scope("spend head", () -> words("MONTHLY LIMIT · SHARE OF CASH", Palette.SIZE_CAPTION, Palette.TEXT_LABEL)), most,
                Kept.scope("buys", () -> cardLine("Estimated purchase", d(buys), buys > 0 ? Palette.GOOD : null)),
                Kept.scope("into", () -> cardLine("Reserve mix", fx.getReserveMix().words, null)),
                Kept.scope("stands", () -> cardLine("Current order", stands, null)),
                Kept.scope("bought month", () -> cardLine("Bought this month", d(order.getBoughtThisMonth()), null)),
                Kept.scope("bought life", () -> cardLine("Bought since founding", d(order.getBoughtLife()), null)),
                buttons);
    }

    /** THE FLOOR's (i): what the order is and what stops it. */
    static final String FLOOR_INFO = String.format("After monthly settlement, the treasury buys up to %d or %d months of imports. Cash limit %s, %s or %s. Off means manual purchases only.", VaultFloor.MONTHS_CHOICES[1], VaultFloor.MONTHS_CHOICES[2],
            shareWords(VaultFloor.SHARE_CHOICES[0]), shareWords(VaultFloor.SHARE_CHOICES[1]), shareWords(VaultFloor.SHARE_CHOICES[2]));

    /** HOW IT IS SET (UX22): the regime in a line, and a door to the central bank's dials, where the currency's rule is set. */
    private HBox howItIsSet() {
        String regime = regimeLine();
        Label l = muted(regime == null ? ui.game.getForeignAccounts().getRegime().words : regime);
        l.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(l, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP, l, doorPill("how it is set: The dials", Icons.POLICY, Palette.MONEY,
                () -> ui.bankScreen.openCentral(CentralBankScreen.DIALS, CentralDials.CURRENCY)));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* =====================================================================
       UX22: The currency is no page: its cards are the vault page's, drawn by vaultPage() under the cover and beside the ten years, and
       the rate card carries the line to the central bank's dials. What follows is how they were written.

       THE CURRENCY (0.7.35; "The rate" and "What is moving it, next month"
       until then; redrawn for the float, XR1, 2026-10-21; board 1 of the
       exchange-rate study)

       What does a US dollar cost, and what put it there this month? The
       rate at 28 px with its unit (B4: it had none), against parity - the
       city's basket with rent held to a third - on a gauge either side of it
       in the one parity rule's bands (D8), and against the fair level, where
       the fundamentals alone put it, on a gauge of the same scale with no
       bands at all (B19: the market's swing is not a verdict). Beside it the
       rate's history on City History's own chart - parity and the fair level
       beside it, the currency's crises on the episode lane, the city's
       decisions on the currency as flags. Then WHAT MOVED IT THIS MONTH: the
       month's move by force as diverging bars - the D$ stronger to the
       left, weaker to the right, in the money blues and never a verdict's
       colours - parity's trend, the real rate, the balance, the vault's
       cover, interventions and the market, which add to the month's move
       (ForeignAccounts.getMoveTrend() and the rest, struck by the model; the
       screen computes none of them). Then WHERE THE FUNDAMENTALS HOLD IT,
       the rate built up step by step from parity to the fair level and from
       the fair level to the rate; what the rate is doing to the dollar debt
       and to the vault; and THE RULE, folded at the page's foot.

       WHAT IT REPLACED. "What is moving it, next month" forecast next
       month's push and the basket's pull back to parity, and the float has
       neither: it follows parity's trend one for one, with no lag, so what
       the screen can truthfully say is what moved the rate, force by force.
       Every sentence on the bars and in the steps is a pure String method of
       this class (trendSentence() and the rest, fairSteps()) built from the
       model's getters, so a probe can read them. Two figures of board 1 are
       not here: D$ per 2015 US$ and the real effective rate wait for WN6,
       and today's rule's path on the chart went with the rule.
       ===================================================================== */

    /** The rate over time, beside THE RATE: the big chart on the tab's own window, with the notes on what History recorded since which build. */
    private VBox overTime(HistorySave h, ForeignAccounts fx) {
        boolean narrow = ui.narrowNow();
        TimeChart chart = rateChart(h, rateWindow, true, narrow ? PanelPieces.CARD_WIDE : 794, narrow ? PANEL_RATE_TALL : 230);
        Label title = Kept.label("THE RATE OVER TIME");
        title.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        title.setMinWidth(Region.USE_PREF_SIZE);
        // Set where it differs: the chart is kept, and its lead already holds this month's title.
        Kept.set(chart.lead().getChildren(), List.of(title));
        if (narrow) panelToolbar(chart);
        VBox right = Kept.column(6, chart);
        int parity = h.monthsRecorded("fxParity");
        if (parity < h.months()) {
            right.getChildren().add(Kept.scope("parity note", () -> noteLine(parity == 0
                            ? "Parity history from 0.7.35 · No records yet · Today "
                              + Money.write(fxRate(mr().shownLocalPerUsd(ui.game.getForeignAccounts().getParity()))) + "."
                            : "Parity is recorded from 0.7.35 on: " + parity + " month" + (parity == 1 ? "" : "s") + " so far.",
                    "Equal purchasing power. Exchange rate since founding, parity since 0.7.35.", narrow ? PanelPieces.CARD_WIDE : 790)));
        }
        int fair = h.monthsRecorded("fxFair");
        if (fair < h.months()) {
            right.getChildren().add(Kept.scope("fair note", () -> noteLine(fair == 0
                            ? "Fair value history from 0.8.19 · No records yet · Today "
                              + Money.write(fxRate(mr().shownLocalPerUsd(fx.getFairLevel()))) + "."
                            : "The fair level is recorded from 0.8.19 on: " + fair + " month" + (fair == 1 ? "" : "s") + " so far.",
                    "Fair value reflects parity, real interest, reserves, global factors and the external balance.", narrow ? PanelPieces.CARD_WIDE : 790)));
        }
        return right;
    }

    /** How high the rate's plot is in the panel, under the title, the span chips and the legend. */
    private static final double PANEL_RATE_TALL = 200;

    /**
     * UX12: the big chart's toolbar is one row of the title, the legend and the span chips, which crushes the three in the panel's
     * width. Here it is three lines (the title, the span chips, the legend wrapped) and the foot's hint wraps under the span's
     * dates. The chart's own nodes are moved, not copied, into parts of the chart's own (made with new, as its own are); once done the toolbar is no longer an HBox and this leaves it alone.
     * Since UX23-C the chart stacks its toolbar itself (TimeChart.stackToolbar), inside its head over the window's row and the picker.
     */
    private static void panelToolbar(TimeChart chart) {
        chart.stackToolbar(PanelPieces.CARD_WIDE);
        if (chart.getChildren().get(3) instanceof HBox caption && caption.getChildren().size() == 3
                && caption.getChildren().get(0) instanceof Label hint && caption.getChildren().get(2) instanceof Label span) {
            hint.setWrapText(true);
            hint.setMinWidth(0);
            hint.setMaxWidth(Double.MAX_VALUE);
            chart.getChildren().set(3, new VBox(2, span, hint));
        }
    }

    /**
     * THE RATE: what a US dollar costs at 28 px with its unit; one of ours in
     * theirs; this month's move; the key to reading it (a rising figure is a
     * cheaper currency); then two gauges of one scale either side of their
     * centre - AGAINST PARITY (rent held to a third), in the one rule's bands
     * (amber past PARITY_WATCH, red past PARITY_FAR), and AGAINST THE FAIR
     * LEVEL, with no bands and one tone: the market's swing is not a verdict
     * (B19) - or a "held fixed" chip when the rate is pinned.
     */
    VBox rateCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        Label rate = figure(Money.write(fxRate(mr().shownLocalPerUsd(fx.getRate()))), 28, Palette.TEXT_HEAD);
        Label per = words("per " + Currency.FOREIGN_SYMBOL, 13, Palette.TEXT_LABEL);
        HBox big = Kept.row(6, rate, per);
        big.setAlignment(Pos.BASELINE_LEFT);
        boolean narrow = ui.narrowNow();
        // UX12: in the panel the one line says the month's move too, and the key to reading it is the (i)'s.
        String moved = rateMove();
        VBox c = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE RATE", RATE_INFO, null), big,
                muted(narrow && moved != null ? oneOfOurs() + " · " + moved : oneOfOurs()));
        // Kept (KP6): what is drawn only sometimes is a scope of its own, so it shifts no node after it.
        if (moved != null && !narrow) c.getChildren().add(Kept.scope("moved", () -> muted(moved)));
        // AN2: the D$ the traded goods are struck at (AN1), and how far it trails the rate - a scope of its own, drawn once something is struck.
        double struck = ui.game.getEconomyManager().getStruckRate(), gap = ui.game.struckFromRate();
        if (struck > 0) {
            Kept.scope("struck", () -> {
                c.getChildren().add(cardLine("Goods rate", Money.write(fxRate(mr().shownLocalPerUsd(struck))), null, STRUCK_INFO));
                c.getChildren().add(muted(Math.abs(gap) < .0005 ? "Matches current rate"
                        : farFrom(gap, "the rate") + ", closing " + String.format("1/%.0f", 1 / EconomyManager.PASS_THROUGH) + " of the gap a month"));
            });
        }
        // UX22: how it is set, as a line with a door to the central bank's dials (the Policy door it had under a regime is that door now).
        c.getChildren().add(Kept.scope("how set", this::howItIsSet));
        if (!narrow) c.getChildren().add(Kept.scope("rising", () -> muted("Higher rate · Weaker " + sym() + " · " + Currency.FOREIGN_SYMBOL + "1 costs more")));
        // D29 (WN6): the other US dollar, the real 2015 one the nations' output is counted in, and the D$'s real effective rate against the partners'.
        double real = ui.game.dollarsPer2015Usd(), effective = ui.game.realEffectiveRate();
        if (Double.isFinite(real)) {
            c.getChildren().add(Kept.scope("real", () -> cardLine("A real 2015 " + Currency.FOREIGN_SYMBOL + " costs", Money.write(fxRate(real)), null, REAL_USD_INFO)));
        }
        if (Double.isFinite(effective)) {
            c.getChildren().add(Kept.scope("effective", () -> cardLine("The real effective rate", String.format("%.1f", effective) + " (100 at founding)", null, REAL_EFFECTIVE_INFO)));
            // ...and (WN5b) the partners it weighs, from the getter the rate is made from.
            c.getChildren().add(Kept.scope("weighs", () -> muted(weighsWords(ui.game.realEffectivePartners(), ui.game.getNations(), ui.game.getWorldMoneys() != null))));
        }
        if (fx.isPinned()) {
            c.getChildren().add(Kept.scope("held fixed", () -> chips(chip("held fixed", Palette.TEXT_LABEL))));
            return c;
        }
        double dev = fx.deviationFromParity();
        int level = ForeignAccounts.parityLevel(dev);
        double s = PARITY_SCALE, w = ForeignAccounts.PARITY_WATCH, f = ForeignAccounts.PARITY_FAR;
        double[] edges = {(s - f) / (2 * s), (s - w) / (2 * s), (s + w) / (2 * s), (s + f) / (2 * s), 1};
        String[] tones = {Palette.BAD, Palette.WARN, Palette.TEXT_SPENT, Palette.WARN, Palette.BAD};
        // ...the two gauges, each a scope of its own: their lines say nothing ("") where the card line elsewhere says a figure.
        // UX12: in the panel the verdict is at the right of the gauge's name, and the mark says its own figure.
        Kept.scope("against parity", () -> {
            if (narrow) c.getChildren().add(gaugeLine("Against parity (rent held to a third)", parityLineInfo(fx),
                    chip(parityWords(fx), level == 0 ? Palette.TEXT_MUTED : parityTone(level))));
            else c.getChildren().add(cardLine("Against parity (rent held to a third)", "", null, parityLineInfo(fx)));
            c.getChildren().add(bandTrack(gaugeAt(dev), edges, tones,
                    List.of(new Tick(.5, Palette.TEXT_LABEL, 1, narrow ? "parity " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getParity()))) : "parity",
                            "parity " + perUsd(mr().shownLocalPerUsd(fx.getParity())))), 0, 12, false));
            c.getChildren().add(gaugeEnds());
            if (!narrow) c.getChildren().add(chips(chip(parityWords(fx), level == 0 ? Palette.TEXT_MUTED : parityTone(level))));
        });
        double off = fx.deviationFromFair();
        Kept.scope("against fair", () -> {
            if (narrow) c.getChildren().add(gaugeLine("Against the fair level", FAIR_INFO, chip(farFrom(off, "the fair level"), Palette.TEXT_MUTED)));
            else c.getChildren().add(cardLine("Against the fair level", "", null, FAIR_INFO));
            c.getChildren().add(bandTrack(gaugeAt(off), edges, new String[] {Palette.TEXT_SPENT, Palette.TEXT_SPENT, Palette.TEXT_SPENT, Palette.TEXT_SPENT, Palette.TEXT_SPENT},
                    List.of(new Tick(.5, Palette.TEXT_LABEL, 1, narrow ? "the fair level " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getFairLevel()))) : "fair level",
                            "the fair level " + perUsd(mr().shownLocalPerUsd(fx.getFairLevel())))),
                    0, 12, false));
            c.getChildren().add(gaugeEnds());
            if (!narrow) c.getChildren().add(chips(chip(farFrom(off, "the fair level"), Palette.TEXT_MUTED)));
        });
        return c;
    }

    /** A gauge's name with its (i) and its verdict chip at the right of them, in the panel (UX12). */
    private static HBox gaugeLine(String name, String info, Node verdict) {
        Label what = words(name, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        HBox.setHgrow(what, Priority.ALWAYS);
        what.setMaxWidth(Double.MAX_VALUE);
        HBox row = Kept.row(Palette.GAP, what, infoButton(info, true), verdict);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** Where a deviation sits on the two gauges, 0 to 1 across: the centre at nothing, PARITY_SCALE either side at the ends. */
    static double gaugeAt(double deviation) {
        double dev = Double.isFinite(deviation) ? deviation : 0;
        return .5 + Math.max(-PARITY_SCALE, Math.min(PARITY_SCALE, dev)) / (2 * PARITY_SCALE);
    }

    /** The two gauges' ends, named in the scale they share: "‹ 75% stronger" and "75% weaker ›". */
    static HBox gaugeEnds() {
        String scale = String.format("%.0f%%", PARITY_SCALE * 100);
        return Kept.scope("gaugeEnds", () -> {
            Label stronger = muted("‹ " + scale + " stronger"), weaker = muted(scale + " weaker ›");
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            return Kept.row(0, stronger, gap, weaker);
        });
    }

    /** A number past a thousand written short, so a currency at its guard fits a card: "1,234.5", "12,346", "1.2M", "1.0B". */
    static String compact(double v) {
        if (!Double.isFinite(v)) return "—";
        if (v >= 1e9) return String.format("%.1fB", v / 1e9);
        if (v >= 1e6) return String.format("%.1fM", v / 1e6);
        if (v >= 1e4) return String.format("%,.0f", v);
        return String.format("%,.1f", v);
    }

    /** How far a rate sits from a level, in words: "8.3% weaker than the fair level", "at parity", and past a hundredfold "1.2M times parity" - the rate at its guard fits the card. */
    static String farFrom(double deviation, String anchor) {
        if (!Double.isFinite(deviation) || Math.abs(deviation) < .0005) return "at " + anchor;
        if (deviation >= 100) return compact(1 + deviation) + " times " + anchor;
        return share1(Math.abs(deviation)) + (deviation > 0 ? " weaker" : " stronger") + " than " + anchor;
    }

    /** The parity gauge's (i): which way the rate sits and what that does, then what parity is and what follows it (the spec's Q3). */
    static String parityLineInfo(ForeignAccounts fx) {
        double drift = fx.deviationFromParity();
        String where = fx.isPinned()
                ? "Fixed rates depend on sufficient reserves."
                : drift > .005
                ? "Above parity means a weaker currency, dearer imports and higher export receipts."
                : drift < -.005
                ? "Below parity means a stronger currency, cheaper imports and lower export receipts."
                : "Within 0.5% of parity.";
        return where + " Relative purchasing power caps rent at one third. The rate follows the parity trend one for one.";
    }

    /** The fair-level gauge's (i): what the level is and why its gauge has no verdict. */
    static final String FAIR_INFO = String.format("Fair value excludes trading and market swings. A swing halves in about %.1f years.", ForeignAccounts.MARKET_HALF_LIFE / 12);

    /* ------------------------------ what moved it ------------------------------ */

    /**
     * WHAT MOVED IT THIS MONTH (XR1; board 1): the month's move by force as the
     * model struck it - parity's trend, the real rate, the balance, the vault's
     * cover, interventions and the market (ForeignAccounts.getMoveTrend() and
     * the rest, log points, which add) - as diverging bars with their
     * sentences, the total under them, and a chip saying how much of the
     * market and the fundamentals the city's trade lets through. One line,
     * and no bars, when the rate is pinned. Since XR2 a seventh, THE HOLD,
     * joins them under a band or a peg (moveForces()).
     */
    VBox forcesCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        boolean narrow = ui.narrowNow();
        // UX12: in the panel the title has its line and the quiet words are under it.
        VBox c = narrow ? card(cardHead(Icons.EXCHANGE, Palette.MONEY, "WHAT MOVED IT THIS MONTH", FORCES_INFO, null), quiet("percentage points of the rate"))
                : card(cardHead(Icons.EXCHANGE, Palette.MONEY, "WHAT MOVED IT THIS MONTH", FORCES_INFO, quiet("percentage points of the rate")));
        if (fx.isPinned()) {
            c.getChildren().add(Kept.scope("pinned", () -> said("The rate is pinned: nothing moved it.", "Fixed exchange rate · No market movement")));
            return c;
        }
        List<Force> rows = moveForces();
        double scale = .005;
        for (Force f : rows) if (Double.isFinite(f.value())) scale = Math.max(scale, Math.abs(f.value()));
        final double barScale = scale;
        if (narrow) {
            VBox forces = Kept.column(7);
            forces.getChildren().add(Kept.scope("heads", TradeScreen::forceHeads));
            for (Force f : rows) forces.getChildren().add(Kept.scope("force:" + f.name(), () -> forceRow(f, barScale * 1.05)));
            c.getChildren().add(forces);
        } else {
            c.getChildren().add(Kept.scope("bars", () -> divergingBars(rows, barScale * 1.05, 420, 96, Palette.MONEY_LIGHT, Palette.MONEY,
                    "‹ " + sym() + " stronger", "weaker " + sym() + " ›", TradeScreen::pointsOfRate)));
        }
        c.getChildren().add(Kept.scope("gate", () -> chips(chipInfo(gateWords(fx), Palette.TEXT_LABEL, GATE_INFO))));
        return c;
    }

    /** The width of a force's bar in the panel, its centre line in the middle, and of its figure. */
    private static final double FORCE_LANE = 104, FORCE_FIGURE = 64;

    /** The words over the bars' lane in the panel: which way each side of the centre line is (UX12). */
    private static HBox forceHeads() {
        Label stronger = words("‹ stronger", Palette.SIZE_CAPTION, Palette.TEXT_MUTED), weaker = words("weaker ›", Palette.SIZE_CAPTION, Palette.TEXT_MUTED);
        stronger.setMinWidth(Region.USE_PREF_SIZE);
        weaker.setMinWidth(Region.USE_PREF_SIZE);
        Region gap = Kept.region(), middle = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox.setHgrow(middle, Priority.ALWAYS);
        HBox lane = Kept.row(0, stronger, middle, weaker);
        lane.setMinWidth(FORCE_LANE);
        lane.setPrefWidth(FORCE_LANE);
        lane.setMaxWidth(FORCE_LANE);
        Region figure = Kept.region();
        figure.setMinWidth(FORCE_FIGURE);
        figure.setPrefWidth(FORCE_FIGURE);
        figure.setMaxWidth(FORCE_FIGURE);
        HBox row = Kept.row(Palette.GAP, gap, lane, figure);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * One force in the panel (UX12): its name with its (i), which holds the month's sentence and what the force is, and at the right a
     * small bar about a centre line, to the left where it made the {@code D$} stronger, and its points of the rate.
     */
    private static HBox forceRow(Force f, double scale) {
        Label name = f.total() ? wordsIn(f.name(), Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD))
                : words(f.name(), Palette.SIZE_LABEL + 1, Palette.TEXT_BODY);
        HBox.setHgrow(name, Priority.ALWAYS);
        name.setMaxWidth(Double.MAX_VALUE);
        String whole = f.line() == null ? f.info() : f.info() == null ? f.line() : f.line() + "\n\n" + f.info();
        double half = FORCE_LANE / 2, v = Double.isFinite(f.value()) ? f.value() : 0;
        double len = Math.min(half - 1, Math.round(Math.abs(v) / scale * half));
        Region track = Kept.region();
        track.setStyle("-fx-background-color: " + Palette.CONTROL + "; -fx-background-radius: 3;");
        track.setMinSize(FORCE_LANE, 14);
        track.setPrefSize(FORCE_LANE, 14);
        track.setMaxSize(FORCE_LANE, 14);
        Region bar = Kept.region();
        bar.setStyle("-fx-background-color: " + (f.total() ? Palette.MONEY : Palette.MONEY_LIGHT) + "; -fx-background-radius: 2;");
        bar.setMinSize(len, 10);
        bar.setPrefSize(len, 10);
        bar.setMaxSize(len, 10);
        Kept.give(bar.visibleProperty(), len >= .5);
        Region axis = Kept.region();
        axis.setStyle("-fx-background-color: " + Palette.TEXT_SPENT + ";");
        axis.setMinSize(2, 14);
        axis.setPrefSize(2, 14);
        axis.setMaxSize(2, 14);
        StackPane lane = Kept.stack(track, axis, bar);
        lane.setAlignment(Pos.CENTER_LEFT);
        axis.setTranslateX(half - 1);
        bar.setTranslateX(v < 0 ? half - 1 - len : half + 1);
        lane.setMinWidth(FORCE_LANE);
        lane.setPrefWidth(FORCE_LANE);
        lane.setMaxWidth(FORCE_LANE);
        Label figure = Kept.label(pointsOfRate(f.value()));
        figure.setStyle(Palette.figure(Palette.SIZE_LABEL, f.total() ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        figure.setMinWidth(FORCE_FIGURE);
        figure.setPrefWidth(FORCE_FIGURE);
        figure.setMaxWidth(FORCE_FIGURE);
        figure.setAlignment(Pos.CENTER_RIGHT);
        HBox row = Kept.row(Palette.GAP, name);
        if (whole != null) row.getChildren().add(Kept.scope("info", () -> infoButton(whole, true)));
        row.getChildren().addAll(lane, figure);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * The seven forces and their sum as the bars' rows (pure): each its sentence
     * under its name, the (i) behind what the force is. The seventh, THE HOLD
     * (XR2), is the vault holding a peg or a band's edge, and is a row only
     * under a band or a peg or in a month it moved the rate (showsHold()): under
     * Lean and Float the card is the six and the sum, exactly as it was.
     */
    List<Force> moveForces() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        List<Force> rows = new ArrayList<>(List.of(
                new Force("Parity's trend", fx.getMoveTrend(), false, false, TREND_INFO, trendSentence()),
                new Force("The real rate", fx.getMoveGap(), false, false, REAL_RATE_INFO, realRateSentence()),
                new Force("The balance", fx.getMoveBalance(), false, false, BALANCE_INFO, balanceSentence()),
                new Force("The vault's cover", fx.getMoveCover(), false, false, COVER_FORCE_INFO, coverSentence()),
                new Force("Interventions", fx.getMoveIntervention(), false, false, INTERVENTION_INFO, interventionSentence())));
        // The world (WN4): the dollar's cycle, money running to safety and the prices of what the city sells abroad, a row in a city that has the world's moneys.
        if (showsWorld(fx)) rows.add(new Force("The world", fx.getMoveWorld(), false, false, WORLD_FORCE_INFO, worldSentence()));
        rows.add(new Force("The market", fx.getMoveMarket(), false, false, MARKET_INFO, marketSentence()));
        if (showsHold(fx)) rows.add(new Force("The hold", fx.getMoveHeld(), false, false, HOLD_INFO, holdSentence()));
        rows.add(new Force("The month's move", fx.getLastMove(), true, false, null, totalSentence()));
        return rows;
    }

    /** Whether THE WORLD is a row: the city has the world's moneys, or the world moved the rate last month (a pure read of the foreign accounts and the game). */
    boolean showsWorld(ForeignAccounts fx) {
        return ui.game.getWorldMoneys() != null || fx.getMoveWorld() != 0 || fx.getWorldLevel() != 0;
    }

    /** Whether THE HOLD is a row: the regime is a band, a peg or the gold, or the hold moved the rate last month (a peg that broke, a regime since left). */
    static boolean showsHold(ForeignAccounts fx) {
        return fx.getRegime() == ForeignAccounts.Regime.BAND || fx.getRegime() == ForeignAccounts.Regime.PEG || fx.getRegime() == ForeignAccounts.Regime.GOLD
                || fx.getMoveHeld() != 0;
    }

    /** A log move as percentage points of the rate, signed with a true minus: "+0.440%", "−0.120%", and whole past a hundred points so a currency at its guard fits the figure column. */
    static String pointsOfRate(double move) {
        if (!Double.isFinite(move)) return "—";
        double shown = move * 100;
        if (Math.abs(shown) >= 100) return (shown > 0 ? "+" : "−") + String.format("%,.0f%%", Math.abs(shown));
        return signedPct3(move);
    }

    /** How much of the market and the fundamentals the city's trade lets reach the rate, in words (pure). */
    static String gateWords(ForeignAccounts fx) {
        double g = fx.gate();
        if (!(g > 0)) return "Minimal trade · No effect from markets or fundamentals";
        String trades = String.format("Trade %.0f%% of GDP", fx.getOpenness() * 100);
        return g >= .9995 ? trades + " · Markets and fundamentals at full weight"
                : trades + " · Weight of markets and fundamentals " + String.format("%.0f%%", g * 100);
    }

    /** Effect of a log shift on the local currency. Pure. */
    static String heldWords(double log, String subject) {
        double change = Math.expm1(log);
        if (!(Math.abs(change) >= .0005)) return subject + " unchanged";
        return subject + " ≈" + share1(Math.abs(change)) + (change > 0 ? " weaker" : " stronger");
    }

    /** Real interest rate gap in percentage points. Pure. */
    static String overUnder(double gap) {
        double points = Math.abs(gap) * 100;
        if (!(points >= .05)) return "Matches world real rate";
        String shown = String.format("%.1f", points);
        return shown + ("1.0".equals(shown) ? " point " : " points ") + (gap > 0 ? "above" : "below") + " the world real rate";
    }

    /** Overall balance as a share of GDP, if available. Pure. */
    static String balancePhrase(ForeignAccounts fx) {
        double gdp = fx.getGdpTrailing();
        if (!(gdp > 0)) return "Annual GDP unavailable";
        double share = (fx.monthlyCurrentAccount() + fx.monthlyFinancialAccount()) / gdp;
        if (!(Math.abs(share) >= .0005)) return "Within 0.05% of GDP";
        return (share < 0 ? "Deficit" : "Surplus") + " " + share1(Math.abs(share)) + " of GDP";
    }

    /** Import cover, including the cases with no reserves or no imports. Pure. */
    static String coverPhrase(ForeignAccounts fx) {
        if (!(fx.getReservesUsd() > 0)) return "No reserves";
        if (!(fx.monthlyImports() > 0)) return "No imports to cover";
        return "Cover " + coverMonths(fx.importCover()) + " of imports";
    }

    /** PARITY'S TREND (pure): which way the city's prices ran against the world's this month, and that the rate follows them one for one. */
    String trendSentence() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        String d = sym();
        double move = fx.getMoveTrend();
        String ran = Math.abs(move) < 5e-6 ? "Same as world inflation · " + d + " unchanged"
                : move > 0 ? "Above world inflation · " + d + " weaker"
                : "Below world inflation · " + d + " stronger";
        return "Inflation · " + ran + "\nParity " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getParity()))) + " · Trend " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getParityTrend())));
    }

    /** THE REAL RATE (pure): the dial, the inflation people expect, the gap to the world's real rate, where that holds the currency, and how fast. */
    String realRateSentence() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        double held = fx.gate() * fx.getGapReached();
        return "Policy rate " + ratePct(ui.game.getDebtManager().getPolicyRate()) + " · Expected inflation "
                + ratePct(ui.game.getExpectedInflation()) + "\n" + overUnder(fx.getRealRateDifferential()) + " · "
                + heldWords(held, sym()) + "\nImmediate effect " + String.format("%.0f%%", ForeignAccounts.GAP_IMPACT * 100)
                + " · Remainder over 1–2 years";
    }

    /** THE BALANCE (pure): trade and capital over twelve months against a year of output, and where that holds the currency. */
    String balanceSentence() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        if (!(fx.getGdpTrailing() > 0)) return "12-month balance · " + balancePhrase(fx);
        return "12-month balance · " + balancePhrase(fx) + " · "
                + heldWords(fx.gate() * fx.getBalanceReached(), sym());
    }

    /** THE VAULT'S COVER (pure): how many months of imports it holds, the market's discount for the shortfall from THIN_COVER, and whether it moved anything this month. */
    String coverSentence() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        String idle = Math.abs(fx.getMoveCover()) < 5e-6 ? " · No effect this month" : "";
        String full = String.format("%.0f%%", ForeignAccounts.RISK_PREMIUM * 100);
        if (!(fx.getReservesUsd() > 0)) return "No reserves · Full discount " + full + idle;
        if (!(fx.monthlyImports() > 0)) {
            return "Reserves " + usd(mr().shownUsd(fx.getReservesUsd())) + " · No imports · No discount" + idle;
        }
        String months = coverMonths(fx.importCover());
        String thin = String.format("%.0f months", ForeignAccounts.THIN_COVER);
        double discount = fx.coverTarget();
        return discount > 0
                ? "Import cover " + months + " · Below " + thin + " · Discount "
                  + String.format("%.1f%%", discount * 100) + " · Maximum " + full + " at zero reserves" + idle
                : "Import cover " + months + " · At least " + thin + " · No discount" + idle;
    }

    /** INTERVENTIONS (pure): what the treasury bought or sold this month, what the central bank sold defending the currency, and what is still felt - or that nothing was dealt. */
    String interventionSentence() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        List<String> did = new ArrayList<>();
        if (fx.getBoughtThisMonth() > 0) did.add("Treasury reserve purchases " + d(fx.getBoughtThisMonth()));
        if (fx.getSoldThisMonth() > 0) did.add("Treasury reserve sales " + d(fx.getSoldThisMonth()));
        if (fx.getDefenceUsd() >= .005) did.add("Central bank sales " + usd(mr().shownUsd(fx.getDefenceUsd())) + " to support " + sym());
        double felt = Math.expm1(fx.getInterventionFelt());
        boolean still = Math.abs(felt) >= .0005;
        String fading = still ? "Remaining effect · " + sym() + " " + share1(Math.abs(felt)) + (felt > 0 ? " weaker" : " stronger")
                + " · Half-life " + String.format("%.0f", ForeignAccounts.INTERVENTION_HALF_LIFE) + " months" : "";
        if (did.isEmpty()) return "No intervention this month · " + (still ? fading : "No remaining effect");
        return String.join("\n", did) + (still ? "\n" + fading : "");
    }

    /**
     * THE WORLD (WN4; pure): the dollar's own swing against every money, money running to safety, and the prices of what the city sells abroad, each
     * as what it has the currency standing at now (gated by the city's trade, as the market is); in a panic, what the city's traits make of it.
     */
    String worldSentence() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        String d = sym();
        double g = fx.gate(), loading = fx.getWorldLoading(), risk = fx.getWorldRiskOff();
        String text = "US$ cycle · " + heldWords(g * fx.getWorldCycle(), d)
                + "\nFlight to safety · " + heldWords(g * loading * risk, d)
                + "\nExport prices · " + heldWords(g * fx.getTermsOfTradeReached(), d);
        if (risk > .005 && loading < 0) text += "\nSafe haven · Strong reserves and surplus · " + d + " strengthens in a flight to safety";
        else if (risk > .005) text += "\nAt full flight to safety · " + d + " " + String.format("%.0f%%", loading * 100) + " weaker";
        if (g < .9995) text += "\nTrade weight " + String.format("%.0f%%", g * 100);
        return text;
    }

    /** THE MARKET (pure): the currency's own swing, what is left of the month's move, where it stands and how fast it fades. */
    String marketSentence() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        double swing = Math.expm1(fx.gate() * fx.getMarket());
        String stands = Math.abs(swing) < .0005 ? "No market deviation"
                : sym() + " " + share1(Math.abs(swing)) + (swing > 0 ? " weaker" : " stronger")
                  + " than fair value";
        return "Market · " + stands
                + " · Half-life ≈" + String.format("%.1f", ForeignAccounts.MARKET_HALF_LIFE / 12) + " years";
    }

    /**
     * THE HOLD (XR2; pure): what the vault did to the rate beside where the
     * float's rule put it - a peg held, a band's edge held, or the peg letting
     * go - in the month's own figures; or that nothing was held.
     */
    String holdSentence() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        String d = sym();
        if (fx.brokeThisMonth()) {
            double jump = Math.expm1(fx.getLastBreakJump());
            // The gold's own break, by its cover or by doubt (GD3; FB14: lastBreakWasGold(), since a doubt under Gold read as a peg's): the gold standard giving way, not a peg.
            boolean gold = fx.lastBreakWasGold();
            return (gold ? "Gold standard ended · " : "Peg broken · ") + fx.getLastBreakCause().words + "\n" + d + " rate "
                    + Money.write(fxRate(mr().shownLocalPerUsd(fx.getRate()))) + " · " + share1(Math.abs(jump)) + (jump >= 0 ? " weaker" : " stronger")
                    + " this month · Floating rate " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getLastBreakShadow())));
        }
        ForeignAccounts.Regime regime = fx.getRegime();
        if (regime == ForeignAccounts.Regime.GOLD) {
            // Gold is held as a band is, at the gold points (GD3): inside them nothing is held; at one the vault deals, gold first.
            boolean inside = fx.getRate() < fx.goldWeakEdge() * (1 - 1e-9) && fx.getRate() > fx.goldStrongEdge() * (1 + 1e-9);
            if (fx.isHeld() && inside) {
                return "Earlier gold point intervention · Rate " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getRate()))) + " · Floating rate "
                        + Money.write(fxRate(mr().shownLocalPerUsd(fx.getShadowRate()))) + " · Half-life ≈"
                        + String.format("%.0f", ForeignAccounts.INTERVENTION_HALF_LIFE) + " months";
            }
            return fx.isHeld()
                    ? "Held at gold point " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getRate()))) + " · Floating rate " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getShadowRate()))) + " · Gold sold first at the weak limit, bought at the strong limit."
                    : "Within gold points " + Money.write(fxRate(mr().shownLocalPerUsd(fx.goldStrongEdge()))) + " to "
                      + Money.write(fxRate(mr().shownLocalPerUsd(fx.goldWeakEdge()))) + " · No adjustment";
        }
        if (regime == ForeignAccounts.Regime.PEG) {
            // Kept in another money than the US$ (WN4b), the rate is said to be that money's peg; for the US$ the sentences are what they were.
            String to = fx.getPegAnchor() == 0 ? "" : " (anchor · " + ForeignAccounts.MONEY_NAME[fx.getPegAnchor()] + ")";
            return fx.isHeld()
                    ? "Peg held · " + d + " " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getPegRate()))) + to + " · Floating rate " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getShadowRate())))
                    : "Peg matches floating rate " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getPegRate()))) + to + " · No adjustment";
        }
        if (regime == ForeignAccounts.Regime.BAND) {
            // Inside the edges and still held (XR5): the rate is not at an edge but leans on what the vault dealt at one, which fades.
            boolean inside = fx.getRate() < fx.bandWeakEdge() * (1 - 1e-9) && fx.getRate() > fx.bandStrongEdge() * (1 + 1e-9);
            if (fx.isHeld() && inside) {
                return "Earlier band intervention · Rate " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getRate()))) + " · Floating rate "
                        + Money.write(fxRate(mr().shownLocalPerUsd(fx.getShadowRate()))) + " · Half-life ≈"
                        + String.format("%.0f", ForeignAccounts.INTERVENTION_HALF_LIFE) + " months";
            }
            return fx.isHeld()
                    ? "Held at band limit " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getRate()))) + " · Floating rate " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getShadowRate())))
                    : "Within band " + Money.write(fxRate(mr().shownLocalPerUsd(fx.bandStrongEdge()))) + " to "
                      + Money.write(fxRate(mr().shownLocalPerUsd(fx.bandWeakEdge()))) + " · No adjustment";
        }
        return "The previous regime affected last month's rate. The rate is no longer fixed.";
    }

    /** THE HOLD's (i): what it is, why the six do not stand on their own under it, and what it is outside a band and a peg. */
    static final String HOLD_INFO = "Effect of defending or abandoning a peg, exchange rate band or gold standard. Earlier interventions can still affect rates inside a band. At the weak gold point, gold is sold first.";

    /** THE MONTH'S MOVE (pure): where US$1 stood and where it stands, which the forces (and the hold, when it is a row) add up to. */
    String totalSentence() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        double now = fx.getRate(), move = fx.getLastMove(), before = now / Math.exp(move);
        if (!Double.isFinite(before) || Math.abs(move) < 5e-6) {
            return Currency.FOREIGN_SYMBOL + "1 = " + Money.write(fxRate(mr().shownLocalPerUsd(now))) + " · Unchanged";
        }
        return Currency.FOREIGN_SYMBOL + "1 · " + Money.write(fxRate(mr().shownLocalPerUsd(before))) + " → " + Money.write(fxRate(mr().shownLocalPerUsd(now)))
                + (showsHold(fx) ? " · Includes regime effect" : " · Floating rate");
    }

    /** The forces card's (i): the parts and what each is, the world's among them, and under a band or a peg the hold. */
    static final String FORCES_INFO = "Contributions sum to the monthly exchange rate change in log points. Positive values indicate a weaker currency.";

    /** ...and each force's own (i): what it is, and the dials behind it. */
    static final String TREND_INFO = "Rent weight ⅓. The exchange rate follows the smoothed parity trend one for one, without delay.";
    static final String REAL_RATE_INFO = String.format("Higher real rates attract capital and strengthen the currency. Expected gap duration %.1f years · Maximum effect ±%.0f%% · Immediate share %.0f%% · Remainder over 1–2 years", ForeignAccounts.PERSISTENCE,
            ForeignAccounts.GAP_CAP * 100, ForeignAccounts.GAP_IMPACT * 100);
    static final String BALANCE_INFO = String.format("Current and financial accounts over 12 months, excluding interventions. Deficits weaken the currency and surpluses strengthen it. Effect %.0f%% of balance/GDP · Limit ±%.0f%% · Half in month one", ForeignAccounts.BALANCE_WEIGHT * 100, ForeignAccounts.BALANCE_CAP * 100);
    static final String COVER_FORCE_INFO = String.format("Discount %.0f%% at zero reserves, falling to zero at %.0f months of import cover.",
            ForeignAccounts.RISK_PREMIUM * 100, ForeignAccounts.THIN_COVER);
    static final String INTERVENTION_INFO = String.format("Reserve purchases weaken the currency. Treasury and central bank sales strengthen it. Monthly effect %.0f%% per 1%% of annual GDP up to %.0f%% of GDP, then less per dollar. Half-life %.0f months. Pegs and bands can offset the effect.",
            ForeignAccounts.INTERVENTION_IMPACT, ForeignAccounts.INTERVENTION_LINEAR * 100,
            ForeignAccounts.INTERVENTION_HALF_LIFE);
    static final String WORLD_FORCE_INFO = String.format("US$ cycle · One for one\nFlight to safety · A few months every eight years on average. A small open economy's currency weakens by %.0f%%. Reserves offset up to %.0f points at %.0f months of cover. A surplus offsets %.0f points. With six months of cover and a surplus the currency can strengthen. Short-term foreign capital and external debt add %.0f points per fifth of annual GDP.\nExport prices · %.0f%% of the annual change, one third in each of the first %d months. Trade limits all three effects.",
            ForeignAccounts.RISK_OFF_BASE * 100, ForeignAccounts.HAVEN_PULL * 100, ForeignAccounts.HAVEN_COVER,
            ForeignAccounts.SURPLUS_PULL * 100, ForeignAccounts.EXPOSURE_WEIGHT * 20, WorldMoneys.TOT_PASS * 100, WorldMoneys.TOT_MONTHS);
    static final String MARKET_INFO = String.format("Market fluctuations follow the city seed. Monthly volatility ≈%.1f%% · Half-life %.1f years",
            ForeignAccounts.MARKET_SIGMA * 100, ForeignAccounts.MARKET_HALF_LIFE / 12);

    /** The gate's (i): what it lets through, and what it does not gate. */
    static final String GATE_INFO = String.format("Trade at %.0f%% of GDP gives full weight to market movements, real rates, the external balance and import cover. Lower trade reduces their weight proportionally. Parity and interventions retain full weight.", ForeignAccounts.OPEN_ENOUGH * 100);

    /* ------------------------------ where the fundamentals hold it ------------------------------ */

    /** One step of the build-up: its name, what it does in words (null: the name spans), the rate after it, and whether it is a result (the fair level, the rate). */
    record FairStep(String name, String what, double after, boolean total) { }

    /**
     * WHERE THE FUNDAMENTALS HOLD IT (XR1; board 1): US$1 in the city's money
     * built up step by step - parity, the real rate, the vault's cover, the
     * balance, parity's trend ahead of (or behind) the month's parity, which
     * makes the fair level; then the market's swing, and any dealing still
     * felt, which make the rate - each with what it does in words, a thin bar
     * on a log scale, and the rate after it; and how fast a swing fades.
     */
    VBox fundamentalsCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        boolean narrow = ui.narrowNow();
        List<FairStep> steps = fx.isPinned() ? null : fairSteps();
        double base = steps == null ? 1 : fairBase(steps);
        String hint = Currency.FOREIGN_SYMBOL + "1 in " + sym();
        String barsStart = "Log scale from " + Money.write(fxRate(mr().shownLocalPerUsd(base)));
        // UX12: in the panel the title has its line, the quiet words are under it and the note on the bars is behind the (i).
        VBox c = narrow ? card(cardHead(Icons.EXCHANGE, Palette.MONEY, "EXCHANGE RATE FUNDAMENTALS",
                        steps == null ? FUNDAMENTALS_INFO : FUNDAMENTALS_INFO + "\n\n" + barsStart, null), quiet(hint))
                : card(cardHead(Icons.EXCHANGE, Palette.MONEY, "EXCHANGE RATE FUNDAMENTALS", FUNDAMENTALS_INFO, quiet(hint)));
        if (steps == null) {
            c.getChildren().add(Kept.scope("pinned", () -> said("Rate fixed · Estimated fair value "
                    + sym() + " " + Money.write(fxRate(mr().shownLocalPerUsd(fx.getFairLevel()))) + " per " + Currency.FOREIGN_SYMBOL + ".",
                    null)));
            return c;
        }
        c.getChildren().add(Kept.scope("table", () -> narrow ? fairRows(steps, base) : fairTable(steps, base)));
        if (!narrow) c.getChildren().add(Kept.scope("bars start", () -> muted(barsStart)));
        c.getChildren().add(Kept.scope("fade", () -> line(fadeSentence(), null)));
        return c;
    }

    /**
     * The steps in the panel (UX12): a step a row - its name, its (i) holding what it does, the rate after it at the right - and under it
     * its thin bar on the same log scale across the card. The steps are a table of rates, not a waterfall of amounts, so WalkRows is not it.
     */
    Node fairRows(List<FairStep> steps, double base) {
        double hi = base;
        for (FairStep r : steps) if (r.after() > 0) hi = Math.max(hi, r.after());
        double span = Math.log(hi / base);
        VBox rows = Kept.column(7);
        int at = 0;
        for (FairStep r : steps) {
            int place = at++;
            rows.getChildren().add(Kept.scope("step:" + place + (r.what() == null ? "/plain" : ""), () -> {
                Label name = r.total() ? wordsIn(r.name(), Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD))
                        : words(r.name(), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
                HBox.setHgrow(name, Priority.ALWAYS);
                name.setMaxWidth(Double.MAX_VALUE);
                Label after = figure(Money.write(fxRate(mr().shownLocalPerUsd(r.after()))), Palette.SIZE_LABEL + 1, r.total() ? Palette.TEXT_HEAD : Palette.TEXT_LABEL);
                HBox head = Kept.row(Palette.GAP, name);
                if (r.what() != null) head.getChildren().add(Kept.scope("info", () -> infoButton(r.what(), true)));
                head.getChildren().add(after);
                head.setAlignment(Pos.CENTER_LEFT);
                double len = r.after() > 0 && span > 0 ? Math.max(0, Math.log(r.after() / base)) : 0;
                return Kept.column(3, head, segmentBar(List.of(Segment.of(len, r.total() ? Palette.MONEY : Palette.MONEY_LIGHT)),
                        span > 0 ? span : 1, null, 0, 8));
            }));
        }
        return rows;
    }

    /**
     * The steps from parity to the rate (pure): each computed from the model's
     * getters, the fair level reached by them and set to getFairLevel() itself
     * (they are equal but for rounding); the market's step is what the rate
     * has over the fair level once any dealing still felt is taken, so the
     * table closes on getRate() whatever the guards did. The market and the
     * dealing rows have no "what" - their name says it.
     */
    List<FairStep> fairSteps() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        double g = fx.gate();
        double trend = fx.getParityTrend();
        double parity = fx.getParity() > 0 ? fx.getParity() : trend;
        double gap = g * fx.getGapReached(), cover = g * fx.getCoverReached(), balance = g * fx.getBalanceReached();
        double afterGap = parity * Math.exp(gap);
        double afterCover = afterGap * Math.exp(cover);
        double afterBalance = afterCover * Math.exp(balance);
        double ahead = Math.log(trend / parity);
        double fair = fx.getFairLevel(), rate = fx.getRate();
        List<FairStep> out = new ArrayList<>();
        out.add(new FairStep("Parity (rent weight ⅓)", "Equal basket cost at home and abroad this month",
                parity, false));
        out.add(new FairStep("+ Real interest rate", overUnder(fx.getRealRateDifferential()) + " · " + heldWords(gap, sym()), afterGap, false));
        out.add(new FairStep("+ Import cover", coverPhrase(fx) + " · " + heldWords(cover, sym()), afterCover, false));
        out.add(new FairStep("+ External balance", balancePhrase(fx) + " · " + heldWords(balance, sym()), afterBalance, false));
        double move = Math.expm1(ahead);
        if (!(Math.abs(move) >= .0005)) {
            out.add(new FairStep("+ Parity trend", "At current parity · No effect", fair, false));
        } else {
            out.add(new FairStep("+ Parity trend",
                    (ahead > 0 ? "Above" : "Below") + " current parity · " + share1(Math.abs(move))
                            + (ahead > 0 ? " weaker" : " stronger"), fair, false));
        }
        out.add(new FairStep("= Fair value", "Fundamentals only", fair, true));
        double felt = fx.getInterventionFelt();
        boolean dealt = Math.abs(Math.expm1(felt)) >= .0005;
        double market = fair > 0 ? rate / (fair * (dealt ? Math.exp(felt) : 1)) : 1;
        double past = market - 1;
        String name = !(Math.abs(past) >= .0005) ? "Market at fair value"
                : "Market rate " + share1(Math.abs(past)) + (past > 0 ? " above" : " below") + " fair value";
        out.add(new FairStep(name, null, dealt ? fair * market : rate, !dealt));
        if (dealt) {
            double change = Math.expm1(felt);
            out.add(new FairStep("Remaining intervention effect " + share1(Math.abs(change)) + (change > 0 ? " weaker" : " stronger"),
                    null, rate, true));
        }
        return out;
    }

    /** Where the table's bars start: a rate of 1, or the lowest step when a step runs under it. Pure. */
    static double fairBase(List<FairStep> steps) {
        double lo = 1;
        for (FairStep r : steps) if (r.after() > 0) lo = Math.min(lo, r.after());
        return lo;
    }

    /** The steps as a table: step, what it does, a thin bar from `base` on a log scale, and the rate after it. */
    Node fairTable(List<FairStep> steps, double base) {
        GridPane g = Kept.grid();
        g.setHgap(14);
        g.setVgap(8);
        javafx.scene.layout.ColumnConstraints stepCol = new javafx.scene.layout.ColumnConstraints(190, 250, 320);
        javafx.scene.layout.ColumnConstraints whatCol = new javafx.scene.layout.ColumnConstraints(120, 400, Double.MAX_VALUE);
        whatCol.setHgrow(Priority.ALWAYS);
        javafx.scene.layout.ColumnConstraints barCol = new javafx.scene.layout.ColumnConstraints(100, 220, 260);
        javafx.scene.layout.ColumnConstraints rateCol = new javafx.scene.layout.ColumnConstraints(90, 110, 140);
        Kept.columns(g).addAll(stepCol, whatCol, barCol, rateCol);
        g.add(muted("Factor"), 0, 0);
        g.add(muted("Effect"), 1, 0);
        Label heading = muted(Currency.FOREIGN_SYMBOL + "1");
        GridPane.setHalignment(heading, javafx.geometry.HPos.RIGHT);
        g.add(heading, 3, 0);
        double hi = base;
        for (FairStep r : steps) if (r.after() > 0) hi = Math.max(hi, r.after());
        double span = Math.log(hi / base);
        int row = 1;
        for (FairStep r : steps) {
            int at = row;
            final double barSpan = span;
            // Kept (KP6): a row a step, a scope keyed by its place and whether its name spans the "what" column (a spanning label keeps its
            // span: GridPane.add() does not set it back), so a step that gains or loses its words is made afresh.
            Kept.scope("step:" + (row - 1) + (r.what() == null ? "/span" : ""), () -> {
                String tone = r.total() ? Palette.TEXT_HEAD : Palette.TEXT_LABEL;
                Label step = r.total() ? wordsIn(r.name(), Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD))
                        : words(r.name(), Palette.SIZE_LABEL + 1, tone);
                if (r.what() == null) {
                    g.add(step, 0, at, 2, 1);
                } else {
                    g.add(step, 0, at);
                    g.add(words(r.what(), Palette.SIZE_LABEL, Palette.TEXT_MUTED), 1, at);
                }
                double len = r.after() > 0 && barSpan > 0 ? Math.max(0, Math.log(r.after() / base)) : 0;
                Node bar = segmentBar(List.of(Segment.of(len, r.total() ? Palette.MONEY : Palette.MONEY_LIGHT)),
                        barSpan > 0 ? barSpan : 1, null, 0, 8);
                GridPane.setValignment(bar, javafx.geometry.VPos.CENTER);
                g.add(bar, 2, at);
                Label after = figure(Money.write(fxRate(mr().shownLocalPerUsd(r.after()))), Palette.SIZE_LABEL + 1, r.total() ? Palette.TEXT_HEAD : Palette.TEXT_LABEL);
                GridPane.setHalignment(after, javafx.geometry.HPos.RIGHT);
                g.add(after, 3, at);
            });
            row++;
        }
        return g;
    }

    /** How fast a market swing fades, and where it would be halfway back (pure): the rate halfway to the fair level in logs, by the half-life's month. */
    String fadeSentence() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        double fair = fx.getFairLevel(), rate = fx.getRate();
        String years = String.format("%.1f", ForeignAccounts.MARKET_HALF_LIFE / 12);
        if (!(fair > 0) || !(rate > 0) || Math.abs(rate / fair - 1) < .0005) {
            return "Market half-life ≈" + years + " years · At fair value";
        }
        double half = fair * Math.exp(Math.log(rate / fair) / 2);
        int by = ui.game.getMonth() + (int) ForeignAccounts.MARKET_HALF_LIFE;
        return "Market half-life ≈" + years + " years · Halfway rate ≈" + Money.write(fxRate(mr().shownLocalPerUsd(half))) + " by month " + String.format("%,d", by) + " if fair value stays constant";
    }

    /** The steps card's (i): how to read the table. */
    static final String FUNDAMENTALS_INFO = "Each row shows the adjusted rate. Longer bars mean a weaker currency. Fair value includes the parity trend, real rates, import cover, external balance and global factors. Market movements and interventions determine the floating rate.";

    /** THE RULE, folded at the page's foot: the exchange rate formula and its inputs. */
    static final String RULE = String.format("Float = parity trend × fundamentals × market × intervention\n"
            + "Parity · Rent cap ⅓ · Full trend · Immediate response %.0f%% · Slope ≈%.0f months\n"
            + "Real rate gap · %.1f years · Limit ±%.0f%% · %.0f%% now, rest over 1–2 years\n"
            + "External balance · %.0f%% of annual balance/GDP · Limit ±%.0f%%\n"
            + "Reserve discount · %.0f%% at zero reserves, zero at %.0f months of imports\n"
            + "Market · Half-life %.1f years · Monthly volatility ≈%.1f%%\n"
            + "Intervention · %.0f%% per 1%% of annual GDP up to %.0f%% monthly, then less · Half-life %.0f months\n"
            + "Markets and fundamentals · Full weight at trade of %.0f%% of GDP, proportional below",
            ForeignAccounts.TREND_LEVEL * 100, 1 / ForeignAccounts.TREND_SLOPE, ForeignAccounts.PERSISTENCE,
            ForeignAccounts.GAP_CAP * 100, ForeignAccounts.GAP_IMPACT * 100, ForeignAccounts.BALANCE_WEIGHT * 100,
            ForeignAccounts.BALANCE_CAP * 100, ForeignAccounts.RISK_PREMIUM * 100, ForeignAccounts.THIN_COVER,
            ForeignAccounts.MARKET_HALF_LIFE / 12, ForeignAccounts.MARKET_SIGMA * 100, ForeignAccounts.INTERVENTION_IMPACT,
            ForeignAccounts.INTERVENTION_LINEAR * 100, ForeignAccounts.INTERVENTION_HALF_LIFE, ForeignAccounts.OPEN_ENOUGH * 100);

    /** A fraction as a signed per cent to three places, with a true minus: "−0.229%". */
    static String signedPct3(double v) {
        double shown = unsigned0(v * 100, 3);
        return Formats.INSTANCE.change(shown / 100, 0, shown == 0 ? "%.3f%%" : "%+.3f%%").replace('-', '−');
    }

    /* ------------------------------ what the rate is doing ------------------------------ */

    /** THE DOLLAR DEBT (the spec's Q4): owed abroad in US$, what that is at this rate, and what the currency did to it - or one line when nothing is owed. */
    VBox dollarDebtCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        // UX12: in the panel a debt that is nothing is one line, with no head over it.
        if (ui.narrowNow() && !(fx.getForeignDebt() > 0)) {
            return Kept.scope("one line", () -> card(said("No foreign debt",
                    "Nothing is owed abroad, so the rate cannot make the city's debt bigger. It still decides what imports "
                            + "cost and what exports earn.")));
        }
        VBox c = card(cardHead(Icons.PAPER, Palette.MONEY, "THE DOLLAR DEBT", null, null));
        if (!(fx.getForeignDebt() > 0)) {
            c.getChildren().add(Kept.scope("nothing owed", () -> line("No foreign debt",
                    "Nothing is owed abroad, so the rate cannot make the city's debt bigger. It still decides what imports "
                            + "cost and what exports earn.")));
            return c;
        }
        c.getChildren().add(cardLine("owed abroad", usdFull(mr().shownUsd(fx.getForeignDebtUsd())), null));
        c.getChildren().add(cardLine("which at this rate is", dFull(fx.getForeignDebt()), null));
        // CD9 (CD8-R, 2026-11-08): the booked line (a gain positive), not ForeignAccounts' second figure; shown dearer-positive as before.
        double moved = -ui.game.getEconomyManager().getNationalAccounts().getDebtExchangeGain();
        double sinceFounding = -ui.game.debtExchangeSinceFounding();
        if (Math.abs(moved) > Money.foldAt(.005)) {
            c.getChildren().add(cardLine("the currency moved it this month by", signedFull(moved), null,
                    moved > 0
                            ? "Dearer this month, and nobody was paid a cent for it. That is what a devaluation does to a "
                              + "country that borrowed in somebody else's money."
                            : "Cheaper this month — the same paper, a stronger currency. It works both ways and it is not "
                              + "income either way."));
        }
        if (Math.abs(sinceFounding) > Money.foldAt(.005)) {
            c.getChildren().add(cardLine("since founding, the currency has " + (sinceFounding > 0 ? "added" : "taken off"),
                    dFull(Math.abs(sinceFounding)), null));
        }
        c.getChildren().add(doorPill("Finances · home & abroad", Icons.FINANCES, Palette.MONEY,
                () -> ui.financesScreen.open("The position", "Home & abroad", null)));
        return c;
    }

    /** THE VAULT (E2): its dollars, what they are worth at this rate, and what the currency did to them - a door to The reserves. */
    VBox vaultCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        // UX12: in the panel a vault with no dollars in it is one line, not two of nothing.
        if (ui.narrowNow() && !(fx.getReservesUsd() > 0)) {
            return Kept.scope("one line", () -> card(cardHead(Icons.SAFE, Palette.MONEY, "THE VAULT", VAULT_MOVED_INFO, null),
                    muted("The vault holds no dollars."), doorPill("The reserves", Icons.SAFE, Palette.MONEY, () -> open(RESERVES))));
        }
        VBox c = card(cardHead(Icons.SAFE, Palette.MONEY, "THE VAULT", VAULT_MOVED_INFO, null),
                cardLine("in the vault", usdFull(mr().shownUsd(fx.getReservesUsd())), null),
                cardLine("Local value", dFull(fx.getReserves()), null));
        if (Math.abs(fx.getLastVaultRevaluation()) > Money.foldAt(.005)) {
            c.getChildren().add(cardLine("the currency moved it this month by", signedFull(fx.getLastVaultRevaluation()), null));
        }
        // XR4: the balances earn their central banks' rates; the yield, struck on the dollars the earning balances were worth.
        if (Math.abs(fx.getVaultInterestUsd()) > .005) {
            c.getChildren().add(cardLine("Average annual yield", ratePct(fx.getVaultYield()), null));
        }
        c.getChildren().add(doorPill("The reserves", Icons.SAFE, Palette.MONEY, () -> open(RESERVES)));
        return c;
    }

    /** What the currency does to the vault (the spec's E2 note, both ways). */
    static final String VAULT_MOVED_INFO = "The vault is kept in dollars, so its dollar figure stays put and its local figure "
            + "moves with the rate - booked as a line of its own. The currency falling makes the same dollars worth more at "
            + "home: nobody was paid anything, it is not cash until they are sold, and a sale is at that day's rate. It is "
            + "what a reserve is for. The currency rising makes them fetch less; nothing was spent and nothing left the vault.";

    /* =====================================================================
       UX22: The reserves is no page either: whoseCard, leaveCard, movedCard and the exchange are the vault page's (vaultPage()), and the
       cover card (the cover and the floor's chip) is written above, with the floor.

       THE RESERVES (0.7.35; "What is yours", "Cover" and "Exchange" until then)

       What does the treasury hold, whose is it, and how long would it last?
       WHOSE IT IS: the vault as one bar with the claims against it - the
       dollar paper, the money parked in the bank - eaten out of it, and what
       is the city's own; beside it HOW LONG IT WOULD LAST: months of
       imports on a gauge, and what three months would need. Then the money
       that can leave on no notice, and what else moved the vault this month
       - the currency, the defence, the land office. Then the exchange: cash
       into the vault, or the vault into cash, with what it would do to the
       cover before the button is pressed.
       ===================================================================== */

    /**
     * WHOSE IT IS: the claim bar - the dollar paper in the money blue's dark
     * step, the parked money sand, the city's own in the money blue (B7:
     * they were amber, red and green, verdicts on parts of one pot) - and a
     * line a part in D$ and US$; the treasury's position (B12: "Net
     * position" spoke of the vault and left out the D$182.9B the firms and
     * households hold abroad, which is a door now).
     */
    VBox whoseCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        CapitalFlows hot = ui.game.getCapitalFlows();
        double gross = fx.getReserves(), debt = fx.getForeignDebt(), parked = hot.getStock();
        double wholesale = ui.game.getBank().getForeignWholesale();
        double own = ui.game.getOwnReserves();
        VBox c = card(cardHead(Icons.SAFE, Palette.MONEY, "RESERVE OWNERSHIP", ONE_POT_INFO, null));
        if (gross <= 0 && debt <= 0 && parked <= 0 && wholesale <= 0) {
            c.getChildren().add(Kept.scope("empty", () -> line("The vault is empty and nothing is owed abroad.",
                    "The vault is empty and nothing is owed abroad. Export earnings go to the firms that earned them — a "
                            + "treasury holds foreign money only if it has bought some, or borrowed it abroad.")));
            return c;
        }
        c.getChildren().add(Kept.scope("claims", () -> claimBar(gross, debt, parked, wholesale, own)));
        // UX12: in the panel a line that is nothing is left out.
        boolean narrow = ui.narrowNow();
        if (!narrow || gross > 0) c.getChildren().add(Kept.scope("row:vault", () -> cardLine("in the vault", usd(mr().shownUsd(fx.getReservesUsd())) + " · " + d(gross), null)));
        if (!narrow || debt > 0) c.getChildren().add(Kept.scope("row:paper", () -> cardLine(CITY_DEBT, d(debt) + (debt > 0 ? " · " + usd(mr().shownUsd(fx.getForeignDebtUsd())) : ""), null)));
        if (!narrow || parked > 0) c.getChildren().add(Kept.scope("row:parked", () -> cardLine(FOREIGN_DEPOSITS, d(parked), null)));
        if (!narrow || wholesale > 0) c.getChildren().add(Kept.scope("row:wholesale", () -> cardLine(WHOLESALE_DEBT, d(wholesale), null)));
        if (!narrow || own != 0) c.getChildren().add(Kept.scope("row:own", () -> cardLine("Net reserves", d(own) + (own > 0 ? " · " + usd(mr().shownUsd(fx.toUsd(own))) : ""),
                own < 0 ? Palette.BAD : null)));
        if (!narrow || Math.abs(fx.netForeignPosition()) >= Money.foldAt(NOTHING)) c.getChildren().add(Kept.scope("row:position", () -> cardLine("Treasury position", signedD(fx.netForeignPosition()), null,
                ONE_POT_INFO)));
        if (fx.getRepudiated() > 0) {
            c.getChildren().add(Kept.scope("row:repudiated", () -> cardLine(DEFAULTED_DEBT + " since founding", d(fx.getRepudiated()), Palette.BAD)));
        }
        // UX22: what the vault is in, in a line of its own (VaultTable has each money where it holds more than the dollar).
        if (gross > 0) c.getChildren().add(Kept.scope("in", () -> muted(vault.applies()
                ? "Other reserve assets available"
                : "Reserves " + d(gross) + " · US dollars only")));
        double elsewhere = ui.game.getHeldAbroadPrivately();
        if (elsewhere > 0) {
            c.getChildren().add(Kept.scope("elsewhere", () -> doorPill(d(elsewhere) + " held abroad by businesses and households",
                    Icons.TRADE, Palette.MONEY, () -> open(MONTH, HOLDINGS))));
        }
        return c;
    }

    /** The city's foreign debt includes other currencies converted to US dollars at current cross rates. */
    static final String CITY_DEBT = "City debt abroad", FOREIGN_DEPOSITS = "Withdrawable foreign deposits",
            WHOLESALE_DEBT = "Local wholesale bank debt", DEFAULTED_DEBT = "Defaulted foreign debt";

    /** ForeignAccounts.netForeignPosition and Game.getOwnReserves, respectively. */
    static final String ONE_POT_INFO = "Treasury position is reserves less city debt abroad. "
            + "Net reserves also deduct withdrawable foreign deposits and local wholesale bank debt.";

    /**
     * One bar of the vault with the claims against it eaten out of the left
     * (the Trade tab's since 0.7.0), at any width: drawn as one stock with
     * bites taken out, because the question is what is left; when the claims
     * run past the vault the bar is all claims and a mark says where the
     * vault ends.
     */
    static VBox claimBar(double gross, double debt, double parked, double wholesale, double own) {
        double scale = Math.max(gross, debt + parked + wholesale);
        if (!(scale > 0)) return Kept.column(0);
        String sand = Palette.CATEGORIES[4];
        List<Segment> parts = new ArrayList<>();
        if (debt > 0) parts.add(seg(debt, Palette.MONEY_DARK, CITY_DEBT + "\n" + money(debt)));
        if (parked > 0) parts.add(seg(parked, sand, FOREIGN_DEPOSITS + "\n" + money(parked)));
        if (wholesale > 0) parts.add(seg(wholesale, Palette.RAMP_REST, WHOLESALE_DEBT + "\n" + money(wholesale)));
        if (own > 0) parts.add(seg(own, Palette.MONEY, "Net reserves\n" + money(own)));
        List<Tick> ticks = List.of(new Tick(gross, Palette.TEXT_MAX, 2, "Gross reserves", "Gross reserves " + money(gross)));
        VBox box = Kept.column(4, segmentBar(parts, scale, ticks, 0, 22),
                keyRow(debt > 0 ? swatch(Palette.MONEY_DARK, CITY_DEBT) : null,
                        parked > 0 ? swatch(sand, FOREIGN_DEPOSITS) : null,
                        wholesale > 0 ? swatch(Palette.RAMP_REST, WHOLESALE_DEBT) : null,
                        own > 0 ? swatch(Palette.MONEY, "Net reserves") : null));
        return box;
    }

    /** THE MONEY THAT CAN LEAVE (the spec's C2): what is parked here, what pulls it, and what it has done before. */
    VBox leaveCard() {
        CapitalFlows hot = ui.game.getCapitalFlows();
        Bank bank = ui.game.getBank();
        Gauge g = backing();
        VBox c = card(cardHead(Icons.BANKNOTE, Palette.MONEY, "WITHDRAWABLE DEPOSITS", BACKING_INFO, null));
        if (!(hot.getStock() > 0)) {
            c.getChildren().add(Kept.scope("nothing parked", () -> line("No withdrawable foreign deposits",
                    "No immediate withdrawal risk from foreign deposits.")));
        } else {
            // Kept (KP6): the parked money's lines are a scope of their own, which a city with none parked has not.
            Kept.scope("parked", () -> {
                HBox reading = Kept.row(Palette.GAP, figure(g.reading(), 22, Palette.TEXT_HEAD), chip(g.chip(), g.chipTone()),
                        muted("backed by the vault"));
                reading.setAlignment(Pos.CENTER_LEFT);
                c.getChildren().add(reading);
                c.getChildren().add(cardLine("Bank deposits", dFull(hot.getStock()), null));
                c.getChildren().add(cardLine("Share of bank funding", share1(bank.hotFundingShare()), null));
                c.getChildren().add(cardLine("Excess return", points(hot.getSpread()), null,
                        "Local return above the world rate after risk costs."));
                c.getChildren().add(cardLine("Potential deposits", dFull(hot.getTarget()), null));
            });
        }
        Kept.scope("history", () -> {
            if (hot.getStopsSuffered() > 0) {
                c.getChildren().add(cardLine("sudden stops since founding", String.valueOf(hot.getStopsSuffered()), null));
            }
            if (hot.getPeakStock() > 0) c.getChildren().add(cardLine("Peak deposits", dFull(hot.getPeakStock()), null));
            c.getChildren().addAll(riskOffLines(hot));
        });
        return c;
    }

    /**
     * ...and what the risk-offs did to it (XR4; pure): when one has ever sent the hot money or the carry home, a line of the local money it took, the
     * months counted, and this month's share of it where this month was one. None for a city no risk-off has touched.
     */
    List<Node> riskOffLines(CapitalFlows hot) {
        List<Node> out = new ArrayList<>();
        double lifetime = hot.getRiskOffDepartedLifetime() + hot.getCarryRiskRepaidLifetime();
        if (!(lifetime > 0)) return out;
        double month = hot.getRiskOffDeparted() + hot.getCarryRiskRepaid();
        int months = hot.getRiskOffMonths();
        out.add(cardLine("risk-offs sent " + dFull(lifetime) + " home", months + (months == 1 ? " month" : " months")
                + (month > 0 ? " · " + dFull(month) + " this month" : ""), month > 0 ? Palette.WARN : null,
                String.format("At full risk aversion, %.0f%% of foreign deposits and %.0f%% of carry borrowing leave monthly. Flows scale with the shock. Lifetime totals in local currency over %d %s.", CapitalFlows.RISK_OFF_HOT_UNWIND * 100, CapitalFlows.RISK_OFF_CARRY_UNWIND * 100,
                        months, months == 1 ? "month" : "months")));
        return out;
    }

    /** One of WHAT ELSE MOVED THE VAULT's chips, worked out without drawing it (pure): its words, its colour, its (i). */
    record Moved(String words, String tone, String info) { }

    /**
     * WHAT ELSE MOVED THE VAULT (pure; the spec's E2-E5): the currency's move
     * on its dollars, the central bank's defence - amber the month it sold,
     * an event (section 5) - the land office's dollars out of it, and on a
     * young city the founders' dollars.
     */
    List<Moved> moved() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        List<Moved> out = new ArrayList<>();
        double revalued = fx.getLastVaultRevaluation();
        if (Math.abs(revalued) > Money.foldAt(.005)) {
            out.add(new Moved("the currency moved it " + signedD(revalued) + " this month", Palette.TEXT_LABEL, revalued > 0
                    ? "Weaker currency · Unrealised gain until sale"
                    : "Stronger currency · Unrealised loss, no spending or withdrawals"));
        }
        // ...AND THE MONEYS MOVING AGAINST EACH OTHER (WN4, THE VAULT IN EIGHT): the US$ the vault gained or lost because the eight moved, and the
        // holding that moved it most. None on a vault that is all US$.
        double cross = mr().shownUsd(fx.getLastVaultCrossUsd());
        if (Math.abs(cross) > .005) {
            ForeignAccounts.CrossDriver driver = fx.getLastVaultCrossDriver();
            String who = driver == null ? "" : String.format(": %s %s %.1f%% against the dollar", ForeignAccounts.MONEY_NAME[driver.index()],
                    driver.move() < 0 ? "fell" : "rose", Math.abs(driver.move()) * 100);
            out.add(new Moved("the moneys moved it by " + (cross < 0 ? "−" : "+") + usd(Math.abs(cross)) + who, Palette.TEXT_LABEL,
                    "Exchange rate changes affect the US dollar value of each reserve currency."));
        }
        // ...AND WHAT THE BALANCES EARNED (XR4, THE VAULT EARNS ITS MONEYS' RATES): each at its central bank's policy rate, kept in the vault in that
        // money, and the money that earned (or lost) most. None in a month nothing was earned: a vault that is empty, or a city with no world file.
        double interest = mr().shownUsd(fx.getVaultInterestUsd());
        if (Math.abs(interest) > .005) {
            int driver = fx.getVaultInterestDriver();
            PolicyRates policy = ui.game.getPolicyRates();
            String who = driver < 0 ? "" : policy == null || !Double.isFinite(policy.rate(driver))
                    ? ": " + ForeignAccounts.MONEY_NAME[driver] + (fx.getVaultInterestDriverUsd() < 0 ? " cost it most" : " earned most")
                    : String.format(": %s %s most, at %s", ForeignAccounts.MONEY_NAME[driver],
                            fx.getVaultInterestDriverUsd() < 0 ? "cost it" : "earned", ratePct(policy.rate(driver)));
            out.add(new Moved("the vault " + (interest < 0 ? "paid " : "earned ") + usd(Math.abs(interest)) + " in interest this month" + who,
                    Palette.TEXT_LABEL,
                    String.format("Monthly interest stays in reserves at 1/12 of each policy rate. Negative rates cost money. Gold earns nothing. No new %s. Annual yield %s · Lifetime interest %s.", sym(), ratePct(fx.getVaultYield()), usdFull(mr().shownUsd(fx.getVaultInterestUsdLifetime())))));
        }
        if (fx.getDefenceUsdLifetime() > 0) {
            out.add(new Moved(fx.getDefenceUsd() > 0
                    ? "the central bank sold " + usd(mr().shownUsd(fx.getDefenceUsd())) + " defending the currency"
                    : "the defence has sold " + usd(mr().shownUsd(fx.getDefenceUsdLifetime())) + " since founding",
                    fx.getDefenceUsd() > 0 ? Palette.WARN : Palette.TEXT_LABEL,
                    String.format("Currency defence · Sold %s this month, %s since founding. Up to %.0f%% of demand, less as reserves fall. This uses central bank capital.", usdFull(mr().shownUsd(fx.getDefenceUsd())), usdFull(mr().shownUsd(fx.getDefenceUsdLifetime())),
                            ForeignAccounts.MAX_ABSORPTION * 100)));
        }
        if (fx.getLandUsdLifetime() > 0) {
            out.add(new Moved(fx.getLandUsdFromVaultThisMonth() > 0
                    ? "land took " + usd(mr().shownUsd(fx.getLandUsdFromVaultThisMonth())) + " out of it this month"
                    : fx.getLandUsdFromVaultLifetime() > 0
                    ? "Land from reserves " + usd(mr().shownUsd(fx.getLandUsdFromVaultLifetime())) + " since founding"
                    : "Land " + usd(mr().shownUsd(fx.getLandUsdLifetime())) + " since founding · None from reserves",
                    Palette.TEXT_LABEL,
                    String.format("Land in US dollars · Month %s · Lifetime %s. From reserves %s including %s this month. Cash covers the rest at the daily rate.", usdFull(mr().shownUsd(fx.getLandUsdThisMonth())), usdFull(mr().shownUsd(fx.getLandUsdLifetime())),
                            usdFull(mr().shownUsd(fx.getLandUsdFromVaultLifetime())), usdFull(mr().shownUsd(fx.getLandUsdFromVaultThisMonth())))));
        }
        if (ui.game.getMonth() <= Game.FOUNDERS_NOTE_MONTHS && fx.getReservesUsd() > 0 && ui.game.getFoundingReserveUsd() > 0) {
            out.add(new Moved("Founding reserves " + usd(mr().shownUsd(ui.game.getFoundingReserveUsd())), Palette.TEXT_LABEL,
                    String.format("Founding reserves %s · %s per US dollar from the endowment. %s", usdFull(mr().shownUsd(ui.game.getFoundingReserveUsd())),
                            MoneyText.localRate(mr().shownLocalPerUsd(ForeignAccounts.OPENING_RATE / ui.game.getDenomination().getUnit())),
                            fx.monthlyImports() > 0
                                    ? "What the vault holds now would pay for " + coverMonths(fx.importCover())
                                      + " of what the city buys abroad."
                                    : "The city is not buying anything abroad yet.")));
        }
        return out;
    }

    VBox movedCard() {
        VBox c = card(cardHead(Icons.SAFE, Palette.MONEY, "WHAT ELSE MOVED THE VAULT", "Valuation, interest, currency defence and land purchases", null));
        List<Moved> all = moved();
        if (all.isEmpty()) {
            c.getChildren().add(Kept.scope("nothing else", () -> line("Nothing else moved it this month.", null)));
            return c;
        }
        VBox list = Kept.column(6);
        for (Moved m : all) list.getChildren().add(chipInfo(m.words(), m.tone(), m.info()));
        c.getChildren().add(list);
        return c;
    }

    /* ------------------------------ the exchange ------------------------------ */

    /** The warning past the bound (XI2): its title, its line and what sits behind its (i). */
    record PastBound(String title, String line, String whole) { }

    /**
     * The warning for an ask that takes the month's dealing past INTERVENTION_LINEAR of a year's output, or null (pure: the model's figures only). XI2: the
     * bound is on what the treasury has dealt since the last reprice with this piece on top (ForeignAccounts.yearsOfOutputWith(), the sum step 5 reads), not on
     * the piece alone - several pieces each under it cross it together - and the piece's move is what it adds to what is dealt already
     * (dealEffectOnTop()). Under a peg the rate stays at the peg and the deal moves the float's own rate behind it, which the vault then deals against (XR5);
     * under a band the rate stops at its edge once the move would carry it there.
     */
    PastBound pastBound() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        if (!(tradeExchange.amount() > 0)) return null;
        double piece = tradeBuying ? tradeExchange.amount() : -tradeExchange.amount();
        double total = Math.abs(fx.yearsOfOutputWith(piece));
        if (total <= ForeignAccounts.INTERVENTION_LINEAR) return null;
        String kind = tradeBuying ? "purchase" : "sale";
        boolean before = fx.getDealtSinceReprice() != 0;
        String size = total >= 1 ? String.format("%.1f× annual GDP", total) : String.format("%.0f%% of annual GDP", total * 100);
        String title = before ? String.format("Monthly total after %s · %s", kind, size)
                : String.format("This %s · %s", kind, size);
        String line = String.format(before ? "Monthly total above %.0f%% of annual GDP · Less impact on the %s per dollar"
                        : "Above %.0f%% of annual GDP · Less impact on the %s per dollar",
                ForeignAccounts.INTERVENTION_LINEAR * 100, sym());
        StringBuilder whole = new StringBuilder(String.format("Monthly trades up to %.0f%% of annual GDP move the rate %.0f%% per 1%% of GDP, then less per dollar. Impact halves in %.0f months. ",
                ForeignAccounts.INTERVENTION_LINEAR * 100, ForeignAccounts.INTERVENTION_IMPACT, ForeignAccounts.INTERVENTION_HALF_LIFE));
        if (before) {
            double dealt = fx.getDealtSinceReprice();
            whole.append(String.format("Already %s %s this month (%.1f%% of annual GDP). ",
                    dealt > 0 ? "bought" : "sold", d(Math.abs(dealt)), Math.abs(fx.dealtYears()) * 100));
        }
        String own = before ? "Additional trade" : "This trade";
        String mult = (fx.dealEffectOnTop(piece) >= 0 ? "×" : "÷") + String.format("%.1f", fx.dealFactor(piece));
        String fades = String.format("Half-life %.0f months", ForeignAccounts.INTERVENTION_HALF_LIFE);
        ForeignAccounts.Regime regime = fx.getRegime();
        if (regime == ForeignAccounts.Regime.PEG) {
            whole.append(String.format("Peg %s · %s · Floating rate ≈%s. Reserve trades defend the peg until reserves hit the floor.",
                    Money.write(fxRate(mr().shownLocalPerUsd(fx.rateAfterDeal(piece)))), own, mult));
        } else if (regime == ForeignAccounts.Regime.BAND && fx.regimeHoldsDeal(piece)) {
            whole.append(String.format("Band limit %s · %s · Floating rate ≈%s. Reserves absorb the difference.", Money.write(fxRate(mr().shownLocalPerUsd(fx.rateAfterDeal(piece)))), own, mult));
        } else if (regime == ForeignAccounts.Regime.BAND) {
            whole.append(String.format("Within band · %s ≈%s (%s per %s) to %s · %s",
                    own, mult, sym(), Currency.FOREIGN_SYMBOL, Money.write(fxRate(mr().shownLocalPerUsd(fx.rateAfterDeal(piece)))), fades));
        } else if (regime == ForeignAccounts.Regime.GOLD && fx.regimeHoldsDeal(piece)) {
            // Gold is a band at the gold points (GD3): a purchase of dollars weakens the rate, and what the vault sells to hold it is gold first; a sale strengthens it, and the vault takes gold in.
            whole.append(String.format("Gold point %s · %s · Floating rate ≈%s · %s", Money.write(fxRate(mr().shownLocalPerUsd(fx.rateAfterDeal(piece)))), own, mult,
                    piece > 0 ? "Gold sold first · Cover falls" : "Gold inflow"));
        } else if (regime == ForeignAccounts.Regime.GOLD) {
            whole.append(String.format("Within gold points · %s ≈%s (%s per %s) to %s · %s",
                    own, mult, sym(), Currency.FOREIGN_SYMBOL, Money.write(fxRate(mr().shownLocalPerUsd(fx.rateAfterDeal(piece)))), fades));
        } else {
            whole.append(String.format("%s ≈%s (%s per %s) · %s", own, mult, sym(), Currency.FOREIGN_SYMBOL, fades));
        }
        return new PastBound(title, line, whole.toString());
    }

    /** What a press on the exchange's button says (pure: the probe reads it): GO with the amount; CHOOSE with nothing asked yet - a press asks the smallest step and prices it, and never trades. */
    Press exchangePress() {
        int money = ForeignAccounts.moneyIndex(tradeMoney);
        String plural = money < 0 ? null : ForeignAccounts.MONEY_PLURAL[money];
        if (tradeExchange.amount() <= 0) {
            return new Press(Look.CHOOSE, plural != null ? (tradeBuying ? "Buy " : "Sell ") + plural
                    : tradeBuying ? "Buy foreign money" : "Sell foreign money", "Enter amount");
        }
        return new Press(Look.GO, tradeBuying ? "Buy " + d(tradeExchange.amount()) + " of " + (plural != null ? plural : "foreign money")
                : "Sell " + d(tradeExchange.amount()) + " of " + (plural != null ? plural : "the vault"), tradeBuying
                ? "cash out of the treasury, " + usd(mr().shownUsd(ui.game.getForeignAccounts().toUsd(tradeExchange.amount()))) + " into the vault"
                        + (plural != null ? ", as " + plural : "")
                // Under gold (GD3) a sale of the vault's largest money ships the gold first, whatever else the vault holds (ForeignAccounts.vaultRemove()).
                : usd(mr().shownUsd(ui.game.getForeignAccounts().toUsd(tradeExchange.amount()))) + " out of the vault"
                        + (money < 0 && ui.game.getForeignAccounts().getRegime() == ForeignAccounts.Regime.GOLD ? ", gold first" : "") + ", cash into the treasury");
    }

    /**
     * The names on the exchange's chips (WN4), in ForeignAccounts' order: WorldMoneys.EIGHT's, then gold's (GD2, the ninth, in ounces).
     */
    static final String[] MONEY_CHIP = {"US$", "Euro", "Yen", "Pound", "Yuan", "C$", "A$", "Franc", "Gold"};

    /**
     * A balance of one of the nine in its own money, abbreviated and marked: "€3.4M". Gold's (GD2) is thousands of troy ounces, written as the
     * others' figures are, with " oz" after and no sign: "12.3k oz", "1.2M oz".
     */
    static String ownMoney(int k, double thousands) {
        return k == ForeignAccounts.GOLD ? marked("", money(thousands)) + " oz" : marked(ForeignAccounts.markOf(k), money(thousands));
    }

    /** Gold's price this month, US$ an ounce (ForeignAccounts.getMoneyUsd(GOLD)), as the screens say it: "US$20.67 an ounce", or with the unit "oz", "US$20.67 an oz". */
    static String goldPrice(double usdPerOunce, String unit) {
        return Currency.FOREIGN_SYMBOL + String.format("%,.2f an %s", usdPerOunce, unit);
    }

    /**
     * THE MONEY PICKER (WN4, under the toggle): "By the mix" when buying and "The largest" when selling, then the eight that have a rate
     * this month (just the US$ with no world file), and Gold last when it has a price (GD2: gold is bought by name, as the dollars are).
     * The chosen one is what a press deals in (tradeMoney, null for the first chip).
     */
    FlowPane moneyPicker(ForeignAccounts fx) {
        String first = tradeBuying ? "By the mix" : "The largest";
        List<String> names = new ArrayList<>();
        names.add(first);
        for (int k = 0; k < ForeignAccounts.MONEYS; k++) if (fx.hasRate(k)) names.add(MONEY_CHIP[k]);
        int now = ForeignAccounts.moneyIndex(tradeMoney);
        FlowPane strip = Kept.scope("money picker", () -> chipStrip(names.toArray(new String[0]), now < 0 ? first : MONEY_CHIP[now],
                Palette.SIZE_LABEL, pick -> {
                    tradeMoney = null;
                    for (int k = 0; k < ForeignAccounts.MONEYS; k++) if (MONEY_CHIP[k].equals(pick)) tradeMoney = ForeignAccounts.codeOf(k);
                    showForeignMenu();
                }));
        strip.setAlignment(Pos.CENTER_LEFT);
        return strip;
    }

    /**
     * THE RESERVE MIX (WN4, D20): where a purchase of the treasury's, the strong edge's or a peg's goes - All US$ (the default), Match our
     * trade, or Choose - read from and written to ForeignAccounts; under Choose nine rows of the money (the eight, then gold: no interest, GD2), its share and
     * two small buttons, the model keeping the shares at 100%; (what the vault holds in each money is VaultTable's card, since WN6). Empty where
     * no money but the dollar has a rate and the vault holds nothing else: there is nothing to mix.
     */
    VBox reserveMix(ForeignAccounts fx) {
        boolean others = false;
        for (int k = 1; k < ForeignAccounts.MONEYS; k++) others |= fx.hasRate(k) || fx.getHolding(k) > 0;
        VBox box = Kept.column(6);
        if (!others) return box;
        box.getChildren().add(words("PURCHASE ALLOCATION", Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        ForeignAccounts.Mix[] mixes = ForeignAccounts.Mix.values();
        String[] names = new String[mixes.length];
        for (int i = 0; i < names.length; i++) names[i] = mixes[i].words;
        FlowPane strip = Kept.scope("mixes", () -> chipStrip(names, fx.getReserveMix().words, Palette.SIZE_LABEL, pick -> {
            for (ForeignAccounts.Mix m : mixes) if (m.words.equals(pick)) fx.setReserveMix(m);
            showForeignMenu();
        }));
        strip.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().add(strip);
        if (fx.getReserveMix() == ForeignAccounts.Mix.CHOSEN) {
            double[] shares = fx.getChosenShares();
            for (int k = 0; k < ForeignAccounts.MONEYS; k++) {
                final int money = k;
                // Kept (KP6): a row a money, a scope keyed by it.
                box.getChildren().add(Kept.scope("mix:" + k, () -> {
                    Label name = words(ForeignAccounts.MONEY_PLURAL[money].substring(0, 1).toUpperCase() + ForeignAccounts.MONEY_PLURAL[money].substring(1)
                            + (!fx.hasRate(money) ? " (no rate yet)" : money == ForeignAccounts.GOLD ? " (no interest)" : ""), Palette.SIZE_LABEL, fx.hasRate(money) ? Palette.TEXT_LABEL : Palette.TEXT_MUTED);
                    HBox.setHgrow(name, Priority.ALWAYS);
                    name.setMaxWidth(Double.MAX_VALUE);
                    HBox row = Kept.row(Palette.GAP, name, figure(String.format("%.0f%%", shares[money] * 100), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD),
                            stepChip("−5", () -> {
                                fx.shiftChosen(money, -.05);
                                showForeignMenu();
                            }, true),
                            stepChip("+5", () -> {
                                fx.shiftChosen(money, .05);
                                showForeignMenu();
                            }, false));
                    row.setAlignment(Pos.CENTER_LEFT);
                    return row;
                }));
            }
        }
        // The "held: ..." line this ended with is IN THE VAULT, IN EIGHT MONEYS' table now (WN6, VaultTable).
        return box;
    }

    /** The exchange's "to N months" steps (pure, D12): buying and short, each cover line the cash can reach, as {months, local money}; the shares, all of it and clear are the card's own. */
    List<double[]> exchangeSteps(double ceiling) {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        List<double[]> out = new ArrayList<>();
        if (tradeBuying && fx.monthlyImports() > 0) {
            double thin = fx.toCover(ForeignAccounts.THIN_COVER), comfortable = fx.toCover(ForeignAccounts.COMFORTABLE_COVER);
            if (thin > 0 && thin <= ceiling) out.add(new double[] {ForeignAccounts.THIN_COVER, thin});
            if (comfortable > 0 && comfortable <= ceiling) out.add(new double[] {ForeignAccounts.COMFORTABLE_COVER, comfortable});
        }
        return out;
    }

    /**
     * BUY OR SELL FOREIGN MONEY (the Exchange page until 0.7.35): the toggle,
     * the first sentence with the rest behind the (i), what can be spent or
     * sold, the ask and its steps, what it would do - before and after, the
     * cover on a bullet bar against THIN_COVER - and the button, 0.7.34's
     * action button in the money blue. Selling under THIN_COVER months keeps
     * its alert: it is the moment of choice.
     */
    VBox exchangeCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        FlowPane toggle = Kept.scope("toggle", () -> chipStrip(new String[] {"Buy reserves", "Sell reserves"},
                tradeBuying ? "Buy reserves" : "Sell reserves", Palette.SIZE_LABEL, pick -> {
                    boolean nowBuying = pick.startsWith("Buy");
                    if (nowBuying != tradeBuying) { tradeExchange = MoneyDraft.NONE; tradeMoney = null; }
                    tradeBuying = nowBuying;
                    showForeignMenu();
                }));
        boolean narrow = ui.narrowNow();
        toggle.setAlignment(narrow ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        // UX12: in the panel the title is alone on its line and the toggle is under it.
        VBox c = narrow ? card(cardHead(Icons.EXCHANGE, Palette.MONEY, "RESERVE TRADES", null, null), toggle)
                : card(cardHead(Icons.EXCHANGE, Palette.MONEY, "RESERVE TRADES", null, toggle));
        if (fx.getBoughtThisMonth() > 0 || fx.getSoldThisMonth() > 0) {
            c.getChildren().add(Kept.scope("this month", () -> chips(
                    fx.getBoughtThisMonth() > 0 ? Kept.scope("bought", () -> chip("bought " + d(fx.getBoughtThisMonth()) + " this month", Palette.MONEY)) : null,
                    fx.getSoldThisMonth() > 0 ? Kept.scope("sold", () -> chip("sold " + d(fx.getSoldThisMonth()) + " this month", Palette.MONEY)) : null)));
        }
        // THE MONEY AND THE MIX (WN4): a money that has lost its rate is no longer the one dealt in.
        int money = ForeignAccounts.moneyIndex(tradeMoney);
        if (money >= 0 && !fx.hasRate(money)) {
            tradeMoney = null;
            money = -1;
        }
        c.getChildren().add(moneyPicker(fx));
        VBox mixBox = Kept.scope("mix", () -> reserveMix(fx));
        if (!mixBox.getChildren().isEmpty()) c.getChildren().add(mixBox);
        double ceiling = tradeBuying ? Math.max(0, ui.game.getCash())
                : money < 0 ? fx.sellableReserves() : fx.sellableReserves(tradeMoney);
        tradeExchange = tradeExchange.with(Math.max(0, Math.min(tradeExchange.amount(), ceiling)));
        final int moneyAt = money;
        c.getChildren().add(cardLine(tradeBuying ? "the treasury holds"
                : money < 0 ? "the vault holds" : "the vault holds in " + ForeignAccounts.MONEY_PLURAL[money], dFull(ceiling), null));
        if (ceiling <= 0) {
            c.getChildren().add(Kept.scope("nothing to deal", () -> line(tradeBuying ? "No treasury cash to buy reserves" : moneyAt < 0 ? "No reserves to sell"
                            : "The vault holds no " + ForeignAccounts.MONEY_PLURAL[moneyAt] + " to sell.",
                    tradeBuying
                            ? "Purchases require treasury cash."
                            : "Sales require reserves in the chosen currency.")));
            return c;
        }

        // Kept (KP6): the ask is a scope of its own, since the card has it (and the steps that follow it) only while there is something to deal.
        final double reach = ceiling;
        final int drawn = ui.game.moneyEpoch();   // the steps and the reach are this draw's money (REV-CUR1 delta 4, 3)
        VBox askBox = Kept.scope("ask", () -> {
            Label asking = words(tradeBuying ? "HOW MUCH TO BUY" : "HOW MUCH TO SELL", Palette.SIZE_LABEL, Palette.TEXT_LABEL);
            Label ask = figure(tradeExchange.amount() <= 0 ? "nothing yet" : dFull(tradeExchange.amount()), 20,
                    tradeExchange.amount() > 0 ? Palette.TEXT_HEAD : Palette.TEXT_SPENT);
            FlowPane pick = Kept.flow(6, 6);
            for (double step : MagnitudeSteps.money(tradeExchange.amount(), 1, ui.game.getDenomination(), reach)) {
                pick.getChildren().add(stepChip("+" + d(step), () -> {
                    MoneyDraft s = tradeExchange.plus(step, Kept.pressedIn(drawn));
                    tradeExchange = s.with(Math.min(reach, s.amount()));
                    showForeignMenu();
                }, false));
            }
            for (double[] to : exchangeSteps(reach)) {
                pick.getChildren().add(stepChip(String.format("to %.0f months (%s)", to[0], d(to[1])), () -> {
                    tradeExchange = new MoneyDraft(Math.min(reach, to[1]), Kept.pressedIn(drawn));
                    showForeignMenu();
                }, false));
            }
            pick.getChildren().add(stepChip("all of it", () -> {
                tradeExchange = new MoneyDraft(reach, Kept.pressedIn(drawn));
                showForeignMenu();
            }, false));
            pick.getChildren().add(stepChip("clear", () -> {
                tradeExchange = MoneyDraft.NONE;
                showForeignMenu();
            }, true));
            return Kept.column(4, asking, ask, pick);
        });

        ActionButton button = actionButton(Icons.EXCHANGE, Palette.MONEY, ACTION_TALL, exchangePress(), null);
        int epoch = ui.game.moneyEpoch();   // the ceiling and the amount are this draw's money (REV-CUR1 delta 3, A): the press moves the sum drawn,
        MoneyDraft asked = tradeExchange;   // as the press took it (delta 5)
        button.onPress(() -> {
            int in = Kept.pressedIn(epoch);
            if (asked.amount() <= 0) {
                List<double[]> to = exchangeSteps(ceiling);
                tradeExchange = new MoneyDraft(Math.min(ceiling, to.isEmpty() ? ceiling * .05 : Math.min(ceiling * .05, to.get(0)[1])), in);   // the press's: one taken before a reform puts back nothing
                showForeignMenu();
                return;
            }
            if (tradeBuying) ui.game.buyForeignCurrency(asked.pressedIn(in), tradeMoney);
            else             ui.game.sellForeignCurrency(asked.pressedIn(in), tradeMoney);
            tradeExchange = MoneyDraft.NONE;
            showForeignMenu();
        });

        if (tradeExchange.amount() <= 0) {
            c.getChildren().addAll(askBox, button);
            return c;
        }

        double sign = tradeBuying ? 1 : -1;
        double coverNow = fx.importCover(), coverAfter = fx.coverWith(sign * tradeExchange.amount());
        boolean imports = fx.monthlyImports() > 0;
        // Kept (KP6): what it would do is a scope of its own, since the card has it only once something is asked.
        VBox after = Kept.scope("would do", () -> {
            VBox box = Kept.column(6, words("WHAT IT WOULD DO", Palette.SIZE_LABEL, Palette.TEXT_LABEL),
                    cardLine("in the vault", d(fx.getReserves()) + "  →  " + d(fx.getReserves() + sign * tradeExchange.amount()), null),
                    cardLine("in the treasury", d(ui.game.getCash()) + "  →  " + d(ui.game.getCash() - sign * tradeExchange.amount()), null),
                    cardLine("import cover", imports ? coverMonths(coverNow) + "  →  " + coverMonths(coverAfter) : "nothing to cover",
                            imports ? coverTone(ForeignAccounts.coverLevel(coverAfter)) : Palette.TEXT_SPENT),
                    cardLine("in " + Currency.FOREIGN_CODE, usdFull(mr().shownUsd(fx.toUsd(tradeExchange.amount()))) + " at " + perUsd(mr().shownLocalPerUsd(fx.getRate())), null));
            if (moneyAt >= 0 && fx.getMoneyUsd(moneyAt) > 0) {
                // A named money: its own balance, in its own units, before and after.
                double ownChange = fx.toUsd(tradeExchange.amount()) / fx.getMoneyUsd(moneyAt);
                // the balance in today's units of the money (gold's is ounces: no money's unit)
                java.util.function.DoubleUnaryOperator shown = x -> moneyAt == ForeignAccounts.GOLD ? x : mr().shownIn(ForeignAccounts.codeOf(moneyAt), x);
                box.getChildren().add(2, cardLine("of which " + ForeignAccounts.MONEY_PLURAL[moneyAt], ownMoney(moneyAt, shown.applyAsDouble(fx.getHolding(moneyAt))) + "  →  "
                        + ownMoney(moneyAt, shown.applyAsDouble(Math.max(0, fx.getHolding(moneyAt) + sign * ownChange))), null));
                // Gold (GD2): the ounces above are the deal at the month's price, which is the line under them.
                if (moneyAt == ForeignAccounts.GOLD) {
                    box.getChildren().add(3, cardLine("gold's price this month", goldPrice(mr().shownUsd(fx.getMoneyUsd(ForeignAccounts.GOLD)), "ounce"), null));
                }
            }
            // Under gold (GD3) a sale of the largest money ships the gold first, and the cover goes with it.
            if (!tradeBuying && moneyAt < 0 && fx.getRegime() == ForeignAccounts.Regime.GOLD) {
                box.getChildren().add(Kept.scope("gold first", () -> muted("Gold sold first · Gold cover falls")));
            }
            if (imports) {
                box.getChildren().add(Kept.scope("cover bar", () -> bulletBar(Math.min(COVER_SCALE, coverAfter), ForeignAccounts.THIN_COVER, Palette.MONEY, 0,
                        String.format("the cover after it, against the %.0f-month line", ForeignAccounts.THIN_COVER))));
            }
            return box;
        });
        if (narrow) {
            c.getChildren().addAll(askBox, after);
        } else {
            GridPane two = equalColumns(2, 24);
            two.add(askBox, 0, 0);
            two.add(after, 1, 0);
            c.getChildren().add(two);
        }
        if (!tradeBuying && imports && coverAfter < ForeignAccounts.THIN_COVER && coverNow >= ForeignAccounts.THIN_COVER) {
            c.getChildren().add(Kept.scope("under the line", () -> actionCard(Icons.ALERT, Palette.BAD,
                    String.format("Cover would fall below %.0f months", ForeignAccounts.THIN_COVER),
                    "Currency crisis risk",
                    String.format("Below %.0f months, crisis pricing replaces trade pricing.",
                            ForeignAccounts.THIN_COVER), null)));
        }
        // XI1/XI2: the month's dealing past INTERVENTION_LINEAR of a year's output moves the rate by less for each dollar (pastBound() has the words).
        PastBound past = pastBound();
        if (past != null) {
            c.getChildren().add(Kept.scope("past the bound", () -> actionCard(Icons.ALERT, Palette.WARN, past.title(), past.line(), past.whole(), null)));
        }
        c.getChildren().add(button);
        return c;
    }

    /** Foreign claims by debtor and term (R5), and defaults since founding (R6). */
    Node claimsGrid() {
        return claimsGrid(ui.game.getForeignAccounts(), ui.game.getCapitalFlows().getStock(), ui.game.getBank().getForeignWholesale());
    }

    static Node claimsGrid(ForeignAccounts fx, double parked, double wholesale) {
        VBox column = column();
        column.getChildren().add(statementHead("Foreign debt and deposits"));
        GridPane t = grid(new double[] {214, 116, 110, 100}, rightAfterFirst(4));
        gridHead(t, "", "Amount", "Due", "Debtor");
        t.add(gridCell(CITY_DEBT, Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, 1);
        t.add(gridCell(money(fx.getForeignDebt()), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 1, 1);
        t.add(gridCell("At maturity", Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 2, 1);
        t.add(gridCell("Treasury", Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 3, 1);
        t.add(gridCell(FOREIGN_DEPOSITS, Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, 2);
        t.add(gridCell(money(parked), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 1, 2);
        t.add(gridCell("On demand", Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 2, 2);
        t.add(gridCell("Bank", Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 3, 2);
        t.add(gridCell(WHOLESALE_DEBT, Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, 3);
        t.add(gridCell(money(wholesale), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 1, 3);
        t.add(gridCell("One-year term", Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 2, 3);
        t.add(gridCell("Bank", Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 3, 3);
        column.getChildren().add(t);
        column.getChildren().add(statementNote(ONE_POT_INFO));
        if (fx.getRepudiated() > 0) {
            column.getChildren().add(statementLine(DEFAULTED_DEBT + " since founding", moneyFull(fx.getRepudiated()), Palette.BAD));
        }
        return column;
    }
}
