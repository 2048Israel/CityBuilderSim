package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.ui.Levers.DialCard;
import ham.citybuildersim.ui.Pieces.Effect;
import ham.citybuildersim.ui.Pieces.Look;
import ham.citybuildersim.ui.Pieces.Press;
import ham.citybuildersim.ui.Pieces.Segment;
import ham.citybuildersim.ui.Pieces.Slice;
import ham.citybuildersim.ui.Pieces.Step;
import ham.citybuildersim.ui.Pieces.Tick;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleFunction;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Pieces.*;
import static ham.citybuildersim.ui.Levers.*;

/**
 * The Policy tab: every number the city sets for itself - the taxes, the
 * wage floor, the price of money and the promises - each a dial with what
 * it would do beside it, on a hub of four area cards and the levers that are
 * biting, and the pages behind them, a picture a page. Since 0.7.109 (batch
 * Z2) a fifth area and card, Zoning - the city's ground, its zones and the
 * forest law - whose pages ZoningScreen draws, staged and applied through
 * this screen's set and tray.
 *
 * WHY THIS SHAPE (0.7.36). It was a 560 px statement column in a 1,270 px
 * centre: a landing of four rows and a list of flags, and behind it thirteen
 * pages, each a lever's figure in 20 px type, a paragraph, the ladder, and
 * once moved a statement of what it would do - the paragraphs most of the
 * screen. Jerus, on the screens not yet redone: "the others are still full
 * of text and the design could be more intuitive and fun". Redrawn in
 * Build's style (the project's spec-policy-0735.md): the hub's four AREA
 * CARDS, each a door with its figure and a small picture, over WHAT IS
 * BITING, a card a lever forcing someone's hand, and the decisions lately
 * made; four areas with a chip each in the head and their pages as tabs;
 * every page a picture first - the tax take as a bar, the payers ranked, the
 * wage ladder against the floor, the rates on one line, the pension's cover
 * beside a pensioner's month - and every dial a DIAL CARD (Levers.dialCard())
 * with what it does beside it, before and after, following the thumb. Every
 * paragraph is behind an (i); every old table behind "details".
 *
 * EVERY "AFTER" IS THE MODEL'S (the spec's D2). A staged set goes through a
 * detached copy of the city's policy (TaxPolicy.copy()) and its own setters,
 * and each figure is the owner's read of the copy - PolicyPreview's tax take
 * and THE BUDGET, EconomyManager's payroll lines, Unemployment's pool, the
 * bank's own rule for its savers. The screen adds nothing up.
 *
 * AND EVERY DIAL IS STILL A PROPOSAL UNTIL IT IS APPLIED (the spec's D4,
 * unchanged): the taxes' and the schools' dials stage into the tray at the
 * foot of the stage and one press applies them; the wage floor, the policy
 * rate and the promises' dials keep an Apply on their own card, as since XR2
 * (0.8.22) does each card of Money's currency page; the target
 * and since 0.7.52 how strictly the rule holds it, the central bank's
 * holdings and ceiling, the hand on the dial and the subsidies apply at
 * once; and a page change throws the staged set away.
 *
 * Split out of UserInterface on 2026-09-18. The shell reads which area and
 * page are open (policyArea, policyPage) for the rail and the scroll memory,
 * and other screens open a page by setting them and calling showPolicyMenu();
 * the transit fare on Infrastructure, and since 0.7.48 the fund's
 * withdrawal on Finances, are staged with ownLadder() and applied with
 * applyFoot(), which is why they stay here. Every dial is drawn
 * by one class, Ladder (0.7.6).
 */
final class PolicyScreen {

    /** The window this screen draws into: its game, its root, its clearMenu(). */
    private final UserInterface ui;

    /** The Zoning area's pages (0.7.109, batch Z2): drawn there, staged and applied through this screen's set and tray. */
    final ZoningScreen zoning;

    /** The Research area's pages (R5): drawn there from this screen's pool, under this screen's four figures and tray. */
    final ResearchScreen research;

    PolicyScreen(UserInterface ui) {
        this.ui = ui;
        this.zoning = new ZoningScreen(this, ui);
        this.research = new ResearchScreen(this, ui);
    }

    /** The nodes this screen made at its last draw, handed back to it at the next - zoning's pages too, which draw from it (KP6; study UP4, docs/studies/spec-screens-in-place.md). */
    final Kept.Pool pool = new Kept.Pool();

    /** Every node is made new at the next draw: another city opened (UserInterface.anotherCity()). */
    void forget() {
        pool.forget();
    }

    /** Another city opened (UserInterface.leaveTheLastCity()): nothing is staged. */
    void leaveCity() {
        dropProposal();
    }

    /* =====================================================================
       POLICY (0.7.36; redrawn by UX23): THE FRAME

       The head ("Policy" on the hub, or the breadcrumb "Policy › Taxes",
       "Policy" a way back to the hub) with the five areas as chips at its
       right (AREAS); the page, which alone scrolls (BankScreen's frame,
       0.7.33); and on the pages whose dials batch, the staged tray at the
       foot of the stage. Since UX23 the hub and the five areas open in the
       panel (Frame.policyPanel), each area one page whose rows open its
       sub-pages (Policy › Taxes › Who pays), with no tabs and no strip. The
       old doors' pages keep the old frame, wide (oldDoorPage): their tabs,
       the four figures across them (vitalCells: TAX A MONTH, THE FLOOR, THE
       POLICY RATE, PROMISES, or Zoning's own four, ZoningScreen), each a
       door - Money until UX22's dials, Zoning until UX21's Land office, and
       Wages' ladder until UX20's Education.
       ===================================================================== */

    /**
     * The areas, by what kind of lever each is - Jerus picked the grouping: the taxes, the wage floor, the bank's rules (UX23's Credit, which
     * took Money's Bank rules page), the promises and what the city's researchers have found: Research (ResearchScreen draws it). Money
     * (the policy rate, the currency, currency reform) and Zoning (the ground, the forest law; ZoningScreen draws them) have no tile and no
     * chip any more: they are the OLD DOORS below, until UX22 and UX21 draw them in the central bank's dials and the Land office.
     */
    static final String TAXES = "Taxes", WAGES = "Wages", CREDIT = "Credit", PROMISES = "Transfers", RESEARCH = "Research",
            MONEY = "Money", ZONING = "Zoning";

    /** Policy ends with these five areas, in this order: the hub's tiles and the head's chips. */
    static final String[] AREAS = {TAXES, WAGES, CREDIT, PROMISES, RESEARCH};

    /** ...and each one's icon: the coin, the staff, the safe, the people, the flask. */
    static final String[] AREA_ICONS = {Icons.COIN, Icons.STAFF, Icons.SAFE, Icons.POPULATION, Icons.FLASK};

    /**
     * The area that stays reachable only by its old doors, open(MONEY, page): Money's rate and reform landed on The dials with UX22, so their names
     * open there (onTheDials); its one page left is the currency's anchor - the peg, band or par, who buys at the strong edge, what the dial aims
     * at, the deal - which The dials' currency card opens, since nothing on The dials sets them yet. Zoning left with UX21: open(ZONING, page)
     * lands on the Land office's Zoning.
     */
    static final String[] OLD_DOORS = {MONEY};

    /** Whether an old door names Money's policy rate or its reform (or Money with no page), which are set on The dials now (UX22): open() lands there. */
    static boolean onTheDials(String area, String page) {
        return MONEY.equals(area) && !CURRENCY_PAGE.equals(page) && !BANK_RULES_PAGE.equals(page);
    }

    /** ...and the row of The dials it lands on: the reform's, or the rate's. */
    static String dialsRow(String page) {
        return REFORM_PAGE.equals(page) ? CentralDials.REFORM : CentralDials.RATE;
    }

    /**
     * Where a thing that has moved now lives: the area and page an old door's names stand for (UX23's moves, docs/studies/ux19/d/moves.md).
     * open() asks it first, and so does the draw of a door that sets policyArea and policyPage itself, so every door with today's names
     * lands where the thing is: Money's Bank rules page is Credit's, and Taxes' seven pages are its one page and its sub-pages (a tax's
     * own page is Who pays on that tax: the array has the tax as a third word). A later slice adds its move here. An area and page that
     * have not moved come back as they were.
     */
    static String[] homeOf(String area, String page) {
        if ("Promises".equals(area)) area = PROMISES;   // legacy links before WRD1-A
        if (MONEY.equals(area) && BANK_RULES_PAGE.equals(page)) return new String[] {CREDIT, BANK_RULES_PAGE};
        if (TAXES.equals(area) && page != null) {
            // Taxes' seven pages are one: Everything is the page, each tax's is Who pays on that tax (the tax is the third word), Fuel and Port dues are duties' pages.
            switch (page) {
                case "Everything": return new String[] {TAXES, POLICY_HOME};
                case "Profit": case "Sales": case "Wage": case "Property": return new String[] {TAXES, WHO_PAYS_PAGE, page};
                case "Fuel": return new String[] {TAXES, FUEL_PAGE};
                default: break;
            }
        }
        // Promises' six pages are sub-pages of its one list now, under the names they had (Pensions, Out of work, Food, Health, Schools, Subsidies):
        // each lands on its sub-page, the hub's doors ("Promises", "Food") and the old doors with them, and the area's own door on the list.
        if (PROMISES.equals(area) && page != null && !java.util.Arrays.asList(POLICY_PROMISE_PAGES).contains(page)) return new String[] {PROMISES, PROMISES_HOME};
        // Research's three pages (Overview, Funding, Found) are its one page now (UX23), whatever a door names: it lands there, at its top.
        if (RESEARCH.equals(area) && page != null && !ResearchScreen.HOME.equals(page)) return new String[] {RESEARCH, ResearchScreen.HOME};
        // The ladder's old name (UX20 moved its page to Services > Education > After school) lands on the floor, whose line is the door there.
        if (WAGES.equals(area) && page != null && !FLOOR_PAGE.equals(page)) return new String[] {WAGES, FLOOR_PAGE};
        return new String[] {area, page};
    }

    /** The area open, one of AREAS, or null for the hub. */
    String policyArea = null;                  // null is the hub
    /** The Taxes area's first page, its one page (UX23): where a door to the taxes lands, and the page the shell resets to. */
    static final String POLICY_HOME   = "Taxes";
    String policyPage = POLICY_HOME;

    /**
     * Taxes' pages (UX23): the one page, Policy > Taxes, and the four it opens from its rows and its take: who pays (the four taxes on one
     * list, by a switch), the fuel duty, the port dues and the capital gains. They are doors from the page, not tabs: the path line is the
     * way back. The old pages' names, Everything, Profit, Sales, Wage, Property, Fuel and Port dues, land by homeOf().
     */
    static final String[] POLICY_TAX_PAGES = {POLICY_HOME, "Who pays", "Fuel duty", "Port dues", "Capital gains"};
    /** Wages' page (UX23): the floor, redrawn for the panel. The qualification ladder, which sets nothing, went to Services > Education > After school (UX20). */
    static final String FLOOR_PAGE = "The floor";

    /** Whether the page open is drawn in the panel (UX23): Taxes, Wages, Credit, Promises and Research are; Money's and Zoning's pages are old doors. */
    boolean redrawn() {
        return TAXES.equals(policyArea) || CREDIT.equals(policyArea) || PROMISES.equals(policyArea) || RESEARCH.equals(policyArea) || WAGES.equals(policyArea);
    }

    /** Whether the page open is an old door's (UX23), drawn in the wide sheet: Money's and Zoning's pages. Frame.policyPanel() asks it. */
    boolean oldDoorPage() { return oldDoorPage(policyArea, policyPage); }

    /** ...and any area and page, by the name they are reached by (homeOf's answer). */
    static boolean oldDoorPage(String area, String page) {
        return java.util.Arrays.asList(OLD_DOORS).contains(homeOf(area, page)[0]);
    }

    static final String[] POLICY_WAGE_PAGES    = {FLOOR_PAGE};
    /** Money's middle page (XR2): how the D$ is held - its regime, the peg or the band, who pays at the strong edge, what the dial aims at. */
    static final String CURRENCY_PAGE = "The currency";
    /** Money's one page left (UX23 after UX22): the policy rate and the currency reform are set on The dials, and open() sends their names there (onTheDials). */
    static final String[] POLICY_MONEY_PAGES   = {CURRENCY_PAGE};
    /** The names of Money's two pages that left for The dials: their old doors land on its rows. */
    static final String RATE_PAGE = "The policy rate", REFORM_PAGE = "Currency reform";
    /** Credit's page (UX23): the bank's rules, the central bank's rules for its holdings and the rules for lending to households, moved from Money's Bank rules page; a later slice redraws it. */
    static final String BANK_RULES_PAGE = "Bank rules";
    static final String[] POLICY_CREDIT_PAGES  = {BANK_RULES_PAGE};
    /** Promises (UX23): the one page, Policy > Promises, a list by whom and the flow of its money; the six sub-pages are today's six pages, each opened from a row (or a node of the flow). */
    static final String PROMISES_HOME = PROMISES;
    static final String[] POLICY_PROMISE_PAGES = {PROMISES_HOME, "Pensions", "Out of work", "Food", "Health", "Schools", "Subsidies"};

    /** Each page's icon on its tab, in the pages' order (the crane for the port dues, FR4). */
    static final String[] TAX_ICONS = {Icons.COIN, Icons.POPULATION, Icons.ofTax("fuel"), Icons.ofTax("port"), Icons.ofTax("gains")};
    /** ...Wages' floor (the qualification ladder moved to Services > Education > After school, UX20). */
    static final String[] WAGE_ICONS = {Icons.STAFF};
    /** ...Money's one page: the two arrows for the currency (XR2). */
    static final String[] MONEY_ICONS = {Icons.EXCHANGE};
    /** ...Credit's one page: the bank. */
    static final String[] CREDIT_ICONS = {Icons.BANK};
    /** ...and the promises': the people for the list, the cane, the briefcase, food, health, the schoolhouse and the sector icon for the subsidies (the page's own list, then each row's). */
    static final String[] PROMISE_ICONS = {Icons.POPULATION, Icons.CANE, Icons.STAFF, Icons.FOOD, Icons.HEALTH, Icons.EDUCATION, Icons.SECTOR};

    /** What the player has opened - a fold, a payer's own dial, the folded zero payers - by key, so a redraw on the clock leaves it open (Land's rule: kept while the game runs, not saved; the spec's D15). */
    final Set<String> openLines = new HashSet<>();

    /** The page's scroller. */
    private javafx.scene.control.ScrollPane body;

    /** How much of the stage the fixed frame takes above the page's scroller - the head, the tabs and the four figures - until it is laid out and its own height read. */
    static final double FRAME_CHROME = 200;

    /** What the menu spends around the frame and the page: its padding over and under them and the gap between, and four pixels of slack (BankScreen's, for the same frame). */
    static final double STAGE_REST = 36;

    /** How tall the staged tray is taken to be until it is laid out. */
    static final double TRAY_CHROME = 90;

    /** The least height the page keeps over the tray, a few lines: at the smallest window, 1280 x 720, a tray of many changes needs the rest, with its fold open in the panel or stacked laid wide (REV-TXS1-B: at 220 px Apply stood 30 px under the window). */
    static final double PAGE_LEAST = 100;

    /** Whether a page is its area's own page, the one its tile opens, in an area of {@link #AREAS} (UX23): the path line ends at the area ("Policy › Wages"), as an area is one page now; a sub-page ("Policy › Taxes › Who pays") and an old door's page keep their crumb. */
    static boolean firstPage(String area, String page) {
        String[] pages = pagesOf(area);
        return java.util.Arrays.asList(AREAS).contains(area) && pages.length > 0 && pages[0].equals(page);
    }

    /** The pages of an area, in their tabs' order. */
    static String[] pagesOf(String area) {
        if (area == null) return new String[0];
        return switch (area) {
            case WAGES    -> POLICY_WAGE_PAGES;
            case CREDIT   -> POLICY_CREDIT_PAGES;
            case MONEY    -> POLICY_MONEY_PAGES;
            case PROMISES -> POLICY_PROMISE_PAGES;
            case ZONING   -> ZoningScreen.PAGES;
            case RESEARCH -> ResearchScreen.PAGES;
            default       -> POLICY_TAX_PAGES;
        };
    }

    /** ...and their icons. */
    static String[] iconsOf(String area) {
        if (area == null) return new String[0];
        return switch (area) {
            case WAGES    -> WAGE_ICONS;
            case CREDIT   -> CREDIT_ICONS;
            case MONEY    -> MONEY_ICONS;
            case PROMISES -> PROMISE_ICONS;
            case ZONING   -> ZoningScreen.PAGE_ICONS;
            case RESEARCH -> ResearchScreen.PAGE_ICONS;
            default       -> TAX_ICONS;
        };
    }

    /** The window's name for this tab while it is on show (UserInterface.currentScreen). */
    static final String SCREEN = "showPolicyMenu";

    /**
     * The tab's entry point: the hub, or the area and page open. Named for
     * the shell, which calls it from the rail, and for every screen whose
     * door sets policyArea and policyPage first.
     */
    void showPolicyMenu() {
        // Kept (KP6): the page is drawn over last time's nodes when the same screen is redrawn; the rail's own tab arrives afresh.
        ui.keepMenu(SCREEN, () -> showPolicyMenu(), pool, this::drawPage);
    }

    /**
     * The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what
     * KeptBench runs kept and built new for KeptCheck - the hub, or the area and page `policyArea` and `policyPage`
     * name (zoning's too). What the show method did before the draw (the register of dials cleared, the area and page
     * known) is done here, in the draw, so the bench's draw has it too.
     */
    void drawPage() {
        // Redrawn from scratch every pass, so the register of what is on
        // screen is too - a lever from the page before is not one to apply.
        policyLevers.clear();
        if (policyArea != null) {
            // A door that set the area and page itself (the other screens', the benches') names a thing where it was: where it is now.
            String[] home = homeOf(policyArea, policyPage);
            policyArea = home[0];
            policyPage = home[1];
            if (home.length > 2) whoTax = home[2];
            boolean known = false;
            for (String a : AREAS) known |= a.equals(policyArea);
            for (String a : OLD_DOORS) known |= a.equals(policyArea);
            if (!known) policyArea = TAXES;
            String[] pages = pagesOf(policyArea);
            boolean page = false;
            for (String p : pages) page |= p.equals(policyPage);
            if (!page) policyPage = pages[0];
        }

        // Kept (KP6): the whole page - its frame, its scroller, its page and its tray - is a scope keyed by the area and the page,
        // so another page or area shares no node with the last, and opens at its top; a month's redraw of the same page keeps
        // every node and the scroll.
        Kept.scope(policyArea == null ? "hub" : policyArea + "/" + policyPage, () -> {
            // ...the page itself in a scope of its own, so what its sections make shifts none of the frame's nodes.
            VBox page = Kept.scope("page", () -> {
                VBox p = widePage();
                // UX23, slice 18: Who pays and a promise's page dock beside the panel while it is the panel; any other page docks nothing, and leaves none docked.
                String beside = dockedPage();
                if (beside == null && ui.frame != null) ui.frame.dock.hide();
                if (policyArea == null) {
                    hubPage(p);
                } else if (beside != null) {
                    // The page under the dock is the area's own: Taxes' page, or the list by whom with the promise's row open.
                    if (PROMISES.equals(policyArea)) promisesPage(p);
                    else taxesPage(p);
                    dockPage(beside);
                } else {
                    switch (policyArea) {
                        case WAGES -> wagesPage(p);
                        // Money's one page left, the currency's anchor: its rate and reform are The dials' (UX22; open() sends their names there).
                        case MONEY -> currencyPage(p);
                        case CREDIT -> creditPage(p);
                        case RESEARCH -> research.page(p);
                        case PROMISES -> {
                            switch (policyPage) {
                                case "Schools"     -> schoolsPage(p);
                                case "Subsidies"   -> subsidyPage(p);
                                case "Out of work" -> outOfWorkPage(p);
                                case "Food"        -> foodPage(p);
                                case "Health"      -> healthPage(p);
                                case "Pensions"    -> pensionPage(p);
                                default            -> promisesPage(p);
                            }
                        }
                        default -> {
                            switch (policyPage) {
                                case WHO_PAYS_PAGE -> whoPaysPage(p);
                                case FUEL_PAGE -> fuelPage(p);
                                case PORT_DUES_PAGE -> portDuesPage(p);
                                case GAINS_PAGE -> gainsPage(p);
                                default -> taxesPage(p);
                            }
                        }
                    }
                }
                return p;
            });

            VBox frame = Kept.column(Palette.GAP, Kept.scope("head", this::head));
            String[] pages = pagesOf(policyArea);
            // A strip of one tab does nothing.
            if (pages.length > 1 && !redrawn()) {
                frame.getChildren().add(Kept.scope("tabs",
                        () -> chipStrip(pages, iconsOf(policyArea), policyPage, Palette.SIZE_LABEL, this::openPage)));
            }
            // The hub has no strip of four (UX23): its tiles are the way in; the pages below it keep theirs until their own slices.
            if (policyArea != null && !redrawn()) {
                frame.getChildren().add(Kept.scope("vitals", this::vitals));
            }
            // ...the tray last, after the page, since it names the dials the page registered.
            Region tray = Kept.scope("tray", this::tray);
            frameOver(frame, page, tray);
        });
    }

    /** The hub, at its top. */
    void openHub() {
        policyArea = null;
        dropProposal();
        ui.innerScrollAt.remove("showPolicyMenu:body");
        toTop();
        showPolicyMenu();
    }

    /** An area, on its first page or the one named, at its top (every door on this tab, and the shell's). */
    void open(String area, String page) {
        // Zoning is the Land office's (UX21): its names, the ground's, the forest law's and a zone's, open the office's Zoning there.
        if (ZONING.equals(area)) {
            ui.landScreen.openZoning(page);
            return;
        }
        // Money's rate and reform are The dials' (UX22): their names open the central bank's page there, a tab of its own.
        if (onTheDials(area, page)) {
            ui.bankScreen.openCentral(CentralBankScreen.DIALS, dialsRow(page));
            return;
        }
        // A name that has moved lands where the thing is now (homeOf): Money's Bank rules open Credit.
        String[] home = homeOf(area, page);
        // Only from a tax's page on show: Policy remembers Taxes while the Land office's Zoning stages the forest law in the same set
        // (REV-TXS1-B delta 2: its farmland line's door to Taxes kept the law's move in the tax tray, and Apply changed the law).
        boolean fromRates = SCREEN.equals(ui.currentScreen) && onTheRates(policyArea, policyPage);
        policyArea = home[0];
        policyPage = home[1] == null ? pagesOf(home[0])[0] : home[1];
        if (home.length > 2) whoTax = home[2];
        if (!(fromRates && onTheRates(policyArea, policyPage))) dropProposal();
        ui.innerScrollAt.remove("showPolicyMenu:body");
        toTop();
        showPolicyMenu();
    }

    /**
     * Whether a page is one of a tax's two places, Taxes or Who pays (TXS1-B): a move goes with the player between them, by a row's door,
     * the dock's × or a tab, since the tray names it on either (REV-TXS1-B: "By sector ›" cleared a staged rate its row still showed).
     */
    static boolean onTheRates(String area, String page) {
        return TAXES.equals(area) && (POLICY_HOME.equals(page) || WHO_PAYS_PAGE.equals(page));
    }

    /** An area's first page: a chip in the head. */
    void openArea(String area) { open(area, null); }

    /** A page of the open area: a tab. A proposal is about the page it was made on, so it goes (but between Taxes and Who pays, onTheRates). */
    void openPage(String page) { open(policyArea == null ? TAXES : policyArea, page); }

    /**
     * The page on show scrolled to its top (KP6): a door or a chip draws its page from the top, and another page is a scope
     * of its own with a scroller of its own, which opens there; but the page a door names may be the one already on show,
     * whose kept scroller stays where the player left it unless it is put back.
     */
    private void toTop() {
        if (body != null && body.getVvalue() != 0) body.setVvalue(0);
    }

    /**
     * The fixed frame over a scrolling page and, when one is given, the tray under it: the page as tall as what is left between them (BankScreen's frame, with a foot).
     * Kept (KP6): the bindings are made once per scroller, since a kept page is handed back each draw with the scroller and frame it is
     * already bound to; the tray comes and goes, so the scroller's height reads the latest tray's height through a property of its own.
     */
    private void frameOver(VBox frame, VBox page, Region tray) {
        frame.setMaxWidth(PAGE_WIDE);
        frame.setFillWidth(true);
        frame.setPadding(Pieces.FRAME_ROOM);
        body = ui.scrolled(page, FRAME_CHROME);
        final javafx.scene.control.ScrollPane scroller = body;
        // The height of the tray on show, or -1 with none: bound to the tray's own height while there is one.
        javafx.beans.property.DoubleProperty trayHeight;
        if (scroller.getProperties().get(BOUND_TO_FRAME) != frame) {
            final javafx.beans.property.DoubleProperty height = new javafx.beans.property.SimpleDoubleProperty(-1);
            trayHeight = height;
            scroller.getProperties().put(TRAY_HEIGHT, height);
            scroller.getProperties().remove(TRAY_NODE);
            scroller.prefHeightProperty().unbind();
            scroller.prefHeightProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> Math.max(PAGE_LEAST, ui.menuScroller.getHeight()
                            - (frame.getHeight() > 0 ? frame.getHeight() + STAGE_REST : FRAME_CHROME)
                            - (height.get() < 0 ? 0 : (height.get() > 0 ? height.get() : TRAY_CHROME) + 10)),
                    ui.menuScroller.heightProperty(), frame.heightProperty(), height));
            scroller.getProperties().put(BOUND_TO_FRAME, frame);
        } else {
            trayHeight = (javafx.beans.property.DoubleProperty) scroller.getProperties().get(TRAY_HEIGHT);
        }
        Object shown = tray == null ? NO_TRAY : tray;
        if (scroller.getProperties().get(TRAY_NODE) != shown) {
            trayHeight.unbind();
            if (tray == null) trayHeight.set(-1);
            else trayHeight.bind(tray.heightProperty());
            scroller.getProperties().put(TRAY_NODE, shown);
        }
        if (page.getProperties().get(BOUND_TO_SCROLLER) != scroller) {
            page.prefWidthProperty().unbind();
            page.prefWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> Math.min(PAGE_WIDE, Math.max(320, scroller.getViewportBounds().getWidth())),
                    scroller.viewportBoundsProperty()));
            page.getProperties().put(BOUND_TO_SCROLLER, scroller);
        }
        if (tray != null) {
            tray.setMaxWidth(PAGE_WIDE);
            ui.setPage(frame, scroller, tray);
        } else {
            ui.setPage(frame, scroller);
        }
    }

    /** The keys in a kept scroller's properties for the frame its height is bound to, the tray on show and its height, and in a kept page's for the scroller its width is bound to (frameOver()). */
    private static final String BOUND_TO_FRAME = "policy.frame", BOUND_TO_SCROLLER = "policy.scroller",
            TRAY_NODE = "policy.tray", TRAY_HEIGHT = "policy.trayHeight";

    /** Stands in the scroller's properties for "no tray" (a properties map takes no null). */
    private static final Object NO_TRAY = new Object();

    /** The tab's (i): the landing's lead, and the banner's line that every dial is a proposal (P1). */
    static final String LEAD_INFO = "Select a policy area to review the current settings. Preview a change before you apply it.";

    /** Each area's (i): what it holds (the landing's row blurbs until 0.7.36). */
    static String areaInfo(String area) {
        return switch (area) {
            case WAGES -> "Set the monthly minimum wage for public and private jobs. Choose how it adjusts over time.";
            case CREDIT -> "The laws on the bank and on lending: how much capital the bank must hold against what it lends, the "
                    + "reserves it keeps, the window it borrows at, the central bank's rules for its holdings, and the rules "
                    + "for lending to households and to business.";
            case MONEY -> "The price of money, and the units it is counted in: the policy rate under every other "
                    + "rate in the city, the rule beside it, what people expect prices to do and how far they trust "
                    + "the bank, the central bank's holdings and its ceiling, how the currency is held - floating, leaning, in a "
                    + "band or at a peg - and what the dial aims at, and the currency reform.";
            case PROMISES -> "Review pensions, employment insurance, food assistance, healthcare, education and industry subsidies. "
                    + "Compare spending with fees and contributions.";
            case ZONING -> ZoningScreen.AREA_INFO;
            case RESEARCH -> ResearchScreen.AREA_INFO;
            default -> "Set the city rate for each tax. All three changes profit, sales and wage tax by the same number "
                    + "of percentage points. Select All three to set a single rate.";
        };
    }

    /**
     * The head: "Policy" with the money blue's swatch and nothing at its right on the hub - the tiles are the way in (UX23) - or the breadcrumb
     * "Policy › Taxes" with "Policy" a way back to the hub and the five areas as chips at its right, the open one lit (the spec's D14: the
     * breadcrumb and the chips replace "All of policy"). An old door's area (Money) lights no chip.
     */
    HBox head() {
        if (policyArea == null) return pageHead("Policy", Palette.MONEY, null, null, LEAD_INFO);
        if (onTheRates(policyArea, policyPage)) {
            HBox tabs = taxTabs(AREAS, policyArea, this::openArea);
            tabs.getChildren().add(infoButton(areaInfo(policyArea) + " " + takeInfo(), true));
            return tabs;
        }
        FlowPane areas = chipStrip(AREAS, AREA_ICONS, policyArea, Palette.SIZE_LABEL, this::openArea);
        return pageHead("Policy", Palette.MONEY, this::openHub, policyArea, areaInfo(policyArea), areas);
    }

    /* ------------------------------ the four figures ------------------------------ */

    /** One figure of the strip, worked out without drawing it: its label, its figure, its note, its colour, and where its click goes. */
    record Cell(String label, String value, String note, String tone, String where) { }

    /**
     * THE FOUR (pure: the probe reads them as the strip shows them). Each
     * figure's colour is its NEEDS YOU row's verdict and nothing else (the
     * spec's D5): TAX A MONTH THE BUDGET's, THE FLOOR WAGES', PROMISES
     * PENSIONS'; THE POLICY RATE is plain. THE FLOOR is in today's money
     * (B7: it printed the founding figure as a wage).
     */
    List<Cell> vitalCells() {
        TaxPolicy policy = policy();
        DebtManager market = ui.game.getDebtManager();
        LabourMarket labour = ui.game.getLabourMarket();
        PriceIndex px = ui.game.getPriceIndex();
        List<CityNeeds.Need> needs = CityNeeds.measure(ui.game, CityNeeds.PLAIN);
        List<Cell> out = new ArrayList<>();
        out.add(new Cell("TAX A MONTH", money(taxRaised()), ratesWords(policy),
                levelTone(needLevel(needs, CityNeeds.Kind.BUDGET)), "Taxes: where the money comes from"));
        double floor = labour.cashMinimumWage();
        double unskilled = labour.getWage(JobType.NO_DIPLOMA);
        // REV-WGB1: always the unskilled wage itself; "paid it" said so of a job paid under the floor or up to 2% over it.
        out.add(new Cell("MINIMUM WAGE", unitPrice(floor), "Monthly · Unskilled wage " + unitPrice(unskilled),
                levelTone(needLevel(needs, CityNeeds.Kind.WAGES)), "Wages · Minimum wage"));
        String savers = "savers " + ratePct(ui.game.getBank().depositRate());
        out.add(new Cell("THE POLICY RATE", pct2(market.getPolicyRate()), px.hasRate()
                        ? "the rule says " + pct2(market.advisedPolicyRate(px.ruleInflation())) + " · " + savers : savers,
                Palette.TEXT_HEAD, "The dials, on Bank: the rate line and the rule"));
        PolicyPreview.Promises p = PolicyPreview.promises(ui.game);
        out.add(new Cell("TRANSFERS", money(p.total()), p.pensionGap() > 0
                        ? "Pension gap " + money(p.pensionGap()) : "Gaps and assistance",
                levelTone(needLevel(needs, CityNeeds.Kind.PENSIONS)), "Transfers · Pension and EI shortfalls, subsidies, student grants and food assistance. "
                        + "Pensions use the current rate. Other figures are from last month. Surpluses do not reduce this total."));
        return out;
    }

    /** The strip: the four as limit cells, each a door. */
    HBox vitals() {
        List<Cell> four = vitalCells();
        Runnable[] go = {() -> open(TAXES, POLICY_HOME), () -> open(WAGES, null),
                () -> ui.bankScreen.openCentral(CentralBankScreen.DIALS, CentralDials.RATE), () -> open(PROMISES, "Pensions")};
        VBox[] cells = new VBox[four.size()];
        for (int i = 0; i < cells.length; i++) {
            Cell c = four.get(i);
            cells[i] = limitCell(c.label(), c.value(), c.note(), c.tone(), c.where(), go[i]);
        }
        return vitalsBar(cells);
    }

    /** The rates in words: "15.00% on income · 1.50% a year on property", or the three once they have parted (B2: two places, as Money.pct2() says). */
    static String ratesWords(TaxPolicy p) {
        String income = p.incomeRatesSplit()
                ? String.format("%.2f · %.2f · %.2f%% on income", p.getProfitTaxRate() * 100,
                        p.getSalesTaxRate() * 100, p.getWageTaxRate() * 100)
                : pct2(p.getIncomeTaxRate()) + " on income";
        return income + " · " + pct2(p.getPropertyTaxRate()) + " a year on property";
    }

    /** A NEEDS YOU row's level by its kind, in the list measured once a draw: 0 when it is not listed. */
    static int needLevel(List<CityNeeds.Need> needs, CityNeeds.Kind kind) {
        for (CityNeeds.Need n : needs) if (n.kind() == kind) return n.level();
        return 0;
    }

    /** A level's colour: plain, amber near the line, red past it. */
    static String levelTone(int level) {
        return level >= 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.TEXT_HEAD;
    }

    /** The city's policy. */
    TaxPolicy policy() { return ui.game.getEconomyManager().getTaxPolicy(); }

    /** Every tax line the city collected last month - CityNeeds' own sum since 0.7.24, which NEEDS YOU's TREASURY line reads too. */
    double taxRaised() {
        return CityNeeds.taxRaised(ui.game);
    }

    /** Wage bands pinned to the floor with people spare in them - CityNeeds' count since 0.7.24, NEEDS YOU's WAGES line's. */
    int pinnedBands() {
        return CityNeeds.pinnedBands(ui.game);
    }

    /* =====================================================================
       THE STAGED SET.

       It was ONE proposal - a key and a value - and moving a second dial threw
       the first away. That was right while a tax page was one lever at a time;
       it is wrong now that a page is a whole tax, because a budget is not one
       rate moved in isolation. Jerus: "stage several and apply together".

       A LinkedHashMap, so the tray lists them in the order they were moved.
       Cleared on every page and area change for the same reason it always
       was: a proposal is about the page you are looking at, and one carried
       to another page is one nobody can see. But for one pair (TXS1-B): Taxes
       and Who pays are one tax's two places, so a move goes with the player
       between them, docked or laid wide, and the tray names it and Apply sets
       it from wherever it is (leverOf).
       ===================================================================== */
    final java.util.LinkedHashMap<String, Double> policyStaged =
            new java.util.LinkedHashMap<>();

    /** The money's epoch each staged value was worked out in (REV-CUR1 delta 4): written with it by stage(), and asked at every Apply (stagedCurrent()). */
    private final java.util.HashMap<String, Integer> stagedIn = new java.util.HashMap<>();

    /**
     * Every lever a staged key was registered by, kept while the key stays staged (TXS1-B). WHY: the tray named and Apply set a key
     * only through the dials drawn this pass, so a move made on Who pays for one tax, then the switch to another (or the panel laid
     * wide, Taxes' rows undrawn), stayed in the preview and its chips but left the tray and was skipped by Apply (REV-TXS1-B: the chip
     * promised 14.75% and Construction got 14.50%).
     */
    final java.util.LinkedHashMap<String, Lever> stagedLevers = new java.util.LinkedHashMap<>();

    /**
     * Every dial DRAWN this pass, by key.
     *
     * The tray is drawn after the page, so by the time it needs to name a
     * staged change and know how to apply it, the lever that owns that key
     * has registered itself. That is what lets the tray apply a mixed batch -
     * the dial carries its own setter, so there is exactly one place that
     * knows how to set each rate on the city.
     */
    final java.util.LinkedHashMap<String, Lever> policyLevers =
            new java.util.LinkedHashMap<>();

    /** One dial: what it is, where it can go, how to read it, how to set it. */
    record Lever(String key, String name, double current, Ladder.Grid grid,
                         java.util.function.DoubleFunction<String> read,
                         java.util.function.DoubleConsumer apply) {
        double min() { return grid.min(); }
        double max() { return grid.max(); }
        double step() { return grid.step(); }
    }

    boolean isStaged(String key) { return policyStaged.containsKey(key); }

    double staged(String key, double current) {
        Double value = policyStaged.get(key);
        return value == null ? current : value;
    }

    /** A value staged as worked out now: read off the city, or let go by a hand that took it in today's units (Ladder). */
    void stage(String key, double value) { stage(key, value, ui.game.moneyEpoch()); }

    /**
     * ...worked out in the money's `epoch`: a step or a chip drawn then. The staged set kept consistent: the together key replaces the three
     * base keys it covers; one of the three, while the together key stands, parts it first.
     */
    void stage(String key, double value, int epoch) {
        if (EVERY_TAX.equals(key)) for (String t : INCOME_TAXES) policyStaged.remove(baseKey(t));
        else if (isIncomeBase(key)) splitTogether();
        policyStaged.put(key, value);
        stagedIn.put(key, Kept.pressedIn(epoch));   // as its press took it (Kept, THE PRESS; REV-CUR1 delta 5)
        stagedIn.keySet().retainAll(policyStaged.keySet());
    }

    /** ...and a base key put back to what the city charges parts the together key as well, so the other two keep what it staged; the together key put back puts the three back. */
    void unstage(String key) {
        if (isIncomeBase(key)) splitTogether();
        if (EVERY_TAX.equals(key)) for (String t : INCOME_TAXES) policyStaged.remove(baseKey(t));
        policyStaged.remove(key);
        stagedIn.keySet().retainAll(policyStaged.keySet());
    }

    /**
     * The lever of a staged key, drawn or not: the one drawn this pass; a tax's own rate or the three together built afresh (a part of
     * the together move staged where no row is drawn has no other); else the one it was staged by (stagedLevers).
     */
    Lever leverOf(String key) {
        Lever drawn = policyLevers.get(key);
        if (drawn != null) return drawn;
        TaxPolicy live = policy();
        if (EVERY_TAX.equals(key)) return togetherLever(live);
        for (String tax : TAX_NAMES) {
            Lever own = baseLever(tax, live);
            if (own.key().equals(key)) return own;
        }
        return stagedLevers.get(key);
    }

    /** Every staged key's lever drawn this pass is kept for it, and a key no longer staged keeps none. */
    private void keepStagedLevers() {
        for (Map.Entry<String, Lever> e : policyLevers.entrySet()) if (isStaged(e.getKey())) stagedLevers.put(e.getKey(), e.getValue());
        stagedLevers.keySet().retainAll(policyStaged.keySet());
    }

    /** The three income taxes' names in their keys, profit · sales · wage. */
    static final String[] INCOME_TAXES = {"profit", "sales", "wage"};

    static boolean isIncomeBase(String key) {
        for (String t : INCOME_TAXES) if (baseKey(t).equals(key)) return true;
        return false;
    }

    /** The together key staged is parted into the three: each it would move is staged on its own at its value, as the Unlink door did, in the money it was staged in. */
    private void splitTogether() {
        Double v = policyStaged.remove(EVERY_TAX);
        Integer in = stagedIn.remove(EVERY_TAX);
        if (v == null) return;
        TaxPolicy live = policy();
        double[] now = {live.getProfitTaxRate(), live.getSalesTaxRate(), live.getWageTaxRate()};
        for (int i = 0; i < 3; i++) {
            if (!moved(v, now[i], STEP_INCOME)) continue;
            policyStaged.put(baseKey(INCOME_TAXES[i]), v);
            if (in != null) stagedIn.put(baseKey(INCOME_TAXES[i]), in);
        }
    }

    void dropProposal() {
        policyStaged.clear();
        stagedIn.clear();
        stagedLevers.clear();
    }

    /** The staged values worked out before a reform - what a step or a chip held across it put back - dropped, with the inbox's one line. */
    void dropStale() {
        for (String k : new ArrayList<>(policyStaged.keySet())) {
            Double v = policyStaged.get(k);   // a key an unstage before it parted or put back is gone
            if (v != null && !ui.game.current(new MoneyDraft(v, stagedIn.getOrDefault(k, ui.game.moneyEpoch())))) unstage(k);
        }
    }

    /**
     * Whether these staged values - every one, with no keys - are of today's money (Game.current()): the gate every Apply passes, the
     * tray's, a dial's own and the currency foot's, so a value put back by a press held across a reform is never set (REV-CUR1 delta 4).
     */
    boolean stagedCurrent(String... keys) {
        List<MoneyDraft> sums = new ArrayList<>();
        for (Map.Entry<String, Double> e : policyStaged.entrySet()) {
            if (keys.length > 0 && !List.of(keys).contains(e.getKey())) continue;
            sums.add(new MoneyDraft(e.getValue(), stagedIn.getOrDefault(e.getKey(), ui.game.moneyEpoch())));
        }
        return ui.game.current(sums.toArray(MoneyDraft[]::new));
    }

    /* =====================================================================
       THE LADDER

       Jerus: "i need a step ladder with 0.50% or 0.25% snapping."

       A drag alone cannot land on a quarter point reliably and a pair of
       buttons alone cannot cross sixty of them, so it is both: the bar gets
       you across the range and snaps hard when you let go, and the two buttons
       either side are worth exactly one step each. The reading is the truth
       about where it is, in accent when it has moved off what the city is
       actually charging.

       THE STEP IS A QUARTER POINT, except on property, which gets a twentieth.
       Same step, very different bite: 20.00% to 20.25% of income is a one-in-
       eighty change in what income tax raises, while 1.00% to 1.25% of
       assessed value is one in four. The ends line says which step it is.

       AND IT IS A CLASS (0.7.6), ui/Ladder: Jerus asked for it everywhere -
       "create an object or class of slider, and then whenever you need it you
       just call that class and plug in the specific sensitivity, max, min and
       steps". What is left here is the wiring to the staged set: ladderOf()
       registers a Lever for the tray and stages through propose();
       ownLadder() stages a dial that keeps its own Apply on its card.
       ===================================================================== */

    /** A quarter of a point - every rate that moves off the income tax. */
    static final double STEP_INCOME = .0025;

    /** A twentieth of a point - property, where a quarter is a quarter of the tax. */
    static final double STEP_PROPERTY = .0005;

    /** The staged key of "Every tax at once" on the Everything page - the one city rate's key, which is what that rate became in 0.7.4. */
    static final String EVERY_TAX = "income";

    /** The staged key of one income tax's own base (0.7.4): "base:profit", "base:sales" or "base:wage". */
    static String baseKey(String tax) { return "base:" + tax; }

    /**
     * A registered dial's Ladder, wired to the staged set: the lever goes in
     * the register the tray names and applies from, the thumb sits at what is
     * staged, and every move goes through propose(). Handed back unbuilt, so
     * a caller can grey it, mark it or say its step its own way first.
     */
    Ladder ladderOf(Lever lever) {
        policyLevers.put(lever.key(), lever);
        return lever.grid().readBy(lever.read())
                .current(lever.current())
                .showing(bounded(baseAt(lever), lever))
                .offAtCurrent(isStaged(lever.key()) && changesAtCurrent(lever))
                .itIs(nowReads(lever))
                .stages(v -> propose(lever, v));
    }

    /** How one step reads on a tax page's ends line: in points of the rate. */
    static String stepWord(double step) {
        return step >= .01 ? String.format("%.0f points", step * 100)
                           : String.format("%.2f points", step * 100);
    }

    static double bounded(double value, Lever lever) {
        return Math.max(lever.min(), Math.min(lever.max(), value));
    }

    /**
     * A dial has been moved to a value.
     *
     * Back at what the city is actually charging, it UNSTAGES rather than
     * staging a no-op - otherwise the tray would list "20.00% to 20.00%" as a
     * pending change and Apply would offer to do nothing.
     */
    void propose(Lever lever, double value) {
        double v = bounded(snapped(value, lever.min(), lever.step()), lever);
        if (moved(v, lever.current(), lever.step()) || changesAtCurrent(lever)) stage(lever.key(), v);
        else unstage(lever.key());
        showPolicyMenu();
    }

    /**
     * Whether a lever still changes something at the value it reads as
     * current (0.7.4): "Every tax at once" once the three income bases have
     * parted. Its current is the profit rate, and setting all three to it
     * still moves sales and wage - so it stages there rather than falling
     * back to "nothing to do". The same for "Every school at once" (0.7.6)
     * once the nine school kinds' prices have parted: its current is the
     * first kind's.
     */
    boolean changesAtCurrent(Lever lever) {
        TaxPolicy policy = policy();
        return (EVERY_TAX.equals(lever.key()) && policy.incomeRatesSplit())
                || (EVERY_SCHOOL.equals(lever.key()) && policy.tuitionScalesSplit());
    }

    /** What a lever reads today, in words: its current value, or "three rates" and "a price per school" for the every-tax and every-school levers once they have parted; a sector's (a band's) own dial, the rate it pays today. */
    String nowReads(Lever lever) {
        if (isOffsetKey(lever.key())) return pct2(offsetRate(policy(), lever.key()));
        if (!changesAtCurrent(lever)) return lever.read().apply(lever.current());
        return EVERY_SCHOOL.equals(lever.key()) ? "a price per school" : "three rates";
    }

    /* ----------------------- a sector's own rate (TXS1) ----------------------- */

    /** Whether a staged key is a sector's (a band's) own move off its tax's city rate: "profit:retail", "sales:", "prop:", "wage:NONE". */
    static boolean isOffsetKey(String key) {
        return key.startsWith("profit:") || key.startsWith("sales:") || key.startsWith("prop:") || key.startsWith("wage:");
    }

    /** The rate a sector (a band) pays on a policy, by its own dial's key: the model's effective rate, its ends and all. */
    static double offsetRate(TaxPolicy p, String key) {
        String k = key.substring(key.indexOf(':') + 1);
        if (key.startsWith("wage:")) return p.effectiveWageRate(WageBand.valueOf(k));
        if (key.startsWith("profit:")) return p.effectiveProfitRate(k);
        if (key.startsWith("sales:")) return p.effectiveSalesRate(k);
        return p.effectivePropertyRate(k);
    }

    /**
     * How a sector's (a band's) own dial reads at a move off the city's rate: the rate that move gives, with everything else staged
     * (TXS1: "15.00% → 1.50%"). WHY: the dial read its move, "−13.50 pts", and a player had to add it to the city's rate to know what
     * the sector pays. What the dial keeps is still the move, with its limits: only the reading changed.
     */
    String offsetReads(String key, double offset) { return pct2(offsetRate(stagedPolicyWith(key, offset), key)); }

    /** A tax's city rate on a policy: Profit, Sales, Wage or Property (a year's). */
    static double cityRate(String which, TaxPolicy p) {
        return switch (which) {
            case "Profit" -> p.getProfitTaxRate();
            case "Sales" -> p.getSalesTaxRate();
            case "Wage" -> p.getWageTaxRate();
            default -> p.getPropertyTaxRate();
        };
    }

    /** A move off the city's rate in words, "13.50 points under" or "0.05 points over". */
    static String pointsOff(double offset) {
        return String.format("%.2f points %s", Math.abs(offset) * 100, offset < 0 ? "under" : "over");
    }

    /**
     * Where a sector's own rate stands against its tax's city rate: "13.50 points under the city's 15.00%", or "At the city's 15.00%.";
     * where the model holds the rate at an end of its range ("held at 0.00%"), the move is kept and the rate says where it stops.
     */
    static String againstCity(double offset, double city, double rate) {
        String theCity = "the city's " + pct2(city);
        if (Math.abs(offset) < 1e-12) return "At " + theCity + ".";
        String said = pointsOff(offset) + " " + theCity;
        return Math.abs(city + offset - rate) > 1e-9 ? said + ", held at " + pct2(rate) : said;
    }

    /** An opened row's card's name: "CONSTRUCTION'S OWN RATE", "UTILITIES' OWN RATE". */
    static String ownRateTitle(String name) { return ZoningScreen.possessive(name).toUpperCase() + " OWN RATE"; }

    /* ----------------------- the staged set, through a copy ----------------------- */

    /**
     * What a staged key sets, on any policy: the one place a key is read as
     * a dial for the preview (0.7.36). The city's own setters are the
     * levers' (Lever.apply); this puts the same move through a COPY
     * (TaxPolicy.copy()), whose setters clamp it as the city's would, so
     * the previews are the model's reads of the copy (and, since FO2, the
     * opening policies' Start through the city's own) - and it is keyed rather
     * than carried on the lever because a page draws a card's preview before
     * every lever on it has registered. A key that is not the policy's (the
     * city's share of tuition is Education's; the grant's basis and amount
     * go together, in stagedPolicy()) sets nothing here.
     */
    static void onCopy(TaxPolicy p, String key, double v) {
        if (key == null) return;
        if (EVERY_TAX.equals(key))            { p.setIncomeTaxRate(v); return; }
        if (baseKey("profit").equals(key))    { p.setProfitTaxRate(v); return; }
        if (baseKey("sales").equals(key))     { p.setSalesTaxRate(v); return; }
        if (baseKey("wage").equals(key))      { p.setWageTaxRate(v); return; }
        if ("property".equals(key))           { p.setPropertyTaxRate(v); return; }
        if ("farmland".equals(key))           { p.setFarmlandRelief(v); return; }
        if (key.startsWith("profit:"))        { p.setProfitOffset(key.substring(7), v); return; }
        if (key.startsWith("sales:"))         { p.setSalesOffset(key.substring(6), v); return; }
        if (key.startsWith("prop:"))          { p.setPropertyOffset(key.substring(5), v); return; }
        if (key.startsWith("wage:")) {
            for (WageBand b : WageBand.values()) if (b.name().equals(key.substring(5))) p.setWageOffset(b, v);
            return;
        }
        if (EVERY_SCHOOL.equals(key))         { p.setTuitionScale(v); return; }
        if (key.startsWith(EVERY_SCHOOL + ":")) {
            for (EducationType k : EducationType.values()) if (k.name().equals(key.substring(EVERY_SCHOOL.length() + 1))) p.setTuitionScaleOf(k, v);
            return;
        }
        switch (key) {
            case "loanRate"      -> p.setStudentLoanRate(v);
            case "contrib"       -> p.setContributionRate(v);
            case "pension"       -> p.setPensionReplacement(v);
            case "eiPremium"     -> p.setEiPremiumRate(v);
            case "eiBenefit"     -> p.setEiBenefitRate(v);
            case "foodAssistance" -> p.setFoodAssistance(v);
            case FUEL_DUTY       -> p.setFuelDuty(v);
            case PORT_DUES       -> p.setPortDues(v);
            case "gainsInclusion" -> p.setCapitalGainsInclusion(v);
            case "healthFee"     -> p.setHealthFeeScale(v);
            case "healthPremium" -> p.setHealthPremiumRate(v);
            default -> { }
        }
    }

    /** The city's policy with everything staged put through a copy - every key in the order it was moved, and the grant's basis and amount together. */
    TaxPolicy stagedPolicy() { return stagedPolicyWith(null, 0); }

    /** ...and one key at a value of the caller's on top (a dial card's thumb, while it is dragged). */
    TaxPolicy stagedPolicyWith(String key, double value) {
        TaxPolicy live = policy();
        TaxPolicy copy = live.copy();
        for (Map.Entry<String, Double> e : policyStaged.entrySet()) {
            if (!e.getKey().equals(key)) onCopy(copy, e.getKey(), e.getValue());
        }
        if (key != null) onCopy(copy, key, value);
        boolean basis = isStaged("grantBasis") || "grantBasis".equals(key);
        boolean amount = isStaged("grantAmount") || "grantAmount".equals(key);
        if (basis || amount) {
            TaxPolicy.GrantBasis want = stagedBasis(live);
            double a = "grantAmount".equals(key) ? value : staged("grantAmount", want == live.getGrantBasis()
                    ? live.getGrantAmount() : ui.game.grantAmountAs(want));
            copy.setGrant(want, a);
        }
        return copy;
    }

    /** The city's policy with one key moved and nothing else: a dial with its own Apply previews its own move. */
    TaxPolicy with(String key, double value) {
        TaxPolicy copy = policy().copy();
        onCopy(copy, key, value);
        return copy;
    }

    /** The grant's basis as staged, else the city's. */
    TaxPolicy.GrantBasis stagedBasis(TaxPolicy live) {
        int ordinal = (int) Math.round(staged("grantBasis", live.getGrantBasis().ordinal()));
        return TaxPolicy.GrantBasis.values()[Math.max(0, Math.min(TaxPolicy.GrantBasis.values().length - 1, ordinal))];
    }

    /** The city's share of tuition as staged (Education's dial, not the policy's). */
    double stagedShare() { return staged("tuition", ui.game.getEducation().getTuitionSubsidy()); }

    /** THE BUDGET under everything staged: PolicyPreview's (M8). */
    PolicyPreview.Budget stagedBudget() {
        return PolicyPreview.budget(ui.game, stagedPolicy(), stagedShare());
    }

    /** THE BUDGET as an effect row, before and after a policy and a share of the caller's. */
    Effect budgetEffect(TaxPolicy after, double share) {
        PolicyPreview.Budget b = PolicyPreview.budget(ui.game, after, share);
        return Effect.of("THE BUDGET, a month", b.before(), b.after(), v -> signedTight(v, false))
                .delta(d -> signedTight(d, false)).info(BUDGET_INFO);
    }

    /** THE BUDGET's (i). */
    static final String BUDGET_INFO = "Last month's surplus or deficit, and what it would be with this change: every "
            + "line the change reaches, struck the same way at the city's dials and at the staged ones on this month's "
            + "books, and the difference added to the balance. The same way twice, so the difference is the answer even "
            + "where a line is not last month's to the dollar - the bank's tax is next month's, charged in arrears, and "
            + "the sales tax is scaled.";

    /** The staged key of a sector's standing subsidy (FO2): the opening policies stage it, where the Subsidies page sets it at once. */
    static String subsidyKey(Sector sector) { return SUBSIDY + sector.key(); }

    private static final String SUBSIDY = "subsidy:";

    /**
     * The staged set put on the city, for the opening policies' Start (FO2): each dial through the setter its card's
     * own Apply calls, each sector through the Subsidies page's, in the order they were moved; then the set is empty.
     */
    void applyOpening() {
        for (Map.Entry<String, Double> e : new ArrayList<>(policyStaged.entrySet())) {
            if (e.getKey().startsWith(SUBSIDY)) {
                Sector s = sector(e.getKey().substring(SUBSIDY.length()));
                if (s != null) ui.game.setAutoSubsidised(s, e.getValue() > 0);
            } else {
                onCopy(policy(), e.getKey(), e.getValue());
            }
        }
        dropProposal();
    }

    /* -------------------------------- the tray -------------------------------- */

    /** P20, the tray's (i). */
    static final String TRAY_INFO = "Everything staged on this page, applied together by one press. THE BUDGET is "
            + "struck the same way twice against this month's books - the profit each sector made, the value each added, "
            + "the payroll each paid and what each is assessed at - so the DIFFERENCE is the answer even where neither "
            + "figure matches last month's actual revenue to the dollar. Nothing here knows that a new rate changes what "
            + "anybody does next month - a business taxed harder earns less, and that arrives in its own books rather "
            + "than in this preview. A staged change goes when the page does.";

    /**
     * The staged tray (the spec's 3.0): on the pages whose dials batch - the
     * taxes' and the schools' - once anything is staged: a chip a change
     * that comes out with its ×, THE BUDGET before and after the set, and
     * Apply and Discard. Null with nothing to show.
     */
    Region tray() {
        if (policyStaged.isEmpty()) return null;
        boolean researchGrants = RESEARCH.equals(policyArea);
        boolean batches = TAXES.equals(policyArea) || (PROMISES.equals(policyArea) && "Schools".equals(policyPage)) || researchGrants;
        if (!batches) return null;
        List<Node> chips = new ArrayList<>();
        for (TrayItem item : trayItems()) {
            // Kept (KP6): a staged change comes and goes, so its chip is a scope of its own, keyed by the lever.
            chips.add(Kept.scope("staged:" + item.key(), () -> stagedChip(item.words(), () -> {
                unstage(item.key());
                if ("grantBasis".equals(item.key())) unstage("grantAmount");
                showPolicyMenu();
            })));
        }
        if (chips.isEmpty()) return null;
        int count = chips.size();
        int epoch = ui.game.moneyEpoch();   // staged in this draw's money (REV-CUR1 delta 3, A)
        Pieces.ActionButton apply = actionButton(Icons.TICK, Palette.MONEY, ACTION_INLINE,
                new Press(Look.GO, count == 1 ? "Apply it" : "Apply all " + count, null),
                () -> { ui.game.inMoneyOf(Kept.pressedIn(epoch), () -> { if (stagedCurrent()) applyStaged(); }); dropProposal(); showPolicyMenu(); });
        Pieces.ActionButton discard = actionButton(Icons.CLOSE, Palette.TEXT_LABEL, ACTION_INLINE,
                new Press(Look.CHOOSE, "Discard", null), () -> { dropProposal(); showPolicyMenu(); });
        // Research's grants change the budget by the posts' bill, not by a tax (ResearchView.budget()); nothing else staged on its page does.
        Effect budget;
        if (researchGrants) {
            budget = research.budgetEffect();
        } else {
            PolicyPreview.Budget b = stagedBudget();
            budget = Effect.of("THE BUDGET, a month", b.before(), b.after(), v -> signedTight(v, false)).delta(d -> signedTight(d, false)).info(BUDGET_INFO);
        }
        return stagedTray(chips, budget, apply, discard, researchGrants ? ResearchScreen.TRAY_INFO : TRAY_INFO);
    }

    /** One staged change as the tray lists it: its key, and "Wage tax 15.00% → 16.00%". */
    record TrayItem(String key, String words) { }

    /** Each staged change the tray lists, in the order moved (pure: the probe reads them). */
    List<TrayItem> trayItems() {
        keepStagedLevers();
        List<TrayItem> out = new ArrayList<>();
        for (Map.Entry<String, Double> e : policyStaged.entrySet()) {
            Lever lever = leverOf(e.getKey());
            if (lever == null) continue;   // never drawn, so it cannot be described (not a key the tax pages stage)
            out.add(new TrayItem(e.getKey(), lever.name() + " " + nowReads(lever) + " → " + lever.read().apply(e.getValue()) + heldMove(e.getKey(), e.getValue())));
        }
        return out;
    }

    /**
     * A sector's (a band's) staged move where the rate it gives is held at an end of its range (the city's rate staged under the move):
     * " (15.25 points under)", so the chip names what Apply keeps; anything else, nothing (REV-TXS1-B: "0.00% → 0.00%" saved a move).
     */
    String heldMove(String key, double v) {
        if (!isOffsetKey(key)) return "";
        TaxPolicy after = stagedPolicy();
        String tax = key.startsWith("profit:") ? "Profit" : key.startsWith("sales:") ? "Sales" : key.startsWith("wage:") ? "Wage" : "Property";
        return Math.abs(cityRate(tax, after) + v - offsetRate(after, key)) > 1e-9 ? " (" + pointsOff(v) + ")" : "";
    }

    /** Each staged value through its own dial's setter, drawn on this pass or not, then the set is empty. */
    void applyStaged() {
        keepStagedLevers();
        for (Map.Entry<String, Double> entry : new ArrayList<>(policyStaged.entrySet())) {
            Lever lever = leverOf(entry.getKey());
            if (lever != null) lever.apply().accept(entry.getValue());
        }
        dropProposal();
    }

    /* ----------------------- a dial that keeps its own Apply ----------------------- */

    /**
     * The lever itself: a Ladder (0.7.6) that STAGES a change rather than
     * making one, for a dial that keeps its own Apply - the wage floor, the
     * policy rate, the pension's two, EI's two, the clinic's two, the
     * fare on Infrastructure (on its own dial card since 0.7.38) and the
     * fund's withdrawal on Finances (0.7.48). Handed
     * back unbuilt for a dial card to mark, track and build.
     *
     * Dropping the thumb back where it started clears the proposal rather than
     * staging a change of nothing, which is what makes the slider its own
     * cancel button - ITS OWN, since 2026-09-21: it unstages its key, as
     * propose() does for a registered lever, where it used to drop the whole
     * set.
     *
     * THE REDRAW IS THE CALLER'S SCREEN, not this one. The transit fare is a
     * lever on the Infrastructure tab drawn with this same dial, and until
     * 2026-09-18 letting go of it redrew the policy screen - the player was
     * carried to a tab the dial is not on. ui.redraw() draws whatever screen
     * registered itself last, which on this tab is showPolicyMenu().
     */
    Ladder ownLadder(String key, double current, Ladder.Grid grid, DoubleFunction<String> label) {
        return grid.readBy(label)
                .current(current)
                .showing(staged(key, current))
                .stages(v -> {
                    if (moved(v, current, grid.step())) stage(key, v); else unstage(key);
                    ui.redraw();   // whichever screen the dial is on - the fare dial lives on Infrastructure
                });
    }

    /**
     * Apply, or put it back (0.7.34's action button since 0.7.36: a GO in
     * the money blue that says what it sets, and "Leave it as it is" beside it). The
     * fare on Infrastructure and the fund's withdrawal on Finances have it too.
     */
    HBox applyBar(String label, Runnable apply) {
        int epoch = ui.game.moneyEpoch();   // (REV-CUR1 delta 3, A)
        Pieces.ActionButton go = actionButton(Icons.TICK, Palette.MONEY, ACTION_INLINE,
                new Press(Look.GO, label, null), () -> {
                    ui.game.inMoneyOf(Kept.pressedIn(epoch), () -> { if (stagedCurrent()) apply.run(); });
                    dropProposal();
                    ui.redraw();
                });
        go.setMinWidth(240);
        Pieces.ActionButton no = actionButton(Icons.CLOSE, Palette.TEXT_LABEL, ACTION_INLINE,
                new Press(Look.CHOOSE, "Leave it as it is", null), () -> { dropProposal(); ui.redraw(); });
        no.setMinWidth(170);
        // Kept (KP2): on a kept page (the fare, on Infrastructure) the bar and its buttons are handed back.
        HBox bar = Kept.row(8, go, no);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-padding: 6 0 2 0;");
        return bar;
    }

    /**
     * The foot of a card whose dial keeps its own Apply: the bar once its key is staged, nothing before. The
     * bar is a scope of its own, keyed by the dial's key, since it comes and goes (Kept, KP2). None on the opening
     * policies (FO2), whose Start applies every card's at once.
     */
    List<Node> applyFoot(String key, String label, Runnable apply) {
        if (ui.openingPolicies.isUp()) return List.of();
        return isStaged(key) ? Kept.scope("applyBar:" + key, () -> List.<Node>of(applyBar(label, apply))) : List.of();
    }

    /* ----------------------------- the screen's own pieces ----------------------------- */

    /** Words that wrap, at a size, in a colour. */
    static Label words(String text, double size, String tone) {
        return words(text, size, tone, "");
    }

    /** ...with more style after the words' own, set with it in one call (KP2b: a style set twice at a draw is written twice at each). */
    static Label words(String text, double size, String tone, String more) {
        Label l = Kept.label(text);
        l.setWrapText(true);
        l.setMinWidth(0);
        l.setStyle(BuildScreen.wordsAt(size, tone) + more);
        return l;
    }

    /** A figure that is never cut, at a size, in a colour. */
    static Label figure(String text, double size, String tone) {
        Label l = Kept.label(text);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(BuildScreen.figureAt(size, tone));
        return l;
    }

    /**
     * A Pe-struck price's sentence for an (i) (0.7.45; the UI spec's D13):
     * the level its founding figure is struck at this month - never set
     * against the index, which an old save's level of 1 would misread.
     */
    String struckWords(String what) {
        return String.format(" Every %s here is its founding figure struck at %s this month (what money constants"
                + " are struck at): it follows what people expect prices to be, not what they were.", what,
                Formats.factor(ui.game.getExpectations().getStruckLevel()));
    }

    /** A card's head: its icon in a square tinted in its colour, its title in capitals, an (i) when `info` is not null, and at its right `right` (null: nothing) - BankScreen's. */
    static HBox cardHead(String svg, String colour, String title, String info, Node right) {
        Label t = Kept.label(title);
        t.setWrapText(true);
        t.setMinWidth(0);
        t.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        HBox row = Kept.row(Palette.GAP);
        if (svg != null) row.getChildren().add(Kept.scope("icon", () -> iconSquare(svg, colour, 28, 15)));
        row.getChildren().add(t);
        if (info != null) row.getChildren().add(Kept.scope("info", () -> infoButton(info, true)));
        if (right != null) {
            Region gap = Kept.scope("gap", () -> {
                Region g = Kept.region();
                HBox.setHgrow(g, Priority.ALWAYS);
                return g;
            });
            row.getChildren().addAll(gap, right);
        }
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 12. */
    static VBox card(Node... rows) {
        VBox c = cardBody(rows);
        c.setStyle(cardStyle(Palette.EDGE));
        return c;
    }

    /** A card's rows, and no style yet: card() sets the plain one, doorCard(go, rows) the door's, each once. */
    private static VBox cardBody(Node... rows) {
        VBox c = Kept.column(8);
        for (Node n : rows) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(Double.MAX_VALUE);
        return c;
    }

    /** The card's ground, with its edge in a colour. */
    static String cardStyle(String edge) {
        return "-fx-padding: 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + edge + ";";
    }

    /** The ground of the card whose page is open beside the panel (slice 18): the pinned ground, in the accent's heavier edge. */
    static String openCardStyle() {
        return "-fx-padding: 12; -fx-background-color: " + Palette.PINNED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.ACCENT + "; -fx-border-width: 2;";
    }

    /**
     * A card that opens somewhere: the accent edge under the pointer, and a click goes; a door inside it opens itself. Its rows, and its
     * style set once, whole - the card's own with the hand (KP2b: it was card()'s plain style and then the door's, each draw). Without a
     * way to go, a plain card.
     */
    static VBox doorCard(Runnable go, Node... rows) {
        return go == null ? card(rows) : door(cardBody(rows), cardStyle(Palette.EDGE), go);
    }

    /** A card made a door: `own` its style without the hand, set as the hand's here (lit under the pointer). */
    private static VBox door(VBox c, String own, Runnable go) {
        // The look the pointer calls for is chosen from isHover() where it is set (KP6), since a kept card under a still pointer hears no mouse-entered.
        String rest = own + " -fx-cursor: hand;";
        String lit = rest.replace(Palette.EDGE + ";", Palette.ACCENT + ";");
        c.setStyle(c.isHover() ? lit : rest);
        Kept.give(c.onMouseEnteredProperty(), e -> c.setStyle(lit));
        Kept.give(c.onMouseExitedProperty(), e -> c.setStyle(rest));
        Kept.give(c.onMouseClickedProperty(), e -> go.run());
        return c;
    }

    /** A line of a card: words at the left, wrapping, and a figure at the right. */
    static HBox cardLine(String label, String value, String tone) {
        Label what = words(label, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        HBox.setHgrow(what, Priority.ALWAYS);
        what.setMaxWidth(Double.MAX_VALUE);
        Label v = figure(value, Palette.SIZE_LABEL + 1, tone == null ? Palette.TEXT_HEAD : tone);
        HBox row = Kept.row(Palette.GAP, what, v);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** ...with an (i) after its words. */
    static HBox cardLine(String label, String value, String tone, String info) {
        HBox row = cardLine(label, value, tone);
        if (info != null) row.getChildren().add(1, Kept.scope("info", () -> infoButton(info, true)));
        return row;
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

    /** ...muted. */
    static Label muted(String text) { return words(text, Palette.SIZE_LABEL, Palette.TEXT_MUTED); }

    /** A heading's quiet words at its right, never cut. */
    static Label quiet(String text) {
        Label l = hint(text);
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** A row of chips, wrapping. */
    static FlowPane chips(Node... cs) {
        FlowPane row = Kept.flow(8, 6);
        for (Node n : cs) if (n != null) row.getChildren().add(n);
        return row;
    }

    /** A wrapping row with these gaps and these children (the kept FlowPane takes none in its constructor). */
    static FlowPane flowOf(double hgap, double vgap, Node... kids) {
        FlowPane row = Kept.flow(hgap, vgap);
        row.getChildren().setAll(kids);
        return row;
    }

    /** A statement column, for a fold: the old rows at their old width. */
    static VBox column(Node... rows) {
        VBox c = Kept.column(0);
        for (Node n : rows) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(STATEMENT);
        return c;
    }

    /** A fold kept on this screen: "details ▸ caption". */
    VBox fold(String key, String caption, java.util.function.Supplier<Node> inside) {
        // Kept (KP6): a fold is a scope of its own, keyed by its key, so what an open one holds shifts none of the page's nodes.
        return Kept.scope("fold:" + key, () -> details(key, caption, openLines, this::showPolicyMenu, inside));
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

    /** The key in a node's properties for the box and share its width is bound to (split()). */
    private static final String SPLIT_OF = "policy.split";

    /**
     * Two cards side by side, the first `share` of the width (the floor's dial and the city's payroll). Kept (KP6): each card's
     * width is bound to the box once (a marker in its properties), since a kept card is handed back to the same box each draw.
     */
    static HBox split(Region first, Region second, double share) {
        HBox both = Kept.row(TILE_GAP, first, second);
        splitWidth(first, both, share);
        splitWidth(second, both, 1 - share);
        first.setMinWidth(0);
        second.setMinWidth(0);
        HBox.setHgrow(second, Priority.ALWAYS);
        both.setFillHeight(true);
        return both;
    }

    /** A card's preferred width bound to a share of the box it sits in, where it is not already. */
    private static void splitWidth(Region card, HBox both, double share) {
        Object want = Map.entry(both, share);
        if (want.equals(card.getProperties().get(SPLIT_OF))) return;
        card.prefWidthProperty().bind(both.widthProperty().subtract(TILE_GAP).multiply(share));
        card.getProperties().put(SPLIT_OF, want);
    }

    /** The last `n` months of a History series, for a sparkline - BankScreen's. */
    Region spark(double[] all, int n, String colour, double width, double height) {
        List<Integer> months = ui.game.getHistorySave().getMonth();
        int from = Math.max(0, all.length - n);
        double[] part = java.util.Arrays.copyOfRange(all, from, all.length);
        List<Integer> when = months.size() == all.length ? months.subList(from, all.length) : null;
        return sparkline(part, when, colour, width, height);
    }

    /** A sector by its key, or null. */
    Sector sector(String key) { return ui.game.getSectors().byKey(key); }

    /** A signed share in points: "+1.00 pts". */
    static String ptsMove(double d) { return pts(d); }

    /** Money with its sign, as a move: "+$2.5M", "−$1.2M", "$0". */
    static String moneyMove(double d) { return signedTight(d, false); }

    /** A signed movement for one household or person, keeping fractional amounts. */
    static String moneyMoveFull(double d) { return signed(d, false); }

    /** A per-person price change with its sign and the same precision as the price. */
    static String unitPriceMove(double d) { return (d > 0 ? "+" : "") + unitPrice(d); }

    /** Money that can be below nothing - a sector in refund, a surplus where a cost was - with a true minus: "$2.5M", "−$365k". */
    static String amount(double v) {
        String shown = money(Math.abs(v));
        return (v < 0 && !Money.isZero(shown) ? "\u2212" : "") + shown;
    }

    /** A rate's move in points: "+0.25 points". */
    static String rateMove(double d) { return points(d); }

    /** A percentage to none: "45%". */
    static String pct0(double share) { return Formats.INSTANCE.percentage(unsigned0(share * 100, 0) / 100, "%.0f%%"); }

    /** "x1.00". */
    static String times(double scale) { return "x" + Formats.factor(scale).substring(1); }

    /* =====================================================================
       THE HUB (UX23, mockup 1; 0.7.36's four area cards and WHAT IS BITING until then)

       A panel beside the map, top to bottom. NEEDS A DECISION: one row for each crisis Policy can answer, bad first - its figure
       big, its sentence, a muted line and, at the right, the one dial that answers it as a button named with its value (needs()),
       and under them, as one quiet line, what is not a crisis. THE LAWS: the five areas as tiles in two columns, each its
       headline figure, a line of state, a gauge whose ends and marks are named and a badge counting the area's needs above
       (tiles()), and the latest three decisions as the sixth card, each opening History at its month. Last, one line for where
       Money and Zoning went. needs() and tiles() are pure - every figure a getter's, as policyFlags() and the old area cards read
       it - and the page only draws them. The area buttons, the strip of four and the look-alike cards are gone: the tiles are
       the way in, the head's path line the way back.
       ===================================================================== */

    /** A place a hub button lands: a Policy area and page (page null: the area's first), or another tab (BANK: the central bank's dials; BUILD: a Build category). */
    record Door(String area, String page) { }

    /** The doors that are not Policy's: the central bank's dials (Bank › Central bank › The dials), and a category of Build. */
    static final String BANK = "Bank", BUILD = "Build";

    /** A second button beside a need's dial: its words, its icon and where it lands. */
    record Link(String words, String icon, Door door) { }

    /**
     * One thing the hub puts to the player (pure: the probe reads it as the page shows it): its tone (a verdict's colour), icon, figure,
     * sentence and a muted line; the area it is about (the tile whose badge counts it - Money's and Zoning's have none); the one dial that
     * answers it in words with its value ("Food help 0%") and the door that dial's button opens; a second button, or null; and whether it is
     * a ROW of NEEDS A DECISION - a crisis, bad - or the quiet line's. The rule and trust are one row whatever their colour.
     */
    record Need(String tone, String icon, String figure, String sentence, String line, String area, String dial, Door door, Link also,
                boolean row) { }

    /** A gauge, drawn without its nodes: its parts and marks (Pieces' own records) on a scale, and the words under its two ends and its middle (null: none). */
    record Gauge(List<Segment> parts, double scale, List<Tick> ticks, String left, String middle, String right) { }

    /** One area's tile: its icon and title, its headline figure with its unit, a line of state and a second (or null), its gauge, and how many needs above are about it, in the worst one's colour. */
    record Tile(String area, String icon, String title, String figure, String unit, String line, String more, Gauge gauge, int badge, String badgeTone) { }

    /** What a tone sorts by in the list: bad first, then amber, then the rest. */
    private static int rank(String tone) {
        return Palette.BAD.equals(tone) ? 0 : Palette.WARN.equals(tone) ? 1 : 2;
    }

    /** The rule's and trust's one row's button: the central bank's page, said to be another tab in its words. */
    static final String DIALS_WORDS = "The dials · Bank";

    /**
     * What needs a decision, bad first (pure: the probe reads it). One row for each crisis Policy can answer, each from a condition
     * policyFlags() raises or the page of the dial that answers it prints - the same getters, no figure worked out here: the people who
     * ate less than a basket (CityNeeds.food, Pieces.hunger) and the seniors whose pension does not cover one (pensionerMonth()), the
     * sectors that cannot borrow (ONE row, their count its figure), a course nobody can afford, the rule and trust (ONE row, whose
     * button opens the central bank's dials), the peg and the gold. An amber or an information line is not a crisis and is the quiet
     * line's: the wage floor's band that cannot get cheaper, a pension that is mostly general revenue, the sectors kept alive, a tax at
     * its stop, a zone short of ground, the money that could be reformed, and nobody at research where nothing is in reach.
     */
    List<Need> needs() {
        List<Need> out = new ArrayList<>();
        EconomyManager em = ui.game.getEconomyManager();
        TaxPolicy policy = em.getTaxPolicy();
        LabourMarket labour = ui.game.getLabourMarket();
        PopulationManager people = ui.game.getPopulationManager();
        Education schools = ui.game.getEducation();
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();

        /* ------------------------------- food: who ate less than a basket ------------------------------- */
        CityNeeds.Need food = CityNeeds.food(ui.game);
        if (food.level() > 0) {
            Hunger hunger = hunger(ui.game);
            String unmeasured = CityNeeds.unmeasured(ui.game.getHouseholdBalance());
            out.add(new Need(food.level() >= 2 ? Palette.BAD : Palette.WARN, Icons.FOOD, smallShare(hunger.rate()), "of residents measured lacked food",
                    "Unaffordable " + smallShare(hunger.pricedOut()) + " · Supply shortage " + smallShare(hunger.shortOfStock())
                            + (unmeasured.isEmpty() ? "" : " · " + unmeasured),
                    PROMISES, "Food assistance " + pct0(policy.getFoodAssistance()), new Door(PROMISES, "Food"), null, food.level() >= 2));
        }

        /* ------------------------------- pensions: seniors a pension does not feed ------------------------------- */
        if (ui.game.getHouseholds().getRowHouseholds(HouseholdAccounts.RETIRED) >= .5) {
            Month month = pensionerMonth();
            if (!Palette.GOOD.equals(month.tone())) {
                boolean none = !(policy.pensionPerSenior() > 0);
                boolean crisis = pensionLevel() >= 2;
                out.add(new Need(crisis ? Palette.BAD : Palette.WARN, Icons.CANE, people(em.getSeniors()),
                        none ? "seniors · No pension" : "seniors · Retirement budget shortfall", retirementShortfall(), PROMISES,
                        "Pensions " + pct0(policy.getPensionReplacement()), new Door(PROMISES, "Pensions"), null, crisis));
            }
        }

        /* ------------------------------- research: nobody at it ------------------------------- */
        ResearchView.Overview ov = ResearchView.overview(ui.game);
        if (ov.working() < .5) {
            boolean reach = ov.inReach() > 0;
            out.add(new Need(reach ? Palette.BAD : Palette.WARN, Icons.FLASK, people(ov.working()), "active researchers",
                    "Projects · " + projectCounts(ov) + (ov.researchBill() > 0 ? "" : " · No public operating costs"),
                    RESEARCH, "Research", new Door(RESEARCH, null),
                    new Link("Education", Icons.SCHOOLHOUSE, new Door(BUILD, BuildAdvice.EDUCATION)), reach));
        }

        /* ------------------------------- the wage floor ------------------------------- */
        for (WageBand band : WageBand.values()) {
            double surplus = people.surplusInBand(band);
            if (labour.isPinned(band) && surplus > 0) {
                out.add(new Need(Palette.WARN, Icons.STAFF, String.format("%,.0f", surplus), "surplus workers · " + band.label(),
                        (labour.isPaidTheFloor(band) ? "Pay is at most " + pct0(LabourMarket.PINNED_TOLERANCE) + " above the minimum wage." : "Pay is near the market minimum.")
                                + " Some workers may leave.",
                        WAGES, "Minimum wage", new Door(WAGES, FLOOR_PAGE), null, false));
            }
        }

        /* ------------------------------- who is shut out: ONE row ------------------------------- */
        BusinessDebtManager credit = em.getBusinessDebtManager();
        List<String> shut = new ArrayList<>();
        for (String sector : Sectors.KEYS) {
            if (credit.isBorrowingBlocked(sector)) {
                String months = String.valueOf(credit.getBlockedMonths(sector));
                shut.add(sector + " for " + months + ("1".equals(months) ? " month" : " months"));
            }
        }
        if (!shut.isEmpty()) {
            out.add(new Need(Palette.BAD, Icons.SECTOR, String.valueOf(shut.size()),
                    shut.size() == 1 ? "sector cannot borrow" : "sectors cannot borrow", String.join(" · ", shut),
                    CREDIT, "Subsidies", new Door(PROMISES, "Subsidies"), null, true));
        }

        /* ------------------------------- tuition ------------------------------- */
        int unaffordable = 0;
        String worst = null;
        for (EducationType type : EducationType.values()) {
            if (type == EducationType.NONE) continue;
            double burden = PolicyPreview.schoolBurden(ui.game, type, schools.getTuitionScaleOf(type), schools.getTuitionSubsidy());
            if (burden >= Education.MAX_BURDEN) {
                unaffordable++;
                if (worst == null) worst = type.getLabel();
            }
        }
        if (unaffordable > 0) {
            out.add(new Need(Palette.BAD, Icons.EDUCATION, String.valueOf(unaffordable),
                    unaffordable == 1 ? "course at or above the affordability limit" : "courses at or above the affordability limit",
                    (unaffordable == 1 ? worst + " · " : "") + "Net tuition ≥ " + pct0(Education.MAX_BURDEN) + " of reference pay per month"
                            + " · Tuition waived " + pct0(schools.getTuitionSubsidy()) + ". High tuition can prevent enrolment.",
                    PROMISES, "Schools · " + pct0(schools.getTuitionSubsidy()) + " subsidy", new Door(PROMISES, "Schools"), null, true));
        }

        /* ------------------------------- the pension is mostly general revenue ------------------------------- */
        double coverage = em.getPensionCoverage();
        if (coverage < .5 && em.getPensionsPaid() > 0) {
            out.add(new Need(Palette.WARN, Icons.CANE, pct0(coverage), "of pensions funded by contributions",
                    "Monthly shortfall · " + money(em.getPensionShortfall()) + " from general revenue", PROMISES,
                    "Pensions", new Door(PROMISES, "Pensions"), null, false));
        }

        /* ------------------------------- subsidies ------------------------------- */
        int kept = 0;
        for (Sector sector : ui.game.getSectors().all()) {
            if (ui.game.isAutoSubsidised(sector)) kept++;
        }
        if (kept > 0 && ui.game.getTotalSubsidyPaid() > 0) {
            out.add(new Need(Palette.WARN, Icons.SECTOR, String.valueOf(kept), kept == 1 ? "sector eligible for automatic subsidies" : "sectors eligible for automatic subsidies",
                    "Subsidies last month · " + money(ui.game.getTotalSubsidyPaid()), PROMISES, "Subsidies", new Door(PROMISES, "Subsidies"), null, false));
        }

        /* ------------------------------- the rule and trust: ONE row ------------------------------- */
        boolean disagrees = false;
        double rule = 0, advised = 0;
        if (px.hasRate()) {
            advised = market.advisedPolicyRate(px.ruleInflation());
            rule = market.ruleRate(px.ruleInflation());
            // ...with the player's hand on the dial: the rule's own walks there in steps (ASH2), and is no disagreement.
            disagrees = !market.isAutopilot() && Math.abs(advised - market.getPolicyRate()) >= .01;
        }
        CityNeeds.Need trust = CityNeeds.prices(ui.game);
        if (disagrees || trust.level() > 0) {
            String tone = trust.level() >= 2 ? Palette.BAD : trust.level() == 1 ? Palette.WARN : Palette.ACCENT;
            String falling = trust.level() > 0 ? credibilityDetail(market, px, trust.level(), disagrees) : "";
            out.add(new Need(tone, Icons.BANK,
                    disagrees ? pct2(rule).replace('-', '−') : trust(ui.game.getCredibility()),
                    disagrees ? "rate under the policy rule" + (Math.abs(rule - advised) > 1e-9 ? " · Limit " + pct2(advised) : "")
                            : "central bank credibility · Falling",
                    "Policy rate " + pct2(market.getPolicyRate()) + falling, MONEY, DIALS_WORDS, new Door(BANK, CentralDials.RATE), null, true));
        }

        /* ------------------------------- the peg and the gold (XR2, the study's alerts) ------------------------------- */
        ForeignAccounts fx = ui.game.getForeignAccounts();
        if (fx.brokeThisMonth()) {
            boolean gold = fx.lastBreakWasGold();
            double jump = Math.expm1(fx.getLastBreakJump());
            out.add(new Need(Palette.BAD, Icons.EXCHANGE, (jump >= 0 ? "+" : "−") + share1(Math.abs(jump)),
                    "change in " + sym() + " per US dollar this month · " + (gold ? "Gold convertibility ended" : "Currency peg ended"),
                    breakReason(fx.getLastBreakCause()) + " The currency floated after the break. A break can reduce central bank credibility.",
                    MONEY, "The currency", new Door(MONEY, CURRENCY_PAGE), null, true));
        } else if (fx.getRegime() == ForeignAccounts.Regime.GOLD && ui.game.getGoldCover() < DebtManager.GOLD_DEFENCE_FROM) {
            double cover = ui.game.getGoldCover();
            boolean under = cover < ForeignAccounts.COVER_RATIO;
            out.add(new Need(under ? Palette.BAD : Palette.WARN, Icons.EXCHANGE, share1(cover),
                    "gold backing for M0 · Required " + pct0(ForeignAccounts.COVER_RATIO),
                    reserveTime(ui.game.getMonthsToFloor()), MONEY, "The currency", new Door(MONEY, CURRENCY_PAGE), null, under));
        } else if (fx.getRegime() == ForeignAccounts.Regime.PEG && fx.monthlyImports() > 0 && fx.importCover() < ForeignAccounts.THIN_COVER) {
            boolean canada = fx.isCanadaGold();
            String cover = plain(ForeignAccounts.VAULT_FLOOR) + (ForeignAccounts.VAULT_FLOOR == 1 ? " month" : " months");
            out.add(new Need(Palette.WARN, Icons.EXCHANGE, String.format("%.1f", fx.importCover()),
                    "months of imports in reserves · " + (canada ? "Reference " : "Minimum ") + cover,
                    canada ? "Canada's gold peg breaks if defending it would exhaust reserves. "
                            + reserveTime(ui.game.getMonthsToFloor(), cover + " of imports")
                            : "The peg can end below this limit. " + reserveTime(ui.game.getMonthsToFloor()), MONEY, "The currency", new Door(MONEY, CURRENCY_PAGE), null, false));
        }

        /* ------------------------------- the money itself ------------------------------- */
        if (ui.game.canReformCurrency()) {
            out.add(new Need(Palette.ACCENT, Icons.BANKNOTE, String.format("%.1f", ui.game.getPriceIndex().getIndex()),
                    "times the founding price level · Currency reform available",
                    "Redenomination changes the unit of account. Purchasing power stays the same.", MONEY, DIALS_WORDS,
                    new Door(BANK, CentralDials.REFORM), null, false));
        }

        /* ------------------------------- at the stops ------------------------------- */
        List<String> atStop = new ArrayList<>();
        if (policy.getProfitTaxRate() >= TaxPolicy.MAX_INCOME_TAX - 1e-9) atStop.add("profit");
        if (policy.getSalesTaxRate()  >= TaxPolicy.MAX_INCOME_TAX - 1e-9) atStop.add("sales");
        if (policy.getWageTaxRate()   >= TaxPolicy.MAX_INCOME_TAX - 1e-9) atStop.add("wage");
        if (!atStop.isEmpty()) {
            String which = String.join(", ", atStop);
            out.add(new Need(Palette.WARN, Icons.ofTax(atStop.size() == 1 ? atStop.get(0) : null), pct0(TaxPolicy.MAX_INCOME_TAX),
                    "maximum base tax rate · " + which,
                    atStop.size() == 1 ? "This rate cannot rise further." : "These rates cannot rise further.", TAXES, "Taxes",
                    new Door(TAXES, atStop.size() == 1 ? capitalised(atStop.get(0)) : POLICY_HOME), null, false));
        }

        /* ------------------------------- zoning (FW8) ------------------------------- */
        ZoningView.Shortfall shortZones = ZoningView.shortfall(ui.game);
        if (shortZones != null) {
            String alone = shortZones.rows().size() == 1 ? shortZones.rows().get(0).sector() : null;
            out.add(new Need(Palette.WARN, Icons.ZONING, String.valueOf(shortZones.rows().size()),
                    alone != null ? "zone below its land allocation" : "zones below their land allocations",
                    alone != null ? zoning.nameOf(alone) : shortZones.rows().size() + " zones need more land.", ZONING,
                    (alone != null ? ZoningScreen.possessive(zoning.nameOf(alone)) + " zone" : ZoningScreen.THE_GROUND) + " · Land office",
                    new Door(ZONING, alone != null ? ZoningScreen.zonePage(alone) : ZoningScreen.THE_GROUND), null, false));
        }

        // The crises first, bad before amber before the rest, each in the order they were found.
        out.sort((a, b) -> a.row() != b.row() ? (a.row() ? -1 : 1) : Integer.compare(rank(a.tone()), rank(b.tone())));
        return out;
    }

    private String retirementShortfall() {
        HouseholdBalance balance = ui.game.getHouseholdBalance();
        int row = HouseholdAccounts.RETIRED;
        if (balance.isGoingShort(row)) return "Retired households plan less discretionary spending than they want.";
        double borrowed = balance.getBorrowed(row);
        return "Per retired household · Savings withdrawn " + moneyFull(balance.getDrawn(row))
                + (borrowed > 0 ? " · Borrowed " + moneyFull(borrowed) : "");
    }

    private static String projectCounts(ResearchView.Overview overview) {
        List<String> counts = new ArrayList<>();
        for (ResearchView.FieldReach field : overview.fields()) {
            counts.add(ResearchScreen.fieldName(field.field()) + " " + field.inReach());
        }
        return String.join(" · ", counts);
    }

    private String credibilityDetail(DebtManager market, PriceIndex index, int level, boolean showTrust) {
        Expectations e = ui.game.getExpectations();
        double miss = e.missFrom(market.getInflationTarget());
        String line = (showTrust ? " · Credibility down to " + trust(e.getCredibility()) : "")
                + String.format(" · Smoothed inflation %.1f points %s target", Math.abs(miss) * 100, miss >= 0 ? "above" : "below");
        if (e.getLean() < 1) {
            double rule = market.holdingPath(index.hasRate() ? index.ruleInflation() : market.getInflationTarget());
            double gap = rule - market.getPolicyRate();
            line += String.format(" · Policy rate %.1f points %s the Standard rule", Math.abs(gap) * 100, gap >= 0 ? "below" : "above");
        }
        return level == 2 ? line + " · Below 50% credibility, inflation influences expectations more than the target." : line;
    }

    private static String breakReason(ForeignAccounts.BreakCause cause) {
        return switch (cause) {
            case VAULT -> "Foreign reserves were insufficient.";
            case COVER -> "The proposed sale exceeded the available gold or threatened the " + pct0(ForeignAccounts.COVER_RATIO) + " gold requirement.";
            case PURCHASE_LIMIT -> "Reserve purchases would exceed the limit.";
            case DOUBT -> "A loss of confidence ended the commitment.";
            case NONE -> "No cause was recorded.";
        };
    }

    private static String reserveTime(double months) {
        return reserveTime(months, "the minimum");
    }

    private static String reserveTime(double months, String threshold) {
        if (Double.isInfinite(months)) return "No current reserve sales.";
        if (months <= 0) return "Reserves are at or below " + threshold + ".";
        return "Time to " + threshold + " at current sales · " + (months < 1 ? "Under a month" : months >= 120 ? "At least 10 years"
                : String.format("%.0f month%s", months, Math.round(months) == 1 ? "" : "s"));
    }
    /** The tiles of THE LAWS, in the areas' order (pure: the probe reads them): each area's figures as the old area card read them, its badge the needs above that are about it. */
    List<Tile> tiles() { return tiles(needs()); }

    List<Tile> tiles(List<Need> needs) {
        List<Tile> out = new ArrayList<>();
        out.add(taxesTile());
        out.add(wagesTile());
        out.add(creditTile());
        out.add(promisesTile());
        out.add(researchTile());
        for (int i = 0; i < out.size(); i++) {
            Tile t = out.get(i);
            int count = 0;
            String tone = null;
            for (Need n : needs) {
                if (!t.area().equals(n.area())) continue;
                count++;
                if (tone == null || rank(n.tone()) < rank(tone)) tone = n.tone();
            }
            out.set(i, new Tile(t.area(), t.icon(), t.title(), t.figure(), t.unit(), t.line(), t.more(), t.gauge(), count, tone));
        }
        return out;
    }

    /** TAXES: what the four taxes took last month, the rates in words, and the take as a bar of profit · sales · wage · property. */
    Tile taxesTile() {
        double[] t = taxesBooked();
        List<Segment> parts = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            parts.add(new Segment(Math.max(0, t[i]), TAX_RAMP[i], false, null, null, TAX_NAMES[i] + " tax\n" + money(t[i]), null));
        }
        TaxPolicy p = policy();
        String rates = p.incomeRatesSplit()
                ? "Profit " + pct2(p.getProfitTaxRate()) + " · Sales " + pct2(p.getSalesTaxRate()) + " · Wage " + pct2(p.getWageTaxRate())
                : "Profit, sales and wage " + pct2(p.getIncomeTaxRate());
        return new Tile(TAXES, Icons.COIN, TAXES, money(taxRaised()), "last month", "Base rates · " + rates + " · Property " + pct2(p.getPropertyTaxRate()) + "/year", null,
                new Gauge(parts, 0, List.of(), "profit", "sales · wage", "property"), 0, null);
    }

    /** WAGES: the floor, how far it stands from what unskilled work goes for, and the three zones on that bar with the floor's tick. */
    Tile wagesTile() {
        LabourMarket labour = ui.game.getLabourMarket();
        double floor = labour.cashMinimumWage();
        FloorView view = FloorView.of(ui.game, floor);
        int pinned = pinnedBands();
        FloorView.Zone zone = view.floorZone();
        // REV-WGB1: where the floor as set and the floor the month strikes from it print differently, the zone is next month's and says so.
        boolean dated = datesDiffer(view, view.floor(), view.heldNow());
        if (dated) zone = view.heldNowZone();
        String binds = zone == null ? "" : dated ? " · " + unitPrice(view.heldNow()) + FROM_NEXT_MONTH + " · " + zoneName(zone)
                : " · " + zoneName(zone);
        List<Segment> zones = List.of(
                new Segment(FloorView.NEVER_UNDER, Palette.CONTROL, false, null, null, ZONE_NEVER_WORDS, null),
                new Segment(FloorView.ALWAYS_OVER - FloorView.NEVER_UNDER, Palette.HOVER, false, null, null, ZONE_GLUT_WORDS, null),
                new Segment(FloorView.GAUGE_TOP - FloorView.ALWAYS_OVER, Palette.WARN + "33", false, null, null, ZONE_ALWAYS_WORDS, null));
        List<Tick> ticks = new ArrayList<>();
        ticks.add(new Tick(view.floorOverGoing(), Palette.TEXT_HEAD, 3, "Minimum " + pct0(view.floorOverGoing()),
                "Monthly minimum wage " + unitPrice(view.floor()) + " · " + pct0(view.floorOverGoing()) + " of unskilled base pay"));
        ticks.add(new Tick(FloorView.NEVER_UNDER, Palette.TEXT_MUTED, 1, null, ZONE_NEVER_WORDS));
        ticks.add(new Tick(FloorView.ALWAYS_OVER, Palette.TEXT_MUTED, 1, null, ZONE_ALWAYS_WORDS));
        return new Tile(WAGES, Icons.STAFF, WAGES, unitPrice(floor), dated ? "minimum wage set/month" : "minimum wage/month",
                pct0(view.floorOverGoing()) + " of " + unitPrice(view.goingRate()) + " base pay" + binds,
                pinned + (pinned == 1 ? " wage band" : " wage bands") + " near minimum with excess labour",
                new Gauge(zones, FloorView.GAUGE_TOP, apartNames(ticks, FloorView.GAUGE_TOP), "<" + pct0(FloorView.NEVER_UNDER) + "\nBelow target\nrange",
                        pct0(FloorView.NEVER_UNDER) + "–" + pct0(FloorView.ALWAYS_OVER) + "\nMay bind\nin surplus",
                        ">" + pct0(FloorView.ALWAYS_OVER) + "\nMay bind\nin shortage"), 0, null);
    }

    /** CREDIT: the minimum the rule that binds the bank asks, where the bank stands against it, and the rule's own range with the floor and the bank marked. */
    Tile creditTile() {
        Bank bank = ui.game.getBank();
        boolean leverage = bank.leverageBinds();
        boolean lent = leverage || bank.getWeightedBook() > 0;
        BankRules.Dial dial = leverage ? BankRules.Dial.LEVERAGE_MINIMUM : BankRules.Dial.CAPITAL_MINIMUM;
        String line;
        if (bank.isInsolvent()) {
            line = "The bank has failed.";
        } else if (!lent) {
            line = bank.getBranches() == 0 ? "No operating branches" : "No risk-weighted assets";
        } else {
            String other = leverage
                    ? (bank.getWeightedBook() > 0 ? "Risk-based ratio " + share1(bank.capitalRatio()) + " · Minimum " + share1(bank.capitalMinimum()) : "No risk-weighted assets")
                    : (bank.exposure() > 0 ? "Leverage ratio " + share1(bank.leverageRatio()) + " · Minimum " + share1(bank.leverageMinimum()) : "Leverage ratio unavailable");
            line = "Actual " + share1(bank.bindingRatio()) + " · " + (leverage ? "Total assets " : "Risk-weighted assets ")
                    + money(leverage ? bank.exposure() : bank.getWeightedBook()) + " · " + other;
        }
        List<Tick> ticks = new ArrayList<>();
        ticks.add(new Tick(bank.bindingMinimum() - dial.min, Palette.TEXT_HEAD, 3, "Min " + share1(bank.bindingMinimum()),
                "Required " + (leverage ? "leverage" : "risk-based") + " ratio " + share1(bank.bindingMinimum())));
        if (lent && !bank.isInsolvent()) {
            ticks.add(new Tick(bank.bindingRatio() - dial.min, Palette.GOOD, 3, "Bank " + share1(bank.bindingRatio()),
                    "Actual " + (leverage ? "leverage" : "risk-based") + " ratio " + share1(bank.bindingRatio())));
        }
        List<Segment> track = List.of(new Segment(Math.max(0, bank.bindingMinimum() - dial.min), Palette.CONTROL, false, null, null,
                "Below the required ratio", null));
        return new Tile(CREDIT, Icons.SAFE, CREDIT, pct2(bank.bindingMinimum()), leverage ? "minimum leverage ratio" : "minimum risk-based ratio", line,
                null, new Gauge(track, dial.max - dial.min, apartNames(ticks, dial.max - dial.min), pct0(dial.min), null, pct0(dial.max)), 0, null);
    }

    /** PROMISES: what the treasury pays on pensions, EI and food, how well the pension is covered, who is protected, and last month's six promises as one bar. */
    Tile promisesTile() {
        PolicyPreview.Promises p = PolicyPreview.promises(ui.game);
        EconomyManager em = ui.game.getEconomyManager();
        int protectedCount = 0;
        for (Sector s : ui.game.getSectors().all()) if (ui.game.isAutoSubsidised(s)) protectedCount++;
        PromisesFlow flow = PromisesFlow.of(ui.game);
        String[] keys = {PromisesFlow.SENIORS, PromisesFlow.OUT_OF_WORK, PromisesFlow.HUNGRY, PromisesFlow.SICK, PromisesFlow.STUDENTS, PromisesFlow.SECTORS};
        String[] names = {"Pensions", "EI", "Food assistance", "Health", "Schools", "Subsidies"};
        String[] colours = {Palette.MONEY_DARK, Palette.MONEY, Palette.MONEY_LIGHT, Palette.PEOPLE, Palette.PEOPLE_LIGHT, Palette.RAMP_REST};
        List<Segment> parts = new ArrayList<>();
        for (int i = 0; i < keys.length; i++) {
            PromisesFlow.Promise promise = flow.promise(keys[i]);
            double amount = promise == null ? 0 : promise.amount();
            parts.add(new Segment(Math.max(0, amount), colours[i], false, null, null, names[i] + " · Gross spending\n" + money(amount), null));
        }
        return new Tile(PROMISES, Icons.POPULATION, PROMISES, money(p.total()), "pension and EI gaps plus subsidies, student grants and food assistance",
                em.getPensionsPaid() > 0 ? "Contributions / current pensions " + pct0(em.getPensionCoverage()) : "No pension due at current rates",
                "Automatic subsidies · " + protectedCount + (protectedCount == 1 ? " sector" : " sectors") + "\nGross spending by programme",
                new Gauge(parts, 0, List.of(), "Pensions", "EI · Food assistance\nHealth · Schools", "Subsidies"), 0, null);
    }

    /** RESEARCH: the researchers at work, what was found, what is in reach, and the researchers by field as a bar. */
    Tile researchTile() {
        ResearchView.Overview ov = ResearchView.overview(ui.game);
        List<Segment> parts = new ArrayList<>();
        for (ResearchView.FieldReach r : ov.fields()) {
            parts.add(new Segment(Math.max(0, r.total()), ResearchScreen.fieldColour(r.field()), false, null, null,
                    ResearchScreen.fieldName(r.field()) + " · Including idle staff\n" + ResearchScreen.researchersWords(r.total()), null));
        }
        return new Tile(RESEARCH, Icons.FLASK, RESEARCH, people(ov.working()), "active researchers",
                "Discoveries · Local " + ov.foundHere() + " · Abroad " + ov.fromAbroad() + " · Available projects · " + projectCounts(ov), null,
                new Gauge(parts, 0, List.of(), ov.researchBill() > 0 ? "Monthly public operating cost " + money(ov.researchBill()) : "No monthly public operating costs",
                        null, ov.fields().size() + " fields"), 0, null);
    }

    /** Where a hub button lands: another tab's door (the central bank's dials, at the row a BANK door names: CentralDials.RATE, REFORM; a category of Build), or a Policy area and page. */
    void go(Door d) {
        if (BANK.equals(d.area())) ui.bankScreen.openCentral(CentralBankScreen.DIALS, d.page());
        else if (BUILD.equals(d.area())) ui.buildScreen.openCategory(d.page());
        else open(d.area(), d.page());
    }

    /** The hub's two links for the line that says where Money and Zoning went: The dials on Bank (UX22), and the Land office's Zoning (UX21; open() sends Zoning's names there). */
    static final Door MOVED_RATE = new Door(BANK, CentralDials.RATE), MOVED_ZONING = new Door(ZONING, ZoningScreen.PAGES[0]);

    void hubPage(VBox page) {
        // Kept (KP6): each part is a scope of its own, the rows and tiles inside it each a scope keyed by their place, so the clock's redraw sets the month
        // on the nodes on show and the scroll never moves.
        List<Need> needs = needs();
        page.getChildren().add(Kept.scope("needs", () -> needsSection(needs)));
        List<Tile> tiles = tiles(needs);
        page.getChildren().add(Kept.scope("laws", () -> lawsSection(tiles)));
        page.getChildren().add(Kept.scope("moved", this::movedLine));
    }

    /** NEEDS A DECISION: its rows, and the quiet line under them. */
    VBox needsSection(List<Need> needs) {
        List<Need> crises = new ArrayList<>(), rest = new ArrayList<>();
        for (Need n : needs) (n.row() ? crises : rest).add(n);
        VBox box = Kept.column(6);
        box.getChildren().add(Kept.scope("head", () -> sectionHead("POLICY ALERTS", null, quiet("Highlighted " + crises.size()))));
        if (needs.isEmpty()) {
            box.getChildren().add(Kept.scope("nothing", () -> ringCard(null, 1, Palette.GOOD, "No policy alerts", NOTHING_BINDING_INFO,
                    firstWords(NOTHING_BINDING_INFO), null, Palette.TEXT_MUTED, 56, false, null, null, null)));
            return box;
        }
        if (crises.isEmpty()) box.getChildren().add(Kept.scope("none", () -> muted("No highlighted alerts.")));
        for (int i = 0; i < crises.size(); i++) {
            Need n = crises.get(i);
            box.getChildren().add(Kept.scope("need:" + i, () -> needRow(n)));
        }
        if (!rest.isEmpty()) box.getChildren().add(Kept.scope("quiet", () -> quietLine(rest)));
        return box;
    }

    /** One crisis: its icon in its tone, its figure big and its sentence, a muted line under them, and at the right the dial that answers it (and a second button where it has one). */
    HBox needRow(Need n) {
        Region icon = Kept.scope("icon", () -> iconSquare(n.icon(), n.tone(), 30, 16));
        Label big = figure(n.figure(), Palette.SIZE_LEAD, n.tone());
        Label sentence = words(n.sentence(), Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
        HBox.setHgrow(sentence, Priority.ALWAYS);
        HBox said = Kept.row(Palette.GAP, big, sentence);
        said.setAlignment(Pos.BASELINE_LEFT);
        VBox text = Kept.column(2, said, muted(n.line()));
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox buttons = Kept.row(6);
        if (n.also() != null) {
            buttons.getChildren().add(Kept.scope("also", () -> doorPill(n.also().words(), n.also().icon(), Palette.BUILDING, () -> go(n.also().door()))));
        }
        buttons.getChildren().add(Kept.scope("dial", () -> doorPill(n.dial(), n.icon(), Palette.MONEY, () -> go(n.door()))));
        buttons.setAlignment(Pos.CENTER_RIGHT);
        HBox row = Kept.row(10, icon, text, buttons);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle("-fx-padding: 8 12 8 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + " " + Palette.EDGE + " "
                + Palette.EDGE + " " + n.tone() + "; -fx-border-width: 1 1 1 3;");
        return row;
    }

    /** What is not a crisis, as one quiet line: how many, the first in words and a link to its dial. */
    HBox quietLine(List<Need> rest) {
        Need first = rest.get(0);
        Label count = Kept.scope("count", () -> tag("+" + rest.size(), first.tone()));
        String said = first.figure() + " " + first.sentence() + (first.line().isEmpty() ? "" : " · " + first.line())
                + (rest.size() > 1 ? " · Other alerts " + (rest.size() - 1) : "");
        Label sentence = words(said, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        HBox.setHgrow(sentence, Priority.ALWAYS);
        HBox line = Kept.row(8, count, sentence, hubLink(first.dial() + " ›", first.door()));
        line.setAlignment(Pos.CENTER_LEFT);
        line.setStyle("-fx-padding: 0 4 0 4;");
        return line;
    }

    /** Words that are a door: the accent colour, never cut, the hand under the pointer. */
    Label hubLink(String words, Door door) {
        Label l = Kept.label(words);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.ACCENT));
        l.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(l.cursorProperty(), javafx.scene.Cursor.HAND);
        Kept.give(l.onMouseClickedProperty(), e -> go(door));
        return l;
    }

    /** THE LAWS: the five tiles and the recent decisions in two columns. */
    VBox lawsSection(List<Tile> tiles) {
        VBox box = Kept.column(6);
        box.getChildren().add(Kept.scope("head", () -> sectionHead("SETTINGS", null, quiet("5 areas"))));
        box.getChildren().add(Kept.scope("grid", () -> {
            GridPane grid = equalColumns(2, TILE_GAP);
            for (int i = 0; i < tiles.size(); i++) {
                Tile t = tiles.get(i);
                final int at = i;
                Kept.scope("tile:" + t.area(), () -> {
                    VBox c = tileCard(t);
                    GridPane.setFillHeight(c, true);
                    c.setMaxHeight(Double.MAX_VALUE);
                    grid.add(c, at % 2, at / 2);
                });
            }
            final int sixth = tiles.size();
            Kept.scope("decisions", () -> {
                VBox c = decisionsCard();
                GridPane.setFillHeight(c, true);
                c.setMaxHeight(Double.MAX_VALUE);
                grid.add(c, sixth % 2, sixth / 2);
            });
            return grid;
        }));
        return box;
    }

    /** One area's tile: a door to the area, its icon and title with the badge and "›", its figure and unit, one or two lines of state and the gauge. */
    VBox tileCard(Tile t) {
        Label arrow = Kept.label("›");
        arrow.setStyle(Palette.strong(Palette.SIZE_HEADING + 2, Palette.TEXT_MUTED));
        HBox right = Kept.row(6);
        if (t.badge() > 0) right.getChildren().add(Kept.scope("badge", () -> tag(String.valueOf(t.badge()), t.badgeTone())));
        right.getChildren().add(arrow);
        right.setAlignment(Pos.CENTER_RIGHT);
        HBox headline = Kept.row(6, figure(t.figure(), Palette.SIZE_LEAD + 3, Palette.TEXT_HEAD), words(t.unit(), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        headline.setAlignment(Pos.BASELINE_LEFT);
        return doorCard(() -> open(t.area(), null), cardHead(t.icon(), Palette.MONEY, t.title(), null, right), headline,
                words(t.line(), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL),
                t.more() == null ? null : Kept.scope("more", () -> muted(t.more())),
                Kept.scope("gauge", () -> gaugeBox(t.gauge())));
    }

    /** A gauge drawn: its bar, and under it the words at its two ends and its middle - no bare bar. */
    VBox gaugeBox(Gauge g) {
        HBox ends = Kept.row(4, quiet(g.left()));
        if (g.middle() != null) ends.getChildren().addAll(grower(), quiet(g.middle()));
        ends.getChildren().addAll(grower(), quiet(g.right()));
        return Kept.column(2, segmentBar(g.parts(), g.scale(), g.ticks(), 0, 8), ends);
    }

    /** A spacer that takes the room between two labels. */
    private static Region grower() {
        Region r = Kept.region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    /** How many of the latest decisions the hub lists. */
    static final int RECENT_DECISIONS = 3;

    /** Read the recorded amount in its original currency, including decisions restored from a save. */
    static String decisionWords(DecisionLog.Entry e) {
        String label = e.label();
        if (!DecisionLog.PROMISE.equals(e.kind())) return label;
        String amount = "Wage floor to ", average = "Wage floor tied to the average wage at ";
        if (label.startsWith(amount) && label.endsWith(" a month"))
            return "Minimum wage set to " + label.substring(amount.length()) + " at founding prices";
        if (label.startsWith(average)) return "Minimum wage target · " + label.substring(average.length()) + " of average pay";
        return switch (label) {
            case "Wage floor tied to prices" -> "Minimum wage · Price indexation";
            case "Wage floor tied to nothing: a cash figure" -> "Minimum wage · Fixed cash amount";
            default -> label;
        };
    }

    /** The sixth card: the latest three decisions of the policy kinds, each opening History at its month, and the door to every one. */
    VBox decisionsCard() {
        List<DecisionLog.Entry> recent = recentDecisions(RECENT_DECISIONS);
        VBox c = Kept.column(6, cardHead(Icons.REPORTS, Palette.MONEY, "Recent decisions", null, null));
        if (recent.isEmpty()) {
            c.getChildren().add(Kept.scope("none", () -> muted("No policy decisions recorded.")));
        }
        for (int i = 0; i < recent.size(); i++) {
            DecisionLog.Entry e = recent.get(i);
            c.getChildren().add(Kept.scope("decision:" + i, () -> {
                Label month = quiet(String.format("m%,d", e.month()));
                month.setMinWidth(46);
                Label what = words(decisionWords(e), Palette.SIZE_LABEL + 1, Palette.TEXT_BODY);
                HBox.setHgrow(what, Priority.ALWAYS);
                HBox row = Kept.row(6, month, what);
                row.setAlignment(Pos.CENTER_LEFT);
                Kept.give(row.cursorProperty(), javafx.scene.Cursor.HAND);
                Kept.give(row.onMouseClickedProperty(), ev -> ui.historyScreen.openAtMonth(e.month()));
                Kept.tip(row, "Opens History at " + CityCalendar.formatShort(e.month()) + ".", 300);
                return row;
            }));
        }
        c.getChildren().add(Kept.scope("every", () -> {
            Label every = Kept.label("History ›");
            every.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.ACCENT));
            Kept.give(every.cursorProperty(), javafx.scene.Cursor.HAND);
            Kept.give(every.onMouseClickedProperty(), ev -> ui.historyScreen.openOn("revenue", "surplus"));
            return every;
        }));
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle(cardStyle(Palette.EDGE));
        return c;
    }

    /** The line that says where Money and Zoning went: the rate, the currency and reform to the central bank's dials, the ground and the forest law to the Land office - each link opens the new home (MOVED_RATE, MOVED_ZONING). */
    FlowPane movedLine() {
        FlowPane line = flowOf(4, 2, muted("Bank · Policy rate and currency reform"), hubLink("The dials ›", MOVED_RATE),
                muted("· Land office · Forest protection"), hubLink("Zoning ›", MOVED_ZONING));
        line.setStyle("-fx-padding: 2 4 0 4;");
        return line;
    }

    /* =====================================================================
       CREDIT (UX23, mockup 5): where the bank stands and the rule that binds it; each bank rule on a track (the law's knob, the bank today a
       green tick, its own target a grey one, the binding rule's track amber); the window; the borrowers' rules, a row each. Money's Bank rules
       moved here and are not copied: the central bank's holdings rules are on Bank > Central bank > The dials (CentralDials).
       ===================================================================== */

    /** The bank rules drawn on a track, in the order the page shows them: the bank's own (LE1's large-exposure limit among them: the most one borrower group may owe against the bank's capital), then the window's (the page's two groups). Every BankRules.Dial is in one of these three lists: PolicyPagesCheck counts a slider for each. */
    static final BankRules.Dial[] ON_THE_BANK = {BankRules.Dial.CAPITAL_MINIMUM, BankRules.Dial.COUNTERCYCLICAL, BankRules.Dial.LEVERAGE_MINIMUM,
            BankRules.Dial.RESERVE_REQUIREMENT, BankRules.Dial.LARGE_EXPOSURE};
    static final BankRules.Dial[] THE_WINDOW = {BankRules.Dial.WINDOW_SPREAD, BankRules.Dial.WINDOW_LIMIT};
    /** ...and the rules that bear on borrowers, which are BankRules' too: the mortgage's debt to income and loan to cost, and business credit. */
    static final BankRules.Dial[] ON_BORROWERS = {BankRules.Dial.MORTGAGE_DTI, BankRules.Dial.MORTGAGE_LTC, BankRules.Dial.BUSINESS_LTA};

    /** The colours of a track's ticks: the bank today, and its own target. */
    static final String TICK_BANK = Palette.GOOD, TICK_TARGET = Palette.TEXT_MUTED;

    /** The icon of each bank rule's row. */
    static String ruleIcon(BankRules.Dial dial) {
        return switch (dial) {
            case WINDOW_SPREAD, WINDOW_LIMIT -> Icons.SAFE;
            case MORTGAGE_LTC, MORTGAGE_DTI -> Icons.HOMES;
            case BUSINESS_LTA -> Icons.SECTOR;
            default -> Icons.BANK;
        };
    }

    void creditPage(VBox p) {
        Bank bank = ui.game.getBank();
        p.getChildren().add(Kept.scope("stands", () -> bankStands(bank)));
        p.getChildren().add(Kept.scope("binds", () -> bindingAlarm(bank)));
        p.getChildren().add(Kept.scope("head:bank", () -> sectionHead("BANK RULES", "Changes apply immediately. Green marks the bank’s current ratio.", null)));
        for (BankRules.Dial d : ON_THE_BANK) p.getChildren().add(Kept.scope("rule:" + d.name(), () -> ruleRow(bank, d)));
        p.getChildren().add(Kept.scope("head:window", () -> sectionHead("DISCOUNT WINDOW", "Overnight loans from the central bank require collateral.", null)));
        for (BankRules.Dial d : THE_WINDOW) p.getChildren().add(Kept.scope("rule:" + d.name(), () -> ruleRow(bank, d)));
        p.getChildren().add(Kept.scope("head:borrowers", () -> sectionHead("BORROWING LIMITS", null, null)));
        for (BankRules.Dial d : ON_BORROWERS) p.getChildren().add(Kept.scope("rule:" + d.name(), () -> ruleRow(bank, d)));
        CreditRules credit = bank.credit();
        for (CreditRules.Dial d : CreditRules.Dial.values()) {
            // ...what the bank keeps of the loans it sells is its own line, after the home loan's terms (LP1).
            if (d == CreditRules.Dial.RETENTION)
                p.getChildren().add(Kept.scope("head:sold", () -> sectionHead("LOAN SALES", null, null)));
            p.getChildren().add(Kept.scope("lending:" + d.name(), () -> lendingRow(credit, d)));
            if (d == CreditRules.Dial.CARD_MINIMUM) p.getChildren().add(Kept.scope("cardLine", () -> muted(CreditRulesPane.cardLine(ui.game))));
            if (d == CreditRules.Dial.AMORTIZATION) p.getChildren().add(Kept.scope("homeLine", () -> muted(CreditRulesPane.homeLine(ui.game))));
        }
    }

    /** WHERE THE BANK STANDS: its book and equity, its capital on the risk-weighted book against its minimum, and its leverage (Bank's getters). */
    HBox bankStands(Bank bank) {
        return statRow(
                Kept.scope("book", () -> stat("TOTAL EXPOSURE", money(bank.exposure()), Palette.TEXT_HEAD, "Equity " + money(bank.equity()))),
                Kept.scope("capital", () -> stat("CAPITAL RATIO", ratioWords(bank.capitalRatio()), Palette.TEXT_HEAD,
                        "Minimum " + pct2(bank.capitalMinimum()))),
                Kept.scope("leverage", () -> stat("LEVERAGE", ratioWords(bank.leverageRatio()), bank.leverageBinds() ? Palette.WARN : Palette.TEXT_HEAD,
                        bank.leverageBinds() ? "Binding · Target " + pct2(bank.leverageTarget()) : "Minimum " + pct2(bank.leverageMinimum()))));
    }

    /** A ratio the bank reports, as words: a dash while it has nothing on its books (Bank answers an unbounded one). */
    static String ratioWords(double ratio) { return ratio < 1e6 ? pct2(ratio) : "–"; }

    /** THE RULE THAT BINDS: the ratio on the measure that binds (Bank.bindingRatio()), its minimum and its target, in words. */
    HBox bindingAlarm(Bank bank) {
        boolean lev = bank.leverageBinds();
        Label big = figure(ratioWords(bank.bindingRatio()), Palette.SIZE_LEAD, Palette.WARN);
        Label what = words(lev ? "Leverage constraint" : "Capital constraint", Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
        HBox said = Kept.row(Palette.GAP, big, what);
        said.setAlignment(Pos.BASELINE_LEFT);
        Label how = muted("Equity " + money(bank.equity()) + (lev ? " · Exposure " + money(bank.exposure())
                : " · Risk-weighted assets " + money(bank.getWeightedBook()))
                + " · Minimum " + pct2(bank.bindingMinimum()) + " · Target " + pct2(bank.bindingTarget()));
        VBox text = Kept.column(2, said, how);
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox row = Kept.row(10, Kept.scope("icon", () -> iconSquare(Icons.BANK, Palette.WARN, 30, 16)), text);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 8 12 8 12; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: "
                + Palette.EDGE + " " + Palette.EDGE + " " + Palette.EDGE + " " + Palette.WARN + "; -fx-border-width: 1 1 1 3;");
        return row;
    }

    /** Whether this rule is the one that binds the bank today (Bank.leverageBinds(): the leverage floor, else the capital minimum). */
    static boolean binds(Bank bank, BankRules.Dial d) {
        return d == BankRules.Dial.LEVERAGE_MINIMUM ? bank.leverageBinds() : d == BankRules.Dial.CAPITAL_MINIMUM && !bank.leverageBinds();
    }

    /** The ticks of a rule's track: the bank today and its own target, where Bank reads a figure for the rule (capital and leverage); none for the rest. */
    static List<Line.Mark> ruleMarks(Bank bank, BankRules.Dial d) {
        List<Line.Mark> marks = new ArrayList<>();
        double now = Double.NaN, target = Double.NaN;
        if (d == BankRules.Dial.CAPITAL_MINIMUM) { now = bank.capitalRatio(); target = bank.capitalTarget(); }
        if (d == BankRules.Dial.LEVERAGE_MINIMUM) { now = bank.leverageRatio(); target = bank.leverageTarget(); }
        if (now < 1e6) marks.add(new Line.Mark(now, TICK_BANK, "the bank " + pct2(now)));
        if (!Double.isNaN(target)) marks.add(new Line.Mark(target, TICK_TARGET, "its target " + pct2(target)));
        return marks;
    }

    /** One bank rule: its name and what it does, its Ladder (the law's knob: the dial's ends, step and reading), its track with the bank's ticks, amber if it binds. */
    VBox ruleRow(Bank bank, BankRules.Dial d) {
        boolean binds = binds(bank, d);
        Ladder ladder = BankRulesPane.ladder(bank.rules(), d, this::showPolicyMenu, PANEL_DIAL);
        double slider = Math.max(60, PANEL_DIAL - Ladder.READING - 2 * Ladder.BUTTON - 3 * Ladder.GAP);
        List<Line.Mark> marks = ruleMarks(bank, d);
        List<Node> rows = new ArrayList<>();
        rows.add(ruleHead(ruleIcon(d), d.label, d.explanation, binds ? "binds" : null));
        if (d == BankRules.Dial.COUNTERCYCLICAL) rows.add(muted("Basel III  0–2.5%"));
        if (d == BankRules.Dial.LARGE_EXPOSURE) rows.add(muted("Basel  25% of Tier 1 capital"));
        rows.add(ladder.compact().build());
        if (!marks.isEmpty() || binds) {
            Line line = Kept.of(Line.class, Line::new);
            line.getProperties().put("rule", d.name());
            line.set(d.min, d.max, List.of(), marks, Double.NaN, "", binds, slider);
            HBox lane = Kept.row(0, line);
            javafx.geometry.Insets under = new javafx.geometry.Insets(0, 0, 0, Ladder.BUTTON + Ladder.GAP);
            if (!under.equals(lane.getPadding())) lane.setPadding(under);   // only where it differs: a second draw sets nothing (KeptCheck 92)
            rows.add(lane);
        }
        VBox c = cardBody(rows.toArray(new Node[0]));
        c.setStyle(cardStyle(binds ? Palette.WARN : Palette.EDGE));
        return c;
    }

    /** One of the borrowers' rules (HO4's CreditRules): its name and what it does, and its Ladder, set at once. */
    VBox lendingRow(CreditRules rules, CreditRules.Dial d) {
        String definition = switch (d) {
            case CARD_RATE_CAP -> "Maximum annual interest on credit cards.";
            case CARD_MINIMUM -> "Minimum monthly repayment as a share of the balance.";
            case STRESS_ADD -> "The city adds this margin to the contract rate for both debt service tests.";
            case AMORTIZATION -> "Repayment period for new mortgages. Existing terms stay fixed.";
            case RETENTION -> "The bank keeps this share of each uninsured loan it sells. The city covers insured losses.";
            default -> d.explanation;
        };
        String benchmark = switch (d) {
            case CARD_RATE_CAP -> "Canada  60% before January 2025 · 35% since";
            case CARD_MINIMUM -> "Minimum  Interest + " + pct0(Bank.CARD_MIN_PRINCIPAL) + " if higher · Typical 3% · Quebec 5%";
            case STRESS_ADD -> "Canada  Insured October 2016 · 5-year posted rate\nUninsured January 2018 · Higher of posted or contract + 2 points\nFloor since June 2021  5.25% · City  No floor";
            case MIN_DOWN -> "Below " + pct0(ham.citybuildersim.HomeLoan.INSURED_BELOW) + "  Insurance premium added to loan";
            case AMORTIZATION -> "Canada  40 years (2006–08) · Insured 25 (2012) · First home 30 (December 2024)";
            case RETENTION -> "US  5% · Insured loans exempt";
            default -> null;
        };
        VBox c = cardBody(ruleHead(lendingIcon(d), d.label, definition, null));
        if (benchmark != null) c.getChildren().add(muted(benchmark));
        c.getChildren().add(CreditRulesPane.ladder(rules, d, this::showPolicyMenu, PANEL_DIAL).compact().build());
        c.setStyle(cardStyle(Palette.EDGE));
        return c;
    }

    /** The borrowers' rules' icons: the card's, then the home loan's, then the loans the bank sells. */
    static String lendingIcon(CreditRules.Dial d) {
        if (d == CreditRules.Dial.RETENTION) return Icons.HANDSHAKE;
        return d == CreditRules.Dial.CARD_RATE_CAP || d == CreditRules.Dial.CARD_MINIMUM ? Icons.BANKNOTE : Icons.HOMES;
    }

    /** A rule's head: its icon, its name, a chip when it binds, and its definition in an (i). */
    private Node ruleHead(String icon, String name, String says, String chip) {
        Label n = words(name, Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD);
        HBox top = Kept.row(Palette.GAP, Kept.scope("icon", () -> iconSquare(icon, chip == null ? Palette.MONEY : Palette.WARN, 24, 13)), n);
        if (chip != null) top.getChildren().add(Kept.scope("chip", () -> chip(chip, Palette.WARN)));
        top.setAlignment(Pos.CENTER_LEFT);
        top.getChildren().add(infoButton(says, true));
        return top;
    }

    /** P2: what the hub says when nothing is binding. */
    static final String NOTHING_BINDING_INFO = "Review current settings below. Alerts appear here when a policy needs attention.";

    /** The last `n` decisions of the kinds this tab makes - taxes, promises, the central bank, the currency, zoning - newest first. */
    List<DecisionLog.Entry> recentDecisions(int n) {
        List<DecisionLog.Entry> all = ui.game.getDecisions().entries();
        List<DecisionLog.Entry> out = new ArrayList<>();
        for (int i = all.size() - 1; i >= 0 && out.size() < n; i--) {
            DecisionLog.Entry e = all.get(i);
            if (isPolicyKind(e.kind())) out.add(e);
        }
        return out;
    }

    static boolean isPolicyKind(String kind) {
        return DecisionLog.TAX.equals(kind) || DecisionLog.PROMISE.equals(kind)
                || DecisionLog.CENTRAL_BANK.equals(kind) || DecisionLog.CURRENCY.equals(kind)
                || DecisionLog.ZONING.equals(kind);
    }

    /* ------------------------------ an area card (Zoning's and Research's own, no longer on the hub) ------------------------------ */

    /** One area card: its icon and title with "›", its figure, a small picture, one line and a foot - the whole a door. */
    VBox areaCard(String svg, String title, String figure, Node picture, String line, String foot, Runnable go) {
        Label arrow = Kept.label("›");
        arrow.setStyle(Palette.strong(Palette.SIZE_HEADING + 2, Palette.TEXT_MUTED));
        return doorCard(go, cardHead(svg, Palette.MONEY, title, null, arrow),
                figure(figure, Palette.SIZE_LEAD, Palette.TEXT_HEAD), picture,
                words(line, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL),
                foot == null ? null : Kept.scope("foot", () -> muted(foot)));
    }

    /** The money ramp the four taxes are drawn in, profit to property (the spec's 3.1): darker to lighter, then the rest. */
    static final String[] TAX_RAMP = {Palette.MONEY_DARK, Palette.MONEY, Palette.MONEY_LIGHT, Palette.RAMP_REST};

    /** The four taxes last month, profit · sales · wage · property: the budget's first four revenue lines (BudgetLines), not summed again here (REV-TXS1-B). */
    double[] taxesBooked() {
        List<Double> lines = BudgetLines.revenueAmounts(ui.game.getEconomyManager().getNationalAccounts());
        return new double[] {lines.get(0), lines.get(1), lines.get(2), lines.get(3)};
    }

    /** The four taxes by name, profit to property: their cards, the bar's parts and their pages. */
    static final String[] TAX_NAMES = {"Profit", "Sales", "Wage", "Property"};

    /** Slices as one bar filling its card, each part's name and money its tooltip (a part below nothing draws nothing). */
    static SegmentBar sliceBar(List<Slice> slices) {
        List<Segment> parts = new ArrayList<>();
        for (Slice s : slices) {
            parts.add(new Segment(Math.max(0, s.amount()), s.colour(), false, null, null,
                    s.name() + "\n" + money(s.amount()), null));
        }
        return segmentBar(parts, 0, List.of(), 0, 12);
    }

    /** An area's icon, as its chip has it; the old doors' too (the bank for Money, the flag on a plot for Zoning). */
    static String areaIcon(String area) {
        for (int i = 0; i < AREAS.length; i++) if (AREAS[i].equals(area)) return AREA_ICONS[i];
        if (MONEY.equals(area)) return Icons.BANK;
        if (ZONING.equals(area)) return Icons.ZONING;
        return Icons.POLICY;
    }

    /** Inflation as a signed share to one place, with a true minus: "+0.2%". */
    static String signedPct1(double v) {
        double shown = unsigned0(v * 100, 1);
        return Formats.INSTANCE.change(shown / 100, 0, "%+.1f%%").replace('-', '−');
    }

    /* ------------------------------ what is biting ------------------------------ */

    /**
     * A lever that is forcing something: its colour (a verdict), its heading
     * and what it means, and where it is undone - the area and page its door
     * opens, and the door's words.
     */
    record Flag(String tone, String heading, String body, String area, String page, String door) { }

    /**
     * The levers that are currently forcing something. Since UX23 the hub draws needs() and no longer this list; it stays as the model of
     * those conditions that ZoningViewCheck reads (its WHAT IS BITING section), and needs() reads the same getters.
     *
     * Never a lever that is merely set to something, only one whose setting
     * is having an effect somebody would want to know about. Jerus asked for
     * flags on the landing rather than a second summary: a lever that is
     * merely set is not news, and a lever that is forcing somebody's hand is.
     * Every one of these is a consequence the player can undo from this tab.
     */
    List<Flag> policyFlags() {

        List<Flag> out = new ArrayList<>();

        EconomyManager em = ui.game.getEconomyManager();
        TaxPolicy policy = em.getTaxPolicy();
        LabourMarket labour = ui.game.getLabourMarket();
        PopulationManager people = ui.game.getPopulationManager();
        Education schools = ui.game.getEducation();
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();

        /* --------------------------- the wage floor ---------------------------
         * isPinned() as the model has it (the spec's D7), against the floor in
         * today's money since 0.7.47 (the model fixes' B8).
         */
        for (WageBand band : WageBand.values()) {
            double surplus = people.surplusInBand(band);
            if (labour.isPinned(band) && surplus > 0) {
                out.add(new Flag(Palette.WARN, band.label() + " cannot get any cheaper",
                        String.format("%,.0f more of them than there is work, and their wage "
                        + "is already " + (labour.isPaidTheFloor(band) ? "at the floor" : "as low as the market goes")
                        + ". They leave the city instead of taking "
                        + "less.", surplus), WAGES, "The floor", "The floor"));
            }
        }

        /* ---------------------------- who is shut out ---------------------------- */
        BusinessDebtManager credit = em.getBusinessDebtManager();
        for (String sector : Sectors.KEYS) {
            if (credit.isBorrowingBlocked(sector)) {
                out.add(new Flag(Palette.BAD, sector + " cannot borrow",
                        credit.getBlockedMonths(sector) + " more months of it. A sector that "
                        + "went under cannot borrow to build, and a subsidy is the only thing on "
                        + "this tab that reaches it.", PROMISES, "Subsidies", "Subsidies"));
            }
        }

        /* ------------------------------- tuition ------------------------------- */
        int shut = 0;
        String worst = null;
        for (EducationType type : EducationType.values()) {
            if (type == EducationType.NONE) continue;
            double burden = PolicyPreview.schoolBurden(ui.game, type, schools.getTuitionScaleOf(type),
                    schools.getTuitionSubsidy());
            if (burden >= Education.MAX_BURDEN) {
                shut++;
                if (worst == null) worst = type.getLabel();
            }
        }
        if (shut > 0) {
            out.add(new Flag(Palette.BAD,
                    shut == 1 ? "Nobody can afford " + worst
                              : shut + " courses cost more than anybody can carry",
                    String.format("At %.0f%% of a month's wage nobody enrols at all, and the "
                    + "city's share of tuition is %.0f%%. The buildings can be there and "
                    + "produce nobody.",
                    Education.MAX_BURDEN * 100, schools.getTuitionSubsidy() * 100), PROMISES, "Schools", "Schools"));
        }

        /* ------------------------------- pensions ------------------------------- */
        double coverage = em.getPensionCoverage();
        if (coverage < .5 && em.getPensionsPaid() > 0) {
            out.add(new Flag(Palette.WARN, "The pension is mostly general revenue",
                    String.format("Workers' contributions cover %.0f%% of what seniors are "
                    + "paid. The other %s a month comes out of the same pot as everything "
                    + "else.", coverage * 100, money(em.getPensionShortfall())), PROMISES, "Pensions", "Pensions"));
        }

        /* ------------------------------ subsidies ------------------------------ */
        int protectedCount = 0;
        for (Sector sector : ui.game.getSectors().all()) {
            if (ui.game.isAutoSubsidised(sector)) protectedCount++;
        }
        if (protectedCount > 0 && ui.game.getTotalSubsidyPaid() > 0) {
            out.add(new Flag(Palette.WARN,
                    protectedCount + " sector" + (protectedCount == 1 ? " is" : "s are")
                            + " being kept alive",
                    money(ui.game.getTotalSubsidyPaid()) + " last month. A protected sector "
                    + "never sells its capacity, which is the point, and it never has to "
                    + "fix itself either.", PROMISES, "Subsidies", "Subsidies"));
        }

        /* --------------------------- the price of money --------------------------- */
        if (px.hasRate()) {
            double advised = market.advisedPolicyRate(px.ruleInflation());
            double rule = market.ruleRate(px.ruleInflation());
            // ...with the player's hand on the dial: the rule's own walks there in steps (ASH2), and is no disagreement.
            if (!market.isAutopilot() && Math.abs(advised - market.getPolicyRate()) >= .01) {
                // The rule's own figure, and the dial's stop when that is
                // what bounds it - see DebtManager.ruleRate() (2026-09-21).
                out.add(new Flag(Palette.ACCENT, "The rule disagrees with the dial",
                        String.format("The policy rate is %.2f%% and the rule would set it "
                        + "at %.2f%%%s. Core inflation, less food, energy and fees, is running at %+.1f%% against a %s "
                        + "target.", market.getPolicyRate() * 100, rule * 100,
                        Math.abs(rule - advised) > 1e-9
                                ? String.format(" - the dial stops at %.2f%%", advised * 100) : "",
                        px.ruleInflation() * 100, DebtManager.targetWords(market.getInflationTarget())),
                        MONEY, "The policy rate", "The policy rate"));
            }
        }

        /* ----------------------- trust in the bank (0.7.45) -----------------------
         * NEEDS YOU's PRICES row, on the same condition: trust fell this month.
         */
        CityNeeds.Need trust = CityNeeds.prices(ui.game);
        if (trust.level() > 0) {
            out.add(new Flag(trust.level() >= 2 ? Palette.BAD : Palette.WARN, "Trust is falling",
                    "People trust the bank " + trust(ui.game.getCredibility()) + ", and less this month: "
                    + trust.reading().replace("trust falling: ", "") + ". What they expect follows prices the less they"
                    + " trust it, and every wage and fee follows what they expect; leaning the rate against the miss"
                    + " stops the fall.", MONEY, "The policy rate", "The policy rate"));
        }

        /* ------------------------- the peg (XR2, the study's alerts) -------------------------
         * A peg whose vault is under THIN_COVER months of imports, and the month
         * a peg broke: the two moments the board's alerts name for the regime.
         * The gold's the same (FB14; GD3's review, 4): the month it gave way,
         * named as the gold's and not a peg's, and a cover under the one the
         * defence starts at (DebtManager.GOLD_DEFENCE_FROM, twice the law's).
         */
        ForeignAccounts fx = ui.game.getForeignAccounts();
        if (fx.brokeThisMonth()) {
            boolean gold = fx.lastBreakWasGold();
            double jump = Math.expm1(fx.getLastBreakJump());
            out.add(new Flag(Palette.BAD, gold ? "The " + sym() + " came off gold" : "The peg broke",
                    (gold ? "The gold gave way, by " : "It broke by ") + fx.getLastBreakCause().words + ": the " + sym()
                    + (gold ? (jump >= 0 ? " fell " : " rose ") : " fell ")
                    + share1(Math.abs(jump)) + " in the month and floats now. The bank is"
                    + " believed less for it.", MONEY, CURRENCY_PAGE, CURRENCY_PAGE));
        } else if (fx.getRegime() == ForeignAccounts.Regime.GOLD && ui.game.getGoldCover() < DebtManager.GOLD_DEFENCE_FROM) {
            double cover = ui.game.getGoldCover();
            out.add(new Flag(cover < ForeignAccounts.COVER_RATIO ? Palette.BAD : Palette.WARN, "The gold's cover is thin",
                    "The gold covers " + share1(cover) + " of M0; the law asks " + pct0(ForeignAccounts.COVER_RATIO)
                    + ", and the first sale that would leave it under that takes the " + sym() + " off gold. At this pace: "
                    + coverPace(ui.game.getMonthsToFloor()) + ".", MONEY, CURRENCY_PAGE, CURRENCY_PAGE));
        } else if (fx.getRegime() == ForeignAccounts.Regime.PEG && fx.monthlyImports() > 0
                && fx.importCover() < ForeignAccounts.THIN_COVER) {
            out.add(new Flag(Palette.WARN, "The peg's vault is thin",
                    String.format("The vault covers %.1f months of imports; the peg breaks under %s. %s", fx.importCover(),
                            plain(ForeignAccounts.VAULT_FLOOR) + (ForeignAccounts.VAULT_FLOOR == 1 ? " month" : " months"),
                            floorWords(ui.game.getMonthsToFloor())) + ".", MONEY, CURRENCY_PAGE, CURRENCY_PAGE));
        }

        /* ---------------------------- the money itself ---------------------------- */
        if (ui.game.canReformCurrency()) {
            out.add(new Flag(Palette.ACCENT, "The money could be reformed",
                    String.format("Prices are %.1f times what they were at founding. A "
                    + "reform restates every number in the city at once and changes "
                    + "nothing else.", ui.game.getPriceIndex().getIndex()), MONEY, "Currency reform", "Currency reform"));
        }

        /* ------------------------------ at the stops ------------------------------
         * Each income tax at its own stop since 0.7.4, named: one, two, or
         * all three together.
         */
        List<String> atStop = new ArrayList<>();
        if (policy.getProfitTaxRate() >= TaxPolicy.MAX_INCOME_TAX - 1e-9) atStop.add("profit");
        if (policy.getSalesTaxRate()  >= TaxPolicy.MAX_INCOME_TAX - 1e-9) atStop.add("sales");
        if (policy.getWageTaxRate()   >= TaxPolicy.MAX_INCOME_TAX - 1e-9) atStop.add("wage");
        if (!atStop.isEmpty()) {
            String which = atStop.size() == 3 ? "Every income tax is"
                    : atStop.size() == 2 ? capitalised(atStop.get(0)) + " and " + atStop.get(1) + " tax are"
                    : capitalised(atStop.get(0)) + " tax is";
            out.add(new Flag(Palette.WARN,
                    which + " at " + (atStop.size() == 1 ? "its" : "their") + " legal maximum",
                    String.format("%.0f%%. There is no more revenue to be had from %s, whatever "
                    + "the budget says.", TaxPolicy.MAX_INCOME_TAX * 100,
                    atStop.size() == 1 ? "this lever" : "these levers"),
                    TAXES, atStop.size() == 1 ? capitalised(atStop.get(0)) : POLICY_HOME,
                    atStop.size() == 1 ? capitalised(atStop.get(0)) + " tax" : "Taxes"));
        }

        /* ------------------------------- zoning (FW8) -------------------------------
         * A zone short of what it wants: the zones want more than the free ground,
         * so each holds the same share of its want and nothing is free for anyone
         * else - ZoningView.shortfall(), its words with it. The door opens the
         * zone's page, or the ground's when more than one is short.
         */
        ZoningView.Shortfall shortZones = ZoningView.shortfall(ui.game);
        if (shortZones != null) {
            String alone = shortZones.rows().size() == 1 ? shortZones.rows().get(0).sector() : null;
            out.add(new Flag(Palette.WARN, shortZones.heading(), shortZones.body(), ZONING,
                    alone != null ? ZoningScreen.zonePage(alone) : ZoningScreen.THE_GROUND,
                    alone != null ? ZoningScreen.possessive(zoning.nameOf(alone)) + " zone" : ZoningScreen.THE_GROUND));
        }

        return out;
    }

    /** "sales" to "Sales", for a flag that opens with a tax's name. */
    static String capitalised(String word) {
        return word.isEmpty() ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }

    /* =====================================================================
       TAXES (0.7.36; THE FOUR TAXES until then)

       The area used to be split by where a modifier LIVED - "the two rates",
       "by wage band", "by sector" - and that is a fact about the code rather
       than about the money. It is split by which tax it is: Everything, and
       the four. And each of the four has its own rate (0.7.4): profit, sales
       and wage all moved off ONE city rate until Jerus asked "what about just
       increasing sale tax for all at the same time? ... i want to be able to
       do that for every type of tax, even wage tax"; his old city rate is the
       Everything page's "Every tax at once".

       Everything answers where the tax comes from and what the staged rates
       would raise: THE TAX TAKE as one bar of the four (and a second, at the
       staged rates, with what moved as a ghost), a card a tax with its ten
       years, and the dial that sets the three income taxes together. Each
       tax's page answers who pays it, at what rate, and what a move would do
       to each payer and to the take: its base on a dial card, the payers
       ranked by what they paid - a row opens into its own move - and the old
       table behind "details".
       ===================================================================== */

    /** What every preview on the tab owes the player, in one sentence (P21, the one every preview ended with until 0.7.36): behind each card's (i), once. */
    static final String CAVEAT = "Nothing here knows that the new rate changes what anybody does next month - a "
            + "business taxed harder earns less, and that arrives in its own books rather than in this preview.";

    /** The caveat's line on a card. */
    static final String CAVEAT_LINE = "Estimate · Unchanged activity";

    /** The policy an individual dial previews at its thumb's value. The common rate has a separate resting state. */
    TaxPolicy previewFor(String key, double v, double current, double step) {
        // An income tax's own rate under the together key is staged in all but name: brought back to the city's rate it parts the together key (unstage).
        if (!baseStaged(key) && !moved(v, current, step)) return stagedPolicy();
        return stagedPolicyWith(key, v);
    }

    /* ------------------------------ THE PAGE: Policy › Taxes (UX23) ------------------------------ */

    /** The Taxes area's sub-pages, each a door from the page: who pays, the fuel duty and the capital gains (the port dues' is PORT_DUES_PAGE). */
    static final String WHO_PAYS_PAGE = "Who pays", FUEL_PAGE = "Fuel duty", GAINS_PAGE = "Capital gains";

    /** What is kept open on Taxes while the game runs (openLines): the optional single-rate control under All three. */
    static final String TOGETHER = "taxes:together";

    /** The bench reads the tax, open mark, words, reading and door to Who pays. */
    static final String TAX_ROW_OF = "policy.tax.row", TAX_ROW_OPEN = "policy.tax.row.open", TAX_ROW_WORDS = "policy.tax.words",
            TAX_ROW_READING = "policy.tax.reading", TAX_ROW_BY = "policy.tax.by";

    /** The together row's name in those properties and in the bench. */
    static final String TOGETHER_ROW = "together";

    /** The smallest share of its scale a bar is drawn at: a part under it would be a stub the eye takes for a fault, so it is not drawn and its figure says what it is. */
    static final double MIN_BAR_SHARE = .02;

    /** How wide a dial is drawn in the panel, its effects stacked under it (the panel is Frame.PANEL_WIDTH wide, less the frame's room and a card's). */
    static final double PANEL_DIAL = 400;

    /** A dial card laid for the room the page has: in the panel the effects stack under the dial, in the wide sheet they stand beside it. */
    VBox dialIn(DialCard card) { return ui.narrowNow() ? dialCard(card, docking ? DOCK_DIAL : PANEL_DIAL, true) : dialCard(card, 520, false); }

    /** The width a promise page's dial is laid for: the panel's, or the dock's while a docked card is drawn (slice 18). */
    double dialPx(double panel) { return docking ? DOCK_DIAL : panel; }

    /** Words that are a door: the accent colour, never cut, the hand under the pointer. */
    static Label link(String words, Runnable go) {
        Label l = Kept.label(words);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.ACCENT));
        l.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(l.cursorProperty(), javafx.scene.Cursor.HAND);
        Kept.give(l.onMouseClickedProperty(), e -> go.run());
        return l;
    }

    /** One of a row of figures: its caption in capitals, its figure big, a line of words under it. */
    static VBox stat(String caption, String figure, String tone, String line) {
        Label c = Kept.label(caption);
        c.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        VBox cell = Kept.column(2, c, figure(figure, Palette.SIZE_LEAD, tone), words(line, Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        cell.setMinWidth(0);
        cell.setPrefWidth(10);
        HBox.setHgrow(cell, Priority.ALWAYS);
        cell.setStyle("-fx-padding: 8 10 8 10;");
        return cell;
    }

    /** A row of stats on a card's ground. */
    static HBox statRow(VBox... cells) {
        HBox row = Kept.row(0, cells);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return row;
    }

    /** TXS2. The four rates and their amounts stay together. The other taxes share one fold. */
    void taxesPage(VBox page) {
        TaxPolicy live = policy();
        page.getChildren().add(Kept.scope("head", () -> takeHead(live)));
        VBox rows = Kept.column(0);
        rows.getChildren().add(Kept.scope("together", () -> togetherRow(live)));
        if (openLines.contains(TOGETHER)) rows.getChildren().add(Kept.scope(EVERY_TAX, () -> togetherCard(live)));
        double[] booked = taxesBooked(), shares = CityNeeds.taxShares(ui.game);
        for (int i = 0; i < TAX_NAMES.length; i++) {
            String tax = TAX_NAMES[i];
            String amount = takeWords(i, booked, shares);
            Kept.scope("row:" + tax, () -> addCityRate(rows, tax, live, amount, false));
        }
        page.getChildren().add(rows);
        if (ui.game.getSectors().byKey(Sectors.AGRICULTURE) != null) {
            Lever farm = farmlandLever(live);
            policyLevers.put(farm.key(), farm);
        }
        rows.getChildren().add(Kept.scope("other", () -> taxFold(OTHER_TAXES, OTHER_LABEL, null)));
        if (openLines.contains(OTHER_TAXES)) {
            rows.getChildren().add(Kept.scope("duties", () -> dutiesSection(live)));
            VBox farm = Kept.scope("farmland", () -> farmlandRow(live));
            if (farm != null) rows.getChildren().add(farm);
        }

    }

    /** THE TAKE (what the taxes took last month, and its share of a year's output), THE BUDGET (after every promise, PolicyPreview's) and OFF A PAYSLIP (what a wage loses to the wage tax and the premiums). */
    HBox takeHead(TaxPolicy live) {
        NationalAccounts na = ui.game.getEconomyManager().getNationalAccounts();
        double all = taxRaised();
        double annual = annualGdp(na);
        String share = annual > 0 ? String.format("%.1f%% %s", all * 12 / annual * 100, ofAnnualGdp(na)) : "no output to compare";
        PolicyPreview.Budget budget = stagedBudget();
        List<String> premiums = new ArrayList<>();
        if (live.getContributionRate() > 0) premiums.add("pension " + pct2(live.getContributionRate()));
        if (live.getEiPremiumRate() > 0) premiums.add("EI " + pct2(live.getEiPremiumRate()));
        if (live.getHealthPremiumRate() > 0) premiums.add("health " + pct2(live.getHealthPremiumRate()));
        String slip = premiums.isEmpty() ? "Wage tax only. No premiums." : "Wage tax and " + String.join(", ", premiums);
        return Kept.row(0,
                Kept.scope("take", () -> stat("Four taxes last month", money(all), Palette.TEXT_HEAD, share)),
                Kept.scope("budget", () -> stat("Monthly budget balance", signedTight(budget.before(), false), budget.before() < 0 ? Palette.BAD : Palette.GOOD, "After spending")),
                Kept.scope("payslip", () -> stat("Payroll deductions", pct2(live.payslipShare(null)), Palette.TEXT_HEAD, slip)));
    }

    /** The sectors in refund on the sales tax, the deepest first. */
    List<Sector> inRefund() {
        SalesTaxLedger vat = ui.game.getEconomyManager().getSalesTaxLedger();
        List<Sector> out = new ArrayList<>();
        for (Sector s : ui.game.getSectors().all()) if (vat.isInRefund(s.key())) out.add(s);
        out.sort((a, b) -> Double.compare(vat.getNet(a.key()), vat.getNet(b.key())));
        return out;
    }

    /** Refunds stay visible on Sales. Its details name the largest credits first. */
    String refundNames() {
        SalesTaxLedger vat = ui.game.getEconomyManager().getSalesTaxLedger();
        List<Sector> owed = inRefund();
        List<String> names = new ArrayList<>();
        for (Sector s : owed.subList(0, Math.min(2, owed.size()))) names.add(s.label() + " " + money(vat.getNet(s.key())));
        if (owed.size() > 2) names.add((owed.size() - 2) + " more");
        return String.join(", ", names);
    }

    /** Count from the closed books, including a sector with profit and a zero rate. */
    String nothingToTax() {
        int n = 0;
        boolean noIncome = true;
        for (Sector s : ui.game.getSectors().all()) {
            SectorBooks.SectorMonth m = ui.game.getSectorBooks().get(s);
            if (m.tax() != 0) continue;
            n++;
            noIncome &= m.preTaxIncome() <= 0;
        }
        return n == 0 ? null : n + (n == 1 ? " sector paid" : " sectors paid") + " no profit tax."
                + (noIncome ? " None reported a profit." : "");
    }

    /** The revenue summary's note. */
    String takeInfo() {
        double four = taxRaised(), total = BudgetLines.taxes(ui.game.getEconomyManager().getNationalAccounts());
        return "Profit, sales, wage and property tax raised " + money(four) + " last month. "
                + "Revenue includes another " + money(total - four) + " in pension contributions, EI and health premiums, "
                + "fuel duty, port dues, capital gains tax and dividend tax. Total taxes on Revenue were " + money(total) + ". "
                + "Sales tax is net of refunds. Each percentage beside a payment is its share of the four taxes. "
                + "Property tax is an annual rate on assessed value. Select By sector or By pay band to set individual rates.";
    }

    /** Which other taxes and which rate estimates the player left open. */
    static final String OTHER_TAXES = "taxes:other", OTHER_LABEL = "Fuel duty, port dues, capital gains and farmland";

    /** Width of the rate control and of its link, so all four tracks line up. */
    static final double TAX_DIAL = 252, TAX_DOOR = 90;

    /** One row in the narrower dock. The name and amount stand above the dial. */
    static final double PAYER_DIAL = 282;

    void toggleTax(String key) {
        if (!openLines.remove(key)) openLines.add(key);
        showPolicyMenu();
    }

    /** A flat row, with the current tax highlighted when its list is beside it. Buttons and dials
     * keep their own clicks. A press on the name or figure opens the supporting figures. */
    static HBox taxLine(boolean selected, Runnable go, Node... cells) {
        HBox row = Kept.row(8, cells);
        row.setAlignment(Pos.CENTER_LEFT);
        String rest = "-fx-padding: 9 6; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0; -fx-cursor: hand;"
                + (selected ? " -fx-background-color: " + Palette.PINNED + ";" : "");
        String over = selected ? rest : rest + " -fx-background-color: " + Palette.CONTROL + ";";
        row.setStyle(row.isHover() ? over : rest);
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(over));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest));
        Kept.give(row.onMouseClickedProperty(), e -> {
            for (Node n = e.getTarget() instanceof Node target ? target : null; n != null && n != row; n = n.getParent()) {
                if (n instanceof Button || n instanceof javafx.scene.control.Slider) return;
            }
            go.run();
        });
        return row;
    }

    static <T extends Region> T taxName(T node) {
        node.setMinWidth(0);
        node.setPrefWidth(10);
        node.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(node, Priority.ALWAYS);
        return node;
    }

    HBox taxFold(String key, String text, String amount) {
        return taxFold(key, words(text, Palette.SIZE_BODY + 1, Palette.TEXT_HEAD), amount);
    }

    HBox taxFold(String key, Label label, String amount) {
        Label name = taxName(label);
        Label arrow = figure(openLines.contains(key) ? "⌄" : "›", Palette.SIZE_SECTION, Palette.ACCENT);
        HBox line = taxLine(false, () -> toggleTax(key), name, arrow);
        if (amount != null) line.getChildren().add(1, figure(amount, Palette.SIZE_BODY, Palette.WARN));
        return line;
    }

    /** Four plain text tabs here and five on the main page. No second copy of the breadcrumb. */
    static HBox taxTabs(String[] names, String active, java.util.function.Consumer<String> pick) {
        HBox strip = Kept.row(4);
        strip.getProperties().put("policy.tax.tabs", true);
        strip.setAlignment(Pos.CENTER_LEFT);
        for (String name : names) {
            boolean on = name.equals(active);
            Button tab = taxName(Kept.of(Button.class, Button::new));
            tab.setText(name);
            tab.setStyle(Palette.strong(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL)
                    + " -fx-padding: 8 0; -fx-background-radius: 5; -fx-cursor: hand; -fx-background-color: "
                    + (on ? Palette.CONTROL : "transparent") + "; -fx-border-width: 0 0 2 0; -fx-border-color: "
                    + (on ? Palette.ACCENT : "transparent") + ";");
            Kept.give(tab.onActionProperty(), e -> pick.accept(name));
            strip.getChildren().add(tab);
        }
        return strip;
    }

    /** What a tax took last month and its share of the four taxes. Sales is net. */
    String takeWords(int i, double[] booked, double[] shares) {
        if (booked[i] == 0) return "nothing last month";
        return money(booked[i]) + " last month" + ("Sales".equals(TAX_NAMES[i]) ? ", net" : "")
                + (Double.isNaN(shares[i]) ? "" : " · " + pct0(shares[i]));
    }

    /** The city's lever appears both here and on Everyone. Both stage the same key, including
     * when a prior change to all three sets the value under the thumb. */
    void addCityRate(VBox list, String tax, TaxPolicy live, String amount, boolean inside) {
        Lever lever = baseLever(tax, live);
        String key = (inside ? "everyone:" : "estimate:") + tax;
        boolean open = openLines.contains(key);
        boolean selected = !inside && WHO_PAYS_PAGE.equals(dockedPage()) && tax.equals(whoTax);
        String label = inside ? "Everyone" : tax + ("Property".equals(tax) ? " tax (annual)" : " tax");
        Label name = words(label, Palette.SIZE_SECTION, Palette.TEXT_HEAD);
        Label paid = words(amount, Palette.SIZE_LABEL, Palette.TEXT_LABEL);
        paid.getProperties().put(TAX_ROW_WORDS, true);
        VBox title = taxName(Kept.column(2, name, paid));
        if ("Sales".equals(tax)) {
            SalesTaxLedger vat = ui.game.getEconomyManager().getSalesTaxLedger();
            int n = inRefund().size();
            if (n > 0) title.getChildren().add(Kept.scope("refund", () -> words(
                    money(vat.totalRefunded()) + " refunded to " + n + (n == 1 ? " sector" : " sectors"),
                    Palette.SIZE_LABEL, Palette.WARN)));
        }
        String old = moved(baseAt(lever), lever.current(), lever.step()) ? nowReads(lever) : null;
        VBox notes = open ? Kept.scope("notes", () -> cityNotes(tax, live)) : null;
        VBox dial = Kept.scope("dial", () -> inlineDial(lever, ladderOf(lever), inside ? PAYER_DIAL : TAX_DIAL, old, Double.NaN, notes,
                open ? baseEffects(tax, lever.key(), lever.current(), lever.step(), live) : null, null));
        HBox row;
        if (inside && docking) {
            row = taxLine(false, () -> toggleTax(key), taxName(Kept.column(5, title, dial)));
        } else {
            row = taxLine(selected, () -> toggleTax(key), title, dial);
        }
        if (!inside) {
            Button by = taxLink("Wage".equals(tax) ? "By pay band ›" : "By sector ›", TAX_DOOR, () -> openWhoPays(tax));
            by.getProperties().put(TAX_ROW_BY, true);
            row.getChildren().add(by);
            row.getProperties().put(TAX_ROW_OF, tax);
            row.getProperties().put(TAX_ROW_OPEN, selected);
        }
        list.getChildren().add(row);
        if (notes != null) list.getChildren().add(notes);
    }

    static Button taxLink(String text, double width, Runnable go) {
        Button button = Kept.of(Button.class, Button::new);
        button.setText(text);
        button.setMinWidth(width);
        button.setMaxWidth(width);
        button.setPrefWidth(width);
        button.setAlignment(Pos.CENTER_RIGHT);
        button.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.ACCENT)
            + " -fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 6 0; -fx-cursor: hand;");
        Kept.give(button.onActionProperty(), e -> go.run());
        return button;
    }

    /** Closed rows read the booked amount and staged rate without running every tax preview.
     * When expanded, use the held thumb, even across a month, just like Levers.drawCard. */
    VBox inlineDial(Lever lever, Ladder ladder, double width, String previous, double reference, VBox notes,
                    DoubleFunction<List<Effect>> effectsAt, DoubleFunction<String> standing) {
        ladder.compact().stepReads(PolicyScreen::stepWord).wide(width);
        VBox dial;
        if (notes == null) {
            dial = ladder.inline(previous, reference, null);
        } else {
            Label points = standing == null ? null : Kept.scope("points", () -> muted(standing.apply(baseAt(lever))));
            if (points != null) notes.getChildren().add(points);
            VBox effects = Kept.column(8);
            java.util.function.DoubleConsumer fill = v -> {
                if (points != null) points.setText(standing.apply(v));
                effects.getChildren().clear();
                Kept.scope("effects", () -> {
                    for (Effect e : effectsAt.apply(v)) effects.getChildren().add(beforeAfter(e, 0));
                });
            };
            dial = ladder.onTrack(fill).inline(previous, reference, notes);
            fill.accept(ladder.shown());
            notes.getChildren().add(effects);
        }
        dial.setMinWidth(width);
        dial.setPrefWidth(width);
        dial.setMaxWidth(width);
        return dial;
    }

    /** Range, notes and the live changes are one press from the tax or payer name. */
    VBox taxNotes(String title, String info, String status, boolean sales) {
        HBox head = Kept.row(6, words(title, Palette.SIZE_BODY, Palette.TEXT_LABEL),
                infoButton(info + " Estimates hold activity constant.", true));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox notes = Kept.column(5, head);
        notes.setStyle("-fx-padding: 6 8 12 8;");
        if (status != null) notes.getChildren().add(Kept.scope("status", () -> muted(status)));
        if (sales) notes.getChildren().add(Kept.scope("credits", () -> words(
                "At 0%, estimates exclude supplier credits.", Palette.SIZE_LABEL, Palette.WARN)));
        return notes;
    }

    /**
     * Where a tax's own rate stands staged: its own key, or the together key while that stands for it (Property is never on it) - the row and
     * Who pays' card read the one number. The three together read the staged policy's income rate (TaxPolicy.getIncomeTaxRate: their one
     * rate, the staged Profit once they part), so their + steps from what is staged (REV-TXS1-B: from the live rate it cut three staged
     * 15.50%s to 15.25%; delta 2: once Sales had parted, from the live Profit).
     */
    double baseAt(Lever lever) {
        if (EVERY_TAX.equals(lever.key())) return stagedPolicy().getIncomeTaxRate();
        boolean viaTogether = isIncomeBase(lever.key()) && !isStaged(lever.key()) && isStaged(EVERY_TAX);
        return viaTogether ? staged(EVERY_TAX, lever.current()) : staged(lever.key(), lever.current());
    }

    /** ...and whether it is staged at all, by its own key or the together one. */
    boolean baseStaged(String key) { return isStaged(key) || isIncomeBase(key) && isStaged(EVERY_TAX); }

    /** Whether anything of the three income taxes is staged, together or one by one. */
    boolean togetherStaged() {
        if (isStaged(EVERY_TAX)) return true;
        for (String t : INCOME_TAXES) if (isStaged(baseKey(t))) return true;
        return false;
    }

    /*
     * ----- THE TOGETHER ROW'S STEP ONCE THE THREE HAVE PARTED (WGB1, section 4) -----
     *
     * Jerus, 2026-12-14 (desk chat, three pictures): "see the bug where if you modify one then move all three?" All three at 15.00%, Sales
     * raised to 15.75%, then + on "Profit, sales and wage together": all three went to 15.25%, Sales cut by the +, and the tray named one
     * line, "Income taxes, together". The row stepped the together key from the staged Profit (TaxPolicy.getIncomeTaxRate()) and stage()
     * dropped the three own keys. Once they have parted, applied or staged, its - and + move each of the three by one step on its own key,
     * the gaps kept (15.25 / 16.00 / 15.25), and the tray names each; it is held when any of them is at the end it steps toward, so no gap is
     * lost. One rate for all three stays the opened card's dial, its own choice.
     */

    /** The three rates as they stand staged, profit · sales · wage, when they have parted, applied or staged; null while they are one rate. */
    double[] partedRates() {
        TaxPolicy after = stagedPolicy();
        return after.incomeRatesSplit() ? new double[] {after.getProfitTaxRate(), after.getSalesTaxRate(), after.getWageTaxRate()} : null;
    }

    /** Whether each of the parted three can take a step of `sign` and stay inside its ends: one at the end it steps toward holds them all. */
    static boolean eachSteps(double[] rates, int sign) {
        for (double r : rates) {
            double to = r + sign * STEP_INCOME;
            if (to < -1e-9 || to > TaxPolicy.MAX_INCOME_TAX + 1e-9) return false;
        }
        return true;
    }

    /** The parted three a step each from where they stand staged, each on its own key; one back at what the city charges is unstaged, as its own row's step would be. */
    void stepEach(double[] rates, int sign) {
        if (!eachSteps(rates, sign)) return;
        TaxPolicy live = policy();
        double[] now = {live.getProfitTaxRate(), live.getSalesTaxRate(), live.getWageTaxRate()};
        for (int i = 0; i < INCOME_TAXES.length; i++) {
            double to = rates[i] + sign * STEP_INCOME;
            String key = baseKey(INCOME_TAXES[i]);
            if (moved(to, now[i], STEP_INCOME)) stage(key, to);
            else unstage(key);
        }
        showPolicyMenu();
    }

    /** All three only steps. The optional single-rate dial is a separate, explicit choice. */
    HBox togetherRow(TaxPolicy live) {
        Lever lever = togetherLever(live);
        policyLevers.put(lever.key(), lever);
        TaxPolicy after = stagedPolicy();
        double at = after.getIncomeTaxRate();
        Label title = taxName(words("All three", Palette.SIZE_SECTION, Palette.TEXT_HEAD));
        Label reading = figure(after.incomeRatesSplit() ? "three rates" : pct2(at), Palette.SIZE_BODY,
                togetherStaged() ? Palette.ACCENT : Palette.TEXT_MUTED);
        reading.getProperties().put(TAX_ROW_READING, true);
        reading.setAlignment(Pos.CENTER_RIGHT);
        reading.setMinWidth(TAX_DOOR);
        Label which = taxName(words(after.incomeRatesSplit() ? "Each rate moves one step" : "Profit, sales and wage",
                Palette.SIZE_BODY, Palette.TEXT_LABEL));
        which.getProperties().put(TAX_ROW_WORDS, true);
        which.setAlignment(Pos.CENTER);
        HBox steps = Kept.row(8, Kept.scope("down", () -> taxStep("−", -1, lever, at)),
                which, Kept.scope("up", () -> taxStep("+", 1, lever, at)));
        steps.setAlignment(Pos.CENTER_LEFT);
        steps.setMinWidth(TAX_DIAL);
        steps.setPrefWidth(TAX_DIAL);
        HBox row = taxLine(false, () -> toggleTax(TOGETHER), title, steps, reading);
        row.getProperties().put(TAX_ROW_OF, TOGETHER_ROW);
        row.getProperties().put(TAX_ROW_OPEN, openLines.contains(TOGETHER));
        return row;
    }

    /**
     * One of a row's two buttons: a step of the lever's from where the row reads, held inside its ends, the button off at the end it steps
     * toward; the click stays its own, not the row's. The together row's, once the three have parted, steps each of them (stepEach()).
     */
    private Button taxStep(String glyph, int sign, Lever lever, double from) {
        double[] parted = EVERY_TAX.equals(lever.key()) ? partedRates() : null;
        boolean enabled = parted != null ? eachSteps(parted, sign)
                : sign < 0 ? from > lever.min() + 1e-9 : from < lever.max() - 1e-9;
        Button b = Ladder.stepButton(glyph, enabled, () -> {
            double[] now = EVERY_TAX.equals(lever.key()) ? partedRates() : null;
            if (now != null) stepEach(now, sign);
            else propose(lever, from + sign * lever.step());
        });
        Kept.give(b.onMouseClickedProperty(), e -> e.consume());
        return b;
    }

    /** Setting one rate deliberately replaces any differences. */
    VBox togetherCard(TaxPolicy live) {
        TaxPolicy after = stagedPolicy();
        Lever lever = togetherLever(live);
        Ladder ladder = ladderOf(lever).compact().stepReads(PolicyScreen::stepWord);
        if (after.incomeRatesSplit()) ladder.resting("three rates");
        VBox notes = taxNotes("One rate for all three", EVERY_TAX_INFO,
                null, false);
        Label profit = chip("Profit " + pct2(after.getProfitTaxRate()), Palette.TEXT_LABEL);
        Label sales = chip("Sales " + pct2(after.getSalesTaxRate()), Palette.TEXT_LABEL);
        Label wage = chip("Wage " + pct2(after.getWageTaxRate()), Palette.TEXT_LABEL);
        notes.getChildren().add(chips(profit, sales, wage));
        VBox effects = Kept.column(6);
        PolicyPreview.TaxTake now = PolicyPreview.taxTake(ui.game, live);
        java.util.function.Consumer<TaxPolicy> fill = rates -> {
            profit.setText("Profit " + pct2(rates.getProfitTaxRate()));
            sales.setText("Sales " + pct2(rates.getSalesTaxRate()));
            wage.setText("Wage " + pct2(rates.getWageTaxRate()));
            effects.getChildren().clear();
            Kept.scope("effects", () -> {
                for (Effect e : everyTaxEffects(now, rates)) effects.getChildren().add(beforeAfter(e, 0));
            });
        };
        // When rates differ the resting thumb is at Profit. Only a hand on this slider
        // proposes a common rate, even if it passes back through the live Profit rate.
        java.util.function.DoubleConsumer drag = v -> fill.accept(stagedPolicyWith(EVERY_TAX, v));
        notes.getChildren().add(ladder.wide(PANEL_DIAL).onTrack(drag).build());
        if (Kept.held(ladder.control())) drag.accept(ladder.shown());
        else fill.accept(after);
        notes.getChildren().add(effects);
        return notes;
    }

    /** The together dial's lever: the income rate, the three's one number. */
    Lever togetherLever(TaxPolicy live) {
        return new Lever(EVERY_TAX, "All three", live.getIncomeTaxRate(),
                Ladder.dimensionless(0, TaxPolicy.MAX_INCOME_TAX, STEP_INCOME), Money::pct2, live::setIncomeTaxRate);
    }

    /** OTHER DUTIES: the fuel duty, the port dues and the capital gains, each a row with its figure that opens its own page. */
    VBox dutiesSection(TaxPolicy live) {
        VBox box = Kept.column(6);
        double litres = PolicyPreview.fuelLitres(ui.game), fuelTook = ui.game.getEconomyManager().getFuelDuty();
        double duty = live.getFuelDuty(), level = live.getExpectedLevel();
        box.getChildren().add(Kept.scope("fuel", () -> dutyRow("Fuel duty", FUEL_PAGE,
                duty <= 0 ? "none" : unitPrice(duty * level) + " a litre",
                money(fuelTook) + " last month on " + shortNumber(litres) + " L petrol")));
        double tonnes = PolicyPreview.portTonnes(ui.game), portTook = ui.game.getEconomyManager().getPortDues();
        double dues = live.getPortDues();
        box.getChildren().add(Kept.scope("port", () -> dutyRow("Port dues", PORT_DUES_PAGE,
                dues <= 0 ? "none" : times(dues),
                tonnes > 0 ? money(portTook) + " last month on " + shortNumber(tonnes) + " t cargo" : "No cargo last month")));
        double gains = live.getCapitalGainsInclusion();
        box.getChildren().add(Kept.scope("gains", () -> dutyRow("Capital gains", GAINS_PAGE, pct0(gains),
                "Taxable share of realised gains" + (Math.abs(gains - TaxPolicy.DEFAULT_CAPITAL_GAINS_INCLUSION) < 1e-9 ? " · the default" : ""))));
        return box;
    }

    /** Other tax details have their own pages. */
    HBox dutyRow(String name, String page, String value, String line) {
        VBox title = taxName(Kept.column(2, words(name, Palette.SIZE_BODY + 1, Palette.TEXT_HEAD), muted(line)));
        return taxLine(false, () -> open(TAXES, page), title, figure(value, Palette.SIZE_BODY + 2, Palette.TEXT_HEAD),
                figure("›", Palette.SIZE_SECTION, Palette.ACCENT));
    }

    /** The capital gains page: the inclusion dial, lifted out of the old Wage page, alone. */
    void gainsPage(VBox page) {
        TaxPolicy live = policy();
        page.getChildren().add(sectionHead("CAPITAL GAINS", null, quiet("Taxable share · Wage tax rate")));
        page.getChildren().add(Kept.scope("gainsInclusion", () -> gainsInclusionCard(live)));
    }

    /** Opens Who pays on a tax: the door that names the tax. */
    void openWhoPays(String tax) {
        whoTax = tax;
        open(TAXES, WHO_PAYS_PAGE);
    }

    /** P5: every tax at once, its (i). */
    static final String EVERY_TAX_INFO = "The plus and minus buttons on All three change each rate by one step. "
            + "Use this slider to set a single rate instead. When the rates differ, the slider starts at the profit tax rate. "
            + "Sectors and pay bands keep their differences from the city rate. Property tax has its own rate on assessed value.";

    /* ------------------------------ FUEL (0.7.103) ------------------------------ */

    /** The staged key of the fuel duty dial (0.7.103, batch P4; Jerus's A7). */
    static final String FUEL_DUTY = "fuelDuty";

    /** The number of steps across the fuel duty's range. */
    static final int FUEL_DUTY_STEPS = 100;

    /** The fuel duty's (i). */
    static final String FUEL_INFO = "A duty a litre on the petrol the drivers buy at the pump, paid to the treasury as a line"
            + " of the budget of its own. The pump's price rises by exactly the duty; the grocers' sale, their sales tax and"
            + " their margin are what they were. Dearer fuel makes a ride cheaper beside a drive, so some owners take the bus."
            + " The dial is set at founding prices and charged at the price level people expect. Only petrol is sold at the"
            + " pump: the vans and the railway buy their diesel near wholesale and pay none.";

    /** The fuel duty's caveat, whole. */
    static final String FUEL_CAVEAT = "Struck on last month's litres at the pump: the owners who would take the bus at a"
            + " dearer litre do so a month on, and that arrives in the month's own books.";

    /** THE FUEL DUTY (0.7.103): its month, and its dial, staged into the tray with the taxes. */
    void fuelPage(VBox page) {
        TaxPolicy live = policy();
        double litres = PolicyPreview.fuelLitres(ui.game), took = ui.game.getEconomyManager().getFuelDuty();
        page.getChildren().add(sectionHead("THE FUEL DUTY", FUEL_INFO, quiet(money(took) + " last month on "
                + shortNumber(litres) + " L petrol")));
        page.getChildren().add(Kept.scope(FUEL_DUTY, () -> fuelDutyCard(live)));
    }

    /** The fuel duty's dial card: the duty a litre in today's money, what it would raise, the pump's litre and THE BUDGET. */
    VBox fuelDutyCard(TaxPolicy live) {
        double current = live.getFuelDuty(), level = live.getExpectedLevel();
        java.util.function.DoubleFunction<String> reads = v -> v <= 0 ? "none" : unitPrice(v * level) + " a litre";
        Lever lever = new Lever(FUEL_DUTY, "The fuel duty", current, fuelDutyGrid(), reads, live::setFuelDuty);
        Ladder ladder = ladderOf(lever).compact();
        DoubleFunction<List<Effect>> effects = fuelDutyEffects(live);
        String status = current <= 0 ? "No duty"
                : "Founding prices  " + unitPrice(current) + "/L · Expected prices " + Formats.factor(level);
        return dialIn(new DialCard(Icons.ofTax("fuel"), Palette.MONEY, "THE FUEL DUTY", FUEL_INFO, null, status, null, ladder,
                staged(FUEL_DUTY, current), effects, CAVEAT_LINE, FUEL_CAVEAT + " " + CAVEAT, null));
    }

    /** The fuel duty's founding cap divided into the same steps for both the dial and its preview. */
    private Ladder.Grid fuelDutyGrid() {
        return Ladder.money(0, TaxPolicy.MAX_FUEL_DUTY, TaxPolicy.MAX_FUEL_DUTY / FUEL_DUTY_STEPS, ui.game.getDenomination());
    }

    /** The fuel duty's effects at any value of its thumb (pure: the probe reads them): the duty a month, a litre at the pump, THE BUDGET. */
    DoubleFunction<List<Effect>> fuelDutyEffects(TaxPolicy live) {
        double current = live.getFuelDuty(), step = fuelDutyGrid().step();
        return v -> {
            TaxPolicy after = previewFor(FUEL_DUTY, v, current, step);
            return List.of(
                    Effect.of("Fuel duty, a month", PolicyPreview.fuelDutyAt(ui.game, live), PolicyPreview.fuelDutyAt(ui.game, after),
                            PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    Effect.of("A litre at the pump", PolicyPreview.pumpPriceAt(ui.game, live), PolicyPreview.pumpPriceAt(ui.game, after),
                            Money::unitPrice),
                    budgetEffect(after, stagedShare()));
        };
    }

    /* ------------------------------ PORT DUES (FR4) ------------------------------ */

    /** The Taxes area's page of the port dues dial (FR4; the dial and its collection are FR3's, TaxPolicy.getPortDues() and sectors.PortDivision). */
    static final String PORT_DUES_PAGE = "Port dues";

    /** The staged key of the port dues dial (FR4). */
    static final String PORT_DUES = "portDues";

    /** One step of the port dues' ladder: a fortieth of the dial's top, so the default (1) and the top are both on a step. */
    static final double PORT_DUES_STEP = TaxPolicy.MAX_PORT_DUES / 40;

    /** The port dues' (i): what the dues are, who pays and who they pass to, what the default is and what the dial does. */
    static String portDuesInfo() {
        return "A charge per tonne the city levies on the cargo that crosses its berths. Freight, which works them, pays it"
                + " to the treasury as a line of the budget of its own, and passes it on to the businesses that ship, in the"
                + " handling charge they pay a tonne. At the default (x1) a kind's dues recover what its terminals cost over "
                + (int) (ham.citybuildersim.sectors.PortDivision.PORT_LIFE_MONTHS / 12) + " years at the city's borrowing rate,"
                + " reckoned as if its berths handled " + pct0(ham.citybuildersim.sectors.PortDivision.DESIGN_USE)
                + " of what they can in a month. None leaves the berths' cost to the treasury alone; the top asks "
                + times(TaxPolicy.MAX_PORT_DUES) + ". Struck on last month's tonnes, kind by kind: a kind with no berth pays none.";
    }

    /** The port dues' caveat, whole. */
    static final String PORT_DUES_CAVEAT = "Struck on last month's tonnes across the berths. The handling charge carries a dearer due"
            + " to the shippers, and their profit tax falls by their share of it: that arrives in the month's own books rather"
            + " than here.";

    /** THE PORT DUES (FR4): last month's, and the dial, staged into the tray with the taxes. */
    void portDuesPage(VBox page) {
        TaxPolicy live = policy();
        double tonnes = PolicyPreview.portTonnes(ui.game), took = ui.game.getEconomyManager().getPortDues();
        page.getChildren().add(sectionHead("THE PORT DUES", portDuesInfo(), quiet(tonnes > 0
                ? money(took) + " last month on " + shortNumber(tonnes) + " t cargo"
                : "No cargo last month")));
        page.getChildren().add(Kept.scope(PORT_DUES, () -> portDuesCard(live)));
    }

    /** The port dues' dial card: the multiple of the default due, what the month's tonnes would pay, the handling charge a tonne by kind and THE BUDGET. */
    VBox portDuesCard(TaxPolicy live) {
        double current = live.getPortDues();
        java.util.function.DoubleFunction<String> reads = v -> v <= 0 ? "none" : times(v) + " the default due";
        Lever lever = new Lever(PORT_DUES, "The port dues", current,
                Ladder.dimensionless(0, TaxPolicy.MAX_PORT_DUES, PORT_DUES_STEP), reads, live::setPortDues);
        Ladder ladder = ladderOf(lever).compact().marks(new double[] {TaxPolicy.DEFAULT_PORT_DUES}, new String[] {"the default"});
        DoubleFunction<List<Effect>> effects = portDuesEffects(live);
        String status = current <= 0 ? "No dues · Treasury covers costs"
                : Math.abs(current - TaxPolicy.DEFAULT_PORT_DUES) <= 1e-9
                  ? "Default · Full cost recovery"
                  : times(current) + " per tonne · " + (current < TaxPolicy.DEFAULT_PORT_DUES
                        ? "Partial cost recovery" : "Above cost");
        return dialIn(new DialCard(Icons.ofTax("port"), Palette.MONEY, "THE PORT DUES", portDuesInfo(), null, status, null, ladder,
                staged(PORT_DUES, current), effects, CAVEAT_LINE, PORT_DUES_CAVEAT + " " + CAVEAT, null));
    }

    /** The port dues' effects at any value of its thumb (pure: the probe reads them): the dues a month, the handling a tonne of each kind with a berth, THE BUDGET. */
    DoubleFunction<List<Effect>> portDuesEffects(TaxPolicy live) {
        double current = live.getPortDues();
        List<Ports.Cargo> kinds = new ArrayList<>();
        for (Ports.Cargo kind : Ports.Cargo.values()) {
            if (PolicyPreview.hasBerth(ui.game, kind) && PolicyPreview.handlingQuoteAt(ui.game, kind, live) > 0) kinds.add(kind);
        }
        return v -> {
            TaxPolicy after = previewFor(PORT_DUES, v, current, PORT_DUES_STEP);
            List<Effect> rows = new ArrayList<>();
            rows.add(Effect.of("Port dues, a month", PolicyPreview.portDuesAt(ui.game, live), PolicyPreview.portDuesAt(ui.game, after),
                    PolicyScreen::amount).delta(PolicyScreen::moneyMove));
            for (Ports.Cargo kind : kinds) {
                rows.add(Effect.of("Handling a tonne, " + kind.label().toLowerCase(java.util.Locale.ROOT),
                        PolicyPreview.handlingQuoteAt(ui.game, kind, live), PolicyPreview.handlingQuoteAt(ui.game, kind, after),
                        Money::unitPrice));
            }
            rows.add(budgetEffect(after, stagedShare()));
            return rows;
        };
    }

    /** The rates shown above the common slider, including any individual adjustments. */
    List<Effect> everyTaxEffects(PolicyPreview.TaxTake now, TaxPolicy after) {
        PolicyPreview.TaxTake then = PolicyPreview.taxTake(ui.game, after);
        return List.of(
                Effect.of("Profit tax, a month", now.profitTotal(), then.profitTotal(), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                Effect.of("Sales tax, net", now.salesTotal(), then.salesTotal(), PolicyScreen::amount).delta(PolicyScreen::moneyMove)
                        .info(SALES_SCALED),
                Effect.of("Wage tax", now.wageTotal(), then.wageTotal(), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                budgetEffect(after, stagedShare()));
    }

    /* ---------------------------- PROFIT, SALES, WAGE, PROPERTY ---------------------------- */

    static final String PROFIT_INFO = "Sectors pay tax on profits. A sector that makes a loss pays no profit tax, "
            + "so revenue can fall even when the rate stays the same.";

    static final String SALES_INFO = "Sectors charge sales tax on what they sell and deduct the tax they paid on purchases. "
            + "This taxes the value each sector adds, so an assembler gets credit for the tax on parts.";

    static final String WAGE_INFO = "Employers deduct wage tax from pay. Jobs are grouped into pay bands by the education they require.";

    static final String PROPERTY_INFO = "Owners pay annual property tax on the assessed value of land and buildings "
            + "even when they earn no income.";

    static final String PROPERTY_STEP_INFO = "One step is 0.05 percentage points. The other taxes use 0.25 points. "
            + "Raising a rate from 1% to 1.25% would increase the bill by a quarter.";

    static final String REFUND_INFO = "The city refunds the difference when tax credits on purchases exceed tax on sales. "
            + "This can happen when a business builds a plant or adds to its inventory.";

    static final String ROLL_INFO = "City power and water plants are exempt. Higher land prices can raise assessments "
            + "and tax bills even if the rate stays the same.";

    static final String SALES_SCALED = "For a sector with a positive current rate, the estimate scales last month’s "
            + "net payment by the ratio of the proposed rate to the current rate. Suppliers may charge different rates. "
            + "If the current rate is 0%, the estimate uses taxable sales alone. It leaves out supplier credits "
            + "even if the rate stays at 0%. A refund on last month’s books still counts in the amount collected.";

    static final String BASE_INFO = "The city rate is the base rate for this tax. Sectors and pay bands keep "
            + "their individual adjustments, subject to rate limits. Use All three to change profit, sales and wage tax together.";

    /** The accepted inclusion dial: the fraction of a net gain, at the holder's wage-tax rate. */
    VBox gainsInclusionCard(TaxPolicy live) {
        double current = live.getCapitalGainsInclusion();
        Lever lever = new Lever("gainsInclusion", "Capital gains inclusion", current, Ladder.dimensionless(0, 1, .05),
                PolicyScreen::pct0, live::setCapitalGainsInclusion);
        Ladder ladder = ladderOf(lever).compact().marks(new double[] {TaxPolicy.DEFAULT_CAPITAL_GAINS_INCLUSION}, new String[] {"the default"});
        String info = "This share of realised net gains is taxed at the holder's wage-tax rate. Unused losses carry forward. "
                + "Acquisition cost follows the holder when a household changes shape. "
                + "Dividends credit the company's profit tax by integration.";
        return dialIn(new DialCard(Icons.ofTax("gains"), Palette.MONEY, "CAPITAL GAINS", info,
                pct0(current) + " included", "Tax on sale", null, ladder,
                staged("gainsInclusion", current), v -> List.of(), "Future sales only", info, null));
    }

    /** P9, the offsets' note. */
    static final String OFFSET_INFO = "The dial shows the rate paid. The city keeps the difference in percentage points "
            + "when the city rate changes. Reset removes that difference. The limit in either direction is "
            + String.format("%.0f", TaxPolicy.MAX_OFFSET * 100) + " points for wage, profit and sales tax and "
            + String.format("%.0f", TaxPolicy.MAX_PROPERTY_TAX * 100) + " for property tax. The property tax rate cannot exceed "
            + String.format("%.0f", TaxPolicy.MAX_PROPERTY_TAX * 100) + "%. No rate can fall below 0%.";

    /** The lever of a tax's own rate (Profit, Sales, Wage, Property): its key, its ends and its step, and the city's setter - a row's stepper and Who pays' card stage through the same one. */
    Lever baseLever(String which, TaxPolicy live) {
        boolean property = "Property".equals(which);
        String key = property ? "property" : baseKey(which.toLowerCase());
        double current = switch (which) {
            case "Profit" -> live.getProfitTaxRate();
            case "Sales" -> live.getSalesTaxRate();
            case "Wage" -> live.getWageTaxRate();
            default -> live.getPropertyTaxRate();
        };
        java.util.function.DoubleConsumer apply = switch (which) {
            case "Profit" -> live::setProfitTaxRate;
            case "Sales" -> live::setSalesTaxRate;
            case "Wage" -> live::setWageTaxRate;
            default -> live::setPropertyTaxRate;
        };
        return new Lever(key, which + " tax", current,
                Ladder.dimensionless(0, property ? TaxPolicy.MAX_PROPERTY_TAX : TaxPolicy.MAX_INCOME_TAX,
                        property ? STEP_PROPERTY : STEP_INCOME), Money::pct2, apply);
    }

    /** How the tax applies, beside its estimate. */
    VBox cityNotes(String which, TaxPolicy live) {
        String status = "Property".equals(which)
                ? "Monthly base rate  " + String.format("%.4f%%", live.getMonthlyPropertyTaxRate() * 100) : null;
        String info = switch (which) {
            case "Profit" -> PROFIT_INFO + " " + BASE_INFO;
            case "Sales" -> SALES_INFO + " " + BASE_INFO;
            case "Wage" -> WAGE_INFO + " " + BASE_INFO;
            default -> PROPERTY_INFO + " " + PROPERTY_STEP_INFO + " " + ROLL_INFO;
        };
        boolean sales = "Sales".equals(which);
        VBox notes = taxNotes(which + " tax estimate", info, status, sales);
        if (sales && !inRefund().isEmpty()) notes.getChildren().add(Kept.scope("names", () -> muted("Refunds · " + refundNames())));
        return notes;
    }

    /** A tax's base's effects at any value of its thumb (pure: the probe reads them): the tax a month, the bank on Profit, THE BUDGET. */
    DoubleFunction<List<Effect>> baseEffects(String which, String key, double current, double step, TaxPolicy live) {
        PolicyPreview.TaxTake now = PolicyPreview.taxTake(ui.game, live);
        return v -> {
            TaxPolicy after = previewFor(key, v, current, step);
            PolicyPreview.TaxTake then = PolicyPreview.taxTake(ui.game, after);
            List<Effect> out = new ArrayList<>();
            out.add(switch (which) {
                case "Profit" -> Effect.of("Profit tax, a month", now.profitTotal(), then.profitTotal(), PolicyScreen::amount);
                case "Sales" -> Effect.of("Sales tax, a month", now.salesTotal(), then.salesTotal(), PolicyScreen::amount).info(SALES_SCALED);
                case "Wage" -> Effect.of("Wage tax, a month", now.wageTotal(), then.wageTotal(), PolicyScreen::amount);
                default -> Effect.of("Property tax, a month", now.propertyTotal(), then.propertyTotal(), PolicyScreen::amount);
            });
            out.set(0, out.get(0).delta(PolicyScreen::moneyMove));
            if ("Profit".equals(which)) {
                out.add(Effect.of("The bank, at Retail's rate, next month", now.bank(), then.bank(), PolicyScreen::amount)
                        .delta(PolicyScreen::moneyMove).info(BANK_INFO));
            }
            out.add(budgetEffect(after, stagedShare()));
            return out;
        };
    }

    /** The bank's line (B5, D12). */
    static final String BANK_INFO = "The commercial bank pays profit tax at Retail’s rate. Set it under Retail. "
            + "The bank pays a month in arrears. This estimate shows next month’s bill on the profit just reported.";

    /** A sector's booked payment or a band's estimate at the rates shown. Only total wage tax is booked here.
     * The bank follows Retail. Its booked payment and the two estimates cover different months. */
    record Payer(String key, Lever lever, String name, double paid, String base,
                 double rateNow, double rateThen, double offset, String chip, double before, double after,
                 DoubleFunction<String> rate, DoubleFunction<String> offsetWords) { }

    /**
     * A sector's (a band's) own dial: its move off the city's rate, its ends that move's limits narrowed to where the rate it gives
     * reaches 0% and the tax's cap at the city's rate staged, on the limits' own grid (REV-TXS1-B: a press past 0.00% read
     * "0.00% → 0.00%" and kept a move that changed future bills) - but never inside a move already kept, nor the move staged, each of
     * which stays as it is: the thumb, its points line, the tray's chip and Apply read the one staged move (REV-TXS1-B delta 2: a lower
     * city rate staged after it clamped the thumb and its line to 14.50 points under while the chip and Apply kept 15.00).
     */
    Lever ownLever(String key, String name, double current, double limit, double cap, double step, double city,
                   java.util.function.DoubleConsumer apply) {
        double[] ends = ownEnds(current, staged(key, current), limit, cap, step, city);
        return new Lever(key, name, current, Ladder.dimensionless(ends[0], ends[1], step), o -> offsetReads(key, o), apply);
    }

    /** ...its two ends (pure): the lowest and highest moves, a step apart from -limit, whose rate stays within 0 and the cap, widened to the move kept and the one staged. */
    static double[] ownEnds(double current, double staged, double limit, double cap, double step, double city) {
        double low = Math.max(-limit, -limit + Math.ceil((limit - city) / step - 1e-9) * step);
        double high = Math.min(limit, -limit + Math.floor((cap - city + limit) / step + 1e-9) * step);
        return new double[] {Math.min(Math.min(current, staged), low), Math.max(Math.max(current, staged), high)};
    }

    /** The payers of a tax (pure: the probe reads them): every sector, or every band, with what the take strikes for each at the city's dials and the staged ones; the bank last on Profit. */
    List<Payer> payersOf(String which, TaxPolicy live) {
        EconomyManager em = ui.game.getEconomyManager();
        SalesTaxLedger vat = em.getSalesTaxLedger();
        TaxPolicy staged = stagedPolicy();
        PolicyPreview.TaxTake now = PolicyPreview.taxTake(ui.game, live);
        PolicyPreview.TaxTake then = PolicyPreview.taxTake(ui.game, staged);
        List<Payer> out = new ArrayList<>();
        DoubleFunction<String> percent = Money::pct2;
        DoubleFunction<String> annual = r -> String.format("%.2f%%", r * 100);
        if ("Wage".equals(which)) {
            for (WageBand band : WageBand.values()) {
                double payroll = em.payrollIn(band);
                String key = "wage:" + band.name();
                Lever lever = ownLever(key, band.label() + " wage tax", live.getWageOffset(band), TaxPolicy.MAX_OFFSET, TaxPolicy.MAX_INCOME_TAX,
                        STEP_INCOME, staged.getWageTaxRate(), v -> live.setWageOffset(band, v));
                out.add(new Payer(key, lever, band.label(), then.wage(band),
                        payroll > 0 ? "on " + money(payroll) + " of payroll" : "nobody holds these jobs",
                        live.effectiveWageRate(band), staged.effectiveWageRate(band), live.getWageOffset(band), null,
                        now.wage(band), then.wage(band), percent, PolicyScreen::pointsOff));
            }
            return out;
        }
        for (Sector s : ui.game.getSectors().all()) {
            String sk = s.key();
            switch (which) {
                case "Profit" -> {
                    SectorBooks.SectorMonth m = ui.game.getSectorBooks().get(s);
                    double bearing = Math.max(0, m.preTaxIncome());
                    String key = "profit:" + sk;
                    Lever lever = ownLever(key, ZoningScreen.possessive(s.label()) + " profit tax", live.getProfitOffset(s), TaxPolicy.MAX_OFFSET,
                            TaxPolicy.MAX_INCOME_TAX, STEP_INCOME, staged.getProfitTaxRate(), v -> live.setProfitOffset(s, v));
                    out.add(new Payer(key, lever, s.label(), m.tax(),
                            bearing > 0 ? "on " + money(bearing) : "no taxable profit",
                            live.effectiveProfitRate(s), staged.effectiveProfitRate(s), live.getProfitOffset(s), null,
                            now.profit(sk), then.profit(sk), percent, PolicyScreen::pointsOff));
                }
                case "Sales" -> {
                    double sold = vat.getTaxableSales(sk);
                    double net = vat.getNet(sk);
                    boolean refund = vat.isInRefund(sk);
                    String key = "sales:" + sk;
                    Lever lever = ownLever(key, ZoningScreen.possessive(s.label()) + " sales tax", live.getSalesOffset(s), TaxPolicy.MAX_OFFSET,
                            TaxPolicy.MAX_INCOME_TAX, STEP_INCOME, staged.getSalesTaxRate(), v -> live.setSalesOffset(s, v));
                    out.add(new Payer(key, lever, s.label(), net,
                            refund ? money(vat.getCredit(sk)) + " credit · " + money(vat.getPayable(sk)) + " owed"
                                   : sold > 0 ? "on " + money(sold) : "sold nothing taxable",
                            live.effectiveSalesRate(s), staged.effectiveSalesRate(s), live.getSalesOffset(s),
                            refund ? "in refund" : null, now.sales(sk), then.sales(sk), percent, PolicyScreen::pointsOff));
                }
                default -> {
                    double assessed = em.getAssessedValue(s);
                    String key = "prop:" + sk;
                    Lever lever = ownLever(key, ZoningScreen.possessive(s.label()) + " property tax", live.getPropertyOffset(s),
                            TaxPolicy.MAX_PROPERTY_TAX, TaxPolicy.MAX_PROPERTY_TAX, STEP_PROPERTY, staged.getPropertyTaxRate(),
                            v -> live.setPropertyOffset(s, v));
                    double paid = em.getPropertyTaxCharged(sk);
                    out.add(new Payer(key, lever, s.label(), paid,
                            assessed > 0 ? "on " + money(assessed) + " assessed" : "owns nothing to assess",
                            live.effectivePropertyRate(s), staged.effectivePropertyRate(s), live.getPropertyOffset(s), null,
                            now.property(sk), then.property(sk), annual, PolicyScreen::pointsOff));
                }
            }
        }
        out.sort((x, y) -> Double.compare(y.paid(), x.paid()));
        if ("Profit".equals(which)) {
            out.add(new Payer("bank", null, "The bank", em.getBankTax(), "Last month’s bill",
                    live.effectiveProfitRate(ui.game.getSectors().retail()),
                    staged.effectiveProfitRate(ui.game.getSectors().retail()), 0, null, now.bank(), then.bank(),
                    percent, PolicyScreen::pointsOff));
        }
        return out;
    }

    /** Whether a payer paid nothing to speak of and is folded into one row (a sector in refund is not: it is owed). */
    static boolean paidNothing(Payer p) {
        return negligibleTax(p.paid()) && p.chip() == null && !"bank".equals(p.key());
    }

    static boolean negligibleTax(double amount) { return Math.abs(amount) < Money.foldAt(.0005); }

    /* ------------------------------ WHO PAYS (UX23) ------------------------------ */

    /** The tax Who pays shows, one of TAX_NAMES: set by the door that opens the page (homeOf's third word, a part of the take, the refund's button) and by the switch. */
    String whoTax = TAX_NAMES[0];

    /** The page: Who pays, in the panel. One method returns its Node, so a dock beside the panel can take it as it is. */
    void whoPaysPage(VBox page) { page.getChildren().add(Kept.scope("who", this::whoPays)); }

    /* ------------------------ DOCKED BESIDE THE PANEL (UX23, slice 18; mockups 3 and 6) ------------------------ */

    /**
     * The dock's page keys (PageDock.show: the Kept scopes of its cards are keyed by it): Who pays', and a promise's by its name. Another page
     * docked starts at the dock's top; the same one drawn again keeps its scroll.
     */
    static final String WHO_DOCK = "policy-who-pays", PROMISE_DOCK = "policy-promise-";

    /** The dock's usable width for a dial: the dock less a card's padding and the room beside it (PANEL_DIAL's is the panel's). */
    static final double DOCK_DIAL = PageDock.WIDTH - 72;

    /** The ground of a docked page's cards (PanelPieces.dockCard's look): a page's loose heads and lines stand inside it, not at the dock's edge over the map. */
    private static final String DOCK_GROUND = "-fx-padding: 12; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: " + Palette.EDGE + ";";

    /** Whether a card of the dock is being drawn: the widgets a page lays for the panel's width are laid for the dock's. */
    private boolean docking;

    /** Whether a page of Promises is one of the six sub-pages of its list (the list itself is not). */
    static boolean isPromisePage(String page) {
        return page != null && !PROMISES_HOME.equals(page) && java.util.Arrays.asList(POLICY_PROMISE_PAGES).contains(page);
    }

    /**
     * The page that docks beside the panel now, or null: Who pays (Taxes' own page stands under it), or one of Promises' six pages (the list by
     * whom stands under it), while the panel is the form drawn. Laid wide, they are pages as they were, and nothing docks.
     */
    String dockedPage() {
        if (ui.frame == null || !ui.narrowNow()) return null;
        if (TAXES.equals(policyArea) && WHO_PAYS_PAGE.equals(policyPage)) return WHO_PAYS_PAGE;
        if (PROMISES.equals(policyArea) && isPromisePage(policyPage)) return policyPage;
        return null;
    }

    /** What a card of the dock is drawn by: its widgets laid for the dock's width. */
    private <T> T inDock(java.util.function.Supplier<T> draw) {
        boolean was = docking;
        docking = true;
        try {
            return draw.get();
        } finally {
            docking = was;
        }
    }

    /**
     * Docks the page: a head with its path and a × that puts it away, and under it the page's cards, each drawn through Kept in the dock's
     * scope for it (PageDock). Who pays docks its switch, figures and list as the wide page draws them; a promise's page starts from the
     * outcome - how they are doing, the row's own figure and level - and then its cards as the wide page draws them.
     */
    void dockPage(String page) {
        boolean who = WHO_PAYS_PAGE.equals(page);
        String area = who ? TAXES : PROMISES;
        List<java.util.function.Supplier<Node>> cards = new ArrayList<>();
        cards.add(() -> PanelPieces.dockHead(area + " › " + page, "Put it away: " + area + " alone", () -> open(area, null)));
        if (who) {
            cards.add(() -> inDock(this::whoPays));
        } else {
            Whom row = whom().stream().filter(w -> page.equals(w.page())).findFirst().orElse(null);
            if (row != null) cards.add(() -> outcomeCard(row));
            cards.add(() -> inDock(() -> {
                VBox cardsOf = Kept.column(Palette.GAP);
                switch (page) {
                    case "Schools"     -> schoolsPage(cardsOf);
                    case "Subsidies"   -> subsidyPage(cardsOf);
                    case "Out of work" -> outOfWorkPage(cardsOf);
                    case "Food"        -> foodPage(cardsOf);
                    case "Health"      -> healthPage(cardsOf);
                    default            -> pensionPage(cardsOf);
                }
                cardsOf.setStyle(DOCK_GROUND);
                return cardsOf;
            }));
        }
        ui.frame.dock.show(who ? WHO_DOCK : PROMISE_DOCK + page, cards);
    }

    /** Only the previous drawing of this particular list. A clock tick can move a payer
     * into a closed group. Open that group for an estimate or a held dial on arrival.
     * An explicit close on a row already in the group stays closed. */
    private record PayerPlace(String group, javafx.scene.control.Slider control) { }

    private static final class PayerPlaces {
        final Map<String, PayerPlace> drawn = new HashMap<>();
    }

    private record BandLine(WageBand band, Label amount, SegmentBar bar, Ladder dial) { }

    /** The bands are estimates, so both counts and the bars follow the thumb. Leave the
     * rows in place under the pointer until release. Reconnect after the whole list is drawn. */
    private final class BandEstimates {
        final List<BandLine> rows = new ArrayList<>();
        Label count, none;

        String caption(int n) {
            return "Estimated monthly tax at the rates shown · " + n + (n == 1 ? " band" : " bands") + " with tax";
        }

        void followDials() {
            for (BandLine row : rows) row.dial().alsoTrack(v -> show(stagedPolicyWith("wage:" + row.band().name(), v)));
        }

        void show(TaxPolicy shown) {
            EconomyManager em = ui.game.getEconomyManager();
            int paying = 0;
            double scale = 0;
            for (WageBand band : WageBand.values()) {
                double bill = em.wageTaxUnder(band, shown);
                if (!negligibleTax(bill)) {
                    paying++;
                    scale = Math.max(scale, bill);
                }
            }
            count.setText(caption(paying));
            if (none != null) none.setText((WageBand.values().length - paying) + " with no estimated tax");
            for (BandLine row : rows) {
                double bill = em.wageTaxUnder(row.band(), shown);
                row.amount().setText(money(bill));
                row.bar().set(payerBar(bill, scale, false), scale > 0 ? scale : 1, List.of(), 0, 3);
            }
        }
    }

    /** The same dials in the dock or laid wide. Register even the folded payers so that
     * the tray can always name and apply their moves. */
    VBox whoPays() {
        TaxPolicy live = policy();
        String tax = whoTax;
        VBox box = Kept.column(0);
        PayerPlaces places = (PayerPlaces) box.getProperties().computeIfAbsent(PayerPlaces.class, k -> new PayerPlaces());
        String refundKey = "refund:" + tax, zeroKey = "zero:" + tax;
        List<Payer> paying = new ArrayList<>(), refunds = new ArrayList<>(), zero = new ArrayList<>();
        double scale = 0, refundScale = 0;
        for (Payer p : payersOf(tax, live)) {
            if (p.lever() != null) policyLevers.put(p.key(), p.lever());
            String group = p.chip() != null ? refundKey : paidNothing(p) ? zeroKey : null;
            if (group == null) {
                paying.add(p);
                scale = Math.max(scale, p.paid());
                continue;
            }
            if (group.equals(refundKey)) {
                refunds.add(p);
                refundScale = Math.max(refundScale, -p.paid());
            } else zero.add(p);
            PayerPlace was = places.drawn.get(p.key());
            if (was != null && !group.equals(was.group())
                    && (openLines.contains("payer:" + p.key()) || Kept.held(was.control()))) openLines.add(group);
        }
        places.drawn.clear();
        box.getChildren().add(Kept.scope("switch", () -> taxTabs(TAX_NAMES, tax, this::chooseTax)));
        Kept.scope("city:" + tax, () -> addCityRate(box, tax, live,
                takeWords(List.of(TAX_NAMES).indexOf(tax), taxesBooked(), CityNeeds.taxShares(ui.game)), true));
        boolean wages = "Wage".equals(tax);
        BandEstimates bands = wages ? new BandEstimates() : null;
        int sectors = paying.size() - ("Profit".equals(tax) ? 1 : 0);
        box.getChildren().add(Kept.scope("books", () -> booksOf(tax, sectors, refunds.size())));

        box.getChildren().add(sectionHead(wages ? "PAY BAND ADJUSTMENTS" : "SECTOR ADJUSTMENTS",
                "Ticks mark the city rate. Select a name for estimates. Reset restores the city rate.", quiet("Tick · Base rate")));
        if (wages) {
            bands.count = Kept.scope("bands", () -> words(bands.caption(paying.size()),
                    Palette.SIZE_LABEL, Palette.TEXT_MUTED, " -fx-padding: 2 6 4 6;"));
            box.getChildren().add(bands.count);
        }
        double city = cityRate(tax, stagedPolicy());
        for (Payer p : paying) addPayer(box, p, scale, tax, city, places, null, bands);
        if (!refunds.isEmpty()) {
            box.getChildren().add(Kept.scope(refundKey, () -> taxFold(refundKey, "Refunds (" + refunds.size() + ")",
                    money(ui.game.getEconomyManager().getSalesTaxLedger().totalRefunded()))));
            if (openLines.contains(refundKey)) {
                box.getChildren().add(Kept.scope("refundInfo", () -> infoLine("Sales tax credits exceed tax due.",
                        REFUND_INFO, true, Palette.SIZE_LABEL, Palette.TEXT_MUTED, docking ? DOCK_DIAL : PANEL_DIAL)));
                for (Payer p : refunds) addPayer(box, p, refundScale, tax, city, places, refundKey, null);
            }
        }
        if (!zero.isEmpty()) {
            box.getChildren().add(Kept.scope(zeroKey, () -> {
                if (!wages) return taxFold(zeroKey, zero.size() + " paid nothing", null);
                bands.none = words(zero.size() + " with no estimated tax", Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
                return taxFold(zeroKey, bands.none, null);
            }));
            if (openLines.contains(zeroKey)) for (Payer p : zero) addPayer(box, p, scale, tax, city, places, zeroKey, bands);
        }
        if (wages) bands.followDials();
        if ("Profit".equals(tax)) {
            String none = nothingToTax();
            if (none != null) box.getChildren().add(Kept.scope("none", () -> muted(none)));
        }

        if (docking) box.setStyle(DOCK_GROUND);
        return box;
    }

    /** The switch pressed: the page, redrawn for another tax. What is staged stays, and the payers' dials register again. */
    void chooseTax(String tax) {
        whoTax = tax;
        showPolicyMenu();
    }

    /** PAID, REFUNDED and NET, which reconcile: the sales tax's by the ledger (what the sectors not in refund remitted, what the city paid back, and what was left), the others' the take as it was booked, with nothing refunded. */
    HBox booksOf(String tax, int paying, int refunded) {
        boolean sales = "Sales".equals(tax);
        SalesTaxLedger vat = ui.game.getEconomyManager().getSalesTaxLedger();
        double booked = taxesBooked()[java.util.Arrays.asList(TAX_NAMES).indexOf(tax)];
        double in = sales ? vat.totalPaidIn() : booked, back = sales ? vat.totalRefunded() : 0, net = sales ? vat.getTotalRemitted() : booked;
        String count = paying + (paying == 1 ? " sector" : " sectors");
        return Kept.row(0,
                Kept.scope("paid", () -> stat("PAID", money(in), Palette.TEXT_HEAD, "Last month")),
                Kept.scope("refunded", () -> stat("REFUNDED", back > 0 ? money(back) : "none", back > 0 ? Palette.WARN : Palette.TEXT_MUTED,
                        back > 0 ? "to " + refunded + " in credit" : "nothing refunded")),
                Kept.scope("net", () -> stat("NET", money(net), Palette.TEXT_HEAD,
                        "Wage".equals(tax) ? "Last month" : count + " paid tax")));
    }

    private static List<Segment> payerBar(double paid, double scale, boolean refund) {
        return List.of(Segment.of(scale > 0 && paid / scale >= MIN_BAR_SHARE ? paid : 0,
                refund ? Palette.WARN : Palette.MONEY));
    }

    /** Each payer keeps its controls through a change of rank. The bank has no independent
     * lever. Its profit is taxed at Retail's rate and paid a month later. */
    void addPayer(VBox list, Payer p, double scale, String which, double city,
                  PayerPlaces places, String group, BandEstimates bands) {
        String key = "payer:" + p.key();
        Kept.scope(key, () -> {
            boolean open = openLines.contains(key);
            boolean refund = p.chip() != null;
            Label name = words(p.name(), Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
            name.getProperties().put("policy.payer.name", p.name());
            Label amount = figure(money(p.paid()), Palette.SIZE_BODY, refund ? Palette.WARN : Palette.TEXT_LABEL);
            amount.getProperties().put("policy.payer.amount", true);
            HBox heading = Kept.row(6, taxName(name), amount);
            heading.setAlignment(Pos.CENTER_LEFT);
            VBox title = taxName(Kept.column(2, heading));
            if (refund || p.lever() == null || Math.abs(p.offset()) > 1e-12) {
                title.getChildren().add(Kept.scope("base", () -> muted(p.base()
                        + (Math.abs(p.offset()) > 1e-12 ? " · " + p.offsetWords().apply(p.offset()) : ""))));
            }
            SegmentBar bar = segmentBar(payerBar(Math.abs(p.paid()), scale, refund), scale > 0 ? scale : 1, List.of(), 0, 3);
            title.getChildren().add(bar);

            Lever lever = p.lever();
            String now = p.rate().apply(p.rateNow()), then = p.rate().apply(p.rateThen());
            HBox row;
            VBox notes = null;
            if (lever == null) {
                row = taxLine(false, () -> toggleTax(key), title, figure(now.equals(then) ? now : now + " → " + then,
                        Palette.SIZE_BODY, Palette.TEXT_LABEL));
                if (open) notes = Kept.scope("notes", () -> Kept.column(4, muted(BANK_INFO),
                        beforeAfter(Effect.of("Estimated bill next month", p.before(), p.after(), PolicyScreen::amount)
                                .delta(PolicyScreen::moneyMove), 0)));
            } else {
                double at = baseAt(lever);
                VBox detail = open ? Kept.scope("notes", () -> taxNotes(ownRateTitle(p.name()), OFFSET_INFO, p.base(), "Sales".equals(which))) : null;
                notes = detail;
                DoubleFunction<String> standing = v -> againstCity(v, city, offsetRate(stagedPolicyWith(p.key(), v), p.key()));
                Ladder ladder = ladderOf(lever).compact();
                VBox dial = Kept.scope("dial", () -> inlineDial(lever, ladder, PAYER_DIAL, now.equals(then) ? null : now,
                        0, detail, open ? offsetEffects(p, which) : null, standing));
                places.drawn.put(p.key(), new PayerPlace(group, ladder.control()));
                if (bands != null) {
                    WageBand band = WageBand.valueOf(p.key().substring("wage:".length()));
                    bands.rows.add(new BandLine(band, amount, bar, ladder));
                }
                HBox controls = Kept.row(8, dial);
                controls.setAlignment(Pos.CENTER_LEFT);
                if (Math.abs(at) > 1e-12) controls.getChildren().add(Kept.scope("reset",
                        () -> taxLink("Reset", 48, () -> propose(lever, 0))));
                if (docking) {
                    row = taxLine(false, () -> toggleTax(key), taxName(Kept.column(5, title, controls)));
                } else {
                    controls.setMinWidth(PAYER_DIAL + 56);
                    row = taxLine(false, () -> toggleTax(key), title, controls);
                }
            }
            row.getProperties().put("policy.payer", p.key());
            row.getProperties().put("policy.payer.open", open);
            list.getChildren().add(row);
            if (notes != null) {
                notes.getProperties().put("policy.estimate", p.key());
                list.getChildren().add(notes);
            }
        });
    }

    /** The room round a card opened in place under its row (a kind of school's price): one object (KP2b), set where it is not that already (Pieces.vMargin), since setMargin asks the box for a layout whatever it is given. */
    private static final javafx.geometry.Insets OPENED_CARD_ROOM = new javafx.geometry.Insets(2, 0, 8, 34);

    /** ...docked beside the panel (slice 18) it has no indent: the dock is no wider than the panel's card, and the dial is laid for the room inside the list's card. */
    private static final javafx.geometry.Insets OPENED_CARD_ROOM_DOCKED = new javafx.geometry.Insets(2, 0, 8, 0);

    /** A payer's own move's effects at any value of its thumb (pure: the probe reads them): its tax, the bank beside Retail's, THE BUDGET. */
    DoubleFunction<List<Effect>> offsetEffects(Payer p, String which) {
        Lever lever = p.lever();
        PolicyPreview.TaxTake now = PolicyPreview.taxTake(ui.game, policy());
        String sk = p.key().substring(p.key().indexOf(':') + 1);
        return v -> {
            TaxPolicy after = previewFor(lever.key(), v, lever.current(), lever.step());
            PolicyPreview.TaxTake then = PolicyPreview.taxTake(ui.game, after);
            double b, a;
            switch (which) {
                case "Profit" -> { b = now.profit(sk); a = then.profit(sk); }
                case "Sales" -> { b = now.sales(sk); a = then.sales(sk); }
                case "Wage" -> {
                    WageBand band = WageBand.valueOf(sk);
                    b = now.wage(band);
                    a = then.wage(band);
                }
                default -> { b = now.property(sk); a = then.property(sk); }
            }
            List<Effect> out = new ArrayList<>();
            out.add(Effect.of(ZoningScreen.possessive(p.name()) + " " + which.toLowerCase() + " tax, a month", b, a, PolicyScreen::amount).delta(PolicyScreen::moneyMove));
            if ("Profit".equals(which) && Sectors.RETAIL.equals(sk)) {
                out.add(Effect.of("The bank, at Retail's rate, next month", now.bank(), then.bank(), PolicyScreen::amount)
                        .delta(PolicyScreen::moneyMove).info(BANK_INFO));
            }
            out.add(budgetEffect(after, stagedShare()));
            return out;
        };
    }

    static final String FARMLAND_INFO = "Relief reduces the share of farmland value subject to property tax. "
            + "As land prices rise, it can keep farms profitable. The city gives up the tax shown below.";

    static final String FARMLAND_CAVEAT = "The estimate uses today’s land price. It excludes future changes in farming.";

    /**
     * The one dial that decides whether the city keeps its fields (T15).
     *
     * A farm is the only building in the game whose cost is the GROUND rather
     * than the structure, and the property tax is struck on what that ground
     * would FETCH. In a young city that is nothing; in a grown one it is more
     * than the field can possibly grow. Assessing farmland at USE value instead
     * is what Ontario's Farm Property Class, Nova Scotia's resource rate and
     * California's Williamson Act all do, for exactly this reason, and this is
     * the same lever with the same cost stated in the same place: this many
     * dollars a month of tax the city is choosing not to collect, against the
     * fields it would otherwise lose.
     */
    VBox farmlandRow(TaxPolicy live) {
        Sector fields = ui.game.getSectors().byKey(Sectors.AGRICULTURE);
        if (fields == null) return null;
        double relief = live.getFarmlandRelief();
        double ground = ui.game.getEconomyManager().landValueOf(fields);
        Lever lever = farmlandLever(live);
        VBox notes = taxNotes(lever.name(), FARMLAND_INFO + " " + FARMLAND_CAVEAT, ground > 0
                ? "Farmland value  " + money(ground) : "No cultivated land · No relief cost", false);
        String old = moved(staged(lever.key(), relief), relief, lever.step()) ? pct0(relief) : null;
        VBox dial = inlineDial(lever, ladderOf(lever), TAX_DIAL, old, Double.NaN, notes, farmlandEffects(live), null);
        HBox row = Kept.row(6, taxName(muted("Current relief " + pct0(relief))), dial);
        row.setAlignment(Pos.CENTER_LEFT);
        notes.getChildren().add(1, row);
        return notes;
    }

    Lever farmlandLever(TaxPolicy live) {
        return new Lever("farmland", "Farmland tax relief", live.getFarmlandRelief(), Ladder.dimensionless(0, 1, .05),
                PolicyScreen::pct0, live::setFarmlandRelief);
    }

    /** The farmland relief's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> farmlandEffects(TaxPolicy live) {
        double relief = live.getFarmlandRelief();
        PolicyPreview.TaxTake now = PolicyPreview.taxTake(ui.game, live);
        return v -> {
            TaxPolicy after = previewFor("farmland", v, relief, .05);
            PolicyPreview.TaxTake then = PolicyPreview.taxTake(ui.game, after);
            return List.of(
                    Effect.of("Farmland on the roll", PolicyPreview.farmlandOnRoll(ui.game, live),
                            PolicyPreview.farmlandOnRoll(ui.game, after), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    Effect.of("Agriculture's property tax, a month", now.property(Sectors.AGRICULTURE),
                            then.property(Sectors.AGRICULTURE), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    Effect.of("Tax forgone, a month", PolicyPreview.farmlandForgone(ui.game, live),
                            PolicyPreview.farmlandForgone(ui.game, after), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    budgetEffect(after, stagedShare()));
        };
    }

    /* =====================================================================
       WAGES - the floor

       THE LEAST ANY JOB MAY PAY (WG1), which is what makes it a decision
       rather than a dial: the ladder rests on the going rate and the floor
       lifts only the wages under it, so raising it protects the labourers and
       the lowest rungs and reaches the doctor's pay, and the city's own
       payroll with it, only once it is raised past them.

       And it is the reason unemployment exists in this game at all. Where the
       floor is over the unskilled band's own bottom, an oversupply of labourers
       cannot be priced away - the wage has nowhere to fall. The adjustment has
       to happen in people instead, and Migration turns that surplus into
       departures. Lower the floor and the market clears by price; raise it and
       it clears by emigration. That trade is the screen.

       Where is the floor, who sits on it, and what does moving it cost? THE
       PAGE (WS1; docs/studies/wages/mockup.html, board 1), top to bottom, every
       figure FloorView's and none computed here. THE MINIMUM WAGE: the dial on
       its card with the floor in today's money, what it is tied to, who is paid
       it and the preview of the floor's own move beside the dial, and beside the
       card two gauges - the floor against what unskilled work goes for (the going
       rate; three zones: never binds, binds in a glut, binds always) and against
       the average wage (and the nations of the world file); under the dial, when
       the floor it shows is over the going rate, what the study measured of one.
       Then three cards: what a full-time floor job pays for (the take-home
       against one adult living alone), who is near the floor, and what to tie
       it to (prices, the average wage at a share, nothing; staged until its
       Apply). THE WAGE LADDER (0.7.36): the eleven jobs under their four bands,
       each a bar of what it pays, against a rule at the floor IN TODAY'S MONEY
       (the spec's D6 and B7: the tab printed the founding figure as a wage - the
       floor read $3,460 where the unskilled job is paid $3,827); each band says
       whether it is pinned, as the model reads it (D7: LabourMarket.isPinned(),
       against the floor in today's money since 0.7.47, B8). A staged floor moves
       a ghost rule, and the ghost bar of a job it moves is where that job's wage
       is heading at the new floor - the floor's own move only: a job it does not
       move has none, and a faint mark at the target a wage walks to with no change
       made keeps the market's own drift apart from it. A job with no posts is
       greyed. Then the city's own payroll, and the ladder as a table.
       ===================================================================== */

    /** P22, the floor's (i). */
    static final String FLOOR_INFO = "The monthly minimum wage applies to public and private jobs. "
            + "Expenses are for one adult living alone. Base pay is the unskilled wage when labour supply matches demand. A higher minimum can raise pay and increase unemployment. "
            + "Wages adjust gradually. The minimum can still apply while wages rise towards a shortage target.";

    /** P23, three forms (WG1): a band pinned with people spare AND paid the floor itself - the binding minimum wage. */
    static final String PINNED_WORDS = "At least one skill level is oversupplied AND cannot get any cheaper, so "
            + "those workers are leaving the city rather than taking a pay cut. That is "
            + "what a binding minimum wage does: the market clears in people instead of "
            + "in price. Lowering the floor would keep them, and pay them less.";
    /** ...a band pinned with people spare at the market's own bottom, above the floor: the floor is under them. */
    static final String PINNED_ABOVE_WORDS = "At least one skill level is oversupplied and paid as little as the market "
            + "goes, so those workers are leaving the city rather than taking a pay cut. The floor is under them, not "
            + "at them: lowering it would change nothing.";
    /** ...no band pinned and nobody paid the floor. */
    static final String FREE_WORDS = "No skill level is pinned against the floor, so the labour market is "
            + "clearing on price alone and the minimum wage is not currently binding "
            + "on anybody.";

    /** ...no band pinned, but some are paid the floor (workersPaidTheFloor(): at most PINNED_TOLERANCE over it): how many, and that none is short of work at it. */
    static String paidTheFloorWords(double workers) {
        long n = Math.round(workers);
        return people(workers) + (n == 1 ? " worker is " : " workers are ") + FloorView.PAID_LIMIT + ", and no skill level "
                + "is short of work at it: the minimum wage is lifting their pay, and the labour market is still "
                + "clearing on price.";
    }

    /** What the floor page says of the labour market, one of the four forms above (the model's isPinned(), isPaidTheFloor() and workersPaidTheFloor()). */
    static String floorSays(LabourMarket market, PopulationManager people) {
        boolean pinnedAtFloor = false, pinnedAbove = false;
        for (WageBand band : WageBand.values()) {
            if (!market.isPinned(band) || people.surplusInBand(band) <= 0) continue;
            if (market.isPaidTheFloor(band)) pinnedAtFloor = true;
            else pinnedAbove = true;
        }
        if (pinnedAtFloor) return PINNED_WORDS;
        if (pinnedAbove) return PINNED_ABOVE_WORDS;
        double paid = 0;
        for (double w : people.workersPaidTheFloor(market)) paid += w;
        return paid > 0 ? paidTheFloorWords(paid) : FREE_WORDS;
    }

    /** What the floor is tied to, in words (WG1): the tip on its rule and the dial card's (i) say it the same way. */
    String floorTieWords(LabourMarket market) {
        return switch (market.getFloorTie()) {
            case PRICES -> "Price indexation · " + unitPrice(market.getMinimumWage()) + " at founding prices";
            case AVERAGE_WAGE -> "Target " + pct0(market.getTieShare()) + " of average pay · Current average " + unitPrice(ui.game.getPopulationManager().getAverageWage());
            case NOTHING -> "Fixed cash amount";
        };
    }

    /** The line under the floor's effects (WGB1: it said only the year's, and the year's alone was counted). */
    static final String FLOOR_CAVEAT_SHORT = "No migration · Wage adjustment ≈ 1 year";

    /** P24; WGB1 the next month's hold. */
    static final String FLOOR_CAVEAT = "Next month, each job pays at least the minimum wage in effect then. "
            + "If you raise it, workers whose market wages reach the new minimum next month get the same pay under either setting. The estimate counts those below it today separately. "
            + "Both estimates use current employment and the same market conditions. "
            + "The longer estimate uses target wages after about a year. Neither estimate predicts migration.";

    /** The dial's column takes this share of the page beside the gauges' column. */
    static final double FLOOR_DIAL_SHARE = .45;

    /** The dial's column is not let shrink under this: its 380 px dial, or its Apply bar (240 px and 170 and the gap between), and the card's padding. */
    static final double FLOOR_DIAL_LEAST = 450;

    /** What the study measured of a floor over the going rate, said under the dial while the floor it shows is over it. */
    static final String ABOVE_GOING_NOTE = "What a floor above the going rate cost, measured: raising it 20% at month 240 held unemployment 7 to 8 points "
            + "higher for twenty years and the city 10 to 24% smaller at month 480, with the median worker 20% better paid (four seeds, the wages study). "
            + "The surplus cannot be priced away, so it leaves.";

    /** The gauge against the going rate, behind its (i): what the three zones are, from FloorView's constants. */
    static final String GOING_INFO = "Base pay is the unskilled wage when labour supply matches demand. "
            + "The minimum wage can raise pay when labour supply exceeds demand. Above base pay, it can also raise wages during a shortage.";

    /** The first zone of the gauge against the going rate, named under it. */
    static final String ZONE_NEVER_WORDS = "Below " + pct0(FloorView.NEVER_UNDER) + " of base pay, the market minimum is higher.";

    /** ...the second. */
    static final String ZONE_GLUT_WORDS = "At " + pct0(FloorView.NEVER_UNDER) + "–" + pct0(FloorView.ALWAYS_OVER) + " of base pay, the minimum wage can affect pay in a labour surplus or while wages adjust to a shortage.";

    /** ...the third. */
    static final String ZONE_ALWAYS_WORDS = "Above " + pct0(FloorView.ALWAYS_OVER) + " of base pay, the minimum wage can affect pay even during labour shortages.";

    /** The gauge against the average wage, behind its (i). */
    static final String AVERAGE_INFO = "The Kaitz index compares the minimum wage with average pay. "
            + "The shaded range runs from the 10th to the 90th percentile of countries with data. Markers show the extremes and Canada when available.";

    /** The card of what a full-time floor job pays for, behind its (i). */
    static final String JOB_PAYS_INFO = "Take-home pay uses the set minimum wage and the lowest wage band’s deductions. "
            + "One adult’s expenses include average household rent, purchases per person and fees including fares.";

    /** ...the sentence under the cover figure. */
    static final String COVER_WORDS = "Below 100%, take-home pay falls short of living costs.";

    /** The card of who is near the floor, behind its (i). */
    static final String NEAR_INFO = "These shares use filled jobs. Both groups compare current pay with the set minimum wage.";

    /** The card that ties the floor, behind its (i). */
    static final String TIE_INFO = "Price indexation adjusts the minimum wage with the cost of living. "
            + "Wage indexation targets " + pct0(LabourMarket.MIN_TIE_SHARE) + " to " + pct0(LabourMarket.MAX_TIE_SHARE)
            + " of average pay. A fixed cash wage loses purchasing power with inflation. All options respect the minimum and maximum settings.";

    /** The key a staged choice of the floor's tie is kept under until its Apply. */
    static final String FLOOR_TIE = "floor:tie";

    /** The width a gauge is taken to be when its tick names are kept apart: the narrowest it is in a page of a laptop's width. */
    static final double GAUGE_PX = 400;

    /** The width of a tick's name per letter at the caption size. */
    static final double NAME_CHAR_PX = 5.5;

    /** The room left between two tick names under a gauge. */
    static final double NAME_GAP_PX = 8;

    /** A wage's walk is marked on the ladder only when its target is this share of the wage away: nearer is the width of the bar's own end. */
    static final double WALK_SHOWN = .01;

    /** The formats that write a number that may not be one as a dash. */
    private static final Formats FORMAT = Formats.INSTANCE;

    /* =====================================================================
       THE LINE (UX23): one scale with its zones, its marks and a knob, drawn for Wages' floor and for each of Credit's bank rules.
       ===================================================================== */

    /** How much room the wage line keeps past its furthest mark, as a multiple of it: the marks stay in the line whatever floor is staged, and a floor past it is held at its end. */
    static final double LINE_ROOM = 1.12;

    /**
     * How far a line's names sit from each other along the line before one goes a row down, in pixels, and how many rows of names a line holds at most
     * (WGB1: four, from three, so the wage line's four wages that a young city crowds within a dollar or two each have a row of their own).
     */
    static final double LINE_NAME_GAP = 6;
    static final int LINE_ROWS = 4;

    /**
     * A line of a scale (UX23): a band of coloured zones (each named over it), ticks (each named under it, the names kept apart by rows), and
     * a knob at a value. A tick off the scale is held at its end and its name says so with a "›". It draws what it is told and computes none of
     * it: every position is a value of the model on the scale it is given, which the check reads back (tickX, knobX, zoneX, nameBox).
     *
     * THE NAMES' ROWS (WGB1, Jerus's screenshot 2026-12-14: "unskilled $20" and "going rate $22" printed on top of each other). A name went
     * to the first row whose LAST name it cleared, in the order the marks were given, so a name left of one already placed cleared a row it
     * overlapped; and the last row took any name with no test. The names are now laid left to right, each in the first row where it starts
     * LINE_NAME_GAP past the row's last name, so no two in a row meet; and the marks are taken in the order given, the order of their worth,
     * each name kept only if the kept ones so laid still fit in LINE_ROWS rows. A name with none is not drawn, and its tick's tooltip carries
     * it, as apartNames() does under a gauge.
     */
    static final class Line extends javafx.scene.layout.Pane {
        record Zone(double from, double to, String colour, String name) { }
        record Mark(double at, String colour, String name) { }

        /** Half the slider's thumb, as Ladder's marks take it: the scale starts and ends this far in. */
        static final double INSET = Ladder.Marks.INSET;
        private static final double ROW = 13, BAND = 12, KNOB = 18;

        private double min, max = 1, knob = Double.NaN;
        private List<Zone> zones = List.of();
        private List<Mark> marks = List.of();
        private String knobName = "", track = Palette.CONTROL, signature = "";
        private boolean amber;
        private final List<Region> zoneBars = new ArrayList<>(), ticks = new ArrayList<>();
        private final List<Label> zoneNames = new ArrayList<>(), names = new ArrayList<>();
        /** Each tick's tooltip, null where its name is drawn. */
        private final List<Tooltip> tips = new ArrayList<>();
        /** Each zone's tooltip, null where its name is drawn (REV-WGB1: a zone too narrow for its name gives it to the tooltip, never cut). */
        private final List<Tooltip> zoneTips = new ArrayList<>();
        private Region knobDot, band;
        private Label knobLabel;

        Line() { }

        /** What the line shows now: the scale, the zones, the marks, the knob (NaN: none) and its name, whether the track is amber, and the width (NaN: as wide as it is given). */
        void set(double min, double max, List<Zone> zones, List<Mark> marks, double knob, String knobName, boolean amber, double width) {
            this.min = min;
            this.max = max;
            this.zones = List.copyOf(zones);
            this.marks = List.copyOf(marks);
            this.knob = knob;
            this.amber = amber;
            String sig = zones.size() + "|" + marks.size() + "|" + !Double.isNaN(knob) + "|" + amber;
            for (Zone z : zones) sig += "|" + z.colour() + z.name();
            for (Mark m : marks) sig += "|" + m.colour();
            boolean built = !sig.equals(signature);
            if (built) {
                signature = sig;
                zoneBars.clear(); zoneNames.clear(); zoneTips.clear(); ticks.clear(); names.clear(); tips.clear();
                band = new Region();
                band.setStyle("-fx-background-color: " + (amber ? Palette.WARN + "55" : Palette.CONTROL) + "; -fx-background-radius: 3;");
                List<Node> all = new ArrayList<>();
                all.add(band);
                for (Zone z : zones) {
                    Region bar = new Region();
                    bar.setStyle("-fx-background-color: " + z.colour() + ";");
                    Label n = new Label();
                    n.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                    zoneBars.add(bar);
                    zoneNames.add(n);
                    zoneTips.add(null);
                    all.add(bar);
                    all.add(n);
                }
                for (Mark m : marks) {
                    Region t = new Region();
                    t.setStyle("-fx-background-color: " + m.colour() + ";");
                    Label n = new Label();
                    n.setStyle(Palette.words(Palette.SIZE_CAPTION, m.colour()));
                    ticks.add(t);
                    names.add(n);
                    tips.add(null);
                    all.add(t);
                    all.add(n);
                }
                knobDot = null;
                knobLabel = null;
                if (!Double.isNaN(knob)) {
                    knobDot = new Region();
                    knobDot.setStyle("-fx-background-color: " + Palette.ACCENT + "; -fx-background-radius: 9; -fx-border-color: " + Palette.TEXT_HEAD + "; -fx-border-radius: 9;");
                    // REV-WGB1: the knob is drawn over the ticks and takes no mouse, so a tick under it keeps its hover and the name it carries.
                    knobDot.setMouseTransparent(true);
                    knobLabel = new Label();
                    knobLabel.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_HEAD));
                    all.add(knobDot);
                    all.add(knobLabel);
                }
                getChildren().setAll(all);
            }
            for (int i = 0; i < zones.size(); i++) zoneNames.get(i).setText(zones.get(i).name());
            for (int i = 0; i < marks.size(); i++) names.get(i).setText(marks.get(i).name() + (marks.get(i).at() > max ? " ›" : ""));
            if (knobLabel != null) knobLabel.setText(knobName + (knob > max ? " ›" : ""));
            this.knobName = knobName;
            if (!Double.isNaN(width)) {
                setMinWidth(width);
                setPrefWidth(width);
                setMaxWidth(width);
            }
            requestLayout();
        }

        List<Mark> marks() { return marks; }
        List<Zone> zones() { return zones; }
        double min() { return min; }
        double max() { return max; }
        double knob() { return knob; }
        boolean amber() { return amber; }

        /** Where a value stands across a width: held at the ends of the scale. */
        double x(double v, double w) {
            double span = max - min;
            double f = span > 0 ? Math.max(0, Math.min(1, (v - min) / span)) : 0;
            return INSET + f * Math.max(0, w - 2 * INSET);
        }

        /** The centre of tick i as laid out (NaN before a layout), and of the knob, and the edges of zone i as laid out. */
        double tickX(int i) { return ticks.get(i).getLayoutX() + ticks.get(i).getWidth() / 2; }
        /** The middle of tick i from top to bottom as laid out: where the bench points the mouse at it (REV-WGB1). */
        double tickMidY(int i) { return ticks.get(i).getLayoutY() + ticks.get(i).getHeight() / 2; }
        double knobX() { return knobDot == null ? Double.NaN : knobDot.getLayoutX() + knobDot.getWidth() / 2; }
        double[] zoneX(int i) { Region z = zoneBars.get(i); return new double[] {z.getLayoutX(), z.getLayoutX() + z.getWidth()}; }
        /** Whether zone i's name is drawn, its width as written, and its bar's tooltip (null: none; the name when it has no room). */
        boolean zoneNameShown(int i) { return zoneNames.get(i).isVisible(); }
        double zoneNameWidth(int i) { return zoneNames.get(i).prefWidth(-1); }
        String zoneTip(int i) { return zoneTips.get(i) == null ? null : zoneTips.get(i).getText(); }

        /** Mark i's name as laid out: its left, top, width and height; whether it is drawn (a name with no row is not); and its tick's tooltip, which carries a name not drawn (null: none). */
        double[] nameBox(int i) { Label n = names.get(i); return new double[] {n.getLayoutX(), n.getLayoutY(), n.getWidth(), n.getHeight()}; }
        boolean nameShown(int i) { return names.get(i).isVisible(); }
        String tickTip(int i) { return tips.get(i) == null ? null : tips.get(i).getText(); }

        private double top() { return (knobLabel != null ? ROW : 0) + (zones.isEmpty() ? 0 : ROW); }

        /** Each mark's row of names across a width, -1 where its name has none (see THE NAMES' ROWS above). */
        private int[] rows(double w) {
            int n = marks.size();
            double[] left = new double[n], right = new double[n];
            for (int i = 0; i < n; i++) {
                double nw = names.get(i).prefWidth(-1);
                left[i] = Math.max(0, Math.min(w - nw, x(marks.get(i).at(), w) - nw / 2));
                right[i] = left[i] + nw;
            }
            int[] row = new int[n];
            java.util.Arrays.fill(row, -1);
            List<Integer> kept = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                kept.add(i);
                int[] laid = laidOut(kept, left, right);
                if (laid == null) kept.remove(kept.size() - 1);
                else row = laid;
            }
            return row;
        }

        /**
         * The kept names laid left to right (by their left edge, then the order given), each in the first row where it starts LINE_NAME_GAP past the
         * row's last name, which is then the row's rightmost; null when one finds no row in LINE_ROWS. Taken by their left edge, the rows this uses are
         * the fewest any laying could (the most names one point of the line meets), so a name is cut only where no laying keeps it.
         */
        private static int[] laidOut(List<Integer> kept, double[] left, double[] right) {
            List<Integer> order = new ArrayList<>(kept);
            order.sort((a, b) -> left[a] != left[b] ? Double.compare(left[a], left[b]) : Integer.compare(a, b));
            double[] end = new double[LINE_ROWS];
            java.util.Arrays.fill(end, -1e9);
            int[] row = new int[left.length];
            java.util.Arrays.fill(row, -1);
            for (int i : order) {
                int r = 0;
                while (r < LINE_ROWS && left[i] < end[r] + LINE_NAME_GAP) r++;
                if (r == LINE_ROWS) return null;
                end[r] = right[i];
                row[i] = r;
            }
            return row;
        }

        /** A tick's tooltip, Pieces' segment bar's way: installed with its text, its text set when it moves, taken off when there is none. */
        private static Tooltip tipped(Region on, Tooltip had, String text) {
            if (text == null) {
                if (had != null) Tooltip.uninstall(on, had);
                return null;
            }
            if (had == null) {
                had = new Tooltip(text);
                had.setShowDelay(javafx.util.Duration.millis(200));
                Tooltip.install(on, had);
            } else if (!text.equals(had.getText())) {
                had.setText(text);
            }
            return had;
        }

        @Override protected double computePrefHeight(double width) {
            double w = width > 0 ? width : getPrefWidth() > 0 ? getPrefWidth() : 400;
            int most = 0;
            for (int r : rows(w)) most = Math.max(most, r + 1);
            return top() + BAND + 8 + most * ROW + 2;
        }

        @Override protected double computeMinHeight(double width) { return computePrefHeight(width); }

        @Override protected void layoutChildren() {
            double w = getWidth(), top = top();
            if (band == null) return;
            band.resizeRelocate(x(min, w), top + 2, Math.max(0, x(max, w) - x(min, w)), BAND - 4);
            double bandTop = top, mid = top + BAND / 2;
            for (int i = 0; i < zones.size(); i++) {
                Zone z = zones.get(i);
                double a = x(z.from(), w), b = x(z.to(), w);
                zoneBars.get(i).resizeRelocate(a, bandTop, Math.max(0, b - a), BAND);
                Label n = zoneNames.get(i);
                double room = Math.max(0, b - a - 3);
                boolean fits = n.prefWidth(-1) <= room;
                if (n.isVisible() != fits) n.setVisible(fits);
                zoneTips.set(i, tipped(zoneBars.get(i), zoneTips.get(i), fits ? null : z.name()));
                n.resizeRelocate(a + 3, (knobLabel != null ? ROW : 0), room, ROW);
                n.setMaxWidth(room);
            }
            int[] row = rows(w);
            for (int i = 0; i < marks.size(); i++) {
                double tx = x(marks.get(i).at(), w);
                ticks.get(i).resizeRelocate(Math.round(tx) - 1, bandTop - 2, 2, BAND + 4);
                Label n = names.get(i);
                boolean shown = row[i] >= 0;
                if (n.isVisible() != shown) n.setVisible(shown);
                tips.set(i, tipped(ticks.get(i), tips.get(i), shown ? null : n.getText()));
                if (!shown) continue;
                double nw = n.prefWidth(-1);
                n.resizeRelocate(Math.max(0, Math.min(w - nw, tx - nw / 2)), bandTop + BAND + 3 + row[i] * ROW, nw, n.prefHeight(-1));
            }
            if (knobDot != null) {
                double kx = x(knob, w);
                knobDot.resizeRelocate(kx - KNOB / 2, mid - KNOB / 2, KNOB, KNOB);
                double nw = knobLabel.prefWidth(-1);
                knobLabel.resizeRelocate(Math.max(0, Math.min(w - nw, kx - nw / 2)), 0, nw, ROW);
            }
        }
    }

    /* =====================================================================
       WAGES, redrawn for the panel (UX23, mockup 4), top to bottom: who the floor reaches first; the floor as a knob on one line of the wages
       that judge it; what it pays for, one bar; the nations, smaller; the tie, three choices; and a line to the ladder, an old door until
       Education draws it. Every figure FloorView's.
       ===================================================================== */

    /** The three zones' names on the wage line, as the going-rate gauge named them. */
    static final String LINE_NEVER = "Below " + pct0(FloorView.NEVER_UNDER), LINE_GLUT = "Can bind in a labour surplus", LINE_ALWAYS = "Can bind even in a shortage";

    void wagesPage(VBox page) {
        LabourMarket market = ui.game.getLabourMarket();
        double floor = market.getMinimumWage();
        double want = staged("floor", floor);
        boolean moved = isStaged("floor");
        FloorView view = FloorView.of(ui.game, want);
        page.getChildren().add(Kept.scope("reach", () -> reachHead(market, view)));
        page.getChildren().add(Kept.scope("floor", () -> floorCard(market, floor, view, moved)));
        page.getChildren().add(Kept.scope("jobPays", () -> jobPaysCard(view)));
        page.getChildren().add(Kept.scope("average", () -> averageGaugeCard(view, moved)));
        page.getChildren().add(Kept.scope("tie", () -> tieCard(market, view)));
        HBox ladder = Kept.row(8, Kept.scope("icon", () -> iconSquare(Icons.EDUCATION, Palette.TEXT_MUTED, 20, 11)),
                words("Course costs and pay · Services › Education", Palette.SIZE_LABEL, Palette.TEXT_MUTED),
                Kept.scope("door", () -> link("After school ›", () -> ui.servicesScreen.open("Education", ServicesScreen.AFTER_SCHOOL))));
        ladder.setAlignment(Pos.CENTER_LEFT);
        page.getChildren().add(ladder);
    }

    /**
     * WHO THE FLOOR REACHES FIRST: the floor, its share of the going rate and who is paid up to PINNED_TOLERANCE above it, then who is paid past that
     * and up to NEAR_FLOOR above it (FloorView's, each named by its limit: FloorView.PAID_LIMIT, NEAR_LIMIT).
     */
    VBox reachHead(LabourMarket market, FloorView view) {
        FloorFigures f = floorFigures(view, false, market.getMinimumWage());
        boolean nobody = Math.round(view.paidTotal()) < 1;
        HBox tiles = statRow(
                Kept.scope("floor", () -> stat("MINIMUM WAGE", f.floor(), Palette.TEXT_HEAD, f.floorCaption())),
                Kept.scope("going", () -> stat("OF BASE PAY", f.going(), Palette.TEXT_HEAD, f.goingCaption())),
                Kept.scope("paid", () -> {
                    VBox cell = stat(PAID_TITLE, people(view.paidTotal()), nobody ? Palette.TEXT_MUTED : Palette.WARN, f.paidCaption());
                    ((Label) cell.getChildren().get(0)).setWrapText(true);   // the limit is the title, whole at any width
                    return cell;
                }));
        Label big = figure(people(view.nearTotal()), Palette.SIZE_LEAD, Palette.WARN);
        Label what = words(FloorView.NEAR_LIMIT, Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
        HBox said = Kept.row(Palette.GAP, big, what);
        said.setAlignment(Pos.BASELINE_LEFT);
        String share = FORMAT.pct(view.nearShare()) + " of filled jobs";
        Label how = muted("This group · " + share + "\n" + people(view.paidTotal()) + " " + FloorView.PAID_LIMIT);
        VBox text = Kept.column(2, said, how);
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox near = Kept.row(10, Kept.scope("icon", () -> iconSquare(Icons.POPULATION, Palette.WARN, 30, 16)), text);
        near.setAlignment(Pos.CENTER_LEFT);
        near.setStyle("-fx-padding: 8 12 8 12; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: "
                + Palette.EDGE + " " + Palette.EDGE + " " + Palette.EDGE + " " + Palette.WARN + "; -fx-border-width: 1 1 1 3;");
        return Kept.column(Palette.GAP, tiles, near);
    }

    /**
     * THE WAGE LINE: every wage that judges the floor on one scale, in today's money: one adult's cost, where the floor starts to bind
     * (NEVER_UNDER of the going rate), the unskilled wage, the going rate and the average, over three zones (the model's: never, in a glut,
     * always); the knob is the floor the month will strike (wageKnob()), from the staged dial while there is one. Nothing but FloorView's figures and
     * its two thresholds.
     */
    Line wageLine(FloorView view, boolean moved) {
        double binds = FloorView.NEVER_UNDER * view.goingRate(), always = FloorView.ALWAYS_OVER * view.goingRate();
        List<Line.Mark> marks = new ArrayList<>();
        marks.add(new Line.Mark(view.costSum(), Palette.TEXT_MUTED, "Expenses " + unitPrice(view.costSum())));
        marks.add(new Line.Mark(binds, Palette.WARN, "Market min. " + unitPrice(binds)));
        marks.add(new Line.Mark(view.unskilledWage(), Palette.GOOD, "Unskilled " + unitPrice(view.unskilledWage())));
        marks.add(new Line.Mark(view.goingRate(), Palette.ACCENT_LIGHT, "Base pay " + unitPrice(view.goingRate())));
        if (view.averageWage() > 0 && Double.isFinite(view.averageWage())) marks.add(new Line.Mark(view.averageWage(), Palette.PEOPLE, "Average " + unitPrice(view.averageWage())));
        double far = always;
        for (Line.Mark m : marks) far = Math.max(far, m.at());
        double top = far * LINE_ROOM;
        double knob = wageKnob(view, moved);
        Line line = Kept.of(Line.class, Line::new);
        line.getProperties().put("line", "floor");
        line.set(0, top, wageZones(view, top), marks, knob, wageKnobWords(view, moved), false, Double.NaN);
        return line;
    }

    /**
     * Where the wage line's knob stands (REV-WGB1): the floor the month will strike, never the dial's raw setting. While a floor is staged, the one the
     * month strikes from it (FloorView.held(): under the tie to the average wage, at most 70% of the average, so a dial at $40 or $60 on a $40 average
     * puts the knob at $28); else the one it strikes from the floor in force (heldNow()), which under the other ties is the floor in force.
     */
    static double wageKnob(FloorView view, boolean moved) {
        return moved ? view.held() : view.heldNow();
    }

    /** The knob's words on the wage line: its floor, dated "from next month" where the setting prints otherwise (REV-WGB1). */
    static String wageKnobWords(FloorView view, boolean moved) {
        double knob = wageKnob(view, moved), setting = moved ? view.staged() : view.floor();
        return "Minimum wage " + unitPrice(knob) + (datesDiffer(view, setting, knob) ? FROM_NEXT_MONTH : "");
    }

    /** The wage line's three zones, the model's thresholds on the going rate (never binds, binds in a glut, binds when hands are short), the last to `top`. */
    static List<Line.Zone> wageZones(FloorView view, double top) {
        double binds = FloorView.NEVER_UNDER * view.goingRate(), always = FloorView.ALWAYS_OVER * view.goingRate();
        return List.of(new Line.Zone(0, binds, Palette.CONTROL, LINE_NEVER), new Line.Zone(binds, always, Palette.HOVER, LINE_GLUT),
                new Line.Zone(always, top, Palette.WARN + "33", LINE_ALWAYS));
    }

    /** The name of the wage line's zone a figure in today's money stands in: FloorView's one boundary (zoneAt(); a floor at the going rate binds in a glut). */
    static String wageZone(FloorView view, double at) {
        return zoneName(view.zoneAt(at));
    }

    /** A zone's name on the wage line and the reach head; "" for none. */
    static String zoneName(FloorView.Zone zone) {
        if (zone == null) return "";
        return switch (zone) {
            case NEVER -> LINE_NEVER;
            case GLUT -> LINE_GLUT;
            case ALWAYS -> LINE_ALWAYS;
        };
    }

    /* ----- the floor's figures and their dates (WGB1, REV-WGB1) ----- */

    /** A date on a floor figure: the setting, and the floor the month strikes from it. */
    static final String SET = " set", FROM_NEXT_MONTH = " from next month";

    /** The title over the count (REV-WGB1: it said PAID THE FLOOR, and counts those paid under it): FloorView.PAID_LIMIT, as the sentence under the knob says it. */
    static final String PAID_TITLE = FloorView.PAID_LIMIT.toUpperCase(java.util.Locale.ROOT);

    /**
     * Whether a floor as set and the floor the month strikes from it read differently anywhere the page prints them (REV-WGB1): under the tie to the
     * average wage, after Apply and before the month strikes it, or a dial past 70% of the average. Their money, their shares of the going rate and of
     * the average wage as printed, or their zones. Even when two floors print the same money, they may fall on opposite sides of a zone boundary.
     * Then each figure names its date.
     */
    static boolean datesDiffer(FloorView view, double set, double next) {
        return !unitPrice(set).equals(unitPrice(next)) || view.zoneAt(set) != view.zoneAt(next)
                || !FORMAT.pct(view.overGoing(set)).equals(FORMAT.pct(view.overGoing(next))) || !pct0(view.overGoing(set)).equals(pct0(view.overGoing(next)))
                || !FORMAT.pct(view.overAverage(set)).equals(FORMAT.pct(view.overAverage(next)));
    }

    /**
     * The Wages page's floor figures as it prints them (REV-WGB1), each naming its date where the floor in force as set and the floor the month strikes
     * from it print differently: a $40 floor applied on a $40 average under the tie reads "$40 set" beside "$28 from next month". THE FLOOR, OF THE GOING
     * RATE and the count's tile (figure, caption), the head of AGAINST THE AVERAGE WAGE, the dial card's head, the knob's words and, under the tie, the
     * line on what the dial moves. Pure: PolicyBench.floorFigures() reads them.
     */
    record FloorFigures(String floor, String floorCaption, String going, String goingCaption, String paidCaption, String averageHead, String dialHead,
            String knob, String moves) { }

    /** ...for a view, whether a floor is staged, and the floor in force at founding prices (THE FLOOR's caption when no date is needed). */
    static FloorFigures floorFigures(FloorView view, boolean moved, double foundingFloor) {
        boolean dated = datesDiffer(view, view.floor(), view.heldNow());
        String set = dated ? SET : "";
        String floorCaption = "a month · " + (dated ? unitPrice(view.heldNow()) + FROM_NEXT_MONTH : unitPrice(foundingFloor) + " at founding prices");
        String goingCaption = dated ? FORMAT.pct(view.heldNowOverGoing()) + FROM_NEXT_MONTH + " · " + zoneName(view.heldNowZone()) : zoneName(view.floorZone());
        String paidCaption = Math.round(view.paidTotal()) < 1 ? "Unskilled wage " + unitPrice(view.unskilledWage())
                : unitPrice(view.paidUpTo()) + " a month or less · " + FORMAT.pct(view.paidShare()) + " of filled jobs";
        String averageHead = "MINIMUM / AVERAGE WAGE · " + FORMAT.pct(view.floorOverAverage())
                + (dated ? SET + " · " + FORMAT.pct(view.heldNowOverAverage()) + FROM_NEXT_MONTH : "");
        String dialHead = unitPrice(view.floor()) + " a month" + (dated ? SET + " · " + unitPrice(view.heldNow()) + FROM_NEXT_MONTH : "");
        String moves = datesDiffer(view, view.staged(), view.held())
                ? "Setting " + unitPrice(view.staged()) + " · " + unitPrice(view.held()) + FROM_NEXT_MONTH + " · "
                        + FORMAT.pct(view.stagedOverAverage()) + " of average pay"
                : "Minimum wage " + unitPrice(view.held()) + " · " + FORMAT.pct(view.stagedOverAverage()) + " of average pay";
        return new FloorFigures(unitPrice(view.floor()) + set, floorCaption, FORMAT.pct(view.floorOverGoing()) + set, goingCaption, paidCaption, averageHead,
                dialHead, wageKnobWords(view, moved), moves);
    }

    /** A sentence's first letter in capitals. */
    static String sentence(String words) {
        return words.isEmpty() ? words : Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    /**
     * Tick names kept apart: the ticks in the order of their worth, each name kept unless it would run into one already kept, since a gauge has one line
     * of names under it and a name is drawn centred under its tick. A tick whose name is cut is still drawn, and its tooltip says what the name did;
     * a tick off the scale is left out.
     */
    static List<Tick> apartNames(List<Tick> ticks, double scale) {
        List<Tick> out = new ArrayList<>();
        List<double[]> kept = new ArrayList<>();
        for (Tick t : ticks) {
            // A tick off the scale is not drawn, so it is not made either: a kept bar's parts and a new one's are then the same ones.
            if (!(t.at() >= 0 && t.at() <= scale)) continue;
            if (t.name() == null) {
                out.add(t);
                continue;
            }
            double half = t.name().length() * NAME_CHAR_PX / 2;
            double centre = Math.max(half, Math.min(GAUGE_PX - half, GAUGE_PX * t.at() / scale));
            boolean clear = true;
            for (double[] k : kept) clear &= Math.abs(centre - k[0]) >= half + k[1] + NAME_GAP_PX;
            if (clear) {
                kept.add(new double[] {centre, half});
                out.add(t);
            } else {
                out.add(new Tick(t.at(), t.colour(), t.width(), null, t.tip()));
            }
        }
        return out;
    }

    /** AGAINST THE AVERAGE WAGE: a bar from nothing to the larger of 1 and the floor's shares, the middle band of the world file's nations striped, the lowest, Canada and the highest on it, and the floor and the staged floor. */
    VBox averageGaugeCard(FloorView view, boolean moved) {
        double top = 1;
        if (Double.isFinite(view.floorOverAverage())) top = Math.max(top, view.floorOverAverage());
        if (moved && Double.isFinite(view.stagedOverAverage())) top = Math.max(top, view.stagedOverAverage());
        FloorView.Nation low = view.bandLow(), high = view.bandHigh();
        List<Segment> parts = new ArrayList<>();
        if (low != null) {
            parts.add(Segment.of(low.kaitz(), Palette.CONTROL));
            parts.add(new Segment(high.kaitz() - low.kaitz(), Palette.GOOD + "59", false, Palette.GOOD, null,
                    "Shaded range · " + pct0(low.kaitz()) + " to " + pct0(high.kaitz()) + " of average pay", null));
            parts.add(Segment.of(top - high.kaitz(), Palette.CONTROL));
        } else {
            parts.add(Segment.of(top, Palette.CONTROL));
        }
        List<Tick> ticks = new ArrayList<>();
        boolean dated = datesDiffer(view, view.floor(), view.heldNow()), stagedDated = datesDiffer(view, view.staged(), view.held());
        ticks.add(new Tick(view.floorOverAverage(), Palette.TEXT_HEAD, 3, FORMAT.pct(view.floorOverAverage()) + (dated ? SET : ""),
                "Minimum wage " + unitPrice(view.floor()) + " a month" + (dated ? SET : "") + " · " + FORMAT.pct(view.floorOverAverage()) + " of average pay "
                        + unitPrice(view.averageWage()) + (dated ? " · " + unitPrice(view.heldNow()) + FROM_NEXT_MONTH : "")));
        if (moved) ticks.add(new Tick(view.stagedOverAverage(), Palette.ACCENT, 3, FORMAT.pct(view.stagedOverAverage()),
                "Proposed minimum wage " + (stagedDated ? unitPrice(view.staged()) + SET + " · " + unitPrice(view.held()) + FROM_NEXT_MONTH : unitPrice(view.held()))
                        + " a month · " + FORMAT.pct(view.stagedOverAverage()) + " of average pay"));
        Set<String> shown = new HashSet<>();
        // The marked nations are named in the caption too, lowest first, so a name apartNames() cuts where it meets the floor's is never lost.
        List<String> marked = new ArrayList<>();
        for (FloorView.Nation n : new FloorView.Nation[] {view.lowestNation(), view.canada(), view.highestNation()}) {
            if (n == null || !shown.add(n.id())) continue;
            marked.add(n.name() + " " + pct0(n.kaitz()));
        }
        for (FloorView.Nation n : new FloorView.Nation[] {view.canada(), view.lowestNation(), view.highestNation()}) {
            if (n == null || !shown.remove(n.id())) continue;
            ticks.add(new Tick(n.kaitz(), Palette.TEXT_MUTED, 1, n.name() + " " + pct0(n.kaitz()),
                    n.name() + " · Minimum wage " + pct0(n.kaitz()) + " of average pay"));
        }
        VBox c = card(cardHead(Icons.POPULATION, Palette.PEOPLE, floorFigures(view, moved, 0).averageHead(), AVERAGE_INFO, null),
                segmentBar(parts, top, apartNames(ticks, top), 0, 10));
        if (low != null) {
            c.getChildren().add(Kept.scope("striped", () -> muted("OECD data · " + view.nationsInBand() + " of " + view.nations().size()
                    + " countries in the shaded range " + pct0(low.kaitz()) + "–" + pct0(high.kaitz())
                    + (marked.isEmpty() ? "" : "\n" + String.join(" · ", marked)))));
        }
        String reads = view.readsHighWords();
        if (reads != null) c.getChildren().add(Kept.scope("readsHigh", () -> muted(reads)));
        return c;
    }

    /** One tinted square and its words, for the key under a bar. */
    private static HBox keyOf(String colour, String words) {
        Label swatch = Kept.label("■");
        swatch.setStyle(Palette.words(Palette.SIZE_LABEL, colour));
        swatch.setMinWidth(Region.USE_PREF_SIZE);
        Label name = Kept.label(words);
        name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox key = Kept.row(Palette.GAP_TIGHT, swatch, name);
        key.setAlignment(Pos.CENTER_LEFT);
        return key;
    }


    /** WHAT A FULL-TIME MINIMUM JOB PAYS FOR: the take-home against one adult living alone, rent, food, fees and what is left in a bar, and how far it covers them. */
    VBox jobPaysCard(FloorView view) {
        double scale = Math.max(view.takeHome(), view.costSum());
        String[] names = {"Rent", "Purchases", "Fees"};
        double[] costs = {view.rent(), view.food(), view.fees()};
        String[] tones = {Palette.ACCENT_LIGHT, Palette.PEOPLE, Palette.BUSINESS};
        List<Segment> parts = new ArrayList<>();
        List<Node> key = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            String said = names[i] + " " + moneyFull(costs[i]);
            String tone = tones[i];
            parts.add(new Segment(costs[i], tone, false, null, null, sentence(said) + " a month", null));
            key.add(Kept.scope("key:" + names[i], () -> keyOf(tone, said)));
        }
        if (view.left() > 0) {
            String said = "Balance " + moneyFull(view.left());
            parts.add(new Segment(view.left(), Palette.GOOD, false, null, null, sentence(said) + " a month", null));
            key.add(Kept.scope("key:left", () -> keyOf(Palette.GOOD, said)));
        }
        // Short of the costs the take-home is a mark on the bar of them, instead of a part of it.
        List<Tick> ticks = view.left() < 0
                ? List.of(new Tick(view.takeHome(), Palette.TEXT_HEAD, 2, "Take-home pay", "Monthly take-home pay " + moneyFull(view.takeHome())))
                : List.of();
        double cover = view.cover();
        boolean shortfall = cover < 1;
        Label covered = figure("Coverage " + FORMAT.pct(cover), Palette.SIZE_LABEL + 1, Double.isNaN(cover) ? Palette.TEXT_MUTED : shortfall ? Palette.BAD : Palette.GOOD);
        Label why = words(view.costSum() > 0 ? COVER_WORDS : "No living costs recorded. Coverage defaults to 0%.", Palette.SIZE_LABEL, shortfall ? Palette.BAD_SOFT : Palette.TEXT_MUTED);
        HBox.setHgrow(why, Priority.ALWAYS);
        why.setMaxWidth(Double.MAX_VALUE);
        HBox cover0 = Kept.row(Palette.GAP, covered, why);
        cover0.setAlignment(Pos.TOP_LEFT);
        VBox pays = cardBody(cardHead(Icons.BANKNOTE, Palette.MONEY, "FULL-TIME MINIMUM WAGE", JOB_PAYS_INFO, null),
                words("Monthly take-home pay " + moneyFull(view.takeHome()) + " · Deductions " + share1(view.payslipShare())
                        + " · Living alone " + moneyFull(view.costSum()), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL),
                segmentBar(parts, scale, ticks, 0, 18),
                flowOf(12, 2, key.toArray(new Node[0])),
                cover0);
        // Under the line the card turns red (UX23): the floor job does not cover one adult living alone.
        pays.setStyle(cardStyle(shortfall ? Palette.BAD : Palette.EDGE));
        return pays;
    }

    /** A count of posts and its share of the posts filled: "33,744 · 95%". */
    static String countShare(double count, double share) {
        return people(count) + " · " + FORMAT.pct(share);
    }

    /** What the tie is called on its chip: the average wage's with the share choosing it holds. */
    static String tieName(LabourMarket.FloorTie tie, double share) {
        return switch (tie) {
            case PRICES -> "Prices";
            case AVERAGE_WAGE -> "Average wage · " + pct0(share);
            case NOTHING -> "Fixed amount";
        };
    }

    /** What a tie does, under its chip. */
    static String tieSays(LabourMarket.FloorTie tie) {
        return switch (tie) {
            case PRICES -> "Adjust for changes in living costs (default).";
            case AVERAGE_WAGE -> "Target a share of last month’s average pay.";
            case NOTHING -> "Inflation reduces purchasing power.";
        };
    }

    /** What choosing a tie does now, in words, before it is applied. */
    String enteringWords(LabourMarket market, FloorView view, LabourMarket.FloorTie tie) {
        return switch (tie) {
            case AVERAGE_WAGE -> {
                String s = "Target " + pct0(view.enteringShare()) + " of average pay"
                        + (view.averageWage() > 0 ? " · Average " + unitPrice(view.averageWage()) : " · Awaiting wage data");
                boolean above = view.floorOverAverage() > LabourMarket.MAX_TIE_SHARE;
                boolean below = view.floorOverAverage() < LabourMarket.MIN_TIE_SHARE;
                if (above || below) s += " · Current share " + FORMAT.pct(view.floorOverAverage());
                if (above && market.getMinimumWage() > market.getMinSettable()) s += ". Switching can lower the minimum wage.";
                if (below && market.getMinimumWage() < market.getMaxSettable()) s += ". Switching can raise the minimum wage.";
                yield s;
            }
            case NOTHING -> "Fixed monthly amount " + unitPrice(view.floor()) + " · Inflation reduces purchasing power.";
            case PRICES -> "Indexed to living costs · " + unitPrice(market.getMinimumWage()) + " at founding prices";
        };
    }

    /** TIE IT TO: the three ties as the currency page's regimes are chosen, the one in force marked and a choice staged under its own key until its Apply. */
    VBox tieCard(LabourMarket market, FloorView view) {
        LabourMarket.FloorTie[] all = LabourMarket.FloorTie.values();
        LabourMarket.FloorTie now = view.tie(), want = stagedChoice(FLOOR_TIE, now, all);
        double share = now == LabourMarket.FloorTie.AVERAGE_WAGE ? view.tieShare() : view.enteringShare();
        Node[] options = new Node[all.length];
        for (int i = 0; i < all.length; i++) {
            LabourMarket.FloorTie tie = all[i];
            VBox o = option(tieName(tie, share), tieSays(tie), tie == want, tie == now,
                    () -> choose(FLOOR_TIE, now, tie), tie == LabourMarket.FloorTie.NOTHING);
            options[i] = o;
        }
        VBox c = card(cardHead(Icons.POLICY, Palette.MONEY, "WAGE INDEXATION", TIE_INFO, null), Kept.column(Palette.GAP, options),
                words(want == now ? floorTieWords(market) : enteringWords(market, view, want), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        if (want != now) {
            double held = want == LabourMarket.FloorTie.AVERAGE_WAGE ? view.enteringShare() : view.tieShare();
            c.getChildren().add(Kept.scope("tieFoot", () -> tieFoot("Apply · " + tieName(want, held), () -> ui.game.setFloorTie(want, held))));
        }
        return c;
    }

    /** The foot of the tie's card: Apply, and "Leave it as it is", the one above the other since the card is narrow; either takes the staged tie out. */
    private VBox tieFoot(String label, Runnable apply) {
        Pieces.ActionButton go = actionButton(Icons.TICK, Palette.MONEY, ACTION_INLINE, new Press(Look.GO, label, null), () -> {
            apply.run();
            unstage(FLOOR_TIE);
            showPolicyMenu();
        });
        Pieces.ActionButton no = actionButton(Icons.CLOSE, Palette.TEXT_LABEL, ACTION_INLINE, new Press(Look.CHOOSE, "Leave it as it is", null), () -> {
            unstage(FLOOR_TIE);
            showPolicyMenu();
        });
        go.setMaxWidth(Double.MAX_VALUE);
        no.setMaxWidth(Double.MAX_VALUE);
        VBox bar = Kept.column(6, go, no);
        bar.setStyle("-fx-padding: 6 0 2 0;");
        return bar;
    }

    /** THE MINIMUM WAGE on its dial card: read in today's money, set in founding money (D6); the tie and who is paid up to PINNED_TOLERANCE above it (FloorView.holdsWords()), the preview of the floor's own move beside the dial. */
    VBox floorCard(LabourMarket market, double floor, FloorView view, boolean moved) {
        Denomination denomination = ui.game.getDenomination();
        double unit = denomination.getUnit();
        double min = market.getMinSettable() * unit, max = market.getMaxSettable() * unit;
        Ladder.Grid grid = Ladder.money(min, max, (max - min) / 200, denomination);
        DoubleFunction<String> today = v -> unitPrice(market.cashAt(v));
        Ladder ladder = ownLadder("floor", floor, grid, today).compact().stepReads(v -> today.apply(v) + " a month");
        double want = staged("floor", floor);
        String info = FLOOR_INFO + " " + floorTieWords(market) + ".\nMonthly wage at founding prices " + unitPrice(floor)
                + " · Adjustment " + String.format("%+.0f%%", market.getMinimumWageAdjustment() * 100)
                + " · Current amount " + unitPrice(market.cashMinimumWage()) + ". Each step covers 1/200 of the range.";
        List<Node> extras = new ArrayList<>();
        extras.add(Kept.scope("line", () -> wageLine(view, moved)));
        extras.add(Kept.scope("holds", () -> words(view.holdsWords(Money::unitPrice), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL)));
        if (view.tie() == LabourMarket.FloorTie.AVERAGE_WAGE) {
            extras.add(Kept.scope("moves", () -> muted(floorFigures(view, moved, floor).moves())));
        }
        return dialCard(new DialCard(Icons.STAFF, Palette.MONEY, "THE MINIMUM WAGE", info,
                floorFigures(view, moved, floor).dialHead(), floorTieWords(market),
                extras, ladder, want, floorEffects(), FLOOR_CAVEAT_SHORT, FLOOR_CAVEAT,
                applyFoot("floor", "Set minimum wage to " + unitPrice(market.cashAt(want)), () -> ui.game.setMinimumWage(want))),
                PANEL_DIAL, true);
    }

    /**
     * The floor's effects at any value of its thumb (pure: the probe reads them): the floor's own move only, each from FloorView at that value. Next month first
     * (WGB1, REV-WGB1): the floor as the month sets it when the tie to the average wage strikes another figure, the people paid under it today and what they
     * are paid next month, FloorView's one line on those whose wages rise past it or toward it on their own, those paid over it today whose wages fall to it;
     * then the payroll next month and in about a year, once wages have walked there.
     */
    DoubleFunction<List<Effect>> floorEffects() {
        return floorEffects(ui.game);
    }

    /** ...for any city (REV-WGB1: PolicyPreviewCheck reads the rows on its own fixtures, through PolicyBench.floorRows()). Pure. */
    static DoubleFunction<List<Effect>> floorEffects(Game game) {
        double payroll = PolicyPreview.cityPayroll(game);
        return v -> {
            FloorView at = FloorView.of(game, v);
            boolean raised = !(at.floorNextThen() < at.floorNextNow());
            List<Effect> rows = new ArrayList<>();
            // REV-WGB1: the floors as the dial holds them (FloorView.held(), heldNow()): under the tie a dial past 70% of the average reads 70% of it.
            rows.add(Effect.of("Minimum wage at current prices", at.heldNow(), at.held(), Money::unitPrice).delta(PolicyScreen::unitPriceMove));
            String tie = at.tieWords(Money::unitPrice);
            if (tie != null) rows.add(Effect.of(tie, 0, 0, x -> ""));
            // REV-WGB1: two settings the month strikes at the same floor (under the tie, a dial at $40 applied and $60 staged on a $40 average: $28 both)
            // move nobody's pay, so the card says unchanged rather than a count of 0 of those paid under it.
            boolean same = at.nextUnchanged();
            if (same) {
                rows.add(Effect.of("Pay below the minimum", 0, 0, x -> "unchanged")
                        .info("Both settings give the same minimum wage next month."));
            }
            if (!same) rows.add(Effect.of(raised ? "Below proposed minimum today" : "Workers paid less next month", 0, at.liftedNext(),
                            x -> x > 0 ? people(x) + " · " + FORMAT.pct(at.ofFilled(x)) : "0")
                    .info(raised ? "Workers earning less today than next month’s proposed minimum wage. Some may reach it without a policy change."
                            : "Workers who would earn less next month under the proposed setting than under the current one."));
            if (!same) rows.add(Effect.of("Their average pay next month", at.liftedPayToday(), at.liftedPayNext(), Money::unitPrice)
                    .delta(PolicyScreen::unitPriceMove).info("Average pay today and next month under the proposal."));
            String anyway = at.anywayWords(Money::unitPrice);
            if (anyway != null && !same) rows.add(Effect.of(anyway, 0, 0, x -> ""));
            boolean falling = !same && Math.round(at.fallingNext()) >= 1;
            if (falling) {
                rows.add(Effect.of("Falling pay limited by the minimum", 0, at.fallingNext(), x -> x > 0 ? people(x) + " · " + FORMAT.pct(at.ofFilled(x)) : "0")
                        .info("These workers earn at least the proposed minimum today. Next month the higher minimum prevents a further pay cut."));
            }
            rows.add(Effect.of("Payroll next month", at.payrollNextNow(), at.payrollNextThen(), PolicyScreen::amount)
                    .delta(PolicyScreen::moneyMove).info("Total pay for current jobs next month under each setting."));
            rows.add(Effect.of("Monthly payroll in about a year", at.payrollNow(), at.payrollThen(), PolicyScreen::amount)
                    .delta(PolicyScreen::moneyMove).info("Estimated monthly payroll once wages reach their targets, at current employment."));
            rows.add(Effect.of("Pay above both minimums", 0, 0, x -> "unchanged")
                    .info("If pay next month exceeds both minimum wages, it is the same under either setting."));
            rows.add(Effect.of("Public payroll", payroll, PolicyPreview.cityPayrollAt(game, v), PolicyScreen::amount)
                    .delta(PolicyScreen::moneyMove).info("Monthly pay for education, healthcare and city-funded research jobs, adjusted for the change in target wages."));
            return rows;
        };
    }

    /* =====================================================================
       MONEY - the policy rate (its words and ladders; The dials draw it)

       THE DIAL IS THE PLAYER'S. The rule sits beside it saying what it would
       do and why, because a central bank is the most jargon-dense thing in
       this game and a number that moves without a reason on the screen is a
       number that punishes the player for not having read a textbook.

       Jerus picked this over an independent bank with a mandate: "the dial is
       yours, but the screen shows what a Taylor rule would do". Since 0.7.0
       the player can also hand the dial to the rule - the autopilot - and take
       it back.

       The page that drew them left with UX22: the policy rate, its rule, the
       target, how strict, the holdings and the advances are Bank > Central bank
       > The dials (CentralDials), and open(MONEY, "The policy rate") lands on
       it. What stays here is what The dials, the central bank's pages and the
       checks borrow: the ladders' steps and the words, the rate's (i), the
       rate line's marks, the effects of a staged move.
       ===================================================================== */


    /** One step of the target's ladder (0.7.4): half a point. */
    static final double TARGET_STEP = .005;

    /** One step of the holdings' ladder (0.7.6): ten points of the term paper, the chips' own spacing. */
    static final double HOLDINGS_STEP = .10;

    /** One step of the ceiling's ladder (0.7.6): a month of revenue, the unit the chips are in. */
    static final double CEILING_STEP = 1;

    /** A ceiling as the ladder reads it: "1 month", "6 months". */
    static String monthsWords(double months) {
        return String.format("%.0f month%s", months, Math.abs(months - 1) < 1e-9 ? "" : "s");
    }

    /** A target on the half-point grid, so a run of steps lands on 3% and not on 3.0000000000000004%. */
    static double halfPoint(double target) {
        return Math.round(target / TARGET_STEP) / (1 / TARGET_STEP);
    }

    /** P25, the dial's line, and P26 corrected (the spec's B16: the city's paper is priced from the higher of the dial and the bank's cost of funds, not "at the dial"). */
    String rateInfo() {
        DebtManager market = ui.game.getDebtManager();
        return "The one number under every other rate in the city. Raising it past "
                + "inflation supports the currency and makes every borrower pay more - that "
                + "is not a side effect, it is the same act. "
                + String.format("This is what the central bank pays on the bank's reserves, and so the "
                + "least anybody in the city lends for. The city's own paper is priced from "
                + "the higher of it and what the bank's own money costs it with its margin - the floor, %s now - "
                + "and up to %.0f points over that when it owes too much against its output and its taxes. The "
                + "Finances tab takes that apart.", pct2(market.floorRate()), 2 * DebtManager.maxSpreadPerMeasure() * 100);
    }

    /** P28's second half: the real differential - against the inflation people expect since 0.7.42 (the UI spec's B9). */
    static final String REAL_INFO = "The currency follows this one: a dial under the inflation people expect is a "
            + "real rate the world is paid to leave, and it pushes the currency down however high "
            + "the number on the dial is. The dial less the inflation people expect, against the world's rate less "
            + "its own inflation - the world's rate being the US's policy rate, the Federal Reserve's, where the city has the world file.";

    /** The dial's own real rate (0.7.45): REAL_INFO's first half, for the dial alone. */
    static final String REAL_DIAL_INFO = "The dial less the inflation people expect: what saving at the dial earns "
            + "in what money buys, and what borrowing at it really costs. Under nothing, prices pay the borrower and "
            + "charge the saver; it is the real rate the currency and the households answer to. Struck against what "
            + "people expect, not last year's prices, as every real rate here is.";


    /** One rate on the line, worked out without drawing it: where, its name and colour, dashed or not, and its tooltip. */
    record RateMark(double at, String name, String colour, boolean dashed, String tip) { }

    /**
     * THE RATE LINE's marks (pure: the probe reads them): inflation (amber
     * only past a point from the target, the old page's line), the target,
     * the dial, the rule, savers, the city, prime and the world - and, staged,
     * the dial, savers, the city and prime at the new dial.
     */
    List<RateMark> rateMarks(double rate, double want, boolean moved) {
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        Bank bank = ui.game.getBank();
        List<RateMark> out = new ArrayList<>();
        double target = market.getInflationTarget();
        Expectations e = ui.game.getExpectations();
        if (px.hasRate()) {
            double inflation = px.inflation();
            // Amber on what trust is judged on (0.7.45; the UI spec's D4): the year's rate smoothed, against
            // Expectations.TOLERANCE - the model's own line for "on target". The header keeps Jerus's 3 and 5 points.
            out.add(new RateMark(inflation, "inflation " + signedPct1(inflation),
                    offTarget(e, target) ? Palette.WARN : Palette.TEXT_LABEL, false,
                    "Inflation, year on year: " + signedPct1(inflation) + "; smoothed over a year, what trust in the bank"
                    + " is judged on: " + signedPct1(e.getSmoothedInflation())));
            double core = px.ruleInflation();   // what the rule reads, less food, energy and the city's fees (ASH2)
            out.add(new RateMark(market.advisedPolicyRate(core), "rule " + pct2(market.advisedPolicyRate(core)),
                    Palette.TEXT_LABEL, true, "What the rule would set at core inflation (less food, energy and the city's fees), "
                    + signedPct1(core) + (Math.abs(market.ruleRate(core) - market.advisedPolicyRate(core)) > 1e-9
                        ? " - it says " + pct2(market.ruleRate(core)) + ", and the dial stops there" : "")));
        }
        out.add(new RateMark(target, "target " + DebtManager.targetWords(target), Palette.TEXT_MUTED, true,
                market.getStrictness() == DebtManager.Strictness.STANDARD ? "The inflation target the rule aims at"
                        : "The inflation target: the rule " + market.aimWords()));
        // What people expect, and the rate the rule sets on target (0.7.45).
        out.add(new RateMark(e.getExpectedInflation(), "expected " + rate1(e.getExpectedInflation()), Palette.TEXT_LABEL, true,
                "What people expect inflation to be: " + rate1(e.getExpectedInflation()) + " a year"));
        out.add(new RateMark(market.neutralRate(), "neutral " + pct2(market.neutralRate()), Palette.TEXT_MUTED, true,
                "The neutral rate, the neutral real " + pct0(DebtManager.NEUTRAL_RATE - DebtManager.DEFAULT_INFLATION_TARGET)
                + " plus the target: " + pct2(market.neutralRate()) + " - what the rule sets on target at Standard"));
        out.add(new RateMark(rate, "dial " + pct2(rate), Palette.MONEY, false, "The policy rate: your dial"));
        out.add(new RateMark(bank.depositRate(), "savers " + ratePct(bank.depositRate()), Palette.PEOPLE, false,
                "What savers were paid last month"));
        out.add(new RateMark(market.getRate(), "city " + pct2(market.getRate()), Palette.TEXT_HEAD, false,
                "What the city itself borrows at: its short-end rate"));
        out.add(new RateMark(bank.prime(rate), "prime " + pct2(bank.prime(rate)), Palette.BUSINESS, false,
                "What a good credit pays the bank to borrow: prime"));
        out.add(new RateMark(market.worldRate(), worldName() + " " + pct2(market.worldRate()), Palette.TEXT_SPENT, false,
                hasUsRate() ? "The US's policy rate: the Federal Reserve's, the world's price of money" : "The world's own rate"));
        if (moved) {
            out.add(new RateMark(want, "dial → " + pct2(want), Palette.ACCENT, true, "The dial as staged"));
            out.add(new RateMark(bank.depositRateAt(want), "savers → " + ratePct(bank.depositRateAt(want)), Palette.ACCENT, true,
                    "What the bank would choose for its savers next month at the staged dial"));
            out.add(new RateMark(market.rateAtPolicy(want), "city → " + pct2(market.rateAtPolicy(want)), Palette.ACCENT, true,
                    "What the city would be quoted at the staged dial"));
            out.add(new RateMark(bank.prime(want), "prime → " + pct2(bank.prime(want)), Palette.ACCENT, true,
                    "Prime at the staged dial"));
        }
        return out;
    }

    /** P32. */
    static final String HAND_INFO = "Jerus's autopilot: the rule can hold the dial. Every month, before anything is "
            + "priced, the central bank sets the dial where the rule says. Setting a rate yourself takes it back, as "
            + "it would from any central bank the player owns.";
    /** P34: the dial card's caveat. */
    static final String REPRICE_INFO = "This does not reprice a single bond the city has already sold - every "
            + "coupon on the book was struck on the day it was issued. It changes "
            + "what the NEXT one costs, what every business and household is "
            + "charged, and what savers are paid, all from next month.";

    /** The spend factor to one place: the dial reaches it only through the savers' rate, a few tenths of a point at most, which a whole percent would round away. */
    static String spendPct(double v) { return String.format("%.1f%%", unsigned0(v * 100, 1)); }

    /** P29. */
    String spendInfo() {
        return String.format("Households spend %.0f%% of what they would at zero real interest on what is above a "
                + "basket a head. A deposit rate over inflation pays people to wait, and what they do not spend "
                + "is demand the shops do not see; one under it pays them to buy now. Only what "
                + "is above a basket a head moves, and never below %.0f%% or past %.0f%% of it. Savers earn %s "
                + "after the inflation they expect.", ui.game.spendFactor() * 100,
                HouseholdBalance.SPEND_FLOOR * 100, HouseholdBalance.SPEND_CEILING * 100,
                signedPct1(ui.game.realDepositRate()));
    }


    /** The policy rate's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> dialEffects(double rate) {
        DebtManager market = ui.game.getDebtManager();
        Bank bank = ui.game.getBank();
        return v -> List.of(
                Effect.of("The city borrows at", market.rateAtPolicy(rate), market.rateAtPolicy(v), Money::pct2)
                        .delta(Money::points).scale(Math.max(.01, market.rateAtPolicy(Math.max(v, rate)) * 1.1)),
                Effect.of("Savers are paid, next month", bank.depositRateAt(rate), bank.depositRateAt(v), Money::ratePct)
                        .delta(Money::points).info("What the bank would choose for its savers next month at this dial: "
                                + "the rate its funding asks for, moved a sixth of the way from what it paid last month."),
                Effect.of("Prime", bank.prime(rate), bank.prime(v), Money::pct2).delta(Money::points),
                Effect.of("Households spend, of what they would at zero", PolicyPreview.spendFactorAt(ui.game, rate),
                        PolicyPreview.spendFactorAt(ui.game, v), PolicyScreen::spendPct).info(spendInfo()));
    }


    /** A weight or a move in points as it is: "1.5", "1.375", "2" - one place would read 1.375 as 1.4. */
    static String plain(double v) { return java.math.BigDecimal.valueOf(v).stripTrailingZeros().toPlainString(); }

    /** ...as points: "1 point", "1.25 points". */
    static String pointsOf(double v) { return plain(v) + (v == 1 ? " point" : " points"); }

    /* ----- HOW STRICT (0.7.52): the dial beside the target - DebtManager's HOW STRICT ----- */

    /** HOW STRICT's (i): what each end does, from the model's own numbers. */
    static String strictInfo() {
        return String.format("How strictly the bank holds the target. Standard is the rule as it was before this dial. Strict "
                + "aims under the target and treats it as a ceiling, answering inflation over its aim harder; very strict "
                + "aims %s under, never under 0%%, and answers each point over it with %s of rate. Loose lets inflation "
                + "run in a band over the target, %s at very loose, and answers what is past it more gently, %s of "
                + "rate a point; under the target it cuts as Standard does. Trust is still "
                + "judged on the target itself, and the lean that spares it is measured against what holding the "
                + "target takes - so a looser bank loses trust as far as it falls short. It moves no price this "
                + "month, only what the rule says, and the dial with it while the rule holds the dial.",
                pointsOf(DebtManager.STRICTEST_AIM * 100), pointsOf(DebtManager.STRICTEST_WEIGHT),
                pointsOf(DebtManager.LOOSEST_BAND * 100), pointsOf(DebtManager.LOOSEST_WEIGHT));
    }

    /** The preview's words at a step (pure: the probe reads them): "Very strict: aims under 2.0%, at 1.0% · on target it sets 4.00% · at this inflation 5.10%". */
    static String strictWords(PolicyPreview.RuleAt r) {
        return r.step().words + ": " + r.aims() + " · on target it sets " + pct2(r.onTarget())
                + (Double.isNaN(r.advised()) ? "" : " · at this inflation " + pct2(r.advised()));
    }

    /** The step under a ladder's thumb. */
    static DebtManager.Strictness strictAt(double v) { return DebtManager.Strictness.at((int) Math.round(v)); }


    /** P35, both layers. */
    String holdingsInfo() {
        DebtManager market = ui.game.getDebtManager();
        return "Buying makes money and bends the long rates down; selling destroys it. " + String.format(
                "Buying creates the money that pays for it and takes the paper off the bank's "
                + "book, then off the households' once the bank has none left to sell; the long "
                + "end of the curve bends down in proportion - at %.0f%% the term premium is "
                + "gone, and holding more takes no more off it. The thirty-year rate is %.2f "
                + "points lower for what it holds now. Selling destroys the money again, and "
                + "sells to the bank. From the treasury it buys only to replace what it holds of "
                + "a maturing piece, par for par, on top of what the market is sold and at the "
                + "market's price, as the Fed rolls its own. What it holds past its dial is repaid "
                + "instead, and so is what last year's surplus pays off. %s %s (What the model does: it swaps "
                + "paper for money; it does not lend to the shops.)",
                CentralBank.FULL_COMPRESSION_SHARE * 100, market.compression(360) * 100,
                holdingsLaw(), holdingsPace());
    }

    /** The holdings' law in a sentence (CBK2): main's words while direct purchases are not allowed. */
    String holdingsLaw() {
        HoldingsRules rules = ui.game.getCentralBank().holdingsRules();
        if (!rules.directPurchasesAllowed()) return "It never lends the treasury new money that way: that is the advances' line.";
        return "Direct purchases are allowed, so it also takes " + pct0(rules.auctionShare()) + " of the face of each new "
                + "term issue at the auction's price, never past its dial - and trust falls as it lends the treasury that way.";
    }

    /** ...and the pace (CBK2): main's words at Auto. */
    String holdingsPace() {
        HoldingsRules rules = ui.game.getCentralBank().holdingsRules();
        String shrinks = rules.runoffOnly() ? " Over its dial it sells nothing; maturing paper runs off up to the pace." : "";
        if (rules.pace() == HoldingsRules.PACE_AUTO) return "The book moves a quarter of the way to the dial a month, from the next press." + shrinks;
        return "The book moves at most " + HoldingsRules.reading(HoldingsRules.Dial.PACE, rules.pace()) + ", from the next press." + shrinks;
    }

    /** How QE reaches prices, in one plain line on the holdings card (0.7.45; the UI spec's D20). */
    static final String QE_LINE = "Buys term paper only: it reaches prices through what people own and through the "
            + "currency, not through the shops.";

    /** THE CENTRAL BANK's holdings (R8): the share of the term paper it aims to hold, set at once; the thirty-year rate once the book has moved there (M9). */
    VBox holdingsCard(DebtManager market) {
        return holdingsCard(market, this::showPolicyMenu);
    }

    /** ...with what a dial's setting does once it has applied (CBK1): the card sets at once, as the rule's card on The dials does, so the Bank tab's central bank page draws it too. */
    VBox holdingsCard(DebtManager market, Runnable again) {
        CentralBank cb = ui.game.getCentralBank();
        int settings = (int) Math.round(CentralBank.MAX_QE_SHARE * 10) + 1;
        String[] shares = new String[settings];
        for (int i = 0; i < settings; i++) shares[i] = (i * 10) + "%";
        Node chips = chipStrip(shares, Math.round(cb.getTargetShare() * 100) + "%", Palette.SIZE_CAPTION, picked -> {
            cb.setTargetShare(Integer.parseInt(picked.replace("%", "")) / 100.0);
            again.run();
        });
        Ladder ladder = Ladder.dimensionless(0, CentralBank.MAX_QE_SHARE, HOLDINGS_STEP).readBy(PolicyScreen::pct0)
                .current(cb.getTargetShare())
                .appliesAtOnce(v -> { cb.setTargetShare(Math.round(v * 100) / 100.0); again.run(); });
        DoubleFunction<List<Effect>> effects = holdingsEffects();
        List<Node> extras = new ArrayList<>(List.of(words(QE_LINE, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL)));
        // What the next press's move costs the commercial bank (ASH3, Ashbourne finding 13): only when the dial moves some of its paper.
        Game.HoldingsPlan plan = ui.game.holdingsPlan();
        if (plan.movesTheBank()) {
            extras.add(Kept.scope("holdings bank", () -> words(holdingsBankWords(plan), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL)));
        }
        extras.add(chips);
        return dialCard(new DialCard(Icons.SAFE, Palette.MONEY, "THE CENTRAL BANK: ITS HOLDINGS", holdingsInfo(),
                pct0(cb.getTargetShare()) + " of the term paper",
                "holds " + money(cb.getPaperHeld()) + ", " + pct0(market.centralBankShareOfTerm()) + " of it · set at once",
                extras, ladder, cb.getTargetShare(),
                effects, null, null, null), 360, true);
    }

    /**
     * What the next press's move of the holdings dial does to the commercial bank, in a line (ASH3, Ashbourne finding 13): the paper it gives up
     * (or takes), the loss or gain booked on it against what its book carries it at, and its capital ratio before and after
     * (Game.bankGainOnHoldingsMove(), Game.bankRatioAfterHoldingsMove()).
     */
    String holdingsBankWords(Game.HoldingsPlan plan) {
        Game g = ui.game;
        double gain = g.bankGainOnHoldingsMove(plan);
        String shown = gain == 0 ? "no gain or loss"
                : (gain < 0 ? "a loss of " : "a gain of ") + money(Math.abs(gain));
        String tail = ", " + capitalFromTo(g.getBank().bindingRatio(), g.bankRatioAfterHoldingsMove(plan));
        return plan.centralBankBuys()
                ? "At the next press the commercial bank gives up " + plan.buyWords(money(plan.face())) + ": " + shown + " on what it carries" + tail
                : "At the next press the commercial bank takes " + plan.saleWords(money(plan.face())) + ": " + shown
                        + " against what that paper is carried at" + tail;
    }

    /** The commercial bank's capital ratio before and after a trade of the city's paper, in words: "its capital ratio from 14.1% to 12.3%" (ASH3; Bank.bindingRatio(), the one its tab shows). */
    static String capitalFromTo(double before, double after) {
        return "its capital ratio from " + capitalShown(before) + " to " + capitalShown(after);
    }

    /** One ratio of the bank's capital: "14.1%", and "nothing weighed" where there is no book to weigh. */
    private static String capitalShown(double ratio) {
        return ratio >= Double.MAX_VALUE ? "nothing weighed" : share1(ratio);
    }

    /** The holdings' effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> holdingsEffects() {
        DebtManager market = ui.game.getDebtManager();
        return v -> List.of(
                Effect.of("The thirty-year rate, once the book has moved", market.curveRate(360),
                        market.curveRateAtShare(360, v), Money::pct2).delta(Money::points));
    }

    /** P36. */
    static final String CEILING_INFO = String.format(
            "When the treasury runs dry the central bank advances the gap in money it "
            + "makes - printing - up to this many months of the treasury's revenue. Past "
            + "it, pensions, EI, health, the schools, wages and debts are still paid, and "
            + "everything else waits for cash and is owed as arrears. A higher ceiling "
            + "keeps the lights on longer and prints more doing it; the most is %.0f "
            + "months.", CentralBank.MAX_ADVANCES_CEILING);


    /** The ceiling's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> ceilingEffects() {
        CentralBank cb = ui.game.getCentralBank();
        return v -> List.of(
                Effect.of("The ceiling", cb.ceiling(), cb.ceilingAt(v), PolicyScreen::amount).delta(PolicyScreen::moneyMove));
    }

    /* ----------------------- THE ANCHOR AND THE CURRENCY'S LEVEL (0.7.45) -----------------------
       The UI spec's 2.2 item 2. Expectations, read: what people expect,
       how far they trust the bank and how that moved this month, whether the
       rate leans against a miss, and the level every money constant is
       struck at. Every figure a getter; the words pure, for the probe. The
       central bank's page (CentralBankScreen) draws them. */

    /** True when what trust is judged on - inflation smoothed over a year - is off the target by more than Expectations.TOLERANCE: the rate line's inflation tick and the rule's band go amber (the UI spec's D4). */
    static boolean offTarget(Expectations e, double target) { return Math.abs(e.missFrom(target)) > Expectations.TOLERANCE; }

    /** THE ANCHOR's (i): Expectations, in a player's words. */
    static final String ANCHOR_INFO = "What people expect prices to do decides what they do next. Wages are asked "
            + "for half on what people expect and half on what prices did; every fee, build cost and upkeep, the "
            + "price of land, the shelf's floor, the pension's wage base, the fare and the grants are struck each "
            + "month at the price level people expect. What they expect is a blend: your target, weighted by how far "
            + "they trust the bank, and inflation lately, weighted by the rest - and the rate pulls on it: a real rate "
            + "held above its neutral takes a little off over about a year, one held below adds a little. Trust is won slowly while inflation, "
            + "smoothed over a year, sits on the target, and lost while it misses - unless the policy rate leans "
            + "against the miss: set at the rule's advice, a miss costs no trust at all, whatever caused it. The lean "
            + "is measured against what holding the target takes - the Standard rule's advice, however strict the "
            + "bank - so a looser bank loses trust as far as it falls short.";


    /** The anchor's words, worked out without drawing them (pure: the probe reads them). */
    record AnchorWords(String figure, double trust, String trustWords, String move, String moveTone, String lean,
                       String judged, String struck) { }

    AnchorWords anchorWords() {
        Game g = ui.game;
        Expectations e = g.getExpectations();
        double target = g.getDebtManager().getInflationTarget();
        boolean based = g.getPriceIndex().isBased();
        double step = e.getCredibilityStep();
        String move;
        if (!based) move = "waiting: the basket is not fixed yet";
        else if (step > 0) move = "rising " + stepPts(step) + " a month";
        else if (step < 0) move = "falling " + stepPts(step) + " a month";
        else move = e.getCredibility() >= Expectations.KMAX - 1e-9 ? "at its most" : "steady this month";
        int level = CityNeeds.prices(g).level();
        String moveTone = step < 0 ? (level >= 2 ? Palette.BAD : Palette.WARN) : Palette.TEXT_LABEL;
        double miss = e.missFrom(target);
        String lean;
        if (!based) lean = "the target, until the basket is fixed";
        else if (!offTarget(e, target)) lean = "on target: trust builds";
        else if (e.getLean() >= .995) lean = "leaning against it";
        else if (e.getLean() > 0) lean = "leaning " + pct0(e.getLean()) + " of the way";
        else lean = notLeaningWords(g, miss);
        String judged = based
                ? String.format("What trust is judged on: inflation smoothed over a year, %s (%.1f pts %s the %s target)",
                        rate2(e.getSmoothedInflation()), Math.abs(miss) * 100, miss >= 0 ? "over" : "under",
                        DebtManager.targetWords(target))
                : "What trust is judged on: inflation smoothed over a year, once the basket is fixed - until then "
                  + "everyone expects the target";
        String struck = String.format("Money constants are struck at %s their founding figures this month"
                + " (%s expected next)", Formats.factor(e.getStruckLevel()), Formats.factor(e.getExpectedLevel()));
        return new AnchorWords(rate2(e.getExpectedInflation()) + " expected", e.getCredibility(),
                "trust " + trust(e.getCredibility()), move, moveTone, lean, judged, struck);
    }

    /**
     * Why the month's lean is nothing, on the model's own condition
     * (Expectations.takeMonth()): the lean counts only when the advice that
     * holds the target - the Standard rule's at any strictness since 0.7.52
     * (DebtManager.holdingRate()), which reads the year's rate, on the
     * smoothing rule's path while the rule holds the dial (ASH2-H,
     * DebtManager.holdingPath()) - points
     * against the smoothed miss, and then only as far as the dial stands past
     * neutral toward it.
     */
    static String notLeaningWords(Game g, double miss) {
        DebtManager market = g.getDebtManager();
        PriceIndex px = g.getPriceIndex();
        double target = market.getInflationTarget(), neutral = market.neutralRate();
        // The lean's own yardstick since 0.7.52: what holding the target takes - the Standard rule's advice, on the rule's path (ASH2-H).
        double rule = market.holdingPath(px.hasRate() ? px.ruleInflation() : target), dial = market.getPolicyRate();
        if (miss > 0 ? rule <= neutral : rule >= neutral) {
            return "no lean counted: " + (market.getStrictness() == DebtManager.Strictness.STANDARD ? "the rule" : "the Standard rule")
                    + " reads the year's rate, on the other side of the target";
        }
        if (miss > 0 ? dial <= neutral : dial >= neutral) {
            return miss > 0 ? "not leaning: the dial is not over neutral while inflation runs over the target"
                    : "not leaning: the dial is not under neutral while inflation runs under the target";
        }
        return "no lean counted yet: it is measured as the month runs";
    }

    /** A month's move in trust, in points, signed with a true minus: "+0.2 pts", "−0.91 pts" (two places under a twentieth of a point). */
    static String stepPts(double step) {
        double pts = step * 100;
        String s = Math.abs(pts) < .05 ? String.format("%.2f", Math.abs(pts)) : String.format("%.1f", Math.abs(pts));
        return (pts < 0 ? "−" : "+") + s + " pts";
    }

    /** A yearly rate to two places with a true minus: "2.15%", "−0.40%". */
    static String rate2(double rate) { return String.format("%.2f%%", unsigned0(rate * 100, 2)).replace('-', '−'); }

    /* =====================================================================
       MONEY - the currency (XR2, 2026-10-22)

       WHAT THE D$ IS HELD TO. Jerus, 2026-10-21 (the study's 3.6, his calls
       star 3 to 6 and 13): the city chooses how its D$ is held - Float, Lean
       against falls (the default, and what the city did before there were
       regimes), a Band, or a Peg - and what the dial aims at. The model is
       ForeignAccounts' THE REGIMES, DebtManager's WHAT THE AUTOPILOT AIMS AT
       and Game's WHAT THE D$ IS HELD TO; this page is its board (the study's
       board 2, docs/studies/exchange-rates/2-the-regime.html) and decides
       nothing of its own: every figure is a getter and every sentence is
       built from the model's constants, never typed.

       ONE DIFFERENCE FROM THE BOARD, decided after it (star 5): under a peg
       the dial is TIED, the US's rate plus a spread, so "the dial is still
       yours" became the spread to set, or with the autopilot aiming at the
       currency the rule's (DebtManager.tiedRate()); the policy rate page says
       so where its dial was.

       EVERY CHOICE IS STAGED and has an Apply of its own, on its own card
       (a dial that keeps its own Apply): the regime, the peg's steps, the
       band's centre, slope and width, who pays at the strong edge, what the
       dial aims at, the spread. Applying one leaves the others as they are;
       a page change throws them all away. The cards, in order: HOW THE D$ IS
       SET, THE PEG or THE BAND (whichever is in force; a short note when one
       is staged), WHO BUYS AT THE STRONG EDGE and WHAT THE DIAL AIMS AT side
       by side, THE DIAL UNDER A PEG beside BUY OR SELL THE D$. In the money
       blues: never a verdict's colour for a force, because a rate held away
       from where the float would put it is not good or bad news.
       ===================================================================== */

    /** The staged keys of the currency page: the regime, who pays at the strong edge and what the dial aims at by ordinal; the peg; the band's centre, slope and width; the spread over the anchor's rate under a peg; the money the peg is kept in (WN4b), by its index in the eight. */
    static final String XR_REGIME = "xr:regime", XR_PAYER = "xr:payer", XR_AIM = "xr:aim", XR_PEG = "xr:peg",
            XR_CENTRE = "xr:centre", XR_SLOPE = "xr:slope", XR_WIDTH = "xr:width", XR_SPREAD = "xr:spread",
            XR_ANCHOR = "xr:anchor", XR_MINT = "xr:mint";

    /** One step of the peg's chips: a hundredth of the peg, up to devalue and down to revalue. */
    static final double PEG_STEP = .01;

    /** One step of the mint price, D$ an ounce: a hundredth of it, up to devalue and down to revalue. */
    static final double MINT_STEP = .01;

    /** One step of the band's centre: a hundredth of it. */
    static final double CENTRE_STEP = .01;

    /** One step of the band's slope and of its width: half a point. */
    static final double SLOPE_STEP = .005, WIDTH_STEP = .005;

    /** One step of the spread over the US's rate: a quarter of a point. */
    static final double SPREAD_STEP = .0025;

    /** The months the currency page's charts show: five years. */
    static final int CURRENCY_CHART_MONTHS = 60;

    /** The most months of import cover the vault's chart draws: a year. A vault deeper than that is drawn at it, so a founder's 99 months does not flatten the months that matter. */
    static final double COVER_CHART_TOP = 12;

    /** The size of a deal the BUY OR SELL card weighs, a share of a year's output. */
    static final double DEAL_SHARE = .01;

    /** The city's sign, for the page's prose. */
    private String sym() { return Money.sign(); }

    /** An exchange rate in the city's money: "$1.411". */
    private String curRate(double rate) { return MoneyText.localRate(rate); }

    /** The moneys' units (CUR1): the model keeps every foreign figure in its money's founding unit, and this page shows them through this. */
    private MoneyReform mr() { return ui.game.getMoneyReform(); }

    /** An exchange rate, the city's money per founding US$, written in today's units. */
    private String curUsd(double localPerUsd) { return curRate(mr().shownLocalPerUsd(localPerUsd)); }

    /** ...the city's money per founding unit of the money k (its place in the eight, 0 the US$): a peg in its anchor's money. */
    private String curIn(int k, double localPerUnit) { return curRate(mr().shownLocalPer(ForeignAccounts.codeOf(k), localPerUnit)); }

    /** A sum of founding US$, written in today's units. */
    private String usdNow(double amount) { return usd(mr().shownUsd(amount)); }

    /** A history series of the city's money per founding US$ (the rate, the shadow), in today's units: every point times the US$'s unit (the series itself is kept as it was). */
    private double[] perUsdToday(double[] series) {
        double unit = mr().usdUnit();
        if (unit == 1) return series;
        double[] out = new double[series.length];
        for (int i = 0; i < out.length; i++) out[i] = series[i] * unit;
        return out;
    }

    /** The money the peg is kept in, staged or kept (WN4b): its index in the eight, the US$ (0) by default. A staged index that is no money with a rate falls back to the kept one. */
    private int stagedAnchor(ForeignAccounts fx) {
        int kept = fx.getPegAnchor();
        if (!isStaged(XR_ANCHOR)) return kept;
        int k = (int) Math.round(staged(XR_ANCHOR, kept));
        return k >= 0 && k < WorldMoneys.EIGHT.size() && (k == 0 || fx.hasRate(k)) ? k : kept;
    }

    /** A money's mark as the page shows it (WN4b): the US$'s as the page has always written it (Currency.FOREIGN_SYMBOL), the others' without the franc's trailing space: "€", "CHF" (pure). */
    static String anchorMark(int k) { return ForeignAccounts.markOf(k).trim(); }

    /** The float's rate today in the money k, D$ per unit of it: the rate over the money's US$ price (pure). The US$'s is the rate itself, to the bit. */
    private double rateIn(ForeignAccounts fx, int k) { return k == 0 ? fx.getRate() : fx.getRate() * fx.getMoneyUsd(k); }

    /** Whose rate the tied dial stands over (WN4b): "the US's" for a peg kept in the US$, else the money's own name: "the euro's" (pure). */
    static String tieOwner(ForeignAccounts fx) {
        if (fx.getRegime() == ForeignAccounts.Regime.GOLD) return "the US's";   // GD3: the gold's tie is the US$'s whatever money the peg was kept in
        int k = fx.getPegAnchor();
        return k == 0 ? "the US's" : ForeignAccounts.MONEY_NAME[k] + "'s";
    }

    /** ...and the rate of the aim's line, which holds a band as well as a peg: the peg's anchor's under a peg, the US's under a band (pure). */
    static String aimsOwner(ForeignAccounts fx) {
        return fx.getRegime() == ForeignAccounts.Regime.PEG ? tieOwner(fx) : "the US's";
    }

    /** Local money: "$2.4M", "−$725k". */
    private String curLocal(double thousands) { return money(thousands); }

    /** A gap of the shadow from its target in words: "8.5% weaker than the peg", "3.0% stronger than the centre", "level with the peg" (pure). */
    static String curGap(double gap, String target) {
        if (!(Math.abs(gap) >= .0005)) return "level with " + target;
        return share1(Math.abs(gap)) + (gap > 0 ? " weaker" : " stronger") + " than " + target;
    }

    /** A number of months of imports in words: "1 month", "3 months", "1.5 months" (pure). */
    static String curMonths(double months) {
        return plain(months) + (Math.abs(months - 1) < 1e-9 ? " month" : " months");
    }

    /** The choice staged under `key`, or the one in force: an enum staged by its ordinal. */
    private <E extends Enum<E>> E stagedChoice(String key, E now, E[] all) {
        if (!isStaged(key)) return now;
        int i = (int) Math.round(staged(key, now.ordinal()));
        return i >= 0 && i < all.length ? all[i] : now;
    }

    /** Stages a choice, or puts the staging back when it is the one in force; and draws the page again. */
    private <E extends Enum<E>> void choose(String key, E now, E pick) {
        if (pick == now) unstage(key); else stage(key, pick.ordinal());
        showPolicyMenu();
    }

    /** The regime staged, or the one in force. */
    ForeignAccounts.Regime stagedRegime(ForeignAccounts.Regime now) {
        return stagedChoice(XR_REGIME, now, ForeignAccounts.Regime.values());
    }

    /**
     * THE CURRENCY PAGE: the regime and what entering it does; the peg or the
     * band, whichever is in force (a note when one is staged and not yet); who
     * pays at the strong edge and what the dial aims at; and under a peg the
     * dial's tie, beside dealing in dollars.
     */
    void currencyPage(VBox page) {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        ForeignAccounts.Regime now = fx.getRegime(), want = stagedRegime(now);
        // Kept (KP6): every card is a scope of its own; the peg's and the band's are keyed by whether it is in force, since a note is another card.
        page.getChildren().add(Kept.scope("regime", () -> regimeCard(fx, now, want)));
        if (now == ForeignAccounts.Regime.PEG || want == ForeignAccounts.Regime.PEG) {
            page.getChildren().add(Kept.scope(now == ForeignAccounts.Regime.PEG ? "peg" : "pegNote", () -> pegCard(fx, now)));
        }
        if (now == ForeignAccounts.Regime.BAND || want == ForeignAccounts.Regime.BAND) {
            page.getChildren().add(Kept.scope(now == ForeignAccounts.Regime.BAND ? "band" : "bandNote", () -> bandCard(fx, now)));
        }
        // ...and the gold's (GD3): the card of the standard when it is in force, a note when it is only staged.
        if (now == ForeignAccounts.Regime.GOLD || want == ForeignAccounts.Regime.GOLD) {
            page.getChildren().add(Kept.scope(now == ForeignAccounts.Regime.GOLD ? "gold" : "goldNote", () -> goldCard(fx, now)));
        }
        page.getChildren().add(row(Kept.scope("payer", () -> payerCard(fx)), Kept.scope("aim", () -> aimCard(fx))));
        // ...the deal card's scope is keyed by whether a row holds it (a row sets its card's height, and a peg that breaks takes the row away).
        // Under gold the dial is tied to the US's rate too, unless the autopilot aims at inflation (DebtManager.isTied()): then the tied card has nothing to say.
        if (now == ForeignAccounts.Regime.PEG || (now == ForeignAccounts.Regime.GOLD && ui.game.getDebtManager().isTied())) {
            page.getChildren().add(row(Kept.scope("pegDial", () -> pegDialCard(fx)), Kept.scope("dealInRow", () -> dealCard(fx))));
        } else {
            page.getChildren().add(Kept.scope("deal", () -> dealCard(fx)));
        }
    }

    /* ----- the pieces the currency page is built from ----- */

    /** The chip of one choice: lit when it is the one staged or in force, a click picking it. */
    private Label choiceChip(String name, boolean lit, Runnable pick) {
        Label choice = Kept.label(name);
        choice.setMinWidth(Region.USE_PREF_SIZE);
        // A chosen chip has the money blue's edge, so the one picked is told from the rest at a glance.
        choice.setStyle("-fx-padding: 4 10 4 10; -fx-cursor: hand;"
                + (lit ? Palette.block(Palette.CONTROL, Palette.ACCENT) + Palette.strong(Palette.SIZE_CAPTION + 1, Palette.TEXT_HEAD)
                        : Palette.block(Palette.PANEL) + Palette.words(Palette.SIZE_CAPTION + 1, Palette.TEXT_LABEL)));
        Kept.give(choice.onMouseClickedProperty(), e -> pick.run());
        return choice;
    }

    /** One option of a choice: its chip (lit when it is the one staged or in force), "in force" beside it when it is, and what it does underneath. */
    private VBox option(String name, String says, boolean lit, boolean inForce, Runnable pick) {
        return option(name, says, lit, inForce, pick, true);
    }

    private VBox option(String name, String says, boolean lit, boolean inForce, Runnable pick, boolean visible) {
        Label choice = choiceChip(name, lit, pick);
        FlowPane head = flowOf(6, 4, choice);
        if (inForce) head.getChildren().add(Kept.scope("inForce", () -> chip("in force", Palette.MONEY)));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox col = Kept.column(6, head);
        if (visible) col.getChildren().add(words(says, Palette.SIZE_BODY, lit ? Palette.TEXT_BODY : Palette.TEXT_MUTED));
        else head.getChildren().add(infoButton(says, true));
        col.setMinWidth(0);
        return col;
    }

    /** One figure on a panel, as the rate line's cells are: its label (with an (i) when `info` is given), its figure and a line under it. */
    private static VBox fxCell(String label, String value, String line, String info) {
        return fxCell(label, value, line, info, Palette.TEXT_HEAD);
    }

    /** ...its figure in the colour given: a verdict's where the figure is one (the gold cover under the law's). */
    private static VBox fxCell(String label, String value, String line, String info, String tone) {
        Label l = Kept.label(label);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        l.setMinWidth(Region.USE_PREF_SIZE);
        HBox head = Kept.row(Palette.GAP_TIGHT, l);
        if (info != null) head.getChildren().add(Kept.scope("info", () -> infoButton(info, true)));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox c = Kept.column(2, head, figure(value, Palette.SIZE_HEADING + 2, tone), muted(line));
        c.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 6;");
        c.setMinWidth(0);
        return c;
    }

    /** A figure's − and + steps, staged under `key` against what it is now; `down` and `up` say what each does. */
    private HBox stepper(String key, double now, Ladder.Grid grid, String down, String up) {
        double want = staged(key, now);
        int drawn = ui.game.moneyEpoch();   // the steps are this draw's money (REV-CUR1 delta 4, 3)
        HBox row = Kept.row(6,
                stepChip("− " + down, () -> restage(key, now, want - grid.step(), grid, drawn), false),
                stepChip("+ " + up, () -> restage(key, now, want + grid.step(), grid, drawn), false));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A stepped value staged on the grid of its steps from what it is now, held between its limits, or put back when it is where it started. */
    private void restage(String key, double now, double to, Ladder.Grid grid, int epoch) {
        double next = snapped(Math.max(grid.min(), Math.min(grid.max(), to)), now, grid.step());
        if (moved(next, now, grid.step())) stage(key, next, epoch); else unstage(key);
        showPolicyMenu();
    }

    /** A step is a share of the live exchange quote, with a minimum of one step. */
    private Ladder.Grid quoteGrid(double quote, double share) {
        Denomination denomination = ui.game.getDenomination();
        double foundingStep = quote * denomination.getUnit() * share;
        return Ladder.money(foundingStep, Double.POSITIVE_INFINITY, foundingStep, denomination);
    }

    /**
     * The foot of a card of this page: Apply, and "Leave it as it is", once
     * any of its keys is staged - and only theirs go when it is pressed, so a
     * second card's staging survives the first one's Apply (applyFoot() drops
     * the whole set).
     */
    private List<Node> currencyFoot(String label, Runnable apply, String... keys) {
        return currencyFootThen(label, apply, this::showPolicyMenu, keys);
    }

    /** ...with what its buttons do once they have set or dropped what was staged (UX12): the central bank's page draws itself again, not Policy. */
    List<Node> currencyFootThen(String label, Runnable apply, Runnable again, String... keys) {
        boolean any = false;
        for (String k : keys) any |= isStaged(k);
        if (!any) return List.of();
        // Kept (KP6): the bar comes and goes, so it is a scope of its own, keyed by the keys it answers for.
        return Kept.scope("currencyFoot:" + String.join(",", keys), () -> {
            int epoch = ui.game.moneyEpoch();   // (REV-CUR1 delta 3, A)
            Pieces.ActionButton go = actionButton(Icons.TICK, Palette.MONEY, ACTION_INLINE,
                    new Press(Look.GO, label, null), () -> {
                        ui.game.inMoneyOf(Kept.pressedIn(epoch), () -> { if (stagedCurrent(keys)) apply.run(); });
                        for (String k : keys) unstage(k);
                        again.run();
                    });
            go.setMinWidth(240);
            // No month lands while it is held down, as Borrow's: a peg or a mint price is applied in the unit it was drawn in (REV-CUR1 delta 2, 5).
            if (Kept.isNew(go)) go.getProperties().put(UserInterface.HOLDS_CLOCK, true);
            Pieces.ActionButton no = actionButton(Icons.CLOSE, Palette.TEXT_LABEL, ACTION_INLINE,
                    new Press(Look.CHOOSE, "Leave it as it is", null), () -> {
                        for (String k : keys) unstage(k);
                        again.run();
                    });
            no.setMinWidth(170);
            HBox bar = Kept.row(8, go, no);
            bar.setAlignment(Pos.CENTER_LEFT);
            bar.setStyle("-fx-padding: 6 0 2 0;");
            return List.<Node>of(bar);
        });
    }

    /* ----- HOW THE D$ IS SET ----- */

    /** What each regime does, in a line (the board's own words). */
    static String regimeSays(ForeignAccounts.Regime r) {
        return switch (r) {
            case FLOAT -> "The market sets it. The vault does nothing.";
            case LEAN -> "The vault sells dollars against a fall: the city's way until now, and the default.";
            case BAND -> "Free inside a band you set. The vault holds its edges.";
            case PEG -> "Held at one rate. The vault pays what holding it takes.";
            case GOLD -> "So many to an ounce of gold: the rate held at the gold points, the vault's gold covering the money.";
        };
    }

    /** The regime card's (i): the four ways, and what history says of a peg. */
    String regimeInfo() {
        return "How the city holds its " + sym() + ". Float: the market sets it and the vault does nothing. Lean against falls is the "
                + "default and what the city did before there were regimes: the vault sells dollars against a fall (a "
                + "reserve defends a currency; it does not hold one down). Band: the rate floats inside a band you set - a "
                + "centre, the slope it crawls at and a width either side - and the vault holds its edges, selling the dollars "
                + "that holding the weak one takes and buying those that holding the strong one takes, as the Monetary Authority of "
                + "Singapore does (its band is thought to be about 2% either side). Peg: held at one rate, the vault paying "
                + "what holding it takes, until it cannot. A peg breaks when the vault would fall under " + curMonths(ForeignAccounts.VAULT_FLOOR)
                + " of imports, or by chance as the shadow rate - where the float would be - sits further from it. Gold: the " + sym()
                + " is so many to an ounce of gold, the mint price, and the vault holds the rate inside the gold points (" + share1(ForeignAccounts.GOLD_POINTS)
                + " either side of the mint's rate, the cost of shipping gold), selling its gold first when the rate is weak and taking gold in when it is strong. "
                + "The gold must cover " + pct0(ForeignAccounts.COVER_RATIO) + " of the money at the mint price, as the Federal Reserve Act asked of the notes: "
                + "the first sale that would leave it under that suspends the gold and the " + sym() + " floats, as sterling's did in 1931 and the US$'s in 1933 and 1971. History: "
                + "sterling in 1992 fell 10% against the mark in two weeks and 24% against the dollar in four months; the baht "
                + "in 1997 lost 55% in six and a half months; Argentina in 2002 about two thirds. Among 125 countries the "
                + "median peg lasted two years. Pegs at 2, 5 and 10 points of inflation over the US's last a median 7.4, 4.5 "
                + "and 2.9 years in the study's model, and break by 31%, 37% and 47%.";
    }

    /** What the regime in force means now, in a line (pure). */
    String regimeNow(ForeignAccounts fx) {
        return switch (fx.getRegime()) {
            case FLOAT -> "Floating: the " + sym() + " is where the market puts it, " + curUsd(fx.getRate()) + " per "
                    + Currency.FOREIGN_SYMBOL + ". The vault does nothing to hold it.";
            case LEAN -> "Leaning against falls: the float's rate, a fall damped by the vault's sales while it has "
                    + "dollars to sell.";
            case BAND -> "In a band of " + curUsd(fx.bandStrongEdge()) + " to " + curUsd(fx.bandWeakEdge()) + " per "
                    + Currency.FOREIGN_SYMBOL + ": free inside it, the vault holding its edges.";
            // The peg is in its anchor's money (WN4b); under a peg to another money than the US$ the D$ per US$ it holds this month follows.
            case PEG -> "Pegged at " + curIn(fx.getPegAnchor(), fx.getPegPerAnchor()) + " per " + anchorMark(fx.getPegAnchor())
                    + (fx.getPegAnchor() == 0 ? "" : ", " + curUsd(fx.getPegRate()) + " per " + Currency.FOREIGN_SYMBOL + " this month")
                    + ": the vault pays what holding it takes.";
            case GOLD -> "On gold at " + mintWords(fx.getMintPrice()) + " an ounce: the rate is held between " + curUsd(fx.goldStrongEdge()) + " and "
                    + curUsd(fx.goldWeakEdge()) + " per " + Currency.FOREIGN_SYMBOL + " (the gold points), the vault's gold covering the money.";
        };
    }

    /** What entering a regime does, today (pure): a peg pegs at the rate of the day, a band centres on it. */
    String regimeEntering(ForeignAccounts fx, ForeignAccounts.Regime r) {
        return switch (r) {
            case FLOAT -> "Floating: the vault stops selling dollars against a fall, and the " + sym() + " goes where the market takes it.";
            case LEAN -> "Leaning: the vault sells dollars against a fall again, as the city did before there were regimes.";
            case BAND -> "Entering the band centres it on today's rate, " + curUsd(fx.getRate()) + ", flat, "
                    + share1(ForeignAccounts.BAND_WIDTH) + " either side. Its centre, slope and width are yours to set "
                    + "once it is in force.";
            // ...in the money the peg is kept in, staged or kept (WN4b): the US$'s is today's text.
            case PEG -> "Entering the peg pegs the " + sym() + " at today's rate, " + curIn(stagedAnchor(fx), rateIn(fx, stagedAnchor(fx))) + " per "
                    + anchorMark(stagedAnchor(fx)) + ". The vault then pays what holding it takes, until paying would take it "
                    + "under " + curMonths(ForeignAccounts.VAULT_FLOOR) + " of imports.";
            case GOLD -> goldEntering(fx);
        };
    }

    /**
     * The warning under a peg or a band that is staged and not in force (XR5; Jerus, "Warn on a thin vault"): the vault's months against a gap of BREAK_GAP,
     * where doubt starts to break a peg (ForeignAccounts.monthsHoldingGap(), pure), when they are fewer than THIN_HOLD_MONTHS; or, before the city has
     * traded a month, that nothing yet says what holding the rate will cost. Null for any other regime, and for a vault that would last (pure). The
     * choice goes ahead either way: this is words, the Apply button is not touched.
     */
    String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want) { return thinVaultWords(fx, want, sym(), mr()); }

    /** ...with the city's money's mark handed in (pure: the harness reads it without a window). */
    static String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want, String sym) { return thinVaultWords(fx, want, sym, new MoneyReform()); }

    /** ...and the moneys' units (CUR1) the vault's dollars are shown in: one that has not reformed is the founding's, as before (pure). */
    static String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want, String sym, MoneyReform mr) {
        if (want != ForeignAccounts.Regime.PEG && want != ForeignAccounts.Regime.BAND) return null;
        String what = want == ForeignAccounts.Regime.PEG ? "a peg" : "a band";
        if (fx.getGdpTrailing() <= 0 || fx.monthlyImports() <= 0) {
            return "The city has not traded a month yet, so nothing says what holding the " + sym + " will cost. " + cap(what)
                    + " chosen now is held with the vault's " + usd(mr.shownUsd(fx.getReservesUsd())) + ", and the vault pays what holding it takes every month.";
        }
        double months = fx.monthsHoldingGap(ForeignAccounts.BREAK_GAP);
        if (!(months < ForeignAccounts.THIN_HOLD_MONTHS)) return null;
        String sits = "Held against the " + sym + " sitting " + pct0(ForeignAccounts.BREAK_GAP) + " weaker (where doubt starts to break a peg), ";
        String floor = "its floor (" + usd(mr.shownUsd(fx.vaultFloorUsd())) + ", " + curMonths(ForeignAccounts.VAULT_FLOOR) + " of imports)";
        return "A thin vault for " + what + ". " + sits + (months > 0
                // At the most: monthsHoldingGap() leaves out the thin cover's premium, which only adds pressure (CurrencyRegimeCheck 18: 26.8 projected, 20 held).
                ? "the vault's " + usd(mr.shownUsd(fx.getReservesUsd())) + " would reach " + floor + ": " + floorWords(months) + " at the most. It goes ahead if applied."
                : "the vault's " + usd(mr.shownUsd(fx.getReservesUsd())) + " is already at or under " + floor + ". It goes ahead if applied.");
    }

    /** A word with its first letter capital (pure). */
    private static String cap(String word) { return Character.toUpperCase(word.charAt(0)) + word.substring(1); }

    /** The chip row's Apply button: what pressing it does. */
    private String regimeApplies(ForeignAccounts fx, ForeignAccounts.Regime r) {
        return switch (r) {
            case FLOAT -> "Float the " + sym();
            case LEAN -> "Lean against falls";
            case BAND -> "Hold the " + sym() + " in a band around " + curUsd(fx.getRate());
            case PEG -> stagedAnchor(fx) == 0 ? "Peg the " + sym() + " at " + curUsd(fx.getRate())
                    : "Peg the " + sym() + " to " + ForeignAccounts.MONEY_NAME[stagedAnchor(fx)] + " at "
                    + curIn(stagedAnchor(fx), rateIn(fx, stagedAnchor(fx))) + " per " + anchorMark(stagedAnchor(fx));
            case GOLD -> "Put the " + sym() + " on gold at " + mintWords(goldPar(fx)) + " an ounce";
        };
    }

    /** The last peg that broke and how many have, in words; null before the first (pure). */
    String breakLine(ForeignAccounts fx) {
        if (fx.getBreaks() <= 0) return null;
        String times = fx.getBreaks() == 1 ? "A peg has broken once since founding" : "Pegs have broken " + fx.getBreaks()
                + " times since founding";
        // A break by the gold's cover (GD3) is the gold's, not a peg's: said so.
        String last = fx.getLastBreakCause() == ForeignAccounts.BreakCause.COVER ? ". The last, the gold's, gave way because " : ". The last gave way because ";
        return times + last + fx.getLastBreakCause().words + ": the " + sym() + " jumped "
                + share1(Math.abs(Math.expm1(fx.getLastBreakJump()))) + (fx.getLastBreakJump() >= 0 ? " weaker" : " stronger")
                + " that month; the float's rule had it at " + curUsd(fx.getLastBreakShadow()) + ".";
    }

    /**
     * HOW THE D$ IS SET: the four regimes as chips with a line each, the one in
     * force marked, a choice staged until Apply, and what entering it does.
     */
    VBox regimeCard(ForeignAccounts fx, ForeignAccounts.Regime now, ForeignAccounts.Regime want) {
        ForeignAccounts.Regime[] all = ForeignAccounts.Regime.values();
        Node[] cols = new Node[all.length];
        for (int i = 0; i < all.length; i++) {
            ForeignAccounts.Regime r = all[i];
            // Gold cannot be entered in a month it has no price (no world file, or no month played yet): the chip says why and does nothing (GD3).
            if (r == ForeignAccounts.Regime.GOLD && r != now && !goldPriced(fx)) {
                cols[i] = option(r.words, "Not now: gold has no price this month (the city needs the world's file, and a month played), so the mint "
                        + "has nothing to be struck against.", false, false, () -> { });
                continue;
            }
            cols[i] = option(r.words, regimeSays(r), r == want, r == now, () -> {
                dropForOther(now, r);
                choose(XR_REGIME, now, r);
            });
        }
        VBox c = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "HOW THE " + sym() + " IS SET", regimeInfo(),
                quiet("what each way does, before it is chosen")), row(cols));
        c.getChildren().add(line(want == now ? regimeNow(fx) : regimeEntering(fx, want), null));
        // A thin vault's warning (XR5): amber words under the line of what entering does, there only while a peg or a band is staged and not in force.
        String thin = want == now ? null : thinVaultWords(fx, want);
        if (thin != null) c.getChildren().add(Kept.scope("thinVault", () -> words(thin, Palette.SIZE_LABEL + 1, Palette.WARN)));
        String broke = breakLine(fx);
        if (broke != null && now != ForeignAccounts.Regime.PEG) c.getChildren().add(Kept.scope("broke", () -> muted(broke)));
        c.getChildren().addAll(regimeFoot(fx, now, want, this::showPolicyMenu));
        return c;
    }

    /** What a regime picked leaves nothing to apply to goes with the choice, here and on the central bank's page (UX12). */
    void dropForOther(ForeignAccounts.Regime now, ForeignAccounts.Regime r) {
        // A money staged for a peg the city is not entering (and is not in) has nothing to apply to (WN4b).
        if (now != ForeignAccounts.Regime.PEG && r != ForeignAccounts.Regime.PEG) unstage(XR_ANCHOR);
        // ...and so does a par staged for gold the city is not entering (GD3).
        if (now != ForeignAccounts.Regime.GOLD && r != ForeignAccounts.Regime.GOLD) unstage(XR_MINT);
    }

    /** The regime staged: its Apply and "Leave it as it is", or nothing while none is; the same on the central bank's page (UX12), which draws itself again. */
    List<Node> regimeFoot(ForeignAccounts fx, ForeignAccounts.Regime now, ForeignAccounts.Regime want, Runnable again) {
        // Out of a peg, the money staged for the next one goes with the regime's Apply or its "Leave it as it is" (WN4b); in one it is the peg card's own.
        // ...and the par staged for the gold it is entering (GD3); in the gold it is the gold card's own.
        String[] keys = now == ForeignAccounts.Regime.PEG || now == ForeignAccounts.Regime.GOLD ? new String[] {XR_REGIME}
                : new String[] {XR_REGIME, XR_ANCHOR, XR_MINT};
        return currencyFootThen(regimeApplies(fx, want), () -> {
            // The money staged for the peg it is entering is the one it is kept in (WN4b): set before the regime, so the peg is struck in it.
            if (want == ForeignAccounts.Regime.PEG && isStaged(XR_ANCHOR)) ui.game.setPegAnchor(WorldMoneys.EIGHT.get(stagedAnchor(fx)));
            double par = goldPar(fx);
            boolean otherPar = want == ForeignAccounts.Regime.GOLD && isStaged(XR_MINT);
            ui.game.setCurrencyRegime(want);
            // The gold is struck at the day's rate; a par other than the day's staged is struck after it (GD3: setMintPrice, which is refused outside Gold).
            if (otherPar && ui.game.getForeignAccounts().getRegime() == ForeignAccounts.Regime.GOLD) ui.game.setMintPrice(par);
            if (want == ForeignAccounts.Regime.GOLD) unstage(XR_AIM);   // entering gold sets the aim to defend it: a staged one is stale
            unstage(XR_MINT);
            // A peg or a band staged for the regime that just left has nothing to apply to.
            unstage(XR_PEG);
            unstage(XR_CENTRE);
            unstage(XR_SLOPE);
            unstage(XR_WIDTH);
            unstage(XR_ANCHOR);
        }, again, keys);
    }

    /* ----- THE PEG ----- */

    /** THE PEG's (i): what holds it, how it breaks, and what a devaluation is. */
    String pegInfo() {
        return "A peg holds the " + sym() + " at one rate: the vault pays the pressure on it, selling dollars when the shadow "
                + "sits weaker than the peg and taking them when it sits stronger. The shadow rate is where the float "
                + "would put the " + sym() + " - the month's balance is one of the things that moves it - and its gap from the "
                + "peg is the pressure on it. The peg breaks when the sale holding it takes would take the vault under "
                + curMonths(ForeignAccounts.VAULT_FLOOR) + " of imports, "
                + "or by doubt: " + share1(ForeignAccounts.BREAK_BASE) + " a month at no gap, rising with the shadow's gap "
                + "once it is past " + pct0(ForeignAccounts.BREAK_GAP) + " (" + share1(ForeignAccounts.hazard(2 * ForeignAccounts.BREAK_GAP))
                + " a month at a gap of " + pct0(2 * ForeignAccounts.BREAK_GAP) + "), and hot money leaves on that doubt "
                + "before it. When it breaks the " + sym() + " lands at the shadow rate plus " + pct0(ForeignAccounts.OVERSHOOT)
                + " of the gap again, past it on whichever side it was, floats from then on, and trust in the bank falls " + pct0(Expectations.PEG_BREAK_DENT)
                + " of the way to its least. A higher rate is a weaker " + sym() + ": raising the peg devalues, lowering it revalues, "
                + "and the rate follows at the next reprice." + pegAnchorInfo();
    }

    /** What a peg kept in another money than the US$ adds to THE PEG's (i) (WN4b); nothing for the US$, so its text is what it was (pure). */
    private String pegAnchorInfo() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        int k = fx.getPegAnchor();
        if (k == 0) return "";
        return " The peg is kept in " + ForeignAccounts.MONEY_NAME[k] + ": " + sym() + " per " + anchorMark(k) + ". It does not move as "
                + ForeignAccounts.MONEY_NAME[k] + " does against the " + Currency.FOREIGN_SYMBOL + ", so the " + sym() + " it holds against the "
                + Currency.FOREIGN_SYMBOL + " moves with " + ForeignAccounts.MONEY_NAME[k] + ", and the dial is tied to "
                + ForeignAccounts.MONEY_NAME[k] + "'s central bank's rate.";
    }

    /** The break sentence: what breaks a peg, this month's chance, and where the D$ would land (pure). */
    String pegBreakWords(ForeignAccounts fx) {
        return "A peg breaks when the vault falls under " + curMonths(ForeignAccounts.VAULT_FLOOR) + " of imports ("
                + usdNow(fx.vaultFloorUsd()) + "), or sooner by chance as the gap passes " + pct0(ForeignAccounts.BREAK_GAP)
                + ": this month's chance " + share1(fx.getLastHazard()) + ". If it broke today the " + sym() + " would land at about "
                + curUsd(fx.breakLanding()) + ": the shadow rate, and " + pct0(ForeignAccounts.OVERSHOOT)
                + " of the gap again.";
    }

    /** The vault's life at this pace, in words: "the floor in 8 months", "under its floor", "not falling" (pure). */
    static String floorWords(double months) {
        if (Double.isInfinite(months)) return "not falling";
        if (months <= 0) return "under its floor";
        if (months < 1) return "the floor in under a month";
        if (months >= 120) return "over 10 years to the floor";
        return String.format("the floor in %.0f month%s", months, Math.round(months) == 1 ? "" : "s");
    }

    /** The four figures under the peg: the shadow rate, what the vault did this month, the vault and its pace (pure of drawing). `held` is the rate the peg holds this month, D$ per US$ (WN4b: fx.getPegRate(), not the peg in its anchor's money). */
    private Node[] pegCells(ForeignAccounts fx, double held) {
        double gap = fx.currencyGap();
        VBox shadow = fxCell("THE SHADOW RATE", curUsd(fx.getShadowRate()),
                "where the float would be, " + curGap(gap, "the peg"),
                "The rate the float's rule puts the " + sym() + " at, run beside the peg every month. Its gap from the peg is the "
                        + "pressure on it: the vault pays to hold it, and past " + pct0(ForeignAccounts.BREAK_GAP)
                        + " doubt itself starts to break the peg.");
        double doubtUsd = fx.toUsd(ui.game.getCapitalFlows().getDoubtDeparted());
        VBox dealt;
        if (fx.getDefenceUsd() > 0) {
            dealt = Kept.scope("paid", () -> fxCell("THIS MONTH THE VAULT PAID", usdNow(fx.getDefenceUsd()), "to hold " + curUsd(held)
                    + (doubtUsd > 0 ? "; " + usdNow(doubtUsd) + " of hot money left on doubt, which weakens the shadow" : ""), null));
        } else if (fx.getEdgeBoughtUsd() > 0) {
            dealt = Kept.scope("bought", () -> fxCell("THIS MONTH THE VAULT BOUGHT", usdNow(fx.getEdgeBoughtUsd()), "at the peg, paid by "
                    + fx.getEdgeOwedPayer().words.toLowerCase() + " at the top of next month", null));
        } else {
            dealt = Kept.scope("dealt", () -> fxCell("THIS MONTH THE VAULT DEALT", "nothing", "the float's rule and the peg were in step", null));
        }
        VBox vault = fxCell("THE VAULT", coverMonths(fx.importCover()), "of imports (" + usdNow(fx.getReservesUsd()) + ")", null);
        VBox pace = fxCell("AT THIS PACE", floorWords(ui.game.getMonthsToFloor()),
                Double.isInfinite(ui.game.getMonthsToFloor()) ? "the vault is not falling: it sold nothing at the last reprice"
                        : "the floor is " + usdNow(fx.vaultFloorUsd()) + ", " + curMonths(ForeignAccounts.VAULT_FLOOR) + " of imports",
                null);
        return new Node[] {shadow, dealt, vault, pace};
    }

    /**
     * The money the peg is kept in (WN4b): a line saying whose it is ("PEGGED TO" under a peg, "TO BE PEGGED TO" while it is only chosen) and a chip for
     * each of the eight that has a rate this month, lit for the one staged (or kept), the one kept marked beside its chip - "in force" under a peg, "kept"
     * while it is the setting the next peg will use. A chip stages its money (XR_ANCHOR, the money's index), or puts the staging back on the kept one;
     * under a peg it also drops a staged step of the peg, the two never being staged together. Empty while only the US$ has a rate, as in a city with no
     * world file: there is nothing to choose between, and the card is as it was.
     */
    private List<Node> anchorPicker(ForeignAccounts fx, boolean inForce) {
        boolean choice = false;
        for (int k = 1; k < WorldMoneys.EIGHT.size(); k++) choice |= fx.hasRate(k);
        if (!choice) return List.of();
        int kept = fx.getPegAnchor(), want = stagedAnchor(fx);
        // Kept (KP6): a chip is a scope of its own per money, so a rate that appears or goes is one chip more or less and not a page rebuilt.
        return Kept.scope("anchors", () -> {
            FlowPane chips = Kept.flow(8, 6);
            for (int k = 0; k < WorldMoneys.EIGHT.size(); k++) {
                if (k != 0 && !fx.hasRate(k)) continue;
                int money = k;
                chips.getChildren().add(Kept.scope("anchor:" + money, () -> {
                    FlowPane one = flowOf(6, 4, choiceChip(anchorMark(money), money == want, () -> {
                        if (money == kept) unstage(XR_ANCHOR); else stage(XR_ANCHOR, money);
                        if (inForce) unstage(XR_PEG);
                        showPolicyMenu();
                    }));
                    if (money == kept) one.getChildren().add(Kept.scope("inForce", () -> chip(inForce ? "in force" : "kept", Palette.MONEY)));
                    one.setAlignment(Pos.CENTER_LEFT);
                    return one;
                }));
            }
            return List.<Node>of(words(inForce ? "PEGGED TO" : "TO BE PEGGED TO", Palette.SIZE_LABEL, Palette.TEXT_LABEL), chips);
        });
    }

    /**
     * THE PEG (when it is in force; a short note when it is only staged): the
     * peg with steps to devalue or revalue, the shadow rate, what the vault did
     * this month, its cover and its pace to the floor, how a peg breaks, the
     * last break, and the peg and the shadow beside the vault's cover.
     */
    VBox pegCard(ForeignAccounts fx, ForeignAccounts.Regime now) {
        if (now != ForeignAccounts.Regime.PEG) {
            // The money the peg will be kept in, staged or kept (WN4b): the US$'s is today's line, word for word.
            int to = stagedAnchor(fx);
            VBox note = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE PEG", pegInfo(), quiet("if chosen · not in force")));
            note.getChildren().addAll(anchorPicker(fx, false));
            note.getChildren().add(line("If chosen, the " + sym() + " is pegged at today's rate, " + curIn(to, rateIn(fx, to)) + " per "
                    + anchorMark(to) + ". This card then shows the peg with its steps, the shadow rate, "
                    + "what the vault pays to hold it, how long its dollars last and the chance the peg breaks.", null));
            // A money staged here is applied on its own, so it is never stranded when the regime is left as it is.
            note.getChildren().addAll(currencyFoot("Keep the peg in " + ForeignAccounts.MONEY_NAME[to],
                    () -> ui.game.setPegAnchor(WorldMoneys.EIGHT.get(to)), XR_ANCHOR));
            return note;
        }
        // The peg is in its anchor's money (WN4b): the figure and its steps are D$ per unit of it; the rate it holds against the US$ is the cells' (and the shadow's).
        int kept = fx.getPegAnchor(), to = stagedAnchor(fx);
        boolean reanchor = to != kept;
        double held = fx.getPegRate(), peg = fx.getPegPerAnchor(), want = staged(XR_PEG, peg);
        String per = kept == 0 ? "" : " per " + anchorMark(kept);
        HBox big;
        if (reanchor) {
            // A re-peg to another money staged: the steps wait, so the two are never staged together.
            big = Kept.row(8, figure(curIn(kept, want), Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                    words("per " + anchorMark(kept), Palette.SIZE_BODY, Palette.TEXT_LABEL));
        } else {
            big = Kept.row(8, figure(curIn(kept, want), Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                    words("per " + anchorMark(kept), Palette.SIZE_BODY, Palette.TEXT_LABEL),
                    // Kept (KP6): the steps come and go with a re-peg staged, so they are a scope of their own, and the cards under them keep their nodes.
                    Kept.scope("steps", () -> stepper(XR_PEG, peg, quoteGrid(peg, PEG_STEP), pct0(PEG_STEP) + " · revalue", pct0(PEG_STEP) + " · devalue")));
        }
        big.setAlignment(Pos.CENTER_LEFT);
        VBox c = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE PEG", pegInfo(),
                quiet("a higher rate is a weaker " + sym())));
        c.getChildren().addAll(anchorPicker(fx, true));
        c.getChildren().add(big);
        if (kept != 0) {
            c.getChildren().add(Kept.scope("today", () -> muted("Today " + curUsd(held) + " per " + Currency.FOREIGN_SYMBOL + ", "
                    + ForeignAccounts.MONEY_NAME[kept] + " at " + Currency.FOREIGN_SYMBOL + fxRate(mr().shownUsdPer(ForeignAccounts.codeOf(kept), fx.getMoneyUsd(kept))) + ": the " + sym()
                    + " moves against the " + Currency.FOREIGN_SYMBOL + " as " + ForeignAccounts.MONEY_NAME[kept] + " does.")));
        }
        double rePeg = to == 0 ? held : held * fx.getMoneyUsd(to);
        if (reanchor) {
            c.getChildren().add(Kept.scope("restaged", () -> muted("Staged: re-peg to " + ForeignAccounts.MONEY_NAME[to] + " at today's rate, "
                    + curIn(to, rePeg) + " per " + anchorMark(to) + "; the " + sym() + " stays at " + curUsd(held) + " per "
                    + Currency.FOREIGN_SYMBOL + " this month and follows " + ForeignAccounts.MONEY_NAME[to] + " from the next.")));
        } else if (isStaged(XR_PEG)) {
            c.getChildren().add(Kept.scope("staged", () -> muted("Staged: " + (want > peg ? "devalue" : "revalue") + " to " + curIn(kept, want) + per + " from "
                    + curIn(kept, peg) + per + ". The rate follows at the next reprice.")));
        }
        c.getChildren().add(row(pegCells(fx, held)));
        c.getChildren().add(line(pegBreakWords(fx), null));
        String broke = breakLine(fx);
        if (broke != null) c.getChildren().add(Kept.scope("broke", () -> muted(broke)));
        c.getChildren().add(Kept.scope("charts", this::pegCharts));
        if (reanchor) {
            c.getChildren().addAll(currencyFoot("Re-peg to " + ForeignAccounts.MONEY_NAME[to] + " at " + curIn(to, rePeg) + " per " + anchorMark(to),
                    () -> ui.game.setPegAnchor(WorldMoneys.EIGHT.get(to)), XR_ANCHOR, XR_PEG));
        } else {
            c.getChildren().addAll(currencyFoot((want > peg ? "Devalue" : "Revalue") + " the peg to " + curIn(kept, want) + per,
                    () -> ui.game.repeg(want), XR_PEG));
        }
        return c;
    }

    /** The last CURRENCY_CHART_MONTHS months of a History series (aligned to the months), from the index `from`. */
    private static double[] curTail(double[] all, int from) {
        return java.util.Arrays.copyOfRange(all, Math.min(from, all.length), all.length);
    }

    /** A flat line `n` months long: a level the chart draws across it. */
    private static double[] curFlat(int n, double level) {
        double[] out = new double[n];
        java.util.Arrays.fill(out, level);
        return out;
    }

    /** A small chart of the given lines over `months`, on the left axis given. */
    private TimeChart curChart(List<Integer> months, List<TimeChart.Line> lines, TimeChart.Axis axis, double width, double height) {
        // Kept (KP6): the chart is made once in its scope, told its data and its size at every draw.
        TimeChart chart = TimeChart.kept(TimeChart.keyOf("policy", lines), ui.historyScreen, null, null, false);
        chart.setData(months, lines, axis, null, false, false, null, List.of(), List.of(), List.of(),
                "no months recorded yet");
        chart.setSize(width, height);
        return chart;
    }

    /** One of the page's lines: History's series `key` over the last months, on the left axis, drawn in `colour`, read with `reads`. */
    private TimeChart.Line curLine(String key, String label, String colour, double[] values,
                                   java.util.function.DoubleFunction<String> reads) {
        return new TimeChart.Line(key, label, colour, 0, values, v -> v, reads, "");
    }

    /** Two small charts under a peg: the rate (the peg while it holds) beside the shadow, and the vault's cover with its floor marked. */
    Node pegCharts() {
        HistorySave h = ui.game.getHistorySave();
        if (h.months() < 2) return quiet("A line needs two months; come back next month.");
        int from = Math.max(0, h.months() - CURRENCY_CHART_MONTHS), n = h.months() - from;
        List<Integer> months = h.getMonth().subList(from, h.months());
        TimeChart rates = curChart(months, List.of(
                curLine("fxRate", "the rate", Palette.MONEY, perUsdToday(curTail(h.aligned("fxRate"), from)), v -> curRate(v)),
                curLine("fxShadow", "the shadow rate", Palette.MONEY_LIGHT, perUsdToday(curTail(h.aligned("fxShadow"), from)),
                        v -> curRate(v)).asDashed()), HistoryScreen.axisFor("rate"), 520, 150);
        // The cover as recorded can open at 99 months (a founder's vault with no imports to weigh it against): drawn at most at COVER_CHART_TOP.
        double[] covered = curTail(h.aligned("fxCover"), from);
        for (int i = 0; i < covered.length; i++) covered[i] = Math.min(covered[i], COVER_CHART_TOP);
        TimeChart cover = curChart(months, List.of(
                curLine("fxCover", "the vault's cover", Palette.MONEY, covered,
                        v -> v >= COVER_CHART_TOP ? "over " + curMonths(COVER_CHART_TOP) : coverMonths(v)),
                curLine("fxFloor", "the floor", Palette.TEXT_LABEL, curFlat(n, ForeignAccounts.VAULT_FLOOR),
                        v -> curMonths(v)).asDashed()),
                new TimeChart.Axis((v, step, top) -> String.format("%.0f", v), true), 520, 150);
        VBox left = Kept.column(4, words("THE RATE AND THE SHADOW · " + sym() + " per " + Currency.FOREIGN_SYMBOL,
                        Palette.SIZE_LABEL, Palette.TEXT_LABEL), rates,
                flowOf(14, 4, keySwatch(Palette.MONEY, "the rate (the peg, while it holds)"),
                        keySwatch(Palette.MONEY_LIGHT, "the shadow rate, dashed")));
        VBox right = Kept.column(4, words("THE VAULT'S COVER · months of imports, drawn at most to " + plain(COVER_CHART_TOP),
                        Palette.SIZE_LABEL, Palette.TEXT_LABEL), cover,
                flowOf(14, 4, keySwatch(Palette.MONEY, "the vault's cover"),
                        keySwatch(Palette.TEXT_LABEL, "the floor: " + curMonths(ForeignAccounts.VAULT_FLOOR) + ", dashed")));
        return flowOf(18, 10, left, right);
    }

    /* ----- THE BAND ----- */

    /** THE BAND's (i): the three settings, the two edges and what the vault does at each. */
    String bandInfo() {
        return "A band is a centre, the slope it crawls at a year and a width either side. The rate floats inside it as "
                + "the float's rule takes it; at the weak edge (the upper rate: a weaker " + sym() + ") the vault sells the dollars "
                + "that holding it there takes, at the strong edge it buys those that holding it there takes - the dollars paid "
                + "for by whoever you choose below. What it dealt at an edge still leans on the rate inside the band, fading "
                + "by half in about " + curMonths(ForeignAccounts.INTERVENTION_HALF_LIFE) + ". The centre can crawl at most " + share1(ForeignAccounts.MAX_BAND_SLOPE) + " a year and "
                + "the band can be at most " + share1(ForeignAccounts.MAX_BAND_WIDTH) + " either side. It opens at "
                + share1(ForeignAccounts.BAND_WIDTH) + " either side of the rate of the day. The vault holds the edges "
                + "only while it has dollars to sell: under " + curMonths(ForeignAccounts.VAULT_FLOOR) + " of imports the "
                + "hold gives way.";
    }

    /** What the band did this month in a line: the weak edge touched, the strong, or inside (pure). */
    String bandMonthWords(ForeignAccounts fx) {
        if (fx.getRate() > fx.bandWeakEdge() * (1 + 1e-9)) {
            return "This month the band gave way: the sale holding the weak edge takes would have taken the vault under "
                    + curMonths(ForeignAccounts.VAULT_FLOOR) + " of imports, so the rate stands where the float's rule puts it, "
                    + curUsd(fx.getRate()) + ", past the weak edge. The band is still the regime.";
        }
        if (fx.getDefenceUsd() > 0) {
            return "This month the rate touched the weak edge: the vault sold " + usdNow(fx.getDefenceUsd()) + " to hold it.";
        }
        if (fx.getEdgeBoughtUsd() > 0) {
            return "This month the rate touched the strong edge: the vault bought " + usdNow(fx.getEdgeBoughtUsd())
                    + " to hold it, paid by " + fx.getEdgeOwedPayer().words.toLowerCase() + " at the top of next month.";
        }
        if (fx.isHeld() && fx.getHoldFelt() != 0) {
            return "This month the rate stayed inside the band: nothing dealt, but what the vault dealt at an edge before still "
                    + "leans on it, fading by half in about " + curMonths(ForeignAccounts.INTERVENTION_HALF_LIFE) + ".";
        }
        return "This month the rate stayed inside the band: nothing dealt.";
    }

    /**
     * THE BAND (when it is in force; a short note when it is only staged): the
     * centre, slope and width with steps, the two edges, what the band did this
     * month, the shadow's gap from the centre, and the rate and the shadow over
     * the last five years with today's edges across them.
     */
    VBox bandCard(ForeignAccounts fx, ForeignAccounts.Regime now) {
        if (now != ForeignAccounts.Regime.BAND) {
            return card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE BAND", bandInfo(), quiet("if chosen · not in force")),
                    line("If chosen, the band centres on today's rate, " + curUsd(fx.getRate()) + ", flat, "
                            + share1(ForeignAccounts.BAND_WIDTH) + " either side. This card then shows its centre, slope "
                            + "and width with steps, the two edges and where the rate has been inside them.", null));
        }
        double centre = fx.getBandCentre(), slope = fx.getBandSlope(), width = fx.getBandWidth();
        double wc = staged(XR_CENTRE, centre), ws = staged(XR_SLOPE, slope), ww = staged(XR_WIDTH, width);
        VBox cCentre = fxCell("CENTRE", curUsd(wc), "per " + Currency.FOREIGN_SYMBOL + (isStaged(XR_CENTRE) ? " · staged" : ""), null);
        cCentre.getChildren().add(stepper(XR_CENTRE, centre, quoteGrid(centre, CENTRE_STEP),
                pct0(CENTRE_STEP), pct0(CENTRE_STEP)));
        VBox cSlope = fxCell("SLOPE", signedPct1(ws) + " a year", "the centre crawls" + (isStaged(XR_SLOPE) ? " · staged" : ""), null);
        cSlope.getChildren().add(stepper(XR_SLOPE, slope,
                Ladder.dimensionless(-ForeignAccounts.MAX_BAND_SLOPE, ForeignAccounts.MAX_BAND_SLOPE, SLOPE_STEP),
                pointsOf(SLOPE_STEP * 100), pointsOf(SLOPE_STEP * 100)));
        VBox cWidth = fxCell("WIDTH", "±" + share1(ww), "either side of the centre" + (isStaged(XR_WIDTH) ? " · staged" : ""), null);
        cWidth.getChildren().add(stepper(XR_WIDTH, width, Ladder.dimensionless(0, ForeignAccounts.MAX_BAND_WIDTH, WIDTH_STEP),
                pointsOf(WIDTH_STEP * 100), pointsOf(WIDTH_STEP * 100)));
        VBox weak = fxCell("THE WEAK EDGE", curUsd(fx.bandWeakEdge()), "the vault sells " + Currency.FOREIGN_SYMBOL + " here", null);
        VBox strong = fxCell("THE STRONG EDGE", curUsd(fx.bandStrongEdge()), "the vault buys " + Currency.FOREIGN_SYMBOL + " here", null);
        VBox c = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE BAND", bandInfo(), quiet("a higher rate is a weaker " + sym())),
                row(cCentre, cSlope, cWidth, weak, strong));
        if (isStaged(XR_CENTRE) || isStaged(XR_SLOPE) || isStaged(XR_WIDTH)) {
            c.getChildren().add(Kept.scope("staged", () -> muted("The edges above are the band now; the staged settings take hold at the next reprice.")));
        }
        c.getChildren().add(line(bandMonthWords(fx), null));
        c.getChildren().add(line("The shadow rate, where the float would be, " + curUsd(fx.getShadowRate()) + ", sits "
                + curGap(fx.currencyGap(), "the centre") + ".", null));
        c.getChildren().add(Kept.scope("chart", () -> bandChart(fx)));
        c.getChildren().addAll(currencyFoot("Set the band at " + curUsd(wc) + ", ±" + share1(ww) + ", " + signedPct1(ws) + " a year",
                () -> ui.game.setBand(wc, ws, ww), XR_CENTRE, XR_SLOPE, XR_WIDTH));
        return c;
    }

    /** The rate and the shadow over the last CURRENCY_CHART_MONTHS months with today's two edges drawn flat across them, labelled "the band as set now". */
    Node bandChart(ForeignAccounts fx) {
        HistorySave h = ui.game.getHistorySave();
        if (h.months() < 2) return quiet("A line needs two months; come back next month.");
        int from = Math.max(0, h.months() - CURRENCY_CHART_MONTHS), n = h.months() - from;
        List<Integer> months = h.getMonth().subList(from, h.months());
        TimeChart chart = curChart(months, List.of(
                curLine("fxRate", "the rate", Palette.MONEY, perUsdToday(curTail(h.aligned("fxRate"), from)), v -> curRate(v)),
                curLine("fxShadow", "the shadow rate", Palette.MONEY_LIGHT, perUsdToday(curTail(h.aligned("fxShadow"), from)),
                        v -> curRate(v)).asDashed(),
                curLine("bandWeak", "the weak edge now", Palette.TEXT_LABEL, curFlat(n, mr().shownLocalPerUsd(fx.bandWeakEdge())), v -> curRate(v)).asDashed(),
                curLine("bandStrong", "the strong edge now", Palette.TEXT_LABEL, curFlat(n, mr().shownLocalPerUsd(fx.bandStrongEdge())),
                        v -> curRate(v)).asDashed()), HistoryScreen.axisFor("rate"), 1000, 170);
        return Kept.column(4, words("THE RATE AND THE BAND · " + sym() + " per " + Currency.FOREIGN_SYMBOL + ", the last "
                        + Math.min(n, CURRENCY_CHART_MONTHS) + " months", Palette.SIZE_LABEL, Palette.TEXT_LABEL), chart,
                flowOf(14, 4, keySwatch(Palette.MONEY, "the rate"), keySwatch(Palette.MONEY_LIGHT, "the shadow rate, dashed"),
                        keySwatch(Palette.TEXT_LABEL, "the band as set now: the weak edge above, the strong below")));
    }

    /* ----- THE GOLD STANDARD ----- */

    /** Whether gold has a price this month, so the mint can be struck against it: the city has the world's file and has played a month (pure). */
    static boolean goldPriced(ForeignAccounts fx) {
        return fx.hasRate(ForeignAccounts.GOLD) && fx.getMoneyUsd(ForeignAccounts.GOLD) > 0;
    }

    /** A mint price in the currency's unit, with the precision used for exchange rates. */
    private String mintWords(double price) {
        return Double.isFinite(price) ? MoneyText.localRate(price) : "no price";
    }

    /** Gold's price this month, US$ an ounce, as Trade says it: "US$20.67 an ounce" (pure). */
    private String goldPriceWords(ForeignAccounts fx) {
        double price = fx.getMoneyUsd(ForeignAccounts.GOLD);
        return Double.isFinite(price) ? TradeScreen.goldPrice(mr().shownUsd(price), "ounce") : "no price";
    }

    /** The par gold would be struck at: the one staged, else the day's rate times gold's price, D$ an ounce; NaN where gold has no price (pure). */
    private double goldPar(ForeignAccounts fx) {
        return staged(XR_MINT, fx.mintAtToday());
    }

    /** What entering gold does today: strikes the mint at the par, and the rate that is against the US$ (pure). */
    String goldEntering(ForeignAccounts fx) {
        if (!goldPriced(fx)) return "Gold has no price this month, so it cannot be entered: the mint has nothing to be struck against.";
        double price = fx.getMoneyUsd(ForeignAccounts.GOLD), par = goldPar(fx);
        return "Entering gold strikes the mint at " + mintWords(par) + " an ounce: " + curUsd(par / price) + " per "
                + Currency.FOREIGN_SYMBOL + " at gold's " + goldPriceWords(fx) + ". The vault then holds the rate inside the gold points, "
                + share1(ForeignAccounts.GOLD_POINTS) + " either side, and the dial defends the gold." + (isStaged(XR_MINT) ? " The par is the one staged below." : "");
    }

    /** The gold cover in words: "45.3%", or that there is no money to cover (pure). */
    private static String coverShare(double cover) {
        return Double.isInfinite(cover) ? "no money to cover" : share1(cover);
    }

    /** How long the gold above the law's cover lasts at the last reprice's sales, in words (floorWords' style): "8 months" (to the law's cover), "under the law's cover", "not falling" (pure). */
    static String coverPace(double months) {
        if (Double.isInfinite(months)) return "not falling";
        if (months <= 0) return "under the law's cover";
        if (months < 1) return "under a month";
        if (months >= 120) return "over 10 years";
        return String.format("%.0f month%s", months, Math.round(months) == 1 ? "" : "s");
    }

    /** A US$ sum with a true minus: "US$1.2M", "−US$340k" (pure). */
    private static String signedUsd(double thousands) {
        String shown = money(Math.abs(thousands));
        return (thousands < 0 && !Money.isZero(shown) ? "−" : "") + marked(Currency.FOREIGN_SYMBOL, shown);
    }

    /** THE GOLD STANDARD's (i): the mint, the points, the cover and the break. */
    String goldInfo() {
        return "Under gold the " + sym() + " is so many to an ounce: the mint price. That strikes a rate against the US$, the mint price over gold's price "
                + "in US$, and the vault holds the rate inside the gold points, " + share1(ForeignAccounts.GOLD_POINTS) + " either side of it (the cost of "
                + "shipping gold between New York and London; an estimate, about half a percent). At the weak point it sells gold, before any other money; at the "
                + "strong point it takes gold in, the mint's free coinage, paid by the payer chosen below. The gold must cover " + pct0(ForeignAccounts.COVER_RATIO)
                + " of the money (M0) at the mint price, as the Federal Reserve Act asked of the notes: the first month a sale would leave it under that, "
                + "the gold is suspended and the " + sym() + " comes off it. Doubt can break it too: the peg's chance, scaled by how thin the cover is - none at "
                + "a full cover, the peg's own at the law's. A higher mint price is a devaluation, a lower one a revaluation; a higher rate is a weaker " + sym() + ".";
    }

    /** What the US$ did on one of the dates of its own gold history, and what each answer does to the city's money, in a paragraph (pure). */
    String goldEventWords(ForeignAccounts fx, ForeignAccounts.GoldEvent e) {
        String did = switch (e) {
            case LEFT_1933 -> "In April 1933 the United States took the dollar off gold, and it began to fall against it. ";
            case PAR_1934 -> "In February 1934 the dollar was fixed to gold again, at " + Currency.FOREIGN_SYMBOL + String.format("%.0f", GoldPrice.PAR_1934)
                    + " an ounce, " + pct0(GoldPrice.PAR_1900 / GoldPrice.PAR_1934) + " of the weight it had had. ";
            case WINDOW_1971 -> "In August 1971 the United States closed its gold window: it no longer paid gold out for dollars, and the dollar was no longer worth a weight of it. ";
            default -> "";
        };
        return did + "Stay on gold: the mint price stays where it is, the " + sym() + " keeps its weight of gold, and its rate against the dollar goes where the "
                + "dollar's price of gold takes it. Move the mint price with the dollar: the mint is struck again now at the rate it was first struck at, "
                + curUsd(fx.getMintRate()) + " per " + Currency.FOREIGN_SYMBOL + ", times gold's price, and kept there every month - a devaluation with the "
                + "dollar's. Leave gold: the " + sym() + " goes to Lean, the city's own way, and the gold stays in the vault at gold's price.";
    }

    /** The US$'s decision, when one of its dates has opened it: the event, a paragraph, and the three answers (GD3). */
    private VBox goldDecision(ForeignAccounts fx) {
        ForeignAccounts.GoldEvent e = fx.getGoldEvent();
        HBox answers = Kept.row(8);
        for (ForeignAccounts.GoldChoice choice : ForeignAccounts.GoldChoice.values()) {
            String icon = choice == ForeignAccounts.GoldChoice.LEAVE ? Icons.CLOSE : choice == ForeignAccounts.GoldChoice.FOLLOW ? Icons.EXCHANGE : Icons.TICK;
            answers.getChildren().add(Kept.scope("answer:" + choice.name(), () -> {
                Pieces.ActionButton go = actionButton(icon, Palette.MONEY, ACTION_INLINE, new Press(Look.CHOOSE, choice.words, null), () -> {
                    ui.game.answerGoldEvent(choice);
                    showPolicyMenu();
                });
                go.setMinWidth(260);
                return go;
            }));
        }
        VBox box = Kept.column(8, words("THE US$'S DECISION, AND YOURS", Palette.SIZE_LABEL, Palette.TEXT_LABEL),
                words(e.words, Palette.SIZE_HEADING, Palette.WARN), line(goldEventWords(fx, e), null),
                muted("Until it is answered the city stays at the mint price it has."), answers);
        box.setStyle("-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 6;");
        return box;
    }

    /**
     * THE GOLD STANDARD (when it is in force; a short note when it is only staged): the mint price with steps to re-strike it, the centre and the
     * gold points either side, gold's price; the cover against the law's, the gold free, what last month's sale leaves; whether the mint follows the
     * dollar; doubt's chance; and, when one of the US$'s dates has opened it, the decision.
     */
    VBox goldCard(ForeignAccounts fx, ForeignAccounts.Regime now) {
        if (now != ForeignAccounts.Regime.GOLD) return goldNote(fx);
        double mint = fx.getMintPrice(), want = staged(XR_MINT, mint);
        double m0 = ui.game.getGoldBase(), cover = ui.game.getGoldCover(), free = ui.game.getFreeGoldUsd();   // M0 as the cover reads it (FB14: the last sale retired)
        boolean under = cover < ForeignAccounts.COVER_RATIO;
        VBox cMint = fxCell("THE MINT PRICE", mintWords(want), "an ounce" + (isStaged(XR_MINT) ? " · staged" : ""), null);
        cMint.getChildren().add(stepper(XR_MINT, mint, quoteGrid(mint, MINT_STEP), pct0(MINT_STEP) + " · revalue", pct0(MINT_STEP) + " · devalue"));
        VBox cCentre = fxCell("THE CENTRE", curUsd(fx.goldCentre()), "per " + Currency.FOREIGN_SYMBOL + ": the mint price over gold's", null);
        VBox cWeak = fxCell("THE WEAK POINT", curUsd(fx.goldWeakEdge()), "the vault sells gold here", null);
        VBox cStrong = fxCell("THE STRONG POINT", curUsd(fx.goldStrongEdge()), "the vault buys gold here", null);
        VBox cPrice = fxCell("GOLD'S PRICE", goldPriceWords(fx), "this month", null);
        VBox cCover = fxCell("THE COVER", coverShare(cover), "the vault's gold at the mint price, " + curLocal(fx.goldAtMint()) + ", over M0, " + curLocal(m0)
                + "; the law asks " + pct0(ForeignAccounts.COVER_RATIO), null, under ? Palette.BAD : Palette.TEXT_HEAD);
        VBox cOunces = fxCell("THE VAULT'S GOLD", TradeScreen.ownMoney(ForeignAccounts.GOLD, fx.getHolding(ForeignAccounts.GOLD)),
                "worth " + usdNow(fx.getHoldingUsd(ForeignAccounts.GOLD)) + " at gold's price", null);
        VBox cFree = fxCell("FREE GOLD", signedUsd(mr().shownUsd(free)), curLocal(fx.toLocal(free)) + (free >= 0 ? ", free to leave the vault" : ", short of the law's cover"),
                null, free < 0 ? Palette.BAD : Palette.TEXT_HEAD);
        double months = ui.game.getMonthsToFloor();   // over M0 as FREE GOLD reads it (FB14: the M0 the reprice was handed is not saved)
        VBox cPace = fxCell("AT THIS PACE", coverPace(months), Double.isInfinite(months)
                ? "the gold is not falling: the vault sold none at the last reprice"
                : months <= 0 ? "last month's sale of " + usdNow(fx.getDefenceUsd()) + " leaves it there"
                : (cover > 1 ? "until the gold is gone (the sales retire M0 first, and the cover only rises), at last month's sale of " : "to the law's cover, at last month's sale of ") + usdNow(fx.getDefenceUsd()), null);
        VBox c = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE GOLD STANDARD", goldInfo(), quiet("a higher mint price is a weaker " + sym())));
        if (fx.getGoldEvent() != ForeignAccounts.GoldEvent.NONE) c.getChildren().add(Kept.scope("decision", () -> goldDecision(fx)));
        c.getChildren().add(row(cMint, cCentre, cWeak, cStrong, cPrice));
        if (isStaged(XR_MINT)) {
            c.getChildren().add(Kept.scope("staged", () -> muted("Staged: " + (want > mint ? "devalue" : "revalue") + " the mint price to " + mintWords(want)
                    + " an ounce from " + mintWords(mint) + ". The rate follows at the next reprice.")));
        }
        c.getChildren().add(row(cCover, cOunces, cFree, cPace));
        if (under) {
            c.getChildren().add(Kept.scope("under", () -> words("Under the law's " + pct0(ForeignAccounts.COVER_RATIO) + ": the first month gold leaves the vault, the "
                    + sym() + " comes off gold.", Palette.SIZE_LABEL + 1, Palette.BAD)));
        }
        c.getChildren().add(line(fx.isMintFollowing()
                ? "The mint follows the dollar: the " + sym() + " stays at " + fxRate(mr().shownLocalPerUsd(fx.getMintRate())) + " per " + Currency.FOREIGN_SYMBOL + " as gold's price moves."
                : "The mint price stays where it was struck: the centre moves with gold's price, " + curUsd(fx.goldCentre()) + " per " + Currency.FOREIGN_SYMBOL
                        + " now against " + curUsd(fx.getMintRate()) + " when it was struck.", null));
        c.getChildren().add(line("The shadow rate, where the float would be, " + curUsd(fx.getShadowRate()) + ", sits " + curGap(fx.currencyGap(), "the centre") + ".", null));
        c.getChildren().add(line("Doubt's chance of breaking the gold this month: " + share1(fx.getLastHazard()) + ". A full cover is never doubted; at the law's "
                + pct0(ForeignAccounts.COVER_RATIO) + " it is the peg's own chance.", null));
        c.getChildren().addAll(currencyFoot((want > mint ? "Devalue" : "Revalue") + " the mint price to " + mintWords(want),
                () -> ui.game.setMintPrice(want), XR_MINT));
        return c;
    }

    /** THE GOLD STANDARD while only staged: the par to strike, what the vault's gold would cover at it, and where to buy gold first. */
    private VBox goldNote(ForeignAccounts fx) {
        VBox note = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE GOLD STANDARD", goldInfo(), quiet("if chosen · not in force")));
        if (!goldPriced(fx)) {
            note.getChildren().add(line(goldEntering(fx), null));
            return note;
        }
        double price = fx.getMoneyUsd(ForeignAccounts.GOLD), day = fx.mintAtToday(), par = goldPar(fx), old = fx.getMintPrice();
        Ladder.Grid grid = quoteGrid(day, MINT_STEP);
        HBox big = Kept.row(8, figure(mintWords(par), Palette.SIZE_LEAD, Palette.TEXT_HEAD), words("an ounce", Palette.SIZE_BODY, Palette.TEXT_LABEL),
                Kept.scope("steps", () -> stepper(XR_MINT, day, grid, pct0(MINT_STEP) + " · revalue", pct0(MINT_STEP) + " · devalue")));
        big.setAlignment(Pos.CENTER_LEFT);
        note.getChildren().add(big);
        // A mint price kept from an earlier time on gold is the old par (Britain's 1925): a chip stages it.
        if (old > 0 && moved(old, day, grid.step())) {
            int drawn = ui.game.moneyEpoch();   // the old par as drawn (REV-CUR1 delta 4, 3)
            note.getChildren().add(Kept.scope("oldPar", () -> flowOf(6, 4, stepChip("the old par, " + mintWords(old), () -> {
                stage(XR_MINT, old, drawn);
                showPolicyMenu();
            }, false, Math.abs(par - old) < 1e-9))));
        }
        note.getChildren().add(line("If chosen, the " + sym() + " is put on gold at " + mintWords(par) + " an ounce: " + curUsd(par / price) + " per "
                + Currency.FOREIGN_SYMBOL + " at gold's " + goldPriceWords(fx) + (isStaged(XR_MINT) ? ", " + (par > day ? "a devaluation" : "a revaluation")
                + " from today's " + curUsd(fx.getRate()) + " per " + Currency.FOREIGN_SYMBOL : ", the " + sym() + " keeping its value")
                + ". The Apply button under HOW THE " + sym() + " IS SET strikes it.", null));
        double ounces = fx.getHolding(ForeignAccounts.GOLD), m0 = ui.game.getCentralBank().m0();
        // The cover at that par (Game.getGoldCoverAt(): goldCover() reads the mint price in force, which gold not yet entered has not got).
        double cover = ui.game.getGoldCoverAt(par);
        note.getChildren().add(line("The vault holds " + TradeScreen.ownMoney(ForeignAccounts.GOLD, ounces) + " of gold, " + usdNow(fx.getHoldingUsd(ForeignAccounts.GOLD))
                + " at gold's price. At " + mintWords(par) + " an ounce that covers " + coverShare(cover) + " of the money (M0, " + curLocal(m0) + "); the law asks "
                + pct0(ForeignAccounts.COVER_RATIO) + ".", null));
        if (cover < ForeignAccounts.COVER_RATIO) {
            note.getChildren().add(Kept.scope("buyFirst", () -> words("Under the law's " + pct0(ForeignAccounts.COVER_RATIO) + ": the first month gold leaves the vault, the "
                    + sym() + " comes off gold. Buy gold first on Trade › The reserves (the Gold chip).", Palette.SIZE_LABEL + 1, Palette.WARN)));
            note.getChildren().add(Kept.scope("buyDoor", () -> doorPill("Buy gold · Trade › The reserves", Icons.EXCHANGE, Palette.MONEY,
                    () -> ui.tradeScreen.open(TradeScreen.RESERVES, TradeScreen.EXCHANGE_CARD))));
        }
        return note;
    }

    /* ----- WHO BUYS AT THE STRONG EDGE ----- */

    /** Each payer's line, under its chip: what paying that way does (star 6's own words). */
    static String payerSays(ForeignAccounts.EdgePayer p) {
        return switch (p) {
            case CENTRAL_BANK -> "M0 rises, as the Swiss National Bank's did from 2011 to 2015.";
            case TREASURY -> "A reserve purchase: money that could have built something.";
        };
    }

    /** What the payer's Apply says: the chip's words, and that it buys at the strong edge. */
    static String payerApplies(ForeignAccounts.EdgePayer p) {
        return switch (p) {
            case CENTRAL_BANK -> "The central bank buys at the strong edge, in new money";
            case TREASURY -> "The treasury buys at the strong edge, out of its cash";
        };
    }

    /** WHO BUYS AT THE STRONG EDGE's (i). */
    static String payerInfo() {
        return "At a band's strong edge, or under a peg when the shadow rate sits stronger than the peg, the vault takes "
                + "the dollars that holding the rate needs at once; the local money for it is owed to its payer and settled at the top of the next "
                + "month. Paid by the central bank it is new money, so M0 rises and the city's money supply with it, as the "
                + "Swiss National Bank's did buying euros from 2011 to 2015. Paid by the treasury it comes out of its "
                + "cash, a reserve purchase like any other: money that could have built something. What the treasury "
                + "cannot pay the central bank does. It acts only under a band, a peg or gold (where the dollars bought are bought into gold).";
    }

    /** WHO BUYS AT THE STRONG EDGE (star 6): the two payers as chips, the default marked, what is owed now and what has been bought since founding. */
    VBox payerCard(ForeignAccounts fx) {
        ForeignAccounts.EdgePayer now = fx.getEdgePayer(), want = stagedChoice(XR_PAYER, now, ForeignAccounts.EdgePayer.values());
        VBox options = Kept.column(10);
        for (ForeignAccounts.EdgePayer p : ForeignAccounts.EdgePayer.values()) {
            options.getChildren().add(Kept.scope("option:" + p.name(),
                    () -> option(p.words, payerSays(p), p == want, p == now, () -> choose(XR_PAYER, now, p))));
        }
        VBox c = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "WHO BUYS AT THE STRONG EDGE", payerInfo(), null), options);
        ForeignAccounts.Regime regime = fx.getRegime();
        if (regime == ForeignAccounts.Regime.FLOAT || regime == ForeignAccounts.Regime.LEAN) {
            c.getChildren().add(Kept.scope("acts", () -> muted("It acts only under a band, a peg or gold: under "
                    + (regime == ForeignAccounts.Regime.FLOAT ? "a float" : "leaning against falls")
                    + " the vault buys nothing at an edge.")));
        }
        c.getChildren().add(cardLine(fx.getEdgeOwedLocal() > 0
                        ? "Owed now, by " + fx.getEdgeOwedPayer().words.toLowerCase() + ", paid at the top of next month"
                        : "Owed now, paid at the top of next month",
                fx.getEdgeOwedLocal() > 0 ? curLocal(fx.getEdgeOwedLocal()) : "nothing", null));
        c.getChildren().add(cardLine("Dollars bought at an edge since founding", usdNow(fx.getEdgeBoughtUsdLifetime()), null));
        c.getChildren().add(cardLine("...of it paid in new money by the central bank, since founding",
                curLocal(ui.game.getCentralBank().getDollarsBoughtLifetime()), null));
        c.getChildren().addAll(currencyFoot(payerApplies(want), () -> ui.game.setEdgePayer(want), XR_PAYER));
        return c;
    }

    /* ----- WHAT THE DIAL AIMS AT ----- */

    /** Each aim's line, from the model's constants (star 13). */
    String aimSays(DebtManager.Aim a) {
        return switch (a) {
            case INFLATION -> ui.game.getForeignAccounts().getRegime() == ForeignAccounts.Regime.GOLD
                    ? "The Taylor rule alone: the dial follows the inflation rule, not tied to the US's rate, and the gold is not defended."
                    : "The Taylor rule, as before: the Fed's and the ECB's way.";
            case CURRENCY -> "The dial holds " + (ui.game.getForeignAccounts().getRegime() == ForeignAccounts.Regime.GOLD ? "the gold points" : "the band or the peg") + ": " + aimsOwner(ui.game.getForeignAccounts()) + " rate, " + pct2(ui.game.getDebtManager().tieRate())
                    + ", plus " + pointsOf(DebtManager.CURRENCY_WEIGHT) + " for each 1% the " + sym() + " sits past its target.";
            case MIX -> "The inflation rule plus that: " + pointsOf(DebtManager.CURRENCY_WEIGHT)
                    + " for each 1% the " + sym() + " sits past its target.";
            case GOLD -> "Raises the dial over the US's rate as the cover falls: nothing at " + pct0(DebtManager.GOLD_DEFENCE_FROM) + ", "
                    + pointsOf(DebtManager.GOLD_DEFENCE * 100) + " at the law's " + pct0(ForeignAccounts.COVER_RATIO) + ".";
        };
    }

    /** WHAT THE DIAL AIMS AT's (i). */
    String aimInfo() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        // Under a peg the rate is the anchor's (WN4b); under a band, and for a peg to the US$, it is the US's, and the text is what it was.
        return "What the autopilot sets the dial to hold. Inflation: the rule as before, the way the Fed and the ECB aim "
                + "at inflation and let the currency float. The currency: the dial that holds the band or the peg, " + aimsOwner(fx) + " "
                + "rate plus " + pointsOf(DebtManager.CURRENCY_WEIGHT) + " for each 1% the " + sym() + "'s shadow rate sits past its "
                + "target (the peg, or the band's centre) - an open-economy Taylor rule, as small open economies run. A "
                + "mix: the inflation rule plus that. Under a peg the dial is tied to " + tieOwner(fx) + " rate whatever is chosen: "
                + "only the spread is the aim's. Under gold the dial is tied to the US's rate too, and the aim at the gold is the one that sets the spread by "
                + "the cover (" + pointsOf(DebtManager.GOLD_DEFENCE * 100) + " at the law's " + pct0(ForeignAccounts.COVER_RATIO) + ", nothing at "
                + pct0(DebtManager.GOLD_DEFENCE_FROM) + "); aiming at inflation instead leaves the dial to the rule and the gold undefended. "
                + "The aim acts only with the autopilot on; a float has no target for the "
                + "currency to aim at, so there the dial follows inflation whatever is chosen. " + usRateInfo();
    }

    /** Whether the city has the world file's policy rates (XR4), so the US's rate is the Federal Reserve's; false, and the US's rate is the world's own constant (pure). */
    boolean hasUsRate() { return ui.game.getPolicyRates() != null; }

    /** What the world's rate is called beside the dial: the US's where it is the Federal Reserve's, the world's where it is the constant (pure). */
    String worldsRate() { return hasUsRate() ? "the US's rate" : "the world's rate"; }

    /** ...and as a short word on the rate line: "US" or "world" (pure). */
    String worldName() { return hasUsRate() ? "US" : "world"; }

    /** What the US's rate is this month, in words (pure): the Federal Reserve's policy rate, this month's figure, or the world's own constant for a city with no world file. */
    String usRateInfo() {
        double us = ui.game.getDebtManager().worldRate();
        return hasUsRate()
                ? "The US's rate is the Federal Reserve's policy rate, this month's figure: " + pct2(us) + ". A city with no world file "
                  + "reads " + pct2(DebtManager.WORLD_BASE_RATE) + " instead."
                : "The US's rate here is a figure of the world's own, " + pct2(us) + ": this city has no world file, and without one "
                  + "the US has no rate of its own. With the file it is the Federal Reserve's policy rate, this month's figure.";
    }

    /** What each aim would set the dial to now, under the regime in force (pure): a rate; null for a rule that reads inflation before there is a year of prices to read. */
    String aimDialNow(DebtManager.Aim a, ForeignAccounts fx) {
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        double gap = fx.currencyGap();
        if (fx.getRegime() == ForeignAccounts.Regime.PEG) return pct2(market.tiedRate(gap));
        // Under gold (GD3) the dial in force is the tied one unless the rule aims at inflation: the gold's rate, the aim in force's spread; the inflation aim's is the rule's.
        if (fx.getRegime() == ForeignAccounts.Regime.GOLD && a != DebtManager.Aim.INFLATION) return pct2(market.goldRate(gap, ui.game.getGoldCover()));
        boolean aims = fx.getRegime() == ForeignAccounts.Regime.BAND;
        if (a == DebtManager.Aim.CURRENCY && aims) return pct2(market.currencyRate(gap));
        if (!px.hasRate()) return null;
        if (a == DebtManager.Aim.MIX && aims) return pct2(market.mixRate(px.ruleInflation(), gap));
        return pct2(market.advisedPolicyRate(px.ruleInflation()));
    }

    /** ...as a sentence: "It would set the dial to 3.10% now.", or that it has nothing to read yet. */
    String aimWouldSet(DebtManager.Aim a, ForeignAccounts fx) {
        String rate = aimDialNow(a, fx);
        return rate == null ? "It has nothing to read until there is a year of prices." : "It would set the dial to " + rate + " now.";
    }

    /**
     * WHAT THE DIAL AIMS AT (star 13): inflation, the currency or a mix as
     * chips, each with the dial it would set now under the regime in force;
     * that it acts only with the autopilot on, with a door to where that is
     * set; and under a float or a lean that there is nothing for the currency to
     * aim at.
     */
    VBox aimCard(ForeignAccounts fx) {
        DebtManager market = ui.game.getDebtManager();
        DebtManager.Aim now = market.getAim(), want = stagedChoice(XR_AIM, now, DebtManager.Aim.values());
        ForeignAccounts.Regime regime = fx.getRegime();
        // Under a band each aim sets its own dial, so each says what it would set now; under a float, a lean or a peg
        // one rule sets it whatever is chosen, and it is said once under the chips.
        boolean eachSets = regime == ForeignAccounts.Regime.BAND;
        VBox options = Kept.column(10);
        // Defend the gold is offered only while gold is in force or staged, or the aim is still it (GD3): it means nothing to any other regime.
        boolean goldOffered = regime == ForeignAccounts.Regime.GOLD || stagedRegime(regime) == ForeignAccounts.Regime.GOLD || now == DebtManager.Aim.GOLD;
        for (DebtManager.Aim a : DebtManager.Aim.values()) {
            if (a == DebtManager.Aim.GOLD && !goldOffered) continue;
            options.getChildren().add(Kept.scope("option:" + a.name(), () -> option(a.words, aimSays(a) + (eachSets ? " " + aimWouldSet(a, fx) : ""),
                    a == want, a == now, () -> choose(XR_AIM, now, a))));
        }
        VBox c = card(cardHead(Icons.POLICY, Palette.MONEY, "WHAT THE DIAL AIMS AT", aimInfo(), null), options);
        if (regime == ForeignAccounts.Regime.FLOAT || regime == ForeignAccounts.Regime.LEAN) {
            c.getChildren().add(Kept.scope("float", () -> muted("A float has no target for the currency to aim at: the dial follows inflation "
                    + "whatever is chosen. " + aimWouldSet(DebtManager.Aim.INFLATION, fx).replace("It would", "The rule would")
                    + " The aim waits for a band, a peg or gold.")));
        } else if (regime == ForeignAccounts.Regime.PEG) {
            c.getChildren().add(Kept.scope("peg", () -> muted("Under the peg the dial is tied to " + tieOwner(fx) + " rate whatever is chosen: "
                    + aimWouldSet(now, fx).replace("It would", "it would") + " The aim only decides who sets the spread, you or the rule.")));
        } else if (regime == ForeignAccounts.Regime.GOLD) {
            // Under gold the dial is tied to the US's rate too, unless the rule aims at inflation (GD3): then the rule's own, and the gold is not defended.
            c.getChildren().add(Kept.scope("gold", () -> muted(ui.game.getDebtManager().isTied()
                    ? "Under gold the dial is tied to the US's rate whatever is chosen but inflation: " + aimWouldSet(now, fx).replace("It would", "it would")
                            + " The aim decides who sets the spread: the gold's, from the cover; the currency's, from the gap; or yours, with the autopilot off."
                    : "Aiming at inflation under gold leaves the dial to the inflation rule, not tied to the US's rate, and the gold is not defended. "
                            + aimWouldSet(DebtManager.Aim.INFLATION, fx).replace("It would", "The rule would"))));
        }
        HBox hand = Kept.row(8, words(market.isAutopilot()
                        ? "The autopilot is on: the dial follows the aim."
                        : "The autopilot is off, so the dial is in your hand and the aim waits.",
                        Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL),
                doorPill("The autopilot · The dials, Bank", Icons.BANK, Palette.MONEY, () -> ui.bankScreen.openCentral(CentralBankScreen.DIALS, CentralDials.RATE)));
        hand.setAlignment(Pos.CENTER_LEFT);
        c.getChildren().add(hand);
        c.getChildren().addAll(currencyFoot(want == DebtManager.Aim.GOLD ? "The dial defends the gold" : "The dial aims at " + want.words.toLowerCase(),
                () -> market.setAim(want), XR_AIM));
        return c;
    }

    /* ----- THE DIAL UNDER A PEG ----- */

    /** THE DIAL UNDER A PEG's (i): the tie, the spread, and the trinity. */
    String pegDialInfo() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        String owner = tieOwner(fx);
        boolean gold = fx.getRegime() == ForeignAccounts.Regime.GOLD;
        // The anchor's rate (WN4b): a money other than the US$ has a rate only with the world file, its central bank's; the US$'s text is what it was.
        return "Under " + (gold ? "gold" : "a peg") + " the dial is tied to " + owner + " rate: the policy rate is " + owner + ", " + pct2(ui.game.getDebtManager().tieRate())
                + (!gold && fx.getPegAnchor() != 0 ? " this month (its central bank's)"
                        : hasUsRate() ? " this month (the Federal Reserve's)" : " (this city has no world file, so a figure of the world's own)")
                + ", plus a spread. The spread is yours to set - up against money "
                + "leaving, down against money arriving - or, with the autopilot aiming at the currency or a mix, the "
                + "rule's: " + plain(DebtManager.CURRENCY_WEIGHT) + " times the gap of the shadow rate from the " + (gold ? "centre" : "peg")
                + (gold ? ", or, aiming at the gold, the cover's: " + pointsOf(DebtManager.GOLD_DEFENCE * 100) + " at the law's " + pct0(ForeignAccounts.COVER_RATIO)
                        + ", nothing at " + pct0(DebtManager.GOLD_DEFENCE_FROM) + ". Aiming at inflation leaves the dial to the inflation rule, untied" : "")
                + ". Hong Kong's rate follows the US's by this working. A free dial, an open border and a fixed rate cannot all "
                + "hold at once: under " + (gold ? "gold" : "the peg") + " the city gives up the first.";
    }

    /** The tied dial in words: "2.50% = the US's 2.00% + the spread 0.50%" (the anchor's, "the euro's 2.00%", under a peg kept in another money; "the gold's spread" when the rule aims at the gold), or with the joiners "plus" and "less" (pure). */
    String tiedWords(double dial, double spread, String plus, String minus) {
        DebtManager market = ui.game.getDebtManager();
        boolean goldAim = ui.game.getForeignAccounts().getRegime() == ForeignAccounts.Regime.GOLD && market.isAutopilot() && market.getAim() == DebtManager.Aim.GOLD;
        return pct2(dial) + " = " + tieOwner(ui.game.getForeignAccounts()) + " " + pct2(market.tieRate()) + (spread < 0 ? minus : plus)
                + (goldAim ? "the gold's spread " : "the spread ") + pct2(Math.abs(spread));
    }

    /** The tied dial now: the peg's (DebtManager.tiedRate()), or the gold's from the cover (goldRate()) under gold (pure). */
    double tiedNow(DebtManager market, ForeignAccounts fx) {
        return fx.getRegime() == ForeignAccounts.Regime.GOLD ? market.goldRate(fx.currencyGap(), ui.game.getGoldCover()) : market.tiedRate(fx.currencyGap());
    }

    /**
     * THE DIAL UNDER A PEG (star 5; the board's "the dial is still yours" became
     * the tie): the dial as the US's rate plus the spread, the spread with
     * quarter-point steps - or the rule's, with the autopilot aiming at the
     * currency - and the trinity. Under gold (GD3) it is the same card with the
     * gold's words, the rule's spread being the cover's when the autopilot aims
     * at the gold.
     */
    VBox pegDialCard(ForeignAccounts fx) {
        DebtManager market = ui.game.getDebtManager();
        boolean gold = fx.getRegime() == ForeignAccounts.Regime.GOLD;
        double gap = fx.currencyGap(), tied = tiedNow(market, fx), cover = ui.game.getGoldCover();
        // The gold aim means nothing under a peg (DebtManager.tiedRate()): there the player's spread.
        boolean ruleHas = market.isAutopilot() && market.getAim() != DebtManager.Aim.INFLATION && (gold || market.getAim() != DebtManager.Aim.GOLD);
        double spread = ruleHas ? tied - market.tieRate() : market.getPegSpread();
        VBox c = card(cardHead(Icons.BANK, Palette.MONEY, gold ? "THE DIAL UNDER GOLD" : "THE DIAL UNDER A PEG", pegDialInfo(), null),
                words(tiedWords(tied, spread, " + ", " − "), Palette.SIZE_HEADING + 3, Palette.TEXT_HEAD));
        if (Math.abs(market.getPolicyRate() - tied) > 1e-9) {
            c.getChildren().add(Kept.scope("standing", () -> muted("The dial stands at " + pct2(market.getPolicyRate())
                    + " until the month turns, then goes to " + pct2(tied) + ".")));
        }
        if (ruleHas) {
            boolean goldAim = gold && market.getAim() == DebtManager.Aim.GOLD;
            c.getChildren().addAll(Kept.scope("ruleSets", () -> List.<Node>of(
                    line(goldAim
                            ? "The rule sets the spread from the cover: " + pointsOf(DebtManager.GOLD_DEFENCE * 100) + " at the law's " + pct0(ForeignAccounts.COVER_RATIO)
                                    + ", nothing at " + pct0(DebtManager.GOLD_DEFENCE_FROM) + "; the cover is " + coverShare(cover) + ", so " + points(spread) + "."
                            : "The rule sets the spread: " + plain(DebtManager.CURRENCY_WEIGHT) + " × the gap (the "
                                    + "shadow rate " + curGap(gap, gold ? "the centre" : "the peg") + ") = " + points(spread) + ".", null),
                    stepChip("the rule has it", () -> { }, true))));
        } else {
            c.getChildren().addAll(Kept.scope("spread", () -> {
                double want = staged(XR_SPREAD, spread);
                List<Node> out = new ArrayList<>();
                out.add(cardLine("The spread over " + tieOwner(fx) + " rate", points(want) + (isStaged(XR_SPREAD) ? " · staged" : ""), null));
                out.add(stepper(XR_SPREAD, spread, Ladder.dimensionless(DebtManager.MIN_POLICY_RATE - market.tieRate(),
                        DebtManager.MAX_POLICY_RATE - market.tieRate(), SPREAD_STEP),
                        pointsOf(SPREAD_STEP * 100), pointsOf(SPREAD_STEP * 100)));
                out.add(muted("Raise it against money leaving, lower it against money arriving."));
                out.addAll(currencyFoot("Set the spread to " + points(want), () -> market.setPegSpread(want), XR_SPREAD));
                return out;
            }));
        }
        c.getChildren().add(line("A free dial, an open border and a fixed rate cannot all hold at once: under " + (gold ? "gold" : "the peg") + " the "
                + "city gives up the first.", null));
        return c;
    }

    /* ----- BUY OR SELL THE D$ ----- */

    /** What a deal of DEAL_SHARE of a year's output would do to the rate, under the regime in force (pure). */
    String dealWords(ForeignAccounts fx) {
        double year = 12 * fx.getGdpTrailing(), deal = DEAL_SHARE * year, effect = fx.dealEffect(deal);
        if (!(effect > 0)) return "There is no year of output yet to weigh a deal against.";
        String size = "A deal of " + pct0(DEAL_SHARE) + " of a year's output, " + curLocal(deal) + " (" + usdNow(fx.toUsd(deal)) + "): ";
        String half = "half of that gone in " + plain(ForeignAccounts.INTERVENTION_HALF_LIFE) + " months";
        String sale = "a sale would make the " + sym() + " about " + share1(-Math.expm1(-effect)) + " dearer, " + half
                + "; a purchase about " + share1(Math.expm1(effect)) + " cheaper.";
        if (fx.getRegime() == ForeignAccounts.Regime.GOLD) {
            return size + "under gold the rate stays inside the gold points: " + sale + " Past a gold point the vault holds the rate, and a sale ships gold first.";
        }
        return fx.getRegime() == ForeignAccounts.Regime.PEG
                ? size + "under the peg it moves nothing: the rate is held, and a sale is more of the vault spent holding it. "
                        + "Floating, leaning or in a band, " + sale
                : size + sale;
    }

    /** BUY OR SELL THE D$'s (i). */
    String dealInfo() {
        return String.format("The treasury can sell dollars from the vault (the %s dearer) or buy them (cheaper). At the real "
                + "size a deal of 1%% of a year's output moves the float's rate by about %.0f%%, fading by half in %.0f "
                + "months. Under a peg it moves nothing - the rate is held - and a sale is more of the vault spent holding "
                + "it. The dealing itself is on Trade, in the reserves.",
                sym(), ForeignAccounts.INTERVENTION_IMPACT, ForeignAccounts.INTERVENTION_HALF_LIFE);
    }

    /** BUY OR SELL THE D$: what a deal of 1% of a year's output would do, and a door to Trade's reserves, where the dealing is. */
    VBox dealCard(ForeignAccounts fx) {
        return card(cardHead(Icons.EXCHANGE, Palette.MONEY, "BUY OR SELL THE " + sym(), dealInfo(), null),
                line(dealWords(fx), null),
                doorPill("Buy or sell " + Currency.FOREIGN_SYMBOL + " · Trade › The reserves", Icons.EXCHANGE, Palette.MONEY,
                        () -> ui.tradeScreen.open(TradeScreen.RESERVES, TradeScreen.EXCHANGE_CARD)));
    }

    /* =====================================================================
       MONEY - the currency reform

       THE BUTTON EXISTS BEFORE IT WORKS, and that is deliberate. Jerus asked
       for it to "unlock past a threshold" and be the player's decision, which
       is also how it works in life: a currency reform is an act with a date on
       it, not something that happens to you. Below the threshold the page is
       shown with the reason on it rather than hidden - a control that appears
       from nowhere after two hundred years is a control nobody finds.

       Can the money be reformed yet, and what would it look like? Locked, a
       bar of prices against the unlock (0.7.36); open, the factor's chips and
       six price tags before and after - the shelf, the rent, the floor, the
       cash, a US dollar and what one new one is worth - and Apply.
       ===================================================================== */

    /** P37. */
    String reformInfo() {
        return "A reform issues a new " + ui.game.getCurrency().name() + " worth a round number of old "
                + "ones and restates every price, wage, balance and debt in the city at the "
                + "same moment. Nobody gains and nobody loses: the same wage buys the same "
                + "bread. It is what France did in 1960 and Turkey in 2005, and it is the "
                + "only thing in this game that is purely a change of units.";
    }


    /** One price tag: what it is, today, and after the reform in the accent. */
    static VBox priceTag(String what, String before, String after) {
        VBox c = card(words(what, Palette.SIZE_LABEL, Palette.TEXT_LABEL),
                words(before, Palette.SIZE_BODY + 1, Palette.TEXT_MUTED),
                words("→ " + after, Palette.SIZE_HEADING + 1, Palette.ACCENT));
        c.setSpacing(4);
        return c;
    }

    /** What the city's money would be called after lopping by this factor. */
    static String afterName(Denomination unit, double factor, Currency money) {
        Denomination next = new Denomination();
        next.restore(unit.toSaveArray());
        next.lop(factor);
        return next.name(money);
    }

    /* =====================================================================
       PROMISES, redrawn for the panel (UX23, mockups 6 and 19)

       ONE PAGE, Policy > Promises, with a switch drawn one way whether chosen or not: BY WHOM and THE MONEY. By whom is one list of
       six rows - the hungry, the seniors, the out of work, the sectors, the sick, the students - WORST FIRST: each row its icon,
       how they are doing (the figure and its line, coloured by the level of the alarm that already names it: whom() reads the
       hub's own lines, CityNeeds.food, pensionerMonth, the jobless share, the borrowers shut out, the tuition no one can carry,
       the care and school needs), the dial or pair that keeps the promise named with its value, and what it cost last month
       (PromisesFlow's promise). A row opens its sub-page, today's page of that promise kept and made to fit the panel. Under the
       list, what a payslip loses, the premiums each a door to its dial. The money is PromisesFlow's flow, last month's books,
       drawn by ui.SankeyPane as a sector's and Trade's are, with the head it sums to and one line for the zeros it does not draw.
       Every figure is a getter's or PromisesFlow's; the screen sums nothing.
       ===================================================================== */

    /** The switch's two views, and their icons. */
    static final String BY_WHOM = "By whom", THE_MONEY = "The money";
    static final String[] PROMISE_VIEWS = {BY_WHOM, THE_MONEY};
    static final String[] PROMISE_VIEW_ICONS = {Icons.POPULATION, Icons.COIN};

    /** The view the page shows: kept while the game runs, so the clock's redraw leaves it as the player chose it. */
    String promisesView = BY_WHOM;

    /** The key in a row's properties for the promise it is, in PromisesFlow's words (the bench reads the order drawn). */
    static final String WHOM_OF = "policy.whom";

    /** ...and on the row whose page is open beside the panel (slice 18), true. */
    static final String WHOM_OPEN = "policy.whom.open";

    /**
     * One row of the list by whom, worked out without drawing it (pure: the probe reads it as the page shows it): the promise's key and
     * the sub-page it opens, its icon, the LEVEL of the alarm it is coloured by (2 red, 1 amber, 0 none), how they are doing - a figure,
     * its words and a line - the dials that keep the promise (a label and its value each), and what it cost last month (PromisesFlow, thousands).
     */
    record Whom(String key, String page, String icon, int level, String figure, String says, String line, List<String[]> dials, double cost) { }

    /** A level's colour: red 2, amber 1, the plain edge 0. */
    static String whomTone(int level) { return level >= 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.GOOD; }

    /** The pension's level (pure): what the hub's needs() raises it at - 2 a crisis (going short, or no pension), 1 eating out of savings, 0 covered or no pensioner household. */
    int pensionLevel() {
        if (ui.game.getHouseholds().getRowHouseholds(HouseholdAccounts.RETIRED) < .5) return 0;
        Month month = pensionerMonth();
        if (Palette.GOOD.equals(month.tone())) return 0;
        return Palette.BAD_TEXT.equals(month.tone()) || !(policy().pensionPerSenior() > 0) ? 2 : 1;
    }

    /** The worst level among the city's needs of these kinds (CityNeeds.measure, the lines the strip's circles and the drawer read). */
    int needLevel(CityNeeds.Kind... kinds) {
        int worst = 0;
        for (CityNeeds.Need n : CityNeeds.measure(ui.game, CityNeeds.PLAIN)) {
            for (CityNeeds.Kind k : kinds) if (n.kind() == k) worst = Math.max(worst, n.level());
        }
        return worst;
    }

    /** How many courses cost more than anybody can carry (the hub's own count: a burden at Education.MAX_BURDEN). */
    int unaffordableCourses() {
        Education schools = ui.game.getEducation();
        int n = 0;
        for (EducationType type : EducationType.values()) {
            if (type == EducationType.NONE) continue;
            if (PolicyPreview.schoolBurden(ui.game, type, schools.getTuitionScaleOf(type), schools.getTuitionSubsidy()) >= Education.MAX_BURDEN) n++;
        }
        return n;
    }

    /**
     * The six rows, worst first (pure): by the level of the alarm each is coloured by, then by what it cost last month, the fixed order
     * (the hungry, seniors, the out of work, the sectors, the sick, the students) breaking a tie.
     */
    List<Whom> whom() {
        Game g = ui.game;
        EconomyManager em = g.getEconomyManager();
        TaxPolicy policy = em.getTaxPolicy();
        PromisesFlow flow = PromisesFlow.of(g);
        Education schools = g.getEducation();
        Healthcare care = g.getHealthcare();
        Unemployment u = g.getUnemployment();
        HouseholdBalance bal = g.getHouseholdBalance();
        List<Whom> out = new ArrayList<>();

        // The hungry: the people who ate less than a basket, at CityNeeds.food's level.
        Hunger hunger = hunger(g);
        String unmeasured = CityNeeds.unmeasured(bal);
        boolean measured = bal.isHungerMeasured(), hungry = hunger.rate() > 0;
        out.add(new Whom(PromisesFlow.HUNGRY, PromisesFlow.FOOD_DOOR, Icons.FOOD, CityNeeds.food(g).level(),
                !measured ? "No data" : hungry ? smallShare(hunger.rate()) : "0%",
                measured ? "of residents measured lacked food" : "No food purchases measured for current residents.",
                hungry ? "Unaffordable " + smallShare(hunger.pricedOut()) + " · Supply shortage " + smallShare(hunger.shortOfStock())
                        + (unmeasured.isEmpty() ? "" : " · " + unmeasured) : unmeasured,
                List.<String[]>of(new String[] {"Food assistance", pct0(policy.getFoodAssistance())}), flow.promise(PromisesFlow.HUNGRY).amount()));

        // The seniors: the pension against a basket, at the level the hub raises it at.
        int retired = HouseholdAccounts.RETIRED;
        boolean seniors = em.getSeniors() >= .5, none = !(policy.pensionPerSenior() > 0);
        int pension = pensionLevel();
        out.add(new Whom(PromisesFlow.SENIORS, PromisesFlow.PENSIONS_DOOR, Icons.CANE, pension,
                seniors ? people(em.getSeniors()) : "No",
                !seniors ? "seniors" : none ? "seniors · No pension" : pension == 2 ? "seniors · Discretionary spending shortfall"
                        : pension == 1 ? "seniors · Below basic costs" : "seniors",
                g.getHouseholds().getRowHouseholds(retired) >= .5 ? "Per retired household · After fixed costs " + moneyFull(bal.getAfterFixed(retired))
                        + " · Basic basket " + moneyFull(bal.getSubsistence(retired)) : "No retired households yet.",
                List.of(new String[] {"pension", pct0(policy.getPensionReplacement())},
                        new String[] {"contribution", pct2(policy.getContributionRate())}),
                flow.promise(PromisesFlow.SENIORS).amount()));

        // The out of work: the share out of work, at the jobs circle's own lines - without its "nobody spare", which is not about them.
        double idle = g.getPopulationManager().getUnemployed();
        double eiPaid = flow.promise(PromisesFlow.OUT_OF_WORK).amount();
        int jobs = g.getPopulationManager().getUnemploymentRate() < CityNeeds.JOBLESS_SHORT ? 0 : CityNeeds.jobs(g).level();
        out.add(new Whom(PromisesFlow.OUT_OF_WORK, PromisesFlow.OUT_OF_WORK_DOOR, Icons.BRIEFCASE, jobs,
                idle >= .5 ? people(idle) : "Nobody", idle >= .5 ? "out of work" + (eiPaid > 0 ? "" : ", paid nothing") : "is out of work",
                u.onEi() >= .5 ? people(u.onEi()) + " on EI, for up to 12 months · insured to " + moneyFull(insuredMaximum(u)) + " a month" : "nobody on EI",
                List.of(new String[] {"EI", pct0(policy.getEiBenefitRate()) + " of a wage"},
                        new String[] {"premium", pct2(policy.getEiPremiumRate())}), eiPaid));

        // The sectors: the ones shut out of borrowing (the hub's red row), else the ones a subsidy keeps alive (its amber).
        BusinessDebtManager credit = em.getBusinessDebtManager();
        List<String> shut = new ArrayList<>();
        for (String sector : Sectors.KEYS) {
            if (credit.isBorrowingBlocked(sector)) {
                String months = String.valueOf(credit.getBlockedMonths(sector));
                shut.add(sector + " for " + months + ("1".equals(months) ? " more month" : " more months"));
            }
        }
        int kept = 0, all = 0;
        for (Sector sector : g.getSectors().all()) {
            all++;
            if (g.isAutoSubsidised(sector)) kept++;
        }
        double paid = g.getTotalSubsidyPaid();
        String held = kept + " of " + all + " protected · " + money(paid) + " paid last month";
        out.add(new Whom(PromisesFlow.SECTORS, PromisesFlow.SUBSIDIES_DOOR, Icons.SECTOR, !shut.isEmpty() ? 2 : kept > 0 && paid > 0 ? 1 : 0,
                !shut.isEmpty() ? String.valueOf(shut.size()) : kept > 0 ? String.valueOf(kept) : "No",
                !shut.isEmpty() ? (shut.size() == 1 ? "sector cannot borrow" : "sectors cannot borrow")
                        : kept > 0 ? (kept == 1 ? "sector is protected" : "sectors are protected") : "sector is protected",
                shut.isEmpty() ? held : String.join(" · ", shut) + " · " + held,
                List.<String[]>of(new String[] {"protected", kept + " of " + all}), flow.promise(PromisesFlow.SECTORS).amount()));

        // The sick: who was priced out of care, at the care needs' level.
        double priced = care.getPricedOutTotal();
        out.add(new Whom(PromisesFlow.SICK, PromisesFlow.HEALTH_DOOR, Icons.HEALTH, needLevel(CityNeeds.Kind.CARE),
                priced >= .5 ? people(priced) : "Nobody", "turned away at a clinic", coverWords(),
                List.of(new String[] {"fees", times(policy.getHealthFeeScale())}, new String[] {"premium", pct2(policy.getHealthPremiumRate())}),
                flow.promise(PromisesFlow.SICK).amount()));

        // The students: the courses nobody can carry (the hub's red row), else the school needs' level.
        double enrolled = schools.getTotalEnrolled();
        int unaffordable = unaffordableCourses();
        out.add(new Whom(PromisesFlow.STUDENTS, PromisesFlow.SCHOOLS_DOOR, Icons.SCHOOLHOUSE,
                unaffordable > 0 ? 2 : needLevel(CityNeeds.Kind.BASIC_SCHOOLS, CityNeeds.Kind.HIGHER_SCHOOL),
                enrolled >= .5 ? people(enrolled) : "Nobody", enrolled >= .5 ? "students enrolled" : "is enrolled yet",
                unaffordable > 0 ? unaffordable + (unaffordable == 1 ? " course" : " courses") + " at or above the affordability limit. High tuition can prevent enrolment."
                        : "Tuition waived " + pct0(schools.getTuitionSubsidy()),
                List.of(new String[] {"Tuition waived", pct0(schools.getTuitionSubsidy())}, new String[] {"price", times(policy.getTuitionScale())}),
                flow.promise(PromisesFlow.STUDENTS).amount()));

        out.sort(java.util.Comparator.comparingInt(Whom::level).reversed().thenComparing(java.util.Comparator.comparingDouble(Whom::cost).reversed()));
        return out;
    }

    /** The page: the switch, and under it the list by whom with what a payslip loses, or the money as a flow. */
    void promisesPage(VBox page) {
        page.getChildren().add(Kept.scope("switch", () -> chipStrip(PROMISE_VIEWS, PROMISE_VIEW_ICONS, promisesView, Palette.SIZE_LABEL, this::chooseView)));
        if (THE_MONEY.equals(promisesView)) {
            page.getChildren().add(Kept.scope("money", this::promisesMoney));
        } else {
            page.getChildren().add(Kept.scope("whom", this::promisesWhom));
            page.getChildren().add(Kept.scope("payslip", () -> payslipCard(policy())));
        }
    }

    /** The switch pressed: the page, redrawn for the other view. */
    void chooseView(String view) {
        promisesView = view;
        showPolicyMenu();
    }

    /** BY WHOM: the six rows, worst first, each a door to its sub-page. */
    VBox promisesWhom() {
        VBox box = Kept.column(Palette.GAP);
        box.getChildren().add(Kept.scope("head", () -> sectionHead("WHO THE CITY LOOKS AFTER", null, quiet("worst first · a row opens its page"))));
        // The row whose page is docked beside the panel is marked open (slice 18); it is a scope of its own, since its style is not the others'.
        String docked = dockedPage();
        for (Whom w : whom()) {
            boolean open = w.page().equals(docked);
            box.getChildren().add(Kept.scope("row:" + w.key() + (open ? ":open" : ""), () -> whomRow(w, open)));
        }
        return box;
    }

    /** How they are doing: the figure and its words in the level's colour, and the line under them (the row's, and the docked page's outcome card, by the same getter's figures). */
    VBox howTheyAre(Whom w) {
        String figureTone = w.level() >= 2 ? Palette.BAD : w.level() == 1 ? Palette.WARN : Palette.TEXT_HEAD;
        Label figure = figure(w.figure(), Palette.SIZE_LEAD, figureTone);
        Label says = words(w.says(), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD);
        HBox said = Kept.row(6, figure, says);
        said.setAlignment(Pos.BASELINE_LEFT);
        HBox.setHgrow(says, Priority.ALWAYS);
        VBox how = Kept.column(2, said);
        if (!w.line().isEmpty()) how.getChildren().add(Kept.scope("line", () -> muted(w.line())));
        HBox.setHgrow(how, Priority.ALWAYS);
        how.setMinWidth(0);
        return how;
    }

    /** A promise's page docked starts from the outcome (mockup 6): its row's icon and how they are doing, in the level's own edge. */
    VBox outcomeCard(Whom w) {
        String tone = whomTone(w.level());
        HBox top = Kept.row(10, Kept.scope("icon", () -> iconSquare(w.icon(), tone, 34, 18)), howTheyAre(w));
        top.setAlignment(Pos.TOP_LEFT);
        VBox c = cardBody(Kept.scope("outcome head", () -> sectionHead("HOW THEY ARE DOING", null)), top);
        c.setStyle(cardStyle(w.level() == 0 ? Palette.EDGE : tone));
        return c;
    }

    /** One row: its icon in the level's colour, how they are doing, what it cost last month, and under them the dials that keep the promise; a card that is a door to the sub-page, marked while its page is open beside the panel. */
    VBox whomRow(Whom w, boolean open) {
        String tone = whomTone(w.level());
        VBox how = howTheyAre(w);
        Label cost = figure(money(w.cost()), Palette.SIZE_LEAD, Palette.TEXT_HEAD);
        Label books = words(PromisesFlow.SENIORS.equals(w.key()) ? "Current pension cost" : "last month's books", Palette.SIZE_CAPTION, Palette.TEXT_MUTED);
        books.setMinWidth(Region.USE_PREF_SIZE);
        VBox costed = Kept.column(0, cost, books);
        costed.setAlignment(Pos.TOP_RIGHT);
        costed.setMinWidth(Region.USE_PREF_SIZE);
        HBox top = Kept.row(10, Kept.scope("icon", () -> iconSquare(w.icon(), tone, 34, 18)), how, costed);
        top.setAlignment(Pos.TOP_LEFT);
        FlowPane dials = Kept.flow(16, 2);
        for (String[] d : w.dials()) {
            dials.getChildren().add(Kept.scope("dial:" + d[0], () -> {
                HBox one = Kept.row(6, words(d[0], Palette.SIZE_CAPTION, Palette.TEXT_MUTED), figure(d[1], Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
                one.setAlignment(Pos.BASELINE_LEFT);
                return one;
            }));
        }
        VBox row = door(cardBody(top, Kept.scope("dials", () -> {
            VBox under = Kept.column(0, dials);
            under.setStyle("-fx-padding: 0 0 0 44;");
            return under;
        })), open ? openCardStyle() : cardStyle(w.level() == 0 ? Palette.EDGE : tone), () -> open(PROMISES, w.page()));
        row.getProperties().put(WHOM_OF, w.key());
        if (open) row.getProperties().put(WHOM_OPEN, Boolean.TRUE);
        return row;
    }

    /** PAYROLL DEDUCTIONS (moved here from Taxes' old Wage page): the wage tax and the three premiums on one bar, each a door - the premiums to their dials. */
    VBox payslipCard(TaxPolicy live) {
        String[] names = {"wage tax", "pension contribution", "EI premium", "health premium"};
        double[] rates = {live.getWageTaxRate(), live.getContributionRate(), live.getEiPremiumRate(), live.getHealthPremiumRate()};
        String[] colours = {Palette.RAMP_REST, Palette.MONEY, Palette.MONEY_LIGHT, Palette.MONEY_DARK};
        Runnable[] doors = {() -> open(TAXES, "Wage"), () -> open(PROMISES, PromisesFlow.PENSIONS_DOOR),
                () -> open(PROMISES, PromisesFlow.OUT_OF_WORK_DOOR), () -> open(PROMISES, PromisesFlow.HEALTH_DOOR)};
        double total = live.payslipShare(null);
        List<Segment> parts = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            // A part under the least share is no stub: it is not drawn and its row says what it is.
            if (rates[i] > 0 && rates[i] >= MIN_BAR_SHARE * total) parts.add(new Segment(rates[i], colours[i], false, null, null, names[i] + "\n" + pct2(rates[i]), null));
        }
        VBox card = card(cardHead(Icons.ofTax("wage"), Palette.MONEY, "PAYROLL DEDUCTIONS", PAYSLIP_INFO,
                figure(pct2(total), Palette.SIZE_LEAD, Palette.TEXT_HEAD)),
                muted("Base wage tax plus contributions and premiums, before wage band adjustments."));
        if (!parts.isEmpty()) card.getChildren().add(Kept.scope("bar", () -> segmentBar(parts, 0, List.of(), 0, 12)));
        for (int i = 0; i < names.length; i++) {
            final int at = i;
            card.getChildren().add(Kept.scope("slip:" + names[i], () -> {
                Label chevron = figure("›", Palette.SIZE_LABEL + 1, Palette.ACCENT);
                Region gap = Kept.region();
                HBox.setHgrow(gap, Priority.ALWAYS);
                HBox line = Kept.row(Palette.GAP, keySwatch(colours[at], names[at]), gap, figure(pct2(rates[at]), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD), chevron);
                line.setAlignment(Pos.CENTER_LEFT);
                line.setStyle("-fx-padding: 3 0 3 0; -fx-cursor: hand;");
                Kept.give(line.onMouseClickedProperty(), e -> doors[at].run());
                return line;
            }));
        }
        return card;
    }

    /** The payslip card's (i). */
    static final String PAYSLIP_INFO = "The base wage tax excludes wage band adjustments. The other deductions are the pension contribution and the EI and health premiums. "
            + "Select a row to open its settings.";

    /** THE MONEY: the six promises' last month as one flow, under the head it sums to and over the zeros it does not draw. */
    VBox promisesMoney() {
        PromisesFlow flow = PromisesFlow.of(ui.game);
        boolean narrow = ui.narrowNow();
        VBox box = Kept.column(Palette.GAP);
        PromisesFlow.Source treasury = flow.source(PromisesFlow.TREASURY);
        box.getChildren().add(Kept.scope("head", () -> statRow(
                Kept.scope("total", () -> stat("MONTHLY TRANSFERS", money(flow.total()), Palette.TEXT_HEAD, "Gross costs of six programmes")),
                Kept.scope("treasury", () -> stat("OUT OF THE TREASURY", money(flow.treasuryShare()), Palette.TEXT_HEAD, treasury == null ? "" : treasury.words())),
                Kept.scope("raised", () -> stat("RAISED FOR THEM", money(flow.raised()), Palette.TEXT_HEAD, "Health fees, tuition, contributions and premiums")))));
        Sankey sankey = flow.sankey();
        VBox card = card();
        if (sankey.empty()) {
            card.getChildren().add(Kept.scope("empty", () -> muted("The six programmes have no costs to show.")));
        } else {
            card.getChildren().add(Kept.scope("sankey", () -> SankeyPane.of(sankey, narrow ? SankeyPane.PANEL : SankeyPane.WIDE, 340, this::promiseDoor)));
        }
        if (!flow.zeros().isEmpty()) {
            card.getChildren().add(Kept.scope("zeros", () -> {
                FlowPane line = Kept.flow(8, 6);
                line.setAlignment(Pos.CENTER_LEFT);
                line.getChildren().add(Kept.scope("lead", () -> words("At " + money(0) + ", so not drawn:", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
                for (PromisesFlow.Zero z : flow.zeros()) {
                    line.getChildren().add(Kept.scope("zero:" + z.key(), () -> doorPill(z.label() + " · " + z.words(), zeroIcon(z.key()), Palette.MONEY,
                            () -> promiseDoor(z.door()))));
                }
                return line;
            }));
        }
        box.getChildren().add(card);
        if (flow.pastCost() > 0) {
            box.getChildren().add(Kept.scope("past", () -> words("Excess revenue " + money(flow.pastCost())
                    + " · Contributions, premiums, fees and tuition above programme costs go to the treasury. The chart excludes this revenue.", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        }
        box.getChildren().add(Kept.scope("foot", () -> noteLine("Wider bands show larger amounts. Pensions use the current rate. Other costs are from last month.", MONEY_FLOW_INFO
                + (flow.tuitionWaived() > 0 ? " Tuition waived " + money(flow.tuitionWaived()) + " · The chart excludes this loss of revenue." : ""),
                narrow ? 470 : 1100)));
        return box;
    }

    /** The flow's (i). */
    static final String MONEY_FLOW_INFO = "Each band shows how much a source on the left funds a programme on the right. "
            + "The six programme costs add up to gross monthly spending. Select a programme to open its page or the treasury to open Finances.";

    /** A promise or source's icon, for a zero's pill. */
    static String zeroIcon(String key) {
        return switch (key) {
            case PromisesFlow.SENIORS -> Icons.CANE;
            case PromisesFlow.OUT_OF_WORK -> Icons.BRIEFCASE;
            case PromisesFlow.HUNGRY -> Icons.FOOD;
            case PromisesFlow.SICK, PromisesFlow.FEES -> Icons.HEALTH;
            case PromisesFlow.STUDENTS, PromisesFlow.TUITION -> Icons.SCHOOLHOUSE;
            case PromisesFlow.SECTORS -> Icons.SECTOR;
            default -> Icons.COIN;
        };
    }

    /** A node's or a zero's door: a promise's sub-page, or Finances for the treasury (PromisesFlow's own door names). */
    void promiseDoor(String door) {
        if (PromisesFlow.TREASURY_DOOR.equals(door)) ui.financesScreen.open(null, null, null);
        else open(PROMISES, door);
    }

    /** Cards side by side in the wide sheet, one column in the panel (UX23): a card in the panel is as wide as the page. */
    Node side(Node... cards) {
        if (!ui.narrowNow()) return row(cards);
        VBox column = Kept.column(TILE_GAP);
        for (Node c : cards) if (c != null) column.getChildren().add(c);
        return column;
    }

    /** A section's head with its quiet words at the right in the wide sheet, and under it, wrapped, in the panel (a line of words that is never cut has no room beside a title there). */
    Node quietHead(String title, String info, String quiet) {
        if (!ui.narrowNow()) return sectionHead(title, info, quiet(quiet));
        return Kept.column(2, sectionHead(title, info, null), muted(quiet));
    }

    /* =====================================================================
       PROMISES - the pension

       THE TWO HALVES DELIBERATELY DO NOT BALANCE, and that is the screen.
       Contributions are a slice off every wage; the pension is a flat amount
       paid to every senior. The first does not cover the second and never did
       - the city carries the difference out of general revenue, which is how
       the real thing works.

       A city whose pyramid is greying has exactly two levers - charge the
       workers more, or pay the pensioners less - and every other consequence
       here falls out of those two: the coverage gap, a worker's take-home, and
       whether a pensioner living alone can afford to eat.

       Who pays for the pension, and can a pensioner live on it? (0.7.36) THE
       PENSION COVER - contributions against pensions paid, as a bullet bar -
       beside A PENSIONER HOUSEHOLD's month as a waterfall: what it has, what
       its rent and bills take, what is left against the basket. Then the two
       dials on their cards, the pension's with what one household would have
       (PolicyPreview.pensionerHasUnder(), M11).
       ===================================================================== */

    /** P41 and P47. */
    static final String COVER_INFO = "The rest is general revenue - the same pot the schools and the hospitals "
            + "come out of, which is what makes an ageing city a budget problem before "
            + "it is anything else. Raising the contribution closes the gap out of workers' pay, and a worker "
            + "short of money stops at the shop rather than at the landlord - so it "
            + "arrives as hunger somewhere else. Cutting the pension closes it out of "
            + "the seniors, who have no other income at all. There is no setting where "
            + "nobody pays; the screen is which of them does.";

    /** What a household's month means, in one of three forms (0.7.27, P42): its chip's word, its sentence and its verdict colour. */
    record Month(String word, String says, String tone) { }

    /** A pensioner household's month (pure: the probe reads it). */
    Month pensionerMonth() {
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        int retired = HouseholdAccounts.RETIRED;
        double left = bal.getAfterFixed(retired), basket = bal.getSubsistence(retired);
        if (bal.isGoingShort(retired)) {
            return new Month("Spending gap", "Planned discretionary spending falls short of what retired households want.", Palette.BAD_TEXT);
        }
        if (left < basket) {
            double drawn = bal.getDrawn(retired), borrowed = bal.getBorrowed(retired);
            return new Month("Below basic costs", "Income after fixed costs falls short of a basic basket. Savings withdrawn " + moneyFull(drawn)
                    + (borrowed > 0 ? " · Borrowed " + moneyFull(borrowed) : ""), Palette.WARN);
        }
        return basket > 0 ? new Month("Covered", "Income after fixed costs covers a basic basket.", Palette.GOOD)
                : new Month("No basket cost", "No basic basket cost is recorded.", Palette.GOOD);
    }

    void pensionPage(VBox page) {
        EconomyManager em = ui.game.getEconomyManager();
        TaxPolicy policy = em.getTaxPolicy();
        HouseholdAccounts hh = ui.game.getHouseholds();
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        double collected = em.getContributions(), paid = em.getPensionsPaid();

        // Kept (KP6): every card is a scope of its own; the pensioner household's is keyed by which card it is, since there may be none.
        VBox cover = Kept.scope("cover", () -> card(cardHead(Icons.CANE, Palette.MONEY, "THE PENSION COVER", COVER_INFO, null),
                figure(paid > 0 ? "covered " + pct0(em.getPensionCoverage()) : "no pension paid", Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                bulletBar(collected, paid, Palette.MONEY, 0, "contributions " + money(collected) + " against pensions paid "
                        + money(paid) + " (the tick)"),
                cardLine("From general revenue, a month", money(em.getPensionShortfall()), null),
                cardLine(people(em.getSeniors()) + " seniors, each", moneyFull(policy.pensionPerSenior()) + " a month", null)));

        int retired = HouseholdAccounts.RETIRED;
        VBox household;
        if (hh.getRowHouseholds(retired) >= .5) {
            /*
             * ONE HOUSEHOLD, NOT ONE CITY: every figure with its every digit,
             * where a city ledger prints "$0" below half a thousand. AND ONE
             * SOURCE (0.7.27): what the household had to spend, what its rent
             * and bills took and what was left for the shop are all its own
             * ledger's, so the three foot.
             */
            double has = bal.getDisposable(retired), fixed = bal.getFixedCosts(retired);
            double left = bal.getAfterFixed(retired), basket = bal.getSubsistence(retired);
            Month m = pensionerMonth();
            List<Step> steps = List.of(
                    Step.total("has to spend", has, Palette.MONEY),
                    Step.of("rent and bills", -fixed, Palette.RAMP_REST),
                    Step.total("left for the shop", left, Palette.MONEY_DARK));
            household = Kept.scope("household", () -> card(cardHead(Icons.HOMES, Palette.MONEY, "A PENSIONER HOUSEHOLD",
                            "One household of the retired row, from its own ledger: what it had to spend this month, what "
                            + "its rent, fees and interest took, and what was left for the shop - against a basket for "
                            + "everybody in it. " + m.says(), chip(m.word(), m.tone())),
                    waterfall(steps, Money::moneyFull, 0, 120),
                    bulletBar(left, basket, Palette.MONEY_DARK, 0, "left " + moneyFull(left) + " against a basket costing "
                            + moneyFull(basket) + " (the tick)"),
                    words(m.says(), Palette.SIZE_LABEL + 1, m.tone())));
        } else {
            household = Kept.scope("noHousehold", () -> card(cardHead(Icons.HOMES, Palette.MONEY, "A PENSIONER HOUSEHOLD", null, null),
                    muted("No pensioner household in the city this month.")));
        }
        page.getChildren().add(side(cover, household));
        page.getChildren().add(side(Kept.scope("contribution", () -> contributionCard(em, policy)),
                Kept.scope("pension", () -> pensionDialCard(em, policy, bal))));
    }

    /**
     * What a card's figures off the wages stand against, as its caption (EIF1): last month's payroll, and while none has run
     * that there is none - a city before its first month, on the opening policies (ui/OpeningPolicies) and here, counted
     * them against a payroll of $0 and said nothing of it.
     */
    String payrollBasis(EconomyManager em, String payroll) {
        return em.getWageBill() > 0 ? "Against " + payroll + " payroll." : NO_PAYROLL;
    }

    /** payrollBasis() with no wage paid. */
    static final String NO_PAYROLL = "No wage is paid here yet, so there is no payroll to count these on.";

    /** What the seniors' figures stand against (EIF1): those who live here, and with none that there are none. */
    static String seniorsBasis(EconomyManager em) {
        return em.getSeniors() > 0 ? "Against today's number of seniors." : "No senior lives here yet, so there is no pension to pay.";
    }

    /** What EI's figures stand against (EIF1): the claimants as they stand, and with none that there are none. */
    static String claimantsBasis(Unemployment u) {
        return u.onEi() > 0 ? "Against today's claimants." : "Nobody is on EI, so there is nothing to pay.";
    }

    /** The insured maximum (EIF1): the month's own, and before the first month has struck one what today's unskilled wage makes it. */
    double insuredMaximum(Unemployment u) {
        return u.getInsuredCap() > 0 ? u.getInsuredCap() : Unemployment.insuredCapAt(ui.game.getUnskilledWage());
    }

    /** WHAT WORKERS PAY IN (P-4): the contribution, its own Apply; collected, covered, out of the treasury and a payslip before and after (M3: struck on the wage bill, so a dial at nothing previews something - B9). */
    VBox contributionCard(EconomyManager em, TaxPolicy policy) {
        double contribution = policy.getContributionRate();
        Ladder ladder = ownLadder("contrib", contribution, Ladder.dimensionless(0, TaxPolicy.MAX_CONTRIBUTION, .0025), Money::pct2).compact();
        double want = staged("contrib", contribution);
        DoubleFunction<List<Effect>> effects = contributionEffects(policy);
        return dialCard(new DialCard(Icons.STAFF, Palette.MONEY, "WHAT WORKERS PAY IN",
                "Off every wage in the city, before the worker sees it - the pension contribution, charged on the same "
                + "payroll as the wage tax and the two premiums.", pct2(contribution) + " of every wage",
                "Off every wage in the city, before the worker sees it.", null, ladder, want, effects,
                payrollBasis(em, "last month's"), (em.getWageBill() > 0 ? "Against last month's payroll, which is the base it is charged on. " : NO_PAYROLL + " ") + CAVEAT,
                applyFoot("contrib", "Set contributions to " + pct2(want), () -> policy.setContributionRate(want))), dialPx(380), true);
    }

    /** The contribution's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> contributionEffects(TaxPolicy policy) {
        EconomyManager em = ui.game.getEconomyManager();
        double contribution = policy.getContributionRate();
        // EIF1: with no pension paid there is nothing to cover, as the cover card beside it says; the model's share is a whole one then ("Covered 100%" of nothing),
        // so its words say so and its bars stand empty.
        boolean drawn = em.pensionsPaidUnder(policy) > 0;
        return v -> {
            TaxPolicy after = with("contrib", v);
            return List.of(
                    Effect.of("Collected a month", em.contributionsAt(contribution), em.contributionsAt(v), PolicyScreen::amount)
                            .delta(PolicyScreen::moneyMove),
                    Effect.of("Covered", drawn ? PolicyPreview.pensionCoverageUnder(ui.game, policy) : 0,
                            drawn ? PolicyPreview.pensionCoverageUnder(ui.game, after) : 0, drawn ? PolicyScreen::pct0 : x -> "no pension paid").scale(1),
                    Effect.of("Out of the treasury, a month", PolicyPreview.pensionGapUnder(ui.game, policy),
                            PolicyPreview.pensionGapUnder(ui.game, after), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    Effect.of("A payslip loses, at the wage rate", policy.payslipShare(null), after.payslipShare(null), Money::pct2)
                            .delta(Money::points));
        };
    }

    /** WHAT SENIORS RECEIVE (P-5): the pension, of the FOUNDING unskilled wage (B10, D9), its own Apply; each senior, paid, out of the treasury and what one pensioner household would have. */
    VBox pensionDialCard(EconomyManager em, TaxPolicy policy, HouseholdBalance bal) {
        double replacement = policy.getPensionReplacement();
        Ladder ladder = ownLadder("pension", replacement, Ladder.dimensionless(0, TaxPolicy.MAX_REPLACEMENT, .01), PolicyScreen::pct0).compact();
        double want = staged("pension", replacement);
        DoubleFunction<List<Effect>> effects = pensionEffects(policy);
        // The wage base is struck at the expected price level since 0.7.42 (the UI spec's B10, D13): it keeps up
        // with what people expect prices to do; wages pull ahead of it. Its founding figure behind the (i).
        return dialCard(new DialCard(Icons.CANE, Palette.MONEY, "WHAT SENIORS RECEIVE",
                "Of the founding unskilled wage, paid flat to every senior in the city: " + pct0(replacement) + " of "
                + unitPrice(policy.pensionPerSeniorAt(1)) + " a month in today's money - founding "
                + unitPrice(policy.foundingPensionWage()) + String.format(" × %.3f", policy.getExpectedLevel())
                + " (what money constants are struck at). It keeps up with what people expect prices to do, not with"
                + " the labour market, so wages pull ahead of it as the city grows richer - a design question the"
                + " model has filed and not yet answered.",
                pct0(replacement) + " of the founding unskilled wage",
                "Of the founding unskilled wage, paid flat to every senior in the city.", null, ladder, want, effects,
                seniorsBasis(em), seniorsBasis(em) + " " + CAVEAT,
                applyFoot("pension", "Set the pension to " + pct0(want), () -> policy.setPensionReplacement(want))), dialPx(380), true);
    }

    /** The pension's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> pensionEffects(TaxPolicy policy) {
        EconomyManager em = ui.game.getEconomyManager();
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        return v -> {
            TaxPolicy after = with("pension", v);
            List<Effect> out = new ArrayList<>();
            out.add(Effect.of("Each senior gets, a month", policy.pensionPerSenior(), after.pensionPerSenior(), Money::moneyFull)
                    .delta(PolicyScreen::moneyMoveFull));
            out.add(Effect.of("Paid altogether", em.getPensionsPaid(), em.pensionsPaidUnder(after), PolicyScreen::amount)
                    .delta(PolicyScreen::moneyMove));
            out.add(Effect.of("Out of the treasury, a month", PolicyPreview.pensionGapUnder(ui.game, policy),
                    PolicyPreview.pensionGapUnder(ui.game, after), PolicyScreen::amount).delta(PolicyScreen::moneyMove));
            if (ui.game.getHouseholds().getRowHouseholds(HouseholdAccounts.RETIRED) >= .5) {
                out.add(Effect.of("A pensioner household has", bal.getDisposable(HouseholdAccounts.RETIRED),
                        PolicyPreview.pensionerHasUnder(ui.game, after), Money::moneyFull).delta(PolicyScreen::moneyMoveFull)
                        .info("What one household of the retired row would have to spend, its income being the pension: "
                                + "the pension bill moved and split across its households by the month's own rule. What it "
                                + "would have left after rent and bills is not projected - its interest is struck on its income."));
            }
            return out;
        };
    }

    /* =====================================================================
       PROMISES - the out of work and the students (2026-09-11)

       TWO DIALS, AND BOTH ARE THE PENSION'S SHAPE AGAIN. Jerus: EI "like
       CPP" - a premium off every wage, a benefit to whoever lost a job, and
       the treasury carrying the gap. Defaults are the real 2026 figures:
       1.63% and 55%. The students' grant is on the Schools page, with the
       tuition price and the loan's rate it is decided against; only its cost
       stays on this page's books.

       What does EI cost, and who draws it? (0.7.36) THE EI COVER - the
       premiums against what EI paid - and the two dials, the benefit struck
       on the pool as it stands (Unemployment.benefitsAt(), M5: it scaled
       the bill the treasury paid at the top of the month, B11).
       ===================================================================== */

    /** P57. */
    static final String EI_INFO = "EI only pays the first twelve months, so a long bust costs less in EI than "
            + "a short one and more in everything else. Student loans are not on this "
            + "line: they are lent, and graduates pay them back - with interest, if the "
            + "Schools page charges any.";

    /** Money a line takes out of the treasury, a surplus with a true minus: "$2.5M", "−$1.0M". */
    static String cost(double v) {
        return v < 0 && !Money.isZero(money(-v)) ? "−" + money(-v) : money(Math.max(0, v));
    }

    void outOfWorkPage(VBox page) {
        EconomyManager em = ui.game.getEconomyManager();
        TaxPolicy policy = em.getTaxPolicy();
        Unemployment u = ui.game.getUnemployment();
        FamilyModel families = ui.game.getFamilies();
        PolicyPreview.Promises p = PolicyPreview.promises(ui.game);
        double collected = em.getEiPremiums(), paid = em.getEiBenefits();
        double students = families.getSeekers(FamilyModel.Seeker.STUDENT);

        VBox cover = Kept.scope("cover", () -> card(cardHead(Icons.STAFF, Palette.MONEY, "THE EI COVER", EI_INFO, null),
                figure(paid > 0 ? "premiums cover " + pct0(em.getEiCoverage()) : "nobody drew EI", Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                bulletBar(collected, paid, Palette.MONEY, 0, "last month's books: premiums " + money(collected) + " against EI paid "
                        + money(paid) + " (the tick)"),
                cardLine(people(u.onEi()) + " on EI", "12 months a claim", null),
                cardLine(u.getInsuredCap() > 0 ? "Insured to" : "Insured to, at today's unskilled wage", moneyFull(insuredMaximum(u)) + " a month", null),
                cardLine("EI past its premiums, last month", money(p.eiPastPremiums()), null),
                cardLine("Grants to " + people(students) + " students", money(p.grants()), null),
                doorPill("A student is granted " + grantWords(policy.getGrantBasis(), policy.getGrantAmount(),
                        ui.game.getExpectations().getExpectedLevel()) + " · Schools",
                        Icons.EDUCATION, Palette.MONEY, () -> open(PROMISES, "Schools"))));
        page.getChildren().add(cover);
        page.getChildren().add(side(Kept.scope("eiPremium", () -> eiPremiumCard(em, policy)), Kept.scope("eiBenefit", () -> eiBenefitCard(em, policy, u))));
        // Food assistance has its own tab since 0.7.45 (the UI spec's D6): a door to it stays here.
        page.getChildren().add(doorPill("Food assistance " + pct0(policy.getFoodAssistance()) + " · " + PROMISES + " › Food",
                Icons.FOOD, Palette.MONEY, () -> open(PROMISES, "Food")));
    }

    /* =====================================================================
       PROMISES - food (0.7.45; the UI spec's 2.3 and D6)

       WHO GOES WITHOUT leads, because the dial below it reaches only one of
       the two hungers: a voucher is money, and money feeds a household the
       price shut out; it cannot put a basket on a shelf the shops could not
       fill. In the 2,400-month research city 0.04 of its 26.8 points of
       hunger were priced out. Then the dial, before and after at the last
       sale - the vouchers paid, the households who would hold one, the
       baskets they buy, THE BUDGET - and who would get it, row by row.
       ===================================================================== */

    void foodPage(VBox page) {
        TaxPolicy policy = policy();
        Runnable shops = () -> ui.sectorScreen.openSectorBooks(ui.game.getSectors().retail(), "Operations");
        page.getChildren().add(Kept.scope("without", () -> ui.narrowNow() ? whoGoesWithoutIn(shops) : Pieces.whoGoesWithout(ui.game, shops)));
        page.getChildren().add(Kept.scope("assistance", () -> foodAssistanceCard(policy)));
        page.getChildren().add(Kept.scope("who", this::whoWouldGetIt));
    }

    /** WHO GOES WITHOUT in the panel (UX23): Pieces.whoGoesWithout's card with its figure wrapped, since "under 0.01% of the people measured ate less than a basket" is wider than the panel. */
    VBox whoGoesWithoutIn(Runnable shops) {
        Hunger h = hunger(ui.game);
        List<Segment> halves = List.of(
                new Segment(h.pricedOut(), Palette.PEOPLE, false, null, null, h.pricedOutWords(), null),
                new Segment(h.shortOfStock(), Palette.PEOPLE_LIGHT, false, null, null, h.shortWords(), null));
        FlowPane key = flowOf(14, 4,
                keySwatch(Palette.PEOPLE, h.pricedOutWords(), false, Palette.SIZE_LABEL),
                keySwatch(Palette.PEOPLE_LIGHT, h.shortWords(), false, Palette.SIZE_LABEL));
        Label figure = figure(h.figure(), Palette.SIZE_LEAD, Palette.TEXT_HEAD);
        figure.setWrapText(true);
        figure.setMinWidth(0);
        VBox c = card(cardHead(Icons.FOOD, Palette.PEOPLE, "WHO GOES WITHOUT", h.info(), null), figure,
                segmentBar(halves, 1, List.of(), 0, 12), key, words(h.sentence(), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        if (h.shortLarger() && shops != null) {
            c.getChildren().add(Kept.scope("shops", () -> doorPill("The shops · Sectors › Retail", Icons.SHOPS, Palette.BUSINESS, shops)));
        }
        return c;
    }

    /** WHO WOULD GET IT's rows in the panel: a row a household kind, its name and the baskets it got, a bar of them, and who is in it under. */
    VBox aidList(List<AidRow> rows) {
        VBox list = Kept.column(8);
        for (AidRow r : rows) {
            list.getChildren().add(Kept.scope("aid:" + r.row(), () -> {
                Label name = words(r.name(), Palette.SIZE_LABEL + 1, Palette.TEXT_BODY);
                HBox.setHgrow(name, Priority.ALWAYS);
                name.setMaxWidth(Double.MAX_VALUE);
                HBox top = Kept.row(8, iconSquare(Icons.FOOD, Palette.PEOPLE, 24, 13), name, words(r.gotWords(), Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                top.setAlignment(Pos.CENTER_LEFT);
                return Kept.column(3, top, segmentBar(List.of(new Segment(Math.max(0, Math.min(1, r.got())), Palette.PEOPLE, false, null, null,
                        r.name() + ": " + r.gotWords(), null)), 1, List.of(), 0, 8), muted(r.figures()));
            }));
        }
        return list;
    }

    /** The dial card's status (pure: the probe reads it): who a voucher would go to at the last sale's price. */
    String foodStatus(double share) {
        double households = PolicyPreview.foodAssistanceHouseholds(ui.game);
        if (!(households > 0)) return "Nobody's baskets take more than half of what they have after their bills: a voucher would go to nobody.";
        return Money.people(households) + (share > 0 ? " households hold a voucher" : " households would hold a voucher")
                + ": their baskets take more than half of what they have after their bills.";
    }

    /**
     * FOOD ASSISTANCE (0.7.43; its own tab since 0.7.45), its own Apply: the
     * treasury's voucher toward an eligible household's baskets - what it
     * would have paid at the last sale, the households who would hold one,
     * the baskets they buy and THE BUDGET, before and after, through
     * PolicyPreview at the price that sale charged, so at rest each row is
     * the month's own.
     */
    VBox foodAssistanceCard(TaxPolicy policy) {
        double share = policy.getFoodAssistance();
        Ladder ladder = ownLadder("foodAssistance", share, Ladder.dimensionless(0, TaxPolicy.MAX_FOOD_ASSISTANCE, .05), PolicyScreen::pct0).compact();
        double want = staged("foodAssistance", share);
        DoubleFunction<List<Effect>> effects = foodEffects(policy);
        String status = foodStatus(share);
        return dialCard(new DialCard(Icons.FOOD, Palette.MONEY, "FOOD ASSISTANCE",
                status + " The treasury pays this share of their baskets at the shelf price, on the baskets they get, "
                + "in the month of the sale; the means test reads what a household has after its fixed bills and its "
                + "investment income over the year.",
                pct0(share) + " of an eligible household's baskets", status, null, ladder, want, effects,
                "Against the last sale: a voucher bids, so who gets the baskets moves too.",
                "Against the last sale: a voucher bids, so who gets the baskets moves too. " + CAVEAT,
                applyFoot("foodAssistance", "Set food assistance to " + pct0(want), () -> policy.setFoodAssistance(want))), dialPx(380), true);
    }

    /** The food assistance dial's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> foodEffects(TaxPolicy policy) {
        double share = policy.getFoodAssistance();
        return v -> List.of(
                Effect.of("Paid a month, at the last sale", PolicyPreview.foodAssistanceAt(ui.game, share),
                        PolicyPreview.foodAssistanceAt(ui.game, v), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                Effect.of("Households with a voucher", PolicyPreview.foodAssistanceHouseholdsAt(ui.game, share),
                        PolicyPreview.foodAssistanceHouseholdsAt(ui.game, v), Money::people),
                Effect.of("Baskets it pays for", PolicyPreview.foodAssistanceBasketsAt(ui.game, share),
                        PolicyPreview.foodAssistanceBasketsAt(ui.game, v), Money::people),
                budgetEffect(with("foodAssistance", v), stagedShare()));
    }

    /** One row of WHO WOULD GET IT, worked out without drawing it (pure: the probe reads them). */
    record AidRow(int row, String name, double got, String gotWords, String figures) { }

    /** WHO WOULD GET IT's rows: every household row a voucher would reach or did, most eligible first. */
    List<AidRow> aidRows() {
        HouseholdBalance hb = ui.game.getHouseholdBalance();
        HouseholdAccounts hh = ui.game.getHouseholds();
        List<HouseholdBalance.GroceryRow> rows = new ArrayList<>();
        for (HouseholdBalance.GroceryRow r : hb.groceriesByRow(PolicyPreview.lastSalePrice(ui.game))) {
            if (r.eligible() > 0 || r.aided() > 0) rows.add(r);
        }
        rows.sort((a, b) -> Double.compare(b.eligible(), a.eligible()));
        List<AidRow> out = new ArrayList<>();
        // A save from before 0.7.43 has no baskets counted until its first month: no share to draw.
        boolean counted = ui.game.getSectors().retail().isSaleCounted();
        for (HouseholdBalance.GroceryRow r : rows) {
            out.add(new AidRow(r.row(), hh.getRowLabel(r.row()), counted ? r.gotShare() : 0,
                    counted ? basketShare(r.gotShare()) : "not counted yet",
                    people(r.eligible()) + " eligible · " + people(r.aided()) + " paid at the last sale"));
        }
        return out;
    }

    /**
     * Baskets got per basket needed, as a row says it: "got 0.58 of a basket", "got every basket", "got no basket" for
     * nothing, and a share too small for two places in words ("got almost no basket"). SCW1 (BSK1): the zero was cut and nothing printed as
     * "got .00 of a basket", the orphans' alarm "fed .00 of a basket".
     */
    static String basketShare(double share) {
        if (share >= .995) return "got every basket";
        if (!(share > 0)) return "got no basket";
        if (share < .005) return "got almost no basket";
        return "got " + String.format("%.2f", share) + " of a basket";
    }

    /** WHO WOULD GET IT (the UI spec's 2.3 item 3): a row a household kind, its baskets got per basket needed, who a voucher reaches. */
    VBox whoWouldGetIt() {
        List<AidRow> rows = aidRows();
        VBox c = card(cardHead(Icons.POPULATION, Palette.PEOPLE, "WHO WOULD GET IT",
                "Each kind of household a voucher would reach at the last sale's price: how much of what it needs it got"
                + " at that sale - the bar, a basket a head the whole of it - how many of them its means test lets in,"
                + " and how many were paid one. Before the dial is on, nobody was paid.", null));
        if (rows.isEmpty()) {
            c.getChildren().add(Kept.scope("nobody", () -> muted("Nobody: every household's baskets take less than half of what it has after its bills.")));
            return c;
        }
        List<RankRow> ranked = new ArrayList<>();
        for (AidRow r : rows) {
            ranked.add(new RankRow("aid:" + r.row(), Icons.FOOD, r.name(), r.got(), Palette.PEOPLE,
                    List.of(r.gotWords(), r.figures()), r.name() + ": " + r.gotWords() + (r.gotWords().startsWith("got") ? " needed" : ""), null, null, null, null));
        }
        c.getChildren().add(Kept.scope("ranked", () -> ui.narrowNow() ? aidList(rows) : rankBars(ranked, 1, new double[] {150, 300}, 0, openLines, this::showPolicyMenu)));
        return c;
    }

    /** What workers pay for EI (E-3), its own Apply: raised, and what EI and the grants take from the treasury. */
    VBox eiPremiumCard(EconomyManager em, TaxPolicy policy) {
        double premium = policy.getEiPremiumRate(), benefit = policy.getEiBenefitRate();
        Ladder ladder = ownLadder("eiPremium", premium, Ladder.dimensionless(0, TaxPolicy.MAX_EI_PREMIUM, .0005), Money::pct2).compact();
        double want = staged("eiPremium", premium);
        DoubleFunction<List<Effect>> effects = eiPremiumEffects(policy);
        return dialCard(new DialCard(Icons.COIN, Palette.MONEY, "WHAT WORKERS PAY FOR EI",
                "Off every wage in the city, beside the pension contribution.", pct2(premium) + " of every wage",
                "Off every wage in the city, beside the pension contribution.", null, ladder, want, effects,
                payrollBasis(em, "last month's"), payrollBasis(em, "last month's") + " " + CAVEAT,
                applyFoot("eiPremium", "Set the EI premium to " + pct2(want), () -> policy.setEiPremiumRate(want))), dialPx(380), true);
    }

    /** The EI premium's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> eiPremiumEffects(TaxPolicy policy) {
        EconomyManager em = ui.game.getEconomyManager();
        double premium = policy.getEiPremiumRate(), benefit = policy.getEiBenefitRate();
        return v -> List.of(
                Effect.of("Raised a month", em.premiumAt(premium), em.premiumAt(v), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                Effect.of("EI and the grants, less the premiums", PolicyPreview.eiTreasuryAt(ui.game, premium, benefit),
                        PolicyPreview.eiTreasuryAt(ui.game, v, benefit), PolicyScreen::cost).delta(PolicyScreen::moneyMove));
    }

    /** What EI replaces (E-3), its own Apply: the pool's bill, a claimant's cheque and the treasury's share, struck on the pool (M5). */
    VBox eiBenefitCard(EconomyManager em, TaxPolicy policy, Unemployment u) {
        double premium = policy.getEiPremiumRate(), benefit = policy.getEiBenefitRate();
        Ladder ladder = ownLadder("eiBenefit", benefit, Ladder.dimensionless(0, TaxPolicy.MAX_EI_BENEFIT, .01), PolicyScreen::pct0).compact();
        double want = staged("eiBenefit", benefit);
        DoubleFunction<List<Effect>> effects = eiBenefitEffects(policy);
        String status = "Of the wage a claimant lost, up to the insured maximum of " + moneyFull(insuredMaximum(u)) + " a month"
                + (u.getInsuredCap() > 0 ? "." : " at today's unskilled wage.");
        String now = eiNow(u, benefit);
        return dialCard(new DialCard(Icons.STAFF, Palette.MONEY, "WHAT EI REPLACES",
                status + " The bill is struck on the claimants as they stand - every cohort's insured wage, capped, at the "
                + "rate - which is what the treasury pays at the top of next month.",
                pct0(benefit) + " of the wage they lost, for twelve months", status, null, ladder, want, effects,
                now, now + " " + EI_NOW_INFO + " " + CAVEAT,
                applyFoot("eiBenefit", "Set EI to " + pct0(want), () -> policy.setEiBenefitRate(want))), dialPx(380), true);
    }

    /** What the EI dial's figure is, and the cover's is not (UX23, Checks to settle 6): the claimants as they stand times today's cheque, where the cover and the Promises list print last month's books. */
    String eiNow(Unemployment u, double benefit) {
        if (u.onEi() < .5) return claimantsBasis(u);
        return "now: " + people(u.onEi()) + " claimants at " + moneyFull(u.benefitPerClaimantAt(benefit)) + " - " + amount(u.benefitsAt(benefit)) + " a month";
    }

    /** The EI dial's "now", said whole: against the books the cover and the list print. */
    static final String EI_NOW_INFO = "This estimate uses current claimants and benefits. The summary above and the Transfers list show last month’s payments.";

    /** The EI benefit's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> eiBenefitEffects(TaxPolicy policy) {
        Unemployment u = ui.game.getUnemployment();
        double premium = policy.getEiPremiumRate(), benefit = policy.getEiBenefitRate();
        return v -> List.of(
                Effect.of("Paid a month, on the pool", u.benefitsAt(benefit), u.benefitsAt(v), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                Effect.of("A claimant's cheque, on average", u.benefitPerClaimantAt(benefit), u.benefitPerClaimantAt(v), Money::moneyFull)
                        .delta(PolicyScreen::moneyMoveFull),
                Effect.of("EI and the grants, less the premiums", PolicyPreview.eiTreasuryAt(ui.game, premium, benefit),
                        PolicyPreview.eiTreasuryAt(ui.game, premium, v), PolicyScreen::cost).delta(PolicyScreen::moneyMove));
    }

    /* =====================================================================
       PROMISES - the clinic's price, and a premium (2026-09-19)

       Jerus: "healthcare should be an adjustable price, all the way to even
       make it a profitable business or the option to make it an obligatory
       insurance payment system." Two dials, in the EI premium's shape: a
       scale on the three care fees, and a premium off every wage. Between
       them the page has three corners, and a chip says which one the player
       is standing in: free at the point of use and paid from taxes (fees 0,
       premium 0), a business (fees past the break-even), insurance (fees 0,
       a premium).

       AND THE PRICE HAS A COST, which is what makes the fee dial a decision
       rather than a revenue line: a household that cannot pay the fee after
       its savings, its shares and its credit goes without care rather than
       without food, and the page says how many did this month and what it
       did to coverage. See Household.affordCare() and Healthcare.

       Which corner is the city in, and who pays for care? (0.7.36) WHO PAYS
       FOR CARE as one bar of the service's cost in its four payers, the
       turned-away as three cells (red is a verdict there), and the two dials
       - the fee's "treasury's share" struck at full service both sides (B13).
       ===================================================================== */

    /** The corner the city is in (P62): its chip's word, and its sentence. */
    record Corner(String word, String says) { }

    Corner corner() {
        TaxPolicy policy = policy();
        double scale = policy.getHealthFeeScale(), premium = policy.getHealthPremiumRate();
        double breakEven = ui.game.getHealthcare().breakEvenScale();
        if (scale <= 0 && premium <= 0) {
            return new Corner("free at the point of use", "Free at the point of use, paid from taxes: nobody pays at the door and "
                    + "nobody pays a premium, so the whole cost of the service is the treasury's.");
        } else if (scale <= 0) {
            return new Corner("insurance", "Insurance: care is free at the door and every wage pays a premium for it. "
                    + "What the premium does not cover is the treasury's, and what it raises "
                    + "past the cost is the treasury's too.");
        } else if (breakEven > 0 && scale >= breakEven) {
            return new Corner("a business", "A business: at this scale the fees on the people treated meet the "
                    + "service's whole cost, and past it the clinics turn a profit - and turn "
                    + "away whoever cannot pay.");
        } else if (premium > 0) {
            return new Corner("a mix", "A mix: patients pay something at the door, every wage pays a premium, "
                    + "and the treasury carries the rest.");
        }
        return new Corner("fee-funded, in part", "Fee-funded, in part: patients pay at the door and the treasury carries "
                + "the rest. A household that cannot pay after its savings, its shares and "
                + "its credit goes without care rather than without food.");
    }

    /** P63's line: what the fees and the premium cover - or that the service cost nothing (B19: it read "Fees cover 0% of the cost" in a city with fees and no cost). */
    String coverWords() {
        Healthcare care = ui.game.getHealthcare();
        double gross = care.getGrossCost(), raised = ui.game.getEconomyManager().getHealthPremiums();
        if (gross <= 0) return "The service cost nothing this month: there are no staff or buildings to pay, and what the fees "
                + "and funerals bring in is the treasury's.";
        return String.format("Fees cover %.0f%% of the cost%s.", care.getCostRecovery() * 100,
                raised > 0 ? String.format(" and the premium another %.0f%%", raised / gross * 100) : "");
    }

    void healthPage(VBox page) {
        EconomyManager em = ui.game.getEconomyManager();
        Healthcare care = ui.game.getHealthcare();
        TaxPolicy policy = em.getTaxPolicy();
        Corner corner = corner();
        double gross = care.getGrossCost(), fees = care.getTreatmentFees(), funerals = care.getFuneralFees();
        double raised = em.getHealthPremiums(), treasury = PolicyPreview.careTreasuryShare(ui.game);

        List<Slice> parts = List.of(
                new Slice("Treatment fees", fees, Palette.MONEY),
                new Slice("Funeral fees", funerals, Palette.MONEY_LIGHT),
                new Slice("The health premium", raised, Palette.MONEY_DARK),
                new Slice("The treasury", Math.max(0, treasury), Palette.RAMP_REST));
        String whole = coverWords() + " A ward is paid for whether or not its patients "
                + "are, so the cost does not move with the price; only who pays it does.";
        HBox cornerChip = Kept.row(Palette.GAP_TIGHT, chip(corner.word(), Palette.TEXT_LABEL), infoButton(corner.says(), true));
        cornerChip.setAlignment(Pos.CENTER_LEFT);
        FlowPane key = Kept.flow(16, 4);
        for (Slice s : parts) key.getChildren().add(Kept.scope("slice:" + s.name(), () -> keySwatch(s.colour(), s.name() + " " + money(s.amount()))));
        // The outcome first (UX23): who was turned away, then who pays for care.
        page.getChildren().add(sectionHead("WHO WAS TURNED AWAY AT THE DOOR", turnedAwayInfo(), quiet(
                care.getPricedOutTotal() > 0 ? people(care.getPricedOutTotal()) + " priced out of care this month"
                        : "nobody priced out this month")));
        List<Node> cells = new ArrayList<>();
        for (CareType kind : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) {
            double out = care.getPricedOut(kind);
            cells.add(Kept.scope("turned:" + kind.name(), () -> card(words(kind.getLabel(), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL),
                    figure(people(out), Palette.SIZE_LEAD, out > 0 ? Palette.BAD : Palette.TEXT_HEAD),
                    muted(out > 0 ? String.format("priced out - coverage cut to %.0f%% of what the beds could do",
                            care.getAffordability(kind) * 100) : "nobody priced out"))));
        }
        page.getChildren().add(side(cells.toArray(new Node[0])));
        page.getChildren().add(Kept.scope("pays", () -> card(cardHead(Icons.HEALTH, Palette.MONEY, "WHO PAYS FOR CARE", whole, cornerChip),
                figure(money(gross) + " a month", Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                muted("what the clinics' staff and buildings cost this month"),
                sliceBar(parts), key,
                cardLine("The treasury's share", cost(treasury), null),
                noteLine(coverWords(), whole, ui.narrowNow() ? (docking ? DOCK_DIAL : 470) : 1100))));
        page.getChildren().add(side(Kept.scope("fee", () -> feeCard(care, policy)),
                Kept.scope("premium", () -> healthPremiumCard(em, care, policy))));
    }

    /** P64, both layers. */
    String turnedAwayInfo() {
        Healthcare care = ui.game.getHealthcare();
        return care.getPricedOutTotal() > 0
                ? String.format("They skipped %s of care bills and ate with it. A household pays for "
                        + "care out of what it has after rent, its other bills and a basket for "
                        + "everybody in it - its income, its savings, its paper abroad and the "
                        + "credit still open to it - and what would come out of the food budget "
                        + "is not paid. They are unserved the way people with no clinic are: in "
                        + "the sick rate, in the deaths, and in the births.",
                        money(ui.game.getHouseholdBalance().getCareSkipped()))
                : "Every household that a clinic had room for could pay its fee this month. The "
                        + "rule is a cliff on a household's own means, not a slope on the fee: a "
                        + "household that can still cover its bills out of income, savings, "
                        + "shares or credit pays, and only one that would otherwise eat less skips "
                        + "the clinic first.";
    }

    /** WHAT A PATIENT PAYS (S-4), its own Apply: the break-even marked on the dial, the three fees, the fees at full and the treasury's share - at full service both sides (B13). */
    VBox feeCard(Healthcare care, TaxPolicy policy) {
        double scale = policy.getHealthFeeScale(), premium = policy.getHealthPremiumRate();
        double breakEven = care.breakEvenScale();
        // A tenth of the founding fee a step: 150 steps from 0 to 15, few enough for the keys to walk, fine
        // enough to land on a break-even quoted to a tenth.
        Ladder ladder = ownLadder("healthFee", scale, Ladder.dimensionless(0, TaxPolicy.MAX_HEALTH_FEE_SCALE, .1), PolicyScreen::times).compact();
        if (breakEven > 0 && breakEven <= TaxPolicy.MAX_HEALTH_FEE_SCALE) {
            ladder.marks(new double[] {breakEven}, new String[] {"break-even " + times(breakEven)});
        }
        double want = staged("healthFee", scale);
        DoubleFunction<List<Effect>> effects = feeEffects(policy);
        String status = "The founding fee times this, on general care, childcare and senior care."
                + (breakEven > 0 ? String.format(" This city's fees would meet its whole cost at x%.2f%s.", breakEven,
                        breakEven > TaxPolicy.MAX_HEALTH_FEE_SCALE ? ", beyond the dial's reach" : "") : "");
        String caveat = (breakEven > 0 && want >= breakEven ? "Past this city's break-even: a business. "
                : want <= 0 ? "Free at the point of use. " : "")
                + "Against this month's patients, and that is the half this preview cannot "
                + "do: a dearer fee turns some of them away, and they leave the bill and the "
                + "clinic together.";
        return dialCard(new DialCard(Icons.HEALTH, Palette.MONEY, "WHAT A PATIENT PAYS",
                status + " Funeral fees are not scaled: the cemetery against the crematorium is its own design."
                + struckWords("fee"),
                times(scale) + " the founding fee", status, null, ladder, want, effects,
                "Who it turns away is not projected.", caveat + " " + CAVEAT,
                applyFoot("healthFee", "Set the fee to " + times(want), () -> policy.setHealthFeeScale(want))), dialPx(380), true);
    }

    /** The care fee's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> feeEffects(TaxPolicy policy) {
        Healthcare care = ui.game.getHealthcare();
        double scale = policy.getHealthFeeScale(), premium = policy.getHealthPremiumRate();
        return v -> {
            List<Effect> out = new ArrayList<>();
            for (CareType kind : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) {
                out.add(Effect.of(kind.getLabel() + ", a head a month", care.feeNow(kind), care.feeAtOne(kind) * v, Money::moneyFull));
            }
            out.add(Effect.of("Fees a month, if everybody paid", care.fullTreatmentFees(), care.treatmentFeesAtOne() * v, PolicyScreen::amount)
                    .delta(PolicyScreen::moneyMove));
            out.add(Effect.of("The treasury's share", PolicyPreview.careTreasuryShareAt(ui.game, scale, premium),
                    PolicyPreview.careTreasuryShareAt(ui.game, v, premium), PolicyScreen::cost).delta(PolicyScreen::moneyMove)
                    .info("What the treasury would pay towards care a month with every patient paying the fee, at the city's "
                            + "scale and at this one: struck at full service on both sides, so the move is the dial's and "
                            + "not who was priced out this month."));
            return out;
        };
    }

    /** WHAT EVERY WAGE PAYS (S-5), its own Apply: raised, and the treasury's share. */
    VBox healthPremiumCard(EconomyManager em, Healthcare care, TaxPolicy policy) {
        double scale = policy.getHealthFeeScale(), premium = policy.getHealthPremiumRate();
        double wages = em.getWageBill(), gross = care.getGrossCost();
        Ladder ladder = ownLadder("healthPremium", premium, Ladder.dimensionless(0, TaxPolicy.MAX_HEALTH_PREMIUM, .0005), Money::pct2).compact();
        double want = staged("healthPremium", premium);
        DoubleFunction<List<Effect>> effects = healthPremiumEffects(policy);
        String status = "Off every wage in the city, employee side, beside the EI premium - into the "
                + "treasury as revenue against the service's cost. No employer share, and "
                + "nothing balances it: a shortfall is the treasury's and so is a surplus.";
        return dialCard(new DialCard(Icons.COIN, Palette.MONEY, "WHAT EVERY WAGE PAYS", status,
                pct2(premium) + " of every wage", firstWords(status), null, ladder, want, effects,
                payrollBasis(em, "this month's"), (gross > 0 && wages > 0
                        ? String.format("Against this month's payroll. The whole cost is %.2f%% of it.", gross / wages * 100)
                        : payrollBasis(em, "this month's")) + " " + CAVEAT,
                applyFoot("healthPremium", "Set the health premium to " + pct2(want), () -> policy.setHealthPremiumRate(want))),
                dialPx(380), true);
    }

    /** The health premium's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> healthPremiumEffects(TaxPolicy policy) {
        EconomyManager em = ui.game.getEconomyManager();
        double scale = policy.getHealthFeeScale(), premium = policy.getHealthPremiumRate();
        return v -> List.of(
                Effect.of("Raised a month", em.premiumAt(premium), em.premiumAt(v), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                Effect.of("The treasury's share", PolicyPreview.careTreasuryShareAt(ui.game, scale, premium),
                        PolicyPreview.careTreasuryShareAt(ui.game, scale, v), PolicyScreen::cost).delta(PolicyScreen::moneyMove));
    }

    /* =====================================================================
       PROMISES - the schools: the price of a place, who pays it, and the
       loan that covers the rest (2026-09-21; the tuition page until then)

       THE SUBSIDY DOES TWO OPPOSITE THINGS AND THAT IS THE DECISION. Every
       point of subsidy is tuition the city forgoes and a few more people who
       can afford to enrol - and the second effect is far larger than the
       first, because tuition is small against what a school costs to run. So
       this is not "how much do we spend on education", it is "who is allowed
       to go", and the budget line is the smaller half of the answer.

       AND SINCE 2026-09-21 THE PRICE IS A DIAL TOO, WITH THE GRANT AND THE
       LOAN BESIDE IT. Jerus: "grants its just a menu where you can choose
       between a fixed amount, or a percentage of last month's surplus, or a
       % as it is now of living costs, or a % of tuition. and then another
       slider which is the interest rate for the student loans ... and also
       make it so that you can tweak the price of tuition as well." The dials
       are one decision: what a seat costs, what share of that the city
       forgives, what a student is handed to live on, and what the loan for
       the rest costs them afterwards. All stage into the tray and one press
       applies them; the previews are the model's own rules
       (Education.billedAt, Game.studentGrantBillUnder,
       HouseholdBalance.studentInterestAt) asked about a setting the city has
       not made. AND SINCE 0.7.6 THE PRICE IS ONE PER KIND OF SCHOOL (Jerus:
       "raise the price for a specific university, and beside the dial it
       shows the current space, the current students, and the current cost
       and revenue").

       Who can afford a place, and what does the city forgo? (0.7.36) WHO CAN
       AFFORD A PLACE: the nine courses, each a bar of what a place costs a
       family as a share of a month's wage, red past Education.MAX_BURDEN
       where nobody enrols (a verdict: the model's line), the staged price as
       a ghost, each opening into its own price. Then the share, the schools'
       month - which foots now: the share the city waives is revenue it does
       not collect, not a cost (the spec's B17, D13) - and every school's
       price; then the grant and the loan.

       At no subsidy a university place costs a diploma-holder most of a
       month's pay and almost nobody attends: a city can own the buildings,
       need the graduates, and produce none of them. At the founding price
       against today's wages that trap is mostly quiet; around three times
       it, it is back.
       ===================================================================== */

    /** The staged key of "Every school at once" on the Schools page - the one tuition scale's key, which is what that scale became in 0.7.6. */
    static final String EVERY_SCHOOL = "tuitionScale";

    /** One step of every price-of-a-place ladder: a twentieth of the founding table. */
    static final double TUITION_STEP = .05;

    /** The staged key of one school kind's own price (0.7.6): "tuitionScale:UNIVERSITY". */
    static String schoolKey(EducationType kind) { return EVERY_SCHOOL + ":" + kind.name(); }

    /** A tuition scale as the page writes it: "x1.00". */
    static String scaleWords(double scale) { return times(scale); }

    /** The grant in words, for a line that names it: "15% of an unskilled wage a month". */
    static String grantWords(TaxPolicy.GrantBasis basis, double amount, double level) {
        if (basis == null) basis = TaxPolicy.DEFAULT_GRANT_BASIS;
        return switch (basis) {
            // In today's money since 0.7.45 (the UI spec's B11, D13): set at founding prices, paid at the
            // expected price level - not "kept up with the cost of living", which is the index. The founding
            // figure and the level are behind the card's (i), grantInfo(). To the cent (unitPrice()): a reform
            // makes it a few dollars, which whole-dollar rounding would lose.
            case FIXED         -> unitPrice(amount * level) + " a month in today's money";
            case SURPLUS_SHARE -> String.format("%.0f%% of last month's surplus, shared out", amount * 100);
            case TUITION_SHARE -> String.format("%.0f%% of their course's tuition", amount * 100);
            default            -> String.format("%.0f%% of an unskilled wage a month", amount * 100);
        };
    }

    /** What a basis is called on its chip. */
    static String basisName(TaxPolicy.GrantBasis basis) {
        return switch (basis) {
            case FIXED         -> "a fixed amount, kept up with prices";
            case SURPLUS_SHARE -> "a share of last month's surplus";
            case TUITION_SHARE -> "a share of tuition";
            default            -> "a share of the unskilled wage";
        };
    }

    /** How a basis's amount reads on its dial: dollars, or a percentage of the thing it is a share of. */
    static String amountWords(TaxPolicy.GrantBasis basis, double amount, double level) {
        return basis == TaxPolicy.GrantBasis.FIXED ? unitPrice(amount * level) + " in today's money"
                : String.format("%.0f%%", amount * 100);
    }

    /** P48. */
    static final String SHARE_INFO = "The city's share of every course fee. Households pay the rest out of a "
            + "month's wages, and nobody enrols in a course that costs more than they "
            + "can carry - so this number decides attendance far more than it decides "
            + "the budget. What the city waives is tuition it does not collect - revenue forgone, not money out "
            + "of the treasury.";

    /** P49. */
    static final String BURDEN_INFO = String.format("At %.0f%% of a month's wage nobody enrols at all: a red bar is a "
            + "course the city offers and nobody can take. Each bar is a place's fee at its price, less the city's "
            + "share, against the best wage somebody who could take the course earns - the unskilled job's for a "
            + "course anybody can take.", Education.MAX_BURDEN * 100);

    /** P50. */
    static final String PRICE_INFO = "The founding tuition table times this, before the city's share comes off. "
            + "The table was struck against the wages of its day; against today's the "
            + "trap is quiet at x1 and back around x3. Nothing at 0: a "
            + "free place, and the city forgoes nothing because there is nothing to "
            + "forgo. This dial sets every school at once; each kind has its "
            + "own (open its row above), and this one puts them back to one price.";

    /** P51/P52: the schools' preview caveat. */
    static final String SCHOOL_CAVEAT = "Against the courses being taken now, each kind's students at its own "
            + "price - and that is the half this preview cannot do, because the point "
            + "of these dials is to change who enrols. A cheaper place fills a course, "
            + "and the bill arrives with the students.";

    /** The scale a preview prices one kind of school at: its own lever if staged, else every school at once if that is, else what it is (0.7.6). */
    double stagedScaleOf(TaxPolicy policy, EducationType kind) {
        return staged(schoolKey(kind), staged(EVERY_SCHOOL, policy.tuitionScaleOf(kind)));
    }

    void schoolsPage(VBox page) {
        Education schools = ui.game.getEducation();
        TaxPolicy policy = policy();
        double share = schools.getTuitionSubsidy();
        // A school the city built: the founding schools' places (EDU2) were there before it.
        BuildingManager buildings = ui.game.getBuildingManager();
        double[] places = buildings.getBuiltEducationPlaces();
        boolean anyStanding = false, founded = false;
        for (EducationType kind : schoolKinds()) {
            anyStanding |= places[kind.ordinal()] > buildings.foundingPlaces(kind);
            founded |= buildings.foundingPlaces(kind) > 0;
        }
        boolean foundingOnly = founded;

        // Every dial on the page registered first, open or not, so the tray can name and apply them all.
        Lever shareLever = register(new Lever("tuition", "The city's share of tuition", share, Ladder.dimensionless(0, 1, .01),
                PolicyScreen::pct0, schools::setTuitionSubsidy));
        Lever everySchool = register(new Lever(EVERY_SCHOOL, "The price of a place, every school", policy.getTuitionScale(),
                Ladder.dimensionless(0, TaxPolicy.MAX_TUITION_SCALE, TUITION_STEP), PolicyScreen::scaleWords, policy::setTuitionScale));
        for (EducationType kind : schoolKinds()) register(kindLever(kind, policy));
        Lever loanLever = register(new Lever("loanRate", "Interest on student loans", policy.getStudentLoanRate(),
                Ladder.dimensionless(0, TaxPolicy.MAX_STUDENT_LOAN_RATE, .0025), Money::pct2, policy::setStudentLoanRate));

        // Kept (KP6): every card is a scope of its own; the banner comes and goes.
        if (!anyStanding) {
            page.getChildren().add(Kept.<Node>scope("noSchool", () -> {
                HBox banner = statusBanner("No school yet", Palette.TEXT_LABEL,
                        foundingOnly ? "The city has built no school of its own yet. The dials set the price, the share and the grant of the founding schools' places, "
                                + "and of the first it builds."
                                : "No school is standing yet. The dials still set the price, the share and the grant for the first one.",
                        Icons.EDUCATION);
                HBox build = doorPill("Build · Education", Icons.BUILD, Palette.BUILDING, () -> ui.buildScreen.openCategory(BuildAdvice.EDUCATION));
                // In the panel the door stands under the banner: beside its words there is no room for it.
                if (ui.narrowNow()) return Kept.column(6, banner, build);
                banner.getChildren().add(build);
                return banner;
            }));
        }

        page.getChildren().add(quietHead("WHO CAN AFFORD A PLACE", BURDEN_INFO,
                "a place's fee after the city's share, against a month's wage · click a row for its price"));
        page.getChildren().add(Kept.scope("burden", () -> burdenRows(schools, policy, places)));

        page.getChildren().add(side(Kept.scope("share", () -> shareCard(shareLever, schools, policy)),
                Kept.scope("month", () -> schoolsMonthCard(schools)),
                Kept.scope(EVERY_SCHOOL, () -> everySchoolCard(everySchool, policy))));
        page.getChildren().add(side(Kept.scope("grant", () -> grantCard(policy)), Kept.scope("loan", () -> loanCard(loanLever, policy))));
    }

    /** The nine kinds a school can be, in EducationType order: everything bar NONE (TaxPolicy's own list, which it keeps to itself). */
    static List<EducationType> schoolKinds() {
        List<EducationType> out = new ArrayList<>();
        for (EducationType k : EducationType.values()) if (k != EducationType.NONE) out.add(k);
        return out;
    }

    /** A dial on this page, registered so the tray can name and apply it. */
    Lever register(Lever lever) {
        policyLevers.put(lever.key(), lever);
        return lever;
    }

    /** One kind's own price, as a lever. */
    Lever kindLever(EducationType kind, TaxPolicy policy) {
        return new Lever(schoolKey(kind), "The price of a place, " + kind.getLabel(), policy.tuitionScaleOf(kind),
                Ladder.dimensionless(0, TaxPolicy.MAX_TUITION_SCALE, TUITION_STEP), PolicyScreen::scaleWords, v -> policy.setTuitionScaleOf(kind, v));
    }

    /** One course's row, worked out without drawing it: its burden now and staged, whether a school of it stands, and its four figures. */
    record Course(EducationType kind, double now, double then, boolean standing, double places, double students,
                  double cost, double revenue) { }

    /** The nine courses (pure: the probe reads them): what a place costs a family as a share of a month's wage, at the city's price and share and at the staged ones (PolicyPreview.schoolBurden()). */
    List<Course> courses(Education schools, TaxPolicy policy, double[] places) {
        List<Course> out = new ArrayList<>();
        double share = schools.getTuitionSubsidy(), shareThen = stagedShare();
        for (EducationType kind : schoolKinds()) {
            out.add(new Course(kind, PolicyPreview.schoolBurden(ui.game, kind, schools.getTuitionScaleOf(kind), share),
                    PolicyPreview.schoolBurden(ui.game, kind, stagedScaleOf(policy, kind), shareThen),
                    places[kind.ordinal()] > 0, places[kind.ordinal()], schools.getEnrolled(kind),
                    schools.getCostOf(kind), schools.getFeesOf(kind)));
        }
        return out;
    }

    /** WHO CAN AFFORD A PLACE: the nine as bars on 0 to 100% of a month's wage with a tick at MAX_BURDEN, red past it; each opens into its own price. */
    VBox burdenRows(Education schools, TaxPolicy policy, double[] places) {
        List<Course> all = courses(schools, policy, places);
        double scale = 1;
        for (Course c : all) scale = Math.max(scale, Math.max(c.now(), c.then()) * 1.05);
        VBox list = card();
        list.setSpacing(2);
        final double top = scale;
        for (Course c : all) {
            String key = "course:" + c.kind().name();
            // Kept (KP6): a course is a scope of its own, keyed by its kind, with its own price opened in it.
            Kept.scope(key, () -> {
                boolean shown = openLines.contains(key);
                list.getChildren().add(courseRow(c, top, shown, () -> { if (!openLines.remove(key)) openLines.add(key); showPolicyMenu(); }));
                if (shown) list.getChildren().add(kindCard(c, policy));
            });
        }
        return list;
    }

    /** One course: its name ("▸ its price"), its bar - red past the line where nobody enrols - with the staged burden a ghost, its figure, and "no school" when none stands. */
    HBox courseRow(Course c, double scale, boolean shown, Runnable toggle) {
        Label name = words(c.kind().getLabel(), Palette.SIZE_BODY + 1, c.standing() ? Palette.TEXT_BODY : Palette.TEXT_MUTED);
        Label mark = Kept.label((shown ? "▾ " : "▸ ") + "its price");
        mark.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.ACCENT));
        VBox named = Kept.column(0, name, mark);
        HBox lead = Kept.row(8, iconSquare(Icons.EDUCATION, Palette.MONEY, 24, 13), named);
        HBox.setHgrow(named, Priority.ALWAYS);
        lead.setAlignment(Pos.CENTER_LEFT);
        lead.setMinWidth(180);
        lead.setPrefWidth(220);
        lead.setMaxWidth(220);
        boolean over = c.now() >= Education.MAX_BURDEN, overThen = c.then() >= Education.MAX_BURDEN;
        List<Tick> line = List.of(new Tick(Education.MAX_BURDEN, Palette.BAD, 2, null,
                String.format("%.0f%% of a month's wage: nobody enrols", Education.MAX_BURDEN * 100)));
        VBox bars = Kept.column(2, segmentBar(List.of(Segment.of(Math.min(c.now(), scale), over ? Palette.BAD : Palette.MONEY)),
                scale, line, 0, 8));
        boolean moved = !pct0(c.now()).equals(pct0(c.then()));
        if (moved) {
            bars.getChildren().add(Kept.scope("ghost", () -> segmentBar(List.of(new Segment(Math.min(c.then(), scale), overThen ? Palette.BAD : Palette.ACCENT,
                    true, null, null, "at the staged price and share " + pct0(c.then()), null)), scale, List.of(), 0, 6)));
        }
        bars.setMinWidth(120);
        HBox.setHgrow(bars, Priority.ALWAYS);
        Label figure = words((moved ? pct0(c.now()) + " → " + pct0(c.then()) : pct0(c.now())) + " of a month's wage",
                Palette.SIZE_LABEL + 1, over || overThen ? Palette.BAD_TEXT : Palette.TEXT_LABEL);
        figure.setPrefWidth(200);
        figure.setMinWidth(150);
        figure.setMaxWidth(200);
        Label status = words(c.standing() ? people(c.students()) + " students in " + people(c.places()) + " places" : "no school",
                Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        status.setPrefWidth(190);
        status.setMinWidth(140);
        status.setMaxWidth(190);
        HBox row;
        if (ui.narrowNow()) {
            // In the panel a course is three lines: its name and its figure, its bar, and who is in it.
            lead.setPrefWidth(Region.USE_COMPUTED_SIZE);
            lead.setMinWidth(0);
            lead.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(lead, Priority.ALWAYS);
            figure.setPrefWidth(Region.USE_COMPUTED_SIZE);
            figure.setMinWidth(110);
            status.setPrefWidth(Region.USE_COMPUTED_SIZE);
            status.setMinWidth(0);
            status.setMaxWidth(Double.MAX_VALUE);
            HBox top = Kept.row(10, lead, figure);
            top.setAlignment(Pos.CENTER_LEFT);
            VBox stack = Kept.column(3, top, bars, status);
            HBox.setHgrow(stack, Priority.ALWAYS);
            stack.setMinWidth(0);
            row = Kept.row(10, stack);
        } else {
            row = Kept.row(10, lead, bars, figure, status);
            row.setMinHeight(40);
        }
        row.setAlignment(Pos.CENTER_LEFT);
        String rest = "-fx-padding: 4 6 4 6; -fx-background-radius: 6; -fx-cursor: hand;"
                + " -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;";
        // Kept (KP6): the look the pointer calls for is chosen from isHover() where it is set.
        String lit = rest + " -fx-background-color: " + Palette.CONTROL + ";";
        row.setStyle(row.isHover() ? lit : rest);
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(lit));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest));
        Kept.give(row.onMouseClickedProperty(), e -> toggle.run());
        return row;
    }

    /**
     * One kind's own price, opened in place (K-3): its dial - greyed with
     * nothing standing, since a price for a school the city does not have
     * moves nothing today, though every school at once still sets it - its
     * places, students, cost and revenue off the model, and its burden and
     * what the courses are billed before and after.
     */
    VBox kindCard(Course c, TaxPolicy policy) {
        Lever own = policyLevers.get(schoolKey(c.kind()));
        double otherwise = staged(EVERY_SCHOOL, own.current());
        Ladder ladder = ladderOf(own).compact()
                .showing(stagedScaleOf(policy, c.kind()))
                .stages(v -> {
                    // Against what the kind would otherwise be charged: with every school at once staged, putting
                    // this kind back at today's price is a decision of its own; at every school's price, none.
                    if (moved(v, otherwise, TUITION_STEP)) stage(own.key(), v); else unstage(own.key());
                    showPolicyMenu();
                })
                .greyed(!c.standing())
                .stepReads(PolicyScreen::scaleWords);
        Education schools = ui.game.getEducation();
        DoubleFunction<List<Effect>> effects = kindEffects(c, policy);
        FlowPane figures = chips(chip("places " + people(c.places()), Palette.TEXT_LABEL),
                chip("students " + people(c.students()), Palette.TEXT_LABEL),
                chip("cost " + money(c.cost()), Palette.TEXT_LABEL), chip("revenue " + money(c.revenue()), Palette.TEXT_LABEL));
        VBox card = dialCard(new DialCard(Icons.EDUCATION, Palette.MONEY, c.kind().getLabel().toUpperCase() + ": ITS OWN PRICE",
                "Each kind of school at its own price. Beside it: the places its buildings "
                + "seat, the students in it this month, what its staff and buildings cost the "
                + "treasury, and the tuition its students paid.",
                null, c.standing() ? "Its own price, against the founding table." : "No school of this kind stands; every school at once still sets its price.",
                List.of(figures), ladder, stagedScaleOf(policy, c.kind()), effects, CAVEAT_LINE, SCHOOL_CAVEAT + " " + CAVEAT, null),
                440, false);
        Pieces.vMargin(card, docking ? OPENED_CARD_ROOM_DOCKED : OPENED_CARD_ROOM);
        return card;
    }

    /** A kind's own price's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> kindEffects(Course c, TaxPolicy policy) {
        Lever own = policyLevers.get(schoolKey(c.kind()));
        Education schools = ui.game.getEducation();
        return v -> {
            TaxPolicy after = stagedPolicyWith(own.key(), v);
            return List.of(
                    Effect.of("A place, of a month's wage", c.now(),
                            PolicyPreview.schoolBurden(ui.game, c.kind(), v, stagedShare()), PolicyScreen::pct0)
                            .scale(Math.max(1, c.now()))
                            .verdict(PolicyPreview.schoolBurden(ui.game, c.kind(), v, stagedShare()) >= Education.MAX_BURDEN ? Palette.BAD : null)
                            .delta(d -> points(d).replace(" points", " pts")),
                    Effect.of("Billed a month, every course", schools.billedAt(policy::tuitionScaleOf),
                            schools.billedAt(after::tuitionScaleOf), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    budgetEffect(after, stagedShare()));
        };
    }

    /** The city's share of tuition (K-1, registered): what households pay and what the city waives before and after, and THE BUDGET. */
    VBox shareCard(Lever lever, Education schools, TaxPolicy policy) {
        Ladder ladder = ladderOf(lever).compact();
        DoubleFunction<List<Effect>> effects = shareEffects(policy);
        return dialCard(new DialCard(Icons.EDUCATION, Palette.MONEY, "WHO PAYS FOR SCHOOL", SHARE_INFO,
                pct0(schools.getTuitionSubsidy()) + " the city's share", "of every course fee", null, ladder,
                stagedShare(), effects, CAVEAT_LINE, SCHOOL_CAVEAT + " " + CAVEAT, null), dialPx(360), true);
    }

    /** The city's share's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> shareEffects(TaxPolicy policy) {
        Education schools = ui.game.getEducation();
        return v -> {
            TaxPolicy after = stagedPolicy();
            double before = schools.getTuitionSubsidy();
            return List.of(
                    Effect.of("Households pay a month", PolicyPreview.tuitionPaid(ui.game, policy, before),
                            PolicyPreview.tuitionPaid(ui.game, after, v), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    Effect.of("The city waives, a month", PolicyPreview.tuitionWaived(ui.game, policy, before),
                            PolicyPreview.tuitionWaived(ui.game, after, v), PolicyScreen::amount).colour(Palette.TEXT_SPENT)
                            .info("Tuition the city does not collect: revenue forgone, not money out of the treasury."),
                    budgetEffect(after, v));
        };
    }

    /** THE SCHOOLS THIS MONTH (K-2), footing: staff and buildings, less what households paid, is the net cost; the tuition waived beside it in grey, outside the sum (B17, D13). */
    VBox schoolsMonthCard(Education schools) {
        return card(cardHead(Icons.EDUCATION, Palette.MONEY, "THE SCHOOLS THIS MONTH",
                        "What the schools cost the city this month, footing: their staff and buildings, less the tuition "
                        + "households paid, is the net cost. The tuition the city covers is not in the sum - it is revenue "
                        + "the city chose not to collect, not money it paid out (it was drawn as a cost until 0.7.36, and "
                        + "the four lines did not foot).", null),
                cardLine("Staff and buildings", signedTight(schools.getPayroll() + schools.getUpkeep(), true), null),
                cardLine("Tuition households pay", signedTight(schools.getFees(), false), null),
                cardLine("Net cost to the city", signedTight(schools.getNetCost(), true), Palette.TEXT_HEAD),
                muted("The city waived " + money(schools.getSubsidy()) + " of tuition: forgone, outside the sum."));
    }

    /** Every school at once (K-3, registered): its dial ("a price per school" until moved, once the nine have parted), what the courses are billed and households pay, and THE BUDGET. */
    VBox everySchoolCard(Lever lever, TaxPolicy policy) {
        Education schools = ui.game.getEducation();
        boolean split = policy.tuitionScalesSplit();
        Ladder ladder = ladderOf(lever).compact().stages(v -> {
            // Moving every school at once takes back whatever one kind had staged: it is a price for all nine.
            for (EducationType kind : schoolKinds()) unstage(schoolKey(kind));
            propose(lever, v);
        });
        if (split) ladder.idle("a price per school");
        DoubleFunction<List<Effect>> effects = everySchoolEffects(policy);
        return dialCard(new DialCard(Icons.EDUCATION, Palette.MONEY, "WHAT A PLACE IS PRICED AT", PRICE_INFO + struckWords("price"),
                split ? "a price per school" : scaleWords(policy.getTuitionScale()), "Every school at once.", null, ladder,
                staged(EVERY_SCHOOL, lever.current()), effects, CAVEAT_LINE, SCHOOL_CAVEAT + " " + CAVEAT, null), dialPx(360), true);
    }

    /** Every school's price's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> everySchoolEffects(TaxPolicy policy) {
        Education schools = ui.game.getEducation();
        Lever lever = policyLevers.get(EVERY_SCHOOL);
        return v -> {
            TaxPolicy after = previewFor(EVERY_SCHOOL, v, lever.current(), TUITION_STEP);
            return List.of(
                    Effect.of("Billed a month, before the city's share", schools.billedAt(policy::tuitionScaleOf),
                            schools.billedAt(after::tuitionScaleOf), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    Effect.of("Households pay a month", PolicyPreview.tuitionPaid(ui.game, policy, schools.getTuitionSubsidy()),
                            PolicyPreview.tuitionPaid(ui.game, after, stagedShare()), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    budgetEffect(after, stagedShare()));
        };
    }

    /** P53, with its figures. */
    String grantInfo(TaxPolicy policy) {
        double students = ui.game.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT);
        return "To every full-time student, to live on"
                + (students > 0 ? String.format(" - %s each this month, %s to %s of them.",
                        moneyFull(ui.game.grantPerStudentUnder(policy.getGrantBasis(), policy.getGrantAmount())),
                        money(ui.game.getEconomyManager().getStudentGrants()), people(students))
                        : "; nobody is studying this month.")
                + " What it does not cover, a student loan does. The unskilled wage it "
                + "can be a share of is " + moneyFull(ui.game.getUnskilledWage())
                + " a month; last month's surplus was " + signedTight(ui.game.getTreasurySurplus(), false)
                // SG1: a surplus share is a share of the cash part; name it when the paper gains in the balance make them differ.
                + (Math.abs(ui.game.getTreasuryCashSurplus() - ui.game.getTreasurySurplus()) > Money.foldAt(.05)
                        ? " (" + signedTight(ui.game.getTreasuryCashSurplus(), false) + " of it cash, which a surplus share is a share of)" : "")
                + "."
                + (policy.getGrantBasis() == TaxPolicy.GrantBasis.FIXED
                        ? " A fixed grant is set at founding prices and paid in today's money: founding "
                          + unitPrice(policy.getGrantAmount())
                          + String.format(" × %.3f", ui.game.getExpectations().getExpectedLevel())
                          + " (what next month's money constants are struck at, the month it is paid in)." : "");
    }

    /**
     * What a student is granted (K-5, registered): the basis as chips - a
     * chip stages the basis AND today's grant re-expressed in its unit, so
     * the switch alone changes nothing until the amount moves - and the
     * amount's dial in the staged basis's unit; each student and the month's
     * bill before and after (Game's own rule), and THE BUDGET.
     */
    VBox grantCard(TaxPolicy policy) {
        TaxPolicy.GrantBasis basis = policy.getGrantBasis();
        double amount = policy.getGrantAmount();
        TaxPolicy.GrantBasis wantBasis = stagedBasis(policy);
        // The basis alone only when the amount is not staged with it (0.7.23, after the docs pass): a basis chip
        // stages both, and the amount's lever applies the pair in one setGrant() - one decision in the log, at
        // the figure the player chose.
        register(new Lever("grantBasis", "The grant is", basis.ordinal(), Ladder.dimensionless(0, TaxPolicy.GrantBasis.values().length - 1, 1),
                v -> basisName(TaxPolicy.GrantBasis.values()[(int) Math.round(v)]),
                v -> { if (!isStaged("grantAmount")) policy.setGrantBasis(TaxPolicy.GrantBasis.values()[(int) Math.round(v)]); }));
        FlowPane pick = Kept.flow(6, 6);
        for (TaxPolicy.GrantBasis b : TaxPolicy.GrantBasis.values()) {
            pick.getChildren().add(Kept.scope("basis:" + b.name(), () -> stepChip(basisName(b), () -> {
                unstage("grantBasis");
                unstage("grantAmount");
                if (b != basis) {
                    stage("grantBasis", b.ordinal());
                    stage("grantAmount", ui.game.grantAmountAs(b));
                }
                showPolicyMenu();
            }, b != wantBasis)));
        }
        // The amount, in the staged basis's unit: the same dial re-ranged. Its "current" is what today's grant IS
        // in that unit, so a thumb put back is a grant unchanged; applied WITH the basis it was read in.
        double amountNow = wantBasis == basis ? amount : ui.game.grantAmountAs(wantBasis);
        double basisMax = policy.maxGrantAmount(wantBasis);
        Denomination denomination = ui.game.getDenomination();
        double foundingMax = basisMax * denomination.getUnit();
        Ladder.Grid amountGrid = wantBasis == TaxPolicy.GrantBasis.FIXED
                ? Ladder.money(0, foundingMax, foundingMax / 100, denomination)
                : Ladder.dimensionless(0, basisMax, .01);
        Lever amountLever = new Lever("grantAmount", "...at", amountNow, amountGrid,
                v -> docking && wantBasis == TaxPolicy.GrantBasis.FIXED ? unitPrice(v * ui.game.getExpectations().getExpectedLevel()) : amountWords(wantBasis, v, ui.game.getExpectations().getExpectedLevel()), v -> policy.setGrant(wantBasis, v));
        Ladder ladder = ladderOf(amountLever).compact();
        double each = ui.game.grantPerStudentUnder(basis, amount);
        DoubleFunction<List<Effect>> effects = grantEffects(policy);
        String caveat = "Against today's students, wage, surplus and courses. A smaller grant "
                + "is a bigger student loan, repaid out of wages for nine and a half years"
                + (wantBasis == TaxPolicy.GrantBasis.SURPLUS_SHARE
                        ? "; and a share of the surplus is nothing in a deficit month, whoever is studying." : ".");
        return dialCard(new DialCard(Icons.EDUCATION, Palette.MONEY, "WHAT A STUDENT IS GRANTED", grantInfo(policy),
                null, grantWords(basis, amount, ui.game.getExpectations().getExpectedLevel()), List.of(pick), ladder,
                staged("grantAmount", amountNow), effects,
                firstWords(caveat), caveat + " " + CAVEAT, null), dialPx(380), true);
    }

    /** The grant's amount's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> grantEffects(TaxPolicy policy) {
        TaxPolicy.GrantBasis basis = policy.getGrantBasis();
        double amount = policy.getGrantAmount();
        TaxPolicy.GrantBasis wantBasis = stagedBasis(policy);
        double each = ui.game.grantPerStudentUnder(basis, amount);
        return v -> {
            TaxPolicy after = stagedPolicyWith("grantAmount", v);
            return List.of(
                    Effect.of("Each student, this month", each, ui.game.grantPerStudentUnder(wantBasis, v), Money::unitPrice)
                            .delta(PolicyScreen::unitPriceMove),
                    Effect.of("Paid a month", ui.game.studentGrantBillUnder(basis, amount), ui.game.studentGrantBillUnder(wantBasis, v),
                            PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    budgetEffect(after, stagedShare()));
        };
    }

    /** P55. */
    static final String LOAN_INFO = "Charged on a graduate's balance while they repay it, and on nothing while "
            + "they study - the treasury carries the interest until they finish. It "
            + "arrives as revenue; the loan itself is not on the budget, it is lent and "
            + "paid back. A prisoner's loan is frozen with the rest of their debts.";

    /** P56. */
    static final String LOAN_CAVEAT = "Against the balances the graduates owe today. The instalment itself does "
            + "not change - a 114th of the balance a month - so a rate is money on top "
            + "of it, out of the same wages the shops are waiting for.";

    /** What the loan costs them afterwards (K-6, registered): what is owed and repaid, and a month's interest and THE BUDGET before and after (HouseholdBalance.studentInterestAt()). */
    VBox loanCard(Lever lever, TaxPolicy policy) {
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        double rate = policy.getStudentLoanRate();
        Ladder ladder = ladderOf(lever).compact();
        List<Node> lines = List.of(
                cardLine("Owed on student loans today", money(bal.totalStudentDebt()), null),
                cardLine("...of it by graduates, repaying", money(bal.totalGraduateDebt()), null),
                cardLine("Repaid last month", money(ui.game.getStudentLoansRepaid()), null),
                cardLine("Interest received last month", money(ui.game.getEconomyManager().getStudentLoanInterest()), null));
        DoubleFunction<List<Effect>> effects = loanEffects(policy);
        return dialCard(new DialCard(Icons.BANKNOTE, Palette.MONEY, "WHAT THE LOAN COSTS THEM AFTERWARDS", LOAN_INFO,
                pct2(rate) + " a year", "on a graduate's balance while they repay it", lines, ladder,
                staged("loanRate", rate), effects, firstWords(LOAN_CAVEAT), LOAN_CAVEAT + " " + CAVEAT, null), dialPx(380), true);
    }

    /** The loan rate's effects at any value of its thumb (pure: the probe reads them). */
    DoubleFunction<List<Effect>> loanEffects(TaxPolicy policy) {
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        double rate = policy.getStudentLoanRate();
        return v -> List.of(
                Effect.of("A month's interest, on today's balances", bal.studentInterestAt(rate), bal.studentInterestAt(v),
                        PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                budgetEffect(stagedPolicyWith("loanRate", v), stagedShare()));
    }

    /* =====================================================================
       PROMISES - the standing subsidies

       A TOGGLE, NOT A DIAL, so it has no preview: the cost is whatever the
       sector loses, and nobody - including the model - knows that until the
       month is over. What the screen can say is what it cost last month and
       what it is buying, which is the part a player is deciding on.

       Whom is the city keeping alive, and what does it cost? (0.7.36) A card
       a sector, five across: protected or not, what it was paid, a red
       "cannot borrow" (a verdict: the model's lockout), and its toggle,
       which applies at once as it always has.
       ===================================================================== */

    /** P69. */
    static final String SUBSIDY_INFO = "A protected sector is topped up to break-even every month it loses money, "
            + "so it never sells its capacity to pay a bill. The city pays whatever it "
            + "takes - and goes overdrawn if it must, which costs interest. "
            + "A subsidy is the only lever on this tab that reaches a sector already in "
            + "default, because a sector that cannot borrow cannot trade its way out. "
            + "It is also the only one with no natural end: nothing here stops paying.";

    void subsidyPage(VBox page) {
        BusinessDebtManager credit = ui.game.getEconomyManager().getBusinessDebtManager();
        boolean narrow = ui.narrowNow();
        // The outcome first (UX23): how many are protected, what it cost, who is shut out of borrowing.
        page.getChildren().add(Kept.scope("outcome", () -> subsidyOutcome(credit)));
        page.getChildren().add(quietHead("WHAT THE CITY WILL NOT LET FAIL", SUBSIDY_INFO,
                "paid last month " + money(ui.game.getTotalSubsidyPaid()) + " · a toggle applies at once"));
        page.getChildren().add(noteLine(firstWords(SUBSIDY_INFO), SUBSIDY_INFO, narrow ? 470 : 1100));
        if (!narrow) {
            page.getChildren().add(sectorGrid(5, sector -> subsidyCard(sector, ui.game.isAutoSubsidised(sector), subsidyStatus(sector),
                    credit.isBorrowingBlocked(sector.key()), () -> toggleSubsidy(sector))));
            return;
        }
        // In the panel a table, a row a sector: its name, whether it is protected and what it was paid last month, its toggle.
        VBox list = card();
        list.setSpacing(4);
        for (Sector sector : ui.game.getSectors().all()) {
            list.getChildren().add(Kept.scope("sector:" + sector.key(), () -> subsidyRow(sector, ui.game.isAutoSubsidised(sector), subsidyStatus(sector),
                    credit.isBorrowingBlocked(sector.key()))));
        }
        page.getChildren().add(list);
    }

    /** What a sector's subsidy says of it: protected or not, and what it was paid last month. */
    String subsidyStatus(Sector sector) {
        boolean on = ui.game.isAutoSubsidised(sector);
        double paid = ui.game.getSubsidyPaid(sector);
        return on ? (paid > 0 ? "protected · " + money(paid) + " paid last month" : "protected, and it did not need it last month") : "not protected";
    }

    /** A sector's toggle, which applies at once. */
    void toggleSubsidy(Sector sector) {
        ui.game.setAutoSubsidised(sector, !ui.game.isAutoSubsidised(sector));
        showPolicyMenu();
    }

    /** The subsidies' outcome: how many of the sectors are protected, what the treasury paid last month, and how many cannot borrow. */
    HBox subsidyOutcome(BusinessDebtManager credit) {
        int kept = 0, all = 0, shut = 0;
        for (Sector sector : ui.game.getSectors().all()) {
            all++;
            if (ui.game.isAutoSubsidised(sector)) kept++;
            if (credit.isBorrowingBlocked(sector.key())) shut++;
        }
        final int protectedNow = kept, total = all, blocked = shut;
        return statRow(
                Kept.scope("kept", () -> stat("PROTECTED", protectedNow + " of " + total, Palette.TEXT_HEAD, "sectors topped up to break-even")),
                Kept.scope("paid", () -> stat("PAID LAST MONTH", money(ui.game.getTotalSubsidyPaid()), Palette.TEXT_HEAD, "out of the treasury")),
                Kept.scope("shut", () -> stat("CANNOT BORROW", String.valueOf(blocked), blocked > 0 ? Palette.BAD : Palette.TEXT_HEAD,
                        blocked > 0 ? "shut out of credit" : "none shut out")));
    }

    /** A sector's row in the panel: its icon and name, its status under it, what it was paid last month at the right, the lockout's tag, and its toggle. */
    HBox subsidyRow(Sector sector, boolean on, String status, boolean blocked) {
        double paid = ui.game.getSubsidyPaid(sector);
        Label name = words(sector.label(), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD);
        VBox named = Kept.column(1, name, words(status, Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        named.setMinWidth(0);
        HBox.setHgrow(named, Priority.ALWAYS);
        HBox row = Kept.row(8, Kept.scope("icon", () -> iconSquare(Icons.ofSector(sector), Palette.BUSINESS, 24, 13)), named);
        if (blocked) row.getChildren().add(Kept.scope("blocked", () -> tag("cannot borrow", Palette.BAD)));
        if (paid > 0) row.getChildren().add(Kept.scope("paid", () -> figure(money(paid), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD)));
        row.getChildren().add(Kept.scope("toggle", () -> actionButton(Icons.SECTOR, Palette.MONEY, ACTION_INLINE,
                new Press(Look.CHOOSE, on ? "Stop protecting" : "Protect it", null), () -> toggleSubsidy(sector))));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The same cards on the opening policies (FO2): a toggle is staged, for Start to set, where the page's applies at once. */
    GridPane openingSubsidies(int across) {
        return sectorGrid(across, sector -> {
            boolean now = ui.game.isAutoSubsidised(sector), on = staged(subsidyKey(sector), now ? 1 : 0) > 0;
            return subsidyCard(sector, on, on ? "protected from the first month" : "not protected", false, () -> {
                if (on == now) stage(subsidyKey(sector), on ? 0 : 1); else unstage(subsidyKey(sector));
                ui.redraw();
            });
        });
    }

    /** A card a sector, `across` of them side by side. */
    private GridPane sectorGrid(int across, java.util.function.Function<Sector, VBox> draw) {
        GridPane grid = equalColumns(across, TILE_GAP);
        int i = 0;
        for (Sector sector : ui.game.getSectors().all()) {
            final int at = i++;
            // Kept (KP6): a sector's card is a scope of its own, keyed by the sector; the lockout's tag comes and goes inside it.
            Kept.scope("sector:" + sector.key(), () -> {
                VBox c = draw.apply(sector);
                GridPane.setFillHeight(c, true);
                c.setMaxHeight(Double.MAX_VALUE);
                grid.add(c, at % across, at / across);
            });
        }
        return grid;
    }

    /** A sector's card: protected or not in words, the lockout's tag, and its toggle. */
    private VBox subsidyCard(Sector sector, boolean on, String status, boolean blocked, Runnable toggle) {
        VBox c = card(cardHead(Icons.ofSector(sector), Palette.BUSINESS, sector.label(), null, null),
                words(status, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        if (blocked) c.getChildren().add(Kept.scope("blocked", () -> tag("cannot borrow", Palette.BAD)));
        c.getChildren().add(actionButton(Icons.SECTOR, Palette.MONEY, ACTION_INLINE,
                new Press(Look.CHOOSE, on ? "Stop protecting" : "Protect it", null), toggle));
        return c;
    }
}
